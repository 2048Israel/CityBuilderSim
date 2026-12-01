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

### D2. The decade's red (REV-MKR2 5; the path as reviewed, 2dbc7da97, without OX2)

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

### D3. The decade on OX2's path

OX2 moves who is in which household, so the decade parts elsewhere. Played month by
month (Probe2) and clearing by clearing (Probe5b on instrumented copies, the money
normalised):

| Tree | The twins hold to | Decade lines red |
|---|---|---|
| OX2 merged (243ec7f86) | 4.4e-02 on output, and the people are apart | 8: the people, output, its year, rent, price level, currency, treasury, bank (the till green) |
| ...with D2's signature counterfactual | 1.3e-02 | the same 8 |
| ...and the door halves' and the groups' residues left out of the two emergency passes | 1e-11 to month +20, then an orphan cell (E2) | not run to the decade |
| ...and E2's mend | 1e-11 to +41, 9e-09 at +42, 1e-04 at +57 | 7, at most 1.1e-06 |
| **the branch: E2's mend, no counterfactual, on 0.9.237** | | **7**, at most 2.2e-06: the people are equal |
| **...on 0.9.239 (UX4, PL1)** | | **7**, at most 6.6e-07 |

**What parts them:**

- D2's: a budget to the bit in `DemandSignature`.
- `HousingMarket.emergencyDoubling()` offers a vacant door's halves wherever `n > 0`, where
  its neighbours ask for more than `packingRounding`: 1.4e-14 of a door, with a rent,
  turns `allocate()`'s `freeOffers` off, and the same guests are grouped by budget, 73
  groups against 46 (+14, 25 of a family's homes). Its twin had no such door.
- `emergencySharing()` the same on its groups: `groups > 0` of a residue, 5 demands
  against 6 (+14).
- At +57, 78 guests against 79 in the doubling; a second pass then runs on 1 demand and 16
  offers in one twin and 99 and 32 in the other.
- E2's: an orphan cell of 2^-47 households (+21).

The first four are one class, the housing clearing's served order following a rounding:
HCT1's row carries all of them. E2 is PH1's and is mended here. None is OX2's, PL1's or
DK1's.

**The seven lines on 0.9.239** (the people, the till and the debt are green; the band is
1e-09): output 9.5320257077 != 9.5320287203 (3.16e-07), its year's 4.15e-08, rent 1.16e-08,
the price level 6.57e-07, the currency 3.96e-07, the treasury 1.61e-09, the bank 7.27e-08.
The treasury is red by a hair and may come and go with the path; its row stands while HCT1
is open.

The mend is HousingChoice's, not built here: the queue row HCT1.

## C. Owed

- Nothing of the checks: the ensemble is run (E5) and the ALL dry run is green (E8). The money review asked for
  by intent is REV-MKR2; the orchestrator read E2's and E4's code itself (11-30).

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

### E2. The orphan section's residue (PH1, found through OX2)

With the arrivals' children placed, the builder takes every child of a band in many
months; `rebuild()` section 5 read what the subtractions leave (2^-47, 7e-15 to 3e-14 of a
household) as an orphan. At +21 of the decade the plain twin's ORPHAN:BABY had 7.1e-15
households; 7.3e-05 of the month's income paid to it was 1.02e10 a household, and the
month after, half a real household (0.376) was means tested on a twelfth of it: **8.5e8 of
means income, so no food voucher for years**. Its twin had exactly nobody. That is PH1's
fault on another pool. Mended where it arises: section 5 leaves a band out of the orphans
at or under `packingRounding(the band)`, the rounding the packing already uses. A few
orphans are still orphans.

- `DeathRecordCheck` 5b, new: 60 seeded towns, 24 months of arrivals and leavers (1,440
  months): 409 bands placed whole, 3,911 with orphans (the fewest 1.2e-04 of a child,
  kept), **0 of rounding**. Red by mutation on the old line: 190 placed whole, **219 of
  rounding**.
- Not mended here, and main's: a cell's investment income is struck per household of its
  holdings' month and the means test reads it on the next month's households
  (`c.meansIncome += (investmentIncome - meansIncome) / 12`, after the census). At ordinary
  sizes it is a small lag. Left as it is, so nobody's means test moves with a batch that
  is about residues.

### E3. The checks on the merged tree

Before E2's mend, 38 harnesses on 0.9.237 with OX2: green, but DenominationCheck (8,
above), and FundCheck (1, "a limit posts at its limit") and HousingDoorCheck (1, the
fixture's refused order), both known.

After it, on 0.9.237: DeathRecord 70 OK, Denomination 1,177 OK and 7 red, Outside 125,
HouseholdFlow 182, Household 307, HouseholdMemory 40, HouseholdStage 92, Health 262,
Hunger 112, CausesOfDeath 219, DeathCareFirst 82, ArrivalMix 86, Population 251,
Housing 68, Reload 134, SaveFile 1,661, FundLedger 192, Grocery 57 OK, HousingChoice and
HousingMarket clean, Fund (its known line).

On 0.9.239 (main db8e5f5d5: UX4, PL1), 15 harnesses: Denomination 1,177 OK and the 7,
HouseholdFlow 183, Hunger 113, NeedsBar 151, Alerts 253, GapOrder 34, MarketClear 108,
Materials 236, Outside 125, DeathRecord 70, ReadPath 92, SaveFile 1,664, Reload 134,
Housing 68, StaffingDraw 165 OK: exit 3, the decade's rows alone.

### E4. Main's UX4 sidebar (0.9.238)

`CityNeeds.figure()` said "all fed" of FOOD wherever its value was under .005, a founding
city's circle too. It shows a dash for a city nobody has shopped in and "measured fed"
where some came since the sale (REV-MKR2's rule on every reader). HungerCheck and
HouseholdFlowCheck assert both; `NeedsBarCheck` is green.

### E5. The ensemble (2026-12-01, 80 runs on the gate box, docs/ensemble/MKR2.md, against docs/ensemble/0.9.239.md)

Model ab921334d: main 0.9.239 (PL1), MKR2 and OX2. **Hard criteria 10/10: M1 0 failed months
in all five policies, F1 0 runs with a finding.** 21 of 25 criteria pass. A2 (a spell over
10%) and R2 (HIGH's unemployment) fail as in the baseline; the rest changed:

- A1 (inflation m240-end in band): 11 of 16 seeds in, 12 asked; 2.88% [2.34 to 3.52] against
  2.89% [2.14 to 3.44], the medians equal.
- A3 (deflation from m240, under 12 months): the longest spell of the 16 seeds 13 against 9, 0
  at the median in both; final over peak population 97.43% against 98.84%.
- H2 is vacuous (ZERO_HOT's burst is not there to stop; the numbers alone would pass).

Final population, median, against the baseline's: AUTO2 7.28m and 7.57m (T2 passes), ZERO_SLACK
5.08m and 5.75m (its range 4.07m to 6.33m inside 3.40m to 12.86m), ZERO_HOT 14.7k and
16.6k, SHOCK 185k and 198k, HIGH 82.1k and 75.1k. T1 16 of 16 seeds reach 40,000, at m590 (614).
Bank failures over the 16 seeds: AUTO2 32 in 13 runs (42 in 12), ZERO_SLACK 25 (29), SHOCK and
HIGH 20 (27 each), ZERO_HOT 15 (14).

None of the three is hard. A1 is one seed short (11 of 16, 12 asked) with the median unmoved.
A3 is one seed or more at 13 months where under 12 is asked, and it has crossed that line
before: the baseline that 0.9.239 was itself scored against read [0 to 12], a FAIL. **What
moved them is not traced.** Nor is the lower median population (AUTO2 down 3.8%, ZERO_SLACK
11.6%, ZERO_HOT 11.6%, SHOCK 6.9%; HIGH up 9.4%): every one is inside T2's 75% and inside the
baseline's own spread, and 16 seeds do not tell a model effect from a moved path.

### E6. The dry run's seven reds (27aa4a08a, run cbs-gate-MKR2-vQfJuTfC, 33 lines; PL1's gate log has all seven green)

No trace moves: the mends are in seven harnesses, none in the game (`git diff 27aa4a08a -- src/main` is the harness
files alone), so the 80 runs stand. Every mended harness was run on this branch and on main's classes
(db8e5f5d5, scratch): green on both. All were red by mutation, below.

**What moved, for all seven:** OX2. The m61 town of `AshbourneCheck` was played month by month on main,
this branch, the branch without OX2 and the branch without MKR2's own files (four class trees, scratch).
The four are the same to month 3 and part in month 4, where OX2 is in; the trees without OX2
follow main closely (at m61 population 4,877 and 4,878, the bank's equity 567k and 573k, its room 920k and 1,315k).

- **IssueCapCheck (11).** The room is right. `Game.auctionBidders()` strikes it as equity / 8%, less the weighted book, over a
  fifth: 62.5 of it a dollar of equity. Read from the bank's own getters in both trees it is
  the auction's figure (920.4k; 28,084.8k). Main's bank made 980k in m52, then lost 628k and 295k and paid
  456k of dividends, so at m61 it stood at its minimum (equity 567k on a weighted 6,899k); this
  town's has 900k on 5,634k. A different state, all of it in the equity bridge (residual 0). The
  fixture took "the bank's room is a fraction of the sale" from that accident: `shortAsk()` finds the sale the
  town's own bids cannot cover (four times the spare, doubled until it is short on both rules), in
  sections 2 and 6. Red with the cap off and with the cap read in face.
- **EssentialWorksCheck (1).** The order was refused and cut by nothing: 43 stations, `cut=NONE`. Read before the
  pass, 43 close the gap on both towns (margin 62 kW here, 244 on main, the station 267.2 kW against 277.9);
  read after it, the need is 73.4 kW higher in both. The check read it after. It now finds the fewest
  stations that close, before the pass. Red with the pass ordering one station less.
- **PowerPlanCheck (2).** The crossing at `slow - .5` (347.43 here, 348.83 on main) fell after month 347 for a
  quote whose part of a month is over a half. It is put half a month before the last on-time whole month,
  `slowMonth - 1.5`. Red when BuildAdvice marks nothing late.
- **AshbourneMendsCheck (3).** The roads were refused for money (`NEEDS_FUNDING`): three at 3,485k against 3,274k of
  cash; the town's surplus is 455k at 901k a road, so `ceil(2 x 455 / 901) + 1` is three, where main's was two
  (519k, 1,173k a road). It builds the fewest that cost over twice the surplus at their own quote (two at 2,176k). The label
  prints the count, the price, the cash and the result. Red with the rollover reading the budget's year.
- **BuybackCheck (1).** Not price rounding: BK2 takes each seller's OWN discount with the face it sells
  (`Debt.retirePart()`), and the holders' discounts a unit of face differ: -0.0058 to 0.0093 here (the bank's is a
  premium, carried signed since BPM1), 0.0092 to 0.0102 on main, so a pool scaled by k was off by .0131 and within .01
  only there. The check strikes each holder's own, at 1e-6 (was .01). Red when the world's discount
  stays on the piece.
- **BondPremiumCheck (1).** The band was 0 on (face - discount) - price, which is the rounding of the
  lines' sum: it booked -1.78e-15k (one ulp of the 9.203k) on one line. The band is (lines + 2) ulps of the money: 5.3e-15k here, where a cent is 1e-5k.
  Red with a booked loss of the premium and with 1e-12.
- **ForeignChoiceCheck (1).** Its figures were 1,629 owed and 1,630 on site, `> 1` of which is 1: at least one point less
  half a point of rounding (`A_POINT`, `HALF_TICK`). Red with the terms read off the site.

### E7. AP10 inside (2026-12-01)

AP10 (batch/AP10 at cf212ca92, REV-AP10 SHIP) rides in this batch: merged after main f29334077, the generated docs alone
in conflict; Game.java merged by itself. Its notes are `docs/queue/AP10-notes.md`; its ship block is in this batch's (the
AP12 row queued), so its ship file is not here. It moves no figure (its notes, section 3), so E5's ensemble stands. On the
merged tree `--fast` is clean and HeldQuotesCheck, which compares the orders this batch's `Markets.quote()` prices, is green
with E6's seven (exit 0). E8's dry run is of this tree on main 0.9.241.

### E8. Main 0.9.241 (bundle B) and the ALL dry run (2026-12-01)

Merged main 7596317ad: `HouseholdBalance.reset()` went with main's (a founding is a new game now, NGR1), so this batch's
`measuredPeople = 0` line in it went too; AllChecks keeps main's two and HeldQuotesCheck. NewGameCheck (19 and all), MapHooksCheck,
HeldQuotesCheck and E6's seven exit 0 on the laptop; no field of this batch is a kept field of a screen. The ALL dry run of 23f005ca4 on the
gate box, run `/home/jerus/cbs/runs/cbs-gate-MKR2-wf4Y0M15`: gate exit 0, 283 harnesses, 16 red on known lines alone, 0 unnamed, 3 timing
lines soft. The dry run of 27aa4a08a's 33 lines are all green.

DenominationCheck's decade: six of the seven HCT1 rows red on the box (1.1e-9 to 4.2e-8), "the treasury" green there
(3e-10, 1e-9 allowed) and red on the laptop (1.6e-9), where all seven are, 6.6e-7 at most: the row stays. The two machines' decade is
not one city (output 9.53247 on the box, 9.53203 on the laptop): the served order HCT1 is for follows a last digit, and
whose last digit it is was not traced.

## For the manual

Not this batch's; for the next edition. GOING SHORT on the People screen is the share
of the people the last month's sale measured: a household that came since is in
neither half of it, and a city nobody has shopped in yet shows "—" there, "no sale
measured yet" on WHO GOES WITHOUT, and no FOOD row. Where some came since, the words are
of "the people measured" and end in how many are not. A reform of the currency changes
what the mills' planners remember with everything else.
