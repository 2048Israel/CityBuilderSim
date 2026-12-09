package ham.citybuildersim;

import java.io.PrintStream;
import java.util.Arrays;

/**
 * Verifies the playtest's ring watch, the law LongPlaytest flags "industry stands in a
 * ring beyond the homes" by (layoutRingFlags, layoutRingBeyond, layoutRingEdge). Not part
 * of the game.
 *
 * WHY THIS EXISTS
 *
 * Until NRG1 the watch flagged industry's mean distance from the founding site farther
 * than the homes'. That is not reality's law: a modern metro's industry stands at or beyond
 * its housing's mean distance, in sectors among it (Glaeser and Kahn 2001; Kneebone 2009;
 * the Paris region's business land; docs/queue/NRG1-notes.md). On the playtest's city the
 * two means are a near tie whose sign follows the path: the nightly went red on 0.9.306
 * (industry 56.52 km against the homes' 54.80) and green on 0.9.307. What Jerus named
 * (2026-10-20: "residential in middle then industrial in the outer rim, always") is a ring:
 * industry put outside the city. The watch now flags that, and this harness holds the law
 * on cities whose shape causes each case. The playtest itself runs for an hour; the law is
 * a function of the drawn boxes' distances, so the fixtures are the distances of laid-out
 * points.
 *
 * What this has to prove, by section:
 *
 *   1. A RING BEYOND THE HOMES IS FLAGGED. Homes evenly over a disc, industry in an
 *      annulus past its rim: every industry box beyond the homes' edge, and the flag.
 *   2. A MIXED CITY WHOSE INDUSTRY'S MEAN IS FARTHER IS NOT. Industry in one sector of the
 *      disc, from its inner third to its rim: its mean farther than the homes' (the old law
 *      red) and the share beyond the edge under the bound (no flag); and a city whose
 *      industry leads the fringe past the homes' rim in a sector, still not a ring.
 *   3. THE 12-09 NIGHT. MA3's city at m4000 on the box (0.9.306's night): the old law red on
 *      its means, the new law green on its share beyond the edge; 0.9.307's city green on both.
 *   4. THE BOUND, FROM BOTH SIDES. One industry box over the share beyond the edge is the
 *      flag; exactly the share is not.
 *   5. THE EDGE IS THE HOMES' OWN PERCENTILE. It is LAYOUT_RING_HOMES_EDGE of the homes'
 *      distances, and a box standing on the edge is not beyond it.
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

    /** The old law, until NRG1: industry's mean farther out than the homes'. */
    static boolean oldLawFlags(double homesMean, double industryMean) {
        return industryMean > homesMean;
    }

    public static void main(String[] args) {
        double edgeQ = LongPlaytest.LAYOUT_RING_HOMES_EDGE, share = LongPlaytest.LAYOUT_RING_INDUSTRY_SHARE;
        OUT.printf("The watch's dials: the homes' edge at their %.0fth percentile; a ring past %.0f%% of industry beyond it%n", 100 * edgeQ, 100 * share);
        double radius = 10;
        double[] homes = laid(200_000, 0, radius, 2 * Math.PI);
        double edge = LongPlaytest.layoutRingEdge(homes);

        OUT.println("\n--- 1. a ring beyond the homes is flagged ---");
        double[] ring = laid(10_000, radius, 1.2 * radius, 2 * Math.PI);
        double ringBeyond = LongPlaytest.layoutRingBeyond(homes, ring);
        OUT.printf("  homes over a disc of %.0f km, edge %.2f km; industry in the annulus %.0f-%.0f km: %.1f%% beyond the edge%n",
                radius, edge, radius, 1.2 * radius, 100 * ringBeyond);
        check("every industry box of the ring stands beyond the homes' edge", ringBeyond == 1.0);
        check("the ring is flagged", LongPlaytest.layoutRingFlags(ringBeyond));

        OUT.println("\n--- 2. a mixed city whose industry's mean is farther is not a ring ---");
        double[] sector = laid(10_000, 0.3 * radius, radius, Math.PI / 3);
        double sectorBeyond = LongPlaytest.layoutRingBeyond(homes, sector);
        OUT.printf("  industry in a 60-degree sector from %.0f to %.0f km: mean %.2f km against the homes' %.2f, %.1f%% beyond the edge%n",
                0.3 * radius, radius, mean(sector), mean(homes), 100 * sectorBeyond);
        check("the sector's industry stands farther out on the mean than the homes (the old law flags it)", oldLawFlags(mean(homes), mean(sector)));
        check("some of the sector's industry stands beyond the homes' edge, the rest within it", sectorBeyond > 0 && sectorBeyond < 1);
        check("the sector is not flagged: most of its industry stands within the homes' edge", !LongPlaytest.layoutRingFlags(sectorBeyond));
        double[] fringe = laid(10_000, 0.5 * radius, 1.1 * radius, Math.PI / 3);
        double fringeBeyond = LongPlaytest.layoutRingBeyond(homes, fringe);
        OUT.printf("  industry leading the fringe, a sector from %.0f to %.0f km, past the homes' rim: mean %.2f km, %.1f%% beyond the edge%n",
                0.5 * radius, 1.1 * radius, mean(fringe), 100 * fringeBeyond);
        check("industry leading the fringe in a sector has some boxes past the homes' rim", fringe[fringe.length - 1] > homes[homes.length - 1]);
        check("industry leading the fringe in a sector is not flagged", !LongPlaytest.layoutRingFlags(fringeBeyond));

        OUT.println("\n--- 3. the 12-09 night: the old law red, the new law green, on the same numbers ---");
        // MA3's city at m4000 (the box, 0.9.306's night and NRG1's run of 0.9.303, to the digit): every box drawn.
        double nightHomes = 54.80, nightIndustry = 56.52, nightBeyond = 0.161;
        check("0.9.306's night: the old law flags industry's mean (56.52 km) farther than the homes' (54.80)", oldLawFlags(nightHomes, nightIndustry));
        check("0.9.306's night: 16.1% of industry beyond the homes' edge is no ring", !LongPlaytest.layoutRingFlags(nightBeyond));
        // 0.9.307's city at m4000 (the box, NRG1's first reading).
        check("0.9.307: green on the old law (industry 83.55 km, the homes 93.76) and on the new (4.4% beyond the edge)",
                !oldLawFlags(93.76, 83.55) && !LongPlaytest.layoutRingFlags(0.044));

        OUT.println("\n--- 4. the bound, from both sides ---");
        int n = 1_000, atShare = (int) Math.round(n * share);
        double[] over = new double[n], at = new double[n];
        for (int i = 0; i < n; i++) {
            over[i] = i < n - (atShare + 1) ? edge * 0.5 : edge * 1.5;
            at[i] = i < n - atShare ? edge * 0.5 : edge * 1.5;
        }
        Arrays.sort(over);
        Arrays.sort(at);
        double overBeyond = LongPlaytest.layoutRingBeyond(homes, over), atBeyond = LongPlaytest.layoutRingBeyond(homes, at);
        check(String.format("%d of %d industry boxes beyond the edge read as %.1f%%", atShare + 1, n, 100 * overBeyond), overBeyond == (atShare + 1) / (double) n);
        check("one box over the share beyond the edge is flagged", LongPlaytest.layoutRingFlags(overBeyond));
        check(String.format("exactly the share, %d of %d, is not", atShare, n), atBeyond == atShare / (double) n && !LongPlaytest.layoutRingFlags(atBeyond));

        OUT.println("\n--- 5. the edge is the homes' own percentile ---");
        int below = 0;
        for (double h : homes) if (h <= edge) below++;
        check(String.format("the edge, %.3f km, has the dial's share of the homes within it (%.4f)", edge, below / (double) homes.length),
                Math.abs(below / (double) homes.length - edgeQ) <= 1.0 / homes.length);
        check("the edge sits at the homes' radius for the dial's share of a disc's area", Math.abs(edge - radius * Math.sqrt(edgeQ)) < 0.01);
        double[] onEdge = new double[n];
        Arrays.fill(onEdge, edge);
        check("industry standing on the edge is not beyond it", LongPlaytest.layoutRingBeyond(homes, onEdge) == 0);

        OUT.println(fails == 0 ? "\nAll checks passed." : "\n" + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }
}
