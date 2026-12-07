/* Hero theme: the same document the app reads (app/theme.json), applied as CSS variables. */
(function () {
  var url = 'app/theme.json?v=1';
  // The document stores colours as AARRGGBB (the Android order). CSS reads 8-digit hex as
  // RRGGBBAA, which would turn a gold with alpha into green, so convert before setting.
  function css(v) {
    if (typeof v !== 'string') return v;
    var s = v.replace('#', '');
    if (s.length !== 8) return v;
    var a = parseInt(s.slice(0, 2), 16) / 255;
    var r = parseInt(s.slice(2, 4), 16), g = parseInt(s.slice(4, 6), 16), b = parseInt(s.slice(6, 8), 16);
    return 'rgba(' + r + ',' + g + ',' + b + ',' + (Math.round(a * 1000) / 1000) + ')';
  }
  function set(name, v) {
    if (v !== null && v !== undefined && v !== '') {
      document.documentElement.style.setProperty(name, typeof v === 'string' ? css(v) : v);
    }
  }
  function grad(stops, angle) {
    return 'linear-gradient(' + (angle || 100) + 'deg,' +
      stops.map(function (s) { return s.c + ' ' + Math.round((s.p || 0) * 100) + '%'; }).join(',') + ')';
  }
  fetch(url, { cache: 'no-cache' }).then(function (r) { return r.ok ? r.json() : null; })
    .then(function (t) {
      if (!t) return;
      var bg = t.bg || {};
      set('--hero-bg-from', bg.from); set('--hero-bg-to', bg.to);
      set('--hero-bg-angle', (bg.angle === undefined ? 100 : bg.angle) + 'deg');
      set('--hero-vignette', t.vignette); set('--hero-lattice', t.lattice);
      var g = t.glow || {};
      set('--glow-core', g.core); set('--glow-mid', g.mid); set('--glow-edge', g.edge);
      if (g.radius) set('--glow-size', Math.round(g.radius * 100) + 'vmax');
      if (g.cx !== undefined) set('--glow-x', Math.round(g.cx * 100) + '%');
      if (g.cy !== undefined) set('--glow-y', Math.round(g.cy * 100) + '%');
      var m = t.wordmark || {};
      if (m.stops && m.stops.length > 1) set('--mark-grad', grad(m.stops, m.angle));
      set('--mark-halo', m.halo); set('--mark-edge', m.edge);
      var t1 = t.tagline || {}; set('--tag-top', t1.top); set('--tag-bottom', t1.bottom);
      var t2 = t.tagline2 || {}; set('--tag2', t2.color);
      var c = t.copy || {};
      var h1 = document.querySelector('.hero h1');
      var hp = document.querySelector('.hero p');
      if (c.tagline && h1) h1.textContent = c.tagline;
      if (c.tagline2 && hp) hp.textContent = c.tagline2;
      document.documentElement.classList.add('theme-ready');
    }).catch(function () { /* keep the stylesheet defaults */ });
})();
