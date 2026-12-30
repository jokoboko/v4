/* ── Rafiq Al-Talib — Web PWA application ─────────────────────────────────
   One single-file app implementing all 8 branches on top of localStorage:
   Home+GPA • Inventor Lab (7 tools) • Academia • Internships & Competence
   Test • Thesis 1275 (BMC) • Presenter (slides/tables/charts) • Marketplace
   • Logistics. AI features route through window.RafiqAI (ai-client.js);
   every AI feature has a smart offline template fallback. */
(function () {
  'use strict';

  /* ── tiny utils ────────────────────────────────────────────────────────── */
  var $ = function (s, r) { return (r || document).querySelector(s); };
  var $$ = function (s, r) { return Array.prototype.slice.call((r || document).querySelectorAll(s)); };
  function esc(s) {
    return String(s == null ? '' : s).replace(/[&<>"']/g, function (c) {
      return { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c];
    });
  }
  function lang() { return window.RafiqAI.getSettings().lang || 'ar'; }
  function tr(ar, fr, en) { var l = lang(); return l === 'fr' ? fr : (l === 'en' ? en : ar); }
  function uid(p) { return (p || 'id') + Date.now().toString(36) + Math.random().toString(36).slice(2, 7); }
  function num(v, d) { var n = parseFloat(String(v).replace(',', '.')); return isNaN(n) ? (d === undefined ? 0 : d) : n; }
  function fmt2(n) { return (Math.round(n * 100) / 100).toString().replace(/\.0+$/, '').replace(/(\.\d)0$/, '$1'); }
  function toast(msg, kind) {
    var box = $('#toasts'); if (!box) return;
    var t = document.createElement('div');
    t.className = 'toast' + (kind ? ' ' + kind : '');
    t.textContent = msg;
    box.appendChild(t);
    setTimeout(function () { t.style.opacity = '0'; t.style.transition = 'opacity .4s'; }, 3200);
    setTimeout(function () { t.remove(); }, 3700);
  }
  function copyText(text, okMsg) {
    function done() { toast(okMsg || tr('تم النسخ ✓', 'Copié ✓', 'Copied ✓'), 'ok'); }
    if (navigator.clipboard && navigator.clipboard.writeText) {
      navigator.clipboard.writeText(text).then(done, function () { fallbackCopy(text); done(); });
    } else { fallbackCopy(text); done(); }
  }
  function fallbackCopy(text) {
    var ta = document.createElement('textarea');
    ta.value = text; ta.style.position = 'fixed'; ta.style.opacity = '0';
    document.body.appendChild(ta); ta.select();
    try { document.execCommand('copy'); } catch (e) {}
    ta.remove();
  }
  function download(name, content, type) {
    var blob = new Blob([content], { type: type || 'text/plain;charset=utf-8' });
    var a = document.createElement('a');
    a.href = URL.createObjectURL(blob); a.download = name;
    document.body.appendChild(a); a.click();
    setTimeout(function () { URL.revokeObjectURL(a.href); a.remove(); }, 400);
  }
  function printHTML(html, mode) {
    var pa = $('#printArea');
    pa.className = mode || '';
    pa.innerHTML = html;
    setTimeout(function () { window.print(); }, 60);
  }

  /* ── i18n for static chrome ────────────────────────────────────────────── */
  var I18N = {
    appTitle: { ar: 'رفيق الطالب', fr: 'Rafiq Al-Talib', en: 'Rafiq Al-Talib' },
    appSub: { ar: 'SBA • رفيقك الجامعي الذكي', fr: 'SBA • Ton compagnon universitaire', en: 'SBA • Your smart university companion' },
    navHome: { ar: 'الرئيسية', fr: 'Accueil', en: 'Home' },
    navInventor: { ar: 'المخترع', fr: 'Inventeur', en: 'Inventor' },
    navAcademia: { ar: 'الأكاديميا', fr: 'Université', en: 'Academia' },
    navInternships: { ar: 'التربصات', fr: 'Stages', en: 'Internships' },
    navThesis: { ar: 'مذكرة 1275', fr: 'Mémoire 1275', en: 'Thesis 1275' },
    navPresenter: { ar: 'مُعرِض', fr: 'Présentateur', en: 'Presenter' },
    navMarket: { ar: 'السوق', fr: 'Marché', en: 'Market' },
    navLogistics: { ar: 'اللوجستية', fr: 'Logistique', en: 'Logistics' },
    gateTitle: { ar: 'أهلاً بك في رفيق الطالب', fr: 'Bienvenue sur Rafiq Al-Talib', en: 'Welcome to Rafiq Al-Talib' },
    gateSub: { ar: 'اختر طريقة البدء — يمكنك تغييرها لاحقاً في أي وقت من الأيقونة السحابية أعلى الشاشة.', fr: 'Choisis ton mode de départ — modifiable à tout moment via l’icône nuage en haut.', en: 'Choose how to start — change it anytime from the cloud icon at the top.' },
    gateOffline: { ar: 'ابدأ أوفلاين الآن', fr: 'Commencer hors-ligne', en: 'Start offline now' },
    gateOnline: { ar: 'تفعيل الذكاء الاصطناعي بمفتاح API الشخصي', fr: 'Activer l’IA avec ta clé API personnelle', en: 'Enable AI with your personal API key' },
    gateImport: { ar: 'استعادة نسخة احتياطية (Import JSON)', fr: 'Restaurer une sauvegarde (Import JSON)', en: 'Restore a backup (Import JSON)' },
    gateGuide: { ar: 'دليل المزايا والمنصة', fr: 'Guide des fonctionnalités', en: 'Feature guide' },
    gatePrivacy: { ar: 'بياناتك تُحفظ على جهازك فقط (localStorage). مفتاح API الشخصي لا يُصدَّر أبداً في ملفات النسخ الاحتياطي.', fr: 'Tes données restent sur ton appareil. Ta clé API n’est jamais exportée dans les sauvegardes.', en: 'Your data stays on this device only. Your API key is never included in backup exports.' },
    apiTitle: { ar: 'إعدادات الذكاء الاصطناعي', fr: 'Paramètres de l’IA', en: 'AI settings' },
    apiHint: { ar: 'مفتاح واحد لثمانية خوادم مجانية: يُكتشف الخادم تلقائياً من بادئة المفتاح، أو اختره يدوياً أدناه.', fr: 'Une clé pour huit serveurs gratuits : détection automatique par préfixe, ou choix manuel ci-dessous.', en: 'One key for eight free servers: auto-detected from the key prefix, or pick manually below.' },
    apiKeyLabel: { ar: 'مفتاح API الشخصي', fr: 'Clé API personnelle', en: 'Personal API key' },
    apiEndpoint: { ar: 'الخادم النشط:', fr: 'Serveur actif :', en: 'Active server:' },
    apiGetKey: { ar: 'احصل على مفتاح مجاني', fr: 'Obtenir une clé gratuite', en: 'Get a free key' },
    apiTest: { ar: 'اختبار المفتاح', fr: 'Tester la clé', en: 'Test key' },
    apiClear: { ar: 'مسح المفتاح', fr: 'Effacer la clé', en: 'Clear key' },
    apiPrivacy: { ar: 'المفتاح يُحفظ على جهازك فقط ولا يظهر في ملفات JSON الاحتياطية.', fr: 'La clé reste sur ton appareil et hors des exports JSON.', en: 'The key stays on this device and out of JSON backups.' },
    profileTitle: { ar: 'الملف الشخصي والنسخ الاحتياطي', fr: 'Profil & sauvegarde', en: 'Profile & backup' },
    pName: { ar: 'الاسم واللقب', fr: 'Nom complet', en: 'Full name' },
    pUniversity: { ar: 'الجامعة', fr: 'Université', en: 'University' },
    pFaculty: { ar: 'الكلية', fr: 'Faculté', en: 'Faculty' },
    pSpecialty: { ar: 'التخصص', fr: 'Spécialité', en: 'Major' },
    pLevel: { ar: 'المستوى', fr: 'Niveau', en: 'Level' },
    pWilaya: { ar: 'الولاية', fr: 'Wilaya', en: 'Wilaya (province)' },
    save: { ar: 'حفظ', fr: 'Enregistrer', en: 'Save' },
    exportJson: { ar: 'تصدير JSON', fr: 'Exporter JSON', en: 'Export JSON' },
    importJson: { ar: 'استيراد JSON', fr: 'Importer JSON', en: 'Import JSON' },
    backupNote: { ar: 'يشمل النسخ: الملف الشخصي، وحدات المعدل، عروض مُعرِض، إعلانات السوق، لوحة مذكرة 1275 — دون مفتاح API.', fr: 'Sauvegarde : profil, modules, présentations, annonces, canvas 1275 — sans la clé API.', en: 'Backup includes: profile, GPA modules, decks, listings, 1275 canvas — without the API key.' },
    guideTitle: { ar: 'دليل المزايا والمنصة', fr: 'Guide des fonctionnalités', en: 'Feature guide' },
    enter: { ar: 'دخول', fr: 'Entrer', en: 'Enter' },
  };

  function applyI18n() {
    var l = lang();
    document.documentElement.lang = l;
    document.documentElement.dir = l === 'ar' ? 'rtl' : 'ltr';
    $$('[data-i18n]').forEach(function (el) {
      var d = I18N[el.getAttribute('data-i18n')];
      if (d) el.textContent = d[l] || d.ar;
    });
    $$('.lang-btn').forEach(function (b) {
      b.classList.toggle('active', b.getAttribute('data-lang') === l);
    });
    var apiBtn = $('#btnApiSettings');
    if (apiBtn) apiBtn.setAttribute('aria-label', tr('إعدادات الوضع والمفتاح', 'Paramètres du mode et de la clé', 'Mode & key settings'));
    var profBtn = $('#btnProfile');
    if (profBtn) profBtn.setAttribute('aria-label', tr('الملف الشخصي والنسخ الاحتياطي', 'Profil & sauvegarde', 'Profile & backup'));
    var themeBtn = $('#btnTheme');
    if (themeBtn) themeBtn.setAttribute('aria-label', tr('تبديل المظهر', 'Changer le thème', 'Toggle theme'));
  }

  /* ── persistent state (API key lives only in settings, never exported) ── */
  var STATE_KEY = 'rafiq_web_state_v1';
  function mkMod() { return { name: '', coeff: 1, credits: 3, exam: '', td: '', tp: '', weight: 60, resit: '' }; }
  function blankModules() {
    var rows = [], i;
    for (i = 0; i < 5; i++) rows.push(mkMod());
    return rows;
  }
  function defaultState() {
    return {
      profile: { name: '', university: 'جامعة محمد لمين دباغين — سطيف 2', faculty: '', specialty: '', level: '', wilaya: 'سطيف' },
      modules: { s1: blankModules(), s2: blankModules() },
      decks: [],
      activeDeckId: null,
      listings: null, // null -> seed samples on first market visit
      bmc: { partners: '', activities: '', resources: '', value: '', relationships: '', channels: '', segments: '', costs: '', revenues: '' },
      checklist1275: {},
      roadmap: {},
      cert: null,
    };
  }
  var state = defaultState();
  function loadState() {
    try {
      var raw = localStorage.getItem(STATE_KEY);
      if (!raw) return;
      var parsed = JSON.parse(raw);
      if (parsed && typeof parsed === 'object') {
        var d = defaultState();
        Object.keys(d).forEach(function (k) { if (parsed[k] !== undefined) d[k] = parsed[k]; });
        state = d;
      }
    } catch (e) { /* corrupted state -> defaults */ }
  }
  function saveState() {
    try { localStorage.setItem(STATE_KEY, JSON.stringify(state)); } catch (e) {}
  }

  /* ── theme ─────────────────────────────────────────────────────────────── */
  function applyTheme(preference) {
    var t = preference || window.RafiqAI.getSettings().theme || 'auto';
    var dark = t === 'dark' || (t === 'auto' && window.matchMedia('(prefers-color-scheme: dark)').matches);
    document.documentElement.setAttribute('data-theme', dark ? 'dark' : 'light');
    var meta = document.querySelector('meta[name="theme-color"]');
    if (meta) meta.setAttribute('content', dark ? '#0b1026' : '#eef1f8');
  }

  /* ── router + dock lens ────────────────────────────────────────────────── */
  var ROUTES = ['home', 'inventor', 'academia', 'internships', 'thesis', 'presenter', 'market', 'logistics'];
  function currentRoute() {
    var h = (location.hash || '#home').slice(1);
    return ROUTES.indexOf(h) >= 0 ? h : 'home';
  }
  function moveLens() {
    var btn = $('.dock-btn.active');
    var lensEl = $('#dockLens');
    if (!btn || !lensEl) return;
    var vertical = window.innerWidth >= 960;
    requestAnimationFrame(function () {
      if (vertical) {
        lensEl.style.transition = 'transform .55s cubic-bezier(.22,1.4,.36,1), height .55s cubic-bezier(.22,1.4,.36,1)';
        lensEl.style.width = 'auto';
        lensEl.style.height = btn.offsetHeight + 'px';
        lensEl.style.transform = 'translateY(' + (btn.offsetTop - 10) + 'px)';
      } else {
        lensEl.style.transition = 'left .55s cubic-bezier(.22,1.4,.36,1), width .55s cubic-bezier(.22,1.4,.36,1)';
        lensEl.style.height = 'auto';
        lensEl.style.width = btn.offsetWidth + 'px';
        lensEl.style.left = btn.offsetLeft + 'px';
        lensEl.style.right = 'auto';
        lensEl.style.transform = 'none';
      }
    });
  }
  function route() {
    var r = currentRoute();
    $$('.page').forEach(function (p) { p.classList.toggle('active', p.getAttribute('data-route') === r); });
    $$('.dock-btn').forEach(function (b) {
      var on = b.getAttribute('data-route') === r;
      b.classList.toggle('active', on);
      if (on) b.setAttribute('aria-current', 'page'); else b.removeAttribute('aria-current');
    });
    moveLens();
    if (r === 'market') renderMarket();
    if (r === 'presenter') renderPresenter();
  }

  /* ── generic AI-or-offline generation helper ───────────────────────────── */
  function aiReady() { return window.RafiqAI.hasKey(); }
  function langName() { return lang() === 'fr' ? 'French' : (lang() === 'en' ? 'English' : 'Arabic'); }
  // Runs AI if a key exists; on any AI error, shows the exact error + offline fallback result.
  function generateFlow(outEl, busyText, aiFn, offlineFn) {
    if (!aiReady()) {
      outEl.textContent = offlineFn();
      return Promise.resolve();
    }
    outEl.textContent = busyText || tr('جارٍ التوليد بالذكاء الاصطناعي…', 'Génération par IA…', 'Generating with AI…');
    return aiFn().then(function (text) {
      outEl.textContent = text;
    }).catch(function (err) {
      outEl.textContent = tr('تعذّر التوليد بالذكاء الاصطناعي', 'Échec de la génération IA', 'AI generation failed') +
        ' (' + err.message + ')\n\n' + tr('— إليك بديلاً أوفلاين جاهزاً:', '— Voici un modèle hors-ligne :', '— Here is a ready offline template:') + '\n' + offlineFn();
    });
  }

  /* ─────────────────── Branch 1: Home + LMD GPA ──────────────────────── */
  function moduleCalc(m) {
    var exam = num(m.exam, NaN), td = num(m.td, NaN), tp = num(m.tp, NaN);
    if (isNaN(exam) && isNaN(td) && isNaN(tp)) return null;
    var tdAvg;
    if (!isNaN(td) && !isNaN(tp)) tdAvg = (td + tp) / 2;
    else if (!isNaN(td)) tdAvg = td;
    else if (!isNaN(tp)) tdAvg = tp;
    else tdAvg = exam;
    var w = num(m.weight, 60);
    if (isNaN(w) || w < 0) w = 60;
    if (w > 100) w = 100;
    var base = isNaN(exam) ? tdAvg : exam * (w / 100) + tdAvg * (1 - w / 100);
    var resit = num(m.resit, NaN);
    var fin = isNaN(resit) ? base : Math.max(base, resit);
    return { avg: fin, normal: base, resitUsed: !isNaN(resit) && resit > base };
  }
  function semesterStats(list) {
    var sumCW = 0, sumC = 0, creditsGot = 0, creditsAll = 0, debts = [];
    list.forEach(function (m) {
      var c = moduleCalc(m);
      if (!c) return;
      var coeff = num(m.coeff, 1); if (!(coeff > 0)) coeff = 1;
      var cr = num(m.credits, 0); if (!(cr > 0)) cr = 0;
      sumCW += c.avg * coeff; sumC += coeff; creditsAll += cr;
      if (c.avg >= 10) creditsGot += cr; else debts.push(m.name || '—');
    });
    return { avg: sumC > 0 ? sumCW / sumC : null, creditsGot: creditsGot, creditsAll: creditsAll, debts: debts, has: sumC > 0 };
  }

  function renderHome() {
    var root = $('#homeRoot');
    var p = state.profile;
    var certChip = state.cert
      ? '<span class="pill ok">🏅 ' + esc(tr('شهادة كفاءة:', 'Certificat :', 'Competence certificate:')) + ' ' + esc(state.cert.specialty) + ' — ' + fmt2(state.cert.score) + '/100</span>'
      : '';
    var quick = [
      ['home', tr('حاسبة المعدل', 'Moyenne LMD', 'LMD GPA calculator'), tr('معدلك السنوي سداسياً بسداسي مع الديون والاستدراك', 'Moyenne annuelle S1+S2, dettes et rattrapage', 'Semester + annual average with debts & resits')],
      ['inventor', tr('مختبر المخترع', 'Labo Inventeur', 'Inventor Lab'), tr('أفكار، جدوى، براءة INAPI، MVP وTRL', 'Idées, faisabilité, brevet INAPI, MVP, TRL', 'Ideas, feasibility, INAPI patent, MVP & TRL')],
      ['academia', tr('الأكاديميا', 'Université', 'Academia'), tr('تلخيص، بطاقات، MCQ وخطة مراجعة', 'Résumé, flashcards, QCM, plan de révision', 'Summary, flashcards, MCQ & revision plan')],
      ['internships', tr('التربصات والكفاءة', 'Stages & compétences', 'Internships & skills'), tr('اختبار كفاءة مخصص ورسائل رسمية', 'Test personnalisé et lettres officielles', 'Custom competence test & official letters')],
      ['thesis', tr('مذكرة التخرج 1275', 'Mémoire 1275', 'Thesis 1275'), tr('نموذج BMC ولجنة مناقشة افتراضية', 'Canvas BMC et jury simulé', 'BMC canvas & mock defense jury')],
      ['presenter', tr('مُعرِض', 'Présentateur', 'Presenter'), tr('شرائح وجداول ورسوم بيانية جاهزة للطباعة', 'Diapos, tableaux et graphiques prêts à imprimer', 'Slides, tables & charts ready to print')],
      ['market', tr('سوق الطلبة', 'Marché étudiant', 'Student market'), tr('كتب ومراجع وأدوات بين الطلبة', 'Livres, références et outils entre étudiants', 'Books, references & tools between students')],
      ['logistics', tr('الخدمات اللوجستية', 'Logistique', 'Logistics'), tr('رسائل إدارية وحقوق الإيواء والنقل والمنحة', 'Lettres administratives, logement, transport, bourses', 'Admin letters, housing, transport & grants')],
    ];
    var quickHtml = '<div class="grid3">';
    quick.forEach(function (q) {
      quickHtml += '<button type="button" class="card" style="text-align:start;cursor:pointer;font-family:inherit;color:inherit" data-go="' + q[0] + '">' +
        '<h3>' + esc(q[1]) + '</h3><p class="dim" style="margin:0">' + esc(q[2]) + '</p></button>';
    });
    quickHtml += '</div>';

    root.innerHTML =
      '<div class="page-head"><h1>' + esc(tr('أهلاً، ', 'Bonjour, ', 'Welcome, ')) + esc(p.name || tr('طالبنا العزيز', 'cher étudiant', 'dear student')) + '</h1>' +
      '<p>' + esc(p.university || '') + (p.faculty ? ' — ' + esc(p.faculty) : '') + (p.specialty ? ' • ' + esc(p.specialty) : '') + (p.level ? ' • ' + esc(p.level) : '') + '</p>' +
      (certChip ? '<p style="margin-top:8px">' + certChip + '</p>' : '') + '</div>' +
      '<h3 style="margin:4px 2px 12px">' + esc(tr('الوصول السريع', 'Accès rapide', 'Quick access')) + '</h3>' +
      quickHtml +
      '<div class="card" id="gpaCard"></div>';
    $$('[data-go]', root).forEach(function (b) {
      b.addEventListener('click', function () { location.hash = '#' + b.getAttribute('data-go'); });
    });
    renderGpa();
  }
  function enLogistics() { return lang() === 'ar' ? 'الخدمات اللوجستية' : (lang() === 'fr' ? 'Logistique' : 'Logistics'); }

  function gpaTableHtml(semKey, title) {
    var rows = state.modules[semKey].map(function (m, i) {
      return '<tr>' +
        '<td><input class="glass-input" data-mod="' + semKey + '" data-i="' + i + '" data-f="name" value="' + esc(m.name) + '" placeholder="' + esc(tr('اسم الوحدة', 'Module', 'Module name')) + '"></td>' +
        '<td><input class="glass-input" type="number" min="1" step="1" data-mod="' + semKey + '" data-i="' + i + '" data-f="coeff" value="' + esc(m.coeff) + '"></td>' +
        '<td><input class="glass-input" type="number" min="0" step="1" data-mod="' + semKey + '" data-i="' + i + '" data-f="credits" value="' + esc(m.credits) + '"></td>' +
        '<td><input class="glass-input" type="number" min="0" max="20" step="0.25" data-mod="' + semKey + '" data-i="' + i + '" data-f="exam" value="' + esc(m.exam) + '" placeholder="/20"></td>' +
        '<td><input class="glass-input" type="number" min="0" max="20" step="0.25" data-mod="' + semKey + '" data-i="' + i + '" data-f="td" value="' + esc(m.td) + '" placeholder="/20"></td>' +
        '<td><input class="glass-input" type="number" min="0" max="20" step="0.25" data-mod="' + semKey + '" data-i="' + i + '" data-f="tp" value="' + esc(m.tp) + '" placeholder="/20"></td>' +
        '<td><input class="glass-input" type="number" min="0" max="100" step="5" data-mod="' + semKey + '" data-i="' + i + '" data-f="weight" value="' + esc(m.weight) + '"></td>' +
        '<td><input class="glass-input" type="number" min="0" max="20" step="0.25" data-mod="' + semKey + '" data-i="' + i + '" data-f="resit" value="' + esc(m.resit) + '" placeholder="' + esc(tr('استدراك', 'Rattrapage', 'Resit')) + '"></td>' +
        '<td><button type="button" class="btn btn-danger rm" data-delmod="' + semKey + '" data-i="' + i + '" aria-label="×">✕</button></td>' +
        '</tr>';
    }).join('');
    return '<h3>' + esc(title) + '</h3>' +
      '<div class="tbl-wrap"><table class="tbl"><thead><tr>' +
      '<th>' + esc(tr('الوحدة', 'Module', 'Module')) + '</th><th>' + esc(tr('المعامل', 'Coeff.', 'Coeff.')) + '</th><th>' + esc(tr('الأرصدة', 'Crédits', 'Credits')) + '</th>' +
      '<th>' + esc(tr('الامتحان', 'Examen', 'Exam')) + '</th><th>TD</th><th>TP</th><th>% ' + esc(tr('الامتحان', 'Examen', 'Exam')) + '</th>' +
      '<th>' + esc(tr('الاستدراك', 'Rattrapage', 'Resit')) + '</th><th></th></tr></thead>' +
      '<tbody>' + rows + '</tbody></table></div>' +
      '<div class="row gap mt"><button type="button" class="btn btn-glass" data-addmod="' + semKey + '">+ ' + esc(tr('وحدة', 'Module', 'Module')) + '</button>' +
      '<span id="stats-' + semKey + '" class="dim"></span></div>';
  }

  function renderGpa() {
    var card = $('#gpaCard');
    if (!card) return;
    card.innerHTML =
      '<div class="kicker">' + esc(tr('القسم الأول — الرئيسية', 'Branche 1 — Accueil', 'Branch 1 — Home')) + '</div>' +
      '<h3 style="margin-top:2px">' + esc(tr('حاسبة المعدل LMD — السداسي الأول والثاني', 'Calculateur de moyenne LMD — S1 & S2', 'LMD GPA calculator — Semester 1 & 2')) + '</h3>' +
      '<p class="dim small">' + esc(tr('معدل الوحدة = الامتحان×الوزن + TD/TP×(1−الوزن). الاستدراك يرفع المعدل إلى max(العادي، الاستدراك). تُحسب الديون والأرصدة المكتسبة تلقائياً.', 'Moyenne module = Examen×poids + TD/TP×(1−poids). Le rattrapage donne max(normal, rattrapage). Dettes et crédits calculés automatiquement.', 'Module avg = Exam×weight + TD/TP×(1−weight). Resit raises it to max(normal, resit). Debts & earned credits computed automatically.')) + '</p>' +
      gpaTableHtml('s1', tr('السداسي الأول (S1)', 'Semestre 1 (S1)', 'Semester 1 (S1)')) +
      '<hr style="border:0;border-top:1px dashed var(--glass-edge);margin:18px 0">' +
      gpaTableHtml('s2', tr('السداسي الثاني (S2)', 'Semestre 2 (S2)', 'Semester 2 (S2)')) +
      '<div id="annualBox" class="mt"></div>';

    $$('#gpaCard [data-mod]').forEach(function (inp) {
      inp.addEventListener('input', function () {
        var sem = inp.getAttribute('data-mod'), i = +inp.getAttribute('data-i'), f = inp.getAttribute('data-f');
        if (state.modules[sem] && state.modules[sem][i]) {
          state.modules[sem][i][f] = inp.value;
          saveState();
          updateGpaSummaries();
        }
      });
    });
    $$('#gpaCard [data-addmod]').forEach(function (b) {
      b.addEventListener('click', function () {
        state.modules[b.getAttribute('data-addmod')].push(mkMod());
        saveState(); renderGpa();
      });
    });
    $$('#gpaCard [data-delmod]').forEach(function (b) {
      b.addEventListener('click', function () {
        var sem = b.getAttribute('data-delmod'), i = +b.getAttribute('data-i');
        state.modules[sem].splice(i, 1);
        if (!state.modules[sem].length) state.modules[sem].push(mkMod());
        saveState(); renderGpa();
      });
    });
    updateGpaSummaries();
  }

  function updateGpaSummaries() {
    ['s1', 's2'].forEach(function (sem) {
      var el = document.getElementById('stats-' + sem);
      if (!el) return;
      var st = semesterStats(state.modules[sem]);
      if (!st.has) { el.textContent = tr('أدخل نقاط وحدة واحدة على الأقل', 'Saisis au moins une note', 'Enter at least one grade'); return; }
      var debtsTxt = st.debts.length ? ' • ' + tr('ديون:', 'Dettes :', 'Debts:') + ' ' + st.debts.join('، ') : '';
      el.innerHTML = '<strong>' + esc(tr('معدل السداسي:', 'Moy. semestre :', 'Semester avg:')) + ' ' + fmt2(st.avg) + '/20</strong> • ' +
        esc(tr('الأرصدة:', 'Crédits :', 'Credits:')) + ' ' + st.creditsGot + '/' + st.creditsAll + debtsTxt;
    });
    var box = document.getElementById('annualBox');
    if (!box) return;
    var s1 = semesterStats(state.modules.s1), s2 = semesterStats(state.modules.s2);
    var both = s1.has && s2.has;
    var annual = both ? (s1.avg + s2.avg) / 2 : (s1.has ? s1.avg : (s2.has ? s2.avg : null));
    if (annual === null) { box.innerHTML = ''; return; }
    var admitted = annual >= 10;
    var pillCls = admitted ? 'ok' : (annual >= 8 ? 'warn' : 'bad');
    var decision = admitted
      ? tr('ناجح — السنة مُقتناة (Admis)', 'Admis — année validée', 'Passed — year validated')
      : tr('غير ناجح — دورة استدراكية / إعادة حسب الرصيد المكتسب', 'Non admis — rattrapage ou redoublement selon les crédits', 'Not passed — resit session / repeat depending on earned credits');
    var allDebts = s1.debts.concat(s2.debts);
    box.innerHTML =
      '<div class="stats-row">' +
      '<div class="stat"><div class="num">' + (s1.has ? fmt2(s1.avg) : '—') + '</div><div class="lbl">' + esc(tr('معدل S1', 'Moy. S1', 'S1 avg')) + '</div></div>' +
      '<div class="stat"><div class="num">' + (s2.has ? fmt2(s2.avg) : '—') + '</div><div class="lbl">' + esc(tr('معدل S2', 'Moy. S2', 'S2 avg')) + '</div></div>' +
      '<div class="stat"><div class="num">' + fmt2(annual) + '</div><div class="lbl">' + esc(tr('المعدل السنوي', 'Moyenne annuelle', 'Annual average')) + '</div></div>' +
      '<div class="stat"><div class="num">' + (s1.creditsGot + s2.creditsGot) + '/' + (s1.creditsAll + s2.creditsAll) + '</div><div class="lbl">' + esc(tr('الأرصدة المكتسبة', 'Crédits acquis', 'Earned credits')) + '</div></div>' +
      '</div>' +
      '<span class="pill ' + pillCls + '">' + esc(decision) + '</span>' +
      (allDebts.length ? '<p class="dim small mt">' + esc(tr('وحدات في دين (أقل من 10/20):', 'Modules en dette (<10/20) :', 'Debt modules (<10/20):')) + ' ' + esc(allDebts.join('، ')) + '</p>' : '');
  }

  /* ─────────────────── Branch 2: Inventor Lab (7 tools) ──────────────── */
  var inventorOutputs = {};
  var TOOLS = [
    {
      id: 'ideas', ar: 'توليد الأفكار الابتكارية', fr: 'Génération d’idées innovantes', en: 'Innovative idea generation',
      fields: [
        ['domain', tr('المجال', 'Domaine', 'Field'), tr('مثال: الصحة المدرسية', 'Ex. santé scolaire', 'E.g. school health')],
        ['problem', tr('المشكلة', 'Problème', 'Problem'), tr('ما المشكلة التي تريد حلها؟', 'Quel problème veux-tu résoudre ?', 'What problem do you want to solve?')],
        ['audience', tr('الجمهور المستهدف', 'Public cible', 'Target audience'), tr('من سيستفيد؟', 'Qui en bénéficiera ?', 'Who benefits?')],
      ],
      buildPrompt: function (v) {
        return 'أنت مستشار ابتكار جامعي. اقترح 5 أفكار مبتكرة عملية في المجال: ' + v.domain + ' تعالج المشكلة: ' + v.problem + ' لفائدة: ' + v.audience + '. لكل فكرة: عنوان جذاب، شرح في سطرين، ولماذا تنجح. اكتب بـ' + langName() + ' مع عناوين واضحة.';
      },
      offline: function (v) {
        var D = v.domain || tr('المجال المستهدف', 'le domaine visé', 'the target field');
        var P = v.problem || tr('المشكلة المطروحة', 'le problème posé', 'the stated problem');
        var A = v.audience || tr('المستفيدين', 'les bénéficiaires', 'the beneficiaries');
        var frames = [
          tr('منصة رقمية بسيطة تجمع كل احتياجات', 'Plateforme simple regroupant tous les besoins de', 'A simple platform gathering all needs of') + ' ' + A + ' ' + tr('في مكان واحد وتختصر معالجة «', 'en un seul endroit et réduit le traitement de «', ' in one place and shortens handling of "') + P + '» ' + tr('من أيام إلى دقائق.', 'de jours à minutes.', 'from days to minutes.'),
          tr('حل تقني منخفض التكلفة يعتمد على الهاتف المحمول لمتابعة «', 'Solution mobile à bas coût pour suivre «', 'A low-cost mobile solution to track "') + P + '» ' + tr('مع تنبيهات فورية ونظام تقارير واضح.', 'avec alertes instantanées et rapports clairs.', 'with instant alerts and clear reports.'),
          tr('خدمة استشارية/مرافقة متخصصة في', 'Service d’accompagnement spécialisé en', 'A specialized support service in') + ' ' + D + ' ' + tr('تحول خبرة محلية إلى منتج قابل للتكرار والبيع.', 'transforme l’expertise locale en produit reproductible et vendable.', 'turns local expertise into a repeatable, sellable product.'),
          tr('منتج ذكي مدمج (IoT) يراقب مؤشرات «', 'Produit connecté (IoT) surveillant «', 'A connected (IoT) product monitoring "') + P + '» ' + tr('وينبّه قبل وقوع المشكل لا بعدها.', 'et alertant avant le problème, pas après.', 'and alerting before the problem happens.'),
          tr('نموذج اشتراك شهري منخفض السعر موجه لـ', 'Abonnement mensuel abordable pour', 'An affordable monthly subscription for') + ' ' + A + ' ' + tr('مع تجربة مجانية تُثبت القيمة بسرعة في', 'avec un essai gratuit prouvant vite la valeur en', 'with a free trial proving value fast in') + ' ' + D + '.',
        ];
        var out = tr('# أفكار ابتكارية — ', '# Idées innovantes — ', '# Innovative ideas — ') + D + '\n' +
          tr('المشكلة: ', 'Problème : ', 'Problem: ') + P + '\n' + tr('الجمهور: ', 'Public : ', 'Audience: ') + A + '\n\n';
        frames.forEach(function (f, i) {
          out += (i + 1) + ') ' + f + '\n' + tr('   لماذا تنجح: لأنها تعالج ألماً حقيقياً بتكلفة منخفضة وقناة وصول واضحة.', '   Pourquoi ça marche : douleur réelle, coût faible, canal d’accès clair.', '   Why it works: real pain, low cost, clear go-to-market channel.') + '\n';
        });
        return out;
      },
    },
    {
      id: 'feasibility', ar: 'دراسة الجدوى', fr: 'Étude de faisabilité', en: 'Feasibility study',
      fields: [
        ['project', tr('اسم المشروع', 'Nom du projet', 'Project name'), ''],
        ['fixed', tr('التكاليف الثابتة الشهرية (دج)', 'Coûts fixes mensuels (DA)', 'Monthly fixed costs (DZD)'), '50000'],
        ['varcost', tr('التكلفة المتغيرة للوحدة (دج)', 'Coût variable/unité (DA)', 'Variable cost per unit (DZD)'), '300'],
        ['price', tr('سعر البيع (دج)', 'Prix de vente (DA)', 'Selling price (DZD)'), '800'],
        ['sales', tr('المبيعات المتوقعة شهرياً', 'Ventes prévues/mois', 'Expected monthly sales'), '200'],
      ],
      buildPrompt: function (v) {
        return 'أعد دراسة جدوى مختصرة لمشروع «' + v.project + '»: تكاليف ثابتة شهرية ' + v.fixed + ' دج، تكلفة متغيرة للوحدة ' + v.varcost + ' دج، سعر بيع ' + v.price + ' دج، مبيعات متوقعة ' + v.sales + '/شهر. احسب نقطة التعادل والربح الشهري المتوقع واسرد المخاطر وخطة تخفيفها. اكتب بـ' + langName() + ' مع عناوين.';
      },
      offline: function (v) {
        var fixed = num(v.fixed), vc = num(v.varcost), price = num(v.price), sales = num(v.sales);
        var margin = price - vc;
        var be = margin > 0 ? Math.ceil(fixed / margin) : Infinity;
        var profit = margin * sales - fixed;
        var months = profit > 0 ? Math.ceil(fixed / profit) : Infinity;
        var name = v.project || tr('المشروع', 'le projet', 'the project');
        return tr('# دراسة جدوى — ', '# Étude de faisabilité — ', '# Feasibility study — ') + name + '\n\n' +
          '• ' + tr('التكاليف الثابتة الشهرية:', 'Coûts fixes mensuels :', 'Monthly fixed costs:') + ' ' + fmt2(fixed) + ' ' + tr('دج', 'DA', 'DZD') + '\n' +
          '• ' + tr('هامش المساهمة للوحدة:', 'Marge par unité :', 'Contribution margin/unit:') + ' ' + fmt2(margin) + ' ' + tr('دج', 'DA', 'DZD') + '\n' +
          '• ' + tr('نقطة التعادل:', 'Seuil de rentabilité :', 'Break-even:') + ' ' + (isFinite(be) ? fmt2(be) + ' ' + tr('وحدة/شهر', 'unités/mois', 'units/month') : tr('غير قابلة للتحقق بالأسعار الحالية', 'inatteignable aux prix actuels', 'unreachable at current prices')) + '\n' +
          '• ' + tr('الربح الشهري المتوقع:', 'Bénéfice mensuel estimé :', 'Estimated monthly profit:') + ' ' + fmt2(profit) + ' ' + tr('دج', 'DA', 'DZD') + '\n' +
          '• ' + tr('فترة استرداد التكاليف الثابتة:', 'Délai de récupération :', 'Payback period:') + ' ' + (isFinite(months) ? months + ' ' + tr('أشهر تقريباً', 'mois env.', 'months approx.') : '—') + '\n\n' +
          tr('## المخاطر والتخفيف', '## Risques et atténuation', '## Risks & mitigation') + '\n' +
          '1) ' + tr('ضعف الطلب: ابدأ بـMVP واستطلع 30 زبوناً قبل الاستثمار الكبير.', 'Faible demande : commence par un MVP et 30 prospects avant gros investissement.', 'Weak demand: start with an MVP and 30 prospects before big investment.') + '\n' +
          '2) ' + tr('ارتفاع التكلفة المتغيرة: راجع الموردين كل فصل وتفاوض على الكميات.', 'Coût variable élevé : renégocie les fournisseurs chaque trimestre.', 'Rising variable cost: renegotiate suppliers quarterly.') + '\n' +
          '3) ' + tr('تأخر الدفع: اشترط دفعات مقدمة للطلبات الكبيرة.', 'Retards de paiement : exigez des acomptes pour les grosses commandes.', 'Late payments: require deposits on large orders.');
      },
    },
    {
      id: 'patent', ar: 'صياغة براءة الاختراع INAPI', fr: 'Rédaction de brevet INAPI', en: 'INAPI patent drafting',
      fields: [
        ['title', tr('عنوان الاختراع', 'Titre de l’invention', 'Invention title'), ''],
        ['field', tr('المجال التقني', 'Domaine technique', 'Technical field'), ''],
        ['problem', tr('المشكلة التقنية المحلولة', 'Problème technique résolu', 'Technical problem solved'), ''],
        ['novelty', tr('الجدة / الميزة', 'Nouveauté / avantage', 'Novelty / advantage'), ''],
      ],
      buildPrompt: function (v) {
        return 'صغ مسودة براءة اختراع للمكتب الوطني الجزائري INAPI بعنوان «' + v.title + '» في المجال التقني: ' + v.field + '، تحل مشكلة: ' + v.problem + '، والجدة: ' + v.novelty + '. الهيكل: الملخص، الخلفية التقنية، الوصف المفصل، المطالب (مطالبة مستقلة واحدة)، الفائدة الصناعية. اكتب بـ' + langName() + '.';
      },
      offline: function (v) {
        var T = v.title || tr('الاختراع', 'l’invention', 'the invention');
        var F = v.field || tr('المجال التقني', 'le domaine technique', 'the technical field');
        var P = v.problem || tr('المشكلة التقنية', 'le problème technique', 'the technical problem');
        var N = v.novelty || tr('الجدة المقترحة', 'la nouveauté proposée', 'the proposed novelty');
        return tr('# مسودة براءة اختراع (INAPI) — ', '# Projet de brevet (INAPI) — ', '# Patent draft (INAPI) — ') + T + '\n\n' +
          '## ' + tr('الملخص', 'Résumé', 'Abstract') + '\n' + tr('يختص هذا الاختراع بـ', 'La présente invention concerne', 'This invention relates to') + ' ' + F + '، ' + tr('ويحل مشكلة', 'et résout le problème de', 'and solves the problem of') + ' «' + P + '» ' + tr('بفضل', 'grâce à') + ' ' + (lang() === 'en' ? N : N) + '.\n\n' +
          '## ' + tr('الخلفية التقنية', 'État de la technique', 'Background') + '\n' + P + ' ' + tr('تسبب كلفة وزمناً إضافيين؛ الحلول المعروفة محدودة الفعالية.', 'entraîne des coûts et délais supplémentaires ; les solutions connues restent limitées.', 'causes extra cost and time; known solutions remain limited.') + '\n\n' +
          '## ' + tr('الجدة', 'Nouveauté', 'Novelty') + '\n• ' + N + '\n• ' + tr('تكامل غير مسبوق بين المكوّنات يقلل التعقيد.', 'Intégration inédite réduisant la complexité.', 'Unprecedented integration reducing complexity.') + '\n\n' +
          '## ' + tr('المطالبة المستقلة', 'Revendication indépendante', 'Independent claim') + '\n' + tr('جهاز/طريقة في مجال', 'Dispositif/procédé dans le domaine de', 'Apparatus/method in the field of') + ' ' + F + ' «' + T + '» ' + tr('يتميز بـ', 'caractérisé par', 'characterized by') + ': ' + N + '.\n\n' +
          '## ' + tr('القابلية للتطبيق الصناعي', 'Applicabilité industrielle', 'Industrial applicability') + '\n' + tr('قابل للتصنيع والتسويق ضمن', 'Fabricable et commercialisable dans', 'Manufacturable and marketable in') + ' ' + F + '.';
      },
    },
    {
      id: 'competitors', ar: 'مصفوفة المنافسين', fr: 'Matrice des concurrents', en: 'Competitor matrix',
      fields: [
        ['project', tr('مشروعك', 'Ton projet', 'Your project'), ''],
        ['rivals', tr('المنافسون (افصل بفاصلة)', 'Concurrents (séparés par virgules)', 'Competitors (comma separated)'), tr('منافس أ، منافس ب', 'Concurrent A, Concurrent B', 'Rival A, Rival B')],
        ['edge', tr('ميزتك الفارقة', 'Ton avantage distinctif', 'Your differentiator'), ''],
      ],
      buildPrompt: function (v) {
        return 'أنشئ مصفوفة منافسين لمشروع «' + v.project + '» ضد: ' + v.rivals + '، مع التركيز على: ' + v.edge + '. قدّم جدول مقارنة (السعر، الجودة، السرعة، الدعم) ثم فقرة تموقع (Positioning). اكتب بـ' + langName() + '.';
      },
      offline: function (v) {
        var P = v.project || tr('مشروعنا', 'notre projet', 'our project');
        var rivals = (v.rivals || '').split(/[,،]/).map(function (s) { return s.trim(); }).filter(Boolean);
        if (!rivals.length) rivals = [tr('المنافس أ', 'Concurrent A', 'Rival A'), tr('المنافس ب', 'Concurrent B', 'Rival B')];
        var E = v.edge || tr('قيمة مضافة واضحة للزبون', 'une valeur ajoutée claire', 'clear added value');
        var header = tr('المعيار', 'Critère', 'Criterion');
        var out = tr('# مصفوفة المنافسين — ', '# Matrice concurrentielle — ', '# Competitor matrix — ') + P + '\n\n' +
          header + ' | ' + P + ' | ' + rivals.join(' | ') + '\n' + '---'.repeat(rivals.length + 2) + '\n';
        var rows = [
          [tr('السعر', 'Prix', 'Price'), tr('تنافسي', 'compétitif', 'competitive'), tr('متوسط', 'moyen', 'mid'), tr('مرتفع', 'élevé', 'high')],
          [tr('الجودة والدعم', 'Qualité & support', 'Quality & support'), tr('عالي', 'élevé', 'high'), tr('متوسط', 'moyen', 'mid'), tr('محدود', 'limité', 'limited')],
          [tr('سرعة التسليم', 'Délai', 'Delivery speed'), tr('سريع', 'rapide', 'fast'), tr('عادي', 'standard', 'standard'), tr('بطيء', 'lent', 'slow')],
        ];
        rows.forEach(function (r) {
          out += r[0] + ' | ' + r[1] + ' | ' + rivals.map(function (_, i) { return r[2 + (i % 2)] || '—'; }).join(' | ') + '\n';
        });
        out += '\n## ' + tr('التموقع', 'Positionnement', 'Positioning') + '\n' + tr('نتميز بـ', 'Nous nous distinguons par', 'We stand out through') + ': ' + E + '، ' +
          tr('مع تركيز كامل على رضا الزبون وسرعة التنفيذ.', 'avec un focus total sur la satisfaction client et la rapidité.', 'with full focus on customer satisfaction and speed.');
        return out;
      },
    },
    {
      id: 'mvp', ar: 'خارطة النموذج الأولي MVP', fr: 'Feuille de route MVP', en: 'MVP roadmap',
      fields: [
        ['idea', tr('الفكرة', 'Idée', 'Idea'), ''],
        ['user', tr('المستخدم الأول', 'Premier utilisateur', 'First user'), ''],
        ['core', tr('الميزة الجوهرية', 'Fonctionnalité clé', 'Core feature'), ''],
      ],
      buildPrompt: function (v) {
        return 'ارسم خارطة طريق MVP لمدة 8 أسابيع لفكرة «' + v.idea + '» للمستخدم الأول: ' + v.user + '، الميزة الجوهرية: ' + v.core + '. قسّمها إلى مراحل أسبوعية مع مخرجات ومؤشرات قياس. اكتب بـ' + langName() + '.';
      },
      offline: function (v) {
        var I = v.idea || tr('الفكرة', 'l’idée', 'the idea');
        var U = v.user || tr('المستخدم الأول', 'le premier utilisateur', 'the first user');
        var C = v.core || tr('الميزة الجوهرية', 'la fonctionnalité clé', 'the core feature');
        return tr('# خارطة MVP — ', '# Roadmap MVP — ', '# MVP Roadmap — ') + I + '\n\n' +
          tr('المستخدم الأول:', 'Premier utilisateur :', 'First user:') + ' ' + U + '\n' + tr('الميزة الجوهرية:', 'Fonction clé :', 'Core feature:') + ' ' + C + '\n\n' +
          tr('الأسبوعان 1–2: التحقق', 'Semaines 1–2 : Validation', 'Weeks 1–2: Validation') + '\n• ' + tr('مقابلات مع 10 مستخدمين من فئة', 'Entretiens avec 10 utilisateurs de', 'Interviews with 10 users from') + ' ' + U + '.\n• ' + tr('هدف: تأكيد أن المشكلة مؤلمة وحاضرة.', 'Objectif : confirmer que le problème est réel et douloureux.', 'Goal: confirm the problem is real and painful.') + '\n\n' +
          tr('الأسبوعان 3–5: بناء النموذج', 'Semaines 3–5 : Construction', 'Weeks 3–5: Build') + '\n• ' + tr('تنفيذ الميزة الجوهرية فقط:', 'Implémenter uniquement la fonction clé :', 'Build only the core feature:') + ' ' + C + '.\n• ' + tr('لا ميزات جانبية قبل إثبات القيمة.', 'Aucune fonctionnalité annexe avant la preuve de valeur.', 'No side features before proof of value.') + '\n\n' +
          tr('الأسبوعان 6–8: اختبار السوق', 'Semaines 6–8 : Test marché', 'Weeks 6–8: Market test') + '\n• ' + tr('إطلاق محدود لـ', 'Lancement limité à', 'Limited launch to') + ' ' + U + '.\n• ' + tr('مؤشر النجاح: 60% نشطون أسبوعياً واستعداد للدفع.', 'Succès : 60% d’actifs hebdomadaires et volonté de payer.', 'Success: 60% weekly active and willing to pay.');
      },
    },
    {
      id: 'trl', ar: 'تقييم الجاهزية التكنولوجية TRL 1–9', fr: 'Évaluation TRL 1–9', en: 'TRL 1–9 assessment',
      fields: [
        ['project', tr('المشروع/التقنية', 'Projet/technologie', 'Project/technology'), ''],
      ],
      checks: [
        tr('تمت صياغة الفكرة والمفهوم', 'Concept formulé', 'Concept formulated'),
        tr('أُثبت المبدأ تجريبياً', 'Principe prouvé expérimentalement', 'Principle proven experimentally'),
        tr('نموذج أولي في المختبر', 'Prototype en laboratoire', 'Lab prototype'),
        tr('اختبار في بيئة محاكاة', 'Test en environnement simulé', 'Test in simulated environment'),
        tr('نموذج تجريبي في بيئة حقيقية', 'Prototype en environnement réel', 'Prototype in real environment'),
        tr('تجربة ميدانية مع مستخدمين حقيقيين', 'Essai terrain avec utilisateurs réels', 'Field trial with real users'),
        tr('نظام مُثبت في تشغيل فعلي', 'Système prouvé en opération réelle', 'System proven in operation'),
        tr('اعتماد/تصنيع تجاري جارٍ', 'Certification / production commerciale', 'Certified / in commercial production'),
      ],
      buildPrompt: function (v, checksDone) {
        return 'قيّم مستوى الجاهزية التكنولوجية TRL (1–9) لتقنية «' + v.project + '». المراحل المحققة: ' + checksDone.join('، ') + '. اشرح المستوى الحالي والخطوة التالية المطلوبة للانتقال للمستوى الموالي. اكتب بـ' + langName() + '.';
      },
      offline: function (v, checksDone) {
        var P = v.project || tr('التقنية', 'la technologie', 'the technology');
        var lvl = Math.min(9, checksDone.length + 1);
        var names = {
          1: tr('المبدأ الأساسي ملاحظ', 'Principe de base observé', 'Basic principle observed'),
          2: tr('المفهوم صيغ', 'Concept formulé', 'Concept formulated'),
          3: tr('إثبات تجريبي للمفهوم', 'Preuve de concept', 'Proof of concept'),
          4: tr('تحقق مخبري', 'Validation en laboratoire', 'Lab validation'),
          5: tr('تحقق في بيئة ذات صلة', 'Validation en environnement pertinent', 'Relevant-environment validation'),
          6: tr('نموذج تجريبي في بيئة حقيقية', 'Démonstrateur en environnement réel', 'Prototype in real environment'),
          7: tr('اختبار تجريبي تشغيلي', 'Test opérationnel', 'Operational test'),
          8: tr('نظام مكتمل ومؤهل', 'Système complet qualifié', 'Complete qualified system'),
          9: tr('تشغيل تجاري مثبت', 'Exploitation commerciale éprouvée', 'Proven commercial operation'),
        };
        var next = lvl < 9
          ? tr('الخطوة التالية: ', 'Étape suivante : ', 'Next step: ') + (checks.length ? '' : '') + tr('إنجاز المرحلة الموالية الموثقة في القائمة أعلاه وجمع أدلة قابلة للقياس.', 'réaliser l’étape documentée suivante et recueillir des preuves mesurables.', 'complete the next documented step and gather measurable evidence.')
          : tr('التقنية جاهزة للنشر التجاري والتصنيع.', 'Technologie prête pour déploiement commercial.', 'Technology ready for commercial deployment.');
        return tr('# تقييم TRL — ', '# Évaluation TRL — ', '# TRL Assessment — ') + P + '\n\n' +
          tr('المستوى الحالي:', 'Niveau actuel :', 'Current level:') + ' TRL ' + lvl + ' — ' + names[lvl] + '\n' +
          tr('المراحل المحققة:', 'Étapes réalisées :', 'Achieved steps:') + ' ' + (checksDone.length ? checksDone.join('، ') : '—') + '\n\n' + next;
      },
    },
    {
      id: 'pitch', ar: 'ملخص العرض للمستثمرين', fr: 'Résumé investisseur', en: 'Investor pitch summary',
      fields: [
        ['name', tr('اسم الشركة الناشئة', 'Nom de la startup', 'Startup name'), ''],
        ['problem', tr('المشكلة', 'Problème', 'Problem'), ''],
        ['solution', tr('الحل', 'Solution', 'Solution'), ''],
        ['market', tr('حجم السوق', 'Taille du marché', 'Market size'), ''],
        ['ask', tr('الطلب (التمويل)', 'Le financement demandé', 'Funding ask'), ''],
      ],
      buildPrompt: function (v) {
        return 'اكتب ملخصاً تنفيذياً جذاباً لمستثمرين عن شركة «' + v.name + '»: المشكلة: ' + v.problem + '، الحل: ' + v.solution + '، السوق: ' + v.market + '، وتطلب: ' + v.ask + '. هيكل: المشكلة، الحل، السوق، نموذج الربح، الطلب. اكتب بـ' + langName() + ' بأسلوب احترافي مختصر.';
      },
      offline: function (v) {
        var N = v.name || tr('شركتنا الناشئة', 'notre startup', 'our startup');
        var P = v.problem || tr('مشكلة حقيقية لدى الزبائن', 'un vrai problème client', 'a real customer problem');
        var S = v.solution || tr('حل عملي سريع التنفيذ', 'une solution pratique et rapide', 'a practical fast solution');
        var M = v.market || tr('سوق نامٍ وواعد', 'un marché prometteur en croissance', 'a promising growing market');
        var A = v.ask || tr('تمويلاً أولياً متواضعاً', 'un financement initial modeste', 'modest seed funding');
        return tr('# ملخص تنفيذي — ', '# Résumé exécutif — ', '# Executive summary — ') + N + '\n\n' +
          tr('المشكلة:', 'Problème :', 'Problem:') + ' ' + P + '.\n' +
          tr('الحل:', 'Solution :', 'Solution:') + ' ' + S + '.\n' +
          tr('السوق:', 'Marché :', 'Market:') + ' ' + M + '.\n' +
          tr('نموذج الربح:', 'Modèle économique :', 'Business model:') + ' ' + tr('اشتراكات شهرية منخفضة مع حصة من المعاملات.', 'abonnements mensuels abordables + commission sur transactions.', 'affordable monthly subscriptions + transaction fees.') + '\n' +
          tr('الطلب:', 'Demande :', 'Ask:') + ' ' + tr('نبحث عن', 'Nous recherchons') + ' ' + A + ' ' + tr('مقابل حصة من الشركة ودعم شبكة علاقات.', 'contre une participation et un appui réseau.', 'in exchange for equity and network support.');
      },
    },
  ];
  var checks = []; // filled for TRL tool

  function toolCardHtml(tool) {
    var fields = tool.fields.map(function (f) {
      return '<label><span>' + esc(f[1]) + '</span><input class="glass-input" data-tool-field="' + tool.id + '" data-k="' + f[0] + '" placeholder="' + esc(f[3] || '') + '"></label>';
    }).join('');
    var checksHtml = '';
    if (tool.id === 'trl') {
      checksHtml = '<div class="mt">' + tool.checks.map(function (c, i) {
        return '<label class="check-row"><input type="checkbox" data-trl-check="' + i + '"><span>' + esc(c) + '</span></label>';
      }).join('') + '</div>';
    }
    var title = lang() === 'fr' ? tool.fr : (lang() === 'en' ? tool.en : tool.ar);
    return '<div class="card" id="tool-' + tool.id + '">' +
      '<h3>' + esc(title) + '</h3>' +
      '<div class="form-grid">' + fields + '</div>' + checksHtml +
      '<div class="row gap mt">' +
      '<button type="button" class="btn btn-glass" data-tool-offline="' + tool.id + '">' + esc(tr('توليد أوفلاين', 'Générer hors-ligne', 'Generate offline')) + '</button>' +
      '<button type="button" class="btn btn-primary" data-tool-ai="' + tool.id + '">' + esc(tr('توليد بالذكاء الاصطناعي', 'Générer par IA', 'Generate with AI')) + '</button>' +
      '<button type="button" class="btn btn-glass" data-tool-deck="' + tool.id + '" disabled>' + esc(tr('تحويل إلى عرض في مُعرِض', 'Convertir en présentation', 'Turn into a deck')) + '</button>' +
      '</div>' +
      '<pre class="output mt" id="tool-out-' + tool.id + '" hidden></pre>' +
      '</div>';
  }

  function renderInventor() {
    var root = $('#inventorRoot');
    root.innerHTML =
      '<div class="page-head"><h1>' + esc(tr('مختبر المخترع', 'Labo Inventeur', 'Inventor Lab')) + '</h1>' +
      '<p>' + esc(tr('سبع أدوات عملية: توليد أوفلاين جاهز دائماً، وذكاء اصطناعي عند توفر مفتاحك الشخصي.', 'Sept outils : modèles hors-ligne toujours prêts, IA si tu as ta clé.', 'Seven tools: always-ready offline templates, plus AI when your key is set.')) + '</p></div>' +
      TOOLS.map(toolCardHtml).join('');

    TOOLS.forEach(function (tool) {
      var out = document.getElementById('tool-out-' + tool.id);
      var deckBtn = document.querySelector('[data-tool-deck="' + tool.id + '"]');
      function readValues() {
        var v = {};
        $$('#tool-' + tool.id + ' [data-tool-field]').forEach(function (inp) { v[inp.getAttribute('data-k')] = inp.value.trim(); });
        return v;
      }
      function readChecks() {
        return $$('#tool-' + tool.id + ' [data-trl-check]').filter(function (c) { return c.checked; })
          .map(function (c) { return tool.checks[+c.getAttribute('data-trl-check')]; });
      }
      function show(text) {
        out.textContent = text;
        out.hidden = false;
        inventorOutputs[tool.id] = text;
        deckBtn.disabled = false;
      }
      var offBtn = document.querySelector('[data-tool-offline="' + tool.id + '"]');
      offBtn.addEventListener('click', function () {
        var v = readValues();
        show(tool.id === 'trl' ? tool.offline(v, readChecks()) : tool.offline(v));
      });
      var aiBtn = document.querySelector('[data-tool-ai="' + tool.id + '"]');
      aiBtn.addEventListener('click', function () {
        var v = readValues();
        generateFlow(out,
          tr('جارٍ توليد بالذكاء الاصطناعي…', 'Génération IA…', 'Generating with AI…'),
          function () { return window.RafiqAI.chat(tool.buildPrompt(v, readChecks())); },
          function () { return tool.id === 'trl' ? tool.offline(v, readChecks()) : tool.offline(v); }
        ).then(function () {
          if (out.textContent && out.textContent.indexOf('جارٍ') !== 0) {
            inventorOutputs[tool.id] = out.textContent;
            out.hidden = false;
            deckBtn.disabled = false;
          }
        });
      });
      deckBtn.addEventListener('click', function () {
        var text = inventorOutputs[tool.id] || out.textContent;
        if (!text) return;
        var title = lang() === 'fr' ? tool.fr : (lang() === 'en' ? tool.en : tool.ar);
        createDeckFromText(tr('من المخترع: ', 'De l’inventeur : ', 'From Inventor Lab: ') + title, text);
        location.hash = '#presenter';
        toast(tr('أُنشئ عرض جديد في مُعرِض ✓', 'Nouvelle présentation créée ✓', 'New deck created ✓'), 'ok');
      });
    });
  }

  /* ─────────────────── Branch 3: Academia ────────────────────────────── */
  var acadState = { summary: '', flashcards: [], mcqs: [] };
  var STOPWORDS = {};
  ('في من على إلى عن أن إن ما لا لم لن هو هي كان كانت يكون هذا هذه ذلك تلك التي الذي الذين مع عند لدى بين غير كل أي أيضا فقط قد لقد ثم أو و ثم بل لكن حيث إذ إذا لو لولا كي حتى مذ منذ') .split(' ').forEach(function (w) { STOPWORDS[w] = 1; });
  ('le la les de des du un une et est sont dans sur pour par au aux ce cette ces qui que avec sans chez entre aussi plus très') .split(' ').forEach(function (w) { STOPWORDS[w] = 1; });
  ('the a an and or of to in on for with is are was were be been this that these those it its as at by from') .split(' ').forEach(function (w) { STOPWORDS[w] = 1; });

  function splitSentences(text) {
    return String(text || '').replace(/\s+/g, ' ').match(/[^.!؟?؛;\n]+[.!؟?؛;]?/g)
      ? String(text || '').replace(/\s+/g, ' ').match(/[^.!؟?؛;\n]+[.!؟?؛;]?/g).map(function (s) { return s.trim(); }).filter(function (s) { return s.length > 12; })
      : [];
  }
  function wordFreq(words) {
    var f = {};
    words.forEach(function (w) {
      w = w.replace(/[^\p{L}\p{N}-]/gu, '').toLowerCase();
      if (w.length > 3 && !STOPWORDS[w]) f[w] = (f[w] || 0) + 1;
    });
    return f;
  }
  function topKeywords(text, n) {
    var freq = wordFreq(String(text || '').split(/\s+/));
    return Object.keys(freq).sort(function (a, b) { return freq[b] - freq[a]; }).slice(0, n || 12);
  }
  function offlineSummarize(text) {
    var sents = splitSentences(text);
    if (sents.length <= 3) return sents.join('\n');
    var freq = wordFreq(String(text).split(/\s+/));
    var scored = sents.map(function (s, idx) {
      var words = s.split(/\s+/).map(function (w) { return w.replace(/[^\p{L}\p{N}-]/gu, '').toLowerCase(); });
      var score = 0;
      words.forEach(function (w) { if (freq[w]) score += freq[w]; });
      if (idx === 0) score *= 1.6; // lead bias
      return { s: s, idx: idx, score: score };
    });
    var keep = Math.max(3, Math.min(10, Math.ceil(sents.length * 0.3)));
    var chosen = scored.slice().sort(function (a, b) { return b.score - a.score; }).slice(0, keep)
      .sort(function (a, b) { return a.idx - b.idx; });
    return chosen.map(function (c) { return '• ' + c.s; }).join('\n');
  }
  function offlineFlashcards(summaryText) {
    var sents = splitSentences(summaryText.replace(/•/g, ''));
    var cards = [];
    sents.slice(0, 8).forEach(function (s) {
      var words = s.split(/\s+/).filter(function (w) { return w.replace(/[^\p{L}]/gu, '').length > 4; });
      if (!words.length) return;
      var target = words.sort(function (a, b) { return b.length - a.length; })[0];
      var clean = target.replace(/[^\p{L}\p{N}-]/gu, '');
      cards.push({ q: s.replace(target, '_____'), a: clean });
    });
    return cards;
  }
  function offlineMcqs(summaryText) {
    var sents = splitSentences(summaryText.replace(/•/g, '')).slice(0, 5);
    var pool = topKeywords(summaryText, 20);
    return sents.map(function (s) {
      var words = s.split(/\s+/).filter(function (w) { return w.replace(/[^\p{L}]/gu, '').length > 4; });
      if (!words.length) return null;
      var target = words.sort(function (a, b) { return b.length - a.length; })[0];
      var answer = target.replace(/[^\p{L}\p{N}-]/gu, '');
      var distract = pool.filter(function (w) { return w !== answer.toLowerCase(); }).slice(0, 3);
      while (distract.length < 3) distract.push(tr('مفهوم آخر', 'autre concept', 'another concept'));
      var opts = shuffle(distract.concat([answer]));
      return {
        q: tr('أكمل الفراغ:', 'Complétez :', 'Fill in the blank:') + ' ' + s.replace(target, '_____'),
        options: opts,
        correct: opts.indexOf(answer),
      };
    }).filter(Boolean);
  }
  function shuffle(arr) {
    var a = arr.slice();
    for (var i = a.length - 1; i > 0; i--) {
      var j = Math.floor(Math.random() * (i + 1));
      var t = a[i]; a[i] = a[j]; a[j] = t;
    }
    return a;
  }
  function extractJsonArray(text) {
    if (!text) return null;
    var m = text.match(/\[[\s\S]*\]/);
    if (!m) return null;
    try {
      var v = JSON.parse(m[0]);
      return Array.isArray(v) ? v : null;
    } catch (e) { return null; }
  }

  function renderAcademia() {
    var root = $('#academiaRoot');
    root.innerHTML =
      '<div class="page-head"><h1>' + esc(tr('الأكاديميا', 'Université', 'Academia')) + '</h1>' +
      '<p>' + esc(tr('من المحاضرة إلى الملخص والبطاقات وأسئلة MCQ، مخطط مراجعة ذكي، وتنسيق مراجع أكاديمي.', 'Du cours au résumé, flashcards et QCM, plan de révision et références académiques.', 'From lecture to summary, flashcards & MCQ, revision planner and academic references.')) + '</p></div>' +

      '<div class="card"><h3>' + esc(tr('المحاضرة ← ملخص + بطاقات + MCQ', 'Cours → résumé + flashcards + QCM', 'Lecture → summary + flashcards + MCQ')) + '</h3>' +
      '<label><span>' + esc(tr('نص المحاضرة', 'Texte du cours', 'Lecture text')) + '</span>' +
      '<textarea id="acLecture" class="glass-input" style="min-height:150px" placeholder="' + esc(tr('الصق نص المحاضرة هنا…', 'Colle le texte du cours ici…', 'Paste the lecture text here…')) + '"></textarea></label>' +
      '<div class="row gap mt">' +
      '<button type="button" class="btn btn-glass" id="acSumOff">' + esc(tr('تلخيص أوفلاين', 'Résumer hors-ligne', 'Summarize offline')) + '</button>' +
      '<button type="button" class="btn btn-primary" id="acSumAi">' + esc(tr('تلخيص بالذكاء الاصطناعي', 'Résumer par IA', 'Summarize with AI')) + '</button>' +
      '<button type="button" class="btn btn-glass" id="acCardsOff" disabled>' + esc(tr('بطاقات تعليمية', 'Flashcards', 'Flashcards')) + '</button>' +
      '<button type="button" class="btn btn-glass" id="acMcqOff" disabled>' + esc(tr('أسئلة MCQ', 'Questions QCM', 'MCQ questions')) + '</button>' +
      '</div>' +
      '<pre class="output mt" id="acSummary" hidden></pre>' +
      '<div id="acCardsBox" class="mt"></div>' +
      '<div id="acMcqBox" class="mt"></div>' +
      '</div>' +

      '<div class="card"><h3>' + esc(tr('مخطط مراجعة الامتحان الذكي', 'Plan de révision d’examen', 'Smart exam revision planner')) + '</h3>' +
      '<div class="form-grid">' +
      '<label><span>' + esc(tr('تاريخ اليوم', 'Date de départ', 'Start date')) + '</span><input type="date" id="plStart" class="glass-input"></label>' +
      '<label><span>' + esc(tr('تاريخ الامتحان', 'Date d’examen', 'Exam date')) + '</span><input type="date" id="plExam" class="glass-input"></label>' +
      '<label><span>' + esc(tr('ساعات المراجعة يومياً', 'Heures/jour', 'Hours per day')) + '</span><input type="number" id="plHours" class="glass-input" value="3" min="1" max="12"></label>' +
      '<label><span>' + esc(tr('المواد (سطر لكل مادة: الاسم | الساعات الكلية)', 'Matières (nom | heures totales, une par ligne)', 'Subjects (name | total hours, one per line')) + '</span>' +
      '<textarea id="plSubjects" class="glass-input" placeholder="' + esc(tr('الرياضيات | 12', 'Maths | 12', 'Mathematics | 12')) + '\n' + esc(tr('الفيزياء | 8', 'Physique | 8', 'Physics | 8')) + '"></textarea></label>' +
      '</div>' +
      '<button type="button" class="btn btn-primary" id="plGo">' + esc(tr('إنشاء المخطط', 'Créer le plan', 'Build plan')) + '</button>' +
      '<div id="plOut" class="mt"></div></div>' +

      '<div class="card"><h3>' + esc(tr('منسّق المراجع الأكاديمية', 'Formateur de références', 'Academic reference formatter')) + '</h3>' +
      '<div class="form-grid">' +
      '<label><span>' + esc(tr('المؤلف', 'Auteur', 'Author')) + '</span><input id="rfAuthor" class="glass-input" placeholder="Benali, A."></label>' +
      '<label><span>' + esc(tr('السنة', 'Année', 'Year')) + '</span><input id="rfYear" class="glass-input" placeholder="2024"></label>' +
      '<label><span>' + esc(tr('العنوان', 'Titre', 'Title')) + '</span><input id="rfTitle" class="glass-input"></label>' +
      '<label><span>' + esc(tr('المصدر (مجلة/دار نشر)', 'Source (revue/éditeur)', 'Source (journal/publisher')) + '</span><input id="rfSource" class="glass-input"></label>' +
      '<label><span>' + esc(tr('المجلد', 'Volume', 'Volume')) + '</span><input id="rfVol" class="glass-input"></label>' +
      '<label><span>' + esc(tr('العدد', 'Numéro', 'Issue')) + '</span><input id="rfIssue" class="glass-input"></label>' +
      '<label><span>' + esc(tr('الصفحات', 'Pages', 'Pages')) + '</span><input id="rfPages" class="glass-input" placeholder="12–25"></label>' +
      '<label><span>DOI / URL</span><input id="rfDoi" class="glass-input" dir="ltr"></label>' +
      '</div>' +
      '<button type="button" class="btn btn-primary" id="rfGo">' + esc(tr('تنسيق', 'Formater', 'Format')) + '</button>' +
      '<div id="rfOut" class="mt"></div></div>';

    var today = new Date(); today.setHours(0, 0, 0, 0);
    var tmr = new Date(today.getTime() + 7 * 86400000);
    $('#plStart').value = today.toISOString().slice(0, 10);
    $('#plExam').value = tmr.toISOString().slice(0, 10);

    function lectureText() { return $('#acLecture').value.trim(); }
    function setSummary(text) {
      var s = $('#acSummary');
      acadState.summary = text;
      s.textContent = text;
      s.hidden = !text;
      var has = !!text;
      $('#acCardsOff').disabled = !has;
      $('#acMcqOff').disabled = !has;
      $('#acCardsBox').innerHTML = '';
      $('#acMcqBox').innerHTML = '';
      acadState.flashcards = [];
      acadState.mcqs = [];
    }
    $('#acSumOff').addEventListener('click', function () {
      var t = lectureText();
      if (!t) { toast(tr('الصق نص المحاضرة أولاً', 'Colle d’abord le texte du cours', 'Paste the lecture text first'), 'err'); return; }
      setSummary(offlineSummarize(t));
    });
    $('#acSumAi').addEventListener('click', function () {
      var t = lectureText();
      if (!t) { toast(tr('الصق نص المحاضرة أولاً', 'Colle d’abord le texte du cours', 'Paste the lecture text first'), 'err'); return; }
      var out = $('#acSummary'); out.hidden = false;
      generateFlow(out, tr('جارٍ التلخيص بالذكاء الاصطناعي…', 'Résumé IA…', 'AI summarizing…'),
        function () {
          return window.RafiqAI.chat('لخّص المحاضرة التالية في نقاط مركزة قصيرة مع الحفاظ على المصطلحات الأساسية. اكتب بـ' + langName() + ':\n\n' + t);
        },
        function () { return offlineSummarize(t); })
        .then(function () { setSummary(out.textContent); });
    });
    function renderFlashcards(cards) {
      acadState.flashcards = cards;
      var box = $('#acCardsBox');
      if (!cards.length) { box.innerHTML = '<p class="dim">' + esc(tr('لا بطاقات بعد — لخّص أولاً.', 'Aucune carte — résume d’abord.', 'No cards yet — summarize first.')) + '</p>'; return; }
      box.innerHTML = '<h4>' + esc(tr('بطاقات تعليمية (انقر للقلب)', 'Flashcards (clique pour retourner)', 'Flashcards (click to flip)')) + '</h4><div class="flash-grid">' +
        cards.map(function (c) {
          return '<div class="flashcard" tabindex="0"><div class="flash-inner"><div class="flash-face">' + esc(c.q) + '</div><div class="flash-face flash-back">' + esc(c.a) + '</div></div></div>';
        }).join('') + '</div>';
      $$('.flashcard', box).forEach(function (el) {
        el.addEventListener('click', function () { el.classList.toggle('flipped'); });
      });
    }
    function renderMcqs(list) {
      acadState.mcqs = list;
      var box = $('#acMcqBox');
      if (!list.length) { box.innerHTML = '<p class="dim">' + esc(tr('لا أسئلة بعد — لخّص أولاً.', 'Aucune question — résume d’abord.', 'No questions yet — summarize first.')) + '</p>'; return; }
      var scoreState = { answered: 0, correct: 0 };
      box.innerHTML = '<h4>' + esc(tr('اختبار MCQ تفاعلي', 'QCM interactif', 'Interactive MCQ quiz')) + '</h4>' +
        '<p class="dim small" id="mcqScore"></p>' +
        list.map(function (q, qi) {
          return '<div class="card" style="margin-bottom:10px"><p style="margin:0 0 6px"><strong>Q' + (qi + 1) + '.</strong> ' + esc(q.q) + '</p>' +
            q.options.map(function (o, oi) {
              return '<button type="button" class="opt-btn" data-q="' + qi + '" data-o="' + oi + '">' + esc(o) + '</button>';
            }).join('') + '</div>';
        }).join('');
      function updScore() {
        var el = $('#mcqScore');
        if (el) el.textContent = scoreState.answered ? (tr('النتيجة:', 'Score :', 'Score:') + ' ' + scoreState.correct + '/' + scoreState.answered) : '';
      }
      $$('.opt-btn', box).forEach(function (btn) {
        btn.addEventListener('click', function () {
          var qi = +btn.getAttribute('data-q'), oi = +btn.getAttribute('data-o');
          var q = list[qi];
          var group = $$('.opt-btn[data-q="' + qi + '"]', box);
          group.forEach(function (b) {
            b.disabled = true;
            if (+b.getAttribute('data-o') === q.correct) b.classList.add('correct');
          });
          if (oi !== q.correct) btn.classList.add('wrong');
          scoreState.answered++;
          if (oi === q.correct) scoreState.correct++;
          updScore();
        });
      });
    }
    $('#acCardsOff').addEventListener('click', function () {
      var t = lectureText();
      if (aiReady()) {
        var box = $('#acCardsBox');
        box.innerHTML = '<p class="dim">' + esc(tr('جارٍ توليد البطاقات بالذكاء الاصطناعي…', 'Génération des flashcards par IA…', 'Generating flashcards with AI…')) + '</p>';
        window.RafiqAI.chat('حوّل الملخص التالي إلى بطاقات تعليمية (سؤال/جواب) في صيغة JSON فقط: [{"q":"...","a":"..."}] بحد أقصى 10 بطاقات، واكتب النصوص بـ' + langName() + ':\n\n' + acadState.summary)
          .then(function (txt) {
            var arr = extractJsonArray(txt);
            if (arr && arr.length && arr[0].q && arr[0].a) renderFlashcards(arr.slice(0, 12));
            else renderFlashcards(offlineFlashcards(acadState.summary));
          })
          .catch(function () { renderFlashcards(offlineFlashcards(acadState.summary)); });
      } else {
        renderFlashcards(offlineFlashcards(acadState.summary));
      }
    });
    $('#acMcqOff').addEventListener('click', function () {
      if (aiReady()) {
        var box = $('#acMcqBox');
        box.innerHTML = '<p class="dim">' + esc(tr('جارٍ توليد الأسئلة بالذكاء الاصطناعي…', 'Génération des questions par IA…', 'Generating questions with AI…')) + '</p>';
        window.RafiqAI.chat('من الملخص التالي أنشئ 5 أسئلة اختيار من متعدد بصيغة JSON فقط: [{"q":"...","options":["...","...","...","..."],"correct":0}] حيث correct رقم الإجابة الصحيحة. اكتب بـ' + langName() + ':\n\n' + acadState.summary)
          .then(function (txt) {
            var arr = extractJsonArray(txt);
            if (arr && arr.length && arr[0].options && arr[0].options.length >= 2) renderMcqs(arr.slice(0, 6));
            else renderMcqs(offlineMcqs(acadState.summary));
          })
          .catch(function () { renderMcqs(offlineMcqs(acadState.summary)); });
      } else {
        renderMcqs(offlineMcqs(acadState.summary));
      }
    });

    $('#plGo').addEventListener('click', function () {
      var start = new Date($('#plStart').value + 'T00:00:00');
      var exam = new Date($('#plExam').value + 'T00:00:00');
      var perDay = Math.max(1, num($('#plHours').value, 3));
      var subs = $('#plSubjects').value.split('\n').map(function (l) {
        var parts = l.split('|');
        return { name: (parts[0] || '').trim(), left: Math.max(0, num((parts[1] || '').trim(), 0)) };
      }).filter(function (s) { return s.name && s.left > 0; });
      var out = $('#plOut');
      if (!subs.length || isNaN(start.getTime()) || isNaN(exam.getTime()) || exam <= start) {
        out.innerHTML = '<p class="dim">' + esc(tr('تحقق من التواريخ والمواد (الاسم | الساعات).', 'Vérifie les dates et les matières (nom | heures).', 'Check dates and subjects (name | hours).')) + '</p>';
        return;
      }
      var rows = '';
      var d = new Date(start), guard = 0;
      var totalLeft = subs.reduce(function (a, s) { return a + s.left; }, 0);
      while (d < exam && guard++ < 366 && totalLeft > 0.001) {
        var quota = perDay;
        var dayText = [];
        var sorted = subs.slice().sort(function (a, b) { return b.left - a.left; });
        for (var i = 0; i < sorted.length && quota > 0.001; i++) {
          var s = sorted[i];
          if (s.left <= 0) continue;
          var take = Math.min(2, quota, s.left);
          s.left = Math.round((s.left - take) * 100) / 100;
          totalLeft -= take;
          quota -= take;
          dayText.push('<strong>' + esc(s.name) + '</strong>: ' + fmt2(take) + 'h');
        }
        if (dayText.length) {
          rows += '<tr><td>' + d.toISOString().slice(0, 10) + '</td><td style="text-align:start">' + dayText.join(' • ') + '</td></tr>';
        }
        d.setDate(d.getDate() + 1);
      }
      var remaining = subs.filter(function (s) { return s.left > 0.001; });
      out.innerHTML = '<h4>' + esc(tr('المخطط:', 'Plan :', 'Plan:')) + '</h4><div class="tbl-wrap"><table class="tbl">' +
        '<thead><tr><th>' + esc(tr('التاريخ', 'Date', 'Date')) + '</th><th>' + esc(tr('الجلسات', 'Séances', 'Sessions')) + '</th></tr></thead><tbody>' + rows + '</tbody></table></div>' +
        (remaining.length ? '<p class="dim small mt">' + esc(tr('متبقٍّ بعد فترة المراجعة:', 'Reste après la période :', 'Left after the period:')) + ' ' + remaining.map(function (s) { return esc(s.name) + ' (' + fmt2(s.left) + 'h)'; }).join('، ') + '</p>' : '<p class="dim small mt">' + esc(tr('تمت تغطية كل الساعات قبل الامتحان ✓', 'Toutes les heures sont couvertes avant l’examen ✓', 'All hours covered before the exam ✓')) + '</p>');
    });

    $('#rfGo').addEventListener('click', function () {
      var A = $('#rfAuthor').value.trim(), Y = $('#rfYear').value.trim() || 'n.d.', T = $('#rfTitle').value.trim();
      var S = $('#rfSource').value.trim(), V = $('#rfVol').value.trim(), I = $('#rfIssue').value.trim();
      var P = $('#rfPages').value.trim(), D = $('#rfDoi').value.trim();
      if (!A || !T) { toast(tr('المؤلف والعنوان مطلوبان', 'Auteur et titre requis', 'Author and title required'), 'err'); return; }
      var apa = A + ' (' + Y + '). ' + T + '.' + (S ? ' ' + S : '') + (V ? ', ' + V : '') + (I ? '(' + I + ')' : '') + (P ? ', ' + P : '') + '.' + (D ? ' ' + D : '');
      var chic = A + '. ' + Y + '. "' + T + '." ' + S + (V ? ' ' + V : '') + (I ? ' (' + I + ')' : '') + (P ? ': ' + P : '') + '.';
      var ieee = '[1] ' + A + ', "' + T + '," ' + S + (V ? ', vol. ' + V : '') + (I ? ', no. ' + I : '') + (P ? ', pp. ' + P : '') + ', ' + Y + '.';
      function box(lbl, txt) {
        return '<div class="card" style="margin-bottom:10px"><div class="row gap" style="justify-content:space-between"><strong>' + esc(lbl) + '</strong>' +
          '<button type="button" class="btn btn-ghost" data-copy="' + esc(txt) + '">' + esc(tr('نسخ', 'Copier', 'Copy')) + '</button></div>' +
          '<pre class="output" style="margin:8px 0 0">' + esc(txt) + '</pre></div>';
      }
      var out = $('#rfOut');
      out.innerHTML = box('APA 7th', apa) + box('Chicago', chic) + box('IEEE', ieee);
      $$('[data-copy]', out).forEach(function (b) {
        b.addEventListener('click', function () { copyText(b.getAttribute('data-copy')); });
      });
    });
  }

  /* ─────────────────── Branch 4: Internships & Competence ────────────── */
  var compState = null;
  function compTemplates() {
    // 9 diagnostic questions (3 tiers × 3 topics), specialty-parameterized.
    return [
      { tier: 1, tk: tr('المفاهيم الأساسية', 'Concepts fondamentaux', 'Core concepts'), q: function (s) { return tr('ما أول خطوة صحيحة لفهم أي موضوع في تخصص «', 'Première étape correcte pour comprendre un sujet en «', 'First correct step to understand any topic in "') + s + tr('»؟', ' » ?', '"?'); }, o: function () { return [tr('تحديد المفاهيم الأساسية وربطها ببعضها', 'Identifier les concepts clés et les relier', 'Identify the core concepts and link them'), tr('حفظ أكبر قدر من المعلومات دون فهم', 'Mémoriser un maximum sans comprendre', 'Memorize as much as possible without understanding'), tr('البدء مباشرة بالتطبيقات المعقدة', 'Commencer directement par les applications complexes', 'Start directly with complex applications'), tr('تجنّب الأسئلة والمناقشة', 'Éviter les questions et la discussion', 'Avoid questions and discussion')]; }, c: 0 },
      { tier: 1, tk: tr('المصطلحات', 'Terminologie', 'Terminology'), q: function (s) { return tr('لماذا تُعدّ المصطلحات الدقيقة مهمة في «', 'Pourquoi la terminologie précise est-elle importante en «', 'Why does precise terminology matter in "') + s + tr('»؟', ' » ?', '"?'); }, o: function () { return [tr('لضمان تواصل واضح وتجنّب سوء الفهم', 'Elle garantit une communication claire et évite les malentendus', 'It ensures clear communication and avoids misunderstandings'), tr('لتعقيد الموضوع أمام المبتدئين', 'Pour compliquer le sujet pour les débutants', 'To complicate the subject for beginners'), tr('لإظهار الحفظ فقط', 'Pour montrer qu’on a mémorisé', 'Just to show memorization'), tr('لا أهمية عملية لها', 'Elle n’a aucune importance pratique', 'It has no practical importance')]; }, c: 0 },
      { tier: 1, tk: tr('أدوات العمل', 'Outils de travail', 'Work tools'), q: function (s) { return tr('ما الاستخدام الأنسب للأدوات عند بداية تعلّم «', 'Quel est le meilleur usage des outils en débutant «', 'Best way to use tools when starting "') + s + tr('»؟', ' » ?', '"?'); }, o: function () { return [tr('اختيار أداة مناسبة للمهمة والتحقق من إعداداتها', 'Choisir l’outil adapté et vérifier ses réglages', 'Pick the right tool and check its settings'), tr('استخدام كل الأدوات معاً دفعة واحدة', 'Tout utiliser en même temps', 'Use every tool at once'), tr('تجاهل دليل الاستعمال', 'Ignorer le manuel d’utilisation', 'Ignore the user manual'), tr('الاعتماد على أداة واحدة لكل المهام', 'N’utiliser qu’un seul outil pour tout', 'Use one single tool for everything')]; }, c: 0 },
      { tier: 2, tk: tr('التطبيق العملي', 'Application pratique', 'Practical application'), q: function (s) { return tr('أثناء مهمة تطبيقية في «', 'Pendant une tâche pratique en «', 'During a practical task in "') + s + tr('» ظهرت مشكلة غير متوقعة. التصرف الأمثل:', ' » un problème est survenu. Que faire ?', '" an unexpected problem arose. Best response:'); }, o: function () { return [tr('تشخيص السبب خطوة بخطوة وتوثيق الحل', 'Diagnostiquer pas à pas et documenter la solution', 'Diagnose step by step and document the fix'), tr('تجاهل المشكلة ومتابعة العمل', 'Ignorer le problème et continuer', 'Ignore the problem and continue'), tr('إعادة نفس الخطوات دون تغيير', 'Répéter les mêmes étapes sans changer', 'Repeat the same steps unchanged'), tr('طلب الحل جاهزاً دون أي محاولة', 'Demander la solution sans essayer', 'Ask for the ready-made solution without trying')]; }, c: 0 },
      { tier: 2, tk: tr('حل المشاكل', 'Résolution de problèmes', 'Problem solving'), q: function (s) { return tr('عند مواجهة مشكلة متكررة في «', 'Face à un problème récurrent en «', 'Facing a recurring problem in "') + s + tr('»، أفضل منهج:', ' » , meilleure démarche :', '", the best approach is:'); }, o: function () { return [tr('جمع البيانات وتحليل الأنماط قبل اقتراح الحل', 'Collecter des données et analyser les schémas avant de proposer une solution', 'Gather data and analyze patterns before proposing a fix'), tr('تجريب حلول عشوائية سريعة', 'Essayer des solutions au hasard', 'Try random quick fixes'), tr('تغيير كل شيء دفعة واحدة', 'Tout changer d’un coup', 'Change everything at once'), tr('انتظار مرور المشكلة وحدها', 'Attendre que le problème passe seul', 'Wait for the problem to go away by itself')]; }, c: 0 },
      { tier: 2, tk: tr('منهجية العمل', 'Méthodologie', 'Methodology'), q: function (s) { return tr('ما الترتيب السليم لسير مشروع ضمن «', 'Quel est le bon ordre pour un projet en «', 'Correct order for a project in "') + s + tr('»؟', ' » ?', '"?'); }, o: function () { return [tr('تحليل المتطلبات، ثم التخطيط، ثم التنفيذ والتحقق', 'Analyser les besoins, planifier, exécuter puis vérifier', 'Analyze requirements, plan, execute, then verify'), tr('التنفيذ فوراً دون تحليل', 'Exécuter immédiatement sans analyser', 'Execute immediately without analysis'), tr('التحقق قبل التخطيط', 'Vérifier avant de planifier', 'Verify before planning'), tr('الاعتماد على الذاكرة فقط', 'Se fier uniquement à sa mémoire', 'Rely on memory alone')]; }, c: 0 },
      { tier: 3, tk: tr('التحليل المتقدم', 'Analyse avancée', 'Advanced analysis'), q: function (s) { return tr('في موقف معقد ضمن «', 'Dans une situation complexe en «', 'In a complex situation in "') + s + tr('» تتعارض فيه الحلول، المعيار الأهم للمفاضلة:', ' » avec des solutions contradictoires, le critère clé :', '" with conflicting solutions, the key criterion:'); }, o: function () { return [tr('تحليل التكلفة والمخاطر والنتائج القابلة للقياس', 'Analyser coût, risques et résultats mesurables', 'Analyze cost, risk and measurable outcomes'), tr('اختيار الحل الأسرع دائماً', 'Toujours choisir le plus rapide', 'Always pick the fastest'), tr('اتباع رأي الأغلبية دون دليل', 'Suivre la majorité sans preuve', 'Follow the majority without evidence'), tr('تأجيل القرار إلى الأبد', 'Reporter la décision indéfiniment', 'Postpone the decision forever')]; }, c: 0 },
      { tier: 3, tk: tr('الجودة والابتكار', 'Qualité et innovation', 'Quality & innovation'), q: function (s) { return tr('كيف تحقق تحسيناً مستمراً في ممارسة «', 'Comment améliorer continuellement sa pratique en «', 'How to continuously improve your practice in "') + s + tr('»؟', ' » ?', '"?'); }, o: function () { return [tr('قياس الأداء دورياً وتجريب تحسينات صغيرة موثقة', 'Mesurer régulièrement et tester de petites améliorations documentées', 'Measure regularly and test small documented improvements'), tr('تغيير الطريقة كلياً عند كل مرة', 'Tout changer à chaque fois', 'Change everything every time'), tr('الحفاظ على الوضع الحالي دائماً', 'Ne jamais rien changer', 'Never change anything'), tr('تجاهل ملاحظات المستخدمين', 'Ignorer les retours des utilisateurs', 'Ignore user feedback')]; }, c: 0 },
      { tier: 3, tk: tr('اتخاذ القرار', 'Prise de décision', 'Decision-making'), q: function (s) { return tr('أمامك في «', 'Devant deux options proches en «', 'Facing two close options in "') + s + tr('»، القرار الاحترافي:', ' » , la décision professionnelle :', '", the professional decision:'); }, o: function () { return [tr('المفاضلة بمعايير موضوعية مسبقة وتوثيق الأسباب', 'Comparer selon des critères objectifs prédéfinis et documenter', 'Compare with preset objective criteria and document the reasons'), tr('الاختيار العشوائي', 'Choisir au hasard', 'Choose randomly'), tr('تقليد المنافسين مباشرة', 'Copier les concurrents directement', 'Copy competitors directly'), tr('ترك القرار للظروف', 'Laisser le hasard décider', 'Leave it to chance')]; }, c: 0 },
    ];
  }
  function compPrompt(spec) {
    return 'أنت مقيّم كفاءات جامعي. أنشئ 9 أسئلة تشخيصية (اختيار من متعدد، 4 خيارات، إجابة صحيحة واحدة واضحة) موجهة لتخصص حر يكتبه الطالب: «' + spec + '».\n' +
      'المستويات: 3 أسئلة مبتدئ (tier 1)، 3 متوسط (tier 2)، 3 متقدم (tier 3). مواضيع متنوعة (مفاهيم، مصطلحات، أدوات، تطبيق، حل مشاكل، منهجية، تحليل، جودة، قرار).\n' +
      'أعد JSON فقط بهذا الشكل: [{"tier":1,"topic":"...","q":"...","options":["...","...","...","..."],"correct":0}]\n' +
      'اكتب كل النصوص بـ' + langName() + '.';
  }

  function renderInternships() {
    var root = $('#internshipsRoot');
    var p = state.profile;
    root.innerHTML =
      '<div class="page-head"><h1>' + esc(tr('التربصات والتوظيف', 'Stages & emploi', 'Internships & employment')) + '</h1>' +
      '<p>' + esc(tr('اختبار كفاءة تشخيصي بتخصصك الحقيقي، ومولّد رسائل تربص وتحفيز رسمية قابلة للنسخ والطباعة A4.', 'Test de compétence diagnostique sur ta vraie spécialité, générateur de lettres de stage et de motivation prêtes à copier/imprimer (A4).', 'Diagnostic competence test on your real major, plus official internship & motivation letter generator (copy-ready, A4-printable).')) + '</p></div>' +

      '<div class="card"><div class="kicker">' + esc(tr('اختبار الكفاءة', 'Test de compétence', 'Competence test')) + '</div>' +
      '<h3>' + esc(tr('اختبار كفاءة مخصص — بتخصصك أنت من يحدده', 'Test personnalisé — ta spécialité, ton choix', 'Custom competence test — your specialty, your choice')) + '</h3>' +
      '<p class="dim small">' + esc(tr('اكتب أي تخصص أو دور وظيفي (مثال: إدارة الموارد البشرية، الذكاء الاصطناعي، المحاسبة…) وسيُبنى الاختبار حوله: بالذكاء الاصطناعي عند توفر مفتاحك، أو ببنك تشخيصي ديناميكي أوفلاين. 9 أسئلة متكيفة (3 مستويات) مع تفصيل المهارات.', 'Écris n’importe quelle spécialité (ex. RH, IA, comptabilité…) : le test se construit autour — par IA si ta clé est présente, sinon banque diagnostique hors-ligne. 9 questions adaptatives.', 'Type any major or job role (e.g. HR, AI, accounting…): the test is built around it — AI when your key is set, otherwise a dynamic offline diagnostic bank. 9 adaptive questions.')) + '</p>' +
      '<label><span>' + esc(tr('تخصصك أو الدور الوظيفي المستهدف', 'Ta spécialité ou le poste visé', 'Your major or target job role')) + '</span>' +
      '<input id="compSpec" class="glass-input" placeholder="' + esc(tr('اكتب تخصصك بحرية… مثال: إدارة الموارد البشرية', 'Écris ta spécialité librement… ex. Ressources humaines', 'Type your major freely… e.g. Human Resources')) + '"></label>' +
      '<div class="row gap mt">' +
      '<button type="button" class="btn btn-primary" id="compStart" disabled>' + esc(tr('بدء الاختبار', 'Commencer le test', 'Start test')) + '</button>' +
      (aiReady() ? '<span class="pill ok">' + esc(tr('وضع الذكاء الاصطناعي مفعّل', 'Mode IA activé', 'AI mode on')) + '</span>' : '<span class="pill warn">' + esc(tr('وضع أوفلاين تشخيصي', 'Mode hors-ligne', 'Offline diagnostic mode')) + '</span>') +
      '</div>' +
      '<div id="compBox" class="mt"></div></div>' +

      '<div class="card"><h3>' + esc(tr('مولّد رسائل التربص والتحفيز', 'Générateur de lettres de stage', 'Internship & motivation letter generator')) + '</h3>' +
      '<div class="row gap">' +
      '<button type="button" class="btn btn-glass" id="ltTypeReq">' + esc(tr('طلب تربص', 'Demande de stage', 'Internship request')) + '</button>' +
      '<button type="button" class="btn btn-glass" id="ltTypeMot">' + esc(tr('رسالة تحفيزية', 'Lettre de motivation', 'Motivation letter')) + '</button>' +
      '</div>' +
      '<div class="form-grid mt">' +
      '<label><span>' + esc(tr('الجهة / المؤسسة', 'Organisme', 'Organization')) + '</span><input id="ltOrg" class="glass-input"></label>' +
      '<label><span>' + esc(tr('المصلحة / القسم', 'Service', 'Department')) + '</span><input id="ltDept" class="glass-input"></label>' +
      '<label><span>' + esc(tr('الموضوع / التربص المطلوب', 'Objet / stage souhaité', 'Subject / requested internship')) + '</span><input id="ltSubject" class="glass-input"></label>' +
      '<label><span>' + esc(tr('المدة أو التواريخ', 'Durée ou dates', 'Duration or dates')) + '</span><input id="ltDates" class="glass-input" placeholder="01/07/2026 — 31/08/2026"></label>' +
      '</div>' +
      '<div class="row gap">' +
      '<button type="button" class="btn btn-primary" id="ltGen">' + esc(tr('إنشاء الرسالة', 'Générer la lettre', 'Generate letter')) + '</button>' +
      '<button type="button" class="btn btn-glass" id="ltCopy" disabled>' + esc(tr('نسخ', 'Copier', 'Copy')) + '</button>' +
      '<button type="button" class="btn btn-glass" id="ltPrint" disabled>' + esc(tr('طباعة A4', 'Imprimer A4', 'Print A4')) + '</button>' +
      '</div>' +
      '<pre class="output mt" id="ltOut" hidden></pre>' +
      '</div>';

    var specIn = $('#compSpec');
    var startBtn = $('#compStart');
    function syncStart() { startBtn.disabled = !specIn.value.trim(); }
    specIn.addEventListener('input', syncStart);
    syncStart();

    function compOfflinePool(spec) {
      return compTemplates().map(function (t) {
        var opts = shuffle(t.o(spec).map(function (txt, idx) { return { txt: txt, ok: idx === t.c }; }));
        return { tier: t.tier, topic: t.tk, q: t.q(spec), options: opts.map(function (o) { return o.txt; }), correct: opts.findIndex(function (o) { return o.ok; }) };
      });
    }
    function startComp(pool, source) {
      compState = {
        spec: specIn.value.trim(), pool: pool, source: source,
        tier: 1, streakOk: 0, streakBad: 0, done: 0, total: 9,
        earned: 0, possible: 0, history: [], current: null, locked: false,
      };
      nextCompQuestion();
    }
    function pickQuestion() {
      var byTier = [1, 2, 3].map(function (t) { return compState.pool.filter(function (q) { return q.tier === t; }); });
      var cur = byTier[compState.tier - 1];
      if (cur.length) return cur[0];
      for (var d = 1; d < 3; d++) {
        if (byTier[compState.tier - 1 + d] && byTier[compState.tier - 1 + d].length) return byTier[compState.tier - 1 + d][0];
        if (byTier[compState.tier - 1 - d] && byTier[compState.tier - 1 - d].length) return byTier[compState.tier - 1 - d][0];
      }
      return null;
    }
    function tierPoints(t) { return t === 1 ? 1 : (t === 2 ? 1.5 : 2); }
    function nextCompQuestion() {
      var box = $('#compBox');
      if (compState.done >= compState.total) { finishComp(); return; }
      var q = pickQuestion();
      if (!q) { finishComp(); return; }
      compState.current = q;
      compState.locked = false;
      compState.pool = compState.pool.filter(function (x) { return x !== q; });
      var tierLbl = [tr('مبتدئ', 'Débutant', 'Beginner'), tr('متوسط', 'Intermédiaire', 'Intermediate'), tr('متقدم', 'Avancé', 'Advanced')][compState.tier - 1];
      box.innerHTML =
        '<div class="row gap" style="justify-content:space-between">' +
        '<span class="pill">' + esc(tr('السؤال', 'Question', 'Question')) + ' ' + (compState.done + 1) + '/' + compState.total + '</span>' +
        '<span class="pill ok">' + esc(tr('المستوى:', 'Niveau :', 'Tier:')) + ' ' + esc(tierLbl) + '</span>' +
        '<span class="pill warn">' + esc(q.topic) + '</span></div>' +
        '<div class="bar mt"><i style="width:' + Math.round(compState.done / compState.total * 100) + '%"></i></div>' +
        '<p style="font-size:1.05rem;font-weight:800;margin:14px 0 6px">' + esc(q.q) + '</p>' +
        q.options.map(function (o, oi) {
          return '<button type="button" class="opt-btn" data-copt="' + oi + '">' + esc(o) + '</button>';
        }).join('');
      $$('#compBox [data-copt]').forEach(function (b) {
        b.addEventListener('click', function () {
          if (compState.locked) return;
          compState.locked = true;
          var oi = +b.getAttribute('data-copt');
          var ok = oi === q.correct;
          var pts = tierPoints(compState.tier);
          compState.possible += pts;
          if (ok) { compState.earned += pts; compState.streakOk++; compState.streakBad = 0; }
          else { compState.streakBad++; compState.streakOk = 0; }
          compState.history.push({ topic: q.topic, tier: compState.tier, ok: ok });
          compState.done++;
          $$('#compBox [data-copt]').forEach(function (bb, idx) {
            bb.disabled = true;
            if (idx === q.correct) bb.classList.add('correct');
          });
          if (!ok) b.classList.add('wrong');
          if (compState.streakOk >= 2 && compState.tier < 3) { compState.tier++; compState.streakOk = 0; }
          if (compState.streakBad >= 2 && compState.tier > 1) { compState.tier--; compState.streakBad = 0; }
          setTimeout(nextCompQuestion, 1100);
        });
      });
    }
    function finishComp() {
      var box = $('#compBox');
      var score = compState.possible > 0 ? (compState.earned / compState.possible) * 100 : 0;
      var perTier = { 1: [], 2: [], 3: [] };
      var perTopic = {};
      compState.history.forEach(function (h) {
        perTier[h.tier].push(h.ok ? 1 : 0);
        if (!perTopic[h.topic]) perTopic[h.topic] = { ok: 0, tot: 0 };
        perTopic[h.topic].tot++;
        if (h.ok) perTopic[h.topic].ok++;
      });
      function tierBar(t, lbl) {
        var arr = perTier[t];
        if (!arr.length) return '';
        var pct = Math.round(arr.reduce(function (a, b) { return a + b; }, 0) / arr.length * 100);
        return '<div style="margin:8px 0"><div class="row" style="justify-content:space-between"><span>' + esc(lbl) + '</span><strong>' + pct + '%</strong></div>' +
          '<div class="bar"><i style="width:' + pct + '%"></i></div></div>';
      }
      var tierNames = [tr('المستوى 1 — الأساسيات', 'Niveau 1 — Fondamentaux', 'Tier 1 — Foundations'), tr('المستوى 2 — التطبيق', 'Niveau 2 — Application', 'Tier 2 — Application'), tr('المستوى 3 — التحليل والقرار', 'Niveau 3 — Analyse & décision', 'Tier 3 — Analysis & decisions')];
      var verdict = score >= 80 ? tr('أداء ممتاز — جاهز للتربص', 'Excellent — prêt pour le stage', 'Excellent — internship-ready')
        : score >= 60 ? tr('جيد — راجع المواضيع الضعيفة بالأسفل', 'Bon — revois les points faibles ci-dessous', 'Good — review weak topics below')
        : score >= 40 ? tr('متوسط — يحتاج تقوية الأساسيات', 'Moyen — renforce les fondamentaux', 'Average — strengthen the foundations')
        : tr('بداية تحتاج عملاً منهجياً — أعد المحاولة بعد المراجعة', 'Début à travailler méthodiquement — réessaie après révision', 'A starting point — work methodically, then retry');
      var weak = Object.keys(perTopic).filter(function (t) { return perTopic[t].ok < perTopic[t].tot; });
      state.cert = { specialty: compState.spec, score: Math.round(score * 10) / 10, date: new Date().toISOString().slice(0, 10), source: compState.source };
      saveState();
      box.innerHTML =
        '<div class="stat" style="margin-bottom:12px"><div class="num">' + fmt2(score) + '/100</div>' +
        '<div class="lbl">' + esc(compState.spec) + ' • ' + esc(tr('مصدر الأسئلة: ', 'Source : ', 'Question source: ')) + '</div>' +
        '<p style="margin:8px 0 0"><span class="pill ' + (score >= 60 ? 'ok' : (score >= 40 ? 'warn' : 'bad')) + '">' + esc(verdict) + '</span></p></div>' +
        tierBar(1, tierNames[0]) + tierBar(2, tierNames[1]) + tierBar(3, tierNames[2]) +
        (weak.length ? '<p class="dim small mt">' + esc(tr('مواضيع للمراجعة:', 'À revoir :', 'Topics to review:')) + ' ' + weak.join(' • ') + '</p>' : '') +
        '<div class="row gap mt"><button type="button" class="btn btn-primary" id="compRetake">' + esc(tr('إعادة الاختبار', 'Refaire', 'Retake')) + '</button>' +
        '<button type="button" class="btn btn-glass" id="compCertPrint">' + esc(tr('طباعة النتيجة', 'Imprimer le résultat', 'Print result')) + '</button></div>';
      document.getElementById('compRetake').addEventListener('click', function () {
        if (compState.source === 'ai') startComp(compState.pool.concat(compTemplates().map(function (t) { return null; }).filter(Boolean)), 'ai');
        else startComp(compOfflinePool(compState.spec), 'offline');
      });
      document.getElementById('compCertPrint').addEventListener('click', function () {
        printHTML(letterDoc(
          tr('شهادة نتيجة اختبار الكفاءة', 'Résultat du test de compétence', 'Competence Test Result'),
          '<p><strong>' + esc(p.name || '—') + '</strong> — ' + esc(compState.spec) + '</p>' +
          '<p>' + esc(tr('النتيجة النهائية:', 'Score final :', 'Final score:')) + ' <strong>' + fmt2(score) + '/100</strong></p>' +
          '<p>' + esc(verdict) + '</p>' +
          '<p class="dim">' + new Date().toLocaleDateString(lang() === 'ar' ? 'ar-DZ' : (lang() === 'fr' ? 'fr-FR' : 'en-GB')) + '</p>'
        ));
      });
      toast(tr('حُفظت نتيجتك في صفحتك الرئيسية ✓', 'Ton résultat est sauvegardé ✓', 'Your result was saved ✓'), 'ok');
    }
    startBtn.addEventListener('click', function () {
      var spec = specIn.value.trim();
      if (!spec) return;
      var box = $('#compBox');
      if (aiReady()) {
        box.innerHTML = '<p class="dim">' + esc(tr('جارٍ توليد أسئلة مخصصة لتخصص «', 'Génération de questions sur mesure pour «', 'Generating custom questions for "')) + esc(spec) + tr('» بالذكاء الاصطناعي…', ' » par IA…', '" with AI…') + '</p>';
        window.RafiqAI.chat(compPrompt(spec), { maxTokens: 3000 }).then(function (txt) {
          var arr = extractJsonArray(txt);
          var valid = (arr || []).filter(function (q) { return q && q.q && Array.isArray(q.options) && q.options.length >= 2 && typeof q.correct === 'number'; });
          if (valid.length >= 6) {
            startComp(valid.map(function (q) {
              return { tier: [1, 2, 3].indexOf(q.tier) >= 0 ? q.tier : 1, topic: q.topic || spec, q: q.q, options: q.options, correct: q.correct };
            }), 'ai');
          } else {
            toast(tr('تعذّر قراءة أسئلة الذكاء الاصطناعي — تم استعمال البنك الأوفلاين', 'Lecture des questions IA impossible — banque hors-ligne utilisée', 'Could not read AI questions — offline bank used'), 'err');
            startComp(compOfflinePool(spec), 'offline');
          }
        }).catch(function (e) {
          toast(err.message + ' — ' + tr('تم استعمال البنك الأوفلاين', 'banque hors-ligne utilisée', 'offline bank used'), 'err');
          startComp(compOfflinePool(spec), 'offline');
        });
      } else {
        startComp(compOfflinePool(spec), 'offline');
      }
    });

    // letters (internship request / motivation)
    var ltKind = 'req';
    var ltLast = '';
    function setKind(k) {
      ltKind = k;
      $('#ltTypeReq').classList.toggle('btn-primary', k === 'req');
      $('#ltTypeReq').classList.toggle('btn-glass', k !== 'req');
      $('#ltTypeMot').classList.toggle('btn-primary', k === 'mot');
      $('#ltTypeMot').classList.toggle('btn-glass', k !== 'mot');
    }
    $('#ltTypeReq').addEventListener('click', function () { setKind('req'); });
    $('#ltTypeMot').addEventListener('click', function () { setKind('mot'); });
    setKind('req');
    $('#ltGen').addEventListener('click', function () {
      var f = {
        org: $('#ltOrg').value.trim(), dept: $('#ltDept').value.trim(),
        subject: $('#ltSubject').value.trim(), dates: $('#ltDates').value.trim(),
      };
      var text = ltKind === 'req' ? letterInternship(f, p) : letterMotivation(f, p);
      ltLast = text;
      var out = $('#ltOut');
      out.textContent = text; out.hidden = false;
      $('#ltCopy').disabled = false;
      $('#ltPrint').disabled = false;
    });
    $('#ltCopy').addEventListener('click', function () { if (ltLast) copyText(ltLast); });
    $('#ltPrint').addEventListener('click', function () {
      if (!ltLast) return;
      printHTML(letterDoc(tr('رسالة رسمية', 'Lettre officielle', 'Official letter'),
        ltLast.split('\n').map(function (l) { return '<p>' + esc(l || ' ') + '</p>'; }).join('')));
    });
  }

  function letterDoc(title, innerHtml) {
    return '<div class="letter-doc"><h2>' + esc(title) + '</h2>' + innerHtml + '</div>';
  }
  function letterInternship(f, p) {
    var today = new Date().toLocaleDateString(lang() === 'ar' ? 'ar-DZ' : (lang() === 'fr' ? 'fr-FR' : 'en-GB'));
    var org = f.org || tr('السيد مدير المؤسسة المستقبِلة', 'Monsieur le Directeur de l’organisme d’accueil', 'The Manager of the host organization');
    var who = (p.name || tr('الطالب(ة)', 'l’étudiant(e)', 'the student')) + (p.level ? ' (' + p.level + ')' : '') + (p.specialty ? ' — ' + p.specialty : '');
    if (lang() === 'fr') {
      return 'الجزائر، في ' + today + '\n\nÀ l’attention de Monsieur le Directeur\n' + org + (f.dept ? '\nService : ' + f.dept : '') + '\n\nObjet : Demande de stage' + (f.subject ? ' — ' + f.subject : '') + '\n\nMonsieur le Directeur,\n\n' +
        'J’ai l’honneur de solliciter un stage au sein de votre ' + (f.dept || 'service') + ', dans le cadre de ma formation à ' + (p.university || 'l’université') + (p.faculty ? ' (' + p.faculty + ')' : '') + '.' + (f.dates ? '\nLa période souhaitée est : ' + f.dates + '.' : '') + '\n\n' +
        'Je suis ' + who + '. Ce stage me permettra d’appliquer mes acquis théoriques et de découvrir vos méthodes de travail, en participant activement aux missions qui me seront confiées.\n\n' +
        'Dans l’attente de votre accord, veuillez agréer, Monsieur le Directeur, l’expression de ma haute considération.\n\n' + who;
    }
    if (lang() === 'en') {
      return 'Algeria, ' + today + '\n\nTo the Manager\n' + org + (f.dept ? '\nDepartment: ' + f.dept : '') + '\n\nSubject: Internship request' + (f.subject ? ' — ' + f.subject : '') + '\n\nDear Sir/Madam,\n\n' +
        'I would like to request an internship within your ' + (f.dept || 'department') + ', as part of my studies at ' + (p.university || 'the university') + (p.faculty ? ' (' + p.faculty + ')' : '') + '.' + (f.dates ? '\nPreferred period: ' + f.dates + '.' : '') + '\n\n' +
        'I am ' + who + '. This internship will allow me to apply my theoretical knowledge and learn your work methods by actively contributing to assigned tasks.\n\n' +
        'Thank you for your kind consideration.\n\nSincerely,\n' + who;
    }
    return 'الجزائر، في ' + today + '\n\nإلى السيد مدير المؤسسة\n' + org + (f.dept ? '\nالمصلحة: ' + f.dept : '') + '\n\nالموضوع: طلب تربص' + (f.subject ? ' — ' + f.subject : '') + '\n\nالسلام عليكم ورحمة الله وبركاته،\n\n' +
      'يشرفني أن أتقدم إلى سيادتكم بهذا الطلب قصد الاستفادة من تربص تطبيقي بمؤسستكم' + (f.dept ? ' بمصلحة ' + f.dept : '') + '، وذلك في إطار تكويني بـ' + (p.university || 'الجامعة') + (p.faculty ? ' (' + p.faculty + ')' : '') + '.' + (f.dates ? '\nالفترة المرغوبة: ' + f.dates + '.' : '') + '\n\n' +
      'أنا ' + who + '، وسيمكنني هذا التربص من تطبيق معارفي النظرية واكتشاف أساليب العمل لديكم عبر المشاركة الفعلية في المهام المسندة إليّ.\n\n' +
      'وفي انتظار ردكم الكريم، تقبلوا منا فائق عبارات التقدير والاحترام.\n\n' + who;
  }
  function letterMotivation(f, p) {
    var today = new Date().toLocaleDateString(lang() === 'ar' ? 'ar-DZ' : (lang() === 'fr' ? 'fr-FR' : 'en-GB'));
    var org = f.org || tr('السيد مدير الموارد البشرية', 'Monsieur le Responsable RH', 'The HR Manager');
    var who = (p.name || tr('الطالب(ة)', 'l’étudiant(e)', 'the student')) + (p.level ? ' (' + p.level + ')' : '') + (p.specialty ? ' — ' + p.specialty : '');
    var subj = f.subject || tr('التربص/المنصب', 'le stage/poste', 'the internship/role');
    if (lang() === 'fr') {
      return 'الجزائر، في ' + today + '\n\nÀ l’attention de\n' + org + (f.dept ? '\nService : ' + f.dept : '') + '\n\nObjet : Lettre de motivation — ' + subj + '\n\nMadame/Monsieur,\n\n' +
        'Étudiant(e) en ' + (p.specialty || 'formation universitaire') + ' à ' + (p.university || 'l’université') + ', je souhaite vivement rejoindre votre équipe pour le poste/stage : ' + subj + '.' + (f.dates ? ' Je suis disponible : ' + f.dates + '.' : '') + '\n\n' +
        'Ma formation m’a donné des bases solides et une réelle motivation à apprendre vos méthodes. Sérieux(se), rigoureux(se) et motivé(e), je saurai m’intégrer rapidement et contribuer efficacement.\n\n' +
        'Je serais honoré(e) de vous rencontrer pour vous en dire davantage. Dans l’attente, recevez mes salutations distinguées.\n\n' + who;
    }
    if (lang() === 'en') {
      return 'Algeria, ' + today + '\n\nTo\n' + org + (f.dept ? '\nDepartment: ' + f.dept : '') + '\n\nSubject: Motivation letter — ' + subj + '\n\nDear Sir/Madam,\n\n' +
        'A ' + (p.level || 'university') + ' student in ' + (p.specialty || 'my field') + ' at ' + (p.university || 'the university') + ', I am highly motivated to join your team for: ' + subj + '.' + (f.dates ? ' Availability: ' + f.dates + '.' : '') + '\n\n' +
        'My studies gave me solid foundations and a genuine drive to learn your methods. Serious, rigorous and motivated, I will integrate quickly and contribute effectively.\n\n' +
        'I would be honored to meet you in person. Thank you for your consideration.\n\nSincerely,\n' + who;
    }
    return 'الجزائر، في ' + today + '\n\nإلى السيد\n' + org + (f.dept ? '\nالمصلحة: ' + f.dept : '') + '\n\nالموضوع: رسالة تحفيزية — ' + subj + '\n\nالسلام عليكم ورحمة الله وبركاته،\n\n' +
      'أنا ' + who + ' بـ' + (p.university || 'الجامعة') + '، وأرغب بشدة في الانضمام إلى فريقكم بخصوص: ' + subj + '.' + (f.dates ? ' فترة توفري: ' + f.dates + '.' : '') + '\n\n' +
      'منحني تكويني أسساً متينة وحافزاً حقيقياً لتعلّم أساليب عملكم، وأنا متحمس ومنضبط وقادر على الاندماج السريع والمساهمة الفعالة.\n\n' +
      'يسعدني لقاؤكم لشرح دوافعي أكثر، وفي انتظار ذلك تقبلوا فائق عبارات التقدير.\n\n' + who;
  }

  /* ─────────────────── Branch 5: Thesis 1275 (BMC) ───────────────────── */
  var BMC_BLOCKS = [
    ['partners', tr('الشركاء الأساسيون', 'Partenaires clés', 'Key Partners')],
    ['activities', tr('الأنشطة الأساسية', 'Activités clés', 'Key Activities')],
    ['resources', tr('الموارد الأساسية', 'Ressources clés', 'Key Resources')],
    ['value', tr('عرض القيمة', 'Proposition de valeur', 'Value Proposition')],
    ['relationships', tr('العلاقات مع الزبائن', 'Relation client', 'Customer Relationships')],
    ['channels', tr('قنوات التوزيع', 'Canaux', 'Channels')],
    ['segments', tr('شرائح الزبائن', 'Segments de clientèle', 'Customer Segments')],
    ['costs', tr('هيكل التكاليف', 'Structure des coûts', 'Cost Structure')],
    ['revenues', tr('مصادر الإيرادات', 'Sources de revenus', 'Revenue Streams')],
  ];
  var CHECK1275 = [
    tr('فكرة مشروع مبتكرة قابلة للتجسيد', 'Idée de projet innovante et réalisable', 'An innovative, feasible project idea'),
    tr('مشكلة حقيقية موثّقة من الميدان', 'Problème réel documenté sur le terrain', 'A real problem documented in the field'),
    tr('دراسة سوق أولية ولو تقديرية', 'Étude de marché préliminaire', 'Preliminary market study'),
    tr('نموذج أولي / خدمة قابلة للاختبار (MVP)', 'Prototype / service testable (MVP)', 'Prototype / testable service (MVP)'),
    tr('فريق متعدد التخصصات أو مرافقة حاضنة', 'Équipe pluridisciplinaire ou accompagnement incubateur', 'Multidisciplinary team or incubator support'),
    tr('حماية الملكية الفكرية (INAPI عند الحاجة)', 'Protection de la propriété intellectuelle (INAPI si besoin)', 'IP protection (INAPI when needed)'),
    tr('نموذج عمل مملوء (BMC) وخطة مبسطة', 'Canvas BMC rempli et plan simplifié', 'Filled BMC canvas & simple plan'),
    tr('مسار تمويل واضح (برامج دعم/تمويل ذاتي)', 'Parcours de financement clair (dispositifs/fonds propres)', 'Clear funding path (support schemes/self-funding)'),
  ];
  var juryState = { qs: [], idx: 0, answers: [], timer: null, left: 120 };

  function renderThesis() {
    var root = $('#thesisRoot');
    var doneCount = CHECK1275.filter(function (_, i) { return state.checklist1275[i]; }).length;
    var pct = Math.round(doneCount / CHECK1275.length * 100);
    root.innerHTML =
      '<div class="page-head"><h1>' + esc(tr('مذكرة التخرج — مشروع 1275', 'Mémoire — Projet 1275', 'Graduation thesis — 1275 startup')) + '</h1>' +
      '<p>' + esc(tr('مشروع مؤسسة ناشئة وفق القرار الوزاري 1275: لوحة نموذج عمل تفاعلية، قائمة تحقق، مدقق مشكلة/فرضية، ومحاكي لجنة مناقشة.', 'Projet de startup (décret 1275) : canvas interactif, checklist, validateur problème/hypothèse et jury simulé.', 'Startup project under decree 1275: interactive BMC canvas, checklist, problem/hypothesis validator and mock jury.')) + '</p></div>' +

      '<div class="card"><h3>' + esc(tr('قائمة تحقق المرسوم 1275', 'Checklist décret 1275', 'Decree 1275 checklist')) + '</h3>' +
      '<div class="bar" style="margin:8px 0 12px"><i style="width:' + pct + '%"></i></div>' +
      '<p class="dim small">' + doneCount + '/' + CHECK1275.length + ' — ' + pct + '%</p>' +
      CHECK1275.map(function (c, i) {
        return '<label class="check-row"><input type="checkbox" data-chk1275="' + i + '"' + (state.checklist1275[i] ? ' checked' : '') + '><span>' + esc(c) + '</span></label>';
      }).join('') + '</div>' +

      '<div class="card"><div class="row gap" style="justify-content:space-between"><h3 style="margin:0">' +
      esc(tr('نموذج العمل التجاري BMC — 9 كتل', 'Business Model Canvas — 9 blocs', 'Business Model Canvas — 9 blocks')) + '</h3>' +
      '<button type="button" class="btn btn-primary" id="bmcToDeck">' + esc(tr('تصدير إلى مُعرِض', 'Exporter vers Présentateur', 'Export to Presenter')) + '</button></div>' +
      '<div class="bmc-grid mt">' +
      BMC_BLOCKS.map(function (b) {
        return '<div class="card bmc-block" style="margin:0"><h4>' + esc(b[1]) + '</h4>' +
          '<textarea class="glass-input" data-bmc="' + b[0] + '" placeholder="' + esc(tr('اكتب هنا…', 'Écris ici…', 'Write here…')) + '">' + esc(state.bmc[b[0]] || '') + '</textarea></div>';
      }).join('') +
      '</div></div>' +

      '<div class="card"><h3>' + esc(tr('مدقق المشكلة والفرضية', 'Validateur problème & hypothèse', 'Problem & hypothesis validator')) + '</h3>' +
      '<div class="form-grid">' +
      '<label><span>' + esc(tr('بيان المشكلة', 'Énoncé du problème', 'Problem statement')) + '</span><textarea id="valProblem" class="glass-input"></textarea></label>' +
      '<label><span>' + esc(tr('المستخدم المستهدف', 'Utilisateur cible', 'Target user')) + '</span><input id="valUser" class="glass-input"></label>' +
      '<label><span>' + esc(tr('أدلة ميدانية (استبيان/مقابلات/أرقام)', 'Preuves terrain (enquête/entretiens/chiffres)', 'Field evidence (survey/interviews/numbers)')) + '</span><textarea id="valEvidence" class="glass-input"></textarea></label>' +
      '<label><span>' + esc(tr('الفرضية', 'Hypothèse', 'Hypothesis')) + '</span><textarea id="valHypo" class="glass-input"></textarea></label>' +
      '</div>' +
      '<button type="button" class="btn btn-primary" id="valGo">' + esc(tr('تحقق', 'Valider', 'Validate')) + '</button>' +
      '<div id="valOut" class="mt"></div></div>' +

      '<div class="card"><h3>' + esc(tr('محاكي لجنة المناقشة', 'Simulateur de jury', 'Defense jury simulator')) + '</h3>' +
      '<div class="form-grid">' +
      '<label><span>' + esc(tr('اسم المشروع', 'Nom du projet', 'Project name')) + '</span><input id="juryName" class="glass-input"></label>' +
      '<label><span>' + esc(tr('السوق المستهدف', 'Marché cible', 'Target market')) + '</span><input id="juryMarket" class="glass-input"></label>' +
      '<label><span>' + esc(tr('المشكلة', 'Problème', 'Problem')) + '</span><textarea id="juryProblem" class="glass-input"></textarea></label>' +
      '<label><span>' + esc(tr('الحل المقترح', 'Solution proposée', 'Proposed solution')) + '</span><textarea id="jurySol" class="glass-input"></textarea></label>' +
      '</div>' +
      '<div class="row gap"><button type="button" class="btn btn-primary" id="juryGen">' + esc(tr('توليد أسئلة اللجنة', 'Générer les questions du jury', 'Generate jury questions')) + '</button>' +
      '<button type="button" class="btn btn-glass" id="juryAi">' + esc(tr('أسئلة بالذكاء الاصطناعي', 'Questions par IA', 'AI questions')) + '</button></div>' +
      '<div id="juryOut" class="mt"></div></div>';

    $$('#thesisRoot [data-chk1275]').forEach(function (cb) {
      cb.addEventListener('change', function () {
        state.checklist1275[cb.getAttribute('data-chk1275')] = cb.checked;
        saveState(); renderThesis();
      });
    });
    $$('#thesisRoot [data-bmc]').forEach(function (ta) {
      ta.addEventListener('input', function () {
        state.bmc[ta.getAttribute('data-bmc')] = ta.value;
        saveState();
      });
    });
    $('#bmcToDeck').addEventListener('click', function () {
      var slides = BMC_BLOCKS.map(function (b) {
        return { type: 'text', title: b[1], body: state.bmc[b[0]] || '' };
      });
      var deck = { id: uid('deck'), name: tr('نموذج BMC — مشروع 1275', 'Canvas BMC — Projet 1275', 'BMC Canvas — 1275 Project'), slides: slides };
      state.decks.push(deck);
      state.activeDeckId = deck.id;
      saveState();
      location.hash = '#presenter';
      toast(tr('صُدّرت اللوحة إلى مُعرِض ✓', 'Canvas exporté vers Présentateur ✓', 'Canvas exported to Presenter ✓'), 'ok');
    });

    $('#valGo').addEventListener('click', function () {
      var P = $('#valProblem').value.trim(), U = $('#valUser').value.trim();
      var E = $('#valEvidence').value.trim(), H = $('#valHypo').value.trim();
      var checks = [
        { ok: P.length >= 30, lbl: tr('المشكلة موصوفة بوضوح (30 حرفاً على الأقل)', 'Problème clairement décrit (30+ caractères)', 'Problem clearly described (30+ chars)'), tip: tr('أضف تفاصيل الألم: متى يحدث وبأي كلفة؟', 'Ajoute le détail de la douleur : quand et à quel coût ?', 'Add pain details: when does it happen and at what cost?') },
        { ok: U.length >= 8, lbl: tr('المستخدم المستهدف محدد', 'Utilisateur cible défini', 'Target user defined'), tip: tr('صف المستخدم: عمر/مهنة/سياق الاستعمال.', 'Décris l’utilisateur : âge, métier, contexte.', 'Describe the user: age, job, usage context.') },
        { ok: /(\d|%|استبيان|مقابلة|دراسة|enquête|entretien|étude|survey|interview|study)/i.test(E), lbl: tr('توجد أدلة ميدانية او أرقام', 'Preuves terrain ou chiffres présents', 'Field evidence or numbers present'), tip: tr('أجرِ 5 مقابلات على الأقل أو استبياناً قصيراً واذكر الأرقام.', 'Mène au moins 5 entretiens ou un court sondage avec chiffres.', 'Run at least 5 interviews or a short survey with numbers.') },
        { ok: /(يقلل|يرفع|يحسن|يزيد|ينقص|يختصر|%|\d|réduit|augmente|améliore|baisse|réduit|reduces|increases|improves|lowers)/i.test(H), lbl: tr('الفرضية قابلة للقياس', 'Hypothèse mesurable', 'Hypothesis is measurable'), tip: tr('اكتب الفرضية بصيغة قابلة للقياس: «يقلل كذا بنسبة كذا».', 'Formule-la en mesurable : « réduit X de Y% ».', 'Write it measurably: "reduces X by Y%".') },
        { ok: H.length >= 20, lbl: tr('الفرضية مفصلة بما يكفي للاختبار', 'Hypothèse assez détaillée pour être testée', 'Hypothesis detailed enough to test'), tip: tr('فصّل: من؟ ماذا؟ كيف سنقيس النجاح؟', 'Précise : qui ? quoi ? comment mesurer le succès ?', 'Detail: who? what? how will success be measured?') },
      ];
      var score = checks.filter(function (c) { return c.ok; }).length;
      var out = $('#valOut');
      out.innerHTML = '<div class="stat" style="margin-bottom:10px"><div class="num">' + score + '/5</div><div class="lbl">' +
        esc(score >= 4 ? tr('أساس متين — جاهز للتحقق الميداني', 'Base solide — prêt pour le terrain', 'Solid base — ready for field testing')
          : score >= 3 ? tr('متوسط — عالج النقاط بالأسفل', 'Moyen — corrige les points ci-dessous', 'Average — fix the points below')
          : tr('يحتاج إعادة صياغة', 'À reformuler', 'Needs rework')) + '</div></div>' +
        checks.map(function (c) {
          return '<div class="check-row"><span class="pill ' + (c.ok ? 'ok' : 'bad') + '">' + (c.ok ? '✓' : '✕') + '</span><span><strong>' + esc(c.lbl) + '</strong>' +
            (c.ok ? '' : '<br><span class="dim small">' + esc(c.tip) + '</span>') + '</span></div>';
        }).join('');
    });

    function juryOffline() {
      var name = $('#juryName').value.trim() || tr('مشروعكم', 'votre projet', 'your project');
      var prob = $('#juryProblem').value.trim() || tr('المشكلة المطروحة', 'le problème posé', 'the stated problem');
      var sol = $('#jurySol').value.trim() || tr('الحل المقترح', 'la solution proposée', 'the proposed solution');
      var mkt = $('#juryMarket').value.trim() || tr('السوق المستهدف', 'le marché cible', 'the target market');
      return [
        tr('ما المشكلة التي يحلها «', 'Quel problème «') + name + tr('»؟ ومن يعاني منها فعلاً بالأرقام؟', ' » résout-il, et qui en souffre concrètement (chiffres) ?', '" solves, and who suffers from it concretely (numbers)?') + '\n[' + prob + ']',
        tr('كيف تحققتم ميدانياً من وجود هذا الطلب؟ ما أدلتكم؟', 'Comment avez-vous validé ce besoin sur le terrain ? Quelles preuves ?', 'How did you validate this need in the field? What evidence?') + '\n[' + prob + ']',
        tr('ما القيمة الفريدة لحلكم مقارنة بالمنافسين الحاليين؟', 'Quelle est votre valeur unique face aux concurrents ?', 'What is your unique value vs current competitors?') + '\n[' + sol + ']',
        tr('كيف سيحقق المشروع إيراداته الأولى، ومتى تصلون لنقطة التعادل؟', 'Comment générerez-vous vos premiers revenus et quand atteindrez-vous le seuil ?', 'How will you earn your first revenues, and when do you break even?'),
        tr('ما الخطر الأكبر (تقني/تجاري/تنظيمي) وكيف ستعالجونه؟', 'Quel est le plus grand risque (technique/commercial/réglementaire) ?', 'What is the biggest risk (technical/business/regulatory) and how will you handle it?'),
        tr('كيف ستكبرون داخل «', 'Comment allez-vous croître dans «', 'How will you grow within "') + mkt + tr('» بعد الإطلاق الأول؟', ' » après le lancement ?', '" after launch?'),
        tr('ما مؤشرات قياس النجاح (KPIs) خلال الأشهر الستة الأولى؟', 'Quels KPIs viserez-vous sur les 6 premiers mois ?', 'What KPIs will you target in the first 6 months?'),
        tr('لماذا هذا الفريق تحديداً هو الأنسب للتنفيذ؟', 'Pourquoi cette équipe précisément est la mieux placée pour exécuter ?', 'Why is this exact team the right one to execute?'),
      ];
    }
    function startJuryPractice(qs) {
      juryState = { qs: qs, idx: 0, answers: [], timer: null, left: 120 };
      showJuryQuestion();
    }
    function fmtTime(s) { var m = Math.floor(s / 60), ss = s % 60; return (m < 10 ? '0' : '') + m + ':' + (ss < 10 ? '0' : '') + ss; }
    function showJuryQuestion() {
      var out = $('#juryOut');
      if (juryState.timer) { clearInterval(juryState.timer); juryState.timer = null; }
      if (juryState.idx >= juryState.qs.length) {
        out.innerHTML = '<h4>' + esc(tr('مراجعة إجاباتك', 'Revue de vos réponses', 'Review your answers')) + '</h4>' +
          juryState.qs.map(function (q, i) {
            return '<div class="card" style="margin-bottom:10px"><p style="margin:0 0 4px"><strong>Q' + (i + 1) + '.</strong> ' + esc(q) + '</p>' +
              '<p class="dim" style="margin:0">' + esc(juryState.answers[i] || tr('(بدون إجابة)', '(sans réponse)', '(no answer)')) + '</p></div>';
          }).join('') +
          '<button type="button" class="btn btn-primary" id="juryRestart">' + esc(tr('إعادة المحاكاة', 'Relancer', 'Restart')) + '</button>';
        var rb = document.getElementById('juryRestart');
        if (rb) rb.addEventListener('click', function () { startJuryPractice(juryState.qs); });
        return;
      }
      juryState.left = 120;
      out.innerHTML =
        '<div class="row gap" style="justify-content:space-between"><span class="pill">' + esc(tr('سؤال اللجنة', 'Question du jury', 'Jury question')) + ' ' + (juryState.idx + 1) + '/' + juryState.qs.length + '</span>' +
        '<span class="pill warn" id="juryTimer">02:00</span></div>' +
        '<p style="font-weight:800;font-size:1.02rem">' + esc(juryState.qs[juryState.idx]) + '</p>' +
        '<label><span>' + esc(tr('إجابتك (تمرّن بصوت عالٍ إن أمكن)', 'Ta réponse (entraîne-toi à voix haute si possible)', 'Your answer (practice out loud if possible)')) + '</span>' +
        '<textarea id="juryAnswer" class="glass-input" style="min-height:100px"></textarea></label>' +
        '<div class="row gap mt"><button type="button" class="btn btn-primary" id="juryNext">' +
        esc(juryState.idx + 1 >= juryState.qs.length ? tr('إنهاء ومراجعة', 'Terminer et revoir', 'Finish & review') : tr('السؤال التالي', 'Question suivante', 'Next question')) + '</button></div>';
      juryState.timer = setInterval(function () {
        juryState.left--;
        var el = document.getElementById('juryTimer');
        if (el) el.textContent = fmtTime(Math.max(0, juryState.left));
        if (juryState.left <= 0) { clearInterval(juryState.timer); juryState.timer = null; advanceJury(); }
      }, 1000);
      document.getElementById('juryNext').addEventListener('click', advanceJury);
    }
    function advanceJury() {
      var ta = document.getElementById('juryAnswer');
      juryState.answers[juryState.idx] = ta ? ta.value.trim() : '';
      juryState.idx++;
      showJuryQuestion();
    }
    $('#juryGen').addEventListener('click', function () { startJuryPractice(juryOffline()); });
    $('#juryAi').addEventListener('click', function () {
      var out = $('#juryOut');
      var name = $('#juryName').value.trim(), prob = $('#juryProblem').value.trim();
      var sol = $('#jurySol').value.trim(), mkt = $('#juryMarket').value.trim();
      out.innerHTML = '<p class="dim">' + esc(tr('جارٍ توليد أسئلة اللجنة بالذكاء الاصطناعي…', 'Génération des questions du jury par IA…', 'Generating jury questions with AI…')) + '</p>';
      generateFlow(out, '',
        function () {
          return window.RafiqAI.chat('أنت لجنة مناقشة جامعية صارمة. أنشئ 8 أسئلة مناقشة ذكية لمشروع «' + name + '» يحل مشكلة: ' + prob + '، بحل مقترح: ' + sol + '، في سوق: ' + mkt + '. أعد JSON فقط: ["سؤال1","سؤال2",...] واكتب بـ' + langName() + '.');
        },
        function () { return juryOffline().join('\n'); })
        .then(function () {
          var arr = extractJsonArray(out.textContent);
          if (arr && arr.length && typeof arr[0] === 'string') startJuryPractice(arr.slice(0, 10));
          else startJuryPractice(juryOffline());
        });
    });
  }

  /* ─────────────────── Branch 6: Presenter ───────────────────────────── */
  var PALETTE = ['#6366f1', '#f97316', '#06b6d4', '#ec4899', '#22c55e', '#eab308', '#8b5cf6', '#14b8a6'];
  var presState = { slideIdx: 0, deckId: null, showIdx: 0, zoom: 100 };

  function activeDeck() {
    return state.decks.find(function (d) { return d.id === presState.deckId; }) ||
      state.decks.find(function (d) { return d.id === state.activeDeckId; }) || state.decks[0] || null;
  }
  function createDeckFromText(name, text) {
    var slides = textToSlides(text.toString());
    var deck = { id: uid('deck'), name: name, slides: slides.length ? slides : [{ type: 'text', title: name, body: '' }] };
    state.decks.push(deck);
    state.activeDeckId = deck.id;
    saveState();
    return deck;
  }
  function textToSlides(text) {
    var t = String(text || '').trim();
    if (!t) return [];
    var blocks = t.split(/\n(?=#{1,3}\s)/);
    if (blocks.length === 1) blocks = t.split(/\n{2,}/).filter(Boolean);
    var slides = [];
    blocks.slice(0, 14).forEach(function (b, i) {
      var lines = b.split('\n').map(function (l) { return l.trim(); }).filter(Boolean);
      if (!lines.length) return;
      var title = lines[0].replace(/^#{1,3}\s*/, '').replace(/^\d+[)\.\-]\s*/, '').slice(0, 90);
      var body = lines.slice(1).join('\n');
      if (!body && lines.length > 1) body = lines.slice(1).join('\n');
      if (!body) body = lines.join('\n');
      slides.push({ type: 'text', title: title || (tr('شريحة ', 'Diapo ', 'Slide ') + (i + 1)), body: body === title ? '' : body });
    });
    return slides;
  }
  function parseChartData(str) {
    return String(str || '').split(/\n|;/).map(function (l) {
      var idx = l.lastIndexOf(':');
      if (idx < 0) idx = l.lastIndexOf('=');
      if (idx < 0) return null;
      var label = l.slice(0, idx).trim();
      var val = num(l.slice(idx + 1).trim(), NaN);
      if (!label || isNaN(val)) return null;
      return { label: label, value: Math.max(0, val) };
    }).filter(Boolean);
  }
  function chartSvg(kind, data) {
    var W = 640, H = 380, pad = 46;
    if (!data.length) return '<svg viewBox="0 0 ' + W + ' ' + H + '" style="width:100%;height:auto"><text x="50%" y="50%" text-anchor="middle" fill="currentColor" opacity=".6">—</text></svg>';
    var max = Math.max.apply(null, data.map(function (d) { return d.value; })) || 1;
    var s = '';
    if (kind === 'pie') {
      var total = data.reduce(function (a, d) { return a + d.value; }, 0) || 1;
      var cx = W / 2, cy = H / 2, r = Math.min(W, H) * 0.38;
      var ang = -90;
      data.forEach(function (d, i) {
        var sweep = d.value / total * 360;
        var a0 = ang * Math.PI / 180, a1 = (ang + sweep) * Math.PI / 180;
        var x0 = cx + r * Math.cos(a0), y0 = cy + r * Math.sin(a0);
        var x1 = cx + r * Math.cos(a1), y1 = cy + r * Math.sin(a1);
        var large = sweep > 180 ? 1 : 0;
        s += '<path d="M' + cx + ',' + cy + ' L' + x0.toFixed(1) + ',' + y0.toFixed(1) + ' A' + r + ',' + r + ' 0 ' + large + ' 1 ' + x1.toFixed(1) + ',' + y1.toFixed(1) + ' Z" fill="' + PALETTE[i % PALETTE.length] + '"/>';
        var mid = (ang + sweep / 2) * Math.PI / 180;
        var lx = cx + (r + 22) * Math.cos(mid), ly = cy + (r + 22) * Math.sin(mid);
        s += '<text x="' + lx.toFixed(0) + '" y="' + ly.toFixed(0) + '" font-size="15" text-anchor="middle" fill="currentColor">' + esc(d.label) + ' ' + Math.round(d.value / total * 100) + '%</text>';
        ang += sweep;
      });
    } else if (kind === 'line') {
      var iw = W - pad * 2, ih = H - pad * 2;
      var pts = data.map(function (d, i) {
        var x = pad + (data.length === 1 ? iw / 2 : iw * i / (data.length - 1));
        var y = pad + ih - (d.value / max) * ih;
        return { x: x, y: y, d: d };
      });
      s += '<polyline fill="none" stroke="#6366f1" stroke-width="3" points="' + pts.map(function (p) { return p.x.toFixed(1) + ',' + p.y.toFixed(1); }).join(' ') + '"/>';
      pts.forEach(function (p, i) {
        s += '<circle cx="' + p.x + '" cy="' + p.y + '" r="5" fill="' + PALETTE[i % PALETTE.length] + '"/>' +
          '<text x="' + p.x + '" y="' + (p.y - 10) + '" font-size="14" text-anchor="middle" fill="currentColor">' + esc(p.d.value) + '</text>' +
          '<text x="' + p.x + '" y="' + (pad + ih + 22) + '" font-size="14" text-anchor="middle" fill="currentColor">' + esc(p.d.label) + '</text>';
      });
    } else { // bar
      var bw = (W - pad * 2) / data.length;
      data.forEach(function (d, i) {
        var h = (d.value / max) * (H - pad * 2);
        var x = pad + i * bw + bw * 0.18, w = bw * 0.64, y = H - pad - h;
        s += '<rect x="' + x.toFixed(1) + '" y="' + y.toFixed(1) + '" width="' + w.toFixed(1) + '" height="' + h.toFixed(1) + '" rx="6" fill="' + PALETTE[i % PALETTE.length] + '"/>' +
          '<text x="' + (x + w / 2) + '" y="' + (y - 8) + '" font-size="14" text-anchor="middle" fill="currentColor">' + esc(d.value) + '</text>' +
          '<text x="' + (x + w / 2) + '" y="' + (H - pad + 22) + '" font-size="14" text-anchor="middle" fill="currentColor">' + esc(d.label) + '</text>';
      });
    }
    return '<svg viewBox="0 0 ' + W + ' ' + H + '" style="width:100%;height:auto" role="img">' + s + '</svg>';
  }
  function slideInner(slide) {
    var h = '<h2>' + esc(slide.title || '') + '</h2>';
    if (slide.type === 'table' && slide.table) {
      var t = slide.table;
      h += '<table><thead><tr>' + (t.headers || []).map(function (x) { return '<th>' + esc(x) + '</th>'; }).join('') + '</tr></thead><tbody>' +
        (t.rows || []).map(function (r) { return '<tr>' + r.map(function (c) { return '<td>' + esc(c) + '</td>'; }).join('') + '</tr>'; }).join('') + '</tbody></table>';
    } else if (slide.type === 'chart' && slide.chart) {
      h += chartSvg(slide.chart.kind || 'bar', parseChartData(slide.chart.data || ''));
      if (slide.body) h += '<div class="sbody">' + esc(slide.body) + '</div>';
    } else {
      h += '<div class="sbody">' + esc(slide.body || '') + '</div>';
    }
    return h;
  }
  function slideHTML(slide, zoomPct) {
    var fs = zoomPct ? 'font-size:' + (16 * zoomPct / 100) + 'px;' : '';
    return '<div class="slide-render" style="' + fs + '">' + slideInner(slide) + '</div>';
  }

  function renderPresenter() {
    var root = $('#presenterRoot');
    if (!root) return;
    var deck = activeDeck();
    if (deck) presState.deckId = deck.id;
    var decksHtml = state.decks.map(function (d) {
      return '<div class="deck-item' + (deck && d.id === deck.id ? ' active' : '') + '" data-deck="' + d.id + '">' +
        '<span class="grow">' + esc(d.name) + ' <span class="dim small">(' + d.slides.length + ')</span></span>' +
        '<button type="button" class="icon-btn small" data-deck-del="' + d.id + '" aria-label="×">✕</button></div>';
    }).join('');

    var editorHtml = '';
    if (deck) {
      if (presState.slideIdx >= deck.slides.length) presState.slideIdx = Math.max(0, deck.slides.length - 1);
      var slide = deck.slides[presState.slideIdx];
      var listHtml = deck.slides.map(function (s, i) {
        return '<div class="slide-item' + (i === presState.slideIdx ? ' active' : '') + '" data-slide="' + i + '">' +
          '<span class="dim">' + (i + 1) + '.</span><span class="grow">' + esc(s.title || tr('(بدون عنوان)', '(sans titre)', '(untitled)')) + '</span>' +
          '<span class="pill">' + esc(s.type) + '</span></div>';
      }).join('');

      var fields = '<label><span>' + esc(tr('عنوان الشريحة', 'Titre de la diapo', 'Slide title')) + '</span><input class="glass-input" id="slTitle" value="' + esc(slide.title || '') + '"></label>';
      if (slide.type === 'table') {
        if (!slide.table) slide.table = { headers: ['A', 'B'], rows: [['', '']] };
        fields += '<div id="slTableBox"></div>' +
          '<div class="row gap mt"><button type="button" class="btn btn-glass" id="slAddRow">+ ' + esc(tr('صف', 'Ligne', 'Row')) + '</button>' +
          '<button type="button" class="btn btn-glass" id="slAddCol">+ ' + esc(tr('عمود', 'Colonne', 'Column')) + '</button></div>';
      } else if (slide.type === 'chart') {
        if (!slide.chart) slide.chart = { kind: 'bar', data: '' };
        fields += '<label><span>' + esc(tr('نوع الرسم', 'Type de graphique', 'Chart type')) + '</span>' +
          '<select id="slChartKind" class="glass-input">' +
          ['bar', 'pie', 'line'].map(function (k) {
            return '<option value="' + k + '"' + (slide.chart.kind === k ? ' selected' : '') + '>' + esc(tr({ bar: 'أعمدة', pie: 'دائري', line: 'خطي' }[k], { bar: 'Barres', pie: 'Secteurs', line: 'Courbe' }[k], { bar: 'Bar', pie: 'Pie', line: 'Line' }[k])) + '</option>';
          }).join('') + '</select></label>' +
          '<label><span>' + esc(tr('البيانات (سطر: العنوان:القيمة)', 'Données (ligne : étiquette:valeur)', 'Data (one per line: label:value)')) + '</span>' +
          '<textarea id="slChartData" class="glass-input" dir="ltr" placeholder="2022: 40&#10;2023: 65&#10;2024: 80">' + esc(slide.chart.data || '') + '</textarea></label>' +
          '<label><span>' + esc(tr('نص الشرح (اختياري)', 'Texte d’appui (optionnel)', 'Caption text (optional)')) + '</span><textarea id="slBody" class="glass-input">' + esc(slide.body || '') + '</textarea></label>';
      } else {
        fields += '<label><span>' + esc(tr('المحتوى', 'Contenu', 'Body')) + '</span><textarea id="slBody" class="glass-input" style="min-height:160px">' + esc(slide.body || '') + '</textarea></label>';
      }

      editorHtml =
        '<div class="card"><h3>' + esc(tr('تحرير الشريحة', 'Édition de la diapo', 'Slide editor')) + '</h3>' +
        '<label><span>' + esc(tr('نوع الشريحة', 'Type', 'Slide type')) + '</span>' +
        '<select id="slType" class="glass-input">' +
        ['text', 'table', 'chart'].map(function (t) {
          var lbl = t === 'text' ? tr('نصية', 'Texte', 'Text') : (t === 'table' ? tr('جدول', 'Tableau', 'Table') : tr('رسم بياني', 'Graphique', 'Chart'));
          return '<option value="' + t + '"' + (slide.type === t ? ' selected' : '') + '>' + lbl + '</option>';
        }).join('') + '</select></label>' +
        fields +
        '<div class="row gap mt">' +
        '<button type="button" class="btn btn-glass" id="slUp">↑</button>' +
        '<button type="button" class="btn btn-glass" id="slDown">↓</button>' +
        '<button type="button" class="btn btn-glass" id="slDup">' + esc(tr('تكرار', 'Dupliquer', 'Duplicate')) + '</button>' +
        '<button type="button" class="btn btn-danger" id="slDel">' + esc(tr('حذف', 'Supprimer', 'Delete')) + '</button>' +
        '</div>' +
        '<h4>' + esc(tr('معاينة مباشرة', 'Aperçu en direct', 'Live preview')) + '</h4>' +
        '<div id="slPreview">' + slideHTML(slide) + '</div>' +
        '</div>' +
        '<div class="card"><h3>' + esc(tr('شرائح العرض', 'Diapositives', 'Slides')) + '</h3>' + listHtml +
        '<div class="row gap mt">' +
        '<button type="button" class="btn btn-glass" id="slAddText">+ ' + esc(tr('نصية', 'Texte', 'Text')) + '</button>' +
        '<button type="button" class="btn btn-glass" id="slAddTable">+ ' + esc(tr('جدول', 'Tableau', 'Table')) + '</button>' +
        '<button type="button" class="btn btn-glass" id="slAddChart">+ ' + esc(tr('رسم', 'Graphique', 'Chart')) + '</button>' +
        '</div>' +
        '<div class="row gap mt">' +
        '<button type="button" class="btn btn-primary" id="deckShow">' + esc(tr('عرض كامل الشاشة', 'Plein écran', 'Fullscreen show')) + '</button>' +
        '<button type="button" class="btn btn-glass" id="deckHtml">' + esc(tr('تحميل HTML مستقل', 'Télécharger HTML', 'Download standalone HTML')) + '</button>' +
        '<button type="button" class="btn btn-glass" id="deckPrint">' + esc(tr('طباعة / PDF', 'Imprimer / PDF', 'Print / PDF')) + '</button>' +
        '</div></div>';
    }

    root.innerHTML =
      '<div class="page-head"><h1>' + esc(tr('مُعرِض — محرر الشرائح والجداول والرسوم', 'Présentateur — diapos, tableaux & graphiques', 'Presenter — slides, tables & charts editor')) + '</h1>' +
      '<p>' + esc(tr('أنشئ، أعد الترتيب وحرّر عروضاً متعددة الشرائح مع جداول ورسوم SVG، عرض كامل الشاشة مع تكبير الخط، تحميل HTML مستقل وطباعة A4 نظيفة.', 'Crée, réordonne et édite des présentations avec tableaux et graphiques SVG, plein écran avec zoom, HTML autonome et impression A4 propre.', 'Create, reorder and edit multi-slide decks with tables & SVG charts, fullscreen show with font zoom, standalone HTML download and clean A4 print.')) + '</p></div>' +

      '<div class="card"><h3>' + esc(tr('مولّد عرض بالذكاء الاصطناعي', 'Générateur de présentation IA', 'AI deck generator')) + '</h3>' +
      '<div class="form-grid" style="margin-bottom:8px">' +
      '<label><span>' + esc(tr('موضوع العرض', 'Sujet de la présentation', 'Deck topic')) + '</span><input id="aiDeckTopic" class="glass-input"></label>' +
      '<label><span>' + esc(tr('الجمهور', 'Public', 'Audience')) + '</span><input id="aiDeckAud" class="glass-input" placeholder="' + esc(tr('لجنة مناقشة / زبائن…', 'Jury / clients…', 'Defense jury / clients…')) + '"></label>' +
      '</div>' +
      '<div class="row gap"><button type="button" class="btn btn-primary" id="aiDeckGo">' + esc(tr('توليد العرض', 'Générer la présentation', 'Generate deck')) + '</button>' +
      '<button type="button" class="btn btn-glass" id="aiDeckOff">' + esc(tr('مخطط أوفلاين', 'Plan hors-ligne', 'Offline outline')) + '</button></div>' +
      '<pre class="output mt" id="aiDeckOut" hidden></pre></div>' +

      '<div class="grid2" style="align-items:start">' +
      '<div class="card"><div class="row gap" style="justify-content:space-between"><h3 style="margin:0">' + esc(tr('عروضي', 'Mes présentations', 'My decks')) + '</h3>' +
      '<button type="button" class="btn btn-primary" id="deckNew">+ ' + esc(tr('عرض جديد', 'Nouvelle présentation', 'New deck')) + '</button></div>' +
      '<div class="deck-list mt">' + (decksHtml || '<p class="dim">' + esc(tr('لا عروض بعد — أنشئ أول عرض أو ولّده بالذكاء الاصطناعي.', 'Aucune présentation — crée la première ou génère-la par IA.', 'No decks yet — create the first or generate one with AI.')) + '</p>') + '</div>' +
      (deck ? '<label class="mt"><span>' + esc(tr('اسم العرض', 'Nom de la présentation', 'Deck name')) + '</span><input id="deckName" class="glass-input" value="' + esc(deck.name) + '"></label>' : '') +
      '</div>' +
      '<div>' + editorHtml + '</div>' +
      '</div>';

    // ── bindings ──
    $$('#presenterRoot [data-deck]').forEach(function (el) {
      el.addEventListener('click', function (ev) {
        if (ev.target.closest('[data-deck-del]')) return;
        presState.deckId = el.getAttribute('data-deck');
        state.activeDeckId = presState.deckId;
        presState.slideIdx = 0;
        saveState(); renderPresenter();
      });
    });
    $$('#presenterRoot [data-deck-del]').forEach(function (b) {
      b.addEventListener('click', function () {
        var id = b.getAttribute('data-deck-del');
        state.decks = state.decks.filter(function (d) { return d.id !== id; });
        if (state.activeDeckId === id) state.activeDeckId = state.decks[0] ? state.decks[0].id : null;
        if (presState.deckId === id) presState.deckId = null;
        saveState(); renderPresenter();
      });
    });
    var newBtn = $('#deckNew');
    if (newBtn) newBtn.addEventListener('click', function () {
      var d = createDeckFromText(tr('عرض بدون عنوان', 'Présentation sans titre', 'Untitled deck'), '');
      d.slides = [{ type: 'text', title: tr('عنوان العرض', 'Titre de la présentation', 'Presentation title'), body: '' }];
      saveState();
      presState.deckId = d.id; presState.slideIdx = 0;
      renderPresenter();
    });
    var nameInp = $('#deckName');
    if (nameInp && deck) nameInp.addEventListener('input', function () { deck.name = nameInp.value; saveState(); });

    function offlineOutline(topic, aud) {
      var T = topic || tr('موضوع العرض', 'le sujet', 'the topic');
      var A = aud || tr('الجمهور', 'le public', 'the audience');
      var secs = [
        [tr('مقدمة: لماذا هذا الموضوع؟', 'Introduction : pourquoi ce sujet ?', 'Introduction: why this topic?'), T],
        [tr('المشكلة والسياق', 'Problème et contexte', 'Problem & context'), tr('ألم حقيقي يعاني منه الجمهور المستهدف.', 'Une douleur réelle du public cible.', 'A real pain suffered by the target audience.')],
        [tr('الحل المقترح', 'La solution proposée', 'The proposed solution'), tr('حل عملي قابل للتطبيق والقياس.', 'Solution pratique, applicable et mesurable.', 'A practical, applicable, measurable solution.')],
        [tr('السوق والفرصة', 'Marché et opportunité', 'Market & opportunity'), tr('حجم السوق وقنوات الوصول للزبائن.', 'Taille du marché et canaux d’accès clients.', 'Market size and customer access channels.')],
        [tr('خطة التنفيذ', 'Plan d’exécution', 'Execution plan'), tr('مراحل واضحة بآجال ومؤشرات نجاح.', 'Étapes claires avec délais et indicateurs.', 'Clear steps with deadlines and success metrics.')],
        [tr('الخاتمة والدعوة للعمل', 'Conclusion et appel à l’action', 'Conclusion & call to action'), tr('الخلاصة وطلب واضح للجمهور (' + '', 'Résumé et demande claire au public (', 'Summary and a clear ask to the audience (') + A + ').'],
      ];
      return secs.map(function (s) { return { type: 'text', title: s[0], body: s[1] }; });
    }
    function aiDeckSlides(topic, aud) {
      var prompt = 'أنشئ عرضاً تقديمياً من 6-8 شرائح حول «' + topic + '» موجهاً لـ: ' + (aud || tr('جمهور عام', 'public général', 'general audience')) + '.\n' +
        'أعد JSON فقط: [{"title":"...","body":"..."}] حيث body نص مختصر (2-4 أسطر) لكل شريحة. اكتب بـ' + langName() + '.';
      return window.RafiqAI.chat(prompt, { maxTokens: 2500 }).then(function (txt) {
        var arr = extractJsonArray(txt);
        if (arr && arr.length && arr[0].title) {
          return arr.slice(0, 10).map(function (s) { return { type: 'text', title: String(s.title), body: String(s.body || '') }; });
        }
        throw new Error('AI_OFFLINE_FALLBACK');
      });
    }
    function finishAiDeck(topic, slides) {
      var d = createDeckFromText(topic || tr('عرض جديد', 'Nouvelle présentation', 'New deck'), '');
      d.name = topic || d.name;
      d.slides = slides;
      state.activeDeckId = d.id;
      presState.deckId = d.id; presState.slideIdx = 0;
      saveState(); renderPresenter();
      toast(tr('أُنشئ العرض ✓', 'Présentation créée ✓', 'Deck created ✓'), 'ok');
    }
    var aiGo = $('#aiDeckGo'), aiOff = $('#aiDeckOff');
    if (aiGo) aiGo.addEventListener('click', function () {
      var topic = $('#aiDeckTopic').value.trim();
      if (!topic) { toast(tr('اكتب موضوع العرض أولاً', 'Écris d’abord le sujet', 'Type the deck topic first'), 'err'); return; }
      var aud = $('#aiDeckAud').value.trim();
      var out = $('#aiDeckOut'); out.hidden = false;
      out.textContent = tr('جارٍ توليد العرض بالذكاء الاصطناعي…', 'Génération de la présentation par IA…', 'Generating deck with AI…');
      aiDeckSlides(topic, aud).then(function (slides) {
        out.textContent = slides.map(function (s) { return s.title; }).join('\n');
        finishAiDeck(topic, slides);
      }).catch(function () {
        out.textContent = tr('تعذّر التوليد بالذكاء الاصطناعي — تم إنشاء مخطط أوفلاين بدلاً منه.', 'Échec IA — plan hors-ligne créé à la place.', 'AI failed — offline outline created instead.');
        finishAiDeck(topic, offlineOutline(topic, aud));
      });
    });
    if (aiOff) aiOff.addEventListener('click', function () {
      var topic = $('#aiDeckTopic').value.trim();
      finishAiDeck(topic || tr('مخطط عرض', 'Plan de présentation', 'Deck outline'), offlineOutline(topic, $('#aiDeckAud').value.trim()));
    });

    if (!deck) return;
    var slide = deck.slides[presState.slideIdx];
    function updatePreview() {
      var pv = document.getElementById('slPreview');
      if (pv) pv.innerHTML = slideHTML(deck.slides[presState.slideIdx]);
      $$('#presenterRoot .slide-item').forEach(function (el, i) {
        el.classList.toggle('active', i === presState.slideIdx);
        var lbl = el.querySelector('.grow span, .grow');
        if (lbl) lbl.textContent = deck.slides[i].title || '';
      });
    }
    function setSlideTitle(v) { slide.title = v; saveState(); }

    var typeSel = $('#slType');
    if (typeSel) typeSel.addEventListener('change', function () {
      slide.type = typeSel.value;
      if (slide.type === 'table' && !slide.table) slide.table = { headers: ['A', 'B'], rows: [['', '']] };
      if (slide.type === 'chart' && !slide.chart) slide.chart = { kind: 'bar', data: '' };
      saveState(); renderPresenter();
    });
    var titleInp = $('#slTitle');
    if (titleInp) titleInp.addEventListener('input', function () { setSlideTitle(titleInp.value); updatePreview(); });
    var bodyInp = $('#slBody');
    if (bodyInp) bodyInp.addEventListener('input', function () { slide.body = bodyInp.value; saveState(); updatePreview(); });
    var kindSel = $('#slChartKind');
    if (kindSel) kindSel.addEventListener('change', function () { slide.chart.kind = kindSel.value; saveState(); updatePreview(); });
    var dataInp = $('#slChartData');
    if (dataInp) dataInp.addEventListener('input', function () { slide.chart.data = dataInp.value; saveState(); updatePreview(); });

    function renderTableEditor() {
      var box = document.getElementById('slTableBox');
      if (!box || !slide.table) return;
      var t = slide.table;
      var html = '<div class="tbl-wrap mt"><table class="tbl"><thead><tr>' +
        t.headers.map(function (h, ci) {
          return '<th><input class="glass-input" data-th="' + ci + '" value="' + esc(h) + '"></th>';
        }).join('') + '<th></th></tr></thead><tbody>' +
        t.rows.map(function (r, ri) {
          return '<tr>' + r.map(function (c, ci) {
            return '<td><input class="glass-input" data-cell="' + ri + ':' + ci + '" value="' + esc(c) + '"></td>';
          }).join('') + '<td><button type="button" class="btn btn-danger rm" data-row-del="' + ri + '">✕</button></td></tr>';
        }).join('') +
        '</tbody></table></div>';
      box.innerHTML = html;
      $$('#slTableBox [data-th]').forEach(function (inp) {
        inp.addEventListener('input', function () { t.headers[+inp.getAttribute('data-th')] = inp.value; saveState(); updatePreview(); });
      });
      $$('#slTableBox [data-cell]').forEach(function (inp) {
        inp.addEventListener('input', function () {
          var p = inp.getAttribute('data-cell').split(':');
          t.rows[+p[0]][+p[1]] = inp.value;
          saveState(); updatePreview();
        });
      });
      $$('#slTableBox [data-row-del]').forEach(function (b) {
        b.addEventListener('click', function () {
          t.rows.splice(+b.getAttribute('data-row-del'), 1);
          saveState(); renderPresenter();
        });
      });
    }
    if (slide.type === 'table') {
      renderTableEditor();
      var addRow = $('#slAddRow'), addCol = $('#slAddCol');
      if (addRow) addRow.addEventListener('click', function () {
        slide.table.rows.push(slide.table.headers.map(function () { return ''; }));
        saveState(); renderPresenter();
      });
      if (addCol) addCol.addEventListener('click', function () {
        slide.table.headers.push(tr('عمود', 'Colonne', 'Column'));
        slide.table.rows.forEach(function (r) { r.push(''); });
        saveState(); renderPresenter();
      });
    }

    $$('#presenterRoot .slide-item').forEach(function (el) {
      el.addEventListener('click', function () {
        presState.slideIdx = +el.getAttribute('data-slide');
        renderPresenter();
      });
    });
    function moveSlide(dir) {
      var i = presState.slideIdx, j = i + dir;
      if (j < 0 || j >= deck.slides.length) return;
      var tmp = deck.slides[i]; deck.slides[i] = deck.slides[j]; deck.slides[j] = tmp;
      presState.slideIdx = j;
      saveState(); renderPresenter();
    }
    var up = $('#slUp'), dn = $('#slDown'), dup = $('#slDup'), del = $('#slDel');
    if (up) up.addEventListener('click', function () { moveSlide(-1); });
    if (dn) dn.addEventListener('click', function () { moveSlide(1); });
    if (dup) dup.addEventListener('click', function () {
      deck.slides.splice(presState.slideIdx + 1, 0, JSON.parse(JSON.stringify(slide)));
      saveState(); renderPresenter();
    });
    if (del) del.addEventListener('click', function () {
      deck.slides.splice(presState.slideIdx, 1);
      if (!deck.slides.length) deck.slides.push({ type: 'text', title: '', body: '' });
      presState.slideIdx = Math.max(0, presState.slideIdx - 1);
      saveState(); renderPresenter();
    });
    function addSlide(type) {
      var s = type === 'table'
        ? { type: 'table', title: tr('جدول جديد', 'Nouveau tableau', 'New table'), table: { headers: ['A', 'B'], rows: [['', '']] } }
        : (type === 'chart'
          ? { type: 'chart', title: tr('رسم بياني', 'Graphique', 'Chart'), chart: { kind: 'bar', data: '2023: 40\n2024: 65\n2025: 80' }, body: '' }
          : { type: 'text', title: '', body: '' });
      deck.slides.push(s);
      presState.slideIdx = deck.slides.length - 1;
      saveState(); renderPresenter();
    }
    var at = $('#slAddText'), atb = $('#slAddTable'), ac = $('#slAddChart');
    if (at) at.addEventListener('click', function () { addSlide('text'); });
    if (atb) atb.addEventListener('click', function () { addSlide('table'); });
    if (ac) ac.addEventListener('click', function () { addSlide('chart'); });

    var showBtn = $('#deckShow');
    if (showBtn) showBtn.addEventListener('click', function () { openSlideshow(deck, presState.slideIdx); });
    var htmlBtn = $('#deckHtml');
    if (htmlBtn) htmlBtn.addEventListener('click', function () { downloadDeckHtml(deck); });
    var printBtn = $('#deckPrint');
    if (printBtn) printBtn.addEventListener('click', function () {
      var html = deck.slides.map(function (s) { return slideHTML(s); }).join('');
      printHTML(html, 'slides-mode');
    });
  }

  function openSlideshow(deck, startIdx) {
    var ov = $('#slideshow');
    presState.showIdx = Math.max(0, Math.min(startIdx || 0, deck.slides.length - 1));
    presState.zoom = 100;
    $('#slideshowTitle').textContent = deck.name;
    ov.dataset.deckId = deck.id;
    ov.hidden = false;
    document.body.style.overflow = 'hidden';
    renderShowSlide();
  }
  function renderShowSlide() {
    var deck = state.decks.find(function (d) { return d.id === $('#slideshow').dataset.deckId; });
    if (!deck) return;
    var stage = $('#slideStage');
    stage.innerHTML = slideHTML(deck.slides[presState.showIdx], presState.zoom);
    $('#slideCounter').textContent = (presState.showIdx + 1) + ' / ' + deck.slides.length;
  }
  function closeSlideshow() {
    var ov = $('#slideshow');
    ov.hidden = true;
    document.body.style.overflow = '';
  }
  function downloadDeckHtml(deck) {
    var slidesHtml = deck.slides.map(function (s) {
      return '<section class="slide">' + slideInner(s) + '</section>';
    }).join('\n');
    var doc = '<!doctype html>\n<html lang="' + lang() + '" dir="' + (lang() === 'ar' ? 'rtl' : 'ltr') + '">\n<head><meta charset="utf-8">' +
      '<meta name="viewport" content="width=device-width, initial-scale=1">' +
      '<title>' + esc(deck.name) + '</title>' +
      '<link href="https://fonts.googleapis.com/css2?family=Cairo:wght@400;700;900&display=swap" rel="stylesheet">' +
      '<style>body{font-family:Cairo,system-ui,sans-serif;margin:0;background:#0b1026;color:#141a2e}' +
      '.slide{aspect-ratio:16/9;max-width:1100px;margin:24px auto;background:linear-gradient(150deg,#ffffff,#eef1f8);border-radius:20px;padding:5%;display:flex;flex-direction:column;overflow:hidden;box-shadow:0 18px 40px rgba(0,0,0,.35)}' +
      '.slide h2{margin:0 0 .4em;font-weight:900}.sbody{white-space:pre-wrap;line-height:1.7}' +
      'table{border-collapse:collapse;width:100%}th,td{border:1px solid #ccc;padding:.35em .5em;text-align:center}' +
      '@media print{body{background:#fff}.slide{box-shadow:none;border-radius:0;page-break-after:always;margin:0;max-width:none}}</style></head>\n<body>\n' +
      slidesHtml + '\n</body></html>';
    download((deck.name || 'deck').replace(/[^\w\u0600-\u06FF-]+/g, '-').slice(0, 60) + '.html', doc, 'text/html;charset=utf-8');
    toast(tr('تم تحميل العرض كملف HTML ✓', 'Présentation téléchargée en HTML ✓', 'Deck downloaded as HTML ✓'), 'ok');
  }

  /* ─────────────────── Branch 7: Marketplace ─────────────────────────── */
  var mktFilter = { q: '', cat: 'all' };
  var mktEditing = null;
  var MK_CATS = [
    ['books', tr('كتب جامعية', 'Livres universitaires', 'University books')],
    ['refs', tr('مراجع مترجمة', 'Références traduites', 'Translated references')],
    ['tools', tr('أدوات', 'Outils', 'Tools')],
    ['other', tr('أخرى', 'Autre', 'Other')],
  ];
  function seedListings() {
    return [
      { id: uid('l'), title: tr('كتاب الرياضيات — التحليل 1', 'Livre de maths — Analyse 1', 'Mathematics book — Analysis 1'), cat: 'books', price: 1200, cond: tr('مستعمل جيد', 'Bon état', 'Good condition'), contact: 's.university@example.dz', desc: tr('نسخة نظيفة مع تمارين محلولة.', 'Exemplaire propre avec exercices corrigés.', 'Clean copy with solved exercises.') },
      { id: uid('l'), title: tr('مرجع منهجية البحث (مترجم)', 'Méthodologie de recherche (traduit)', 'Research methodology (translated)'), cat: 'refs', price: 2000, cond: tr('جديد', 'Neuf', 'New'), contact: 'librairie@sba.dz', desc: tr('ترجمة كاملة مع فهارس.', 'Traduction complète avec index.', 'Full translation with indexes.') },
      { id: uid('l'), title: tr('آلة حاسبة علمية CASIO fx-991', 'Calculatrice scientifique CASIO fx-991', 'CASIO fx-991 scientific calculator'), cat: 'tools', price: 4500, cond: tr('مستعمل', 'Occasion', 'Used'), contact: 'etudiant@sba.dz', desc: tr('تعمل بكامل وظائفها.', 'Toutes fonctions OK.', 'All functions working.') },
      { id: uid('l'), title: tr('ملخصات LMD — السنة الثانية', 'Résumés LMD — 2e année', 'LMD summaries — Year 2'), cat: 'books', price: 0, cond: tr('رقمية PDF', 'PDF numérique', 'Digital PDF'), contact: 'drive@sba.dz', desc: tr('مجموعة ملخصات مجانية للطلبة.', 'Pack de résumés gratuit pour étudiants.', 'Free summary pack for students.') },
    ];
  }
  function renderMarket() {
    var root = $('#marketRoot');
    if (!root) return;
    if (!state.listings) { state.listings = seedListings(); saveState(); }
    root.innerHTML =
      '<div class="page-head"><h1>' + esc(tr('سوق الطلبة', 'Marché étudiant', 'Student marketplace')) + '</h1>' +
      '<p>' + esc(tr('تبادل الكتب والمراجع والأدوات بين الطلبة — إعلاناتك محفوظة على جهازك ويمكن تعديلها أو حذفها.', 'Échange de livres, références et outils entre étudiants — annonces stockées localement, modifiables et supprimables.', 'Exchange books, references and tools between students — listings are stored locally and fully editable.')) + '</p></div>' +
      '<div class="card"><h3>' + esc(mktEditing ? tr('تعديل إعلان', 'Modifier l’annonce', 'Edit listing') : tr('إضافة إعلان جديد', 'Nouvelle annonce', 'New listing')) + '</h3>' +
      '<div class="form-grid">' +
      '<label><span>' + esc(tr('العنوان', 'Titre', 'Title')) + '</span><input id="mkTitle" class="glass-input"></label>' +
      '<label><span>' + esc(tr('الصنف', 'Catégorie', 'Category')) + '</span><select id="mkCat" class="glass-input">' +
        MK_CATS.map(function (c) { return '<option value="' + c[0] + '">' + esc(c[1]) + '</option>'; }).join('') + '</select></label>' +
      '<label><span>' + esc(tr('السعر (دج) — 0 = مجاني', 'Prix (DA) — 0 = gratuit', 'Price (DZD) — 0 = free')) + '</span><input id="mkPrice" type="number" min="0" class="glass-input" value="0"></label>' +
      '<label><span>' + esc(tr('الحالة', 'État', 'Condition')) + '</span><input id="mkCond" class="glass-input" placeholder="' + esc(tr('جديد / مستعمل', 'Neuf / Occasion', 'New / Used')) + '"></label>' +
      '<label><span>' + esc(tr('التواصل (بريد/هاتف)', 'Contact (e-mail/tél.)', 'Contact (email/phone)')) + '</span><input id="mkContact" class="glass-input"></label>' +
      '<label><span>' + esc(tr('الوصف', 'Description', 'Description')) + '</span><input id="mkDesc" class="glass-input"></label>' +
      '</div>' +
      '<div class="row gap"><button type="button" class="btn btn-primary" id="mkSave">' + esc(tr('حفظ الإعلان', 'Enregistrer', 'Save listing')) + '</button>' +
      (mktEditing ? '<button type="button" class="btn btn-ghost" id="mkCancel">' + esc(tr('إلغاء', 'Annuler', 'Cancel')) + '</button>' : '') +
      '</div></div>' +
      '<div class="card"><div class="row gap">' +
      '<input id="mkSearch" class="glass-input" style="flex:1;min-width:180px" placeholder="' + esc(tr('ابحث بالعنوان أو الوصف…', 'Rechercher par titre ou description…', 'Search by title or description…')) + '" value="' + esc(mktFilter.q) + '">' +
      '<select id="mkFilterCat" class="glass-input" style="width:auto">' +
      '<option value="all">' + esc(tr('كل الأصناف', 'Toutes catégories', 'All categories')) + '</option>' +
      MK_CATS.map(function (c) { return '<option value="' + c[0] + '"' + (mktFilter.cat === c[0] ? ' selected' : '') + '>' + esc(c[1]) + '</option>'; }).join('') +
      '</select></div><div id="mkList" class="grid3 mt"></div></div>';

    var editing = mktEditing ? state.listings.find(function (l) { return l.id === mktEditing; }) : null;
    if (editing) {
      $('#mkTitle').value = editing.title || '';
      $('#mkCat').value = editing.cat || 'books';
      $('#mkPrice').value = editing.price || 0;
      $('#mkCond').value = editing.cond || '';
      $('#mkContact').value = editing.contact || '';
      $('#mkDesc').value = editing.desc || '';
    }
    function renderList() {
      var q = mktFilter.q.trim().toLowerCase();
      var items = state.listings.filter(function (l) {
        var catOk = mktFilter.cat === 'all' || l.cat === mktFilter.cat;
        var qOk = !q || (l.title + ' ' + l.desc).toLowerCase().indexOf(q) >= 0;
        return catOk && qOk;
      });
      var catName = function (c) { var f = MK_CATS.find(function (x) { return x[0] === c; }); return f ? f[1] : c; };
      $('#mkList').innerHTML = items.length ? items.map(function (l) {
        return '<div class="card market-card" style="margin:0"><div class="row gap" style="justify-content:space-between">' +
          '<span class="pill">' + esc(catName(l.cat)) + '</span>' +
          '<span class="price">' + (num(l.price) > 0 ? fmt2(num(l.price)) + ' ' + esc(tr('دج', 'DA', 'DZD')) : esc(tr('مجاني', 'Gratuit', 'Free'))) + '</span></div>' +
          '<h3 style="margin:8px 0 4px">' + esc(l.title) + '</h3>' +
          '<p class="dim small" style="margin:0">' + esc(l.desc || '') + '</p>' +
          '<p class="dim small">' + esc(tr('الحالة:', 'État :', 'Condition:')) + ' ' + esc(l.cond || '—') + '<br>' + esc(tr('التواصل:', 'Contact :', 'Contact:')) + ' ' + esc(l.contact || '—') + '</p>' +
          '<div class="row gap"><button type="button" class="btn btn-glass" data-mk-edit="' + l.id + '">' + esc(tr('تعديل', 'Modifier', 'Edit')) + '</button>' +
          '<button type="button" class="btn btn-danger" data-mk-del="' + l.id + '">' + esc(tr('حذف', 'Supprimer', 'Delete')) + '</button></div></div>';
      }).join('') : '<p class="dim">' + esc(tr('لا إعلانات مطابقة.', 'Aucune annonce correspondante.', 'No matching listings.')) + '</p>';
      $$('#mkList [data-mk-edit]').forEach(function (b) {
        b.addEventListener('click', function () { mktEditing = b.getAttribute('data-mk-edit'); renderMarket(); window.scrollTo({ top: 0, behavior: 'smooth' }); });
      });
      $$('#mkList [data-mk-del]').forEach(function (b) {
        b.addEventListener('click', function () {
          state.listings = state.listings.filter(function (l) { return l.id !== b.getAttribute('data-mk-del'); });
          saveState(); renderMarket();
        });
      });
    }
    renderList();
    $('#mkSearch').addEventListener('input', function () { mktFilter.q = this.value; renderList(); });
    $('#mkFilterCat').addEventListener('change', function () { mktFilter.cat = this.value; renderList(); });
    $('#mkSave').addEventListener('click', function () {
      var title = $('#mkTitle').value.trim();
      if (!title) { toast(tr('العنوان مطلوب', 'Titre requis', 'Title required'), 'err'); return; }
      var data = {
        title: title, cat: $('#mkCat').value, price: num($('#mkPrice').value, 0),
        cond: $('#mkCond').value.trim(), contact: $('#mkContact').value.trim(), desc: $('#mkDesc').value.trim(),
      };
      if (mktEditing) {
        var it = state.listings.find(function (l) { return l.id === mktEditing; });
        if (it) Object.assign(it, data);
      } else {
        data.id = uid('l');
        state.listings.unshift(data);
      }
      mktEditing = null;
      saveState(); renderMarket();
      toast(tr('حُفظ الإعلان ✓', 'Annonce enregistrée ✓', 'Listing saved ✓'), 'ok');
    });
    var cancel = $('#mkCancel');
    if (cancel) cancel.addEventListener('click', function () { mktEditing = null; renderMarket(); });
  }

  /* ─────────────────── Branch 8: Logistics & Admin ───────────────────── */
  var ROADMAP = [
    [tr('استلام وثائق الملف من الكلية', 'Retrait du dossier à la faculté', 'Collect your file documents from the faculty'), tr('اطلب قائمة الوثائق الرسمية وختم الاستلام.', 'Demande la liste officielle des pièces et le récépissé.', 'Request the official document list and a receipt.')],
    [tr('المصادقة والإيداع لدى الجهة المعنية', 'Légalisation et dépôt auprès de l’organisme', 'Certification & submission to the authority'), tr('صادق على النسخ وأودع الملف في الأجل المحدد.', 'Légalise les copies et dépose le dossier dans le délai.', 'Certify copies and submit within the deadline.')],
    [tr('دراسة الملف والتحقق من الشروط', 'Étude du dossier et vérification des conditions', 'File review & condition check'), tr('تابع حالة ملفك عبر الاستعلام أو الحضور الشخصي.', 'Suis l’état de ton dossier en ligne ou sur place.', 'Track your file status online or in person.')],
    [tr('صدور القرار (قبول/رفض معلّل)', 'Décision (acceptation/refus motivé)', 'Decision (acceptance/reasoned refusal)'), tr('احتفظ بنسخة من القرار وسبب الرفض عند الاقتضاء للتظلم.', 'Garde une copie de la décision et du motif en cas de recours.', 'Keep a copy of the decision and refusal reason for appeals.')],
    [tr('استلام الوثيقة النهائية', 'Réception du document final', 'Receive the final document'), tr('تحقق من البيانات وسجل أي خطأ فوراً لتصحيحه.', 'Vérifie les données et signale toute erreur immédiatement.', 'Verify the details and report any error immediately.')],
  ];
  var logLetterLast = '';

  function renderLogistics() {
    var root = $('#logisticsRoot');
    var p = state.profile;
    var types = [
      ['enroll', tr('شهادة مدرسية', 'Certificat de scolarité', 'Enrollment certificate')],
      ['appeal', tr('طعن في نقطة', 'Recours sur note', 'Grade appeal')],
      ['transfer', tr('طلب تحويل', 'Demande de transfert', 'Transfer request')],
      ['absence', tr('تبرير غياب', 'Justificatif d’absence', 'Absence excuse')],
      ['transcript', tr('كشف نقاط', 'Relevé de notes', 'Transcript request')],
    ];
    root.innerHTML =
      '<div class="page-head"><h1>' + esc(tr('الخدمات اللوجستية والإدارية', 'Logistique & administration', 'Logistics & administration')) + '</h1>' +
      '<p>' + esc(tr('رسائل إدارية رسمية جاهزة، خارطة طريق إدارية من 5 خطوات، وحاسبة أهلية (إيواء/نقل/منحة).', 'Lettres administratives prêtes, feuille de route en 5 étapes et calculateur d’éligibilité (logement/transport/bourses).', 'Ready official admin letters, a 5-step admin roadmap and an eligibility calculator (housing/transport/grants).')) + '</p></div>' +

      '<div class="card"><h3>' + esc(tr('مولّد الرسائل الإدارية', 'Générateur de lettres administratives', 'Admin letter generator')) + '</h3>' +
      '<label><span>' + esc(tr('نوع الرسالة', 'Type de lettre', 'Letter type')) + '</span>' +
      '<select id="lgType" class="glass-input">' + types.map(function (t) { return '<option value="' + t[0] + '">' + esc(t[1]) + '</option>'; }).join('') + '</select></label>' +
      '<div class="form-grid mt">' +
      '<label><span>' + esc(tr('إلى (الجهة)', 'Destinataire', 'To (recipient)')) + '</span><input id="lgTo" class="glass-input"></label>' +
      '<label><span>' + esc(tr('المادة/الوحدة (للطعن)', 'Matière/module (recours)', 'Subject/module (appeal)')) + '</span><input id="lgModule" class="glass-input"></label>' +
      '<label><span>' + esc(tr('النقطة المحصّلة / المطلوبة', 'Note obtenue / demandée', 'Grade obtained / requested')) + '</span><input id="lgGrade" class="glass-input"></label>' +
      '<label><span>' + esc(tr('من جامعة / إلى جامعة (للتحويل)', 'De / vers (transfert)', 'From / to (transfer)')) + '</span><input id="lgFromTo" class="glass-input" placeholder="Sétif 1 → Sétif 2"></label>' +
      '<label><span>' + esc(tr('فترة الغياب (للتبرير)', 'Période d’absence', 'Absence period')) + '</span><input id="lgDates" class="glass-input"></label>' +
      '<label><span>' + esc(tr('سبب إضافي', 'Motif supplémentaire', 'Extra reason')) + '</span><input id="lgReason" class="glass-input"></label>' +
      '</div>' +
      '<div class="row gap"><button type="button" class="btn btn-primary" id="lgGen">' + esc(tr('إنشاء الرسالة', 'Générer', 'Generate')) + '</button>' +
      '<button type="button" class="btn btn-glass" id="lgCopy" disabled>' + esc(tr('نسخ', 'Copier', 'Copy')) + '</button>' +
      '<button type="button" class="btn btn-glass" id="lgPrint" disabled>' + esc(tr('طباعة A4', 'Imprimer A4', 'Print A4')) + '</button></div>' +
      '<pre class="output mt" id="lgOut" hidden></pre></div>' +

      '<div class="grid2" style="align-items:start">' +
      '<div class="card"><h3>' + esc(tr('الخارطة الإدارية — 5 خطوات', 'Feuille de route administrative — 5 étapes', 'Administrative roadmap — 5 steps')) + '</h3>' +
      ROADMAP.map(function (s, i) {
        return '<label class="check-row"><input type="checkbox" data-road="' + i + '"' + (state.roadmap[i] ? ' checked' : '') + '>' +
          '<span><span class="step-num">' + (i + 1) + '</span> <strong>' + esc(s[0]) + '</strong><br><span class="dim small">' + esc(s[1]) + '</span></span></label>';
      }).join('') + '</div>' +

      '<div class="card"><h3>' + esc(tr('حاسبة الأهلية', 'Calculateur d’éligibilité', 'Eligibility calculator')) + '</h3>' +
      '<p class="dim small">' + esc(tr('تقدير إرشادي وفق الشروط المعمول بها غالباً — القرار النهائي لمديرية الخدمات الجامعية ومصلحة المنحة.', 'Estimation indicative selon les conditions usuelles — décision finale à la direction des œuvres universitaires.', 'Indicative estimate under usual conditions — final decision rests with the university services directorate.')) + '</p>' +
      '<div class="form-grid">' +
      '<label><span>' + esc(tr('المسافة من مقر السكن إلى الجامعة (كم)', 'Distance domicile–université (km)', 'Distance home→university (km)')) + '</span><input id="elDist" type="number" min="0" class="glass-input" value="60"></label>' +
      '<label><span>' + esc(tr('دخل الأولياء الشهري (دج)', 'Revenu mensuel des parents (DA)', 'Parents’ monthly income (DZD)')) + '</span><input id="elIncome" type="number" min="0" class="glass-input" value="45000"></label>' +
      '<label><span>' + esc(tr('التخصص يتوفر على نقل جامعي؟', 'La filière a-t-elle un transport ?', 'Does your program have university transport?')) + '</span>' +
      '<select id="elTrans" class="glass-input"><option value="yes">' + esc(tr('نعم', 'Oui', 'Yes')) + '</option><option value="no">' + esc(tr('لا', 'Non', 'No')) + '</option></select></label>' +
      '<label><span>' + esc(tr('الوضعية الاجتماعية', 'Situation sociale', 'Social situation')) + '</span>' +
      '<select id="elSoc" class="glass-input">' +
      '<option value="employee">' + esc(tr('والدان موظفان', 'Parents employés', 'Both parents employed')) + '</option>' +
      '<option value="one">' + esc(tr('أحدهما موظف', 'Un parent employé', 'One parent employed')) + '</option>' +
      '<option value="retired">' + esc(tr('متقاعدان', 'Retraités', 'Both retired')) + '</option>' +
      '<option value="none">' + esc(tr('بدون دخل', 'Sans revenu', 'No income')) + '</option></select></label>' +
      '</div>' +
      '<button type="button" class="btn btn-primary" id="elGo">' + esc(tr('احسب الأهلية', 'Calculer', 'Calculate eligibility')) + '</button>' +
      '<div id="elOut" class="mt"></div></div>' +
      '</div>';

    $$('#logisticsRoot [data-road]').forEach(function (cb) {
      cb.addEventListener('change', function () {
        state.roadmap[cb.getAttribute('data-road')] = cb.checked;
        saveState();
      });
    });

    $('#lgGen').addEventListener('click', function () {
      var f = {
        type: $('#lgType').value, to: $('#lgTo').value.trim(),
        module: $('#lgModule').value.trim(), grade: $('#lgGrade').value.trim(),
        fromTo: $('#lgFromTo').value.trim(), dates: $('#lgDates').value.trim(),
        reason: $('#lgReason').value.trim(),
      };
      logLetterLast = adminLetter(f, p);
      var out = $('#lgOut');
      out.textContent = logLetterLast; out.hidden = false;
      $('#lgCopy').disabled = false;
      $('#lgPrint').disabled = false;
      // remember profile specialty convenience
      if (f.to) { /* noop */ }
    });
    $('#lgCopy').addEventListener('click', function () { if (logLetterLast) copyText(logLetterLast); });
    $('#lgPrint').addEventListener('click', function () {
      if (!logLetterLast) return;
      printHTML(letterDoc(tr('رسالة إدارية', 'Lettre administrative', 'Administrative letter'),
        logLetterLast.split('\n').map(function (l) { return '<p>' + esc(l || ' ') + '</p>'; }).join('')));
    });

    $('#elGo').addEventListener('click', function () {
      var dist = num($('#elDist').value, 0), inc = num($('#elIncome').value, 0);
      var trans = $('#elTrans').value === 'yes';
      var cards = [];
      // housing
      var houseRes, houseCls, houseWhy;
      if (dist >= 50) { houseRes = tr('مؤهل غالباً للإيواء الجامعي', 'Logement généralement éligible', 'Generally eligible for housing'); houseCls = 'ok'; houseWhy = tr('المسافة ≥ 50 كم تمنح أولوية واضحة في الإيواء.', 'Distance ≥ 50 km : priorité claire au logement.', 'Distance ≥ 50 km: clear housing priority.'); }
      else if (dist >= 30) { houseRes = tr('الملف قابل للدراسة للإيواء', 'Dossier étudiable pour le logement', 'File may be considered for housing'); houseCls = 'warn'; houseWhy = tr('بين 30 و50 كم تُدرس الملفات حسب المقاعد المتوفرة.', 'Entre 30 et 50 km, selon les places disponibles.', 'Between 30–50 km files are reviewed by availability.'); }
      else { houseRes = tr('غير مؤهل عادة للإيواء', 'Logement généralement non éligible', 'Generally not eligible for housing'); houseCls = 'bad'; houseWhy = tr('المسافة أقل من 30 كم لا تفتح عادة حق الإيواء.', 'Moins de 30 km n’ouvre généralement pas le droit au logement.', 'Under 30 km usually does not grant housing rights.'); }
      cards.push([tr('الإيواء الجامعي', 'Logement universitaire', 'University housing'), houseRes, houseCls, houseWhy]);
      // transport
      var trRes, trCls, trWhy;
      if (!trans) { trRes = tr('لا نقل جامعي في تخصصك', 'Aucun transport pour ta filière', 'No university transport for your program'); trCls = 'bad'; trWhy = tr('تحقق من توفر خطوط النقل في كليتك.', 'Vérifie les lignes de ta faculté.', 'Check your faculty’s transport lines.'); }
      else if (dist >= 5) { trRes = tr('مؤهل للنقل الجامعي', 'Éligible au transport universitaire', 'Eligible for university transport'); trCls = 'ok'; trWhy = tr('المسافة ≥ 5 كم مع توفر الخط.', 'Distance ≥ 5 km et ligne disponible.', 'Distance ≥ 5 km with an available line.'); }
      else { trRes = tr('غير مستوفٍ لشرط المسافة للنقل', 'Distance insuffisante pour le transport', 'Too close for transport eligibility'); trCls = 'warn'; trWhy = tr('النقل عادة ممنوح لمن يسكن على بعد 5 كم فأكثر.', 'Le transport vise les ≥ 5 km en général.', 'Transport usually requires ≥ 5 km.'); }
      cards.push([tr('النقل الجامعي', 'Transport universitaire', 'University transport'), trRes, trCls, trWhy]);
      // grant
      var gRes, gCls, gWhy;
      if (inc <= 30000) { gRes = tr('منحة كاملة غالباً', 'Bourse complète probable', 'Full grant likely'); gCls = 'ok'; gWhy = tr('دخل شهري ≤ 30.000 دج يدخل عادة في الشريحة الكاملة.', 'Revenu ≤ 30 000 DA : tranche complète en général.', 'Income ≤ 30,000 DZD usually falls in the full-grant tier.'); }
      else if (inc <= 60000) { gRes = tr('منحة جزئية / تُدرس حسب الملف', 'Bourse partielle / dossier étudié', 'Partial grant / file reviewed'); gCls = 'warn'; gWhy = tr('بين 30.000 و60.000 دج تُحتسب النسب حسب لجان المنحة.', 'Entre 30 000 et 60 000 DA, taux selon la commission.', 'Between 30,000–60,000 DZD rates are set by the grants committee.'); }
      else { gRes = tr('غالباً غير مستوفٍ لشرط المنحة', 'Bourse généralement non éligible', 'Generally ineligible for the grant'); gCls = 'bad'; gWhy = tr('دخل يتجاوز 60.000 دج يخرج عادة من الاستحقاق.', 'Au-delà de 60 000 DA, droit généralement écarté.', 'Above 60,000 DZD usually excludes eligibility.'); }
      cards.push([tr('المنحة الجامعية', 'Bourse universitaire', 'University grant'), gRes, gCls, gWhy]);

      $('#elOut').innerHTML = cards.map(function (c) {
        return '<div class="card" style="margin-bottom:10px"><div class="row gap" style="justify-content:space-between"><strong>' + esc(c[0]) + '</strong>' +
          '<span class="pill ' + c[2] + '">' + esc(c[1]) + '</span></div>' +
          '<p class="dim small" style="margin:6px 0 0">' + esc(c[3]) + '</p></div>';
      }).join('') +
      '<p class="dim small">' + esc(tr('وثائق شائعة: كشف نقاط، شهادة إقامة، بطاقة تعريف الأولياء، كشف راتب/معاش، شهادة عدم العمل عند الاقتضاء — تأكد من القائمة الرسمية لدى مصلحتك.', 'Pièces fréquentes : relevé, justificatif de résidence, CIN des parents, fiche de paie/retraite, attestation de non-travail si besoin — vérifie la liste officielle.', 'Common documents: transcript, residence proof, parents’ IDs, payslip/pension slip, non-employment certificate if needed — confirm the official list with your department.')) + '</p>';
    });
  }

  function adminLetter(f, p) {
    var today = new Date().toLocaleDateString(lang() === 'ar' ? 'ar-DZ' : (lang() === 'fr' ? 'fr-FR' : 'en-GB'));
    var me = (p.name || tr('الطالب(ة)', 'l’étudiant(e)', 'the student')) +
      (p.level ? ' — ' + p.level : '') + (p.specialty ? ' — ' + p.specialty : '') +
      (p.faculty ? ' — ' + p.faculty : '') + (p.university ? '\n' + p.university : '');
    var to = f.to || tr('السيد رئيس القسم / مدير المؤسسة', 'Monsieur le Chef de département / Directeur', 'The Head of Department / Director');
    var L = lang();
    if (f.type === 'enroll') {
      if (L === 'fr') return 'الجزائر، في ' + today + '\n\nÀ ' + to + '\n\nObjet : Demande d’attestation de scolarité\n\nMonsieur,\n\nJe soussigné(e) ' + me + ', demande une attestation de scolarité pour l’année universitaire en cours, nécessaire pour mes démarches administratives.\n\nVeuillez agréer mes salutations distinguées.\n\n' + me;
      if (L === 'en') return 'Algeria, ' + today + '\n\nTo ' + to + '\n\nSubject: Enrollment certificate request\n\nSir/Madam,\n\nI, ' + me + ', request an enrollment certificate for the current academic year, needed for my administrative procedures.\n\nYours faithfully,\n' + me;
      return 'الجزائر، في ' + today + '\n\nإلى ' + to + '\n\nالموضوع: طلب شهادة مدرسية\n\nالسلام عليكم،\n\nأنا الممضي أسفله ' + me + '، أطلب من سيادتكم تسليمي شهادة مدرسية للسنة الجامعية الجارية، قصد استعمالها في الإجراءات الإدارية.\n\nتقبلوا فائق التقدير.\n\n' + me;
    }
    if (f.type === 'appeal') {
      var mod = f.module || tr('الوحدة المعنية', 'le module concerné', 'the concerned module');
      if (L === 'fr') return 'الجزائر، في ' + today + '\n\nÀ ' + to + '\n\nObjet : Recours sur la note du module « ' + mod + ' »\n\nMonsieur,\n\nJe me permets de contester la note obtenue (' + (f.grade || '—') + ') au module susmentionné et sollicite une révision de la copie/barème conformément au règlement.\n\nDans l’attente de votre réponse, recevez mes salutations distinguées.\n\n' + me;
      if (L === 'en') return 'Algeria, ' + today + '\n\nTo ' + to + '\n\nSubject: Grade appeal — module "' + mod + '"\n\nSir/Madam,\n\nI respectfully contest the grade obtained (' + (f.grade || '—') + ') in the above module and request a review of the paper/marking scheme per regulations.\n\nYours faithfully,\n' + me;
      return 'الجزائر، في ' + today + '\n\nإلى ' + to + '\n\nالموضوع: طعن في نقطة وحدة «' + mod + '»\n\nالسلام عليكم،\n\nأتقدّم بهذا الطعن بخصوص النقطة المحصّلة (' + (f.grade || '—') + ') في الوحدة المذكورة، وأطلب إعادة تصحيح/مراجعة سلم التنقيط طبقاً للتنظيم المعمول به.\n\nتقبلوا فائق التقدير.\n\n' + me;
    }
    if (f.type === 'transfer') {
      if (L === 'fr') return 'الجزائر، في ' + today + '\n\nÀ ' + to + '\n\nObjet : Demande de transfert' + (f.fromTo ? ' — ' + f.fromTo : '') + '\n\nMonsieur,\n\nJe sollicite un transfert entre établissements (' + (f.fromTo || '—') + ') pour des raisons ' + (f.reason || 'personnelles dûment justifiées') + ', conformément aux textes en vigueur.\n\nVeuillez agréer mes salutations distinguées.\n\n' + me;
      if (L === 'en') return 'Algeria, ' + today + '\n\nTo ' + to + '\n\nSubject: Transfer request' + (f.fromTo ? ' — ' + f.fromTo : '') + '\n\nSir/Madam,\n\nI request a transfer between institutions (' + (f.fromTo || '—') + ') for ' + (f.reason || 'duly justified personal reasons') + ', in accordance with current regulations.\n\nYours faithfully,\n' + me;
      return 'الجزائر، في ' + today + '\n\nإلى ' + to + '\n\nالموضوع: طلب تحويل' + (f.fromTo ? ' — ' + f.fromTo : '') + '\n\nالسلام عليكم،\n\nأطلب تحويلي بين المؤسسات (' + (f.fromTo || '—') + ') وذلك لـ' + (f.reason || 'أسباب مبررة قانوناً') + '، طبقاً للنصوص المعمول بها.\n\nتقبلوا فائق التقدير.\n\n' + me;
    }
    if (f.type === 'absence') {
      if (L === 'fr') return 'الجزائر، في ' + today + '\n\nÀ ' + to + '\n\nObjet : Justificatif d’absence' + (f.dates ? ' (' + f.dates + ')' : '') + '\n\nMonsieur,\n\nJe vous informe de mon absence' + (f.dates ? ' durant la période : ' + f.dates : '') + ' en raison de ' + (f.reason || 'cas de force majeure') + '. Je vous joins les pièces justificatives et m’engage à rattraper le cours manqué.\n\nVeuillez agréer mes salutations distinguées.\n\n' + me;
      if (L === 'en') return 'Algeria, ' + today + '\n\nTo ' + to + '\n\nSubject: Absence justification' + (f.dates ? ' (' + f.dates + ')' : '') + '\n\nSir/Madam,\n\nI inform you of my absence' + (f.dates ? ' during: ' + f.dates : '') + ' due to ' + (f.reason || 'force majeure') + '. Supporting documents are attached; I undertake to catch up the missed sessions.\n\nYours faithfully,\n' + me;
      return 'الجزائر، في ' + today + '\n\nإلى ' + to + '\n\nالموضوع: تبرير غياب' + (f.dates ? ' (' + f.dates + ')' : '') + '\n\nالسلام عليكم،\n\nأعلمكم بغيابي' + (f.dates ? ' خلال الفترة: ' + f.dates : '') + ' وذلك بسبب ' + (f.reason || 'ظرف قاهر') + '، وأرفق الوثائق المبررة، وأتعهد بتعويض الحصص الفائتة.\n\nتقبلوا فائق التقدير.\n\n' + me;
    }
    // transcript
    if (L === 'fr') return 'الجزائر، في ' + today + '\n\nÀ ' + to + '\n\nObjet : Demande de relevé de notes\n\nMonsieur,\n\nJe sollicite un relevé de notes' + (f.reason ? ' (' + f.reason + ')' : '') + ' pour mon dossier administratif.\n\nVeuillez agréer mes salutations distinguées.\n\n' + me;
    if (L === 'en') return 'Algeria, ' + today + '\n\nTo ' + to + '\n\nSubject: Transcript request\n\nSir/Madam,\n\nI request an official transcript' + (f.reason ? ' (' + f.reason + ')' : '') + ' for my administrative file.\n\nYours faithfully,\n' + me;
    return 'الجزائر، في ' + today + '\n\nإلى ' + to + '\n\nالموضوع: طلب كشف نقاط\n\nالسلام عليكم،\n\nأطلب من سيادتكم كشف نقاط رسمي' + (f.reason ? ' (' + f.reason + ')' : '') + ' قصد إدراجه في ملفي الإداري.\n\nتقبلوا فائق التقدير.\n\n' + me;
  }

  /* ─────────────────── Modals: gate, API, profile, guide ─────────────── */
  function openModal(id) { var m = document.getElementById(id); if (m) m.hidden = false; }
  function closeModal(id) { var m = document.getElementById(id); if (m) m.hidden = true; }
  function refreshApiDot() {
    var d = document.getElementById('apiDot');
    if (!d) return;
    d.className = 'status-dot ' + (window.RafiqAI.hasKey() ? 'on' : 'off');
  }
  function refreshEndpointBadge() {
    var s = window.RafiqAI.getSettings();
    var prov = window.RafiqAI.resolveProvider(s.apiKey, s.provider);
    var badge = document.getElementById('endpointBadge');
    if (badge) badge.textContent = prov.endpoint;
    var link = document.getElementById('getKeyLink');
    if (link) link.href = prov.getKeyUrl;
    $$('#providerChips .chip').forEach(function (c) {
      c.classList.toggle('active', c.getAttribute('data-prov') === prov.id);
    });
    refreshApiDot();
    return prov;
  }
  function renderProviderChips() {
    var wrap = document.getElementById('providerChips');
    if (!wrap) return;
    wrap.innerHTML = window.RafiqAI.PROVIDERS.map(function (p) {
      return '<button type="button" class="chip" data-prov="' + p.id + '">' + esc(p.shortName) + '</button>';
    }).join('');
    $$('#providerChips .chip').forEach(function (c) {
      c.addEventListener('click', function () {
        window.RafiqAI.setSettings({ provider: c.getAttribute('data-prov') });
        refreshEndpointBadge();
      });
    });
    refreshEndpointBadge();
  }
  function wireApiModal() {
    var input = document.getElementById('apiKeyInput');
    var s = window.RafiqAI.getSettings();
    if (input) input.value = s.apiKey || '';
    renderProviderChips();
    if (input) {
      input.addEventListener('input', function () {
        window.RafiqAI.setSettings({ apiKey: input.value });
        refreshEndpointBadge();
        renderCompetencePill();
      });
    }
    var testBtn = document.getElementById('btnTestKey');
    if (testBtn) testBtn.addEventListener('click', function () {
      var st = document.getElementById('apiTestStatus');
      var s2 = window.RafiqAI.getSettings();
      if (!window.RafiqAI.sanitizeKey(s2.apiKey)) {
        st.className = 'test-status err';
        st.textContent = tr('أدخل المفتاح أولاً.', 'Saisis d’abord ta clé.', 'Enter your key first.');
        return;
      }
      st.className = 'test-status busy';
      st.textContent = tr('جارٍ اختبار الاتصال بالخادم…', 'Test de connexion au serveur…', 'Testing connection to the server…');
      testBtn.disabled = true;
      window.RafiqAI.testKey().then(function (res) {
        st.className = 'test-status ok';
        st.textContent = tr('متصل بنجاح ✓ (', 'Connecté ✓ (', 'Connected ✓ (') + res.provider.name + ')';
        testBtn.disabled = false;
        renderCompetencePill();
      }).catch(function (err) {
        st.className = 'test-status err';
        st.textContent = err.message === 'EMPTY_KEY'
          ? tr('المفتاح فارغ.', 'Clé vide.', 'Empty key.')
          : err.message;
        testBtn.disabled = false;
      });
    });
    var clearBtn = document.getElementById('btnClearKey');
    if (clearBtn) clearBtn.addEventListener('click', function () {
      window.RafiqAI.setSettings({ apiKey: '' });
      if (input) input.value = '';
      var st = document.getElementById('apiTestStatus');
      if (st) { st.className = 'test-status'; st.textContent = ''; }
      refreshEndpointBadge();
      renderCompetencePill();
      toast(tr('تم مسح المفتاح', 'Clé effacée', 'Key cleared'));
    });
  }
  function renderCompetencePill() {
    // Re-render internships so its AI/offline pill reflects current key state,
    // without disturbing an in-progress competence quiz.
    if (currentRoute() === 'internships' && !compState) renderInternships();
  }

  function fillProfileForm() {
    var p = state.profile;
    var map = { pName: 'name', pUniversity: 'university', pFaculty: 'faculty', pSpecialty: 'specialty', pLevel: 'level', pWilaya: 'wilaya' };
    Object.keys(map).forEach(function (id) {
      var el = document.getElementById(id);
      if (el) el.value = p[map[id]] || '';
    });
  }
  function readProfileForm() {
    var map = { pName: 'name', pUniversity: 'university', pFaculty: 'faculty', pSpecialty: 'specialty', pLevel: 'level', pWilaya: 'wilaya' };
    Object.keys(map).forEach(function (id) {
      var el = document.getElementById(id);
      if (el) state.profile[map[id]] = el.value.trim();
    });
    saveState();
  }
  function buildBackup() {
    // NOTE: settings (which contain the API key) are deliberately excluded.
    return {
      app: 'rafiq-al-talib-web',
      version: 1,
      exportedAt: new Date().toISOString(),
      profile: state.profile,
      modules: state.modules,
      decks: state.decks,
      listings: state.listings || [],
      bmc: state.bmc,
      checklist1275: state.checklist1275,
      roadmap: state.roadmap,
      cert: state.cert,
    };
  }
  function applyBackup(obj) {
    if (!obj || typeof obj !== 'object') throw new Error('INVALID');
    var any = obj.profile || obj.modules || obj.decks || obj.listings || obj.bmc;
    if (!any) throw new Error('INVALID');
    if (obj.profile) state.profile = Object.assign({}, state.profile, obj.profile);
    if (obj.modules && obj.modules.s1 && obj.modules.s2) state.modules = obj.modules;
    if (Array.isArray(obj.decks)) state.decks = obj.decks;
    if (Array.isArray(obj.listings)) state.listings = obj.listings;
    if (obj.bmc) state.bmc = Object.assign({}, state.bmc, obj.bmc);
    if (obj.checklist1275) state.checklist1275 = obj.checklist1275;
    if (obj.roadmap) state.roadmap = obj.roadmap;
    if (obj.cert !== undefined) state.cert = obj.cert;
    if (state.decks.length && !state.decks.find(function (d) { return d.id === state.activeDeckId; })) {
      state.activeDeckId = state.decks[0].id;
    }
    saveState();
  }
  function importBackupFile(file, done) {
    if (!file) return;
    var reader = new FileReader();
    reader.onload = function () {
      try {
        var obj = JSON.parse(String(reader.result || ''));
        applyBackup(obj);
        renderAll();
        toast(tr('تمت الاستعادة بنجاح ✓', 'Restauration réussie ✓', 'Backup restored ✓'), 'ok');
        if (done) done(true);
      } catch (e) {
        toast(tr('ملف غير صالح — تأكد أنه JSON تصدير رفيق الطالب.', 'Fichier invalide — vérifie que c’est un export Rafiq.', 'Invalid file — make sure it is a Rafiq export JSON.'), 'err');
        if (done) done(false);
      }
    };
    reader.readAsText(file);
  }

  function guideHtml() {
    var rows = [
      [tr('الرئيسية وحاسبة المعدل', 'Accueil & moyenne', 'Home & GPA'), tr('وصول سريع لكل الأقسام، وحاسبة LMD للسداسيين مع الاستدراك والديون والأرصدة.', 'Accès rapide et calculateur LMD S1/S2 avec rattrapage, dettes et crédits.', 'Quick access hub + LMD calculator for both semesters with resits, debts and credits.')],
      [tr('مختبر المخترع', 'Labo Inventeur', 'Inventor Lab'), tr('7 أدوات: أفكار، جدوى، براءة INAPI، منافسون، MVP، TRL وملخص مستثمر — أوفلاين أو بالذكاء الاصطناعي، مع تحويل لأي نتيجة إلى عرض.', '7 outils : idées, faisabilité, brevet INAPI, concurrents, MVP, TRL et résumé investisseur.', '7 tools: ideas, feasibility, INAPI patent, competitors, MVP, TRL, investor pitch — offline or AI, convertible to decks.')],
      [tr('الأكاديميا', 'Université', 'Academia'), tr('تلخيص محاضرة، بطاقات تعليمية، MCQ تفاعلي، مخطط مراجعة، وتنسيق APA/Chicago/IEEE.', 'Résumé de cours, flashcards, QCM, plan de révision, références APA/Chicago/IEEE.', 'Lecture summary, flashcards, interactive MCQ, revision planner, APA/Chicago/IEEE references.')],
      [tr('التربصات والكفاءة', 'Stages & compétences', 'Internships & skills'), tr('اختبار كفاءة بتخصص حر تكتبه أنت (AI أو بنك تشخيصي أوفلاين) مع شهادة نتيجة، ورسائل تربص/تحفيز A4.', 'Test sur ta spécialité libre (IA ou banque hors-ligne) avec certificat, lettres A4.', 'Competence test on your own typed major (AI or offline bank) with certificate, A4 letters.')],
      [tr('مذكرة 1275', 'Mémoire 1275', 'Thesis 1275'), tr('لوحة BMC تفاعلية من 9 كتل، قائمة تحقق المرسوم، مدقق مشكلة/فرضية، ومحاكي لجنة مناقشة بمؤقت.', 'Canvas BMC interactif, checklist du décret, validateur et jury simulé avec chrono.', 'Interactive 9-block BMC, decree checklist, validator and timed mock jury.')],
      [tr('مُعرِض', 'Présentateur', 'Presenter'), tr('شرائح نصية/جداول/رسوم SVG، إعادة ترتيب، عرض كامل الشاشة مع A−/A+، تحميل HTML مستقل وطباعة PDF.', 'Diapos texte/tableau/graphique, plein écran avec zoom, HTML autonome, impression PDF.', 'Text/table/chart slides, reorder, fullscreen with zoom, standalone HTML, PDF print.')],
      [tr('سوق الطلبة', 'Marché étudiant', 'Student market'), tr('إعلانات كتب ومراجع وأدوات: بحث، تصفية، إضافة وتعديل وحذف — كلها محفوظة محلياً.', 'Annonces livres/outils : recherche, filtres, ajout/édition/suppression, tout en local.', 'Book/tool listings: search, filter, add/edit/delete — all stored locally.')],
      [tr('اللوجستية', 'Logistique', 'Logistics'), tr('رسائل إدارية رسمية (5 أنواع)، خارطة 5 خطوات، وحاسبة أهلية الإيواء/النقل/المنحة.', 'Lettres officielles (5 types), feuille de route 5 étapes, calculateur d’éligibilité.', 'Official letters (5 types), 5-step roadmap, housing/transport/grant eligibility.')],
      [tr('الذكاء الاصطناعي (8 خوادم)', 'IA (8 serveurs)', 'AI (8 servers)'), tr('مفتاح شخصي واحد مع كشف تلقائي بالبادئة وزر اختبار حي. جرّب البروكسي السحابي functions/api/chat.js على Cloudflare Pages لتجاوز قيود CORS، أو استعمل الاتصال المباشر على الاستضافات الثابتة.', 'Une clé personnelle, détection par préfixe, test en direct. Déploie le proxy functions/api/chat.js sur Cloudflare Pages contre le CORS, ou le direct sur hébergeurs statiques.', 'One personal key with prefix auto-detect and live test. Deploy the Cloudflare proxy functions/api/chat.js to bypass CORS, or use direct calls on static hosts.')],
    ];
    return rows.map(function (r) {
      return '<div class="card" style="margin-bottom:10px"><h3>' + esc(r[0]) + '</h3><p class="dim" style="margin:0">' + esc(r[1]) + '</p></div>';
    }).join('');
  }

  /* ─────────────────── render-all / language / theme ─────────────────── */
  function renderAll() {
    applyI18n();
    renderHome();
    renderInventor();
    renderAcademia();
    renderInternships();
    renderThesis();
    renderPresenter();
    renderLogistics();
    // market renders lazily on route entry (seeds samples); render if visible
    if (currentRoute() === 'market') renderMarket();
    route();
  }
  function setLang(l) {
    window.RafiqAI.setSettings({ lang: l });
    renderAll();
    refreshEndpointBadge();
  }
  function setTheme(t) {
    window.RafiqAI.setSettings({ theme: t });
    applyTheme(t);
  }

  /* ─────────────────── boot ──────────────────────────────────────────── */
  function init() {
    loadState();
    applyTheme();
    applyI18n();

    // service worker (relative path; harmless on non-secure contexts)
    if ('serviceWorker' in navigator) {
      window.addEventListener('load', function () {
        navigator.serviceWorker.register('./sw.js').catch(function () {});
      });
    }

    // dock navigation
    $$('.dock-btn').forEach(function (b) {
      b.addEventListener('click', function () { location.hash = '#' + b.getAttribute('data-route'); });
    });
    window.addEventListener('hashchange', route);
    window.addEventListener('resize', moveLens);

    // top bar
    var apiBtn = $('#btnApiSettings');
    if (apiBtn) apiBtn.addEventListener('click', function () {
      wireApiModal();
      openModal('apiModal');
    });
    var profBtn = $('#btnProfile');
    if (profBtn) profBtn.addEventListener('click', function () {
      fillProfileForm();
      openModal('profileModal');
    });
    var themeBtn = $('#btnTheme');
    if (themeBtn) themeBtn.addEventListener('click', function () {
      var cur = document.documentElement.getAttribute('data-theme');
      setTheme(cur === 'dark' ? 'light' : 'dark');
    });
    $$('.lang-btn').forEach(function (b) {
      b.addEventListener('click', function () { setLang(b.getAttribute('data-lang')); });
    });
    $$('[data-close]').forEach(function (b) {
      b.addEventListener('click', function () { closeModal(b.getAttribute('data-close')); });
    });
    $$('.overlay').forEach(function (ov) {
      ov.addEventListener('click', function (e) { if (e.target === ov) ov.hidden = true; });
    });

    // slideshow controls
    var exitBtn = $('#btnExitSlides');
    if (exitBtn) exitBtn.addEventListener('click', closeSlideshow);
    var prevBtn = $('#btnPrevSlide'), nextBtn = $('#btnNextSlide');
    function stepSlide(d) {
      var deck = state.decks.find(function (x) { return x.id === $('#slideshow').dataset.deckId; });
      if (!deck) return;
      presState.showIdx = Math.max(0, Math.min(deck.slides.length - 1, presState.showIdx + d));
      renderShowSlide();
    }
    if (prevBtn) prevBtn.addEventListener('click', function () { stepSlide(lang() === 'ar' ? 1 : -1); });
    if (nextBtn) nextBtn.addEventListener('click', function () { stepSlide(lang() === 'ar' ? -1 : 1); });
    var zin = $('#btnZoomIn'), zout = $('#btnZoomOut');
    if (zin) zin.addEventListener('click', function () { presState.zoom = Math.min(220, presState.zoom + 10); renderShowSlide(); });
    if (zout) zout.addEventListener('click', function () { presState.zoom = Math.max(60, presState.zoom - 10); renderShowSlide(); });
    document.addEventListener('keydown', function (e) {
      var ov = $('#slideshow');
      if (!ov || ov.hidden) return;
      if (e.key === 'Escape') closeSlideshow();
      else if (e.key === 'ArrowLeft') stepSlide(lang() === 'ar' ? 1 : -1);
      else if (e.key === 'ArrowRight') stepSlide(lang() === 'ar' ? -1 : 1);
    });

    // profile modal actions
    var saveP = $('#btnSaveProfile');
    if (saveP) saveP.addEventListener('click', function () {
      readProfileForm();
      renderHome();
      toast(tr('تم حفظ الملف الشخصي ✓', 'Profil enregistré ✓', 'Profile saved ✓'), 'ok');
    });
    var expBtn = $('#btnExport');
    if (expBtn) expBtn.addEventListener('click', function () {
      readProfileForm();
      var stamp = new Date().toISOString().slice(0, 10);
      download('rafiq-backup-' + stamp + '.json', JSON.stringify(buildBackup(), null, 2), 'application/json');
    });
    var impBtn = $('#btnImport'), impFile = $('#importFile');
    if (impBtn && impFile) impBtn.addEventListener('click', function () { impFile.click(); });
    if (impFile) impFile.addEventListener('change', function () {
      importBackupFile(impFile.files && impFile.files[0]);
      impFile.value = '';
    });

    // mode gate
    var gateDone = false;
    try { gateDone = localStorage.getItem('rafiq_web_gate_done') === '1'; } catch (e) {}
    function finishGate(openApi) {
      try { localStorage.setItem('rafiq_web_gate_done', '1'); } catch (e) {}
      var ov = $('#gateOverlay');
      if (ov) ov.hidden = true;
      route();
      if (openApi) { wireApiModal(); openModal('apiModal'); }
    }
    var gOff = $('#gateOffline'), gOn = $('#gateOnline'), gImp = $('#gateImport'), gGuide = $('#gateGuide');
    var gFile = $('#importFileGate');
    if (gOff) gOff.addEventListener('click', function () { finishGate(false); });
    if (gOn) gOn.addEventListener('click', function () { finishGate(true); });
    if (gImp && gFile) gImp.addEventListener('click', function () { gFile.click(); });
    if (gFile) gFile.addEventListener('change', function () {
      importBackupFile(gFile.files && gFile.files[0], function (ok) {
        gFile.value = '';
        if (ok) finishGate(false);
      });
    });
    if (gGuide) gGuide.addEventListener('click', function () {
      $('#guideBody').innerHTML = guideHtml();
      openModal('guideModal');
    });
    var gEnter = $('#guideEnter');
    if (gEnter) gEnter.addEventListener('click', function () { closeModal('guideModal'); finishGate(false); });

    // initial renders
    renderAll();
    wireApiModal();
    refreshApiDot();
    if (!gateDone) {
      var ov = $('#gateOverlay');
      if (ov) ov.hidden = false;
    }
    route();
  }

  if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', init);
  else init();
})();
