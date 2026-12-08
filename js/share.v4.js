/* Yaqeen share: one tap on a product sends the exact item to WhatsApp, in the shape the quote
   tool (quote.html) reads: "1) name × qty unit". No prices are ever shown or sent from here. */
(function () {
  var WA_SVG = "<svg viewBox='0 0 24 24' fill='currentColor' aria-hidden='true'><path d='M12 2a10 10 0 0 0-8.6 15.1L2 22l5-1.3A10 10 0 1 0 12 2zm0 2a8 8 0 1 1-4.1 14.8l-.4-.2-2.6.7.7-2.5-.2-.4A8 8 0 0 1 12 4zm-3 3.8c-.2 0-.5.1-.7.3-.3.3-.8.8-.8 1.8s.7 2 1 2.4c.3.4 1.5 2.2 3.7 3 1.8.7 2.2.6 2.6.5.4 0 1.3-.5 1.5-1.1.2-.5.2-1 .1-1.1-.1-.1-.2-.2-.5-.3l-1.7-.8c-.2-.1-.4-.1-.6.1l-.7.9c-.1.2-.3.2-.5.1-.2-.1-1-.4-1.9-1.2-.7-.6-1.2-1.4-1.3-1.6-.1-.2 0-.4.1-.5l.4-.5c.1-.2.2-.3.3-.5.1-.2 0-.4 0-.5l-.7-1.7c-.2-.4-.3-.4-.5-.4z'/></svg>";

  function lng() { return (typeof lang !== "undefined" && lang) || "ar"; }
  function all() { return (typeof PRODUCTS !== "undefined" && PRODUCTS) || []; }
  function num() { return (typeof WHATSAPP !== "undefined" && WHATSAPP) || "201273474911"; }
  function find(id) {
    var ps = all();
    for (var i = 0; i < ps.length; i++) if (String(ps[i].id) === String(id)) return ps[i];
    return null;
  }
  function unitWord(p, n) {
    var u = (p.unit && (p.unit[lng()] || p.unit.ar)) || "قطعة";
    var a = String(u).split("|");
    return n === 1 ? a[0] : (n >= 2 && n <= 10 ? (a[1] || a[0]) : a[0]);
  }
  function qtyOf(p) {
    var q = 0;
    try { q = (JSON.parse(localStorage.getItem("yq_cart") || "{}") || {})[p.id] || 0; } catch (e) {}
    return Math.max(1, parseInt(q, 10) || p.min || 1);
  }
  function text(p, n) {
    var en = lng() === "en";
    var L = [];
    L.push(en ? "Quote request from the Yaqeen site" : "طلب سعر من موقع يقين");
    L.push("");
    L.push(en ? "Items:" : "الأصناف:");
    L.push("1) " + (p[lng()] || p.ar || p.en) + " × " + n + " " + unitWord(p, n));
    L.push("");
    L.push((en ? "Item no. " : "المنتج رقم ") + p.id + " — https://yaqeen-site-web.github.io/");
    return L.join("\n");
  }
  function open(p, n) {
    window.open("https://wa.me/" + num() + "?text=" + encodeURIComponent(text(p, n)), "_blank", "noopener");
  }
  function ensure() {
    var cards = document.querySelectorAll("#grid .p");
    for (var i = 0; i < cards.length; i++) {
      var c = cards[i];
      if (c.getAttribute("data-shared")) continue;
      var w = c.querySelector("[data-wish]");
      var tools = c.querySelector(".tools");
      if (!w || !tools) continue;
      var id = w.getAttribute("data-wish");
      if (!find(id)) continue;
      var b = document.createElement("button");
      b.type = "button";
      b.className = "sh";
      b.setAttribute("data-share", id);
      b.setAttribute("aria-label", lng() === "en" ? "Share this item on WhatsApp" : "شارك الصنف على واتساب");
      b.innerHTML = WA_SVG;
      tools.appendChild(b);
      var acts = c.querySelector(".acts");
      if (acts && !acts.querySelector(".pdp")) {
        var link = document.createElement("a");
        link.className = "pdp";
        link.href = "product.html?id=" + id;
        link.textContent = lng() === "en" ? "Details" : "التفاصيل";
        acts.appendChild(link);
      }
      c.setAttribute("data-shared", "1");
    }
  }
  document.addEventListener("click", function (e) {
    var card = e.target && e.target.closest ? e.target.closest("#grid .p") : null;
    if (card && !(e.target.closest("button,a,input,select,textarea"))) {
      var wid = card.querySelector("[data-wish]");
      if (wid) { location.href = "product.html?id=" + wid.getAttribute("data-wish"); return; }
    }
    var b = e.target && e.target.closest ? e.target.closest("[data-share]") : null;
    if (!b) return;
    e.preventDefault();
    e.stopPropagation();
    var p = find(b.getAttribute("data-share"));
    if (p) open(p, qtyOf(p));
  }, true);
  function boot() {
    ensure();
    var g = document.getElementById("grid");
    if (g && window.MutationObserver) new MutationObserver(ensure).observe(g, { childList: true, subtree: true });
  }
  if (document.readyState === "loading") document.addEventListener("DOMContentLoaded", boot);
  else boot();
  window.addEventListener("load", ensure);
})();
