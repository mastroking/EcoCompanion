/* Pagina partner (35): elenco partner e loro premi, filtro da ?partner=. */
(function () {
  'use strict';
  var params = new URLSearchParams(location.search);
  var sel = document.getElementById('filtro-partner');
  function caricaPremi() {
    var el = document.getElementById('premi');
    Eco.skeleton(el, 3);
    var q = new URLSearchParams({ page: 0, size: 24 });
    if (sel.value) q.set('partner', sel.value);
    Eco.api('/premi?' + q, { noAuth: !Eco.isLogged() }).then(function (d) {
      Eco.unskeleton(el);
      var rows = Eco.listOf(d);
      el.innerHTML = rows.length ? rows.map(function (p) {
        return '<article class="card"><img class="prize-img" src="' +
          Eco.esc(p.urlImmagine || '/images/premio-kit.svg') + '" alt="Immagine del premio ' +
          Eco.esc(p.nome) + '"><h3>' + Eco.esc(p.nome) + '</h3><p>' + Eco.esc(p.descrizione || '') +
          '</p><p><span class="badge">' + Eco.esc(p.partner || '') + '</span> <strong>' +
          Eco.fmtNum(p.costoPunti) + '</strong> punti</p>' +
          '<a class="btn secondary small" href="/premi.html">Riscatta dai Premi</a></article>';
      }).join('') : '<p class="muted">Nessun premio per questo partner.</p>';
    }).catch(function (e) { el.innerHTML = '<p class="msg error">' + Eco.esc(e.message) + '</p>'; });
  }
  Eco.api('/premi/partner', { noAuth: !Eco.isLogged() }).then(function (d) {
    var rows = Eco.listOf(d), el = document.getElementById('partner');
    el.innerHTML = rows.length ? rows.map(function (p) {
      var nome = typeof p === 'string' ? p : p.nome;
      return '<article class="card"><h3>' + Eco.esc(nome) + '</h3><p>' +
        Eco.esc((p && p.descrizione) || '') + '</p>' +
        ((p && p.sitoWeb) ? '<p><a href="' + Eco.esc(p.sitoWeb) +
          '" target="_blank" rel="noopener">Sito del partner</a></p>' : '') +
        '<button type="button" class="btn secondary small" data-partner="' + Eco.esc(nome) +
        '">Vedi i suoi premi</button></article>';
    }).join('') : '<p class="muted">Partner in arrivo.</p>';
    rows.forEach(function (p) {
      var nome = typeof p === 'string' ? p : p.nome;
      if (!nome) return;
      var o = document.createElement('option'); o.value = nome; o.textContent = nome;
      sel.appendChild(o);
    });
    if (params.get('partner')) sel.value = params.get('partner');
    el.querySelectorAll('[data-partner]').forEach(function (b) {
      b.addEventListener('click', function () {
        sel.value = b.getAttribute('data-partner'); caricaPremi();
        document.getElementById('premi-partner-titolo').scrollIntoView();
      });
    });
    caricaPremi();
  }).catch(function () {
    document.getElementById('partner').innerHTML = '<p class="muted">Partner non disponibili.</p>';
    caricaPremi();
  });
  sel.addEventListener('change', caricaPremi);
})();
