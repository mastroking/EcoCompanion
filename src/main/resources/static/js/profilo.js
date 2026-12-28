/* Profilo (42): saldo/livello/streak (23/24), scadenza punti (34),
   storico paginato (52), riscatti (36), badge (81), inviti (90),
   feed opt-in (84), condivisione (85). */
(function () {
  'use strict';
  var box = document.getElementById('profilo-box');
  if (!Eco.requireAuth(box)) return;
  var page = 0, size = 10;

  Eco.skeleton(box, 3);
  Eco.api('/punti/saldo').then(function (d) {
    Eco.unskeleton(box);
    box.className = 'grid';
    var scadenza = '';
    if (d.puntiInScadenza) scadenza = '<div class="card"><div class="muted">Punti in scadenza</div>' +
      '<div class="stat">' + Eco.fmtNum(d.puntiInScadenza) + '</div><p class="small">' +
      (d.scadenzaPunti ? 'Scadono il ' + Eco.esc(String(d.scadenzaPunti).slice(0, 10)) + '. ' : '') +
      'Usali in <a href="/premi.html">premi</a> prima che scadano (dopo 12 mesi).</p></div>';
    box.innerHTML =
      card('Utente', Eco.esc(d.username || '—')) +
      card('Saldo punti', Eco.fmtNum(d.punti)) +
      card('Livello', Eco.esc(d.livelloNome || d.livello || '—')) +
      card('Serie di giorni (streak)', Eco.fmtNum(d.streak || 0)) +
      card('Punti totali', Eco.fmtNum(d.puntiTotali != null ? d.puntiTotali : d.punti)) + scadenza;
  }).catch(function (e) { box.innerHTML = '<p class="msg error">' + Eco.esc(e.message) + '</p>'; });
  function card(t, v) {
    return '<div class="card"><div class="muted">' + Eco.esc(t) + '</div><div class="stat">' + v + '</div></div>';
  }

  Eco.api('/profilo').then(function (p) {
    if (!p || typeof p !== 'object') return;
    set('p-nome', p.nome); set('p-cognome', p.cognome); set('p-email', p.email);
    set('p-avatar', p.urlAvatar || p.avatar);
    document.getElementById('p-feed').checked = !!(p.feedOptIn || p.feedPubblico || p.mostraNelFeed);
    document.getElementById('p-notifiche').checked = p.notifiche !== false && !!p.notificheEmail;
  }).catch(function () { /* form resta compilabile */ });
  function set(id, v) { if (v != null) document.getElementById(id).value = v; }

  document.getElementById('profilo-form').addEventListener('submit', function (ev) {
    ev.preventDefault();
    var body = { nome: v('p-nome'), cognome: v('p-cognome'), email: v('p-email'),
      urlAvatar: v('p-avatar'), feedOptIn: document.getElementById('p-feed').checked,
      notificheEmail: document.getElementById('p-notifiche').checked };
    Eco.api('/profilo', { method: 'PUT', body: body })
      .then(function () { Eco.msg('Profilo aggiornato.', 'ok'); })
      .catch(function (e) { Eco.msg('Salvataggio non riuscito: ' + e.message, 'error'); });
  });
  function v(id) { return document.getElementById(id).value.trim(); }

  function caricaStorico() {
    var el = document.getElementById('storico');
    Eco.api('/punti/storico?page=' + page + '&size=' + size).then(function (d) {
      var rows = Eco.listOf(d);
      document.getElementById('storico-info').textContent = 'Pagina ' + (page + 1);
      document.getElementById('storico-prev').disabled = page === 0;
      document.getElementById('storico-next').disabled = rows.length < size;
      el.innerHTML = rows.length ? '<ul class="clean">' + rows.map(function (m) {
        return '<li><strong>' + (m.punti > 0 ? '+' : '') + Eco.fmtNum(m.punti) + ' punti</strong> — ' +
          Eco.esc(m.descrizione || m.causale || '') +
          ' <span class="muted small">' + Eco.fmtDate(m.timestamp || m.data) + '</span></li>';
      }).join('') + '</ul>'
        : '<p class="muted">Nessun movimento ancora: registra un rilevamento migliorato in Dashboard.</p>';
    }).catch(function (e) { el.innerHTML = '<p class="msg error">' + Eco.esc(e.message) + '</p>'; });
  }
  document.getElementById('storico-prev').addEventListener('click', function () { if (page > 0) { page--; caricaStorico(); } });
  document.getElementById('storico-next').addEventListener('click', function () { page++; caricaStorico(); });
  caricaStorico();

  Eco.api('/premi/miei-riscatti').then(function (d) {
    var rows = Eco.listOf(d), el = document.getElementById('riscatti');
    el.innerHTML = rows.length ? rows.map(function (r) {
      return '<article class="card"><h3>' + Eco.esc(r.premio) + '</h3><p>' +
        Eco.fmtNum(r.puntiSpesi) + ' punti — <span class="badge">' + Eco.esc(r.stato || 'in attesa') +
        '</span></p><p class="small muted">' + Eco.fmtDate(r.timestamp) + '</p>' +
        (r.codice ? '<p>Codice: <strong>' + Eco.esc(r.codice) + '</strong></p>' : '') +
        '<p><a href="/premi.html">Vedi il QR nella pagina Premi</a></p></article>';
    }).join('') : '<p class="muted">Nessun riscatto ancora. <a href="/premi.html">Scegli un premio</a></p>';
  }).catch(function (e) {
    document.getElementById('riscatti').innerHTML = '<p class="msg error">' + Eco.esc(e.message) + '</p>';
  });

  Eco.api('/gamification/badge').then(function (d) {
    var rows = Eco.listOf(d), el = document.getElementById('badge');
    el.innerHTML = rows.length ? rows.map(function (b) {
      var sbloccato = b.sbloccato || b.ottenuto || b.unlocked;
      return '<article class="card"><h3>' + Eco.esc(b.icona || '🏅') + ' ' + Eco.esc(b.nome || b.titolo) +
        '</h3><p>' + Eco.esc(b.descrizione || '') + '</p><span class="badge' +
        (sbloccato ? '' : ' locked') + '">' + (sbloccato ? 'Sbloccato' : 'Da sbloccare') + '</span></article>';
    }).join('') : '<p class="muted">Badge in arrivo.</p>';
  }).catch(function () { document.getElementById('badge').innerHTML = '<p class="muted">Badge non disponibili.</p>'; });

  Eco.api('/inviti/mio-codice').then(function (d) {
    var el = document.getElementById('inviti');
    var codice = d && (d.codiceInvito || d.codice);
    var link = (d && d.link) || (codice ? location.origin + '/Register.html?invito=' + encodeURIComponent(codice) : null);
    var lista = Eco.listOf(d && d.inviti ? d.inviti : d);
    el.innerHTML = (codice ? '<p>Il tuo codice invito: <strong>' + Eco.esc(codice) + '</strong></p>' : '') +
      (link ? '<p>Link da condividere: <a href="' + Eco.esc(link) + '">' + Eco.esc(link) + '</a> ' +
        '<button type="button" class="icon-btn" id="copia-invito">Copia</button></p>' : '') +
      '<p class="muted">Quando un amico si registra col tuo codice, guadagni punti.</p>' +
      (lista.length ? '<ul class="clean">' + lista.map(function (i) {
        return '<li>' + Eco.esc(i.username || i.email || i.nome || 'Invito') + ' — ' +
          Eco.esc(i.stato || '') + ' <span class="muted small">' + Eco.fmtDate(i.timestamp || i.data) + '</span></li>';
      }).join('') + '</ul>' : '');
    var btn = document.getElementById('copia-invito');
    if (btn) btn.addEventListener('click', function () { copia(link, 'Link di invito copiato.'); });
  }).catch(function () {
    document.getElementById('inviti').innerHTML = '<p class="muted">Inviti non disponibili al momento.</p>';
  });

  var testoCondivisione = '';
  Eco.api('/condivisione/testo').then(function (d) {
    testoCondivisione = typeof d === 'string' ? d : (d.testo || d.text || '');
    var url = (d && d.url) || location.origin;
    document.getElementById('condivisione-testo').textContent = testoCondivisione || '—';
    document.getElementById('condividi-wa').href =
      'https://wa.me/?text=' + encodeURIComponent(testoCondivisione + ' ' + url);
    document.getElementById('condividi-x').href =
      'https://twitter.com/intent/tweet?text=' + encodeURIComponent(testoCondivisione) +
      '&url=' + encodeURIComponent(url);
    document.getElementById('condividi-tg').href =
      'https://t.me/share/url?url=' + encodeURIComponent(url) +
      '&text=' + encodeURIComponent(testoCondivisione);
  }).catch(function () {
    document.getElementById('condivisione-testo').textContent = 'Condivisione non disponibile al momento.';
  });
  document.getElementById('condividi-copia').addEventListener('click', function () {
    copia(testoCondivisione, 'Testo copiato: incollalo dove vuoi.');
  });
  function copia(testo, okMsg) {
    if (navigator.clipboard) navigator.clipboard.writeText(testo)
      .then(function () { Eco.msg(okMsg, 'ok'); })
      .catch(function () { Eco.msg('Copia non riuscita: seleziona il testo a mano.', 'error'); });
    else Eco.msg('Copia non supportata da questo browser.', 'warn');
  }
})();
