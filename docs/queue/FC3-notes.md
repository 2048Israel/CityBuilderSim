# FC3 - the foreign crews take their share of a contract, not the whole of it: notes

Built 2026-11-30 on `batch/FC3` from 0.9.228 (ddbe3a946). The brief: `docs/queue/FC3.md`; the traces it came from:
`docs/queue/ASH4-notes.md`, section 5.

## 1. What was found

The brief's account holds. Two methods, both in `BuildingsStacks`:

- `handAbroad(payer)` moved the payer's **whole** home contract to the abroad part, while `abroadTermsOf()` hands only the
  points that are not on the pooled foreign book (FC2's claim). On a site mostly claimed, the crews abroad earned the whole
  contract with a few per cent of the points, and the home crews drew the rest's material with nothing to earn for it.
- `earnAhead()` (R1g: his premium earned the month his points go in) could take the allowance for the material still to be
  drawn, so a drained contract earned nothing while its material went on.

Reproduced on main's classes, the played city of ForeignChoiceCheck 11 (calm city, sites' month 245, threshold 21 months, 48
Middle Schools, 100,800 points, the pooled book claiming 95,655 = 94.9%, the other 5,145 handed at 400 a month; the contract
71,828.68 with 33,901 units and an allowance of 24,356.03):

| | main (0.9.228) | FC3 |
|---|---|---|
| home contract after the handover | 0.00 | 68,162.43 |
| earned a month | 5,584.35, months 1-12 | 2,132.06 (m13), 1,782.18 (m14) |
| contract value 0 with points owed | from month 13 (the part abroad built) to the end | never |
| material drawn with no revenue | month 14 on, 841.1 units a month | never |
| least month's GDP | **-1,201.83 (month 15)**, negative m15 to m41 | 395 to 710, never negative |
| over the site's life | the sums right | the sums right |

With 7,665 points handed and the sites advanced alone at 4,500 a month the first unpaid draw is month 21. The brief's bound was
14 months; the size of the sites' month decides when the part abroad is built.

`earnAhead()` on the same site, the sites' month 4,500 points of which 4,250 are his at four times the site's own rate (2.8491
against 0.7123), main's method: the ceiling is the whole contract, so the contract is empty at month 6 and from month 7 the site
draws 24,820 units over 17 months with no revenue. With FC3 the ceiling is what is past the allowance (47,440.81 of 71,796.84):
met in month 4, and every month still earns at least the allowance for what it drew.

**How these were run.** The table and the `earnAhead()` figures were read before the harness's `main()` called the new sections: a
probe runner outside the repository (`target/probe`) compiled ForeignChoiceCheck over main's classes, or over the new ones, and ran
its section methods one by one. Head 0badf37f7 was reported with those sections not wired into `main()`, so its "ForeignChoiceCheck
green" was sections 1 to 10 alone, and `--fast` and a gate would have skipped 11 to 17 (REV-FC3's first finding). They are wired now,
and everything below is `ForeignChoiceCheck`'s own `main()`, 596 assertions, with one or both of the two sources laid over the head's
classes:

| laid over the head | red | where |
|---|---|---|
| nothing (the head) | 0 of 596 | |
| main's `handAbroad` (the whole contract, the record's material by the points' share of the site's) | 29 | 11 (5), 12 (2), 13 (3), 14 (3), 15 (4), 16 (6), 18 (6) |
| main's `earnAhead` | 9 | 17 |
| both of main's | 40 | 11 to 18 |
| FC3's `handAbroad` with main's record material alone (the reviewer's second) | 7 | 12 (1, the last bit), 18 (6) |

Section 11 on main's two methods: contract empty from month 14, 45 months of unpaid draws from month 15 (15,339 units), 26 negative
months, the least -1,123.76 (the table's figures are the probe's site, 5,145 points handed; the harness's hands 5,292). Section 17:
17 months, 24,820 units from month 7, the contract empty from month 6. Early returns leave 463 of the 596 made in the mutants that
move the whole contract.

## 2. What changed

- `BuildingsStacks.handAbroad(payer, points)` moves the share `f` of value, units, allowance and points alike and leaves the rest
  in the home contract, merging into the payer's abroad contract when it has one, the share recovered averaged by value as
  before. The WHY has the figures. Its caller `BuildingManager.handSiteAbroad()` passes the points handed.
- The record of the handover owes **the units its contract moved** (REV-FC3's second finding): `handAbroad()` returns them, and
  `handSiteAbroad()` keeps them as the record's material; `abroadTermsOf()` quotes the same figure (`handedUnits()`). Before, on main
  and in the first head, the record took `materialsOwed x points / owedAll`, the points' share of the site's. One payer's contract
  draws the site's units at the site's own rate, so the two agree; on a site two payers share, the yard's deliveries make one payer's
  units a point another's (an order takes from the yard), and they part. On section 18's site: the city's contract 0.1 unit a point,
  the landlords' 1.0; handing the city's 1,512 points moved 151.2 units where the record drew 1,123.2, and handing the landlords'
  3,780 moved 3,780 where it drew 2,808. The physical draws then belong to other payers than the dues, and the escalation is billed on
  the dues. `Life` reads both sides every month now: each part's dues are for the units that part drew, and the contracts' units are
  what the site still draws.
- `BuildingsStacks.getHomeSpare()` (new, in place of `getHomeContractValue()`, which nothing else read): what the home contracts
  hold past the allowance still in them, never more than the site's value. `earnAhead()` and `BuildingManager.earnAtHisPrice()`'s
  ceilings read it.
- `PowerWiresCheck`: its direct call passes the record's points.
- `ForeignChoiceCheck` sections 11 to 18, called from its `main()` (section 4).

No format bump: the two contracts are `Contract`s as before and the saved fields are the same.

### The calls taken

- ★ `f` is the points handed over the payer's **own** points of the site (`homePointsShare(payer) x owedPoints()`): the brief's
  `points / c.points` where the contract's points are kept. Where a contract's points are short, as in a city saved by main in the
  middle of a handover, `points / c.points` could pass one; the own-points form cannot. All of a payer's points (to 1e-9 of them)
  moves the whole contract, as on main.
- ★ The allowance is a **floor** under `earnAhead()`: a dear premium's bill past it stands, R1g's rule that what the contracts
  cannot hold is not earned, now at a lower ceiling. The alternative, letting the allowance be spent and billing the material,
  moves the whole bill to the last month and is the fault the brief names.
- ★ A save made in the middle of a handover on main reads as it was saved (no conversion code): that one site keeps main's timing
  to its end, its totals right to the cent (section 16, `loaded-before`, whose least GDP is the same -1,123.76). The next handover
  in it is FC3's.

## 3. What must hold, and where it is held

| the list | where |
|---|---|
| the recognised total over a site's life, to the cent, both books | every section's `holds` |
| material drawn = material owed | every section's `holds` |
| the money audit exact | `month()` is audited, every played month |
| the year's construction output and GDP add up | `Life.played()`: the accounts' construction is the builders' work of the month before, GDP the sum of its sides, the year the sum of its months |
| a second handover | 12 (by the city's card, an order placed between) |
| a cancel; a demolition | 13 (and 12: refused while a record stands) |
| completion by either crew | 11 and 12 (home last), 14 (abroad last) |
| a site whose payer fails | 15 (the landlords default and bills are written off in the middle) |
| two payers of unequal material | 18 |
| a load in the middle | 16 (to the bit, played on to the end), and 16's main-shaped save |
| a save mid-handover from main | 16 `loaded-before`; SaveFileCheck green |

## 4. ForeignChoiceCheck, 11 to 18

11 the claimed site, the home crews last; 12 a second handover; 13 demolished and cancelled; 14 the crews abroad last; 15 a failing
payer; 16 the loads; 17 the premium's allowance; 18 two payers of unequal material on one claimed site, either handing. Each opens with `handShare()`: the payer's home contract keeps `1 - handed/owed` of
value, units, allowance and points, and the moved part is the rest; nothing is made or lost; the share of tax recovered is the same
on both; the record draws the units its contract moved, to the bit. `earnsAsItDraws` is the brief's (b) and (c): no month draws material
with no revenue against it, the contract holds something while points are owed, and each part's dues are for the units it drew. 105 s
for the whole harness, which `main()` runs.

## 5. Checks

On the merge with main's 0.9.229: `./batch-check.sh --fast` exit 0 (compile, maps, stale, tree). Harnesses on the laptop, one at a
time, the head's own `main()`s: ForeignChoiceCheck (596 assertions),
ForeignCrewsCheck, ConstructionControlCheck, ConstructionTrapCheck, PowerWiresCheck, SaveFileCheck, FitoutCheck, GapOrderCheck,
NewUnitCheck, WorldMoneysCheck: green. InvestCheck: main's known red alone (the builders' wages since founding; gate.txt).
TownGridCheck: one red, named here and in the ship file:

- "the month then advances the site by exactly the points the plan gave it" (section 4, contractor off). Section 2's town moves with
  the handovers (from its month 12), so section 4's is another: 39 small sites, and 41 landlord Duplexes of 3,492 points on site in
  the plan, where the landlords order 16 more in that same month (57 at its end), so the Substation gets 1,143.05 points and the plan
  read before it said 1,163.14. The plan is right; the fixture assumes no business orders a site between the reading and the
  advance, and main's town is one where none did (its plan equals the advance to the bit; the contractor-on case passes on mine too).
  A fixture that finds its condition in a played town instead of causing it: HT1-H's class.

`sh tools/pick.sh origin/main HEAD`: ALL 273 harnesses (BuildingManager, 130 readers).

## 6. Negative monthly GDP left

None in the ensemble: no month of any of the 80 runs has GDP under nothing (the CSVs' `gdp_month`, every row), and no run has a
LongPlaytest finding. On ZERO_HOT seed 3 (the run ASH4c read -85.08 at m275 in) every month from 260 to 285 is at least 920. The
ASH4 classes' own run was not replayed: the ensemble's is main's 0.9.236 with FC3. The one left FC3 knows of is the claimed site of a
city saved by main in the middle of a handover (section 2's third call), which ends with that site.

## 7. The ensemble and the dry run

REV-FC3's second look: SHIP (2026-11-30). Merged with main's 0.9.236 (35ca803e0, ASH4-A) and run once on that head, d85f3f734 (the
docs regenerated after are b6c3fed00), on the gate box, behind FAR1's gate and UX8's dry run, 80 of 80 runs: `docs/ensemble/FC3.md`,
its data files named, against `docs/ensemble/0.9.236.md`.

- **Verdict: PASS.** Hard criteria 10 of 10 (M1 0 months in every policy, F1 0 of 16 in every policy); 23 of 26 criteria, H1 retired.
- T2 (final population, at least 75% of the baseline): AUTO2 7.09 m against 6.83 m, ZERO_SLACK 5.38 m against 4.90 m, ZERO_HOT
  15,124 against 15,933, SHOCK 175,006 against 160,302, HIGH 81,414 against 71,072. All pass.
- **A3 (info) moved from PASS to FAIL:** seed 0 has a spell of 12 months of yoy under -10% (to m2367) where the threshold is under 12;
  the baseline's longest was 3 in this version and 11 on 0.9.227, so it is a knife edge on one seed of 16. No code of FC3's reads the
  price level.
- A2 and R2 fail as in the baseline. R2 (HIGH, unemployment over its twin) is 0.44% against 0.33%, both under the 0.50% asked.
- An earlier start on the laptop (2026-11-30 08:42, the box full) was stopped at 28 minutes, its five first runs unfinished: about ten
  hours at that pace. Nothing of it was used.

## 8. The dry run

`sh tools/gate.sh FC3 --dry-run` at eff84f1a8 (main 0.9.236, the pick ALL 277) on the box: run
`/home/jerus/cbs/runs/cbs-gate-FC3-fF7Qk3E1`, 24.5 min. Exit 1 on three new reds, every other harness green or main's known. Each is a
played city that moved, found by running the harness on the head and on the head with main 0.9.236's `BuildingsStacks` and
`BuildingManager` laid over (both harnesses red on the first and green on the second), and named in the ship file to the queued row
that owns it. No code changed after the run.

- **BondCheck, section 2** (HT1-H). The city is the harness's own, played 24 months. The plan for a loan rate under every bid says what the
  book would have cleared the whole $5,000k at, and the book agrees; on FC3's path that is NaN on both sides (the bids at their ceiling do
  not add to $5,000k; on main's two sources they cleared at 5.54%), and `close()` calls NaN against NaN unequal. Everything else in the
  section holds, at the moved city's figures (the loan 5.21% against 5.19%, a bond of $672.5k against $630.5k).
- **FoodProcessingCheck, the Meat Works on a farm's floor** (FS11). The played town plants its first food works at m166 and 10,708 people
  (m64 and 3,401 on main). The fixture sets the goods at par, the founding's ladder, the fills, the roads and the team hire, and not the
  tariff: power is $79.27 a unit in the m166 town and free in the m64 one. 8 units of it are $634 a month against the $657 the
  plant's month fell ($294.05 to -$363.12); the other terms of the later month (the goods' floors, the running cost, the repairs) were
  read but not split and net to $23. A ship's meat fell by the same $657, so the gap between the two, $403.78, is unchanged.
- **PriceLevelCheck, section 8** (HT1-H, RES3's own record of the same premise, RES3-notes 960). The twins part at m15 (the same-level
  rounding the check allows) and are compared through m14, where `h.capitalTaxWrittenOff` is zero in both. The factor's child writes off
  $90 of capital-tax claims at m109, today's child none, and `Child.prefix` keeps the kind read over the whole 120 months, so N stands
  against R.


## For the manual

A site handed to the foreign crews takes with it only its share of what the payer has paid for: the rest of the contract stays with
the crews at home, who earn it as they build. A month's GDP no longer drops when the foreign crews finish their part of a large site
early.
