# LST1 — sale listings in a long city

## Study before the build, 2026-12-17

Main `0bbeb54d5` (0.9.353). I read WRS1 §3(5) and WRS2 through
`2c2eb4185`. The 316,839 rows at 4,731 were **before WRS1**. Its
market cut already deals with that shape. WRS2 combined prices below
the market, changing which households could finance a purchase. That
changed the city and raised its cost. Neither run is today's baseline.

I replayed the KeptCheck fixture in `~/cbs/scratch-LST1/base` on the box.
A scratch Danzik from `probeTodayCity`, wage pinned at the going rate,
`probePlay` to 600 then to 3,230 without screen actions or restarting
the advisor. A scratch observer took the simulation thread's CPU around
each one-month run, then wrote the sales and, every hundred months and
through 1,721–1,735, every row in order. `times`, `sales.gz` and `rows.gz`
are the measurements. The only changes to main were those probes.
The first attempt stopped on the observer reading a leaver's null cell.
The completed run treats that as a seller with no cell.

Each triplet counts asks below / at / above the class quote rounded
down to the price grid. Ages are months listed, weighted when rows
meet. A row can be a tiny fraction of a home.

| Month | Estates | Leavers | Defaults | Traders | Rows | Age median / p90 / max |
|---|---|---|---|---|---:|---|
| 1,300 | 3 / 30 / 0 | 0 / 3 / 0 | 6 / 131 / 0 | 16 / 71 / 208 | 468 | 3 / 286 / 434 |
| 3,200 | 50,670 / 476 / 0 | 1,391 / 14 / 0 | 55,476 / 663 / 0 | 23,404 / 120 / 308 | 132,522 | 111 / 311 / 1,755 |

No spare rows at either point. At 3,200, 130,941 are below the
market. They **can** sell. Intake can also join an existing row up to
`JOIN_STEPS` below its point, and the WRS1 cut can bring rows together.
The quote in WRS2's example rose. Here even a falling quote left long
runs of earlier offers separate. For example the uninsured outbound
seller in recipe 0, H120, had 36 rows at 1,722 and 30 at 1,734.
Its homes at the market's step grew from 277.069 to 305.672.
The following rows stayed separate with the same quantities through
all thirteen observations as that step fell from 866 to 815.

| Homes | Age at 1,722 → 1,734 | Ask step at 1,722 → 1,734 |
|---:|---:|---:|
| 113.1678951581 | 185 → 197 | 826 → 814 |
| 1.642532 | 232 → 244 | 805 → 793 |
| 0.834960 | 233 → 245 | 802 → 790 |
| 0.843055 | 234 → 246 | 798 → 786 |
| 0.851167 | 235 → 247 | 791 → 779 |
| 0.861355 | 236 → 248 | 786 → 774 |

Means over the 100 calls **ending** in each month. Rows at month
end, listings at sale (many sellers at one price share a lot), CPU
ms per call. Market includes intake through markdown.

| End | People | Rows | Listings | Whole | Market | Accrue | List | Buyers | Close | Markdown and rekey |
|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| 1,300 | 16,248 | 748 | 139 | 53.65 | 7.49 | .03 | .11 | 5.09 | .97 | .08 |
| 1,700 | 18,385 | 14,025 | 448 | 56.20 | 12.48 | .19 | .92 | 7.99 | .82 | 1.00 |
| 2,200 | 9,250 | 27,722 | 1,001 | 58.76 | 20.50 | .36 | 1.70 | 15.23 | .56 | 2.04 |
| 2,700 | 18,058 | 56,931 | 1,314 | 96.39 | 43.47 | .92 | 3.85 | 27.61 | 3.07 | 5.14 |
| 3,200 | 16,143 | 113,915 | 3,342 | 191.91 | 121.41 | 2.91 | 15.24 | 74.67 | 6.49 | 14.45 |

The failure is visible at nearly equal population. The whole month
grew 3.58 times and the market accounts for 82% of the rise.
The largest part is the search. `list` already groups sellers by
kind, class and ask. `search` then groups at the same price for buyers,
but `Shopper.weighed` tests every suitable vacant price **per search**
and sorts the passes before keeping at most `MAX_LOTS` per class.
At the other end, every cohort is marked down and a linked map of
seller and price is allocated anew. Bank and loan package reads
also walk this order repeatedly.

## Design proposed before the build

★ Keep every price and its sellers. Index vacant offers by dwelling
class and price once. A class has one score per shopper, so its first
`MAX_LOTS` affordable prices in price and original-index order are
exactly what the present sort keeps. Keep the tests at the finance
boundary, shadows, tenants, the cheapest guarantee, rationing order
and Real Estate's access to **all** listings. Test how many prices
actually reach finance on the existing fixture, without timing a check.

★ Keep ordered individual rows for claims, ages, sales and saves.
Use a compact price lookup, share work at equal asks and class quotes,
and preserve accumulation order, including markdown and loans. Do
not compound months of arrears in one calculation or change the grid.
Keep snapshot order and schema. Compare all default trace files,
monthly trades and rows with the baseline. Stop on a change to a sale.

## Implementation and decisions

The study went to the orchestrator at `9535ea6d0`. The model and
checks through `562ecd0db` implement the exact path. Main is still
`0bbeb54d5`. Its sale path and all three stages of the changes made
the same city in the probe.

* ★ A door holds indices into the original offer array. Sort the
  vacant offers once by price, stably, including the class's shadow
  at its original position among equal prices. The score belongs
  to the door. Take the first `MAX_LOTS` passes, then the original
  global comparator, including the offer index at a tie. Keep the
  original full count of suitable offers. Tenancies take their own
  path as before. Only the offers a shopper reaches need mortgage
  terms. A single work array holds needs, written before each read.
  The requests already retain their tier shares separately.
* ★ After a refusal, stop only when **every** down tier fails outside
  the upper rounding band of `Reach.under`. For one door the charges,
  rates and rules are fixed. At each tier savings required and all
  three income requirements are nondecreasing in price. Inside the
  band the next offer still gets the exact tail test. No ranking,
  lending, availability, closing or distribution rule changed.
* ★ Keep the rows in an array in intake order. A separate hash table
  points into that book, by the same seller, insurance, dwelling
  and exact double ask as before. Resolve collisions by equality on
  all fields. Reuse the buckets at markdown. Only rows of that same
  key meet, in the same order. Unlink sold rows by identity at posting
  and compact before the next ordered read. A sale to Real Estate
  no longer needs to scan every row just to remove
  a few. An earlier version used a linked set for iteration. In the
  dense trial, listing and markdown together fell from 6.95 to 5.27
  ms across 2,000–3,200, even as work outside the market rose from
  42.61 to 51.25 ms. I kept the array and deferred pricing unused
  offers in the final run.
* ★ Build each lot directly, on first sight. In that same pass sum
  homes by title owner and class supply, each in the original order.
  Read the grid step and current quote once per offered lot at the
  cut. Each owner still has its own debt floor. Carry forward the
  opening markdown flow and add to it in row order, writing back
  before any merge. Interest and charges still accrue a month at
  a time to each row. A single ordered pass serves the bank's and
  loan packages' four balances. Invalidate on intake, settlement
  (including partial), rekey, restore and redenomination.
* ★ The table, loan totals and lot references are derived state.
  The snapshot still copies the original ordered rows and validates
  repeated keys before replacing the live book. No field of a save
  changed. No format bump, limit, timeout or dial change.

## Results on the box before review

Same observer and calls as the study. These are the first submission's figures
beside main. Values are CPU ms per month, each pair main → LST1.
The box runs under `~/cbs/scratch-LST1/{base,final}` used the same
earth-2 and world-1 data. `indexed` and `dense` are intermediate trials.

| End | People | Whole | Market | List | Buyers | Markdown and rekey |
|---:|---:|---:|---:|---:|---:|---:|
| 1,300 | 16,248 | 53.65 → 52.90 | 7.49 → 6.43 | .11 → .06 | 5.09 → 4.08 | .08 → .05 |
| 1,700 | 18,385 | 56.20 → 53.57 | 12.48 → 8.94 | .92 → .44 | 7.99 → 5.27 | 1.00 → .44 |
| 2,200 | 9,250 | 58.76 → 56.84 | 20.50 → 17.06 | 1.70 → .80 | 15.23 → 13.05 | 2.04 → 1.00 |
| 2,400 | 9,159 | 52.16 → 50.90 | 19.70 → 16.74 | 1.84 → 1.01 | 13.60 → 12.10 | 2.30 → .99 |
| 2,700 | 18,058 | 96.39 → 79.02 | 43.47 → 28.85 | 3.85 → 2.29 | 27.61 → 17.53 | 5.14 → 1.95 |
| 3,200 | 16,143 | 191.91 → 101.27 | 121.41 → 43.25 | 15.24 → 6.55 | 74.67 → 17.42 | 14.45 → 5.18 |

Between 2,200 and 2,700 population grew **1.95×**, rows 2.05×.
The month grew 1.64× on main and **1.39×** here. Market CPU grew
2.12× on main and **1.69×** here. Over all calls 2,000–3,200 the
whole month fell 98.45 → 66.14 ms and the market 46.64 → 22.57 ms.

The extra age still costs something. Between 2,700 and 3,200
people fell 10.6% and the rows doubled. Buyer search stayed flat
(17.53 → 17.42 ms) but the whole month rose 28%, against 99% on
main. At 3,200 accrual alone went from 2.91 on main to 4.19 here.
These are separate runs with different machine load. At about
16,000 people the long book still costs more than the young one.
An exact book still has linear passes for charges, listing, balances
and markdown and stores the individual rows. Nothing was extrapolated
to a planet-sized city.

### Sales and prices

`cmp` matched both `rows.gz` and `sales.gz` byte for byte, including
all 3,231 monthly observations (months 2–3,232). The latter has a
rolling hash per month of ordered cohort settlements (seller, class,
cell, age, insurance, ask, quantity and gross), counts of rows and
listings, quantity and value closed per seller kind, and every class's
quote, trade quantity, trade value and last price. The probe had
sales in 2,385 months. It sold 21,119.054114 homes in all, including
1,401.751846 in 99 of the last table row's 100 months. Both paths
sold 276.393475 from Real Estate, 161.706728 from estates, 636.975222
from leavers, 252.325031 from defaults, none from spare rows and
74.351391 from traders in those 100 months.

### LongPlaytest

The two **uninstrumented** default LongPlaytests with
`-Dplaytest.trace` passed. All eight CSVs are **byte-identical**
by direct comparison and SHA-256. The monthly file's digest is
`aeb055d111cca6674cab4def1b59f20b76abcaa715130b5adce358caeba6dddb`.
Each trace and its hashes are under the corresponding box run's
`trace/`, the logs under `game/target/checks/`. No trace move, no 80.

| Months 2,000–2,399 | Main | LST1 |
|---|---:|---:|
| CPU ms a month | 93.5 | 76.1 |
| Wall ms a month | 107.6 | 88.0 |
| Yardstick 2, ms | 6.92 | 5.91 |
| Yardsticks a month | 13.51 | 12.88 |
| People at 2,405 | 3,583,081 | 3,583,081 |
| Rows at 2,405 | 368 | 368 |

By `tools/cost.sh` main scales to 12.84 yardsticks at the final
load, a difference of +0.3%. The normal gate city has few unsold
rows here. The gain is in Danzik's long book. The gate itself
measures its merge afresh.

## Checks and review

* The existing seven-price fixture in HomeMarketCheck puts the
  cheapest price last. With only the counter and assertions on main,
  the rich buyer and the one with savings for just the cheapest
  both tested **7 of 7** and both new checks failed. Now they test
  **4 of 7** and **2 of 7**. The same cheapest lots sell out and
  the thin buyer takes the cheapest one. A buyer exactly on the
  savings cutoff fails the point-mass test and still tests the
  next price. HomeRowsCheck reads the opening loan book, then
  checks both insurance sums to the bit against the remaining rows
  after each of three sales. Neither fixture plays another month.
* During the build HomeMarketCheck, HomeRowsCheck and RES5Check
  passed together, then each changed harness passed separately.
  Final `./batch-check.sh --fast` passed and regenerated the maps.
  `--pick` on the box exited 3, no new failures. HomeMarketCheck
  passed 1,726 assertions, HomeRowsCheck 126. The pick was those two,
  HomePowerCheck, HousingViewCheck, MoneyPagesCheck, PackageCheck,
  ParkingCheck, PolicyPreviewCheck, RES5Check, SaveFileCheck,
  TimingCheck and WholesaleFundingCheck. The name TimingCheck also
  selected KeptTimingCheck, whose timing sections skip in soft mode.
* HomePowerCheck's existing month 362 failure matched the gate
  record exactly (704 houses, 0.0508911747 of 1 kW billed, BTL1).
  Additional ReadPathCheck passed. DenominationCheck's seven
  decade-drift failures match main's gate lines exactly, HCT2 in
  the registry, with the cause still unresolved. That pair exited
  3 as well. No exemption added and no check weakened.
* Read-only helpers traced readers, the initial probe error, the
  measurement windows and the check records. No delegated edits.
  The pick is 12 of 327, simulation scope, so the full suite runs
  at the gate. No builder dry run or kept gate directory.

## Round one at `64008744f`

Three P2 findings. Mends in `5d01f3980`. I ran HomeRowsCheck on the
box under `~/cbs/scratch-LST1/review`, changing a single site in
HomeMarket for each run and restoring the clean source each time.
Each mutation exited 4 with only its new assertion failing.

1. ★ Exercise the last slot with real sellers. HomeRowsCheck.shadowTie
   uses the titles Real Estate bought in the money fixture. It lists
   just the sellers, so the search adds Real Estate's zero-supply
   offer at the quote. Three cheaper prices pass. At the fourth the
   household buys half the estate's home ahead of the equal-price
   shadow. It buys the rest after markdown with the quote one step
   lower. Reversing equal indices in the vacant sort lost the real
   purchase at round zero (`tie/`). The first fixture asked for an
   uninsured loan with room provided for insured loans. I used the
   existing 8% savings buyer and checked the tier, quantity and
   closing value in both rounds.
2. HomeRowsCheck.partSale primes both balances and both contract
   totals, with a quarter of each outstanding balance in arrears.
   It sells half of just the older indebted row and reads all four
   totals before any rekey. Both rows remain. Invalidating only on
   exhaustion left the uninsured totals stale (`loan/`).
3. ★ Each posting has a fresh plain Object for identity. A surviving
   row can still tell whether it already counted in that posting.
   It has no path through the token to the posting, its maps, or
   the cleared list's backing array. The check inspects the live
   row before copying it. Storing the posting itself failed that
   check (`token/`). This avoids depending on garbage collection
   or a memory or time threshold.

With all mutations removed, `green/` passed 141 assertions.
HomeRowsCheck also passed on the laptop. `--fast` passed and
regenerated the maps.

### Remaining walks of the rows

★ Skip the first-ask pass in `list` when the index contains only
priced rows. Intake and every rebuild, including restore, flag any
ask that fails the original positive-price test. A removal can leave
the flag set until the next rebuild, costing at most an unnecessary
scan per listing. When set, the same ordered loop strikes asks and
rekeys as before. The flag is derived, with no save change.

The same Danzik probe in `~/cbs/scratch-LST1/review` skipped all
3,213 first-ask walks, saving 70,566,405 row visits. `cmp` found the
compressed row samples and monthly sales records byte-identical to
main. People, rows and listing counts matched on all 3,231 calls.

| End | People | Whole CPU ms | Market | List | Buyers | Markdown and rekey |
|---:|---:|---:|---:|---:|---:|---:|
| 1,300 | 16,248 | 46.13 | 5.84 | .05 | 3.84 | .03 |
| 1,700 | 18,385 | 46.83 | 7.72 | .39 | 4.89 | .33 |
| 2,200 | 9,250 | 49.58 | 14.82 | .71 | 12.26 | .77 |
| 2,400 | 9,159 | 44.22 | 14.54 | .80 | 11.37 | .80 |
| 2,700 | 18,058 | 70.24 | 24.59 | 1.60 | 16.61 | 1.49 |
| 3,200 | 16,143 | 108.37 | 47.40 | 8.58 | 17.92 | 5.40 |

From 2,200 to 2,700, people grew 1.95×, the month 1.42× and the
market 1.66×. Across 2,000–3,200 the month averaged 58.31 ms,
the market 19.35 ms. Age still matters. At roughly 16,000 people
the month went from 46.13 to 108.37 ms as rows grew from 748 to
113,915. The last window was slower than the first submission
(listing 8.58 vs 6.55, accrual 5.45 vs 4.19), so the evidence for
this extra change is the work eliminated. The overall gain against
main in that window was 191.91 to 108.37 ms.

Four passes still matter at larger scales. Accrual updates claims
on each row. Listing constructs the actual lots and sums supply.
Markdown advances ages and applies the seller's debt floor.
Rekey merges equal rows in intake order. Deferring these safely
would require preserving each rounded addition, below-market sale,
age and collision order. I left these passes in place. A city with
billions of people remains untested.

### Round two evidence

The orchestrator moved the default replay and pick to the laptop
while dry runs held the box. I ran them serially with `--here`.
The first comparison, laptop against box, differed. As in RLY1 the
two machines play different cities. The first visible difference
was 0.001 of bank capacity in month 1,395. The cause of the
platform difference is unproven.

★ Compare on the same machine. I made a detached worktree of
`0bbeb54d5` and repeated the default LongPlaytest there on the laptop.
Both it and `a6732174b` used LF as Java's line separator and passed.
**All eight CSVs were byte-identical** by direct `cmp` and SHA-256,
without postprocessing. The monthly file's SHA-256 was
`a7262bf639ab1e88652221da48adeb361243c19d9e23399b3d7006d3a544330f`.
Both ended at 2,405 with 4,992,216 people and 756 rows. Across months
2,000–2,399 main took 471.2 CPU ms and 22.63 yardsticks per month,
LST1 426.0 and 22.08. The logs and traces are in
`target/lst/review/` and its `main-windows/` subdirectory. The box measurements above
remain separate. No trace move and no ensemble.

The 12-name pick ran all 13 matches in 7,155 seconds. HomeRowsCheck
passed 141 assertions and HomeMarketCheck 1,726. The sole failure
was the same HomePowerCheck line as before, BTL1. The suite judge
reported known red only before the outer 7,200-second timeout
interrupted map generation. Judging the saved suite again with
`./batch-check.sh --judge target/lst/review/pick.suite` confirmed exit 3.
`./batch-check.sh --here --fast` then completed the maps and Stale
with exit 0 and no changed files. No limit was raised.

### Stranger's review

Verdict relayed by the orchestrator on 2026-12-18 at 05:51:

> REV-LST1 round 2 at d943ea1fb says SHIP. All three P2s are resolved, and each mutation failed only its intended assertion.

The orchestrator scheduled a whole-suite dry run after SCH1 and
requested the ready branch with GLB1-B and LND1-B merged first.

## For the manual

No change to the market's rules, financing, prices, save format or
controls. The game looks up existing offers more efficiently.
