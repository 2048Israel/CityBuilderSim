// UX19E: a sector's page or the chain's total in Wide, over the map (as ui.PagePictures' 166 draws Manufacturing's Investors wide).
function widePage({ crumbs, marks = [], body }) {
  document.body.insertAdjacentHTML('beforeend', `<div class="wide">
    <div class="wbar"><span class="btn" style="padding:4px 6px">${icon('BACK', 15, '#e6edf3')}</span>
      ${crumbs.map((c, i) => `<span class="crumb ${i === crumbs.length - 1 ? 'here' : ''}">${c}</span>`).join('<span class="sep">›</span>')}
      <span class="btn" style="margin-left:6px">${icon('MAP', 13)} On the map</span><span style="flex:1"></span>
      ${marks.map(m => `<span class="btn" style="padding:3px 5px;border-color:#c0392b88">${icon(m, 15, '#ff8a80')}</span>`).join('')}
      <span class="btn" style="margin-left:8px">${icon('BACK', 13)} Back to the panel</span><span class="btn">${icon('CLOSE', 14)}</span></div>
    <div class="wbody" style="position:absolute;left:0;right:0;top:41px;bottom:0;overflow:hidden">${body}</div></div>`);
}

/** A sector's head on its page: its icon, its name and family, its Build door; four figures; the three tabs. */
function sectorHead({ name, ic, color, fam, words, figures, tab = 'The month' }) {
  return `<div style="display:flex;align-items:center;gap:10px;margin:0 0 8px">${sq(ic, color, 34, 18)}
      <div><div style="font-size:20px;font-weight:600">${name} <span style="font-size:13px;font-weight:400;color:var(--soft)">· ${fam}</span></div>
      <div class="small" style="color:var(--soft)"><span style="color:${color}">■</span> ${words}</div></div><span style="flex:1"></span>
      <span class="btn" style="border-color:#f17cb088;color:#f9bcd7">${icon('BUILD', 13, '#f17cb0')} Build ›</span></div>
    <div style="display:grid;grid-template-columns:minmax(0,1fr) 440px;gap:12px;align-items:stretch">
      ${figs(figures, figures.length)}
      <div class="ptabs" style="margin:0;align-self:center">${['The month', 'The books', 'Investors'].map(t => `<div class="${t === tab ? 'on' : ''}">${icon(t === 'The month' ? 'OVERVIEW' : t === 'The books' ? 'REPORTS' : 'POPULATION', 14)} ${t}</div>`).join('')}</div></div>`;
}

/** The six gates as tiles, the binding one lit (mockup 17's). gates: [name, icon, share, binds] */
function gateTiles(gates, why, door) {
  return `<div class="card" style="padding:8px 12px"><div class="h" style="margin-bottom:6px">What holds the plant <span>getOperatingRate()'s six, in its order</span></div>
    <div style="display:flex;gap:8px;align-items:stretch">${gates.map(([n, ic, s, b]) => `<div style="flex:1;border:1px solid ${b ? '#e3b341' : 'var(--edge)'};background:${b ? '#2a2414' : 'var(--control)'};border-radius:8px;padding:5px 8px;display:flex;align-items:center;gap:8px">
      ${icon(ic, 15, b ? '#e3b341' : '#9fb0c3')}<div><div class="mono" style="font-size:14px;color:${b ? '#e3b341' : 'var(--text)'}">${Math.round(s * 100)}%</div><div class="small">${n}</div></div>
      <div style="flex:1;height:4px;background:#24354a;border-radius:2px;align-self:flex-end;margin-bottom:6px"><i style="display:block;height:100%;width:${s * 100}%;background:${b ? '#e3b341' : '#3fb950'};border-radius:2px"></i></div></div>`).join('')}
      <div style="flex:2.2;font-size:11.5px;line-height:1.35;color:#c9d4e0;display:flex;align-items:center;gap:8px">${why}${door ? `<span class="btn" style="white-space:nowrap">${door} ›</span>` : ''}</div></div></div>`;
}
