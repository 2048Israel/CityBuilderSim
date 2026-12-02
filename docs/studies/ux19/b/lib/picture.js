// UX19E: a sector's own picture in IndustryPicture's look ("THE STEELWORKS THIS MONTH"), for the mockups only.
// works(o) returns an <svg>: the feeds | ranks of its works | the tank of what it made | who took it, one scale,
// a band under minPx drawn at minPx (the sums untouched). The game's layout is IndustryPicture's, on UX24's painter.
//   o: { w, h, top, minPx, cols: { key: { x, kind: 'src' | 'unit' | 'tank' | 'take', w } }, roof, nodes, links }
//   nodes: { id, col, v (else the larger of its ins and outs), color, hatched, dashed, label, sub, subTone, fig, ic, words: [..] }
//   links: { s, t, v, color, hatched, dashed }
const PIC = { ground: '#152130', cap: '#101924', frame: '#3a4f6a', unitFill: '#1b2a3d', unitEdge: '#4a6283',
  text: '#e6edf3', t2: '#a9b8c9', t3: '#8496ab', hot: '#e3b341', imp: '#e8875f', onBand: '#0b1118' };

function picHatch(state, c) {
  const id = 'ph' + c.replace(/[^0-9a-z]/gi, '');
  if (!state.defs.includes(id)) state.defs += `<pattern id="${id}" width="7" height="7" patternUnits="userSpaceOnUse" patternTransform="rotate(45)"><rect width="7" height="7" fill="${c}33"/><rect width="3" height="7" fill="${c}"/></pattern>`;
  return `url(#${id})`;
}

function picRoof(kind, x, y, w) {
  // The roof over the tank (IndustryPicture's roofs, the spec's 2.13): a works' stack, a mill's saw-tooth, a shop's awning, a kitchen's hood.
  const s = `fill="${PIC.cap}" stroke="${PIC.frame}" stroke-width="1"`;
  if (kind === 'mill') {
    let d = `M${x} ${y}`; const n = 5, step = w / n;
    for (let i = 0; i < n; i++) d += `L${x + i * step} ${y - 16}L${x + (i + 1) * step} ${y}`;
    return `<path d="${d}Z" ${s}/>`;
  }
  if (kind === 'furnace') return `<path d="M${x} ${y}L${x + 10} ${y - 14}L${x + w - 10} ${y - 14}L${x + w} ${y}Z" ${s}/><rect x="${x + w / 2 - 9}" y="${y - 34}" width="18" height="20" ${s}/><path d="M${x + w / 2} ${y - 46}c3 4 3 7 0 9c-3-2-3-5 0-9Z" fill="#ffb454"/>`;
  if (kind === 'shop') {
    let d = ''; const n = 6, step = w / n;
    for (let i = 0; i < n; i++) d += `<path d="M${x + i * step} ${y - 14}h${step}v8a${step / 2} 5 0 0 1 ${-step} 0Z" fill="${i % 2 ? PIC.cap : '#2a3b52'}" stroke="${PIC.frame}" stroke-width=".8"/>`;
    return `<path d="M${x - 4} ${y - 14}L${x + 6} ${y - 26}L${x + w - 6} ${y - 26}L${x + w + 4} ${y - 14}Z" ${s}/>` + d;
  }
  if (kind === 'kitchen') return `<path d="M${x} ${y}L${x + 18} ${y - 16}L${x + w - 18} ${y - 16}L${x + w} ${y}Z" ${s}/><rect x="${x + w - 40}" y="${y - 32}" width="14" height="16" ${s}/><path d="M${x + w - 36} ${y - 36}q3-5 0-9M${x + w - 30} ${y - 36}q3-5 0-9" stroke="${PIC.t3}" stroke-width="1.2" fill="none"/>`;
  return `<path d="M${x} ${y}L${x + 10} ${y - 12}L${x + w - 10} ${y - 12}L${x + w} ${y}Z" ${s}/>`;
}

function works(o) {
  const W = o.w, H = o.h, top = o.top ?? 64, pad = 6, minPx = o.minPx ?? 1.5;
  const st = { defs: '' };
  const N = {}; o.nodes.forEach((n, i) => { N[n.id] = Object.assign({ ins: [], outs: [], i }, n); });
  o.links.forEach(l => { N[l.s].outs.push(l); N[l.t].ins.push(l); });
  const sum = a => a.reduce((s, l) => s + l.v, 0);
  Object.values(N).forEach(n => { n.val = n.v != null ? n.v : Math.max(sum(n.ins), sum(n.outs)); });
  const cols = {}; Object.values(N).forEach(n => (cols[n.col] = cols[n.col] || []).push(n));
  Object.values(cols).forEach(c => c.sort((a, b) => a.i - b.i));
  const kindOf = c => o.cols[c].kind;
  const gapOf = c => ({ src: 22, unit: 46, tank: 0, take: 14 })[kindOf(c)];
  const headOf = c => kindOf(c) === 'tank' ? 50 : kindOf(c) === 'unit' ? 46 : 0;
  const room = H - top - pad * 2;
  const k = Math.min(...Object.entries(cols).map(([c, l]) => (room - headOf(c) - gapOf(c) * (l.length - 1)) / sum(l.map(n => ({ v: n.val })))));
  works.k = k;   // px per unit of the ribbons, for the card's scale line
  Object.entries(cols).forEach(([c, l]) => {
    const tot = l.reduce((s, n) => s + Math.max(minPx, n.val * k), 0) + gapOf(c) * (l.length - 1) + headOf(c);
    let y = top + pad + (room - tot) / 2 + headOf(c);
    l.forEach(n => { n.x = o.cols[c].x; n.w = o.cols[c].w || 12; n.y = y; n.h = Math.max(minPx, n.val * k); y += n.h + gapOf(c); });
  });
  Object.values(N).forEach(n => {
    n.outs.sort((a, b) => N[a.t].y - N[b.t].y || N[a.t].i - N[b.t].i); n.ins.sort((a, b) => N[a.s].y - N[b.s].y || N[a.s].i - N[b.s].i);
    let y = n.y; n.outs.forEach(l => { l.sy = y; y += l.v * k; });
    y = n.y; n.ins.forEach(l => { l.ty = y; y += l.v * k; });
  });
  let bands = '', rects = '', labels = '';
  o.links.forEach(l => {
    const a = N[l.s], b = N[l.t], w = Math.max(minPx, l.v * k), x0 = a.x + a.w, x1 = b.x, xm = (x0 + x1) / 2;
    const s0 = l.sy + (l.v * k - w) / 2, t0 = l.ty + (l.v * k - w) / 2, c = l.color || a.color;
    const fill = l.hatched ? `fill="${picHatch(st, c)}" fill-opacity=".95"` : l.closing ? `fill="${c}" fill-opacity=".13" stroke="${c}" stroke-width="1"` : l.dashed ? `fill="#9fb0c3" fill-opacity=".08" stroke="#9fb0c3" stroke-width=".9" stroke-dasharray="3 2"` : `fill="${c}" fill-opacity=".5"`;
    bands += `<path d="M${x0} ${s0}C${xm} ${s0} ${xm} ${t0} ${x1} ${t0}L${x1} ${t0 + w}C${xm} ${t0 + w} ${xm} ${s0 + w} ${x0} ${s0 + w}Z" ${fill}/>`;
  });
  // The tank: its frame and roof around its bands.
  Object.entries(cols).filter(([c]) => kindOf(c) === 'tank').forEach(([c, l]) => {
    const y0 = l[0].y, y1 = l[l.length - 1].y + l[l.length - 1].h, x = l[0].x, w = l[0].w;
    rects += `<rect x="${x - 3}" y="${y0 - 3}" width="${w + 6}" height="${y1 - y0 + 6}" rx="2" fill="${PIC.cap}" stroke="${PIC.frame}"/>` + picRoof(o.roof, x - 3, y0 - 3, w + 6);
    rects += `<path d="M${x + 6} ${y1 + 3}v5h${w - 12}v-5" fill="none" stroke="${PIC.frame}"/>`;
  });
  const txt = (x, y, s, cls, anc = 'start', fill = '') => `<text x="${x}" y="${y}" text-anchor="${anc}" class="${cls}"${fill ? ` style="fill:${fill}"` : ''}>${s}</text>`;
  const groups = {};
  Object.values(N).forEach(n => {
    const kd = kindOf(n.col);
    if (kd === 'unit') {
      rects += `<rect x="${n.x}" y="${n.y}" width="${n.w}" height="${n.h}" rx="3" fill="${PIC.unitFill}" stroke="${n.dashed ? PIC.t3 : PIC.unitEdge}"${n.dashed ? ' stroke-dasharray="4 3"' : ''}/>`;
      if (n.ic && n.h > 22) rects += icon(n.ic, 13, PIC.t2).replace('<svg class="i"', `<svg class="i" x="${n.x + n.w / 2 - 6.5}" y="${n.y + n.h / 2 - 6.5}"`);
      (n.words || []).forEach((wd, i) => { labels += txt(n.x, n.y - 34 + i * 13, wd, i ? (i === 2 ? 'pw3' : 'pw2') : 'pw1', 'start', i === 2 && n.gateTone ? n.gateTone : ''); });
    } else if (kd === 'tank') {
      rects += n.closing ? `<rect x="${n.x + .5}" y="${n.y + .5}" width="${n.w - 1}" height="${n.h - 1}" fill="${n.color}" fill-opacity=".1" stroke="${n.color}" stroke-dasharray="4 3"/>`
        : `<rect x="${n.x}" y="${n.y}" width="${n.w}" height="${n.h}" fill="${n.color}" fill-opacity=".9"/>`;
      const bt = n.closing ? ` style="fill:${PIC.t2}"` : '';
      if (n.h >= 12) labels += `<text x="${n.x + 7}" y="${n.y + n.h / 2 + 4}" class="pband"${bt}>${n.label}</text><text x="${n.x + n.w - 7}" y="${n.y + n.h / 2 + 4}" text-anchor="end" class="pband"${bt}>${n.fig || ''}</text>`;
    } else {
      rects += `<rect x="${n.x}" y="${n.y}" width="${n.w}" height="${n.h}" rx="1.5" ${n.hatched ? `fill="${picHatch(st, n.color)}" stroke="${n.color}" stroke-width=".8"` : n.closing ? `fill="${n.color}" fill-opacity=".3" stroke="${n.color}"` : n.dashed ? `fill="#9fb0c3" fill-opacity=".2" stroke="#9fb0c3" stroke-dasharray="3 2"` : `fill="${n.color}"`}/>`;
      if (!n.label) return;
      n.want = n.y + n.h / 2;
      (groups[n.col] = groups[n.col] || []).push(n);
    }
  });
  Object.entries(groups).forEach(([c, g]) => {
    g.sort((a, b) => a.want - b.want);
    const hh = 30;
    g.forEach((n, i) => { n.ly = n.want - hh / 2; if (i && n.ly < g[i - 1].ly + hh) n.ly = g[i - 1].ly + hh; });
    for (let i = g.length - 1; i >= 0; i--) { const lim = i === g.length - 1 ? H - hh : g[i + 1].ly - hh; if (g[i].ly > lim) g[i].ly = lim; }
    g.forEach(n => {
      const src = kindOf(c) === 'src', off = Math.abs(n.ly + hh / 2 - n.want) > 4;
      if (src) {
        const tx = n.x - 10;
        if (off) labels += `<path d="M${n.x - 1} ${n.want}L${tx + 4} ${n.ly + 10}" stroke="${PIC.t3}" stroke-width=".7" fill="none"/>`;
        if (n.ic) labels += icon(n.ic, 15, PIC.t2).replace('<svg class="i"', `<svg class="i" x="${o.iconX ?? 18}" y="${n.ly + 4}"`);
        labels += txt(tx, n.ly + 12, n.label, 'pl1', 'end') + txt(tx, n.ly + 25, n.sub || '', 'pl2', 'end');
      } else {
        const tx = n.x + n.w + 10;
        if (off) labels += `<path d="M${n.x + n.w + 1} ${n.want}L${tx - 4} ${n.ly + 10}" stroke="${PIC.t3}" stroke-width=".7" fill="none"/>`;
        if (n.ic) labels += icon(n.ic, 15, PIC.t2).replace('<svg class="i"', `<svg class="i" x="${tx}" y="${n.ly + 1}"`);
        labels += txt(tx + 21, n.ly + 12, n.label, 'pl1') + txt(tx + 21, n.ly + 25, n.sub || '', 'pl2') + txt(W - 8, n.ly + 12, n.fig || '', 'pfig', 'end');
      }
    });
  });
  (o.heads || []).forEach(h => { labels += txt(h.x, 20, h.t, 'phd', h.anc || 'start') + (h.s ? txt(h.x, 33, h.s, 'psub', h.anc || 'start') : ''); });
  if (o.power) labels += o.power;
  return `<svg class="pic" width="${W}" height="${H}" viewBox="0 0 ${W} ${H}" style="display:block;overflow:visible"><defs>${st.defs}</defs>
    <style>.pic text{font-family:Plex,sans-serif}.pl1{font-size:12px;fill:${PIC.text}}.pl2{font-size:10.5px;fill:${PIC.t3}}.pl2 .imp,.pw3 .imp{fill:${PIC.imp}}
    .pw1{font-size:11.5px;fill:${PIC.text}}.pw2{font-size:10.5px;fill:${PIC.t2}}.pw3{font-size:10.5px;fill:${PIC.t3}}
    .pband{font-size:11px;font-weight:700;fill:${PIC.onBand}}.pfig{font:500 11.5px PlexMono,monospace;fill:${PIC.text}}
    .phd{font-size:10px;font-weight:600;letter-spacing:.07em;fill:${PIC.t2};text-transform:uppercase}.psub{font-size:10.5px;fill:${PIC.t3}}</style>
    ${bands}${rects}${labels}</svg>`;
}

/** The strip under it, a cell each (O11's): a name, a bar of what each part took, and its rows. cells: { name, color, bar: [[share, color, hatched]], rows: [[k, v]] } */
function cells(list) {
  return `<div class="pcells">${list.map(c => `<div class="pcell"><div class="pch"><i style="background:${c.color}"></i>${c.name}</div>
    <div class="pbar">${c.bar.map(([s, col, h]) => `<i style="width:${(s * 100).toFixed(1)}%;background:${h ? `repeating-linear-gradient(135deg,${col} 0 3px,${col}33 3px 7px)` : col}"></i>`).join('')}</div>
    ${c.rows.map(([k, v]) => `<div class="prow"><span>${k}</span><b>${v}</b></div>`).join('')}</div>`).join('')}</div>`;
}
