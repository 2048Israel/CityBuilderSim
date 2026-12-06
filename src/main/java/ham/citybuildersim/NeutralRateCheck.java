package ham.citybuildersim;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * The rate rule's neutral is the city's own estimate, revised as the evidence moves, and bounded (ASH2-N).
 *
 * WHY. Main's rule ran on a fixed neutral, DebtManager.NEUTRAL_RATE: a one-point real rate, .03 nominal at the default 2%
 * target. ASH2's replays of main 0.9.224 (AUTO2's sixteen seeds, m241-2400, medians of per-seed means) found the economy's
 * own neutral real rate at 2.1% on the dial less the headline and 2.7% on the dial less expected inflation, and in rule months
 * with the headline above zero main ran 4.28% at a 2.10% real rate. At phi 1.5 a neutral a point or more low holds inflation
 * two points or more over target for good, which is what 4.28% is; the floor's months (21.6% at or under zero) pulled the mean
 * down to 2.98%, so A1 passed at 2.91% and hid it. Main 0.9.255's baseline still has A1 at 2.68%. No central bank holds its
 * neutral fixed: the FOMC revises its longer-run rate at every Summary of Economic Projections and the New York Fed
 * re-estimates Holston, Laubach and Williams' r* each quarter. Now each month the rule holds the dial on inflation alone, its
 * neutral moves DebtManager.NEUTRAL_LEARNING of the miss it answered, after the dial is set, with corroborating labour or
 * annual inflation evidence and neither signal opposing it; it holds still at a stop, is bounded real and is saved.
 *
 * WHAT THIS HAS TO PROVE, in the order of the sections; every fixture causes its condition and asserts against the model's own
 * constants:
 *
 *   1. THE ESTIMATE ALONE, on a bare manager. It opens at NEUTRAL_RATE, and there the rule, its advice and the neutral are the
 *      fixed rule's to the bit, at every strictness and target over a grid of inflation. A month over the aim lifts it
 *      NEUTRAL_LEARNING of the miss the rule answers and one under lowers it; inside a loose bank's band it holds; at the
 *      floor's advice, at the cap's, a mix's month and an inflation that is not a number it holds, to the bit. A lasting miss
 *      either way stops it at the ceiling or the floor, exactly. ruleMonth() sets the dial ruledDial() read before it, to the
 *      bit, and moves the estimate after it as revisedNeutral() said; the rule, its advice and neutralRate() read the moved
 *      estimate; and the market's path reads it (the path's cache keys on it: moved and put back, the path moves and comes back
 *      to the bit).
 *   2. A BARE ECONOMY whose own neutral is over the rule's: an accelerationist curve, inflation rising KAPPA of the gap between
 *      the economy's neutral real rate and the dial less inflation each month. On the city's estimate the core settles on the
 *      target and the estimate on the economy's neutral; on the fixed neutral (the estimate put back each month) it settles
 *      over the target by the neutral's error over (phi - 1), so the proof can fail. An economy whose neutral is past the
 *      ceiling stops the estimate at the ceiling.
 *   3. THE FLOOR. The same economy, settled, takes a fall in its neutral that sends the rule to the floor: through every month
 *      the rule is at the floor the estimate holds still to the bit, the rule leaves the floor, and its months there are fewer
 *      than a bank that learned at the floor too would spend (written out here, the proof can fail). The spells of the played
 *      economy are AUTO2's, counted by the ensemble on the box (the batch's notes).
 *   4. THE SAVE. A town stood up on scratch is played with the rule on the dial until its estimate has moved; saved and loaded
 *      fresh, the estimate is the saved one to the bit, and the month after the two cities' estimates, dials and shadows are
 *      the same to the bit; a save from before ASH2-N (no key) opens at NEUTRAL_RATE, loaded cold and loaded into a game whose
 *      estimate stood elsewhere. Every month played holds the money audit. The labour gate's trend crosses to the bit too, and
 *      a save from before it reads its first month's unemployment as the trend.
 *   5. THE EVIDENCE GATE (REV-CBAC1d). The trend reads unemployment before updating; labour or the separate year-over-year
 *      headline can corroborate the core miss past its band, and neither may oppose it. Fixtures isolate each leg, each veto,
 *      neutral bands/edges, and the reviewer's exact unemployment 6.25% / trend 6% / inflation 3% disagreement. Disagreement
 *      holds without prior relaxation, including at the ceiling; corroborated downward evidence leaves the ceiling at once.
 *   6. INDEPENDENT COUNTEREXAMPLE. Annual headline on target and independently fixed zero labour gap cannot teach the neutral,
 *      despite 600 months of an upward core miss, then 600 downward. Core alone is insufficient.
 *   7. STOCK TRAP: separately, both the 180e gate and this one remain in the zero-bound trap with the added endogenous labour stock.
 *      This preserves a policy-tools finding without changing the original floor experiment.
 *
 * Every city lives in GameFiles.scratch(); none touches a save slot 1-9 (the one save is slot 10 of a scratch folder).
 */
public class NeutralRateCheck {

    static int fails = 0, asserted = 0;
    static PrintStream out;
    static PrintStream quiet;

    static void check(String label, boolean ok) { check(label, ok, null); }

    static void check(String label, boolean ok, String detail) {
        asserted++;
        if (!ok) fails++;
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

    static final DebtManager.Strictness STANDARD = DebtManager.Strictness.STANDARD;

    /** The target the bare managers hold: the default, so the estimate's nominal is its real rate plus it. */
    static final double TARGET = DebtManager.DEFAULT_INFLATION_TARGET;

    /** The rule's slope at Standard, over one: what a fixed neutral's error is divided by to make its steady miss. */
    static final double PHI_LESS_ONE = DebtManager.TAYLOR_WEIGHT - 1;

    /* ---------------------------------- the bare economy ---------------------------------- */

    /** Fixture: the bare economy's own neutral real rate: 2.4%, between the replays' 2.1% (on the headline) and 2.7% (on expected inflation). */
    static final double TRUE_REAL = .024;

    /** Fixture: how far inflation moves in a month for each point the real rate stands under the economy's neutral (a year's inflation, so a twentieth of a point a month at a point under: an accelerationist curve the smoothed rule holds steady). */
    static final double KAPPA = .04;

    /** Bare economy's lagged unemployment response: a one-point real-rate shortfall lowers unemployment .05 points per month (fixture estimate, fixed before checking outcomes). */
    static final double LABOUR_RESPONSE = .05;

    /** Bare economy's unemployment returns 1/24 of its distance to NATURAL monthly, independently of the inflation target or learning gate (fixture estimate). */
    static final double LABOUR_RETURN = 1.0 / 24;

    /** Fixture: the months each bare economy runs, and the last stretch of them its settling is read on: a hundred years, the last ten. */
    static final int MONTHS = 1200, TAIL = 120;

    /** How near the target the settled core's mean comes on the city's estimate, and the estimate to the economy's neutral: a tenth of a point. */
    static final double SETTLED = .001;

    /** How near the fixed neutral's settled core comes to its closed form, the target plus the error over (phi - 1): the dial's grid, RULE_STEP, over (phi - 1) would be the most a whole step's rounding could move it; a third of that. */
    static final double FIXED_NEAR = DebtManager.RULE_STEP / PHI_LESS_ONE / 3;

    /** Fixture: an economy whose own neutral real rate is past the estimate's ceiling by a point. */
    static final double PAST_CEILING = DebtManager.NEUTRAL_REAL_CEILING + .01;

    /** How near the target the core's last decade comes back after the floor: half a point, the dial's whole steps holding a slow cycle there that the steady run of section 2 does not have. */
    static final double SETTLED_AGAIN = .005;

    /** Fixture: the fall in the economy's neutral that sends the settled rule to the floor, and the months it lasts (from FALL_AT). */
    static final double FALLEN_REAL = -.02;
    static final int FALL_AT = 600, FALL_MONTHS = 18;

    /** One bare economy's run: the core each month, the dial set on it, the estimate after the month, and whether the rule's advice stood at a stop. */
    static final class Run {
        final double[] core = new double[MONTHS], dial = new double[MONTHS], estimate = new double[MONTHS];
        final boolean[] atStop = new boolean[MONTHS];
        double minEstimate = Double.POSITIVE_INFINITY, maxEstimate = Double.NEGATIVE_INFINITY;
        int floorMonths, frozenMoved;
        int corroborating, contradicting, unconfirmed, learning;

        double tailMean(double[] a) {
            double sum = 0;
            for (int m = MONTHS - TAIL; m < MONTHS; m++) sum += a[m];
            return sum / TAIL;
        }
    }

    enum Bank { OWN, FIXED, LEARNS_AT_THE_FLOOR, LEGACY_LABOUR }

    /** Historical 180e6e1dc labour band, solely for the matched-stock diagnostic replay: half a percentage point. */
    static final double LEGACY_LABOUR_BAND = .005;

    /** Historical 180e6e1dc prior relaxation, solely for that replay: one 120th of the distance each contradicting month. */
    static final double LEGACY_RELAX = 1.0 / 120;

    /**
     * The bare economy, run on a bare manager's rule: each month the rule's month on this month's core sets the dial, and next
     * month's core moves KAPPA of the gap between the economy's neutral real rate and the dial less the core. FIXED puts the
     * estimate back at NEUTRAL_RATE before each month (the old rule); LEARNS_AT_THE_FLOOR adds, in the months the model holds
     * it still at a stop, the move it would have made there (the proof can fail).
     */
    static Run economy(Bank bank, double trueReal, double fallenReal, int fallAt, int fallMonths) {
        return economy(bank, trueReal, fallenReal, fallAt, fallMonths, false);
    }

    /** The original experiment has no labour stock; the separate trap finding explicitly adds the same stock to both gates. */
    static Run economy(Bank bank, double trueReal, double fallenReal, int fallAt, int fallMonths, boolean stock) {
        DebtManager dm = new DebtManager();
        dm.setInflationTarget(TARGET);
        dm.setPolicyRate(DebtManager.NEUTRAL_RATE);
        dm.setAutopilot(true);
        Run r = new Run();
        double core = TARGET, unemployment = NATURAL;
        for (int m = 0; m < MONTHS; m++) {
            if (bank == Bank.FIXED) dm.setNeutralEstimate(DebtManager.NEUTRAL_RATE);
            if (stock) dm.readLabour(unemployment);   // original experiments never read labour; only the separate stock finding does
            double before = dm.getNeutralEstimate(), rule = dm.ruleRate(core);
            boolean stop = !(rule > DebtManager.MIN_POLICY_RATE && rule < DebtManager.MAX_POLICY_RATE);
            double miss = DebtManager.answeredMiss(core, TARGET, STANDARD);
            // This one-price economy's annual inflation is also its core; the native town supplies its separate headline series.
            boolean corroborates = dm.neutralEvidence(miss, core);
            if (corroborates) r.corroborating++;
            else if (DebtManager.labourContradicts(miss, dm.getLabourGap())) r.contradicting++;
            else r.unconfirmed++;
            double dial = dm.ruleMonth(core, 0);
            if (bank == Bank.LEGACY_LABOUR) {
                // Verbatim decision law at 180e6e1dc, observed in the archived old-manager trace; the dial used the pre-month estimate.
                boolean contradicts = miss > 0 && dm.getLabourGap() < -LEGACY_LABOUR_BAND
                        || miss < 0 && dm.getLabourGap() > LEGACY_LABOUR_BAND;
                double next = stop ? before : contradicts ? before + LEGACY_RELAX * (DebtManager.NEUTRAL_RATE - before)
                        : DebtManager.boundNeutral(before + DebtManager.NEUTRAL_LEARNING * miss);
                dm.setNeutralEstimate(next);
            }
            if (bank == Bank.FIXED) dm.setNeutralEstimate(DebtManager.NEUTRAL_RATE);
            if (stop && !bits(dm.getNeutralEstimate(), before)) r.frozenMoved++;
            if (stop && corroborates && bank == Bank.LEARNS_AT_THE_FLOOR) {
                dm.setNeutralEstimate(before + DebtManager.NEUTRAL_LEARNING * miss);
            }
            if (!bits(dm.getNeutralEstimate(), before)) r.learning++;
            r.core[m] = core;
            r.dial[m] = dial;
            r.estimate[m] = dm.getNeutralEstimate();
            r.atStop[m] = stop;
            if (dial <= DebtManager.MIN_POLICY_RATE) r.floorMonths++;
            r.minEstimate = Math.min(r.minEstimate, r.estimate[m]);
            r.maxEstimate = Math.max(r.maxEstimate, r.estimate[m]);
            double real = m >= fallAt && m < fallAt + fallMonths ? fallenReal : trueReal;
            double realGap = real - (dial - core);
            core += KAPPA * realGap;   // the original accelerationist curve, unchanged
            if (stock) unemployment = Math.max(0, Math.min(1, unemployment - LABOUR_RESPONSE * realGap + LABOUR_RETURN * (NATURAL - unemployment)));
        }
        return r;
    }

    static Run economy(Bank bank, double trueReal) { return economy(bank, trueReal, trueReal, MONTHS, 0); }

    /* ---------------------------------- the town ---------------------------------- */

    /** The scratch slot the save is in: the assistant's slot in a scratch folder, never the player's 1-9. */
    static final int SLOT = 10;

    /** The most months the town is played for a condition: a year of prices, the estimate moved. */
    static final int MOST_MONTHS = 60;

    /** Fixture: the estimate a game holds before an old save is loaded into it: the ceiling's, far from NEUTRAL_RATE. */
    static final double ELSEWHERE = DebtManager.DEFAULT_INFLATION_TARGET + DebtManager.NEUTRAL_REAL_CEILING;

    static int audited, auditBroken;
    static String firstBroken;

    /** One month of the clock, as the player's button makes it, its money audit read. */
    static void play(Game g) {
        quietly(g::toggleNextMonth);
        audited++;
        MoneyAudit.Result a = g.getLastMoneyAudit();
        double tolerance = a == null ? 0 : MoneyAudit.tolerance(MoneyAudit.CENT, a.moved());
        if (a == null || !(Math.abs(a.residual) <= tolerance)) {
            auditBroken++;
            if (firstBroken == null) firstBroken = "month " + g.getMonth() + (a == null ? " unaudited" : " residual " + a.residual);
        }
    }

    public static void main(String[] args) throws Exception {
        out = System.out;
        quiet = new PrintStream(OutputStream.nullOutputStream());
        long started = System.nanoTime();

        theEstimateAlone();
        theBareEconomy();
        theFloor();
        theSave();
        theLabourGate();
        theIndependentCounterexample();
        theStockTrap();
        theSharedPriceShock();

        out.printf("%n%d assertions, run in %.1f s%n", asserted, (System.nanoTime() - started) / 1e9);
        out.println(fails == 0 ? "\nAll NeutralRateCheck assertions passed." : "\n" + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    /* =====================================================================
       1. THE ESTIMATE ALONE
       ===================================================================== */

    static void theEstimateAlone() {
        out.println("--- 1. the estimate alone: it opens at the fixed neutral, moves by the miss the rule answers, holds at the stops, and is bounded ---");
        DebtManager d = new DebtManager();
        check("a new manager's estimate is NEUTRAL_RATE to the bit, its real rate the neutral less the default target",
                bits(d.getNeutralEstimate(), DebtManager.NEUTRAL_RATE) && bits(d.neutralReal(), DebtManager.NEUTRAL_RATE - DebtManager.DEFAULT_INFLATION_TARGET));

        int differ = 0, cases = 0;
        double[] targets = { .0, .02, .03, .05, .1 };
        for (DebtManager.Strictness s : DebtManager.Strictness.values()) {
            for (double target : targets) {
                DebtManager m = new DebtManager();
                m.setInflationTarget(target);
                m.setStrictness(s);
                for (int k = -40; k <= 200; k++) {
                    double inflation = k * .001;
                    cases++;
                    if (!bits(m.ruleRate(inflation), DebtManager.ruleRate(inflation, target, s))) differ++;
                    double fixed = Math.max(DebtManager.MIN_POLICY_RATE, Math.min(DebtManager.MAX_POLICY_RATE, DebtManager.ruleRate(inflation, target, s)));
                    if (!bits(m.advisedPolicyRate(inflation), fixed)) differ++;
                }
                if (!bits(m.neutralRate(), DebtManager.ruleRate(target, target, STANDARD))) differ++;
            }
        }
        check("at NEUTRAL_RATE the rule, its advice and the neutral are the fixed rule's to the bit, every strictness and target (" + cases + " cases)",
                differ == 0, differ + " differ");

        DebtManager over = gated(DebtManager.NEUTRAL_RATE, TIGHT);
        double hot = TARGET + .03;
        double expected = DebtManager.NEUTRAL_RATE + DebtManager.NEUTRAL_LEARNING * .03;
        near("a month three points over the target would lift the estimate NEUTRAL_LEARNING of the three points", over.revisedNeutral(hot), expected, 1e-15);
        over.setUnemploymentTrend(NATURAL);
        over.readLabour(SLACK);
        near("...and one a point under would lower it NEUTRAL_LEARNING of the point", over.revisedNeutral(TARGET - .01),
                DebtManager.NEUTRAL_RATE - DebtManager.NEUTRAL_LEARNING * .01, 1e-15);
        check("...and on target it holds", bits(over.revisedNeutral(TARGET), DebtManager.NEUTRAL_RATE));

        DebtManager loose = gated(DebtManager.NEUTRAL_RATE, TIGHT);
        loose.setStrictness(DebtManager.Strictness.LOOSE);
        double band = DebtManager.Strictness.LOOSE.band();
        check("fixture: a loose bank has a band over its aim", band > 0, String.format("band %.4f", band));
        check("inside a loose bank's band it holds (the rule answers nothing there)", bits(loose.revisedNeutral(TARGET + band / 2), DebtManager.NEUTRAL_RATE));
        near("...past it, it moves by the miss past the band", loose.revisedNeutral(TARGET + band + .01), DebtManager.NEUTRAL_RATE + DebtManager.NEUTRAL_LEARNING * .01, 1e-15);
        loose.setUnemploymentTrend(NATURAL);
        loose.readLabour(SLACK);
        near("...and under its aim by Standard's whole gap, as its rule is Standard's there", loose.revisedNeutral(TARGET - .01),
                DebtManager.NEUTRAL_RATE - DebtManager.NEUTRAL_LEARNING * .01, 1e-15);

        double atFloor = TARGET - DebtManager.NEUTRAL_RATE / DebtManager.TAYLOR_WEIGHT - .01;
        check("fixture: at this inflation the rule says under the floor", over.ruleRate(atFloor) < DebtManager.MIN_POLICY_RATE,
                String.format("%.4f", over.ruleRate(atFloor)));
        check("at the floor's advice it holds, to the bit: the miss there is the floor's", bits(over.revisedNeutral(atFloor), DebtManager.NEUTRAL_RATE));
        over.setUnemploymentTrend(NATURAL);
        over.readLabour(TIGHT);
        double atCap = TARGET + (DebtManager.MAX_POLICY_RATE - DebtManager.NEUTRAL_RATE) / DebtManager.TAYLOR_WEIGHT + .01;
        check("...and at the cap's", over.ruleRate(atCap) > DebtManager.MAX_POLICY_RATE && bits(over.revisedNeutral(atCap), DebtManager.NEUTRAL_RATE));
        check("...and at an inflation that is not a number", bits(over.revisedNeutral(Double.NaN), DebtManager.NEUTRAL_RATE));

        DebtManager month = gated(DebtManager.NEUTRAL_RATE, TIGHT);
        month.setInflationTarget(TARGET);
        month.setPolicyRate(DebtManager.NEUTRAL_RATE);
        month.setAutopilot(true);
        double ruled = month.ruledDial(hot, 0), revised = month.revisedNeutral(hot);
        double dial = month.ruleMonth(hot, 0);
        check("the rule's month sets the dial ruledDial() read before it, to the bit: the month's own neutral sets the month's dial",
                bits(dial, ruled) && bits(month.getPolicyRate(), ruled));
        check("...and moves the estimate after it, as revisedNeutral() said", bits(month.getNeutralEstimate(), revised) && revised > DebtManager.NEUTRAL_RATE);
        check("...and the rule, its advice and the neutral read the moved estimate",
                bits(month.ruleRate(TARGET), revised) && bits(month.neutralRate(), revised)
                        && bits(month.advisedPolicyRate(hot), DebtManager.ruleRate(hot, TARGET, STANDARD, revised))
                        && bits(month.ruleRateAt(hot, DebtManager.Strictness.STRICT), DebtManager.ruleRate(hot, TARGET, DebtManager.Strictness.STRICT, revised)));
        double held = month.getNeutralEstimate();
        month.ruleMonth(hot, .01);
        check("a mix's month (a currency's term in the dial) leaves it", bits(month.getNeutralEstimate(), held));
        month.followDial();
        month.takeTheDial(.05);
        check("...and the hand's months, which never run the rule's month, leave it", bits(month.getNeutralEstimate(), held));

        DebtManager up = gated(DebtManager.NEUTRAL_RATE, TIGHT), down = gated(DebtManager.NEUTRAL_RATE, SLACK);
        up.setPolicyRate(DebtManager.NEUTRAL_RATE);
        down.setPolicyRate(DebtManager.NEUTRAL_RATE);
        up.setAutopilot(true);
        down.setAutopilot(true);
        int upMonths = 0, downMonths = 0;
        double wentOver = 0, wentUnder = 1;
        for (int k = 0; k < 6000; k++) {
            // Controlled manager inputs: a known, fixed benchmark and sustained corroboration, unlike the economy's evolving trend.
            up.setUnemploymentTrend(NATURAL);
            up.readLabour(TIGHT);
            down.setUnemploymentTrend(NATURAL);
            down.readLabour(SLACK);
            up.ruleMonth(TARGET + .2, 0);
            down.ruleMonth(TARGET - .01, 0);   // a point under: the rule stays over the floor even at the estimate's floor
            wentOver = Math.max(wentOver, up.getNeutralEstimate());
            wentUnder = Math.min(wentUnder, down.getNeutralEstimate());
            if (up.getNeutralEstimate() < TARGET + DebtManager.NEUTRAL_REAL_CEILING) upMonths++;
            if (down.getNeutralEstimate() > TARGET + DebtManager.NEUTRAL_REAL_FLOOR) downMonths++;
        }
        check("a lasting miss over the target stops it at the ceiling exactly, and never past (" + upMonths + " months to get there)",
                bits(up.getNeutralEstimate(), TARGET + DebtManager.NEUTRAL_REAL_CEILING) && wentOver <= TARGET + DebtManager.NEUTRAL_REAL_CEILING && upMonths < 6000);
        check("...and one under it at the floor exactly (" + downMonths + " months), never past",
                bits(down.getNeutralEstimate(), TARGET + DebtManager.NEUTRAL_REAL_FLOOR) && wentUnder >= TARGET + DebtManager.NEUTRAL_REAL_FLOOR && downMonths < 6000);

        DebtManager set = new DebtManager();
        set.setNeutralEstimate(Double.NaN);
        check("an estimate set to not a number (a save from before) is NEUTRAL_RATE", bits(set.getNeutralEstimate(), DebtManager.NEUTRAL_RATE));
        set.setNeutralEstimate(1);
        check("...and one set past the bounds is held inside them", bits(set.getNeutralEstimate(), TARGET + DebtManager.NEUTRAL_REAL_CEILING));

        // The market's path reads the estimate: the rule's recurrence from the shadow is struck on the rule's advice, so the
        // path's cache keys on the estimate.
        DebtManager p = new DebtManager();
        p.setRuleSource(() -> true);
        p.setInflationTarget(TARGET);
        p.setPolicyRate(DebtManager.NEUTRAL_RATE);
        p.setAutopilot(true);
        p.strikeExpectations(hot, TARGET);
        check("fixture: struck, the rule holding the dial", p.isStruck() && p.ruleHoldsTheDial());
        double[] first = p.expectedPolicyPath().clone();
        p.setNeutralEstimate(DebtManager.NEUTRAL_RATE + .01);
        double[] moved = p.expectedPolicyPath().clone();
        p.setNeutralEstimate(DebtManager.NEUTRAL_RATE);
        double[] back = p.expectedPolicyPath();
        check("the estimate moved, nothing else: the market's expected path moves (its cache keys on the estimate)",
                !java.util.Arrays.equals(first, moved), String.format("a year on %.6f against %.6f", moved[Math.min(12, moved.length - 1)], first[Math.min(12, first.length - 1)]));
        check("...and put back, the path is the first one to the bit", java.util.Arrays.equals(first, back));
    }

    /* =====================================================================
       2. THE BARE ECONOMY
       ===================================================================== */

    static void theBareEconomy() {
        out.println("\n--- 2. a bare economy whose neutral is over the rule's: on the city's estimate the core settles on target; on the fixed neutral over it ---");
        double trueNominal = TARGET + TRUE_REAL;
        Run own = economy(Bank.OWN, TRUE_REAL), fixed = economy(Bank.FIXED, TRUE_REAL);
        out.printf("   combined evidence (own): %d corroborating, %d labour contradictions, %d unconfirmed; %d estimate moves%n",
                own.corroborating, own.contradicting, own.unconfirmed, own.learning);
        check("fixture: the original one-price economy supplies annual corroboration and the estimate moves", own.corroborating > 0 && own.learning > 0);
        out.printf("   the economy's neutral %.2f%% real; the rule's fixed one %.2f%%%n", TRUE_REAL * 100, (DebtManager.NEUTRAL_RATE - TARGET) * 100);
        out.printf("   on its own estimate: the last decade's core %.4f%%, the estimate %.4f%% (real %.4f%%), the dial %.4f%%%n",
                own.tailMean(own.core) * 100, own.tailMean(own.estimate) * 100, (own.tailMean(own.estimate) - TARGET) * 100, own.tailMean(own.dial) * 100);
        out.printf("   on the fixed neutral: the last decade's core %.4f%%, the dial %.4f%%%n", fixed.tailMean(fixed.core) * 100, fixed.tailMean(fixed.dial) * 100);
        near("on the city's estimate the core's last decade settles on the target", own.tailMean(own.core), TARGET, SETTLED);
        near("...and the estimate on the economy's own neutral", own.tailMean(own.estimate), trueNominal, SETTLED);
        check("...inside its bounds every month", own.minEstimate >= TARGET + DebtManager.NEUTRAL_REAL_FLOOR && own.maxEstimate <= TARGET + DebtManager.NEUTRAL_REAL_CEILING);
        double closed = TARGET + (trueNominal - DebtManager.NEUTRAL_RATE) / PHI_LESS_ONE;
        near("on the fixed neutral the core settles over the target by the neutral's error over (phi - 1)", fixed.tailMean(fixed.core), closed, FIXED_NEAR);
        check("...more than a point over: the proof can fail", fixed.tailMean(fixed.core) > TARGET + .01,
                String.format("%.4f%% over", (fixed.tailMean(fixed.core) - TARGET) * 100));
        check("...and the fixed run's estimate never moved off NEUTRAL_RATE", bits(fixed.minEstimate, DebtManager.NEUTRAL_RATE) && bits(fixed.maxEstimate, DebtManager.NEUTRAL_RATE));

        Run past = economy(Bank.OWN, PAST_CEILING);
        out.printf("   an economy at %.2f%% real: the estimate %.4f%%, the core %.4f%%%n", PAST_CEILING * 100, past.tailMean(past.estimate) * 100, past.tailMean(past.core) * 100);
        check("an economy whose neutral is past the ceiling stops the estimate at the ceiling exactly",
                bits(past.estimate[MONTHS - 1], TARGET + DebtManager.NEUTRAL_REAL_CEILING) && past.maxEstimate <= TARGET + DebtManager.NEUTRAL_REAL_CEILING);
        near("...and the core settles over the target by what the bound leaves, over (phi - 1)", past.tailMean(past.core),
                TARGET + (PAST_CEILING - DebtManager.NEUTRAL_REAL_CEILING) / PHI_LESS_ONE, FIXED_NEAR);
    }

    /* =====================================================================
       3. THE FLOOR
       ===================================================================== */

    static void theFloor() {
        out.println("\n--- 3. the floor: the estimate holds still while the rule is at it, and the rule leaves it sooner than a bank that learned there ---");
        Run own = economy(Bank.OWN, TRUE_REAL, FALLEN_REAL, FALL_AT, FALL_MONTHS);
        Run learns = economy(Bank.LEARNS_AT_THE_FLOOR, TRUE_REAL, FALLEN_REAL, FALL_AT, FALL_MONTHS);
        int stops = 0, lastStop = -1;
        boolean still = true;
        for (int m = 1; m < MONTHS; m++) {
            if (!own.atStop[m]) continue;
            stops++;
            lastStop = m;
            still &= bits(own.estimate[m], own.estimate[m - 1]);
        }
        out.printf("   the economy's neutral falls to %.2f%% real at m%d for %d months: the rule at the floor %d months on its estimate, %d learning there%n",
                FALLEN_REAL * 100, FALL_AT, FALL_MONTHS, own.floorMonths, learns.floorMonths);
        check("fixture: the fall sends the rule to the floor", stops > 0 && own.floorMonths > 0, stops + " months at a stop");
        check("through every month the rule is at the floor the estimate holds still, to the bit", still && own.frozenMoved == 0);
        check("...the rule leaves the floor, and the economy comes back to its target", lastStop < MONTHS - TAIL
                && Math.abs(own.tailMean(own.core) - TARGET) <= SETTLED_AGAIN,
                String.format("last at a stop m%d; the last decade's core %.4f%%, the estimate %.4f%%", lastStop, own.tailMean(own.core) * 100, own.tailMean(own.estimate) * 100));
        check("...and it spends fewer months at the floor than a bank that learned there too: the proof can fail",
                own.floorMonths < learns.floorMonths, own.floorMonths + " against " + learns.floorMonths);
    }

    /* =====================================================================
       4. THE SAVE
       ===================================================================== */

    static GameFiles files;

    /** SaveFileCheck borrows the native save fixture, including the labour trend and missing-key loads. */
    static boolean savedTrendChecks() throws Exception {
        int before = fails;
        PrintStream previousOut = out, previousQuiet = quiet;
        out = System.out;
        try (PrintStream sink = new PrintStream(OutputStream.nullOutputStream())) {
            quiet = sink;
            theSave();
        } finally {
            out = previousOut;
            quiet = previousQuiet;
        }
        return fails == before;
    }

    static void theSave() throws Exception {
        out.println("\n--- 4. the save: the estimate crosses to the bit and plays on as the city it was saved from; a save from before opens at NEUTRAL_RATE ---");
        files = GameFiles.scratch("neutralratecheck");
        Game town = new Game(files);
        quietly(() -> CentralBankCheck.standTheTown(town, 60));
        PriceIndex px = town.getPriceIndex();
        DebtManager dm = town.getDebtManager();
        int more = 0;
        while (!px.hasRate() && more < MOST_MONTHS) {
            play(town);
            more++;
        }
        ForeignAccounts.Regime regime = town.getForeignAccounts().getRegime();
        if (regime == ForeignAccounts.Regime.PEG || regime == ForeignAccounts.Regime.GOLD || regime == ForeignAccounts.Regime.BAND) {
            quietly(() -> town.getForeignAccounts().setRegime(ForeignAccounts.Regime.FLOAT));
        }
        dm.setAutopilot(true);
        more = 0;
        while (bits(dm.getNeutralEstimate(), DebtManager.NEUTRAL_RATE) && more < MOST_MONTHS) {
            play(town);
            more++;
        }
        check("fixture: the town's rule holds the dial and its estimate has moved off NEUTRAL_RATE",
                dm.ruleHoldsTheDial() && !bits(dm.getNeutralEstimate(), DebtManager.NEUTRAL_RATE),
                String.format("month %d, the estimate %.8f", town.getMonth(), dm.getNeutralEstimate()));
        double saved = dm.getNeutralEstimate(), savedTrend = dm.getUnemploymentTrend();
        quietly(() -> town.saveGame(SLOT, "the rule's own neutral"));

        Game twin = new Game(files);
        quietly(() -> twin.loadGameSave(SLOT));
        check("saved and loaded fresh, the estimate is the saved one to the bit", bits(twin.getDebtManager().getNeutralEstimate(), saved));
        check("...and so is the labour gate's trend, a number once the town has played", Double.isFinite(savedTrend)
                && bits(twin.getDebtManager().getUnemploymentTrend(), savedTrend), String.format("%.12g against %.12g", twin.getDebtManager().getUnemploymentTrend(), savedTrend));
        play(town);
        play(twin);
        DebtManager td = twin.getDebtManager();
        check("...and the month after, the two cities' estimates, trends, dials and shadows are the same to the bit",
                bits(td.getNeutralEstimate(), dm.getNeutralEstimate()) && bits(td.getUnemploymentTrend(), dm.getUnemploymentTrend())
                        && bits(td.getPolicyRate(), dm.getPolicyRate()) && bits(td.getRuleShadow(), dm.getRuleShadow()),
                String.format("estimate %.12f against %.12f", td.getNeutralEstimate(), dm.getNeutralEstimate()));

        GameFiles old = GameFiles.scratch("neutralratecheck-before");
        Files.createDirectories(old.savesDirectory());
        for (Path p : new Path[] { files.saveFile(SLOT), files.historyFile(SLOT), files.mapFile(SLOT) }) {
            if (Files.exists(p)) Files.copy(p, old.savesDirectory().resolve(p.getFileName()), StandardCopyOption.REPLACE_EXISTING);
        }
        Path file = old.saveFile(SLOT);
        JsonObject json = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
        check("fixture: the save carries the estimate", json.has("policyNeutral") && bits(json.get("policyNeutral").getAsDouble(), saved));
        check("fixture: ...and the labour gate's trend", json.has("policyUnemploymentTrend") && bits(json.get("policyUnemploymentTrend").getAsDouble(), savedTrend));
        json.remove("policyUnemploymentTrend");
        Files.writeString(file, json.toString());
        Game beforeGate = new Game(old);
        quietly(() -> beforeGate.loadGameSave(SLOT));
        check("a save with its neutral but no labour trend keeps that neutral to the bit and waits for its first labour reading",
                beforeGate.getLoadFailure() == null && bits(beforeGate.getDebtManager().getNeutralEstimate(), saved)
                        && Double.isNaN(beforeGate.getDebtManager().getUnemploymentTrend()));
        beforeGate.getDebtManager().setUnemploymentTrend(savedTrend);
        quietly(() -> beforeGate.loadGameSave(SLOT));
        check("...and loading it over a played trend clears that trend too",
                bits(beforeGate.getDebtManager().getNeutralEstimate(), saved)
                        && Double.isNaN(beforeGate.getDebtManager().getUnemploymentTrend()));
        beforeGate.getDebtManager().readLabour(NATURAL);
        check("...and the first labour reading opens the trend without inventing a gap",
                bits(beforeGate.getDebtManager().getUnemploymentTrend(), NATURAL) && bits(beforeGate.getDebtManager().getLabourGap(), 0));
        json.remove("policyNeutral");
        Files.writeString(file, json.toString());
        Game cold = new Game(old);
        quietly(() -> cold.loadGameSave(SLOT));
        check("a save from before ASH2-N (no key) opens the estimate at NEUTRAL_RATE, its trend waiting for a reading", cold.getLoadFailure() == null
                && bits(cold.getDebtManager().getNeutralEstimate(), DebtManager.NEUTRAL_RATE) && Double.isNaN(cold.getDebtManager().getUnemploymentTrend()));
        Game warm = new Game(old);
        quietly(() -> warm.loadGameSave(SLOT));
        warm.getDebtManager().setNeutralEstimate(ELSEWHERE);
        quietly(() -> warm.loadGameSave(SLOT));
        check("...and so it does loaded into a game whose estimate stood elsewhere", bits(warm.getDebtManager().getNeutralEstimate(), DebtManager.NEUTRAL_RATE));
        play(cold);
        check("...and its first month runs the rule from there, the month's unemployment its trend's first reading",
                cold.getLoadFailure() == null && cold.getDebtManager().ruleHoldsTheDial() && Double.isFinite(cold.getDebtManager().getUnemploymentTrend()),
                String.format("the estimate %.12f, the trend %.6f", cold.getDebtManager().getNeutralEstimate(), cold.getDebtManager().getUnemploymentTrend()));
        check("every month played held the money audit (" + audited + " months)", auditBroken == 0, firstBroken);
    }

    /* =====================================================================
       5. THE LABOUR GATE
       ===================================================================== */

    /** Fixture: the natural unemployment the bare managers' trend is set at, and a core a point over the target (a miss Standard answers whole). */
    static final double NATURAL = .06, OVER = TARGET + .01, UNDER = TARGET - .01;

    /** Fixture: unemployment twice the gate's band from the trend, slack and tight, and half the band, inside it. */
    static final double SLACK = NATURAL + 2 * DebtManager.LABOUR_GAP_BAND, TIGHT = NATURAL - 2 * DebtManager.LABOUR_GAP_BAND,
            INSIDE = NATURAL + DebtManager.LABOUR_GAP_BAND / 2;

    /** A bare manager on the rule at this estimate, its trend set at NATURAL, the month's labour read at this unemployment. */
    static DebtManager gated(double estimate, double unemployment) {
        DebtManager d = new DebtManager();
        d.setInflationTarget(TARGET);
        d.setPolicyRate(DebtManager.NEUTRAL_RATE);
        d.setAutopilot(true);
        d.setNeutralEstimate(estimate);
        d.setUnemploymentTrend(NATURAL);
        d.readLabour(unemployment);
        return d;
    }

    static void theLabourGate() {
        out.println("\n--- 5. either labour or persistent annual inflation corroborates; neither may oppose; disagreement and both neutral hold ---");
        DebtManager r = new DebtManager();
        check("a new manager's trend waits for a reading, its gap nothing", Double.isNaN(r.getUnemploymentTrend()) && bits(r.getLabourGap(), 0));
        r.readLabour(NATURAL);
        check("the first reading is the trend, a gap of nothing", bits(r.getUnemploymentTrend(), NATURAL) && bits(r.getLabourGap(), 0));
        r.readLabour(SLACK);
        check("the next is read against the trend as it stood, then the trend closes NAIRU_SMOOTHING of its distance",
                bits(r.getLabourGap(), NATURAL - SLACK) && bits(r.getUnemploymentTrend(), NATURAL + DebtManager.NAIRU_SMOOTHING * (SLACK - NATURAL)));
        double trend = r.getUnemploymentTrend(), gap = r.getLabourGap();
        r.readLabour(Double.NaN);
        check("a reading that is not a number changes nothing", bits(r.getUnemploymentTrend(), trend) && bits(r.getLabourGap(), gap));

        double miss = DebtManager.answeredMiss(OVER, TARGET, STANDARD), under = DebtManager.answeredMiss(UNDER, TARGET, STANDARD);
        double high = TARGET + .03;
        DebtManager hot = gated(high, TIGHT), cold = gated(high, SLACK);
        hot.ruleMonth(OVER, 0, TARGET);
        cold.ruleMonth(UNDER, 0, TARGET);
        check("labour alone corroborates an upward core miss when annual inflation is on target",
                bits(hot.getNeutralEstimate(), high + DebtManager.NEUTRAL_LEARNING * miss));
        check("...and slack alone corroborates a downward miss", bits(cold.getNeutralEstimate(), high + DebtManager.NEUTRAL_LEARNING * under));

        DebtManager priceHot = gated(high, NATURAL), priceCold = gated(high, NATURAL);
        priceHot.ruleMonth(OVER, 0, OVER);
        priceCold.ruleMonth(UNDER, 0, UNDER);
        check("persistent inflation alone corroborates upward learning with a zero labour gap",
                bits(priceHot.getLabourGap(), 0) && bits(priceHot.getNeutralEstimate(), high + DebtManager.NEUTRAL_LEARNING * miss));
        check("...and persistent inflation below target alone corroborates downward learning",
                bits(priceCold.getLabourGap(), 0) && bits(priceCold.getNeutralEstimate(), high + DebtManager.NEUTRAL_LEARNING * under));

        DebtManager reviewer = gated(DebtManager.NEUTRAL_RATE, .0625);
        reviewer.ruleMonth(.03, 0, .03);
        check("reviewer's disagreement: 6.25% unemployment against a 6% trend and 3% inflation must not lift the 3% neutral",
                bits(reviewer.getLabourGap(), NATURAL - .0625) && reviewer.getLabourGap() < -DebtManager.LABOUR_GAP_BAND
                        && bits(reviewer.getNeutralEstimate(), DebtManager.NEUTRAL_RATE),
                String.format("gap %.6f, neutral %.12f", reviewer.getLabourGap(), reviewer.getNeutralEstimate()));
        DebtManager costPush = gated(high, SLACK), shortfall = gated(high, TIGHT);
        costPush.ruleMonth(OVER, 0, OVER);
        shortfall.ruleMonth(UNDER, 0, UNDER);
        check("opposing labour and inflation hold above the prior, in either direction: no learning or prior relaxation",
                bits(costPush.getNeutralEstimate(), high) && bits(shortfall.getNeutralEstimate(), high));
        DebtManager priceVetoUp = gated(high, TIGHT), priceVetoDown = gated(high, SLACK);
        priceVetoUp.ruleMonth(OVER, 0, UNDER);
        priceVetoDown.ruleMonth(UNDER, 0, OVER);
        check("opposing annual inflation vetoes otherwise corroborating labour, in either direction",
                bits(priceVetoUp.getNeutralEstimate(), high) && bits(priceVetoDown.getNeutralEstimate(), high));

        DebtManager weakHot = gated(high, NATURAL - DebtManager.LABOUR_GAP_BAND / 2), weakCold = gated(high, INSIDE);
        weakHot.ruleMonth(OVER, 0, TARGET + DebtManager.NEUTRAL_INFLATION_BAND / 2);
        weakCold.ruleMonth(UNDER, 0, TARGET - DebtManager.NEUTRAL_INFLATION_BAND / 2);
        check("both signals inside their bands hold even when their signs match the core miss",
                bits(weakHot.getNeutralEstimate(), high) && bits(weakCold.getNeutralEstimate(), high));
        DebtManager edge = gated(high, NATURAL);
        check("annual inflation at either exact edge is neutral with a zero labour gap",
                !edge.neutralEvidence(miss, TARGET + DebtManager.NEUTRAL_INFLATION_BAND)
                        && !edge.neutralEvidence(under, TARGET - DebtManager.NEUTRAL_INFLATION_BAND));
        check("labour at either exact edge cannot corroborate",
                !DebtManager.labourCorroborates(miss, DebtManager.LABOUR_GAP_BAND)
                        && !DebtManager.labourCorroborates(under, -DebtManager.LABOUR_GAP_BAND));

        double ceiling = TARGET + DebtManager.NEUTRAL_REAL_CEILING;
        DebtManager wound = gated(ceiling, SLACK);
        wound.ruleMonth(OVER, 0, OVER);
        check("at the estimate's ceiling, disagreeing evidence holds it exactly", bits(wound.getNeutralEstimate(), ceiling));
        wound.ruleMonth(UNDER, 0, UNDER);
        check("...then corroborated downward evidence leaves the ceiling at once, with no windup",
                bits(wound.getNeutralEstimate(), ceiling + DebtManager.NEUTRAL_LEARNING * under));
    }

    static void theIndependentCounterexample() {
        out.println("\n--- 6. independent labour and annual prices: a core miss alone cannot teach the neutral ---");
        double high = TARGET + .03;
        DebtManager d = gated(high, NATURAL);
        for (int month = 0; month < 600; month++) {
            d.readLabour(NATURAL);   // independently fixed unemployment, not inferred from the core's miss
            d.ruleMonth(OVER, 0, TARGET);   // independent annual headline on target despite a core miss
        }
        check("600 months of on-target annual inflation and zero labour gap teach nothing despite an upward core miss",
                bits(d.getLabourGap(), 0) && bits(d.getNeutralEstimate(), high));
        for (int month = 0; month < 600; month++) {
            d.readLabour(NATURAL);
            d.ruleMonth(UNDER, 0, TARGET);
        }
        check("...and a downward core miss alone teaches nothing either", bits(d.getNeutralEstimate(), high));
    }

    /** A shared one-point annual price disturbance lasts a year; the unchanged real neutral and unemployment supply no independent shift. */
    static final int PRICE_SHOCK_MONTHS = 12, QUIET_MONTHS = 120;

    /** After ten quiet years the shock's remaining neutral error must fit within half a tenth-point reporting step. */
    static final double SHOCK_RESIDUE = DebtManager.NEUTRAL_INFLATION_BAND;

    static void theSharedPriceShock() {
        out.println("\n--- 8. a shared temporary price shock must not leave a permanent neutral error ---");
        for (int direction : new int[] { 1, -1 }) {
            double trueNeutral = DebtManager.NEUTRAL_RATE;
            DebtManager d = gated(trueNeutral, NATURAL);
            double shock = TARGET + direction * .01;
            double peakDial = d.getPolicyRate(), previous;
            for (int month = 0; month < PRICE_SHOCK_MONTHS; month++) {
                d.readLabour(NATURAL);  // fixed labour stock, independent of both price measures
                d.ruleMonth(shock, 0, shock);  // one shared cost shock; the true neutral never changes
                peakDial = direction > 0 ? Math.max(peakDial, d.getPolicyRate()) : Math.min(peakDial, d.getPolicyRate());
            }
            double shockError = Math.abs(d.getNeutralEstimate() - trueNeutral);
            check("fixture: the shared " + (direction > 0 ? "upward" : "downward") + " shock moves the policy dial with zero labour gap and unchanged true neutral",
                    direction * (peakDial - trueNeutral) > 0
                            && bits(d.getLabourGap(), 0), String.format("dial %.6f, error %.9f", peakDial, shockError));
            boolean approaches = true;
            for (int month = 0; month < QUIET_MONTHS; month++) {
                previous = d.getNeutralEstimate();
                d.readLabour(NATURAL);
                d.ruleMonth(TARGET, 0, TARGET);  // the annual shock rolls off; no true-neutral change is fed to the rule
                approaches &= Math.abs(d.getNeutralEstimate() - trueNeutral) <= Math.abs(previous - trueNeutral)
                        && direction * (d.getNeutralEstimate() - trueNeutral) >= 0;
            }
            check("after the shared " + (direction > 0 ? "upward" : "downward") + " shock rolls off, quiet months add no error or cross the unchanged prior",
                    approaches);
            near("...and ten quiet years leave at most SHOCK_RESIDUE of error", d.getNeutralEstimate(), trueNeutral, SHOCK_RESIDUE);
            near("...while the policy dial returns to the unchanged neutral", d.getPolicyRate(), trueNeutral, DebtManager.RULE_STEP / 2);
            out.printf("   shared shock %+d: peak error %.6f points, remaining %.6f points after %d quiet months%n",
                    direction, shockError * 100, (d.getNeutralEstimate() - trueNeutral) * 100, QUIET_MONTHS);
        }
    }

    static void theStockTrap() {
        out.println("\n--- 7. separate finding: an endogenous labour stock puts both old and new gates into a zero-bound trap ---");
        Run old = economy(Bank.LEGACY_LABOUR, TRUE_REAL, FALLEN_REAL, FALL_AT, FALL_MONTHS, true);
        Run own = economy(Bank.OWN, TRUE_REAL, FALLEN_REAL, FALL_AT, FALL_MONTHS, true);
        Run learns = economy(Bank.LEARNS_AT_THE_FLOOR, TRUE_REAL, FALLEN_REAL, FALL_AT, FALL_MONTHS, true);
        check("matched-stock replay of 180e6e1dc stays at the floor: 547 months", old.floorMonths == 547,
                old.floorMonths + " floor months");
        check("...and the corroborating 53af gate stays there too: 546 months", own.floorMonths == 546,
                own.floorMonths + " floor months");
        check("both remain at the raw stop in the last month, with inflation still falling below the zero-dial recovery boundary",
                old.atStop[MONTHS - 1] && own.atStop[MONTHS - 1] && old.core[MONTHS - 1] < -TRUE_REAL
                        && own.core[MONTHS - 1] < -TRUE_REAL && old.core[MONTHS - 1] < old.core[MONTHS - 2]
                        && own.core[MONTHS - 1] < own.core[MONTHS - 2]);
        check("the current gate still freezes at every stop", own.frozenMoved == 0);
        check("even the counterfactual that learns at stops has the identical core and dial path",
                java.util.Arrays.equals(own.core, learns.core) && java.util.Arrays.equals(own.dial, learns.dial)
                        && learns.floorMonths == own.floorMonths);
        check("...despite taking its estimate to the lower bound", bits(learns.estimate[MONTHS - 1],
                TARGET + DebtManager.NEUTRAL_REAL_FLOOR) && own.estimate[MONTHS - 1] > learns.estimate[MONTHS - 1]);
        out.printf("   zero-bound trap: old %d floor months, current %d, learning at stops %d; this is a policy-tools finding%n",
                old.floorMonths, own.floorMonths, learns.floorMonths);
    }

}
