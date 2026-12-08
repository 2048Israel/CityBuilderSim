# MA3 - Manufacturing and Automotive: the books in line (notes)

Brief: `QUEUE.md` row MA3, `docs/studies/manufacturing-margin.md` 7.4, with
7.6's calls taken the recommended way (a): ★1 (a), ★2 (a) at 117 posts, ★3
(a), ★4 (a, MA2's), ★5 (a). Builder: one Opus session, 2026-12-07, on
`batch/MA3` cut from main at c47c92740 (0.9.298, MED5). Moves the playtest.

## 1. The brief against the source

Each claim of the study's 7.1 and 7.4, read on main at c47c92740 before any
change:

- **The eight works buy no consumables.** True: rows 49-51, 65-68 and 140 had
  no `consumables`; `BuildingDataCheck`'s set of buyers was 44 rows, none of
  them these.
- **`Manufacturing.estimatedMonthlyProfit` weighs only the Wire & Cable
  Works', and Automotive none.** True: Manufacturing returned Sector's
  estimate for every row but 128; Automotive had no override.
- **The build costs are 0.63-1.23 years of sales, the Machine Works 173
  posts.** True to the digit: `proto.py rule OUT census crew` on main's
  `buildings.json` printed the study's section 6 tables exactly (goods 38.2%,
  7.6%, 26.0%, 20.8%, 17.4%, 17.2% of sales; consumables 145.7, 822.2, 364.1,
  1,520.7, 6,336.4, 4,004.8, 3,923.7, 552.1 k$ a month; build 1.00, 0.63,
  1.00, 1.23, 0.99, 1.08, 1.18, 1.07 years to 0.41/0.33/0.29; posts 173 to
  117). Its `Sector.java` patch no longer applies (the method moved), which
  the brief does not use: it puts the weighing in the two sectors.
- **"`steelShare` and `costShare` count the consumables beside the steel":
  the cause differs.** `costShare()` already counted them: the statement's
  `inputs` carry every import, and `Sector.buyConsumables()` books the
  consumables as one (`bookImportedService`), so the cost share was the
  books' already. What was wrong is `steelShare()`: it was `inputs` over
  revenue, so it read the wire works' insulation, and now would read every
  works' purchases, as steel. Built to the cause: `steelShare()` is the
  inputs less the consumables, a new `consumablesShare()` the consumables,
  `costShare()` the three, the books' own inputs and wages over what was
  sold within 1e-12 (asserted, `ManufacturingCheck`'s "the three together
  are the books' own"), so the same figure as before.
- **"...and above nothing at the exporter's corner" (7.4's harness) cannot
  hold for row 50 under ★1 (a) with ★2 (a).** The study's own table
  (`manufacturing-margin.md:266`) has the Machine Works with its industry's
  purchases at -27.5% of its sales at the corner at 173 posts; at 117 posts
  it is still under nothing there (-0.73% of its cost a month, about -5% of
  its sales, the harness's figure), because machinery's band runs 25% under
  its mid-band and its industry keeps 17%. The line is restated to that (4);
  the shop and the works keep it. The review (REV-MA3) made the same point.
- **Red on main.** Every new assertion below is red on main's rows by
  construction (no consumables; build 1.9-4.3 times the census's; 173
  posts); the first run of the old harnesses on the new rows (laptop, 12-07)
  showed which of the old lines reality restates: 45 red lines,
  BuildingDataCheck's built-in copies (37) and ManufacturingCheck's 8.

## 2. What was built

- **`buildings.json`**, the eight rows, every figure `proto.py`'s, laid in by
  `target/proto/apply.py` field by field (the file's own layout kept; the
  script checks the eight rows equal the prototype's and every other row
  untouched): `consumables` (after `water`), `cashCost`,
  `constructionPoints`, `constructionMaterials`; row 50's `jobs` 20/71/23/3
  and its three recipe changes' undone posts 571.147..., 214.180...,
  7.9029... (840, 315 and 11.623 times 117.63/173, unrounded, as the
  prototype wrote them).
- **`BuildingManager`'s built-in templates**, the same figures (BuildingDataCheck
  holds the file to them), each consumables line commented with its source;
  the prose that stated the old crew, the Machine Works' kW and ground a
  post, and the Fabrication Works' $79.6m brought to the rows, and a dated
  MA3 paragraph under the old design's table (kept as the old design's).
- **`Manufacturing.estimatedMonthlyProfit`**: every works the maker's estimate
  less `SpreadPlanner.ownCosts` (its consumables at the exchange factor, as
  the wire works' insulation) less its freight - the wire works its own
  (`freightRunning`), every other works its bulk legs (`cityLegs`, Sector's).
  A row with no consumables and no power to settle is Sector's estimate to
  the bit, as before.
- **`Automotive.estimatedMonthlyProfit`**, an override of its own: Sector's
  estimate less `ownCosts`.
- **`Manufacturing.steelShare / consumablesShare / costShare`** (above), and
  its own lines on the sector page: "Its other purchases, the same way" between
  steel and wages, "The three together", a third closing note for a sector
  whose purchases are its largest bill, and the "Thin" note restated on the
  census (a real fabricator keeps about a fifth over the three, a machinery
  maker about a sixth; it said eighty and seventy percent on two).
- **Manufacturing's header** says the books are in line, with the WHY.

## 3. The calls (★)

- ★1-★3, ★5 as the brief: (a) each.
- ★6 **The power term comes with `ownCosts`.** The prototype passed a zero
  tariff, so its planner weighed the consumables alone. Both sectors pass the
  works' own power price and the works' tariff, as the wire works, every
  materials works and `LicenceFees.installedBuildingGain` (which already
  weighed these eight that way) do: short of full rate it credits the power
  the maker's estimate charges and the works does not draw (PL1). Power is
  0.0% of these books (the study's 3), so the figure moves by a few dollars;
  one formula for every works was the reason.
- ★7 **The census's figures live in the harnesses, not in the model.** The
  rows carry them; nothing in the month reads an industry's assets a sale.
  So `ManufacturingCheck` and `CarCheck` hold them, each a `static final`
  with its sentence and source, and assert the rows against them.
- ★8 **"About its industry's cash margin", five points.** The harness compares
  what a works keeps at the literals' mid-band - its sales less its recipe's
  goods, its consumables and its wages at the ladder (`PayTier`), less BEA's
  "booked elsewhere" share for the lines the game books itself (power, water,
  freight, repairs, rent, finance) - with the census's cash margin, within
  `MARGIN_SPREAD` (five points): the census's own six-digit industries stand
  15.6-22.8% around fabricated metal's 20.4% and 11.9-17.0% around
  machinery's 17.0%. The figures: the shop 17.5%, the Machine Works 17.0%,
  the Fabrication Works 22.8%. The car plants are held to BEA's operating
  surplus of 3361MV, 13-19% of output in 1997-2023 (the industry whose
  purchases they buy), within the same five points: 18.2-20.5%.
- ★9 **The wire works' ground keeps its derivation.** Its ground was struck
  (I8, 0.7.133) from the Fabrication Shop's ground per D$ of the shop's cost
  then, D$31,800k; MA3 cut the shop's cost and not its ground, so the check
  reads the shop's cost then, written down (`SHOP_COST_AT_I8`). The wire
  works (row 128) is not one of the eight: its build is not brought to an
  industry's assets here.

## 4. The harnesses, line by line

Every restated line, its old and new figure, and what restates it.

**ManufacturingCheck, "the three plants"** (the census, ★3; the machine
shop, ★2; BEA, ★1):

| line | was | now | why |
|---|---|---|---|
| X: posts | 135, 173, 276 | 135, **117**, 276 | ★2: a machine shop's crew (census 332710, US$197.4k a worker a year) |
| X: all-in build cost | 31,800, 19,440, 79,558 k$ (2025) | 12,947, 10,150, 32,350 | ★3: the census's assets a sale; points and materials cut with the cash |
| X: a year of its own billings at the prices it was costed on, which is the whole shed | 1.00 | gone; replaced by "its cash cost is its industry's assets a sale": 0.4072 (332), 0.3278 (333) of a year's sales at mid-band, to its thousand | a real plant at cost is its industry's depreciable assets a sale (census ASTEND over RCPTOT); the old shed was one to three times it |
| (new) X: its consumables are its industry's purchases less its recipe's goods | - | 145.7, 822.2, 364.1 k$, to 0.05 | ★1: BEA bought outside less booked elsewhere less the recipe at mid-band (proto.py's rule) |
| (new) X: at mid-band it keeps its industry's cash margin | - | 17.5%, 17.0%, 22.8% against 20.4%, 17.0%, 20.4% (within 5 points) | ★8 above |
| the table | revenue, steel, wages; returns 3.81-7.84%/mo | an "others" column, the consumables paid: the shop 2.68/3.56/4.44%, the Machine Works -0.73/-0.49/-0.26%, the works 3.44/4.32/5.20% a month of its cost | ★1 |
| X: it pays even when the steel is the world's | true for all three | true for the shop and the works; **the Machine Works restated**: "exporting at the floor on the world's steel it does not pay - machinery's band reaches further under its mid-band than its industry's margin - and at the mid-band it does": -0.73% of its cost a month at the corner; the floor 25% under the mid; its industry keeps 17% | reality: a maker keeping 17% of its sales at the going price loses selling a quarter under it, its purchases and wages fixed by what it makes; the study's 5 showed it at 173 posts with the purchases: -27.5% of its sales at the corner, +5.2% at mid-band (`manufacturing-margin.md:266`). At 117 posts the corner is the harness's own figure, -0.73% of its cost a month, about -5% of its sales. It pays at mid-band and above: built for a city that buys machinery (1, the brief's corner clause) |
| X: ...and is a good business either way, which is the design (`ret[0] > .01 && ret[2] < .04`) | 3 lines | gone: its premise was the old shed (priced "where the index read best", 1-4% of its cost a month); now the shed is the census's and the margin the census's (the two lines above), so it clears its industry's return on its plant at cost (4.4-5.2% a month at the floor's steel for the fabricators) | ★3 |
| ...and the machine works on the wage bill | `machPay > 2 * machSteel` | the same law at 117 posts: wages 37% of its sales at the floor, steel 12% | ★2 |
| (new) the machine works runs a machine shop's crew | - | 117 posts against 117.6 | ★2 |
| (new) ...and its recipe changes' undone posts cut with them | - | 571.147, 214.180, 7.903 at 0.67994 | ★2, proto.py |
| neither is a business at all if both bite (steel + wages < 1) | the two at the floor | "its steel, its other purchases and its wages are under one": the shop 81% at the exporter's corner, the Machine Works 78% at mid-band (its corner is the line above) | ★1 |

**ManufacturingCheck, "what closes it"**:

| line | was | now | why |
|---|---|---|---|
| print | steel 35%, wages 35% | steel 35%, other purchases 22%, wages 35% | steelShare no longer counts the consumables |
| (new) its works' other purchases are on its books, apart from its steel | - | D$21.0k | ★1 |
| (new) the three together are the books' own | - | 0.9147 against 0.9147 | the screen's cost share is the statement's |
| the two together are under one | costShare in (0, 1) | "the three together", the same assertion | |
| ...while the machine works is still worth building (`dearMach > 0`) | true | **restated**: "...while half again on steel moves the machine works by under a tenth of what it sells - its steel is not its brake": 1.6k of D$37.7k | the fixture's town exports machinery at the floor, where (above) no real maker with its industry's purchases pays: its base is already -2.8k. The law the line carried - steel does not close the machine works - is kept and asserted; "...which is the whole point of having both" stands unchanged |

**CarCheck**, a new section, "a car plant buys what its industry buys,
costs what its industry's plant costs, and its planner weighs it (MA3)": for
each of the five plants its consumables (BEA 3361MV, to 0.05), its cash,
points and materials at the census's 0.2852 of a year's sales (each within
half a unit of the old row times the same cut), its mid-band margin within
five points of BEA's 13-19% (18.2-20.5%), and Automotive's planner: a
Vehicle Works' estimate is the maker's less its consumables and its legs, to
the bit.

**BuildingDataCheck**: "forty-four buy consumables" becomes "fifty-two", the
set extended by the eight rows (the brief's ★1); the built-in copies carry
the rows, so its comparisons stand as they were.

**CopperRefiningCheck 7**: "a Fabrication Shop's, which buys no
consumables, the maker's estimate less its city legs, to the bit" becomes
"...which buys its industry's other purchases since MA3, the maker's
estimate less its consumables at the exchange factor and its city legs, to
the bit" (the wire works' own line beside it unchanged). Its section 1's
"its ground the Fabrication Shop's per D$ of cost": ★9.

**Two display lines whose fixture MA3's city moved** (the whole suite, 12-07;
traced on the laptop with probes replaying each fixture on MA3's classes and
on main's three changed sources and rows, to the digit; both green on main,
both laws standing on both trees):

| line | was | now | why |
|---|---|---|---|
| FinancesPanelCheck 4: a security's PRICE is its holding's | the head's price equals the biggest share holding's row | "a security's PRICE is its quote" (the head against `Exchange.price`) and "...and its holding's price the city's mark" (the row against `Exchange.cityMark`, saying which) | the head is the quote, the row the city's mark, one unless the quote is a last trade a year old and the holding is marked at fair value (EM2; FundScreen's notes say so on both). On MA3 at month 95 the fund holds most in Real Estate (111.8; on main Construction, 628, quoted), its last trade month 80: quote 0.019938, fair 0.024252, the red's two figures. A stale, thin position marked at fair is what a real fund does |
| PolicyPagesCheck: hungry with no food help ... and it is the first row | hungry is row 0 | "...and above it stands only a row as alarmed that costs the city as much or more, as the page draws it" | the rows stand by alarm, then by cost (`PolicyScreen.whom()`). Under the twenty-fold food price MA3's town is priced out of care too: senior care at 0.330 of its want, past its 0.40 red line, so the sick row is at level 2 costing D$13.3k against hungry's nothing (main: 0.573, level 1). Priced out of food and care at once is real (senior places 84 to 1.7 on main, to 0.29 on MA3); on main hungry led only by insertion order among level-2 rows that cost nothing |

No tolerance was widened; `MARGIN_SPREAD` is new.

## 5. Checks

- 12-07, laptop: ManufacturingCheck, CarCheck, BuildingDataCheck,
  CopperRefiningCheck on the rows and the model: 5 red lines, mended
  (the undone posts' order; ★9). Then on the box: ManufacturingCheck green,
  CopperRefiningCheck known red only (the playtest-seed-1 child, main's;
  `docs/notes/known-reds.txt`).
- The pick is ALL (`buildings.json`: BuildingManager, 161 readers); review
  line "not needed", the brief orders one (money: a sector's books).
- The whole suite on the box, 12-07, stopped at 40 minutes at the
  orchestrator's word (the box reserved for KMW1 and HO2): 17 harnesses
  finished, among them LongPlaytest, KeptCheck, CentralBankCheck,
  PriceLevelCheck and SectorPictureCheck green; three red:
  ChainPictureCheck's retired-Automotive line (main's, CPR1,
  `known-reds.txt`) and the two display lines restated in 4. The rest is
  the ALL dry run's.
- After the merge of 0.9.299 (KMW1), on the laptop: FinancesPanelCheck,
  PolicyPagesCheck, ManufacturingCheck, CarCheck and BuildingDataCheck
  green (suite OK, 5 harnesses), the two restated lines OK.
- The control, at the orchestrator's ask (laptop, 12-07): MA3's harnesses
  on main's figures, main's `buildings.json` and `BuildingManager` put ahead
  of this tree's classes (and for the two display checks main's
  `Manufacturing` and `Automotive` too; probes and logs in `target/ctl/`).
  - ManufacturingCheck, 16 red, each for the reason in 4: no consumables
    (0 against 3.8, 21.3 and 9.4 D$k a month, and "its works' other
    purchases are on its books": D$0.0k), the shed a year of sales (1.00,
    0.63, 1.00 against .41, .33, .41), the all-in costs, 173 posts against
    117.6 and the undone posts uncut, the Machine Works keeping 46.3% at
    mid-band and the works 30.6% (the census's 17.0 and 20.4), and the
    Machine Works paying at the corner (+2.53% of its cost a month). Green
    on main's rows: the shop's margin line (25.3%, just inside 20.4% and
    five points: the consumables line is what tells the shop's books
    apart), "neither is a business" (73% and 49%, under one either way)
    and "not its brake" (the same 1.6k of D$37.7k: the steel's delta does
    not read the consumables).
  - CarCheck, 17 red: each plant's consumables (0.0% of its sales), its
    build (0.23-0.29 of the old, not the old) and its margin (52-63% of its
    sales against 13-19%), and Automotive's estimate (its consumables
    D$0.0k).
  - FinancesPanelCheck and PolicyPagesCheck green on main's figures, the
    two restated lines OK: their laws hold on both trees (on main the
    biggest holding is quoted, and hungry has no dearer row as alarmed
    above it); the old lines were red only on MA3's moved fixtures (4).

## 6. The ensemble

PENDING: on the orchestrator's go after the review, against
`docs/ensemble/0.9.298.md`; the cities under 60,000 people at m2400 against
main's by seed (★5), and whether MA4 is owed.

## 7. For the manual

- Manufacturing's and Automotive's works buy what their industry buys besides
  their recipe (shown on the sector page as "Its other purchases"), cost about
  a third to two fifths of a year's sales to build, and the Machine Works
  employs 117 where it employed 173.
- A Machine Works pays in a city that buys machinery (its car plants), not one
  that exports it at the world's floor.

## 8. What is left

- MA4 is decided by section 6.
- The wire works (row 128) keeps its build and ground (★9); bringing its
  build to its industry's assets would be a batch of its own, not decided.
- **CPM1, the car plants' margin (queued; the review's nit c).** At the
  literals' mid-band the five plants keep 18.2-20.4% of their sales, their
  wages 12.9-15.2% (CarCheck, laptop, 12-07): inside BEA's 13-19% surplus
  of 3361MV with the census's five points (8-24%, `CarCheck`'s plant
  books), but above the census's cash margin of motor vehicles, 3361:
  13.4% (`manufacturing-margin.md:243`). The gap is the wage bill: BEA's
  compensation of 3361MV is 17-21% of its output (study line 136), the
  plants pay 13-15%. Their crews and pay are not MA3's (the brief's rows
  are the consumables and the build); which of the crew, the pay or the
  industry the purchases are drawn from (3361MV, parts with the
  assemblers, against 3361 alone) brings them to 13.4%, and CarCheck's
  band narrowed to it, is CPM1's.
