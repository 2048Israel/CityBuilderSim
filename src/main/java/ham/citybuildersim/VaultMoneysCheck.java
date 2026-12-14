package ham.citybuildersim;

import java.io.PrintStream;
import java.nio.file.Path;
import java.util.Arrays;

/**
 * The vault in eight moneys (batch WN4, slice C; spec-nations 5.2-5.4): ForeignAccounts keeps a balance in each of the eight vault
 * moneys, takes a dollar in by the reserve mix and gives one up from the largest holding, revalues across the moneys when the
 * eight move against each other, and carries all of it in its save - while a city that never touches the mix plays as it did. And, from
 * GD2 (spec-gold-money 4.2), gold the ninth: XAU, at the end of the vault's moneys, which only the player's choice puts anything in.
 *
 * WHY. The vault was one figure, reservesUsd, changed in seven places, each with its own clamp (the defence empties it by one expression,
 * the treasury's sale by another, the land office by a third). Splitting it into eight balances could silently change any of them for the
 * default city, move which money a sale takes from, book a purchase's own money as the vault's gain, or lose a balance in the save. Each
 * section says against which constant or which old expression it is judged.
 *
 * What this has to prove:
 *   1. ALL US$ IS THE OLD VAULT: a ForeignAccounts on the default mix, driven through a treasury buy, a defence sale, an edge buy, a
 *      treasury sale, a land payment from the vault, a revaluation and a sale of everything, holds only US$ and its getReservesUsd() is, to
 *      the bit and at every step, what the old field's own expression at that site gives (written here from the old source).
 *   2. A BUY GOES IN BY THE MIX: under CHOSEN a purchase puts each chosen share of its US$ into that money in its own units, including
 *      zero shares; under MATCH_TRADE the trade shares handed; a money with no rate takes nothing and the US$ takes its share;
 *      the strong edge's and a peg's buys go in by the mix; the founders' dollars (bought into "USD") are dollars; a named purchase goes
 *      into the named money only.
 *   3. A SALE COMES FROM THE LARGEST: 50/30/20 in three moneys, a sale of 40 takes 40 from the largest, a sale of 60 all 50 and 10 from the
 *      next; the defence and the land office likewise; a named sale comes from the named money and no other, clamped at what it holds.
 *   4. THE CROSS REVALUATION: a vault of 100 euros at 1.10 US$ the euro moved to 1.00 has a cross move of -10, the euro the driver at
 *      -9.1%; revalueVault() books reservesUsd x (rate - last rate) + cross x last rate, which is V1 r1 - (V1 - cross) r0; a purchase in
 *      the month adds nothing to the cross move; the next month's hand starts a new one.
 *   5. MATCH_TRADE'S MAPPING, on the full file: a nation on the CFA franc maps to the euro, a Gulf state to the US$, Canada to the Canadian
 *      dollar, Mexico to the US$; the shares sum to 1.
 *   6. THE SAVE: a vault in four moneys on a CHOSEN mix with a cross move, saved and restored, holds the same to the bit and revalues the
 *      same next month; a save with only slot 22 reads as all US$.
 *   7. IN A CITY (the full file only): the first month hands the eight their rates (US$ per unit is 1 / the moneys' rate) and a city that
 *      never touches the mix holds only US$ with no cross move; a purchase of euros and one by a chosen mix put balances where they
 *      say; and the month's revaluation in local money is the vault's dollars at the rate's move plus the cross move at the last rate.
 *   8. GOLD, THE NINTH (GD2): a purchase into "XAU" at a handed price holds its US$ over the price, getHoldingUsd is that times the price and
 *      getReservesUsd includes it; a chosen mix with no gold share and MATCH_TRADE (no nation trades in it) put nothing in it, nor does the
 *      default mix; CHOSEN with a gold share puts that share in it; with no gold price this month a purchase into "XAU" goes to the US$.
 *   9. GOLD EARNS NOTHING: earnVaultInterest with a finite rate at every index, gold's included, leaves its balance as it was, and the
 *      yield is struck on the balances that earned, gold left out.
 *  10. GOLD IS REVALUED: a new price handed moves getLastVaultCrossUsd() by ounces x (new - old), and the driver is "XAU" when gold moved
 *      most (the euro when it moved more); a named sale of gold comes from gold alone and clamps at what gold holds; an unnamed sale
 *      takes the largest holding, gold when it is.
 *  11. THE SAVE, WITH GOLD: restore(toSaveArray()) gives back gold's balance, price and chosen share to the bit (slots 149-151); an array
 *      cut to 149 (a save from before GD2) loads with no gold and no gold rate, the eight's balances, rates and chosen shares as they
 *      were; gold cannot anchor a peg (setPegAnchor(GOLD) is refused; a saved slot 148 of 8 reads the US$).
 *  12. GOLD IN A CITY (the full file only): after a month the vault's gold price is GoldPrice's for the month the moneys stand in, with a
 *      rate; a default city holds no gold through its months; the debt offers no paper in "XAU"; a named purchase of gold holds ounces.
 *
 * Every fixture causes its condition: a settled currency on a peg that the hold has to sell for (the peg revalued under the rate it
 * stands at, so the lift is a sale: the defence sells) or buy for (devalued, or a surplus: the edge buys), holdings built by named
 * purchases at known rates, and rates handed by hand. XR5 (THE HOLD PAYS THE PRESSURE, 2026-11-06): until it the peg met the month's
 * balance, so a deficit month sold and a surplus month bought and a peg moved to 1.6 on balanced trade dealt nothing; now the hold
 * deals the lift the peg and the shadow ask, so the fixtures move the peg to cause the sale or the purchase they stand on.
 */
public class VaultMoneysCheck {

    static int fails = 0;
    static final PrintStream out = System.out;

    /** The cross rates the sections hand: US$ per unit of the US$, euro, yen, pound, yuan, Canadian and Australian dollar and franc. */
    static final double[] R = {1, 1.10, 0.0070, 1.27, 0.14, 0.73, 0.65, 1.12};

    /** The length of the foreign accounts' array: slots 0 to 141 and, after them, what the vault earned (142-146, XR4; InterestAbroadCheck's section 7 asserts them), the hold's support (147, XR5; CurrencyRegimeCheck 10), the peg's anchor (148, WN4b; PegAnchorCheck 8), gold's balance, price and chosen share (149-151, GD2; section 11) the mint (152-155, GD3; GoldStandardCheck) and Canada's episode and exit (156-157, R0f), and whether the last break was the gold's (158, FB14). */
    static final int SLOTS = ForeignAccounts.SAVE_SLOTS;

    /** The historical array length before GD2 added gold: slots 0 through 148, ending with the peg's anchor. */
    static final int PRE_GD2_SLOTS = 149;

    /** Gold's index in the vault (ForeignAccounts.GOLD), and the two prices the gold sections hand it, US$ an ounce: the 1900 statute's par and Proclamation 2072's (GoldPrice). */
    static final int GOLD = ForeignAccounts.GOLD;
    static final double OLD_PRICE = GoldPrice.PAR_1900, NEW_PRICE = GoldPrice.PAR_1934;

    static final ForeignAccounts.Mix ALL_USD = ForeignAccounts.Mix.ALL_USD, MATCH_TRADE = ForeignAccounts.Mix.MATCH_TRADE,
            CHOSEN = ForeignAccounts.Mix.CHOSEN;

    /** Synthetic chosen shares: every one of the eight holds something, and gold holds nothing; these are no world's reserve data. */
    static final double[] CHOSEN_EIGHT = {.4, .3, .1, .1, .05, .025, .015, .01, 0};

    static void assertTrue(String label, boolean ok) {
        if (!ok) fails++;
        out.printf("%-130s %s%n", label, ok ? "OK" : "FAIL");
    }

    /** Equal to the bit (and so a -0.0 is not a 0.0). */
    static void same(String label, double actual, double expected) {
        boolean ok = Double.doubleToLongBits(actual) == Double.doubleToLongBits(expected);
        if (!ok) fails++;
        out.printf("%-130s %s%s%n", label, ok ? "OK" : "FAIL", ok ? "" : String.format("  %.17g != %.17g", actual, expected));
    }

    /** Equal within a share of the expected (or an absolute 1e-12 about zero). */
    static void near(String label, double actual, double expected, double tol) {
        boolean ok = Math.abs(actual - expected) <= tol * Math.max(Math.abs(expected), 1e-3);
        if (!ok) fails++;
        out.printf("%-130s %s%s%n", label, ok ? "OK" : "FAIL", ok ? "" : String.format("  %.12g != %.12g", actual, expected));
    }

    static boolean sameArray(double[] a, double[] b) { return a != null && b != null && Arrays.equals(a, b); }

    /** What the vault holds beyond the US$, in each money's own units, added up (gold's too): 0 only if it holds nothing but dollars. */
    static double beyondTheDollar(ForeignAccounts fx) {
        double sum = 0;
        for (int k = 1; k < ForeignAccounts.MONEYS; k++) sum += fx.getHolding(k);
        return sum;
    }

    /** Selects the synthetic all-eight fixture, with no gold share. */
    static void chooseEight(ForeignAccounts fx) {
        fx.setChosenShares(CHOSEN_EIGHT);
        fx.setReserveMix(CHOSEN);
    }

    /** The shares of the default mix: all in the US$, the vault's nine long. */
    static double[] allUsd() {
        double[] w = new double[ForeignAccounts.MONEYS];
        w[0] = 1;
        return w;
    }

    /** The cross rates R with gold's price an ounce as the ninth entry. */
    static double[] withGold(double usdAnOunce) {
        double[] r = Arrays.copyOf(R, ForeignAccounts.MONEYS);
        r[GOLD] = usdAnOunce;
        return r;
    }

    /** An empty vault, a D$ a US$, handed the eight's rates and gold at the 1900 price. */
    static ForeignAccounts ratedWithGold() {
        ForeignAccounts fx = new ForeignAccounts();
        fx.pinRate(1.0);
        fx.setMoneyRates(withGold(OLD_PRICE));
        return fx;
    }

    /** A settled currency on a peg at its own rate, no vault, no seed (so no doubt can break it): the fixture a month's deficit sells from and a month's surplus buys into. */
    static ForeignAccounts peg() {
        return CurrencyRegimeCheck.book(CurrencyRegimeCheck.TRADE, CurrencyRegimeCheck.TRADE, 0, 0, ForeignAccounts.Regime.PEG);
    }

    /** One month of the peg fixture's trade at this share of its imports, repriced; the deficit or surplus dealt is the vault's. */
    static void pegMonth(ForeignAccounts fx, double exportShare) {
        fx.startMonth();
        fx.takeMonth(CurrencyCheck.month(exportShare * CurrencyRegimeCheck.TRADE, CurrencyRegimeCheck.TRADE, 0, 0), CurrencyRegimeCheck.GDP);
        fx.repriceCurrency();
    }

    public static void main(String[] args) throws Exception {
        long start = System.nanoTime();
        allUsdIsTheOldVault();
        aBuyGoesInByTheMix();
        aSaleComesFromTheLargest();
        theCrossRevaluation();
        theMapping();
        theSave();
        inACity();
        goldTheNinth();
        goldEarnsNothing();
        goldIsRevalued();
        theSaveWithGold();
        goldInACity();
        theFloor();
        out.printf("%nVaultMoneysCheck took %.1f s%n", (System.nanoTime() - start) / 1e9);
        out.println(fails == 0 ? "\nAll checks passed." : "\n" + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    /* =====================================================================
       1. ALL US$ IS THE OLD VAULT
       ===================================================================== */

    static void allUsdIsTheOldVault() {
        out.println("--- 1. all US$ is the old vault: every site's arithmetic on the US$ balance is what it was on the one field, to the bit ---");
        ForeignAccounts fx = peg();
        assertTrue("fixture: the default mix is all US$, the whole of it in the first money", fx.getReserveMix() == ALL_USD
                && Arrays.equals(fx.mixShares(), allUsd()));
        double old = 0;   // the old field, driven by the old source's expressions at each site
        double lastRate = ForeignAccounts.OPENING_RATE;

        // THE TREASURY'S BUY (old: reservesUsd += localAmount / rate), at the opening rate and again at the peg.
        double rate = fx.getRate();
        fx.buyReserves(30_000);
        fx.forgetDealing();
        old += 30_000 / rate;
        same("a treasury purchase adds local / rate to the dollars", fx.getReservesUsd(), old);
        fx.repeg(1.6);
        CurrencyRegimeCheck.month(fx, CurrencyRegimeCheck.TRADE, CurrencyRegimeCheck.TRADE);
        rate = fx.getRate();
        double devaluing = fx.getEdgeBoughtUsd();   // XR5: devaluing a peg is a purchase of dollars (the hold buys the lift), which the vault then holds
        old += devaluing;
        assertTrue("fixture: the peg holds at 1.6 on balanced trade, the vault having bought the lift to it (" + String.format("%.4f", devaluing) + ")",
                rate == 1.6 && devaluing > 0 && Double.compare(fx.getReservesUsd(), old) == 0);
        fx.buyReserves(48_000);
        old += 48_000 / rate;
        same("...and again at the peg's rate", fx.getReservesUsd(), old);
        fx.buyReserves(48_000, "USD");
        old += 48_000 / rate;
        same("...a purchase named \"USD\" is the same arithmetic (the founders' dollars are bought so)", fx.getReservesUsd(), old);

        // THE DEFENCE (old: reservesUsd = usd >= reservesUsd ? 0 : reservesUsd - usd). Revalued under the rate the hold has been buying up to, in a deficit month: the lift is a sale.
        // The treasury's purchases above are set-ups and not deals (a purchase of dollars weakens the D$, and a hold would have to sell against it): forgotten by the rate.
        fx.forgetDealing();
        fx.repeg(1.3);
        pegMonth(fx, .8);
        rate = fx.getRate();
        double sold = fx.getDefenceUsd();
        assertTrue("fixture: the peg is revalued to 1.3 in a deficit month and the peg's vault sold the lift (sold " + String.format("%.4f", sold) + ")",
                sold > 0 && fx.getRegime() == ForeignAccounts.Regime.PEG && rate == 1.3);
        old = sold >= old ? 0 : old - sold;
        same("a defence sale takes the dollars sold off the dollars", fx.getReservesUsd(), old);

        // THE STRONG EDGE'S BUY (old: reservesUsd += usd).
        pegMonth(fx, 1.2);
        double bought = fx.getEdgeBoughtUsd();
        assertTrue("fixture: the month is a surplus and the peg's vault bought the lift (" + String.format("%.4f", bought) + ")", bought > 0);
        old += bought;
        same("an edge buy adds the dollars bought", fx.getReservesUsd(), old);

        // THE MONTH'S REVALUATION (old: lastVaultRevaluation = reservesUsd * (rate - lastVaultRate)).
        fx.revalueVault();
        same("the revaluation is the dollars times the rate's move since the vault was last valued", fx.getLastVaultRevaluation(), old * (rate - lastRate));
        lastRate = rate;

        // THE TREASURY'S SALE (old: held = max(0, reservesUsd * rate); sold = max(0, min(ask, held)); reservesUsd = sold >= held ? 0 : max(0, reservesUsd - sold / rate)).
        double ask = 20_000, held = Math.max(0, old * rate), partly = Math.max(0, Math.min(ask, held));
        double got = fx.sellReserves(ask);
        old = partly >= held ? 0 : Math.max(0, old - partly / rate);
        same("a partial treasury sale returns the old clamp's figure", got, partly);
        same("...and takes sold / rate off the dollars", fx.getReservesUsd(), old);

        // THE LAND OFFICE (old: spent = min(usd, reservesUsd); reservesUsd = spent >= reservesUsd ? 0 : reservesUsd - spent).
        double spentExpected = Math.min(5_000, old);
        double spent = fx.spendReservesOnLand(5_000);
        old = spentExpected >= old ? 0 : old - spentExpected;
        same("land paid from the vault returns the dollars it took", spent, spentExpected);
        same("...and takes them off the dollars", fx.getReservesUsd(), old);
        assertTrue("through all of it the vault held only US$, in the first balance", beyondTheDollar(fx) == 0 && fx.getHolding(0) == fx.getReservesUsd());

        // A land bill bigger than the vault empties it exactly and returns what it had.
        double rest = old;
        double all = fx.spendReservesOnLand(rest * 10);
        same("a land bill bigger than the vault spends all it holds", all, rest);
        same("...and empties it exactly", fx.getReservesUsd(), 0);

        // The treasury's sale of everything, from a vault bought again.
        fx.buyReserves(12_345.678);
        old = 12_345.678 / rate;
        same("a vault bought again holds local / rate", fx.getReservesUsd(), old);
        held = Math.max(0, old * rate);
        got = fx.sellReserves(Double.MAX_VALUE);
        same("a sale of everything raises what the dollars fetch at the rate", got, held);
        same("...and leaves nothing, not even a division's rounding", fx.getReservesUsd(), 0);

        // THE REVALUATION OF AN EMPTY VAULT after the currency fell: 0 x a negative move is -0.0, and stays so.
        fx.pinRate(1.2);
        fx.revalueVault();
        same("an empty vault revalued after the currency fell books the old expression's -0.0", fx.getLastVaultRevaluation(), 0.0 * (1.2 - lastRate));

        // The cross rates change nothing for a vault that holds only dollars, however they move.
        ForeignAccounts plain = new ForeignAccounts();
        plain.pinRate(1.0);
        plain.revalueVault();
        plain.setMoneyRates(R);
        plain.buyReserves(7_000);
        double[] moved = R.clone();
        for (int k = 1; k < moved.length; k++) moved[k] *= 1 + .01 * k;
        plain.setMoneyRates(moved);
        plain.pinRate(1.3);
        plain.revalueVault();
        same("rates that move under an all-US$ vault leave the cross move at 0", plain.getLastVaultCrossUsd(), 0);
        assertTrue("...with no money to name as the driver", plain.getLastVaultCrossDriver() == null);
        same("...and the revaluation the old expression's, with no cross term", plain.getLastVaultRevaluation(), plain.getReservesUsd() * (1.3 - 1.0));
    }

    /* =====================================================================
       2. A BUY GOES IN BY THE MIX
       ===================================================================== */

    static ForeignAccounts rated() {
        ForeignAccounts fx = new ForeignAccounts();
        fx.pinRate(1.0);
        fx.setMoneyRates(R);
        return fx;
    }

    static void aBuyGoesInByTheMix() {
        out.println("--- 2. a buy goes in by the mix: the chosen and the trade's; a money with no rate takes nothing ---");
        final double usd = 1_000;

        ForeignAccounts mixed = rated();
        chooseEight(mixed);
        mixed.buyReserves(usd);
        boolean each = true;
        for (int k = 0; k < R.length; k++) {
            double want = usd * CHOSEN_EIGHT[k] / R[k];
            each &= Math.abs(mixed.getHolding(k) - want) <= 1e-12 * want;
        }
        assertTrue("under CHOSEN a purchase of 1,000 puts the synthetic chosen share into each money, in the money's own units", each);
        near("...so the vault is worth the 1,000 that was bought", mixed.getReservesUsd(), usd, 1e-12);
        near("...and the euro holds the chosen 30% of it", mixed.getHoldingUsd(1), usd * .3, 1e-12);
        near("...the synthetic shares in force sum to 1", Arrays.stream(mixed.mixShares()).sum(), 1, 1e-15);

        ForeignAccounts chose = rated();
        double[] mine = {.30, .25, 0, .10, .15, 0, .20, 0};
        chose.setReserveMix(CHOSEN);
        chose.setChosenShares(mine);
        chose.buyReserves(usd);
        each = true;
        for (int k = 0; k < mine.length; k++) each &= Math.abs(chose.getHolding(k) - usd * mine[k] / R[k]) <= 1e-12 * Math.max(1, usd * mine[k] / R[k]);
        assertTrue("under CHOSEN the player's shares: " + Arrays.toString(mine), each);
        assertTrue("...and a money the player gave nothing holds nothing", chose.getHolding(2) == 0 && chose.getHolding(5) == 0 && chose.getHolding(7) == 0);

        ForeignAccounts trade = rated();
        double[] handed = {3, 2, 1, 0, 4, 0, 0, 0};
        trade.setTradeShares(handed);
        trade.setReserveMix(MATCH_TRADE);
        trade.buyReserves(usd);
        each = true;
        for (int k = 0; k < handed.length; k++) each &= Math.abs(trade.getHolding(k) - usd * handed[k] / 10 / R[k]) <= 1e-12 * Math.max(1, usd * handed[k] / 10 / R[k]);
        assertTrue("under MATCH_TRADE the trade shares handed, normalised (3, 2, 1, 0, 4 of 10)", each);
        assertTrue("...Game's hand is read back as shares that sum to 1", Math.abs(Arrays.stream(trade.getTradeShares()).sum() - 1) < 1e-12);
        ForeignAccounts none = rated();
        none.setReserveMix(MATCH_TRADE);
        none.buyReserves(usd);
        same("MATCH_TRADE with no trade handed buys all US$", none.getHolding(0), usd);

        // A money with no rate this month takes no share; the US$ takes it.
        double[] noYen = R.clone();
        noYen[2] = Double.NaN;
        ForeignAccounts missing = new ForeignAccounts();
        missing.pinRate(1.0);
        missing.setMoneyRates(noYen);
        chooseEight(missing);
        missing.buyReserves(usd);
        assertTrue("a yen with no rate holds nothing, whatever the mix says", missing.getHolding(2) == 0 && !missing.hasRate(2) && missing.hasRate(1));
        near("...and the US$ takes the yen's share: its own and the yen's", missing.getHolding(0), usd * (.4 + .1), 1e-12);
        near("...the rest as the mix says", missing.getHolding(1), usd * .3 / R[1], 1e-12);
        near("...so the shares in force still sum to 1", Arrays.stream(missing.mixShares()).sum(), 1, 1e-15);
        near("...and the missing rate loses none of the purchase's dollars", missing.getReservesUsd(), usd, 1e-12);
        ForeignAccounts never = new ForeignAccounts();
        chooseEight(never);
        never.buyReserves(usd);
        same("no rate handed to any money (no world file) buys all US$ under any mix", never.getHolding(0), usd);
        ForeignAccounts lost = rated();
        double[] noEuro = R.clone();
        noEuro[1] = 0;
        lost.setMoneyRates(noEuro);
        assertTrue("a money whose rate is not above zero this month has none", !lost.hasRate(1) && lost.hasRate(2));

        // The chosen shares are kept normalised: negative and NaN read 0, all zero means all US$.
        ForeignAccounts clean = rated();
        clean.setChosenShares(new double[] {-1, 2, Double.NaN, 2, 0, 0, 0, 0});
        assertTrue("chosen shares: a negative or NaN share reads 0 and the rest are scaled to 1 (0, 1/2, 0, 1/2)",
                Arrays.equals(clean.getChosenShares(), new double[] {0, .5, 0, .5, 0, 0, 0, 0, 0}));
        clean.setChosenShares(new double[8]);
        assertTrue("...all zero means all US$", Arrays.equals(clean.getChosenShares(), allUsd()));
        clean.shiftChosen(1, .05);
        assertTrue("...a five-point step on the euro takes five points from the US$ (all it had)", Math.abs(clean.getChosenShares()[1] - .05) < 1e-15
                && Math.abs(clean.getChosenShares()[0] - .95) < 1e-15);
        clean.shiftChosen(0, .05);
        assertTrue("...a step on a money keeps the eight at 100% (" + Arrays.toString(clean.getChosenShares()) + ")", Math.abs(Arrays.stream(clean.getChosenShares()).sum() - 1) < 1e-12);

        // The founders' dollars are dollars, whatever the mix; a named purchase goes into the named money only.
        ForeignAccounts founders = rated();
        chooseEight(founders);
        founders.buyReserves(usd, "USD");
        same("the founders' dollars, bought into \"USD\", are dollars even under a chosen mix", founders.getHolding(0), usd);
        assertTrue("...and nothing else", beyondTheDollar(founders) == 0);
        ForeignAccounts named = rated();
        named.buyReserves(usd, "EUR");
        near("a purchase named EUR puts all of it into euros, in euros", named.getHolding(1), usd / R[1], 1e-12);
        assertTrue("...under the default mix, and no other money holds anything", named.getHolding(0) == 0 && named.getReserveMix() == ALL_USD
                && named.getHolding(2) + named.getHolding(3) + named.getHolding(4) + named.getHolding(5) + named.getHolding(6) + named.getHolding(7) == 0);
        ForeignAccounts toYen = new ForeignAccounts();
        toYen.pinRate(1.0);
        toYen.setMoneyRates(noYen);
        toYen.buyReserves(usd, "JPY");
        same("a purchase named for a money with no rate this month goes to the US$", toYen.getHolding(0), usd);
        ForeignAccounts unknown = rated();
        chooseEight(unknown);
        unknown.buyReserves(usd, "XYZ");
        near("...and one named for a code that is none of the eight goes by the mix", unknown.getHolding(1), usd * .3 / R[1], 1e-12);

        // The strong edge's and a peg's buys go in by the mix as well.
        ForeignAccounts pegged = peg();
        pegged.setMoneyRates(R);
        pegged.buyReserves(60_000, "USD");
        pegged.forgetDealing();
        pegged.repeg(1.6);
        CurrencyRegimeCheck.month(pegged, CurrencyRegimeCheck.TRADE, CurrencyRegimeCheck.TRADE);
        chooseEight(pegged);
        double before = pegged.getReservesUsd();
        pegMonth(pegged, 1.2);
        double edge = pegged.getEdgeBoughtUsd();
        assertTrue("fixture: a surplus month on the peg, the edge bought dollars (" + String.format("%.4f", edge) + ")", edge > 0);
        near("the vault rose by the edge's dollars", pegged.getReservesUsd() - before, edge, 1e-9);
        near("...the euro's share of them went into euros, in euros", pegged.getHolding(1), edge * .3 / R[1], 1e-9);
        near("...and the yen's likewise", pegged.getHolding(2), edge * .1 / R[2], 1e-9);
    }

    /* =====================================================================
       3. A SALE COMES FROM THE LARGEST
       ===================================================================== */

    /** A vault of 50,000, 30,000 and 20,000 US$ worth in euros, pounds and Canadian dollars, bought at a rate of 1 so local money and US$ are one number. */
    static ForeignAccounts three() {
        ForeignAccounts fx = rated();
        fx.buyReserves(50_000, "EUR");
        fx.buyReserves(30_000, "GBP");
        fx.buyReserves(20_000, "CAD");
        return fx;
    }

    static void aSaleComesFromTheLargest() {
        out.println("--- 3. a sale comes from the largest holding, then the next; a named sale from the named money alone ---");
        ForeignAccounts fx = three();
        near("fixture: 50,000 in euros, 30,000 in pounds and 20,000 in Canadian dollars is a vault of 100,000", fx.getReservesUsd(), 100_000, 1e-12);
        double gbp = fx.getHolding(3), cad = fx.getHolding(5);
        double got = fx.sellReserves(40_000);
        near("a sale of 40,000 sells 40,000", got, 40_000, 1e-12);
        near("...taking all 40,000 from the largest, the euros (10,000 left)", fx.getHoldingUsd(1), 10_000, 1e-9);
        same("...and nothing from the pounds", fx.getHolding(3), gbp);
        same("...nor the Canadian dollars", fx.getHolding(5), cad);

        ForeignAccounts more = three();
        gbp = more.getHolding(3);
        cad = more.getHolding(5);
        got = more.sellReserves(60_000);
        near("a sale of 60,000 sells 60,000", got, 60_000, 1e-12);
        same("...taking all 50,000 of the euros", more.getHolding(1), 0);
        near("...and 10,000 from the next, the pounds (20,000 left)", more.getHoldingUsd(3), 20_000, 1e-9);
        same("...none from the Canadian dollars", more.getHolding(5), cad);

        ForeignAccounts everything = three();
        got = everything.sellReserves(Double.MAX_VALUE);
        near("a sale of everything returns the whole vault", got, 100_000, 1e-12);
        assertTrue("...and empties all three balances exactly", everything.getHolding(1) == 0 && everything.getHolding(3) == 0 && everything.getHolding(5) == 0
                && everything.getReservesUsd() == 0);

        ForeignAccounts named = three();
        double eur = named.getHolding(1);
        gbp = named.getHolding(3);
        got = named.sellReserves(15_000, "CAD");
        near("a sale named for the Canadian dollars sells what was asked", got, 15_000, 1e-12);
        near("...out of the Canadian dollars (5,000 left)", named.getHoldingUsd(5), 5_000, 1e-9);
        assertTrue("...and neither the euros, the largest, nor the pounds gave up a unit", named.getHolding(1) == eur && named.getHolding(3) == gbp);
        got = named.sellReserves(1e9, "CAD");
        near("asked for more than it holds, the named sale is clamped at what the money holds", got, 5_000, 1e-9);
        same("...and empties it exactly", named.getHolding(5), 0);
        assertTrue("...with the others still untouched", named.getHolding(1) == eur && named.getHolding(3) == gbp);
        got = named.sellReserves(1_000, "JPY");
        same("a sale named for a money it holds none of returns 0", got, 0);
        assertTrue("...and moves nothing", named.getHolding(1) == eur && named.getHolding(3) == gbp);
        got = named.sellReserves(10_000, "XYZ");
        near("a code that is none of the eight sells from the largest, as the unnamed sale does", got, 10_000, 1e-12);
        near("...the euros (40,000 left)", named.getHoldingUsd(1), 40_000, 1e-9);
        near("sellableReserves(code) is what that money alone fetches at the rate", three().sellableReserves("GBP"), 30_000, 1e-12);

        // Equal holdings: the earlier money in the eight's order gives first.
        ForeignAccounts tie = new ForeignAccounts();
        tie.pinRate(1.0);
        double[] twos = R.clone();
        twos[1] = 2;
        twos[3] = 2;
        tie.setMoneyRates(twos);
        tie.buyReserves(10_000, "EUR");
        tie.buyReserves(10_000, "GBP");
        tie.sellReserves(4_000);
        near("holdings of equal worth: the earlier in the eight's order, the euro, gives first", tie.getHoldingUsd(1), 6_000, 1e-12);
        near("...and the pound keeps its 10,000", tie.getHoldingUsd(3), 10_000, 1e-12);

        // The defence sells from the largest too.
        ForeignAccounts defence = peg();
        defence.setMoneyRates(R);
        defence.buyReserves(30_000, "EUR");
        defence.buyReserves(30_000, "GBP");
        defence.forgetDealing();
        defence.repeg(1.6);
        CurrencyRegimeCheck.month(defence, CurrencyRegimeCheck.TRADE, CurrencyRegimeCheck.TRADE);
        defence.buyReserves(24_000, "EUR");   // 15,000 US$ more: the euros are the larger by far
        defence.forgetDealing();
        double eurBefore = defence.getHoldingUsd(1), gbpBefore = defence.getHolding(3);
        defence.repeg(1.3);   // revalued under the rate the hold bought up to (XR5): the lift is a sale
        pegMonth(defence, .8);
        double sold = defence.getDefenceUsd();
        assertTrue("fixture: the peg's vault sold the lift to a revalued peg in a deficit month (" + String.format("%.4f", sold) + ")", sold > 0);
        near("the defence sold from the euros, the largest", defence.getHoldingUsd(1), eurBefore - sold, 1e-9);
        same("...and the pounds gave up nothing", defence.getHolding(3), gbpBefore);

        // The land office as well.
        ForeignAccounts land = three();
        gbp = land.getHolding(3);
        double paid = land.spendReservesOnLand(12_000);
        near("land paid from the vault takes the dollars asked", paid, 12_000, 1e-12);
        near("...from the largest, the euros (38,000 left)", land.getHoldingUsd(1), 38_000, 1e-9);
        same("...and not from the pounds", land.getHolding(3), gbp);
        double rest = land.getReservesUsd();
        paid = land.spendReservesOnLand(rest * 2);
        near("a bill bigger than the whole vault spends all of it", paid, rest, 1e-12);
        same("...and empties every balance exactly", land.getReservesUsd(), 0);
    }

    /* =====================================================================
       4. THE CROSS REVALUATION
       ===================================================================== */

    static void theCrossRevaluation() {
        out.println("--- 4. the cross revaluation: the eight moving against each other is a revaluation, booked in local money exactly ---");
        ForeignAccounts fx = new ForeignAccounts();
        fx.pinRate(2.0);
        fx.revalueVault();
        double[] rates = R.clone();
        fx.setMoneyRates(rates);
        fx.buyReserves(100 * 1.10 * 2.0, "EUR");
        near("fixture: 100 euros at 1.10 US$ the euro, bought with D$220 at the rate of 2", fx.getHolding(1), 100, 1e-12);
        fx.revalueVault();
        same("a month with nothing moved books no cross move", fx.getLastVaultCrossUsd(), 0);

        double[] fell = R.clone();
        fell[1] = 1.00;
        fx.setMoneyRates(fell);
        near("the euro moved to 1.00: the cross move is -10", fx.getLastVaultCrossUsd(), -10, 1e-12);
        ForeignAccounts.CrossDriver driver = fx.getLastVaultCrossDriver();
        assertTrue("...the driver is the euro", driver != null && driver.code().equals("EUR") && driver.index() == 1);
        near("...its move against the dollar is -9.1%", driver == null ? 0 : driver.move(), 1.00 / 1.10 - 1, 1e-12);
        near("...so the vault is worth 100 US$ now, not 110", fx.getReservesUsd(), 100, 1e-12);

        // A purchase in the same month, at the new rates, adds nothing to the cross move.
        fx.buyReserves(50 * 1.00 * 2.0, "EUR");
        near("a purchase of 50 more euros in the month, at the new rate, leaves the cross move at -10", fx.getLastVaultCrossUsd(), -10, 1e-12);
        near("...and the vault is worth 150", fx.getReservesUsd(), 150, 1e-12);
        fx.pinRate(2.5);
        fx.revalueVault();
        double v1 = fx.getReservesUsd(), r0 = 2.0, r1 = 2.5, cross = -10;
        near("revalueVault() books reservesUsd x (rate - last rate) + cross x last rate", fx.getLastVaultRevaluation(), v1 * (r1 - r0) + cross * r0, 1e-9);
        assertTrue("...cleared: the cross move is still -10 to read, and booked", Math.abs(fx.getLastVaultCrossUsd() + 10) < 1e-12);
        fx.revalueVault();
        near("a second revaluation in the same month books no cross move again (the move at the rate alone: none)", fx.getLastVaultRevaluation(), 0, 1e-12);

        // The identity V1 r1 - (V1 - cross) r0, with no purchase in the month.
        ForeignAccounts id = new ForeignAccounts();
        id.pinRate(2.0);
        id.revalueVault();
        id.setMoneyRates(R);
        id.buyReserves(100 * 1.10 * 2.0, "EUR");
        id.revalueVault();
        id.setMoneyRates(fell);
        id.pinRate(2.5);
        id.revalueVault();
        double V1 = id.getReservesUsd();
        near("V1 r1 - (V1 - cross) r0: the whole month's move in local money", id.getLastVaultRevaluation(), V1 * 2.5 - (V1 - (-10)) * 2.0, 1e-9);

        // The next month's hand starts a new move: the euro where it is, nothing moved, nothing to name.
        id.setMoneyRates(fell);
        same("a hand in which nothing moved starts a new month at a cross move of 0", id.getLastVaultCrossUsd(), 0);
        assertTrue("...with no driver", id.getLastVaultCrossDriver() == null);
        id.revalueVault();

        // Two moneys moving opposite ways: the cross move is the sum, the driver the larger.
        ForeignAccounts two = new ForeignAccounts();
        two.pinRate(1.0);
        two.setMoneyRates(R);
        two.buyReserves(1_000 * R[1], "EUR");
        two.buyReserves(10_000 * R[2], "JPY");
        two.revalueVault();
        double[] shift = R.clone();
        shift[1] = R[1] * 1.10;
        shift[2] = R[2] * .99;
        two.setMoneyRates(shift);
        double euro = 1_000 * (shift[1] - R[1]), yen = 10_000 * (shift[2] - R[2]);
        near("a euro up 10% (1,000 euros) and a yen down 1% (10,000 yen): the cross move is the sum of the two", two.getLastVaultCrossUsd(), euro + yen, 1e-9);
        ForeignAccounts.CrossDriver larger = two.getLastVaultCrossDriver();
        assertTrue("...the driver is the one that moved the vault the most in US$ (the " + (Math.abs(euro) > Math.abs(yen) ? "euro" : "yen") + ")",
                larger != null && larger.code().equals(Math.abs(euro) > Math.abs(yen) ? "EUR" : "JPY"));
    }

    /* =====================================================================
       5. MATCH_TRADE'S MAPPING - on the full file
       ===================================================================== */

    static void theMapping() throws Exception {
        out.println("--- 5. MATCH_TRADE maps each partner's money to the eight (the full file) ---");
        Path file = WorldData.locate();
        if (file == null) {
            out.println("  world-1.bin not named (-D" + WorldData.PROPERTY + "=<path>) nor at " + WorldData.DATA_FILE + ": the mapping's section did not run");
            return;
        }
        try (WorldData data = WorldData.open(file)) {
            WorldMoneysCheck.Scope sc = new WorldMoneysCheck.Scope("full", data);
            Nations nations = sc.nations(Nations.Path.HISTORICAL, 9_101, null);
            WorldMoneys moneys = sc.moneys(nations);
            final int year = 2015, december = (year - Nations.FIRST_YEAR) * 12 + 11;   // tradeSharesByMoney reads the month's money: December 2015's
            String[][] expect = {
                {"DEU", "EUR"}, {"JPN", "JPY"}, {"GBR", "GBP"}, {"CHN", "CNY"}, {"CAN", "CAD"}, {"AUS", "AUD"}, {"CHE", "CHF"}, {"USA", "USD"},
                {"SEN", "EUR"}, {"CIV", "EUR"}, {"CMR", "EUR"},   // the CFA francs, pegged to the euro
                {"SAU", "USD"}, {"ARE", "USD"}, {"QAT", "USD"},   // the Gulf, pegged to the dollar
                {"MEX", "USD"}, {"BRA", "USD"}, {"ECU", "USD"},   // a float not in the eight, and a nation that uses the dollar
                {"KIR", "AUD"}, {"LIE", "CHF"}};                    // others' moneys: the Australian dollar, the Swiss franc
            int mapped = 0;
            for (String[] pair : expect) {
                int nation = data.numberOf(pair[0]);
                if (nation < 1) {
                    out.println("  " + pair[0] + " is not in the file: skipped");
                    continue;
                }
                double[] weight = new double[nations.count() + 1];
                weight[nation] = 1;
                double[] shares = Game.tradeSharesByMoney(moneys, nations, december, weight);
                int want = ForeignAccounts.moneyIndex(pair[1]);
                boolean ok = shares[want] == 1;
                for (int k = 0; k < shares.length; k++) ok &= k == want || shares[k] == 0;
                assertTrue(pair[0] + " (" + nations.year(nation, year).money() + ") maps to " + pair[1] + ", all of its trade", ok);
                mapped++;
            }
            assertTrue("fixture: most of the nations named are in the file (" + mapped + " of " + expect.length + ")", mapped >= expect.length - 3);
            double[] weight = new double[nations.count() + 1];
            for (int n = 1; n <= nations.count(); n++) weight[n] = 1 + (n * 37L) % 11;
            double[] shares = Game.tradeSharesByMoney(moneys, nations, december, weight);
            near("the whole world's trade, weighted, maps to shares that sum to 1", Arrays.stream(shares).sum(), 1, 1e-12);
            double otherLargest = 0;
            for (int k = 2; k < shares.length; k++) otherLargest = Math.max(otherLargest, shares[k]);
            assertTrue("...the dollar the largest of them (the free floats and the dollar's pegs, " + String.format("%.0f%%", shares[0] * 100) + "), the euro (" + String.format("%.0f%%", shares[1] * 100)
                    + ") the largest of the other seven", shares[0] > shares[1] && shares[1] > otherLargest);
            double[] zero = Game.tradeSharesByMoney(moneys, nations, december, new double[nations.count() + 1]);
            assertTrue("a trade of nothing maps to all zero, which the vault reads as all US$", Arrays.stream(zero).sum() == 0);
            ForeignAccounts fx = rated();
            fx.setTradeShares(zero);
            fx.setReserveMix(MATCH_TRADE);
            fx.buyReserves(1_000);
            same("...and a purchase under MATCH_TRADE with that buys all US$", fx.getHolding(0), 1_000);
        }
    }

    /* =====================================================================
       6. THE SAVE
       ===================================================================== */

    static void theSave() {
        out.println("--- 6. the save: the eight balances, their rates, the mix and the cross move ride the array ---");
        ForeignAccounts a = new ForeignAccounts();
        a.pinRate(1.0);
        a.setMoneyRates(R);
        a.buyReserves(10_000, "USD");
        a.buyReserves(8_000, "EUR");
        a.buyReserves(6_000, "GBP");
        a.buyReserves(4_000, "CHF");
        a.revalueVault();
        a.setReserveMix(CHOSEN);
        a.setChosenShares(new double[] {.4, .3, 0, .2, 0, 0, 0, .1});
        a.setTradeShares(new double[] {5, 3, 1, 1, 0, 0, 0, 0});
        double[] month2 = R.clone();
        month2[1] = 1.04;
        month2[3] = 1.31;
        month2[7] = 1.05;
        a.setMoneyRates(month2);
        assertTrue("fixture: a vault in four moneys with a cross move this month and a driver", beyondTheDollar(a) > 0 && a.getLastVaultCrossUsd() != 0
                && a.getLastVaultCrossDriver() != null && a.getHolding(2) == 0);
        a.pinRate(1.2);
        a.revalueVault();

        double[] saved = a.toSaveArray();
        assertTrue("the array runs to slot 148, the vault's (105-141), what it earned (142-146), the hold's support (147) and the peg's anchor (148, WN4b), then gold's three (149-151, GD2) and the mint's four (152-155, GD3) and Canada's episode and exit (156-157, R0f) and the gold's last break (158, FB14) (" + saved.length + " slots)", saved.length == SLOTS);
        same("slot 22 is still the vault's dollars, the total", saved[22], a.getReservesUsd());
        same("...and slot 19 its worth at home", saved[19], a.getReserves());
        boolean eight = true;
        for (int k = 0; k < WorldMoneys.EIGHT.size(); k++) eight &= saved[105 + k] == a.getHolding(k) && saved[113 + k] == (k == 0 ? 1 : a.getMoneyUsd(k) > 0 ? a.getMoneyUsd(k) : 0);
        assertTrue("slots 105-112 are the eight balances and 113-120 their US$ per unit (1 for the dollar)", eight);
        same("slot 121 is the mix's ordinal", saved[121], CHOSEN.ordinal());
        assertTrue("slots 122-129 are the chosen shares and 130-137 the trade's", Math.abs(saved[122] - .4) < 1e-12 && Math.abs(saved[123] - .3) < 1e-12
                && Math.abs(saved[125] - .2) < 1e-12 && Math.abs(saved[129] - .1) < 1e-12 && Math.abs(saved[130] - .5) < 1e-15);
        same("slot 138 is the month's cross move", saved[138], a.getLastVaultCrossUsd());
        same("slot 139 says it is booked", saved[139], 0);
        same("slot 140 is the driver's index", saved[140], a.getLastVaultCrossDriver().index());
        same("slot 141 its move against the dollar", saved[141], a.getLastVaultCrossDriver().move());

        ForeignAccounts b = new ForeignAccounts();
        b.restore(saved);
        assertTrue("restored, every slot reads back to the bit", sameArray(b.toSaveArray(), saved));
        boolean same = true;
        for (int k = 0; k < ForeignAccounts.MONEYS; k++) same &= Double.compare(a.getHolding(k), b.getHolding(k)) == 0 && Double.compare(a.getHoldingUsd(k), b.getHoldingUsd(k)) == 0
                && a.hasRate(k) == b.hasRate(k);
        assertTrue("...holdings, their US$ worth and which have a rate: the same", same);
        same("...the vault's dollars", b.getReservesUsd(), a.getReservesUsd());
        assertTrue("...the mix, the chosen shares, the trade shares and the shares in force", b.getReserveMix() == CHOSEN && sameArray(b.getChosenShares(), a.getChosenShares())
                && sameArray(b.getTradeShares(), a.getTradeShares()) && sameArray(b.mixShares(), a.mixShares()));
        same("...the cross move read for the page", b.getLastVaultCrossUsd(), a.getLastVaultCrossUsd());
        assertTrue("...and its driver", b.getLastVaultCrossDriver() != null && b.getLastVaultCrossDriver().equals(a.getLastVaultCrossDriver()));

        // The next month in both: the hand, the rate's move, the revaluation.
        double[] month3 = month2.clone();
        month3[1] = 1.01;
        month3[3] = 1.36;
        for (ForeignAccounts fx : new ForeignAccounts[] {a, b}) {
            fx.setMoneyRates(month3);
            fx.pinRate(1.5);
            fx.revalueVault();
        }
        same("the next month revalues the same, to the bit", b.getLastVaultRevaluation(), a.getLastVaultRevaluation());
        same("...with the same cross move", b.getLastVaultCrossUsd(), a.getLastVaultCrossUsd());
        assertTrue("...the same driver, and the same holdings", a.getLastVaultCrossDriver().equals(b.getLastVaultCrossDriver()) && sameArray(a.toSaveArray(), b.toSaveArray()));
        a.buyReserves(2_000);
        b.buyReserves(2_000);
        assertTrue("...and a purchase by the chosen mix goes the same way in both", sameArray(a.toSaveArray(), b.toSaveArray()) && a.getHolding(7) > 0);

        // Saved between the hand and the revaluation (never in a played game, which saves between presses): the move is still to book.
        ForeignAccounts c = new ForeignAccounts();
        c.pinRate(1.0);
        c.setMoneyRates(R);
        c.buyReserves(10_000, "EUR");
        c.revalueVault();
        c.setMoneyRates(month2);
        double[] midMonth = c.toSaveArray();
        same("a save between the hand and the revaluation says the move is still to book (slot 139)", midMonth[139], 1);
        ForeignAccounts d = new ForeignAccounts();
        d.restore(midMonth);
        c.pinRate(1.2);
        d.pinRate(1.2);
        c.revalueVault();
        d.revalueVault();
        same("...and the restored vault books it, as the unsaved one does", d.getLastVaultRevaluation(), c.getLastVaultRevaluation());

        // An older save of this format: slot 22 and nothing after 104 reads as all US$.
        double[] older = Arrays.copyOf(saved, 105);
        ForeignAccounts e = new ForeignAccounts();
        e.restore(older);
        same("a save that has no slot 105 on reads its slot 22 into the US$ balance", e.getHolding(0), saved[22]);
        assertTrue("...nothing in any other money, the default mix, no cross move", beyondTheDollar(e) == 0 && e.getReserveMix() == ALL_USD
                && e.getLastVaultCrossUsd() == 0 && Arrays.equals(e.mixShares(), allUsd()));
        assertTrue("...and only the dollar has a rate until Game hands the rest", e.hasRate(0) && !e.hasRate(1));

        // A restore starts from nothing: a vault that held euros comes back without them.
        ForeignAccounts f = rated();
        f.buyReserves(5_000, "EUR");
        chooseEight(f);
        f.restore(older);
        assertTrue("restoring over a vault that held euros leaves none of them, and the default mix", beyondTheDollar(f) == 0 && f.getReserveMix() == ALL_USD);
        f.reset();
        assertTrue("reset() empties all eight, and sets the default mix and the US$ alone rated", f.getReservesUsd() == 0 && f.getReserveMix() == ALL_USD && !f.hasRate(1));
    }

    /* =====================================================================
       7. IN A CITY
       ===================================================================== */

    /**
     * 13. THE FLOOR UNDER THE VAULT (UX22, docs/queue/UX22.md, "Two model changes"): a standing order to keep VaultFloor.MONTHS_CHOICES
     * months of imports, spending at most a SHARE_CHOICES share of the treasury's cash a month. The rule on its own; then the step on a town
     * between months, where its figures are known: under the floor it buys what the vault lacks, never past the share, through the exchange's
     * Buy (the treasury's cash down by what it paid, the vault up by paid / rate, the journal's reserve purchase); never with the order off; and
     * a town at or over the floor buys nothing. A conversion can leave positive headroom even when importCover() rounds to the
     * chosen months: keep that purchase and its money movements, then prove the floor before forbidding another purchase.
     * Then months played with the order standing, each one's audit closed.
     */
    static void theFloor() {
        out.println("--- 13. the floor under the vault (UX22): it buys to the floor, never past the share, never with the order off ---");
        int three = VaultFloor.MONTHS_CHOICES[1], six = VaultFloor.MONTHS_CHOICES[2];
        double least = VaultFloor.SHARE_CHOICES[0], most = VaultFloor.SHARE_CHOICES[2];
        same("off, the rule buys nothing", VaultFloor.buy(VaultFloor.MONTHS_CHOICES[0], most, 100, 0, 1e6), 0);
        same("under the floor with cash to spare, it buys what the vault lacks", VaultFloor.buy(three, most, 100, 50, 1e6), three * 100.0 - 50);
        same("...and never past the share of the cash", VaultFloor.buy(six, least, 100, 0, 1e4), least * 1e4);
        same("at the floor it buys nothing", VaultFloor.buy(three, most, 100, three * 100.0, 1e6), 0);
        double exactFloor = three * 100.0, justUnder = Math.nextDown(exactFloor);
        same("one representable step under the floor still buys its full positive headroom",
                VaultFloor.buy(three, most, 100, justUnder, 1e6), exactFloor - justUnder);
        same("one representable step over the floor buys exactly nothing",
                VaultFloor.buy(three, most, 100, Math.nextUp(exactFloor), 1e6), 0);
        same("...nor over it", VaultFloor.buy(three, most, 100, 1e5, 1e6), 0);
        same("a treasury with no cash buys nothing", VaultFloor.buy(three, most, 100, 0, -5), 0);
        same("...nor a city with no imports", VaultFloor.buy(three, most, 0, 0, 1e6), 0);
        same("...nor on a figure that is not one", VaultFloor.buy(three, Double.NaN, 100, 0, 1e6), 0);
        VaultFloor order = new VaultFloor();
        assertTrue("a new city's order is off, at the default share", !order.isOn() && order.getMonths() == 0 && order.getShare() == VaultFloor.DEFAULT_SHARE);
        if (WorldData.locate() == null) {
            out.println("  world-1.bin not named (-D" + WorldData.PROPERTY + "=<path>) nor at " + WorldData.DATA_FILE + ": the city's part did not run");
            return;
        }
        Game g = WorldMoneysCheck.town("vault-floor");
        for (int m = 1; m <= 3; m++) WorldMoneysCheck.play(g);
        ForeignAccounts fx = g.getForeignAccounts();
        assertTrue("fixture: the town imports, and its vault is under six months of them (cover " + String.format("%.2f", fx.importCover()) + ")",
                fx.monthlyImports() > 0 && fx.importCover() < six);

        // Off: the step buys nothing.
        double cash0 = g.getCash(), usd0 = fx.getReservesUsd();
        g.buyToTheFloor();
        assertTrue("with the order off the step buys nothing, and the getter says so", g.getVaultFloor().getBoughtThisMonth() == 0
                && g.vaultFloorWouldBuy() == 0 && g.getCash() == cash0 && fx.getReservesUsd() == usd0);

        // Under the floor, the share binding: six months at the least share.
        g.setVaultFloor(six, least);
        double want = g.vaultFloorWouldBuy(), cash = g.getCash(), usd = fx.getReservesUsd(), rate = fx.getRate();
        double lacks = six * fx.monthlyImports() - fx.getReserves();
        assertTrue("fixture: the order is six months at the least share, and what it lacks is past the share (" + String.format("%,.0f > %,.0f", lacks, least * cash) + ")",
                g.getVaultFloor().getMonths() == six && g.getVaultFloor().getShare() == least && lacks > least * cash);
        same("the getter is the rule on today's figures: the share of the cash", want, least * cash);
        int decided = g.getDecisions().size();
        g.buyToTheFloor();
        same("the step bought what the getter said", g.getVaultFloor().getBoughtThisMonth(), want);
        // REV-UX22 5: the order is the player's decision, recorded once when set; what it buys each month is not one.
        assertTrue("...and wrote nothing in the player's decision log: the order was the decision (" + decided + " entries, then "
                + g.getDecisions().size() + ")", g.getDecisions().size() == decided);
        same("...the treasury paid it", g.getCash(), cash - want);
        near("...and the vault took it at the rate", fx.getReservesUsd() - usd, want / rate, 1e-12);

        // Under the floor, the floor binding: three months at the most share, the vault a little under it.
        Game h = WorldMoneysCheck.town("vault-floor-near");
        for (int m = 1; m <= 3; m++) WorldMoneysCheck.play(h);
        ForeignAccounts hx = h.getForeignAccounts();
        // ...a tenth of a month's imports short, with cash enough that the share would buy four times the gap.
        double gap = hx.monthlyImports() / 10;
        double top = three * hx.monthlyImports() - hx.getReserves() - gap;
        h.setCashForTest(Math.max(0, h.getCash()) + Math.max(0, top) + 4 * gap / most);
        if (top > 0) h.buyForeignCurrency(top);
        h.setVaultFloor(three, most);
        double lack = three * hx.monthlyImports() - hx.getReserves();
        assertTrue("fixture: the vault a little under three months, less than the share would allow (" + String.format("%,.2f < %,.2f", lack, most * h.getCash()) + ")",
                lack > 0 && lack < most * h.getCash());
        double wanted = h.vaultFloorWouldBuy();
        same("the getter buys only what the vault lacks", wanted, lack);
        h.buyToTheFloor();
        same("...the step bought the full positive headroom", h.getVaultFloor().getBoughtThisMonth(), wanted);
        near("...the step brought import cover near the floor", hx.importCover(), three, 1e-9);

        // The ratio above is not the purchase premise: USD conversion and the ratio can round in different directions.
        // Preserve the actual remaining headroom, including the MA2 finding's 4.547473508864641e-13, and pay for it.
        double floor = three * hx.monthlyImports(), remainder = Math.max(0, floor - hx.getReserves());
        out.printf("   floor origin: target %.17g, vault %.17g, positive headroom %.17g, cover %.17g%n",
                floor, hx.getReserves(), remainder, hx.importCover());
        assertTrue("fixture: conversion left at most one target ULP of positive headroom", remainder <= Math.ulp(floor));
        same("the getter keeps every positive remainder after conversion", h.vaultFloorWouldBuy(), remainder);
        if (remainder > 0 && remainder <= Math.ulp(floor)) {
            double cashBefore = h.getCash(), usdBefore = hx.getReservesUsd(), rateBefore = hx.getRate();
            double monthBefore = hx.getBoughtThisMonth(), lifeBefore = h.getVaultFloor().getBoughtLife();
            double journalBefore = h.getTreasuryJournalBook().pending("Bought reserves");
            h.buyToTheFloor();
            same("the remaining positive headroom is bought in full", h.getVaultFloor().getBoughtThisMonth(), remainder);
            same("...the treasury subtracts that payment", h.getCash(), cashBefore - remainder);
            same("...the dollars take that payment at the rate", hx.getReservesUsd(), usdBefore + remainder / rateBefore);
            same("...the vault's purchase record retains it", hx.getBoughtThisMonth(), monthBefore + remainder);
            same("...the floor's lifetime record retains it", h.getVaultFloor().getBoughtLife(), lifeBefore + remainder);
            same("...the journal retains the payment", h.getTreasuryJournalBook().pending("Bought reserves"), journalBefore - remainder);
        }
        same("fixture: the town is exactly at the promised floor before the forbidden purchase", hx.getReserves(), floor);
        same("at the proved floor the getter buys exactly nothing", h.vaultFloorWouldBuy(), 0);
        double floorCash = h.getCash(), floorUsd = hx.getReservesUsd(), floorBought = hx.getBoughtThisMonth();
        double floorLife = h.getVaultFloor().getBoughtLife(), floorJournal = h.getTreasuryJournalBook().pending("Bought reserves");
        h.buyToTheFloor();
        same("a town at the floor buys nothing more", h.getVaultFloor().getBoughtThisMonth(), 0);
        same("...its cash does not move", h.getCash(), floorCash);
        same("...its dollars do not move", hx.getReservesUsd(), floorUsd);
        same("...its vault purchase record does not move", hx.getBoughtThisMonth(), floorBought);
        same("...its lifetime floor purchases do not move", h.getVaultFloor().getBoughtLife(), floorLife);
        same("...its reserve purchase journal does not move", h.getTreasuryJournalBook().pending("Bought reserves"), floorJournal);

        // Over the floor: a vault bought past six months by hand, and the order at three buys nothing.
        Game over = WorldMoneysCheck.town("vault-floor-over");
        for (int m = 1; m <= 3; m++) WorldMoneysCheck.play(over);
        ForeignAccounts ox = over.getForeignAccounts();
        double past = six * ox.monthlyImports() - ox.getReserves();
        if (past > 0) over.setCashForTest(over.getCash() + past);
        if (past > 0) over.buyForeignCurrency(past);
        over.setVaultFloor(three, most);
        assertTrue("fixture: a vault past six months of imports (" + String.format("%.2f", ox.importCover()) + "), the order at three", ox.importCover() >= six - 1e-9);
        same("over the floor the getter buys nothing", over.vaultFloorWouldBuy(), 0);
        double before = over.getCash();
        over.buyToTheFloor();
        assertTrue("...and the step buys nothing", over.getVaultFloor().getBoughtThisMonth() == 0 && over.getCash() == before);

        // Months played with the order standing: it buys within the share each month, the audit closes, and the cover rises.
        double cover0 = fx.importCover(), life0 = g.getVaultFloor().getBoughtLife();
        boolean audited = true, bought = false;
        for (int m = 0; m < 3; m++) {
            WorldMoneysCheck.play(g);
            MoneyAudit.Result r = g.getLastMoneyAudit();
            audited &= Math.abs(r.residual) <= MoneyAudit.CENT || r.relative() <= 1e-7;
            bought |= g.getVaultFloor().getBoughtThisMonth() > 0;
            out.printf("   month %d: the floor bought $%,.2fk, cover %.3f months, cash $%,.0fk%n", g.getMonth(),
                    g.getVaultFloor().getBoughtThisMonth(), fx.importCover(), g.getCash());
        }
        assertTrue("played with the order standing, it bought in the month (the treasury's reserve purchases)", bought
                && g.getVaultFloor().getBoughtLife() > life0);
        assertTrue("...and every month's audit closed", audited);

        // A reform with the order standing (REV-UX22 1): what it bought is local money, so it is in the new money, as the treasury is.
        g.buyToTheFloor();
        double factor = Denomination.FACTORS[0], month0 = g.getVaultFloor().getBoughtThisMonth(), life1 = g.getVaultFloor().getBoughtLife();
        assertTrue("fixture: the order bought this month and before, and the city reforms its currency " + String.format("%,.0f", factor) + " to 1",
                month0 > 0 && life1 > month0 && g.reformCurrencyForTest(factor));
        same("a reform puts what the order bought this month in the new money (Game.afterReform())", g.getVaultFloor().getBoughtThisMonth(),
                Game.afterReform(month0, factor));
        same("...and what it bought since the city began, so the dock never adds the old money to the new", g.getVaultFloor().getBoughtLife(),
                Game.afterReform(life1, factor));
        g.setVaultFloor(0, least);
        assertTrue("taken off, the order stands no more", !g.getVaultFloor().isOn() && g.vaultFloorWouldBuy() == 0);
        WorldMoneysCheck.play(g);
        same("...and the month buys nothing", g.getVaultFloor().getBoughtThisMonth(), 0);
        out.printf("   the cover went from %.3f to %.3f months under the order%n", cover0, fx.importCover());
    }

    static void inACity() {
        out.println("--- 7. in a city (the full file): Game hands the eight their rates; a city that never touches the mix holds only US$ ---");
        if (WorldData.locate() == null) {
            out.println("  world-1.bin not named (-D" + WorldData.PROPERTY + "=<path>) nor at " + WorldData.DATA_FILE + ": the city's section did not run");
            return;
        }
        Game g = WorldMoneysCheck.town("vault-moneys-city");
        ForeignAccounts fx = g.getForeignAccounts();
        assertTrue("fixture: before its first month the city has no moneys and only the dollar has a rate", g.getWorldMoneys() == null && !fx.hasRate(1));
        for (int m = 1; m <= 3; m++) WorldMoneysCheck.play(g);
        WorldMoneys moneys = g.getWorldMoneys();
        assertTrue("fixture: three months on, the city has the world's moneys in its month", moneys != null && moneys.month() == WorldMoneys.monthIndex(g.getMonth()));
        if (moneys == null) return;
        boolean rated = true, cross = true;
        for (int k = 0; k < WorldMoneys.EIGHT.size(); k++) {
            rated &= fx.hasRate(k);
            cross &= Math.abs(fx.getMoneyUsd(k) * moneys.rate(WorldMoneys.EIGHT.get(k)) - 1) < 1e-12;
        }
        assertTrue("the first month handed all eight their rates", rated);
        assertTrue("...each the US$ per unit, 1 / the moneys' rate of the month", cross);
        assertTrue("a city that has not touched the mix holds only US$, with no cross move and no driver", beyondTheDollar(fx) == 0 && fx.getLastVaultCrossUsd() == 0
                && fx.getLastVaultCrossDriver() == null && fx.getReserveMix() == ALL_USD && fx.getReservesUsd() > 0);
        PartnerTrade.Snapshot snap = g.getPartnerTrade();
        boolean traded = snap != null && (snap.monthTotal() > 0 || !snap.yearCells().isEmpty());
        double[] shares = fx.getTradeShares();
        double sum = Arrays.stream(shares).sum();
        assertTrue("the city's trade by money was handed (the town traded with partners: " + traded + "), shares summing to 1: " + Arrays.toString(Arrays.stream(shares).map(s -> Math.round(s * 1000) / 1000.0).toArray()),
                traded && Math.abs(sum - 1) < 1e-12);

        // A named purchase of euros, and one by the synthetic chosen mix.
        double cash = g.getCash();
        double eurBefore = fx.getHolding(1);
        double spend = Math.min(60_000, cash / 10);
        double got = g.buyForeignCurrency(spend, "EUR");
        near("a purchase of euros spends the cash it was asked", got, spend, 1e-12);
        near("...and puts spend / rate US$ of it in euros, in euros", fx.getHolding(1) - eurBefore, spend / fx.getRate() / fx.getMoneyUsd(1), 1e-9);
        assertTrue("...the other balances unchanged (still only the US$ and the euros; no gold)", fx.getHolding(0) > 0 && fx.getHolding(2) + fx.getHolding(3) + fx.getHolding(4) + fx.getHolding(5)
                + fx.getHolding(6) + fx.getHolding(7) + fx.getHolding(GOLD) == 0);
        chooseEight(fx);
        g.buyForeignCurrency(spend);
        boolean everyOne = true;
        for (int k = 0; k < WorldMoneys.EIGHT.size(); k++) everyOne &= fx.getHolding(k) > 0;
        assertTrue("a purchase by the synthetic chosen mix puts something in each of the eight, and nothing in gold, whose chosen share is zero", everyOne && fx.getHolding(GOLD) == 0);
        double usdSold = fx.getHoldingUsd(1);
        double sold = g.sellForeignCurrency(1e12, "EUR");
        near("selling the euros by name raises what they fetch, and no other balance is touched", sold, usdSold * fx.getRate(), 1e-9);
        same("...leaving none", fx.getHolding(1), 0);

        // One more month: the eight moved against each other under the vault.
        double rateBefore = fx.getRate();
        WorldMoneysCheck.play(g);
        double v1 = fx.getReservesUsd(), crossMove = fx.getLastVaultCrossUsd();
        assertTrue("fixture: the vault held seven moneys through the month, and they moved against each other", crossMove != 0 && fx.getLastVaultCrossDriver() != null);
        near("the month's revaluation in local money is the dollars at the rate's move plus the cross move at the last rate", fx.getLastVaultRevaluation(),
                v1 * (fx.getRate() - rateBefore) + crossMove * rateBefore, 1e-9);
        out.printf("   the cross move %+,.3f, driven by %s (%+.2f%% against the dollar); the revaluation in local money %+,.3f%n", crossMove,
                fx.getLastVaultCrossDriver().code(), 100 * fx.getLastVaultCrossDriver().move(), fx.getLastVaultRevaluation());
    }

    /* =====================================================================
       8. GOLD, THE NINTH
       ===================================================================== */

    static void goldTheNinth() {
        out.println("--- 8. gold, the ninth: a purchase into \"XAU\" holds its US$ over the price; the trade's mix puts nothing in it; a chosen share does ---");
        final double usd = 1_000, price = OLD_PRICE;
        assertTrue("fixture: the vault keeps " + ForeignAccounts.MONEYS + " moneys, the eight and gold last, gold's code \"XAU\" (ISO 4217's troy ounce)",
                ForeignAccounts.MONEYS == WorldMoneys.EIGHT.size() + 1 && GOLD == WorldMoneys.EIGHT.size() && ForeignAccounts.CODES.size() == ForeignAccounts.MONEYS
                        && ForeignAccounts.CODES.subList(0, GOLD).equals(WorldMoneys.EIGHT) && "XAU".equals(ForeignAccounts.codeOf(GOLD)) && ForeignAccounts.moneyIndex("XAU") == GOLD
                        && ForeignAccounts.codeOf(-1) == null && ForeignAccounts.codeOf(ForeignAccounts.MONEYS) == null && ForeignAccounts.moneyIndex(null) == -1);
        assertTrue("...with a name, a plural and a mark of its own (\"XAU \", as the franc's is \"CHF \")",
                ForeignAccounts.MONEY_NAME.length == ForeignAccounts.MONEYS && ForeignAccounts.MONEY_PLURAL.length == ForeignAccounts.MONEYS && ForeignAccounts.MONEY_MARK.length == ForeignAccounts.MONEYS
                        && "XAU ".equals(ForeignAccounts.MONEY_MARK[GOLD]));

        ForeignAccounts fx = ratedWithGold();
        assertTrue("fixture: gold has a rate, its price an ounce, and the vault holds none", fx.hasRate(GOLD) && fx.getMoneyUsd(GOLD) == price && fx.getHolding(GOLD) == 0);
        fx.buyReserves(usd, "USD");
        fx.buyReserves(usd, "XAU");
        near("a purchase of 1,000 into \"XAU\" holds 1,000 over the price, in ounces", fx.getHolding(GOLD), usd / price, 1e-12);
        near("...worth, at the price, the 1,000 it cost: getHoldingUsd is the ounces times the price", fx.getHoldingUsd(GOLD), fx.getHolding(GOLD) * price, 1e-12);
        near("...and getReservesUsd includes it: the 1,000 in dollars and the 1,000 in gold", fx.getReservesUsd(), 2 * usd, 1e-12);
        assertTrue("...and nothing else was bought: the dollars are what they were and the euro holds none", fx.getHolding(0) == usd && beyondTheDollar(fx) == fx.getHolding(GOLD));

        ForeignAccounts dollars = ratedWithGold();
        dollars.buyReserves(usd);
        assertTrue("under the default mix (ALL_USD) a purchase is dollars alone: gold, with a rate, holds nothing", dollars.getReserveMix() == ALL_USD && dollars.hasRate(GOLD)
                && dollars.getHolding(0) == usd && beyondTheDollar(dollars) == 0 && Arrays.equals(dollars.mixShares(), allUsd()));

        ForeignAccounts mixed = ratedWithGold();
        chooseEight(mixed);
        mixed.buyReserves(usd);
        assertTrue("under CHOSEN a zero gold share buys no gold, though gold has a rate", mixed.hasRate(GOLD) && mixed.getHolding(GOLD) == 0 && mixed.mixShares()[GOLD] == 0);
        near("...the eight take the whole 1,000", mixed.getReservesUsd(), usd, 1e-12);

        ForeignAccounts trade = ratedWithGold();
        trade.setTradeShares(new double[] {3, 2, 1, 0, 4, 0, 0, 0});
        trade.setReserveMix(MATCH_TRADE);
        trade.buyReserves(usd);
        assertTrue("under MATCH_TRADE (the eight's trade shares, as Game hands them: no nation trades in gold) a purchase puts nothing in gold", trade.hasRate(GOLD) && trade.getHolding(GOLD) == 0
                && trade.mixShares()[GOLD] == 0);
        near("...the eight take the whole 1,000", trade.getReservesUsd(), usd, 1e-12);

        ForeignAccounts chose = ratedWithGold();
        double[] mine = new double[ForeignAccounts.MONEYS];
        mine[0] = .60;
        mine[1] = .10;
        mine[GOLD] = .30;
        chose.setReserveMix(CHOSEN);
        chose.setChosenShares(mine);
        chose.buyReserves(usd);
        near("under CHOSEN a 30% share of gold puts 30% of a purchase in gold: 300 over the price, in ounces", chose.getHolding(GOLD), usd * mine[GOLD] / price, 1e-12);
        assertTrue("...the dollars their 60% and the euros their 10%, in euros",
                Math.abs(chose.getHolding(0) - usd * mine[0]) <= 1e-12 * usd && Math.abs(chose.getHolding(1) - usd * mine[1] / R[1]) <= 1e-12 * usd);
        near("...the chosen shares, gold's among them, sum to 1", Arrays.stream(chose.getChosenShares()).sum(), 1, 1e-12);
        chose.shiftChosen(GOLD, .05);
        near("a five-point step on gold moves its share to 35%", chose.getChosenShares()[GOLD], mine[GOLD] + .05, 1e-12);
        near("...the others give the points in proportion, so the shares still sum to 1", Arrays.stream(chose.getChosenShares()).sum(), 1, 1e-12);

        ForeignAccounts never = rated();
        assertTrue("fixture: gold was never handed a price (an array of the eight hands none): no rate, no price", !never.hasRate(GOLD) && Double.isNaN(never.getMoneyUsd(GOLD)));
        never.buyReserves(usd, "XAU");
        same("a purchase into \"XAU\" with no gold price this month goes to the US$", never.getHolding(0), usd);
        assertTrue("...and gold holds nothing", never.getHolding(GOLD) == 0);
        ForeignAccounts lapsed = ratedWithGold();
        lapsed.setMoneyRates(withGold(Double.NaN));
        lapsed.setReserveMix(CHOSEN);
        lapsed.setChosenShares(mine);
        lapsed.buyReserves(usd);
        assertTrue("a gold price that is no number takes gold's rate away, so a chosen share of it buys nothing in gold", !lapsed.hasRate(GOLD) && lapsed.getHolding(GOLD) == 0);
        near("...the dollars take gold's share with their own (60% and 30%)", lapsed.getHolding(0), usd * (mine[0] + mine[GOLD]), 1e-12);
    }

    /* =====================================================================
       9. GOLD EARNS NOTHING
       ===================================================================== */

    static void goldEarnsNothing() {
        out.println("--- 9. gold earns nothing: a rate at every index, gold's included, leaves its balance as it was, and the yield is struck on the others ---");
        final double usd = 1_000, annual = .06;
        ForeignAccounts fx = ratedWithGold();
        fx.buyReserves(usd, "USD");
        fx.buyReserves(usd, "EUR");
        fx.buyReserves(usd, "XAU");
        double ounces = fx.getHolding(GOLD), dollars = fx.getHolding(0), euros = fx.getHolding(1);
        double[] everyone = new double[ForeignAccounts.MONEYS];
        Arrays.fill(everyone, annual);
        fx.earnVaultInterest(everyone);
        same("a finite rate (6%) handed at every index, gold's too, leaves gold's balance exactly as it was", fx.getHolding(GOLD), ounces);
        near("...while the dollars earned a twelfth of it", fx.getHolding(0), dollars * (1 + annual / 12), 1e-12);
        near("...and the euros theirs, in euros", fx.getHolding(1), euros * (1 + annual / 12), 1e-12);
        near("the month's interest is the dollars' and the euros' alone: 2 x 1,000 x 6% / 12", fx.getVaultInterestUsd(), 2 * usd * annual / 12, 1e-12);
        near("the yield is struck on the earning balances, gold left out: the 6% they earned, not the 4% of all three", fx.getVaultYield(), annual, 1e-12);
        assertTrue("gold is never the money that earned most", fx.getVaultInterestDriver() != GOLD);

        ForeignAccounts alone = ratedWithGold();
        alone.buyReserves(usd, "XAU");
        double held = alone.getHolding(GOLD);
        alone.earnVaultInterest(everyone);
        same("a vault of gold alone, at a rate of 6% at every index, holds the ounces it held", alone.getHolding(GOLD), held);
        assertTrue("...it earned nothing: no interest, no driver, no yield", alone.getVaultInterestUsd() == 0 && alone.getVaultInterestDriver() == -1 && alone.getVaultYield() == 0);
        double[] below = new double[ForeignAccounts.MONEYS];
        Arrays.fill(below, -.5);
        alone.earnVaultInterest(below);
        same("...and a rate of -50% at every index takes none of it either", alone.getHolding(GOLD), held);
    }

    /* =====================================================================
       10. GOLD IS REVALUED
       ===================================================================== */

    static void goldIsRevalued() {
        out.println("--- 10. gold is revalued as the others are: a new price moves the cross revaluation by ounces x the change; a named sale of it comes from gold alone ---");
        final double usd = 1_000;
        ForeignAccounts fx = ratedWithGold();
        fx.buyReserves(usd, "XAU");
        fx.buyReserves(usd, "EUR");
        fx.revalueVault();
        double ounces = fx.getHolding(GOLD);
        fx.setMoneyRates(withGold(NEW_PRICE));
        near("a new gold price handed (the statute's 1900 par to Proclamation 2072's) moves the cross revaluation by ounces x (new - old), the euro unmoved",
                fx.getLastVaultCrossUsd(), ounces * (NEW_PRICE - OLD_PRICE), 1e-12);
        ForeignAccounts.CrossDriver driver = fx.getLastVaultCrossDriver();
        assertTrue("...gold moved most, so the driver's code is \"XAU\" and its index gold's", driver != null && "XAU".equals(driver.code()) && driver.index() == GOLD);
        near("...its move against the US$ is the price's own, new over old less one (a rise is +)", driver == null ? 0 : driver.move(), NEW_PRICE / OLD_PRICE - 1, 1e-12);
        near("...and the vault is worth the gold at the new price and the euros at theirs", fx.getReservesUsd(), ounces * NEW_PRICE + fx.getHolding(1) * R[1], 1e-12);

        ForeignAccounts euroFirst = ratedWithGold();
        euroFirst.buyReserves(usd, "XAU");
        euroFirst.buyReserves(usd, "EUR");
        euroFirst.revalueVault();
        double euros = euroFirst.getHolding(1), gold = euroFirst.getHolding(GOLD);
        double[] mixed = withGold(OLD_PRICE * 1.001);
        mixed[1] = R[1] * .9;
        euroFirst.setMoneyRates(mixed);
        near("gold up 0.1% and the euro down 10%: the cross move is both moves, summed", euroFirst.getLastVaultCrossUsd(), gold * (mixed[GOLD] - OLD_PRICE) + euros * (mixed[1] - R[1]), 1e-12);
        driver = euroFirst.getLastVaultCrossDriver();
        assertTrue("...and the driver is the euro, which moved the more in US$: gold is the driver only when it is the money that moved most", driver != null && "EUR".equals(driver.code()) && driver.index() == 1);

        ForeignAccounts sale = ratedWithGold();
        sale.buyReserves(usd, "USD");
        sale.buyReserves(usd, "EUR");
        sale.buyReserves(usd, "XAU");
        double dollarsHeld = sale.getHolding(0), eurosHeld = sale.getHolding(1), goldHeld = sale.getHolding(GOLD);
        double half = .5 * sale.getHoldingUsd(GOLD) * sale.getRate();
        near("a named sale of half of gold's worth raises that", sale.sellReserves(half, "XAU"), half, 1e-12);
        near("...from gold alone: half its ounces go", sale.getHolding(GOLD), goldHeld / 2, 1e-12);
        assertTrue("...the dollars and the euros untouched", sale.getHolding(0) == dollarsHeld && sale.getHolding(1) == eurosHeld);
        near("a named sale of more than gold holds raises what it held: the other half", sale.sellReserves(1e12, "XAU"), half, 1e-9);
        same("...clamped at what gold holds, leaving none", sale.getHolding(GOLD), 0);
        assertTrue("...with the dollars and the euros still untouched", sale.getHolding(0) == dollarsHeld && sale.getHolding(1) == eurosHeld);
        same("a named sale of gold when the vault holds none raises nothing", sale.sellReserves(usd, "XAU"), 0);

        ForeignAccounts largest = ratedWithGold();
        largest.buyReserves(usd, "USD");
        largest.buyReserves(5 * usd, "XAU");
        largest.sellReserves(2 * usd * largest.getRate());
        near("an unnamed sale takes from the largest holding by worth, gold included: 2,000 off gold's 5,000", largest.getHoldingUsd(GOLD), 3 * usd, 1e-12);
        same("...and none from the dollars", largest.getHolding(0), usd);
    }

    /* =====================================================================
       11. THE SAVE, WITH GOLD
       ===================================================================== */

    static void theSaveWithGold() {
        out.println("--- 11. the save with gold: slots 149-151 are its balance, its price and its chosen share; a save without them holds no gold; gold anchors no peg ---");
        ForeignAccounts a = ratedWithGold();
        a.buyReserves(10_000, "USD");
        a.buyReserves(8_000, "EUR");
        a.buyReserves(6_000, "GBP");
        a.buyReserves(5_000, "XAU");
        a.revalueVault();
        a.setReserveMix(CHOSEN);
        a.setChosenShares(new double[] {.4, .3, 0, .3, 0, 0, 0, 0});
        double[] month2 = withGold(NEW_PRICE);
        month2[1] = 1.04;
        a.setMoneyRates(month2);
        a.pinRate(1.2);
        a.revalueVault();
        assertTrue("fixture: a vault in four moneys, gold among them, at a price that has moved, with a chosen mix of the eight and none of it in gold",
                a.getHolding(GOLD) > 0 && a.getMoneyUsd(GOLD) == NEW_PRICE && a.getLastVaultCrossDriver() != null && a.getChosenShares()[GOLD] == 0);

        // A save from before GD2: the array cut where it ended (slot 148, the peg's anchor).
        double[] full = a.toSaveArray();
        double[] chosenWas = a.getChosenShares();
        ForeignAccounts old = new ForeignAccounts();
        double[] preGold = Arrays.copyOf(full, PRE_GD2_SLOTS);
        assertTrue("fixture: the pre-GD2 save has exactly PRE_GD2_SLOTS slots, ending before gold's balance", preGold.length == PRE_GD2_SLOTS);
        old.restore(preGold);
        assertTrue("an array cut to " + preGold.length + " slots, as it was before gold, loads with no gold, no gold rate and a chosen share of 0",
                old.getHolding(GOLD) == 0 && !old.hasRate(GOLD) && Double.isNaN(old.getMoneyUsd(GOLD)) && old.getChosenShares()[GOLD] == 0);
        boolean eight = true;
        for (int k = 0; k < WorldMoneys.EIGHT.size(); k++)
            eight &= Double.compare(old.getHolding(k), a.getHolding(k)) == 0 && old.hasRate(k) == a.hasRate(k) && Double.compare(old.getMoneyUsd(k), a.getMoneyUsd(k)) == 0;
        assertTrue("...and the eight's balances and rates as they were", eight);
        assertTrue("...the chosen shares as they were, to the bit", Arrays.equals(old.getChosenShares(), chosenWas));
        old.setMoneyRates(month2);
        assertTrue("...and the next month's hand gives it a gold rate, with still no gold held", old.hasRate(GOLD) && old.getMoneyUsd(GOLD) == NEW_PRICE && old.getHolding(GOLD) == 0);

        // The array with gold.
        a.setChosenShares(new double[] {.3, .2, 0, .2, 0, 0, 0, 0, .3});
        double[] saved = a.toSaveArray();
        assertTrue("the array runs through Canada's dated gold state, gold's three (149-151, GD2) and the mint's four (152-155, GD3) and Canada's episode and exit (156-157, R0f) and the gold's last break (158, FB14) after the peg's anchor in 148 (" + saved.length + " slots)", saved.length == SLOTS);
        same("slot 149 is gold's balance, in thousands of ounces", saved[149], a.getHolding(GOLD));
        same("slot 150 is gold's price, US$ an ounce", saved[150], NEW_PRICE);
        same("slot 151 is gold's chosen share", saved[151], a.getChosenShares()[GOLD]);
        assertTrue("...which is a share of 30%", Math.abs(saved[151] - .3) < 1e-12);
        ForeignAccounts b = new ForeignAccounts();
        b.restore(saved);
        assertTrue("restored, every slot reads back to the bit", sameArray(b.toSaveArray(), saved));
        assertTrue("...gold's balance, price and chosen share the same to the bit, and the rate there", Double.compare(b.getHolding(GOLD), a.getHolding(GOLD)) == 0
                && Double.compare(b.getMoneyUsd(GOLD), a.getMoneyUsd(GOLD)) == 0 && Double.compare(b.getChosenShares()[GOLD], a.getChosenShares()[GOLD]) == 0 && b.hasRate(GOLD));
        same("...the vault's worth, gold's among it", b.getReservesUsd(), a.getReservesUsd());
        assertTrue("...and the shares in force, gold's 30% among them", sameArray(b.mixShares(), a.mixShares()) && b.mixShares()[GOLD] > 0);
        for (ForeignAccounts fx : new ForeignAccounts[] {a, b}) fx.setMoneyRates(withGold(OLD_PRICE));
        same("the next month's gold price revalues both the same, to the bit", b.getLastVaultCrossUsd(), a.getLastVaultCrossUsd());

        double[] unpriced = saved.clone();
        unpriced[150] = 0;
        ForeignAccounts empty = new ForeignAccounts();
        empty.restore(unpriced);
        assertTrue("a saved gold balance with no price to value it at reads empty, and has no rate, as the eight's do", empty.getHolding(GOLD) == 0 && !empty.hasRate(GOLD));

        // Gold anchors no peg.
        a.setPegAnchor(GOLD);
        assertTrue("setPegAnchor(GOLD) is refused, gold though it has a rate: the anchor stays the US$", a.hasRate(GOLD) && a.getPegAnchor() == 0);
        a.setPegAnchor(1);
        assertTrue("...while the euro, with a rate, can still anchor one", a.getPegAnchor() == 1);
        double[] goldAnchor = saved.clone();
        goldAnchor[148] = GOLD;
        ForeignAccounts g148 = new ForeignAccounts();
        g148.restore(goldAnchor);
        assertTrue("a saved slot 148 of " + GOLD + ", gold's index, reads the US$: the anchor is one of the eight, though gold's price and balance load", g148.getPegAnchor() == 0
                && g148.hasRate(GOLD) && Double.compare(g148.getHolding(GOLD), a.getHolding(GOLD)) == 0);
    }

    /* =====================================================================
       12. GOLD IN A CITY
       ===================================================================== */

    static void goldInACity() {
        out.println("--- 12. gold in a city (the full file): Game hands the vault gold's price at the month the moneys stand in; a default city holds none; the debt writes no paper in it ---");
        if (WorldData.locate() == null) {
            out.println("  world-1.bin not named (-D" + WorldData.PROPERTY + "=<path>) nor at " + WorldData.DATA_FILE + ": the city's section did not run");
            return;
        }
        Game g = WorldMoneysCheck.town("vault-moneys-gold-city");
        ForeignAccounts fx = g.getForeignAccounts();
        assertTrue("fixture: before its first month the city has no world moneys, so gold has no rate and no move", g.getWorldMoneys() == null && !fx.hasRate(GOLD) && Double.isNaN(g.getGoldMove()));
        GoldPrice price = new GoldPrice(g.getNations());
        assertTrue("the city's gold price is the nations' GoldPrice, and a month before the calendar's first has none", Double.compare(g.goldUsdPerOunce(0), price.usdPerOunce(0)) == 0
                && Double.isNaN(g.goldUsdPerOunce(-1)));
        boolean month = true, rated = true, priced = true, none = true, moved = true;
        int last = -1;
        for (int m = 1; m <= 3; m++) {
            WorldMoneysCheck.play(g);
            int at = g.getWorldMoneys().month();   // the month the moneys stand in: WorldMoneys.monthIndex of the game's month, GoldPrice's own index
            last = at;
            month &= at == WorldMoneys.monthIndex(g.getMonth());
            rated &= fx.hasRate(GOLD);
            priced &= Double.compare(fx.getMoneyUsd(GOLD), price.usdPerOunce(at)) == 0;
            none &= fx.getHolding(GOLD) == 0;
            moved &= at < 1 || Double.compare(g.getGoldMove(), price.usdPerOunce(at) / price.usdPerOunce(at - 1) - 1) == 0;
        }
        assertTrue("fixture: the moneys stood in the game's month (index " + last + ") each month", month);
        assertTrue("after each month the vault has a gold rate", rated);
        assertTrue("...which is new GoldPrice(nations).usdPerOunce(that month), to the bit (US$" + String.format("%.4f", fx.getMoneyUsd(GOLD)) + " an ounce)", priced);
        assertTrue("...and Game's move for gold is that price over last month's, less one", moved);
        assertTrue("a default city (ALL_USD) holds no gold through its months", fx.getReserveMix() == ALL_USD && none && fx.getReservesUsd() > 0);
        assertTrue("the debt offers no paper in \"XAU\": the city's paper is written in the eight", !g.getDebtManager().offers("XAU") && g.getDebtManager().offers("EUR"));

        double spend = Math.min(60_000, g.getCash() / 10);
        double got = g.buyForeignCurrency(spend, "XAU");
        near("a purchase of gold by name spends the cash it was asked", got, spend, 1e-12);
        near("...and puts spend / rate / price in ounces in the vault", fx.getHolding(GOLD), spend / fx.getRate() / fx.getMoneyUsd(GOLD), 1e-9);
        assertTrue("...and no other balance beyond the US$ (the city holds US$ and gold)", fx.getHolding(0) > 0 && beyondTheDollar(fx) == fx.getHolding(GOLD));
    }
}
