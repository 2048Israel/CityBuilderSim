# UX25 - every sector's own picture: the notes

Builder: Claude (Opus), headless, branch `batch/UX25` cut from main at e6b876934 (0.9.280).
Brief: `docs/queue/UX25.md`. Interface only: no model change, no save change.

## What the source showed first (a probe on main, not committed)

A scratch probe (`target/probe-src/.../UX25Probe.java`) read every sector the brief names on ChainViewCheck's two
cities (the young town, `probeTodayCity` + 3 months; the city of millions, every stack x10000 + 1 month):

- **No buildings standing** on either city: Manufacturing, Automotive, Food Processing, Materials, Oil, Luxury
  Retail, Gold Mining, Business Services (no templates). So the check's towns must be given them by fiat.
- **The city of millions runs every sector at about 1e-6** (its power ratio 0.0035, water 0.0064): every band
  would be a hairline. It is no picture's big city.
- **Recipe at the run against the books:** Industry and Agriculture make exactly the recipe at the run
  (difference 0.0 on both cities). The recipe's uses at today's rate differ from `Input.needed` by 0.14-0.33%
  (the rate moves after the month is struck). The shops' and kitchens' purchases are pantry top-ups, not the recipe:
  Retail bought 359 of grains against a recipe of 1,186 with 660 on hand. So the money sectors are drawn by money.
- **The trade record against the rows:** buyer and seller sums agree with `fromCity`, `imported`, `soldHome`
  and `exported` on every traded row, except the money-only rows: Freight's diesel (0 units in the row, 197.6
  imported in the record) and Construction's materials in the city of millions (2,124 against 55.3M).
  Retail's, Restaurants' and Real Estate's products have no market, so no record.
- **The income identity** holds on all 30 sector-cities to a ten-thousandth of a cent:
  `revenueMoney - inputsMoney = PROFIT - (the LINE rows between INPUTS and PROFIT, signed) - SALES_TAX`. The
  sales-tax row stands above the inputs line, so the brief's "rows below inputs" would miss it by exactly that row.

## The design (decided before the slices)

Calls marked ★ are the builder's, taken where the brief left it open or where the source said otherwise.

### SectorView (model package, pure, read-only)

- `covers(s)`: not `Refining`, not `IndustryView.covers`. `formOf(s)`: GOODS for `GOODS_MAKERS` (Industry,
  Materials, Manufacturing, Agriculture, Food Processing, Automotive, Oil, in `Sectors.KEYS`' order), MONEY for the
  rest, so a sector added later is drawn by money until named. `UNIT = 1` (units), `CENT = 1e-5` (thousands).
- `View(sector, form, unit, counted, rate, standing, onSite, feeds, works, products, closing, power, tank,
  added, recordSales)`: the brief's thirteen and two more ★: `added`, the ADDED band's split into the income
  rows, and `recordSales`, the trade record's sales by good, which `booksGap()` reads.
- **Feed** `(good, name, needed, parts, money, moneyAbroad)` ★ `moneyAbroad` added so a part's money is the
  books' and not a price times units. Parts, counted: CAPTIVE (`Output.captive` of a good it makes and uses),
  HOME by seller off the trade record (`IndustryView.parties`), a HOME part with a null party for what the
  books bought at home past the record ("no seller recorded"), WORLD (`In.imported`), and in the goods form a
  STORE draw. A row with no good has one part whose units are its money: party `Sectors.FREIGHT` for the
  rows Freight bills (`Haulage.BILLED_AS`, `FreightView.RAIL_BILLED_AS`, `PortDivision.BILLED_AS`), null
  otherwise. `moneyOf(part)`: HOME parts share `money - moneyAbroad` by units, WORLD takes `moneyAbroad`,
  CAPTIVE and STORE none.
- **Works** `(template, standing, onSite, run, uses, makes, oneMore, binds)` ★ `binds`, the throttle's name
  (`SectorFlow.THROTTLES`) where the least ratio is under 1, else null: every kind runs at the sector's rate,
  so the binding gate is the sector's and is named on each works. `run` = the product of `Plant.ratios()`;
  `uses`/`makes` = standing x the template's per-unit recipe x run. A money sector with flows and no
  template (Business Services) draws one block with a null template ★.
- **Product** `(good, name, made, fromStore, intoStore, takers, money, moneyAbroad)`. Takers, counted: HOME by
  buyer off the record, a null-party HOME part for what the books sold at home past the record, WORLD
  (`Out.exported`). A good with no market sold at home goes to the households where the model's household
  basket buys it ★ (mockup 23's meals). Rows with no good: `HOUSEHOLD_SERVICES` the households,
  `POWER_SOLD` the city (the grid), the work sold abroad the world, Freight's billed rows each buyer whose
  `otherInputParts()` holds the paired name (the rest null), every other row null ("Buyer not recorded").
- **Band** `(label, amount, kind, in, good, works)` ★ `in`, `good` and `works` added so the check can foot
  each works and each good; `amount >= 0`, `in` says the side. Kinds: RECIPE (a works' tonnes out less in;
  gain in, loss out), STORE (a product's "From the store" in and "Into the store" out; a feed bought past
  the recipe "Into the store"), ADDED (money form: revenue less inputs, in when positive), and two more ★
  the source made necessary: FLEET (the vans, trucks and the lorries' diesel a goods maker bought for its
  fleet, which no recipe uses) and IDLE (the recipe at the run past what the books made; 0 on every city
  probed, kept so a gap shows rather than hides).
- The goods form closes each feed good with its store: a draw (STORE part) where the recipe at the run and
  the fleet took more than the month bought, "Into the store" where less ★ (the rate moves 0.1-0.3% after the
  month is struck, so the recipe at today's run is not quite `Input.needed`).
- **Money per works** ★: in the money form each kind carries the sector's money in proportion to its
  products' value at the run (its `makes` at the month's money a unit), by standing where nothing is made;
  `share(w)` sums to 1, so each works foots by construction and the check holds the sector's sums.
- **Tank** `(held)`: `Held(good, units, money)` for each good with `Out.stock > 0`, its money at `Out.price`.
- **After a load** ★: the goods form draws nothing and says a month must run (the units are not saved:
  IndustryViewCheck 10's rule); the money form draws the books' money, saved, with one null HOME part and
  the WORLD part, and says in one line that who sold and who bought shows once a month has run.
- `foot()` and `booksGap()` as the brief has them; the gap is money, the books' sales less the record's.

## What was built (slices, each reviewed and committed by the builder)

- **A, the model** (9044096ca): `SectorView` (861 lines) to the design above; `IndustryView.INDUSTRIES` gains Gold
  Mining (the tenth; `IndustryViewCheck` section 1 restated from nine to ten, a gold town from
  `GoldMiningCheck.town` added so a fixture draws it), `Origin.STORE`, the five roofs and `roofOf` for every
  sector, `IndustryPicture.roof()`'s five outlines. Gold's colour `#d9af37` and its unit "oz" in
  `IndustryView.unitOf`. IndustryViewCheck all OK before and after (88 OK lines, then 100).
- **B, the layout** (e42bc11cf): `SectorPicture` (about 1,550 lines): sources by seller, works filled to their run
  (amber where a gate binds), the tank under its roof, the takers; ribbon tips; the strip; the words;
  `scaleWords` of its own to three figures (IndustryPicture's reads "0 t" on a small city), and
  `IndustryPicture.figureOf` writes money for the unit "$". A probe laid out all 14 at 1,389 and 2,400 wide on the
  young town given every sector: every ribbon on two places' edges, every place's ribbons stacking to its
  height, nothing off the frame.
- **B2, a trace** ★: Restaurants at month 102 drew its home foods as "No seller recorded". Not a fault: the money
  is the month the books closed on, the units and the trades the month the plants just ran (SectorFlow's two
  months), and that month its larders were above target (`Sector` pantry ask, `max(0, target - pantry)`), so it
  bought none. The foot says so in one line ("...paid for in the month the books closed on; the month just run
  bought none, so no seller is on its record"). Also found: Construction's materials in the record exceed its
  `fromCity` (82-88 against 216-219), because the buyer's row is cleared at the strike and draws made before it
  are put back for sellers only (`Markets`, "SELLER SIDE ONLY, and on purpose"): the record's parts stand.
- **C, the screen** (9eb1bf339): `SectorScreen.monthPage` puts `Kept.scope("picture", ...)` first for every
  covered sector (one line, so UXM1's hook has the page as UX21 left it); `sectorCard`, `SectorPane` on
  `pictureCamera` (UX24's `SankeyPane.Camera`, no camera of its own; wheel, drag, - / + / Fit), `sectorStrip`
  through a `cellStrip` the industries' strip now shares (same nodes), ribbon tips, a click on a seller or taker
  opens it. `flowCard`'s Sankey and `SectorFlow.sankey` with its helpers removed (`outNote` kept: the books'
  statement reads it). SankeyCheck lost the lines that read `SectorFlow.sankey`; its pane sections 4-5
  (`SankeyPaneSections`) moved from a sector's Operations Sankey to its The books Picture Sankey, the busiest
  by that Sankey's links, every assertion kept. Shared: `SankeyPane.control` private to package-private.
- **D, the check** (b70985f82, two slices): `SectorPictureCheck`, sections 1-8 as the brief's guard, on the young town
  given every sector (`probeTodayCity`, three months, then by fiat two each of the first three kinds of the eight sectors the
  town lacks, two coal plants, two water works, eight oil sites, a hand to staff them and wires to the load, three months:
  all fourteen covered sectors run, 2-8% rates) and the big city (`probeCity`, `probePlay(2400)`, one month more). Its line
  in `AllChecks.HARNESSES` after IndustryViewCheck, and in `DISPLAY` (section 8 opens the bench). Calls the slices made,
  reviewed and kept:
  - section 3: where the trade record holds more home units than `In.fromCity` the parts follow the record (B2's
    Construction finding): the assertion is home parts = the larger of the two, each such feed counted and named. The
    households' parts of a good with no market (the basket's remainder) are not on the record and are held to at most
    the row's home sales less the record's;
  - section 7, restated from the brief: "the twin's home parts carry no party" holds for every good; a row with no good
    takes its party from its own name (Freight's bills, the households, the city), so after a load it keeps it, and the
    check holds those to the original's;
  - section 5 lays out at 1,200 (IndustryViewCheck's frame for 1,389 x 868), Wide's 1,180 and 2,400 (the pane at 200%);
    the pane on the bench is 1,376 wide at 1,389, and section 8 holds what it paints at that width and at 250%.
- **A fault section 7 found, mended in the model of this batch** ★: `SectorView.shares()` weighed each kind by its makes
  at the money per unit its takers took; after a load the takers' units are the books' money (no month has run), so the
  money form split Business Services' kinds by units made (.417, .417, .167) and not by value (.276, .431, .293). Each
  good's money is now shared among the kinds that make it by what they make (no taker's units read), the same before and
  after a load.
- **KeptBench** (834324185), beside UX24's hands, nothing shared changed: `sectorPanes()`, `sectorCamera()`,
  `sectorPainted(pane)`, `sectorView(pane)`, `sectorWheel(pane, x, y, f)`; `painted()` and `partsOf()` each gained one
  `instanceof SectorScreen.SectorPane` line, as UX24 added SankeyPane's. SectorPane gained `parts()`, `viewWidth()`,
  `viewHeight()` and `wheel()` for them.
- **E, two mends the named checks found** (c8aca0ebb, 2f42ea8dc):
  - BooksPanelCheck, in the panel: Automotive's feeds cell ran 3 px past its card. The panel's strip is two cells across
    (`stripAcross`, shared, unchanged), a line about forty letters, and "from the city: <seller> +n" with "15.5 t · $1,265"
    beside it was longer. The strip's feeds and sales now name their biggest party on a line of its own ("most from",
    "most to", the rest as "+n"), and the tonnes and money sit beside short labels ("from the city", "to the city"), the
    industries' strip's habit. The sales cell names its biggest buyer and the city's total, where it named two buyers.
  - KeptCheck section 47: the landlords' The month now weighs each kind its picture draws (the strip's "one more" line,
    `BuildCard.investors`), and it built a housing forecast for each (8 on 8). `SectorView.of` now builds one forecast a
    draw (`BuildCard.homes(game, sector)`, KT3's rule, null for every sector but the landlords) at the first kind weighed,
    and the check is restated (below).

## Shared pieces touched, and the hook point for UXM1

- **The hook:** `SectorScreen.monthPage` has one line more, first: `if (SectorView.covers(sector))
  page.getChildren().add(Kept.scope("picture", () -> sectorCard(...)))`. The page's other children are where UX21 left
  them; UXM1's lighting of a sector's plants can sit beside it or on `SectorPane`'s click (`opener`) without touching it.
- `SankeyPane.control` widened from private to package-private (SectorPane's -, + and Fit are the same controls).
- `SectorScreen.shapes`, `ribbon` and `box` gained overloads taking ribbon tips and a click per box; the old signatures
  call them, unchanged in what they draw. `industryStrip` draws through a new `cellStrip`, the same nodes.
- `KeptBench`, above. `KeptCheck`: section 47's javadoc and its two checks on the landlords' page (below), no helper or
  shared method changed. Nothing in `ui/Pieces`, `Kept` or `UiSteadyCheck` changed.

## Checks restated (a stranger's review is owed at "mends at")

- `IndustryViewCheck` section 1: nine industries to ten (Gold Mining), its roof PIT; a gold town added so a fixture draws
  it. Green before and after (88 OK lines, then 100).
- `SankeyCheck`: the lines that read `SectorFlow.sankey` (`operations()`, `band()`, four report checks) went with it;
  sections 4-5 (`SankeyPaneSections`) moved from a sector's Operations Sankey to its The books Picture Sankey (the busiest
  by links), every assertion kept.
- `KeptCheck` section 47 (KT2, KT3): "nor does the landlords' Operations page" weigh a building, and it builds no housing
  forecast. The landlords' The month now opens on their picture, whose strip says what one more of each kind would face,
  as the Investors page does: the page weighs each kind its picture draws once (the count from `SectorView.of`'s works
  with a template) on one forecast. The list's draws, folded or opened, still weigh none and build none; the Investors
  page and the statement's every gate are as they were.

## The checks (2026-12-05, on the laptop: the box held DK1's dry run, then an ensemble, then UXM1's gate)

- **The named, before the mends** (04cdc938e): SectorPictureCheck all passed on both cities (853 s), IndustryViewCheck
  (100 OK), RefineryViewCheck, SectorFlowCheck, SankeyCheck ("all OK", less sankey's lines), UiSteadyCheck and
  PanelPagesCheck green; BooksPanelCheck one red and KeptCheck section 47's two, both this batch's and mended (E).
- **After the mends and main's merge** (a57a91e8f, NRD1's 0.9.281 in): SectorPictureCheck all passed, BooksPanelCheck
  all OK, PanelPagesCheck green, PrizeCheck "all 283 ok" (NRD1 retired its known-reds row), KeptCheck 47 green, and four
  KeptCheck reds, all the laptop's:
  - section 60's two paper fixtures: box-tuned, red on main on the laptop (NRD1's control, the memory's note);
  - section 83, Household money's pixels: red on the laptop in UXM1's and UX23's trees too, a page this batch leaves alone;
  - section 48, Construction's The month's pixels (558 and 551 px at months 1528 and 1541, in the picture's band) ★. A
    helper ran KeptCheck's own city to section 48 in a probe (`target/probe-src/ham/citybuildersim/UX25Kept48.java`, not
    committed): with `-Dprism.order=sw`, the box's renderer, the kept and the new page are the same pixels at 1517, 1528
    and 1541, and every node of the picture is equal, property by property. On the laptop's D3D it comes back (560 and
    549 px), and with `-Dprism.cacheshapes=false` on D3D it is gone. D3D draws a Path or SVGPath from a cached mask once
    it has been drawn twice unchanged (`CachingShapeRep`, threshold 2): the kept picture's icons (`Pieces.makeIcon`,
    stroked SVGPaths, the same each month) come from the cache, the new page's are drawn afresh. Section 109 (Retail's
    The month) shows the same band within SHADE_LEVELS. Not mended here: `AllChecks.command` is everyone's, and a
    `-Dprism.cacheshapes=false` for the laptop's display harnesses is the orchestrator's call (it may clear 83 too;
    not tried).
- **KeptCheck on the box**: started there at 13:03 under a reservation, and stopped two minutes later when HF1's dry run
  came; the box's verdict comes with this batch's own dry run (the pick is ALL).
- **Main since**: UXM1 shipped 0.9.283 at 13:02. A trial merge (in a spare worktree, aborted) meets one hunk in
  `SectorScreen`'s reset: this branch's `pictureCamera.fit()` where main has `flowCamera.fit()` and UXM1's three `under*`
  lines; the merge keeps `pictureCamera.fit()` and UXM1's lines, the rest is generated docs. Merged at SHIP, before the dry run.
- **`./batch-check.sh --fast`**: compile OK, the maps regenerated, Stale 0 firm findings. **The pick**: ALL (AllChecks
  changed), so the dry run owes the go.

## The pictures (before and after, on one main)

`ui.PagePictures` at 1,920 x 1,080, `-Dprism.order=sw`, 2026-12-05, the before on main e379d7ed8 (0.9.281, a spare
worktree), the after on this branch at a57a91e8f (that main merged); the PNGs in `target/pictures/{before,after}-{young,big}/`
of the worktree (not committed: a non-.md file on main refuses the kept dry runs).

- **The cities:** the young town, `playtest 102` (the playtest's city grown to month 107); the big city, the playtest's
  2,405-month city saved to a scratch slot 8 (`target/ux25-bigsave`) and played one month (2,406).
- **The sectors:** Industry (FoodIndustry, a goods maker: bakeries and food mills, drawn in tonnes), Retail (a money
  sector) and Restaurants (money, a kitchen under its roof). Food Processing stands nowhere at month 107; Restaurants
  stands nowhere in the big city.
- **The pages:** `051-...-the-month.png` in the panel, `140-...-the-month-wide.png` in Wide (and `-whole` where the page
  scrolls). Before: The month opened on "What goes in, what comes out" with the money Sankey at its head, the plants' ring
  under it. After: the picture first and its strip (Wide), or the strip and its door to Wide (panel); then "What goes in,
  what comes out" with no Sankey. In the panel the strip's feeds read "from the city 18.6 t · $291", "most from Agriculture".

## For the manual (not this batch's to publish)

- **A business's The month opens on its picture**, for every business that had none (all but the refinery and the ten
  materials industries, Gold Mining now among them). Left to right: who sold it what (each business by name, "Bought
  abroad", "Its own works", "Out of its store", and "No seller recorded" where the books paid for something no seller is
  on the month's record for), each kind of building filled to the share of its nameplate it ran at (amber where staff,
  power, water, roads, a well or freight held it back; one more of it as the build card would weigh it), what it holds
  under its roof (a shop, a kitchen, an office, a building site, a depot), and who took what it made.
- **Two measures.** Factories, farms, food plants, car plants and oil are drawn in tonnes: what a recipe adds (a bottling
  plant's water) or loses (a press's oil cake) is a band of its own, as is what went into or came out of the store, the
  fuel and vehicles bought for the fleet, and what was made past the recipe or not made at all (a well past its best).
  Shops, restaurants, offices, landlords, builders and Freight are drawn in money: what they bought, what they sold, and
  the value they added split into the income statement's rows (wages, interest, depreciation, profit).
- **After loading a save** the money picture draws the books' figures with no split by seller or buyer, and says so; the
  tonnes picture waits for a month to run.
- **The camera** is the Sankeys': the wheel zooms at the pointer, a drag pans, -, + and Fit under it. A click on a
  seller or a buyer opens that business. The money Sankey that stood on The month is gone: the picture took its place
  (the books' own Picture Sankey stays on The books).

## The trace at the defaults

- **Byte-identical.** `LongPlaytest` (2,405 months) with `-Dplaytest.trace`, `--here` on the laptop, on main 58fc408b7
  (0.9.280, a spare worktree) and on this branch at 04cdc938e (main merged), 2026-12-05: all eight files the same byte
  for byte (`cmp`: bank, bonds, build, house, labour, month, pop 2,405 lines each, borrow 32; bank's md5 eb2c75586d95...),
  both runs green. So no ensemble is owed. Since the proof the batch touched `SectorView` (a pure view no month reads),
  `SectorPicture.strip` (words on a screen) and `KeptCheck`, and merged main at e379d7ed8 (NRD1, 0.9.281, whose own
  notes prove its trace byte-identical to 58fc408b7's): the trace stands.

## Paused (2026-12-05, 14:00, the budget stop: Codex finishes UX25 from here)

REV-UX25 on 1d26b8d20 said not SHIP until P1 is mended, and asked for all four mended, each with its check line and a
mutation shown red, then "mends at <commit>" for a short delta look, then the dry run.

- **0.9.283 (UXM1) is merged**: 8f1d3056f, the one hunk in `SectorScreen`'s reset kept as `pictureCamera.fit()` with
  UXM1's three `under*` lines (`opensLighting()`, `underPointer()` untouched); the maps after it in bdb739e77. On the
  merged tree, laptop: `--fast` compile OK, Stale 0 firm; MapHooksCheck all OK, UiSteadyCheck all OK.
- **P1 (SectorPictureCheck s3, money by origin): not done.** Where: the feed loop's money check at about line 537 and the
  product loop's at about 565; the label at about 605 says "(moneyHome and moneyAbroad)" but holds only their sum. To do:
  for each feed, the sum of `f.moneyOf(p)` over HOME parts is `in.moneyHome()` and over WORLD parts `in.moneyAbroad()`,
  within `SectorView.CENT`; the same for each product's takers against `o.moneyHome()` and `o.moneyAbroad()`; two new
  `report` lines, the old label reworded to "their sum". Mutation: in `SectorView.partMoney` (about line 755) move a
  dollar between the parts, e.g. the WORLD part returns `abroad + 1` and the HOME parts share `home - 1`: every sum holds,
  the new lines go red.
- **P2 (the shortfall view): not done.** No fixture causes a money view with a shortfall (an ADDED band out,
  `SectorView` about line 565, drawn to SHORT at `SectorPicture` 379-383) or a negative part (`feedDrawn`/`takerDrawn` < 0,
  `SectorPicture` 344), and no line counts one. The plan: a `readMonth(city, g)` called after each of the young town's
  AFTER months in `young()` (and once on the big city's last month in `big()`), which for each drawn money view of
  `SectorView.all(g)` counts the shortfall views and the negative-part views, and holds s2's money arm (each works'
  `worksIn` and ADDED in = `worksOut` and ADDED out), s6's sums (parts against `SectorFlow.of(g, s).inputsMoney()` and
  `revenueMoney()`, the added rows against revenue less inputs) and `foot()` empty; section 6 reports them per city. If the
  young town's months draw no shortfall (new shops stocking up in the first AFTER month likely do), cause one. Mutation:
  `SectorView` about line 565, `a >= 0` to `true` (a shortfall drawn on the in side): red only once a shortfall view is read.
- **P3 (`SectorView` :473, a draw weighs kinds it never draws): code mended in a8f2486b8, compiled, not yet run.** The
  goods form no longer lists a recipe kind with nothing standing or on site; the `@param works` javadoc says so. Its line
  is owed: in s3, for each view, `BuildCard.weighings` before and after a fresh `SectorView.of(g, s)` differ by the number
  of its works with a template, and every such works is `built()`. Mutation: put back `&& !(goods && recipe)` (the
  `recipe` boolean on the template's goods used or made): a goods maker with an unbuilt kind weighs more than it lists.
- **P3 (`SectorView` :640, the store gap): code mended in a8f2486b8, compiled, not yet run.** `goodFeed` counts the city's
  units as `city = max(fromCity, the named sellers' units)` for `bought` and the fleet, as its HOME parts follow the record.
  Its line is owed, with a fixture: in s3, on a drawn goods view, pick a feed whose named HOME sellers hold more than 2 x
  `SectorView.UNIT`, set its `Sector.Input.boughtLocal` to half the named by fiat, read `SectorView.of(g, s)`, put
  `boughtLocal` back in a finally; the line holds that view's `foot()` empty and its home parts the record's. Mutation:
  `bought = captive + home + landed` again: the good's units in exceed its units out by the gap, `foot()` red.
- **KeptCheck 48 and 83, 60's two:** the laptop's (the D3D shape cache, proved; see The checks). The box's verdict comes
  with the dry run.

**The next step:** write P1's two lines, P2's reader, and P3's and P4's lines and fixture in `SectorPictureCheck`; run
it (`./batch-check.sh SectorPictureCheck`, then each mutation in turn, reverted after), KeptCheck 47 still green (P3
narrows what a goods maker's The month weighs; 47 counts only the landlords), then `--fast`; push; mail the orchestrator
"UX25 mends at <commit>" with each finding's line and mutation. After REV-UX25's delta look: "UX25 dry run?".

## REV-UX25 mends (Codex takeover, 2026-12-05)

The Paused work above is finished by the checks below. The two view mends are a8f2486b8; the added guard is
cb682dd60, `SectorPictureCheck` sections 3 and 6. No simulation, save, shared screen method, or UX26 banner changed.
One read-only foreground helper checked the P2 fixture and reported the run logs in short reports; the installed
`cbs-bus start` returned usage, so the available subagent tool supplied that helper. The builder kept the diff,
decisions, checks, records and commits.

- **P3, kinds weighed (:473).** Section 3 measures `BuildCard.weighings` around a fresh `SectorView.of` and holds
  the increase to the templated works listed, each built or on site. Both cities have eleven unbuilt goods kinds,
  so the premise is present. The null-template service block keeps its existing meaning. The initial box run
  passed both cities (157.6 s).
- **P3, the store gap (:640).** `storeRecordFixture` picks a drawn goods feed with named home sellers above
  twice `UNIT`, halves `Input.boughtLocal`, reads a fresh view, and restores the field in `finally`. Home parts
  must still equal the sellers' record and `foot()` must stay empty. Young: Automotive/Fabricated steel,
  82.984 in the buyer row against 165.968 in the record; big: Industry/Crops, 16.963 against 33.927. Both pass.
- **P1, money by origin.** Section 3 separately sums HOME and WORLD money for every feed and product against
  `moneyHome()` and `moneyAbroad()`, within `CENT`. The earlier total-money checks remain and now say "their sum".
- **P2, the shortfall.** `readMonth` reads every drawn money view after each of the young town's three AFTER months
  and on the big city's last month. `readMoneyView` counts shortfalls from the model's inputs exceeding revenue,
  independently of the ADDED band's direction; it counts negative-part views too. Every observed view holds
  section 2's works balance, section 6's parts and added-row totals, and empty `foot()`. A shortfall or negative
  part also runs the existing scale, endpoints, stacks, figures, and frame checks at all three sizes.
  ★ A returned home payment, offset abroad in the same statement split, supplies a deterministic negative-part
  fixture without changing total inputs or income rows; both fields are restored in `finally`. The young town's
  shortfalls must come from its played months. No premise or conservation assertion was weakened.
- **First full run of all mends:** on the box, all passed (158.4 s). Young: 22 money views, 5 shortfalls,
  4 negative-part views; big: 7 money views, 0 shortfalls, 3 negative-part views (each count includes its returned-payment
  fixture). Negative fixtures: Restaurants/Bakery goods and Retail/Bread. Every affected picture passed all three sizes.

### Mutation evidence (uncommitted mutations, each restored immediately after its run)

- **P3 :473:** restore the exception for a goods kind with a recipe and nothing standing or on site. Named
  `SectorPictureCheck` on the box exits 4: exactly the two new fresh-draw/built-kinds lines fail (one per city,
  `all built false`). P1, P2 and the store fixture stay green. Kept in `target/ux25-p3-weigh-harness.log`.
- **P3 :640:** change `bought = captive + city + landed` back to `captive + home + landed`. The box exits 4:
  exactly the two new half-boughtLocal fixture lines fail. Young, Fabricated steel: 307.06 in / 224.08 out;
  big, Crops: 244.24 in / 227.28 out. Home parts still hold the record; the store accounting is what fails.
  All other new checks stay green. Kept in `target/ux25-p3-store-harness.log`.
- **P1:** where HOME and WORLD are both present, `partMoney` returns WORLD money plus 1 and shares HOME money
  minus 1. Thus every total still holds. The named run exits 4 with exactly three origin-line failures:
  young products, big feeds, big products, each HOME -1 / WORLD +1. Both cities' feed/product total-money checks,
  P2 and both P3 checks stay green. The laptop ran it one at a time under the script's 57% admission because
  UX26 reserved the box. Kept in `target/ux25-p1-origin-harness.log`.

- **P2:** change the ADDED band's `a >= 0` to `true`. The named run exits 4 with exactly the new observed-month
  balance line red in the young town: 22 views, 5 shortfalls and 4 negative-part views still counted. Freight,
  Luxury Retail and Restaurants at m31, and Freight and Luxury Retail at m35 fail; Freight/Rail Spur at m31
  has 94.83888 in / 14.24589 out. The final-month-only checks stay green, proving why intermediate reads are
  needed. Big city, geometry, negative fixtures, P1 and both P3 lines stay green. The script used the laptop
  while UX26 held the box. Kept in `target/ux25-p2-short-harness.log`.

All four mutations are restored, with the source diff for `SectorView.java` clean.

### Final positive checks and handoff

- Restored `SectorPictureCheck` on the gate box: **210 assertions, zero failures, 153.9 s**, exit 0. The young
  town still exercises 22 money views / 5 shortfalls / 4 negative-part views; the big city 7 / 0 / 3. Log:
  `target/ux25-final-SectorPictureCheck-harness.log`.
- The new report lines in `SectorPictureCheck.java`: P1 feeds 647 and products 653; P3 visible kinds 663 and
  store gap 689; P2 observed balance/coverage 1038 and geometry 1042.
- Full `KeptCheck` on the gate box: **ALL OK**, 7,813 OK lines, 610 s, exit 0. Section 47 keeps the list at
  zero weighings and forecasts; landlords' The month weighs its eight shown kinds on one forecast, Investors
  fourteen on one forecast. Its redraw, reuse and unchanged-draw checks all pass. Monocle started and no display
  checks skipped. Log: `target/ux25-final-KeptCheck-harness.log`. The laptop's earlier 48/60/83 reds do not occur.
- Final `./batch-check.sh --fast`: compile OK (3 s), maps regenerated, **Stale 0 firm findings**, exit 0.
  Log: `target/ux25-final-fast.txt`. The box reservation was released immediately after the final named checks,
  for HF1's dry run as the orchestrator instructed.
- Latest main comparison: origin/main is still 86e6984b5, the branch's merge-base; no new source merge is due.
- `sh tools/pick.sh origin/main HEAD`: **ALL 306 harnesses** (AllChecks changed); review line: **not needed —
  no money, saves or threading in the diff**. The explicitly requested REV-UX25 delta review is still owed.
  No `--pick` run, dry run, or ensemble has been started.
- The trace proof above stands: these mends change the pure view and its guard only. The provisional marker
  remains for REV-UX25's delta look; the ALL dry run still waits for SHIP and the orchestrator's slot.

### Delta review and HF1 merge before the dry run

REV-UX25d said **SHIP on 5e3e65e05**: all four mends hold, UXM1's hooks survive, and nothing was weakened
(orchestrator's 20261205-154105 mail). The orchestrator's 20261205-163848 mail reported HF1 shipped as 0.9.284,
main 102e9d5de, and authorized this dry run next on the box.

Merged that main before the dry run. Only generated indexes conflicted; `--fast` regenerated them, compile OK
(83 s), Stale **0 firm findings**. A read-only helper checked the automatically merged shared sources:
`pictureCamera.fit()`, UXM1's reset/lighting hooks and the picture-first month remain; HF1's ladder skin/bounds
changes and its KeptCheck search/wait changes arrive together. UX25's section 47 assertions are retained.
No additional model or save change was made. The dry run's exact pair and retained directory are recorded below.

### First dry run: HF1 exposes two harness gaps

The orchestrator-authorized dry run of UX25 `994c22910` against main `102e9d5de` exited **1**. Retained on
the box at `/home/jerus/cbs/runs/cbs-gate-UX25-WT2PlXFE`, copied home at
`C:/Users/Jerus/AppData/Local/Temp/cbs-gate-UX25-WT2PlXFE`. The full `unnamed.txt` is 24 lines: four actual
SectorPictureCheck assertions, its exit/tally, and passing section summaries. There is no exception. The other
ten red harnesses are inherited named classes; no exemption was added for UX25's four failures.
The retained suite judges those ten `known red only` against main's record: DenominationCheck / HCT2,
GroundSkipCheck / LP-G2, HealthCheck and HousingDoorCheck / FS11, MonetaryCheck / RTS1 (all four exact
labels), OrderDoorCheck / HT1-H3, PlanCheck / PW2-B, PowerPlanCheck / SW6, RailDrawCheck / PW2-T,
and RoadCheck / FS12. A read-only helper matched each owner to `102e9d5de`'s known-reds record.

Three failures were the big city's Haulage, Rail freight and Port handling reverse pairing: Freight billed
Forestry, whose picture is IndustryView's, outside the harness's SectorView-only buyer map. The fourth was the
young city's negative-payment fixture: HF1's city has imported inputs but no qualifying HOME input.
Natural intermediate-month shortfalls and negative parts still passed.

★ Keep each shipper's money law: obtain reverse buyer rows from every sector's SectorFlow inputs, compare
each to Freight's named taker to the cent, and require the reverse counterpart too. Retain the drawn-feed
party checks and explicitly compare each drawn feed with that model input. The big city must exercise
shippers with another kind of picture for each of the three bills; no unmapped row is dropped.

★ Cause the negative payment on HOME when its units exist, otherwise WORLD. Require its original payment
to be nonnegative, then make that same good and origin negative and compensate on the opposite side.
Hold both the split total and SectorFlow's total inputs fixed; restore both fields in finally. Test the chosen
good and origin specifically, so an unrelated natural negative cannot satisfy the fixture.
The orchestrator's 20261205-180244 mail agrees with both diagnoses and requires new box runs of
SectorPictureCheck and KeptCheck, mutations, and REV-UX25d's short look before another dry run.

- Reverse-pair mutation: omit Forestry from `SectorView.workProduct`'s named Freight takers. The existing
  unnamed residual still carries its money, so the product total stays fixed. The box reports **exactly three
  failures**, all the big city's amended pairing lines: Forestry's Haulage **971.23693**, Rail freight **5.72183**,
  Port handling **5,372.19886**, each against Freight's `none`. Every other line passes, including the young
  WORLD fixture (Retail / Diesel) and the big city's retained HOME fixture (Retail / Bread). Log:
  `target/ux25-hf1-freight-mutation-harness.log`. The Forestry mutation is restored.
- Returned-payment mutation: clamp `SectorView.View.feedDrawn`'s MONEY result at zero. The box reports
  **exactly two failures**, the selected payment lines: young town **returned foreign / Retail / Diesel**,
  big city **returned home / Retail / Bread**. All other lines pass, including both total-input laws and
  all three freight pairings. This proves the WORLD fallback causes the young town's returned payment
  and retains the HOME path in the big city. Log: `target/ux25-hf1-negative-mutation-harness.log`.
  The clamp is restored; `SectorView.java` has no diff from the reviewed production code.

Both corrections are committed in **e38455f88**; their mutations and the inherited-red owners are recorded
in **f8346737c**. Final restored SectorPictureCheck on the box: **214 assertions, zero failures, 181.3 s**,
Monocle started with no display skip. Big-city pairing covers Haulage **8 / 8** shippers/takers, Rail freight
**10 / 10**, Port handling **9 / 9**; each exercises one shipper outside SectorView. The young city covers
Haulage **5 / 5** and Rail freight **9 / 9**, with no Port handling bill in that city. Young WORLD / Diesel and
big HOME / Bread fixtures both pass. Observed money reads: young **22 views / 4 shortfalls / 4 negative
views**, big **7 / 0 / 2**. Final lines: bill equality **960**, additional-picture coverage **962**, selected-origin
negative fixture **1052**. Log: `target/ux25-hf1-final-sector-harness.log`; wrapper:
`target/ux25-hf1-final-sector.txt` (box returned in 199 s, maps regenerated, Stale **0 firm findings**).

The first final KeptCheck call was routed to the laptop because the derived timing cache held **1.2 s** for
KeptCheck, below check-box's five-second trip threshold. Stopped only its captured process tree, PID **26588**,
then invalidated only that stale timing entry (backup `target/ux25-check-times-before.tsv`). The restarted
call explicitly says **UX25's check runs on gatebox**; no harness, routing script or check law was changed.

That box run passed (**501.5 s, exit 0** in the copied `times.tsv`, Monocle started), but retrieval failed:
`tar: ./KeptCheck.log: Cannot open: File exists`. The earlier laptop JVM had detached from its Git Bash shell
and survived the shell-tree stop, holding the old log open. The transport wrapper therefore fell back locally;
stopping that call produced an incomplete-log failure, not an assertion red. Captured the detached launchers'
PIDs, start times and KeptCheck arguments in `target/ux25-detached-kept-processes.json`, then ended only those
exact launcher trees (**27936**, original 18:30 call; **27352**, 18:43 fallback). The remote temporary run had
already been cleaned up, so its full log could not be recovered. No partial log is offered as final proof.

A further retry again found the one-second estimate and was stopped, including its identified detached JVM
launcher **18356** (18:46 call). Archived the now-unlocked partial logs, then invalidated the timing entry
inside Git Bash immediately before the clean named call. Its wrapper `target/ux25-hf1-kept-clean.txt`
confirms the box route. These retries alter no source, assertion, routing script or exemption.

Final `./batch-check.sh --fast` on the unchanged restored code: compile OK (**4 s**), maps regenerated,
Stale **0 firm findings**; `target/ux25-hf1-final-fast.txt`. Pick against main `102e9d5de`: **ALL 306**,
review line **not needed - no money, saves or threading in the diff**. The orchestrator nevertheless
requires REV-UX25d's short delta look at these restated harness lines; the provisional marker remains.
No replacement dry run is started before that look and a new box slot.

The clean final **KeptCheck on the box passes**, **7,893 assertion OK lines**, no FAIL markers, **ALL OK**,
exit **0**, **503.9 s** (box returned in 520 s). Monocle starts and no display check skips. Section 47 on
HF1's city weighs all **six pictured landlord kinds** once on **one forecast**, and Investors' **fourteen**
once on **one**. The folded/opened list weighs **zero** and builds **zero forecasts**; statement gates use
one forecast and Build's fourteen homes each weigh once on one forecast, including open controls.
Full returned log: `target/ux25-hf1-kept-clean-harness.log`; wrapper:
`target/ux25-hf1-kept-clean.txt`; timing: `target/ux25-hf1-kept-clean-times.tsv`. Maps regenerated and
Stale **0 firm findings**. The partial/cancelled attempts above are not used as passing proof.

Final fetch still has main **102e9d5de**. Both required named harnesses are now green on that merged source;
the separate restored `--fast` is green too. `tools/known-reds.sh UX25 docs/queue/UX25-ship.md` exits **0**;
all edited files remain LF. The production SectorView diff is clean from the previously reviewed code.
Push these mends with the provisional marker for REV-UX25d's short look; the failed first dry run is not
named in a gate-run ship comment and no replacement dry run has been started.

### Final delta review and accepted dry run

REV-UX25d said **SHIP on c130f66fa**: both restated lines hold their law, WORLD is a caused fixture,
nothing was dropped, and the merge kept UXM1's hooks. The orchestrator's **20261205-191426** mail
authorized the next dry run immediately, with main still **102e9d5de**; no further merge was due.

The accepted run is of branch **c130f66fa7dd0ecd93fd1f52db0678b24f1c7f6e** against main
**102e9d5de61c6cba36257804bedc33ee8bf16537**. It completed at **2026-12-06 00:13:44 UTC**
(2026-12-05 20:13:44 local), **gate exit 0**. The check suite took **3,070 s**, exit **3**, with only
main's ten known-red harnesses named above; no new exemption was added. Read **unnamed.txt in full**:
**zero bytes, no unnamed reds**. The dry-run publisher restored its tree and would ship as 0.9.285.

The full suite ran **293 harnesses in 3,048 s: 283 passed, 10 inherited failures**; all **24 display
harnesses started, none skipped**. SectorPictureCheck passes **214 assertions** in **192.1 s**. KeptCheck
ends **ALL OK**, **7,893 assertion OK lines**, **542.3 s**; section 47 keeps the list at **0 / 0**, the six
pictured landlord kinds at **6 / 1**, Investors at **14 / 1**, and statement gates at one forecast.
A read-only helper matched all ten known-red owners to main's record. It also checked the non-failing
Monocle buffer-composition output in BorrowScreenCheck, FundingPageCheck and MapWaitCheck: all three
harnesses pass, and HF1's notes already record that rendering class. The suite retains its three soft
timing assertions and three observed path assertions; no check was changed for this run.

Retained on the box at **`/home/jerus/cbs/runs/cbs-gate-UX25-qtf28hzb`**, copied home to
**`C:/Users/Jerus/AppData/Local/Temp/cbs-gate-UX25-qtf28hzb`**. Its `ship.log`, `checks/suite.txt`
and empty `unnamed.txt` are the final dry-run evidence; nothing was executed or changed in the retained run.
The matching gate-run comment is the ship file's **first line**. After the dry run only these notes and the
ship file change; readiness drops the provisional marker in its own last commit and verifies it on origin.
