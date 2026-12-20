import type admin from 'firebase-admin';

export interface PaginatedQueryResult {
  docs: admin.firestore.QueryDocumentSnapshot[];
  pagesScanned: number;
  truncated: boolean;
}

export async function paginateQueryDocs(
  baseQuery: admin.firestore.Query,
  pageSize = 500,
  maxPages = 40
): Promise<PaginatedQueryResult> {
  const docs: admin.firestore.QueryDocumentSnapshot[] = [];
  let cursor: admin.firestore.QueryDocumentSnapshot | null = null;
  let pagesScanned = 0;
  let truncated = false;

  while (pagesScanned < maxPages) {
    let q = baseQuery.limit(pageSize);
    if (cursor) {
      q = q.startAfter(cursor);
    }
    const snap = await q.get();
    if (snap.empty) break;
    docs.push(...snap.docs);
    pagesScanned += 1;
    if (snap.size < pageSize) break;
    cursor = snap.docs[snap.docs.length - 1];
    if (pagesScanned === maxPages) {
      truncated = true;
    }
  }

  return { docs, pagesScanned, truncated };
}

export interface AnalyticsSummaryInput {
  userSummaries: Array<{
    createdAtMs: number;
    updatedAtMs: number;
    accountStatus: string;
    hasUploadedMedia?: boolean;
  }>;
  activeSubscriptionsCount: number;
  transactions: Array<{
    status: string;
    amountJod: number;
    verifiedAtMs: number;
    createdAtMs: number;
  }>;
  refundRequests: Array<{ status: string }>;
  aiLogs: Array<{
    estimatedTokens: number;
    estimatedCostUsd: number;
    latencyMs: number;
    success: boolean;
    isPremium: boolean;
    feature: string;
    createdAtMs: number;
  }>;
  openReportsCount: number;
  apiErrorsCount: number;
  postMediaCount: number;
  period: 'daily' | 'weekly' | 'monthly';
  nowMs: number;
}

export function computeAdminAnalyticsMetrics(input: AnalyticsSummaryInput) {
  const dayMs = 24 * 60 * 60 * 1000;
  const cutoff24h = input.nowMs - dayMs;
  const cutoff7d = input.nowMs - 7 * dayMs;
  const cutoff30d = input.nowMs - 30 * dayMs;
  const cutoff365d = input.nowMs - 365 * dayMs;

  const bucketCount = input.period === 'daily' ? 7 : input.period === 'weekly' ? 4 : 6;
  const bucketLabels: string[] = [];
  const bucketStarts: number[] = [];

  for (let i = bucketCount - 1; i >= 0; i--) {
    if (input.period === 'daily') {
      const start = input.nowMs - (i + 1) * dayMs;
      bucketStarts.push(start);
      bucketLabels.push(new Date(input.nowMs - i * dayMs).toISOString().slice(5, 10));
    } else if (input.period === 'weekly') {
      const start = input.nowMs - (i + 1) * 7 * dayMs;
      bucketStarts.push(start);
      bucketLabels.push(`W${bucketCount - i}`);
    } else {
      const d = new Date(input.nowMs);
      d.setUTCMonth(d.getUTCMonth() - i, 1);
      d.setUTCHours(0, 0, 0, 0);
      bucketStarts.push(d.getTime());
      bucketLabels.push(d.toISOString().slice(0, 7));
    }
  }

  const userSeries = new Array<number>(bucketCount).fill(0);
  const revenueSeries = new Array<number>(bucketCount).fill(0);
  const aiSeries = new Array<number>(bucketCount).fill(0);

  const findBucket = (ts: number): number => {
    if (!ts || ts <= 0) return -1;
    for (let i = bucketCount - 1; i >= 0; i--) {
      if (ts >= bucketStarts[i]) return i;
    }
    return -1;
  };

  let dau = 0;
  let mau = 0;
  let newReg24h = 0;
  let newReg7d = 0;
  let newReg30d = 0;
  let suspendedCount = 0;
  let bannedCount = 0;
  let uploadsCount = input.postMediaCount;

  for (const u of input.userSummaries) {
    const updatedMs = u.updatedAtMs || u.createdAtMs;
    const createdMs = u.createdAtMs || updatedMs;
    if (updatedMs >= cutoff24h) dau += 1;
    if (updatedMs >= cutoff30d) mau += 1;
    if (createdMs >= cutoff24h) newReg24h += 1;
    if (createdMs >= cutoff7d) newReg7d += 1;
    if (createdMs >= cutoff30d) newReg30d += 1;
    const status = String(u.accountStatus || 'ACTIVE').toUpperCase();
    if (status === 'SUSPENDED') suspendedCount += 1;
    if (status === 'BANNED') bannedCount += 1;
    if (u.hasUploadedMedia) uploadsCount += 1;
    const idx = findBucket(createdMs);
    if (idx >= 0) userSeries[idx] += 1;
  }

  let monthlyRevenueJod = 0;
  let yearlyRevenueJod = 0;
  let totalRevenueJod = 0;
  let refundedRevenueJod = 0;
  let refundedTransactionsCount = 0;
  let failedTxCount = 0;

  // Strictly count PAID transactions in revenue; REFUNDED/FAILED/PENDING excluded from earned revenue
  for (const tx of input.transactions) {
    const status = String(tx.status || 'PENDING').toUpperCase();
    const amt = Number(tx.amountJod || 0);
    const ts = tx.verifiedAtMs || tx.createdAtMs;
    if (status === 'PAID') {
      totalRevenueJod += amt;
      if (ts >= cutoff30d) monthlyRevenueJod += amt;
      if (ts >= cutoff365d) yearlyRevenueJod += amt;
      const idx = findBucket(ts);
      if (idx >= 0) revenueSeries[idx] += amt;
    } else if (status === 'REFUNDED') {
      refundedRevenueJod += amt;
      refundedTransactionsCount += 1;
    } else if (status === 'FAILED') {
      failedTxCount += 1;
    }
  }

  let pendingRefundsCount = 0;
  for (const r of input.refundRequests) {
    if (String(r.status || 'PENDING').toUpperCase() === 'PENDING') pendingRefundsCount += 1;
  }

  let aiTokensEstimated = 0;
  let aiEstimatedCostUsd = 0;
  let aiErrorsCount = 0;
  let aiLatencySum = 0;
  let aiPaidCount = 0;
  let aiFreeCount = 0;
  const aiByFeature: Record<string, number> = {};

  for (const log of input.aiLogs) {
    aiTokensEstimated += Number(log.estimatedTokens || 0);
    aiEstimatedCostUsd += Number(log.estimatedCostUsd || 0);
    aiLatencySum += Number(log.latencyMs || 0);
    if (!log.success) aiErrorsCount += 1;
    if (log.isPremium) aiPaidCount += 1;
    else aiFreeCount += 1;
    const feat = String(log.feature || 'OTHER');
    aiByFeature[feat] = (aiByFeature[feat] || 0) + 1;
    const idx = findBucket(log.createdAtMs);
    if (idx >= 0) aiSeries[idx] += 1;
  }

  const totalUsers = input.userSummaries.length;
  const conversionRate =
    totalUsers > 0 ? Number(((input.activeSubscriptionsCount / totalUsers) * 100).toFixed(2)) : 0;
  const aiRequestsTotal = input.aiLogs.length;
  const aiAvgLatencyMs = aiRequestsTotal > 0 ? Math.round(aiLatencySum / aiRequestsTotal) : 0;

  return {
    totalUsers,
    dau,
    mau,
    newRegistrations24h: newReg24h,
    newRegistrations7d: newReg7d,
    newRegistrations30d: newReg30d,
    suspendedCount,
    bannedCount,
    activePremiumCount: input.activeSubscriptionsCount,
    monthlyRevenueJod: Number(monthlyRevenueJod.toFixed(2)),
    yearlyRevenueJod: Number(yearlyRevenueJod.toFixed(2)),
    totalRevenueJod: Number(totalRevenueJod.toFixed(2)),
    refundedRevenueJod: Number(refundedRevenueJod.toFixed(2)),
    refundedTransactionsCount,
    failedTransactionsCount: failedTxCount,
    conversionRate,
    openReportsCount: input.openReportsCount,
    pendingRefundsCount,
    aiRequestsTotal,
    aiTokensEstimated,
    aiEstimatedCostUsd: Number(aiEstimatedCostUsd.toFixed(4)),
    aiErrorsCount,
    aiAvgLatencyMs,
    aiPaidCount,
    aiFreeCount,
    aiByFeature,
    apiErrorsCount: input.apiErrorsCount,
    uploadsCount,
    dailyMetrics: bucketLabels.map((label, i) => ({
      label,
      newUsers: userSeries[i],
      revenueJod: Number(revenueSeries[i].toFixed(2)),
      aiRequests: aiSeries[i],
    })),
  };
}
