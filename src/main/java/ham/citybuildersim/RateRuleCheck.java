package ham.citybuildersim;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;

/**
 * The rate rule smooths through the world's shadow and steps, and reads the core: less food, energy and the city's own fees (ASH2).
 *
 * Jerus's Ashbourne findings 7, 14 and 14b. With the autopilot on the dial the top of every month set the dial to the rule's rate on the
 * year's inflation, whole: the rule went 2.86 > 1.24 > 2.65% in m192-199 on a single month's prices entering and leaving the year's
 * window, and a food shock took it from 11.7% to 22.4% in m205-211 while the last month ran at 7.1% a year - and the bank funds
 * overnight at the rate, so every swing was the bank's. Now the rule's shadow closes DebtManager.RULE_CLOSE of its gap to the rule's rate
 * each month, the dial stands at the whole RULE_STEP nearest it, and the rate it reads is the core's year
 * (PriceIndex.ruleInflation()), which leaves out groceries, meals, petrol, lamp oil, home coal and the city's own fees.
 *
 * WHAT THIS HAS TO PROVE, in the order of the sections; each fixture CAUSES its condition (a bare PriceIndex fed by hand a steady path
 * and a shock, a bare DebtManager, a town stood up on a scratch folder) and asserts against the model's own constants, never a typed
 * number. "The bound" for a month is RULE_CLOSE x |the rule's rate - the shadow before| + RULE_STEP:
 *
 *   1. A ONE-MONTH SPIKE moves the rate by a bounded step, and nothing comes back twelve months later. The old rule jumps with the year's
 *      figure when the month enters it and again when the month leaves it; the dial never moves past the bound in any month, its move at
 *      the spike and a year on is under a quarter of the old rule's, the dial stands on the step grid within half a step of the
 *      shadow, and on target it settles on the rule's own rate (a dial stepping toward the shadow and never past it stood a step
 *      off for good: 3.25% where Standard says 3.00%). BOTH SIDES: a level
 *      step that stays is answered - the shadow follows it as the closed form says - and its leaving the window is no jump either; and
 *      the proof can fail: the old rule, run through the same harness, breaks the bound where the spike enters and leaves the window.
 *
 *   2. A FOOD-AND-ENERGY SHOCK moves the rate less than a broad one of the same size. Two indexes with the same headline level, one with
 *      the five components of food and energy dearer and one with every price dearer: the first leaves the core on the steady path and
 *      the dial where it was, the second raises the core and the dial (and the first, read through the headline's year, would have
 *      moved the dial: the proof can fail). A fee the city raises moves the headline and not the core. The real effect, rent
 *      following food up, raises the core and the dial.
 *
 *   3. EVERY STRICTNESS SMOOTHS. At each of the five: the spike's bound and quarter, a constant 6% closing on the rule's rate within a
 *      step, and the shadow's gap halving in RULE_HALF_LIFE months.
 *
 *   4. THE HAND-OVER AND THE FIRST RATE. A rule given the dial by the player's hand starts from the dial and does not jump; so does a
 *      newly based index at its first rate; a band's currency aim handed to the mix takes off the term its dial carried and adds today's,
 *      a gap that moved from 1% to 2% raising the dial by the rise whole (REV-ASH2 P1-2); groceries joining a basket based without them,
 *      and a rebase, leave the core's level where it was. THE MARKET'S PATH (REV-ASH2, ASH2-A): a market prices the bank's known
 *      reaction function, so while the rule holds the dial the curve's expected path is the rule's own recurrence from its shadow
 *      (YieldCurve.ruledPath()); who holds it is read as it stands, so the hand taken, handed back, the autopilot off or the city
 *      not letting the rule hold it moves the path at once, with no month or strike between. THE GAME: a town stood up on scratch is
 *      played with the rule on the dial, and a bare DebtManager given the town's own snapshot of a month gives the town's dial and shadow
 *      to the bit, and the town's expected path is the recurrence written out here, to the bit; with the hand back on the dial the shadow
 *      is the dial.
 *
 *   5. THE SAVE. The shadow and the core come back from a save to the bit and play on as the city they were saved from; a save from
 *      before ASH2 (no shadow, the price index's array without the core's tail) starts the shadow at the dial, reads the headline until
 *      the core has a year of its own, and moves the dial no more than the bound in its first month - loaded cold, or into a game already
 *      playing with a shadow of its own, which then plays on as the cold load does, to the bit (REV-ASH2 P1-1). The town's hand taken
 *      and handed back, each with no month between, prices the new hand's path at once and after a save and reload, to the bit.
 *
 *   6. THE LEAN ON THE RULE'S PATH (ASH2-H). Expectations measures the lean against what holding the target takes; while the
 *      smoothing rule holds the dial that is its path (DebtManager.holdingPath()), the shadow moved by the Standard rule's distance
 *      from the bank's own, so the rule's own lag is not read as a bank that does not lean. Main read it against the whole advice,
 *      which a dial closing at RULE_CLOSE a month trails for years in a lasting miss: trust fell, expected inflation rose and the
 *      core sat half a point higher (AUTO2's A1, 3.36% against 2.91%). A bare sustained miss at LEAN_PACE: at Standard the path is
 *      the shadow to the bit; at Loose it is the Standard advice closed by the share of the way Loose's shadow has come; the smoothed dial measured on its path keeps
 *      the trust a bank on the rule's own rate keeps (it loses under LEAN_SHARE of what the whole advice's measure takes, and
 *      that measure takes some: the proof can fail); a looser rule still leans less; a stricter one (Strict, Very strict) never
 *      leans less than the Standard in a year's miss from neutral, which the Standard-less-own offset broke (REV-ASH2); a peg or
 *      the hand gets holdingRate() itself.
 *      THE GAME: the town, its dial put at neutral, at Standard under the lowest target, and handed back, strikes its lean each month
 *      against the path, to the bit, and in most months the whole advice would have given another.
 *
 *   7. THE MONEY AUDIT is exact to the cent in every month the towns of sections 4, 5 and 6 played.
 *
 * Every city lives in GameFiles.scratch(); none touches a save slot 1-9 (the one save is slot 10 of a scratch folder).
 */
public class RateRuleCheck {

    static int fails = 0, asserted = 0, sectionAsserted = 0, sectionFails = 0;
    static PrintStream out;
    static PrintStream quiet;

    static void check(String label, boolean ok) { check(label, ok, null); }

    static void check(String label, boolean ok, String detail) {
        asserted++;
        sectionAsserted++;
        if (!ok) { fails++; sectionFails++; }
        out.printf("%-112s %s%s%n", label, ok ? "OK" : "FAIL", detail == null ? "" : "  " + detail);
    }

    /** A figure against the harness's own, to an absolute tolerance. */
    static void near(String label, double actual, double expected, double tol) {
        check(label, Math.abs(actual - expected) <= tol, String.format("%.12g against %.12g", actual, expected));
    }

    static void quietly(Runnable r) {
        PrintStream real = System.out;
        System.setOut(quiet);
        try { r.run(); } finally { System.setOut(real); }
    }

    static boolean bits(double a, double b) { return Double.doubleToLongBits(a) == Double.doubleToLongBits(b); }

    static double[] filled(int n, double value) {
        double[] a = new double[n];
        Arrays.fill(a, value);
        return a;
    }

    static final int[] sectionCounts = new int[8], sectionFailed = new int[8];

    static void section(int n, String title) {
        out.println((n > 1 ? "\n" : "") + "--- " + n + ". " + title + " ---");
        sectionAsserted = 0;
        sectionFails = 0;
    }

    static void endSection(int n) {
        sectionCounts[n] = sectionAsserted;
        sectionFailed[n] = sectionFails;
        out.printf("   section %d: %d assertions, %d failed%n", n, sectionAsserted, sectionFails);
    }

    /* ---------------------------------- the fixtures' own figures ---------------------------------- */

    /** Fixture: the pace of the steady path every bare index follows, a year's prices up this much; also the target the bare rules hold (so the steady path is on target). */
    static final double STEADY = .02;

    /** Fixture: the steady path's month, the twelfth root of a year. */
    static final double G = Math.pow(1 + STEADY, 1.0 / 12);

    /** Fixture: the months of steady path before the spike: the basing, a year of readings, and ten half-lives of the shadow, so the rule has settled. */
    static final int SETTLED = PriceIndex.SETTLING_MONTHS + PriceIndex.WINDOW + 10 * DebtManager.RULE_HALF_LIFE;

    /** Fixture: the first month of every shock. */
    static final int S = SETTLED + 1;

    /** Fixture: how far past the spike a bare index is played: the month it leaves the window and two more. */
    static final int AFTER = 14;

    /** Fixture: where the bare rules' dial starts: four steps over the neutral rate, so the settling to the steady path is a real one. */
    static final double START_DIAL = DebtManager.NEUTRAL_RATE + 4 * DebtManager.RULE_STEP;

    /** Fixture: every price and fee of the spike month, and of the level step. */
    static final double SPIKE = 1.05;

    /** Fixture: a shocked price's rise a month, and the months it rises for. */
    static final double SHOCK = 1.02;
    static final int SHOCK_MONTHS = 6;

    /** Fixture: rent follows food up this many months after it. */
    static final int RENT_LAG = 3;

    /** Fixture: how far past the shock's end the dials are compared: a year. */
    static final int OVER = 12;
    static final int END = S + SHOCK_MONTHS - 1 + OVER;

    /** Fixture: the factor every fee line is raised by in the case of the city's own fees. */
    static final double FEE_RAISE = 1.5;

    /** Fixture: the components of food and energy, the rule's core leaves out (the fees are the sixth, SERVICES). */
    static final int[] FOOD_ENERGY = { PriceIndex.GROCERIES, PriceIndex.MEALS, PriceIndex.PETROL, PriceIndex.LAMP_OIL, PriceIndex.HOME_COAL };

    /** Fixture: the base prices and the monthly spends of the components in the order PriceIndex keeps them (SERVICES is read from the fee lines), and the fee lines' own. */
    static final double[] PRICE = { 2, 100, 20, 50, 0, 5000, 1.5, 3, 40 };
    static final double[] SPEND = { 1500, 3000, 800, 400, 0, 600, 500, 150, 250 };
    static final double[] FEE = { 30, 80, 2, 5 };
    static final double[] FEE_SPEND = { 120, 100, 60, 40 };

    /** Fixture: the most months a bare index here is fed. */
    static final int MOST = 200;

    /** What a shock does to the steady path in a month: the factors on each component's price and on each fee line's, both filled with 1 before it is called. */
    interface Shock { void at(int month, double[] component, double[] fee); }

    /**
     * A bare PriceIndex and a bare DebtManager the rule runs on, as the town's month does it (Game.nextMonth()): every component priced and
     * bought every month on a path growing at one pace, the four fee lines priced and paid, the spends constant so the weights stay as struck;
     * the rule given the index's ruleInflation() once there is a year of it, the shadow following the dial before. What each month did is kept.
     */
    static final class Bare {
        final PriceIndex px = new PriceIndex();
        final DebtManager dm = new DebtManager();
        final double step;
        int month, firstRate = -1, ruleMonths;
        /** The proof can fail: the old rule (the dial set whole to the rule's rate each month) in place of the smoothing one, and the rule reading the headline's year in place of the core's. */
        boolean wholeRule, headlineRule;
        final double[] headline = new double[MOST], core = new double[MOST], pi = new double[MOST], oldRule = new double[MOST];
        final double[] dial = new double[MOST], shadow = new double[MOST], bound = new double[MOST];
        final double[] index = new double[MOST], coreIdx = new double[MOST];

        Bare(DebtManager.Strictness s, double dialStart, double pace) {
            step = Math.pow(1 + pace, 1.0 / 12);
            dm.setPolicyRate(dialStart);
            dm.setInflationTarget(STEADY);
            dm.setStrictness(s);
            dm.setAutopilot(true);   // handed over: the shadow starts at the dial
            dial[0] = dm.getPolicyRate();
            shadow[0] = dm.getRuleShadow();
        }

        void run(int upTo, Shock shock) { while (month < upTo) next(shock); }

        void next(Shock shock) {
            month++;
            double[] c = filled(PriceIndex.COMPONENTS, 1), f = filled(PriceIndex.FEE_LINES, 1);
            if (shock != null) shock.at(month, c, f);
            double level = Math.pow(step, month);
            double[] prices = new double[PriceIndex.COMPONENTS], fees = new double[PriceIndex.FEE_LINES];
            for (int k = 0; k < PriceIndex.COMPONENTS; k++) prices[k] = PRICE[k] * level * c[k];
            for (int j = 0; j < PriceIndex.FEE_LINES; j++) fees[j] = FEE[j] * level * f[j];
            px.takeMonth(prices, SPEND, fees, FEE_SPEND, month);
            index[month] = px.getIndex();
            coreIdx[month] = px.getCoreIndex();
            headline[month] = px.inflation();
            core[month] = px.coreInflation();
            pi[month] = headlineRule ? px.inflation() : px.ruleInflation();
            oldRule[month] = dm.advisedPolicyRate(px.inflation());   // the old rule: the dial set to the rule's rate on the headline's year, whole
            if (px.hasRate()) {
                if (firstRate < 0) firstRate = month;
                double before = dm.getRuleShadow();
                bound[month] = DebtManager.RULE_CLOSE * Math.abs(dm.advisedPolicyRate(pi[month]) - before) + DebtManager.RULE_STEP + 1e-12;
                if (wholeRule) {
                    dm.setPolicyRate(dm.advisedPolicyRate(pi[month]));
                    dm.followDial();
                } else {
                    dm.ruleMonth(pi[month], 0);
                    heldNeutral(dm);
                }
                ruleMonths++;
            } else {
                dm.followDial();
            }
            dial[month] = dm.getPolicyRate();
            shadow[month] = dm.getRuleShadow();
        }

        double moved(int m) { return dial[m] - dial[m - 1]; }

        double oldMoved(int m) { return oldRule[m] - oldRule[m - 1]; }
    }

    /**
     * The bare rules' neutral put back at NEUTRAL_RATE after each rule's month (ASH2-N): these sections prove the smoothing, whose
     * closed forms are struck against a rule that holds still, so the rule they close on runs on the fixed neutral. The city's
     * own estimate, and how it moves, is NeutralRateCheck's; the town of sections 4 and 5 runs on it.
     */
    static void heldNeutral(DebtManager d) { d.setNeutralEstimate(DebtManager.NEUTRAL_RATE); }

    /** The rule's rate on the steady path at a strictness, at the target the bare rules hold. */
    static double ruleOnTheSteadyPath(DebtManager.Strictness s) {
        DebtManager d = new DebtManager();
        d.setInflationTarget(STEADY);
        return d.advisedPolicyRate(STEADY, s);
    }

    /** The months from..to the dial moved more than that month's bound, and the worst excess over it. */
    static double[] overBound(Bare b, int from, int to) {
        int n = 0;
        double worst = Double.NEGATIVE_INFINITY;
        for (int m = from; m <= to; m++) {
            double over = Math.abs(b.moved(m)) - b.bound[m];
            if (over > 0) n++;
            worst = Math.max(worst, over);
        }
        return new double[] { n, worst };
    }

    static String overWords(double[] over) { return String.format("%d months over, the worst margin %.3e under the bound", (int) over[0], -over[1]); }

    /** The months from..to the shadow stood more than half a RULE_STEP from the dial (the dial is the step nearest it), and the widest gap. */
    static double[] apart(Bare b, int from, int to) {
        int n = 0;
        double widest = 0;
        for (int m = from; m <= to; m++) {
            double gap = Math.abs(b.shadow[m] - b.dial[m]);
            if (!(gap <= DebtManager.RULE_STEP / 2 + 1e-12)) n++;
            widest = Math.max(widest, gap);
        }
        return new double[] { n, widest };
    }

    static String apartWords(double[] apart) { return String.format("%d months apart, the widest gap %.6f against half a step, %.6f", (int) apart[0], apart[1], DebtManager.RULE_STEP / 2); }

    /** The most the dial strayed from its value at `from` in the months from..to. */
    static double drift(Bare b, int from, int to) {
        double worst = 0;
        for (int m = from; m <= to; m++) worst = Math.max(worst, Math.abs(b.dial[m] - b.dial[from]));
        return worst;
    }

    static final Shock NONE = null;

    /** The spike: every price and fee dearer by SPIKE in the month `at`, and on the path again the month after. */
    static Shock spikeAt(int at) {
        return (m, c, f) -> { if (m == at) { Arrays.fill(c, SPIKE); Arrays.fill(f, SPIKE); } };
    }

    /** The level step: every price and fee dearer by SPIKE from the month `at` on, for good. */
    static Shock stepAt(int at) {
        return (m, c, f) -> { if (m >= at) { Arrays.fill(c, SPIKE); Arrays.fill(f, SPIKE); } };
    }

    /** What every shock's price has risen by in a month: SHOCK for each of SHOCK_MONTHS months from the month `from`, then held. */
    static double risen(int m, int from) { return Math.pow(SHOCK, Math.min(Math.max(m - from + 1, 0), SHOCK_MONTHS)); }

    /* ---------------------------------- the town's own ---------------------------------- */

    /** The scratch slot the save is in: the assistant's slot in a scratch folder, never the player's 1-9. */
    static final int SLOT = 10;

    /** The most months the town is played for a condition (a year of prices, a shadow apart from the dial). */
    static final int MOST_MONTHS = 60;

    /** Months the town is played with the rule on the dial, and with the player's hand on it. */
    static final int RULED_MONTHS = 18, HAND_MONTHS = 3;

    /** Fixture: how far over the rule's rate the dial is put by hand before the rule takes it, so the rule has the whole gap to close. */
    static final double OFF_RULE = 8 * DebtManager.RULE_STEP;

    /** Fixture: the target and strictness the town's rule is set to, so the snapshot carries something besides the defaults. */
    static final double TOWN_TARGET = .03;
    static final DebtManager.Strictness TOWN_STRICTNESS = DebtManager.Strictness.STRICT;

    static GameFiles files;
    static Game town;
    /** What the town stood at when section 5 saved it: the dial, the shadow and the headline's year. */
    static double savedDial, savedShadow, savedHeadline;
    static final Audit townAudit = new Audit(), reloadedAudit = new Audit();

    /** What the money audit said of every month played through play(): the worst residual over its tolerance, and the months that broke it. */
    static final class Audit {
        int months, missing, broken;
        double worst;
        String first;

        void take(Game g) {
            months++;
            MoneyAudit.Result a = g.getLastMoneyAudit();
            if (a == null) { missing++; return; }
            double tolerance = MoneyAudit.tolerance(MoneyAudit.CENT, a.moved());
            double ratio = Math.abs(a.residual) / tolerance;
            worst = Math.max(worst, ratio);
            if (!(Math.abs(a.residual) <= tolerance)) {
                broken++;
                if (first == null) first = "month " + g.getMonth() + " residual " + a.residual + " against " + tolerance;
            }
        }
    }

    /** One month of the clock, as the player's button makes it, audited. */
    static void play(Game g, Audit audit) {
        quietly(g::toggleNextMonth);
        audit.take(g);
    }

    public static void main(String[] args) throws Exception {
        out = System.out;
        quiet = new PrintStream(OutputStream.nullOutputStream());
        long started = System.nanoTime();

        sectionOne();
        sectionTwo();
        sectionThree();
        sectionFour();
        sectionFive();
        sectionSix();
        sectionSeven();

        StringBuilder counts = new StringBuilder();
        for (int n = 1; n <= 7; n++) counts.append(n > 1 ? ", " : "").append(n).append(": ").append(sectionCounts[n]);
        out.printf("%nassertions by section: %s; %d in all, run in %.1f s%n", counts, asserted, (System.nanoTime() - started) / 1e9);
        out.println(fails == 0 ? "\nAll RateRuleCheck assertions passed." : "\n" + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    /* ============================ 1. a one-month spike ============================ */

    static void sectionOne() {
        section(1, "a one-month spike moves the rate by a bounded step, and nothing comes back twelve months later");
        double rule = ruleOnTheSteadyPath(DebtManager.Strictness.STANDARD);
        Bare spike = new Bare(DebtManager.Strictness.STANDARD, START_DIAL, STEADY);
        spike.run(S + AFTER, spikeAt(S));
        int last = S + AFTER;

        double dPi = spike.headline[S] - spike.headline[S - 1];
        near("fixture: the spike moves the 12-month figure by its size on the path's year, (1 + the pace) x (SPIKE - 1)", dPi, (1 + STEADY) * (SPIKE - 1), 1e-9);
        check("fixture (the finding, caused): the old rule, advisedPolicyRate(inflation()), moves at S by at least 0.9 x TAYLOR_WEIGHT x the figure's move",
                spike.oldMoved(S) >= .9 * DebtManager.TAYLOR_WEIGHT * dPi,
                String.format("the rule up %.5f, against 0.9 x %.2f x %.5f", spike.oldMoved(S), DebtManager.TAYLOR_WEIGHT, dPi));
        double fall = spike.headline[S + 12] - spike.headline[S + 11];
        double room = spike.oldRule[S + 11] - DebtManager.MIN_POLICY_RATE;
        check("fixture (the finding, caused): ...and jumps back at S+12 when the month leaves the window, by as much as the dial's floor leaves it",
                spike.oldMoved(S + 12) <= -.9 * Math.min(DebtManager.TAYLOR_WEIGHT * Math.abs(fall), room),
                String.format("the rule down %.5f, the figure %.4f -> %.4f, room above the floor %.5f", spike.oldMoved(S + 12), spike.headline[S + 11], spike.headline[S + 12], room));

        int rulesBefore = S - spike.firstRate;
        double left = Math.abs(rule - START_DIAL) * Math.pow(1 - DebtManager.RULE_CLOSE, rulesBefore);
        check("fixture: the rule has settled: the shadow stands within what is left of its first gap to the rule's rate on the steady path, after " + rulesBefore + " rule months",
                Math.abs(spike.shadow[S - 1] - rule) <= left + 1e-9, String.format("shadow %.8f, rule %.8f, left %.3e", spike.shadow[S - 1], rule, left));
        check("fixture: the settling was a real one: the dial came down from where it started", spike.dial[S - 1] <= START_DIAL - DebtManager.RULE_STEP + 1e-12,
                String.format("%.4f from %.4f", spike.dial[S - 1], START_DIAL));

        double[] over = overBound(spike, spike.firstRate, last);
        check("every month from the first rate to S+" + AFTER + " the dial moves no more than the bound", over[0] == 0, overWords(over));
        check("the dial's move at S is under a quarter of the old rule's", Math.abs(spike.moved(S)) < .25 * Math.abs(spike.oldMoved(S)),
                String.format("dial %+.5f, the old rule %+.5f", spike.moved(S), spike.oldMoved(S)));
        check("...and its move at S+12 is under a quarter of the old rule's: nothing comes back when the month leaves the window",
                Math.abs(spike.moved(S + 12)) < .25 * Math.abs(spike.oldMoved(S + 12)),
                String.format("dial %+.5f, the old rule %+.5f", spike.moved(S + 12), spike.oldMoved(S + 12)));
        double[] gap = apart(spike, spike.firstRate, last);
        check("every month the shadow stands within half a RULE_STEP of the dial: the dial is the step nearest it", gap[0] == 0, apartWords(gap));
        int offGrid = 0;
        for (int m = spike.firstRate; m <= last; m++) {
            double steps = spike.dial[m] / DebtManager.RULE_STEP;
            if (Math.abs(steps - Math.rint(steps)) > 1e-9) offGrid++;
        }
        check("...and every month the rule holds it the dial stands on the RULE_STEP grid", offGrid == 0, offGrid + " months off it");
        DebtManager onTarget = new DebtManager();
        onTarget.setPolicyRate(START_DIAL);
        onTarget.setAutopilot(true);
        for (int m = 0; m < 10 * DebtManager.RULE_HALF_LIFE; m++) onTarget.ruleMonth(DebtManager.DEFAULT_INFLATION_TARGET, 0);
        check("fixture: on target the rule's own rate is on the grid (the neutral rate), and the dial starts off it by more than a step",
                Math.abs(onTarget.advisedPolicyRate(DebtManager.DEFAULT_INFLATION_TARGET) / DebtManager.RULE_STEP
                        - Math.rint(onTarget.advisedPolicyRate(DebtManager.DEFAULT_INFLATION_TARGET) / DebtManager.RULE_STEP)) < 1e-9
                        && Math.abs(START_DIAL - onTarget.advisedPolicyRate(DebtManager.DEFAULT_INFLATION_TARGET)) > DebtManager.RULE_STEP);
        check("on target the dial settles on the rule's own rate, not a step off it (stepping toward the shadow and never past it, it stood a step above for good)",
                Math.abs(onTarget.getPolicyRate() - onTarget.advisedPolicyRate(DebtManager.DEFAULT_INFLATION_TARGET)) < 1e-12,
                String.format("dial %.5f, the rule %.5f", onTarget.getPolicyRate(), onTarget.advisedPolicyRate(DebtManager.DEFAULT_INFLATION_TARGET)));
        out.printf("   the spike at month %d: the 12-month figure %.2f%% -> %.2f%%, the old rule %.2f%% -> %.2f%%, the dial %.2f%% -> %.2f%%, the shadow %.3f%% -> %.3f%%%n",
                S, spike.headline[S - 1] * 100, spike.headline[S] * 100, spike.oldRule[S - 1] * 100, spike.oldRule[S] * 100,
                spike.dial[S - 1] * 100, spike.dial[S] * 100, spike.shadow[S - 1] * 100, spike.shadow[S] * 100);

        // BOTH SIDES: a level step that stays is answered, and its leaving the window is no jump.
        Bare level = new Bare(DebtManager.Strictness.STANDARD, START_DIAL, STEADY);
        level.run(S + AFTER, stepAt(S));
        boolean held = true;
        for (int m = S; m <= S + 11; m++) held &= Math.abs(level.pi[m] - level.pi[S]) <= 1e-12;
        check("fixture: a level step lifts the year's figure for twelve months, S to S+11, and the month it leaves the window it is the path's again",
                held && level.pi[S] > level.pi[S - 1] && Math.abs(level.pi[S + 12] - level.pi[S - 1]) <= 1e-12,
                String.format("%.4f, then %.4f", level.pi[S], level.pi[S + 12]));
        double fallStep = level.headline[S + 12] - level.headline[S + 11];
        check("fixture (the finding, caused): the old rule falls at S+12 by at least 0.9 x TAYLOR_WEIGHT x the figure's fall",
                level.oldMoved(S + 12) <= -.9 * Math.min(DebtManager.TAYLOR_WEIGHT * Math.abs(fallStep), level.oldRule[S + 11] - DebtManager.MIN_POLICY_RATE),
                String.format("the rule %+.5f", level.oldMoved(S + 12)));
        double[] stepOver = overBound(level, level.firstRate, last);
        check("a level step: every month the dial moves no more than the bound", stepOver[0] == 0, overWords(stepOver));
        check("...and its move at S+12, when the step leaves the window, is under a quarter of the old rule's",
                Math.abs(level.moved(S + 12)) < .25 * Math.abs(level.oldMoved(S + 12)),
                String.format("dial %+.5f, the old rule %+.5f", level.moved(S + 12), level.oldMoved(S + 12)));
        double[] stepApart = apart(level, level.firstRate, last);
        check("...and every month the shadow stands within half a RULE_STEP of the dial", stepApart[0] == 0, apartWords(stepApart));
        double ruleAtStep = level.dm.advisedPolicyRate(level.pi[S]);
        double closed = ruleAtStep - (ruleAtStep - level.shadow[S - 1]) * Math.pow(1 - DebtManager.RULE_CLOSE, 12);
        near("the rule still answers a real rise: twelve months into the step the shadow is the closed form of RULE_CLOSE a month toward the rule's rate", level.shadow[S + 11], closed, 1e-9);
        check("...and the dial has followed it up, to the step nearest the shadow", level.dial[S + 11] > level.dial[S - 1]
                        && Math.abs(level.dial[S + 11] - level.shadow[S + 11]) <= DebtManager.RULE_STEP / 2 + 1e-12,
                String.format("dial %.4f from %.4f, the shadow %.4f", level.dial[S + 11], level.dial[S - 1], level.shadow[S + 11]));

        // The proof can fail: the old rule on the same spike breaks the bound where the month enters and where it leaves the window.
        Bare whole = new Bare(DebtManager.Strictness.STANDARD, START_DIAL, STEADY);
        whole.wholeRule = true;
        whole.run(S + AFTER, spikeAt(S));
        check("the proof can fail: the old rule, the dial set whole to the rule's rate each month, breaks the bound at S, where the spike enters the year, and at S+12, where it leaves",
                Math.abs(whole.moved(S)) > whole.bound[S] && Math.abs(whole.moved(S + 12)) > whole.bound[S + 12],
                String.format("moved %+.5f against %.5f at S, %+.5f against %.5f at S+12", whole.moved(S), whole.bound[S], whole.moved(S + 12), whole.bound[S + 12]));
        endSection(1);
    }

    /* ============================ 2. a food-and-energy shock ============================ */

    /** The five components' weights summed, as the basket in force weighs them. */
    static double foodAndEnergyWeight(PriceIndex px) {
        double w = 0;
        for (int k : FOOD_ENERGY) w += px.getWeight(k);
        return w;
    }

    static void sectionTwo() {
        section(2, "a food-and-energy shock moves the rate less than a broad one of the same size");
        DebtManager.Strictness standard = DebtManager.Strictness.STANDARD;
        Bare steady = new Bare(standard, START_DIAL, STEADY), a = new Bare(standard, START_DIAL, STEADY), b = new Bare(standard, START_DIAL, STEADY),
                c = new Bare(standard, START_DIAL, STEADY), fee = new Bare(standard, START_DIAL, STEADY);
        Bare[] all = { steady, a, b, c, fee };
        for (Bare x : all) x.run(S - 1, NONE);
        boolean same = true;
        for (Bare x : all) same &= bits(x.index[S - 1], steady.index[S - 1]) && bits(x.dial[S - 1], steady.dial[S - 1]) && bits(x.shadow[S - 1], steady.shadow[S - 1]);
        check("fixture: the five indexes and their rules are identical to month S - 1, to the bit", same);

        final double w = foodAndEnergyWeight(steady.px);
        double wRent = steady.px.getWeight(PriceIndex.RENT), wCore = steady.px.getCoreWeight(), wFees = steady.px.getWeight(PriceIndex.SERVICES);
        check("fixture: the five components of food and energy weigh something and not everything, and the core the rest less the fees",
                w > 0 && w < 1 && Math.abs(wCore - (1 - w - wFees)) <= 1e-12, String.format("food and energy %.4f, core %.4f, fees %.4f", w, wCore, wFees));

        steady.run(END, NONE);
        Shock foodAndEnergy = (m, k, f) -> { double r = risen(m, S); for (int j : FOOD_ENERGY) k[j] = r; };
        a.run(END, foodAndEnergy);
        b.run(END, (m, k, f) -> { double r = w * risen(m, S) + (1 - w); Arrays.fill(k, r); Arrays.fill(f, r); });
        c.run(END, (m, k, f) -> {
            double r = risen(m, S);
            for (int j : FOOD_ENERGY) k[j] = r;
            k[PriceIndex.RENT] = risen(m, S + RENT_LAG);
        });
        fee.run(END, (m, k, f) -> { if (m >= S) Arrays.fill(f, FEE_RAISE); });

        // (a) food and energy only, (b) everything, the headline the same.
        double worstRel = 0;
        for (int m = S; m <= END; m++) worstRel = Math.max(worstRel, Math.abs(a.index[m] - b.index[m]) / a.index[m]);
        check("fixture: the headline index of the food-and-energy shock and the broad one agree to 1e-12 of its level in every month", worstRel <= 1e-12,
                String.format("worst %.3e", worstRel));
        int end = S + SHOCK_MONTHS - 1;
        near("fixture: the food-and-energy shock lifts the year's headline figure by its weight in the basket x the rise x (1 + the pace)",
                a.headline[end] - steady.headline[end], (1 + STEADY) * w * (risen(end, S) - 1), 1e-9);
        check("fixture (the finding, caused): the old rule reading the headline would have risen over the shock by at least 0.9 x TAYLOR_WEIGHT x the figure's rise",
                a.oldRule[end] - a.oldRule[S - 1] >= .9 * DebtManager.TAYLOR_WEIGHT * (a.headline[end] - a.headline[S - 1]),
                String.format("the rule %.4f -> %.4f, the figure %.4f -> %.4f", a.oldRule[S - 1], a.oldRule[end], a.headline[S - 1], a.headline[end]));

        double worstCore = 0;
        for (int m = S; m <= END; m++) worstCore = Math.max(worstCore, Math.abs(a.core[m] - steady.core[m]));
        check("(a) food and energy dearer: the core's year stays the steady path's in every month of the shock and the twelve after", worstCore <= 1e-12,
                String.format("worst gap %.3e", worstCore));
        double aDrift = drift(a, S - 1, END);
        check("(a) ...and the dial stays within RULE_STEP of its value at S - 1 through the shock and the twelve months after", aDrift <= DebtManager.RULE_STEP,
                String.format("drift %.5f against a step of %.5f", aDrift, DebtManager.RULE_STEP));
        check("(a) ...so that over the shock it moves under a quarter of what the old rule would have", Math.abs(a.dial[end] - a.dial[S - 1]) < .25 * Math.abs(a.oldRule[end] - a.oldRule[S - 1]),
                String.format("dial %+.5f, the old rule %+.5f", a.dial[end] - a.dial[S - 1], a.oldRule[end] - a.oldRule[S - 1]));
        Bare h = new Bare(standard, START_DIAL, STEADY);
        h.headlineRule = true;
        h.run(S - 1, NONE);
        h.run(END, foodAndEnergy);
        double hDrift = drift(h, S - 1, END);
        check("(a) the proof can fail: the same shock read through the headline's year, not the core's, moves the dial by more than RULE_STEP", hDrift > DebtManager.RULE_STEP,
                String.format("drift %.5f against a step of %.5f", hDrift, DebtManager.RULE_STEP));

        near("(b) every price and fee dearer: the core's year rises by (1 + the pace) x the broad rise", b.core[end] - steady.core[end], (1 + STEADY) * (w * (risen(end, S) - 1)), 1e-9);
        check("(b) ...and the dial ends the shock above (a)'s", b.dial[end] > a.dial[end], String.format("%.4f against %.4f", b.dial[end], a.dial[end]));
        boolean above = true;
        for (int m = end; m <= END; m++) above &= b.dial[m] > a.dial[m];
        check("(b) ...and is above it in every month of the twelve after", above, String.format("at the end %.4f against %.4f", b.dial[END], a.dial[END]));
        out.printf("   at month %d, the end of the shock: dial (a) %.2f%%, dial (b) %.2f%%; the core's year (a) %.2f%%, (b) %.2f%%; the headline %.2f%% in both%n",
                end, a.dial[end] * 100, b.dial[end] * 100, a.core[end] * 100, b.core[end] * 100, a.headline[end] * 100);

        // A fee the city raises: the headline moves, the core does not.
        double worstRatio = 0;
        for (int m = S; m <= END; m++) worstRatio = Math.max(worstRatio, Math.abs(fee.index[m] / steady.index[m] - (1 + wFees * (FEE_RAISE - 1))));
        check("fees raised: the headline index is the steady path's x (1 + the fees' weight x the raise) in every month", worstRatio <= 1e-12, String.format("worst %.3e", worstRatio));
        near("...so the year's headline figure rises by (1 + the pace) x that at S", fee.headline[S] - steady.headline[S], (1 + STEADY) * wFees * (FEE_RAISE - 1), 1e-9);
        double worstFeeCore = 0;
        for (int m = S; m <= END; m++) worstFeeCore = Math.max(worstFeeCore, Math.max(Math.abs(fee.core[m] - steady.core[m]), Math.abs(fee.coreIdx[m] / steady.coreIdx[m] - 1)));
        check("...and the core does not move: its level and its year are the steady path's in every month", worstFeeCore <= 1e-12, String.format("worst gap %.3e", worstFeeCore));
        double feeDrift = drift(fee, S - 1, END);
        check("...and the dial stays within RULE_STEP of its value at S - 1", feeDrift <= DebtManager.RULE_STEP, String.format("drift %.5f", feeDrift));
        check("fixture (the finding, caused): the old rule reading the headline would have moved at S by at least 0.9 x TAYLOR_WEIGHT x the figure's move",
                fee.oldMoved(S) >= .9 * DebtManager.TAYLOR_WEIGHT * (fee.headline[S] - fee.headline[S - 1]), String.format("the rule %+.5f", fee.oldMoved(S)));

        // The real effect, second-round: rent follows food up.
        int rentEnd = S + RENT_LAG + SHOCK_MONTHS - 1;
        double worstRent = 0;
        for (int m = rentEnd; m <= END; m++) {
            double want = 1 + wRent / wCore * (risen(m, S + RENT_LAG) - 1);
            worstRent = Math.max(worstRent, Math.abs(c.coreIdx[m] / a.coreIdx[m] - want));
        }
        check("(c) rent following food up: the core's level is (a)'s x (1 + rent's share of the core x the rent's rise) from the rise's end", worstRent <= 1e-12, String.format("worst %.3e", worstRent));
        near("(c) ...so the core's year rises over (a)'s by (1 + the pace) x that, at the rise's end", c.core[rentEnd] - a.core[rentEnd], (1 + STEADY) * wRent / wCore * (risen(rentEnd, S + RENT_LAG) - 1), 1e-9);
        check("(c) ...and the dial ends above (a)'s", c.dial[END] > a.dial[END], String.format("%.4f against %.4f at month %d", c.dial[END], a.dial[END], END));
        endSection(2);
    }

    /* ============================ 3. every strictness ============================ */

    /** Fixture: the constant inflation the strictness cases hold the rule at. */
    static final double CONSTANT = .06;

    static void sectionThree() {
        section(3, "every strictness smooths: the spike's bound and quarter, a constant 6% within a step, and the gap halving in RULE_HALF_LIFE months");
        int months = 10 * DebtManager.RULE_HALF_LIFE;
        for (DebtManager.Strictness s : DebtManager.Strictness.values()) {
            String name = s.words + ": ";
            Bare spike = new Bare(s, START_DIAL, STEADY);
            spike.run(S + AFTER, spikeAt(S));
            check(name + "fixture (the finding, caused): the old rule at this strictness moves at S by more than four times the bound",spike.oldMoved(S) > 4 * spike.bound[S],
                    String.format("the rule %+.5f, the bound %.5f", spike.oldMoved(S), spike.bound[S]));
            double[] over = overBound(spike, spike.firstRate, S + AFTER);
            check(name + "every month the dial moves no more than the bound", over[0] == 0, overWords(over));
            check(name + "the dial's move at S is under a quarter of the old rule's at this strictness", Math.abs(spike.moved(S)) < .25 * Math.abs(spike.oldMoved(S)),
                    String.format("dial %+.5f, the old rule %+.5f", spike.moved(S), spike.oldMoved(S)));
            double[] gap = apart(spike, spike.firstRate, S + AFTER);
            check(name + "every month the shadow stands within half a RULE_STEP of the dial", gap[0] == 0, apartWords(gap));

            DebtManager d = new DebtManager();
            d.setInflationTarget(STEADY);
            d.setStrictness(s);
            d.setPolicyRate(START_DIAL);
            d.setAutopilot(true);
            double rule = d.advisedPolicyRate(CONSTANT, s);
            double gap0 = rule - d.getRuleShadow(), atHalf = 0;
            for (int m = 1; m <= months; m++) {
                d.ruleMonth(CONSTANT, 0);
                heldNeutral(d);
                if (m == DebtManager.RULE_HALF_LIFE) atHalf = rule - d.getRuleShadow();
            }
            check(name + "fixture: a constant 6% leaves the shadow a gap to the rule's rate, more than a step", Math.abs(gap0) > DebtManager.RULE_STEP, String.format("%.5f", gap0));
            double leftover = Math.abs(gap0) * Math.pow(1 - DebtManager.RULE_CLOSE, months);
            check(name + "a constant 6% for 10 x RULE_HALF_LIFE months ends the dial within half a RULE_STEP of the rule's rate (and what is left of the shadow's gap)",
                    Math.abs(d.getPolicyRate() - rule) <= DebtManager.RULE_STEP / 2 + leftover + 1e-12,
                    String.format("dial %.5f, rule %.5f, the shadow %.6f, left %.2e", d.getPolicyRate(), rule, d.getRuleShadow(), leftover));
            near(name + "the shadow's gap to a constant rule halves in RULE_HALF_LIFE months", atHalf, gap0 / 2, 1e-9);
        }
        endSection(3);
    }

    /* ============================ 4. the hand-over, the first rate, the game ============================ */

    static final double HAND_DIAL = .06, STALE_SHADOW = .12, ELSEWHERE = .08;

    static void sectionFour() {
        section(4, "the hand-over and the first rate: no jump from the player's hand, from a first year of prices, from a join or a rebase; the game does as the rule does");
        theHandOver();
        theRuledPath();
        theFirstRate();
        theCoreAcrossAJoinAndARebase();
        theTownPlayed();
        endSection(4);
    }

    static void theHandOver() {
        DebtManager d = new DebtManager();
        d.setInflationTarget(STEADY);
        d.setPolicyRate(HAND_DIAL);
        d.setRuleShadow(STALE_SHADOW);
        check("fixture: a rule under the player's hand holds a stale shadow, apart from the dial", !d.isAutopilot() && bits(d.getRuleShadow(), STALE_SHADOW) && !bits(d.getRuleShadow(), d.getPolicyRate()));
        d.followDial();
        check("followDial() makes the shadow the dial", bits(d.getRuleShadow(), d.getPolicyRate()) && bits(d.getRuleShadow(), HAND_DIAL));
        d.setRuleShadow(STALE_SHADOW);
        d.setAutopilot(true);
        check("setAutopilot(true) when it was off sets the shadow to the dial, a stale one too: the hand-over", bits(d.getRuleShadow(), d.getPolicyRate()) && bits(d.getRuleShadow(), HAND_DIAL));
        d.setRuleShadow(ELSEWHERE);
        d.setAutopilot(true);
        check("...and setAutopilot(true) when it was on leaves the shadow where it was", bits(d.getRuleShadow(), ELSEWHERE));
        d.setAutopilot(false);
        d.setAutopilot(true);
        check("...and a second hand-over after the hand again starts from the dial", bits(d.getRuleShadow(), d.getPolicyRate()));

        double jump = Math.abs(d.advisedPolicyRate(0) - d.getPolicyRate());
        double bound = DebtManager.RULE_CLOSE * Math.abs(d.advisedPolicyRate(0) - d.getRuleShadow()) + DebtManager.RULE_STEP + 1e-12;
        check("fixture (the finding, caused): the old rule at 0% inflation would jump the dial from the hand's by more than twice the bound", jump > 2 * bound,
                String.format("the jump %.5f, the bound %.5f", jump, bound));
        double was = d.getPolicyRate(), shadowWas = d.getRuleShadow();
        d.ruleMonth(0, 0);
        check("the first ruleMonth at 0% inflation moves the dial no more than the bound", Math.abs(d.getPolicyRate() - was) <= bound, String.format("moved %+.5f, the bound %.5f", d.getPolicyRate() - was, bound));
        near("...and the shadow closes RULE_CLOSE of its gap to the rule's rate", d.getRuleShadow(), shadowWas + DebtManager.RULE_CLOSE * (d.advisedPolicyRate(0) - shadowWas), 1e-12);
        check("...and the dial, falling, stands at the step nearest the shadow and under where it was", Math.abs(d.getPolicyRate() - d.getRuleShadow()) <= DebtManager.RULE_STEP / 2 + 1e-12
                        && d.getPolicyRate() < was,
                String.format("dial %.5f, shadow %.5f", d.getPolicyRate(), d.getRuleShadow()));
        theMixHandedOver();
    }

    /** The currency's term in the dial the band's currency aim leaves, and the term the mix adds the month after: the gap moved, so the term doubled (REV-ASH2 P1-2's case). */
    static final double OLD_TERM = .01, MIX_TERM = .02;

    /**
     * A band's currency aim handed to the mix (the builder's own finding, ASH2, and REV-ASH2 P1-2): the dial the currency's aim left
     * carries the gap's term of its month, and the mix adds the term of its own. A rule that started its shadow at that dial counted the
     * term twice; one that took today's term off it kept the old one, a rise in the gap damped by the rule's half-life. The shadow the
     * currency's month leaves is the dial less the term in it (followDial(currencyTermInDial())), so the mix's first month counts today's
     * term once and whole. The gap moves between the two months: a 1% term then a 2% one.
     */
    static void theMixHandedOver() {
        DebtManager m = new DebtManager();
        m.setInflationTarget(STEADY);
        m.setAutopilot(true);
        m.setAim(DebtManager.Aim.CURRENCY);
        double world = m.worldRate();
        m.setPolicyRate(m.currencyRate(OLD_TERM / DebtManager.CURRENCY_WEIGHT));
        m.followDial(m.currencyTermInDial());
        double stood = m.getPolicyRate();
        near("fixture: the band's currency aim set the dial at the world's rate and a 1% term", stood, world + OLD_TERM, 1e-12);
        near("...and currencyTermInDial() reads that term out of it", m.currencyTermInDial(), OLD_TERM, 1e-12);
        near("followDial(currencyTermInDial()) leaves the shadow the dial less the term it carries: the world's rate", m.heldRuleShadow(), world, 1e-12);
        m.setAim(DebtManager.Aim.MIX);
        double rate = m.advisedPolicyRate(STEADY), shadow1 = world + DebtManager.RULE_CLOSE * (rate - world);
        double said = m.ruledDial(STEADY, MIX_TERM);
        m.ruleMonth(STEADY, MIX_TERM);
        near("the mix's first month moves the shadow from the world's rate RULE_CLOSE of the way to the rule's", m.getRuleShadow(), shadow1, 1e-12);
        check("...and the dial is the step nearest that shadow plus today's 2% term, whole: not the 1% the old dial carried, kept",
                Math.abs(m.getPolicyRate() - (shadow1 + MIX_TERM)) <= DebtManager.RULE_STEP / 2 + 1e-12,
                String.format("the dial %.5f, the shadow and the term %.5f", m.getPolicyRate(), shadow1 + MIX_TERM));
        check("...so the gap's rise from 1% to 2% raised the dial by the rise and the rule's month, to a half step",
                Math.abs((m.getPolicyRate() - stood) - ((MIX_TERM - OLD_TERM) + DebtManager.RULE_CLOSE * (rate - world))) <= DebtManager.RULE_STEP / 2 + 1e-12,
                String.format("rose %+.5f from %.5f", m.getPolicyRate() - stood, stood));
        check("...and ruledDial() said that dial to the bit", bits(said, m.getPolicyRate()), String.format("%.12f against %.12f", said, m.getPolicyRate()));
    }

    /** The months of the expected path the town's and the bare manager's are compared on: two years, the rule's half-life more than twice. */
    static final int PATH_MONTHS = 24;

    /** The expected dial t months on, the rule's recurrence written out (REV-ASH2, ASH2-A): the shadow s closes RULE_CLOSE of its gap a month on the rule at the inflation expected, and what stood over it closes at DRIFT_MONTHS. */
    static double[] recurrence(DebtManager d, double floor, double shadow, double now, double settle) {
        double[] p = new double[PATH_MONTHS + 1];
        p[0] = floor;
        double s = shadow, over = floor - shadow;
        for (int t = 1; t <= PATH_MONTHS; t++) {
            double pi = settle + (now - settle) * Math.exp(-(double) t / Expectations.ADAPT_MONTHS);
            s += DebtManager.RULE_CLOSE * (d.advisedPolicyRate(pi) - s);
            p[t] = s + over * Math.exp(-(double) t / YieldCurve.DRIFT_MONTHS);
        }
        return p;
    }

    /** The first PATH_MONTHS + 1 months of a path equal the recurrence's, to the bit; the first month apart, or null. */
    static String apart(double[] path, double[] rec) {
        for (int t = 0; t <= PATH_MONTHS; t++) if (!bits(path[t], rec[t])) return String.format("month %d: %.12f against %.12f", t, path[t], rec[t]);
        return null;
    }

    /** The largest gap between two paths over their first PATH_MONTHS months. */
    static double widest(double[] a, double[] b) {
        double w = 0;
        for (int t = 0; t <= PATH_MONTHS; t++) w = Math.max(w, Math.abs(a[t] - b[t]));
        return w;
    }

    /** The curve's path read out month by month (the floor's path, DebtManager.curve()). */
    static double[] curvePath(DebtManager d) {
        YieldCurve c = d.curve();
        double[] p = new double[PATH_MONTHS + 1];
        for (int t = 0; t <= PATH_MONTHS; t++) p[t] = c.path(t);
        return p;
    }

    /** The struck figures the path's part strikes: inflation over the target, so the rule's path moves, expected to settle on it. */
    static final double STRUCK_NOW = STEADY + .03;

    /**
     * THE MARKET PRICES THE RULE (REV-ASH2, ASH2-A; Broadbent, Bank of England, 2022: a market prices the bank's known reaction function).
     * A bare manager handed a city that lets the rule hold the dial (setRuleSource()) is struck once and never again. On the autopilot its
     * expected path and its curve's are the rule's recurrence from its shadow now, to the bit, not the DRIFT_MONTHS path of a dial in the
     * player's hand. Who holds the dial is read as it stands (REV-ASH2's second look), and the paths are held figures (AP5-AP8): the
     * shadow moved, the hand taken (takeTheDial()), handed back, the autopilot turned off, the city no longer letting the rule hold it -
     * each with the pair as struck, no month and no strike between - and each time both paths are the new hand's to the bit.
     */
    static void theRuledPath() {
        boolean[] cityLets = { true };
        DebtManager d = new DebtManager();
        d.setRuleSource(() -> cityLets[0]);
        d.setInflationTarget(STEADY);
        d.setPolicyRate(HAND_DIAL);
        d.setAutopilot(true);
        d.setRuleShadow(STALE_SHADOW);
        d.strikeExpectations(STRUCK_NOW, STEADY);
        check("fixture: struck once, on the autopilot, the city letting the rule hold the dial, not tied",
                d.isStruck() && d.ruleHoldsTheDial() && !d.isTied() && bits(d.getRuleShadow(), STALE_SHADOW));
        double dial = d.getPolicyRate(), floor = d.floorRate();
        double[] first = d.expectedPolicyPath();
        check("with the rule holding the dial, the expected path's first " + PATH_MONTHS + " months are the rule's recurrence from its shadow, to the bit",
                apart(first, recurrence(d, dial, STALE_SHADOW, STRUCK_NOW, STEADY)) == null, apart(first, recurrence(d, dial, STALE_SHADOW, STRUCK_NOW, STEADY)));
        check("...and so are the curve's, from the floor", apart(curvePath(d), recurrence(d, floor, STALE_SHADOW, STRUCK_NOW, STEADY)) == null,
                apart(curvePath(d), recurrence(d, floor, STALE_SHADOW, STRUCK_NOW, STEADY)));
        double[] drift = YieldCurve.expectedPath(dial, d::advisedPolicyRate, STRUCK_NOW, STEADY), driftCurve = YieldCurve.expectedPath(floor, d::advisedPolicyRate, STRUCK_NOW, STEADY);
        check("fixture (the call can fail): the DRIFT_MONTHS path from the same dial stands more than a step off the rule's in its first months",
                widest(first, drift) > DebtManager.RULE_STEP, String.format("%.5f apart at most", widest(first, drift)));
        d.setRuleShadow(ELSEWHERE);
        double[] again = d.expectedPolicyPath();
        check("the shadow moved, the pair as struck: the expected path is the new shadow's recurrence to the bit, so the cache keys on the shadow",
                apart(again, recurrence(d, dial, ELSEWHERE, STRUCK_NOW, STEADY)) == null, apart(again, recurrence(d, dial, ELSEWHERE, STRUCK_NOW, STEADY)));
        check("...and so is the curve's", apart(curvePath(d), recurrence(d, floor, ELSEWHERE, STRUCK_NOW, STEADY)) == null,
                apart(curvePath(d), recurrence(d, floor, ELSEWHERE, STRUCK_NOW, STEADY)));
        check("fixture: the two shadows' paths stand apart", widest(first, again) > DebtManager.RULE_STEP, String.format("%.5f apart at most", widest(first, again)));
        double[] bare = YieldCurve.ruledPath(dial, d::advisedPolicyRate, ELSEWHERE, DebtManager.RULE_CLOSE, STRUCK_NOW, STEADY), held = d.expectedPolicyPath();
        boolean whole = bare.length == held.length;
        for (int t = 0; whole && t < bare.length; t++) whole = bits(bare[t], held[t]);
        check("...and the held path is the bare YieldCurve.ruledPath() at every month of the horizon, to the bit", whole);

        quietly(() -> d.takeTheDial(dial));
        check("the player takes the dial where it stands (takeTheDial()), no strike: the rule no longer holds it, and the path is the hand's (DRIFT_MONTHS) to the bit",
                !d.ruleHoldsTheDial() && bits(d.getPolicyRate(), dial) && apart(d.expectedPolicyPath(), drift) == null, apart(d.expectedPolicyPath(), drift));
        check("...and so is the curve's", apart(curvePath(d), driftCurve) == null, apart(curvePath(d), driftCurve));
        d.setAutopilot(true);
        double[] fromDial = recurrence(d, dial, dial, STRUCK_NOW, STEADY);
        check("handed back to the autopilot, no strike: the rule holds the dial, its shadow the dial (the hand-over), and the path is its recurrence from the dial, to the bit",
                d.ruleHoldsTheDial() && Double.isNaN(d.heldRuleShadow()) && apart(d.expectedPolicyPath(), fromDial) == null, apart(d.expectedPolicyPath(), fromDial));
        check("...and so is the curve's", apart(curvePath(d), recurrence(d, floor, dial, STRUCK_NOW, STEADY)) == null, apart(curvePath(d), recurrence(d, floor, dial, STRUCK_NOW, STEADY)));
        check("fixture: ...which is not the hand's path", widest(d.expectedPolicyPath(), drift) > 1e-6);
        d.setAutopilot(false);
        check("the autopilot turned off, no strike: the hand's path again, to the bit", !d.ruleHoldsTheDial() && apart(d.expectedPolicyPath(), drift) == null, apart(d.expectedPolicyPath(), drift));
        d.setAutopilot(true);
        cityLets[0] = false;
        check("the autopilot on and the city no longer letting the rule hold the dial (a peg, gold, a band's currency aim, no year of prices): the hand's path, to the bit",
                d.isAutopilot() && !d.ruleHoldsTheDial() && apart(d.expectedPolicyPath(), drift) == null, apart(d.expectedPolicyPath(), drift));
        DebtManager none = new DebtManager();
        none.setInflationTarget(STEADY);
        none.setPolicyRate(HAND_DIAL);
        none.setAutopilot(true);
        none.strikeExpectations(STRUCK_NOW, STEADY);
        double[] noneDrift = YieldCurve.expectedPath(none.getPolicyRate(), none::advisedPolicyRate, STRUCK_NOW, STEADY);
        check("a bare manager handed no city has no prices for the rule to read: on the autopilot it prices the hand's path, as before ASH2",
                !none.ruleHoldsTheDial() && apart(none.expectedPolicyPath(), noneDrift) == null, apart(none.expectedPolicyPath(), noneDrift));
    }

    /** A newly based bare index at a faster pace: before its first rate the dial is untouched, and at it the dial moves no more than the bound. */
    static void theFirstRate() {
        double pace = .10;
        Bare b = new Bare(DebtManager.Strictness.STANDARD, DebtManager.NEUTRAL_RATE, pace);
        b.run(PriceIndex.SETTLING_MONTHS + PriceIndex.WINDOW, NONE);
        int first = b.firstRate;
        check("fixture: the index's first rate is the SETTLING_MONTHS + WINDOW-th month", first == PriceIndex.SETTLING_MONTHS + PriceIndex.WINDOW, "at the " + first + "-th");
        boolean untouched = true;
        for (int m = 1; m < first; m++) untouched &= bits(b.dial[m], DebtManager.NEUTRAL_RATE) && bits(b.shadow[m], b.dial[m]);
        check("before the first rate the rule is not asked: the dial is where it was, and the shadow is the dial", untouched);
        double jump = Math.abs(b.oldRule[first] - DebtManager.NEUTRAL_RATE);
        check("fixture (the finding, caused): the old rule at the first rate would jump the dial by more than twice the bound", jump > 2 * b.bound[first],
                String.format("the jump %.5f, the bound %.5f, the year's figure %.4f", jump, b.bound[first], b.headline[first]));
        check("the dial's move in the first month with hasRate() is no more than the bound", Math.abs(b.moved(first)) <= b.bound[first],
                String.format("moved %+.5f, the bound %.5f", b.moved(first), b.bound[first]));
    }

    /** Fixture: rent and luxury held flat, meals dearer a month, groceries from the month after the basing at their own rise. */
    static final double MEAL_RISE = 1.004, SHELF_RISE = 1.003, FLAT_RENT = 100, FLAT_LUXURY = 50, MEAL_BASE = 20, SHELF_BASE = 2;
    static final double RENT_SPEND = 3000, LUXURY_SPEND = 400, MEAL_SPEND = 800, SHELF_SPEND = 1500;

    /**
     * A basket based without groceries (rent, a luxury and meals bought) with every core price held flat: the groceries come a month after
     * the basing, join the basket a year later (PriceIndex.WEIGHT_MONTHS), and the basket is struck again REBASE_MONTHS after that. The
     * headline moves with meals and groceries throughout; the core, the flat prices, does not.
     */
    static void theCoreAcrossAJoinAndARebase() {
        PriceIndex px = new PriceIndex();
        int basedAt = -1, joined = -1, rebased = -1;
        double mealsWeight = 0, headlineAtJoin = 1, headlineAtRebase = 1;
        double worstCore = 0, worstRate = 0, joinJump = Double.NaN, rebaseJump = Double.NaN, before = 1;
        int last = PriceIndex.SETTLING_MONTHS + PriceIndex.WEIGHT_MONTHS + PriceIndex.REBASE_MONTHS + 3;
        for (int month = 1; month <= last; month++) {
            double[] p = new double[PriceIndex.COMPONENTS], s = new double[PriceIndex.COMPONENTS];
            p[PriceIndex.RENT] = FLAT_RENT;
            s[PriceIndex.RENT] = RENT_SPEND;
            p[PriceIndex.LUXURY] = FLAT_LUXURY;
            s[PriceIndex.LUXURY] = LUXURY_SPEND;
            p[PriceIndex.MEALS] = MEAL_BASE * Math.pow(MEAL_RISE, month);
            s[PriceIndex.MEALS] = MEAL_SPEND;
            if (month > PriceIndex.SETTLING_MONTHS) {
                p[PriceIndex.GROCERIES] = SHELF_BASE * Math.pow(SHELF_RISE, month);
                s[PriceIndex.GROCERIES] = SHELF_SPEND;
            }
            px.takeMonth(p, s, new double[PriceIndex.FEE_LINES], new double[PriceIndex.FEE_LINES], month);
            if (!px.isBased()) continue;
            if (basedAt < 0) { basedAt = month; mealsWeight = px.getWeight(PriceIndex.MEALS); }
            worstCore = Math.max(worstCore, Math.abs(px.getCoreIndex() - 1));
            if (px.hasCoreRate()) worstRate = Math.max(worstRate, Math.abs(px.coreInflation()));
            if (joined < 0 && px.getWeight(PriceIndex.GROCERIES) > 0) {
                joined = month;
                headlineAtJoin = px.getIndex();
                joinJump = Math.abs(px.getCoreIndex() - before);
            }
            if (joined > 0 && rebased < 0 && px.getLinkedMonth() != joined) {
                rebased = month;
                headlineAtRebase = px.getIndex();
                rebaseJump = Math.abs(px.getCoreIndex() - before);
            }
            before = px.getCoreIndex();
        }
        check("fixture: the basket is based without groceries, and they join it WEIGHT_MONTHS after the basing", basedAt == PriceIndex.SETTLING_MONTHS && joined == basedAt + PriceIndex.WEIGHT_MONTHS,
                String.format("based at %d, joined at %d", basedAt, joined));
        near("fixture: the headline stood off its link at the join by the meals' rise at their weight, so a core linked at the headline would have jumped", headlineAtJoin,
                1 + mealsWeight * (Math.pow(MEAL_RISE, PriceIndex.WEIGHT_MONTHS) - 1), 1e-9);
        near("the core's level is unchanged across the join: the flat prices' level, the month before and the month of the join", joinJump, 0, 1e-12);
        check("fixture: the basket is struck again REBASE_MONTHS after the join, the headline off its link again", rebased == joined + PriceIndex.REBASE_MONTHS && Math.abs(headlineAtRebase - 1) > Math.abs(headlineAtJoin - 1),
                String.format("rebased at %d, the headline %.4f", rebased, headlineAtRebase));
        near("the core's level is unchanged across the rebase at REBASE_MONTHS likewise", rebaseJump, 0, 1e-12);
        near("the core's level is the flat prices' level, 1, in every month from the basing to the end", worstCore, 0, 1e-12);
        check("...so the core's year is nothing in every month it has one, while the headline's year is the meals' and groceries' rise", worstRate <= 1e-12 && px.inflation() > 0 && px.hasCoreRate() && bits(px.ruleInflation(), px.coreInflation()),
                String.format("core %.3e, headline %.4f", worstRate, px.inflation()));
    }

    /** The town the sections 4 and 5 play: stood up as CentralBankCheck's towns are, on a scratch folder, and played to a year of prices. */
    static void theTownPlayed() {
        files = GameFiles.scratch("raterulecheck");
        town = new Game(files);
        quietly(() -> CentralBankCheck.standTheTown(town, 60));
        PriceIndex px = town.getPriceIndex();
        DebtManager dm = town.getDebtManager();
        int more = 0;
        while (!px.hasRate() && more < MOST_MONTHS) {
            play(town, townAudit);
            more++;
        }
        check("fixture: the town's price index is based and has a year of prices", px.isBased() && px.hasRate() && px.hasCoreRate(),
                String.format("month %d, %d more played", town.getMonth(), more));
        ForeignAccounts.Regime regime = town.getForeignAccounts().getRegime();
        if (regime == ForeignAccounts.Regime.PEG || regime == ForeignAccounts.Regime.GOLD) {
            quietly(() -> town.getForeignAccounts().setRegime(ForeignAccounts.Regime.FLOAT));
            out.println("   fixture: the town's regime was " + regime.words + " (pinRate left it there); set to float so the rule has the dial");
        }
        regime = town.getForeignAccounts().getRegime();
        check("fixture: the regime is neither a peg nor gold nor a band, so the inflation rule has the dial", regime != ForeignAccounts.Regime.PEG && regime != ForeignAccounts.Regime.GOLD && regime != ForeignAccounts.Regime.BAND,
                regime.words);

        dm.setInflationTarget(TOWN_TARGET);
        dm.setStrictness(TOWN_STRICTNESS);
        double rule = dm.advisedPolicyRate(px.ruleInflation());
        quietly(() -> dm.takeTheDial(Math.min(DebtManager.MAX_POLICY_RATE, rule + OFF_RULE)));
        check("fixture: the player's hand put the dial over the rule's rate, so the rule has a gap to close", !dm.isAutopilot() && dm.getPolicyRate() > rule,
                String.format("dial %.4f, the rule %.4f", dm.getPolicyRate(), rule));
        dm.setAutopilot(true);
        check("fixture: handed back to the rule, its shadow is the dial", bits(dm.getRuleShadow(), dm.getPolicyRate()));

        int differ = 0, overBound = 0, dialMoves = 0, shadowApart = 0, pathOff = 0, driftOff = 0;
        String first = null, firstPath = null;
        for (int i = 1; i <= RULED_MONTHS; i++) {
            DebtManager d = town.getDebtManager();
            double dial0 = d.getPolicyRate(), shadow0 = d.getRuleShadow(), inflation = px.ruleInflation(), target = d.getInflationTarget();
            double neutral0 = d.getNeutralEstimate();   // ASH2-N: the snapshot carries the town's own neutral
            double yearInflation = px.inflation();
            int inflationRun0 = d.getNeutralInflationRun();
            double trend0 = d.getUnemploymentTrend(), unemployment0 = town.getPopulationManager().getUnemploymentRate();
            DebtManager.Strictness strictness = d.getStrictness();
            play(town, townAudit);
            d = town.getDebtManager();
            DebtManager bare = new DebtManager();
            bare.setPolicyRate(dial0);
            bare.setAutopilot(true);
            bare.setRuleShadow(shadow0);
            bare.setInflationTarget(target);
            bare.setStrictness(strictness);
            bare.setNeutralEstimate(neutral0);
            bare.setUnemploymentTrend(trend0);
            bare.readLabour(unemployment0);   // the same pre-month labour evidence Game gives its rule, before learning
            bare.setNeutralInflationRun(inflationRun0);
            bare.ruleMonth(inflation, 0, yearInflation);
            boolean same = bits(bare.getPolicyRate(), d.getPolicyRate()) && bits(bare.getRuleShadow(), d.getRuleShadow())
                    && bits(bare.getNeutralEstimate(), d.getNeutralEstimate()) && bare.getNeutralInflationRun() == d.getNeutralInflationRun()
                    && bits(bare.getUnemploymentTrend(), d.getUnemploymentTrend()) && bits(bare.getLabourGap(), d.getLabourGap());
            if (!same) {
                differ++;
                if (first == null) first = String.format("month %d: the town's dial %.8f shadow %.8f neutral %.10f, the bare rule's dial %.8f shadow %.8f neutral %.10f", town.getMonth(), d.getPolicyRate(), d.getRuleShadow(),
                        d.getNeutralEstimate(), bare.getPolicyRate(), bare.getRuleShadow(), bare.getNeutralEstimate());
            }
            double bound = DebtManager.RULE_CLOSE * Math.abs(bare.advisedPolicyRate(inflation) - shadow0) + DebtManager.RULE_STEP + 1e-12;
            if (Math.abs(d.getPolicyRate() - dial0) > bound) overBound++;
            if (d.getPolicyRate() != dial0) dialMoves++;
            if (Math.abs(d.getRuleShadow() - d.getPolicyRate()) > 1e-6) shadowApart++;
            // ASH2-A: the market's path is the rule's recurrence from the shadow the month's rule left, struck at the month's top.
            double[] path = d.expectedPolicyPath();
            double[] rec = recurrence(d, d.getPolicyRate(), d.getRuleShadow(), d.getStruckInflation(), d.getStruckExpected());
            String off = d.ruleHoldsTheDial() ? apart(path, rec) : "the rule does not hold the dial (ruleHoldsTheDial())";
            if (off != null) {
                pathOff++;
                if (firstPath == null) firstPath = "month " + town.getMonth() + ": " + off;
            }
            if (widest(path, YieldCurve.expectedPath(d.getPolicyRate(), d::advisedPolicyRate, d.getStruckInflation(), d.getStruckExpected())) > 1e-4) driftOff++;
            out.printf("   m%d: core %.3f%%, headline %.3f%%, dial %.4f%%, shadow %.4f%%%n", town.getMonth(), px.coreInflation() * 100, px.inflation() * 100,
                    d.getPolicyRate() * 100, d.getRuleShadow() * 100);
        }
        check("the town's dial, shadow, neutral, labour trend and gap after each of " + RULED_MONTHS + " months are a bare DebtManager's ruleMonth(that month's snapshot) to the bit, every month", differ == 0, first);
        check("...and the town's dial moved no more than the bound in any of them", overBound == 0, overBound + " months over");
        check("fixture: the rule was exercised: the dial moved in more than one month, and the shadow stood apart from it in most", dialMoves > 1 && shadowApart > RULED_MONTHS / 2,
                String.format("the dial moved in %d months, the shadow apart in %d of %d", dialMoves, shadowApart, RULED_MONTHS));
        check("under the autopilot the town's expected path, every month, is the rule's recurrence from its shadow for the first " + PATH_MONTHS + " months, to the bit (ASH2-A)",
                pathOff == 0, firstPath);
        check("fixture (the call can fail): in most of those months the DRIFT_MONTHS path stands apart from it", driftOff > RULED_MONTHS / 2,
                String.format("%d of %d months apart", driftOff, RULED_MONTHS));

        // The hand back on the dial: the shadow is the dial.
        quietly(() -> dm.takeTheDial(dm.getPolicyRate()));
        double held = dm.getPolicyRate();
        boolean followed = true, stayed = true, handPath = true;
        for (int i = 1; i <= HAND_MONTHS; i++) {
            play(town, townAudit);
            followed &= bits(dm.getRuleShadow(), dm.getPolicyRate());
            stayed &= bits(dm.getPolicyRate(), held);
            handPath &= !dm.ruleHoldsTheDial() && apart(dm.expectedPolicyPath(),
                    YieldCurve.expectedPath(dm.getPolicyRate(), dm::advisedPolicyRate, dm.getStruckInflation(), dm.getStruckExpected())) == null;
            out.printf("   m%d: core %.3f%%, headline %.3f%%, dial %.4f%%, shadow %.4f%% (the player's hand)%n", town.getMonth(), px.coreInflation() * 100, px.inflation() * 100,
                    dm.getPolicyRate() * 100, dm.getRuleShadow() * 100);
        }
        check("fixture: the player's hand turned the rule off and holds the dial where it left it", !dm.isAutopilot() && stayed);
        check("with the autopilot off for " + HAND_MONTHS + " months the shadow is the dial after every month", followed);
        check("...and the town's expected path is the hand's (DRIFT_MONTHS) after every one, to the bit", handPath);
    }

    /* ============================ 5. the save ============================ */

    static void sectionFive() throws Exception {
        section(5, "the save: the shadow and the core come back to the bit; a save from before ASH2 starts the shadow at the dial and reads the headline");
        DebtManager dm = town.getDebtManager();
        PriceIndex px = town.getPriceIndex();
        double rule = dm.advisedPolicyRate(px.ruleInflation());
        quietly(() -> dm.takeTheDial(Math.min(DebtManager.MAX_POLICY_RATE, rule + OFF_RULE)));
        dm.setAutopilot(true);
        int months = 0;
        while (!(Math.abs(dm.getRuleShadow() - dm.getPolicyRate()) > 1e-6) && months < MOST_MONTHS) {
            play(town, townAudit);
            months++;
        }
        check("fixture: the rule has the dial again and its shadow stands apart from it by more than a millionth", dm.isAutopilot() && Math.abs(dm.getRuleShadow() - dm.getPolicyRate()) > 1e-6,
                String.format("dial %.6f, shadow %.6f, after %d months", dm.getPolicyRate(), dm.getRuleShadow(), months));
        savedDial = dm.getPolicyRate();
        savedShadow = dm.getRuleShadow();
        savedHeadline = px.inflation();
        quietly(() -> town.saveGame(SLOT, "the rate rule's shadow"));
        town.awaitSaves();
        theSavedRule();
        anOldSave();
        theBareIndexSaved();
        theFollowedShadowSaved();
        theHandChangedAndSaved();
        endSection(5);
    }

    /**
     * A save made while the rule does not hold the dial carries the shadow that month left, the dial less the currency's term in it, so a
     * reload's next ruled month starts where the unbroken game's does; one made after a hand-over, before the rule's first month, carries
     * none, and reads as the dial.
     */
    static void theFollowedShadowSaved() {
        DebtManager d = new DebtManager();
        d.setAutopilot(true);
        d.setAim(DebtManager.Aim.CURRENCY);
        d.setPolicyRate(d.currencyRate(OLD_TERM / DebtManager.CURRENCY_WEIGHT));
        d.setRuleShadow(STALE_SHADOW);
        d.followDial(d.currencyTermInDial());
        DataSave s = new DataSave();
        s.setPolicyRuleShadow(d.heldRuleShadow());
        check("a save made while a currency aim holds the dial carries the dial less its term (policyRuleShadow), not a stale shadow",
                s.getPolicyRuleShadow() != null && bits(s.getPolicyRuleShadow(), d.getPolicyRate() - d.currencyTermInDial()) && !bits(s.getPolicyRuleShadow(), STALE_SHADOW),
                String.valueOf(s.getPolicyRuleShadow()));
        DebtManager h = new DebtManager();
        h.setPolicyRate(HAND_DIAL);
        h.setRuleShadow(STALE_SHADOW);
        h.setAutopilot(true);
        DataSave t = new DataSave();
        t.setPolicyRuleShadow(h.heldRuleShadow());
        check("a save made after a hand-over, before the rule's first month, carries no shadow (heldRuleShadow() NaN, policyRuleShadow null), and the shadow reads as the dial",
                Double.isNaN(h.heldRuleShadow()) && t.getPolicyRuleShadow() == null && bits(h.getRuleShadow(), HAND_DIAL));
    }

    /** A fresh Game on the same files loads the slot: the shadow, the dial and the core come back, and a month played on both gives the same again. */
    static void theSavedRule() throws Exception {
        DebtManager dm = town.getDebtManager();
        PriceIndex px = town.getPriceIndex();
        JsonObject json = JsonParser.parseString(Files.readString(files.saveFile(SLOT))).getAsJsonObject();
        check("fixture: the save carries the shadow under policyRuleShadow and the price index's array whole, with the core's tail",
                json.has("policyRuleShadow") && bits(json.get("policyRuleShadow").getAsDouble(), savedShadow) && json.getAsJsonArray("priceIndex").size() == px.toSaveArray().length
                        && px.toSaveArray().length > PriceIndex.CORE_TAIL);
        Game back = new Game(files);
        quietly(() -> back.loadGameSave(SLOT));
        DebtManager bd = back.getDebtManager();
        PriceIndex bp = back.getPriceIndex();
        check("the shadow comes back from the save to the bit", bits(bd.getRuleShadow(), dm.getRuleShadow()), String.format("%.12f against %.12f", bd.getRuleShadow(), dm.getRuleShadow()));
        check("the dial comes back to the bit", bits(bd.getPolicyRate(), dm.getPolicyRate()) && bits(bd.getPolicyRate(), savedDial), String.format("%.12f", bd.getPolicyRate()));
        check("coreInflation() comes back to the bit", bits(bp.coreInflation(), px.coreInflation()), String.format("%.12f against %.12f", bp.coreInflation(), px.coreInflation()));
        check("getCoreIndex() comes back to the bit", bits(bp.getCoreIndex(), px.getCoreIndex()), String.format("%.12f against %.12f", bp.getCoreIndex(), px.getCoreIndex()));
        check("hasCoreRate() comes back, and the rule still reads the core", bp.hasCoreRate() == px.hasCoreRate() && bp.hasCoreRate() && bits(bp.ruleInflation(), bp.coreInflation()));
        check("the rule's other settings come back: the autopilot, the target and the strictness", bd.isAutopilot() == dm.isAutopilot() && bits(bd.getInflationTarget(), dm.getInflationTarget())
                && bd.getStrictness() == dm.getStrictness());
        play(town, townAudit);
        play(back, reloadedAudit);
        check("one month played on both gives the same dial to the bit", bits(bd.getPolicyRate(), town.getDebtManager().getPolicyRate()),
                String.format("%.12f against %.12f", bd.getPolicyRate(), town.getDebtManager().getPolicyRate()));
        check("...the same shadow", bits(bd.getRuleShadow(), town.getDebtManager().getRuleShadow()), String.format("%.12f against %.12f", bd.getRuleShadow(), town.getDebtManager().getRuleShadow()));
        check("...and the same core, its year and its level", bits(bp.coreInflation(), px.coreInflation()) && bits(bp.getCoreIndex(), px.getCoreIndex()),
                String.format("%.12f against %.12f, level %.12f against %.12f", bp.coreInflation(), px.coreInflation(), bp.getCoreIndex(), px.getCoreIndex()));
    }

    /** The town saved to the slot as it stands and loaded on a fresh game on the same files. */
    static Game savedAndLoaded(String label) throws Exception {
        quietly(() -> town.saveGame(SLOT, label));
        town.awaitSaves();
        Game g = new Game(files);
        quietly(() -> g.loadGameSave(SLOT));
        return g;
    }

    /**
     * REV-ASH2's second look: who holds the dial, changed in the town with no month and no strike between, and across a save and reload.
     * The town on the rule (its path the rule's recurrence from its shadow): the player takes the dial where it stands, and the path is the
     * hand's at once; saved and loaded on a fresh game, the hand's to the bit. Handed back: the rule's path from the dial at once; saved and
     * loaded, the same to the bit.
     */
    static void theHandChangedAndSaved() throws Exception {
        DebtManager dm = town.getDebtManager();
        double dial = dm.getPolicyRate(), now = dm.getStruckInflation(), settle = dm.getStruckExpected();
        check("fixture: the town's rule holds the dial, struck, its shadow off the dial", dm.isAutopilot() && dm.ruleHoldsTheDial() && dm.isStruck()
                && Math.abs(dm.getRuleShadow() - dial) > 1e-6, String.format("dial %.6f, shadow %.6f", dial, dm.getRuleShadow()));
        check("fixture: the town's path is the rule's recurrence from its shadow (read, so it is held)",
                apart(dm.expectedPolicyPath(), recurrence(dm, dial, dm.getRuleShadow(), now, settle)) == null);
        quietly(() -> dm.takeTheDial(dial));
        double[] hand = YieldCurve.expectedPath(dial, dm::advisedPolicyRate, now, settle);
        check("the player takes the town's dial where it stands, no month and no strike: the path is the hand's at once, to the bit",
                !dm.ruleHoldsTheDial() && bits(dm.getPolicyRate(), dial) && bits(dm.getStruckInflation(), now) && apart(dm.expectedPolicyPath(), hand) == null,
                apart(dm.expectedPolicyPath(), hand));
        Game taken = savedAndLoaded("the hand taken");
        DebtManager td = taken.getDebtManager();
        check("...saved and loaded on a fresh game: the hand on the dial, and the hand's path to the bit, the town's own",
                !td.isAutopilot() && !td.ruleHoldsTheDial() && apart(td.expectedPolicyPath(), hand) == null && apart(td.expectedPolicyPath(), dm.expectedPolicyPath()) == null,
                apart(td.expectedPolicyPath(), hand));
        quietly(() -> dm.setAutopilot(true));
        double[] ruled = recurrence(dm, dial, dial, now, settle);
        check("handed back, no month and no strike: the rule holds the dial from the dial (the hand-over's shadow), its path at once, to the bit",
                dm.ruleHoldsTheDial() && Double.isNaN(dm.heldRuleShadow()) && apart(dm.expectedPolicyPath(), ruled) == null, apart(dm.expectedPolicyPath(), ruled));
        check("fixture: ...which is not the hand's path", widest(dm.expectedPolicyPath(), hand) > 1e-6);
        Game handed = savedAndLoaded("handed back");
        DebtManager hd = handed.getDebtManager();
        check("...saved and loaded on a fresh game: the rule on the dial from the dial, and its path to the bit, the town's own",
                hd.ruleHoldsTheDial() && Double.isNaN(hd.heldRuleShadow()) && apart(hd.expectedPolicyPath(), ruled) == null && apart(hd.expectedPolicyPath(), dm.expectedPolicyPath()) == null,
                apart(hd.expectedPolicyPath(), ruled));
    }

    /** The slot's files copied to another scratch folder, so a case can rewrite them without touching the save. */
    static GameFiles copiedTo(String label) throws java.io.IOException {
        GameFiles to = GameFiles.scratch(label);
        Files.createDirectories(to.savesDirectory());
        for (Path p : new Path[] { files.saveFile(SLOT), files.historyFile(SLOT), files.mapFile(SLOT) }) {
            if (Files.exists(p)) Files.copy(p, to.savesDirectory().resolve(p.getFileName()), StandardCopyOption.REPLACE_EXISTING);
        }
        return to;
    }

    /** A save from before ASH2: no shadow, the price index's array without the core's tail. */
    static void anOldSave() throws Exception {
        GameFiles old = copiedTo("raterulecheck-before");
        Path file = old.saveFile(SLOT);
        JsonObject json = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
        JsonArray ring = json.getAsJsonArray("priceIndex");
        int whole = ring.size();
        check("fixture: the copied save carries the shadow and the price index's array with the core's tail", json.has("policyRuleShadow") && whole > PriceIndex.CORE_TAIL);
        json.remove("policyRuleShadow");
        for (int i = 0; i < PriceIndex.CORE_TAIL; i++) ring.remove(ring.size() - 1);
        check("fixture: the old save has no shadow, and the price index's array is CORE_TAIL slots shorter", !json.has("policyRuleShadow") && ring.size() == whole - PriceIndex.CORE_TAIL);
        Files.writeString(file, json.toString());

        Game was = new Game(old);
        quietly(() -> was.loadGameSave(SLOT));
        DebtManager d = was.getDebtManager();
        PriceIndex p = was.getPriceIndex();
        check("a save from before ASH2 loads with the dial it saved, the autopilot still on", bits(d.getPolicyRate(), savedDial) && d.isAutopilot(), String.format("%.6f against %.6f", d.getPolicyRate(), savedDial));
        check("...its shadow is the loaded dial", bits(d.getRuleShadow(), d.getPolicyRate()), String.format("shadow %.12f, dial %.12f", d.getRuleShadow(), d.getPolicyRate()));
        check("...the core has no year of its own, so the rule reads the headline's: ruleInflation() equals inflation() to the bit",
                !p.hasCoreRate() && p.hasRate() && bits(p.ruleInflation(), p.inflation()), String.format("%.12f against %.12f", p.ruleInflation(), p.inflation()));
        check("...and the headline's year is the saved city's, the array's ring intact", bits(p.inflation(), savedHeadline),String.format("%.12f", p.inflation()));

        // REV-ASH2 P1-1: the same save loaded into a game already playing (loadGame() on an initialised game reads the save into the
        // managers it has, no rebuild), its autopilot on and a shadow of its own.
        // MED2: the played city's dial can stand at STALE_SHADOW itself (0.12 on MED2's path), so the shadow the game holds is
        // ELSEWHERE then: a shadow of its own, apart from the dial, is the fixture's to cause, whichever dial the city saved.
        double own = bits(savedDial, STALE_SHADOW) ? ELSEWHERE : STALE_SHADOW;
        Game warm = new Game(old);
        quietly(() -> warm.loadGameSave(SLOT));
        warm.getDebtManager().setRuleShadow(own);
        DebtManager playing = warm.getDebtManager();
        check("fixture: a game already playing, the autopilot on, holds a shadow of its own apart from the dial",
                playing.isAutopilot() && bits(playing.heldRuleShadow(), own) && !bits(own, playing.getPolicyRate()),
                String.format("held %.6f, the dial %.6f", playing.heldRuleShadow(), playing.getPolicyRate()));
        quietly(() -> warm.loadGame(SLOT));
        DebtManager w = warm.getDebtManager();
        check("fixture: loadGame() on the initialised game kept its managers: the same DebtManager read the save", w == playing);
        check("loaded into it, the save from before ASH2 leaves the shadow the loaded dial, not the one the game held (heldRuleShadow() NaN)",
                Double.isNaN(w.heldRuleShadow()) && bits(w.getRuleShadow(), w.getPolicyRate()) && bits(w.getPolicyRate(), savedDial),
                String.format("held %.12f, the dial %.12f", w.heldRuleShadow(), w.getPolicyRate()));

        double dial0 = d.getPolicyRate(), shadow0 = d.getRuleShadow(), inflation = p.ruleInflation();
        double bound = DebtManager.RULE_CLOSE * Math.abs(d.advisedPolicyRate(inflation) - shadow0) + DebtManager.RULE_STEP + 1e-12;
        double jump = Math.abs(d.advisedPolicyRate(inflation) - dial0);
        check("fixture (the finding, caused): the old rule would jump this save's dial in its first month by more than twice the bound", jump > 2 * bound, String.format("the jump %.5f, the bound %.5f", jump, bound));
        play(was, reloadedAudit);
        check("its first month moves the dial no more than the bound", Math.abs(d.getPolicyRate() - dial0) <= bound, String.format("moved %+.6f, the bound %.6f", d.getPolicyRate() - dial0, bound));
        play(warm, reloadedAudit);
        check("...and the warm load's first month is the cold load's to the bit: the dial and the shadow", bits(w.getPolicyRate(), d.getPolicyRate()) && bits(w.getRuleShadow(), d.getRuleShadow()),
                String.format("dial %.12f against %.12f, shadow %.12f against %.12f", w.getPolicyRate(), d.getPolicyRate(), w.getRuleShadow(), d.getRuleShadow()));
        check("...the core has begun its year, and the rule still reads the headline's until it has one", !p.hasCoreRate() && bits(p.ruleInflation(), p.inflation()));
    }

    /** A bare index restored from its array, whole and less CORE_TAIL. */
    static void theBareIndexSaved() {
        Bare b = new Bare(DebtManager.Strictness.STANDARD, START_DIAL, STEADY);
        b.run(SETTLED, NONE);
        double[] array = b.px.toSaveArray();
        PriceIndex whole = new PriceIndex();
        whole.restore(array);
        check("a bare index restored from its whole array has the core's year, level and rate to the bit", whole.hasCoreRate() && bits(whole.coreInflation(), b.px.coreInflation())
                && bits(whole.getCoreIndex(), b.px.getCoreIndex()) && bits(whole.ruleInflation(), b.px.ruleInflation()));
        PriceIndex older = new PriceIndex();
        older.restore(Arrays.copyOf(array, array.length - PriceIndex.CORE_TAIL));
        check("fixture: the array less CORE_TAIL restores as a based index with a headline year of its own", older.isBased() && older.hasRate() && !older.isLinkPending() && bits(older.inflation(), b.px.inflation()),
                String.format("%.12f against %.12f", older.inflation(), b.px.inflation()));
        check("a bare index restored from its array less CORE_TAIL has no core rate, and ruleInflation() equals inflation() to the bit", !older.hasCoreRate() && bits(older.ruleInflation(), older.inflation()));
        int fed = 0;
        boolean notBefore = true;
        for (int m = SETTLED + 1; fed < PriceIndex.WINDOW + 1; m++) {
            double level = Math.pow(G, m);
            double[] prices = new double[PriceIndex.COMPONENTS], fees = new double[PriceIndex.FEE_LINES];
            for (int k = 0; k < PriceIndex.COMPONENTS; k++) prices[k] = PRICE[k] * level;
            for (int j = 0; j < PriceIndex.FEE_LINES; j++) fees[j] = FEE[j] * level;
            older.takeMonth(prices, SPEND, fees, FEE_SPEND, m);
            fed++;
            if (fed <= PriceIndex.WINDOW) notBefore &= !older.hasCoreRate() && bits(older.ruleInflation(), older.inflation());
        }
        check("...and after WINDOW months more it still has none, reading the headline each month", notBefore);
        check("...and after WINDOW + 1 months more fed it has one", older.hasCoreRate());
        near("...and that core's year is the steady path's", older.coreInflation(), STEADY, 1e-12);
    }

    /* ============================ 6. the lean on the rule's path (ASH2-H) ============================ */

    /** Fixture: the pace of the sustained miss: a year's prices up this much while the bare rules hold STEADY, four points over. */
    static final double LEAN_PACE = .06;

    /** The most of the trust main's measure takes from the smoothed rule's dial that the measure on the rule's path may take: a tenth. */
    static final double LEAN_SHARE = .1;

    /** Months the town is played with the rule closing from the neutral rate on a target under its inflation. */
    static final int LEAN_MONTHS = 12;

    /** Fixture: the months of the stricter rules' miss from neutral: a year. */
    static final int LEAN_YEAR = 12;

    /** The lean as Expectations.takeMonth() strikes it, written out: how far from neutral toward `rule` the rate stands when the advice fights the miss. */
    static double leanOf(double smoothed, double target, double policy, double neutral, double rule) {
        double leaning = 0;
        if (smoothed > target && rule > neutral) leaning = (policy - neutral) / (rule - neutral);
        else if (smoothed < target && rule < neutral) leaning = (neutral - policy) / (neutral - rule);
        return Math.max(0, Math.min(1, leaning));
    }

    /** A bare index on the LEAN_PACE path with the rule taking the dial from the neutral rate at its first rate, the city letting it hold the dial once there is a year of prices (as Game's rule source does). */
    static Bare missing(DebtManager.Strictness s) {
        Bare b = new Bare(s, DebtManager.NEUTRAL_RATE, LEAN_PACE);
        b.dm.setRuleSource(b.px::hasRate);
        return b;
    }

    static void sectionSix() {
        section(6, "the lean on the rule's path: a smoothed dial is not read as a bank that does not lean (ASH2-H)");

        // A sustained miss: the core and the headline at LEAN_PACE against STEADY, the rule closing on it from neutral.
        Bare std = missing(DebtManager.Strictness.STANDARD), loose = missing(DebtManager.Strictness.LOOSE);
        Expectations onRule = new Expectations(), onPath = new Expectations(), onWhole = new Expectations(), loosePath = new Expectations();
        int pathMonths = 0, notShadow = 0, looseOff = 0, fought = 0;
        double leanPath = 0, leanWhole = 0, leanLoose = 0, worstLoose = 0;
        String firstNot = null;
        while (std.month < SETTLED) {
            std.next(NONE);
            loose.next(NONE);
            DebtManager d = std.dm, l = loose.dm;
            double pi = std.px.hasRate() ? std.px.ruleInflation() : STEADY, piL = loose.px.hasRate() ? loose.px.ruleInflation() : STEADY;
            double whole = d.holdingRate(pi), path = d.holdingPath(pi), neutral = d.neutralRate();
            onRule.takeMonth(std.px, STEADY, std.px.hasRate() ? whole : d.getPolicyRate(), neutral, whole);   // a bank on the Standard rule's own rate, whole
            onPath.takeMonth(std.px, STEADY, d.getPolicyRate(), neutral, path);
            onWhole.takeMonth(std.px, STEADY, d.getPolicyRate(), neutral, whole);                            // main's measure of the same dial
            loosePath.takeMonth(loose.px, STEADY, l.getPolicyRate(), l.neutralRate(), l.holdingPath(piL));
            if (!d.ruleHoldsTheDial()) continue;
            pathMonths++;
            if (!bits(path, d.getRuleShadow())) {
                notShadow++;
                if (firstNot == null) firstNot = String.format("month %d: %.17f against the shadow %.17f", std.month, path, d.getRuleShadow());
            }
            // Loose: the Standard advice closed by the share of the way its own shadow has come toward its own advice.
            double nL = l.neutralRate(), closedL = (l.getRuleShadow() - nL) / (l.advisedPolicyRate(piL) - nL);
            double off = (l.holdingPath(piL) - nL) - closedL * (l.holdingRate(piL) - nL);
            if (!(closedL >= 0 && closedL <= 1)) looseOff++;
            worstLoose = Math.max(worstLoose, Math.abs(off));
            if (!(Math.abs(off) <= 1e-12)) looseOff++;
            if (onPath.getSmoothedInflation() > STEADY + Expectations.TOLERANCE) {
                fought++;
                leanPath += onPath.getLean();
                leanWhole += onWhole.getLean();
                leanLoose += loosePath.getLean();
            }
        }
        double perPath = leanPath / Math.max(1, fought), perWhole = leanWhole / Math.max(1, fought), perLoose = leanLoose / Math.max(1, fought);
        out.printf("   %d months on the rule, %d with the miss over the tolerance; the lean averages %.4f on the path, %.4f against the whole advice (main's), %.4f at Loose on its path%n",
                pathMonths, fought, perPath, perWhole, perLoose);
        out.printf("   credibility after %d months: %.6f on the Standard rule's own rate, %.6f the smoothed dial on its path, %.6f against the whole advice, %.6f at Loose on its path%n",
                SETTLED, onRule.getCredibility(), onPath.getCredibility(), onWhole.getCredibility(), loosePath.getCredibility());
        check("fixture: the rule held the dial once there was a year of prices, and the miss stood over the tolerance in most of its months", pathMonths > 0 && fought > pathMonths / 2,
                String.format("%d months held, %d over", pathMonths, fought));
        check("at Standard, while the rule holds the dial, holding the target on its path is the rule's shadow, to the bit, every month (it closes from neutral)", notShadow == 0, firstNot);
        check("at Loose, the path is the Standard advice closed by the share of the way its shadow has come toward its own, every month", looseOff == 0, String.format("the worst %.3e", worstLoose));
        double mainLoss = onRule.getCredibility() - onWhole.getCredibility(), pathLoss = onRule.getCredibility() - onPath.getCredibility();
        check("the proof can fail: main's measure, the smoothed dial against the Standard rule's whole advice, takes trust the rule's own rate keeps",
                mainLoss > 0 && perWhole < perPath, String.format("%.6f lost", mainLoss));
        check("measured on the rule's path, the smoothed dial keeps the trust the rule's own rate keeps: it loses under a LEAN_SHARE of what main's measure takes",
                pathLoss <= LEAN_SHARE * mainLoss, String.format("%.6f against %.6f", pathLoss, LEAN_SHARE * mainLoss));
        check("a looser rule still leans less: at Loose on its path, the lean averages under the Standard's and credibility ends under it",
                perLoose < perPath && loosePath.getCredibility() < onPath.getCredibility(),
                String.format("lean %.4f against %.4f, credibility %.6f against %.6f", perLoose, perPath, loosePath.getCredibility(), onPath.getCredibility()));

        // A STRICTER RULE (REV-ASH2): a year of the same miss from neutral, the bank's own shadow closing on more than the Standard asks.
        // The offset form (29e4fb82e) put the path under neutral while the shadow was nearer neutral than the stricter rule's excess.
        DebtManager.Strictness[] stricter = { DebtManager.Strictness.STANDARD, DebtManager.Strictness.STRICT, DebtManager.Strictness.VERY_STRICT };
        double[][] leans = new double[stricter.length][LEAN_YEAR + 1];
        double[] creds = new double[stricter.length], firstPath = new double[stricter.length], firstShadow = new double[stricter.length];
        double neutralNow = 0;
        for (int k = 0; k < stricter.length; k++) {
            DebtManager d = new DebtManager();
            d.setInflationTarget(STEADY);
            d.setStrictness(stricter[k]);
            d.setPolicyRate(DebtManager.NEUTRAL_RATE);
            d.setAutopilot(true);   // handed over at neutral: the shadow starts at the dial
            d.setRuleSource(() -> true);
            neutralNow = d.neutralRate();
            Expectations x = new Expectations();
            for (int m = 1; m <= LEAN_YEAR; m++) {
                d.ruleMonth(LEAN_PACE, 0);
                x.takeMonth(std.px, STEADY, d.getPolicyRate(), d.neutralRate(), d.holdingPath(LEAN_PACE));   // std's index reads LEAN_PACE
                leans[k][m] = x.getLean();
                if (m == 1) { firstPath[k] = d.holdingPath(LEAN_PACE); firstShadow[k] = d.getRuleShadow(); }
            }
            creds[k] = x.getCredibility();
        }
        out.printf("   a year at %.0f%% against %.0f%% from neutral: credibility %.6f Standard, %.6f Strict, %.6f Very strict; Very strict's first shadow %.5f, its path %.5f, neutral %.5f%n",
                LEAN_PACE * 100, STEADY * 100, creds[0], creds[1], creds[2], firstShadow[2], firstPath[2], neutralNow);
        for (int k = 1; k < stricter.length; k++) {
            int under = 0;
            String firstUnder = null;
            for (int m = 1; m <= LEAN_YEAR; m++) if (leans[k][m] < leans[0][m] - 1e-12) {
                under++;
                if (firstUnder == null) firstUnder = String.format("month %d: %.4f against the Standard's %.4f", m, leans[k][m], leans[0][m]);
            }
            check("at " + stricter[k].words + ", in each month of a year's miss from neutral, the lean on its path is never under the Standard's", under == 0, firstUnder);
            check("...and its credibility after the year is at least the Standard's", creds[k] >= creds[0] - 1e-12, String.format("%.6f against %.6f", creds[k], creds[0]));
        }
        check("Very strict's first month (REV-ASH2's case): its path stands over neutral and its lean is whole", firstPath[2] > neutralNow && leans[2][1] == 1,
                String.format("the path %.5f, the lean %.4f", firstPath[2], leans[2][1]));

        // Who holds the dial: off the rule, the path is the whole advice.
        DebtManager hand = new DebtManager();
        hand.setInflationTarget(STEADY);
        hand.setStrictness(DebtManager.Strictness.LOOSE);
        hand.setPolicyRate(START_DIAL);
        hand.setAutopilot(true);
        hand.setRuleSource(() -> true);
        hand.setRuleShadow(DebtManager.NEUTRAL_RATE);
        boolean heldApart = !bits(hand.holdingPath(LEAN_PACE), hand.holdingRate(LEAN_PACE));
        hand.setRuleSource(() -> false);
        boolean peg = bits(hand.holdingPath(LEAN_PACE), hand.holdingRate(LEAN_PACE));
        hand.setRuleSource(() -> true);
        quietly(() -> hand.takeTheDial(START_DIAL));
        boolean taken = !hand.ruleHoldsTheDial() && bits(hand.holdingPath(LEAN_PACE), hand.holdingRate(LEAN_PACE));
        check("fixture: with the rule on the dial and its shadow at neutral, the path stands apart from the whole advice", heldApart);
        check("the city not letting the rule hold the dial (a peg, gold, a band's currency aim): the path is holdingRate() itself, to the bit", peg);
        check("the player's hand on the dial: the path is holdingRate() itself, to the bit", taken);

        // THE GAME: the town's own month strikes its lean against the path.
        Game g = town;
        DebtManager dm = g.getDebtManager();
        PriceIndex px = g.getPriceIndex();
        double target = DebtManager.MIN_INFLATION_TARGET;   // the lowest the bank allows: a young town's inflation falls fast, and stays over it all the months
        dm.setInflationTarget(target);
        dm.setStrictness(DebtManager.Strictness.STANDARD);   // a stricter rule passes the Standard advice in a few months, and both leans are then whole
        quietly(() -> dm.takeTheDial(dm.neutralRate()));     // at the new target's neutral, so the rule has the whole gap to close
        dm.setAutopilot(true);
        double pi0 = px.ruleInflation();
        check("fixture: the town's hand put the dial at neutral, at Standard under the lowest target, and handed it back: the rule holds it, the advice over it by more than a step",
                dm.ruleHoldsTheDial() && dm.holdingRate(pi0) - dm.getPolicyRate() > DebtManager.RULE_STEP,
                String.format("dial %.4f, the advice %.4f, the target %.4f", dm.getPolicyRate(), dm.holdingRate(pi0), target));
        int differ = 0, apart = 0, fought2 = 0;
        String first = null;
        for (int i = 1; i <= LEAN_MONTHS; i++) {
            play(g, townAudit);
            DebtManager d = g.getDebtManager();
            Expectations x = g.getExpectations();
            double t = d.getInflationTarget(), pi = px.hasRate() ? px.ruleInflation() : t;
            double onItsPath = leanOf(x.getSmoothedInflation(), t, d.getPolicyRate(), d.neutralRate(), d.holdingPath(pi));
            double onTheWhole = leanOf(x.getSmoothedInflation(), t, d.getPolicyRate(), d.neutralRate(), d.holdingRate(pi));
            if (!bits(x.getLean(), onItsPath)) {
                differ++;
                if (first == null) first = String.format("month %d: the lean %.17f, on the path %.17f, against the whole %.17f", g.getMonth(), x.getLean(), onItsPath, onTheWhole);
            }
            if (Math.abs(onItsPath - onTheWhole) > 1e-9) apart++;
            if (x.getSmoothedInflation() > t) fought2++;
        }
        check("fixture: the miss was fought in every one of those months: the town's inflation stayed over the target", fought2 == LEAN_MONTHS, fought2 + " of " + LEAN_MONTHS);
        check("the town's lean each month is struck against the rule's path (DebtManager.holdingPath() at the core), to the bit, every month", differ == 0, first);
        check("fixture (the call can fail): in most of those months the lean against the whole advice would have been another", apart > LEAN_MONTHS / 2,
                String.format("%d of %d months apart", apart, LEAN_MONTHS));
        endSection(6);
    }

    /* ============================ 7. the money audit ============================ */

    static void sectionSeven() {
        section(7, "the money audit: every month the towns of sections 4, 5 and 6 played is exact to the cent");
        out.printf("   section 4 and 5's town: %d months audited, the worst residual %.2e of its tolerance; the reloaded ones: %d months, %.2e%n",
                townAudit.months, townAudit.worst, reloadedAudit.months, reloadedAudit.worst);
        check("every month the town played has a money audit", townAudit.months > RULED_MONTHS + HAND_MONTHS && townAudit.missing == 0, townAudit.months + " months, " + townAudit.missing + " without");
        check("...and each one's residual is within MoneyAudit.tolerance(CENT, moved)", townAudit.broken == 0, townAudit.first);
        check("every month the reloaded towns played has an audit, and each one's residual is within the tolerance too",
                reloadedAudit.months > 0 && reloadedAudit.missing == 0 && reloadedAudit.broken == 0, reloadedAudit.first);
        endSection(7);
    }
}
