import type admin from 'firebase-admin';

export type HealthStatusValue = 'OK' | 'DEGRADED' | 'DOWN' | 'UNCONFIGURED';

export interface ServiceHealthProbe {
  service: string;
  status: HealthStatusValue;
  latencyMs: number;
  configured: boolean;
  lastCheckedIso: string;
  error?: string;
}

export interface SystemHealthReport {
  firebaseAuth: HealthStatusValue;
  firestore: HealthStatusValue;
  backendApi: HealthStatusValue;
  paytabs: HealthStatusValue;
  aiGateway: HealthStatusValue;
  storage: HealthStatusValue;
  paytabsConfigured: boolean;
  geminiGatewayConfigured: boolean;
  storageConfigured: boolean;
  firestoreLatencyMs: number;
  lastCheckedIso: string;
  services: ServiceHealthProbe[];
}

export interface ProbeResult {
  ok: boolean;
  status?: number;
  latencyMs: number;
  error?: string;
}

export function classifyProbeOutcome(params: {
  configured: boolean;
  probe?: ProbeResult | null;
  lastCheckedIso: string;
  service: string;
  unconfiguredReason?: string;
}): ServiceHealthProbe {
  if (!params.configured) {
    return {
      service: params.service,
      status: 'UNCONFIGURED',
      latencyMs: 0,
      configured: false,
      lastCheckedIso: params.lastCheckedIso,
      error: params.unconfiguredReason || 'Not configured on server',
    };
  }
  const probe = params.probe;
  if (!probe) {
    return {
      service: params.service,
      status: 'DOWN',
      latencyMs: 0,
      configured: true,
      lastCheckedIso: params.lastCheckedIso,
      error: 'Probe did not execute',
    };
  }
  if (probe.ok) {
    return {
      service: params.service,
      status: 'OK',
      latencyMs: Math.max(0, Math.round(probe.latencyMs)),
      configured: true,
      lastCheckedIso: params.lastCheckedIso,
    };
  }
  const isDegraded = typeof probe.status === 'number' && probe.status >= 400 && probe.status < 500;
  return {
    service: params.service,
    status: isDegraded ? 'DEGRADED' : 'DOWN',
    latencyMs: Math.max(0, Math.round(probe.latencyMs)),
    configured: true,
    lastCheckedIso: params.lastCheckedIso,
    error: probe.error || (probe.status ? `HTTP_${probe.status}` : 'PROBE_FAILED'),
  };
}

async function timedHttpProbe(url: string, init: RequestInit, timeoutMs = 4000): Promise<ProbeResult> {
  const t0 = Date.now();
  const controller = new AbortController();
  const timer = setTimeout(() => controller.abort(), timeoutMs);
  try {
    const resp = await fetch(url, { ...init, signal: controller.signal });
    const latencyMs = Date.now() - t0;
    if (resp.ok) {
      return { ok: true, status: resp.status, latencyMs };
    }
    return {
      ok: false,
      status: resp.status,
      latencyMs,
      error: `HTTP_${resp.status}`,
    };
  } catch (err: any) {
    return {
      ok: false,
      latencyMs: Date.now() - t0,
      error: err?.name === 'AbortError' ? 'TIMEOUT' : String(err?.message || 'NETWORK_ERROR').slice(0, 120),
    };
  } finally {
    clearTimeout(timer);
  }
}

export async function runLiveSystemHealthChecks(params: {
  adm: typeof admin;
  db: admin.firestore.Firestore;
  requestStartMs: number;
}): Promise<SystemHealthReport> {
  const { adm, db, requestStartMs } = params;
  const checkedAtIso = new Date().toISOString();

  const authProbePromise = (async (): Promise<ProbeResult> => {
    const t0 = Date.now();
    try {
      await adm.auth().listUsers(1);
      return { ok: true, latencyMs: Date.now() - t0 };
    } catch (err: any) {
      return {
        ok: false,
        latencyMs: Date.now() - t0,
        error: String(err?.message || 'FIREBASE_AUTH_PROBE_FAILED').slice(0, 120),
      };
    }
  })();

  const firestoreProbePromise = (async (): Promise<ProbeResult> => {
    const t0 = Date.now();
    try {
      await db.collection('systemConfig').doc('healthCheck').get();
      return { ok: true, latencyMs: Date.now() - t0 };
    } catch (err: any) {
      return {
        ok: false,
        latencyMs: Date.now() - t0,
        error: String(err?.message || 'FIRESTORE_PROBE_FAILED').slice(0, 120),
      };
    }
  })();

  const paytabsProfile = (process.env.PAYTABS_PROFILE_ID || '').trim();
  const paytabsKey = (process.env.PAYTABS_SERVER_KEY || '').trim();
  const paytabsConfigured = Boolean(paytabsProfile && paytabsKey);
  const paytabsBaseUrl = (process.env.PAYTABS_BASE_URL || 'https://secure-jordan.paytabs.com').replace(/\/$/, '');
  const paytabsQueryUrl = process.env.PAYTABS_QUERY_URL || `${paytabsBaseUrl}/payment/query`;

  const paytabsProbePromise: Promise<ProbeResult | null> = paytabsConfigured
    ? (async () => {
        const res = await timedHttpProbe(
          paytabsQueryUrl,
          {
            method: 'POST',
            headers: {
              Authorization: paytabsKey,
              'Content-Type': 'application/json',
            },
            body: JSON.stringify({ profile_id: Number(paytabsProfile), tran_ref: 'HEALTH_PING_0' }),
          },
          4000
        );
        // PayTabs returns 200 or 4xx (invalid tran_ref) when gateway & server key are reachable; 401/403 indicates auth issue, 5xx/timeout indicates down
        if (res.status === 401 || res.status === 403) {
          return { ...res, ok: false, error: `PAYTABS_AUTH_HTTP_${res.status}` };
        }
        if (res.status && res.status < 500) {
          return { ...res, ok: true };
        }
        return res;
      })()
    : Promise.resolve(null);

  const aiKey = (process.env.AI_GATEWAY_API_KEY || '').trim();
  const aiConfigured = Boolean(aiKey);
  const aiProbePromise: Promise<ProbeResult | null> = aiConfigured
    ? timedHttpProbe(
        'https://ai-gateway.vercel.sh/v1/models',
        {
          method: 'GET',
          headers: { Authorization: `Bearer ${aiKey}` },
        },
        4000
      )
    : Promise.resolve(null);

  const bucketName = (process.env.FIREBASE_STORAGE_BUCKET || '').trim();
  const storageConfigured = Boolean(bucketName);
  const storageProbePromise: Promise<ProbeResult | null> = storageConfigured
    ? (async () => {
        const t0 = Date.now();
        try {
          const [exists] = await adm.storage().bucket(bucketName).exists();
          return exists
            ? { ok: true, latencyMs: Date.now() - t0 }
            : { ok: false, latencyMs: Date.now() - t0, error: 'BUCKET_NOT_FOUND' };
        } catch (err: any) {
          return {
            ok: false,
            latencyMs: Date.now() - t0,
            error: String(err?.message || 'STORAGE_PROBE_FAILED').slice(0, 120),
          };
        }
      })()
    : Promise.resolve(null);

  const [authRes, fsRes, paytabsRes, aiRes, storageRes] = await Promise.all([
    authProbePromise,
    firestoreProbePromise,
    paytabsProbePromise,
    aiProbePromise,
    storageProbePromise,
  ]);

  const services: ServiceHealthProbe[] = [
    classifyProbeOutcome({
      service: 'firebaseAuth',
      configured: true,
      probe: authRes,
      lastCheckedIso: checkedAtIso,
    }),
    classifyProbeOutcome({
      service: 'firestore',
      configured: true,
      probe: fsRes,
      lastCheckedIso: checkedAtIso,
    }),
    {
      service: 'backendApi',
      status: 'OK',
      latencyMs: Math.max(0, Date.now() - requestStartMs),
      configured: true,
      lastCheckedIso: checkedAtIso,
    },
    classifyProbeOutcome({
      service: 'paytabs',
      configured: paytabsConfigured,
      probe: paytabsRes,
      lastCheckedIso: checkedAtIso,
      unconfiguredReason: 'PAYTABS_PROFILE_ID / PAYTABS_SERVER_KEY missing',
    }),
    classifyProbeOutcome({
      service: 'aiGateway',
      configured: aiConfigured,
      probe: aiRes,
      lastCheckedIso: checkedAtIso,
      unconfiguredReason: 'AI_GATEWAY_API_KEY missing',
    }),
    classifyProbeOutcome({
      service: 'storage',
      configured: storageConfigured,
      probe: storageRes,
      lastCheckedIso: checkedAtIso,
      unconfiguredReason: 'FIREBASE_STORAGE_BUCKET missing',
    }),
  ];

  const byName = new Map(services.map((s) => [s.service, s]));
  return {
    firebaseAuth: byName.get('firebaseAuth')!.status,
    firestore: byName.get('firestore')!.status,
    backendApi: 'OK',
    paytabs: byName.get('paytabs')!.status,
    aiGateway: byName.get('aiGateway')!.status,
    storage: byName.get('storage')!.status,
    paytabsConfigured,
    geminiGatewayConfigured: aiConfigured,
    storageConfigured,
    firestoreLatencyMs: fsRes.latencyMs,
    lastCheckedIso: checkedAtIso,
    services,
  };
}
