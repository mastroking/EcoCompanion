/* Home: saldo, mini-grafico andamento (43), premi in evidenza, top classifica. */
(function () {
  'use strict';
  var saldoBox = document.getElementById('saldo-box');
  if (!Eco.isLogged()) {
    saldoBox.innerHTML = '<div class="card"><p>Accedi per vedere saldo, livello e serie di giorni.</p>' +
      '<a class="btn" href="/login.html">Accedi</a></div>';
    document.getElementById('chart-nota').textContent = 'Accedi per vedere l\'andamento dei tuoi punti.';
  } else {
    Eco.skeleton(saldoBox, 3);
    Eco.api('/punti/saldo').then(function (d) {
      Eco.unskeleton(saldoBox);
      saldoBox.innerHTML =
        card('Saldo punti', Eco.fmtNum(d.punti)) +
        card('Livello', Eco.esc(d.livelloNome || d.livello || '—')) +
        card('Serie di giorni (streak)', Eco.fmtNum(d.streak || 0)) +
        card('Punti totali guadagnati', Eco.fmtNum(d.puntiTotali != null ? d.puntiTotali : d.punti));
    }).catch(function (e) { saldoBox.innerHTML = '<p class="msg error">' + Eco.esc(e.message) + '</p>'; });

    Eco.api('/punti/andamento').then(function (d) {
      var rows = Eco.listOf(d);
      var labels = rows.map(function (r) { return String(r.data || r.timestamp || '').slice(0, 10); });
      var vals = rows.map(function (r) { return Number(r.punti != null ? r.punti : r.saldo) || 0; });
      EcoCharts.draw(document.getElementById('chart-punti'), labels,
        [{ label: 'Punti', data: vals }], 'line');
      if (!rows.length) document.getElementById('chart-nota').textContent =
        'Ancora nessun movimento: registra un rilevamento migliorato in Dashboard.';
    }).catch(function () {
      document.getElementById('chart-nota').textContent = 'Andamento non disponibile al momento.';
    });
  }
  function card(titolo, valore) {
    return '<div class="card"><div class="muted">' + Eco.esc(titolo) +
      '</div><div class="stat">' + valore + '</div></div>';
  }

  var premiBox = document.getElementById('premi-evidenza');
  Eco.skeleton(premiBox, 3);
  Eco.api('/premi?page=0&size=3', { noAuth: !Eco.isLogged() }).then(function (d) {
    Eco.unskeleton(premiBox);
    var rows = Eco.listOf(d);
    premiBox.innerHTML = rows.length ? rows.map(function (p) {
      return '<article class="card">' +
        '<img class="prize-img" src="' + Eco.esc(p.urlImmagine || '/images/premio-kit.svg') +
        '" alt="Immagine del premio ' + Eco.esc(p.nome) + '">' +
        '<h3>' + Eco.esc(p.nome) + '</h3><p>' + Eco.esc(p.descrizione || '') + '</p>' +
        '<p><strong>' + Eco.fmtNum(p.costoPunti) + '</strong> punti</p>' +
        '<a class="btn secondary small" href="/premi.html">Vai ai premi</a></article>';
    }).join('') : '<p class="muted">Catalogo premi in arrivo.</p>';
  }).catch(function () { premiBox.innerHTML = '<p class="muted">Premi non disponibili al momento.</p>'; });

  var top = document.getElementById('top-classifica');
  Eco.api('/punti/classifica?page=0&size=5', { noAuth: !Eco.isLogged() }).then(function (d) {
    var rows = Eco.listOf(d);
    top.innerHTML = rows.length ? '<ol>' + rows.map(function (c) {
      return '<li><strong>' + Eco.esc(c.username) + '</strong> — ' + Eco.fmtNum(c.punti) +
        ' punti (livello ' + Eco.esc(c.livello) + ')</li>';
    }).join('') + '</ol>' : '<p class="muted">Classifica ancora vuota.</p>';
  }).catch(function () { top.innerHTML = '<p class="muted">Classifica non disponibile al momento.</p>'; });
})();
