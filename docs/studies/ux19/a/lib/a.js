// UX19A's own pieces over UX1's kit (lib/frame.js): the redone People, Services and Government pages.
// Figures come from lib/figures.js (each traced in the README); these are only the drawing.

const P = AREA.people, PL = '#93e2da', MO = AREA.money, BU = AREA.building;
const ST = { good: '#3fb950', warn: '#e3b341', bad: '#f85149', none: '#5f7189', info: '#5aa9ff' };

/** A pane: x and width in window pixels; path is the crumbs; tabs and stabs the page's two rows; body its HTML. */
function pane({ x = 76, w = 560, top = null, h = null, path = [], wide = true, tabs = '', stabs = '', body = '', float = false, id = '', fade = true }) {
  const style = `left:${x}px;width:${w}px;` + (top !== null ? `top:${top}px;` : '') + (h !== null ? `height:${h}px;` : 'bottom:0;');
  const crumbs = path.map((c, i) => `<span class="crumb ${i === path.length - 1 ? 'here' : ''}">${c}</span>`).join('<span class="sep">›</span>');
  return `<div class="pane ${float ? 'float' : ''}" ${id ? `id="${id}"` : ''} style="${style}">
    <div class="path"><div class="back">${icon('BACK', 15, '#e6edf3')}</div>${crumbs}<span class="grow"></span>
      ${wide ? `<span class="btn">${icon('EXPAND', 13)} Wide</span>` : ''}<span class="btn">${icon('CLOSE', 13)}</span></div>
    ${tabs}${stabs}<div class="body">${body}</div>${fade ? '<div class="fade"></div>' : ''}</div>`;
}

/** The page tabs: [icon, word, sub, on, flag colour]. */
function ptabs(list, c = P) {
  return `<div class="ptabs" style="--c:${c}">${list.map(([ic, w, sub, on, flag]) =>
    `<div class="ptab ${on ? 'on' : ''}">${icon(ic, 19, on ? c : '#9fb0c3')}<div class="w">${w}${sub ? `<small>${sub}</small>` : ''}</div>
      ${flag ? `<span class="flag" style="background:${flag}"></span>` : ''}</div>`).join('')}</div>`;
}
function stabs(list, c = P) {
  return `<div class="stabs" style="--c:${c}">${list.map(([w, on, d]) => `<div class="${on ? 'on' : ''}">${d ? `<span class="d" style="background:${d}"></span>` : ''}${w}</div>`).join('')}</div>`;
}

/** The head: [k, big, small, sub] and the side figures [[k, v, small, cls]]. */
function hero(k, big, bigSmall, sub, side = [], c = P) {
  return `<div class="hero" style="--c:${c}"><div class="main"><div class="k">${k}</div><div class="big">${big}<small>${bigSmall}</small></div>
    <div class="s">${sub}</div></div>${side.length ? `<div class="side">${side.map(([sk, v, s, cls]) =>
    `<div><div class="k">${sk}</div><div class="v ${cls || ''}">${v}${s ? `<small>${s}</small>` : ''}</div></div>`).join('')}</div>` : ''}</div>`;
}

/** An alarm: level bad|warn|info, its icon, the figure, the line, the small line, the action [word, kind, icon]. */
function alarm(level, ic, fig, line, small, go) {
  const col = level === 'bad' ? '#ff8a80' : level === 'warn' ? '#e3b341' : '#a9d1ff';
  const action = go ? `<div class="go ${go[1] || ''}">${go[2] ? icon(go[2], 13, go[1] === 'build' ? '#f9bcd7' : '#9fb0c3') : ''}${go[0]} ›</div>` : '';
  return `<div class="alarm ${level}"><div class="ic">${icon(ic, 19, col)}</div><div class="t"><b>${fig}</b>${line}${small ? `<small>${small}</small>` : ''}</div>${action}</div>`;
}

/** A group: its icon, title, the aside at the right, and its content. */
function grp(ic, title, aside, content, c = P, id = '') {
  return `<div class="grp" ${id ? `id="${id}"` : ''} style="--c:${c}"><div class="gh"><span class="gi">${icon(ic, 14, c)}</span>${title}<span class="a">${aside || ''}</span></div>${content}</div>`;
}

/** Tiles in a row: [icon, word, figure, sub, cls, colour]. */
function tiles(list, cols = list.length) {
  return `<div class="tiles4" style="grid-template-columns:repeat(${cols},1fr)">${list.map(([ic, w, v, s, cls, col]) =>
    `<div class="tl ${cls || ''}"><div class="top">${icon(ic, 14, col || '#9fb0c3')}${w}</div><div class="v" ${col ? `style="color:${col}"` : ''}>${v}</div>${s ? `<div class="s">${s}</div>` : ''}</div>`).join('')}</div>`;
}

/** A track: share 0..1 of the bar filled in a colour, a mark at mk (0..1), and an optional second fill [from, to, colour]. */
function track(share, color, mk = null, extra = null) {
  const f = Math.max(0, Math.min(1, share));
  return `<div class="track">${extra ? `<i style="left:${extra[0] * 100}%;width:${(extra[1] - extra[0]) * 100}%;background:${extra[2]}"></i>` : ''}<i style="left:0;width:${f * 100}%;background:${color}"></i>${mk !== null ? `<span class="mk" style="left:calc(${mk * 100}% - 1px)"></span>` : ''}</div>`;
}
/** A stacked bar: [[share, colour]]. */
function stack(parts, h = 12) {
  return `<div class="stack" style="height:${h}px">${parts.map(([s, c]) => s > 0 ? `<i style="flex:${s};background:${c}"></i>` : '').join('')}</div>`;
}
function key(list) { return `<div class="key">${list.map(([w, c]) => `<span style="--c:${c}">${w}</span>`).join('')}</div>`; }

/** A row: icon, name, its small line, the bar's HTML, the figure, its small line, an extra cell. */
function r(ic, n, ns, bar, f, fs, x = '', col = '#9fb0c3') {
  return `<div class="r">${ic ? icon(ic, 15, col) : ''}<div class="n">${n}${ns ? `<small>${ns}</small>` : ''}</div><div class="b">${bar}</div>
    <div class="f">${f}${fs ? `<small>${fs}</small>` : ''}</div>${x ? `<div class="x">${x}</div>` : ''}</div>`;
}
function rows(list) { return `<div class="rows">${list.join('')}</div>`; }

function cp(text, cls = '') { return `<span class="cp ${cls}">${text}</span>`; }
function bfi(text = 'Build for it', small = '') { return `<span class="bfi">${icon('BUILD', 13, '#f9bcd7')}${text}${small ? ` <small>${small}</small>` : ''} ›</span>`; }
function lk(text) { return `<span class="lk">${text} ›</span>`; }
function seg2(list, on, c = P) { return `<span class="seg2" style="--c:${c}">${list.map(w => `<div class="${w === on ? 'on' : ''}">${w}</div>`).join('')}</span>`; }
function NEW() { return '<span class="newtag">NEW</span>'; }

/** A service card: ring [share, colour, text], icon, name, the line, the bar's HTML, the right column's HTML, level. */
function svc(rg, ic, name, line, bar, right, level = '', c = P, id = '') {
  return `<div class="svc ${level}" ${id ? `id="${id}"` : ''}>${ring(rg[0], 50, rg[1], rg[2], 5)}<div class="mid"><div class="nm">${icon(ic, 15, c)}${name}</div>
    <div class="ln">${line}</div>${bar || ''}</div><div class="rt">${right || ''}</div></div>`;
}

/** A small statement: [[label, figure, cls]], the last one the total if tot. */
function st(lines, tot = true) {
  return `<div class="st">${lines.map(([l, m, cls], i) => `<div class="l ${tot && i === lines.length - 1 ? 'tot' : ''}"><span>${l}</span><span class="m ${cls || ''}">${m}</span></div>`).join('')}</div>`;
}

/** A sparkline of the values, in a colour, w by h. */
function spark(vals, w = 120, h = 26, color = P, fill = true) {
  const lo = Math.min(...vals), hi = Math.max(...vals), span = hi - lo || 1;
  const pts = vals.map((v, i) => [i * w / (vals.length - 1), h - 2 - (v - lo) / span * (h - 4)]);
  const d = pts.map((p, i) => (i ? 'L' : 'M') + p[0].toFixed(1) + ' ' + p[1].toFixed(1)).join(' ');
  return `<svg width="${w}" height="${h}" viewBox="0 0 ${w} ${h}" style="flex:none;display:block">${fill ? `<path d="${d} L${w} ${h} L0 ${h}Z" fill="${color}22"/>` : ''}<path d="${d}" fill="none" stroke="${color}" stroke-width="1.6"/></svg>`;
}

/** The mockup's label naming a drawn sub-page. */
function subcap(x, y, text) { return `<div class="subcap" style="left:${x}px;top:${y}px">${text}</div>`; }

/** The ring outlines and numbers on what a note talks about, as UX15 drew them. */
function ringAt(sel, n, pad = 3) {
  const el = document.querySelector(sel); if (!el) return;
  const b = el.getBoundingClientRect();
  document.body.insertAdjacentHTML('beforeend', outline(b.left - pad, b.top - pad, b.width + 2 * pad, b.height + 2 * pad) + num(b.right - 10, b.top - 12, n));
}
function rowsT(list) { return `<div class="rows tight">${list.join("")}</div>`; }
Object.assign(ICON, { RIGHT: 'm9 18 6-6-6-6', LEFT: 'm15 18-6-6 6-6' });
/** The broke-to-hoarding scale, the marker at share 0..1 (UX19A's drawing of what the government holds). */
function wealthScale(at, label = 'broke') {
  return `<div style="position:relative;height:9px;border-radius:5px;margin-top:7px;background:linear-gradient(90deg,#f85149,#e3b341 30%,#3fb950 50%,#e3b341 72%,#f85149)">
    <span style="position:absolute;left:${at * 100}%;top:-4px;width:4px;height:17px;border-radius:2px;background:#fff;box-shadow:0 0 0 2px #0b1118"></span></div>
    <div class="row" style="justify-content:space-between;margin-top:3px;font-size:10px;color:#9fb0c3"><span style="color:#ff8a80;font-weight:600">${label}</span><span>lean</span><span>sound</span><span>rich</span><span>hoarding</span></div>`;
}

/* ----- a Sankey (UX19, 12-02 10:3x: "diagrams like sankey diagrams"). cols: [[{id, label, fig, sub, v, c, hatch, lab}]],
   links: [{s, t, v, c}]; one scale k for every column, so every width is its figure; a node too thin to see is drawn 2 px.
   align: {colIndex: nodeId} centres a column on that node of the column before it. Labels 'l' or 'r' of the node, pushed
   apart where they would touch, each on a backdrop so a band behind it still reads. ----- */
function sankey({ w = 520, h = 300, cols, links, gap = 6, nodeW = 10, padL = 0, padR = 0, padT = 6, align = {}, top = {} }) {
  const at = {}, n = cols.length, span = (w - padL - padR - nodeW) / (n - 1);
  const k = Math.min(...cols.map(c => (h - (c.length - 1) * gap) / c.reduce((a, d) => a + d.v, 0)));
  cols.forEach((col, i) => {
    const hs = col.map(d => Math.max(d.v * k, 2)), tot = hs.reduce((a, b) => a + b, 0) + (col.length - 1) * gap;
    let y = padT;
    if (align[i]) { const a = at[align[i]]; y = Math.max(padT, a.y + a.h / 2 - tot / 2); }
    else if (top[i] !== undefined) y = padT + top[i];
    col.forEach((d, j) => { at[d.id] = { ...d, x: padL + i * span, y, h: hs[j], col: i, so: 0, to: 0 }; y += hs[j] + gap; });
  });
  let svg = `<svg width="${w}" height="${h + padT * 2 + 24}" style="display:block;overflow:visible"><defs><pattern id="skh" width="6" height="6" patternUnits="userSpaceOnUse" patternTransform="rotate(45)"><rect width="3" height="6" fill="#5f7189"/></pattern></defs>`;
  for (const l of links) {
    const a = at[l.s], b = at[l.t], hh = Math.max(l.v * k, 1.2);
    const x0 = a.x + nodeW, x1 = b.x, xm = (x0 + x1) / 2, y0 = a.y + a.so, y1 = b.y + b.to;
    a.so += hh; b.to += hh;
    svg += `<path d="M${x0} ${y0} C${xm} ${y0} ${xm} ${y1} ${x1} ${y1} L${x1} ${y1 + hh} C${xm} ${y1 + hh} ${xm} ${y0 + hh} ${x0} ${y0 + hh} Z" fill="${l.hatch ? 'url(#skh)' : (l.c || a.c)}" opacity="${l.hatch ? .7 : .38}"/>`;
  }
  const labs = Object.values(at).map(d => ({ d, side: d.lab || (d.col === n - 1 ? 'r' : 'l'), y: d.y + d.h / 2 }));
  for (const side of ['l', 'r']) for (let i = 0; i < n; i++) {
    const g = labs.filter(o => o.d.col === i && o.side === side).sort((p, q) => p.y - q.y);
    for (let j = 1; j < g.length; j++) { const need = g[j - 1].d.sub ? 25 : 14; if (g[j].y - g[j - 1].y < need) g[j].y = g[j - 1].y + need; }
  }
  for (const d of Object.values(at)) svg += `<rect x="${d.x}" y="${d.y}" width="${nodeW}" height="${d.h}" rx="2" fill="${d.hatch ? 'url(#skh)' : d.c}"/>`;
  for (const o of labs) {
    if (o.side === 'b') {   // under the node, centred: for a node whose sides are both taken
      const d = o.d, cx = d.x + nodeW / 2, y = d.y + d.h + 13, tw = (d.label.length + (d.fig || '').length) * 6.1 + 12;
      svg += `<rect x="${cx - tw / 2}" y="${y - 10}" width="${tw}" height="${d.sub ? 27 : 15}" rx="3" fill="#0d141d" opacity=".82"/>`;
      svg += `<text x="${cx}" y="${y + 1.5}" text-anchor="middle" font-size="11.5" fill="#e6edf3">${d.label}${d.fig ? ` <tspan font-family="PlexMono" fill="${d.figC || '#e6edf3'}">${d.fig}</tspan>` : ''}</text>`;
      if (d.sub) svg += `<text x="${cx}" y="${y + 13.5}" text-anchor="middle" font-size="10" fill="#8b9bb0">${d.sub}</text>`;
      continue;
    }
    const d = o.d, r = o.side === 'r', x0 = r ? d.x + nodeW + 6 : d.x - 6, x = d.ic ? (r ? x0 + 16 : x0 - 16) : x0, anc = r ? 'start' : 'end', cy = d.y + d.h / 2;
    const tw = (d.label.length + (d.fig || '').length) * 6.1 + 12 + (d.ic ? 16 : 0), bx = r ? x0 - 3 : x0 - tw + 3;
    if (Math.abs(o.y - cy) > 3) svg += `<path d="M${r ? d.x + nodeW : d.x} ${cy} L${r ? x0 - 2 : x0 + 2} ${o.y}" stroke="#5f7189" stroke-width="1" fill="none"/>`;
    svg += `<rect x="${bx}" y="${o.y - 8}" width="${tw}" height="${d.sub ? 27 : 15}" rx="3" fill="#0d141d" opacity=".82"/>`;
    if (d.ic) svg += icon(d.ic, 12, d.icC || '#9fb0c3').replace('<svg ', `<svg x="${r ? x0 : x0 - 12}" y="${o.y - 6}" `);
    svg += `<text x="${x}" y="${o.y + 3.5}" text-anchor="${anc}" font-size="11.5" fill="#e6edf3">${d.label}${d.fig ? ` <tspan font-family="PlexMono" font-size="11.5" fill="${d.figC || '#e6edf3'}">${d.fig}</tspan>` : ''}</text>`;
    if (d.sub) svg += `<text x="${x}" y="${o.y + 15.5}" text-anchor="${anc}" font-size="10" fill="#8b9bb0">${d.sub}</text>`;
  }
  return svg + '</svg>';
}
