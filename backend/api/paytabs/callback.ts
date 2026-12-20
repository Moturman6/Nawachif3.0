import type { VercelRequest, VercelResponse } from '@vercel/node';
import {
  applyApiSecurityHeaders,
  checkRateLimit,
  extractClientIp,
  getFirebaseAdmin,
  getFirestoreDb,
} from '../_firebaseAdmin.js';
import {
  computeNextExpiryDate,
  readRawRequestBody,
  validatePayTabsQueryResult,
  verifyPayTabsRawSignature,
} from '../_paytabs.js';

export const config = {
  api: {
    bodyParser: false,
  },
};

export default async function handler(req: VercelRequest, res: VercelResponse) {
  applyApiSecurityHeaders(res);

  if (req.method !== 'POST') {
    return res.status(405).json({ error: 'METHOD_NOT_ALLOWED' });
  }

  try {
    const ip = extractClientIp(req);
    if (!(await checkRateLimit(`paytabs_callback:${ip}`, 60, 60_000))) {
      return res.status(429).json({ error: 'RATE_LIMITED' });
    }

    const serverKey = process.env.PAYTABS_SERVER_KEY;
    const profileId = process.env.PAYTABS_PROFILE_ID;
    const baseUrl = (process.env.PAYTABS_BASE_URL || 'https://secure-jordan.paytabs.com').replace(/\/$/, '');
    const queryUrl = process.env.PAYTABS_QUERY_URL || `${baseUrl}/payment/query`;

    if (!serverKey || !profileId) {
      return res.status(503).json({ error: 'PayTabs credentials missing on server' });
    }

    const rawBody = await readRawRequestBody(req);
    const signature = req.headers['signature'];
    if (!verifyPayTabsRawSignature(rawBody, signature, serverKey)) {
      return res.status(403).json({ error: 'INVALID_PAYTABS_HMAC_SIGNATURE' });
    }

    let parsedBody: any;
    try {
      parsedBody = JSON.parse(rawBody.toString('utf8'));
    } catch {
      return res.status(400).json({ error: 'INVALID_JSON_BODY' });
    }

    const tranRef = String(parsedBody?.tran_ref || '').trim();
    if (!tranRef) {
      return res.status(400).json({ error: 'MISSING_TRAN_REF' });
    }

    const db = getFirestoreDb();
    const txRef = db.collection('paymentTransactions').doc(tranRef);
    const preSnap = await txRef.get();
    if (!preSnap.exists) {
      return res.status(404).json({ error: 'UNKNOWN_TRANSACTION_REFERENCE' });
    }

    const preData = preSnap.data()!;
    if (preData.status === 'PAID') {
      return res.status(200).json({ ok: true, idempotent: true, status: 'PAID' });
    }

    // Re-query PayTabs directly instead of trusting webhook payload alone
    const controller = new AbortController();
    const timer = setTimeout(() => controller.abort(), 15_000);
    let verified: any;
    try {
      const queryResp = await fetch(queryUrl, {
        method: 'POST',
        headers: {
          Authorization: serverKey,
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({ profile_id: Number(profileId), tran_ref: tranRef }),
        signal: controller.signal,
      });
      verified = await queryResp.json();
    } finally {
      clearTimeout(timer);
    }

    const expectedAmount = Number(preData.amountJod || 0);
    const check = validatePayTabsQueryResult({
      expectedTranRef: tranRef,
      expectedCartId: preData.cartId ? String(preData.cartId) : undefined,
      expectedAmountJod: expectedAmount,
      verifiedPayload: verified,
    });
    const finalStatus = check.valid ? 'PAID' : 'FAILED';
    const uid = String(preData.userId);
    const plan = String(preData.plan || 'MONTHLY').toUpperCase();

    const adm = getFirebaseAdmin();
    const result = await db.runTransaction(async (t) => {
      const freshTx = await t.get(txRef);
      const currentStatus = freshTx.get('status');
      if (currentStatus === 'PAID') {
        return { idempotent: true, status: 'PAID' };
      }

      const now = new Date();
      t.update(txRef, {
        status: finalStatus,
        verificationReason: check.reason,
        verifiedAt: now,
      });

      if (check.valid) {
        const subRef = db.collection('subscriptions').doc(uid);
        const existingSub = await t.get(subRef);
        const existingExpiresRaw = existingSub.exists ? existingSub.get('expiresAt') : null;
        const existingExpiresAt =
          existingExpiresRaw && typeof existingExpiresRaw.toDate === 'function'
            ? existingExpiresRaw.toDate()
            : existingExpiresRaw instanceof Date
              ? existingExpiresRaw
              : null;

        const expiresAt = computeNextExpiryDate(now, existingExpiresAt, plan);

        t.set(subRef, {
          userId: uid,
          plan,
          status: 'ACTIVE',
          amountJod: expectedAmount,
          transactionRef: tranRef,
          startedAt: existingSub.exists && existingSub.get('startedAt') ? existingSub.get('startedAt') : now,
          expiresAt,
          updatedAt: now,
        });

        t.update(db.collection('users').doc(uid), {
          subscriptionStatus: 'ACTIVE',
          subscriptionPlan: plan,
          updatedAt: now,
        });

        t.set(
          db.collection('adminUserSummaries').doc(uid),
          {
            subscriptionStatus: 'ACTIVE',
            subscriptionPlan: plan,
            updatedAt: now,
          },
          { merge: true }
        );

        t.set(
          db.collection('publicProfiles').doc(uid),
          {
            subscriptionTier: plan,
            updatedAt: now,
          },
          { merge: true }
        );

        t.set(db.collection('auditLogs').doc(), {
          actorId: 'system_paytabs_webhook',
          action: 'SUBSCRIPTION_ACTIVATED',
          targetType: 'USER',
          targetId: uid,
          details: `Plan ${plan} activated via PayTabs ${tranRef}`,
          createdAt: adm.firestore.FieldValue.serverTimestamp(),
        });
      }

      return { idempotent: false, status: finalStatus };
    });

    return res.status(200).json({ ok: true, ...result });
  } catch (err: any) {
    const code = err?.name === 'AbortError' ? 504 : 500;
    return res.status(code).json({ error: err?.message || 'CALLBACK_PROCESSING_FAILED' });
  }
}
