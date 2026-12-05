# HF1 — the families keep their own: a lost job, an eviction, the newcomers — notes

Built by a Claude session (Opus 5.5, headless, started by the orchestrator 2026-12-02 11:05) on `batch/HF1`, cut from
origin/main 4900d053f (0.9.254). Three rows, one cause in the families: **HF1** (docs/queue/HF1.md, from ASH4's
finding 16), **DRC1** (docs/queue/HO1-notes.md, "The merge of bundle C", 3) and **ORB1** (docs/queue/HO1-notes.md,
"The first dry run's 13 reds"; docs/queue/OX2-notes.md). ★ = a design call of mine.

## The design

### HF1: the out of work stay where they live ★1
- Until now `FamilyModel.rebuild` took every out-of-work adult out of the families before the builder ran (2026-09-11),
  each a one-adult household looking for a door, with the city's share of the children (2026-09-15). So a layoff split
  households in the month the job went.
- Now the **housed** out of work (on EI and past it, `Unemployment.getHoused()`) are built into the families with
  everybody else (`rebuild`'s sixth argument, `housedOutOfWork`; Game and `HousingMarket.prepareMigration`'s preview
  pass it alike). After the build, those who live **alone** (the city's share of the families' adults heading a
  household with no other adult: single adults and single parents) are taken out of those cells, household by
  household, their children with them (`takeOutAlone()`): they are the out of work's own households (the
  `UnemployedHousehold` cells), keep the door they had, live on their EI and savings, and are evicted when broke, as
  before. The rest stay at their family's table.
- The record (`formed`) is struck before that split, so next month the same households are kept and only a change in
  who is out of work moves anybody: a lost job moves no household; a job found brings nobody "back".
- The unhoused out of work (evicted, stayed) and the students stay outside before the builder, at the city's rate, as
  they were (not this batch's).
- This changes the design of 2026-09-11 (Jerus: "we are to add a new household structure called unemployed"), for his
  review: the unemployed household structure stays, the `UnemployedHousehold` cells with their three statuses, but it
  now holds the out of work who live alone (and the unhoused), not every out-of-work adult. Those at a family's table
  are that family's.

### The money: at the table, not an earner ★2
- An out-of-work adult at a family's table is not an earner at its tier (the reason the out of work were taken out in
  2026-09-11). `FamilyModel.outOfWorkAtTable(shape)` is the share of a shape's adults out of work at its table: the same
  share for every household of more than one adult that is not retired and not a flatshare (the flatshares are single
  adults at work, `squeeze()`), none for the one-adult shapes, whose out of work are the alone.
- The EI of those at the tables goes on the tier rows, each tier's by its out of work at a table
  (`HouseholdAccounts.setOutOfWorkAtTables`, `Game.java:4435`); the alone's stays on the out-of-work row.
- A tier row's money is split over its households in two parts (`HouseholdBalance.splitIncome`, and
  `strikeHousingBudgets`'s twin of it): the tier's EI at the tables by each household's adults out of work at the table
  (`setTableBenefits`, `Game.java:4582`), the rest by its earners (`earningWeight` times the share at work). So a family's
  income is its earners' wages plus its out-of-work adult's benefit, and the statement (`HouseholdAccounts.statementFor`)
  says so line by line. Nothing is created or lost: the row's total is the split's total.
- The housing bid (REV-HF1 P1, 12-03): `Game.clearTypedHousing`'s income for a working cell priced every grown-up at a
  full net wage, and `strikeHousingBudgets` takes that figure whenever it is finite, so the split above never reached a
  working cell in play: since HF1 put the out of work at the tables (107 of 131 in DeathRecordCheck's town, before the mend), their
  families bid on a wage nobody was paid, and a layoff no longer lowered what the families could pay for a home (rents,
  and `cardMinimumAt` off the same income, read a slump as full employment). Since the mend the bid is the statement's
  figure: the tier's net wage on the earners (`1 - outOfWorkAtTable(shape)` of the grown-ups) and, on each at the table,
  the EI the tier's row is paid by the out of work at its tables (`Game.housingIncomeOf`). This moves the trace: a
  layoff lowers the bid, as it did on main when the laid off left their families. Measured on DeathRecordCheck's
  played town (600 Houses, six bakeries), month by month on both bids (target/mut/probe-*.txt): the same to month 24,
  through its first slump; then, with the families past EI bidding on what they have, it recovers (posts open from
  month 30, 199 in month 39) and stands at 2,691 people and 130 out of work at month 60, where on the old bid it stayed
  at 1,249 and 362, no posts opening. That is the town of "the layoff beside its twin", so its wave is read on a town
  twice the size: the wave's end restated (The checks restated).
- The landlords' plan (`HousingMarket.forecast`, REV-HF1 P3): `workers` counts a working cell's grown-ups, now with the
  out of work at its tables, so the posts left for newcomers (jobs less workers) are fewer by them and the incoming
  households the landlords plan for fall with them. Kept, and said in the code: the town's own out of work take a post
  before a newcomer comes for it. Those alone are counted too (REV-HF1's SHIP, 12-03): `getFormed` is the record
  struck before `takeOutAlone()`, so their households are in it as formed. Main counted none of the out of work.
- Left as it was: `disposableWithRowMoved` (the Policy tab's preview) still spreads a row's change by `earningWeight`;
  the row's total is right, a cell's share of a change moves a little.

### DRC1: the broke take their children
- `Unemployment.takeEvicted()` returns the adults who leave the city broke; Game now moves the children of their
  households with them (`FamilyModel.childrenOfAlone(households)`, the alone's children, by band, pro rata), band by
  band into `PopulationCohorts.leave()`. Only the alone past EI can be evicted (the `OFF_EI` cell's `canBeEvicted()`), so
  the children of the households they were are the alone's.

### ORB1: the children left over are placed while their adults last ★3
- With the memory on, the builder kept last month's households and built the rest of the people out of the shapes,
  each taking half of what it could, the single adults the rest: the children of the month's newcomers it left over
  stood in the orphans. Now, memory on only (as OX1's and OX2's placements), the pool's children are placed first in
  whole households of the month's own shapes while its adults last (`placePool()`, OX1's `placeTogether`), then the
  builder builds the rest. The bare model with no memory still leaves its fresh build's orphans, which its own fixtures
  read ("they're the orphans").
- `getLastPoolChildren()` and `getLastPoolChildrenHome()` record it each month.
- **A child left over takes an adult from a household of adults alone** ★5 (`takeInLeftOver()`). In a month short of
  adults the kept households with children shrink by their bands' shortfall and free children, and the households of
  adults alone, kept from what the families leave (OX2), took every adult there was: those children stood in the
  orphan section. On main a twin's steady orphans hid it (DeathRecordCheck 6: the layoff month 2.85 against the twin's
  4.68); with the pool placed the twin holds none and the layoff month 4.09. Now the established's kept households of
  adults alone are let go, single adults first, then couples, as far as the children the month leaves waiting need
  adults, and the children are placed with them. Last month's orphans (a bare fresh build's) are not counted, so a
  month that changes nobody lets nobody go. `getLastAloneLetGo()` and `getLastAloneAdultsTakingIn()` record it. In
  `DeathRecordCheck.town`, 60 months from month 12, it fired in 26 months and took 23.3 adults in all, about 0.4 a
  month in some 400 households.
- **What the children do not take goes back** (REV-HF1 P2). A household let go frees its adults whole, and the
  children's `placeTogether` takes each shape half of what it could, so a round could free more adults than it placed:
  what was left went to the builder as single adults, .0054 of an adult in DeathRecordCheck's later starts on the old
  housing bid (m5). Now each round hands back to the households of adults alone it let go, in the reverse of the order
  it let them go, what the children did not take, and a round that placed none stops. The law is DeathRecordCheck's
  (`takeInLaws()`), read off the households built: the households alone fall by those let go, the adults with children
  rise by theirs and the pool's, and none is left to build() (`getLastTakeIn*()`).
- `placePoolFirst()` (package-private, never set by Game) builds a bare model the memory's way, for HouseholdMemoryCheck's
  replica of "the builder's answer for the people left over".

### The households the city counts
- `FamilyModel.countedHouseholds()` = the families' and the alone out of work's. It is the history's "households"
  (`HistorySave`), `RealEstate`'s household count (`Game.java:22190`, `SimulationEngine.java:194`), the People screen's
  households line and the HOMES need's every household (`CityNeeds.homes`); the matrix's own total and its average
  size stay the matrix's. The brief named these as moving with this month's unemployment.

### The save
- `FamilyModel.toSaveArray` appends a tail: the housed out of work it was built with, the alone out of work, and the
  alone's children by band (`aloneSlots`). `restore` reads it by length and band name.
- No format bump (the old-saves rule, docs/contract.md 1): an old save restores the tail as zero, which is exactly the
  state before HF1 (every out-of-work household outside, `outOfWorkAloneShare()` 1), and its next month builds the
  housed out of work into the families. Nothing reads wrongly; the month after load is a layoff's re-forming.

### Not built: the young's headship over years ★4
- The brief's second bullet, formation reading unemployment over years, is not built: the formation pace stays the
  memory's 1% a month. Queued as HF2 (the ship file's queued row).

## The 80 against docs/ensemble/0.9.274.md: the direction expected, written before it runs (12-03)
The baseline is 0.9.274's, MED2's, the newest (the orchestrator, 12-04 12:08; the tree has MED2 merged; before it
0.9.267.md, SW3's, 0.9.266.md, LQ2's, and 0.9.255.md). The directions below were written on 12-03 against those.
The 80 reads the whole batch, the families and the bid together. What I expect, and why:
- **M1 and F1 unchanged (0 and 0).** Nothing here makes or loses money: the bid is a budget, the table's EI was
  already paid, and the children who leave with the broke leave the cohorts and the books together.
- **The people (T1, T2) at or above the baseline, most where a city goes through a slump.** On main a layoff split
  the families: more households, more doors sought, rents bid up in the slump. Here the household stands, and since
  P1 its bid falls with its income, so rents fall in a slump and the families keep more to spend in the shops.
  DeathRecordCheck's played town shows the size it can take on one town: past its first slump it recovers and stands
  at 2,691 people at month 60 against 1,249 on the old bid. In a large city, where a slump is a smaller share, I expect
  a smaller move: T2's medians within a few percent, T1's month reached no later.
- **Rent against the twin lower in the shocks** (SHOCK's and HIGH's rent at the peak and at m720): the out of work
  bid what they are paid.
- **Unemployment the same or lower in the slumps** (ZERO_SLACK's window, ZERO_HOT's and HIGH's points over the twin):
  the faster recovery above. HIGH's R2 (median at least +0.50 points over the twin) fails on the baseline at +0.23 (0.9.267
  passed at +0.52); it may fall further, since a city at 15% now cuts its rents as its out of work rise (info, not a
  stop).
- **Inflation (A1, K2, S1, R1, R3) within a few tenths of the baseline.** Rent is in the basket (`PriceIndex`), so a slump's lower
  rents pull it down a little in the shock windows; the steady city's months are the same.
- **Not predicted:** the bank failures and the card's figures. The card's rate and minimum read the same income
  (`Household.cardMinimumAt`, `cardRate`), so they move for a family with the out of work at its table; which way
  that moves a failure I cannot say before it runs.

### What it read: PASS against docs/ensemble/0.9.276.md (12-04, on the box at cef30d372, main 0.9.276 merged)
The base moved twice more before it ran (0.9.275, EDU3's; 0.9.276, LE1's, the orchestrator's 16:50 go); the
directions above stand as written. Hard criteria 10/10, 23 of 25 counted; its baseline is `docs/ensemble/HF1.md`.
- **M1 and F1: 0 and 0 in every policy**, as expected.
- **The people: lower, not higher; the prediction missed its direction.** T2's medians stand at 0.90 of the base's
  (AUTO2, 4,712,900 against 5,207,562), 0.83 (ZERO_SLACK), 0.93 (ZERO_HOT), 0.68 (SHOCK, 53,116 against 78,424, so
  T2 is red, an info row at 75%) and 0.92 (HIGH); T1 16/16 at m783 against m758. By the README's "Reading a lag" each
  is within 1.5x and says nothing alone, and the five are twins on the same seeds: one draw, not five. Main's own
  baselines part by as much from one ship to the next: SHOCK 96,871 to 68,704 (0.9.274 to 0.9.275, 1.41x), HIGH
  42,230 to 28,693 (1.47x), SHOCK 263,777 to 126,544 (0.9.245 to 0.9.247, 2.08x). No control is run (that is past
  2x). Sixteen seeds against sixteen cannot tell a real lag from the draw (they see about 1.5x at month 720). If the lag
  is real, the likelier path is the one the dry run's BuildCardCheck red showed on one town (12-05, "The checks
  restated"), not the bid I first guessed:
  - HF1's town ends its second year with more out of work at the families' tables and more working households asking
    family doors, so the asked burden (`HousingMarket.askedBurden`) is 0.408 against 0.368, on the same take-home pay.
  - Migration's affordability pull, which cuts the jobs' draw and the homes', falls to 0.737 against 0.839.
  - So its target falls under the people where main's stood 237 over, and fewer come.

  That is one town; the 80's CSVs do not keep the asked burden, so it is not shown there.
- **Rent: not read.** The score has no rent row.
- **Unemployment: HIGH's R2 rose rather than fell**, +0.54 points over the twin against the base's +0.40 (now PASS,
  at least +0.50). The slumps' other windows are not scored.
- **Inflation:**
  - Within a few tenths in A1 (2.74% against 2.70%), K1 (20.29% against 20.52%) and S1 (2.67 against 2.44).
  - K2's window sits lower, 1.79% against 3.05%, but its twin falls with it: 0.14 points over the twin against 0.23.
  - HIGH's R1 and R3 are nearer their twin by 0.57 and 0.90 points (-2.92 against -3.49, -2.49 against -3.39). Both
    still pass.
- **Changed verdicts, all info:**
  - A3 FAIL to PASS: the deflation spell is 0 [0 to 6] months against 1 [0 to 19], and final over peak population
    100.00% against 98.70%.
  - K2 FAIL to PASS and R2 FAIL to PASS.
  - SHOCK's T2 PASS to FAIL.
  - A2 (yoy over 10%) fails on both, 18 [13 to 57] months against 19 [13 to 31].

### The 80 again, against docs/ensemble/0.9.282.md: the direction expected, written before it runs (12-05)
DK1 (0.9.282) moved the playtest, so by the serial rule the 80 above no longer stands on the main HF1 ships onto (the
orchestrator, 11:39). This run is HF1 at 0.9.282, label HF1-282. The baseline is DK1's. Since the first 80, HF1's month
has not moved: FIT_ZERO never fires on the trace (its counter, "The checks restated"), and `incomeParts` adds in main's
order. Everything else is checks. So I expect what the first one read, on DK1's base:
- M1 and F1 at 0 and 0, and the hard criteria passing.
- The people below the base's medians, about as before (0.68 to 0.93), each within 1.5x, so by "Reading a lag" alone
  they say nothing.
- HIGH's R2 at or over the base's points over its twin, as before (+0.54 against +0.40).

### What it read: PASS against docs/ensemble/0.9.282.md (12-05, on the box at fb6d93891, main 0.9.282 merged)
Hard criteria 10/10, 22 of 25 counted, 80 of 80 runs in 27.5 minutes. Its baseline replaces the first one as
`docs/ensemble/HF1.md`.
- **M1 and F1: 0 and 0 in every policy**, as expected.
- **The people: below the base's medians, as expected.** T2 stands at 0.93 of the base's in AUTO2 (4,884,910 against
  5,244,328), 0.79 in ZERO_SLACK, 0.93 in ZERO_HOT, 0.66 in SHOCK (51,169 against 77,594, so its info T2 reads red
  at 75%) and 0.84 in HIGH. T1 is 16/16 at m794 against m758.
- **SHOCK is 1.52x, just past "Reading a lag"'s 1.5x.** The README asks that the history of mains' baselines be read
  first. Main's SHOCK moved 1.41x from 0.9.274 to 0.9.275 and 2.08x from 0.9.245 to 0.9.247. HF1's first 80 read
  1.48x on the same seeds. The shock itself costs HF1's cities no more than main's: SHOCK's final people over its AUTO2
  twin's, the same month, are 103.66%. So it is the twin's level, the slower early growth T1 shows. It is not past
  2x, so no control is owed.
- **HIGH's R2 missed its expectation:** +0.43 points over the twin against the base's +0.62, so the info criterion
  reads red at +0.50. On 0.9.276 it read +0.54 against +0.40. Both trees move it by about 0.2 from one main to the
  next.
- **Changed verdicts otherwise:** AUTO2's A3 and SHOCK's K2 read FAIL on the base and PASS here. SHOCK's inflation
  over its twin in m720-840 is 0.00% against 0.25%. The bank failures are 22 against 32 in SHOCK and 21 against 33
  in HIGH.

## On main, and here

| check | main | HF1 |
|---|---|---|
| AshbourneCheck 4, 16% of jobs gone at month 12 | families -7.96%, seeking a door 3,524.2 -> 3,667.6 (+4.07%); +7.74% at month 20 | households -0.132%, seeking -0.132% (the fixture's drift); -0.123% at month 20 |
| HouseholdMemoryCheck 8, 15% of jobs gone in every tier, against a twin | month 2: 61.675 households no longer fit, new -33.384, families -95.059, doors +54.941; month 3: families -13.136, orphans -26.112 | kept, re-formed, no longer fitting, new, households, doors, orphans: the twin's to 1e-6, both months |
| DeathRecordCheck 3, the pair with no year's pay | month 23 of the window: 11.4 left broke, 34.1 unhoused; orphans 2.94 against the twin's 1.00 (+1.95); 1.6 after the wave with the year's pay | no eviction in the window; orphans 0.00 in both, every month |
| DeathRecordCheck 3b, month 24's town, savings past EI emptied | month 1: 0.96 adults left broke, their households' 0.47 children (0.489 per outside household) stayed | 16.61 adults left in six months with exactly their households' 0.69 children (to 1e-9); 0.347 orphans over the twin at most |
| DeathRecordCheck 3c, families arrive in a town of adults | 6.005 orphans in month 1, 11.366 by month 23; the twin none | 0 every month; every child left over placed, to 1e-9 |
| DeathRecordCheck 6, the owner families' layoff (bare) | 2.85 orphans in the layoff month, the twin a steady 4.68 (pool only: 4.09 against 0) | 0.00 against 0.00, every month |
| DeathRecordCheck 5, a layoff with arrivals (bare) | +1.14 orphans over the same layoff with none, pinned "unexplained" | 0 in both: no child waits |

The played town (`DeathRecordCheck.town`, 60 months): main 843.5 families, 266 adults at home, 232 out of work,
761 children, 0.46 orphans; HF1 1,144.4 families and 23.7 alone out of work, 34 at home (the students), 131 out of
work, 892 children, 0 orphans. The doors the at-table out of work no longer seek are taken by newcomers.

## The played town's cars
- NewGameCheck's "today's city" and SaveFileCheck's used city (300 Houses, 12 and 13 months) need the town's drivers to
  burn fuel. On HF1's path the town bought no car in its first year: fuel bill 0, captive share 1, at month 13, against
  main's 5.5e-5 (0.0136 cars). A cell wants a whole car a month or none (`HouseholdBalance`'s car want, floored), and at
  `CAR_ADOPTION` (.02) a cell under fifty households never wants one: no working cell here passes 28.7. Main's town
  bought its first car at month 8 only because a layoff pooled 94 households in the one out-of-work cell, whose cushion
  read nothing; HF1 keeps those at their families' tables.
- So the town is handed its cars a month before the year is out (`SaveFileCheck.handCars()`, as Forms1900Check hands
  its town since FC2): half a car a grown-up in each working cell. Then the fuel bill is 0.357 and the bank's carry book
  374.6 (a probe, the branch). The floor itself is queued as CW1: a real town of 800 people owns cars.
- EducationCheck's `seeded()` re-told the families the out of work from `getSeekers(UNEMPLOYED)`, which since HF1 is
  already the alone of them: it now tells them `Unemployment.getHoused()`, as the month does (`Game.java:16969`).

## The 1900 city at 2.7 times main's by 1951 (REV-HF1, 12-05)
CausesOfDeathCheck's default city stands at 6,456 people at month 624 against main's 2,357 (the laptop, main at
e6b876934, `LongPlaytest.probeCity` with the month's flows summed by year). It is not that fewer leave broke: HF1's
city loses more of them, 130 a year by 1950 against 40 (2.1% of its people against 1.7%). It is the draw, the posts
and the homes, from the city's third year:
- HF1's first bakery is an Industrial Bakery at month 28 (65 posts), main's a Bakery at month 31 (54), on forecasts
  of 545 and 534 kg a month. The builders' 270 posts come at month 30 rather than 36.
- The landlords plan homes for 2.25 people a post, on site and coming (`RealEstate`, `latentDemand`), so HF1's need
  reads 668 to 1,219 places at months 33 to 35 against main's -80 to 471. Main's landlords hold at month 32 ("housing
  ahead of jobs"), and from month 42 to 60 on "no land - needs 743 m², 239 m² free" for a Compact house, with its
  people flat at 934. HF1's build Terraces and a Mixed walk-up: 1,916 places at month 48 against 1,280.
- Arrivals follow the draw: 4,443 posts and 9,010 places in 1950 against 1,742 and 3,316.

So it is one town's path, a three-month lead compounded through the land. It is not a law of HF1's: the 80's medians
for the people run the other way: 0.66 to 0.93 of the base's on 0.9.282 and 0.68 to 0.93 on 0.9.276 ("What it read", above).

## The checks restated, each to what the model now does
- **DeathRecordCheck.** The record's orphans are caused: nine in ten of the played town's adults leave at once
  (`ADULTS_GONE`), and the families cannot hold the children. Until HF1 the town kept orphans of its own; now it keeps
  none. Section 5's pin (+1.14, "unexplained") is a law now: no child waits. The households of adults alone keep
  every adult the families left them, up to what they need, except those who take in a child left over
  (`aloneKeptShort()`). PH1 reads a bare model beside each town, whose fresh build still leaves bands with children;
  the memory's leaves none. The later starts' "households of adults alone short in some month" is printed, not
  required: since HF1 a lost job leaves the household standing, so the played towns are not short. Section 5 causes
  the shortage that law is about, in a bare model.
  The layoff pair's "the wave is over within the two years" (REV-HF1 P1): with the families bidding on their EI, the
  closed town ends the two years a few out of work above its twin (152 against 146; on the old bid the wave ended in
  month 15). A region that loses jobs for good comes back over years (Blanchard and Katz 1992), so the wave's end is
  printed, not required, and the one-orphan bound holds in every month of the two years, in the wave and after it.
  Main has the same line red since 12-03 (`docs/notes/gate.txt`, and `known-reds.txt` under FS11: "no recovery
  after its global widest"); on HF1 the line is printed, so that red is not HF1's to carry: DeathRecordCheck is green
  on HF1 with 0.9.270 merged.
- **HouseholdMemoryCheck.** Section 3's replica builds the people left over the memory's way (`placePoolFirst()`).
  Since ORB1 the young place their children while their adults last, so in that month the young offer none; the
  figure is printed, and the offer is caused in a second fixture, a month short of young adults (REV-HF1 P4), where
  the same law holds with the children offered. Section 4's babies: the households that needed a
  baby shrink by exactly the babies gone, with the households of adults alone let go to take in the grown babies
  counted beside them.
- **PopulationCheck.** A band from the future is three slots since HF1: the alone's children are the save's last
  block (`aloneSlots()`).
- **OutsideCheck.** The out of work are credited the month's EI on their own row and at their families' tables
  (`outOfWorkCredited()`); and a working cell bids for a home on its earners' net wages and its table's EI (REV-HF1 P1).
- **EducationCheck.** The revenue total's sum takes the last three of `getTotalRevenue()`'s lines (capital gains tax,
  dividend tax, unclaimed receipts). On HF1's path the month read has some of them; the sum is the same mend WN3 made.
- **SaveFileCheck.** FRW1 plays on a month at a time to a month whose rent weights carry the subtraction's dust: that
  is about one month in two, m25 on HF1's path. MED2 made the same mend on main (0.9.274, `FRW1_DUST_MONTHS`), so
  since that merge HF1 keeps main's and its own `FRW1_MONTHS` and `carriesDust()` are gone. Section 12 sets the
  households' purse by hand before the issue (`HoldersCheck.setSpare`): on HF1's path the cells sat at their cushions
  at the settle. plots-later holds every sector for its six months and orders a House at month 7, so the one site is
  the orders' own. It was the landlords' Duplex, finished by month 7 on HF1's path.
- **BuildCardCheck (the dry run of 12-05, red only here, nine lines in sections 14 and 15).**
  - **What failed:** a House let for $0 in the check's town, so its lender read a rent of nothing. Probed at m26
    against main's classes (`target/mut/probe-src`, BccProbe and BccSeq), HF1's town has 73 out of work against
    57, and 578 working households in the clearing's demand against 538. The asked burden is 0.408 against 0.368,
    with take-home pay the same (75.3 against 75.1). Migration's affordability pull falls to 0.737 against 0.839, and
    its target (2,053) falls under the 2,103 people; main's stood 237 over. So the forecast sees no newcomers.
    A new House lets only to the unhoused left over, and the three Houses section 9 places in its pipeline
    (`buildStack(house, 3, false)`) take them: after section 9, HF1's House reads a rent of $0, and main's $0.051.
    It is not P3's `workers`, since posts less workers stay 388.6.
  - **Reality:** a lender refuses a home in a town losing people, so the sums are right; the sections' premise is
    not. The orchestrator agreed (12-05 07:17).
  - **Before:** sections 14 to 16 read the shared town after sections 1 to 13.
  - **After:** they read a town of their own, `town(root, "lender")`, built as the shared one is, with 16 after 15
    as before. 16's site is told apart by the units left on the contracts (`BuildCard.onSite`), which the month 15
    plays bills, so 16 on the shared town alone read citys 10 and markets 6 where 12 and 4 were due.
  - **The premise line, at the head of 14:** "fixture: a town with tenants for one more House: one would let for $55.70
    a month (Migration's target 2053, its people 2103; none of section 9's orders in its pipeline)". Mutation (14 to 16
    back on the shared town): it reads $0 and FAILs, with 19 FAILED in all; mended, all pass. The tiles' line
    "Houses on site" now prints the reading before the orders beside the one after.
  - **REV-HF1's P3, taken (12-05):** the real effect is asserted where it falls. `theLender` takes the shared town
    too, and after the premise it says, on the shared town after section 9:
    - "fixture: the shared town, section 9's three Houses in its pipeline, has no tenant for one more: one would let
      for $0 (Migration's target 2053, its people 2103)"
    - "A TOWN WITH NO TENANT FOR ONE MORE HOUSE: the lender reads no rent and refuses it, with 99% of its cost in the
      till (cover -20.69 against 1.20)"

    Mutation (the town of its own handed in as the shared one): both FAIL, at $55.70 and cover 48.31. The first line is
    HF1's path: on main's tree the shared town still lets that House for $0.051 after section 9, so it would read a rent.
  - **Variants tried and dropped:** opening more posts in the shared town (four bakeries in month 18, target 225 over),
    or playing 36 months (309 over), keeps the House letting, but each breaks other sections (7 and 5 FAILs by
    section 13). 900 or 1,000 Houses leave the margin at +39 or +47, and the House still lets for nothing after
    section 9.
- **Dry run 2's ten (12-05, 1dc6147bd, 48 NEW lines).** Each cause, and what was done:
  - **SankeyCheck** (a model fault, mended): `HouseholdFlow.of` drew a wage for every earner and the pension as the
    rest, so a family with an adult out of work at its table drew a negative pension (the young town, month 35,
    COUPLE at UNSKILLED, -8.06e-4). It draws the statement's three parts now, `HouseholdAccounts.incomePartsFor()`:
    the earners' wages, the table's EI, the pensions (d199a558a). OutsideCheck 7 asserts it cell by cell.
  - **HoldersCheck 13a** (stale since BPM1): its two settle lines were BK2's, held only while the played reopening's
    premium stayed inside the bank's own discount; HF1's path passed it by $0.064k, and the model did what 13a's
    extra line (BPM1) asserts. Restated to BPM1's rule (a54bd7070).
  - **EssentialWorksCheck** (the fixture): with eight depots the plant waited 217 months on main and 245 on HF1 (the
    builders fill 39.9% of their posts against 42.5%), past its 240-month life. Twelve depots, the premise its own
    line (73f38abee).
  - **SectorsViewCheck** (a model fault, mended): the city of millions' jump month left the established families'
    tier fit unable to meet both margins, and its 500 passes drove fifteen cells to 5.9e-315 households; their savings
    divided by that went NaN, and so did the city's people a month on. A cell under `FamilyModel.FIT_ZERO` (1e-200) of
    its stage holds none (914870601). It moves a run only where a cell falls under 1e-200 of its stage, which is a
    run on its way to NaN. The trace's proof (the orchestrator's and REV-HF1's P1, 12-05): FIT_ZERO is the only
    change to the month since 1dc6147bd, where the 80 was read (d199a558a's `incomeParts` adds wage, pension and
    benefit in the order main did), so a counter of its zeroings settles it. A side `FamilyModel` printing each one
    read 0 over LongPlaytest's 2,405 months (all its checks passed) and 15 over SectorsViewCheck's city of millions,
    the control. It never fires on the trace's path, so the trace is byte-identical by construction and the 80 stands.
  - **PanelPagesCheck, the people page** (HF1's path, restated): it draws the "going short of food" alarm (4.7% of
    households), and that alarm's door is the Household money pill, drawn on the alarm's row; the check held every
    such door at the section's head. Restated: a door to Household money stands on its row or on a drawn alarm's
    (`ALARM_ROW`, 40 px), and the sixth chip's tie is said by count (1c0f2a948). Reality: 17.8% of the ten provinces'
    households were food-insecure in 2022 (PROOF, from Statistics Canada's Canadian Income Survey).
  - **KeptCheck, the Investors pages** (a screen fault, mended): a share's ladder redrawn the month a mark went off the
    book kept the hidden tick, label and band at their old bounds, where one built new holds none, so the kept page
    and the page built new read different signatures (dry runs 1 and 2 alike). `ShareLadder.layoutChildren` lays a
    hidden part at nothing (08e93ad87); BooksPanelCheck 11 asserts the ladder redrawn against the ladder built new.
  - **KeptCheck, two premises** (HF1's city, restated; 4b09c601d): Search's final partial page may take a bond
    number's first digits, so the queries are the issuers and "#1" to "#99"; and section 92 waits out a market too thin
    for the least issue (`Game.minimumIssueSize()`) as it waits out a panic (HF1's city at month 5540 bid 7.7e14
    against a 1.29e15 least issue, and sold all six 95 months on). KeptCheck's city is box-tuned (the laptop runs it to
    other months), so the dry run is the first to read these two.
  - **FrameCheck 13** (HF1's city, restated): a month of HF1's city took 68 px from People, more than GROW_PX's 60, so
    the page at its foot shrank under the check. The foot's growth is `FOOT_GROW_PX` (4 × GROW_PX), the month's own
    change its premise line (06d2b213d).
  - **AuctionCheck 7 and 8** (HF1's city, restated): its share book fell 1,940 in months 57 to 60 and took the bank's
    equity (170 on a weighted book of 12,135; main's 1,113 on 6,412), so the bank had no room for the city's paper
    (D20: its room is its capital) and the lineup sales came up short. A bank whose capital a crash has taken sits the
    auction out, as a real one would. The sections hand it room from abroad (`handRoom`, `Bank.injectCapital`) for all
    of the households' spare (`ROOM_OF_SPARE`), between months; main's city had 37,504 of its own, so there it hands
    nothing (cd0423057). The premise is its own line in each section.
  - **CausesOfDeathCheck 15, the 1951 elders** (HF1's default city, restated): the city stands at 6,500 people in 1951
    against main's 2,400, its senior care covering 8% of its 475 seniors (6% to 9% by month) against main's 24% to 41%
    of 174. By Jerus's ELDER_SWING (1.8 unserved, 1 at half) an elder's own rate is 1.62 to 1.68 times the half-served
    base against main's 1.11 to 1.36, so the elders stand at +28.3% over the table where main's stood at -9%. The band
    MED2 set by the default city's care opens over the table alone: 40% over (`ELDERS_1951_ABOVE`) and 25% under as
    before, so a fault that lowers their deaths still reads red (REV-HF1 P2; 5702e5bd0 opened both sides). Each table
    year's row prints the year's mean senior care.
  - **MonetaryCheck, the original town's supply channel** (known reds under RTS1, the ship file's two rows, agreed by
    the orchestrator and REV-HF1, 12-05): "a higher
    rate causes fewer funded homes to start before the window" and "...raises the same class's rents later" read 15/57
    homes and 0.051/0.037 at 3%/10% on the box (main's 81/45), and the laptop's whole check in order reads the same.
    The probe of the check's own comparison alone (`policyComparison`, without the sections before it) reads 36/36 on
    HF1 and 59/59 on main, on the box and the laptop alike: the probe's towns are not the check's, whose earlier
    sections leave static state; the platforms agree.
    HF1's town builds Houses (H120) where main's builds Duplexes (D90), its down payment the limit to month 31
    ("its own funds put the 15% down on 5") and its land from month 32 at every rate ("Real Estate=Holding: no land -
    needs 743 m², 52.9 m² free"), so the rate never reaches its starts. Over the original and the sixteen declared
    towns (laptop): HF1's starts 604/612/642/655 at 3/10/20/40%, fewer at 10% in 0 of 17, the later C01 rent higher at
    10% in 16 of 17 and the paid rent in 16; main's 988/992/952/936, fewer at 10% in 1 of 17, rent 13, paid 15. So the
    starts law does not hold between 3% and 10% in main's towns either, and in HF1's land-bound towns a higher rate,
    which holds back the shops' building (a Convenience Store "would not cover its interest"), leaves the houses more
    land. This is RTS1's question (its row: one town's reading held on main, the towns contradict it). Reality: where
    land binds, supply answers prices little (Saiz 2010, "The Geographic Determinants of Housing Supply", QJE 125(3)).
  - **MonetaryCheck (c) and (d), town 21 at 40%** (HF1's path, restated): the town's shelf closes 10.9% over its floor
    and its non-shelter effect is -3.09 points, and neither line found a shortage: the check counted a month short only
    with the shelf's target at CLEARING_CAP (1.5 times the floor) or the sale past it. The box probe (12-05, the whole
    check in order with the shelf traced; the laptop's whole run reads the same) found one under the cap: the shelf
    stands at its floor to month 81 (the clearing price 0.000186 against a floor of 0.00931), then the sale clears at
    0.0127 to 0.0132 in months 82 to 84, 1.37 to 1.42 times the floor against a cap of 0.01394, and the shelf moves to
    0.01033 by the close. A clearing price over the floor is demand past what the shops hold at it, a shortage at any
    mark-up. `shortOfGroceries` now counts a month whose target stands more than SHELF_SETTLING over the floor ((d)'s
    own margin), the line it replaces beside it. Town 21 names months 82 to 84 and is positive at the floor (+0.1165
    points); (d) reads none unshort. The measure only adds months. Three lines read it: (c), (d), and the original
    town's `carried` (the line "the original smaller headline response is carried by measured physical shortages"),
    which asks that every short month at 40% be a month of physical shortage. That one could fail on a wider measure,
    but it does not: the original town's physical months are 72 to 84, and the line is green on the laptop's whole run.
    Because one short month at a bar of 2% could stand for any closing mark-up, (d) has a second line (REV-HF1 P3): a
    shelf may close over its floor by at most its window's highest target plus SHELF_SETTLING. Town 21's 1.109 stands
    against 1.42.

## Reality
- Statistics Canada, 2021 Census, The Daily 2022-07-13: 26,675 foster children aged 0 to 14 (of nearly 6 million,
  about 0.45%); 29.3% of households one-person, 4.4 million people living alone, 15% of those 15 and over; 35% of
  young adults 20 to 34 living with a parent, unchanged from 2016 (31% in 2001). Headship moves over decades, not in
  the month of a layoff.
- Cleveland Fed, Economic Commentary 2012-12, "Household Formation and the Great Recession"; FRBSF Economic Letter
  2016-05, "Household Formation among Young Adults" (the brief's): formation falls with unemployment over years,
  through the young.
- Wiemers (2014), "The Effect of Unemployment on Household Composition and Doubling Up", Demography 51(6), SIPP,
  doi 10.1007/s13524-014-0347-0 (REV-HF1's): unemployment's link to doubling up is small, and not significant with
  individual fixed effects, so a lost job rarely changes who lives at the table: the household stands.
- The model's out of work live alone at the families' one-adult share: 18% in DeathRecordCheck's town (23.7 of 131 at
  month 60), 24% in AshbourneCheck's fixture; near Canada's 15% of adults alone plus the lone parents.
- Blanchard and Katz (1992), "Regional Evolutions", Brookings Papers on Economic Activity 1992:1, 1-75: a US state
  that loses jobs for good comes back to the nation's unemployment rate over five to seven years, mostly as workers
  leave, not within two. DeathRecordCheck's closed mill no longer has to be over its wave in two years.
- The orphans are children no household was built for. A real city has next to none of those; its children in care
  (0.45%) are another thing, which the model does not keep. HF1's towns hold 0 to 0.35 (of about 900 children); main's
  0.2 to 2.9, and +10.7 at an eviction (HO1).
- PROOF (University of Toronto), from Statistics Canada's Canadian Income Survey: 17.8% of the ten provinces'
  households were food-insecure in 2022. HF1's path draws the "going short of food" alarm at 4.7% (PanelPagesCheck).
- Saiz (2010), "The Geographic Determinants of Housing Supply", Quarterly Journal of Economics 125(3): where land
  binds, housing supply answers prices little. HF1's original town is land-bound from month 32 (MonetaryCheck).

## For the manual (not this batch's to edit)
- A lost job no longer splits a household: the adult stays at the family's table, on its ledger with the benefit;
  only the out of work who live alone are a household of their own, and they keep their door. The households figure
  and the doors sought do not move in the month of a layoff.
- The evicted who leave the city take their children with them.
- The newcomers' children are placed with their adults: the orphan section holds next to none.

## REV-HF1's NOT YET on 6e43f089f (12-03 06:40), and how each was mended
1. P1 the housing bid priced every grown-up of a working cell at a full net wage, the out of work at its table too
   (HouseholdBalance's `strikeHousingBudgets` takes `scheduled` whenever finite). Mended in Game
   (`housingIncomeOf()`): the bid is the statement's figure, netWages × earningWeight × (1 − at the table) + grownUps ×
   at the table × the tier's table EI ÷ the tier's out of work at tables, kept by cell for the month
   (`getStruckHousingIncome(key)`, not saved). OutsideCheck's city EI section asserts it cell by cell, red by m5. The
   notes' "their figures move a little, not their totals" is gone (the money section). It moves the trace:
   DeathRecordCheck's wave fixture restated (The checks restated).
2. P2 the take-in's release unbounded. The law as asked, in DeathRecordCheck 6 and the later starts (`takeInLaws()`),
   red by `wanted` doubled (m6b). It found a real residue, .0054 of an adult left to the builder on the old bid (m5):
   mended by the hand-back (ORB1, above). With the hand-back, `wanted` doubled alone (m6) is green: what the children
   do not take goes back, whatever the round asked for.
3. P3 HousingMarket's `workers` counts the housed out of work at a family's table: kept, and said in the code and the
   notes (the money section's landlords' plan).
4. P3 HouseholdMemoryCheck 3: a memory model short of young adults (the young held, the town grown from 6,000 to 7,500)
   whose young's builder offers the established 368.24 children it cannot place, the law held at 1e-6; red by m7.
- Reality: Wiemers (2014) added.

## Where HF1 stands (2026-12-03)
- REV-HF1's four mended (above); the touched harnesses (DeathRecord, HouseholdMemory, Outside, Ashbourne,
  HouseholdStage) green on the laptop. P1 moves the trace, so the whole suite has not yet read it: the ALL dry run is
  the pick (the orchestrator, 06:28), on the box after SW3, MTI1 and OBK1, on "HF1 dry go".
- 12-04 13:20: main 0.9.275 (EDU3) merged; HF1's six (DeathRecord, HouseholdMemory, Outside, Ashbourne,
  HouseholdStage, SaveFile) and EducationCheck green on it. Waiting on "HF1 80 go" (after LE1 ships).
- 12-04 19:00: main 0.9.276 (LE1) merged at cef30d372, with --fast and HF1's six green on it. The 80 ran on the box
  and was PASS against 0.9.276.md (above); it yielded to UXE1's dry runs on the way. My background task hit its
  2-hour limit in the scoring, after the runs had come home, so the score was run again here (ENS_PART=score).
- 12-04 19:10: the verdict was recorded by the orchestrator ("nothing owed by 'Reading a lag'"), and main 0.9.277
  (UXE1, interface only) was merged with --fast green (e3675f7e0).
- 12-05 00:10: main 0.9.278 (UX20, interface only, trace identical) was merged with --fast green (0a69976d4).
- 12-05 01:30: main 0.9.279 (UX22, interface only; its vault floor is a keyed DataSave field, no clash with the
  FamilyModel tail) was merged, and SaveFileCheck is green on it (8115fa27e).
- 12-05 05:25: main's new nightly red (NRD1, queued; PrizeCheck's "Invalid housing quantity" on 0.9.279) is on HF1 too,
  on the laptop at 8115fa27e. It throws in section nineteen (`playHanded`), from `Game.clearTypedHousing` building a
  `HousingChoice.Demand` (the guard on `count-sharing` or `budget`). That budget is struck from the income HF1's bid
  changes for the working cells. Main throws without HF1, so the cause is in its six merges since 0.9.273 and is
  NRD1's, but NRD1's bisect should know that HF1 touches the same line. PrizeCheck is nightly-only, so the gate does
  not read it.
- 12-05 06:17: "HF1 DRY GO". Main 0.9.280 (UX21, interface only; the PrizeCheck row known under NRD1) was merged
  (0f29f5404). The dry run (/home/jerus/cbs/runs/cbs-gate-HF1-fRCOo0Ov) was RED on one NEW harness, BuildCardCheck,
  sections 14 and 15. The cause and the restated fixture are under "The checks restated"; it is green on the laptop.
  The orchestrator owes a short REV-HF1 delta look before the next dry run, which follows GCL1's gate.
- 12-05 08:10: dry run 2 (1dc6147bd, main 58fc408b7 merged; /home/jerus/cbs/runs/cbs-gate-HF1-ArFPWefg) RED on ten
  NEW harnesses, 48 lines (unnamed.txt in full; the stop message shows ten). Mended so far, each red by mutation:
  SankeyCheck (Household money drew a negative pension for a family with an adult out of work at its table:
  HouseholdAccounts.incomePartsFor(), d199a558a); HoldersCheck 13a (BK2's floor, stale since BPM1, a54bd7070);
  EssentialWorksCheck (the fixture's depots, 73f38abee); SectorsViewCheck (the city of millions went NaN: the tier
  fit's 5.9e-315 cells, FamilyModel.FIT_ZERO, 914870601).
- 12-05 10:35: the other six read and answered ("The checks restated", dry run 2's): PanelPagesCheck, KeptCheck's
  ladder (a screen fault, mended) and two premises, FrameCheck, AuctionCheck and CausesOfDeathCheck restated, each
  green on the laptop but KeptCheck, whose city is box-tuned. MonetaryCheck is not mended: its original
  town's supply lines are RTS1's question on HF1's land-bound towns (asked: known reds under RTS1), and (c) and (d)'s
  town 21 needs the box (asked). Main has not moved (58fc408b7).
- 12-05 11:50: the orchestrator's answers and REV-HF1's (HOLD only on FIT_ZERO's proof) met. FIT_ZERO's counter read
  0 over LongPlaytest's 2,405 months and 15 on the control, so the trace and the 80 stand. CausesOfDeathCheck's 1951
  elders band is 25% under and 40% over (P2, a7d0a2dda). MonetaryCheck's original-town lines are two known-red rows
  under RTS1 in the ship file, carrying HF1's land-bound path for RTS1. Town 21's cause was found on the box (a shortage
  under the cap from month 82), and (c) and (d) count it (38a674c49). The 2.7x city is named above. Main 0.9.281 (NRD1)
  was merged with --fast green (fd66e36dc, maps b089530c5).
- 12-05 12:17: REV-HF1 SHIP on e6cd96e3d. Its two P3s were taken (a89336db1). DK1 (0.9.282) moved the playtest, so a
  new 80 ran: PASS against 0.9.282 (above, 479f18b84). Main 0.9.283 (UXM1, interface only) was merged with --fast green
  (11882764a). PrizeCheck is all 283 ok on HF1 with NRD1's mend.
- 12-05 13:05: dry run 3 (11882764a, main 86e6984b5; /home/jerus/cbs/runs/cbs-gate-HF1-nvo6MHx9; the suite took
  3,214 s) is RED on one NEW harness, KeptCheck, with 3 lines. I read unnamed.txt in full: it holds these alone. Not
  mended, by Jerus's word at 13:47 (Codex until the 00:00 reset; a Codex session takes the mends):
  - "Retail, Investors: the redraw and the next equal a page built new" and "Freight, Investors: ..." (log lines 1277
    and 1296). A hidden, empty Label in IBM Plex Mono SmBld (visibility=false, at line 210 and line 216 of the
    signature) is kept at 0.0x13.0 where the page built new has it at 0.0x0.0, repeated twice: "a kept fault". It is
    the same class as the ladder fault mended above (a hidden node keeping its old bounds), on another of the Investors
    page's hidden labels. Other sectors' Investors pages are green.
  - "the land office with a short buy said (a bond) opened in the panel: the redraw and the next equal a page built new"
    (log line 7007). The kept label "THE MONEY IS IN, THE LAND IS NOT" carries -fx-wrap-text=true and
    -fx-max-width=530 (468 px wide), and the one built new has neither (173x15). This is the Land office, UX21's and
    UXM1's interface, new on main this day. Whether main reds here too is not read.
- NEXT: a Codex session mends KeptCheck's three, then dry run 4, unnamed.txt read in full. Then the gate-run line,
  the marker dropped last, and "HF1 ready at". The ready mail says that main's DeathRecordCheck known-red rows (gate.txt's wave line, known-reds' FS11)
  go stale when HF1 ships, since HF1 restates that fixture, and gives the NRD1 PrizeCheck note.

## Checks

### Each mend red by mutation (each compiled into its own folder ahead of the tree's classes)
- m1, the out of work outside the build again (`rebuild`'s housed out of work added to the adults at home): AshbourneCheck 4
  six reds (the households, the doors both months; the adults outside rose by all 400); HouseholdMemoryCheck 8 nine
  (61.6 no longer fitting, households -92.4, doors +57.6, orphans +4.8 against the twin).
- m2, Game's children not moved with the broke: DeathRecordCheck 3b two reds (the children who left 0.27 short of their
  households'; none had children).
- m3, `placePool()` returning at once: DeathRecordCheck 3c two reds (11.366 orphans over the twin, main's figure to
  the third place).
- m4, `takeInLeftOver()` returning at once: DeathRecordCheck 6 red (4.089 orphans over the twin in the layoff month).
- m5, the housing bid a net wage for every grown-up again (`housingIncomeOf()` returning `netWages × earningWeight`):
  OutsideCheck two reds (the families at the tables bid no less than a full wage each; the worst cell .5155 off). On
  DeathRecordCheck it is the old trace: the wave over in month 15, and before the hand-back the later starts' .0054
  left to the builder (0 with it, `target/mut/m5-DeathRecordCheck-handback.txt`).
- m6, `wanted` doubled: DeathRecordCheck red before the hand-back (6.0182 in section 6, 1.0191 in the later starts left
  to the builder), green after it; m6b, `wanted` doubled and the hand-back taken out: the same two reds.
- m7, the young's `offerChildren` returning at once: HouseholdMemoryCheck 3 three reds (the replica 29.68, the
  short-of-young fixture and its law 36.36).
- Dry run 2's (12-05):
  - m8, `HouseholdFlow.of`'s old lines (a wage for every earner, the pension the rest): OutsideCheck 7, 48 refused,
    0.898 and 0.797 off.
  - m9, the bank's discount floored as before BPM1: HoldersCheck 13a re-strikes -0.063989.
  - m10, EssentialWorksCheck's eight depots: the plant waits 245 months of its 240.
  - m11, FIT_ZERO 0: SectorsViewCheck five reds (the people and the audit NaN).
  - m12, PanelPagesCheck with no alarm's row allowed: the people page's door at 344.8 px reads red ("alarms' rows []").
  - m13, ShareLadder unmended: BooksPanelCheck 11 two reds (part 1, the band at 32.1,19.0 306.1x10.0 kept, none new).
  - m14, `handRoom` taken out: AuctionCheck 7's premise reads the bank's room 0 against the households' 5,828 (the
    probe at month 61: equity 170.2 on a weighted book of 12,134.9); handed, it reads 5,828 against 5,828. Dry run 2's two reds are
    the same city without it.
  - m15, the elders' base 15% higher (`AgeBand.ELDER` .1277 × 1.15): CausesOfDeathCheck five reds, 1951's elders at
    +55.6% against the restated 40% over and 1921's at +65.8% of 60%. Lower (REV-HF1 P2): at 0.48 of the base 1951's
    elders read -28.8%, red against 25% under where 5702e5bd0's symmetric 40% read it green; at 0.47, -42.6%; at
    0.45, -42.3%; at 0.35, -54.2%; at 0.5, -21.7% and green. The city moves with the base, so its 1951 reading is not
    monotone in it.
  - m16, `shortOfGroceries` at the cap alone, as before: MonetaryCheck (c) and (d) red on town 21 at 40% (dry run 2;
    the laptop's whole run reads the same town, -3.0935 points).
  - m17, the shelf drifting 1% a month over its target when nothing is short (`Retail.repriceShelf`): MonetaryCheck
    (d) red, 63 of 64 town-rates closing over their floor and 45 of them with nothing short.
  - m18, the shelf overshooting 3% a month while its target stands over its floor (`Retail.repriceShelf`): MonetaryCheck
    (d)'s second line red (REV-HF1 P3), 15 town-rates closing at 1.57 to 1.69 of their floor against a highest
    target of 1.5, while the first line, a short month in each, reads none unshort.
  - Not shown by mutation: KeptCheck's two premises and FrameCheck's FOOT_GROW_PX. Their cities run on the box to
    months the laptop's do not reach (KeptCheck 1740 against 1729), so dry run 3 reads them first.

### The rows this settles
- **DRC1** and **ORB1** are settled here, in full: their QUEUE.md rows are this batch's to delete (ship.sh takes out
  HF1's alone). DeathRecordCheck's pair no longer gives the out of work a year's pay (DRC1's "then the fixture gives
  that up and reads both towns") and is held to one orphan after the wave as in it (ORB1's "held to one orphan in every
  month again").

## Calls (★), each taken on its recommendation
1. ★1 The out of work who live alone stay a household of their own (the `UnemployedHousehold` cells), at the families'
   one-adult share, so EI, savings and eviction keep their ledger; the rest are their family's. Rec: as built.
   The other way, every out-of-work adult at a table, would leave nobody to evict.
2. ★2 The EI of those at a table is put on their tier's row and split by them, not by the row's earners. Rec: as
   built: exact, and the statement shows it.
3. ★3 ORB1 with the memory on only, as OX1's and OX2's placements: the bare fresh build keeps its orphans, which its
   own fixtures read. Rec: as built.
4. ★4 The young's headship over years not built here: HF2 queued. Rec: queue it; the 1% re-forming stays the pace.
5. ★5 In a month short of adults, a child the month leaves waiting takes an adult from a kept household of adults
   alone (single adults first). Rec: as built. The other way, keeping the households alone first as OX2 did, leaves
   those children in the orphan section.
6. The People screen's households line and RealEstate's count read the counted households; the matrix's own total and
   average size stay the matrix's. Rec: as built (the brief named those figures).

## HF1cx: finishing dry run 3's three kept reds (2026-12-05)

- Took over at `8f78cdb18`, with main `86e6984b5` (0.9.283) already merged. A read-only Codex helper,
  `HF1-kept-trace`, traced each cause in its own detached worktree and reported complete by bus at 14:14.
- Retail and Freight's Investors pages keep `ShareLadder` through `shareCard`'s `Kept.of`. An absent bid, ask or
  last mark clears and hides its label. The previous HF1 mend already zeroed the label's Region bounds, but its
  raw `new Label()` bypassed `Kept.newLabel`'s empty-text skin guard: the old skin Text still held 13 px of height.
  `ui/SectorScreen.ShareLadder` now installs that same text-visibility binding locally, once at construction; words
  returning make the skin visible again. The geometry reset stays as it was. This is UX25's shared file: the mend is
  confined to the share ladder's constructor, away from its operationsPage, sectorCard, SectorPane and flowCard work.
- The Land office panel's `bestOffers` short-buy scope calls `fellShortCard`, which draws `Pieces.alert`. Its kept
  heading can previously have been an alert's body, retaining wrap=true and maxWidth=530. `ui/LandScreen.fellShortCard`
  now explicitly sets the heading's wrap=false and computed max width on every branch (cash, paper, overdraft),
  matching a fresh heading. ★ Keep this reset local to the Land office; no shared Pieces or Frame method changes.
- No changes to `ui/Kept.java`, harnesses, fixture premises, conservation, saves or threading. Only the two `ui/`
  files above changed since takeover: the model trace is unchanged, so the 80's PASS at `479f18b84` against
  `docs/ensemble/0.9.282.md` and REV-HF1's SHIP stand; no new ensemble or review is owed for these local screen mends.
- KeptCheck PASS on the gate box at `0d032dfdc`: `bash tools/check-box.sh KeptCheck`, exit 0, 571 s in the
  suite (591 s round trip), 1 harness passed and 0 failed. Its own log ends ALL OK; the three exact former red
  comparisons (Retail Investors, Freight Investors, the bond short-buy panel) each read OK. Box check folder:
  `/home/jerus/cbs/runs/check-HF1.WeM0v2` (the check removes its remote scratch); kept local evidence:
  `target/HF1cx-kept-evidence/KeptCheck.log`, `suite.txt`, and outer log `target/HF1cx-kept-box.txt`.
- `./batch-check.sh --fast` PASS, exit 0: compile OK (115 s), maps regenerated, Stale 0 firm findings and 240 soft,
  four changed generated docs only (`docs/dials.md`, `docs/map/LandScreen.md`, `README.md`, `SectorScreen.md`).
  Outer log: `target/HF1cx-fast.txt`. Both launchers have recorded PIDs and 7,200 s timeouts; all runs have ended.
- Fresh fetch after the checks still gives main `86e6984b5`. `sh tools/pick.sh origin/main HEAD` picks ALL,
  305 harnesses (Game has 261 readers), review line `needed - saves: HistorySave.java`. That is the original reviewed
  batch; REV-HF1's SHIP on `e6cd96e3d` and its later approved P3s stand. These mends restate no check and add no
  money, save or threading change. No --pick run: the authorized dry run is the ALL check.
- `git diff --check` and `sh tools/known-reds.sh HF1 docs/queue/HF1-ship.md` PASS; LF endings retained. Existing
  MonetaryCheck/RTS1 rows stay; no new exemption. Publication: HF2 and CW1's queued rows land before `### UI`.
- Next: push the provisional ship file and mail the orchestrator "HF1 mends at" with the pick and review line,
  then wait for its go. No ensemble is owed: the two UI files above do not move the trace, and the 80 stands.
  Keep the marker until a green authorized dry run; merge main first if it moves. No new manual work.

### Dry run 4: transport interruption, no suite verdict (2026-12-05)
- Orchestrator authorized `5084774ee` against main `86e6984b5`, explicitly preserving REV-HF1's SHIP and the 80.
  Normal launcher, 7,200 s timeout, PID recorded: `/home/jerus/cbs/runs/cbs-gate-HF1-Ox6rdCbn`.
- A connection loss cancelled the gate at 19:03:47 UTC (exit 130). The wrapper later ended 1: SSH "Network is
  unreachable", failed tar, no returned gate exit. Box answered again at 15:06 local and no HF1 run was active.
- Read-only helper `HF1-dry-trace` recovered the run/check logs to `target/HF1cx-dry-recovered`, verified the
  ship.log/unnamed.txt/suite.txt hashes against the box, and read unnamed.txt in full (0 bytes; initialized before
  checks, so not a green verdict). The suite was incomplete: no receipt/checks.complete/times.tsv or suite summary.
- The only recovered assertion FAIL is MonetaryCheck's existing RTS1 common-basket floor line; no NEW red was
  established. BorrowScreenCheck logged render buffer exceptions but ended all OK. No source mend is indicated.
- Original and recovered refs still name branch `5084774ee`, main `86e6984b5`; rollback left origin unmoved.
  Outer log/PID preserved as `target/HF1cx-dry-attempt1.txt` and `.pid`. The partial run cannot be used for readiness.
- 15:13 orchestrator's order: UX25's SectorPictureCheck and KeptCheck go first (about 12 minutes); wait until box
  status has no UX25 check before retrying the same authorized dry run. Never force past another job or reservation.

### Dry run 5: GREEN, ready (2026-12-05)
- The orchestrator's 14:32 go on `5084774ee` explicitly kept REV-HF1's SHIP; no review owed for the UI mends.
  After the interrupted run, its 15:13 order put UX25's final named checks ahead of the retry. A guard waited until
  box status listed no UX25 check, fetched main, and checked the branch and clean worktree before launching.
  It started at 15:32:19 local: branch `5084774eed9df1385b8595b5a73c52a426aa015d`, main
  `86e6984b55e01068330db9c7013ee558f3999b77` (still 0.9.283). No reservation was released or forced.
- Kept run: `/home/jerus/cbs/runs/cbs-gate-HF1-MwcjbaGp`; home copy:
  `C:/Users/Jerus/AppData/Local/Temp/cbs-gate-HF1-MwcjbaGp`. Outer log: `target/HF1cx-dry.txt`;
  guard log: `target/HF1cx-retry-wait.txt`. Gate exit 0 at 20:27:18 UTC; wrapper ended 0 at 16:27:26 local.
- Fresh-clone receipt `cbs-gate-v1` and checks.complete present. Pick ALL 305; suite exit 3, 294 run, 284 passed,
  10 known failed, 3,191 s (check wrapper 3,214 s). All 23 display harnesses started; none may skip. Compile OK,
  maps regenerated, Stale 0 firm findings and 240 soft. Timing's three soft assertions and three observed path
  assertions are not counted. No NEW reds. Known-only: DenominationCheck, GroundSkipCheck, HealthCheck,
  HousingDoorCheck, MonetaryCheck, OrderDoorCheck, PlanCheck, PowerPlanCheck, RailDrawCheck and RoadCheck.
- `HF1-dry-verdict` read unnamed.txt in full (0 bytes), checked the complete receipt and suite, and verified all
  1,107 artifact SHA256 entries. I also read unnamed.txt in full: 0 bytes/characters. suite-new/new-reds empty.
  KeptCheck is ALL OK, exit 0 in 522.8 s: Retail Investors, Freight Investors and the Land office's bond short-buy
  panel all equal pages built new in this full suite too. Fresh main still `86e6984b5`; original review and 80 stand.
- Only these notes and the ship file changed after the completed dry run. Its gate-run comment is the ship file's
  FIRST line. Drop readiness's provisional marker last in its own commit; validate rows, push and verify origin.
  All parent launchers/waits and the log helper have ended. No new harness exemption or queued fix.
- Publication reminders: settle/delete DRC1 and ORB1 along with HF1; put HF2 and CW1 before `### UI`. Main's
  DeathRecordCheck wave known-red rows (gate.txt and known-reds.txt's FS11) become stale when HF1 ships: the
  restated fixture prints that line, so retire those exemptions. With NRD1 merged, HF1's PrizeCheck was 283 OK.
  No manual edit or further ensemble: final mends touch only the two UI files and leave the model trace unchanged.
