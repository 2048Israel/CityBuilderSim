// UX19C's mockups: UX1's kit as UX15 copied it (docs/studies/ux15/lib) - the map's ground, the top strip as UX2 builds it, the rail.
// Changed for UX19C: the grounds are read from UX1's lib, and the two cities' figures are 0.9.253's (ui.PagePictures, 2026-12-02).
// A page calls frame({...}) and then adds its own HTML; nothing here is the game's code, only its look.

const AREA = { people: '#2ec4b6', money: '#5aa9ff', business: '#a78bfa', building: '#f17cb0' };

/** One of the game's outline icons as inline SVG. */
function icon(name, size = 18, color = 'currentColor', width = 2) {
  const d = ICON[name] || ICON.INFO;
  return `<svg class="i" width="${size}" height="${size}" viewBox="0 0 24 24" stroke="${color}" stroke-width="${width}"><path d="${d}"/></svg>`;
}

/** A status ring as the game draws them: a track and an arc, the share in the middle (share 0..1; shown may differ). */
function ring(share, size = 54, color = '#3fb950', text = null, stroke = 5) {
  const r = (size - stroke) / 2, c = 2 * Math.PI * r, f = Math.max(0, Math.min(1, share));
  const label = text === null ? Math.round(share * 100) + '%' : text;
  return `<svg class="ring" width="${size}" height="${size}" viewBox="0 0 ${size} ${size}">
    <circle cx="${size/2}" cy="${size/2}" r="${r}" fill="none" stroke="#243246" stroke-width="${stroke}"/>
    <circle cx="${size/2}" cy="${size/2}" r="${r}" fill="none" stroke="${color}" stroke-width="${stroke}" stroke-linecap="round"
      stroke-dasharray="${c*f} ${c}" transform="rotate(-90 ${size/2} ${size/2})"/>
    <text x="50%" y="50%" dominant-baseline="central" text-anchor="middle" fill="#e6edf3" font-family="PlexMono" font-size="${Math.round(size/4.2)}" font-weight="500">${label}</text></svg>`;
}

/** A need's small circle: a filled dot ringed by how far it is met. */
function dot(share, color, size = 20) {
  const r = size / 2 - 2.5, c = 2 * Math.PI * r, f = Math.max(0, Math.min(1, share));
  return `<svg width="${size}" height="${size}" viewBox="0 0 ${size} ${size}" style="flex:none">
    <circle cx="${size/2}" cy="${size/2}" r="${r}" fill="${color}22" stroke="#2a3a50" stroke-width="3"/>
    <circle cx="${size/2}" cy="${size/2}" r="${r}" fill="none" stroke="${color}" stroke-width="3" stroke-linecap="round"
      stroke-dasharray="${c*f} ${c}" transform="rotate(-90 ${size/2} ${size/2})"/></svg>`;
}

const RAIL = [
  ['build', 'BUILD', 'Build', 'building'], ['land', 'LAND', 'Land office', 'building'], ['people', 'POPULATION', 'People', 'people'],
  ['services', 'SERVICES', 'Services', 'people'], ['infra', 'INFRASTRUCTURE', 'Infrastructure', 'building'], ['sectors', 'SECTOR', 'Sectors', 'business'],
  ['government', 'GOVERNMENT', 'Government', 'money'], ['finances', 'FINANCES', 'Finances', 'money'], ['bank', 'BANK', 'Bank', 'money'],
  ['trade', 'TRADE', 'Trade', 'business'], ['policy', 'POLICY', 'Policy', 'money'], ['history', 'REPORTS', 'History', 'money'], ['rankings', 'TROPHY', 'Rankings', 'money']];

/** The young town's figures (slot 1, July 1909, month 115) and the big city's (the playtest at month 2,406). */
const TOWN = { date: '1 July 1909', month: 'month 115', treasury: ['$435k', '+$10.4k a month'], people: ['1,888', '▼ 1'], gdp: ['$4.32M/yr', '▲ 83.6% real'],
  inflation: ['9.8%', 'exp 3.0% · trust 72%'], idle: ['42.2%', 'far too many idle'], rate: ['$ 12.00%', '$1.28 per US$'], inbox: 2, building: 0, rating: 'AAA' };

/** The playtest city at month 2,406 as ui.PagePictures drew it on 0.9.253 (pics: 061-finances.png, 2026-12-02). */
const CITY = { date: '1 June 2100', month: 'month 2,406', treasury: ['$4.28T', '+$18.0B a month'], people: ['48,409', '▲ 507'],
  gdp: ['$1.24T/yr', '▼ 8.2% real'], inflation: ['-1.1%', 'exp -0.6% · trust 29%'], idle: ['9.2%', 'high'], rate: ['$ 1.11%', '$468.69 per US$'],
  inbox: 0, building: 8, rating: 'AAA', inflTone: 'warn' };

function strip(f, extra = '') {
  const fig = (k, c, v, s, vc = '') => `<div class="fig"><div class="k" style="color:${c}">${k}</div><div class="v ${vc}">${v}<small>${s}</small></div></div>`;
  return `<div class="strip">
    <div class="play"><svg width="14" height="14" viewBox="0 0 24 24"><path d="M6 4l14 8-14 8z" fill="#fff"/></svg></div>
    <div class="date"><b>${f.date}</b><span>${f.month} &nbsp;‹ 1× ›</span></div>
    ${fig('Treasury', AREA.money, f.treasury[0], f.treasury[1])}
    ${fig('Population', AREA.people, f.people[0], f.people[1] + ' this month')}
    ${fig('GDP', AREA.money, f.gdp[0], f.gdp[1])}
    ${fig('Inflation', AREA.money, f.inflation[0], f.inflation[1], f === TOWN ? 'bad' : (f.inflTone || ''))}
    ${fig('Out of work', AREA.people, f.idle[0], f.idle[1], f === TOWN ? 'bad' : 'warn')}
    ${fig('Policy rate', AREA.money, f.rate[0], f.rate[1])}
    <div class="grow"></div>${extra}
    ${f.needsYou ? `<div class="chip">${icon('ALERT', 15, '#f85149')} Needs you <span class="badge">${f.needsYou}</span></div>` : ''}
    <div class="chip">${icon('CRANE', 15, '#9fb0c3')} Building <span class="badge" style="background:#c94f86">${f.building || 0}</span></div>
    <div class="chip aaa">${f.rating || 'AAA'}</div>
    <div class="chip">${icon('MAIL', 15)}${f.inbox ? `<span class="badge">${f.inbox}</span>` : ''}</div>
    <div class="chip">${icon('MENU', 15)} Menu</div></div>`;
}

function rail(on) {
  return `<div class="rail">${RAIL.map(([k, ic, label, a]) =>
    `<div class="tab ${k === on ? 'on' : ''}" style="--c:${AREA[a]}">${icon(ic, 19, k === on ? AREA[a] : '#9fb0c3')}<span>${label}</span></div>`).join('')}</div>`;
}

/** The needs: one small circle and a word each, grouped by area, the open one lit. */
const NEEDS_TOWN = [
  ['People', [['Homes', 1, 'GOOD', 'all housed'], ['Jobs', .58, 'BAD', '42.2% idle'], ['Food', 1, 'GOOD', 'measured fed']]],
  ['Services', [['Power', 1, 'GOOD', '448%'], ['Water', 1, 'GOOD', '8x'], ['Health', .9, 'WARN', '90% · short'], ['Schools', 1, 'GOOD', '100%'], ['Safety', 1, 'GOOD', '1 unheld']]],
  ['Ground', [['Streets', .48, 'BAD', '48% · short'], ['Freight', 1, 'GOOD', 'all carried'], ['Land', 1, 'GOOD', '0.112 km²']]]];
/** The town's alert row on 0.9.253 (061-finances.png): streets, jobs, abroad, money leaving (2), policy, the bank, the currency. */
const MARKS_TOWN = [['ROADS', 'bad', 1], ['STAFF', 'bad', 1], ['TRADE', 'bad', 1], ['LEAVE', 'bad', 2], ['POLICY', 'warn', 1], ['BANK', 'warn', 1], ['EXCHANGE', 'warn', 1]];
const STATE = { GOOD: '#3fb950', WARN: '#e3b341', BAD: '#f85149' };
function needs(list = NEEDS_TOWN, on = '') {
  return `<div class="needs"><div class="t">NEEDS</div>${list.map(([group, items], gi) =>
    (gi ? '<hr>' : '') + items.map(([w, s, st, sub]) =>
      `<div class="need ${w === on ? 'on' : ''}">${dot(s, STATE[st])}<div class="w">${w}<small>${sub}</small></div></div>`).join('')).join('')}</div>`;
}

/** The alert row's marks: [kind icon, state, count, title]. */
function marks(list, left) {
  return `<div class="alerts" style="left:${left}px">${list.map(m => typeof m === 'string' ? m :
    `<div class="mark ${m[1]}">${icon(m[0], 19, m[1] === 'bad' ? '#ff8a80' : m[1] === 'warn' ? '#e3b341' : '#a9d1ff')}${m[2] > 1 ? `<span class="n">${m[2]}</span>` : ''}</div>`).join('')}</div>`;
}

function frame({ ground = 'city', figures = CITY, on = '', needsOn = '', needsList = NEEDS_TOWN, showNeeds = false, alerts = null, alertsLeft = 652, stripExtra = '', dim = false, groundX = 0 }) {
  document.body.insertAdjacentHTML('afterbegin',
    `<div class="ground" style="background-image:url(../../ux1/mockups/lib/ground-${ground}.png);background-repeat:no-repeat;background-position:${groundX}px 0"></div>${dim ? '<div class="dim"></div>' : ''}` +
    strip(figures, stripExtra) + rail(on) + (showNeeds ? needs(needsList, needsOn) : '') + (alerts ? marks(alerts, alertsLeft) : '') +
    `<div class="zoom"><div>+</div><div>−</div><div>${icon('MAP', 16, '#9fb0c3')}</div></div>`);
}

/** The mockup's own label: white, so it is never taken for the game's interface. */
function note(x, y, html, cls = '') { return `<div class="note ${cls}" style="left:${x}px;top:${y}px">${html}</div>`; }
function num(x, y, n) { return `<div class="num" style="left:${x}px;top:${y}px">${n}</div>`; }
function outline(x, y, w, h) { return `<div class="ring-out" style="left:${x}px;top:${y}px;width:${w}px;height:${h}px"></div>`; }

/** The big city's needs (the playtest at month 2,406, its Build page and the audit): pass as needsList. */
const NEEDS_CITY = [
  ['People', [['Homes', 1, 'GOOD', 'all housed'], ['Jobs', .91, 'WARN', '9.2% idle'], ['Food', .41, 'BAD', '59% hungry']]],
  ['Services', [['Power', .13, 'BAD', '13% · short'], ['Water', .9, 'WARN', '115% · tight'], ['Health', .02, 'BAD', '2% · short'], ['Schools', 0, 'BAD', 'none'], ['Safety', 1, 'GOOD', '2 unheld']]],
  ['Ground', [['Streets', .8, 'BAD', '80% · short'], ['Freight', .2, 'BAD', '20% · short'], ['Land', 1, 'GOOD', '1.4 km²']]]];
/** The city's alert row on 0.9.253 (061-finances.png): policy, streets, sectors, abroad, power, research, food, one more, and nine past eight. */
const MARKS_CITY = [['POLICY', 'bad', 1], ['ROADS', 'bad', 1], ['SECTOR', 'bad', 1], ['TRADE', 'bad', 1], ['UTILITIES', 'bad', 1], ['FLASK', 'bad', 1], ['FOOD', 'bad', 1], ['CANE', 'bad', 1],
  '<div class="mark more bad" style="color:#ff8a80">+9</div>'];
