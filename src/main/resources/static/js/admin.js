/* Pannello admin (17): CRUD premi, gestione stato riscatti (36). */
(function () {
  'use strict';
  if (!Eco.isLogged()) {
    document.getElementById('admin-premi').innerHTML =
      '<p class="msg warn">Accedi con un account amministratore. <a href="/login.html">Accedi</a></p>';
    return;
  }
  function v(id) { return document.getElementById(id).value.trim(); }
  function set(id, val) { document.getElementById(id).value = val == null ? '' : val; }

  function caricaPremi() {
    var el = document.getElementById('admin-premi');
    Eco.api('/admin/premi').then(function (d) {
      var rows = Eco.listOf(d);
      el.innerHTML = rows.length ?
        '<table><caption>Catalogo premi</caption><thead><tr><th scope="col">Nome</th>' +
        '<th scope="col">Punti</th><th scope="col">Stock</th><th scope="col">Categoria</th>' +
        '<th scope="col">Partner</th><th scope="col">Azioni</th></tr></thead><tbody></tbody></table>'
        : '<p class="muted">Nessun premio in catalogo.</p>';
      var tbody = el.querySelector('tbody');
      rows.forEach(function (p) {
        var tr = document.createElement('tr');
        tr.innerHTML = '<td>' + Eco.esc(p.nome) + '</td><td>' + Eco.fmtNum(p.costoPunti) +
          '</td><td>' + Eco.fmtNum(p.disponibilita) + '</td><td>' + Eco.esc(p.categoria || '') +
          '</td><td>' + Eco.esc(p.partner || '') + '</td><td></td>';
        var td = tr.lastChild;
        var edit = document.createElement('button');
        edit.className = 'icon-btn'; edit.textContent = 'Modifica';
        edit.onclick = function () { compila(p); };
        var del = document.createElement('button');
        del.className = 'icon-btn'; del.textContent = 'Elimina';
        del.onclick = function () {
          if (!confirm('Eliminare il premio "' + p.nome + '"?')) return;
          Eco.api('/admin/premi/' + p.id, { method: 'DELETE' })
            .then(function () { Eco.msg('Premio eliminato.', 'ok'); caricaPremi(); })
            .catch(function (e) { Eco.msg('Eliminazione non riuscita: ' + e.message, 'error'); });
        };
        td.appendChild(edit); td.appendChild(document.createTextNode(' ')); td.appendChild(del);
        tbody.appendChild(tr);
      });
    }).catch(function (e) { el.innerHTML = '<p class="msg error">' + Eco.esc(e.message) + '</p>'; });
  }
  function compila(p) {
    set('f-id', p.id); set('f-nome', p.nome); set('f-costo', p.costoPunti);
    set('f-disponibilita', p.disponibilita); set('f-categoria', p.categoria);
    set('f-partner', p.partner); set('f-immagine', p.urlImmagine);
    set('f-valido', p.validoA ? String(p.validoA).slice(0, 10) : '');
    set('f-descrizione', p.descrizione);
    document.getElementById('form-titolo').textContent = 'Modifica premio: ' + p.nome;
    document.getElementById('f-submit').textContent = 'Salva le modifiche';
    document.getElementById('f-annulla').hidden = false;
    document.getElementById('f-nome').focus();
  }
  function resetForm() {
    document.getElementById('premio-form').reset(); set('f-id', '');
    document.getElementById('form-titolo').textContent = 'Nuovo premio';
    document.getElementById('f-submit').textContent = 'Crea il premio';
    document.getElementById('f-annulla').hidden = true;
  }
  document.getElementById('f-annulla').addEventListener('click', resetForm);
  document.getElementById('premio-form').addEventListener('submit', function (ev) {
    ev.preventDefault();
    var id = v('f-id');
    var body = { nome: v('f-nome'), descrizione: v('f-descrizione'),
      costoPunti: Number(v('f-costo')), disponibilita: Number(v('f-disponibilita')),
      categoria: v('f-categoria') || null, partner: v('f-partner') || null,
      urlImmagine: v('f-immagine') || null, validoA: v('f-valido') || null };
    Eco.api(id ? '/admin/premi/' + id : '/admin/premi',
      { method: id ? 'PUT' : 'POST', body: body })
      .then(function () {
        Eco.msg(id ? 'Premio aggiornato.' : 'Premio creato.', 'ok');
        resetForm(); caricaPremi();
      })
      .catch(function (e) { Eco.msg('Salvataggio non riuscito: ' + e.message, 'error'); });
  });

  function caricaRiscatti() {
    var el = document.getElementById('admin-riscatti');
    Eco.api('/admin/riscatti').then(function (d) {
      var rows = Eco.listOf(d);
      el.innerHTML = rows.length ?
        '<table><caption>Riscatti</caption><thead><tr><th scope="col">Premio</th>' +
        '<th scope="col">Utente</th><th scope="col">Punti</th><th scope="col">Codice</th>' +
        '<th scope="col">Data</th><th scope="col">Stato</th></tr></thead><tbody></tbody></table>'
        : '<p class="muted">Nessun riscatto.</p>';
      var tbody = el.querySelector('tbody');
      rows.forEach(function (r) {
        var tr = document.createElement('tr');
        tr.innerHTML = '<td>' + Eco.esc(r.premio) + '</td><td>' + Eco.esc(r.username || '') +
          '</td><td>' + Eco.fmtNum(r.puntiSpesi) + '</td><td>' + Eco.esc(r.codice || '') +
          '</td><td>' + Eco.fmtDate(r.timestamp) + '</td><td></td>';
        var sel = document.createElement('select');
        sel.setAttribute('aria-label', 'Stato del riscatto ' + (r.codice || r.premio));
        ['IN_ATTESA','CONSEGNATO','SCADUTO','ANNULLATO'].forEach(function (s) {
          var o = document.createElement('option'); o.value = s;
          o.textContent = s.replace('_', ' ').toLowerCase();
          if (String(r.stato || '').toUpperCase().replace(' ', '_') === s) o.selected = true;
          sel.appendChild(o);
        });
        sel.onchange = function () {
          var id = r.riscattoId != null ? r.riscattoId : r.id;
          Eco.api('/admin/riscatti/' + id + '/stato', { method: 'PUT', body: { stato: sel.value } })
            .then(function () { Eco.msg('Stato del riscatto aggiornato.', 'ok'); })
            .catch(function (e) { Eco.msg('Aggiornamento non riuscito: ' + e.message, 'error'); caricaRiscatti(); });
        };
        tr.lastChild.appendChild(sel);
        tbody.appendChild(tr);
      });
    }).catch(function (e) { el.innerHTML = '<p class="msg error">' + Eco.esc(e.message) + '</p>'; });
  }
  caricaPremi(); caricaRiscatti();
})();
