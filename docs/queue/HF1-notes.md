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
- Left as they were, and said: `disposableWithRowMoved`, the housing bid and the two readings in `HousingMarket` (929,
  933) still weigh a household by `earningWeight` alone; their figures move a little, not their totals.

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

## On main, and here

| check | main | HF1 |
|---|---|---|
| AshbourneCheck 4, 16% of jobs gone at month 12 | families -7.96%, seeking a door 3,524.2 -> 3,667.6 (+4.07%); +7.74% at month 20 | households -0.132%, seeking -0.132% (the fixture's drift); -0.123% at month 20 |
| HouseholdMemoryCheck 8, 15% of jobs gone in every tier, against a twin | month 2: 61.675 households no longer fit, new -33.384, families -95.059, doors +54.941; month 3: families -13.136, orphans -26.112 | kept, re-formed, no longer fitting, new, households, doors, orphans: the twin's to 1e-6, both months |
| DeathRecordCheck 3, the pair with no year's pay | month 23 of the window: 11.4 left broke, 34.1 unhoused; orphans 2.94 against the twin's 1.00 (+1.95); 1.6 after the wave with the year's pay | no eviction in the window; orphans 0.00 in both, every month |
| DeathRecordCheck 3b, month 24's town, savings past EI emptied | month 1: 0.96 adults left broke, their households' 0.47 children (0.489 per outside household) stayed | 16.61 adults left in six months with exactly their households' 0.69 children (to 1e-9); 0.347 orphans over the twin at most |
| DeathRecordCheck 3c, families arrive in a town of adults | 6.005 orphans in month 1, 11.366 by month 23; the twin none | 0 every month; every child left over placed, to 1e-9 |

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

## Reality
- Statistics Canada, 2021 Census, The Daily 2022-07-13: 26,675 foster children aged 0 to 14 (of nearly 6 million,
  about 0.45%); 29.3% of households one-person, 4.4 million people living alone, 15% of those 15 and over; 35% of
  young adults 20 to 34 living with a parent, unchanged from 2016 (31% in 2001). Headship moves over decades, not in
  the month of a layoff.
- Cleveland Fed, Economic Commentary 2012-12, "Household Formation and the Great Recession"; FRBSF Economic Letter
  2016-05, "Household Formation among Young Adults" (the brief's): formation falls with unemployment over years,
  through the young.
- The model's out of work live alone at the families' one-adult share: 18% in DeathRecordCheck's town (23.7 of 131 at
  month 60), 24% in AshbourneCheck's fixture; near Canada's 15% of adults alone plus the lone parents.
- The orphans are children no household was built for. A real city has next to none of those; its children in care
  (0.45%) are another thing, which the model does not keep. HF1's towns hold 0 to 0.35 (of about 900 children); main's
  0.2 to 2.9, and +10.7 at an eviction (HO1).

## For the manual (not this batch's to edit)
- A lost job no longer splits a household: the adult stays at the family's table, on its ledger with the benefit;
  only the out of work who live alone are a household of their own, and they keep their door. The households figure
  and the doors sought do not move in the month of a layoff.
- The evicted who leave the city take their children with them.
- The newcomers' children are placed with their adults: the orphan section holds next to none.

## Checks

### Each mend red by mutation (each compiled into its own folder ahead of the tree's classes)
- m1, the out of work outside the build again (`rebuild`'s housed out of work added to the adults at home): AshbourneCheck 4
  six reds (the households, the doors both months; the adults outside rose by all 400); HouseholdMemoryCheck 8 nine
  (61.6 no longer fitting, households -92.4, doors +57.6, orphans +4.8 against the twin).
- m2, Game's children not moved with the broke: DeathRecordCheck 3b two reds (the children who left 0.27 short of their
  households'; none had children).
- m3, `placePool()` returning at once: DeathRecordCheck 3c two reds (11.366 orphans over the twin, main's figure to
  the third place).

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
5. The People screen's households line and RealEstate's count read the counted households; the matrix's own total and
   average size stay the matrix's. Rec: as built (the brief named those figures).
