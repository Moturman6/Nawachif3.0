import type { VercelRequest, VercelResponse } from '@vercel/node';
import crypto from 'node:crypto';
import {
  applyApiSecurityHeaders,
  checkRateLimit,
  extractClientIp,
  getFirebaseAdmin,
  recordApiError,
  recordSystemEvent,
  verifyBearerUser,
} from './_firebaseAdmin.js';
import {
  ImageValidationError,
  MAX_IMAGE_BYTES,
  validateAndSanitizeImage,
} from './_imageSanitizer.js';

const ALLOWED_PURPOSES = new Set(['avatar', 'cover', 'community_post']);

export default async function handler(req: VercelRequest, res: VercelResponse) {
  applyApiSecurityHeaders(res);

  if (req.method !== 'POST') {
    return res.status(405).json({ error: 'METHOD_NOT_ALLOWED' });
  }

  let callerUid: string | undefined;
  try {
    const ip = extractClientIp(req);
    const user = await verifyBearerUser(req);
    callerUid = user.uid;

    if (!(await checkRateLimit(`upload:${user.uid}:${ip}`, 15, 60_000))) {
      return res.status(429).json({ error: 'RATE_LIMITED' });
    }

    const { purpose, mimeType, dataBase64 } = req.body || {};

    if (!ALLOWED_PURPOSES.has(String(purpose))) {
      return res.status(400).json({ error: 'INVALID_UPLOAD_PURPOSE' });
    }
    if (!dataBase64 || typeof dataBase64 !== 'string') {
      return res.status(400).json({ error: 'MISSING_IMAGE_PAYLOAD' });
    }
    // Reject oversized base64 strings before decoding (~4MB binary -> ~5.6M base64 chars)
    if (dataBase64.length > Math.ceil((MAX_IMAGE_BYTES * 4) / 3) + 1024) {
      return res.status(413).json({ error: 'PAYLOAD_TOO_LARGE' });
    }

    const rawBuffer = Buffer.from(dataBase64, 'base64');
    const sanitized = validateAndSanitizeImage(rawBuffer, mimeType ? String(mimeType) : undefined);

    const adm = getFirebaseAdmin();
    let bucket;
    try {
      bucket = adm.storage().bucket();
    } catch {
      return res.status(503).json({ error: 'STORAGE_NOT_CONFIGURED' });
    }
    if (!bucket?.name) {
      return res.status(503).json({ error: 'FIREBASE_STORAGE_BUCKET is not configured' });
    }

    const filePath = `uploads/${user.uid}/${purpose}/${crypto.randomUUID()}.${sanitized.ext}`;
    const file = bucket.file(filePath);
    const downloadToken = crypto.randomUUID();

    try {
      await file.save(sanitized.buffer, {
        resumable: false,
        contentType: sanitized.mime,
        metadata: {
          cacheControl: 'public, max-age=31536000',
          metadata: {
            firebaseStorageDownloadTokens: downloadToken,
            uploadedBy: user.uid,
            width: String(sanitized.width),
            height: String(sanitized.height),
            exifStripped: 'true',
          },
        },
      });
    } catch (storageErr: any) {
      await recordApiError({
        endpoint: '/api/upload',
        statusCode: 502,
        errorCode: storageErr?.message || 'STORAGE_WRITE_FAILED',
        userId: user.uid,
      });
      return res.status(502).json({
        error: 'STORAGE_WRITE_FAILED',
        message: storageErr?.message || 'Cloud storage write failed',
      });
    }

    const encodedPath = encodeURIComponent(filePath);
    const url = `https://firebasestorage.googleapis.com/v0/b/${bucket.name}/o/${encodedPath}?alt=media&token=${downloadToken}`;

    await getFirebaseAdmin();
    await import('./_firebaseAdmin.js').then(({ getFirestoreDb }) =>
      getFirestoreDb()
        .collection('adminUserSummaries')
        .doc(user.uid)
        .set({ hasUploadedMedia: true, updatedAt: new Date() }, { merge: true })
    ).catch(() => {});

    await recordSystemEvent({
      eventType: 'MEDIA_UPLOADED',
      severity: 'INFO',
      message: `${purpose} uploaded (${sanitized.width}x${sanitized.height} ${sanitized.mime})`,
      actorId: user.uid,
    });

    return res.status(200).json({
      url,
      width: sanitized.width,
      height: sanitized.height,
      mime: sanitized.mime,
      strippedMetadata: sanitized.strippedMetadata,
    });
  } catch (err: any) {
    if (err instanceof ImageValidationError) {
      return res.status(err.statusCode).json({ error: err.code, message: err.message });
    }
    const msg = String(err?.message || '');
    const code = msg.startsWith('UNAUTHORIZED') ? 401 : 500;
    await recordApiError({
      endpoint: '/api/upload',
      statusCode: code,
      errorCode: msg || 'UPLOAD_FAILED',
      userId: callerUid,
    });
    return res.status(code).json({ error: msg || 'UPLOAD_FAILED' });
  }
}
