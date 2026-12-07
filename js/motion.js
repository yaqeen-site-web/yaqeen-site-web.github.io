/* Yaqeen motion. The wordmark sweep and the icon drift are pure CSS (see v4.css). This file only
   adds the gold edge on tap, because a touch screen never fires hover. */
(function () {
  function tapEdge() {
    document.addEventListener('pointerdown', function (e) {
      var el = e.target && e.target.closest ? e.target.closest('#grid .p, #products .p, #grid > *, #products > *') : null;
      if (!el) return;
      el.classList.add('tap');
      setTimeout(function () { el.classList.remove('tap'); }, 320);
    }, { passive: true });
  }
  if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', tapEdge);
  else tapEdge();
})();
