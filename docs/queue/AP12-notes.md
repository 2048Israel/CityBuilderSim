# AP12 - a played city's month, its three dearest reads: notes

Built 2026-12-01 on `batch/AP12` from 0.9.246 (47a920150), main merged at 0.9.247 (3f045f47b, HO1). Claude (Opus 5.5), one session,
no slices. The brief is `QUEUE.md`'s row and `docs/queue/AP10-notes.md`, section 5's "Left". **No figure of any city moves: the same
figures found fewer times.** No ensemble (an unchanged trace); no save field; nothing on a screen; the manual is not this batch's.

## 1. What was found, on main (0.9.246)

The test player's city of AP10, rebuilt on 0.9.246's classes (`LongPlaytest`'s player on today's founding, auto-built) and saved to
scratch at m1204 (601,930 people), m2404 and m838 (50,062 people, the "50,000" city), each loaded by the package-private
`GameFiles(dir, legacy)` with `-Dcbs.earth` and `-Dcbs.world`; never a slot, never Jerus's game. JFR (`profile`) of 120 months
(and of 40) from m1204, on the laptop beside other builders (the shares are the finding there; the milliseconds are the box's, section 4).

- **The brief's account holds on 0.9.246.** The pass is 38.1% of the month (40 months: 35.0), `BuildAdvice.supplyDemand` 14.5%
  (13.5; of it `powerSupplyDemand` 10.0), `runningChange` 9.0% (8.0) and `PopulationManager.getJobFillRate` 4.5% (3.8).
- **None is one repeated figure, but each is the city's parts found again inside one reading of the advice**, which changes nothing
  in the city (AP10's premise): `powerSupplyDemand` walks every stack for the power plants and their posts' fill, the site for the
  works' loads and the job fill rates again, about 13,000 times a month; `runningChange` finds the gravel roads among every template
  and stack and prices a building's bill afresh (its materials, the builders' tax and wage index, the price of a point, its power and
  water), at each month of a plan's life, with the road's throughput blended stream by stream at each; the job fill rate reads its
  inputs again at each ask; `lifeTrend` walks the population record at each month.
- **The rest of the month is not the advice's**: `BondMarket.submit` about 15%, the housing census 14 to 15%, `Household.recountBonds`
  6 to 9% (OBK1's, queued). Not built here.

## 2. What changed

- **`WorksValue`, THE DEAREST READS** (inside THE QUOTES HELD FOR ONE READING, AP10's `Reading`): six more figures of the whole city
  held for one reading (`Figure`: the life trend's share, the base price a point, the job fill rates, the works on site, the standing
  plants, the standing gravel roads), the plants' firm supply held for each share of the variable rows (`firm()`), and a building's
  bill held for each fitted unit or template (`running()`). `readingOf(PopulationManager)` and `readingOf(BuildingManager)` find the
  reading of the city that owns them. The works-on-site loads are held only outside a proposal's and a licence's pricing
  (`NewUnit.resolving()`, `LicenceFees.pricing()`), which read templates as they stand; inside an open `Scope` the scope's loads stand.
- **`BuildAdvice`**: `standingPlants()`/`standingFirm()`/`firmOf()` (the firm supply), `Running`/`runningOf()`/`runningNow()`
  (a building's bill), `Paving`/`pavings()` (the gravel roads), `runningChange()` reads the two utilisations once, `lifeTrend()` the
  held share. The sums run on from the held parts in the same order as before, so each is the bare one to the bit.
- **`PopulationManager.getJobFillRate()`** hands back a copy of the reading's rates (`jobFillRateNow()` is the code that was);
  **`BuildingManager.basePricePerPoint()`** the reading's; **`InfrastructureManager.Flow`** (`flow()`) reads the road's streams
  once for many mixes, and `throughputFor(mix)` is `flow().throughputFor(mix)`.
- Nothing outlives `suggestFor()`: every screen, sale, order and month reads bare, as before.

## 3. Not one figure moves: how it was proved

- **The saved city, both trees** (0.9.246): m1204 loaded by main's classes and by the branch's, stepped 4 months then 40, and saved:
  the slot's JSON differs only in `savedAt`; its history, `.bak` and trace the same byte for byte. On 0.9.247 (main 3f045f47b's classes
  against the branch's on it, the laptop): m2404 (4.8 million people) stepped 2 months then 24, and m838 4 then 60, each saved at its end;
  of the five files of each save, the history, its `.bak`, the slot's `.bak` and the trace are the same byte for byte, and the slot's JSON,
  read field by field, differs in `savedAt` alone.
  On the gate box, every timing run below saved its city at its end: before against after (m1204's first pair, m838 360 months, m838's
  60 months, the JFR's before against m1204's first after) and before against before, after against after: the history, its `.bak`, the
  slot's `.bak` and the trace the same byte for byte in every pair, the slot's JSON different in `savedAt` alone (read key by key).
- **The 4,000-month playtest** (`LongPlaytest -Dplaytest.months=4000` with its trace, 4,005 months, main's 3f045f47b against the branch on
  it): the eight trace CSVs (bank, bonds, borrow, build, house, labour, month, pop; 17.1 MB) the same byte for byte, the printed report
  the same but for its clock times (both red on main's own known `LongPlaytest | industry stands farther out than the homes` at m4000, CL7's).
- **The default city's trace**: the playtest above is the default founding; LongPlaytest's 2,400-month run is inside it.
- **Every held figure against the bare one**: with `WorksValue.sameForTest` set every figure handed back held is found bare too and
  compared to the bit. `HeldQuotesCheck` section 5 (three cities of 24 months, one unfitted): 7,036,596 compared, 0 differed. The played
  cities (`AP12Same`, the laptop): m1204 24 months, 4,249,132 compared; m2404 8 months, 191,894; m838 36 months, 476,675; **0 differed**.

## 4. Its figure

Before is main 0.9.247 (3f045f47b), after this branch on it (the five classes it changes are the same on 0.9.251); on the gate box, each
run alone, with the box checked free (no gate, dry run, check or reservation) straight before it, before and after alternated. Four
rounds: 12-01 19:18 to 20:20; 12-02 02:00 to 02:06 (`boxrun2.sh`); 12-02 05:03 to 05:07, after the boot (`boxrest.sh`, `boxafter4.sh`,
the box's load 0.9 to 2.6). m1204: 4 months to warm, 120 timed (a mean of 585,371 people); m838 growing: 4 to warm, 360 timed (50,062
people at the start, a mean of 180,558); m838 at 50,000: 24 to warm, 60 timed (a mean of 70,413).

| city | before: ms a month (cpu) | after | months a second |
|---|---|---|---|
| m1204, 602,000 people | 84.4 (83.2), 84.6 (83.4), 82.5 (81.5), 83.7 (82.6) | 67.4 (66.6), 78.6 (77.4)*, 68.4 (67.7), 67.8 (66.9) | median 11.90 -> 14.68 (**+23%**) |
| m838 at 50,000 (60 months) | 41.6 (41.1), 42.3 (41.8), 41.8 (41.3) | 37.8 (37.4), 38.6 (38.2), 38.0 (37.5) | 23.9 -> 26.2 (**+10%**) |
| m838 growing to 180,000 (360 months) | 56.0 (55.2), 61.9 (60.8), 50.0 (49.4) | 55.7 (54.7), 52.3 (51.6), 47.3 (46.7) | median 17.9 -> 19.1 (+7%); faster in each pair |

\* straight after a job on the box ended (its load 9.9 over the five minutes before); m838's second pair both at a load of about 6
(7.5 over five minutes); the other runs at 0.9 to 5.3. With the JFR on (the profile settings), m1204 86.8 -> 68.6 ms and m838 growing
51.8 -> 48.4.

**JFR shares** (the box, 12-02 05:06, `-XX:StartFlightRecording=settings=profile`, of the month's samples, before -> after):

| | m1204, 120 months | m838 growing, 360 months |
|---|---|---|
| the pass (`AutoBuilder.pass`) | 37.3% -> 16.9% | 17.3% -> 11.0% |
| `BuildAdvice.supplyDemand` | 17.7 -> 6.5 (`powerSupplyDemand` 10.9 -> 3.7) | 6.7 -> 3.6 |
| `BuildAdvice.runningChange` | 8.5 -> 2.7 | 1.7 -> 1.2 |
| `PopulationManager.getJobFillRate` | 5.7 -> under 0.8 (out of the top 200) | 2.3 -> under 0.8 |
| a road's restored output (`WorksValue.outputRestored`) | 4.0 -> 1.9 | 4.5 -> 2.0 |

What is left of the pass at m1204 is AP10's quotes and the price of a point: `pricePerPointOf` 3.1%, `abroadOfOrder` 3.1%,
`Reading.once` 2.9%. The laptop's JFR (0.9.246, beside other builders, m1204) said the same: the pass 38.1% -> 20.3%, `supplyDemand`
14.5 -> 5.5, `runningChange` 9.0 -> 3.2, the fill rate 4.5 -> under 1; its month 659.8 -> 534.1 ms, indicative only.

## 5. The harness: HeldQuotesCheck, sections 7 to 9

AP10's harness (in `AllChecks`; 200 assertions, about 2.5 minutes on the laptop) gains three sections (its header, items 7 to 9):

- **7. Found once, and told apart.** In one reading of a busy town each of the nine (the works on site, the plants, their firm supply
  at two shares, the fill rates, a building's bill for a template and for a fitted unit, the gravel roads, the life's trend, the price
  of a point) is found once and asked again from the hold; two that differ never share a place (two shares, two templates, a fitted unit
  and its template, a proposal's and a licence's pricing); each is the bare one, the sums written out in the harness to the bit; a
  caller's copy of the fill rates is its own; another city's and a bare reading's are not held.
- **8. None outlives its reading.** With all nine warm, each of 25 named changes is made, and the next reading's figures are the bare
  ones, each of the nine shown moved by at least one change. **The invalidating paths:** a works ordered; a site rushed; one moved;
  one cancelled (with the month it goes in); a plant stood; a plant gone; a wind farm stood; the works' power; the place and its
  trackers; people leaving; people coming back; prisoners; owners; students; the power price; the water price; the materials (the
  exchange rate); the wages; the builders' expected level; the sales tax; an upkeep; the streets filled; gravel roads stood; the
  population's record; a month; and an order inside an open scope.
- **9. One road's streams.** `Flow.throughputFor(mix)` and `throughputFor(mix)` are the blend of each stream's throughput to the bit,
  on roads whose streams differ (riders on the buses, streets too full) and on one whose do not, for no mix, an empty one, all zeros,
  negative shares and mixes shorter and longer than the streams; and a road's restored output (`WorksValue.outputRestored`) is each
  business's mix on the road before and after, written out.

**Mutations: 43** (`mut.py`'s list: each mutant a copy of one class compiled over the branch's classes, then sections 7 to 9 run).
On the final classes, on the laptop, all 43 red: the first 19 (`mut-final.txt`; that run stopped at its time limit) and the other 24
(`mut-final2.txt`). All 43 ran on the classes before the last fixture mends (`mut1.txt`): 41 red, two green (the life's NaN
not one, the gravel without what stood before) and one red only by a count (the firm supply without its share); the fixture was mended for
each (a record too short, gravel on site before, the town's draw raised so the share decides) and all three are red (`mut2a.txt`). Two
are red by an exception (one key for all reads, the works' in the plants' place: a figure of the wrong type). The mutants: each hold off (the city, its
people, its buildings); never ending; another city's people or buildings read held; held in a bare reading; each of the nine not held;
the fill rates not copied; the works' guard for a proposal, for a licence, the scope ignored; one key for all figures, for all reads;
the firm supply without its share; a bill without its unit or template; the life's NaN not one; the price of a point and the life's share
in each other's place, the works' in the plants'; each utilisation swapped; the gravel roads without what stood before, without what
stands, every template paved; the works' power, a plant's staffing, its credit, a bill's utilities forgotten; the road's flow: differ
inverted, its whole wrong, an empty mix, no floor, the road's ratio for every stream, the two flows swapped.

## 6. Calls taken

- ★ **Held for a reading, as AP10's quotes**, not for the pass or the month: a reading changes nothing, so it needs no stamp; a hold past
  it would need one for every invalidating path above.
- ★ **The parts held, not the answers**: `supplyDemand` and a plan's valuation are asked with `added` maps that are rarely the same twice;
  the city's parts are, and the sums continue from them in the order they always ran, so nothing moves to the bit.
- Also held, beyond the brief's three: the life trend's share and the base price a point (each about 2.5% of the month, the same
  repetition), and the road's streams once for many mixes.
- Left: a whole `supplyDemand` memo and the per-template streams of `loadOf` (each under 1% now); no pricing guard on the new holds but
  the works on site (the only one that reads templates as they stand, and red by mutation without it).

## 7. For the manual

Nothing. A played city's months run faster; no rule, figure or screen changed.

## 8. Checks

- **Named, on the gate box, twice** (`tools/check-box.sh`, the laptop over 80% committed): on the 0.9.248 merge and on the 0.9.249 merge
  (a547eb341), the 27 named (HeldQuotesCheck, NewUnitCheck, LabourCheck, AutoBuildCheck, BuildAdviceCheck, EssentialWorksCheck, PowerPlanCheck,
  PowerPlantsCheck, PowerWiresCheck, WorksFinanceCheck, InfrastructureCheck, CarCheck, TradeCostCheck, RoadCheck, GridCheck, PublicLicenceCheck,
  HistoricalLicenceCheck, ForeignCrewsCheck, ForeignChoiceCheck, ConstructionTrapCheck, BuildCardCheck, WaterStaffCheck, DeterminismCheck,
  RailCheck, StaleCheck, SaveFileCheck, KeptCheck) and five more the check's name matching adds (HomeRailCheck, IslandRailCheck,
  QuayRailCheck, TownGridCheck, InterestAbroadCheck): 32 run, **exit 3**, RoadCheck (main's two FS12 lines) and
  CarCheck (main's one fixture line) red on known lines alone.
- **KeptCheck on the laptop** (the 0.9.247 merge, beside six builders) was red on one line, `fixture: the issuer's search grew over the
  SHOW_MORE_MONTHS months (1152 to 1152)`. It is the laptop's, not this batch's: UX7's KeptCheck on the laptop the same hour, on 0.9.247
  without AP12, has the same line and the same figures (`$8.1731 per US$`, 1152), while on the box this branch has `1061 to 1063` and OK,
  as main's HO1 and UX11 gates. So KeptCheck's played city is not the same on the laptop as on the box since 0.9.247 (at 0.9.246 both had
  945 to 947: SFP1's and DM5's laptop runs, UX9's gate). Said to the orchestrator; not built here.
- **Compile, maps, Stale, tree** on the 0.9.253 merge (e96098fab; SFP1, SectorFlow and its screens, none of this batch's classes):
  `batch-check.sh --fast` compile OK, Stale 0 firm (223 soft), the maps committed. On the 0.9.252 merge (dd917c0d9; UX12, the money pages and KeptCheck, none of this batch's classes):
  `batch-check.sh --fast` compile OK, Stale 0 firm (223 soft), the maps committed. On the 0.9.251 merge (b43784416; UX17 with EIF1 and EDL1, none of this batch's classes):
  `batch-check.sh --fast` compile OK, Stale 0 firm (223 soft), the maps committed (72fcc8c18). On the 0.9.250 merge (debb4052c; DM5 brought the map's plan only, none of this batch's five classes):
  the five classes it changed compiled, Stale 0 firm (223 soft), the maps committed (6570204c1). On the 0.9.249 merge: compile OK, Stale 0 firm (223 soft), the maps committed (162db0c2e); on the 0.9.248 merge compile OK,
  Stale 0 firm (220 soft), the maps committed.
- **Timing harnesses**: `batch-check.sh --timing` is the box's at the ship; no budget raised. `sh tools/pick.sh origin/main HEAD` says ALL
  (`BuildingManager.java`), so a dry run is owed.

Logs and probes: `C:/Users/Jerus/AppData/Local/Temp/ap12-scratch` (drivers in `src/`, `mut.py`, `mut-*.txt`, the box's runs
`boxrun*.sh`, `boxrest.sh` and `boxafter4.sh` with `boxrun.txt` and `boxafter.txt`, `lap.txt`, `trace/`, `jfr/` with each JFR's
`-incl.txt`, `played/`).
