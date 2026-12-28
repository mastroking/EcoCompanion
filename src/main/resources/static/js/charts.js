/* Grafici (voce 43): usa Chart.js da CDN se caricato, altrimenti disegna
   a mano su canvas — nessuna dipendenza obbligatoria da CDN/CSP. */
(function () {
  'use strict';
  var COLORS = ['#2e9e52', '#0b5cad', '#e07b1f', '#8a4b9e'];
  function themeColors() {
    var dark = document.documentElement.dataset.theme === 'dark';
    return { text: dark ? '#eef5ee' : '#17251a', grid: dark ? '#3a4d3e' : '#c3d2c0' };
  }
  /* series: [{label, data:[number,...]}], labels: [string,...] */
  function draw(canvas, labels, series, type) {
    if (!canvas) return;
    if (window.Chart) {
      if (canvas._ecoChart) canvas._ecoChart.destroy();
      var c = themeColors();
      canvas._ecoChart = new window.Chart(canvas, {
        type: type || 'line',
        data: { labels: labels, datasets: series.map(function (s, i) {
          return { label: s.label, data: s.data, borderColor: COLORS[i % 4],
            backgroundColor: COLORS[i % 4] + '55', fill: type !== 'bar', tension: .3 };
        }) },
        options: { responsive: true, maintainAspectRatio: false,
          plugins: { legend: { labels: { color: c.text } } },
          scales: { x: { ticks: { color: c.text }, grid: { color: c.grid } },
                    y: { ticks: { color: c.text }, grid: { color: c.grid }, beginAtZero: true } } }
      });
      return;
    }
    /* Fallback manuale */
    var dpr = window.devicePixelRatio || 1;
    var W = canvas.clientWidth || 600, H = canvas.clientHeight || 280;
    canvas.width = W * dpr; canvas.height = H * dpr;
    var ctx = canvas.getContext('2d'); ctx.scale(dpr, dpr);
    var c2 = themeColors(), padL = 48, padB = 34, padT = 30, padR = 12;
    var max = 0;
    series.forEach(function (s) { s.data.forEach(function (v) { if (v > max) max = v; }); });
    if (max <= 0) max = 1;
    ctx.font = '12px system-ui,sans-serif'; ctx.fillStyle = c2.text; ctx.strokeStyle = c2.grid;
    for (var g = 0; g <= 4; g++) {
      var y = padT + (H - padT - padB) * g / 4, val = max * (1 - g / 4);
      ctx.beginPath(); ctx.moveTo(padL, y); ctx.lineTo(W - padR, y); ctx.stroke();
      ctx.fillText(String(Math.round(val * 100) / 100), 4, y + 4);
    }
    var n = Math.max(labels.length, 1);
    var xAt = function (i) { return padL + (W - padL - padR) * (n === 1 ? .5 : i / (n - 1)); };
    var yAt = function (v) { return padT + (H - padT - padB) * (1 - v / max); };
    labels.forEach(function (lab, i) {
      if (n > 8 && i % Math.ceil(n / 8)) return;
      ctx.fillStyle = c2.text; ctx.fillText(String(lab).slice(0, 10), xAt(i) - 14, H - 10);
    });
    series.forEach(function (s, si) {
      ctx.strokeStyle = COLORS[si % 4]; ctx.fillStyle = COLORS[si % 4]; ctx.lineWidth = 2.5;
      if (type === 'bar') {
        var bw = Math.max(6, (W - padL - padR) / n / (series.length + 1));
        s.data.forEach(function (v, i) {
          ctx.fillRect(xAt(i) - bw / 2 + si * bw, yAt(v), bw - 2, H - padB - yAt(v));
        });
      } else {
        ctx.beginPath();
        s.data.forEach(function (v, i) { i ? ctx.lineTo(xAt(i), yAt(v)) : ctx.moveTo(xAt(i), yAt(v)); });
        ctx.stroke();
        s.data.forEach(function (v, i) {
          ctx.beginPath(); ctx.arc(xAt(i), yAt(v), 3.5, 0, 7); ctx.fill();
        });
      }
      ctx.fillRect(padL + si * 150, 6, 14, 10);
      ctx.fillStyle = c2.text; ctx.fillText(s.label, padL + si * 150 + 19, 15);
    });
    canvas.setAttribute('role', 'img');
    canvas.setAttribute('aria-label', series.map(function (s) {
      return s.label + ': ' + s.data.join(', ');
    }).join('. '));
  }
  window.EcoCharts = { draw: draw };
})();
