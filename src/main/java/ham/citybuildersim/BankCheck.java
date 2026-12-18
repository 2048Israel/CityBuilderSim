package ham.citybuildersim;

import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * The commercial bank, and the families it discharges.
 *
 * WHAT IS ACTUALLY BEING ASKED
 *
 * Before this went in there were three lenders in the game and none of them was
 * anybody: a sector borrowed from BusinessDebtManager, the city sold bonds to a
 * market, and a family short of the shop borrowed from nothing at all. Money
 * arrived from outside the city and interest disappeared out of it.
 *
 * So the questions here are not "does the class compile". They are:
 *
 *   1. Does the price of credit actually depend on the bank - since 0.7.7 on
 *      what lending costs it, not on how lent out it is? A price that no
 *      borrower pays is a number on a screen.
 *   2. Does the money still add up, now that four flows that used to run to and
 *      from nowhere run between two pools inside the city?
 *   3. Does a family that cannot carry its debt get discharged - and does the
 *      bank, not thin air, eat the loss?
 *   4. Does the trading desk's statement add up? Jerus: "the bank, just
 *      explain to me the trading desk, cause a bunch of times it's losing
 *      billions of dollars due to the trading desk." The opened lines have to
 *      sum to the figure above them, and the term that makes them - the
 *      re-mark of what the desk holds - is measured on a fixture that trades
 *      and counted on a played city.
 *   5. Does the bank PAY for the city's paper? It held every bond the city
 *      sold and, until 2026-09-21, had never handed over a dollar for one -
 *      section 10. Since 0.7.1 it pays for what the households did not take,
 *      and earns the discount as it accretes rather than the month it settles.
 *   6. Does what the Bank tab prints add up (0.7.9, section 13)? The ladder's
 *      parts are its prime, the weight table foots to the weighted book, and
 *      the equity's movement leaves nothing unexplained - three figures the
 *      screen used to work out for itself, two of them wrongly. Since
 *      0.7.13 the Balance sheet page too: its lines are what totalAssets()
 *      and totalLiabilities() sum, it foots this month and a year ago, and
 *      the year ago survives a save; and its equity's two parts, paid in
 *      and retained - and since 0.7.14 the city's preferred, a third - add
 *      up to it to the cent every month and move by exactly their own
 *      causes, and an older save does not invent them. Those are read on a
 *      played city whose founding, loan, owners' capital, dividend, buyback,
 *      loss, bond, treasury buyback and rescue are each set in a month of
 *      its own (TAB_* dials; FS9: a played city's own path moved under them). Since 0.7.33
 *      (section 13b) every rate the ladder draws in its parts is those parts
 *      - a sector's quote to the bit, an insured mortgage to 1e-12 - a city
 *      just loaded quotes its record and its concentration, and the branch
 *      verdict is the investors' planner's, which is a read. And the interest
 *      margin, month and year, is read against what earns the bank interest -
 *      its loans, the paper and bonds it holds, and its reserves - and not its
 *      loan book alone, which made it 9,972% in a city whose reserves were 700
 *      times its loans (BK1, GitHub issue #5).
 *   7. Does the desk keep to the bank's capital (0.7.8, section 17)? It buys
 *      the bank's own shares back only with what the bank holds over its
 *      target, and other companies' only while the bank would still hold its
 *      target with them on its books, at the weight the weighted book gives
 *      the desk; what it will not buy stays with the seller.
 *   8. Does the bank keep its capital like a business (0.7.8, sections 7-12)?
 *      It sets aside for the loans that will not come back and draws a
 *      write-off against that first, chooses its target from the worst year
 *      it has lived through, keeps its profit and lends slower under it,
 *      pays a share inside its band and returns the excess over it - and a
 *      reload reads the same month.
 *   9. Does a sector default a slice at a time (0.7.8, sections 14-16)? The
 *      month's slice is the curve's and the allowance reads the same curve,
 *      firm by firm; the backstop takes only a sector with nothing left; a
 *      failing sector's plant is sold to the builders for its material; and
 *      the bank reads a borrower from its last quarter.
 *  10. Does a branch answer to its customers (0.7.19, sections 1 and 19)?
 *      The founding branch, the charter, never closes on the rule and pays
 *      no operating cost; another opens only with the customers and the
 *      fees for it, and a branch the month's fees do not cover closes at
 *      once - a month late when what a branch costs has just risen, the lag
 *      Jerus accepted.
 *
 * Each of those is measured by CAUSING the condition, never by finding a city
 * that happens to be in it.
 *
 * THE PLAYED CITIES, CAUSED (FS9: the played city moved under them). Where a
 * section read what a played city had come to, it now sets the state it
 * reads, and plays only the months the model needs to read it:
 *
 *   - "a bank in a city that has one" stands its town and its branch at once
 *     (buildStack, no construction), lends two sectors by hand
 *     (BusinessDebtManager.issueLoan, LOAN_BY_HAND), has foreigners borrow
 *     abroad by the carry's own rule (CapitalFlows.carryTakeMonth, the
 *     bank's Bank.lendCarry) and plays BOOKING_MONTHS for the bank to book
 *     them; "it survives a reload" reloads that city.
 *   - "a city with nobody watching opens one itself" stands an unbanked
 *     town with one loan by hand and asks the advisor (planBank()) at that
 *     month, from both sides: held for want of staff before the town is
 *     handed its workers, a branch wanted, in words about credit, after.
 *   - "it pays its savers something" makes two banks by hand on the same
 *     deposits and dial: one whose book earned a month's interest, one whose
 *     book earned nothing.
 *   - the desk's statement is also read on a desk made to buy by hand, on
 *     the exchange's own step (ExchangeCheck.step()), DESK_MONTHS months.
 *   - "(12) a reload between two months" raises the families' allowance by
 *     hand (Bank.restoreAllowance, ALLOWANCE_BY_HAND), so what is saved and
 *     read back is what was set.
 *   - "(14) a town with a claim taken on each month" plays SLICE_TOWN_MONTHS (one
 *     month, which gives retail its books and the lender its assets), then has retail
 *     owe SLICE_LEVERAGE times what it owns before each of twelve months
 *     (BusinessDebtManager.issueLoan, a claim and no money moved), so a slice defaults
 *     every month and none is news; and once, PAST_THE_LINE_LEVERAGE with two months of
 *     the claim's interest in its till (setSectorCash), so the month is news by leverage.
 *   - "(15) a failing sector's plant is sold to the builders" stands a lone shop (the
 *     capacity rule sells whole shops of what is spare and one is not), waits at most
 *     FAMILIES_WITHIN_MONTHS for the town's families to want groceries, holds the bank's
 *     branches (holdBranches), then sets retail's loss streak to DISTRESS_LOSS_MONTHS
 *     (BusinessInvestment.restoreLossMonths), shuts it out of credit and overdraws its
 *     till (holdFromOrdering), tops the builders' cash up (setSectorCash) and plays the
 *     one month it sells in - twice, the second with the builders overdrawn.
 *   - "(19) the branches, by their customers" holds its premises as fixture assertions
 *     (no Observation.reached is left in this class): the branches are stood by buildStack
 *     and the cost a branch carries is struck from the month's own fees by the template's
 *     upkeep (BuildingsTemplate.setUpkeep), so each premise is what was set.
 *   - "(13b) the tab draws each rate in its parts" plays PARTS_TOWN_MONTHS (one month),
 *     gives retail a record (BusinessDebtManager.restoreCreditRecord) and a concentration
 *     charge (setConcentrationCharges, CONCENTRATION_BY_HAND), reads every sector's quote
 *     in its parts at 1e-12 of the rate (the arithmetic can part by an ulp on another path).
 *   - "(13) on a played city" plays TAB_PLAYED months (the last caused event, the rescue, and the
 *     year a year ago needs to read a sheet with the rescue on it) and sets what it reads, each in
 *     its own month: the city's first branch is the founding's own (one stands before the first
 *     month, and its settlement and offering are that month's); retail is lent by hand in
 *     TAB_LEND_MONTH (BusinessDebtManager.issueLoan, the bank's cash and retail's till moved with
 *     it); the owners put one top of the band in by hand in TAB_CAPITAL_MONTH (Bank.injectCapital),
 *     so the rule's dividend falls due in the next, on what it holds over the top; the desk buys
 *     shares back by hand in TAB_BUYBACK_MONTH (Bank.buyBackOwnShares, TAB_BUYBACK_SHARE of its
 *     spare capital); a claim past the default point is written on retail in TAB_LOSS_MONTH, so
 *     its firms default and the month is a loss; and the bond, the treasury's buyback and the
 *     rescue are set at TAB_BOND_MONTH, TAB_TREASURY_BUYBACK_MONTH and TAB_RESCUE_MONTH.
 *   FS9: the played city moved under these, a premise measured on its path (a month, a
 *   count, a share) failing for a change in the economy and not in the bank.
 *
 * The books city of section 8, whose identities are the point, stays played. So does the tab's
 * city of section 13: its identities (the equity's movement, the interest by who paid it, the
 * sheet and a year ago) are read off every month it plays, and what they are read against is set.
 */
public class BankCheck {

    static int fails = 0;
    static PrintStream out;
    static PrintStream quiet;

    /** The months a town is played after a loan is written by hand, for the bank to read its books at the close of one: a month, which is when refreshBank() reads them. */
    static final int BOOKING_MONTHS = 1;

    /** What each sector is lent by hand, $k, in the towns that read a bank's books: more than the books' rounding and less than a sector's assets, so nobody defaults in the month. */
    static final double LOAN_BY_HAND = 50;

    /** The bank's spare book the carry's own rule may lend from when foreigners borrow by hand, $k: wide enough that the rule's target, a share of it, is more than the stock it moves in a month. */
    static final double CARRY_HEADROOM_BY_HAND = 3_000;

    /** What the families' allowance is raised by, by hand, before a reload between two months, $k: more than a reload could round away. */
    static final double ALLOWANCE_BY_HAND = 10;

    /** The months the town of the slice section is played before the claim is first taken on: the first, which gives each sector its books and the lender its assets to read. */
    static final int SLICE_TOWN_MONTHS = 1;

    /** What retail owes against what it owns, taken on again between each month of the slice section: past the watch line and under the default point, so a slice defaults each month and no month is news. */
    static final double SLICE_LEVERAGE = 1.2;

    /** The months of its bills (the larger of last month's, and the interest on the claim just taken on) that retail's till is topped up to before each month of the slice section, so that no month's bill is left unpaid for want of a lender behind it: a month it cannot pay is a default of its own, and news. */
    static final double SLICE_TILL_MONTHS = 4;

    /** What retail owes against what it owns when its month is to be news, after the slice section's quiet months: twice what it owns, past the default point (BusinessDebtManager.INSOLVENCY_TRIGGER). */
    static final double PAST_THE_LINE_LEVERAGE = 2;

    /** The most months a new town is waited for its families to arrive and want groceries, before retail is put in distress: the capacity rule reads no demand until they have, and past this the wait fails as a fixture. */
    static final int FAMILIES_WITHIN_MONTHS = 12;

    /** How far the town's fees leave the charter under its cost, as a share of it, for the law that it never closes "however far": under a tenth. */
    static final double CHARTER_COVER_UNDER = .1;

    /** What the builders hold, at least, before a sale of plant, $k: more than the material of the shop retail holds at the day's price, so they can pay for all of it. */
    static final double BUILDERS_CASH_FOR_A_SALE = 100_000;

    /** The months the town of the rate-parts section is played before its lender is handed a record and a concentration: the first, which prices every sector. */
    static final int PARTS_TOWN_MONTHS = 1;

    /** The concentration charge the rate-parts section hands one sector, a year: more than the rates' own rounding and less than a spread. */
    static final double CONCENTRATION_BY_HAND = .004;

    /** The month of the tab city, counted from the first played, in which a claim on retail is written by hand (BusinessDebtManager.issueLoan) and paid out by the bank: after the founding month, with retail's books standing. */
    static final int TAB_LEND_MONTH = 2;

    /** The share of the room retail has under the lender's ceiling (MAX_LOAN_TO_ASSETS of its assets, less what it owes) that the tab city's by-hand claim takes: half, so retail is lent to and stays far from every line. */
    static final double TAB_LEND_SHARE = .5;

    /** The month of the tab city in which its owners put the bank one top of its band's equity in by hand (Bank.injectCapital), between two presses, so that the next month it holds that over the top and its rule pays a twelfth of it out. */
    static final int TAB_CAPITAL_MONTH = 5;

    /** The month of the tab city in which the bank's desk buys its own shares back by hand (Bank.buyBackOwnShares), between two presses and after the capital above, so there is spare capital over its target to spend. */
    static final int TAB_BUYBACK_MONTH = 9;

    /** The share of its spare capital over its target that the tab city's by-hand buyback spends: half, so the bank ends the month over its target, as the desk's own rule would leave it. */
    static final double TAB_BUYBACK_SHARE = .5;

    /** The month of the tab city in which a claim past the default point is written on retail by hand (the section-14 dial PAST_THE_LINE_LEVERAGE), so its firms default in the month after, whole: a year and a half after the first claim, with the bank's capital in. */
    static final int TAB_LOSS_MONTH = 20;

    /** The month of the tab city in which the city borrows on a bond that the bank buys at the next settle. */
    static final int TAB_BOND_MONTH = 12;

    /** The month of the tab city in which the treasury buys that bond back between two presses, which is in no income statement. */
    static final int TAB_TREASURY_BUYBACK_MONTH = 30;

    /** The month of the tab city in which the city puts capital into the bank that stands, between two presses: its preferred, since 0.7.14. */
    static final int TAB_RESCUE_MONTH = 45;

    /** The months the tab city is played: through its last caused event, the rescue, and the year after it that a year ago on the Balance sheet page needs to read a sheet that has the rescue in it. */
    static final int TAB_PLAYED = TAB_RESCUE_MONTH + 1 + Bank.YEAR_MONTHS;

    /** Whether a rate drawn in its parts is the rate priced, to 1e-12 of it: the parts' arithmetic can part from the pricing's by an ulp on another path. */
    static boolean parted(double drawn, double priced) {
        return Math.abs(drawn - priced) <= 1e-12 * Math.max(Math.abs(drawn), Math.abs(priced));
    }

    /** The months the trading desk is stepped after the leavers sell it their shares, so it goes on to hold, re-mark and sell what it bought. */
    static final int DESK_MONTHS = 6;

    static void assertTrue(String label, boolean ok) {
        if (!ok) fails++;
        out.printf("%-58s %s%n", label, ok ? "OK" : "FAIL");
    }

    /** The bank's balance sheet as it stands, every line of it (0.7.13). */
    static double[] sheetOf(Bank bank) {
        double[] sheet = new double[Bank.Sheet.values().length];
        for (Bank.Sheet line : Bank.Sheet.values()) sheet[line.ordinal()] = bank.sheet(line);
        return sheet;
    }

    static void close(String label, double actual, double expected, double tol) {
        boolean ok = Math.abs(actual - expected) <= tol;
        if (!ok) {
            fails++;
            out.printf("%-58s FAIL  %,.4f != %,.4f%n", label, actual, expected);
        } else {
            out.printf("%-58s OK%n", label);
        }
    }

    /**
     * Plays a city this many months, one at a time and quietly, and adds to
     * the list the bank's earning assets as each month closed - the figure
     * the sheet ring files at the next startMonth() (BK1).
     */
    static void playRecordingEarningAssets(Game city, int months, java.util.List<Double> closed) {
        System.setOut(quiet);
        try {
            for (int m = 0; m < months; m++) {
                city.simulateMonths(1);
                closed.add(city.getBank().earningAssets());
            }
        } finally {
            System.setOut(out);
        }
    }

    static BuildingsTemplate template(Game game, String name) {
        for (BuildingsTemplate t : game.getBuildingManager().getTemplates()) {
            if (t.getName().equals(name)) return t;
        }
        throw new IllegalStateException("no template named " + name);
    }

    /**
     * The trading desk's statement as the bank screen opens it, less the
     * re-mark: sold to households and abroad, bought from both, dividends on
     * the inventory, tendered into buybacks - the same getters BankScreen
     * reads, with the same signs.
     */
    static double deskParts(Exchange exchange, Equity register, Bank bank) {
        // Not the bank's own shares, which are capital since 0.7.8 and not
        // the desk's trading (Exchange's Settle, the bank's own): its lines, less them
        // - Exchange.deskSoldToHouseholds() and the three beside it since
        // 0.7.9, which the screen reads.
        return exchange.deskSoldToHouseholds() + exchange.deskSoldAbroad()
                - exchange.deskBoughtFromHouseholds() - exchange.deskBoughtFromAbroad()
                + register.getDividendDeskThisMonth() + exchange.getBuybackToDesk();
    }

    /**
     * Everything that moves the bank's equity that is not its net income:
     * capital put in (both halves), the treasury's, the founding settlement,
     * less its dividend - and since 0.7.8 its own shares, issued or bought
     * back, which moved it through the desk's "trading income" before; and
     * since 0.7.14 the city's preferred, bought and redeemed, its dividend
     * and its warrants bought back.
     */
    static double capitalMoved(Bank b) {
        return b.getCapitalInjected() + b.getCapitalFromHome()
                + b.getBailoutReceived() + b.getFoundingSettlement()
                - b.getDividendsPaid()
                + b.getSharesIssued() - b.getSharesBoughtBack()
                // ...and since 0.7.14 the city's preferred: bought, redeemed,
                // its dividend, and its warrants bought back.
                + b.getPreferredIn() - b.getPreferredRedeemedThisMonth()
                - b.getPreferredDividendsThisMonth() - b.getWarrantsBoughtBackThisMonth();
    }

    static double deskParts(Game game) {
        return deskParts(game.getExchange(), game.getEquity(), game.getBank());
    }

    public static void main(String[] args) throws Exception {

        out = System.out;
        quiet = new PrintStream(new OutputStream() { @Override public void write(int b) { } });

        /* ================= 1. the two limits ================= */
        out.println("--- what the bank can carry ---");

        /*
         * THE TWO LIMITS ARE CAPITAL AND FUNDING, since Jerus asked for this to
         * be "what banks do". The invented BOOK_PER_BRANCH ceiling is gone.
         */

        /*
         * REWRITTEN FOR 0.7.19, because Jerus replaced the rule it encoded
         * ("Drop it: online banking": "Savings reach the bank wherever its
         * branches are ... Real deposits aren't capped by branch count").
         * Old: "a well capitalised bank is limited by what it can gather",
         * one branch's DEPOSITS_PER_BRANCH x LEVERAGE out of 10,000,000
         * banked. New: it is limited by everything banked with it, levered,
         * and a second bank with fifty branches and the same savings can
         * carry no more - the branches are no part of the funding limit.
         */
        Bank rich = new Bank();
        // Plenty of capital, one branch: what the city has banked binds.
        rich.refresh(1, 10_000_000, 0, 0, 0, 0);
        rich.injectCapital(10_000_000);
        close("a well capitalised bank is limited by what the city has banked with it",
                rich.capacity(), 10_000_000 * Bank.LEVERAGE, 1e-9);
        Bank manyCounters = new Bank();
        manyCounters.refresh(50, 10_000_000, 0, 0, 0, 0);
        manyCounters.injectCapital(10_000_000);
        close("...and fifty branches on the same savings carry no more: the branches are no part of it",
                manyCounters.capacity(), rich.capacity(), 1e-9);

        Bank thin = new Bank();
        // Branches everywhere, a city with savings, and no capital at all.
        thin.refresh(50, 10_000_000, 0, 0, 0, 0);
        close("a bank with no capital can lend nothing, however many branches",
                thin.capacity(), 0, 1e-9);

        thin.injectCapital(8_000);
        close("...and capital is what lets it lend, at the regulator's ratio",
                thin.capacity(), 8_000 / Bank.CAPITAL_RATIO, 1e-9);

        assertTrue("...so the two limits are genuinely different questions",
                rich.capacity() != thin.capacity());

        assertTrue("a bank that has lost more than it owns is insolvent",
                new Bank() {{ refresh(1, 100, 0, 0, 0, 0); lend(500); }}.isInsolvent());

        /* ============ 1b. WHAT TO PAY SAVERS IS A DECISION ============

           Jerus, 2026-09-23: "the bank chooses, but it can pass on less or
           more if it wants." Since 0.7.7 the bank sets a RATE, a share of the
           policy rate its funding asks for - see section (3) below for the
           two ends - moved a step a month; and rule 2 stands: never more
           interest out than interest in. This section asserted the old rules
           until 0.7.7 - a share of the month's interest INCOME
           (DEPOSIT_PASS_THROUGH), a bid for hot money when lent out and short
           of deposits (rule 3, which a 600-month probe once fired zero times),
           and the quote capped at the lending rate (0.7.3) - and asserts what
           replaced them now, each caused here rather than hoped for in a city.
           ================================================================= */
        System.out.println("\n--- what to pay savers is a decision ---");

        /* ---- rule 2 first, because it bounds the other ---- */
        Bank marginGone = new Bank();
        marginGone.refresh(1, 1_000_000, 0, 0, 0, 0);
        marginGone.injectCapital(1_000_000);
        marginGone.startMonth();
        // Lent past its capital: window funding to pay for, and no idle
        // reserves earning a placement (see Bank.placementIncome) - the
        // margin is gone in both directions.
        marginGone.lend(1_500_000);
        marginGone.fundToCover(.10);
        assertTrue("a bank whose margin is gone pays its savers nothing",
                marginGone.depositInterest() <= 1e-9);
        assertTrue("...and says its margin held them under the rate it chose",
                marginGone.isDepositPayoutHeld() && marginGone.getChosenDepositRate() > 0);

        /*
         * ...AND A MARGIN THAT IS THERE IS NOT ALL THE SAVERS'. The gate's
         * held-10% city, in miniature: a flush bank whose only income is its
         * capital's placement, on ten times that capital in deposits, which
         * it counts but does not hold - the rate it chooses on all of them is
         * more than it earns. Once with no running costs, where the savers'
         * share of the margin binds; once with a payroll that leaves less
         * than that share, where the running costs do.
         */
        double heldDial = .10;
        Bank shareHeld = new Bank(), costHeld = new Bank();
        for (Bank b : new Bank[] { shareHeld, costHeld }) {
            b.injectCapital(1_000_000);
            b.refresh(1, 10_000_000, 0, 0, 0, 0);
            b.setDepositRate(Bank.DEPOSIT_SHARE_FLUSH * heldDial);
            b.startMonth();
        }
        costHeld.payRunning(6_000, 0);
        for (Bank b : new Bank[] { shareHeld, costHeld }) b.fundToCover(heldDial);
        assertTrue("fixture: the rate it chose on all its deposits is more than its margin",
                shareHeld.getChosenDepositRate() * shareHeld.getDeposits() / 12
                        > shareHeld.getPlacementIncome() && shareHeld.isDepositPayoutHeld());
        close("a bank whose deposits earn it nothing pays its savers their share of what it did earn",
                shareHeld.depositInterest(), shareHeld.depositShare() * shareHeld.getPlacementIncome(), 1e-9);
        assertTrue("fixture: the second bank's payroll leaves less than that share",
                costHeld.getPlacementIncome() - 6_000 < costHeld.depositShare() * costHeld.getPlacementIncome());
        close("...and never so much that its margin no longer pays its staff and buildings",
                costHeld.depositInterest(), costHeld.getPlacementIncome() - 6_000, 1e-9);
        assertTrue("...so paying its savers never costs it money",
                costHeld.getInterestEarned() - costHeld.depositInterest() - costHeld.getFundingCost()
                        - 6_000 >= -1e-9 && costHeld.isDepositPayoutHeld());

        /* ---- rule 1: a rate it chooses, paid on the deposits ---- */
        Bank earner = new Bank();
        earner.refresh(1, 1_000_000, 0, 0, 0, 0);
        earner.injectCapital(1_000_000);
        earner.startMonth();
        earner.takeInterest(1_000);
        earner.fundToCover(.10);
        assertTrue("fixture: the idle capital earned a placement",
                earner.getPlacementIncome() > 0);
        close("a new bank moves a step toward the share of the dial its funding asks for",
                earner.depositRate(), Bank.DEPOSIT_RATE_SPEED * earner.depositShare() * .10, 1e-12);
        close("...and that rate is what it paid, over the deposits",
                earner.depositRate(),
                earner.depositInterest() / earner.getDeposits() * 12, 1e-12);
        assertTrue("...with its margin to spare, so nothing held it",
                !earner.isDepositPayoutHeld());

        /*
         * ...AND THE RATE IT QUOTES IS NEVER MORE THAN IT CHARGES - the 0.7.3
         * cap's premise, which the chosen rate keeps by construction. A
         * founding bank's shape: its own capital at the central bank earning
         * the policy rate, and a deposit book that has barely opened - $5.7k,
         * seed 0's first month, which the income share read as 7,567% a year.
         */
        Bank opening = new Bank();
        opening.refresh(1, 5.7, 0, 0, 0, 0);
        opening.injectCapital(1_000_000);
        opening.startMonth();
        opening.fundToCover(.03);
        out.printf("   a bank's first month: paid %,.4f on %,.1f of deposits - %.3f%% a year;"
                + " it charges %.2f%%%n", opening.depositInterest(), opening.getDeposits(),
                opening.depositRate() * 100, opening.lendingRate(.03) * 100);
        assertTrue("a bank's first month pays its savers less than it charges",
                opening.depositRate() < opening.lendingRate(.03));
        assertTrue("...and no more than the window charges it",
                opening.depositRate() <= .03 + CentralBank.WINDOW_PENALTY + 1e-12);

        /* ---------------- ...and it does not open counters either ----------------
         *
         * REWRITTEN FOR 0.7.19, because Jerus replaced the rule it encoded.
         * Old: a bank with 40 times the branches it needed, a closed month on
         * a loss, "whose counters do not pay for themselves wants no more"
         * (branchWouldPayForItself(): its book per branch at its kept margin
         * against a branch's running cost) "...so it does not ask for one",
         * and the same bank with a real book "...where a counter carrying a
         * real book is worth opening". New: a branch past the first answers
         * to its CUSTOMERS' FEES (Bank, THE BRANCHES, BY THEIR CUSTOMERS), and
         * this asserts both halves of that rule, and that it is read on a
         * CLOSED month - the rule's lesson of 0.7.7 stands: startMonth()
         * zeroes every flow, so the cost is last month's, struck at the close,
         * and the fees are the month's own, taken before the planner asks.
         */
        Bank counters = new Bank();
        counters.injectCapital(1_000_000);
        counters.refresh(2, 10_000_000, 0, 500_000, 0, 0);
        counters.startMonth();
        counters.payRunning(300, 20, 40);                     // two branches, 180 each
        counters.closeMonth();
        double perBranch = counters.runningCostPerBranch();
        close("fixture: a branch cost what the closed month paid over the two standing",
                perBranch, 180, 1e-9);
        counters.startMonth();
        counters.setCustomers(2.5 * Bank.CUSTOMERS_PER_BRANCH);
        counters.takeAccountFees(3.2 * perBranch);
        assertTrue("a bank with customers for a third branch, whose fees would cover all three, opens it",
                counters.wantsBranch() && counters.customersForAnother() && counters.feesWouldCoverAnother());
        counters.setCustomers(1.9 * Bank.CUSTOMERS_PER_BRANCH);
        assertTrue("...but not without the customers for it, whatever the fees",
                !counters.wantsBranch() && !counters.customersForAnother() && counters.feesWouldCoverAnother());
        counters.startMonth();
        counters.setCustomers(2.5 * Bank.CUSTOMERS_PER_BRANCH);
        counters.takeAccountFees(2.9 * perBranch);
        assertTrue("...nor when a third's share of the fees would not cover a branch",
                !counters.wantsBranch() && counters.customersForAnother() && !counters.feesWouldCoverAnother());
        assertTrue("...though the two it has are covered, so neither closes",
                counters.branchesToClose() == 0 && !counters.closesBranch());
        counters.startMonth();
        counters.takeAccountFees(2.5 * perBranch);
        assertTrue("three standing on fees that cover two: the third closes",
                counters.branchesToClose(3) == 1);
        counters.startMonth();
        counters.takeAccountFees(.4 * perBranch);
        assertTrue("...and on fees that cover none, every branch but the first closes, at once",
                counters.branchesToClose(3) == 2 && counters.branchesToClose(2) == 1);
        assertTrue("the first branch never closes on the rule: a bank is its charter",
                counters.branchesToClose(1) == 0 && !counters.closesBranch(1));

        /* ================= 2. STRAIN IS NOT A PRICE (0.7.7) =================

           Until 0.7.7 this section asserted the strain premium: nothing to 80%
           of capacity, rising to eighteen points at 150%, monotone on the way,
           and the full eighteen for a city with no bank that borrowed - and
           the next that it landed on the city's quote point for point. The
           premium is gone, and these two assert what replaced it: a loan is
           priced from what it costs to make, so two banks with the same costs
           quote the same rates however lent out either is; the city's paper
           has nothing of the bank's strain in it; and a new loan's rate is its
           four parts, fixed for its term.
           ================================================================= */
        out.println("\n--- (1) a strained bank quotes what an unstrained one with the same costs does ---");

        /*
         * CAUSED: two banks with the same capital, the same deposits, the same
         * reserves and the same closed month - no payroll, no write-offs - and
         * a book the refresh puts at half of capacity in one and 140% in the
         * other. Capitalised well past what they gathered, so the FUNDING limit
         * binds and the strain is a fact about the book.
         */
        int branches = 4;
        // A million banked, levered LEVERAGE times: its funding limit
        // (DEPOSITS_PER_BRANCH, $250k, times the four branches until 0.7.19).
        double deposits = 1_000_000;
        double room = deposits * Bank.LEVERAGE;
        Bank calm = new Bank(), stretched = new Bank();
        for (Bank b : new Bank[] { calm, stretched }) {
            b.injectCapital(room * Bank.CAPITAL_RATIO * 20);
            b.refresh(branches, deposits, 0, 0, 0, 0);
            b.startMonth();
            b.fundToCover(.04);
            b.closeMonth();
        }
        calm.refresh(branches, deposits, 0, room * .5, 0, 0);
        stretched.refresh(branches, deposits, 0, room * 1.4, 0, 0);
        out.printf("   strain %.2f against %.2f: prime %.3f%% against %.3f%% at a 4%% dial%n",
                calm.strain(), stretched.strain(), calm.prime(.04) * 100, stretched.prime(.04) * 100);
        assertTrue("fixture: one is comfortable and the other is lent out past itself",
                calm.strain() < Bank.EASY_STRAIN && stretched.strain() > 1);
        boolean samePrice = true;
        for (double dial = 0; dial <= .20 + 1e-9; dial += .01) {
            if (Math.abs(calm.prime(dial) - stretched.prime(dial)) > 1e-15
                    || Math.abs(calm.householdRate(dial) - stretched.householdRate(dial)) > 1e-15
                    || Math.abs(calm.lendingRate(dial) - stretched.lendingRate(dial)) > 1e-15) {
                samePrice = false;
            }
        }
        assertTrue("the same prime, household rate and lending rate at every dial from 0 to 20%", samePrice);

        /*
         * ...AND THE CITY'S PAPER HAS NOTHING OF IT IN IT. What reaches the
         * debt market from the bank since 0.7.7 is what the bank's money costs
         * it (marginalCostOfFunds(), the floor) - the same for the two banks,
         * because their funding is - and the market quotes the same note,
         * bond and curve off either.
         */
        DebtManager offCalm = new DebtManager(), offStretched = new DebtManager();
        for (DebtManager dm : new DebtManager[] { offCalm, offStretched }) {
            dm.setPolicyRate(.04);
            dm.setGDP(9_068);
            dm.setTaxRevenue(1_916);
            dm.setCashPosition(0);
            dm.addLongTermBond(300_000, 240, 1, .04);
        }
        offCalm.setCostOfFunds(calm.marginalCostOfFunds());
        offStretched.setCostOfFunds(stretched.marginalCostOfFunds());
        offCalm.updateInterest();
        offStretched.updateInterest();
        close("the city's note is the same off the strained bank as off the comfortable one",
                offStretched.getRate(), offCalm.getRate(), 1e-15);
        close("...and so is its twenty-year paper",
                offStretched.curveRate(240), offCalm.curveRate(240), 1e-15);
        close("...which is the dial, its floor and its own spreads, and nothing else",
                offStretched.getRate(), offStretched.rateAtPolicy(.04), 1e-15);

        out.println("\n--- (2) a new loan's rate is its parts, and is fixed for its term ---");

        /*
         * A bank with a history to price from: a payroll, a write-off, and a
         * book lent past its deposits so part of its money is the window's.
         * Closed, so its parts are struck, and read at a dial of 3%.
         */
        Bank priced = new Bank();
        priced.injectCapital(50_000);
        priced.refresh(1, 100_000, 0, 700_000, 0, 0);
        priced.startMonth();
        priced.lend(700_000);                    // past the 100,000 its one branch gathered
        priced.takeInterest(3_000);
        priced.payRunning(400, 100);
        priced.writeOff(700);
        CentralBank pricedWindow = new CentralBank();
        pricedWindow.setWindowCapacity(priced::windowCreditLimit);
        priced.setSettledWindow(pricedWindow::getAdvancesToBank);
        priced.setWindowInterestDue(pricedWindow::getWindowInterestDue);
        pricedWindow.settleWindow(priced.windowFunding());
        priced.settleForeignFunding(pricedWindow.getAdvancesToBank());
        assertTrue("fixture: both external creditors actually funded the priced bank",
                pricedWindow.getAdvancesToBank() > 0 && priced.getForeignWholesale() > 0);
        priced.fundToCover(.03, pricedWindow.getWindowDeferred(), pricedWindow.getAdvancesToBank());
        priced.payWindowInterest(pricedWindow.chargeWindow(priced.getWindowFundingCost()));
        pricedWindow.settleWindow(priced.windowFunding());
        priced.settleForeignFunding(pricedWindow.getAdvancesToBank());
        priced.closeMonth();
        double dial = .03;
        int term = Bank.PRIME_TERM_MONTHS;
        double ftp = priced.fundsTransferPrice(dial, term);
        out.printf("   at a 3%% dial: ftp %.3f + running %.3f + loss %.3f + capital %.3f = prime %.3f%%"
                + " (window share %.2f)%n", ftp * 100, priced.runningCostRate() * 100,
                priced.expectedLossRate() * 100,
                priced.capitalCharge(dial, term, Bank.RISK_BUSINESS) * 100, priced.prime(dial) * 100,
                priced.windowShare());
        assertTrue("fixture: part of its money is the window's", priced.windowShare() > 0 && priced.windowShare() < 1);
        // BFW1: the foreign part is what new term money costs it today, the quote and its own spread (wholesaleOffer()).
        close("the funds-transfer price: deposits, window and foreign money at today's offer, with one loan-term premium",
                ftp, dial + CentralBank.WINDOW_PENALTY * priced.windowShare()
                        + (priced.wholesaleOffer() - DebtManager.termPremium(Bank.WHOLESALE_TERM_MONTHS) - dial)
                        * priced.foreignShare() + DebtManager.termPremium(term), 1e-15);
        close("the window share counts only the secured overnight tranche",
                priced.windowShare(), Math.min(priced.wholesaleFunding(), pricedWindow.getAdvancesToBank()) / priced.borrowings(), 1e-12);
        close("the foreign share counts the residual term tranche",
                priced.foreignShare(), priced.getForeignWholesale() / priced.borrowings(), 1e-12);
        close("the two external shares reconcile with deposit funding",
                priced.windowShare() + priced.foreignShare() + priced.depositFunding() / priced.borrowings(), 1, 1e-12);
        double carried = Math.max(priced.getBook(),
                Math.max(priced.equity(), Bank.PAID_IN_PER_BRANCH) / priced.capitalTarget());
        close("the running costs: a year of payroll and upkeep over the book, or over what its capital carries",
                priced.runningCostRate(), (400 + 100) * 12 / carried, 1e-12);
        /*
         * THE EXPECTED LOSS IS THE THROUGH-THE-CYCLE BASE, and this bank's own
         * write-off does not reach into it: a borrower's risk is its spread
         * (the leverage, below), not the bank's last loss. The fixture wrote
         * off a month that runs at three times the base a year, so a price
         * struck from the record would read differently here.
         */
        assertTrue("fixture: this month's write-off runs past the base rate a year",
                12 * priced.getWriteOffs() / priced.getSectorBook() > 2 * Bank.BASE_LOSS_RATE);
        close("the expected loss: the through-the-cycle base, whatever the bank has just written off",
                priced.expectedLossRate(), Bank.BASE_LOSS_RATE, 0);
        close("the owners' return is the one the market prices its shares on",
                Bank.requiredReturn(), (DebtManager.WORLD_BASE_RATE + Equity.FOREIGN_PREMIUM) / Equity.PAYOUT, 1e-15);
        /*
         * AT THE BANK'S OWN TARGET since 0.7.8 - which replaces the fixed
         * three points over the minimum 0.7.7 priced at (CAPITAL_BUFFER, gone):
         * a bank this young has no year of losses on record, so it holds the
         * conservation buffer over the minimum. Section (8) asserts how the
         * target moves.
         */
        close("the capital charge: the weight, the bank's own target ratio, the owners' return over the ftp",
                priced.capitalCharge(dial, term, Bank.RISK_BUSINESS),
                Bank.RISK_BUSINESS * priced.capitalTarget() * (Bank.requiredReturn() - ftp), 1e-15);
        close("...and a bank with no year on record targets the minimum and the conservation buffer",
                priced.capitalTarget(), Bank.CAPITAL_RATIO + Bank.CONSERVATION_BUFFER, 1e-15);
        close("prime is the four added up",
                priced.prime(dial), ftp + priced.runningCostRate() + priced.expectedLossRate()
                        + priced.capitalCharge(dial, term, Bank.RISK_BUSINESS), 1e-15);
        close("...a household's line the same four at its own weight, with no term",
                priced.householdRate(dial), priced.fundsTransferPrice(dial, 0) + priced.runningCostRate()
                        + priced.expectedLossRate() + priced.capitalCharge(dial, 0, Bank.RISK_HOUSEHOLD), 1e-15);
        assertTrue("...and the capital charge never goes negative, whatever the dial",
                priced.capitalCharge(.40, term, Bank.RISK_BUSINESS) == 0);

        // A city with no bank is priced the same way, its marginal money the window's.
        Bank noBank = new Bank();
        close("a city with no bank yet: its money is the window's",
                noBank.windowShare(), 1, 0);
        close("...and it is quoted the same four parts, not a punitive rate",
                noBank.prime(dial), dial + CentralBank.WINDOW_PENALTY + DebtManager.termPremium(term)
                        + 0 + Bank.BASE_LOSS_RATE + noBank.capitalCharge(dial, term, Bank.RISK_BUSINESS), 1e-15);

        /*
         * ...A SOUND BUSINESS PAYS PRIME, and keeps the rate for the loan's
         * term. The lender is handed prime, lends to a sector at a tenth of
         * its assets, and then the dial doubles.
         */
        BusinessDebtManager lender = new BusinessDebtManager();
        String sound = Sectors.INDUSTRY;
        lender.setPrimeRate(priced.prime(dial));
        lender.setAssets(sound, 1_000_000);
        lender.updateRates();
        BusinessLoan written = lender.issueLoan(sound, 100_000, 1);
        // Its own risk is its expected loss off the curve over the book's
        // since 0.7.8 - nothing at a tenth of its assets.
        close("a lightly leveraged business pays prime plus its own expected loss and nothing else",
                written.getAnnualRate(), priced.prime(dial) + BusinessDebtManager.expectedLossSpread(.1), 1e-15);
        close("...which at a tenth of its assets is nothing: it pays prime",
                written.getAnnualRate(), priced.prime(dial), 1e-15);
        lender.setPrimeRate(priced.prime(.06));
        lender.updateRates();
        for (int m = 2; m < BusinessDebtManager.LOAN_TERM_MONTHS; m++) lender.processMonth();
        assertTrue("fixture: new borrowing reprices with the dial",
                lender.getRate(sound) > written.getAnnualRate());
        close("...and the loan written before it keeps its rate to the last month of its term",
                written.getAnnualRate(), priced.prime(dial) + BusinessDebtManager.expectedLossSpread(.1), 1e-15);
        assertTrue("...which is still running", lender.getPrincipal(sound) > 0);

        /* ============ 3. WHAT IT PAYS, WHAT IT TAKES, WHAT IT KEEPS (0.7.7) ============

           The rest of the batch that took the premium out: savers are paid a
           share of the dial the bank's funding sets (3); its fees reach it
           from the households to the cent, and a loan's is its share of the
           lending (4); the window it funds at charges the dial plus a quarter
           of a point (5); and its owners are paid on its profit after tax,
           with what landed after a close carried into the next month once (6).
           ================================================================= */
        out.println("\n--- (3) a flush bank passes on less of the dial than one borrowing at the window ---");

        /*
         * CAUSED BOTH WAYS: one bank sitting on its capital as reserves, one
         * lent ten times past what its branch gathered - and each given the
         * interest to pay any rate it chooses, so rule 2 never answers for
         * rule 1. A hundred and fifty months at a 5% dial, which the step
         * closes to within a part in a trillion.
         */
        double p = .05;
        Bank flush = new Bank(), windowed = new Bank();
        flush.injectCapital(1_000_000);
        flush.refresh(1, 200_000, 0, 0, 0, 0);
        windowed.injectCapital(100_000);
        windowed.refresh(1, 200_000, 0, 10_000_000, 0, 0);
        windowed.startMonth();
        windowed.lend(10_000_000);
        for (int m = 0; m < 150; m++) {
            for (Bank b : new Bank[] { flush, windowed }) {
                b.startMonth();
                b.takeInterest(50_000);
                b.fundToCover(p);
            }
        }
        out.printf("   at a 5%% dial: flush pays %.3f%% (position %.2f), at the window %.3f%% (position %.2f)%n",
                flush.depositRate() * 100, flush.fundingPosition(),
                windowed.depositRate() * 100, windowed.fundingPosition());
        assertTrue("fixture: one is flush and the other at the window",
                flush.fundingPosition() == 0 && windowed.fundingPosition() == 1
                        && windowed.wholesaleFunding() > 0);
        assertTrue("fixture: neither was held by its margin", !flush.isDepositPayoutHeld()
                && !windowed.isDepositPayoutHeld());
        close("a bank flush with reserves settles at DEPOSIT_SHARE_FLUSH of the dial",
                flush.depositRate(), Bank.DEPOSIT_SHARE_FLUSH * p, 1e-9);
        close("...one borrowing at the window at DEPOSIT_SHARE_AT_WINDOW of it",
                windowed.depositRate(), Bank.DEPOSIT_SHARE_AT_WINDOW * p, 1e-9);
        assertTrue("...so the flush bank passes on less", flush.depositRate() < windowed.depositRate());

        double settled = flush.depositRate();
        flush.startMonth();
        flush.takeInterest(50_000);
        flush.fundToCover(.08);
        close("a new dial reaches savers a step a month, not at once",
                flush.depositRate() - settled,
                Bank.DEPOSIT_RATE_SPEED * (Bank.DEPOSIT_SHARE_FLUSH * .08 - settled), 1e-12);

        // ...never above the window, however high it was paying ...
        Bank eager = new Bank();
        eager.injectCapital(1_000_000);
        eager.refresh(1, 200_000, 0, 0, 0, 0);
        eager.setDepositRate(.50);
        eager.startMonth();
        eager.takeInterest(1_000_000);
        eager.fundToCover(p);
        close("a bank paying far over the window comes down to the window's rate, no higher",
                eager.depositRate(), p + CentralBank.WINDOW_PENALTY, 1e-12);
        // ...and never below nothing.
        Bank dry = new Bank();
        dry.injectCapital(1_000_000);
        dry.refresh(1, 200_000, 0, 0, 0, 0);
        dry.setDepositRate(.02);
        for (int m = 0; m < 150; m++) {
            dry.startMonth();
            dry.takeInterest(1_000);
            dry.fundToCover(0);
        }
        assertTrue("...and at a dial of nothing it pays nothing, and never less",
                dry.depositRate() >= 0 && dry.depositRate() < 1e-12);

        out.println("\n--- (4) the fees: the households' reach the bank to the cent, a loan's is its share ---");

        /*
         * THE ACCOUNT FEE COMES OUT OF THE HOUSEHOLDS' MONEY. Two balances
         * alike in everything - a thousand working households with the money
         * for their month - one charged the bank's fee and one not: the
         * charged one ends the month poorer by the fee on every household,
         * and that is the figure the bank takes and the books show.
         */
        double[][] town = new double[FamilyStructure.values().length][PayTier.values().length];
        town[FamilyStructure.COUPLE.ordinal()][0] = 1_000;
        java.util.function.ToDoubleBiFunction<FamilyStructure, PayTier> townCensus =
                (s, t) -> town[s.ordinal()][t.ordinal()];
        double[] wages = new double[HouseholdBalance.ROWS];
        double[] noBills = new double[HouseholdBalance.ROWS];
        double[] shop = new double[HouseholdBalance.ROWS];
        wages[0] = 1_000 * 3.0;
        shop[0] = 1_000 * .5;
        // REWRITTEN FOR 0.7.42 (the anchor, spec-inflation.md 2.3): the fee's
        // base is a money constant struck at the EXPECTED price level
        // (Game.restrikeMoneyConstants() seeds it at the unit over the level)
        // and Game reads accountFee(1); it was the base read at the price
        // index. A level of 1.2, struck and read as the month does.
        Bank feeAt = new Bank() {{ refresh(1, 0, 0, 0, 0, 0); }};
        feeAt.seedConstants(1 / 1.2);
        double fee = feeAt.accountFee(1);
        HouseholdBalance feeless = new HouseholdBalance(), charged = new HouseholdBalance();
        charged.setAccountFee(fee);
        charged.setHousedShares(c -> 1);
        feeless.setHousedShares(c -> 1);
        for (HouseholdBalance hb : new HouseholdBalance[] { feeless, charged }) {
            hb.advanceMonth(townCensus, wages, 1.0, noBills, shop, .2, .05, 1);
        }
        close("a month's fee is ACCOUNT_FEE at the expected price level, in today's money",
                fee, Bank.ACCOUNT_FEE * 1.2, 1e-15);
        close("the fee is the exact extra cash cost after emergency bills and their card draws",
                feeless.totalSavings() - charged.totalSavings() + charged.totalBorrowed() - feeless.totalBorrowed()
                        - charged.totalEmergencyBills() + feeless.totalEmergencyBills(), fee * 1_000, 1e-9);
        close("...which is what the balance says they paid", charged.totalAccountFees(), fee * 1_000, 1e-9);
        double byRow = 0;
        for (double v : charged.accountFeesByRow(townCensus)) byRow += v;
        close("...and what the books were told they would pay, row by row, before they settled",
                byRow, charged.totalAccountFees(), 1e-9);
        HouseholdAccounts books0 = new HouseholdAccounts();
        books0.setAccountFees(charged.accountFeesByRow(townCensus));
        close("...on its own line of the household books", books0.getAccountFees(), charged.totalAccountFees(), 1e-9);
        Bank feeBank = new Bank();
        feeBank.startMonth();
        double feeCashBefore = feeBank.getCash();
        feeBank.takeAccountFees(charged.totalAccountFees());
        close("...and the bank's cash takes it to the cent", feeBank.getCash() - feeCashBefore, charged.totalAccountFees(), 1e-12);
        close("...as income on its Fees line", feeBank.feeIncome(), charged.totalAccountFees(), 1e-12);
        HouseholdBalance homeless = new HouseholdBalance();
        homeless.setAccountFee(fee);
        homeless.setHousedShares(c -> 0);
        homeless.advanceMonth(townCensus, wages, 1.0, noBills, shop, .2, .05, 1);
        close("a household with no home has no account to be charged for", homeless.totalAccountFees(), 0, 0);

        /*
         * ...AND A LOAN'S FEE IS ITS SHARE OF THE LENDING. A household's is
         * added to what it owes - caused with a row whose wage cannot cover
         * its rent, so it borrows every month once its savings are gone.
         */
        double[][] poor = new double[FamilyStructure.values().length][PayTier.values().length];
        poor[FamilyStructure.COUPLE.ordinal()][0] = 500;
        java.util.function.ToDoubleBiFunction<FamilyStructure, PayTier> poorCensus =
                (s, t) -> poor[s.ordinal()][t.ordinal()];
        double[] lean = new double[HouseholdBalance.ROWS];
        double[] eat = new double[HouseholdBalance.ROWS];
        lean[0] = 500 * 1.2;
        eat[0] = 1_000 * .25;
        HouseholdBalance borrowing = new HouseholdBalance();
        double drawn = 0, feesOwed = 0, worstFee = 0;
        for (int m = 0; m < 60; m++) {
            double owedBefore = borrowing.totalDebt();
            borrowing.advanceMonth(poorCensus, lean, 1.0, noBills, eat, .25, .05, 1);
            drawn += borrowing.totalBorrowed();
            feesOwed += borrowing.totalLoanFees();
            worstFee = Math.max(worstFee, Math.abs(borrowing.totalLoanFees() - Bank.LOAN_FEE * borrowing.totalBorrowed()));
        }
        out.printf("   a poor row drew $%,.1fk of credit and was charged $%,.2fk of fees on it%n", drawn, feesOwed);
        assertTrue("fixture: the households really did borrow", drawn > 0);
        close("a household's loan fee is LOAN_FEE of what it drew, every month", worstFee, 0, 1e-9);

        out.println("\n--- (5) the window charges the policy rate plus a quarter of a point ---");

        Bank atWindow = new Bank();
        atWindow.injectCapital(10_000);
        atWindow.refresh(1, 100_000, 0, 500_000, 0, 0);
        atWindow.startMonth();
        atWindow.lend(500_000);
        CentralBank billingWindow = new CentralBank();
        billingWindow.setWindowCapacity(atWindow::windowCreditLimit);
        atWindow.setSettledWindow(billingWindow::getAdvancesToBank);
        atWindow.setWindowInterestDue(billingWindow::getWindowInterestDue);
        billingWindow.settleWindow(atWindow.windowFunding());
        atWindow.settleForeignFunding(billingWindow.getAdvancesToBank());
        double wholesaleOwed = atWindow.wholesaleFunding();
        double owedTheWindow = billingWindow.getAdvancesToBank();
        double owedAbroad = atWindow.getForeignWholesale();
        atWindow.fundToCover(.04, billingWindow.getWindowDeferred(), owedTheWindow);
        atWindow.payWindowInterest(billingWindow.chargeWindow(atWindow.getWindowFundingCost()));
        assertTrue("fixture: it really uses both the window and term wholesale funding", owedTheWindow > 0 && owedAbroad > 0);
        close("the actual creditors funded the whole external tranche", owedTheWindow + owedAbroad, wholesaleOwed, MoneyAudit.CENT);
        close("the window's rate is the dial plus its penalty",
                atWindow.getWindowFundingCost() * 12 / owedTheWindow, .04 + CentralBank.WINDOW_PENALTY, 1e-15);
        close("the window bill is charged only on its secured tranche",
                atWindow.getWindowFundingCost(), owedTheWindow * (.04 + CentralBank.WINDOW_PENALTY) / 12, 1e-9);
        close("the foreign bill is charged on its own term tranche",
                atWindow.getForeignFundingCost(), owedAbroad * atWindow.getForeignFundingRate() / 12, 1e-9);
        close("the all-in funding rate reconciles both actual bills",
                atWindow.fundingRate(), (owedTheWindow * (.04 + CentralBank.WINDOW_PENALTY)
                        + owedAbroad * atWindow.getForeignFundingRate()) / wholesaleOwed, 1e-15);
        close("...and the penalty is a quarter of a point: the Bank of Canada's Bank Rate is its target plus 25 basis points",
                CentralBank.WINDOW_PENALTY, .0025, 1e-15);

        out.println("\n--- (6) the bank's owners are paid on what the tax leaves, and on all of it ---");

        Bank taxed = new Bank();
        taxed.setProfitLastMonth(10_000);
        close("the profit the owners are paid a share of is after the tax", taxed.getProfitAfterTaxLastMonth(.25),
                10_000 - taxed.chargeTax(.25), 1e-9);
        close("...the same tax the city takes", taxed.getTaxPaid(), 2_500, 1e-9);
        Bank lossMaker = new Bank();
        lossMaker.setProfitLastMonth(-5_000);
        close("...and a loss is a loss, with no tax to take off it", lossMaker.getProfitAfterTaxLastMonth(.25), -5_000, 1e-12);

        /*
         * WHAT LANDS AFTER THE CLOSE. The desk's re-mark and the dividends on
         * what it holds move this bank's equity after closeMonth() - the
         * owners are paid and the shares trade below it in the month - and
         * until 0.7.7 they were never taxed or paid out. Caused here: a month
         * closed on its interest, then the desk re-marked and paid.
         */
        Bank late = new Bank();
        late.injectCapital(100_000);
        late.refresh(1, 1_000, 0, 0, 0, 0);
        late.startMonth();
        late.takeInterest(1_000);
        late.closeMonth();
        double struck = late.getProfitLastMonth();
        late.markSecurities(250);
        late.receiveDividend(50);
        close("what lands after the close is counted", late.lateProfit(), 300, 1e-9);
        close("...while the month's own statement shows it where it happened",
                late.profitBeforeTax(), struck + 300, 1e-9);
        late.startMonth();
        late.takeInterest(100);
        late.closeMonth();
        close("...and next month's taxed profit carries it", late.getProfitLastMonth(), 100 + 300, 1e-9);
        close("...once", late.getCarriedLate(), 300, 1e-9);
        late.startMonth();
        late.closeMonth();
        close("...and not again", late.getProfitLastMonth(), 0, 1e-9);

        theBankAsABusinessWithItsCapital();

        /* ================= 4. a real city, and its money ================= */
        out.println("\n--- a bank in a city that has one ---");

        Path root = TempDirs.create("bankcheck");
        /*
         * THE CURRENCY IS HELD STILL THROUGHOUT THIS FILE.
         *
         * Every fixture here asks a question about banking - what capital
         * supports, what a branch is worth, whether the books balance. None of
         * them is a question about the exchange rate, and a drifting rate moves
         * every world price in the city underneath them. Pinned after each
         * run(), so what is measured is the bank.
         */
        Game city = new Game(new GameFiles(root.resolve("data"), root.resolve("no-legacy")));
        System.setOut(quiet);
        try {
            city.run();
            // THE TREASURY THIS FIXTURE WAS WRITTEN AGAINST (0.7.10): its build list
            // is bought out of cash, and a city founds on D$100M since 0.7.10, not the
            // D$2.5B it assumed - so it is given that, the Wealthy preset's, explicitly.
            city.setCashForTest(Founding.WEALTHY_CASH);
            city.getForeignAccounts().pinRate(1.0);
            /*
             * THE DIAL UNDER THE WORLD'S RATE, since 0.7.0, so the carry
             * section below has a funding currency to find. It used to get one
             * for free: the city's paper was quoted CITY_DISCOUNT under the
             * dial, 1% against the world's 2%, and the carry trade was priced
             * off that. The floor is the policy rate itself now, so the
             * fixture causes the condition rather than inheriting it.
             */
            city.getDebtManager().setPolicyRate(DebtManager.MIN_POLICY_RATE);
            /*
             * ...AND ITS BRANCHES RUN AT WHAT THEY COST UNTIL 0.7.19, RE-CAUSED.
             * The branch's template operating cost was charged to the bank for
             * every branch in 0.7.19's first pass (Bank.payRunning()), which
             * priced the carry trade's capital charge over the world's 2% and
             * nobody borrowed. The question here is how the books are kept,
             * not what a branch costs to run, so the branch is run without it,
             * as it was when the fixture was written.
             */
            template(city, "Commercial Bank").setUpkeep(0);
            /*
             * THE BANK STOOD AND ITS BOOKS WRITTEN, BY HAND (FS9). This city
             * was played seventy-two months for a branch to come out of the
             * construction queue, for a sector to borrow and for foreigners to
             * take a carry book abroad - three things the played town gave or
             * did not, and the town moved under them. Now the town and its
             * branch are stood at once (buildStack, no construction: a sector
             * with nothing standing has no assets, and a loan to it is
             * written off in the month), two sectors are lent LOAN_BY_HAND
             * through the business lender's own door (issueLoan(), a claim,
             * no money moved, as the other harnesses take one on), and
             * foreigners borrow abroad by the carry's own rule
             * (CapitalFlows.carryTakeMonth(), at the dial's floor under the
             * world's rate, with CARRY_HEADROOM_BY_HAND to lend from) and the
             * bank lends it as Game does (Bank.lendCarry()). The town is
             * played only BOOKING_MONTHS, the months the bank needs to book
             * them: the identities below hold at the close of that month.
             */
            city.getLandManager().setOwnedSqFt(30_000_000);
            city.buildStack(template(city, "House"), 300, true);
            city.buildStack(template(city, "Convenience Store"), 6, true);
            city.buildStack(template(city, "Industrial Bakery"), 2, true);
            city.buildStack(template(city, "Construction Depot"), 4, true);
            city.buildStack(template(city, "Coal Power Plant"), 1, true);
            city.buildStack(template(city, "Commercial Bank"), 1, true);
            BusinessDebtManager handLender = city.getEconomyManager().getBusinessDebtManager();
            handLender.issueLoan(Sectors.RETAIL, LOAN_BY_HAND, city.getMonth());
            handLender.issueLoan(Sectors.INDUSTRY, LOAN_BY_HAND, city.getMonth());
            city.getBank().lendCarry(city.getCapitalFlows().carryTakeMonth(
                    DebtManager.MIN_POLICY_RATE, DebtManager.WORLD_BASE_RATE, 0, CARRY_HEADROOM_BY_HAND));
            city.simulateMonths(BOOKING_MONTHS);
        } finally {
            System.setOut(out);
        }

        Bank live = city.getBank();
        out.printf("   %,.0f branch(es), deposits $%,.0fk, book $%,.0fk, cash $%,.0fk%n",
                live.getBranches(), live.getDeposits(), live.getBook(), live.getCash());
        out.printf("   sectors owe $%,.0fk, the city owes $%,.0fk, families owe $%,.0fk%n",
                live.getSectorBook(), live.getCityBook(), live.getHouseholdBook());

        assertTrue("the fixture actually built a bank", live.getBranches() >= 1);
        assertTrue("...and somebody in it has actually borrowed", live.getBook() > 0);

        /*
         * FOUR BOOKS SINCE THE CARRY TRADE (2026-09-12), and the fourth is the
         * only one with no debt object behind it: what foreigners have borrowed
         * to take abroad. It has to be IN getBook(), because equity is cash plus
         * book, and a loan that took cash out and credited nothing would have
         * cut the bank's capital by the whole principal and resolved it on the
         * first foreign borrower.
         *
         * This fixture causes one rather than hoping for it - the dial is set
         * to its floor above, which puts the city under the world's rate and
         * makes it the funding currency the trade needs.
         */
        assertTrue("fixture: somebody abroad has actually borrowed",
                live.getCarryBook() > 0);
        close("the bank's book is every loan in the city, plus what left it, and the businesses' bonds it holds",
                live.getBook(),
                live.getSectorBook() + live.getCityBook() + live.getHouseholdBook()
                        + live.getCarryBook() + live.getBondBook(), 1e-9);
        close("...and the carry book IS the stock that owns it",
                live.getCarryBook(), city.getCapitalFlows().getCarryStock(), 1e-9);

        close("the sector book IS the business lender's principal",
                live.getSectorBook(),
                city.getEconomyManager().getBusinessDebtManager().getAllPrincipal(), 1e-6);
        // The DOMESTIC principal since 0.7.0: dollar paper is held abroad, and
        // this line used to assert the bank held it too - see Game.refreshBank().
        close("the city book IS the treasury's principal at home",
                live.getCityBook(), city.getDebtManager().getDomesticPrincipal(), 1e-6);
        close("the household book IS what the families owe",
                live.getHouseholdBook(), city.getHouseholdBalance().bookOwed(), 1e-6);

        /*
         * MONEY. The audit is struck every month by the game itself, so this is
         * not a second calculation - it is a check that the pool this feature
         * added did not open a hole in the identity that already existed.
         */
        MoneyAudit.Result audit = city.getLastMoneyAudit();
        out.printf("   %s%n", audit);
        assertTrue("the bank is one of the audited pools",
                java.util.Arrays.asList(MoneyAudit.POOL_NAMES).contains("bank"));
        assertTrue("...and the month still balances to the cent",
                Math.abs(audit.residual) < MoneyAudit.tolerance(audit.moved()));

        /* ================= 5. the save carries the bank's cash ================= */
        out.println("\n--- and it survives a reload ---");

        double cashBefore = live.getCash();
        double pooledBefore = MoneyAudit.pooled(city);
        assertTrue("the fixture's bank is actually holding something",
                Math.abs(cashBefore) > 1);

        System.setOut(quiet);
        city.saveGame(1, "the bank city");
        Game reloaded = new Game(new GameFiles(root.resolve("data"), root.resolve("no-legacy")));
        try {
            reloaded.run();
            reloaded.getForeignAccounts().pinRate(1.0);
            reloaded.loadGameSave(1);
        } finally {
            System.setOut(out);
        }

        close("the bank's cash reloads exactly", reloaded.getBank().getCash(), cashBefore, .005);
        close("...so the city's whole money supply does too",
                MoneyAudit.pooled(reloaded), pooledBefore, .05);

        /*
         * AND THE PRICE OF CREDIT RELOADS WITH IT.
         *
         * The live path sets the bank's prices at the top of every month - the
         * premium until 0.7.7, the floor under the city's paper and prime
         * since - which the load path never reaches, so it sets them itself:
         * before it did, a player could save at a strained bank, reload, and
         * be quoted the clean curve for the loan the game had just priced
         * dearly.
         */
        out.printf("   the bank reloads with %,.0f branch(es), $%,.0fk deposited, $%,.0fk lent%n",
                reloaded.getBank().getBranches(), reloaded.getBank().getDeposits(),
                reloaded.getBank().getBook());

        /*
         * WHAT THE FAMILIES HAVE SAVED, ROW FOR ROW.
         *
         * Exact, because it is a carried stock. Their HOUSEHOLD COUNTS are not
         * exact across a load - the tier split is re-derived and comes back
         * within a couple of percent - which is a pre-existing gap in the
         * household split and has nothing to do with the bank. Asserted per row
         * rather than on the city total, so the carried half cannot start
         * drifting behind the re-derived half without this failing.
         */
        boolean savingsExact = true;
        for (int q = 0; q < HouseholdBalance.ROWS; q++) {
            if (Math.abs(city.getHouseholdBalance().getSavings(q)
                    - reloaded.getHouseholdBalance().getSavings(q)) > 1e-9) savingsExact = false;
        }
        assertTrue("every tier's savings reload to the cent", savingsExact);

        close("...and so does what the bank is charging for money",
                reloaded.getDebtManager().quoteRate(10_000),
                city.getDebtManager().quoteRate(10_000), 1e-9);
        close("...and the standing rate the debt screen shows",
                reloaded.getDebtManager().getRate(),
                city.getDebtManager().getRate(), 1e-9);

        /* ================= 6. a family that cannot carry it ================= */
        out.println("\n--- and the families it discharges ---");

        /*
         * CAUSED, NOT WAITED FOR.
         *
         * Driven directly through HouseholdBalance with a month a household
         * cannot survive: a wage that does not cover the rent, so the gap is
         * borrowed every month and the debt climbs until it is past the ceiling
         * while there is still nothing left to eat with. A fixture that ran a
         * city and hoped somebody went broke would pass or fail on the tuning.
         */
        HouseholdBalance broke = new HouseholdBalance();
        int rows = HouseholdBalance.ROWS;
        /*
         * PER CELL, since 2026-09-10: the balance is handed a census rather
         * than row counts. A thousand unskilled households of two and a half
         * people - five hundred couples and five hundred couples with a teen -
         * with the row's take-home between their two thousand earners.
         */
        double[][] mix = new double[FamilyStructure.values().length][PayTier.values().length];
        java.util.function.ToDoubleBiFunction<FamilyStructure, PayTier> census =
                (s, t) -> mix[s.ordinal()][t.ordinal()];
        int r = 0;
        mix[FamilyStructure.COUPLE.ordinal()][r] = 500;
        mix[FamilyStructure.COUPLE_TEEN.ordinal()][r] = 500;
        double[] disposable = new double[rows];
        double[] fees = new double[rows];
        double[] spent = new double[rows];
        double people = 2500;
        disposable[r] = 1000 * 1.2;      // $1.2k a household a month
        fees[r] = 0;
        double rent = 1.0;               // most of it goes on rent
        double foodPerHead = .25;        // ...and food costs more than what is left

        double firstBankruptMonth = -1;
        double writtenOff = 0;
        double discharged = 0;
        double left = 0;
        for (int m = 1; m <= 120; m++) {
            // Spends what a family must to eat, whether it has it or not.
            spent[r] = people * foodPerHead;
            broke.advanceMonth(census, disposable, rent, fees, spent,
                    foodPerHead, .05, 1);
            writtenOff += broke.getWrittenOff();
            discharged += broke.getBankrupt(r);
            left += broke.getLeavingCity();
            if (broke.getBankrupt(r) > 0 && firstBankruptMonth < 0) firstBankruptMonth = m;
        }

        out.printf("   after 120 months: debt $%,.2fk/household, first discharge in month %.0f%n",
                broke.getDebt(r), firstBankruptMonth);
        out.printf("   $%,.0fk written off, %,.0f households discharged, %,.0f people gone%n",
                writtenOff, discharged, left);

        assertTrue("a household that cannot pay its rent does go broke",
                firstBankruptMonth > 0);
        assertTrue("...only a share falls behind and is charged off, not the whole cell",
                broke.getBankrupt(r) > 0 && broke.getBankrupt(r) < 1000);
        assertTrue("the write-off is real money, not a rounding",
                writtenOff > 0);
        assertTrue("...and the discharged tier is locked out afterwards",
                broke.isLockedOut(r));
        assertTrue("...for the full term", broke.getLockout(r) > 0
                && broke.getLockout(r) <= HouseholdBalance.LOCKOUT_MONTHS);
        assertTrue("some of them leave the city", left > 0);
        assertTrue("...but not all of them", left < discharged);

        /*
         * THE DEBT DOES NOT CLIMB FOREVER.
         *
         * The point of a bankruptcy is that it ENDS a position. Without it this
         * row's debt compounds at 36% until it is larger than every dollar in
         * the game, which is what it did before this went in.
         */
        double ceiling = HouseholdBalance.CREDIT_LIMIT_MONTHS * disposable[r] / 1000;
        out.printf("   the credit ceiling is $%,.2fk; the row is sitting at $%,.2fk%n",
                ceiling, broke.getDebt(r));
        assertTrue("debt is bounded by the ceiling, not compounding past it",
                broke.getDebt(r) <= ceiling * 1.05);

        /*
         * THE BANKRUPT'S SAVINGS REPAY THE BANK FIRST (HL1, 2026-11-11).
         *
         * The families above go broke with nothing saved: a family with an
         * income meets its shortfall out of its savings first, and reaches its
         * ceiling only once they are gone. The cell that holds BOTH on the day
         * it discharges is the one whose income has stopped - with no income
         * any debt is past the ceiling (Household.discharge(), 2026-09-11),
         * whatever it has saved. Until HL1 that share's whole debt was written
         * off and its savings went with it, to nobody (up to 3.5% of a city's
         * GDP a year gone from the households' books). Caused: the same
         * families, run to the month before their first discharge, then handed
         * savings by the fixture - half their debt, and twice it - in the
         * month their pay stops.
         */
        double[] noPay = new double[rows];
        // HC1: charge-offs come from the late stock. Give an otherwise
        // identical debtor a late share and buffers on both sides of its debt.
        for (double savingsOverDebt : new double[]{.5, 1.5}) {
            HouseholdBalance owing = new HouseholdBalance();
            Household cell = owing.cell(FamilyStructure.COUPLE, PayTier.UNSKILLED);
            cell.households = 100; cell.disposable = 1.2;
            cell.debt = 2; cell.revolving = .5; cell.lateDebt = 1; cell.lateShare = .2;
            cell.savings = savingsOverDebt * cell.lateDebt / cell.lateShare;
            double debtBefore = cell.debt, savedBefore = cell.savings;
            double wrote = cell.chargeOff(), seized = owing.getSeizedAtBankruptcy();
            // City-level lastSeized is struck by advanceMonth; direct fixture reads the cell.
            seized = cell.seizedSavings * cell.households;
            double ended = (debtBefore - cell.debt) * cell.households;
            double offShare = .2 / Bank.CARD_CHARGE_OFF_MONTHS;
            assertTrue("fixture: the specified late share is charged off", ended > 0);
            assertTrue("...its savings repay the bank before anything is written off", seized > 0);
            close("...ended debt is exactly repayment and the bank's loss", ended, seized + wrote, 1e-9);
            close("...seized savings leave their owner exactly once", (savedBefore - cell.savings) * cell.households, seized, 1e-9);
            assertTrue("...repayment is in the bank's existing payment channel", owing.totalRepaid() >= seized);
            assertTrue("...the bankrupt share cannot repay more than it owed", seized <= ended * (1 + 1e-12) && cell.savings >= 0);
            if (savingsOverDebt < 1) {
                assertTrue("...insufficient savings leave a bank loss", wrote > 0);
                // HL2: only a share that cannot repay is discharged: bankrupt, shut out of credit, a quarter of it leaving.
                close("...and that share is discharged: bankrupt", cell.bankrupt, offShare * cell.households, 1e-9);
                close("...shut out of credit", cell.shutOut, offShare, 1e-12);
                close("...and leaving as the bankrupt do", cell.bankruptcyLeaving, offShare * HouseholdBalance.LEAVE_ON_BANKRUPTCY, 1e-12);
            } else {
                close("...sufficient savings cover the ended debt", wrote, 0, 1e-9);
                assertTrue("...the unused savings remain with their owners", cell.savings > 0);
                // HL2 (call 2): a family whose savings cover its debt has repaid it, and a real household that can pay is not bankrupt.
                assertTrue("a family whose savings cover its debt repays it and is not discharged: none bankrupt (" + cell.bankrupt
                        + "), none shut out (" + cell.shutOut + "), none leaving (" + cell.bankruptcyLeaving + ")",
                        cell.bankrupt == 0 && cell.shutOut == 0 && cell.bankruptcyLeaving == 0);
            }
        }

        Household lock = new WorkingHousehold(FamilyStructure.SINGLE_ADULT, PayTier.UNSKILLED);
        lock.shutOut = 1;
        close("a fully excluded share has no credit room", lock.creditRoom(1.2), 0, 0);
        lock.shutOut = .25;
        assertTrue("the unexcluded neighbours retain their card access", lock.creditRoom(1.2) > 0);
        lock.shutOut = 0;
        assertTrue("when exclusion ends the household can pass the card test", lock.creditRoom(1.2) > 0);

        /* ================= 6b. what a family cannot fund, bill by bill (HL2, REV-HL2 r2) ================= */
        out.println("\n--- what a family cannot fund falls on its shopping first, and its card's interest and student instalment stay owed (HL2) ---");
        /*
         * CAUSED, as section 6's is: a take-home short of the rent itself, so once the savings and the card are spent the month's hole
         * is past the whole shopping and into the fixed bills. Household.settle() charges the fixed bills to the income first and funds
         * only the gap past them, so the shops go unpaid first (the UK's "priority debts", the heat-or-eat studies); past the shopping the
         * fixed bills share what is left, pro rata (HouseholdBalance.spreadUnfunded()). A lender does not forgive a missed payment: the
         * card's unpaid interest goes on its balance and the student instalment back on the loan (Household.keepOwed()), neither a sale
         * nobody paid. LongPlaytest's industrial city never meets the instalment's arrears (no graduate there falls short of its fixed
         * bills), so this is their caused month.
         */
        HouseholdBalance shortOfRent = new HouseholdBalance();
        double[][] couples = new double[FamilyStructure.values().length][PayTier.values().length];
        couples[FamilyStructure.COUPLE.ordinal()][r] = 1000;
        double[] srTake = new double[rows], srFees = new double[rows], srEats = new double[rows];
        srTake[r] = 1000 * .8;                                          // $0.8k a household a month, under the $1k rent
        srEats[r] = 2000 * foodPerHead;                                 // ...and its two people eat
        double owedEach = .1 * Household.STUDENT_LOAN_MONTHS;          // a graduate's loan: a $0.1k instalment
        int keptMonth = -1, srCells = 0;
        double srShopUnpaid = 0, srRentUnpaid = 0, srInterestShare = 0, srInstalmentShare = 0, srUnfunded = 0, srParts = 0;
        double srInterestKept = 0, srInstalmentKept = 0, srLent = 0, srCellUnfunded = 0;
        Household srCell = null;
        for (int m = 1; m <= 120 && keptMonth < 0; m++) {
            shortOfRent.advanceMonth((s, t) -> couples[s.ordinal()][t.ordinal()], srTake, rent, srFees, srEats, foodPerHead, .05, 1);
            if (m == 1) for (Household c : shortOfRent.cells()) if (c.row() == r && c.households > 0) c.studentDebt = owedEach;
            double interestKept = shortOfRent.getCardInterestKept(), instalmentKept = shortOfRent.getInstalmentKept();
            if (!(interestKept > 0 && instalmentKept > 0)) continue;
            keptMonth = m;
            for (Household c : shortOfRent.cells()) if (c.row() == r && c.households > 0) { srCells++; srCell = c; srCellUnfunded = c.unfunded() * c.households; }
            srShopUnpaid = shortOfRent.getUnpaid(HouseholdBalance.Unpaid.SHOPPING);
            srRentUnpaid = shortOfRent.getUnpaid(HouseholdBalance.Unpaid.RENT);
            srInterestShare = interestKept / shortOfRent.totalInterest();
            srInstalmentShare = instalmentKept / (shortOfRent.totalStudentRepaid() + instalmentKept);
            srUnfunded = shortOfRent.getUnfunded();
            for (HouseholdBalance.Unpaid part : HouseholdBalance.Unpaid.values()) srParts += shortOfRent.getUnpaid(part);
            srInterestKept = interestKept;
            srInstalmentKept = instalmentKept;
            srLent = shortOfRent.totalBorrowed();
        }
        out.printf("   month %d: the shopping %,.4f, unpaid %,.4f; the rent unpaid %,.4f; kept owed: the card's interest %,.4f (%.4f of it), the instalment %,.4f (%.4f of it)%n",
                keptMonth, srEats[r], srShopUnpaid, srRentUnpaid, srInterestKept, srInterestShare, srInstalmentKept, srInstalmentShare);
        assertTrue("fixture: within ten years the family's take-home fell short of its fixed bills: rent unpaid (" + srRentUnpaid
                + "), the card's interest and the instalment kept owed (month " + keptMonth + ")", keptMonth > 0 && srRentUnpaid > 0);
        assertTrue("fixture: one cell settles the row, so its month is the row's (" + srCells + ")", srCells == 1);
        close("the shopping went unpaid first, all of it, before any fixed bill", srShopUnpaid, srEats[r], 1e-9);
        close("past it the fixed bills share the hole pro rata: the card's interest the same share as the instalment",
                srInterestShare, srInstalmentShare, 1e-9);
        assertTrue("...a share short of the whole (" + srInterestShare + "): the take-home paid part of the fixed bills",
                srInterestShare > 0 && srInterestShare < 1);
        close("the interest and the instalment kept owed are no sale nobody paid: the unfunded is the bills' parts alone", srUnfunded, srParts, 1e-9);
        assertTrue("...the card's unpaid interest is on its balance, lent with the month's borrowing (" + srLent + " of it " + srInterestKept + ")",
                srLent >= srInterestKept * (1 - 1e-12));
        // REV-HL2 r3: owed, not gone without, so off the cell's own unfunded too, which isCutOff() and the eviction read
        close("...and off the cell's own unfunded: what it went without is the bills' parts alone", srCellUnfunded, srParts, 1e-9);
        // ...and a payment missed at the ceiling is arrears: the interest kept goes on the balance late, where chargeOff() ends or cures it
        if (srCell != null) {
            double lateWas = srCell.lateDebt(), debtWas = srCell.debt, onCard = srInterestKept / srCell.households;
            srCell.keepOwed(onCard, 0);
            close("the card's interest kept owed is late on its balance, for the charge-off to end or cure (REV-HL2 r3)", srCell.lateDebt() - lateWas, onCard, 1e-12);
            close("...the same sum on the balance", srCell.debt - debtWas, onCard, 1e-12);
        }
        // REV-HL2's dry run: a row billed its fees with nobody left in it to charge (the clinic's, the schools', the fares and the fuel
        // are last month's: LandmassCheck's Rotterdam, 1.63 on an emptied row in m1178) is a bill nobody paid, given back to its seller
        // with the unfunded rows' fees (Game.routeUnpaid() reads getUnpaidRowFees() row by row), and not the households' own line.
        int emptied = (r + 1) % rows;
        HouseholdBalance nobodyLeft = new HouseholdBalance();
        double[] nlFees = new double[rows];
        nlFees[emptied] = 1.63;
        nobodyLeft.advanceMonth((s, t) -> couples[s.ordinal()][t.ordinal()], srTake, rent, nlFees, srEats, foodPerHead, .05, 1);
        boolean nlNobody = true;
        for (Household c : nobodyLeft.cells()) if (c.row() == emptied && c.households > 0) nlNobody = false;
        assertTrue("fixture: a row billed fees with no household in it", nlNobody);
        close("its fees go back to their seller as that row's unpaid fees", nobodyLeft.getUnpaidRowFees(emptied), nlFees[emptied], 1e-12);
        close("...in what nobody paid, which the sellers take back", nobodyLeft.getUnpaidSales() - nobodyLeft.getUnfunded() - nobodyLeft.getUnsettledShopping(), nlFees[emptied], 1e-12);
        close("...and none of it on the households' own line (UnsettledFees nought)", nobodyLeft.getUnsettledFees(), 0, 1e-12);

        /* ================= 7. and the city opens its own ================= */
        out.println("\n--- and a city with nobody watching opens one itself ---");

        /*
         * Jerus: "add the bank to investor so that banks expand themselves."
         *
         * CAUSED, as ever. This city is never told to build a bank; it is given
         * a reason to borrow and left alone. If the advisor cannot find its way
         * to a branch on its own then no unattended city ever gets one, and the
         * whole feature is a punishment for not knowing about it.
         *
         * Until FS9 "left alone" was 180 months, played, for the advisor to
         * notice there was no bank; what that waited for was a town with a
         * book and workers at the month it was asked. Now the town is built
         * with both, and the rule is called at that month, from both sides:
         * a town that could not staff a branch opens none, one that could
         * is told in words about its credit that a branch is wanted.
         */
        Path lonely = TempDirs.create("bankcheck-advisor");
        Game unattended = new Game(new GameFiles(lonely.resolve("data"), lonely.resolve("no-legacy")));
        System.setOut(quiet);
        try {
            unattended.run();
            // THE TREASURY THIS FIXTURE WAS WRITTEN AGAINST (0.7.10): its build list
            // is bought out of cash, and a city founds on D$100M since 0.7.10, not the
            // D$2.5B it assumed - so it is given that, the Wealthy preset's, explicitly.
            unattended.setCashForTest(Founding.WEALTHY_CASH);
            /*
             * ...AND THEN THE CITY'S OWN BANK IS PULLED DOWN.
             *
             * Every city has founded with one since 2026-09-09, which is right
             * for the game and fatal for this fixture: the question below is
             * what a city with NO bank does, and a fixture that stands next to
             * its condition instead of causing it proves nothing. Scrapped
             * rather than the founding suppressed, because scrapping is
             * something the model can actually do and the state it leaves is a
             * state the game can reach.
             */
            unattended.getBuildingManager().retire(
                    template(unattended, "Commercial Bank"), 1);
            unattended.getLandManager().release(
                    template(unattended, "Commercial Bank").getLandSqFt());
            unattended.getForeignAccounts().pinRate(1.0);
            // ...the town it was given to look after, stood at once (FS9): shops with assets to borrow against, and the ground for a branch.
            unattended.getLandManager().setOwnedSqFt(30_000_000);
            unattended.buildStack(template(unattended, "House"), 400, true);
            unattended.buildStack(template(unattended, "Convenience Store"), 8, true);
            unattended.buildStack(template(unattended, "Construction Depot"), 4, true);
            unattended.buildStack(template(unattended, "Coal Power Plant"), 1, true);
            unattended.buildStack(template(unattended, "Water Treatment Plant"), 1, true);
            /*
             * AND SOMEBODY HAS TO BE BORROWING, or the question does not arise
             * - and is caused, by hand (FS9).
             *
             * The assertion below is that a city with no bank WANTS one, and a
             * bank is wanted because there is a loan book to carry. This
             * fixture first got its book from a retail sector that was quietly
             * broke, then from the city's own ten-year bond rolled over for
             * 180 months, and twice stopped asking its own question when the
             * book was gone by the time it was read ("nobody is borrowing yet",
             * true of a city it had not meant to build). Now the book is the
             * one loan, written by hand, and the town is played only as long
             * as the bank needs to read it: BOOKING_MONTHS.
             */
            unattended.getEconomyManager().getBusinessDebtManager()
                    .issueLoan(Sectors.RETAIL, LOAN_BY_HAND, unattended.getMonth());
            unattended.simulateMonths(BOOKING_MONTHS);
        } finally {
            System.setOut(out);
        }

        long branchesBuilt = unattended.getBuildingManager().countByName("Commercial Bank");
        out.printf("   a small unbanked city: %d branch(es), prime %.2f%% on a dial of %.2f%%%n",
                branchesBuilt,
                unattended.getBank().prime(unattended.getDebtManager().getPolicyRate()) * 100,
                unattended.getDebtManager().getPolicyRate() * 100);
        assertTrue("fixture: the town stands with no branch, and somebody in it is borrowing",
                branchesBuilt == 0 && unattended.getBank().getBranches() <= 0
                        && unattended.getBank().getWeightedBook() > 0);

        /*
         * THE RULE'S OTHER SIDE FIRST: A TOWN THAT CANNOT STAFF A BRANCH OPENS
         * NONE (FS9). The branch asks the city for its twenty-nine posts
         * (Sector.staffing()), and the advisor holds on it whatever the
         * lending says - a true answer, and a different question from the
         * next one. The town as the founding left it, with the book above,
         * is asked first, and what it could staff is read against the
         * model's own bar, Sector.MIN_STAFFABLE_TO_ORDER.
         */
        Sector.Staffing asFounded = unattended.getSectors().retail().staffing(template(unattended, "Commercial Bank"), 1);
        out.printf("   the town as it stands could staff %.0f%% of a branch; the bar is %.0f%%%n",
                asFounded.share * 100, Sector.MIN_STAFFABLE_TO_ORDER * 100);
        assertTrue("fixture: the town could not staff a branch", !asFounded.passes());
        BusinessInvestment.Decision unstaffed = unattended.getBusinessInvestment().planBank();
        out.printf("   the advisor asked: %s - \"%s\"%n", unstaffed.build, unstaffed.reason);
        assertTrue("a town with a loan book and nobody to staff a branch opens none",
                !unstaffed.build && unstaffed.heldForStaff != null);

        /*
         * ...AND PEOPLE TO STAFF ONE, RE-CAUSED (0.7.19). A town that could
         * staff 31% of one was held on that - a true answer to a question
         * this fixture is not asking now. It asks whether a city with no bank
         * wants one, so the town is handed the workers as InvestCheck hands
         * its town theirs: two thousand more hands, a hundred of them with a
         * diploma, a hundred with college and fifty with a degree. They stand
         * until the next month is played, and the rule is asked at this one.
         */
        PopulationManager tellers = unattended.getPopulationManager();
        tellers.restoreWorkforce(tellers.getWorkforce() + 2_000);
        double[] heads = tellers.getSkilledHeads().clone();
        heads[WageBand.DIPLOMA.ordinal()] += 100;
        heads[WageBand.COLLEGE.ordinal()] += 100;
        heads[WageBand.UNIVERSITY.ordinal()] += 50;
        tellers.restoreSkilledHeads(heads);
        assertTrue("fixture: the town could staff a branch",
                unattended.getSectors().retail().staffing(template(unattended, "Commercial Bank"), 1).passes());
        BusinessInvestment.Decision wanted = unattended.getBusinessInvestment().planBank();
        out.printf("   the advisor wants one: %s - \"%s\"%n", wanted.build, wanted.reason);

        /*
         * THE ADVISOR ASKS EVEN WHEN IT CANNOT PAY, and the two halves are
         * asserted separately on purpose: that it notices is this fixture's
         * question; whether it can afford the answer is the next one's. Since
         * FS9 the town is asked at the month it was caused, so the answer is
         * the decision itself - one branch wanted - and not "or one is
         * already going up, or one stands", which a played city of 180
         * months needed and this one cannot be in.
         */
        assertTrue("a city with no bank at all does something about it",
                wanted.build && wanted.template != null
                        && "Commercial Bank".equals(wanted.template.getName()) && wanted.quantity == 1);
        assertTrue("...and says so in words about credit, not about shops",
                wanted.reason.toLowerCase().contains("bank")
                        || wanted.reason.toLowerCase().contains("credit")
                        || wanted.reason.toLowerCase().contains("branch"));
        /*
         * ...AND WHAT IT SAYS ABOUT THE CREDIT IS TRUE (0.7.8). With no bank
         * the reason said credit was "at the punitive rate", which it has
         * not been since the premium went (0.7.7): a city with no branch is
         * lent the window's money at its price, and the words say so.
         */
        assertTrue("...and a city with no bank is told its credit is the window's, not punitive",
                wanted.reason.toLowerCase().contains("credit")
                        && wanted.reason.toLowerCase().contains("window")
                        && !wanted.reason.toLowerCase().contains("punitive"));

        /* ---- and a city that can pay for one, does ---- */

        Path solvent = TempDirs.create("bankcheck-solvent");
        Game trading = new Game(new GameFiles(solvent.resolve("data"), solvent.resolve("no-legacy")));
        System.setOut(quiet);
        long builtWhenAffordable;
        double windowShareWhenNew;
        try {
            trading.run();
            // THE TREASURY THIS FIXTURE WAS WRITTEN AGAINST (0.7.10): its build list
            // is bought out of cash, and a city founds on D$100M since 0.7.10, not the
            // D$2.5B it assumed - so it is given that, the Wealthy preset's, explicitly.
            trading.setCashForTest(Founding.WEALTHY_CASH);
            trading.getForeignAccounts().pinRate(1.0);
            /*
             * Standing on month one, with roads and food - the same reason
             * as the books fixture below: queued behind its own power plant
             * this city starved, its landlord defaulted, and the branch the
             * shops opened had FAILED by the time it was counted, still
             * paying the punitive premium with a bank standing in the city.
             */
            trading.getLandManager().setOwnedSqFt(30_000_000);
            trading.buildStack(template(trading, "House"), 400, true);
            trading.buildStack(template(trading, "Convenience Store"), 8, true);
            trading.buildStack(template(trading, "Small Grocery Store"), 2, true);
            trading.buildStack(template(trading, "Bakery"), 1, true);
            trading.buildStack(template(trading, "Paved Road"), 20, true);
            trading.buildStack(template(trading, "Construction Depot"), 4, true);
            trading.buildStack(template(trading, "Coal Power Plant"), 1, true);
            trading.buildStack(template(trading, "Water Treatment Plant"), 1, true);
            trading.simulateMonths(24);
            /*
             * CAUSED, not waited for. Two things stand between the advisor's
             * decision and the building, and both are handed over here so that
             * what is left being measured is the decision: money in the shops'
             * tills, and somewhere to put a 45,000 sq ft building. The first
             * version gave it the money and not the land, and the advisor
             * decided correctly every month and was refused by the ground.
             */
            trading.getEconomyManager().setSectorCash(Sectors.RETAIL, 250_000 * PriceLevel.FACTOR);
            trading.getLandManager().setOwnedSqFt(8_000_000);
            // STEPPED, AND READ WHEN THE BRANCH IS NEW (2026-09-17).
            int opened = -1;
            double share = Double.NaN;
            for (int m = 0; m < 60; m++) {
                trading.simulateMonths(1);
                if (opened < 0 && trading.getBuildingManager().countByName("Commercial Bank") >= 1) {
                    opened = m;
                }
                if (opened >= 0 && m <= opened + 6 && !trading.getBank().isInResolution()) share = trading.getBank().windowShare();
            }
            windowShareWhenNew = Double.isNaN(share) ? trading.getBank().windowShare() : share;
            builtWhenAffordable = trading.getBuildingManager().countByName("Commercial Bank");
        } finally {
            System.setOut(out);
        }

        out.printf("   a city whose shops can pay for one: %d branch(es), %.0f%% of its money the window's"
                + " six months in (%.0f%% at the end of the run)%n",
                builtWhenAffordable, windowShareWhenNew * 100,
                trading.getBank().windowShare() * 100);
        out.printf("   the advisor's last word on it: %s%n", trading.getLastInvestment("Bank"));

        assertTrue("a city that can afford a branch opens one, unprompted",
                builtWhenAffordable >= 1);
        // It asserted "...and stops paying the punitive premium once it has"
        // until 0.7.7; a city with no bank is priced as though its money were
        // the window's, and one with a bank prices off its own funding.
        assertTrue("...and once it has, its money is its own and not all the window's",
                windowShareWhenNew < 1);

        /*
         * ...AND STOPS. An advisor that builds a branch because it wants one and
         * then still wants one has built a factory for bank branches.
         *
         * REWRITTEN FOR 0.7.19, because Jerus replaced the rule these encoded:
         * a branch followed the LENDING - wanted past BUILD_AT_STRAIN, and
         * worth the book it would carry (bookAnotherBranchWouldCarry()). Old:
         * "a bank with room to spare does not ask for another counter / ...and
         * prices one at nothing" at a book of a tenth of its capacity, and
         * "a bank lent out past itself does ask / ...and a branch is worth real
         * money to it" at 140%. New: a branch follows its CUSTOMERS, paying
         * for itself from their fees - a bank whose one branch serves all its
         * customers does not ask, and another would take less in fees than a
         * branch costs; one with the customers and the fees for another does,
         * and another would take more. Caused on a closed month, the way
         * the game reads it: last month's running cost, this month's fees.
         */
        Bank sated = new Bank();
        sated.injectCapital(10_000_000);
        sated.refresh(1, 10_000_000, 0, 1_000_000, 0, 0);
        sated.startMonth();
        sated.payRunning(150, 10, 20);                       // a branch that cost 180 to run
        sated.closeMonth();
        sated.startMonth();
        sated.takeAccountFees(Bank.CUSTOMERS_PER_BRANCH * .5 * .012);
        sated.setCustomers(Bank.CUSTOMERS_PER_BRANCH * .5);  // half what one branch serves
        assertTrue("a bank whose one branch serves all its customers does not ask for another counter",
                !sated.wantsBranch());
        assertTrue("...and another branch's share of their fees would not pay for it, so nobody would build it",
                sated.feesPerBranchWithAnother() < sated.runningCostPerBranch());

        sated.startMonth();
        sated.takeAccountFees(Bank.CUSTOMERS_PER_BRANCH * 3 * .012);
        sated.setCustomers(Bank.CUSTOMERS_PER_BRANCH * 3);   // three branches' worth
        assertTrue("a bank with the customers for another, and their fees to pay for it, does ask", sated.wantsBranch());
        assertTrue("...and a branch is worth real money to it: its fees over what it costs",
                sated.feesPerBranchWithAnother() > sated.runningCostPerBranch());

        /* ============ 8. the accounting identities, on a played city ============ */
        out.println("\n--- and its books actually balance ---");

        Path booksRoot = TempDirs.create("bankcheck-books");
        double profitTaxedNextMonth = 0;
        Game books = new Game(new GameFiles(booksRoot.resolve("data"), booksRoot.resolve("no-legacy")));
        System.setOut(quiet);
        double worstBalance = 0, worstArticulation = 0, worstDesk = 0;
        int worstMonth = 0, deskMonths = 0, reMarkLosses = 0;
        // ...and 0.7.7's, on the same played city: the fees, the audit they
        // cross, the owners' dividend and the profit that lands after a close.
        double worstAccountFee = 0, worstLoanFee = 0, worstAudit = 0, worstDividend = 0;
        int feeMonths = 0, loanFeeMonths = 0, dividendMonths = 0, lateMonths = 0;
        try {
            books.run();
            // THE TREASURY THIS FIXTURE WAS WRITTEN AGAINST (0.7.10): its build list
            // is bought out of cash, and a city founds on D$100M since 0.7.10, not the
            // D$2.5B it assumed - so it is given that, the Wealthy preset's, explicitly.
            books.setCashForTest(Founding.WEALTHY_CASH);
            books.getForeignAccounts().pinRate(1.0);
            /*
             * A CITY THAT WORKS, STANDING ON MONTH ONE (2026-09-10).
             *
             * This fixture used to queue the same list behind a 500-month
             * construction backlog, with no roads and no food: a city of
             * 215 people in 400 houses, half of them hungry, whose landlord
             * borrowed to build Low-Rise blocks for nobody and defaulted on
             * them. The bank's books balanced on top of that, which is what
             * was being asserted - right up until the day the material
             * import bill started being charged and the landlord's second
             * default took the whole of the bank's equity in month 70. A
             * failed bank articulates through a resolution loss, which this
             * fixture's explanation of equity has never included, and a
             * failed bank has no book, so two assertions fell over for a
             * reason about starvation.
             *
             * So the city is put up whole - roads, food, shops - on ground it
             * owns, and the book is CAUSED rather than hoped for: Industry
             * starts $20M short with two mills of collateral, borrows it at
             * the counter and pays it back out of its own income over the
             * next four years. What is left being measured is the books.
             */
            books.getLandManager().setOwnedSqFt(30_000_000);
            books.buildStack(template(books, "House"), 400, true);
            books.buildStack(template(books, "Convenience Store"), 8, true);
            books.buildStack(template(books, "Small Grocery Store"), 2, true);
            books.buildStack(template(books, "Bakery"), 1, true);
            books.buildStack(template(books, "Paved Road"), 20, true);
            books.buildStack(template(books, "Industrial Bakery"), 2, true);
            books.buildStack(template(books, "Construction Depot"), 4, true);
            books.buildStack(template(books, "Coal Power Plant"), 1, true);
            books.buildStack(template(books, "Water Treatment Plant"), 1, true);
            /*
             * ...AND MATERIALS HELD OUT (0.7.12 round 3), as BondCheck holds
             * its issuer: it builds nothing, so it borrows nothing to build.
             * Section 12's premise - a save with no quarter provides like the
             * one that saved it - needs every book where the curve does not
             * read a borrower's assets, and this city's Materials, in a bad
             * year with no equity raised, borrowed its way to 0.90 of its
             * assets in round 2 (0.17 in round 1), where a quarter of one
             * month and a quarter of three strike allowances $42k apart.
             * Section 12 asserts the cause below.
             */
            books.getBusinessInvestment().holdSector(Sectors.MATERIALS);
            /*
             * ...AND LUXURY RETAIL (0.7.12 round 5), for the same premise. Its
             * restock swings its till every other month, and since round 5
             * the months nobody would cover are lent to it as interim
             * financing rather than forgiven: in round 5's city it owed 1.44
             * times what it owned by the save, 1.34 on its quarter, and its
             * two readings struck allowances $288k apart. Held out, it builds
             * nothing, so it owes nothing. Section 12 asserts the cause.
             */
            books.getBusinessInvestment().holdSector(Sectors.LUXURY_RETAIL);
            // ...AND WOOD PRODUCTS (WN3), for the same premise: the book measured is a bank that stands.
            books.getBusinessInvestment().holdSector(Sectors.WOOD_PRODUCTS);
            // ...AND FREIGHT (LD1), for the same premise.
            books.getBusinessInvestment().holdSector(Sectors.FREIGHT);
            // WG2, 2026-11-10: ...AND A FLEET PAID FOR (a hold keeps a sector from building, not from buying
            // its trucks).
            books.getEconomyManager().setSectorCash(Sectors.FREIGHT, 100_000 * PriceLevel.FACTOR);
            /*
             * ...AND COPPER REFINING (IC1), for the same premise. An idle builder's laid-off crews are spare for the staffing gate
             * (IC1), so the gate lets a refinery through that it held on main: it owes the bank $40k by month 120 and $86k by month 128 and
             * writes it down ($38k in month 129, $89k in month 141, the last of it), and the bank, which stands on $1M of capital
             * the town's years have worn to $32k by month 139, is in resolution in month 141 (equity -$33k, no deposit rate): the book
             * of a bank that has failed (above), so "it pays its savers something" read a failed bank's nothing. Held out, the
             * refinery builds nothing here and the bank stands, as with the sectors above.
             */
            books.getBusinessInvestment().holdSector(Sectors.COPPER_REFINING);
            // RT2: settle at m23: the same 120-month window ends with an earning bank
            // paying savers; settling at m24 ends on a legitimate zero deposit rate.
            books.simulateMonths(23);
            books.getEconomyManager().setSectorCash(Sectors.RETAIL, 250_000 * PriceLevel.FACTOR);
            books.getEconomyManager().setSectorCash(Sectors.INDUSTRY, -20_000 * PriceLevel.FACTOR);

            Bank kept = books.getBank();
            /*
             * ...AND RESERVES, so it can pay its owners (0.7.7). A bank's
             * dividend is paid out of its cash (Game.payDividends()), and its
             * cash is its net funding position - this one's ran $40-280k
             * short for all 120 months, so it never paid one and (6) below
             * asserted nothing. A million of shareholders' capital, put in
             * between two months where the articulation is not looking,
             * causes the condition.
             */
            kept.injectCapital(1_000_000);
            for (int m = 0; m < 120; m++) {
                // The profit the NEXT month's tax will be charged on - struck
                // at closeMonth(), charged at the top of the month after.
                profitTaxedNextMonth = kept.getProfitLastMonth();
                books.simulateMonths(1);

                // A = L + E, every month, no exceptions.
                double balance = kept.totalAssets() - kept.totalLiabilities() - kept.equity();
                if (Math.abs(balance) > Math.abs(worstBalance)) worstBalance = balance;

                // ...and the desk's statement, line by line, every month it
                // did anything - see "the desk foots" below for the identity.
                double deskGap = kept.getTradingIncome() - deskParts(books) - kept.getMarkChange();
                if (Math.abs(deskGap) > Math.abs(worstDesk)) worstDesk = deskGap;
                if (Math.abs(kept.getTradingIncome()) > 1e-9 || Math.abs(kept.getMarkChange()) > 1e-9) {
                    deskMonths++;
                    if (kept.getTradingIncome() < 0
                            && kept.getMarkChange() <= kept.getTradingIncome() / 2) reMarkLosses++;
                }

                /*
                 * ...AND EQUITY MOVES BY THE MONTH'S PROFIT AND BY NOTHING ELSE,
                 * bar capital actually put in. This is the assertion that earns
                 * its keep: it is what found the restructures being written off
                 * against nobody, the treasury's paper being bought at a
                 * discount that went nowhere, and new households arriving
                 * already owing the average family's debt.
                 */
                double moved = kept.equity() - kept.getOpeningEquity();
                /*
                 * BOTH HALVES OF THE PAID-IN CAPITAL. getCapitalInjected() is
                 * the foreign share only since the two were split - see
                 * Bank.injectCapital() - and this identity does not care where
                 * a shareholder lives, only that the money arrived.
                 */
                // ...and by the dividend it paid its owners, since 2026-09-10
                // (evening): cash out, equity down, and its own line - see
                // Bank.payDividend(). And since 0.7.8 by its own shares, bought
                // back or issued: capital, not the desk's trading - see
                // capitalMoved().
                double explained = kept.getNetIncome() + capitalMoved(kept);
                if (Math.abs(moved - explained) > Math.abs(worstArticulation)) {
                    worstArticulation = moved - explained;
                    worstMonth = books.getMonth();
                }

                /*
                 * (4) THE ACCOUNT FEES ARRIVE TO THE CENT, and the loan fees
                 * are their share: what the households' books show they paid
                 * is what the bank took; a business's fee is LOAN_FEE of what
                 * it was lent; and the month's money audit closes with both
                 * crossing it. What they paid is the fee charged less the part
                 * no savings paid (HL2, REV-HL2: the bank takes back its own
                 * share of a bill nobody paid, Game.routeUnpaid()), as a real
                 * bank books the fees it collected.
                 */
                double shownPaid = Math.max(0, books.getHouseholds().getAccountFees()
                        - books.getHouseholdBalance().getUnpaid(HouseholdBalance.Unpaid.ACCOUNT_FEE));
                if (kept.getAccountFees() > 0) feeMonths++;
                worstAccountFee = Math.max(worstAccountFee, Math.abs(kept.getAccountFees() - shownPaid));
                double lentNow = books.getEconomyManager().getBusinessDebtManager().getLentThisMonth();
                if (lentNow > 0) {
                    loanFeeMonths++;
                    worstLoanFee = Math.max(worstLoanFee, Math.abs(kept.getLoanFeesPaid() - lentNow * Bank.LOAN_FEE));
                }
                MoneyAudit.Result month = books.getLastMoneyAudit();
                if (month != null) worstAudit = Math.max(worstAudit, month.relative());

                /*
                 * (6) THE OWNERS ARE PAID ON WHAT THE TAX LEAVES: in a month
                 * the bank paid a dividend, it was paid on last month's
                 * profit after the city's share of it - never the profit
                 * before tax, which is what it was until 0.7.7 - and by the
                 * bank's own rule since 0.7.8 (section 10): PAYOUT_IN_BAND of
                 * that profit and a twelfth of what it held over the top of
                 * its band, never more than its room over its target, to the
                 * cent and not capped at its cash. Until 0.7.8 this asserted
                 * Equity.PAYOUT (40%) or less when the cash was short, the
                 * rule this batch replaces for the bank.
                 */
                double taxRate = books.getEconomyManager().getTaxPolicy().effectiveProfitRate(Sectors.RETAIL);
                if (kept.getDividendsPaid() > 0) {
                    dividendMonths++;
                    worstDividend = Math.max(worstDividend,
                            Math.abs(kept.getPayoutProfit() - kept.getProfitAfterTaxLastMonth(taxRate)));
                    double due = Math.min(kept.getPayoutOverTarget(),
                            Bank.PAYOUT_IN_BAND * Math.max(0, kept.getPayoutProfit())
                                    + kept.getPayoutExcess() / Bank.EXCESS_PAYOUT_MONTHS);
                    worstDividend = Math.max(worstDividend, Math.abs(kept.getDividendsPaid() - due));
                }
                if (Math.abs(kept.getCarriedLate()) > 1e-9) lateMonths++;
            }
        } finally {
            System.setOut(out);
        }

        Bank shown = books.getBank();
        out.printf("   after 12 years: assets $%,.0fk, liabilities $%,.0fk, equity $%,.0fk%n",
                shown.totalAssets(), shown.totalLiabilities(), shown.equity());
        out.printf("   it charges %.2f%% and pays savers %.2f%%; profit $%,.2fk this month%n",
                books.getDebtManager().getRate() * 100, shown.depositRate() * 100,
                shown.getNetIncome());
        out.printf("   worst balance-sheet error $%.6fk; worst unexplained equity move"
                + " $%.6fk (month %d)%n", worstBalance, worstArticulation, worstMonth);

        assertTrue("the fixture's bank is actually running a book",
                shown.getBook() > 0 && shown.getBranches() >= 1);
        close("ASSETS = LIABILITIES + EQUITY, every month", worstBalance, 0, .005);
        close("...and equity moves by net income and capital, and nothing else",
                worstArticulation, 0, .005);

        out.printf("   fees in %d of 120 months, new business loans in %d, a dividend in %d,"
                + " profit carried past a close in %d; worst audit residual %.2e%n",
                feeMonths, loanFeeMonths, dividendMonths, lateMonths, worstAudit);
        assertTrue("fixture: the played city's households paid account fees", feeMonths > 0);
        close("(4) what the households' books show they paid in account fees is what the bank took, to the cent",
                worstAccountFee, 0, .005);
        assertTrue("fixture: the played city's businesses borrowed", loanFeeMonths > 0);
        close("...a business loan's fee is LOAN_FEE of what was lent, every month it lent",
                worstLoanFee, 0, 1e-9);
        assertTrue("...and the money audit closes with the fees crossing it", worstAudit < 1e-4);
        assertTrue("fixture: the bank paid its owners", dividendMonths > 0);
        close("(6) the bank's dividend is its payout rule on its profit after tax, every month it paid",
                worstDividend, 0, 1e-6);
        assertTrue("...and what lands after a close reaches the next month's taxed profit",
                deskMonths == 0 || lateMonths > 0);

        /* ---- and the city takes its share ---- */

        /*
         * Jerus: "quick question banks are taxed right?"
         *
         * Its staff always were. Its profits were not by anybody, which took a
         * bank with a full set of financial statements and left it the only
         * business in the city paying no profit tax.
         */
        double bankRate = books.getEconomyManager().getTaxPolicy()
                .effectiveProfitRate(Sectors.RETAIL);
        out.printf("   taxed at %.1f%% on last month's $%,.2fk of profit: $%,.2fk%n",
                bankRate * 100, shown.getProfitLastMonth(), shown.getTaxPaid());

        /*
         * THE LAW, on the played city: whatever it made, the city took that
         * share of it and no other. Asserted this way rather than "the tax is
         * positive" because a small city's bank is genuinely marginal - this
         * one loses money most months - and a fixture that needed it to be
         * profitable would be testing the tuning rather than the tax.
         */
        /*
         * ...OF WHAT IT MADE LAST MONTH. chargeTax() runs at the top of the
         * month on the profit closeMonth() struck at the bottom of the one
         * before; getProfitLastMonth() after the month has ended is already
         * the NEXT bill's base. This compared the two and passed for as long
         * as the fixture's bank made the same profit every month - the moment
         * an interest reserve let a sector borrow a little each month, the
         * profit moved 3% and the assertion failed with the tax exactly right.
         */
        close("the city takes exactly its share of what the bank made",
                shown.getTaxPaid(), Math.max(0, profitTaxedNextMonth) * bankRate, 1e-9);
        close("...and the figure the treasury books is the figure the bank paid",
                books.getEconomyManager().getBankTax(), shown.getTaxPaid(), 1e-9);

        /* ---- and the mechanism itself, where the profit is not up for debate ---- */

        Bank earning = new Bank();
        earning.injectCapital(100_000);
        earning.setProfitLastMonth(10_000);
        double took = earning.chargeTax(.25);
        close("a profitable bank hands over its share", took, 2_500, 1e-9);
        close("...out of its own cash", earning.equity(), 97_500, 1e-9);
        close("...and reports it", earning.getTaxPaid(), 2_500, 1e-9);
        close("...which comes off the month's net income",
                earning.getNetIncome(), earning.profitBeforeTax() - 2_500, 1e-9);

        // A loss is not a refund - the same treatment every other sector gets.
        Bank losing = new Bank();
        losing.setProfitLastMonth(-5_000);
        close("a bank that lost money is not paid a refund", losing.chargeTax(.25), 0, 1e-12);

        /* ---- what a bank is: it earns the difference between two rates ---- */

        /*
         * THE EARNING IS SET, NOT FOUND (FS9). What the played books bank
         * could pay its savers was what its twelve years of trading left it:
         * on another path it lost on its trading and had no margin to pay
         * from, and "it pays its savers something" read a bank that earned
         * nothing. The law is chooseDepositRate()'s - a bank whose book earns
         * pays its savers a rate above nothing, out of what it earns - so
         * both banks are made, by hand, as the ones above are: one holding
         * a book that earned a month's interest, one whose book earned
         * nothing and held nothing idle to place, the same deposits and the
         * same dial.
         */
        Bank earnsOnItsBook = new Bank(), earnsNothing = new Bank();
        for (Bank b : new Bank[] { earnsOnItsBook, earnsNothing }) {
            b.injectCapital(1_000_000);
            b.refresh(1, 1_000_000, 0, 0, 0, 0);
            b.startMonth();
        }
        earnsOnItsBook.lend(600_000);
        earnsOnItsBook.takeInterest(600_000 * .06 / 12);       // a book of 600,000 at 6% a year, a month of it
        earnsNothing.lend(2_000_000);                           // all it holds, out the door, and nothing paid back
        for (Bank b : new Bank[] { earnsOnItsBook, earnsNothing }) b.fundToCover(.04);
        assertTrue("fixture: one bank's book earned and the other's earned nothing",
                earnsOnItsBook.interestIncome() > 0 && earnsNothing.interestIncome() <= 1e-9);
        assertTrue("it pays its savers something", earnsOnItsBook.depositRate() > 0
                && earnsOnItsBook.depositInterest() > 0);
        assertTrue("...and a bank whose book earns nothing pays its savers nothing",
                earnsNothing.depositRate() <= 1e-12 && earnsNothing.depositInterest() <= 1e-9);
        /*
         * OUT OF WHAT IT EARNS - which is the rule chooseDepositRate() actually
         * enforces, and the one this line was a proxy for.
         *
         * It read `depositRate() < debtManager.getRate()`: pays savers less
         * than the SOVEREIGN rate. That is not a rate any of its borrowers pay,
         * and it held only for as long as the fixture's bank was losing money
         * and paying savers almost nothing. Give the same bank a healthier
         * world and it turns a profit, pays 1.18% against a 1.00% sovereign,
         * and this failed on a bank doing nothing wrong.
         *
         * A bank whose reserves earn a rate of their own - the policy rate at
         * the central bank since 0.7.0, the world's rate before it - can pay its
         * savers more than it charges its own borrowers and still make money,
         * because lending is not where its income is coming from. That is a
         * real bank and there are several. What it can NEVER do is pay out more
         * than it took in, and that is what chooseDepositRate() is written to
         * guarantee - "never more than leaves the bank at net zero". So that is
         * what this asks.
         */
        assertTrue("...and never more than it earned",
                earnsOnItsBook.depositInterest() <= earnsOnItsBook.interestIncome() + 1e-9
                        && earnsNothing.depositInterest() <= earnsNothing.interestIncome() + 1e-9
                        && shown.depositInterest() <= shown.interestIncome() + 1e-9);
        assertTrue("...and its staff are on its own books, not the shops'",
                shown.operatingExpenses() > 0);

        /* ============ 8b. the trading desk's statement foots ============ */
        out.println("\n--- and the desk's statement adds up to its total ---");

        /*
         * Jerus: "the bank, just explain to me the trading desk, cause a bunch
         * of times it's losing billions of dollars due to the trading desk."
         *
         * The bank statement opens "The trading desk" into what it sold, what
         * it bought, the dividends on what it holds and what it tendered into
         * buybacks - and until 2026-09-18 those did not add up to the figure
         * above them, because the biggest term was missing: the change in the
         * mark, which Bank.markSecurities() adds to tradingIncome and nothing
         * showed. Bank.getMarkChange() is that term, kept by the model rather
         * than backed out on the screen, and this is the identity:
         *
         *   tradingIncome = sold to households + sold abroad
         *                 - bought from households - bought from abroad
         *                 + dividends on the inventory + tendered into buybacks
         *                 + re-marked what it holds
         *
         * On a fixture that trades - ExchangeCheck's leavers, borrowed whole:
         * twenty households emigrate and the desk buys their two thousand
         * shares at its bid, then re-marks them at the closing mark, the
         * lower of the last trade and fair value (on the book since 0.7.12
         * round 2). Every term but two is zero there, so the re-mark is read
         * against the model's own mark and not just against a subtraction.
         */
        HouseholdBalance leavers = ExchangeCheck.savers(20.0, 4.0);
        int RETAIL = Equity.indexOf(Sectors.RETAIL);
        Equity register = ExchangeCheck.equity();
        register.listIfUnlisted(RETAIL, 10_000, leavers);
        double[][] fewer = new double[FamilyStructure.values().length][PayTier.values().length];
        fewer[FamilyStructure.COUPLE.ordinal()][PayTier.UNSKILLED.ordinal()] = 80;
        double[] income = new double[HouseholdBalance.ROWS];
        income[PayTier.UNSKILLED.ordinal()] = 80 * 4.0;
        double[] nothing = new double[HouseholdBalance.ROWS];
        leavers.advanceMonth((s, t) -> fewer[s.ordinal()][t.ordinal()], income, 0, nothing, nothing, .25, .05, 1);
        register.followEmigrants(leavers);

        Exchange desk = ExchangeCheck.exchange();
        Bank dealer = ExchangeCheck.bankWith(10_000);
        double[] bookValue = new double[Equity.COMPANIES.length];
        bookValue[RETAIL] = 10_000;                          // $1 a share
        desk.startMonth(1);
        desk.takeMonth(register, leavers, dealer, new ExchangeCheck.Firms(), bookValue,
                DebtManager.WORLD_BASE_RATE, 0, 1);

        double bid = 1.0 * (1 - Exchange.SPREAD / 2);
        double closingMark = desk.mark(RETAIL);
        assertTrue("fixture: the desk traded", desk.getBoughtFromAbroad(RETAIL) > 0);
        close("fixture: ...at its bid, which is the last trade and so the mark", closingMark, bid, 1e-12);
        close("the re-mark is the inventory at the closing mark, from nothing",
                dealer.getMarkChange(), 2_000 * closingMark, 1e-9);
        close("...and the desk's total is what it paid against that re-mark",
                dealer.getTradingIncome(), -2_000 * bid + dealer.getMarkChange(), 1e-9);
        close("the opened lines and the re-mark sum to the total, exactly",
                deskParts(desk, register, dealer) + dealer.getMarkChange(),
                dealer.getTradingIncome(), 1e-9);

        // And the field is a flow: the next month opens with it at nothing.
        dealer.startMonth();
        close("the re-mark is cleared with the trading result at the top of a month",
                dealer.getMarkChange(), 0, 1e-12);

        /*
         * ON THE PLAYED CITY, every month of the twelve years above - a real
         * desk with real trades, dividends and buybacks in the same month.
         * Counted, because a mechanic that fires on a fixture and never in a
         * run is the classic way this suite stops testing anything.
         */
        out.printf("   the played city's desk did something in %d of 120 months; in %d of them"
                + " it lost money and the re-mark was at least half the loss%n",
                deskMonths, reMarkLosses);
        /*
         * ...AND ON A DESK MADE TO TRADE, BY HAND (FS9). Whether the played
         * desk traded in any of those months was the played book's to say, and
         * the book moved under it. So the desk is made to buy: the leavers of
         * the fixture above sell it their shares in the first month of an
         * exchange stepped as Game steps it (ExchangeCheck.step(), the bank's
         * month opened at the top of each), and DESK_MONTHS months are
         * stepped, so the desk goes on to hold, re-mark and sell what it
         * bought. Every month's statement is read against its lines.
         */
        HouseholdBalance steppedLeavers = ExchangeCheck.savers(20.0, 4.0);
        Equity steppedRegister = ExchangeCheck.equity();
        steppedRegister.listIfUnlisted(RETAIL, 10_000, steppedLeavers);
        steppedLeavers.advanceMonth((s, t) -> fewer[s.ordinal()][t.ordinal()], income, 0, nothing, nothing, .25, .05, 1);
        steppedRegister.followEmigrants(steppedLeavers);
        Exchange stepped = ExchangeCheck.exchange();
        Bank steppedDealer = ExchangeCheck.bankWith(10_000);
        ExchangeCheck.Firms steppedFirms = new ExchangeCheck.Firms();
        double worstStepped = 0, boughtInFirstMonth = 0;
        int steppedMonths = 0;
        for (int m = 1; m <= DESK_MONTHS; m++) {
            if (m > 1) steppedDealer.startMonth();
            ExchangeCheck.step(stepped, steppedRegister, steppedLeavers, steppedDealer, steppedFirms, bookValue,
                    DebtManager.WORLD_BASE_RATE, 0, m);
            if (m == 1) boughtInFirstMonth = stepped.getBoughtFromAbroad(RETAIL);
            worstStepped = Math.max(worstStepped, Math.abs(steppedDealer.getTradingIncome()
                    - deskParts(stepped, steppedRegister, steppedDealer) - steppedDealer.getMarkChange()));
            if (Math.abs(steppedDealer.getTradingIncome()) > 1e-9 || Math.abs(steppedDealer.getMarkChange()) > 1e-9) steppedMonths++;
        }
        out.printf("   the stepped desk did something in %d of %d months, and bought %,.0f shares from abroad in the first%n",
                steppedMonths, DESK_MONTHS, boughtInFirstMonth);
        assertTrue("fixture: the desk traded, by hand, on the exchange's own step, in the month the leavers left",
                boughtInFirstMonth > 0 && steppedMonths >= 1);
        close("...and its opened lines and re-mark summed to its total every month",
                Math.max(worstDesk, worstStepped), 0, 1e-6);

        /* ============ 12. a reload reads the same month (0.7.8) ============

           The bank's month is flows, and until 0.7.8 none of its statement
           lines was saved: a reloaded city's Income page read zeroes until a
           month was played. With them saved - and the allowance, and the
           record the capital target is struck from - the played city of
           section 8, saved between two months and loaded again, reads the
           same statement, the same allowance and the same target. And a save
           from before 0.7.8, which carries none of the three, loads with an
           allowance set up from its borrowers and no provision booked for it:
           its equity is lower by what it set aside, and the next month's
           statement and money audit are an ordinary month's.
           ================================================================= */
        out.println("\n--- (12) a reload between two months reads the same income lines, allowance and target ---");

        /*
         * ...AND A SOUND BOOK THE BANK HOLDS ALONE (0.7.12 round 5), caused.
         * The flat books below are the ones with no bonds, whose allowance
         * the bond step cannot move between the provision and the save; in
         * round 5's city every sector that borrowed had sold a bond on the
         * shortfall desk's plan too, its short months covered whole since the
         * lines stay open. So Retail, which owes nothing, owes the bank $50k,
         * taken on between months - a claim, no money moved, as the other
         * harnesses' fixtures take one on - and a month is played for the
         * bank to book it and provide for it. The cause is asserted.
         *
         * ...AND SOMETHING SET ASIDE, BY HAND (FS9). Whether the played books
         * bank had set anything aside by the save was the book's to say, and
         * the played book moved under it; so after that month the families'
         * allowance is raised by ALLOWANCE_BY_HAND through the same door the
         * load reads it by (Bank.restoreAllowance()), and what is saved is
         * what was set.
         */
        System.setOut(quiet);
        try {
            books.getEconomyManager().getBusinessDebtManager().issueLoan(Sectors.RETAIL, 50, books.getMonth());
            books.simulateMonths(1);
            java.util.Map<String, double[]> setAside = books.getBank().allowanceToSave();
            setAside.get(Bank.HOUSEHOLD_BOOK)[0] += ALLOWANCE_BY_HAND;
            books.getBank().restoreAllowance(setAside);
        } finally {
            System.setOut(out);
        }
        BusinessDebtManager booksCredit = books.getEconomyManager().getBusinessDebtManager();
        assertTrue("fixture: Retail owes the bank alone, no bond, a sound book",
                booksCredit.getLoanPrincipal(Sectors.RETAIL) > 0 && booksCredit.getBondPrincipal(Sectors.RETAIL) == 0);
        GameFiles booksFiles = new GameFiles(booksRoot.resolve("data"), booksRoot.resolve("no-legacy"));
        Game booksBack, old077;
        System.setOut(quiet);
        try {
            books.saveGame(4, "the books city");
            booksBack = new Game(booksFiles);
            booksBack.loadGameSave(4);
            // ...and the same save as a 0.7.7 one: the three keys taken out.
            Path saved = booksFiles.saveFile(4);
            com.google.gson.JsonObject json = com.google.gson.JsonParser.parseString(Files.readString(saved)).getAsJsonObject();
            // (and 0.7.9's year of statements, which no 0.7.7 save carried either,
            // nor 0.7.8's quarter of readings the bank rates a borrower on)
            for (String key : new String[]{ "bankAllowance", "bankCapitalRecord", "bankMonthLines",
                    "bankStatementYear", "creditStatements" }) json.remove(key);
            Files.writeString(saved, new com.google.gson.Gson().toJson(json));
            old077 = new Game(booksFiles);
            old077.loadGameSave(4);
        } finally {
            System.setOut(out);
        }
        Bank again = booksBack.getBank(), opened = old077.getBank(), livedBank = books.getBank();
        out.printf("   saved with $%,.2fk set aside, a target of %.2f%%, a provision of $%,.2fk and $%,.2fk kept this month%n",
                livedBank.getAllowance(), livedBank.capitalTarget() * 100, livedBank.provisions(), livedBank.getNetIncome());
        assertTrue("fixture: the bank had set something aside, by hand, on the families' book",
                livedBank.getAllowance() >= ALLOWANCE_BY_HAND
                        && livedBank.getHouseholdAllowance() >= ALLOWANCE_BY_HAND);
        close("the allowance reloads to the cent", again.getAllowance(), livedBank.getAllowance(), 1e-9);
        close("...the capital target it chose", again.capitalTarget(), livedBank.capitalTarget(), 1e-15);
        close("...the month's provision", again.provisions(), livedBank.provisions(), 1e-9);
        close("...its interest, its fees and its profit, as the Profit page reads them",
                again.interestIncome() + again.feeIncome() + again.profitBeforeTax(),
                livedBank.interestIncome() + livedBank.feeIncome() + livedBank.profitBeforeTax(), 1e-9);
        close("...what it kept, and what it paid its owners", again.getNetIncome() - again.getDividendsPaid(),
                livedBank.getNetIncome() - livedBank.getDividendsPaid(), 1e-9);
        boolean linesSame = java.util.Arrays.equals(again.monthLinesToSave(), livedBank.monthLinesToSave())
                && java.util.Arrays.equals(again.capitalRecordToSave(), livedBank.capitalRecordToSave());
        java.util.Map<String, double[]> keptBooks = livedBank.allowanceToSave(), againBooks = again.allowanceToSave();
        boolean booksSame = keptBooks.keySet().equals(againBooks.keySet());
        for (String k : keptBooks.keySet()) if (booksSame) booksSame = java.util.Arrays.equals(keptBooks.get(k), againBooks.get(k));
        assertTrue("...every statement line and the target's record, exactly", linesSame);
        assertTrue("...and the allowance, book by book", booksSame);

        out.printf("   the same save as a 0.7.7 one: $%,.2fk set up on load, a provision of $%,.2fk%n",
                opened.getAllowance(), opened.provisions());
        assertTrue("a save from before 0.7.8 loads with an allowance set up from its borrowers",
                opened.getAllowance() > 0);
        /*
         * THE SAME RULE ON THE SAME BORROWERS, as the load reads them (0.7.8).
         * This compared the whole allowance with the saved bank's, within a
         * hundredth - which held while a sound book's allowance was a flat
         * BASE_LOSS_RATE and never read the borrower's assets. On the curve
         * (Bank.sectorAllowance()) a book near or past the watch line reads
         * them, and the load reads them at the month's end (Game's load path
         * strikes them again), not at the month's check: this city's
         * Materials sits at about 1.48 times its assets - where until 0.7.8
         * it would have been written down whole - and its assets moved 1.2%
         * between the check and the save. So the two halves are asserted as
         * what they are: the rule, exactly, on the borrowers as the load
         * reads them; and, book by book, the saved bank's own allowance
         * wherever the curve does not read the borrower's assets.
         *
         * THE RULE SINCE 0.7.11 strikes the loss on what nobody insures - an
         * insured mortgage carries no allowance - read at the curve on the
         * borrower's whole debt (Game.bankReadings()): this city's landlords
         * owe insured mortgages, so the rule is asked with both.
         *
         * ...AND SINCE 0.7.12 with the sector's bonds the bank holds beside
         * its loans, each at its own loss given default since round 2 - a
         * loan's and a bond's (BusinessDebtManager, RECOVERIES BY
         * INSTRUMENT): this city's businesses have issued bonds, so the rule
         * is asked with both.
         */
        /*
         * THE CAUSE THE PROVISION'S PREMISE NEEDS (round 3): a save with no
         * quarter reads each borrower at its month, the saved city at its
         * quarter, and the two provide alike only where the curve does not
         * read the difference. On the saved city, every book's allowance on
         * its month's reading and on its quarter's, together within a
         * hundredth of the whole allowance - with Materials, which round 2
         * levered to 0.90, held out of building.
         */
        BusinessDebtManager livedCredit = books.getEconomyManager().getBusinessDebtManager();
        double readingsApart = 0;
        for (String k : livedCredit.sectors()) {
            double owed = livedCredit.getUninsuredPrincipal(k), bonds = books.getBondMarket().bankCost(k);
            double onMonth = Bank.sectorAllowance(owed, livedCredit.getPrincipal(k), livedCredit.getAssets(k), BusinessDebtManager.LOAN_LOSS_GIVEN_DEFAULT)
                    + Bank.sectorAllowance(bonds, livedCredit.getPrincipal(k), livedCredit.getAssets(k), BusinessDebtManager.BOND_LOSS_GIVEN_DEFAULT);
            double onQuarter = Bank.sectorAllowance(owed, livedCredit.quarterPrincipal(k), livedCredit.quarterAssets(k), BusinessDebtManager.LOAN_LOSS_GIVEN_DEFAULT)
                    + Bank.sectorAllowance(bonds, livedCredit.quarterPrincipal(k), livedCredit.quarterAssets(k), BusinessDebtManager.BOND_LOSS_GIVEN_DEFAULT);
            readingsApart += Math.abs(onMonth - onQuarter);
        }
        out.printf("   Materials, held out, owes $%,.2fk; every book's allowance on its month and on its quarter $%,.2fk apart in all%n",
                livedCredit.getPrincipal(Sectors.MATERIALS), readingsApart);
        assertTrue("fixture: Materials, held out of building, is levered no further than it was when the premise was written (0.17)",
                livedCredit.getAssets(Sectors.MATERIALS) <= 0 || livedCredit.getLeverage(Sectors.MATERIALS) <= .17);
        assertTrue("fixture: Luxury Retail, held out of building since round 5, owes nothing",
                livedCredit.getPrincipal(Sectors.LUXURY_RETAIL) == 0);
        out.printf("   Freight, held out and given the cash for its fleet, owes $%,.2fk against assets of $%,.2fk%n",
                livedCredit.getPrincipal(Sectors.FREIGHT), livedCredit.getAssets(Sectors.FREIGHT));
        assertTrue("fixture: Freight, held out of building and given the cash for its fleet, owes nothing",
                livedCredit.getPrincipal(Sectors.FREIGHT) == 0);
        assertTrue("fixture: so every book reads alike on a month and on a quarter, within a hundredth of the allowance",
                readingsApart <= .01 * livedBank.getAllowance());
        BusinessDebtManager creditAtLoad = old077.getEconomyManager().getBusinessDebtManager();
        // The families' cards are provided for on the share of the card book the bank still holds (LP1): the buyers of the cards it sold bear
        // their share of the charge-offs, so the rule takes the households' allowance times what the bank kept of what they owe on cards.
        double cardsSold = old077.getBank().packages().soldBalance(LoanPackage.Kind.CARDS), cardsOwed = old077.getHouseholdBalance().bookOwed();
        double byRule = old077.getHouseholdBalance().lossAllowance() * (cardsSold > 0 && cardsOwed > 0 ? Math.max(0, 1 - cardsSold / cardsOwed) : 1);
        java.util.Map<String, double[]> livedBooks = livedBank.allowanceToSave(), openedBooks = opened.allowanceToSave();
        double worstFlat = 0;
        int flatBooks = 0;
        for (String k : creditAtLoad.sectors()) {
            double owedNow = creditAtLoad.getPrincipal(k), assetsNow = creditAtLoad.getAssets(k);
            byRule += Bank.sectorAllowance(creditAtLoad.getUninsuredPrincipal(k), owedNow, assetsNow,
                            BusinessDebtManager.LOAN_LOSS_GIVEN_DEFAULT)
                    + Bank.sectorAllowance(old077.getBondMarket().bankCost(k), owedNow, assetsNow,
                            BusinessDebtManager.BOND_LOSS_GIVEN_DEFAULT);
            // A book the curve does not read the assets of, by the load's own
            // reading: even a loan's term of its defaults under BASE_LOSS_RATE,
            // so a year and a lifetime are both BASE_LOSS_RATE, whatever the
            // share past the watch line (staged, round 2).
            // ...OF A SECTOR WITH NO BONDS (0.7.12): the bank trades bonds at
            // the market's step, after its month's provision, so a bond it
            // bought or sold there is provided for at its next close - the
            // saved bank's allowance on a sector with bonds is struck on the
            // holdings before the step, and the load reads them after it.
            boolean flat = owedNow > 0 && assetsNow > 0 && creditAtLoad.getBondPrincipal(k) == 0
                    && BusinessDebtManager.LOAN_LOSS_GIVEN_DEFAULT * BusinessDebtManager.defaultProbability(
                            owedNow / assetsNow, BusinessDebtManager.LOAN_TERM_MONTHS) < Bank.BASE_LOSS_RATE;
            if (flat) {
                flatBooks++;
                double openedBook = openedBooks.containsKey(k) ? openedBooks.get(k)[0] : 0;
                double livedBook = livedBooks.containsKey(k) ? livedBooks.get(k)[0] : 0;
                worstFlat = Math.max(worstFlat, Math.abs(openedBook - livedBook));
            }
        }
        close("...by the same rule on the same borrowers, as the load reads them",
                opened.getAllowance(), byRule, 1e-9);
        assertTrue("fixture: some of its books are sound ones, held at BASE_LOSS_RATE", flatBooks > 0);
        close("...which, wherever the curve does not read the borrower's assets, is the saved bank's to the cent",
                worstFlat, 0, 1e-9);
        close("...booked as no month's provision", opened.provisions(), 0, 1e-12);
        close("...so its equity is lower by what it set aside, and by nothing else",
                opened.equity(), livedBank.equity() + livedBank.getAllowance() - opened.getAllowance(), 1e-6);
        double articulatedOld, provisionOld, provisionNew, allowanceAtLoad = opened.getAllowance();
        System.setOut(quiet);
        try {
            old077.getForeignAccounts().pinRate(1.0);
            booksBack.getForeignAccounts().pinRate(1.0);
            // ...and Materials held out in the two cities that play the next
            // month (round 4): a hold is the harness's, not the save's, and
            // in round 4's model the unheld Materials built in that month,
            // borrowing $27.5M the old save read on its month and the saved
            // city on a quarter of two empty readings and one - the same
            // premise failure the hold above exists to prevent.
            old077.getBusinessInvestment().holdSector(Sectors.MATERIALS);
            booksBack.getBusinessInvestment().holdSector(Sectors.MATERIALS);
            old077.getBusinessInvestment().holdSector(Sectors.LUXURY_RETAIL);
            booksBack.getBusinessInvestment().holdSector(Sectors.LUXURY_RETAIL);
            old077.simulateMonths(1);
            booksBack.simulateMonths(1);
        } finally {
            System.setOut(out);
        }
        assertTrue("fixture: Materials, held out through the next month too, borrowed nothing in it",
                old077.getEconomyManager().getBusinessDebtManager().getPrincipal(Sectors.MATERIALS) == 0
                        && booksBack.getEconomyManager().getBusinessDebtManager().getPrincipal(Sectors.MATERIALS) == 0);
        provisionOld = opened.provisions();
        provisionNew = again.provisions();
        articulatedOld = opened.equity() - opened.getOpeningEquity() - opened.getNetIncome() - capitalMoved(opened);
        out.printf("   its next month's provision $%,.2fk against $%,.2fk for the city that saved one%n",
                provisionOld, provisionNew);
        close("...and its next month articulates like any other", articulatedOld, 0, .005);
        close("...with the provision the saved city made, within a hundredth of the allowance - not the allowance again",
                provisionOld, provisionNew, Math.abs(allowanceAtLoad - livedBank.getAllowance()) + .01 * allowanceAtLoad);
        assertTrue("...and a money audit that closes", Math.abs(old077.getLastMoneyAudit().residual)
                < MoneyAudit.tolerance(old077.getLastMoneyAudit().moved()));

        /* ============ 9. capital is the constraint, and it can run out ============ */
        out.println("\n--- and capital is what lets it lend ---");

        Bank solid = new Bank();
        solid.injectCapital(80_000);
        solid.refresh(100, 10_000_000, 0, 0, 0, 0);
        close("a bank can lend its capital over the regulator's ratio",
                solid.capitalLimit(), 80_000 / Bank.CAPITAL_RATIO, 1e-9);

        // Lend it out, then lose most of it.
        solid.refresh(100, 10_000_000, 0, 900_000, 0, 0);
        double beforeLosses = solid.capacity();
        assertTrue("...and does", beforeLosses > 0);

        Bank bust = new Bank();
        bust.injectCapital(80_000);
        bust.refresh(100, 10_000_000, 0, 0, 0, 0);
        bust.lend(200_000);            // out the door
        bust.refresh(100, 10_000_000, 0, 100_000, 0, 0);   // half of it never coming back
        assertTrue("a bank that loses more than it owns is insolvent", bust.isInsolvent());
        close("...and can lend nothing at all", bust.capacity(), 0, 1e-9);
        assertTrue("...and it says what it would take to fix",
                bust.recapitalisationNeeded() > 0);
        /*
         * A FAILED BANK'S MONEY IS THE WINDOW'S - which its loans are priced
         * off, and nothing more. It asserted "...so every borrower in the city
         * pays the full premium" until 0.7.7. The same bank, failed and closed.
         */
        Bank failed = new Bank();
        failed.injectCapital(80_000);
        failed.refresh(100, 10_000_000, 0, 0, 0, 0);
        failed.lend(200_000);
        failed.refresh(100, 10_000_000, 0, 100_000, 0, 0);
        failed.startMonth();
        failed.resolveIfFailed();
        failed.closeMonth();
        close("failure does not turn deposit-funded borrowing into overnight money",
                failed.windowShare(), 0, 0);
        close("the failed fixture's deposits cover all of its borrowing", failed.wholesaleFunding(), 0, 0);
        close("...and its prime is the four parts on it, not a premium on every rate",
                failed.prime(.03), failed.fundsTransferPrice(.03, Bank.PRIME_TERM_MONTHS)
                        + failed.runningCostRate() + failed.expectedLossRate()
                        + failed.capitalCharge(.03, Bank.PRIME_TERM_MONTHS, Bank.RISK_BUSINESS), 1e-15);

        bust.takeResolutionCapital(bust.recapitalisationNeeded());
        assertTrue("recapitalised, it is solvent again", !bust.isInsolvent());
        assertTrue("...and lending again", bust.capacity() > 0);
        assertTrue("...and above the ratio it is required to hold, by at least the exit buffer",
                bust.capitalRatio() >= Bank.CAPITAL_RATIO * Bank.RESOLUTION_EXIT_BUFFER - 1e-9);
        assertTrue("...and holding at least what one branch is capitalised with",
                bust.equity() >= Bank.PAID_IN_PER_BRANCH - 1e-9);
        close("...which is exactly what it was asked for, and not a dollar more",
                bust.recapitalisationNeeded(), 0, 1e-9);

        /*
         * A BANK WITH NO BOOK ASKED FOR NOTHING, AND SO GOT NOTHING. The ratio
         * is struck on the book, so a bank that lost its book with its equity
         * needed - by the ratio - zero, lent nothing because it had nothing,
         * never got a book, and never needed anything. That was the end state
         * of every long run ever recorded. The floor is one branch's capital.
         */
        Bank hollow = new Bank();
        hollow.injectCapital(50_000);
        hollow.refresh(3, 10_000_000, 0, 0, 0, 0);
        hollow.lend(100_000);                             // half its own, half borrowed
        hollow.refresh(3, 10_000_000, 0, 0, 0, 0);        // and none of it coming back
        hollow.resolveIfFailed();
        assertTrue("fixture: a bank that lost its whole book has failed", hollow.getFailures() == 1);
        close("fixture: ...and has no book left to strike a ratio on", hollow.getBook(), 0, 1e-9);
        assertTrue("a failed bank with no book is still asked for one branch's capital",
                hollow.recapitalisationNeeded() >= Bank.PAID_IN_PER_BRANCH - 1e-9);
        hollow.takeResolutionCapital(hollow.recapitalisationNeeded());
        assertTrue("...and can lend again once it has it", hollow.capacity() > 0);

        theBankPaysForTheCitysPaper();

        whatTheBankTabReads();
        theTabDrawsEachRateInItsParts();

        theSectorDefaultsASliceAtATime();

        aFailingSectorsPlantIsSoldToTheBuilders();
        theBankReadsTheQuarter();
        theDeskIsHeldToTheBanksCapital();
        theBranchesByTheirCustomers();

        theIntegrityCardsReadTheBooksSize();
        theEquityMovementAlertReadsTheMovementsSize();

        out.println(fails == 0 ? "\nAll checks passed." : "\n" + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    /* ============ 14. A SECTOR DEFAULTS A SLICE AT A TIME (0.7.8) ============

       Jerus, 2026-09-23: "go for option C". A sector stands for many firms:
       each month the share of its debt whose firms fell through the default
       point defaults - PD(L) = N(ln(L / INSOLVENCY_TRIGGER) / ASSET_VOLATILITY)
       a year, its monthly hazard a month - and the bank loses a loan's loss
       given default of it (LOAN_LOSS_GIVEN_DEFAULT, 1 - LOAN_RECOVERY, since
       0.7.12 round 2; the uniform 60% before). Every fixture here owes only
       its bank. The whole-sector restructure is the backstop
       for a sector with nothing left. Every fixture below causes its
       condition through BusinessDebtManager or a played city, and every
       expectation is written from the constants, with the curve's
       arithmetic done here independently of the model's (Math.pow, not its
       log1p), so the two have to agree.
       ======================================================================= */

    /**
     * The allowance the round-2 brief writes down, staged firm by firm,
     * computed here rather than by the model: principal x ((1 - s2) x EL12 +
     * s2 x ELlife), s2 = N(ln(L / SECTOR_WATCH_LEVERAGE) / ASSET_VOLATILITY),
     * EL12 = max(BASE_LOSS_RATE, LGD x PD), ELlife = max(EL12, LGD x (1 - (1 -
     * PD)^(term / 12))) - the lifetime with Math.pow, not the model's log1p.
     */
    static double staged(double principal, double leverage) {
        double sig = BusinessDebtManager.ASSET_VOLATILITY, lgd = BusinessDebtManager.LOAN_LOSS_GIVEN_DEFAULT;
        double pd = BusinessDebtManager.normalCdf(Math.log(leverage / BusinessDebtManager.INSOLVENCY_TRIGGER) / sig);
        double year = Math.max(Bank.BASE_LOSS_RATE, lgd * pd);
        double life = Math.max(year, lgd * (1 - Math.pow(1 - pd,
                BusinessDebtManager.LOAN_TERM_MONTHS / (double) BusinessDebtManager.DEFAULT_HORIZON_MONTHS)));
        double s2 = BusinessDebtManager.normalCdf(Math.log(leverage / Bank.SECTOR_WATCH_LEVERAGE) / sig);
        return principal * ((1 - s2) * year + s2 * life);
    }

    /** The monthly hazard the brief writes down, 1 - (1 - PD)^(1/12), computed here rather than by the model. */
    static double hazard(double leverage) {
        double pd = BusinessDebtManager.normalCdf(Math.log(leverage / BusinessDebtManager.INSOLVENCY_TRIGGER)
                / BusinessDebtManager.ASSET_VOLATILITY);
        return 1 - Math.pow(1 - pd, 1.0 / BusinessDebtManager.DEFAULT_HORIZON_MONTHS);
    }

    /** A lender with one sector owing these loans against these assets. */
    static BusinessDebtManager lender(String sector, double assets, double... loans) {
        BusinessDebtManager m = new BusinessDebtManager();
        m.setPrimeRate(.05);
        for (double l : loans) m.issueLoan(sector, l, 1);
        m.setAssets(sector, assets);
        m.updateRates();
        m.startAuditMonth();
        return m;
    }

    static void theSectorDefaultsASliceAtATime() throws Exception {

        String IND = Sectors.INDUSTRY;
        double T = BusinessDebtManager.INSOLVENCY_TRIGGER, LGD = BusinessDebtManager.LOAN_LOSS_GIVEN_DEFAULT;
        double watch = Bank.SECTOR_WATCH_LEVERAGE;

        out.println("\n--- (14) the normal curve, and what it gives ---");

        // The exact values, from erfc to seventeen figures.
        close("N(0) is a half", BusinessDebtManager.normalCdf(0), .5, 0);
        close("N(1.96) is 0.975", BusinessDebtManager.normalCdf(1.96), 0.9750021048517795, 1e-14);
        close("N(-1) is 0.1587", BusinessDebtManager.normalCdf(-1), 0.15865525393145707, 1e-14);
        close("N(-3) is 0.00135, to the tail's own figures", BusinessDebtManager.normalCdf(-3),
                0.0013498980316300957, 1e-16);
        double worstSym = 0;
        for (double x = 0; x <= 12; x += .01) {
            worstSym = Math.max(worstSym, Math.abs(BusinessDebtManager.normalCdf(x)
                    + BusinessDebtManager.normalCdf(-x) - 1));
        }
        close("...and N(x) + N(-x) is one", worstSym, 0, 1e-15);
        close("a loan's loss given default is what it does not recover: 1 - LOAN_RECOVERY (0.7.12, round 2)",
                LGD, 1 - BusinessDebtManager.LOAN_RECOVERY, 0);
        close("...and a bond's 1 - BOND_RECOVERY", BusinessDebtManager.BOND_LOSS_GIVEN_DEFAULT,
                1 - BusinessDebtManager.BOND_RECOVERY, 0);
        close("at the default point half its firms default in a year",
                BusinessDebtManager.defaultProbability(T), .5, 1e-15);

        out.printf("   at ASSET_VOLATILITY %.2f:%n", BusinessDebtManager.ASSET_VOLATILITY);
        out.println("     leverage   default a year   a month   lost a year, of its loans / bonds");
        for (double L : new double[] {.3, .5, .7, .9, 1.1, 1.3, 1.5, 2.0, 3.0}) {
            double pd = BusinessDebtManager.defaultProbability(L);
            out.printf("       %.2f        %6.2f%%        %6.2f%%       %6.2f%%    %6.2f%%%n", L, pd * 100,
                    BusinessDebtManager.monthlyDefaultShare(L) * 100, LGD * pd * 100,
                    BusinessDebtManager.BOND_LOSS_GIVEN_DEFAULT * pd * 100);
        }

        out.println("\n--- (14) a sector held at a leverage loses its defaulted firms' slice, pro rata ---");

        double L = 1.2;
        BusinessDebtManager held = lender(IND, 40_000 / L, 30_000, 10_000);
        double h = hazard(L);
        close("fixture: the lender's hazard is the brief's, 1 - (1 - PD)^(1/12)",
                BusinessDebtManager.monthlyDefaultShare(L), h, 1e-15);
        double off = held.restructureInsolventSectors();
        out.printf("   at %.2f times its assets: %.3f%% of its debt defaults this month, %,.2f written off%n",
                L, h * 100, off);
        close("a sector at leverage L writes off principal x h(L) x (1 - LOAN_RECOVERY) in the month",
                held.getWrittenOffThisMonth(IND), 40_000 * h * LGD, 1e-9);
        close("...which is what the month's sweep returns", off, 40_000 * h * LGD, 1e-9);
        close("...and the debt that defaulted is h of it", held.getDefaultedThisMonth(IND), 40_000 * h, 1e-9);
        java.util.List<BusinessDebt> loans = held.getLoans(IND);
        close("...every loan falls pro rata: the first", loans.get(0).getOutstandingPrincipal(),
                30_000 * (1 - h * LGD), 1e-9);
        close("...and the second", loans.get(1).getOutstandingPrincipal(), 10_000 * (1 - h * LGD), 1e-9);
        close("...its assets are untouched - the firms keep their plant", held.getAssets(IND), 40_000 / L, 0);
        assertTrue("...it is not restructured, not on its record and not shut out",
                !held.wasRestructuredThisMonth(IND) && held.getRestructureCount(IND) == 0
                        && !held.isBorrowingBlocked(IND));
        // (Here at 1.0, as round 1 had it: at 1.2 the old leverage spread sat at
        // its MAX_SPREAD cap, which the curve no longer has.)
        BusinessDebtManager quoted = lender(IND, 10_000, 10_000);
        double rateBefore = quoted.getRate(IND);
        quoted.restructureInsolventSectors();
        assertTrue("...and owing less against the same assets, its next loan is quoted less",
                quoted.getWrittenOffThisMonth(IND) > 0 && quoted.getRate(IND) < rateBefore);
        // ...and held there a year: the share of its debt that defaulted is PD(L).
        double survived = 1 - held.getDefaultShareThisMonth(IND);
        for (int m = 2; m <= BusinessDebtManager.DEFAULT_HORIZON_MONTHS; m++) {
            held.setAssets(IND, held.getPrincipal(IND) / L);
            held.restructureInsolventSectors();
            survived *= 1 - held.getDefaultShareThisMonth(IND);
        }
        close("held a year at a leverage, the share of its debt that defaulted is PD(L)",
                1 - survived, BusinessDebtManager.defaultProbability(L), 1e-12);

        out.println("\n--- (14) more defaults the deeper in debt, and nothing past dust under the watch line ---");

        boolean monotone = true;
        double lastPd = -1, lastH = -1, worstUnderWatch = 0, newsFrom = Double.NaN;
        double hAtT = BusinessDebtManager.monthlyDefaultShare(T);
        for (int i = 1; i <= 600; i++) {
            double lev = i / 100.0;
            double pd = BusinessDebtManager.defaultProbability(lev), hm = BusinessDebtManager.monthlyDefaultShare(lev);
            if (pd < lastPd || hm < lastH) monotone = false;
            lastPd = pd; lastH = hm;
            if (lev <= watch) worstUnderWatch = Math.max(worstUnderWatch, hm * LGD);
            if (Double.isNaN(newsFrom) && hm >= hAtT) newsFrom = lev;
        }
        out.printf("   under the watch line a month writes off at most %.3f%% of the debt; the month is news from %.2f%n",
                worstUnderWatch * 100, newsFrom);
        assertTrue("the default rate and the monthly slice rise with leverage, and never fall", monotone);
        assertTrue("...from nothing with no debt to all of it against no assets",
                BusinessDebtManager.defaultProbability(0) == 0
                        && BusinessDebtManager.defaultProbability(Double.POSITIVE_INFINITY) == 1);
        assertTrue("under the watch line no month's slice costs more than a sound book's year, BASE_LOSS_RATE",
                worstUnderWatch < Bank.BASE_LOSS_RATE);
        BusinessDebtManager inTrouble = lender(IND, 10_000, 12_000);
        inTrouble.restructureInsolventSectors();
        BusinessDebtManager atPoint = lender(IND, 10_000, 10_000 * T);
        atPoint.restructureInsolventSectors();
        assertTrue("a sector at 1.2 times its assets loses a slice and is not news; one at the default point is",
                inTrouble.getWrittenOffThisMonth(IND) > 0 && !inTrouble.defaultsAreNews(IND)
                        && atPoint.defaultsAreNews(IND));
        BusinessDebtManager sound = lender(IND, 100_000, 30_000);
        sound.restructureInsolventSectors();
        assertTrue("...and at 0.3 a month's slice of $30M of debt is under a cent",
                sound.getWrittenOffThisMonth(IND) < 1e-5);

        out.println("\n--- (14) past the default point with its plant standing, it is not written down whole ---");

        for (double lev : new double[] {2.0, 5.0}) {
            BusinessDebtManager past = lender(IND, 10_000, 10_000 * lev);
            assertTrue("fixture: " + lev + " times its assets is past INSOLVENCY_TRIGGER, against positive assets",
                    past.getPrincipal(IND) > past.getAssets(IND) * T && past.getAssets(IND) > 0);
            past.restructureInsolventSectors();
            close("at " + lev + " times its assets the month writes off its slice, principal x h x (1 - LOAN_RECOVERY)",
                    past.getWrittenOffThisMonth(IND), 10_000 * lev * hazard(lev) * LGD, 1e-9);
            assertTrue("...not down to RESTRUCTURE_TARGET of its assets in one month",
                    past.getPrincipal(IND) > past.getAssets(IND) * BusinessDebtManager.RESTRUCTURE_TARGET * 1.5);
            assertTrue("...and not banned, and not on its record",
                    !past.isBorrowingBlocked(IND) && past.getRestructureCount(IND) == 0
                            && !past.wasRestructuredThisMonth(IND) && !past.isInsolvent(IND));
        }

        out.println("\n--- (14) the backstop: a sector with nothing left is written down whole, and banned ---");

        BusinessDebtManager sunk = lender(IND, -100, 900);
        sunk.setCash(IND, -1_500);
        assertTrue("fixture: owing against assets below nothing is insolvent", sunk.isInsolvent(IND));
        close("the whole of its debt is written off - RESTRUCTURE_TARGET of nothing",
                sunk.restructureInsolventSectors(), 900, 1e-9);
        close("...its overdraft is forgiven", sunk.takeOverdraftForgiven(IND), 1_500, 1e-9);
        assertTrue("...it is restructured, not sliced", sunk.wasRestructuredThisMonth(IND)
                && sunk.getDefaultedThisMonth(IND) == 0);
        close("...one default on its record", sunk.getRestructureCount(IND), 1, 0);
        close("...and shut out for exclusionFor() of it", sunk.getBlockedMonths(IND),
                BusinessDebtManager.exclusionFor(1), 0);
        assertTrue("...which is news", sunk.defaultsAreNews(IND));

        out.println("\n--- (14) the allowance reads the same curve, staged firm by firm: a year on its sound firms, a loan's term on those past the watch line ---");

        /*
         * STAGED FIRM BY FIRM since round 2 (Jerus: "Smooth the loss
         * reserve"). These asserted a book whole in stage 1 up to the watch
         * line and whole in stage 2 past it; they assert the staged formula
         * now, computed here (staged()), at the same leverages - and that the
         * cliff at the line is gone.
         */
        double P = 10_000;
        close("far under the watch line its firms are sound: a year's BASE_LOSS_RATE, never less",
                Bank.sectorAllowance(P, P / .5), P * Bank.BASE_LOSS_RATE, 1e-12);
        assertTrue("fixture: at 0.5 even a loan's term of the curve is under BASE_LOSS_RATE",
                LGD * BusinessDebtManager.defaultProbability(.5, BusinessDebtManager.LOAN_TERM_MONTHS) < Bank.BASE_LOSS_RATE);
        /*
         * NEARER IT: between where the curve's year passes BASE_LOSS_RATE and
         * the watch line - 0.85 until 0.7.12 round 2, where the curve's year
         * at the old 60% loss was over it; at a loan's own loss it passes it
         * at about 0.88, so the point is read off the constants now.
         */
        double lo = .5, hi = watch;
        for (int i = 0; i < 200; i++) {
            double mid = (lo + hi) / 2;
            if (LGD * BusinessDebtManager.defaultProbability(mid) > Bank.BASE_LOSS_RATE) hi = mid; else lo = mid;
        }
        double near = (hi + watch) / 2;
        assertTrue("fixture: the curve's year passes BASE_LOSS_RATE under the watch line", hi < watch);
        double pd85 = BusinessDebtManager.normalCdf(Math.log(near / T) / BusinessDebtManager.ASSET_VOLATILITY);
        assertTrue("fixture: at " + String.format("%.3f", near) + " the curve's year is over BASE_LOSS_RATE",
                LGD * pd85 > Bank.BASE_LOSS_RATE);
        close("...nearer it, a year on its sound firms and a loan's term on the share past the line",
                Bank.sectorAllowance(P, P / near), staged(P, near), 1e-9);
        close("...the share past it being N(ln(L / SECTOR_WATCH_LEVERAGE) / ASSET_VOLATILITY)",
                Bank.stageTwoShare(P, P / near), BusinessDebtManager.normalCdf(Math.log(near / watch)
                        / BusinessDebtManager.ASSET_VOLATILITY), 1e-15);
        close("...half of them at the watch line itself", Bank.stageTwoShare(P, P / watch), .5, 1e-15);
        close("...so there, half a year's loss and half a lifetime's",
                Bank.sectorAllowance(P, P / watch), staged(P, watch), 1e-9);
        double pd12 = BusinessDebtManager.normalCdf(Math.log(1.2 / T) / BusinessDebtManager.ASSET_VOLATILITY);
        double life12 = P * LGD * (1 - Math.pow(1 - pd12,
                BusinessDebtManager.LOAN_TERM_MONTHS / (double) BusinessDebtManager.DEFAULT_HORIZON_MONTHS));
        close("past it, most of the lifetime loss over a loan's term, staged",
                Bank.sectorAllowance(P, P / 1.2), staged(P, 1.2), 1e-9);
        assertTrue("...between a year's loss and the whole lifetime's",
                Bank.sectorAllowance(P, P / 1.2) >= P * Math.max(Bank.BASE_LOSS_RATE, LGD * pd12)
                        && Bank.sectorAllowance(P, P / 1.2) <= life12 + 1e-9);
        close("...and a sector with nothing left holds all it owes, which the backstop writes off",
                Bank.sectorAllowance(P, 0), P, 0);
        double worstStep = 0, lastHeld = -1;
        boolean rises = true;
        for (int i = 1; i <= 3000; i++) {
            double lev = i / 1000.0;
            double perDollar = Bank.sectorAllowance(P, P / lev) / P;
            if (perDollar < lastHeld - 1e-15) rises = false;
            if (lastHeld >= 0) worstStep = Math.max(worstStep, perDollar - lastHeld);
            lastHeld = perDollar;
        }
        double firstCut = P * (LGD * BusinessDebtManager.defaultProbability(watch, BusinessDebtManager.LOAN_TERM_MONTHS)
                - Math.max(Bank.BASE_LOSS_RATE, LGD * BusinessDebtManager.defaultProbability(watch)));
        double across = Bank.sectorAllowance(P, P / (watch + 1e-4)) - Bank.sectorAllowance(P, P / (watch - 1e-4));
        double acrossTight = Bank.sectorAllowance(P, P / (watch + 1e-6)) - Bank.sectorAllowance(P, P / (watch - 1e-6));
        out.printf("   steepest: %.4f%% of the debt a thousandth of leverage; across the watch line %.6f%% (the first cut jumped %.2f%% there)%n",
                worstStep * 100, acrossTight / P * 100, firstCut / P * 100);
        assertTrue("the allowance rises with leverage and never falls", rises);
        assertTrue("...and has no cliff at the watch line: the step across it shrinks with the step, as a continuous one does",
                acrossTight >= 0 && acrossTight < across / 50);

        // Held past the watch line: its lifetime loss is set aside the month it
        // crosses, and every slice after is drawn from it, not from capital.
        Bank provider = new Bank();
        provider.injectCapital(100_000);
        provider.refresh(1, 1_000_000, 0, 0, 0, 0);
        BusinessDebtManager desk = lender(IND, 80_000, 40_000);
        provider.startMonth();
        provider.lend(40_000);
        provider.refresh(1, 1_000_000, 0, 40_000, 0, 0);
        provider.provide(owing(IND, 40_000, 80_000), 0, 0);
        provider.closeMonth();
        double stage1At = provider.getSectorAllowance(IND);
        // It weakens past the line: its assets fall to leave it at 1.2.
        provider.startMonth();
        desk.setAssets(IND, 40_000 / 1.2);
        provider.provide(owing(IND, 40_000, 40_000 / 1.2), 0, 0);
        double crossing = provider.provisions();
        double setAside = provider.getSectorAllowance(IND);
        provider.closeMonth();
        double slices = 0, providedAfter = 0, beyond = 0, worstDraw = 0, worstMove = 0;
        for (int m = 0; m < BusinessDebtManager.DEFAULT_HORIZON_MONTHS; m++) {
            provider.startMonth();
            desk.setAssets(IND, desk.getPrincipal(IND) / 1.2);
            double slice = desk.restructureInsolventSectors();
            provider.writeOffSector(IND, desk.getWrittenOffThisMonth(IND));
            provider.refresh(1, 1_000_000, 0, desk.getPrincipal(IND), 0, 0);
            provider.provide(owing(IND, desk.getPrincipal(IND), desk.getAssets(IND)), 0, 0);
            slices += slice;
            providedAfter += provider.provisions();
            beyond += provider.getWriteOffsBeyondAllowance();
            worstDraw = Math.max(worstDraw, Math.abs(provider.getAllowanceUsed() - slice));
            worstMove = Math.max(worstMove, Math.abs(provider.equity() - provider.getOpeningEquity() - provider.getNetIncome()));
            provider.closeMonth();
        }
        out.printf("   crossing the line provided %,.1f (stage 1 held %,.1f); a year's slices %,.1f, provided after %,.1f%n",
                crossing, stage1At, slices, providedAfter);
        close("moving past the watch line provides the rise in its staged loss, less the year it held",
                crossing, setAside - stage1At, 1e-9);
        close("...which is the staged loss at its new leverage", setAside, staged(40_000, 1.2), 1e-9);
        assertTrue("...which is more than the year of slices that follow", setAside > slices);
        close("every slice after is drawn from the allowance", worstDraw, 0, 1e-9);
        close("...and none of it reaches the month past it", beyond, 0, 1e-9);
        assertTrue("...so the year's provisions are less than its write-offs: the loss was taken when it crossed",
                providedAfter < slices);
        close("...and every month its equity moved by its net income and nothing else", worstMove, 0, 1e-9);

        out.println("\n--- (14) a town with a claim taken on each month: a slice every month, and the money audit closes ---");

        Path root = TempDirs.create("bankcheck-slices");
        Game city = new Game(new GameFiles(root.resolve("data"), root.resolve("no-legacy")));
        System.setOut(quiet);
        try {
            city.run();
            // THE TREASURY THIS FIXTURE WAS WRITTEN AGAINST (0.7.10): its build list
            // is bought out of cash, and a city founds on D$100M since 0.7.10, not the
            // D$2.5B it assumed - so it is given that, the Wealthy preset's, explicitly.
            city.setCashForTest(Founding.WEALTHY_CASH);
            city.getForeignAccounts().pinRate(1.0);
            city.buildStack(template(city, "House"), 300, false);
            city.buildStack(template(city, "Convenience Store"), 6, false);
            city.buildStack(template(city, "Industrial Bakery"), 2, false);
            city.buildStack(template(city, "Construction Depot"), 4, false);
            city.buildStack(template(city, "Coal Power Plant"), 1, false);
            city.buildStack(template(city, "Commercial Bank"), 1, false);
            /*
             * LUXURY RETAIL SITS THIS ONE OUT (0.7.8, since round 3). The
             * question is retail's slices, and the quiet months below need no
             * other sector past the default point. That held by luck: on
             * round 3's build and on this one, the city's boutiques had borrowed $7.7M against $4.7M by month 74
             * (the round-2 build: $2.8M against $2.2M) and were past the
             * default point, news, in every one of the twelve months - "0 of
             * the 12 months" quiet, measured on both. Held from the founding
             * they never build, and the fixture causes its own condition. See
             * BusinessInvestment.holdSector().
             */
            city.getBusinessInvestment().holdSector(Sectors.LUXURY_RETAIL);
            /*
             * FREIGHT IS FUNDED, FOR THE SAME REASON (FR2, 2026-10-19). Freight
             * buys its trucks out of its revenue and its lender's credit, as a
             * sector buys its vans, and a founded Freight in a town of three
             * hundred houses earns almost nothing: it sat at no cash, owing
             * D$4-7k against assets of D$2-5k (its tiny fleet bought on credit),
             * and every time retail's defaults shook the town its leverage
             * crossed the default point (1.5) - "Freight: 4.9 owed, 2.3 owned,
             * 59% defaulted" in the months retail was NOT news. The quiet
             * months this section needs went from five to two. Before FR2 it
             * was luck again: one month in twelve showed Freight past the line.
             * D$1M (HaulageCheck funds its Freight with D$1B for the same
             * reason) pays for the whole fleet this town needs - 0.4 of a truck
             * - out of its own cash, owing nothing, so the fixture causes its own
             * condition: no sector but retail is ever past the line.
             */
            city.getSectors().freight().setCash(1_000);
            city.simulateMonths(SLICE_TOWN_MONTHS);
        } finally {
            System.setOut(out);
        }
        BusinessDebtManager credit = city.getEconomyManager().getBusinessDebtManager();
        String RET = Sectors.RETAIL;
        double retailAssets = credit.getAssets(RET);
        assertTrue("fixture: the city has a standing bank, and retail has plant to lend against",
                city.getBank().getBranches() >= 1 && !city.getBank().isInsolvent() && retailAssets > 0);
        assertTrue("fixture: the claim taken on each month is past the watch line and under the default point, the next one past it",
                SLICE_LEVERAGE > Bank.SECTOR_WATCH_LEVERAGE && SLICE_LEVERAGE < BusinessDebtManager.INSOLVENCY_TRIGGER
                        && PAST_THE_LINE_LEVERAGE > BusinessDebtManager.INSOLVENCY_TRIGGER);
        int sliceMonths = 0, cleanMonths = 0, bankAgrees = 0, quietMonths = 0, noticeRight = 0;
        double worstResidual = 0, worstRelative = 0;
        System.setOut(quiet);
        try {
            for (int m = 0; m < 12; m++) {
                // It owes SLICE_LEVERAGE times what it owns - taken on between months, as the money check's own stressed
                // sector is: a claim, no money moved. Taken on again each month, so each month has a slice to default.
                credit.issueLoan(RET, Math.max(0, SLICE_LEVERAGE * credit.getAssets(RET) - credit.getPrincipal(RET)), city.getMonth());
                /*
                 * FC2, 2026-11-23: RETAIL'S TILL PAYS ITS MONTH. The condition of this section is a slice that the leverage alone defaults:
                 * the claim sits at SLICE_LEVERAGE, a month's hazard of 1.8% of its debt, under the 5.6% that is news. A slice is not the
                 * only way a month defaults, though: a sector whose till is short with no lender behind it defaults the share of its
                 * bills it could not pay (CAN'T PAY MEANS DEFAULT), and a debt over the ceiling has behind it nothing but the interest
                 * reserve. On FC2's path retail's bills were D$1.07k in months 3 to 6, all interest, and then D$2.00k, D$2.27k, D$2.36k,
                 * D$3.00k, D$3.32k and D$4.44k in months 7 to 12 against a till of nothing: the reserve paid the D$1.0k of interest and the
                 * rest was short, 46%, 33%, 27%, 39%, 37% and 45% of the month's bills (reason CEILING), and that share of its debt
                 * defaulted - news in 6 of the 12 months with its leverage 1.09 to 1.13 after the slice, under the default point all the
                 * while. What the stores earn is the played path's and not this section's, so the fixture causes its own condition: the till
                 * is lifted between months, as the claim is, to SLICE_TILL_MONTHS months of the bills it last read, so a month's bills are
                 * paid out of it whatever the town's stores took, and what defaults is the slice and nothing else.
                 */
                double tillBills = Math.max(credit.getMonthObligations(RET), credit.getMonthlyInterest(RET));
                city.getEconomyManager().setSectorCash(RET,
                        Math.max(city.getEconomyManager().getSectorCash(RET), SLICE_TILL_MONTHS * tillBills));
                city.simulateMonths(1);
                MoneyAudit.Result audit = city.getLastMoneyAudit();
                worstResidual = Math.max(worstResidual, Math.abs(audit.residual));
                worstRelative = Math.max(worstRelative, audit.relative());
                if (credit.getDefaultedThisMonth(RET) > 0 && !credit.wasRestructuredThisMonth(RET)) sliceMonths++;
                if (Math.abs(audit.residual) < MoneyAudit.tolerance(audit.moved())) cleanMonths++;
                // ...its loans' part, and since 0.7.12 what its holdings of the
                // sector's bonds lost, at what they cost it (round 2: the bank
                // holds retail's bonds in this city since each class recovers
                // its own share).
                if (Math.abs(city.getBank().getWrittenOff(RET) - credit.getWrittenOffThisMonth(RET)
                        + credit.getInsuredWrittenOffThisMonth(RET)
                        - city.getBondMarket().getBankLossThisMonth(RET)) < 1e-9) bankAgrees++;
                // The notice (Inbox, "defaults") is live exactly when some
                // sector's month was news - never on retail's slices alone.
                boolean anyNews = false;
                for (String s : credit.sectors()) {
                    if (credit.defaultsAreNews(s)) out.printf("   measured defaults news: %s at m%d, leverage %.6f%n", s, city.getMonth(), credit.getLeverage(s));
                    anyNews |= credit.defaultsAreNews(s);
                }
                if (!anyNews) quietMonths++;
                if ((city.getInbox().live("defaults") != null) == anyNews) noticeRight++;
            }
        } finally {
            System.setOut(out);
        }
        out.printf("   retail sliced in %d of 12 months, written off $%,.0fk in all; worst residual $%.4fk%n",
                sliceMonths, credit.getWrittenOffTotal(RET), worstResidual);
        close("fixture: retail's firms really did default, a slice a month, for months", sliceMonths, 12, 0);
        close("every month of it closes to the cent", cleanMonths, 12, 0);
        assertTrue("...and within 0.01% of what moved", worstRelative < 1e-4);
        close("...and the bank wrote off what the lender did, every month", bankAgrees, 12, 0);
        out.printf("   %d of the 12 months had slices and nothing past the default point%n", quietMonths);
        close("fixture: months went by with retail's firms defaulting and nothing past the line", quietMonths, 12, 0);
        close("the defaults notice is live exactly in the months that were news, and in no other", noticeRight, 12, 0);

        // ...and past the default point it is news: twice what it owns, and two months of what that claim's interest
        // costs in its till, so what defaults is the leverage's share and not a month it could not pay (a sector with
        // nothing in its till defaulted all of its debt when it was overdrawn by the interest).
        credit.issueLoan(RET, Math.max(0, PAST_THE_LINE_LEVERAGE * credit.getAssets(RET) - credit.getPrincipal(RET)), city.getMonth());
        city.getEconomyManager().setSectorCash(RET, 2 * credit.getMonthlyInterest(RET));
        System.setOut(quiet);
        try {
            city.simulateMonths(1);
        } finally {
            System.setOut(out);
        }
        Notice raised = city.getInbox().live("defaults");
        out.printf("   pushed past the default point: %.1f%% of retail's debt defaulted, notice %s%n",
                credit.getDefaultShareThisMonth(RET) * 100, raised == null ? "none" : "\"" + raised.getTitle() + "\"");
        assertTrue("fixture: retail's month was past the default point", credit.defaultsAreNews(RET));
        assertTrue("...and the inbox says so, naming it",
                raised != null && String.join("\n", raised.getBody()).contains(RET));
        assertTrue("...and the month still closes", Math.abs(city.getLastMoneyAudit().residual)
                < MoneyAudit.tolerance(city.getLastMoneyAudit().moved()));
    }

    /* ============ 15. A FAILING SECTOR'S PLANT, SOLD TO THE BUILDERS (0.7.8) ============

       Jerus, 2026-09-23: "Sell a failing sector's plant ... to construction
       company just in materials, and land to treasury". A town whose
       retail sector is put in distress - owing past what it owns, shut out
       of credit, overdrawn, two years of losses on its record - so the
       distress rule retires a shop inside a month the audit strikes. What it
       has to prove: the builders pay for the shop's material at the day's
       price and take it into their stock, the seller's till takes the same
       sum, both cash-flow statements close, and the month's audit closes;
       and a builder that cannot pay buys nothing, the building scrapped for
       nothing as it always was.
       ======================================================================= */

    /**
     * Retail held from ordering a shop, as the first sale's loop holds it (BA1, 2026-11-05): credit shut for twelve months, the
     * register's twelve losing months so the owners raise nothing, and the till overdrawn by `overdraft` so a banned sector
     * builds only what its cash covers. Called before each month played after that sale: while orders were capped retail
     * ordered nothing in those months; with no cap (BA1) it ordered a shop in the first of them (4 standing, 1 on site), the
     * distress rule does not shrink a sector with an order in flight ("building, not shrinking"), and the second sale
     * below never came in thirty-six months. Held, retail comes to the second sale as it did on main: 3 shops, none on site.
     */
    static void holdFromOrdering(Game city, String sector, double overdraft) {
        BusinessDebtManager credit = city.getEconomyManager().getBusinessDebtManager();
        java.util.Map<String, Integer> shut = new java.util.LinkedHashMap<>(credit.getBlockedMonthsAll());
        shut.put(sector, 12);
        credit.restoreCreditRecord(credit.getRestructureCounts(), shut);
        int row = Equity.indexOf(sector);
        for (int k = 0; k < Equity.RECORD_MONTHS; k++) city.getEquity().recordMonth(row, -1, 0);
        EconomyManager econ = city.getEconomyManager();
        if (overdraft > 0) econ.setSectorCash(sector, Math.min(econ.getSectorCash(sector), -overdraft));
    }

    /** Sets both distress-loss streaks (QR1), leaving every other sector's histories as they stand. */
    static void restoreDistressStreaks(BusinessInvestment plans, String sector, int months) {
        java.util.Map<String, Integer> streaks = new java.util.LinkedHashMap<>(plans.getLossMonthsState());
        streaks.put(sector, months);
        plans.restoreLossMonths(streaks);
        java.util.Map<String, Integer> operating = new java.util.LinkedHashMap<>(plans.getOperatingLossMonthsState());
        operating.put(sector, months);
        plans.restoreOperatingLossMonths(operating);
    }

    /** Causes the next strike's operating loss with real shop repairs, sized from its booked revenue (QR1). Returns its previous own rate, or zero for the default. */
    static double losingShopRepairs(Game city, Sector retail, BuildingsTemplate shop) {
        double previous = shop.hasOwnRepairs() ? shop.repairsPerYear() : 0;
        EconomyManager econ = city.getEconomyManager();
        double price = city.getBuildingManager().getConstructionMaterialPrice();
        double revenue = Math.max(0, retail.pending().revenue());
        double bill = econ.maintenanceBillFor(retail, price);
        assertTrue("fixture: the standing shop has a positive repair bill to scale", bill > 0);
        if (bill > 0) shop.setRepairsPerYear(shop.repairsPerYear() * (1 + 2 * Math.max(1, revenue) / bill));
        assertTrue("fixture: the shop's real repair bill exceeds its booked revenue",
                econ.maintenanceBillFor(retail, price) > revenue);
        return previous;
    }

    static void aFailingSectorsPlantIsSoldToTheBuilders() throws Exception {

        out.println("\n--- (15) a failing sector's plant is sold to the builders, as its materials ---");

        Path root = TempDirs.create("bankcheck-salvage");
        Game city = new Game(new GameFiles(root.resolve("data"), root.resolve("no-legacy")));
        ham.citybuildersim.sectors.Retail retail = city.getSectors().retail();
        int arrivals = 0;
        System.setOut(quiet);
        try {
            city.run();
            // THE TREASURY THIS FIXTURE WAS WRITTEN AGAINST (0.7.10): its build list
            // is bought out of cash, and a city founds on D$100M since 0.7.10, not the
            // D$2.5B it assumed - so it is given that, the Wealthy preset's, explicitly.
            city.setCashForTest(Founding.WEALTHY_CASH);
            city.getForeignAccounts().pinRate(1.0);
            city.buildStack(template(city, "House"), 300, true);
            // A LONE SHOP: the capacity rule (BusinessInvestment.planRetirement) sells a shop's worth of what retail
            // has spare in whole shops, and one is more than the town's customers leave spare, so the distress rule
            // is the one that retires it (FS9; six shops were spare to the capacity rule in the town's first months).
            city.buildStack(template(city, "Convenience Store"), 1, true);
            city.buildStack(template(city, "Industrial Bakery"), 2, true);
            city.buildStack(template(city, "Construction Depot"), 4, true);
            city.buildStack(template(city, "Coal Power Plant"), 1, true);
            city.buildStack(template(city, "Commercial Bank"), 1, true);
            // The bank's branches neither open nor close in the month: a branch the bank closes is another sale of plant.
            city.getBusinessInvestment().holdBranches();
            // The capacity rule reads no demand before the town's families have arrived and shopped: wait for them.
            while (retail.retirementDemandAndCapacity(city)[0] <= 0 && arrivals < FAMILIES_WITHIN_MONTHS) {
                city.simulateMonths(1);
                arrivals++;
            }
        } finally {
            System.setOut(out);
        }
        String RET = Sectors.RETAIL;
        BusinessDebtManager credit = city.getEconomyManager().getBusinessDebtManager();
        EconomyManager econ = city.getEconomyManager();
        BusinessInvestment plans = city.getBusinessInvestment();
        ham.citybuildersim.sectors.Construction builders = city.getSectors().construction();
        BuildingsTemplate shop = template(city, "Convenience Store");
        java.util.List<Game.Retirement> retirements = new java.util.ArrayList<>();
        city.watchRetirements(retirements::add);
        double[] measure = retail.retirementDemandAndCapacity(city);
        assertTrue("fixture: the town's families came and want groceries, within the months waited for them", measure[0] > 0);
        assertTrue("fixture: retail has a shop to retire and nothing spare to sell, so only the distress rule would retire it",
                city.getBuildingManager().getQuantity(shop.getId()) > 0 && credit.getAssets(RET) > 0
                        && measure[1] <= measure[0] * (1 + BusinessInvestment.RETIREMENT_SLACK));
        credit.issueLoan(RET, Math.max(0, 1.3 * credit.getAssets(RET) - credit.getPrincipal(RET)), city.getMonth());

        // Held in distress, caused: shut out of credit, overdrawn with no lender, the register's twelve losing months
        // (holdFromOrdering) and both losing streaks the rule reads; the builders in funds. The played month must also
        // lose on running costs: a paying month would reset the operating streak and keep the plant (QR1).
        Game.Salvage sale = null;
        MoneyAudit.Result audit = null;
        double stockBefore = 0, shopsBefore = 0, priceBefore = 0, overdrawnBy = 0, costBefore = 0;
        double tillWas = econ.getSectorCash(RET);
        holdFromOrdering(city, RET, 2 * shop.getCashCost());
        overdrawnBy = econ.getSectorCash(RET) - tillWas;
        restoreDistressStreaks(plans, RET, BusinessInvestment.DISTRESS_LOSS_MONTHS);
        double buildersHad = builders.getCash();
        econ.setSectorCash(builders.key(), Math.max(buildersHad, BUILDERS_CASH_FOR_A_SALE));
        double handedToBuilders = builders.getCash() - buildersHad;
        stockBefore = builders.getSalvage();
        costBefore = builders.getSalvageCost();
        shopsBefore = city.getBuildingManager().getQuantity(shop.getId());
        // The day's price: the materials market strikes later in the
        // month than the retirement, so the price it sold at is the
        // one standing when the month opened.
        priceBefore = city.getMarkets().get(Good.MATERIALS).getLocalPrice();
        double repairsBefore = losingShopRepairs(city, retail, shop);
        System.setOut(quiet);
        try {
            city.simulateMonths(1);
        } finally {
            shop.setRepairsPerYear(repairsBefore);
            System.setOut(out);
        }
        audit = city.getLastMoneyAudit();
        assertTrue("fixture: the played sale month lost on retail's running costs and kept the operating-loss runway",
                retail.statement().operatingIncome - retail.statement().otherParts.getOrDefault(OldMetal.SOLD, 0.0) < 0
                        && plans.getOperatingLossMonths(RET) >= BusinessInvestment.DISTRESS_LOSS_MONTHS);
        for (Game.Salvage s : city.getSalvageThisMonth()) {
            if (s.seller().equals(RET) && s.distress() && sale == null) sale = s;
        }
        assertTrue("fixture: retail in distress retired plant, and the rule that did it was the distress rule",
                sale != null);
        if (sale == null) return;
        Game.Retirement observed = retirements.stream().filter(r -> r.distress() && r.sector().equals(RET)).findFirst().orElse(null);
        assertTrue("the receipt observer records the actual distress sale, with plot cash and the builders' material payment",
                observed != null && observed.buildings() == sale.buildings() && observed.plotPaid() >= 0 && observed.runningIncome() < 0
                        && observed.materialPaid() == sale.paid());
        /*
         * ...IN A MONTH THAT NO OTHER SECTOR SOLD PLANT IN (LD1). The builders' stock and cash below move by every sale of
         * the month, and the figures asserted are this sale's: a second sale in the month (the builders' cash moved out
         * $1,352.7k where retail's was $109.8k) made "their stock rose by the units" read 118.5 against
         * 8.5 and "the builders' cash moved out by what they paid" 1,352.7 against 109.8.
         */
        assertTrue("fixture: retail's was the month's only sale of plant", city.getSalvageThisMonth().size() == 1);
        double shopsGone = shopsBefore - city.getBuildingManager().getQuantity(shop.getId());
        out.printf("   month %d: %d %s retired, %.0f units of material at $%,.3fk - the builders paid $%,.1fk%n",
                city.getMonth(), sale.buildings(), sale.building(), sale.units(), sale.price(), sale.paid());
        // 0.7.106 (Jerus's A23): the share a demolition recovers, ConstructionControl.SALVAGE_SHARE; all of it until then.
        close("the material sold is the share a demolition recovers of the template's own, times the buildings retired",
                sale.units(), template(city, sale.building()).getConstructionMaterials() * (double) sale.buildings()
                        * ConstructionControl.SALVAGE_SHARE, 1e-9);
        close("...a shop's material, the shops the city lost", sale.buildings(), shopsGone, 0);
        assertTrue("fixture: the builders could pay for all of it", sale.unitsBought() == sale.units() && sale.paid() > 0);
        close("the builders paid the units at the day's price for material", sale.paid(), sale.units() * sale.price(), 1e-9);
        close("...the materials market's own price, as it stood that day", sale.price(), priceBefore, 1e-9);
        close("their stock rose by the units, less what the month's sites drew from it",
                builders.getSalvage(), stockBefore + sale.unitsBought() - city.getSalvageUsedThisMonth(), 1e-9);
        close("...and it is on their balance sheet at the day's price", builders.getInventoryValue(),
                builders.getSalvage() * city.getMarkets().get(Good.MATERIALS).getLocalPrice(), 1e-9);
        close("the builders' cash moved out by what they paid", city.getSalvageThisMonth(builders.key()), sale.paid(), 1e-9);
        close("...and the seller's in by the same", city.getSalvageThisMonth(RET), -sale.paid(), 1e-9);
        SectorBooks.SectorMonth sellerBooks = city.getSectorBooks().get(RET);
        SectorBooks.SectorMonth builderBooks = city.getSectorBooks().get(builders.key());
        close("...both on their cash-flow statements", sellerBooks.salvage() + builderBooks.salvage(), 0, 1e-9);
        close("...which close for the seller, but for the overdraft the fixture handed it",
                sellerBooks.unexplained(), overdrawnBy, MoneyAudit.tolerance(1e-6, sellerBooks.unexplainedScale()));
        close("...and for the builders, but for the cash the fixture handed them", builderBooks.unexplained(), handedToBuilders,
                MoneyAudit.tolerance(1e-6, builderBooks.unexplainedScale()));
        assertTrue("and the month's money audit closes, to the cent",
                audit != null && Math.abs(audit.residual) < MoneyAudit.tolerance(audit.moved()));

        /*
         * ...AND WHAT THEY BUILD WITH FROM IT IS A COST (0.7.8, round 3): at
         * what they paid for it, as the stock is drawn, and no cash - the
         * cash left at the sale. The sites draw early in the month, before
         * the retirements, so they build with it from the month after; and a
         * month's draw is in the ledger struck and banked at the top of the
         * month after that, with the rest of it.
         */
        double drawnUnits = 0, drawnCost = 0;
        int waited = 0;
        Game.BuildResult ordered = null;
        MoneyAudit.Result nextAudit;
        System.setOut(quiet);
        try {
            // Work for the crews that the city's free yard does not cover:
            // the yard emptied, land to put it on, and four paved roads ordered.
            city.getBuildingManager().takeFromYard(city.getBuildingManager().getConstructionMaterials());
            city.getLandManager().setOwnedSqFt(city.getLandManager().getOwnedSqFt() + 10_000_000L);
            ordered = city.buildStack(template(city, "Paved Road"), 4, false);
            while (drawnUnits <= 0 && waited < 12) {
                double costAtOpen = builders.getSalvageCost();
                holdFromOrdering(city, RET, 2 * shop.getCashCost());
                city.simulateMonths(1);
                waited++;
                drawnUnits = city.getSalvageUsedThisMonth();
                drawnCost = costAtOpen + city.getSalvageThisMonth(builders.key()) - builders.getSalvageCost();
            }
            holdFromOrdering(city, RET, 2 * shop.getCashCost());
            city.simulateMonths(1);
            nextAudit = city.getLastMoneyAudit();
        } finally {
            System.setOut(out);
        }
        assertTrue("fixture: the city ordered work its yard does not cover", ordered == Game.BuildResult.SUCCESS);
        assertTrue("fixture: the builders built with it in a later month", drawnUnits > 0 && drawnCost > 0);
        Sector.Statement built = builders.statement();
        out.printf("   drew %,.0f units, $%,.1fk of what they paid - booked as the next month's input%n", drawnUnits, drawnCost);
        close("what they built with from it is on their income statement, at what they paid for it",
                built.paidEarlier, drawnCost, 1e-6);
        close("...as a named input", built.otherInputs.getOrDefault("Material from scrapped plant", 0.0),
                built.paidEarlier, 1e-9);
        SectorBooks.SectorMonth builtBooks = city.getSectorBooks().get(builders.key());
        close("...and no cash: the cash flow adds it back", builtBooks.paidEarlier(), built.paidEarlier, 1e-9);
        close("...and closes", builtBooks.unexplained(), 0, MoneyAudit.tolerance(1e-6, builtBooks.unexplainedScale()));
        assertTrue("...and that month's money audit closes, to the cent",
                Math.abs(nextAudit.residual) < MoneyAudit.tolerance(nextAudit.moved()));

        /*
         * ...AND A SHOP OF ITS OWN TO RETIRE (0.7.17, re-caused). The founding
         * town's four depots are idle from its last house on, and since the
         * builders lay idle crews off (sectors.Construction, THE CREWS THE
         * WORK NEEDS) about a hundred of its 340 jobs go with them:
         * unemployment rises from about a third to past a half, retail sells
         * less, and its spare-capacity rule retires a shop more than it did -
         * so with the distress sales above, retail came to this fixture with
         * no convenience store and the distress rule had nothing to scrap.
         * Measured with the layoffs alone and under one crew a building
         * ("retired plant again" FAIL); with the tree's rule it came with one
         * to spare. So the city builds retail a store, standing, before the
         * test: the condition - a failing sector with plant, and builders who
         * cannot pay for it - is caused here, not left to what the months
         * before happened to leave. The assertions are unchanged.
         */
        Game.BuildResult spareShop;
        System.setOut(quiet);
        try {
            spareShop = city.buildStack(shop, 1, true);
        } finally {
            System.setOut(out);
        }
        assertTrue("fixture: retail owns a shop of its own to retire",
                spareShop == Game.BuildResult.SUCCESS && city.getBuildingManager().getQuantity(shop.getId()) > 0);

        assertTrue("fixture: retail has no order in flight (the distress rule does not shrink a sector that is building)",
                city.getBuildingManager().getUnderConstructionBySector(RET) == 0);
        // A builder that cannot pay buys nothing: the building is scrapped
        // for nothing, as it always was. Retail is put in distress as above, the builders overdrawn, and the month played.
        Game.Salvage broke = null;
        retirements.clear();
        holdFromOrdering(city, RET, 2 * shop.getCashCost());
        restoreDistressStreaks(plans, RET, BusinessInvestment.DISTRESS_LOSS_MONTHS);
        econ.setSectorCash(builders.key(), -1e12 * PriceLevel.FACTOR);
        repairsBefore = losingShopRepairs(city, retail, shop);
        System.setOut(quiet);
        try {
            city.simulateMonths(1);
        } finally {
            shop.setRepairsPerYear(repairsBefore);
            System.setOut(out);
        }
        assertTrue("fixture: the broke-builders month lost on retail's running costs and kept the operating-loss runway",
                retail.statement().operatingIncome - retail.statement().otherParts.getOrDefault(OldMetal.SOLD, 0.0) < 0
                        && plans.getOperatingLossMonths(RET) >= BusinessInvestment.DISTRESS_LOSS_MONTHS);
        for (Game.Salvage s : city.getSalvageThisMonth()) {
            if (s.seller().equals(RET)) broke = s;
        }
        assertTrue("fixture: retail retired plant again, with the builders overdrawn", broke != null);
        if (broke == null) return;
        Game.Retirement observedBroke = retirements.stream().filter(r -> r.distress() && r.sector().equals(RET)).findFirst().orElse(null);
        assertTrue("the receipt observer also records the broke-builders sale with zero material cash",
                observedBroke != null && observedBroke.buildings() == broke.buildings() && observedBroke.materialPaid() == 0
                        && observedBroke.runningIncome() < 0);
        assertTrue("builders who cannot pay buy nothing, and pay nothing",
                broke.unitsBought() == 0 && broke.paid() == 0 && broke.units() > 0);
        close("...so the seller is paid nothing for it", city.getSalvageThisMonth(RET), 0, 0);
    }

    /* ============ 16. THE BANK READS A BORROWER FROM ITS LAST QUARTER (0.7.8) ============

       Jerus, 2026-09-23: "the bank reads a borrower's debt level from its last
       quarter's average, like real statements, not one month's stock swing";
       and 2026-09-24, "keep quarterly", restarted after a whole-sector
       restructure. What it has to prove, on a lender alone: with no readings
       it reads the month; the price and the allowance read the average debt
       over the average assets of the last STATEMENT_MONTHS readings; a fourth
       drops the oldest; the readings save and restore by the sector's name;
       the default hazard stays on the month's own leverage; and after the
       backstop the next loan is priced on the restructured books, not on the
       months before it - while a slice, continuous and small, restarts
       nothing.
       ======================================================================= */

    static void theBankReadsTheQuarter() {

        out.println("\n--- (16) the bank reads a borrower from its last quarter ---");

        String IND = Sectors.INDUSTRY;
        BusinessDebtManager q = new BusinessDebtManager();
        q.setPrimeRate(.05);
        q.setAssets(IND, 50_000);
        close("with no statements yet, the bank reads a borrower's month",
                q.getQuarterLeverage(IND), q.getLeverage(IND), 0);
        q.issueLoan(IND, 100_000, 1);
        q.recordStatement(IND, 100_000, 100_000);
        q.recordStatement(IND, 100_000, 125_000);
        q.recordStatement(IND, 100_000, 75_000);
        q.updateRates();
        out.printf("   owing 100,000 against 50,000 this month (%.2fx), against 100,000 over the quarter (%.2fx)%n",
                q.getLeverage(IND), q.getQuarterLeverage(IND));
        close("the price reads the last quarter's statements: their average debt over their average assets",
                q.getRate(IND), .05 + BusinessDebtManager.expectedLossSpread(1.0), 1e-15);
        assertTrue("...not the month's own", q.getRate(IND) < .05 + BusinessDebtManager.expectedLossSpread(2.0));
        close("...and so does the allowance: its staged loss at the quarter's leverage",
                Bank.sectorAllowance(q.quarterPrincipal(IND), q.quarterAssets(IND)),
                Bank.sectorAllowance(100_000, 100_000), 1e-9);
        java.util.Map<String, double[]> saved = q.getStatementsToSave();
        BusinessDebtManager again = new BusinessDebtManager();
        again.restoreStatements(saved);
        close("the quarter is saved and restored by the sector's name",
                again.quarterAssets(IND), q.quarterAssets(IND), 0);
        q.recordStatement(IND, 100_000, 200_000);
        close("a fourth reading drops the oldest: STATEMENT_MONTHS of them",
                q.quarterAssets(IND), (125_000 + 75_000 + 200_000) / 3.0, 1e-9);
        close("...and the count stops there", q.getStatementCount(IND), BusinessDebtManager.STATEMENT_MONTHS, 0);
        double h = BusinessDebtManager.monthlyDefaultShare(q.getLeverage(IND));
        double cut = q.defaultSlice(IND);
        close("the hazard stays on the month's own leverage: firms fail on what they owe against what they have",
                cut, 100_000 * h * BusinessDebtManager.LOAN_LOSS_GIVEN_DEFAULT, 1e-9);
        assertTrue("...and a slice, continuous and small, does not restart the quarter",
                q.getStatementCount(IND) == BusinessDebtManager.STATEMENT_MONTHS);

        /*
         * ...AND A BACKSTOP RESTARTS IT (round 4). The bank re-rates a
         * restructured borrower on its restructured books, as a lender does
         * after a credit event: before this the quarter still read the debt
         * it had just written off, for two months, and priced the sector's
         * next loans as though it were past the default point. Here a sector
         * with a quarter of heavy debt behind it loses everything, is written
         * down whole, gets its plant back and is quoted again.
         */
        BusinessDebtManager r = new BusinessDebtManager();
        r.setPrimeRate(.05);
        r.setAssets(IND, 100_000);
        r.issueLoan(IND, 180_000, 1);
        r.recordStatement(IND, 180_000, 100_000);
        r.recordStatement(IND, 180_000, 100_000);
        r.recordStatement(IND, 180_000, 100_000);
        r.setAssets(IND, -1);
        r.restructureInsolventSectors();
        assertTrue("fixture: the sector with nothing left was written down whole", r.wasRestructuredThisMonth(IND));
        close("after the backstop its quarter restarts: no reading from before it counts",
                r.getStatementCount(IND), 0, 0);
        r.setAssets(IND, 100_000);
        r.updateRates();
        double owedAfter = r.getPrincipal(IND);
        close("...so its next loan's price reads the restructured books, what it owes now over what it owns now",
                r.getRate(IND), .05 + BusinessDebtManager.expectedLossSpread(owedAfter / 100_000)
                        + r.getRecordSurcharge(IND), 1e-15);
        assertTrue("...which is far under what the quarter before the backstop would have charged",
                r.getRate(IND) < .05 + BusinessDebtManager.expectedLossSpread(1.8));
    }

    /* ============ 19. THE BRANCHES, BY THEIR CUSTOMERS (0.7.19) ============

       Jerus: "one branch maintence and operating costs should be less than
       the revenue it makes of fees for that specific branch, that should
       always be true" - and "First branch exempt": the founding branch is the
       city's charter and stays open; every later one opens only while its
       customers' fees cover it and closes when they do not. The rule's two
       halves are asserted on hand-built banks in section 1 (the counters);
       this is the rule in a PLAYED CITY, through the month's own order.

       CAUSED, in three parts, on section 8's working town:
         1. THE CHARTER. The town's one branch, at the Commercial Bank's own
            cost - twenty-nine posts and its repairs - against a town's fees:
            it covers a sliver of its cost every month, and it never closes.
            And (revised, Jerus 2026-09-30, "Exempt first branch") it is
            charged no operating cost, though its template carries one.
         2. BRANCHES PAST WHAT THE FEES COVER. A town of this size has
            nowhere near CUSTOMERS_PER_BRANCH customers, so no planner will
            ever open a second branch in it; the fixture puts four up by
            hand, on a branch with no posts, its repairs, and an operating
            cost struck so that the fees cover two of the five - the charter
            at its repairs, the other at its repairs and that operating cost.
            The next month's rule closes the three at once, BEFORE the month
            pays their staff and running costs; and the month pays the
            operating cost of ONE branch, the second, not the charter's, and
            closes the audit.
         3. DECIDED ON LAST MONTH'S COST, CLOSED THE NEXT MONTH, for two
            years after. REWRITTEN (Jerus, 2026-09-30, "Accept the lag"): it
            asserted that every month a branch past the first stood, its
            fees covered what the branches cost to run that month. The rule
            keeps a branch on last month's cost, and a month's payroll is
            struck after it on the month's wages, so in the schools ensemble
            11 of the 13,646 months its eight seeds stood two or more
            branches fell short (the least 0.958, measured on the second
            revision) and the next month's rule closed the branch. Now:
            while what a branch costs holds still, the fees cover the
            branches the rule keeps; then, six months in, the second
            branch's operating cost rises after the rule has kept two - the
            month's fees fall short of them (the lag, caused) - and the
            next month's rule, reading that cost, closes the one the fees no
            longer cover; and every month that fell short was followed by a
            closure.
       ================================================================= */
    static void theBranchesByTheirCustomers() throws Exception {
        out.println("\n--- (19) the branches, by their customers ---");
        Game town = new Game(GameFiles.scratch("bankcheck-branches"));
        System.setOut(quiet);
        double worstCharterCover = 0, charterOperating = 0, charterTemplateUpkeep = 0;
        int charterMonths = 0, charterStood = 0;
        double auditAfterResidual = Double.NaN, auditAfterRelative = Double.NaN;
        double feesBefore;
        long closedBefore, standingAfter, closedAfter, placed;
        double coverPlaced;
        double operatingAfter, operatingOne;
        int coveredMonths = 0, twoStood = 0, invariantMonths = 0;
        double worstCover = Double.MAX_VALUE;
        final int riseMonth = 6;
        int coveredBeforeRise = 0, twoBeforeRise = 0, shortMonths = 0, shortThenClosed = 0;
        long standingAtRise = 0, standingAfterRise = 0;
        double coverAtRise = Double.NaN;
        try {
            town.run();
            /*
             * EVERY SECTOR FREE TO ORDER (DQ1, 2026-11-16). EP1 held Manufacturing here (2026-11-01: its company's shares
             * fell from 0.184 to 0.005 at month 34, the bank's desk marked them down and the bank went into resolution), and
             * GW1 held Wood Products, Cement & Concrete and Materials (their defaults put the bank in resolution at month
             * 44), for the premise that the bank stands. DQ1 released all four: on 0.9.128 this town's bank stands with
             * nothing held - YoungBankCheck runs this town ten years, its Lime Kiln's default and all, and the bank is
             * never in resolution.
             */
            town.setCashForTest(Founding.WEALTHY_CASH);
            town.getForeignAccounts().pinRate(1.0);
            town.getLandManager().setOwnedSqFt(30_000_000);
            town.buildStack(template(town, "House"), 400, true);
            town.buildStack(template(town, "Convenience Store"), 8, true);
            town.buildStack(template(town, "Small Grocery Store"), 2, true);
            town.buildStack(template(town, "Bakery"), 1, true);
            town.buildStack(template(town, "Paved Road"), 20, true);
            town.buildStack(template(town, "Industrial Bakery"), 2, true);
            town.buildStack(template(town, "Construction Depot"), 4, true);
            town.buildStack(template(town, "Coal Power Plant"), 1, true);
            town.buildStack(template(town, "Water Treatment Plant"), 1, true);
            town.simulateMonths(12);

            // 1. The charter, at the branch's own cost.
            Bank b = town.getBank();
            for (int m = 0; m < 24; m++) {
                town.simulateMonths(1);
                if (town.getBuildingManager().countByName("Commercial Bank") == 1) charterStood++;
                charterMonths++;
                worstCharterCover = Math.max(worstCharterCover, b.feeCover());
                charterOperating = Math.max(charterOperating, b.getOperatingCost());
                charterTemplateUpkeep = template(town, "Commercial Bank").getUpkeep();
            }

            // 2. A branch with no posts, a building a hundredth the size - its
            // repairs, with the builders' wages and tax in them since 0.7.19,
            // came to more than the old two-fifths of the fees on their own -
            // and an operating cost struck so that the fees cover two: the
            // charter at its repairs r, each other at r and the operating cost
            // u, so n cost n(r + u) - u, and (fees + u) / (r + u) = 2.5 when
            // u = (fees - 2.5r) / 1.5. RE-CAUSED (revised 0.7.19, "Exempt
            // first branch"): it was two-fifths of the fees a branch, which
            // with the charter exempt covers three. A month at the small
            // building first, so the repair bill read below is its own.
            BuildingsTemplate branch = template(town, "Commercial Bank");
            for (JobType j : JobType.values()) branch.setJobs(j, 0);
            branch.setUpkeep(0);
            branch.setCashCost(branch.getCashCost() / 100);
            branch.setConstructionMaterials(branch.getConstructionMaterials() / 100);
            town.simulateMonths(1);
            feesBefore = b.getAccountFees();
            double repairsEach = town.getEconomyManager().getBankMaintenanceBill()
                    / Math.max(1, town.getBuildingManager().countByName("Commercial Bank"));
            branch.setUpkeep(Math.max(0, (feesBefore - 2.5 * repairsEach) / 1.5));
            town.simulateMonths(1);                 // a month at the new cost, so the rule has struck it
            closedBefore = town.getBranchesClosed();
            // ...on ground of their own, given as the town's 30,000,000 sq ft was: the town's builders use what it has
            // left as the path goes (TQ1: 43,076 sq ft free here against 624,076, and the four refused for land).
            LandManager land = town.getLandManager();
            land.setOwnedSqFt(land.getOwnedSqFt() + 4 * branch.getLandSqFt());
            town.buildStack(branch, 4, true);
            placed = town.getBuildingManager().countByName("Commercial Bank");
            coverPlaced = b.branchesTheFeesCover();
            town.simulateMonths(1);
            standingAfter = town.getBuildingManager().countByName("Commercial Bank");
            closedAfter = town.getBranchesClosed();
            operatingAfter = b.getOperatingCost();
            operatingOne = branch.getUpkeep();
            MoneyAudit.Result auditAfter = town.getLastMoneyAudit();
            auditAfterResidual = auditAfter.residual;
            auditAfterRelative = auditAfter.relative();

            // 3. Two years after: the cost held still, then risen after the
            // rule has kept the branches (the lag), and the month after.
            long prevStanding = town.getBuildingManager().countByName("Commercial Bank");
            boolean prevShort = false;
            for (int m = 0; m < 24; m++) {
                if (m == riseMonth) {
                    // the second branch's operating cost risen so that the two -
                    // the charter at its repairs, the other at its repairs and
                    // this - cost three fifths more than the fees (revised: the
                    // charter pays none of it). A fifth more until LD1, off last
                    // month's fees: the month then brought fees 22% above them
                    // (cover 1.018, the fees not short of the two at all) in the
                    // city whose wages the refused posts move. The fees this month
                    // are not known when the cost is struck, so the margin is
                    // the cause of "the fees fell short", not the luck of the month.
                    branch.setUpkeep(Math.max(0, 1.6 * b.getAccountFees() - 2 * repairsEach));
                }
                town.simulateMonths(1);
                long standing = town.getBuildingManager().countByName("Commercial Bank");
                if (prevShort && standing < prevStanding) shortThenClosed++;
                prevShort = false;
                if (standing >= 2) {
                    twoStood++;
                    double cover = b.feeCover();
                    if (cover >= 1) coveredMonths++; else { shortMonths++; prevShort = true; }
                    if (m < riseMonth) {
                        twoBeforeRise++;
                        worstCover = Math.min(worstCover, cover);
                        if (cover >= 1) coveredBeforeRise++;
                    }
                    invariantMonths++;
                }
                if (m == riseMonth) { standingAtRise = standing; coverAtRise = standing >= 2 ? b.feeCover() : Double.NaN; }
                if (m == riseMonth + 1) standingAfterRise = standing;
                prevStanding = standing;
            }
        } finally {
            System.setOut(out);
        }
        out.printf("   the charter: %d of %d months standing alone, its fees at most %.4f of its cost%n",
                charterStood, charterMonths, worstCharterCover);
        out.printf("   five branches on fees of $%,.2fk that cover two: %d standing a month later, %d closed; "
                + "the month paid %,.2f of operating cost at %,.2f a branch%n",
                feesBefore, standingAfter, closedAfter - closedBefore, operatingAfter, operatingOne);
        out.printf("   two years after: two or more standing in %d months, covered in %d; before the rise %d of %d, the worst cover %.3f%n",
                twoStood, coveredMonths, coveredBeforeRise, twoBeforeRise, twoBeforeRise > 0 ? worstCover : Double.NaN);
        out.printf("   the cost risen after the rule kept %d: the month's cover %.3f; the month after, %d standing;"
                + " %d short month(s), %d followed by a closure%n",
                standingAtRise, coverAtRise, standingAfterRise, shortMonths, shortThenClosed);

        assertTrue("fixture: the charter's fees covered under a tenth of its cost, every month",
                charterMonths == 24 && worstCharterCover < CHARTER_COVER_UNDER);
        assertTrue("the founding branch never closes on the rule, however far its fees are from its cost", charterStood == 24);
        out.printf("   the charter alone: operating cost charged at most %.4f, its template's upkeep %.1f%n",
                charterOperating, charterTemplateUpkeep);
        assertTrue("fixture: the charter's template carries an operating cost",
                charterTemplateUpkeep > 0);
        assertTrue("...and the charter, standing alone, is charged none of it",
                charterOperating == 0);
        // RE-CAUSED (revised 0.7.19): this read "no branch closed after the
        // month the rule closed three" off the closure count at the end, which
        // held while part 3 closed nothing. Part 3 now closes one on purpose
        // (the lag), so the fixture is read where it is made: five standing,
        // on fees that cover two at the cost the rule will read.
        assertTrue("the fixture placed five branches", placed == 5);
        assertTrue("fixture: five branches stood on fees that cover two", coverPlaced == 2 && feesBefore > 0);
        assertTrue("fixture: the branch's operating cost is what makes the fees cover two, not nothing",
                operatingOne > 0);
        assertTrue("every branch past what the fees cover closed at once, the month after: two stand",
                standingAfter == 2 && closedAfter - closedBefore == 3);
        // REWRITTEN (revised 0.7.19, "Exempt first branch"): "it ran two
        // branches, not five" read the operating cost of two; the charter's is
        // exempt, so it is one's.
        close("...before the month paid them: it ran two branches, not five, and paid the operating cost of"
                        + " one - the second; the charter's is exempt",
                operatingAfter, operatingOne, 1e-9 * Math.max(1, operatingAfter));
        assertTrue("...and that month closes the audit, the operating cost in it",
                Math.abs(auditAfterResidual) <= MoneyAudit.CENT || auditAfterRelative <= 1e-7);
        assertTrue("fixture: two branches stood every month until what a branch costs rose", twoBeforeRise == riseMonth);
        assertTrue("while what a branch costs held still, the fees covered the branches the rule kept",
                coveredBeforeRise == twoBeforeRise);
        assertTrue("fixture: the month the cost rose, the rule had kept two on last month's cost and the month's fees fell short of them",
                standingAtRise == 2 && coverAtRise < 1);
        assertTrue("...and the next month the rule, reading that cost, closed the one the fees no longer cover",
                standingAfterRise == 1);
        assertTrue("fixture: some month had branch fees short of cost", shortMonths > 0);
        assertTrue("every month the fees fell short of the branches standing, the next month's rule closed one",
                shortThenClosed == shortMonths);
    }

    /* ============ 17. THE DESK HELD TO THE BANK'S CAPITAL (0.7.8) ============

       Jerus, 2026-09-24: "Buybacks only from spare capital" and "Trading
       desk held to its capital." On the order book since 0.7.12 round 2: the
       desk's bid is sized by those limits when it posts, and a household
       short of money (Exchange.sellForHousehold()) that offers more than the
       bid takes gets what the bid takes and waits with the rest - the desk is
       not obliged. Each on a bank built by hand a little over its target: its
       own shares, where it buys back exactly what it holds over its target
       and ends at it; and another company's, where it buys what the spare
       carries at the weighted book's own RISK_EQUITY, marked at the price it
       paid, and holds its target. Then a bank under its target, which bids
       for nothing: the household raises nothing from its shares, and the
       leavers' shares rest unfilled and stay abroad with them, as with no
       market at all. Round 3 of 0.7.8 measured why: 68 of the default run's
       101 failures were months of buybacks a median 131% of the equity, and
       28 more (47 of the autopilot's, 124 of the held city's) were the desk's
       re-mark.
       ================================================================= */
    static void theDeskIsHeldToTheBanksCapital() {

        out.println("\n--- (17) the desk bids for the bank's own shares only with what it holds over its target ---");

        int BANK = Equity.BANK;
        int IND = Equity.indexOf(Sectors.INDUSTRY);
        double W = DebtManager.WORLD_BASE_RATE;
        double B = 1_000_000;
        double target = Bank.CAPITAL_RATIO + Bank.CONSERVATION_BUFFER;
        double spare = 50;
        String DESK = Exchange.DESK;

        Bank own = lentOut(target * B + spare, B);
        close("fixture: a bank a little over its target", own.spareCapital(), spare, 1e-6);
        assertTrue("fixture: ...which by its own rule buys its shares back", own.buysBackOwnShares());
        // ON its target to the last bit, under it or over it, a bank buys back and issues none: the two tests are each other's
        // opposite at OWN_ISSUE_DEAD_BAND, so the sign of a residue decides neither (CUR1: the moneys' own reform's twins parted on it).
        for (double residue : new double[] {-1e-12, 1e-12}) {
            Bank at = lentOut(target * B * (1 + residue), B);
            assertTrue(String.format("a bank on its target to the last bit (%+.0e of it) buys its shares back and issues none", residue),
                    at.buysBackOwnShares() && !at.issuesOwnShares());
        }
        Bank under = lentOut(target * B * (1 - 10 * Bank.OWN_ISSUE_DEAD_BAND), B);
        assertTrue("...and one under it by more than OWN_ISSUE_DEAD_BAND issues its shares and buys none back",
                !under.buysBackOwnShares() && under.issuesOwnShares());
        HouseholdBalance town = ExchangeCheck.savers(0, 4.0);
        Equity reg = ExchangeCheck.withRecord(BANK, ExchangeCheck.months(100));
        reg.listIfUnlisted(BANK, own.equity(), town);
        assertTrue("fixture: its shares have a record neither new nor bad",
                reg.getRegime(BANK) != Equity.Regime.NEW && reg.getRegime(BANK) != Equity.Regime.BAD);
        Exchange ex = ExchangeCheck.exchange();
        double[] book = new double[Equity.COMPANIES.length];
        book[BANK] = own.equity();
        ex.startMonth(1);
        ex.takeMonth(reg, town, own, new ExchangeCheck.Firms(), book, W, 0, 1);
        double bid = ex.bestBid(BANK);
        double pace = Exchange.BUYBACK_PACE / 12 * reg.getShares(BANK);
        close("its desk bids half a spread under fair value", bid, ex.fair(BANK) * (1 - Exchange.SPREAD / 2), 1e-12);
        close("...for what its spare capital pays for at the bid, under the pace",
                ex.bookOf(BANK).resting(DESK, OrderBook.Side.BUY), Math.min(pace, spare / bid), 1e-9);
        Household cell = ExchangeCheck.couple(town);
        String cellName = Exchange.CELL + cell.key();
        double offered = cell.shares[BANK] * cell.households();
        double needPer = cell.shares[BANK] * bid / 2;       // half of what it holds
        assertTrue("fixture: the household offers more than the pace, and the pace more than the spare",
                offered / 2 > pace && pace * bid > spare);
        // What it already has resting: its rebalancing ask from the step
        // (round 3 - a cell under its cushion offers HOME_SPEED of the
        // shortfall at the market), which the waterfall's sale comes on top of.
        double restingBefore = ex.bookOf(BANK).resting(cellName, OrderBook.Side.SELL);
        double raised = ex.sellForHousehold(reg, own, town, cell, needPer) * cell.households();
        out.printf("   offered %,.0f of its shares ($%,.0f) with $%,.0f to spare; bought back $%,.4f%n",
                offered / 2, offered / 2 * bid, spare, own.getSharesBoughtBack());
        close("a bank a little over its target, offered more than its spare capital, buys back exactly the spare",
                own.getSharesBoughtBack(), spare, 1e-6);
        close("...and ends at its target", own.spareCapital(), 0, 1e-6);
        assertTrue("...not under it", own.equity() >= own.targetEquity() - 1e-6);
        close("...so the household raised what the desk took, and no more - the rest of its need goes on to credit",
                raised, spare, 1e-6);
        close("...and the rest of what it offered waits on the book: the desk is not obliged",
                ex.bookOf(BANK).resting(cellName, OrderBook.Side.SELL) - restingBefore, offered / 2 - spare / bid, 1e-6);
        double again = ex.sellForHousehold(reg, own, town, cell, needPer);
        close("a second offer the same month, at its target, finds no bid", again, 0, 1e-9);

        out.println("\n--- (17) ...and other companies' shares only on the capital it has to spare, at the desk's weight ---");

        double deskSpare = 1_000;
        Bank desk = lentOut(target * B + deskSpare, B);
        HouseholdBalance holders = ExchangeCheck.savers(0, 4.0);
        Equity reg2 = ExchangeCheck.equity();
        reg2.listIfUnlisted(IND, 100_000, holders);
        Exchange ex2 = ExchangeCheck.exchange();
        double[] book2 = new double[Equity.COMPANIES.length];
        book2[IND] = 100_000;                                 // $1 a share on the books
        ex2.startMonth(1);
        ex2.takeMonth(reg2, holders, desk, new ExchangeCheck.Firms(), book2, W, 0, 1);
        double bid2 = ex2.bestBid(IND);
        double carries = deskSpare / (desk.capitalTarget() * Bank.RISK_EQUITY * bid2);
        close("its desk bids for what its spare capital carries at RISK_EQUITY, marked at the price it pays",
                ex2.bookOf(IND).resting(DESK, OrderBook.Side.BUY), carries, 1e-6);
        Household holder = ExchangeCheck.couple(holders);
        double offer = holder.shares[IND] * holder.households();
        assertTrue("fixture: the household offers more than that", offer > carries);
        double weightedBefore = desk.getWeightedBook();
        double restingBefore2 = ex2.bookOf(IND).resting(Exchange.CELL + holder.key(), OrderBook.Side.SELL);
        double raised2 = ex2.sellForHousehold(reg2, desk, holders, holder, holder.shares[IND] * bid2) * holder.households();
        out.printf("   offered %,.0f shares; its $%,.0f of spare capital carries %,.0f; it bought %,.2f%n",
                offer, deskSpare, carries, reg2.getDealerShares(IND));
        close("a bank a little over its target buys only what its spare capital carries at the weight",
                reg2.getDealerShares(IND), carries, 1e-6);
        desk.markSecurities(ex2.markToMarket(reg2));          // what the close does, at the last trade
        close("...the weight the weighted book already gives the desk, RISK_EQUITY, at the price it paid",
                desk.getWeightedBook() - weightedBefore, carries * bid2 * Bank.RISK_EQUITY, 1e-6);
        close("...and marked, it holds its target", desk.spareCapital(), 0, 1e-6);
        assertTrue("...its ratio at or over the target", desk.capitalRatio() >= desk.capitalTarget() - 1e-12);
        close("...the household raised what the desk paid", raised2, carries * bid2, 1e-6);
        close("...and the rest of its offer waits on the book",
                ex2.bookOf(IND).resting(Exchange.CELL + holder.key(), OrderBook.Side.SELL) - restingBefore2, offer - carries, 1e-6);
        double heldBefore = reg2.getDealerShares(IND);
        ex2.startMonth(2);
        ex2.takeMonth(reg2, holders, desk, new ExchangeCheck.Firms(), book2, W, 0, 2);
        close("its selling is unchanged: at its target it still asks for what it holds",
                ex2.bookOf(IND).resting(DESK, OrderBook.Side.SELL), heldBefore, 1e-9);
        assertTrue("...and bids for no more than rounding", ex2.bookOf(IND).resting(DESK, OrderBook.Side.BUY) < 1e-6);

        Bank short_ = lentOut(target * B - 1_000, B);
        HouseholdBalance holders3 = ExchangeCheck.savers(0, 4.0);
        Equity reg3 = ExchangeCheck.equity();
        reg3.listIfUnlisted(IND, 100_000, holders3);
        Exchange ex3 = ExchangeCheck.exchange();
        ex3.startMonth(1);
        ex3.takeMonth(reg3, holders3, short_, new ExchangeCheck.Firms(), book2, W, 0, 1);
        assertTrue("fixture: a bank under its target, its desk still posting", ex3.isOpen() && short_.spareCapital() < 0);
        close("...bids for nothing", ex3.bookOf(IND).resting(DESK, OrderBook.Side.BUY), 0, 0);
        Household holder3 = ExchangeCheck.couple(holders3);
        double raised3 = ex3.sellForHousehold(reg3, short_, holders3, holder3, holder3.shares[IND] * ex3.fair(IND) / 2);
        close("a bank under its target buys none: the household raises nothing from its shares", raised3, 0, 0);
        close("...and the desk holds none", reg3.getDealerShares(IND), 0, 0);

        HouseholdBalance leaving = ExchangeCheck.savers(20.0, 4.0);
        Equity reg4 = ExchangeCheck.equity();
        reg4.listIfUnlisted(IND, 10_000, leaving);
        double[][] fewer = new double[FamilyStructure.values().length][PayTier.values().length];
        fewer[FamilyStructure.COUPLE.ordinal()][PayTier.UNSKILLED.ordinal()] = 80;
        double[] income = new double[HouseholdBalance.ROWS];
        income[PayTier.UNSKILLED.ordinal()] = 80 * 4.0;
        double[] none = new double[HouseholdBalance.ROWS];
        leaving.advanceMonth((s, t) -> fewer[s.ordinal()][t.ordinal()], income, 0, none, none, .25, .05, 1);
        reg4.followEmigrants(leaving);
        double abroad = reg4.getForeignShares(IND);
        assertTrue("fixture: twenty households leave with their shares", abroad > 0);
        Exchange ex4 = ExchangeCheck.exchange();
        double[] book4 = new double[Equity.COMPANIES.length];
        book4[IND] = 10_000;
        Bank short4 = lentOut(target * B - 1_000, B);
        ex4.startMonth(1);
        ex4.takeMonth(reg4, leaving, short4, new ExchangeCheck.Firms(), book4, W, 0, 1);
        assertTrue("fixture: the desk was posting", ex4.isOpen());
        close("the leavers' shares a bank under its target will not bid for stay abroad with them, as with no market",
                reg4.getForeignShares(IND), abroad, 0);
        assertTrue("...resting on the book, unpaid", ex4.bookOf(IND).resting(Exchange.EMIGRANTS, OrderBook.Side.SELL) == abroad
                && ex4.getEmigrantsPaid() == 0);
    }

    /* ============ 13. WHAT THE BANK TAB READS (0.7.9) ============

       The Bank tab's figures are model getters now (Bank, WHAT THE BANK TAB
       READS), and three of them carry arithmetic the screen used to do for
       itself - two of the three wrongly. Each is caused here: the ladder's
       four parts are its prime, at every dial; the weight table foots to the
       weighted book, term and desk included; and the equity's movement
       leaves nothing unexplained, every month of a played city from its
       founding month, with a treasury buyback and the city's capital (its
       preferred since 0.7.14, a gift before) between two presses in it. And
       the figures nothing kept before: the interest by who paid it, last
       month's statement and the year's, a branch's reach in today's money
       after a reform, the bank's state in a sentence, and the rescue's guard
       - on the treasury's cash until 0.7.14, and since then on the bank
       alone (Game.canResolveBank()), what the treasury lacks advanced.
       ================================================================= */
    static void whatTheBankTabReads() throws Exception {

        out.println("\n--- (13) the ladder's four parts are its prime, at every dial ---");

        Bank priced = lentOut(50_000, 400_000);
        priced.payRunning(300, 100);
        priced.closeMonth();
        double worstParts = 0, worstRungs = 0;
        for (double dial : new double[] {0, .01, .03, .06, .10, .15}) {
            Bank.Ladder l = priced.ladder(dial);
            worstParts = Math.max(worstParts, Math.abs(l.parts() - l.prime()));
            worstParts = Math.max(worstParts, Math.abs(l.prime() - priced.prime(dial)));
            worstRungs = Math.max(worstRungs, Math.abs(l.household() - priced.cardRate(dial))
                    + Math.abs(l.carry() - priced.carryRate(dial))
                    + Math.abs(l.transfer() - priced.fundsTransferPrice(dial, Bank.PRIME_TERM_MONTHS))
                    + Math.abs(l.window() - (dial + CentralBank.WINDOW_PENALTY)));
        }
        Bank.Ladder at3 = priced.ladder(.03);
        out.printf("   at a 3%% dial: %.2f%% + %.2f + %.2f + %.2f = prime %.2f%%%n", at3.transfer() * 100,
                at3.running() * 100, at3.loss() * 100, at3.capital() * 100, at3.prime() * 100);
        close("the funds-transfer price, running costs, expected loss and capital charge add up to prime, at six dials",
                worstParts, 0, 1e-12);
        close("...and every other rung is the bank's own rate for it", worstRungs, 0, 1e-12);
        assertTrue("fixture: at 3% every part is priced",
                at3.running() > 0 && at3.loss() > 0 && at3.capital() > 0);
        close("...and past the owners' return the capital part is nothing", priced.ladder(.15).capital(), 0, 0);
        close("the step from the policy rate is the window's penalty on its share and the term premium",
                at3.transferOverPolicy(), CentralBank.WINDOW_PENALTY * priced.windowShare()
                        + DebtManager.termPremium(Bank.PRIME_TERM_MONTHS), 1e-12);
        close("...and the step to prime is the three costs over it",
                at3.primeOverTransfer(), at3.running() + at3.loss() + at3.capital(), 1e-12);

        out.println("\n--- (13) the weight table foots to the weighted book, term and desk included ---");

        Bank weighed = new Bank();
        weighed.injectCapital(100_000);
        weighed.refresh(2, 5_000_000, 0, 300_000, 200_000, 50_000);
        weighed.setWeightedBook(300_000 * Bank.RISK_BUSINESS * .7, 200_000 * Bank.RISK_CITY * .5,
                50_000 * Bank.RISK_HOUSEHOLD);
        weighed.setCarryBook(40_000);
        weighed.markSecurities(25_000);
        double footed = 0, desk = 0, businessTerm = 0;
        boolean rowsRight = true;
        for (Bank.WeightRow row : weighed.weightTable()) {
            footed += row.weighted();
            rowsRight &= Math.abs(row.face() * row.term() * row.risk() - row.weighted()) < 1e-6;
            if (row.book() == Bank.Book.DESK) desk = row.weighted();
            if (row.book() == Bank.Book.BUSINESSES) businessTerm = row.term();
        }
        double oldTable = 300_000 * Bank.RISK_BUSINESS + 200_000 * Bank.RISK_CITY
                + 50_000 * Bank.RISK_HOUSEHOLD + 40_000 * Bank.RISK_CARRY;
        out.printf("   the table foots to $%,.0fk; face times risk, the old table, read $%,.0fk%n",
                footed, oldTable);
        close("the weight table's weighed column foots to the weighted book capacity reads",
                footed, weighed.getWeightedBook(), 1e-9);
        close("fixture: the desk's shares are on it, at RISK_EQUITY", desk, 25_000 * Bank.RISK_EQUITY, 1e-9);
        close("...a book halfway through its loans' terms shows the share its term counts for",
                businessTerm, .7, 1e-12);
        assertTrue("...and every row is its face, term and risk weight multiplied", rowsRight);
        assertTrue("...where face times risk, with no term and no desk, did not foot",
                Math.abs(oldTable - weighed.getWeightedBook()) > 1);

        /*
         * REWRITTEN FOR 0.7.19: there is no branch reach to reform. Old: three
         * branches reach three times DEPOSITS_PER_BRANCH, a hundredth of it
         * after a hundred-for-one reform, and reached and beyond reach add up
         * to the savings. New: three branches gather ALL the city's savings,
         * a reform makes that a hundredth, and the owners' capital for a
         * branch is today's money too.
         */
        out.println("\n--- (13) what it gathers is in today's money after a reform ---");

        Bank reformed = new Bank();
        reformed.refresh(3, 1_000_000, 0, 0, 0, 0);
        close("three branches gather all the city has banked, whatever their number", reformed.depositsGathered(),
                1_000_000, 1e-9);
        reformed.redenominate(.01);
        close("...and after a hundred-for-one reform, a hundredth of it", reformed.depositsGathered(),
                1_000_000 * .01, 1e-9);
        close("...which is the city's own savings with it, all of them", reformed.depositsGathered(),
                reformed.localDeposits(), 1e-9);
        close("...and their owners' capital for a branch", reformed.getPaidInPerBranch(),
                Bank.PAID_IN_PER_BRANCH * .01, 1e-12);

        out.println("\n--- (13) the bank's state in a sentence, with the figure that decides it ---");

        Bank none = new Bank();
        assertTrue("with no branch: there is no bank", none.status().startsWith("There is no bank"));
        Bank sound = lentOut(100_000, 400_000);
        Bank thin = lentOut(40_000, 400_000);
        Bank under = lentOut(20_000, 400_000);
        Bank broke = lentOut(20_000, 400_000);
        broke.refresh(1, 100 * 400_000 + 1_000_000, 0, 370_000, 0, 0);    // a 30,000 loss on 20,000 of capital
        for (Bank b : new Bank[] { sound, thin, under, broke, none }) out.println("   " + b.status());
        assertTrue("fixture: the four banks are healthy, rebuilding, under the minimum and failed",
                (sound.payoutStance() == Bank.Payout.PAYING || sound.payoutStance() == Bank.Payout.RETURNING)
                && thin.payoutStance() == Bank.Payout.REBUILDING
                && under.payoutStance() == Bank.Payout.UNDER_MINIMUM
                && broke.payoutStance() == Bank.Payout.FAILED);
        assertTrue("a bank at or over its target is healthy and lending freely, at its ratio and its target",
                sound.status().startsWith("Healthy")
                && sound.status().contains(String.format("%.1f%%", sound.capitalRatio() * 100))
                && sound.status().contains(String.format("%.1f%%", sound.capitalTarget() * 100)));
        assertTrue("...one under its target is rebuilding, at the growth its rule allows",
                thin.status().startsWith("Rebuilding")
                && thin.status().contains(String.format("%.2f%%", thin.lendingGrowthLimit() * 100)));
        assertTrue("...one under the minimum reports restricted lending and its ratio",
                under.status().startsWith("Under the minimum")
                && under.status().contains("suspends new home mortgages and project loans")
                && under.status().contains(String.format("%.1f%%", under.capitalRatio() * 100)));
        assertTrue("...below the risk minimum even insured home loans stop, but insured rental mortgages remain eligible",
                !under.leverageBinds() && under.homeLendingRoom(true) == 0
                && under.status().contains("Insured rental mortgages remain eligible."));
        assertTrue("...while rebuilding the group limit excludes insured rental mortgages under the risk rule",
                !thin.leverageBinds() && thin.homeLendingRoom(true) > 0
                && thin.status().contains("per business sector or household group")
                && thin.status().contains("The limit excludes insured rental mortgages."));
        Bank split = lentOut(5, 100);
        split.setWeightedBook(30 * Bank.RISK_BUSINESS, 0, 0);
        split.setMortgageBook(70, 70 * Bank.RISK_INSURED_MORTGAGE);
        split.rules().set(BankRules.Dial.CAPITAL_MINIMUM, .12);
        assertTrue("risk minimum binds but the leverage target still leaves the bank rebuilding",
                !split.leverageBinds() && split.equity() >= split.capitalTarget() * split.getWeightedBook()
                && split.equity() < split.leverageTarget() * split.exposure() && split.payoutStance() == Bank.Payout.REBUILDING
                && Double.isInfinite(split.lendingGrowthLimit()) && split.settledProjectHeadroom() == 0);
        String splitWords = split.status();
        assertTrue("an uncapped group limit is distinct from the bank's other capital target",
                splitWords.contains("No monthly loan growth limit") && splitWords.contains("below its other capital target")
                && !splitWords.contains("Infinity") && !splitWords.contains("NaN"));
        Bank returning = lentOut(Bank.PAID_IN_PER_BRANCH + 1, 2 * Bank.PAID_IN_PER_BRANCH);
        assertTrue("the return threshold includes the initial capital for all branches",
                returning.payoutStance() == Bank.Payout.RETURNING && returning.topEquity() == Bank.PAID_IN_PER_BRANCH
                && returning.status().contains("both upper capital requirements and the initial capital for all branches")
                && returning.status().contains(String.format("%.1f%%", returning.bindingTop() * 100)));
        assertTrue("...and a failed one says what it must hold again",
                broke.status().startsWith("Failed")
                && broke.status().contains(String.format("%.1f%%",
                        Bank.CAPITAL_RATIO * Bank.RESOLUTION_EXIT_BUFFER * 100)));

        out.println("\n--- (13) on a played city: the interest by who paid it, last month, the year, and the equity's movement ---");

        // Each payer on its own line, caused one at a time: the played city
        // below may go years with no family owing anything.
        Bank paid = lentOut(50_000, 400_000);
        paid.takeInterest(1_000, 2_000);
        paid.takeFromHouseholds(500, 300);
        paid.takeDiscount(40);
        close("the city's coupons, the businesses', the families' and the discount each on its own line",
                Math.abs(paid.getInterestFromCity() - 1_000) + Math.abs(paid.getInterestFromBusinesses() - 2_000)
                        + Math.abs(paid.getInterestFromHouseholds() - 300) + Math.abs(paid.getDiscountAccreted() - 40),
                0, 1e-12);
        close("...and together they are its interest", paid.interestIncome(), 3_340, 1e-12);

        Path root = TempDirs.create("bankcheck-tab");
        Game city = new Game(new GameFiles(root.resolve("data"), root.resolve("no-legacy")));
        Bank bank = city.getBank();
        double worstResidual = 0, worstBetween = 0, worstByWho = 0, worstLast = 0, worstYear = 0, worstFoot = 0;
        double largestMovement = 0;   // the size of the figures the movements were made of (0.7.54)
        boolean movementAddsUp = true;   // the page's alert never shows on a played bank (BI2)
        int foundingMonths = 0, foundingMonth = -1, familyMonths = 0, cityMonths = 0, businessMonths = 0;
        int lastChecked = 0, yearChecked = 0, played = TAB_PLAYED;
        double buybackGain = 0, rescued = 0;
        // FS9: what the tab city's events set, and what the month each caused reads (a premise set by hand and read
        // in its month, not a count of the months a played city happened to give).
        BusinessDebtManager tabLender = city.getEconomyManager().getBusinessDebtManager();
        String RET = Sectors.RETAIL;
        int retailAt = java.util.Arrays.asList(Sectors.KEYS).indexOf(RET);
        BusinessLoan handLoan = null;
        double lentFace = 0, lentOwedBefore = 0, lentOwedAfter = 0, booksBefore = 0, lentOnBooks = 0;
        double capitalPut = 0, excessAtPayout = 0, dividendPaid = 0;
        double boughtBackByHand = 0, boughtBackInMonth = 0;
        double lossClaim = 0, lossKept = 0, lossWrittenOff = 0;
        double offeredAtFounding = 0;
        int standingAtOpening = -1;
        java.util.List<Double> nets = new java.util.ArrayList<>(), fees = new java.util.ArrayList<>();
        Debt bond = null;
        // ...and the Balance sheet page (0.7.13): the sheet as this loop read it
        // at the end of each month, the founding's first - a year ago is one of them.
        java.util.List<double[]> sheets = new java.util.ArrayList<>();
        double worstSheet = 0, worstYearAgoSheet = 0, worstYearAgoMatch = 0, worstBySector = 0;
        int yearAgoMonths = 0, lentMonths = 0;
        // ...and its equity in two parts (round 2): what each is off its equity
        // every month, and what its causes, read at the end of each month
        // played - after whatever was done between the presses - add up to.
        double worstSplit = 0, paidInCauses = 0, retainedCauses = 0, paidInStart = 0, retainedStart = 0;
        boolean splitAll = true;
        System.setOut(quiet);
        try {
            city.run();
            standingAtOpening = (int) city.getBuildingManager().countByName("Commercial Bank");
            // THE TREASURY THIS FIXTURE WAS WRITTEN AGAINST (0.7.10): its build list
            // is bought out of cash, and a city founds on D$100M since 0.7.10, not the
            // D$2.5B it assumed - so it is given that, the Wealthy preset's, explicitly.
            city.setCashForTest(Founding.WEALTHY_CASH);
            city.getLandManager().setOwnedSqFt(30_000_000);
            city.buildStack(template(city, "House"), 400, true);
            city.buildStack(template(city, "Convenience Store"), 8, true);
            city.buildStack(template(city, "Small Grocery Store"), 2, true);
            city.buildStack(template(city, "Bakery"), 1, true);
            city.buildStack(template(city, "Paved Road"), 20, true);
            city.buildStack(template(city, "Industrial Bakery"), 2, true);
            city.buildStack(template(city, "Construction Depot"), 4, true);
            city.buildStack(template(city, "Coal Power Plant"), 1, true);
            city.buildStack(template(city, "Water Treatment Plant"), 1, true);
            city.getEconomyManager().setSectorCash(Sectors.INDUSTRY, -20_000 * PriceLevel.FACTOR);
            // WN3: the wood sector builds nothing here, as in the first city of this harness (see its hold, above). On the world's band
            // it raises a pellet mill and a panel mill ($92M borrowed by month 13, $111M by 61), defaults in months 66 to 73 (write-offs
            // $13M, $16M, $11M, $8M a month against a bank of $49M equity) and the bank is under water: the rescue's guard below is
            // about a bank that stands, and this city's bank must be one when it is read.
            city.getBusinessInvestment().holdSector(Sectors.WOOD_PRODUCTS);
            // From the first month: a city opens with its founding branch
            // standing (Game.foundingBank()), so the month it is capitalised
            // and takes the standing book over is the first played.
            sheets.add(sheetOf(bank));
            paidInStart = bank.paidInCapital();
            retainedStart = bank.retainedEarnings();
            worstSplit = Math.abs(bank.equitySplitResidual());

            for (int m = 0; m < played; m++) {
                // FS9: a claim written by hand on retail before the month - the first a loan it can carry (TAB_LEND_MONTH), the
                // second one past the default point, which its firms default on in the month (TAB_LOSS_MONTH) - and, after the
                // month's close and before it is read, the bank's cash it was paid out of and retail's till it went into, so
                // that the claim moves no equity the month's movement does not name.
                double claim = 0;
                if (m == TAB_LEND_MONTH) {
                    lentOwedBefore = tabLender.getPrincipal(RET);
                    booksBefore = bank.getLoansToSector(retailAt);
                    claim = lentFace = TAB_LEND_SHARE * Math.max(0,
                            BusinessDebtManager.MAX_LOAN_TO_ASSETS * tabLender.getAssets(RET) - lentOwedBefore);
                } else if (m == TAB_LOSS_MONTH) {
                    claim = lossClaim = Math.max(0, PAST_THE_LINE_LEVERAGE * tabLender.getAssets(RET) - tabLender.getPrincipal(RET));
                }
                if (claim > 0) {
                    BusinessLoan written = tabLender.issueLoan(RET, claim, city.getMonth());
                    if (m == TAB_LEND_MONTH) handLoan = written;
                }
                if (m == TAB_LEND_MONTH) lentOwedAfter = tabLender.getPrincipal(RET);
                city.simulateMonths(1);
                if (claim > 0) {
                    bank.setCash(bank.getCash() - claim);
                    city.getEconomyManager().setSectorCash(RET, city.getEconomyManager().getSectorCash(RET) + claim);
                }
                /*
                 * A HOLDER SELLS THE BANK ITS OWN SHARES (EM1). The bank bids for them
                 * over its target at half a spread under fair value, which is their
                 * earnings capitalised at the return they are asked to make - and a holder
                 * is paid that for a share only when it can do better elsewhere, which the
                 * played city rarely gives it: a bank earning five times its book is not
                 * sold at its bid, by the world that holds every share of it or by anybody.
                 * So the world sells a quarter of what it holds into the bid between the
                 * presses, where the treasury's buyback and the rescue are done, and the
                 * month's movement is read with it.
                 */
                Exchange market = city.getExchange();
                if (market.bookOf(Equity.BANK).resting(Exchange.DESK, OrderBook.Side.BUY) > 0) {
                    market.tradeForCheck(Equity.BANK, Exchange.WORLD, OrderBook.Side.SELL,
                            market.bestBidOf(Equity.BANK, Exchange.DESK), city.getEquity().getForeignShares(Equity.BANK) / 4);
                }

                Bank.EquityMovement moved = bank.equityMovement();
                worstResidual = Math.max(worstResidual, Math.abs(moved.residual()));
                largestMovement = Math.max(largestMovement, moved.scale());
                movementAddsUp &= moved.addsUp();
                // The founding's own: the month the city's first branch took the standing book over, and the capital its
                // owners were offered for it.
                if (Math.abs(moved.founding()) > 1e-9) {
                    foundingMonths++;
                    foundingMonth = m;
                    offeredAtFounding = moved.fromShareholders();
                }
                // The month after the owners' capital was put in: what the payout's rule read, and what it paid.
                if (m == TAB_CAPITAL_MONTH + 1) {
                    excessAtPayout = bank.getPayoutExcess();
                    dividendPaid = moved.dividends();
                }
                // The month retail's firms default on the claim past the line: what the bank kept, what it wrote off.
                if (m == TAB_LEND_MONTH) lentOnBooks = bank.getLoansToSector(retailAt);
                if (m == TAB_LOSS_MONTH) {
                    lossKept = moved.kept();
                    lossWrittenOff = bank.getWriteOffs();
                }
                worstSplit = Math.max(worstSplit, Math.abs(bank.equitySplitResidual()));

                double byWho = bank.getInterestFromBusinesses() + bank.getInterestFromHouseholds()
                        + bank.getInterestFromCity() + bank.getDiscountAccreted()
                        + bank.getCarryInterest() + bank.getPlacementIncome()
                        // ...and the coupons on the businesses' bonds it holds (0.7.12)
                        + bank.getInterestFromBonds();
                worstByWho = Math.max(worstByWho, Math.abs(byWho - bank.interestIncome()));
                if (bank.getInterestFromHouseholds() > 0) familyMonths++;
                if (bank.getInterestFromCity() + bank.getDiscountAccreted() > 0) cityMonths++;
                if (bank.getInterestFromBusinesses() > 0) businessMonths++;

                // Last month on file is what the month before read, whole.
                if (m > 0) {
                    worstLast = Math.max(worstLast, Math.abs(bank.lastMonth(Bank.Line.NET) - nets.get(m - 1))
                            + Math.abs(bank.lastMonth(Bank.Line.FEES) - fees.get(m - 1)));
                    lastChecked++;
                }
                nets.add(bank.getNetIncome());
                fees.add(bank.feeIncome());
                // ...and the year is the last twelve read, this one among them.
                if (m >= Bank.YEAR_MONTHS - 1) {
                    double year = 0;
                    for (int k = m - Bank.YEAR_MONTHS + 1; k <= m; k++) year += nets.get(k);
                    worstYear = Math.max(worstYear, Math.abs(bank.overYear(Bank.Line.NET) - year));
                    yearChecked++;
                }

                double footing = 0;
                for (Bank.WeightRow row : bank.weightTable()) footing += row.weighted();
                worstFoot = Math.max(worstFoot, Math.abs(footing - bank.getWeightedBook()));

                // The city borrows; the bank buys the paper at the next settle.
                if (m == TAB_BOND_MONTH) {
                    city.setCashForTest(city.getCash() + 20_000 * PriceLevel.FACTOR);
                    city.handleLongBondLogic(5_000 * PriceLevel.FACTOR, LongTermBond.MATURITIES[0], 100 * PriceLevel.FACTOR);
                    bond = city.getDebtManager().getDebt().get(city.getDebtManager().getDebt().size() - 1);
                }
                // ...and buys it back between two presses, which is in no income statement.
                if (m == TAB_TREASURY_BUYBACK_MONTH && bond != null && bond.bankPrincipal() > 0) {
                    city.setCashForTest(city.getCash() + 2 * bond.getOustandingPrincipal());
                    city.repurchaseDebt(bond);
                    buybackGain = bank.getTreasuryBuybackGain();
                    worstBetween = Math.max(worstBetween, Math.abs(bank.equityMovement().residual()));
                }
                // ...and the city puts capital into a bank that stands, between two
                // presses - its preferred since 0.7.14, the gift before it gone:
                // the treasury buys it, a purchase, and the bank issues it.
                // FS9: ...and the owners put capital in, one top of its band's equity of it, so the next month the rule's
                // dividend falls due on what it holds over the top (the month is read above, at TAB_CAPITAL_MONTH + 1)...
                if (m == TAB_CAPITAL_MONTH) {
                    capitalPut = bank.topEquity();
                    bank.injectCapital(capitalPut, 0);
                    worstBetween = Math.max(worstBetween, Math.abs(bank.equityMovement().residual()));
                }
                // ...and its desk buys shares back out of what it holds over its target, half of it, as it would between
                // two presses, and the month's buyback is what the movement reads after it.
                if (m == TAB_BUYBACK_MONTH) {
                    double boughtBefore = bank.equityMovement().boughtBack();
                    boughtBackByHand = TAB_BUYBACK_SHARE * Math.max(0, bank.spareCapital());
                    bank.buyBackOwnShares(boughtBackByHand);
                    boughtBackInMonth = bank.equityMovement().boughtBack() - boughtBefore;
                    worstBetween = Math.max(worstBetween, Math.abs(bank.equityMovement().residual()));
                }
                if (m == TAB_RESCUE_MONTH) {
                    rescued = city.treasuryPays(TreasuryLine.BANK_CAPITAL, 500);
                    bank.issuePreferred(rescued, city.getExchange().price(Equity.BANK), 0, city.getEquity().getShares(Equity.BANK));
                    worstBetween = Math.max(worstBetween, Math.abs(bank.equityMovement().residual()));
                }
                // Its equity's two parts after the presses' decisions too, and
                // the month's causes as they stand once nothing more will move them.
                worstSplit = Math.max(worstSplit, Math.abs(bank.equitySplitResidual()));
                splitAll &= bank.knowsEquitySplit();
                Bank.EquityMovement ended = bank.equityMovement();
                paidInCauses += ended.fromShareholders() + ended.fromCity() + ended.issued() - ended.boughtBack()
                        - ended.warrantsBoughtBack() - bank.getOwnersWipedThisMonth();
                retainedCauses += ended.kept() - ended.dividends() + ended.founding() + ended.absorbed()
                        - ended.preferredDividends() + bank.getOwnersWipedThisMonth()
                        + bank.getPreferredCancelledThisMonth()
                        + ended.treasuryBuyback() - ended.allowanceOpened() + ended.discountRestruck();

                // The Balance sheet page (0.7.13), read after the month and
                // whatever was done between the presses: its lines foot, the
                // businesses' by sector add to their line, and a year ago is
                // the sheet this loop read twelve months back.
                worstSheet = Math.max(worstSheet, Math.abs(bank.sheetResidual()));
                double bySector = 0, interim = 0;
                for (int s = 0; s < Sectors.KEYS.length; s++) {
                    bySector += bank.getLoansToSector(s);
                    interim += bank.getInterimToSector(s);
                }
                worstBySector = Math.max(worstBySector, Math.abs(bySector - bank.sheet(Bank.Sheet.BUSINESS_LOANS))
                        + Math.abs(interim - bank.sheet(Bank.Sheet.INTERIM)));
                // ...and the bank's books carried the claim in each month of its term, from the month after it was written.
                if (handLoan != null && m > TAB_LEND_MONTH && m < TAB_LEND_MONTH + BusinessDebtManager.LOAN_TERM_MONTHS
                        && bank.getLoansToSector(retailAt) + 1e-6 >= handLoan.getOutstandingPrincipal()
                        && handLoan.getOutstandingPrincipal() > 0) lentMonths++;
                if (bank.knowsYearAgo()) {
                    yearAgoMonths++;
                    worstYearAgoSheet = Math.max(worstYearAgoSheet, Math.abs(bank.yearAgoResidual()));
                    double[] then = sheets.get(m - Bank.YEAR_MONTHS + 1);
                    for (Bank.Sheet line : Bank.Sheet.values()) {
                        worstYearAgoMatch = Math.max(worstYearAgoMatch,
                                Math.abs(bank.yearAgo(line) - then[line.ordinal()]));
                    }
                }
                sheets.add(sheetOf(bank));
            }
        } finally {
            System.setOut(out);
        }
        out.printf("   %d months: the founding's own in month %d with %d branch standing before it and $%,.2fk offered for it;"
                + " a treasury buyback moved its equity by $%,.2fk and a rescue by $%,.2fk between two presses%n", played,
                foundingMonth, standingAtOpening, offeredAtFounding, buybackGain, rescued);
        out.printf("   set by hand: $%,.2fk lent to retail in month %d (it owed $%,.2fk -> $%,.2fk; the bank's books $%,.2fk -> $%,.2fk);"
                + " $%,.2fk of capital in month %d, a dividend of $%,.2fk in the next on $%,.2fk over the top;"
                + " $%,.2fk of its shares bought back in month %d; a claim of $%,.2fk past the default point in month %d,"
                + " the month kept $%,.2fk after $%,.2fk written off%n", lentFace, TAB_LEND_MONTH, lentOwedBefore, lentOwedAfter,
                booksBefore, lentOnBooks, capitalPut, TAB_CAPITAL_MONTH, dividendPaid, excessAtPayout, boughtBackInMonth,
                TAB_BUYBACK_MONTH, lossClaim, TAB_LOSS_MONTH, lossKept, lossWrittenOff);
        out.printf("   interest from the families in %d months, the city in %d, the businesses in %d%n",
                familyMonths, cityMonths, businessMonths);
        assertTrue("fixture: the city's first branch is the founding's own: one stood before the first month, and its settlement is that month's",
                standingAtOpening == 1 && foundingMonths == 1 && foundingMonth == 0);
        assertTrue("fixture: the bank paid its owners in the month after its owners put one top of its band in by hand (TAB_CAPITAL_MONTH),"
                + " at least a twelfth of what it then held over the top",
                capitalPut > 0 && excessAtPayout > 0 && dividendPaid >= excessAtPayout / Bank.EXCESS_PAYOUT_MONTHS - 1e-9);
        assertTrue("fixture: retail was lent by hand in month " + TAB_LEND_MONTH + ": the lender owes it what it did and the bank's books carry it",
                lentFace > 0 && Math.abs(lentOwedAfter - lentOwedBefore - lentFace) < 1e-9
                        && lentOnBooks >= lentFace * (1 - 1.0 / BusinessDebtManager.LOAN_TERM_MONTHS));
        assertTrue("fixture: its firms defaulted in the month of a claim past the default point (TAB_LOSS_MONTH), and the bank lost money in it",
                lossClaim > 0 && lossKept < 0 && lossWrittenOff > 0);
        assertTrue("fixture: the treasury bought paper back from it, at a gain or a loss", Math.abs(buybackGain) > 1e-9);
        assertTrue("fixture: the city put capital into it", rescued > 0);
        close("its equity's movement left nothing unexplained, every month", worstResidual, 0,
                MoneyAudit.tolerance(1e-6, largestMovement));
        close("...nor between two presses, after a buyback and after a rescue", worstBetween, 0,
                MoneyAudit.tolerance(1e-6, largestMovement));
        assertTrue("...and the page's \"Something moved its equity without telling it\" never shows on the played bank (BI2)", movementAddsUp);
        assertTrue("fixture: the city and the businesses paid it interest", cityMonths > 0 && businessMonths > 0);
        close("its interest by who paid it is the whole of its interest, every month", worstByWho, 0, 1e-6);
        assertTrue("fixture: last month and the year were read in most months",
                lastChecked == played - 1 && yearChecked == played - Bank.YEAR_MONTHS + 1);
        close("last month's column is what that month read, whole", worstLast, 0, 1e-9);
        close("...and the last twelve months add up to the last twelve read", worstYear, 0, 1e-6);
        close("the played bank's weight table foots every month", worstFoot, 0, 1e-6);

        out.println("\n--- (13) the Balance sheet page: it foots this month and a year ago, and a year ago survives a save ---");
        out.printf("   %d months with a year ago on file; the bank's books carried its claim on retail in %d of the %d months it ran (written in month %d)%n",
                yearAgoMonths, lentMonths, BusinessDebtManager.LOAN_TERM_MONTHS - 1, TAB_LEND_MONTH);
        assertTrue("fixture: a year ago was on file in most of the months played", yearAgoMonths == played - Bank.YEAR_MONTHS + 1);
        assertTrue("fixture: the sheet a year ago, at the end, is one with the city's preferred on it: the year after the rescue was played",
                bank.yearAgo(Bank.Sheet.PREFERRED) > 0);
        assertTrue("fixture: the bank's books carried the loan set by hand in every month from the one after it, for its term",
                lentMonths == BusinessDebtManager.LOAN_TERM_MONTHS - 1);
        double assetLines = 0, liabilityLines = 0;
        for (Bank.Sheet line : Bank.SHEET_ASSETS) assetLines += bank.sheet(line);
        for (Bank.Sheet line : Bank.SHEET_LIABILITIES) liabilityLines += bank.sheet(line);
        close("its asset lines are what totalAssets() sums", assetLines, bank.totalAssets(), 1e-6);
        close("...its liability lines what totalLiabilities() sums", liabilityLines, bank.totalLiabilities(), 1e-6);
        close("so its lines foot, assets less liabilities less equity, every month", worstSheet, 0, 1e-6);
        close("...and a year ago, every month one was on file", worstYearAgoSheet, 0, 1e-6);
        close("a year ago is the sheet as it stood twelve months before, line for line", worstYearAgoMatch, 0, 1e-9);
        close("the businesses' loans by sector add to their line, and the interim financing to its",
                worstBySector, 0, 1e-6);
        Game sheetBack, sheetOld;
        GameFiles tabFiles = city.getGameFiles();
        System.setOut(quiet);
        try {
            city.saveGame(10, "the bank's tab");
            sheetBack = new Game(tabFiles);
            sheetBack.loadGameSave(10);
            // ...and the same save as one from before 0.7.13, the year of sheets taken out.
            com.google.gson.JsonObject json = com.google.gson.JsonParser.parseString(
                    Files.readString(tabFiles.saveFile(10))).getAsJsonObject();
            json.remove("bankSheetYear");
            // ...and its equity's two parts (round 2), which no save before 0.7.13 kept either.
            json.remove("bankPaidInOpening");
            json.remove("bankRetainedOpening");
            Files.writeString(tabFiles.saveFile(10), new com.google.gson.Gson().toJson(json));
            sheetOld = new Game(tabFiles);
            sheetOld.loadGameSave(10);
        } finally {
            System.setOut(out);
        }
        assertTrue("the year of sheets survives a save, whole",
                java.util.Arrays.equals(sheetBack.getBank().sheetYearToSave(), bank.sheetYearToSave()));
        assertTrue("...so the reloaded page has a year ago", sheetBack.getBank().knowsYearAgo());
        close("...the same equity a year ago", sheetBack.getBank().yearAgo(Bank.Sheet.EQUITY),
                bank.yearAgo(Bank.Sheet.EQUITY), 1e-9);
        close("...and the same loans to the businesses a year ago",
                sheetBack.getBank().yearAgo(Bank.Sheet.BUSINESS_LOANS), bank.yearAgo(Bank.Sheet.BUSINESS_LOANS), 1e-9);
        assertTrue("a save from before 0.7.13 has no year ago - the page reads it as \"\u2014\"",
                !sheetOld.getBank().knowsYearAgo() && sheetOld.getBank().yearAgo(Bank.Sheet.EQUITY) == 0);

        out.println("\n--- (13) its equity in parts: paid in, retained and the city's preferred add up to it, to the cent, every month ---");
        out.printf("   paid in $%,.2fk -> $%,.2fk, retained $%,.2fk -> $%,.2fk; the offering at the founding $%,.2fk, its own shares"
                + " bought back by hand $%,.2fk, a dividend of $%,.2fk, a loss of $%,.2fk%n", paidInStart, bank.paidInCapital(),
                retainedStart, bank.retainedEarnings(), offeredAtFounding, boughtBackInMonth, dividendPaid, lossKept);
        assertTrue("fixture: a branch opened, its capital sold as shares", offeredAtFounding > 0 && foundingMonths == 1);
        assertTrue("fixture: its desk bought its own shares back in month " + TAB_BUYBACK_MONTH + ", by hand, with half of what it held over its target",
                boughtBackByHand > 0 && boughtBackInMonth >= boughtBackByHand - 1e-9);
        assertTrue("fixture: it paid a dividend, the month after its owners put capital in by hand", dividendPaid > 0);
        assertTrue("fixture: it lost money in a month, the one its firms defaulted on a claim by hand", lossKept < 0);
        assertTrue("a bank founded in this build keeps the split, every month", splitAll);
        close("paid in, retained and the preferred add up to its equity, to the cent, every month and between two presses",
                worstSplit, 0, 1e-5);
        close("paid in moved by what its owners and the city put in: offerings, new shares, a resolution, less buybacks",
                bank.paidInCapital() - paidInStart, paidInCauses, 1e-6);
        close("...and retained by everything else: what it kept, less dividends, and the rest of the causes",
                bank.retainedEarnings() - retainedStart, retainedCauses, 1e-6);
        assertTrue("both survive a save", sheetBack.getBank().knowsEquitySplit()
                && Math.abs(sheetBack.getBank().paidInCapital() - bank.paidInCapital()) < 1e-6
                && Math.abs(sheetBack.getBank().retainedEarnings() - bank.retainedEarnings()) < 1e-6);
        close("...and still add up to the reloaded bank's equity", sheetBack.getBank().equitySplitResidual(), 0, 1e-5);
        close("...and the page's lines read them - with the city's preferred, equity's third part since 0.7.14",
                sheetBack.getBank().sheet(Bank.Sheet.PAID_IN) + sheetBack.getBank().sheet(Bank.Sheet.RETAINED)
                        + sheetBack.getBank().sheet(Bank.Sheet.PREFERRED), sheetBack.getBank().sheet(Bank.Sheet.EQUITY), 1e-5);
        assertTrue("a save from before them keeps neither: the page shows its equity whole, the parts \"\u2014\"",
                !sheetOld.getBank().knowsEquitySplit() && sheetOld.getBank().paidInCapital() == 0
                        && sheetOld.getBank().retainedEarnings() == 0 && sheetOld.getBank().equitySplitResidual() == 0);
        close("...its equity the same total", sheetOld.getBank().equity(), sheetBack.getBank().equity(), 1e-6);
        System.setOut(quiet);
        try {
            sheetOld.simulateMonths(1);
        } finally {
            System.setOut(out);
        }
        assertTrue("...and a month played does not invent them", !sheetOld.getBank().knowsEquitySplit());

        /*
         * THE MARGIN WAS READ AGAINST THE LOAN BOOK ALONE (GitHub issue #5, BK1):
         * Jerus's San Francisco city read an interest margin of 9,972.71%,
         * because net interest holds what the bank earns on its reserves at the
         * central bank (Line.FROM_RESERVES) and the divisor was getBook() - the
         * loans, the paper and the bonds - while the reserves were 700 times
         * the book. It is read against the bank's earning assets now. The
         * fixture is the played city above, which ends borrowing and holding no
         * reserves, given capital far over its book through the model's own path
         * (injectCapital), so the case is caused and not found: six months
         * before it, two to let it sit in the reserves, then the rest of a
         * year, so that the year's window holds months with no reserves and
         * months with a great many.
         */
        out.println("\n--- (13) the interest margin is on what earns it interest: its loans, its paper and bonds, and its reserves ---");
        {
            java.util.List<Double> eaClosed = new java.util.ArrayList<>();
            assertTrue("fixture: the played bank has lent", bank.getBook() > 0);
            playRecordingEarningAssets(city, 6, eaClosed);
            // The capital comes between two presses, so the month that closed is filed
            // at the next startMonth() with it in: its figure is read after it.
            bank.injectCapital(0, 200 * Math.max(bank.getBook(), 1));
            eaClosed.set(eaClosed.size() - 1, bank.earningAssets());
            playRecordingEarningAssets(city, 2, eaClosed);

            // BF1: growth after the injection can enlarge the book. Cause
            // the same reserves/book premise on that book, through capital,
            // and file the between-presses addition just as above.
            if (bank.sheet(Bank.Sheet.RESERVES) < 100 * bank.getBook()) {
                bank.injectCapital(0, 200 * bank.getBook() - bank.sheet(Bank.Sheet.RESERVES));
                eaClosed.set(eaClosed.size() - 1, bank.earningAssets());
                // The injection enters cash; only a press lodges it in reserves.
                playRecordingEarningAssets(city, 1, eaClosed);
            }

            // The issue's case: reserves that dwarf the book.
            double eaReserves = bank.sheet(Bank.Sheet.RESERVES), eaBook = bank.getBook();
            assertTrue("fixture: its reserves are at least a hundred times its book, and it still lends",
                    eaBook > 0 && eaReserves >= 100 * eaBook);
            Bank.Sheet[] earningLines = { Bank.Sheet.RESERVES, Bank.Sheet.BUSINESS_LOANS, Bank.Sheet.INTERIM,
                    Bank.Sheet.MORTGAGES, Bank.Sheet.FAMILIES, Bank.Sheet.CARRY, Bank.Sheet.CITY_PAPER,
                    Bank.Sheet.BONDS };
            double eaLines = 0;
            for (Bank.Sheet line : earningLines) eaLines += bank.sheet(line);
            close("its earning assets are the eight sheet lines that earn it interest: its reserves, loans, interim financing,"
                    + " mortgages, families, carry, paper and bonds", bank.earningAssets(), eaLines,
                    1e-9 * Math.max(1, Math.abs(eaLines)));
            double eaFromTotal = bank.sheet(Bank.Sheet.ASSETS) - bank.sheet(Bank.Sheet.DESK) - bank.sheet(Bank.Sheet.ALLOWANCE);
            close("...which are its assets less the desk's shares, which earn no interest, and the allowance, which is negative",
                    bank.earningAssets(), eaFromTotal, 1e-9 * Math.max(1, Math.abs(eaFromTotal)));
            double eaMonthly = bank.thisMonth(Bank.Line.NET_INTEREST) * 12 / bank.earningAssets();
            close("the month's margin is its net interest, a year of it, over its earning assets",
                    bank.netInterestMargin(), eaMonthly, 1e-9 * Math.max(1, Math.abs(eaMonthly)));
            double eaReserveRate = bank.thisMonth(Bank.Line.FROM_RESERVES) * 12 / eaReserves;
            double eaBookRate = (bank.thisMonth(Bank.Line.INTEREST) - bank.thisMonth(Bank.Line.FROM_RESERVES)) * 12 / eaBook;
            double eaBound = Math.max(eaReserveRate, eaBookRate);
            double eaMargin = bank.netInterestMargin(), eaOld = bank.thisMonth(Bank.Line.NET_INTEREST) * 12 / eaBook;
            out.printf("   reserves %,.0fx the book; the margin %.2f%%, the best rate an asset earned %.2f%%, the old reading %.2f%%%n",
                    eaReserves / eaBook, eaMargin * 100, eaBound * 100, eaOld * 100);
            assertTrue("a margin on what earns it interest cannot pass the best rate any of it earned that month", eaMargin <= eaBound);
            assertTrue("...where the old reading, over the book alone, passed it - the absurd figure the issue saw", eaOld > eaBound);

            // The year: six more months, so the statements are a year deep and the
            // window of twelve has some of the months before the capital in it.
            playRecordingEarningAssets(city, 6, eaClosed);
            int eaMonths = bank.monthsInYear();
            double eaMean = 0, eaPrior = 0;
            for (int k = eaClosed.size() - eaMonths; k < eaClosed.size(); k++) eaMean += eaClosed.get(k);
            eaMean /= eaMonths;
            for (int k = eaClosed.size() - eaMonths; k < 5; k++) eaPrior = Math.max(eaPrior, eaClosed.get(k));
            assertTrue("fixture: a whole year is on file, more months were played than that, and its window holds months before the capital",
                    eaMonths == Bank.YEAR_MONTHS && eaClosed.size() >= Bank.YEAR_MONTHS + 2 && eaPrior > 0
                            && eaPrior * 10 < eaMean);
            close("the earning assets averaged over the year are the mean of those read at the close of each of its months",
                    bank.averageEarningAssetsOverYear(), eaMean, 1e-9 * Math.max(1, Math.abs(eaMean)));
            double eaYear = bank.averageOverYear(Bank.Line.NET_INTEREST) * 12 / eaMean;
            close("...and the year's margin is its average net interest, a year of it, over them",
                    bank.netInterestMarginOverYear(), eaYear, 1e-9 * Math.max(1, Math.abs(eaYear)));
        }

        /*
         * THE GUARD CHANGED WITH JERUS'S RULE (0.7.14): a resolution is a
         * promise the central bank advances what the treasury lacks of
         * ("Central bank advances it"), so a treasury holding half of it
         * resolves the bank - it asserted "...a treasury holding half of what
         * it needs cannot rescue it" and "...one holding all of it can" while
         * the rescue was a gift paid out of cash. FundCheck proves the rest.
         */
        out.println("\n--- (13) the rescue's guard is the model's ---");
        assertTrue("fixture: the bank stands and needs nothing", !bank.isInsolvent() && bank.recapitalisationNeeded() == 0);
        assertTrue("a bank that needs nothing is not offered a rescue", !city.canResolveBank());
        bank.setCash(bank.getCash() - bank.equity() - 1_000);          // a thousand under water
        double needed = bank.recapitalisationNeeded();
        city.setCashForTest(needed / 2);
        assertTrue("fixture: the bank is under water", bank.isInsolvent() && needed > 0);
        assertTrue("...a treasury holding half of what it needs resolves it all the same", city.canResolveBank());
        close("...paying the hole and the capital to reopen, the whole of what it is asked", city.resolveBank(), needed, 1e-6);
        close("...half of it from its cash and the rest for the central bank to advance",
                city.getLastResolution().advanced(), needed / 2, 1e-6);
        assertTrue("...and doing it stands the bank back up", !bank.isInsolvent());
    }

    /* ============ 7-11. THE BANK AS A BUSINESS WITH ITS CAPITAL (0.7.8) ============

       What 0.7.8 gave the bank to do with its capital, each caused on a bank
       built by hand: it sets aside for the loans that will not come back and
       draws a write-off against that first (7); it chooses the capital it
       holds from the worst year it has seen (8); under that it keeps its
       profit and lends slower, not not at all (9); inside its band it pays a
       share, over it the excess (10); and while it stands there is always
       something it will lend (11). Section (12), the reload, is on the
       played city in section 8.
       ================================================================= */

    /** A bank with one branch, this much capital and this much lent - equity is the capital, its cash what it lent past it. */
    static Bank lentOut(double capital, double book) {
        Bank b = new Bank();
        b.injectCapital(capital);
        b.lend(book);
        b.refresh(1, 100 * book + 1_000_000, 0, book, 0, 0);
        b.startMonth();
        return b;
    }

    /** The sectors' positions as the bank's provide() reads them: one sector, owing this against these assets. */
    static java.util.Map<String, double[]> owing(String sector, double principal, double assets) {
        java.util.Map<String, double[]> m = new java.util.LinkedHashMap<>();
        m.put(sector, new double[]{ principal, assets });
        return m;
    }

    static void theBankAsABusinessWithItsCapital() {

        out.println("\n--- (7) a loan is met by its year's allowance, a weakening borrower by its lifetime loss, a write-off by the allowance first ---");

        String IND = Sectors.INDUSTRY;
        Bank provider = new Bank();
        provider.injectCapital(100_000);
        provider.refresh(1, 1_000_000, 0, 0, 0, 0);
        double provided = 0, writtenOff = 0, worstMove = 0;

        // Month 1: a sound sector borrows 40,000 against 100,000 of assets.
        provider.startMonth();
        provider.lend(40_000);
        provider.refresh(1, 1_000_000, 0, 40_000, 0, 0);
        provider.provide(owing(IND, 40_000, 100_000), 0, 0);
        close("a new loan to a sound borrower is met by its year's expected loss, BASE_LOSS_RATE of it",
                provider.getSectorAllowance(IND), 40_000 * Bank.BASE_LOSS_RATE, 1e-9);
        assertTrue("...a stage-1 book", provider.getStage(IND) == 1);
        close("...and that is the month's provision", provider.provisions(), 40_000 * Bank.BASE_LOSS_RATE, 1e-9);
        worstMove = Math.max(worstMove, Math.abs(provider.equity() - provider.getOpeningEquity() - provider.getNetIncome()));
        provided += provider.provisions(); writtenOff += provider.getWriteOffs();
        provider.closeMonth();

        // Month 2: its assets fall to 30,000 - leverage 1.33, past the watch line.
        // Since 0.7.8 stage 2 is the lifetime expected loss off the curve the
        // month's slices are written off by: a loan's term of defaults at
        // this leverage, at a loan's loss given default (see BankCheck (14)).
        double stage1 = 40_000 * Bank.BASE_LOSS_RATE;
        provider.startMonth();
        provider.provide(owing(IND, 40_000, 30_000), 0, 0);
        double lev = 40_000 / 30_000.0;
        // ...staged firm by firm since round 2: most of its firms are past
        // the line at 1.33, and the lifetime is on them (BankCheck (14)).
        double lifetime = staged(40_000, lev);
        out.printf("   weakened to %.2f times its assets: allowance %,.1f against a year's %,.1f%n",
                lev, provider.getSectorAllowance(IND), stage1);
        assertTrue("a borrower past SECTOR_WATCH_LEVERAGE moves to stage 2", provider.getStage(IND) == 2);
        close("...and its allowance rises toward its lifetime loss: a loan's term of defaults on the share of its firms past the line",
                provider.getSectorAllowance(IND), lifetime, 1e-9);
        assertTrue("...which is more than a year's loss", provider.getSectorAllowance(IND) > stage1);
        close("...and the rise is the month's provision, before anything is written off",
                provider.provisions(), lifetime - stage1, 1e-9);
        worstMove = Math.max(worstMove, Math.abs(provider.equity() - provider.getOpeningEquity() - provider.getNetIncome()));
        provided += provider.provisions(); writtenOff += provider.getWriteOffs();
        provider.closeMonth();

        // Month 3: it stays at 1.33 and its firms past the default point go -
        // the month's slice, written off through the lender the game uses.
        // (Until 0.7.8 its assets fell to 25,000, past the line, and the whole
        // sector was written down to RESTRUCTURE_TARGET of them.)
        provider.startMonth();
        double setAside = provider.getSectorAllowance(IND);
        BusinessDebtManager sliced = new BusinessDebtManager();
        sliced.issueLoan(IND, 40_000, 1);
        sliced.setAssets(IND, 30_000);
        double loss = sliced.restructureInsolventSectors();
        assertTrue("fixture: the month's slice is written off, and the sector is not restructured",
                loss > 0 && !sliced.wasRestructuredThisMonth(IND));
        provider.writeOffSector(IND, sliced.getWrittenOffThisMonth(IND));
        double left = sliced.getPrincipal(IND);
        provider.refresh(1, 1_000_000, 0, left, 0, 0);
        provider.provide(owing(IND, left, 30_000), 0, 0);
        out.printf("   a slice of %,.1f written off with %,.1f set aside: provision %,.1f%n", loss, setAside, provider.provisions());
        close("a write-off is drawn against the allowance its book held first",
                provider.getAllowanceUsed(), Math.min(loss, setAside), 1e-9);
        close("...and only what that did not cover reaches the month", provider.getWriteOffsBeyondAllowance(),
                Math.max(0, loss - setAside), 1e-9);
        close("...so the provision is the allowance's move plus the write-off",
                provider.provisions(), provider.getAllowance() - setAside + loss, 1e-9);
        assertTrue("...and the month's hit to equity is less than the write-off, because most was taken already",
                provider.provisions() < loss);
        double levAfter = left / 30_000;
        assertTrue("...and a borrower still past the watch line stays in stage 2, its staged loss struck on what it owes now",
                provider.getStage(IND) == 2 && levAfter > Bank.SECTOR_WATCH_LEVERAGE
                        && Math.abs(provider.getSectorAllowance(IND) - staged(left, levAfter)) < 1e-9);
        worstMove = Math.max(worstMove, Math.abs(provider.equity() - provider.getOpeningEquity() - provider.getNetIncome()));
        provided += provider.provisions(); writtenOff += provider.getWriteOffs();
        provider.closeMonth();

        // Month 4: what is left is repaid, and its allowance released.
        provider.startMonth();
        provider.takeRepayment(left);
        provider.refresh(1, 1_000_000, 0, 0, 0, 0);
        provider.provide(owing(IND, 0, 25_000), 0, 0);
        assertTrue("a repaid book holds nothing, and its allowance comes back as a release", provider.provisions() < 0
                && provider.getAllowance() == 0);
        worstMove = Math.max(worstMove, Math.abs(provider.equity() - provider.getOpeningEquity() - provider.getNetIncome()));
        provided += provider.provisions(); writtenOff += provider.getWriteOffs();
        provider.closeMonth();
        close("over the episode the provisions add up to the write-offs, to the cent", provided, writtenOff, 1e-9);
        close("...and every month its equity moved by its net income and nothing else", worstMove, 0, 1e-9);

        // HC1: allowance follows the late book, not a cell-wide income ceiling.
        close("a performing card book holds a year's sound loss", Bank.cardAllowance(1000, 0), 1000 * Bank.BASE_LOSS_RATE, 1e-12);
        double lateLoss = 1 / (1 + Bank.CARD_CURE * Bank.CARD_CHARGE_OFF_MONTHS);
        close("half the book late holds its competing cure/charge-off loss", Bank.cardAllowance(1000, 500),
                500 * Bank.BASE_LOSS_RATE + 500 * lateLoss, 1e-9);
        close("all the book late holds its competing cure/charge-off loss", Bank.cardAllowance(1000, 1000), 1000 * lateLoss, 1e-9);
        double[][] poor = new double[FamilyStructure.values().length][PayTier.values().length];
        poor[FamilyStructure.COUPLE.ordinal()][0] = 500;
        java.util.function.ToDoubleBiFunction<FamilyStructure, PayTier> poorCensus =
                (s, t) -> poor[s.ordinal()][t.ordinal()];
        double[] lean = new double[HouseholdBalance.ROWS], eat = new double[HouseholdBalance.ROWS];
        double[] noBills = new double[HouseholdBalance.ROWS];
        lean[0] = 500 * 1.2;
        eat[0] = 1_000 * .25;
        HouseholdBalance borrowing = new HouseholdBalance();
        double firstWatched = -1;
        for (int m = 0; m < 60 && firstWatched < 0; m++) {
            borrowing.advanceMonth(poorCensus, lean, 1.0, noBills, eat, .25, .05, 1);
            if (borrowing.debtInTrouble() > 0) firstWatched = m;
        }
        double byCell = 0;
        for (Household c : borrowing.cells()) byCell += c.lossAllowance();
        out.printf("   a poor row went past the watch line in month %.0f: owes %,.1f, %,.1f of it in trouble, allowance %,.1f%n",
                firstWatched, borrowing.totalDebt(), borrowing.debtInTrouble(), borrowing.lossAllowance());
        assertTrue("fixture: a family borrowing to eat does pass the watch line", firstWatched >= 0);
        assertTrue("...and its book then holds more than a year's loss",
                borrowing.lossAllowance() > borrowing.totalDebt() * Bank.BASE_LOSS_RATE);
        close("...which is the rule cell by cell", borrowing.lossAllowance(), byCell, 1e-9);

        out.println("\n--- (8) a bank that has lived through a bad year chooses more capital than a young one ---");

        Bank young = new Bank(), scarred = new Bank(), ruined = new Bank(), small = new Bank();
        // the sums are today's figures, priced at the founding's level (EP1), as Bank.PAID_IN_PER_BRANCH is
        double book = 1_000_000 * PriceLevel.FACTOR;
        for (Bank b : new Bank[] { young, scarred, ruined }) {
            b.injectCapital(200_000 * PriceLevel.FACTOR);
            b.lend(book);
        }
        small.injectCapital(200_000 * PriceLevel.FACTOR);
        small.lend(50_000 * PriceLevel.FACTOR);
        for (int m = 1; m <= 24; m++) {
            for (Bank b : new Bank[] { young, scarred, ruined, small }) {
                b.startMonth();
                double lent = b == small ? 50_000 * PriceLevel.FACTOR : book;
                // One month of the second year writes a sector down: 1% of the
                // book in the young bank's year, 6% in the scarred one's, 90%
                // in the ruined one's, and 40% of the small bank's small book.
                double off = m != 18 ? 0 : b == young ? .01 * lent : b == scarred ? .06 * lent
                        : b == ruined ? .90 * lent : .40 * lent;
                if (off > 0) b.writeOffSector(IND, off);
                b.refresh(1, 10_000_000 * PriceLevel.FACTOR, 0, lent, 0, 0);
                b.provide(owing(IND, lent, lent * 4), 0, 0);
                b.closeMonth();
            }
        }
        out.printf("   worst year: young %.2f%%, scarred %.2f%%, ruined %.2f%%, small %.2f%%;"
                + " targets %.2f%% / %.2f%% / %.2f%% / %.2f%%%n",
                young.getWorstLossRate() * 100, scarred.getWorstLossRate() * 100, ruined.getWorstLossRate() * 100,
                small.getWorstLossRate() * 100, young.capitalTarget() * 100, scarred.capitalTarget() * 100,
                ruined.capitalTarget() * 100, small.capitalTarget() * 100);
        close("a bank whose worst year was under the conservation buffer targets the minimum and the buffer",
                young.capitalTarget(), Bank.CAPITAL_RATIO + Bank.CONSERVATION_BUFFER, 1e-12);
        assertTrue("fixture: the scarred bank's worst year was past the conservation buffer",
                scarred.getWorstLossRate() > Bank.CONSERVATION_BUFFER);
        close("...one that has lived through a worse year holds a buffer that would take it and leave the minimum",
                scarred.capitalTarget(), Bank.CAPITAL_RATIO + scarred.getWorstLossRate(), 1e-12);
        assertTrue("...which is more than the young one holds", scarred.capitalTarget() > young.capitalTarget());
        close("...its worst year is its year's provisions over its weighted book",
                scarred.getWorstLossRate(), .06 + Bank.BASE_LOSS_RATE * 0, .002);
        close("...and never more than the whole Basel stack, MAX_BUFFER, however bad the year",
                ruined.capitalTarget(), Bank.CAPITAL_RATIO + Bank.MAX_BUFFER, 1e-12);
        double capacityOfOne = Bank.PAID_IN_PER_BRANCH / Bank.CAPITAL_RATIO;
        close("...and a loss on a book smaller than its founding capital carries is read over that capacity",
                small.getWorstLossRate(), .40 * 50_000 * PriceLevel.FACTOR / capacityOfOne, .002);
        boolean floor = true;
        for (Bank b : new Bank[] { young, scarred, ruined, small, new Bank() }) {
            if (b.capitalTarget() < Bank.CAPITAL_RATIO + Bank.CONSERVATION_BUFFER - 1e-15) floor = false;
        }
        assertTrue("no bank ever targets less than the minimum and the conservation buffer", floor);
        close("...and it prices a loan's capital at the target it chose",
                scarred.capitalCharge(.03, Bank.PRIME_TERM_MONTHS, Bank.RISK_BUSINESS),
                Bank.RISK_BUSINESS * scarred.capitalTarget()
                        * (Bank.requiredReturn() - scarred.fundsTransferPrice(.03, Bank.PRIME_TERM_MONTHS)), 1e-15);

        out.println("\n--- (9) under its target it keeps its profit and lends slower, and under its minimum only to keep borrowers going ---");

        double B = 1_000_000;
        double target = Bank.CAPITAL_RATIO + Bank.CONSERVATION_BUFFER;
        Bank rebuilding = lentOut((Bank.CAPITAL_RATIO + target) / 2 * B, B);
        close("fixture: halfway between its minimum and its target", rebuilding.capitalRatio(),
                (Bank.CAPITAL_RATIO + target) / 2, 1e-12);
        assertTrue("it keeps every dollar of a profit", rebuilding.dividendDue(10_000) == 0);
        assertTrue("...and says so", rebuilding.payoutStance() == Bank.Payout.REBUILDING);
        close("...and a borrower's debt may grow RATIONED_GROWTH a month halfway there",
                rebuilding.lendingGrowthLimit(), Bank.RATIONED_GROWTH, 1e-12);
        double lastGrowth = -1;
        boolean rises = true, finite = true;
        for (int i = 0; i < 100; i++) {
            double ratio = Bank.CAPITAL_RATIO + (target - Bank.CAPITAL_RATIO) * i / 100.0;
            double g = lentOut(ratio * B, B).lendingGrowthLimit();
            double x = i / 100.0;
            if (Math.abs(g - Bank.RATIONED_GROWTH * x / (1 - x)) > 1e-9) finite = false;
            if (g < lastGrowth) rises = false;
            lastGrowth = g;
        }
        assertTrue("the limit is RATIONED_GROWTH x x/(1-x) from the minimum to the target", finite);
        assertTrue("...rising smoothly, never falling, as the ratio rises", rises);
        close("...from nothing at the minimum", lentOut(Bank.CAPITAL_RATIO * B, B).lendingGrowthLimit(), 0, 1e-12);
        assertTrue("...to no limit at all at the target",
                Double.isInfinite(lentOut(target * B + 1, B).lendingGrowthLimit()));

        // The desks that lend read it: a sector's debt grows at most that much this month.
        BusinessDebtManager desk = new BusinessDebtManager();
        desk.setPrimeRate(.05);
        desk.setAssets(IND, 1_000_000);
        desk.issueLoan(IND, 100_000, 1);
        desk.updateRates();
        double g = rebuilding.lendingGrowthLimit();
        desk.setCapitalRule(g, rebuilding.lendsOnlyToKeepBorrowersGoing());
        close("a sector owing 100,000 may borrow that share of it more this month", desk.capitalRoom(IND), g * 100_000, 1e-9);
        assertTrue("...a project inside it is funded", desk.canFundProject(IND, g * 100_000 * .9));
        assertTrue("...and one past it is not", !desk.canFundProject(IND, g * 100_000 * 1.1));
        assertTrue("...and the investor can say it was the bank's capital", desk.wasRefusedForCapital(IND));
        double lentShort = desk.coverShortfall(IND, -50_000, 0, 2);
        // Since 0.7.12 round 5 (Jerus: "Credit lines stay open") a short
        // month is a working-capital line, which the rule does not reach: it
        // rations growth, and the line is held to the ceiling alone.
        close("...and its short month is lent whole, its fee on top: a working-capital line the rule does not ration",
                lentShort, 50_000 / (1 - Bank.LOAN_FEE), 1e-6);

        Bank underMinimum = lentOut(.05 * B, B);
        assertTrue("under its minimum it lends only to keep its borrowers going",
                underMinimum.lendsOnlyToKeepBorrowersGoing() && underMinimum.lendingGrowthLimit() == 0);
        BusinessDebtManager held = new BusinessDebtManager();
        held.setPrimeRate(.05);
        held.setAssets(IND, 1_000_000);
        held.issueLoan(IND, 100_000, 1);
        held.updateRates();
        held.setCapitalRule(underMinimum.lendingGrowthLimit(), underMinimum.lendsOnlyToKeepBorrowersGoing());
        assertTrue("...no project, however small", !held.canFundProject(IND, 1));
        // ...and under the minimum too (round 5): the line is honoured while the bank stands.
        close("...but a borrower short of cash is still lent its short month: the line is honoured under the minimum too",
                held.coverShortfall(IND, -50_000, 0, 2), 50_000 / (1 - Bank.LOAN_FEE), 1e-9);
        // ...and a loan that falls due is refinanced: the book does not grow.
        BusinessDebtManager maturing = new BusinessDebtManager();
        maturing.setPrimeRate(.05);
        maturing.setAssets(IND, 1_000_000);
        maturing.issueLoan(IND, 100_000, 1);
        maturing.updateRates();
        maturing.setCapitalRule(0, true);
        for (int m = 0; m < BusinessDebtManager.LOAN_TERM_MONTHS; m++) maturing.processMonth();
        double due = maturing.takeMaturedPrincipal(IND);
        assertTrue("fixture: its loan fell due", due > 0 && maturing.getPrincipal(IND) == 0);
        close("...and what fell due may be lent again under the minimum", maturing.capitalRoom(IND), due, 1e-9);
        // ...and the month's defaults still run: a borrower far past the line
        // loses its defaulted firms' slice (0.7.8), and one with nothing left
        // is still restructured whole.
        held.setAssets(IND, 10_000);
        assertTrue("...and a borrower past the line still has its defaulted firms written off",
                held.restructureInsolventSectors() > 0 && held.getDefaultedThisMonth(IND) > 0);
        held.setAssets(IND, -1);
        assertTrue("...and one with nothing left is still restructured whole",
                held.restructureInsolventSectors() > 0 && held.wasRestructuredThisMonth(IND));

        // The families: a poor row borrowing to eat, free, rationed and held.
        HouseholdBalance free = new HouseholdBalance(), rationed = new HouseholdBalance(), kept = new HouseholdBalance();
        for (HouseholdBalance hb : new HouseholdBalance[] { free, rationed, kept }) {
            for (int m = 0; m < 12; m++) hb.advanceMonth(poorCensus, lean, 1.0, noBills, eat, .25, .05, 1);
        }
        double owedBefore = rationed.totalDebt();
        rationed.setCapitalRule(.005, false);
        kept.setCapitalRule(0, true);
        free.setCapitalRule(Double.POSITIVE_INFINITY, false);
        for (HouseholdBalance hb : new HouseholdBalance[] { free, rationed, kept }) {
            hb.advanceMonth(poorCensus, lean, 1.0, noBills, eat, .25, .05, 1);
        }
        out.printf("   a poor row's month: free it drew %,.2f, rationed at 0.5%% %,.2f, held %,.2f (its interest %,.2f)%n",
                free.totalBorrowed(), rationed.totalBorrowed(), kept.totalBorrowed(), kept.totalInterest());
        assertTrue("fixture: free, it borrows more than its interest", free.totalBorrowed() > free.totalInterest() * 1.5);
        assertTrue("a family's debt may grow the month's share and its interest, and no more",
                rationed.totalBorrowed() * (1 + Bank.LOAN_FEE)
                        - (rationed.totalRepaid() - rationed.getSeizedAtBankruptcy())
                        <= owedBefore * .005 + rationed.totalInterest() + 1e-6
                        && rationed.totalBorrowed() < free.totalBorrowed());
        assertTrue("...and under the minimum net advances, including fees, are no more than its interest",
                kept.totalBorrowed() * (1 + Bank.LOAN_FEE)
                        - (kept.totalRepaid() - kept.getSeizedAtBankruptcy())
                        <= kept.totalInterest() + 1e-9 && kept.totalBorrowed() > 0);
        for (HouseholdBalance hb : new HouseholdBalance[]{rationed, kept}) {
            close("the restricted book's movement is lending plus fees, less repayment and the net loss",
                    hb.totalDebt() - owedBefore,
                    hb.totalBorrowed() * (1 + Bank.LOAN_FEE) - hb.totalRepaid() - hb.getWrittenOff(), 1e-9);
        }

        out.println("\n--- (10) inside its band it pays a share of its profit, over the top it returns the excess ---");

        double top = Bank.CAPITAL_RATIO + Bank.CONSERVATION_BUFFER + Bank.MANAGEMENT_CUSHION;
        Bank inBand = lentOut((target + top) / 2 * B, B);
        assertTrue("fixture: inside its band, with no reserves at all", inBand.payoutStance() == Bank.Payout.PAYING
                && inBand.getCash() < 0);
        close("inside its band it pays PAYOUT_IN_BAND of its profit after tax", inBand.dividendDue(1_000),
                Bank.PAYOUT_IN_BAND * 1_000, 1e-9);
        double cashBefore = inBand.getCash();
        double paid = inBand.payOwners(1_000);
        close("...and pays it though it holds no reserves - out of what it borrows, like any bank",
                cashBefore - inBand.getCash(), paid, 1e-9);
        close("...nothing on a loss", inBand.dividendDue(-1_000), 0, 0);
        Bank atTarget = lentOut(target * B + 100, B);
        close("...and never so much that it would fall under its target", atTarget.dividendDue(10_000), 100, 1e-6);

        Bank over = lentOut(.40 * B, B);
        double excess = over.equity() - top * B;
        assertTrue("fixture: far over the top of its band", over.payoutStance() == Bank.Payout.RETURNING);
        close("over the top it pays its share and a twelfth of the excess", over.dividendDue(1_000),
                Bank.PAYOUT_IN_BAND * 1_000 + excess / Bank.EXCESS_PAYOUT_MONTHS, 1e-6);
        double excessBefore = over.excessCapital();
        for (int m = 0; m < 12; m++) {
            over.startMonth();
            over.payOwners(0);
        }
        double returned = 1 - over.excessCapital() / excessBefore;
        out.printf("   a year of it returned %.1f%% of the excess, on no profit%n", returned * 100);
        close("...so a year returns all but (11/12)^12 of it, on no profit at all",
                returned, 1 - Math.pow(1 - 1 / Bank.EXCESS_PAYOUT_MONTHS, 12), 1e-9);
        close("...and it counts what it paid over the year", over.dividendsOverYear(),
                excessBefore * returned, 1e-6);
        Bank noBranch = new Bank();
        noBranch.injectCapital(1_000);
        assertTrue("under its target, under its minimum, failed or with no bank it pays nothing",
                rebuilding.dividendDue(1_000) == 0 && underMinimum.dividendDue(1_000) == 0
                        && noBranch.dividendDue(1_000) == 0);

        out.println("\n--- (11) while the bank stands, there is always something it will lend ---");

        boolean alwaysCapacity = true, alwaysKeepsGoing = true, growsAboveMinimum = true;
        for (double ratio : new double[]{ .001, .01, .05, .079, .08, .081, .09, .1, .104, .105, .12, .2, .5 }) {
            Bank standing = lentOut(ratio * B, B);
            if (!(standing.capacity() > 0)) alwaysCapacity = false;
            if (ratio > Bank.CAPITAL_RATIO + 1e-9 && !(standing.lendingGrowthLimit() > 0)) growsAboveMinimum = false;
            BusinessDebtManager lender = new BusinessDebtManager();
            lender.setPrimeRate(.05);
            lender.setAssets(IND, 1_000_000);
            lender.issueLoan(IND, 100_000, 1);
            lender.updateRates();
            lender.setLendingOpen(!standing.isInsolvent());
            lender.setCapitalRule(standing.lendingGrowthLimit(), standing.lendsOnlyToKeepBorrowersGoing());
            if (!(lender.coverShortfall(IND, -50_000, 0, 2) > 0)) alwaysKeepsGoing = false;
        }
        assertTrue("a standing bank at any capital has capacity", alwaysCapacity);
        assertTrue("...lends more than nothing a month whenever it is over its minimum", growsAboveMinimum);
        assertTrue("...and at any capital lends a borrower short of cash its interest", alwaysKeepsGoing);
        Bank failed = lentOut(.05 * B, B);
        failed.refresh(1, 100 * B, 0, B * .5, 0, 0);
        failed.resolveIfFailed();
        close("...where a failed one, in resolution, has none - resolution is as it was", failed.capacity(), 0, 0);
    }

    /* ============ 10. the bank pays for the city's paper (2026-09-21) ============

       Jerus, on the central bank that is coming: "the central bank would buy
       gbonds or sell gbonds from thin air". It can only trade paper with a
       commercial bank that owns the paper - and this one never paid for it.
       Every issue lands between two presses; the settlement snapshot was
       taken after the top-of-month clear, so bank.lend() was handed zero for
       every bond the city ever sold. The book still rose by the face (it is
       read off the treasury's principal), the coupons and the principal still
       came in, and the cash never went out: equity from nothing, and money
       for the treasury from nowhere. See Game, THE BANK PAYS FOR THE CITY'S
       PAPER.

       CAUSED: a working city with a bank and no debt, which then issues a
       note and a serial bond between two presses and turns one month.

       "LESS THE ORDINARY MONTH", STRUCK THE WAY SECTION 8 STRIKES IT. The
       bank's cash moves for a dozen reasons in any month. Its equity is its
       cash plus its books plus the desk, less the hot money it owes - so the
       cash moves by the equity's move, less what went into each book. And
       section 8 asserts, every month, that the equity moves by net income and
       capital and nothing else. Put the two together, take out the discount
       (which is in the net income and is the paper's), and what is left is
       the month the bank would have had anyway; the paper is the difference.
       On the old order the bank paid nothing, its equity rose by the face
       with no income behind it, and the four assertions below that read the
       settle fail: the cash, the figure the settle reports, the equity, and
       the reloaded city's settle.

       SINCE 0.7.1 THE BANK IS THE RESIDUAL BUYER: the households take their
       share at the settle first (Game, THE HOUSEHOLDS TAKE THEIR SHARE), so
       the bank pays what the treasury received less what they paid, and its
       book rises by its own face. And the discount ACCRETES: what is taken
       out of the net income above is the month's accretion on the bank's
       share, not the whole discount - and the part that pays for the rest of
       the paper's life sits against the book as unearned, so the equity does
       not move for it. Carried on through the note's six months, the
       accretion adds up to the paper's face less what it raised.

       AND THE HOUSEHOLDS HOLD THEIR PAPER THROUGH THE SETTLE, which the
       arithmetic above needs and which was never asserted until 0.7.2. If
       the paper yields no more than the bank pays savers, the households
       sell a tenth of it back to the bank's desk that month
       (HouseholdBalance.sellPaperForSpread()) - bank cash for paper, in the
       month under test, and in neither "the ordinary month" nor the settle.
       The bank raises its deposit rate in the settle month to fund the
       settle, and with a $10,000k note and a $20,000k serial it raised it to
       within a fifth of a point of the paper's yield (6.383% against 6.560%)
       - and past it once the household cells under half a household were
       emptied (0.7.2): 6.825% against 6.726%, and the desk bought $1,080k
       back. Half the issue leaves the bank less to fund and
       the households a quarter of a point (6.359% against 6.615%), and the
       fixture line after the month says the desk bought nothing.
       ============================================================ */
    static void theBankPaysForTheCitysPaper() throws Exception {
        out.println("\n--- and the bank pays for the city's paper ---");

        Path paperRoot = TempDirs.create("bankcheck-paper");
        GameFiles paperFiles = new GameFiles(paperRoot.resolve("data"), paperRoot.resolve("no-legacy"));
        Game city = new Game(paperFiles);
        System.setOut(quiet);
        try {
            city.run();
            // THE TREASURY THIS FIXTURE WAS WRITTEN AGAINST (0.7.10): its build list
            // is bought out of cash, and a city founds on D$100M since 0.7.10, not the
            // D$2.5B it assumed - so it is given that, the Wealthy preset's, explicitly.
            city.setCashForTest(Founding.WEALTHY_CASH);
            city.getForeignAccounts().pinRate(1.0);
            // The city section 8 puts up, standing on month one, for its reason:
            // a city that works, so what is measured is the bank.
            city.getLandManager().setOwnedSqFt(30_000_000);
            city.buildStack(template(city, "House"), 400, true);
            city.buildStack(template(city, "Convenience Store"), 8, true);
            city.buildStack(template(city, "Small Grocery Store"), 2, true);
            city.buildStack(template(city, "Bakery"), 1, true);
            city.buildStack(template(city, "Paved Road"), 20, true);
            city.buildStack(template(city, "Industrial Bakery"), 2, true);
            city.buildStack(template(city, "Construction Depot"), 4, true);
            city.buildStack(template(city, "Coal Power Plant"), 1, true);
            city.buildStack(template(city, "Water Treatment Plant"), 1, true);
            city.simulateMonths(24);
        } finally {
            System.setOut(out);
        }
        Bank bank = city.getBank();
        assertTrue("fixture: the city has a working bank and owes nothing yet",
                bank.getBranches() >= 1 && city.getDebtManager().getAllPrincipal() == 0);

        /* ---- between the presses: a note and a serial bond ---- */
        double treasuryBefore = city.getCash();
        double faceBefore = city.getDebtManager().getDomesticPrincipal();
        double cashBefore = bank.getCash();
        double sectorBefore = bank.getSectorBook(), cityBefore = bank.getCityBook();
        double householdBefore = bank.getHouseholdBook(), carryBefore = bank.getCarryBook();
        double securitiesBefore = bank.getSecurities();
        double bondsBefore = bank.getBondBook();
        double hotBefore = Math.max(0, bank.getForeignDeposits());
        double equityBefore = bank.equity();
        // ...and what it has set aside against its books (0.7.8): a provision
        // is in the net income and moves no cash, so the cash's move adds it
        // back, the way it takes the books' moves out.
        double allowanceBefore = bank.getAllowance();
        System.setOut(quiet);
        try {
            city.handleTBillLogic(5_000 * PriceLevel.FACTOR, 6, 1000 * PriceLevel.FACTOR);
            city.handleMediumBondLogic(10_000 * PriceLevel.FACTOR, 10, 1000 * PriceLevel.FACTOR);
        } finally {
            System.setOut(out);
        }
        double received = city.getCash() - treasuryBefore;
        double face = city.getDebtManager().getDomesticPrincipal() - faceBefore;
        double discount = face - received;
        out.printf("   the treasury sold $%,.2fk of paper for $%,.2fk (a $%,.2fk discount)%n",
                face, received, discount);
        assertTrue("fixture: the city issued a note and a serial bond, below par",
                received > 0 && discount > 0);
        close("between the presses the bank has not paid yet", bank.getCash(), cashBefore, 0);
        close("...and owes the treasury exactly what it received",
                city.getCityPaperUnsettled(), received, 1e-9);

        /* ---- saved in between, and the reloaded city's bank still pays ---- */
        Game twin;
        System.setOut(quiet);
        try {
            city.saveGame(3, "paper, unpaid");
            twin = new Game(paperFiles);
            twin.loadGameSave(3);
        } finally {
            System.setOut(out);
        }
        close("a city saved between the issue and the settle still owes its bank's payment",
                twin.getCityPaperUnsettled(), received, 1e-9);

        /* ---- the month turns ---- */
        System.setOut(quiet);
        try {
            city.simulateMonths(1);
            twin.getForeignAccounts().pinRate(1.0);
            twin.simulateMonths(1);
        } finally {
            System.setOut(out);
        }

        close("fixture: the households held their paper through the settle - the desk bought none",
                bank.getPaperBoughtFromHouseholds(), 0, 0);

        // The bank's share of the principal - what reaches it at the settle.
        double repaid = city.getBankPrincipalRepaidThisMonth();
        double explained = bank.getNetIncome() + capitalMoved(bank);
        // The month's accretion on the bank's share (0.7.1): the part of the
        // discount in this month's net income, which is the paper's.
        double accreted = city.getDebtManager().getAccretedForBank();
        double householdsPaid = city.getHouseholdsBoughtPaper();
        // ...and the businesses' tills, a holder since CD2 (slice 4), and the world, from abroad (slice 5): what they
        // cannot pay the bank takes.
        double firmsPaid = city.getFirmsBoughtPaper(), worldPaid = city.getWorldBoughtPaper();
        double bankPaid = received - householdsPaid - firmsPaid - worldPaid;
        double ordinary = (explained - accreted)
                - (bank.getSectorBook() - sectorBefore)
                - (bank.getHouseholdBook() - householdBefore)
                - (bank.getCarryBook() - carryBefore)
                - (bank.getSecurities() - securitiesBefore)
                // ...and the businesses' bonds it bought or sold (0.7.12), at what they cost it
                - (bank.getBondBook() - bondsBefore)
                + (Math.max(0, bank.getForeignDeposits()) - hotBefore)
                + (bank.getAllowance() - allowanceBefore)
                + repaid;
        double cashMoved = bank.getCash() - cashBefore;
        out.printf("   the bank's cash moved $%,.2fk: $%,.2fk the ordinary month, $%,.2fk the paper%n",
                cashMoved, ordinary, cashMoved - ordinary);

        out.printf("   the households paid $%,.2fk of it at the settle, the bank $%,.2fk%n",
                householdsPaid, bankPaid);
        // EM1: a company's buyback asks its till for the cushion and the bid, and what its dollars abroad cannot cover it raises by selling the
        // paper it just bought to the desk: cash from the bank's pool to a till, which the ordinary month above does not hold, and the gain on a
        // piece bought under its face (a loss over it), which is in its net income and no cash.
        double paperFromFirms = bank.getPaperBoughtFromFirms();
        close("the bank's cash fell by exactly what the treasury received less what the households"
                + " paid, less the ordinary month and what it paid the businesses for paper they sold it, less its gain on that",
                cashMoved - ordinary, -bankPaid - paperFromFirms - bank.getPaperGains(), 1e-6);
        close("...which is the figure the settle reports", city.getCityPaperSettled(), bankPaid, 1e-9);
        close("...and between them the holders paid every dollar the treasury received",
                city.getCityPaperSettled() + householdsPaid + firmsPaid + worldPaid, received, 1e-9);
        double bankFace = city.getDebtManager().bankPrincipal();
        close("...its book rose by its own face, less what the city repaid it this month",
                bank.getCityBook() - cityBefore, bankFace, 1e-6);
        close("...and its equity by net income and capital, and nothing else - the discount, not the face",
                bank.equity() - equityBefore - explained, 0, 1e-6);

        close("...and once it has paid it owes nothing for the paper",
                city.getCityPaperUnsettled(), 0, 0);
        MoneyAudit.Result audit = city.getLastMoneyAudit();
        out.printf("   %s%n", audit);
        assertTrue("MoneyAudit still closes, on the month the bank paid",
                Math.abs(audit.residual) < MoneyAudit.tolerance(audit.moved()));
        close("the reloaded city's bank paid the same, at its settle",
                twin.getCityPaperSettled(), bankPaid, 1e-9);
        close("...and its households the same", twin.getHouseholdsBoughtPaper(), householdsPaid, 1e-9);
        close("...and its businesses", twin.getFirmsBoughtPaper(), firmsPaid, 1e-9);
        close("...and its world", twin.getWorldBoughtPaper(), worldPaid, 1e-9);
        assertTrue("...and its month closes too", Math.abs(twin.getLastMoneyAudit().residual)
                < MoneyAudit.tolerance(twin.getLastMoneyAudit().moved()));

        /* ---- the discount accretes (0.7.1) ---- */
        Debt note = null, serialBond = null;
        for (Debt d : city.getDebtManager().getDebt()) {
            if (d instanceof ShortTermTBill) note = d;
            if (d instanceof MediumTermBond) serialBond = d;
        }
        assertTrue("fixture: the note and the serial are on the books", note != null && serialBond != null);
        double noteDiscount = note.getIssueDiscount(), serialDiscount = serialBond.getIssueDiscount();
        close("each piece carries its own discount, which together is face less what it raised",
                noteDiscount + serialDiscount, discount, 1e-6);
        double noteShare = note.bankPrincipal() / note.getOustandingPrincipal();
        double serialShare = serialBond.bankPrincipal() / serialBond.getOustandingPrincipal();
        // BPM1: one month by the interest method (Debt.bankStep(); the OCC's Bank Accounting Advisory Series, 1A question 16), struck
        // back from where each piece ended through the treasury's own solver: the level yield a straight-line month would not keep.
        double oneMonth = interestMonthEnded(note) + interestMonthEnded(serialBond);
        // EM1: paper a business sold the desk in the month moved into the bank's share after the month's accretion was struck, so the expected
        // figure, on the shares as they ended, is out by no more than that much face at the faster piece's monthly accretion a dollar of face.
        double perFace = Math.max(noteDiscount / note.getOustandingPrincipal() / note.getDuration(),
                serialDiscount / serialBond.getOustandingPrincipal() / serialBond.getDuration());
        close("the bank's interest in the settle month carries one month of its share of the discount by the interest method (BPM1),"
                + " not the whole", accreted, oneMonth, 1e-6 + 1.1 * paperFromFirms * perFace);
        assertTrue("...which is well short of the whole (the old rule booked all of it)",
                accreted < .5 * (noteShare * noteDiscount + serialShare * serialDiscount));
        close("the rest sits against its book, unearned, so its equity did not move for the discount",
                bank.getUnearnedDiscount(),
                city.getDebtManager().bankUnearnedDiscount(), 1e-9);
        close("...and it is exactly the bank's share less what accreted",
                bank.getUnearnedDiscount(),
                noteShare * noteDiscount + serialShare * serialDiscount - oneMonth, 1e-6);

        // Through the note's life: the discount runs down a month at a time and
        // is gone the month the note is repaid.
        double noteLeftBefore = note.getDiscountLeft();
        double runsDown = noteDiscount - noteLeftBefore;
        for (int m = 1; m < note.getDuration(); m++) {
            double left = note.getDiscountLeft();
            System.setOut(quiet);
            try { city.simulateMonths(1); } finally { System.setOut(out); }
            runsDown += left - note.getDiscountLeft();
        }
        close("over the note's life its accretion adds up to its face less what it raised",
                runsDown, noteDiscount, 1e-6);
        close("...and nothing of it is left unearned once it is repaid", note.getDiscountLeft(), 0, 1e-9);
        assertTrue("...and it is off the books", !city.getDebtManager().getDebt().contains(note));
    }

    /**
     * BPM1: the month of the bank's own discount on a piece that has just ended its month, by the interest method and from where it
     * ended: the yield that prices the bank's slice of what is still owed at what the bank carries it at now (Debt.effectiveRateOf(),
     * the treasury's solver) is the yield it was carried at through the month, so it carried C0 = (C1 + the slice's coupon) / (1 +
     * yield / 12) at the month's start, and the month earned C1 - C0 of discount. True for a month with no anniversary and no face
     * bought or sold after the accretion (the caller's tolerance holds EM1's).
     */
    static double interestMonthEnded(Debt d) {
        double face = d.bankPrincipalPaid(), share = face / d.getOustandingPrincipal(), carrying = face - d.discountOf(Debt.Holder.BANK);
        double[] slice = d.scheduleOwed();
        for (int i = 0; i < slice.length; i++) slice[i] *= share;
        double yield = Debt.effectiveRateOf(slice, carrying);
        return carrying - (carrying + d.couponOwed() * share) / (1 + yield / 12);
    }

    /* ============ 13b. THE TAB DRAWS EACH RATE IN ITS PARTS (0.7.33) ============

       The Bank tab's ladder draws every rate in the parts it is built from
       (the project's spec-bank-0733.md, D2), so the parts must be the rate:
       an insured mortgage's money, its running costs and its capital add up
       to its rate (Bank.Ladder.mortgageRunning(), the screen's own
       subtraction until then); and a sector's quote, kept in its parts as it
       is priced (BusinessDebtManager.quoteParts()), is prime and its own
       risk, its record and the book's concentration to the bit, after a
       played month and after a record the fixture gives it. A city just
       loaded quotes the record and the concentration too (B5: the rebuild
       priced credit before the record was back and with no charge pushed,
       so Mining read 3.07% after Continue and 6.38% a month on). The branch
       verdict is the planner's (D9, B6): a city whose bank wants its first
       branch and cannot staff one is told so, not "Yes" - and asking the
       planner moves nothing. And the rates' chart carries the central
       bank's and the bank's decisions in one lane, a flag a month.
       ===================================================================== */
    static void theTabDrawsEachRateInItsParts() throws Exception {
        out.println("\n--- (13b) the tab draws each rate in its parts (0.7.33) ---");

        Bank priced = lentOut(50_000, 400_000);
        priced.payRunning(300, 100);
        priced.closeMonth();
        double worstMortgage = 0, worstRunning = 0;
        for (double dial : new double[] {0, .01, .03, .06, .10, .15}) {
            Bank.Ladder l = priced.ladder(dial);
            worstMortgage = Math.max(worstMortgage,
                    Math.abs(l.mortgageTransfer() + l.mortgageRunning() + l.mortgageCapital() - l.mortgage()));
            worstRunning = Math.max(worstRunning, Math.abs(l.mortgageRunning() - l.running()));
        }
        close("an insured mortgage's money, running costs and capital add up to its rate, at six dials",
                worstMortgage, 0, 1e-12);
        close("...its running part is prime's own running costs", worstRunning, 0, 1e-12);
        assertTrue("the losses' watch line is past what a sound book loses", Bank.LOSS_WATCH > 1);

        GameFiles files = GameFiles.scratch("bankcheck-parts");
        Game town = new Game(files);
        System.setOut(quiet);
        String retail;
        try {
            town.run();
            town.setCashForTest(Founding.WEALTHY_CASH);
            town.getForeignAccounts().pinRate(1.0);
            town.getLandManager().setOwnedSqFt(30_000_000);
            town.buildStack(template(town, "House"), 400, true);
            town.buildStack(template(town, "Convenience Store"), 8, true);
            town.buildStack(template(town, "Small Grocery Store"), 2, true);
            town.buildStack(template(town, "Bakery"), 1, true);
            town.buildStack(template(town, "Paved Road"), 20, true);
            town.buildStack(template(town, "Industrial Bakery"), 2, true);
            town.buildStack(template(town, "Construction Depot"), 4, true);
            town.buildStack(template(town, "Coal Power Plant"), 1, true);
            town.buildStack(template(town, "Water Treatment Plant"), 1, true);
            town.simulateMonths(PARTS_TOWN_MONTHS);
            retail = town.getSectors().retail().key();
        } finally {
            System.setOut(out);
        }
        BusinessDebtManager credit = town.getEconomyManager().getBusinessDebtManager();

        // A record the fixture gives one sector: two write-downs on it, priced at once.
        java.util.Map<String, Integer> counts = credit.getRestructureCounts();
        counts.put(retail, 2);
        credit.restoreCreditRecord(counts, credit.getBlockedMonthsAll());
        // ...and a concentration charge on the same sector, as the bank's book would price it, the lender's own door for it.
        credit.setConcentrationCharges(java.util.Map.of(retail, CONCENTRATION_BY_HAND));
        credit.updateRates();
        int sectors = 0, exact = 0, partsAgree = 0, withConcentration = 0;
        double worstSpread = 0;
        for (String s : credit.sectors()) {
            BusinessDebtManager.QuoteParts q = credit.quoteParts(s);
            if (q == null) continue;
            sectors++;
            if (parted(q.rate(), credit.getRate(s))) exact++;
            if (q.prime() == credit.getPrimeRate() && q.concentration() == credit.getConcentrationCharge(s)
                    && q.record() == credit.getRecordSurcharge(s)) partsAgree++;
            if (q.concentration() != 0) withConcentration++;
            worstSpread = Math.max(worstSpread, Math.abs(q.spread() - credit.getSpread(s)));
        }
        out.printf("   %d sectors priced; %s's parts: prime %.4f%% + risk %.4f + record %.4f + concentration %+.4f = %.4f%%%n",
                sectors, retail, credit.quoteParts(retail).prime() * 100, credit.quoteParts(retail).risk() * 100,
                credit.quoteParts(retail).record() * 100, credit.quoteParts(retail).concentration() * 100,
                credit.getRate(retail) * 100);
        assertTrue("fixture: every sector is priced", sectors == credit.sectors().length);
        assertTrue("fixture: the sector given a record carries it in its quote",
                credit.quoteParts(retail).record() == 2 * BusinessDebtManager.DEFAULT_SURCHARGE);
        assertTrue("fixture: the book's concentration prices at least one sector",
                withConcentration > 0 && credit.quoteParts(retail).concentration() == CONCENTRATION_BY_HAND);
        assertTrue("prime and a sector's three parts are its rate, to 1e-12 of it, for every sector", exact == sectors);
        assertTrue("...on the prime it was priced on, its record and the charge pushed for it", partsAgree == sectors);
        close("...and the three are its spread over prime", worstSpread, 0, 1e-12);

        System.setOut(quiet);
        try { town.simulateMonths(1); } finally { System.setOut(out); }
        int exactAfter = 0, pricedAfter = 0;
        for (String s : credit.sectors()) {
            BusinessDebtManager.QuoteParts q = credit.quoteParts(s);
            if (q == null) continue;
            pricedAfter++;
            if (parted(q.rate(), credit.getRate(s))) exactAfter++;
        }
        assertTrue("...and a played month later, still to 1e-12 of it", pricedAfter > 0 && exactAfter == pricedAfter);

        // B5: saved, and loaded fresh.
        double recordSaved = credit.getRecordSurcharge(retail);
        Game back;
        System.setOut(quiet);
        try {
            town.saveGame(10, "the parts city");
            back = new Game(files);
            back.loadGameSave(10);
        } finally {
            System.setOut(out);
        }
        BusinessDebtManager loaded = back.getEconomyManager().getBusinessDebtManager();
        double policy = back.getDebtManager().getPolicyRate();
        int carried = 0, pushed = 0, exactLoaded = 0, pricedLoaded = 0;
        for (String s : loaded.sectors()) {
            BusinessDebtManager.QuoteParts q = loaded.quoteParts(s);
            if (q == null) continue;
            pricedLoaded++;
            if (parted(q.rate(), loaded.getRate(s))) exactLoaded++;
            if (q.record() == credit.getRecordSurcharge(s)) carried++;
            if (q.concentration() == back.getBank().concentrationCharge(policy, Bank.PRIME_TERM_MONTHS, s)) pushed++;
        }
        BusinessDebtManager.QuoteParts r = loaded.quoteParts(retail);
        out.printf("   saved, %s quoted %.4f%%; loaded fresh, %.4f%% (record %.2f, concentration %+.4f)%n", retail,
                credit.getRate(retail) * 100, loaded.getRate(retail) * 100, r.record() * 100, r.concentration() * 100);
        assertTrue("a city just loaded quotes every sector with its record, as the city it was saved from",
                pricedLoaded == loaded.sectors().length && carried == pricedLoaded);
        assertTrue("...the fixture's record among them, in its rate", r.record() == recordSaved && recordSaved > 0
                && Math.abs(loaded.getRate(retail) - (r.prime() + r.risk() + r.concentration()) - recordSaved) < 1e-12);
        assertTrue("...and the book's concentration on it, the charge the bank prices it at now", pushed == pricedLoaded);
        assertTrue("...each quote still its parts, to 1e-12 of it", exactLoaded == pricedLoaded);

        // D9: the branch verdict is the planner's, on a fixture short of staff.
        BuildingsTemplate branch = template(town, "Commercial Bank");
        town.getBuildingManager().retire(branch, town.getBuildingManager().countByName("Commercial Bank"));
        town.getLandManager().release(branch.getLandSqFt());
        branch.setJobs(JobType.UNIV_FINANCE, 50_000);
        Bank bank = town.getBank();
        long standing = town.getBuildingManager().countByName("Commercial Bank");
        Sector.Staffing staffing = town.getSectors().retail().staffing(branch, 1);
        String statusBefore = bank.status();
        double bookBefore = bank.getWeightedBook();
        double[] workforceBefore = town.getPopulationManager().workforceByBand().clone();
        BusinessInvestment.Decision first = town.getBusinessInvestment().planBank();
        BusinessInvestment.Decision again = town.getBusinessInvestment().planBank();
        out.printf("   no branch standing, the book %s: the bank's rule wants one (%s); the planner: build %s - \"%s\"%n",
                bookBefore > 0 ? "weighed" : "empty", bank.wantsBranch(standing), first.build, first.reason);
        assertTrue("fixture: no branch stands and the bank's own rule wants its first - the page said \"Yes\"",
                standing == 0 && bank.wantsBranch(standing));
        assertTrue("fixture: the city could not staff one", !staffing.passes());
        assertTrue("the planner the tab's verdict reads does not build it", !first.build);
        assertTrue("...and holds on the staffing, the words the verdict prints after \"Not yet\"",
                staffing.why("Commercial Bank").equals(first.reason));
        assertTrue("asked twice, the planner answers the same and moves nothing - it is a read",
                again.build == first.build && java.util.Objects.equals(again.reason, first.reason)
                        && statusBefore.equals(bank.status()) && bookBefore == bank.getWeightedBook()
                        && java.util.Arrays.equals(workforceBefore, town.getPopulationManager().workforceByBand())
                        && town.getBuildingManager().countByName("Commercial Bank") == standing);

        // The rates' flags: the central bank's and the bank's, a flag a month.
        int[] month = {0};
        DecisionLog log = new DecisionLog(() -> month[0]);
        month[0] = 10; log.record(DecisionLog.CENTRAL_BANK, "the policy rate to 2.00%");
        month[0] = 12; log.record(DecisionLog.BANK, "resolved the bank"); log.record(DecisionLog.CENTRAL_BANK, "the rule");
        month[0] = 14; log.record(DecisionLog.TAX, "the wage tax");
        java.util.List<ChartModel.Flag> flags = ChartModel.flagsOf(log, DecisionLog.CENTRAL_BANK, DecisionLog.BANK);
        boolean onlyThose = true;
        for (ChartModel.Flag f : flags) {
            for (DecisionLog.Entry e : f.entries()) onlyThose &= !DecisionLog.TAX.equals(e.kind());
        }
        assertTrue("the rates' flags carry the central bank's and the bank's decisions and nothing else",
                flags.size() == 2 && onlyThose);
        assertTrue("...a month with both one flag holding both", flags.get(1).month() == 12 && flags.get(1).entries().size() == 2);
    }

    /* ===================================================================
       THE PAGE'S TWO INTEGRITY CARDS READ THE BOOK'S SIZE (BI1, 2026-11-20)

       "Its lines do not add up" and "Its two parts do not add up to its
       equity" were raised on an absolute $5 (.005 of a thousand), and a
       double's own step at 1e13 is .002 to .008: KeptCheck's city of 4,820
       months lit both on float dust alone. The page now reads the model's
       verdict (Bank.sheetAddsUp(), yearAgoSheetAddsUp(), equitySplitAddsUp()):
       MoneyAudit.tolerance() of the book's size (a cent, or a part in a
       trillion, never under 64 steps of a double), the rule every money
       comparison in the suite makes. Each case is built by hand (no city), at two sizes:
         a small bank, $6 out: the card shows;
         a book of 1e13 and more with float dust only (a few steps of a
           double at that size, past the old $5): it does not;
         the same book truly out, by more than the bound: it shows -
       and the bound is the book's both ways: half of it adds up, twice it
       does not, at either size.
       =================================================================== */

    /** A bank built by hand whose books are of this scale, k giving each figure its fraction so that their sums round (BI1): no city, no save. */
    static Bank bookOf(double scale, int k) {
        Bank b = new Bank();
        b.refresh(1, 0, 0, scale + k * 0.37, scale * .2 + k * 0.11, scale * .03 + k * 0.53);
        b.setMortgageBook(scale * .3 + k * 0.29, scale * .3);
        double[] loans = new double[Sectors.KEYS.length], interim = new double[Sectors.KEYS.length];
        loans[0] = scale * .4 + k * 0.17;
        interim[0] = scale * .1 + k * 0.07;
        interim[1] = scale * .05 + k * 0.13;
        b.setSectorLoans(loans, interim);
        b.setCash(scale * .7 + k * 0.41);
        return b;
    }

    /** Files the bank's own sheet as the one a year ago, its lines `off` more than its equity line (a residual of `off`): the save's own path (restoreSheetYear). */
    static void fileYearAgo(Bank bank, double off) {
        double[] in = bank.sheetYearToSave();
        int width = (int) in[1] + 2 * (int) in[2];
        in[0] = Bank.YEAR_MONTHS;
        for (Bank.Sheet line : Bank.Sheet.values()) in[3 + line.ordinal()] = bank.sheet(line);
        in[3 + Bank.Sheet.EQUITY.ordinal()] -= off;
        for (int m = 1; m < Bank.YEAR_MONTHS; m++) System.arraycopy(in, 3, in, 3 + m * width, width);
        bank.restoreSheetYear(in);
    }

    /** Splits the bank's equity into paid in and retained, `off` more than equity makes: what a save carries (restoreEquitySplit), the preferred being nothing here. */
    static void splitEquity(Bank bank, double off) {
        double paid = bank.equity() * .4;
        bank.restoreEquitySplit(paid, bank.equity() - paid + off);
    }

    /** A bank that has kept no split (a save from before the bank kept it) and no year of sheets reads both as adding up. */
    static boolean aBankOfNoSplitOrYear() {
        Bank b = bookOf(500, 0);
        b.restoreEquitySplit(null, null);
        b.restoreSheetYear(null);
        return !b.knowsEquitySplit() && !b.knowsYearAgo() && b.equitySplitAddsUp() && b.yearAgoSheetAddsUp()
                && b.equitySplitSize() == 0 && b.yearAgoSheetSize() == 0;
    }

    static void theIntegrityCardsReadTheBooksSize() {
        out.println("\n--- (13) the integrity cards read the book's size: $6 out on a small bank shows, float dust on a 1e13 book does not, a big book truly out does (BI1) ---");

        /* ---- the rule is the audit's own for money, at every size: MoneyAudit.tolerance() of the figures it is made of ---- */
        boolean sameAsAudit = true;
        for (double size : new double[] { 1, 1e3, 1e6, 1e9, 1e13, 1e15 }) {
            double tol = MoneyAudit.tolerance(size);
            for (double residual : new double[] { 0, tol * .5, tol * 2, MoneyAudit.CENT * .5, MoneyAudit.CENT * 2, 1e-4 * size }) {
                boolean audit = Math.abs(residual) <= tol;
                sameAsAudit &= Bank.addsUp(residual, size) == audit && Bank.addsUp(-residual, size) == audit;
            }
        }
        assertTrue("the page's test is MoneyAudit.tolerance() at every size from 1 to 1e15, either sign", sameAsAudit);
        assertTrue("...a cent at a size where a part in a trillion is under one, and a part in a trillion past it",
                MoneyAudit.tolerance(1e3) == MoneyAudit.CENT && MoneyAudit.tolerance(1e15) >= 1e-12 * 1e15 && Bank.addsUp(.5e-12 * 1e15, 1e15) && !Bank.addsUp(2e-12 * 1e15, 1e15));
        assertTrue("...and a residual or a size that is not a finite number is not adding up, an infinite one not either",
                !Bank.addsUp(Double.NaN, 1e9) && !Bank.addsUp(1, Double.NaN) && !Bank.addsUp(0, Double.NaN)
                        && !Bank.addsUp(Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY) && !Bank.addsUp(Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY)
                        && !Bank.addsUp(Double.POSITIVE_INFINITY, 1e9) && !Bank.addsUp(0, Double.POSITIVE_INFINITY));
        assertTrue("a bank that has kept no split, or no year, has nothing to say of them: both read as adding up", aBankOfNoSplitOrYear());

        /* ---- a small bank, its lines $6 out ---- */
        Bank small = bookOf(500, 0);
        double six = .006;
        assertTrue("fixture: the small bank's lines add up and it is small (a sheet under 1e4)",
                small.sheetAddsUp() && small.sheetSize() < 1e4 && small.sheetSize() > 0);
        splitEquity(small, six);
        fileYearAgo(small, six);
        double smallBound = MoneyAudit.tolerance(small.equitySplitSize());
        out.printf("   small: sheet size %,.1f, its bound $%,.2f; $6 is %.1f times it%n",
                small.sheetSize(), smallBound * 1000, six / smallBound);
        close("fixture: its equity's two parts are $6 out", small.equitySplitResidual(), six, 1e-9);
        close("fixture: the sheet a year ago is $6 out", small.yearAgoResidual(), six, 1e-9);
        assertTrue("fixture: $6 is past the old absolute $5 and past what a book this size allows",
                six > .005 && six > smallBound && six > MoneyAudit.tolerance(small.yearAgoSheetSize()));
        assertTrue("so \"Its two parts do not add up to its equity\" shows", !small.equitySplitAddsUp());
        assertTrue("...and \"Its lines do not add up\" shows, on the sheet a year ago", !small.yearAgoSheetAddsUp());
        assertTrue("...while its sheet now, with nothing out, does not light it", small.sheetAddsUp());

        // The bound is the book's: twice what a small book allows is under the old $5 and shows; half of it does not.
        Bank mid = bookOf(500, 0);
        splitEquity(mid, 0);
        double midBound = MoneyAudit.tolerance(mid.equitySplitSize());
        assertTrue("fixture: twice a small book's bound is under the old absolute $5", midBound * 2 < .005);
        splitEquity(mid, midBound * 2);
        assertTrue("twice what the small book allows shows, though the old absolute test let it by", !mid.equitySplitAddsUp());
        splitEquity(mid, midBound * .5);
        assertTrue("...and half of it adds up", mid.equitySplitAddsUp());

        /* ---- a book of 1e13 and more, float dust only ---- */
        Bank dust = null;
        int found = 0;
        for (int k = 1; k <= 400 && dust == null; k++) {
            Bank b = bookOf(1.5e13, k);
            if (Math.abs(b.sheetResidual()) > .005) { dust = b; found = k; }
        }
        assertTrue("fixture: a book of 1.5e13 whose own sums leave dust past the old $5 (found among 400 fractions)", dust != null);
        if (dust == null) return;
        double sheetDust = dust.sheetResidual(), size = dust.sheetSize();
        out.printf("   big: %,.0f of assets, size %,.0f, one step of a double there %.4f; its sheet is %.4f out (fraction %d), the audit's bound $%,.0f%n",
                dust.totalAssets(), size, Math.ulp(size), sheetDust, found, MoneyAudit.tolerance(size) * 1000);
        assertTrue("fixture: it is a book of 1e13 and more", dust.totalAssets() > 1e13);
        assertTrue("fixture: the dust is a few steps of a double and no more (the audit measured 58 at its worst)",
                Math.abs(sheetDust) <= MoneyAudit.ULP_STEPS * Math.ulp(size));
        assertTrue("fixture: the old absolute $5 test would have lit the card on it", Math.abs(sheetDust) > .005);
        assertTrue("its lines add up: float dust on a book this size does not light \"Its lines do not add up\"", dust.sheetAddsUp());
        fileYearAgo(dust, 0);
        assertTrue("...nor does the same dust on the sheet a year ago", dust.knowsYearAgo() && dust.yearAgoSheetAddsUp()
                && Math.abs(dust.yearAgoResidual()) > .005);
        splitEquity(dust, 0);
        splitEquity(dust, Math.ulp(dust.equitySplitSize()));
        double splitDust = dust.equitySplitResidual();
        assertTrue("fixture: its split is one step of a double at its size out, past the old $5", Math.abs(splitDust) > .005
                && Math.abs(splitDust) <= MoneyAudit.ULP_STEPS * Math.ulp(dust.equitySplitSize()));
        assertTrue("...and \"Its two parts do not add up to its equity\" does not show on it", dust.equitySplitAddsUp());

        /* ---- the same book, truly out: by more than the bound ---- */
        double bound = MoneyAudit.tolerance(size);
        Bank wrong = bookOf(1.5e13, found);
        out.printf("   its bound is %,.1f, %,.0f times the dust%n", bound, bound / Math.abs(sheetDust));
        assertTrue("fixture: the bound on a book this size is thousands of times the dust, and far under a line left off",
                bound > 1000 * Math.abs(sheetDust) && bound < 1e-3 * size);
        fileYearAgo(wrong, bound * 2);
        splitEquity(wrong, bound * 2);
        assertTrue("the same book with its equity's parts twice the bound out shows the card", !wrong.equitySplitAddsUp());
        assertTrue("...and with its sheet a year ago twice the bound out", !wrong.yearAgoSheetAddsUp());
        assertTrue("...while its sheet now, which is nothing out, still adds up", wrong.sheetAddsUp());
        fileYearAgo(wrong, bound * .5);
        splitEquity(wrong, bound * .5);
        assertTrue("half the bound adds up, on the sheet a year ago and in the split", wrong.yearAgoSheetAddsUp() && wrong.equitySplitAddsUp());
        fileYearAgo(wrong, -bound * 2);
        splitEquity(wrong, -bound * 2);
        assertTrue("...and a book out the other way shows as well", !wrong.yearAgoSheetAddsUp() && !wrong.equitySplitAddsUp());

        // A line of $1 billion (1e6 of a thousand) left off, or counted twice, on a sheet this size: a part in ten million of it
        // (LongPlaytest.audit()'s rule for a month's flow) would be $5.8 billion and leave it dark; the money rule shows it.
        double billion = 1e6;
        assertTrue("fixture: $1 billion is past the bound and under a part in ten million of this sheet (the flow rule would let it by)",
                billion > bound && billion < 1e-7 * size);
        Bank leftOff = bookOf(1.5e13, found);
        fileYearAgo(leftOff, billion);
        splitEquity(leftOff, billion);
        assertTrue("a book of 5.8e13 out by $1 billion shows both cards: a line left off the page", !leftOff.yearAgoSheetAddsUp() && !leftOff.equitySplitAddsUp());
        fileYearAgo(leftOff, -billion);
        splitEquity(leftOff, -billion);
        assertTrue("...and counted twice", !leftOff.yearAgoSheetAddsUp() && !leftOff.equitySplitAddsUp());
    }

    /* ===================================================================
       THE EQUITY-MOVEMENT ALERT READS THE MOVEMENT'S SIZE (BI2, 2026-11-20)

       "Something moved its equity without telling it", the red "Not
       accounted for" step of the waterfall above it and the line and alert
       of the Statement page were raised on the same absolute $5 (.005 of a
       thousand) BI1 took off the two cards: the month's residual is a
       signed sum of seventeen figures, and each carries its rounding in.
       The page now reads the model's verdict (Bank.EquityMovement.addsUp()):
       MoneyAudit.tolerance() of the figures' size (scale()), and a residual
       or a size that is not a finite number does not add up. Each case is
       a record built by hand (no city, no save), at two sizes:
         a small movement out by more than its bound: the alert shows (its
           miss under the old $5, which let it by);
         a movement of 1e13 and more with float dust only (a few steps of a
           double at that size, past the old $5): it does not;
         the same movement truly out, by more than the bound: it shows;
         an infinite residual: it shows (and a missing one, which `>` hid).
       =================================================================== */

    /** The seventeen figures of a movement by hand, in the record's order (opening ... closing), k giving each its fraction so that their sums round: its closing is what the causes make of its opening, in the order the causes are named, plus `out` (BI2). */
    static double[] movementFigures(double scale, int k, double out) {
        double[] f = {
                scale * .6 + k * .37,      // opening
                scale * .05 + k * .11,     // kept
                scale * .02 + k * .53,     // fromShareholders
                scale * .01 + k * .23,     // fromCity
                scale * .03 + k * .07,     // founding
                scale * .015 + k * .19,    // dividends
                scale * .008 + k * .31,    // boughtBack
                scale * .012 + k * .41,    // issued
                scale * .004 + k * .17,    // absorbed
                scale * .006 + k * .43,    // treasuryBuyback
                scale * .002 + k * .59,    // allowanceOpened
                scale * .01 + k * .13,     // preferredIn
                scale * .005 + k * .29,    // preferredOut
                scale * .003 + k * .47,    // preferredDividends
                scale * .002 + k * .61,    // warrantsBoughtBack
                scale * .007 + k * .03,    // discountRestruck
                0 };                       // closing, below
        f[16] = f[0] + f[1] + f[2] + f[3] + f[4] - f[5] - f[6] + f[7] + f[8] + f[9] - f[10] + f[11] - f[12] - f[13] - f[14] + f[15] + out;
        return f;
    }

    static Bank.EquityMovement movementFrom(double[] f) {
        return new Bank.EquityMovement(f[0], f[1], f[2], f[3], f[4], f[5], f[6], f[7], f[8], f[9], f[10], f[11], f[12], f[13], f[14], f[15], f[16]);
    }

    static Bank.EquityMovement movementOf(double scale, int k, double out) { return movementFrom(movementFigures(scale, k, out)); }

    /** What the Bank page's three sites tested before BI2: an absolute $5 (.005 of a thousand). */
    static final double OLD_ABSOLUTE = .005;

    static void theEquityMovementAlertReadsTheMovementsSize() {
        out.println("\n--- (13) the equity-movement alert reads the movement's size: a small one out shows, float dust on a 1e13 one does not, a big one truly out does (BI2) ---");

        /* ---- the rule is the audit's own for money, at every size: MoneyAudit.tolerance() of the figures it is made of ---- */
        boolean sameAsAudit = true, centered = true;
        for (double scale : new double[] { 1e3, 1e6, 1e9, 1e13, 1e15 }) {
            double tol = MoneyAudit.tolerance(movementOf(scale, 0, 0).scale());
            for (double miss : new double[] { 0, tol * .5, tol * 2, MoneyAudit.CENT * .5, MoneyAudit.CENT * 2, 1e-4 * scale }) {
                for (double sign : new double[] { 1, -1 }) {
                    Bank.EquityMovement m = movementOf(scale, 0, sign * miss);
                    boolean audit = Math.abs(m.residual()) <= MoneyAudit.tolerance(m.scale());
                    sameAsAudit &= m.addsUp() == audit;
                }
            }
            centered &= movementOf(scale, 0, 0).addsUp() && !movementOf(scale, 0, tol * 2).addsUp() && !movementOf(scale, 0, -tol * 2).addsUp()
                    && movementOf(scale, 0, tol * .5).addsUp() && movementOf(scale, 0, -tol * .5).addsUp();
        }
        assertTrue("the alert's test is MoneyAudit.tolerance() of the movement's scale() at every size from 1e3 to 1e15, either sign", sameAsAudit);
        assertTrue("...half its bound adds up and twice it does not, at every size, either sign", centered);

        /* ---- a small movement, out by more than its bound ---- */
        Bank.EquityMovement clean = movementOf(500, 0, 0);
        double smallBound = MoneyAudit.tolerance(clean.scale());
        assertTrue("fixture: the small movement leaves nothing unexplained and is small (its figures a few thousand)",
                clean.addsUp() && clean.scale() < 1e4 && clean.scale() > 0 && Math.abs(clean.residual()) < smallBound * .01);
        assertTrue("fixture: twice a small movement's bound is under the old absolute $5, so the old test let it by", smallBound * 2 < OLD_ABSOLUTE);
        Bank.EquityMovement out2 = movementOf(500, 0, smallBound * 2);
        out.printf("   small: scale %,.1f, its bound $%,.2f; the miss twice that, $%,.2f%n", out2.scale(), smallBound * 1000, smallBound * 2000);
        close("fixture: the small movement is out by twice its bound", out2.residual(), smallBound * 2, 1e-9);
        assertTrue("fixture: that miss is under the old absolute $5", Math.abs(out2.residual()) <= OLD_ABSOLUTE);
        assertTrue("so \"Something moved its equity without telling it\" shows, though the old test let it by", !out2.addsUp());
        assertTrue("...and the same miss the other way shows", !movementOf(500, 0, -smallBound * 2).addsUp());
        assertTrue("...half the bound adds up", movementOf(500, 0, smallBound * .5).addsUp());
        Bank.EquityMovement six = movementOf(500, 0, .006);
        assertTrue("...and $6 out, past the old $5 as well, shows", Math.abs(six.residual()) > OLD_ABSOLUTE && !six.addsUp());

        /* ---- a movement of 1e13 and more, float dust only ---- */
        double[] dustFigures = null;
        int found = 0;
        for (int k = 1; k <= 2000 && dustFigures == null; k++) {
            double[] f = movementFigures(3e13, k, 0);
            if (Math.abs(movementFrom(f).residual()) > OLD_ABSOLUTE) { dustFigures = f; found = k; }
        }
        assertTrue("fixture: a movement of 3e13 whose own subtractions leave dust past the old $5 (found among 2,000 fractions)", dustFigures != null);
        if (dustFigures == null) return;
        Bank.EquityMovement dust = movementFrom(dustFigures);
        double dustResidual = dust.residual(), scale = dust.scale(), bound = MoneyAudit.tolerance(scale);
        out.printf("   big: scale %,.0f, one step of a double there %.4f; its residual is %.4f (fraction %d), the audit's bound $%,.0f%n",
                scale, Math.ulp(scale), dustResidual, found, bound * 1000);
        assertTrue("fixture: it is a movement of 1e13 and more (its scale, its closing)", scale > 1e13 && dust.closing() > 5e12);
        assertTrue("fixture: the dust is a few steps of a double and no more (the audit measured 58 at its worst)",
                Math.abs(dustResidual) <= MoneyAudit.ULP_STEPS * Math.ulp(scale));
        assertTrue("fixture: the old absolute $5 test would have lit the alert on it", Math.abs(dustResidual) > OLD_ABSOLUTE);
        assertTrue("its causes explain it: float dust on a movement this size does not show \"Something moved its equity without telling it\"", dust.addsUp());
        assertTrue("fixture: the bound on a movement this size is thousands of times the dust, and far under a line left off",
                bound > 1000 * Math.abs(dustResidual) && bound < 1e-3 * scale);

        /* ---- the same movement, truly out: by more than the bound ---- */
        assertTrue("the same movement twice its bound out shows the alert", !movementOf(3e13, found, bound * 2).addsUp());
        assertTrue("...out the other way as well", !movementOf(3e13, found, -bound * 2).addsUp());
        assertTrue("...and half its bound adds up", movementOf(3e13, found, bound * .5).addsUp());

        // A line of $1 billion (1e6 of a thousand) left out of the causes, or counted twice: a part in ten million of this movement
        // (LongPlaytest.audit()'s rule for a flow) is $4.5 billion and would leave it dark; the money rule shows it.
        double billion = 1e6;
        assertTrue("fixture: $1 billion is past the bound and under a part in ten million of this movement (the flow rule would let it by)",
                billion > bound && billion < 1e-7 * scale);
        assertTrue("a movement of 4.5e13 out by $1 billion shows: a cause left out of it", !movementOf(3e13, found, billion).addsUp());
        assertTrue("...and a cause counted twice", !movementOf(3e13, found, -billion).addsUp());

        /* ---- a residual that is not a finite number ---- */
        double[] inf = movementFigures(500, 0, 0);
        inf[16] = Double.POSITIVE_INFINITY;
        Bank.EquityMovement infinite = movementFrom(inf);
        assertTrue("fixture: its residual is infinite, and so is its scale", Double.isInfinite(infinite.residual()) && Double.isInfinite(infinite.scale()));
        assertTrue("an infinite residual shows the alert", !infinite.addsUp());
        inf[16] = Double.NEGATIVE_INFINITY;
        assertTrue("...a negative infinity too", !movementFrom(inf).addsUp());
        double[] nan = movementFigures(500, 0, 0);
        nan[0] = Double.NaN;
        Bank.EquityMovement unknown = movementFrom(nan);
        assertTrue("fixture: a missing opening leaves a residual that is not a number, which `>` against the old $5 hid",
                Double.isNaN(unknown.residual()) && !(Math.abs(unknown.residual()) > OLD_ABSOLUTE));
        assertTrue("...and it shows the alert, \"worth reporting\" being what it says", !unknown.addsUp());
    }
}
