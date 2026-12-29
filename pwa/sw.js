const SHELL_CACHE = 'kids-stories-shell-v6';
const MEDIA_CACHE = 'kids-stories-media-v1';

const SHELL_ASSETS = [
  './',
  './index.html',
  './styles.css?v=6',
  './ai_story.js?v=6',
  './games.js?v=6',
  './app.js?v=6',
  './manifest.webmanifest',
  './data/stories.json',
  './fonts/mehr_nastaliq_web.ttf',
  './fonts/nunito.ttf',
  './icons/icon-192.png',
  './icons/icon-512.png',
  './icons/apple-touch-icon.png'
];

self.addEventListener('install', (event) => {
  event.waitUntil(
    caches.open(SHELL_CACHE).then((cache) => cache.addAll(SHELL_ASSETS)).then(() => self.skipWaiting())
  );
});

self.addEventListener('activate', (event) => {
  event.waitUntil(
    caches.keys().then((keys) =>
      Promise.all(
        keys
          .filter((k) => k !== SHELL_CACHE && k !== MEDIA_CACHE)
          .map((k) => caches.delete(k))
      )
    ).then(() => self.clients.claim())
  );
});

self.addEventListener('fetch', (event) => {
  const req = event.request;
  if (req.method !== 'GET') return;

  const url = new URL(req.url);
  if (url.origin !== self.location.origin) return;

  const isMedia =
    url.pathname.includes('/audio/') ||
    url.pathname.includes('/images/') ||
    url.pathname.includes('/fonts/') ||
    url.pathname.includes('/icons/');

  if (isMedia) {
    // Cache-first for immutable audio hashes, artwork, and fonts
    event.respondWith(
      caches.open(MEDIA_CACHE).then(async (cache) => {
        const cached = await cache.match(req);
        if (cached) return cached;
        try {
          const resp = await fetch(req);
          if (resp && resp.ok && resp.status === 200) {
            cache.put(req, resp.clone());
          }
          return resp;
        } catch (err) {
          return cached || Response.error();
        }
      })
    );
    return;
  }

  // Network-first for HTML/JS/CSS/JSON so every push updates automatically while staying offline-safe
  event.respondWith(
    fetch(req)
      .then((resp) => {
        if (resp && resp.ok && resp.status === 200) {
          const copy = resp.clone();
          caches.open(SHELL_CACHE).then((cache) => cache.put(req, copy));
        }
        return resp;
      })
      .catch(() => caches.match(req).then((cached) => cached || caches.match('./index.html')))
  );
});

// Pre-cache all story illustrations and voice clips on user request
self.addEventListener('message', (event) => {
  const data = event.data || {};
  if (data.type !== 'PRECACHE_ALL' || !Array.isArray(data.urls)) return;

  const urls = Array.from(new Set(data.urls));
  const clientId = event.source && event.source.id;

  event.waitUntil((async () => {
    const cache = await caches.open(MEDIA_CACHE);
    const total = urls.length;
    let done = 0;
    let failed = 0;

    async function notify(finished = false) {
      const clients = await self.clients.matchAll({ includeUncontrolled: true });
      for (const c of clients) {
        if (!clientId || c.id === clientId) {
          c.postMessage({ type: 'PRECACHE_PROGRESS', done, total, failed, finished });
        }
      }
    }

    const concurrency = 6;
    let idx = 0;

    async function worker() {
      while (idx < urls.length) {
        const current = urls[idx++];
        try {
          const existing = await cache.match(current);
          if (!existing) {
            const resp = await fetch(current);
            if (resp && resp.ok && resp.status === 200) {
              await cache.put(current, resp);
            } else {
              failed++;
            }
          }
        } catch (_) {
          failed++;
        }
        done++;
        if (done % 12 === 0 || done === total) {
          await notify(false);
        }
      }
    }

    await notify(false);
    await Promise.all(Array.from({ length: concurrency }, worker));
    await notify(true);
  })());
});
