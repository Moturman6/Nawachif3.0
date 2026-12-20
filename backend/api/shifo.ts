import type { VercelRequest, VercelResponse } from '@vercel/node';
import {
  applyApiSecurityHeaders,
  checkRateLimit,
  extractClientIp,
  getFirestoreDb,
  recordAiUsageTelemetry,
  recordApiError,
  verifyBearerUser,
} from './_firebaseAdmin.js';
import { isSubscriptionActiveAt } from './_paytabs.js';

export default async function handler(req: VercelRequest, res: VercelResponse) {
  applyApiSecurityHeaders(res);

  if (req.method !== 'POST') {
    return res.status(405).json({ error: 'METHOD_NOT_ALLOWED' });
  }

  const startedAt = Date.now();
  let callerUid: string | undefined;
  let isPremium = false;

  try {
    const ip = extractClientIp(req);
    const user = await verifyBearerUser(req);
    callerUid = user.uid;

    if (!(await checkRateLimit(`shifo:${user.uid}:${ip}`, 20, 60_000))) {
      return res.status(429).json({ error: 'RATE_LIMITED' });
    }

    const gatewayKey = process.env.AI_GATEWAY_API_KEY;
    if (!gatewayKey) {
      return res.status(503).json({
        error: 'AI_GATEWAY_API_KEY is not configured on Vercel server environment.',
      });
    }

    const { prompt, userContext } = req.body || {};
    if (!prompt || typeof prompt !== 'string' || prompt.trim().length === 0) {
      return res.status(400).json({ error: 'Missing prompt' });
    }

    try {
      const db = getFirestoreDb();
      const subSnap = await db.collection('subscriptions').doc(user.uid).get();
      if (subSnap.exists) {
        const expRaw = subSnap.get('expiresAt');
        const expDate = expRaw && typeof expRaw.toDate === 'function' ? expRaw.toDate() : null;
        isPremium = isSubscriptionActiveAt(String(subSnap.get('status') || ''), expDate);
      }
    } catch {
      isPremium = false;
    }

    const controller = new AbortController();
    const timer = setTimeout(() => controller.abort(), 25_000);
    let response: Response;
    try {
      response = await fetch('https://ai-gateway.vercel.sh/v1/chat/completions', {
        method: 'POST',
        headers: {
          Authorization: `Bearer ${gatewayKey}`,
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({
          model: 'openai/gpt-4.1-mini',
          messages: [
            {
              role: 'system',
              content:
                'You are Shifo, the Arabic/English nutrition assistant for Nawashef 3.0. Never fabricate user history, obey safety boundaries, and include brief non-medical guidance where appropriate.',
            },
            ...(userContext
              ? [{ role: 'system', content: `Verified user profile JSON:\n${JSON.stringify(userContext)}` }]
              : []),
            { role: 'user', content: prompt.slice(0, 4000) },
          ],
        }),
        signal: controller.signal,
      });
    } finally {
      clearTimeout(timer);
    }

    const data = await response.json();
    const latencyMs = Date.now() - startedAt;
    if (!response.ok) {
      await recordAiUsageTelemetry({
        userId: user.uid,
        feature: 'SHIFO',
        model: 'openai/gpt-4.1-mini',
        estimatedTokens: Math.ceil(prompt.length / 4),
        latencyMs,
        success: false,
        isPremium,
        errorMessage: `HTTP_${response.status}`,
      });
      await recordApiError({
        endpoint: '/api/shifo',
        statusCode: response.status,
        errorCode: `AI_GATEWAY_${response.status}`,
        userId: user.uid,
      });
      return res.status(response.status).json({ error: data });
    }

    const reply = data?.choices?.[0]?.message?.content || '';
    const tokens = Number(data?.usage?.total_tokens) || Math.ceil((prompt.length + reply.length) / 4);
    await recordAiUsageTelemetry({
      userId: user.uid,
      feature: 'SHIFO',
      model: 'openai/gpt-4.1-mini',
      estimatedTokens: tokens,
      latencyMs,
      success: true,
      isPremium,
    });

    return res.status(200).json({
      reply,
      model: 'openai/gpt-4.1-mini',
    });
  } catch (err: any) {
    const msg = String(err?.message || '');
    const code = msg.startsWith('UNAUTHORIZED') ? 401 : err?.name === 'AbortError' ? 504 : 500;
    await recordApiError({
      endpoint: '/api/shifo',
      statusCode: code,
      errorCode: msg || 'SHIFO_ERROR',
      userId: callerUid,
    });
    return res.status(code).json({ error: msg || 'Shifo gateway error' });
  }
}
