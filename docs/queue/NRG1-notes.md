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
reality's; the watch's purpose is a ring, the map putting industry outside the city. REV-NRG1 (13:37) added the ring's
other side, Jerus's own words of 2026-10-20 (DistrictPlan.java:107-110), "residential in middle then industrial in the
outer rim": a rim within the city's extent, which the outer arm alone cannot see. Section 8 lists the review and the
mends.

★ **The law, two arms.** `LongPlaytest.layoutFinish` reads every drawn box at the last window's last month.
- **The outer arm** flags "industry stands in a ring beyond the homes" when more than `LAYOUT_RING_INDUSTRY_SHARE`
  (1/3) of industry's boxes stand beyond the homes' edge. The edge is `LAYOUT_RING_HOMES_EDGE` (0.9), the 90th
  percentile of the homes' band's distances from the founding site.
- **The inner arm** flags "industry stands in a rim around the homes" when less than `LAYOUT_RING_INDUSTRY_FLOOR`
  (1/4) of industry's boxes stand nearer the founding site than the homes' middle. The middle is
  `LAYOUT_RING_HOMES_MIDDLE` (0.5), the homes' band's median.
- Six small functions, which the harness calls: `layoutRingEdge`, `layoutRingBeyond` and `layoutRingFlags`;
  `layoutRingMiddle`, `layoutRingInside` and `layoutRimFlags`.

The rest of the watch stays the same:
- The count is CL7's, every box drawn.
- The mean comparison is still printed as a reading ("farther than the homes' (a reading since NRG1, no finding)").
- New report lines: the spread at the end and the ring every `LAYOUT_RING_EVERY` (500) months. The spread gives the
  percentiles, the share nearer than the homes' middle with the rim's verdict, the share beyond the edge with the
  ring's, and the pairwise share.
- Nothing else in LongPlaytest changes. CityMap and DistrictPlan are untouched.

**`IndustryRingCheck`** (new, in `AllChecks` beside MapCheck). Each fixture is laid out as points, so its shape causes
the condition. The homes lie evenly over a 10 km disc: their middle is 7.07 km, their edge 9.49.
1. A ring beyond the homes is flagged:
   - industry in the annulus 10-12 km: 100% beyond the edge;
   - industry in the annulus 8.5-11.5 km, straddling the rim: 70.4% beyond the edge. This pins the share well under 1
     (REV-NRG1's nit).
2. A rim inside the homes' extent is flagged. Industry in the disc's rim, 7-10 km:
   - 19.6% beyond the edge, so the outer arm is green;
   - 2.0% nearer than the middle, so the inner arm is red;
   - mean 8.59 km against the homes' 6.67, so the old mean law read it red too.
   A wider rim, 6-10 km, reads 21.9% nearer than the middle and 15.6% beyond the edge: red on the inner arm, green on
   the outer. It pins the floor from the loosening side, so a floor of a tenth turns the harness red (REV-NRG1,
   delta 1).
3. A mixed city whose industry's mean is farther is flagged by neither arm (the old law red on each):
   - a 60-degree sector from 3 to 10 km: mean 7.13 km, 45.1% nearer than the middle, 11.0% beyond the edge;
   - a sector from the founding site to 10.8 km, past the homes' rim: mean 7.20 km, 42.9% nearer than the middle,
     22.8% beyond the edge. This is Osaka's shape (2018: 43.0% and 20.9%). It replaces the 5-11 km "fringe" sector,
     which had no industry in the inner half of the radius (REV-NRG1).
   - The law reads distance alone. The harness asserts that a sector's distances are its radii's full annulus's, so
     a sector city is green exactly when its distances are a real city's.
4. The 12-09 night's own numbers:
   - the old law red (56.52 against 54.80);
   - both arms green: 16.1% beyond the edge, 46.0% nearer than the middle;
   - 0.9.307 green on all three: means 83.55 and 93.76, 4.4% beyond, 46.3% nearer.
5. The bounds from both sides:
   - 1,001 of 3,000 boxes beyond the edge is the ring; exactly 1,000, the third, is not;
   - 249 of 1,000 nearer than the middle is the rim; exactly 250, the quarter, is not.
6. The edge and the middle are the homes' own percentiles, and a box standing on either is not past it.
7. A real metro is neither (section 5's Osaka tables, each band laid evenly over its area):
   - each share lies within the bounds its band's edges set;
   - even at the band edges, Osaka is neither a ring nor a rim.

**Mutations, each red** (scratch copies of the two classes compiled together, since the dials are inlined; the tree
untouched; `target/nrg1/mutate.sh`):

| mutation | red assertions |
|---|---|
| `layoutRimFlags` returning false | 2: the rim; one box under the floor |
| `layoutRimFlags` with `<=` | 1: exactly the floor |
| the floor at 0.01 | 1: the rim |
| the floor at 0.10 | 1: the wider rim |
| the middle at the 25th percentile | 5: the sectors, Osaka |
| `layoutRingFlags` returning false | 3: both rings; one box over the share |
| `layoutRingFlags` with `>=` | 1: exactly the share |
| the share at 0.95 | 1: the straddling ring |
| the share at 0.2 | 3: Osaka's shape, Osaka 2018 |
| the edge at the median (0.5) | 8: the straddling ring, the rim's outer arm, the sectors, Osaka |

## 5. The bounds, against the sources

The second search (a helper, then the tables read directly) looked for the share of a metro's industry beyond the
outermost tenth of its housing. One source gives it, by simple arithmetic on its own tables: Osaka City's statistics
of the Osaka 70 km region (大阪70km圏), by 10 km band, https://www.city.osaka.lg.jp/toshikeikaku/page/0000069047.html.
Table 29 is the census's residents; table 32 is the census of manufactures' employees (従業者数). The same tables
give the share inside the residents' median.

| 10 km band | 0-10 | 10-20 | 20-30 | 30-40 | 40-50 | 50-60 | 60-70 | total |
|---|---|---|---|---|---|---|---|---|
| residents 2020 | 1,617,951 | 4,163,041 | 3,233,999 | 2,308,782 | 2,582,503 | 1,303,519 | 519,034 | 15,728,829 |
| manufacturing employees 2018 | 111,774 | 198,902 | 138,961 | 134,825 | 126,070 | 130,653 | 88,567 | 929,752 |
| residents 1960 | 1,059,544 | 1,652,287 | 1,351,140 | 1,359,486 | 1,913,396 | 883,935 | 447,500 | 8,667,288 |
| manufacturing employees 1960 | 179,223 | 173,582 | 159,017 | 175,525 | 186,539 | 85,763 | 36,704 | 996,353 |

Each band laid evenly over its area, with the bounds the band's own edges set:

| | residents' middle | inside it | residents' edge | beyond it |
|---|---|---|---|---|
| 2018 jobs, 2020 residents | 26.9 km | 43.0% (33.4% to 48.4%) | 52.1 km | 20.9% (9.5% to 23.6%) |
| 1960 | 32.2 km | 54.9% (51.4% to 69.0%) | 55.5 km | 7.8% (3.7% to 12.3%) |

Establishments beyond the 2018 edge come to about 16% (17.7% and 6.9%). REV-NRG1 checked the arithmetic to the digit.

The US gives the inside share only as an estimate, from two sources:
- Kneebone 2009, Table 3 (98 metros, 2006, jobs within 35 miles of the CBD): manufacturing 14.0% within 3 miles,
  32.4% at 3 to 10, 53.7% beyond 10 (all jobs 21.3%, 33.6%, 45.1%).
- Glaeser and Kahn 2001: the median resident about 8 miles out (1996).
- So between 14.0% and 46.4% of manufacturing stands inside the median resident. Laid evenly over the 3-10 mile
  ring's area, it is 33.6% at 8 miles. The figure rests on Glaeser and Kahn's 8 miles: at 7 miles it is 28.2%, at 6
  miles 23.6% (REV-NRG1). The US brackets the share; it does not fix it.

**The two arms, as what "a ring" means.**
- **The 90th percentile is the housing's extent.** Beyond it is the outermost tenth, the fringe, where every source
  has modern industry over-represented (Osaka 2.1 times in 2018). The edge could not be the median, since reality
  has about half of manufacturing past the median resident (Kneebone, Glaeser and Kahn), and a median edge would flag
  every real metro. Nor could it be the 100th percentile, which one far home (an island town, the packed rim) would
  set.
- **The median is the housing's middle.** Jerus's rim is industry kept out of it. Osaka puts 43.0% of its
  manufacturing there in 2018 and 54.9% in 1960; the US somewhere from 14.0% to 46.4%.

**The bounds, the orchestrator's call on REV-NRG1.**
- **The outer bound is a third.** It stands above every known figure: Osaka's 23.6% at the band edges (20.9%
  interpolated) and the model's 16.1% and 4.4%. REV-NRG1 checked that "over half" was not chosen to let the night
  pass; the night's 16.1% passes a third too.
- **The inner floor is a quarter.** It stands on Osaka's margin, the one metro measured by band: 33.4% at its lowest
  band edge, 43.0% interpolated.
  - It is not under every real figure found. The US bracket's low edge is 14.0%, and its 33.6% holds only at
    Glaeser and Kahn's 8 miles; at 6 miles it is 23.6%, under the floor.
  - It sits under the model's 46.0% and 46.3%.
  - It sits above Jerus's rim: 2.0% in the 7-10 km fixture and 21.9% in the 6-10 km one. The 6-10 km rim pins it from
    the loosening side, since a floor of a tenth reads that rim green and the harness red.
- The watch counts each drawn box once, whatever its footprint (LongPlaytest.java's layoutRingOf). It is a count of
  buildings, like Osaka's establishments (about 16% beyond the edge), not of land. The first draft argued that the
  model's boxes were closer to land, and so would stand farther out than jobs; REV-NRG1 struck that, and it is
  withdrawn. The bound is no longer set clear of land.
- **Why not nearer still.** Each arm leaves a margin over the one real metro measured exactly:
  - The outer arm: 1/3 against 23.6%, 1.4 times. A third of industry beyond the edge needs 3.3 times the housing's
    tenth, against Osaka's 2.4 at the band edges.
  - The inner arm: 1/4 against Osaka's 33.4%, 0.75 times; the US's bracket cannot narrow it.
  - The 80's seeds never draw the map (the ensemble does not arm the layout watch), so they cannot narrow either
    bound. Of the nights, only two spreads are known (section 3).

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

## 7. Checks

| check | where, tree | result |
|---|---|---|
| LongPlaytest, 4,000 months, seed 0 | box, main 8b0fd2d2c, plain | green, 501 s: homes 93.76 / industry 83.55 |
| the same, report-only patch, by month | box, .303 10e6156e6 and .307 8b0fd2d2c | .303 red on the old law (= the night, to the digit), .307 green (= the plain run, to the digit); section 3 |
| LongPlaytest, 4,000 months, seed 0 | box, branch 0013d92f8 | green, 561 s: m4000 = main's to the digit, 4.4% beyond the edge, 46.3% nearer than the middle, no ring, Nothing |
| the eight trace CSVs, LongPlaytest 2,400 months `-Dplaytest.trace` | box, main 8b0fd2d2c and branch 0013d92f8 | byte-identical, all eight (md5 each); both runs Nothing |
| IndustryRingCheck | laptop, `./batch-check.sh --here IndustryRingCheck`, ec649f21d and the delta-1 mends | exit 0; red under each of 10 mutations (section 4) |
| `./batch-check.sh --fast` | laptop, after the mends | exit 0: compile OK, maps regenerated, Stale 0 firm |
| `sh tools/pick.sh origin/main HEAD` | | ALL (AllChecks registers the new harness): a dry run is owed |

No model figure moves, so no 80 is owed (the orchestrator, 12:41).
- The mends since the CSV proof (0013d92f8) touch only `layoutFinish`'s flags, the report's spread line, the dials and
  the harness. `flag` writes only the findings map, so the eight CSVs stay byte-identical by construction.
- The box's 4,000 months were not rerun. The law's reading of main's m4000 does not change: 4.4% beyond the edge is
  under a third, and 46.3% nearer than the middle is over a quarter.

**What the restated law does to the known reds.**
- The 12-09 night's red (gate.txt's nightly line, "industry stands farther out than the homes") no longer exists as a
  finding. MA3's city reads 16.1% beyond the edge and 46.0% nearer than the middle: neither arm.
- CopperRefiningCheck's child rows in `known-reds.txt` (98 to 100, RIM1's, seed 1 at m2400) were red on the old law.
  Under the new law they are red only if one arm flags seed 1's drawn city. The dry run will say; row 98 (and its
  tallies) is retired only if it shows green.
- RIM1's proof line ("seed 1's child green at m2400 on every drawn box") would then be empty. packAtEdge's 155 packed
  industry boxes at 18.92 km are about 10% of seed 1's 1,524 (0.9.293), too few for either arm to see. The row is
  restated below to measure the packing order directly.

**RIM1's row, restated, ready to paste** (REV-NRG1 2; the orchestrator replaces QUEUE.md's row in a records push after
NRG1 ships; this batch does not edit QUEUE.md). The last cell is unchanged:

    | RIM1 | The map's packed rim: the homes no district's plan holds, packed at the city's edge and drawn there. It grew from FB5's 163 boxes to 103,991 at 0.9.290's seed-0 m4000 (box, 31% of the drawn city) and 88,725 on 0.9.292's (laptop, about 26%). At 0.9.290's m4005 the founding district's plan alone leaves out 77,803 homes against the 453 it places, (76,344 against 379 on 0.9.292), and none of the packing stands beyond the ground the city owns (packedCounts()[3] 0 on both). Behind it is the map/model homes-density mismatch (DM3, FB5): about 3 plots a house on the map with its streets, against the model's 0.83. The band's packing deals in rankedTypes order, the largest footprint first from the farthest tile, so the packed industry takes the city's outermost tiles: on 0.9.293's seed 1 at m2400, 155 packed industry boxes stand at 18.92 km against 4,385 packed homes at 11.13. That is about a tenth of seed 1's 1,524 drawn industry boxes, too few for the ring's law (NRG1: over a third of industry beyond the homes' 90th percentile, or under a quarter nearer than their median) to see, so the packing order is measured directly. To prove: on seed 0's m4000 the packed share falls under a bound (a dial, set from the model's own land per home, so the rim is near nil when the map matches it; REV-CL7); the packing order itself at seed 1's m2400 and seed 0's m4000: packAtEdge deals in arrival order rather than footprint rank, or less than a third of the packed industry stands beyond the packed homes' 90th percentile (a mean of the two would come back as the near tie NRG1 retired; REV-NRG1); CL3's ring, NRG1's two arms, still green on every drawn box at both; and no standing box moved (CL7's (b) moved some). Also CL7's review nit: a band's packing not current when the ring is read drops its boxes silently, so flag it. Map placement only | [CL7 notes §6](docs/queue/CL7-notes.md#6-calls-taken) |

## 8. REV-NRG1, and the mends

REV-NRG1 at 6b7cd8447 was not SHIP. The orchestrator's calls (13:37), each mended at ec649f21d:
1. **P1, the inner arm.** The outer arm could not see Jerus's rim within the city's extent: homes over 0-10 km and
   industry in the 7-10 km rim read 19.6% beyond the edge, green. Mended:
   - the second arm, a sourced floor of a quarter nearer than the homes' median (section 5);
   - the rim fixture, red on the inner arm and green on the outer;
   - the inner arm red by four mutations.
   The sector cities stay green, and the harness asserts that a sector reads as its radii's annulus.
2. **The outer bound at a third**, from over half. Note 5's land argument is struck. The 5-11 km fringe sector is
   replaced by Osaka's shape.
3. **RIM1.** The restated row is in section 7, ready to paste. Known-reds row 98 is retired only if the dry run shows
   it green.
4. **The nit.** A straddling ring, 8.5-11.5 km, reads 70.4% beyond the edge. It is red at a third, and the harness
   goes red under the share mutated to 0.95.

REV-NRG1 on delta 1 (adca446d4): SHIP. Three small points, mended before the dry run:
- (a) The wider rim, 6-10 km (21.9% nearer than the middle), pins the floor's loosening side. The floor mutated to
  0.10 is red.
- (b) Section 5 no longer says the floor sits under every real figure. It stands on Osaka's margin; the US bracket's
  low edge is 14.0%, and its 33.6% rests on Glaeser and Kahn's 8 miles (28.2% at 7 miles, 23.6% at 6).
- (c) RIM1's restated row (section 7) proves the packing order itself, not a mean: packAtEdge deals in arrival order,
  or less than a third of packed industry stands beyond the packed homes' 90th percentile.

The review's clean list stands: every other watch is main's byte for byte, the every-500-months hook only plans and
reads the map, and m4000 matches main's to the digit.

## For the manual

Nothing: the map, the model and the screens are unchanged. The ring watch is a harness's.

## 9. The dry run

`sh tools/gate.sh NRG1 --dry-run` on the box, the ALL pick, at caa5078f4. That is the branch at 8738ef7f4 merged
with origin/main 61788636d (KCP1); only the generated docs conflicted, and they were taken from main and regenerated.
- Run `/home/jerus/cbs/runs/cbs-gate-NRG1-DQ0TRWVw`: the suite in 4,093 s, exit 3, so **gate exit 0**.
- Known reds only, all main's: AuctionCheck, AutoBuildCheck, ChainPictureCheck, CreditCrunchCheck,
  DenominationCheck, GroundSkipCheck, HealthCheck, HousingDoorCheck, HousingViewCheck, MonetaryCheck, OilCheck,
  OrderDoorCheck, PlanCheck, PowerPlanCheck, RailDrawCheck, RoadCheck and Village1900Check.
- IndustryRingCheck: all checks passed.
- LongPlaytest (2,400 months, seed 0): all checks passed. At m2400, 62.3% of industry stands nearer than the homes'
  middle (no rim) and 7.1% beyond their edge (no ring).

**CopperRefiningCheck passed whole.** Its section 11 child ran the playtest's seed 1 to its end with exit 0. A
LongPlaytest exit 0 means no finding, so seed 1's m2400 is neither a ring nor a rim. Its red was the old mean law's,
so NRG1 retires RIM1's three rows in `known-reds.txt` (98 to 100), through three ship-file rows with NRG1's id:
`sh tools/known-reds.sh NRG1 docs/queue/NRG1-ship.md` marks all three removed and leaves no RIM1 row for the harness.
Two related items are not this batch's to edit, and are left to the orchestrator:
- gate.txt's lines for the same red (CopperRefiningCheck's `exit 1`, the child's line and `1 FAILED`);
- the harness's FS8 rows (8, 41, 42 and 81), now green with it.

RIM1's row, restated in section 7, goes in by the orchestrator's records push after NRG1 ships.
