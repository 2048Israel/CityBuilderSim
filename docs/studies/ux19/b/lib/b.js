// UX19B's mockups: the set's own pieces over UX1's kit (frame.js). Nothing here is the game's code, only its look.
// The figures are the game's, read on main at 1ab71eed3 (0.9.253): the young town (slot 1, copied to scratch, one month
// played to month 115) and the big city (the playtest grown to month 2,401 by ui.PagePictures playtest 2400 1).

const BZ = AREA.business, MN = AREA.money, BD = AREA.building, PP = AREA.people;
const FAM = { market: ['The market\'s', '#a78bfa'], food: ['Food', '#bdaa65'], metals: ['Metals', '#92add2'], making: ['Making', '#e3956d'],
  materials: ['Materials', '#8cba7f'], energy: ['Energy', '#58bad6'] };

/** The investors' word's kinds, as SectorScreen.kindIcon, kindColour and kindWord give them. */
const KIND = { BUILDING: ['CRANE', '#f17cb0', 'building'], SELLING: ['ALERT', '#f85149', 'selling'], LAND: ['LAND', '#e3b341', 'land'],
  STAFF: ['STAFF', '#e3b341', 'staff'], LICENCE: ['EDUCATION', '#e3b341', 'licence'], ORE: ['PICKAXE', '#e3b341', 'ore'],
  SUPPLY: ['INDUSTRY', '#e3b341', 'supply'], CREDIT: ['BANK', '#f85149', 'credit'], MONEY: ['COIN', '#e3b341', 'money'],
  ENOUGH: ['TICK', '#5f7189', 'enough'] };

/** Each sector's icon: Icons.ofSector's, and for the eight it gives the generic SECTOR today, one of Icons.java's own (UX19B's map, no new icon). */
const SIC = { 'Retail': 'SHOPS', 'Real Estate': 'HOMES', 'Industry': 'MILL', 'Construction': 'CRANE', 'Iron & Steel': 'INGOT', 'Iron Mining': 'PICKAXE',
  'Materials': 'BUILD', 'Business Services': 'OFFICES', 'Manufacturing': 'GEAR', 'Agriculture': 'FARMS', 'Food Processing': 'CAN', 'Freight': 'RAIL',
  'Automotive': 'VEHICLES', 'Luxury Retail': 'LUXURY', 'Restaurants': 'FOOD', 'Oil': 'DROP', 'Refining': 'INDUSTRY',
  'Coal Mining': 'MINE_CART', 'Quarrying': 'STONE', 'Cement & Concrete': 'ROTARY_KILN', 'Copper Mining': 'HEADFRAME', 'Copper Refining': 'CABLE',
  'Forestry': 'AXE', 'Wood Products': 'SAW_BLADE', 'Gold Mining': 'GOLD_BARS' };

/** An icon in a tinted square. */
function sq(ic, color, size = 30, is = 16, bg = null) {
  return `<span class="isq" style="width:${size}px;height:${size}px;background:${bg || color + '22'};border:1px solid ${color}55">${icon(ic, is, color)}</span>`;
}

/** A family's head: its swatch, name, how many of its sectors stand, what they kept. */
function fam(key, count, tot, totTone = '') {
  const [n, c] = FAM[key];
  return `<div class="fam"><span class="sw" style="background:${c}"></span><span class="n" style="color:${c}">${n}</span><span class="c">${count}</span>
    <span class="tot ${totTone}">${tot}</span></div>`;
}

/** A sector's row: icon, name and its plant in words, what it runs at, its workers, what it kept and its move; the word only where it is news. */
function srow(o) {
  const c = FAM[o.fam][1];
  const runC = o.run < .5 ? '#e3b341' : o.run < .8 ? '#c9b458' : '#3fb950';
  const run = o.run == null ? `<span class="small" style="color:var(--spent)">–</span>`
    : `<div><div class="bar thin"><i style="width:${Math.round(o.run * 100)}%;background:${runC}"></i></div>
       <div class="mono" style="font-size:10.5px;color:var(--soft);margin-top:3px">${o.runText || Math.round(o.run * 100) + '%'}</div></div>`;
  const k = KIND[o.kind];
  const why = o.why ? `<div class="why" style="color:${o.whyTone || '#d8cfb0'}"><span class="kind" style="color:${k[1]}">${icon(k[0], 12, k[1])}${k[2]}</span><span>${o.why}</span></div>` : '';
  return `<div class="srow ${o.lose ? 'lose' : ''} ${o.hot ? 'hot' : ''}">
    ${sq(SIC[o.name], c, 32, 17)}
    <div style="min-width:0"><div class="nm">${o.name}${o.tag ? `<span class="small" style="font-weight:400;color:var(--spent)">${o.tag}</span>` : ''}
      ${!o.why && k ? `<span title="${k[2]}" style="display:inline-flex;margin-left:2px">${icon(k[0], 12, k[1])}</span>` : ''}</div>
      <div class="sub">${o.sub}</div>${o.share != null ? `<div style="height:3px;margin-top:3px;border-radius:2px;background:#243246"><i style="display:block;height:3px;border-radius:2px;width:${Math.max(1, o.share * 100)}%;background:${c}"></i></div>` : ''}</div>
    ${run}
    <div class="w">${o.workers}<small>workers</small></div>
    <div class="k" style="color:${o.lose ? '#ff8a80' : 'var(--text)'}">${o.kept}<small class="${o.moveTone || ''}">${o.move}</small></div>
    ${why}</div>`;
}

/** A sector with nothing standing: a dashed chip, its icon, its name and the kind of its word. */
function dchip(name, kind) {
  const k = KIND[kind];
  return `<span class="dchip">${icon(SIC[name], 13, '#7d8da3')}${name}${icon(k[0], 11, k[1])}</span>`;
}
function dead(chips) { return `<div class="dead"><span class="lead">nothing standing</span>${chips.join('')}</div>`; }

/** A small labelled button that goes somewhere else. */
/** The mockup's numbers, set beside an element once the fonts have laid it out: [id, n, dx, dy]. */
function pins(list) {
  document.fonts.ready.then(() => list.forEach(([id, n, dx = 0, dy = 0]) => {
    const r = document.getElementById(id).getBoundingClientRect();
    document.body.insertAdjacentHTML('beforeend', num(Math.round(r.right - 11 + dx), Math.round(r.top - 8 + dy), n));
  }));
}

function go(label, ic = null, color = MN) {
  return `<span class="btn" style="border-color:${color}66;color:${color === MN ? '#a9d1ff' : color}">${ic ? icon(ic, 13, color) : ''}${label} ›</span>`;
}

/** The path line of the panel. */
function path(crumbs, wide = true) {
  const back = icon('BACK', 15, '#e6edf3');
  return `<div class="path"><div class="back">${back}</div>${crumbs.map((c, i) => `<span class="crumb ${i === crumbs.length - 1 ? 'here' : ''}">${c}</span>`).join('<span class="sep">›</span>')}
    <span class="grow"></span>${wide ? `<span class="btn">${icon('EXPAND', 13)} Wide</span>` : ''}<span class="btn">${icon('CLOSE', 14)}</span></div>`;
}

/** The figure cells of a page's head (UX1's .figs), each [key, value, sub, colour, valueTone]. */
function figs(cells, cols = 4) {
  return `<div class="figs" style="grid-template-columns:repeat(${cols},1fr)">${cells.map(([k, v, s, c, t]) =>
    `<div><div class="k" style="color:${c || BZ}">${k}</div><div class="v ${t || ''}">${v}</div><div class="s">${s}</div></div>`).join('')}</div>`;
}

/** The young town's strip, needs and marks, as main draws them at month 115. */
const TOWN19 = { date: '1 July 1909', month: 'month 115', treasury: ['$435k', '+$10.4k a month'], people: ['1,888', '▼ 1'], gdp: ['$4.32M/yr', '▲ 83.6% real'],
  inflation: ['9.8%', 'expect 3.0% · 72%'], idle: ['42.2%', 'far too many idle'], rate: ['$ 12.00%', '$1.28 per US$'], inbox: 2, building: 0, rating: 'AAA' };
const NEEDS_TOWN19 = [
  ['People', [['Homes', 1, 'GOOD', 'all housed'], ['Jobs', .58, 'BAD', '42.2% idle'], ['Food', 1, 'GOOD', 'measured fed']]],
  ['Services', [['Power', 1, 'GOOD', '448%'], ['Water', 1, 'GOOD', '8×'], ['Health', .9, 'WARN', '90% · short'], ['Schools', 1, 'GOOD', '100%'], ['Safety', .95, 'GOOD', '1 unheld']]],
  ['Ground', [['Streets', .48, 'BAD', '48% · short'], ['Freight', 1, 'GOOD', 'all carried'], ['Land', .7, 'WARN', '0.112 km²']]]];
const MARKS_TOWN19 = [['ROADS', 'bad', 1], ['POPULATION', 'bad', 1], ['TRADE', 'bad', 1], ['LEAVE', 'bad', 2], ['POLICY', 'warn', 1], ['BANK', 'warn', 1], ['EXCHANGE', 'warn', 1]];

/** After frame(): the strip's inflation and out-of-work in their tones, as the game colours them. */
function toneStrip(bad = [3, 4]) {
  const v = document.querySelectorAll('.strip .fig .v');
  bad.forEach(i => v[i] && v[i].classList.add('bad'));
  document.querySelectorAll('.strip .badge').forEach(b => { if (b.textContent.trim() === '0' && !b.closest('.chip').textContent.includes('Building')) b.remove(); });
}

/** The big city's own ground (ui.PagePictures' map-ground at month 2,406 on main, 0.9.253), in place of UX1's older city. */
function cityGround(x = 0, y = 0) {
  const g = document.querySelector('.ground');
  g.style.backgroundImage = 'url(lib/ground-city19.png)';
  g.style.backgroundPosition = `${x}px ${y}px`;
}

/** The big city's strip, needs and marks, as main draws them at month 2,406. */
const CITY19 = { date: '1 June 2100', month: 'month 2,406', treasury: ['$4.28T', '+$18.0B a month'], people: ['48,409', '▲ 507'], gdp: ['$1.24T/yr', '▼ 8.2% real'],
  inflation: ['-1.1%', 'expect -0.6% · 29%'], idle: ['9.2%', 'high'], rate: ['$ 1.11%', '$468.69 per US$'], inbox: 0, building: 8, rating: 'AAA' };
const NEEDS_CITY19 = [
  ['People', [['Homes', 1, 'GOOD', 'all housed'], ['Jobs', .91, 'WARN', '9.2% idle'], ['Food', .41, 'BAD', '59% hungry']]],
  ['Services', [['Power', .13, 'BAD', '13% · short'], ['Water', .9, 'WARN', '115% · tight'], ['Health', .02, 'BAD', '2% · short'], ['Schools', 0, 'BAD', 'none'], ['Safety', .9, 'GOOD', '2 unheld']]],
  ['Ground', [['Streets', .8, 'BAD', '80% · short'], ['Freight', .2, 'BAD', '20% · short'], ['Land', 1, 'GOOD', '1.4 km²']]]];
const MARKS_CITY19 = [['POLICY', 'bad', 1], ['ROADS', 'bad', 1], ['SECTOR', 'bad', 1], ['TRADE', 'bad', 1], ['UTILITIES', 'bad', 1], ['FLASK', 'bad', 1], ['FOOD', 'bad', 1], ['LORRY', 'bad', 1], '<div class="mark more">+9</div>'];

/** Infrastructure's head: a card per mode that is also its tab, each with its one figure and its state; Books the fifth. cells: [key, icon, word, figure, sub, tone]. */
function modes(on, cells) {
  return `<div class="modes">${cells.map(([k, ic, w, v, s, t]) => `<div class="mode ${k === on ? 'on' : ''} ${t}">
    <div class="mh">${icon(ic, 15, t === 'bad' ? '#ff8a80' : t === 'warn' ? '#e3b341' : t === 'none' ? '#5f7189' : '#f9bcd7')}<span>${w}</span></div>
    <div class="mv">${v}</div><div class="ms">${s}</div></div>`).join('')}</div>`;
}
/** A way to change what the page measures: its icon, what it is, what it would do, and where it is done. */
function choice(ic, color, t, s, btn) {
  return `<div class="choice">${sq(ic, color, 34, 18)}<div style="flex:1;min-width:0"><div class="ct">${t}</div><div class="cs">${s}</div></div>${btn}</div>`;
}
