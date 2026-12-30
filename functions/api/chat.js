// ── Rafiq Al-Talib — Cloudflare Pages Function: AI CORS proxy ─────────────
// Deploy target: Cloudflare Pages serves this file at POST /api/chat.
// The browser client (web/ai-client.js) sends:
//   { url, apiKey, method?, body?, headers? }
// where `url` must point at one of the 8 official free-AI provider hosts
// below (strict allowlist — this is NOT an open proxy). The function adds
// the Authorization header (or the ?key= query param for Gemini), sets a
// browser User-Agent (some providers reject non-browser agents), forwards
// the request, and returns the upstream response verbatim.
//
// Your personal API key is used in-transit only; nothing is stored here.

const ALLOWED_HOSTS = new Set([
  'generativelanguage.googleapis.com', // Google Gemini
  'api.cerebras.ai',                    // Cerebras
  'api.groq.com',                       // Groq
  'integrate.api.nvidia.com',           // NVIDIA NIM
  'models.inference.ai.azure.com',      // GitHub Models (Azure inference)
  'openrouter.ai',                      // OpenRouter
  'api.sambanova.ai',                   // SambaNova
  'api.z.ai',                           // Z.ai
]);

const BROWSER_UA =
  'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 ' +
  '(KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36';

function corsHeaders(request) {
  const origin = request.headers.get('Origin') || '*';
  return {
    'Access-Control-Allow-Origin': origin,
    'Access-Control-Allow-Methods': 'GET, POST, OPTIONS',
    'Access-Control-Allow-Headers': 'Content-Type, Authorization',
    'Access-Control-Max-Age': '86400',
    'Vary': 'Origin',
  };
}

function jsonResponse(request, status, obj) {
  return new Response(JSON.stringify(obj), {
    status,
    headers: { ...corsHeaders(request), 'Content-Type': 'application/json; charset=utf-8' },
  });
}

export async function onRequestOptions(context) {
  return new Response(null, { status: 204, headers: corsHeaders(context.request) });
}

export async function onRequest(context) {
  const { request } = context;
  if (request.method === 'OPTIONS') {
    return new Response(null, { status: 204, headers: corsHeaders(request) });
  }
  if (request.method !== 'POST') {
    return jsonResponse(request, 405, { error: 'Method not allowed — use POST /api/chat' });
  }

  let payload;
  try {
    payload = await request.json();
  } catch (_) {
    return jsonResponse(request, 400, { error: 'Invalid JSON body. Expected {url, apiKey, body}.' });
  }

  const { url, apiKey, body, headers: extraHeaders } = payload || {};
  if (!url || typeof url !== 'string') {
    return jsonResponse(request, 400, { error: 'Missing "url" in request body.' });
  }

  let target;
  try {
    target = new URL(url);
  } catch (_) {
    return jsonResponse(request, 400, { error: 'Malformed "url".' });
  }
  if (!ALLOWED_HOSTS.has(target.hostname)) {
    return jsonResponse(request, 403, {
      error: `Host not allowed: ${target.hostname}. This proxy only forwards to the 8 supported AI providers.`,
    });
  }
  if (target.protocol !== 'https:') {
    return jsonResponse(request, 400, { error: 'Only https:// provider URLs are allowed.' });
  }

  const method = (payload.method || 'POST').toUpperCase();
  if (method !== 'POST' && method !== 'GET') {
    return jsonResponse(request, 405, { error: 'Only GET and POST are proxied.' });
  }

  const cleanKey = (apiKey || '').trim().replace(/\s+/g, '');
  const isGoogle = target.hostname === 'generativelanguage.googleapis.com';
  if (isGoogle) {
    if (cleanKey) target.searchParams.set('key', cleanKey);
  }

  const headers = {
    'User-Agent': BROWSER_UA,
    'Accept': 'application/json',
  };
  if (method === 'POST') headers['Content-Type'] = 'application/json';
  if (!isGoogle && cleanKey) headers['Authorization'] = `Bearer ${cleanKey}`;
  // Pass through harmless extra headers the client requested (e.g. OpenRouter referer).
  if (extraHeaders && typeof extraHeaders === 'object') {
    for (const [k, v] of Object.entries(extraHeaders)) {
      const lk = k.toLowerCase();
      if (lk === 'host' || lk === 'authorization' || lk === 'cookie' || lk === 'content-length') continue;
      headers[k] = String(v);
    }
  }

  let upstream;
  try {
    upstream = await fetch(target.toString(), {
      method,
      headers,
      body: method === 'POST' ? JSON.stringify(body ?? {}) : undefined,
    });
  } catch (e) {
    return jsonResponse(request, 502, { error: `Upstream fetch failed: ${e.message}` });
  }

  const text = await upstream.text();
  return new Response(text, {
    status: upstream.status,
    headers: {
      ...corsHeaders(request),
      'Content-Type': upstream.headers.get('Content-Type') || 'application/json; charset=utf-8',
    },
  });
}
