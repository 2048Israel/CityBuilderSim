package ham.citybuildersim;

import java.io.OutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * The gold standard (batch GD3; spec-gold-money 4.3): the D$ on Gold, a mint price that keeps its value when it is entered, the rate held inside the gold points of the
 * centre that moves with gold, the sale paid in gold first and the purchase made into gold, the cover that breaks it, doubt that grows as the cover thins, the central bank
 * defending the gold, the US$'s three dates that open a decision, the notice that stands while one is open, and the save that carries the mint.
 *
 * WHY. Gold is the only regime whose centre is not a number the player typed: it is the mint price over a price the world moves every month, so the rate can be held
 * where it was at a centre that is falling, and the vault that pays for it is the one thing the law counts. A mint struck a digit off would change the D$'s value on the
 * day it is entered; a centre that did not move with gold would hold the rate to a price that is gone; a sale paid out of the dollars would leave the gold the law counts
 * where it was; a cover floor read against the wrong side, or one that also stopped a purchase, would break a city for filling its vault; a doubt that did not thin with
 * the cover would break a fully covered city or never break a bare one; and an answer to a date that did not reach the dial, the notice, the log and the save would be a
 * button that did nothing. Each section says against which constant or getter it is judged, and a fixture CAUSES the condition it asserts: the trade that weakens or
 * strengthens the shadow, the gold bought into the vault and forgotten as a set-up, the money base that puts the cover on the right side of the floor, and a town played
 * to the month the dollar left gold.
 *
 * What this has to prove:
 *   1. ENTERING GOLD KEEPS THE D$'S VALUE: the mint price is the day's rate times gold's US$ price (D$20.6718 an ounce at a rate of 1.00), the mint rate and the centre
 *      are the day's rate; refused where gold has no price; setMintPrice() moves the centre to the typed price over gold's; leaving Gold keeps the gold in the vault.
 *   2. THE GOLD POINTS HOLD THE RATE; GOLD IS PAID FIRST AND BOUGHT: past the weak edge the rate is goldWeakEdge() and the sale comes out of the ounces, the US$ untouched;
 *      past the strong edge it is goldStrongEdge() and the purchase goes into the ounces; inside the points nothing is dealt; a band of GOLD_POINTS deals the same dollars.
 *   3. THE CENTRE MOVES WITH GOLD, FOLLOWING HOLDS IT: the centre each month is the mint price over that month's price, by February 1934 the March 1933 centre times
 *      PAR_1900 / PAR_1934; following keeps it at the mint rate; staying leaves the mint price where it was.
 *   4. THE COVER BREAKS IT: a sale that would leave the cover under COVER_RATIO (over M0 less the sale retired, since FB14) breaks the month (BreakCause.COVER, Float, where breakLanding() says, nothing sold) and one
 *      that leaves it just over holds; a purchase under the floor holds; the vault's VAULT_FLOOR does not break Gold.
 *   5. DOUBT IS SCALED BY THE COVER: goldHazard() is hazard() at the legal cover, none at a full cover, half way between at the midpoint; counted over seeded twins.
 *   6. DEFEND THE GOLD SETS THE DIAL (a bare DebtManager): goldSpread(), goldRate() under each aim and the autopilot off, dropGoldAim() writing nothing, tiedRate().
 *   7. A TOWN ON GOLD THROUGH 1933 AND 1934 (the full file only): one town with gold in its vault played to March 1933, saved, loaded three times to answer the US$'s
 *      April 1933 date (stay, follow, leave). Its months on Gold are caused (FS10): the cover is held at HELD_COVER, a full one, by gold bought by name.
 *   8. THE NOTICE: raised the month the date opens, standing while it is open, settled the month after it is answered; none in a city that is not on gold.
 *   9. THE DIAL IN THE TOWN: goldRate() as Game struck it, at the cover the month's top holds still (HP1 item 1, FS10), the inflation rule under that aim, and a break that drops the aim without a decision line.
 *  10. SAVED MID-GOLD: an event open and following the dollar, slots 152-155, the regime and the aim as they were, and the next twelve months to the bit.
 *  11. GD2'S TWO FINDINGS: a price that is NaN is no throw in Game.priceOrNaN(); a money that is gold's code is none of the eight's, and gold gets no share of the trade.
 *  12. LEAN IS THE DEFAULT: a new town has no mint, no event, no gold, and deals none.
 *  13. THE GOLD'S SALES RETIRE M0 (FB14; GD3's review, item 6): in a town founded on gold, what a reprice sold of gold is due back (CentralBank.getGoldRedeemDue()), the
 *      next month's top retires it from the reserves (getGoldRedeemed(), the audit's two lines), most of it retired and only what the reserves could not pay the bank's
 *      equity spent (GD3 spent it all), the town on Gold all 120 months, the bank keeps nothing every month; and booked by hand, a sale lowers M0 by itself, and one
 *      past the reserves retires them and spends the rest.
 *  14. THE START-ON-GOLD BOX (FB14; GD3-F): through the founding model, not the screen - Standard, Lean and Wealthy put the whole vault into gold and found on Gold,
 *      the cover held at month 1; a custom vault deeper than 40% of the treasury keeps the rest in dollars; the box off holds no gold; both doors (newGame() and a
 *      new Game's run()); a 1900 founding leaves Canada's peg for it; and Insane, with no vault, founds on dollars. The box's line reads Founding's figures
 *      (dollarsUsd(), goldShareOfTreasury(), goldCoversTheLaw(); REV-FB14): Standard's whole vault covers 25% of the treasury, not the law's 40%.
 *  15. THE DATES PASS IT BY (FB14; REV-FB14): a 1900 box city on Standard stays on its own Gold through August 1914 (Canada's suspension) and July 1926 (its
 *      return): neither date floats it nor pegs it, it is never on Canada's peg, and the cover each month reads M0 after the last sale's retirement.
 *
 * Money is in thousands, as everywhere; gold is in thousands of ounces, as the vault keeps it.
 */
public class GoldStandardCheck {

    static int fails = 0;
    static final PrintStream out = System.out;

    static final ForeignAccounts.Regime LEAN = ForeignAccounts.Regime.LEAN, FLOAT = ForeignAccounts.Regime.FLOAT, BAND = ForeignAccounts.Regime.BAND,
            PEG = ForeignAccounts.Regime.PEG, ON_GOLD = ForeignAccounts.Regime.GOLD;
    static final ForeignAccounts.GoldEvent LEFT_1933 = ForeignAccounts.GoldEvent.LEFT_1933, PAR_1934 = ForeignAccounts.GoldEvent.PAR_1934,
            WINDOW_1971 = ForeignAccounts.GoldEvent.WINDOW_1971, NO_EVENT = ForeignAccounts.GoldEvent.NONE;

    /** Gold's index in the vault, and the trade a quiet currency settles on, and a vault no fixture of these can empty. */
    static final int GOLD = ForeignAccounts.GOLD;
    static final double TRADE = CurrencyRegimeCheck.TRADE, DEEP = CurrencyRegimeCheck.DEEP;

    /** Gold's price while the statute fixes it at the first par, US$ an ounce: the price the bare currencies are handed unless a section moves it. */
    static final double PRICE = GoldPrice.PAR_1900;

    static void assertTrue(String label, boolean ok) {
        if (!ok) fails++;
        out.printf("%-130s %s%n", label, ok ? "OK" : "FAIL");
    }

    /** Equal to the bit (and so a -0.0 is not a 0.0). */
    static void same(String label, double actual, double expected) {
        boolean ok = Double.compare(actual, expected) == 0;
        if (!ok) fails++;
        out.printf("%-130s %s%s%n", label, ok ? "OK" : "FAIL", ok ? "" : String.format("  %.17g != %.17g", actual, expected));
    }

    /** Equal within a share of the expected. */
    static void close(String label, double actual, double expected, double tol) {
        boolean ok = Math.abs(actual - expected) <= tol * Math.abs(expected);
        if (!ok) fails++;
        out.printf("%-130s %s%s%n", label, ok ? "OK" : "FAIL", ok ? "" : String.format("  %.17g != %.17g", actual, expected));
    }

    /** Whether a figure is within a share of another: the loops' accumulator. Equal figures are within any share, an infinite cover over no M0 among them (RES3). */
    static boolean within(double actual, double expected, double tol) { return actual == expected || Math.abs(actual - expected) <= tol * Math.abs(expected); }

    /** Runs a piece of work with the game's narration sent nowhere. */
    static void quietly(Runnable work) { CurrencyRegimeCheck.quietly(work); }

    public static void main(String[] args) throws Exception {
        long start = System.nanoTime();
        CurrencyRegimeCheck.quiet = new PrintStream(new OutputStream() { @Override public void write(int b) { } });
        CurrencyRegimeCheck.out = out;

        enteringGoldKeepsTheValue();
        theGoldPointsHoldTheRate();
        theCentreMovesWithGold();
        theCoverBreaksIt();
        doubtIsScaledByTheCover();
        defendTheGoldSetsTheDial();
        aTownOnGoldThroughNineteenThirtyThreeAndFour();
        theDialInTheTown();
        savedMidGold();
        gdTwosTwoFindings();
        leanIsTheDefault();
        theGoldsSalesRetireMZero();
        theStartOnGoldBox();
        theDatesPassItBy();
        noMoreThanItMade();

        out.printf("%nGoldStandardCheck took %.1f s%n", (System.nanoTime() - start) / 1e9);
        out.println(fails == 0 ? "\nAll checks passed." : "\n" + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    /* =====================================================================
       THE FIXTURES
       ===================================================================== */

    /** The eight's rates (VaultMoneysCheck's cross rates) with gold at this price an ounce as the ninth. */
    static double[] rates(double goldUsd) {
        double[] r = new double[ForeignAccounts.MONEYS];
        System.arraycopy(PegAnchorCheck.R, 0, r, 0, PegAnchorCheck.R.length);
        r[GOLD] = goldUsd;
        return r;
    }

    /**
     * A settled currency on this trade whose vault holds usdK in dollars and goldK in gold (bought by name at PAR_1900, then forgotten as a set-up and not a deal, as the
     * vault of every fixture is), put on Gold at the rate of the day and with the money base at which the gold covers it this many times.
     */
    static ForeignAccounts onGold(double exports, double imports, double usdK, double goldK, long seed, double cover) {
        ForeignAccounts fx = CurrencyRegimeCheck.book(exports, imports, usdK, seed, LEAN);
        fx.setMoneyRates(rates(PRICE));
        fx.buyReserves(goldK * fx.getRate(), "XAU");
        fx.forgetDealing();
        fx.setRegime(ON_GOLD);
        fx.setMoneyBase(fx.goldAtMint() / cover);
        return fx;
    }

    /** One month of this trade with gold at this price handed first. */
    static void month(ForeignAccounts fx, double goldUsd, double exports, double imports) {
        fx.setMoneyRates(rates(goldUsd));
        CurrencyRegimeCheck.month(fx, exports, imports);
    }

    /** A band of the gold points' width centred on the rate of the day, on a deep vault of dollars: the twin whose rule Gold's hold is. */
    static ForeignAccounts bandOfThePoints() {
        ForeignAccounts b = CurrencyRegimeCheck.book(TRADE, TRADE, DEEP, 0, LEAN);
        b.setRegime(BAND);
        b.setBand(b.getRate(), 0, ForeignAccounts.GOLD_POINTS);
        return b;
    }

    /* =====================================================================
       1. ENTERING GOLD KEEPS THE D$'S VALUE
       ===================================================================== */

    static void enteringGoldKeepsTheValue() {
        out.println("--- 1. entering Gold keeps the D$'s value: the mint price is the day's rate times gold's price ---");
        ForeignAccounts fx = CurrencyRegimeCheck.book(TRADE, TRADE, DEEP, 0, LEAN);
        fx.setMoneyRates(rates(PRICE));
        double rate = fx.getRate();
        assertTrue("fixture: a settled currency on Lean at a rate of 1.00, gold rated at GoldPrice.PAR_1900, no mint struck", Math.abs(rate - 1) < 1e-9 && fx.hasRate(GOLD)
                && fx.getRegime() == LEAN && fx.getMintPrice() == 0 && fx.getMintRate() == 0 && !fx.isMintFollowing() && fx.getGoldEvent() == NO_EVENT);
        double atToday = fx.mintAtToday();   // read before entering: what the screen offers as the par
        fx.setRegime(ON_GOLD);
        assertTrue("setRegime(GOLD) enters Gold", fx.getRegime() == ON_GOLD);
        same("...at the par mintAtToday() said before it was entered (the screen's staged par starts there)", fx.getMintPrice(), atToday);
        same("the mint price is the day's rate times gold's US$ price", fx.getMintPrice(), rate * PRICE);
        same("...the mint rate is the day's rate", fx.getMintRate(), rate);
        close("...and the centre is the day's rate: goldCentre() is getRate()", fx.goldCentre(), rate, 1e-12);
        assertTrue("at a rate of 1.00 the mint price is D$20.6718 an ounce (480 / 23.22 US$ to the ounce: the US$'s own 1.504631 g of fine gold)",
                Math.round(fx.getMintPrice() * 1e4) / 1e4 == 20.6718);
        close("the weak edge is the centre plus GOLD_POINTS", fx.goldWeakEdge() / fx.goldCentre() - 1, ForeignAccounts.GOLD_POINTS, 1e-9);
        close("...and the strong edge the centre less GOLD_POINTS", 1 - fx.goldStrongEdge() / fx.goldCentre(), ForeignAccounts.GOLD_POINTS, 1e-9);
        assertTrue("entering Gold leaves the mint not following and no date open", !fx.isMintFollowing() && fx.getGoldEvent() == NO_EVENT);

        // Refused where gold has no price: never handed any rate, handed the eight alone, or handed a price that is no number.
        ForeignAccounts never = CurrencyRegimeCheck.book(TRADE, TRADE, DEEP, 0, LEAN);
        never.setRegime(ON_GOLD);
        assertTrue("a currency never handed a gold price cannot enter Gold: setRegime(GOLD) is refused, it stays on Lean and no mint is struck",
                never.getRegime() == LEAN && never.getMintPrice() == 0 && never.getMintRate() == 0 && !never.hasRate(GOLD));
        assertTrue("...and its mintAtToday() is NaN: there is no par to offer", Double.isNaN(never.mintAtToday()));
        ForeignAccounts eight = CurrencyRegimeCheck.book(TRADE, TRADE, DEEP, 0, LEAN);
        eight.setMoneyRates(Arrays.copyOf(rates(PRICE), WorldMoneys.EIGHT.size()));
        eight.setRegime(ON_GOLD);
        assertTrue("...nor one handed the eight's rates and not gold's", eight.getRegime() == LEAN && !eight.hasRate(GOLD) && eight.getMintPrice() == 0);
        ForeignAccounts nan = CurrencyRegimeCheck.book(TRADE, TRADE, DEEP, 0, LEAN);
        nan.setMoneyRates(rates(Double.NaN));
        nan.setRegime(ON_GOLD);
        assertTrue("...nor one handed a gold price that is no number", nan.getRegime() == LEAN && !nan.hasRate(GOLD) && nan.getMintPrice() == 0);
        assertTrue("...whose mintAtToday() is NaN too", Double.isNaN(nan.mintAtToday()));
        nan.setMoneyRates(rates(PRICE));
        nan.setRegime(ON_GOLD);
        assertTrue("...and the refusal cleared nothing: once the price is handed it enters", nan.getRegime() == ON_GOLD && nan.getMintPrice() > 0);

        // setMintPrice(): the typed price over gold's is the centre.
        double typed = 30;
        fx.setMintPrice(typed);
        close("setMintPrice(30) under Gold: the mint price is the typed price", fx.getMintPrice(), typed, 1e-12);
        close("...the centre is the typed price over gold's price", fx.goldCentre(), typed / PRICE, 1e-12);
        close("...and the mint rate is that centre", fx.getMintRate(), typed / PRICE, 1e-12);
        double struck = fx.getMintPrice();
        for (double nonsense : new double[] { 0, -5, Double.NaN, Double.POSITIVE_INFINITY }) fx.setMintPrice(nonsense);
        same("...a price that is zero, negative or no number changes nothing", fx.getMintPrice(), struck);
        ForeignAccounts lean = CurrencyRegimeCheck.book(TRADE, TRADE, DEEP, 0, LEAN);
        lean.setMoneyRates(rates(PRICE));
        lean.setMintPrice(typed);
        lean.openGoldEvent(LEFT_1933);
        assertTrue("outside Gold setMintPrice() does nothing, and no date can be opened", lean.getMintPrice() == 0 && lean.getMintRate() == 0 && lean.getGoldEvent() == NO_EVENT);

        // The mint that follows the dollar stops following when the player types a price; leaving Gold clears the following and the date, and keeps the gold.
        ForeignAccounts held = onGold(TRADE, TRADE, 1_000, 20_000, 0, 1.0);
        double ounces = held.getHolding(GOLD);
        assertTrue("fixture: a currency on Gold whose vault holds gold bought by name", ounces > 0 && held.getRegime() == ON_GOLD);
        held.openGoldEvent(LEFT_1933);
        held.answerGoldEvent(ForeignAccounts.GoldChoice.FOLLOW);
        assertTrue("answering FOLLOW closes the date and keeps the mint following the dollar", held.getGoldEvent() == NO_EVENT && held.isMintFollowing());
        held.setMintPrice(25);
        assertTrue("typing a mint price stops the mint following the dollar", !held.isMintFollowing());
        held.answerGoldEvent(ForeignAccounts.GoldChoice.FOLLOW);
        assertTrue("an answer with no date open does nothing", !held.isMintFollowing() && held.getGoldEvent() == NO_EVENT);
        held.openGoldEvent(PAR_1934);
        held.answerGoldEvent(ForeignAccounts.GoldChoice.FOLLOW);
        held.openGoldEvent(WINDOW_1971);
        assertTrue("fixture: following the dollar with a date open", held.isMintFollowing() && held.getGoldEvent() == WINDOW_1971);
        held.setRegime(LEAN);
        assertTrue("leaving Gold clears the following and the open date", held.getRegime() == LEAN && !held.isMintFollowing() && held.getGoldEvent() == NO_EVENT);
        same("...and keeps the gold in the vault: the ounces are what they were", held.getHolding(GOLD), ounces);
        same("...worth gold's price an ounce", held.getHoldingUsd(GOLD), ounces * PRICE);

        // The cover at a par not yet struck (Policy's staged note): goldCover() when the par is the one in force, and the ounces at the par over M0 off Gold.
        ForeignAccounts at = onGold(TRADE, TRADE, 1_000, 20_000, 0, 2.0);
        double m0 = at.goldAtMint() / 2.0;
        close("goldCoverAt() at the mint price in force is goldCover() (" + String.format("%.4f", at.goldCover(m0)) + ")", at.goldCoverAt(at.getMintPrice(), m0), at.goldCover(m0), 1e-12);
        close("...at twice that par, twice the cover", at.goldCoverAt(2 * at.getMintPrice(), m0), 2 * at.goldCover(m0), 1e-12);
        close("...and off Gold, the vault's ounces at the par over M0: what entering at it would give", held.goldCoverAt(PRICE, ounces * PRICE / 2), 2, 1e-12);
    }

    /* =====================================================================
       2. THE GOLD POINTS HOLD THE RATE; GOLD IS PAID FIRST AND BOUGHT
       ===================================================================== */

    static void theGoldPointsHoldTheRate() {
        out.println("--- 2. the gold points hold the rate: the sale is paid in gold, the purchase made into gold, the US$ untouched; a band of the same width deals the same ---");
        final double usdK = 40_000, goldK = 60_000;
        final int months = 12;

        // The weak edge: a deficit (exports .8 of imports) weakens the shadow past it.
        ForeignAccounts weak = onGold(.8 * TRADE, TRADE, usdK, goldK, 0, 1.0);
        ForeignAccounts bandWeak = bandOfThePoints();
        ForeignAccounts bandDeficit = CurrencyRegimeCheck.book(.8 * TRADE, TRADE, DEEP, 0, LEAN);
        bandDeficit.setRegime(BAND);
        bandDeficit.setBand(bandDeficit.getRate(), 0, ForeignAccounts.GOLD_POINTS);
        assertTrue("fixture: a gold currency and a band of GOLD_POINTS on the same centre and trade, the edges the same", weak.getRegime() == ON_GOLD
                && bandDeficit.getRegime() == BAND && within(bandDeficit.bandWeakEdge(), weak.goldWeakEdge(), 1e-12) && within(bandDeficit.bandStrongEdge(), weak.goldStrongEdge(), 1e-12)
                && bandWeak.getRegime() == BAND);
        int pastEdge = 0, atEdge = 0, usdKept = 0, goldPaid = 0, sold = 0, sameAsBand = 0, held = 0;
        double worstOunces = 0, dealt = 0;
        for (int m = 0; m < months; m++) {
            double usdBefore = weak.getHolding(0), ouncesBefore = weak.getHolding(GOLD);
            month(weak, PRICE, .8 * TRADE, TRADE);
            CurrencyRegimeCheck.month(bandDeficit, .8 * TRADE, TRADE);
            if (weak.getShadowRate() > weak.goldWeakEdge()) pastEdge++;
            if (Double.compare(weak.getRate(), weak.goldWeakEdge()) == 0) atEdge++;
            if (Double.compare(weak.getHolding(0), usdBefore) == 0) usdKept++;
            double paid = (ouncesBefore - weak.getHolding(GOLD)) * PRICE;
            worstOunces = Math.max(worstOunces, Math.abs(paid - weak.getDefenceUsd()));
            if (within(paid, weak.getDefenceUsd(), 1e-9)) goldPaid++;
            if (weak.getDefenceUsd() > 0) sold++;
            if (within(weak.getDefenceUsd(), bandDeficit.getDefenceUsd(), 1e-9)) sameAsBand++;
            if (weak.getRegime() == ON_GOLD) held++;
            dealt += weak.getDefenceUsd();
        }
        out.printf("   %d months of a deficit: the gold currency sold US$%,.1fk, all out of its US$%,.0fk of gold (the first month's US$%,.1fk), the band US$%,.1fk%n", months, dealt, goldK,
                bandDeficit.getDefenceUsdLifetime() > 0 ? bandDeficit.getDefenceUsdLifetime() / months : 0, bandDeficit.getDefenceUsdLifetime());
        assertTrue("fixture: the shadow stands past the weak edge in every month (" + pastEdge + " of " + months + ") and the currency stays on Gold", pastEdge == months && held == months);
        assertTrue("past the weak edge the rate is goldWeakEdge() to the bit, every month (" + atEdge + " of " + months + ")", atEdge == months);
        assertTrue("...the hold sold dollars in every month (" + sold + " of " + months + ")", sold == months);
        assertTrue("...paid out of gold: the ounces fell by getDefenceUsd() over gold's price, every month (worst gap US$" + String.format("%.2e", worstOunces) + "k)", goldPaid == months);
        assertTrue("...and the US$ balance was untouched, to the bit, every month (" + usdKept + " of " + months + ")", usdKept == months);
        assertTrue("a band of GOLD_POINTS on the same centre sold the same dollars, every month (" + sameAsBand + " of " + months + "): Gold's hold is the band's rule", sameAsBand == months);

        // The strong edge: a surplus (exports 1.2 of imports) strengthens the shadow past it.
        ForeignAccounts strong = onGold(1.2 * TRADE, TRADE, usdK, goldK, 0, 1.0);
        ForeignAccounts bandSurplus = CurrencyRegimeCheck.book(1.2 * TRADE, TRADE, DEEP, 0, LEAN);
        bandSurplus.setRegime(BAND);
        bandSurplus.setBand(bandSurplus.getRate(), 0, ForeignAccounts.GOLD_POINTS);
        pastEdge = atEdge = usdKept = goldPaid = sameAsBand = 0;
        int bought = 0, soldAny = 0;
        double buys = 0;
        for (int m = 0; m < months; m++) {
            double usdBefore = strong.getHolding(0), ouncesBefore = strong.getHolding(GOLD);
            month(strong, PRICE, 1.2 * TRADE, TRADE);
            CurrencyRegimeCheck.month(bandSurplus, 1.2 * TRADE, TRADE);
            if (strong.getShadowRate() < strong.goldStrongEdge()) pastEdge++;
            if (Double.compare(strong.getRate(), strong.goldStrongEdge()) == 0) atEdge++;
            if (Double.compare(strong.getHolding(0), usdBefore) == 0) usdKept++;
            if (within((strong.getHolding(GOLD) - ouncesBefore) * PRICE, strong.getEdgeBoughtUsd(), 1e-9)) goldPaid++;
            if (strong.getEdgeBoughtUsd() > 0) bought++;
            if (strong.getDefenceUsd() > 0) soldAny++;
            if (within(strong.getEdgeBoughtUsd(), bandSurplus.getEdgeBoughtUsd(), 1e-9)) sameAsBand++;
            buys += strong.getEdgeBoughtUsd();
        }
        out.printf("   %d months of a surplus: the gold currency bought US$%,.1fk into gold, the band US$%,.1fk%n", months, buys, bandSurplus.getEdgeBoughtUsdLifetime());
        assertTrue("fixture: the shadow stands past the strong edge in every month (" + pastEdge + " of " + months + ")", pastEdge == months);
        assertTrue("past the strong edge the rate is goldStrongEdge() to the bit, every month (" + atEdge + " of " + months + ")", atEdge == months);
        assertTrue("...the hold bought dollars in every month and sold in none (" + bought + ", " + soldAny + ")", bought == months && soldAny == 0);
        assertTrue("...into gold: the ounces rose by getEdgeBoughtUsd() over gold's price, every month (" + goldPaid + " of " + months + ")", goldPaid == months);
        assertTrue("...and the US$ balance was untouched, to the bit, every month (" + usdKept + " of " + months + ")", usdKept == months);
        assertTrue("a band of GOLD_POINTS on the same centre bought the same dollars, every month (" + sameAsBand + " of " + months + ")", sameAsBand == months);

        // Inside the points: a small deficit and a small surplus put the shadow between the edges, and nothing is dealt.
        for (double exports : new double[] { .99 * TRADE, 1.01 * TRADE }) {
            ForeignAccounts inside = onGold(exports, TRADE, usdK, goldK, 0, 1.0);
            int quiet = 0, between = 0, free = 0;
            for (int m = 0; m < months; m++) {
                double usdBefore = inside.getHolding(0), ouncesBefore = inside.getHolding(GOLD);
                month(inside, PRICE, exports, TRADE);
                if (inside.getShadowRate() < inside.goldWeakEdge() && inside.getShadowRate() > inside.goldStrongEdge()) between++;
                if (inside.getDefenceUsd() == 0 && inside.getEdgeBoughtUsd() == 0 && Double.compare(inside.getHolding(0), usdBefore) == 0
                        && Double.compare(inside.getHolding(GOLD), ouncesBefore) == 0) quiet++;
                if (Double.compare(inside.getRate(), inside.getShadowRate()) == 0 && !inside.isHeld()) free++;
            }
            assertTrue("exports " + exports / TRADE + " of imports: the shadow stands between the edges in every month (" + between + " of " + months + ")", between == months);
            assertTrue("...nothing is dealt in any, the vault is where it was to the bit (" + quiet + " of " + months + "), and the rate is the shadow's (" + free + ")",
                    quiet == months && free == months);
        }
    }

    /* =====================================================================
       3. THE CENTRE MOVES WITH GOLD; FOLLOWING HOLDS IT
       ===================================================================== */

    /** The months of the US$'s leaving gold: March 1933, the last month at the first par, to February 1934, the first at the second. */
    static final int FIRST = GoldPrice.FLOAT_START - 1, LAST = GoldPrice.FLOAT_START + GoldPrice.FLOAT_STEPS;

    static void theCentreMovesWithGold() {
        out.println("--- 3. the centre moves with gold: the mint price over the month's price; following holds it at the mint rate, staying leaves the mint price ---");
        // A deep vault of gold, so the sales that hold the rate at a falling centre are small beside it, and a cover of 1 to start from.
        final double goldK = 5_000_000;
        ForeignAccounts stay = onGold(TRADE, TRADE, 1_000, goldK, 0, 1.0);
        ForeignAccounts follow = onGold(TRADE, TRADE, 1_000, goldK, 0, 1.0);
        ForeignAccounts alone = onGold(TRADE, TRADE, 1_000, goldK, 0, 1.0);
        double mint = stay.getMintPrice(), mintRate = stay.getMintRate();
        double centreMarch = stay.goldCentre();
        assertTrue("fixture: three gold currencies struck alike in March 1933 (month " + FIRST + "), the price the statute's PAR_1900", stay.getRegime() == ON_GOLD
                && Double.compare(follow.getMintPrice(), mint) == 0 && Double.compare(alone.getMintPrice(), mint) == 0 && GoldPrice.official(FIRST) == PRICE);

        int centreRight = 0, mintStays = 0, inPoints = 0, fell = 0, months = 0, followCentre = 0, followMint = 0, stayAnswered = 0;
        double before = Double.NaN, febCentre = Double.NaN, followFeb = Double.NaN;
        for (int t = FIRST; t <= LAST; t++) {
            double price = GoldPrice.official(t);
            month(alone, price, TRADE, TRADE);
            month(stay, price, TRADE, TRADE);
            if (t == GoldPrice.FLOAT_START) {
                // April 1933: the dollar leaves gold, the date opens for the city on gold, and is answered after the month.
                stay.openGoldEvent(LEFT_1933);
                follow.openGoldEvent(LEFT_1933);
            }
            month(follow, price, TRADE, TRADE);
            if (t == GoldPrice.FLOAT_START) {
                stay.answerGoldEvent(ForeignAccounts.GoldChoice.STAY);
                follow.answerGoldEvent(ForeignAccounts.GoldChoice.FOLLOW);
                if (stay.getGoldEvent() == NO_EVENT && follow.getGoldEvent() == NO_EVENT) stayAnswered++;
                close("answering FOLLOW re-strikes the mint price at once: the mint rate times the month's price", follow.getMintPrice(), mintRate * price, 1e-12);
            }
            months++;
            if (within(stay.goldCentre(), mint / price, 1e-12)) centreRight++;
            if (Double.compare(stay.getMintPrice(), mint) == 0 && Double.compare(alone.getMintPrice(), mint) == 0) mintStays++;
            if (stay.getRate() <= stay.goldWeakEdge() * (1 + 1e-12) && stay.getRate() >= stay.goldStrongEdge() * (1 - 1e-12)) inPoints++;
            if (t > FIRST && t < LAST && stay.goldCentre() < before) fell++;
            if (t > GoldPrice.FLOAT_START && within(follow.goldCentre(), mintRate, 1e-12)) followCentre++;
            if (t > GoldPrice.FLOAT_START && within(follow.getMintPrice(), mintRate * price, 1e-12)) followMint++;
            before = stay.goldCentre();
            if (t == LAST) {
                febCentre = stay.goldCentre();
                followFeb = follow.goldCentre();
            }
        }
        out.printf("   March 1933's centre %.6f, February 1934's %.6f (the D$ %.1f%% dearer against the US$); following, February's is %.6f%n", centreMarch, febCentre,
                100 * (GoldPrice.PAR_1934 / GoldPrice.PAR_1900 - 1), followFeb);
        assertTrue("every month from March 1933 to February 1934 the centre is the mint price over that month's price (" + centreRight + " of " + months + ")", centreRight == months);
        assertTrue("...the mint price itself never moves, answered STAY or never answered, to the bit (" + mintStays + " of " + months + ")", mintStays == months);
        assertTrue("...and the rate is held inside the gold points of the centre, every month (" + inPoints + " of " + months + ")", inPoints == months);
        assertTrue("...the centre falls in each of the " + (GoldPrice.FLOAT_STEPS) + " months the price climbs (" + fell + ")", fell == GoldPrice.FLOAT_STEPS);
        close("by February 1934 the centre is March 1933's times PAR_1900 / PAR_1934", febCentre, centreMarch * GoldPrice.PAR_1900 / GoldPrice.PAR_1934, 1e-12);
        close("...the D$ 69.3% dearer: PAR_1934 over PAR_1900 less one", GoldPrice.PAR_1934 / GoldPrice.PAR_1900 - 1, .693, 1e-3);
        close("...which is the centre's fall: March's over February's centre less one", centreMarch / febCentre - 1, GoldPrice.PAR_1934 / GoldPrice.PAR_1900 - 1, 1e-12);
        assertTrue("answering STAY closes the date (and FOLLOW does too), and the mint stops following", stayAnswered == 1 && !stay.isMintFollowing() && follow.isMintFollowing());
        assertTrue("the twin that answered FOLLOW keeps the centre at the mint rate in every month after (" + followCentre + " of " + (LAST - GoldPrice.FLOAT_START) + ")",
                followCentre == LAST - GoldPrice.FLOAT_START && followMint == LAST - GoldPrice.FLOAT_START);
        close("...so in February 1934 its centre is the mint rate, not March's times the ratio", followFeb, mintRate, 1e-12);
        same("the twin never asked has the same centre as the one that answered STAY, to the bit", alone.goldCentre(), stay.goldCentre());
        same("...and the same rate", alone.getRate(), stay.getRate());
    }

    /* =====================================================================
       4. THE COVER BREAKS IT
       ===================================================================== */

    static void theCoverBreaksIt() {
        out.println("--- 4. the cover breaks it: a sale that would leave it under COVER_RATIO breaks the month, a purchase never does, the vault's floor is not asked ---");
        final double deficit = .8 * TRADE;
        // The sale one month of this deficit asks does not depend on the vault: a probe with a full cover reads it.
        ForeignAccounts probe = onGold(deficit, TRADE, 40_000, 5_000_000, 0, 1.0);
        month(probe, PRICE, deficit, TRADE);
        double sale = probe.getDefenceUsd();
        assertTrue("fixture: a deficit month's hold sells US$" + String.format("%,.1fk", sale) + " with a full cover", sale > 0 && probe.getRegime() == ON_GOLD);

        // Gold twenty times that sale, so the sale is a twentieth of the gold; the money base puts the cover after the sale on either side of the law's.
        final double goldK = 20 * sale;
        ForeignAccounts shape = onGold(deficit, TRADE, 40_000, goldK, 0, 1.0);
        double ounces = shape.getHolding(GOLD), mintPrice = shape.getMintPrice();
        double left = ounces - sale / PRICE;
        // ...the cover after the sale read over M0 after it, the sale's D$ at the month's rate retired (FB14; GD3's review, item 6): the base is that much deeper.
        double saleLocal = sale * shape.getRate();
        double under = left * mintPrice / (ForeignAccounts.COVER_RATIO * .99) + saleLocal, over = left * mintPrice / (ForeignAccounts.COVER_RATIO * 1.01) + saleLocal;

        ForeignAccounts breaks = onGold(deficit, TRADE, 40_000, goldK, 0, 1.0), holds = onGold(deficit, TRADE, 40_000, goldK, 0, 1.0);
        breaks.setMoneyBase(under);
        holds.setMoneyBase(over);
        breaks.openGoldEvent(LEFT_1933);
        double usdBefore = breaks.getHolding(0), ouncesBefore = breaks.getHolding(GOLD);
        assertTrue("fixture: before the month both covers stand over the law's (" + String.format("%.4f", breaks.goldCover(under)) + " and " + String.format("%.4f", holds.goldCover(over))
                + " against " + ForeignAccounts.COVER_RATIO + "), and the sale would leave one 1% under it and the other 1% over", breaks.goldCover(under) > ForeignAccounts.COVER_RATIO
                && holds.goldCover(over) > ForeignAccounts.COVER_RATIO && breaks.getRegime() == ON_GOLD && holds.getRegime() == ON_GOLD
                && within(breaks.goldCover(under - saleLocal) * (1 - sale / PRICE / ounces), ForeignAccounts.COVER_RATIO * .99, 1e-9)
                && within(holds.goldCover(over - saleLocal) * (1 - sale / PRICE / ounces), ForeignAccounts.COVER_RATIO * 1.01, 1e-9));
        month(breaks, PRICE, deficit, TRADE);
        month(holds, PRICE, deficit, TRADE);
        assertTrue("a sale that would leave the cover under COVER_RATIO breaks the month: BreakCause.COVER, and the regime is Float", breaks.brokeThisMonth()
                && breaks.getLastBreakCause() == ForeignAccounts.BreakCause.COVER && breaks.getRegime() == FLOAT && breaks.getBreaks() == 1);
        assertTrue("...nothing was sold: no dollars dealt, the ounces and the US$ where they were, to the bit", breaks.getDefenceUsd() == 0
                && Double.compare(breaks.getHolding(GOLD), ouncesBefore) == 0 && Double.compare(breaks.getHolding(0), usdBefore) == 0);
        close("...the rate landed where breakLanding() says: the twin that held would have broken at " + String.format("%.6f", holds.breakLanding()), breaks.getRate(), holds.breakLanding(), 1e-12);
        assertTrue("...past the shadow on the weak side, the shadow the gold held it under", breaks.getRate() > breaks.getLastBreakShadow() && breaks.getLastBreakShadow() > breaks.goldWeakEdge());
        assertTrue("...and the mint stops following and the open date closes with the gold", !breaks.isMintFollowing() && breaks.getGoldEvent() == NO_EVENT);
        assertTrue("the twin whose sale leaves the cover just over COVER_RATIO holds: Gold, the rate at the weak edge, no break", !holds.brokeThisMonth() && holds.getRegime() == ON_GOLD
                && holds.getLastBreakCause() == ForeignAccounts.BreakCause.NONE && Double.compare(holds.getRate(), holds.goldWeakEdge()) == 0);
        close("...it sold what the probe sold, out of the gold", holds.getDefenceUsd(), sale, 1e-9);
        assertTrue("...and the cover it is left with, over M0 less the sale retired, is over the law's (" + String.format("%.4f", holds.goldCover(over - saleLocal)) + ")",
                holds.goldCover(over - saleLocal) >= ForeignAccounts.COVER_RATIO);

        // A purchase never breaks it, whatever the cover.
        ForeignAccounts buys = onGold(1.2 * TRADE, TRADE, 40_000, 60_000, 0, 1.0);
        buys.setMoneyBase(buys.goldAtMint() / (ForeignAccounts.COVER_RATIO / 4));
        assertTrue("fixture: a cover far under COVER_RATIO (" + String.format("%.3f", buys.goldCover(buys.goldAtMint() / (ForeignAccounts.COVER_RATIO / 4))) + ")",
                buys.goldCover(buys.goldAtMint() / (ForeignAccounts.COVER_RATIO / 4)) < ForeignAccounts.COVER_RATIO / 2);
        double ouncesBought = buys.getHolding(GOLD);
        month(buys, PRICE, 1.2 * TRADE, TRADE);
        assertTrue("a purchase at the strong edge with the cover under the floor holds: Gold, the rate at the strong edge, gold bought, no break", !buys.brokeThisMonth()
                && buys.getRegime() == ON_GOLD && Double.compare(buys.getRate(), buys.goldStrongEdge()) == 0 && buys.getEdgeBoughtUsd() > 0 && buys.getHolding(GOLD) > ouncesBought);

        // The vault's floor (VAULT_FLOOR months of imports) does not break Gold: a vault under it with a full cover holds, the same vault on a peg breaks.
        // A vault of four fifths of one month of imports: thin, so that the shadow it weakens (the import cover is a term of it) asks a sale, and the gold holds enough to pay it.
        final double thinK = .8 * CurrencyRegimeCheck.book(TRADE, TRADE, 0, 0, LEAN).vaultFloorUsd();
        ForeignAccounts thin = onGold(TRADE, TRADE, 0, thinK, 0, 3.0);
        ForeignAccounts peg = CurrencyRegimeCheck.book(TRADE, TRADE, thinK, 0, PEG);
        assertTrue("fixture: a vault of US$" + String.format("%,.0fk", thin.getReservesUsd()) + " under one month of imports (US$" + String.format("%,.0fk", thin.vaultFloorUsd())
                + "), the gold's cover 3, and the same vault pegged", thin.getReservesUsd() < ForeignAccounts.VAULT_FLOOR * thin.vaultFloorUsd() && thin.goldCover(thin.goldAtMint() / 3.0) > 1
                && peg.getReservesUsd() < peg.vaultFloorUsd() && peg.getRegime() == PEG);
        month(thin, PRICE, TRADE, TRADE);
        month(peg, PRICE, TRADE, TRADE);
        assertTrue("the peg on that vault breaks for want of it: BreakCause.VAULT", peg.brokeThisMonth() && peg.getLastBreakCause() == ForeignAccounts.BreakCause.VAULT);
        assertTrue("...the gold on it holds, and sold (US$" + String.format("%,.1fk", thin.getDefenceUsd()) + ") out of its gold", !thin.brokeThisMonth() && thin.getRegime() == ON_GOLD
                && thin.getDefenceUsd() > 0 && thin.getReservesUsd() < thin.vaultFloorUsd());
    }

    /* =====================================================================
       5. DOUBT IS SCALED BY THE COVER
       ===================================================================== */

    /** How many seeded currencies and months the doubt is counted over. */
    static final int SEEDS = 100, MONTHS = 12;

    /** The legal cover a sale does not break: just over COVER_RATIO, by more than a month's sale of this deep a vault takes off it. */
    static final double LEGAL = ForeignAccounts.COVER_RATIO * 1.001;

    /** The doubt over SEEDS seeded gold currencies held at a gap of about a quarter above the centre, each kept at this cover: breaks by doubt, by cover, the expected and its sd, the months' hazard range. */
    static double[] doubtRun(double cover) {
        int doubt = 0, byCover = 0;
        double expected = 0, variance = 0, hMin = Double.POSITIVE_INFINITY, hMax = 0, months = 0;
        for (int s = 0; s < SEEDS; s++) {
            ForeignAccounts fx = onGold(TRADE, TRADE, 40_000, 5e7, CurrencyRegimeCheck.SEED + s, cover);
            fx.setMintPrice(Math.exp(-.25) * PRICE);   // a centre a quarter under the shadow's rate of 1: the D$ stands at a gap of about +.25 from it
            for (int m = 0; m < MONTHS && fx.getRegime() == ON_GOLD; m++) {
                fx.setMoneyBase(fx.goldAtMint() / cover);
                month(fx, PRICE, TRADE, TRADE);
                double h = fx.getLastHazard();
                expected += h;
                variance += h * (1 - h);
                hMin = Math.min(hMin, h);
                hMax = Math.max(hMax, h);
                months++;
                if (fx.brokeThisMonth()) {
                    if (fx.getLastBreakCause() == ForeignAccounts.BreakCause.DOUBT) doubt++;
                    else if (fx.getLastBreakCause() == ForeignAccounts.BreakCause.COVER) byCover++;
                }
            }
        }
        return new double[] { doubt, byCover, expected, Math.sqrt(variance), hMin, hMax, months };
    }

    static void doubtIsScaledByTheCover() {
        out.println("--- 5. doubt is scaled by the cover: the peg's chance at the legal cover, none at a full one ---");
        double gap = ForeignAccounts.BREAK_GAP + .1;
        double peg = ForeignAccounts.hazard(gap);
        assertTrue("fixture: a gap of " + gap + " has a hazard of several percent a month (" + String.format("%.4f", peg) + ")", peg > .03 && peg < .1);
        same("goldHazard(gap, COVER_RATIO) is hazard(gap): the peg's own chance at the legal cover", ForeignAccounts.goldHazard(gap, ForeignAccounts.COVER_RATIO), peg);
        same("...and under the legal cover too", ForeignAccounts.goldHazard(gap, ForeignAccounts.COVER_RATIO / 2), peg);
        same("...and at no cover at all", ForeignAccounts.goldHazard(gap, 0), peg);
        same("goldHazard(gap, 1) is nothing: a full cover never doubts", ForeignAccounts.goldHazard(gap, 1), 0);
        same("...nor over a full one", ForeignAccounts.goldHazard(gap, 5), 0);
        close("half way between the legal and the full cover it is half of the peg's", ForeignAccounts.goldHazard(gap, (1 + ForeignAccounts.COVER_RATIO) / 2), peg / 2, 1e-12);
        same("a gap under the centre counts as none: goldHazard(-.3, COVER_RATIO) is BREAK_BASE", ForeignAccounts.goldHazard(-.3, ForeignAccounts.COVER_RATIO), ForeignAccounts.BREAK_BASE);

        double mid = (1 + LEGAL) / 2;
        double[] full = doubtRun(1.0), half = doubtRun(mid), legal = doubtRun(LEGAL);
        out.printf("   %d seeded currencies, %d months, the centre a quarter under the shadow: by doubt, a full cover %d (expected %.1f), the midpoint's %d (expected %.1f), the legal"
                + " cover's %d (expected %.1f, sd %.1f); by cover %d, %d, %d; the legal one's hazard %.3f to %.3f over %.0f months%n", SEEDS, MONTHS, (int) full[0], full[2],
                (int) half[0], half[2], (int) legal[0], legal[2], legal[3], (int) full[1], (int) half[1], (int) legal[1], legal[4], legal[5], legal[6]);
        assertTrue("fixture: held at a gap whose hazard is several percent a month, on the legal twins (a month's hazard averages " + String.format("%.3f", legal[2] / legal[6]) + ", the largest " + String.format("%.3f", legal[5]) + ")",
                legal[2] / legal[6] > .02 && legal[2] / legal[6] < .1 && legal[5] < .15 && legal[6] > SEEDS * MONTHS / 2);
        assertTrue("fixture: none of the three broke by the cover: the sales are small beside the gold, only doubt is counted (" + (int) (full[1] + half[1] + legal[1]) + ")", full[1] + half[1] + legal[1] == 0);
        assertTrue("the currencies at a full cover never break by doubt, and their hazard is nothing every month (" + (int) full[0] + ", the largest " + full[5] + ")", full[0] == 0 && full[5] == 0);
        assertTrue("the ones at the legal cover do (" + (int) legal[0] + " of " + SEEDS + "), as many as the hazard each month puts them at (within four sd of " + String.format("%.1f", legal[2]) + ")",
                legal[0] > 0 && Math.abs(legal[0] - legal[2]) <= 4 * legal[3]);
        assertTrue("the ones half way between break as often as half the legal chance puts them at (" + (int) half[0] + " against " + String.format("%.1f", half[2]) + ")",
                half[0] > 0 && Math.abs(half[0] - half[2]) <= 4 * Math.max(1, Math.sqrt(half[2])));
        assertTrue("...fewer than the legal ones and more than the full ones (" + (int) full[0] + " < " + (int) half[0] + " < " + (int) legal[0] + ")", full[0] < half[0] && half[0] < legal[0]);
    }

    /* =====================================================================
       6. DEFEND THE GOLD SETS THE DIAL
       ===================================================================== */

    static void defendTheGoldSetsTheDial() {
        out.println("--- 6. Defend the gold sets the dial: a bare DebtManager, the spread the cover asks, the aims, and the aim that goes with a break ---");
        final double floor = ForeignAccounts.COVER_RATIO, from = DebtManager.GOLD_DEFENCE_FROM, defence = DebtManager.GOLD_DEFENCE;
        same("goldSpread() is nothing at GOLD_DEFENCE_FROM", DebtManager.goldSpread(from), 0);
        same("...and over it", DebtManager.goldSpread(from + 1), 0);
        same("...and with the gold at infinity over a base of none", DebtManager.goldSpread(Double.POSITIVE_INFINITY), 0);
        same("goldSpread() is GOLD_DEFENCE at COVER_RATIO", DebtManager.goldSpread(floor), defence);
        same("...and under it", DebtManager.goldSpread(floor / 2), defence);
        same("...and with no cover at all", DebtManager.goldSpread(0), defence);
        close("half way between the two it is half of GOLD_DEFENCE", DebtManager.goldSpread((from + floor) / 2), defence / 2, 1e-12);
        boolean rises = true;
        double last = -1;
        for (double c = from; c >= floor - 1e-12; c -= (from - floor) / 8) {
            double spread = DebtManager.goldSpread(c);
            rises &= spread > last || (last < 0 && spread == 0);
            last = spread;
        }
        assertTrue("it rises as the cover falls between: each step of an eighth of the way down asks more than the one before", rises && last == defence);
        assertTrue("GOLD_DEFENCE_FROM is twice the legal floor: nothing asked at twice the floor", from == 2 * floor);

        DebtManager dm = new DebtManager();
        DecisionLog log = new DecisionLog();
        dm.recordTo(log);
        dm.setWorldRate(.04);
        boolean[] tied = { true };
        String[] code = { "USD" };
        dm.setTiedSource(() -> tied[0]);
        dm.setTieMoneySource(() -> code[0]);
        dm.setPegSpread(.005);
        dm.setAutopilot(true);
        dm.setAim(DebtManager.Aim.GOLD);
        double cover = (from + floor) / 2, gap = .2;
        double bound = Math.max(DebtManager.MIN_POLICY_RATE, Math.min(DebtManager.MAX_POLICY_RATE, dm.tieRate() + DebtManager.goldSpread(cover)));
        same("with the autopilot aiming at the gold, goldRate() is the tie rate plus the spread the cover asks", dm.goldRate(gap, cover), bound);
        assertTrue("...the US's rate (the tie money is the US$) and not the gap's: the gap changes nothing", dm.tieRate() == dm.worldRate() && Double.compare(dm.goldRate(.9, cover), dm.goldRate(-.9, cover)) == 0);
        dm.setAim(DebtManager.Aim.CURRENCY);
        same("aiming at the currency it is the tie rate plus CURRENCY_WEIGHT x the gap", dm.goldRate(gap, cover),
                Math.max(DebtManager.MIN_POLICY_RATE, Math.min(DebtManager.MAX_POLICY_RATE, dm.tieRate() + DebtManager.CURRENCY_WEIGHT * gap)));
        dm.setAim(DebtManager.Aim.MIX);
        same("...and aiming at a mix", dm.goldRate(gap, cover), Math.max(DebtManager.MIN_POLICY_RATE, Math.min(DebtManager.MAX_POLICY_RATE, dm.tieRate() + DebtManager.CURRENCY_WEIGHT * gap)));
        dm.setAim(DebtManager.Aim.GOLD);
        dm.setAutopilot(false);
        same("with the autopilot off it is the player's spread over the tie rate whatever the aim", dm.goldRate(gap, cover),
                Math.max(DebtManager.MIN_POLICY_RATE, Math.min(DebtManager.MAX_POLICY_RATE, dm.tieRate() + dm.getPegSpread())));
        dm.setAutopilot(true);
        dm.setWorldRate(.95);
        same("the dial stays inside its bounds: the spread over a US rate of 95% is clamped to MAX_POLICY_RATE", dm.goldRate(gap, floor), DebtManager.MAX_POLICY_RATE);
        dm.setWorldRate(.04);

        // tiedRate(), a peg's dial, reads the gold aim as the player's spread (the gold aim means nothing under a peg).
        same("tiedRate() with the autopilot aiming at the gold reads the player's spread", dm.tiedRate(gap),
                Math.max(DebtManager.MIN_POLICY_RATE, Math.min(DebtManager.MAX_POLICY_RATE, dm.tieRate() + dm.getPegSpread())));
        // dropGoldAim() writes nothing.
        int lines = log.size();
        dm.dropGoldAim();
        assertTrue("dropGoldAim() makes the aim Inflation and writes no decision line (" + lines + " lines before and after)", dm.getAim() == DebtManager.Aim.INFLATION && log.size() == lines);
        dm.setAim(DebtManager.Aim.CURRENCY);
        lines = log.size();
        dm.dropGoldAim();
        assertTrue("...and does nothing to another aim", dm.getAim() == DebtManager.Aim.CURRENCY && log.size() == lines);
        dm.setAim(DebtManager.Aim.GOLD);
        assertTrue("setAim() does write its line: \"" + (log.last() == null ? "" : log.last().label()) + "\"", log.last() != null && log.last().label().equals("Central bank aims at Defend the gold"));
        tied[0] = false;
        assertTrue("untied, the tie money is none and the tie rate the US's: the autopilot aiming at inflation is the rule's", !dm.isTied() && dm.tieMoney() == null && dm.tieRate() == dm.worldRate());
    }

    /* =====================================================================
       THE TOWN (7-10): one town played to March 1933, saved once, loaded for each
       ===================================================================== */

    /** The slot the shared town is saved to, in the harness's own scratch folder (GameFiles.scratch): never one of the nine. */
    static final int SLOT = 2;

    /** The founders' money put into gold by name, D$ thousands: with less the cover (gold at the mint price over M0) falls under the floor on the way to 1933 and the city is off gold before the dates. */
    static final double GOLD_LOCAL = 40_000;

    /** The cover section 7 holds the town's gold at or over at every month's end on its way to 1933 (FS10): a full one, at which doubt has no chance (ForeignAccounts.goldHazard(gap, 1) is nothing, section 5). */
    static final double HELD_COVER = 1;

    /** The cover section 9 sets the town's gold to, between the floor and the defence's own: where the autopilot's spread is neither nothing nor the whole. */
    static final double MIDWAY = (ForeignAccounts.COVER_RATIO + DebtManager.GOLD_DEFENCE_FROM) / 2;

    /** The slot section 9 saves its town to after the quiet month, in the same scratch folder as SLOT (and not section 10's). */
    static final int QUIET_SLOT = 4;

    /** The base section 9 puts under the town when its own is less, D$ thousands: what the central bank held in March 1933 on the path without the builders' trade (4,964), so the gold the cover keeps outlasts the months' payouts (at most 166 a month on the traced path). */
    static final double M0_FLOOR = 5_000;

    static Game shared;
    static double entryRate, coverMarch1933, centreMarch1933;

    static Game reload(Game from, int slot) {
        Game back = new Game(from.getGameFiles());
        quietly(() -> back.loadGameSave(slot));
        return back;
    }

    static int world(Game g) { return g.getWorldMoneys().month(); }

    static boolean said(Game g, int from, String text) {
        List<DecisionLog.Entry> all = g.getDecisions().entries();
        for (int i = from; i < all.size(); i++) if (all.get(i).label().toLowerCase().contains(text.toLowerCase())) return true;
        return false;
    }

    /** One answer's run from March 1933 to February 1934 (or the month the city came off gold). */
    static final class Run {
        Game g;
        ForeignAccounts fx;
        boolean leftOpen, noticeStood, noticeResolved, parOpen, parNoticeStood, wordedAnswer, centreHeld = true, inPoints = true;
        int raised, resolved, answeredIn, onGoldMonths;
        double centreFeb, rateFeb, worstOff;
    }

    static Run through(Game from, ForeignAccounts.GoldChoice answer, String said) {
        Run r = new Run();
        r.g = reload(from, SLOT);
        r.fx = r.g.getForeignAccounts();
        play(r.g, 1);
        r.leftOpen = r.fx.getGoldEvent() == LEFT_1933;
        Notice open = r.g.getInbox().live("gold:" + LEFT_1933.name());
        r.noticeStood = open != null;
        r.raised = open == null ? 0 : open.getRaised();
        r.answeredIn = r.g.getMonth();
        int before = r.g.getDecisions().size();
        r.g.answerGoldEvent(answer);
        r.wordedAnswer = said(r.g, before, said);
        double mintRate = r.fx.getMintRate();
        while (world(r.g) < LAST && r.fx.getRegime() == ON_GOLD) {
            play(r.g, 1);
            if (r.fx.getRegime() != ON_GOLD) break;
            r.onGoldMonths++;
            double off = Math.abs(r.fx.getRate() / r.fx.goldCentre() - 1);
            r.worstOff = Math.max(r.worstOff, off);
            if (off > ForeignAccounts.GOLD_POINTS + 1e-9) r.inPoints = false;
            if (answer == ForeignAccounts.GoldChoice.FOLLOW && !within(r.fx.goldCentre(), mintRate, 1e-9)) r.centreHeld = false;
            if (world(r.g) == GoldPrice.FLOAT_START + 1) {
                Notice done = r.g.getInbox().latest("gold:" + LEFT_1933.name());
                r.noticeResolved = done != null && done.isResolved();
                r.resolved = done == null ? 0 : done.getResolved();
            }
        }
        if (r.resolved == 0) {   // a leaver's loop never ran: the month after its answer is played here
            if (world(r.g) == GoldPrice.FLOAT_START) play(r.g, 1);
            Notice done = r.g.getInbox().latest("gold:" + LEFT_1933.name());
            r.noticeResolved = done != null && done.isResolved();
            r.resolved = done == null ? 0 : done.getResolved();
        }
        r.centreFeb = r.fx.goldCentre();
        r.rateFeb = r.fx.getRate();
        r.parOpen = r.fx.getGoldEvent() == PAR_1934;
        r.parNoticeStood = r.g.getInbox().live("gold:" + PAR_1934.name()) != null;
        return r;
    }

    static void aTownOnGoldThroughNineteenThirtyThreeAndFour() {
        out.println("\n--- 7. a town on gold through 1933 and 1934 ---");
        Game g = CurrencyRegimeCheck.town("gd3-gold", Founding.defaults());
        ForeignAccounts fx = g.getForeignAccounts();
        play(g, 1);
        // ...all of it (PW2, 2026-11-23): buyForeignCurrency() spends at most the cash, and a town that had spent its cash bought a
        // fraction of the gold and broke off Gold on its cover in 1908, which this section is not about.
        double[] paid = new double[1];
        quietly(() -> paid[0] = g.buyForeignCurrency(GOLD_LOCAL, "XAU"));
        assertTrue("fixture: the treasury pays all of GOLD_LOCAL for the town's gold, out of its cash", paid[0] == GOLD_LOCAL);
        fx.forgetDealing();
        entryRate = fx.getRate();
        quietly(() -> g.setCurrencyRegime(ON_GOLD));
        assertTrue("fixture: the town is on Gold, its aim Defend the gold, struck at the D$'s rate of the day times gold's price (D$" + String.format("%.4f", fx.getMintPrice()) + " an ounce)",
                fx.getRegime() == ON_GOLD && g.getDebtManager().getAim() == DebtManager.Aim.GOLD && within(fx.getMintPrice(), entryRate * PRICE, 1e-9) && g.getGoldCover() > 1);
        // FS10: the cover is held at HELD_COVER or over at every month's end, by gold bought by name and forgotten as set-up, so the town's months on
        // Gold are caused: at a full cover doubt has no chance (section 5), and the cover breaks only a sale that would leave it under the floor.
        double lowest = g.getGoldCover();
        int toppedUp = 0;
        boolean heldEveryMonth = true;
        while (world(g) < FIRST && fx.getRegime() == ON_GOLD) {
            play(g, 1);
            lowest = Math.min(lowest, g.getGoldCover());
            if (fx.getRegime() == ON_GOLD && g.getGoldCover() < HELD_COVER) {
                double ounces = (HELD_COVER - g.getGoldCover()) * g.getGoldBase() / fx.getMintPrice();
                quietly(() -> g.buyForeignCurrency(ounces * fx.getMoneyUsd(GOLD) * fx.getRate(), "XAU"));
                fx.forgetDealing();
                toppedUp++;
            }
            heldEveryMonth &= fx.getRegime() != ON_GOLD || g.getGoldCover() >= HELD_COVER * (1 - 1e-9);
            if (world(g) % 120 == 0) out.printf("   world month %d: cover %.2f, rate %.4f, gold %,.0f thousand oz%n", world(g), g.getGoldCover(), fx.getRate(), fx.getHolding(GOLD));
        }
        coverMarch1933 = g.getGoldCover();
        centreMarch1933 = fx.goldCentre();
        out.printf("   March 1933 (world month %d): cover %.3f (lowest on the way %.3f), centre %.6f, rate %.4f; gold bought to hold the cover in %d months%n",
                world(g), coverMarch1933, lowest, centreMarch1933, fx.getRate(), toppedUp);
        assertTrue("fixture: the cover is held at a full one (" + HELD_COVER + ") or over at every month's end on the way, by gold bought by name", heldEveryMonth);
        assertTrue("the town is still on Gold in March 1933, with a cover over the law's floor " + ForeignAccounts.COVER_RATIO + " all the way", fx.getRegime() == ON_GOLD && lowest > ForeignAccounts.COVER_RATIO);
        assertTrue("...its event none, and the centre the entry rate: the mint price over the statute's price (the D$ where it was struck)", fx.getGoldEvent() == NO_EVENT && within(centreMarch1933, entryRate, 1e-9));
        assertTrue("saved to the harness's scratch folder", g.saveGame(SLOT, "gd3-march-1933").ok);
        shared = g;

        Run stay = through(g, ForeignAccounts.GoldChoice.STAY, "stayed");
        Run follow = through(g, ForeignAccounts.GoldChoice.FOLLOW, "moved the mint price");
        Run leave = through(g, ForeignAccounts.GoldChoice.LEAVE, "left gold");
        for (Run r : new Run[] { stay, follow }) {
            assertTrue("the event of April 1933 is open that month, and the answer is written in the decision log (" + (r == stay ? "stay" : "follow") + ")", r.leftOpen && r.wordedAnswer);
        }
        assertTrue("leave: the event opens, the answer is written, and the regime goes to Lean with the aim Inflation",
                leave.leftOpen && leave.wordedAnswer && leave.fx.getRegime() == LEAN && leave.g.getDebtManager().getAim() == DebtManager.Aim.INFLATION);
        assertTrue("stay: still on Gold in February 1934 (world month " + world(stay.g) + ", " + stay.onGoldMonths + " months after the date), the rate inside the gold points of its centre every month (the worst "
                + String.format("%.4f%%", 100 * stay.worstOff) + " of " + 100 * ForeignAccounts.GOLD_POINTS + "%)", stay.fx.getRegime() == ON_GOLD && stay.inPoints && world(stay.g) == LAST);
        double dearer = PRICE / GoldPrice.PAR_1934;
        out.printf("   February 1934: the centre %.6f (March 1933's %.6f, times %.6f = the D$ %.1f%% dearer), the rate %.4f%n", stay.centreFeb, centreMarch1933, dearer, 100 * (1 / dearer - 1), stay.rateFeb);
        close("stay: the centre in February 1934 is March 1933's times PAR_1900 / PAR_1934", stay.centreFeb, centreMarch1933 * dearer, 1e-9 * centreMarch1933);
        assertTrue("stay: in February 1934 the PAR_1934 event opens", stay.parOpen);
        assertTrue("follow: still on Gold, its centre at the mint rate every month, the rate inside the points, and no PAR_1934 event (it follows the dollar already)",
                follow.fx.getRegime() == ON_GOLD && follow.centreHeld && follow.inPoints && !follow.parOpen && world(follow.g) == LAST && follow.fx.isMintFollowing());
        close("follow: the centre in February 1934 is March 1933's", follow.centreFeb, centreMarch1933, 1e-9 * centreMarch1933);

        out.println("\n--- 8. the notice ---");
        assertTrue("the notice 'gold:LEFT_1933' is raised the month the event opens (month " + stay.answeredIn + ") and stands while it is open",
                stay.noticeStood && stay.raised == stay.answeredIn);
        assertTrue("...and is resolved the month after it is answered (raised " + stay.raised + ", resolved " + stay.resolved + ")", stay.noticeResolved && stay.resolved == stay.answeredIn + 1);
        assertTrue("...a leaver's too, the month after it left gold", leave.noticeStood && leave.noticeResolved && leave.resolved == leave.answeredIn + 1);
        assertTrue("the notice 'gold:PAR_1934' stands in February 1934 for the city that stayed, and is never raised for the one that followed",
                stay.parNoticeStood && !follow.parNoticeStood && follow.g.getInbox().latest("gold:" + PAR_1934.name()) == null);
        Game lean = reload(g, SLOT);
        quietly(() -> lean.setCurrencyRegime(LEAN));
        play(lean, 1);
        assertTrue("a city not on gold in April 1933 has no event and no notice", lean.getGoldEvent() == NO_EVENT && lean.getInbox().latest("gold:" + LEFT_1933.name()) == null);
    }

    static void theDialInTheTown() {
        out.println("\n--- 9. the dial in the town ---");
        /*
         * FC2, 2026-11-23: THE TOWN'S TOP IS CAUSED QUIET AND ITS BASE CAUSED, NOT READ OFF THE PATH. The section took the town as March 1933 left
         * it, and read from it a base to cover (M0 = reserves + currency) and a month's top that moved none. On FC2's path the town's M0 was
         * 0.00 at March 1933: the foreign crews billed 217, 66 and 53 a month in world months 12, 24 and 36, an import paid in gold at the
         * points, and the gold paid out retires M0 up to the reserves (669 of it by world month 48, 2,617 by March 1933), so the base has stood
         * near nothing since. So keep = MIDWAY x M0 / mint was 0, the fixture sold all the gold, the cover was 0.000 and the D$ came off gold in
         * the first month; the gold's due was 31.66 against reserves of 0.00. On RES3's path the edge owed at the top was 34.18, which is paid in
         * new money at the top (settleTheEdge()) before the dial is struck, so M0 moved under the cover the fixture had read. Neither the base
         * nor the quiet is the town's to give on every path, so both are caused here. A month is played with the rate pinned (pinRate(): the
         * lever for a fixture that measures something else than the currency; a pinned month reprices nothing, so it buys no dollars at the edge
         * and pays out no gold), at the top of which the paper, the edge and the gold's due of the month before are settled; the town is saved
         * and loaded, which drops the pin. Its base is then raised to M0_FLOOR where it is less, by what the central bank prints to the treasury
         * (the treasury repays it in the month, after the dial is struck, as it repays any advance), and the cover is brought to MIDWAY from
         * that base. With it the top reads 0.00 paper, 0.00 edge, a due of 0.00 within reserves of 5,000, and the cover 0.600.
         */
        Game pinned = reload(shared, SLOT);
        pinned.getForeignAccounts().pinRate(pinned.getForeignAccounts().getRate());
        play(pinned, 1);
        assertTrue("saved to the harness's scratch folder", pinned.saveGame(QUIET_SLOT, "gd3-quiet-month").ok);
        Game g = reload(pinned, QUIET_SLOT);
        ForeignAccounts fx = g.getForeignAccounts();
        DebtManager dm = g.getDebtManager();
        double printed = Math.max(0, M0_FLOOR - g.getCentralBank().m0());
        quietly(() -> {
            g.getCentralBank().advanceToTreasury(printed);
            g.setCashForTest(g.getCash() + printed);
        });
        // The cover is brought to MIDWAY by selling gold by name (what the treasury may do): the fixture that gives the spread something to ask.
        double keep = MIDWAY * g.getCentralBank().m0() / fx.getMintPrice();
        double sold = 1 - keep / fx.getHolding(GOLD);
        quietly(() -> g.sellForeignCurrency(sold * fx.getHolding(GOLD) * fx.getMoneyUsd(GOLD) * fx.getRate(), "XAU"));
        fx.forgetDealing();
        quietly(() -> dm.setAutopilot(true));   // the autopilot aiming at the gold is the fixture: with it off the dial asks the player's spread, nothing by default
        double cover = g.getGoldCover();
        assertTrue("fixture: on Gold, the autopilot on and aiming at the gold, the cover " + String.format("%.3f", cover) + " between the floor and the defence's own",
                fx.getRegime() == ON_GOLD && dm.isAutopilot() && dm.getAim() == DebtManager.Aim.GOLD && cover > ForeignAccounts.COVER_RATIO && cover < DebtManager.GOLD_DEFENCE_FROM);
        double gap = fx.currencyGap();
        /*
         * HP1 item 1 (FS10): THE COVER HELD STILL. The dial is struck at the month's top, after its settles (Game.nextMonth: the paper redeemed,
         * the edge's dollars, the gold's due retired), from getGoldCover() there. The harness used to bracket the struck rate between the covers
         * at the month's two ends, and on OX1's town Game's cover (0.5993) fell outside the bracket. The fixture now holds the top still: no paper
         * is redeemed, no edge is owed, and the last reprice's gold due is within the reserves, so the top retires it whole and getGoldCover()
         * read before the month (getGoldBase() already nets the due, CentralBank.m0AfterGoldDue()) is the cover the dial is struck with. The rate
         * is then asserted against it to the rounding, not inside a bracket.
         */
        CentralBank cb = g.getCentralBank();
        out.printf("   held-cover fixture at m%d: cover %.12f, currency gap %.12f%n", g.getMonth(), cover, gap);
        assertTrue(String.format("fixture: the month's top moves no M0 before the dial: no paper redeemed (%.2f), no edge owed (%.2f), the gold's due (%.2f) within the reserves (%.2f)",
                        cb.getRedemptionDue(), fx.getEdgeOwedLocal(), cb.getGoldRedeemDue(), cb.getReserves()),
                cb.getRedemptionDue() == 0 && fx.getEdgeOwedLocal() == 0 && cb.getGoldRedeemDue() <= Math.max(0, cb.getReserves()));
        double struckWith = dm.goldRate(gap, cover);
        play(g, 1);
        double after = g.getGoldCover();
        out.printf("   aiming at the gold: policy rate %.12f, goldRate at the cover the top holds (%.6f) %.12f, at the month's end's (%.6f) %.12f, the tie %.6f%n",
                dm.getPolicyRate(), cover, struckWith, after, dm.goldRate(fx.currencyGap(), after), dm.tieRate());
        close("the month's policy rate is goldRate(currencyGap(), getGoldCover()) as Game struck it, at the cover the month's top holds (read before the month, the gold's due netted)",
                dm.getPolicyRate(), struckWith, 1e-12);
        assertTrue("...above the tie (the spread asks something at this cover) and the dial is tied", dm.getPolicyRate() > dm.tieRate() && dm.isTied());
        quietly(() -> dm.setAim(DebtManager.Aim.INFLATION));
        play(g, 1);
        assertTrue("aiming at inflation the dial is the inflation rule's, untied: isTied() false, and not the gold's", !dm.isTied() && Math.abs(dm.getPolicyRate() - dm.goldRate(fx.currencyGap(), g.getGoldCover())) > 1e-9);
        quietly(() -> { dm.setAim(DebtManager.Aim.GOLD); dm.setAutopilot(false); dm.setPegSpread(.02); });
        play(g, 1);
        close("the autopilot off, the dial is the tie plus the player's spread (not the cover's)", dm.getPolicyRate(), dm.tieRate() + .02, 1e-9);
        quietly(() -> dm.setAutopilot(true));
        // Forced break: the gold sold by name, the cover at nothing, so that any month's sale breaks it by the cover (any month's hazard is the peg's own).
        quietly(() -> g.sellForeignCurrency(fx.getHolding(GOLD) * fx.getMoneyUsd(GOLD) * fx.getRate() * 2, "XAU"));
        fx.forgetDealing();
        int before = g.getDecisions().size();
        int months = 0;
        while (fx.getRegime() == ON_GOLD && months < 36) {
            play(g, 1);
            months++;
        }
        out.printf("   no gold: the D$ came off gold in month %d of the run, by %s, the aim now %s%n", months, fx.getLastBreakCause(), dm.getAim());
        assertTrue("forced break: the regime is Float, the cause the cover or doubt, and the aim Inflation", fx.getRegime() == FLOAT && fx.getBreaks() > 0
                && (fx.getLastBreakCause() == ForeignAccounts.BreakCause.COVER || fx.getLastBreakCause() == ForeignAccounts.BreakCause.DOUBT) && dm.getAim() == DebtManager.Aim.INFLATION);
        assertTrue("...and the decision log gained no line about the aim (the city's fate, not a decision)", !said(g, before, "aim"));
    }

    static void savedMidGold() {
        out.println("\n--- 10. saved mid-gold ---");
        Game live = reload(shared, SLOT);
        play(live, 1);
        ForeignAccounts fx = live.getForeignAccounts();
        assertTrue("fixture: on Gold with the April 1933 event open, the mint price not following", fx.getRegime() == ON_GOLD && fx.getGoldEvent() == LEFT_1933 && !fx.isMintFollowing());
        for (int round = 0; round < 2; round++) {
            assertTrue("saved to the scratch folder", live.saveGame(3, "gd3-mid-gold-" + round).ok);
            Game back = reload(live, 3);
            ForeignAccounts bfx = back.getForeignAccounts();
            assertTrue("round " + round + ": the loaded city keeps the regime, the aim, the mint price, the mint rate, following and the open event (slots 152-155), to the bit",
                    sameBits(CurrencyRegimeCheck.regimeFields(fx), CurrencyRegimeCheck.regimeFields(bfx))
                            && sameBits(new double[] { fx.getMintPrice(), fx.getMintRate(), fx.isMintFollowing() ? 1 : 0, fx.getGoldEvent().ordinal(), fx.getHolding(GOLD) },
                                    new double[] { bfx.getMintPrice(), bfx.getMintRate(), bfx.isMintFollowing() ? 1 : 0, bfx.getGoldEvent().ordinal(), bfx.getHolding(GOLD) })
                            && back.getDebtManager().getAim() == live.getDebtManager().getAim());
            if (round == 1) assertTrue("...and the second round follows the dollar with no event open", bfx.isMintFollowing() && bfx.getGoldEvent() == NO_EVENT);
            int apart = 0, regimeApart = 0;
            double worst = 0;
            for (int m = 1; m <= 12; m++) {
                if (round == 0 && m == 1) {   // both answer the same, in the same month: the second round is saved following
                    quietly(() -> live.answerGoldEvent(ForeignAccounts.GoldChoice.FOLLOW));
                    quietly(() -> back.answerGoldEvent(ForeignAccounts.GoldChoice.FOLLOW));
                }
                play(live, 1);
                play(back, 1);
                double[] a = figures(live), b = figures(back);
                for (int k = 0; k < a.length; k++) worst = Math.max(worst, Math.abs(a[k] - b[k]) / Math.max(1, Math.abs(a[k])));
                if (!sameBits(a, b)) apart++;
                if (fx.getRegime() != bfx.getRegime()) regimeApart++;
            }
            out.printf("   round %d, 12 months on: %d differ to the bit; the largest relative gap %.2e; the regime %s%n", round, apart, worst, fx.getRegime());
            assertTrue("round " + round + ": the next 12 months equal the twin that never saved, the regime the same every month, to the bit", apart == 0 && regimeApart == 0 && worst < 1e-9);
        }
    }

    static double[] figures(Game g) { return CurrencyRegimeCheck.figures(g); }

    static boolean sameBits(double[] a, double[] b) { return CurrencyRegimeCheck.sameBits(a, b); }

    static void play(Game g, int months) { CurrencyRegimeCheck.play(g, months); }

    /* =====================================================================
       11 and 12
       ===================================================================== */

    static void gdTwosTwoFindings() {
        out.println("\n--- 11. GD2's two findings ---");
        int bad = (1990 - Nations.FIRST_YEAR) * 12, good = (1940 - Nations.FIRST_YEAR) * 12;
        GoldPrice broken = new GoldPrice(Nations.Path.RANDOM, 1L, year -> year >= 1980 ? Double.NaN : 1.0);
        boolean threw = false;
        try {
            broken.usdPerOunce(bad);
        } catch (IllegalStateException e) {
            threw = true;
        }
        assertTrue("fixture: a GoldPrice on a US price level that is NaN from 1980 throws on its own at 1990 (the Random rule, from August 1971, walks on it)", threw);
        assertTrue("(a) Game.priceOrNaN() gives NaN there, no throw, and the price where the level is fine (1940)",
                Double.isNaN(Game.priceOrNaN(broken, bad)) && Game.priceOrNaN(broken, good) == broken.usdPerOunce(good) && Game.priceOrNaN(broken, good) > 0
                        && Double.isNaN(Game.priceOrNaN(null, good)) && Double.isNaN(Game.priceOrNaN(broken, -1)));
        WorldMoneys moneys = shared.getWorldMoneys();
        int idx = Game.eightOf(moneys, "XAU");
        assertTrue("(b) Game.eightOf(moneys, \"XAU\") is not the vault's gold (" + GOLD + "): a money anchored to gold lands on none of the eight (" + idx + ")", idx != GOLD);
        Nations nations = shared.getNations();
        double[] weight = new double[nations.count() + 1];
        Arrays.fill(weight, 1);
        double[] shares = Game.tradeSharesByMoney(moneys, nations, 1900, weight);
        double eight = 0;
        for (int k = 0; k < GOLD; k++) eight += shares[k];
        assertTrue("...and tradeSharesByMoney never gives gold a share (" + shares[GOLD] + "), the eight's summing to one (" + eight + ")", shares[GOLD] == 0 && within(eight, 1, 1e-9));
    }

    static void leanIsTheDefault() {
        out.println("\n--- 12. Lean is the default ---");
        Game g = CurrencyRegimeCheck.town("gd3-lean", Founding.defaults());
        ForeignAccounts fx = g.getForeignAccounts();
        assertTrue("a new town: Lean, the aim Inflation, no mint price, no event, not tied",
                fx.getRegime() == LEAN && g.getDebtManager().getAim() == DebtManager.Aim.INFLATION && !(fx.getMintPrice() > 0) && fx.getGoldEvent() == NO_EVENT && !g.getDebtManager().isTied());
        play(g, 24);
        assertTrue("24 months on: no gold in the vault, no gold event, no mint price, nothing dealt in gold, still Lean and untied",
                fx.getRegime() == LEAN && fx.getHolding(GOLD) == 0 && fx.getGoldEvent() == NO_EVENT && !(fx.getMintPrice() > 0) && !g.getDebtManager().isTied()
                        && g.getInbox().latest("gold:" + LEFT_1933.name()) == null);
    }

    /* =====================================================================
       13-14. FB14: THE GOLD'S OWN DEFENCE, AND THE START-ON-GOLD BOX
       ===================================================================== */

    /** A city founded through newGame(), the founding screen's door (UserInterface.foundCity()), in the harness's own scratch folder. */
    static Game founded(String label, Founding f) {
        Game g = new Game(GameFiles.scratch(label));
        quietly(() -> {
            g.run();
            g.newGame(f);
        });
        return g;
    }

    /** The months section 13 plays its town on Gold, looking for the gold's sales. */
    static final int REDEEM_MONTHS = 120;

    /** The reserves section 13 has the bank borrow at the window before its sale by hand (ASH3), D$4k: four of its D$1k sales, so the reserves can pay one whatever its 120 months left of them. */
    static final double RESERVES_BY_HAND = 4;

    static void theGoldsSalesRetireMZero() {
        out.println("\n--- 13. the gold's sales retire M0 (FB14; GD3's review, item 6): the next month's top takes back what the vault paid, the audit says so, the bank keeps nothing ---");
        Game g = founded("fb14-redeem", Founding.defaults().withGold(true));
        ForeignAccounts fx = g.getForeignAccounts();
        CentralBank cb = g.getCentralBank();
        int months = 0, sales = 0, duesRight = 0, payable = 0, taken = 0, said = 0, closed = 0, keptNothing = 0;
        double soldSum = 0;
        while (months < REDEEM_MONTHS && fx.getRegime() == ON_GOLD) {
            double sold = fx.getDefenceLocal(), due = cb.getGoldRedeemDue(), reserves = cb.getReserves();
            if (sold > 0) {
                sales++;
                soldSum += sold;
                if (within(due, sold, 1e-12)) duesRight++;
            }
            quietly(g::toggleNextMonth);
            MoneyAudit.Result r = g.getLastMoneyAudit();
            months++;
            double back = cb.getGoldRedeemed();
            if (due > 0 && reserves >= 2 * due) {
                payable++;
                if (within(back, due, 1e-9)) taken++;
            }
            if (back > 0 && within(r.figure("- centralbank RetiredForGold"), back, 1e-12) && within(r.figure("+ centralbank TakenBackForGold"), back, 1e-12)) said++;
            if (Math.abs(r.residual) <= MoneyAudit.tolerance(r.moved())) closed++;
            if (!CurrencyRegimeCheck.keepsSomething(cb)) keptNothing++;
        }
        out.printf("   %d months on Gold: the gold sold in %d (D$%,.2fk in all), %d of them due back with the reserves to pay; retired since founding D$%,.2fk, spent from equity D$%,.2fk%n",
                months, sales, soldSum, payable, cb.getGoldRedeemedLifetime(), cb.getDefendedLifetime());
        /*
         * ...OR ITS GOLD BROKE ON ITS OWN (ASH3, 2026-11-29). Beside it, the line it replaces:
         *
         *     assertTrue("fixture: the town founded on gold sold gold in at least six of its months, and stayed on Gold for all "
         *             + REDEEM_MONTHS + ", the last reprice's included (" + sales + " of " + months + ", now " + fx.getRegime() + ")",
         *             sales >= 6 && months == REDEEM_MONTHS && fx.getRegime() == ON_GOLD);
         *
         * The sales are what the section reads, and a town that sells its gold month after month can lose it. Main 0.9.221's town
         * sold in 24 months (D$88.6k), ASH3's in 52 (D$741k); ASH3 merged with ASH4 sold in 50 (D$991k) and its gold broke in the
         * 119th month, a sale leaving the cover under the law's 40% (BreakCause.COVER). A country whose gold drains is forced off it: Britain in
         * September 1931. So the town stays on Gold for all REDEEM_MONTHS, or leaves it once, by the gold's own break (the vault
         * short, the cover under the law, or doubt at a thin cover), and never by anything else; the laws below read its months
         * on Gold, as they always have.
         */
        boolean stayed = months == REDEEM_MONTHS && fx.getRegime() == ON_GOLD;
        ForeignAccounts.BreakCause cause = fx.getLastBreakCause();
        boolean brokeOnItsOwn = fx.getRegime() == FLOAT && fx.lastBreakWasGold() && fx.getBreaks() == 1
                && (cause == ForeignAccounts.BreakCause.VAULT || cause == ForeignAccounts.BreakCause.COVER || cause == ForeignAccounts.BreakCause.DOUBT);
        assertTrue("fixture: the town founded on gold sold gold in at least six of its months, and stayed on Gold for all " + REDEEM_MONTHS
                + ", the last reprice's included, or left it once by the gold's own break (" + sales + " of " + months + ", now " + fx.getRegime()
                + (stayed ? "" : ", broken by " + cause.name() + " after " + fx.getBreaks() + " break(s)") + ")",
                sales >= 6 && (stayed || brokeOnItsOwn));
        assertTrue("every sale a reprice made under Gold is due back from the reserves, the month's getDefenceLocal() to the bit's share (" + duesRight + " of " + sales + ")", duesRight == sales);
        assertTrue("...and the next month's top retires it whole wherever the reserves could pay twice over (" + taken + " of " + payable + ")", payable > 0 && taken == payable);
        assertTrue("...the audit says it twice, + centralbank TakenBackForGold and - centralbank RetiredForGold, each the month's retired gold (" + said + " months)", said > 0 && said >= taken);
        assertTrue("...the audit closed every month (" + closed + " of " + months + ")", closed == months);
        assertTrue("...the bank kept nothing every month: equity less the vault plus vaultInNewMoney(), less the remittance due plus the loss carried (" + keptNothing + " of " + months + ")", keptNothing == months);
        double settled = soldSum;   // ...each counted the month after its reprice, once its top had settled it: the last month's sale is still due
        close("every sale settled is booked once: retired for gold since the founding plus the bank's equity spent where the reserves could not pay", cb.getGoldRedeemedLifetime() + cb.getDefendedLifetime(), settled, 1e-9);
        assertTrue("...and most of it was retired, M0 the smaller by it, where GD3 booked all of it as the bank's equity spent (dollarsSold()) and retired none ("
                + String.format("D$%,.2fk of D$%,.2fk", cb.getGoldRedeemedLifetime(), settled) + ")", cb.getGoldRedeemedLifetime() > settled / 2);

        // By hand, as the reprice books it: a sale the reserves can pay lowers M0 by itself and leaves the equity's line alone. The last month's sale is settled first, as its top would.
        cb.settleGoldRedeemed();
        /*
         * ...AND THE RESERVES CAUSED (ASH3, 2026-11-29). The sale by hand needs reserves to pay it, and this read what the 120 months
         * left: D$442k on main's path, where the town sold gold in 24 months (D$88.6k), and none on ASH3's, where it sold in 52
         * (D$741k) and the last sales spent the reserves and then the bank's equity. A town on gold can run its reserves down; the
         * sale by hand is about where one the reserves CAN pay goes. So the bank borrows RESERVES_BY_HAND at the window first
         * (advanceToBank(), money made against its collateral), and M0, the equity spent and the vault's new money are read after it.
         */
        double lent = cb.advanceToBank(RESERVES_BY_HAND);
        double m0 = cb.m0(), spent = cb.getDefendedLifetime(), newMoney = cb.vaultInNewMoney(), x = Math.min(cb.getReserves() / 4, 1);
        assertTrue("fixture: the bank borrowed reserves at the window, so the reserves have a sale to pay (D$" + String.format("%,.3fk lent, D$%,.3fk held", lent, cb.getReserves()) + ")", lent > 0 && x > 0);
        cb.goldPaidOut(x);
        same("a sale of gold is due back, and M0 has not moved before the next month's top", cb.m0(), m0);
        double retired = cb.settleGoldRedeemed();
        close("at the top it is retired: M0 is lower by the sale (GD3 left it where it was)", cb.m0(), m0 - x, 1e-12);
        close("...the retirement is the sale", retired, x, 1e-12);
        same("...nothing of it is the bank's equity spent", cb.getDefendedLifetime(), spent);
        close("...and the vault's new money is less by it", cb.vaultInNewMoney(), newMoney - x, 1e-12);
        // ...and one past the reserves retires them all, the rest spent as a defence is (dollarsSold()).
        double all = cb.getReserves(), past = all + 2.5;
        spent = cb.getDefendedLifetime();
        cb.goldPaidOut(past);
        double paid = cb.settleGoldRedeemed();
        close("a sale past the reserves retires them all", paid, all, 1e-12);
        assertTrue("...leaving none (" + cb.getReserves() + ")", Math.abs(cb.getReserves()) <= 1e-9 * Math.max(1, all));
        close("...and the rest is the bank's equity spent, as any defence is", cb.getDefendedLifetime() - spent, past - all, 1e-12);
        same("...nothing left due", cb.getGoldRedeemDue(), 0.0);
    }

    /** A custom founding whose vault is the treasury's worth: deeper than the law's 40%, so the box keeps the rest in dollars. */
    static final double DEEP_VAULT_USD = Game.FOUNDING_CASH;

    static void theStartOnGoldBox() {
        out.println("\n--- 14. the start-on-gold box (FB14; GD3-F): the founding puts the law's cover of the treasury into gold, never more than the vault, and founds on Gold ---");
        for (Founding.Preset p : new Founding.Preset[] { Founding.Preset.STANDARD, Founding.Preset.LEAN, Founding.Preset.WEALTHY }) {
            Founding f = Founding.named(Founding.DEFAULT_CITY_NAME, p, WorldEconomy.DEFAULT_MEAN_INFLATION).withGold(true);
            Game g = founded("fb14-box-" + p.name().toLowerCase(), f);
            ForeignAccounts fx = g.getForeignAccounts();
            double gold = fx.getHoldingUsd(GOLD), dollars = fx.getHolding(0);
            out.printf("   %-8s founded: US$%,.1fk in gold, US$%,.1fk in dollars, of a vault of US$%,.1fk; %s, the aim %s, the mint D$%.4f an ounce%n",
                    p, gold, dollars, f.getReserveUsd(), fx.getRegime(), g.getDebtManager().getAim(), fx.getMintPrice());
            close(p + ": Founding.goldUsd() at the opening rate is the whole vault (its 40% of the treasury is the vault or more)", f.goldUsd(ForeignAccounts.OPENING_RATE), f.getReserveUsd(), 0);
            // ...and the figures the box's line reads (REV-FB14): a whole vault short of the law's share of the treasury says what it covers, not 40%.
            double share = Founding.goldShareOfTreasury(f.getCash(), f.getReserveUsd(), ForeignAccounts.OPENING_RATE);
            boolean law = Founding.goldCoversTheLaw(f.getCash(), f.getReserveUsd(), ForeignAccounts.OPENING_RATE);
            close("...nothing stays in dollars (dollarsUsd(), the screen's \"the other\")", f.dollarsUsd(ForeignAccounts.OPENING_RATE) + Founding.dollarsUsd(f.getCash(), f.getReserveUsd(), ForeignAccounts.OPENING_RATE), 0, 0);
            close("...the gold's share of the treasury is the vault's at the opening rate, never over the law's (" + String.format("%.4f", share) + ")",
                    share, Math.min(ForeignAccounts.COVER_RATIO, f.getReserveUsd() * ForeignAccounts.OPENING_RATE / f.getCash()), 1e-12);
            assertTrue("...and the line says the law's 40% only where the vault holds it: Lean and Wealthy do, Standard's whole vault is short (" + law + ")",
                    law == (p != Founding.Preset.STANDARD));
            close("...the city founds with the whole vault in gold", gold, f.getReserveUsd(), 1e-12);
            assertTrue("...and none in dollars (" + dollars + ")", dollars == 0);
            assertTrue("...on Gold, Defend the gold the aim, the mint the day's rate times gold's price, and nothing in the player's log",
                    fx.getRegime() == ON_GOLD && g.getDebtManager().getAim() == DebtManager.Aim.GOLD
                            && within(fx.getMintPrice(), fx.getRate() * fx.getMoneyUsd(GOLD), 1e-12) && g.getDecisions().size() == 0);
            play(g, 1);
            assertTrue("...a month on it holds the cover: still on Gold, the cover " + String.format("%.1f", g.getGoldCover()) + " over the law's " + ForeignAccounts.COVER_RATIO,
                    fx.getRegime() == ON_GOLD && g.getGoldCover() > ForeignAccounts.COVER_RATIO && fx.getHolding(GOLD) > 0);
        }

        Founding deep = Founding.custom(Founding.DEFAULT_CITY_NAME, Game.FOUNDING_CASH, DEEP_VAULT_USD, WorldEconomy.DEFAULT_MEAN_INFLATION).withGold(true);
        assertTrue("fixture: the custom founding is one the screen lets through (" + deep.problem() + ")", deep.problem() == null);
        Game d = founded("fb14-box-deep", deep);
        ForeignAccounts dfx = d.getForeignAccounts();
        double want = ForeignAccounts.COVER_RATIO * Game.FOUNDING_CASH / ForeignAccounts.OPENING_RATE;
        out.printf("   a custom vault of US$%,.1fk on a treasury of D$%,.1fk: US$%,.1fk in gold, US$%,.1fk in dollars%n", DEEP_VAULT_USD, Game.FOUNDING_CASH, dfx.getHoldingUsd(GOLD), dfx.getHolding(0));
        close("a custom vault deeper than 40% of the treasury: the gold is 40% of the treasury at the opening rate", dfx.getHoldingUsd(GOLD), want, 1e-12);
        close("...the rest stays in dollars", dfx.getHolding(0), DEEP_VAULT_USD - want, 1e-12);
        close("...the dollars the box's line quotes (Founding.dollarsUsd()) are those", deep.dollarsUsd(ForeignAccounts.OPENING_RATE), DEEP_VAULT_USD - want, 1e-12);
        assertTrue("...and its gold is the law's 40% of the treasury", Founding.goldCoversTheLaw(deep.getCash(), DEEP_VAULT_USD, ForeignAccounts.OPENING_RATE));
        close("...the vault's worth is the founding's", dfx.getReservesUsd(), DEEP_VAULT_USD, 1e-12);
        assertTrue("...and it is on Gold", dfx.getRegime() == ON_GOLD);

        Game off = founded("fb14-box-off", Founding.defaults());
        ForeignAccounts ofx = off.getForeignAccounts();
        assertTrue("the box off: no gold, the vault in dollars, Lean, the aim Inflation", ofx.getHolding(GOLD) == 0 && ofx.getRegime() == LEAN
                && off.getDebtManager().getAim() == DebtManager.Aim.INFLATION && Founding.defaults().goldUsd(ForeignAccounts.OPENING_RATE) == 0);
        play(off, 1);
        assertTrue("...and none a month on", ofx.getHolding(GOLD) == 0 && ofx.getRegime() == LEAN);

        // The other door: a new Game handed the founding, its run() the first month's.
        Game door = new Game(GameFiles.scratch("fb14-box-door"), Founding.defaults().withGold(true));
        quietly(door::run);
        assertTrue("a new Game handed the box founds on gold too, its run() the door (the whole vault in gold, on Gold)",
                door.getForeignAccounts().getRegime() == ON_GOLD && within(door.getForeignAccounts().getHoldingUsd(GOLD), Game.FOUNDING_RESERVE_USD, 1e-12));

        // 1900: Canada's peg at par, left for the box's Gold.
        Game old = founded("fb14-box-1900", Founding.defaults().withUnfitted(true).withGold(true));
        ForeignAccounts ofx1900 = old.getForeignAccounts();
        assertTrue("founded the 1900 way with the box: on Gold, not on Canada's peg at par (isCanadaGold() false), the whole vault in gold",
                ofx1900.getRegime() == ON_GOLD && !ofx1900.isCanadaGold() && within(ofx1900.getHoldingUsd(GOLD), Game.FOUNDING_RESERVE_USD, 1e-12));
        Game peg1900 = founded("fb14-nobox-1900", Founding.defaults().withUnfitted(true));
        assertTrue("...where without it the 1900 city is on Canada's peg (OP1), with no gold", peg1900.getForeignAccounts().isCanadaGold() && peg1900.getForeignAccounts().getHolding(GOLD) == 0);

        Founding insane = Founding.named(Founding.DEFAULT_CITY_NAME, Founding.Preset.INSANE, WorldEconomy.DEFAULT_MEAN_INFLATION).withGold(true);
        Game bare = founded("fb14-box-insane", insane);
        assertTrue("Insane, with no vault, has no gold to found on: the box founds it on dollars (Lean, no gold)",
                insane.goldUsd(ForeignAccounts.OPENING_RATE) == 0 && bare.getForeignAccounts().getRegime() == LEAN && bare.getForeignAccounts().getHolding(GOLD) == 0);
    }

    /* =====================================================================
       15
       ===================================================================== */

    static void theDatesPassItBy() {
        out.println("\n--- 15. the dates pass it by (FB14; REV-FB14): a 1900 box city stays on its own Gold through August 1914 and July 1926 ---");
        Game g = founded("fb14-box-1900-dates", Founding.defaults().withUnfitted(true).withGold(true));
        ForeignAccounts fx = g.getForeignAccounts();
        CentralBank cb = g.getCentralBank();
        int months = 0, onGold = 0, canada = 0, baseRight = 0, owedMonths = 0, owedPriced = 0, owedClosed = 0;
        boolean atSuspension = false, atReturn = false;
        double lowestCover = Double.POSITIVE_INFINITY, mostOwed = 0;
        while (g.getMonth() < PolicyDates.GOLD_RETURN && fx.getRegime() == ON_GOLD) {
            double owed = cb.getWindowDeferred(), held = cb.getAdvancesToBank();
            quietly(g::toggleNextMonth);
            months++;
            // RES3 (REV-RES3b's P1): a month after a settle the reserves could not take, the advance still owed is charged with
            // the window's tranche on the bank's book, each dollar the window holds once (REV-RES3b's fourth look): past the tranche,
            // the deferred balance no more than the window holds above it. The central bank books the same interest; the audit and M0 hold.
            Bank bank = g.getBank();
            if (owed > 0 && bank.fundingRate() > 0) {
                owedMonths++;
                mostOwed = Math.max(mostOwed, owed);
                double rate = g.getDebtManager().getPolicyRate() + bank.rules().get(BankRules.Dial.WINDOW_SPREAD);
                // Window income is the actual window bill, not the combined H/F bill or its weighted rate.
                if (Math.abs(bank.getWindowFundingCost() - held * rate / 12) <= MoneyAudit.CENT
                        && bank.getWindowOwedCost() >= 0
                        && bank.getWindowOwedCost() <= Math.min(owed, held) * rate / 12 + MoneyAudit.CENT
                        && cb.getWindowInterest() == bank.getWindowFundingCost()) owedPriced++;
                MoneyAudit.Result r = g.getLastMoneyAudit();
                if (Math.abs(r.residual) <= MoneyAudit.tolerance(r.moved()) && cb.m0() >= 0) owedClosed++;
            }
            if (fx.getRegime() == ON_GOLD) onGold++;
            if (fx.isCanadaGold()) canada++;
            double base = cb.m0() - Math.min(Math.max(0, cb.getGoldRedeemDue()), Math.max(0, cb.getReserves()));
            if (within(g.getGoldBase(), base, 1e-12) && within(g.getGoldCover(), fx.goldCover(base), 1e-12)) baseRight++;
            lowestCover = Math.min(lowestCover, g.getGoldCover());
            if (g.getMonth() == PolicyDates.GOLD_SUSPENDED) atSuspension = fx.getRegime() == ON_GOLD;
            if (g.getMonth() == PolicyDates.GOLD_RETURN) atReturn = fx.getRegime() == ON_GOLD;
        }
        out.printf("   %d months from the founding to %d (July 1926 is %d): on Gold in %d, on Canada's peg in %d, the lowest cover %.3f, now %s (%s)%n", months, g.getMonth(),
                PolicyDates.GOLD_RETURN, onGold, canada, lowestCover, fx.getRegime(), fx.getLastBreakCause());
        assertTrue("fixture: the city reached July 1926 on Gold, every month of the " + months + " (" + onGold + ")", g.getMonth() == PolicyDates.GOLD_RETURN && onGold == months);
        assertTrue("August 1914, Canada's suspension, does not float it: on Gold that month", atSuspension);
        assertTrue("...and July 1926, Canada's return, does not peg it: on Gold that month, and on Canada's peg in none (" + canada + ")", atReturn && canada == 0);
        assertTrue("...and every month the cover it shows is over M0 after the last sale's retirement (Game.getGoldBase()), the one the next reprice reads (" + baseRight + " of " + months + ")",
                baseRight == months);
        int calendarOwed = owedMonths;
        int[] played = playedWindowArrears(g);
        owedMonths += played[0]; owedPriced += played[1]; owedClosed += played[2];
        out.printf("   deferred/charged played months: calendar %d (at most D$%,.2fk), controlled continuation %d%n", calendarOwed, mostOwed, played[0]);
        assertTrue("fixture: a settle the reserves could not take leaves principal owed into a genuinely charged played month (" + owedMonths + ")", owedMonths > 0);
        assertTrue("every such calendar month accrues each actual window dollar once, with the past-due subset bounded and the central bank booking the window bill (" + owedPriced + " of " + owedMonths + ")", owedPriced == owedMonths);
        assertTrue("...and the audit closed, M0 at or above nothing (" + owedClosed + " of " + owedMonths + ")", owedClosed == owedMonths);
        windowStillOwedAfterGold();
    }

    /** Continue the already played city after the fixed calendar proof; actual paper, vault, reserve and month operations cause arrears. */
    static int[] playedWindowArrears(Game g) {
        out.println("\n--- 15a. a played window bill remains owed, through the full MoneyAudit ---");
        Bank bank = g.getBank(); CentralBank cb = g.getCentralBank(); ForeignAccounts fx = g.getForeignAccounts();
        assertTrue("fixture: the calendar city has a standing bank before the controlled continuation", bank.getBranches() > 0 && !bank.isInsolvent());
        double desired = Math.max(Math.max(1, cb.m0() * .01),
                24 * cb.getRemittanceDue() / BankRules.Dial.WINDOW_SPREAD.max);
        double stableGap = bank.requiredStableFunding() - bank.coreStableFunding() - bank.wholesaleFunding();
        double bankPurchase = bank.cashReserves() + bank.depositsGathered()
                + Math.max(0, bank.sheet(Bank.Sheet.DESK)) + Math.max(0, stableGap) + desired;
        double ask = bankPurchase / (1 - HouseholdBalance.MAX_HOUSEHOLD_PAPER_SHARE)
                / (1 - Bank.GOVERNMENT_STABLE_SHARE);
        double cashBefore = g.getCash();
        quietly(() -> g.handleTBillLogic(ask, 3, 100 * PriceLevel.FACTOR));
        double raised = Math.max(0, g.getCash() - cashBefore);
        assertTrue("fixture: the native bill issue actually raised cash before its normal settlement", raised > 0);
        quietly(() -> g.buyForeignCurrency(raised * .9, "XAU"));
        play(g, 1); // Native issue settlement establishes the actual carried window/foreign stocks.
        double held = cb.getAdvancesToBank(), reserves = cb.getReserves();
        if (fx.sellableReserves("XAU") < reserves) {
            double goldNeeded = reserves - fx.sellableReserves("XAU") + MoneyAudit.CENT;
            quietly(() -> g.buyForeignCurrency(goldNeeded, "XAU"));
        }
        assertTrue("fixture: native paper settlement created a solvent collateral-backed window claim",
                held > 0 && !bank.isInsolvent() && held <= bank.windowCreditLimit() + MoneyAudit.CENT);
        assertTrue("fixture: real gold in the vault can pay the reserve redemption", reserves > 0 && fx.sellableReserves("XAU") >= reserves);
        double goldBefore = fx.getHolding(ForeignAccounts.GOLD);
        double rate = fx.getRate(), goldUsd = fx.getMoneyUsd(ForeignAccounts.GOLD);
        double sold = fx.sellReserves(reserves, "XAU");
        cb.goldPaidOut(sold);
        cb.settleGoldRedeemed();
        close("the reserve retirement has its actual gold-vault leg", goldBefore - fx.getHolding(ForeignAccounts.GOLD), sold / rate / goldUsd, 1e-9);
        close("the matched gold redemption actually emptied reserves", cb.getReserves(), 0, MoneyAudit.CENT);
        bank.rules().set(BankRules.Dial.WINDOW_LIMIT, 0);
        bank.rules().set(BankRules.Dial.WINDOW_SPREAD, BankRules.Dial.WINDOW_SPREAD.max);
        cb.settleWindow(bank.windowFunding());
        close("the zero-reserve settle leaves the actual principal deferred", cb.getWindowDeferred(), held, MoneyAudit.CENT);
        int[] counts = new int[4];
        int audits = 0;
        for (int month = 0; month < 2; month++) {
            double openingHeld = cb.getAdvancesToBank(), openingDeferred = cb.getWindowDeferred();
            double openingDue = cb.getWindowInterestDue(), openingForeign = bank.getForeignWholesale(), base = cb.m0();
            double openingForeignRate = bank.getForeignFundingRate();   // BFW1: the rate the stock is locked at as the month opens
            quietly(g::toggleNextMonth);
            double windowRate = Math.max(0, g.getDebtManager().getPolicyRate()) + bank.rules().get(BankRules.Dial.WINDOW_SPREAD);
            double expected = openingHeld * windowRate / 12
                    + openingDue * (windowRate + CentralBank.WINDOW_ARREARS_PENALTY) / 12;
            double invoice = cb.getWindowInterest(), collected = cb.getWindowInterestCollected();
            boolean charged = openingDeferred > 0 && invoice > 0;
            if (charged) counts[0]++;
            if (charged && Math.abs(invoice - expected) <= MoneyAudit.CENT && invoice == bank.getWindowFundingCost()) counts[1]++;
            MoneyAudit.Result audit = g.getLastMoneyAudit();
            boolean closed = Math.abs(audit.residual) <= MoneyAudit.CENT && Math.abs(audit.residual) <= MoneyAudit.tolerance(audit.moved()) && cb.m0() >= 0;
            if (closed) audits++;
            if (charged && closed) counts[2]++;
            if (cb.getWindowInterestDue() > 0) counts[3]++;
            out.printf("   played m%d: H %.12g, deferred %.12g, opening due %.12g, invoice %.12g, collected %.12g, closing due %.12g, audit %+.12g%n",
                    g.getMonth(), openingHeld, openingDeferred, openingDue, invoice, collected, cb.getWindowInterestDue(), audit.residual);
            assertTrue("the played invoice uses actual carried stocks and is booked on both banks once", Math.abs(invoice - expected) <= MoneyAudit.CENT && invoice == bank.getWindowFundingCost());
            close("the foreign bill uses its own actual carried stock at its locked rate", bank.getForeignFundingCost(), openingForeign * openingForeignRate / 12, 1e-9);
            close("the receivable changes by the actual invoice less collection", cb.getWindowInterestDue() - openingDue, invoice - collected, MoneyAudit.CENT);
            close("both banks report the same unpaid claim", bank.getWindowInterestDue(), cb.getWindowInterestDue(), 0);
            if (cb.getWindowInterestDue() > 0) assertTrue("positive played arrears are visible and the bank's displayed liabilities foot", BankRulesCheck.dueLiabilityRowsFoot(bank));
            assertTrue("a zero window limit issues no unsupported new principal", cb.getAdvancedToBank() == 0);
            close("the old principal is paid only by its recorded repayment", cb.getAdvancesToBank(), openingHeld - cb.getRepaidByBank(), MoneyAudit.CENT);
            close("the played base changes by issued less retired money", cb.m0() - base, cb.getIssued() - cb.getRetired(), MoneyAudit.CENT);
            if (month == 1) assertTrue("a second played month actually charges the opening unpaid receivable", openingDue > 0 && expected > openingHeld * windowRate / 12);
        }
        assertTrue("fixture: the controlled continuation has positive played deferred/charged months", counts[0] > 0);
        assertTrue("fixture: a full played MoneyAudit actually sees an unpaid window bill", counts[3] > 0);
        assertTrue("both played months close the money audit to the cent", audits == 2);
        return counts;
    }

    /** Cause the RES3 condition by native gold retirement, without changing the calendar town or relying on an incidental default funding path. */
    static void windowStillOwedAfterGold() {
        out.println("\n--- 15b. gold retirement leaves collateral-backed window principal owed, priced once on both books ---");
        Bank bank = new Bank();
        double loans = 200 / Math.min(1 - Bank.BUSINESS_COLLATERAL_HAIRCUT, 1 - Bank.LOAN_STABLE_SHARE);
        bank.refresh(1, 0, 0, loans, 0, 0);
        CentralBank cb = new CentralBank();
        cb.setWindowCapacity(bank::windowCreditLimit);
        bank.setSettledWindow(cb::getAdvancesToBank);
        bank.setWindowInterestDue(cb::getWindowInterestDue);
        bank.setCash(-100);
        same("fixture: native collateral/stable funding permits the actual 100 window request", bank.windowFunding(), 100);
        assertTrue("fixture: the issued principal is within native haircut collateral", bank.windowCreditLimit() >= 100);
        cb.settleWindow(bank.windowFunding());
        same("the earlier window draw actually issued 100 reserves", cb.getReserves(), 100);
        cb.goldPaidOut(80);
        same("the gold's payment is due before the next top, without a premature retirement", cb.getGoldRedeemDue(), 80);
        same("the next top retires the gold payment", cb.settleGoldRedeemed(), 80);
        bank.setCash(0); // Its lending returned; the reserves already spent on gold cannot repay it again.
        cb.settleWindow(bank.windowFunding());
        same("fixture: only 20 reserves repay, leaving 80 actual principal", cb.getAdvancesToBank(), 80);
        same("fixture: the full 80 remains deferred, never forgiven", cb.getWindowDeferred(), 80);
        same("fixture: no reserve remains to pay it a second time", cb.getReserves(), 0);
        bank.setCash(-30);
        same("fixture: the next native active window request is only 30", bank.windowFunding(), 30);
        bank.startMonth(); cb.startMonth();
        double policy = .10, rate = policy + bank.rules().get(BankRules.Dial.WINDOW_SPREAD);
        double held = cb.getAdvancesToBank(), deferred = cb.getWindowDeferred();
        double pool = bank.getCash() + held + bank.getForeignWholesale(), base = cb.m0();
        bank.fundToCover(policy, deferred, held);
        // BWP1: the 50 past the active 30 is past due, and OC10 4.2 adds its increment once, on that principal alone.
        close("the accrued window bill prices all 80 actual held dollars once, and the 50 past due their increment",
                bank.getWindowFundingCost(), held * rate / 12 + (held - 30) * CentralBank.WINDOW_ARREARS_PENALTY / 12, 1e-12);
        close("the increment is the past-due principal's alone", bank.getWindowPastDueCost(), (held - 30) * CentralBank.WINDOW_ARREARS_PENALTY / 12, 1e-12);
        close("the old balance past the active 30 is a subset, not a second bill", bank.getWindowOwedCost(), (held - 30) * rate / 12, 1e-12);
        same("no foreign stock invents an extra expense in this pure-window case", bank.getForeignFundingCost(), 0);
        cb.payInterestOnReserves(bank.getPlacementIncome());
        double collected = cb.chargeWindow(bank.getWindowFundingCost());
        bank.payWindowInterest(collected);
        same("the central bank accrues the same complete window invoice", cb.getWindowInterest(), bank.getWindowFundingCost());
        assertTrue("spare native collateral actually refinances and collects the bill", collected > 0 && collected == cb.getWindowInterest());
        same("collection is cash retired, not an uncollected invoice", cb.getWindowInterestCollected(), collected);
        same("the secured refinance leaves no unpaid interest", cb.getWindowInterestDue(), 0);
        double invoice = cb.getWindowInterest();
        cb.settleWindow(bank.windowFunding());
        bank.settleForeignFunding(cb.getAdvancesToBank());
        bank.closeMonth();
        cb.settleWindow(bank.windowFunding());
        bank.settleForeignFunding(cb.getAdvancesToBank());
        same("neither principal settle sends a second invoice", cb.getWindowInterest(), invoice);
        assertTrue("the unreturned principal still stands behind the deferred claim", cb.getAdvancesToBank() >= held && cb.getWindowDeferred() > 0);
        assertTrue("no new principal exceeded the bank's haircut collateral", cb.getAdvancesToBank() <= bank.windowCreditLimit());
        assertTrue("reserve-capped repayment and collection leave M0 nonnegative", cb.m0() >= 0);
        assertTrue("the commercial pool closes to the cent over both native settles and the single collection",
                Math.abs(bank.getCash() + cb.getAdvancesToBank() + bank.getForeignWholesale() - pool
                        - (cb.getAdvancedToBank() - cb.getRepaidByBank() - collected
                        + bank.getPlacementIncome() - bank.depositInterest()
                        + bank.getForeignWholesaleIn() - bank.getForeignWholesaleOut() - bank.getForeignFundingCost())) <= MoneyAudit.CENT);
        assertTrue("M0 closes to the cent on native issued less retired, without a negative reserve",
                Math.abs(cb.m0() - base - (cb.getIssued() - cb.getRetired())) <= MoneyAudit.CENT);
    }

    /* =====================================================================
       16. GM1: NO MORE THAN IT MADE - the treasury's payments to a central
       bank whose money the gold has taken home
       ===================================================================== */

    /** The overdraft the fixtures' bank made for the treasury, and the paper it bought in new money, D$k each: M0 twice this before the gold. */
    static final double MADE = 100;

    /** What the gold's sales took home of it before the payment, D$k (settleGoldRedeemed(), FB14): nine tenths, the reserves left a tenth. */
    static final double GOLD_TOOK = 1.8 * MADE;

    /**
     * A bank that made MADE for the treasury's overdraft and MADE more for the city's paper, through its own calls as the month makes them,
     * and, unless deep, whose gold's sales then retired GOLD_TOOK of it (goldPaidOut() at the reprice, settleGoldRedeemed() at the next top):
     * its reserves a tenth of what it made, under every payment below. Deep, they are all of it, over every payment.
     */
    static CentralBank madeAndRetired(boolean deep) {
        CentralBank cb = new CentralBank();
        cb.advanceToTreasury(MADE);
        cb.buyPaper(MADE, MADE);
        if (!deep) {
            cb.goldPaidOut(GOLD_TOOK);
            cb.settleGoldRedeemed();
        }
        cb.startMonth();
        return cb;
    }

    /** One of the treasury's payments to the bank, as the month books it, returning what the bank took in money. */
    interface TreasuryPayment { double pay(CentralBank cb, double x); }

    static void noMoreThanItMade() {
        out.println("\n--- 16. GM1: a central bank takes back no more than it made: a treasury payment past the reserves the gold left is lent back on the overdraft, and its repayment stops at them ---");
        same("fixture: the gold's sales left the bank a tenth of what it made", madeAndRetired(false).getReserves(), 2 * MADE - GOLD_TOOK);
        // Each payment is larger than the reserves the gold left (2 * MADE - GOLD_TOOK) and no larger than what the deep bank holds.
        pastTheReserves("its overdraft repaid (repayFromTreasury)", MADE, false, (cb, x) -> cb.repayFromTreasury(x));
        pastTheReserves("the interest on its overdraft (chargeAdvances)", .3 * MADE, true, (cb, x) -> cb.chargeAdvances(x));
        pastTheReserves("a coupon on the paper the bank holds (takeCoupon)", .3 * MADE, true, (cb, x) -> cb.takeCoupon(x));
        pastTheReserves("the paper's principal at maturity (takePrincipal)", MADE, true, (cb, x) -> cb.takePrincipal(x));
        pastTheReserves("a buyback of the paper it holds, settled at the top (settleRedemptions)", MADE, true, (cb, x) -> {
            cb.paperBoughtBack(x, x);
            return cb.settleRedemptions();
        });
        toTheBit();
        theCutSumsItsPieces();
        theRoomInTheMonthsOrder();
        CentralBank none = madeAndRetired(false);
        same("an open-market sale may fetch the reserves and no more (saleRoom(); Game.holdingsPlan() sizes it, CentralBankCheck 15b)", none.saleRoom(), none.getReserves());
        none.repayFromTreasury(MADE);
        same("...and nothing once the reserves are gone", none.saleRoom(), 0);
    }

    /** REV-GM1's case: reserves of 0.09 under a payment of 0.45, which issuing the lent 0.36 and retiring the 0.45 took to -2^-54. */
    static final double FEW = 0.09, ASKED = 0.45;

    /** Each payment past the reserves leaves M0 at nothing to the bit, not a rounding under it, which the cover would read as covered. */
    static void toTheBit() {
        String[] names = { "the overdraft's interest", "a coupon", "principal", "a buyback" };
        TreasuryPayment[] payments = { (cb, x) -> cb.chargeAdvances(x), (cb, x) -> cb.takeCoupon(x), (cb, x) -> cb.takePrincipal(x),
                (cb, x) -> {
                    cb.paperBoughtBack(x, x);
                    return cb.settleRedemptions();
                } };
        for (int i = 0; i < payments.length; i++) {
            CentralBank cb = new CentralBank();
            cb.advanceToTreasury(FEW);
            cb.startMonth();
            double paid = payments[i].pay(cb, ASKED);
            same("   " + names[i] + " of 0.45 on reserves of 0.09 (REV-GM1): the bank took the 0.09", paid, FEW);
            same("   ...and M0 is nothing to the bit", cb.m0(), 0);
        }
    }

    /**
     * REV-GM1 delta 2's first case: reserves of 1, gold of 0.7 and a buyback of 0.3 due at the top of the month. The month settles the
     * buyback first (Game, settleRedemptions() before settleGoldRedeemed()), which leaves exactly nothing; the gold taken off first quoted
     * 2^-54. The quote is the room the settlement leaves, to the bit.
     */
    static void theRoomInTheMonthsOrder() {
        CentralBank cb = new CentralBank();
        cb.advanceToTreasury(1);
        cb.startMonth();
        cb.paperBoughtBack(.3, .3);
        cb.goldPaidOut(.7);
        double quoted = cb.saleRoom();
        cb.settleRedemptions();
        cb.settleGoldRedeemed();
        same("reserves of 1 with 0.3 of buyback and 0.7 of gold due: the room quoted is what the top of the month leaves, to the bit (REV-GM1 delta 2)",
                quoted, cb.getReserves());
        same("...which is nothing", quoted, 0);
    }

    /** REV-GM1's case for the sale's cut: par faces 0.75 and 1.25 cut to a room of 1, whose total scaled apart came out a ULP over its pieces. */
    static void theCutSumsItsPieces() {
        double[] faces = { .75, 1.25 }, prices = { .75, 1.25 };
        double[] cut = Game.cutSaleToRoom(1, faces[0] + faces[1], faces, prices, new int[] { 120, 120 });
        same("a sale cut to the reserves books the face its pieces move, to the bit (par 0.75 and 1.25 to a room of 1, REV-GM1)",
                cut[0], faces[0] + faces[1]);
        same("...and the price they fetch", cut[1], prices[0] + prices[1]);
        assertTrue("...which is within the room", cut[1] <= 1);
    }

    /**
     * One treasury payment of x, on a bank whose reserves the gold took down under it and on a deep one: the treasury pays x on its line and
     * is handed back what the bank lent it (Game.centralBankLentBack()), or, repaying, pays what the bank took. lends: whether the part past
     * the reserves is lent back on the overdraft (a payment) or stays owed on it (the overdraft's own repayment).
     */
    static void pastTheReserves(String what, double x, boolean lends, TreasuryPayment payment) {
        for (boolean deep : new boolean[] { false, true }) {
            CentralBank cb = madeAndRetired(deep);
            double m0 = cb.m0(), reserves = cb.getReserves(), overdraft = cb.getAdvancesToTreasury();
            double paid = payment.pay(cb, x);
            double treasury = lends ? -x + (x - paid) : -paid;
            double declared = cb.getAdvancedToTreasury() - cb.getRepaidByTreasury() - cb.getAdvancesInterest() - cb.getPaperCoupons()
                    - cb.getPaperRedeemed() - cb.getBoughtBack();
            String side = deep ? "   ...with reserves over it: " : "   " + what + ": ";
            if (!deep) {
                assertTrue(side + "M0 is not under nothing (" + String.format("%.2f", cb.m0()) + ")", cb.m0() >= 0);
                same(side + "the bank took back in money what it had made, the reserves, and no more", paid, reserves);
                same(side + "...so M0 falls by them, to nothing", cb.m0(), 0);
                close(side + (lends ? "the rest is lent back on the treasury's overdraft" : "the rest is still owed on the overdraft"),
                        cb.getAdvancesToTreasury(), lends ? overdraft + x - reserves : overdraft - reserves, 1e-12);
            } else {
                same(side + "the payment is taken whole in money", paid, x);
                close(side + (lends ? "nothing is lent back" : "the overdraft is down by all of it"),
                        cb.getAdvancesToTreasury(), lends ? overdraft : overdraft - x, 1e-12);
            }
            assertTrue(side + "M0 moved by exactly the money made less the money retired",
                    Math.abs((cb.m0() - m0) - (cb.getIssued() - cb.getRetired())) <= MoneyAudit.CENT / 2);
            // The bank's own word, what it says it took and lent, against its lines; the treasury's cash and journal themselves are
            // CentralBankCheck 15b's, on a city (REV-GM1).
            assertTrue(side + "what the bank took in money and lent back sums to its lines to the treasury",
                    Math.abs(treasury - declared) <= MoneyAudit.CENT / 2);
            cb.closeMonth();
            assertTrue(side + "the bank kept nothing: equity less the vault, plus its new money in the vault, is the remittance due",
                    Math.abs(CurrencyRegimeCheck.kept(cb)) <= MoneyAudit.CENT);
        }
    }
}
