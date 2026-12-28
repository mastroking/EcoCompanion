/* Service worker PWA (49): cache app-shell, fallback offline.
   Le chiamate /api/ non vengono mai messe in cache. */
var CACHE = 'ecocompanion-v1';
var SHELL = ['/', '/index.html', '/login.html', '/Register.html', '/premi.html',
  '/profilo.html', '/dashboard.html', '/classifica.html', '/gamification.html',
  '/partner.html', '/admin.html', '/offline.html', '/CSS/styles.css',
  '/js/app.js', '/js/charts.js', '/manifest.webmanifest', '/icon.svg', '/images/logo.svg'];
self.addEventListener('install', function (e) {
  e.waitUntil(caches.open(CACHE).then(function (c) { return c.addAll(SHELL); })
    .then(function () { return self.skipWaiting(); }));
});
self.addEventListener('activate', function (e) {
  e.waitUntil(caches.keys().then(function (keys) {
    return Promise.all(keys.filter(function (k) { return k !== CACHE; })
      .map(function (k) { return caches.delete(k); }));
  }).then(function () { return self.clients.claim(); }));
});
self.addEventListener('fetch', function (e) {
  var url = new URL(e.request.url);
  if (e.request.method !== 'GET' || url.pathname.indexOf('/api/') === 0) return;
  e.respondWith(
    fetch(e.request).then(function (res) {
      var copy = res.clone();
      caches.open(CACHE).then(function (c) { c.put(e.request, copy); });
      return res;
    }).catch(function () {
      return caches.match(e.request).then(function (hit) {
        return hit || caches.match('/offline.html');
      });
    })
  );
});
