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
