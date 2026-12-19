# LND2 - land orders by step: municipalities, provinces, countries, continents

Jerus's own row (2026-12-18, about 22:10, desk chat), answering PLN2's
question on whether a whole country or continent can be bought as one order:
"Steps, first just rectangles then municipalities then provinces then
countries then continents. In the queue but not urgent, everything else
taking priority". It sits at the very bottom of the queue, and everything
else goes first.

## What

The land office sells rectangles today (LND1-B, 0.9.355). PLN2 keeps it that
way and builds no order type. This row adds orders by step, in his order:

1. rectangles, as today;
2. municipalities;
3. provinces (or states);
4. countries;
5. continents.

Each step is one purchase of every unowned plot that unit's seller or
sellers sell, exact to its border, priced as the same ground bought in
rectangles. It builds on PLN2's region totals (`docs/queue/PLN2.md`): a
unit is a region whose border comes from data.

## The borders

Municipalities and provinces need boundary data the earth file may not
have. The builder settles where each step's borders come from and says
which steps the data allows now. Steps can ship one at a time. A source
that needs downloading goes through the world file's makers (`tools/world/`,
WD1's way): its licence stated, and nothing in the repository that the
licence forbids.

## Done means

- Every step the data allows: one order buys exactly the unit's unowned
  plots, priced like the same ground in rectangles, exact to the cent
  (the money audit and MoneyCheck untouched).
- A save with a unit order loads (SaveFileCheck; the old-saves rule).
- The cost of one order at each step, measured and set beside PLN2's curve.
  It is never a gate, a dial or a hold for planet size (his 2026-12-17 rule).
- The screen keeps to the few-words rule: a label and its figure, with any
  explanation in an (i) tooltip.

Not this batch's: land prices, the 10-billion-people half, the manual,
Steam. Queue no rows.
