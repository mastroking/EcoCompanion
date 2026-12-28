/* Dashboard (43): grafici punti/CO2/energia/rifiuti (26), obiettivi (25),
   confronto media (27), calcolatore (30), meteo-aria (29), import CSV (28). */
(function () {
  'use strict';
  var saldoBox = document.getElementById('saldo-box');
  if (!Eco.requireAuth(saldoBox)) return;

  function caricaSaldo() {
    Eco.api('/punti/saldo').then(function (d) {
      saldoBox.innerHTML =
        card('Saldo punti', Eco.fmtNum(d.punti)) +
        card('Livello', Eco.esc(d.livelloNome || d.livello || '—')) +
        card('Serie di giorni', Eco.fmtNum(d.streak || 0));
    }).catch(function (e) { saldoBox.innerHTML = '<p class="msg error">' + Eco.esc(e.message) + '</p>'; });
  }
  function card(t, v) {
    return '<div class="card"><div class="muted">' + Eco.esc(t) + '</div><div class="stat">' + v + '</div></div>';
  }

  function caricaGrafici() {
    Eco.api('/punti/andamento').then(function (d) {
      var rows = Eco.listOf(d);
      EcoCharts.draw(document.getElementById('chart-punti'),
        rows.map(function (r) { return String(r.data || r.timestamp || '').slice(5, 10); }),
        [{ label: 'Punti', data: rows.map(function (r) {
            return Number(r.punti != null ? r.punti : r.saldo) || 0; }) }], 'line');
    }).catch(function () {});
    Eco.api('/pollution').then(function (d) {
      var rows = Eco.listOf(d).slice().sort(function (a, b) {
        return new Date(a.timestamp) - new Date(b.timestamp);
      });
      EcoCharts.draw(document.getElementById('chart-pollution'),
        rows.map(function (r) { return String(r.timestamp || '').slice(5, 10); }),
        [{ label: 'CO₂ (kg)', data: rows.map(function (r) { return Number(r.co2Emissions) || 0; }) },
         { label: 'Energia (kWh)', data: rows.map(function (r) { return Number(r.energyConsumption) || 0; }) },
         { label: 'Rifiuti (kg)', data: rows.map(function (r) { return Number(r.wasteProduced) || 0; }) }],
        'line');
      var el = document.getElementById('rilevamenti');
      el.innerHTML = rows.length ?
        '<table><caption>Storico dei rilevamenti</caption><thead><tr><th scope="col">Data</th>' +
        '<th scope="col">CO₂ (kg)</th><th scope="col">Energia (kWh)</th><th scope="col">Rifiuti (kg)</th></tr></thead>' +
        '<tbody>' + rows.slice().reverse().map(function (r) {
          return '<tr><td>' + Eco.fmtDate(r.timestamp) + '</td><td>' + Eco.fmtNum(r.co2Emissions) +
            '</td><td>' + Eco.fmtNum(r.energyConsumption) + '</td><td>' + Eco.fmtNum(r.wasteProduced) + '</td></tr>';
        }).join('') + '</tbody></table>'
        : '<p class="muted">Nessun rilevamento: registralo col modulo qui sopra o importa un CSV.</p>';
    }).catch(function (e) {
      document.getElementById('rilevamenti').innerHTML = '<p class="msg error">' + Eco.esc(e.message) + '</p>';
    });
    Eco.api('/pollution/stats').then(function (s) {
      var el = document.getElementById('statistiche');
      if (!s || typeof s !== 'object') { el.hidden = true; return; }
      var righe = Object.keys(s).map(function (k) {
        return '<span class="badge">' + Eco.esc(k) + ': ' + Eco.esc(
          typeof s[k] === 'number' ? Eco.fmtNum(s[k]) : s[k]) + '</span>';
      }).join(' ');
      el.innerHTML = '<h3>Statistiche</h3><p>' + righe + '</p>';
    }).catch(function () { document.getElementById('statistiche').hidden = true; });
  }

  Eco.api('/punti/obiettivi').then(function (d) {
    var rows = Eco.listOf(d), el = document.getElementById('obiettivi');
    el.innerHTML = rows.length ? rows.map(function (o) {
      var perc = o.percentuale != null ? Number(o.percentuale)
        : (o.obiettivo ? Math.min(100, 100 * (Number(o.progresso) || 0) / Number(o.obiettivo)) : 0);
      return '<article class="card"><h3>' + Eco.esc(o.nome || o.titolo || 'Obiettivo') + '</h3>' +
        '<p>' + Eco.esc(o.descrizione || '') + '</p>' +
        '<div class="progress" role="progressbar" aria-valuenow="' + Math.round(perc) +
        '" aria-valuemin="0" aria-valuemax="100" aria-label="Progresso obiettivo">' +
        '<div style="width:' + Math.max(0, Math.min(100, perc)) + '%"></div></div>' +
        '<p class="small">' + Eco.fmtNum(o.progresso) + ' / ' + Eco.fmtNum(o.obiettivo) +
        ' (' + Math.round(perc) + '%)' + (o.periodo ? ' — ' + Eco.esc(o.periodo) : '') + '</p></article>';
    }).join('') : '<p class="muted">Nessun obiettivo attivo.</p>';
  }).catch(function () {
    document.getElementById('obiettivi').innerHTML = '<p class="muted">Obiettivi non disponibili.</p>';
  });

  Eco.api('/punti/confronto-media').then(function (d) {
    var el = document.getElementById('confronto');
    if (!d || typeof d !== 'object') { el.textContent = 'Confronto non disponibile.'; return; }
    var miei = d.mieiPunti != null ? d.mieiPunti : (d.puntiUtente != null ? d.puntiUtente : d.tuoi);
    var media = d.mediaPunti != null ? d.mediaPunti : (d.media != null ? d.media : d.mediaUtenti);
    el.innerHTML = '<p>I tuoi punti: <strong>' + Eco.fmtNum(miei) + '</strong> — media degli altri ' +
      'utenti (anonima): <strong>' + Eco.fmtNum(media) + '</strong>.</p>' +
      (miei != null && media != null
        ? '<p>' + (Number(miei) >= Number(media)
            ? 'Sei sopra la media: continua così!' : 'Sei sotto la media: un rilevamento migliorato ti fa salire.') + '</p>'
        : '');
  }).catch(function () {
    document.getElementById('confronto').textContent = 'Confronto non disponibile al momento.';
  });

  document.getElementById('calc-form').addEventListener('submit', function (ev) {
    ev.preventDefault();
    Eco.api('/calcolatore/impronta', { method: 'POST', body: {
      kmAuto: Number(document.getElementById('calc-km').value || 0),
      kwh: Number(document.getElementById('calc-kwh').value || 0),
      kgRifiuti: Number(document.getElementById('calc-rifiuti').value || 0) } }).then(function (d) {
      var co2 = typeof d === 'number' ? d : (d.kgCo2Totali != null ? d.kgCo2Totale : (d.co2Stimata != null ? d.co2Stimata
        : (d.co2 != null ? d.co2 : d.impronta)));
      var dettaglio = d && d.dettaglio ? ' ' + Eco.esc(
        typeof d.dettaglio === 'string' ? d.dettaglio : JSON.stringify(d.dettaglio)) : '';
      document.getElementById('calc-risultato').innerHTML =
        'Impronta stimata: <strong>' + Eco.fmtNum(co2) + ' kg di CO₂</strong>.' + dettaglio;
    }).catch(function (e) { Eco.msg('Calcolo non riuscito: ' + e.message, 'error'); });
  });

  function meteo(lat, lon) {
    Eco.api('/contesto/meteo-aria?lat=' + encodeURIComponent(lat) + '&lon=' + encodeURIComponent(lon))
      .then(function (d) {
        var el = document.getElementById('meteo-risultato');
        if (!d || typeof d !== 'object') { el.textContent = String(d || 'Dati non disponibili.'); return; }
        el.innerHTML = '<ul class="clean">' + Object.keys(d).map(function (k) {
          return '<li><strong>' + Eco.esc(k) + ':</strong> ' + Eco.esc(
            typeof d[k] === 'object' ? JSON.stringify(d[k]) : d[k]) + '</li>';
        }).join('') + '</ul>';
      })
      .catch(function (e) { Eco.msg('Meteo/aria non disponibile: ' + e.message, 'error'); });
  }
  document.getElementById('meteo-form').addEventListener('submit', function (ev) {
    ev.preventDefault();
    meteo(document.getElementById('lat').value, document.getElementById('lon').value);
  });
  document.getElementById('geo-btn').addEventListener('click', function () {
    if (!navigator.geolocation) return Eco.msg('Geolocalizzazione non supportata.', 'warn');
    navigator.geolocation.getCurrentPosition(function (pos) {
      document.getElementById('lat').value = pos.coords.latitude.toFixed(5);
      document.getElementById('lon').value = pos.coords.longitude.toFixed(5);
      meteo(pos.coords.latitude, pos.coords.longitude);
    }, function () { Eco.msg('Posizione non disponibile: inserisci latitudine e longitudine.', 'warn'); });
  });

  document.getElementById('csv-form').addEventListener('submit', function (ev) {
    ev.preventDefault();
    var file = document.getElementById('csv-file').files[0];
    if (!file) return Eco.msg('Scegli un file CSV.', 'error');
    var fd = new FormData(); fd.append('file', file);
    Eco.api('/pollution/import-csv', { method: 'POST', body: fd })
      .then(function (d) {
        Eco.msg('CSV importato' + (d && d.importati != null ? ': ' + d.importati + ' righe.' : '.'), 'ok');
        ev.target.reset(); caricaGrafici(); caricaSaldo();
      })
      .catch(function (e) { Eco.msg('Import non riuscito: ' + e.message, 'error'); });
  });

  document.addEventListener('eco-pollution-saved', function () { caricaGrafici(); caricaSaldo(); });
  document.addEventListener('eco-theme-change', caricaGrafici);
  caricaSaldo(); caricaGrafici();
})();
