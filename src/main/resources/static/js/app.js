/* EcoCompanion — JS condiviso: API /api/v1 con refresh automatico (11),
   tema scuro (46), i18n IT/EN (50), nav comune, PWA (49), messaggi IT (47). */
(function () {
  'use strict';
  var API = '/api/v1';
  /* Tema prima del render per evitare flash */
  try {
    var savedTheme = localStorage.getItem('eco-theme');
    if (savedTheme) document.documentElement.dataset.theme = savedTheme;
    else if (window.matchMedia && matchMedia('(prefers-color-scheme: dark)').matches)
      document.documentElement.dataset.theme = 'dark';
  } catch (e) { /* localStorage non disponibile */ }

  var STRINGS = {
    it: { home:'Home', premi:'Premi', dashboard:'Dashboard', classifica:'Classifica',
      gamification:'Sfide e badge', profilo:'Profilo', partner:'Partner', admin:'Admin',
      login:'Accedi', register:'Registrati', logout:'Esci', theme:'Tema scuro/chiaro',
      lang:'English', skip:'Salta al contenuto', footer:'EcoCompanion — punti per chi inquina meno.',
      loading:'Caricamento…', errorGeneric:'Si è verificato un errore. Riprova più tardi.',
      errorNet:'Connessione non riuscita. Controlla la rete e riprova.',
      sessionExpired:'Sessione scaduta: accedi di nuovo.', points:'punti', level:'Livello',
      prev:'Precedente', next:'Successiva', page:'Pagina', empty:'Nessun dato disponibile.',
      loginRequired:'Per vedere questa sezione devi prima accedere.' },
    en: { home:'Home', premi:'Rewards', dashboard:'Dashboard', classifica:'Leaderboard',
      gamification:'Challenges & badges', profilo:'Profile', partner:'Partners', admin:'Admin',
      login:'Log in', register:'Sign up', logout:'Log out', theme:'Dark/light theme',
      lang:'Italiano', skip:'Skip to content', footer:'EcoCompanion — points for polluting less.',
      loading:'Loading…', errorGeneric:'Something went wrong. Please try again later.',
      errorNet:'Connection failed. Check your network and try again.',
      sessionExpired:'Session expired: please log in again.', points:'points', level:'Level',
      prev:'Previous', next:'Next', page:'Page', empty:'No data available.',
      loginRequired:'You need to log in to see this section.' }
  };
  var lang = 'it';
  try { lang = localStorage.getItem('eco-lang') || 'it'; } catch (e) {}
  if (!STRINGS[lang]) lang = 'it';
  function t(key) { return (STRINGS[lang] && STRINGS[lang][key]) || STRINGS.it[key] || key; }

  function esc(s) {
    return String(s == null ? '' : s).replace(/[&<>"']/g, function (c) {
      return { '&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;' }[c];
    });
  }
  function fmtNum(n) {
    var v = Number(n); if (!isFinite(v)) return esc(n);
    return v.toLocaleString(lang === 'en' ? 'en-GB' : 'it-IT', { maximumFractionDigits: 2 });
  }
  function fmtDate(v) {
    if (!v) return '—'; var d = new Date(v); if (isNaN(d)) return esc(v);
    return d.toLocaleDateString(lang === 'en' ? 'en-GB' : 'it-IT') + ' ' +
      d.toLocaleTimeString(lang === 'en' ? 'en-GB' : 'it-IT', { hour:'2-digit', minute:'2-digit' });
  }
  /* Le liste API possono essere array o pagina Spring {content:[...]} */
  function listOf(data) {
    if (Array.isArray(data)) return data;
    if (data && Array.isArray(data.content)) return data.content;
    if (data && Array.isArray(data.items)) return data.items;
    return [];
  }
  function token() {
    try { return localStorage.getItem('token') || localStorage.getItem('jwtToken'); } catch (e) { return null; }
  }
  function storeTokens(d) {
    if (!d) return;
    var access = d.accessToken || d.token || d.jwtToken;
    try {
      if (access) { localStorage.setItem('token', access); localStorage.setItem('jwtToken', access); }
      if (d.refreshToken) localStorage.setItem('refreshToken', d.refreshToken);
    } catch (e) {}
  }
  function clearTokens() {
    try { ['token','jwtToken','refreshToken'].forEach(function (k) { localStorage.removeItem(k); }); } catch (e) {}
  }
  function isLogged() { return !!token(); }

  var refreshing = null;
  function tryRefresh() {
    if (refreshing) return refreshing;
    var rt = null; try { rt = localStorage.getItem('refreshToken'); } catch (e) {}
    if (!rt) return Promise.resolve(false);
    refreshing = fetch(API + '/auth/refresh', {
      method: 'POST', headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ refreshToken: rt })
    }).then(function (r) {
      if (!r.ok) return false;
      return r.json().then(function (d) { storeTokens(d); return !!token(); });
    }).catch(function () { return false; })
      .then(function (ok) { refreshing = null; return ok; });
    return refreshing;
  }

  /* apiFetch('/punti/saldo') -> JSON; su 401 tenta refresh una volta.
     Lancia Error con messaggio italiano (da {message,details} del backend). */
  function apiFetch(path, opts, retried) {
    opts = opts || {};
    var headers = Object.assign({}, opts.headers || {});
    var tk = token();
    if (tk && !opts.noAuth) headers['Authorization'] = 'Bearer ' + tk;
    var body = opts.body;
    if (body != null && typeof body === 'object' && !(body instanceof FormData)) {
      headers['Content-Type'] = 'application/json'; body = JSON.stringify(body);
    }
    return fetch(API + path, { method: opts.method || 'GET', headers: headers, body: body })
      .then(function (res) {
        if (res.status === 401 && !retried && !opts.noAuth) {
          return tryRefresh().then(function (ok) {
            if (ok) return apiFetch(path, opts, true);
            clearTokens();
            throw new Error(t('sessionExpired'));
          });
        }
        return res.text().then(function (text) {
          var data = null;
          try { data = text ? JSON.parse(text) : null; } catch (e) { data = text; }
          if (!res.ok) {
            var msg = (data && (data.message || data.error)) || t('errorGeneric');
            if (data && data.details) {
              var det = Array.isArray(data.details) ? data.details.join(' ')
                : Object.values(data.details).join(' ');
              if (det) msg += ' ' + det;
            }
            var err = new Error(msg); err.status = res.status; err.data = data; throw err;
          }
          return data;
        });
      }, function () { throw new Error(t('errorNet')); });
  }

  function logout() {
    var done = function () { clearTokens(); location.href = '/login.html'; };
    if (!token()) return done();
    apiFetch('/auth/logout', { method: 'POST' }).then(done, done);
  }

  /* Messaggio aria-live (47/48): usa #messaggio se presente, altrimenti lo crea */
  function msg(text, kind) {
    var el = document.getElementById('messaggio');
    if (!el) {
      el = document.createElement('div'); el.id = 'messaggio';
      var main = document.querySelector('main') || document.body;
      main.insertBefore(el, main.firstChild);
    }
    el.className = 'msg ' + (kind || 'ok');
    el.setAttribute('role', kind === 'error' ? 'alert' : 'status');
    el.setAttribute('aria-live', 'polite');
    el.hidden = false; el.textContent = text;
    el.scrollIntoView({ block: 'nearest' });
  }
  function skeleton(el, n) {
    if (!el) return;
    el.innerHTML = '';
    for (var i = 0; i < (n || 3); i++) {
      var d = document.createElement('div'); d.className = 'skeleton';
      d.setAttribute('aria-hidden', 'true'); el.appendChild(d);
    }
    el.setAttribute('aria-busy', 'true');
  }
  function unskeleton(el) { if (el) el.removeAttribute('aria-busy'); }

  function applyI18n() {
    document.documentElement.lang = lang;
    document.querySelectorAll('[data-i18n]').forEach(function (el) {
      el.textContent = t(el.getAttribute('data-i18n'));
    });
    document.querySelectorAll('[data-i18n-ph]').forEach(function (el) {
      el.setAttribute('placeholder', t(el.getAttribute('data-i18n-ph')));
    });
  }

  function injectChrome() {
    if (!document.querySelector('.skip-link')) {
      var skip = document.createElement('a');
      skip.className = 'skip-link'; skip.href = '#contenuto'; skip.textContent = t('skip');
      document.body.insertBefore(skip, document.body.firstChild);
    }
    var main = document.querySelector('main');
    if (main && !main.id) main.id = 'contenuto';
    if (!document.querySelector('.site-header')) {
      var page = location.pathname.split('/').pop() || 'index.html';
      var links = [['index.html','home'],['premi.html','premi'],['dashboard.html','dashboard'],
        ['classifica.html','classifica'],['gamification.html','gamification'],
        ['partner.html','partner'],['profilo.html','profilo'],['admin.html','admin']];
      var nav = links.map(function (l) {
        return '<a href="/' + l[0] + '"' + (page === l[0] ? ' aria-current="page"' : '') +
          ' data-i18n="' + l[1] + '">' + esc(t(l[1])) + '</a>';
      }).join('');
      var auth = isLogged()
        ? '<button type="button" class="icon-btn" id="eco-logout" data-i18n="logout">' + esc(t('logout')) + '</button>'
        : '<a class="icon-btn" href="/login.html" data-i18n="login">' + esc(t('login')) + '</a>' +
          '<a class="icon-btn" href="/Register.html" data-i18n="register">' + esc(t('register')) + '</a>';
      var header = document.createElement('header');
      header.className = 'site-header';
      header.innerHTML = '<div class="bar">' +
        '<a class="brand" href="/index.html"><img src="/images/logo.svg" alt="">EcoCompanion</a>' +
        '<nav class="main-nav" aria-label="Navigazione principale">' + nav + '</nav>' +
        '<div class="header-tools">' +
        '<button type="button" class="icon-btn" id="eco-theme" aria-label="' + esc(t('theme')) + '">◐</button>' +
        '<button type="button" class="icon-btn" id="eco-lang">' + esc(t('lang')) + '</button>' +
        auth + '</div></div>';
      document.body.insertBefore(header, document.body.children[1] || null);
      var lo = document.getElementById('eco-logout');
      if (lo) lo.addEventListener('click', logout);
      document.getElementById('eco-theme').addEventListener('click', function () {
        var next = document.documentElement.dataset.theme === 'dark' ? 'light' : 'dark';
        document.documentElement.dataset.theme = next;
        try { localStorage.setItem('eco-theme', next); } catch (e) {}
        document.dispatchEvent(new CustomEvent('eco-theme-change'));
      });
      document.getElementById('eco-lang').addEventListener('click', function () {
        lang = lang === 'it' ? 'en' : 'it';
        try { localStorage.setItem('eco-lang', lang); } catch (e) {}
        location.reload();
      });
    }
    if (!document.querySelector('.site-footer')) {
      var footer = document.createElement('footer');
      footer.className = 'site-footer';
      footer.innerHTML = '<span data-i18n="footer">' + esc(t('footer')) + '</span>';
      document.body.appendChild(footer);
    }
    applyI18n();
  }

  function requireAuth(el) {
    if (isLogged()) return true;
    if (el) el.innerHTML = '<p class="msg warn">' + esc(t('loginRequired')) +
      ' <a href="/login.html">' + esc(t('login')) + '</a></p>';
    return false;
  }

  document.addEventListener('DOMContentLoaded', function () {
    injectChrome();
    if ('serviceWorker' in navigator &&
        (location.protocol === 'https:' || location.hostname === 'localhost')) {
      navigator.serviceWorker.register('/sw.js').catch(function () {});
    }
  });

  window.Eco = { api: apiFetch, esc: esc, t: t, lang: function () { return lang; },
    fmtNum: fmtNum, fmtDate: fmtDate, listOf: listOf, msg: msg, skeleton: skeleton,
    unskeleton: unskeleton, isLogged: isLogged, logout: logout, storeTokens: storeTokens,
    clearTokens: clearTokens, requireAuth: requireAuth, API: API };
})();
