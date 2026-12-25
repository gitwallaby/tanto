// tanto_tool 版 202612251715 : 画面のファイル5つだけを端末に控え、控えから先に出す(すぐ開く・電波がなくても開く)。
// ほかの住所(Google ドライブなど)や、下の一覧に無いものには一切触らない=控えに入らない。問題データは端末の保存領域にあり、ここには入らない。
var VER = "202612251715", CACHE = "tanto2-" + VER;
var FILES = ["./index.html", "./manifest.webmanifest", "./icon-192.png", "./icon-512.png"];
var ROOT = new URL("./", self.location).href, PAGE = new URL("./index.html", self.location).href;
var OWN = FILES.map(function (f) { return new URL(f, self.location).href; });
self.addEventListener("install", function (e) {
  e.waitUntil(caches.open(CACHE).then(function (c) {
    return Promise.all(OWN.map(function (u) {
      return fetch(new Request(u, { cache: "reload" })).then(function (r) {
        if (!r.ok) throw new Error(u + " " + r.status);
        if (u !== PAGE) return c.put(u, r);
        // 画面と、この控えの版がずれている間(公開の切り替わり中)は入れ替えない。次に開いたときにやり直す
        return r.text().then(function (t) {
          if (t.indexOf('const VER="' + VER + '"') < 0) throw new Error("版が違います");
          return c.put(u, new Response(t, { headers: { "Content-Type": "text/html; charset=utf-8" } }));
        });
      });
    }));
  }).then(function () { return self.skipWaiting(); }));
});
self.addEventListener("activate", function (e) {
  // 前の版の控えを消す(前の版の控えには、ドライブの応答が入っていることがある)
  e.waitUntil(caches.keys().then(function (ks) {
    return Promise.all(ks.filter(function (k) { return k.indexOf("tanto2-") === 0 && k !== CACHE; }).map(function (k) { return caches.delete(k); }));
  }).then(function () { return self.clients.claim(); }));
});
self.addEventListener("fetch", function (e) {
  if (e.request.method !== "GET") return;
  var u = e.request.url.split("#")[0].split("?")[0];
  if (u === ROOT) u = PAGE;
  if (OWN.indexOf(u) < 0) return;
  e.respondWith(caches.open(CACHE).then(function (c) { return c.match(u); }).then(function (r) { return r || fetch(e.request); }));
});
