export const SCANNER_COOLDOWN_MS = 24 * 60 * 60 * 1000;

export interface ScannerQuotaCheckInput {
  lastUsedAtMs: number | null;
  nextAllowedAtMs: number | null;
  isPremium: boolean;
  nowMs?: number;
}

export interface ScannerQuotaStatus {
  allowed: boolean;
  isPremium: boolean;
  remainingSeconds: number;
  nextAllowedAtMs: number | null;
}

export function evaluateScannerQuotaState(input: ScannerQuotaCheckInput): ScannerQuotaStatus {
  const nowMs = input.nowMs ?? Date.now();
  if (input.isPremium) {
    return {
      allowed: true,
      isPremium: true,
      remainingSeconds: 0,
      nextAllowedAtMs: null,
    };
  }
  const nextAt = input.nextAllowedAtMs;
  if (nextAt != null && Number.isFinite(nextAt) && nextAt > nowMs) {
    return {
      allowed: false,
      isPremium: false,
      remainingSeconds: Math.ceil((nextAt - nowMs) / 1000),
      nextAllowedAtMs: nextAt,
    };
  }
  return {
    allowed: true,
    isPremium: false,
    remainingSeconds: 0,
    nextAllowedAtMs: null,
  };
}

export function computeNextScannerAllowedAt(nowMs: number): number {
  return nowMs + SCANNER_COOLDOWN_MS;
}

export function canRefundScannerToken(params: {
  storedToken: string | null | undefined;
  requestedToken: string | null | undefined;
  alreadyRefunded: boolean;
}): boolean {
  const stored = String(params.storedToken || '').trim();
  const requested = String(params.requestedToken || '').trim();
  return stored.length > 0 && requested.length > 0 && stored === requested && !params.alreadyRefunded;
}
