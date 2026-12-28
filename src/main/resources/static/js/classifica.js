/* Classifica (44): podio, avatar o iniziali, posizione personale evidenziata. */
(function () {
  'use strict';
  var page = 0, size = 20, mioUsername = null;
  function avatar(c, small) {
    if (c.urlAvatar) return '<img class="avatar' + (small ? ' small' : '') + '" src="' +
      Eco.esc(c.urlAvatar) + '" alt="Avatar di ' + Eco.esc(c.username) + '">';
    var iniziali = String(c.username || '?').slice(0, 2).toUpperCase();
    return '<span class="avatar' + (small ? ' small' : '') + '" aria-hidden="true">' +
      Eco.esc(iniziali) + '</span>';
  }
  function carica() {
    var q = '/punti/classifica?page=' + page + '&size=' + size;
    Eco.api(q, { noAuth: !Eco.isLogged() }).then(function (d) {
      var rows = Eco.listOf(d);
      document.getElementById('pag-info').textContent = 'Pagina ' + (page + 1);
      document.getElementById('pag-prev').disabled = page === 0;
      document.getElementById('pag-next').disabled = rows.length < size;
      var podio = document.getElementById('podio');
      if (page === 0 && rows.length) {
        var ordine = [rows[1], rows[0], rows[2]].filter(Boolean);
        podio.innerHTML = ordine.map(function (c) {
          var pos = c.posizione || (rows.indexOf(c) + 1);
          return '<article class="card step p' + pos + '">' + avatar(c) +
            '<div class="pos" aria-label="Posizione ' + pos + '">' + pos + '°</div>' +
            '<strong>' + Eco.esc(c.username) + '</strong><br>' + Eco.fmtNum(c.punti) +
            ' punti<br><span class="muted">livello ' + Eco.esc(c.livello) + '</span></article>';
        }).join('');
      } else podio.innerHTML = '';
      var el = document.getElementById('classifica');
      el.innerHTML = rows.length ?
        '<table><caption>Classifica punti</caption><thead><tr><th scope="col">Posizione</th>' +
        '<th scope="col">Utente</th><th scope="col">Punti</th><th scope="col">Livello</th></tr></thead><tbody>' +
        rows.map(function (c, i) {
          var pos = c.posizione || (page * size + i + 1);
          var me = mioUsername && c.username === mioUsername;
          return '<tr' + (me ? ' class="me"' : '') + '><td>' + pos + '°</td><td>' + avatar(c, true) +
            Eco.esc(c.username) + (me ? ' <span class="badge">Tu</span>' : '') + '</td><td>' +
            Eco.fmtNum(c.punti) + '</td><td>' + Eco.esc(c.livello) + '</td></tr>';
        }).join('') + '</tbody></table>'
        : '<p class="muted">Classifica ancora vuota.</p>';
    }).catch(function (e) {
      document.getElementById('classifica').innerHTML = '<p class="msg error">' + Eco.esc(e.message) + '</p>';
    });
  }
  document.getElementById('pag-prev').addEventListener('click', function () { if (page > 0) { page--; carica(); } });
  document.getElementById('pag-next').addEventListener('click', function () { page++; carica(); });
  if (Eco.isLogged()) {
    Eco.api('/punti/saldo').then(function (d) { mioUsername = d.username; carica(); })
      .catch(function () { carica(); });
  } else carica();
})();
