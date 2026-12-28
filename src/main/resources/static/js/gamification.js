/* Gamification (81-90): badge, sfide, quiz, eventi, team, feed, mappa azioni. */
(function () {
  'use strict';
  function cards(id, path, render, vuoto) {
    var el = document.getElementById(id);
    Eco.skeleton(el, 2);
    Eco.api(path, { noAuth: !Eco.isLogged() }).then(function (d) {
      Eco.unskeleton(el);
      var rows = Eco.listOf(d);
      el.innerHTML = rows.length ? '' : '<p class="muted">' + vuoto + '</p>';
      rows.forEach(function (r) { el.appendChild(render(r)); });
    }).catch(function () { el.innerHTML = '<p class="muted">Sezione non disponibile al momento.</p>'; });
  }
  function article(html) {
    var a = document.createElement('article'); a.className = 'card'; a.innerHTML = html; return a;
  }

  cards('badge', '/gamification/badge', function (b) {
    var ok = b.sbloccato || b.ottenuto || b.unlocked;
    return article('<h3>' + Eco.esc(b.icona || '🏅') + ' ' + Eco.esc(b.nome || b.titolo) + '</h3><p>' +
      Eco.esc(b.descrizione || '') + '</p><span class="badge' + (ok ? '' : ' locked') + '">' +
      (ok ? 'Sbloccato' : 'Da sbloccare') + '</span>');
  }, 'Badge in arrivo.');

  cards('sfide', '/sfide', function (s) {
    var a = article('<h3>' + Eco.esc(s.titolo || s.nome) + '</h3><p>' + Eco.esc(s.descrizione || '') +
      '</p><p class="small muted">' +
      (s.partecipanti != null ? Eco.fmtNum(s.partecipanti) + ' partecipanti · ' : '') +
      (s.punti != null ? Eco.fmtNum(s.punti) + ' punti in palio' : '') +
      (s.scadenza || s.dataFine ? ' · fino al ' + Eco.esc(String(s.scadenza || s.dataFine).slice(0, 10)) : '') + '</p>');
    var btn = document.createElement('button');
    btn.className = 'btn secondary small';
    btn.textContent = s.partecipo || s.partecipante ? 'Stai partecipando' : 'Partecipa';
    btn.disabled = !!(s.partecipo || s.partecipante);
    btn.onclick = function () {
      if (!Eco.isLogged()) { location.href = '/login.html'; return; }
      Eco.api('/sfide/' + s.id + '/partecipa', { method: 'POST' })
        .then(function () { Eco.msg('Iscrizione alla sfida registrata. Buona fortuna!', 'ok');
          btn.textContent = 'Stai partecipando'; btn.disabled = true; })
        .catch(function (e) { Eco.msg('Iscrizione non riuscita: ' + e.message, 'error'); });
    };
    a.appendChild(btn);
    return a;
  }, 'Nessuna sfida attiva.');

  /* Quiz (87): una o piu' domande con opzioni */
  (function quiz() {
    var el = document.getElementById('quiz');
    Eco.api('/quiz/domanda', { noAuth: !Eco.isLogged() }).then(function (d) {
      var domande = Eco.listOf(d);
      if (!domande.length && d && d.domanda) domande = [d];
      if (!domande.length) { el.innerHTML = '<p class="muted">Nessun quiz disponibile oggi.</p>'; return; }
      el.innerHTML = '';
      domande.forEach(function (q, qi) {
        var form = document.createElement('form');
        var opzioni = q.opzioni || q.risposte || [];
        form.innerHTML = '<fieldset><legend><strong>' + Eco.esc(q.domanda || q.testo) + '</strong></legend>' +
          opzioni.map(function (o, i) {
            var testo = typeof o === 'string' ? o : (o.testo || o.label);
            var valore = i;
            return '<div class="field check"><input type="radio" name="quiz-' + qi +
              '" id="quiz-' + qi + '-' + i + '" value="' + Eco.esc(valore) + '" required>' +
              '<label for="quiz-' + qi + '-' + i + '">' + Eco.esc(testo) + '</label></div>';
          }).join('') +
          '<button class="btn small" type="submit">Rispondi</button> ' +
          '<span class="quiz-esito" aria-live="polite"></span></fieldset>';
        form.addEventListener('submit', function (ev) {
          ev.preventDefault();
          if (!Eco.isLogged()) { location.href = '/login.html'; return; }
          var scelta = form.querySelector('input[type=radio]:checked');
          if (!scelta) return;
          Eco.api('/quiz/rispondi', { method: 'POST',
            body: { domandaId: q.id, indiceRisposta: Number(scelta.value) } })
            .then(function (r) {
              var giusta = r && (r.corretta || r.giusta || r.esatta);
              var punti = r && (r.puntiGuadagnati != null ? r.puntiGuadagnati : r.punti);
              form.querySelector('.quiz-esito').textContent = giusta
                ? 'Risposta giusta!' + (punti ? ' +' + punti + ' punti.' : '')
                : 'Risposta sbagliata.' + (r && r.spiegazione ? ' ' + r.spiegazione : '');
              Eco.msg(giusta ? 'Quiz: risposta giusta!' : 'Quiz: risposta sbagliata, riprova domani.',
                giusta ? 'ok' : 'warn');
            })
            .catch(function (e) { Eco.msg('Risposta non registrata: ' + e.message, 'error'); });
        });
        el.appendChild(form);
      });
    }).catch(function () { el.innerHTML = '<p class="muted">Quiz non disponibile al momento.</p>'; });
  })();

  cards('eventi', '/eventi', function (e) {
    return article('<h3>' + Eco.esc(e.nome || e.titolo) + '</h3><p>' + Eco.esc(e.descrizione || '') +
      '</p><p class="small muted">' +
      (e.dataInizio ? 'Dal ' + Eco.esc(String(e.dataInizio).slice(0, 10)) : '') +
      (e.dataFine ? ' al ' + Eco.esc(String(e.dataFine).slice(0, 10)) : '') + '</p>' +
      (e.moltiplicatore ? '<span class="badge warn">Punti ×' + Eco.esc(e.moltiplicatore) + '</span>' : ''));
  }, 'Nessun evento in programma.');

  Eco.api('/team/classifica', { noAuth: !Eco.isLogged() }).then(function (d) {
    var rows = Eco.listOf(d), el = document.getElementById('team');
    el.innerHTML = rows.length ?
      '<table><caption>Classifica dei team</caption><thead><tr><th scope="col">Posizione</th>' +
      '<th scope="col">Team</th><th scope="col">Punti</th><th scope="col">Membri</th></tr></thead><tbody>' +
      rows.map(function (r, i) {
        return '<tr><td>' + (r.posizione || i + 1) + '°</td><td>' +
          Eco.esc(r.team || r.nome || r.nomeTeam) + '</td><td>' + Eco.fmtNum(r.punti) +
          '</td><td>' + Eco.fmtNum(r.membri != null ? r.membri : '—') + '</td></tr>';
      }).join('') + '</tbody></table>'
      : '<p class="muted">Nessun team ancora.</p>';
  }).catch(function () {
    document.getElementById('team').innerHTML = '<p class="muted">Classifica team non disponibile.</p>';
  });

  Eco.api('/feed', { noAuth: !Eco.isLogged() }).then(function (d) {
    var rows = Eco.listOf(d), el = document.getElementById('feed');
    el.innerHTML = rows.length ? '<ul class="clean">' + rows.map(function (f) {
      return '<li><strong>' + Eco.esc(f.username || 'Utente') + '</strong> ' +
        Eco.esc(f.testo || f.descrizione || f.azione || '') +
        ' <span class="muted small">' + Eco.fmtDate(f.timestamp || f.data) + '</span></li>';
    }).join('') + '</ul>' : '<p class="muted">Il feed è ancora vuoto.</p>';
  }).catch(function () {
    document.getElementById('feed').innerHTML = '<p class="muted">Feed non disponibile al momento.</p>';
  });

  cards('mappa', '/mappa/azioni', function (a) {
    var lat = a.lat != null ? a.lat : a.latitudine, lon = a.lon != null ? a.lon : a.longitudine;
    var link = lat != null && lon != null
      ? 'https://www.openstreetmap.org/?mlat=' + encodeURIComponent(lat) +
        '&mlon=' + encodeURIComponent(lon) + '#map=15/' + encodeURIComponent(lat) + '/' + encodeURIComponent(lon)
      : 'https://www.openstreetmap.org/search?query=' + encodeURIComponent(a.indirizzo || a.nome || '');
    return article('<h3>📍 ' + Eco.esc(a.titolo || a.nome) + '</h3><p>' + Eco.esc(a.descrizione || '') +
      '</p>' + (a.indirizzo ? '<p class="small muted">' + Eco.esc(a.indirizzo) + '</p>' : '') +
      '<a class="btn secondary small" href="' + Eco.esc(link) +
      '" target="_blank" rel="noopener">Vedi su OpenStreetMap</a>');
  }, 'Nessuna azione verde segnalata nella tua zona.');
})();
