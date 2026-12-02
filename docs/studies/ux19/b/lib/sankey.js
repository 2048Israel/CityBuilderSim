// UX19B's Sankey for the mockups: columns of nodes, bands as wide as their figures.
// sankey({w, h, x: [column x...], nodeW, gap, minPx, align, nodes, links}) returns an <svg>.
//   nodes: {id, col, color, label, sub, side: 'l' | 'r' | 't' | 'b' | '', bold, v (else the larger of in and out), dy (a push down, px)}
//   links: {s, t, v, color, faint, abroad, closing, unknown}; a node takes abroad, closing and unknown too
// A band is v * k pixels wide, k one scale for the whole drawing (the fullest column fills h);
// a band under minPx is drawn at minPx and labelled, so the hairlines are seen. The game's drawer is UX24's (UX19C).
function sankey(o) {
  const nw = o.nodeW || 9, gap = o.gap || 8, minPx = o.minPx || 1.6, H = o.h, W = o.w;
  const N = {}; o.nodes.forEach((n, i) => { N[n.id] = Object.assign({ ins: [], outs: [], i }, n); });
  o.links.forEach(l => { N[l.s].outs.push(l); N[l.t].ins.push(l); });
  const sum = a => a.reduce((s, l) => s + l.v, 0);
  Object.values(N).forEach(n => { n.val = n.v != null ? n.v : Math.max(sum(n.ins), sum(n.outs)); });
  const cols = {}; Object.values(N).forEach(n => (cols[n.col] = cols[n.col] || []).push(n));
  Object.values(cols).forEach(c => c.sort((a, b) => a.i - b.i));
  const k = Math.min(...Object.values(cols).map(c => (H - gap * (c.length - 1) - c.reduce((s, n) => s + (n.dy || 0), 0)) / sum(c.map(n => ({ v: n.val })))));
  Object.entries(cols).forEach(([ci, c]) => {
    const tot = c.reduce((s, n) => s + Math.max(minPx, n.val * k), 0) + gap * (c.length - 1) + c.reduce((s, n) => s + (n.dy || 0), 0);
    let y = o.align === 'top' ? (o.y0 || 0) : (H - tot) / 2;
    c.forEach(n => { y += n.dy || 0; n.x = o.x[ci]; n.y = y; n.h = Math.max(minPx, n.val * k); y += n.h + gap; });
  });
  // Bands leave a node in the order of their targets and arrive in the order of their sources.
  Object.values(N).forEach(n => {
    n.outs.sort((a, b) => N[a.t].y - N[b.t].y); n.ins.sort((a, b) => N[a.s].y - N[b.s].y);
    let y = n.y; n.outs.forEach(l => { l.sy = y; y += l.v * k; });
    y = n.y; n.ins.forEach(l => { l.ty = y; y += l.v * k; });
  });
  let defs = '', bands = '', rects = '', labels = '';
  const hatch = c => { const id = 'h' + c.replace(/[^0-9a-z]/gi, ''); if (!defs.includes(id)) defs += `<pattern id="${id}" width="6" height="6" patternUnits="userSpaceOnUse" patternTransform="rotate(45)"><rect width="6" height="6" fill="${c}22"/><rect width="2.4" height="6" fill="${c}88"/></pattern>`; return `url(#${id})`; };
  // UX24's grammar (UX19C): a flow abroad hatched, a closing (a difference: a profit, what was kept, what the plant added)
  // outlined, and here, in the mockups only, a flow the model does not record dashed and faint.
  const paint = (e, c, node) => e.abroad ? `fill="${hatch(c)}"${node ? ` stroke="${c}" stroke-width=".8"` : ''}`
    : e.closing ? `fill="${c}" fill-opacity="${node ? .3 : .14}" stroke="${c}" stroke-width="1"`
    : e.unknown ? `fill="#9fb0c3" fill-opacity="${node ? .25 : .08}" stroke="#9fb0c3" stroke-width=".9" stroke-dasharray="3 2"`
    : `fill="${c}"${node ? '' : ` fill-opacity="${e.faint ? .2 : .42}"`}`;
  o.links.forEach(l => {
    const a = N[l.s], b = N[l.t], w = Math.max(minPx, l.v * k), x0 = a.x + nw, x1 = b.x, xm = (x0 + x1) / 2;
    const s0 = l.sy + (l.v * k - w) / 2, t0 = l.ty + (l.v * k - w) / 2, c = l.color || a.color;
    bands += `<path d="M${x0} ${s0}C${xm} ${s0} ${xm} ${t0} ${x1} ${t0}L${x1} ${t0 + w}C${xm} ${t0 + w} ${xm} ${s0 + w} ${x0} ${s0 + w}Z" ${paint(l, c)}/>`;
  });
  // Labels beside their node, pushed apart where small nodes crowd (the same side of one column).
  const groups = {};
  Object.values(N).forEach(n => {
    rects += `<rect x="${n.x}" y="${n.y}" width="${nw}" height="${n.h}" rx="1.5" ${paint(n, n.color, true)}/>`;
    if (!n.label) return;
    n.lines = n.sub ? 2 : 1; n.want = n.y + n.h / 2;
    (groups[n.col + (n.side || 'r')] = groups[n.col + (n.side || 'r')] || []).push(n);
  });
  Object.values(groups).forEach(g => {
    g.sort((a, b) => a.want - b.want);
    const hh = n => n.lines * 12 + 2;
    g.forEach((n, i) => { n.ly = n.want - hh(n) / 2; if (i && n.ly < g[i - 1].ly + hh(g[i - 1])) n.ly = g[i - 1].ly + hh(g[i - 1]); });
    for (let i = g.length - 1; i >= 0; i--) { const lim = i === g.length - 1 ? H - hh(g[i]) : g[i + 1].ly - hh(g[i]); if (g[i].ly > lim) g[i].ly = lim; }
    g.forEach(n => {
      const side = n.side || 'r';
      let tx, anc, ty = n.ly + 10;
      // A label pushed off its node is tied to it by a short leader.
      const off = Math.abs(n.ly + hh(n) / 2 - n.want) > 5, lead = off ? 7 : 0, my = n.ly + 6;
      if (side === 'l') { tx = n.x - 5 - lead; anc = 'end'; if (off) labels += `<path d="M${n.x - 1} ${n.want}L${n.x - 7} ${my}" stroke="#9fb0c3" stroke-width=".8" fill="none"/>`; }
      else if (side === 'r') { tx = n.x + nw + 5 + lead; anc = 'start'; if (off) labels += `<path d="M${n.x + nw + 1} ${n.want}L${n.x + nw + 7} ${my}" stroke="#9fb0c3" stroke-width=".8" fill="none"/>`; }
      else { tx = n.x + nw / 2; anc = 'middle'; ty = side === 't' ? n.y - 6 - (n.lines - 1) * 12 : n.y + n.h + 13; }
      // A named sector, good or buyer wears its icon, between its node and its words.
      if (n.ic && (side === 'l' || side === 'r')) {
        const ix = side === 'l' ? tx - 12 : tx;
        labels += icon(n.ic, 12, n.icColor || n.color).replace('<svg class="i"', `<svg class="i" x="${ix}" y="${n.ly}"`);
        tx = side === 'l' ? tx - 16 : tx + 16;
      }
      labels += `<text x="${tx}" y="${ty}" text-anchor="${anc}" class="skl${n.bold ? ' b' : ''}">${n.label}</text>`;
      if (n.sub) labels += `<text x="${tx}" y="${ty + 12}" text-anchor="${anc}" class="sks">${n.sub}</text>`;
    });
  });
  return `<svg class="sankey" width="${W}" height="${H}" viewBox="0 ${o.top || 0} ${W} ${H}" style="overflow:visible;display:block"><defs>${defs}</defs>
    <style>.sankey text{paint-order:stroke;stroke:#152130;stroke-width:3px;stroke-linejoin:round}.skl{font:500 10.5px Plex,sans-serif;fill:#dbe4ee}.skl.b{font-weight:700;fill:#fff}.sks{font:10px PlexMono,monospace;fill:#9fb0c3}</style>
    ${bands}${rects}${labels}</svg>`;
}
