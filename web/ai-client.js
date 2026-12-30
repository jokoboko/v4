/* ── Rafiq Al-Talib — Web AI client (8 free servers, single key field) ────
   Mirrors the Android GeminiClient: key sanitization, prefix auto-detect,
   selector fallback, prompt-hash cache, 503/429 model fallback (+ dynamic
   Gemini flash discovery), and a live Test Key.
   Transport: try the Cloudflare Pages proxy (./api/chat) first; if it 404s
   (static hosts such as GitHub Pages) fall back to a direct browser fetch.
*/
(function () {
  'use strict';

  var PROVIDERS = [
    {
      id: 'GEMINI', name: 'Google Gemini', shortName: 'Gemini',
      endpoint: 'https://generativelanguage.googleapis.com/v1beta/models/gemini-3.8-flash:generateContent',
      getKeyUrl: 'https://aistudio.google.com/apikey',
      primaryModel: 'gemini-3.8-flash', fallbackModel: 'gemini-3.5-flash-lite',
      keyPrefixes: ['AIza'],
    },
    {
      id: 'CEREBRAS', name: 'Cerebras', shortName: 'Cerebras',
      endpoint: 'https://api.cerebras.ai/v1/chat/completions',
      getKeyUrl: 'https://cloud.cerebras.ai',
      primaryModel: 'qwen-3-32b', fallbackModel: 'llama-3.3-70b',
      keyPrefixes: ['csk-'],
    },
    {
      id: 'GROQ', name: 'Groq', shortName: 'Groq',
      endpoint: 'https://api.groq.com/openai/v1/chat/completions',
      getKeyUrl: 'https://console.groq.com/keys',
      primaryModel: 'llama-3.3-70b-versatile', fallbackModel: 'llama-3.1-8b-instant',
      keyPrefixes: ['gsk_'],
    },
    {
      id: 'NVIDIA', name: 'NVIDIA NIM', shortName: 'NVIDIA',
      endpoint: 'https://integrate.api.nvidia.com/v1/chat/completions',
      getKeyUrl: 'https://build.nvidia.com',
      primaryModel: 'nvidia/nemotron-3-ultra-550b-a55b',
      fallbackModel: 'meta/llama-3.1-8b-instruct',
      keyPrefixes: ['nvapi-'],
    },
    {
      id: 'GITHUB', name: 'GitHub Models', shortName: 'GitHub',
      endpoint: 'https://models.inference.ai.azure.com/chat/completions',
      getKeyUrl: 'https://github.com/settings/tokens',
      primaryModel: 'gpt-4o-mini', fallbackModel: 'Meta-Llama-3.3-70B-Instruct',
      keyPrefixes: ['ghp_', 'github_pat_'],
    },
    {
      id: 'OPENROUTER', name: 'OpenRouter', shortName: 'OpenRouter',
      endpoint: 'https://openrouter.ai/api/v1/chat/completions',
      getKeyUrl: 'https://openrouter.ai/keys',
      primaryModel: 'openrouter/free', fallbackModel: 'google/gemma-4-31b-it:free',
      keyPrefixes: ['sk-or-'],
    },
    {
      id: 'SAMBANOVA', name: 'SambaNova', shortName: 'SambaNova',
      endpoint: 'https://api.sambanova.ai/v1/chat/completions',
      getKeyUrl: 'https://cloud.sambanova.ai',
      primaryModel: 'Meta-Llama-3.3-70B-Instruct', fallbackModel: 'DeepSeek-V3.1',
      keyPrefixes: [],
    },
    {
      id: 'ZAI', name: 'Z.ai', shortName: 'Z.ai',
      endpoint: 'https://api.z.ai/api/paas/v4/chat/completions',
      getKeyUrl: 'https://z.ai',
      primaryModel: 'glm-4.7-flash', fallbackModel: 'glm-4.5-flash',
      keyPrefixes: [],
    },
  ];

  var SETTINGS_KEY = 'rafiq_web_settings_v1';
  var CACHE_KEY = 'rafiq_ai_cache_v1';
  var CACHE_MAX = 120;
  var proxyBroken = false; // set after the first 404/network failure this session

  /* ── settings (provider + personal key; NEVER exported to backup JSON) ── */
  function getSettings() {
    try {
      var raw = localStorage.getItem(SETTINGS_KEY);
      if (raw) {
        var s = JSON.parse(raw);
        return {
          lang: s.lang || 'ar',
          theme: s.theme || 'auto',
          provider: s.provider || 'GEMINI',
          apiKey: s.apiKey || '',
        };
      }
    } catch (e) { /* corrupted settings -> defaults */ }
    return { lang: 'ar', theme: 'auto', provider: 'GEMINI', apiKey: '' };
  }

  function setSettings(patch) {
    var cur = getSettings();
    var next = Object.assign({}, cur, patch || {});
    try { localStorage.setItem(SETTINGS_KEY, JSON.stringify(next)); } catch (e) {}
    return next;
  }

  /* ── key handling (identical rules to the Android app) ────────────────── */
  function sanitizeKey(rawKey) {
    return (rawKey || '').trim().replace(/\s+/g, '');
  }

  function providerById(id) {
    for (var i = 0; i < PROVIDERS.length; i++) {
      if (PROVIDERS[i].id === id) return PROVIDERS[i];
    }
    return PROVIDERS[0];
  }

  function detectProviderByPrefix(rawKey) {
    var clean = sanitizeKey(rawKey);
    if (!clean) return null;
    for (var i = 0; i < PROVIDERS.length; i++) {
      var prefixes = PROVIDERS[i].keyPrefixes;
      for (var j = 0; j < prefixes.length; j++) {
        if (clean.indexOf(prefixes[j]) === 0) return PROVIDERS[i];
      }
    }
    return null;
  }

  function resolveProvider(rawKey, selectedId) {
    return detectProviderByPrefix(rawKey) || providerById(selectedId);
  }

  /* ── local prompt-hash response cache ─────────────────────────────────── */
  function hashString(str) {
    var h1 = 0xdeadbeef, h2 = 0x41c6ce57;
    for (var i = 0; i < str.length; i++) {
      var ch = str.charCodeAt(i);
      h1 = Math.imul(h1 ^ ch, 2654435761);
      h2 = Math.imul(h2 ^ ch, 1597334677);
    }
    h1 = Math.imul(h1 ^ (h1 >>> 16), 2246822507) ^ Math.imul(h2 ^ (h2 >>> 13), 3266489909);
    h2 = Math.imul(h2 ^ (h2 >>> 16), 2246822507) ^ Math.imul(h1 ^ (h1 >>> 13), 3266489909);
    return ('0000000' + (h2 >>> 0).toString(16)).slice(-8) + ('0000000' + (h1 >>> 0).toString(16)).slice(-8);
  }

  function cacheGet(cacheKey) {
    try {
      var all = JSON.parse(localStorage.getItem(CACHE_KEY) || '{}');
      var hit = all[cacheKey];
      return hit && hit.text ? hit.text : null;
    } catch (e) { return null; }
  }

  function cachePut(cacheKey, text) {
    try {
      var all = JSON.parse(localStorage.getItem(CACHE_KEY) || '{}');
      all[cacheKey] = { text: text, ts: Date.now() };
      var keys = Object.keys(all);
      if (keys.length > CACHE_MAX) {
        keys.sort(function (a, b) { return (all[a].ts || 0) - (all[b].ts || 0); });
        keys.slice(0, keys.length - CACHE_MAX).forEach(function (k) { delete all[k]; });
      }
      localStorage.setItem(CACHE_KEY, JSON.stringify(all));
    } catch (e) { /* storage full/blocked: cache is best-effort */ }
  }

  function cacheKeyFor(providerId, cleanKey, prompt) {
    var fp = cleanKey ? cleanKey.slice(-4) : 'nokey';
    return hashString(providerId + '|' + fp + '|' + prompt);
  }

  /* ── transport: Pages proxy first, direct fetch fallback ──────────────── */
  var CORS_STRICT = { NVIDIA: true, SAMBANOVA: true, ZAI: true };

  function directUrl(provider, url, cleanKey) {
    if (provider.id !== 'GEMINI') return url;
    var sep = url.indexOf('?') >= 0 ? '&' : '?';
    return url + sep + 'key=' + encodeURIComponent(cleanKey);
  }

  // Returns {status, text} — never throws for HTTP errors, only for network CORS failures.
  async function transport(provider, url, cleanKey, method, body, extraHeaders) {
    if (!proxyBroken) {
      try {
        var res = await fetch('./api/chat', {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({ url: url, apiKey: cleanKey, method: method, body: body, headers: extraHeaders || {} }),
        });
        if (res.status !== 404) {
          return { status: res.status, text: await res.text() };
        }
        proxyBroken = true; // static host (e.g. GitHub Pages): go direct from now on
      } catch (e) {
        proxyBroken = true; // proxy unreachable: go direct
      }
    }
    var headers = { 'Accept': 'application/json' };
    if (method === 'POST') headers['Content-Type'] = 'application/json';
    if (provider.id !== 'GEMINI' && cleanKey) headers['Authorization'] = 'Bearer ' + cleanKey;
    if (extraHeaders) {
      Object.keys(extraHeaders).forEach(function (k) { headers[k] = extraHeaders[k]; });
    }
    var dres;
    try {
      dres = await fetch(directUrl(provider, url, cleanKey), {
        method: method,
        headers: headers,
        body: method === 'POST' ? JSON.stringify(body) : undefined,
      });
    } catch (e) {
      var hint = CORS_STRICT[provider.id]
        ? ' — this provider may block direct browser calls (CORS). Deploy a proxy (Cloudflare functions/api/chat.js or Vercel web/api/chat.js) or pick another server.'
        : '';
      throw new Error('Network/CORS error contacting ' + provider.shortName + hint);
    }
    return { status: dres.status, text: await dres.text() };
  }

  function httpError(status, text) {
    var snippet = (text || '').replace(/\s+/g, ' ').slice(0, 300);
    return new Error('HTTP ' + status + (snippet ? ': ' + snippet : ''));
  }

  function parseJson(text) {
    try { return JSON.parse(text); } catch (e) { return null; }
  }

  /* ── Gemini native ────────────────────────────────────────────────────── */
  function geminiUrlForModel(model) {
    return 'https://generativelanguage.googleapis.com/v1beta/models/' + model + ':generateContent';
  }

  async function geminiChat(provider, cleanKey, prompt, maxTokens) {
    var models = [provider.primaryModel, provider.fallbackModel];
    var lastErr = null;
    for (var i = 0; i < models.length; i++) {
      var body = {
        contents: [{ parts: [{ text: prompt }] }],
        generationConfig: { temperature: 0.7, maxOutputTokens: maxTokens || 2048 },
      };
      var r = await transport(provider, geminiUrlForModel(models[i]), cleanKey, 'POST', body, null);
      if (r.status >= 200 && r.status < 300) {
        var j = parseJson(r.text);
        var parts = j && j.candidates && j.candidates[0] && j.candidates[0].content
          ? j.candidates[0].content.parts : null;
        if (parts && parts.length) {
          return parts.map(function (p) { return p.text || ''; }).join('');
        }
        throw new Error('Empty Gemini response: ' + (r.text || '').slice(0, 200));
      }
      lastErr = httpError(r.status, r.text);
      if (r.status === 503 || r.status === 429) {
        // Dynamic flash discovery: list models, pick the first flash model, retry once.
        var discovered = await geminiDiscover(provider, cleanKey);
        if (discovered && models.indexOf(discovered) < 0) {
          var body2 = {
            contents: [{ parts: [{ text: prompt }] }],
            generationConfig: { temperature: 0.7, maxOutputTokens: maxTokens || 2048 },
          };
          var r2 = await transport(provider, geminiUrlForModel(discovered), cleanKey, 'POST', body2, null);
          if (r2.status >= 200 && r2.status < 300) {
            var j2 = parseJson(r2.text);
            var parts2 = j2 && j2.candidates && j2.candidates[0] && j2.candidates[0].content
              ? j2.candidates[0].content.parts : null;
            if (parts2 && parts2.length) {
              return parts2.map(function (p) { return p.text || ''; }).join('');
            }
          }
          lastErr = httpError(r2.status, r2.text);
        }
        continue;
      }
      throw lastErr; // 4xx (bad key etc.): surface exactly, no retry
    }
    throw lastErr || new Error('Gemini request failed.');
  }

  async function geminiDiscover(provider, cleanKey) {
    try {
      var url = 'https://generativelanguage.googleapis.com/v1beta/models';
      var r = await transport(provider, url, cleanKey, 'GET', null, null);
      if (r.status < 200 || r.status >= 300) return null;
      var j = parseJson(r.text);
      var list = (j && j.models) || [];
      for (var i = 0; i < list.length; i++) {
        var name = list[i].name || '';
        var short = name.replace(/^models\//, '');
        if (short.indexOf('flash') >= 0 && (list[i].supportedGenerationMethods || []).indexOf('generateContent') >= 0) {
          return short;
        }
      }
    } catch (e) { /* discovery is best-effort */ }
    return null;
  }

  /* ── OpenAI-compatible ────────────────────────────────────────────────── */
  async function openAIChat(provider, cleanKey, prompt, maxTokens) {
    var models = [provider.primaryModel, provider.fallbackModel];
    var lastErr = null;
    for (var i = 0; i < models.length; i++) {
      var body = {
        model: models[i],
        messages: [{ role: 'user', content: prompt }],
        temperature: 0.7,
        max_tokens: maxTokens || 2048,
      };
      var r = await transport(provider, provider.endpoint, cleanKey, 'POST', body, null);
      if (r.status >= 200 && r.status < 300) {
        var j = parseJson(r.text);
        var content = j && j.choices && j.choices[0] && j.choices[0].message
          ? j.choices[0].message.content : null;
        if (content) return content;
        throw new Error('Empty response from ' + provider.shortName + ': ' + (r.text || '').slice(0, 200));
      }
      lastErr = httpError(r.status, r.text);
      if (r.status === 503 || r.status === 429 || r.status === 404) continue; // try fallback model
      throw lastErr;
    }
    throw lastErr || new Error(provider.shortName + ' request failed.');
  }

  /* ── public chat() ────────────────────────────────────────────────────── */
  async function chat(prompt, opts) {
    opts = opts || {};
    var settings = getSettings();
    var cleanKey = sanitizeKey(settings.apiKey);
    var provider = resolveProvider(settings.apiKey, settings.provider);
    if (!cleanKey) {
      throw new Error('NO_KEY: Add your personal API key first (cloud icon, top bar).');
    }
    var cKey = cacheKeyFor(provider.id, cleanKey, prompt);
    if (!opts.bypassCache) {
      var cached = cacheGet(cKey);
      if (cached) return cached;
    }
    var text = provider.id === 'GEMINI'
      ? await geminiChat(provider, cleanKey, prompt, opts.maxTokens)
      : await openAIChat(provider, cleanKey, prompt, opts.maxTokens);
    text = (text || '').trim();
    if (text) cachePut(cKey, text);
    return text;
  }

  /* ── Test Key: live, cache-bypassing, exact error surfacing ───────────── */
  async function testKey() {
    var settings = getSettings();
    var cleanKey = sanitizeKey(settings.apiKey);
    if (!cleanKey) throw new Error('EMPTY_KEY');
    var provider = resolveProvider(settings.apiKey, settings.provider);
    var reply = provider.id === 'GEMINI'
      ? await geminiChat(provider, cleanKey, 'Reply with exactly: OK', 16)
      : await openAIChat(provider, cleanKey, 'Reply with exactly: OK', 16);
    return { ok: true, provider: provider, reply: (reply || '').trim() };
  }

  /* ── Vision (photo → text): Gemini inlineData / OpenAI-compatible image_url ── */
  var VISION_PROVIDERS = { GEMINI: 1, OPENROUTER: 1, GITHUB: 1, NVIDIA: 1, GROQ: 1 };
  function parseImageDataUri(dataUri) {
    var m = /^data:([^;,]+);base64,(.*)$/.exec(String(dataUri || ''));
    return m ? { mime: m[1], data: m[2] } : null;
  }
  function visionSupported() {
    var st = getSettings();
    if (!sanitizeKey(st.apiKey)) return false;
    var prov = resolveProvider(st.apiKey, st.provider);
    return !!(prov && VISION_PROVIDERS[prov.id]);
  }
  async function geminiVision(provider, cleanKey, prompt, img, maxTokens) {
    var models = [provider.primaryModel, provider.fallbackModel];
    var lastErr = null;
    for (var i = 0; i < models.length; i++) {
      var body = {
        contents: [{ parts: [{ text: prompt }, { inlineData: { mimeType: img.mime, data: img.data } }] }],
        generationConfig: { temperature: 0.4, maxOutputTokens: maxTokens || 2048 },
      };
      var r = await transport(provider, geminiUrlForModel(models[i]), cleanKey, 'POST', body, null);
      if (r.status >= 200 && r.status < 300) {
        var j = parseJson(r.text);
        var parts = j && j.candidates && j.candidates[0] && j.candidates[0].content
          ? j.candidates[0].content.parts : null;
        if (parts && parts.length) return parts.map(function (pp) { return pp.text || ''; }).join('');
        throw new Error('Empty Gemini vision response: ' + (r.text || '').slice(0, 200));
      }
      lastErr = httpError(r.status, r.text);
      if (r.status !== 503 && r.status !== 429) throw lastErr;
    }
    throw lastErr || new Error('Gemini vision failed.');
  }
  async function openAIVision(provider, cleanKey, prompt, dataUri, maxTokens) {
    var models = [provider.primaryModel, provider.fallbackModel];
    var lastErr = null;
    for (var i = 0; i < models.length; i++) {
      var body = {
        model: models[i],
        messages: [{ role: 'user', content: [{ type: 'text', text: prompt }, { type: 'image_url', image_url: { url: dataUri } }] }],
        temperature: 0.4,
        max_tokens: maxTokens || 2048,
      };
      var r = await transport(provider, provider.endpoint, cleanKey, 'POST', body, null);
      if (r.status >= 200 && r.status < 300) {
        var j = parseJson(r.text);
        var content = j && j.choices && j.choices[0] && j.choices[0].message
          ? j.choices[0].message.content : null;
        if (typeof content === 'string' && content) return content;
        if (Array.isArray(content)) return content.map(function (c) { return c.text || ''; }).join('');
        throw new Error('Empty response from ' + provider.shortName + ': ' + (r.text || '').slice(0, 200));
      }
      lastErr = httpError(r.status, r.text);
      if (r.status !== 503 && r.status !== 429) throw lastErr;
    }
    throw lastErr || new Error('Vision request failed.');
  }
  async function chatVision(prompt, dataUri, maxTokens) {
    var st = getSettings();
    var cleanKey = sanitizeKey(st.apiKey);
    if (!cleanKey) throw new Error('NO_KEY');
    var provider = resolveProvider(st.apiKey, st.provider);
    if (!VISION_PROVIDERS[provider.id]) throw new Error('VISION_UNSUPPORTED');
    var img = parseImageDataUri(dataUri);
    if (!img) throw new Error('INVALID_IMAGE');
    if (provider.id === 'GEMINI') return geminiVision(provider, cleanKey, prompt, img, maxTokens);
    return openAIVision(provider, cleanKey, prompt, dataUri, maxTokens);
  }

  window.RafiqAI = {
    PROVIDERS: PROVIDERS,
    sanitizeKey: sanitizeKey,
    providerById: providerById,
    detectProviderByPrefix: detectProviderByPrefix,
    resolveProvider: resolveProvider,
    getSettings: getSettings,
    setSettings: setSettings,
    chat: chat,
    chatVision: chatVision,
    visionSupported: visionSupported,
    testKey: testKey,
    hasKey: function () { return !!sanitizeKey(getSettings().apiKey); },
    isOnlineReady: function () { return !!sanitizeKey(getSettings().apiKey); },
  };
})();
