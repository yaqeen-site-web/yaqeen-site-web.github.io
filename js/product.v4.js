/* Yaqeen product page: one URL per product, built from the catalog, so a product added later gets
   its page with no code change. No prices anywhere: the quote goes to WhatsApp. */
(function () {
  var KEY = "yq_lang";
  var lang = "ar";
  try { if (localStorage.getItem(KEY) === "en") lang = "en"; } catch (e) {}
  var qty = 1;
  var p = null;

  function $(s, r) { return (r || document).querySelector(s); }
  function esc(s) { return String(s == null ? "" : s).replace(/[&<>"']/g, function (c) { return ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" })[c]; }); }
  function prod(id) { for (var i = 0; i < PRODUCTS.length; i++) if (String(PRODUCTS[i].id) === String(id)) return PRODUCTS[i]; return null; }
  function catOf(id) { for (var i = 0; i < CATEGORIES.length; i++) if (CATEGORIES[i].id === id) return CATEGORIES[i]; return null; }
  function iw(u, w) { return u && u.indexOf("cdn.shopify.com") > -1 ? u + (u.indexOf("?") > -1 ? "&" : "?") + "width=" + w : u; }
  function unitWord(pp, n) {
    var u = (pp.unit && (pp.unit[lang] || pp.unit.ar)) || "قطعة";
    var a = String(u).split("|");
    return n === 1 ? a[0] : (n >= 2 && n <= 10 ? (a[1] || a[0]) : a[0]);
  }
  function cart() { try { return JSON.parse(localStorage.getItem("yq_cart") || "{}") || {}; } catch (e) { return {}; } }
  function setCart(id, n) { var c = cart(); c[id] = n; try { localStorage.setItem("yq_cart", JSON.stringify(c)); } catch (e) {} }
  function T() {
    return lang === "ar"
      ? { back: "رجوع للمتجر", qty: "الكمية", add: "أضف إلى سلة الطلبات", added: "تمت الإضافة إلى سلة الطلبات",
          share: "شارك الصنف على واتساب", quote: "اطلب عرض سعر على واتساب", specs: "المواصفات",
          brand: "الماركة", cat: "القسم", min: "أقل كمية", unit: "الوحدة", code: "رقم الصنف",
          more: "من نفس القسم", notfound: "الصنف مش موجود. ارجع للمتجر واختار صنف تاني.",
          head: "طلب سعر من موقع يقين", items: "الأصناف:", ref: "المنتج رقم", wa: "واتساب", view: "شوف الصنف" }
      : { back: "Back to the store", qty: "Quantity", add: "Add to the order cart", added: "Added to the order cart",
          share: "Share this item on WhatsApp", quote: "Request a quote on WhatsApp", specs: "Specifications",
          brand: "Brand", cat: "Category", min: "Minimum order", unit: "Unit", code: "Item no.",
          more: "More in this category", notfound: "This item is not here. Go back to the store and pick another one.",
          head: "Quote request from the Yaqeen site", items: "Items:", ref: "Item no.", wa: "WhatsApp", view: "View item" };
  }
  function shareText(pp, n) {
    var t = T(), L = [];
    L.push(t.head); L.push(""); L.push(t.items);
    L.push("1) " + (pp[lang] || pp.ar || pp.en) + " × " + n + " " + unitWord(pp, n));
    L.push(""); L.push(t.ref + " " + pp.id + " — https://yaqeen-site-web.github.io/product.html?id=" + pp.id);
    return L.join("\n");
  }
  function waHref(text) { return "https://wa.me/" + WHATSAPP + "?text=" + encodeURIComponent(text); }
  function toast(msg) {
    var t = $("#ptoast");
    if (!t) { t = document.createElement("div"); t.id = "ptoast"; t.className = "ptoast"; document.body.appendChild(t); }
    t.textContent = msg; t.classList.add("on");
    clearTimeout(toast.t); toast.t = setTimeout(function () { t.classList.remove("on"); }, 1900);
  }
  function zoom(src, alt) {
    var ov = document.createElement("div");
    ov.className = "zl";
    ov.setAttribute("role", "dialog");
    ov.setAttribute("aria-modal", "true");
    ov.innerHTML = '<button type="button" class="zlx" aria-label="×">&times;</button><figure><img alt=""><figcaption></figcaption></figure>';
    ov.querySelector("img").src = src;
    ov.querySelector("img").alt = alt || "";
    ov.querySelector("figcaption").textContent = alt || "";
    ov.addEventListener("click", function (e) {
      if (e.target === ov || e.target.className === "zlx") { ov.classList.remove("on"); setTimeout(function () { ov.remove(); }, 200); }
    });
    document.body.appendChild(ov);
    requestAnimationFrame(function () { ov.classList.add("on"); });
  }
  function paint() {
    var t = T(), id = (location.search.match(/[?&]id=(\d+)/) || [])[1];
    p = prod(id);
    document.documentElement.lang = lang;
    document.documentElement.dir = lang === "ar" ? "rtl" : "ltr";
    document.title = (p ? (p[lang] || p.ar) + " | Yaqeen" : "Yaqeen");
    var lb = $("#plang"); if (lb) lb.textContent = lang === "en" ? "ع" : "EN";
    var back = $("#pback"); if (back) back.textContent = t.back;
    var fw = $("#pfootwa"); if (fw) { fw.textContent = t.wa; fw.href = waHref(t.head); }
    if (!p) {
      $("#pdp").innerHTML = "<p class='pdpnote'>" + esc(t.notfound) + "</p><p class='pdpnote'><a class='btn2' href='index.html'>" + esc(t.back) + "</a></p>";
      return;
    }
    var c = catOf(p.cat);
    var other = lang === "ar" ? p.en : p.ar;
    var img = p.img ? iw(p.img, 1000) : "";
    var same = PRODUCTS.filter(function (x) { return x.cat === p.cat && x.id !== p.id; }).slice(0, 6);
    var h = "";
    h += "<nav class='pdpcrumb'><a href='index.html" + (c ? "#cat-" + c.id : "") + "'>" + esc(c ? c[lang] || c.ar : t.cat) + "</a><span>›</span><b>" + esc(p[lang] || p.ar) + "</b></nav>";
    h += "<div class='pdphero'>" + (img ? "<img id='pdpimg' src='" + esc(img) + "' alt='" + esc(p[lang] || p.ar) + "' loading='eager' decoding='async'>" : "") + "</div>";
    h += "<h1 class='pdpname'>" + esc(p[lang] || p.ar) + "</h1>";
    if (other && other !== (p[lang] || p.ar)) h += "<p class='pdpname2' dir='" + (lang === "ar" ? "ltr" : "rtl") + "'>" + esc(other) + "</p>";
    if (p.desc && (p.desc[lang] || p.desc.ar)) h += "<p class='pdpdesc'>" + esc(p.desc[lang] || p.desc.ar) + "</p>";
    h += "<dl class='pdpspecs'>";
    if (p.brand) h += "<dt>" + esc(t.brand) + "</dt><dd>" + esc(p.brand) + "</dd>";
    if (c) h += "<dt>" + esc(t.cat) + "</dt><dd>" + esc(c[lang] || c.ar) + "</dd>";
    h += "<dt>" + esc(t.min) + "</dt><dd>" + p.min + " " + esc(unitWord(p, p.min)) + "</dd>";
    h += "<dt>" + esc(t.unit) + "</dt><dd>" + esc(unitWord(p, 1)) + "</dd>";
    h += "<dt>" + esc(t.code) + "</dt><dd>" + p.id + "</dd>";
    h += "</dl>";
    h += "<div class='pdpbuy'><div class='pdpqty'><button type='button' data-pm aria-label='-'>−</button><input id='pdpq' type='number' inputmode='numeric' min='1' value='" + (cart()[p.id] || p.min) + "' aria-label='" + esc(t.qty) + "'><button type='button' data-pp aria-label='+'>+</button></div>";
    h += "<button type='button' class='pdpadd' id='pdpadd'>" + esc(t.add) + "</button></div>";
    h += "<div class='pdpshare'><a class='pdpsharelink' id='pdpshare' target='_blank' rel='noopener' href='" + esc(waHref(shareText(p, cart()[p.id] || p.min))) + "'>" + esc(t.share) + "</a>";
    h += "<a class='pdpquote' id='pdpquote' target='_blank' rel='noopener' href='" + esc(waHref(shareText(p, cart()[p.id] || p.min))) + "'>" + esc(t.quote) + "</a></div>";
    if (same.length) {
      h += "<section class='pdpmore'><h2>" + esc(t.more) + "</h2><div class='pdprow'>";
      h += same.map(function (x) {
        return "<a class='pdpcard' href='product.html?id=" + x.id + "'><span class='pdpcardimg'>" + (x.img ? "<img src='" + esc(iw(x.img, 300)) + "' alt='' loading='lazy'>" : "") + "</span><b>" + esc(x[lang] || x.ar) + "</b></a>";
      }).join("");
      h += "</div></section>";
    }
    $("#pdp").innerHTML = h;

    qty = parseInt($("#pdpq").value, 10) || p.min;
    function sync() {
      qty = Math.max(1, Math.min(9999, qty));
      $("#pdpq").value = qty;
      var href = waHref(shareText(p, qty));
      $("#pdpshare").href = href;
      $("#pdpquote").href = href;
    }
    $("#pdpq").addEventListener("change", function () { qty = parseInt(this.value, 10) || 1; sync(); });
    $("[data-pm]").addEventListener("click", function () { qty = Math.max(1, qty - 1); sync(); });
    $("[data-pp]").addEventListener("click", function () { qty = qty + 1; sync(); });
    $("#pdpadd").addEventListener("click", function () { setCart(p.id, qty); toast(t.added); });
    var im = $("#pdpimg");
    if (im) im.addEventListener("click", function () { zoom(this.src, this.alt); });
    sync();
  }
  function boot() {
    paint();
    var lb = $("#plang");
    if (lb) lb.addEventListener("click", function () {
      lang = lang === "ar" ? "en" : "ar";
      try { localStorage.setItem(KEY, lang); } catch (e) {}
      paint();
    });
  }
  if (document.readyState === "loading") document.addEventListener("DOMContentLoaded", boot);
  else boot();
})();
