/* Premi: filtri categoria/partner (31/35), stock (32), carrello (40),
   donazione (39), riscatti con QR (33/36), edizioni a tempo (38). */
(function () {
  'use strict';
  var saldo = null, page = 0, size = 12, cart = [], lastCount = 0;
  var box = document.getElementById('premi');

  function imgFor(p) {
    if (p.urlImmagine) return p.urlImmagine;
    var n = ((p.categoria || '') + ' ' + (p.nome || '')).toLowerCase();
    if (/borraccia|acqua/.test(n)) return '/images/premio-borraccia.svg';
    if (/buono|sconto|voucher/.test(n)) return '/images/premio-buono.svg';
    if (/pianta|albero|verde/.test(n)) return '/images/premio-pianta.svg';
    if (/trasporto|bus|treno|bici/.test(n)) return '/images/premio-trasporto.svg';
    return '/images/premio-kit.svg';
  }
  function caricaSaldo() {
    var el = document.getElementById('saldo');
    if (!Eco.isLogged()) {
      el.innerHTML = 'Per riscattare i premi devi prima <a href="/login.html">accedere</a>.';
      return Promise.resolve();
    }
    return Eco.api('/punti/saldo').then(function (d) {
      saldo = Number(d.punti) || 0;
      el.innerHTML = 'Saldo punti: <strong>' + Eco.fmtNum(saldo) + '</strong> — livello ' +
        Eco.esc(d.livelloNome || d.livello || '—') +
        (d.streak ? ' — serie di ' + Eco.fmtNum(d.streak) + ' giorni' : '');
    }).catch(function (e) { el.textContent = e.message; });
  }
  function caricaPremi() {
    Eco.skeleton(box, 3);
    var q = new URLSearchParams({ page: page, size: size });
    var cat = document.getElementById('filtro-categoria').value;
    var par = document.getElementById('filtro-partner').value;
    if (cat) q.set('categoria', cat);
    if (par) q.set('partner', par);
    return Eco.api('/premi?' + q, { noAuth: !Eco.isLogged() }).then(function (d) {
      Eco.unskeleton(box);
      var rows = Eco.listOf(d);
      var cerca = document.getElementById('cerca').value.trim().toLowerCase();
      if (cerca) rows = rows.filter(function (p) {
        return (p.nome || '').toLowerCase().indexOf(cerca) >= 0;
      });
      lastCount = rows.length;
      document.getElementById('pag-info').textContent = 'Pagina ' + (page + 1);
      document.getElementById('pag-prev').disabled = page === 0;
      document.getElementById('pag-next').disabled = lastCount < size;
      box.innerHTML = rows.length ? '' : '<p class="muted">Nessun premio con questi filtri.</p>';
      rows.forEach(function (p) { box.appendChild(cardPremio(p)); });
    }).catch(function (e) { box.innerHTML = '<p class="msg error">' + Eco.esc(e.message) + '</p>'; });
  }
  function cardPremio(p) {
    var art = document.createElement('article'); art.className = 'card';
    var esaurito = Number(p.disponibilita) <= 0;
    var scadenza = p.validoA ? '<span class="badge warn">A tempo limitato: fino al ' +
      Eco.esc(String(p.validoA).slice(0, 10)) + '</span>' : '';
    art.innerHTML =
      '<img class="prize-img" src="' + Eco.esc(imgFor(p)) + '" alt="Immagine del premio ' + Eco.esc(p.nome) + '">' +
      '<h3>' + Eco.esc(p.nome) + '</h3><p>' + Eco.esc(p.descrizione || '') + '</p>' +
      '<p>' + (p.categoria ? '<span class="badge">' + Eco.esc(p.categoria) + '</span>' : '') +
      (p.partner ? '<span class="badge">' + Eco.esc(p.partner) + '</span>' : '') + scadenza + '</p>' +
      '<p><strong>' + Eco.fmtNum(p.costoPunti) + '</strong> punti — ' +
      (esaurito ? '<strong>Esaurito</strong>' : 'disponibili: ' + Eco.fmtNum(p.disponibilita)) + '</p>';
    var btn = document.createElement('button'); btn.className = 'btn small';
    var btnCart = document.createElement('button'); btnCart.className = 'btn secondary small';
    btnCart.textContent = 'Aggiungi al carrello';
    if (!Eco.isLogged()) {
      btn.textContent = 'Accedi per riscattare';
      btn.onclick = function () { location.href = '/login.html'; };
      btnCart.disabled = true;
    } else if (esaurito) {
      btn.textContent = 'Esaurito'; btn.disabled = true; btnCart.disabled = true;
    } else if (saldo !== null && saldo < p.costoPunti) {
      btn.textContent = 'Punti insufficienti'; btn.disabled = true;
      btnCart.onclick = function () { aggiungiCart(p); };
    } else {
      btn.textContent = 'Riscatta ora';
      btn.onclick = function () { riscatta(p.id); };
      btnCart.onclick = function () { aggiungiCart(p); };
    }
    var row = document.createElement('p');
    row.appendChild(btn); row.appendChild(document.createTextNode(' ')); row.appendChild(btnCart);
    art.appendChild(row);
    return art;
  }
  function riscatta(id) {
    Eco.api('/premi/' + id + '/riscatta', { method: 'POST' })
      .then(function (d) {
        Eco.msg('Premio riscattato: ' + (d.premio || '') + ' (' + (d.puntiSpesi || '') +
          ' punti). Codice: ' + (d.codice || 'vedi I miei riscatti'), 'ok');
        aggiorna();
      })
      .catch(function (e) { Eco.msg('Riscatto non riuscito: ' + e.message, 'error'); });
  }
  function aggiungiCart(p) {
    if (cart.some(function (c) { return c.id === p.id; }))
      return Eco.msg('Questo premio è già nel carrello.', 'warn');
    cart.push(p); renderCart();
    Eco.msg('"' + p.nome + '" aggiunto al carrello.', 'ok');
  }
  function renderCart() {
    var ul = document.getElementById('carrello');
    ul.innerHTML = '';
    cart.forEach(function (p, i) {
      var li = document.createElement('li');
      li.innerHTML = Eco.esc(p.nome) + ' — <strong>' + Eco.fmtNum(p.costoPunti) + '</strong> punti ';
      var rm = document.createElement('button');
      rm.className = 'icon-btn'; rm.textContent = 'Rimuovi';
      rm.setAttribute('aria-label', 'Rimuovi ' + p.nome + ' dal carrello');
      rm.onclick = function () { cart.splice(i, 1); renderCart(); };
      li.appendChild(rm); ul.appendChild(li);
    });
    var totale = cart.reduce(function (s, p) { return s + (Number(p.costoPunti) || 0); }, 0);
    document.getElementById('carrello-totale').textContent = cart.length
      ? 'Totale: ' + totale + ' punti' + (saldo !== null && saldo < totale
          ? ' — punti insufficienti (saldo ' + saldo + ').' : '.')
      : 'Il carrello è vuoto.';
    document.getElementById('carrello-riscatta').disabled =
      !cart.length || (saldo !== null && saldo < totale);
  }
  document.getElementById('carrello-riscatta').addEventListener('click', function () {
    Eco.api('/premi/carrello', { method: 'POST',
      body: { premioIds: cart.map(function (p) { return p.id; }) } })
      .then(function () {
        Eco.msg('Carrello riscattato: trovi codici e QR in "I miei riscatti".', 'ok');
        cart = []; renderCart(); aggiorna();
      })
      .catch(function (e) { Eco.msg('Riscatto del carrello non riuscito: ' + e.message, 'error'); });
  });
  document.getElementById('dona-form').addEventListener('submit', function (ev) {
    ev.preventDefault();
    if (!Eco.isLogged()) return Eco.msg('Accedi per donare i tuoi punti.', 'error');
    var punti = Number(document.getElementById('dona-punti').value);
    var causa = document.getElementById('dona-causa').value;
    if (!punti || punti < 1) return Eco.msg('Indica quanti punti vuoi donare.', 'error');
    Eco.api('/premi/dona', { method: 'POST', body: { punti: punti, causaId: Number(causa) } })
      .then(function () {
        Eco.msg('Grazie! Hai donato ' + punti + ' punti a: ' + causa + '.', 'ok');
        ev.target.reset(); aggiorna();
      })
      .catch(function (e) { Eco.msg('Donazione non riuscita: ' + e.message, 'error'); });
  });

  function caricaRiscatti() {
    var el = document.getElementById('miei-riscatti');
    if (!Eco.isLogged()) { el.innerHTML = '<p class="muted">Accedi per vedere i tuoi riscatti.</p>'; return; }
    Eco.skeleton(el, 2);
    Eco.api('/premi/miei-riscatti').then(function (d) {
      Eco.unskeleton(el);
      var rows = Eco.listOf(d);
      el.innerHTML = rows.length ? '' : '<p class="muted">Nessun riscatto ancora.</p>';
      rows.forEach(function (r) {
        var art = document.createElement('article'); art.className = 'card';
        art.innerHTML = '<h3>' + Eco.esc(r.premio) + '</h3>' +
          '<p>' + Eco.fmtNum(r.puntiSpesi) + ' punti — stato: <span class="badge">' +
          Eco.esc(r.stato || 'in attesa') + '</span></p>' +
          '<p class="small muted">' + Eco.fmtDate(r.timestamp) + '</p>' +
          (r.codice ? '<p>Codice: <strong>' + Eco.esc(r.codice) + '</strong></p>' : '') +
          '<div class="qr-box"></div>';
        el.appendChild(art);
        var id = r.riscattoId != null ? r.riscattoId : r.id;
        if (id != null) caricaQr(art.querySelector('.qr-box'), id, r.premio);
      });
    }).catch(function (e) { el.innerHTML = '<p class="msg error">' + Eco.esc(e.message) + '</p>'; });
  }
  /* Il QR richiede il Bearer: si scarica come blob, non con <img src> diretto */
  function caricaQr(boxEl, id, nome) {
    fetch(Eco.API + '/premi/riscatti/' + id + '/qr.svg', {
      headers: { 'Authorization': 'Bearer ' + (localStorage.getItem('token') || '') }
    }).then(function (r) { if (!r.ok) throw new Error('qr'); return r.blob(); })
      .then(function (b) {
        var img = document.createElement('img');
        img.className = 'qr'; img.src = URL.createObjectURL(b);
        img.alt = 'Codice QR per ritirare il premio ' + (nome || '');
        boxEl.appendChild(img);
      }).catch(function () { /* il codice testuale resta disponibile */ });
  }
  function caricaPartnerEFiltri() {
    Eco.api('/premi/partner', { noAuth: !Eco.isLogged() }).then(function (d) {
      var rows = Eco.listOf(d);
      var sel = document.getElementById('filtro-partner');
      var nomi = rows.map(function (p) { return typeof p === 'string' ? p : p.nome; }).filter(Boolean);
      nomi.forEach(function (n) {
        var o = document.createElement('option'); o.value = n; o.textContent = n; sel.appendChild(o);
      });
      document.getElementById('partner').innerHTML = rows.length ? rows.map(function (p) {
        var nome = typeof p === 'string' ? p : p.nome;
        return '<article class="card"><h3>' + Eco.esc(nome) + '</h3><p>' +
          Eco.esc((p && p.descrizione) || '') + '</p>' +
          '<a class="btn secondary small" href="/partner.html?partner=' +
          encodeURIComponent(nome) + '">Premi di ' + Eco.esc(nome) + '</a></article>';
      }).join('') : '<p class="muted">Partner in arrivo.</p>';
    }).catch(function () {
      document.getElementById('partner').innerHTML = '<p class="muted">Partner non disponibili.</p>';
    });
    Eco.api('/premi?page=0&size=100', { noAuth: !Eco.isLogged() }).then(function (d) {
      var cats = Array.from(new Set(Eco.listOf(d).map(function (p) { return p.categoria; }).filter(Boolean)));
      var sel = document.getElementById('filtro-categoria');
      cats.forEach(function (c) {
        var o = document.createElement('option'); o.value = c; o.textContent = c; sel.appendChild(o);
      });
    }).catch(function () {});
  }
  ['filtro-categoria','filtro-partner'].forEach(function (id) {
    document.getElementById(id).addEventListener('change', function () { page = 0; caricaPremi(); });
  });
  document.getElementById('cerca').addEventListener('input', function () { caricaPremi(); });
  document.getElementById('pag-prev').addEventListener('click', function () { if (page > 0) { page--; caricaPremi(); } });
  document.getElementById('pag-next').addEventListener('click', function () { page++; caricaPremi(); });

  function aggiorna() { return caricaSaldo().then(function () { renderCart(); caricaPremi(); caricaRiscatti(); }); }
  caricaPartnerEFiltri();
  aggiorna();

  Eco.api('/premi/cause', { noAuth: true }).then(function (d) {
    var sel = document.getElementById('dona-causa');
    var rows = Eco.listOf(d);
    if (sel && rows.length) {
      sel.innerHTML = rows.map(function (c) {
        return '<option value="' + Eco.esc(c.id) + '">' + Eco.esc(c.nome) + '</option>';
      }).join('');
    }
  }).catch(function () {});
})();