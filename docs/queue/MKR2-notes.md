# MKR2 — the draw hands over what it says it took, and a residue is no household (PH1): notes

Built by Claude (MKR2, headless, started by the orchestrator) on batch/MKR2, cut
from origin/main 6a6fedd37 (0.9.229, UX2) and merged at 126953b8a (0.9.230,
UX6). Two briefs, kept apart here and in the commits: MKR2's row of `QUEUE.md`,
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

`Markets.split()`: how a draw falls on the makers (the units each gives and what
the city's makers give in all), off the sheds as they stand with `takenAhead`
gone first. `quote()` and `draw()` both call it, so a quote is the draw. `gives()`
is MKR1's `handOver()` with the draw covered: each maker's pro rata piece, the one
with most on offer the rest, so the pieces add up to the draw. A draw of what the
sheds hold or more takes every shed whole (`stock.clone()`).

Calls:

- ★ A draw past the sheds takes each whole, not `handOver()`'s capped pieces: the
  capped form leaves `h * s / h` in a shed and a sliver to import.
- ★ The covered give is not capped, as in MKR1's `handOver(..., covered, ...)`:
  it is the rest of the draw, under what that maker has by more than a step.
- ★ One `split()` for the quote and the draw rather than the same lines twice:
  MKR2's fault was two copies of one sum that had to agree.
- No save field and no format change. The trace moves in its last digits: an
  ensemble is owed (§C).

### A3. Checked

`MarketClearCheck` section 8, 31 new assertions (104 in all): the lone maker's
two cases (a piece a step low, one a step high), two makers of COPPER in both
orders, a draw past the sheds, `takenAhead`, 2,000 seeded draws of every size,
covered and past; each draw against the quote, the sheds, the sale and the
purchase booked. On main's `Markets` (the mutation): 91 OK, 13 red (lone maker
low 3, high 2, two makers 2, whole sheds 1 and the quote 1, ahead 2, seeded: gave
1,696 of 2,000, quote 1,159 of 2,000).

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
- `HouseholdBalance`: what a household remembers goes with it, as its stocks do
  (`memories()`, carried by `followThePeople()`): the last sale as it lived it
  (people short, people short at full shelves, people fed, struck per household of
  the cell the sale fed), `meansIncome`, and `capitalCeiling`. The hunger count is
  then taken after the census (`countHunger()`), each household at its own outcome.
  The three figures of the sale are a month's working: never saved, cleared at the
  count.
- `SpreadPlanner.redenominate()`, called by `ProcessingSector.redenominateExtras()`.

Calls:

- ★ The threshold sits in reconcile rather than in the census: a cell of any
  positive households is a cell (RES3 keeps fractional owners), so clearing dust
  there would clear people. Nobody is *made* at the source, and the carry makes
  any dust left harmless. 2^-40 of a pool is thousands of times a rounding and
  far under a person in any city.
- ★ The same threshold catches `entrants`, the other door a last digit enters
  off EI by, since the group is compared after it has come.
- ★ A newcomer to the city is counted not hungry until its next sale: it bought
  nothing at this one. Counted at its cell's outcome before. Measured in one city's
  own months (an instrumented copy of the branch): the count under this rule is
  0.95 to 1.015 of the count it replaces, year by year for eight years, 0.979 over
  the founding decade: 2% fewer, no bias the other way.
- ★ A widow's meal is for one (`min(1, headcount / fed)`): a survivor brings its
  whole household's outcome, and counts its own people at it. On main she was
  counted in nobody's meal at all: alone cells had never bought, so 80 hungry people
  of 90 were counted.
- ★ `capitalCeiling` moves as the debt it is struck on: an orphan never claims it, a
  charged-off household leaves without it. It is not carried when the rule is off
  (every cell's is infinite). `meansIncome` goes to the heirs with the holdings.
- Nothing is made and nothing lost by the carry (the stocks' own pooling), and it
  touches no money: the money audit is untouched. No save field, no format change.
- Looked at and left: `strikeHousingBudgets` reads the cell's last figures for
  what a household can pay. It is HO1's; nothing of it was seen to part the twins.

### B3. Checked

| Harness | Section | On main's lines |
|---|---|---|
| `OutsideCheck` | 4b, 14 assertions: a pool one digit up, one down, 40 seeded towns over a year, a 2^-43 a save holds, a ten-thousandth of a person kept, seven entrants off EI | 4 red: 410 of 440 months made a group from a residue |
| `HouseholdFlowCheck` | 9, 19 assertions: dust (2^-43) into a hungry cell, a real hungry cell joined, the hungry leaving, newcomers, leavers, widows, a quiet month, meansIncome, capitalCeiling | 11 red (the dust: 51.5 hungry against 0) |
| `MaterialsCheck` | 18, 7 assertions: the year, its last one and the holding after a reform | 3 red |
| `DenominationCheck` | the twins, a month, a year, a decade | 16 red; on the branch see B4 |

Each section is red by its own mutation (main's lines of that mend alone).

### B4. The checks, one harness at a time (main at 126953b8a merged in; memory read before each)

| Harness | Result |
|---|---|
| MarketClearCheck | 104 OK |
| OutsideCheck | 125 OK |
| HouseholdFlowCheck | 149 OK |
| HouseholdCheck, HouseholdMemoryCheck, HouseholdStageCheck | 307, 40, 92 OK |
| GroceryCheck, HungerCheck | 57, 106 OK |
| SaveFileCheck, ReloadCheck | 1,328, 134 OK (a save and a reload equal to the bit) |
| MaterialsCheck | 234 OK (the reform assertions in) |
| DenominationCheck | 1,173 OK, 8 red: the decade; the year and the month after the reform are green |
| BuildingStackCheck, FittingCheck, CardCheck, CreditCheck, EquityCheck, RefineryCheck | green (CardCheck counts its own way) |
| BuildMenuCheck | prints 4 failed, exits 0: BMD1's (queued), main's |
| RoadCheck (2 red), CarCheck (1), InvestCheck (1) | main's exact lines in `gate.txt` |

`./batch-check.sh --fast`: compile, maps, Stale, tree green.

**DenominationCheck's decade** is red on the branch, as on main (8 lines each). On
the branch the twins are within 1e-13 for fifteen months (the year's section
ends at twelve) and part at month 136, in the families' housing: both cities doubled up
571.7 households, of whom the plain one says 193.5 are students and unemployed and the
reformed one 150.7 (378.2 against 421.0 families). `HousingChoice.allocate()`
ranks offers by `score()` in doubles, where `rent / budget` rounds differently in
another unit, and groups demands by their budget to the bit; the ties (the sharing a
funded emergency settles, RES3) fall as the last digit does. The path is main's own class
of fault (a degenerate tie decided by rounding), the money unit only chooses the
digit; it is RES3's, HO1 is in that file's area, and the mend is queued as HCT1,
not built. The DK1 rows in `known-reds.txt` name the same eight labels: the year's
are no longer red, the decade's are HCT1's now.

## C. Owed

- Ensemble on the box against `docs/ensemble/0.9.228.md` (the newest 0.9.*), by
  M1 and F1 (label `MKR2`).
- `tools/pick.sh` says ALL (HouseholdBalance has 55 readers), so a dry run is
  owed. The pick's review line reads "not needed", but the diff moves Markets'
  draws and the households' census: a money review is asked for by intent.

## For the manual

Nothing of a screen changes. For the next edition: a household new to the city
is not counted hungry until its first month of shopping; a reform of the
currency changes what the mills' planners remember with everything else.
