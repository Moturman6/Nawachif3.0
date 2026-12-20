import type { VercelRequest, VercelResponse } from '@vercel/node';
import {
  applyApiSecurityHeaders,
  checkRateLimit,
  extractClientIp,
  getFirebaseAdmin,
  getFirestoreDb,
  hasAnyAdminCenterRole,
  isAnalystClaims,
  isModeratorClaims,
  normalizeAdminRole,
  recordApiError,
  verifyBearerUser,
} from '../_firebaseAdmin.js';
import { computeAdminAnalyticsMetrics, paginateQueryDocs } from '../_adminAnalytics.js';
import { runLiveSystemHealthChecks } from '../_systemHealth.js';

function toMillis(v: any): number {
  if (!v) return 0;
  if (typeof v.toMillis === 'function') return v.toMillis();
  if (typeof v.toDate === 'function') return v.toDate().getTime();
  if (v instanceof Date) return v.getTime();
  if (typeof v === 'number') return v;
  return 0;
}

export default async function handler(req: VercelRequest, res: VercelResponse) {
  applyApiSecurityHeaders(res);

  if (req.method !== 'GET') {
    return res.status(405).json({ error: 'METHOD_NOT_ALLOWED' });
  }

  let callerUid: string | undefined;
  const reqStartMs = Date.now();
  try {
    const ip = extractClientIp(req);
    const caller = await verifyBearerUser(req);
    callerUid = caller.uid;

    if (!(await checkRateLimit(`admin_overview:${caller.uid}:${ip}`, 30, 60_000))) {
      return res.status(429).json({ error: 'RATE_LIMITED' });
    }

    if (!hasAnyAdminCenterRole(caller)) {
      return res.status(403).json({ error: 'FORBIDDEN: Admin Center access required' });
    }

    const role = normalizeAdminRole(caller);
    const canViewAnalytics = isAnalystClaims(caller);
    const canViewModeration = isModeratorClaims(caller);

    const rawPeriod = String(req.query?.period || 'daily').toLowerCase();
    const period: 'daily' | 'weekly' | 'monthly' =
      rawPeriod === 'weekly' || rawPeriod === 'monthly' ? rawPeriod : 'daily';

    const adm = getFirebaseAdmin();
    const db = getFirestoreDb();
    const nowMs = Date.now();

    const healthPromise = runLiveSystemHealthChecks({ adm, db, requestStartMs: reqStartMs });

    const partialFailures: string[] = [];
    let openReportsCount = 0;

    if (canViewModeration) {
      try {
        const reportsRes = await paginateQueryDocs(
          db.collection('reports').where('status', '==', 'OPEN').orderBy('createdAt', 'desc'),
          500,
          10
        );
        openReportsCount = reportsRes.docs.length;
      } catch (err: any) {
        partialFailures.push(`reports:${String(err?.message || 'QUERY_FAILED').slice(0, 80)}`);
      }
    }

    if (!canViewAnalytics) {
      const systemHealth = await healthPromise;
      return res.status(200).json({
        role,
        period,
        totalUsers: 0,
        dau: 0,
        mau: 0,
        newRegistrations24h: 0,
        newRegistrations7d: 0,
        newRegistrations30d: 0,
        suspendedCount: 0,
        bannedCount: 0,
        activePremiumCount: 0,
        monthlyRevenueJod: 0,
        yearlyRevenueJod: 0,
        totalRevenueJod: 0,
        refundedRevenueJod: 0,
        refundedTransactionsCount: 0,
        failedTransactionsCount: 0,
        conversionRate: 0,
        openReportsCount,
        pendingRefundsCount: 0,
        aiRequestsTotal: 0,
        aiTokensEstimated: 0,
        aiEstimatedCostUsd: 0,
        aiErrorsCount: 0,
        aiAvgLatencyMs: 0,
        aiPaidCount: 0,
        aiFreeCount: 0,
        aiByFeature: {},
        apiErrorsCount: 0,
        uploadsCount: 0,
        dailyMetrics: [],
        partialFailures,
        systemHealth,
      });
    }

    // Cursor-paginated queries over administrative metadata ONLY (zero private user health fields fetched)
    const [
      summariesRes,
      subsRes,
      txRes,
      refundsRes,
      aiRes,
      errorsCountSnap,
      postsRes,
      systemHealth,
    ] = await Promise.all([
      paginateQueryDocs(db.collection('adminUserSummaries').orderBy('createdAt', 'desc'), 500, 40),
      paginateQueryDocs(db.collection('subscriptions').orderBy('updatedAt', 'desc'), 500, 40),
      paginateQueryDocs(db.collection('paymentTransactions').orderBy('createdAt', 'desc'), 500, 40),
      paginateQueryDocs(db.collection('refundRequests').orderBy('createdAt', 'desc'), 500, 20),
      paginateQueryDocs(db.collection('aiUsageLogs').orderBy('createdAt', 'desc'), 500, 40),
      db.collection('apiErrorLogs').count().get(),
      paginateQueryDocs(db.collection('communityPosts').orderBy('createdAt', 'desc'), 500, 40),
      healthPromise,
    ]);

    const userSummariesMap = new Map<
      string,
      {
        createdAtMs: number;
        updatedAtMs: number;
        accountStatus: string;
        hasUploadedMedia: boolean;
      }
    >();

    summariesRes.docs.forEach((doc) => {
      const d = doc.data();
      userSummariesMap.set(doc.id, {
        createdAtMs: toMillis(d.createdAt),
        updatedAtMs: toMillis(d.updatedAt),
        accountStatus: String(d.accountStatus || 'ACTIVE'),
        hasUploadedMedia: Boolean(d.hasUploadedMedia),
      });
    });

    // If legacy user accounts exist without an adminUserSummaries doc yet, project ONLY non-health status/timestamps on server
    const usersProjectionRes = await paginateQueryDocs(
      db.collection('users').select('createdAt', 'updatedAt', 'accountStatus', 'photoUrl', 'coverUrl'),
      500,
      40
    );
    usersProjectionRes.docs.forEach((doc) => {
      if (!userSummariesMap.has(doc.id)) {
        const d = doc.data();
        userSummariesMap.set(doc.id, {
          createdAtMs: toMillis(d.createdAt),
          updatedAtMs: toMillis(d.updatedAt),
          accountStatus: String(d.accountStatus || 'ACTIVE'),
          hasUploadedMedia: Boolean(d.photoUrl || d.coverUrl),
        });
      }
    });

    let activeSubscriptionsCount = 0;
    subsRes.docs.forEach((doc) => {
      const status = String(doc.get('status') || '');
      const expMs = toMillis(doc.get('expiresAt'));
      if (status === 'ACTIVE' && (expMs === 0 || expMs > nowMs)) {
        activeSubscriptionsCount += 1;
      }
    });

    let postMediaCount = 0;
    postsRes.docs.forEach((doc) => {
      if (doc.get('imageUrl')) postMediaCount += 1;
    });

    const analytics = computeAdminAnalyticsMetrics({
      userSummaries: Array.from(userSummariesMap.values()),
      activeSubscriptionsCount,
      transactions: txRes.docs.map((doc) => ({
        status: String(doc.get('status') || 'PENDING'),
        amountJod: Number(doc.get('amountJod') || 0),
        verifiedAtMs: toMillis(doc.get('verifiedAt')),
        createdAtMs: toMillis(doc.get('createdAt')),
      })),
      refundRequests: refundsRes.docs.map((doc) => ({
        status: String(doc.get('status') || 'PENDING'),
      })),
      aiLogs: aiRes.docs.map((doc) => {
        const d = doc.data();
        return {
          estimatedTokens: Number(d.estimatedTokens || 0),
          estimatedCostUsd: Number(d.estimatedCostUsd || 0),
          latencyMs: Number(d.latencyMs || 0),
          success: d.success !== false,
          isPremium: d.isPremium === true,
          feature: String(d.feature || 'OTHER'),
          createdAtMs: toMillis(d.createdAt),
        };
      }),
      openReportsCount,
      apiErrorsCount: Number(errorsCountSnap.data().count || 0),
      postMediaCount,
      period,
      nowMs,
    });

    const truncatedCollections: string[] = [];
    if (summariesRes.truncated) truncatedCollections.push('adminUserSummaries');
    if (subsRes.truncated) truncatedCollections.push('subscriptions');
    if (txRes.truncated) truncatedCollections.push('paymentTransactions');
    if (aiRes.truncated) truncatedCollections.push('aiUsageLogs');

    return res.status(200).json({
      role,
      period,
      ...analytics,
      pagination: {
        usersScanned: userSummariesMap.size,
        transactionsScanned: txRes.docs.length,
        aiLogsScanned: aiRes.docs.length,
        truncatedCollections,
      },
      partialFailures,
      systemHealth,
    });
  } catch (err: any) {
    const msg = String(err?.message || 'ADMIN_OVERVIEW_ERROR');
    const code = msg.startsWith('UNAUTHORIZED') ? 401 : 500;
    await recordApiError({
      endpoint: '/api/admin/overview',
      statusCode: code,
      errorCode: msg,
      userId: callerUid,
    });
    return res.status(code).json({ error: msg });
  }
}
