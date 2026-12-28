/* Form rilevamento inquinamento (POST /api/v1/pollution).
   Emette 'eco-pollution-saved' cosi' la dashboard si aggiorna. */
(function () {
  'use strict';
  var form = document.getElementById('data-form');
  if (!form) return;
  form.addEventListener('submit', function (ev) {
    ev.preventDefault();
    if (!Eco.isLogged()) return Eco.msg('Accedi per registrare un rilevamento.', 'error');
    var body = {
      co2Emissions: Number(document.getElementById('co2').value),
      energyConsumption: Number(document.getElementById('energy').value),
      wasteProduced: Number(document.getElementById('waste').value)
    };
    if ([body.co2Emissions, body.energyConsumption, body.wasteProduced]
        .some(function (v) { return !isFinite(v) || v < 0; }))
      return Eco.msg('Inserisci valori numerici non negativi.', 'error');
    Eco.api('/pollution', { method: 'POST', body: body })
      .then(function (d) {
        var extra = d && (d.puntiGuadagnati != null || d.punti != null)
          ? ' Hai guadagnato ' + (d.puntiGuadagnati != null ? d.puntiGuadagnati : d.punti) + ' punti.' : '';
        Eco.msg('Rilevamento salvato.' + extra, 'ok');
        form.reset();
        document.dispatchEvent(new CustomEvent('eco-pollution-saved'));
      })
      .catch(function (e) { Eco.msg('Salvataggio non riuscito: ' + e.message, 'error'); });
  });
})();
