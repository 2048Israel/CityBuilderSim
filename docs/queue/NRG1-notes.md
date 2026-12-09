# NRG1 - the nightly's ring at 4,000 months

Builder NRG1 (Claude, Opus), from main 8b0fd2d2c (0.9.307), 2026-12-09. QUEUE.md's row; CL7's notes.

## 1. The night, and the first reading on main

The box's kept nights (`~/.cbs-timing/gatebox/<date>-<sha>-*/nightly.log`), seed 0 at m4000, homes' band / industry km:

| night (main) | every box drawn | the plans' boxes alone | verdict |
|---|---|---|---|
| 12-05 (1612482c0) | 63.55 / 69.85 (plans' count then) | - | red |
| 12-06 (ed9b03600) | 52.19 / 65.85 (plans' count then) | - | red |
| 12-07 (3f84a1bb5, 0.9.290) | 46.62 / 53.39 (plans' count then) | - | red |
| 12-08 (df3cb0b41, 0.9.300) | 49.53 (184,953) / 42.82 (14,527) | 40.45 / 41.95 | green (the drawn count) |
| 12-09 (b9c7f40bb, 0.9.306) | 54.80 (253,785) / 56.52 (14,032) | 52.35 / 55.49 | red |
| **NRG1, box, main 8b0fd2d2c (0.9.307)** | **93.76 (598,811) / 83.55 (23,175)** | **89.40 / 82.83** | **green**, exit 0, 501 s |

On the plans' boxes alone industry stood farther out than the homes on every night 12-05 to 12-09; 12-08 was green only
because its packed rim's homes stood at 71.38 km. On 0.9.307 the city is another one (598,811 boxes in the homes' band
against 253,785) and both counts are green.

## 2. Reality (the check-reality rule)

A web search (subagent, 2026-12-09) for the distance of a metro's industry from its centre against its housing:

- Glaeser & Kahn (2001), NBER w8117: ~100 US metros, 1996; the median job ~7 miles out, the median resident ~8;
  decentralisation "most common in manufacturing".
- Kneebone (2009), Brookings, "Job Sprawl Revisited": 98 metros, 2006; 45% of all jobs more than 10 miles out, and "at
  least half of the jobs in manufacturing, construction, and retail".
- Mills (1970/72), 18 US metros 1948-63: population the least centralised, manufacturing next (gradients 0.58 to 0.38
  against 0.68 to 0.42): industry slightly nearer the centre than people in 1948, nearly equal by 1963.
- Paris region: 72% of the business zones' land (~39,925 ha) in the outer ring, the grande couronne, which holds 44% of
  the residents (CCI Paris IdF; INSEE 2021).
- Logistics sprawl (Dablanc & Rakotonarivo 2010; Dablanc, Ogilvie & Goodchild 2014): Paris parcel terminals' mean
  distance 6.3 km (1974) to 18.1 km (2010).
- Ring or sectors: Hoyt (1939) sectors along rail and roads; Harris & Ullman (1945) nuclei. No source gives a measured
  overlap.

The verdict: in a modern market metro of 4-5 million, industry's mean distance from the centre is about equal to the
housing's or greater, never clearly less; its shape is sectors and clusters among housing, not an outer ring.

## 3. The latent question: the margin by month on .303's main and .307's

Box, seed 0, both at once (the orchestrator's go, 12:21), each in its own scratch clone with the report-only patch
(09a4c473e: the ring every 100 months, the spread at the end); logs kept in `target/nrg1/logs/` (p303, p307, main307).
The patch moves nothing: .307's m4000 ring matches the plain run's to the digit (93.76 / 83.55, 598,811 / 23,175), and
.303's matches the 12-09 night's .306 to the digit (54.80 / 56.52, 253,785 / 14,032). So the night's red is MA3's
city (0.9.303; .304 to .306 are a study and screens, and .300's night was green).

The margin, homes' band less industry, km (positive is green):

| month | .303 drawn | .303 plans | .307 drawn | .307 plans |
|---|---|---|---|---|
| m1000 | -0.03 | -0.06 | -0.12 | +0.10 |
| m1200 | -0.13 | -0.15 | +0.14 | +0.30 |
| m2000 | +4.20 | +4.45 | +2.64 | +1.31 |
| m2400 | +7.20 | +7.98 | +13.31 | +17.12 |
| m3000 | +2.68 | +2.03 | +13.77 | +9.77 |
| m3200 | +4.49 | +5.30 | **-0.78** | **-8.47** |
| m3300 | +4.33 | +3.88 | +12.83 | +8.21 |
| m3500 | +6.43 | +3.82 | +8.25 | +6.24 |
| m3700 | +1.98 | +1.11 | +8.77 | +5.79 |
| m3800 | +0.79 | -0.86 | +11.34 | +6.79 |
| m3900 | -0.59 | -3.63 | +11.32 | +6.87 |
| m4000 | **-1.72** | **-3.14** | **+10.21** | **+6.57** |

- .303: the margin closes steadily from m3500 (+6.43) and crosses at m3900: industry trends past the homes.
- .307: from m3300 the margin holds at 8 to 12 km and is not closing. It crossed twice on the way, at m900-m1000
  (a tenth of a km) and at m3200, when the city jumped outward: industry went from 54.41 to 77.10 km in 100
  months, ahead of the homes (69.03 to 76.32); the homes followed at m3300 (92.26).
- The spread at m4000 (every box drawn): industry is mixed through the homes' band on both trees, not a ring.
  - Industry nearer than the homes' median: 46.0% on .303 and 46.3% on .307.
  - Industry beyond the homes' 90th percentile: 16.1% and 4.4%.
  - An industry box farther out than a home in 50.7% and 42.7% of pairs.
  - The percentiles (10/25/50/75/90), homes' band then industry: .303 13.20/22.67/53.17/80.23/101.60 against
    7.27/19.01/56.83/93.50/106.77; .307 22.54/61.08/79.94/144.20/150.74 against 9.10/32.18/88.54/137.35/141.76.

The latent cause is still there: the mean test is a near tie whose sign follows the path. The mechanism, from the code
(an Explore helper's read):
- A district's plan opens its cells outward from the founding site. Homes open the nearest cells and industry the
  next ones out (`DistrictPlan`'s BANDS and THE ORDER OF ARRIVAL; `placeOne`).
- Industry that finds no cell is sent on to the next district in the chain, which lies farther out.
- `CityMap.place` counts room without regard to band.
- So each outward jump of the city takes industry first and the homes follow. Which side of the mean is ahead at
  m4000 is the path's.

Reality (section 2) puts a modern metro's industry at about the homes' mean distance or beyond it, in sectors among
them. The pair share near one half, with about 46% of industry inside the homes' median, is that shape.

## 4. The call, and what was built

The orchestrator's call (12:41, on section 3): (B), restate the watch by the check-reality rule. The mean law is not
reality's; the watch's purpose is a ring, the map putting industry outside the city.

★ **The law.** `LongPlaytest.layoutFinish` flags "industry stands in a ring beyond the homes" when more than
`LAYOUT_RING_INDUSTRY_SHARE` (0.5) of industry's drawn boxes stand beyond the homes' edge. The edge is
`LAYOUT_RING_HOMES_EDGE` (0.9), the 90th percentile of the homes' band's distances from the founding site. The law is
three small functions, `layoutRingEdge`, `layoutRingBeyond` and `layoutRingFlags`, which the harness calls.

The rest of the watch stays the same:
- The count is CL7's, every box drawn.
- The mean comparison is still printed as a reading ("farther than the homes' (a reading since NRG1, no finding)").
- New report lines: the spread at the end and the ring every `LAYOUT_RING_EVERY` (500) months. The spread gives the
  percentiles, the share nearer than the homes' median, the share beyond the edge with the verdict, and the pairwise
  share.
- Nothing else in LongPlaytest changes. CityMap and DistrictPlan are untouched.

**`IndustryRingCheck`** (new, in `AllChecks` beside MapCheck). Each fixture is laid out as points, so its shape causes
the condition:
1. A ring beyond the homes is flagged: homes over a disc, industry in the annulus past its rim, 100% beyond the edge.
2. A mixed city whose industry's mean is farther is not flagged:
   - a 60-degree sector from 3 to 10 km: mean 7.13 km against the homes' 6.67, so the old law flags it; 11.0% beyond
     the edge;
   - industry leading the fringe past the homes' rim: 32.3% beyond the edge.
3. The 12-09 night's own numbers: the old law red (56.52 against 54.80), the new law green (16.1%); 0.9.307 green on both.
4. The bound from both sides: 501 of 1,000 boxes beyond the edge is flagged; exactly 500 is not.
5. The edge is the homes' own percentile, and a box standing on it is not beyond it.
6. A real metro is not a ring (section 5's Osaka tables, each band laid evenly over its area):
   - 2018: 20.9% of manufacturing jobs beyond the residents' edge (52.1 km), between the band edges' 9.5% and 23.6%;
     more than the residents' own tenth, and no ring.
   - 1960: 7.8%, under the residents' tenth.

**Mutations, each red then reverted** (the class rebuilt from the commit after each):
- `layoutRingFlags` with `>=`: section 4's "exactly the share" fails.
- The edge at the median (0.5): sections 2 and 5 fail, four assertions.
- `layoutRingFlags` returning false: sections 1 and 4 fail.

## 5. The bound, against the sources

The second search (a helper, then the tables read directly) looked for the share of a metro's industry beyond the
outermost tenth of its housing. One source gives it, by simple arithmetic on its own tables: Osaka City's statistics
of the Osaka 70 km region (大阪70km圏), by 10 km band, https://www.city.osaka.lg.jp/toshikeikaku/page/0000069047.html.
Table 29 is the census's residents; table 32 is the census of manufactures' employees (従業者数).

| 10 km band | 0-10 | 10-20 | 20-30 | 30-40 | 40-50 | 50-60 | 60-70 | total |
|---|---|---|---|---|---|---|---|---|
| residents 2020 | 1,617,951 | 4,163,041 | 3,233,999 | 2,308,782 | 2,582,503 | 1,303,519 | 519,034 | 15,728,829 |
| manufacturing employees 2018 | 111,774 | 198,902 | 138,961 | 134,825 | 126,070 | 130,653 | 88,567 | 929,752 |
| residents 1960 | 1,059,544 | 1,652,287 | 1,351,140 | 1,359,486 | 1,913,396 | 883,935 | 447,500 | 8,667,288 |
| manufacturing employees 1960 | 179,223 | 173,582 | 159,017 | 175,525 | 186,539 | 85,763 | 36,704 | 996,353 |

- 2020: 88.4% of the residents live within 50 km, so their 90th percentile falls in the 50-60 km band. Laid evenly over
  each band's area it is 52.1 km.
- 2018: 20.9% of manufacturing jobs stand beyond it. The band edges bound this at 23.6% (beyond 50 km) and 9.5%
  (beyond 60 km). Establishments come to about 16% (17.7% and 6.9%).
- 1960: 7.8%. Industry then stood nearer the centre than the residents, as in Mills's 1948-63 US gradients.

The other sources measure wider rings:
- Paris region: 72% of the business zones' land in the outer ring, which holds 44% of the residents, 1.6 times its
  share.
- US: at least half of manufacturing jobs more than 10 miles out (Kneebone 2009), against a median resident about 8
  miles out (Glaeser and Kahn 2001).

**The two numbers, as what "a ring" means.**
- **The 90th percentile is the housing's extent.** Beyond it is the outermost tenth, the fringe, and every source
  has modern industry over-represented there: Osaka 2.1 times, Paris's outer ring 1.6 times. The edge could not be
  the median: reality has about half of manufacturing past the median resident (Kneebone, Glaeser and Kahn), so a
  median edge would flag every real metro. It could not be the 100th percentile either: one far home (an island town,
  the packed rim) would set it.
- **Over half is "most of the industry".** Reality keeps most within the housing's extent: Osaka 79% in 2018 and 92%
  in 1960. A ring is the reverse, most of it outside.

★ **Why the bound is not set at Osaka's figure.** The orchestrator asked for the bound from a source if one gives
the share. Osaka's 21% is reality's level, not a ring's, so it gives the real level the bound must stand clear of.
- A bound at 21% to 24% would flag a city a little more peripheral than Osaka's jobs. The model's boxes are
  buildings, closer to land than to jobs, and land stands farther out than jobs: works need ground, and Paris's
  parcel terminals moved from 6.3 to 18.1 km. The fringe fixture (32.3%) would go red.
- That is the near-tie fault over again, a realistic city red by the path.
- The bound stays at over half, 2.4 times Osaka's 2018 share and 2.1 times its band-edge maximum. Half of industry
  beyond the edge would need five times the housing's share of the fringe, against reality's 1.6 to 2.1.

## 6. The latent mechanism, a finding (no row)

DistrictPlan opens a district's cells outward from the founding site, homes in the nearest and industry next out.
Industry that finds no cell is sent on to the next district in the chain, which lies farther out. So an outward jump
of the city takes industry first, and the homes follow:
- .307 at m3200: industry went from 54.41 to 77.10 km in 100 months, ahead of the homes;
- .303 from m3500: the margin closes steadily.

Reality has industry leading the fringe too:
- Osaka's manufacturing beyond the residents' edge went from 7.8% (1960) to 20.9% (2018);
- logistics sprawl in Paris, Atlanta and Los Angeles;
- Kneebone's manufacturing at least half past 10 miles.

No source says otherwise, so no row is queued.

**A nearer bound, considered** (the orchestrator, 13:14: consider one if it is still green on every night's figures and
on the 80's seeds). The figures it would have to hold on are not to be had:
- The 80's seeds never draw the map: the ensemble does not arm the layout watch, so their share beyond the edge has
  never been measured.
- Of the nights, only two spreads are known, .303's 16.1% and .307's 4.4%. Every night before NRG1 printed means alone.
- A bound near Osaka's 21% would be set on two cities. The fringe fixture (32.3%), a sector city leading the fringe
  as reality's do, would go red under it.

So the bound stays at over half: clear of every real figure found, and of a realistic city whose works stand on land
farther out than jobs.

## 7. Checks

| check | where, tree | result |
|---|---|---|
| LongPlaytest, 4,000 months, seed 0 | box, main 8b0fd2d2c, plain | green, 501 s: homes 93.76 / industry 83.55 |
| the same, report-only patch, by month | box, .303 10e6156e6 and .307 8b0fd2d2c | .303 red on the old law (= the night, to the digit), .307 green (= the plain run, to the digit); section 3 |
| LongPlaytest, 4,000 months, seed 0 | box, branch 0013d92f8 | green, 561 s: m4000 = main's to the digit, 4.4% beyond the edge, no ring, Nothing |
| the eight trace CSVs, LongPlaytest 2,400 months `-Dplaytest.trace` | box, main 8b0fd2d2c and branch 0013d92f8 | byte-identical, all eight (md5 each); both runs Nothing |
| IndustryRingCheck | laptop, `./batch-check.sh IndustryRingCheck` | exit 0; red under each of 3 mutations (section 4) |
| `./batch-check.sh --fast` | laptop | exit 0: compile OK, maps regenerated, Stale 0 firm |
| `sh tools/pick.sh origin/main HEAD` | | ALL (AllChecks registers the new harness): a dry run is owed after the review |

No model figure moves, so no 80 is owed (the orchestrator, 12:41). A stranger's review is owed, because the batch
restates a check.

**What the restated law does to the known reds.**
- The 12-09 night's red (gate.txt's nightly line, "industry stands farther out than the homes") no longer exists as a
  finding. MA3's city reads 16.1% beyond the edge: no ring.
- CopperRefiningCheck's child row in `known-reds.txt` (RIM1's, seed 1 at m2400, "the child ran the playtest's seed 1
  to its end") was red on the old law. Under the new law it is red only if over half its industry stands beyond the
  homes' edge; the dry run will say.
- RIM1's proof line ("seed 1's child green at m2400 on every drawn box") then reads the ring's new law. The packed
  rim's industry (155 boxes at 18.92 km on 0.9.293) is RIM1's still: its share of the drawn city and the packing order.

## For the manual

Nothing: the map, the model and the screens are unchanged. The ring watch is a harness's.
