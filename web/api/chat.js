// ── Rafiq Al-Talib — Vercel Serverless Function: AI CORS proxy ────────────
// Deploy: set Vercel's Root Directory to `web` — this file is then served
// at POST /api/chat automatically (no package.json required).
//
// The browser client (web/ai-client.js) sends:
//   { url, apiKey, method?, body?, headers? }
// where `url` must point at one of the 8 official free-AI provider hosts
// below (strict allowlist — this is NOT an open proxy). The function adds
// the Authorization header (or the ?key= query param for Gemini), sets a
// browser User-Agent (some providers reject non-browser agents), forwards
// the request, and returns the upstream status code and body verbatim.
//
// Your personal API key is used in-transit only; nothing is stored here.

'use strict';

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

function corsHeaders(req) {
  const origin = (req && req.headers && req.headers.origin) || '*';
  return {
    'Access-Control-Allow-Origin': origin,
    'Access-Control-Allow-Methods': 'GET, POST, OPTIONS',
    'Access-Control-Allow-Headers': 'Content-Type, Authorization',
    'Access-Control-Max-Age': '86400',
    'Vary': 'Origin',
  };
}

function sendJson(res, req, status, obj) {
  const headers = corsHeaders(req);
  Object.keys(headers).forEach((k) => res.setHeader(k, headers[k]));
  return res.status(status).json(obj);
}

module.exports = async function handler(req, res) {
  if (req.method === 'OPTIONS') {
    const headers = corsHeaders(req);
    Object.keys(headers).forEach((k) => res.setHeader(k, headers[k]));
    return res.status(204).end();
  }
  if (req.method !== 'POST') {
    return sendJson(res, req, 405, { error: 'Method not allowed — use POST /api/chat' });
  }

  // Vercel pre-parses JSON bodies; tolerate a raw string body as well.
  let payload = req.body;
  if (typeof payload === 'string') {
    try { payload = JSON.parse(payload); } catch (_) {
      return sendJson(res, req, 400, { error: 'Invalid JSON body. Expected {url, apiKey, body}.' });
    }
  }
  if (!payload || typeof payload !== 'object') {
    return sendJson(res, req, 400, { error: 'Invalid JSON body. Expected {url, apiKey, body}.' });
  }

  const { url, apiKey, body, headers: extraHeaders } = payload;
  if (!url || typeof url !== 'string') {
    return sendJson(res, req, 400, { error: 'Missing "url" in request body.' });
  }

  let target;
  try {
    target = new URL(url);
  } catch (_) {
    return sendJson(res, req, 400, { error: 'Malformed "url".' });
  }
  if (!ALLOWED_HOSTS.has(target.hostname)) {
    return sendJson(res, req, 403, {
      error: 'Host not allowed: ' + target.hostname +
        '. This proxy only forwards to the 8 supported AI providers.',
    });
  }
  if (target.protocol !== 'https:') {
    return sendJson(res, req, 400, { error: 'Only https:// provider URLs are allowed.' });
  }

  const method = String(payload.method || 'POST').toUpperCase();
  if (method !== 'POST' && method !== 'GET') {
    return sendJson(res, req, 405, { error: 'Only GET and POST are proxied.' });
  }

  const cleanKey = String(apiKey || '').trim().replace(/\s+/g, '');
  const isGoogle = target.hostname === 'generativelanguage.googleapis.com';
  if (isGoogle && cleanKey) {
    target.searchParams.set('key', cleanKey);
  }

  const headers = {
    'User-Agent': BROWSER_UA,
    'Accept': 'application/json',
  };
  if (method === 'POST') headers['Content-Type'] = 'application/json';
  if (!isGoogle && cleanKey) headers['Authorization'] = 'Bearer ' + cleanKey;
  // Pass through harmless extra headers the client requested (e.g. OpenRouter referer).
  if (extraHeaders && typeof extraHeaders === 'object') {
    Object.keys(extraHeaders).forEach((k) => {
      const lk = k.toLowerCase();
      if (lk === 'host' || lk === 'authorization' || lk === 'cookie' || lk === 'content-length') return;
      headers[k] = String(extraHeaders[k]);
    });
  }

  let upstream;
  try {
    upstream = await fetch(target.toString(), {
      method,
      headers,
      body: method === 'POST' ? JSON.stringify(body == null ? {} : body) : undefined,
    });
  } catch (e) {
    return sendJson(res, req, 502, { error: 'Upstream fetch failed: ' + e.message });
  }

  const text = await upstream.text();
  const outHeaders = corsHeaders(req);
  outHeaders['Content-Type'] = upstream.headers.get('Content-Type') || 'application/json; charset=utf-8';
  Object.keys(outHeaders).forEach((k) => res.setHeader(k, outHeaders[k]));
  return res.status(upstream.status).send(text);
};
