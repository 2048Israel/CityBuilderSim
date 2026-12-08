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
- ★10 **The 25% pieces follow the build (found at the dry run, 12-08).**
  R1c call 10 sized a piece built into a plant as a quarter of its
  catalogue cash in MACHINERY at the table's import price (13.4) and its
  work a tenth of its points (`Fitout`'s header, "THE SPLIT, SOURCED").
  ★3 cut the eight rows' cash and points and left their pieces at the old
  cash, so a piece came to 0.25/k of the new price: the Vehicle Works'
  carbide tools and welding robot 108% each, its pieces 215% of what the
  plant costs, the shell below nothing (FitoutCheck 1, 4 lines, and
  ChainPictureCheck 7 red at the ALL dry run cbs-gate-MA3-h7sFaeuJ; the
  first whole-suite run was stopped before either). The pieces are now
  re-sized by the same rule on the new rows: high-speed tools, carbide
  tools and the welding robot at 0.25 x cash / 13.4 (the Fabrication Shop
  169.011, the Machine Works 142.015, the Fabrication Works 422.537, the
  Vehicle Works 285.896, the Assembly Plant 1,191.213, the Commercial
  Vehicle Plant 652.575 MACHINERY) and work a tenth of the points (100,
  60, 249, 169, 702, 384). The electric drive is sized by its motor's
  tonnes (`Equipment.DRIVE_WORK_PER_TONNE`: work = 10 a tonne + 1), which
  MA3 does not move, so it is kept. The pieces live in `buildings.json`
  alone (the built-in templates carry none). The sweep (a probe over the
  catalogue, `target/probe/PieceSweep`): no row's built-in pieces pass its
  price on MA3's rows or main's; the one piece over a quarter is the Coal
  Power Plant's steam turbine and pulverised-coal firing, 34.5% each, the
  same on main, not MA3's. A piece's goods are its cost in
  `EquipmentFit`'s verdict whether fitting it pays (against its gain over
  its life's annuity), so the mend moves what is fitted and the
  playtest: a fresh 80 on the final commit (6).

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

**Four fixtures the ALL dry run found moved** (h7sFaeuJ, 12-08; each traced
on both trees, by probes matched to the box's figures to the digit, and run
again on the box after; main's KeptCheck run on df3cb0b41 on the box as its
control):

- **YoungBankCheck 1, "a loss past the cushion and within equity puts the
  ratio under Bank.CAPITAL_RATIO"** (.094 against .08): **restated on its
  law; not MA3's books.** The town's book differs by one loan. The probe matched
  both trees ($842k equity, $1,647k owed, $2,194k weighted, .0940 on MA3;
  $840k, $1,641k, $2,783k, .0692 on main). The whole gap is the
  Manufacturing loan for the one Fabrication Works on site: principal
  D$530.7k against D$1,376.2k, since MA3 builds the works for 22,648 rather
  than 55,690 (★3). With its concentration add-on, that loan is $717k of the
  control's $681k smaller book. The same plant is ordered on both trees, its
  loan issued about month 7, and it borrows only its smaller shortfall.
  Swapping halves pins it: main's rows and `BuildingManager` under MA3's
  `Manufacturing` and `Automotive` give main's book exactly, and MA3's rows
  under main's model give MA3's. The consumables deduction (★1) moves
  nothing here, and nothing borrows on a profit it never earns. Loss (b) was
  sized halfway between the control's cushion and equity, 4% of the
  control's book past the cushion: $35k on MA3, $62k on main. (b)'s own
  month takes back about $45k on either tree: its equity $23k over the
  control's month, its till $14k past the sizing, and the carry lending
  repaid as the headroom goes, $108k off the book. So (b) is now sized on
  the bank it is taken from. That is (c)'s close with its write-off put
  back: (c) loses the whole lone loan as (b) does, so it closes on (b)'s
  book ($766k and $1,458k) with (b)'s month, and the till adds what (c)'s
  paid past its sizing. The ratio lands at .0401 on MA3 and .0400 on main,
  half of `CAPITAL_RATIO` on any book. The margin line reads against the
  cushion and equity left: $30.6k and $58.3k either side, against the
  control's month of $19.7k and $20.8k. On the box: all passed.
- **ZoningCheck 8, two lines** (the fields order a farm in their zone; a zone
  too small refuses it): **restated (the hands).** MA3's path gives a
  different city at month 25: 3,838 people and 3.95 km² built against 3,439
  and 3.57. Its unskilled posts are short by 811 against main's 154. The
  fixture handed that shortfall and `FARM_HANDS` more, 911, and the farm
  read 33% staffed: its one diploma post, its two unskilled posts short.
  Handed hands are unskilled, but the labour market's fill
  (`PopulationManager.fillByBand`: markets joined by wage, a market not
  hiring held to what its wage draws) does not turn them into the gate's
  spare one for one. 924 hands raised it from -824 to -25 (posts withheld
  for laid-off crews: 21). On main, `FARM_HANDS` covered what the fill kept.
  The city is now handed rounds (`HAND_ROUNDS`, 4) of what the gate's own
  spare (`Sector.Staffing.spare()`) is short, `FARM_HANDS` more, until a
  farm passes. A new fixture line says it passes. On the box: 1,051 hands in
  two rounds, staffing 1.00, and the fields order a Grain Farm, as on main.
  The zone line was red only after the first: the planner reads the staff
  before the zone.
- **Village1900Check, the four "fixture today:" lines** (the road
  affordable, the gates, cash pays, the site work): **restated; the path
  moved, and no new line reaches the treasury.** Today's twin held 332.7 at
  month 60 against a road of 380.0 (main 546.3 against 388.1). The 1900 arm
  held 346.2 against 327.5 (main 589.6 against 259.3). A probe matched all
  four figures on the laptop. Both trees book the same set of revenue,
  spending and journal lines: no consumables, fitout or loan line is new.
  - **Today's twin:** the Fabrication Shop, ordered at month 19 on both, is
    built at 995 points and finishes at 21 (main 2,445 points, finished at
    24). Main collects 34 more business tax while its builders stay busy.
    Land sold, capital gains, property and dividend taxes then come in 136
    under main's by month 57, and both cities buy foundries at 58.
  - **The 1900 arm:** the Fabrication Works' staffing ask (WantedPosts, its
    pay factor read off its cost) drops out at month 26 rather than 25. The
    cities then build different homes, and main's builders pay 83-103 a
    month in dividends and buybacks against about 10.
  - **The 1900 invoice** rose because MA3's village is still building at
    month 60: its yard holds 185 of the road's 450 materials against 297,
    and the rest is bought abroad.

  The question is the builders' posts a paid order calls for. So the scratch
  copy, never the played sample, is given the invoice where it holds less.
  The price alone pays it: the funding gate keeps no reserve
  (`Game.buildStack`: the order's cost against the cash and any bond
  proceeds under way). The review's nit: the first form gave twice the
  invoice, with no reason for two. Known red only, its FS11 line: at twice
  on the box, and at the invoice on the laptop, whose probe matched the
  box's figures to the digit.
- **KeptCheck, the Finances panel's two paper fixtures** (the bank's room
  for the 8 sales; "0 of 6" sold): **MA3's path, not HO2's.** On the control
  (main, df3cb0b41, the box) the bank enters the panel at month 5625 with
  equity 1.30e18 on a weighted book of 7.25e18 (17.9%), and the paper sells
  6 of 6. On MA3 at 5626 it holds 1.53e17 on 1.88e19 (0.81%), under even the
  4% floor. The preferred lifts it to 3.8%, and the share offer raises
  2.0e15 of the 3.5e16 it lacks. 143 months later, before the line choices,
  it stands at 6.1%. The two paths stand level at sections 60 and 71
  (months 2295-2297: .107 and .119; months 2853-2855: .097 and .103).
  Main's KeptCheck on the box has a red of its own, "Government in the
  panel, Overview: ...its 2 fold toggles are the same nodes after every
  month (3 of 4)", which MA3's run does not have.

  **Under rule 3, on KPB1 (queued), the cause traced below (BRE1).**
  80fca5800 restated it: where the world would not buy what the room
  lacked, the fixture put the rest in itself (`Bank.injectCapital`).
  REV-MA3's delta 2 found that a P1: a fixture that hides a red.
  - It overrides the signal UX22's comment says the fixture gives ("the
    world would not fund this bank, and the check says so").
  - It books as the world's capital a sum no route would, with no share
    issued; that is not the state recapitalisation it cited.
  - It runs at every caller, on any path, so a later defect leaving a solvent
    bank unfundable would pass green.

  The orchestrator took the review's option (a), binding: the injection is
  dropped, the two lines stay red, and they pass by name under rule 3 only
  once their cause is traced here. The known-reds rows name KPB1, the class:
  the panel's bank under its floor on a moved path (UX22 1.3%, MED2 2.4%,
  MA3 0.81%). They would name YB1 as well had the trace landed on the
  young-bank mechanisms; it did not.

  **The trace (12-08): main's mechanism, reached on MA3's path; no MA3
  line.** Both trees ran KeptCheck on the laptop, which plays the box's
  city to the digit (m5626: equity 1.529E17, book 1.880E19). Main's tree
  was df3cb0b41, MA3's base, in a spare worktree. A scratch probe, not
  committed (a hook after `Game.toggleNextMonth()`, logs in
  `target/kept-trace-*-log.txt`), read the bank live after every month
  from m606: equity, weighted book, ratio, and the month's write-offs by
  borrower (`Bank.getWrittenOff`). The first print's history lines are
  dropped: HistorySave rounds money through a long (`round2`), so past
  about m3856 its money columns read 9.223e16, the cap (HSC1, queued). The
  print kept in KeptCheck is the live book by borrower.

  On both trees the bank lives the same way.
  - **Its largest borrower, Real Estate, is written off at about 15% of
    the weighted book a year in each 250-month window** (5% to 24% by
    window, from about m2350 on main's path and m1350 on MA3's).
    - main, m5354-5603: 3.86e19 against a book of 6.0e18-1.0e19;
    - MA3, m5356-5605: 4.55e19 against 1.0e19-1.6e19.

    Retail comes second at about a twentieth of that.
  - **Single months reach many times the bank's equity** (main m5138:
    1.52e18 on 5.71e16).
  - **The bank stands on recapitalisations.** Its ratio swings between the
    12% they restore and under 0.1%:
    - main: 0.01% at m1802, 0.13% at m3196, 0.07% at m5121;
    - MA3: 0.04% at m1848, 0.01% at m3623, 0.02% at m5624.

  Which month the panel enters on decides what it reads.
  - **Main, m5604-5625:** calm. Real Estate writes off about 1e15 a month,
    and the ratio rises from 13.0% to 20.5%.
  - **MA3, m5606-5626:** written down five times and recapitalised to
    12.0% twice (m5616, m5625). The write-downs:
    - m5609: a Real Estate month of 5.68e17, to 8.7%;
    - m5612: a Real Estate month of 1.11e18, to 1.7%;
    - m5618: a Real Estate month of 1.82e18, to 1.8%;
    - m5620-5624: Retail months, down to 0.02%;
    - m5626: a Real Estate month of 1.99e18, the month after the
      recapitalisation at m5625, to 0.97%.

    The panel enters at m5626.

  No Manufacturing or Automotive line shows anywhere:
  - in the book: none at m2855 or m5626;
  - in the write-offs: 89.6 of Manufacturing in m606-855, nothing after.

  MA3's change moves the path (the city is about 10^4 smaller in money at
  m2855, 10.3% against main's 9.7%). The bank's fall at m5626 is main's
  Real Estate cycle met on a different month. Under the orchestrator's
  word that makes it caused outside the batch. The known-reds row names
  KPB1, the fixture class, and gives the cause, BRE1 (queued: why Real
  Estate's loans default at that rate while the bank prices a PD of 0.022
  and goes on lending). It is not YB1's: this bank is old and its losses
  are Real Estate's, not a new works'. `known-reds.sh MA3` exits 0.

No tolerance was widened; `MARGIN_SPREAD` is new.

**Three fixtures the second ALL dry run found moved** (zDWr1V2E, 12-08,
on 73dd534e9). Each was traced on both trees: scratch probes of the
harness's own city, not committed, on the box, matched to the gate's
digits. Main's control is 1d854c312, whose HO5 gate (x4Rl4UHF) has
CreditCrunchCheck and HousingViewCheck green. All three pass by rule 3, as
known-reds rows in the ship file, so the gate reuses the run. No source
moved.

- **CreditCrunchCheck 4, two lines** ("the lender's test passes more than
  the till buys outright"; "the door trimmed the order for the bank's
  capital"): **MA3's path, not its money (CCF1, queued).**
  - **The towns at the crunch's end (m270):** MA3's seed-13 town has more
    homes than households, 667 for 660.2. Main's is short, 625 for 707.7.
    The paths part by m30 (199 households and 187 homes against 123 and
    97).
  - **The lender:** on the twin it passes the till's one block at m270
    (main 4). It passes 1 again in each of the 24 take-home months the
    fixture then gives (`TENANT_MONTHS`), with a block's rent at -0.066 a
    month at the floor.
  - **The -2.4% inflation at m294 does not decide it.** The twin passed 1
    at m270 on +6.5% too. The fall is the autopilot answering the
    inflation those take-home months made: 7.9% at m276, with the policy
    rate raised from 5.4% to 10.9%. A central bank does that, but the
    fixture's premise had failed before it.
  - This fixture's premise has moved on a path before: HO1 on 1e-9 of a
    home, MED2 on 1900's dead.
- **HousingViewCheck 13, one line** ("the trading city: its month causes
  every flow ... each above nothing"): **HO5's sliver (HVF1, queued), as
  REV-HO5 foresaw.**
  - Main's month writes off 3.97e-07 of homes not insured, on a mortgage
    book of 34. MA3's path writes off 0.00.
  - The other flows are alike: drawn 0.0190 against 0.0174, insurance
    claimed 5.29e-05 against 5.56e-05, defaulted homes sold 3.75e-06
    against 1.33e-06.
  - HO5's fixture is not restated here.
- **CausesOfDeathCheck, "1921: children die within 50%"** (+53.9%, main
  +34.8%): **the default city's path (LTC1).**
  - **The figures:** 3.734 a 1,000 against main's 3.270. Illness is 3.120
    against 2.809, and 1900's causes .480 against .351.
  - **The probe (each January to 1921, then every month of 1921):** MA3's
    city is the larger from 1904, 2,167 people in January 1921 against
    1,849. It took its care earlier: general care .71 against .32 in 1916.
  - **The step in 1921 is main's.** In June 1921 main's city adds its care
    and houses its unhoused: general care .36 to .86, the unhoused share
    .027 to 0, the sick rate .21 to .08. MA3's has no such step (general
    care .46 to .61, the unhoused .02, sick .15 to .21).
  - **So 1921's sick rate averages .173 against .137.**
  - The 1921 adults line (+69.7%) is LTC1's known red already. Main's
    three 1951 lines are not red on MA3's path.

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
- **The ALL dry run, cbs-gate-MA3-h7sFaeuJ on 938d42866 (12-08, the box):
  red, 26 unnamed lines in seven harnesses, all NEW.** FitoutCheck (4) and
  ChainPictureCheck 7 ("kept redraw equals a page built new") were MA3's
  own, the pieces (★10), and are mended: after the mend FitoutCheck,
  ChainPictureCheck's line 7, FittingCheck and HistoricalLicenceCheck are
  green on the box (ChainPictureCheck's CPR1 line stays main's). ZoningCheck
  (2), KeptCheck (2), Village1900Check (4) and YoungBankCheck (1) were
  fixtures MA3's path moved (traces in 4). After the restatements,
  YoungBankCheck and ZoningCheck pass on the box, and Village1900Check reads
  known red only (FS11). KeptCheck's control is main's run on df3cb0b41, the
  box.
- **The second ALL dry run, cbs-gate-MA3-zDWr1V2E on 73dd534e9 (12-08, the
  box, suite 3,813 s): red, 9 unnamed lines in three harnesses**:
  CreditCrunchCheck (2), HousingViewCheck (1) and CausesOfDeathCheck (1),
  with their tallies. All three are fixtures MA3's path moved (traces in
  4), entered as known reds (CCF1, HVF1, LTC1). The rejudge reuses the run.

## 6. The ensemble

**The fresh 80 (MA3f): PASS, hard criteria 10 of 10** (M1 and F1 clean in
every policy), 22 of 25 criteria. It ran on the gate box on e84b510d5
(MA3 merged with 0.9.302) on 2026-12-08, at the orchestrator's go after
the fitout mend, which moved sim code since the first 80. It took 32.9
minutes. Its record is `docs/ensemble/MA3.md`, which replaces the first
80's.

**The baseline: `docs/ensemble/0.9.300.md` (HO2's, label HO2b),** the
newest on main. 0.9.301 (KLB1) and 0.9.302 (HO5) changed screens only, so
no newer model has an 80. The scorer chose it itself ("Scored against
docs/ensemble/0.9.300.md"). The by-seed figures are read from its CSVs on
the box and from the first 80's (MA3w), never a rerun of main.

| policy | criterion | MA3f | 0.9.300 | MA3w (first 80) | verdict (was) |
|---|---|---|---|---|---|
| ALL | T1 seeds reaching 40,000 | 15/16 (m734) | 15/16 (m773) | 14/16 (m838) | PASS (PASS) |
| AUTO2 | T2 final population | 5,140,877 [17,570 to 7,098,691] | 4,522,988 [30,891 to 5,794,602] | 4,664,710 | PASS (PASS) |
| AUTO2 | A1 inflation | 2.54% (16/16 in band) | 2.61% | 2.47% | PASS (PASS) |
| AUTO2 | A3 deflation spell | 0 [0 to 16] | 0 [0 to 10] | 0 [0 to 12] | **FAIL** (PASS), info: its longest spell is 16 months against "under 12" |
| HIGH | R2 unemployment over the twin | 0.56 points | 1.80 | 0.39 | PASS (PASS) |
| ZERO_HOT | T2 final population | 4,002 [2,797 to 7,966] | 6,310 [3,556 to 7,746] | 4,978 | **FAIL** (PASS), info: 63% of the baseline against 75% (below) |
| SHOCK | T2 final population | 68,319 | 41,585 | 44,191 | PASS (FAIL) |
| ZERO_SLACK, HIGH | T2 | 3,085,387; 26,790 | 2,239,528; 22,032 | 2,778,391; 23,119 | PASS (PASS) |

The changed verdicts are information (EI1); only M1 and F1 stop a ship.

**AUTO2: no lag.** Its median people against 0.9.300's and the first 80's
(Welch's t on the logs against 0.9.300):

| month | MA3f median | HO2b (0.9.300) | ratio | Welch t (logs) | MA3w (first 80) | ratio |
|---|---|---|---|---|---|---|
| 480 | 5,894 | 7,184 | 0.82 | -2.37 (sd 0.26, 0.39) | 6,120 | 0.96 |
| 720 | 37,862 | 28,353 | 1.34 | +0.51 (sd 0.64, 0.76) | 26,684 | 1.42 |
| 1200 | 188,258 | 156,230 | 1.21 | +0.54 (sd 1.17, 1.10) | 156,008 | 1.21 |
| 1800 | 1,747,666 | 1,212,277 | 1.44 | +0.58 (sd 1.40, 1.42) | 1,394,940 | 1.25 |
| 2400 | 5,140,877 | 4,522,988 | 1.14 | +0.47 (sd 1.43, 1.32) | 4,664,710 | 1.10 |

All inside the README's 1.5x, so no control. The young city starts behind
(0.82 at m480, t -2.37; the first 80's was 0.85) and is ahead from m720.

**ZERO_HOT, the small town (402 months): behind on both MA3 80s, level
with main in the control (below), not called.** Its final people read 4,002 against 0.9.300's 6,310: 0.63, past
the README's 1.5x (1.58x) and under its 2x.
- **The history (README, read first):** main's own baselines since
  0.9.275 read 5,424 to 6,601, nine of them. MA3's two 80s read 4,978
  and 4,002, both under all nine.
- **By month, against 0.9.300's 16 seeds:**

  | month | MA3f | MA3w |
  |---|---|---|
  | m240 | 0.78 (t -3.42) | 0.78 (t -2.73) |
  | m360 | 0.72 (t -4.12) | 0.77 (t -2.71) |
  | m402 | 0.63 (t -3.71) | 0.79 (t -2.05) |

  The sd of the logs is .22-.28 on both trees.

So on seeds 0-15, MA3's small towns of a few thousand run about a fifth
to a third behind main's in their first 400 months, and AUTO2's young
city does too at m480.

**The control (12-08, at the orchestrator's go): level like for like.**
The README's control is the same seed block on both trees, 32 seeds,
read as two samples: Welch's t on the logs and the sd, seeds not paired.
- **The runs:** `POLICIES=ZERO_HOT`, seeds 0 to 31, `-Densemble.months=402`,
  on the gate box, one ensemble at a time.
  - MA3zh2: 3fa93ade1, the same code as e84b510d5, 4.3 minutes.
  - MAINzh: main 1d854c312.
- **Scoring:** the scorer exits 2 on both, since there is no AUTO2 twin. The
  CSVs are read directly (`target/proto/zhctl.py`, not committed).

| seeds | month | MA3 median | main median | ratio | Welch t (logs) | sd of logs, MA3 and main |
|---|---|---|---|---|---|---|
| 0-31 | m120 | 2,697 | 2,614 | 1.03 | +0.06 | .19, .22 |
| 0-31 | m240 | 4,138 | 5,003 | 0.83 | -1.66 | .29, .29 |
| 0-31 | m360 | 3,992 | 4,630 | 0.86 | -1.47 | .30, .27 |
| 0-31 | m402 | 4,480 | 5,239 | 0.86 | -1.43 | .30, .27 |
| 0-15 | m240 | 3,899 | 5,489 | 0.71 | -3.29 | .22, .30 |
| 0-15 | m402 | 4,002 | 5,380 | 0.74 | -3.06 | .28, .24 |
| 16-31 | m240 | 5,332 | 4,730 | 1.13 | +0.71 | .28, .27 |
| 16-31 | m402 | 5,284 | 4,824 | 1.10 | +0.79 | .27, .29 |

- **Over 32 seeds the trees are level.** The ratio is 0.83 to 0.86 from
  m240 on, inside the README's 1.4x, and t is -1.4 to -1.7, not
  significant.
- **The 80s' gap is seed block 0-15's.** That block reads 0.74 at m402
  (t -3.1). Seeds 16-31 go the other way, 1.10 (t +0.8).
- **Main's own block 0-15 is low too.** At m402 it reads 5,380 against
  0.9.300's 6,310 (0.85), on the same code family.
- **The founding is level.**
  - The people at month 1 read 0 on both trees. initial.tsv has no
    houses column.
  - The first months are identical by seed: 24 people at m2 and 45 at m3
    for seeds 0 and 16, on both trees.
  - m120 reads 1.03 (t +0.06).

So ZERO_HOT is not called and no mechanism is hunted. The ALL dry run
started on this go.

**Star 5, the cities under 60,000 people at m2400, by seed (AUTO2): MA3f
1 (seed 1), 0.9.300 1 (seed 1), the first 80 2 (seeds 0 and 15), MED5's
80 0.** MA4 was owed on the first 80's two against one. On the fresh 80
the count is level, so MA4 is not owed on it. Seeds do not pair (HO1):
seed 0 reaches 3.6M and seed 15 3.8M here, where the first 80 left them
under 15,000.

| seed | MA3f at m2400 | HO2b | MA3w | MED5 |
|---|---|---|---|---|
| 0 | 3,649,723 | 662,768 | **13,418** | 3,898,023 |
| 1 | **17,570** | **30,891** | 540,953 | 143,151 |
| 2 | 6,714,999 | 4,603,944 | 5,092,108 | 4,053,574 |
| 3 | 7,098,691 | 5,794,602 | 4,833,372 | 4,747,426 |
| 4 | 5,138,606 | 3,400,740 | 4,507,141 | 4,440,275 |
| 5 | 5,143,148 | 5,213,660 | 5,009,031 | 6,832,594 |
| 6 | 5,478,024 | 4,677,658 | 3,048,164 | 5,121,632 |
| 7 | 3,405,518 | 5,269,179 | 4,846,372 | 3,614,710 |
| 8 | 5,741,083 | 1,732,047 | 4,822,278 | 5,745,895 |
| 9 | 5,676,941 | 5,004,074 | 4,233,115 | 5,841,552 |
| 10 | 5,135,952 | 4,247,713 | 6,953,991 | 2,749,874 |
| 11 | 3,891,757 | 3,383,562 | 6,054,988 | 4,356,367 |
| 12 | 4,129,018 | 4,442,032 | 3,970,837 | 6,321,298 |
| 13 | 6,007,001 | 5,724,387 | 3,970,007 | 6,008,459 |
| 14 | 6,664,969 | 4,034,834 | 5,353,621 | 6,239,377 |
| 15 | 3,752,072 | 5,002,919 | **14,482** | 3,663,815 |

**The first 80 (MA3w, on 0bdf0f60d, before the fitout mend), kept as it
was:** **PASS, hard criteria 10 of 10** (M1 and F1 clean in every policy), 23 of 26
criteria: label MA3w (its record was `docs/ensemble/MA3.md` at 938d42866), the 80 on the gate box on
0bdf0f60d (MA3 merged with 0.9.300), 2026-12-08, at the orchestrator's go
after REV-MA3's SHIP. A first launch (label MA3) was stopped by its own
process ids at 15 minutes and relaunched with two getter columns,
`mfg_works` and `auto_works` (`Sector.buildingsStanding()` of Manufacturing
and Automotive, `-Densemble.extra`), so the works standing could be
published; no run of it was scored.

**The baseline: `docs/ensemble/0.9.300.md` (HO2's, label HO2b).** It is the
newest on main and has HO2's owner trades, which moved people (its SHOCK T2
fell); MA3's tree has them. It lacks MED5's dialysis (its snapshot
fcebd225b predates 0.9.298), which MA3's tree also has; MED5's own 80 found
its people level with its baseline's, so dialysis moves the count little.
The by-seed count is read against both, from their CSVs on the box.

| policy | criterion | MA3 | 0.9.300 | verdict (was) |
|---|---|---|---|---|
| ALL | T1 seeds reaching 40,000 | 14/16 (m838) | 15/16 (m773) | PASS (PASS) |
| AUTO2 | T2 final population | 4,664,710 [13,418 to 6,953,991] | 4,522,988 [30,891 to 5,794,602] | PASS (PASS) |
| AUTO2 | A1 inflation | 2.47% (13/16 in band) | 2.61% (15/16) | PASS (PASS) |
| AUTO2 | A3 deflation spell; final/peak | 0 [0 to 12]; 99.95% | 0 [0 to 10]; 100% | **FAIL** (PASS), info: one seed's spell is 12 months against "under 12" |
| HIGH | R2 unemployment over the twin | 0.39 points | 1.80 | **FAIL** (PASS), info: the median under +0.5 points |
| ZERO_HOT | H2 | -1.74% (13/16 below) | -0.49% | PASS (VACUOUS) |
| SHOCK | T2 final population | 44,191 | 41,585 | PASS (FAIL) |
| ZERO_SLACK, ZERO_HOT, HIGH | T2 | 2,778,391; 4,978; 23,119 | 2,239,528; 6,310; 22,032 | PASS (PASS) |

The changed verdicts are information (EI1); only M1 and F1 stop a ship.

**No lag.** AUTO2's median people against 0.9.300's: 0.85 at m480 (6,119
against 7,183), 0.94 at m720, 1.00 at m1200 (156,007 against 156,230), 1.15
at m1800 and 1.03 at m2400: inside the README's 1.5x, so no control.

**★5, the cities under 60,000 people at m2400, by seed (AUTO2): MA3 2
(seeds 0 and 15), 0.9.300 1 (seed 1), MED5's 80 0.** Seeds do not pair
(HO1): 0.9.300's seed 1 stalls at 30,891 and MA3's reaches 540,953; seed 0
was slow on 0.9.300 too (28,977 at m1200); seed 15 is MA3's own, 6,350 at
m1200 against 404,412. The works standing are at m2400 (the most any month
in brackets; they never fell):

| seed | MA3 people at m2400 | HO2b (0.9.300) | over HO2b | MED5 (0.9.298) | Manufacturing works (most) | Automotive works (most) |
|---|---|---|---|---|---|---|
| 0 | **13,418** | 662,768 | 0.02 | 3,898,023 | 8 (8) | 4 (4) |
| 1 | 540,953 | **30,891** | 17.51 | 143,151 | 375 (375) | 55 (55) |
| 2 | 5,092,108 | 4,603,944 | 1.11 | 4,053,574 | 1039 (1039) | 589 (589) |
| 3 | 4,833,372 | 5,794,602 | 0.83 | 4,747,426 | 1026 (1026) | 527 (527) |
| 4 | 4,507,141 | 3,400,740 | 1.33 | 4,440,275 | 964 (964) | 649 (649) |
| 5 | 5,009,031 | 5,213,660 | 0.96 | 6,832,594 | 1114 (1114) | 550 (550) |
| 6 | 3,048,164 | 4,677,658 | 0.65 | 5,121,632 | 834 (834) | 347 (347) |
| 7 | 4,846,372 | 5,269,179 | 0.92 | 3,614,710 | 830 (830) | 535 (535) |
| 8 | 4,822,278 | 1,732,047 | 2.78 | 5,745,895 | 972 (972) | 591 (591) |
| 9 | 4,233,115 | 5,004,074 | 0.85 | 5,841,552 | 1094 (1094) | 588 (588) |
| 10 | 6,953,991 | 4,247,713 | 1.64 | 2,749,874 | 1232 (1232) | 787 (787) |
| 11 | 6,054,988 | 3,383,562 | 1.79 | 4,356,367 | 1177 (1177) | 740 (740) |
| 12 | 3,970,837 | 4,442,032 | 0.89 | 6,321,298 | 893 (893) | 392 (392) |
| 13 | 3,970,007 | 5,724,387 | 0.69 | 6,008,459 | 840 (840) | 448 (448) |
| 14 | 5,353,621 | 4,034,834 | 1.33 | 6,239,377 | 1234 (1234) | 646 (646) |
| 15 | **14,482** | 5,002,919 | 0.00 | 3,663,815 | 7 (7) | 0 (0) |

**MA4 is owed** by its row's rule (built if MA3's ensemble has more cities
under 60,000 people at m2400 than main's): 2 against 1. The margin is one
city in sixteen, inside what seeds that do not pair can move, and the two
stalled cities hold a few works (Manufacturing 7-8, Automotive 0-4) where a
city that takes off holds 830-1,234 and 347-787; why a city on real books
stalls short of taking off is MA4's question, now with two seeds to read.

**The banks (information; traced 12-08, no wrong line of MA3's).** The 80
has 180 bank failures against 0.9.300's 152, and 78 runs of 80 with one
against 61. In AUTO2 a young town's bank fails at months 80-84 (about 2,200
people) in seeds 0, 1, 2, 11, 12, 14 and 15. In each, a Wood Products Pulp
Mill retires that month, against seed 0 alone on 0.9.300. A probe of AUTO2
as `Ensemble.java` builds it matches the 80's CSV to the digit in all 79
columns to month 90 (seed 12). The trees part at month 11, in the decimals.
Bisected on main's tree with one piece of MA3's at a time (seed 13), only
the Fabrication Shop's cost cut (row 49, 22,260 to 9,059) reproduces the
bigger towns. The consumables, the estimates, the Machine Works' crew and
the car plants change nothing.

- **The chain:** the shop still cannot be staffed in a village, but at its
  new cost it clears its interest. So its staffing hold becomes a wage bid
  for the posts it cannot fill (`Game.noteStaffingHold`, LD1). Wages rise,
  more people come (mean population at month 45: 921 against 822), and the
  bigger town passes the Pulp Mill's staffing gate at month 45, as the
  mill's estimate reaches its hurdle.
- **The mill:** it borrows 3,864k from a bank with 866k of equity, 4.5 times
  it (the ratio falls from 1.61 to .20), and opens at month 75. Its revenue
  then halves in three months, from 184k to 87k (not traced). At month 80
  the spare-capacity rule sheds it, its whole loan is written off, and the
  bank's equity goes under zero.
- **On main:** the same mill reaches its hurdle at months 43-44 and is held
  by the staffing gate (62-66% against 80%); seed 0 goes through the
  identical story there.
- **On the right parent,** df3cb0b41 (0.9.300 as merged; HO2b's tree
  fcebd225b lacks main's other late changes), the young bank fails by month
  90 in 5 seeds of 16, one of them on Wood Products. MA3 as the 80 ran it
  does in 7, six on Wood Products. After the pieces mend it does in 9, seven
  on Wood Products.

MA3 writes every step as designed. What decides the failures is main's:
- the large-exposure limit (LE1) lets a bank of 0.85M equity lend one
  industry 4.5 times it, by its firms;
- a mill can be shed as spare capacity five months after it opens, with
  its whole loan written off.

## 7. For the manual

- Manufacturing's and Automotive's works buy what their industry buys besides
  their recipe (shown on the sector page as "Its other purchases"), cost about
  a third to two fifths of a year's sales to build, and the Machine Works
  employs 117 where it employed 173.
- A Machine Works pays in a city that buys machinery (its car plants), not one
  that exports it at the world's floor.

## 8. What is left

- **CCF1 and HVF1 (queued), from the second ALL dry run (4):**
  CreditCrunchCheck 4's order caused on any path, not on the town's homes
  balance; HousingViewCheck 13's write-off caused by a model route, not by a
  sliver.
- MA4 is no longer owed on the count (6): the fresh 80 has one city under
  60,000 people at m2400 (seed 1) against 0.9.300's one (seed 1); the first
  80's two against one owed it.
- **ZERO_HOT's small towns (6):** about a fifth to a third behind main's in
  their first 400 months on both MA3 80s (t -3.4 to -4.1 on the fresh one),
  on seeds 0-15. The README's control (12-08: 32 seeds, both trees) reads
  level: 0.86 at m402, t -1.4; block 0-15 0.74 (t -3.1), block 16-31 1.10
  (t +0.8). Not called.
- **YB1, the young banks (queued; 6, the banks):** main's weak spots, which
  MA3's bigger villages walk into more often.
  - A new works is shed six loss months after opening, with no ramp-up
    grace.
  - A defaulted loan is written off whole while the plot and material are
    sold.
  - LE1's "a sector is many firms" fails where the sector is one mill at
    4.5 times the bank's equity. LE1's default stays Jerus's dial.
  - Red on main: AUTO2 seed 0 on df3cb0b41.
- **KPB1, KeptCheck's panel paper (queued; 4, KeptCheck):** a panel fixture
  that does not hang on the bank's capital at one month. KeptCheck's two
  lines pass under rule 3 on it. Main's panel is calm, so its builder
  causes the under-floor bank by a model route, a Real Estate write-off
  month before the panel.
- **BRE1, Real Estate's write-offs (queued; 4, KeptCheck):** the cause the
  trace found, main's. On both trees Real Estate is written off at about
  15% of the weighted book a year, while the bank prices a PD of 0.022 and
  lives on recapitalisations. No cheaper city than KeptCheck's is known:
  the 80's cities dip under 1% at most twice a run past m1800, and
  LongPlaytest's is the next to read.
- **HSC1, the history's money cap (queued; 4, KeptCheck):** HistorySave's
  `round2` rounds through a long. Past 9.223e16, every money column reads
  the cap.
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
