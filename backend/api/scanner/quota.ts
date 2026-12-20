import type { VercelRequest, VercelResponse } from '@vercel/node';
import crypto from 'node:crypto';
import {
  applyApiSecurityHeaders,
  checkRateLimit,
  extractClientIp,
  getFirestoreDb,
  recordApiError,
  verifyBearerUser,
} from '../_firebaseAdmin.js';
import { isSubscriptionActiveAt } from '../_paytabs.js';
import {
  canRefundScannerToken,
  computeNextScannerAllowedAt,
  evaluateScannerQuotaState,
} from '../_scannerQuota.js';

function timestampToMs(value: any): number | null {
  if (!value) return null;
  if (typeof value.toMillis === 'function') return value.toMillis();
  if (typeof value.toDate === 'function') return value.toDate().getTime();
  if (value instanceof Date) return value.getTime();
  return null;
}

function toIsoOrNull(ms: number | null | undefined): string | null {
  if (!ms || !Number.isFinite(ms)) return null;
  return new Date(ms).toISOString();
}

export default async function handler(req: VercelRequest, res: VercelResponse) {
  applyApiSecurityHeaders(res);

  if (req.method !== 'GET' && req.method !== 'POST') {
    return res.status(405).json({ error: 'METHOD_NOT_ALLOWED' });
  }

  let userIdForLog: string | undefined;
  try {
    const ip = extractClientIp(req);
    const user = await verifyBearerUser(req);
    userIdForLog = user.uid;

    if (!(await checkRateLimit(`scanner_quota:${user.uid}:${ip}`, 30, 60_000))) {
      return res.status(429).json({ error: 'RATE_LIMITED' });
    }

    const action = req.method === 'GET' ? 'status' : String(req.body?.action || 'status').toLowerCase();
    const db = getFirestoreDb();
    const nowMs = Date.now();
    const nowDate = new Date(nowMs);

    const subSnap = await db.collection('subscriptions').doc(user.uid).get();
    const subData = subSnap.exists ? subSnap.data() : null;
    const expRaw = subData?.expiresAt;
    const expDate = expRaw && typeof expRaw.toDate === 'function' ? expRaw.toDate() : null;
    const isPremium = Boolean(subData && isSubscriptionActiveAt(String(subData.status || ''), expDate, nowDate));

    const usageRef = db.collection('scannerUsage').doc(user.uid);

    if (action === 'status') {
      if (isPremium) {
        return res.status(200).json({
          allowed: true,
          canScan: true,
          remainingFreeScans: 999999,
          isPremium: true,
          remainingSeconds: 0,
          nextAllowedAtMs: null,
          nextResetAt: null,
        });
      }
      const usageSnap = await usageRef.get();
      const usage = usageSnap.exists ? usageSnap.data() : null;
      const status = evaluateScannerQuotaState({
        lastUsedAtMs: timestampToMs(usage?.lastUsedAt),
        nextAllowedAtMs: timestampToMs(usage?.nextAllowedAt),
        isPremium: false,
        nowMs,
      });
      return res.status(200).json({
        ...status,
        canScan: status.allowed,
        remainingFreeScans: status.allowed ? 1 : 0,
        nextResetAt: status.allowed ? null : toIsoOrNull(status.nextAllowedAtMs),
      });
    }

    if (action === 'reserve') {
      if (isPremium) {
        return res.status(200).json({
          allowed: true,
          canScan: true,
          remainingFreeScans: 999999,
          isPremium: true,
          remainingSeconds: 0,
          nextAllowedAtMs: null,
          nextResetAt: null,
          scanToken: `premium_${crypto.randomUUID()}`,
        });
      }

      const scanToken = crypto.randomUUID();
      const result = await db.runTransaction(async (t) => {
        const usageSnap = await t.get(usageRef);
        const existing = usageSnap.exists ? usageSnap.data() : null;
        const currentStatus = evaluateScannerQuotaState({
          lastUsedAtMs: timestampToMs(existing?.lastUsedAt),
          nextAllowedAtMs: timestampToMs(existing?.nextAllowedAt),
          isPremium: false,
          nowMs,
        });
        if (!currentStatus.allowed) {
          return { reserved: false as const, status: currentStatus, token: null };
        }

        const nextAllowedMs = computeNextScannerAllowedAt(nowMs);
        t.set(usageRef, {
          userId: user.uid,
          lastUsedAt: nowDate,
          nextAllowedAt: new Date(nextAllowedMs),
          prevLastUsedAt: existing?.lastUsedAt || null,
          prevNextAllowedAt: existing?.nextAllowedAt || null,
          pendingScanToken: scanToken,
          refunded: false,
          updatedAt: nowDate,
        });

        return {
          reserved: true as const,
          status: {
            allowed: true,
            isPremium: false,
            remainingSeconds: 24 * 60 * 60,
            nextAllowedAtMs: nextAllowedMs,
          },
          token: scanToken,
        };
      });

      if (!result.reserved) {
        return res.status(429).json({
          error: 'SCANNER_DAILY_LIMIT_REACHED',
          ...result.status,
          canScan: false,
          remainingFreeScans: 0,
          nextResetAt: toIsoOrNull(result.status.nextAllowedAtMs),
        });
      }

      return res.status(200).json({
        ...result.status,
        canScan: false,
        remainingFreeScans: 0,
        nextResetAt: toIsoOrNull(result.status.nextAllowedAtMs),
        scanToken: result.token,
      });
    }

    if (action === 'refund') {
      const scanToken = String(req.body?.scanToken || '').trim();
      if (!scanToken) {
        return res.status(400).json({ ok: false, refunded: false, error: 'MISSING_SCAN_TOKEN' });
      }
      const refunded = await db.runTransaction(async (t) => {
        const usageSnap = await t.get(usageRef);
        if (!usageSnap.exists) return false;
        const existing = usageSnap.data()!;
        if (
          !canRefundScannerToken({
            storedToken: existing.pendingScanToken,
            requestedToken: scanToken,
            alreadyRefunded: Boolean(existing.refunded),
          })
        ) {
          return false;
        }
        t.update(usageRef, {
          lastUsedAt: existing.prevLastUsedAt || null,
          nextAllowedAt: existing.prevNextAllowedAt || nowDate,
          refunded: true,
          updatedAt: nowDate,
        });
        return true;
      });
      return res.status(200).json({ ok: refunded, refunded });
    }

    return res.status(400).json({ error: 'INVALID_ACTION' });
  } catch (err: any) {
    const msg = String(err?.message || '');
    const code = msg.startsWith('UNAUTHORIZED') ? 401 : 500;
    await recordApiError({
      endpoint: '/api/scanner/quota',
      statusCode: code,
      errorCode: msg || 'SCANNER_QUOTA_ERROR',
      userId: userIdForLog,
    });
    return res.status(code).json({ error: msg || 'SCANNER_QUOTA_ERROR' });
  }
}
