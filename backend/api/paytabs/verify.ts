import type { VercelRequest, VercelResponse } from '@vercel/node';
import {
  applyApiSecurityHeaders,
  checkRateLimit,
  extractClientIp,
  getFirebaseAdmin,
  getFirestoreDb,
  verifyBearerUser,
} from '../_firebaseAdmin.js';
import {
  computeNextExpiryDate,
  isSubscriptionActiveAt,
  validatePayTabsQueryResult,
} from '../_paytabs.js';

export default async function handler(req: VercelRequest, res: VercelResponse) {
  applyApiSecurityHeaders(res);

  if (req.method !== 'POST') {
    return res.status(405).json({ error: 'METHOD_NOT_ALLOWED' });
  }

  try {
    const ip = extractClientIp(req);
    const user = await verifyBearerUser(req);

    if (!(await checkRateLimit(`paytabs_verify:${user.uid}:${ip}`, 20, 60_000))) {
      return res.status(429).json({ error: 'RATE_LIMITED' });
    }

    const db = getFirestoreDb();
    const adm = getFirebaseAdmin();
    const action = String(req.body?.action || 'verify').toLowerCase();

    // Handle user-requested subscription cancellation safely server-side
    if (action === 'cancel') {
      const subRef = db.collection('subscriptions').doc(user.uid);
      const subSnap = await subRef.get();
      if (!subSnap.exists || subSnap.get('status') !== 'ACTIVE') {
        return res.status(409).json({ error: 'NO_ACTIVE_SUBSCRIPTION' });
      }
      const now = new Date();
      await db.runTransaction(async (t) => {
        t.update(subRef, {
          status: 'CANCELLED',
          updatedAt: now,
        });
        t.update(db.collection('users').doc(user.uid), {
          subscriptionStatus: 'CANCELLED',
          updatedAt: now,
        });
        t.set(
          db.collection('adminUserSummaries').doc(user.uid),
          { subscriptionStatus: 'CANCELLED', updatedAt: now },
          { merge: true }
        );
        t.set(
          db.collection('publicProfiles').doc(user.uid),
          { subscriptionTier: 'FREE', updatedAt: now },
          { merge: true }
        );
        t.set(db.collection('auditLogs').doc(), {
          actorId: user.uid,
          action: 'SUBSCRIPTION_CANCELLED',
          targetType: 'USER',
          targetId: user.uid,
          details: 'User cancelled active subscription',
          createdAt: adm.firestore.FieldValue.serverTimestamp(),
        });
      });
      return res.status(200).json({ ok: true, status: 'CANCELLED' });
    }

    // Reconcile expiry state when verifying status
    if (action === 'sync') {
      const subRef = db.collection('subscriptions').doc(user.uid);
      const subSnap = await subRef.get();
      if (!subSnap.exists) {
        return res.status(200).json({ status: 'FREE', plan: 'NONE' });
      }
      const subData = subSnap.data()!;
      const expRaw = subData.expiresAt;
      const expDate = expRaw && typeof expRaw.toDate === 'function' ? expRaw.toDate() : null;
      if (subData.status === 'ACTIVE' && !isSubscriptionActiveAt(subData.status, expDate)) {
        const now = new Date();
        await db.runTransaction(async (t) => {
          t.update(subRef, { status: 'EXPIRED', updatedAt: now });
          t.update(db.collection('users').doc(user.uid), {
            subscriptionStatus: 'EXPIRED',
            updatedAt: now,
          });
          t.set(
            db.collection('adminUserSummaries').doc(user.uid),
            { subscriptionStatus: 'EXPIRED', updatedAt: now },
            { merge: true }
          );
          t.set(
            db.collection('publicProfiles').doc(user.uid),
            { subscriptionTier: 'FREE', updatedAt: now },
            { merge: true }
          );
        });
        return res.status(200).json({ status: 'EXPIRED', plan: subData.plan || 'NONE' });
      }
      return res.status(200).json({ status: subData.status || 'FREE', plan: subData.plan || 'NONE' });
    }

    const tranRef = String(req.body?.tranRef || '').trim();
    if (!tranRef) {
      return res.status(400).json({ error: 'MISSING_TRAN_REF' });
    }

    const txRef = db.collection('paymentTransactions').doc(tranRef);
    const txSnap = await txRef.get();
    if (!txSnap.exists) {
      return res.status(404).json({ error: 'TRANSACTION_NOT_FOUND' });
    }

    const tx = txSnap.data()!;
    if (tx.userId !== user.uid) {
      return res.status(403).json({ error: 'FORBIDDEN' });
    }

    // If webhook hasn't arrived yet and credentials are present, reconcile directly with PayTabs
    if ((tx.status || 'PENDING') === 'PENDING') {
      const serverKey = process.env.PAYTABS_SERVER_KEY;
      const profileId = process.env.PAYTABS_PROFILE_ID;
      const baseUrl = (process.env.PAYTABS_BASE_URL || 'https://secure-jordan.paytabs.com').replace(/\/$/, '');
      const queryUrl = process.env.PAYTABS_QUERY_URL || `${baseUrl}/payment/query`;

      if (serverKey && profileId) {
        const controller = new AbortController();
        const timer = setTimeout(() => controller.abort(), 15_000);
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
          const verified = await queryResp.json();
          const expectedAmount = Number(tx.amountJod || 0);
          const check = validatePayTabsQueryResult({
            expectedTranRef: tranRef,
            expectedCartId: tx.cartId ? String(tx.cartId) : undefined,
            expectedAmountJod: expectedAmount,
            verifiedPayload: verified,
          });

          const responseCode = String(verified?.payment_result?.response_status || '');
          // Only settle if PayTabs reached a terminal state (Approved or Declined/Error)
          if (check.valid || (responseCode && responseCode !== 'H')) {
            const finalStatus = check.valid ? 'PAID' : 'FAILED';
            const plan = String(tx.plan || 'MONTHLY').toUpperCase();
            await db.runTransaction(async (t) => {
              const freshTx = await t.get(txRef);
              if (freshTx.get('status') === 'PAID') return;
              const now = new Date();
              t.update(txRef, {
                status: finalStatus,
                verificationReason: check.reason,
                verifiedAt: now,
              });
              if (check.valid) {
                const subRef = db.collection('subscriptions').doc(user.uid);
                const existingSub = await t.get(subRef);
                const expRaw = existingSub.exists ? existingSub.get('expiresAt') : null;
                const existingExp = expRaw && typeof expRaw.toDate === 'function' ? expRaw.toDate() : null;
                const expiresAt = computeNextExpiryDate(now, existingExp, plan);
                t.set(subRef, {
                  userId: user.uid,
                  plan,
                  status: 'ACTIVE',
                  amountJod: expectedAmount,
                  transactionRef: tranRef,
                  startedAt: existingSub.exists && existingSub.get('startedAt') ? existingSub.get('startedAt') : now,
                  expiresAt,
                  updatedAt: now,
                });
                t.update(db.collection('users').doc(user.uid), {
                  subscriptionStatus: 'ACTIVE',
                  subscriptionPlan: plan,
                  updatedAt: now,
                });
                t.set(
                  db.collection('adminUserSummaries').doc(user.uid),
                  {
                    subscriptionStatus: 'ACTIVE',
                    subscriptionPlan: plan,
                    updatedAt: now,
                  },
                  { merge: true }
                );
                t.set(
                  db.collection('publicProfiles').doc(user.uid),
                  { subscriptionTier: plan, updatedAt: now },
                  { merge: true }
                );
              }
            });
            return res.status(200).json({
              tranRef,
              status: finalStatus,
              plan: tx.plan,
              amountJod: tx.amountJod,
            });
          }
        } catch {
          // Fall through and return current persisted status
        } finally {
          clearTimeout(timer);
        }
      }
    }

    return res.status(200).json({
      tranRef,
      status: tx.status || 'PENDING',
      plan: tx.plan,
      amountJod: tx.amountJod,
    });
  } catch (err: any) {
    const msg = String(err?.message || '');
    const code = msg.startsWith('UNAUTHORIZED') ? 401 : 500;
    return res.status(code).json({ error: msg || 'VERIFICATION_FAILED' });
  }
}
