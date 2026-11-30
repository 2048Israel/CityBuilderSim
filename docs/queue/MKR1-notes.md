# MKR1 — Markets' clearing takes the whole bid when covered: notes

Built by Claude (MKR1, headless, started by the orchestrator) on batch/MKR1, cut
from origin/main d25256ea6 (0.9.226, ASH2). The brief is MKR1's row in
`QUEUE.md`; the finding is R1g's second dry run
(`docs/queue/R1g-notes.md`, "The second dry run", cbs-gate-R1g-PcIeOrFf).

## 1. What was found

`Markets.clear()` gave each buyer its share of the month's local fill as
`x * fill / bid`, at four lines: the sector's take from the makers (364), the
city's take (384), the sector's import line (401: `got`, the shortfall
`bids[j] - got` booked as a WORLD trade, the row's `imported`) and the city's
(410). When the offers cover the bids, `fill == bid` and the share should be
`x`; in doubles `x * bid / bid` rounds a step either way in about one bid in
twelve (measured on 100,000 random bids in each of four ranges from 1e-3 to
1e9: 3.9-4.5% low, 4.0-4.6% high). A step low was bought from the world; a step
high was taken from the makers past the bid. RefineryCheck's 600-house town met
the low case at m18 on R1g's path: 9.09e-13 barrels (2^-40, the ulp of a bid
between 4,096 and 8,192 barrels) imported against "imported == 0".

## 2. What changed

- `Markets.share()`: a buyer's whole bid when `fill >= bid`, its pro rata share
  otherwise. ★ The takes and the import lines both: mending only the imports
  would have left a step low neither taken nor imported.
- `Markets.handOver()` (REV-MKR1 1): each seller gives its pro rata piece, the
  one with most on offer what is still to give, so the pieces add up to the take.
  A short fill caps each at what it has left and the sliver that leaves is the
  world's. The import line books the bid less the take, and that sliver.
- ★ **Where the offers cover the bids the give is not capped**, so nothing is left
  to import; a seller sold to the last can then give a rounding more than it had,
  as on main (its shed stops at 0). The order was to cap the last give at what
  the seller has left and import the sliver. Measured on offers sized to the bids
  with several sellers and buyers (397,179 random clearings, scratch), that
  imports where main does not, which is the row's own fault:

  | | imports though covered | sellers past their offer (worst) | receipts off the bid (worst) |
  |---|---|---|---|
  | main's lines | 45,673 | 151,772 (6.7e-16) | 5.9e-16 |
  | capped, the sliver imported | 134,811 (116,840 where main has none, 15,307 of them covered on exact sums) | 22,452 (2.2e-16) | 4.4e-16 |
  | **as built** | **0** | 147,454 (6.7e-16) | 3.5e-16 |

  Covered with room (400,000): main 46,008 imports, as built 0, nobody past its
  offer. Short (400,000): sellers past their offer, main 183,194, as built 20,628.
  The trades are as many as main's. The capped form is a one-word change.

### The exact form, built, measured and withdrawn

REV-MKR1's second look asked for sellers, buyers and sheds closed to the bit.
It was built (ce8684bcb: `Markets.less()`, `allocate()`, TwoSum and decimals, and
`Sector.stockRest`, a saved field), measured (exact over 120,000 chained clearings;
its two-double first version, 96cf50c41, lost 1e-32 in 15,187 of 480,000) and
withdrawn on the orchestrator's word: 342 model lines and a saved field in every
sector for a step of 2^-40, while the sums downstream of a trade are doubles as
before. Nothing of it is left: no saved field, no format question, and Sector,
SectorState and SaveFileCheck are as at the branch's base.

### RefineryCheck's dodge, taken out

★ BA1 (`RefineryCheck.java:992-994`) held 1900's causes of death off in section 14
only so the town's m18 crude bid would not land on such a value. Without the hold
RefineryCheck is green whole, so the hold went and a comment says why; the
reviewer agreed. Its row in `docs/notes/known-reds.txt` that names MKR1 is not
refiled by the ship file, so the merge drops it; every other row is left alone.

### Not mended here: the draw's split (queued, MKR2)

`Markets.draw()` splits a draw by `local * stock / held` a maker, the same family,
and nothing books the step. `quote()` predicts the draw, so it is a review of its
own. MKR2 takes `handOver()`.

## 3. The money

Each local trade's value is booked by its seller and its buyer, an import's by
the buyer or the city. Each piece moves by under a few digits of the bid, and a
covered buyer's import line, which could book a step, books nothing: over a month
the city buys a few steps less from the world. One `Trade` is booked by both
sides, so a sale is a purchase by construction; MarketClearCheck section 7 asserts
that each ledger moved by the trades' values in every clearing, and the game's
money audit (LongPlaytest, the ensemble's M1) the rest.

Review line: the pick printed "not needed" (its rule reads file names); by its
intent it is **needed - money (Markets' clearing: the trades' quantities, their
values and the import bookings)**. No save is touched.

## 4. MarketClearCheck (new, in AllChecks after GroundInputCheck)

Seven sections, 73 assertions, real clearings of a founded city's coal market with
the harness's own city trader. Imports are judged to the bit; a buyer's units to
the bit where one seller gives them, and as the model sums them where several do;
the books to 1e-12 (the second look's exact stock check went with the exact form).

| section | on main's lines (d25256ea6): red |
|---|---|
| 1. the city's whole bid alone, and a family of 8 | 5 |
| 2. a sector's whole bid beside the city | 3 |
| 3. the lone seller offering twice the bid | 2 |
| 4. the mine and the city's release, covered, both orders | 2 |
| 5. two offers that are the bid (REV-MKR1's 1/2 + 2^-53 and 1/2 - 2^-53), and offers sized to the bids | 0 |
| 6. the short fill: two buyers, then two sellers, pro rata | 2 |
| 7. the books of every clearing above | 1 |

Section 5 is green on main by its premise (main delivers both offers), and holds
what main had; its seeded part holds a covered buyer to no import whatever the
pieces round to (a capped hand-over leaves a sliver in 4,140 of its 10,000
clearings, which is its fixture). On 08789acd2 (the share alone) 9 are red, in 1,
2, 3, 4, 6 and 7. PH1's residue (`Unemployment.reconcile`): these clearings do not
run the month, so it was not met.

## 5. Checks

- `./batch-check.sh --fast`: green (compile, maps, Stale 0 firm).
- `MarketClearCheck` 73 OK, `RefineryCheck` without BA1's hold 45 OK, and
  `CopperBufferCheck` 22, `UndemandedFeedCheck` 44, `GdpCheck` 203, 0 FAIL in any.
  The rest of the suite is the dry run's. Sector, SectorState and SaveFileCheck
  carry no diff against the base, so SaveFileCheck was not run again.
- `sh tools/pick.sh origin/main HEAD`: ALL (272 harnesses).
- **Timing against main: not moved.** A month's whole clearing of a founded town
  with a Cement Plant and the mine's shed filled, 8 rounds of 4,000 months after
  warm-up, main's Markets and this one in turn three times on this laptop under
  other builders' load: best round 923, 813, 856 microseconds on main and 852, 993,
  777 here, the spread of either wider than the gap. The timing harnesses proper
  run nightly.
- Memory: the rule (a reading before every JVM, none above 85%) was broken in the
  exact form's rounds: about six short scratch fuzz runs and two `--fast` without a
  fresh reading, one MarketClearCheck beside its reading (84.5), a mutation run
  (four javac, three short java) at 87.6%, and about a dozen `tools.Where` look-ups.
  Nothing was seen to fail from it. For this form every check, fuzz, compile and
  timing run started behind a gate that waits for 85% or starts nothing (one
  reading a batch-check, which starts several JVMs in turn) but for one `tools.Where`
  look-up; it held twice, at 85.5% and 89.9%.

## 6. The review, the merge and the ensemble

- **REV-MKR1: SHIP on 89dc9e5f5**, "at main's level, the uncapped covered give
  included". Merged since: 0.9.226's records (7b30673a2) and 0.9.227, BPM1
  (c0b10ccb4); only generated docs conflicted. On c0b10ccb4 `--fast`,
  MarketClearCheck (73 OK) and RefineryCheck (45 OK) are green.
- **The ensemble on c0b10ccb4 against `docs/ensemble/0.9.227.md`: PASS** (the gate
  box, 80 of 80 runs, none short; hard 10/10, criteria 24/26). M1 is 0 in every
  policy, pairing 64/64. Its baseline is `docs/ensemble/MKR1.md`.
  - F1, runs with a finding, this reading / 0.9.227: AUTO2 0 / 1, ZERO_SLACK 0 / 1,
    ZERO_HOT 2 / 2, SHOCK 0 / 1, HIGH 0 / 1; no other finding. It is all WM1's line,
    "the window lent beyond eligible collateral after haircuts".
  - ★ Named: **ZERO_HOT seed 15, m82**, the baseline's own seed and month (a peg
    break: fx 1.000 to 1.699), and **ZERO_HOT seed 3, first at m204** (then 205, 207, 213, 214 and 218-222), the
    baseline's seed, first at m213 there. Seed 3's city floats (fx 1.416 to 1.453
    in m204), as in BPM1's trace of m213, the foreign debt revalued after the last
    settle. Not replayed here: seed and month are the CSVs', the cause is BPM1's.
    AUTO2 seed 4's m286, four of BPM1's six, is not met on this path.
  - **The diff does not touch the window**: `Markets.java` is its only model file
    (AllChecks' registry line and two harnesses beside it).
  - Changed info verdicts: HIGH R2 FAIL to PASS (0.63%, median at least 0.50%);
    SHOCK K2 PASS to FAIL (inflation m720-840 3.09% for at most 3.00%, baseline
    2.92%; against its twin -0.11%, inside its 1.00%). T2 passes in all five (AUTO2 6,978,388
    for 7,837,372, 89%). Info rows stop nothing.
- **Second reading, 7b30673a2 (0.9.226) against `docs/ensemble/0.9.226.md`: PASS**,
  hard 10/10, criteria 23/26, M1 0; F1 ZERO_HOT 1 (seed 15, m82; baseline 1), the
  rest 0. Info: SHOCK T2 and HIGH T2 FAIL to PASS. SHOCK K2 passes there (2.52%).

## 7. The dry run

On the orchestrator's go (2026-11-29; cbs-gate-MKR1-l3RH1TSs on the gate box, head
1ac609782 on main 4bda8ecc3): **gate exit 0**. The pick is ALL, 273 harnesses, 260
run in 1725 s; `unnamed.txt` is empty and every red is main's known one: CarCheck,
CopperRefiningCheck, DeathRecordCheck, DenominationCheck, FundCheck,
GroundSkipCheck, HoldersCheck, HousingDoorCheck, InvestCheck, LongPlaytest,
OrderDoorCheck, PlanCheck, PriceLevelCheck, RailDrawCheck, RoadCheck,
SectorFlowCheck, UiSteadyCheck. Two of them were not red in BPM1's: LongPlaytest (the
industry farther out than the homes, m2400, CL7) and CopperRefiningCheck (FS8's: no
rod order cut, and seed 1's 46 Rod Mills for at most 1; CL7's: its child playtest).
Green here: MarketClearCheck 73, RefineryCheck, CopperBufferCheck 22,
UndemandedFeedCheck 44, GdpCheck 203, SaveFileCheck, BankCheck 637, CentralBankCheck
482. Three timing assertions were soft and eight path ones observed, as the gate
counts them. The ship file's known-reds row of MKR1's is the one the merge drops.
After it only this file and the ship file change.

## For the manual

Nothing a player reads changes: a market still shares a short local supply
pro rata, and the import line still buys the rest. If the page says how a
market fills orders, it may add that an order the city's makers can cover is
filled whole at home. Not this batch's: `docs/manual.*` is untouched.
