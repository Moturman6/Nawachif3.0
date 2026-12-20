import crypto from 'node:crypto';
import type { VercelRequest, VercelResponse } from '@vercel/node';
import {
  applyApiSecurityHeaders,
  checkRateLimit,
  extractClientIp,
  getFirebaseAdmin,
  getFirestoreDb,
  isSuperAdminClaims,
  normalizeAdminRole,
  recordApiError,
  recordSystemEvent,
  verifyBearerUser,
} from '../_firebaseAdmin.js';
import {
  type AdminRole,
  SUPER_ADMIN_EMAIL,
  VALID_ADMIN_ROLES,
  buildCustomClaimsForRole,
  canCallerAssignRole,
  isAllowedBootstrapOwner,
} from '../_adminRbac.js';

function timingSafeMatch(provided: string, expected: string): boolean {
  const a = Buffer.from(provided, 'utf8');
  const b = Buffer.from(expected, 'utf8');
  if (a.length === 0 || a.length !== b.length) return false;
  return crypto.timingSafeEqual(a, b);
}

export default async function handler(req: VercelRequest, res: VercelResponse) {
  applyApiSecurityHeaders(res);

  if (req.method !== 'POST') {
    return res.status(405).json({ error: 'METHOD_NOT_ALLOWED' });
  }

  let callerUidForLog: string | undefined;
  try {
    const ip = extractClientIp(req);
    const caller = await verifyBearerUser(req);
    callerUidForLog = caller.uid;

    if (!(await checkRateLimit(`admin_claim:${caller.uid}:${ip}`, 10, 60_000))) {
      return res.status(429).json({ error: 'RATE_LIMITED' });
    }

    if (caller.email_verified !== true) {
      return res.status(403).json({ error: 'FORBIDDEN: Verified email required' });
    }

    const body = typeof req.body === 'object' && req.body !== null ? req.body : {};
    const targetUid = typeof body.targetUid === 'string' && body.targetUid.trim().length > 0
      ? body.targetUid.trim()
      : caller.uid;

    if (!/^[a-zA-Z0-9_-]{1,128}$/.test(targetUid)) {
      return res.status(400).json({ error: 'INVALID_PAYLOAD: Invalid targetUid' });
    }

    const adm = getFirebaseAdmin();
    const db = getFirestoreDb();
    const bootstrapSecret = process.env.ADMIN_BOOTSTRAP_SECRET || '';
    const providedSecret = String(req.headers['x-admin-bootstrap-secret'] || '');
    const hasBootstrapHeader = providedSecret.length > 0;

    const callerRole = normalizeAdminRole(caller);
    const callerIsVerifiedSuperAdmin = isSuperAdminClaims(caller);

    let desiredRole: AdminRole | null = null;
    if (typeof body.role === 'string' && VALID_ADMIN_ROLES.includes(body.role.trim().toUpperCase() as AdminRole)) {
      desiredRole = body.role.trim().toUpperCase() as AdminRole;
    } else if (typeof body.admin === 'boolean') {
      desiredRole = body.admin ? 'ADMIN' : 'MEMBER';
    }

    const bootstrapDocRef = db.collection('systemConfig').doc('adminBootstrap');
    let usedBootstrap = false;

    if (!callerIsVerifiedSuperAdmin && callerRole !== 'ADMIN' && hasBootstrapHeader) {
      // Strictly one-time self-bootstrap exclusively for the verified primary owner
      if (
        bootstrapSecret.length < 16 ||
        !timingSafeMatch(providedSecret, bootstrapSecret) ||
        !isAllowedBootstrapOwner(caller.email, caller.email_verified, process.env.ADMIN_ALLOWED_EMAILS)
      ) {
        await recordApiError({
          endpoint: '/api/admin/set-claim',
          statusCode: 403,
          errorCode: 'INVALID_BOOTSTRAP_CREDENTIALS',
          userId: caller.uid,
        });
        return res.status(403).json({ error: 'FORBIDDEN: Invalid owner bootstrap credentials' });
      }
      if (targetUid !== caller.uid) {
        return res.status(403).json({ error: 'FORBIDDEN: Bootstrap can only elevate the verified owner session itself' });
      }

      const lockResult = await db.runTransaction(async (t) => {
        const snap = await t.get(bootstrapDocRef);
        if (snap.exists && snap.get('completed') === true && snap.get('ownerUid') !== caller.uid) {
          return { lockedByOther: true as const };
        }
        if (snap.exists && snap.get('completed') === true && snap.get('ownerUid') === caller.uid) {
          // Owner may re-sync their own SUPER_ADMIN claim only if needed, keeping same ownerUid locked
          t.set(
            bootstrapDocRef,
            {
              completed: true,
              ownerUid: caller.uid,
              ownerEmail: SUPER_ADMIN_EMAIL,
              lastSyncedAt: adm.firestore.FieldValue.serverTimestamp(),
            },
            { merge: true }
          );
          return { lockedByOther: false as const };
        }
        t.set(bootstrapDocRef, {
          completed: true,
          ownerUid: caller.uid,
          ownerEmail: SUPER_ADMIN_EMAIL,
          lockedAt: adm.firestore.FieldValue.serverTimestamp(),
          lastSyncedAt: adm.firestore.FieldValue.serverTimestamp(),
        });
        return { lockedByOther: false as const };
      });

      if (lockResult.lockedByOther) {
        return res.status(409).json({ error: 'BOOTSTRAP_ALREADY_COMPLETED' });
      }
      desiredRole = 'SUPER_ADMIN';
      usedBootstrap = true;
    } else if (!callerIsVerifiedSuperAdmin && callerRole !== 'ADMIN') {
      return res.status(403).json({ error: 'FORBIDDEN: SUPER_ADMIN or ADMIN custom claim required' });
    }

    if (!desiredRole) {
      return res.status(400).json({ error: 'INVALID_PAYLOAD: Expected valid role or boolean admin' });
    }

    const targetUser = await adm.auth().getUser(targetUid);
    const existingClaims = targetUser.customClaims || {};
    const targetCurrentRole = normalizeAdminRole({
      ...existingClaims,
      email: targetUser.email,
      email_verified: targetUser.emailVerified,
    });

    if (!usedBootstrap) {
      const authCheck = canCallerAssignRole({
        callerRole,
        callerIsVerifiedSuperAdmin,
        targetEmail: targetUser.email,
        desiredRole,
        targetCurrentRole,
      });
      if (!authCheck.allowed) {
        await recordApiError({
          endpoint: '/api/admin/set-claim',
          statusCode: 403,
          errorCode: authCheck.reason,
          userId: caller.uid,
        });
        return res.status(403).json({ error: `FORBIDDEN: ${authCheck.reason}` });
      }
    }

    const updatedClaims = buildCustomClaimsForRole(existingClaims, desiredRole);
    await adm.auth().setCustomUserClaims(targetUid, updatedClaims);
    if (!usedBootstrap && targetUid !== caller.uid) {
      await adm.auth().revokeRefreshTokens(targetUid);
    }

    await db.collection('users').doc(targetUid).set(
      {
        adminRole: desiredRole,
        updatedAt: adm.firestore.FieldValue.serverTimestamp(),
      },
      { merge: true }
    );
    await db.collection('adminUserSummaries').doc(targetUid).set(
      {
        userId: targetUid,
        email: targetUser.email || '',
        displayName: targetUser.displayName || 'Member',
        adminRole: desiredRole,
        updatedAt: adm.firestore.FieldValue.serverTimestamp(),
      },
      { merge: true }
    );

    await db.collection('auditLogs').add({
      actorId: caller.uid,
      action: `SET_ADMIN_ROLE_${desiredRole}`,
      targetType: 'USER',
      targetId: targetUid,
      details: `Role changed from ${targetCurrentRole} to ${desiredRole} via ${usedBootstrap ? 'owner_bootstrap' : callerRole}`,
      createdAt: adm.firestore.FieldValue.serverTimestamp(),
    });

    await recordSystemEvent({
      eventType: 'ADMIN_ROLE_UPDATED',
      severity: 'INFO',
      message: `${targetUid} set to ${desiredRole} by ${caller.uid}`,
      actorId: caller.uid,
    });

    return res.status(200).json({
      ok: true,
      targetUid,
      admin: updatedClaims.admin,
      adminRole: desiredRole,
    });
  } catch (err: any) {
    const msg = err?.message || 'INTERNAL_ERROR';
    if (msg.startsWith('UNAUTHORIZED')) {
      return res.status(401).json({ error: msg });
    }
    await recordApiError({
      endpoint: '/api/admin/set-claim',
      statusCode: 500,
      errorCode: msg,
      userId: callerUidForLog,
    });
    return res.status(500).json({ error: 'FAILED_TO_SET_CLAIM' });
  }
}
