import crypto from 'node:crypto';

export const PLAY_BILLING_PRODUCTS: Record<string, { plan: 'MONTHLY' | 'YEARLY'; amountJod: number; durationDays: number }> = {
  nawashef_premium_monthly: { plan: 'MONTHLY', amountJod: 1.5, durationDays: 30 },
  nawashef_premium_yearly: { plan: 'YEARLY', amountJod: 16.0, durationDays: 365 },
};

export function resolvePlayPlanSpec(productId: string, requestedPlan?: string) {
  const cleanId = String(productId || '').trim();
  if (PLAY_BILLING_PRODUCTS[cleanId]) {
    return { productId: cleanId, ...PLAY_BILLING_PRODUCTS[cleanId] };
  }
  const normalized = String(requestedPlan || '').trim().toUpperCase();
  if (normalized === 'YEARLY') {
    return { productId: cleanId || 'nawashef_premium_yearly', ...PLAY_BILLING_PRODUCTS.nawashef_premium_yearly };
  }
  if (normalized === 'MONTHLY') {
    return { productId: cleanId || 'nawashef_premium_monthly', ...PLAY_BILLING_PRODUCTS.nawashef_premium_monthly };
  }
  return null;
}

export function validateGooglePlaySubscriptionV2(args: {
  payload: any;
  expectedPlan: 'MONTHLY' | 'YEARLY';
  expectedProductId: string;
}): { valid: boolean; reason: string; expiresAt: Date | null; orderId: string; autoRenewing: boolean } {
  const data = args.payload;
  if (!data || typeof data !== 'object') {
    return { valid: false, reason: 'EMPTY_GOOGLE_PLAY_RESPONSE', expiresAt: null, orderId: '', autoRenewing: false };
  }

  const state = String(data.subscriptionState || '').toUpperCase();
  const allowedStates = new Set([
    'SUBSCRIPTION_STATE_ACTIVE',
    'SUBSCRIPTION_STATE_IN_GRACE_PERIOD',
    'SUBSCRIPTION_STATE_CANCELED', // Still entitled until expiryTime
  ]);
  if (!allowedStates.has(state)) {
    return {
      valid: false,
      reason: `INVALID_PLAY_SUBSCRIPTION_STATE_${state || 'UNKNOWN'}`,
      expiresAt: null,
      orderId: String(data.latestOrderId || ''),
      autoRenewing: false,
    };
  }

  const lineItems = Array.isArray(data.lineItems) ? data.lineItems : [];
  const matchingItem =
    lineItems.find((item: any) => String(item?.productId || '') === args.expectedProductId) || lineItems[0];

  const expiryRaw = matchingItem?.expiryTime ? Date.parse(String(matchingItem.expiryTime)) : NaN;
  const expiresAt = Number.isFinite(expiryRaw) ? new Date(expiryRaw) : null;
  if (!expiresAt || expiresAt.getTime() <= Date.now()) {
    return {
      valid: false,
      reason: 'PLAY_SUBSCRIPTION_EXPIRED',
      expiresAt,
      orderId: String(data.latestOrderId || ''),
      autoRenewing: Boolean(matchingItem?.autoRenewingPlan?.autoRenewEnabled),
    };
  }

  return {
    valid: true,
    reason: 'VERIFIED',
    expiresAt,
    orderId: String(data.latestOrderId || ''),
    autoRenewing: Boolean(matchingItem?.autoRenewingPlan?.autoRenewEnabled),
  };
}

export async function fetchGooglePlayAccessToken(serviceAccountJsonRaw: string): Promise<string> {
  const creds = JSON.parse(serviceAccountJsonRaw);
  const clientEmail = String(creds.client_email || '');
  const privateKey = String(creds.private_key || '');
  if (!clientEmail || !privateKey) {
    throw new Error('INVALID_GOOGLE_PLAY_SERVICE_ACCOUNT');
  }

  const nowSec = Math.floor(Date.now() / 1000);
  const header = Buffer.from(JSON.stringify({ alg: 'RS256', typ: 'JWT' })).toString('base64url');
  const claim = Buffer.from(
    JSON.stringify({
      iss: clientEmail,
      scope: 'https://www.googleapis.com/auth/androidpublisher',
      aud: 'https://oauth2.googleapis.com/token',
      iat: nowSec,
      exp: nowSec + 3600,
    })
  ).toString('base64url');

  const signer = crypto.createSign('RSA-SHA256');
  signer.update(`${header}.${claim}`);
  const signature = signer.sign(privateKey).toString('base64url');
  const assertion = `${header}.${claim}.${signature}`;

  const tokenResp = await fetch('https://oauth2.googleapis.com/token', {
    method: 'POST',
    headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
    body: new URLSearchParams({
      grant_type: 'urn:ietf:params:oauth:grant-type:jwt-bearer',
      assertion,
    }).toString(),
  });
  const tokenJson: any = await tokenResp.json();
  if (!tokenResp.ok || !tokenJson?.access_token) {
    throw new Error(`GOOGLE_OAUTH_FAILED_${tokenResp.status}`);
  }
  return String(tokenJson.access_token);
}
