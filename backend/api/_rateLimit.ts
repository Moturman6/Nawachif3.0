import crypto from 'node:crypto';
import type admin from 'firebase-admin';

export interface RateLimitWindowDecision {
  allowed: boolean;
  nextCount: number;
  nextResetAtMs: number;
  remaining: number;
  retryAfterSeconds: number;
}

export interface DistributedRateLimitResult {
  allowed: boolean;
  remaining: number;
  retryAfterSeconds: number;
  backend: 'UPSTASH_REDIS' | 'FIRESTORE' | 'UNCONFIGURED_DENY';
}

export function evaluateRateLimitWindow(params: {
  currentCount: number;
  resetAtMs: number;
  nowMs: number;
  maxRequests: number;
  windowMs: number;
}): RateLimitWindowDecision {
  const { currentCount, resetAtMs, nowMs, maxRequests, windowMs } = params;
  if (!Number.isFinite(resetAtMs) || nowMs >= resetAtMs || currentCount <= 0) {
    const nextResetAtMs = nowMs + windowMs;
    return {
      allowed: true,
      nextCount: 1,
      nextResetAtMs,
      remaining: Math.max(0, maxRequests - 1),
      retryAfterSeconds: 0,
    };
  }
  if (currentCount >= maxRequests) {
    return {
      allowed: false,
      nextCount: currentCount,
      nextResetAtMs: resetAtMs,
      remaining: 0,
      retryAfterSeconds: Math.max(1, Math.ceil((resetAtMs - nowMs) / 1000)),
    };
  }
  const nextCount = currentCount + 1;
  return {
    allowed: true,
    nextCount,
    nextResetAtMs: resetAtMs,
    remaining: Math.max(0, maxRequests - nextCount),
    retryAfterSeconds: 0,
  };
}

export function hashRateLimitKey(rawKey: string): string {
  return crypto.createHash('sha256').update(rawKey).digest('hex').slice(0, 48);
}

async function checkUpstashRedisRateLimit(
  bucketKey: string,
  maxRequests: number,
  windowMs: number
): Promise<DistributedRateLimitResult | null> {
  const url = (process.env.UPSTASH_REDIS_REST_URL || '').trim().replace(/\/$/, '');
  const token = (process.env.UPSTASH_REDIS_REST_TOKEN || '').trim();
  if (!url || !token) return null;

  const controller = new AbortController();
  const timer = setTimeout(() => controller.abort(), 3000);
  try {
    // Atomic INCR + conditional PEXPIRE pipeline via Upstash REST API
    const resp = await fetch(`${url}/pipeline`, {
      method: 'POST',
      headers: {
        Authorization: `Bearer ${token}`,
        'Content-Type': 'application/json',
      },
      body: JSON.stringify([
        ['INCR', `rl:${bucketKey}`],
        ['PTTL', `rl:${bucketKey}`],
      ]),
      signal: controller.signal,
    });
    if (!resp.ok) return null;
    const arr = (await resp.json()) as Array<{ result?: number }>;
    const count = Number(arr?.[0]?.result || 0);
    let pttl = Number(arr?.[1]?.result ?? -1);
    if (count === 1 || pttl < 0) {
      await fetch(`${url}/pexpire/${encodeURIComponent(`rl:${bucketKey}`)}/${Math.max(1000, windowMs)}`, {
        method: 'POST',
        headers: { Authorization: `Bearer ${token}` },
      });
      pttl = windowMs;
    }
    const allowed = count <= maxRequests;
    return {
      allowed,
      remaining: Math.max(0, maxRequests - count),
      retryAfterSeconds: allowed ? 0 : Math.max(1, Math.ceil(Math.max(pttl, 1000) / 1000)),
      backend: 'UPSTASH_REDIS',
    };
  } catch {
    return null;
  } finally {
    clearTimeout(timer);
  }
}

export async function enforceDistributedRateLimit(params: {
  db: admin.firestore.Firestore;
  key: string;
  maxRequests: number;
  windowMs: number;
}): Promise<DistributedRateLimitResult> {
  const bucketKey = hashRateLimitKey(params.key);
  const redisResult = await checkUpstashRedisRateLimit(bucketKey, params.maxRequests, params.windowMs);
  if (redisResult) {
    return redisResult;
  }

  const nowMs = Date.now();
  const docRef = params.db.collection('rateLimits').doc(bucketKey);
  const decision = await params.db.runTransaction(async (tx) => {
    const snap = await tx.get(docRef);
    const data = snap.exists ? snap.data() : null;
    const currentCount = Number(data?.count || 0);
    const resetAtMs = Number(data?.resetAtMs || 0);
    const res = evaluateRateLimitWindow({
      currentCount,
      resetAtMs,
      nowMs,
      maxRequests: params.maxRequests,
      windowMs: params.windowMs,
    });
    if (res.allowed) {
      tx.set(
        docRef,
        {
          count: res.nextCount,
          resetAtMs: res.nextResetAtMs,
          expireAt: new Date(res.nextResetAtMs + 60_000),
          updatedAt: new Date(nowMs),
        },
        { merge: true }
      );
    }
    return res;
  });

  return {
    allowed: decision.allowed,
    remaining: decision.remaining,
    retryAfterSeconds: decision.retryAfterSeconds,
    backend: 'FIRESTORE',
  };
}
