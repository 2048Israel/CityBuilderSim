package ham.citybuildersim;

import ham.citybuildersim.sectors.Agriculture;
import ham.citybuildersim.sectors.CoalMining;
import ham.citybuildersim.sectors.ExtractionSector;
import ham.citybuildersim.sectors.FoodProcessing;
import ham.citybuildersim.sectors.Forestry;
import ham.citybuildersim.sectors.Manufacturing;
import ham.citybuildersim.sectors.Refining;
import ham.citybuildersim.sectors.SpreadPlanner;
import ham.citybuildersim.sectors.WoodProducts;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.function.DoubleFunction;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Proves the currency under a central bank (0.7.2): the rate answers to the
 * real rate, the vault is spent defending it, and the dial and the carry
 * appetite have lost their stops. Not part of the game.
 *
 * WHY THIS EXISTS. Jerus: "i think we need to uncap the rate... but if we
 * do... what happens to everyone?" Until 0.7.2 repriceCurrency() moved the
 * rate by the whole inflation differential every month, unbounded, while the
 * support a high rate gave it saturated at 13 points over the world (the
 * old MAX_RATE_PRESSURE .8 over the old ForeignAccounts.RATE_PULL 6), the
 * hot money's appetite at six (CapitalFlows.MAX_SPREAD) and the dial at 25%
 * (DebtManager.MAX_POLICY_RATE). So a city whose prices rose 40% a year saw
 * its currency fall 40% a year by rule, whatever its central bank did - the
 * 0.6.9 year book, a-reserve-defends-a-currency.md section 1 - and the
 * vault's absorption cost nothing: no dollar ever left it. The design is
 * the-central-bank.md section 8; the batch is its D.
 *
 * What it has to prove, a section each, every one a fixture that causes the
 * condition rather than waiting for it:
 *
 *   1. THE REAL RATE HOLDS THE CURRENCY AT A LEVEL, AND THE INFLATION
 *      DIFFERENTIAL REACHES IT ONLY THROUGH PARITY'S TREND (restated for XR1,
 *      docs/studies/spec-exchange-rates.md 3.2-3.3: the 0.7.2 premise that
 *      inflation moves no rate by rule is retired, parity's trend is followed
 *      one for one). A quiet-market currency, trade in balance, the vault
 *      empty (so the cover's premium is RISK_PREMIUM), parity held at 1.2
 *      with the city at 20% and the world at 2%: after 120 months under each
 *      of three dials the rate is the trend and the real gap's, the balance's
 *      and the cover's levels reached, to the model's own getters; a dial that
 *      pays over the world's real rate holds it under the neutral dial's, one
 *      that pays under it over it, and the neutral dial's is parity's trend
 *      times the cover's premium alone.
 *   2. INFLATION MOVES THE RATE WITH PARITY'S TREND AND NO FURTHER: with the
 *      real gap at nothing, no deficit, the vault at THIN_COVER or more and
 *      the market quiet, ten months of 40% inflation put each month's rate on
 *      getParityTrend(), and the rate ends above where it began.
 *   3. THE DEFENCE SPENDS. A vault of US$10M at six months' cover against a
 *      month with a US$2M deficit and a month the D$ would fall by more than
 *      the deficit's cap sells exactly absorption() x US$2M; the vault falls
 *      by it; the sale lifts the D$ by INTERVENTION_IMPACT x what it fetched
 *      over a year of GDP (the intervention's move, which replaces the old
 *      damping of a push); cover falls. An empty vault sells nothing and
 *      lifts nothing. A surplus month with the currency rising sells nothing
 *      and buys nothing. A vault of US$500k against the same deficit sells
 *      all of it and meets 500k / 2M of it, not absorption(). New in XR1
 *      (the lean smooths): a small fall sells only what takes back
 *      absorption() of it.
 *   4. WHAT IT FETCHES IS THE CENTRAL BANK'S CAPITAL, NOT MONEY DESTROYED.
 *      On a bare balance sheet: the sale leaves M0, issued and retired
 *      exactly where they were, takes equity down by exactly what the dollars
 *      fetched at the rate they were sold at (the vault's fall), and leaves
 *      the remittance, the loss carried and the month's profit alone. In a
 *      real city, the month it is defended (CAUSED, FS10: after WARM_MONTHS
 *      of the town's play, the last reprice's shadow put FALL_PLACED under
 *      the rate through the saved array, and hot money placed at its largest
 *      position to leave, a fall and a deficit) and every month of ten years
 *      after (played): M0 moves by the money made and nothing else, nothing is retired
 *      but what the named operations take back, the audit closes and
 *      declares nothing for the defence, the remittance is the month's
 *      profit, and equity less the vault is what the bank owes; a save keeps
 *      the sale and the equity line. And every month Game hands the currency
 *      the real rate differential, struck on the same two inflations parity
 *      is.
 *   5. THE STOPS ARE GONE: the dial takes 60%; the autopilot sets a rule's
 *      rate past the old 25% stop; and the hot money's appetite at twenty
 *      points is larger than at six and stops at MAX_SPREAD.
 *   6. AND SO IS THE CURRENCY'S (0.7.3). Jerus, on the guard of 100: "Better
 *      to have it exceed otherwise one can just ignore once at 100." A parity
 *      of 150 takes the rate there as the trend arrives - past 100, where
 *      the old guard held it - and the dollar debt's revaluation follows the
 *      rate that far: a real city's month, put at the extreme, books the whole
 *      of the move as CD7's line (CD9b). The same the other way past .01, at a parity of .005.
 *      And a reform still scales the guards, now a billion either way, with
 *      the unit - and the reformed currency moves exactly as the unreformed
 *      one would.
 *
 *   7. THE SIGN (UX8). The city's money is written with its one sign, and a
 *      foreign money with a mark that is never that sign nor another money's,
 *      whatever sign the city chose: where two moneys meet - a rate, the vault,
 *      the paper abroad - the two can be told apart. Until UX8 the city's own
 *      was marked there instead ("D$"), so one sum read "$5.3T" on a page and
 *      "D$5.3T" on the next. And every mark a page writes, the debt desk's box
 *      reads (REV-UX8).
 *   8. WHAT A CITY KEEPS IS IN ITS OWN MONEY (REV-UX8). Two cities in one
 *      program, one of "kr" and one of "€", each deciding and playing months
 *      with the other's money on the window: the peg's anchor is marked, and a
 *      decision, a plot's receipt, the treasury's lines and the investors'
 *      words are written, in the money of the city that keeps them. A reform
 *      converts the decisions' local amounts and rates, through the save,
 *      including the loss and below-hurdle refusals of a mine and a logging camp.
 *
 * Numbering is the running order. Money is in thousands, as everywhere.
 *
 * @author Jerus
 */
public class CurrencyCheck {

    static int fails = 0;
    static PrintStream out;
    static PrintStream quiet;

    static void assertTrue(String label, boolean ok) {
        if (!ok) fails++;
        out.printf("%-66s %s%n", label, ok ? "OK" : "FAIL");
    }

    static void close(String label, double actual, double expected, double tol) {
        boolean ok = Math.abs(actual - expected) <= tol;
        if (!ok) {
            fails++;
            out.printf("%-66s FAIL  %,.9f != %,.9f%n", label, actual, expected);
        } else {
            out.printf("%-66s OK%n", label);
        }
    }

    /** The dial's stop until 0.7.2, for the assertion that it is gone. */
    static final double OLD_DIAL_STOP = .25;

    /** The hot money's old stop, likewise: six points. */
    static final double OLD_SPREAD_STOP = .06;

    /** The currency's guard above until 0.7.3, a hundred local dollars to one of theirs - for the assertions that a rate goes past it. */
    static final double OLD_MAX_RATE = 100;

    /** ...and below, a hundredth. */
    static final double OLD_MIN_RATE = .01;

    /** A synthetic month: the trade and the financial account are all takeMonth() reads. */
    static MoneyAudit.Result month(double exports, double imports, double capitalIn, double capitalOut) {
        double[] f = new double[12];
        f[0] = exports;
        f[1] = imports;
        f[4] = capitalIn;
        f[5] = capitalOut;
        return new MoneyAudit.Result(0, 0, 0, exports + capitalIn, imports + capitalOut, 0, "", f);
    }

    /** The months a fixture trades before its test month: 24, the currency's settling months until XR1, and a year more for the trailing figures to settle. */
    static final int TRADING_MONTHS = 24 + 12;

    /** A currency that has traded the same month, over and over, for TRADING_MONTHS: its market quiet (a bare ForeignAccounts is unseeded) and not yet repriced. */
    static ForeignAccounts settled(double exports, double imports, double gdp) {
        ForeignAccounts fx = new ForeignAccounts();
        for (int m = 0; m < TRADING_MONTHS; m++) {
            fx.takeMonth(month(exports, imports, 0, 0), gdp);
        }
        return fx;
    }

    /** What a sale of what the defence fetched lifts the D$ by, in logs (ForeignAccounts, THE FLOAT, step 7): the interventions' rule (INTERVENTION_IMPACT x the local money over a year of the GDP the model weighs it against, bounded past INTERVENTION_LINEAR of it, XI1). */
    static double lift(ForeignAccounts fx) {
        return ForeignAccounts.interventionMove(fx.getDefenceLocal(), 12 * fx.getGdpTrailing());
    }

    public static void main(String[] args) throws Exception {
        out = System.out;
        quiet = new PrintStream(new OutputStream() { @Override public void write(int b) { } });

        realRate();
        spiral();
        defence();
        capital();
        uncapped();
        unguarded();
        theSign();
        twoCities();

        out.println(fails == 0 ? "\nAll checks passed." : "\n" + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    /* ================= 1. the real rate holds a level; inflation arrives through parity's trend ================= */
    static void realRate() {
        out.println("--- 1. the real rate holds the currency at a level, and the inflation differential reaches it only through parity's trend ---");

        // RESTATED FOR XR1 (docs/studies/spec-exchange-rates.md 3.2 and 3.3). Two kinds
        // of line below. (a) THE SAME PREMISE, MEASURED THE NEW WAY, its label as it was:
        // the fixture, and the direction (paying over the world's real rate strengthens the
        // rate, under it weakens it), read against the neutral dial's rate instead of the
        // pull-only rate. (b) A PREMISE A DECIDED CALL REPLACES, with the call quoted
        // beside it: 0.7.2's "the inflation differential moves no rate by rule" and the
        // real gap's push by RATE_PULL are replaced by section 3.2 (parity's trend is
        // followed one for one) and 3.3 (the gap is a level), and section 5's XR1 row
        // retires "REVERSION's pull, the anchored drift, RATE_PULL's push and SETTLING_MONTHS".
        final double worldInflation = .02, cityInflation = .20;
        // Trade in balance and equal to output: no balance level, openness one, so
        // the gate is fully open.
        final double trade = 3_000, gdp = 6_000;
        // The city's prices a fifth over the world's: parity 1.2 against a rate of 1,
        // so the trend has a distance to arrive from.
        final double cityLevel = 1.2;
        final double worldReal = DebtManager.WORLD_BASE_RATE - worldInflation;

        double[] dials = { .25, .10, cityInflation + worldReal };
        String[] names = { "a dial of 25%", "a dial of 10%", "a dial at the world's real rate plus the city's inflation" };
        ForeignAccounts[] fxs = new ForeignAccounts[dials.length];
        for (int i = 0; i < dials.length; i++) {
            ForeignAccounts fx = settled(trade, trade, gdp);
            fxs[i] = fx;
            double gap = (dials[i] - cityInflation) - worldReal;
            if (i == 0) {
                assertTrue("fixture: past settling, trade in balance, the vault empty",
                        fx.balanceTarget() == 0 && fx.getReservesUsd() == 0);
                close("fixture: ...and the whole economy trades, so openness is one", fx.getOpenness(), 1, 0);
                // New in XR1: the market is quiet (a bare ForeignAccounts is unseeded), and the empty
                // vault costs the whole risk premium, which is part of the expected figure below.
                assertTrue("fixture: the market is quiet, and the empty vault costs the whole risk premium",
                        !fx.isMarketSeeded() && Math.abs(fx.coverTarget() - ForeignAccounts.RISK_PREMIUM) < 1e-12);
            }
            double r0 = fx.getRate();
            for (int m = 0; m < 120; m++) {
                fx.takeMonth(month(trade, trade, 0, 0), gdp);
                fx.setParity(cityLevel, 1.0, cityInflation, worldInflation);
                fx.setRealRateDifferential(gap);
                fx.repriceCurrency();
            }
            double expected = fx.getParityTrend() * Math.exp(fx.gate()
                    * (fx.getGapReached() + fx.getBalanceReached() + fx.getCoverReached()));
            out.printf("   %s: real gap %+.2f points, the rate %.6f -> %.6f after 120 months"
                    + " (trend %.6f, the gap's level reached %+.4f, the cover's %+.4f)%n", names[i], gap * 100, r0,
                    fx.getRate(), fx.getParityTrend(), fx.getGapReached(), fx.getCoverReached());
            // (b) replaces "...by exactly -((real gap + the expected reversion) x RATE_PULL) x DRIFT_SPEED,
            // and the parity pull" (and "...by exactly the mirror"): star 8, "whatever real life does" (spec
            // section 6, Jerus) - the real gap holds a level (3.3), 60% at once and the rest building, not a push.
            close("after 120 months, " + names[i] + ": the rate is the trend and the three levels reached",
                    fx.getRate(), expected, 1e-9);
        }
        ForeignAccounts dear = fxs[0], cheap = fxs[1], neutral = fxs[2];
        assertTrue("paying over the world in real terms strengthens the rate", dear.getRate() < neutral.getRate());
        assertTrue("paying under it weakens the rate", cheap.getRate() > neutral.getRate());
        // (b) replaces "at the world's real rate the rate moves by the parity pull and the expected
        // reversion alone": spec 3.2 follows parity's trend one for one, and section 5's XR1 row retires
        // "REVERSION's pull" and the UIP level.
        close("at the world's real rate the rate is parity's trend times the cover's premium alone",
                neutral.getRate(), neutral.getParityTrend() * Math.exp(neutral.gate() * neutral.getCoverReached()), 1e-9);
        // New in XR1: the trend is the parity the city was handed.
        close("...and parity's trend is the parity it was handed, held for 120 months",
                neutral.getParityTrend(), neutral.getParity(), 1e-9);
        // (b) replaces "...so the inflation differential no longer moves the rate directly" (0.7.2): spec 3.2,
        // "The spiral of 0.7.2" - the drift form deleted then returns slowed, the gap passing into the rate
        // through parity's trend one for one; star 2, "Basket, rent capped", is what parity is struck from.
        assertTrue("...so the inflation differential reaches the rate only through the parity it raises",
                neutral.inflationGap() > .1 && Math.abs(neutral.getGapReached()) < 1e-12);
    }

    /* ================= 2. inflation moves the rate with parity's trend, and no further ================= */
    static void spiral() {
        out.println("\n--- 2. ten months of inflation move the rate with parity's trend and no further ---");

        // RESTATED FOR XR1 (spec 3.2). The fixture is the old one, measured the new way (a);
        // the 0.7.2 premise that with the real gap at nothing and no outflow the rate moves by
        // the parity pull alone is retired with the pull (section 5's XR1 row: "REVERSION's
        // pull ... retired"): the rate follows parity's trend one for one (b).
        final double worldInflation = .02, cityInflation = .40;
        final double worldReal = DebtManager.WORLD_BASE_RATE - worldInflation;
        final double dial = cityInflation + worldReal;
        final double trade = 3_000, gdp = 6_000;

        ForeignAccounts fx = settled(trade, trade, gdp);
        // A vault at THIN_COVER or more, so no premium; its purchase is the fixture's set-up,
        // not a purchase under test, so the rate forgets it (forgetDealing()) as it forgets a founding's.
        fx.buyReserves(fx.monthlyImports() * 2 * ForeignAccounts.THIN_COVER);
        fx.forgetDealing();
        double level = 1.0, monthly = Math.pow(1 + cityInflation, 1 / 12.0);
        double r0 = fx.getRate(), worst = 0;
        boolean quiet_ = fx.importCover() >= ForeignAccounts.THIN_COVER;
        for (int m = 0; m < 10; m++) {
            fx.startMonth();
            fx.takeMonth(month(trade, trade, 0, 0), gdp);
            level *= monthly;
            fx.setParity(level, 1.0, cityInflation, worldInflation);
            fx.setRealRateDifferential((dial - cityInflation) - worldReal);
            quiet_ &= fx.balanceTarget() == 0 && fx.coverTarget() == 0 && fx.monthDeficitUsd() == 0;
            fx.repriceCurrency();
            worst = Math.max(worst, Math.abs(fx.getRate() - fx.getParityTrend()));
        }
        out.printf("   ten months of 40%% inflation: the rate %.6f from %.6f, parity %.6f, its trend %.6f%n",
                fx.getRate(), r0, fx.getParity(), fx.getParityTrend());
        assertTrue("fixture: ten months with no push and no deficit", quiet_);
        // (b) replaces "with the real gap at nothing and no outflow, the rate moves by the parity pull and the
        // expected reversion alone": spec 3.2, parity's trend followed one for one.
        close("each month the rate is parity's trend, and nothing else moved it", worst, 0, 1e-12);
        // (b) replaces "...where the inflation drift would have carried it a third weaker" (the old drift is retired,
        // section 5's XR1 row "the anchored drift"): the rate now follows the inflation.
        assertTrue("...and after ten months it is above where it began: it followed the inflation", fx.getRate() > r0);
    }

    /* ================= 3. the defence spends ================= */

    /**
     * A currency past settling on a trailing deficit, a vault of this many
     * dollars bought at 1.00, and then the month under test: the same trade
     * and this much capital leaving.
     */
    static ForeignAccounts defended(double exports, double imports, double gdp, double vaultUsd,
                                    double capitalOut) {
        return defended(exports, imports, gdp, vaultUsd, capitalOut, 0);
    }

    /** ...and, when `settlingOut` is more than nothing, that much capital leaving every month of the settling too: a chronic deficit, so the trailing balance is the month's own. */
    static ForeignAccounts defended(double exports, double imports, double gdp, double vaultUsd,
                                    double capitalOut, double settlingOut) {
        ForeignAccounts fx = new ForeignAccounts();
        for (int m = 0; m < TRADING_MONTHS; m++) {
            fx.takeMonth(month(exports, imports, 0, settlingOut), gdp);
        }
        fx.buyReserves(vaultUsd * fx.getRate());
        // The vault is the fixture's set-up, not a purchase under test: the rate forgets it
        // (forgetDealing()), or the next reprice would feel it as an intervention.
        fx.forgetDealing();
        fx.startMonth();
        fx.takeMonth(month(exports, imports, 0, capitalOut), gdp);
        return fx;
    }

    /** The dollars it takes to take back `absorption` of a fall of `fall` (logs) at INTERVENTION_IMPACT, on a GDP and a rate (ForeignAccounts, THE FLOAT, step 7): the need. */
    static double need(double absorption, double fall, double gdpTrailing, double rate) {
        return absorption * fall * 12 * gdpTrailing / ForeignAccounts.INTERVENTION_IMPACT / rate;
    }

    /** What the lean sells in a month the D$ would fall by `fall`: the need, at most absorption() x the month's deficit, at most the vault; nothing on a rise or with no deficit. All read before the reprice but the fall (getLastWouldBeMove(), the figure the model leans on). */
    static double expectedSale(double absorption, double fall, double gdpTrailing, double rate, double deficitUsd, double vaultUsd) {
        if (!(fall > 0) || !(deficitUsd > 0)) return 0;
        return Math.min(need(absorption, fall, gdpTrailing, rate), Math.min(absorption * deficitUsd, vaultUsd));
    }

    /**
     * The fall the FIRST reprice of a fixture from defended() makes, from its figures alone
     * (the rate at 1.00, nothing repriced before, the market quiet, parity at 1): the gated
     * gap, balance and cover levels reached in one month - so a fixture's regime (the need
     * binds, the deficit's cap binds, the vault binds) is caused by its figures and asserted
     * before the reprice, not read off it.
     */
    static double firstFall(ForeignAccounts fx, double gap) {
        double build = 1 - Math.pow(.5, 1 / ForeignAccounts.GAP_BUILD_HALF_LIFE);
        double gapReached = (ForeignAccounts.GAP_IMPACT + (1 - ForeignAccounts.GAP_IMPACT) * build)
                * ForeignAccounts.gapLevelFor(gap);
        return fx.gate() * (gapReached + ForeignAccounts.MARKET_SPEED * fx.balanceTarget()
                + ForeignAccounts.MARKET_SPEED * fx.coverTarget());
    }

    static void defence() {
        out.println("\n--- 3. the defence sells the vault's dollars, and what it sells lifts the D$ ---");

        // RESTATED FOR XR1 (spec 3.6's last point; the lean smooths). The defence now sells
        // what takes back absorption() of the month's fall - the move the gated
        // fundamentals and the market alone would make, getLastWouldBeMove() - and no more
        // than absorption() x the month's deficit (the most anyone came to the window for),
        // or than the vault holds. The main fixtures below are built so that the deficit's
        // cap binds, and then the old premises hold as they were, label for label (a): the
        // central bank sells absorption() x the deficit, to the cent; a US$500k vault against
        // a US$2M deficit sells all of it. What the old section called the damping of a push
        // is the sale's lift on the D$, INTERVENTION_IMPACT x what it fetched over a year's GDP
        // (b): star 7, "Interventions move the rate, at the real size" (spec section 6,
        // Jerus: "Yes, real size"); 3.6's last point puts the defence's sale through that channel.
        // New in XR1: the small fall, where the need binds, is asserted on its own below.

        // A US$10M vault is six months of these imports: exactly the cover
        // that earns the most damping there is.
        final double vault = 10_000;
        final double imports = vault / ForeignAccounts.COMFORTABLE_COVER;
        final double exports = imports / 2;
        final double gdp = 20_000;
        // The month under test: the same trade, and capital leaving, so the
        // month's own accounts show a deficit of exactly US$2M - and, in the main fixture, in
        // every month of the settling too, so the trailing balance is the month's own and the
        // fall is large enough that the deficit's cap binds.
        final double deficit = 2_000;
        final double capitalOut = deficit - (imports - exports);

        ForeignAccounts full = defended(exports, imports, gdp, vault, capitalOut, capitalOut);
        double capacity = full.absorption();
        double cover = full.importCover();
        double r0 = full.getRate();
        double gdpYear = full.getGdpTrailing();
        double fall0 = firstFall(full, 0);
        assertTrue("fixture: the trailing deficit pushes the currency weaker", full.balanceTarget() > 0);
        close("fixture: the month's own accounts show a US$2M deficit", full.monthDeficitUsd(), deficit, 1e-9);
        close("fixture: the vault is at six months' cover", cover, ForeignAccounts.COMFORTABLE_COVER, 1e-9);
        close("fixture: ...so its capacity is the most there is", capacity, ForeignAccounts.MAX_ABSORPTION, 1e-12);
        close("fixture: the treasury bought nothing this month", full.getBoughtThisMonth(), 0, 0);
        // New in XR1: the rate has dealt with nothing since its last reprice, and the fall is large - the
        // need to take back absorption() of it is more than the cap, which the vault holds.
        assertTrue("fixture: the rate has dealt with nothing, and the fall is large: the need exceeds absorption() x the deficit, which the vault holds",
                full.getDealtSinceReprice() == 0 && fall0 > 0
                        && need(capacity, fall0, gdpYear, r0) > capacity * deficit && capacity * deficit < vault);

        full.repriceCurrency();
        // New in XR1: the month's move before the defence leans is a fall, and is what the fixture's figures make it.
        assertTrue("fixture: the month's move before the defence weakens the D$", full.getLastWouldBeMove() > 0);
        close("fixture: ...and is what the fixture's figures make it", full.getLastWouldBeMove(), fall0, 1e-12);
        double fall = full.getLastWouldBeMove();
        double sold = full.getDefenceUsd();
        out.printf("   a US$10,000k vault against a US$2,000k deficit, a fall of %.4f: sold US$%,.2fk, met %.0f%% of it,"
                + " the rate %.6f -> %.6f, cover %.2f -> %.2f months%n",
                fall, sold, full.getLastAbsorption() * 100, r0, full.getRate(), cover, full.importCover());
        close("the central bank sells absorption() x the deficit, to the cent", sold, capacity * deficit, 1e-9);
        // New in XR1: the same sale, read as the lean's arithmetic from the constants and the getters.
        close("...which is what the lean sells: the need, at most absorption() x the deficit, at most the vault", sold,
                expectedSale(capacity, fall, gdpYear, r0, deficit, vault), 1e-9);
        close("...and the vault falls by exactly that", full.getReservesUsd(), vault - sold, 1e-9);
        close("...at the month's rate, which is what it fetches", full.getDefenceLocal(), sold * r0, 1e-9);
        close("...and comes off the treasury's intervention record, as a sale does",
                full.getLifetimeIntervention(), vault * ForeignAccounts.OPENING_RATE - sold * r0, 1e-9);
        close("the realised absorption is what the sale met of the deficit", full.getLastAbsorption(),
                sold / deficit, 1e-12);
        // (b) replaces "the push that reached the rate is total x (1 - realised) x openness": star 7,
        // "Interventions move the rate, at the real size" (spec section 6; Jerus: "Yes, real size") - the
        // defence's sale goes through INTERVENTION_IMPACT (3.6's last point), nothing was felt before it.
        close("the sale lifted the D$ by INTERVENTION_IMPACT x what it fetched over a year's GDP: nothing was felt before, so the intervention's move is minus the lift",
                full.getMoveIntervention(), -lift(full), 1e-12);
        close("...and the move that reached the rate is the fall less the lift",
                Math.log(full.getRate() / r0), fall - lift(full), 1e-12);
        assertTrue("...which is less than absorption() of the fall: the deficit's cap held the sale back",
                lift(full) < capacity * fall);
        assertTrue("...and cover fell", full.importCover() < cover);
        close("...to what is left, at the new rate", full.importCover(),
                (vault - sold) * full.getRate() / imports, 1e-9);
        close("the dollars sold since founding count it", full.getDefenceUsdLifetime(), sold, 1e-12);

        /* ---- a small fall: new in XR1, the need binds ---- */
        // The same month with the capital leaving once, not all along: the trailing balance sees a
        // twelfth of it, so the fall is small and the lean sells only what takes back absorption() of it.
        ForeignAccounts small = defended(exports, imports, gdp, vault, capitalOut);
        double mCapacity = small.absorption(), m0 = small.getRate(), mGdp = small.getGdpTrailing();
        double mFall0 = firstFall(small, 0);
        assertTrue("fixture: the fall is small: the need to take back absorption() of it is under absorption() x the deficit and under the vault",
                mFall0 > 0 && need(mCapacity, mFall0, mGdp, m0) < mCapacity * small.monthDeficitUsd()
                        && need(mCapacity, mFall0, mGdp, m0) < vault);
        small.repriceCurrency();
        double mSold = small.getDefenceUsd();
        out.printf("   the same month with the capital leaving once, a fall of %.4f: sold US$%,.2fk (the need), met %.0f%% of the deficit%n",
                small.getLastWouldBeMove(), mSold, small.getLastAbsorption() * 100);
        close("a small fall is sold into to take back absorption() of it, to the cent: the need",
                mSold, need(mCapacity, mFall0, mGdp, m0), 1e-9);
        close("...which is what the lean sells from the constants and the getters", mSold,
                expectedSale(mCapacity, small.getLastWouldBeMove(), mGdp, m0, small.monthDeficitUsd(), vault), 1e-9);
        assertTrue("...under absorption() x the deficit", mSold < mCapacity * deficit);
        close("...and the lift takes back absorption() of the fall, exactly", lift(small), mCapacity * small.getLastWouldBeMove(), 1e-12);
        close("...so the move that reached the rate is the fall less absorption() of it",
                Math.log(small.getRate() / m0), small.getLastWouldBeMove() * (1 - mCapacity), 1e-12);

        /* ---- the same month with nothing in the vault ---- */
        ForeignAccounts empty = defended(exports, imports, gdp, 0, capitalOut, capitalOut);
        double e0 = empty.getRate();
        empty.repriceCurrency();
        assertTrue("fixture: the month's move before the defence weakens the D$, with nothing to sell",
                empty.getLastWouldBeMove() > 0);
        close("an empty vault sells nothing", empty.getDefenceUsd(), 0, 0);
        close("...damps nothing", empty.getLastAbsorption(), 0, 0);
        close("...lifts nothing: the intervention's move is nothing", empty.getMoveIntervention(), 0, 0);
        // (a) measured the new way: the whole fall is the move, the sale being nothing.
        close("...and the whole push reaches the rate",
                Math.log(empty.getRate() / e0), empty.getLastWouldBeMove(), 1e-12);

        /* ---- a surplus, and the currency rising ---- */
        ForeignAccounts surplus = defended(imports * 2, imports, gdp, vault, 0);
        double s0 = surplus.getRate();
        assertTrue("fixture: a month in surplus, pushed stronger",
                surplus.balanceTarget() < 0 && surplus.monthDeficitUsd() == 0);
        surplus.repriceCurrency();
        assertTrue("...and the surplus month's would-be move strengthens it", surplus.getLastWouldBeMove() < 0);
        close("a surplus month sells nothing", surplus.getDefenceUsd(), 0, 0);
        close("...and buys nothing: the vault is what it was", surplus.getReservesUsd(), vault, 0);
        close("...not by the treasury either", surplus.getBoughtThisMonth(), 0, 0);
        // (a) measured the new way: the rise is the would-be move, nothing felt from the forgotten set-up.
        close("...and the rise reaches the rate in full", Math.log(surplus.getRate() / s0),
                surplus.getLastWouldBeMove(), 1e-12);
        assertTrue("...which rose", surplus.getRate() < s0);

        /* ---- a vault that cannot meet what its cover would sell ---- */
        // Small imports, so US$500k is ten months of them and the capacity is the most there
        // is; the month's deficit is capital leaving, so its cap is more than the vault holds;
        // and the dial far under the world's real rate adds its level to the balance's, so the
        // fall is large enough that the need is more than the vault holds as well.
        final double smallImports = 50, smallExports = 40, smallVault = 500, smallGdp = 400, gap = -.20;
        ForeignAccounts shallow = defended(smallExports, smallImports, smallGdp, smallVault,
                deficit - (smallImports - smallExports));
        shallow.setRealRateDifferential(gap);
        double shallowCapacity = shallow.absorption();
        double h0 = shallow.getRate(), hGdp = shallow.getGdpTrailing();
        double hFall0 = firstFall(shallow, gap);
        assertTrue("fixture: the vault's capacity would sell more than it holds",
                shallow.balanceTarget() > 0 && shallowCapacity * shallow.monthDeficitUsd() > smallVault);
        // New in XR1: and so would the need to take back absorption() of the fall.
        assertTrue("fixture: ...and so would the need to take back absorption() of the fall",
                need(shallowCapacity, hFall0, hGdp, h0) > smallVault);
        shallow.repriceCurrency();
        assertTrue("fixture: the month's move before the defence weakens the D$", shallow.getLastWouldBeMove() > 0);
        close("fixture: ...and is what the fixture's figures make it", shallow.getLastWouldBeMove(), hFall0, 1e-12);
        out.printf("   a US$500k vault against the same deficit, a fall of %.4f: capacity %.0f%%, sold US$%,.2fk, met %.0f%% of it%n",
                shallow.getLastWouldBeMove(), shallowCapacity * 100, shallow.getDefenceUsd(), shallow.getLastAbsorption() * 100);
        close("a US$500k vault against a US$2M deficit sells all of it", shallow.getDefenceUsd(), smallVault, 1e-9);
        close("...and is empty", shallow.getReservesUsd(), 0, 0);
        close("...and damps 500k / 2M", shallow.getLastAbsorption(), smallVault / deficit, 1e-12);
        assertTrue("...not absorption()", Math.abs(shallow.getLastAbsorption() - shallowCapacity) > .1);
        // New in XR1: the same sale from the constants and the getters.
        close("...which is what the lean sells: the need, the deficit's cap and the vault, whichever is least",
                shallow.getDefenceUsd(),
                expectedSale(shallowCapacity, shallow.getLastWouldBeMove(), hGdp, h0, deficit, smallVault), 1e-9);
        // (b) replaces "...and the push that reached the rate is the rest of it": star 7, "Interventions
        // move the rate, at the real size" (spec section 6; Jerus: "Yes, real size"); 3.6's last point.
        close("...and it lifted the D$ by what it fetched, over a year of the GDP: minus the lift",
                shallow.getMoveIntervention(), -lift(shallow), 1e-12);
        close("...so the move that reached the rate is the fall less the lift",
                Math.log(shallow.getRate() / h0), shallow.getLastWouldBeMove() - lift(shallow), 1e-12);
    }

    /* ================= 4. the dollars it sells are capital, not money destroyed ================= */

    /** FS10: the months the real town of section 4 is played as it always was (its trade, its trailing output and its first year of a vault) before the month that is set up for the defence. */
    static final int WARM_MONTHS = 12;

    /** ...and how far under the rate the last reprice's shadow is put (logs): eight of the market's monthly swings, more than the float's news in one month can take back, so the fall the lean reads does not hang on the seeded draw. */
    static final double FALL_PLACED = 8 * ForeignAccounts.MARKET_SIGMA;

    /** ForeignAccounts.toSaveArray()'s slots for the log of the last reprice's shadow rate and whether that reprice held the rate away from it (restore() reads them so; ExchangeRateCheck's SHADOW_SLOT and HELD_SLOT). */
    static final int SHADOW_SLOT = 78, HELD_SLOT = 79;

    /**
     * The last reprice's shadow put this log gap UNDER the rate, through the saved array put back with that slot changed (as
     * ExchangeRateCheck.setTheShadowGap does for a peg's): the month's fall is struck from where the shadow stood, so the next
     * reprice reads a fall of the gap and whatever the levels add, and the lean sells against it. Nothing else of the state moves.
     */
    static void shadowUnder(ForeignAccounts fx, double gap) {
        double[] saved = fx.toSaveArray();
        close("fixture: SHADOW_SLOT holds the log of the last reprice's shadow, which under Lean is the rate's", saved[SHADOW_SLOT], Math.log(fx.getRate()), 1e-12);
        saved[SHADOW_SLOT] = Math.log(fx.getRate()) - gap;
        saved[HELD_SLOT] = 1;
        fx.restore(saved);
        close("fixture: the shadow stands the gap under the rate", Math.log(fx.getRate()) - Math.log(fx.getShadowRate()), gap, 1e-12);
    }

    /** The city's hot money placed by name up to this stock (CapitalFlows.placeArrivalForTest, as InterestAbroadCheck.setHotStock and CurrencyRegimeCheck.placeHotMoney place it), and the bank that funds it moved as Game moves it when the stock grows: cash in, the deposits told the stock. */
    static void hotMoneyPlaced(Game g, double stock) {
        CapitalFlows hot = g.getCapitalFlows();
        double placed = Math.max(0, stock - hot.getStock());
        hot.placeArrivalForTest(placed);
        g.getBank().receiveHotMoney(placed);
        g.getBank().setForeignDeposits(hot.getStock());
    }

    static void capital() throws Exception {
        out.println("\n--- 4. and what the dollars fetch is the central bank's capital spent, not money destroyed ---");

        /*
         * ON A BARE BALANCE SHEET FIRST, where nothing else moves: a central
         * bank that has printed for the treasury and has a profit owed, reading
         * the vault of section 3's fixture. The sale may take the vault and
         * equity down together and must leave M0, the ledger of money made,
         * and the remittance exactly where they were.
         */
        final double vault = 10_000;
        final double imports = vault / ForeignAccounts.COMFORTABLE_COVER;
        final double exports = imports / 2;
        final double deficit = 2_000;
        ForeignAccounts books = defended(exports, imports, 20_000, vault, deficit - (imports - exports));
        CentralBank bare = new CentralBank(books::getReserves);
        bare.advanceToTreasury(500);
        bare.chargeAdvances(5);
        bare.closeMonth();
        double m0 = bare.m0(), eq = bare.equity(), vaultLocal = bare.getVault();
        double rem = bare.getRemittanceDue(), loss = bare.getLossCarried(), profit = bare.monthProfit();
        double issued = bare.getIssuedLifetime(), retired = bare.getRetiredLifetime();
        double r0 = books.getRate();
        assertTrue("fixture: the bank has made money and owes a remittance", m0 > 0 && rem > 0);

        books.repriceCurrency();
        bare.dollarsSold(books.getDefenceLocal());
        double fetched = books.getDefenceLocal();
        double left = books.getReservesUsd() * (books.getRate() - r0);   // what the move did to the rest
        out.printf("   sold US$%,.2fk for $%,.2fk: M0 %,.2f -> %,.2f, equity %,.2f -> %,.2f"
                + " (the rest of the vault revalued %+,.4f)%n",
                books.getDefenceUsd(), fetched, m0, bare.m0(), eq, bare.equity(), left);
        assertTrue("fixture: the defence sold", fetched > 0);
        close("M0 did not move", bare.m0(), m0, 0);
        close("...nothing issued", bare.getIssuedLifetime(), issued, 0);
        close("...and nothing retired", bare.getRetiredLifetime(), retired, 0);
        close("equity fell by exactly what the dollars fetched, at the rate they were sold at",
                (bare.equity() - left) - eq, -fetched, 1e-9);
        close("...which is exactly what the vault fell by, at that rate",
                (bare.getVault() - left) - vaultLocal, -fetched, 1e-9);
        close("the remittance is untouched", bare.getRemittanceDue(), rem, 0);
        close("...the loss carried", bare.getLossCarried(), loss, 0);
        close("...and the month's profit: it is capital spent, not a loss to recover",
                bare.monthProfit(), profit, 0);
        close("the balance sheet's line says why: spent defending the currency",
                bare.vaultSpent(), fetched, 1e-12);
        close("...this month", bare.getDefendedThisMonth(), fetched, 1e-12);

        /* ...AND IN A REAL CITY, month by month, with the audit watching. */
        Path root = TempDirs.create("currencycheck");
        Game city = new Game(new GameFiles(root.resolve("data"), root.resolve("no-legacy")));
        System.setOut(quiet);
        try {
            city.run();
            // THE TREASURY THIS FIXTURE WAS WRITTEN AGAINST (0.7.10): its build list
            // is bought out of cash, and a city founds on D$100M since 0.7.10, not the
            // D$2.5B it assumed - so it is given that, the Wealthy preset's, explicitly.
            city.setCashForTest(Founding.WEALTHY_CASH);
            city.getLandManager().setOwnedSqFt(30_000_000);
            city.buildStack(ForeignCheck.template(city, "House"), 500, false);
            city.buildStack(ForeignCheck.template(city, "Convenience Store"), 8, false);
            city.buildStack(ForeignCheck.template(city, "Small Grocery Store"), 3, false);
            city.buildStack(ForeignCheck.template(city, "Construction Depot"), 4, false);
            // NO COAL PLANT, THE CITY THIS FIXTURE WAS WRITTEN AGAINST (PW2, 2026-11-23): until PW2 the treasury refused the one this
            // list ordered (NEEDS_FUNDING); PW2's refigured plant is cheaper and was bought, a 60-month site whose spending moved the
            // town, so that it defended its currency in a warm-up month the fixture's first defence was to be caused after.
            city.buildStack(ForeignCheck.template(city, "Water Treatment Plant"), 1, false);
            city.buildStack(ForeignCheck.template(city, "Industrial Bakery"), 2, false);
        } finally {
            System.setOut(out);
        }
        ForeignAccounts fx = city.getForeignAccounts();
        CentralBank cb = city.getCentralBank();
        DebtManager dial = city.getDebtManager();

        /*
         * THE REAL RATE DIFFERENTIAL, every month the fixture plays: the dial
         * less the city's EXPECTED inflation since 0.7.42 (the year's until
         * then) - the reading the month opened on, which
         * is the one the reprice sees, the index being struck after it - less
         * the world's base rate less the world's realised inflation.
         */
        double worstWiring = 0;
        double vaultBefore = 0, rateBefore = 0;
        Before was = null;
        double soldRun = 0, fetchedRun = 0;
        // FS10: THE DEFENCE IS CAUSED, in the month after WARM_MONTHS of the town's own play, not waited for. The warm-up months
        // are played as they always were (the wiring read each one; a sale in one is counted into the since-founding sums below);
        // the last month is the one the fixture sets up: a fall placed under the rate and a deficit placed by hot money leaving.
        for (int played = 0; played <= WARM_MONTHS; played++) {
            boolean placed = played == WARM_MONTHS;
            if (placed) {
                shadowUnder(fx, FALL_PLACED);
                hotMoneyPlaced(city, CapitalFlows.maxStockInMonthsOfOutput() * fx.getGdpTrailing());
                assertTrue("fixture: the hot money placed stands over what the dial draws, so it leaves", city.getCapitalFlows().getStock() > city.getCapitalFlows().getTarget());
            }
            // EX ANTE SINCE 0.7.42: the city's side is the dial less the
            // inflation it EXPECTS, as the month opened (Expectations; the
            // anchor is taken after the reprice) - it was the year's inflation.
            double cityInflation = city.getExpectations().getExpectedInflation();
            vaultBefore = fx.getReservesUsd();
            rateBefore = fx.getRate();
            was = new Before(cb);
            System.setOut(quiet);
            try { city.simulateMonths(1); } finally { System.setOut(out); }
            // XR4: the world's rate is the US's policy rate, handed each month (DebtManager.worldRate()); the constant only where there is no world.
            double handed = (dial.getPolicyRate() - cityInflation)
                    - (dial.worldRate() - city.getWorldEconomy().realisedInflation());
            worstWiring = Math.max(worstWiring, Math.abs(fx.getRealRateDifferential() - handed));
            if (!placed && fx.getDefenceUsd() > 0) { soldRun += fx.getDefenceUsd(); fetchedRun += fx.getDefenceLocal(); }
        }
        final int defendedAt = city.getMonth();
        out.printf("   defence caused at month %d (a fall of %.3f under the rate, hot money leaving): the month ran a deficit of US$%,.2fk, sold US$%,.2fk of US$%,.2fk, fetching $%,.2fk at %.6f%n",
                defendedAt, FALL_PLACED, fx.monthDeficitUsd(), fx.getDefenceUsd(), vaultBefore, fx.getDefenceLocal(), rateBefore);
        close("every month, Game handed the currency the real rate differential",
                worstWiring, 0, 1e-12);
        assertTrue("fixture: the month ran a deficit (the hot money's leaving)", fx.monthDeficitUsd() > 0);
        assertTrue("fixture: the currency was defended in a real city", fx.getDefenceUsd() > 0);
        if (!(fx.getDefenceUsd() > 0)) return;

        double sold = fx.getDefenceUsd();
        fetched = fx.getDefenceLocal();
        double deficitUsd = -fx.balance() / rateBefore;
        // FC2, 2026-11-23: THE LEAN READS THE VAULT AS THE MONTH'S TOP LEFT IT, WITH ITS INTEREST. Game hands the vault its interest at the
        // top of the month (foreign.earnVaultInterest(), before anything buys or sells), so the reprice's absorption() and its cap on
        // the vault read vaultBefore plus that interest, not vaultBefore. The harness read vaultBefore, and where the month's interest is
        // not nothing the capacity (which is the vault's cover over COMFORTABLE_COVER while the cover is under it) came out short: on
        // FC2's path the vault held US$475.11k and earned US$1.98k, the lean sold US$77.21k and the harness's arithmetic gave US$76.89k.
        // The figure is the one the model sold on: the vault after its interest, which the line below (the vault fell by exactly the
        // sale) already adds back.
        double vaultAtReprice = vaultBefore + fx.getVaultInterestUsd();
        double capacity = ForeignAccounts.MAX_ABSORPTION * Math.max(0, Math.min(1,
                vaultAtReprice * rateBefore / fx.monthlyImports() / ForeignAccounts.COMFORTABLE_COVER));
        close("fixture: the treasury neither bought nor sold", fx.getBoughtThisMonth() + fx.getSoldThisMonth(), 0, 0);
        // (b) RESTATED FOR XR1'S LEAN, A CALL JERUS SETTLED (XR1-C ★1, 2026-10-22: "Keep as built"). Main's
        // premise, word for word, was that the sale is the vault's capacity times the month's own deficit.
        // The lean sells what takes back that capacity of the month's NEW fall, at most that capacity times
        // the month's own deficit and at most the vault - in this real city's first defended month US$923k
        // of a cap of US$2,698k (AN1's build; XR1's read US$921k of US$2,353k) - because sized to the
        // whole deficit the sales held a young town's D$ 26%
        // over its fair level and fed a held 3% dial 45% a year (MonetaryCheck's town, measured;
        // docs/queue/XR1-notes.md, section 4). The cap's own premise still holds word for word in section 3,
        // whose fixture binds it. So the label says what the lean does, asserted against its own arithmetic
        // (expectedSale(): the least of the need, the cap and the vault), to the cent:
        double lean = expectedSale(capacity, fx.getLastWouldBeMove(), fx.getGdpTrailing(), rateBefore, deficitUsd, vaultAtReprice);
        out.printf("   the lean sold US$%,.2fk; its own arithmetic (the least of the need, the cap and the vault) gives US$%,.2fk%n", sold, lean);
        close("the sale is what takes back the vault's capacity of the month's new fall, at most that capacity times the month's own deficit and at most the vault",
                sold, lean, 1e-9 * Math.max(1, sold));
        // XR4: the vault also earned its interest that month (kept in the vault, in US$): the month's one booked term beside the sale.
        close("...the vault fell by exactly it", vaultBefore + fx.getVaultInterestUsd() - fx.getReservesUsd(), sold, 1e-9 * Math.max(1, sold));
        close("...and it fetched the dollars at the month's rate", fetched, sold * rateBefore, 1e-9 * Math.max(1, fetched));
        close("the central bank booked it the month it was sold", cb.getDefendedThisMonth(), fetched, 1e-9);
        // FC2, 2026-11-23: SINCE FOUNDING IS EVERY SALE SINCE FOUNDING. The line read this month's sale alone, so it held only where the
        // warm-up months sold nothing; on FC2's path the D$ fell under the rate in them, and they sold dollars fetching $244.95k
        // before the caused month's $101.11k (346.07 against 101.11). Those sales are counted as they are made (fetchedRun, above,
        // as FS10 counts them for this section's last line, the equity line every month's sale), so the line is the sum of them and
        // this month's, to the same tolerance.
        close("...as spent defending the currency since founding", cb.vaultSpent(), fetchedRun + fetched, 1e-9);
        close("equity fell by it: its move, less the rest of the sheet's, less the revaluation",
                (cb.equity() - was.equity) - ((cb.equity() - cb.getVault()) - was.notVault)
                        - fx.getLastVaultRevaluation() - fx.getVaultInterestUsd() * rateBefore, -fetched, 1e-6 * Math.max(1, fetched));
        was.monthHeld(city, "the month it was sold");

        /*
         * ...AND IT SURVIVES A SAVE: the month's sale, what it fetched, the
         * dollars sold since founding, the central bank's line for it, and the
         * real rate the reprice was handed.
         */
        final Game[] back = new Game[1];
        System.setOut(quiet);
        try {
            city.saveGame(3, "the defended city");
            back[0] = new Game(new GameFiles(root.resolve("data"), root.resolve("no-legacy")));
            back[0].run();
            back[0].loadGameSave(3);
        } finally {
            System.setOut(out);
        }
        ForeignAccounts backFx = back[0].getForeignAccounts();
        CentralBank backCb = back[0].getCentralBank();
        close("a save keeps the month's sale", backFx.getDefenceUsd(), sold, 1e-9);
        close("...what it fetched", backFx.getDefenceLocal(), fetched, 1e-9);
        close("...the dollars sold since founding", backFx.getDefenceUsdLifetime(), fx.getDefenceUsdLifetime(), 1e-9);
        close("...the vault", backFx.getReservesUsd(), fx.getReservesUsd(), 1e-9);
        close("...what the central bank spent on it", backCb.vaultSpent(), cb.vaultSpent(), 1e-9);
        close("...its equity", backCb.equity(), cb.equity(), 1e-6);
        close("...and the real rate the reprice was handed", backFx.getRealRateDifferential(),
                fx.getRealRateDifferential(), 0);

        /*
         * And how often the mechanic fires in a real city - the third rule -
         * with the same claims held every month it plays: M0 moved by the
         * money made and nothing else, the audit closed and silent about the
         * defence, the remittance the month's profit.
         */
        int monthsDefended = 1;
        soldRun += sold;
        fetchedRun += fetched;
        int more = 0;
        for (; more < 120; more++) {
            Before month = new Before(cb);
            System.setOut(quiet);
            try { city.simulateMonths(1); } finally { System.setOut(out); }
            if (fx.getDefenceUsd() > 0) {
                monthsDefended++;
                soldRun += fx.getDefenceUsd();
                fetchedRun += fx.getDefenceLocal();
            }
            month.monthHeld(city, null);
        }
        out.printf("   over %d months the central bank defended the currency in %d, selling US$%,.0fk;"
                + " the vault holds US$%,.0fk; spent defending it since founding $%,.0fk; M0 $%,.0fk%n",
                WARM_MONTHS + 1 + more, monthsDefended, soldRun, fx.getReservesUsd(), cb.vaultSpent(), cb.m0());
        assertTrue("the defence fires in a real city more than once", monthsDefended > 1);
        close("...and the equity line is every month's sale at its own month's rate", cb.vaultSpent(),
                fetchedRun, 1e-6 * Math.max(1, fetchedRun));
        assertTrue("in every one of those months: M0 moved by the money made alone", Before.broken[0] == 0);
        assertTrue("...nothing retired but what the named operations took back", Before.broken[1] == 0);
        assertTrue("...the audit closed, and declared nothing for the defence", Before.broken[2] == 0);
        assertTrue("...the remittance was the month's profit, the sale not in it", Before.broken[3] == 0);
        assertTrue("...and the central bank kept nothing: its equity less the vault is what it owes",
                Before.broken[4] == 0);
    }

    /**
     * The central bank and the vault as a month opened, and the five claims
     * section 4 holds each month against them. A claim that fails is counted
     * in broken[] and, on the named month, asserted there and then.
     */
    static final class Before {
        static final int[] broken = new int[5];
        final double m0, equity, notVault, remittance, loss;

        Before(CentralBank cb) {
            m0 = cb.m0();
            equity = cb.equity();
            notVault = cb.equity() - cb.getVault();
            remittance = cb.getRemittanceDue();
            loss = cb.getLossCarried();
        }

        void monthHeld(Game city, String named) {
            CentralBank cb = city.getCentralBank();
            MoneyAudit.Result r = city.getLastMoneyAudit();
            double made = cb.getIssued() - cb.getRetired();
            double namedRetired = cb.getRepaidByBank() + cb.getRepaidByTreasury() + cb.getWindowInterest()
                    + cb.getAdvancesInterest() + cb.getSoldPaper() + cb.getPaperCoupons()
                    + cb.getPaperRedeemed() + cb.getBoughtBack();
            double tol = 1e-6 * Math.max(1, Math.abs(cb.m0()));
            boolean[] held = {
                Math.abs((cb.m0() - m0) - made) <= tol && Math.abs(r.moneyMade() - made) <= tol,
                Math.abs(cb.getRetired() - namedRetired) <= tol,
                (Math.abs(r.residual) <= MoneyAudit.CENT || r.relative() <= 1e-7) && !r.detail.contains("Defen"),
                Math.abs((cb.getRemittanceDue() - remittance) - (cb.getLossCarried() - loss)
                        + cb.getRemitted() - cb.monthProfit()) <= tol,
                // ...with what it paid in new money for the vault's dollars added back (FX8; none under Lean).
                Math.abs(cb.equity() - cb.getVault() + cb.vaultInNewMoney() - (cb.getRemittanceDue() - cb.getLossCarried())) <= .01,
            };
            for (int k = 0; k < held.length; k++) if (!held[k]) broken[k]++;
            if (named == null) return;
            out.printf("   %s: M0 %,.2f -> %,.2f, money made $%,.2f; the audit's residual $%.4f%n",
                    named, m0, cb.m0(), made, r.residual);
            assertTrue("M0 moved by the money made and nothing else, " + named, held[0]);
            assertTrue("...nothing retired but what the named operations took back", held[1]);
            assertTrue("...the audit closed, and declared nothing for the defence", held[2]);
            assertTrue("...the remittance is the month's profit, the sale not in it", held[3]);
            assertTrue("...and equity less the vault is what the bank owes: nothing kept", held[4]);
        }
    }

    /* ================= 5. the stops are gone ================= */
    static void uncapped() throws Exception {
        out.println("\n--- 5. the dial, the rule and the appetite are uncapped ---");

        DebtManager market = new DebtManager();
        market.setPolicyRate(.60);
        close("the dial takes 60%", market.getPolicyRate(), .60, 0);
        market.setPolicyRate(25);
        close("...and stops at MAX_POLICY_RATE, where a typo would have taken it",
                market.getPolicyRate(), DebtManager.MAX_POLICY_RATE, 0);
        close("the rule is advised unclamped past the old stop",
                market.advisedPolicyRate(.45), market.ruleRate(.45), 0);

        /*
         * THE AUTOPILOT ON A CITY WHOSE RULE ASKS MORE THAN 25%: a complete
         * year of prices read as 45% inflation, carried in by restore() as a
         * save carries it. Native shopping inputs cause both annual windows;
         * a played town's date does not say how many readings it has.
         */
        Path root = TempDirs.create("currencycheck-rule");
        Game city = new Game(new GameFiles(root.resolve("data"), root.resolve("no-legacy")));
        int yearEnd = PriceIndex.SETTLING_MONTHS + PriceIndex.WINDOW;
        System.setOut(quiet);
        try {
            city.run();
            // The empty city's calendar catches up to the supplied shopping history.
            city.simulateMonths(yearEnd);
        } finally { System.setOut(out); }
        PriceIndex year = new PriceIndex();
        for (int month = 1; month <= yearEnd; month++) {
            double price = month == yearEnd ? 1.45 : 1;
            year.takeMonth(price, price, 1, 1, month + 1);
        }
        PriceIndex prices = city.getPriceIndex();
        prices.restore(year.toSaveArray());
        int seen = (int) Math.round(prices.toSaveArray()[4]);
        out.printf("   restored-rule fixture at m%d: %d indexed months, %d until a rate, hasRate=%s%n",
                city.getMonth(), seen, prices.monthsUntilRate(), prices.hasRate());
        double read = prices.inflation();
        close("fixture: the city reads a year of 45% inflation", read, .45, 1e-9);
        close("fixture: ...and so does the rule (ruleInflation(), the core's year or, before the core has one, the headline's)", prices.ruleInflation(), .45, 1e-9);
        DebtManager rules = city.getDebtManager();
        city.getForeignAccounts().setRegime(ForeignAccounts.Regime.FLOAT);
        rules.setAim(DebtManager.Aim.INFLATION);
        rules.setStrictness(DebtManager.Strictness.STANDARD);
        rules.setInflationTarget(DebtManager.DEFAULT_INFLATION_TARGET);
        rules.setAutopilot(true);
        // ASH2: the rule smooths, a shadow closing RULE_CLOSE of its gap a month; a city whose rule has asked this rate a while has its
        // shadow there, and that is the dial the old stop cut short. The shadow is put at the rule's rate.
        rules.setRuleShadow(rules.ruleRate(read));
        double said = rules.ruledDial(prices.ruleInflation(), 0);
        System.setOut(quiet);
        try { city.simulateMonths(1); } finally { System.setOut(out); }
        out.printf("   the rule on %.1f%% inflation: %.2f%%; the dial: %.2f%%%n",
                read * 100, rules.ruleRate(read) * 100,
                rules.getPolicyRate() * 100);
        close("the autopilot sets the rule's rate", rules.getPolicyRate(),
                Math.rint(rules.ruleRate(read) / DebtManager.RULE_STEP) * DebtManager.RULE_STEP, 1e-12);
        close("...as ruledDial() said before the month: the rule's month on the shadow at the rule's rate, the quarter point nearest it", rules.getPolicyRate(), said, 0);
        assertTrue("...past the old stop of the dial", city.getDebtManager().getPolicyRate() > OLD_DIAL_STOP);

        /* ---- the hot money's appetite ---- */
        CapitalFlows flows = new CapitalFlows();
        final double world = DebtManager.WORLD_BASE_RATE, gdp = 1_000;
        double atSix = flows.stockAt(world + OLD_SPREAD_STOP, world + OLD_SPREAD_STOP, world, 0, gdp);
        double atTwenty = flows.stockAt(world + .20, world + .20, world, 0, gdp);
        double atFifty = flows.stockAt(world + .50, world + .50, world, 0, gdp);
        out.printf("   what would come: $%,.0fk at six points, $%,.0fk at twenty, $%,.0fk at fifty%n",
                atSix, atTwenty, atFifty);
        assertTrue("the appetite at twenty points is larger than at six: it no longer stops there",
                atTwenty > atSix);
        close("...it is twenty points' worth", atTwenty, .20 * CapitalFlows.APPETITE * gdp * 12, 1e-9);
        close("...and it stops at MAX_SPREAD", atFifty,
                CapitalFlows.MAX_SPREAD * CapitalFlows.APPETITE * gdp * 12, 1e-9);
        flows.takeMonth(world + .20, world + .20, world, 0, gdp, 1e9, 0, false, false, 1);
        close("a month at twenty points is pulled by all twenty", flows.getSpread(), .20, 1e-12);
        close("...toward the stock twenty points want", flows.getTarget(), atTwenty, 1e-9);
    }

    /* ================= 6. the currency's guards are a billion either way ================= */

    /** A settled currency, trade in balance and the vault empty, put at this rate the way a save would put it. */
    static ForeignAccounts at(double rate) {
        ForeignAccounts fx = settled(3_000, 3_000, 6_000);
        double[] saved = fx.toSaveArray();
        saved[3] = rate;
        fx.restore(saved);
        return fx;
    }

    /** One month of it: the same balanced trade, the city's price level at this (so parity at it, in founding money), and this real gap, repriced. */
    static void month(ForeignAccounts fx, double parityLevel, double realGap) {
        month(fx, parityLevel, realGap, 1);
    }

    /** ...in a unit this many of the founding's: the trade and the output are money, and a reform divides them. */
    static void month(ForeignAccounts fx, double parityLevel, double realGap, double unit) {
        fx.takeMonth(month(3_000 * unit, 3_000 * unit, 0, 0), 6_000 * unit);
        fx.setParity(parityLevel, 1.0, .02, .02);
        fx.setRealRateDifferential(realGap);
        fx.repriceCurrency();
    }

    /** How many pieces the ledger carries in a foreign money. */
    static int foreignPieces(DebtManager books) {
        int n = 0;
        for (Debt d : books.getDebt()) if (d.isForeign()) n++;
        return n;
    }

    /** A real city (as section 4 builds one) that owes one US$ bond, sold through Game.handleForeignLogic() as the player's Borrow abroad sells it: its books opened on what the sale raised, the piece valued at the rate of the day. */
    static Game dollarCity() throws Exception {
        Path root = TempDirs.create("currencycheck-debt");
        Game city = new Game(new GameFiles(root.resolve("data"), root.resolve("no-legacy")));
        System.setOut(quiet);
        try {
            city.run();
            city.setCashForTest(Founding.WEALTHY_CASH);
            city.getLandManager().setOwnedSqFt(30_000_000);
            city.buildStack(ForeignCheck.template(city, "House"), 400, false);
            city.buildStack(ForeignCheck.template(city, "Convenience Store"), 6, false);
            city.simulateMonths(24);
            String booked = city.handleForeignLogic("Term", 20_000 * PriceLevel.FACTOR, 20, 100 * PriceLevel.FACTOR, false);
            if (!booked.startsWith("Issued abroad")) out.println("   (the sale was refused: " + booked + ")");
            city.getDebtManager().setAutopilot(false);
        } finally {
            System.setOut(out);
        }
        return city;
    }

    /** One real month of a city's: the rate it began on, the rate it ended on, the line it booked, and the line the pieces say it should be. */
    record Month(double start, double end, double booked, double expected, double unlearned) { }

    /** The history keeps a month's figure to the cent, so a sum of its months is read to within half a cent of each. */
    static final double HISTORY_CENT = .006;

    /**
     * The city's currency put at {@code start} the way a save puts it (its debt told the same rate, as the load path does: the
     * pieces were last valued where the currency stood), one whole month played, and then read: the booked line NationalAccounts keeps
     * (CD7), and what every foreign piece's own carrying value in its money says the move came to - the dollars carried times the
     * rate it began on less the rate it ended on, a gain positive - to be asserted against it.
     */
    static Month extremeMonth(Game city, double start) {
        ForeignAccounts fx = city.getForeignAccounts();
        DebtManager books = city.getDebtManager();
        double[] saved = fx.toSaveArray();
        saved[3] = start;
        fx.restore(saved);
        double began = fx.getRate();   // what the currency took, the guards past which a rate no longer stops
        books.setExchangeRate(began);
        System.setOut(quiet);
        try { city.simulateMonths(1); } finally { System.setOut(out); }
        double end = fx.getRate(), carried = 0, unlearned = 0;
        for (Debt d : books.getDebt()) {
            if (!d.isForeign()) continue;
            carried += d.carryingInCurrency();
            unlearned = Math.max(unlearned, Math.abs(d.getExchangeRate() - end));
        }
        return new Month(began, end, city.getEconomyManager().getNationalAccounts().getDebtExchangeGain(),
                carried * (began - end), unlearned);
    }

    static void unguarded() throws Exception {
        out.println("\n--- 6. the rate goes where parity's trend takes it: the guards are a billion either way ---");

        // RESTATED FOR XR1 (spec 3.2). The old section drove the rate past the guards
        // with a push of a hundred points of real gap, which no longer exists (section 5's
        // XR1 row retires "RATE_PULL's push"): now the rate goes where parity's trend goes,
        // followed one for one (3.2) - lines (b), the old label's premise replaced. The
        // fixture holds parity at 150 (the city's prices 150 times the world's) from a
        // currency whose trend has started at 1, with a quiet market, for as many months as
        // it takes the trend to arrive. The debt's revaluation and the reform's scaling keep
        // their premises and their labels (a).
        final double usdOwed = 1_000, target = 150;
        final int most = 240;

        /* PAST A HUNDRED: the trend climbs, and the old guard would have held the rate at 100. */
        ForeignAccounts high = at(1);
        high.takeForeignDebt(usdOwed, 1);
        month(high, 1.0, 0);
        assertTrue("fixture: past settling, trade in balance, the vault empty, the whole economy trading",
                high.balanceTarget() == 0 && high.getReservesUsd() == 0 && high.getOpenness() == 1);
        // New in XR1: the market is quiet (a bare ForeignAccounts is unseeded).
        assertTrue("fixture: the market is quiet", !high.isMarketSeeded());
        double first = 0, worst = 0;
        int months = 0;
        while (high.getRate() <= OLD_MAX_RATE && months < most) {
            month(high, target, 0);
            high.takeForeignDebt(usdOwed, high.getRate());
            worst = Math.max(worst, Math.abs(high.getRate() - high.getFairLevel()) / high.getRate());
            if (++months == 1) first = high.getRate();
        }
        out.printf("   parity at %.0f: %.4f after one month, %.4f after %d (the old guard: %.0f)%n",
                target, first, high.getRate(), months, OLD_MAX_RATE);
        // (b) replaces "a month's push past the old guard of 100 takes the rate to 150, not 100": section 3.2,
        // "A trend, not the month" - the rate follows parity's trend (star 2, "Basket, rent capped", is what
        // parity is struck from), so it arrives over months and the old guard of 100 does not hold it.
        assertTrue("a month's trend past the old guard of 100 takes the rate beyond it, not held at 100: the trend arrived",
                high.getRate() > OLD_MAX_RATE);
        // (b) replaces "a rate under the old guard crosses it in a month" and "...and every month is the push and
        // the pull, never the guard": the same section 3.2 - it crosses the old guard as the trend arrives.
        assertTrue("...a rate under the old guard crosses it", first < OLD_MAX_RATE);
        close("...and every month is the trend and the levels, never the guard", worst, 0, 1e-9);
        close("...and the dollar debt is worth the dollars at it", high.getForeignDebt(), usdOwed * high.getRate(), 1e-6);
        // CD9b (2026-11-16): ForeignAccounts keeps no revaluation since CD9; the month's is CD7's booked line
        // (DebtManager.revalueForeign(), which Game's month strikes and NationalAccounts keeps). CD9's first lines here built a bare
        // ledger and asserted revalueForeign's formula back, which no skipped revaluation in the month could turn red. So a real city,
        // owing a dollar bond it sold the way a player's Borrow abroad sells one, is put at the extreme rate and plays the month.
        Game city = dollarCity();
        DebtManager books = city.getDebtManager();
        out.printf("   the real city owes US$%,.2fk in %d foreign piece(s)%n", books.getForeignPrincipalUsd(), foreignPieces(books));
        assertTrue("fixture: the real city owes dollars, on one piece", books.getForeignPrincipalUsd() > 0 && foreignPieces(books) == 1);
        Month hi = extremeMonth(city, target);
        out.printf("   the real city's month: %.4f -> %.4f, the line it booked: %,.4f (the pieces' own: %,.4f)%n",
                hi.start, hi.end, hi.booked, hi.expected);
        assertTrue("fixture: the city's debt was valued at a rate past the old guard of 100, as the load path leaves it", hi.start > OLD_MAX_RATE);
        assertTrue("fixture: the month moved the rate, so there is a revaluation to book", hi.end != hi.start);
        close("...the month's revaluation the whole of the move: the booked line is the dollars carried times the rate it left",
                hi.booked, hi.expected, 1e-9 * Math.max(1, Math.abs(hi.expected)));
        assertTrue("...and it is a gain, the D$ having risen from the extreme (the debt costs fewer of it)", hi.end < hi.start && hi.booked > 0);
        close("...the pieces were told the rate the month ended on", hi.unlearned, 0, 1e-12 * Math.max(1, hi.end));
        close("...and the dollar debt is worth the dollars at it, in the city's books",
                books.getForeignPrincipal(), books.getForeignPrincipalUsd() * hi.end, 1e-9 * Math.max(1, books.getForeignPrincipal()));
        close("...the history's series holds that month's line (to its two decimals), the only one the city has booked",
                city.debtExchangeSinceFounding(), hi.booked, HISTORY_CENT);

        /* UNDER A HUNDREDTH, the mirror: parity at 1/200, the trend falling past the old floor. */
        final double low = .005;
        ForeignAccounts dear = at(1);
        dear.takeForeignDebt(usdOwed, 1);
        month(dear, 1.0, 0);
        double firstDown = 0;
        months = 0;
        while (dear.getRate() >= OLD_MIN_RATE && months < most) {
            month(dear, low, 0);
            dear.takeForeignDebt(usdOwed, dear.getRate());
            if (++months == 1) firstDown = dear.getRate();
        }
        out.printf("   parity at %.3f: %.4f after one month, %.6f after %d (the old guard: %.2f)%n",
                low, firstDown, dear.getRate(), months, OLD_MIN_RATE);
        // (b) replaces "a month's push past the old floor of .01 takes the rate to 1/150, not .01" and "a rate
        // over the old floor crosses it in a month, by the push and the pull alone ... to under .01": spec 3.2.
        assertTrue("a month's trend past the old floor of .01 takes the rate under it, not held at .01: the trend arrived",
                dear.getRate() < OLD_MIN_RATE);
        assertTrue("a rate over the old floor crosses it", firstDown > OLD_MIN_RATE);
        close("...and the dollar debt is worth the dollars at it", dear.getForeignDebt(), usdOwed * dear.getRate(), 1e-9);
        Month lo = extremeMonth(city, low);   // the same real city, put at the other extreme
        out.printf("   the real city's month: %.6f -> %.6f, the line it booked: %,.4f (the pieces' own: %,.4f)%n",
                lo.start, lo.end, lo.booked, lo.expected);
        assertTrue("fixture: the city's debt was valued at a rate under the old floor of .01, as the load path leaves it", lo.start < OLD_MIN_RATE);
        assertTrue("fixture: the month moved the rate, so there is a revaluation to book", lo.end != lo.start);
        close("...the month's revaluation the whole of the move, the mirror: the booked line is the dollars carried times the rate it left",
                lo.booked, lo.expected, 1e-9 * Math.max(1, Math.abs(lo.expected)));
        assertTrue("...and it is a loss, the D$ having fallen from the extreme (the debt costs more of it)", lo.end > lo.start && lo.booked < 0);
        close("...the pieces were told the rate the month ended on", lo.unlearned, 0, 1e-12);
        close("...and since founding the city has booked both months' lines (to the history's two decimals)",
                city.debtExchangeSinceFounding(), hi.booked + lo.booked, 2 * HISTORY_CENT);

        /*
         * A REFORM SCALES THE GUARDS WITH THE UNIT. Three zeros off a currency
         * whose trend is under way: the rate a thousandth, the guards a thousandth
         * of what they were, and every month after the reformed currency lands on a
         * thousandth of where the unreformed one does. Both are warmed at parity 1
         * first, so the trend has started in each before the reform.
         */
        ForeignAccounts reformed = at(1), twin = at(1);
        for (int m = 0; m < 3; m++) { month(reformed, 1.0, 0); month(twin, 1.0, 0); }
        reformed.redenominate(.001);
        close("three zeros off: the rate a thousandth", reformed.getRate(), twin.getRate() * .001, 1e-12);
        close("...the guard above it a thousandth of MAX_RATE", reformed.getMaxRate(),
                ForeignAccounts.MAX_RATE * .001, 1e-3);
        close("...and the one below a thousandth of MIN_RATE", reformed.getMinRate(),
                ForeignAccounts.MIN_RATE * .001, 1e-24);
        // The price level is an index and a reform does not move it; the
        // parity it anchors is a rate, and the reform moved that.
        double worstGap = 0;
        for (int m = 0; m < 30; m++) {
            month(reformed, target, 0, .001);
            month(twin, target, 0);
            worstGap = Math.max(worstGap, Math.abs(reformed.getRate() - twin.getRate() * .001));
        }
        // (a) measured the new way, as the old label said it: the reformed currency moves exactly as the
        // unreformed one would, a thousandth the size, here every month for thirty, within the same tolerance.
        close("...and the push moves it as it moves the unreformed one, a thousandth the size",
                worstGap, 0, 1e-12);
        ForeignAccounts seeded = new ForeignAccounts();
        seeded.seedConstants(1_000);
        close("a city founded in the new unit carries the guards in it", seeded.getMaxRate(),
                ForeignAccounts.MAX_RATE / 1_000, 1e-3);
    }

    /* ================= 7. the city's one sign, and a foreign mark that is never it ================= */
    static void theSign() {
        out.println("--- 7. the city's money has one sign, and a foreign money a mark that is never it ---");
        Currency was = Currency.writing();
        try {
            StringBuilder own = new StringBuilder(), same = new StringBuilder(), twice = new StringBuilder(), lost = new StringBuilder();
            StringBuilder unread = new StringBuilder();
            int cities = 0, moneys = ForeignAccounts.MONEYS, asked = 0;
            for (String sign : new String[] {"$", "€", "¥", "£", "CN¥", "C$", "A$", "CHF", "XAU", "kr", "R$", "US$"}) {
                for (boolean after : new boolean[] {false, true}) {
                    Currency city = Currency.typed("Florin", "FLO", sign, after);
                    if (city == null) continue;   // a sign the founding refuses
                    cities++;
                    Currency.use(city);
                    String sum = Formats.INSTANCE.sum(2_600);
                    if (!sum.equals(city.write("2.6M")) || !sum.contains(sign)) own.append(' ').append(sum);
                    if (!Formats.INSTANCE.sum(-2_600).equals("−" + sum)) own.append(' ').append(Formats.INSTANCE.sum(-2_600));
                    java.util.Set<String> marks = new java.util.HashSet<>();
                    for (int k = 0; k < moneys; k++) {
                        String mark = ForeignAccounts.markOf(k);
                        if (mark.trim().equals(sign)) same.append(' ').append(sign).append(" in ").append(mark);
                        if (!marks.add(mark.trim())) twice.append(' ').append(sign).append(' ').append(mark);
                        String foreign = Currency.marked(mark, sum);
                        if (foreign.equals(sum) || !foreign.startsWith(mark.trim()) || !foreign.contains("2.6M")) lost.append(' ').append(sign).append(" -> ").append(foreign);
                        // What the page writes, the desk's box reads (REV-UX8): "EUR 1M" in a city signed with the euro's own sign.
                        for (String typed : new String[] {Currency.marked(mark, city.write("1M")), mark + "1M", mark.trim() + " 1M", ForeignAccounts.codeOf(k) + " 1M"}) {
                            asked++;
                            double ask = ham.citybuildersim.ui.KeptBench.typedAsk(typed);
                            if (ask != 1_000) unread.append(' ').append(sign).append(": \"").append(typed).append('"');
                        }
                    }
                    for (String typed : new String[] {city.write("1M"), "1M", "1,000,000", Currency.FOREIGN_SYMBOL + "1M"}) {
                        asked++;
                        if (ham.citybuildersim.ui.KeptBench.typedAsk(typed) != 1_000) unread.append(' ').append(sign).append(": \"").append(typed).append('"');
                    }
                    for (String typed : new String[] {"XYZQ 1M", "1M XYZQ", "EUR", "1M1M"}) {
                        if (!Double.isNaN(ham.citybuildersim.ui.KeptBench.typedAsk(typed))) unread.append(' ').append(sign).append(" took \"").append(typed).append('"');
                    }
                }
            }
            assertTrue("fixture: cities of at least eight signs, before and after the figure: " + cities, cities >= 16);
            assertTrue("every one writes its sum with its one sign, the minus before it" + own, own.length() == 0);
            assertTrue("no foreign money's mark is the city's sign" + same, same.length() == 0);
            assertTrue("...nor another foreign money's" + twice, twice.length() == 0);
            assertTrue("...and a foreign sum carries its mark in front and its figure" + lost, lost.length() == 0);
            assertTrue("every mark a page writes is one the debt desk's box reads: " + asked + " typed, each a million" + unread, asked > 700 && unread.length() == 0);
            Currency.use(Currency.typed("Florin", "FLO", "€", false));
            assertTrue("in a city signed \"€\" the box reads \"EUR 1M\", \"€1M\", \"eur 1M\" and \"EUR 2,500,000\"", ham.citybuildersim.ui.KeptBench.typedAsk("EUR 1M") == 1_000
                    && ham.citybuildersim.ui.KeptBench.typedAsk("€1M") == 1_000 && ham.citybuildersim.ui.KeptBench.typedAsk("eur 1M") == 1_000 && ham.citybuildersim.ui.KeptBench.typedAsk("EUR 2,500,000") == 2_500);
            Currency.use(Currency.DANZIK);
            assertTrue("in a \"$\" city the dollar is \"US$\" and its own \"$\"", Currency.marked(Currency.FOREIGN_SYMBOL, Formats.INSTANCE.sum(2_600)).equals("US$2.6M")
                    && Formats.INSTANCE.usd(2_600).equals("US$2.6M") && Formats.INSTANCE.sum(2_600).equals("$2.6M"));
        } finally {
            Currency.use(was);
        }
    }

    /* ================= 8. what a city keeps is written in its own money, whichever city the window shows (REV-UX8) ================= */

    /** A founded city of this money with the euro's rate this month, homes and shops, and cash for a plot. */
    static Game cityOf(String label, Currency money) {
        Game g = new Game(GameFiles.scratch(label), Founding.defaults().withCurrency(money));
        g.run();
        g.setCashForTest(Founding.WEALTHY_CASH);
        g.getLandManager().setOwnedSqFt(30_000_000);
        g.buildStack(ForeignCheck.template(g, "House"), 100, false);
        g.buildStack(ForeignCheck.template(g, "Convenience Store"), 3, false);
        g.getForeignAccounts().setMoneyRates(PegAnchorCheck.R);
        return g;
    }

    /** Every line the city keeps in words but a plot's receipt, whose sellers are paid in theirs: its decisions, its treasury's lines, its investors' words. */
    static java.util.List<String> keptBy(Game g) {
        java.util.List<String> lines = new java.util.ArrayList<>();
        for (DecisionLog.Entry e : g.getDecisions().entries()) lines.add(e.label());
        for (TreasuryJournal.Entry e : g.getTreasuryJournal()) lines.add(e.label());
        lines.addAll(g.getLastInvestments().values());
        return lines;
    }

    /** The last decision of this kind in the city that holds these words; nothing when none does. */
    static String lastOf(Game g, String kind, String words) {
        String last = "";
        for (DecisionLog.Entry e : g.getDecisions().entries()) if (kind.equals(e.kind()) && e.label().contains(words)) last = e.label();
        return last;
    }

    /** The player's decisions in one city with the other on the window, and a month of it. */
    static void decide(Game g, Currency shown) {
        Currency.use(shown);
        System.setOut(quiet);
        try {
            ForeignAccounts fx = g.getForeignAccounts();
            g.setPegAnchor("EUR");
            g.setCurrencyRegime(ForeignAccounts.Regime.PEG);
            g.repeg(fx.getPegPerAnchor() * 1.1);
            g.setMinimumWage(g.getLabourMarket().getMinimumWage() * 1.25 + .5);
            g.setLandPaidFromVault(false);
            g.buyLandBlock();
        } finally {
            System.setOut(out);
        }
    }

    static void twoCities() throws ReflectiveOperationException, IOException {
        out.println("--- 8. two cities in one program: each keeps its lines in its own money, whichever the window shows ---");
        Currency was = Currency.writing();
        try {
            Currency kr = Currency.typed("Krona", "KRO", "kr", true), euro = Currency.typed("Florin", "FLO", "€", false);
            Game north, south;
            System.setOut(quiet);
            try {
                north = cityOf("currencycheck-kr", kr);
                south = cityOf("currencycheck-euro", euro);   // founded after it: the window's money is now the florin
            } finally {
                System.setOut(out);
            }
            assertTrue("fixture: a city of \"kr\" and one of \"€\" beside it, each with the euro's rate", north.getCurrency().equals(kr) && south.getCurrency().equals(euro)
                    && north.getForeignAccounts().hasRate(1) && south.getForeignAccounts().hasRate(1));
            decide(north, euro);
            decide(south, kr);
            String n = lastOf(north, DecisionLog.CURRENCY, " the peg to "), s = lastOf(south, DecisionLog.CURRENCY, " the peg to ");
            assertTrue("the Krona's city, the florin on the window, devalues \"kr per €\": \"" + n + "\"", n.matches("Devalued the peg to [0-9.]+ kr per €"));
            assertTrue("the florin's, the Krona on the window, \"€ per EUR\", its own sign not the euro's: \"" + s + "\"", s.matches("Devalued the peg to [0-9.]+ € per EUR"));
            String floorN = lastOf(north, DecisionLog.PROMISE, "Wage floor"), floorS = lastOf(south, DecisionLog.PROMISE, "Wage floor");
            assertTrue("a wage floor is kept in the city's own money: \"" + floorN + "\" and \"" + floorS + "\"",
                    floorN.matches("Wage floor to [0-9,.]+k? kr a month") && floorS.matches("Wage floor to €[0-9,.]+k? a month"));
            String landN = north.getLastLandReceipt(), landS = south.getLastLandReceipt();
            assertTrue("fixture: each bought a plot for cash", landN.contains("converting") && landS.contains("converting"));
            assertTrue("...and its receipt says what it cost in its own: \"" + landN + "\" and \"" + landS + "\"",
                    landN.matches("(?s).*converting [0-9,.]+[kMBT]? kr of cash at [0-9,.]+ kr to the dollar.*") && landN.contains("US$")
                    && landS.matches("(?s).*converting €[0-9,.]+[kMBT]? of cash at €[0-9,.]+ to the dollar.*") && landS.contains("US$"));
            // REV-UX8: two limits a dollar apart are two labels and two rows, where both read "10.0k kr".
            Currency.use(euro);
            System.setOut(quiet);
            try {
                north.fundPayIn(100);
                for (double limit : new double[] {10.001, 10.049}) north.fundBuyShares(0, 5, limit);
            } finally {
                System.setOut(out);
            }
            StringBuilder placed = new StringBuilder();
            int[] at = new int[2];
            for (DecisionLog.Entry e : north.getDecisions().entries()) {
                if (!DecisionLog.FUND.equals(e.kind()) || !e.label().contains("Order: buy")) continue;
                placed.append(" | ").append(e.label());
                if (e.label().endsWith(" shares at 10,001 kr")) at[0]++;
                if (e.label().endsWith(" shares at 10,049 kr")) at[1]++;
            }
            assertTrue("a limit of 10,001 kr a share and one of 10,049 are kept as two decisions, every krone of each" + placed, at[0] == 1 && at[1] == 1);
            Currency.use(kr);
            StringBuilder rows = new StringBuilder();
            at = new int[2];
            for (int i = 0; i < north.getFund().getHandOrders().size(); i++) {
                String row = ham.citybuildersim.ui.KeptBench.orderWords(north, i);
                rows.append(" | ").append(row);
                if (row.contains(" · 10,001 kr · placed ")) at[0]++;
                if (row.contains(" · 10,049 kr · placed ")) at[1]++;
            }
            assertTrue("...and as two rows of the fund's orders" + rows, at[0] == 1 && at[1] == 1);
            while (!north.getFund().getHandOrders().isEmpty()) north.fundCancelOrder(0);
            // ...and the months: the planners' words and the treasury's lines, kept as the month runs.
            System.setOut(quiet);
            try {
                Currency.use(euro);
                for (int m = 0; m < 4; m++) north.toggleNextMonth();
                Currency.use(kr);
                for (int m = 0; m < 4; m++) south.toggleNextMonth();
                Currency.use(euro);
                north.simulateMonths(2);
            } finally {
                System.setOut(out);
            }
            assertTrue("a city's months leave the window's money as it was, and the player's next line is in it", Currency.writing() == euro);
            java.util.regex.Pattern krona = java.util.regex.Pattern.compile("[0-9][kMBT]? kr(?![a-z])"), florin = java.util.regex.Pattern.compile("€[0-9]"),
                    dollar = java.util.regex.Pattern.compile("(?<![A-Z])[$][0-9]");
            int ownN = 0, ownS = 0;
            StringBuilder strayN = new StringBuilder(), strayS = new StringBuilder();
            for (String line : keptBy(north)) {
                if (krona.matcher(line).find()) ownN++;
                if (florin.matcher(line).find() || dollar.matcher(line).find()) strayN.append(" | ").append(line);
            }
            for (String line : keptBy(south)) {
                if (florin.matcher(line).find()) ownS++;
                if (krona.matcher(line).find() || dollar.matcher(line).find()) strayS.append(" | ").append(line);
            }
            assertTrue("fixture: months on, each keeps lines of money: " + ownN + " and " + ownS, ownN >= 3 && ownS >= 3);
            assertTrue("no line the Krona's city kept is in the florin's" + strayN, strayN.length() == 0);
            assertTrue("...nor the florin's in the Krona's" + strayS, strayS.length() == 0);
            reformedDecisions(north, south);
        } finally {
            System.setOut(out);
            Currency.use(was);
        }
    }

    /** Reforms the city whose suffix money is off screen, and loads its actual decisions from slot 10. */
    static void reformedDecisions(Game north, Game south) throws ReflectiveOperationException, IOException {
        Currency own = north.getCurrency(), shown = south.getCurrency();
        Currency.use(shown);
        double centre = 1.2345, crawl = .02, width = .125;
        double yenPeg = .007123;
        TaxPolicy tax = north.getEconomyManager().getTaxPolicy();
        double fuelDuty = Math.min(.00001, tax.maxFuelDuty()); // 0.01 kr per litre in founding money
        double foreignFace = 20_000 * PriceLevel.FACTOR;
        double lot = 100 * PriceLevel.FACTOR;
        double written;
        String issued;
        BuildingsTemplate store = ForeignCheck.template(north, "Convenience Store");
        BuildingsTemplate depot = ForeignCheck.template(north, "Construction Depot");
        Game.BuildResult storePlaced, depotsPlaced;
        Game.BuyOutQuote buyOut;
        long shopsStanding;
        int siteOutput;
        double treasury;
        boolean bought;
        System.setOut(quiet);
        try {
            north.setCurrencyRegime(ForeignAccounts.Regime.PEG);
            north.setPegAnchor("JPY");
            north.repeg(yenPeg);
            tax.setFuelDuty(fuelDuty);
            north.setBand(centre, crawl, width);
            issued = north.handleForeignLogic("Term", foreignFace, 20, lot, true);
            written = north.defaultOnForeignDebt("currency check");

            // The two-city fixture's ordinary shop orders can still be on site. Give this purchase
            // a standing shop, and staffed depots with enough output to quote its replacement.
            north.setCashForTest(Founding.WEALTHY_CASH);
            north.getLandManager().setOwnedSqFt(north.getLandManager().getOwnedSqFt()
                    + store.getLandSqFt() + 4 * depot.getLandSqFt());
            storePlaced = north.buildStack(store, 1, true);
            depotsPlaced = north.buildStack(depot, 4, true);
            Sector crews = north.getSectors().construction();
            double[] everyPost = new double[JobType.values().length];
            java.util.Arrays.fill(everyPost, 1);
            crews.updateJobFillRate(everyPost);
            crews.updateWages(north.getEconomyManager().getWageRates(), crews.postsPerTier());
            shopsStanding = north.demolishable(store);
            siteOutput = north.getBuildingOutputAtEveryPost();
            treasury = north.getCash();
            buyOut = north.quoteBuyOut(store, 1);
            bought = north.buyOutAndDemolish(store, 1);
        } finally {
            System.setOut(out);
        }

        Formats formats = Formats.INSTANCE;
        String band = " per US$, 12.5% either side, crawling 2% a year";
        String beforeBand = "Band to " + own.write(formats.rate(centre)) + band;
        String foreign = "Borrowed " + formats.usd(foreignFace, own) + " abroad: 20-year term bond, held as reserves";
        String beforeDefault = "Defaulted on " + recordedAmount(written, own) + " of foreign debt";
        assertTrue("fixture: a foreign bond was issued and its local value written off", issued.startsWith("Issued abroad") && written > 0);
        assertTrue("the original decisions show the band, the foreign face and the local write-off in their own units",
                beforeBand.equals(lastOf(north, DecisionLog.CURRENCY, "Band to "))
                && foreign.equals(lastOf(north, DecisionLog.BORROWING, " abroad: "))
                && beforeDefault.equals(lastOf(north, DecisionLog.BORROWING, "Defaulted on ")));
        assertTrue("fixture: the fuel duty and the yen peg were both applied",
                fuelDuty > 0 && tax.getFuelDuty() == fuelDuty
                && north.getForeignAccounts().getRegime() == ForeignAccounts.Regime.PEG
                && north.getForeignAccounts().getPegAnchor() == ForeignAccounts.moneyIndex("JPY")
                && positiveWithin(north.getForeignAccounts().getPegPerAnchor(), yenPeg, 1e-12));
        checkSmallDecisions(north, fuelDuty, yenPeg, "before reform");

        String investmentPrefix = "Sold 1 Convenience Store to the city by compulsory purchase, for ";
        double compensation = buyOut == null ? 0 : buyOut.compensation();
        String beforeCompensation = formats.amount(compensation, own);
        String beforeInvestment = investmentPrefix + beforeCompensation;
        String retailer = Sectors.RETAIL;
        String buyOutPrefix = "Bought out 1 Convenience Store from " + retailer + " for ";
        String beforeBuyOut = buyOutPrefix + beforeCompensation + ", to demolish";
        String originalWord = north.getLastInvestment(retailer);
        assertTrue("fixture: bought a standing Retail shop (shop " + storePlaced + ", depots " + depotsPlaced
                        + ", shops available " + shopsStanding + ", site output " + siteOutput + ", treasury " + treasury
                        + ", quote " + (buyOut == null ? "none" : buyOut.total()) + ", refusal " + north.getLastHandRefusal() + ")",
                storePlaced == Game.BuildResult.SUCCESS && depotsPlaced == Game.BuildResult.SUCCESS
                && shopsStanding > 0 && siteOutput > 0 && buyOut != null && retailer.equals(buyOut.sector())
                && treasury >= buyOut.total() && bought && compensation > 0);
        String originalDecision = lastOf(north, DecisionLog.CONSTRUCTION, buyOutPrefix);
        assertTrue("the investors' line and buyout decision show the original compensation: " + originalWord
                        + " / " + originalDecision,
                beforeInvestment.equals(originalWord) && beforeBuyOut.equals(originalDecision)
                && !beforeCompensation.equals(formats.amount(compensation / 100, own)));

        java.util.List<DecisionLog.Entry> snapshot = north.getDecisions().toState();
        java.util.List<String> otherCity = south.getDecisions().entries().stream().map(DecisionLog.Entry::label).toList();
        List<InvestmentHold> holds = investmentHolds(north);
        GameFiles files = north.getGameFiles();
        Path slot = files.saveFile(10);
        boolean savedOriginal = north.saveGame(10, "the original Krona").ok;
        assertTrue("slot 10 saves the played city before reform", savedOriginal);
        if (!savedOriginal) return;
        Game[] original = {north, loadReform(files, shown), loadReform(files, shown)};
        int[] factors = {100, 10, 1000};
        for (int i = 0; i < factors.length; i++) {
            int factor = factors[i];
            Game city = original[i];
            original[i] = null;
            String stage = " after a " + factor + ":1 reform";
            String afterCompensation = formats.amount(compensation / factor, own);
            String afterInvestment = investmentPrefix + afterCompensation;
            String afterBuyOut = buyOutPrefix + afterCompensation + ", to demolish";
            assertTrue("the Krona is reformed " + factor + ":1", city.reformCurrencyForTest(factor));
            checkHolds(city, holds, factor, stage);
            checkSmallDecisions(city, fuelDuty / factor, yenPeg / factor, stage);
            String reformedWord = city.getLastInvestment(retailer);
            String reformedDecision = lastOf(city, DecisionLog.CONSTRUCTION, buyOutPrefix);
            assertTrue("the investors' line and buyout decision keep the count and divide the compensation by " + factor
                            + ": " + reformedWord + " / " + reformedDecision + " (expected " + afterCompensation + ")",
                    afterInvestment.equals(reformedWord) && afterBuyOut.equals(reformedDecision));
            double expectedCentre = centre / factor;
            double scaledCentre = city.getForeignAccounts().getBandCentre();
            close("the live band centre is divided once by the reform factor" + stage,
                    scaledCentre, expectedCentre, Math.ulp(expectedCentre));
            // The reform multiplies by the reciprocal, which can change rounding at a tie.
            String afterBand = "Band to " + own.write(formats.rate(scaledCentre)) + band;
            String bandLabel = lastOf(city, DecisionLog.CURRENCY, "Band to ");
            String afterDefault = "Defaulted on " + recordedAmount(written / factor, own) + " of foreign debt";
            assertTrue("the band decision shows the reformed centre and keeps both percentages and US$: " + bandLabel
                    + " (expected " + afterBand + ")", afterBand.equals(bandLabel));
            assertTrue("reform divides the local write-off once and leaves the US$ face as issued" + stage,
                    afterDefault.equals(lastOf(city, DecisionLog.BORROWING, "Defaulted on "))
                    && foreign.equals(lastOf(city, DecisionLog.BORROWING, " abroad: ")));
            String afterLimit = " shares at " + formats.amount(10.049 / factor, own);
            assertTrue("reform converts the saved share order's local price per share" + stage,
                    city.getDecisions().entries().stream().anyMatch(e -> DecisionLog.FUND.equals(e.kind())
                            && e.label().startsWith("Order: buy ") && e.label().endsWith(afterLimit)));
            assertTrue("the copy taken for a save still has the previous unit and the other city's log is unchanged" + stage,
                    snapshot.stream().anyMatch(e -> beforeDefault.equals(e.label()))
                    && otherCity.equals(south.getDecisions().entries().stream().map(DecisionLog.Entry::label).toList()));

            List<String> labels = city.getDecisions().entries().stream().map(DecisionLog.Entry::label).toList();
            boolean saved = city.saveGame(10, "the reformed Krona").ok;
            Game back = loadReform(files, shown);
            String loaded = stage + " and loading slot 10";
            assertTrue("the save restores every decision in the reformed Krona even with florins on screen" + loaded,
                    saved && back.getCurrency().equals(own)
                    && labels.equals(back.getDecisions().entries().stream().map(DecisionLog.Entry::label).toList()));
            String loadedWord = back.getLastInvestment(retailer);
            String loadedBuyOut = lastOf(back, DecisionLog.CONSTRUCTION, buyOutPrefix);
            assertTrue("slot 10 restores the reformed compensation in Krona in both lines with florins on screen: "
                            + loadedWord + " / " + loadedBuyOut,
                    saved && afterInvestment.equals(loadedWord) && afterBuyOut.equals(loadedBuyOut)
                    && back.getLastInvestments().equals(city.getLastInvestments()));
            checkHolds(back, holds, factor, loaded);
            checkSmallDecisions(back, fuelDuty / factor, yenPeg / factor, loaded);
            if (saved) checkSavedWords(slot);
        }
    }

    private static Game loadReform(GameFiles files, Currency shown) {
        System.setOut(quiet);
        try {
            Game city = new Game(files);
            city.loadGameSave(10);
            return city;
        } finally {
            System.setOut(out);
            Currency.use(shown);
        }
    }

    /** History prints the labels directly. Check the displayed numbers against the dials as well as the formatting. */
    private static void checkSmallDecisions(Game city, double duty, double peg, String stage) {
        Currency own = city.getCurrency();
        Formats formats = Formats.INSTANCE;
        String fuelEnd = " a litre at founding prices";
        String fuel = lastOf(city, DecisionLog.TAX, "Fuel duty to ");
        String yen = lastOf(city, DecisionLog.CURRENCY, " kr per ¥");
        assertTrue("History shows the positive fuel duty in founding kr per litre" + stage + ": " + fuel,
                fuel.equals("Fuel duty to " + formats.amount(duty, own) + fuelEnd)
                && positiveWithin(displayedNumber(fuel, "Fuel duty to ([0-9]+(?:\\.[0-9]+)?) kr" + fuelEnd), duty * 1000, .005));
        assertTrue("History shows the positive yen peg in kr per ¥" + stage + ": " + yen,
                yen.endsWith(" the peg to " + own.write(formats.rate(peg)) + " per ¥")
                && positiveWithin(displayedNumber(yen, "(?:Devalued|Revalued) the peg to ([0-9]+(?:\\.[0-9]+)?) kr per ¥"), peg, .005));
    }

    private static boolean positiveWithin(double actual, double expected, double tolerance) {
        return actual > 0 && Math.abs(actual - expected) <= tolerance * expected;
    }

    private static double displayedNumber(String label, String pattern) {
        Matcher number = Pattern.compile(pattern).matcher(label);
        return number.find() ? Double.parseDouble(number.group(1).replace(",", "")) : Double.NaN;
    }

    /** The expected display for a recorded total in model thousands. */
    private static String recordedAmount(double thousands, Currency own) {
        Formats formats = Formats.INSTANCE;
        return Math.abs(thousands) * 1000 < Formats.CENTS_UNTIL
                ? formats.amount(thousands, own) : formats.sum(thousands, own);
    }

    private record InvestmentHold(String slot, DoubleFunction<String> word, double originalCost) {
        InvestmentHold(String slot, DoubleFunction<String> word) { this(slot, word, Double.NaN); }
    }

    /** File the planners' money refusals through the same path as the monthly investors. */
    private static List<InvestmentHold> investmentHolds(Game city) throws ReflectiveOperationException {
        Method consider = Game.class.getDeclaredMethod("consider", BusinessInvestment.Decision.class, Investor.class, String.class);
        consider.setAccessible(true);
        CoalMining coal = city.getSectors().coalMining();
        Forestry forestry = city.getSectors().forestry();
        BuildingsTemplate mine = city.getBuildingManager().getTemplate(CoalMining.SURFACE_MINE);
        BuildingsTemplate camp = city.getBuildingManager().getTemplate(Forestry.LOGGING_CAMP);
        LandManager land = city.getLandManager();
        // One thermal site and just enough forest for one camp give each planner a single candidate.
        land.restoreSites(Resource.COAL, mine.site().sites(), mine.site().sites() * Resource.COAL.amountPerSite());
        land.restoreSites(Resource.FOREST, 0, Forestry.FOREST_CREW_MONTHS * (forestry.crewsCut(true) + Forestry.cutOf(camp)) + 1);
        MaterialsCheck.handWorkers(city);

        List<InvestmentHold> holds = new ArrayList<>();
        Currency shown = Currency.writing();
        Currency.use(city.getCurrency());
        try {
            setQuote(city, Good.PULPWOOD, 0);
            extractionHolds(city, coal, mine, Good.THERMAL_COAL, consider, holds);
            extractionHolds(city, forestry, camp, Good.SAWLOGS, consider, holds);
            nestedHolds(city, consider, holds);
            holds.add(branchFeeHold(city, consider));
            holds.add(steelPriceHold(city, consider));
            holds.add(meatPriceHold(city, consider));
            fileFarmHold(city, consider, holds);
        } finally {
            Currency.use(shown);
        }
        return holds;
    }

    private static InvestmentHold branchFeeHold(Game city, Method consider) throws ReflectiveOperationException {
        Bank bank = city.getBank();
        long standing = city.getBankBranchesStanding();
        double customers = bank.getCustomers();
        try {
            bank.setCustomers((standing + 1) * Bank.CUSTOMERS_PER_BRANCH);
            BusinessInvestment.Decision decision = NewUnit.heldWhile(city, city.getBusinessInvestment()::planBank);
            double fees = bank.feesPerBranchWithAnother(standing);
            double cost = bank.newBranchCost();
            Currency own = city.getCurrency();
            InvestmentHold hold = new InvestmentHold("Bank", factor -> branchFeeWords(fees, cost, own, factor));
            fileHold(city, consider, decision, hold, standing > 0 && cost > 0
                    && bank.customersForAnother(standing) && !bank.feesWouldCoverAnother(standing));
            return hold;
        } finally {
            bank.setCustomers(customers);
        }
    }

    private static String branchFeeWords(double fees, double cost, Currency own, double factor) {
        return "Holding: another branch's customers would pay " + recordedAmount(fees / factor, own)
                + " a month in fees against the " + recordedAmount(cost / factor, own) + " a branch costs";
    }

    private static InvestmentHold steelPriceHold(Game city, Method consider) throws ReflectiveOperationException {
        Manufacturing works = city.getSectors().manufacturing();
        BusinessInvestment plans = city.getBusinessInvestment();
        GoodsMarket steel = city.getMarkets().get(Good.STEEL);
        GoodsMarket rod = city.getMarkets().get(Good.COPPER_ROD);
        double oldSteel = steel.getLocalPrice(), oldRod = rod.getLocalPrice();
        double dearSteel = 100 * Math.max(oldSteel, Good.STEEL.worldImportPrice());
        try {
            steel.setLocalPrice(dearSteel);
            rod.setLocalPrice(100 * Math.max(oldRod, Good.COPPER_ROD.worldImportPrice()));
            List<BuildingsTemplate> templates = city.getBuildingManager().getTemplatesBySector(works.key());
            boolean eachLoses = !templates.isEmpty() && templates.stream().allMatch(t -> {
                BusinessInvestment.OpeningOrder order = plans.order(works, t, 1);
                return order.staffing().passes() && order.profit() < 0;
            });
            String head = "Holding: steel at ";
            String tail = " a tonne and the wage bill leave nothing in it";
            Currency own = city.getCurrency();
            InvestmentHold hold = new InvestmentHold(works.key(),
                    factor -> head + Formats.INSTANCE.amount(dearSteel / factor, own) + tail);
            fileHold(city, consider, works.plan(plans, city), hold, eachLoses);
            return hold;
        } finally {
            steel.setLocalPrice(oldSteel);
            rod.setLocalPrice(oldRod);
        }
    }

    private static InvestmentHold meatPriceHold(Game city, Method consider) throws ReflectiveOperationException {
        FoodProcessing food = city.getSectors().foodProcessing();
        BusinessInvestment plans = city.getBusinessInvestment();
        BuildingsTemplate works = ForeignCheck.template(city, "Meat Works");
        NewUnit unit = plans.newUnit(works, 1);
        GoodsMarket meat = city.getMarkets().get(Good.MEAT);
        double oldMeat = meat.getLocalPrice();
        double dearMeat = 4 * Math.max(oldMeat, Good.MEAT.worldImportPrice());
        EnumMap<Good, Double> oldDemand = new EnumMap<>(Good.class);
        try {
            meat.setLocalPrice(dearMeat);
            // Give Meat Works a buyer for all it would make, while the other plants have no orders.
            for (Good good : food.goodsMade()) {
                GoodsMarket market = city.getMarkets().get(good);
                oldDemand.put(good, market.getDemand());
                double made = unit.makes(good);
                double demand = made > 0 ? food.getCapacity(good) + food.getPipeline(good) + made : 0;
                market.restoreStrike(market.getSupplyFlow(), market.getSupplyStock(), demand);
            }
            String head = "Holding: the city eats what a " + works.getName() + " makes, but at ";
            String tail = " a kilo for meat there is nothing left in it after the wages";
            Currency own = city.getCurrency();
            InvestmentHold hold = new InvestmentHold(food.key(),
                    factor -> head + Formats.INSTANCE.amount(dearMeat / factor, own) + tail);
            long filled = BusinessInvestment.largestThatPasses(plans.plotsAvailableFor(works),
                    n -> food.fillFor(unit, n - 1) >= FoodProcessing.FILLED);
            long quantity = plans.gapOrder(food, works, filled);
            BusinessInvestment.OpeningOrder order = plans.order(food, works, Math.max(1, quantity));
            fileHold(city, consider, food.plan(plans, city), hold, food.fillFor(unit) >= FoodProcessing.FILLED
                    && order.staffing().passes() && order.profit() < 0);
            return hold;
        } finally {
            meat.setLocalPrice(oldMeat);
            oldDemand.forEach((good, demand) -> {
                GoodsMarket market = city.getMarkets().get(good);
                market.restoreStrike(market.getSupplyFlow(), market.getSupplyStock(), demand);
            });
        }
    }

    private static void fileFarmHold(Game city, Method consider, List<InvestmentHold> holds)
            throws ReflectiveOperationException {
        Agriculture fields = city.getSectors().agriculture();
        BusinessInvestment plans = city.getBusinessInvestment();
        EconomyManager economy = city.getEconomyManager();
        LandManager land = city.getLandManager();
        Zoning.State oldZoning = land.zoningState();
        double oldGround = land.getOwnedSqFt(), oldGroundPrice = economy.getLandPricePerSqFt();
        Good crop = fields.planningGood();
        GoodsMarket crops = city.getMarkets().get(crop);
        double oldDemand = crops.getDemand(), oldQuote = crops.getLocalPrice();
        double[] oldHistory = crops.getTakenHistory(), history = oldHistory.clone();
        double groundPrice = 100 * Math.max(.001 * PriceLevel.FACTOR, oldGroundPrice);
        try {
            land.restoreOwnedSqFt(oldGround + LandManager.sqFt(3));
            city.setZone(fields.key(), Zoning.Size.KM2, 2, 1);
            economy.setLandPricePerSqFt(groundPrice);
            plans.setLandAvailable(land.getAvailableSqFt(), groundPrice);
            plans.setZoneLand(land.zoneLand());
            double harvest = city.getBuildingManager().getTemplatesBySector(fields.key()).stream()
                    .mapToDouble(t -> plans.newUnit(t, 1).makes(crop)).max().orElse(0);
            double demand = fields.getCapacity(crop) + fields.getPipeline(crop) + 2 * harvest;
            Arrays.fill(history, demand);
            crops.restoreTakenHistory(history);
            crops.restoreStrike(crops.getSupplyFlow(), crops.getSupplyStock(), demand);
            crops.setLocalPrice(100 * Math.max(oldQuote, crop.worldImportPrice()));
            BusinessInvestment.Decision wanted = plans.planMaker(fields, city);
            assertTrue("fixture: the ordinary planner would order a farm (" + wanted.reason + ")", wanted.build);
            if (!wanted.build) return;

            BuildingsTemplate farm = wanted.template;
            long quantity = wanted.quantity;
            if (city.getHouseholdsWantingAHome() > 0 && farm.getLandSqFt() > 0) {
                long inZone = (long) (land.heldBy(fields.key()) / farm.getLandSqFt());
                if (inZone < quantity) quantity = fields.staffableCount(farm, inZone);
            }
            BusinessInvestment.OpeningOrder order = plans.order(fields, farm, Math.max(1, quantity));
            double atFloor = order.monthlyAtFarmFloor();
            double ground = groundPrice * farm.getLandSqFt();
            String words = "Holding: the ground under a " + farm.getName() + " costs %s and a bad year would leave %s a month on it";
            Currency own = city.getCurrency();
            InvestmentHold hold = new InvestmentHold(fields.key(), factor -> String.format(words,
                    recordedAmount(ground / factor, own), recordedAmount(Math.max(0, atFloor) / factor, own)));
            fileHold(city, consider, fields.plan(plans, city), hold,
                    quantity > 0 && atFloor > 0 && !order.passesFarmFloor());
            holds.add(hold);
        } finally {
            crops.setLocalPrice(oldQuote);
            crops.restoreStrike(crops.getSupplyFlow(), crops.getSupplyStock(), oldDemand);
            crops.restoreTakenHistory(oldHistory);
            land.restoreOwnedSqFt(oldGround);
            land.restoreZoning(oldZoning);
            economy.setLandPricePerSqFt(oldGroundPrice);
            plans.setLandAvailable(land.getAvailableSqFt(), land.getPricePerSqFt());
            plans.setZoneLand(land.zoneLand());
        }
    }

    private static void extractionHolds(Game city, ExtractionSector sector, BuildingsTemplate building, Good product,
                                        Method consider, List<InvestmentHold> holds)
            throws ReflectiveOperationException {
        BusinessInvestment plans = city.getBusinessInvestment();
        setQuote(city, product, 0);
        SpreadPlanner.Candidate loss = sector.appraise(building, plans);
        holds.add(fileExtractionHold(city, sector, loss, sector.key() + " (loss)", consider, true));

        // Find a quote at which the actual building earns half its hurdle.
        double target = sector.planner().hurdle(sector, plans, city, building, 1, loss.cost()) / 2;
        double low = 0, high = 1;
        for (int i = 0; i < 30; i++) {
            double quote = (low + high) / 2;
            setQuote(city, product, quote);
            if (plans.order(sector, building, 1).profit() < target) low = quote;
            else high = quote;
        }
        holds.add(fileExtractionHold(city, sector, sector.appraise(building, plans), sector.key(), consider, false));
    }

    private static void setQuote(Game city, Good good, double quote) {
        GoodsMarket market = city.getMarkets().get(good);
        market.setLocalPrice(quote);
        market.setWorldPrices(quote, quote);
    }

    private static InvestmentHold fileExtractionHold(Game city, ExtractionSector sector, SpreadPlanner.Candidate candidate,
                                                     String slot, Method consider, boolean losing)
            throws ReflectiveOperationException {
        BusinessInvestment plans = city.getBusinessInvestment();
        double hurdle = sector.planner().hurdle(sector, plans, city, candidate.template(), 1, candidate.cost());
        Currency own = city.getCurrency();
        InvestmentHold hold = new InvestmentHold(slot,
                factor -> holdWords(candidate, hurdle, sector.planner(), own, factor), candidate.cost());
        boolean moneyRefusal = candidate.refusal(SpreadPlanner.Gate.MONEY) != null
                && (losing ? candidate.earns() < 0 : candidate.earns() > 0 && candidate.earns() < hurdle);
        fileHold(city, consider, sector.plan(plans, city), hold, moneyRefusal);
        return hold;
    }

    private static void nestedHolds(Game city, Method consider, List<InvestmentHold> holds)
            throws ReflectiveOperationException {
        BusinessInvestment plans = city.getBusinessInvestment();
        WoodProducts mills = city.getSectors().woodProducts();
        for (Good good : mills.goodsMade()) setQuote(city, good, 0);
        SpreadPlanner.Candidate mill = SpreadPlanner.bestFed(mills.appraise(plans, city));
        fileNestedLoss(city, consider, mills.plan(plans, city), mill, holds);

        // A standing refinery feeds its conversion units even when their products have no sale value.
        Game.BuildResult built;
        System.setOut(quiet);
        try {
            built = city.buildStack(ForeignCheck.template(city, "Oil Refinery"), 1, true);
        } finally {
            System.setOut(out);
        }
        assertTrue("fixture: a refinery stands to feed its conversion units (" + built + ")",
                built == Game.BuildResult.SUCCESS);
        Refining refining = city.getSectors().refining();
        for (Good good : refining.goodsMade()) setQuote(city, good, 0);
        List<BuildingsTemplate> units = city.getBuildingManager().getTemplatesBySector(refining.key());
        SpreadPlanner.Candidate unit = SpreadPlanner.bestFed(Refining.appraise(refining.outlook(plans), units,
                refining.planner().city(refining, plans, city)));
        fileNestedLoss(city, consider, refining.plan(plans, city), unit, holds);
    }

    private static void fileNestedLoss(Game city, Method consider, BusinessInvestment.Decision decision,
                                       SpreadPlanner.Candidate candidate, List<InvestmentHold> holds)
            throws ReflectiveOperationException {
        if (candidate == null) {
            assertTrue("fixture: " + decision.sector + " has a candidate with feed (" + decision.reason + ")", false);
            return;
        }
        Currency own = city.getCurrency();
        String name = candidate.template().getName();
        String head = "Holding: " + ("AEIOU".indexOf(name.charAt(0)) >= 0 ? "an " : "a ") + name;
        String tail = ": it does not pay";
        InvestmentHold hold = new InvestmentHold(decision.sector,
                factor -> lossWords(head, candidate.earns(), own, factor) + tail);
        fileHold(city, consider, decision, hold, candidate.earns() < 0 && candidate.with().isEmpty()
                && candidate.refusal(SpreadPlanner.Gate.MONEY) != null);
        holds.add(hold);
    }

    private static void fileHold(Game city, Method consider, BusinessInvestment.Decision decision,
                                 InvestmentHold hold, boolean moneyRefusal) throws ReflectiveOperationException {
        if (!decision.build) consider.invoke(city, decision, city.getSectorInvestor(decision.sector), hold.slot());
        String original = city.getLastInvestment(hold.slot());
        String expected = hold.word().apply(1);
        assertTrue("fixture: " + hold.slot() + " files " + expected + " (got " + original + ")",
                !decision.build && moneyRefusal && expected.equals(original) && !expected.equals(hold.word().apply(100)));
    }

    private static String holdWords(SpreadPlanner.Candidate candidate, double hurdle, SpreadPlanner planner,
                                    Currency own, double factor) {
        String name = "Holding: a " + candidate.template().getName();
        double earns = candidate.earns();
        if (earns < 0) return lossWords(name, earns, own, factor);
        String profit = recordedAmount(earns / factor, own);
        String cost = recordedAmount(candidate.cost() / factor, own);
        String interest = recordedAmount(hurdle / factor, own);
        return name + " would earn " + profit + " a month on " + cost + ", which would not clear "
                + planner.moneyGate().words() + " (" + interest + ")";
    }

    private static String lossWords(String name, double earns, Currency own, double factor) {
        return name + " would lose " + recordedAmount(-earns / factor, own) + " a month on it";
    }

    private static void checkHolds(Game city, List<InvestmentHold> holds, int factor, String stage) {
        Currency shown = Currency.writing();
        try {
            for (InvestmentHold hold : holds) {
                String key = hold.slot();
                String actual;
                if (Sectors.COAL_MINING.equals(key) || Sectors.FORESTRY.equals(key)) {
                    Currency.use(city.getCurrency());
                    actual = BuildCard.sectorInvestors(city, city.getSectors().byKey(key)).word();
                    Currency.use(shown);
                } else {
                    actual = city.getLastInvestment(key);
                }
                String expected = hold.word().apply(factor);
                assertTrue(key + stage + " keeps \"" + expected + "\" (got \"" + actual + "\")", expected.equals(actual));
                if (factor == 100 && Sectors.FORESTRY.equals(key)) {
                    double cost = displayedNumber(actual, " a month on ([0-9,]+\\.[0-9]{2}) kr, which ");
                    double expectedCost = hold.originalCost() * 1000 / factor;
                    assertTrue("fixture: the reformed Logging Camp cost is in the cents range",
                            expectedCost >= 1 && expectedCost < Formats.CENTS_UNTIL);
                    close("the build card shows the Logging Camp cost to the cent" + stage + ": " + actual,
                            cost, expectedCost, Formats.HALF_A_CENT + Math.ulp(expectedCost));
                }
            }
        } finally {
            Currency.use(shown);
        }
    }

    /** No rendered local amounts or MoneyText.Writer tokens belong in the saved JSON. */
    private static void checkSavedWords(Path file) throws IOException {
        String json = Files.readString(file);
        Matcher literals = Pattern.compile("[0-9][kMBTQ]? kr(?![a-z])|[\\uE000\\uE001]|\\\\u[eE]00[01]").matcher(json);
        boolean found = literals.find();
        String context = found ? " near " + json.substring(Math.max(0, literals.start() - 80),
                Math.min(json.length(), literals.end() + 40)) : "";
        assertTrue("slot 10 has no formatted Krona amounts or unfinished money tokens" + context, !found);
    }
}
