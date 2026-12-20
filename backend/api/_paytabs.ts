import crypto from 'node:crypto';
import type { VercelRequest } from '@vercel/node';

export const PAYTABS_PLAN_PRICING_JOD: Record<string, { amount: number; label: string; durationDays: number }> = {
  MONTHLY: { amount: 1.5, label: 'Nawashef Pro Monthly', durationDays: 30 },
  YEARLY: { amount: 16.0, label: 'Nawashef Pro Yearly', durationDays: 365 },
};

export async function readRawRequestBody(req: VercelRequest): Promise<Buffer> {
  if (Buffer.isBuffer(req.body)) return req.body;
  if (typeof req.body === 'string') return Buffer.from(req.body, 'utf8');

  if (typeof (req as any)[Symbol.asyncIterator] === 'function') {
    const chunks: Buffer[] = [];
    for await (const chunk of req as any) {
      chunks.push(Buffer.isBuffer(chunk) ? chunk : Buffer.from(chunk));
    }
    if (chunks.length > 0) {
      return Buffer.concat(chunks);
    }
  }

  if (req.body && typeof req.body === 'object') {
    return Buffer.from(JSON.stringify(req.body), 'utf8');
  }

  return Buffer.alloc(0);
}

export function computePayTabsHmac(rawBody: Buffer | string, serverKey: string): string {
  const bytes = Buffer.isBuffer(rawBody) ? rawBody : Buffer.from(rawBody, 'utf8');
  return crypto.createHmac('sha256', serverKey).update(bytes).digest('hex');
}

export function verifyPayTabsRawSignature(
  rawBody: Buffer | string,
  signatureHeader: string | string[] | undefined,
  serverKey: string
): boolean {
  const sigRaw = Array.isArray(signatureHeader) ? signatureHeader[0] : signatureHeader;
  if (!sigRaw || !serverKey) return false;
  const normalizedSig = sigRaw.trim().toLowerCase();
  if (!/^[0-9a-f]{64}$/.test(normalizedSig)) return false;
  const expected = computePayTabsHmac(rawBody, serverKey).toLowerCase();
  try {
    return crypto.timingSafeEqual(Buffer.from(expected, 'utf8'), Buffer.from(normalizedSig, 'utf8'));
  } catch {
    return false;
  }
}

export function validatePayTabsQueryResult(args: {
  expectedTranRef: string;
  expectedCartId?: string;
  expectedAmountJod: number;
  verifiedPayload: any;
}): { valid: boolean; reason: string } {
  const { expectedTranRef, expectedCartId, expectedAmountJod, verifiedPayload } = args;
  if (!verifiedPayload || typeof verifiedPayload !== 'object') {
    return { valid: false, reason: 'EMPTY_QUERY_RESPONSE' };
  }
  if (String(verifiedPayload.tran_ref || '') !== expectedTranRef) {
    return { valid: false, reason: 'TRAN_REF_MISMATCH' };
  }
  if (expectedCartId && String(verifiedPayload.cart_id || '') !== expectedCartId) {
    return { valid: false, reason: 'CART_ID_MISMATCH' };
  }
  const responseStatus = String(verifiedPayload?.payment_result?.response_status || '');
  if (responseStatus !== 'A') {
    return { valid: false, reason: `GATEWAY_STATUS_${responseStatus || 'UNKNOWN'}` };
  }
  const currency = String(verifiedPayload.cart_currency || '').toUpperCase();
  if (currency !== 'JOD') {
    return { valid: false, reason: `INVALID_CURRENCY_${currency}` };
  }
  const paidAmount = Number(verifiedPayload.cart_amount);
  if (!Number.isFinite(paidAmount) || Math.abs(paidAmount - expectedAmountJod) >= 0.001) {
    return { valid: false, reason: 'AMOUNT_MISMATCH' };
  }
  return { valid: true, reason: 'APPROVED' };
}

export function computeNextExpiryDate(
  now: Date,
  existingExpiresAt: Date | null | undefined,
  plan: string
): Date {
  const pricing = PAYTABS_PLAN_PRICING_JOD[plan.toUpperCase()] || PAYTABS_PLAN_PRICING_JOD.MONTHLY;
  const anchorMs =
    existingExpiresAt && existingExpiresAt.getTime() > now.getTime()
      ? existingExpiresAt.getTime()
      : now.getTime();
  return new Date(anchorMs + pricing.durationDays * 24 * 60 * 60 * 1000);
}

export function isSubscriptionActiveAt(
  status: string | undefined,
  expiresAt: Date | null | undefined,
  now: Date = new Date()
): boolean {
  if (status !== 'ACTIVE') return false;
  if (!expiresAt) return true;
  return expiresAt.getTime() > now.getTime();
}

export interface RefundEligibilityResult {
  eligible: boolean;
  idempotent: boolean;
  reason: string;
}

export function validateRefundEligibility(args: {
  refundStatus: string;
  refundTranRef?: string;
  refundAmountJod: number;
  transactionExists: boolean;
  transactionStatus?: string;
  transactionCurrency?: string;
  transactionAmountJod?: number;
  paytabsTranRef?: string;
  refundOwnerUid?: string;
  transactionOwnerUid?: string;
}): RefundEligibilityResult {
  const reqStatus = String(args.refundStatus || '').toUpperCase();
  const txStatus = String(args.transactionStatus || '').toUpperCase();

  if (reqStatus === 'APPROVED' && String(args.refundTranRef || '').trim().length > 0) {
    return { eligible: false, idempotent: true, reason: 'ALREADY_REFUNDED_IDEMPOTENT' };
  }
  if (reqStatus !== 'PENDING') {
    return { eligible: false, idempotent: false, reason: `INVALID_REFUND_STATUS_${reqStatus || 'UNKNOWN'}` };
  }
  if (!args.transactionExists) {
    return { eligible: false, idempotent: false, reason: 'ORIGINAL_TRANSACTION_NOT_FOUND' };
  }
  if (args.refundOwnerUid && args.transactionOwnerUid && args.refundOwnerUid !== args.transactionOwnerUid) {
    return { eligible: false, idempotent: false, reason: 'TRANSACTION_OWNER_MISMATCH' };
  }
  if (txStatus === 'REFUNDED') {
    return { eligible: false, idempotent: false, reason: 'TRANSACTION_ALREADY_REFUNDED' };
  }
  if (txStatus !== 'PAID') {
    return { eligible: false, idempotent: false, reason: `ORIGINAL_TRANSACTION_NOT_PAID_${txStatus}` };
  }
  const currency = String(args.transactionCurrency || 'JOD').toUpperCase();
  if (currency !== 'JOD') {
    return { eligible: false, idempotent: false, reason: `UNSUPPORTED_CURRENCY_${currency}` };
  }
  if (!String(args.paytabsTranRef || '').trim()) {
    return { eligible: false, idempotent: false, reason: 'MISSING_ORIGINAL_PAYTABS_TRAN_REF' };
  }
  const reqAmt = Number(args.refundAmountJod);
  const txAmt = Number(args.transactionAmountJod || 0);
  if (!Number.isFinite(reqAmt) || reqAmt <= 0 || !Number.isFinite(txAmt) || txAmt <= 0) {
    return { eligible: false, idempotent: false, reason: 'INVALID_REFUND_AMOUNT' };
  }
  if (reqAmt - txAmt >= 0.001) {
    return { eligible: false, idempotent: false, reason: 'REFUND_EXCEEDS_ORIGINAL_AMOUNT' };
  }
  return { eligible: true, idempotent: false, reason: 'ELIGIBLE' };
}

export function buildPayTabsRefundPayload(args: {
  profileId: string | number;
  originalTranRef: string;
  cartId: string;
  amountJod: number;
  description: string;
}) {
  return {
    profile_id: Number(args.profileId),
    tran_type: 'refund',
    tran_class: 'ecom',
    cart_id: String(args.cartId || `rf_${args.originalTranRef}`).slice(0, 64),
    cart_currency: 'JOD',
    cart_amount: Number(args.amountJod.toFixed(2)),
    cart_description: String(args.description || 'Nawashef Pro Refund').slice(0, 128),
    tran_ref: String(args.originalTranRef).trim(),
  };
}

export function validatePayTabsRefundResult(args: {
  expectedOriginalTranRef: string;
  expectedAmountJod: number;
  gatewayPayload: any;
}): { approved: boolean; refundTranRef: string; reason: string } {
  const payload = args.gatewayPayload;
  if (!payload || typeof payload !== 'object') {
    return { approved: false, refundTranRef: '', reason: 'EMPTY_PAYTABS_REFUND_RESPONSE' };
  }
  const responseStatus = String(payload?.payment_result?.response_status || '').trim().toUpperCase();
  const refundTranRef = String(payload.tran_ref || '').trim();
  const respMessage = String(payload?.payment_result?.response_message || payload?.message || '').trim();
  if (responseStatus !== 'A') {
    return {
      approved: false,
      refundTranRef: '',
      reason: `PAYTABS_REFUND_DECLINED_${responseStatus || 'UNKNOWN'}${respMessage ? `:${respMessage}` : ''}`,
    };
  }
  if (!refundTranRef) {
    return { approved: false, refundTranRef: '', reason: 'MISSING_REFUND_TRAN_REF' };
  }
  const currency = String(payload.cart_currency || 'JOD').toUpperCase();
  if (currency !== 'JOD') {
    return { approved: false, refundTranRef: '', reason: `INVALID_REFUND_CURRENCY_${currency}` };
  }
  const returnedAmt = Number(payload.cart_amount);
  if (Number.isFinite(returnedAmt) && Math.abs(returnedAmt - args.expectedAmountJod) >= 0.001) {
    return { approved: false, refundTranRef: '', reason: 'REFUND_AMOUNT_MISMATCH' };
  }
  return { approved: true, refundTranRef, reason: 'APPROVED' };
}
