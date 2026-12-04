# PW9-G — wires ready with the power: notes

**Resume here (2026-11-28):** the law 2043a414a + 61db49b7e; REV-PW9-G's seven P1s mended in c9168e6fe, 626bec463,
5bc768cc8 and 9b39ee4a0 (the promise narrowed to power's own orders, re-dated with the wires); the second look's two
in 02fb8cd33 (the promise as the carry relied on by each month, discharged; the frontier with no window, re-read after
the later cuts), with PowerWiresCheck's sections; g4 measured on 5bc768cc8, g5 on 9b39ee4a0, g6 on 02fb8cd33 (law on,
off, the promise off, with the economy's columns). REV-PW9-G's third look: SHIP on c94bcc43a. Main 51b863bd6 (0.9.221)
merged at 30278c59f; the ensemble on it PASS (docs/ensemble/PW9-G.md). Next: the dry run, after ASH4's.
The measuring observer is `target/PW9-G-measure/observer.patch` (+ `PW9GMeasureCheck.java`), never committed:
`git apply` it, run `-Dpw9g.main=true ... ./batch-check.sh PW9GMeasureCheck`, then `git checkout` it away.

## What is left of the finding on 0.9.218 (main 39fcbee71, after ASH1)

Measured with PW9's observer of the real LongPlaytest player, ported (labels g0-1900, g0-today), against PW9's
final r2 (before ASH1). Both runs exit 0, save nothing.

| | default 1900, m2-440: r2 | now | modern equipment, m2-180: r2 | now |
|---|---|---|---|---|
| months below 95% current energy | 0 | 0 | 8 (min .72736, m127) | 0 (min .99683, m175) |
| dispatches wire-bound (offered > carry, short of asked) | 1 | 0 | 31 (dispatch 123-174), 12.61 GWh unserved | 1 (dispatch 175, 37.2 MW offered, 15 MW carry), 0.029 GWh |
| plants behind the founding 10 MW | 1 Diesel | none | 31 Small Steam, 19.5 MW offered | 6 units, 3.7 MW offered, to m124 |
| grid orders (pass: units) | 155 1@409, open m440 | 173 1@224, 6@343, 1@355, 1@380, 1@385; 60 MW | 155 1@119, open m175 | 173 1@90 (open m125), 1@138 (open m177), 1@175 |
| generator orders | Diesel 1@417, 2@429 | Diesel 1@224, 2@339, 1@384 | Steam 31 @101-129 | Steam 2@77, 1@84, 3@92, 1@94, 2@129, 9@135; Diesel 1@134 (open m168) |
| asked / delivered GWh | 723.75 / 687.52 | 1,316.16 / 1,250.35 | 570.75 / 530.24 | 591.78 / 562.17 |
| generator / grid spend | $10.507M / not kept | $7.783M / $11.219M | $4.213M / not kept | $5.397M / $4.067M + $40.9k land |
| population at the end | 8,245 | 14,656 | 10,471 | 10,734 |

What remains, the modern-equipment city: GRID wanted one unit and ordered none in 13 passes (pre114-116, 120-122,
126-129, 132-134), each `Cut.BUILDERS` "to preserve High school's quoted first completion"; POWER ordered a 21 MW
Diesel at pre134 and 9 Small Steam at pre135. From m168 the plants' firm supply is 36.5 MW (BuildAdvice POWER)
behind 15 MW of wires (20 MW from m177); the July peak of m175-176 (15.4 MW half-block) passed the carry before the
unit ordered at pre138 opened (m177). GRID's figure at m168 read 11.7 MW of peak and at m175 15.4 MW: December's season
(1.012) against July's (1.193), read for the present month whatever the Ahead (the inherited reader the brief names).
The default 1900 city's first Diesel and first Distribution Substation were ordered in the same pass (pre224).

Evidence: `target/PW9-G-measure/g0-{1900,today}-{months,events,passes}.csv`, `analysis.txt` (kept in this worktree).
Note: the measuring slice ran `pkill -f python` once to clear a hung heredoc of its own; it may have ended another
session's python process (reported to the orchestrator with "mends at").

## The law and the mend


**The law, as first built (2043a414a, 61db49b7e; since REV-PW9-G read at every month from the opening to the date, below):** a utility orders no generation past what its wires will carry when the plant
opens; it orders the wires with the generation where they can be ordered, and holds the excess generation where
they cannot. At every POWER order `AutoBuilder.step` reads two shares at the order's own dated `Ahead` (the power
planner's `binding().ahead()`: its opening and the load then), through `AutoBuilder.wiresCarry`:

1. *the plants' share*: the firm supply of the plants standing and on site that will have opened by then, over the
   peak load then (`BuildAdvice.supplyDemand(POWER)` at `WorksValue.openBy`);
2. *the wires' share*: the carry standing, and the units on site the builders open by then, over the same load at
   the same date (`supplyDemand(GRID)`, the same months, no power factor). The units are read with the plant order's
   own construction points on the same crews (`WorksValue.openByAfter`), so the share falls as the order grows.

Where the plants already serve the load, nothing changes. Where they do not and the wires carry less than the load,
GRID's own `step` runs once, nested, dated at least at the plant's opening (`wiresAt`, through
`BuildAdvice.later()` in `suggestionFor`), so the wires are placed in the same pass, before the plants. Then each unit
of the order is allowed if, with it on the crews, the wires still carry all the load at the date, or if without it the
plants still serve less of the load than the wires carry (`AutoBuilder.wiresAllow`). Both tests fall as the count
grows, so the units allowed are the first ones: the order is cut (`Cut.WIRES`) to them, or, where the plants
already reach the wires' share, held whole with the WIRES line, and the next template is tried.

- ★ **The law is load-based, read at the order's date.** Rejected: firm kW ≤ carry kW. Firm supply carries the
  planner's reserve and the peak hour, so wires sized to it would be overbuilt by 1.15-1.46x (the reserve and
  peak-hour factors in this tree). A distribution planner sizes the wires to the peak load they deliver; the
  dispatch already caps every half-block at min(load, carry), so generation past the load never flows.
- ★ **The wires go through GRID's own gates.** The nested step is GRID's ordinary step (the builders' cut and the
  protected first completion, payback, ground, money), only dated later. Where it is held (the modern city's High
  school's quoted completion, `Cut.BUILDERS`), the protected law stands and the generation is cut instead: the
  brief's "or hold the excess generation order". The nested step opens no bond ask (D30); a bond for the wires is
  GRID's own step's, at its own place in the pass, so the debt law still sees one ask per measure.
- ★ **The reserve is exempt.** An order for plants that already serve the load at their date is a reserve or
  spread order. It is not flow, so it is not cut. GRID's own step orders the wires for that load.
- ★ **GRID's peak for a future date is the highest month of the native dispatch's season over the order's window.**
  The window runs from the opening (`ceil(BusinessInvestment.leadFor(months))`) to the horizon's end (`months`), at
  most twelve months. The season is `PowerDispatch.season(month, latitude)`, so a southern city's year is turned
  six months, as the dispatch has it. `NOW` reads the dispatch's own month exactly. Rejected: the single month at
  `months`, which reads December for wires that open in May and must carry July. This is the reader the brief
  named: at m168 it read 11.7 MW against the 15.4 MW July peak of m175.
- ★ **The wires are counted by their opening, with the plant's points on the crews.** Rejected, in turn, by
  PowerWiresCheck 3 (a town of two depots, the wires held for a care centre's quoted completion):
  - the wires on site counted whole: 30 small steam opened six months before their wires;
  - their opening read before the plant's points: each plant slowed the wires it was matched to (3(b), 8 wire-bound
    months of 16).
  `openByAfter` is `openBy` with `BuildingManager.siteUnitMonthsAfter`, the reading the crew guard's `pendingDelay`
  already makes. It is a pure reader: nothing is held, so no held figure gains a writer. `AutoBuilder.orderPoints`
  is the points reading `pendingDelay` made inline, factored out unchanged.
- ★ **No new catalogue id.** ASH1's 5 MW Distribution Substation (173) serves the small town, and the 100 MW
  Substation (155) the loads past it, chosen by the advice's ranking as GRID already does. No plant is resized.
- **Held figures:** no new writer. The nested step places through `place()`, so `buildStack` raises the AP1 scope's
  site stamp, HeldPosts (AP5) and the warrant (AP7) as it does for any order.
- **Saves:** one new field, no format bump. `AutoBuilder.State.wiresPromised` (the promise, REV-PW9-G 3: each month's
  carry relied on, {month, kW} pairs) is written by Gson with the rest of the builder's state; an old save has none and
  reads an empty promise, which is what a city with no plant waiting on its wires has. A pair that is not two finite
  numbers, or a kW not above 0, is dropped on reading. `Cut.WIRES`, `wiresAt` and `wiresStepped` live only inside one pass.
- **A harness's door:** `AutoBuilder.wiresOffForTest` (static, never saved), so PowerWiresCheck runs one fixture with
  the law on and off, and EssentialWorksCheck's deadline section isolates power's deadline from it. It holds off the
  promise too (`wiresBind`). `wiresDue` is the builder's own state, not a held figure: nothing caches a reading of it.

## REV-PW9-G's seven P1s and the second look's two, and their mends (c9168e6fe, 626bec463, 5bc768cc8, 9b39ee4a0, 02fb8cd33; PowerWiresCheck 3, 6-12)

1. **Reoffer.** A funded POWER ask was placed by `reoffer()` straight to its count, past the wires. It now goes through
   `wiresCarry` before the crew guard, as the step's order does: the wires short of it are ordered first (GRID's
   own step, nested), and the plant is cut `Cut.WIRES` to what they carry, or held with the ask's own line, "Power:
   the ask for N X has $... raised; ...". The ask stays open and keeps what it raised. Section 7 (three asks: wires
   ordered first, cut, held) is red with the reoffer block deleted (M7).
2. **The frontier.** The law read the plan's binding date alone, so wires opening between the plant's commissioning
   and that date were credited at months they were not yet up. `Wires.dates(m)` now runs from the month m opens by
   (`AutoBuilder.wait`) to the date. It first stopped at the year before the date, as the plan's frontier runs
   (`WorksValue.frontier`); the second look found that a count opening sooner than that, the card's own or the fewer
   the wires, the builders or the money left, was never read in its first months, and the harness's oracle copied
   the window. Both read from the count's own commissioning now, and the count is read again after the builders',
   the payback's, the ground's and the money's cuts (`AutoBuilder.wiresFinal`, in the step and in `reoffer`; the
   largest count no more than it the frontier allows, unit by unit down). Section 8's card x 7 opens in 15.0 months
   of its date 28: the window gave 2 of 7, its own commissioning none (M8c). Section 8 (b): the counts the frontier
   allows run in one piece from one unit in four towns (up to 0, 9, 11 and 0), so a later cut leaves a count it
   allows whenever it allows the plant: the re-read changes nothing there (M8f: green), and is kept as the reading
   the law states. Its cash town (the card x 22 opening in 28.2 months of its date 40, 2 of it in 15.0) places 0;
   with the window, 2, cut DEBT (M8c).
   At each month the plants read that month's own peak block (`BuildAdvice.powerAheadAt`), and the wires that month's
   season (`BuildAdvice.gridInMonth`). Section 8, and 3(a)'s count now read by the harness's own frontier (9 of 19),
   are red with the date alone (M8: 11 of 19 in 3(a), 7 of 7 against 2 in 8). Section 8's town stands on its
   founding plants at the carry, so it asserts the plants offered past the carry before the wires open: 6,406
   kW-months under the law against 8,164 with it off.
3. **The promise.** A wire date the law accepted was not kept against later orders. A placed plant now records the
   carry it relies on the wires on site for, by each month it stands that the law binds it and the standing wires
   fall short (`AutoBuilder.wiresPromised`, saved in `State.wiresPromised`): the carry of the units the queue reads open
   then with it on the crews, no more than the load asked of the wires nor the plants' share of it, kept only where it
   is more than the standing wires carry and the queue reads the wires carrying it by then (`Wires.relied`,
   `promiseWires`). A month's carry no more than an earlier month's is dropped as kept by it. Until its month passes,
   the crew guard keeps each against power's own later orders as it keeps a lacked measure's quoted first completion
   (`pendingDelay`): a power order, short now or not, is held, or cut to the most that keeps every carry, where the
   wires the queue reads carrying it by its month would not with the order on the crews, or, read short already, would
   reach it later still: "Power waits to preserve the opening of the wires Power's plants were ordered with." A carry
   the standing wires already have is discharged at the pass's start, its plant served. The town's
   other works are never held for it (the orchestrator's call on the second look): a street, care or school order is
   placed whole, and where it puts the wires past a due, the due moves to their new month (`AutoBuilder.redateWires`,
   read around every placement), the plants' generation waiting with its wires. FERC Order 2003-A's coupled milestones
   are the precedent: a generator waits for its interconnection, its commercial operation re-dated with the upgrade's
   in-service date, and the region's other works do not wait for the generator. Section 9 (02fb8cd33): a plant x 7 placed relying
   on 10.60 MW by month 26, 11.56 by 30 and 12.68 by 31; 2 more Steam that keep every carry are placed (the last
   month's carry rises to 14.03 MW with them); 3 more, which leave one short, are held, 0 of 3; each carry stands by
   its month (20 MW at month 31); none is kept past its month; a save round trip keeps them. Its second town has
   General care at its line now in Walk-in Clinics, the reserve at its most (50%), and 71 houses by hand on the
   crews, which leave the first carry read in its own month (26). The pass places one clinic, whole, the first carry
   then read by month 28, and the promise moves to 28. The town's power is served now
   (plants stood): short now, its plants' quoted first completion held the clinic by the crew guard's own law (PW3's).
   Red with `wiresBind` false (M9), with only a unit read on time protected (M9b), in 3(b) with every promise
   recorded (M9c), with the promise binding every order but the grid's (M9n: the clinic held, 0 of 1) and with no
   re-date (M9r: the due stays at 26).
   The second look: 9b39ee4a0's promise protected the grid's soonest unit alone, against the earliest due. A plant
   relying on two units by its month could have the second put past it by later power, the first on time; and once
   the first opened, the same due protected an unrelated next unit. Section 9 (b) (five units on order, the builders
   tripled, the reserve at its most): the plant x 19 relies on 11.66 MW by month 18 and 19.18 MW by 19, two units;
   power's next order, 15 wanted (10 allowed by the frontier), would put the second unit's carry to month 20 with the
   first open by 12; it is cut to 7 by the builders, the most that keeps both. Red with the first month's carry alone
   kept (M9a: 9 and 9 (b)). Section 9 (c): the standing wires carry the last promise at month 12, before its month 31;
   the pass keeps nothing, and power's order that would slow the next unit on site past month 31 is placed, 3 of 3.
   Red with no discharge (M9k: the three promises kept). Under the carry reading a discharged promise could hold
   nothing anyway, since the standing carry meets it with any order; the discharge keeps the state a plant's own.
   - The first form (c9168e6fe) counted the units open by each due with and without the order. It protected nothing
     once the queue's own reading had the unit past it (both none), and section 9's first fixture placed a plant
     order that slowed it further. The second (626bec463) recorded every due: 3(b)'s two starved depots read the
     unit thousands of months out, recorded dues 260 to 5,324 months on, and held every plant order that slowed it,
     leaving the plants short of the carry the standing wires already had (13,628 of 15,000 kW).
4. **A rushed grid site.** Its later units were read without the plant's points while its first was read with them.
   A rush does not shield a site from a new order: in section 10 three rushed units open in months 8, 15 and 26
   alone, and 15, 34 and 59 with 100 plants (26,900 points) on the crews. The no-plant reading (10.6, 21.5, 32.4)
   then credits a unit 9 months early. Every unit is now read as the first, the crew guard's reading with the plant
   on the crews (`siteUnitMonthsAfter`): it credits no unit early, red under the old reading (M10). That reading is
   slow for a rushed site (26, 52 and 79 months against 10, 21 and 32 with a 40-plant order), so the law holds more
   plants behind a rushed grid site than the rush needs; it is the guard's own quote, and BuildingManager's to sharpen.
5. **An abroad grid site.** The crews' quote timed all of a site's points at the city's crews. A site with part handed
   to the foreign crews now opens no unit before that part can be built at its pace (`BuildingManager.abroadUnitFloor`),
   and its units are read one by one. Section 11 is red with the floor at 0 (M11: a unit credited 38 months early).
6. **EssentialWorksCheck's starvation witness.** The wires' repairs subtracted from the builders' output left a log
   that passed with no site output. That section isolates power's deadline, so the wires' law is now held off for it
   by the harness's door (`AutoBuilder.wiresOffForTest`, in its main()), and FC2's own two lines are restored as they
   were: output over repairs, and site output at the last pass above 0 (103).
7. **A cancelled grid site.** Sites the player is cancelling are left a shell and carry nothing. The wires' reader
   (`AutoBuilder.building()`) drops them, for the plants and the grid alike. Section 12 is red with them counted (M12:
   7 of 7 placed, cut NONE, against 0 of 7, cut WIRES).

- ★ **The frontier reads each month's own season, not the window's.** The plan's window (the busiest month from the
  opening to the horizon) is the date's reading; a month before it is that month's dispatch. Rejected: the window at
  every month, which cut plants for a July peak in a March they would stand through.
- ★ **The promise is the carry a plant relies on by each month, kept as the crew guard keeps a first completion.**
  One law for both: a carry read late is held from coming later still, and a promise the queue reads broken when it
  is made is none. Read as capacity, not as units (the second look): the wires a plant needs by a month are a carry,
  and a later plant may take the crews of any unit but the ones whose carry the earlier plant counts on. The
  precedent is the generator interconnection agreement: the capacity a generator is studied and contracted for is
  its interconnection service, and the network upgrades it needs keep their in-service dates (FERC pro forma LGIA,
  article 5.9.1, the reviewer's own).
- ★ **The frontier has no window, and the count is read again after the later cuts.** The plan's frontier stops a
  year before its date because the plan forecasts the date's own peak; the wires' law reads every month the plant
  stands, so each count is read from its own commissioning. The re-read after the builders', the payback's, the
  ground's and the money's cuts changes nothing in the towns measured, since the counts allowed run in one piece
  from one unit (section 8 (b)): the plants and the wires share the crews, so fewer plants open their wires sooner
  too. It is kept because the law is stated of the count ordered, not of the count the cut began from, and a grid
  site the city's crews do not build (handed abroad whole, its opening its own) could part them.
- ★ **The promise binds power's own later orders alone, short now or not** (the second look's call, as recommended
  after g4). A plant that put its predecessor's wires past their month would leave both behind them. A street, a care
  centre or a school does not wait for a generator; where it makes the wires late, the due moves with them. Re-dated
  rather than the plant's site held: the builder has no hold on a site's crews but the player's hand (the order, the
  rushes, the shells), and a plant that opens before its wires serves only what they carry, as a generator waits for
  its interconnection. Every order still waits, as before, for a service short now (the crew guard's own law).
- **Mended in the second look: a due protected the grid's soonest unit on site.** 9b39ee4a0 kept it as left; the
  second look made it a P1 (the next unit protected once the first opened, a second unit relied on not protected).
  The carry reading and the discharge above mend both (sections 9 (b) and 9 (c)).
- ★ **The abroad floor is the wires' reader's alone.** `WorksValue.openBy`, which the power plan and the plants'
  share read, is PW3's and unchanged: a plant site part abroad is read as the city's crews would build it. Changing
  it would move the power plan itself, which is not this batch's. Cancelled sites are dropped for both (`building()`).

### After the mends (g4, 5bc768cc8 merged with main's CBK3; g5, 9b39ee4a0, the promise narrowed; g6, 02fb8cd33, the second look's; the same observer, one tree)

Main's own figures below (g0) are a city CBK3 has since changed: on this tree the 1900 city leaves g0's at month 18
(295 people against 294), before any power order. So the law is measured against itself held off (`-Dpw9g.off=true`,
`AutoBuilder.wiresOffForTest`), the same tree in every other line, and against the promise alone held off (`wiresBind`
false, measuring only).

| | 1900, m2-440: off | promise off | on, wide | narrowed | today, m2-180: off | promise off | on, wide | narrowed |
|---|---|---|---|---|---|---|---|---|
| the same city as off to | - | m259 | m134 | m259 | - | m107 | m85 | m85 |
| months below 95% current energy | 0 (min .9562) | 1 (.9472) | 1 (.9216, m296) | 1 (.9472) | 0 | 0 | 0 | 0 |
| months generated < asked / wire-bound | 2 / 0 | 6 / 0 | 5 / 2 (m419-420) | 6 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 |
| unserved GWh of asked | 1.13 of 2,917.9 | 3.32 of 2,890.2 | 2.48 of 3,064.5 | 3.32 of 2,890.2 | 0 | 0 | 0 | 0 |
| carry at the end | 55 MW | 115 MW | 85 MW | 115 MW | 30 MW | 25 MW | 25 MW | 25 MW |
| generator / grid spend | $5.32M / $7.19M | $9.81M / $19.22M | $21.99M / $14.13M | $9.81M / $19.22M | $3.60M / $3.80M | $3.52M / $2.59M | $4.37M / $3.87M | $4.51M / $2.60M |
| population at the end | 22,773 | 23,446 | 23,638 | 23,446 | 16,523 | 16,303 | 15,707 | 15,967 |

- **The population with the promise narrowed (g5).** The 1900 city is promise-off's month for month to month 440
  (23,446, 673 above the law held off): the promise held nothing there. The modern city ends at 15,967, 556 under the
  law held off (3.4%, against 4.9% with the wide form), with energy served in full in every month. The promise held
  Power's own order alone, in three passes (months 79-81: the Small Steam Station promise-off placed at month 79,
  ordered with the four of month 85), and no street, care centre or school. The city parts from the law held off at
  month 85 and stays level with it or above it to month 130 (7,345 against 7,307 at month 120). The gap opens in the
  last forty months, as the city grows fastest, as promise-off's does: a path, not power. Of the 556, 220 are the
  frontier's (promise off, 16,303), and 336 follow the three held passes, against 596 for the wide promise's 31 holds.
- **g6 is g5, figure for figure.** On 02fb8cd33 (the promise as the carry relied on, discharged; the frontier with no
  window, read again after the later cuts) the modern city ends at 15,967 with the law on, 16,303 with the promise
  off and 16,523 with the law off, and the 1900 city at 23,446 with the law on and with the promise off, energy served
  in full as before: the "narrowed" columns stand for it. The observer adds the economy's columns (`<label>-econ.csv`:
  homes, jobs, the migrants' two draws, the builders' output, cash, the points on site by category), read below.
- **Where the 556 go: homes, then the people and the jobs they bring. No energy was short.** The city's arrivals follow
  the homes' draw (3,002 against a jobs' draw of 10,737 at month 150, law off), and that draw follows the homes
  standing. With the law on against the promise off, household capacity is level to month 125 (8,912 against 8,898),
  then 34 short at month 130, 98 at 140, 312 at 150 and 408 at 180. Arrivals are 10 to 30 a month fewer from month
  145 (124 against 144 at 150, 121 against 151 at 155), and the jobs follow the people (8,689 against 8,883 at 180).
  Energy is served in full in every month of all three runs, and no job waited on power.
- **Why fewer homes: power's points on the builders' one queue.** The landlords order to the shortage (the jobs
  standing and on site, times 2.25, against the homes standing and on site). What rations them is the price of a
  point: each home is priced on the months of work ahead of it on the builders' queue (`BuildersShort.meanPremium`),
  and the lender tests the loan grown over the wait (`RealEstate.plan`). Power's plants and wires stand on the same
  queue. The law-on path from the three held passes of months 79-81 had more of the town's own works on site by
  month 115 (24.6k points of infrastructure against 19.0k), and the homes on site at month 120 were 92 units against
  145 (164 with the law off). At month 120 the law held 0 of 6 steam stations for their wires (the wires to carry
  more could not be ordered with them). At month 121 the ranking's next card was placed, a Diesel Station ($1.65M, 3,110 points,
  opening at month 152, after its wires: allowed, as a generator is timed to its interconnection), and the nine steam
  stations and their substation at month 122. From month 125 the queue held 3,000 to 5,000 points more than with the
  promise off (67.2k against 63.9k at 125, 57.0k against 52.3k at 130) on the same builders' output (2,800 to 3,100
  points a month), and the city's cash was lower (by 6 to 19% at months 140 to 180). Power ordered nothing after month
  122, against promise-off's five more steam stations by month 163, and spent $1.0M more on plants ($4.51M against
  $3.52M). The 220 of promise-off against off are the same mechanism by the frontier's timing. Law off ordered 8 steam
  stations and a substation at month 104, 3 at 108-112 and 3 with a substation at 120. Promise off ordered 2 and a substation at 104, was held
  for its wires at months 118-119, and ordered 9 and a substation at 120, power's points bunched as the homes start
  (household capacity 78 short of off at month 130, 246 at 140, 122 at 180).
- ★ **The mechanism is real; the Diesel is the law plus the ranking's lump.** One construction sector builds the homes
  and the utility, and its price rises with the work ahead of it: a power project crowds out the town's housing
  through the same crews, in its cost and in the financing over its wait. The Reserve Bank of Australia's liaison
  reports it (Statement on Monetary Policy, February 2024, "Box A: Insights from Liaison",
  https://www.rba.gov.au/publications/smp/2024/feb/box-a-insights-from-liaison.html): residential builders and civil
  contractors "regularly note competition from non-residential construction activity in sourcing materials and
  labour, which is maintaining upwards pressure on costs", the capacity to deliver the projects "remains stretched",
  higher-density projects face "elevated costs for land, financing and construction", and home building is expected
  to slow "as builders work through the backlog of construction work". The box gives no figure for the effect: the
  3.4% (556 of 16,523) is the model's own magnitude, in a small town whose power orders are a large share of the
  builders' queue. REV-PW9-G's third look accepted it as credible crowding-out. That is the model's construction
  market, not this batch's, and holding a plant its wires cannot carry is the law's point. The batch's
  part is the order: held at month 120, power fell to the ranking's next card, a long-lead Diesel the law allows, and
  then to the steam stations a month later, so the town carried both on its queue. The ranking's choice of the next
  card when the first is held for its wires is PW3's plan, unchanged here; it is noted, not mended.

- **The population with the wide promise (g4), named.** The 1900 city has no fall: it ends 865 people above the law held off. The modern city
  ends 816 under it (4.9%), with energy served in full in every month of all three runs. 596 of those people are the
  promise's. From month 80 to 91 it held Streets for 12 passes, Childcare 8, General care 5, and the schools 6, to keep
  the Distribution Substation ordered with the steam of months 72-79 on its date; the city parts from the law held off
  at month 85. The other 220 are the rest of the law's, the plants cut for their wires: with the promise alone off the city
  parts at month 107. The fall
  measured before the mends (g1, g2: 13,080 against main's 14,656, 1900) was a path, not power. g2 served all its
  energy in every month, as main did. The two cities parted at month 253, after the month-224 order was placed wires
  first, and by month 339 main's city asked for two Diesels and six Distribution Substations that g2's, ahead of its
  plan, never did ($13.8M more on power over the run).
- **The wide promise bound every automatic order, as REV-PW9-G 3 asked, and cost the modern city 3.7% of its people.**
  Recommended for the second look: narrow it to power's own orders, the plants that would strand their predecessors'
  wires. The frontier already reads the wires' slip at every later plant order, and a street or a school does not
  wait on a substation's date the way it waits on a lacked service's completion. Done in 9b39ee4a0, the orchestrator's
  call (the ★ above, "binds power's own later orders alone"): 2.1% against promise-off at g5.
- **The 1900 city's wire-bound months, m419-420.** The peak steps from 30 to 52 MW in one month, as a large pending
  site opens, on 83 MW of plants standing behind 50 MW of wires. The seven Distribution Substations ordered with the
  Diesel at month 418 open from month 420. These are standing plants under a load step, the class of 3(b): the law
  placed no plant that made them, and the grid's own plan, at its own date, had not ordered for that site.
- **What the law costs the 1900 city (promise off, the g3 path).** At month 256 the wires the two Diesels needed were
  ordered first and took the cash: 4 of 7 Distribution Substations, with the city at 242% of a year's GDP against its
  240% limit. So the Diesels were held for money until month 269, and opened at 284 against 271. The plants were short
  in months 289-301: 2.2 GWh more unserved than off (0.11% of the energy asked against 0.04%), one month at 94.7%.
- **What the law buys it.** At month 353 (the same path) the nested step ordered 11 Distribution Substations with two
  Diesels. It sized them to the plan's load at the plants' date, 38 months on: 101.9 MW of peak, 52.2 MW of it from
  sites pending then (`WorksValue.pendingPowerLoad`). The grid's own step, at its own nearer date, would have ordered
  none. Once the order's 72,600 points were on the crews, those sites read as opening past the date (0.8 MW pending by
  then), and the city ends with 115 MW of wires against a 27 MW peak. The power plan reads the same forecast and sized
  the two Diesels to it (PW3's, unchanged here), so the wires follow the plants' own load, as the law says. Reading an
  order's load with the order's own points on the crews is the plan's question, for plants and wires alike: PW11, queued.

### Before the review: the model of 3fd0da7e5 (g2, the same observer)

| | default 1900, m2-440: main | g2 | modern equipment, m2-180: main | g2 |
|---|---|---|---|---|
| months below 95% current energy | 0 | 0 | 0 (min .99683) | 0 (min 1.0) |
| dispatches wire-bound | 0 | 0 | 1, 0.029 GWh unserved | 0, nothing unserved |
| grid orders (pass: units) | 173 1@224, 6@343, 1@355, 1@380, 1@385 | 173 1@224, 1@355, 1@381 (25 MW) | 173 1@90, 1@138, 1@175 | 173 1@77 (open m103), 1@127 with the Diesel (open m170), 1@169 |
| generator orders | Diesel 1@224, 2@339, 1@384 | Diesel 1@224 | Steam 18, Diesel 1@134 (open m168) | Steam 12 (77-131), Diesel 1@127 (open m163) |
| asked / delivered GWh | 1,316.16 / 1,250.35 | 1,246.52 / 1,184.19 | 591.78 / 562.17 | 588.07 / 558.66 |
| generator / grid spend | $7.783M / $11.219M | $2.020M / $3.151M | $5.397M / $4.067M + $40.9k | $4.059M + $7.0k land / $3.926M |
| population at the end | 14,656 | 13,080 | 10,734 | 10,296 |
| POWER passes cut (BUILDERS / WIRES) | - | 0 / 0 | - | 20 / 17 |

The 1900 city is g1's to the person: its one Diesel's wires are standing when it is ordered. In the modern city the
wires' opening is now read behind the builders' queue, so 17 power passes were cut for the wires: 12 steam against
g1's 17, $1.25M less on plants than g1 and $1.34M less than main, with no energy short in any month. Its population
ends 4% under main's and 7% under g1's. Power was served in full every month, so that is the path and not the power:
the ensemble judges it.

### The crews: the law on against off (PowerWiresCheck 3 on 5bc768cc8, 16 native months, two depots)

| | 3(a) plants short of the wires' share: on | off | 3(b) plants at it: on | off |
|---|---|---|---|---|
| plant units ordered | 25 | 38 | 12 | 21 |
| their construction points on the crews | 6,725 | 10,222 | 3,228 | 5,649 |
| wire-bound months | 1 | 3 | 8 | 8 |
| plant-bound months | 12 | 10 | 0 | 0 |
| energy served of asked | .8888 | .9255 | .9818 | .9817 |

- **The cost, 3(a).** With the law on the town serves 3.7 points less of its energy over the 16 months (2.4 before the
  frontier: it reads the wires short in months before the date as well, and allows 9 of 19 where the date alone
  allowed 11). In the months on serves less, it has fewer plants standing than off. The plants the law allowed were still being
  built; the cut did not leave them short of the wires (by the last month they offer 15,947 kW of the 15,000 carried).
  Off's extra units take a bigger share of the two depots, since the crews' weight is units × points^0.7, the inherited
  ConstructionControl law. So off's first plants open sooner, and the protected care centre pays for it: under the
  law it is further along in every month from month 4. The harness asserts these four facts and prints the cost.
  It does not hold on's delivery to off's, because off's lead is bought with crews taken from a protected completion.
- **What 3(b)'s wire-bound months are** (corrected: the first notes read them as the wires' forecast overtaken by the
  orders after it, which was wrong). The town's 15 standing plants (18,858 kW firm) stand above its 15,000 kW carry
  before any order, so every month its peak passes the carry is wire-bound with the law on or off: the same 8 months
  in both, law on leaving no more unserved in any of them. The grid is first lacked now in the run's month 6-7 and
  ordered then, the protected care centre holding it until then, and its first unit (6,600 points) cannot open in
  16 months at the builders the centre leaves. The law placed no plant that made those months. PowerWiresCheck 3(b)
  now asserts each of these. PW9-G-1 (the wires' quoted opening kept against later orders) is mended here, as REV-PW9-G
  asked: the promise, above.

## The checks

- **PowerWiresCheck** (new, in AllChecks after TownGridCheck), 110 assertions, sections:
  1. the wires' physics;
  2. the wires ordered with the power, law on and off the same month by month where nothing holds the wires;
  3. (a) cut, to the count the harness's own frontier allows (9 of 19; the date alone, 11), and (b) held, behind
     wires held for a care centre's quoted completion, law on against off, (b)'s wire-bound months shown the
     fixture's own;
  4. (a) wires that carry the load, (b) the spread's order: not cut;
  5. the grid's season at its date and latitude (45, -35, NaN);
  6. the allowance a search: a count is allowed only if every smaller one is;
  7. a funded ask (REV-PW9-G 1): the wires ordered first, the plants cut, or held with the ask's line;
  8. the frontier (2): a grid unit opening between the plant's commissioning and its date, read from the count's own
     commissioning; (b) the counts a later cut leaves: allowed in one piece from one unit in four towns, and a
     cash cut to two units that open before their wires ordered no more than the wires allow;
  9. the promise (3): the carry relied on by each month, placed, held against power's own orders, kept, expired,
     saved; and in a second town a care order placed whole past it, the promise moved to the wires' new month;
     (b) two units relied on, power's next order cut to the most that keeps the second's month; (c) a promise the
     standing wires carry discharged, power's order that slows the next unit placed;
  10. a rushed grid site (4), 11. an abroad grid site (5): no unit credited before it opens;
  12. a cancelled grid site (7): no carry read from it;
  13. the money audit to the cent over all 387 months run.

  Red by mutation, each restored: M1 the door forced and M2 no nested step (section 2); M3 `allows` true (3(a)
  uncut, 3(b) placed); M4 the wires without the order's points (section 8); M5 the old season reader (section 5);
  M7 no reoffer block (section 7, four lines); M8 the date alone (3(a), 8); M8c the window from 11 months before
  the date (8: 2 of 7 against 0; 8 (b): 2 of 22, cut DEBT, against 0); M8f no re-read after the later cuts (green:
  the counts allowed run in one piece); M9 `wiresBind` false, M9b only a unit read on time kept (section 9); M9a
  the first month's carry alone kept (9 and 9 (b)); M9k no discharge (9 (c)); M9c every promise recorded (3(b));
  M9n the promise binding every order but the grid's and M9r no re-date (section 9's second town); M10 a rushed site's later units read alone
  (section 10, 9 months over); M11 no abroad floor (section 11, 38 months over); M12 cancelling sites counted
  (section 12).
- **SubstationCheck** "the same order machinery": the fixture's edge was this month's season. It is now the season
  `gridSeason` reads at the unit's own opening, and the grid is read there. The law it asserts, the least units that
  cover the peak, is unchanged.
- **SubstationCheck**'s 100 MW case (no distribution unit on the menu) also keeps power plants off it. Read at its
  opening, the edge leaves the grid not lacked now. The town's power (8% served) was ordered in the first pass, and
  its quoted completion held the long Substation order at the crew guard: "Power grid waits to preserve Power's quoted
  first completion". That is the existing law, so the case is the grid's step alone.
- **EssentialWorksCheck** "pending capacity keeps its deadline through a real mid-construction save and load": a
  100+ MW town on the founding 10 MW, behind 34 pending diesels. Counted by their opening, the wires ordered with the
  Oil-Fired Plant could not open by its date, so the plant was held. That is the law, and the section isolates power's
  deadline. The first mend stood three Substations and subtracted their repairs from FC2's two fixture lines, which
  REV-PW9-G 6 showed then passed with no site output. The section now runs with the wires' law held off by the
  harness's door (`AutoBuilder.wiresOffForTest`, set and cleared around it in main()), so its town is the one FC2
  built and its two lines are FC2's own: output over repairs, and site output at the last pass (103). Every PW3
  assertion in the section is green, as it was.
- **WorksFinanceCheck** "an early street cannot cover a later highway's saved promise": its 290 MW town stood on
  the founding 10 MW, so the wind reserve was held for the wires before the crew guard it isolates was asked. It now
  gets `EssentialWorksCheck.serveGrid`, as that file's isolated orders do, with a fixture line of its own.

## The ensemble (label PW9-G, on 30278c59f: c94bcc43a merged with main's 0.9.221)

80 of 80 runs on the gate box, scored here against `docs/ensemble/0.9.221.md` (HG1's), its baseline committed as
`docs/ensemble/PW9-G.md`. **Batch verdict PASS**: the hard criteria 10 of 10 (M1, no month's money audit failed under
any policy; F1, no run with a LongPlaytest finding, 0 of 16 under each, as the baseline), 23 of 26 criteria passed (one
retired, none vacuous). Two verdicts changed, both info rows, a stop for neither (`docs/contract.md` 4):

- ZERO_HOT H2, inflation in months 342-402 (the autopilot back) minus its AUTO2 twin's: -0.10% [-3.70% to 2.92%]
  against the baseline's -0.50% [-5.10% to 2.63%], 10 of 16 seeds below the second half's excess against the 12 asked:
  VACUOUS to FAIL (the baseline had no reading to judge).
- HIGH R2, unemployment minus its twin: +0.41 points [-0.64 to 3.82] against +0.54 [-0.63 to 4.21], under the +0.50
  median asked: PASS to FAIL.

Each median moved less than its seeds' spread. The others hold their verdicts: AUTO2 A1, inflation from month 240,
2.83% [1.86% to 3.59%] against 2.88% (PASS, 12 of 16 in band); AUTO2 A2, the longest spell of inflation over 10%, 13
months as the baseline's (FAIL, as it was).

## For PW11: the card's valuation where the wires bind (REV-MED2, 2026-12-04)

Where the wires bind, the power card and the pass part. On MED2's
`EssentialWorksCheck` town (0.9.271), `adviceParity`'s card showed the plant at
$255M, opening at 546.4 months. The pass, under this batch's law, stepped 3
Distribution Substations ahead of it and recorded $258M to $259M, opening at
600.3. A plant's grid connection is part of its cost and its wait, so the card
should show the wires its plant takes with it.

That is PW11's, with a line of its own in `PowerWiresCheck`: where the wires
bind, the automatic path records the whole-plan valuation the card displays,
wires included. `EssentialWorksCheck`'s law holds today only because its
fixture stands the wires for the card's own date (MED2's `serveGrid(g, at,
forecast)`). It is main's, and not a known red: no harness asserts it yet.

## For the manual

- The automatic builder orders the wires with the plants. A power station whose load the grid would not carry when it
  opens brings its substation in the same month, ahead of it.
- Where the wires cannot come (the builders are keeping another service's promised completion, or there is no money or
  ground), the station order is cut to what the wires will carry by then. The builder's line says "(N wanted; M the wires will
  carry by then)", or holds the station whole when the plants already serve all the wires carry.
- The grid's forecast reads the year's busiest month between the opening and the horizon, at the city's latitude: a
  southern city's peak is its own winter.
- A station's wires keep their date against the next stations: while they are building for a station that relies on
  them, the builder holds a power order that would make them late ("waits to preserve the opening of the wires
  Power's plants were ordered with"). It never holds a street, a care centre or a school for them; where one makes
  the wires late, the stations wait for their wires.
  A station whose money was raised by a bond is placed by the same law as any other.
