# IndustryRingCheck.java - 200 lines · 7 methods · 6 constants · harnesses

`ham/citybuildersim/IndustryRingCheck.java` - generated 2026-12-09 by CodeMap; line numbers are as of that run.

> Verifies the playtest's ring watch, the law LongPlaytest flags "industry stands in a
> ring beyond the homes" by (layoutRingFlags, layoutRingBeyond, layoutRingEdge). Not part
> of the game.
> 
> WHY THIS EXISTS
> 
> Until NRG1 the watch flagged industry's mean distance from the founding site farther
> than the homes'. That is not reality's law: a modern metro's industry stands at or beyond
> its housing's mean distance, in sectors among it (Glaeser and Kahn 2001; Kneebone 2009;
> the Paris region's business land; docs/queue/NRG1-notes.md). On the playtest's city the
> two means are a near tie whose sign follows the path: the nightly went red on 0.9.306
> (industry 56.52 km against the homes' 54.80) and green on 0.9.307. What Jerus named
> (2026-10-20: "residential in middle then industrial in the outer rim, always") is a ring:
> industry put outside the city. The watch now flags that, and this harness holds the law
> on cities whose shape causes each case. The playtest itself runs for an hour; the law is
> a function of the drawn boxes' distances, so the fixtures are the distances of laid-out
> points.
> 
> What this has to prove, by section:
> 
>   1. A RING BEYOND THE HOMES IS FLAGGED. Homes evenly over a disc, industry in an
>      annulus past its rim: every industry box beyond the homes' edge, and the flag.
>   2. A MIXED CITY WHOSE INDUSTRY'S MEAN IS FARTHER IS NOT. Industry in one sector of the
>      disc, from its inner third to its rim: its mean farther than the homes' (the old law
>      red) and the share beyond the edge under the bound (no flag); and a city whose
>      industry leads the fringe past the homes' rim in a sector, still not a ring.
>   3. THE 12-09 NIGHT. MA3's city at m4000 on the box (0.9.306's night): the old law red on
>      its means, the new law green on its share beyond the edge; 0.9.307's city green on both.
>   4. THE BOUND, FROM BOTH SIDES. One industry box over the share beyond the edge is the
>      flag; exactly the share is not.
>   5. THE EDGE IS THE HOMES' OWN PERCENTILE. It is LAYOUT_RING_HOMES_EDGE of the homes'
>      distances, and a box standing on the edge is not beyond it.
>   6. A REAL METRO IS NOT A RING. Osaka's 70 km region by 10 km band (Osaka City's
>      tables): residents in 2020 and manufacturing employees in 2018, each band laid
>      evenly over its area. About a fifth of the jobs stand beyond the residents' edge,
>      twice the residents' own outer tenth and under the bound; in 1960 fewer than the
>      residents' tenth did.
> 
> Every fixture causes its condition and asserts against the watch's own constants.

**Uses:** [LongPlaytest](LongPlaytest.md) (23)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 50 | `IndustryRingCheck.OUT` | `System.out` |  |
| 53 | `IndustryRingCheck.GOLDEN` | `Math.PI *(3 - Math.sqrt(5))` | The golden angle, radians: points laid by it cover a disc or a sector evenly. |
| 84 | `IndustryRingCheck.OSAKA_RESIDENTS_2020` | `{ 1_617_951, 4_163_041, 3_233_999, 2_308_782, 2_582_503, 1_303_519, 519_034 }` | Osaka City's statistics of the Osaka 70 km region (大阪70km圏), by 10 km band from the centre, 0-10 to 60-70 km (https://www.city.osaka.lg.jp/toshikeikaku/page/0000069047.html): table 29, the census's resident population... |
| 85 | `IndustryRingCheck.OSAKA_MAKERS_2018` | `{ 111_774, 198_902, 138_961, 134_825, 126_070, 130_653, 88_567 }` |  |
| 86 | `IndustryRingCheck.OSAKA_RESIDENTS_1960` | `{ 1_059_544, 1_652_287, 1_351_140, 1_359_486, 1_913_396, 883_935, 447_500 }` |  |
| 87 | `IndustryRingCheck.OSAKA_MAKERS_1960` | `{ 179_223, 173_582, 159_017, 175_525, 186_539, 85_763, 36_704 }` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 49 | `static int fails` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 47 | 154 | **type** `public class IndustryRingCheck` | Verifies the playtest's ring watch, the law LongPlaytest flags "industry stands in a ring beyond the homes" by (layoutRingFlags, layoutRingBeyond, layoutRingEdge). |
| 55 | 4 | `static void check(String label, boolean ok)` |  |
| 61 | 10 | `static double[] laid(int n, double r0, double r1, double sector)` | The sorted km from the founding site, at the origin, of n points laid evenly over the area between radii r0 and r1, within `sector` radians from angle 0. |
| 72 | 5 | `static double mean(double[] v)` |  |
| 89 | 5 | `static double sum(double[] v)` |  |
| 96 | 16 | `static double[] banded(double[] perBand, int per)` | The sorted km of one point per `per` people of each 10 km band, laid evenly over the band's area. |
| 114 | 3 | `static boolean oldLawFlags(double homesMean, double industryMean)` | The old law, until NRG1: industry's mean farther out than the homes'. |
| 118 | 82 | `public static void main(String[] args)` |  |

