// UX19C's mockups: the set's own pieces over frame.js - the panel's shell, the head, a door, the ladder, the docked card.
// Nothing here is the game's code, only its look. The icons below are new (the game has none for them yet), drawn in
// ui/Icons.java's outline style (Lucide, ISC: 24x24, a 2px stroke); the README lists them.
Object.assign(ICON, {
  RIGHT: 'm9 18 6-6-6-6',
  BACKC: 'm15 18-6-6 6-6',
  CALENDAR: 'M8 2v4 M16 2v4 M3 10h18 M5 4h14a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2z',
  ROLL: 'M3 12a9 9 0 0 1 9-9 9.75 9.75 0 0 1 6.74 2.74L21 8 M21 3v5h-5 M21 12a9 9 0 0 1-9 9 9.75 9.75 0 0 1-6.74-2.74L3 16 M8 16H3v5',
  LIFEBUOY: 'M2 12a10 10 0 1 0 20 0a10 10 0 1 0-20 0 M8 12a4 4 0 1 0 8 0a4 4 0 1 0-8 0 M4.93 4.93l4.24 4.24 M14.83 14.83l4.24 4.24 M14.83 9.17l4.24-4.24 M4.93 19.07l4.24-4.24',
  CEILING: 'M3 4h18 M12 20V9 M8 13l4-4 4 4',
  GLOBE: 'M2 12a10 10 0 1 0 20 0a10 10 0 1 0-20 0 M12 2a14.5 14.5 0 0 0 0 20 14.5 14.5 0 0 0 0-20 M2 12h20',
  CANDLES: 'M9 5v4 M9 15v4 M7 9h4v6H7z M17 3v3 M17 12v6 M15 6h4v6h-4z',
  PIE: 'M21 12A9 9 0 1 1 12 3v9z M15 2.5A9 9 0 0 1 21.5 9H15z',
  SEARCH: 'M3 11a8 8 0 1 0 16 0a8 8 0 1 0-16 0 M21 21l-4.3-4.3',
  SCALE_TIP: 'M12 3v18 M5 21h14 M3 7h18 M6 7l-3 7a3 3 0 0 0 6 0z M18 7l-3 5a3 3 0 0 0 6 0z',
  ARROW_IN: 'M12 3v12 M7 10l5 5 5-5 M5 21h14', ARROW_OUT: 'M12 21V9 M7 14l5-5 5 5 M5 3h14',
  THERMO: 'M14 4v10.54a4 4 0 1 1-4 0V4a2 2 0 0 1 4 0z',
  HANDSHAKE: 'M11 17l2 2a1 1 0 1 0 3-3 M14 14l2.5 2.5a1 1 0 1 0 3-3l-3.88-3.88a3 3 0 0 0-4.24 0l-.88.88a1 1 0 1 1-3-3l2.81-2.81a5.79 5.79 0 0 1 7.06-.87l.47.28a2 2 0 0 0 1.42.25L21 4 M21 3l1 11h-2 M3 3 2 14l6.5 6.5a1 1 0 1 0 3-3 M3 4h8',
  VAULT: 'M3 3h18v18H3z M12 8a4 4 0 1 0 0 8a4 4 0 1 0 0-8 M12 12h.01 M7 21v1 M17 21v1',
  PERCENT: 'M19 5 5 19 M6.5 4a2.5 2.5 0 1 0 0 5a2.5 2.5 0 1 0 0-5 M17.5 15a2.5 2.5 0 1 0 0 5a2.5 2.5 0 1 0 0-5',
  LAYERS: 'M12 2 2 7l10 5 10-5z M2 17l10 5 10-5 M2 12l10 5 10-5',
  MAPTINT: 'M14.1 6.3 9.9 4.2a2 2 0 0 0-1.8 0L3.6 6.4A1 1 0 0 0 3 7.3v12.1a1 1 0 0 0 1.4.9l3.7-1.9a2 2 0 0 1 1.8 0l4.2 2.1a2 2 0 0 0 1.8 0l4.5-2.2a1 1 0 0 0 .6-.9V5.3a1 1 0 0 0-1.4-.9l-3.7 1.9a2 2 0 0 1-1.8 0z M9 4v15 M15 6v15',
});

const M = AREA.money, ML = '#a9d1ff', B = AREA.business, BL = '#d3c5fd', PE = AREA.people;
const GOOD = '#3fb950', WARN = '#e3b341', BAD = '#f85149', SOFT = '#9fb0c3', SPENT = '#5f7189';

/** The panel's shell: the path (the last crumb is here), Wide and the close; `tabs` is a row under the path; the body follows. */
function panel(crumbs, body, { wide = true, tabs = '', back = true, id = 'pnl' } = {}) {
  const path = crumbs.map((c, i) => `<span class="crumb ${i === crumbs.length - 1 ? 'here' : ''}">${c}</span>`).join('<span class="sep">›</span>');
  return `<div class="panel" id="${id}"><div class="path">${back ? `<div class="back">${icon('BACKC', 15, '#e6edf3')}</div>` : ''}${path}
    <span class="grow"></span>${wide ? `<span class="btn">${icon('EXPAND', 14)} Wide</span>` : ''}<span class="btn">${icon('CLOSE', 14)}</span></div>
    ${tabs}<div class="body">${body}</div></div>`;
}

/** The head: [label, value, line, tone, icon] each; `cols` how many abreast. */
function head(list, cols = list.length, id = '') {
  return `<div class="head" ${id ? `id="${id}"` : ''} style="grid-template-columns:repeat(${cols},1fr)">${list.map(([k, v, s, tone, ic]) =>
    `<div><div class="k">${ic ? icon(ic, 12, M) : ''}${k}</div><div class="v ${tone || ''}">${v}</div><div class="s">${s || ''}</div></div>`).join('')}</div>`;
}

/** A door: [icon, name, figure, line, colour, tone, extra html]. Compact (three or four abreast): the figure beside the icon, the name under. */
function door([ic, name, v, line, col = M, tone = '', extra = ''], compact = false, id = '') {
  const vc = tone === 'bad' ? 'bad' : tone === 'warn' ? 'warn' : '';
  const flag = tone === 'bad' || tone === 'warn' ? `<span class="flag" style="background:${tone === 'bad' ? BAD : WARN}"></span>` : '';
  const ib = `<div class="ib" style="background:${col}22">${icon(ic, 17, col)}</div>`;
  if (compact) return `<div class="door c ${tone}" ${id ? `id="${id}"` : ''}><div class="top">${ib}<div class="dv ${vc}" style="margin:0">${v}</div></div>${flag}
    <span class="chev">${icon('RIGHT', 14, SPENT)}</span><div class="dn" style="margin-top:5px">${name}</div><div class="dl">${line}</div>${extra}</div>`;
  return `<div class="door ${tone}" ${id ? `id="${id}"` : ''}><div class="top">${ib}<div class="dn">${name}</div></div>${flag}<span class="chev">${icon('RIGHT', 14, SPENT)}</span>
    <div class="dv ${vc}">${v}</div><div class="dl">${line}</div>${extra}</div>`;
}
function doors(list, cols = 2, id = '', compact = cols >= 3) {
  return `<div class="doors" ${id ? `id="${id}"` : ''} style="grid-template-columns:repeat(${cols},1fr)">${list.map(d => door(d, compact)).join('')}</div>`;
}

/** A sparkline over values, in a colour, with an optional last-point dot. */
function spark(vals, w = 120, h = 28, col = M, fill = true) {
  const lo = Math.min(...vals), hi = Math.max(...vals), sx = w / (vals.length - 1), sy = hi > lo ? (h - 4) / (hi - lo) : 0;
  const pts = vals.map((v, i) => [i * sx, h - 2 - (v - lo) * sy]);
  const d = pts.map((p, i) => (i ? 'L' : 'M') + p[0].toFixed(1) + ' ' + p[1].toFixed(1)).join(' ');
  const last = pts[pts.length - 1];
  return `<svg class="spark" width="${w}" height="${h}" viewBox="0 0 ${w} ${h}">${fill ? `<path d="${d} L${w} ${h} L0 ${h} Z" fill="${col}22"/>` : ''}
    <path d="${d}" fill="none" stroke="${col}" stroke-width="1.6" stroke-linejoin="round"/><circle cx="${last[0]}" cy="${last[1]}" r="2.6" fill="${col}"/></svg>`;
}

/** A gauge: fill share 0..1 in a colour, lines [[at 0..1, top label, bottom label]], the marker at `me`. */
function gauge(fill, col, lines = [], me = null) {
  return `<div class="gauge"><i style="width:${Math.max(0, Math.min(1, fill)) * 100}%;background:${col}"></i>
    ${lines.map(([at, t, b]) => `<span class="ln ${at <= .02 ? "l" : at >= .98 ? "r" : ""}" style="left:${at * 100}%">${t ? `<b>${t}</b>` : ''}${b ? `<em>${b}</em>` : ''}</span>`).join('')}
    ${me !== null ? `<span class="me" style="left:calc(${me * 100}% - 2px)"></span>` : ''}</div>`;
}

/** A small chip with an optional icon. */
function pchip(text, state = '', ic = null, sub = null) {
  return `<span class="pchip ${state}">${ic ? icon(ic, 13, state === 'on' ? M : SOFT) : ''}${text}${sub ? `<small>${sub}</small>` : ''}</span>`;
}

/** A row of the docked card: a word on the left, a figure on the right, a line under. */
function qrow(k, v, sub = '', cls = '') {
  return `<div class="qrow"><div class="qk">${k}</div><div class="qv mono ${cls}">${v}</div>${sub ? `<div class="qs">${sub}</div>` : ''}</div>`;
}

/** A list row: [icon or null, colour, name, line, figure, figure's line, tone]. */
function lrow([ic, col, name, line, v, vline = '', tone = ''], first = false) {
  return `<div class="lrow ${first ? 'first' : ''}">${ic ? `<div class="ib" style="width:26px;height:26px;border-radius:7px;display:grid;place-items:center;background:${col}22;flex:none">${icon(ic, 15, col)}</div>` : ''}
    <div class="ln">${name}${line ? `<small>${line}</small>` : ''}</div><div class="lv ${tone}">${v}${vline ? `<small>${vline}</small>` : ''}</div></div>`;
}

/** The mockup's ring and number around what a selector finds, measured once laid out (UX15's). */
function ringAt(sel, n, pad = 5, side = 'right') {
  const els = [...document.querySelectorAll(sel)];
  if (!els.length) return;
  const r = els.map(e => e.getBoundingClientRect()).reduce((a, b) => ({ left: Math.min(a.left, b.left), top: Math.min(a.top, b.top),
    right: Math.max(a.right, b.right), bottom: Math.max(a.bottom, b.bottom) }));
  const x = r.left - pad, y = r.top - pad, w = r.right - r.left + 2 * pad, h = r.bottom - r.top + 2 * pad;
  document.body.insertAdjacentHTML('beforeend', outline(x, y, w, h) + num(side === 'right' ? x + w - 11 : x - 11, y - 11, n));
}

/** Place every ring once the fonts are in: [[selector, n, pad, side]]. */
function rings(list) { document.fonts.ready.then(() => list.forEach(a => ringAt(...a))); }

/** The game's money in short, as Money.money() writes it (k, M, B, T). */
function money(x, cur = '$') {
  const a = Math.abs(x), s = x < 0 ? '-' : '';
  const f = (v, u) => (v >= 100 ? v.toFixed(0) : v >= 10 ? v.toFixed(1) : v.toFixed(2)).replace(/\.0+$/, '') + u;
  return s + cur + (a >= 1e12 ? f(a / 1e12, 'T') : a >= 1e9 ? f(a / 1e9, 'B') : a >= 1e6 ? f(a / 1e6, 'M') : a >= 1e3 ? f(a / 1e3, 'k') : a.toFixed(0));
}

/** The Bank's switch: the commercial bank, the central bank, and the bond market moved from Finances; `on` is which is shown. */
function bankSwitch(on = 0, id = 's0') {
  const P = [['BANK', 'The commercial bank'], ['COLUMNS', 'The central bank'], ['CANDLES', 'The bond market']];
  return `<div id="${id}" class="seg" style="margin-bottom:-2px">${P.map(([ic, n], i) => `<div class="${i === on ? 'on' : ''}">${icon(ic, 14, i === on ? ML : SOFT)}&nbsp; ${n}</div>`).join('')}</div>`;
}

/**
 * An accounting statement, the Statement view: its title block, the column heads, and rows [kind, label, ...figures].
 * Kinds: h a head, l a line, n a line at nothing (left off, as today's StatementView.nil does, unless `every`, then
 * dimmed), g a group's total, s a subtotal, t a total, m a memo line, r NOT ACCOUNTED FOR. Figures are in the
 * statement's unit: a negative prints in brackets, nothing as a dash; a string prints as it is.
 */
function stmt({ who, title, when, unit, cols, rows, every = false, dp = 1, widths = null, id = '' }) {
  const W = widths || cols.map(() => 76);
  const f = v => v === null || v === undefined ? '' : typeof v === 'string' ? v
    : Math.abs(v) < Math.pow(10, -dp) / 2 ? '–'
    : (v < 0 ? '(' : '') + Math.abs(v).toLocaleString('en-US', { minimumFractionDigits: dp, maximumFractionDigits: dp }) + (v < 0 ? ')' : '');
  const grid = `grid-template-columns:1fr ${W.map(w => w + 'px').join(' ')}`;
  const body = rows.filter(r => every || r[0] !== 'n').map(([k, label, ...v]) =>
    `<div class="st ${k}" style="${grid}"><span>${label}</span>${v.map(x => `<span class="mono">${f(x)}</span>`).join('')}</div>`).join('');
  return `<div class="stmt" ${id ? `id="${id}"` : ''}><div class="sth"><b>${who}</b> · ${title}<small>${when} · ${unit}</small></div>
    <div class="st cols" style="${grid}"><span></span>${cols.map(c => `<span>${c}</span>`).join('')}</div>${body}</div>`;
}

/* The Sankey: UX24's drawer in the mockups' terms (docs/queue/UX24.md). Nodes by key, in columns; links between them,
   each a figure from the model, never negative. A node is as tall as the larger of what comes in and what goes out, and
   the check (SankeyCheck) is that every node between the ends has the two equal. A closing band (a surplus, a loss, an
   allowance: a figure that is the difference) is outlined and hatched, not filled. Labels sit outside the first and last
   columns and to the right of the others, unless a node says side 'l' or 'r'. */
function sankey({ id = 'sk', w = 520, h = 300, top = 22, bottom = 4, nodeW = 10, gap = 9, colX, cols = [], nodes, links, fmt = v => v.toFixed(1), min = 1.5, lw = 150 }) {
  const N = {};
  nodes.forEach(n => N[n.k] = Object.assign({ ins: 0, outs: 0 }, n));
  links.forEach(l => { N[l.f].outs += l.v; N[l.t].ins += l.v; });
  Object.values(N).forEach(n => n.v = Math.max(n.ins, n.outs));
  const ncol = Math.max(...nodes.map(n => n.col)) + 1;
  const byCol = [...Array(ncol)].map((_, c) => nodes.filter(n => n.col === c).map(n => N[n.k]));
  const room = h - top - bottom;
  const scale = Math.min(...byCol.filter(c => c.length).map(c => (room - gap * (c.length - 1)) / c.reduce((s, n) => s + n.v, 0)));
  const hOf = v => Math.max(min, v * scale);
  byCol.forEach(c => {
    const tall = c.reduce((s, n) => s + hOf(n.v), 0) + gap * (c.length - 1);
    let y = top + (c[0] && c[0].align === 'top' ? 0 : (room - tall) / 2);
    c.forEach(n => { n.x = colX[n.col]; n.y = y + (n.dy0 || 0); n.hh = hOf(n.v); n.oy = n.y; n.iy = n.y; y = n.y + n.hh + gap; });
  });
  const defs = `<defs><pattern id="hz${id}" width="6" height="6" patternUnits="userSpaceOnUse" patternTransform="rotate(45)"><rect width="6" height="6" fill="rgba(159,176,195,.06)"/><line x1="0" y1="0" x2="0" y2="6" stroke="rgba(159,176,195,.45)" stroke-width="1.4"/></pattern></defs>`;
  const rib = links.map(l => {
    const a = N[l.f], b = N[l.t];
    const ta = Math.max(min, l.v * scale), x1 = a.x + nodeW, x2 = b.x, a0 = a.oy, b0 = b.iy, xm = (x1 + x2) / 2;
    a.oy += ta; b.iy += ta;
    const d = `M${x1},${a0} C${xm},${a0} ${xm},${b0} ${x2},${b0} L${x2},${b0 + ta} C${xm},${b0 + ta} ${xm},${a0 + ta} ${x1},${a0 + ta} Z`;
    const c = l.c || (a.closing || a.col > 0 ? b.c : a.c) || M;
    return l.closing || a.closing || b.closing
      ? `<path d="${d}" fill="url(#hz${id})" stroke="${SOFT}" stroke-width="1" stroke-dasharray="3 3" opacity=".95"/>`
      : `<path d="${d}" fill="${c}" opacity="${l.o || .34}"/>`;
  }).join('');
  const box = Object.values(N).map(n => n.closing
    ? `<rect x="${n.x + .5}" y="${n.y + .5}" width="${nodeW - 1}" height="${Math.max(1, n.hh - 1)}" fill="url(#hz${id})" stroke="${SOFT}" stroke-dasharray="3 2"/>`
    : `<rect x="${n.x}" y="${n.y}" width="${nodeW}" height="${n.hh}" rx="2" fill="${n.c || M}"/>`).join('');
  const lab = Object.values(N).filter(n => n.label !== '').map(n => {
    const side = n.side || (n.col === 0 ? 'l' : 'r');
    const pos = side === 'l' ? `right:${w - n.x + 6}px;text-align:right` : side === 'c' ? `left:${n.x + nodeW / 2}px;transform:translate(-50%,-50%);text-align:center;white-space:nowrap`
      : `left:${n.x + nodeW + 6}px`;
    const y = n.y + n.hh / 2 + (n.dy || 0);
    return `<div class="skl${n.closing ? ' cl' : ''}${side === 'c' || n.halo ? ' halo' : ''}" style="${pos};top:${y}px;max-width:${n.lw || lw}px">
      <div class="${side}">${n.ic ? icon(n.ic, 12, n.closing ? SOFT : n.c) : ''}<span>${n.label} <b class="mono">${n.fig || fmt(n.v)}</b>${n.sub ? `<small>${n.sub}</small>` : ''}</span></div></div>`;
  }).join('');
  const heads = cols.map(([x, t, al = 'left']) => `<div class="skh" style="left:${x}px;text-align:${al};${al === 'right' ? 'transform:translateX(-100%)' : al === 'center' ? 'transform:translateX(-50%)' : ''}">${t}</div>`).join('');
  return `<div class="sk" id="${id}" style="width:${w}px;height:${h}px"><svg width="${w}" height="${h}">${defs}${rib}${box}</svg>${heads}${lab}</div>`;
}
