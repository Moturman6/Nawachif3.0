import type { VercelRequest, VercelResponse } from '@vercel/node';
import crypto from 'node:crypto';
import {
  applyApiSecurityHeaders,
  checkRateLimit,
  extractClientIp,
  getFirestoreDb,
  verifyBearerUser,
} from '../_firebaseAdmin.js';
import { computeNextExpiryDate } from '../_paytabs.js';
import {
  fetchGooglePlayAccessToken,
  resolvePlayPlanSpec,
  validateGooglePlaySubscriptionV2,
} from '../_googlePlay.js';

export default async function handler(req: VercelRequest, res: VercelResponse) {
  applyApiSecurityHeaders(res);

  if (req.method !== 'POST') {
    return res.status(405).json({ error: 'METHOD_NOT_ALLOWED' });
  }

  try {
    const ip = extractClientIp(req);
    const user = await verifyBearerUser(req);

    if (!(await checkRateLimit(`play_verify:${user.uid}:${ip}`, 20, 60_000))) {
      return res.status(429).json({ error: 'RATE_LIMITED' });
    }

    const purchaseToken = String(req.body?.purchaseToken || '').trim();
    const productId = String(req.body?.productId || '').trim();
    const requestedPlan = String(req.body?.plan || '').trim();
    const packageName = String(req.body?.packageName || process.env.ANDROID_PACKAGE_NAME || 'com.aistudio.nawashef.krmxvp').trim();
    const orderId = String(req.body?.orderId || '').trim();

    if (!purchaseToken || purchaseToken.length < 16) {
      return res.status(400).json({ error: 'MISSING_PURCHASE_TOKEN' });
    }

    const spec = resolvePlayPlanSpec(productId, requestedPlan);
    if (!spec) {
      return res.status(400).json({ error: 'INVALID_PLAY_PRODUCT_OR_PLAN' });
    }

    const serviceAccountRaw =
      process.env.GOOGLE_PLAY_SERVICE_ACCOUNT_JSON || process.env.FIREBASE_SERVICE_ACCOUNT_JSON || '';
    if (!serviceAccountRaw) {
      return res.status(503).json({
        error: 'GOOGLE_PLAY_API_NOT_CONFIGURED: Configure GOOGLE_PLAY_SERVICE_ACCOUNT_JSON in Vercel env.',
      });
    }

    const accessToken = await fetchGooglePlayAccessToken(serviceAccountRaw);
    const apiUrl =
      `https://androidpublisher.googleapis.com/androidpublisher/v3/applications/${encodeURIComponent(packageName)}` +
      `/purchases/subscriptionsv2/tokens/${encodeURIComponent(purchaseToken)}`;

    const controller = new AbortController();
    const timer = setTimeout(() => controller.abort(), 15_000);
    let playPayload: any;
    let playOk = false;
    let playHttpStatus = 500;
    try {
      const resp = await fetch(apiUrl, {
        method: 'GET',
        headers: { Authorization: `Bearer ${accessToken}` },
        signal: controller.signal,
      });
      playHttpStatus = resp.status;
      playOk = resp.ok;
      playPayload = await resp.json();
    } finally {
      clearTimeout(timer);
    }

    if (!playOk) {
      return res.status(502).json({
        error: `GOOGLE_PLAY_API_ERROR_${playHttpStatus}`,
        details: playPayload?.error?.message || 'Play verification request failed',
      });
    }

    const check = validateGooglePlaySubscriptionV2({
      payload: playPayload,
      expectedPlan: spec.plan,
      expectedProductId: spec.productId,
    });

    if (!check.valid) {
      return res.status(402).json({
        error: check.reason,
        status: 'EXPIRED',
      });
    }

    const db = getFirestoreDb();
    const txHash = crypto.createHash('sha256').update(purchaseToken).digest('hex').slice(0, 24);
    const txDocId = `gplay_${txHash}`;
    const resolvedOrderRef = check.orderId || orderId || txDocId;

    await db.runTransaction(async (t) => {
      const now = new Date();
      const subRef = db.collection('subscriptions').doc(user.uid);
      const existingSub = await t.get(subRef);
      const expRaw = existingSub.exists ? existingSub.get('expiresAt') : null;
      const existingExp = expRaw && typeof expRaw.toDate === 'function' ? expRaw.toDate() : null;
      const expiresAt = check.expiresAt || computeNextExpiryDate(now, existingExp, spec.plan);

      t.set(
        db.collection('paymentTransactions').doc(txDocId),
        {
          userId: user.uid,
          plan: spec.plan,
          amountJod: spec.amountJod,
          currency: 'JOD',
          status: 'PAID',
          provider: 'GOOGLE_PLAY',
          productId: spec.productId,
          paytabsTranRef: resolvedOrderRef,
          verifiedAt: now,
          createdAt: now,
        },
        { merge: true }
      );

      t.set(subRef, {
        userId: user.uid,
        plan: spec.plan,
        status: 'ACTIVE',
        provider: 'GOOGLE_PLAY',
        productId: spec.productId,
        amountJod: spec.amountJod,
        transactionRef: resolvedOrderRef,
        autoRenewing: check.autoRenewing,
        startedAt: existingSub.exists && existingSub.get('startedAt') ? existingSub.get('startedAt') : now,
        expiresAt,
        updatedAt: now,
      });

      t.set(
        db.collection('users').doc(user.uid),
        {
          subscriptionStatus: 'ACTIVE',
          subscriptionPlan: spec.plan,
          updatedAt: now,
        },
        { merge: true }
      );

      t.set(
        db.collection('adminUserSummaries').doc(user.uid),
        {
          subscriptionStatus: 'ACTIVE',
          subscriptionPlan: spec.plan,
          updatedAt: now,
        },
        { merge: true }
      );

      t.set(
        db.collection('publicProfiles').doc(user.uid),
        {
          subscriptionTier: spec.plan,
          updatedAt: now,
        },
        { merge: true }
      );
    });

    return res.status(200).json({
      ok: true,
      status: 'ACTIVE',
      plan: spec.plan,
      orderId: resolvedOrderRef,
      expiresAt: check.expiresAt?.toISOString() || null,
    });
  } catch (err: any) {
    const msg = String(err?.message || '');
    const code = msg.startsWith('UNAUTHORIZED') ? 401 : err?.name === 'AbortError' ? 504 : 500;
    return res.status(code).json({ error: msg || 'PLAY_VERIFICATION_FAILED' });
  }
}
