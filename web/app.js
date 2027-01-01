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
    var blob = (typeof Blob !== 'undefined' && content instanceof Blob)
      ? content
      : new Blob([content], { type: type || 'text/plain;charset=utf-8' });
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
    appSub: { ar: 'جامعة جيلالي ليابس — سيدي بلعباس • UDL-SBA', fr: 'Université Djillali Liabès — Sidi Bel Abbès • UDL-SBA', en: 'Djillali Liabes University — Sidi Bel Abbès • UDL-SBA' },
    navHome: { ar: 'الرئيسية', fr: 'Accueil', en: 'Home' },
    navInventor: { ar: 'المخترع', fr: 'Inventeur', en: 'Inventor' },
    navAcademia: { ar: 'الأكاديميا', fr: 'Université', en: 'Academia' },
    navInternships: { ar: 'التربصات', fr: 'Stages', en: 'Internships' },
    navThesis: { ar: 'مذكرة 1275', fr: 'Mémoire 1275', en: 'Thesis 1275' },
    navPresenter: { ar: 'مُعرِض', fr: 'Présentateur', en: 'Presenter' },
    navMarket: { ar: 'السوق', fr: 'Marché', en: 'Market' },
    navLogistics: { ar: 'اللوجستية', fr: 'Logistique', en: 'Logistics' },
    navLectures: { ar: 'دروسي', fr: 'Mes cours', en: 'My Lectures' },
    navCampus: { ar: 'الكليات', fr: 'Facultés', en: 'Faculties' },
    lbTitle: { ar: 'ملاحظات قبل الدخول إلى دروسي', fr: 'Notes avant Mes cours', en: 'Notes before My Lectures' },
    lsubjTitle: { ar: 'مادة دراسية', fr: 'Matière', en: 'Subject' },
    luTitle: { ar: 'إضافة درس / TD', fr: 'Ajouter un cours / TD', en: 'Add lecture / TD' },
    lgalTitle: { ar: 'معرض الصفحات', fr: 'Galerie de pages', en: 'Page gallery' },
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
      profile: { name: '', university: 'جامعة جيلالي ليابس — سيدي بلعباس', faculty: '', specialty: '', level: '', wilaya: 'سيدي بلعباس' },
      modules: { s1: blankModules(), s2: blankModules() },
      decks: [],
      activeDeckId: null,
      listings: null, // null -> seed samples on first market visit
      bmc: { partners: '', activities: '', resources: '', value: '', relationships: '', channels: '', segments: '', costs: '', revenues: '' },
      checklist1275: {},
      roadmap: {},
      lectures: { subjects: [], sessions: [] },
      cert: null,
      wallet: 0, earnings: 0, platformRevenue: 0, purchased: [], userMarket: [], microGigs: [], escrowOrders: [],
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
  var ROUTES = ['home', 'lectures', 'inventor', 'academia', 'internships', 'thesis', 'presenter', 'market', 'logistics', 'campus'];
  var lastRoute = 'home';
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
    if (r === 'lectures' && !lecturesGateBypass) {
      var lecDismissed = false;
      try { lecDismissed = localStorage.getItem(LEC_BRIEFING_KEY) === '1'; } catch (e) {}
      if (!lecDismissed) {
        openLecturesBriefing();
        if (lastRoute && lastRoute !== 'lectures') location.hash = '#' + lastRoute;
        return;
      }
    }
    lastRoute = r;
    buzz();
    if (r !== 'presenter' && r !== 'academia') { wakeOn = false; releaseWake(); }
    $$('.page').forEach(function (p) { p.classList.toggle('active', p.getAttribute('data-route') === r); });
    $$('.dock-btn').forEach(function (b) {
      var on = b.getAttribute('data-route') === r;
      b.classList.toggle('active', on);
      if (on) b.setAttribute('aria-current', 'page'); else b.removeAttribute('aria-current');
    });
    moveLens();
    var activeDockBtn = $('.dock-btn.active');
    if (activeDockBtn && activeDockBtn.scrollIntoView) {
      try { activeDockBtn.scrollIntoView({ inline: 'center', block: 'nearest', behavior: 'smooth' }); } catch (e) {}
    }
    if (r === 'market') renderMarket();
    if (r === 'presenter') renderPresenter();
    if (r === 'lectures') renderLectures();
    if (r === 'campus') renderCampus();
  }

  /* ── generic AI-or-offline generation helper ───────────────────────────── */
  function aiReady() { return window.RafiqAI.hasKey(); }
  function langName() { return lang() === 'fr' ? 'French' : (lang() === 'en' ? 'English' : 'Arabic'); }
  // Runs AI if a key exists; on any AI error, shows the exact error + offline fallback result.
  /* ── Generate spinners + clean Markdown rendering for output boxes ─────── */
  function mdToHtml(text) {
    var lines = String(text == null ? '' : text).split(/\r?\n/);
    var html = '', inUl = false, inOl = false;
    function inline(t) {
      var e = esc(t);
      e = e.replace(/\*\*([^*]+)\*\*/g, '<strong>$1</strong>');
      e = e.replace(/(^|[^\w*])\*([^*\n]+)\*/g, '$1<em>$2</em>');
      return e;
    }
    function closeLists() {
      if (inUl) { html += '</ul>'; inUl = false; }
      if (inOl) { html += '</ol>'; inOl = false; }
    }
    lines.forEach(function (line) {
      var l = String(line).trim();
      if (!l) { closeLists(); return; }
      var h = l.match(/^(#{1,4})\s+(.*)$/);
      if (h) {
        closeLists();
        var lvl = Math.min(6, h[1].length + 2);
        html += '<h' + lvl + '>' + inline(h[2]) + '</h' + lvl + '>';
        return;
      }
      var ul = l.match(/^[-*•]\s+(.*)$/);
      if (ul) {
        if (!inUl) { closeLists(); html += '<ul>'; inUl = true; }
        html += '<li>' + inline(ul[1]) + '</li>';
        return;
      }
      var ol = l.match(/^\d+[.)]\s+(.*)$/);
      if (ol) {
        if (!inOl) { closeLists(); html += '<ol>'; inOl = true; }
        html += '<li>' + inline(ol[1]) + '</li>';
        return;
      }
      closeLists();
      html += '<p>' + inline(l) + '</p>';
    });
    closeLists();
    return html;
  }
  function setOutText(el, text) {
    if (!el) return;
    el.classList.add('md-out');
    el.innerHTML = mdToHtml(text);
  }
  function ensureGenSpinner(btn) {
    if (!btn) return null;
    if (btn._genSpinEl && document.contains(btn._genSpinEl)) return btn._genSpinEl;
    var sp = document.createElement('div');
    sp.className = 'generate-bottom-spinner';
    sp.setAttribute('aria-live', 'polite');
    sp.innerHTML = '<span class="spin-ring" aria-hidden="true"></span><span class="gen-spin-label"></span>';
    var anchorEl = null;
    try { anchorEl = btn.closest ? (btn.closest('.row') || btn) : btn; } catch (e) { anchorEl = btn; }
    if (anchorEl && anchorEl.parentElement) anchorEl.parentElement.insertBefore(sp, anchorEl.nextSibling);
    else if (btn.parentElement) btn.parentElement.insertBefore(sp, btn.nextSibling);
    else return null;
    btn._genSpinEl = sp;
    return sp;
  }
  function setGenSpinner(btn, on, label) {
    var sp = ensureGenSpinner(btn);
    if (!sp) return;
    if (label) {
      var lb = sp.querySelector('.gen-spin-label');
      if (lb) lb.textContent = label;
    }
    sp.classList.toggle('on', !!on);
  }
  function withLoadingSpinner(buttonEl, containerEl, asyncFn, busyLabel) {
    var label = busyLabel || tr('جاري التوليد بالذكاء الاصطناعي...', 'Génération par IA en cours...', 'Generating with AI...');
    var sp = buttonEl ? ensureGenSpinner(buttonEl) : null;
    if (sp) {
      var lb = sp.querySelector('.gen-spin-label');
      if (lb) lb.textContent = label;
      sp.classList.add('on');
    }
    var wasDisabled = buttonEl ? buttonEl.disabled : false;
    var mini = null;
    if (buttonEl) {
      buttonEl.disabled = true;
      buttonEl.classList.add('is-loading');
      mini = document.createElement('span');
      mini.className = 'btn-spin';
      mini.setAttribute('aria-hidden', 'true');
      buttonEl.insertBefore(mini, buttonEl.firstChild);
    }
    var inlineSpin = null;
    if (containerEl) {
      inlineSpin = document.createElement('div');
      inlineSpin.className = 'generate-bottom-spinner on';
      inlineSpin.setAttribute('aria-live', 'polite');
      inlineSpin.innerHTML = '<span class="spin-ring" aria-hidden="true"></span><span>' + esc(label) + '</span>';
      containerEl.insertBefore(inlineSpin, containerEl.firstChild);
    }
    function restore() {
      if (sp) sp.classList.remove('on');
      if (buttonEl) {
        buttonEl.disabled = wasDisabled;
        buttonEl.classList.remove('is-loading');
        if (mini && mini.parentElement === buttonEl) buttonEl.removeChild(mini);
      }
      if (inlineSpin && inlineSpin.parentElement === containerEl) containerEl.removeChild(inlineSpin);
    }
    var result;
    try { result = asyncFn(); } catch (e) { restore(); return Promise.reject(e); }
    return Promise.resolve(result).then(function (v) { restore(); return v; }, function (e) { restore(); throw e; });
  }

  function generateFlow(outEl, busyText, aiFn, offlineFn, btnEl) {
    var busy = busyText || tr('جارٍ التوليد بالذكاء الاصطناعي…', 'Génération par IA…', 'Generating with AI…');
    var spin = btnEl ? ensureGenSpinner(btnEl) : null;
    if (spin) {
      var lb = spin.querySelector('.gen-spin-label');
      if (lb) lb.textContent = busy;
      spin.classList.add('on');
    }
    outEl.innerHTML = '<span class="gen-inline-spin"><span class="spin-ring" aria-hidden="true"></span><span>' + esc(busy) + '</span></span>';
    function done() { if (spin) spin.classList.remove('on'); }
    if (!aiReady()) {
      return Promise.resolve().then(function () { var t = offlineFn(); setOutText(outEl, t); return t; }).then(function (v) { done(); return v; }, function (e) { done(); throw e; });
    }
    return aiFn().then(function (text) {
      setOutText(outEl, text);
      return text;
    }).catch(function (err) {
      var fb = tr('تعذّر التوليد بالذكاء الاصطناعي', 'Échec de la génération IA', 'AI generation failed') +
        ' (' + err.message + ')\n\n' + tr('— إليك بديلاً أوفلاين جاهزاً:', '— Voici un modèle hors-ligne :', '— Here is a ready offline template:') + '\n' + offlineFn();
      setOutText(outEl, fb);
      return fb;
    }).then(function (v) { done(); return v; }, function (e) { done(); throw e; });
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
    var sumCW = 0, sumC = 0, direct = 0, creditsAll = 0, directDebts = [];
    list.forEach(function (m) {
      var c = moduleCalc(m);
      if (!c) return;
      var coeff = num(m.coeff, 1); if (!(coeff > 0)) coeff = 1;
      var cr = num(m.credits, 0); if (!(cr > 0)) cr = 0;
      sumCW += c.avg * coeff; sumC += coeff; creditsAll += cr;
      if (c.avg >= 10) direct += cr; else directDebts.push(m.name || '—');
    });
    var avg = sumC > 0 ? sumCW / sumC : null;
    var validated = avg !== null && avg >= 10;
    return {
      avg: avg, has: sumC > 0, validated: validated,
      compensated: validated && direct < creditsAll,
      creditsGot: validated ? creditsAll : direct, direct: direct, creditsAll: creditsAll,
      debts: validated ? [] : directDebts,
    };
  }

  function renderHome() {
    var root = $('#homeRoot');
    var p = state.profile;
    var certChip = state.cert
      ? '<span class="pill ok">🏅 ' + esc(tr('شهادة كفاءة:', 'Certificat :', 'Competence certificate:')) + ' ' + esc(state.cert.specialty) + ' — ' + fmt2(state.cert.score) + '/100</span>'
      : '';
    var quick = [
      ['home', tr('حاسبة المعدل', 'Moyenne LMD', 'LMD GPA calculator'), tr('معدلك السنوي سداسياً بسداسي مع الديون والاستدراك', 'Moyenne annuelle S1+S2, dettes et rattrapage', 'Semester + annual average with debts & resits')],
      ['lectures', tr('📚 دروسي', '📚 Mes cours', '📚 My Lectures'), tr('محاضرات وTD وTP لكل مادة — تصوير ذكي وتنظيم تلقائي', 'Cours, TD et TP par matière — photo intelligente et classement auto', 'Lectures, tutorials & labs per subject — smart photo capture & auto filing')],
      ['inventor', tr('مختبر المخترع', 'Labo Inventeur', 'Inventor Lab'), tr('صائد مشكلات، TRIZ، ماذا لو، نمذجة، فريق، محاكاة وINAPI', 'Chasseur de problèmes, TRIZ, Et si, prototypage, équipe, simulation et INAPI', 'Problem Hunter, TRIZ, What-If, prototyping, agents, simulation & INAPI')],
      ['academia', tr('الأكاديميا', 'Université', 'Academia'), tr('تلخيص، بطاقات، MCQ وخطة مراجعة', 'Résumé, flashcards, QCM, plan de révision', 'Summary, flashcards, MCQ & revision plan')],
      ['internships', tr('التربصات والكفاءة', 'Stages & compétences', 'Internships & skills'), tr('اختبار كفاءة مخصص ورسائل رسمية', 'Test personnalisé et lettres officielles', 'Custom competence test & official letters')],
      ['thesis', tr('مذكرة التخرج 1275', 'Mémoire 1275', 'Thesis 1275'), tr('نموذج BMC ولجنة مناقشة افتراضية', 'Canvas BMC et jury simulé', 'BMC canvas & mock defense jury')],
      ['presenter', tr('مُعرِض', 'Présentateur', 'Presenter'), tr('شرائح وجداول ورسوم بيانية جاهزة للطباعة', 'Diapos, tableaux et graphiques prêts à imprimer', 'Slides, tables & charts ready to print')],
      ['market', tr('سوق الطلبة', 'Marché étudiant', 'Student market'), tr('كتب ومراجع وأدوات بين الطلبة', 'Livres, références et outils entre étudiants', 'Books, references & tools between students')],
      ['logistics', tr('الخدمات اللوجستية', 'Logistique', 'Logistics'), tr('رسائل إدارية وحقوق الإيواء والنقل والمنحة', 'Lettres administratives, logement, transport, bourses', 'Admin letters, housing, transport & grants')],
      ['campus', tr('🏛️ الكليات والمرافق', '🏛️ Facultés & campus', '🏛️ Faculties & campus'), tr('كليات ومرافق UDL-SBA وأقرب محطات ترامواي SETRAM', 'Facultés UDL-SBA et arrêts de tramway SETRAM les plus proches', 'UDL-SBA faculties & nearest SETRAM tram stops')],
    ];
    var quickHtml = '<div class="grid3">';
    quick.forEach(function (q) {
      var lecExtra = '';
      if (q[0] === 'lectures') {
        var lt2 = lecTotals();
        lecExtra = '<p class="dim small" style="margin:6px 0 0"><span class="ai-dot-live' + (lt2.aiOn ? '' : ' ai-dot-off') + '" aria-hidden="true"></span> ' +
          esc(lt2.subjects + ' ' + tr('مواد', 'matières', 'subjects') + ' • ' + lt2.cours + ' ' + tr('محاضرات', 'cours', 'lectures') + ' • ' + lt2.td + ' TD') + '</p>';
      }
      quickHtml += '<button type="button" class="card" style="text-align:start;cursor:pointer;font-family:inherit;color:inherit" data-go="' + q[0] + '">' +
        '<h3>' + esc(q[1]) + '</h3><p class="dim" style="margin:0">' + esc(q[2]) + '</p>' + lecExtra + '</button>';
    });
    quickHtml += '</div>';

    root.innerHTML =
      '<div class="page-head"><h1>' + esc(tr('أهلاً، ', 'Bonjour, ', 'Welcome, ')) + esc(p.name || tr('طالبنا العزيز', 'cher étudiant', 'dear student')) + '</h1>' +
      '<p>' + esc(p.university || '') + (p.faculty ? ' — ' + esc(p.faculty) : '') + (p.specialty ? ' • ' + esc(p.specialty) : '') + (p.level ? ' • ' + esc(p.level) : '') + '</p>' +
      (certChip ? '<p style="margin-top:8px">' + certChip + '</p>' : '') + '</div>' +
      '<h3 style="margin:4px 2px 12px">' + esc(tr('الوصول السريع', 'Accès rapide', 'Quick access')) + '</h3>' +
      quickHtml +
      '<div class="card" id="gpaCard"></div>' +
      '<footer class="app-footer dim small">' + esc(tr('جامعة جيلالي ليابس — سيدي بلعباس (UDL-SBA) • رفيق الطالب الأكاديمي', 'Université Djillali Liabès — Sidi Bel Abbès (UDL-SBA) • Rafiq Al-Talib', 'Djillali Liabes University — Sidi Bel Abbès (UDL-SBA) • Rafiq Al-Talib')) + '</footer>';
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
      '<div class="split-studio split-eq"><div class="pane">' +
      gpaTableHtml('s1', tr('السداسي الأول (S1)', 'Semestre 1 (S1)', 'Semester 1 (S1)')) +
      '</div><div class="pane">' +
      gpaTableHtml('s2', tr('السداسي الثاني (S2)', 'Semestre 2 (S2)', 'Semester 2 (S2)')) +
      '</div></div>' +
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
      if (st.compensated) debtsTxt += ' • ✅ ' + tr('تعويض — السداسي مُقتنى رغم وحدات دون 10', 'Compensation — semestre validé malgré des modules < 10', 'Compensation — semester validated despite modules < 10');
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
      (allDebts.length ? '<p class="dim small mt">' + esc(tr('وحدات في دين (أقل من 10/20):', 'Modules en dette (<10/20) :', 'Debt modules (<10/20):')) + ' ' + esc(allDebts.join('، ')) + '</p>' : '') +
      '<div class="mt"><button type="button" class="btn btn-glass" id="gpaShare">' + esc(tr('مشاركة المعدل', 'Partager la moyenne', 'Share GPA')) + '</button></div>';
    var gpaShareBtn = document.getElementById('gpaShare');
    if (gpaShareBtn) gpaShareBtn.addEventListener('click', function () {
      var txt = tr('المعدل السنوي: ', 'Moyenne annuelle : ', 'Annual average: ') + fmt2(annual) + '/20 (' + decision + ')\nS1: ' + (s1.has ? fmt2(s1.avg) : '—') + ' • S2: ' + (s2.has ? fmt2(s2.avg) : '—') + '\n' + tr('الأرصدة: ', 'Crédits : ', 'Credits: ') + (s1.creditsGot + s2.creditsGot) + '/' + (s1.creditsAll + s2.creditsAll) + (allDebts.length ? '\n' + tr('ديون: ', 'Dettes : ', 'Debts: ') + allDebts.join('، ') : '');
      shareText(tr('نتيجتي الجامعية', 'Mes résultats universitaires', 'My university results'), txt);
    });
  }

  /* ─────────────────── Branch 2: Inventor Lab (7 tools) ──────────────── */
  var inventorOutputs = {};
  /* ── Android InventorEngine port (verbatim templates, BOM, code) ─────── */
  var INV_DOMAINS = {
    energy: { long: 'الطاقة والتجديد', short: 'الطاقة' },
    agri: { long: 'الفلاحة والزراعة', short: 'الفلاحة' },
    health: { long: 'الصحة والطب', short: 'الصحة' },
    service: { long: 'الخدمات الجامعية', short: 'الخدمات' },
  };
  var INV_PROBLEMS = [
    { domain: 'energy', title: 'تدفّق حراري غير مضبوط في أجهزة ريّ الأشجار الصيفية', causes: ['هل يمكن قياس التبّخر الفعلي بدل التخمين؟', 'هل يمكن توجيه الماء نحو الجزء الجاف فقط؟', 'هل يستطيع المستخدم البت في القرار نهائياً؟'] },
    { domain: 'energy', title: 'إسراف الطاقة في إضاءة ساحات الجامعة', causes: ['هل يمكن قياس الإضاءة الطبيعية بدقة؟', 'هل يمكن تعديل الاستهلاك حسب الزحام؟', 'هل يمكن إيقاف الإضاءة عند الحاجة؟'] },
    { domain: 'agri', title: 'نقص المياه في زراعة الزيتون', causes: ['هل يمكن معرفة محتوى الرطوبة الفعلي للتربة؟', 'هل يجب ريّ كل جذع أم فقط الجاف؟', 'هل يمكن قياس صحة الأشجار آلياً؟'] },
    { domain: 'agri', title: 'تلف المحاصيل بسبب حشرات ليلية', causes: ['هل يمكن رصْد الحركة الليلية تلقائياً؟', 'هل يمكن الإنذار قبل التلف؟', 'هل يمكن توصيل الحلّ لأداة صوتية/بصرية؟'] },
    { domain: 'health', title: 'تأخّر نقل البيانات الطبية بين المراكز', causes: ['هل يمكن حفظ البيانات محلياً؟', 'هل يمكن مشاركتها بأمان؟', 'هل يمكن التعرّف على نمط الطوارئ دون إنترنت؟'] },
    { domain: 'service', title: 'سوء إدارة جداول الحصص الجامعية', causes: ['هل يمكن التقاط التعارض تلقائياً؟', 'هل يمكن رصْد التحميل لكل قاعة؟', 'هل يمكن إدارة المكتبة والقاعات بآلية واحدة؟'] },
    { domain: 'service', title: 'تأخّر كشف الإيواء وإجراءات الحجز للطلبة الجدد', causes: ['هل يمكن ترتيب الملفات قبل الطلب؟', 'هل يمكن تقديم تقرير للطلبة فوراً؟', 'هل يمكن الاتصال بالإدارات تلقائياً؟'] },
  ];
  function invDomainKey(txt) {
    var t = String(txt || '').trim().toLowerCase();
    if (!t) return '';
    if (t === 'energy' || t.indexOf('طاقة') >= 0 || t.indexOf('energy') >= 0) return 'energy';
    if (t === 'agri' || t.indexOf('فلاح') >= 0 || t.indexOf('زراع') >= 0 || t.indexOf('agri') >= 0) return 'agri';
    if (t === 'health' || t.indexOf('صحة') >= 0 || t.indexOf('طب') >= 0 || t.indexOf('health') >= 0) return 'health';
    if (t === 'service' || t.indexOf('خدمات') >= 0 || t.indexOf('جامع') >= 0 || t.indexOf('service') >= 0) return 'service';
    return '';
  }
  function invProblemsFor(txt) {
    var k = invDomainKey(txt);
    return k ? INV_PROBLEMS.filter(function (pr) { return pr.domain === k; }) : INV_PROBLEMS.slice();
  }
  function invTriz(a, b) {
    a = String(a || '').trim(); b = String(b || '').trim();
    if (!a || !b) return [];
    return [
      'الدمج العكسي (TRIZ 40): استبدال البطارية الكيميائية في «' + a + '» بأداة «' + b + '» المبنية على القياس الحراري/الضوئي بدل التخزين الثقيل.',
      'التقليل الميكانيكي (SCAMPER — Shrink): تقليل وزن «' + a + '» بنسبة 40٪ باعتماد مبادئ «' + b + '» (صغر حجم + متانة + قرب المستخدم).',
      'التحويل التدفقي (SCAMPER — Transform): تحويل «' + a + '» إلى حلقة محلية «' + b + '» تعمل دون إنترنت طالما لازم؛ تشغيل المشكلة في «' + a + '» بدون شبكة.',
    ];
  }
  function invWhatIf(concept) {
    var c = String(concept || '').trim();
    if (!c) return '';
    return 'ماذا لو كان مبدأ «' + c + '» قابلاً للعكس؟ اطرح مثالاً: «ماذا لو كانت البطارية الكيميائية تعمل على سعة مكثةفات فائقة بذات السعة؟» أو «ماذا لو كان المقياس الحراري يستخدم الصوت بدل الضوء؟» — اكتب ثلاث فرضيات قصيرة تُكسر قانون المبدأ في الوضع الدراسي ثم اذكر كيف ستُختبر عملياً.';
  }
  function invArchitecture(problem, domainTxt) {
    var p = String(problem || '').trim() || 'المشكلة المختارة';
    var k = invDomainKey(domainTxt);
    var d = (k && INV_DOMAINS[k]) ? INV_DOMAINS[k].long : 'المجال';
    return [
      ['Sensors', 'مداخل حسّاسة', 'حساسات ' + d + ' (حرارة/رطوبة/ضوء/حركة) — المدخلات الرئيسية ل «' + p + '»'],
      ['Controller', 'وحدة تحكم', 'لوحة ذكية (ESP32/Arduino) — معالجة التدفق والمقارنة بحوافّ «' + d + '»'],
      ['Actuators', 'مخرجات فعلية', 'المخرجات النهائية (مرشات/أضواء/مغيرات/تنبيهات صوتية) ل «' + p + '»'],
    ];
  }
  function invBom(domainTxt) {
    var k = invDomainKey(domainTxt);
    var sensorNote = k === 'agri' ? 'حساس هبوط/رطوبة + حرارة'
      : k === 'health' ? 'حساس حرارة/ضغط + صورة ظلية'
      : k === 'energy' ? 'حساس شدة نور + حرارة' : 'حساسات بيئية عامة';
    return [
      ['ESP32 / Arduino Nano', 'وحدة التحكم الرئيسية', 900],
      [sensorNote, 'حسّاسات الدخل', 350],
      ['لوحة توصيل + شريحة', 'اتصال (WiFi/Bluetooth)', 600],
      ['وصلات وكابلات', 'توصيل + تغذية', 200],
      ['حزمة تغذية', 'باور 3.3V/5V', 250],
    ];
  }
  function invStarterCode(language, problem) {
    var p = String(problem || '').trim() || 'المشكلة المختارة';
    var lang = String(language || '');
    if (/python/i.test(lang)) {
      return [
        '# ' + p,
        '# Rapid prototype - Python firmware (ESP32 via MicroPython)',
        'from machine import Pin, ADC',
        'import time',
        '',
        'SENSOR = ADC(Pin(0))',
        '',
        'def read_sensors():',
        '    return {"humidity": SENSOR.read_u16() / 65535.0, "temp": 0, "light": 0}',
        '',
        'def decide(sensors):',
        '    if sensors["humidity"] < 0.3:',
        '        return "trigger"   # dry -> activate irrigation / alert',
        '    return "standby"',
        '',
        'while True:',
        '    print(decide(read_sensors()))',
        '    time.sleep(1)',
      ].join('\n');
    }
    if (/scad/i.test(lang)) {
      return [
        '// ' + p,
        '// Rapid prototype - OpenSCAD 3D parametric code (case / housing)',
        '$fn = 60;',
        'color("#1a2030")',
        'difference() {',
        '  hull() { cylinder(h = 20, r = 18); cylinder(h = 20, r = 6, center = true) }',
        '}',
        'translate([0, 0, 20]) cube([36, 36, 4], center = true);',
        '// Enter your measurements:',
        '//  box_w = 10; box_h = 5; box_d = 20; body_len = 24;',
        '//  esp32_holder_w = 18; esp32_holder_h = 23;',
      ].join('\n');
    }
    return [
      '// ' + p,
      '// Rapid prototype - Arduino / ESP32 C++',
      '#include <Arduino.h>',
      '',
      '#define SENSOR 0',
      '',
      'void setup() {',
      '  Serial.begin(115200);',
      '  pinMode(SENSOR, INPUT);',
      '}',
      '',
      'void loop() {',
      '  int humidity = analogRead(SENSOR);      // 0..4095 (ESP32)',
      '  float h = humidity / 4095.0;           // normalize 0..1',
      '  // decide + act (trigger pump / buzzer when dry)',
      '  if (h < 0.35) {',
      '    digitalWrite(LED_BUILTIN, HIGH);',
      '  } else {',
      '    digitalWrite(LED_BUILTIN, LOW);',
      '  }',
      '  delay(1000);',
      '}',
    ].join('\n');
  }
  function invAgentRoom(problem, innovation) {
    var p = String(problem || '').trim() || 'المشكلة المختارة';
    var b = String(innovation || '').trim() || 'الفكرة غير محددة';
    return [
      ['المُبتكِر الحالم', '✦', 'لنصنع «' + b + '» تجربة ثلاث مرات سريعة: نسخة من المشهد حول النقطة الفعلية للمشكلة، ونسخة مُبرَّدة عن التكلفة، ونسخة تمتلك عنصر «لا شبكة». نحن نرسم سيناريو حيث لا يصل مستخدم واحد وراء أي اتصال فعلي.'],
      ['المهندس الواقعي', '⚙', 'الفكرة ممكنة بنسبة 60٪: التكلفة تحتاج تخفيض 20٪ من الحساسات، والطاقة تحتاج مراقبة قبل أن تصل إلى حدود 5V. أضف جهاز قياس استهلاك الطاقة قبل الواجهة النهائية وتحقّق مما يحدث عند إحدى الحواف (الدفء/الرطوبة القصوى).'],
      ['المُنتقِد / محامي الشيطان', '⚠', 'لماذا يعتمد على شبكة خارجية؟ ماذا لو صار الاتصال معطلاً؟ اختبر نقطة تعقّبها: تغطية البيئة الصحراوية، درجة الحرارة الفعلية، عمر البطارية، وشاشة العرض. اقترح ادخال «offline-first» تأسيسياً.'],
    ];
  }
  function invStressScore(cost, power, size) {
    function clamp01(x) { return x > 1 ? 1 : x; }
    var c = clamp01((num(cost, 0) || 0) / 5000.0);
    var pp = clamp01((num(power, 0) || 0) / 50.0);
    var s = clamp01((num(size, 0) || 0) / 20.0);
    var v = 100.0 - 30.0 * c - 25.0 * pp - 20.0 * s;
    return v < 0 ? 0 : (v > 100 ? 100 : v);
  }
  function invPriorArt(innovation, domain) {
    var i = String(innovation || '').trim();
    if (!i) return ['حدد فكرة الابتكار أولاً لتحليل الجِدّة.'];
    return [
      'ميزة التقنية: دمج «' + i + '» مع نقطة محلية غير مرتبطة بالإنترنت («off-first») لتسريع الاستخدام بين الطلبة.',
      'ميزة الأداء: تقليل استهلاك الطاقة بنسبة 40–50٪ مقارنة بالحلول التقليدية في المجال «' + String(domain || '').trim() + '».',
      'ميزة التكلفة: اعتماد مكوّنات مستهلكة رخيصة (ESP32/حساسات) بدل الشرائح الباهظة.',
    ];
  }
  function invClaims(title, field, problem, innovation) {
    var t = String(title || '').trim() || ('جهاز ابتكار لمواجهة «' + (String(problem || '').trim() || 'المشكلة') + '»');
    var f = String(field || '').trim() || 'التقنية الابتكارية';
    var p = String(problem || '').trim() || 'المشكلة الواقعية';
    var i = String(innovation || '').trim() || 'تطبيقات قابلة للنقل دون إنترنت';
    return [
      'جهاز ابتكار «' + t + '» يعتمد على المجال «' + f + '» لحل مشكلة «' + p + '»',
      'الميزة التقنية: دمج حسّاسات بيئية مع وحدة تحكم ذكية تعمل دون شبكة (off-first)',
      'الابتكار المقدَّم: «' + i + '»',
      'تطبيق عملي: أحياء جامعة جيلالي ليابس والبلديات المجاورة',
    ];
  }
  function invLegalFields(title, field, problem, innovation, description) {
    var t = String(title || '').trim() || ('جهاز ابتكار لمواجهة «' + (String(problem || '').trim() || 'المشكلة') + '»');
    var p = String(problem || '').trim() || 'المشكلة الواقعية';
    var i = String(innovation || '').trim() || 'تطبيقات قابلة للنقل دون إنترنت';
    var fTxt = String(field || '').trim();
    var dTxt = String(description || '').trim();
    return [
      ['عنوان الاختراع', t],
      ['المجال التقني', fTxt || ('التقنية الابتكارية — ' + p)],
      ['المشكلة التقنية', p],
      ['الوصف التقني', dTxt || ('«' + i + '»: جهاز إلكتروني هجين يعتمد على حساسات بيئية ووحدة تحكم ذكية (off-first) لمعالجة المشكلة في الظرف الفعلي دون شبكة.')],
      ['الابتكار', i],
    ];
  }

  var TOOLS = [
    {
      id: 'problems', ar: 'صائد المشكلات', fr: 'Chasseur de problèmes', en: 'Problem Hunter',
      fields: [
        ['domain', tr('المجال (طاقة/فلاحة/صحة/خدمات — فارغ = الكل)', 'Domaine (énergie/agriculture/santé/services — vide = tous)', 'Field (energy/agriculture/health/services — blank = all)'), tr('مثال: الفلاحة', 'Ex. agriculture', 'E.g. agriculture')],
      ],
      buildPrompt: function (v) {
        return 'أنت صائد مشكلات ابتكار جامعي (أوفلاين أولاً). اعرض مشكلات حقيقية موثقة في المجال: ' + (v.domain || 'كل المجالات') + ' — لكل مشكلة: عنوان واضح + 3 أسئلة أسباب جذرية قابلة للقياس. اكتب بـ' + langName() + ' مع عناوين واضحة.';
      },
      offline: function (v) {
        var list = invProblemsFor(v.domain);
        var out = tr('# صائد المشكلات\n', '# Chasseur de problèmes\n', '# Problem Hunter\n');
        list.forEach(function (pr, i) {
          out += '\n' + (i + 1) + ') [' + INV_DOMAINS[pr.domain].short + '] ' + pr.title + '\n';
          pr.causes.forEach(function (c) { out += '   - ' + c + '\n'; });
        });
        return out;
      },
    },
    {
      id: 'triz', ar: 'TRIZ / SCAMPER', fr: 'TRIZ / SCAMPER', en: 'TRIZ / SCAMPER',
      fields: [
        ['fieldA', tr('المجال/المنتج الأول', 'Premier domaine/produit', 'First field/product'), tr('مثال: أنظمة الري بالتنقيط', 'Ex. irrigation goutte-à-goutte', 'E.g. drip irrigation')],
        ['fieldB', tr('المجال/المبدأ الثاني', 'Second domaine/principe', 'Second field/principle'), tr('مثال: الألواح الشمسية', 'Ex. panneaux solaires', 'E.g. solar panels')],
      ],
      buildPrompt: function (v) {
        return 'طبّق منهجية TRIZ وSCAMPER لدمج مجالين: «' + v.fieldA + '» و«' + v.fieldB + '». اقترح 3 أفكار ابتكارية غير بديهية قابلة للبراءة (الدمج العكسي، التقليل، التحويل)، مع شرح كل فكرة في سطرين. اكتب بـ' + langName() + '.';
      },
      offline: function (v) {
        var ideas = invTriz(v.fieldA, v.fieldB);
        if (!ideas.length) return tr('أدخل المجالين معاً لتوليد أفكار TRIZ/SCAMPER.', 'Renseigne les deux domaines pour générer les idées TRIZ/SCAMPER.', 'Enter both fields to generate TRIZ/SCAMPER ideas.');
        return tr('# أفكار TRIZ / SCAMPER\n', '# Idées TRIZ / SCAMPER\n', '# TRIZ / SCAMPER ideas\n') + ideas.map(function (x, i) { return (i + 1) + ') ' + x; }).join('\n');
      },
    },
    {
      id: 'whatif', ar: 'ماذا لو؟', fr: 'Et si… ?', en: 'What-If',
      fields: [
        ['concept', tr('الفكرة/المبدأ', 'Concept/principe', 'Concept/principle'), tr('مثال: مكثفات فائقة بدل البطارية', 'Ex. supercondensateurs au lieu de batterie', 'E.g. supercapacitors instead of batteries')],
      ],
      buildPrompt: function (v) {
        return 'استخدم محرك ماذا لو لتفكيك مبدأ: «' + v.concept + '». اعكس المبدأ، اقترح مثالين عكسيين، ثم اكتب 3 فرضيات قصيرة تكسر قانون المبدأ في الوضع الدراسي مع كيفية اختبار كل فرضية عملياً. اكتب بـ' + langName() + '.';
      },
      offline: function (v) {
        var t = invWhatIf(v.concept);
        if (!t) return tr('أدخل فكرة/مبدأ أولاً.', 'Saisis d’abord un concept/principe.', 'Enter a concept/principle first.');
        return tr('# ماذا لو؟\n', '# Et si… ?\n', '# What-If\n') + t;
      },
    },
    {
      id: 'studio', ar: 'استوديو النمذجة السريعة', fr: 'Studio de prototypage rapide', en: 'Rapid Prototyping Studio',
      fields: [
        ['problem', tr('المشكلة', 'Problème', 'Problem'), tr('المشكلة المختارة…', 'Problème choisi…', 'Chosen problem…')],
        ['domain', tr('المجال (طاقة/فلاحة/صحة/خدمات)', 'Domaine', 'Field'), tr('مثال: الفلاحة', 'Ex. agriculture', 'E.g. agriculture')],
        ['language', tr('لغة الكود (Arduino/Python/OpenSCAD)', 'Langage (Arduino/Python/OpenSCAD)', 'Code language (Arduino/Python/OpenSCAD)'), 'Arduino'],
      ],
      buildPrompt: function (v) {
        return 'أنت مهندس نماذج أولية سريعة. للمشكلة: «' + v.problem + '» في المجال: ' + v.domain + ' قدّم: 1) معمارية (Sensors/Controller/Actuators)، 2) قائمة مكونات BOM مع أسعار تقديرية بالدينار، 3) كود بداية بـ' + (v.language || 'Arduino') + '. اكتب بـ' + langName() + '.';
      },
      offline: function (v) {
        var out = tr('# استوديو النمذجة — المعمارية وقائمة المكونات والكود\n', '# Studio de prototypage — architecture, BOM et code\n', '# Prototyping Studio — architecture, BOM & starter code\n');
        invArchitecture(v.problem, v.domain).forEach(function (b) {
          out += '\n[' + b[0] + ' — ' + b[1] + '] ' + b[2] + '\n';
        });
        out += '\n## BOM\n';
        var total = 0;
        invBom(v.domain).forEach(function (row) {
          total += row[2];
          out += '- ' + row[0] + ' (' + row[1] + '): ' + row[2] + ' DZD\n';
        });
        out += tr('المجموع التقديري: ', 'Total estimé : ', 'Estimated total: ') + total + ' DZD\n';
        out += '\n## ' + tr('كود البداية', 'Code de départ', 'Starter code') + ' (' + (v.language || 'Arduino') + ')\n```\n' + invStarterCode(v.language, v.problem) + '\n```';
        return out;
      },
    },
    {
      id: 'team', ar: 'غرفة الفريق (3 وكلاء)', fr: 'Salle d’équipe (3 agents)', en: 'Agent Room (3 agents)',
      fields: [
        ['problem', tr('المشكلة', 'Problème', 'Problem'), tr('المشكلة الأساسية…', 'Problème central…', 'Core problem…')],
        ['innovation', tr('الابتكار المقترح', 'Innovation proposée', 'Proposed innovation'), tr('الفكرة المقترحة…', 'Idée proposée…', 'Proposed idea…')],
      ],
      buildPrompt: function (v) {
        return 'أنت مدير جلسة عصف ذهني بثلاثة وكلاء (حالم، مهندس واقعي، منتقد/محامي شيطان) حول المشكلة: «' + v.problem + '» والابتكار: «' + v.innovation + '». لكل وكيل: منظوره في فقرة قصيرة عملية (تكلفة/طاقة/شبكة/بيئة). اكتب بـ' + langName() + '.';
      },
      offline: function (v) {
        return tr('# غرفة الفريق\n', '# Salle d’équipe\n', '# Agent Room\n') + invAgentRoom(v.problem, v.innovation).map(function (a) {
          return '\n' + a[1] + ' ' + a[0] + ':\n' + a[2];
        }).join('\n');
      },
    },
    {
      id: 'simulation', ar: 'مختبر المحاكاة والجدوى', fr: 'Labo de simulation & faisabilité', en: 'Simulation & Feasibility Lab',
      fields: [
        ['innovation', tr('الابتكار', 'Innovation', 'Innovation'), tr('وصف الابتكار…', 'Description de l’innovation…', 'Innovation description…')],
        ['domain', tr('المجال', 'Domaine', 'Field'), tr('مثال: الصحة', 'Ex. santé', 'E.g. health')],
        ['cost', tr('التكلفة التقديرية (دج — حتى 5000)', 'Coût estimé (DA — max 5000)', 'Estimated cost (DZD — up to 5000)'), '2500'],
        ['power', tr('الاستهلاك (حتى 50)', 'Consommation (max 50)', 'Power draw (up to 50)'), '20'],
        ['size', tr('الحجم (حتى 20)', 'Taille (max 20)', 'Size (up to 20)'), '10'],
      ],
      buildPrompt: function (v) {
        return 'قيّم جدوى الابتكار: «' + v.innovation + '» في المجال: ' + v.domain + ' (تكلفة ' + v.cost + ' دج، استهلاك ' + v.power + '، حجم ' + v.size + '). احسب درجة جدوى 0–100 مع تعليل، ثم اذكر 3 مزايا تميّز الفكرة عن الأسبقية (جِدّة تقنية/أداء/تكلفة). اكتب بـ' + langName() + '.';
      },
      offline: function (v) {
        var score = Math.round(invStressScore(v.cost, v.power, v.size) * 10) / 10;
        var verdict = score >= 75 ? tr('ممتاز — الجدوى مرتفعة', 'Excellent — faisabilité élevée', 'Excellent — high feasibility')
          : score >= 50 ? tr('جيد — قابل للتطوير', 'Bon — perfectible', 'Good — improvable')
          : score >= 25 ? tr('متوسط — حسّن العامل الأضعف', 'Moyen — améliore le facteur faible', 'Average — improve the weakest factor')
          : tr('حرج — أعد التفكير في التكلفة/الطاقة/الحجم', 'Critique — repense coût/énergie/taille', 'Critical — rethink cost/power/size');
        return tr('# مختبر المحاكاة\n', '# Labo de simulation\n', '# Simulation Lab\n') +
          tr('درجة الجدوى: ', 'Score de faisabilité : ', 'Feasibility score: ') + score + '/100 — ' + verdict + '\n\n' +
          tr('## التميّز عن الأسبقية (Prior Art)\n', '## Différenciation (art antérieur)\n', '## Prior-art differentiation\n') +
          invPriorArt(v.innovation, v.domain).map(function (x, i) { return (i + 1) + ') ' + x; }).join('\n');
      },
    },
    {
      id: 'inapi', ar: 'صياغة براءة INAPI / ONDA', fr: 'Rédaction de brevet INAPI / ONDA', en: 'INAPI / ONDA Patent Drafting',
      fields: [
        ['title', tr('عنوان الاختراع', 'Titre de l’invention', 'Invention title'), tr('عنوان الجهاز/الابتكار…', 'Titre du dispositif…', 'Device/invention title…')],
        ['field', tr('المجال التقني', 'Domaine technique', 'Technical field'), tr('المجال…', 'Domaine…', 'Field…')],
        ['problem', tr('المشكلة التقنية', 'Problème technique', 'Technical problem'), tr('المشكلة…', 'Problème…', 'Problem…')],
        ['innovation', tr('الابتكار', 'Innovation', 'Innovation'), tr('جوهر الابتكار…', 'Cœur de l’innovation…', 'Core innovation…')],
        ['description', tr('الوصف (اختياري)', 'Description (optionnel)', 'Description (optional)'), tr('وصف تنفيذي…', 'Description exécutive…', 'Executive description…')],
      ],
      buildPrompt: function (v) {
        return 'صِغ مسودة براءة INAPI/ONDA للاختراع: «' + v.title + '» في المجال: ' + v.field + ' تعالج المشكلة: ' + v.problem + ' بابتكار: ' + v.innovation + '. قدّم: ادعاءات مرقمة (claims) + حقول المستند القانوني (عنوان/مجال/مشكلة/وصف/ابتكار). اكتب بـ' + langName() + '.';
      },
      offline: function (v) {
        var out = tr('# مسودة براءة INAPI / ONDA\n', '# Brouillon de brevet INAPI / ONDA\n', '# INAPI / ONDA patent draft\n');
        out += '\n## ' + tr('الادعاءات', 'Revendications', 'Claims') + '\n';
        invClaims(v.title, v.field, v.problem, v.innovation).forEach(function (c, i) { out += (i + 1) + '. ' + c + '\n'; });
        out += '\n## ' + tr('الحقول القانونية', 'Champs juridiques', 'Legal fields') + '\n';
        invLegalFields(v.title, v.field, v.problem, v.innovation, v.description).forEach(function (pr) {
          out += '- ' + pr[0] + ': ' + pr[1] + '\n';
        });
        return out;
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
      '<div class="card"><h3>' + esc(tr('قراءة صورة (سبورة/مخطط)', 'Lire une photo (tableau/schéma)', 'Read a photo (whiteboard/diagram)')) + '</h3>' +
      '<button type="button" class="btn btn-glass" id="invPhotoBtn">📷 ' + esc(tr('تصوير / رفع صورة محاضرة أو مخطط', 'Photo du cours / schéma', 'Photo of lecture / diagram')) + '</button>' +
      '<input type="file" id="invPhoto" accept="image/*" capture="environment" hidden><div id="invPhotoPrev"></div></div>' +
      TOOLS.map(toolCardHtml).join('');

    var invPhotoBtn = $('#invPhotoBtn'), invPhotoIn = $('#invPhoto');
    if (invPhotoBtn && invPhotoIn) invPhotoBtn.addEventListener('click', function () { invPhotoIn.click(); });
    if (invPhotoIn) invPhotoIn.addEventListener('change', function () {
      var f = invPhotoIn.files && invPhotoIn.files[0];
      invPhotoIn.value = '';
      if (!f) return;
      compressImageFileMeta(f, 1280, 0.82).then(function (meta) {
        showUploadPreview($('#invPhotoPrev'), meta, meta.dataUri,
          function () { invPhotoIn.click(); },
          function () { invPhotoIn.value = ''; });
      }).catch(function () {});
      toast(tr('جارٍ قراءة الصورة…', 'Lecture de l’image…', 'Reading image…'), 'ok');
      withLoadingSpinner(invPhotoBtn, invPhotoBtn.closest('.card'), function () {
      return photoTextFromFile(f).then(function (txt) {
        if (!txt) { toast(tr('لم يُستخرج نص من الصورة', 'Aucun texte extrait de l’image', 'No text extracted from image'), 'err'); return; }
        var target = document.querySelector('#tool-studio [data-k="problem"]') || document.querySelector('#inventorRoot [data-k="problem"]');
        if (target) target.value = txt;
        else createDeckFromText(tr('صورة مخترع', 'Photo inventeur', 'Inventor photo'), txt);
        toast(tr('تمت إضافة النص المستخرج ✓', 'Texte extrait ajouté ✓', 'Extracted text added ✓'), 'ok');
      }).catch(function () {
        toast(tr('تعذّرت قراءة الصورة (OCR/AI) — حاول مجدداً', 'Échec OCR/IA — réessaie', 'Could not read image (OCR/AI) — try again'), 'err');
      });
      }, tr('جاري تحليل الصورة...', 'Analyse de l’image...', 'Analyzing image...'));
    });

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
        setOutText(out, text);
        out.hidden = false;
        inventorOutputs[tool.id] = text;
        deckBtn.disabled = false;
      }
      var offBtn = document.querySelector('[data-tool-offline="' + tool.id + '"]');
      offBtn.addEventListener('click', function () {
        var v = readValues();
        withLoadingSpinner(offBtn, out, function () {
          show(tool.id === 'trl' ? tool.offline(v, readChecks()) : tool.offline(v));
          return Promise.resolve();
        }, tr('جاري المعالجة...', 'Traitement en cours...', 'Processing...'));
      });
      var aiBtn = document.querySelector('[data-tool-ai="' + tool.id + '"]');
      aiBtn.addEventListener('click', function () {
        var v = readValues();
        withLoadingSpinner(aiBtn, out, function () {
          return generateFlow(out,
            tr('جارٍ توليد بالذكاء الاصطناعي…', 'Génération IA…', 'Generating with AI…'),
            function () { return window.RafiqAI.chat(tool.buildPrompt(v, readChecks())); },
            function () { return tool.id === 'trl' ? tool.offline(v, readChecks()) : tool.offline(v); },
            aiBtn
          ).then(function () {
            if (out.textContent && out.textContent.indexOf('جارٍ') !== 0) {
              inventorOutputs[tool.id] = out.textContent;
              out.hidden = false;
              deckBtn.disabled = false;
            }
          });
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
      '<button type="button" class="btn btn-glass" id="acPhotoBtn">📷 ' + esc(tr('تصوير / رفع صورة محاضرة أو مخطط', 'Photo du cours / schéma', 'Photo of lecture / diagram')) + '</button>' +
      '<input type="file" id="acPhoto" accept="image/*" capture="environment" hidden>' +
      '</div>' +
      '<div id="acPhotoPrev"></div>' +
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
    var acPhotoBtn = $('#acPhotoBtn'), acPhotoIn = $('#acPhoto');
    if (acPhotoBtn && acPhotoIn) acPhotoBtn.addEventListener('click', function () { acPhotoIn.click(); });
    if (acPhotoIn) acPhotoIn.addEventListener('change', function () {
      var f = acPhotoIn.files && acPhotoIn.files[0];
      acPhotoIn.value = '';
      if (!f) return;
      compressImageFileMeta(f, 1280, 0.82).then(function (meta) {
        showUploadPreview($('#acPhotoPrev'), meta, meta.dataUri,
          function () { acPhotoIn.click(); },
          function () { acPhotoIn.value = ''; });
      }).catch(function () {});
      toast(tr('جارٍ قراءة الصورة…', 'Lecture de l’image…', 'Reading image…'), 'ok');
      withLoadingSpinner(acPhotoBtn, $('#acSummary'), function () {
      return photoTextFromFile(f).then(function (txt) {
        if (!txt) { toast(tr('لم يُستخرج نص من الصورة', 'Aucun texte extrait de l’image', 'No text extracted from image'), 'err'); return; }
        var ta = $('#acLecture');
        ta.value = (ta.value ? ta.value.replace(/\s+$/, '') + '\n' : '') + txt;
        ta.dispatchEvent(new Event('input', { bubbles: true }));
        toast(tr('تمت إضافة النص المستخرج للمحاضرة ✓', 'Texte extrait ajouté au cours ✓', 'Extracted text added to lecture ✓'), 'ok');
      }).catch(function () {
        toast(tr('تعذّرت قراءة الصورة (OCR/AI) — حاول مجدداً', 'Échec OCR/IA — réessaie', 'Could not read image (OCR/AI) — try again'), 'err');
      });
      }, tr('جاري تحليل الصورة...', 'Analyse de l’image...', 'Analyzing image...'));
    });
    function setSummary(text) {
      var s = $('#acSummary');
      acadState.summary = text;
      setOutText(s, text);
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
      withLoadingSpinner(this, $('#acSummary'), function () {
        setSummary(offlineSummarize(t));
        return Promise.resolve();
      }, tr('جاري المعالجة...', 'Traitement en cours...', 'Processing...'));
    });
    $('#acSumAi').addEventListener('click', function () {
      var t = lectureText();
      if (!t) { toast(tr('الصق نص المحاضرة أولاً', 'Colle d’abord le texte du cours', 'Paste the lecture text first'), 'err'); return; }
      var out = $('#acSummary'); out.hidden = false;
      var sumBtn = this;
      withLoadingSpinner(sumBtn, out, function () {
        return generateFlow(out, tr('جارٍ التلخيص بالذكاء الاصطناعي…', 'Résumé IA…', 'AI summarizing…'),
          function () {
            return window.RafiqAI.chat('لخّص المحاضرة التالية في نقاط مركزة قصيرة مع الحفاظ على المصطلحات الأساسية. اكتب بـ' + langName() + ':\n\n' + t);
          },
          function () { return offlineSummarize(t); }, sumBtn)
          .then(function (text) { setSummary(text || out.textContent); });
      });
    });
    function renderFlashcards(cards) {
      acadState.flashcards = cards;
      var box = $('#acCardsBox');
      if (!cards.length) { box.innerHTML = '<p class="dim">' + esc(tr('لا بطاقات بعد — لخّص أولاً.', 'Aucune carte — résume d’abord.', 'No cards yet — summarize first.')) + '</p>'; return; }
      box.innerHTML = '<h4>' + esc(tr('بطاقات تعليمية (انقر للقلب)', 'Flashcards (clique pour retourner)', 'Flashcards (click to flip)')) + '</h4>' +
        (('wakeLock' in navigator) ? '<div class="row gap mt"><button type="button" class="btn btn-glass wake-btn' + (wakeOn ? ' on' : '') + '" id="acWake">' + esc(tr('إبقاء الشاشة مضيئة أثناء المذاكرة', 'Garder l’écran allumé pendant l’étude', 'Keep screen awake while studying')) + '</button></div>' : '') +
        '<div class="flash-grid">' +
        cards.map(function (c) {
          return '<div class="flashcard" tabindex="0"><div class="flash-inner"><div class="flash-face">' + esc(c.q) + '</div><div class="flash-face flash-back">' + esc(c.a) + '</div></div></div>';
        }).join('') + '</div>';
      $$('.flashcard', box).forEach(function (el) {
        el.addEventListener('click', function () { el.classList.toggle('flipped'); if (wakeOn) acquireWake(); });
      });
      var acWakeBtn = $('#acWake');
      if (acWakeBtn) acWakeBtn.addEventListener('click', function () {
        setWakeOn(!wakeOn);
        acWakeBtn.classList.toggle('on', wakeOn);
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
      var mcqBtn = this;
      var box = $('#acMcqBox');
      withLoadingSpinner(mcqBtn, box, function () {
        if (aiReady()) {
          box.innerHTML = '<p class="dim">' + esc(tr('جارٍ توليد الأسئلة بالذكاء الاصطناعي…', 'Génération des questions par IA…', 'Generating questions with AI…')) + '</p>';
          return window.RafiqAI.chat('من الملخص التالي أنشئ 5 أسئلة اختيار من متعدد بصيغة JSON فقط: [{"q":"...","options":["...","...","...","..."],"correct":0}] حيث correct رقم الإجابة الصحيحة. اكتب بـ' + langName() + ':\n\n' + acadState.summary)
            .then(function (txt) {
              var arr = extractJsonArray(txt);
              if (arr && arr.length && arr[0].options && arr[0].options.length >= 2) renderMcqs(arr.slice(0, 6));
              else renderMcqs(offlineMcqs(acadState.summary));
            })
            .catch(function () { renderMcqs(offlineMcqs(acadState.summary)); });
        }
        renderMcqs(offlineMcqs(acadState.summary));
        return Promise.resolve();
      });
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
      '<button type="button" class="btn btn-primary" id="ltDoc" disabled>' + esc(tr('تصدير Word (.doc)', 'Exporter Word (.doc)', 'Export Word (.doc)')) + '</button>' +
      '<button type="button" class="btn btn-glass" id="ltShare" disabled>' + esc(tr('مشاركة', 'Partager', 'Share')) + '</button>' +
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
        withLoadingSpinner(startBtn, box, function () { return window.RafiqAI.chat(compPrompt(spec), { maxTokens: 3000 }).then(function (txt) {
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
      });
      } else {
        withLoadingSpinner(startBtn, box, function () { startComp(compOfflinePool(spec), 'offline'); return Promise.resolve(); });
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
      var ltBtn = this;
      withLoadingSpinner(ltBtn, $('#ltOut'), function () {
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
      $('#ltDoc').disabled = false;
      $('#ltShare').disabled = false;
      return Promise.resolve();
      }, tr('جاري إنشاء الرسالة...', 'Génération de la lettre...', 'Generating letter...'));
    });
    $('#ltCopy').addEventListener('click', function () { if (ltLast) copyText(ltLast); });
    $('#ltDoc').addEventListener('click', function () {
      if (!ltLast) return;
      downloadDoc(ltKind === 'req' ? 'internship-request' : 'motivation-letter',
        tr('رسالة رسمية', 'Lettre officielle', 'Official letter'), ltLast);
    });
    $('#ltShare').addEventListener('click', function () {
      if (ltLast) shareText(tr('رسالة رسمية', 'Lettre officielle', 'Official letter'), ltLast);
    });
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
        'J’ai l’honneur de solliciter un stage au sein de votre ' + (f.dept || 'service') + ', dans le cadre de ma formation à ' + (p.university || 'l’université Djillali Liabès de Sidi Bel Abbès') + (p.faculty ? ' (' + p.faculty + ')' : '') + '.' + (f.dates ? '\nLa période souhaitée est : ' + f.dates + '.' : '') + '\n\n' +
        'Je suis ' + who + '. Ce stage me permettra d’appliquer mes acquis théoriques et de découvrir vos méthodes de travail, en participant activement aux missions qui me seront confiées.\n\n' +
        'Dans l’attente de votre accord, veuillez agréer, Monsieur le Directeur, l’expression de ma haute considération.\n\n' + who;
    }
    if (lang() === 'en') {
      return 'Algeria, ' + today + '\n\nTo the Manager\n' + org + (f.dept ? '\nDepartment: ' + f.dept : '') + '\n\nSubject: Internship request' + (f.subject ? ' — ' + f.subject : '') + '\n\nDear Sir/Madam,\n\n' +
        'I would like to request an internship within your ' + (f.dept || 'department') + ', as part of my studies at ' + (p.university || 'Djillali Liabes University of Sidi Bel Abbès') + (p.faculty ? ' (' + p.faculty + ')' : '') + '.' + (f.dates ? '\nPreferred period: ' + f.dates + '.' : '') + '\n\n' +
        'I am ' + who + '. This internship will allow me to apply my theoretical knowledge and learn your work methods by actively contributing to assigned tasks.\n\n' +
        'Thank you for your kind consideration.\n\nSincerely,\n' + who;
    }
    return 'الجزائر، في ' + today + '\n\nإلى السيد مدير المؤسسة\n' + org + (f.dept ? '\nالمصلحة: ' + f.dept : '') + '\n\nالموضوع: طلب تربص' + (f.subject ? ' — ' + f.subject : '') + '\n\nالسلام عليكم ورحمة الله وبركاته،\n\n' +
      'يشرفني أن أتقدم إلى سيادتكم بهذا الطلب قصد الاستفادة من تربص تطبيقي بمؤسستكم' + (f.dept ? ' بمصلحة ' + f.dept : '') + '، وذلك في إطار تكويني بـ' + (p.university || 'جامعة جيلالي ليابس — سيدي بلعباس') + (p.faculty ? ' (' + p.faculty + ')' : '') + '.' + (f.dates ? '\nالفترة المرغوبة: ' + f.dates + '.' : '') + '\n\n' +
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
        'Étudiant(e) en ' + (p.specialty || 'formation universitaire') + ' à ' + (p.university || 'l’université Djillali Liabès de Sidi Bel Abbès') + ', je souhaite vivement rejoindre votre équipe pour le poste/stage : ' + subj + '.' + (f.dates ? ' Je suis disponible : ' + f.dates + '.' : '') + '\n\n' +
        'Ma formation m’a donné des bases solides et une réelle motivation à apprendre vos méthodes. Sérieux(se), rigoureux(se) et motivé(e), je saurai m’intégrer rapidement et contribuer efficacement.\n\n' +
        'Je serais honoré(e) de vous rencontrer pour vous en dire davantage. Dans l’attente, recevez mes salutations distinguées.\n\n' + who;
    }
    if (lang() === 'en') {
      return 'Algeria, ' + today + '\n\nTo\n' + org + (f.dept ? '\nDepartment: ' + f.dept : '') + '\n\nSubject: Motivation letter — ' + subj + '\n\nDear Sir/Madam,\n\n' +
        'A ' + (p.level || 'university') + ' student in ' + (p.specialty || 'my field') + ' at ' + (p.university || 'Djillali Liabes University of Sidi Bel Abbès') + ', I am highly motivated to join your team for: ' + subj + '.' + (f.dates ? ' Availability: ' + f.dates + '.' : '') + '\n\n' +
        'My studies gave me solid foundations and a genuine drive to learn your methods. Serious, rigorous and motivated, I will integrate quickly and contribute effectively.\n\n' +
        'I would be honored to meet you in person. Thank you for your consideration.\n\nSincerely,\n' + who;
    }
    return 'الجزائر، في ' + today + '\n\nإلى السيد\n' + org + (f.dept ? '\nالمصلحة: ' + f.dept : '') + '\n\nالموضوع: رسالة تحفيزية — ' + subj + '\n\nالسلام عليكم ورحمة الله وبركاته،\n\n' +
      'أنا ' + who + ' بـ' + (p.university || 'جامعة جيلالي ليابس — سيدي بلعباس') + '، وأرغب بشدة في الانضمام إلى فريقكم بخصوص: ' + subj + '.' + (f.dates ? ' فترة توفري: ' + f.dates + '.' : '') + '\n\n' +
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

      '<div class="split-studio"><div class="pane pane-sticky"><div class="card"><h3>' + esc(tr('قائمة تحقق المرسوم 1275', 'Checklist décret 1275', 'Decree 1275 checklist')) + '</h3>' +
      '<div class="bar" style="margin:8px 0 12px"><i style="width:' + pct + '%"></i></div>' +
      '<p class="dim small">' + doneCount + '/' + CHECK1275.length + ' — ' + pct + '%</p>' +
      CHECK1275.map(function (c, i) {
        return '<label class="check-row"><input type="checkbox" data-chk1275="' + i + '"' + (state.checklist1275[i] ? ' checked' : '') + '><span>' + esc(c) + '</span></label>';
      }).join('') + '</div></div><div class="pane"><div class="card"><div class="row gap" style="justify-content:space-between"><h3 style="margin:0">' +
      esc(tr('نموذج العمل التجاري BMC — 9 كتل', 'Business Model Canvas — 9 blocs', 'Business Model Canvas — 9 blocks')) + '</h3>' +
      '<button type="button" class="btn btn-primary" id="bmcToDeck">' + esc(tr('تصدير إلى مُعرِض', 'Exporter vers Présentateur', 'Export to Presenter')) + '</button>' +
      '<button type="button" class="btn btn-glass" id="bmcPptx">' + esc(tr('تصدير PowerPoint (.pptx)', 'Exporter PowerPoint (.pptx)', 'Export PowerPoint (.pptx)')) + '</button>' +
      '<button type="button" class="btn btn-glass" id="bmcPng">' + esc(tr('تصدير صور (PNG)', 'Exporter images (PNG)', 'Export images (PNG)')) + '</button>' +
      '<button type="button" class="btn btn-glass" id="bmcDoc">' + esc(tr('تصدير Word (.doc)', 'Exporter Word (.doc)', 'Export Word (.doc)')) + '</button></div>' +
      '<div class="bmc-grid mt">' +
      BMC_BLOCKS.map(function (b) {
        return '<div class="card bmc-block" style="margin:0"><h4>' + esc(b[1]) + '</h4>' +
          '<textarea class="glass-input" data-bmc="' + b[0] + '" placeholder="' + esc(tr('اكتب هنا…', 'Écris ici…', 'Write here…')) + '">' + esc(state.bmc[b[0]] || '') + '</textarea></div>';
      }).join('') +
      '</div></div></div></div>' +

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
    var bmcPptxBtn = $('#bmcPptx');
    if (bmcPptxBtn) bmcPptxBtn.addEventListener('click', function () {
      var tmpDeck = {
        name: tr('نموذج BMC — مشروع 1275', 'Canvas BMC — Projet 1275', 'BMC Canvas — 1275 Project'),
        slides: BMC_BLOCKS.map(function (b) { return { type: 'text', title: b[1], subtitle: '', notes: '', body: state.bmc[b[0]] || '' }; }),
      };
      exportDeckPptx(tmpDeck);
    });
    var bmcPngBtn = $('#bmcPng');
    if (bmcPngBtn) bmcPngBtn.addEventListener('click', function () {
      exportDeckPng({
        name: tr('نموذج BMC — مشروع 1275', 'Canvas BMC — Projet 1275', 'BMC Canvas — 1275 Project'),
        slides: BMC_BLOCKS.map(function (b) { return { type: 'text', title: b[1], subtitle: '', notes: '', body: state.bmc[b[0]] || '' }; }),
      });
    });
    var bmcDocBtn = $('#bmcDoc');
    if (bmcDocBtn) bmcDocBtn.addEventListener('click', function () {
      downloadDoc({
        name: tr('نموذج BMC — مشروع 1275', 'Canvas BMC — Projet 1275', 'BMC Canvas — 1275 Project'),
        slides: BMC_BLOCKS.map(function (b) { return { type: 'text', title: b[1], subtitle: '', notes: '', body: state.bmc[b[0]] || '' }; }),
      });
    });
    $('#bmcToDeck').addEventListener('click', function () {
      var slides = BMC_BLOCKS.map(function (b) {
        return { type: 'text', title: b[1], subtitle: '', notes: '', body: state.bmc[b[0]] || '' };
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
    $('#juryGen').addEventListener('click', function () {
      withLoadingSpinner(this, $('#juryOut'), function () {
        startJuryPractice(juryOffline());
        return Promise.resolve();
      }, tr('جاري المعالجة...', 'Traitement en cours...', 'Processing...'));
    });
    $('#juryAi').addEventListener('click', function () {
      var out = $('#juryOut');
      var name = $('#juryName').value.trim(), prob = $('#juryProblem').value.trim();
      var sol = $('#jurySol').value.trim(), mkt = $('#juryMarket').value.trim();
      var juryBtn = this;
      withLoadingSpinner(juryBtn, out, function () {
        return generateFlow(out, tr('جارٍ توليد أسئلة اللجنة بالذكاء الاصطناعي…', 'Génération des questions du jury par IA…', 'Generating jury questions with AI…'),
          function () {
            return window.RafiqAI.chat('أنت لجنة مناقشة جامعية صارمة. أنشئ 8 أسئلة مناقشة ذكية لمشروع «' + name + '» يحل مشكلة: ' + prob + '، بحل مقترح: ' + sol + '، في سوق: ' + mkt + '. أعد JSON فقط: ["سؤال1","سؤال2",...] واكتب بـ' + langName() + '.');
          },
          function () { return juryOffline().join('\n'); }, juryBtn)
          .then(function () {
            var arr = extractJsonArray(out.textContent);
            if (arr && arr.length && typeof arr[0] === 'string') startJuryPractice(arr.slice(0, 10));
            else startJuryPractice(juryOffline());
          });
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
      slides.push({ type: 'text', title: title || (tr('شريحة ', 'Diapo ', 'Slide ') + (i + 1)), subtitle: '', notes: '', body: body === title ? '' : body });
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
    var h = '<h2>' + esc(slide.title || '') + '</h2>' +
      (slide.subtitle ? '<div class="ssub">' + esc(slide.subtitle) + '</div>' : '');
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
    if (slide.image) h += '<img class="slide-img" src="' + slide.image + '" alt="">';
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

      var fields = '<label><span>' + esc(tr('عنوان الشريحة', 'Titre de la diapo', 'Slide title')) + '</span><input class="glass-input" id="slTitle" value="' + esc(slide.title || '') + '"></label>' +
        '<label><span>' + esc(tr('العنوان الفرعي', 'Sous-titre', 'Subtitle')) + '</span><input class="glass-input" id="slSubtitle" value="' + esc(slide.subtitle || '') + '"></label>';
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
      fields += '<label><span>' + esc(tr('ملاحظات المتحدث (لا تظهر في الشريحة)', 'Notes du présentateur (hors diapo)', 'Speaker notes (not on slide)')) + '</span><textarea id="slNotes" class="glass-input" placeholder="' + esc(tr('نقاط تشرحها شفهياً…', 'Points à expliquer à l’oral…', 'Points to explain verbally…')) + '">' + esc(slide.notes || '') + '</textarea></label>';
      fields += '<label><span>' + esc(tr('الصورة (اختياري)', 'Image (optionnel)', 'Image (optional)')) + '</span>' +
        '<div class="img-drop" id="slImgDrop">' +
        '<div class="row gap mt"><button type="button" class="btn btn-glass" id="slImgPick">📷 + ' + esc(tr('صورة', 'Image', 'Image')) + '</button>' +
        '</div><input type="file" id="slImgFile" accept="image/*" hidden>' +
        '<div id="slImgPrev"></div>' +
        '<p class="dim small mt">' + esc(tr('أو اسحب صورة وأفلتها هنا', 'ou glisse une image ici', 'or drag & drop an image here')) + '</p></div></label>';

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
        '<button type="button" class="btn btn-primary" id="deckPptx">' + esc(tr('تصدير PowerPoint (.pptx)', 'Exporter PowerPoint (.pptx)', 'Export PowerPoint (.pptx)')) + '</button>' +
        '<button type="button" class="btn btn-glass" id="deckPng">' + esc(tr('تصدير صور (PNG)', 'Exporter images (PNG)', 'Export images (PNG)')) + '</button>' +
        '<button type="button" class="btn btn-glass" id="deckShare">' + esc(tr('مشاركة', 'Partager', 'Share')) + '</button>' +
        '<button type="button" class="btn btn-glass" id="deckPrint">' + esc(tr('طباعة / PDF', 'Imprimer / PDF', 'Print / PDF')) + '</button>' +
        (('wakeLock' in navigator) ? '<button type="button" class="btn btn-glass wake-btn' + (wakeOn ? ' on' : '') + '" id="deckWake">' + esc(tr('إبقاء الشاشة مضيئة', 'Garder l’écran allumé', 'Keep screen awake')) + '</button>' : '') +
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

      '<div class="split-studio">' +
      '<div class="pane pane-sticky"><div class="card"><div class="row gap" style="justify-content:space-between"><h3 style="margin:0">' + esc(tr('عروضي', 'Mes présentations', 'My decks')) + '</h3>' +
      '<button type="button" class="btn btn-primary" id="deckNew">+ ' + esc(tr('عرض جديد', 'Nouvelle présentation', 'New deck')) + '</button></div>' +
      '<div class="deck-list mt">' + (decksHtml || '<p class="dim">' + esc(tr('لا عروض بعد — أنشئ أول عرض أو ولّده بالذكاء الاصطناعي.', 'Aucune présentation — crée la première ou génère-la par IA.', 'No decks yet — create the first or generate one with AI.')) + '</p>') + '</div>' +
      (deck ? '<label class="mt"><span>' + esc(tr('اسم العرض', 'Nom de la présentation', 'Deck name')) + '</span><input id="deckName" class="glass-input" value="' + esc(deck.name) + '"></label>' : '') +
      '</div></div>' +
      '<div class="pane">' + editorHtml + '</div>' +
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
      d.slides = [{ type: 'text', title: tr('عنوان العرض', 'Titre de la présentation', 'Presentation title'), subtitle: '', notes: '', body: '' }];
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
      return secs.map(function (s) { return { type: 'text', title: s[0], subtitle: '', notes: '', body: s[1] }; });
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
      var goBtn = this;
      withLoadingSpinner(goBtn, out, function () {
        setGenSpinner(goBtn, true, tr('جارٍ توليد العرض بالذكاء الاصطناعي...', 'Génération de la présentation par IA...', 'Generating deck with AI...'));
        out.innerHTML = '<span class="gen-inline-spin"><span class="spin-ring" aria-hidden="true"></span><span>' + esc(tr('جارٍ توليد العرض بالذكاء الاصطناعي…', 'Génération de la présentation par IA…', 'Generating deck with AI…')) + '</span></span>';
        return aiDeckSlides(topic, aud).then(function (slides) {
          setOutText(out, slides.map(function (s) { return s.title; }).join('\n'));
          finishAiDeck(topic, slides);
        }).catch(function () {
          setOutText(out, tr('تعذّر التوليد بالذكاء الاصطناعي — تم إنشاء مخطط أوفلاين بدلاً منه.', 'Échec IA — plan hors-ligne créé à la place.', 'AI failed — offline outline created instead.'));
          finishAiDeck(topic, offlineOutline(topic, aud));
        });
      });
    });
    if (aiOff) aiOff.addEventListener('click', function () {
      var topic = $('#aiDeckTopic').value.trim();
      withLoadingSpinner(this, $('#aiDeckOut'), function () {
        finishAiDeck(topic || tr('مخطط عرض', 'Plan de présentation', 'Deck outline'), offlineOutline(topic, $('#aiDeckAud').value.trim()));
        return Promise.resolve();
      }, tr('جاري المعالجة...', 'Traitement en cours...', 'Processing...'));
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
    var subInp = $('#slSubtitle');
    if (subInp) subInp.addEventListener('input', function () { slide.subtitle = subInp.value; saveState(); updatePreview(); });
    var notesInp = $('#slNotes');
    if (notesInp) notesInp.addEventListener('input', function () { slide.notes = notesInp.value; saveState(); });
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
      if (!deck.slides.length) deck.slides.push({ type: 'text', title: '', subtitle: '', notes: '', body: '' });
      presState.slideIdx = Math.max(0, presState.slideIdx - 1);
      saveState(); renderPresenter();
    });
    function addSlide(type) {
      var s = type === 'table'
        ? { type: 'table', title: tr('جدول جديد', 'Nouveau tableau', 'New table'), subtitle: '', notes: '', table: { headers: ['A', 'B'], rows: [['', '']] } }
        : (type === 'chart'
          ? { type: 'chart', title: tr('رسم بياني', 'Graphique', 'Chart'), chart: { kind: 'bar', data: '2023: 40\n2024: 65\n2025: 80' }, body: '' }
          : { type: 'text', title: '', subtitle: '', notes: '', body: '' });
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
    var pptxBtn = $('#deckPptx');
    if (pptxBtn) pptxBtn.addEventListener('click', function () { exportDeckPptx(deck); });
    var deckWakeBtn = $('#deckWake');
    if (deckWakeBtn) deckWakeBtn.addEventListener('click', function () {
      setWakeOn(!wakeOn);
      deckWakeBtn.classList.toggle('on', wakeOn);
    });
    var pngBtn = $('#deckPng');
    if (pngBtn) pngBtn.addEventListener('click', function () { exportDeckPng(deck); });
    var deckShareBtn = $('#deckShare');
    if (deckShareBtn) deckShareBtn.addEventListener('click', function () {
      var lines = deck.slides.map(function (s, i) {
        return (i + 1) + '. ' + (s.title || '') + (s.body ? ' — ' + String(s.body).split('\n')[0] : '');
      });
      shareText(deck.name, lines.join('\n'));
    });
    var slImgPick = $('#slImgPick'), slImgFile = $('#slImgFile');
    if (slImgPick && slImgFile) slImgPick.addEventListener('click', function () { slImgFile.click(); });
    if (slImgFile) slImgFile.addEventListener('change', function () {
      var f = slImgFile.files && slImgFile.files[0];
      if (f) attachSlideImage(f);
      slImgFile.value = '';
    });
    var slImgDrop = $('#slImgDrop');
    if (slImgDrop) {
      slImgDrop.addEventListener('dragover', function (e) { e.preventDefault(); slImgDrop.classList.add('drag-over'); });
      slImgDrop.addEventListener('dragleave', function () { slImgDrop.classList.remove('drag-over'); });
      slImgDrop.addEventListener('drop', function (e) {
        e.preventDefault(); e.stopPropagation(); slImgDrop.classList.remove('drag-over');
        var f = e.dataTransfer && e.dataTransfer.files && e.dataTransfer.files[0];
        if (f && /^image\//.test(f.type || '')) attachSlideImage(f);
      });
    }
    var slImgPrev = $('#slImgPrev');
    var curSlide = deck.slides[presState.slideIdx];
    if (slImgPrev && curSlide && curSlide.image) {
      showUploadPreview(slImgPrev, curSlide.imageMeta || null, curSlide.image,
        function () { if (slImgFile) slImgFile.click(); },
        function () {
          var d2 = activeDeck();
          if (d2 && d2.slides[presState.slideIdx]) { d2.slides[presState.slideIdx].image = null; d2.slides[presState.slideIdx].imageMeta = null; }
          saveState(); renderPresenter();
        });
    }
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
    if (wakeOn) acquireWake();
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
    releaseWake();
  }
  function buildDeckHtml(deck) {
    var dir = lang() === 'ar' ? 'rtl' : 'ltr';
    var L = lang();
    var labels = {
      prev: L === 'ar' ? 'السابق' : (L === 'fr' ? 'Précédent' : 'Previous'),
      next: L === 'ar' ? 'التالي' : (L === 'fr' ? 'Suivant' : 'Next'),
      theme: L === 'ar' ? 'المظهر' : (L === 'fr' ? 'Thème' : 'Theme'),
      full: L === 'ar' ? 'ملء الشاشة' : (L === 'fr' ? 'Plein écran' : 'Fullscreen'),
      notes: L === 'ar' ? 'الملاحظات' : (L === 'fr' ? 'Notes' : 'Notes'),
    };
    function bodyHtml(body) {
      var lines = String(body || '').split('\n');
      var html = '', inList = false;
      lines.forEach(function (ln) {
        var t = ln.trim();
        var isBullet = /^[-•*]\s+/.test(t);
        if (isBullet) {
          if (!inList) { html += '<ul>'; inList = true; }
          html += '<li>' + esc(t.replace(/^[-•*]\s+/, '')) + '</li>';
        } else {
          if (inList) { html += '</ul>'; inList = false; }
          if (t) html += '<p>' + esc(t) + '</p>';
        }
      });
      if (inList) html += '</ul>';
      return html;
    }
    var slidesHtml = deck.slides.map(function (s, i) {
      var inner = '<h1>' + esc(s.title || '') + '</h1>';
      if (s.subtitle) inner += '<div class="subtitle">' + esc(s.subtitle) + '</div>';
      if (s.type === 'table' && s.table) {
        inner += '<table><thead><tr>' + (s.table.headers || []).map(function (x) { return '<th>' + esc(x) + '</th>'; }).join('') + '</tr></thead><tbody>' +
          (s.table.rows || []).map(function (r) { return '<tr>' + r.map(function (c) { return '<td>' + esc(c) + '</td>'; }).join('') + '</tr>'; }).join('') + '</tbody></table>';
      } else if (s.type === 'chart' && s.chart) {
        inner += chartSvg(s.chart.kind || 'bar', parseChartData(s.chart.data || ''));
        if (s.body) inner += bodyHtml(s.body);
      } else {
        inner += bodyHtml(s.body);
      }
      if (s.image) inner += '<img class="slide-img" src="' + s.image + '" alt="">';
      var notes = s.notes ? '<aside class="notes"><strong>' + esc(labels.notes) + '</strong><div>' + esc(s.notes).replace(/\n/g, '<br>') + '</div></aside>' : '';
      return '<section class="slide' + (i === 0 ? ' on' : '') + '">' + inner + notes + '</section>';
    }).join('\n');

    var css = [
      'body{margin:0;font-family:Cairo,system-ui,sans-serif;background:#0b0f19;color:#fff;overflow:hidden}',
      'body.light{background:#f8fafc;color:#111827}',
      '#stage{position:fixed;inset:0;width:100vw;height:100vh}',
      '.slide{position:absolute;inset:0;display:none;flex-direction:column;justify-content:center;padding:6vh 7vw;box-sizing:border-box;overflow-y:auto}',
      '.slide.on{display:flex}',
      '.slide h1{color:#facc15;font-size:calc(var(--fs,32pt)*1.7);margin:0 0 .35em;font-weight:900;line-height:1.25}',
      'body.light .slide h1{color:#7c3aed}',
      '.subtitle{color:#e2e8f0;font-size:calc(var(--fs,32pt)*1.05);margin:0 0 .8em;opacity:.92}',
      'body.light .subtitle{color:#334155}',
      '.slide p{font-size:var(--fs,32pt);line-height:1.65;margin:.25em 0}',
      '.slide ul{font-size:var(--fs,32pt);line-height:1.65;margin:.2em 0;padding-inline-start:1.2em}',
      '.slide svg{max-width:min(100%,900px);max-height:52vh;margin:0 auto;height:auto}',
      '.slide-img{max-width:min(100%,880px);max-height:44vh;border-radius:14px;margin:14px auto 0;object-fit:contain;box-shadow:0 10px 30px rgba(0,0,0,.35)}',
      '.slide table{border-collapse:collapse;font-size:calc(var(--fs,32pt)*.85);width:100%}',
      '.slide th,.slide td{border:1px solid rgba(148,163,184,.55);padding:.35em .5em;text-align:center}',
      '.slide th{background:#1e293b;color:#facc15}body.light .slide th{background:#eef2ff;color:#3730a3}',
      '.notes{display:none;margin-top:1em;padding:.7em 1em;border:1px dashed rgba(250,204,21,.65);border-radius:12px;font-size:calc(var(--fs,32pt)*.8);line-height:1.6}',
      'body.show-notes .notes{display:block}',
      '#bar{position:fixed;bottom:14px;inset-inline:0;display:flex;justify-content:center;gap:10px;align-items:center;transition:opacity .5s;z-index:5;flex-wrap:wrap;padding:0 10px}',
      '#bar.hide{opacity:0;pointer-events:none}',
      '#bar button{font-family:inherit;font-weight:800;font-size:15px;padding:9px 16px;border-radius:999px;border:1px solid rgba(255,255,255,.35);background:rgba(20,24,48,.78);color:#fff;cursor:pointer}',
      'body.light #bar button{background:rgba(255,255,255,.88);color:#111827;border-color:rgba(0,0,0,.15)}',
      '#counter{font-weight:900;font-size:15px;padding:9px 14px;border-radius:999px;background:rgba(20,24,48,.78);color:#facc15}',
      'body.light #counter{background:rgba(255,255,255,.88);color:#7c3aed}',
      '@page{size:A4 landscape;margin:0}',
      '@media print{body{overflow:visible;background:#fff;color:#111}#bar{display:none!important}#stage{position:static;width:auto;height:auto}.slide{position:relative;display:flex!important;page-break-after:always;width:100%;height:190mm;padding:10mm;color:#111}.slide h1{color:#111}.subtitle{color:#333}.notes{display:block!important;border-color:#999}}',
    ].join('\n');

    var scriptLines = [
      'var slides=Array.prototype.slice.call(document.querySelectorAll(".slide"));',
      'var idx=0,fs=32,bar=document.getElementById("bar"),counter=document.getElementById("counter"),stage=document.getElementById("stage");',
      'var rtl=document.documentElement.dir==="rtl";',
      'function show(i){idx=Math.max(0,Math.min(slides.length-1,i));slides.forEach(function(s,k){s.classList.toggle("on",k===idx);});counter.textContent=(idx+1)+" / "+slides.length;wake();}',
      'function next(){show(idx+1);}function prev(){show(idx-1);}',
      'function applyFs(){stage.style.setProperty("--fs",fs+"pt");}',
      'document.getElementById("btnNext").onclick=function(){next();};',
      'document.getElementById("btnPrev").onclick=function(){prev();};',
      'document.getElementById("btnFsOut").onclick=function(){fs=Math.max(20,fs-2);applyFs();};',
      'document.getElementById("btnFsIn").onclick=function(){fs=Math.min(44,fs+2);applyFs();};',
      'document.getElementById("btnTheme").onclick=function(){document.body.classList.toggle("light");};',
      'document.getElementById("btnNotes").onclick=function(){document.body.classList.toggle("show-notes");};',
      'document.getElementById("btnFull").onclick=function(){var el=document.documentElement;if(el.requestFullscreen)el.requestFullscreen();};',
      'var timer=null;function wake(){bar.classList.remove("hide");clearTimeout(timer);timer=setTimeout(function(){bar.classList.add("hide");},2500);}',
      '["mousemove","touchstart","keydown"].forEach(function(ev){document.addEventListener(ev,wake,{passive:true});});',
      'document.addEventListener("keydown",function(e){if(e.key==="ArrowLeft"){rtl?next():prev();}else if(e.key==="ArrowRight"){rtl?prev():next();}else if(e.key===" "||e.key==="PageDown"){e.preventDefault();next();}else if(e.key==="PageUp"){prev();}else if(e.key==="Home"){show(0);}else if(e.key==="End"){show(slides.length-1);}else if(e.key==="n"||e.key==="N"){document.body.classList.toggle("show-notes");}else if(e.key==="f"||e.key==="F"){document.getElementById("btnFull").click();}else if(e.key==="Escape"){document.body.classList.remove("show-notes");}});',
      'var tx=null,ty=null;',
      'document.addEventListener("touchstart",function(e){tx=e.touches[0].clientX;ty=e.touches[0].clientY;},{passive:true});',
      'document.addEventListener("touchend",function(e){if(tx===null)return;var dx=e.changedTouches[0].clientX-tx,dy=e.changedTouches[0].clientY-ty;if(Math.abs(dx)>45&&Math.abs(dx)>Math.abs(dy)*1.4){if(dx<0){next();}else{prev();}}tx=null;},{passive:true});',
      'applyFs();show(0);',
    ];

    return '<!doctype html>\n<html lang="' + L + '" dir="' + dir + '">\n<head><meta charset="utf-8">' +
      '<meta name="viewport" content="width=device-width, initial-scale=1">' +
      '<title>' + esc(deck.name) + '</title>' +
      '<link href="https://fonts.googleapis.com/css2?family=Cairo:wght@400;700;900&display=swap" rel="stylesheet">' +
      '<style>\n' + css + '\n</style></head>\n<body>\n' +
      '<main id="stage">' + slidesHtml + '</main>\n' +
      '<div id="bar">' +
      '<button id="btnPrev" type="button">' + esc(labels.prev) + '</button>' +
      '<span id="counter">1 / ' + deck.slides.length + '</span>' +
      '<button id="btnNext" type="button">' + esc(labels.next) + '</button>' +
      '<button id="btnFsOut" type="button">A-</button>' +
      '<button id="btnFsIn" type="button">A+</button>' +
      '<button id="btnTheme" type="button">' + esc(labels.theme) + '</button>' +
      '<button id="btnNotes" type="button">' + esc(labels.notes) + '</button>' +
      '<button id="btnFull" type="button">' + esc(labels.full) + '</button>' +
      '</div>\n<script>\n' + scriptLines.join('\n') + '\n</script>\n</body></html>';
  }

  function downloadDeckHtml(deck) {
    var name = (deck.name || 'deck').replace(/[^\w\u0600-\u06FF-]+/g, '-').slice(0, 60) || 'deck';
    download(name + '.html', buildDeckHtml(deck), 'text/html;charset=utf-8');
    toast(tr('تم تحميل العرض كملف HTML تفاعلي ✓', 'Présentation téléchargée en HTML interactif ✓', 'Interactive HTML deck downloaded ✓'), 'ok');
  }

  // Genuine PowerPoint export via PptxGenJS (CDN-cached in sw.js for offline use).
  function exportDeckPptx(deck) {
    if (typeof window.PptxGenJS === 'undefined') {
      toast(tr('مكتبة PowerPoint غير محمّلة بعد — تحقق من الاتصال وحاول مجدداً (ستُخزّن للاستعمال دون اتصال بعد أول تحميل).', 'Bibliothèque PowerPoint non chargée — vérifie ta connexion puis réessaie (elle sera mise en cache hors-ligne).', 'PowerPoint library not loaded yet — check your connection and retry (it will be cached for offline use).'), 'err');
      return false;
    }
    try {
      var pptx = new window.PptxGenJS();
      pptx.defineLayout({ name: 'RAF16x9', width: 13.333, height: 7.5 });
      pptx.layout = 'RAF16x9';
      var rtl = lang() === 'ar';
      try { pptx.rtlMode = rtl; } catch (e) {}
      try { pptx.theme = { headFontFace: 'Cairo', bodyFontFace: 'Cairo' }; } catch (e) {}
      var align = rtl ? 'right' : 'left';
      deck.slides.forEach(function (s) {
        var sl = pptx.addSlide();
        sl.background = { color: '0B0F19' };
        sl.addText(s.title || '', { x: 0.6, y: 0.35, w: 12.1, h: 1.0, fontSize: 36, bold: true, color: 'FACC15', fontFace: 'Cairo', align: align, rtlMode: rtl, valign: 'top' });
        var y = 1.5;
        if (s.subtitle) {
          sl.addText(s.subtitle, { x: 0.6, y: y, w: 12.1, h: 0.6, fontSize: 20, color: 'E2E8F0', fontFace: 'Cairo', align: align, rtlMode: rtl });
          y += 0.8;
        }
        var hasImg = !!s.image;
        var txtW = hasImg ? 7.6 : 12.1;
        var txtX = hasImg ? (rtl ? 5.1 : 0.6) : 0.6;
        if (s.type === 'table' && s.table) {
          var rows = [(s.table.headers || []).map(function (h) { return { text: String(h), options: { bold: true, fill: { color: '6366F1' }, color: 'FFFFFF' } }; })]
            .concat((s.table.rows || []).map(function (r) {
              return r.map(function (c) { return { text: String(c), options: { color: 'F8FAFC' } }; });
            }));
          sl.addTable(rows, { x: txtX, y: y, w: txtW, h: hasImg ? 3.0 : 4.6, fontSize: 16, fontFace: 'Cairo', border: { pt: 1, color: '475569' }, fill: { color: '1E293B' }, align: 'center', valign: 'middle', rtlMode: rtl });
        } else if (s.type === 'chart' && s.chart) {
          var data = parseChartData(s.chart.data || '');
          if (data.length) {
            var ctype = s.chart.kind === 'pie' ? pptx.charts.PIE : (s.chart.kind === 'line' ? pptx.charts.LINE : pptx.charts.BAR);
            sl.addChart(ctype,
              [{ name: s.title || 'data', labels: data.map(function (d) { return d.label; }), values: data.map(function (d) { return d.value; }) }],
              { x: hasImg ? txtX + 0.2 : 0.9, y: y, w: hasImg ? txtW - 0.3 : 11.5, h: hasImg ? 3.0 : 4.7, chartColors: PALETTE.map(function (c) { return c.replace('#', ''); }), showValue: true, showLegend: s.chart.kind === 'pie', legendPos: 'b', catAxisLabelFontSize: 13, valAxisLabelFontSize: 11, rtlMode: rtl });
          }
          if (s.body) sl.addText(s.body, { x: 0.6, y: y + 4.75, w: 12.1, h: 0.8, fontSize: 15, color: 'E2E8F0', fontFace: 'Cairo', align: align, rtlMode: rtl });
        } else {
          var lines = String(s.body || '').split('\n').filter(function (l) { return l.trim() !== ''; });
          if (lines.length) {
            var runs = lines.map(function (l) {
              return { text: l.trim().replace(/^[-•*]\s*/, ''), options: { bullet: true, breakLine: true, fontSize: 21, color: 'FFFFFF', fontFace: 'Cairo', rtlMode: rtl } };
            });
            sl.addText(runs, { x: hasImg ? txtX : 0.7, y: y, w: hasImg ? txtW : 11.9, h: hasImg ? 2.9 : 5.1, align: align, valign: 'top', lineSpacing: 36 });
          }
        }
        if (hasImg) { try { sl.addImage({ data: s.image, x: rtl ? 0.6 : 8.63, y: 4.62, w: 4.1, h: 2.5 }); } catch (e) {} }
        if (s.notes && sl.addNotes) { try { sl.addNotes(String(s.notes)); } catch (e) {} }
      });
      var fname = (deck.name || 'presentation').replace(/[^\w\u0600-\u06FF-]+/g, '-').slice(0, 60) || 'presentation';
      pptx.writeFile({ fileName: fname + '.pptx' });
      toast(tr('تم تصدير ملف PowerPoint ✓', 'Fichier PowerPoint exporté ✓', 'PowerPoint file exported ✓'), 'ok');
      return true;
    } catch (err) {
      toast(tr('تعذّر إنشاء ملف PowerPoint: ', 'Échec de l’export PowerPoint : ', 'PowerPoint export failed: ') + err.message, 'err');
      return false;
    }
  }

  // Word-compatible .doc (HTML-based) for official letters.
  function downloadDoc(baseName, title, text) {
    var dir = lang() === 'ar' ? 'rtl' : 'ltr';
    var parts = String(text || '').split('\n').map(function (l, idx) {
      var t = esc(l.trim());
      if (!t) return '<p>&nbsp;</p>';
      if (idx === 0) return '<h2>' + t + '</h2>';
      return '<p>' + t + '</p>';
    });
    var html = '<html xmlns:o="urn:schemas-microsoft-com:office:office" xmlns:w="urn:schemas-microsoft-com:office:word" xmlns="http://www.w3.org/TR/REC-html40"><head><meta charset="utf-8"><title>' +
      esc(title) + '</title><!--[if gte mso 9]><xml><w:WordDocument><w:View>Print</w:View><w:Zoom>100</w:Zoom></w:WordDocument></xml><![endif]-->' +
      '<style>body{font-family:"Cairo","Traditional Arabic",Arial,sans-serif;font-size:12pt;line-height:1.8}h2{text-align:center}p{text-align:' +
      (dir === 'rtl' ? 'right' : 'left') + '}</style></head><body dir="' + dir + '">' + parts.join('') + '</body></html>';
    download(baseName + '.doc', html, 'application/msword');
    toast(tr('تم تحميل ملف Word ✓', 'Fichier Word téléchargé ✓', 'Word file downloaded ✓'), 'ok');
  }

  /* ─────────────────── Branch 7: Marketplace ─────────────────────────── */
  var mktFilter = { q: '', cat: 'all' };
  var mktEditing = null;
  var mkPhotoData = '';
  var mkPhotoMeta = null;
  var MK_CATS = [
    ['summaries', tr('📄 ملخصات ومحاضرات منظمة (PDF)', '📄 Résumés & cours organisés (PDF)', '📄 Organized summaries & lectures (PDF)')],
    ['tutoring', tr('👨‍🏫 حصص دعم ومراجعة (Cours de soutien)', '👨‍🏫 Cours de soutien', '👨‍🏫 Tutoring & review sessions')],
    ['services', tr('💻 خدمات أكاديمية وتقنية', '💻 Services académiques & techniques', '💻 Academic & technical services')],
    ['exchange', tr('🤝 تبادل ومراجع مستعملة', '🤝 Échange & références usagées', '🤝 Exchange & used references')],
  ];
  var MK_CAT_LEGACY = { books: 'exchange', refs: 'exchange', tools: 'exchange', other: 'services' };
  function mkCatKey(c) { return MK_CAT_LEGACY[c] || c; }
  function seedListings() {
    return [
      { id: uid('l'), title: tr('كتاب الرياضيات — التحليل 1', 'Livre de maths — Analyse 1', 'Mathematics book — Analysis 1'), cat: 'exchange', price: 1200, cond: tr('مستعمل جيد', 'Bon état', 'Good condition'), contact: 's.university@example.dz', desc: tr('نسخة نظيفة مع تمارين محلولة.', 'Exemplaire propre avec exercices corrigés.', 'Clean copy with solved exercises.') },
      { id: uid('l'), title: tr('مرجع منهجية البحث (مترجم)', 'Méthodologie de recherche (traduit)', 'Research methodology (translated)'), cat: 'exchange', price: 2000, cond: tr('جديد', 'Neuf', 'New'), contact: 'librairie@sba.dz', desc: tr('ترجمة كاملة مع فهارس.', 'Traduction complète avec index.', 'Full translation with indexes.') },
      { id: uid('l'), title: tr('آلة حاسبة علمية CASIO fx-991', 'Calculatrice scientifique CASIO fx-991', 'CASIO fx-991 scientific calculator'), cat: 'exchange', price: 4500, cond: tr('مستعمل', 'Occasion', 'Used'), contact: 'etudiant@sba.dz', desc: tr('تعمل بكامل وظائفها.', 'Toutes fonctions OK.', 'All functions working.') },
      { id: uid('l'), title: tr('ملخصات LMD — السنة الثانية', 'Résumés LMD — 2e année', 'LMD summaries — Year 2'), cat: 'summaries', price: 0, cond: tr('رقمية PDF', 'PDF numérique', 'Digital PDF'), contact: 'drive@sba.dz', desc: tr('مجموعة ملخصات مجانية للطلبة.', 'Pack de résumés gratuit pour étudiants.', 'Free summary pack for students.') },
    ];
  }
  var SEED_MARKET = [
    { id: 'm_lmd', title: 'ملخص شامل: حساب المعدل والتعويض في LMD', author: 'منصة رفيق الطالب', price: 200, body: 'ملخص مركز لقواعد حساب معدل المقياس والوحدة والسداسي، وشروط التعويض والأرصدة، مع أمثلة محلولة خطوة بخطوة.', mine: false },
    { id: 'm_cv', title: 'دليل إعداد السيرة الذاتية وطلب التربص', author: 'منصة رفيق الطالب', price: 150, body: 'نماذج منظمة لكتابة السيرة الذاتية ورسالة طلب التربص وكيفية التحضير للمقابلة مع المؤسسات الاقتصادية.', mine: false },
    { id: 'm_stat', title: 'مدخل إلى التحليل الإحصائي (SPSS / R / Excel)', author: 'منصة رفيق الطالب', price: 300, body: 'شرح مبسط للإحصاء الوصفي، الارتباط، اختبار T، وكيفية تفسير مخرجات SPSS في مذكرة التخرج.', mine: false },
  ];

  function openPlans() {
    var body = document.getElementById('plansBody');
    if (!body) return;
    var dz = tr('دج', 'DA', 'DZD');
    function planCard(opts) {
      return '<div class="plan-card' + (opts.featured ? ' featured' : '') + '">' +
        '<h3 class="plan-name">' + esc(opts.name) + '</h3>' +
        (opts.tag ? '<div class="mt"><span class="pill">' + esc(opts.tag) + '</span></div>' : '') +
        '<div class="plan-price">' + esc(opts.price) + '</div>' +
        '<ul class="plan-feats">' + opts.feats.map(function (f) { return '<li>' + esc(f) + '</li>'; }).join('') + '</ul>' +
        '<button type="button" class="btn ' + (opts.featured ? 'btn-primary' : 'btn-glass') + '" data-plan-cta="' + opts.key + '">' + esc(opts.cta) + '</button></div>';
    }
    body.innerHTML =
      '<p class="dim small" style="margin-top:0">' + esc(tr('نموذج عمل EdTech متوافق مع قرار 1275 — إيرادات الاشتراكات وعمولة سوق الخدمات، بواجهة أكاديمية نظيفة دون إزعاج.', 'Modèle EdTech conforme à la décision 1275 — abonnements et commission du marché.', 'EdTech business model compliant with Decision 1275 — subscription revenue and marketplace commission.')) + '</p>' +
      '<div class="plans-grid mt">' +
      planCard({
        key: 'free',
        name: tr('الباقة المجانية', 'Formule gratuite', 'Free plan'),
        price: '0 ' + dz + ' / ' + tr('دائماً', 'toujours', 'forever'),
        feats: [
          tr('تنظيم المحاضرات أوفلاين', 'Organisation des cours hors ligne', 'Offline lecture organization'),
          tr('حساب معدل LMD', 'Calcul de la moyenne LMD', 'LMD GPA calculation'),
          tr('دليل الكليات ومسار الترامواي', 'Répertoire des facultés & itinéraire du tramway', 'Faculties directory & tram route'),
        ],
        cta: tr('الباقة الحالية', 'Formule actuelle', 'Current plan'),
      }) +
      planCard({
        key: 'pro', featured: true,
        name: tr('باقة الطالب المحترف', 'Formule Étudiant Pro', 'Student Pro plan'),
        tag: 'Pro AI',
        price: '400 ' + dz + '/' + tr('شهر', 'mois', 'month'),
        feats: [
          tr('توليد غير محدود للشرائح', 'Génération de slides illimitée', 'Unlimited slide generation'),
          tr('التلخيص الذكي', 'Résumé intelligent', 'Smart summarization'),
          tr('أسئلة الامتحان QCM بدون قيود', 'QCM d’examen sans limites', 'Exam QCM without limits'),
        ],
        cta: tr('الاشتراك — Pro AI', 'S’abonner — Pro AI', 'Subscribe — Pro AI'),
      }) +
      planCard({
        key: 'b2b',
        name: tr('باقة المؤسسات والمدارس', 'Formule Institutions & Écoles', 'Institutions & Schools plan'),
        tag: 'B2B',
        price: tr('اشتراك سنوي', 'Abonnement annuel', 'Annual subscription'),
        feats: [
          tr('فضاءات رقمية للجامعات والمخابر', 'Espaces numériques pour universités et laboratoires', 'Digital spaces for universities & labs'),
          tr('مدارس اللغات والتكوين لعرض دوراتها للطلبة', 'Écoles de langues & formation : présenter leurs cours aux étudiants', 'Language & training schools showcasing courses to students'),
        ],
        cta: tr('تواصل المؤسسات', 'Contacter les institutions', 'Institutional contact'),
      }) +
      '</div>' +
      '<p class="dim small mt">💳 ' + esc(tr('الدفع الإلكتروني CIB / الذهبية (عمولة المنصة 10%) — تُفعَّل الدفوعات عند استكمال التسجيل التجاري CNRC', 'Paiement CIB / EDAHABIA (commission plateforme 10%) — activation après l’immatriculation CNRC', 'CIB / EDAHABIA e-payment (10% platform fee) — activated upon CNRC registration')) + '</p>';
    $$('#plansBody [data-plan-cta]').forEach(function (b) {
      b.addEventListener('click', function () {
        var k = b.getAttribute('data-plan-cta');
        if (k === 'free') {
          toast(tr('أنت على الباقة المجانية — كل الأساسيات متاحة أوفلاين ✓', 'Vous êtes sur la formule gratuite ✓', 'You are on the free plan ✓'), 'ok');
          return;
        }
        toast(tr('الدفع الإلكتروني CIB / الذهبية سيُفعَّل قريباً ضمن نموذج المنصة التجاري (CNRC)', 'Le paiement CIB / EDAHABIA sera bientôt activé (CNRC)', 'CIB / EDAHABIA e-payment activates soon (CNRC)'), 'ok');
      });
    });
    openModal('plansModal');
  }
  function renderMarket() {
    var root = $('#marketRoot');
    if (!root) return;
    if (!state.listings) { state.listings = seedListings(); saveState(); }
    var me = (state.profile && state.profile.name) || tr('طالب', 'Étudiant', 'Student');
    var dz = tr('دج', 'DA', 'DZD');
    var walletHtml =
      '<div class="card"><div class="row gap" style="justify-content:space-between;align-items:flex-start">' +
      '<div><h3 style="margin:0">' + esc(tr('محفظتي الرقمية', 'Mon portefeuille', 'My wallet')) + '</h3>' +
      '<div style="font-size:1.6rem;font-weight:900;color:var(--coral,#fb7185)">' + (state.wallet || 0) + ' ' + esc(dz) + '</div></div>' +
      '<div style="text-align:end"><div class="dim small">' + esc(tr('أرباح المؤلف (80%)', 'Gains auteur (80%)', 'Author earnings (80%)')) + '</div>' +
      '<div style="font-weight:800;color:var(--ok,#34d399)">' + (state.earnings || 0) + ' ' + esc(dz) + '</div>' +
      '<div class="dim small">' + esc(tr('أرباح المنصة (20%)', 'Gains plateforme (20%)', 'Platform revenue (20%)')) + '</div>' +
      '<div style="font-weight:700">' + (state.platformRevenue || 0) + ' ' + esc(dz) + '</div></div></div>' +
      '<div class="row gap mt">' + [500, 1000, 2000].map(function (amt) {
        return '<button type="button" class="btn btn-glass" data-topup="' + amt + '">+' + amt + '</button>';
      }).join('') + '</div>' +
      ((state.earnings || 0) > 0 ? '<button type="button" class="btn btn-primary mt" id="mkMoveEarnings" style="width:100%">' + esc(tr('تحويل الأرباح إلى المحفظة', 'Transférer les gains', 'Move earnings to wallet')) + '</button>' : '') +
      '</div>';
    var allMarket = SEED_MARKET.concat(state.userMarket || []);
    var shopHtml = '<div class="card"><h3>' + esc(tr('ملخصات مدفوعة — 80% للمؤلف / 20% للمنصة • وثائق ONDA', 'Résumés payants — 80% auteur / 20% plateforme • documents ONDA', 'Paid summaries — 80% author / 20% platform • ONDA documents')) + '</h3><div class="grid3 mt">' +
      allMarket.map(function (item) {
        var owned = (state.purchased || []).indexOf(item.id) >= 0;
        return '<div class="card" style="margin:0"><strong>' + esc(item.title) + '</strong>' +
          '<div class="dim small">' + esc(item.author) + ' • ' + item.price + ' ' + esc(dz) + '</div>' +
          '<p class="dim small">' + esc(item.body || '') + '</p>' +
          '<div class="row gap mt">' +
          (owned
            ? '<span class="pill ok">✓ ' + esc(tr('تم الشراء', 'Acheté', 'Purchased')) + '</span>'
            : '<button type="button" class="btn btn-primary" data-mkbuy="' + item.id + '">' + esc(tr('شراء', 'Acheter', 'Buy')) + '</button>') +
          '<button type="button" class="btn btn-glass" data-mkonda="' + item.id + '">' + esc(tr('طباعة ONDA', 'Imprimer ONDA', 'Print ONDA')) + '</button>' +
          (item.mine ? '<button type="button" class="btn btn-danger" data-mksumdel="' + item.id + '">' + esc(tr('حذف', 'Supprimer', 'Delete')) + '</button>' : '') +
          '</div></div>';
      }).join('') + '</div>' +
      '<h4 class="mt">' + esc(tr('نشر ملخص للبيع', 'Publier un résumé', 'Publish a summary for sale')) + '</h4>' +
      '<div class="form-grid">' +
      '<label><span>' + esc(tr('العنوان', 'Titre', 'Title')) + '</span><input id="mkSumTitle" class="glass-input"></label>' +
      '<label><span>' + esc(tr('السعر (دج)', 'Prix (DA)', 'Price (DZD)')) + '</span><input id="mkSumPrice" type="number" min="1" class="glass-input" value="100"></label>' +
      '<label><span>' + esc(tr('الوصف/المحتوى', 'Description/contenu', 'Description/content')) + '</span><input id="mkSumBody" class="glass-input"></label>' +
      '</div><button type="button" class="btn btn-primary mt" id="mkPublishSum">' + esc(tr('نشر', 'Publier', 'Publish')) + '</button></div>';
    var gigCats = [tr('تصميم العروض', 'Design', 'Slide design'), tr('تحويل المحاضرات', 'Transcription', 'Lecture transcription'), tr('تحليل SPSS', 'SPSS', 'SPSS analysis'), tr('برمجة', 'Coding', 'Programming')];
    var gigsHtml = '<div class="card"><h3>' + esc(tr('سوق الخدمات المصغرة — escrow', 'Micro-gigs — escrow', 'Micro-gigs — escrow')) + '</h3>' +
      '<div class="form-grid">' +
      '<label><span>' + esc(tr('عنوان الخدمة', 'Titre du service', 'Gig title')) + '</span><input id="mkGigTitle" class="glass-input"></label>' +
      '<label><span>' + esc(tr('الصنف', 'Catégorie', 'Category')) + '</span><select id="mkGigCat" class="glass-input">' + gigCats.map(function (c, i) { return '<option value="' + i + '">' + esc(c) + '</option>'; }).join('') + '</select></label>' +
      '<label><span>' + esc(tr('السعر دج', 'Prix', 'Price')) + '</span><input id="mkGigPrice" type="number" min="1" class="glass-input" value="500"></label>' +
      '</div><button type="button" class="btn btn-primary mt" id="mkGigPublish">' + esc(tr('نشر خدمة مصغرة', 'Publier une micro-service', 'Publish a micro-gig')) + '</button>' +
      '<div class="grid3 mt">' + ((state.microGigs || []).map(function (gig) {
        var mine = gig.author === me;
        return '<div class="card" style="margin:0"><strong>' + esc(gig.title) + '</strong>' +
          '<div class="dim small">' + esc(gig.author) + ' • ' + esc(gig.category) + '</div>' +
          '<span class="pill">' + gig.price + ' ' + esc(dz) + '</span>' +
          '<div class="row gap mt">' +
          (!mine ? '<button type="button" class="btn btn-primary" data-mkgigbook="' + gig.id + '">' + esc(tr('حجز + دفع (escrow)', 'Réserver (escrow)', 'Book + pay (escrow)')) + '</button>' : '') +
          (mine ? '<button type="button" class="btn btn-danger" data-mkgigdel="' + gig.id + '">' + esc(tr('حذف', 'Supprimer', 'Delete')) + '</button>' : '') +
          '</div></div>';
      }).join('') || '<p class="dim">' + esc(tr('لا توجد خدمات بعد — انشر خدمتك أو استعرض خدمات الزملاء.', 'Aucun service pour le moment.', 'No services yet — publish yours.')) + '</p>') +
      '</div></div>';
    var escrowHtml = (state.escrowOrders || []).length ?
      '<div class="card"><h3>' + esc(tr('طلبات الأمين (escrow)', 'Commandes en escrow', 'Escrow orders')) + '</h3>' +
      state.escrowOrders.map(function (o) {
        var authorIsMe = o.author === me;
        var share = Math.floor(o.price * 80 / 100), pshare = Math.floor(o.price * 20 / 100);
        return '<div class="card" style="margin:0 0 10px"><div class="row gap" style="justify-content:space-between">' +
          '<div><strong>' + esc(o.title) + '</strong><div class="dim small">' + esc(o.buyer) + ' ← ' + esc(o.author) + ' • ' + o.price + ' ' + esc(dz) + '</div></div>' +
          '<span class="pill ' + (o.status === 'held' ? '' : 'ok') + '">' + (o.status === 'held' ? '🔒 ' + esc(tr('محتجز', 'Escrow', 'held')) : '✅ ' + esc(tr('مُطلَق', 'Libéré', 'released'))) + '</span></div>' +
          (o.status === 'held' && authorIsMe
            ? '<button type="button" class="btn btn-primary mt" data-mkescrowrel="' + o.id + '">' + esc(tr('تأكيد الاستلام → إطلاق', 'Confirmer → libérer', 'Confirm receipt → release')) + '</button>'
            : o.status === 'released'
              ? '<p class="dim small mt">' + esc(tr('المؤلف +' + share + ' • المنصة +' + pshare, 'Auteur +' + share + ' • Plateforme +' + pshare, 'Author +' + share + ' • Platform +' + pshare)) + '</p>'
              : '<p class="dim small mt">' + esc(tr('ينتظر المؤلف تأكيد استلام الخدمة.', 'En attente de confirmation.', 'Awaiting the author’s confirmation.')) + '</p>') +
          '</div>';
      }).join('') + '</div>' : '';
    root.innerHTML =
      '<div class="page-head"><h1>' + esc(tr('💼 سوق الخدمات والملخصات الطلابية', '💼 Marché des services & résumés étudiants', '💼 Student services & summaries marketplace')) + '</h1>' +
      '<p>' + esc(tr('ملخصات ومحاضرات منظمة (PDF)، حصص دعم ومراجعة، خدمات أكاديمية وتقنية، وتبادل مراجع مستعملة — بالدينار الجزائري، دفع إلكتروني CIB / الذهبية وعمولة منصة 10%، ضمن نموذج EdTech للشركات الناشئة (قرار 1275 / التسجيل التجاري CNRC).', 'Résumés organisés (PDF), cours de soutien, services académiques & techniques, échange de références — prix en dinars, paiement CIB / EDAHABIA, commission plateforme 10% (modèle EdTech, décision 1275 / CNRC).', 'Organized summaries (PDF), tutoring, academic & technical services, used references exchange — priced in DZD with CIB / EDAHABIA e-payment and a 10% platform fee (EdTech startup model, Decision 1275 / CNRC).')) + '</p>' +
      '<button type="button" class="btn btn-primary mt" data-plans-open>💎 ' + esc(tr('باقات الاشتراك ونموذج العمل (SaaS Plans)', 'Formules SaaS & modèle économique', 'SaaS Plans & business model')) + '</button></div>' +
      walletHtml + shopHtml + gigsHtml + escrowHtml +
      '<div class="card"><h3>' + esc(mktEditing ? tr('تعديل إعلان', 'Modifier l’annonce', 'Edit listing') : tr('إضافة إعلان جديد', 'Nouvelle annonce', 'New listing')) + '</h3>' +
      '<div class="form-grid">' +
      '<label><span>' + esc(tr('العنوان', 'Titre', 'Title')) + '</span><input id="mkTitle" class="glass-input"></label>' +
      '<label><span>' + esc(tr('الصنف', 'Catégorie', 'Category')) + '</span><select id="mkCat" class="glass-input">' +
        MK_CATS.map(function (c) { return '<option value="' + c[0] + '">' + esc(c[1]) + '</option>'; }).join('') + '</select></label>' +
      '<label><span>' + esc(tr('السعر (دج) — 0 = مجاني', 'Prix (DA) — 0 = gratuit', 'Price (DZD) — 0 = free')) + '</span><input id="mkPrice" type="number" min="0" class="glass-input" value="0"></label>' +
      '<label><span>' + esc(tr('الحالة', 'État', 'Condition')) + '</span><input id="mkCond" class="glass-input" placeholder="' + esc(tr('جديد / مستعمل', 'Neuf / Occasion', 'New / Used')) + '"></label>' +
      '<label><span>' + esc(tr('التواصل (بريد/هاتف)', 'Contact (e-mail/tél.)', 'Contact (email/phone)')) + '</span><input id="mkContact" class="glass-input"></label>' +
      '<label><span>' + esc(tr('الوصف', 'Description', 'Description')) + '</span><input id="mkDesc" class="glass-input"></label>' +
      '<label><span>' + esc(tr('الصورة (اختياري)', 'Photo (optionnel)', 'Photo (optional)')) + '</span><input type="file" id="mkImg" accept="image/*" class="glass-input"></label>' +
      '<div id="mkImgPrev" class="mt"></div>' +
      '</div>' +
      '<div class="row gap"><button type="button" class="btn btn-primary" id="mkSave">' + esc(tr('حفظ الإعلان', 'Enregistrer', 'Save listing')) + '</button>' +
      (mktEditing ? '<button type="button" class="btn btn-ghost" id="mkCancel">' + esc(tr('إلغاء', 'Annuler', 'Cancel')) + '</button>' : '') +
      '</div></div>' +
      '<div class="card"><div class="row gap">' +
      '<div class="search-wrap"><input id="mkSearch" class="glass-input" placeholder="' + esc(tr('ابحث بالعنوان أو الوصف…', 'Rechercher par titre ou description…', 'Search by title or description…')) + '" value="' + esc(mktFilter.q) + '"></div>' +
      '<select id="mkFilterCat" class="glass-input" style="width:auto">' +
      '<option value="all">' + esc(tr('كل الأصناف', 'Toutes catégories', 'All categories')) + '</option>' +
      MK_CATS.map(function (c) { return '<option value="' + c[0] + '"' + (mktFilter.cat === c[0] ? ' selected' : '') + '>' + esc(c[1]) + '</option>'; }).join('') +
      '</select></div><div id="mkList" class="grid3 mt"></div></div>';

    var editing = mktEditing ? state.listings.find(function (l) { return l.id === mktEditing; }) : null;
    if (editing) {
      $('#mkTitle').value = editing.title || '';
      $('#mkCat').value = mkCatKey(editing.cat) || 'summaries';
      $('#mkPrice').value = editing.price || 0;
      $('#mkCond').value = editing.cond || '';
      $('#mkContact').value = editing.contact || '';
      $('#mkDesc').value = editing.desc || '';
      mkPhotoData = editing.image || '';
      mkPhotoMeta = null;
    }
    function renderList() {
      var q = mktFilter.q.trim().toLowerCase();
      var items = state.listings.filter(function (l) {
        var catOk = mktFilter.cat === 'all' || mkCatKey(l.cat) === mktFilter.cat;
        var qOk = !q || (l.title + ' ' + l.desc).toLowerCase().indexOf(q) >= 0;
        return catOk && qOk;
      });
      var catName = function (c) { var f = MK_CATS.find(function (x) { return x[0] === mkCatKey(c); }); return f ? f[1] : c; };
      $('#mkList').innerHTML = items.length ? items.map(function (l) {
        var ct = (l.contact || '').trim();
        var contactBtn = /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(ct)
          ? '<a class="btn btn-primary" href="mailto:' + esc(ct) + '">✉️ ' + esc(tr('تواصل مباشر', 'Contacter', 'Contact directly')) + '</a>'
          : (ct && /\+?[\d\s-]{7,}$/.test(ct) ? '<a class="btn btn-primary" href="tel:' + esc(ct.replace(/[\s-]/g, '')) + '">📞 ' + esc(tr('اتصال مباشر', 'Appeler', 'Call directly')) + '</a>' : '');
        return '<div class="card market-card" style="margin:0"><div class="row gap" style="justify-content:space-between">' +
          '<span class="pill">' + esc(catName(l.cat)) + '</span>' +
          '<span class="price">' + (num(l.price) > 0 ? fmt2(num(l.price)) + ' ' + esc(tr('دج', 'DA', 'DZD')) : esc(tr('مجاني', 'Gratuit', 'Free'))) + '</span></div>' +
          (num(l.price) > 0 ? '<div><span class="mk-pay-badge">💳 ' + esc(tr('الدفع الإلكتروني CIB / الذهبية (عمولة المنصة 10%)', 'Paiement CIB / EDAHABIA (commission plateforme 10%)', 'CIB / EDAHABIA e-payment (10% platform fee)')) + '</span></div>' : '') +
          '<h3 style="margin:8px 0 4px">' + esc(l.title) + '</h3>' +
          '<p class="dim small" style="margin:0">' + esc(l.desc || '') + '</p>' +
          (l.image ? '<img class="mk-thumb" src="' + l.image + '" alt="">' : '') +
          '<p class="dim small">' + esc(tr('الحالة:', 'État :', 'Condition:')) + ' ' + esc(l.cond || '—') + '<br>' + esc(tr('التواصل:', 'Contact :', 'Contact:')) + ' ' + esc(l.contact || '—') + '</p>' +
          '<div class="row gap">' + contactBtn + '<button type="button" class="btn btn-glass" data-mk-edit="' + l.id + '">' + esc(tr('تعديل', 'Modifier', 'Edit')) + '</button>' +
          '<button type="button" class="btn btn-danger" data-mk-del="' + l.id + '">' + esc(tr('حذف', 'Supprimer', 'Delete')) + '</button></div></div>';
      }).join('') : '<p class="dim">' + esc(tr('لا إعلانات مطابقة.', 'Aucune annonce correspondante.', 'No matching listings.')) + '</p>';
      $$('#mkList [data-mk-edit]').forEach(function (b) {
        b.addEventListener('click', function () { mktEditing = b.getAttribute('data-mk-edit'); var ed = state.listings.find(function (x) { return x.id === mktEditing; }); mkPhotoData = (ed && ed.image) || ''; mkPhotoMeta = null; renderMarket(); window.scrollTo({ top: 0, behavior: 'smooth' }); });
      });
      $$('#mkList [data-mk-del]').forEach(function (b) {
        b.addEventListener('click', function () {
          state.listings = state.listings.filter(function (l) { return l.id !== b.getAttribute('data-mk-del'); });
          saveState(); renderMarket();
        });
      });
    }
    function renderMkPhotoPrev() {
      var box = $('#mkImgPrev');
      if (!box) return;
      if (!mkPhotoData) { box.innerHTML = ''; return; }
      showUploadPreview(box, mkPhotoMeta, mkPhotoData,
        function () { var i2 = $('#mkImg'); if (i2) i2.click(); },
        function () { mkPhotoData = ''; mkPhotoMeta = null; var i3 = $('#mkImg'); if (i3) i3.value = ''; });
    }
    renderMkPhotoPrev();
    var mkImgIn = $('#mkImg');
    if (mkImgIn) mkImgIn.addEventListener('change', function () {
      var f = mkImgIn.files && mkImgIn.files[0];
      if (!f) return;
      compressImageFileMeta(f, 640, 0.82).then(function (meta) {
        mkPhotoData = meta.dataUri; mkPhotoMeta = meta; renderMkPhotoPrev();
      }).catch(function () { toast(tr('تعذّر قراءة الصورة', 'Image illisible', 'Could not read image'), 'err'); });
    });
    renderList();
    $('#mkSearch').addEventListener('input', function () { mktFilter.q = this.value; renderList(); });
    attachSearchSpinner($('#mkSearch'));
    $('#mkFilterCat').addEventListener('change', function () { mktFilter.cat = this.value; renderList(); });
    $('#mkSave').addEventListener('click', function () {
      var title = $('#mkTitle').value.trim();
      if (!title) { toast(tr('العنوان مطلوب', 'Titre requis', 'Title required'), 'err'); return; }
      var data = {
        title: title, cat: $('#mkCat').value, price: num($('#mkPrice').value, 0),
        cond: $('#mkCond').value.trim(), contact: $('#mkContact').value.trim(), desc: $('#mkDesc').value.trim(), image: mkPhotoData || '',
      };
      if (mktEditing) {
        var it = state.listings.find(function (l) { return l.id === mktEditing; });
        if (it) Object.assign(it, data);
      } else {
        data.id = uid('l');
        state.listings.unshift(data);
      }
      mktEditing = null;
      mkPhotoData = '';
      mkPhotoMeta = null;
      saveState(); renderMarket();
      toast(tr('حُفظ الإعلان ✓', 'Annonce enregistrée ✓', 'Listing saved ✓'), 'ok');
    });
    var cancel = $('#mkCancel');
    if (cancel) cancel.addEventListener('click', function () { mktEditing = null; mkPhotoData = ''; mkPhotoMeta = null; renderMarket(); });

    // wallet / paid summaries / micro-gigs / escrow (Android Branch 7 economy)
    $$('#marketRoot [data-plans-open]').forEach(function (b) {
      b.addEventListener('click', openPlans);
    });
    $$('#marketRoot [data-topup]').forEach(function (b) {
      b.addEventListener('click', function () {
        state.wallet = (state.wallet || 0) + (+b.getAttribute('data-topup') || 0);
        saveState(); renderMarket();
      });
    });
    var moveBtn = $('#mkMoveEarnings');
    if (moveBtn) moveBtn.addEventListener('click', function () {
      state.wallet = (state.wallet || 0) + (state.earnings || 0);
      state.earnings = 0;
      saveState(); renderMarket();
      toast(tr('تم تحويل الأرباح إلى المحفظة ✓', 'Gains transférés ✓', 'Earnings moved to wallet ✓'), 'ok');
    });
    $$('#marketRoot [data-mkbuy]').forEach(function (b) {
      b.addEventListener('click', function () {
        var item = SEED_MARKET.concat(state.userMarket || []).find(function (x) { return x.id === b.getAttribute('data-mkbuy'); });
        if (!item) return;
        if ((state.wallet || 0) < item.price) { toast(tr('الرصيد غير كافٍ — اشحن محفظتك', 'Solde insuffisant — recharge ton portefeuille', 'Insufficient balance — top up your wallet'), 'err'); return; }
        var authorShare = item.mine ? Math.floor(item.price * 80 / 100) : 0;
        var platformShare = Math.floor(item.price * 20 / 100);
        state.wallet -= item.price;
        state.purchased = state.purchased || [];
        if (state.purchased.indexOf(item.id) < 0) state.purchased.push(item.id);
        state.earnings = (state.earnings || 0) + authorShare;
        state.platformRevenue = (state.platformRevenue || 0) + platformShare;
        saveState(); renderMarket();
        toast(tr('تم الشراء ✓', 'Achat réussi ✓', 'Purchased ✓'), 'ok');
      });
    });
    $$('#marketRoot [data-mkonda]').forEach(function (b) {
      b.addEventListener('click', function () {
        var item = SEED_MARKET.concat(state.userMarket || []).find(function (x) { return x.id === b.getAttribute('data-mkonda'); });
        if (!item) return;
        printHTML(letterDoc(tr('وثيقة ختم ONDA', 'Document tamponné ONDA', 'ONDA-stamped document'),
          '<p><strong>' + esc(item.title) + '</strong></p><p>' + esc(item.body || '') + '</p>' +
          '<p class="dim">' + esc(item.author) + ' • ' + item.price + ' ' + esc(tr('دج', 'DA', 'DZD')) + '</p>'));
      });
    });
    $$('#marketRoot [data-mksumdel]').forEach(function (b) {
      b.addEventListener('click', function () {
        state.userMarket = (state.userMarket || []).filter(function (x) { return x.id !== b.getAttribute('data-mksumdel'); });
        saveState(); renderMarket();
      });
    });
    var pubSum = $('#mkPublishSum');
    if (pubSum) pubSum.addEventListener('click', function () {
      var t = $('#mkSumTitle').value.trim();
      var pr = Math.round(num($('#mkSumPrice').value, 0));
      if (!t || pr <= 0) { toast(tr('العنوان والسعر مطلوبان', 'Titre et prix requis', 'Title and price required'), 'err'); return; }
      state.userMarket = state.userMarket || [];
      state.userMarket.push({ id: uid('mk'), title: t, author: me, price: pr, body: $('#mkSumBody').value.trim(), mine: true });
      saveState(); renderMarket();
      toast(tr('تم نشر الملخص ✓', 'Résumé publié ✓', 'Summary published ✓'), 'ok');
    });
    var pubGig = $('#mkGigPublish');
    if (pubGig) pubGig.addEventListener('click', function () {
      var t = $('#mkGigTitle').value.trim();
      var pr = Math.round(num($('#mkGigPrice').value, 0));
      if (!t || pr <= 0) { toast(tr('عنوان الخدمة والسعر مطلوبان', 'Titre et prix requis', 'Gig title and price required'), 'err'); return; }
      state.microGigs = state.microGigs || [];
      state.microGigs.push({ id: uid('gig'), title: t, category: gigCats[+$('#mkGigCat').value || 0], price: pr, author: me });
      saveState(); renderMarket();
      toast(tr('تم نشر الخدمة ✓', 'Service publié ✓', 'Gig published ✓'), 'ok');
    });
    $$('#marketRoot [data-mkgigbook]').forEach(function (b) {
      b.addEventListener('click', function () {
        var gig = (state.microGigs || []).find(function (x) { return x.id === b.getAttribute('data-mkgigbook'); });
        if (!gig) return;
        if ((state.wallet || 0) < gig.price) { toast(tr('الرصيد غير كافٍ — اشحن محفظتك', 'Solde insuffisant — recharge ton portefeuille', 'Insufficient balance — top up your wallet'), 'err'); return; }
        state.wallet -= gig.price;
        state.escrowOrders = state.escrowOrders || [];
        state.escrowOrders.push({ id: uid('ord'), title: gig.title, category: gig.category, price: gig.price, buyer: me, author: gig.author, status: 'held', date: new Date().toISOString().slice(0, 10) });
        saveState(); renderMarket();
        toast(tr('🔒 تم الحجز عبر الأمين', '🔒 Réservé en escrow', '🔒 Booked via escrow'), 'ok');
      });
    });
    $$('#marketRoot [data-mkgigdel]').forEach(function (b) {
      b.addEventListener('click', function () {
        state.microGigs = (state.microGigs || []).filter(function (x) { return x.id !== b.getAttribute('data-mkgigdel'); });
        saveState(); renderMarket();
      });
    });
    $$('#marketRoot [data-mkescrowrel]').forEach(function (b) {
      b.addEventListener('click', function () {
        var o = (state.escrowOrders || []).find(function (x) { return x.id === b.getAttribute('data-mkescrowrel'); });
        if (!o) return;
        o.status = 'released';
        state.earnings = (state.earnings || 0) + Math.floor(o.price * 80 / 100);
        state.platformRevenue = (state.platformRevenue || 0) + Math.floor(o.price * 20 / 100);
        saveState(); renderMarket();
        toast(tr('تم إطلاق الدفعة ✓', 'Paiement libéré ✓', 'Payment released ✓'), 'ok');
      });
    });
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
      '<label><span>' + esc(tr('من جامعة / إلى جامعة (للتحويل)', 'De / vers (transfert)', 'From / to (transfer)')) + '</span><input id="lgFromTo" class="glass-input" placeholder="UDL-SBA → جامعة أخرى (مثال)"></label>' +
      '<label><span>' + esc(tr('فترة الغياب (للتبرير)', 'Période d’absence', 'Absence period')) + '</span><input id="lgDates" class="glass-input"></label>' +
      '<label><span>' + esc(tr('سبب إضافي', 'Motif supplémentaire', 'Extra reason')) + '</span><input id="lgReason" class="glass-input"></label>' +
      '</div>' +
      '<div class="row gap"><button type="button" class="btn btn-primary" id="lgGen">' + esc(tr('إنشاء الرسالة', 'Générer', 'Generate')) + '</button>' +
      '<button type="button" class="btn btn-glass" id="lgCopy" disabled>' + esc(tr('نسخ', 'Copier', 'Copy')) + '</button>' +
      '<button type="button" class="btn btn-glass" id="lgPrint" disabled>' + esc(tr('طباعة A4', 'Imprimer A4', 'Print A4')) + '</button>' +
      '<button type="button" class="btn btn-primary" id="lgDoc" disabled>' + esc(tr('تصدير Word (.doc)', 'Exporter Word (.doc)', 'Export Word (.doc)')) + '</button>' +
      '<button type="button" class="btn btn-glass" id="lgShare" disabled>' + esc(tr('مشاركة', 'Partager', 'Share')) + '</button></div>' +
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
      var lgBtn = this;
      withLoadingSpinner(lgBtn, $('#lgOut'), function () {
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
      $('#lgDoc').disabled = false;
      $('#lgShare').disabled = false;
      // remember profile specialty convenience
      if (f.to) { /* noop */ }
      return Promise.resolve();
      }, tr('جاري إنشاء الرسالة...', 'Génération de la lettre...', 'Generating letter...'));
    });
    $('#lgCopy').addEventListener('click', function () { if (logLetterLast) copyText(logLetterLast); });
    $('#lgDoc').addEventListener('click', function () {
      if (!logLetterLast) return;
      downloadDoc('admin-letter', tr('رسالة إدارية', 'Lettre administrative', 'Administrative letter'), logLetterLast);
    });
    $('#lgShare').addEventListener('click', function () {
      if (logLetterLast) shareText(tr('رسالة إدارية', 'Lettre administrative', 'Administrative letter'), logLetterLast);
    });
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
      wallet: state.wallet || 0,
      earnings: state.earnings || 0,
      platformRevenue: state.platformRevenue || 0,
      purchased: state.purchased || [],
      userMarket: state.userMarket || [],
      microGigs: state.microGigs || [],
      escrowOrders: state.escrowOrders || [],
      lectures: state.lectures || { subjects: [], sessions: [] },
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
    if (typeof obj.wallet === 'number') state.wallet = obj.wallet;
    if (typeof obj.earnings === 'number') state.earnings = obj.earnings;
    if (typeof obj.platformRevenue === 'number') state.platformRevenue = obj.platformRevenue;
    if (obj.lectures && Array.isArray(obj.lectures.subjects)) state.lectures = obj.lectures;
    if (Array.isArray(obj.purchased)) state.purchased = obj.purchased;
    if (Array.isArray(obj.userMarket)) state.userMarket = obj.userMarket;
    if (Array.isArray(obj.microGigs)) state.microGigs = obj.microGigs;
    if (Array.isArray(obj.escrowOrders)) state.escrowOrders = obj.escrowOrders;
    saveState();
  }
  function importBackupFile(file, done) {
    if (!file) return;
    if (file.size && file.size > 5 * 1024 * 1024) {
      toast(tr('ملف النسخة الاحتياطية كبير جداً — الحد الأقصى 5MB', 'Sauvegarde trop volumineuse — max 5 Mo', 'Backup file too large — max 5MB'), 'err');
      if (done) done(false);
      return;
    }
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
      [tr('مختبر المخترع', 'Labo Inventeur', 'Inventor Lab'), tr('7 أدوات أندرويد الأصلية: صائد المشكلات، TRIZ/SCAMPER، ماذا لو، استوديو النمذجة (معمارية+BOM+كود)، غرفة الفريق، مختبر المحاكاة وبراءة INAPI — أوفلاين أو بالذكاء الاصطناعي، مع تحويل لأي نتيجة إلى عرض.', '7 outils Android d’origine : chasseur de problèmes, TRIZ/SCAMPER, Et si, studio de prototypage (architecture+BOM+code), agents, simulation et brevet INAPI.', '7 original Android tools: Problem Hunter, TRIZ/SCAMPER, What-If, Prototyping Studio (architecture+BOM+code), Agent Room, Simulation Lab & INAPI patent — offline or AI, convertible to decks.')],
      [tr('الأكاديميا', 'Université', 'Academia'), tr('تلخيص محاضرة، بطاقات تعليمية، MCQ تفاعلي، مخطط مراجعة، وتنسيق APA/Chicago/IEEE.', 'Résumé de cours, flashcards, QCM, plan de révision, références APA/Chicago/IEEE.', 'Lecture summary, flashcards, interactive MCQ, revision planner, APA/Chicago/IEEE references.')],
      [tr('التربصات والكفاءة', 'Stages & compétences', 'Internships & skills'), tr('اختبار كفاءة بتخصص حر تكتبه أنت (AI أو بنك تشخيصي أوفلاين) مع شهادة نتيجة، ورسائل تربص/تحفيز A4.', 'Test sur ta spécialité libre (IA ou banque hors-ligne) avec certificat, lettres A4.', 'Competence test on your own typed major (AI or offline bank) with certificate, A4 letters.')],
      [tr('مذكرة 1275', 'Mémoire 1275', 'Thesis 1275'), tr('لوحة BMC تفاعلية من 9 كتل، قائمة تحقق المرسوم، مدقق مشكلة/فرضية، ومحاكي لجنة مناقشة بمؤقت.', 'Canvas BMC interactif, checklist du décret, validateur et jury simulé avec chrono.', 'Interactive 9-block BMC, decree checklist, validator and timed mock jury.')],
      [tr('مُعرِض', 'Présentateur', 'Presenter'), tr('شرائح نصية/جداول/رسوم SVG، إعادة ترتيب، عرض كامل الشاشة مع A−/A+، تحميل HTML مستقل وطباعة PDF.', 'Diapos texte/tableau/graphique, plein écran avec zoom, HTML autonome, impression PDF.', 'Text/table/chart slides, reorder, fullscreen with zoom, standalone HTML, PDF print.')],
      [tr('سوق الطلبة', 'Marché étudiant', 'Student market'), tr('محفظة رقمية، ملخصات مدفوعة 80/20 مع وثائق ONDA، خدمات مصغرة بحجز أمين (escrow)، وإعلانات كتب وأدوات — كلها محفوظة محلياً.', 'Portefeuille, résumés payants 80/20 avec documents ONDA, micro-services en escrow et annonces d’outils — tout en local.', 'Digital wallet, paid 80/20 summaries with ONDA documents, escrow micro-gigs and tool listings — all stored locally.')],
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
    renderLectures();
    renderCampus();
    injectMics();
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
  /* ── Photos: slide images, PNG export, OCR + AI-vision reader ─────────── */
  function compressImageFileMeta(file, maxDim, quality) {
    if (!file) return Promise.reject(new Error('NO_FILE'));
    if (file.size && file.size > 15 * 1024 * 1024) return Promise.reject(new Error('FILE_TOO_LARGE'));
    if (file.type && !/^image\//.test(file.type)) return Promise.reject(new Error('NOT_AN_IMAGE'));
    return new Promise(function (resolve, reject) {
      var url = URL.createObjectURL(file);
      var img = new Image();
      img.onload = function () {
        try {
          var w = img.naturalWidth || img.width, h = img.naturalHeight || img.height;
          var scale = Math.min(1, maxDim / Math.max(w, h));
          var cw = Math.max(1, Math.round(w * scale)), ch = Math.max(1, Math.round(h * scale));
          var cv = document.createElement('canvas');
          cv.width = cw; cv.height = ch;
          var cx = cv.getContext('2d');
          cx.drawImage(img, 0, 0, cw, ch);
          resolve({ dataUri: cv.toDataURL('image/jpeg', quality == null ? 0.82 : quality), w: cw, h: ch });
        } catch (e) { reject(e); }
        URL.revokeObjectURL(url);
      };
      img.onerror = function () { URL.revokeObjectURL(url); reject(new Error('IMG_LOAD')); };
      img.src = url;
    });
  }
  function compressImageFile(file, maxDim, quality) {
    return compressImageFileMeta(file, maxDim, quality).then(function (m) { return m.dataUri; });
  }
  function imgSizeKb(dataUri) {
    var b64 = String(dataUri || '').split(',')[1] || '';
    return Math.max(1, Math.round(b64.length * 3 / 4 / 1024));
  }
  function imgMetaText(meta, dataUri) {
    var dims = meta && meta.w ? (meta.w + '×' + meta.h + ' • ') : '';
    return dims + imgSizeKb(dataUri || (meta && meta.dataUri)) + ' KB';
  }
  function uploadBadgeHtml() {
    return '<span class="upload-badge ok">✅ ' + esc(tr('تم رفع الصورة بنجاح', 'Image importée', 'Image uploaded')) + '</span>';
  }
  function showUploadPreview(box, meta, dataUri, onChange, onRemove) {
    if (!box || !dataUri) return;
    box.innerHTML =
      '<div class="upload-card">' +
      '<img class="upload-thumb" src="' + dataUri + '" alt="">' +
      '<div class="row gap" style="align-items:center;flex-wrap:wrap">' + uploadBadgeHtml() +
      '<span class="dim small">' + esc(imgMetaText(meta, dataUri)) + '</span></div>' +
      '<div class="row gap">' +
      '<button type="button" class="btn btn-glass up-change">' + esc(tr('تغيير الصورة', 'Changer l’image', 'Change image')) + '</button>' +
      '<button type="button" class="btn btn-danger up-remove">' + esc(tr('حذف', 'Supprimer', 'Remove')) + '</button>' +
      '</div></div>';
    var ch = box.querySelector('.up-change'), rm = box.querySelector('.up-remove');
    if (ch) ch.addEventListener('click', function () { if (onChange) onChange(); });
    if (rm) rm.addEventListener('click', function () { box.innerHTML = ''; if (onRemove) onRemove(); });
  }

  /* ── Bottom search spinner (below every search input) ─────────────────── */
  var searchSpinTimers = (typeof WeakMap !== 'undefined') ? new WeakMap() : null;
  function ensureSearchSpinner(input) {
    if (!input) return null;
    if (input._spinEl && document.contains(input._spinEl)) return input._spinEl;
    var sp = document.createElement('div');
    sp.className = 'search-bottom-spinner';
    sp.setAttribute('aria-live', 'polite');
    sp.innerHTML = '<span class="spin-ring" aria-hidden="true"></span><span>' + esc(tr('جاري البحث...', 'Recherche en cours...', 'Searching...')) + '</span>';
    var parent = input.parentElement;
    if (!parent) return null;
    if (parent.classList.contains('search-wrap')) parent.appendChild(sp);
    else parent.insertBefore(sp, input.nextSibling);
    input._spinEl = sp;
    return sp;
  }
  function pulseSearchSpinner(input) {
    var sp = ensureSearchSpinner(input);
    if (!sp) return;
    sp.classList.add('on');
    if (searchSpinTimers) {
      var t = searchSpinTimers.get(input);
      if (t) clearTimeout(t);
      searchSpinTimers.set(input, setTimeout(function () { sp.classList.remove('on'); }, 340));
    } else {
      setTimeout(function () { sp.classList.remove('on'); }, 340);
    }
  }
  function attachSearchSpinner(input) {
    if (!input || input._spinWired) return;
    input._spinWired = true;
    ensureSearchSpinner(input);
    input.addEventListener('input', function () { pulseSearchSpinner(input); });
  }

  function ocrExtractText(imageSource) {
    return new Promise(function (resolve, reject) {
      if (typeof window.Tesseract === 'undefined' || !window.Tesseract.recognize) { reject(new Error('OCR_UNAVAILABLE')); return; }
      var lg = lang() === 'fr' ? 'fra' : (lang() === 'en' ? 'eng' : 'ara');
      window.Tesseract.recognize(imageSource, lg).then(function (res) {
        resolve(((res && res.data && res.data.text) || '').trim());
      }).catch(reject);
    });
  }
  function photoTextFromFile(file) {
    return compressImageFile(file, 1280, 0.82).then(function (dataUri) {
      var prompt = tr('استخرج كل النص الظاهر في هذه الصورة حرفياً، وحافظ على العناوين والأسطر. إن وُجد مخطط أو رسم فصِفه باختصار بعد النص.', 'Extrais fidèlement tout le texte visible dans cette image, titres et lignes inclus. Si un schéma existe, décris-le brièvement après le texte.', 'Transcribe ALL visible text in this image faithfully, preserving headings and lines. If there is a diagram, briefly describe it after the text.');
      var canVision = !!(window.RafiqAI && window.RafiqAI.visionSupported && window.RafiqAI.visionSupported());
      var visionP = canVision
        ? window.RafiqAI.chatVision(prompt, dataUri, 2048)
        : Promise.reject(new Error('VISION_OFF'));
      return visionP.catch(function () { return ocrExtractText(dataUri); });
    });
  }
  function attachSlideImage(file) {
    var d = activeDeck();
    if (!d || !d.slides[presState.slideIdx]) return;
    compressImageFileMeta(file, 1280, 0.82).then(function (meta) {
      d.slides[presState.slideIdx].image = meta.dataUri;
      d.slides[presState.slideIdx].imageMeta = { w: meta.w, h: meta.h };
      saveState(); renderPresenter();
      toast(tr('أُضيفت الصورة للشريحة ✓', 'Image ajoutée à la diapo ✓', 'Image added to slide ✓'), 'ok');
    }).catch(function () {
      toast(tr('تعذّر قراءة الصورة', 'Image illisible', 'Could not read image'), 'err');
    });
  }
  function wrapTextPng(cx, text, x, y, maxW, lh, maxLines) {
    var words = String(text || '').split(/\s+/).filter(Boolean);
    var line = '', lines = [];
    for (var i = 0; i < words.length; i++) {
      var test = line ? line + ' ' + words[i] : words[i];
      if (cx.measureText(test).width > maxW && line) {
        lines.push(line); line = words[i];
        if (lines.length >= maxLines) break;
      } else line = test;
    }
    if (line && lines.length < maxLines) lines.push(line);
    lines.forEach(function (ln, li) { cx.fillText(ln, x, y + li * lh); });
    return y + lines.length * lh;
  }
  function drawTablePng(cx, t, x, y, w) {
    var headers = t.headers || [], rows = t.rows || [];
    var cols = Math.max(1, headers.length);
    var cw = w / cols, ch = 54;
    cx.textAlign = 'center';
    cx.font = '700 30px Cairo, sans-serif';
    headers.forEach(function (hdr, ci) {
      cx.fillStyle = '#1e293b'; cx.fillRect(x + ci * cw, y, cw, ch);
      cx.strokeStyle = 'rgba(148,163,184,.6)'; cx.strokeRect(x + ci * cw, y, cw, ch);
      cx.fillStyle = '#facc15'; cx.fillText(String(hdr), x + ci * cw + cw / 2, y + 12);
    });
    cx.font = '400 28px Cairo, sans-serif';
    rows.forEach(function (r, ri) {
      var ry = y + ch * (ri + 1);
      r.forEach(function (c, ci) {
        cx.fillStyle = ri % 2 ? 'rgba(30,41,59,.55)' : 'rgba(15,23,42,.55)';
        cx.fillRect(x + ci * cw, ry, cw, ch);
        cx.strokeStyle = 'rgba(148,163,184,.6)'; cx.strokeRect(x + ci * cw, ry, cw, ch);
        cx.fillStyle = '#ffffff'; cx.fillText(String(c), x + ci * cw + cw / 2, ry + 12);
      });
    });
    return y + ch * (rows.length + 1) + 10;
  }
  function drawChartPng(cx, chart, x, y, w, h) {
    var data = parseChartData(chart.data || '');
    if (!data.length) return y;
    var max = Math.max.apply(null, data.map(function (d) { return d.value; })) || 1;
    var kind = chart.kind || 'bar';
    var baseY = y + h - 46;
    cx.textAlign = 'center';
    if (kind === 'pie') {
      var cxp = x + w / 2, cyp = y + h / 2 - 10, r = Math.min(w, h) / 2 - 30;
      var total = data.reduce(function (a, d) { return a + d.value; }, 0) || 1;
      var ang = -Math.PI / 2;
      data.forEach(function (d, i) {
        var sweep = (d.value / total) * Math.PI * 2;
        cx.beginPath(); cx.moveTo(cxp, cyp);
        cx.arc(cxp, cyp, r, ang, ang + sweep); cx.closePath();
        cx.fillStyle = PALETTE[i % PALETTE.length]; cx.fill();
        ang += sweep;
      });
      cx.fillStyle = '#ffffff'; cx.font = '400 26px Cairo, sans-serif';
      cx.fillText(data.map(function (d) { return d.label + ': ' + d.value; }).join('  •  '), x + w / 2, baseY + 8);
      return baseY + 34;
    }
    if (kind === 'line') {
      cx.strokeStyle = '#818cf8'; cx.lineWidth = 5; cx.beginPath();
      data.forEach(function (d, i) {
        var px = x + 40 + (w - 80) * (data.length === 1 ? 0.5 : i / (data.length - 1));
        var py = baseY - (d.value / max) * (h - 120);
        if (i === 0) cx.moveTo(px, py); else cx.lineTo(px, py);
        cx.fillStyle = PALETTE[i % PALETTE.length];
        cx.beginPath(); cx.arc(px, py, 9, 0, Math.PI * 2); cx.fill();
      });
      cx.stroke();
    } else {
      var gap = (w - 80) / Math.max(1, data.length);
      var bw = Math.min(150, gap * 0.62);
      data.forEach(function (d, i) {
        var bh = (d.value / max) * (h - 130);
        var bx = x + 40 + i * gap + (gap - bw) / 2;
        cx.fillStyle = PALETTE[i % PALETTE.length];
        cx.fillRect(bx, baseY - bh, bw, bh);
        cx.fillStyle = '#ffffff'; cx.font = '700 28px Cairo, sans-serif';
        cx.fillText(String(d.value), bx + bw / 2, baseY - bh - 36);
      });
    }
    cx.strokeStyle = 'rgba(226,232,240,.7)'; cx.lineWidth = 3;
    cx.beginPath(); cx.moveTo(x + 30, baseY); cx.lineTo(x + w - 30, baseY); cx.stroke();
    cx.fillStyle = '#e2e8f0'; cx.font = '400 26px Cairo, sans-serif';
    var step = Math.max(1, Math.floor(data.length / 8));
    data.forEach(function (d, i) {
      if (i % step) return;
      var px = kind === 'line'
        ? x + 40 + (w - 80) * (data.length === 1 ? 0.5 : i / (data.length - 1))
        : x + 40 + i * ((w - 80) / Math.max(1, data.length)) + ((w - 80) / Math.max(1, data.length)) / 2;
      cx.fillText(String(d.label).slice(0, 14), px, baseY + 10);
    });
    return baseY + 44;
  }
  function renderSlidePng(slide, idx, total, base) {
    return new Promise(function (resolve) {
      var W = 1920, H = 1080, rtl = lang() === 'ar';
      function draw(img) {
        try {
          var cv = document.createElement('canvas'); cv.width = W; cv.height = H;
          var cx = cv.getContext('2d');
          if (!cx) { resolve(); return; }
          cx.fillStyle = '#0b0f19'; cx.fillRect(0, 0, W, H);
          cx.textBaseline = 'top';
          var tx = rtl ? W - 110 : 110;
          cx.textAlign = rtl ? 'right' : 'left';
          var y = 64;
          cx.fillStyle = '#facc15'; cx.font = '900 62px Cairo, sans-serif';
          y = wrapTextPng(cx, slide.title || '', tx, y, W - 220, 76, 3) + 18;
          if (slide.subtitle) {
            cx.fillStyle = '#e2e8f0'; cx.font = '700 36px Cairo, sans-serif';
            y = wrapTextPng(cx, slide.subtitle, tx, y, W - 220, 48, 2) + 14;
          }
          if (slide.type === 'table' && slide.table) {
            drawTablePng(cx, slide.table, 110, y, W - 220);
          } else if (slide.type === 'chart' && slide.chart) {
            var yy = drawChartPng(cx, slide.chart, 110, y, W - 220, 460);
            if (slide.body) {
              cx.textAlign = rtl ? 'right' : 'left';
              cx.fillStyle = '#ffffff'; cx.font = '400 32px Cairo, sans-serif';
              wrapTextPng(cx, slide.body, tx, yy + 16, W - 220, 44, 3);
            }
          } else if (slide.body) {
            cx.fillStyle = '#ffffff'; cx.font = '400 34px Cairo, sans-serif';
            wrapTextPng(cx, slide.body, tx, y, slide.image ? (W - 220 - 620) : (W - 220), 50, 9);
          }
          if (slide.image && img) {
            var iw = 560, ih = 330;
            var ix = rtl ? 110 : W - 110 - iw, iy = H - 110 - ih;
            cx.drawImage(img, ix, iy, iw, ih);
            cx.strokeStyle = 'rgba(250,204,21,.85)'; cx.lineWidth = 4; cx.strokeRect(ix, iy, iw, ih);
          }
          cx.fillStyle = 'rgba(226,232,240,.85)'; cx.font = '700 26px Cairo, sans-serif';
          cx.textAlign = rtl ? 'left' : 'right';
          cx.fillText((idx + 1) + ' / ' + total, rtl ? 110 : W - 110, H - 58);
          if (cv.toBlob) {
            cv.toBlob(function (b) { if (b) download(base + '-' + (idx + 1) + '.png', b); resolve(); }, 'image/png');
          } else resolve();
        } catch (e) { resolve(); }
      }
      if (slide.image) {
        var im = new Image();
        im.onload = function () { draw(im); };
        im.onerror = function () { draw(null); };
        im.src = slide.image;
      } else draw(null);
    });
  }
  function exportDeckPng(deck) {
    if (!deck || !deck.slides.length) {
      toast(tr('لا شرائح للتصدير', 'Aucune diapo à exporter', 'No slides to export'), 'err');
      return;
    }
    var base = (deck.name || 'slide').replace(/[^\w\u0600-\u06FF-]+/g, '-').slice(0, 40) || 'slide';
    toast(tr('جارٍ تصدير صور الشرائح…', 'Export des images…', 'Exporting slide images…'), 'ok');
    var chain = Promise.resolve();
    deck.slides.forEach(function (s, i) {
      chain = chain.then(function () { return renderSlidePng(s, i, deck.slides.length, base); });
    });
    chain.then(function () {
      toast(tr('تم تصدير صور الشرائح ✓', 'Images exportées ✓', 'Slide images exported ✓'), 'ok');
    });
  }

  /* ── دروسي (My Lectures): subject folders, Cours/TD/TP, IndexedDB pages ── */
  var LEC_BRIEFING_KEY = 'rafiq_lectures_briefing_dismissed';
  var lecturesGateBypass = false;
  var lecturesPendingReturn = false;
  var lecturesView = null; // {subjectId, tab}
  var lecQuery = '';
  var LEC_DAY_IDX = [1, 2, 3, 4, 5, 6, 0]; // Monday-first display order; values are JS getDay()
  var LEC_DAY_NAMES = {
    ar: ['الأحد', 'الاثنين', 'الثلاثاء', 'الأربعاء', 'الخميس', 'الجمعة', 'السبت'],
    fr: ['Dimanche', 'Lundi', 'Mardi', 'Mercredi', 'Jeudi', 'Vendredi', 'Samedi'],
    en: ['Sunday', 'Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday', 'Saturday'],
  };
  function lecStore() {
    if (!state.lectures || !Array.isArray(state.lectures.subjects)) state.lectures = { subjects: [], sessions: [] };
    if (!Array.isArray(state.lectures.sessions)) state.lectures.sessions = [];
    return state.lectures;
  }
  function lecSubjects() { return lecStore().subjects; }
  function lecSessions() { return lecStore().sessions; }
  function lecSubjectById(id) {
    var l = lecSubjects();
    for (var i = 0; i < l.length; i++) if (l[i].id === id) return l[i];
    return null;
  }
  function lecSessionById(id) {
    var l = lecSessions();
    for (var i = 0; i < l.length; i++) if (l[i].id === id) return l[i];
    return null;
  }
  function lecCounts(subjectId) {
    var c = { cours: 0, td: 0, tp: 0 };
    lecSessions().forEach(function (x) {
      if (x.subjectId !== subjectId) return;
      if (x.type === 'td') c.td++; else if (x.type === 'tp') c.tp++; else c.cours++;
    });
    return c;
  }
  function lecNextNum(subjectId, type) {
    var max = 0;
    lecSessions().forEach(function (x) { if (x.subjectId === subjectId && x.type === type && x.num > max) max = x.num; });
    return max + 1;
  }
  function lecPad(n) { return (n < 10 ? '0' : '') + n; }
  function lecTypeShort(t) { return t === 'td' ? 'TD' : (t === 'tp' ? 'TP' : 'Cours'); }
  function lecTypeLabel(t) {
    if (t === 'td') return tr('أعمال موجهة (TD)', 'Travaux dirigés (TD)', 'Tutorial (TD)');
    if (t === 'tp') return tr('أعمال تطبيقية (TP)', 'Travaux pratiques (TP)', 'Lab (TP)');
    return tr('محاضرة (Cours)', 'Cours', 'Lecture (Cours)');
  }
  function lecDayName(idx) {
    var names = LEC_DAY_NAMES[lang()] || LEC_DAY_NAMES.ar;
    var i = (+idx) % 7;
    if (i < 0) i += 7;
    return names[i] || '';
  }
  function lecTodayIso() {
    var d = new Date();
    var mm = (d.getMonth() + 1 < 10 ? '0' : '') + (d.getMonth() + 1);
    var dd = (d.getDate() < 10 ? '0' : '') + d.getDate();
    return d.getFullYear() + '-' + mm + '-' + dd;
  }
  function lecDayIdxFromIso(iso) {
    var parts = String(iso || '').split('-');
    if (parts.length !== 3) return new Date().getDay();
    var d = new Date(+parts[0], +parts[1] - 1, +parts[2]);
    return isNaN(d.getTime()) ? new Date().getDay() : d.getDay();
  }
  function lecFmtDate(iso) {
    var parts = String(iso || '').split('-');
    if (parts.length !== 3) return String(iso || '');
    return parts[2] + '/' + parts[1] + '/' + parts[0];
  }
  function lecAutoTitle(subject, type, num, dateIso) {
    return lecTypeShort(type) + ' ' + lecPad(num) + ' — ' + (subject ? subject.name : '') + ' (' + lecFmtDate(dateIso) + ')';
  }
  function lecMatchSchedule() {
    var todayIdx = new Date().getDay();
    var subs = lecSubjects();
    for (var i = 0; i < subs.length; i++) {
      var sch = subs[i].schedule || [];
      for (var j = 0; j < sch.length; j++) {
        if (+sch[j].day === todayIdx) return { subject: subs[i], entry: sch[j] };
      }
    }
    return null;
  }
  function lecResolveAuto(ctxSubjectId, ctxType) {
    var subj = ctxSubjectId ? lecSubjectById(ctxSubjectId) : null;
    var type = ctxType || 'cours';
    if (!subj) {
      var m = lecMatchSchedule();
      if (m) { subj = m.subject; type = m.entry.type || type; }
    }
    if (!subj && lecSubjects().length) subj = lecSubjects()[0];
    return { subject: subj, type: type };
  }
  function lecTotals() {
    var cours = 0, td = 0, tp = 0;
    lecSessions().forEach(function (x) {
      if (x.type === 'td') td++; else if (x.type === 'tp') tp++; else cours++;
    });
    return { subjects: lecSubjects().length, cours: cours, td: td, tp: tp, aiOn: lecAiInfo().on };
  }
  function lecAiInfo() {
    var on = false, provName = '';
    try {
      if (window.RafiqAI && window.RafiqAI.hasKey && window.RafiqAI.hasKey()) {
        on = true;
        var st = window.RafiqAI.getSettings();
        if (window.RafiqAI.resolveProvider) {
          var rp = window.RafiqAI.resolveProvider(st.apiKey, st.provider);
          if (rp) provName = rp.shortName || rp.name || st.provider || '';
        }
        if (!provName) provName = st.provider || '';
      }
    } catch (e) {}
    return { on: on, provider: provName };
  }
  function lecAiBannerHtml() {
    var info = lecAiInfo();
    if (info.on) {
      return '<div class="card lec-ai-ok"><p style="margin:0"><strong>🟢 ' + esc(tr('الذكاء الاصطناعي مُفعّل وجاهز', 'L’IA est activée et prête', 'AI is active and ready')) + (info.provider ? ' — ' + esc(info.provider) : '') + '</strong></p>' +
        '<p class="dim small" style="margin:6px 0 0">' + esc(tr('سيقرأ الذكاء الاصطناعي صفحاتك المُصوّرة تلقائياً (Vision)، ويصنّف الحصة محاضرة Cours أم TD، ويولّد ملخصات وشرائح عرض فورية من كل درس.', 'L’IA lira automatiquement vos pages photographiées (Vision), classera la séance Cours ou TD et générera résumés et diapositives instantanés.', 'AI Vision will automatically read your photographed pages, classify the session as Cours or TD, and generate instant summaries and presentation slides.')) + '</p></div>';
    }
    return '<div class="card lec-ai-warn"><p style="margin:0"><strong>🟡 ' + esc(tr('الذكاء الاصطناعي غير مُفعّل (الوضع الأوفلاين نشط)', 'IA non activée (mode hors-ligne actif)', 'AI not activated (offline mode active)')) + '</strong></p>' +
      '<p class="dim small" style="margin:6px 0 0">' + esc(tr('يمكنك التصوير والتنظيم والأرشفة كاملة دون اتصال، وسيتولى OCR المحلي استخراج النص. فعّل مفتاحك الشخصي لتصنيف تلقائي أذكى وتلخيص فوري بالذكاء الاصطناعي.', 'Capture, classement et archivage fonctionnent entièrement hors-ligne ; l’OCR local extraira le texte. Activez votre clé pour un classement automatique plus intelligent et des résumés instantanés.', 'Capture, filing and archiving work fully offline with local OCR. Activate your personal key for smarter auto-classification and instant AI summaries.')) + '</p>' +
      '<button type="button" class="btn btn-primary mt" id="lbActivate">⚡ ' + esc(tr('تفعيل الذكاء الاصطناعي الآن', 'Activer l’IA maintenant', 'Activate AI now')) + '</button></div>';
  }
  function openLecturesBriefing() {
    var body = $('#lbBody');
    if (!body) return;
    body.innerHTML = lecAiBannerHtml() +
      '<div class="grid3 mt">' +
      '<div class="card lb-guide"><h4>⚡ ' + esc(tr('توجيه تلقائي للمادة ونوع الحصة', 'Routage automatique matière & type', 'Auto subject & session routing')) + '</h4><p class="dim small" style="margin:0">' + esc(tr('يكتشف تلقائياً المادة ويفصل المحاضرات (Cours) عن الأعمال الموجهة (TD) عبر المجلد النشط أو الجدول الأسبوعي أو قراءة ترويسة الصفحة بـ AI/OCR.', 'Détecte automatiquement la matière et sépare les Cours des TD via le dossier actif, l’emploi du temps ou l’en-tête lu par IA/OCR.', 'Automatically detects the subject and separates Lectures (Cours) from Tutorials (TD) via the active folder, weekly timetable, or an AI/OCR header scan.')) + '</p></div>' +
      '<div class="card lb-guide"><h4>🔢 ' + esc(tr('ترقيم وتأريخ تلقائي مستقل', 'Numérotation & datation automatiques', 'Independent auto numbering & dating')) + '</h4><p class="dim small" style="margin:0">' + esc(tr('يمنح كل درس رقمه التسلسلي المستقل (محاضرة 01، TD 01…) ويسجل اليوم والتاريخ تلقائياً دون خلط السلاسل.', 'Attribue à chaque séance son numéro indépendant (Cours 01, TD 01…) et enregistre le jour et la date automatiquement.', 'Gives each session its own sequence number (Lecture 01, TD 01…) and records the exact day and date automatically.')) + '</p></div>' +
      '<div class="card lb-guide"><h4>✨ ' + esc(tr('تحويل فوري بالذكاء الاصطناعي', 'Conversion instantanée par IA', 'Instant AI conversion')) + '</h4><p class="dim small" style="margin:0">' + esc(tr('يحوّل الصفحات المُصوّرة إلى نص مهيكل وملخصات أو عروض تقديمية بنقرة واحدة داخل Academia والمُعرِض.', 'Convertit les pages photographiées en texte structuré, résumés ou présentations en un clic dans Academia et le Présentateur.', 'Turns photographed pages into structured text, summaries or decks in one tap inside Academia and Presenter.')) + '</p></div>' +
      '</div>' +
      '<label class="check-row mt"><input type="checkbox" id="lbDontShow"><span>' + esc(tr('عدم إظهار هذه الملاحظات تلقائياً في المرات القادمة', 'Ne plus afficher ces notes automatiquement', 'Don’t show these notes automatically next time')) + '</span></label>' +
      '<button type="button" class="btn btn-primary full mt" id="lbEnter">🚀 ' + esc(tr('دخول إلى دروسي (الوضع الأوتوماتيكي مُفعّل)', 'Entrer dans Mes cours (mode automatique activé)', 'Enter My Lectures (automatic mode on)')) + '</button>';
    var act = $('#lbActivate');
    if (act) act.addEventListener('click', function () {
      lecturesPendingReturn = true;
      closeModal('lecturesBriefingModal');
      wireApiModal();
      openModal('apiModal');
    });
    var enter = $('#lbEnter');
    if (enter) enter.addEventListener('click', enterLectures);
    openModal('lecturesBriefingModal');
  }
  function enterLectures() {
    var cb = document.getElementById('lbDontShow');
    if (cb && cb.checked) {
      try { localStorage.setItem(LEC_BRIEFING_KEY, '1'); } catch (e) {}
    }
    lecturesGateBypass = true;
    closeModal('lecturesBriefingModal');
    if (currentRoute() === 'lectures') renderLectures();
    else location.hash = '#lectures';
  }
  function afterModalClose(id) {
    if (id === 'apiModal' && lecturesPendingReturn) {
      lecturesPendingReturn = false;
      lecturesGateBypass = true;
      refreshApiDot();
      if (currentRoute() === 'lectures') renderLectures();
      else location.hash = '#lectures';
    }
  }

  /* ── IndexedDB: lecture page binaries (photos/files), metadata in state ── */
  var lecturesIdbPromise = null;
  function openLecturesDB() {
    if (lecturesIdbPromise) return lecturesIdbPromise;
    lecturesIdbPromise = new Promise(function (resolve, reject) {
      if (typeof indexedDB === 'undefined') { reject(new Error('IDB_UNAVAILABLE')); return; }
      var rq;
      try { rq = indexedDB.open('RafiqLecturesDB', 2); } catch (e) { reject(e); return; }
      rq.onupgradeneeded = function () {
        var db = rq.result;
        if (db.objectStoreNames && !db.objectStoreNames.contains('pages')) db.objectStoreNames.createObjectStore('pages', { keyPath: 'id' });
        if (db.objectStoreNames && !db.objectStoreNames.contains('facilityPhotos')) db.objectStoreNames.createObjectStore('facilityPhotos', { keyPath: 'id' });
      };
      rq.onsuccess = function () { resolve(rq.result); };
      rq.onerror = function () { lecturesIdbPromise = null; reject(rq.error); };
    });
    return lecturesIdbPromise;
  }
  function idbPutPage(rec) {
    return openLecturesDB().then(function (db) {
      return new Promise(function (resolve) {
        try {
          var rq = db.transaction('pages', 'readwrite').objectStore('pages').put(rec);
          rq.onsuccess = function () { resolve(true); };
          rq.onerror = function () { resolve(false); };
        } catch (e) { resolve(false); }
      });
    }).catch(function () { return false; });
  }
  function idbGetPage(id) {
    return openLecturesDB().then(function (db) {
      return new Promise(function (resolve) {
        try {
          var rq = db.transaction('pages', 'readonly').objectStore('pages').get(id);
          rq.onsuccess = function () { resolve(rq.result || null); };
          rq.onerror = function () { resolve(null); };
        } catch (e) { resolve(null); }
      });
    }).catch(function () { return null; });
  }
  function idbDeletePage(id) {
    return openLecturesDB().then(function (db) {
      return new Promise(function (resolve) {
        try {
          var rq = db.transaction('pages', 'readwrite').objectStore('pages').delete(id);
          rq.onsuccess = function () { resolve(true); };
          rq.onerror = function () { resolve(false); };
        } catch (e) { resolve(false); }
      });
    }).catch(function () { return false; });
  }
  function lecOcrImage(dataUri) {
    var prompt = tr('استخرج كل النص الظاهر في هذه الصفحة من المحاضرة أو سلسلة TD حرفياً، مع الحفاظ على العناوين والأسطر. إن وُجد مخطط فصِفه باختصار بعد النص.', 'Transcris fidèlement tout le texte visible sur cette page de cours ou de TD, titres et lignes inclus. Si un schéma existe, décris-le brièvement après le texte.', 'Transcribe ALL visible text on this lecture/TD page faithfully, preserving headings and lines. If there is a diagram, briefly describe it after the text.');
    var canVision = !!(window.RafiqAI && window.RafiqAI.visionSupported && window.RafiqAI.visionSupported());
    var p = canVision ? window.RafiqAI.chatVision(prompt, dataUri, 2048) : Promise.reject(new Error('VISION_OFF'));
    return p.catch(function () { return ocrExtractText(dataUri); });
  }
  function lecSessionText(sess) {
    if (sess.ocrText) return Promise.resolve(sess.ocrText);
    var parts = [];
    var chain = Promise.resolve();
    sess.pages.forEach(function (pg) {
      chain = chain.then(function () {
        return idbGetPage(pg.id).then(function (rec) {
          var dataUri = (rec && rec.dataUri) || pg.dataUri || '';
          if (pg.kind === 'image' && dataUri) {
            return lecOcrImage(dataUri).then(function (t) { parts.push(t); });
          }
          if (rec && rec.blob && /^text\//.test(pg.mime || '') && rec.blob.text) {
            return rec.blob.text().then(function (t) { parts.push(t); });
          }
          return null;
        }).catch(function () { return null; });
      });
    });
    return chain.then(function () {
      sess.ocrText = parts.join('\n\n');
      saveState();
      return sess.ocrText;
    });
  }
  function lecExtractiveSummary(text) {
    var lines = String(text || '').split(/\n+/).map(function (l) { return l.trim(); }).filter(function (l) { return l.length > 25; });
    return lines.slice(0, 6).join('\n');
  }
  function lecClassifyText(txt) {
    var t = String(txt || '').toLowerCase();
    if (/(أعمال موجهة|اعمال موجهة|أعمال موجّهة|travaux dirigés|travaux diriges|\btd\b|سلسلة تمارين|serie d|تمارين)/.test(t)) return 'td';
    if (/(محاضرة|cours\b|مقرر|درس|leçon|lecture)/.test(t)) return 'cours';
    return null;
  }

  /* ── دروسي branch rendering ────────────────────────────────────────────── */
  function renderLectures() {
    var root = $('#lecturesRoot');
    if (!root) return;
    var t = lecTotals();
    var info = lecAiInfo();
    root.innerHTML =
      '<div class="page-head"><h1>' + esc(tr('📚 دروسي', '📚 Mes cours', '📚 My Lectures')) + '</h1>' +
      '<p>' + esc(tr('محاضرات وTD وTP لكل مادة في مجلدات مستقلة — تصوير ذكي، ترقيم تلقائي، وأرشفة دون اتصال في IndexedDB.', 'Cours, TD et TP par matière dans des dossiers séparés — capture intelligente, numérotation auto, archivage hors-ligne IndexedDB.', 'Lectures, tutorials & labs per subject in separate folders — smart capture, auto numbering, offline IndexedDB archiving.')) + '</p></div>' +
      '<div class="card"><div class="row gap" style="justify-content:space-between;align-items:center;flex-wrap:wrap">' +
      '<div class="row gap"><button type="button" class="btn btn-glass" id="lecBriefBtn">ℹ️ ' + esc(tr('ملاحظات وحالة AI', 'Notes & état IA', 'Notes & AI status')) + '</button>' +
      '<button type="button" class="btn btn-primary" id="lecNewSubject">+ ' + esc(tr('مادة جديدة', 'Nouvelle matière', 'New subject')) + '</button>' +
      '<button type="button" class="btn btn-glass" id="lecQuickAdd">📷 ' + esc(tr('إضافة درس / TD', 'Ajouter cours / TD', 'Add lecture / TD')) + '</button></div>' +
      '<span class="dim small"><span class="ai-dot-live' + (info.on ? '' : ' ai-dot-off') + '" aria-hidden="true"></span> ' + esc(info.on ? (tr('الذكاء الاصطناعي مفعّل', 'IA activée', 'AI active') + (info.provider ? ' — ' + info.provider : '')) : tr('الوضع الأوفلاين (OCR محلي)', 'Mode hors-ligne (OCR local)', 'Offline mode (local OCR)')) + '</span>' +
      '</div>' +
      '<div class="row gap mt"><span class="pill">' + esc(t.subjects + ' ' + tr('مواد', 'matières', 'subjects')) + '</span><span class="pill ok">' + esc(t.cours + ' ' + tr('محاضرات', 'cours', 'lectures')) + '</span><span class="pill warn">' + esc(t.td + ' TD') + '</span>' + (t.tp ? '<span class="pill">' + esc(t.tp + ' TP') + '</span>' : '') + '</div>' +
      '<div class="search-wrap mt"><input id="lecSearch" type="search" class="glass-input" placeholder="' + esc(tr('ابحث داخل محتوى الصور والنصوص والعناوين…', 'Rechercher dans le contenu (images, texte, titres)…', 'Search inside photos, text & titles…')) + '" value="' + esc(lecQuery) + '"></div>' +
      '</div>' +
      '<div id="lecBody">' + lecBodyHtml() + '</div>';
    var briefBtn = $('#lecBriefBtn');
    if (briefBtn) briefBtn.addEventListener('click', function () { openLecturesBriefing(); });
    var newSubBtn = $('#lecNewSubject');
    if (newSubBtn) newSubBtn.addEventListener('click', function () { openLectureSubjectForm(null); });
    var quickAdd = $('#lecQuickAdd');
    if (quickAdd) quickAdd.addEventListener('click', function () {
      openLectureUpload({
        subjectId: lecturesView ? lecturesView.subjectId : null,
        type: lecturesView ? lecturesView.tab : 'cours',
      });
    });
    var ls = $('#lecSearch');
    if (ls) {
      attachSearchSpinner(ls);
      ls.addEventListener('input', function () { lecQuery = this.value; refreshLecBody(); });
    }
    wireLecBody(root);
  }
  function refreshLecBody() {
    var b = $('#lecBody');
    if (!b) { renderLectures(); return; }
    b.innerHTML = lecBodyHtml();
    wireLecBody(b);
  }
  function lecBodyHtml() {
    return lecturesView ? lecSubjectViewHtml() : lecGridHtml();
  }
  function lecGridHtml() {
    var subs = lecSubjects();
    var q = (lecQuery || '').trim().toLowerCase();
    if (q) {
      subs = subs.filter(function (s) {
        if ((s.name || '').toLowerCase().indexOf(q) >= 0) return true;
        return lecSessions().some(function (x) { return x.subjectId === s.id && lecSessMatches(x, q); });
      });
    }
    if (!lecSubjects().length) {
      return '<div class="card mt"><h3>' + esc(tr('لا مواد بعد', 'Aucune matière pour l’instant', 'No subjects yet')) + '</h3>' +
        '<p class="dim">' + esc(tr('أنشئ أول مجلد مادة لتنظيم محاضراتك وأعمالك الموجهة TD والتطبيقية TP منفصلة تماماً لكل مادة.', 'Crée ton premier dossier de matière pour organiser Cours, TD et TP séparément par matière.', 'Create your first subject folder to keep Cours, TD and TP completely separate per subject.')) + '</p>' +
        '<button type="button" class="btn btn-primary" id="lecEmptyNew">+ ' + esc(tr('مادة جديدة', 'Nouvelle matière', 'New subject')) + '</button></div>';
    }
    if (!subs.length) return '<p class="dim mt">' + esc(tr('لا نتائج مطابقة للبحث', 'Aucun résultat', 'No matches')) + '</p>';
    return '<div class="grid3 mt">' + subs.map(function (s) {
      var c = lecCounts(s.id);
      var sched = (s.schedule || []).map(function (e) { return lecDayName(e.day) + ' ' + (e.time || '') + ' (' + lecTypeShort(e.type) + ')'; }).join(' • ');
      return '<div class="card lec-subj-card"><div class="row gap" style="justify-content:space-between;align-items:start"><h3 style="margin:0">' + esc(s.name) + '</h3><span class="pill">' + esc(s.semester || 'S1') + '</span></div>' +
        '<p class="dim small mt">' + esc(c.cours + ' ' + tr('محاضرات', 'cours', 'lectures') + ' • ' + c.td + ' TD' + (c.tp ? ' • ' + c.tp + ' TP' : '')) + '</p>' +
        (sched ? '<p class="dim small">' + esc(sched) + '</p>' : '') +
        '<div class="row gap mt"><button type="button" class="btn btn-primary" data-lec-open="' + s.id + '">' + esc(tr('فتح المجلد', 'Ouvrir le dossier', 'Open folder')) + '</button>' +
        '<button type="button" class="btn btn-glass" data-lec-add="' + s.id + '">📷 ' + esc(tr('إضافة درس / TD', 'Ajouter cours / TD', 'Add lecture / TD')) + '</button></div>' +
        '<div class="row gap mt"><button type="button" class="btn btn-glass" data-lec-edit="' + s.id + '">✎ ' + esc(tr('تعديل', 'Modifier', 'Edit')) + '</button>' +
        '<button type="button" class="btn btn-danger" data-lec-del="' + s.id + '">' + esc(tr('حذف', 'Supprimer', 'Delete')) + '</button></div>' +
        '<div class="row gap mt"><button type="button" class="btn btn-primary" data-lec-dlsubj="' + s.id + '">📦 ' + esc(tr('تحميل المادة كاملة (PDF)', 'Télécharger toute la matière (PDF)', 'Download full subject (PDF)')) + '</button></div></div>';
    }).join('') + '</div>';
  }
  function lecSubjectViewHtml() {
    var subj = lecturesView ? lecSubjectById(lecturesView.subjectId) : null;
    if (!subj) { lecturesView = null; return lecGridHtml(); }
    var c = lecCounts(subj.id);
    var tab = lecturesView.tab || 'cours';
    if (tab === 'tp' && !c.tp) tab = 'cours';
    lecturesView.tab = tab;
    var tabs =
      '<button type="button" class="btn ' + (tab === 'cours' ? 'btn-primary' : 'btn-glass') + '" data-lectab="cours">📖 ' + esc(tr('المحاضرات', 'Cours', 'Lectures')) + ' (' + c.cours + ')</button>' +
      '<button type="button" class="btn ' + (tab === 'td' ? 'btn-primary' : 'btn-glass') + '" data-lectab="td">✍️ ' + esc(tr('الأعمال الموجهة', 'Travaux dirigés', 'Tutorials')) + ' (TD) (' + c.td + ')</button>' +
      ((c.tp > 0 || tab === 'tp') ? '<button type="button" class="btn ' + (tab === 'tp' ? 'btn-primary' : 'btn-glass') + '" data-lectab="tp">🔬 ' + esc(tr('الأعمال التطبيقية', 'Travaux pratiques', 'Labs')) + ' (TP) (' + c.tp + ')</button>' : '');
    var q = (lecQuery || '').trim().toLowerCase();
    var items = lecSessions().filter(function (x) {
      return x.subjectId === subj.id && x.type === tab && (!q || lecSessMatches(x, q));
    }).sort(function (a, b) { return a.num - b.num; });
    var list = items.length ? items.map(function (x) {
      return '<div class="card mt"><div class="row gap" style="justify-content:space-between;align-items:start"><h4 style="margin:0">' + esc(x.title) + '</h4><span class="pill">' + esc(lecTypeShort(x.type) + ' ' + lecPad(x.num)) + '</span></div>' +
        lecOcrSnippet(x, q) +
        '<p class="dim small mt">' + esc(lecDayName(x.dayIdx) + ' • ' + lecFmtDate(x.date) + ' • ' + x.pages.length + ' ' + tr('صفحة', 'pages', 'pages') + (x.ocrText ? ' • OCR ✓' : '')) + (x.notes ? '<br>' + esc(x.notes) : '') + '</p>' +
        '<div class="row gap mt"><button type="button" class="btn btn-glass" data-lec-view="' + x.id + '">👁 ' + esc(tr('المعرض', 'Galerie', 'Gallery')) + '</button>' +
        '<button type="button" class="btn btn-glass" data-lec-ocr="' + x.id + '">' + esc(tr('استخراج النص (OCR)', 'Extraire le texte (OCR)', 'Extract text (OCR)')) + '</button>' +
        '<button type="button" class="btn btn-glass" data-lec-qcm="' + x.id + '">📝 ' + esc(tr('أسئلة امتحان (QCM)', 'Questions d’examen (QCM)', 'Exam questions (QCM)')) + '</button>' +
        '<button type="button" class="btn btn-glass" data-lec-dl="' + x.id + '">⬇️ ' + esc(tr('تحميل', 'Télécharger', 'Download')) + '</button>' +
        '<button type="button" class="btn btn-primary" data-lec-ai="' + x.id + '">✨ ' + esc(tr('تلخيص / شرائح بالذكاء الاصطناعي', 'Résumé / diapos par IA', 'Summarize / slides by AI')) + '</button>' +
        '<button type="button" class="btn btn-danger" data-lec-delsess="' + x.id + '" aria-label="🗑">🗑</button></div>' +
        '<div id="lecOut-' + x.id + '"></div></div>';
    }).join('') : '<p class="dim mt">' + esc(tr('لا عناصر في هذا القسم بعد — صوّر أول درس الآن 📷', 'Rien ici pour l’instant — photographie ton premier cours 📷', 'Nothing here yet — photograph your first lesson 📷')) + '</p>';
    return '<div class="card mt"><div class="row gap" style="justify-content:space-between;align-items:center;flex-wrap:wrap"><div class="row gap" style="align-items:center"><button type="button" class="btn btn-glass" id="lecBack">← ' + esc(tr('كل المواد', 'Toutes les matières', 'All subjects')) + '</button><h2 style="margin:0">' + esc(subj.name) + '</h2><span class="pill">' + esc(subj.semester || 'S1') + '</span></div>' +
      '<div class="row gap"><button type="button" class="btn btn-primary" id="lecAddInTab">📷 ' + esc(tr('إضافة', 'Ajouter', 'Add')) + ' ' + esc(tab === 'td' ? 'TD' : (tab === 'tp' ? 'TP' : tr('محاضرة', 'cours', 'lecture'))) + '</button>' +
      '<button type="button" class="btn btn-glass" data-lec-dlsubj="' + subj.id + '">📦 ' + esc(tr('تحميل المادة كاملة (PDF)', 'Télécharger toute la matière (PDF)', 'Download full subject (PDF)')) + '</button></div></div>' +
      '<div class="lec-tabs">' + tabs + '</div>' + list + '</div>';
  }
  function wireLecBody(scope) {
    if (!scope) return;
    var emptyNew = scope.querySelector('#lecEmptyNew');
    if (emptyNew) emptyNew.addEventListener('click', function () { openLectureSubjectForm(null); });
    $$('[data-lec-open]', scope).forEach(function (b) {
      b.addEventListener('click', function () {
        lecturesView = { subjectId: b.getAttribute('data-lec-open'), tab: 'cours' };
        refreshLecBody();
      });
    });
    $$('[data-lec-add]', scope).forEach(function (b) {
      b.addEventListener('click', function () {
        var sid = b.getAttribute('data-lec-add');
        openLectureUpload({ subjectId: sid, type: (lecturesView && lecturesView.subjectId === sid) ? lecturesView.tab : 'cours' });
      });
    });
    $$('[data-lec-edit]', scope).forEach(function (b) {
      b.addEventListener('click', function () { openLectureSubjectForm(b.getAttribute('data-lec-edit')); });
    });
    $$('[data-lec-del]', scope).forEach(function (b) {
      b.addEventListener('click', function () {
        var sid = b.getAttribute('data-lec-del');
        var subj = lecSubjectById(sid);
        if (!subj || !confirm(tr('حذف المادة وكل دروسها نهائياً؟', 'Supprimer la matière et tous ses cours définitivement ?', 'Delete this subject and all its lessons permanently?'))) return;
        var gone = lecSessions().filter(function (x) { return x.subjectId === sid; });
        gone.forEach(function (x) { x.pages.forEach(function (pg) { idbDeletePage(pg.id); }); });
        state.lectures.sessions = lecSessions().filter(function (x) { return x.subjectId !== sid; });
        state.lectures.subjects = lecSubjects().filter(function (x) { return x.id !== sid; });
        if (lecturesView && lecturesView.subjectId === sid) lecturesView = null;
        saveState(); renderLectures();
        toast(tr('حُذفت المادة ✓', 'Matière supprimée ✓', 'Subject deleted ✓'), 'ok');
      });
    });
    var back = scope.querySelector('#lecBack');
    if (back) back.addEventListener('click', function () { lecturesView = null; refreshLecBody(); });
    var addTab = scope.querySelector('#lecAddInTab');
    if (addTab && lecturesView) addTab.addEventListener('click', function () {
      openLectureUpload({ subjectId: lecturesView.subjectId, type: lecturesView.tab || 'cours' });
    });
    $$('[data-lectab]', scope).forEach(function (b) {
      b.addEventListener('click', function () {
        if (lecturesView) lecturesView.tab = b.getAttribute('data-lectab');
        refreshLecBody();
      });
    });
    $$('[data-lec-view]', scope).forEach(function (b) {
      b.addEventListener('click', function () { openLectureGallery(b.getAttribute('data-lec-view')); });
    });
    $$('[data-lec-ocr]', scope).forEach(function (b) {
      b.addEventListener('click', function () {
        var sid = b.getAttribute('data-lec-ocr');
        withLoadingSpinner(b, document.getElementById('lecOut-' + sid), function () { return lecOcrSession(sid); }, tr('جاري استخراج النص...', 'Extraction du texte...', 'Extracting text...'));
      });
    });
    $$('[data-lec-ai]', scope).forEach(function (b) {
      b.addEventListener('click', function () {
        var sid = b.getAttribute('data-lec-ai');
        withLoadingSpinner(b, document.getElementById('lecOut-' + sid), function () { return lecAiSession(sid, document.getElementById('lecOut-' + sid)); }, tr('جاري التوليد بالذكاء الاصطناعي...', 'Génération par IA en cours...', 'Generating with AI...'));
      });
    });
    $$('[data-lec-qcm]', scope).forEach(function (b) {
      b.addEventListener('click', function () {
        var sid = b.getAttribute('data-lec-qcm');
        withLoadingSpinner(b, document.getElementById('lecOut-' + sid), function () { return lecQcmSession(sid, document.getElementById('lecOut-' + sid)); }, tr('جاري توليد أسئلة الامتحان...', 'Génération des questions d’examen...', 'Generating exam questions...'));
      });
    });
    $$('[data-lec-dl]', scope).forEach(function (b) {
      b.addEventListener('click', function () {
        var sid = b.getAttribute('data-lec-dl');
        withLoadingSpinner(b, document.getElementById('lecOut-' + sid), function () { return lecDownloadSession(sid); }, tr('جاري تجهيز التحميل...', 'Préparation du téléchargement...', 'Preparing download...'));
      });
    });
    $$('[data-lec-dlsubj]', scope).forEach(function (b) {
      b.addEventListener('click', function () {
        var sid = b.getAttribute('data-lec-dlsubj');
        var cont = b.closest ? b.closest('.card') : null;
        withLoadingSpinner(b, cont, function () { return lecDownloadSubject(sid); }, tr('جاري تجميع المادة كاملة...', 'Assemblage de la matière complète...', 'Assembling full subject...'));
      });
    });
    $$('[data-lec-delsess]', scope).forEach(function (b) {
      b.addEventListener('click', function () {
        var sid = b.getAttribute('data-lec-delsess');
        var sess = lecSessionById(sid);
        if (!sess || !confirm(tr('حذف هذا الدرس نهائياً؟', 'Supprimer cette séance définitivement ?', 'Delete this session permanently?'))) return;
        sess.pages.forEach(function (pg) { idbDeletePage(pg.id); });
        state.lectures.sessions = lecSessions().filter(function (x) { return x.id !== sid; });
        saveState(); refreshLecBody();
        toast(tr('حُذف الدرس ✓', 'Séance supprimée ✓', 'Session deleted ✓'), 'ok');
      });
    });
  }
  function lecOcrSession(sessId) {
    var sess = lecSessionById(sessId);
    if (!sess) return;
    var out = document.getElementById('lecOut-' + sessId);
    if (out) out.innerHTML = '<p class="dim small mt">' + esc(tr('جارٍ استخراج النص من الصفحات…', 'Extraction du texte des pages…', 'Extracting text from pages…')) + '</p>';
    return lecSessionText(sess).then(function (txt) {
      if (out) out.innerHTML = '<div class="card mt"><h4>' + esc(tr('النص المستخرج', 'Texte extrait', 'Extracted text')) + '</h4><p style="white-space:pre-wrap">' + esc(txt || tr('لم يُستخرج أي نص — جرّب صورة أوضح', 'Aucun texte extrait — essaie une image plus nette', 'No text extracted — try a clearer photo')) + '</p></div>';
    }).catch(function () {
      if (out) out.innerHTML = '<p class="dim small mt">' + esc(tr('تعذّر استخراج النص', 'Échec de l’extraction', 'Extraction failed')) + '</p>';
    });
  }
  function lecAiSession(sessId, outEl) {
    var sess = lecSessionById(sessId);
    if (!sess || !outEl) return;
    outEl.innerHTML = '<p class="dim small mt">' + esc(tr('جارٍ التحليل…', 'Analyse en cours…', 'Analyzing…')) + '</p>';
    return lecSessionText(sess).then(function (text) {
      if (!text) {
        outEl.innerHTML = '<p class="dim small mt">' + esc(tr('لم يُستخرج نص من الصفحات بعد — اضغط «استخراج النص» أولاً', 'Aucun texte extrait — utilise d’abord « Extraire le texte »', 'No text extracted yet — press “Extract text” first')) + '</p>';
        return;
      }
      function done(summary) {
        outEl.innerHTML = '<div class="card mt"><h4>' + esc(tr('ملخص ذكي', 'Résumé intelligent', 'Smart summary')) + '</h4><div class="md-out">' + mdToHtml(summary) + '</div>' +
          '<div class="row gap"><button type="button" class="btn btn-glass" data-lec-bridge-ac>📚 ' + esc(tr('فتح في الأكاديميا', 'Ouvrir dans Academia', 'Open in Academia')) + '</button>' +
          '<button type="button" class="btn btn-primary" data-lec-bridge-pres>🎞️ ' + esc(tr('تحويل إلى شرائح في المُعرِض', 'Convertir en diapos (Présentateur)', 'Convert to slides (Presenter)')) + '</button></div></div>';
        var ba = outEl.querySelector('[data-lec-bridge-ac]');
        var bp = outEl.querySelector('[data-lec-bridge-pres]');
        if (ba) ba.addEventListener('click', function () {
          location.hash = '#academia';
          setTimeout(function () {
            var ta = $('#acLecture');
            if (ta) { ta.value = text; ta.dispatchEvent(new Event('input', { bubbles: true })); }
          }, 300);
        });
        if (bp) bp.addEventListener('click', function () {
          createDeckFromText('📚 ' + sess.title, summary);
          location.hash = '#presenter';
        });
      }
      if (aiReady()) {
        var prompt = tr('لخّص هذا الدرس في نقاط واضحة ومنظمة مع الحفاظ على المصطلحات والرموز:\n\n', 'Résume ce cours en points clairs et structurés en préservant les termes et symboles :\n\n', 'Summarize this lesson in clear structured points, preserving terminology and symbols:\n\n') + text.slice(0, 12000);
        window.RafiqAI.chat([{ role: 'user', content: prompt }]).then(done).catch(function () { done(lecExtractiveSummary(text)); });
      } else {
        done(lecExtractiveSummary(text));
      }
    }).catch(function () {
      outEl.innerHTML = '<p class="dim small mt">' + esc(tr('تعذّر التحليل', 'Échec de l’analyse', 'Analysis failed')) + '</p>';
    });
  }
  /* ── Lectures+: full-text OCR search, QCM generator, PDF downloads ───── */
  var LEC_UNI = 'جامعة جيلالي ليابس — سيدي بلعباس';
  function lecSessMatches(x, q) {
    if (!q) return true;
    var t = (x.title || '') + ' ' + (x.notes || '') + ' ' + (x.ocrText || '');
    return t.toLowerCase().indexOf(q) >= 0;
  }
  function lecOcrSnippet(x, q) {
    if (!q || !x.ocrText) return '';
    var hay = x.ocrText.toLowerCase();
    var idx = hay.indexOf(q);
    if (idx < 0) return '';
    var s0 = Math.max(0, idx - 55), e0 = Math.min(x.ocrText.length, idx + q.length + 55);
    var frag = x.ocrText.slice(s0, e0).replace(/\s+/g, ' ');
    var m = frag.toLowerCase().indexOf(q);
    if (m < 0) return '';
    return '<span class="lec-snippet">🔎 ' + esc((s0 > 0 ? '…' : '') + frag.slice(0, m)) +
      '<mark>' + esc(frag.slice(m, m + q.length)) + '</mark>' +
      esc(frag.slice(m + q.length) + (e0 < x.ocrText.length ? '…' : '')) + '</span>';
  }
  function lecCleanName(n) {
    return String(n || 'file').replace(/[\\/:*?"<>|]+/g, '_').replace(/\s+/g, '_').trim() || 'file';
  }
  function lecFileBase(sess) {
    var subj = lecSubjectById(sess.subjectId);
    return lecTypeShort(sess.type) + '_' + lecPad(sess.num) + '_' + lecCleanName(subj ? subj.name : 'lectures');
  }
  function lecOfflineQcm(text) {
    var stop = {};
    ('هذا هذه ذلك التي الذي على إلى من في ما لا لم لن إن أن كان كانت يكون تكون مع عن بعد قبل عند لدى بين غير كل أي أيضا أكثر كما قد لقد تم يتم هناك حيث حين ثم بل لكن أو أم لو حتى إذا إذ لذا' +
      ' the this that with from into have has are was were will would can could should than then them they their there these those which while about after before between through during each other more most such only also').split(' ').forEach(function (w) { if (w) stop[w] = 1; });
    var freq = {};
    (String(text || '').match(/[\u0600-\u06FFA-Za-z]{5,}/g) || []).forEach(function (w) {
      var k = w.toLowerCase();
      if (!stop[k]) freq[k] = (freq[k] || 0) + 1;
    });
    var vocab = Object.keys(freq).sort(function (a, b) { return freq[b] - freq[a]; });
    if (vocab.length < 4) return [];
    var scored = String(text || '').split(/[\n.!؟?؛;،]+/).map(function (x) { return x.trim(); })
      .filter(function (x) { return x.length >= 35 && x.length <= 240; })
      .map(function (sent) {
        var sc = 0, best = '', bestF = 0;
        (sent.match(/[\u0600-\u06FFA-Za-z]{5,}/g) || []).forEach(function (w) {
          var k = w.toLowerCase();
          if (stop[k]) return;
          var f = freq[k] || 0;
          sc += f;
          if (f > bestF) { bestF = f; best = w; }
        });
        return { s: sent, sc: sc, best: best };
      })
      .filter(function (x) { return x.best && x.sc > 0; })
      .sort(function (a, b) { return b.sc - a.sc; });
    var out = [], usedKw = {};
    for (var i = 0; i < scored.length && out.length < 5; i++) {
      var it = scored[i];
      var kw = it.best.toLowerCase();
      if (usedKw[kw]) continue;
      usedKw[kw] = 1;
      var dists = vocab.filter(function (w) { return w !== kw; }).slice(0, 3);
      if (dists.length < 3) break;
      var cloze = it.s.replace(new RegExp(it.best.replace(/[.*+?^${}()|[\]\\]/g, '\\$&'), 'i'), '______');
      var opts = dists.slice();
      var pos = (kw.length + out.length) % 4;
      opts.splice(pos, 0, it.best);
      out.push({
        q: tr('أكمل الفراغ بالكلمة الصحيحة: ', 'Complète le blanc avec le bon mot : ', 'Fill in the blank with the correct word: ') + cloze,
        options: opts, correct: pos, explanation: it.s,
      });
    }
    return out;
  }
  function lecRenderQcm(outEl, sess, qs) {
    if (!outEl || !qs.length) return;
    var scoreId = 'qcm-score-' + sess.id;
    var html = '<div class="card mt"><h4 style="margin-top:0">📝 ' +
      esc(tr('أسئلة امتحان (QCM)', 'Questions d’examen (QCM)', 'Exam questions (QCM)')) + ' — ' + esc(sess.title) + '</h4>' +
      '<p class="dim small"><span id="' + scoreId + '">' + esc(tr('النقاط: 0 / ', 'Score : 0 / ', 'Score: 0 / ')) + qs.length + '</span></p>';
    qs.forEach(function (q, i) {
      html += '<div class="qcm-q" data-qcm-q="' + i + '"><p style="margin:0"><strong>' +
        esc(tr('سؤال', 'Question', 'Question') + ' ' + (i + 1)) + '.</strong> ' + esc(q.q) + '</p>' +
        '<div class="qcm-opts">' + q.options.map(function (o, j) {
          return '<button type="button" class="btn btn-glass qcm-opt" data-qcm-opt="' + j + '">' + esc(String(o)) + '</button>';
        }).join('') + '</div>' +
        '<div class="row gap mt"><button type="button" class="btn btn-glass" data-qcm-toggle>👁 ' +
        esc(tr('إظهار / إخفاء الإجابة النموذجية', 'Afficher / masquer la réponse modèle', 'Show / hide model answer')) + '</button></div>' +
        '<div class="qcm-answer" hidden>' + esc(q.explanation || (tr('الإجابة الصحيحة: ', 'Bonne réponse : ', 'Correct answer: ') + q.options[q.correct])) + '</div></div>';
    });
    html += '</div>';
    outEl.innerHTML = html;
    var score = 0;
    outEl.querySelectorAll('[data-qcm-q]').forEach(function (box, i) {
      var q = qs[i];
      box.querySelectorAll('[data-qcm-opt]').forEach(function (b) {
        b.addEventListener('click', function () {
          if (box.getAttribute('data-done')) return;
          box.setAttribute('data-done', '1');
          var pick = +b.getAttribute('data-qcm-opt');
          box.querySelectorAll('[data-qcm-opt]').forEach(function (bb, j) {
            bb.classList.add(j === q.correct ? 'qcm-correct' : 'qcm-wrong');
            bb.disabled = true;
          });
          if (pick === q.correct) {
            score++;
            var scEl = document.getElementById(scoreId);
            if (scEl) scEl.textContent = tr('النقاط: ', 'Score : ', 'Score: ') + score + ' / ' + qs.length;
          }
          var ans = box.querySelector('.qcm-answer');
          if (ans) ans.hidden = false;
        });
      });
      var tg = box.querySelector('[data-qcm-toggle]');
      if (tg) tg.addEventListener('click', function () {
        var a = box.querySelector('.qcm-answer');
        if (a) a.hidden = !a.hidden;
      });
    });
  }
  function lecQcmSession(sessId, outEl) {
    var sess = lecSessionById(sessId);
    if (!sess || !outEl) return Promise.resolve();
    return lecSessionText(sess).then(function (text) {
      if (!text || !String(text).trim()) {
        outEl.innerHTML = '<p class="dim small mt">' + esc(tr('لم يُستخرج نص بعد — اضغط «استخراج النص (OCR)» أولاً لتوليد الأسئلة', 'Aucun texte — extrais d’abord le texte (OCR)', 'No text yet — extract text (OCR) first')) + '</p>';
        return;
      }
      function useOffline() {
        var qs = lecOfflineQcm(text);
        if (qs.length) lecRenderQcm(outEl, sess, qs);
        else outEl.innerHTML = '<p class="dim small mt">' + esc(tr('النص قصير جداً لتوليد أسئلة — أضف صفحات أوضح', 'Texte trop court pour générer des questions', 'Text too short to generate questions')) + '</p>';
      }
      if (aiReady()) {
        var prompt = tr('من نص الدرس التالي أنشئ 5 أسئلة امتحان (QCM) قصيرة مع 4 خيارات لكل سؤال. أعد JSON فقط: [{"q":"...","options":["...","...","...","..."],"correct":0,"explanation":"..."}] حيث correct رقم الإجابة الصحيحة و explanation شرح موجز. اكتب بـ' + langName() + ':\n\n',
          'À partir du texte suivant, crée 5 questions d’examen (QCM) courtes avec 4 options chacune. Réponds en JSON uniquement : [{"q":"...","options":["...","...","...","..."],"correct":0,"explanation":"..."}]. Réponds en ' + langName() + ' :\n\n',
          'From the following lesson text, create 5 short exam (MCQ) questions with 4 options each. Reply with JSON only: [{"q":"...","options":["...","...","...","..."],"correct":0,"explanation":"..."}]. Write in ' + langName() + ':\n\n') + String(text).slice(0, 12000);
        return window.RafiqAI.chat(prompt).then(function (txt) {
          var arr = extractJsonArray(txt);
          var valid = (arr || []).filter(function (q) {
            return q && q.q && Array.isArray(q.options) && q.options.length >= 2 && typeof q.correct === 'number' && q.correct >= 0 && q.correct < q.options.length;
          });
          if (valid.length) lecRenderQcm(outEl, sess, valid.slice(0, 5));
          else useOffline();
        }).catch(function () { useOffline(); });
      }
      useOffline();
    }).catch(function () {
      outEl.innerHTML = '<p class="dim small mt">' + esc(tr('تعذّر توليد الأسئلة', 'Échec de la génération des questions', 'Question generation failed')) + '</p>';
    });
  }
  /* ── PDF downloads: bulletproof jsPDF loader + media normalization ────── */
  var JSPDF_URL = 'https://cdn.jsdelivr.net/npm/jspdf@2.5.1/dist/jspdf.umd.min.js';
  function ensureJsPDF() {
    function ready() {
      try {
        if (window.jspdf && window.jspdf.jsPDF) return window.jspdf.jsPDF;
        if (window.jsPDF) return window.jsPDF;
      } catch (e) {}
      return null;
    }
    var k = ready();
    if (k) return Promise.resolve(k);
    return new Promise(function (resolve) {
      var done = false;
      function finish() { if (!done) { done = true; resolve(ready()); } }
      var sc = document.createElement('script');
      sc.src = JSPDF_URL;
      sc.integrity = 'sha384-JcnsjUPPylna1s1fvi1u12X5qjY5OL56iySh75FdtrwhO/SWXgMjoVqcKyIIWOLk';
      sc.crossOrigin = 'anonymous';
      sc.onload = finish;
      sc.onerror = finish;
      (document.head || document.documentElement).appendChild(sc);
      setTimeout(finish, 12000);
    });
  }
  function lecDataUriToBlob(dataUri) {
    var parts = String(dataUri || '').split(',');
    var mime = (parts[0].match(/:(.*?);/) || [])[1] || 'application/octet-stream';
    var bin = atob(parts[1] || '');
    var arr = new Uint8Array(bin.length);
    for (var i = 0; i < bin.length; i++) arr[i] = bin.charCodeAt(i);
    return new Blob([arr], { type: mime });
  }
  function lecLoadImageEl(src) {
    return new Promise(function (resolve, reject) {
      var img = new Image();
      img.onload = function () { resolve(img); };
      img.onerror = function () { reject(new Error('IMAGE_LOAD_FAILED')); };
      img.src = src;
    });
  }
  /* Normalize ANY stored page (Blob / File / DataURL, image or document) into
     a clean descriptor: {type:'file', blob, filename, mimeType} for documents,
     or {type:'image', dataUri (clean JPEG), width, height} for images.
     Raw Blob/WebP is NEVER handed to jsPDF.addImage(). */
  function normalizeMediaItem(item) {
    item = item || {};
    var kind = item.kind || '';
    var mime = item.mime || '';
    var name = item.name || 'file';
    var isImage = kind === 'image' || /^image\//i.test(mime) || /^data:image\//i.test(item.dataUri || '');
    if (!isImage) {
      return Promise.resolve(item.blob || null).then(function (blob) {
        if (blob) return { type: 'file', blob: blob, filename: name, mimeType: mime || blob.type || 'application/octet-stream' };
        if (item.dataUri) return { type: 'file', blob: lecDataUriToBlob(item.dataUri), filename: name, mimeType: mime || 'application/octet-stream' };
        throw new Error('FILE_DATA_MISSING: ' + name);
      });
    }
    var srcPromise;
    if (item.dataUri) srcPromise = Promise.resolve(item.dataUri);
    else if (item.blob) {
      try { srcPromise = Promise.resolve(URL.createObjectURL(item.blob)); }
      catch (e) { srcPromise = Promise.reject(e); }
    } else return Promise.reject(new Error('IMAGE_DATA_MISSING: ' + name));
    return srcPromise.then(function (src) {
      var isObj = /^blob:/i.test(src);
      return lecLoadImageEl(src).then(function (img) {
        if (isObj) { try { URL.revokeObjectURL(src); } catch (e) {} }
        var iw = img.naturalWidth || img.width || item.w || 800;
        var ih = img.naturalHeight || img.height || item.h || 600;
        var maxDim = 1600;
        var sc2 = Math.min(1, maxDim / Math.max(iw, ih));
        var w = Math.max(1, Math.round(iw * sc2)), h = Math.max(1, Math.round(ih * sc2));
        var cv = document.createElement('canvas');
        cv.width = w; cv.height = h;
        var ctx = cv.getContext('2d');
        ctx.drawImage(img, 0, 0, w, h);
        return { type: 'image', dataUri: cv.toDataURL('image/jpeg', 0.88), width: w, height: h };
      }).catch(function (err) {
        if (isObj) { try { URL.revokeObjectURL(src); } catch (e) {} }
        if (item.dataUri) return { type: 'image', dataUri: item.dataUri, width: item.w || 800, height: item.h || 600 };
        throw err;
      });
    });
  }
  /* Crisp high-DPI Arabic header banner (canvas, RTL) — jsPDF cannot shape
     Arabic text itself, so headers/dividers are rendered as images. */
  function lecBannerImage(lines) {
    var cv = document.createElement('canvas');
    cv.width = 1240; cv.height = 220;
    var ctx = cv.getContext('2d');
    ctx.fillStyle = '#ffffff'; ctx.fillRect(0, 0, 1240, 220);
    ctx.fillStyle = '#1e3a5f'; ctx.fillRect(0, 0, 1240, 10); ctx.fillRect(0, 210, 1240, 10);
    try { ctx.direction = 'rtl'; } catch (e) {}
    ctx.textAlign = 'center'; ctx.textBaseline = 'middle';
    ctx.fillStyle = '#111827';
    var sizes = [44, 34, 30, 30, 26];
    var ls = lines && lines.length ? lines : [''];
    var step = 220 / ls.length;
    ls.forEach(function (line, i) {
      ctx.font = 'bold ' + sizes[Math.min(i, sizes.length - 1)] + 'px Cairo, Tahoma, Arial, sans-serif';
      ctx.fillText(String(line || ''), 620, step * i + step / 2);
    });
    return cv.toDataURL('image/jpeg', 0.92);
  }
  function lecTextPageImages(title, text) {
    var rawLines = [];
    String(text || '').split(/\r?\n/).forEach(function (line) {
      var l = String(line);
      if (!l.trim()) { rawLines.push(''); return; }
      while (l.length > 84) { rawLines.push(l.slice(0, 84)); l = l.slice(84); }
      if (l) rawLines.push(l);
    });
    var pages = [], per = 42;
    for (var i = 0; i < rawLines.length; i += per) pages.push(rawLines.slice(i, i + per));
    if (!pages.length) pages.push([]);
    return pages.map(function (ls) {
      var cv = document.createElement('canvas');
      cv.width = 1240; cv.height = 150 + ls.length * 38;
      var ctx = cv.getContext('2d');
      ctx.fillStyle = '#ffffff'; ctx.fillRect(0, 0, cv.width, cv.height);
      ctx.fillStyle = '#1e3a5f'; ctx.fillRect(0, 0, 1240, 10);
      try { ctx.direction = 'rtl'; } catch (e) {}
      ctx.fillStyle = '#1e3a5f';
      ctx.font = 'bold 40px Cairo, Tahoma, Arial, sans-serif';
      ctx.textAlign = 'center';
      ctx.fillText(String(title || ''), 620, 64);
      ctx.fillStyle = '#111827';
      ctx.font = '30px Cairo, Tahoma, Arial, sans-serif';
      ctx.textAlign = 'right';
      ls.forEach(function (l, j) { ctx.fillText(l, 1180, 132 + j * 38); });
      return { dataUri: cv.toDataURL('image/jpeg', 0.9), width: 1240, height: cv.height };
    });
  }
  function lecPdfPlacer(doc) {
    var M = 15, W = 210, H = 297, CW = W - 2 * M, CH = H - 2 * M;
    var y = M, started = false;
    return {
      place: function (dataUri, iw, ih) {
        iw = iw || 800; ih = ih || 600;
        var w = CW, h = CW * ih / iw;
        if (h > CH) { h = CH; w = CH * iw / ih; }
        if (started && y + h > H - M) { doc.addPage(); y = M; }
        started = true;
        doc.addImage(dataUri, 'JPEG', M + (CW - w) / 2, y, w, h);
        y += h + 4;
      },
      banner: function (lines) {
        var h = CW * 220 / 1240;
        if (started && y + h > H - M) { doc.addPage(); y = M; }
        started = true;
        doc.addImage(lecBannerImage(lines), 'JPEG', M, y, CW, h);
        y += h + 6;
      },
    };
  }
  function lecMergedPageItem(pg, rec) {
    var item = { kind: pg.kind || (rec && rec.kind) || '', name: pg.name || (rec && rec.name) || 'file',
      mime: pg.mime || (rec && rec.mime) || '', w: pg.w || 0, h: pg.h || 0, dataUri: pg.dataUri || '', blob: null };
    if (rec) {
      if (rec.blob !== undefined) item.blob = rec.blob;
      if (rec.dataUri) item.dataUri = rec.dataUri;
    }
    return item;
  }
  function lecAddSessionToPdf(doc, placer, sess) {
    var chain = Promise.resolve();
    var hasImage = false;
    (sess.pages || []).forEach(function (pg) {
      chain = chain.then(function () {
        return idbGetPage(pg.id).then(function (rec) {
          return normalizeMediaItem(lecMergedPageItem(pg, rec));
        }).then(function (n) {
          if (n.type === 'image') {
            hasImage = true;
            placer.place(n.dataUri, n.width, n.height);
          } else {
            placer.banner([n.filename || pg.name || '']);
          }
        }).catch(function (err) {
          placer.banner([(pg.name || 'page') + ' — ' + (err && err.message ? err.message : String(err))]);
        });
      });
    });
    return chain.then(function () {
      if (!hasImage && sess.ocrText) {
        lecTextPageImages(sess.title, sess.ocrText).forEach(function (tp) { placer.place(tp.dataUri, tp.width, tp.height); });
      }
    });
  }
  function buildLecturePdf(sess) {
    return ensureJsPDF().then(function (K) {
      if (!K) throw new Error('JSPDF_UNAVAILABLE');
      var subj = lecSubjectById(sess.subjectId);
      var doc = new K({ unit: 'mm', format: 'a4', orientation: 'portrait' });
      var placer = lecPdfPlacer(doc);
      placer.banner([LEC_UNI,
        tr('المادة: ', 'Matière : ', 'Subject: ') + (subj ? subj.name : ''),
        lecTypeLabel(sess.type) + ' — ' + sess.title,
        lecTypeShort(sess.type) + ' ' + lecPad(sess.num) + ' • ' + lecFmtDate(sess.date) + ' • ' + (sess.semester || (subj && subj.semester) || 'S1')]);
      if (sess.notes) placer.banner([sess.notes]);
      return lecAddSessionToPdf(doc, placer, sess).then(function () { return doc.output('blob'); });
    });
  }
  function buildSubjectPdf(subjectId) {
    return ensureJsPDF().then(function (K) {
      if (!K) throw new Error('JSPDF_UNAVAILABLE');
      var subj = lecSubjectById(subjectId);
      if (!subj) throw new Error('SUBJECT_NOT_FOUND');
      var doc = new K({ unit: 'mm', format: 'a4', orientation: 'portrait' });
      var placer = lecPdfPlacer(doc);
      var all = lecSessions().filter(function (x) { return x.subjectId === subjectId; });
      function byType(t) { return all.filter(function (x) { return x.type === t; }).sort(function (a, b) { return a.num - b.num; }); }
      var cours = byType('cours'), td = byType('td'), tp = byType('tp');
      placer.banner([LEC_UNI, subj.name,
        tr('الفصل الدراسي: ', 'Semestre : ', 'Semester: ') + (subj.semester || 'S1'),
        tr('كتاب المادة الكامل', 'Livre complet de la matière', 'Full subject book')]);
      var toc = [tr('القسم الأول: المحاضرات (Cours)', 'Partie 1 : Cours', 'Part One: Lectures (Cours)')];
      cours.forEach(function (x) { toc.push(lecPad(x.num) + ' — ' + x.title); });
      toc.push('', tr('القسم الثاني: الأعمال الموجهة (TD)', 'Partie 2 : Travaux dirigés (TD)', 'Part Two: Tutorials (TD)'));
      td.forEach(function (x) { toc.push(lecPad(x.num) + ' — ' + x.title); });
      if (tp.length) {
        toc.push('', tr('القسم الثالث: الأعمال التطبيقية (TP)', 'Partie 3 : Travaux pratiques (TP)', 'Part Three: Labs (TP)'));
        tp.forEach(function (x) { toc.push(lecPad(x.num) + ' — ' + x.title); });
      }
      lecTextPageImages(tr('فهرس المحتويات', 'Sommaire', 'Table of contents'), toc.join('\n')).forEach(function (tp2) {
        placer.place(tp2.dataUri, tp2.width, tp2.height);
      });
      var chain = Promise.resolve();
      function section(list) {
        list.forEach(function (x) {
          chain = chain.then(function () {
            placer.banner([lecTypeLabel(x.type) + ' ' + lecPad(x.num) + ' — ' + x.title,
              subj.name + ' • ' + lecFmtDate(x.date) + (x.notes ? ' • ' + x.notes : '')]);
            return lecAddSessionToPdf(doc, placer, x);
          });
        });
      }
      section(cours);
      section(td);
      if (tp.length) section(tp);
      return chain.then(function () { return doc.output('blob'); });
    });
  }
  function lecSavePdfBlob(blob, name) {
    if (!blob) throw new Error('EMPTY_PDF_BLOB');
    var url = URL.createObjectURL(blob);
    var a = document.createElement('a');
    a.href = url; a.download = name;
    document.body.appendChild(a); a.click();
    setTimeout(function () { try { URL.revokeObjectURL(url); } catch (e) {} a.remove(); }, 600);
  }
  function lecDownloadFail(err) {
    console.error(err);
    toast(tr('تعذّر التحميل: ', 'Téléchargement impossible : ', 'Download failed: ') + (err && err.message ? err.message : String(err)), 'err');
    return false;
  }
  function lecDownloadSession(sessId) {
    var sess = lecSessionById(sessId);
    if (!sess) return Promise.resolve(false);
    var base = lecFileBase(sess);
    if (sess.pages.length === 1) {
      var pg = sess.pages[0];
      var isDoc = !(pg.kind === 'image' || /^image\//i.test(pg.mime || ''));
      if (isDoc) {
        return idbGetPage(pg.id).then(function (rec) {
          return normalizeMediaItem(lecMergedPageItem(pg, rec));
        }).then(function (n) {
          if (n.type !== 'file') throw new Error('EXPECTED_FILE: ' + (pg.name || ''));
          var fn = n.filename || pg.name || 'file';
          var ext = fn.lastIndexOf('.') > 0 ? fn.slice(fn.lastIndexOf('.')) : '';
          download(base + ext, n.blob);
          toast(tr('تم تحميل الملف ✓', 'Fichier téléchargé ✓', 'File downloaded ✓'), 'ok');
          return true;
        }).catch(lecDownloadFail);
      }
    }
    return buildLecturePdf(sess).then(function (blob) {
      lecSavePdfBlob(blob, base + '.pdf');
      toast(tr('تم تحميل المحاضرة ✓', 'Séance téléchargée ✓', 'Lecture downloaded ✓'), 'ok');
      return true;
    }).catch(lecDownloadFail);
  }
  function lecDownloadSubject(subjectId) {
    var subj = lecSubjectById(subjectId);
    if (!subj) return Promise.resolve(false);
    return buildSubjectPdf(subjectId).then(function (blob) {
      lecSavePdfBlob(blob, lecCleanName(subj.name) + '_كاملة.pdf');
      toast(tr('تم تحميل المادة كاملة ✓', 'Matière complète téléchargée ✓', 'Full subject downloaded ✓'), 'ok');
      return true;
    }).catch(lecDownloadFail);
  }

  /* ── 🏛️ الكليات والمرافق الجامعية (UDL-SBA faculties & facilities) ─────── */
  /* Verified dataset (researched Dec 2026): official UDL-SBA faculties &
     facilities (univ-sba.dz), exact OSM building coordinates, and real
     SETRAM Sidi Bel Abbès tram stops (Campus / Faculté de Droit / La Daïra /
     Gare Routière Sud / Stade Adda Boudjelal / Jardin). */
  var UDL_FACILITIES = [
    { id: 'fseg', nameAr: 'كلية العلوم الاقتصادية والتجارية وعلوم التسيير', nameFr: 'Faculté des Sciences Économiques, Commerciales et des Sciences de Gestion', category: 'faculties',
      lat: 35.205365, lng: -0.621726,
      addressAr: 'شارع حيان ابن قيس، حي هواري بومدين — الجهة الشمالية', addressFr: 'Rue Hayane Ibn Qais, Houari Boumediene (pôle nord)',
      campusLocation: 'حي هواري بومدين / بن حمودة', nearestTramStop: 'محطة الدائرة (La Daïra)', tramKeys: ['daira'],
      walkingDistanceNote: { ar: 'محطة الدائرة على بعد ~450م مشياً؛ محطة هواري بومدين على ~700م', fr: 'Station La Daïra à ~450 m à pied ; Houari Boumediene à ~700 m', en: 'La Daïra station ~450 m walk; Houari Boumediene ~700 m' },
      departmentsOrServices: ['علوم التسيير (إدارة الموارد البشرية، إدارة الأعمال)', 'العلوم الاقتصادية', 'العلوم التجارية', 'العلوم المالية والمحاسبة'],
      wikiSearchQuery: 'Université Djillali Liabès Sidi Bel Abbès faculté sciences économiques gestion' },
    { id: 'fshs', nameAr: 'كلية العلوم الإنسانية والاجتماعية', nameFr: 'Faculté des Sciences Humaines et Sociales', category: 'faculties',
      lat: 35.220459, lng: -0.639685,
      addressAr: 'القطب الجامعي الجديد (الجهة الشمالية)، طريق بن حمودة', addressFr: 'Nouveau Campus Universitaire (pôle nord), Route de Benhamouda',
      campusLocation: 'القطب الجامعي الجديد / بن حمودة', nearestTramStop: 'محطة القطب الجامعي (Campus)', tramKeys: ['campus'],
      walkingDistanceNote: { ar: 'محطة القطب الجامعي (Campus) على بعد ~300م مشياً', fr: 'Station Campus à ~300 m à pied', en: 'Campus station ~300 m walk' },
      departmentsOrServices: ['علم النفس', 'علم الاجتماع', 'التاريخ', 'الفلسفة', 'علوم الإعلام والاتصال'],
      wikiSearchQuery: 'Université Djillali Liabès Sidi Bel Abbès sciences humaines sociales' },
    { id: 'droit', nameAr: 'كلية الحقوق والعلوم السياسية', nameFr: 'Faculté de Droit et des Sciences Politiques', category: 'faculties',
      lat: 35.216445, lng: -0.632817,
      addressAr: 'شارع زبلة محمد، الوئام — سيدي الجيلالي', addressFr: 'Rue Zeblah Mohamed, El Wiam — Sidi Djilali',
      campusLocation: 'الوئام / سيدي الجيلالي', nearestTramStop: 'محطة كلية الحقوق (Faculté de Droit)', tramKeys: ['droit'],
      walkingDistanceNote: { ar: 'المحطة مباشرة أمام الكلية (~120م)', fr: 'Station juste devant la faculté (~120 m)', en: 'Station right in front of the faculty (~120 m)' },
      departmentsOrServices: ['القانون العام', 'القانون الخاص', 'العلوم السياسية'],
      wikiSearchQuery: 'Université Djillali Liabès Sidi Bel Abbès faculté de droit' },
    { id: 'sciences-exactes', nameAr: 'كلية العلوم الدقيقة', nameFr: 'Faculté des Sciences Exactes', category: 'faculties',
      lat: 35.202964, lng: -0.639955,
      addressAr: 'شارع بوشراب بن يوب، حي العربي بن مهيدي — الحرم الجامعي الأوسط', addressFr: 'Rue Boucherab Benyoub, Larbi Ben M’Hidi — campus central',
      campusLocation: 'الحرم الجامعي الأوسط (العربي بن مهيدي)', nearestTramStop: 'محطة الدائرة (La Daïra)', tramKeys: ['daira'],
      walkingDistanceNote: { ar: 'محطة الدائرة على ~1.2كم — الأفضل ترامواي + مشي قصير داخل الحرم', fr: 'Station La Daïra à ~1,2 km — tramway puis courte marche dans le campus', en: 'La Daïra station ~1.2 km — tram then short campus walk' },
      departmentsOrServices: ['الإعلام الآلي', 'الرياضيات', 'الفيزياء', 'الكيمياء'],
      wikiSearchQuery: 'Université Djillali Liabès Sidi Bel Abbès sciences exactes informatique' },
    { id: 'nature-vie', nameAr: 'كلية علوم الطبيعة والحياة', nameFr: 'Faculté des Sciences de la Nature et de la Vie', category: 'faculties',
      lat: 35.178609, lng: -0.658328,
      addressAr: 'الطريق الالتفافي الجنوبي، الساقية الحمراء — القطب الجنوبي', addressFr: 'Évitement Sud, Sakia El Hamra — pôle sud',
      campusLocation: 'الساقية الحمراء / القطب الجنوبي', nearestTramStop: 'المحطة البرية الجنوبية (Gare Routière Sud)', tramKeys: ['sud'],
      walkingDistanceNote: { ar: 'المحطة البرية الجنوبية على ~1كم مشياً', fr: 'Gare Routière Sud à ~1 km à pied', en: 'South Bus Station ~1 km walk' },
      departmentsOrServices: ['البيولوجيا', 'العلوم الفلاحية', 'التكنولوجيا الحيوية', 'علوم البيئة والمحيط'],
      wikiSearchQuery: 'Université Djillali Liabès Sidi Bel Abbès sciences nature vie biologie' },
    { id: 'lettres', nameAr: 'كلية الآداب واللغات والفنون', nameFr: 'Faculté des Lettres, des Langues et des Arts', category: 'faculties',
      lat: 35.221062, lng: -0.643346,
      addressAr: 'القطب الجامعي الجديد (الشمالي)، طريق بن حمودة', addressFr: 'Nouveau Campus Universitaire (pôle nord), Route de Benhamouda',
      campusLocation: 'القطب الجامعي الجديد / بن حمودة', nearestTramStop: 'محطة القطب الجامعي (Campus)', tramKeys: ['campus'],
      walkingDistanceNote: { ar: 'محطة القطب الجامعي (Campus) على ~550م مشياً', fr: 'Station Campus à ~550 m à pied', en: 'Campus station ~550 m walk' },
      departmentsOrServices: ['اللغة والأدب العربي', 'اللغة الفرنسية', 'اللغة الإنجليزية', 'الفنون'],
      wikiSearchQuery: 'Université Djillali Liabès Sidi Bel Abbès lettres langues arts' },
    { id: 'technologie', nameAr: 'كلية التكنولوجيا', nameFr: 'Faculté de Technologie', category: 'faculties',
      lat: 35.207016, lng: -0.634631,
      addressAr: 'شارع فيغيقي محمد، حي العربي بن مهيدي', addressFr: 'Rue Fighighi Mohamed, Larbi Ben M’Hidi',
      campusLocation: 'الحرم الجامعي الأوسط (العربي بن مهيدي)', nearestTramStop: 'محطة الدائرة (La Daïra)', tramKeys: ['daira'],
      walkingDistanceNote: { ar: 'محطة الدائرة على ~700م مشياً', fr: 'Station La Daïra à ~700 m à pied', en: 'La Daïra station ~700 m walk' },
      departmentsOrServices: ['الهندسة المدنية والأشغال العمومية', 'الهندسة الميكانيكية', 'هندسة الطرائق', 'الري'],
      wikiSearchQuery: 'Université Djillali Liabès Sidi Bel Abbès faculté technologie génie civil' },
    { id: 'genie-electrique', nameAr: 'كلية الهندسة الكهربائية', nameFr: 'Faculté de Génie Électrique', category: 'faculties',
      lat: 35.2208, lng: -0.6412,
      addressAr: 'القطب الجامعي الجديد (الشمالي)، طريق بن حمودة', addressFr: 'Nouveau Campus Universitaire (pôle nord), Route de Benhamouda',
      campusLocation: 'القطب الجامعي الجديد / بن حمودة', nearestTramStop: 'محطة القطب الجامعي (Campus)', tramKeys: ['campus'],
      walkingDistanceNote: { ar: 'محطة القطب الجامعي (Campus) على ~450م مشياً', fr: 'Station Campus à ~450 m à pied', en: 'Campus station ~450 m walk' },
      departmentsOrServices: ['الإلكترونيك', 'الإلكتروتقني', 'الآلية', 'الاتصالات'],
      wikiSearchQuery: 'Université Djillali Liabès Sidi Bel Abbès génie électrique électronique' },
    { id: 'medecine', nameAr: 'كلية الطب (طالب مراد)', nameFr: 'Faculté de Médecine Taleb Mourad', category: 'faculties',
      lat: 35.180326, lng: -0.645506,
      addressAr: 'شارع العقيد عثمان، 1500 سكنات عدل (بجوار CHU عبد القادر حساني)، الساقية الحمراء', addressFr: 'Boulevard Colonel Othmane, 1500 AADL (près du CHU Abdelkader Hassani), Sakia El Hamra',
      campusLocation: 'الساقية الحمراء / قرب CHU حساني', nearestTramStop: 'المحطة البرية الجنوبية (Gare Routière Sud)', tramKeys: ['sud', 'jardin'],
      walkingDistanceNote: { ar: 'المحطة البرية الجنوبية على ~700م؛ محطة الحديقة (Jardin) على ~900م', fr: 'Gare Routière Sud à ~700 m ; Jardin à ~900 m', en: 'South Bus Station ~700 m; Jardin station ~900 m' },
      departmentsOrServices: ['الطب', 'الصيدلة', 'طب الأسنان'],
      wikiSearchQuery: 'Faculté de Médecine Taleb Mourad Sidi Bel Abbès' },
    { id: 'staps', nameAr: 'معهد علوم وتقنيات النشاطات البدنية والرياضية (STAPS)', nameFr: 'Institut des Sciences et Techniques des Activités Physiques et Sportives', category: 'academic',
      lat: 35.185152, lng: -0.622006,
      addressAr: 'بجوار المركب الرياضي 24 فبراير، حي سيدي ياسين', addressFr: 'Près du complexe sportif 24 Février, Sidi Yacine',
      campusLocation: 'سيدي ياسين / المركب 24 فبراير', nearestTramStop: 'محطة ملعب عدة بوجلال (Stade Adda Boudjelal)', tramKeys: ['stade'],
      walkingDistanceNote: { ar: 'محطة ملعب عدة بوجلال على ~800م؛ محطة الأمومة (Maternité) على ~850م', fr: 'Stade Adda Boudjelal à ~800 m ; Maternité à ~850 m', en: 'Stade Adda Boudjelal ~800 m; Maternité ~850 m' },
      departmentsOrServices: ['التربية البدنية والرياضية', 'التدريب الرياضي', 'الإدارة والتسيير الرياضي'],
      wikiSearchQuery: 'STAPS Sidi Bel Abbès institut sports université' },
    { id: 'rectorat', nameAr: 'رئاسة الجامعة (Rectorat UDL-SBA)', nameFr: 'Rectorat — Université Djillali Liabès', category: 'services',
      lat: 35.179497, lng: -0.660684,
      addressAr: 'طريق بوخنيفيس — القطب الجنوبي (الساقية الحمراء)', addressFr: 'Route Boukhenifis — pôle sud (Sakia El Hamra)',
      campusLocation: 'طريق بوخنيفيس / الساقية الحمراء', nearestTramStop: 'المحطة البرية الجنوبية (Gare Routière Sud)', tramKeys: ['sud'],
      walkingDistanceNote: { ar: 'المحطة البرية الجنوبية على ~1.1كم مشياً', fr: 'Gare Routière Sud à ~1,1 km à pied', en: 'South Bus Station ~1.1 km walk' },
      departmentsOrServices: ['نيابات المديرية للبيداغوجيا', 'البحث العلمي', 'العلاقات الخارجية'],
      wikiSearchQuery: 'Université Djillali Liabès Sidi Bel Abbès rectorat campus' },
    { id: 'bibliotheque', nameAr: 'المكتبة المركزية والمستودع الرقمي (DSpace)', nameFr: 'Bibliothèque centrale et dépôt numérique DSpace', category: 'services',
      lat: 35.2211, lng: -0.6422,
      addressAr: 'القطب الجامعي الجديد (الشمالي)، قلب الحرم الرئيسي', addressFr: 'Nouveau Campus Universitaire (pôle nord), cœur du campus',
      campusLocation: 'القطب الجامعي الجديد / بن حمودة', nearestTramStop: 'محطة القطب الجامعي (Campus)', tramKeys: ['campus'],
      walkingDistanceNote: { ar: 'محطة القطب الجامعي (Campus) على ~350م مشياً', fr: 'Station Campus à ~350 m à pied', en: 'Campus station ~350 m walk' },
      departmentsOrServices: ['قاعات المطالعة', 'إعارة الكتب', 'أرشيف مذكرات التخرج والأطروحات'],
      wikiSearchQuery: 'Bibliothèque centrale Université Djillali Liabès Sidi Bel Abbès' },
    { id: 'incubateur', nameAr: 'حاضنة الأعمال الجامعية ومركز تطوير المقاولاتية (CDE / القرار 1275)', nameFr: 'Incubateur universitaire et Centre de développement de l’entrepreneuriat (CDE)', category: 'services',
      lat: 35.221, lng: -0.6428,
      addressAr: 'القطب الجامعي (بجوار المكتبة المركزية)، حي الحمّاد', addressFr: 'Campus universitaire (près de la bibliothèque centrale), Cité El Hammad',
      campusLocation: 'القطب الجامعي / حي الحمّاد', nearestTramStop: 'محطة القطب الجامعي (Campus)', tramKeys: ['campus'],
      walkingDistanceNote: { ar: 'محطة القطب الجامعي (Campus) على ~400م مشياً', fr: 'Station Campus à ~400 m à pied', en: 'Campus station ~400 m walk' },
      departmentsOrServices: ['مرافقة مشاريع التخرج المؤسسات الناشئة (Startup)', 'براءات الاختراع'],
      wikiSearchQuery: 'Incubateur universitaire Sidi Bel Abbès entrepreneuriat étudiants' },
    { id: 'maison-ia', nameAr: 'دار الذكاء الاصطناعي (Maison de l\'IA - UDL)', nameFr: 'Maison de l’Intelligence Artificielle — UDL', category: 'services',
      lat: 35.2209, lng: -0.6416,
      addressAr: 'القطب الجامعي الرئيسي (الشمالي)', addressFr: 'Campus universitaire principal (pôle nord)',
      campusLocation: 'القطب الجامعي الرئيسي', nearestTramStop: 'محطة القطب الجامعي (Campus)', tramKeys: ['campus'],
      walkingDistanceNote: { ar: 'محطة القطب الجامعي (Campus) على ~500م مشياً', fr: 'Station Campus à ~500 m à pied', en: 'Campus station ~500 m walk' },
      departmentsOrServices: ['التكوين التطبيقي في الذكاء الاصطناعي', 'ورشات البحث والابتكار'],
      wikiSearchQuery: 'Maison de l’intelligence artificielle Université Djillali Liabès Sidi Bel Abbès' },
    { id: 'ceil-crsi', nameAr: 'مركز التعليم المكثف للغات (CEIL) ومركز الأنظمة والشبكات (CRSI)', nameFr: 'Centre d’Enseignement Intensif des Langues (CEIL) et Centre des Réseaux et Systèmes (CRSI)', category: 'services',
      lat: 35.2212, lng: -0.641,
      addressAr: 'القطب الجامعي الرئيسي (الشمالي)', addressFr: 'Campus universitaire principal (pôle nord)',
      campusLocation: 'القطب الجامعي الرئيسي', nearestTramStop: 'محطة القطب الجامعي (Campus)', tramKeys: ['campus'],
      walkingDistanceNote: { ar: 'محطة القطب الجامعي (Campus) على ~500م مشياً', fr: 'Station Campus à ~500 m à pied', en: 'Campus station ~500 m walk' },
      departmentsOrServices: ['دورات اللغات الأجنبية', 'البريد الجامعي المهني', 'منصة التعليم عن بعد Moodle'],
      wikiSearchQuery: 'CEIL CRSI Université Djillali Liabès Sidi Bel Abbès langues' },
    { id: 'dou', nameAr: 'مديرية الخدمات الجامعية (DOU) — الإقامات والمطاعم الجامعية والمركز الطبي', nameFr: 'Direction des Œuvres Universitaires (DOU) — résidences et restaurants universitaires', category: 'services',
      lat: 35.203958, lng: -0.634596,
      addressAr: 'محيط القطب الجامعي الأوسط — إقامة الخوارزمي الجامعية', addressFr: 'Périphérie du campus central — cité universitaire Al Khawarizmi',
      campusLocation: 'محيط الحرم الأوسط / الإقامات الجامعية', nearestTramStop: 'محطة الدائرة (La Daïra)', tramKeys: ['daira'],
      walkingDistanceNote: { ar: 'محطة الدائرة على ~750م من إقامة الخوارزمي', fr: 'Station La Daïra à ~750 m de la cité Al Khawarizmi', en: 'La Daïra station ~750 m from Al Khawarizmi residence' },
      departmentsOrServices: ['الإيواء الجامعي', 'الإطعام', 'المنحة', 'الرعاية الطبية للطلبة'],
      wikiSearchQuery: 'Direction des œuvres universitaires Sidi Bel Abbès résidence étudiants' },
  ];
  function facMapsUrl(f) {
    return 'https://www.google.com/maps/search/?api=1&query=' + f.lat + ',' + f.lng;
  }
  UDL_FACILITIES.forEach(function (f) { f.googleMapsUrl = facMapsUrl(f); });
  /* Tram filter chips are generated dynamically from the verified
     nearestTramStop keys actually used by the dataset entries above. */
  var FAC_TRAM_LABELS = {
    campus: { ar: 'محطة القطب الجامعي (Campus)', fr: 'Station Campus', en: 'Campus Station' },
    droit: { ar: 'محطة كلية الحقوق (Faculté de Droit)', fr: 'Station Faculté de Droit', en: 'Law Faculty Station' },
    daira: { ar: 'محطة الدائرة (La Daïra)', fr: 'Station La Daïra', en: 'La Daïra Station' },
    sud: { ar: 'المحطة البرية الجنوبية (Gare Routière Sud)', fr: 'Gare Routière Sud', en: 'South Bus Station' },
    stade: { ar: 'محطة ملعب عدة بوجلال (Stade Adda Boudjelal)', fr: 'Stade Adda Boudjelal', en: 'Stade Adda Boudjelal' },
    jardin: { ar: 'محطة الحديقة (Jardin)', fr: 'Station Jardin', en: 'Jardin Station' },
  };
  var FAC_CHIPS = (function () {
    var chips = [{ key: 'all', match: null, ar: 'الكل', fr: 'Tous', en: 'All' }];
    ['campus', 'droit', 'daira', 'sud', 'stade', 'jardin'].forEach(function (k) {
      var used = UDL_FACILITIES.some(function (f) { return (f.tramKeys || []).indexOf(k) >= 0; });
      if (used) chips.push({ key: k, match: [k], ar: FAC_TRAM_LABELS[k].ar, fr: FAC_TRAM_LABELS[k].fr, en: FAC_TRAM_LABELS[k].en });
    });
    return chips;
  })();
  var facQuery = '', facChip = 'all', facUploadTarget = null, facView = 'dir';
  var facPhotoMem = {};
  function facName(f) { return lang() === 'ar' ? f.nameAr : f.nameFr; }
  function facSubName(f) { return lang() === 'ar' ? f.nameFr : f.nameAr; }
  function facCatLabel(c) {
    if (c === 'academic') return tr('معهد', 'Institut', 'Institute');
    if (c === 'services') return tr('مرفق جامعي', 'Service universitaire', 'University facility');
    return tr('كلية', 'Faculté', 'Faculty');
  }
  function facFiltered() {
    var q = (facQuery || '').trim().toLowerCase();
    var chip = null;
    FAC_CHIPS.forEach(function (c) { if (c.key === facChip) chip = c; });
    return UDL_FACILITIES.filter(function (f) {
      if (chip && chip.match && !(f.tramKeys || []).some(function (k) { return chip.match.indexOf(k) >= 0; })) return false;
      if (!q) return true;
      var hay = [f.nameAr, f.nameFr, f.campusLocation, f.nearestTramStop, (f.departmentsOrServices || []).join(' ')].join(' ').toLowerCase();
      return hay.indexOf(q) >= 0;
    });
  }
  function facPhotoGet(id) {
    return openLecturesDB().then(function (db) {
      return new Promise(function (resolve) {
        try {
          if (db.objectStoreNames && !db.objectStoreNames.contains('facilityPhotos')) { resolve(facPhotoMem[id] || null); return; }
          var rq = db.transaction('facilityPhotos', 'readonly').objectStore('facilityPhotos').get(id);
          rq.onsuccess = function () { resolve((rq.result && rq.result.dataUri) || facPhotoMem[id] || null); };
          rq.onerror = function () { resolve(facPhotoMem[id] || null); };
        } catch (e) { resolve(facPhotoMem[id] || null); }
      });
    }).catch(function () { return facPhotoMem[id] || null; });
  }
  function facPhotoPut(id, dataUri) {
    facPhotoMem[id] = dataUri;
    return openLecturesDB().then(function (db) {
      return new Promise(function (resolve) {
        try {
          if (db.objectStoreNames && !db.objectStoreNames.contains('facilityPhotos')) { resolve(false); return; }
          var rq = db.transaction('facilityPhotos', 'readwrite').objectStore('facilityPhotos').put({ id: id, dataUri: dataUri, ts: Date.now() });
          rq.onsuccess = function () { resolve(true); };
          rq.onerror = function () { resolve(false); };
        } catch (e) { resolve(false); }
      });
    }).catch(function () { return false; });
  }
  function facWikiFetch(f) {
    if (typeof fetch === 'undefined') return Promise.resolve(null);
    var url = 'https://commons.wikimedia.org/w/api.php?action=query&generator=search&gsrsearch=' +
      encodeURIComponent(f.wikiSearchQuery) + '&gsrnamespace=6&gsrlimit=5&prop=imageinfo&iiprop=url&iiurlwidth=640&format=json&origin=*';
    return fetch(url).then(function (r) { return r.json(); }).then(function (j) {
      var pages = j && j.query && j.query.pages;
      if (!pages) return null;
      var arr = Object.keys(pages).map(function (k) { return pages[k]; })
        .filter(function (pg) { return pg && pg.imageinfo && pg.imageinfo[0]; });
      arr.sort(function (a, b) { return (a.index || 99) - (b.index || 99); });
      for (var i = 0; i < arr.length; i++) {
        var ii = arr[i].imageinfo[0];
        var u = ii.thumburl || ii.url;
        if (u && /\.(jpe?g|png)$/i.test(String(u).split('?')[0])) {
          try { localStorage.setItem('rafiq_facphoto_' + f.id, u); } catch (e) {}
          return u;
        }
      }
      return null;
    }).catch(function () { return null; });
  }
  function facApplyPhoto(scope, id, uri) {
    if (!uri || !scope) return;
    facPhotoMem[id] = uri;
    var img = scope.querySelector ? scope.querySelector('[data-fac-bannerimg="' + id + '"]') : null;
    if (img) { img.src = uri; img.hidden = false; }
  }
  function facResolvePhotos(scope) {
    if (!scope) return;
    UDL_FACILITIES.forEach(function (f) {
      if (facPhotoMem[f.id]) { facApplyPhoto(scope, f.id, facPhotoMem[f.id]); return; }
      facPhotoGet(f.id).then(function (uri) {
        if (uri) { facApplyPhoto(scope, f.id, uri); return; }
        var ls = null;
        try { ls = localStorage.getItem('rafiq_facphoto_' + f.id); } catch (e) {}
        if (ls) { facApplyPhoto(scope, f.id, ls); return; }
        return facWikiFetch(f).then(function (u) { if (u) facApplyPhoto(scope, f.id, u); });
      }).catch(function () {});
    });
  }
  function facWalkNote(f) {
    var n = f.walkingDistanceNote;
    if (!n) return '';
    return n[lang()] || n.ar || '';
  }
  function facCardHtml(f) {
    var tramTxt = tr('أقرب محطة ترامواي', 'Arrêt de tramway le plus proche', 'Nearest tram stop');
    var addr = lang() === 'ar' ? f.addressAr : f.addressFr;
    var walk = facWalkNote(f);
    return '<div class="card fac-card" data-fac-card="' + f.id + '">' +
      '<div class="fac-banner" data-fac-banner="' + f.id + '">' +
      '<div class="fac-banner-fallback"><span class="fac-b-ico" aria-hidden="true">🏛️</span><strong>' + esc(facName(f)) + '</strong>' +
      '<span class="pill fac-tram-pill">🚊 ' + esc(tramTxt) + ': ' + esc(f.nearestTramStop) + '</span></div>' +
      '<img class="fac-banner-img" data-fac-bannerimg="' + f.id + '" alt="" hidden></div>' +
      '<h3 style="margin:0">' + esc(facName(f)) + '</h3>' +
      '<p class="dim small" style="margin:2px 0">' + esc(facSubName(f)) + '</p>' +
      '<div class="row gap mt"><span class="pill">' + esc(facCatLabel(f.category)) + '</span><span class="dim small">📍 ' + esc(f.campusLocation) + '</span></div>' +
      '<p class="dim small fac-addr">📍 ' + esc(addr) + '</p>' +
      '<p class="dim small mt">🚊 ' + esc(tramTxt) + ': ' + esc(f.nearestTramStop) + (walk ? '<br>🚶 ' + esc(walk) : '') + '</p>' +
      '<p class="dim small fac-coords">GPS: ' + f.lat + ', ' + f.lng + '</p>' +
      '<ul class="fac-depts dim small">' + (f.departmentsOrServices || []).map(function (d) { return '<li>' + esc(d) + '</li>'; }).join('') + '</ul>' +
      '<div class="row gap mt">' +
      '<a class="btn btn-primary" href="' + esc(f.googleMapsUrl) + '" target="_blank" rel="noopener noreferrer">📍 ' + esc(tr('فتح في Google Maps', 'Ouvrir dans Google Maps', 'Open in Google Maps')) + '</a>' +
      '<button type="button" class="btn btn-glass" data-fac-map="' + f.id + '">🗺️ ' + esc(tr('معاينة على الخريطة', 'Aperçu sur la carte', 'Map preview')) + '</button></div>' +
      '<div class="row gap mt"><button type="button" class="btn btn-glass" data-fac-upload="' + f.id + '">📷 ' +
      esc(tr('إضافة / تحديث صورة المرفق', 'Ajouter / mettre à jour la photo', 'Add / update facility photo')) + '</button></div></div>';
  }
  function facCardsHtml() {
    var list = facFiltered();
    if (!list.length) return '<p class="dim mt">' + esc(tr('لا نتائج مطابقة للبحث أو الفلتر', 'Aucun résultat pour cette recherche ou ce filtre', 'No matches for this search or filter')) + '</p>';
    return list.map(facCardHtml).join('');
  }
  function facUpdateCount() {
    var c = document.getElementById('facCount');
    if (c) c.textContent = tr('المعروض: ', 'Affiché : ', 'Showing: ') + facFiltered().length + ' / ' + UDL_FACILITIES.length;
  }
  function facWireCards(scope) {
    if (!scope) return;
    $$('[data-fac-upload]', scope).forEach(function (b) {
      b.addEventListener('click', function () {
        facUploadTarget = b.getAttribute('data-fac-upload');
        var inp = document.getElementById('facPhotoIn');
        if (inp) inp.click();
      });
    });
    $$('[data-fac-map]', scope).forEach(function (b) {
      b.addEventListener('click', function () { facOpenMap(b.getAttribute('data-fac-map')); });
    });
  }
  function facRefreshGrid() {
    var g = document.getElementById('facGrid');
    if (!g) { renderCampus(); return; }
    g.innerHTML = facCardsHtml();
    facWireCards(g);
    facUpdateCount();
    facResolvePhotos(g);
  }
  function facOsmEmbed(lat, lng, span) {
    var dLat = span || 0.008, dLng = span || 0.012;
    return 'https://www.openstreetmap.org/export/embed.html?bbox=' +
      (lng - dLng).toFixed(6) + '%2C' + (lat - dLat).toFixed(6) + '%2C' + (lng + dLng).toFixed(6) + '%2C' + (lat + dLat).toFixed(6) +
      '&layer=mapnik&marker=' + lat + '%2C' + lng;
  }
  function facOpenMap(id) {
    var f = null;
    UDL_FACILITIES.forEach(function (x) { if (x.id === id) f = x; });
    var body = document.getElementById('facMapBody');
    if (!f || !body) return;
    body.innerHTML =
      '<h3 style="margin-top:0">' + esc(facName(f)) + '</h3>' +
      '<p class="dim small">📍 ' + esc(lang() === 'ar' ? f.addressAr : f.addressFr) +
      '<br>🚊 ' + esc(f.nearestTramStop) + ' — 🚶 ' + esc(facWalkNote(f)) + '</p>' +
      '<iframe class="fac-map-frame" title="Map" loading="lazy" src="' + esc(facOsmEmbed(f.lat, f.lng)) + '"></iframe>' +
      '<p class="dim small fac-coords">GPS: ' + f.lat + ', ' + f.lng + '</p>' +
      '<div class="row gap mt"><a class="btn btn-primary" href="' + esc(f.googleMapsUrl) + '" target="_blank" rel="noopener noreferrer">📍 ' +
      esc(tr('فتح في Google Maps', 'Ouvrir dans Google Maps', 'Open in Google Maps')) + '</a>' +
      '<button type="button" class="btn btn-glass" id="facMapCopy">📋 ' +
      esc(tr('نسخ رابط الموقع', 'Copier le lien du lieu', 'Copy location link')) + '</button></div>';
    var cp = document.getElementById('facMapCopy');
    if (cp) cp.addEventListener('click', function () {
      copyText(f.googleMapsUrl);
      toast(tr('📋 تم نسخ رابط الموقع', '📋 Lien du lieu copié', '📋 Location link copied'), 'ok');
    });
    openModal('facMapModal');
  }
  function facOpenAllMap() {
    var body = document.getElementById('facMapBody');
    if (!body) return;
    body.innerHTML =
      '<h3 style="margin-top:0">' + esc(tr('🗺️ خريطة الكليات الشاملة — UDL-SBA', '🗺️ Carte complète des facultés — UDL-SBA', '🗺️ Full faculties map — UDL-SBA')) + '</h3>' +
      '<div class="fac-chips" style="margin-bottom:10px">' + UDL_FACILITIES.map(function (f) {
        return '<button type="button" class="btn btn-glass" data-fac-jump="' + f.id + '">' + esc(facName(f)) + '</button>';
      }).join('') + '</div>' +
      '<iframe class="fac-map-frame" id="facMapFrameAll" title="Map" loading="lazy" src="' + esc(facOsmEmbed(35.20, -0.64, 0.045)) + '"></iframe>' +
      '<p class="dim small">🚊 ' + esc(tr('محطات ترامواي SETRAM الحقيقية: القطب الجامعي، كلية الحقوق، الدائرة، المحطة البرية الجنوبية، ملعب عدة بوجلال، الحديقة (Jardin) — اختر أي كلية للقفز إليها على الخريطة.', 'Arrêts SETRAM réels : Campus, Faculté de Droit, La Daïra, Gare Routière Sud, Stade Adda Boudjelal, Jardin — choisis une faculté pour y sauter sur la carte.', 'Real SETRAM stops: Campus, Law Faculty, La Daïra, South Bus Station, Stade Adda Boudjelal, Jardin — pick a faculty to jump to it on the map.')) + '</p>';
    body.querySelectorAll('[data-fac-jump]').forEach(function (b) {
      b.addEventListener('click', function () {
        var id = b.getAttribute('data-fac-jump'), f = null;
        UDL_FACILITIES.forEach(function (x) { if (x.id === id) f = x; });
        var fr = document.getElementById('facMapFrameAll');
        if (f && fr) fr.src = facOsmEmbed(f.lat, f.lng);
      });
    });
    openModal('facMapModal');
  }
  /* ── 🚊 SETRAM Sidi Bel Abbès tramway route explorer (animated) ─────────
     Official sequential station order (SETRAM line: Gare Routière Sud →
     Les Cascades, 22 stations). Coordinates verified per OSM tram_stop
     nodes; station contents mapped from the verified faculties dataset. */
  var TRAM_STATIONS = [
    { id: 'gare-sud', nameAr: 'المحطة البرية الجنوبية', nameFr: 'Gare Routière Sud', lat: 35.185297, lng: -0.650616, student: true,
      contents: [ { ar: 'محطة نقل المسافرين بين الولايات — نقطة انطلاق الخط كاملاً', fr: 'Gare routière Sud — départ de la ligne', min: 0 },
        { ar: 'كلية الطب (طالب مراد) + CHU عبد القادر حساني', fr: 'Faculté de Médecine + CHU Hassani', min: 7, fac: 'medecine' },
        { ar: 'كلية علوم الطبيعة والحياة', fr: 'Faculté des Sciences de la Nature et de la Vie', min: 10, fac: 'nature-vie' },
        { ar: 'رئاسة الجامعة (طريق بوخنيفيس)', fr: 'Rectorat (Route Boukhenifis)', min: 11, fac: 'rectorat' } ] },
    { id: 'jardin', nameAr: 'الحديقة', nameFr: 'Jardin', lat: 35.188306, lng: -0.643878, student: true,
      contents: [ { ar: 'حي الساقية الحمراء — شارع الهوارية عبد القادر', fr: 'Quartier Sakia El Hamra', min: 0 },
        { ar: 'كلية الطب (طالب مراد)', fr: 'Faculté de Médecine Taleb Mourad', min: 9, fac: 'medecine' } ] },
    { id: '4horloges', nameAr: 'الساعات الأربع', nameFr: '4 Horloges', lat: 35.190695, lng: -0.634532, student: false,
      contents: [ { ar: 'وسط المدينة — شارع الأمير عبد القادر، قريبة من ساحة كارنو', fr: 'Centre-ville — près de la place Carnot', min: 3 } ] },
    { id: 'emir', nameAr: 'الأمير عبد القادر', nameFr: 'Émir Abdelkader', lat: 35.191202, lng: -0.630144, student: false,
      contents: [ { ar: 'باب ضاية — قلب المدينة التجاري والإداري', fr: 'Bab Daya — cœur commercial de la ville', min: 3 } ] },
    { id: 'stade-adda', nameAr: 'ملعب عدة بوجلال', nameFr: 'Stade Adda Boudjelal', lat: 35.191791, lng: -0.625189, student: true,
      contents: [ { ar: 'قاعة عدة بوجلال الرياضية — شارع أبان رمضان', fr: 'Salle Adda Boudjelal — Avenue Abane Ramdane', min: 0 },
        { ar: 'معهد STAPS (بجوار المركب 24 فبراير)', fr: 'Institut STAPS (complexe 24 Février)', min: 8, fac: 'staps' } ] },
    { id: 'maternite', nameAr: 'محطة الأمومة', nameFr: 'Station Maternité', lat: 35.192507, lng: -0.619179, student: true,
      contents: [ { ar: 'حي سيدي ياسين — مستشفى الأمومة', fr: 'Sidi Yacine — maternité', min: 0 },
        { ar: 'معهد STAPS', fr: 'Institut STAPS', min: 9, fac: 'staps' } ] },
    { id: 'radio', nameAr: 'الإذاعة', nameFr: 'La Radio', lat: 35.196312, lng: -0.620859, student: false,
      contents: [ { ar: 'إذاعة سيدي بلعباس الجهوية — شارع محمد بن ديدة', fr: 'Radio de Sidi Bel Abbès', min: 2 } ] },
    { id: 'houari', nameAr: 'هواري بومدين', nameFr: 'Houari Boumediene', lat: 35.199692, lng: -0.624759, student: true,
      contents: [ { ar: 'حي هواري بومدين', fr: 'Quartier Houari Boumediene', min: 0 },
        { ar: 'كلية العلوم الاقتصادية والتجارية وعلوم التسيير', fr: 'Faculté des Sciences Économiques', min: 7, fac: 'fseg' } ] },
    { id: 'daira', nameAr: 'الدائرة', nameFr: 'La Daïra', lat: 35.205977, lng: -0.626467, student: true,
      contents: [ { ar: 'مقر الدائرة والإدارات — قطب بن حمودة', fr: 'Siège de la Daïra — pôle Benhamouda', min: 3 },
        { ar: 'كلية العلوم الاقتصادية والتسيير', fr: 'Faculté des Sciences Économiques', min: 5, fac: 'fseg' },
        { ar: 'كلية التكنولوجيا', fr: 'Faculté de Technologie', min: 7, fac: 'technologie' },
        { ar: 'كلية العلوم الدقيقة', fr: 'Faculté des Sciences Exactes', min: 12, fac: 'sciences-exactes' },
        { ar: 'مديرية الخدمات الجامعية DOU — إقامة الخوارزمي', fr: 'DOU — cité Al Khawarizmi', min: 8, fac: 'dou' } ] },
    { id: 'elwiam', nameAr: 'الوئام', nameFr: 'El Wiam', lat: 35.211395, lng: -0.627956, student: false,
      contents: [ { ar: 'حي الوئام وسيدي الجيلالي — إدارات وخدمات', fr: 'El Wiam / Sidi Djilali — administrations', min: 3 } ] },
    { id: 'sidi-djilali', nameAr: 'سيدي الجيلالي', nameFr: 'Sidi Djilali', lat: 35.215937, lng: -0.623567, student: false,
      contents: [ { ar: 'نقطة بن حمودة المستديرة — إقامة الجوهرة', fr: 'Rond-point Benhamouda — Iqamat El Jawhara', min: 3 } ] },
    { id: 'aadl', nameAr: 'عدل بن حمودة', nameFr: 'AADL Benhamouda', lat: 35.218359, lng: -0.627570, student: true,
      contents: [ { ar: 'سكنات عدل بن حمودة', fr: 'Logements AADL Benhamouda', min: 2 },
        { ar: 'إقامات جامعية للطلبة (Cité 125 Logts Université)', fr: 'Résidences universitaires', min: 5 } ] },
    { id: 'gare-nord', nameAr: 'المحطة البرية الشمالية', nameFr: 'Gare Routière Nord', lat: 35.223129, lng: -0.629479, student: false,
      contents: [ { ar: 'محطة النقل البري الشمالية — سفر بين الولايات', fr: 'Gare routière Nord — transport interurbain', min: 0 } ] },
    { id: 'gare-ferro', nameAr: 'المحطة البرية — سكة حديد (SNTF)', nameFr: 'Gare Ferroviaire (SNTF)', lat: 35.2225, lng: -0.633, student: true,
      contents: [ { ar: 'محطة القطار SNTF — الربط بالقطارات الوطنية', fr: 'Gare ferroviaire SNTF — correspondance trains', min: 0 },
        { ar: 'مدخل المحطة الشمالية للقطب الجامعي', fr: 'Accès au pôle universitaire nord', min: 8, fac: 'fshs' } ] },
    { id: 'campus', nameAr: 'القطب الجامعي', nameFr: 'Campus', lat: 35.221774, lng: -0.637453, student: true,
      contents: [ { ar: 'مدخل القطب الجامعي الشمالي الجديد', fr: 'Entrée du nouveau campus (pôle nord)', min: 0 },
        { ar: 'كلية العلوم الإنسانية والاجتماعية', fr: 'Faculté des Sciences Humaines et Sociales', min: 3, fac: 'fshs' },
        { ar: 'المكتبة المركزية والمستودع الرقمي DSpace', fr: 'Bibliothèque centrale', min: 4, fac: 'bibliotheque' },
        { ar: 'كلية الهندسة الكهربائية', fr: 'Faculté de Génie Électrique', min: 5, fac: 'genie-electrique' },
        { ar: 'كلية الآداب واللغات والفنون', fr: 'Faculté des Lettres, des Langues et des Arts', min: 6, fac: 'lettres' },
        { ar: 'حاضنة الأعمال CDE (قرار 1275) + دار الذكاء الاصطناعي + CEIL/CRSI', fr: 'Incubateur CDE + Maison de l’IA + CEIL', min: 5, fac: 'incubateur' } ] },
    { id: 'niama', nameAr: 'مركز النعمة', nameFr: 'Centre Ennaâma', lat: 35.216891, lng: -0.638536, student: false,
      contents: [ { ar: 'مركز النعمة التجاري — شارع خير النبية', fr: 'Centre Ennaâma — Avenue Kheir En-Nebbia', min: 3 } ] },
    { id: 'droit', nameAr: 'كلية الحقوق', nameFr: 'Faculté de Droit', lat: 35.215395, lng: -0.632754, student: true,
      contents: [ { ar: 'كلية الحقوق والعلوم السياسية مباشرة أمام المحطة', fr: 'Faculté de Droit et des Sciences Politiques, juste devant', min: 2, fac: 'droit' } ] },
    { id: 'environnement', nameAr: 'البيئة', nameFr: 'L’Environnement', lat: 35.216101, lng: -0.624424, student: false,
      contents: [ { ar: 'حي بن حمودة — نقطة التقاء خطوط الترامواي', fr: 'Benhamouda — nœud du tramway', min: 3 } ] },
    { id: 'benhammouda', nameAr: 'بن حمودة', nameFr: 'Benhammouda', lat: 35.217429, lng: -0.621097, student: true,
      contents: [ { ar: 'حي بن حمودة — 422 مسكن', fr: 'Quartier Benhamouda — 422 logements', min: 2 },
        { ar: 'كلية العلوم الاقتصادية والتسيير (جهة ثانية)', fr: 'Faculté des Sciences Économiques (accès secondaire)', min: 13, fac: 'fseg' } ] },
    { id: 'adnane', nameAr: 'الإخوة عدنان', nameFr: 'Les Frères Adnane', lat: 35.216847, lng: -0.614787, student: false,
      contents: [ { ar: 'نقطة الروشر المستديرة — حي الإخوة عدنان', fr: 'Rond-point du Rocher — Frères Adnane', min: 3 } ] },
    { id: 'gare-est', nameAr: 'المحطة البرية الشرقية', nameFr: 'Gare Routière Est', lat: 35.213271, lng: -0.615712, student: false,
      contents: [ { ar: 'محطة النقل البري الشرقية — الطريق الالتفافي الشرقي', fr: 'Gare routière Est — rocade est', min: 0 } ] },
    { id: 'cascade', nameAr: 'الشلالات', nameFr: 'Les Cascades', lat: 35.209034, lng: -0.616280, student: false,
      contents: [ { ar: 'محطة النهاية الشمالية الشرقية — حدائق الشلالات', fr: 'Terminus nord-est — jardins des Cascades', min: 2 } ] },
  ];
  TRAM_STATIONS.forEach(function (s, i) { s.num = i + 1; });
  var tramMode = 'full', tramActiveId = 'campus', tramPlaying = false;
  var tramFromId = 'gare-sud', tramToId = 'campus';
  function tramStationById(id) {
    var found = null;
    TRAM_STATIONS.forEach(function (s) { if (s.id === id) found = s; });
    return found;
  }
  function tramVisible() {
    return tramMode === 'student' ? TRAM_STATIONS.filter(function (s) { return s.student; }) : TRAM_STATIONS.slice();
  }
  function tramMoveBadge(id) {
    var badge = document.getElementById('tramBadge');
    var btn = document.querySelector('[data-tram-station="' + id + '"]');
    if (!badge || !btn) return;
    var node = btn.querySelector ? btn.querySelector('.tram-node') : null;
    var y = btn.offsetTop + (node ? node.offsetTop + node.offsetHeight / 2 : btn.offsetHeight / 2) - 13;
    badge.style.top = y + 'px';
    badge.setAttribute('data-station', id);
  }
  function tramJumpToFaculties(facIds) {
    facView = 'dir'; facQuery = ''; facChip = 'all';
    renderCampus();
    setTimeout(function () {
      var first = null;
      (facIds || []).forEach(function (fid) {
        var card = document.querySelector('[data-fac-card="' + fid + '"]');
        if (card) { card.classList.add('fac-highlight'); if (!first) first = card; }
      });
      if (first && first.scrollIntoView) first.scrollIntoView({ behavior: 'smooth', block: 'center' });
    }, 60);
  }
  function tramShowDetail(st) {
    var box = document.getElementById('tramDetail');
    if (!box || !st) return;
    var facIds = [];
    var items = (st.contents || []).map(function (c2) {
      if (c2.fac && facIds.indexOf(c2.fac) < 0) facIds.push(c2.fac);
      var lbl = lang() === 'ar' ? c2.ar : c2.fr;
      return '<span class="pill tram-cont-pill">' + esc(c2.fac ? '🏛️ ' : '📍 ') + esc(lbl) +
        (c2.min ? ' • ~' + c2.min + ' ' + esc(tr('دقائق مشياً', 'min à pied', 'min walk')) : '') + '</span>';
    }).join(' ');
    box.innerHTML = '<div class="card"><h4 style="margin-top:0">🚊 ' + esc(st.nameAr) +
      ' <span class="dim small">(' + esc(st.nameFr) + ')</span></h4>' +
      '<p class="dim small">' + esc(tr('محطة رقم', 'Station n°', 'Station No.')) + ' ' + st.num + ' ' + esc(tr('من', 'sur', 'of')) + ' 22 — SETRAM Sidi Bel Abbès</p>' +
      '<p class="small" style="margin:4px 0"><strong>' + esc(tr('ما تحتويه هذه المحطة:', 'À cette station :', 'At this station:')) + '</strong></p>' +
      '<div class="row gap">' + items + '</div>' +
      '<p class="dim small fac-coords">GPS: ' + st.lat + ', ' + st.lng + '</p>' +
      '<div class="row gap mt"><a class="btn btn-primary" href="https://www.google.com/maps/search/?api=1&query=' + st.lat + ',' + st.lng +
      '" target="_blank" rel="noopener noreferrer">📍 ' + esc(tr('موقع المحطة على Google Maps', 'Station sur Google Maps', 'Station on Google Maps')) + '</a>' +
      (facIds.length ? '<button type="button" class="btn btn-glass" data-tram-facjump="1">🏛️ ' +
        esc(tr('عرض تفاصيل الكليات هنا', 'Voir les facultés ici', 'Show faculties here')) + '</button>' : '') +
      '</div></div>';
    var jb = box.querySelector('[data-tram-facjump]');
    if (jb) jb.addEventListener('click', function () { tramJumpToFaculties(facIds); });
  }
  function tramSetActive(id) {
    tramActiveId = id;
    $$('#tramTrack .tram-station').forEach(function (b) {
      b.classList.toggle('active', b.getAttribute('data-tram-station') === id);
    });
    tramMoveBadge(id);
    tramShowDetail(tramStationById(id));
  }
  function tramPlayTrip() {
    if (tramPlaying) return;
    var fromEl = document.getElementById('tramFrom'), toEl = document.getElementById('tramTo');
    if (!fromEl || !toEl) return;
    var vis = tramVisible();
    var i1 = -1, i2 = -1;
    vis.forEach(function (s, i) { if (s.id === fromEl.value) i1 = i; if (s.id === toEl.value) i2 = i; });
    if (i1 < 0 || i2 < 0 || i1 === i2) {
      toast(tr('اختر محطة وصول مختلفة عن محطة الانطلاق', 'Choisis une arrivée différente du départ', 'Pick a destination different from origin'), 'err');
      return;
    }
    tramFromId = fromEl.value; tramToId = toEl.value;
    var dirn = i2 > i1 ? 1 : -1;
    var stopsDiff = Math.abs(tramStationById(toEl.value).num - tramStationById(fromEl.value).num);
    var mins = Math.max(1, Math.round(stopsDiff * 2));
    var info = document.getElementById('tramTripInfo');
    if (info) info.textContent = '🚊 ' + stopsDiff + ' ' + tr('محطات', 'stations', 'stations') + ' • ~' + mins + ' ' + tr('دقيقة', 'minutes', 'minutes');
    $$('#tramTrack .tram-station').forEach(function (b) { b.classList.remove('inpath'); });
    tramPlaying = true;
    var btn = document.getElementById('tramPlay');
    if (btn) btn.disabled = true;
    var cur = i1;
    (function step() {
      var st = vis[cur];
      var btnEl = document.querySelector('[data-tram-station="' + st.id + '"]');
      if (btnEl) btnEl.classList.add('inpath');
      tramSetActive(st.id);
      if (cur === i2) { tramPlaying = false; if (btn) btn.disabled = false; return; }
      cur += dirn;
      setTimeout(step, 650);
    })();
  }
  function renderTrams() {
    var wrap = document.getElementById('tramWrap');
    if (!wrap) return;
    var vis = tramVisible();
    function opts(selected) {
      return vis.map(function (s) {
        return '<option value="' + s.id + '"' + (s.id === selected ? ' selected' : '') + '>' +
          esc(tr('محطة', 'Station', 'Station') + ' ' + s.num + ' — ' + s.nameAr + ' (' + s.nameFr + ')') + '</option>';
      }).join('');
    }
    wrap.innerHTML =
      '<div class="tram-explorer" dir="rtl">' +
      '<div class="row gap" style="flex-wrap:wrap;align-items:center;justify-content:space-between">' +
      '<h3 style="margin:0">🚊 ' + esc(tr('مسار ترامواي سيدي بلعباس المتحرك', 'Itinéraire animé du tramway de Sidi Bel Abbès', 'Animated Sidi Bel Abbès tramway route')) + '</h3>' +
      '<span class="pill">' + esc(tr('خط SETRAM — 22 محطة', 'Ligne SETRAM — 22 stations', 'SETRAM line — 22 stations')) + '</span></div>' +
      '<div class="row gap mt" style="flex-wrap:wrap">' +
      '<button type="button" class="btn ' + (tramMode === 'student' ? 'btn-primary' : 'btn-glass') + '" data-tram-mode="student">🎓 ' +
      esc(tr('المحطات الجامعية والمحورية', 'Stations universitaires et pôles', 'University & hub stations')) + '</button>' +
      '<button type="button" class="btn ' + (tramMode === 'full' ? 'btn-primary' : 'btn-glass') + '" data-tram-mode="full">🚊 ' +
      esc(tr('المسار الكامل لترامواي سيدي بلعباس', 'Trajet complet du tramway de Sidi Bel Abbès', 'Full Sidi Bel Abbès tramway route')) + '</button></div>' +
      '<div class="card mt"><h4 style="margin-top:0">🎛️ ' +
      esc(tr('محاكي الرحلة (من محطة ← إلى محطة)', 'Simulateur de trajet (de → à)', 'Trip simulator (from → to)')) + '</h4>' +
      '<div class="form-grid">' +
      '<label><span>' + esc(tr('محطة الانطلاق', 'Station de départ', 'Origin station')) + '</span><select id="tramFrom" class="glass-input">' + opts(tramFromId) + '</select></label>' +
      '<label><span>' + esc(tr('محطة الوصول', 'Station d’arrivée', 'Destination station')) + '</span><select id="tramTo" class="glass-input">' + opts(tramToId) + '</select></label>' +
      '</div>' +
      '<div class="row gap mt"><button type="button" class="btn btn-primary" id="tramPlay">▶️ ' +
      esc(tr('تشغيل مسار الرحلة', 'Lancer le trajet', 'Run trip')) + '</button>' +
      '<span class="dim small" id="tramTripInfo"></span></div></div>' +
      '<div class="tram-track" id="tramTrack"><div class="tram-rail" aria-hidden="true"></div>' +
      '<div class="tram-badge" id="tramBadge" data-station="' + tramActiveId + '" aria-hidden="true">🚊</div>' +
      vis.map(function (s) {
        return '<button type="button" class="tram-station' + (s.id === tramActiveId ? ' active' : '') + '" data-tram-station="' + s.id + '">' +
          '<span class="tram-node" aria-hidden="true"></span>' +
          '<span class="tram-st-name">' + esc(s.nameAr) + ' <span class="tram-st-fr">' + esc(s.nameFr) + '</span></span>' +
          '<span class="pill tram-st-num">' + esc(tr('محطة', 'Station', 'Station') + ' ' + s.num) + '</span></button>';
      }).join('') +
      '</div>' +
      '<div id="tramDetail" class="mt"></div>' +
      '</div>';
    wrap.querySelectorAll('[data-tram-mode]').forEach(function (b) {
      b.addEventListener('click', function () {
        tramMode = b.getAttribute('data-tram-mode') || 'full';
        renderTrams();
      });
    });
    wrap.querySelectorAll('[data-tram-station]').forEach(function (b) {
      b.addEventListener('click', function () {
        $$('#tramTrack .tram-station').forEach(function (x) { x.classList.remove('inpath'); });
        tramSetActive(b.getAttribute('data-tram-station'));
      });
    });
    var play = document.getElementById('tramPlay');
    if (play) play.addEventListener('click', tramPlayTrip);
    tramSetActive(tramActiveId);
  }

  function renderCampus() {
    var root = $('#campusRoot');
    if (!root) return;
    var viewToggleHtml =
      '<div class="row gap mt fac-view-switch"><button type="button" class="btn ' + (facView === 'dir' ? 'btn-primary' : 'btn-glass') + '" data-fac-view="dir">🏛️ ' +
      esc(tr('الكليات والمرافق', 'Facultés et services', 'Faculties & facilities')) + '</button>' +
      '<button type="button" class="btn ' + (facView === 'tram' ? 'btn-primary' : 'btn-glass') + '" data-fac-view="tram">🚊 ' +
      esc(tr('مسار الترامواي المتحرك', 'Trajet animé du tramway de Sidi Bel Abbès', 'Animated tramway route')) + '</button></div>';
    var chipsHtml = FAC_CHIPS.map(function (c) {
      var lbl = lang() === 'fr' ? c.fr : (lang() === 'en' ? c.en : c.ar);
      var cls = c.key === facChip ? 'btn-primary' : 'btn-glass';
      return '<button type="button" class="btn ' + cls + '" data-fac-chip="' + c.key + '">' + esc(lbl) + '</button>';
    }).join('');
    root.innerHTML =
      '<div class="page-head"><h1>' + esc(tr('🏛️ الكليات والمرافق الجامعية', '🏛️ Facultés et campus universitaire', '🏛️ Faculties & Campus Facilities')) + '</h1>' +
      '<p>' + esc(tr('جامعة جيلالي ليابس — سيدي بلعباس (UDL-SBA): 9 كليات + معهد STAPS + المرافق المركزية، مع أقرب محطات ترامواي SETRAM سيدي بلعباس وصور حقيقية من ويكيميديا أو من تصوير الطلبة.', 'Université Djillali Liabès — Sidi Bel Abbès (UDL-SBA) : 9 facultés + institut STAPS + services centraux, arrêts de tramway SETRAM les plus proches et photos réelles.', 'Djillali Liabes University — Sidi Bel Abbès (UDL-SBA): 9 faculties + STAPS institute + central facilities, nearest SETRAM tram stops and real photos.')) + '</p></div>' +
      '<div class="card"><div class="row gap" style="justify-content:space-between;align-items:center;flex-wrap:wrap">' +
      '<span class="pill">🏛️ ' + esc(tr('9 كليات + معهد + مرافق', '9 facultés + institut + services', '9 faculties + institute + facilities')) + '</span>' +
      '<span class="dim small">UDL-SBA • SETRAM SBA</span><button type="button" class="btn btn-glass" data-fac-allmap>🗺️ ' + esc(tr('خريطة الكليات الشاملة', 'Carte complète des facultés', 'Full faculties map')) + '</button></div>' +
      viewToggleHtml +
      '<div id="facDirPanel"' + (facView === 'tram' ? ' hidden' : '') + '><div class="search-wrap mt"><input id="facSearch" type="search" class="glass-input" placeholder="' + esc(tr('ابحث بالكلية أو القسم أو محطة الترامواي…', 'Rechercher (faculté, département, arrêt de tramway)…', 'Search faculty, department or tram stop…')) + '" value="' + esc(facQuery) + '"></div>' +
      '<div class="fac-chips mt">' + chipsHtml + '</div>' +
      '<p class="dim small mt" id="facCount" style="margin-bottom:0"></p></div></div>' +
      '<div class="grid3 mt" id="facGrid"' + (facView === 'tram' ? ' hidden' : '') + '>' + facCardsHtml() + '</div>' +
      '<div id="tramWrap"' + (facView === 'tram' ? '' : ' hidden') + '></div>' +
      '<input type="file" id="facPhotoIn" accept="image/*" hidden>';
    var si = $('#facSearch');
    if (si) {
      attachSearchSpinner(si);
      si.addEventListener('input', function () { facQuery = this.value; facRefreshGrid(); });
    }
    $$('[data-fac-chip]', root).forEach(function (b) {
      b.addEventListener('click', function () { facChip = b.getAttribute('data-fac-chip') || 'all'; renderCampus(); });
    });
    var allMapBtn = root.querySelector('[data-fac-allmap]');
    if (allMapBtn) allMapBtn.addEventListener('click', function () { facOpenAllMap(); });
    $$('[data-fac-view]', root).forEach(function (b) {
      b.addEventListener('click', function () { facView = b.getAttribute('data-fac-view') || 'dir'; renderCampus(); });
    });
    facWireCards(root);
    var fin = document.getElementById('facPhotoIn');
    if (fin) fin.addEventListener('change', function () {
      var file = fin.files && fin.files[0];
      fin.value = '';
      if (!file || !facUploadTarget) return;
      var target = facUploadTarget;
      compressImageFileMeta(file, 1280, 0.82).then(function (meta) {
        return facPhotoPut(target, meta.dataUri).then(function () {
          facApplyPhoto(document, target, meta.dataUri);
          toast(tr('✅ تم حفظ صورة المرفق', '✅ Photo du lieu enregistrée', '✅ Facility photo saved'), 'ok');
        });
      }).catch(function () {
        toast(tr('تعذّر حفظ صورة المرفق', 'Échec de l’enregistrement de la photo', 'Could not save facility photo'), 'err');
      });
    });
    facUpdateCount();
    if (facView === 'tram') renderTrams();
    facResolvePhotos(root);
  }

  function openLectureGallery(sessId) {
    var sess = lecSessionById(sessId);
    if (!sess) return;
    var body = $('#lgalBody');
    if (!body) return;
    var idx = 0;
    body.innerHTML = '<p class="dim small" style="margin-top:0">' + esc(sess.title) + '</p><div id="galStage" class="mt"></div>' +
      '<div class="row gap mt" style="align-items:center;justify-content:center"><button type="button" class="btn btn-glass" id="galPrev">‹</button><span id="galCount" class="dim"></span><button type="button" class="btn btn-glass" id="galNext">›</button></div>' +
      '<div id="galText"></div>';
    openModal('lectureGalleryModal');
    var urls = [];
    var chain = Promise.resolve();
    sess.pages.forEach(function (pg, i) {
      chain = chain.then(function () {
        return idbGetPage(pg.id).then(function (rec) {
          if (rec && rec.blob) {
            urls[i] = URL.createObjectURL(rec.blob);
            if (/^text\//.test(pg.mime || '') && rec.blob.text) {
              return rec.blob.text().then(function (t) {
                var gt = document.getElementById('galText');
                if (gt && i === idx) gt.innerHTML = '<div class="card mt"><h4>' + esc(tr('محتوى الملف', 'Contenu du fichier', 'File content')) + '</h4><p style="white-space:pre-wrap">' + esc(t) + '</p></div>';
              }).catch(function () { return null; });
            }
          } else if (rec && rec.dataUri) urls[i] = rec.dataUri;
          else if (pg.dataUri) urls[i] = pg.dataUri;
          return null;
        }).catch(function () { return null; });
      });
    });
    chain.then(function () {
      function show(k) {
        idx = Math.max(0, Math.min(sess.pages.length - 1, k));
        var pg = sess.pages[idx];
        var stage = document.getElementById('galStage');
        var cnt = document.getElementById('galCount');
        if (!stage || !pg) return;
        if (pg.kind === 'image' && urls[idx]) {
          stage.innerHTML = '<img class="gal-img" src="' + urls[idx] + '" alt="">' +
            '<p class="mt" style="text-align:center"><a class="btn btn-glass" href="' + urls[idx] + '" download="' + esc(pg.name || 'page.jpg') + '">⬇️ ' + esc(tr('تحميل الصورة الأصلية', 'Télécharger l’image originale', 'Download original image')) + '</a></p>';
        } else {
          stage.innerHTML = '<div class="card"><p style="margin:0">📎 ' + esc(pg.name) + ' <span class="dim small">(' + Math.max(1, Math.round((pg.size || 0) / 1024)) + ' KB)</span></p>' +
            (urls[idx] ? '<p class="mt"><a class="btn btn-glass" href="' + urls[idx] + '" download="' + esc(pg.name) + '">' + esc(tr('تنزيل الملف', 'Télécharger le fichier', 'Download file')) + '</a></p>' : '') + '</div>';
        }
        if (cnt) cnt.textContent = (idx + 1) + ' / ' + sess.pages.length;
      }
      var pv = document.getElementById('galPrev'), nx = document.getElementById('galNext');
      if (pv) pv.addEventListener('click', function () { show(idx - 1); });
      if (nx) nx.addEventListener('click', function () { show(idx + 1); });
      show(0);
    });
  }

  /* ── Subject form (create/edit + weekly schedule) ──────────────────────── */
  var lecEditId = null;
  function openLectureSubjectForm(editId) {
    lecEditId = editId || null;
    var subj = editId ? lecSubjectById(editId) : null;
    var body = $('#lsubjBody');
    if (!body) return;
    var sch = subj && subj.schedule && subj.schedule.length ? subj.schedule.map(function (e) { return { day: +e.day, time: e.time || '08:00', type: e.type || 'cours' }; }) : [{ day: 1, time: '08:00', type: 'cours' }];
    body.innerHTML =
      '<div class="form-grid">' +
      '<label><span>' + esc(tr('اسم المادة', 'Matière', 'Subject name')) + '</span><input id="lsName" class="glass-input" value="' + esc(subj ? subj.name : '') + '" placeholder="' + esc(tr('مثال: الرياضيات', 'Ex : Mathématiques', 'e.g. Mathematics')) + '"></label>' +
      '<label><span>' + esc(tr('السداسي', 'Semestre', 'Semester')) + '</span><select id="lsSemester" class="glass-input"><option value="S1"' + (subj && subj.semester === 'S2' ? '' : ' selected') + '>S1</option><option value="S2"' + (subj && subj.semester === 'S2' ? ' selected' : '') + '>S2</option></select></label>' +
      '</div>' +
      '<h4 class="mt">' + esc(tr('الجدول الأسبوعي (اختياري — للتوجيه التلقائي في الوضع Auto)', 'Emploi du temps hebdomadaire (optionnel — routage auto)', 'Weekly timetable (optional — Auto routing)')) + '</h4>' +
      '<div id="lsSched"></div>' +
      '<button type="button" class="btn btn-glass mt" id="lsAddRow">+ ' + esc(tr('إضافة حصة', 'Ajouter une séance', 'Add session slot')) + '</button>' +
      '<div class="row gap mt"><button type="button" class="btn btn-primary" id="lsSave">' + esc(tr('حفظ المادة', 'Enregistrer la matière', 'Save subject')) + '</button></div>';
    var schedBox = $('#lsSched');
    function rowHtml(r) {
      return '<div class="sched-row mt"><label><span>' + esc(tr('اليوم', 'Jour', 'Day')) + '</span><select class="glass-input ls-day">' +
        LEC_DAY_IDX.map(function (d) { return '<option value="' + d + '"' + (+r.day === d ? ' selected' : '') + '>' + esc(lecDayName(d)) + '</option>'; }).join('') + '</select></label>' +
        '<label><span>' + esc(tr('الوقت', 'Heure', 'Time')) + '</span><input type="time" class="glass-input ls-time" value="' + esc(r.time || '08:00') + '"></label>' +
        '<label><span>' + esc(tr('النوع', 'Type', 'Type')) + '</span><select class="glass-input ls-type">' +
        '<option value="cours"' + (r.type === 'cours' ? ' selected' : '') + '>' + esc(tr('محاضرة', 'Cours', 'Lecture')) + '</option>' +
        '<option value="td"' + (r.type === 'td' ? ' selected' : '') + '>TD</option>' +
        '<option value="tp"' + (r.type === 'tp' ? ' selected' : '') + '>TP</option></select></label>' +
        '<button type="button" class="btn btn-danger ls-row-del" aria-label="✕">✕</button></div>';
    }
    function collectSch() {
      return $$('#lsSched .sched-row').map(function (row) {
        return {
          day: +row.querySelector('.ls-day').value,
          time: row.querySelector('.ls-time').value || '',
          type: row.querySelector('.ls-type').value,
        };
      });
    }
    function renderRows() {
      schedBox.innerHTML = sch.map(rowHtml).join('');
      $$('#lsSched .ls-row-del').forEach(function (b, i) {
        b.addEventListener('click', function () { sch = collectSch(); sch.splice(i, 1); renderRows(); });
      });
    }
    renderRows();
    var addRow = $('#lsAddRow');
    if (addRow) addRow.addEventListener('click', function () { sch = collectSch(); sch.push({ day: 1, time: '08:00', type: 'cours' }); renderRows(); });
    var saveBtn = $('#lsSave');
    if (saveBtn) saveBtn.addEventListener('click', function () {
      var name = $('#lsName').value.trim();
      if (!name) { toast(tr('اسم المادة مطلوب', 'Nom de la matière requis', 'Subject name required'), 'err'); return; }
      var data = { name: name, semester: $('#lsSemester').value, schedule: collectSch() };
      if (lecEditId) {
        var t2 = lecSubjectById(lecEditId);
        if (t2) Object.assign(t2, data);
      } else {
        lecSubjects().push(Object.assign({ id: uid('sub'), createdAt: Date.now() }, data));
      }
      saveState();
      closeModal('lectureSubjectModal');
      renderLectures();
      toast(tr('حُفظت المادة ✓', 'Matière enregistrée ✓', 'Subject saved ✓'), 'ok');
    });
    openModal('lectureSubjectModal');
    setTimeout(function () { var n = $('#lsName'); if (n) n.focus(); }, 30);
  }

  /* ── Smart upload modal: Auto ⚡ vs Manual ✍️ ──────────────────────────── */
  var luMode = 'auto';
  var luCtx = { subjectId: null, type: 'cours' };
  var luPending = [];
  function openLectureUpload(ctx) {
    ctx = ctx || {};
    luCtx = { subjectId: ctx.subjectId || null, type: ctx.type || 'cours' };
    luMode = 'auto';
    luPending = [];
    renderLuBody();
    openModal('lectureUploadModal');
  }
  function refreshLuAutoLabels() {
    var res = lecResolveAuto(luCtx.subjectId, luCtx.type);
    var sEl = document.getElementById('luAutoSubject');
    var tEl = document.getElementById('luAutoType');
    var nEl = document.getElementById('luAutoNum');
    var wEl = document.getElementById('luAutoWhen');
    var tiEl = document.getElementById('luAutoTitle');
    if (!res.subject) {
      if (sEl) sEl.textContent = tr('— أنشئ مادة أولاً من الوضع اليدوي —', '— crée d’abord une matière (mode manuel) —', '— create a subject first (Manual mode) —');
      if (tEl) tEl.textContent = '';
      if (nEl) nEl.textContent = '';
      if (wEl) wEl.textContent = '';
      return;
    }
    var num = lecNextNum(res.subject.id, res.type);
    var today = new Date();
    if (sEl) sEl.textContent = res.subject.name + ' (' + (res.subject.semester || 'S1') + ')';
    if (tEl) tEl.textContent = lecTypeLabel(res.type);
    if (nEl) nEl.textContent = tr('رقم الحصة التالي: ', 'Prochaine séance : ', 'Next number: ') + lecTypeShort(res.type) + ' ' + lecPad(num);
    if (wEl) wEl.textContent = lecDayName(today.getDay()) + ' • ' + lecFmtDate(lecTodayIso());
    if (tiEl) tiEl.value = lecAutoTitle(res.subject, res.type, num, lecTodayIso());
  }
  function applyLuMode() {
    var autoBtn = document.getElementById('luModeAuto');
    var manBtn = document.getElementById('luModeManual');
    var autoPanel = document.getElementById('luAutoPanel');
    var manPanel = document.getElementById('luManualPanel');
    if (autoBtn) autoBtn.className = 'btn lu-mode-btn' + (luMode === 'auto' ? ' btn-primary' : ' btn-glass');
    if (manBtn) manBtn.className = 'btn lu-mode-btn' + (luMode === 'manual' ? ' btn-primary' : ' btn-glass');
    if (autoPanel) autoPanel.hidden = luMode !== 'auto';
    if (manPanel) manPanel.hidden = luMode !== 'manual';
  }
  function luManualSubjectId() {
    var sel = document.getElementById('luSubjectSel');
    return sel ? sel.value : null;
  }
  function luRefreshManualNum() {
    var numIn = document.getElementById('luNum');
    var typeSel = document.getElementById('luTypeSel');
    if (!numIn || !typeSel) return;
    var sid = luManualSubjectId();
    if (sid && sid !== '__new__') numIn.value = lecNextNum(sid, typeSel.value);
  }
  function renderLuBody() {
    var body = $('#luBody');
    if (!body) return;
    var subs = lecSubjects();
    var subjOptions = subs.map(function (s) {
      return '<option value="' + s.id + '">' + esc(s.name) + ' (' + esc(s.semester || 'S1') + ')</option>';
    }).join('') + '<option value="__new__">+ ' + esc(tr('مادة جديدة…', 'Nouvelle matière…', 'New subject…')) + '</option>';
    var res0 = lecResolveAuto(luCtx.subjectId, luCtx.type);
    body.innerHTML =
      '<div class="mode-switch" role="group" aria-label="mode">' +
      '<button type="button" class="btn lu-mode-btn btn-primary" id="luModeAuto">⚡ ' + esc(tr('الوضع الأوتوماتيكي (Auto)', 'Mode automatique (Auto)', 'Automatic mode (Auto)')) + '</button>' +
      '<button type="button" class="btn lu-mode-btn btn-glass" id="luModeManual">✍️ ' + esc(tr('الوضع اليدوي (Manual)', 'Mode manuel (Manual)', 'Manual mode')) + '</button></div>' +
      '<div id="luAutoPanel" class="mt">' +
      '<p class="dim small" style="margin:0">⚡ ' + esc(tr('المادة: ', 'Matière : ', 'Subject: ')) + '<strong id="luAutoSubject">—</strong> • <strong id="luAutoType"></strong></p>' +
      '<p class="dim small" style="margin:4px 0 0"><span id="luAutoNum"></span> • <span id="luAutoWhen"></span></p>' +
      '<label class="mt"><span>' + esc(tr('العنوان (تلقائي — قابل للتعديل)', 'Titre (auto — modifiable)', 'Title (auto — editable)')) + '</span><input id="luAutoTitle" class="glass-input"></label>' +
      '<p class="dim small mt">' + esc(tr('في Auto: تُوجَّه الحصة للمجلد والقسم النشطين أو الجدول الأسبوعي، وتُفحص ترويسة أول صفحة بـ AI/OCR لتصنيف Cours/TD، مع ترقيم وتأريخ مستقل تلقائياً.', 'En Auto : la séance est routée vers le dossier/onglet actif ou l’emploi du temps, et l’en-tête de la première page est analysée (IA/OCR) pour classer Cours/TD, avec numérotation et date automatiques.', 'In Auto: the session routes to the active folder/tab or weekly timetable, the first-page header is scanned by AI/OCR to classify Cours/TD, with independent auto numbering and dating.')) + '</p>' +
      '</div>' +
      '<div id="luManualPanel" class="mt" hidden>' +
      '<div class="form-grid">' +
      '<label><span>' + esc(tr('المادة', 'Matière', 'Subject')) + '</span><select id="luSubjectSel" class="glass-input">' + subjOptions + '</select></label>' +
      '<label id="luNewSubjectWrap" hidden><span>' + esc(tr('اسم المادة الجديدة', 'Nom de la nouvelle matière', 'New subject name')) + '</span><input id="luNewSubject" class="glass-input"></label>' +
      '<label><span>' + esc(tr('نوع الحصة', 'Type de séance', 'Session type')) + '</span><select id="luTypeSel" class="glass-input">' +
      '<option value="cours">' + esc(tr('محاضرة (Cours)', 'Cours', 'Lecture (Cours)')) + '</option>' +
      '<option value="td">' + esc(tr('أعمال موجهة (TD)', 'Travaux dirigés (TD)', 'Tutorial (TD)')) + '</option>' +
      '<option value="tp">' + esc(tr('أعمال تطبيقية (TP)', 'Travaux pratiques (TP)', 'Lab (TP)')) + '</option></select></label>' +
      '<label><span>' + esc(tr('اسم المحاضرة / السلسلة', 'Titre de la séance / série', 'Lecture / series title')) + '</span><input id="luTitle" class="glass-input" placeholder="' + esc(tr('مثال: سلسلة الدوال 1', 'Ex : série de fonctions 1', 'e.g. Functions series 1')) + '"></label>' +
      '<label><span>' + esc(tr('الرقم', 'Numéro', 'Number')) + '</span><input id="luNum" type="number" min="1" class="glass-input"></label>' +
      '<label><span>' + esc(tr('الفصل / السداسي', 'Semestre', 'Semester')) + '</span><select id="luSemester" class="glass-input"><option value="S1">S1</option><option value="S2">S2</option></select></label>' +
      '<label><span>' + esc(tr('التاريخ', 'Date', 'Date')) + '</span><input id="luDate" type="date" class="glass-input"></label>' +
      '</div></div>' +
      '<label class="mt"><span>' + esc(tr('ملاحظات (اختياري)', 'Notes (optionnel)', 'Notes (optional)')) + '</span><textarea id="luNotes" class="glass-input" rows="2"></textarea></label>' +
      '<div class="row gap mt"><button type="button" class="btn btn-glass" id="luPick">📷 ' + esc(tr('تصوير / رفع صور أو ملفات', 'Photo / import de fichiers', 'Photo / upload files')) + '</button>' +
      '<input type="file" id="luFiles" accept="image/*,.pdf,.doc,.docx,.txt" multiple capture="environment" hidden></div>' +
      '<div id="luPreviews"></div>' +
      '<div class="row gap mt"><button type="button" class="btn btn-primary" id="luSave">💾 ' + esc(tr('حفظ في دروسي', 'Enregistrer dans Mes cours', 'Save to My Lectures')) + '</button></div>';
    var modeAuto = $('#luModeAuto'), modeMan = $('#luModeManual');
    if (modeAuto) modeAuto.addEventListener('click', function () { luMode = 'auto'; applyLuMode(); refreshLuAutoLabels(); });
    if (modeMan) modeMan.addEventListener('click', function () { luMode = 'manual'; applyLuMode(); luRefreshManualNum(); if (res0.subject) { var ss = $('#luSubjectSel'); if (ss) ss.value = res0.subject.id; } });
    var subjSel = $('#luSubjectSel');
    if (subjSel) {
      if (res0.subject) subjSel.value = res0.subject.id;
      subjSel.addEventListener('change', function () {
        var wrap = $('#luNewSubjectWrap');
        if (wrap) wrap.hidden = this.value !== '__new__';
        luRefreshManualNum();
      });
    }
    var typeSel = $('#luTypeSel');
    if (typeSel) {
      typeSel.value = luCtx.type || 'cours';
      typeSel.addEventListener('change', luRefreshManualNum);
    }
    var dateIn = $('#luDate');
    if (dateIn) dateIn.value = lecTodayIso();
    var luIn = $('#luFiles');
    var pickBtn = $('#luPick');
    if (pickBtn && luIn) pickBtn.addEventListener('click', function () { luIn.click(); });
    if (luIn) luIn.addEventListener('change', function () {
      var files = Array.prototype.slice.call(luIn.files || []);
      luIn.value = '';
      files.forEach(function (f) { luAddFile(f); });
    });
    var saveBtn = $('#luSave');
    if (saveBtn) saveBtn.addEventListener('click', luSave);
    applyLuMode();
    refreshLuAutoLabels();
    renderLuPreviews();
  }
  function renderLuPreviews() {
    var box = $('#luPreviews');
    if (!box) return;
    var badge = '<span class="upload-badge ok">✅ ' + esc(tr('تم رفع الصورة/الملف بنجاح', 'Image/fichier importé avec succès', 'Image/file uploaded successfully')) + '</span>';
    box.innerHTML = luPending.length
      ? '<div class="lu-previews">' + luPending.map(function (p, i) {
          if (p.kind === 'image') {
            return '<div class="lu-prev"><img class="lu-thumb" src="' + p.meta.dataUri + '" alt="">' + badge +
              '<span class="dim small">' + esc(p.meta.w + '×' + p.meta.h + ' • ' + imgSizeKb(p.meta.dataUri) + ' KB') + '</span>' +
              '<button type="button" class="btn btn-danger" data-lu-rm="' + i + '" aria-label="✕">✕</button></div>';
          }
          return '<div class="lu-prev lu-file-chip"><span>📎 ' + esc(p.name) + '</span>' + badge +
            '<span class="dim small">' + esc(Math.max(1, Math.round((p.size || 0) / 1024)) + ' KB') + '</span>' +
            '<button type="button" class="btn btn-danger" data-lu-rm="' + i + '" aria-label="✕">✕</button></div>';
        }).join('') + '</div>'
      : '';
    $$('#luPreviews [data-lu-rm]').forEach(function (b) {
      b.addEventListener('click', function () {
        luPending.splice(+b.getAttribute('data-lu-rm'), 1);
        renderLuPreviews();
      });
    });
  }
  function lecScanHeader(meta) {
    if (!meta || luMode !== 'auto') return;
    lecOcrImage(meta.dataUri).then(function (txt) {
      var detected = lecClassifyText(txt);
      if (detected && detected !== luCtx.type) {
        luCtx.type = detected;
        refreshLuAutoLabels();
        toast(tr('صُنّفت الصفحة تلقائياً كـ: ', 'Page classée automatiquement en : ', 'Page auto-classified as: ') + lecTypeLabel(detected), 'ok');
      }
    }).catch(function () {});
  }
  function luAddFile(f) {
    var MAX_LU_FILE = 25 * 1024 * 1024;
    if (f.size && f.size > MAX_LU_FILE) {
      toast(tr('الملف كبير جداً — الحد الأقصى 25MB', 'Fichier trop volumineux — max 25 Mo', 'File too large — max 25MB'), 'err');
      return;
    }
    var isImg = /^image\//.test(f.type || '') || /\.(jpe?g|png|webp|gif)$/i.test(f.name || '');
    if (!isImg) {
      var okDocType = /application\/(pdf|msword|vnd\.openxmlformats-officedocument\.wordprocessingml\.document)|text\/plain/.test(f.type || '') || /\.(pdf|docx?|txt)$/i.test(f.name || '');
      if (!okDocType) {
        toast(tr('نوع ملف غير مدعوم — الصور وPDF وWord وTXT فقط', 'Type non pris en charge — images, PDF, Word et TXT uniquement', 'Unsupported file type — images, PDF, Word and TXT only'), 'err');
        return;
      }
    }
    if (isImg) {
      compressImageFileMeta(f, 1400, 0.82).then(function (meta) {
        var first = !luPending.length;
        luPending.push({ kind: 'image', name: f.name || 'image.jpg', mime: f.type || 'image/jpeg', size: f.size || 0, meta: meta });
        renderLuPreviews();
        if (first) lecScanHeader(meta);
      }).catch(function () {
        toast(tr('تعذّر قراءة الصورة', 'Image illisible', 'Could not read image'), 'err');
      });
    } else {
      luPending.push({ kind: 'file', name: f.name || 'file', mime: f.type || '', size: f.size || 0, file: f });
      renderLuPreviews();
    }
  }
  function luSave() {
    if (!luPending.length) {
      toast(tr('أضف صورة أو ملفاً أولاً', 'Ajoute d’abord une image ou un fichier', 'Add a photo or file first'), 'err');
      return;
    }
    var notesEl = document.getElementById('luNotes');
    var notes = notesEl ? notesEl.value.trim() : '';
    var subject = null, type = luCtx.type || 'cours', num = 0, title = '';
    var dateIso = lecTodayIso(), semester = '';
    if (luMode === 'manual') {
      var sel = luManualSubjectId();
      var semSel = document.getElementById('luSemester');
      semester = semSel ? semSel.value : 'S1';
      if (sel === '__new__') {
        var nmEl = document.getElementById('luNewSubject');
        var nm = nmEl ? nmEl.value.trim() : '';
        if (!nm) { toast(tr('اكتب اسم المادة الجديدة', 'Écris le nom de la nouvelle matière', 'Enter the new subject name'), 'err'); return; }
        subject = { id: uid('sub'), name: nm, semester: semester, schedule: [], createdAt: Date.now() };
        lecSubjects().push(subject);
      } else {
        subject = lecSubjectById(sel);
      }
      var typeSel = document.getElementById('luTypeSel');
      if (typeSel) type = typeSel.value;
      var numIn = document.getElementById('luNum');
      num = numIn ? (parseInt(numIn.value, 10) || 0) : 0;
      var titleIn = document.getElementById('luTitle');
      title = titleIn ? titleIn.value.trim() : '';
      var dateIn = document.getElementById('luDate');
      if (dateIn && dateIn.value) dateIso = dateIn.value;
    } else {
      var res = lecResolveAuto(luCtx.subjectId, luCtx.type);
      subject = res.subject;
      type = res.type;
      if (subject) semester = subject.semester || 'S1';
      var autoTitle = document.getElementById('luAutoTitle');
      title = autoTitle ? autoTitle.value.trim() : '';
    }
    if (!subject) {
      toast(tr('أنشئ مادة أولاً (الوضع اليدوي ← مادة جديدة)', 'Crée d’abord une matière (mode manuel)', 'Create a subject first (Manual mode)'), 'err');
      return;
    }
    if (!semester) semester = subject.semester || 'S1';
    if (!num || num < 1) num = lecNextNum(subject.id, type);
    if (!title) title = lecAutoTitle(subject, type, num, dateIso);
    var pageMetas = new Array(luPending.length);
    var puts = luPending.map(function (p, i) {
      var pid = uid('pg');
      var meta = { id: pid, kind: p.kind, name: p.name, mime: p.mime || '', size: p.size || (p.meta ? imgSizeKb(p.meta.dataUri) * 1024 : 0), w: p.meta ? p.meta.w : 0, h: p.meta ? p.meta.h : 0 };
      var rec = { id: pid, kind: p.kind, name: p.name, mime: p.mime || '' };
      if (p.kind === 'image') rec.dataUri = p.meta.dataUri;
      else rec.blob = p.file;
      return idbPutPage(rec).then(function (ok) {
        if (!ok && p.kind === 'image') meta.dataUri = p.meta.dataUri;
        pageMetas[i] = meta;
      });
    });
    Promise.all(puts).then(function () {
      var sess = {
        id: uid('lec'), subjectId: subject.id, type: type, num: num, title: title,
        date: dateIso, dayIdx: lecDayIdxFromIso(dateIso), semester: semester,
        notes: notes, pages: pageMetas, ocrText: '', createdAt: Date.now(),
      };
      lecSessions().push(sess);
      saveState();
      lecturesView = { subjectId: subject.id, tab: type };
      closeModal('lectureUploadModal');
      luPending = [];
      renderLectures();
      toast(tr('حُفظ الدرس بنجاح ✓', 'Séance enregistrée ✓', 'Session saved ✓'), 'ok');
      // background OCR: index extracted text now so full-text search finds it later
      if (sess.pages && sess.pages.length) {
        lecSessionText(sess).then(function () { try { refreshLecBody(); } catch (e) {} }).catch(function () {});
      }
    });
  }

  /* ── Flagship CP4: sidebar, command palette, drag-drop, mobile APIs ────── */
  function buzz() { try { if (navigator.vibrate) navigator.vibrate(15); } catch (e) {} }

  function shareText(title, text) {
    if (navigator.share) {
      navigator.share({ title: title, text: text }).catch(function (err) {
        if (err && err.name === 'AbortError') return;
        copyText(text);
      });
    } else {
      copyText(text);
    }
  }

  /* wake lock (Presenter slideshow + Academia study) — fully feature-detected */
  var wakeOn = false, wakeSentinel = null;
  function acquireWake() {
    if (!('wakeLock' in navigator) || wakeSentinel) return;
    try {
      navigator.wakeLock.request('screen').then(function (sent) {
        wakeSentinel = sent;
        sent.addEventListener('release', function () { wakeSentinel = null; });
      }).catch(function () {});
    } catch (e) {}
  }
  function releaseWake() {
    if (wakeSentinel) { try { wakeSentinel.release(); } catch (e) {} wakeSentinel = null; }
  }
  function setWakeOn(on) {
    wakeOn = !!on;
    if (wakeOn) acquireWake(); else releaseWake();
  }
  document.addEventListener('visibilitychange', function () {
    if (document.visibilityState === 'visible' && wakeOn) acquireWake();
  });
  document.addEventListener('fullscreenchange', function () {
    if (document.fullscreenElement && wakeOn) acquireWake();
  });

  /* speech dictation (SpeechRecognition feature-detected; buttons only render when supported) */
  function srCtor() { return window.SpeechRecognition || window.webkitSpeechRecognition || null; }
  var activeRec = null, activeRecBtn = null;
  function injectMicButtons(rootEl) {
    if (!srCtor() || !rootEl) return;
    rootEl.querySelectorAll('label').forEach(function (lab) {
      if (lab.querySelector('.mic-btn')) return;
      var field = lab.querySelector('textarea.glass-input, input.glass-input:not([type="number"])');
      if (!field) return;
      var b = document.createElement('button');
      b.type = 'button';
      b.className = 'mic-btn btn btn-glass';
      b.setAttribute('aria-label', tr('إملاء صوتي', 'Dictée vocale', 'Voice dictation'));
      b.textContent = '🎤';
      lab.appendChild(b);
    });
  }
  function injectMics() {
    ['inventorRoot', 'academiaRoot', 'internshipsRoot', 'logisticsRoot'].forEach(function (id) {
      injectMicButtons(document.getElementById(id));
    });
  }
  function toggleDictate(btn) {
    var SR = srCtor();
    if (!SR || !btn) return;
    if (activeRec && activeRecBtn === btn) { try { activeRec.stop(); } catch (e) {} return; }
    if (activeRec) { try { activeRec.stop(); } catch (e) {} }
    var lab = btn.closest ? btn.closest('label') : btn.parentElement;
    var target = lab ? lab.querySelector('textarea, input') : null;
    if (!target) return;
    var rec = new SR();
    rec.lang = lang() === 'ar' ? 'ar-DZ' : (lang() === 'fr' ? 'fr-FR' : 'en-US');
    rec.interimResults = false;
    rec.maxAlternatives = 1;
    activeRec = rec; activeRecBtn = btn;
    btn.classList.add('recording');
    rec.onresult = function (ev) {
      var txt = '';
      for (var i = 0; i < ev.results.length; i++) txt += ev.results[i][0].transcript;
      txt = txt.trim();
      if (txt) {
        target.value = ((target.value || '').replace(/\s+$/, '') + (target.value ? ' ' : '')) + txt;
        target.dispatchEvent(new Event('input', { bubbles: true }));
      }
    };
    function cleanup() {
      btn.classList.remove('recording');
      if (activeRec === rec) { activeRec = null; activeRecBtn = null; }
    }
    rec.onend = cleanup;
    rec.onerror = cleanup;
    try { rec.start(); } catch (e) { cleanup(); }
  }
  document.addEventListener('click', function (e) {
    var b = e.target.closest ? e.target.closest('.mic-btn') : null;
    if (b) { e.preventDefault(); toggleDictate(b); }
  });

  /* command palette (Ctrl/⌘+K) + JSON backup (Ctrl/⌘+S) */
  function exportBackupNow() {
    var stamp = new Date().toISOString().slice(0, 10);
    download('rafiq-backup-' + stamp + '.json', JSON.stringify(buildBackup(), null, 2), 'application/json');
    toast(tr('تم تحميل النسخة الاحتياطية ✓', 'Sauvegarde téléchargée ✓', 'Backup downloaded ✓'), 'ok');
  }
  var PAL_BRANCHES = [
    ['home', 'الرئيسية', 'Accueil', 'Home'],
    ['lectures', 'دروسي', 'Mes cours', 'My Lectures'],
    ['inventor', 'مختبر المخترع', 'Labo Inventeur', 'Inventor Lab'],
    ['academia', 'الأكاديميا', 'Université', 'Academia'],
    ['internships', 'التربصات والكفاءة', 'Stages & compétences', 'Internships & skills'],
    ['thesis', 'مذكرة التخرج 1275', 'Mémoire 1275', 'Thesis 1275'],
    ['presenter', 'مُعرِض', 'Présentateur', 'Presenter'],
    ['market', 'سوق الطلبة', 'Marché étudiant', 'Student market'],
    ['logistics', 'الخدمات اللوجستية', 'Logistique', 'Logistics'],
  ];
  function paletteItems() {
    var items = [];
    PAL_BRANCHES.forEach(function (b) {
      var lbl = lang() === 'fr' ? b[2] : (lang() === 'en' ? b[3] : b[1]);
      items.push({
        label: lbl, hint: b[1] + ' · ' + b[2] + ' · ' + b[3],
        run: (function (r) { return function () { location.hash = '#' + r; }; })(b[0]),
      });
    });
    TOOLS.forEach(function (t) {
      var tl = lang() === 'fr' ? t.fr : (lang() === 'en' ? t.en : t.ar);
      items.push({
        label: tl, hint: tr('مختبر المخترع', 'Labo Inventeur', 'Inventor Lab'),
        run: function () {
          location.hash = '#inventor';
          setTimeout(function () {
            var el = document.getElementById('tool-' + t.id);
            if (el) el.scrollIntoView({ behavior: 'smooth', block: 'start' });
          }, 140);
        },
      });
    });
    items.push({ label: tr('تصدير نسخة احتياطية JSON', 'Exporter la sauvegarde JSON', 'Export JSON backup'), hint: 'Ctrl+S', run: exportBackupNow });
    items.push({ label: tr('💎 باقات الاشتراك ونموذج العمل (SaaS Plans)', '💎 Formules SaaS & modèle économique', '💎 SaaS Plans & business model'), run: openPlans });
    items.push({
      label: tr('تبديل المظهر', 'Changer le thème', 'Toggle theme'), hint: '☀ / ☾',
      run: function () { var b = $('#btnTheme'); if (b) b.click(); },
    });
    items.push({
      label: tr('عرض جديد في المُعرِض', 'Nouvelle présentation', 'New deck in Presenter'), hint: '',
      run: function () {
        location.hash = '#presenter';
        setTimeout(function () { var b = $('#deckNew'); if (b) b.click(); }, 120);
      },
    });
    var deck = activeDeck();
    if (deck) {
      items.push({ label: tr('تصدير العرض HTML', 'Exporter le deck HTML', 'Export deck HTML'), hint: deck.name, run: function () { downloadDeckHtml(deck); } });
      items.push({ label: tr('تصدير العرض PowerPoint (.pptx)', 'Exporter le deck PowerPoint (.pptx)', 'Export deck PowerPoint (.pptx)'), hint: deck.name, run: function () { exportDeckPptx(deck); } });
    }
    return items;
  }
  var palSel = 0, palFiltered = [];
  function palEls() { return { ov: $('#paletteOverlay'), inp: $('#palInput'), list: $('#palList') }; }
  function palOpen() {
    var p = palEls();
    if (!p.ov) return;
    p.ov.hidden = false;
    p.inp.placeholder = tr('ابحث عن قسم أو أداة أو تصدير…', 'Chercher une section, un outil, un export…', 'Search a branch, tool or export…');
    p.inp.value = '';
    palSel = 0;
    palRender('');
    setTimeout(function () { try { p.inp.focus(); p.inp.select(); } catch (e) {} }, 30);
    buzz();
  }
  function palClose() { var p = palEls(); if (p.ov) p.ov.hidden = true; }
  function palRender(q) {
    var p = palEls();
    if (!p.list) return;
    q = (q || '').trim().toLowerCase();
    palFiltered = paletteItems().filter(function (it) {
      return !q || (it.label + ' ' + (it.hint || '')).toLowerCase().indexOf(q) >= 0;
    });
    if (palSel > palFiltered.length - 1) palSel = Math.max(0, palFiltered.length - 1);
    p.list.innerHTML = palFiltered.length ? palFiltered.map(function (it, i) {
      return '<button type="button" class="pal-item' + (i === palSel ? ' sel' : '') + '" data-pal="' + i + '"><span class="grow">' + esc(it.label) + '</span>' + (it.hint ? '<span class="dim small">' + esc(it.hint) + '</span>' : '') + '</button>';
    }).join('') : '<p class="dim" style="padding:10px">' + esc(tr('لا نتائج', 'Aucun résultat', 'No results')) + '</p>';
    $$('#palList [data-pal]').forEach(function (b) {
      b.addEventListener('click', function () { palRun(+b.getAttribute('data-pal')); });
    });
  }
  function palRun(i) {
    var it = palFiltered[i];
    palClose();
    if (it) { buzz(); it.run(); }
  }
  document.addEventListener('keydown', function (e) {
    if (!(e.ctrlKey || e.metaKey)) return;
    var k = String(e.key || '').toLowerCase();
    if (k === 'k') {
      e.preventDefault();
      var p = palEls();
      if (p.ov && !p.ov.hidden) palClose(); else palOpen();
    } else if (k === 's') {
      e.preventDefault();
      exportBackupNow();
    }
  });

  /* drag & drop import anywhere (.json backup / .txt / .md → deck) */
  var dragDepth = 0;
  function setDropVisible(v) {
    var d = $('#dropOverlay');
    if (!d) return;
    if (v) {
      var t = $('#dropText');
      if (t) t.textContent = tr('أفلت هنا — JSON للاستعادة، TXT/MD لعرض، أو صورة (شريحة/محاضرة/سبورة)', 'Dépose ici — JSON (restauration), TXT/MD (présentation) ou image (diapo/cours/tableau)', 'Drop here — JSON to restore, TXT/MD for a deck, or an image (slide/lecture/whiteboard)');
    }
    d.hidden = !v;
  }
  function isFilesDrag(e) {
    if (!e.dataTransfer || !e.dataTransfer.types) return false;
    for (var i = 0; i < e.dataTransfer.types.length; i++) {
      if (e.dataTransfer.types[i] === 'Files') return true;
    }
    return false;
  }
  window.addEventListener('dragenter', function (e) {
    if (isFilesDrag(e)) { dragDepth++; setDropVisible(true); e.preventDefault(); }
  });
  window.addEventListener('dragover', function (e) {
    if (isFilesDrag(e)) e.preventDefault();
  });
  window.addEventListener('dragleave', function () {
    dragDepth = Math.max(0, dragDepth - 1);
    if (!dragDepth) setDropVisible(false);
  });
  window.addEventListener('drop', function (e) {
    e.preventDefault();
    dragDepth = 0;
    setDropVisible(false);
    var files = (e.dataTransfer && e.dataTransfer.files) || [];
    for (var i = 0; i < files.length; i++) handleDroppedFile(files[i]);
  });
  function handleDroppedFile(file) {
    var name = file.name || '';
    if (/\.json$/i.test(name)) { importBackupFile(file); return; }
    if (/\.(txt|md)$/i.test(name)) {
      var r = new FileReader();
      r.onload = function () {
        createDeckFromText(name.replace(/\.(txt|md)$/i, ''), String(r.result || ''));
        if (currentRoute() === 'presenter') renderPresenter();
        location.hash = '#presenter';
        toast(tr('أُنشئ عرض من الملف النصي ✓', 'Présentation créée depuis le texte ✓', 'Deck created from text file ✓'), 'ok');
      };
      r.readAsText(file);
      return;
    }
    if (/^image\//.test(file.type || '')) {
      var routeNow = currentRoute();
      if (routeNow === 'presenter') { attachSlideImage(file); return; }
      if (routeNow === 'academia' || routeNow === 'inventor') {
        toast(tr('جارٍ قراءة الصورة…', 'Lecture de l’image…', 'Reading image…'), 'ok');
        photoTextFromFile(file).then(function (txt) {
          if (!txt) { toast(tr('لم يُستخرج نص من الصورة', 'Aucun texte extrait de l’image', 'No text extracted from image'), 'err'); return; }
          if (routeNow === 'academia') {
            var ta2 = $('#acLecture');
            if (ta2) { ta2.value = (ta2.value ? ta2.value.replace(/\s+$/, '') + '\n' : '') + txt; ta2.dispatchEvent(new Event('input', { bubbles: true })); }
          } else {
            var tgt2 = document.querySelector('#tool-studio [data-k="problem"]') || document.querySelector('#inventorRoot [data-k="problem"]');
            if (tgt2) tgt2.value = txt;
          }
          toast(tr('تمت إضافة النص المستخرج ✓', 'Texte extrait ajouté ✓', 'Extracted text added ✓'), 'ok');
        }).catch(function () {
          toast(tr('تعذّرت قراءة الصورة (OCR/AI) — حاول مجدداً', 'Échec OCR/IA — réessaie', 'Could not read image (OCR/AI) — try again'), 'err');
        });
        return;
      }
    }
    toast(tr('نوع ملف غير مدعوم — استخدم JSON أو TXT أو MD أو صورة', 'Type non pris en charge — JSON, TXT, MD ou image', 'Unsupported type — use JSON, TXT, MD or an image'), 'err');
  }

  /* swipe navigation between branches (RTL-aware, form fields excluded) */
  var swStart = null;
  document.addEventListener('touchstart', function (e) {
    var t = e.target;
    if (t && t.closest && t.closest('input,textarea,select,[contenteditable="true"],.overlay,.modal')) { swStart = null; return; }
    var touch = e.touches && e.touches[0];
    swStart = touch ? { x: touch.clientX, y: touch.clientY } : null;
  }, { passive: true });
  document.addEventListener('touchend', function (e) {
    if (!swStart) return;
    var sx = swStart.x, sy = swStart.y;
    swStart = null;
    var touch = e.changedTouches && e.changedTouches[0];
    if (!touch) return;
    var dx = touch.clientX - sx, dy = touch.clientY - sy;
    if (Math.abs(dx) < 70 || Math.abs(dx) < Math.abs(dy) * 1.5) return;
    var idx = ROUTES.indexOf(currentRoute());
    if (idx < 0) return;
    var rtl = document.documentElement.getAttribute('dir') === 'rtl';
    var forward = rtl ? dx < 0 : dx > 0;
    var ni = forward ? idx + 1 : idx - 1;
    if (ni < 0 || ni >= ROUTES.length) return;
    location.hash = '#' + ROUTES[ni];
  }, { passive: true });

  /* collapsible Liquid Glass sidebar (desktop dock) */
  function initSidebar() {
    var saved = null;
    try { saved = localStorage.getItem('rafiq_sb_collapsed'); } catch (e) {}
    if (saved === '1') document.body.classList.add('sb-collapsed');
    var lbl = $('#sbToggleLbl');
    if (lbl) lbl.textContent = tr('طيّ القائمة', 'Réduire', 'Collapse menu');
    var t = $('#sbToggle');
    if (t) t.addEventListener('click', function () {
      var c = document.body.classList.toggle('sb-collapsed');
      try { localStorage.setItem('rafiq_sb_collapsed', c ? '1' : '0'); } catch (e) {}
      setTimeout(moveLens, 380);
      buzz();
    });
  }

  /* install prompt (beforeinstallprompt + iOS Share→Add guide) */
  var deferredInstall = null;
  function isStandalone() {
    try { if (window.matchMedia('(display-mode: standalone)').matches) return true; } catch (e) {}
    return window.navigator.standalone === true;
  }
  function isIOS() {
    var ua = navigator.userAgent || '';
    return /iPad|iPhone|iPod/.test(ua) || (navigator.platform === 'MacIntel' && (navigator.maxTouchPoints || 0) > 1);
  }
  function installDismissed() {
    try { return localStorage.getItem('rafiq_install_dismissed') === '1'; } catch (e) { return false; }
  }
  function maybeShowInstall() {
    var b = $('#installBanner');
    if (!b) return;
    if (isStandalone() || installDismissed()) { b.hidden = true; return; }
    var txt = $('#ibText'), btn = $('#ibInstall');
    if (deferredInstall) {
      txt.textContent = tr('ثبّت رفيق الطالب على جهازك للعمل دون اتصال وبسرعة أكبر.', 'Installe Rafiq Al-Talib pour un accès hors-ligne plus rapide.', 'Install Rafiq Al-Talib for faster offline access.');
      btn.textContent = tr('تثبيت', 'Installer', 'Install');
      btn.hidden = false;
      b.hidden = false;
    } else if (isIOS()) {
      txt.textContent = tr('لتثبيت التطبيق: اضغط زر المشاركة ⤴ ثم «إضافة إلى الشاشة الرئيسية».', 'Pour installer : bouton Partager ⤴ puis « Sur l’écran d’accueil ».', 'To install: tap Share ⤴ then “Add to Home Screen”.');
      btn.hidden = true;
      b.hidden = false;
    } else {
      b.hidden = true;
    }
  }
  function initInstall() {
    window.addEventListener('beforeinstallprompt', function (e) {
      try { e.preventDefault(); } catch (err) {}
      deferredInstall = e;
      maybeShowInstall();
    });
    var ib = $('#ibInstall'), db = $('#ibDismiss');
    if (ib) ib.addEventListener('click', function () {
      if (!deferredInstall) return;
      try { deferredInstall.prompt(); } catch (e) {}
      deferredInstall.userChoice.then(function () {
        deferredInstall = null;
        var b = $('#installBanner');
        if (b) b.hidden = true;
      }).catch(function () {});
    });
    if (db) db.addEventListener('click', function () {
      try { localStorage.setItem('rafiq_install_dismissed', '1'); } catch (e) {}
      var b = $('#installBanner');
      if (b) b.hidden = true;
    });
    maybeShowInstall();
  }

  function initFlagship() {
    initSidebar();
    initInstall();
    var bp = $('#btnPalette');
    if (bp) bp.addEventListener('click', function () { palOpen(); });
    var p = palEls();
    if (p.inp) {
      p.inp.addEventListener('input', function () { palSel = 0; palRender(p.inp.value); });
      attachSearchSpinner(p.inp);
      p.inp.addEventListener('keydown', function (e) {
        if (e.key === 'ArrowDown' || e.key === 'ArrowUp') {
          e.preventDefault();
          if (!palFiltered.length) return;
          palSel = e.key === 'ArrowDown' ? Math.min(palFiltered.length - 1, palSel + 1) : Math.max(0, palSel - 1);
          palRender(p.inp.value);
        } else if (e.key === 'Enter') {
          e.preventDefault();
          palRun(palSel);
        } else if (e.key === 'Escape') {
          e.preventDefault();
          palClose();
        }
      });
    }
    if (p.ov) p.ov.addEventListener('click', function (e) { if (e.target === p.ov) palClose(); });
  }

  function init() {
    loadState();
    applyTheme();
    applyI18n();
    initFlagship();

    // service worker (relative path; harmless on non-secure contexts)
    if ('serviceWorker' in navigator) {
      window.addEventListener('load', function () {
        navigator.serviceWorker.register('./sw.js').catch(function () {});
      });
    }

    // dock navigation
    $$('.dock-btn').forEach(function (b) {
      b.addEventListener('click', function () { var r = b.getAttribute('data-route'); if (r) location.hash = '#' + r; });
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
      b.addEventListener('click', function () { var cid = b.getAttribute('data-close'); closeModal(cid); afterModalClose(cid); });
    });
    $$('.overlay').forEach(function (ov) {
      ov.addEventListener('click', function (e) { if (e.target === ov) { ov.hidden = true; afterModalClose(ov.id); } });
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
