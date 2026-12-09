package ham.citybuildersim;

import java.io.PrintStream;
import java.util.Arrays;

/**
 * Verifies the playtest's ring watch, the law by which LongPlaytest flags "industry stands
 * in a ring beyond the homes" (layoutRingFlags, layoutRingBeyond, layoutRingEdge) and
 * "industry stands in a rim around the homes" (layoutRimFlags, layoutRingInside,
 * layoutRingMiddle). Not part of the game.
 *
 * WHY THIS EXISTS
 *
 * Until NRG1 the watch flagged industry's mean distance from the founding site farther
 * than the homes'. That is not reality's law: a modern metro's industry stands at or beyond
 * its housing's mean distance, in sectors among it (Glaeser and Kahn 2001; Kneebone 2009;
 * the Paris region's business land; docs/queue/NRG1-notes.md). On the playtest's city the
 * two means are a near tie whose sign follows the path: the nightly went red on 0.9.306
 * (industry 56.52 km against the homes' 54.80) and green on 0.9.307. What Jerus named
 * (2026-10-20: "residential in middle then industrial in the outer rim, always") is a ring,
 * and it has two sides: industry put outside the city, and industry kept out of the city's
 * middle, in a rim within its extent (REV-NRG1). The watch now flags each, by an arm whose
 * bound stands clear of every real metro's figure found, and this harness holds the law on
 * cities whose shape causes each case. The playtest itself runs for an hour; the law is a
 * function of the drawn boxes' distances, so the fixtures are the distances of laid-out
 * points. The law reads distance alone: a sector of the city reads as the annulus of its
 * radii, so a sector city is green when its industry reaches the middle as reality's does.
 *
 * What this has to prove, by section:
 *
 *   1. A RING BEYOND THE HOMES IS FLAGGED. Homes evenly over a disc, industry in an
 *      annulus past its rim (every box beyond the homes' edge), and industry in an
 *      annulus straddling the rim (about 70% beyond): both flagged by the outer arm, the
 *      second pinning the bound well under one.
 *   2. A RIM INSIDE THE HOMES' EXTENT IS FLAGGED. Industry in the disc's outer rim, 7 to
 *      10 km of 10: under a fifth beyond the edge (the outer arm green), almost none
 *      nearer than the homes' middle (the inner arm red), as the old mean law also read;
 *      and a wider rim, 6 to 10 km, about a fifth nearer than the middle, still a rim,
 *      pinning the floor well over a tenth.
 *   3. A MIXED CITY WHOSE INDUSTRY'S MEAN IS FARTHER IS NOT. Industry in one sector, from
 *      its inner third to its rim; and industry in a sector from the founding site to past
 *      the homes' rim, Osaka's shape: the old law red on each, both arms green. A sector
 *      reads as its radii's annulus.
 *   4. THE 12-09 NIGHT. MA3's city at m4000 on the box (0.9.306's night): the old law red on
 *      its means, both arms green on its shares; 0.9.307's city green on all three.
 *   5. THE BOUNDS, FROM BOTH SIDES. One industry box over the share beyond the edge is the
 *      ring, exactly the share is not; one box under the floor nearer than the middle is
 *      the rim, exactly the floor is not.
 *   6. THE EDGE AND THE MIDDLE ARE THE HOMES' OWN PERCENTILES. Each is its dial's share of
 *      the homes' distances, and a box standing on either is not past it.
 *   7. A REAL METRO IS NEITHER. Osaka's 70 km region by 10 km band (Osaka City's tables):
 *      residents in 2020 and manufacturing employees in 2018, and both in 1960, each band
 *      laid evenly over its area. Each share lies within the bounds the bands' own edges
 *      set, and the bands' edges keep each clear of its arm's bound.
 *
 * Every fixture causes its condition and asserts against the watch's own constants.
 */
public class IndustryRingCheck {

    static int fails = 0;
    static final PrintStream OUT = System.out;

    /** The golden angle, radians: points laid by it cover a disc or a sector evenly. */
    static final double GOLDEN = Math.PI * (3 - Math.sqrt(5));

    static void check(String label, boolean ok) {
        if (!ok) fails++;
        OUT.printf("%-110s %s%n", label, ok ? "OK" : "FAIL");
    }

    /** The sorted km from the founding site, at the origin, of n points laid evenly over the area between radii r0 and r1, within `sector` radians from angle 0. */
    static double[] laid(int n, double r0, double r1, double sector) {
        double[] km = new double[n];
        for (int i = 0; i < n; i++) {
            double u = (i + 0.5) / n, r = Math.sqrt(r0 * r0 + u * (r1 * r1 - r0 * r0));
            double a = (i * GOLDEN) % sector;
            km[i] = Math.hypot(r * Math.cos(a), r * Math.sin(a));
        }
        Arrays.sort(km);
        return km;
    }

    static double mean(double[] v) {
        double s = 0;
        for (double x : v) s += x;
        return s / v.length;
    }

    /** The largest difference between two arrays of a length. */
    static double apart(double[] a, double[] b) {
        double d = 0;
        for (int i = 0; i < a.length; i++) d = Math.max(d, Math.abs(a[i] - b[i]));
        return d;
    }

    /*
     * Osaka City's statistics of the Osaka 70 km region (大阪70km圏), by 10 km band from the centre, 0-10 to 60-70 km
     * (https://www.city.osaka.lg.jp/toshikeikaku/page/0000069047.html): table 29, the census's resident population
     * (常住人口), and table 32, the census of manufactures' employees (工業統計調査, 従業者数). Public statistics of Osaka
     * City, read 2026-12-09 (NRG1).
     */
    static final double[] OSAKA_RESIDENTS_2020 = { 1_617_951, 4_163_041, 3_233_999, 2_308_782, 2_582_503, 1_303_519, 519_034 };
    static final double[] OSAKA_MAKERS_2018 = { 111_774, 198_902, 138_961, 134_825, 126_070, 130_653, 88_567 };
    static final double[] OSAKA_RESIDENTS_1960 = { 1_059_544, 1_652_287, 1_351_140, 1_359_486, 1_913_396, 883_935, 447_500 };
    static final double[] OSAKA_MAKERS_1960 = { 179_223, 173_582, 159_017, 175_525, 186_539, 85_763, 36_704 };

    static double sum(double[] v) {
        double s = 0;
        for (double x : v) s += x;
        return s;
    }

    /** The share of a band table's total in its first `bands` bands: the share within 10 * bands km. */
    static double within(double[] perBand, int bands) {
        double s = 0;
        for (int b = 0; b < bands; b++) s += perBand[b];
        return s / sum(perBand);
    }

    /** The sorted km of one point per `per` people of each 10 km band, laid evenly over the band's area. */
    static double[] banded(double[] perBand, int per) {
        double[][] parts = new double[perBand.length][];
        int total = 0;
        for (int b = 0; b < perBand.length; b++) {
            parts[b] = laid((int) Math.round(perBand[b] / per), 10.0 * b, 10.0 * (b + 1), 2 * Math.PI);
            total += parts[b].length;
        }
        double[] km = new double[total];
        int at = 0;
        for (double[] p : parts) {
            System.arraycopy(p, 0, km, at, p.length);
            at += p.length;
        }
        Arrays.sort(km);
        return km;
    }

    /** The old law, until NRG1: industry's mean farther out than the homes'. */
    static boolean oldLawFlags(double homesMean, double industryMean) {
        return industryMean > homesMean;
    }

    /** One Osaka year read by both arms, each share against the bounds its band's edges set; the shares, {beyond, inside}. */
    static double[] osakaYear(String year, double[] residentsPerBand, double[] makersPerBand) {
        double[] residents = banded(residentsPerBand, 100), works = banded(makersPerBand, 10);
        double edge = LongPlaytest.layoutRingEdge(residents), middle = LongPlaytest.layoutRingMiddle(residents);
        double beyond = LongPlaytest.layoutRingBeyond(residents, works), inside = LongPlaytest.layoutRingInside(residents, works);
        int edgeBand = (int) (edge / 10), middleBand = (int) (middle / 10);
        double beyondMost = 1 - within(makersPerBand, edgeBand), beyondLeast = 1 - within(makersPerBand, edgeBand + 1);
        double insideLeast = within(makersPerBand, middleBand), insideMost = within(makersPerBand, middleBand + 1);
        OUT.printf("  %s: the residents' middle %.1f km and edge %.1f km; manufacturing jobs nearer than the middle %.1f%% (by the band's edges %.1f%% to %.1f%%),"
                + " beyond the edge %.1f%% (%.1f%% to %.1f%%)%n", year, middle, edge, 100 * inside, 100 * insideLeast, 100 * insideMost, 100 * beyond,
                100 * beyondLeast, 100 * beyondMost);
        check(year + ": the residents' middle and edge fall in the bands where their cumulative share passes each dial",
                within(residentsPerBand, middleBand) < LongPlaytest.LAYOUT_RING_HOMES_MIDDLE && within(residentsPerBand, middleBand + 1) >= LongPlaytest.LAYOUT_RING_HOMES_MIDDLE
                && within(residentsPerBand, edgeBand) < LongPlaytest.LAYOUT_RING_HOMES_EDGE && within(residentsPerBand, edgeBand + 1) >= LongPlaytest.LAYOUT_RING_HOMES_EDGE);
        check(year + ": Osaka's manufacturing beyond the edge and nearer than the middle each lie between its band's own bounds",
                beyond >= beyondLeast && beyond <= beyondMost && inside >= insideLeast && inside <= insideMost);
        check(year + ": even at its band's edges Osaka is no ring and no rim: at most the share beyond, at least the floor nearer",
                beyondMost <= LongPlaytest.LAYOUT_RING_INDUSTRY_SHARE && insideLeast >= LongPlaytest.LAYOUT_RING_INDUSTRY_FLOOR);
        check(year + ": Osaka's region is not flagged by either arm", !LongPlaytest.layoutRingFlags(beyond) && !LongPlaytest.layoutRimFlags(inside));
        return new double[] { beyond, inside };
    }

    public static void main(String[] args) {
        double edgeQ = LongPlaytest.LAYOUT_RING_HOMES_EDGE, share = LongPlaytest.LAYOUT_RING_INDUSTRY_SHARE;
        double middleQ = LongPlaytest.LAYOUT_RING_HOMES_MIDDLE, floor = LongPlaytest.LAYOUT_RING_INDUSTRY_FLOOR;
        OUT.printf("The watch's dials: a ring past %.1f%% of industry beyond the homes' %.0fth percentile; a rim under %.1f%% of it nearer than their %.0fth%n",
                100 * share, 100 * edgeQ, 100 * floor, 100 * middleQ);
        double radius = 10;
        double[] homes = laid(200_000, 0, radius, 2 * Math.PI);
        double edge = LongPlaytest.layoutRingEdge(homes), middle = LongPlaytest.layoutRingMiddle(homes);

        OUT.println("\n--- 1. a ring beyond the homes is flagged ---");
        double[] ring = laid(10_000, radius, 1.2 * radius, 2 * Math.PI);
        double ringBeyond = LongPlaytest.layoutRingBeyond(homes, ring);
        OUT.printf("  homes over a disc of %.0f km, edge %.2f km; industry in the annulus %.0f-%.0f km: %.1f%% beyond the edge%n",
                radius, edge, radius, 1.2 * radius, 100 * ringBeyond);
        check("every industry box of the ring stands beyond the homes' edge", ringBeyond == 1.0);
        check("the ring is flagged", LongPlaytest.layoutRingFlags(ringBeyond));
        double[] straddle = laid(10_000, 0.85 * radius, 1.15 * radius, 2 * Math.PI);
        double straddleBeyond = LongPlaytest.layoutRingBeyond(homes, straddle);
        OUT.printf("  industry in the annulus %.1f-%.1f km, straddling the homes' rim: %.1f%% beyond the edge%n", 0.85 * radius, 1.15 * radius, 100 * straddleBeyond);
        check("the straddling ring has some industry within the homes' edge and most beyond it", straddleBeyond > 0.5 && straddleBeyond < 0.75);
        check("the straddling ring is flagged: the bound sits well under all of industry", LongPlaytest.layoutRingFlags(straddleBeyond));

        OUT.println("\n--- 2. a rim inside the homes' extent is flagged ---");
        double[] rim = laid(10_000, 0.7 * radius, radius, 2 * Math.PI);
        double rimBeyond = LongPlaytest.layoutRingBeyond(homes, rim), rimInside = LongPlaytest.layoutRingInside(homes, rim);
        OUT.printf("  industry in the disc's rim, %.0f-%.0f km: mean %.2f km against the homes' %.2f; %.1f%% nearer than the homes' middle (%.2f km), %.1f%% beyond the edge%n",
                0.7 * radius, radius, mean(rim), mean(homes), 100 * rimInside, middle, 100 * rimBeyond);
        check("the rim stands within the homes' extent: none of it past their farthest box", rim[rim.length - 1] <= homes[homes.length - 1]);
        check("the outer arm does not see the rim: under the share beyond the edge", !LongPlaytest.layoutRingFlags(rimBeyond));
        check("the inner arm flags the rim: almost none of its industry nearer than the homes' middle", LongPlaytest.layoutRimFlags(rimInside));
        check("the old mean law read the rim red too", oldLawFlags(mean(homes), mean(rim)));
        double[] partRim = laid(10_000, 0.6 * radius, radius, 2 * Math.PI);
        double partBeyond = LongPlaytest.layoutRingBeyond(homes, partRim), partInside = LongPlaytest.layoutRingInside(homes, partRim);
        OUT.printf("  industry in a wider rim, %.0f-%.0f km: %.1f%% nearer than the homes' middle, %.1f%% beyond the edge%n", 0.6 * radius, radius,
                100 * partInside, 100 * partBeyond);
        check("the wider rim reaches a little inside the homes' middle, under a quarter of it", partInside > 0.1 && partInside < 0.25);
        check("the inner arm flags the wider rim too, and the outer arm does not: the floor sits well over a tenth",
                LongPlaytest.layoutRimFlags(partInside) && !LongPlaytest.layoutRingFlags(partBeyond));

        OUT.println("\n--- 3. a mixed city whose industry's mean is farther is not a ring ---");
        double[] sector = laid(10_000, 0.3 * radius, radius, Math.PI / 3);
        double sectorBeyond = LongPlaytest.layoutRingBeyond(homes, sector), sectorInside = LongPlaytest.layoutRingInside(homes, sector);
        OUT.printf("  industry in a 60-degree sector from %.0f to %.0f km: mean %.2f km against the homes' %.2f, %.1f%% nearer than the middle, %.1f%% beyond the edge%n",
                0.3 * radius, radius, mean(sector), mean(homes), 100 * sectorInside, 100 * sectorBeyond);
        check("the sector's industry stands farther out on the mean than the homes (the old law flags it)", oldLawFlags(mean(homes), mean(sector)));
        check("the law reads distance alone: the sector's km are its radii's full annulus's", apart(sector, laid(10_000, 0.3 * radius, radius, 2 * Math.PI)) < 1e-9);
        check("the sector is flagged by neither arm: its industry reaches the middle and stays within the edge",
                !LongPlaytest.layoutRingFlags(sectorBeyond) && !LongPlaytest.layoutRimFlags(sectorInside));
        double[] reach = laid(10_000, 0, 1.08 * radius, Math.PI / 3);
        double reachBeyond = LongPlaytest.layoutRingBeyond(homes, reach), reachInside = LongPlaytest.layoutRingInside(homes, reach);
        OUT.printf("  industry in a sector from the founding site to %.1f km, past the homes' rim (Osaka's shape): mean %.2f km, %.1f%% nearer than the middle,"
                + " %.1f%% beyond the edge%n", 1.08 * radius, mean(reach), 100 * reachInside, 100 * reachBeyond);
        check("industry leading the fringe from the middle out stands farther on the mean (the old law flags it), some past the homes' rim",
                oldLawFlags(mean(homes), mean(reach)) && reach[reach.length - 1] > homes[homes.length - 1]);
        check("industry leading the fringe from the middle out is flagged by neither arm",
                !LongPlaytest.layoutRingFlags(reachBeyond) && !LongPlaytest.layoutRimFlags(reachInside));

        OUT.println("\n--- 4. the 12-09 night: the old law red, both arms green, on the same numbers ---");
        // MA3's city at m4000 (the box, 0.9.306's night and NRG1's run of 0.9.303, to the digit): every box drawn.
        double nightHomes = 54.80, nightIndustry = 56.52, nightBeyond = 0.161, nightInside = 0.460;
        check("0.9.306's night: the old law flags industry's mean (56.52 km) farther than the homes' (54.80)", oldLawFlags(nightHomes, nightIndustry));
        check("0.9.306's night: 16.1% of industry beyond the homes' edge is no ring", !LongPlaytest.layoutRingFlags(nightBeyond));
        check("0.9.306's night: 46.0% of industry nearer than the homes' middle is no rim", !LongPlaytest.layoutRimFlags(nightInside));
        // 0.9.307's city at m4000 (the box, NRG1's first reading).
        check("0.9.307: green on the old law (industry 83.55 km, the homes 93.76) and on both arms (4.4% beyond the edge, 46.3% nearer than the middle)",
                !oldLawFlags(93.76, 83.55) && !LongPlaytest.layoutRingFlags(0.044) && !LongPlaytest.layoutRimFlags(0.463));

        OUT.println("\n--- 5. the bounds, from both sides ---");
        int n = 3_000, atShare = (int) Math.round(n * share);
        double[] over = new double[n], at = new double[n];
        for (int i = 0; i < n; i++) {
            over[i] = i < n - (atShare + 1) ? edge * 0.5 : edge * 1.5;
            at[i] = i < n - atShare ? edge * 0.5 : edge * 1.5;
        }
        Arrays.sort(over);
        Arrays.sort(at);
        double overBeyond = LongPlaytest.layoutRingBeyond(homes, over), atBeyond = LongPlaytest.layoutRingBeyond(homes, at);
        check(String.format("%d of %d industry boxes beyond the edge read as %.2f%%", atShare + 1, n, 100 * overBeyond), overBeyond == (atShare + 1) / (double) n);
        check("one box over the share beyond the edge is the ring", LongPlaytest.layoutRingFlags(overBeyond));
        check(String.format("exactly the share, %d of %d, is not", atShare, n), atBeyond == share && !LongPlaytest.layoutRingFlags(atBeyond));
        int m = 1_000, atFloor = (int) Math.round(m * floor);
        double[] under = new double[m], onFloor = new double[m];
        for (int i = 0; i < m; i++) {
            under[i] = i < atFloor - 1 ? middle * 0.5 : middle * 1.5;
            onFloor[i] = i < atFloor ? middle * 0.5 : middle * 1.5;
        }
        double underInside = LongPlaytest.layoutRingInside(homes, under), floorInside = LongPlaytest.layoutRingInside(homes, onFloor);
        check(String.format("%d of %d industry boxes nearer than the middle read as %.1f%%", atFloor - 1, m, 100 * underInside), underInside == (atFloor - 1) / (double) m);
        check("one box under the floor nearer than the middle is the rim", LongPlaytest.layoutRimFlags(underInside));
        check(String.format("exactly the floor, %d of %d, is not", atFloor, m), floorInside == floor && !LongPlaytest.layoutRimFlags(floorInside));

        OUT.println("\n--- 6. the edge and the middle are the homes' own percentiles ---");
        int below = 0, belowMiddle = 0;
        for (double h : homes) {
            if (h <= edge) below++;
            if (h <= middle) belowMiddle++;
        }
        check(String.format("the edge, %.3f km, has the dial's share of the homes within it (%.4f)", edge, below / (double) homes.length),
                Math.abs(below / (double) homes.length - edgeQ) <= 1.0 / homes.length);
        check("the edge sits at the homes' radius for the dial's share of a disc's area", Math.abs(edge - radius * Math.sqrt(edgeQ)) < 0.01);
        check(String.format("the middle, %.3f km, has the dial's share of the homes within it (%.4f)", middle, belowMiddle / (double) homes.length),
                Math.abs(belowMiddle / (double) homes.length - middleQ) <= 1.0 / homes.length);
        check("the middle sits at the homes' radius for the dial's share of a disc's area", Math.abs(middle - radius * Math.sqrt(middleQ)) < 0.01);
        double[] onEdge = new double[n], onMiddle = new double[n];
        Arrays.fill(onEdge, edge);
        Arrays.fill(onMiddle, middle);
        check("industry standing on the edge is not beyond it", LongPlaytest.layoutRingBeyond(homes, onEdge) == 0);
        check("industry standing on the middle is not nearer than it", LongPlaytest.layoutRingInside(homes, onMiddle) == 0);

        OUT.println("\n--- 7. a real metro is neither: Osaka's 70 km region, by 10 km band ---");
        double[] y2018 = osakaYear("2018", OSAKA_RESIDENTS_2020, OSAKA_MAKERS_2018);
        check("2018: Osaka's manufacturing past the edge exceeds the residents' outer tenth: industry leads the fringe", y2018[0] > 1 - edgeQ);
        double[] y1960 = osakaYear("1960", OSAKA_RESIDENTS_1960, OSAKA_MAKERS_1960);
        check("in 1960 less of Osaka's manufacturing stood past the edge, under the residents' own tenth, and more nearer than the middle",
                y1960[0] < y2018[0] && y1960[0] < 1 - edgeQ && y1960[1] > y2018[1]);

        OUT.println(fails == 0 ? "\nAll checks passed." : "\n" + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }
}
