/* ── Rafiq Al-Talib — Service Worker (offline-first static shell) ─────────
   Caches all relative app assets so the PWA works fully offline.
   AI calls are POSTs to /api/chat (or provider APIs) and are never cached. */
'use strict';

var CACHE = 'rafiq-talib-v22';
var CDN_CACHE = 'rafiq-talib-cdn-v22';
var PRECACHE_URLS = [
  './',
  './index.html',
  './styles.css',
  './app.js',
  './ai-client.js',
  './manifest.json',
  // jsPDF (CDN): precached for lecture/subject PDF downloads; the CDN runtime
  // cache below also stores it (and Tesseract/PptxGenJS) after first fetch.
  'https://cdn.jsdelivr.net/npm/jspdf@2.5.1/dist/jspdf.umd.min.js',
];

self.addEventListener('install', function (event) {
  event.waitUntil(
    caches.open(CACHE).then(function (cache) {
      // cache assets individually so one failure doesn't abort the install
      return Promise.allSettled(PRECACHE_URLS.map(function (u) { return cache.add(u); }));
    }).then(function () { return self.skipWaiting(); })
  );
});

self.addEventListener('activate', function (event) {
  event.waitUntil(
    caches.keys().then(function (keys) {
      return Promise.all(keys.map(function (k) {
        if (k !== CACHE && k !== CDN_CACHE) return caches.delete(k);
      }));
    }).then(function () { return self.clients.claim(); })
  );
});

self.addEventListener('fetch', function (event) {
  var req = event.request;
  if (req.method !== 'GET') return; // never intercept POSTs (incl. /api/chat)

  var url = new URL(req.url);

  // CDN libraries (PptxGenJS, Tesseract.js + worker/core): runtime-cache so
  // PowerPoint export and photo OCR keep working offline after the first load.
  if (url.hostname === 'cdn.jsdelivr.net') {
    event.respondWith(
      caches.open(CDN_CACHE).then(function (cache) {
        return cache.match(req).then(function (hit) {
          if (hit) return hit;
          return fetch(req).then(function (res) {
            if (res && res.status === 200) cache.put(req, res.clone());
            return res;
          });
        });
      })
    );
    return;
  }

  if (url.origin !== self.location.origin) return; // cross-origin (fonts, AI APIs): network only

  event.respondWith(
    caches.match(req, { ignoreSearch: true }).then(function (cached) {
      var network = fetch(req).then(function (res) {
        if (res && res.ok) {
          var copy = res.clone();
          caches.open(CACHE).then(function (cache) { cache.put(req, copy); });
        }
        return res;
      }).catch(function () { return cached; });
      // cache-first for instant offline loads; network refreshes in background
      return cached || network;
    })
  );
});
