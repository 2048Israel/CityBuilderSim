# UX24 - one Sankey drawer for every flow: notes

Built 2026-12-02 and 03 on `batch/UX24`, cut from 0.9.258 and merged with 0.9.259 (MSB1), by one Opus session; the brief is
`docs/queue/UX24.md`, the pictures it draws to UX19's set C (`docs/studies/ux19/c/`, mockups 18 and 19, the kit's `sankey()`).
**No month moves:** no file the month runs changed. `Sankey` and `TradeRiver` are new and pure, `SectorFlow` gained one static
method (`sankey()`) that only the Operations card and SankeyCheck call; the playtest's trace is the same, so no ensemble is owed
(`moves_playtest=no`). `★` is a design choice Jerus may overturn.

## 1. What was built

- **`Sankey`** (pure): a flow as nodes in columns and links between them, each link FLOW, ABROAD (hatched) or CLOSING (the
  difference that makes a node foot, outlined). The builder puts a link (a zero draws nothing; a negative, a figure that is not one,
  an end that is no node and a band that runs back are refused and listed in `refused()`) and `close(key, before, after)` adds the
  one CLOSING band a node needs, on the side its sign sends it; `foot()` lists every node whose ins and outs differ by more than the
  unit's tolerance (a cent for money, a unit for units). `layout(w, h)` is the mockup kit's `sankey()` in Java: columns, a node as
  tall as the larger of its ins and outs at one scale, the bands stacked in link order, a band under `MIN_PX` drawn at `MIN_PX`
  (the sums untouched) and counted by `hairline()`, the labels outside the first and last columns and on a halo over the middle
  ones, pushed apart; `tallFor()` the height a column of labels needs.
- **`ui/SankeyPane`** (the one drawer): through `Kept` (made once by `Kept.of`, told its Sankey by `set()`, its shapes in a pool of
  its own, painted again only where the Sankey, the size or the zoom moved), the heads over it, the camera's foot (−, the zoom, +,
  Fit) under it, an overview in the corner while zoomed. A band's tooltip says from, to, the figure and its share of the source; a
  node's its name, figure and note; under the pointer a node lifts its own bands. **The one ribbon painter** is
  `SankeyPane.ribbon()`: `SectorScreen.ribbon()` (the refinery's and the industries' pictures) calls it, their layouts untouched.
- **The camera** (`SankeyPane.Camera`, the screen's, never saved): zoom 1 to `MOST_ZOOM` (800%), the layout done again at the zoom so
  the text keeps its size and the hairlines open; the wheel zooms at the pointer, a drag pans, a double-click on a node zooms until
  it stands half the view and centres it, Fit (and the river's chip, and another subject) goes back to fit.
- **`TradeRiver.of`** (pure, was `TradeScreen.bopRiver` and its own painter): sold abroad, income and capital in on the left;
  bought abroad, income and capital out on the right; THE MONTH between; the month's deficit (left) or surplus (right) its
  CLOSING band, so THE MONTH foots by construction and the band is `|balance()|`. Every figure is ForeignAccounts' getter.
  Sold abroad is a door to What we trade.
- **`SectorFlow.sankey`**: what goes in, the plant, what comes out, each band a row's `moneyHome` (FLOW) or `moneyAbroad`
  (ABROAD); a row's negative money goes to a "back" node on the other side; the plant's margin is its CLOSING band
  ("Sales past its inputs" in, or "Inputs past its sales" out).
- **Trade's Month page** draws the river on the pane (`TradeScreen.river`), the old `Flow`, `River`, `bopRiver`, `riverBar`,
  `ribbon`, `labelTops` and `bandLabel` gone (252 lines out). **The Operations card** (`SectorScreen.flowCard`) draws the Sankey
  over its rows, the rows, the ring and the throttles as they were, the chevrons gone.
- **Shared pieces, added beside** (named here as the brief asks): `KeptBench.painted()` and `partsOf()` a SankeyPane branch each,
  beside the refinery's and the industries'; `KeptBench`'s new hands `sankeyPanes()`, `tradeRiverPage()`, `tradeRiverChip()`,
  `sankeyClick()`; `MoneyBench.riverBands()` and `riverFaults()` read the river's Sankey; `PagePictures` takes
  `-Dpictures.river=true` to picture the Month page on the river; `AllChecks` SankeyCheck in HARNESSES and DISPLAY; CLAUDE.md's
  count of interface files (99, Stale's firm finding).

## 2. The calls (★)

- ★ **Fit is 100%.** The brief's "fit, 100% and 400%" are two names for one zoom here (the camera's zoom 1 is the whole Sankey in
  view), so SankeyCheck foots every width at fit, 200% and 400%.
- ★ **The camera is the screen's, one per place** (`riverCamera`, `flowCamera`), passed to `SankeyPane.of`, so a page built new
  draws at the same camera and the clock's redraw never moves it. It goes back to fit on a new subject (another business), on the
  river's chip, on Fit and on a new city; coming back to the same business keeps its zoom.
- ★ **At fit the wheel scrolls the page**: a zoom-out at fit is not consumed, so the page under a Sankey still scrolls; a zoom-in
  zooms. A single click on a node with a door opens it; a double-click focuses.
- ★ **Tones are Palette's field names** (`"MONEY"`, `"BUSINESS_DARK"`), resolved by reflection in the pane, so the pure model names
  a colour without importing the interface; SankeyCheck holds every tone drawn to a Palette colour. THE MONTH is `TEXT_LABEL`.
- ★ **A Node carries a note** (an eighth field): the tooltip's line under the figure (the river's "mostly steel $1.2M, coal $340K",
  a row's units, the plant's rate).
- ★ **The difference is computed once**, in `Sankey.Builder.close()`: the river's closing band is that difference, and SankeyCheck
  holds it to `|balance()|` from outside.
- ★ **The big city** of section 3 is MoneyPagesCheck's city of millions (the young town with every stack 10,000 times, a month
  played): the suite's own big city off LongPlaytest's fixture, in seconds. The 2,400-month playtest city is in the pictures.
- ★ **The helper is `SankeyPaneSections`, not `SankeyPaneCheck`**: it has no main (SankeyCheck runs its sections 4 and 5), and
  `tools/pick.sh` reads every `*Check.java` as a harness.

## 3. The checks

**SankeyCheck** (new, in AllChecks and DISPLAY), its five sections from the brief:

1. The arithmetic on fixtures (foot, the tolerances, zero, negative, not a figure, no node, runs back, close on both sides and
   within a cent, MIN_PX leaving the sums alone).
2. The layout to scale at the panel's width, Wide's and 900 x 600: every ribbon leaves a node's right edge and reaches another's left,
   inside each, each node's ribbons stacked to its height at the scale to a px; a band skipping a column; hairlines; the labels'
   sides; a crowded column at `tallFor()`.
3. The young town played 24 months (months 20 to 45: 6 with a deficit, 1 with a surplus, 182 Sankeys) and the city of millions
   (2,272,590 people, 26 Sankeys): the river's bands are their getters, its closing band `|balance()|`; every sector's inputs sum to
   `inputsMoney()`, its outputs to `revenueMoney()`, each band to its row; `refused()` and `foot()` empty; every Sankey to scale at
   both widths; every tone a Palette colour.
4. The pane kept (KeptCheck's `picturesKept` on Trade's river and Retail's Operations, six months each: the same pane handed back,
   every shape kept, repainted on a month the Sankey moved, nothing painted on a redraw in the same month, the page equal to one built
   new), and the page's scroll held across a month.
5. The camera: a fixture whose hairline opens by 400%; on both pages, fit on open with every box in view, a zoom and a pan held
   across a month and equal to a page built new at the same camera, every width footed as painted at fit, 200% and 400%,
   `hairline()` the layout's own, the count never rising fit to 800%, a double-click on the smallest box putting it in view zoomed,
   and the river's chip (or another business and back) fitting again.

**Each section red by a mutant** (compiled into scratch, the worktree untouched; `target/ux24/mutations.txt`):
1. `close()` never closes a gap on the left: 2 FAIL ("close() puts the difference in on the left as a CLOSING band, and it foots").
2. No MIN_PX floor in the layout: 5 FAIL ("every ribbon ... stacked to its height").
3. The river drops capital in: 3 FAIL ("the river's sold abroad is getExports() ... its closing band |balance()|").
4. The pane paints on every set: 3 FAIL ("a redraw in the same month paints nothing").
5. `of()` ignores the screen's camera: 4 FAIL ("the page equals a page built new at the same camera").

**The named harnesses, on the gate box** (`./batch-check.sh SankeyCheck MoneyPagesCheck SectorFlowCheck RefineryViewCheck
IndustryViewCheck UiSteadyCheck KeptCheck KeptTimingCheck`, 558 s, exit 3): seven green; KeptCheck's one red is main's known
PAPER fixture ("the books hold one piece of every kind of paper PAPER names", HT1-H2's row), every other of its
assertions green; KeptTimingCheck soft there (only `--timing` judges speed, GR1). SankeyCheck takes 8 s on the box.
`./batch-check.sh --fast` green; Stale 0 firm findings; the pick ALL (AllChecks changed), review not needed.

**Timing: no dial raised.** `--timing KeptTimingCheck` on the laptop under a dozen builders: 30 FAIL, on pages this batch does
not touch (Policy, Household money, Rankings, the Sectors list, Trade's Overview) as on those it does: the laptop's load, not a
verdict. The pages it touches, measured back to back with KeptTimingCheck's own `pageCost` on the young town, main's classes and
this branch's alternating (a scratch driver): Retail's Operations' kept month 45.4 and 35.5 ms on main, 41.7 and 41.7 here;
Restaurants' 23.6 and 17.7 on main, 23.2 and 23.7 here - inside main's own spread. The nightly's hard run on the box judges it.

**The first dry run** (`/home/jerus/cbs/runs/cbs-gate-UX24-0jkL8bZL`, on 0.9.260 with UX14 merged, suite 2,920 s) stopped on
two reds, both this batch's, mended: NewGameCheck 19 ("every figure, flag and word of the last city's is put back": the cameras'
`x`, `y` and `zoom` - `TradeScreen.leaveCity()` and `SectorScreen.leaveCity()` now fit them, so a new city's Sankeys open
whole) and TimingCheck ("AllChecks.DISPLAY ... is every harness that starts the toolkit", read from each harness's own file:
SankeyCheck's main now starts it, not its helper).

**The second dry run** (`/home/jerus/cbs/runs/cbs-gate-UX24-3Qc9uNc7`, at 37331c93d on 0.9.260, suite 2,925 s): gate exit 0,
known reds only (DenominationCheck, GroundSkipCheck, HoldersCheck, HousingDoorCheck, KeptCheck, LongPlaytest, MonetaryCheck,
OrderDoorCheck, PlanCheck, RailDrawCheck, RoadCheck); NewGameCheck and TimingCheck green.

**Pictures** (`ui.PagePictures`, `-Dpictures.river=true`, on main's classes and this branch's), in `docs/queue/UX24/`: Trade's
month (098 in the panel, 201 wide) and the first business's Operations (052, 162: Construction on the young town,
Manufacturing on the big city), on the young town (playtest 120, month 124) and the
big city (playtest 2400, month 2,406), before and after.

## 4. For the manual

(The manual is not this batch's; for whoever writes its next edition.)

- **Trade, The month, river**: the month's money across the city's edge as one flow - what came in on the left (sold abroad,
  income and capital), what went out on the right, the month in between; the deficit or surplus is the outlined, hatched band that
  makes the two sides equal. Hatched bands are abroad. Click Sold abroad to open What we trade.
- **Sectors, a business, Operations**: the card now opens with the business's month as a flow - what goes in, the plant, what
  comes out - over the rows as before; the plant's margin is the outlined band.
- **Zoom on any flow**: the wheel or + and − zoom (to 800%), a drag pans, a double-click on a block zooms to it, Fit shows it whole;
  the corner shows where you are. Bands too thin to see at the whole are drawn at their thinnest and open as you zoom.

## 5. Left for Jerus

Nothing to decide. The calls above stand unless he overturns them.
