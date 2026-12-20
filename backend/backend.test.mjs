import test from 'node:test';
import assert from 'node:assert/strict';
import zlib from 'node:zlib';
import crypto from 'node:crypto';
import fs from 'node:fs';
import {
  ImageValidationError,
  MAX_IMAGE_BYTES,
  detectImageMagicBytes,
  validateAndSanitizeImage,
} from './api/_imageSanitizer.ts';
import {
  buildPayTabsRefundPayload,
  computeNextExpiryDate,
  computePayTabsHmac,
  isSubscriptionActiveAt,
  validatePayTabsQueryResult,
  validatePayTabsRefundResult,
  validateRefundEligibility,
  verifyPayTabsRawSignature,
} from './api/_paytabs.ts';
import {
  evaluateRateLimitWindow,
  hashRateLimitKey,
} from './api/_rateLimit.ts';
import { computeAdminAnalyticsMetrics } from './api/_adminAnalytics.ts';
import { classifyProbeOutcome } from './api/_systemHealth.ts';

function crc32(buf) {
  let c = 0xffffffff;
  for (let i = 0; i < buf.length; i++) {
    c ^= buf[i];
    for (let k = 0; k < 8; k++) {
      c = c & 1 ? 0xedb88320 ^ (c >>> 1) : c >>> 1;
    }
  }
  return (c ^ 0xffffffff) >>> 0;
}

function pngChunk(type, data) {
  const typeBuf = Buffer.from(type, 'ascii');
  const len = Buffer.alloc(4);
  len.writeUInt32BE(data.length, 0);
  const crc = Buffer.alloc(4);
  crc.writeUInt32BE(crc32(Buffer.concat([typeBuf, data])), 0);
  return Buffer.concat([len, typeBuf, data, crc]);
}

function makeTestPng(width, height, withMetadata = true) {
  const ihdr = Buffer.alloc(13);
  ihdr.writeUInt32BE(width, 0);
  ihdr.writeUInt32BE(height, 4);
  ihdr[8] = 8; // 8-bit
  ihdr[9] = 6; // RGBA
  const rawScanlines = Buffer.alloc(height * (1 + width * 4), 0x42);
  for (let y = 0; y < height; y++) rawScanlines[y * (1 + width * 4)] = 0; // filter 0
  const idat = zlib.deflateSync(rawScanlines);

  const chunks = [
    Buffer.from([0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a]),
    pngChunk('IHDR', ihdr),
  ];
  if (withMetadata) {
    chunks.push(pngChunk('tEXt', Buffer.from('Software\0FakeCameraGPS:31.95,35.91', 'latin1')));
    chunks.push(pngChunk('eXIf', Buffer.from('Exif\0\0MM\0*\0\0\0\x08', 'latin1')));
  }
  chunks.push(pngChunk('IDAT', idat));
  chunks.push(pngChunk('IEND', Buffer.alloc(0)));
  return Buffer.concat(chunks);
}

function makeTestJpeg(width, height, withExif = true) {
  const seg = (marker, payload) => {
    const out = Buffer.alloc(4 + payload.length);
    out[0] = 0xff;
    out[1] = marker;
    out.writeUInt16BE(payload.length + 2, 2);
    payload.copy(out, 4);
    return out;
  };
  const parts = [Buffer.from([0xff, 0xd8])];
  if (withExif) {
    parts.push(seg(0xe1, Buffer.from('Exif\0\0GPS_COORDS=31.9539,35.9106', 'ascii')));
    parts.push(seg(0xfe, Buffer.from('Secret camera comment', 'ascii')));
  }
  const sof0 = Buffer.alloc(11);
  sof0[0] = 8;
  sof0.writeUInt16BE(height, 1);
  sof0.writeUInt16BE(width, 3);
  sof0[5] = 3; // RGB/YCbCr 3 components
  sof0[6] = 1; sof0[7] = 0x11; sof0[8] = 0;
  sof0[9] = 2; sof0[10] = 0x11;
  parts.push(seg(0xc0, sof0));

  const sos = Buffer.from([0xff, 0xda, 0x00, 0x08, 0x01, 0x01, 0x00, 0x00, 0x3f, 0x00, 0xaa, 0xbb, 0xff, 0xd9]);
  parts.push(sos);
  return Buffer.concat(parts);
}

test('Image sanitizer rejects forged magic bytes and mismatched payloads', () => {
  const fakeJpeg = Buffer.concat([
    Buffer.from([0xff, 0xd8, 0xff, 0xe0]),
    Buffer.from('<script>alert(1)</script>not-an-image', 'utf8'),
  ]);
  assert.equal(detectImageMagicBytes(fakeJpeg), 'jpg');
  assert.throws(
    () => validateAndSanitizeImage(fakeJpeg, 'image/jpeg'),
    (err) => err instanceof ImageValidationError && err.statusCode === 415
  );

  const randomText = Buffer.from('hello world plaintext', 'utf8');
  assert.throws(
    () => validateAndSanitizeImage(randomText),
    (err) => err instanceof ImageValidationError && err.code === 'UNSUPPORTED_MAGIC_BYTES'
  );
});

test('Image sanitizer rejects oversized payloads and invalid dimensions', () => {
  const oversized = Buffer.alloc(MAX_IMAGE_BYTES + 1, 0xff);
  assert.throws(
    () => validateAndSanitizeImage(oversized),
    (err) => err instanceof ImageValidationError && err.statusCode === 413
  );

  const tinyPng = makeTestPng(8, 8);
  assert.throws(
    () => validateAndSanitizeImage(tinyPng, 'image/png'),
    (err) => err instanceof ImageValidationError && err.statusCode === 422
  );
});

test('PNG sanitizer decodes pixels, strips EXIF/tEXt metadata, and re-encodes valid PNG', () => {
  const input = makeTestPng(64, 48, true);
  assert.ok(input.includes(Buffer.from('FakeCameraGPS')));
  const clean = validateAndSanitizeImage(input, 'image/png');
  assert.equal(clean.ext, 'png');
  assert.equal(clean.width, 64);
  assert.equal(clean.height, 48);
  assert.equal(clean.strippedMetadata, true);
  assert.ok(!clean.buffer.includes(Buffer.from('tEXt')));
  assert.ok(!clean.buffer.includes(Buffer.from('eXIf')));
  // Re-sanitizing the re-encoded PNG succeeds with strippedMetadata === false
  const secondPass = validateAndSanitizeImage(clean.buffer, 'image/png');
  assert.equal(secondPass.strippedMetadata, false);
  assert.equal(secondPass.width, 64);
  assert.equal(secondPass.height, 48);
});

test('JPEG sanitizer validates dimensions and strips APP1 EXIF & COM segments', () => {
  const jpeg = makeTestJpeg(320, 240, true);
  assert.ok(jpeg.includes(Buffer.from('GPS_COORDS')));
  const clean = validateAndSanitizeImage(jpeg, 'image/jpeg');
  assert.equal(clean.ext, 'jpg');
  assert.equal(clean.width, 320);
  assert.equal(clean.height, 240);
  assert.equal(clean.strippedMetadata, true);
  assert.ok(!clean.buffer.includes(Buffer.from('GPS_COORDS')));
  assert.ok(!clean.buffer.includes(Buffer.from('Secret camera')));
});

test('PayTabs raw-body HMAC verification requires exact raw bytes and valid key', () => {
  const secret = 'test_paytabs_server_key_123';
  const rawJson = '{"tran_ref":"TST123","cart_amount":"1.50","cart_currency":"JOD"}';
  const sig = computePayTabsHmac(rawJson, secret);

  assert.equal(verifyPayTabsRawSignature(Buffer.from(rawJson, 'utf8'), sig, secret), true);
  // Altered whitespace or key re-ordering MUST fail signature verification
  const reordered = '{"cart_currency":"JOD","cart_amount":1.5,"tran_ref":"TST123"}';
  assert.equal(verifyPayTabsRawSignature(reordered, sig, secret), false);
  assert.equal(verifyPayTabsRawSignature(rawJson, 'deadbeef', secret), false);
  assert.equal(verifyPayTabsRawSignature(rawJson, sig, 'wrong_key'), false);
});

test('PayTabs server query validation rejects currency/amount/ref spoofing', () => {
  const validPayload = {
    tran_ref: 'TST999',
    cart_id: 'nw_u1_abc',
    cart_currency: 'JOD',
    cart_amount: '1.50',
    payment_result: { response_status: 'A' },
  };
  assert.equal(
    validatePayTabsQueryResult({
      expectedTranRef: 'TST999',
      expectedCartId: 'nw_u1_abc',
      expectedAmountJod: 1.5,
      verifiedPayload: validPayload,
    }).valid,
    true
  );

  // Tampered amount
  assert.equal(
    validatePayTabsQueryResult({
      expectedTranRef: 'TST999',
      expectedCartId: 'nw_u1_abc',
      expectedAmountJod: 16.0,
      verifiedPayload: validPayload,
    }).valid,
    false
  );

  // Tampered currency
  assert.equal(
    validatePayTabsQueryResult({
      expectedTranRef: 'TST999',
      expectedCartId: 'nw_u1_abc',
      expectedAmountJod: 1.5,
      verifiedPayload: { ...validPayload, cart_currency: 'USD' },
    }).valid,
    false
  );
});

test('Subscription expiry & storage lock rules sanity', () => {
  const now = new Date('2026-06-01T00:00:00Z');
  const activeExp = new Date('2026-06-15T00:00:00Z');
  const renewed = computeNextExpiryDate(now, activeExp, 'MONTHLY');
  // Extends from existing expiry, not from now
  assert.equal(renewed.toISOString(), '2026-07-15T00:00:00.000Z');
  assert.equal(isSubscriptionActiveAt('ACTIVE', activeExp, now), true);
  assert.equal(isSubscriptionActiveAt('ACTIVE', new Date('2026-05-01T00:00:00Z'), now), false);

  const storageRules = fs.readFileSync(new URL('../storage.rules', import.meta.url), 'utf8');
  assert.ok(storageRules.includes('allow read, write: if false;'));
});

test('PayTabs rejects declined, cancelled, or error response statuses and expired subscriptions', () => {
  const declinedPayload = {
    tran_ref: 'TST_DECLINED',
    cart_id: 'nw_u1_dec',
    cart_currency: 'JOD',
    cart_amount: '1.50',
    payment_result: { response_status: 'D' },
  };
  const check = validatePayTabsQueryResult({
    expectedTranRef: 'TST_DECLINED',
    expectedCartId: 'nw_u1_dec',
    expectedAmountJod: 1.5,
    verifiedPayload: declinedPayload,
  });
  assert.equal(check.valid, false);
  assert.equal(isSubscriptionActiveAt('CANCELLED', new Date('2026-12-31T00:00:00Z'), new Date('2026-06-01T00:00:00Z')), false);
  assert.equal(isSubscriptionActiveAt('EXPIRED', new Date('2026-12-31T00:00:00Z'), new Date('2026-06-01T00:00:00Z')), false);
});

test('Scanner 24h free quota enforces cooldown, exempts active Premium, and prevents duplicate refunds', async () => {
  const {
    SCANNER_COOLDOWN_MS,
    canRefundScannerToken,
    computeNextScannerAllowedAt,
    evaluateScannerQuotaState,
  } = await import('./api/_scannerQuota.ts');

  const now = 1_780_000_000_000;
  const nextAllowed = computeNextScannerAllowedAt(now);
  assert.equal(nextAllowed - now, SCANNER_COOLDOWN_MS);

  // Free user blocked during 24h cooldown
  const blocked = evaluateScannerQuotaState({
    lastUsedAtMs: now,
    nextAllowedAtMs: nextAllowed,
    isPremium: false,
    nowMs: now + 60_000,
  });
  assert.equal(blocked.allowed, false);
  assert.ok(blocked.remainingSeconds > 86000);

  // Free user allowed once 24h elapsed
  const unblocked = evaluateScannerQuotaState({
    lastUsedAtMs: now,
    nextAllowedAtMs: nextAllowed,
    isPremium: false,
    nowMs: nextAllowed + 1,
  });
  assert.equal(unblocked.allowed, true);

  // Active Premium user always allowed regardless of last scan timestamp
  const premium = evaluateScannerQuotaState({
    lastUsedAtMs: now,
    nextAllowedAtMs: nextAllowed,
    isPremium: true,
    nowMs: now + 1000,
  });
  assert.equal(premium.allowed, true);
  assert.equal(premium.isPremium, true);

  // Refund only succeeds once with exact matching reservation token
  assert.equal(
    canRefundScannerToken({ storedToken: 'tok_123', requestedToken: 'tok_123', alreadyRefunded: false }),
    true
  );
  assert.equal(
    canRefundScannerToken({ storedToken: 'tok_123', requestedToken: 'tok_123', alreadyRefunded: true }),
    false
  );
  assert.equal(
    canRefundScannerToken({ storedToken: 'tok_123', requestedToken: 'wrong', alreadyRefunded: false }),
    false
  );
});

test('Admin RBAC enforces sole verified SUPER_ADMIN owner and strict role hierarchy', async () => {
  const {
    SUPER_ADMIN_EMAIL,
    buildCustomClaimsForRole,
    canCallerAssignRole,
    hasAnyAdminCenterRole,
    isAllowedBootstrapOwner,
    isAnalystClaims,
    isModeratorClaims,
    isOperationalAdminClaims,
    isSuperAdminClaims,
    normalizeAdminRole,
  } = await import('./api/_adminRbac.ts');

  assert.equal(SUPER_ADMIN_EMAIL, 'mohammad1212445@gmail.com');

  // Bootstrap strictly restricted to verified mohammad1212445@gmail.com
  assert.equal(isAllowedBootstrapOwner('mohammad1212445@gmail.com', true), true);
  assert.equal(isAllowedBootstrapOwner('mohammad1212445@gmail.com', false), false);
  assert.equal(isAllowedBootstrapOwner('attacker@example.com', true), false);

  const superClaims = {
    ...buildCustomClaimsForRole({}, 'SUPER_ADMIN'),
    email: 'mohammad1212445@gmail.com',
    email_verified: true,
  };
  assert.equal(isSuperAdminClaims(superClaims), true);
  assert.equal(isOperationalAdminClaims(superClaims), true);
  assert.equal(hasAnyAdminCenterRole(superClaims), true);

  // Spoofed SUPER_ADMIN claim on any other email MUST fail SUPER_ADMIN check
  const spoofedSuper = {
    admin: true,
    adminRole: 'SUPER_ADMIN',
    email: 'other@example.com',
    email_verified: true,
  };
  assert.equal(isSuperAdminClaims(spoofedSuper), false);

  // Scoped roles
  const modClaims = buildCustomClaimsForRole({}, 'MODERATOR');
  assert.equal(normalizeAdminRole(modClaims), 'MODERATOR');
  assert.equal(modClaims.admin, false);
  assert.equal(isModeratorClaims(modClaims), true);
  assert.equal(isAnalystClaims(modClaims), false);
  assert.equal(isOperationalAdminClaims(modClaims), false);

  const analystClaims = buildCustomClaimsForRole({}, 'ANALYST');
  assert.equal(isAnalystClaims(analystClaims), true);
  assert.equal(isModeratorClaims(analystClaims), false);

  // Role assignment boundaries
  assert.equal(
    canCallerAssignRole({
      callerRole: 'SUPER_ADMIN',
      callerIsVerifiedSuperAdmin: true,
      targetEmail: 'staff@nawashef.app',
      desiredRole: 'ADMIN',
      targetCurrentRole: 'MEMBER',
    }).allowed,
    true
  );
  // Cannot grant SUPER_ADMIN to anyone else
  assert.equal(
    canCallerAssignRole({
      callerRole: 'SUPER_ADMIN',
      callerIsVerifiedSuperAdmin: true,
      targetEmail: 'staff@nawashef.app',
      desiredRole: 'SUPER_ADMIN',
      targetCurrentRole: 'ADMIN',
    }).allowed,
    false
  );
  // ADMIN cannot modify SUPER_ADMIN or peer ADMIN or grant ADMIN
  assert.equal(
    canCallerAssignRole({
      callerRole: 'ADMIN',
      callerIsVerifiedSuperAdmin: false,
      targetEmail: 'mohammad1212445@gmail.com',
      desiredRole: 'MEMBER',
      targetCurrentRole: 'SUPER_ADMIN',
    }).allowed,
    false
  );
  assert.equal(
    canCallerAssignRole({
      callerRole: 'ADMIN',
      callerIsVerifiedSuperAdmin: false,
      targetEmail: 'other-admin@nawashef.app',
      desiredRole: 'MEMBER',
      targetCurrentRole: 'ADMIN',
    }).allowed,
    false
  );
  assert.equal(
    canCallerAssignRole({
      callerRole: 'ADMIN',
      callerIsVerifiedSuperAdmin: false,
      targetEmail: 'mod@nawashef.app',
      desiredRole: 'MODERATOR',
      targetCurrentRole: 'MEMBER',
    }).allowed,
    true
  );
});

test('Backend endpoints use valid Admin Firestore .doc() calls, preserve bootstrap session, and target nested comments', () => {
  const deleteSrc = fs.readFileSync(new URL('./api/account/delete.ts', import.meta.url), 'utf8');
  assert.equal(deleteSrc.includes('.document('), false, 'Node Admin SDK must use .doc(), not .document()');
  assert.ok(deleteSrc.includes("db.collection('users').doc(uid)"));

  const setClaimSrc = fs.readFileSync(new URL('./api/admin/set-claim.ts', import.meta.url), 'utf8');
  assert.ok(
    setClaimSrc.includes('!usedBootstrap && targetUid !== caller.uid'),
    'Self-bootstrap/self-claim must not revoke active session tokens before Android refreshes claims'
  );

  const actionsSrc = fs.readFileSync(new URL('./api/admin/actions.ts', import.meta.url), 'utf8');
  assert.ok(
    actionsSrc.includes("db.collection('communityPosts').doc(postId).collection('comments').doc(targetId)"),
    'COMMENT moderation must update communityPosts/{postId}/comments/{commentId}'
  );
});

test('Distributed rate limit evaluator resets expired windows, tracks remaining quota, and hashes keys deterministically', () => {
  const now = 1_780_000_000_000;
  const windowMs = 60_000;

  // Fresh window
  const first = evaluateRateLimitWindow({
    currentCount: 0,
    resetAtMs: 0,
    nowMs: now,
    maxRequests: 3,
    windowMs,
  });
  assert.equal(first.allowed, true);
  assert.equal(first.nextCount, 1);
  assert.equal(first.remaining, 2);
  assert.equal(first.nextResetAtMs, now + windowMs);

  // Within window below limit
  const second = evaluateRateLimitWindow({
    currentCount: 2,
    resetAtMs: now + 30_000,
    nowMs: now + 5_000,
    maxRequests: 3,
    windowMs,
  });
  assert.equal(second.allowed, true);
  assert.equal(second.nextCount, 3);
  assert.equal(second.remaining, 0);

  // Limit reached
  const blocked = evaluateRateLimitWindow({
    currentCount: 3,
    resetAtMs: now + 12_200,
    nowMs: now + 10_000,
    maxRequests: 3,
    windowMs,
  });
  assert.equal(blocked.allowed, false);
  assert.equal(blocked.remaining, 0);
  assert.equal(blocked.retryAfterSeconds, 3);

  // Window expired -> resets cleanly
  const reset = evaluateRateLimitWindow({
    currentCount: 3,
    resetAtMs: now + 10_000,
    nowMs: now + 10_001,
    maxRequests: 3,
    windowMs,
  });
  assert.equal(reset.allowed, true);
  assert.equal(reset.nextCount, 1);
  assert.equal(reset.remaining, 2);

  // Hash digest properties
  const h1 = hashRateLimitKey('shifo:user_1:1.2.3.4');
  const h2 = hashRateLimitKey('shifo:user_1:1.2.3.4');
  const h3 = hashRateLimitKey('shifo:user_2:1.2.3.4');
  assert.equal(h1, h2);
  assert.notEqual(h1, h3);
  assert.match(h1, /^[0-9a-f]{48}$/);
});

test('Admin analytics excludes REFUNDED/FAILED/PENDING from earned revenue and computes DAU/MAU & buckets accurately', () => {
  const now = new Date('2026-06-15T12:00:00Z').getTime();
  const hour = 3600 * 1000;
  const day = 24 * hour;

  const metrics = computeAdminAnalyticsMetrics({
    userSummaries: [
      { createdAtMs: now - 2 * hour, updatedAtMs: now - hour, accountStatus: 'ACTIVE', hasUploadedMedia: true },
      { createdAtMs: now - 5 * day, updatedAtMs: now - 5 * day, accountStatus: 'SUSPENDED', hasUploadedMedia: false },
      { createdAtMs: now - 45 * day, updatedAtMs: now - 40 * day, accountStatus: 'BANNED', hasUploadedMedia: false },
    ],
    activeSubscriptionsCount: 1,
    transactions: [
      { status: 'PAID', amountJod: 1.5, verifiedAtMs: now - 2 * day, createdAtMs: now - 2 * day },
      { status: 'PAID', amountJod: 16.0, verifiedAtMs: now - 90 * day, createdAtMs: now - 90 * day },
      { status: 'REFUNDED', amountJod: 16.0, verifiedAtMs: now - 1 * day, createdAtMs: now - 1 * day },
      { status: 'FAILED', amountJod: 1.5, verifiedAtMs: 0, createdAtMs: now - 1 * day },
      { status: 'PENDING', amountJod: 1.5, verifiedAtMs: 0, createdAtMs: now - 1 * day },
    ],
    refundRequests: [{ status: 'PENDING' }, { status: 'APPROVED' }],
    aiLogs: [
      { estimatedTokens: 400, estimatedCostUsd: 0.0002, latencyMs: 300, success: true, isPremium: true, feature: 'SHIFO', createdAtMs: now - hour },
      { estimatedTokens: 600, estimatedCostUsd: 0.0003, latencyMs: 500, success: false, isPremium: false, feature: 'SCANNER', createdAtMs: now - day },
    ],
    openReportsCount: 2,
    apiErrorsCount: 4,
    postMediaCount: 3,
    period: 'daily',
    nowMs: now,
  });

  assert.equal(metrics.totalUsers, 3);
  assert.equal(metrics.dau, 1);
  assert.equal(metrics.mau, 2);
  assert.equal(metrics.newRegistrations24h, 1);
  assert.equal(metrics.newRegistrations7d, 2);
  assert.equal(metrics.newRegistrations30d, 2);
  assert.equal(metrics.suspendedCount, 1);
  assert.equal(metrics.bannedCount, 1);
  assert.equal(metrics.totalRevenueJod, 17.5);
  assert.equal(metrics.monthlyRevenueJod, 1.5);
  assert.equal(metrics.yearlyRevenueJod, 17.5);
  assert.equal(metrics.refundedRevenueJod, 16.0);
  assert.equal(metrics.refundedTransactionsCount, 1);
  assert.equal(metrics.failedTransactionsCount, 1);
  assert.equal(metrics.pendingRefundsCount, 1);
  assert.equal(metrics.uploadsCount, 4); // 3 postMedia + 1 user with hasUploadedMedia
  assert.equal(metrics.aiRequestsTotal, 2);
  assert.equal(metrics.aiErrorsCount, 1);
  assert.equal(metrics.aiAvgLatencyMs, 400);
  assert.equal(metrics.dailyMetrics.length, 7);
});

test('System health probe classifier distinguishes OK, DEGRADED, DOWN, and UNCONFIGURED with error context', () => {
  const ts = '2026-06-15T12:00:00.000Z';

  const unconfigured = classifyProbeOutcome({
    configured: false,
    probe: null,
    lastCheckedIso: ts,
    service: 'paytabs',
    unconfiguredReason: 'PAYTABS_SERVER_KEY missing',
  });
  assert.equal(unconfigured.status, 'UNCONFIGURED');
  assert.equal(unconfigured.configured, false);
  assert.equal(unconfigured.error, 'PAYTABS_SERVER_KEY missing');

  const ok = classifyProbeOutcome({
    configured: true,
    probe: { ok: true, status: 200, latencyMs: 42.6 },
    lastCheckedIso: ts,
    service: 'firestore',
  });
  assert.equal(ok.status, 'OK');
  assert.equal(ok.latencyMs, 43);

  const degraded = classifyProbeOutcome({
    configured: true,
    probe: { ok: false, status: 403, latencyMs: 110, error: 'HTTP_403' },
    lastCheckedIso: ts,
    service: 'aiGateway',
  });
  assert.equal(degraded.status, 'DEGRADED');
  assert.equal(degraded.error, 'HTTP_403');

  const down = classifyProbeOutcome({
    configured: true,
    probe: { ok: false, status: 503, latencyMs: 2500, error: 'TIMEOUT' },
    lastCheckedIso: ts,
    service: 'paytabs',
  });
  assert.equal(down.status, 'DOWN');
  assert.equal(down.error, 'TIMEOUT');
});

test('PayTabs refund eligibility, payload construction, and response verification enforce strict idempotency and gateway approval', () => {
  // Idempotent repeat when already APPROVED with refundTranRef
  const idempotent = validateRefundEligibility({
    refundStatus: 'APPROVED',
    refundTranRef: 'RF_999',
    refundAmountJod: 16.0,
    transactionExists: true,
    transactionStatus: 'REFUNDED',
    transactionCurrency: 'JOD',
    transactionAmountJod: 16.0,
    paytabsTranRef: 'TST_100',
    refundOwnerUid: 'u1',
    transactionOwnerUid: 'u1',
  });
  assert.equal(idempotent.eligible, false);
  assert.equal(idempotent.idempotent, true);

  // Reject non-PAID original transaction
  const notPaid = validateRefundEligibility({
    refundStatus: 'PENDING',
    refundAmountJod: 16.0,
    transactionExists: true,
    transactionStatus: 'FAILED',
    transactionCurrency: 'JOD',
    transactionAmountJod: 16.0,
    paytabsTranRef: 'TST_100',
  });
  assert.equal(notPaid.eligible, false);
  assert.equal(notPaid.reason, 'ORIGINAL_TRANSACTION_NOT_PAID_FAILED');

  // Reject refund exceeding original payment amount
  const tooHigh = validateRefundEligibility({
    refundStatus: 'PENDING',
    refundAmountJod: 20.0,
    transactionExists: true,
    transactionStatus: 'PAID',
    transactionCurrency: 'JOD',
    transactionAmountJod: 16.0,
    paytabsTranRef: 'TST_100',
  });
  assert.equal(tooHigh.eligible, false);
  assert.equal(tooHigh.reason, 'REFUND_EXCEEDS_ORIGINAL_AMOUNT');

  // Valid refund payload
  const payload = buildPayTabsRefundPayload({
    profileId: '12345',
    originalTranRef: 'TST_100',
    cartId: 'cart_100',
    amountJod: 16.0,
    description: 'Duplicate charge',
  });
  assert.equal(payload.profile_id, 12345);
  assert.equal(payload.tran_type, 'refund');
  assert.equal(payload.cart_currency, 'JOD');
  assert.equal(payload.cart_amount, 16);
  assert.equal(payload.tran_ref, 'TST_100');

  // Gateway declines 'D' -> rejected
  const declined = validatePayTabsRefundResult({
    expectedOriginalTranRef: 'TST_100',
    expectedAmountJod: 16.0,
    gatewayPayload: {
      tran_ref: 'RF_ERR',
      cart_currency: 'JOD',
      cart_amount: '16.00',
      payment_result: { response_status: 'D', response_message: 'Declined by issuer' },
    },
  });
  assert.equal(declined.approved, false);

  // Gateway approves 'A' -> accepted
  const approved = validatePayTabsRefundResult({
    expectedOriginalTranRef: 'TST_100',
    expectedAmountJod: 16.0,
    gatewayPayload: {
      tran_ref: 'RF_OK_777',
      cart_currency: 'JOD',
      cart_amount: '16.00',
      payment_result: { response_status: 'A' },
    },
  });
  assert.equal(approved.approved, true);
  assert.equal(approved.refundTranRef, 'RF_OK_777');
});

test('Backend architecture invariants: distributed rate limit, paginated analytics, health-free admin summaries, and scanToken refunds', () => {
  const firebaseAdminSrc = fs.readFileSync(new URL('./api/_firebaseAdmin.ts', import.meta.url), 'utf8');
  assert.equal(firebaseAdminSrc.includes('new Map'), false, '_firebaseAdmin must not keep in-memory rateBuckets Map');
  assert.ok(firebaseAdminSrc.includes('enforceDistributedRateLimit'));

  const overviewSrc = fs.readFileSync(new URL('./api/admin/overview.ts', import.meta.url), 'utf8');
  assert.ok(overviewSrc.includes('paginateQueryDocs'));
  assert.ok(overviewSrc.includes("collection('adminUserSummaries')"));
  assert.ok(overviewSrc.includes('runLiveSystemHealthChecks'));

  const actionsSrc = fs.readFileSync(new URL('./api/admin/actions.ts', import.meta.url), 'utf8');
  assert.ok(actionsSrc.includes("collection('adminUserSummaries')"));
  assert.ok(actionsSrc.includes('validateRefundEligibility'));
  assert.ok(actionsSrc.includes('validatePayTabsRefundResult'));
  assert.equal(actionsSrc.includes(".collection('users').orderBy"), false, 'listUsers must never query private /users collection');

  const analyticsSrc = fs.readFileSync(new URL('./api/_adminAnalytics.ts', import.meta.url), 'utf8');
  assert.ok(analyticsSrc.includes('.startAfter(cursor)'));

  const quotaSrc = fs.readFileSync(new URL('./api/scanner/quota.ts', import.meta.url), 'utf8');
  assert.ok(quotaSrc.includes('MISSING_SCAN_TOKEN'));
  assert.ok(quotaSrc.includes('canRefundScannerToken'));
});

test('Google Play verification resolves monthly/yearly plans and validates SubscriptionsV2 responses', async () => {
  const { resolvePlayPlanSpec, validateGooglePlaySubscriptionV2 } = await import('./api/_googlePlay.ts');

  const monthly = resolvePlayPlanSpec('nawashef_premium_monthly');
  assert.equal(monthly?.plan, 'MONTHLY');
  assert.equal(monthly?.amountJod, 1.5);

  const yearly = resolvePlayPlanSpec('nawashef_premium_yearly');
  assert.equal(yearly?.plan, 'YEARLY');
  assert.equal(yearly?.amountJod, 16.0);

  const futureIso = new Date(Date.now() + 30 * 24 * 3600 * 1000).toISOString();
  const activeCheck = validateGooglePlaySubscriptionV2({
    payload: {
      subscriptionState: 'SUBSCRIPTION_STATE_ACTIVE',
      latestOrderId: 'GPA.1234-5678-9012',
      lineItems: [
        {
          productId: 'nawashef_premium_yearly',
          expiryTime: futureIso,
          autoRenewingPlan: { autoRenewEnabled: true },
        },
      ],
    },
    expectedPlan: 'YEARLY',
    expectedProductId: 'nawashef_premium_yearly',
  });
  assert.equal(activeCheck.valid, true);
  assert.equal(activeCheck.autoRenewing, true);
  assert.equal(activeCheck.orderId, 'GPA.1234-5678-9012');

  const expiredCheck = validateGooglePlaySubscriptionV2({
    payload: {
      subscriptionState: 'SUBSCRIPTION_STATE_EXPIRED',
      latestOrderId: 'GPA.0000',
      lineItems: [{ productId: 'nawashef_premium_monthly', expiryTime: '2020-01-01T00:00:00Z' }],
    },
    expectedPlan: 'MONTHLY',
    expectedProductId: 'nawashef_premium_monthly',
  });
  assert.equal(expiredCheck.valid, false);
});

test('vercel.json routes cover all API endpoints including Google Play verification', () => {
  const vercelCfg = JSON.parse(fs.readFileSync(new URL('./vercel.json', import.meta.url), 'utf8'));
  const routeSrcs = new Set((vercelCfg.routes || []).map((r) => r.src));
  const expectedRoutes = [
    '/api/paytabs/create',
    '/api/paytabs/callback',
    '/api/paytabs/verify',
    '/api/play/verify',
    '/api/upload',
    '/api/shifo',
    '/api/scanner/quota',
    '/api/admin/set-claim',
    '/api/admin/overview',
    '/api/admin/actions',
    '/api/account/delete',
  ];
  for (const endpoint of expectedRoutes) {
    assert.ok(routeSrcs.has(endpoint), `Missing route in vercel.json: ${endpoint}`);
  }
});

