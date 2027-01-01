# تقرير الأمان الموثق — Security Audit Report

**Repository:** `jokoboko/v4` · **Scope:** `web/` (PWA client) + repo-root config · **Service Worker:** `rafiq-talib-v22`
**Date:** 2026-12-31 · **Method:** evidence-based code audit — `git grep` secret-pattern scans over tracked
history, line-by-line inspection of key handling / rendering / upload paths, external-resource inventory,
plus the jsdom regression suite (zero console errors). Every item below cites exact `file:line` evidence.

**Legend / مفتاح الحالات**

| Marker | Meaning |
|---|---|
| ✅ موثق ومُطبّق | Verified & Hardened — enforced in code today |
| 🛡️ محمي معمارياً | Client-Side / N/A — not applicable to this architecture |
| 📋 توصيات مستقبلية | Future Phase — planned hardening when the relevant feature ships |

Items marked **[v22]** were gaps found by this audit and patched in the same release.

---

## أ — تاريخ Git والأسرار · Git History & Secrets (`تاريخ Git` / `ملف مكشوف`)

| # | Check (فحص) | Status | Evidence (دليل) |
|---|---|---|---|
| 1 | No hardcoded API keys/tokens in tracked files or recent history | ✅ موثق ومُطبّق | `git grep -E "AIza…{20,}\|csk-…\|gsk_…\|nvapi-…\|sk-or-…\|ghp_…"` over all tracked files: only hit is the explicitly fake unit-test key `sk-or-v1-fakeOpenRouterKey` (`app/src/test/java/com/udl/rafiqstudent/ClientAndLogicTest.kt:61`). The only real key-shaped strings in `web/` are provider **prefix detectors** (`web/ai-client.js:17,24,31,39` — `'AIza'`, `'csk-'`, `'gsk_'`, `'nvapi-'`), which match user-supplied keys and contain no secret material. |
| 2 | No `.env` / secret files tracked in git | ✅ موثق ومُطبّق | `git ls-files \| grep -i "env\|secret\|pem\|key"` → only `src/vite-env.d.ts` (TypeScript ambient types, no secrets). No `.env*`, `.pem`, or credential files in the tree. |
| 3 | `.gitignore` blocks env files & credential material **[v22]** | ✅ موثق ومُطبّق | `.gitignore:29-36` — `.env`, `.env.*` (with `!.env.example` allowance), `*.pem`, `*.p12`, `credentials*.json`, `service-account*.json` (block added in this audit; previously only `local.properties` was covered). |
| 4 | Android signing/keystore material ignored | ✅ موثق ومُطبّق | `.gitignore` — `local.properties` (may hold the Gemini key, per its own comment), `*.jks`, `*.keystore`; `local.properties.example` is the only committed local-config file and contains no secret. |

## ب — مفاتيح API · API Keys Protection (`مفاتيح API`)

| # | Check (فحص) | Status | Evidence (دليل) |
|---|---|---|---|
| 5 | Keys live only in on-device browser storage | ✅ موثق ومُطبّق | Keys are stored solely in `localStorage` under `rafiq_web_settings_v1` — read `web/ai-client.js:71,79`, written `web/ai-client.js:96`. No key is ever sent anywhere except the user-chosen provider's own API endpoint (or the optional stateless CORS proxy, `functions/api/chat.js`, which stores nothing). |
| 6 | Key inputs masked in the UI | ✅ موثق ومُطبّق | The API-key field is `type="password"` with `autocomplete="off"` and `spellcheck="false"` — `web/index.html:156`. |
| 7 | Keys stripped from JSON backup exports | ✅ موثق ومُطبّق | `buildBackup()` (`web/app.js:3169`) deliberately excludes settings entirely (comment at `web/app.js:3170`: *"settings (which contain the API key) are deliberately excluded"*); the export object contains profile/modules/decks/listings/bmc/lectures only. Export call sites: `web/app.js:5592,5970`. |
| 8 | Users informed keys never leave the device / are never exported | ✅ موثق ومُطبّق | In-app privacy strings: `gatePrivacy` (`web/app.js:85`) and `apiPrivacy` (`web/app.js:93`) — *"مفتاح API الشخصي لا يُصدَّر أبداً في ملفات النسخ الاحتياطي"* / "Your API key is never included in backup exports", matching the actual code behavior in #7. |
| 9 | Provider auto-detection uses prefixes only (no key material in repo) | ✅ موثق ومُطبّق | `web/ai-client.js:17` (`AIza`), `:24` (`csk-`), `:31` (`gsk_`), `:39` (`nvapi-`) — detection runs locally against the user's own input. |
| 10 | Key rotation & cloud vault | 📋 توصيات مستقبلية | Future Phase: when cloud sync launches, move keys to a server-side vault with per-user rotation/revocation. Today there is no server account system, so keys never leave the device by design (see #5, #27). |

## ج — حماية XSS وفحص النماذج · XSS & Input Sanitization (`حماية XSS` / `فحص النماذج`)

| # | Check (فحص) | Status | Evidence (دليل) |
|---|---|---|---|
| 11 | Central HTML-escaping helper (`escapeHtml`) applied before rendering untrusted strings | ✅ موثق ومُطبّق | `esc()` at `web/app.js:13-17` escapes `& < > " '`; ~497 call sites across `web/app.js` cover user text, titles, filenames, URLs, and AI/OCR output before any `innerHTML` insertion. |
| 12 | AI Markdown responses sanitized (escape-first rendering) | ✅ موثق ومُطبّق | `mdToHtml()` (`web/app.js:241`) runs `esc(t)` at `web/app.js:245` **before** any Markdown transform (`**bold**`, headings, lists), so model output can never inject markup. |
| 13 | OCR-extracted text escaped on render/search snippets | ✅ موثق ومُطبّق | Search snippets wrap OCR fragments in `esc(...)` — `web/app.js:4094`. OCR text is treated as hostile input everywhere it is rendered. |
| 14 | User-entered titles & filenames escaped (lectures, subjects, listings) | ✅ موثق ومُطبّق | E.g. uploaded-file chips render the filename via `esc(p.name)` — `web/app.js:5386`; subject/lecture/listing titles pass through `esc()` at render (see #11 call-site count). |
| 15 | No dangerous HTML sinks (`eval`, `new Function`, `document.write`, `insertAdjacentHTML`, `outerHTML`) | ✅ موثق ومُطبّق | `grep` over `web/app.js`, `web/ai-client.js`, `web/index.html`: **zero matches**. The only script-execution vector is the pinned/SRI-checked CDN loaders (#24–#25). |
| 16 | `innerHTML` audit (75 usages, all template-fed) | ✅ موثق ومُطبّق | 75 `innerHTML` assignments in `web/app.js`; every dynamic interpolation sampled (AI Markdown #12, OCR snippets #13, upload previews #14, campus cards) goes through `esc()` or numeric/enum values. No raw user/AI string reaches a sink unescaped. |
| 17 | Content-Security-Policy header | 📋 توصيات مستقبلية | Future Phase: add a strict `Content-Security-Policy` once the inline-data-URI image/asset surface is fully inventoried (the app renders many `data:` images, so CSP needs careful `img-src` rules). Clickjacking/sniffing protections are already live via `vercel.json` (#22). |

## د — رفع الملفات · File Upload Validation (`رفع الملفات`)

| # | Check (فحص) | Status | Evidence (دليل) |
|---|---|---|---|
| 18 | Upload pickers restricted by type (`accept`) | ✅ موثق ومُطبّق | Lectures: `accept="image/*,.pdf,.doc,.docx,.txt"` (`web/app.js:5339`); campus facility photos: `accept="image/*"` (`web/app.js:5098`); inventor/academia/market/slide images: `accept="image/*"` (`web/app.js:919,1105,2035,2696`); backup import: `accept=".json,application/json"` (`web/index.html:141,189`). `accept` is only a picker hint — enforcement is in #19–#21. |
| 19 | Image uploads validated (MIME + decode) with size cap **[v22]** | ✅ موثق ومُطبّق | `compressImageFileMeta()` (`web/app.js:3287`) now rejects: missing file, **>15MB** (`FILE_TOO_LARGE`, `:3289`), and declared non-image MIME (`NOT_AN_IMAGE`, `:3290`); the file must additionally decode as a real image (`IMG_LOAD` rejection retained). All callers handle rejection with toasts (e.g. campus photo saver `web/app.js:5109-5125`). |
| 20 | Lecture document uploads validated (allowlist + size cap) **[v22]** | ✅ موثق ومُطبّق | `luAddFile()` (`web/app.js:5409`): **25MB cap** (`MAX_LU_FILE`, `:5410-5414`) and a document allowlist — PDF/Word(`msword`, OOXML)/TXT by MIME **or** extension (`okDocType`, `:5417-5422`); anything else is rejected with a trilingual toast before processing. Previously non-image files of any type/size were accepted — closed in this audit. |
| 21 | Backup-import guarded (size cap + JSON shape validation) **[v22]** | ✅ موثق ومُطبّق | `importBackupFile()` (`web/app.js:3218`) rejects files **>5MB** (`:3220-3224`), parses JSON inside `try/catch`, and `applyBackup()` throws `INVALID` on non-object/missing-core-shape payloads (`web/app.js:3194,3196`) before touching state. |

## هـ — ترويسات الأمان والمكتبات · Security Headers, HTTPS & Libraries (`ترويسات الأمان` / `المكتبات`)

| # | Check (فحص) | Status | Evidence (دليل) |
|---|---|---|---|
| 22 | Strict security headers on all routes **[v22]** | ✅ موثق ومُطبّق | `vercel.json` (created in this audit) sets on `/(.*)`: `X-Content-Type-Options: nosniff` (`vercel.json:7`), `X-Frame-Options: SAMEORIGIN`, `Referrer-Policy: strict-origin-when-cross-origin`, `Permissions-Policy: camera=(self), microphone=(self), geolocation=(self)`; plus `Cache-Control: no-cache` on `/sw.js`. Note: headers apply on Vercel; on GitHub Pages they are documented here as a deployment requirement (see #27 note). |
| 23 | HTTPS-only external resources | ✅ موثق ومُطبّق | `grep "http://"` over `web/index.html`, `web/app.js`, `web/sw.js`: **zero references** (excluding inert `xmlns`). All fonts/CDN/manifest resources are `https://` (`web/index.html:20-22,285-287`). |
| 24 | External libraries version-pinned **[v22]** | ✅ موثق ومُطبّق | `web/index.html:285` `pptxgenjs@3.9.0`, `:286` `tesseract.js@5.0.5` (tightened in this audit from the floating `@5` major range), `:287` `jspdf@2.5.1`; service-worker precache uses the same pinned jsPDF URL (`web/sw.js:17`). |
| 25 | Subresource Integrity (SRI) on CDN scripts **[v22]** | ✅ موثق ومُطبّق | All three CDN scripts carry `integrity="sha384-…"` + `crossorigin="anonymous"` (`web/index.html:285-287`; hashes computed from the official npm tarballs for the pinned versions). The dynamic jsPDF fallback loader sets the same hash — `web/app.js:4244` (`sc.integrity`). |
| 26 | External links protected against reverse tabnabbing **[v22]** | ✅ موثق ومُطبّق | Every `target="_blank"` link now uses `rel="noopener noreferrer"`: campus Maps buttons (`web/app.js:4768,4820`), station Maps link (`web/app.js:4969`), and the API-key help link (`web/index.html:161`). |
| 27 | Server-side attack surface (payments, SQL, session cookies) | 🛡️ محمي معمارياً | Client-Side / N/A: the app is a static, offline-first PWA with **no backend database, no payments, and no session cookies** to attack. The only server component is the optional stateless Cloudflare CORS proxy (`functions/api/chat.js`), which holds no keys and stores nothing. The in-browser `wallet` figure is a local simulator value, never charged. Deployment note: serve `vercel.json` headers (#22) on the production host; GitHub Pages cannot set custom headers, so Vercel (or a reverse proxy) is the recommended production target. |

---

## ملخص الإصلاحات في هذه المراجعة · Fixes applied in v22

1. `.gitignore`: `.env*` / `*.pem` / `*.p12` / credential JSONs blocked (#3).
2. `vercel.json` created: `nosniff`, `SAMEORIGIN`, `Referrer-Policy`, `Permissions-Policy`, SW `no-cache` (#22).
3. `tesseract.js` pinned `@5` → `@5.0.5`; SRI `sha384` + `crossorigin` on all 3 CDN scripts and on the dynamic jsPDF loader (#24–#25).
4. `rel="noopener noreferrer"` on all external `target="_blank"` links (#26).
5. `luAddFile`: 25MB cap + PDF/Word/TXT allowlist for lecture uploads (#20).
6. `compressImageFileMeta`: 15MB cap + non-image MIME rejection for all image uploads (#19).
7. `importBackupFile`: 5MB cap before JSON parse (#21).
8. Service Worker cache bumped to `rafiq-talib-v22` (`web/sw.js:6`).

**Verification:** `node --check web/app.js web/ai-client.js web/sw.js` clean · security gate (static + DOM:
`vercel.json` headers, `.gitignore` rules, SRI attributes, masked key input, upload guards, key-free backup)
plus the full jsdom regression suite green with zero console errors · local server smoke (`200` on all assets).

**Future phases (📋):** Content-Security-Policy header (#17) and server-side key vault/rotation when cloud
sync launches (#10), and a strict header-serving production host per #27.
