# PLN1 — Buying land until the first failure

18 December 2026 · Civic Ledger 0.9.359 · main `6ed91a2b4` · laptop, JDK 21, 6 GiB heap

**The 30-minute limit expired inside a purchase targeting 1,509,949 km².**
The land office spent 14 min 34 s pricing the parcel. After another 15 min 26 s
it was still replacing the offers the purchase displaced. The city never
started month 147. The last good save owned **159,488 km²**. No crash,
out-of-memory error or money overflow was observed before the stop.

The most expensive part of the purchase was recounting land by landmass.
The most expensive part of playing the larger city was updating its map
once. At 159,488 km² the first month took 62.44 s, including 60.95 s on
the map. The following months took 0.67 and 0.35 s. Charging a minute
for every subsequent month would give a very different answer.

## What can a city buy?

A player would have run out of money at the **first** expansion. At month
128 the US$55,490.78 quote left a shortfall of 58,533.80 in local currency.
Every later quote was also unaffordable. To study the cost of handling
the land, I used the lower of the two purchase paths allowed in the
[brief](../queue/PLN1.md).

- `Game.buyLandParcels` looks up parcel IDs in order. Each
  `Game.buyLandParcel` calls `LandManager.buyParcel` with available funds
  and population. A purchase that fails the cash test acquires nothing.
  The caller handles payment and the receipt.
- [LandMarket.draft](../../src/main/java/ham/citybuildersim/LandMarket.java#L1367)
  accepts a rectangle of plots, clips it to the world and measures its
  unowned ground. I used one such parcel per step, then
  [LandManager.buyParcel](../../src/main/java/ham/citybuildersim/LandManager.java#L802)
  with the city's population and `Double.MAX_VALUE` as available cash.
  The model set prices, extended ownership, booked acquisition cost,
  recounted the land and refilled the market. There was no debit to the
  treasury or settlement with sellers. Financial results in this fixture
  have no economic interpretation.
- **Foreign land sells.** At 829.44 km² France supplied 16.4538 km².
  The next purchase included Belgium and Germany too. The seller split
  includes water. [LandSellers](../../src/main/java/ham/citybuildersim/LandSellers.java)
  assigns unclaimed ground and distant sea to the host. Ownership by
  the city leaves the world file's national boundaries in place.
- There is no country or continent order. I bought nested squares around
  49.61° N, 6.13° E in Luxembourg. A square can enclose a country while
  buying parts of its neighbours. Projecting the corners of all 18,753
  Luxembourg owner cells in `world-1.bin` put the furthest at 62.83 km
  along one axis. The 15,099 km² square reached only 61.44 km. The
  159,488 km² square reached 199.68 km, covered all of them and included
  another 2.2266 km² sold by Luxembourg.

## The cost curve

`LongPlaytest.probeTodayCity` and `probePlay` on scratch reached month 125
with 1,850 residents and 864 plots, seed 4127. I played three base months,
then aimed at 10, 100, 1,000 and 10,000 times the original area, rounding
the half-width to the land office's current block. The next targets used
the country's extent and roughly tenfold increases toward the area of
Australia. Each row continues the preceding city. The last population was
2,912. This tests land with a small population.

### Three months at each size

Wall times in ms for each `simulateMonths(1)`. The mean includes the first
map update. Heap is decimal GB after two full GCs following the third
month, with saves drained and before the measured save and reload.

| Owned km² | Dry km² | Months | First ms | Second ms | Third ms | Mean ms | Heap GB |
|---:|---:|---|---:|---:|---:|---:|---:|
| 0.7776 | 0.7776 | 126–128 | 634.2 | 408.0 | 324.4 | 455.5 | 0.150 |
| 8.2944 | 8.2944 | 129–131 | 195.9 | 143.8 | 125.3 | 155.0 | 0.179 |
| 74.6496 | 74.6496 | 132–134 | 280.0 | 3,936.4 | 187.0 | 1,467.8 | 0.194 |
| 829.4400 | 829.4400 | 135–137 | 608.5 | 154.5 | 96.3 | 286.4 | 0.216 |
| 7,136.8704 | 7,113.2184 | 138–140 | 3,423.6 | 95.6 | 78.6 | 1,199.3 | 0.252 |
| 15,099.4944 | 15,057.3240 | 141–143 | 6,778.6 | 91.4 | 97.7 | 2,322.6 | 0.286 |
| 159,488.4096 | 158,448.2103 | 144–146 | 62,442.7 | 666.9 | 350.1 | 21,153.2 | 0.232 |
| 1,509,949.4400 target | — | none | — | — | — | — | — |

The 3.94 s second month at 74.65 km² includes 3.78 s in the closing
interval where the autosave falls, with 31 ms of model-thread CPU there.
The 159,488 km² row starts from a fresh JVM loading the month-143 save.
The fall in heap across that boundary includes a change in retained
caches. JVM warmup, concurrent laptop work, terrain and the city's age
all vary. These are individual observations.

### Buying the ground

The end month identifies the same step in each table. Plots include
water. The purchase counter is `getBlocksPurchased()`. It goes up once
per draft, irrespective of area. Step time includes the three months,
GC, save, load and screen measurements.

| End month | Plots | Purchases to date | Sellers this step | Draft ms | Buy ms | Step s |
|---:|---:|---:|---:|---:|---:|---:|
| 128 | 864 | 17 | — | — | — | 23.4 |
| 131 | 9,216 | 18 | 1 | 36.0 | 30.8 | 20.5 |
| 134 | 82,944 | 19 | 1 | 66.3 | 26.0 | 25.2 |
| 137 | 921,600 | 20 | 2 | 286.3 | 189.4 | 19.7 |
| 140 | 7,929,856 | 21 | 4 | 3,106.7 | 2,534.3 | 27.8 |
| 143 | 16,777,216 | 22 | 4 | 1,097.7 | 5,921.1 | 32.9 |
| 146 | 177,209,344 | 23 | 6 | 68,049.8 | 23,623.5 | 198.1 |
| Stopped at 146 | 1,677,721,600 target | unfinished | 16 | 873,904.7 | ≥925,953 | 1,800.0 |

The last 40,960 × 40,960 square added a quoted 1,350,461.0304 km², of
which 1,064,249.6004 km² was dry. The quote was US$1.255 billion.
The deadline caught `LandManager.buyParcel` after the in-memory extension
and recount, in `updateMarket`. The purchase never returned. Its partial
state was discarded. Heap used at that instant was 0.608 GB before GC.
There is no comparable post-GC heap, month, save or redraw for that step.
The continent and planet steps were never attempted.

### Saving and loading

The bytes include the active city JSON, history JSON and map sidecar
in scratch slot 10. Map bytes are included in the total. The save time
includes waiting for the writer. Load starts with a constructed game and
ends when `loadGame(10)` returns. The final column times the first
`getCityMap()` separately because map restoration can be deferred.

| End month | Total bytes | Map bytes | Save ms | Load ms | First map access ms |
|---:|---:|---:|---:|---:|---:|
| 128 | 5,366,366 | 506 | 9,175.5 | 3,704.5 | 3.5 |
| 131 | 5,117,747 | 533 | 11,248.0 | 3,886.7 | 2.0 |
| 134 | 6,043,584 | 549 | 12,174.2 | 4,626.2 | 0.9 |
| 137 | 5,899,170 | 2,687 | 10,404.3 | 3,631.7 | 76.1 |
| 140 | 6,657,294 | 14,579 | 10,758.7 | 4,007.0 | 205.1 |
| 143 | 6,946,510 | 22,482 | 11,876.3 | 3,234.0 | 302.3 |
| 146 | 7,051,353 | 53,519 | 13,028.4 | 18,881.4 | 1,456.1 |

All seven reloads matched the played month, population, plot count and
area. The largest absolute double seen in the new history observations
was about 111 million, well below the cent ceiling of 9.22 × 10¹⁶ in
unit 1. This was a range check, with no claim about every intermediate
calculation.

### Headless pages

Median ms **kept / rebuilt** across nine redraws after warmup, with
software rendering on Monocle. These are the draw, CSS and layout
calls from `KeptTimingCheck.pageCost`, on the same reloaded month each
time so that the benchmark plays no extra months. They exclude the
separate main map and preparation outside the timed page calls.

| End month | Land office | Zoning | Services | Infrastructure |
|---:|---:|---:|---:|---:|
| 128 | 3.2 / 19.6 | 8.5 / 47.1 | 13.4 / 70.1 | 4.9 / 31.6 |
| 131 | 1.7 / 9.9 | 6.4 / 33.4 | 13.7 / 68.8 | 6.9 / 35.2 |
| 134 | 1.4 / 7.8 | 6.6 / 35.2 | 11.9 / 58.9 | 5.3 / 29.3 |
| 137 | 1.4 / 8.0 | 6.7 / 41.8 | 12.5 / 65.6 | 5.7 / 32.2 |
| 140 | 1.2 / 6.9 | 5.4 / 27.0 | 10.7 / 61.3 | 5.7 / 29.7 |
| 143 | 0.5 / 1.9 | 5.5 / 27.9 | 10.0 / 58.8 | 4.8 / 26.8 |
| 146 | 4.4 / 26.9 | 7.3 / 51.2 | 15.5 / 69.6 | 6.0 / 32.4 |

## Where time went

JDK Flight Recorder sampled execution with a requested 5 ms interval.
The counts below are inclusive samples on the main thread, grouped by
phase markers. Calls within calls overlap. Workers and time waiting for
them are absent from these counts. The stopped step's recording covers
the first 29 minutes. The stack at 30 minutes comes from the deadline
handler.

| Call in phase | 159,488 km² | 1,509,949 km² target |
|---|---:|---:|
| Draft, all main-thread samples | 3,820 | 51,378 |
| ↳ `LandSellers.split` | 3,521 | 44,772 |
| ↳ `LandSellers.hasSea` | 3,383 | 32,274 |
| ↳ `LandSellers.searchCoast` | 7 | 6,591 |
| Buy, all main-thread samples | 964 | 55,213 through minute 29 |
| ↳ `Landmasses.readOwned` | 231 | 49,131 |
| ↳ `CityLand.tileCounts` | 139 | 39,255 |
| ↳ `LandMarket.listMissing` | 561 | 4,934 so far |
| First month, all main-thread samples | 3,777 | — |
| ↳ `CityMap.syncLand` | 3,682 | — |
| ↳ `CityMap.measureNew` | 3,297 | — |

**Pricing.** New area rose 9.35× over the last pair of drafts. Draft
wall time rose 12.84× and main-thread CPU 13.96× (52.05 to 726.64 s).
`LandMarket.readGround` measures ground, then
[LandSellers.split](../../src/main/java/ham/citybuildersim/LandSellers.java#L425)
revisits it to divide the sale. A foreign tile with sea can require
plot-level checks and a coastal search. Seller count went from 6 to
16. `LandSellers.withFields` calls `CityLand.fieldsOn` again for
each seller. It took only 133 of the last draft's samples. The extra
coast work was much more visible.

**Recounting.** The buy ran at least 39× longer for 9.47× the total area.
[Landmasses.readOwned](../../src/main/java/ham/citybuildersim/Landmasses.java#L436)
accounted for 89% of the partial buy samples. A home-only region can
skip that walk. A region with holdings off the home landmass also needs
salt and shore checks across the owned tiles. The last three squares
span 16,384, 173,056 and 1,638,400 tiles. `CityLand.tileCounts` caches
65,536 tiles (60,398 km²). A miss can require fresh terrain for 1,024
plots. `EarthTerrain.draw` appeared in 35,674 buy samples.

**Replacing offers.** The final stack went through `LandMarket.listMissing`,
`listIn`, `measure`, `readGround`, `LandSellers.split`, `World.tileRelief`
and `EarthTerrain.draw`. The office has 24 standing offers. As ownership
grows, `LandGrid.levelFor` can double the block width, quadrupling the
area of a block. The last attempted purchase crossed the threshold
from 2,048 to 4,096 plots per side. Individual offers can use a finer
level. The stack locates the stop. The samples show how much work had
already happened before relisting.

**Which loops can outgrow area?** `Landmasses.ownedTiles` inserts tile
visits into a `TreeSet<Long>` at logarithmic cost per insertion.
`keepFor` does binary searches in the changed region and `saltyBeside`
can do several per tile. The field scan multiplies by seller count.
Repeated small purchases can repeat a walk over everything already
owned. Sorting itself took only 44 samples in the last buy. A change
in coastline, the off-home pass and a working set larger than the
caches all affect the observed jumps. Two large steps cannot establish
a single growth exponent.

## How far from the planet?

There are two useful denominators.

- The 24,889 landmasses in `earth-2.bin` have 1,257,318,894 source cells
  and **146,462,698.26 km²** of dry shares in total. These are
  [15-arcsecond cells](../../tools/earth/FORMAT-2.txt#L56). An equal area
  would require about 162.74 billion of the city's 30 m plots.
- The entire model grid is **753,664² = 568,009,424,896 plots**, or
  511,208,482.41 km². At the limits of that square,
  [EarthProj.areaOnPlanetM2](../../src/main/java/ham/citybuildersim/EarthProj.java#L191)
  gives 464,477,064.64 km² of overlap with the 510,065,592.76 km²
  sphere. The corners beyond the projection read as sea. Even all
  grid plots would miss part of Earth's surface. The dry share total
  is a size comparison, with no guarantee every source cell is available.

### Conditional projections

These figures answer what a comparable expansion would cost if it could
finish. For the map use the first-month map time per total km² at the two
largest completed sizes, **0.382–0.438 ms/km²**. Add 500 ms per month for
other work, roughly the mean of months 145 and 146. Charge the map update
once in three months. For a separate estimate of drafting, use the final
quote's **0.647 ms per new km²** applied to the stated area. The price
of making the purchase itself is omitted because it timed out.

| Size comparison | km² | Draft only | First month ms | Three-month mean ms | Tile arrays alone, GB |
|---|---:|---:|---:|---:|---:|
| Stopped square | 1,509,949 | 16 min at full area | 578,000–661,000 | 193,000–221,000 | 0.028 |
| Australia, landmass 4 | 7,559,929 | 82 min | 2,890,000–3,309,000 | 964,000–1,103,000 | 0.139 |
| Earth's dry area | 146,462,698 | 26.3 h | 56–64 million | 18.7–21.4 million | 2.702 |
| Full grid | 511,208,482 | 3.83 days | 195–224 million | 65–75 million | 9.430 |

The first row estimates drafting the whole area for comparison. The
actual final draft took 14.57 minutes for the unowned part. The other
rows are extrapolations over different geography, with no allowance
for further changes in cache behaviour or the number of sellers.
There is too little evidence to project a steady monthly cost after
the map settles.

For heap, the columns above give a **lower bound** when the multi-landmass
recount runs. A tile covers at most 0.9216 km². For each occupied tile,
[Landmasses.keepFor](../../src/main/java/ham/citybuildersim/Landmasses.java#L575)
retains two longs and one byte. The bound in bytes is
`17 × ceil(km² / 0.9216)`. The full square has 554,696,704 tiles.
Those three arrays alone need **8.78 GiB**, already beyond this run's
6 GiB. The tree, temporary arrays, landmass shares, caches, map and
city need more. Fitting a line to the observed post-GC heap across
a JVM restart would obscure that limit.

### What would have to change

1. Keep exact terrain and seller totals by region so a draft, a recount
   and the next offer can reuse them. Resolve mixed borders and shores
   at the fine scale. Split resource fields among sellers in one pass.
2. Update landmass totals on changed tiles and their neighbours. Avoid
   constructing a sorted object per tile and retaining several arrays
   spanning the planet. Measure peak heap during recount and reload.
3. Make `CityMap.syncLand` handle newly visible detail on demand. The
   costly month is the one that measures the new ground.
4. Specify how a city could reach ground outside its projected square
   and pay for foreign sales. Country borders and a whole globe need
   explicit selection rules if the goal is exact ownership.

These are implications of the measurements. No fix, population stress
test or gate was added.

## Month timings by section

Wall ms. Opening groups the pre-engine work except the land and housing
intervals shown separately. Land covers market update, price and relief.
Sites includes infrastructure. People combines population and demographics.
Economy includes services and the engine's debt publication. Settlement
runs from `finalUpdateEconomy` to `recordMonth`. History ends at
`reconcileMap`. Map ends at market close. Close includes any remaining
work before `simulateMonths(1)` returns. The boundaries follow
[the month order](../month-order.md). Rounding can change the sums.

| Month | Opening | Land | Housing | Sites | People | Economy | Settlement | History | Map | Close |
|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| 126 | 363.85 | 0.08 | 77.19 | 9.52 | 110.92 | 2.96 | 61.46 | 7.54 | 0.45 | 0.19 |
| 127 | 209.34 | 0.09 | 39.73 | 11.28 | 95.81 | 1.13 | 41.61 | 8.14 | 0.67 | 0.21 |
| 128 | 195.74 | 0.07 | 33.99 | 8.41 | 40.29 | 1.28 | 34.02 | 9.79 | 0.59 | 0.21 |
| 129 | 78.06 | 0.08 | 12.76 | 36.08 | 41.90 | 1.46 | 14.76 | 3.00 | 7.69 | 0.12 |
| 130 | 63.41 | 0.03 | 10.04 | 11.33 | 33.11 | 0.83 | 17.80 | 6.53 | 0.61 | 0.09 |
| 131 | 59.13 | 0.05 | 6.02 | 9.86 | 31.48 | 0.86 | 13.03 | 4.26 | 0.52 | 0.11 |
| 132 | 123.34 | 0.07 | 19.99 | 12.00 | 38.98 | 1.29 | 25.73 | 21.78 | 36.59 | 0.23 |
| 133 | 72.25 | 0.05 | 7.88 | 12.20 | 28.21 | 1.01 | 27.54 | 4.45 | 0.94 | 3,781.83 |
| 134 | 84.89 | 0.08 | 12.77 | 14.95 | 31.08 | 1.16 | 35.37 | 6.07 | 0.52 | 0.12 |
| 135 | 37.64 | 0.06 | 3.82 | 18.52 | 28.17 | 0.86 | 19.96 | 5.20 | 493.81 | 0.50 |
| 136 | 80.35 | 0.04 | 8.60 | 6.44 | 30.68 | 1.33 | 21.64 | 5.00 | 0.27 | 0.13 |
| 137 | 31.83 | 0.05 | 3.71 | 8.69 | 25.29 | 1.30 | 20.79 | 4.00 | 0.54 | 0.10 |
| 138 | 79.14 | 0.05 | 4.09 | 9.70 | 32.45 | 1.84 | 26.20 | 5.88 | 3,264.10 | 0.18 |
| 139 | 32.65 | 0.05 | 3.94 | 8.23 | 24.86 | 1.08 | 19.47 | 4.75 | 0.40 | 0.13 |
| 140 | 29.24 | 0.04 | 3.36 | 4.23 | 20.39 | 0.67 | 16.60 | 3.54 | 0.38 | 0.13 |
| 141 | 82.97 | 0.05 | 10.93 | 6.58 | 39.46 | 1.97 | 23.65 | 5.43 | 6,607.37 | 0.16 |
| 142 | 33.61 | 0.04 | 3.12 | 6.97 | 24.57 | 0.95 | 17.00 | 4.64 | 0.44 | 0.10 |
| 143 | 38.36 | 0.05 | 2.93 | 8.13 | 28.42 | 0.90 | 12.08 | 4.15 | 2.56 | 0.13 |
| 144 | 843.46 | 0.18 | 182.69 | 20.59 | 215.82 | 2.89 | 121.82 | 105.14 | 60,949.65 | 0.50 |
| 145 | 402.94 | 0.12 | 66.71 | 12.90 | 109.04 | 2.32 | 43.60 | 13.19 | 15.68 | 0.39 |
| 146 | 157.19 | 0.07 | 44.87 | 9.60 | 73.77 | 1.89 | 46.02 | 13.00 | 3.40 | 0.26 |

The [build notes](../queue/PLN1-notes.md) identify the scratch driver,
raw results and profiles. This is a study only. No batch is judged by it.
