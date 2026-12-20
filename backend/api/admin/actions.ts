import type { VercelRequest, VercelResponse } from '@vercel/node';
import {
  SUPER_ADMIN_EMAIL,
  applyApiSecurityHeaders,
  checkRateLimit,
  extractClientIp,
  getFirebaseAdmin,
  getFirestoreDb,
  isAnalystClaims,
  isModeratorClaims,
  isOperationalAdminClaims,
  normalizeAdminRole,
  recordApiError,
  recordSystemEvent,
  verifyBearerUser,
} from '../_firebaseAdmin.js';
import { paginateQueryDocs } from '../_adminAnalytics.js';
import {
  buildPayTabsRefundPayload,
  computeNextExpiryDate,
  validatePayTabsQueryResult,
  validatePayTabsRefundResult,
  validateRefundEligibility,
} from '../_paytabs.js';

function toIso(v: any): string {
  if (!v) return '';
  if (typeof v.toDate === 'function') return v.toDate().toISOString();
  if (v instanceof Date) return v.toISOString();
  return '';
}

export default async function handler(req: VercelRequest, res: VercelResponse) {
  applyApiSecurityHeaders(res);

  if (req.method !== 'POST') {
    return res.status(405).json({ error: 'METHOD_NOT_ALLOWED' });
  }

  let callerUid: string | undefined;
  try {
    const ip = extractClientIp(req);
    const caller = await verifyBearerUser(req);
    callerUid = caller.uid;

    if (!(await checkRateLimit(`admin_actions:${caller.uid}:${ip}`, 40, 60_000))) {
      return res.status(429).json({ error: 'RATE_LIMITED' });
    }

    const body = typeof req.body === 'object' && req.body !== null ? req.body : {};
    const action = String(body.action || '').trim();
    const db = getFirestoreDb();
    const adm = getFirebaseAdmin();

    if (action === 'listUsers') {
      if (!isAnalystClaims(caller)) {
        return res.status(403).json({ error: 'FORBIDDEN' });
      }
      const query = String(body.query || '').trim().toLowerCase();
      const statusFilter = String(body.statusFilter || 'ALL').trim().toUpperCase();

      // Strictly read health-free adminUserSummaries (never user age, weight, height, allergies, or meal logs)
      const snap = await db
        .collection('adminUserSummaries')
        .orderBy('updatedAt', 'desc')
        .limit(500)
        .get();

      const users = snap.docs
        .map((doc) => {
          const d = doc.data();
          return {
            uid: doc.id,
            displayName: String(d.displayName || ''),
            email: String(d.email || ''),
            accountStatus: String(d.accountStatus || 'ACTIVE'),
            adminRole: String(d.adminRole || 'MEMBER'),
            subscriptionStatus: String(d.subscriptionStatus || 'FREE'),
            subscriptionPlan: String(d.subscriptionPlan || 'NONE'),
            banReason: String(d.banReason || ''),
            suspendedUntilIso: toIso(d.suspendedUntil),
            createdAtIso: toIso(d.createdAt),
            updatedAtIso: toIso(d.updatedAt),
          };
        })
        .filter((u) => {
          const matchesQuery =
            !query ||
            u.displayName.toLowerCase().includes(query) ||
            u.email.toLowerCase().includes(query) ||
            u.uid.toLowerCase().includes(query);
          const matchesStatus =
            statusFilter === 'ALL' ||
            (statusFilter === 'ADMINS' ? u.adminRole !== 'MEMBER' : u.accountStatus.toUpperCase() === statusFilter);
          return matchesQuery && matchesStatus;
        })
        .slice(0, 150);
      return res.status(200).json({ users });
    }

    if (action === 'getUserDetail') {
      if (!isAnalystClaims(caller)) {
        return res.status(403).json({ error: 'FORBIDDEN' });
      }
      const targetUid = String(body.targetUid || '').trim();
      if (!targetUid) return res.status(400).json({ error: 'MISSING_TARGET_UID' });

      // Read ONLY administrative summary + billing + moderation counts — NEVER /users health profile
      const [summaryDoc, subDoc, txSnap, reportsSnap, aiCountSnap] = await Promise.all([
        db.collection('adminUserSummaries').doc(targetUid).get(),
        db.collection('subscriptions').doc(targetUid).get(),
        db.collection('paymentTransactions').where('userId', '==', targetUid).limit(10).get(),
        db.collection('reports').where('targetOwnerId', '==', targetUid).limit(10).get(),
        db.collection('aiUsageLogs').where('userId', '==', targetUid).count().get(),
      ]);

      if (!summaryDoc.exists) {
        return res.status(404).json({ error: 'USER_SUMMARY_NOT_FOUND' });
      }
      const sd = summaryDoc.data()!;
      return res.status(200).json({
        user: {
          uid: targetUid,
          displayName: String(sd.displayName || ''),
          email: String(sd.email || ''),
          accountStatus: String(sd.accountStatus || 'ACTIVE'),
          adminRole: String(sd.adminRole || 'MEMBER'),
          subscriptionStatus: String(sd.subscriptionStatus || 'FREE'),
          subscriptionPlan: String(sd.subscriptionPlan || 'NONE'),
          banReason: String(sd.banReason || ''),
          suspendedUntilIso: toIso(sd.suspendedUntil),
          createdAtIso: toIso(sd.createdAt),
          updatedAtIso: toIso(sd.updatedAt),
        },
        subscription: subDoc.exists
          ? {
              plan: String(subDoc.get('plan') || 'NONE'),
              status: String(subDoc.get('status') || 'FREE'),
              expiresAtIso: toIso(subDoc.get('expiresAt')),
            }
          : null,
        transactions: txSnap.docs.map((d) => ({
          id: d.id,
          plan: String(d.get('plan') || ''),
          amountJod: Number(d.get('amountJod') || 0),
          status: String(d.get('status') || 'PENDING'),
          createdAtIso: toIso(d.get('createdAt')),
        })),
        reportsCount: reportsSnap.size,
        recentAiRequestsCount: Number(aiCountSnap.data().count || 0),
      });
    }

    if (action === 'setUserStatus') {
      if (!isOperationalAdminClaims(caller)) {
        return res.status(403).json({ error: 'FORBIDDEN: Operational admin required' });
      }
      const targetUid = String(body.targetUid || '').trim();
      const status = String(body.status || '').trim().toUpperCase();
      const reason = String(body.reason || '').trim().slice(0, 300);
      const suspendHours = Number(body.suspendHours || 72);

      if (!targetUid || !['ACTIVE', 'SUSPENDED', 'BANNED'].includes(status)) {
        return res.status(400).json({ error: 'INVALID_STATUS_PAYLOAD' });
      }
      if (targetUid === caller.uid && status !== 'ACTIVE') {
        return res.status(403).json({ error: 'CANNOT_SUSPEND_SELF' });
      }

      const targetAuthUser = await adm.auth().getUser(targetUid);
      if ((targetAuthUser.email || '').toLowerCase() === SUPER_ADMIN_EMAIL) {
        return res.status(403).json({ error: 'CANNOT_SUSPEND_OR_BAN_PRIMARY_OWNER' });
      }

      const now = new Date();
      const suspendedUntil =
        status === 'SUSPENDED'
          ? new Date(now.getTime() + Math.max(1, Math.min(24 * 365, suspendHours)) * 3600 * 1000)
          : null;
      const banReason = status === 'ACTIVE' ? '' : reason;

      const batch = db.batch();
      batch.set(
        db.collection('adminUserSummaries').doc(targetUid),
        {
          userId: targetUid,
          email: targetAuthUser.email || '',
          displayName: targetAuthUser.displayName || 'Member',
          accountStatus: status,
          suspendedUntil,
          banReason,
          updatedAt: adm.firestore.FieldValue.serverTimestamp(),
        },
        { merge: true }
      );
      batch.set(
        db.collection('users').doc(targetUid),
        {
          accountStatus: status,
          suspendedUntil,
          banReason,
          updatedAt: adm.firestore.FieldValue.serverTimestamp(),
        },
        { merge: true }
      );
      batch.set(db.collection('auditLogs').doc(), {
        actorId: caller.uid,
        action: `USER_STATUS_${status}`,
        targetType: 'USER',
        targetId: targetUid,
        details: reason || `Status set to ${status} by ${normalizeAdminRole(caller)}`,
        createdAt: adm.firestore.FieldValue.serverTimestamp(),
      });
      await batch.commit();

      await adm.auth().updateUser(targetUid, { disabled: status === 'BANNED' });
      if (status !== 'ACTIVE') {
        await adm.auth().revokeRefreshTokens(targetUid);
      }

      await recordSystemEvent({
        eventType: `ACCOUNT_${status}`,
        severity: status === 'ACTIVE' ? 'INFO' : 'WARN',
        message: `Account ${targetUid} marked ${status}: ${reason || 'No reason provided'}`,
        actorId: caller.uid,
      });

      return res.status(200).json({ ok: true, targetUid, accountStatus: status });
    }

    if (action === 'moderateContent') {
      if (!isModeratorClaims(caller)) {
        return res.status(403).json({ error: 'FORBIDDEN: Moderator role required' });
      }
      const reportId = String(body.reportId || '').trim();
      const targetType = String(body.targetType || '').trim().toUpperCase();
      const targetId = String(body.targetId || '').trim();
      const postId = String(body.postId || '').trim();
      const hideTarget = Boolean(body.hideTarget);
      const resolutionStatus = String(body.resolutionStatus || 'RESOLVED').trim().toUpperCase();

      if (!['RESOLVED', 'DISMISSED', 'OPEN'].includes(resolutionStatus)) {
        return res.status(400).json({ error: 'INVALID_RESOLUTION_STATUS' });
      }
      if (targetId && targetType === 'COMMENT' && !postId) {
        return res.status(400).json({ error: 'MISSING_POST_ID' });
      }

      const batch = db.batch();
      if (reportId) {
        batch.update(db.collection('reports').doc(reportId), {
          status: resolutionStatus,
          reviewedBy: caller.uid,
          updatedAt: adm.firestore.FieldValue.serverTimestamp(),
        });
      }
      if (targetId && targetType === 'POST') {
        batch.update(db.collection('communityPosts').doc(targetId), {
          hidden: hideTarget,
          updatedAt: adm.firestore.FieldValue.serverTimestamp(),
        });
      } else if (targetId && targetType === 'COMMENT') {
        batch.update(
          db.collection('communityPosts').doc(postId).collection('comments').doc(targetId),
          {
            hidden: hideTarget,
            updatedAt: adm.firestore.FieldValue.serverTimestamp(),
          }
        );
      }
      batch.set(db.collection('auditLogs').doc(), {
        actorId: caller.uid,
        action: hideTarget ? `HIDE_${targetType || 'CONTENT'}` : `MODERATE_${resolutionStatus}`,
        targetType: targetType || 'REPORT',
        targetId: targetId || reportId,
        details: `Resolution ${resolutionStatus}, hide=${hideTarget}`,
        createdAt: adm.firestore.FieldValue.serverTimestamp(),
      });
      await batch.commit();

      return res.status(200).json({ ok: true });
    }

    if (action === 'verifyTransaction') {
      if (!isOperationalAdminClaims(caller)) {
        return res.status(403).json({ error: 'FORBIDDEN' });
      }
      const tranRef = String(body.tranRef || '').trim();
      if (!tranRef) return res.status(400).json({ error: 'MISSING_TRAN_REF' });

      const serverKey = process.env.PAYTABS_SERVER_KEY;
      const profileId = process.env.PAYTABS_PROFILE_ID;
      if (!serverKey || !profileId) {
        return res.status(503).json({ error: 'PAYTABS_NOT_CONFIGURED_ON_SERVER' });
      }

      const txRef = db.collection('paymentTransactions').doc(tranRef);
      const txSnap = await txRef.get();
      if (!txSnap.exists) return res.status(404).json({ error: 'TRANSACTION_NOT_FOUND' });
      const tx = txSnap.data()!;

      const baseUrl = (process.env.PAYTABS_BASE_URL || 'https://secure-jordan.paytabs.com').replace(/\/$/, '');
      const queryUrl = process.env.PAYTABS_QUERY_URL || `${baseUrl}/payment/query`;

      const controller = new AbortController();
      const timer = setTimeout(() => controller.abort(), 15_000);
      let verified: any;
      try {
        const queryResp = await fetch(queryUrl, {
          method: 'POST',
          headers: { Authorization: serverKey, 'Content-Type': 'application/json' },
          body: JSON.stringify({ profile_id: Number(profileId), tran_ref: tranRef }),
          signal: controller.signal,
        });
        verified = await queryResp.json();
      } finally {
        clearTimeout(timer);
      }

      const expectedAmount = Number(tx.amountJod || 0);
      const check = validatePayTabsQueryResult({
        expectedTranRef: tranRef,
        expectedCartId: tx.cartId ? String(tx.cartId) : undefined,
        expectedAmountJod: expectedAmount,
        verifiedPayload: verified,
      });

      const finalStatus = check.valid ? 'PAID' : 'FAILED';
      const now = new Date();
      await db.runTransaction(async (t) => {
        t.update(txRef, {
          status: finalStatus,
          verificationReason: check.reason,
          verifiedAt: now,
        });
        if (check.valid && tx.userId) {
          const uid = String(tx.userId);
          const plan = String(tx.plan || 'MONTHLY').toUpperCase();
          const subRef = db.collection('subscriptions').doc(uid);
          const existingSub = await t.get(subRef);
          const expRaw = existingSub.exists ? existingSub.get('expiresAt') : null;
          const existingExp = expRaw && typeof expRaw.toDate === 'function' ? expRaw.toDate() : null;
          const expiresAt = computeNextExpiryDate(now, existingExp, plan);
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
          t.set(
            db.collection('users').doc(uid),
            {
              subscriptionStatus: 'ACTIVE',
              subscriptionPlan: plan,
              updatedAt: now,
            },
            { merge: true }
          );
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
            { subscriptionTier: plan, updatedAt: now },
            { merge: true }
          );
        }
        t.set(db.collection('auditLogs').doc(), {
          actorId: caller.uid,
          action: `ADMIN_VERIFY_TX_${finalStatus}`,
          targetType: 'PAYMENT_TRANSACTION',
          targetId: tranRef,
          details: check.reason,
          createdAt: adm.firestore.FieldValue.serverTimestamp(),
        });
      });

      return res.status(200).json({ ok: true, tranRef, status: finalStatus, reason: check.reason });
    }

    if (action === 'reviewRefundRequest') {
      if (!isOperationalAdminClaims(caller)) {
        return res.status(403).json({ error: 'FORBIDDEN' });
      }
      const refundId = String(body.refundId || '').trim();
      const decision = String(body.decision || '').trim().toUpperCase();
      const adminNote = String(body.adminNote || '').trim().slice(0, 400);
      if (!refundId || !['APPROVED', 'REJECTED'].includes(decision)) {
        return res.status(400).json({ error: 'INVALID_REFUND_DECISION' });
      }

      const refDoc = db.collection('refundRequests').doc(refundId);
      const refundSnap = await refDoc.get();
      if (!refundSnap.exists) return res.status(404).json({ error: 'REFUND_NOT_FOUND' });
      const refundData = refundSnap.data()!;

      if (decision === 'REJECTED') {
        const rejectOutcome = await db.runTransaction(async (t) => {
          const fresh = await t.get(refDoc);
          const currentStatus = String(fresh.get('status') || '').toUpperCase();
          if (currentStatus !== 'PENDING') {
            return { ok: false, reason: `REFUND_ALREADY_${currentStatus}` };
          }
          t.update(refDoc, {
            status: 'REJECTED',
            adminNote,
            reviewedBy: caller.uid,
            reviewedAt: adm.firestore.FieldValue.serverTimestamp(),
            updatedAt: adm.firestore.FieldValue.serverTimestamp(),
          });
          t.set(db.collection('auditLogs').doc(), {
            actorId: caller.uid,
            action: 'REFUND_REJECTED',
            targetType: 'REFUND_REQUEST',
            targetId: refundId,
            details: adminNote || 'Refund request rejected',
            createdAt: adm.firestore.FieldValue.serverTimestamp(),
          });
          return { ok: true, reason: 'REJECTED' };
        });
        if (!rejectOutcome.ok) {
          return res.status(409).json({ error: rejectOutcome.reason });
        }
        return res.status(200).json({ ok: true, refundId, status: 'REJECTED' });
      }

      // --- APPROVED: Real PayTabs Refund Execution Required ---
      const serverKey = (process.env.PAYTABS_SERVER_KEY || '').trim();
      const profileId = (process.env.PAYTABS_PROFILE_ID || '').trim();
      if (!serverKey || !profileId) {
        return res.status(503).json({
          error: 'PAYTABS_NOT_CONFIGURED_ON_SERVER',
          message: 'PayTabs server credentials are required to issue a verified gateway refund.',
        });
      }

      const txId = String(refundData.transactionId || '').trim();
      if (!txId) {
        return res.status(400).json({ error: 'MISSING_ORIGINAL_TRANSACTION_ID' });
      }

      const txRef = db.collection('paymentTransactions').doc(txId);
      const txSnap = await txRef.get();
      const txData = txSnap.exists ? txSnap.data()! : null;

      const eligibility = validateRefundEligibility({
        refundStatus: String(refundData.status || ''),
        refundTranRef: refundData.refundTranRef ? String(refundData.refundTranRef) : '',
        refundAmountJod: Number(refundData.amountJod || 0),
        transactionExists: txSnap.exists,
        transactionStatus: txData ? String(txData.status || '') : undefined,
        transactionCurrency: txData ? String(txData.currency || 'JOD') : undefined,
        transactionAmountJod: txData ? Number(txData.amountJod || 0) : undefined,
        paytabsTranRef: txData ? String(txData.paytabsTranRef || txId) : undefined,
        refundOwnerUid: String(refundData.userId || ''),
        transactionOwnerUid: txData ? String(txData.userId || '') : undefined,
      });

      if (eligibility.idempotent) {
        return res.status(200).json({
          ok: true,
          idempotent: true,
          refundId,
          status: 'APPROVED',
          refundTranRef: String(refundData.refundTranRef || ''),
        });
      }

      if (!eligibility.eligible) {
        return res.status(422).json({ error: eligibility.reason });
      }

      // Prevent concurrent double-refund race via atomic in-flight marker
      const now = new Date();
      try {
        await db.runTransaction(async (t) => {
          const freshRef = await t.get(refDoc);
          const freshTx = await t.get(txRef);
          if (String(freshRef.get('status') || '').toUpperCase() === 'APPROVED') {
            throw new Error('IDEMPOTENT_ALREADY_APPROVED');
          }
          if (String(freshTx.get('status') || '').toUpperCase() === 'REFUNDED') {
            throw new Error('TRANSACTION_ALREADY_REFUNDED');
          }
          const lockUntil = Number(freshRef.get('refundProcessingUntilMs') || 0);
          if (lockUntil > Date.now()) {
            throw new Error('REFUND_IN_PROGRESS');
          }
          t.update(refDoc, {
            refundProcessingUntilMs: Date.now() + 30_000,
          });
        });
      } catch (lockErr: any) {
        const m = String(lockErr?.message || '');
        if (m === 'IDEMPOTENT_ALREADY_APPROVED') {
          return res.status(200).json({
            ok: true,
            idempotent: true,
            refundId,
            status: 'APPROVED',
            refundTranRef: String(refundData.refundTranRef || ''),
          });
        }
        return res.status(409).json({ error: m || 'REFUND_CONFLICT' });
      }

      const originalTranRef = String(txData!.paytabsTranRef || txId).trim();
      const refundAmountJod = Number(refundData.amountJod || txData!.amountJod || 0);
      const baseUrl = (process.env.PAYTABS_BASE_URL || 'https://secure-jordan.paytabs.com').replace(/\/$/, '');
      const refundUrl = process.env.PAYTABS_API_URL || `${baseUrl}/payment/request`;

      const refundPayload = buildPayTabsRefundPayload({
        profileId,
        originalTranRef,
        cartId: String(txData!.cartId || `rf_${txId}`),
        amountJod: refundAmountJod,
        description: adminNote || String(refundData.reason || 'Nawashef Subscription Refund'),
      });

      const controller = new AbortController();
      const timer = setTimeout(() => controller.abort(), 15_000);
      let gatewayJson: any = null;
      let gatewayOk = false;
      try {
        const gwResp = await fetch(refundUrl, {
          method: 'POST',
          headers: {
            Authorization: serverKey,
            'Content-Type': 'application/json',
          },
          body: JSON.stringify(refundPayload),
          signal: controller.signal,
        });
        gatewayOk = gwResp.ok;
        gatewayJson = await gwResp.json().catch(() => null);
      } catch (fetchErr: any) {
        await refDoc.update({
          refundProcessingUntilMs: 0,
          lastGatewayError: String(fetchErr?.message || 'GATEWAY_NETWORK_ERROR').slice(0, 200),
          updatedAt: adm.firestore.FieldValue.serverTimestamp(),
        });
        await recordApiError({
          endpoint: '/api/admin/actions#refund',
          statusCode: 502,
          errorCode: String(fetchErr?.message || 'PAYTABS_REFUND_NETWORK_ERROR'),
          userId: caller.uid,
        });
        return res.status(502).json({
          error: 'PAYTABS_REFUND_NETWORK_ERROR',
          message: String(fetchErr?.message || 'Failed contacting PayTabs refund endpoint'),
        });
      } finally {
        clearTimeout(timer);
      }

      const verification = validatePayTabsRefundResult({
        expectedOriginalTranRef: originalTranRef,
        expectedAmountJod: refundAmountJod,
        gatewayPayload: gatewayJson,
      });

      if (!gatewayOk || !verification.approved) {
        await refDoc.update({
          refundProcessingUntilMs: 0,
          lastGatewayError: verification.reason.slice(0, 200),
          updatedAt: adm.firestore.FieldValue.serverTimestamp(),
        });
        await recordApiError({
          endpoint: '/api/admin/actions#refund',
          statusCode: 502,
          errorCode: verification.reason,
          userId: caller.uid,
        });
        await recordSystemEvent({
          eventType: 'REFUND_GATEWAY_REJECTED',
          severity: 'ERROR',
          message: `PayTabs rejected refund ${refundId} (${originalTranRef}): ${verification.reason}`,
          actorId: caller.uid,
        });
        return res.status(502).json({
          error: 'PAYTABS_REFUND_FAILED',
          reason: verification.reason,
        });
      }

      // ONLY after PayTabs confirmed approval ('A'), atomically finalize Firestore ledger + subscription + audit trail
      const targetUid = String(txData!.userId || refundData.userId || '');
      await db.runTransaction(async (t) => {
        t.update(refDoc, {
          status: 'APPROVED',
          refundTranRef: verification.refundTranRef,
          refundedAt: now,
          adminNote,
          reviewedBy: caller.uid,
          reviewedAt: adm.firestore.FieldValue.serverTimestamp(),
          refundProcessingUntilMs: 0,
          lastGatewayError: '',
          updatedAt: adm.firestore.FieldValue.serverTimestamp(),
        });
        t.update(txRef, {
          status: 'REFUNDED',
          refundTranRef: verification.refundTranRef,
          refundedAmountJod: refundAmountJod,
          refundedAt: now,
          refundedBy: caller.uid,
          updatedAt: now,
        });

        if (targetUid) {
          const subRef = db.collection('subscriptions').doc(targetUid);
          const subSnap = await t.get(subRef);
          if (subSnap.exists && String(subSnap.get('transactionRef') || '') === txId) {
            t.update(subRef, {
              status: 'CANCELLED',
              updatedAt: now,
            });
            t.set(
              db.collection('users').doc(targetUid),
              { subscriptionStatus: 'CANCELLED', updatedAt: now },
              { merge: true }
            );
            t.set(
              db.collection('adminUserSummaries').doc(targetUid),
              { subscriptionStatus: 'CANCELLED', updatedAt: now },
              { merge: true }
            );
            t.set(
              db.collection('publicProfiles').doc(targetUid),
              { subscriptionTier: 'FREE', updatedAt: now },
              { merge: true }
            );
          }
        }

        t.set(db.collection('auditLogs').doc(), {
          actorId: caller.uid,
          action: 'REFUND_APPROVED_PAYTABS',
          targetType: 'REFUND_REQUEST',
          targetId: refundId,
          details: `PayTabs refund ${verification.refundTranRef} (${refundAmountJod} JOD). ${adminNote}`.slice(0, 480),
          createdAt: adm.firestore.FieldValue.serverTimestamp(),
        });
      });

      await recordSystemEvent({
        eventType: 'REFUND_EXECUTED',
        severity: 'INFO',
        message: `Refund ${refundId} executed on PayTabs (${verification.refundTranRef}) for ${refundAmountJod} JOD`,
        actorId: caller.uid,
      });

      return res.status(200).json({
        ok: true,
        refundId,
        status: 'APPROVED',
        refundTranRef: verification.refundTranRef,
        amountJod: refundAmountJod,
      });
    }

    if (action === 'broadcastNotification') {
      if (!isOperationalAdminClaims(caller)) {
        return res.status(403).json({ error: 'FORBIDDEN' });
      }
      const titleAr = String(body.titleAr || '').trim().slice(0, 120);
      const titleEn = String(body.titleEn || '').trim().slice(0, 120);
      const messageAr = String(body.messageAr || '').trim().slice(0, 500);
      const messageEn = String(body.messageEn || '').trim().slice(0, 500);
      if ((!titleAr && !titleEn) || (!messageAr && !messageEn)) {
        return res.status(400).json({ error: 'EMPTY_BROADCAST_CONTENT' });
      }

      const broadcastRef = db.collection('globalBroadcasts').doc();
      await broadcastRef.set({
        titleAr: titleAr || titleEn,
        titleEn: titleEn || titleAr,
        messageAr: messageAr || messageEn,
        messageEn: messageEn || messageAr,
        createdBy: caller.uid,
        createdAt: adm.firestore.FieldValue.serverTimestamp(),
      });

      // Cursor-paginated fan-out across all registered accounts via adminUserSummaries (with users fallback projection)
      const summariesPage = await paginateQueryDocs(
        db.collection('adminUserSummaries').orderBy(adm.firestore.FieldPath.documentId()),
        500,
        40
      );
      const uidSet = new Set<string>(summariesPage.docs.map((d) => d.id));
      if (uidSet.size === 0) {
        const usersPage = await paginateQueryDocs(
          db.collection('users').select('createdAt').orderBy(adm.firestore.FieldPath.documentId()),
          500,
          40
        );
        usersPage.docs.forEach((d) => uidSet.add(d.id));
      }

      const allUids = Array.from(uidSet);
      for (let i = 0; i < allUids.length; i += 400) {
        const chunk = allUids.slice(i, i + 400);
        const batch = db.batch();
        chunk.forEach((uid) => {
          batch.set(db.collection('users').doc(uid).collection('notifications').doc(), {
            userId: uid,
            type: 'SYSTEM',
            title: titleAr || titleEn,
            body: messageAr || messageEn,
            readFlag: false,
            actorId: caller.uid,
            createdAt: adm.firestore.FieldValue.serverTimestamp(),
          });
        });
        await batch.commit();
      }

      await db.collection('auditLogs').add({
        actorId: caller.uid,
        action: 'GLOBAL_BROADCAST_SENT',
        targetType: 'BROADCAST',
        targetId: broadcastRef.id,
        details: `Delivered to ${allUids.length} user inboxes`,
        createdAt: adm.firestore.FieldValue.serverTimestamp(),
      });

      await recordSystemEvent({
        eventType: 'GLOBAL_BROADCAST',
        severity: 'INFO',
        message: `Broadcast ${broadcastRef.id} sent to ${allUids.length} accounts`,
        actorId: caller.uid,
      });

      return res.status(200).json({ ok: true, broadcastId: broadcastRef.id, recipientsCount: allUids.length });
    }

    return res.status(400).json({ error: 'UNKNOWN_ADMIN_ACTION' });
  } catch (err: any) {
    const msg = String(err?.message || 'ADMIN_ACTION_ERROR');
    const code = msg.startsWith('UNAUTHORIZED') ? 401 : 500;
    await recordApiError({
      endpoint: '/api/admin/actions',
      statusCode: code,
      errorCode: msg,
      userId: callerUid,
    });
    return res.status(code).json({ error: msg });
  }
}
