// UX15's mockups: the borrow screen's own pieces - its icons and the figures every picture reads.
// The icons are drawn in ui/Icons.java's outline style (Lucide, ISC: 24x24, a 2px stroke); the game has none
// for the kinds of paper yet, so these are the proposal, each named for what it marks.
Object.assign(ICON, {
  BILL: 'M4 2v20l2-1 2 1 2-1 2 1 2-1 2 1 2-1 2 1V2l-2 1-2-1-2 1-2-1-2 1-2-1-2 1Z M16 8h-6a2 2 0 1 0 0 4h4a2 2 0 1 1 0 4H8 M12 17.5v-11',
  BOND: 'M15 12h-5 M15 8h-5 M19 17V5a2 2 0 0 0-2-2H4 M8 21h12a2 2 0 0 0 2-2v-1a1 1 0 0 0-1-1H11a1 1 0 0 0-1 1v1a2 2 0 1 1-4 0V5a2 2 0 1 0-4 0v2a1 1 0 0 0 1 1h3',
  SERIAL: 'M3 3v16a2 2 0 0 0 2 2h16 M8 17V5 M13 17V9 M18 17v-3',
  FIXED: 'M12 22V8 M5 12H2a10 10 0 0 0 20 0h-3 M12 2a3 3 0 1 0 0 6a3 3 0 1 0 0-6',
  FLOAT: 'M2 6c.6.5 1.2 1 2.5 1C7 7 7 5 9.5 5c2.6 0 2.4 2 5 2 2.5 0 2.5-2 5-2 1.3 0 1.9.5 2.5 1 M2 12c.6.5 1.2 1 2.5 1 2.5 0 2.5-2 5-2 2.6 0 2.4 2 5 2 2.5 0 2.5-2 5-2 1.3 0 1.9.5 2.5 1 M2 18c.6.5 1.2 1 2.5 1 2.5 0 2.5-2 5-2 2.6 0 2.4 2 5 2 2.5 0 2.5-2 5-2 1.3 0 1.9.5 2.5 1',
  LINKED: 'M10 13a5 5 0 0 0 7.54.54l3-3a5 5 0 0 0-7.07-7.07l-1.72 1.71 M14 11a5 5 0 0 0-7.54-.54l-3 3a5 5 0 0 0 7.07 7.07l1.71-1.71',
  CALL: 'M9 14 4 9l5-5 M4 9h10.5a5.5 5.5 0 0 1 5.5 5.5a5.5 5.5 0 0 1-5.5 5.5H11',
  HOME: 'M15 21v-8a1 1 0 0 0-1-1h-4a1 1 0 0 0-1 1v8 M3 10a2 2 0 0 1 .709-1.528l7-5.999a2 2 0 0 1 2.582 0l7 5.999A2 2 0 0 1 21 10v9a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z',
  GLOBE: 'M2 12a10 10 0 1 0 20 0a10 10 0 1 0-20 0 M12 2a14.5 14.5 0 0 0 0 20 14.5 14.5 0 0 0 0-20 M2 12h20',
  CLOCK: 'M2 12a10 10 0 1 0 20 0a10 10 0 1 0-20 0 M12 6v6l4 2',
  ZAP: 'M4 14a1 1 0 0 1-.78-1.63l9.9-10.2a.5.5 0 0 1 .86.46l-1.92 6.02A1 1 0 0 0 13 10h7a1 1 0 0 1 .78 1.63l-9.9 10.2a.5.5 0 0 1-.86-.46l1.92-6.02A1 1 0 0 0 11 14z',
  GAVEL: 'm14.5 12.5-8 8a2.119 2.119 0 1 1-3-3l8-8 M16 16l6-6 M8 8l6-6 M9 7l8 8 M21 11l-8-8',
  DOWN: 'm6 9 6 6 6-6', RIGHT: 'm9 18 6-6-6-6', UP: 'm18 15-6-6-6 6',
  SHIELD: 'M20 13c0 5-3.5 7.5-7.66 8.95a1 1 0 0 1-.67-.01C7.5 20.5 4 18 4 13V6a1 1 0 0 1 1-1c2 0 4.5-1.2 6.24-2.72a1.17 1.17 0 0 1 1.52 0C14.51 3.81 17 5 19 5a1 1 0 0 1 1 1z',
  SLIDERS: 'M21 4h-7 M10 4H3 M21 12h-9 M8 12H3 M21 20h-5 M12 20H3 M14 2v4 M8 10v4 M16 18v4',
  MINUS: 'M5 12h14', PLUS: 'M5 12h14 M12 5v14', CHECK: 'M20 6 9 17l-5-5',
});

/** The money colour, and its light, for the borrow screen's choices (ui/Palette's MONEY). */
const M = AREA.money, ML = '#a9d1ff';

/** A choice tile: an icon over its name and a line; on, spent (not on offer with the rest), or plain. */
function tile(ic, name, line, state = '', w = null) {
  const col = state === 'on' ? M : state === 'spent' ? '#5f7189' : '#9fb0c3';
  return `<div class="tile ${state}" ${w ? `style="width:${w}px"` : ''}>${icon(ic, 22, col)}<div class="tn">${name}</div><div class="tl">${line}</div></div>`;
}

/** A small chip with an optional icon. */
function pchip(text, state = '', ic = null, sub = null) {
  return `<span class="pchip ${state}">${ic ? icon(ic, 13, state === 'on' ? M : '#9fb0c3') : ''}${text}${sub ? `<small>${sub}</small>` : ''}</span>`;
}

/** The six terms of a bond, each with the fair yield the ask would sell at, the one asked lit: a small curve. */
function terms(list, on, h = 46) {
  const max = Math.max(...list.map(t => t[1]));
  return `<div class="terms">${list.map(([y, r]) => `<div class="term ${y === on ? 'on' : ''}">
    <div class="tr mono">${r.toFixed(2)}%</div><div class="tb" style="height:${Math.round(8 + (h - 8) * r / max)}px"></div><div class="ty">${y} y</div></div>`).join('')}</div>`;
}

/** A row of the quote: a word on the left, a figure on the right, a line under. */
function qrow(k, v, sub = '', cls = '') {
  return `<div class="qrow"><div class="qk">${k}</div><div class="qv mono ${cls}">${v}</div>${sub ? `<div class="qs">${sub}</div>` : ''}</div>`;
}

/** A before-and-after: from, an arrow, to. */
function moves(k, from, to, sub = '', cls = '') {
  return `<div class="qrow"><div class="qk">${k}</div><div class="qv mono"><span class="was">${from}</span> → <span class="${cls}">${to}</span></div>${sub ? `<div class="qs">${sub}</div>` : ''}</div>`;
}

/** The mockup's ring and number around what a selector finds, measured once laid out, so the labels follow the layout. */
function ringAt(sel, n, pad = 5, side = 'right') {
  const els = [...document.querySelectorAll(sel)];
  if (!els.length) return;
  const r = els.map(e => e.getBoundingClientRect()).reduce((a, b) => ({ left: Math.min(a.left, b.left), top: Math.min(a.top, b.top),
    right: Math.max(a.right, b.right), bottom: Math.max(a.bottom, b.bottom) }));
  const x = r.left - pad, y = r.top - pad, w = r.right - r.left + 2 * pad, h = r.bottom - r.top + 2 * pad;
  document.body.insertAdjacentHTML('beforeend', outline(x, y, w, h) + num(side === 'right' ? x + w - 11 : x - 11, y - 11, n));
}
