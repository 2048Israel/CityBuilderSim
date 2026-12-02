// UX19 set D's own pieces, over UX1's frame (lib/frame.js): the alarm, the area tile, the dial drawn one way, the segmented
// choice, a sparkline and a line chart. Nothing here is the game's code, only its look.

const C = { money: '#5aa9ff', people: '#2ec4b6', business: '#a78bfa', building: '#f17cb0', bad: '#f85149', warn: '#e3b341', good: '#3fb950',
  soft: '#9fb0c3', spent: '#5f7189', text: '#e6edf3' };

/** An icon in its tinted square. */
function sq(name, c = C.money, size = 30, px = 16) {
  return `<div class="sq ${size === 24 ? 's24' : size === 38 ? 's38' : ''}" style="--c:${c}">${icon(name, px, c)}</div>`;
}

/** One alarm: the edge by severity, the icon, the figure big, its sentence, the way to act. */
function alarm({ sev = 'bad', ic, big, t, s = '', act = '', act2 = '' }) {
  const c = sev === 'bad' ? '#ff8a80' : C.warn;
  return `<div class="alarm ${sev}"><div class="edge"></div>${sq(ic, c, 30, 16)}
    <div class="what"><div><b>${big}</b><span class="t">${t}</span></div>${s ? `<div class="s">${s}</div>` : ''}</div>
    <div class="gap6">${act2}${act}</div></div>`;
}

/** An area's tile: its icon and name, the headline figure, one line of state, a labelled gauge. */
function area({ ic, c = C.money, name, big, small = '', st = '', gauge = '', flag = 0, sev = '' }) {
  return `<div class="area ${sev}"><div class="hd">${sq(ic, c, 24, 14)}${name}${flag ? `<span class="flag ${sev === 'warn' ? 'warn' : ''}">${flag}</span>` : ''}
    <span class="chev">${icon('BACK', 13, C.spent).replace('<svg', '<svg style="transform:rotate(180deg)"')}</span></div>
    <div class="big">${big}<small>${small}</small></div><div class="st">${st}</div>${gauge}</div>`;
}

/** A gauge: parts [[share, colour]] filling the track, marks [[at, colour]], labels [[at, text, align]]. */
function gauge(parts = [], marks = [], labels = []) {
  return `<div class="gauge"><div class="tr">${parts.map(([w, c]) => `<i style="width:${w * 100}%;background:${c}"></i>`).join('')}</div>
    ${marks.map(([a, c]) => `<div class="mk" style="left:calc(${a * 100}% - 1px);background:${c || C.text}"></div>`).join('')}
    ${labels.map(([a, t, al]) => `<div class="lb" style="${al === 'r' ? `right:${(1 - a) * 100}%` : al === 'c' ? `left:${a * 100}%;transform:translateX(-50%)` : `left:${a * 100}%`}">${t}</div>`).join('')}</div>`;
}

/** A dial, drawn one way everywhere: name, value, the track with its knob and named ticks, the ends, what it would do. */
function dial({ ic = null, c = C.money, name, sub = '', v, unit = '', pos = .5, ticks = [], ends = ['', ''], would = [], extra = '', fill = true }) {
  return `<div class="dial"><div class="top">${ic ? sq(ic, c, 30, 16) : ''}<div class="n">${name}${sub ? `<small>${sub}</small>` : ''}</div>
      <div class="v">${v}<small>${unit}</small></div></div>
    <div class="slide"><div class="pm">−</div><div class="track">${fill ? `<div class="fill" style="width:${pos * 100}%"></div>` : ''}
      ${ticks.map(([a, t, col]) => `<div class="tick" style="left:${a * 100}%;${col ? `background:${col}` : ''}"></div><div class="tlb" style="left:${a * 100}%;${col ? `color:${col}` : ''}">${t}</div>`).join('')}
      <div class="knob" style="left:${pos * 100}%"></div></div><div class="pm">+</div></div>
    <div class="ends" style="${ticks.length ? 'margin-top:14px' : ''}"><span>${ends[0]}</span><span>${ends[1]}</span></div>
    ${would.length ? `<div class="would">${would.map(([k, v, d = '']) => `<div class="k">${k}</div><div class="v">${v}</div><div class="d">${d}</div>`).join('')}</div>` : ''}${extra}</div>`;
}

/** A segmented choice: every option drawn the same, the chosen one filled. */
function seg(opts, on, style = '') {
  return `<div class="seg" style="${style}">${opts.map(o => `<div class="${o === on ? 'on' : ''}">${o}</div>`).join('')}</div>`;
}

/** A sparkline over values, scaled to its own range. */
function spark(vals, w = 120, h = 28, col = C.money, fillTo = true) {
  const lo = Math.min(...vals), hi = Math.max(...vals), n = vals.length - 1;
  const pts = vals.map((v, i) => [i / n * w, h - 2 - (hi === lo ? .5 : (v - lo) / (hi - lo)) * (h - 4)]);
  const d = pts.map((p, i) => (i ? 'L' : 'M') + p[0].toFixed(1) + ' ' + p[1].toFixed(1)).join('');
  return `<svg width="${w}" height="${h}" viewBox="0 0 ${w} ${h}" style="display:block">${fillTo ? `<path d="${d}L${w} ${h}L0 ${h}Z" fill="${col}22"/>` : ''}
    <path d="${d}" fill="none" stroke="${col}" stroke-width="1.6" stroke-linejoin="round"/><circle cx="${pts[n][0]}" cy="${pts[n][1]}" r="2.4" fill="${col}"/></svg>`;
}

/** A line chart: series [{vals, col, axis:'l'|'r'}], x labels [[share, text]], y ticks per axis [[value, text]]. */
function lines({ w = 520, h = 180, series, xl = [], yl = { l: [], r: [] }, rng = { l: [0, 1], r: [0, 1] }, bands = [], flags = [], pad = [34, 36, 8, 18] }) {
  const [pl, pr, pt, pb] = pad, iw = w - pl - pr, ih = h - pt - pb;
  const y = (v, ax) => pt + ih - (v - rng[ax][0]) / (rng[ax][1] - rng[ax][0]) * ih;
  let s = `<svg width="${w}" height="${h}" viewBox="0 0 ${w} ${h}">`;
  for (const [v, t] of yl.l) s += `<line x1="${pl}" x2="${w - pr}" y1="${y(v, 'l')}" y2="${y(v, 'l')}" stroke="#1f2e42"/><text x="${pl - 5}" y="${y(v, 'l') + 3}" text-anchor="end">${t}</text>`;
  for (const [v, t] of (yl.r || [])) s += `<text x="${w - pr + 5}" y="${y(v, 'r') + 3}">${t}</text>`;
  for (const [a, b, col, t] of bands) s += `<rect x="${pl + a * iw}" y="${pt}" width="${(b - a) * iw}" height="${ih}" fill="${col}" opacity=".10"/><text x="${pl + a * iw + 3}" y="${pt + 10}" style="fill:${col}">${t}</text>`;
  for (const [a, t] of xl) s += `<text x="${pl + a * iw}" y="${h - 4}" text-anchor="middle">${t}</text>`;
  for (const se of series) {
    const n = se.vals.length - 1, ax = se.axis || 'l';
    s += `<path d="${se.vals.map((v, i) => (i ? 'L' : 'M') + (pl + i / n * iw).toFixed(1) + ' ' + y(v, ax).toFixed(1)).join('')}" fill="none" stroke="${se.col}" stroke-width="${se.wd || 1.8}" stroke-linejoin="round" ${se.dash ? 'stroke-dasharray="4 3"' : ''}/>`;
  }
  for (const [a, col] of flags) s += `<line x1="${pl + a * iw}" x2="${pl + a * iw}" y1="${pt}" y2="${pt + ih}" stroke="${col}" stroke-dasharray="2 3" opacity=".7"/>`;
  return s + '</svg>';
}

/** A smooth made-up-free series: interpolate between real points [[share, value]] read off today's chart. */
function through(points, n = 60) {
  const out = [];
  for (let i = 0; i <= n; i++) {
    const t = i / n; let k = 0;
    while (k < points.length - 2 && points[k + 1][0] < t) k++;
    const [a, va] = points[k], [b, vb] = points[k + 1], f = b === a ? 0 : (t - a) / (b - a);
    out.push(va + (vb - va) * (f * f * (3 - 2 * f)));
  }
  return out;
}

/** The panel and its path line: crumbs [..., here], with Wide and close. */
function panelOpen(crumbs, { wide = true, width = 560, extraBtn = '' } = {}) {
  const c = crumbs.map((t, i) => `<span class="crumb ${i === crumbs.length - 1 ? 'here' : ''}">${t}</span>`).join('<span class="sep">›</span>');
  return `<div class="panel" style="width:${width}px"><div class="path"><div class="back">${icon('BACK', 14, C.soft)}</div>${c}<div class="grow"></div>${extraBtn}
    ${wide ? `<div class="btn">${icon('EXPAND', 13, C.soft)} Wide</div>` : ''}<div class="btn" style="padding:0 7px">${icon('CLOSE', 13, C.soft)}</div></div>`;
}

/** The mockup's dashed ring and number around an element, placed after layout so they never drift. */
function ringAround(id, n, pad = 4, numAt = 'tr') {
  if (document.fonts && !ringAround.ready) { document.fonts.ready.then(() => { ringAround.ready = true; ringAround(id, n, pad, numAt); }); return; }
  const r = document.getElementById(id).getBoundingClientRect();
  const nx = numAt.endsWith('r') ? r.right + pad - 11 : r.left - pad - 11, ny = numAt.startsWith('b') ? r.bottom + pad - 11 : r.top - pad - 11;
  document.body.insertAdjacentHTML('beforeend', outline(r.left - pad, r.top - pad, r.width + 2 * pad, r.height + 2 * pad) + num(nx, ny, n));
}
