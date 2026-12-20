import type { VercelRequest, VercelResponse } from '@vercel/node';
import crypto from 'node:crypto';
import {
  applyApiSecurityHeaders,
  checkRateLimit,
  extractClientIp,
  getFirestoreDb,
  verifyBearerUser,
} from '../_firebaseAdmin.js';
import { PAYTABS_PLAN_PRICING_JOD } from '../_paytabs.js';

export default async function handler(req: VercelRequest, res: VercelResponse) {
  applyApiSecurityHeaders(res);

  if (req.method !== 'POST') {
    return res.status(405).json({ error: 'METHOD_NOT_ALLOWED' });
  }

  try {
    const ip = extractClientIp(req);
    const user = await verifyBearerUser(req);

    if (!(await checkRateLimit(`paytabs_create:${user.uid}:${ip}`, 10, 60_000))) {
      return res.status(429).json({ error: 'RATE_LIMITED' });
    }

    const { plan, cartId } = req.body || {};

    const planKey = String(plan || '').toUpperCase();
    const pricing = PAYTABS_PLAN_PRICING_JOD[planKey];
    if (!pricing) {
      return res.status(400).json({ error: 'Invalid subscription plan. Allowed: MONTHLY, YEARLY' });
    }

    const profileId = process.env.PAYTABS_PROFILE_ID;
    const serverKey = process.env.PAYTABS_SERVER_KEY;
    const baseUrl = (process.env.PAYTABS_BASE_URL || 'https://secure-jordan.paytabs.com').replace(/\/$/, '');
    const paytabsEndpoint = process.env.PAYTABS_API_URL || `${baseUrl}/payment/request`;
    const backendUrl = process.env.PUBLIC_BACKEND_URL;

    if (!profileId || !serverKey || !backendUrl) {
      return res.status(503).json({
        error: 'PAYTABS_NOT_CONFIGURED: Set PAYTABS_PROFILE_ID, PAYTABS_SERVER_KEY, and PUBLIC_BACKEND_URL in Vercel env.',
      });
    }

    const cleanBackendUrl = backendUrl.replace(/\/$/, '');
    const safeCartId = String(
      cartId || `nw_${user.uid.slice(0, 8)}_${crypto.randomUUID().slice(0, 8)}`
    )
      .replace(/[^a-zA-Z0-9_-]/g, '_')
      .slice(0, 64);

    const payload = {
      profile_id: Number(profileId),
      tran_type: 'sale',
      tran_class: 'ecom',
      cart_id: safeCartId,
      cart_currency: 'JOD',
      cart_amount: pricing.amount,
      cart_description: pricing.label,
      callback: process.env.PAYTABS_CALLBACK_URL || `${cleanBackendUrl}/api/paytabs/callback`,
      return: process.env.PAYTABS_RETURN_URL || `${cleanBackendUrl}/api/paytabs/verify`,
      customer_details: {
        name: user.name || 'Nawashef Member',
        email: user.email || `${user.uid}@nawashef.app`,
      },
      user_defined: {
        udf1: user.uid,
        udf2: planKey,
      },
    };

    const controller = new AbortController();
    const timer = setTimeout(() => controller.abort(), 15_000);
    let paytabsResp: Response;
    try {
      paytabsResp = await fetch(paytabsEndpoint, {
        method: 'POST',
        headers: {
          Authorization: serverKey,
          'Content-Type': 'application/json',
        },
        body: JSON.stringify(payload),
        signal: controller.signal,
      });
    } finally {
      clearTimeout(timer);
    }

    const data = await paytabsResp.json();
    if (!paytabsResp.ok || !data.redirect_url || !data.tran_ref) {
      return res.status(502).json({ error: 'PayTabs rejected checkout creation', details: data });
    }

    const tranRef = String(data.tran_ref);
    const db = getFirestoreDb();
    await db.collection('paymentTransactions').doc(tranRef).set({
      userId: user.uid,
      plan: planKey,
      amountJod: pricing.amount,
      currency: 'JOD',
      status: 'PENDING',
      paytabsTranRef: tranRef,
      cartId: safeCartId,
      createdAt: new Date(),
    });

    return res.status(200).json({
      redirect_url: data.redirect_url,
      tran_ref: tranRef,
    });
  } catch (err: any) {
    const msg = String(err?.message || '');
    const code = msg.startsWith('UNAUTHORIZED') ? 401 : err?.name === 'AbortError' ? 504 : 500;
    return res.status(code).json({ error: msg || 'INTERNAL_ERROR' });
  }
}
