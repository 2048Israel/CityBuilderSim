// UX15's mockups: every figure they show, from the playtest city at month 2,406 (June 2100) on main at d5a283570.
// P: the page as ui.PagePictures drew it ("playtest 2400 1", 063-finances-borrow-at-home and 064-...-abroad), and the
// getters behind it. Q: DebtManager's quotes, through Game.quoteDebt / quoteLongBond / quoteForeign, for the ask
// "a month's spending" (Game.monthOfSpending(), D$555.7B) at the page's default cap (Auction.Cap.DEFAULT, fair + 1 pt).
// The README says which getter each one is.

/** The strip, as PagePictures drew it on the same city. */
Object.assign(CITY, { treasury: ['$98.1T', '+$279.7B earned a month'], people: ['147,600', '▲ 497'], gdp: ['$18.8T/yr', '▼ 5.1% real, 12 mo'],
  inflation: ['-3.3%', 'expect -1.0% · trust 29%'], idle: ['9.7%', 'high'], rate: ['D$ 1.85%', 'D$1,856.45 per US$'], inbox: 9, needsYou: 12, building: 8 });

const P = {
  cash: 'D$98.1T', cashSub: 'banked +D$318.9B<br>last month', owed: 'D$0', owedSub: 'nothing owed', rate: '1.85%', rateSub: 'rated AAA<br>floor 1.85%',
  nextDue: 'nothing', nextDueSub: 'no city debt',
  lot: 'D$200.0B', askShort: '555.7B', askLong: 'D$555.7B',
  monthOfSpending: 'D$555.7B', minimum: 'D$208.1B', yearOfTax: 'D$4.2T',
  gapWords: 'none', deficitWords: 'none: +D$2.8T a year',
  bondTerms: [[2, .76], [5, .80], [10, 1.03], [20, 1.38], [30, 1.59], [50, 1.85]],
  serialTerms: [[5, .78], [10, .90], [20, 1.15], [30, 1.34]],
  moneys: [['US$', '0.75%'], ['€', '4.50%'], ['¥', '1.00%'], ['£', '0.75%'], ['CN¥', '6.10%'], ['C$', '2.50%'], ['A$', '2.50%'], ['CHF', '2.25%']],
  rateNow: '1.85%', debtYears: '0.00', rating: 'AAA',
};

const WHO = (h, f, w, b) => [['households', h, '#2ec4b6'], ['the firms', f, '#a78bfa'], ['the world', w, '#e3b341'], ['the bank', b, '#5aa9ff']];

const Q = {
  TERM10: { stop: '1.033%', tail: '0 bp', fair: '1.033%', cover: '1.58×', couponWords: '1%', price: '99.68',
    cash: 'D$598.1B', face: 'D$600.0B', due: 'Jun 2110', monthly: 'D$500.0M', total: 'D$61.9B', years: 10,
    bigWords: 'the auction stops at fair, 0 bp over; covered 1.58×. Coupon 1%, sold at 99.68 for each 100.',
    cashWords: 'for D$600.0B of face: the ask, rounded up to lots; owed back in Jun 2110',
    monthlyWords: 'the coupon, 1% a year on the face', totalWords: 'over the 10 years: every coupon, and the discount',
    debtAfter: 'D$600.0B', debtYearsAfter: '0.14', rateAfter: '1.85%', ratingAfter: 'AAA',
    ratingWords: 'stays: the rate is 0.06% of the way up its band; AA starts at 5%', who: WHO(19, 1, 0, 80) },
  CALL10: { stop: '2.030%', tail: '0 bp', fair: '2.030%', cover: '1.86×', couponWords: '2%', price: '99.79', ceiling: '3.030%',
    bigWords: 'the auction stops at fair, 0 bp over; covered 1.86×. Coupon 2%: <b style="color:#a9d1ff;font-weight:600">the call adds 100 bp</b>.',
    cash: 'D$598.7B', face: 'D$600.0B', due: 'Jun 2110', monthly: 'D$1.0B', total: 'D$121.3B', years: 10, callBp: '100 bp',
    callWords: 'from Jun 2105 · the call adds 100 bp to the coupon',
    debtAfter: 'D$600.0B', debtYearsAfter: '0.14', rateAfter: '1.85%', ratingAfter: 'AAA',
    ratingWords: 'stays: 0.06% of the way up the band', who: WHO(39, 1, 0, 60),
    bidsWords: 'At the stop the bids cover the issue 1.86 times: households take 39%, the firms 1%, the world none, the bank 60%.' },
  NOTE12: { stop: '0.908%', cash: 'D$556.9B', face: 'D$562.0B', monthly: 'none', total: 'D$5.1B', years: 1,
    debtYearsAfter: '0.14', ratingAfter: 'AAA' },
  SERIAL10: { stop: '0.903%', cash: 'D$560.0B', face: 'D$560.0B', monthly: 'D$421.6M', total: 'D$27.8B', years: 10,
    debtYearsAfter: '0.13', ratingAfter: 'AAA' },
  FLOAT5: { stop: '+0.63%', stopSub: 'over the dial', monthlySub: 'at today’s dial: 2.48% a year', cash: 'D$600.0B', face: 'D$600.0B', monthly: 'D$1.2B', total: 'D$74.3B', years: 5,
    debtYearsAfter: '0.14', ratingAfter: 'AAA' },
  LINKED10: { stop: '1.033%', stopSub: 'real', cash: 'D$594.4B', face: 'D$600.0B', monthly: 'D$500.0M', total: 'D$65.6B', years: 10,
    debtYearsAfter: '0.14', ratingAfter: 'AAA' },
  USD10: { stop: '0.78%', cash: 'D$555.4B', cashUsd: 'US$299.2M', usdFace: 'US$300.0M', monthly: 'US$187,500', total: 'US$23.3M', years: 10,
    debtYearsAfter: '0.13', ratingAfter: 'AAA' },
};
