/* Login (11/12), recupero password (13), verifica email (14). */
(function () {
  'use strict';
  var params = new URLSearchParams(location.search);
  var tokenParam = params.get('token') || params.get('resetToken');
  var resetForm = document.getElementById('reset-form');

  if (params.has('verifica') && tokenParam) verificaEmail(tokenParam);
  else if (tokenParam) { resetForm.hidden = false; }
  if (params.get('registrato')) Eco.msg('Registrazione completata: verifica la tua email, poi accedi.', 'ok');

  function verificaEmail(tok) {
    Eco.api('/auth/email/verifica?token=' + encodeURIComponent(tok), { noAuth: true })
      .then(function () { Eco.msg('Email verificata. Ora puoi accedere.', 'ok'); })
      .catch(function (e) { Eco.msg('Verifica non riuscita: ' + e.message, 'error'); });
  }
  var btnVerifica = document.getElementById('verifica-email');
  if (btnVerifica) btnVerifica.addEventListener('click', function () { verificaEmail(tokenParam); });

  document.getElementById('mostra-recupero').addEventListener('click', function () {
    var f = document.getElementById('recupero-form');
    f.hidden = !f.hidden;
    if (!f.hidden) document.getElementById('email-recupero').focus();
  });

  document.getElementById('login-form').addEventListener('submit', function (ev) {
    ev.preventDefault();
    var username = document.getElementById('username').value.trim();
    var password = document.getElementById('password').value;
    if (!username || !password) return Eco.msg('Inserisci username e password.', 'error');
    Eco.api('/auth/login', { method: 'POST', noAuth: true,
      body: { username: username, password: password } })
      .then(function (d) {
        Eco.storeTokens(d);
        Eco.msg('Accesso riuscito. Bentornato/a!', 'ok');
        setTimeout(function () { location.href = '/dashboard.html'; }, 400);
      })
      .catch(function (e) { Eco.msg('Accesso non riuscito: ' + e.message, 'error'); });
  });

  document.getElementById('recupero-form').addEventListener('submit', function (ev) {
    ev.preventDefault();
    var email = document.getElementById('email-recupero').value.trim();
    if (!email) return Eco.msg('Inserisci la tua email.', 'error');
    Eco.api('/auth/password/dimenticata', { method: 'POST', noAuth: true, body: { email: email } })
      .then(function () {
        Eco.msg('Se l\'email è registrata, riceverai un link per reimpostare la password.', 'ok');
      })
      .catch(function (e) { Eco.msg(e.message, 'error'); });
  });

  resetForm.addEventListener('submit', function (ev) {
    ev.preventDefault();
    var p1 = document.getElementById('nuova-password').value;
    var p2 = document.getElementById('nuova-password-2').value;
    if (p1.length < 8) return Eco.msg('La password deve avere almeno 8 caratteri.', 'error');
    if (p1 !== p2) return Eco.msg('Le due password non corrispondono.', 'error');
    Eco.api('/auth/password/reset', { method: 'POST', noAuth: true,
      body: { token: tokenParam, nuovaPassword: p1 } })
      .then(function () {
        Eco.msg('Password aggiornata. Ora puoi accedere con la nuova password.', 'ok');
        resetForm.hidden = true;
      })
      .catch(function (e) { Eco.msg('Reset non riuscito: ' + e.message, 'error'); });
  });
})();
