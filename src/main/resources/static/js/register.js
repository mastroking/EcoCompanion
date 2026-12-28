/* Registrazione completa (DTO esistente + codiceInvito, voce 90). */
(function () {
  'use strict';
  var params = new URLSearchParams(location.search);
  var invito = params.get('invito') || params.get('codiceInvito');
  if (invito) document.getElementById('codiceInvito').value = invito;

  function val(id) { return document.getElementById(id).value.trim(); }
  document.getElementById('register-form').addEventListener('submit', function (ev) {
    ev.preventDefault();
    var errors = [];
    ['username','email','nome','cognome','dataNascita','genere','codiceFiscale'].forEach(function (id) {
      var el = document.getElementById(id);
      var bad = !el.value.trim();
      el.setAttribute('aria-invalid', bad ? 'true' : 'false');
      if (bad) errors.push('Compila tutti i campi obbligatori.');
    });
    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(val('email'))) errors.push('Inserisci un\'email valida.');
    var password = document.getElementById('password').value;
    if (password.length < 8) errors.push('La password deve avere almeno 8 caratteri.');
    if (password !== document.getElementById('confirmPassword').value)
      errors.push('Le due password non corrispondono.');
    var cf = val('codiceFiscale').toUpperCase();
    if (!/^[A-Z0-9]{16}$/.test(cf)) errors.push('Il codice fiscale deve avere 16 caratteri alfanumerici.');
    if (errors.length) return Eco.msg(Array.from(new Set(errors)).join(' '), 'error');

    var body = { username: val('username'), email: val('email'), password: password,
      nome: val('nome'), cognome: val('cognome'), dataNascita: val('dataNascita'),
      genere: val('genere'), codiceFiscale: cf };
    if (val('codiceInvito')) body.codiceInvito = val('codiceInvito');

    Eco.api('/register', { method: 'POST', noAuth: true, body: body })
      .then(function () {
        Eco.msg('Registrazione completata! Controlla la tua email per verificare l\'account, poi accedi.', 'ok');
        setTimeout(function () { location.href = '/login.html?registrato=1'; }, 1200);
      })
      .catch(function (e) { Eco.msg('Registrazione non riuscita: ' + e.message, 'error'); });
  });
})();
