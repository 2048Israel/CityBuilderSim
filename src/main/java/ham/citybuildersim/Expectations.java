package ham.citybuildersim;

/**
 * What the city expects prices to do, and how far it believes the central bank.
 *
 * WHY THIS EXISTS (0.7.42, the anchor). Until 0.7.41 the only things that held
 * the price level were constants: the shelf's opening price, the price of
 * ground, the cash in every building's cost, the fees - all in founding money,
 * all fixed for good. A push ended as a one-off level step, pulled back by
 * those constants, and an inflation target meant nothing because nothing in
 * the city ever read it: under the autopilot a city ran at about 0% a year
 * whatever the dial said (the project's spec-inflation.md, section 1, and
 * inflation-research.md). A real economy's anchor is not a constant; it is
 * what people expect, and what they expect depends on whether they believe
 * the bank.
 *
 * SO THE MONEY CONSTANTS FOLLOW WHAT PEOPLE EXPECT PRICES TO BE, not what they
 * were. This class keeps four numbers, the level the month is struck at and
 * two records (the month's lean and, since 0.7.45, its move in credibility):
 * the bank's CREDIBILITY
 * (kappa, between KMIN and KMAX), recent inflation SMOOTHED over ADAPT_MONTHS,
 * EXPECTED INFLATION - the target weighted by credibility plus the smoothed
 * rate weighted by the rest, less the STANCE since MA2 (below) - and the
 * EXPECTED PRICE LEVEL, which compounds at
 * expected inflation from 1.0 the month the basket is based. Game re-strikes
 * the money constants at that level every month (Game.restrikeMoneyConstants()),
 * the wages take half their indexing from it (LabourMarket.updateCostOfLiving()),
 * the real rates are struck against it (Game.realRateDifferential(),
 * realDepositRate()); the currency takes no drift of it (retired by XR1: the
 * real rate gap is the only way expected inflation reaches the D$, through
 * ForeignAccounts.gapLevelFor()).
 *
 * CREDIBILITY IS HARD TO WIN AND SLOW TO LOSE WHILE THE BANK FIGHTS. On target
 * (a smoothed miss within TOLERANCE) it climbs a GAIN_MONTHS-th of the way to
 * KMAX a month, five years to most of it. Off target it falls toward KMIN at a
 * LOSS_MONTHS-th of the way a month times the share of a full miss - but only
 * as far as the bank is NOT leaning against it: a rate set at the rule's
 * advice, or past it, keeps every bit of credibility a supply shock would
 * otherwise cost (the lean). The advice is what holding the target takes -
 * the Standard rule's, however strict the player has made the bank (0.7.52,
 * DebtManager's HOW STRICT) - so a looser rule leans less, and loses trust
 * as far as it falls short. Measured in the prototype: a credibility floor
 * of .1, lost to supply shocks regardless of the rate, locked the founding
 * at 10% a year; at .25 and lean-aware it settles.
 *
 * THE STANCE: THE RATE'S OWN PULL ON WHAT PEOPLE EXPECT (MA2, 2026-12-03).
 * Until MA2 the rate reached expected inflation only through the lean, which
 * shields credibility and saturates at the rule's advice. MonetaryCheck's law
 * 6 holds the rate at 3% and at 40% in sixteen towns: a pooled 0.875 of a
 * point of disinflation (Jerus's floor is one), expected inflation 0.12 apart,
 * and main's 2.17 had ridden on one plant that never stood, its wage bid let
 * through at 3% by the hurdle (docs/queue/MA2-notes.md, the trace). Every
 * shelf price, half the wage and the build costs are struck at expected
 * inflation, so the slack a tight rate makes never reached them. Now the real
 * policy rate's gap from its neutral - the rate less last month's expected
 * inflation, less neutral less the target - built over STANCE_MONTHS, takes
 * STANCE_RESPONSE of itself off expected inflation: price-setters pricing in
 * the demand a tight rate takes away, and the demand a loose one adds. It is
 * the IS-Phillips channel at four to ten times under its size (Ball 1997: a
 * point of real-rate gap held lowers inflation about 0.4 a year, and more),
 * because it acts on expectations only; Volcker's real rate stood 3 to 8
 * points over neutral in 1980-82, the years the expectations fell. Held while
 * prices do not answer, a gap g settles at g / (1 - STANCE_RESPONSE). A
 * default game's rule runs its real rate a little over neutral on average, so
 * it expects about a sixth of a point less than the anchor alone.
 *
 * THE MONTH STRIKES ITS CONSTANTS AT ITS TOP. The level is struck into the
 * money constants as the first thing a press does (Game.nextMonth(),
 * strikeLevel() then Game.restrikeMoneyConstants()), at the level the last
 * month ended on - so the month lives at one level from its first statement
 * to the next press, and a constant read between the presses (the pension in
 * the header's EARNED, a build card's cost) is the month's, as every other
 * price is. The struck level is saved beside the anchor's own, so a load
 * strikes the constants where the month that was saved had them. What Game
 * strikes for itself from the level (the FIXED grant, the rebates, the issue
 * fee) reads getExpectedLevel(), which inside a month is the struck level and
 * between the presses is the one the next press strikes at - so a bill read
 * before a month runs is the bill it pays.
 *
 * The level is drift-only. A save from before 0.7.42 seeds it at 1.0, because
 * its constants are still at founding money and nothing should jump on the
 * load; a level catch-up to the index was measured to be a unit root with the
 * floor. A reform does not touch it - it is a ratio, and a constant is struck
 * as founding / unit x level.
 *
 * @author Jerus
 */
public class Expectations {

    /* =====================================================================
       THE DIALS (spec-inflation.md, section 2.1 and star 14)
       ===================================================================== */

    /** Months recent inflation is smoothed over, as an exponential average: a twelfth of the gap a month. */
    public static final int ADAPT_MONTHS = 12;

    /** How far smoothed inflation may sit from the target, a fraction a year, and still count as on target: one point. */
    public static final double TOLERANCE = .01;

    /** The miss past TOLERANCE that costs credibility at the full LOSS_MONTHS speed: four points more, five off target in all. */
    public static final double MISS_SCALE = .04;

    /** Months over which credibility falls toward KMIN on a full miss nobody leans against: a twenty-fourth of the distance a month, half of it gone in about seventeen. */
    public static final int LOSS_MONTHS = 24;

    /** Months over which credibility climbs toward KMAX on target: a sixtieth of the distance a month, about five years to rebuild. */
    public static final int GAIN_MONTHS = 60;

    /** The least anyone believes the bank: a quarter of expected inflation stays the target however long it misses (.1 was measured to lock the founding at 10%). */
    public static final double KMIN = .25;

    /** The most anyone believes it: a twentieth of expected inflation is always recent experience. */
    public static final double KMAX = .95;

    /** Where a new city, and a save from before the anchor, starts: a bank believed more than not, with something to earn. */
    public static final double KSEED = .80;

    /** The least inflation anybody expects, a fraction a year: the floor under the deflation attractor (minus one per cent). */
    public static final double EXPECTED_FLOOR = -.01;

    /** The share of the stance, the real-rate gap held, taken off expected inflation (MA2): a twentieth of a point a point, calibrated to Jerus's one point (the least of the prototypes' steps, none, .05 and .10, that passes law 6, MonetaryCheck's pooled disinflation from 3% to 40%), not a cited size, and under the literature's ceiling (Ball 1997; Romer and Romer through Coibion 2012: 0.4-0.6 a year a point); the 80 is its judge. */
    public static final double STANCE_RESPONSE = .05;

    /** Months a real-rate gap takes to build into the stance, as an exponential average: a twelfth of the gap a month, as a rate's pull on demand reaches prices over about a year. */
    public static final int STANCE_MONTHS = 12;

    /* =====================================================================
       THE STATE - ten slots saved: four numbers and whether they are seeded, the level the month is struck at, the month's lean and its move in credibility as records,
       the auction's premium (CBK2) and the stance (MA2)
       ===================================================================== */

    private double credibility = KSEED;
    private double smoothed = DebtManager.DEFAULT_INFLATION_TARGET;
    private double expected = DebtManager.DEFAULT_INFLATION_TARGET;
    private double level = 1.0;
    /** True once seeded - by a new game's first month, or an old save's load. */
    private boolean seeded;
    /** This month's lean against the miss, 0 to 1 - a record for the screens; nothing reads it back. */
    private double lean;
    /** The level the money constants are struck at this month: the expected level as the month began (strikeLevel()). */
    private double struck = 1.0;
    /** This month's move in credibility, the month's own less the last's (0.7.45): a record for NEEDS YOU and the Policy tab - nothing reads it back. 0 before the basket is based and the month the anchor is seeded. */
    private double step;
    /** The real policy rate's gap from its neutral, built over STANCE_MONTHS (MA2): expected inflation stands STANCE_RESPONSE of it under the anchor. 0 before the basket is based. */
    private double stance;

    /** The stance, a fraction a year: the real policy rate's gap from its neutral as the months have built it (MA2). Over 0 the bank holds the city tight. */
    public double getStance() { return stance; }

    /** How far the city believes the bank, KMIN to KMAX. */
    public double getCredibility() { return credibility; }

    /** Year-on-year inflation smoothed over ADAPT_MONTHS, a fraction a year. */
    public double getSmoothedInflation() { return smoothed; }

    /** What the city expects inflation to be, a fraction a year: the target before the basket is based. */
    public double getExpectedInflation() { return expected; }

    /** What it expects prices to be against founding: 1.0 until the basket is based, then compounding at expected inflation. Every Pe-struck money constant is founding / unit times this. */
    public double getExpectedLevel() { return level; }

    /** How hard the bank leaned against the miss this month, 0 to 1 (0 on target, or the wrong way). */
    public double getLean() { return lean; }

    /** The level this month's money constants are struck at: the expected level the last month ended on (THE MONTH STRIKES ITS CONSTANTS AT ITS TOP). What a Pe-struck price is founding / unit times. */
    public double getStruckLevel() { return struck; }

    /** How far credibility moved this month, a fraction (0.7.45): negative is trust lost. 0 before the basket is based and the month the anchor is seeded - a record, saved as the eighth slot. */
    public double getCredibilityStep() { return step; }

    /** How far smoothed inflation - what credibility is judged on - sits from a target, a fraction a year: positive is over it (0.7.45). Pure. */
    public double missFrom(double target) { return smoothed - target; }

    /** The top of a month: the constants are to be struck at the level the last month ended on. Returns it. */
    public double strikeLevel() {
        struck = level;
        return struck;
    }

    /** Expected inflation as a month's growth: (1 + expected) to the twelfth, less one. */
    public double monthlyExpected() { return Math.pow(1 + expected, 1.0 / 12) - 1; }

    /* =====================================================================
       THE MONTH
       ===================================================================== */

    /**
     * One month, read straight after the price index has taken its month.
     *
     * @param index   the price index, just struck
     * @param target  the inflation target, a fraction a year
     * @param policy  the policy rate this month
     * @param neutral the neutral nominal rate (DebtManager.neutralRate()): the Standard rule's rate on target; less the target, the neutral real rate the stance reads the policy rate's real rate against (MA2)
     * @param rule    what holding the target takes at this year's inflation, inside the dial: the Standard rule's
     *                advice (DebtManager.holdingRate()), whatever the bank's strictness (0.7.52) - the rule's own at Standard;
     *                while the smoothing rule holds the dial, that advice on the rule's path (ASH2-H, DebtManager.holdingPath()),
     *                so the rule's own lag is not read as a bank that does not lean
     */
    public void takeMonth(PriceIndex index, double target, double policy, double neutral, double rule) {
        boolean seedingNow = !seeded;
        if (!seeded) seed(index, target);
        step = 0;
        // A peg's break this month (pegBroke(), after the reprice and before this)
        // is in the month's move: the record is the month's whole loss of trust.
        double dent = dented;
        dented = 0;
        // BEFORE THE BASKET IS BASED there is no inflation to read: everyone
        // expects the target, the level is founding's, and credibility waits.
        if (!index.isBased()) {
            level = 1.0;
            expected = target;
            smoothed = target;
            lean = 0;
            stance = 0;
            return;
        }
        double before = credibility + dent;
        double inflation = index.hasRate() ? index.inflation() : target;
        smoothed += (inflation - smoothed) / ADAPT_MONTHS;
        double miss = Math.abs(smoothed - target);

        // THE LEAN: how far from neutral toward the advice the rate stands -
        // `rule`, what holding the target takes, the Standard rule's at any
        // strictness since 0.7.52 - when the advice says to fight the miss:
        // above neutral against inflation over target, below it against
        // inflation under.
        double leaning = 0;
        if (smoothed > target && rule > neutral) leaning = (policy - neutral) / (rule - neutral);
        else if (smoothed < target && rule < neutral) leaning = (neutral - policy) / (neutral - rule);
        lean = Math.max(0, Math.min(1, leaning));

        if (miss <= TOLERANCE) {
            credibility += (KMAX - credibility) / GAIN_MONTHS;
        } else {
            credibility -= (credibility - KMIN) / LOSS_MONTHS
                    * Math.min(1, (miss - TOLERANCE) / MISS_SCALE) * (1 - lean);
        }
        credibility = Math.max(KMIN, Math.min(KMAX, credibility));
        // ...and the month's move, for the screens (0.7.45): none the month it was seeded.
        step = seedingNow ? 0 : credibility - before;
        // THE STANCE (MA2): the real policy rate, last month's expected inflation its deflator, less the neutral real rate, built over STANCE_MONTHS;
        // the anchor stands STANCE_RESPONSE of it lower, a tight rate's slack priced in before it comes.
        stance += ((policy - expected) - (neutral - target) - stance) / STANCE_MONTHS;
        double anchored = credibility * target + (1 - credibility) * smoothed - STANCE_RESPONSE * stance;
        // ...and what lending the treasury at auction adds, struck by financed() just before (CBK2): none without it.
        expected = Math.max(EXPECTED_FLOOR, premium > 0 ? anchored + premium : anchored);
        level *= Math.pow(1 + expected, 1.0 / 12);
    }

    /* ---------------- THE COST OF LENDING THE TREASURY AT AUCTION (CBK2) ----------------

       Jerus, 2026-11-26: "when you issue debt the ability to just issue
       directly to the central bank? if real life is not like that then no".
       Real life allows it in a few places (the Bank of Canada bids at its
       government's auctions) and forbids it in most (the Federal Reserve
       Act's s.14(b) since 1935, TFEU Article 123, Japan's Public Finance Act
       Article 5); where a central bank has financed its treasury at scale,
       people stopped believing it. HoldingsRules' law opens the auction share;
       Game tells this class each month what the bank has lent the treasury
       there lately, as a share of a year's GDP (CentralBank.turnFinancing()),
       before takeMonth(), as pegBroke() is told a break.

       THE CALIBRATION, from the cases (docs/queue/CBK2-notes.md, "Reality
       checked"): episodes of about 1-3% of GDP a year stayed anchored -
       Indonesia's burden sharing (about 3%, 2%, 1.4% of GDP, 2020-22), the
       emerging markets' 2020 purchases (1% of GDP moved expectations 0.04
       points, IMF DP/2022/001) - and those of about 7% became unanchored
       within a year: Argentina 2020 (7.4% of GDP; the survey's expectation 40%
       to 49% in about three months), Ghana 2022 (7.2%; inflation 12.6% to 54%,
       the cedi down 30%). So: nothing up to FINANCING_ANCHORED, the full cost
       at FINANCING_UNANCHORED, in a straight line between. The full cost takes
       a FINANCING_LOSS_MONTHS-th of the way to KMIN a month - expectations
       moved within one to three months in both - and adds up to
       FINANCING_PREMIUM to expected inflation, Argentina's nine points, in
       proportion to the trust already lost (IMF: low independence about
       triples the effect). Bounded both ways: credibility never under KMIN,
       the premium never over FINANCING_PREMIUM. The currency weakens through
       the one road expected inflation takes to it, the real rate gap
       (Game.realRateDifferential()). Credibility climbs back only as it
       always does, on target at GAIN_MONTHS.
       ------------------------------------------------------------------------------------ */

    /** What the bank may lend the treasury at auction a year, as a share of GDP, and cost nothing in trust: three per cent, Indonesia 2020 (anchored) and the IMF's line under which a financed deficit showed no link to inflation. */
    public static final double FINANCING_ANCHORED = .03;
    /** ...and where it costs its full: seven per cent a year, Argentina 2020's 7.4% and Ghana 2022's 7.2%, both unanchored within a year. */
    public static final double FINANCING_UNANCHORED = .07;
    /** Months over which credibility falls toward KMIN at the full cost: a sixth of the distance a month, as expectations moved within three months in both. */
    public static final double FINANCING_LOSS_MONTHS = 6;
    /** The most it adds to expected inflation, a fraction a year: nine points, Argentina's survey in the three months after it began. */
    public static final double FINANCING_PREMIUM = .09;

    /** What lending the treasury at auction adds to expected inflation this month, struck by financed(); saved so a reloaded page reads it. */
    private double premium;

    /** What lending the treasury at auction adds to expected inflation this month, a fraction a year (CBK2). */
    public double getFinancingPremium() { return premium; }

    /** How much of the full cost lending this share of a year's GDP brings, 0 to 1: nothing to FINANCING_ANCHORED, all at FINANCING_UNANCHORED. Pure. */
    public static double financingStrength(double shareOfGdp) {
        if (!(shareOfGdp > FINANCING_ANCHORED)) return 0;
        return Math.min(1, (shareOfGdp - FINANCING_ANCHORED) / (FINANCING_UNANCHORED - FINANCING_ANCHORED));
    }

    /**
     * The bank has lent the treasury this share of a year's GDP at auction
     * lately (CentralBank.turnFinancing()): credibility falls its share of the
     * full cost of a FINANCING_LOSS_MONTHS-th of the way to KMIN, at once, and
     * the month's premium is struck. Called before takeMonth(), which prices
     * both and counts the fall in the month's move. Nothing lent changes nothing.
     */
    public void financed(double shareOfGdp) {
        double x = financingStrength(shareOfGdp);
        if (!(x > 0)) {
            premium = 0;
            return;
        }
        double was = credibility;
        credibility -= (credibility - KMIN) * x / FINANCING_LOSS_MONTHS;
        credibility = Math.max(KMIN, Math.min(KMAX, credibility));
        dented += was - credibility;
        premium = FINANCING_PREMIUM * x * (KMAX - credibility) / (KMAX - KMIN);
    }

    /**
     * Seeds a city with no anchor yet: a new game's first month, or a save
     * from before 0.7.42 on its load. Credibility at KSEED, smoothed inflation
     * at the year's rate if the index has one (the target if not), and the
     * level at 1.0 - the constants are still at founding money.
     */
    public void seed(PriceIndex index, double target) {
        credibility = KSEED;
        dented = 0;
        smoothed = index != null && index.hasRate() ? index.inflation() : target;
        expected = Math.max(EXPECTED_FLOOR, credibility * target + (1 - credibility) * smoothed);
        level = 1.0;
        struck = 1.0;
        lean = 0;
        step = 0;
        stance = 0;
        seeded = true;
    }

    /** The share of the way to KMIN that credibility falls the month a peg breaks (XR2, est.): a bank that promised a rate and could not keep it is believed half as much as it was above the floor. */
    public static final double PEG_BREAK_DENT = .5;

    /**
     * A peg broke this month (ForeignAccounts, THE REGIMES; Game, right after
     * the reprice): credibility falls PEG_BREAK_DENT of the way to KMIN, at
     * once. The same month's takeMonth(), which Game calls after it, prices it
     * into expected inflation and counts it in the month's move, and
     * credibility then climbs back at GAIN_MONTHS only while inflation sits on
     * target.
     */
    public void pegBroke() {
        double was = credibility;
        credibility -= PEG_BREAK_DENT * (credibility - KMIN);
        credibility = Math.max(KMIN, Math.min(KMAX, credibility));
        dented += was - credibility;
    }

    /** What pegBroke() took this month, for takeMonth()'s record of the month's move; struck and cleared there, the same month, so never saved. */
    private double dented;

    /** A new game: unseeded, at the defaults; its first month seeds it at the city's target. */
    public void reset() {
        credibility = KSEED;
        dented = 0;
        smoothed = expected = DebtManager.DEFAULT_INFLATION_TARGET;
        level = 1.0;
        struck = 1.0;
        lean = 0;
        step = 0;
        premium = 0;
        stance = 0;
        seeded = false;
    }

    /* -------------------------------- carrying -------------------------------- */

    /** The slots a save carries: credibility, smoothed, expected, level, seeded - then the lean, the level the month's constants are struck at, and (0.7.45) the month's move in credibility; (CBK2) the month's premium for lending the treasury at auction; and (MA2) the stance. */
    public static final int SAVE_SLOTS = 10;

    /** The state as the save carries it: DataSave.expectations. ORDER IS THE FORMAT; new slots go on the end. */
    public double[] toSaveArray() {
        return new double[] { credibility, smoothed, expected, level, seeded ? 1 : 0, lean, struck, step, premium, stance };
    }

    /**
     * @return false for an array too short to be this class's (null on a save
     *         from before 0.7.42), with nothing changed - the load path then
     *         seeds it (seed()).
     */
    public boolean restore(double[] saved) {
        if (saved == null || saved.length < 5) return false;
        credibility = Math.max(KMIN, Math.min(KMAX, saved[0]));
        smoothed = saved[1];
        expected = saved[2];
        level = saved[3] > 0 ? saved[3] : 1.0;
        seeded = saved[4] > .5;
        lean = saved.length > 5 ? saved[5] : 0;
        struck = saved.length > 6 && saved[6] > 0 ? saved[6] : level;
        // A save from before 0.7.45 has no step: nothing moved the month it loads.
        step = saved.length > 7 && Double.isFinite(saved[7]) ? saved[7] : 0;
        // ...and one from before CBK2 had lent the treasury nothing at auction: no premium.
        premium = saved.length > 8 && saved[8] > 0 ? saved[8] : 0;
        // ...and one from before MA2 had no stance: it builds from the load, a twelfth of the gap a month.
        stance = saved.length > 9 && Double.isFinite(saved[9]) ? saved[9] : 0;
        return true;
    }
}
