/* Yaqeen motion: hero icon orbit, scroll reveal, gold edge. Transform and opacity only. */
(function () {
  var reduce = window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches;

  /* 1. the ring of product icons drifts slowly instead of sitting still */
  function orbit() {
    var band = document.querySelector('.hero .gband');
    if (!band || reduce) return;
    var icons = band.querySelectorAll('.gi');
    if (!icons.length) return;
    var ring = document.createElement('div');
    ring.className = 'orbit';
    band.appendChild(ring);
    for (var i = 0; i < icons.length; i++) ring.appendChild(icons[i]);
  }

  /* 2. cards arrive as they come into view, photo easing up to full size */
  function reveal() {
    var nodes = document.querySelectorAll('#grid > *, #products > *, .rv');
    if (!nodes.length) return;
    if (reduce || !('IntersectionObserver' in window)) {
      for (var i = 0; i < nodes.length; i++) nodes[i].classList.add('rv-in');
      return;
    }
    var io = new IntersectionObserver(function (entries) {
      for (var i = 0; i < entries.length; i++) {
        if (!entries[i].isIntersecting) continue;
        var el = entries[i].target;
        var idx = Number(el.getAttribute('data-rv') || 0);
        el.style.transitionDelay = Math.min(idx, 8) * 70 + 'ms';
        el.classList.add('rv-in');
        io.unobserve(el);
      }
    }, { rootMargin: '0px 0px -8% 0px', threshold: 0.15 });
    for (var j = 0; j < nodes.length; j++) {
      nodes[j].classList.add('rv');
      nodes[j].setAttribute('data-rv', String(j % 9));
      io.observe(nodes[j]);
    }
  }

  /* 3. a soft gold edge on tap for touch screens, matching the hover edge */
  function tapEdge() {
    document.addEventListener('pointerdown', function (e) {
      var el = e.target && e.target.closest ? e.target.closest('#grid > *, #products > *') : null;
      if (!el) return;
      el.classList.add('tap');
      setTimeout(function () { el.classList.remove('tap'); }, 320);
    }, { passive: true });
  }

  function boot() { orbit(); reveal(); tapEdge(); }
  if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', boot);
  else boot();
  window.addEventListener('load', reveal);
})();
