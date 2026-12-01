# UX15 - the new borrow screen: the mockups

Batch UX15, 2026-11-29. This is the first step of `docs/queue/UX15.md`'s order of work: the mockup before the build.
Jerus, 2026-11-27: "not the old borrow, a new much better borrow screen, that shows the info, but is also very
intuitive and easy to borrow fast, yet all availbe options iwth icons and stuff". The pick is his. The build goes
to the recommendation (★) unless he picks another first.

The mockups are drawn in the game's own look over a real picture of the map at 1920x1080. The frame is UX1's ★
(`docs/studies/ux1/`, mockup 1), with the top strip as UX2 builds it. The white labels belong to the mockup, not
the interface.

## Jerus's pick: the ticket for quick borrowing (2026-11-29, desk chat about 19:00)

"i love ticket.png image for its wuick borrow".
- **Both get built, at two depths:**
  - the console's Borrow opens **B, the ticket**: the amount and presets, the kind as icons, the term, the quote and
    the button;
  - the ticket's "the whole page" link and Finances open **A ★**, the full screen.
- **One quote and one issue behind both.** The ticket's "years of tax" line reads debt to GDP too.
- UX14's console keeps its own crowned shell (Jerus confirmed); the ticket opens above it.
- The brief, `docs/queue/UX15.md`, has it in full.

## The orchestrator's reading of Jerus's UX14 pick (2026-11-29)

For UX14 he asked for debt to GDP in place of years of
revenue ("debt id rather know debt to gdp ratio"). By the same wish, the quote's "years of tax" line (the debt
before -> after, 0.14 below) reads **debt to GDP before -> after**, through the same getter as UX14's, so the two
doors say the same thing. This is the orchestrator's reading, and he may overturn it. The brief,
`docs/queue/UX15.md`, has it in full.

## The pick

| A ★ the screen, from Finances | A ★ the same screen, from the console |
|---|---|
| ![](mock-01-panel.png) | ![](mock-02-console.png) |

| B, alternative: the ticket | C, alternative: the offers side by side |
|---|---|
| ![](mock-03-ticket.png) | ![](mock-04-offers.png) |

**A ★, the panel and its quote (mockups 1 and 2).** The borrow screen is a page in UX1's 560 px panel:
- one amount, with presets;
- one term, as six tiles that are the curve;
- the five kinds of paper as icons, then Callable, then at home or abroad and the eight moneys.

The quote is a card docked beside the panel, over the map. It shows:
- the rate, what reaches the treasury, each month's cost and the interest in all;
- the debt, its years of tax, the rate and the rating, before and after;
- who buys it.

Its Borrow button books exactly what it says. The rarer settings fold under More. From the console's Borrow
(UX14), the same panel opens over the map and closing it returns there.

Mockup 2 shows the choices moving the quote: Callable on greys out what cannot be called and adds the call's
100 bp. It also shows More unfolded.

It is the recommendation because it keeps the frame UX1 chose: a page in the panel, the map beside it. Every
option is in view at once, and the quote is never more than a glance away.

**B, the ticket (mockup 3).** The console's Borrow opens one strip over the map: the amount, nine icons, the
term, a four-line quote and the button. It is the fastest, and it says the least: who buys it, the curve and the
highest yield stay on the whole page, one link away.

**C, the offers side by side (mockup 4).** One amount, then a card for every kind of paper with its own live
quote and its own Borrow. The comparison is the screen. It needs the whole width over the dimmed map, and seven
quotes each redraw. From the console it would cover the map it opened over.

## Where every figure comes from

The city is the playtest's at month 2,406 (1 June 2100) on main at d5a283570 (0.9.224). It was grown twice the
same way, and both runs gave the same figures:
- by `ui.PagePictures playtest 2400 1`, which drew `pictures/063-finances-borrow-at-home.png` and
  `pictures/064-finances-borrow-abroad.png`;
- by a scratch driver in `target/` (not committed), which ran `LongPlaytest.probeCity` and `probePlay` as
  PagePictures does, then one month, and read the getters below.

The model counts in thousands, and the figures are shown as the page's `d()` shows them. All of them are in
`lib/figures.js`.

| figure | where it came from |
|---|---|
| The top strip (treasury, people, GDP, inflation, out of work, rate, needs, building, inbox) | picture 063, the strip |
| Cash D$98.1T, owed D$0, the rate 1.85% rated AAA, next due nothing | picture 063, the page's head; `Game.getCash()`, `DebtManager.getPricedDebt()`, `getRate()`, `getCreditRating()` |
| The presets: a month's spending D$555.7B, the minimum D$208.1B, a year of tax D$4.2T, lots of D$200.0B | picture 063; `Game.monthOfSpending()`, `minimumIssueSize()`, `DebtManager.annualCapacityRevenue()`, `BondMarket.issueLot()` |
| "cover the gap: none" | `Game.cashShortfall()`, 0 |
| "a year of the deficit: none, +D$2.8T a year" | `Game.operatingSurplusOverLastYear()`. No deficit getter exists yet: the brief's build adds one |
| The bond tiles, 0.76% to 1.85%; the amortizing tiles, 0.78% to 1.34% | picture 063's terms; `DebtManager.fairYield(kind, months, D$555.7B)` |
| The eight moneys' rates, US$ 0.75% to CN¥ 6.10% | picture 064, In which money |
| Every quote: the stop, the tail, the cover, the coupon, the price, the cash, the face, each month, the interest in all | `Game.quoteDebt(kind, D$555.7B, term, lot, Auction.Cap.DEFAULT)`; `quoteLongBond(..., true)` for the callable; `quoteForeign("Term", "USD", ...)` for the dollar bond, its ask D$555.7B over `rateOf("USD")` |
| Who buys it | the quote's `Auction.Result.fills()`, as shares of the face |
| The call adds 100 bp, from Jun 2105 | `Game.callSpread(quote)`, `quote.firstCallMonth()` |
| The fair + 1 pt cap, 3.030% | the quote's `Auction.Result.ceiling()` |
| Years of tax after: 0.14 for a D$600.0B face | (`getPricedDebt()` + the quote's face) / `annualCapacityRevenue()`. The dollar bond's face is turned into D$ at `rateOf("USD")` |
| The rate after, 1.85% (under 1 bp more), and the rating after, AAA | `DebtManager.quoteRate(face)`: the short rate with the face priced in, at 0.06% of the way from `floorRate()` to `ceilingRate()`, where `getCreditRating()` stays AAA below 5% |
| The dollar bond's rating after, AAA | not read in dollars. Its D$555.4B face is under the bond's D$600.0B, which leaves the rating AAA |

The years of tax after, the rate after and the rating after have no getter of their own today. The brief's
build gives each one a getter, with a check: "the screen recomputes nothing".

## What is here

- `mock-NN-*.html` and `.png`: the four mockups.
  - `lib/` is UX1's kit, copied: `frame.css`, `frame.js` (the strip as UX2 draws it), `icons.js` and
    `ground-city.png`.
  - `borrow.css` and `borrow.js` are this study's own pieces.
  - The icons for the kinds of paper (bill, bond, amortizing, floating, linked, callable, home, abroad) are new,
    drawn in `ui/Icons.java`'s outline style (Lucide, ISC). The game has none for them yet.
- To render one, run Edge headless from PowerShell: `--headless=new --disable-gpu --user-data-dir=<a scratch
  folder> --window-size=1920,1080 --screenshot=<png> file:///<html>`. Without its own profile, Edge writes nothing.
- `pictures/`: the old Borrow page, at home and abroad, on the same city: the figures' source, and the build's
  "before".
- `pictures/after/`: the build (2026-12-01, on main at 0.9.241, the same playtest at the same month 2,406, whose figures the batches
  between have moved): the page with nothing asked, at home and abroad (064, 065), asked for a month's spending in the panel (073), with
  More open (074), wide (075), abroad (076), and the ticket over the map (077).
  `ui.PagePictures playtest 2400 1 OUT finances-borrow` draws them.
