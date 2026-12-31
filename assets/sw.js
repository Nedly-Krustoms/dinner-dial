// Web link only. Uses the newest version when there is signal, and the saved copy when there is not.
const BOX = 'dinner-dial', FILES = ['./', 'manifest.json', 'icon-180.png', 'icon-192.png', 'icon-512.png'];
self.addEventListener('install', e => e.waitUntil(caches.open(BOX).then(c => c.addAll(FILES)).then(() => self.skipWaiting())));
self.addEventListener('activate', e => e.waitUntil(self.clients.claim()));
self.addEventListener('fetch', e => {
  if (e.request.method !== 'GET' || new URL(e.request.url).origin !== location.origin) return;
  e.respondWith((async () => {
    const box = await caches.open(BOX), saved = () => box.match(e.request, { ignoreSearch: true });
    try {
      const fresh = await fetch(e.request, { signal: AbortSignal.timeout(6000) });
      if (fresh.ok) box.put(e.request, fresh.clone());
      return fresh;
    } catch {
      return await saved() || (e.request.mode === 'navigate' && await box.match('./')) || Response.error();
    }
  })());
});
