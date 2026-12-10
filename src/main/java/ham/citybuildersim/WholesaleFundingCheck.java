package ham.citybuildersim;

import java.io.PrintStream;
import java.util.Arrays;

/**
 * The bank's own wholesale spread, a twelve-month ladder and a market closed to an insolvent bank (BFW1), and the
 * increment on the window's overdue principal (BWP1).
 * WHY: on main a bank at 0.4% capital against a 10.5% target paid foreign lenders the sovereign's rate, as one over its
 * target did; the whole stock repriced at each month's quote; and a bank in resolution was lent whatever it asked. The window's
 * principal its reserves could not take back (CentralBank.getWindowDeferred()) paid the base rate and nothing for being
 * overdue. What this has to prove:
 *
 *   1. The spread: none at or over the capital target; WHOLESALE_CAPITAL_SPREAD a point at three thinner levels, rising
 *      as capital thins; the whole target's worth at no capital and no more under it; the offer is the quote and the
 *      spread; the funds-transfer price moves by the spread times the foreign share.
 *   2. The ladder, the market open: a stock lent from nothing is locked at the offer; a month later a twelfth rolls at
 *      the new offer and the rest keeps its rate; new money is struck at the offer; a repayment under the twelfth
 *      reprices only the rest, one over it leaves the rate; a second settle in a month rolls nothing again; each month's
 *      foreign bill is the opening stock at the opening locked rate over twelve.
 *   3. Closure, for a bank insolvent and a bank in resolution: asking for more, the stock does not rise, the refused rise
 *      is counted and none is lent; the stock still falls when the need falls; the stayed stock's interest is still
 *      charged; the window is asked for what the market refused, up to its credit limit; a recapitalised bank borrows
 *      again at the offer.
 *   4. Conservation through opening, refinancing, repayment and closure: the gross pool moves by the declared flows to
 *      a cent, and nothing owed is erased.
 *   5. The overdue principal: its increment is the principal times WINDOW_ARREARS_PENALTY over twelve, added once to the
 *      bill, its base rate booked once; the central bank's interest is the bank's bill; partial repayment lowers the next
 *      month's increment, full repayment ends it; none is charged in the month a settle first defers principal, nor in
 *      resolution; repayment stays within reserves; the pool and M0 close.
 *   6. Saved: the funding array round-trips to the bit and an old seven-number one reads its rate as quote and locked
 *      rate; the month's lines carry the increment as their last number; a played city saved and loaded runs on as
 *      the unsaved city does.
 *   7. A played city: 120 months of the same seed, the money audit closes each month and each month's foreign bill is the
 *      closing stock at the closing locked rate over twelve; the ladder's figures are printed for the notes.
 */
public final class WholesaleFundingCheck {
    static int fails, checks;
    static final PrintStream out = System.out;

    static void check(String label, boolean ok) {
        checks++;
        if (!ok) fails++;
        out.printf("%-110s %s%n", label, ok ? "OK" : "FAIL");
    }

    /** Dollar figures agree to the cent when they differ by no more than this. */
    static final double CENT = MoneyAudit.CENT;
    /** Rates and ratios agree when they differ by no more than this. */
    static final double EPS = 1e-12;
    /** The months in a year, over which a yearly rate is billed. */
    static final int MONTHS_A_YEAR = 12;
    /** The loan book of the bare bank every fixture borrows against, in dollars. */
    static final double LOANS = 1_000_000;
    /** The policy rate the window's bill is struck at. */
    static final double POLICY = .10;
    /** The capital the ladder's bank holds, as a share of its target: thin enough that the spread is open, solvent. */
    static final double LADDER_SHARE = .5;
    /** The capital the spread is read at over the target, as a share of it. */
    static final double OVER_SHARE = 1.5;
    /** The capital shares the spread is read at under the target, thickest first. */
    static final double[] THINNER = {.75, .5, .25};
    /** The capital shares, under nothing, that cost the whole target's worth and no more. */
    static final double[] BELOW_NOTHING = {-.5, -5};
    /** The foreign lenders' quote in each month of a fixture, a new one every month. */
    static final double[] QUOTES = {.06, .08, .05, .07, .09, .04, .12, .10, .03};
    /** The new money asked in a fixture's month, as a share of its loan book. */
    static final double NEW_SHARE = .005;
    /** The new money asked of a second settle in a month, as a share of its loan book. */
    static final double LATE_SHARE = .002;
    /** What a bank is short of nothing by when its capital is gone, as a share of its loan book. */
    static final double SHORTFALL_SHARE = .02;
    /** The share of its stock a closed bank repays in the month its need falls. */
    static final double REPAID_SHARE = .25;
    /** The share of the maturing twelfth a small repayment is. */
    static final double SMALL_REPAYMENT = .5;
    /** The share of what is asked, or of what the window holds, that the window's limit is set to, so that it binds. */
    static final double LIMIT_SHARE = .5;
    /** The share of its stock a bank repays in the conservation fixture's repayment month. */
    static final double CONSERVED_REPAYMENT = .05;
    /** What the window's first-deferral fixture borrows past its deposits, in dollars: the need BankRulesCheck.deferredWindow starts from. */
    static final double FIXTURE_NEED = 100;
    /** The number of maturing twelfths a large repayment is. */
    static final double LARGE_REPAYMENT = 2.5;
    /** The loan book a recapitalised bank is carried by, as a multiple of the one it was thin on. */
    static final double RECAPITALISED_BOOK = 3;
    /** The foreign share of the funds-transfer price's fixture. */
    static final double FOREIGN_SHARE = .4;
    /** Of what the central bank holds in reserves a partial repayment leaves, the share the fixture hands it: a quarter of the principal. */
    static final double PARTIAL_SHARE = .25;
    /** The seed of the played city, and of the city saved. */
    static final int SEED = 22;
    /** The months the played city runs. */
    static final int MONTHS = 120;
    /** The most months the saved city is played before its books are read, looking for a stock and a window together. */
    static final int SAVE_MONTHS = 120;

    static boolean near(double a, double b, double tolerance) { return Math.abs(a - b) <= tolerance; }

    /** A bare bank with a loan book and capital at the given share of its target, no deposits: it owes the rest. */
    static Bank thin(double shareOfTarget) {
        Bank b = new Bank();
        b.refresh(1, 0, 0, LOANS, 0, 0);
        b.setCash(-LOANS * (1 - shareOfTarget * b.capitalTarget()));
        return b;
    }

    /** The central bank beside a bare bank as Game wires them: its capacity the bank's credit limit, its claim and its interest due the bank's to read. */
    static CentralBank windowFor(Bank b) {
        CentralBank cb = new CentralBank();
        cb.startMonth();
        cb.setWindowCapacity(b::windowCreditLimit);
        b.setSettledWindow(cb::getAdvancesToBank);
        b.setWindowInterestDue(cb::getWindowInterestDue);
        return cb;
    }

    /** What the bank's funding is, gross: its cash, the window's advance and the foreign stock. */
    static double pool(Bank b, CentralBank cb) { return b.getCash() + cb.getAdvancesToBank() + b.getForeignWholesale(); }

    /** The change in that pool a month declares (BankRulesCheck.windowInterestLaw's own line), from a month's flows. */
    static double declared(Bank b, CentralBank cb) {
        return cb.getAdvancedToBank() - cb.getRepaidByBank() - cb.getWindowInterestCollected() + cb.getInterestOnReserves()
                + b.getForeignWholesaleIn() - b.getForeignWholesaleOut() - b.getForeignFundingCost() - b.depositInterest()
                + b.getPlacementIncome();
    }

    /** The change in M0 the same month declares: advances and interest paid on reserves made it, repayments and interest collected destroyed it. */
    static double m0Declared(CentralBank cb) {
        return cb.getAdvancedToBank() + cb.getInterestOnReserves() - cb.getRepaidByBank() - cb.getWindowInterestCollected();
    }

    /* ------------------------------------ 1 ------------------------------------ */

    static void spread() {
        out.println("--- 1. the spread: what its own thin capital adds to the quote ---");
        double target = new Bank().capitalTarget();
        Bank half = thin(LADDER_SHARE);
        check("fixture: a bare bank carries the capital ratio the fixture set under a positive target, and its market is open",
                target > 0 && near(half.equity() / half.getWeightedBook(), LADDER_SHARE * target, 1e-9) && half.wholesaleMarketOpen());
        check("at its capital target the spread is nothing (to the rounding of the fixture)",
                thin(1).wholesaleSpread() >= 0 && thin(1).wholesaleSpread() <= EPS);
        check("over its capital target the spread is nothing", thin(OVER_SHARE).wholesaleSpread() == 0);
        double previous = 0;
        boolean rising = true;
        for (double share : THINNER) {
            Bank b = thin(share);
            double gap = b.capitalTarget() - b.equity() / b.getWeightedBook();
            check(String.format("at %.0f%% of its target the spread is WHOLESALE_CAPITAL_SPREAD times the %.5f its capital stands under it", share * 100, gap),
                    gap > 0 && near(b.wholesaleSpread(), Bank.WHOLESALE_CAPITAL_SPREAD * gap, EPS));
            rising &= b.wholesaleSpread() > previous;
            previous = b.wholesaleSpread();
        }
        check("the spread rises as the capital thins", rising);
        double whole = Bank.WHOLESALE_CAPITAL_SPREAD * target;
        check("at no capital the spread is the whole target's worth", near(thin(0).wholesaleSpread(), whole, EPS));
        for (double share : BELOW_NOTHING) {
            Bank b = thin(share);
            check(String.format("at negative capital (%.1f of the target) it is the whole target's worth and no more", share),
                    b.equity() < 0 && near(b.wholesaleSpread(), whole, EPS) && b.wholesaleSpread() <= whole + EPS);
        }
        Bank offered = thin(LADDER_SHARE);
        offered.setForeignFundingRate(QUOTES[0]);
        check("the offer is the quote and the spread: setForeignFundingRate sets the quote, not the stock's rate",
                offered.getForeignQuote() == QUOTES[0] && offered.wholesaleOffer() == QUOTES[0] + offered.wholesaleSpread()
                        && offered.wholesaleOffer() > QUOTES[0] && offered.getForeignFundingRate() != QUOTES[0]);
        Bank thick = thin(OVER_SHARE);
        thick.setForeignFundingRate(QUOTES[0]);
        check("a bank over its target is offered the quote itself", thick.wholesaleOffer() == QUOTES[0]);

        double[] saved = {0, 0, 0, 0, 0, QUOTES[0], FOREIGN_SHARE, QUOTES[0], 0};
        Bank priced = thin(LADDER_SHARE), cheap = thin(OVER_SHARE);
        priced.restoreFunding(saved);
        cheap.restoreFunding(saved);
        double moved = priced.fundsTransferPrice(POLICY, MONTHS_A_YEAR) - cheap.fundsTransferPrice(POLICY, MONTHS_A_YEAR);
        check("the funds-transfer price moves by the spread times the foreign share when the spread opens",
                priced.foreignShare() == FOREIGN_SHARE && cheap.wholesaleSpread() == 0 && moved > 0
                        && near(moved, priced.wholesaleSpread() * priced.foreignShare(), EPS));
    }

    /* ------------------------------------ 2 ------------------------------------ */

    static void ladder() {
        out.println("--- 2. the ladder: a twelfth falls due each month, and only it is struck again ---");
        double term = Bank.WHOLESALE_TERM_MONTHS;
        Bank b = thin(LADDER_SHARE);
        b.setForeignFundingRate(QUOTES[0]);
        b.startMonth();
        double need = b.wholesaleFunding(), offer = b.wholesaleOffer();
        check("fixture: the market is open, a spread stands over the quote, and there is a need to fund",
                b.wholesaleMarketOpen() && b.wholesaleSpread() > 0 && need > 0 && offer > QUOTES[0]);
        b.settleForeignFunding(0);
        check("opening: a stock lent from nothing is the whole need, locked at the offer and not the quote",
                b.getForeignWholesale() == need && b.getForeignWholesaleIn() == need && b.getForeignWholesaleOut() == 0
                        && b.getForeignFundingRate() == offer && b.getForeignFundingRate() != QUOTES[0]);

        // A month later the twelfth rolls at the new quote and its spread.
        double stock = b.getForeignWholesale(), locked = b.getForeignFundingRate();
        b.startMonth();
        b.setForeignFundingRate(QUOTES[1]);
        offer = QUOTES[1] + b.wholesaleSpread();
        b.settleForeignFunding(0);
        double want = ((stock - stock / term) * locked + (stock / term) * offer) / stock;
        check("a month later the maturing twelfth rolls: eleven twelfths stay at the old rate, one is struck at the new offer",
                near(b.getForeignFundingRate(), want, EPS) && b.getForeignWholesale() == stock
                        && b.getForeignWholesaleIn() == 0 && b.getForeignWholesaleOut() == 0);
        check("...so the new offer moves the stock's rate a twelfth of the way to it, and no further",
                near(b.getForeignFundingRate() - locked, (offer - locked) / term, EPS));

        // New money on top is struck at the offer, with the twelfth.
        locked = b.getForeignFundingRate();
        stock = b.getForeignWholesale();
        double lent = LOANS * NEW_SHARE;
        b.startMonth();
        b.setForeignFundingRate(QUOTES[2]);
        b.setCash(b.getCash() - lent);
        offer = QUOTES[2] + b.wholesaleSpread();
        double target = b.wholesaleFunding(), kept = stock - stock / term;
        b.settleForeignFunding(0);
        want = (kept * locked + (target - kept) * offer) / target;
        check("new money on top is struck at the offer with the maturing twelfth, the eleven twelfths at their rate",
                near(b.getForeignFundingRate(), want, EPS) && b.getForeignWholesale() == target
                        && near(b.getForeignWholesaleIn(), lent, CENT) && b.getForeignWholesaleOut() == 0);

        // A repayment smaller than the twelfth reprices only the rest of it.
        locked = b.getForeignFundingRate();
        stock = b.getForeignWholesale();
        double repaid = stock / term * SMALL_REPAYMENT;
        b.startMonth();
        b.setForeignFundingRate(QUOTES[3]);
        b.setCash(b.getCash() + repaid);
        offer = QUOTES[3] + b.wholesaleSpread();
        target = b.wholesaleFunding();
        kept = stock - stock / term;
        b.settleForeignFunding(0);
        want = (kept * locked + (target - kept) * offer) / target;
        check("a repayment smaller than the twelfth leaves the kept eleven twelfths' rate and reprices only the rest",
                target > kept && near(b.getForeignFundingRate(), want, EPS) && near(b.getForeignWholesale(), stock - repaid, CENT)
                        && near(b.getForeignWholesaleOut(), repaid, CENT) && b.getForeignWholesaleIn() == 0);

        // A repayment larger than the twelfth takes the whole of it and leaves the rate.
        locked = b.getForeignFundingRate();
        stock = b.getForeignWholesale();
        repaid = stock / term * LARGE_REPAYMENT;
        b.startMonth();
        b.setForeignFundingRate(QUOTES[4]);
        b.setCash(b.getCash() + repaid);
        b.settleForeignFunding(0);
        check("a repayment larger than the twelfth leaves the locked rate where it was, and the stock down by all of it",
                b.getForeignFundingRate() == locked && near(b.getForeignWholesale(), stock - repaid, CENT)
                        && near(b.getForeignWholesaleOut(), repaid, CENT) && b.getForeignWholesaleIn() == 0);

        // A second settle in the same month rolls nothing again.
        locked = b.getForeignFundingRate();
        stock = b.getForeignWholesale();
        b.startMonth();
        b.setForeignFundingRate(QUOTES[5]);
        offer = QUOTES[5] + b.wholesaleSpread();
        b.settleForeignFunding(0);
        double firstRoll = b.getForeignFundingRate();
        want = ((stock - stock / term) * locked + (stock / term) * offer) / stock;
        check("the month's first settle rolls its twelfth", near(firstRoll, want, EPS) && firstRoll != locked);
        b.setForeignFundingRate(QUOTES[6]);
        b.settleForeignFunding(0);
        check("a second settle in the same month rolls nothing again, whatever the quote did meanwhile",
                b.getForeignFundingRate() == firstRoll && b.getForeignWholesale() == stock
                        && b.getForeignWholesaleIn() == 0 && b.getForeignWholesaleOut() == 0);
        lent = LOANS * LATE_SHARE;
        b.setCash(b.getCash() - lent);
        offer = QUOTES[6] + b.wholesaleSpread();
        target = b.wholesaleFunding();
        b.settleForeignFunding(0);
        want = (stock * firstRoll + (target - stock) * offer) / target;
        check("...and money lent at that second settle is struck at the offer alone, none of the stock again",
                near(b.getForeignFundingRate(), want, EPS) && near(b.getForeignWholesaleIn(), lent, CENT));

        // Each month's foreign bill is the opening stock at the opening locked rate over twelve.
        for (int month = 7; month < QUOTES.length; month++) {
            stock = b.getForeignWholesale();
            locked = b.getForeignFundingRate();
            b.startMonth();
            b.setForeignFundingRate(QUOTES[month]);
            b.fundToCover(POLICY, 0, 0);
            check(String.format("month %d's foreign bill is the opening stock at its locked rate over twelve (%.2f), not at the quote", month - 6, stock * locked / MONTHS_A_YEAR),
                    near(b.getForeignFundingCost(), stock * locked / MONTHS_A_YEAR, CENT)
                            && !near(b.getForeignFundingCost(), stock * QUOTES[month] / MONTHS_A_YEAR, CENT));
            b.settleForeignFunding(0);
        }
    }

    /* ------------------------------------ 3 ------------------------------------ */

    static void closure(String name, boolean resolution) {
        out.println("--- 3. closure, " + name + ": the market lends it nothing more and holds what it lent ---");
        double term = Bank.WHOLESALE_TERM_MONTHS;
        Bank b = thin(LADDER_SHARE);
        b.setForeignFundingRate(QUOTES[0]);
        b.startMonth();
        b.settleForeignFunding(0);
        double stock = b.getForeignWholesale(), locked = b.getForeignFundingRate();

        // Its capital gone, it asks for more.
        b.startMonth();
        b.setForeignFundingRate(QUOTES[1]);
        b.setCash(-LOANS * (1 + SHORTFALL_SHARE));
        if (resolution) b.resolveIfFailed();
        double asked = b.wholesaleFunding() - stock;
        check(name + ": fixture: it owes more than it owns, " + (resolution ? "frozen in resolution" : "not resolved") + ", and asks for more than it holds",
                b.equity() < 0 && b.isInsolvent() && b.isInResolution() == resolution && asked > 0);
        check(name + ": the market is closed to it", !b.wholesaleMarketOpen());
        b.settleForeignFunding(0);
        check(name + ": the stock does not rise: none is lent, none repaid, the stock is what it was",
                b.getForeignWholesale() == stock && b.getForeignWholesaleIn() == 0 && b.getForeignWholesaleOut() == 0);
        check(name + ": the refused rise is counted, to the cent", near(b.getWholesaleRefused(), asked, CENT));
        check(name + ": the falling twelfth is held over at its own rate, where an open market would have rolled it",
                b.getForeignFundingRate() == locked && !near(b.wholesaleOffer(), locked, EPS));

        // The window is asked for what the market refused.
        b.startMonth();
        b.setForeignFundingRate(QUOTES[2]);
        double needNow = b.wholesaleFunding();
        asked = needNow - stock;
        check(name + ": the window is asked for the need less the stock held, which its collateral covers",
                asked > 0 && b.windowFunding() == asked && asked < b.windowCreditLimit());
        b.settleForeignFunding(b.windowFunding());
        check(name + ": ...so what the window lends is not refused: the month refuses nothing and the stock stays",
                b.getWholesaleRefused() == 0 && b.getForeignWholesale() == stock && b.getForeignWholesaleIn() == 0);

        b.startMonth();
        b.setForeignFundingRate(QUOTES[2]);
        b.rules().set(BankRules.Dial.WINDOW_LIMIT, asked * LIMIT_SHARE / b.windowCollateral());
        double window = b.windowFunding();
        check(name + ": a window limit under the ask binds: it asks no more than windowCreditLimit(), under the need less the stock",
                window == b.windowCreditLimit() && window < asked);
        b.settleForeignFunding(window);
        check(name + ": ...and what the window cannot lend is refused: the need less the window less the stock, none lent",
                near(b.getWholesaleRefused(), needNow - window - stock, CENT) && b.getWholesaleRefused() > 0
                        && b.getForeignWholesale() == stock && b.getForeignWholesaleIn() == 0);
        b.rules().set(BankRules.Dial.WINDOW_LIMIT, BankRules.Dial.WINDOW_LIMIT.initial);

        // The need falls: the stock still falls with it.
        b.startMonth();
        b.setForeignFundingRate(QUOTES[3]);
        b.refresh(1, 0, 0, LOANS / 2, 0, 0);
        double repaid = stock * REPAID_SHARE;
        b.setCash(-(stock - repaid));
        double need = b.wholesaleFunding();
        check(name + ": fixture: still insolvent, with a need under the stock", b.isInsolvent() && !b.wholesaleMarketOpen() && need < stock);
        b.settleForeignFunding(0);
        check(name + ": the stock still falls when the need falls, down to the need, and nothing is refused",
                near(b.getForeignWholesale(), need, CENT) && near(b.getForeignWholesaleOut(), repaid, CENT)
                        && b.getForeignWholesaleIn() == 0 && b.getWholesaleRefused() == 0);
        check(name + ": ...at the rate it was locked at", b.getForeignFundingRate() == locked);

        // The stayed stock's interest is still charged.
        stock = b.getForeignWholesale();
        b.startMonth();
        b.setForeignFundingRate(QUOTES[4]);
        b.fundToCover(POLICY, 0, 0);
        check(name + ": the stayed stock's interest is still charged, at its locked rate over twelve",
                stock > 0 && b.getForeignFundingCost() > 0 && near(b.getForeignFundingCost(), stock * locked / MONTHS_A_YEAR, CENT));

        // Recapitalised, it borrows again at the offer.
        b.startMonth();
        b.setForeignFundingRate(QUOTES[5]);
        b.refresh(1, 0, 0, LOANS * RECAPITALISED_BOOK, 0, 0);
        b.resolveIfFailed();
        check(name + ": fixture: carried by capital again it is solvent and out of resolution, and the market is open",
                b.equity() > 0 && !b.isInResolution() && !b.isInsolvent() && b.wholesaleMarketOpen());
        double lent = LOANS * NEW_SHARE;
        b.setCash(b.getCash() - lent);
        double offer = QUOTES[5] + b.wholesaleSpread();
        double target = b.wholesaleFunding(), kept = stock - stock / term;
        b.settleForeignFunding(0);
        double want = (kept * locked + (target - kept) * offer) / target;
        check(name + ": a recapitalised bank borrows again: the stock rises to its need, the rise struck at the offer, none refused",
                target > stock && b.getForeignWholesale() == target && near(b.getForeignWholesaleIn(), target - stock, CENT)
                        && b.getWholesaleRefused() == 0 && near(b.getForeignFundingRate(), want, EPS));
    }

    /* ------------------------------------ 4 ------------------------------------ */

    /** One month as Game closes it, with the month's lending or repaying (a move of cash) before the funding and a resolution if asked. Returns the pool's change less the declared flows. */
    static double month(Bank b, CentralBank cb, double quote, double cashMove, boolean resolve) {
        b.startMonth();
        cb.startMonth();
        b.setCash(b.getCash() + cashMove);
        if (resolve) b.resolveIfFailed();
        double before = pool(b, cb);
        b.setForeignFundingRate(quote);
        b.fundToCover(POLICY, cb.getWindowDeferred(), cb.getAdvancesToBank());
        b.payWindowInterest(cb.chargeWindow(b.getWindowFundingCost()));
        cb.settleWindow(b.windowFunding());
        b.settleForeignFunding(cb.getAdvancesToBank());
        return pool(b, cb) - before - declared(b, cb);
    }

    static void step(String name, Bank b, CentralBank cb, double quote, double cashMove, boolean resolve) {
        double before = b.getForeignWholesale();
        double drift = month(b, cb, quote, cashMove, resolve);
        double in = b.getForeignWholesaleIn(), repaid = b.getForeignWholesaleOut();
        check(String.format("%s: the gross pool moves by the declared flows to the cent (drift %.2g)", name, drift), near(drift, 0, CENT));
        check(String.format("%s: nothing owed is erased: the stock before %.2f is the stock after %.2f plus %.2f repaid less %.2f lent", name, before, b.getForeignWholesale(), repaid, in),
                near(before, b.getForeignWholesale() + repaid - in, CENT));
    }

    static void conservation() {
        out.println("--- 4. conservation: the gross pool and the stock through opening, refinancing, repayment and closure ---");
        Bank b = thin(LADDER_SHARE);
        CentralBank cb = windowFor(b);
        step("opening", b, cb, QUOTES[0], 0, false);
        check("opening: money was lent from nothing, none repaid", b.getForeignWholesaleIn() > 0 && b.getForeignWholesaleOut() == 0);
        double locked = b.getForeignFundingRate();
        step("refinancing", b, cb, QUOTES[1], 0, false);
        check("refinancing: the maturing twelfth was struck again at the new offer", b.getForeignFundingRate() != locked);
        step("repayment", b, cb, QUOTES[2], b.getForeignWholesale() * CONSERVED_REPAYMENT, false);
        check("repayment: some of the stock went back", b.getForeignWholesaleOut() > 0);
        // The window is held to half what it holds, so the market's refusal shows.
        b.rules().set(BankRules.Dial.WINDOW_LIMIT, cb.getAdvancesToBank() * LIMIT_SHARE / b.windowCollateral());
        step("closure, insolvent", b, cb, QUOTES[3], -(b.equity() + LOANS * SHORTFALL_SHARE), false);
        check("closure, insolvent: the market was closed and refused a rise it was asked for", b.isInsolvent() && !b.isInResolution()
                && b.getWholesaleRefused() > 0 && b.getForeignWholesaleIn() == 0);

        Bank r = thin(LADDER_SHARE);
        CentralBank rcb = windowFor(r);
        step("opening again", r, rcb, QUOTES[0], 0, false);
        r.rules().set(BankRules.Dial.WINDOW_LIMIT, rcb.getAdvancesToBank() * LIMIT_SHARE / r.windowCollateral());
        step("closure, in resolution", r, rcb, QUOTES[3], -(r.equity() + LOANS * SHORTFALL_SHARE), true);
        check("closure, in resolution: the market was closed and refused a rise it was asked for", r.isInResolution()
                && r.getWholesaleRefused() > 0 && r.getForeignWholesaleIn() == 0);
    }

    /* ------------------------------------ 5 ------------------------------------ */

    /** The window's bill by the law of RES3 and BWP1: {principal overdue, its increment, its base cost, the whole bill}. */
    static double[] windowLaw(Bank b, double held, double deferred, double due) {
        double rate = POLICY + b.rules().get(BankRules.Dial.WINDOW_SPREAD);
        double overdue = Math.min(deferred, Math.max(0, held - Math.min(b.wholesaleFunding(), held)));
        double increment = overdue * CentralBank.WINDOW_ARREARS_PENALTY / MONTHS_A_YEAR;
        return new double[]{overdue, increment, overdue * rate / MONTHS_A_YEAR,
                held * rate / MONTHS_A_YEAR + increment + due * (rate + CentralBank.WINDOW_ARREARS_PENALTY) / MONTHS_A_YEAR};
    }

    /** A month's close of the window alone, as Game does it with nothing to fund abroad. */
    static void closeWindow(Bank b, CentralBank cb) {
        b.fundToCover(POLICY, cb.getWindowDeferred(), cb.getAdvancesToBank());
        b.payWindowInterest(cb.chargeWindow(b.getWindowFundingCost()));
    }

    static void settleWindow(Bank b, CentralBank cb) {
        cb.settleWindow(b.windowFunding());
        b.settleForeignFunding(cb.getAdvancesToBank());
    }

    /** The deferred-principal fixture with the window's collateral share at nothing, so no bill is refinanced into principal and what is not collected stays owed. */
    static BankRulesCheck.WindowFixture overdue() {
        BankRulesCheck.WindowFixture f = BankRulesCheck.deferredWindow(false);
        f.bank().rules().set(BankRules.Dial.WINDOW_LIMIT, 0);
        return f;
    }

    static void pastDue() {
        out.println("--- 5. BWP1, the overdue principal: an increment on what the reserves could not take back, once ---");
        double rate;
        BankRulesCheck.WindowFixture f = overdue();
        Bank b = f.bank();
        CentralBank cb = f.window();
        rate = POLICY + b.rules().get(BankRules.Dial.WINDOW_SPREAD);
        double held = cb.getAdvancesToBank(), deferred = cb.getWindowDeferred();
        check("fixture: the window holds principal its reserves could not take back, the bank's need is under it, and no interest is owed",
                held > 0 && deferred > 0 && b.wholesaleFunding() < held && cb.getWindowInterestDue() == 0 && cb.getReserves() == 0);
        double[] law = windowLaw(b, held, deferred, cb.getWindowInterestDue());
        double equity = b.equity(), poolBefore = pool(b, cb), m0Before = cb.m0();
        b.fundToCover(POLICY, deferred, held);
        out.printf("  window holds %.2f, deferred %.2f, overdue %.2f; increment %.6f, base bill %.6f%n", held, deferred, law[0], law[1], held * rate / MONTHS_A_YEAR);
        check("the increment is the overdue principal times WINDOW_ARREARS_PENALTY over twelve", law[0] > 0 && near(b.getWindowPastDueCost(), law[1], EPS));
        check("the overdue principal's own base-rate cost is as it was, and sits inside the base bill",
                near(b.getWindowOwedCost(), law[2], EPS) && b.getWindowOwedCost() <= held * rate / MONTHS_A_YEAR + EPS);
        check("the window's bill is the base on all it holds, the increment once, and arrears on the interest owed (none yet)",
                near(b.getWindowFundingCost(), law[3], EPS));
        check("each principal dollar's base rate is booked once: the bill less the increment is the base on the holding alone",
                near(b.getWindowFundingCost() - b.getWindowPastDueCost(), held * rate / MONTHS_A_YEAR, EPS));
        double paid = cb.chargeWindow(b.getWindowFundingCost());
        b.payWindowInterest(paid);
        check("the central bank's interest is the bank's bill, and what is not collected is both a receivable and a payable",
                cb.getWindowInterest() == b.getWindowFundingCost() && paid == 0 && cb.getWindowInterestDue() == b.getWindowInterestDue()
                        && cb.getWindowInterestDue() == b.getWindowFundingCost());
        check("the bank's equity falls by the bill: the expense is the receivable", near(equity - b.equity(), b.getFundingCost(), CENT));
        settleWindow(b, cb);
        check("the pool closes to the cent through the charge and the settle", near(pool(b, cb) - poolBefore, declared(b, cb), CENT));
        check("M0 closes to the cent through the charge and the settle", near(cb.m0() - m0Before, m0Declared(cb), CENT));

        // The month after, with the first bill owed too.
        b.startMonth();
        cb.startMonth();
        double due = cb.getWindowInterestDue();
        held = cb.getAdvancesToBank();
        deferred = cb.getWindowDeferred();
        law = windowLaw(b, held, deferred, due);
        b.fundToCover(POLICY, deferred, held);
        check("with interest owed too, the bill adds arrears on it at the rate and the penalty, and the increment is still the principal's alone",
                due > 0 && near(b.getWindowFundingCost(), held * rate / MONTHS_A_YEAR + law[1] + due * (rate + CentralBank.WINDOW_ARREARS_PENALTY) / MONTHS_A_YEAR, EPS)
                        && near(b.getWindowPastDueCost(), law[1], EPS));

        // A part of it repaid: the reserves take part at the settle.
        f = overdue();
        b = f.bank();
        cb = f.window();
        held = cb.getAdvancesToBank();
        deferred = cb.getWindowDeferred();
        poolBefore = pool(b, cb);
        m0Before = cb.m0();
        closeWindow(b, cb);
        double incrementThen = b.getWindowPastDueCost();
        double part = deferred * PARTIAL_SHARE;
        cb.payInterestOnReserves(part);
        b.takeInterest(part);
        double reserves = cb.getReserves();
        settleWindow(b, cb);
        double repaid = cb.getRepaidByBank();
        check("partial repayment: the reserves took part at the settle, no more than they held, and the rest is still deferred",
                near(repaid, part, CENT) && repaid <= reserves + CENT && cb.getReserves() >= 0
                        && near(cb.getAdvancesToBank(), held - repaid, CENT) && near(cb.getWindowDeferred(), deferred - repaid, CENT) && cb.getWindowDeferred() > 0);
        check("partial repayment: the pool closes to the cent", near(pool(b, cb) - poolBefore, declared(b, cb), CENT));
        check("partial repayment: M0 closes to the cent and is not below nothing", near(cb.m0() - m0Before, m0Declared(cb), CENT) && cb.m0() >= 0);
        b.startMonth();
        cb.startMonth();
        double nextDue = cb.getWindowInterestDue();
        double nextHeld = cb.getAdvancesToBank(), nextDeferred = cb.getWindowDeferred();
        law = windowLaw(b, nextHeld, nextDeferred, nextDue);
        b.fundToCover(POLICY, nextDeferred, nextHeld);
        check(String.format("the next month's increment falls with the deferred principal, %.6f to %.6f", incrementThen, b.getWindowPastDueCost()),
                near(b.getWindowPastDueCost(), law[1], EPS) && b.getWindowPastDueCost() > 0 && b.getWindowPastDueCost() < incrementThen);

        // All of it repaid.
        f = overdue();
        b = f.bank();
        cb = f.window();
        held = cb.getAdvancesToBank();
        closeWindow(b, cb);
        cb.payInterestOnReserves(held);
        b.takeInterest(held);
        settleWindow(b, cb);
        check("full repayment: the window holds nothing and defers nothing", cb.getAdvancesToBank() == 0 && cb.getWindowDeferred() == 0);
        b.startMonth();
        cb.startMonth();
        b.fundToCover(POLICY, cb.getWindowDeferred(), cb.getAdvancesToBank());
        check("full repayment: the next month's increment is nothing", b.getWindowPastDueCost() == 0 && b.getWindowOwedCost() == 0);

        // Repayment stays within reserves, whether they are less than the principal or more.
        f = BankRulesCheck.deferredWindow(false);
        cb = f.window();
        held = cb.getAdvancesToBank();
        cb.payInterestOnReserves(held * PARTIAL_SHARE);
        double reservesBefore = cb.getReserves();
        double taken = cb.repayFromBank(held * 2);
        check("repayFromBank takes no more than the reserves when they are under the principal",
                taken == reservesBefore && cb.getReserves() == 0 && near(cb.getAdvancesToBank(), held - reservesBefore, CENT));
        f = BankRulesCheck.deferredWindow(false);
        cb = f.window();
        held = cb.getAdvancesToBank();
        cb.payInterestOnReserves(held * 2);
        taken = cb.repayFromBank(held * 3);
        check("...and no more than the principal when the reserves are over it", taken == held && cb.getAdvancesToBank() == 0 && near(cb.getReserves(), held, CENT));

        // The first month a settle defers principal, the increment has not been charged: the charge ran before it.
        Bank nb = new Bank();
        nb.refresh(1, 0, 0, 200 / Math.min(1 - Bank.BUSINESS_COLLATERAL_HAIRCUT, 1 - Bank.LOAN_STABLE_SHARE), 0, 0);
        CentralBank ncb = windowFor(nb);
        nb.setCash(-FIXTURE_NEED);
        ncb.settleWindow(nb.windowFunding());
        double advance = ncb.getAdvancesToBank();
        ncb.chargeWindow(advance);
        nb.startMonth();
        ncb.startMonth();
        nb.setCash(0);
        nb.rules().set(BankRules.Dial.WINDOW_LIMIT, 0);
        check("fixture: the window holds an advance its reserves have given back, nothing is yet deferred and the need is nil",
                advance > 0 && ncb.getReserves() == 0 && ncb.getWindowDeferred() == 0 && nb.wholesaleFunding() == 0);
        closeWindow(nb, ncb);
        check("no premature fee: the month whose settle first defers principal is charged no increment, its charge ran before the settle",
                nb.getWindowPastDueCost() == 0 && nb.getWindowOwedCost() == 0);
        settleWindow(nb, ncb);
        check("...though that settle did defer the principal, and the month's increment is still nothing after it",
                near(ncb.getWindowDeferred(), advance, CENT) && nb.getWindowPastDueCost() == 0);
        nb.startMonth();
        ncb.startMonth();
        nb.fundToCover(POLICY, ncb.getWindowDeferred(), ncb.getAdvancesToBank());
        check("the month after charges the increment on it", near(nb.getWindowPastDueCost(), advance * CentralBank.WINDOW_ARREARS_PENALTY / MONTHS_A_YEAR, EPS)
                && nb.getWindowPastDueCost() > 0);

        // Resolution is a standstill: no window charge at all.
        f = BankRulesCheck.deferredWindow(false);
        b = f.bank();
        cb = f.window();
        b.setCash(b.getCash() - b.equity() - 1);
        b.resolveIfFailed();
        b.fundToCover(POLICY, cb.getWindowDeferred(), cb.getAdvancesToBank());
        check("a bank in resolution is charged no increment, and no window interest at all",
                b.isInResolution() && cb.getWindowDeferred() > 0 && b.getWindowPastDueCost() == 0 && b.getWindowOwedCost() == 0
                        && b.getWindowFundingCost() == 0);
    }

    /* ------------------------------------ 6 ------------------------------------ */

    static Game found(String label) {
        Game g = new Game(GameFiles.scratch(label));
        g.newGame(Founding.defaults().withPath(Nations.Path.RANDOM, SEED));
        g.setRescueMode(TreasuryFund.RescueMode.BUTTON);
        return g;
    }

    static void saved() throws Exception {
        out.println("--- 6. saved: the funding array, the month's lines and a played city ---");
        double[] distinct = {1_000, 100, 50, 7, 3, .061, .4, .072, 9};
        Bank a = new Bank();
        a.restoreFunding(distinct);
        check("fundingToSave is nine numbers, the quote the eighth and the month's refused the ninth, each read back from its own place",
                a.fundingToSave().length == 9 && Arrays.equals(a.fundingToSave(), distinct) && a.getForeignQuote() == .072
                        && a.getForeignFundingRate() == .061 && a.getWholesaleRefused() == 9 && a.foreignShare() == .4);

        // A live bank's own array, a refusal in it.
        Bank live = thin(LADDER_SHARE);
        live.setForeignFundingRate(QUOTES[0]);
        live.startMonth();
        live.settleForeignFunding(0);
        live.startMonth();
        live.setForeignFundingRate(QUOTES[1]);
        live.setCash(-LOANS * (1 + SHORTFALL_SHARE));
        live.fundToCover(POLICY, 0, 0);
        live.settleForeignFunding(0);
        double[] written = live.fundingToSave();
        Bank back = new Bank();
        back.restoreFunding(written);
        check("a live bank's funding, with its stock, locked rate, quote, bill and refusal, round-trips to the bit",
                live.getWholesaleRefused() > 0 && live.getForeignFundingCost() > 0 && live.getForeignFundingRate() != live.getForeignQuote()
                        && Arrays.equals(written, back.fundingToSave()));

        double[] old = Arrays.copyOf(distinct, 7);
        Bank before = new Bank();
        before.restoreFunding(old);
        check("a seven-number array from before BFW1 reads its rate as both the quote and the locked rate, and the refused as nothing",
                before.getForeignFundingRate() == distinct[5] && before.getForeignQuote() == distinct[5] && before.getWholesaleRefused() == 0
                        && before.getForeignWholesale() == distinct[0] && before.foreignShare() == distinct[6]);

        // The month's lines: the increment is the vector's last number before LP1's four (HomeMarketCheck.LINES_AFTER_HOME counts it and them),
        // and a vector from before it ends where it would stand.
        BankRulesCheck.WindowFixture f = BankRulesCheck.deferredWindow(false);
        f.bank().fundToCover(POLICY, f.window().getWindowDeferred(), f.window().getAdvancesToBank());
        double[] lines = f.bank().monthLinesToSave();
        Bank lineBack = new Bank();
        lineBack.restoreMonthLines(lines);
        Bank older = new Bank();
        int at = lines.length - HomeMarketCheck.LINES_AFTER_HOME;
        older.restoreMonthLines(Arrays.copyOf(lines, at));
        Bank scaled = new Bank();
        scaled.restoreMonthLines(lines);
        scaled.redenominate(.5);
        check("the increment is the month vector's last number before LP1's four and comes back to the bit; an older vector reads nothing for it",
                f.bank().getWindowPastDueCost() > 0 && lines[at] == f.bank().getWindowPastDueCost()
                        && lineBack.getWindowPastDueCost() == f.bank().getWindowPastDueCost()
                        && older.getWindowPastDueCost() == 0 && older.getWindowOwedCost() == f.bank().getWindowOwedCost());
        check("...and a redenomination scales it with the rest", scaled.getWindowPastDueCost() == f.bank().getWindowPastDueCost() * .5);

        // A played city, saved and loaded, runs on as the unsaved city does.
        Game g = found("wfc-save-" + SEED);
        int played = 0;
        while (played < SAVE_MONTHS && !(g.getBank().getForeignWholesale() > 0 && g.getCentralBank().getAdvancesToBank() > 0)) {
            BankRulesCheck.silently(g::toggleNextMonth);
            played++;
        }
        Bank bank = g.getBank();
        CentralBank cb = g.getCentralBank();
        out.printf("  month %d: foreign stock %.2f at %.6f (quote %.6f), window holds %.2f, deferred %.2f%n",
                g.getMonth(), bank.getForeignWholesale(), bank.getForeignFundingRate(), bank.getForeignQuote(), cb.getAdvancesToBank(), cb.getWindowDeferred());
        check("fixture: the played city carries a foreign stock and a window advance", bank.getForeignWholesale() > 0 && cb.getAdvancesToBank() > 0);
        boolean[] wrote = {false};
        BankRulesCheck.silently(() -> wrote[0] = g.saveGame(GameFiles.AUTOSAVE_SLOT, "BFW1 scratch").ok);
        g.awaitSaves();
        Game loaded = new Game(g.getGameFiles());
        BankRulesCheck.silently(() -> loaded.loadGameSave(GameFiles.AUTOSAVE_SLOT));
        check("the saved city's funding, month lines and central bank come back to the bit",
                wrote[0] && Arrays.equals(bank.fundingToSave(), loaded.getBank().fundingToSave())
                        && Arrays.equals(bank.monthLinesToSave(), loaded.getBank().monthLinesToSave())
                        && Arrays.equals(cb.toSaveArray(), loaded.getCentralBank().toSaveArray()));
        double stock = bank.getForeignWholesale(), locked = bank.getForeignFundingRate();
        BankRulesCheck.silently(g::toggleNextMonth);
        BankRulesCheck.silently(loaded::toggleNextMonth);
        Bank next = g.getBank(), nextLoaded = loaded.getBank();
        out.printf("  next month: foreign bill %.6f and %.6f, window bill %.6f and %.6f, increment %.6f and %.6f%n",
                next.getForeignFundingCost(), nextLoaded.getForeignFundingCost(), next.getWindowFundingCost(), nextLoaded.getWindowFundingCost(),
                next.getWindowPastDueCost(), nextLoaded.getWindowPastDueCost());
        check("the loaded city's next month's foreign bill is the saved stock at the saved locked rate over twelve, as the unsaved city's is",
                near(nextLoaded.getForeignFundingCost(), stock * locked / MONTHS_A_YEAR, CENT)
                        && nextLoaded.getForeignFundingCost() == next.getForeignFundingCost());
        check("...and its window bill and increment are the unsaved city's, to the bit",
                nextLoaded.getWindowFundingCost() == next.getWindowFundingCost() && nextLoaded.getWindowPastDueCost() == next.getWindowPastDueCost()
                        && nextLoaded.getWindowOwedCost() == next.getWindowOwedCost());
        g.awaitSaves();
        loaded.awaitSaves();
    }

    /* ------------------------------------ 7 ------------------------------------ */

    static void played() {
        out.println("--- 7. a played city: " + MONTHS + " months of seed " + SEED + ", each month audited ---");
        Game g = found("wfc-seed-" + SEED);
        int audited = 0, badAudits = 0, billed = 0, badBills = 0, withStock = 0, refusedMonths = 0, gapMonth = 0, mostMonth = 0;
        double previousStock = 0, previousRate = 0, gap = 0, refusedTotal = 0, most = 0;
        for (int m = 0; m < MONTHS; m++) {
            BankRulesCheck.silently(g::toggleNextMonth);
            MoneyAudit.Result a = g.getLastMoneyAudit();
            audited++;
            if (a == null || !Double.isFinite(a.residual) || Math.abs(a.residual) > MoneyAudit.tolerance(a.moved())) {
                badAudits++;
                out.printf("  audit month %d: %s%n", g.getMonth(), a);
            }
            Bank b = g.getBank();
            double expected = previousStock * previousRate / MONTHS_A_YEAR;
            billed++;
            if (!near(b.getForeignFundingCost(), expected, CENT)) {
                badBills++;
                out.printf("  month %d: the foreign bill is %.6f; last month's closing stock %.6f at %.6f over twelve is %.6f%n",
                        g.getMonth(), b.getForeignFundingCost(), previousStock, previousRate, expected);
            }
            previousStock = b.getForeignWholesale();
            previousRate = b.getForeignFundingRate();
            if (previousStock > 0) {
                withStock++;
                double apart = Math.abs(previousRate - b.getForeignQuote());
                if (apart > gap) { gap = apart; gapMonth = g.getMonth(); }
                if (previousStock > most) { most = previousStock; mostMonth = g.getMonth(); }
            }
            if (b.getWholesaleRefused() > 0) {
                refusedMonths++;
                refusedTotal += b.getWholesaleRefused();
                out.printf("  month %d: the market refused %.2f (the bank %s)%n", g.getMonth(), b.getWholesaleRefused(),
                        b.isInResolution() ? "in resolution" : "insolvent");
            }
        }
        out.printf("  months with a foreign stock: %d of %d; the largest %.2f in month %d; the locked rate furthest from the quote: %.4f in month %d; months refused: %d, %.2f in all%n",
                withStock, audited, most, mostMonth, gap, gapMonth, refusedMonths, refusedTotal);
        check("the money audit closes every month of the played city at its own tolerance", audited == MONTHS && badAudits == 0);
        check("each month's foreign bill is last month's closing stock at its closing locked rate over twelve, to the cent", billed == MONTHS && badBills == 0);
        check("the played city carries a foreign stock", withStock > 0);
        g.awaitSaves();
    }

    public static void main(String[] args) throws Exception {
        spread();
        ladder();
        closure("insolvent", false);
        closure("in resolution", true);
        conservation();
        pastDue();
        saved();
        played();
        out.printf("WholesaleFundingCheck: %d assertions, %d failures%n", checks, fails);
        System.exit(fails);
    }
}
