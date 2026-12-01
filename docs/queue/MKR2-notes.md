# MKR2 — the draw hands over what it says it took, and a residue is no household (PH1): notes

Built by Claude (MKR2, headless, started by the orchestrator) on batch/MKR2, cut
from origin/main 6a6fedd37 (0.9.229, UX2) and merged to 0.9.237 (FC3, at 5514bd914). **OX2 ships inside it** (batch/OX2 at
24ef7e83a, REV SHIP; its notes: OX2-notes.md), by the orchestrator, to save a second
ensemble and dry run: section E. Reviewed
at 6f3a08694 (REV-MKR2, six P1s: A2, B2, B4, D) and at 648d7d38c (two left: the words
of a city measured in part, and the saved slot; both B2). Two briefs, kept apart here and in the commits: MKR2's row of `QUEUE.md`,
and PH1's, `docs/queue/PH1.md` (ASH4-A's helper, 2026-11-23). The manual is not
this batch's.

## A. MKR2: the draw

### A1. What was found

As the row says. `Markets.draw()` gave each maker `local * stock / held`, and
returned `local`, whatever the pieces added up to. On main's lines:

- A lone maker's piece is `x * s / s`: a step off in 92,130 of 1,000,000 random
  draws (46,041 low, 46,089 high), one draw in eleven. A step low is a sliver the
  buyer booked and no maker gave; a step high takes more than the draw.
- Two makers' pieces miss the draw in 29% of random draws. COPPER is the only
  good two sectors make (Copper Mining and Copper Refining), so the only one it
  could happen to.
- A draw past the sheds took each shed by `h * s / h`, so one was left a step
  from empty.
- `Markets.quote()` had the same arithmetic again, so it did not always name the
  draw that followed it: in 2,000 seeded draws of COPPER the old draw gave exactly
  what it said in 1,696, and the quote equalled the draw to the bit in 1,159.

### A2. What was built

`Markets.split()`: how a draw falls on the makers (the units each gives, what
they give in all, and what is beyond the sheds), off the sheds as they stand
with `takenAhead` gone first. `quote()` and `draw()` both call it, so a quote is
the draw. `gives()` is MKR1's `handOver()` with the draw covered: each maker's
pro rata piece, the one with most on offer the rest. A draw of what the sheds
hold or more takes every shed whole (`stock.clone()`).

Calls:

- ★ **A draw's `local` is its trades' own sum** (REV-MKR2 1), added in the order
  they are booked, which is the order its readers add them in (`monthsDraws()`).
  Pieces that make a draw up exactly need not sum to it in Java: stocks
  [2, 2^-52 less a digit] and 1 + 2^-52 asked give [1, 2^-53], whose sum is 1.
  6f3a08694 reported `units` there, and its half-a-digit assertion passed it.
- ★ `Draw.units` stays what was asked for. What a draw brought is `local` and
  `imported`.
- ★ A draw the sheds cover imports nothing, whatever its last digit: only what
  is past what the sheds hold (`beyond`) comes from the world.
- ★ A draw past the sheds takes each whole, not `handOver()`'s capped pieces: the
  capped form leaves `h * s / h` in a shed and a sliver to import.
- ★ The covered give is not capped, as in MKR1's `handOver(..., covered, ...)`:
  it is the rest of the draw, under what that maker has by more than a step.
- ★ One `split()` for the quote and the draw rather than the same lines twice:
  MKR2's fault was two copies of one sum that had to agree.
- No save field and no format change. The trace moves in its last digits: an
  ensemble is owed (§C).

### A3. Checked

`MarketClearCheck` section 8, 35 new assertions (108 in all): the lone maker's
two cases (a piece a step low, one a step high), two makers of COPPER in both
orders, the reviewer's case, a draw past the sheds, `takenAhead`, 2,000 seeded
draws of every size, covered and past: `draw.local()` is the trades' sum **to
the bit**, and within half a digit of the draw; each draw against the quote, the
sheds, the sale and the purchase booked. By mutation: main's `Markets` (0.9.231)
17 red, 6f3a08694's 2 red.

## B. PH1: a residue is nobody

### B1. What was found, and where it differs from the brief

The brief's fault is real and was reproduced as a fixture on main (`OutsideCheck`
4b, `HouseholdFlowCheck` 9; §B3). Its three parts:

1. `Unemployment.reconcile()` puts `pool - total` in the off-EI group when the
   pool is a last digit over the groups' sum. The census makes a cell of it
   (2^-43 adults).
2. The hunger count of `HouseholdBalance.advanceMonth()` is
   `fresh[i] * headcount * (1 - ate / need)`: the cell's last sale's outcome, read
   for whoever is in the cell at the census. 103 people from the claim past its
   twelfth month were counted at the outcome of a cell of dust.
3. A cell that nobody was in since month 1 keeps its figures, so households
   coming into it also took its `meansIncome` (food assistance is judged on the
   year's investment income) and `capitalCeiling` (the most it may owe).

**What differs:** DenominationCheck's year-later red **on today's main is not
this cause.** On the merge the batch was cut from (6a6fedd37) the check is red a
year later on 8 lines and a decade later on 8 (16 FAILED): output 5.63e-05
apart, its year 2.85e-05, rent 1.42e-05, price level 3.97e-05, currency
5.40e-05, treasury 8.08e-06, shops' till 2.79e-04, bank 9.03e-05 a year on; a
decade on, output 2.8e-02. Played month by month (Probe2, the check's own
fixture): the plain and reformed twins are within 1e-12 to month 128, and part
in month 129, the eighth after the reform, where the bank reads 1.3e-04 apart,
the treasury 2.1e-06 and the currency 5.3e-07, with nobody off EI and hungry
people equal to the bit. Nothing of the goods, the sheds or the trade differs
until then.

The cause: **`SpreadPlanner`'s year of margins (CY1, 2026-11-24) is money, and no
reform divided it.** An order is tested on the lesser of the month's earnings and its
year's mean (`ProcessingSector.overYear()`). In the reformed twin the year was in old
money against a month in new, a hundred times it, so the year refused nothing. Heavy
Industry's Coke Ovens, which the plain twin's year refused on money, passed the money
gate in the reformed one and was held for staff instead, so it asked for its posts
(`WantedPosts`: 108 unskilled, 18 college and 4 university more than the plain twin),
and the wages those bands are priced at moved 0.3 to 0.7%. Probe2 on main with only
that mend: the twins stay within 2e-12 for all thirteen months. The same mend with
PH1's own changes: another path, and every city figure stays within 6e-14.

So DenominationCheck's red was CY1's miss (the reform touches every figure of
money and this one was not in it), and the mend is here, in its own commit, as
the brief asks to build to the cause. PH1's residue and its three inherited
figures are mended too: they are the fault the brief shows, and they can part
twins on another path (ASH4's, where the brief saw it). Neither was cleared by
the other.

### B2. What was built

- `Unemployment.reconcile()`: every group under `RESIDUE` (2^-40) of the pool is
  nobody, and then all are scaled alike to the pool. A group of nobody stays one:
  no last digit makes an off-EI cell. A pool with no group in it at all is off EI
  whole (nobody's claim is known), as it was.
- `HouseholdBalance`: what a household remembers goes with it. Two memories a
  household are carried as its stocks are (`memories()`: `meansIncome` and
  `capitalCeiling`), and **the last sale is carried beside them, in people**
  (people it fed, people short, people short at full shelves): `carryMeal()` and
  `addMeal()` in `carryTheFlows()`, `poolMeals()` for what goes through the pool.
  The hunger count is taken after the census (`countHunger()`), each household at
  its own outcome. The three figures of the sale are a month's working: never
  saved, cleared at the count.
- `SpreadPlanner.redenominate()`, called by `ProcessingSector.redenominateExtras()`.

Calls:

- ★ The threshold sits in reconcile rather than in the census: a cell of any
  positive households is a cell (RES3 keeps fractional owners), so clearing dust
  there would clear people. Nobody is *made* at the source, and the carry makes
  any dust left harmless. 2^-40 of a pool is thousands of times a rounding and
  far under a person in any city.
- ★ The same threshold catches `entrants`, the other door a last digit enters
  off EI by, since the group is compared after it has come.
- ★ **A survivor's meal is cut to the survivors before it is anybody's**
  (REV-MKR2 2): a widow brings her own head of the two that ate, and the people of
  the cell she joins keep theirs, whatever either ate. 6f3a08694 blended the two
  cells' households first and cut after: twenty hungry widows among twenty fed were
  26.67 hungry. The pool does the same: a household out of it brings the people who
  live in the home it comes to, no more than were at its table. On main a widow was
  in nobody's count at all (alone cells had never bought: 80 of 90).
- ★ **No history is not "fed"** (REV-MKR2 3). The share of hunger is of the people
  the last sale measured: who came since is in neither half of it. 6f3a08694 put
  them in the denominator at nought, so an influx watered the share down and a city
  of newcomers alone read as fed. A city with nobody measured has no reading
  (`isHungerMeasured()`), and each reader says what it does without one (below).
- ★ `capitalCeiling` moves as the debt it is struck on: an orphan never claims it, a
  charged-off household leaves without it. It is not carried when the rule is off
  (every cell's is infinite). `meansIncome` goes to the heirs with the holdings.
- ★ **A measure of some is not a word about all** (REV-MKR2 at 648d7d38c, 1): ten fed
  couples and a thousand newcomers read measured at hunger 0, and the words said
  everybody. `getUnmeasuredPeople()` is who is here, buys their own food and was not
  at the sale (the prison feeds its own), and every word says it is of the people
  measured and how many are not (`CityNeeds.unmeasured()`, shown from half a person).
  A growing city has some every month; its share was always of the rest.
- ★ **The slot keeps its meaning** (REV-MKR2 at 648d7d38c, 2; the orchestrator's call: no
  floor bump). `totalPeople`, the third from last of the row array and the last of the
  cells', is everybody here at the strike, as a save of format 67 always held it, struck
  by main's own line. The people measured are a value of their own,
  `DataSave.hungerMeasured`, null on a save from before it. Such a save reads as it read
  itself: measured on everybody it counted in a city that has made a sale (a cell with
  a basket asked for), on nobody in one that has made none. One month later it is struck.
- Nothing is made and nothing lost by the carry, and it touches no money: the money
  audit is untouched. One new saved value, no format change.
- Looked at and left: `strikeHousingBudgets` reads the cell's last figures for
  what a household can pay. It is HO1's; nothing of it was seen to part the twins.

**What each reader does without a reading** (a founding month; a city whose people
all came since the sale):

| Reader | Without a reading |
|---|---|
| `getHungerRate()`, `getHungerPricedOut()`, `getHungerShortOfStock()` | 0, as a figure for the model |
| `Health` (by `Game`), `CausesOfDeath` | no sickness and no death from it: nobody is sick of a hunger nobody measured |
| `CityNeeds.food()` | level 0, not listed, "nobody measured yet"; measured in part, "everybody measured fed · 1,000 not measured yet", and the same tail on a share |
| `Pieces.hunger()` (WHO GOES WITHOUT) | "no sale measured yet", "Nobody here was in the city at the last sale."; in part, "nobody measured ate less than a basket" and "Of the people here, 1,000 not measured yet." |
| `PeopleScreen` GOING SHORT | "—" and the same sentence, in the quiet tone; in part, "everybody measured can eat · 1,000 not measured yet" |
| `SummaryScreen` HUNGRY watch | "nobody measured yet"; in part, "nobody measured", the tooltip with the rest |
| `HistorySave` series | nought, as a month before any sale always was |
| `ServicesScreen` "Hunger: none" | left: it is the points hunger adds to the sick rate, truthfully nought |

### B3. Checked

| Harness | Section | On main's lines |
|---|---|---|
| `OutsideCheck` | 4b, 14 assertions: a pool one digit up, one down, 40 seeded towns over a year, a 2^-43 a save holds, a ten-thousandth of a person kept, seven entrants off EI | 4 red: 410 of 440 months made a group from a residue |
| `HouseholdFlowCheck` | 9, 52 assertions: dust (2^-43) into a hungry cell, a real hungry cell joined, the hungry leaving, leavers, a quiet month, meansIncome, capitalCeiling; and REV-MKR2's: hungry widows among fed singles and the reverse (by the flow, asserted: the first fixture's slot was the adults' deaths, and went through the pool), a pool into smaller homes, newcomers outside the share, an influx with no food for it (its words before its first sale, at it and after), a town of newcomers alone | 4 red with the words of everybody; 11 red on main; 11 red on 6f3a08694 (186.2 for 180, 93.1 for 90, .854 for .826, 11.79 for 18, 288 for 280, .333 for .5, two without a reading...) |
| `HungerCheck` | 3, 6 assertions: a founded city's FOOD, WHO GOES WITHOUT, GOING SHORT and sickness without a reading, and the measured share shown | 4 red with `isHungerMeasured()` always true (and 2 of HouseholdFlowCheck's) |
| `SaveFileCheck` | MKR2, 13 assertions: the slot, the value, a reload to the bit, a save without it of a city that has sold, its next month, a founding city's, one of people nobody sold to | red one at a time: not read back 1, the slot reinterpreted 2, old saves measured on nobody 2, on everybody 1 |
| `MaterialsCheck` | 18, 7 assertions: the year, its last one and the holding after a reform | 3 red |
| `DenominationCheck` | the twins, a month, a year, a decade; each line now opens with when it was read | 16 red; on the branch see D |

Each section is red by its own mutation (that mend's lines alone put back).

### B4. The checks, one harness at a time (main 0.9.234 merged in; memory read before each)

| Harness | Result |
|---|---|
| MarketClearCheck | 108 OK |
| OutsideCheck | 125 OK |
| HouseholdFlowCheck | 182 OK |
| HouseholdCheck, HouseholdMemoryCheck, HouseholdStageCheck | 307, 40, 92 OK |
| GroceryCheck, RestaurantsCheck, OwnerCheck | 57, 41, 148 OK |
| HungerCheck, HealthCheck, CausesOfDeathCheck, DeathCareFirstCheck | 112, 262, 219, 82 OK |
| ReadPathCheck, AlertsCheck, GapOrderCheck | 92, 251, 34 OK (AlertsCheck causes FOOD by the measured people too) |
| SaveFileCheck, ReloadCheck | 1,661, 134 OK (a save and a reload equal to the bit) |
| MaterialsCheck | 234 OK |
| DenominationCheck | 1,139 OK, 8 red: the decade (D); the year and the month after the reform are green |
| BuildingStackCheck, FittingCheck, CardCheck, CreditCheck, EquityCheck, RefineryCheck | green |
| BuildMenuCheck | prints 4 failed, exits 0: BMD1's (queued), main's |
| RoadCheck (2 red), CarCheck (1), InvestCheck (1) | main's exact lines in `gate.txt` |

`./batch-check.sh --fast`: compile, maps, Stale, tree green.

## D. DenominationCheck

### D1. Its labels (REV-MKR2 4)

The month, the year and the decade printed the same labels, and `KnownReds`
matches a line's text without its section, so a decade's approval passed a month's
or a year's red. Each line now opens with when it was read: `a month on, ...`, `a
year on, ...`, `a decade on, ...`, `with its second year turned, ...`, over ten
readings. None contains an old label.

- The ship file approves the eight exact lines shown red, all `a decade on`.
- **DK1's nine rows** (`docs/notes/known-reds.txt`) and `gate.txt`'s eighteen
  lines are in the old labels, so they match nothing any more: the approvals are
  dead, and a fresh month, year or decade red of any other line is NEW. The nine go
  out by the orchestrator's records push after the ship; what DK1 would still have to
  show is a `a ... on` line of its own.
- What DK1 was filed on (a full share desk's room, main's path at HN1) was not
  seen on the branch: the twins' bank is equal to 1.5e-16 at the month they part.

### D2. The decade's red (REV-MKR2 5)

The month and the year are green. The twins are equal to about 1e-14 for fifteen
months after the reform and **part at the sixteenth (month 137)**, in
`HousingMarket.match()`'s clearing of the F homes of recipe 163 (the 14th clearing
of the month; `HousingChoice.allocate()`). Both were traced call by call and
compared by key with the money normalised (Probe5, an instrumented copy):

| What went in | Plain | Reformed (money times 100) |
|---|---|---|
| 212 demands' counts | | at most 1.4e-12 apart (11.21589625450006 / 11.215896254498652) |
| their budgets | | 3.0e-14 apart |
| the 3 offers' rents, counts | | 4.4e-16 apart; equal |
| every score | | 1.3e-14 apart |
| every household's ranking of the offers | | the same, all of them |
| budget of COUPLE_BABY:PROFESSIONAL#incoming | `0x1.498ac9046ed03p-1` | `0x1.a5d05d765066dp-8` |
| ...COUPLE_CHILD: the same | `0x1.498ac9046ed04p-1` | `0x1.a5d05d765066dp-8` |
| ...COUPLE_TEEN: the same | `0x1.498ac9046ed04p-1` | `0x1.a5d05d765066dp-8` |

**The first thing that differs is a signature.** `DemandSignature` holds the budget
to the bit: one budget, 0.64363697222816..., reached by three sums, is two budgets a
last digit apart in the plain twin and one in the reformed, so the plain twin has
174 groups and the reformed 173 (COUPLE_BABY apart from COUPLE_CHILD and COUPLE_TEEN
against the three together, and two more such pairs the same clearing). A group is
served in the order of its first member's `rotatedKey`:

| | Plain | Reformed |
|---|---|---|
| COUPLE_BABY:PROFESSIONAL#incoming | 95th of 174 | 95th of 173 |
| COUPLE_CHILD:SKILLED:YOUNG | 106th | 106th |
| COUPLE_CHILD and COUPLE_TEEN:PROFESSIONAL#incoming | **136th** | **95th**, with COUPLE_BABY |

F homes run out between them. **Allocated:** 360 homes in both; the plain twin's go
0.71727 to COUPLE_CHILD:SKILLED:YOUNG and none to the two professionals; the
reformed's 0.60451 and 0.00806 + 0.10469. The same 0.11276 in the next clearing (P180,
from SHARED_ADULTS:SKILLED:YOUNG). The families doubled up that month are 678.7432
against 678.7775. It is a tie in the sense that a served order nobody chose decides
it; it is not a tie of scores, and the first account here (ranking by `score()` in
doubles; 193.5 against 150.7 at equal totals, on 6f3a08694's path) was wrong in both.

**The eight red lines** (and no others):

- `a decade on, output is the same FAIL  6.4571796609 != 6.4571809983  (2.07e-07 apart)`
- `a decade on, and so is its year's FAIL  112.4654371142 != 112.4654584837  (1.90e-07 apart)`
- `a decade on, rent is the same FAIL  0.0001778851 != 0.0001778852  (2.13e-07 apart)`
- `a decade on, the price level is the same FAIL  1.7572640220 != 1.7572644104  (2.21e-07 apart)`
- `a decade on, the currency is the same FAIL  0.0116623172 != 0.0116623196  (2.08e-07 apart)`
- `a decade on, the treasury is the same FAIL  723.8481518804 != 723.8481902070  (5.29e-08 apart)`
- `a decade on, the shops' till is the same FAIL  0.0125726250 != 0.0125729796  (2.82e-05 apart)`
- `a decade on, the bank is the same FAIL  146.7139451045 != 146.7139696581  (1.67e-07 apart)`

**Are all eight this fault?** Counterfactual: the same tree with the two signatures'
budgets rounded to a billionth of the clearing's widest (a figure no unit moves),
nothing else. DenominationCheck then: 1,150 OK, 1 red. Seven of the eight are this
fault. The eighth, **the shops' till, is this fault here and something else under
it**: in the counterfactual a decade's till is emptied to 7.9e-08 and reads 8.9e-09
apart, 7e-16 of money left of takings in the millions, against a band relative to
itself. That is the check's band, not the model's; HCT1's row carries it (the band
should be against the month's takings). None is DK1's.

The mend is HousingChoice's, not built here: the queue row HCT1.

## C. Owed

- Ensemble on the box against `docs/ensemble/0.9.228.md` (the newest 0.9.*), by
  M1 and F1 (label `MKR2`), on the orchestrator's mail.
- `tools/pick.sh` says ALL (HouseholdBalance has 55 readers), so a dry run is
  owed. The diff moves Markets' draws and the households' census: a money review
  was asked for by intent (REV-MKR2).

### What HO1 must keep when it merges (REV-MKR2 6)

`stocks(named)` now lays the memories in its middle, before `bondStockIds = order;
return stocks;`, so a block after that (HO1's home stocks) is the last one and
`HomeSlots.plain` covers them. 6f3a08694 had them last, and `carryTheFlows()` would
have unboxed a null on a home-owner's life event. `git merge-tree` of the two
branches (e64d516fd) conflicts in HouseholdBalance at the helpers after `stocks()`
(keep both), around the poolTax/left loop of `followThePeople()` and at two places
of `carryTheFlows()`, and in the generated maps. HO1 keeps:

1. `if (named != null) memories(stocks);` before its home block (it merges so by
   itself).
2. In `carryTheFlows()`: the `double[][] meals` array; `carryMeal(...)` in the
   branch that goes to a cell (`m.to >= 0`), with room `m.in * cells[m.to].headcount()`;
   `addMeal(...)` before `b[i] = now`, beside its own `s < plain` loops.
3. `poolMeals(fresh, before, cashRoute)` after `left[0] -= poolTax;` and the pool, and
   before `securityRoute.move`.
4. `SecurityRoute.claimed`, which `poolMeals()` reads.

`HouseholdFlowCheck` section 9 is red if any of them is lost.

## E. OX2 inside

Merged at 24ef7e83a (751700fd1 and records). Its four source files (`FamilyModel`,
`DeathRecordCheck`, `FundLedger`, `FundLedgerCheck`) are touched by nothing of MKR2's, so
the merge conflicted in the generated docs alone, regenerated here. Its changelog is the
second half of this batch's block; it had no queued or known-reds rows left (FAR1 and KT4
are FAR1's batch). Its two `DeathRecordCheck` approvals and DK1's nine dead ones go out of
`known-reds.txt` by the orchestrator's records push after the ship. They meet in the
census: OX2 moves who is in which household, PH1 what each brings there. One ensemble and
one ALL dry run judge both; a fail takes them apart again.

@@OX2RUN@@

## For the manual

Not this batch's; for the next edition. GOING SHORT on the People screen is the share
of the people the last month's sale measured: a household that came since is in
neither half of it, and a city nobody has shopped in yet shows "—" there, "no sale
measured yet" on WHO GOES WITHOUT, and no FOOD row. Where some came since, the words are
of "the people measured" and end in how many are not. A reform of the currency changes
what the mills' planners remember with everything else.
