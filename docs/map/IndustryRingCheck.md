# IndustryRingCheck.java - 284 lines · 10 methods · 6 constants · harnesses

`ham/citybuildersim/IndustryRingCheck.java` - generated 2026-12-11 by CodeMap; line numbers are as of that run.

> Verifies the playtest's ring watch, the law by which LongPlaytest flags "industry stands
> in a ring beyond the homes" (layoutRingFlags, layoutRingBeyond, layoutRingEdge) and
> "industry stands in a rim around the homes" (layoutRimFlags, layoutRingInside,
> layoutRingMiddle). Not part of the game.
> 
> WHY THIS EXISTS
> 
> Until NRG1 the watch flagged industry's mean distance from the founding site farther
> than the homes'. That is not reality's law: a modern metro's industry stands at or beyond
> its housing's mean distance, in sectors among it (Glaeser and Kahn 2001; Kneebone 2009;
> the Paris region's business land; docs/queue/NRG1-notes.md). On the playtest's city the
> two means are a near tie whose sign follows the path: the nightly went red on 0.9.306
> (industry 56.52 km against the homes' 54.80) and green on 0.9.307. What Jerus named
> (2026-10-20: "residential in middle then industrial in the outer rim, always") is a ring,
> and it has two sides: industry put outside the city, and industry kept out of the city's
> middle, in a rim within its extent (REV-NRG1). The watch now flags each, by an arm whose
> bound stands clear of every real metro's figure found, and this harness holds the law on
> cities whose shape causes each case. The playtest itself runs for an hour; the law is a
> function of the drawn boxes' distances, so the fixtures are the distances of laid-out
> points. The law reads distance alone: a sector of the city reads as the annulus of its
> radii, so a sector city is green when its industry reaches the middle as reality's does.
> 
> What this has to prove, by section:
> 
>   1. A RING BEYOND THE HOMES IS FLAGGED. Homes evenly over a disc, industry in an
>      annulus past its rim (every box beyond the homes' edge), and industry in an
>      annulus straddling the rim (about 70% beyond): both flagged by the outer arm, the
>      second pinning the bound well under one.
>   2. A RIM INSIDE THE HOMES' EXTENT IS FLAGGED. Industry in the disc's outer rim, 7 to
>      10 km of 10: under a fifth beyond the edge (the outer arm green), almost none
>      nearer than the homes' middle (the inner arm red), as the old mean law also read;
>      and a wider rim, 6 to 10 km, about a fifth nearer than the middle, still a rim,
>      pinning the floor well over a tenth.
>   3. A MIXED CITY WHOSE INDUSTRY'S MEAN IS FARTHER IS NOT. Industry in one sector, from
>      its inner third to its rim; and industry in a sector from the founding site to past
>      the homes' rim, Osaka's shape: the old law red on each, both arms green. A sector
>      reads as its radii's annulus.
>   4. THE 12-09 NIGHT. MA3's city at m4000 on the box (0.9.306's night): the old law red on
>      its means, both arms green on its shares; 0.9.307's city green on all three.
>   5. THE BOUNDS, FROM BOTH SIDES. One industry box over the share beyond the edge is the
>      ring, exactly the share is not; one box under the floor nearer than the middle is
>      the rim, exactly the floor is not.
>   6. THE EDGE AND THE MIDDLE ARE THE HOMES' OWN PERCENTILES. Each is its dial's share of
>      the homes' distances, and a box standing on either is not past it.
>   7. A REAL METRO IS NEITHER. Osaka's 70 km region by 10 km band (Osaka City's tables):
>      residents in 2020 and manufacturing employees in 2018, and both in 1960, each band
>      laid evenly over its area. Each share lies within the bounds the bands' own edges
>      set, and the bands' edges keep each clear of its arm's bound.
> 
> Every fixture causes its condition and asserts against the watch's own constants.

**Uses:** [LongPlaytest](LongPlaytest.md) (52)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 61 | `IndustryRingCheck.OUT` | `System.out` |  |
| 64 | `IndustryRingCheck.GOLDEN` | `Math.PI *(3 - Math.sqrt(5))` | The golden angle, radians: points laid by it cover a disc or a sector evenly. |
| 102 | `IndustryRingCheck.OSAKA_RESIDENTS_2020` | `{ 1_617_951, 4_163_041, 3_233_999, 2_308_782, 2_582_503, 1_303_519, 519_034 }` | Osaka City's statistics of the Osaka 70 km region (大阪70km圏), by 10 km band from the centre, 0-10 to 60-70 km (https://www.city.osaka.lg.jp/toshikeikaku/page/0000069047.html): table 29, the census's resident population... |
| 103 | `IndustryRingCheck.OSAKA_MAKERS_2018` | `{ 111_774, 198_902, 138_961, 134_825, 126_070, 130_653, 88_567 }` |  |
| 104 | `IndustryRingCheck.OSAKA_RESIDENTS_1960` | `{ 1_059_544, 1_652_287, 1_351_140, 1_359_486, 1_913_396, 883_935, 447_500 }` |  |
| 105 | `IndustryRingCheck.OSAKA_MAKERS_1960` | `{ 179_223, 173_582, 159_017, 175_525, 186_539, 85_763, 36_704 }` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 60 | `static int fails` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 58 | 227 | **type** `public class IndustryRingCheck` | Verifies the playtest's ring watch, the law by which LongPlaytest flags "industry stands in a ring beyond the homes" (layoutRingFlags, layoutRingBeyond, layoutRingEdge) and "industry stands in a rim around the homes" ... |
| 66 | 4 | `static void check(String label, boolean ok)` |  |
| 72 | 10 | `static double[] laid(int n, double r0, double r1, double sector)` | The sorted km from the founding site, at the origin, of n points laid evenly over the area between radii r0 and r1, within `sector` radians from angle 0. |
| 83 | 5 | `static double mean(double[] v)` |  |
| 90 | 5 | `static double apart(double[] a, double[] b)` | The largest difference between two arrays of a length. |
| 107 | 5 | `static double sum(double[] v)` |  |
| 114 | 5 | `static double within(double[] perBand, int bands)` | The share of a band table's total in its first `bands` bands: the share within 10 * bands km. |
| 121 | 16 | `static double[] banded(double[] perBand, int per)` | The sorted km of one point per `per` people of each 10 km band, laid evenly over the band's area. |
| 139 | 3 | `static boolean oldLawFlags(double homesMean, double industryMean)` | The old law, until NRG1: industry's mean farther out than the homes'. |
| 144 | 20 | `static double[] osakaYear(String year, double[] residentsPerBand, double[] makersPerBand)` | One Osaka year read by both arms, each share against the bounds its band's edges set; the shares, {beyond, inside}. |
| 165 | 119 | `public static void main(String[] args)` |  |

