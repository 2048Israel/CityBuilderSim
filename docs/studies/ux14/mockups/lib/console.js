// UX14's mockups: the bottom console over UX1's frame (frame.js). Nothing here is the game's code, only its look.
// Every figure is the playtest city's at month 2,406 (1 June 2100), read from UX1's pictures of that run
// (%TEMP%\cbs-UX1-scratch\pics\playtest2400\, the run that drew lib/ground-city.png); the README names each picture.

const CW = 1152, CH = 110;          // the console: 60% of the 1920 px window, 110 px at its crown

/** The band's outline: straight sides, rounded shoulders, a shallow arc over the top. */
function shellPath(w, h = CH, e = 28, c = -8, r = 34) {
  return `M0,${h} V${e + r} Q0,${e} ${r},${e - 2} C${w * .3},${c} ${w * .7},${c} ${w - r},${e - 2} Q${w},${e} ${w},${e + r} V${h} Z`;
}

const chevron = (down, size = 18, col = '#e6edf3') =>
  `<svg class="i" width="${size}" height="${size}" viewBox="0 0 24 24" stroke="${col}" stroke-width="2.4"><path d="${down ? 'M6 9l6 6 6-6' : 'M6 15l6-6 6 6'}"/></svg>`;

/** The console unfolded at x, its left and right wings' HTML. */
function consoleAt(x, left, right, w = CW) {
  return `<div class="console" style="left:${x}px;width:${w}px">
    <svg class="shell" width="${w}" height="${CH}" viewBox="0 0 ${w} ${CH}"><path d="${shellPath(w)}"/></svg>
    <div class="seam"></div>
    <div class="wing l">${left}</div><div class="wing r">${right}</div>
    <div class="knob">${chevron(true)}</div></div>`;
}

/** The console folded: the knob on a small half-disc, the two wings' icons either side. */
function foldedAt(cx) {
  return `<div class="folded" style="left:${cx - 84}px">
    <svg width="168" height="40" viewBox="0 0 168 40"><path d="M0,40 V30 Q0,8 30,6 C60,2 108,2 138,6 Q168,8 168,30 V40 Z"/></svg>
    <div class="in">${icon('BUILD', 17, '#f9bcd7')}<div class="knob">${chevron(false, 16)}</div>${icon('FINANCES', 17, '#a9d1ff')}</div></div>`;
}

/* ----- quick build: Build's Overview (004-build-overview) and Construction's sites (019-construction-sites) ----- */

/** The advice's three picks, WHAT WOULD HELP MOST: [name, icon, how many, all in, what it does]. */
const PICKS = [
  ['Police Station', 'SAFETY', 2, '$347.4B', 'crime from 0.2× to 0.1× Canada’s'],
  ['Elementary School', 'EDUCATION', 21, '$2.4T', 'elementary from 0% to 124% served'],
  ['Community College', 'EDUCATION', 3, '$635.3B', 'college from 0% to 219% served']];
/** The city's own last orders, on site: [name, icon, share built, built of, time left]. */
const LAST = [['General Cargo Terminal', 'LORRY', .30, '0 of 1', '~10 mo'], ['Elevated Highway', 'ROADS', .53, '5 of 11', '~6 mo']];

function pickTile([name, ic, n], on = false) {
  return `<div class="qt ${on ? 'on' : ''}"><div class="sq">${icon(ic, 20, '#f9bcd7')}<b class="pp p">${n}</b></div><div class="nm">${name}</div></div>`;
}
function lastTile([name, ic, share]) {
  return `<div class="qt"><div class="sq">${icon(ic, 20, '#f9bcd7')}<span class="pct">${Math.round(share * 100)}%</span>
    <span class="prog"><i style="width:${share * 100}%"></i></span></div><div class="nm">${name}</div></div>`;
}
const moreTile = `<div class="qt more"><div class="sq">${icon('BUILD', 19, '#e6edf3')}</div><div class="nm" style="color:#e6edf3">More ›</div></div>`;

function quickBuild(on = '') {
  return `<div class="tiles">
    <div class="grp"><div class="cap" style="color:#f9bcd7">The advice <span>· all three ≈ $3.4T</span></div>
      <div class="tiles">${PICKS.map(p => pickTile(p, p[0] === on)).join('')}</div></div>
    <div class="vsep"></div>
    <div class="grp"><div class="cap">Your last <span>· on site</span></div><div class="tiles">${LAST.map(lastTile).join('')}</div></div>
    <div class="grp" style="margin-left:auto"><div class="cap">&nbsp;</div><div class="tiles">${moreTile}</div></div></div>`;
}

/* ----- money and debt: Finances (057), The book (062), The position (058), Government (053), Borrow (063) ----- */

const mf = (k, v, s) => `<div class="mf"><div class="k">${k}</div><div class="v">${v}</div><div class="s">${s}</div></div>`;

function moneyWing() {
  return `<div class="cap" style="color:#a9d1ff">Money and debt <span class="grow"></span><span>the book: 1 piece ▴</span></div>
    <div class="mfigs">
      ${mf('Cash', 'D$187.9T', 'banked +D$788.3B')}
      ${mf('Owed', 'D$990.3B', '0.08 yr of revenue')}
      ${mf('Rated', '<span class="aaa">AAA</span>', 'floor 2.36%')}
      ${mf('Next due', 'D$990.3B', 'Dec 2106 · in 6y 6m')}
      ${mf('Borrows at', '2.37%', '0.25% abroad')}</div>
    <div class="mbtns"><span class="cb2 money">${icon('BANKNOTE', 13, '#fff')} Borrow</span>
      <span class="cb2">${icon('COIN', 13)} Buy back</span>
      <span class="cb2">${icon('EXCHANGE', 13)} Dec 2106 rolls: <span class="sub">same structure ›</span></span></div>`;
}

/* ----- the economy's four gauges (C): the strip (057), Bank › Central bank › Policy (088), Government (053) ----- */

/** A semicircle gauge: track, an arc from `from` to `to` (0..1 along the half circle), an optional tick. */
function semi(from, to, col, text, tick = null, fs = 12.5, w = 84) {
  const r = 33, cx = w / 2, cy = 38, sw = 6;
  const pt = f => [cx + r * Math.cos(Math.PI * (1 - f)), cy - r * Math.sin(Math.PI * (1 - f))];
  const arc = (a, b) => { const [x1, y1] = pt(Math.min(a, b)), [x2, y2] = pt(Math.max(a, b)); return `M${x1},${y1} A${r},${r} 0 0 1 ${x2},${y2}`; };
  let tk = '';
  if (tick !== null) { const a = Math.PI * (1 - tick), x1 = cx + (r - 7) * Math.cos(a), y1 = cy - (r - 7) * Math.sin(a), x2 = cx + (r + 6) * Math.cos(a), y2 = cy - (r + 6) * Math.sin(a);
    tk = `<path d="M${x1},${y1} L${x2},${y2}" stroke="#e6edf3" stroke-width="2"/>`; }
  return `<svg width="${w}" height="42" viewBox="0 0 ${w} 42"><path d="${arc(0, 1)}" fill="none" stroke="#243246" stroke-width="${sw}" stroke-linecap="round"/>
    <path d="${arc(from, to)}" fill="none" stroke="${col}" stroke-width="${sw}" stroke-linecap="round"/>${tk}
    <text x="${cx}" y="37" text-anchor="middle" fill="#e6edf3" font-family="PlexMono" font-size="${fs}" font-weight="500">${text}</text></svg>`;
}
const gauge = (svg, l, s) => `<div class="gauge">${svg}<div class="l">${l}</div><div class="s">${s}</div></div>`;

function economyWing() {
  // Scales (the mockup's choice, not figures): inflation its target ± 10 points; out of work 0-30%;
  // the budget's balance -100%..+100% of what it took in; the policy rate 0-15%.
  return `<div class="cap" style="color:#a9d1ff">The economy <span class="grow"></span><span>a click opens its page</span></div>
    <div class="gauges">
      ${gauge(semi(.5, .25, '#e3b341', '−3.0%', .5), 'Inflation', 'target 2% · expect −1.0%')}
      ${gauge(semi(0, .4, '#e3b341', '12.0%'), 'Out of work', 'high')}
      ${gauge(semi(.5, .88, '#3fb950', '+$788.3B', .5, 11), 'Budget surplus', '76% of what it took in')}
      ${gauge(semi(0, 2.36 / 15, '#5aa9ff', '2.36%', 3 / 15), 'Policy rate', 'on target it sets 3.00%')}</div>`;
}

/* ----- the lenses (★ by the zoom; B in the left wing) ----- */

const LENSES = [['UTILITIES', 'Power and wires'], ['DROP', 'Water'], ['SERVICES', 'Coverage'], ['ZONING', 'Land and zoning'], ['LORRY', 'Freight'], ['OVERVIEW', 'The districts']];
const LAYERS = 'M12 2 2 7l10 5 10-5-10-5z M2 17l10 5 10-5 M2 12l10 5 10-5';
const layersIcon = (size = 17, col = '#9fb0c3') => `<svg class="i" width="${size}" height="${size}" viewBox="0 0 24 24" stroke="${col}" stroke-width="2"><path d="${LAYERS}"/></svg>`;
const lensBtn = (on = false) => `<div class="lensbtn ${on ? 'on' : ''}">${layersIcon(17, on ? '#a9d1ff' : '#9fb0c3')}</div>`;

/** The lens list, beside the lens button: Off, then a row a lens; Coverage opens a need's chips (frame.js NEEDS_CITY's names). */
function lensList(right = 56, bottom = 12) {
  const row = (ic, name, on = false, extra = '') => `<div class="lrow ${on ? 'on' : ''}">${icon(ic, 16, on ? '#e6edf3' : '#9fb0c3')}<span>${name}</span><span class="grow"></span>${extra}</div>`;
  return `<div class="pop" style="right:${right}px;bottom:${bottom}px;width:262px"><div class="t">The map’s lenses</div>
    ${row('CLOSE', 'None: the city as it is', true)}<hr>
    ${row('UTILITIES', 'Power and wires')}${row('DROP', 'Water')}
    ${row('SERVICES', 'Each need’s coverage', false, '<small>▾</small>')}
    <div class="lsub">${['Health', 'Schools', 'Safety', 'Food', 'Jobs', 'Streets'].map(n => `<span>${n}</span>`).join('')}</div>
    ${row('ZONING', 'Land and zoning')}${row('LORRY', 'Freight')}${row('OVERVIEW', 'The districts')}</div>`;
}

function lensWing() {
  return `<div class="cap">The map’s lenses <span>· a click tints the map; again, off</span></div>
    <div class="tiles">${LENSES.map(([ic, n]) => `<div class="qt lens"><div class="sq">${icon(ic, 19, '#9fb0c3')}</div><div class="nm">${n}</div></div>`).join('')}</div>`;
}

/* ----- the debt card: The book (062), Finances' WHEN IT FALLS DUE (057), ROLLING WHAT FALLS DUE (057) ----- */

function debtCard(left, bottom) {
  // WHEN IT FALLS DUE: 2100 (Jul-Dec) D$41.5B and 2106 D$1.1T are labelled; 2101-2105 are drawn as tall as the page draws them.
  const H = 58, top = 1100, bar = (v, lab = '') => `<div>${lab ? `<span class="lab">${lab}</span>` : ''}<i style="height:${Math.max(2, v / top * H)}px"></i></div>`;
  return `<div class="dcard" style="left:${left}px;bottom:${bottom}px">
    <div class="hd">${icon('FINANCES', 18, AREA.money)}<b>The city’s paper</b><span class="small">· 1 piece · D$990.3B at face · D$6.9B a month in coupon</span>
      <span class="grow" style="flex:1"></span><span class="btn" style="height:24px">${icon('CLOSE', 13)}</span></div>
    <div class="h">When it falls due <span>coupons and principal, a column a year · everything still to pay D$1.5T</span></div>
    <div class="bars">${bar(41.5, 'D$41.5B')}${bar(85)}${bar(85)}${bar(85)}${bar(85)}${bar(85)}${bar(1100, 'D$1.1T')}</div>
    <div class="yrs"><span>2100</span><span>2101</span><span>2102</span><span>2103</span><span>2104</span><span>2105</span><span>2106</span></div>
    <div class="h">Each piece <span>by when it falls due</span></div>
    <div class="piece"><div class="top"><span class="tagb">BOND</span><b style="font-weight:600">8⅜% Dec 2106</b>
        <span class="small">20-year · sold Dec 2086 · 78 months left</span><span class="grow" style="flex:1"></span>
        <span class="cb2">${icon('COIN', 13)} Buy back</span></div>
      <div class="pfigs">
        <div><div class="k">Its rate</div><div class="v" style="font-family:Plex">8⅜%</div><div class="s">issued at 8.40%;<br>yields 0.90% today</div></div>
        <div><div class="k">Left</div><div class="v">D$990.3B</div><div class="s">at face; carried<br>D$988.9B</div></div>
        <div><div class="k">Due</div><div class="v">Dec 2106</div><div class="s">in 6y 6m</div></div>
        <div><div class="k">Coupon</div><div class="v">D$6.9B</div><div class="s">a month, in cash</div></div>
        <div><div class="k">If closed now</div><div class="v bad">−D$469.0B</div><div class="s"><span class="bad">−47.4%</span> of what is<br>carried</div></div></div></div>
    <div class="h">When it falls due, it rolls <span>the highest yield it will take: fair + 1 pt</span></div>
    <div class="row" style="gap:6px"><span class="cb2">By hand</span><span class="cb2" style="border-color:#3b82d6;background:#16304f">Same structure</span><span class="cb2">12-month bills</span>
      <span class="grow" style="flex:1"></span><span class="cb2 money">${icon('BANKNOTE', 13, '#fff')} Borrow</span></div>
    <div class="row" style="margin-top:8px;justify-content:space-between"><span class="small">Next month: nothing falls due.</span><span class="link">Open in Finances › The book ›</span></div></div>`;
}

/** A tag above a quick-build tile (hover): the advice's own line and price. */
function pickTag(x, y, [name, ic, n, price, does]) {
  return `<div class="mapcard" style="left:${x}px;top:${y}px;width:290px">
    <div class="row" style="gap:8px">${icon(ic, 17, AREA.building)}<b style="font-weight:600">${n} × ${name}</b><span class="grow" style="flex:1"></span>
      <span class="mono">${price}</span><span class="small">all in</span></div>
    <div class="small" style="margin:4px 0 3px">${does}</div>
    <div class="link">click, then place on the map ›</div></div>`;
}
