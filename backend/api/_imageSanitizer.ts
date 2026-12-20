import zlib from 'node:zlib';

export interface SanitizedImage {
  buffer: Buffer;
  ext: 'jpg' | 'png' | 'webp';
  mime: 'image/jpeg' | 'image/png' | 'image/webp';
  width: number;
  height: number;
  strippedMetadata: boolean;
}

export const MAX_IMAGE_BYTES = 4 * 1024 * 1024;
export const MIN_IMAGE_DIM = 16;
export const MAX_IMAGE_DIM = 4096;
export const MAX_TOTAL_PIXELS = 16_777_216;
const MAX_INFLATED_PNG_BYTES = 64 * 1024 * 1024;

export class ImageValidationError extends Error {
  statusCode: number;
  code: string;

  constructor(statusCode: number, code: string, message: string) {
    super(message);
    this.statusCode = statusCode;
    this.code = code;
    this.name = 'ImageValidationError';
  }
}

export function detectImageMagicBytes(buf: Buffer): 'jpg' | 'png' | 'webp' | null {
  if (!Buffer.isBuffer(buf) || buf.length < 12) return null;
  if (buf[0] === 0xff && buf[1] === 0xd8 && buf[2] === 0xff) {
    return 'jpg';
  }
  if (
    buf[0] === 0x89 &&
    buf[1] === 0x50 &&
    buf[2] === 0x4e &&
    buf[3] === 0x47 &&
    buf[4] === 0x0d &&
    buf[5] === 0x0a &&
    buf[6] === 0x1a &&
    buf[7] === 0x0a
  ) {
    return 'png';
  }
  if (
    buf.subarray(0, 4).toString('ascii') === 'RIFF' &&
    buf.subarray(8, 12).toString('ascii') === 'WEBP'
  ) {
    return 'webp';
  }
  return null;
}

function assertValidDimensions(width: number, height: number): void {
  if (
    !Number.isInteger(width) ||
    !Number.isInteger(height) ||
    width < MIN_IMAGE_DIM ||
    height < MIN_IMAGE_DIM ||
    width > MAX_IMAGE_DIM ||
    height > MAX_IMAGE_DIM ||
    width * height > MAX_TOTAL_PIXELS
  ) {
    throw new ImageValidationError(
      422,
      'INVALID_IMAGE_DIMENSIONS',
      `Image dimensions must be between ${MIN_IMAGE_DIM}x${MIN_IMAGE_DIM} and ${MAX_IMAGE_DIM}x${MAX_IMAGE_DIM} pixels`
    );
  }
}

const CRC_TABLE = (() => {
  const table = new Uint32Array(256);
  for (let n = 0; n < 256; n++) {
    let c = n;
    for (let k = 0; k < 8; k++) {
      c = c & 1 ? 0xedb88320 ^ (c >>> 1) : c >>> 1;
    }
    table[n] = c >>> 0;
  }
  return table;
})();

function crc32(buf: Buffer): number {
  let c = 0xffffffff;
  for (let i = 0; i < buf.length; i++) {
    c = CRC_TABLE[(c ^ buf[i]) & 0xff] ^ (c >>> 8);
  }
  return (c ^ 0xffffffff) >>> 0;
}

function buildPngChunk(type: string, data: Buffer): Buffer {
  const typeBuf = Buffer.from(type, 'ascii');
  const lenBuf = Buffer.alloc(4);
  lenBuf.writeUInt32BE(data.length, 0);
  const crcInput = Buffer.concat([typeBuf, data]);
  const crcBuf = Buffer.alloc(4);
  crcBuf.writeUInt32BE(crc32(crcInput), 0);
  return Buffer.concat([lenBuf, typeBuf, data, crcBuf]);
}

function sanitizeAndReencodePng(buf: Buffer): SanitizedImage {
  let offset = 8;
  let ihdrData: Buffer | null = null;
  let plteData: Buffer | null = null;
  let trnsData: Buffer | null = null;
  const idatChunks: Buffer[] = [];
  let sawIend = false;
  let strippedMetadata = false;

  while (offset + 12 <= buf.length) {
    const length = buf.readUInt32BE(offset);
    const type = buf.subarray(offset + 4, offset + 8).toString('ascii');
    const dataStart = offset + 8;
    const dataEnd = dataStart + length;
    const crcEnd = dataEnd + 4;
    if (length > MAX_IMAGE_BYTES || crcEnd > buf.length) {
      throw new ImageValidationError(415, 'CORRUPT_PNG_CHUNK', 'Malformed PNG chunk length');
    }

    const expectedCrc = buf.readUInt32BE(dataEnd);
    const actualCrc = crc32(buf.subarray(offset + 4, dataEnd));
    if (expectedCrc !== actualCrc) {
      throw new ImageValidationError(415, 'CORRUPT_PNG_CRC', `PNG CRC mismatch in chunk ${type}`);
    }

    const data = buf.subarray(dataStart, dataEnd);
    if (type === 'IHDR') {
      if (ihdrData || data.length !== 13) {
        throw new ImageValidationError(415, 'INVALID_PNG_IHDR', 'Invalid PNG IHDR chunk');
      }
      ihdrData = Buffer.from(data);
    } else if (type === 'PLTE') {
      plteData = Buffer.from(data);
    } else if (type === 'tRNS') {
      trnsData = Buffer.from(data);
    } else if (type === 'IDAT') {
      idatChunks.push(data);
    } else if (type === 'IEND') {
      sawIend = true;
      break;
    } else {
      strippedMetadata = true;
    }

    offset = crcEnd;
  }

  if (!ihdrData || !sawIend || idatChunks.length === 0) {
    throw new ImageValidationError(415, 'INCOMPLETE_PNG', 'Missing required PNG chunks');
  }

  const width = ihdrData.readUInt32BE(0);
  const height = ihdrData.readUInt32BE(4);
  const bitDepth = ihdrData[8];
  const colorType = ihdrData[9];
  const compression = ihdrData[10];
  const filter = ihdrData[11];
  const interlace = ihdrData[12];

  assertValidDimensions(width, height);
  if (compression !== 0 || filter !== 0) {
    throw new ImageValidationError(415, 'UNSUPPORTED_PNG_ENCODING', 'Unsupported PNG encoding');
  }

  const channelsByColorType: Record<number, number> = {
    0: 1, // Grayscale
    2: 3, // RGB
    3: 1, // Indexed palette
    4: 2, // Grayscale + Alpha
    6: 4, // RGBA
  };
  const channels = channelsByColorType[colorType];
  const allowedDepths = [1, 2, 4, 8, 16];
  if (!channels || !allowedDepths.includes(bitDepth)) {
    throw new ImageValidationError(415, 'INVALID_PNG_COLOR', 'Invalid PNG color type or bit depth');
  }
  if (colorType === 3 && !plteData) {
    throw new ImageValidationError(415, 'MISSING_PNG_PALETTE', 'Indexed PNG missing PLTE palette');
  }

  let inflated: Buffer;
  try {
    inflated = zlib.inflateSync(Buffer.concat(idatChunks), {
      maxOutputLength: MAX_INFLATED_PNG_BYTES,
    });
  } catch {
    throw new ImageValidationError(415, 'CORRUPT_PNG_STREAM', 'Failed to decode PNG image data');
  }

  if (interlace === 0) {
    const bitsPerPixel = channels * bitDepth;
    const scanlineBytes = Math.ceil((width * bitsPerPixel) / 8);
    const expectedLen = height * (1 + scanlineBytes);
    if (inflated.length !== expectedLen) {
      throw new ImageValidationError(415, 'TRUNCATED_PNG_PIXELS', 'PNG pixel data does not match dimensions');
    }
  } else if (interlace !== 1 || inflated.length === 0) {
    throw new ImageValidationError(415, 'INVALID_PNG_INTERLACE', 'Invalid PNG interlace mode');
  }

  // Re-encode clean PNG IDAT without eXIf, tEXt, zTXt, iTXt, or auxiliary metadata
  const cleanIdatPayload = zlib.deflateSync(inflated, { level: 6 });
  const parts: Buffer[] = [
    Buffer.from([0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a]),
    buildPngChunk('IHDR', ihdrData),
  ];
  if (plteData) parts.push(buildPngChunk('PLTE', plteData));
  if (trnsData) parts.push(buildPngChunk('tRNS', trnsData));
  parts.push(buildPngChunk('IDAT', cleanIdatPayload));
  parts.push(buildPngChunk('IEND', Buffer.alloc(0)));

  return {
    buffer: Buffer.concat(parts),
    ext: 'png',
    mime: 'image/png',
    width,
    height,
    strippedMetadata,
  };
}

function sanitizeJpeg(buf: Buffer): SanitizedImage {
  if (buf.length < 4 || buf[0] !== 0xff || buf[1] !== 0xd8) {
    throw new ImageValidationError(415, 'INVALID_JPEG', 'Missing JPEG SOI marker');
  }

  let pos = 2;
  let width = 0;
  let height = 0;
  let foundSof = false;
  let foundSos = false;
  let strippedMetadata = false;

  const cleanSegments: Buffer[] = [
    Buffer.from([0xff, 0xd8]),
    // Clean minimal JFIF APP0 header (no EXIF/GPS/camera metadata)
    Buffer.from([
      0xff, 0xe0, 0x00, 0x10,
      0x4a, 0x46, 0x49, 0x46, 0x00,
      0x01, 0x01, 0x00, 0x00, 0x01, 0x00, 0x01, 0x00, 0x00,
    ]),
  ];

  while (pos < buf.length) {
    if (buf[pos] !== 0xff) {
      throw new ImageValidationError(415, 'CORRUPT_JPEG_MARKER', 'Invalid JPEG marker structure');
    }
    while (pos < buf.length && buf[pos] === 0xff) {
      pos++;
    }
    if (pos >= buf.length) break;

    const marker = buf[pos];
    pos++;

    // EOI or standalone markers
    if (marker === 0xd9) {
      cleanSegments.push(Buffer.from([0xff, 0xd9]));
      break;
    }
    if (marker === 0x00 || (marker >= 0xd0 && marker <= 0xd8)) {
      continue;
    }

    if (pos + 2 > buf.length) {
      throw new ImageValidationError(415, 'TRUNCATED_JPEG_SEGMENT', 'Truncated JPEG marker length');
    }
    const segLen = buf.readUInt16BE(pos);
    if (segLen < 2 || pos + segLen > buf.length) {
      throw new ImageValidationError(415, 'CORRUPT_JPEG_SEGMENT', 'Invalid JPEG segment length');
    }
    const segData = buf.subarray(pos + 2, pos + segLen);

    // SOF0 / SOF1 / SOF2 / SOF3 frames contain image dimensions
    if (marker >= 0xc0 && marker <= 0xc3) {
      if (segData.length < 6) {
        throw new ImageValidationError(415, 'INVALID_JPEG_SOF', 'Truncated JPEG SOF header');
      }
      const precision = segData[0];
      height = segData.readUInt16BE(1);
      width = segData.readUInt16BE(3);
      const components = segData[5];
      if (![8, 12].includes(precision) || ![1, 3, 4].includes(components)) {
        throw new ImageValidationError(415, 'UNSUPPORTED_JPEG_SOF', 'Unsupported JPEG color format');
      }
      assertValidDimensions(width, height);
      foundSof = true;
    }

    if (marker === 0xda) {
      // SOS marks start of entropy-coded scan until trailing EOI (FF D9)
      const eoiIndex = buf.lastIndexOf(Buffer.from([0xff, 0xd9]));
      if (eoiIndex <= pos + segLen - 1) {
        throw new ImageValidationError(415, 'MISSING_JPEG_EOI', 'JPEG stream missing EOI marker');
      }
      cleanSegments.push(Buffer.from([0xff, 0xda]), buf.subarray(pos, eoiIndex + 2));
      foundSos = true;
      break;
    }

    // Strip all APPn (APP0..APP15, EXIF, XMP, ICC, IPTC, Photoshop) and COM comment segments
    const isMetadataMarker = (marker >= 0xe0 && marker <= 0xef) || marker === 0xfe;
    if (isMetadataMarker) {
      strippedMetadata = true;
    } else {
      cleanSegments.push(Buffer.from([0xff, marker]), buf.subarray(pos, pos + segLen));
    }

    pos += segLen;
  }

  if (!foundSof || !foundSos) {
    throw new ImageValidationError(415, 'INCOMPLETE_JPEG', 'JPEG missing required frame or scan data');
  }

  return {
    buffer: Buffer.concat(cleanSegments),
    ext: 'jpg',
    mime: 'image/jpeg',
    width,
    height,
    strippedMetadata,
  };
}

function sanitizeWebp(buf: Buffer): SanitizedImage {
  if (buf.length < 20) {
    throw new ImageValidationError(415, 'INVALID_WEBP', 'Truncated WebP file');
  }
  const declaredSize = buf.readUInt32LE(4) + 8;
  if (declaredSize > buf.length || declaredSize < 20) {
    throw new ImageValidationError(415, 'CORRUPT_WEBP_SIZE', 'WebP RIFF size mismatch');
  }

  let pos = 12;
  let width = 0;
  let height = 0;
  let strippedMetadata = false;
  const keptChunks: Buffer[] = [];

  while (pos + 8 <= declaredSize) {
    const fourCc = buf.subarray(pos, pos + 4).toString('ascii');
    const chunkSize = buf.readUInt32LE(pos + 4);
    const dataStart = pos + 8;
    const paddedSize = chunkSize + (chunkSize & 1);
    if (dataStart + chunkSize > declaredSize) {
      throw new ImageValidationError(415, 'CORRUPT_WEBP_CHUNK', 'Invalid WebP chunk bounds');
    }

    const data = buf.subarray(dataStart, dataStart + chunkSize);

    if (fourCc === 'VP8X') {
      if (data.length < 10) {
        throw new ImageValidationError(415, 'INVALID_VP8X', 'Invalid WebP VP8X chunk');
      }
      width = 1 + (data[4] | (data[5] << 8) | (data[6] << 16));
      height = 1 + (data[7] | (data[8] << 8) | (data[9] << 16));
      assertValidDimensions(width, height);
      // Clear ICC (bit 5), EXIF (bit 3), and XMP (bit 2) flags in sanitized VP8X header
      const cleaned = Buffer.from(data);
      cleaned[0] = cleaned[0] & ~(0b0010_1100);
      const header = Buffer.alloc(8);
      header.write('VP8X', 0, 'ascii');
      header.writeUInt32LE(cleaned.length, 4);
      keptChunks.push(header, cleaned);
      if (cleaned.length & 1) keptChunks.push(Buffer.alloc(1));
    } else if (fourCc === 'VP8 ') {
      if (data.length < 10 || data[3] !== 0x9d || data[4] !== 0x01 || data[5] !== 0x2a) {
        throw new ImageValidationError(415, 'INVALID_VP8', 'Invalid WebP VP8 keyframe');
      }
      if (width === 0 || height === 0) {
        width = data.readUInt16LE(6) & 0x3fff;
        height = data.readUInt16LE(8) & 0x3fff;
        assertValidDimensions(width, height);
      }
      keptChunks.push(buf.subarray(pos, dataStart + paddedSize));
    } else if (fourCc === 'VP8L') {
      if (data.length < 5 || data[0] !== 0x2f) {
        throw new ImageValidationError(415, 'INVALID_VP8L', 'Invalid WebP VP8L header');
      }
      const bits = data.readUInt32LE(1);
      if (width === 0 || height === 0) {
        width = (bits & 0x3fff) + 1;
        height = ((bits >> 14) & 0x3fff) + 1;
        assertValidDimensions(width, height);
      }
      keptChunks.push(buf.subarray(pos, dataStart + paddedSize));
    } else if (fourCc === 'EXIF' || fourCc === 'XMP ' || fourCc === 'ICCP') {
      strippedMetadata = true;
    } else {
      keptChunks.push(buf.subarray(pos, dataStart + paddedSize));
    }

    pos = dataStart + paddedSize;
  }

  if (width === 0 || height === 0 || keptChunks.length === 0) {
    throw new ImageValidationError(415, 'INCOMPLETE_WEBP', 'WebP missing valid image frame');
  }

  const body = Buffer.concat(keptChunks);
  const riffHeader = Buffer.alloc(12);
  riffHeader.write('RIFF', 0, 'ascii');
  riffHeader.writeUInt32LE(body.length + 4, 4);
  riffHeader.write('WEBP', 8, 'ascii');

  return {
    buffer: Buffer.concat([riffHeader, body]),
    ext: 'webp',
    mime: 'image/webp',
    width,
    height,
    strippedMetadata,
  };
}

export function validateAndSanitizeImage(buffer: Buffer, declaredMime?: string): SanitizedImage {
  if (!Buffer.isBuffer(buffer) || buffer.length === 0 || buffer.length > MAX_IMAGE_BYTES) {
    throw new ImageValidationError(413, 'IMAGE_SIZE_INVALID', 'Image must be between 1 byte and 4MB');
  }

  const detected = detectImageMagicBytes(buffer);
  if (!detected) {
    throw new ImageValidationError(415, 'UNSUPPORTED_MAGIC_BYTES', 'Unsupported or forged image magic bytes');
  }

  const expectedMimeMap: Record<'jpg' | 'png' | 'webp', string[]> = {
    jpg: ['image/jpeg', 'image/jpg'],
    png: ['image/png'],
    webp: ['image/webp'],
  };
  if (declaredMime && !expectedMimeMap[detected].includes(String(declaredMime).toLowerCase())) {
    throw new ImageValidationError(415, 'MIME_MAGIC_MISMATCH', 'Declared MIME type does not match image bytes');
  }

  switch (detected) {
    case 'png':
      return sanitizeAndReencodePng(buffer);
    case 'jpg':
      return sanitizeJpeg(buffer);
    case 'webp':
      return sanitizeWebp(buffer);
  }
}
