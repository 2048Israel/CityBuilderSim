package ham.citybuildersim;

import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Proves who holds the city's own paper (0.7.1): that the households buy it at
 * the settle, are paid on it, sell it back, and are paid when it is bought
 * back - every crossing declared, and every holding exactly where the paper
 * says it is. Not part of the game.
 *
 * WHY THIS EXISTS. Jerus: "yes households should be able to hold." Until
 * 0.7.1 the commercial bank held every dollar of the city's paper, so a bond
 * was a loan from the city's own bank with extra steps. Now a piece of paper
 * carries what the households and the central bank hold of it, and the
 * households carry their paper as a fourth asset. Two books that must agree
 * to the dollar, and a set of crossings - households are outside the money
 * audit's pools - each of which is a dollar from nowhere if it is not
 * declared. So each is caused and asserted:
 *
 *   1. At the settle the households take the share the dials give them of an
 *      issue yielding well above the deposit rate; their savings fall by
 *      exactly what they paid, the bank pays exactly the rest, the paper's
 *      household share is the cells' paper summed, and the audit closes.
 *   2. The next month's coupon reaches them in their share, the bank's in
 *      its, and the treasury's books carry the whole of it.
 *   3. A household short of money sells its paper before its shares, and its
 *      shares only once the paper is gone.
 *   4. A household selling after the curve has risen gets less than face,
 *      and the bank books the gain against what it carries the paper at.
 *   5. A buyback pays every holder its share - the bank, the households, the
 *      central bank - and the next month declares what left the pools.
 *   6. Save and reload, and every holding is exactly where it was.
 *   7. A save from before the holders (no cell slot, no fields on the paper)
 *      loads with the bank holding everything, and runs.
 *   8. A dollar bond bought back is money leaving the country: none of the
 *      price reaches the bank or the households, and the next month declares
 *      all of it abroad (until 0.7.1 it left the treasury for nowhere).
 *   9. The holdings dial at the whole of the paper (0.7.15, Jerus: "central
 *      bank bond holding can ve 100% if one wants"): the central bank buys
 *      the bank's term paper first, and once a month's step passes the
 *      bank's holding it takes all of it at the month's top, at its market
 *      value, and the rest of the step from the households (HT1-H2: who go
 *      on selling the desk paper meanwhile, counted), at the curve's market value, their face onto its
 *      book and the price made for them - the audit closing and M0 moving by
 *      exactly the money made - until it holds all of it; a save and load
 *      in the middle keeps the dial, the holdings and the pace, and both
 *      cities buy the same from the households the month after.
 *
 * 10. The businesses are a fourth holder (CD2, slice 4, D33): the auction
 *     allots them a share of the sale; at the settle each sector pays its
 *     share out of its own till, in proportion to its own bid at the stop and
 *     never past the till, and the bank takes what a till could not pay; the
 *     coupon, the principal and a buyback's price arrive in the tills; they
 *     sell to the bank's desk when the spread has gone, when a sector
 *     borrows and when it wants the money; the central bank reaches them last
 *     when its dial is the whole of the paper; and at every step the sectors'
 *     paper is the paper's businesses' share, exactly, the audit closing
 *     (a till and the bank are both pools, so nothing is declared), through a
 *     save and load, and an old save loads with none.
 *
 * 11. The world is a fifth holder (CD2, slice 5, D7; star 2): the auction
 *     allots it a share of the sale by CapitalFlows' rule, and at the settle
 *     it pays from abroad - a financial inflow the audit declares, the bank's
 *     settle shrinking by it; its coupon leaves as income and its principal
 *     (and a buyback's price) as a financial outflow, both declared; it
 *     leaves with its money, a share of the paper sold to the bank's desk when
 *     the hot money departs and PANIC_EXIT of it in a run, when it also bids
 *     nothing; the central bank reaches it last when its dial is the whole of
 *     the paper; and at every step CapitalFlows' paper is the paper's world
 *     share, exactly, the audit closing, through a save and load, and an old
 *     save loads with none.
 *
 * 12. A line reopened at another price while the households hold part of it
 *     (BK1, issue #5): the line's pooled discount re-blends over every
 *     holder's face at the settle, the bank's share of it moves with no cash
 *     behind it, and the bank re-strikes that straight to its retained
 *     earnings as a named cause of its equity's movement - not through its
 *     income, which moved its profit, tax and dividends and so the city (the
 *     gate sent that back: AutoBuildCheck's city diverged). So its equity's
 *     movement leaves nothing unexplained, its equity's two parts and the
 *     preferred still add up to its equity, and a fresh line's settle
 *     re-strikes nothing. A twin city, made the same way with the re-strike
 *     switched off (what main did), proves the city's net income, tax,
 *     dividends, gains on paper, cash and equity are main's, bit for bit, in
 *     the settle month and the three after - and that the twin's split opens
 *     by the re-strike and stays open.
 *
 * 13. The same discount released outside the settle (BD1): a line reopened at
 *     a premium between the presses lets the proceeds over face eat the
 *     line's discount left, the settled part's and the bank's share of it
 *     included; and the desk hands the bank the whole line's discount while
 *     the book counts the settled part's, which differ whenever a sale is
 *     unsettled. Either way the book's figure for
 *     the bank moved and nothing booked it; the bank now re-strikes it where
 *     it happens (Bank.restrikeCarriedDiscount()), a named cause routed to
 *     retained earnings, so at once its unearned discount is the book's, its
 *     equity's movement and parts leave nothing unexplained, and the
 *     statement's net income, tax and gains on paper are the twin's - whose
 *     split opens by the release at the month and whose movement leaves it
 *     unexplained. The settle's own re-strike (12) and this one together
 *     leave the month whole. The twin books neither re-strike: it is main
 *     before BK1. And a piece sold and bought back whole before its settle,
 *     by a bank whose book covers what it sells back, is re-struck by
 *     nothing: the settle still pays for the sale and cancels it, so two
 *     months on the bank's split is where it began, the city's and the
 *     twin's figures the same (the gate's finding on BD1).
 *
 * 14. A holder left within a hair of the face moved holds none (RT1): the desk's pro-rata take of the businesses' paper came out an ulp
 *     short and left them 4.4e-16 of a piece at today's prices and none at the founding's, which firmBookRatio() read as paper worth
 *     0.93 of face at one level and 1 at the other. Debt.moved() snaps a remainder within HOLDING_ROUNDING of the face moved to nothing,
 *     in every holder's move and the buyback's; a part-sale's rest and a remainder ten times the floor are kept; and the floor is a
 *     share of the face moved, so the founding's scale is the same. RT1b also causes the rounding on the sectors' and cells' own
 *     books, for principal and buybacks, and runs the firm's desk: the bank's independently booked face must equal the pieces' transfer.
 *
 * 16. What each sector owes, from one pass over the book, is getPrincipal() to the bit (AP2): BusinessDebtManager.getPrincipalsByKey()
 *     gives every sector of Sectors.KEYS the figure getPrincipal() gives it, in a city whose bank holds loans in two sectors or more
 *     and several loans in one, and in each of the twelve months after, the book changing under it - the auction's bidders lend or hold
 *     on `owed > 0` (OutwardInvestment.mayHold()), so a figure off by a bit would tip a sector from one side to the other. Then with
 *     bonds laid over the city's own market for a sector with loans and one without, as the city here issues none.
 *
 * Each fixture causes its condition rather than finding a city in it. How sections 1 to 9 get theirs (FS14):
 *   1. the households' savings are set by hand (setSpare), so the purse and the split by the auction's rule are caused;
 *   2. the shares the coupon is paid on are read at the coupon itself (Game.settleProbeForTest, after the settle), not before the month;
 *   3, 4. a hand-built cell and the dial set by hand (as before); 5. the dial set to .30 and the sale's holders as 1 left them;
 *   6. the households by their savings and a deposit rate of nothing, the central bank by its dial, the bank as the residual buyer;
 *   7. written from 6's city, whose holders are caused; 8. a dollar piece the section sells itself;
 *   9. the households' purse and the tills (emptied, so no business bids) are set by hand, the dial named, the central bank's
 *      rule asserted month by month against the bank's holding before it; the desk's real sales after each step are
 *      counted, not hidden (HT1-H2: no setter can stop them), and the one condition no setter pins - nobody leaving (a town with a tier in decline) - is played
 *      to, bounded, and FAILS as a fixture if the bound passes.
 * And sections 10 to 15 (FS14):
 *   10. the tills of the sectors that bid are set by hand (EconomyManager.setSectorCash) to the whole of the allotment, which no share of it
 *      can pass, and the premise that every till could pay its share is read on the sectors that bid (a weight of nothing owes
 *      nothing); the idle sectors' tills, the borrower and the dollars abroad are set by hand as before;
 *   11. the world's appetite given by hand (its stock restored to a tenth of what it was), a departure by its stock restored past its
 *      target, a run by its month, as before, and what it takes of a sale is asserted, a fixture that fails if the appetite did not come;
 *   12, 13. each sale's split between the households and the bank is the dials': the households' purse by hand (setSpare), the central
 *      bank's dial at nothing, and the deposit rate set (splitTheSale) to what makes the households' own rule bid HOUSEHOLDS_AT_FAIR of
 *      the issue at the curve's fair yield, the bank being the residual buyer; the second sale's price is the policy rate's, raised four
 *      points for a discount (12) and taken back down by PREMIUM_RISE for a premium (13a); 13c's first sale is sized by the model's own
 *      quote (firstSaleSize) until the bank carries twice the least discount a bill can carry, so the bill it sells back is the smaller;
 *   14. pieces built by hand, as before; 15. 12's fixture and pieces built by hand, as before. Where a premise was an Observation of the
 *      played city (12, 13a) it is now an assertion: a fixture that FAILS when its cause did not make it hold.
 *
 * Every city here plays with the owner line off (BO1-S, ShortSellingCheck.lineOff): the households'
 * paper is bought from their savings, and in this harness's town of nine adults, under
 * OwnerHousehold.OWNER_ADULT_SHARE, no company lists, so no household is paid a dividend to save.
 * The line's own claims are OwnerCheck's.
 *
 * @author Jerus
 */
public class HoldersCheck {

    static int fails = 0;
    static PrintStream out;
    static PrintStream quiet;

    static void assertTrue(String label, boolean ok) {
        if (!ok) fails++;
        out.printf("%-72s %s%n", label, ok ? "OK" : "FAIL");
    }

    static void report(String label, boolean ok, String detail) {
        if (!ok) fails++;
        out.printf("%-72s %s  %s%n", label, ok ? "OK" : "FAIL", detail);
    }

    /** A fixture's assertion that says whether it held, so a section stops on a fixture that failed (counted) instead of reading past it. */
    static boolean fixture(String label, boolean ok) {
        assertTrue(label, ok);
        return ok;
    }

    static void close(String label, double actual, double expected, double tol) {
        boolean ok = Math.abs(actual - expected) <= tol;
        if (!ok) {
            fails++;
            out.printf("%-72s FAIL  %,.6f != %,.6f%n", label, actual, expected);
        } else {
            out.printf("%-72s OK%n", label);
        }
    }

    static void quietly(Runnable r) {
        System.setOut(quiet);
        try { r.run(); } finally { System.setOut(out); }
    }

    static BuildingsTemplate template(Game game, String name) {
        for (BuildingsTemplate t : game.getBuildingManager().getTemplates()) {
            if (t.getName().equals(name)) return t;
        }
        throw new IllegalStateException("no template named " + name);
    }

    static double savings(Game g) { return g.getHouseholdBalance().totalSavings(); }

    /** The two books of the households' paper agree: the cells, and the paper. */
    static boolean booksAgree(Game g) {
        double cells = g.getHouseholdBalance().totalPaper();
        double paper = g.getDebtManager().householdPrincipal();
        return Math.abs(cells - paper) <= 1e-9 * Math.max(1, paper);
    }

    /** How many months of its disposable income past its cushion every household is given to put into paper, so what they can spend on it is set, not found. */
    static final double SPARE_MONTHS = 12;

    /**
     * The households' savings set by hand, between two months, and never lowered: every cell holds at least its cushion
     * (HouseholdBalance.SHARE_CUSHION_MONTHS of its disposable income) and SPARE_MONTHS more, so the households can pay for paper, and
     * at least its face of paper in cash (a cell with no income, an orphan's, has paper bought from its few dollars), so no household is
     * short of money in the months after - the one thing that sends a sliver of their paper to the bank's desk.
     */
    static void setSpare(HouseholdBalance hb) {
        for (Household c : hb.cells()) {
            if (c.isEmpty()) continue;
            c.savings = Math.max(c.savings, Math.max(
                    (HouseholdBalance.SHARE_CUSHION_MONTHS + SPARE_MONTHS) * Math.max(0, c.disposable), c.paper));
        }
    }

    static int closedMonths, brokenMonths;

    /** A month, held to the audit. */
    static MoneyAudit.Result play(Game g) {
        quietly(g::toggleNextMonth);
        MoneyAudit.Result r = g.getLastMoneyAudit();
        if (Math.abs(r.residual) <= MoneyAudit.CENT || r.relative() <= 1e-7) closedMonths++;
        else {
            brokenMonths++;
            out.printf("   m%d: residual %.4f%n", g.getMonth(), r.residual);
        }
        return r;
    }

    public static void main(String[] args) throws Exception {

        out = System.out;
        // FC1: this town was caught in the builders' trap the batch fixes (no depot ever built, 206 people); FC1's price and
        // foreign crews free it and it booms (a price index of 6 by month 120, the 2-year yield 17%), and every section reads
        // who holds the city's paper on the calm curve it was written on - so it is played as written, FC1 off in this JVM
        // (BuildingManager.buildersShortOn; docs/queue/FC1-notes.md section 1).
        BuildingManager.buildersShortOn = false;
        quiet = new PrintStream(new OutputStream() { @Override public void write(int b) { } });

        GameFiles files = GameFiles.scratch("holderscheck");
        Game city = ShortSellingCheck.lineOff(new Game(files));
        // The constant world rate (XR4), as section 9 stands it (EP1): hot money bids for the city's paper over the world's rate (Auction.worldAt()), and the
        // file's rate stood at 2.25% on main's path and at 5.5% in the draws of 1900, where the bank's bid at fair took the whole issue and the world held
        // none (sections 6 to 8 read the world's holding). Its premise unmoved.
        city.quietTheWorldForTheD();
        quietly(() -> {
            city.run();
            // THE DEFAULTS PUT BACK IN THE FIXTURE (R0, a fixture condition; OP1): every section reads the paper's holders in the town this was
            // written against, which taxes from month 1; until OP1 a 1900 town had no income tax to 1916-17 and no sales tax to 1920, so its
            // households were paid and spent differently, and one short of money sold a sliver of its paper to the bank's desk in the very month
            // the coupon is read on shares measured before it (section 2: 0.112732 against 0.112952). Since OP1 every lever is open from the
            // founding, and the defaults are put back before a month has run; the 1900 town is the model's, and the paper's accounting is the
            // same in it.
            city.getEconomyManager().getTaxPolicy().reset();
            // ...and Heavy Industry held (EP1), as ForeignCheck holds it (LD1): in the draws of 1900 it raises a plant on bonds and a bank loan in the
            // month after the town is played to (BuybackCheck's town, which is this one, measured it: 215k of ten-year bonds and a 414k loan, the
            // households' savings down from 526k to 212k that month), so the paper a sale made then allots the households is not what they can pay at
            // the settle, and the bank holds the rest: sections 6, 9 and 12 read the split. The sections are about the paper, not that sector's capital.
            city.getBusinessInvestment().holdSector(Sectors.HEAVY_INDUSTRY);
            /*
             * THE TREASURY AND THE GROUND THIS FIXTURE WAS WRITTEN AGAINST
             * (0.7.17), as the suite's other founding fixtures have been given
             * since 0.7.10: a city founds on D$100M, and its three hundred
             * houses, four depots and coal plant came back NO_LAND, so it was
             * a town of fourteen people around a bank, a shop and a bakery.
             * Since every building gets the crew it can use (BuildingManager,
             * EVERY BUILDING GETS THE CREW IT CAN USE) that town's month after
             * the issue had a household short of money, which sold a sliver of
             * its paper to the bank's desk - $0.0116k - and the shares the
             * coupon is paid on moved under the reading (section 2), and in
             * section 9 the bank held a sliver again, the central bank's next
             * step took the households' last half with it, and the middle the
             * save is made in never came. Given the money and the ground, the
             * city is the one the fixture describes.
             */
            city.setCashForTest(Founding.WEALTHY_CASH);
            city.getLandManager().setOwnedSqFt(city.getLandManager().getOwnedSqFt() + 50_000_000L);
            city.getForeignAccounts().pinRate(1.0);
            city.buildStack(template(city, "Gravel Road"), 6, true);
            city.buildStack(template(city, "House"), 300, false);
            city.buildStack(template(city, "Convenience Store"), 6, false);
            city.buildStack(template(city, "Industrial Bakery"), 2, false);
            city.buildStack(template(city, "Construction Depot"), 4, false);
            city.buildStack(template(city, "Coal Power Plant"), 1, false);
            city.buildStack(template(city, "Commercial Bank"), 1, false);
            city.simulateMonths(60);
        });
        HouseholdBalance hb = city.getHouseholdBalance();
        DebtManager ledger = city.getDebtManager();
        Bank bank = city.getBank();
        CentralBank cb = city.getCentralBank();

        /* ================= 1. at the settle ================= */
        out.println("--- 1. at the settle the households take their share, and the bank the rest ---");

        setSpare(hb);   // the households' savings set by hand: the purse the split is struck against is caused, not whatever the 60 months left
        double spare = hb.spareForPaper();
        out.printf("   m%d: households hold $%,.0fk past their cushion; the bank pays savers %.3f%%%n",
                city.getMonth(), spare, bank.depositRate() * 100);
        assertTrue("fixture: households with savings past the cushion", spare > 0);

        // Sized so the rule binds, not the households' purse: they bid a fifth
        // of the issue for each point over the deposit rate (never more than
        // the issue), and this asks for a fifth of what they could pay.
        double ask = Math.max(100 * PriceLevel.FACTOR, spare * .2);
        quietly(() -> city.handleLongBondLogic(ask, 20, 100 * PriceLevel.FACTOR));
        Debt bond = null;
        for (Debt d : ledger.getDebt()) if (DebtManager.isTermPaper(d)) bond = d;
        assertTrue("fixture: the treasury sold a twenty-year bond between the presses", bond != null);
        double received = bond.getSettleDue();
        double face = bond.getOustandingPrincipal();
        // What the auction allotted them (CD2, D32): their rule at the stop, the
        // deposit rate as the sale found it, up to the issue. Read before the
        // settle, which clears it.
        double allotFace = bond.allotHouseholdsFace(), allotCash = bond.allotHouseholdsCash();
        double share = allotCash / received;
        double bid = Math.min(face, HouseholdBalance.HOUSEHOLD_PAPER_APPETITE
                * Math.max(0, bond.getIssueYield() - bank.depositRate()) * face);
        out.printf("   it raised $%,.2fk on $%,.0fk of face at %.3f%%, %.3f points over the deposit rate%n",
                received, face, bond.getIssueYield() * 100,
                (bond.getIssueYield() - bank.depositRate()) * 100);
        assertTrue("fixture: its yield is well above the deposit rate",
                bond.getIssueYield() - bank.depositRate() > .01);
        assertTrue("fixture: and the households can pay for their share",
                share * received < spare);

        final double[] around = new double[2];
        city.settleProbeForTest = after -> around[after ? 1 : 0] = savings(city);
        MoneyAudit.Result settled = play(city);
        city.settleProbeForTest = null;
        double paid = city.getHouseholdsBoughtPaper();
        out.printf("   the households paid $%,.2fk for $%,.2fk of face; the bank $%,.2fk%n",
                paid, bond.householdPrincipal(), city.getCityPaperSettled());
        close("the households took what the auction allotted them, their rule at the clearing yield",
                paid, share * received, 1e-6);
        close("...which is HOUSEHOLD_PAPER_APPETITE of the issue for each unit of spread over the deposit rate, never"
                + " more than the issue (D32: no half-of-the-issue cap)", allotFace, bid, 1e-6);
        close("their savings fell by exactly what they paid", around[0] - around[1], paid, 1e-6);
        close("...for the face the issue's price buys: face times cash over received",
                bond.householdPrincipal(), face * paid / received, 1e-6);
        // ...the households and, since CD2 (slice 4), the businesses and (slice 5) the world: the sector tills pay what
        // the auction allotted them and the world pays from abroad, and the bank the rest of all three. Sections 10 and
        // 11 hold the businesses' and the world's part to account.
        double firmsPaid = city.getFirmsBoughtPaper(), worldPaid = city.getWorldBoughtPaper();
        close("the bank paid exactly the rest, after the households, the businesses and the world", city.getCityPaperSettled(),
                received - paid - firmsPaid - worldPaid, 1e-6);
        close("...and holds exactly the rest of the face", bond.bankPrincipal(),
                face - bond.householdPrincipal() - bond.firmPrincipal() - bond.worldPrincipal(), 1e-9);
        close("the paper's household share is the sum of every cell's paper",
                hb.totalPaper(), ledger.householdPrincipal(), 1e-9);
        close("...and the treasury is owed nothing more for it", bond.getSettleDue(), 0, 0);
        assertTrue("the audit closed on the settle month", Math.abs(settled.residual) <= MoneyAudit.tolerance(settled.moved()));

        /* ================= 2. the coupon ================= */
        out.println("\n--- 2. the coupon reaches each holder in its share ---");
        // The shares the coupon is paid on are the ones standing when it is paid: between the settle and the coupon (Game.settleProbeForTest,
        // true: after the households took theirs, before processAllDebts pays the coupon), not the ones read before the month, in which a
        // household short of money may sell a sliver of its paper to the bank's desk before the coupon.
        final double[] shareAtCoupon = new double[2];
        final Debt bond0 = bond;
        city.settleProbeForTest = after -> {
            if (!after) return;
            shareAtCoupon[0] = bond0.householdPrincipal() / bond0.getOustandingPrincipal();
            shareAtCoupon[1] = bond0.bankPrincipal() / bond0.getOustandingPrincipal();
        };
        double coupon = bond.getMonthlyInterestExpense();
        double incomeBefore = hb.totalPaperIncome();
        play(city);
        city.settleProbeForTest = null;
        double hhShare = shareAtCoupon[0], bankShare = shareAtCoupon[1];
        close("the households were paid their share of the coupon", city.getCouponsToHouseholds(),
                coupon * hhShare, 1e-6);
        close("...into their savings, as investment income", hb.totalPaperIncome(), coupon * hhShare, 1e-6);
        close("the bank's share is on the month's interest bill, which it takes at the next settle",
                city.getEconomyManager().getInterestAccrued(), coupon * bankShare, 1e-6);
        assertTrue("(fixture: the paper income was cleared and re-paid, not carried)", incomeBefore >= 0);
        assertTrue("the two books still agree", booksAgree(city));

        /* ================= 3. the waterfall ================= */
        out.println("\n--- 3. a household short of money sells its paper before its shares ---");
        WorkingHousehold family = new WorkingHousehold(FamilyStructure.COUPLE, PayTier.SKILLED);
        family.households = 1;
        family.paper = 40;
        family.shares[0] = 20;
        final StringBuilder order = new StringBuilder();
        final double ratio = .9;
        Household.Liquidity desk = new Household.Liquidity() {
            @Override public double sell(Household c, double needPer) {
                order.append('S');
                double cash = Math.min(needPer, c.shares[0] * 2);
                c.shares[0] -= cash / 2;
                return cash;
            }
            @Override public double sellPaper(Household c, double needPer) {
                order.append('P');
                double cash = Math.min(needPer, c.paper * ratio);
                c.paper -= cash / ratio;
                return cash;
            }
        };
        // Cause exactly these ordinary gaps with no income-scaled emergency
        // bill between the two liquidations. Both still run the real waterfall.
        family.settle(0, 0, 0, 20, 1, .03, desk, 0);           // short by 20: the paper covers it
        assertTrue("short by less than its paper is worth, it sells paper and nothing else",
                order.toString().equals("P") && family.shares[0] == 20);
        close("...for exactly what it was short", family.paperSold(), 20, 1e-9);
        order.setLength(0);
        family.settle(0, 0, 0, 40, 1, .03, desk, 0);           // short by 40: more than the paper left
        assertTrue("short by more, it sells all of its paper first and its shares after",
                order.toString().equals("PS") && family.paper() <= 1e-12 && family.shares[0] < 20);
        close("...the shares covering what the paper could not", family.sold(),
                40 - (40 - 20 / ratio) * ratio, 1e-9);

        /* ================= 4. selling after the curve rose ================= */
        out.println("\n--- 4. a household selling after the curve has risen gets less than face ---");
        ledger.setPolicyRate(ledger.getPolicyRate() + .04);
        play(city);
        double paperRatio = hb.getPaperRatio();
        out.printf("   the dial four points up: the month's ratio for the households' paper is %.4f of face%n",
                paperRatio);
        assertTrue("the month's ratio - their book at the curve over its face - is under face, the rate"
                + " having risen", paperRatio < 1);
        double heldBefore = hb.totalPaper(), savingsBefore = savings(city);
        double deciding = 0;     // what the households who decide what to do with their money hold
        for (Household c : hb.cells()) if (c.households() >= .5 && c.canInvest()) deciding += c.totalPaper();
        double bankBook = bank.getCityBook(), bankCash = bank.getCash(), bankGains = bank.getPaperGains();
        double bankUnearned = bank.getUnearnedDiscount();
        double raised = hb.sellPaperForSpread(0, bank.depositRate());     // the spread made to vanish
        double sold = heldBefore - hb.totalPaper();
        out.printf("   they sold $%,.2fk of face for $%,.2fk%n", sold, raised);
        assertTrue("fixture: they sold some", sold > 0);
        close("...a little of it: HOME_SPEED of what the households who decide hold (a prisoner's stays put)",
                sold, deciding * OutwardInvestment.HOME_SPEED, 1e-9);
        close("...for less than face: its face at the month's ratio", raised, sold * paperRatio, 1e-9);
        close("...into their savings", savings(city) - savingsBefore, raised, 1e-9);
        close("the bank paid it", bankCash - bank.getCash(), raised, 1e-9);
        close("...its book rose by the face", bank.getCityBook() - bankBook, sold, 1e-9);
        // BPM1: the bank buys at its cost: a discount is a yield adjustment from the date of purchase (the OCC's Bank Accounting
        // Advisory Series, 1A question 16), so the day it buys books nothing, and the face less the price is earned over the life.
        close("...and it booked nothing the day it bought: the paper at what it paid (BPM1)", bank.getPaperGains() - bankGains, 0, 1e-9);
        close("...its unearned discount rose by the face less the price, to be earned over the paper's life",
                bank.getUnearnedDiscount() - bankUnearned, sold - raised, 1e-9);
        assertTrue("...a discount: it bought under face", sold - raised > 0);
        assertTrue("the two books still agree", booksAgree(city));
        play(city);

        /* ================= 5. a buyback ================= */
        out.println("\n--- 5. a buyback pays every holder its share ---");
        cb.setTargetShare(.30);
        play(city);
        assertTrue("fixture: three holders - the households, the central bank and the bank",
                bond.householdPrincipal() > 0 && bond.centralBankPrincipal() > 0 && bond.bankPrincipal() > 0);
        double principal = bond.getOustandingPrincipal();
        double hhFace = bond.householdPrincipal(), cbFace = bond.centralBankPrincipal();
        double bFace = bond.bankPrincipal(), bUnearned = bond.unaccretedOn(Debt.Holder.BANK, bFace);
        city.setCashForTest(city.getCash() + 2 * principal);
        // CD4: the buyback is a reverse auction, each holder paid the price of its own slices, not a pro rata share of one
        // price; the quote struck before the buy says what each is paid and the face each sells (the premise stands: it pays
        // every holder what it is owed, and the central bank, which does not sell, is owed nothing - D18).
        Buyback.Result deal = city.quoteBuyback(bond, principal, Double.NaN);
        double price = city.quoteRepurchase(bond);
        double sBefore = savings(city), bCash = bank.getCash(), bEquity = bank.equity();
        double cbHeld = cb.getPaperHeld(), m0 = cb.m0();
        double paidBack = city.repurchaseDebt(bond);
        close("fixture: the buyback was at the quoted price", paidBack, price, 1e-9);
        close("fixture: the quote took the households' and the bank's whole holding, and not the central bank's",
                deal.householdFace() + deal.bankFace(), hhFace + bFace, 1e-6);
        close("the households' share of the price went to their savings", savings(city) - sBefore,
                deal.householdPaid(), 1e-6);   // CD4: their own slices' prices, not price x face / principal
        close("...and their paper is gone", hb.totalPaper(), 0, 1e-9);
        close("the bank's share to its cash", bank.getCash() - bCash, deal.bankPaid(), 1e-6);   // CD4: its own slices' prices
        close("...its gain against what it carried its face at",
                bank.equity() - bEquity, deal.bankPaid() - (bFace - bUnearned), 1e-6);
        // CD4: the central bank does not sell (D18): its face stays on its book and on the piece, and it is owed no price.
        close("the central bank's face stays on its book", cbHeld - cb.getPaperHeld(), 0, 1e-9);
        close("...and on the piece, which stays on the books carrying it", bond.centralBankPrincipal(), cbFace, 0);
        assertTrue("...the piece is still there, at the central bank's face",
                city.getDebtManager().getDebt().contains(bond) && Math.abs(bond.getOustandingPrincipal() - cbFace) <= 1e-6);
        close("...and no price waits for the month to destroy", cb.getRedemptionDue(), 0, 0);
        close("the treasury's pool carries only the households' share of the price until the month declares it leaving",
                city.getBuybackUnsettled(), deal.householdPaid() + deal.worldPaid(), 1e-6);   // CD4: no central bank share
        MoneyAudit.Result after = play(city);
        close("the next month declares what the households were paid", city.getBuybackToHouseholds(),
                deal.householdPaid(), 1e-6);   // CD4: their own slices' prices
        close("...and the central bank destroys nothing", cb.getBoughtBack(), 0, 1e-9);   // CD4: it was not paid (D18)
        close("...so nothing is carried any more", city.getBuybackUnsettled(), 0, 1e-9);
        assertTrue("the audit closes on it", Math.abs(after.residual) <= MoneyAudit.tolerance(after.moved()));
        assertTrue("...and M0 moved by exactly the money made, the redemption among it",
                Math.abs((cb.m0() - m0) - (cb.getIssued() - cb.getRetired())) <= .005);
        close("the central bank kept nothing: its gain against face is in the month's profit",
                cb.equity() - cb.getVault() + cb.vaultInNewMoney(), cb.getRemittanceDue() - cb.getLossCarried(), .01);

        /* ================= 6. the save ================= */
        out.println("\n--- 6. save and reload, and every holding is where it was ---");
        ledger.setPolicyRate(ledger.getPolicyRate() - .04);
        // THE THREE HOLDERS CAUSED, each by the dial that places paper with it: the households by their savings set by hand (setSpare) and
        // the deposit rate set to nothing, so the sale's yield is a spread over it and the auction allots them a share; the central bank by
        // its dial held at the share section 5 gave it, so the top of the settle's next month buys that much of the bank's term paper; the
        // bank by being the residual buyer of the sale and the seller of the central bank's step - the dial's .30 of the term paper is under
        // what the bank holds of it.
        setSpare(hb);
        bank.setDepositRate(0);
        cb.setTargetShare(.30);
        quietly(() -> city.handleLongBondLogic(ask, 30, 100 * PriceLevel.FACTOR));
        play(city);                                        // the settle: households take theirs
        play(city);                                        // and the central bank buys at the top of the next
        assertTrue("fixture: the save city's households hold paper", ledger.householdPrincipal() > 0);
        assertTrue("fixture: the save city's central bank holds paper", ledger.centralBankPrincipal() > 0);
        assertTrue("fixture: the save city's bank holds paper", ledger.bankPrincipal() > 0);
        quietly(() -> city.handleLongBondLogic(ask, 10, 100 * PriceLevel.FACTOR));   // and one still owed for
        final Game[] back = new Game[1];
        quietly(() -> {
            city.saveGame(3, "the holders");
            back[0] = ShortSellingCheck.lineOff(new Game(files));
            back[0].quietTheWorldForTheD();   // EP1: the flag is the harness's, not the save's: the twin stands on the live city's world
            back[0].loadGameSave(3);
            // ...AND THE LIVE CITY'S HELD SECTOR HELD IN IT TOO (GW1): a hold is the harness's, not the
            // save's (BusinessInvestment.holdSector(), "not saved"), so the twin stands on the live city's
            // holds as it stands on its world.
            back[0].getBusinessInvestment().holdSector(Sectors.HEAVY_INDUSTRY);
        });
        Game twin = back[0];
        assertTrue("fixture: both cities hold Heavy Industry before the next settle",
                city.getBusinessInvestment().isHeld(Sectors.HEAVY_INDUSTRY)
                        && twin.getBusinessInvestment().isHeld(Sectors.HEAVY_INDUSTRY));
        double[] was = hb.toCellSaveArray(), is = twin.getHouseholdBalance().toCellSaveArray();
        boolean cellsSame = was.length == is.length;
        for (int i = 0; cellsSame && i < was.length; i++) cellsSame = was[i] == is[i];
        assertTrue("every cell's paper, and everything else in the cell, came back exactly", cellsSame);
        boolean paperSame = ledger.getDebt().size() == twin.getDebtManager().getDebt().size();
        for (int i = 0; paperSame && i < ledger.getDebt().size(); i++) {
            Debt a = ledger.getDebt().get(i), b = twin.getDebtManager().getDebt().get(i);
            paperSame = a.householdPrincipal() == b.householdPrincipal()
                    && a.centralBankPrincipal() == b.centralBankPrincipal()
                    && a.getSettleDue() == b.getSettleDue() && a.getIssueYield() == b.getIssueYield()
                    && a.getIssueDiscount() == b.getIssueDiscount() && a.getDiscountLeft() == b.getDiscountLeft()
                    && a.unsettledDiscount() == b.unsettledDiscount();
            for (Debt.Holder h : Debt.Holder.values()) paperSame &= a.discountOf(h) == b.discountOf(h);   // BK2: each holder's own, exactly
        }
        assertTrue("every piece of paper's holders, what it is owed for and its discount came back",
                paperSame);
        close("...the households' paper ratio", twin.getHouseholdBalance().getPaperRatio(), hb.getPaperRatio(), 0);
        close("...the central bank's book", twin.getCentralBank().getPaperHeld(), cb.getPaperHeld(), 0);
        close("...and the bank's unearned discount, re-derived from the paper",
                twin.getBank().getUnearnedDiscount(), bank.getUnearnedDiscount(), 1e-9);
        assertTrue("...and the two books agree in the reloaded city", booksAgree(twin));
        MoneyAudit.Result mine = play(city), theirs = play(twin);
        close("a month on, both settle the paper still owed for the same way",
                twin.getHouseholdsBoughtPaper(), city.getHouseholdsBoughtPaper(), 1e-9);
        close("...and pay the households the same coupons", twin.getCouponsToHouseholds(),
                city.getCouponsToHouseholds(), 1e-9);
        assertTrue("...and both months close", Math.abs(mine.residual) <= MoneyAudit.tolerance(mine.moved())
                && Math.abs(theirs.residual) <= MoneyAudit.tolerance(theirs.moved()));

        /* ================= 7. an old save ================= */
        out.println("\n--- 7. a save from before the holders loads with the bank holding everything ---");
        quietly(() -> city.saveGame(4, "before the holders"));
        com.google.gson.JsonObject json = com.google.gson.JsonParser.parseString(
                Files.readString(files.saveFile(4))).getAsJsonObject();
        // The cell array at the width it had before the paper was appended -
        // CELL_SLOTS_BEFORE_PAPER, the model's own mark. "Two slots shorter",
        // as this read until 0.7.46, was that width while the paper and the
        // bonds were the last two; past 0.7.43's groceries it was a width no
        // build wrote, the cells were refused whole and the households held
        // nothing for that reason - until 0.7.46's slot made it 0.7.45's own
        // width, paper and all.
        com.google.gson.JsonArray keys = json.getAsJsonArray("householdCellKeys");
        com.google.gson.JsonArray cells = json.getAsJsonArray("householdCells");
        assertTrue("fixture: the save carries the cells", keys != null && cells != null);
        int n = keys.size(), slots = (cells.size() - 3) / n;
        assertTrue("fixture: at today's width", slots == HouseholdBalance.CELL_SLOTS);
        com.google.gson.JsonArray shorter = new com.google.gson.JsonArray();
        for (int c = 0; c < n; c++) {
            for (int s = 0; s < HouseholdBalance.CELL_SLOTS_BEFORE_PAPER; s++) shorter.add(cells.get(c * slots + s));
        }
        for (int t = n * slots; t < cells.size(); t++) shorter.add(cells.get(t));
        json.add("householdCells", shorter);
        for (com.google.gson.JsonElement e : json.getAsJsonArray("debts")) {
            com.google.gson.JsonObject d = e.getAsJsonObject();
            // PT1-M4: "worldPrincipal" too - a save from before the holders has no holder of any kind. The list stopped at the
            // three it was written for, and no piece of paper held a world sliver in the fixture until the city that founds
            // with a staffed yard let the auction allot the world a bit (0.1 of the 5,602.5 owed here).
            for (String k : new String[] {"householdPrincipal", "centralBankPrincipal", "firmPrincipal", "worldPrincipal", "settleDue",
                    "issueYield", "issueDiscount", "bankDiscount", "householdDiscount", "centralBankCostDiscount", "firmDiscount",
                    "worldDiscount", "unsettledDiscount"}) d.remove(k);   // BK2: each holder's own discount, six keys in place of the one pool (discountLeft)
        }
        // ...and the sectors' array as it was before their paper was appended (CD2, slice 4).
        com.google.gson.JsonArray sectorsFull = json.getAsJsonArray("outwardInvestment");
        com.google.gson.JsonArray sectorsOld = new com.google.gson.JsonArray();
        for (int i = 0; i < 7 + 3 * Sectors.KEYS.length; i++) sectorsOld.add(sectorsFull.get(i));
        json.add("outwardInvestment", sectorsOld);
        for (String k : new String[] {"qeTargetShare", "householdPaperRatio",
                "buybackToHouseholdsUnsettled", "buybackAbroadUnsettled"}) json.remove(k);
        json.remove("bankHeldBooks");   // RES3: a save from before the holders never had the bank's held books, so the load derives the book rather than restoring the new save's
        // ...and the central bank's array as 0.7.0 wrote it, without the tail.
        com.google.gson.JsonArray cbArray = json.getAsJsonArray("centralBank");
        com.google.gson.JsonArray cbOld = new com.google.gson.JsonArray();
        for (int i = 0; i < 13 + CentralBank.REVENUE_MONTHS; i++) cbOld.add(cbArray.get(i));
        json.add("centralBank", cbOld);
        Files.writeString(files.saveFile(4), json.toString());
        quietly(() -> {
            back[0] = ShortSellingCheck.lineOff(new Game(files));
            back[0].quietTheWorldForTheD();   // EP1: the flag is the harness's, not the save's: the twin stands on the live city's world
            back[0].loadGameSave(4);
        });
        Game old = back[0];
        assertTrue("it loads", old.getLoadFailure() == null && old.getMonth() > 1);
        close("the households hold none of the city's paper", old.getHouseholdBalance().totalPaper(), 0, 0);
        close("...nor the central bank", old.getDebtManager().centralBankPrincipal(), 0, 0);
        close("...so the bank holds everything", old.getDebtManager().bankPrincipal(),
                old.getDebtManager().getDomesticPrincipal(), 1e-9);
        close("...and its book says so", old.getBank().getCityBook(), old.getDebtManager().getDomesticPrincipal(), 1e-6);
        close("the dial reads nothing", old.getCentralBank().getTargetShare(), 0, 0);
        int brokenBefore = brokenMonths;
        for (int i = 0; i < 3; i++) play(old);
        assertTrue("...and it runs, the audit closing every month", brokenMonths == brokenBefore);
        assertTrue("...with the two books agreeing", booksAgree(old));

        /* ================= 8. a dollar bond bought back ================= */
        out.println("\n--- 8. a dollar bond bought back is money leaving the country ---");
        quietly(() -> city.handleForeignLogic("Term", ask, 20, 100 * PriceLevel.FACTOR, false));
        Debt dollars = null;
        for (Debt d : ledger.getDebt()) if (d.isForeign()) dollars = d;
        assertTrue("fixture: the treasury sold a twenty-year dollar bond", dollars != null);
        play(city);
        assertTrue("fixture: ...still owed a month on", ledger.getDebt().contains(dollars));
        city.setCashForTest(city.getCash() + 2 * ledger.getForeignPrincipal());
        double dollarPrice = city.quoteRepurchase(dollars);
        double cashBefore = city.getCash(), bankCash8 = bank.getCash(), sBefore8 = savings(city);
        double carried = city.getBuybackUnsettled();
        double paid8 = city.repurchaseDebt(dollars);
        close("fixture: bought back at the quoted price", paid8, dollarPrice, 1e-9);
        assertTrue("fixture: ...which cost something", paid8 > 0);
        close("the treasury paid it", cashBefore - city.getCash(), dollarPrice, 1e-6);
        close("...and owes the world nothing on it", ledger.getForeignPrincipal(), 0, 1e-9);
        close("none of the price went to the bank", bank.getCash() - bankCash8, 0, 0);
        close("...nor to the households", savings(city) - sBefore8, 0, 0);
        close("the treasury's pool carries it until the month declares it",
                city.getBuybackUnsettled() - carried, dollarPrice, 1e-6);
        MoneyAudit.Result abroad = play(city);
        close("the next month declares the whole price leaving the country", city.getBuybackAbroad(),
                dollarPrice, 1e-6);
        close("...so nothing is carried any more", city.getBuybackUnsettled(), 0, 1e-9);
        assertTrue("the audit closes on it", Math.abs(abroad.residual) <= MoneyAudit.tolerance(abroad.moved()));

        theWholeBook();
        theBusinesses();
        theWorld();
        theReopening();
        theDiscountReleased();
        theHoldingFloor();
        theEachHoldersOwn();
        theBook();

        assertTrue(String.format("every month this harness played closed the audit (%d)",
                closedMonths + brokenMonths), brokenMonths == 0);

        out.println(fails == 0 ? "\nAll checks passed." : "\n" + fails + " FAILED");
        System.exit(fails);
    }

    /* ================= 9. the whole of the paper (0.7.15) ================= */

    /** The one piece of term paper a city holds, or null. */
    static Debt termPiece(DebtManager ledger) {
        Debt found = null;
        for (Debt d : ledger.getDebt()) if (DebtManager.isTermPaper(d)) found = d;
        return found;
    }

    /**
     * One piece's book, holder by holder (HT1-H2): the bank, the households (what they hold to hand), the estates' custody, the
     * central bank, the businesses and the world. A month's face moves between them and nowhere else while nothing falls due.
     */
    record Book(double bank, double households, double custody, double centralBank, double firms, double world) {
        static Book of(Debt d) {
            return new Book(d.bankPrincipal(), d.householdPrincipal(), d.custodyReservedFace(), d.centralBankPrincipal(),
                    d.firmPrincipal(), d.worldPrincipal());
        }

        /**
         * What the bank's desk bought from the households in the month from this book to {@code after}, the step's {@code fromBank}
         * and {@code fromHouseholds} taken at its top: the bank's face past what the step left it, less what the world and the
         * businesses sold it.
         */
        double householdsToTheDesk(Book after, double fromBank) {
            return after.bank - (bank - fromBank) - (world - after.world) - (firms - after.firms);
        }
    }

    static void theWholeBook() throws Exception {
        out.println("\n--- 9. the dial at the whole of the paper buys the households' once the bank's is gone ---");
        GameFiles files = GameFiles.scratch("holderscheck-whole");
        Game city = ShortSellingCheck.lineOff(new Game(files));
        // The world this section is written against: the constant world rate (XR4). Its premise is the split of the issue between the households and
        // the bank - the households must hold more than the step that comes off them once the bank's paper is gone, which takes the bank's share to
        // under half, and under the old world the households took 51.5% of it. Under the Fed's rate (2.25% at month 60 on the default path) their bid
        // is 49.0%: the bank is gone in three steps, the fourth takes the households' last and a little of the businesses' and the world's, and
        // there is no middle to save in. A fact of the world's price of money, not of the dial at the whole of the paper; quieted as BondCheck's town
        // is, its premise unmoved. (The world's own paper has its section, theWorld().)
        city.quietTheWorldForTheD();
        quietly(() -> {
            city.run();
            // THE DEFAULTS PUT BACK IN THE FIXTURE (R0, a fixture condition; OP1): see main(). Until OP1 a 1900 town's households sold the desk a
            // sliver of paper in the months watched and the bank's holding did not clear in the steps this section counts; every lever is open
            // from the founding since, and the defaults are put back before a month.
            city.getEconomyManager().getTaxPolicy().reset();
            // The treasury and the ground it was written against (0.7.17): see main().
            city.setCashForTest(Founding.WEALTHY_CASH);
            city.getLandManager().setOwnedSqFt(city.getLandManager().getOwnedSqFt() + 50_000_000L);
            city.getForeignAccounts().pinRate(1.0);
            /*
             * ...AND ITS BUILDERS HELD TO THE FOUR DEPOTS IT WAS FOUNDED WITH
             * (0.7.130, batch T1-C): the section is about the paper, not the
             * builders (BusinessInvestment.holdSector(), "a harness names the
             * sectors its question is not about"). Since a depot the crews'
             * rule would starve is built first (BuildingManager, THE BUILDERS'
             * OWN DEPOTS FIRST) the founding four opened sooner, the builders
             * had ordered six more by the bond's month, the town grew to 1,801
             * people from 1,053, and in the months watched households short of money
             * sold the desk paper - the bank held some again after the central
             * bank had cleared it, and the step took the households' last with
             * it, so the middle never came. Held, the builders order nothing,
             * as they ordered nothing here before (their founding depots on
             * site held them "already building" all sixty months).
             */
            city.getBusinessInvestment().holdSector(Sectors.CONSTRUCTION);
            city.getBusinessInvestment().holdSector(Sectors.HEAVY_INDUSTRY);   // EP1: see main(), where the town is built first
            // ...AND EVERY OTHER SECTOR HELD, SO THE HOUSEHOLDS' PURSE IS STILL THERE AT THE SETTLE (GW1).
            // DQ1 tried it free (2026-11-16): the two-step clearing's fixture was not reached and its laws skipped. Held.
            for (String key : Sectors.KEYS) city.getBusinessInvestment().holdSector(key);
            city.buildStack(template(city, "Gravel Road"), 6, true);
            city.buildStack(template(city, "House"), 300, false);
            city.buildStack(template(city, "Convenience Store"), 6, false);
            city.buildStack(template(city, "Industrial Bakery"), 2, false);
            city.buildStack(template(city, "Construction Depot"), 4, false);
            city.buildStack(template(city, "Coal Power Plant"), 1, false);
            city.buildStack(template(city, "Commercial Bank"), 1, false);
            city.simulateMonths(60);
            /*
             * ...AND NOBODY LEAVING WHILE IT IS WATCHED, RE-CAUSED (0.7.19). A
             * household that leaves sells its city paper to the bank's desk on
             * the way out (HouseholdBalance, THE CITY'S PAPER IS SOLD ON THE
             * WAY OUT), which puts paper back on the bank's book after the
             * central bank has taken it, and moves the households' face by
             * more than the central bank's step. Since 0.7.19 this town has a
             * pay tier in decline through months 60 to 68 - its diploma
             * workers leaving a fraction a month (Migration's decline rule) -
             * and in the section's second month they sold the desk $8.6k of
             * face: the bank ended that month holding paper the central bank
             * had already cleared from it, and every later month was one step
             * out. So the town is played on until no tier is in decline before
             * the bond is written, as the town the section was written against
             * was.
             */
            for (int i = 0; i < 36 && city.getMigration().getLastDecliningShare() > 0; i++) city.simulateMonths(1);
        });
        // Nobody leaves while the paper is watched: a leaver sells its paper to the bank's desk on the way out, and there is no setter that
        // pins a town's departures, so the town is played on (up to the bound above) until no tier is in decline, and it FAILS as a fixture
        // if the bound passes with a tier still in decline. The months watched below assert the effect itself, each one.
        assertTrue("fixture: no pay tier in the town is in decline, so nobody leaves while the paper is watched",
                city.getMigration().getLastDecliningShare() == 0);
        HouseholdBalance hb = city.getHouseholdBalance();
        DebtManager ledger = city.getDebtManager();
        Bank bank = city.getBank();
        CentralBank cb = city.getCentralBank();
        // One and seven tenths of what the households can pay into one issue (CD2, D32; ASH4-A): they bid a fifth of the issue for
        // each point over the deposit rate and are limited by the share of their purse one issue takes (Auction.MAX_SPARE_IN_ONE_ISSUE),
        // not by half the issue as they were, so they take that share - about 59% of this issue - and the bank the rest.
        // The purse is set by hand (setSpare), the businesses' tills emptied so none of them bids, and the deposit rate named: what the
        // households hold is the purse, not what the 60 months left them, and the bank holds the rest.
        final double savers = .005;
        setSpare(hb);
        for (String key : Sectors.KEYS) city.getEconomyManager().setSectorCash(key, 0);
        double purse = hb.spareForPaper();
        double inOneIssue = purse * Auction.MAX_SPARE_IN_ONE_ISSUE;
        double ask = Math.max(100 * PriceLevel.FACTOR, inOneIssue * 1.7);
        quietly(() -> {
            bank.setDepositRate(savers);
            city.handleLongBondLogic(ask, 20, 100 * PriceLevel.FACTOR);
        });
        play(city);                                        // the settle: the households take their share
        Debt bond = termPiece(ledger);
        assertTrue("fixture: the whole-book city issued its twenty-year bond", bond != null);
        if (bond == null) return;   // the fixture failed (counted above): nothing below can be read
        cb.setTargetShare(1.0);
        close("the dial takes 100%, MAX_QE_SHARE", cb.getTargetShare(), CentralBank.MAX_QE_SHARE, 0);
        assertTrue("the newly settled bond owes no settle and the central bank has bought none yet",
                bond.getSettleDue() == 0 && bond.centralBankPrincipal() == 0);
        double face = bond.getOustandingPrincipal();
        assertTrue("fixture: one twenty-year bond, the households holding part and the bank the rest",
                bond.householdPrincipal() > 0 && bond.bankPrincipal() > 0);
        // The mix is the purse's and the dial's rule, each from both sides against the model's own constants: the households' bid at the
        // issue's yield (HOUSEHOLD_PAPER_APPETITE per unit over the deposit rate) is wider than the share of their purse one issue takes,
        // so that share binds; the ask is 1.7 of it, so the households hold 1/1.7 of the cash raised, more than half; and the bank, under
        // half, is cleared by two of the central bank's steps (QE_SPEED of the whole term paper each, the dial being the whole of it).
        assertTrue("fixture: the households' bid at the issue's yield is wider than the share of their purse one issue takes, so it binds",
                HouseholdBalance.HOUSEHOLD_PAPER_APPETITE * (bond.getIssueYield() - savers) * face > inOneIssue);
        assertTrue("fixture: ...the households the larger part, the bank under half the issue, so the bank's paper clears in two steps",
                bond.householdPrincipal() > bond.bankPrincipal() && bond.bankPrincipal() < face / 2
                        && bond.bankPrincipal() < 2 * cb.stepFor(ledger.termPrincipal()));
        // HT1-H2: the purse is no longer set again here. Its second setting was to keep anyone from running short in the months
        // watched, which only hid the desk's real sales and never stopped them; the households keep what the settle left them.
        out.printf("   at m%d the households hold $%,.2fk of $%,.2fk, the bank $%,.2fk%n",
                city.getMonth(), bond.householdPrincipal(), face, bond.bankPrincipal());

        /*
         * THE DESK IS NEVER QUIET, AND THE LAW IS READ WITH IT (HT1-H2, 2026-12-02). Until HT1-H2 this section's fixture asked
         * that in the months watched no household left and none sold the bank's desk any paper, and read "the bank's paper is
         * gone" as a bank holding none at a month's end. No town of households can give it. A cell whose spending runs past
         * what its income leaves covers the gap from its savings, less a lognormal shortfall it sells the desk from its paper
         * (Household.java, the shopping gap's draw, CellSpread), and that shortfall is zero only when the gap is under about
         * 1e-24 of the savings. Orphans, the jobless past their insurance and the owners' families have no disposable income,
         * so they run a gap every month; estates pass paper to orphans by headcount; leavers sell on the way out. On HO1's
         * main the desk bought 0.194, 0.208 and 0.147 in m63-65 and departures took 0.082 to 0.096 a month, so the bank
         * held a sliver at every month's end and was cleared only when the central bank held it all: no household step, no
         * middle to save in. Reality is the same: households and dealers go on trading while a central bank buys (the Fed's
         * purchases of March-June 2020, the Bank of Canada's GBPP of 2020-21). So the law is read at the month's top, where
         * the operation stands (Game.openMarketOperation(), before the households' month): the month the step passes the
         * bank's holding, the central bank takes all of it, at its market value, before any household's, and what the bank
         * holds after is only what the desk bought from the households after the step. The households' step is exact with
         * the desk's purchases counted, and the sales themselves are asserted, with their figures.
         */
        boolean bankFirst = true, deskSold = true, tookAll = false, paidAll = false, keptOnlyTheDesk = false;
        double paidTheBank = 0, owedTheBank = 0;
        int months = 0;
        while (!tookAll && months < 8) {
            double term = ledger.termPrincipal();
            Book before = Book.of(bond);
            double bankBefore = before.bank(), step = cb.stepFor(term);
            double move = Math.min(step, cb.getTargetShare() * term - cb.getPaperHeld());
            // The month the step passes the bank's holding: the operation will take all of it, at the market value its top strikes.
            boolean passes = move >= bankBefore;
            if (passes) {
                city.strikeTheCurve();   // the expectations the top will strike first (CD1)
                owedTheBank = ledger.marketValue(bond) * bankBefore / bond.getOustandingPrincipal();
            }
            play(city);
            months++;
            out.printf("   m%d: households sold the desk %.12g of paper; departures took %.12g; bank face %.12g, household face %.12g%n",
                    city.getMonth(), bank.getPaperBoughtFromHouseholds(), hb.getTakenAway(), bond.bankPrincipal(), bond.householdPrincipal());
            deskSold &= bank.getPaperBoughtFromHouseholds() > 0;
            // The dial's rule, month by month: the bank's paper is sold first, and the households' bought only once it has none left.
            bankFirst &= bankBefore >= step ? cb.getBoughtFromHouseholds() == 0 : cb.getBoughtFromHouseholds() > 0;
            if (passes) {
                tookAll = true;
                paidTheBank = cb.getBoughtFromBank();
                paidAll = Math.abs(paidTheBank - owedTheBank) <= 1e-6;
                // What the households lost past the step's part of them and what their estates put in custody is what the desk bought
                // from them after the step, read from the bank's side: all the bank holds but what the world and the businesses sold it.
                Book after = Book.of(bond);
                double toTheDesk = before.householdsToTheDesk(after, bankBefore);
                out.printf("   m%d: the step %.12g took the bank's %.12g; then the desk bought %.12g of face from the households, %.12g from the world"
                                + " and %.12g from the businesses; %.12g went into the estates' custody%n", city.getMonth(), move, bankBefore, toTheDesk,
                        before.world() - after.world(), before.firms() - after.firms(), after.custody() - before.custody());
                keptOnlyTheDesk = toTheDesk > 0 && Math.abs(before.households() - after.households() - (after.custody() - before.custody())
                        - toTheDesk - (move - bankBefore)) <= 1e-9 * face;
            }
        }
        out.printf("   the step passed the bank's holding in %d month(s), paying it %.12g for paper worth %.12g; the central bank holds %.1f%% of the term paper%n",
                months, paidTheBank, owedTheBank, ledger.centralBankShareOfTerm() * 100);
        assertTrue("fixture: in those months households sold the bank's desk paper, short of money or leaving, as they do while a central bank buys",
                deskSold);
        assertTrue("while the bank has term paper to sell, it is all the central bank buys", bankFirst);
        assertTrue("...until the step passes the bank's holding: it took all of it at the month's top, paid at its market value, short of the whole",
                tookAll && paidAll && ledger.centralBankShareOfTerm() < 1);
        assertTrue("...and the households lost to it only the step's rest, what they sold the desk after it and their estates' custody", keptOnlyTheDesk);

        // A month the step comes from the households, past the sliver the desk bought last month, struck at the market value the
        // operation will see at the top of the month.
        double term = ledger.termPrincipal();
        double heldBefore = cb.getPaperHeld();
        double move = Math.min(cb.stepFor(term), cb.getTargetShare() * term - heldBefore);
        double bankBefore = bond.bankPrincipal();
        double fromBank = Math.min(move, bankBefore);
        double fromHouseholds = Math.min(move - fromBank, bond.householdPrincipal());
        city.strikeTheCurve();   // the expectations the top will strike first (CD1)
        double expectedPrice = ledger.marketValue(bond) * fromHouseholds / bond.getOustandingPrincipal();
        Book before = Book.of(bond);
        double hhBefore = before.households(), cellsBefore = hb.totalPaper();
        double m0Before = cb.m0(), discountBefore = cb.getPaperDiscount();
        MoneyAudit.Result r = play(city);
        // What the desk bought from the households after the step, from the bank's side, and what their estates put in custody.
        Book after = Book.of(bond);
        double toTheDesk = before.householdsToTheDesk(after, fromBank), intoCustody = after.custody() - before.custody();
        out.printf("   m%d: the step %.12g, %.12g of it the bank's; households sold the desk %.12g of paper (%.12g of face), the world %.12g"
                        + " and the businesses %.12g of face; %.12g went into the estates' custody; departures took %.12g%n",
                city.getMonth(), move, fromBank, bank.getPaperBoughtFromHouseholds(), toTheDesk, before.world() - after.world(),
                before.firms() - after.firms(), intoCustody, hb.getTakenAway());
        assertTrue("fixture: that month too the households sold the desk paper, after the step",
                bank.getPaperBoughtFromHouseholds() > 0 && toTheDesk > 0);
        assertTrue("fixture: ...and the step came from the households", fromHouseholds > 0);
        assertTrue("fixture: ...the households' holding covering the step, so nothing was asked of the businesses or the world",
                Math.abs(move - fromBank - fromHouseholds) <= 1e-9 * face);
        close("the central bank took the rest of its step off the households' face, the desk and their estates' custody the rest",
                hhBefore - bond.householdPrincipal() - intoCustody - toTheDesk, fromHouseholds, 1e-6);
        close("...the cells' paper by the same, pro rata", cellsBefore - hb.totalPaper() - intoCustody - toTheDesk, fromHouseholds, 1e-6);
        close("...onto its own book, at face", cb.getPaperHeld() - heldBefore, fromBank + fromHouseholds, 1e-6);
        close("it paid them the curve's market value", cb.getBoughtFromHouseholds(), expectedPrice, 1e-6);
        // CBAC1: at its cost, its paper at amortised cost: nothing booked the month it buys, the premium or discount its own.
        close("...nothing booked for it: no gain or loss on paper", cb.getPaperGains(), 0, 1e-6);
        close("...its own discount the face less what it paid, less the month's step", cb.getPaperDiscount() - discountBefore,
                fromBank + fromHouseholds - cb.getBoughtPaper() - cb.getPaperAccreted(), 1e-6);
        assertTrue("the money it made for them is declared: the audit closes",
                Math.abs(r.residual) <= MoneyAudit.tolerance(r.moved()));
        assertTrue("...and M0 moved by exactly the money made, the audit's MONEY lines the same",
                Math.abs((cb.m0() - m0Before) - (cb.getIssued() - cb.getRetired())) <= .005
                        && Math.abs(r.moneyMade() - (cb.getIssued() - cb.getRetired())) <= .005);
        assertTrue("...and the two books of the households' paper agree", booksAgree(city));

        // ...and a save and load in the middle: the dial, the holdings, the pace.
        assertTrue("fixture: in the middle - the households still hold some",
                bond.householdPrincipal() > 0 && ledger.centralBankShareOfTerm() < 1);
        final Game[] back = new Game[1];
        quietly(() -> {
            city.saveGame(5, "the whole book");
            back[0] = ShortSellingCheck.lineOff(new Game(files));
            back[0].quietTheWorldForTheD();   // EP1: the flag is the harness's, not the save's: the twin stands on the live city's world
            back[0].loadGameSave(5);
        });
        Game twin = back[0];
        CentralBank cb2 = twin.getCentralBank();
        Debt bond2 = termPiece(twin.getDebtManager());
        close("through a save: the dial at 100%, not held at the old half", cb2.getTargetShare(), 1.0, 0);
        close("...the book at face", cb2.getPaperHeld(), cb.getPaperHeld(), 0);
        close("...what it has paid the households since founding", cb2.getBoughtFromHouseholdsLifetime(),
                cb.getBoughtFromHouseholdsLifetime(), 0);
        assertTrue("...the paper's holders, piece by piece",
                bond2.householdPrincipal() == bond.householdPrincipal()
                        && bond2.centralBankPrincipal() == bond.centralBankPrincipal());
        double[] was = hb.toCellSaveArray(), is = twin.getHouseholdBalance().toCellSaveArray();
        boolean cellsSame = was.length == is.length;
        for (int i = 0; cellsSame && i < was.length; i++) cellsSame = was[i] == is[i];
        assertTrue("...and every cell's paper", cellsSame);
        close("...so it steps at the same pace", cb2.stepFor(twin.getDebtManager().termPrincipal()),
                cb.stepFor(term), 1e-9);
        play(city);
        play(twin);
        close("a month on, both cities buy the same from the households",
                cb2.getBoughtFromHouseholds(), cb.getBoughtFromHouseholds(), 1e-9);
        close("...and hold the same", cb2.getPaperHeld(), cb.getPaperHeld(), 1e-9);

        for (int m = 0; m < 4 && ledger.centralBankShareOfTerm() < 1 - 1e-12; m++) play(city);
        close("the dial is reached: it holds all of the term paper", ledger.centralBankShareOfTerm(), 1, 1e-12);
        close("...the households none of it", bond.householdPrincipal(), 0, 1e-9);
        out.printf("   m%d: the central bank holds $%,.2fk, paid the households $%,.2fk for theirs; the floor %.3f%%,"
                        + " the policy rate %.3f%%, the bank's floor %.3f%%%n", city.getMonth(), cb.getPaperHeld(),
                cb.getBoughtFromHouseholdsLifetime(), ledger.floorRate() * 100, ledger.getPolicyRate() * 100,
                ledger.bankFloorRate() * 100);
    }

    /* ================= 10. the businesses (CD2, slice 4, D33) ================= */

    /** The two books of the businesses' paper agree: the sectors', and the paper's. */
    static boolean firmsAgree(Game g) {
        double sectors = g.getOutwardInvestment().totalPaper();
        double paper = g.getDebtManager().firmPrincipal();
        return Math.abs(sectors - paper) <= 1e-9 * Math.max(1, paper);
    }

    /** The domestic piece on the books that was not there before. */
    static Debt newPiece(DebtManager ledger, java.util.List<Debt> before) {
        Debt found = null;
        for (Debt d : ledger.getDebt()) if (!d.isForeign() && !before.contains(d)) found = d;
        return found;
    }

    /** Every sector's till, in Sectors.KEYS order. */
    static double[] tills(Game g) {
        double[] t = new double[Sectors.KEYS.length];
        for (int i = 0; i < t.length; i++) t[i] = g.getEconomyManager().getSectorCash(Sectors.KEYS[i]);
        return t;
    }

    /** Every sector's paper, in Sectors.KEYS order. */
    static double[] holdings(Game g) {
        double[] h = new double[Sectors.KEYS.length];
        for (int i = 0; i < h.length; i++) h[i] = g.getOutwardInvestment().paperOf(Sectors.KEYS[i]);
        return h;
    }

    /** True when these sectors' cash flow statements explain their tills to the cent this month (SectorBooks.SectorMonth.unexplained()). */
    static boolean booksExplain(Game g, java.util.List<String> sectors) {
        boolean ok = true;
        for (String k : sectors) {
            SectorBooks.SectorMonth m = g.getSectorBooks().get(k);
            ok &= Math.abs(m.unexplained()) <= MoneyAudit.tolerance(1e-6, m.unexplainedScale());
        }
        return ok;
    }

    /** One close() with the tolerance a part in a billion of the figure, or a cent. */
    static void near(String label, double actual, double expected) {
        close(label, actual, expected, Math.max(1e-6, 1e-9 * Math.abs(expected)));
    }

    static void theBusinesses() throws Exception {
        out.println("\n--- 10. the businesses are a holder: they buy at the settle, are paid, sell, and the books agree ---");
        GameFiles files = GameFiles.scratch("holderscheck-firms");
        Game city = ShortSellingCheck.lineOff(new Game(files));
        city.quietTheWorldForTheD();   // EP1: the constant world rate, see main()
        quietly(() -> {
            city.run();
            // THE DEFAULTS PUT BACK IN THE FIXTURE (R0, a fixture condition; OP1): see main(). Until OP1 in a 1900 town the businesses took none
            // of a two-year bond at the settle; every lever is open from the founding since, and the defaults are put back before a month has
            // run.
            city.getEconomyManager().getTaxPolicy().reset();
            // The treasury, the ground and the held builders the other sections were written against (see main(), theWholeBook()).
            city.setCashForTest(Founding.WEALTHY_CASH);
            city.getLandManager().setOwnedSqFt(city.getLandManager().getOwnedSqFt() + 50_000_000L);
            city.getForeignAccounts().pinRate(1.0);
            city.getBusinessInvestment().holdSector(Sectors.CONSTRUCTION);
            city.getBusinessInvestment().holdSector(Sectors.HEAVY_INDUSTRY);   // EP1: see main(), where the town is built first
            city.buildStack(template(city, "Gravel Road"), 6, true);
            city.buildStack(template(city, "House"), 300, false);
            city.buildStack(template(city, "Convenience Store"), 6, false);
            city.buildStack(template(city, "Industrial Bakery"), 2, false);
            city.buildStack(template(city, "Construction Depot"), 4, false);
            city.buildStack(template(city, "Coal Power Plant"), 1, false);
            city.buildStack(template(city, "Commercial Bank"), 1, false);
            city.simulateMonths(60);
            for (int i = 0; i < 36 && city.getMigration().getLastDecliningShare() > 0; i++) city.simulateMonths(1);
        });
        HouseholdBalance hb = city.getHouseholdBalance();
        DebtManager ledger = city.getDebtManager();
        Bank bank = city.getBank();
        CentralBank cb = city.getCentralBank();
        EconomyManager econ = city.getEconomyManager();
        OutwardInvestment outward = city.getOutwardInvestment();
        ForeignAccounts fx = city.getForeignAccounts();
        final String[] keys = Sectors.KEYS;
        final int n = keys.length;
        // Three times what the households can pay: they bid first and in full up to their purse (D32), so only
        // an issue past it leaves the businesses, the bank and the world anything to be allotted.
        final double ask = Math.max(100 * PriceLevel.FACTOR, hb.spareForPaper() * 3);

        // The businesses with idle money: the first three sectors that owe nothing, each given a till worth
        // a hundred issues, so the businesses are a bidder at the auction and not a rounding.
        final java.util.List<String> idle = new java.util.ArrayList<>();
        for (String k : keys) if (idle.size() < 3 && econ.getBusinessDebtManager().getPrincipal(k) <= 0) idle.add(k);
        assertTrue("fixture: three sectors that owe nothing", idle.size() == 3);
        final double till = 100 * ask;
        Runnable fill = () -> { for (String k : idle) econ.setSectorCash(k, till); };
        fill.run();
        assertTrue("fixture: their idle money is what the auction counts of the businesses",
                outward.idleWealth(econ) >= 3 * till * .99);
        assertTrue("fixture: and they hold none of the city's paper yet", outward.totalPaper() == 0 && ledger.firmPrincipal() == 0);

        /* ---- the settle ---- */
        out.println("   -- the settle: each sector pays out of its till, in proportion to its own bid");
        java.util.List<Debt> had = new java.util.ArrayList<>(ledger.getDebt());
        quietly(() -> city.handleLongBondLogic(ask, 20, 100 * PriceLevel.FACTOR));
        final Debt bond = newPiece(ledger, had);
        assertTrue("fixture: the treasury sold a twenty-year bond between the presses", bond != null);
        double received = bond.getSettleDue(), face = bond.getOustandingPrincipal();
        double allotFace = bond.allotFirmsFace(), allotCash = bond.allotFirmsCash();
        out.printf("   it raised $%,.2fk on $%,.0fk of face at %.3f%%; the auction allotted the businesses $%,.2fk of face for $%,.2fk%n",
                received, face, bond.getIssueYield() * 100, allotFace, allotCash);
        assertTrue("fixture: the stop is over what the world pays, so the businesses' rule bids",
                bond.getIssueYield() > DebtManager.WORLD_BASE_RATE);
        assertTrue("fixture: the auction filled the businesses", allotFace > 0 && allotCash > 0);
        near("...for the issue's price: their cash over their face is what the issue raised over its face",
                allotCash / allotFace, received / face);
        close("they hold none of it until the settle", bond.firmPrincipal(), 0, 0);
        // FS14: cause that every till that bids can pay its share. A sector's share of the allotment is its weight, at most one, of
        // allotCash, so a till of the whole allotment pays any share the settle can give it whatever the weights come to; the sectors that
        // bid (a till over what a sector may hold it at, nothing owed: the model's own bidOf) are raised to it by hand, between the
        // presses. The others bid nothing (a weight of 0 owes nothing) and are left as the city has them.
        for (String k : keys) {
            if (outward.bidOf(k, bond.getIssueYield(), bank.depositRate(), DebtManager.WORLD_BASE_RATE, econ) > 0) {
                econ.setSectorCash(k, Math.max(econ.getSectorCash(k), allotCash));
            }
        }

        final double[] before = new double[n], atSettle = new double[n], held = new double[n], weight = new double[n];
        final double[] seen = new double[1];     // the piece's businesses' share, once the settle has run
        city.settleProbeForTest = after -> {
            if (!after) {
                for (int i = 0; i < n; i++) before[i] = econ.getSectorCash(keys[i]);
                System.arraycopy(outward.allotmentWeights(bond.getIssueYield(), bank.depositRate(),
                        DebtManager.WORLD_BASE_RATE, econ), 0, weight, 0, n);
            } else {
                for (int i = 0; i < n; i++) { atSettle[i] = econ.getSectorCash(keys[i]); held[i] = outward.paperOf(keys[i]); }
                seen[0] = bond.firmPrincipal();
            }
        };
        MoneyAudit.Result settled = play(city);
        city.settleProbeForTest = null;
        double sumW = 0, paidSum = 0;
        boolean paidEach = true, holdsEach = true, couldPay = true;
        for (int i = 0; i < n; i++) {
            sumW += weight[i];
            double paid = before[i] - atSettle[i];
            paidSum += paid;
            couldPay &= !(weight[i] > 0) || before[i] >= allotCash * weight[i];   // a weight of 0 owes nothing, whatever its till holds
            paidEach &= Math.abs(paid - allotCash * weight[i]) <= 1e-6 * Math.max(1, allotCash);
            holdsEach &= Math.abs(held[i] - allotFace * weight[i]) <= 1e-6 * Math.max(1, allotFace);
        }
        out.printf("   the businesses paid $%,.2fk; the three with idle money paid %.1f%% of it%n", paidSum,
                100 * (weight[java.util.Arrays.asList(keys).indexOf(idle.get(0))]
                        + weight[java.util.Arrays.asList(keys).indexOf(idle.get(1))]
                        + weight[java.util.Arrays.asList(keys).indexOf(idle.get(2))]));
        close("fixture: the sectors' shares of the allotment are their bids over all the bids, and sum to one", sumW, 1, 1e-9);
        assertTrue("fixture: every till could pay its share, so nothing was cut", couldPay);
        assertTrue("each sector paid its share of what the auction allotted the businesses, out of its till", paidEach);
        assertTrue("...and holds the face that cash buys, in the same shares", holdsEach);
        near("together they paid exactly what the auction allotted them", paidSum, allotCash);
        near("...and the month's figure is the same", city.getFirmsBoughtPaper(), allotCash);
        near("the paper's businesses' share is the face they were allotted", seen[0], allotFace);
        assertTrue("...and it is the sectors' paper summed", firmsAgree(city));
        near("...and they sold none of it in the month they bought it: the paper pays more than the world does, and"
                + " is read at its own yield", outward.totalPaper(), allotFace);
        near("the bank paid exactly the rest, after the world as well", city.getCityPaperSettled(),
                received - city.getHouseholdsBoughtPaper() - city.getFirmsBoughtPaper() - city.getWorldBoughtPaper());
        close("...and holds exactly the rest of the face", bond.bankPrincipal(),
                face - bond.householdPrincipal() - bond.firmPrincipal() - bond.worldPrincipal(), 1e-9 * face);
        assertTrue("the audit closed on the settle month: a till paying the bank is a pool paying a pool",
                Math.abs(settled.residual) <= MoneyAudit.tolerance(settled.moved()));

        /* ---- the coupon ---- */
        out.println("   -- the coupon reaches the tills, and the principal and a buyback do too");
        // WG2, 2026-11-10: NO HOLDER SELLS TO PAY ITS WAY IN THE COUPON MONTH.
        for (String k : keys) if (!idle.contains(k) && outward.paperOf(k) > 0) econ.setSectorCash(k, Math.max(econ.getSectorCash(k), till));
        final double heldGoingIn = outward.totalPaper();
        double expected = 0;
        for (Debt d : ledger.getDebt()) {
            double owed = d.getOustandingPrincipal();
            if (!d.isForeign() && owed > 0) expected += d.getMonthlyInterestExpense() * d.firmPrincipal() / owed;
        }
        assertTrue("fixture: the businesses hold paper that pays a coupon", expected > 0);
        MoneyAudit.Result couponMonth = play(city);
        near("fixture: the businesses held all of their paper through the month, none sold to pay its way", outward.totalPaper(), heldGoingIn);
        near("the businesses were paid their share of the month's coupon", city.getCouponsToFirms(), expected);
        assertTrue("...and the audit closes: the treasury paid the tills", Math.abs(couponMonth.residual)
                <= MoneyAudit.tolerance(couponMonth.moved()));
        assertTrue("the two books still agree", firmsAgree(city));
        boolean paperCoupons = true;
        for (String k : idle) paperCoupons &= city.getSectorBooks().get(k).bondCoupons() >= outward.getPaperCouponsThisMonth(k)
                && outward.getPaperCouponsThisMonth(k) > 0;
        assertTrue("each sector's books carry its coupon on the city's paper among the coupons on the bonds it holds", paperCoupons);
        assertTrue("...and explain every cent of its till: the paper is a bond it holds, bought, paid and sold like the others",
                booksExplain(city, idle));

        // The split among the sectors, on a copy of their books (the live ones are held to the paper, so
        // these arithmetic checks are made on a twin; the tills are the city's, the money between two months).
        OutwardInvestment copy = new OutwardInvestment();
        copy.restore(outward.toSaveArray());
        double total = copy.totalPaper();
        double[] tl = tills(city), cp = holdings(city);
        copy.creditPaperCoupon(1000, econ);
        boolean couponSplit = true;
        double[] tl1 = tills(city);
        for (int i = 0; i < n; i++) couponSplit &= Math.abs((tl1[i] - tl[i]) - 1000 * cp[i] / total) <= 1e-9 * 1000;
        assertTrue("a coupon reaches each sector's till in proportion to the paper it holds", couponSplit);
        double x = total / 4;
        copy.creditPaperPrincipal(x, econ);
        double[] tl2 = tills(city);
        boolean principalSplit = true, paperDown = true;
        for (int i = 0; i < n; i++) {
            principalSplit &= Math.abs((tl2[i] - tl1[i]) - x * cp[i] / total) <= 1e-9 * x;
            paperDown &= Math.abs((cp[i] - copy.paperOf(keys[i])) - x * cp[i] / total) <= 1e-9 * x;
        }
        assertTrue("principal reaches the tills in the same proportion", principalSplit);
        assertTrue("...with each sector's paper down by the same", paperDown);
        close("...so the paper is down by exactly the principal", total - copy.totalPaper(), x, 1e-9 * x);

        /* ---- a till caps what its sector pays ---- */
        out.println("   -- a till caps what its sector pays, and the bank takes the rest");
        fill.run();
        had = new java.util.ArrayList<>(ledger.getDebt());
        quietly(() -> city.handleLongBondLogic(ask, 30, 100 * PriceLevel.FACTOR));
        final Debt bond2 = newPiece(ledger, had);
        assertTrue("fixture: the treasury sold a thirty-year bond", bond2 != null);
        double received2 = bond2.getSettleDue(), face2 = bond2.getOustandingPrincipal();
        double allotFace2 = bond2.allotFirmsFace(), allotCash2 = bond2.allotFirmsCash();
        assertTrue("fixture: the businesses were allotted some", allotFace2 > 0 && allotCash2 > 0);
        final String capped = idle.get(0);
        final int ci = java.util.Arrays.asList(keys).indexOf(capped);
        final double[] before2 = new double[n], atSettle2 = new double[n], held2 = new double[n], heldBefore2 = new double[n], weight2 = new double[n];
        city.settleProbeForTest = after -> {
            if (!after) {
                // Cause it: its dollars abroad (a hundred issues of them) make it a bidder like the others, and its till
                // is a quarter of what its share of the allotment would be.
                // ...and what leaves the till goes to the treasury, a pool, inside the audit's window.
                double[] arr = outward.toSaveArray();
                arr[7 + 3 * ci] = till / outward.getLastRate();
                outward.restore(arr);
                double was = econ.getSectorCash(capped);
                econ.setSectorCash(capped, 1 * PriceLevel.FACTOR);
                double w = outward.allotmentWeights(bond2.getIssueYield(), bank.depositRate(), DebtManager.WORLD_BASE_RATE, econ)[ci];
                econ.setSectorCash(capped, allotCash2 * w / 4);
                city.setCashForTest(city.getCash() + (was - econ.getSectorCash(capped)));
                for (int i = 0; i < n; i++) { before2[i] = econ.getSectorCash(keys[i]); heldBefore2[i] = outward.paperOf(keys[i]); }
                System.arraycopy(outward.allotmentWeights(bond2.getIssueYield(), bank.depositRate(),
                        DebtManager.WORLD_BASE_RATE, econ), 0, weight2, 0, n);
            } else {
                for (int i = 0; i < n; i++) { atSettle2[i] = econ.getSectorCash(keys[i]); held2[i] = outward.paperOf(keys[i]); }
                seen[0] = bond2.firmPrincipal();
            }
        };
        MoneyAudit.Result settled2 = play(city);
        city.settleProbeForTest = null;
        double demand = allotCash2 * weight2[ci];
        assertTrue("fixture: the till is under what its share of the allotment asks", before2[ci] > 0 && before2[ci] < demand);
        double cut = before2[ci] / demand;
        out.printf("   %s was asked $%,.2fk and had $%,.2fk: it paid %.1f%% of its share%n", capped, demand, before2[ci], cut * 100);
        close("it paid the whole of its till and not a unit more", atSettle2[ci], 0, 1e-9 * Math.max(1, demand));
        close("...for that share of its face: the cut is the same on the face as on the cash",
                held2[ci] - heldBefore2[ci], allotFace2 * weight2[ci] * cut, 1e-6 * Math.max(1, allotFace2));
        double others = 0, othersFace = 0;
        boolean fullOthers = true;
        for (int i = 0; i < n; i++) {
            if (i == ci) continue;
            others += before2[i] - atSettle2[i];
            othersFace += held2[i] - heldBefore2[i];
            fullOthers &= Math.abs((before2[i] - atSettle2[i]) - allotCash2 * weight2[i]) <= 1e-6 * Math.max(1, allotCash2);
        }
        assertTrue("every other sector paid its share in full", fullOthers);
        near("the businesses paid the others' shares and the capped one's till, no more", city.getFirmsBoughtPaper(),
                others + before2[ci]);
        near("the paper's businesses' share is the face the sectors took", seen[0], othersFace + held2[ci] - heldBefore2[ci]);
        near("the bank paid exactly the rest, the shortfall included", city.getCityPaperSettled(),
                received2 - city.getHouseholdsBoughtPaper() - city.getFirmsBoughtPaper() - city.getWorldBoughtPaper());
        close("...and holds the rest of the face", bond2.bankPrincipal(),
                face2 - bond2.householdPrincipal() - bond2.firmPrincipal() - bond2.worldPrincipal(), 1e-9 * face2);
        assertTrue("the two books still agree", firmsAgree(city));
        assertTrue("the audit closed on it", Math.abs(settled2.residual) <= MoneyAudit.tolerance(settled2.moved()));

        /* ---- selling to the desk ---- */
        out.println("   -- the spread gone, a borrower, and money wanted: each sells to the bank's desk");
        // The spread gone: the paper pays what the world pays, so the sectors' target for it is nothing.
        final double ratio = .95;
        outward.setPaperBook(ratio, DebtManager.WORLD_BASE_RATE);
        double[] h0 = holdings(city);
        double total0 = outward.totalPaper();
        double soldFace = total0 * OutwardInvestment.HOME_SPEED;
        double bankCash = bank.getCash(), bankBook = bank.getCityBook(), bankGains = bank.getPaperGains();
        double bankUnearned = bank.getUnearnedDiscount();
        double soldBefore = outward.getLifetimePaperSold();
        outward.takeMonth(bank.depositRate(), DebtManager.WORLD_BASE_RATE, fx.getRate(), econ);
        double[] h1 = holdings(city);
        boolean eachSold = true;
        for (int i = 0; i < n; i++) eachSold &= Math.abs((h0[i] - h1[i]) - h0[i] * OutwardInvestment.HOME_SPEED) <= 1e-9 * Math.max(1, h0[i]);
        assertTrue("with no spread, every sector sold HOME_SPEED of what it held, the pace the dollars come home at", eachSold);
        near("...to the desk at the month's ratio: the cash it paid", bankCash - bank.getCash(), soldFace * ratio);
        near("...and the sectors' record of what they were paid is the same", outward.getLifetimePaperSold() - soldBefore, soldFace * ratio);
        near("...its book rose by the face", bank.getCityBook() - bankBook, soldFace);
        // BPM1: at its cost, as the households' (section 4): nothing the day it buys, the face less the price earned over the life.
        near("...and it booked nothing the day it bought: the paper at what it paid (BPM1)", bank.getPaperGains() - bankGains, 0);
        near("...its unearned discount rose by the face less the price", bank.getUnearnedDiscount() - bankUnearned,
                soldFace - soldFace * ratio);
        assertTrue("the two books still agree", firmsAgree(city));

        // A borrower: its target is nothing, so it sells whatever the spread, and the sectors that owe nothing do not.
        final String owes = idle.get(1), keeps1 = idle.get(0), keeps2 = idle.get(2);
        econ.getBusinessDebtManager().setAssets(owes, 4 * till);
        econ.getBusinessDebtManager().issueLoan(owes, till / 10, city.getMonth());
        assertTrue("fixture: the borrower owes something", econ.getBusinessDebtManager().getPrincipal(owes) > 0);
        outward.setPaperBook(1, .08);       // six points over the world: a sector with money wants as much as it can
        double[] h2 = holdings(city);
        int oi = java.util.Arrays.asList(keys).indexOf(owes), k1 = java.util.Arrays.asList(keys).indexOf(keeps1),
                k2 = java.util.Arrays.asList(keys).indexOf(keeps2);
        assertTrue("fixture: the borrower holds some", h2[oi] > 0);
        outward.takeMonth(bank.depositRate(), DebtManager.WORLD_BASE_RATE, fx.getRate(), econ);
        double[] h3 = holdings(city);
        close("a sector that borrows sells HOME_SPEED of all it holds", h2[oi] - h3[oi], h2[oi] * OutwardInvestment.HOME_SPEED,
                1e-9 * Math.max(1, h2[oi]));
        assertTrue("...while the sectors with money and nothing owed keep theirs, the paper paying what it does",
                h3[k1] == h2[k1] && h3[k2] == h2[k2]);
        assertTrue("the two books still agree", firmsAgree(city));

        // Money wanted: after the dollars, the paper. Dollars abroad are given by hand, to have them.
        final String wants = keeps2;
        double[] arr = outward.toSaveArray();
        double abroadValue = 2 * ask;
        arr[7 + 3 * k2] = abroadValue / outward.getLastRate();
        outward.restore(arr);
        double heldW = outward.paperOf(wants);
        double tillW = econ.getSectorCash(wants), bankW = bank.getCash();
        double got = outward.recall(wants, ask, econ);
        near("asked for less than its dollars abroad are worth, the dollars come", got, ask);
        close("...and the paper is not touched", outward.paperOf(wants), heldW, 0);
        near("...into the till", econ.getSectorCash(wants) - tillW, ask);
        double wantedMore = ask + .1 * heldW * outward.getPaperRatio();
        got = outward.recall(wants, wantedMore, econ);
        near("asked for more than its dollars, it gets all of them and the rest from its paper, at the month's ratio", got, wantedMore);
        close("...the dollars gone", outward.getUsd(wants), 0, 1e-9);
        close("...and a tenth of the paper sold to the desk", heldW - outward.paperOf(wants), .1 * heldW, 1e-9 * Math.max(1, heldW));
        near("...the desk paying the paper's market value", bankW - bank.getCash(), .1 * heldW * outward.getPaperRatio());
        double everything = outward.recall(wants, 1e9 * ask, econ);
        near("asked for more than it has, it sells all its paper and no more", everything, .9 * heldW * outward.getPaperRatio());
        close("...and holds none", outward.paperOf(wants), 0, 1e-12);
        assertTrue("the two books still agree", firmsAgree(city));
        // The dollars brought home by hand are this month's, declared by the next takeMonth() as they always were; fold them now,
        // between two months, so the next month's window is not handed money that arrived before it opened.
        outward.takeMonth(bank.depositRate(), DebtManager.WORLD_BASE_RATE, fx.getRate(), econ);

        /* ---- a buyback ---- */
        out.println("   -- a buyback pays the businesses their share, into their tills");
        double firmFace = bond2.firmPrincipal(), principal2 = bond2.getOustandingPrincipal(), bankFace2 = bond2.bankPrincipal();
        assertTrue("fixture: the businesses still hold some of the thirty-year bond", firmFace > 0);
        city.setCashForTest(city.getCash() + 2 * principal2);
        double price2 = city.quoteRepurchase(bond2);
        // CD4: each holder is paid the price of its own slices (the quote struck before the buy), not price x face / principal.
        Buyback.Result deal2 = city.quoteBuyback(bond2, principal2, Double.NaN);
        double[] hb4 = holdings(city), tl4 = tills(city);
        double tot4 = outward.totalPaper(), bankCash4 = bank.getCash();
        double paid2 = city.repurchaseDebt(bond2);
        near("fixture: the buyback was at the quoted price", paid2, price2);
        near("fixture: the quote took the businesses' whole holding", deal2.firmFace(), firmFace);
        double firmPrice = deal2.firmPaid();
        double[] ha = holdings(city), ta = tills(city);
        boolean buybackTills = true, buybackPaper = true;
        for (int i = 0; i < n; i++) {
            buybackTills &= Math.abs((ta[i] - tl4[i]) - firmPrice * hb4[i] / tot4) <= 1e-6 * Math.max(1, firmPrice);
            buybackPaper &= Math.abs((hb4[i] - ha[i]) - firmFace * hb4[i] / tot4) <= 1e-6 * Math.max(1, firmFace);
        }
        assertTrue("the businesses' share of the price went into their tills, in proportion to the paper each holds", buybackTills);
        assertTrue("...and their paper is down by the face they held of it, in the same proportion", buybackPaper);
        near("the bank's share of the price went to its cash", bank.getCash() - bankCash4, deal2.bankPaid());   // CD4: its own slices' prices
        assertTrue("the two books still agree", firmsAgree(city));
        MoneyAudit.Result buyMonth = play(city);
        assertTrue("the audit closes on the month after: the businesses are paid between two pools, nothing is carried",
                Math.abs(buyMonth.residual) <= MoneyAudit.tolerance(buyMonth.moved()));

        /* ---- the principal, at maturity ---- */
        out.println("   -- the principal, at maturity: a two-year bond held to the end");
        fill.run();
        had = new java.util.ArrayList<>(ledger.getDebt());
        quietly(() -> city.handleLongBondLogic(ask, 2, 100 * PriceLevel.FACTOR));
        final Debt bond3 = newPiece(ledger, had);
        assertTrue("fixture: the treasury sold a two-year bond", bond3 != null);
        play(city);
        assertTrue("fixture: the businesses took part of it at the settle", bond3.firmPrincipal() > 0);
        double pre = bond3.firmPrincipal();
        boolean agreeEvery = true;
        int guard = 0;
        boolean booksEvery = true;
        while (ledger.getDebt().contains(bond3) && guard++ < 40) {
            pre = bond3.firmPrincipal();
            play(city);
            agreeEvery &= firmsAgree(city);
            booksEvery &= booksExplain(city, idle);
        }
        assertTrue("every month of its life, the sectors' paper was the paper's (a coupon, a sale, a settle among them)", agreeEvery);
        assertTrue("...and the sectors' books explained their tills to the cent, the principal's month among them", booksEvery);
        assertTrue("fixture: it fell due", !ledger.getDebt().contains(bond3) && guard < 40);
        assertTrue("fixture: and the businesses held some of it to the end", pre > 0);
        near("the businesses were paid, as principal, the face they held of it", city.getPrincipalToFirms(), pre);
        assertTrue("...and the two books agree after it", firmsAgree(city));

        /* ---- the save ---- */
        out.println("   -- save and reload, and every holding is where it was");
        assertTrue("fixture: the businesses still hold some of the twenty-year bond", outward.totalPaper() > 0 && bond.firmPrincipal() > 0);
        final Game[] back = new Game[1];
        quietly(() -> {
            city.saveGame(3, "the businesses");
            back[0] = ShortSellingCheck.lineOff(new Game(files));
            back[0].quietTheWorldForTheD();   // EP1: the flag is the harness's, not the save's: the twin stands on the live city's world
            back[0].loadGameSave(3);
        });
        Game twin = back[0];
        OutwardInvestment outward2 = twin.getOutwardInvestment();
        boolean sameSectors = true;
        for (String k : keys) sameSectors &= outward2.paperOf(k) == outward.paperOf(k);
        assertTrue("every sector's paper came back exactly", sameSectors);
        close("...the ratio and the yield it was struck at", outward2.getPaperRatio() + outward2.getPaperYield(),
                outward.getPaperRatio() + outward.getPaperYield(), 0);
        close("...what the businesses have bought and sold since founding", outward2.getLifetimePaperBought()
                + outward2.getLifetimePaperSold(), outward.getLifetimePaperBought() + outward.getLifetimePaperSold(), 0);
        boolean pieces = ledger.getDebt().size() == twin.getDebtManager().getDebt().size();
        for (int i = 0; pieces && i < ledger.getDebt().size(); i++) {
            pieces = ledger.getDebt().get(i).firmPrincipal() == twin.getDebtManager().getDebt().get(i).firmPrincipal();
        }
        assertTrue("...and every piece's businesses' share", pieces);
        assertTrue("...and the two books agree in the reloaded city", firmsAgree(twin));
        MoneyAudit.Result mine = play(city), theirs = play(twin);
        near("a month on, both pay the businesses the same coupon", twin.getCouponsToFirms(), city.getCouponsToFirms());
        near("...and hold the same", twin.getOutwardInvestment().totalPaper(), outward.totalPaper());
        assertTrue("...and both months close", Math.abs(mine.residual) <= MoneyAudit.tolerance(mine.moved())
                && Math.abs(theirs.residual) <= MoneyAudit.tolerance(theirs.moved()));

        /* ---- a save from before the businesses held any ---- */
        out.println("   -- a save from before the businesses held the paper loads with the bank holding it");
        com.google.gson.JsonObject json = com.google.gson.JsonParser.parseString(
                Files.readString(files.saveFile(3))).getAsJsonObject();
        com.google.gson.JsonArray full = json.getAsJsonArray("outwardInvestment");
        assertTrue("fixture: the save carries the sectors' paper at the end of the array", full != null && full.size() == 7 + 4 * n + 4);
        com.google.gson.JsonArray cut7 = new com.google.gson.JsonArray();
        for (int i = 0; i < 7 + 3 * n; i++) cut7.add(full.get(i));
        json.add("outwardInvestment", cut7);
        for (com.google.gson.JsonElement e : json.getAsJsonArray("debts")) e.getAsJsonObject().remove("firmPrincipal");
        Files.writeString(files.saveFile(4), json.toString());
        quietly(() -> {
            back[0] = ShortSellingCheck.lineOff(new Game(files));
            back[0].quietTheWorldForTheD();   // EP1: the flag is the harness's, not the save's: the twin stands on the live city's world
            back[0].loadGameSave(4);
        });
        Game old = back[0];
        assertTrue("it loads", old.getLoadFailure() == null && old.getMonth() > 1);
        close("the businesses hold none of the city's paper", old.getOutwardInvestment().totalPaper(), 0, 0);
        close("...nor does the paper say they do", old.getDebtManager().firmPrincipal(), 0, 0);
        close("...so the bank holds what the households, the central bank and the world do not", old.getDebtManager().bankPrincipal(),
                old.getDebtManager().getDomesticPrincipal() - old.getDebtManager().householdPrincipal()
                        - old.getDebtManager().centralBankPrincipal() - old.getDebtManager().worldPrincipal(),
                1e-9 * Math.max(1, old.getDebtManager().getDomesticPrincipal()));
        int brokenBefore = brokenMonths;
        for (int i = 0; i < 3; i++) play(old);
        assertTrue("...and it runs, the audit closing every month", brokenMonths == brokenBefore);
        assertTrue("...with the two books agreeing", firmsAgree(old));

        /* ---- the central bank, last ---- */
        out.println("   -- the dial at the whole of the paper reaches the businesses' last");
        cb.setTargetShare(1.0);
        boolean m0Exact = true, agreeAll = true;
        int months = 0;
        while (ledger.centralBankShareOfTerm() < 1 - 1e-12 && months++ < 14) {
            double m0Before = cb.m0();
            MoneyAudit.Result r = play(city);
            m0Exact &= Math.abs((cb.m0() - m0Before) - (cb.getIssued() - cb.getRetired())) <= .005
                    && Math.abs(r.moneyMade() - (cb.getIssued() - cb.getRetired())) <= .005;
            agreeAll &= firmsAgree(city);
        }
        out.printf("   the central bank holds %.1f%% of the term paper after %d month(s); the businesses hold $%,.2fk%n",
                ledger.centralBankShareOfTerm() * 100, months, ledger.firmPrincipal());
        close("the dial is reached: the central bank holds all of the term paper", ledger.centralBankShareOfTerm(), 1, 1e-9);
        close("...the businesses none of it, the last it reached", ledger.firmPrincipal(), 0, 1e-6);
        close("...and the sectors' book says the same", outward.totalPaper(), 0, 1e-6);
        assertTrue("every month on the way the books agreed", agreeAll);
        assertTrue("...M0 moved by exactly the money made, the audit's MONEY lines the same, the businesses' purchase among it", m0Exact);
    }

    /* ================= 11. the world (CD2, slice 5, D7; star 2) ================= */

    /** The two books of the world's paper agree: CapitalFlows', and the paper's. */
    static boolean worldAgrees(Game g) {
        double book = g.getCapitalFlows().getPaper();
        double paper = g.getDebtManager().worldPrincipal();
        return Math.abs(book - paper) <= 1e-9 * Math.max(1, paper);
    }

    /** One line of the month's audit by its label, as the model recorded it (EP2: the figure itself, not the printed detail's two places): 0 when the month has none. */
    static double auditLine(MoneyAudit.Result r, String label) {
        return r.figure(label);
    }

    /**
     * The audit's tolerance for a figure read from it: the model's own cent, MoneyAudit.CENT (EP2). Until EP2 auditLine() parsed the figure back from the
     * audit's printed detail, which prints thousands to two places, a step of $10 at the factor, so this was .0051, half a step and a hair, the reading's
     * rounding; the reading no longer rounds (MoneyAudit.Result.figures), so what is left is the money's cent.
     */
    static final double CENT = MoneyAudit.CENT;

    static void theWorld() throws Exception {
        out.println("\n--- 11. the world is a holder: it buys from abroad, is paid abroad, leaves with its money, and the books agree ---");

        /* ---- the model alone: the paper's book on CapitalFlows ---- */
        out.println("   -- the book, alone: saved, scaled, cleared, and the share that leaves with the money");
        CapitalFlows lone = new CapitalFlows();
        lone.takePaper(95, 100);
        lone.takePaper(190, 200);
        close("it holds the face it was allotted, whatever it paid", lone.getPaper(), 300, 0);
        close("...and remembers what it paid", lone.getLifetimePaperBought(), 285, 0);
        double[] saved = lone.toSaveArray();
        CapitalFlows back = new CapitalFlows();
        back.restore(saved);
        close("a save carries the book", back.getPaper(), 300, 0);
        close("...and what it has paid and been paid", back.getLifetimePaperBought() + back.getLifetimePaperSold(), 285, 0);
        double[] oldSave = java.util.Arrays.copyOf(saved, 12);
        CapitalFlows older = new CapitalFlows();
        older.restore(oldSave);
        close("a save from before the world held any has none (the array ends at the carry trade)", older.getPaper(), 0, 0);
        lone.redenominate(.01);
        close("a reform scales the book", lone.getPaper(), 3, 1e-12);
        lone.reset();
        close("...and a new game clears it", lone.getPaper() + lone.getLifetimePaperBought(), 0, 0);

        // A departure: calm, a stock, a rate that no longer pays, so the stock leaves at DEPARTURE_SPEED of its excess.
        CapitalFlows leaving = new CapitalFlows();
        for (int m = 1; m <= 120; m++) {
            leaving.setMonth(m);
            leaving.takeMonth(.02, .09, DebtManager.WORLD_BASE_RATE, .01, 10_000, 1e9, 0, false, false, m);
        }
        double stock0 = leaving.getStock();
        assertTrue("fixture: money came for a seven-point rate", stock0 > 0 && !leaving.isStopped());
        leaving.takePaper(stock0 / 4, stock0 / 4);
        double paper0 = leaving.getPaper();
        leaving.setMonth(121);
        leaving.takeMonth(.02, DebtManager.WORLD_BASE_RATE, DebtManager.WORLD_BASE_RATE, .01, 10_000, 1e9, 0, false, false, 121);
        assertTrue("fixture: the spread is gone, so the money leaves, and nobody has panicked",
                leaving.getDeparted() > 0 && !leaving.isStopped());
        close("the paper that leaves is what departs, over the world's whole position (its stock and the paper at market),"
                + " of the face", leaving.paperLeaving(stock0, 1), leaving.getDeparted() * paper0 / (stock0 + paper0), 1e-9 * paper0);
        close("...and at a market below face the same departure is a smaller share of a smaller position",
                leaving.paperLeaving(stock0, .5), leaving.getDeparted() * paper0 / (stock0 + paper0 * .5), 1e-9 * paper0);
        assertTrue("...which is less than the face, whatever the book", leaving.paperLeaving(stock0, 1) < paper0);
        CapitalFlows steady = new CapitalFlows();
        for (int m = 1; m <= 120; m++) {
            steady.setMonth(m);
            steady.takeMonth(.02, .09, DebtManager.WORLD_BASE_RATE, .01, 10_000, 1e9, 0, false, false, m);
        }
        steady.takePaper(1000, 1000);
        steady.setMonth(121);
        steady.takeMonth(.02, .09, DebtManager.WORLD_BASE_RATE, .01, 10_000, 1e9, 0, false, false, 121);
        close("a month in which no money leaves sends none of the paper home", steady.paperLeaving(steady.getStock(), 1), 0, 0);
        CapitalFlows running = new CapitalFlows();
        for (int m = 1; m <= 120; m++) {
            running.setMonth(m);
            running.takeMonth(.02, .09, DebtManager.WORLD_BASE_RATE, .01, 10_000, 0, 0, false, false, m);
        }
        running.takePaper(1000, 1000);
        running.setMonth(121);
        running.takeMonth(.02, .09, DebtManager.WORLD_BASE_RATE, .01, 10_000, 0, .20, false, false, 121);
        assertTrue("fixture: a twenty-point fall on thin reserves is a run", running.isStopped());
        close("in a run PANIC_EXIT of the paper leaves, the same share as of the stock", running.paperLeaving(running.getStock(), 1),
                1000 * CapitalFlows.PANIC_EXIT, 1e-9);
        running.sellPaper(running.paperLeaving(running.getStock(), 1), 600);
        close("...and what is sold comes off the book", running.getPaper(), 1000 * (1 - CapitalFlows.PANIC_EXIT), 1e-9);
        close("...and is remembered", running.getLifetimePaperSold(), 600, 0);

        /* ---- the city ---- */
        GameFiles files = GameFiles.scratch("holderscheck-world");
        Game city = ShortSellingCheck.lineOff(new Game(files));
        city.quietTheWorldForTheD();   // EP1: the constant world rate, see main()
        // R0b call 7: the causes of 1900 held off, before a month, here and in the twins loaded from this city below. The reloaded twin
        // is read against the city a month on, sized on today's deaths; on 1900's causes the paper the world holds stood at 0.049481 in
        // the twin where the city's was 0.049483 ("...and hold the same", 1e-9 allowed).
        city.holdCausesOfDeathOff();
        quietly(() -> {
            city.run();
            // THE DEFAULTS PUT BACK IN THE FIXTURE (R0, a fixture condition; OP1): see main(). Until OP1 in a 1900 town the world held $0.02k of
            // the city's paper where this section was written against thousands, so a departure sold the desk none of it and the twin's month
            // parted by $0.3; every lever is open from the founding since, and the defaults are put back before a month has run.
            city.getEconomyManager().getTaxPolicy().reset();
            // The treasury, the ground and the held builders the other sections were written against (see main(), theWholeBook()).
            city.setCashForTest(Founding.WEALTHY_CASH);
            city.getLandManager().setOwnedSqFt(city.getLandManager().getOwnedSqFt() + 50_000_000L);
            city.getForeignAccounts().pinRate(1.0);
            city.getBusinessInvestment().holdSector(Sectors.CONSTRUCTION);
            city.getBusinessInvestment().holdSector(Sectors.HEAVY_INDUSTRY);   // EP1: see main(), where the town is built first
            city.buildStack(template(city, "Gravel Road"), 6, true);
            city.buildStack(template(city, "House"), 300, false);
            city.buildStack(template(city, "Convenience Store"), 6, false);
            city.buildStack(template(city, "Industrial Bakery"), 2, false);
            city.buildStack(template(city, "Construction Depot"), 4, false);
            // NO COAL PLANT, THE CITY SECTION 11 WAS WRITTEN AGAINST (PW2, 2026-11-23): until PW2 the treasury refused the one this
            // list ordered (NEEDS_FUNDING), so the town ran on its founding's power; PW2's refigured plant is cheaper and was bought,
            // a 60-month site that took the crews from the houses. BuybackCheck's town, the same list, is main's to the figure
            // without it.
            city.buildStack(template(city, "Commercial Bank"), 1, false);
            city.simulateMonths(60);
            for (int i = 0; i < 36 && city.getMigration().getLastDecliningShare() > 0; i++) city.simulateMonths(1);
        });
        HouseholdBalance hb = city.getHouseholdBalance();
        DebtManager ledger = city.getDebtManager();
        Bank bank = city.getBank();
        CentralBank cb = city.getCentralBank();
        CapitalFlows hot = city.getCapitalFlows();
        ForeignAccounts fx = city.getForeignAccounts();
        final double ask = Math.max(100 * PriceLevel.FACTOR, hb.spareForPaper() * 3);
        assertTrue("fixture: the world is not in a run, so its rule bids", !hot.isStopped());
        assertTrue("fixture: and the two books of its paper agree going in", worldAgrees(city));
        // The hot money the city has drawn is most of what the world would hold here (the auction counts the two together),
        // so its bid is a rounding. Cause an appetite before a sale: a tenth of the deposits, as the world would have it
        // early in a boom (the months in between bring the rest back, at ARRIVAL_SPEED).
        final Runnable appetite = () -> {
            double[] cf = hot.toSaveArray();
            cf[0] = hot.getStock() / 10;
            hot.restore(cf);
            bank.setForeignDeposits(hot.getStock());
        };
        appetite.run();
        assertTrue("fixture: the world holds a tenth of the hot money it had, and has the appetite for the rest", hot.getStock() < hot.getTarget() / 2);

        /* ---- the settle ---- */
        out.println("   -- the settle: the world pays from abroad, and the bank's settle shrinks by it");
        double paperBefore = hot.getPaper(), boughtBefore = hot.getLifetimePaperBought();
        java.util.List<Debt> had = new java.util.ArrayList<>(ledger.getDebt());
        quietly(() -> city.handleLongBondLogic(ask, 20, 100 * PriceLevel.FACTOR));
        final Debt bond = newPiece(ledger, had);
        assertTrue("fixture: the treasury sold a twenty-year bond between the presses", bond != null);
        double received = bond.getSettleDue(), face = bond.getOustandingPrincipal();
        double allotFace = bond.allotWorldFace(), allotCash = bond.allotWorldCash();
        out.printf("   it raised $%,.2fk on $%,.0fk of face at %.3f%%; the auction allotted the world $%,.2fk of face for $%,.2fk"
                + " (the hot money in the city is $%,.0fk)%n", received, face, bond.getIssueYield() * 100, allotFace, allotCash,
                hot.getStock());
        assertTrue("fixture: the stop is over what the world pays, so its rule bids", bond.getIssueYield() > DebtManager.WORLD_BASE_RATE);
        assertTrue("fixture: the auction filled the world", allotFace > 0 && allotCash > 0);
        near("...for the issue's price: its cash over its face is what the issue raised over its face",
                allotCash / allotFace, received / face);
        close("it holds none of it until the settle", bond.worldPrincipal(), 0, 0);
        final double[] seen = new double[2];
        city.settleProbeForTest = after -> {
            if (after) { seen[0] = bond.worldPrincipal(); seen[1] = hot.getPaper(); }
        };
        MoneyAudit.Result settled = play(city);
        city.settleProbeForTest = null;
        near("the world paid exactly what the auction allotted it", city.getWorldBoughtPaper(), allotCash);
        near("...and the paper's world share is the face it was allotted", seen[0], allotFace);
        near("...and the world's book, CapitalFlows', is up by the same face", seen[1] - paperBefore, allotFace);
        near("...for what it paid, remembered", hot.getLifetimePaperBought() - boughtBefore, allotCash);
        assertTrue("...and the two books agree", worldAgrees(city));
        near("the bank paid exactly the rest", city.getCityPaperSettled(),
                received - city.getHouseholdsBoughtPaper() - city.getFirmsBoughtPaper() - city.getWorldBoughtPaper());
        close("...and holds exactly the rest of the face", bond.bankPrincipal(),
                face - bond.householdPrincipal() - bond.firmPrincipal() - bond.worldPrincipal(), 1e-9 * face);
        close("the audit's financial inflow line for it is what it paid", auditLine(settled, "+ world PaperBoughtByWorld"),
                allotCash, CENT);
        assertTrue("...inside the financial account the currency reads", settled.financialIn >= allotCash - CENT);
        assertTrue("...which the balance of payments took", Math.abs(fx.getFinancialIn() - settled.financialIn) <= CENT);
        assertTrue("the audit closed on the settle month: the world's money is declared coming in",
                Math.abs(settled.residual) <= MoneyAudit.tolerance(settled.moved()));

        /* ---- the coupon ---- */
        out.println("   -- the coupon goes abroad: an income debit, declared");
        double expected = 0;
        for (Debt d : ledger.getDebt()) {
            double owed = d.getOustandingPrincipal();
            if (!d.isForeign() && owed > 0) expected += d.getMonthlyInterestExpense() * d.worldPrincipal() / owed;
        }
        assertTrue("fixture: the world holds paper that pays a coupon", expected > 0);
        MoneyAudit.Result couponMonth = play(city);
        near("the world was paid its share of the month's coupon", city.getCouponsToWorld(), expected);
        close("...declared to the audit as income paid abroad", auditLine(couponMonth, "- city CouponsToWorld"),
                city.getCouponsToWorld(), CENT);
        assertTrue("...so the current account carries it", couponMonth.incomeOut >= city.getCouponsToWorld() - CENT);
        assertTrue("...and the audit closes: the treasury's pool paid a stranger", Math.abs(couponMonth.residual)
                <= MoneyAudit.tolerance(couponMonth.moved()));
        assertTrue("the two books still agree", worldAgrees(city));

        /* ---- a buyback ---- */
        out.println("   -- a buyback pays the world its share, abroad");
        double worldFace = bond.worldPrincipal(), principal = bond.getOustandingPrincipal();
        assertTrue("fixture: the world still holds some of the twenty-year bond", worldFace > 0);
        double heldBefore = hot.getPaper();
        city.setCashForTest(city.getCash() + 2 * principal);
        double price = city.quoteRepurchase(bond);
        // CD4: each holder is paid the price of its own slices (the quote struck before the buy), not price x face / principal;
        // the central bank does not sell (D18), so nothing is carried for it.
        Buyback.Result deal = city.quoteBuyback(bond, principal, Double.NaN);
        double carried = city.getBuybackUnsettled();
        double paid = city.repurchaseDebt(bond);
        near("fixture: the buyback was at the quoted price", paid, price);
        near("the world's paper is down by the face it held of it", heldBefore - hot.getPaper(), worldFace);
        near("...and it sold exactly that face", deal.worldFace(), worldFace);
        near("...and the treasury's pool carries its share of the price until the month declares it leaving",
                city.getBuybackUnsettled() - carried, deal.worldPaid() + deal.householdPaid());   // CD4: own slices' prices, no central bank share
        assertTrue("the two books still agree", worldAgrees(city));
        MoneyAudit.Result buyMonth = play(city);
        assertTrue("the month after, the audit closes: the world's share left the country, declared as a financial outflow",
                Math.abs(buyMonth.residual) <= MoneyAudit.tolerance(buyMonth.moved()));
        assertTrue("...and the financial account carries at least that share",
                buyMonth.financialOut >= deal.worldPaid() - CENT);   // CD4: its own slices' prices

        /* ---- the principal, at maturity ---- */
        out.println("   -- the principal, at maturity: a two-year bond held to the end");
        appetite.run();
        // A thirty-year bond is sold with it, for the rest of the section to run on: the world holds part of it.
        had = new java.util.ArrayList<>(ledger.getDebt());
        quietly(() -> city.handleLongBondLogic(ask, 30, 100 * PriceLevel.FACTOR));
        final Debt bond6 = newPiece(ledger, had);
        assertTrue("fixture: the treasury sold a thirty-year bond", bond6 != null);
        had = new java.util.ArrayList<>(ledger.getDebt());
        quietly(() -> city.handleLongBondLogic(ask, 2, 100 * PriceLevel.FACTOR));
        final Debt bond3 = newPiece(ledger, had);
        assertTrue("fixture: the treasury sold a two-year bond", bond3 != null);
        play(city);
        assertTrue("fixture: the world took part of it at the settle", bond3.worldPrincipal() > 0);
        assertTrue("fixture: and the world took part of the thirty-year bond", bond6.worldPrincipal() > 0 && worldAgrees(city));
        double pre = bond3.worldPrincipal();
        boolean agreeEvery = true, closeEvery = true;
        int guard = 0;
        MoneyAudit.Result last = null;
        double principalLine = 0;
        while (ledger.getDebt().contains(bond3) && guard++ < 40) {
            pre = bond3.worldPrincipal();
            last = play(city);
            principalLine = auditLine(last, "- city PrincipalToWorld");
            agreeEvery &= worldAgrees(city);
            closeEvery &= Math.abs(last.residual) <= MoneyAudit.tolerance(last.moved());
        }
        assertTrue("fixture: it fell due", !ledger.getDebt().contains(bond3) && guard < 40);
        assertTrue("every month of its life, the world's book was the paper's (a coupon, a sale, a settle among them)", agreeEvery);
        assertTrue("...and the audit closed every month of it", closeEvery);
        near("the world was paid, as principal, the face it held of it at the end", city.getPrincipalToWorld(), pre);
        close("...declared to the audit as a financial outflow", principalLine, pre, CENT);
        assertTrue("...and the financial account carries it", last != null && last.financialOut >= pre - CENT);

        /* ---- the save ---- */
        out.println("   -- save and reload, and the book is where it was");
        assertTrue("fixture: the world still holds paper", hot.getPaper() > 0);
        final Game[] twinBox = new Game[1];
        quietly(() -> {
            city.saveGame(3, "the world");
            twinBox[0] = ShortSellingCheck.lineOff(new Game(files));
            twinBox[0].quietTheWorldForTheD();   // EP1: as the live city
            twinBox[0].holdCausesOfDeathOff();   // R0b call 7: as the live city; the hold is not saved
            twinBox[0].loadGameSave(3);
            twinBox[0].getForeignAccounts().pinRate(city.getForeignAccounts().getRate()); // the live fixture's unsaved control
            twinBox[0].getBusinessInvestment().holdSector(Sectors.CONSTRUCTION);
            twinBox[0].getBusinessInvestment().holdSector(Sectors.HEAVY_INDUSTRY); // both live planning holds are intentionally unsaved
        });
        Game twin = twinBox[0];
        assertTrue("fixture: live and reloaded cities have the same unsaved FX pin and exact rate before continuation",
                city.getForeignAccounts().isPinned() && twin.getForeignAccounts().isPinned()
                        && Double.compare(city.getForeignAccounts().getRate(), twin.getForeignAccounts().getRate()) == 0);
        close("the book came back exactly", twin.getCapitalFlows().getPaper(), hot.getPaper(), 0);
        close("...and what it paid and was paid for it since founding", twin.getCapitalFlows().getLifetimePaperBought()
                + twin.getCapitalFlows().getLifetimePaperSold(), hot.getLifetimePaperBought() + hot.getLifetimePaperSold(), 0);
        boolean pieces = ledger.getDebt().size() == twin.getDebtManager().getDebt().size();
        for (int i = 0; pieces && i < ledger.getDebt().size(); i++) {
            pieces = ledger.getDebt().get(i).worldPrincipal() == twin.getDebtManager().getDebt().get(i).worldPrincipal();
        }
        assertTrue("...and every piece's world share", pieces);
        assertTrue("...and the two books agree in the reloaded city", worldAgrees(twin));
        MoneyAudit.Result mine = play(city), theirs = play(twin);
        near("a month on, both pay the world the same coupon", twin.getCouponsToWorld(), city.getCouponsToWorld());
        near("...and hold the same", twin.getCapitalFlows().getPaper(), hot.getPaper());
        assertTrue("...and both months close", Math.abs(mine.residual) <= MoneyAudit.tolerance(mine.moved())
                && Math.abs(theirs.residual) <= MoneyAudit.tolerance(theirs.moved()));

        /* ---- a save from before the world held any ---- */
        out.println("   -- a save from before the world held the paper loads with the bank holding it");
        com.google.gson.JsonObject json = com.google.gson.JsonParser.parseString(
                Files.readString(files.saveFile(3))).getAsJsonObject();
        com.google.gson.JsonArray full = json.getAsJsonArray("capitalFlows");
        // The array's whole length, not "at least": an append past it (XR2's slot 15, what left on doubt; FX8's 16-18, the month's flows; XR4's 19-23, what a risk-off unwound; FB3's 24-25, the peaks) is
        // caught here, so whoever appends looks again at whether cutting it at 12 is still a save from before the world held any (FX8).
        assertTrue("fixture: the save carries the world's paper in slots 12-14 of the capital flows array, which is CapitalFlows.SAVE_SLOTS (" + CapitalFlows.SAVE_SLOTS + ") long", full != null && full.size() == CapitalFlows.SAVE_SLOTS && new CapitalFlows().toSaveArray().length == CapitalFlows.SAVE_SLOTS);
        com.google.gson.JsonArray cut12 = new com.google.gson.JsonArray();
        for (int i = 0; i < 12; i++) cut12.add(full.get(i));
        json.add("capitalFlows", cut12);
        for (com.google.gson.JsonElement e : json.getAsJsonArray("debts")) e.getAsJsonObject().remove("worldPrincipal");
        Files.writeString(files.saveFile(4), json.toString());
        quietly(() -> {
            twinBox[0] = ShortSellingCheck.lineOff(new Game(files));
            twinBox[0].quietTheWorldForTheD();   // EP1: as the live city
            twinBox[0].holdCausesOfDeathOff();   // R0b call 7: as the live city; the hold is not saved
            twinBox[0].loadGameSave(4);
        });
        Game old = twinBox[0];
        assertTrue("it loads", old.getLoadFailure() == null && old.getMonth() > 1);
        close("the world holds none of the city's paper", old.getCapitalFlows().getPaper(), 0, 0);
        close("...nor does the paper say it does", old.getDebtManager().worldPrincipal(), 0, 0);
        int brokenBefore = brokenMonths;
        for (int i = 0; i < 3; i++) play(old);
        assertTrue("...and it runs, the audit closing every month", brokenMonths == brokenBefore);
        assertTrue("...with the two books agreeing", worldAgrees(old));

        /* ---- it leaves with its money ---- */
        out.println("   -- the money leaves and the paper goes with it, to the bank's desk");
        // WG2, 2026-11-10: THE PAPER THAT LEAVES STANDS AT OR UNDER FACE, THE RULE'S TARGET A POINT UP.
        ledger.setInflationTarget(ledger.getInflationTarget() + .01);
        // Cause a departure: the stock well past what the spread would keep, so it leaves at DEPARTURE_SPEED of the excess.
        play(city);
        double[] arr = hot.toSaveArray();
        arr[0] = 4 * Math.max(hot.getStock(), hot.getTarget()) + 1;
        hot.restore(arr);
        double stockBefore = hot.getStock(), paperBeforeLeaving = hot.getPaper();
        assertTrue("fixture: the world holds paper going into the month", paperBeforeLeaving > 0);
        double soldBefore = hot.getLifetimePaperSold(), bookBefore = bank.getCityBook(), principalNow = city.getPrincipalToWorld();
        java.util.List<Debt> departing = new java.util.ArrayList<>();
        java.util.List<Double> departingWorld = new java.util.ArrayList<>();
        for (Debt d : ledger.getDebt()) if (d.worldPrincipal() > 0) { departing.add(d); departingWorld.add(d.worldPrincipal()); }
        MoneyAudit.Result leavingMonth = play(city);
        double goneFace = paperBeforeLeaving - city.getPrincipalToWorld() - hot.getPaper();
        assertTrue("fixture: the stock was over its target, so money left, and nobody panicked", hot.getDeparted() > 0 && !hot.isStopped());
        double position = stockBefore + (paperBeforeLeaving - city.getPrincipalToWorld()) * ledger.worldBookRatio();
        double wantFace = hot.getDeparted() * (paperBeforeLeaving - city.getPrincipalToWorld()) / position;
        out.printf("   $%,.0fk of the stock left; $%,.2fk of the paper went with it, of $%,.2fk%n", hot.getDeparted(), goneFace,
                paperBeforeLeaving);
        assertTrue("part of the paper left with the money", goneFace > 0);
        close("...the departure over the world's whole position, of the face", goneFace, wantFace, 1e-3 * Math.max(1, wantFace));
        double leftWorth = 0, leftFace = 0;
        for (int i = 0; i < departing.size(); i++) {
            Debt d = departing.get(i);
            leftWorth += ledger.marketValue(d) / d.getOustandingPrincipal() * departingWorld.get(i);
            leftFace += departingWorld.get(i);
        }
        out.printf("   the paper that left is worth %.4f of its face on the curve; the desk paid %.4f%n", leftWorth / leftFace,
                city.getPaperBoughtFromWorld() / goneFace);
        assertTrue("fixture: the paper that left stands at or under its face on the city's curve, by the model's own valuation of it",
                leftFace > 0 && leftWorth <= leftFace);
        assertTrue("...sold to the bank's desk at a market price, below or at face",
                city.getPaperBoughtFromWorld() > 0 && city.getPaperBoughtFromWorld() <= goneFace * 1.02);
        near("...which is what the world was paid, remembered", hot.getLifetimePaperSold() - soldBefore, city.getPaperBoughtFromWorld());
        close("...declared to the audit as a financial outflow", auditLine(leavingMonth, "- desk PaperBoughtFromWorld"),
                city.getPaperBoughtFromWorld(), CENT);
        assertTrue("the two books still agree", worldAgrees(city));
        assertTrue("the audit closes on it: the desk's cash and the deposits that left are both declared",
                Math.abs(leavingMonth.residual) <= MoneyAudit.tolerance(leavingMonth.moved()));
        assertTrue("the bank's book rose, whatever its room: it buys what the world sells", bank.getCityBook() > bookBefore - 1e-6
                || goneFace < 1e-6);

        /* ---- a run ---- */
        out.println("   -- a run: it bids nothing, and PANIC_EXIT of the paper leaves each month");
        double[] stop = hot.toSaveArray();
        stop[1] = city.getMonth() + CapitalFlows.PANIC_MONTHS;
        hot.restore(stop);
        assertTrue("fixture: confidence is broken", hot.isStopped());
        Auction.Bidders bidders = city.auctionBidders(240);
        assertTrue("the auction's bidders say the world is in a run", bidders.worldPanicking());
        close("...so its bid is nothing, at any yield", Auction.worldAt(.20, bidders) + Auction.worldAt(.05, bidders), 0, 0);
        double nowPaper = hot.getPaper();
        assertTrue("fixture: the world still holds paper", nowPaper > 0);
        had = new java.util.ArrayList<>(ledger.getDebt());
        quietly(() -> city.handleLongBondLogic(ask, 10, 100 * PriceLevel.FACTOR));
        final Debt bond4 = newPiece(ledger, had);
        assertTrue("fixture: the treasury sold a ten-year bond in the run", bond4 != null);
        close("the auction allotted the world none of it", bond4.allotWorldFace() + bond4.allotWorldCash(), 0, 0);
        double beforeRun = hot.getPaper(), principalBefore = city.getPrincipalToWorld();
        MoneyAudit.Result runMonth = play(city);
        double afterPrincipal = beforeRun - city.getPrincipalToWorld();
        close("the month after, PANIC_EXIT of the paper has gone to the desk", hot.getPaper(),
                afterPrincipal * (1 - CapitalFlows.PANIC_EXIT), 1e-9 * Math.max(1, afterPrincipal));
        close("...declared as a financial outflow", auditLine(runMonth, "- desk PaperBoughtFromWorld"), city.getPaperBoughtFromWorld(), CENT);
        assertTrue("...with the two books agreeing and the audit closed", worldAgrees(city)
                && Math.abs(runMonth.residual) <= MoneyAudit.tolerance(runMonth.moved()));
        boolean agreeRun = true;
        for (int i = 0; i < 6; i++) {
            MoneyAudit.Result r = play(city);
            agreeRun &= worldAgrees(city) && Math.abs(r.residual) <= MoneyAudit.tolerance(r.moved());
        }
        assertTrue("every month of the run the books agreed and the audit closed", agreeRun);
        assertTrue("...and the paper has been running home: a third a month leaves it under what it was",
                hot.getPaper() < afterPrincipal * (1 - CapitalFlows.PANIC_EXIT) * .95);

        /* ---- the central bank, last ---- */
        out.println("   -- the dial at the whole of the paper reaches the world's last");
        // The run is over for the fixture's purposes: lift it, and give the world something to be bought from.
        double[] calm = hot.toSaveArray();
        calm[1] = -1;
        hot.restore(calm);
        appetite.run();
        // PT1-M4: sized past the households' purse AS IT NOW IS, three times it, as `ask` was when the city began. By this
        // month (99, inflation 12% and the 20-year at 8.3% against a deposit at 1%) the households' savings past the cushion
        // had grown past the whole of the old issue, they bid it in full at the fair yield (D13, "the households first and
        // in full") and the auction allotted the world none: "the world took part of it" was an accident of the households'
        // purse, not a state the fixture caused.
        final double bigAsk = Math.max(ask, hb.spareForPaper() * 3);
        had = new java.util.ArrayList<>(ledger.getDebt());
        quietly(() -> city.handleLongBondLogic(bigAsk, 20, 100 * PriceLevel.FACTOR));
        final Debt bond5 = newPiece(ledger, had);
        assertTrue("fixture: the treasury sold a twenty-year bond", bond5 != null);
        boolean worldHad = bond5.allotWorldFace() > 0;
        play(city);
        assertTrue("fixture: the world took part of it", worldHad && hot.getPaper() > 0 && bond5.worldPrincipal() > 0);
        cb.setTargetShare(1.0);
        boolean m0Exact = true, agreeAll = true;
        double fromWorld = 0;
        int months = 0;
        while ((ledger.centralBankShareOfTerm() < 1 - 1e-12 || hot.getPaper() > 1e-6) && months++ < 14) {
            double m0Before = cb.m0();
            MoneyAudit.Result r = play(city);
            fromWorld += cb.getBoughtFromWorld();
            m0Exact &= Math.abs((cb.m0() - m0Before) - (cb.getIssued() - cb.getRetired())) <= .005
                    && Math.abs(r.moneyMade() - (cb.getIssued() - cb.getRetired())) <= .005;
            agreeAll &= worldAgrees(city);
        }
        out.printf("   the central bank holds %.1f%% of the term paper after %d month(s); it paid the world $%,.2fk for its%n",
                ledger.centralBankShareOfTerm() * 100, months, fromWorld);
        close("the dial is reached: the central bank holds all of the term paper", ledger.centralBankShareOfTerm(), 1, 1e-9);
        close("...the world none of it, the last it reached", ledger.worldPrincipal(), 0, 1e-6);
        assertTrue("...having paid the world for it, abroad", fromWorld > 0);
        assertTrue("every month on the way the two books agreed", agreeAll);
        assertTrue("...M0 moved by exactly the money made, the audit's MONEY lines the same, the world's purchase among it", m0Exact);
    }

    /* ================= 12. the pooled discount re-struck (BK1) ================= */

    /** A holder took part of a sale, and not the rounding left when the others paid in full, when it holds over this share of the face sold (GW1: the bank's 3.2e-14 of a face of 54 passed "took face" on noise). */
    static final double MATERIAL_PART = .01;

    /**
     * The households' share of an issue at the curve's fair yield, which splitTheSale() sets the deposit rate to give them: three
     * quarters, so the bank, the step bidder at fair and the residual buyer, is left a quarter and neither holder is a rounding.
     */
    static final double HOUSEHOLDS_AT_FAIR = .75;

    /**
     * FS14: the split of the next sale between the households and the bank, caused by the dial that places it and not found in the
     * played city. The households' own rule (Auction.householdsAt) bids HOUSEHOLD_PAPER_APPETITE of the issue for each unit of yield over
     * the deposit rate, so the deposit rate is set by hand to what makes that HOUSEHOLDS_AT_FAIR of the issue at the fair yield the
     * quote reads off the curve (never below nothing); the purse is the caller's (setSpare), so it is not what binds. What the
     * households do not take the bank, which bids its whole room at fair, takes.
     */
    static void splitTheSale(Game city, double ask, int years) {
        DebtQuote quote = city.quoteLongBond(ask, years, 100 * PriceLevel.FACTOR);
        double fair = quote.auction().ask().fair();
        city.getBank().setDepositRate(Math.max(0, fair - HOUSEHOLDS_AT_FAIR / HouseholdBalance.HOUSEHOLD_PAPER_APPETITE));
    }

    /** How many times the least discount a bill can carry the bank is made to carry on 13c's first sale, so the bill it sells back is not bigger than what the bank carries (the accretion of the month in between takes a part of a part). */
    static final double BILL_FLOORS_CARRIED = 2;

    /**
     * FS14: a first sale of this share of the households' purse, grown by a quarter at a time (so many times at most) until the
     * model's own quote of it leaves the bank, the residual buyer, at least `billFloors` times the least discount a bill can carry
     * (billDiscount of next to nothing: the fixed fee of the issue) of unearned discount: its allotted face of the sale, over the
     * sale's face, of what the sale carries (its face less what it raises; each holder's own discount is the same per face, the settle
     * gives it so). 0 asks for the share of the purse alone. If the bound passes the size is the last tried, and the fixture's own
     * assertion fails.
     */
    static double firstSaleSize(Game city, double share, double billFloors) {
        double ask = Math.max(100 * PriceLevel.FACTOR, city.getHouseholdBalance().spareForPaper() * share);
        double wanted = billFloors * billDiscount(city, PriceLevel.FACTOR);
        for (int tries = 0; wanted > 0 && tries < 40; tries++) {
            splitTheSale(city, ask, 20);
            DebtQuote q = city.quoteLongBond(ask, 20, 100 * PriceLevel.FACTOR);
            if (q.auction().fills().bank() * (q.faceValue() - q.cashReceived()) / q.faceValue() >= wanted) break;
            ask *= 1.25;
        }
        return ask;
    }

    /** One city of section 12 (BK1): the city, the line it sold once and settled, its split going in, and the line at the two edges of that first settle (BK2: Edge, null if no line was sold). */
    record Reopening(Game city, Debt line, double splitStart, Edge[] firstSettle) { }

    /**
     * Section 12's fixture, made twice: a city founded, built and played as the other sections' cities were, then
     * a twenty-year bond sold between the presses and settled. The twin (restrikeOff) is the same city with the
     * re-strike switched off, which is what main did before BK1 - it books none.
     */
    static Reopening reopeningFixture(String label, boolean restrikeOff) throws Exception {
        return reopeningFixture(label, restrikeOff, 0);
    }

    /** ...its first sale made with the policy rate this much higher, so the line's coupon stands over the rates the city goes back to (13a, BD1). */
    static Reopening reopeningFixture(String label, boolean restrikeOff, double firstSaleRise) throws Exception {
        return reopeningFixture(label, restrikeOff, firstSaleRise, .15);
    }

    /** BK2b: a smaller first sale leaves less of the bank's own discount to cover the next sale's premium. */
    static Reopening reopeningFixture(String label, boolean restrikeOff, double firstSaleRise, double firstSaleShare) throws Exception {
        return reopeningFixture(label, restrikeOff, firstSaleRise, firstSaleShare, 0);
    }

    /**
     * FS14: ...and a first sale sized so that the bank, the residual buyer, carries on it at least this many times the least discount a
     * bill can carry (firstSaleSize()); 0 for the share of the purse alone. 13c sells a bill back whole, and the bank must carry more
     * discount than that bill cannot go under.
     */
    static Reopening reopeningFixture(String label, boolean restrikeOff, double firstSaleRise, double firstSaleShare, double billFloors) throws Exception {
        return reopeningFixture(label, restrikeOff, firstSaleRise, firstSaleShare, billFloors, 20, false);
    }

    /**
     * BPM1: ...its line of this many years, sold callable if asked (BondPremiumCheck: a two-year line to see a premium carried to its
     * maturity, a callable ten-year to see one carried to its first call). Twenty years and not callable is every section here's.
     */
    static Reopening reopeningFixture(String label, boolean restrikeOff, double firstSaleRise, double firstSaleShare, double billFloors,
                                      int years, boolean callable) throws Exception {
        GameFiles files = GameFiles.scratch(label);
        Game city = ShortSellingCheck.lineOff(new Game(files));
        city.quietTheWorldForTheD();   // EP1: the constant world rate, see main()
        city.restrikeOffForTest = restrikeOff;
        // R0b call 7: the causes of 1900 held off, before a month, in the city and its twin alike. Sections 13a to 13c reopen a line that
        // still has discount left, or sell and buy back a piece the bank's book covers, sized on today's deaths; on 1900's causes 13a's
        // second sale raised $79.7079k on $80.2387k of face (under par, where its fixture needs proceeds over the face) and 13c's fixture
        // "the bank's book covers the face it sells back, and its unearned discount the piece's" failed.
        city.holdCausesOfDeathOff();
        quietly(() -> {
            city.run();
            // THE DEFAULTS PUT BACK IN THE FIXTURE (BA1 on R0, 2026-11-05; OP1), as main() puts them back for the other sections: 13a needs the
            // second sale of the line to come at a premium to its coupon, and in the untaxed 1900 town on BA1's path (until OP1) it did not (the
            // 20-year yield 4.151% at the first sale and 4.168% at the reopening, a sale of 165.65 face for 164.36, the line's discount left up
            // from 1.00 to 2.29: the coupon rounds down to 4.125% and the yield stood over it). Every lever is open from the founding since OP1.
            city.getEconomyManager().getTaxPolicy().reset();
            // The treasury, the ground and the held builders the other sections were written against (see main(), theWholeBook()).
            city.setCashForTest(Founding.WEALTHY_CASH);
            city.getLandManager().setOwnedSqFt(city.getLandManager().getOwnedSqFt() + 50_000_000L);
            city.getForeignAccounts().pinRate(1.0);
            city.getBusinessInvestment().holdSector(Sectors.CONSTRUCTION);
            city.getBusinessInvestment().holdSector(Sectors.HEAVY_INDUSTRY);   // EP1: see main(), where the town is built first
            // ...AND EVERY OTHER SECTOR HELD, SO THE SALES ARE THE SIZE THE SECTIONS BELOW ARE WRITTEN FOR
            // (GW1). DQ1 tried it free (2026-11-16): the line's discount fell outside 0.0213-0.0300 and eight lines failed. Held.
            for (String key : Sectors.KEYS) city.getBusinessInvestment().holdSector(key);
            city.buildStack(template(city, "Gravel Road"), 6, true);
            city.buildStack(template(city, "House"), 300, false);
            city.buildStack(template(city, "Convenience Store"), 6, false);
            city.buildStack(template(city, "Industrial Bakery"), 2, false);
            city.buildStack(template(city, "Construction Depot"), 4, false);
            city.buildStack(template(city, "Coal Power Plant"), 1, false);
            city.buildStack(template(city, "Commercial Bank"), 1, false);
            city.simulateMonths(60);
            for (int i = 0; i < 36 && city.getMigration().getLastDecliningShare() > 0; i++) city.simulateMonths(1);
        });
        DebtManager ledger = city.getDebtManager();
        if (firstSaleRise != 0) {
            ledger.setPolicyRate(ledger.getPolicyRate() + firstSaleRise);
            city.strikeTheCurve();
        }
        // WG2, 2026-11-10: THE FIRST SALE A SMALLER PART OF WHAT THE HOUSEHOLDS CAN PAY, .15 OF IT AND NOT
        // .2, so the second is more of the line.
        // FS14: THE SALE'S SPLIT CAUSED, NOT FOUND: the central bank's dial at nothing, so it buys none of the line; the households' purse by
        // hand, the deposit rate by the dial that sets what they bid.
        city.getCentralBank().setTargetShare(0);
        setSpare(city.getHouseholdBalance());
        final double ask1 = firstSaleSize(city, firstSaleShare, billFloors);
        splitTheSale(city, ask1, years);
        java.util.List<Debt> had = new java.util.ArrayList<>(ledger.getDebt());
        quietly(() -> city.handleLongBondLogic(ask1, years, 100 * PriceLevel.FACTOR, Auction.Cap.DEFAULT, callable));
        Debt line = newPiece(ledger, had);
        double splitStart = city.getBank().equitySplitResidual();
        Edge[] firstSettle = line == null ? null : watchSettle(city, line);   // BK2: the first settle's two edges, for section 15
        play(city);
        city.settleProbeForTest = null;
        return new Reopening(city, line, splitStart, firstSettle);
    }

    /** What the reopening did to a line: its face and its discount per unit of face either side, whether it is the same line, and what the households held going in. */
    record Reopened(double faceBefore, double faceAfter, double perFaceBefore, double perFaceAfter,
                    double heldBefore, boolean sameLine, boolean quoted) { }

    /** The reopening, done the same way to the city and to its twin: the rates up four points and the same line sold again, to be settled the next month. */
    static Reopened reopen(Game city, Debt line) {
        DebtManager ledger = city.getDebtManager();
        double faceBefore = line.getOustandingPrincipal(), perFaceBefore = line.getDiscountLeft() / faceBefore;
        double heldBefore = line.householdPrincipal();
        ledger.setPolicyRate(ledger.getPolicyRate() + .04);
        city.strikeTheCurve();
        // FS14: the second sale's split caused as the first's was: the purse by hand, the deposit rate by the dial that sets what the households bid.
        setSpare(city.getHouseholdBalance());
        final double ask2 = Math.max(100 * PriceLevel.FACTOR, city.getHouseholdBalance().spareForPaper() * .2);
        splitTheSale(city, ask2, 20);
        DebtQuote quote = city.quoteLongBond(ask2, 20, 100 * PriceLevel.FACTOR);
        int pieces = ledger.getDebt().size();
        quietly(() -> city.handleLongBondLogic(ask2, 20, 100 * PriceLevel.FACTOR));
        boolean same = ledger.getDebt().size() == pieces && ledger.benchmarkLine(20) == line;
        return new Reopened(faceBefore, line.getOustandingPrincipal(), perFaceBefore,
                line.getDiscountLeft() / line.getOustandingPrincipal(), heldBefore, same, !quote.isEmpty());
    }

    /** Two of the model's own figures agree to this much of the larger of them (BK2's relative tolerances: 1e-9 for sums of a line's pieces, 1e-12 for a rate per face). */
    static void closeRel(String label, double actual, double expected, double rel) {
        close(label, actual, expected, rel * Math.max(Math.abs(actual), Math.abs(expected)));
    }

    /** This holder's own unaccreted discount per unit of the face it holds on the line (BK2); zero where it holds none. */
    static double perFace(Debt line, Debt.Holder h) {
        double held = line.heldBy(h);
        return held > 0 ? line.discountOf(h) / held : 0;
    }

    /**
     * A line at one edge of the settle (BK2), read through Game.settleProbeForTest: before the households take their share and after the
     * bank has been given the rest, both ahead of the month's accretion, so each holder's own discount is the settle's and nothing else's.
     * The faces and discounts are in Debt.Holder's order; the three "paid" figures are the city's running totals of what the households,
     * the businesses and the world have paid for the paper at its settles.
     */
    record Edge(double due, double unsettledFace, double unsettledDiscount, double discountLeft, double[] discount, double[] face,
                double hhPaid, double firmsPaid, double worldPaid, double bankBook) {
        static Edge of(Game city, Debt line) {
            Debt.Holder[] holders = Debt.Holder.values();
            double[] discount = new double[holders.length], face = new double[holders.length];
            for (Debt.Holder h : holders) {
                discount[h.ordinal()] = line.discountOf(h);
                face[h.ordinal()] = line.heldBy(h);
            }
            return new Edge(line.getSettleDue(), line.unsettledFace(), line.unsettledDiscount(), line.getDiscountLeft(), discount, face,
                    city.getHouseholdsBoughtPaper(), city.getFirmsBoughtPaper(), city.getWorldBoughtPaper(), city.getDebtManager().bankBook());
        }
        double discountOf(Debt.Holder h) { return discount[h.ordinal()]; }
        double faceOf(Debt.Holder h)     { return face[h.ordinal()]; }
        /** What the bank paid for its face at the settle: what the market owed for the sale, less what the three outside payers paid. */
        double bankPaid(Edge after) { return due - (after.hhPaid - hhPaid) - (after.firmsPaid - firmsPaid) - (after.worldPaid - worldPaid); }
        /** What this outside holder paid at the settle. */
        double paid(Debt.Holder h, Edge after) {
            return switch (h) {
                case HOUSEHOLDS -> after.hhPaid - hhPaid;
                case FIRMS -> after.firmsPaid - firmsPaid;
                case WORLD -> after.worldPaid - worldPaid;
                default -> 0;
            };
        }
    }

    /** Watches the next month's settle of this line: the two edges are filled as the month plays, and the caller clears city.settleProbeForTest after it. */
    static Edge[] watchSettle(Game city, Debt line) {
        Edge[] edges = new Edge[2];
        city.settleProbeForTest = after -> edges[after ? 1 : 0] = Edge.of(city, line);
        return edges;
    }

    static final String[] CITY_FIGURES = { "net income", "tax", "dividends", "gains on paper", "the treasury's cash", "the bank's equity" };

    /** The figures of a month that the re-strike must not move (BK1): the bank's profit, tax, dividends and gains on the city's paper, the treasury's cash and the bank's equity. */
    static double[] cityFigures(Game g) {
        Bank b = g.getBank();
        return new double[]{ b.thisMonth(Bank.Line.NET), b.thisMonth(Bank.Line.TAX), b.thisMonth(Bank.Line.DIVIDENDS),
                b.thisMonth(Bank.Line.PAPER_GAINS), g.getCash(), b.equity() };
    }

    /** The first figure of the two that is not the same, bit for bit, as a sentence; empty when every one is. */
    static String firstDifference(double[] city, double[] twin) {
        for (int i = 0; i < city.length; i++) {
            if (!(city[i] == twin[i])) return String.format("%s: %.9f against the twin's %.9f", CITY_FIGURES[i], city[i], twin[i]);
        }
        return "";
    }

    static void theReopening() throws Exception {
        out.println("\n--- 12. a line reopened at another price while the households hold part of it: each holder keeps its own"
                + " discount, so nothing is re-struck and no figure of the city moves ---");
        Reopening fix = reopeningFixture("holderscheck-reopen", false);
        Reopening twinFix = reopeningFixture("holderscheck-reopen-twin", true);
        Game city = fix.city(), twin = twinFix.city();
        Bank bank = city.getBank(), twinBank = twin.getBank();
        Debt line = fix.line();

        /* ---- a fresh line: the first settle re-strikes nothing ---- */
        out.println("   -- a line sold once and settled: the bank's share of its discount is its own purchase's");
        if (!fixture("fixture: the treasury sold a twenty-year bond between the presses", line != null && twinFix.line() != null)) return;
        close("a fresh line's settle re-strikes nothing", bank.getDiscountRestruck(), 0, 0);
        Bank.EquityMovement fresh = bank.equityMovement();
        close("...its equity's movement leaves nothing unexplained", fresh.residual(), 0, Math.max(1e-6, 1e-9 * fresh.scale()));
        close("...and its equity's two parts and the preferred still add up to its equity, as they did",
                bank.equitySplitResidual(), fix.splitStart(), Math.max(1e-6, 1e-9 * Math.abs(bank.equity())));
        if (!fixture("fixture: the households and the bank each hold a material part of the line",
                line.householdPrincipal() > MATERIAL_PART * line.getOustandingPrincipal()
                    && line.bankPrincipal() > MATERIAL_PART * line.getOustandingPrincipal())) return;
        String goingIn = firstDifference(cityFigures(city), cityFigures(twin));
        if (!goingIn.isEmpty()) out.println("   first figure apart going in: " + goingIn);
        assertTrue("fixture: the twin is the same city going in", goingIn.isEmpty() && fix.splitStart() == twinFix.splitStart());

        /* ---- the same line, reopened at another price ---- */
        out.println("   -- the rates up four points, the same line reopened and settled the next month, in the city and in its twin");
        double hhPerFaceBefore = perFace(line, Debt.Holder.HOUSEHOLDS);
        Reopened re = reopen(city, line), reTwin = reopen(twin, twinFix.line());
        if (!fixture("fixture: both played markets quote the reopened sale", re.quoted() && reTwin.quoted())) return;
        assertTrue("the second sale reopens the same line, whose households held part going in",
                re.sameLine() && re.faceAfter() > re.faceBefore() + 1e-6 && re.heldBefore() > 0);
        assertTrue("fixture: ...the households' own discount is something to keep: it is on the line before the reopening", hhPerFaceBefore > 0);
        closeRel("the reopening did not re-blend the households' own discount per face of the line (BK2)",
                perFace(line, Debt.Holder.HOUSEHOLDS), hhPerFaceBefore, 1e-12);
        assertTrue(String.format("fixture: ...at a clearly different price, the line's discount per unit of face %.4f to %.4f",
                re.perFaceBefore(), re.perFaceAfter()), re.perFaceAfter() > re.perFaceBefore() + .01);
        assertTrue("fixture: ...and the twin's line was reopened to the same face and the same price",
                re.faceAfter() == reTwin.faceAfter() && re.perFaceAfter() == reTwin.perFaceAfter() && reTwin.sameLine());

        double splitBefore = bank.equitySplitResidual();
        double unearnedBefore = bank.getUnearnedDiscount(), bookBefore = bank.getCityBook(), cashBefore = bank.getCash();
        Edge[] edge = watchSettle(city, line);
        MoneyAudit.Result settled = play(city);
        city.settleProbeForTest = null;
        MoneyAudit.Result settledTwin = play(twin);
        Bank.EquityMovement moved = bank.equityMovement();
        double restruck = bank.getDiscountRestruck(), tolerance = Math.max(1e-6, 1e-9 * moved.scale());
        double equityTol = Math.max(1e-6, 1e-9 * Math.abs(bank.equity()));
        Edge before = edge[0], after = edge[1];
        double bankFaceTaken = after.faceOf(Debt.Holder.BANK) - before.faceOf(Debt.Holder.BANK), bankPaid = before.bankPaid(after);
        double bankOwnRose = after.discountOf(Debt.Holder.BANK) - before.discountOf(Debt.Holder.BANK);
        double hhFaceTaken = after.faceOf(Debt.Holder.HOUSEHOLDS) - before.faceOf(Debt.Holder.HOUSEHOLDS);
        double hhPaid = before.paid(Debt.Holder.HOUSEHOLDS, after);
        out.printf("   the line's discount per face %.4f to %.4f; the bank's unearned discount $%,.4fk to $%,.4fk,"
                        + " its book $%,.4fk to $%,.4fk, its cash $%,.4fk to $%,.4fk%n"
                        + "   the discount re-struck $%,.6fk; the movement's residual %.9f on %,.0fk; the twin's split after %.9f,"
                        + " the city's %.9f (before the month %.9f)%n"
                        + "   at the settle the bank took $%,.4fk of face for $%,.4fk and its own discount on the line rose $%,.6fk;"
                        + " the households took $%,.4fk for $%,.4fk, their own per face %.6f to %.6f%n",
                re.perFaceBefore(), re.perFaceAfter(), unearnedBefore, bank.getUnearnedDiscount(), bookBefore, bank.getCityBook(),
                cashBefore, bank.getCash(), restruck, moved.residual(), moved.scale(), twinBank.equitySplitResidual(),
                bank.equitySplitResidual(), splitBefore, bankFaceTaken, bankPaid, bankOwnRose, hhFaceTaken, hhPaid,
                before.discountOf(Debt.Holder.HOUSEHOLDS) / before.faceOf(Debt.Holder.HOUSEHOLDS),
                after.discountOf(Debt.Holder.HOUSEHOLDS) / after.faceOf(Debt.Holder.HOUSEHOLDS));
        assertTrue("the households took their share of the reopening at the settle",
                line.householdPrincipal() > re.heldBefore());
        close("the reopened settle re-strikes nothing: each holder's own discount moved with its own face and its own price",
                restruck, 0, tolerance);
        close("...so the movement's own re-strike is nothing", moved.discountRestruck(), 0, tolerance);
        close("...and the gains on the city's paper are the twin's",
                bank.thisMonth(Bank.Line.PAPER_GAINS), twinBank.thisMonth(Bank.Line.PAPER_GAINS), 0);
        close("...the twin, which books no re-strike, booked none", twinBank.getDiscountRestruck(), 0, 0);
        close("...so the month's movement leaves nothing unexplained", moved.residual(), 0, tolerance);
        close("...and its equity's two parts and the preferred add up to its equity", bank.equitySplitResidual(), 0, equityTol);
        close("...the twin, which books no re-strike, closes too: its split is nothing", twinBank.equitySplitResidual(), 0,
                Math.max(1e-6, 1e-9 * Math.abs(twinBank.equity())));
        close("...and its movement's residual is nothing", twinBank.equityMovement().residual(), 0,
                Math.max(1e-6, 1e-9 * twinBank.equityMovement().scale()));
        assertTrue("fixture: at the settle the bank took a material part of the sale's face and the households took more of the line",
                bankFaceTaken > MATERIAL_PART * before.unsettledFace() && hhFaceTaken > 0 && hhPaid > 0
                        && bankPaid > MATERIAL_PART * before.unsettledFace());
        closeRel("the households' own discount per face of the line is what it was before the reopening, going into the settle",
                before.discountOf(Debt.Holder.HOUSEHOLDS) / before.faceOf(Debt.Holder.HOUSEHOLDS), hhPerFaceBefore, 1e-12);
        closeRel("...the households' own discount rose by the face they took less what they paid for it",
                after.discountOf(Debt.Holder.HOUSEHOLDS) - before.discountOf(Debt.Holder.HOUSEHOLDS), hhFaceTaken - hhPaid, 1e-9);
        closeRel("the bank's book rose by exactly the face it took at the settle",
                after.bankBook() - before.bankBook(), bankFaceTaken, 1e-9);
        closeRel("...and the bank's own discount on the line rose by that face less what it paid for it",
                bankOwnRose, bankFaceTaken - bankPaid, 1e-9);
        assertTrue("the audit closed on the settle month", Math.abs(settled.residual) <= MoneyAudit.tolerance(settled.moved()));
        assertTrue("...and on the twin's", Math.abs(settledTwin.residual) <= MoneyAudit.tolerance(settledTwin.moved()));

        /* ---- no re-strike moves any figure of the city: the twin's four months, side by side ---- */
        out.println("   -- the settle month and the three after, the city beside its twin that books no re-strike (neither books any)");
        double twinSplit = twinBank.equitySplitResidual();
        String apart = firstDifference(cityFigures(city), cityFigures(twin));
        boolean same = apart.isEmpty(), whole = true, twinStaysShut = Math.abs(twinSplit) <= Math.max(1e-6, 1e-9 * Math.abs(twinBank.equity()));
        double worstResidual = Math.abs(moved.residual()), worstSplit = Math.abs(bank.equitySplitResidual());
        for (int i = 0; i < 3; i++) {
            play(city);
            play(twin);
            Bank.EquityMovement next = bank.equityMovement();
            if (same && !firstDifference(cityFigures(city), cityFigures(twin)).isEmpty()) {
                same = false;
                apart = "month +" + (i + 1) + " " + firstDifference(cityFigures(city), cityFigures(twin));
            }
            worstResidual = Math.max(worstResidual, Math.abs(next.residual()));
            worstSplit = Math.max(worstSplit, Math.abs(bank.equitySplitResidual()));
            whole &= Math.abs(next.residual()) <= Math.max(1e-6, 1e-9 * next.scale())
                    && Math.abs(bank.equitySplitResidual()) <= Math.max(1e-6, 1e-9 * Math.abs(bank.equity()));
            twinStaysShut &= Math.abs(twinBank.equitySplitResidual())
                    <= Math.max(1e-6, 1e-9 * Math.abs(twinBank.equity()));
        }
        if (!apart.isEmpty()) out.println("   first figure apart: " + apart);
        out.printf("   four months: the worst movement residual %.9f, the worst split %.9f; the twin's split %.9f, stayed shut: %b%n",
                worstResidual, worstSplit, twinBank.equitySplitResidual(), twinStaysShut);
        assertTrue("the city's and its twin's net income, tax, dividends, gains on paper, cash and equity were the same, bit for bit,"
                + " in all four months", same);
        assertTrue("three months on, the movement left nothing unexplained and the split still added up to the equity, every month", whole);
        assertTrue("...and the twin's split stayed shut too, every month", twinStaysShut);
    }

    /* ================= 13. the discount released at an issue or a trade (BD1) ================= */

    /** What the book says the bank's unearned discount is, what the bank carries and what its movement has booked as re-struck, at a moment of section 13. */
    record Standing(double book, double carried, double restruck) { }

    static Standing standing(Game g) {
        return new Standing(g.getDebtManager().bankUnearnedDiscount(), g.getBank().getUnearnedDiscount(), g.getBank().getDiscountRestruck());
    }

    /** Section 12's tolerance for the movement's residual, and for the split's. */
    static double movementTolerance(Bank b) { return Math.max(1e-6, 1e-9 * b.equityMovement().scale()); }
    static double splitTolerance(Bank b)    { return Math.max(1e-6, 1e-9 * Math.abs(b.equity())); }

    /** The first of the statement's net income, tax and gains on the city's paper that is not the twin's, bit for bit, as a sentence; empty when all three are. */
    static String linesApart(Game city, Game twin) {
        for (Bank.Line line : new Bank.Line[]{ Bank.Line.NET, Bank.Line.TAX, Bank.Line.PAPER_GAINS }) {
            double a = city.getBank().thisMonth(line), b = twin.getBank().thisMonth(line);
            if (!(a == b)) return String.format("%s: %.9f against the twin's %.9f", line, a, b);
        }
        return "";
    }

    /** What the premium reopening did to a line: whether it is the same line, the face sold, what it raised, and the line's discount left either side. */
    record Premium(boolean sameLine, double face, double proceeds, double discountBefore, double discountAfter, boolean quoted) { }

    /**
     * 13a's rise in the policy rate for the line's first sale, taken back off for its reopening. Near the floor
     * (DebtManager.MIN_POLICY_RATE) a cut from where the city stands barely moves the twenty-year yield, less than
     * the coupon's step (Auction.COUPON_STEP); a line struck four points up stands over the rates it comes back to.
     */
    static final double PREMIUM_RISE = .04;

    /** The reopening of 13a, done the same way to the city and to its twin: the policy rate taken back down by PREMIUM_RISE (to its floor, at most) and the same line sold again between the presses, at a premium. */
    static Premium reopenAtAPremium(Game city, Debt line) {
        return reopenAtAPremium(city, line, 20, false);
    }

    /** BPM1: ...the line of this many years, callable if it is (reopeningFixture()'s seven-argument form). */
    static Premium reopenAtAPremium(Game city, Debt line, int years, boolean callable) {
        DebtManager ledger = city.getDebtManager();
        double discountBefore = line.getDiscountLeft();
        int sales = line.getSales().size();
        ledger.setPolicyRate(ledger.getPolicyRate() - PREMIUM_RISE);
        city.strikeTheCurve();
        // FS14: the premium sale's split caused as the first's was: the purse by hand, the deposit rate by the dial that sets what the households bid.
        setSpare(city.getHouseholdBalance());
        final double ask2 = Math.max(100 * PriceLevel.FACTOR, city.getHouseholdBalance().spareForPaper() * .2);
        splitTheSale(city, ask2, years);
        DebtQuote quote = city.quoteLongBond(ask2, years, 100 * PriceLevel.FACTOR, Auction.Cap.DEFAULT, callable);
        int pieces = ledger.getDebt().size();
        quietly(() -> city.handleLongBondLogic(ask2, years, 100 * PriceLevel.FACTOR, Auction.Cap.DEFAULT, callable));
        boolean same = ledger.getDebt().size() == pieces && ledger.benchmarkLine(years, callable) == line && line.getSales().size() == sales + 1;
        Debt.Sale sale = line.getSales().get(line.getSales().size() - 1);
        return new Premium(same, sale.getFace(), sale.getProceeds(), discountBefore, line.getDiscountLeft(), !quote.isEmpty());
    }

    static void theDiscountReleased() throws Exception {
        out.println("\n--- 13. the line's discount at an issue or a trade (BD1): each holder's own moves with its face, so nothing is"
                + " re-struck where it happens, the bank's unearned discount is the book's, and no figure of the city moved ---");
        thePremium();
        thePremiumPastOwnDiscount();
        theDeskOnAnUnsettledLine();
        theBuybackBeforeTheSettle();
    }

    /** 13a: the same line reopened at a premium between the presses: the premium is the unsettled sale's until the settle, which takes it off the bank's own discount on the line (BK2). */
    static void thePremium() throws Exception {
        out.println("   -- 13a. the same line reopened at a premium between the presses, in the city and in its twin");
        Reopening fix = reopeningFixture("holderscheck-premium", false, PREMIUM_RISE);
        Reopening twinFix = reopeningFixture("holderscheck-premium-twin", true, PREMIUM_RISE);
        Game city = fix.city(), twin = twinFix.city();
        Bank bank = city.getBank(), twinBank = twin.getBank();
        Debt line = fix.line(), twinLine = twinFix.line();

        Standing going = standing(city), twinGoing = standing(twin);
        double splitGoingIn = bank.equitySplitResidual();
        if (!fixture("fixture: the bank holds part of a settled line, the line has discount left and the book carries the bank's share of it",
                line != null && line.bankPrincipal() > MATERIAL_PART * line.getOustandingPrincipal() && line.getDiscountLeft() > 0 && going.book() > 0)) return;
        close("fixture: ...the bank's unearned discount is the book's going in, in the city", going.carried(), going.book(), 1e-9);
        assertTrue("fixture: ...and the twin's is the same city", going.book() == twinGoing.book() && going.carried() == twinGoing.carried());
        double bankOwnBefore = line.discountOf(Debt.Holder.BANK);

        Premium p = reopenAtAPremium(city, line), pTwin = reopenAtAPremium(twin, twinLine);
        Standing after = standing(city), twinAfter = standing(twin);
        double tolerance = movementTolerance(bank), splitTol = splitTolerance(bank);
        out.printf("   a sale of $%,.4fk face raised $%,.4fk; the line's discount left $%,.6fk to $%,.6fk, the unsettled sale's discount"
                        + " $%,.6fk; the bank's own discount on the line $%,.6fk to $%,.6fk%n",
                p.face(), p.proceeds(), p.discountBefore(), p.discountAfter(), line.unsettledDiscount(), bankOwnBefore,
                line.discountOf(Debt.Holder.BANK));
        if (!fixture("fixture: both played markets quote the premium reopening", p.quoted() && pTwin.quoted())) return;
        assertTrue("the premium sale reopens the same line with positive face", p.sameLine() && p.face() > 0);
        if (!fixture("fixture: the played reopening sells over its face", p.proceeds() > p.face() + 1e-6)) return;
        closeRel("fixture: ...the premium is the unsettled sale's discount, below nothing: its face less what it raised",
                line.unsettledDiscount(), p.face() - p.proceeds(), 1e-9);
        assertTrue("fixture: ...so the line's discount left did not move at the sale: the premium is nobody's until the settle",
                p.discountAfter() == p.discountBefore());
        assertTrue("fixture: ...and the twin's line was reopened to the same face, price and discount",
                pTwin.sameLine() && p.face() == pTwin.face() && p.proceeds() == pTwin.proceeds() && p.discountAfter() == pTwin.discountAfter());

        /* ---- at once, before any month is played ---- */
        out.println("   -- at once, before any month is played");
        Bank.EquityMovement now = bank.equityMovement();
        close("nothing was re-struck at the sale: the premium waits for the settle", after.restruck() - going.restruck(), 0, tolerance);
        close("...the bank's own discount on the line did not move", line.discountOf(Debt.Holder.BANK), bankOwnBefore, 0);
        closeRel("...nor did the book's figure for the bank", after.book(), going.book(), 1e-12);
        close("the bank's unearned discount is the book's", after.carried(), after.book(), 1e-12);
        close("...its equity's movement leaves nothing unexplained", now.residual(), 0, tolerance);
        close("...and its equity's two parts and the preferred add up to its equity", bank.equitySplitResidual(), splitGoingIn, splitTol);
        close("...the twin, which books none, booked none", twinAfter.restruck(), 0, 0);
        close("...and carries the book's figure too: nothing was re-struck for the two to differ by",
                twinAfter.carried(), twinAfter.book(), 1e-12);
        String apartNow = linesApart(city, twin);
        if (!apartNow.isEmpty()) out.println("   first line apart: " + apartNow);
        assertTrue("the statement's net income, tax and gains on the city's paper are the twin's, at once", apartNow.isEmpty());

        /* ---- the settle month ---- */
        out.println("   -- the month played: the reopening settles, the bank's premium taken off its own discount on the line");
        Edge[] edge = watchSettle(city, line);
        MoneyAudit.Result settled = play(city);
        city.settleProbeForTest = null;
        MoneyAudit.Result settledTwin = play(twin);
        Bank.EquityMovement moved = bank.equityMovement(), twinMoved = twinBank.equityMovement();
        double monthRestruck = bank.getDiscountRestruck();
        double afterTol = movementTolerance(bank), afterSplitTol = splitTolerance(bank);
        Edge before = edge[0], settle = edge[1];
        double bankFaceTaken = settle.faceOf(Debt.Holder.BANK) - before.faceOf(Debt.Holder.BANK), bankPaid = before.bankPaid(settle);
        double bankPremium = bankPaid - bankFaceTaken, bankOwn = before.discountOf(Debt.Holder.BANK);
        double shortfall = Math.max(0, bankPremium - bankOwn);
        out.printf("   the book's figure $%,.6fk to $%,.6fk, the bank's carried $%,.6fk to $%,.6fk, re-struck at the sale $%,.6fk;"
                        + " at once: residual %.9f%n"
                        + "   the month played: the bank took $%,.4fk of face for $%,.4fk, a premium of $%,.6fk over its own discount on the line"
                        + " of $%,.6fk (short of it by $%,.6fk); the settle re-struck $%,.6fk, the residual %.9f on %,.0fk, the split %.9f;"
                        + " the twin's residual %.9f, its split %.9f%n",
                going.book(), after.book(), going.carried(), after.carried(), after.restruck() - going.restruck(),
                now.residual(), bankFaceTaken, bankPaid, bankPremium, bankOwn, shortfall, monthRestruck, moved.residual(),
                moved.scale(), bank.equitySplitResidual(), twinMoved.residual(), twinBank.equitySplitResidual());
        assertTrue("fixture: the bank paid more than the face it took at the settle: a premium", bankPremium > 0);
        /*
         * BPM1's rule, whichever side of its own discount the premium lands (HF1, 2026-12-05). These two lines were BK2's: the
         * premium floored at nothing and the shortfall re-struck. BPM1 made the bank's discount signed (Debt.setDiscount(): a
         * premium carried and amortised, the OCC's Bank Accounting Advisory Series, 1A question 16) and restated 13a extra, the
         * premium past the bank's own discount, but not these, which held only while the played reopening's premium stayed inside
         * it. On HF1's path it passed it by $0.064k, and the model did as 13a extra says (the carried premium, nothing re-struck).
         */
        out.printf("   the premium %s the bank's own discount on the line%n", shortfall > 0 ? "passed" : "stayed inside");
        close("the bank's premium came off its own discount on the line, signed: below nothing by any premium past it, carried (BPM1)",
                settle.discountOf(Debt.Holder.BANK), bankOwn - bankPremium, 1e-9 * Math.max(1, Math.abs(bankOwn)));
        close("...so the settle re-strikes nothing: what the bank paid over the face is its cost, not its loss (BPM1)",
                monthRestruck, 0, afterTol);
        close("the month's movement leaves nothing unexplained", moved.residual(), 0, afterTol);
        close("...and its equity's two parts and the preferred add up to its equity", bank.equitySplitResidual(), 0, afterSplitTol);
        assertTrue("...the audit closed on the month", Math.abs(settled.residual) <= MoneyAudit.tolerance(settled.moved()));
        assertTrue("...and on the twin's", Math.abs(settledTwin.residual) <= MoneyAudit.tolerance(settledTwin.moved()));
        close("...the twin, which books none, closes as the city's re-strike leaves it: its split is that, and nothing else",
                twinBank.equitySplitResidual(), -monthRestruck, Math.max(1e-6, 1e-9 * Math.max(Math.abs(monthRestruck), Math.abs(twinBank.equity()))));
        close("...and its movement left only that unexplained", twinMoved.residual(), monthRestruck,
                Math.max(1e-6, 1e-9 * Math.max(Math.abs(monthRestruck), twinMoved.scale())));
        String apart = firstDifference(cityFigures(city), cityFigures(twin));
        if (!apart.isEmpty()) out.println("   first figure apart: " + apart);
        assertTrue("the city's and its twin's net income, tax, dividends, gains on paper, cash and equity were the same, bit for bit,"
                + " in the month", apart.isEmpty());
    }

    /**
     * BK2b: the bank's premium exceeds its own discount. Until BPM1 the clamp's loss went to retained, outside income; since BPM1 the
     * bank carries the premium (its own discount below nothing, amortised over the life: the OCC's Bank Accounting Advisory Series,
     * 1A question 16), so nothing is re-struck and the twin that books no re-strike is the city, bit for bit. BondPremiumCheck section 1
     * is this reopening's whole proof: the cash, the face, the coupon, the yield and the carrying amount either side of the settle.
     */
    static void thePremiumPastOwnDiscount() throws Exception {
        out.println("   -- 13a extra. a small first sale, then a premium beyond the bank's own discount");
        Reopening fix = reopeningFixture("holderscheck-premium-past-own", false, PREMIUM_RISE, .001);
        Reopening twinFix = reopeningFixture("holderscheck-premium-past-own-twin", true, PREMIUM_RISE, .001);
        Game city = fix.city(), twin = twinFix.city();
        Debt line = fix.line(), twinLine = twinFix.line();
        assertTrue("fixture: both small first sales made a settled line", line != null && twinLine != null);
        if (line == null || twinLine == null) return;
        Bank bank = city.getBank(), twinBank = twin.getBank();
        assertTrue("fixture: the bank owns positive discount before the premium sale", line.discountOf(Debt.Holder.BANK) > 0);
        Premium sale = reopenAtAPremium(city, line), twinSale = reopenAtAPremium(twin, twinLine);
        assertTrue("fixture: both markets reopen the same line at a premium",
                sale.quoted() && twinSale.quoted() && sale.sameLine() && twinSale.sameLine()
                        && sale.proceeds() > sale.face() && twinSale.proceeds() > twinSale.face());
        Edge[] edges = watchSettle(city, line);
        MoneyAudit.Result audit = play(city);
        city.settleProbeForTest = null;
        MoneyAudit.Result twinAudit = play(twin);
        Edge before = edges[0], after = edges[1];
        double face = after.faceOf(Debt.Holder.BANK) - before.faceOf(Debt.Holder.BANK);
        double premium = before.bankPaid(after) - face;
        double own = before.discountOf(Debt.Holder.BANK), shortfall = premium - own;
        out.printf("   bank premium $%,.9fk, own discount $%,.9fk, shortfall $%,.9fk, re-struck $%,.9fk%n",
                premium, own, shortfall, bank.getDiscountRestruck());
        assertTrue("fixture: the bank bought face and paid a premium larger than its positive own discount",
                face > 0 && own > 0 && shortfall > MoneyAudit.CENT);
        close("the settle takes the bank's own discount on this line below nothing by the premium past it: the premium carried (BPM1)",
                after.discountOf(Debt.Holder.BANK), -shortfall, movementTolerance(bank));
        close("nothing is re-struck: what it paid over face is its cost, not its loss",
                bank.getDiscountRestruck(), 0, movementTolerance(bank));
        close("...and the equity movement names no re-strike", bank.equityMovement().discountRestruck(), 0, movementTolerance(bank));
        close("retained earnings are the twin's, which books no re-strike: neither lost the premium",
                bank.retainedEarnings() - twinBank.retainedEarnings(), 0, splitTolerance(bank));
        close("the bank's carried unearned discount agrees with the holders' book",
                bank.getUnearnedDiscount(), city.getDebtManager().bankUnearnedDiscount(), movementTolerance(bank));
        close("the equity movement closes with no premium loss in it", bank.equityMovement().residual(), 0, movementTolerance(bank));
        assertTrue("the bank's equity split is known", bank.knowsEquitySplit());
        close("paid-in capital, retained earnings and preferred foot to equity", bank.equitySplitResidual(), 0, splitTolerance(bank));
        close("the twin's movement closes too: with nothing to re-strike, the switch that books none changes nothing",
                twinBank.equityMovement().residual(), 0, movementTolerance(twinBank));
        close("...and the twin's split foots", twinBank.equitySplitResidual(), 0, splitTolerance(twinBank));
        assertTrue("income, tax, dividends, paper gains, treasury cash and equity agree with the twin bit for bit",
                firstDifference(cityFigures(city), cityFigures(twin)).isEmpty());
        assertTrue("the premium city's audit closes", Math.abs(audit.residual) <= MoneyAudit.tolerance(audit.moved()));
        assertTrue("...and the twin's audit closes", Math.abs(twinAudit.residual) <= MoneyAudit.tolerance(twinAudit.moved()));
    }

    /** 13b: the desk buying the households' paper of a line with a sale unsettled is handed the households' own discount per face, which is what the book moves by (BK2). */
    static void theDeskOnAnUnsettledLine() throws Exception {
        out.println("   -- 13b. the desk buying the households' paper of a line with a sale unsettled, in the city and in its twin");
        Reopening fix = reopeningFixture("holderscheck-desk", false);
        Reopening twinFix = reopeningFixture("holderscheck-desk-twin", true);
        Game city = fix.city(), twin = twinFix.city();
        Bank bank = city.getBank(), twinBank = twin.getBank();
        Debt line = fix.line(), twinLine = twinFix.line();
        DebtManager ledger = city.getDebtManager();
        HouseholdBalance hb = city.getHouseholdBalance(), twinHb = twin.getHouseholdBalance();

        // The rates up four points, the same line sold again at a discount and left unsettled: the sale carries more discount
        // per face than the line's settled part.
        Reopened re = reopen(city, line), reTwin = reopen(twin, twinLine);
        Debt.Sale sale = line.getSales().get(line.getSales().size() - 1);
        double saleDiscountPerFace = 1 - sale.getProceeds() / sale.getFace();
        assertTrue("fixture: the second sale reopened the same line and it is unsettled: the market owes for it",
                re.sameLine() && reTwin.sameLine() && line.unsettledFace() > 0 && line.getSettleDue() > 0);
        assertTrue(String.format("fixture: ...at a clearly heavier discount per face than the settled part's, %.4f against %.4f",
                saleDiscountPerFace, re.perFaceBefore()), saleDiscountPerFace > re.perFaceBefore() + .01);
        double heldBefore = line.householdPrincipal();
        assertTrue("fixture: ...and the households hold part of the line, all the paper they hold",
                heldBefore > 0 && Math.abs(ledger.householdPrincipal() - heldBefore) <= 1e-9 * Math.max(1, heldBefore));

        // The desk, by the public path the spread's going takes: HOME_SPEED of what the households who decide hold.
        Standing going = standing(city), twinGoing = standing(twin);
        double splitGoingIn = bank.equitySplitResidual();
        close("fixture: the bank's unearned discount is the book's going in", going.carried(), going.book(), 1e-9);
        // BK2: what the desk is handed with the face is the households' own discount per face, read before the trade, times the face sold;
        // the line's pooled discount per face (the sale's heavier discount in it) is what main handed, and is read here to tell the two apart.
        double hhPerFace = perFace(line, Debt.Holder.HOUSEHOLDS), pooledPerFace = line.getDiscountLeft() / line.getOustandingPrincipal();
        double raised = hb.sellPaperForSpread(0, bank.depositRate());
        double twinRaised = twinHb.sellPaperForSpread(0, twinBank.depositRate());
        Standing after = standing(city), twinAfter = standing(twin);
        double sold = heldBefore - line.householdPrincipal();
        double handed = hhPerFace * sold;                 // what the desk is handed with the face: the sellers' (the households') own discount
        double pooledHanded = pooledPerFace * sold;      // ...and what the line's one pool would have handed with it
        double bookRose = after.book() - going.book();    // what the book's figure for the bank rose by
        double tolerance = movementTolerance(bank), splitTol = splitTolerance(bank);
        out.printf("   the desk bought $%,.4fk of face for $%,.4fk; handed $%,.6fk of discount (the line's pool would have handed $%,.6fk),"
                        + " the book's figure rose by $%,.6fk%n",
                sold, raised, handed, pooledHanded, bookRose);
        assertTrue("fixture: the desk bought some of the households' paper of the line, in the city and in its twin",
                sold > 0 && raised > 0 && twinRaised == raised && twinHb.totalPaper() == hb.totalPaper());
        assertTrue("fixture: ...and the households' own discount is not the line's pool per face: far over what the movement's tolerance would pass",
                Math.abs(handed - pooledHanded) > 100 * tolerance);
        assertTrue("fixture: ...and the two books of the households' paper still agree", booksAgree(city) && booksAgree(twin));
        // BPM1: the desk takes the face at its cost, so the book's figure rises by the face less what the bank paid (Debt.sell()),
        // not by the households' own discount: theirs leaves with their face.
        // ...to the face's rounding: at a ratio of one the two are both rounding (-2.8e-15 against -1.1e-14 on the first run), which a
        // relative reading cannot pass.
        close("the book's figure for the bank rose by exactly the face the desk bought less what it paid: its own, at cost (BPM1)",
                bookRose, sold - raised, 1e-9 * Math.max(1, sold));
        closeRel("...and the households' own discount per face of what they keep did not move",
                perFace(line, Debt.Holder.HOUSEHOLDS), hhPerFace, 1e-12);

        /* ---- at once, before the settle ---- */
        out.println("   -- at once, before the settle");
        Bank.EquityMovement now = bank.equityMovement();
        double splitNow = bank.equitySplitResidual();
        close("the bank's unearned discount is the book's", after.carried(), after.book(), 1e-9);
        close("...nothing is re-struck: the desk took the face at its cost, and the carried and book figures rose by that alike",
                after.restruck() - going.restruck(), 0, tolerance);
        close("...its equity's movement leaves nothing unexplained", now.residual(), 0, tolerance);
        close("...and its equity's two parts and the preferred add up to its equity", bank.equitySplitResidual(), splitGoingIn, splitTol);
        close("...the twin, which books none, booked none", twinAfter.restruck(), 0, 0);
        close("...and carries the book's figure too: nothing was re-struck for the two to differ by",
                twinAfter.carried(), twinAfter.book(), 1e-9);
        String apartNow = linesApart(city, twin);
        if (!apartNow.isEmpty()) out.println("   first line apart: " + apartNow);
        assertTrue("the statement's net income, tax and gains on the city's paper are the twin's, at once", apartNow.isEmpty());

        /* ---- the settle month ---- */
        out.println("   -- the month played: the unsettled sale settles, and the settle re-strikes nothing either");
        MoneyAudit.Result settled = play(city), settledTwin = play(twin);
        Bank.EquityMovement moved = bank.equityMovement(), twinMoved = twinBank.equityMovement();
        double restruckAtOnce = after.restruck() - going.restruck(), monthRestruck = bank.getDiscountRestruck();
        out.printf("   at once: the re-strike $%,.6fk, residual %.9f, split %.9f; the month played: the settle re-struck $%,.6fk,"
                        + " the residual %.9f on %,.0fk, the split %.9f; the twin's residual %.9f, its split %.9f%n",
                restruckAtOnce, now.residual(), splitNow, monthRestruck, moved.residual(), moved.scale(),
                bank.equitySplitResidual(), twinMoved.residual(), twinBank.equitySplitResidual());
        close("the settle re-strikes nothing: the month's re-strike is nothing", monthRestruck, 0, movementTolerance(bank));
        close("...so the month's movement leaves nothing unexplained", moved.residual(), 0, movementTolerance(bank));
        close("...and its equity's two parts and the preferred add up to its equity", bank.equitySplitResidual(), 0, splitTolerance(bank));
        assertTrue("...the audit closed on the month", Math.abs(settled.residual) <= MoneyAudit.tolerance(settled.moved()));
        assertTrue("...and on the twin's", Math.abs(settledTwin.residual) <= MoneyAudit.tolerance(settledTwin.moved()));
        close("...the twin, which books none, closes too: its split is nothing", twinBank.equitySplitResidual(), 0,
                Math.max(1e-6, 1e-9 * Math.abs(twinBank.equity())));
        close("...and its movement's residual is nothing", twinMoved.residual(), 0, Math.max(1e-6, 1e-9 * twinMoved.scale()));
        String apart = firstDifference(cityFigures(city), cityFigures(twin));
        if (!apart.isEmpty()) out.println("   first figure apart: " + apart);
        assertTrue("the city's and its twin's net income, tax, dividends, gains on paper, cash and equity were the same, bit for bit,"
                + " in the month", apart.isEmpty());
    }

    /** What 13c's round trip did: whether the piece was new and all unsettled, its face and discount, the bank's book and carried discount going into the buyback, what the buyback took and the bank's share of it, and whether the piece left the books. */
    record UnsettledBuyback(boolean fresh, double face, double discount, double book, double carried,
                            double taken, double bankFace, boolean gone) { }

    /** BA1: the discount a year's bill raising this cash would carry, as the quote has it: its face less the cash it brings, the fixed fee of the issue in it. */
    static double billDiscount(Game city, double cash) {
        DebtQuote q = city.quoteTBill(cash, 12, PriceLevel.FACTOR);
        return q.faceValue() - q.cashReceived();
    }

    /** 13c's round trip, done the same way to the city and to its twin: a year's bill of a fifth of the bank's book sold between the presses and bought straight back whole, before its settle. */
    static UnsettledBuyback sellAndBuyBackBeforeTheSettle(Game city) {
        DebtManager ledger = city.getDebtManager();
        Bank bank = city.getBank();
        // BA1, 2026-11-04: the section's condition is a bank whose book covers the face it sells back AND whose unearned discount covers the
        // piece's. A fifth of the book was a bill whose discount the bank carried on main (0.678k of discount against 0.698k carried, on a
        // book of 58.3k); under BA1 the bank's book is 30.6k and it carries 0.364k, and a fifth of it is a bill of 0.509k of discount
        // (6.65k of face, 7.6%), of which the fixed fee of an issue is 0.311k. The bank cannot carry less than nothing, so the sale's release
        // of the piece's whole discount clamped at what it carried, and the identity missed by the shortfall, 0.144315k to the digit. The
        // bill is halved until its discount (the quote's face less its cash, the fee in it) is within what the bank carries.
        double ask0 = .2 * bank.getCityBook();
        for (int halvings = 0; halvings < 30 && billDiscount(city, ask0) > bank.getUnearnedDiscount(); halvings++) ask0 /= 2;
        final double ask = ask0;
        java.util.List<Debt> had = new java.util.ArrayList<>(ledger.getDebt());
        quietly(() -> city.handleTBillLogic(ask, 12, PriceLevel.FACTOR));
        Debt piece = newPiece(ledger, had);
        if (piece == null) return new UnsettledBuyback(false, 0, 0, 0, 0, 0, 0, false);
        double face = piece.getOustandingPrincipal();
        boolean fresh = Math.abs(piece.unsettledFace() - face) <= 1e-9 * Math.max(1, face);
        double discount = piece.getDiscountLeft(), book = bank.getCityBook(), carried = bank.getUnearnedDiscount();
        Buyback.Result back = city.buyBack(piece, 1e12, Double.NaN);
        return new UnsettledBuyback(fresh, face, discount, book, carried, back.takenFace(), back.bankFace(),
                !ledger.getDebt().contains(piece));
    }

    /**
     * 13c: a fresh piece closed before its settle cancels its unpaid sale at the original proceeds (BS1).
     * The bank's paid holdings and carried discount stay in place. The bank's equity split holds through the
     * cancellation and both following months, in the city and in its twin with re-strikes switched off.
     */
    static void theBuybackBeforeTheSettle() throws Exception {
        out.println("   -- 13c. a fresh unpaid sale cancelled before its settle, in the city and in its twin");
        Reopening fix = reopeningFixture("holderscheck-unsettled-buyback", false, 0, .15, BILL_FLOORS_CARRIED);
        Reopening twinFix = reopeningFixture("holderscheck-unsettled-buyback-twin", true, 0, .15, BILL_FLOORS_CARRIED);
        Game city = fix.city(), twin = twinFix.city();
        Bank bank = city.getBank(), twinBank = twin.getBank();
        double splitAtStart = bank.equitySplitResidual(), twinSplitAtStart = twinBank.equitySplitResidual();
        double restruckBefore = bank.getDiscountRestruck();
        UnsettledBuyback u = sellAndBuyBackBeforeTheSettle(city), uTwin = sellAndBuyBackBeforeTheSettle(twin);
        double restruckAtOnce = bank.getDiscountRestruck() - restruckBefore;
        double splitAfterBuyback = bank.equitySplitResidual() - splitAtStart, tolerance = splitTolerance(bank);
        double faceTol = 1e-6 * Math.max(1, u.face());
        out.printf("   a year's bill of $%,.4fk face sold with $%,.6fk of discount; the bank's book $%,.4fk, its unearned discount"
                + " $%,.6fk; cancelled whole, paid bank face $%,.4fk, re-struck $%,.6fk%n",
                u.face(), u.discount(), u.book(), u.carried(), u.bankFace(), restruckAtOnce);
        assertTrue("fixture: a new piece was sold between the presses, all of it unsettled, its discount far over the tolerance",
                u.fresh() && u.face() > 0 && u.discount() > 100 * tolerance);
        assertTrue("fixture: ...the bank has existing paid paper and discount exceeding the cancelled sale's",
                u.book() >= u.face() && u.carried() >= u.discount());
        assertTrue("fixture: ...cancelled straight back whole, with no paid bank face, and off the books",
                u.gone() && Math.abs(u.taken() - u.face()) <= faceTol && u.bankFace() == 0);
        assertTrue("fixture: ...and the twin's the same, bit for bit", u.equals(uTwin));

        close("the buyback re-struck nothing", restruckAtOnce, 0, 0);
        MoneyAudit.Result first = play(city), firstTwin = play(twin), second = play(city), secondTwin = play(twin);
        double splitAfter = bank.equitySplitResidual() - splitAtStart, twinSplitAfter = twinBank.equitySplitResidual() - twinSplitAtStart;
        out.printf("   the bank's split moved $%,.6fk by the buyback and $%,.6fk two months on; the twin's $%,.6fk%n",
                splitAfterBuyback, splitAfter, twinSplitAfter);
        close("two months on, the cancellation has preserved the bank's equity split",
                splitAfter, 0, tolerance);
        close("...and the twin's (main before BK1) too", twinSplitAfter, 0, tolerance);
        boolean closed = true;
        for (MoneyAudit.Result r : new MoneyAudit.Result[]{ first, firstTwin, second, secondTwin }) {
            closed &= Math.abs(r.residual) <= MoneyAudit.tolerance(r.moved());
        }
        assertTrue("...the audit closed on both months, in the city and in the twin", closed);
        String apart = firstDifference(cityFigures(city), cityFigures(twin));
        if (!apart.isEmpty()) out.println("   first figure apart: " + apart);
        assertTrue("the city's and its twin's net income, tax, dividends, gains on paper, cash and equity were the same, bit for bit,"
                + " two months on", apart.isEmpty());
    }

    /* ================= 14. the rounding floor on a holder's face (RT1) ================= */

    /** A piece of term paper by itself, sold to nobody: 1,000 of face, all of it the bank's, for the moves below to take from and give back to. */
    static LongTermBond loosePiece() { return new LongTermBond(1_000, 120, 1, .05); }

    static void theHoldingFloor() {
        out.println("\n--- 14. a holder left within HOLDING_ROUNDING of the face moved holds none, and one left more holds it (RT1) ---");
        // The businesses' holding and the desk's take as Game.desksBuysFirmPaper() struck them, pro rata: an ulp or two apart.
        final double held = 1.9513822214670675, taken = 1.951382221467067;
        final double hair = Math.max(0, held - taken);             // what the rule before RT1, Math.max(0, held + face), left them
        out.printf("   the desk took %s of the businesses' %s: the old rule left them %.3g of face, the floor on a take that size is %.3g%n",
                taken, held, hair, Debt.HOLDING_ROUNDING * taken);
        LongTermBond piece = loosePiece();
        piece.moveToHouseholds(200); piece.moveToCentralBank(100); piece.moveToWorld(50); piece.moveToFirms(held);
        assertTrue("fixture: the businesses hold exactly the face the desk takes all but an ulp or two of", piece.firmPrincipal() == held);
        assertTrue("fixture: the old rule would have left them a hair above nothing, and the hair is under the floor on the face moved",
                hair > 0 && hair <= Debt.HOLDING_ROUNDING * taken);
        piece.moveToFirms(-taken);
        assertTrue("a sale meant to take all a holder holds, struck an ulp short, leaves it none", piece.firmPrincipal() == 0);

        LongTermBond half = loosePiece();
        half.moveToFirms(held);
        half.moveToFirms(-held / 2);
        assertTrue("a sale of part of a holding leaves the rest, exactly: not snapped", half.firmPrincipal() == held / 2);

        // From above the floor a remainder is the holder's; both figures are built from the constant, not typed.
        final double above = 10 * Debt.HOLDING_ROUNDING * taken, below = .5 * Debt.HOLDING_ROUNDING * taken;
        LongTermBond kept = loosePiece(), snapped = loosePiece();
        kept.moveToFirms(taken + above);
        kept.moveToFirms(-taken);
        snapped.moveToFirms(taken + below);
        snapped.moveToFirms(-taken);
        assertTrue("a remainder of ten times the floor stays: above nothing, and within an ulp of the " + above + " it was built as (the sum rounds)",
                kept.firmPrincipal() > 0 && Math.abs(kept.firmPrincipal() - above) <= Math.ulp(taken));
        assertTrue("...and one of half the floor, built the same way, is snapped to none", below > 0 && snapped.firmPrincipal() == 0);

        // Every holder's move goes through the same rule, and so does the buyback's.
        LongTermBond hh = loosePiece(), cb = loosePiece(), world = loosePiece(), bought = loosePiece();
        hh.moveToHouseholds(held);    hh.moveToHouseholds(-taken);
        cb.moveToCentralBank(held);   cb.moveToCentralBank(-taken);
        world.moveToWorld(held);      world.moveToWorld(-taken);
        bought.moveToFirms(held);     bought.retirePart(0, 0, taken, 0);
        assertTrue("the same holds for the households", hh.householdPrincipal() == 0);
        assertTrue("...and the central bank", cb.centralBankPrincipal() == 0);
        assertTrue("...and the world", world.worldPrincipal() == 0);
        assertTrue("...and for a buyback that takes the businesses' paper by the same ulp-short face (retirePart)", bought.firmPrincipal() == 0);

        // At the founding's price level the same sale is FACTOR times the figure, and the floor is a share of the face moved.
        final double heldF = held * PriceLevel.FACTOR, takenF = taken * PriceLevel.FACTOR, aboveF = 10 * Debt.HOLDING_ROUNDING * takenF;
        LongTermBond founding = new LongTermBond(1_000 * PriceLevel.FACTOR, 120, 1, .05);
        founding.moveToFirms(heldF);
        assertTrue("fixture: scaled by the founding's FACTOR the old rule still leaves a hair above nothing", Math.max(0, heldF - takenF) > 0);
        founding.moveToFirms(-takenF);
        assertTrue("at the founding's price level as at today's, the ulp-short sale leaves the businesses none: the floor is a share of the face moved",
                founding.firmPrincipal() == 0);
        assertTrue("fixture: ten times the floor at that scale is under HOLDING_ROUNDING itself, which a fixed floor would have snapped",
                aboveF < Debt.HOLDING_ROUNDING);
        assertTrue("...yet it stays, because the floor is a share of the face moved", Debt.moved(takenF + aboveF, -takenF) > 0);

        for (double scale : new double[]{1, PriceLevel.FACTOR}) {
            theBuybackDiscountFloor(scale);
            theHolderLedgers(scale);
            theFirmDeskSplit(scale, .25);
            theFirmDeskSplit(scale, 1);
        }
    }

    /** BK2b: every seller hands over all its discount when an ulp-short partial buyback snaps its kept face to none. */
    static void theBuybackDiscountFloor(double scale) {
        out.printf("   -- an ulp-short partial buyback leaves no discount on no face, scale %.15g%n", scale);
        for (Debt.Holder seller : new Debt.Holder[]{Debt.Holder.BANK, Debt.Holder.HOUSEHOLDS, Debt.Holder.FIRMS, Debt.Holder.WORLD}) {
            LongTermBond piece = ownedPiece();
            piece.redenominate(scale);
            double held = piece.heldBy(seller), own = piece.discountOf(seller), taken = Math.nextDown(held);
            double proportional = own * (taken / held);
            assertTrue(seller + ": fixture has positive discount and a positive remainder inside HOLDING_ROUNDING",
                    own > 0 && held > taken && held - taken <= Debt.HOLDING_ROUNDING * taken);
            assertTrue(seller + ": fixture's proportional discount would leave positive dust", own - proportional > 0);
            double[] before = owned(piece);
            close(seller + ": the buyback is handed the seller's whole discount", piece.unaccretedOn(seller, taken), own, 0);
            double[] sold = new double[Debt.Holder.values().length];
            sold[seller.ordinal()] = taken;
            piece.retirePart(sold[Debt.Holder.BANK.ordinal()], sold[Debt.Holder.HOUSEHOLDS.ordinal()],
                    sold[Debt.Holder.FIRMS.ordinal()], sold[Debt.Holder.WORLD.ordinal()]);
            assertTrue(seller + ": the buyback is partial: other holders still own face", piece.getOustandingPrincipal() > 0);
            assertTrue(seller + ": no more than rounding face remains", piece.heldBy(seller) <= Debt.HOLDING_ROUNDING * taken);
            close(seller + ": no discount remains on the retired holding", piece.discountOf(seller), 0, 0);
            for (Debt.Holder other : Debt.Holder.values()) {
                if (other != seller) close(seller + ": " + other + " keeps its own discount", piece.discountOf(other), before[other.ordinal()], 0);
            }

            LongTermBond part = ownedPiece();
            part.redenominate(scale);
            double keep = 10 * Debt.HOLDING_ROUNDING * held, partTaken = held - keep;
            sold[seller.ordinal()] = partTaken;
            double expected = own * Math.min(1, partTaken / held);
            assertTrue(seller + ": control keeps face above HOLDING_ROUNDING", held - partTaken > Debt.HOLDING_ROUNDING * partTaken);
            close(seller + ": the control hands over only proportional discount", part.unaccretedOn(seller, partTaken), expected, 0);
            part.retirePart(sold[Debt.Holder.BANK.ordinal()], sold[Debt.Holder.HOUSEHOLDS.ordinal()],
                    sold[Debt.Holder.FIRMS.ordinal()], sold[Debt.Holder.WORLD.ordinal()]);
            close(seller + ": the control keeps its discount above the floor", part.discountOf(seller), own - expected, 0);
        }
    }

    /** Full pro-rata takes that leave positive rounding on main, with partial takes as a control (RT1b). */
    static void theHolderLedgers(double scale) {
        out.printf("   -- the holders' own books, scale %.15g%n", scale);
        Game city = ShortSellingCheck.lineOff(new Game(GameFiles.scratch("holderscheck-floor-books")));
        EconomyManager economy = city.getEconomyManager();
        String[] sectors = {Sectors.KEYS[0], Sectors.KEYS[1]};
        double[] firmFace = {7.060103544449752 * scale, 6.77740972197304 * scale};
        double total = firmFace[0] + firmFace[1];
        double oldFirmHair = firmFace[0] - total * (firmFace[0] / total);
        if (scale == 1) assertTrue("fixture: a full sector take leaves a positive ulp on main's subtraction", oldFirmHair > 0);
        for (boolean principal : new boolean[]{true, false}) {
            for (double share : new double[]{.25, 1}) {
                OutwardInvestment book = new OutwardInvestment();
                for (int i = 0; i < sectors.length; i++) {
                    economy.setSectorCash(sectors[i], 0);
                    book.takeAllotment(sectors[i], 0, firmFace[i], economy);
                }
                double face = total * share, price = principal ? face : face * .93;
                if (principal) book.creditPaperPrincipal(face, economy);
                else book.creditPaperBuyback(face, price, economy);
                boolean kept = true, paid = true, spent = true;
                for (int i = 0; i < sectors.length; i++) {
                    double rest = firmFace[i] * (1 - share), cash = price * firmFace[i] / total;
                    kept &= share == 1 ? book.paperOf(sectors[i]) == 0
                            : Math.abs(book.paperOf(sectors[i]) - rest) <= Math.ulp(firmFace[i]);
                    paid &= Math.abs(economy.getSectorCash(sectors[i]) - cash) <= 4 * Math.ulp(cash);
                    spent &= Math.abs(book.getPaperSpentThisMonth(sectors[i]) + cash) <= 4 * Math.ulp(cash);
                }
                String step = "sectors, " + (principal ? "principal" : "buyback/purchase") + ", take " + share;
                assertTrue(step + ": a full take leaves none; a partial take keeps the rest within an ulp", kept);
                assertTrue(step + ": each till and its investing flow receive only their price share, within rounding", paid && spent);
                close(step + ": the tills together receive the whole price", economy.getSectorCash(sectors[0])
                        + economy.getSectorCash(sectors[1]), price, 4 * Math.ulp(price));
            }
        }

        for (boolean principal : new boolean[]{true, false}) {
            for (double share : new double[]{.25, 1}) {
                HouseholdBalance book = new HouseholdBalance();
                Household a = book.cells().get(0), b = book.cells().get(1);
                a.households = 7; b.households = 3;
                a.paper = 4.947965852576356 * scale; b.paper = .39279214327238 * scale;
                double[] was = {a.paper, b.paper};
                double held = book.totalPaper(), face = held * share, price = principal ? face : face * .93;
                double oldHair = a.paper - held * (a.totalPaper() / held) / a.households;
                if (scale == 1 && share == 1) assertTrue("fixture: a full cell take leaves a positive ulp on main's subtraction", oldHair > 0);
                if (principal) book.creditPaperPrincipal(face);
                else book.creditPaperBuyback(face, price);
                boolean kept = true, paid = true, income = true;
                Household[] cells = {a, b};
                for (int i = 0; i < cells.length; i++) {
                    Household cell = cells[i];
                    double rest = was[i] * (1 - share), cash = price * was[i] / held;
                    kept &= share == 1 ? cell.paper == 0 : Math.abs(cell.paper - rest) <= Math.ulp(was[i]);
                    paid &= Math.abs(cell.savings - cash) <= 4 * Math.ulp(cash);
                    income &= Math.abs(cell.paperIncome - (principal ? cash : 0)) <= 4 * Math.ulp(cash);
                }
                String step = "cells, " + (principal ? "principal" : "buyback/purchase") + ", take " + share;
                assertTrue(step + ": a full take leaves none; a partial take keeps the rest within an ulp", kept);
                assertTrue(step + ": savings and principal income keep only their price share, within rounding", paid && income);
                close(step + ": savings together receive the whole price", book.totalSavings(), price, 4 * Math.ulp(price));
            }
        }
    }

    /** Run the actual desk through its wired recall, and compare two independently kept books, never a residual sum (RT1b). */
    static void theFirmDeskSplit(double scale, double share) {
        Game city = ShortSellingCheck.lineOff(new Game(GameFiles.scratch("holderscheck-floor-desk")));
        DebtManager ledger = city.getDebtManager();
        OutwardInvestment outward = city.getOutwardInvestment();
        Bank bank = city.getBank();
        LongTermBond a = new LongTermBond(40 * scale, 120, 1, .05), b = new LongTermBond(50 * scale, 120, 1, .05);
        double[] firms = {1.9513822214670675 * scale, .5 * scale};
        Debt[] pieces = {a, b};
        double[] bankBefore = new double[pieces.length];
        for (int i = 0; i < pieces.length; i++) {
            pieces[i].moveToHouseholds(2 * scale);
            pieces[i].moveToCentralBank(3 * scale);
            pieces[i].moveToWorld(4 * scale);
            pieces[i].moveToFirms(firms[i]);
            bankBefore[i] = pieces[i].bankPrincipal();
        }
        ledger.setDebt(new java.util.ArrayList<>(java.util.List.of(a, b)));
        double held = ledger.firmPrincipal(), take = held * share;
        String sector = Sectors.KEYS[0];
        city.getEconomyManager().setSectorCash(sector, 0);
        outward.takeAllotment(sector, 0, held, city.getEconomyManager());
        outward.setPaperBook(.93, .05);
        double bookBefore = bank.getCityBook(), cashBefore = bank.getCash(), poolsBefore = MoneyAudit.pooled(city);
        double paid = outward.recall(sector, take * outward.getPaperRatio(), city.getEconomyManager());
        double booked = bank.getCityBook() - bookBefore, transferred = 0;
        boolean kept = true, others = true;
        for (int i = 0; i < pieces.length; i++) {
            double off = firms[i] - pieces[i].firmPrincipal();
            transferred += off;
            kept &= share == 1 ? pieces[i].firmPrincipal() == 0
                    : Math.abs(off - firms[i] * share) <= 4 * Math.ulp(firms[i]);
            kept &= Math.abs(pieces[i].bankPrincipal() - bankBefore[i] - off) <= 4 * Math.ulp(pieces[i].getOustandingPrincipal());
            others &= pieces[i].householdPrincipal() == 2 * scale && pieces[i].centralBankPrincipal() == 3 * scale
                    && pieces[i].worldPrincipal() == 4 * scale;
        }
        String step = "desk, scale " + scale + ", take " + share;
        assertTrue(step + ": the real desk booked a purchase", booked > 0 && bank.getPaperBoughtFromFirms() == paid);
        assertTrue(step + ": each piece transfers its share, full takes leaving none, other holders unmoved", kept && others);
        close(step + ": the pieces' transfer equals the bank's independently recorded book increase",
                transferred, booked, 4 * Math.ulp(held));
        close(step + ": the sector's rest equals the pieces' rest", outward.totalPaper(), ledger.firmPrincipal(), 4 * Math.ulp(held));
        close(step + ": the bank paid exactly what the till received", cashBefore - bank.getCash(), paid, 4 * Math.ulp(paid));
        close(step + ": the pool-to-pool move closes to the cent", MoneyAudit.pooled(city), poolsBefore, MoneyAudit.CENT);
    }

    /* ================= 15. each holder's discount is its own (BK2) ================= */

    /** The five owners' unaccreted discount on a line, in Debt.Holder's order. */
    static double[] owned(Debt line) {
        double[] own = new double[Debt.Holder.values().length];
        for (Debt.Holder h : Debt.Holder.values()) own[h.ordinal()] = line.discountOf(h);
        return own;
    }

    static double sum(double[] a) {
        double s = 0;
        for (double v : a) s += v;
        return s;
    }

    /**
     * A loose piece of 1,000 sold for 900 and settled by hand, every holder at a price of its own: the households took 300 for 285 (their
     * own discount 15), the businesses 100 for 96 (4), the world 50 for 47 (3), the bank is the residual buyer (the sale's 100 less 22,
     * so 78 on 550 of face), and the central bank bought 110 more of the line for 101 (9): 1,110 of face, 109 of discount in five hands.
     */
    static LongTermBond ownedPiece() {
        LongTermBond p = loosePiece();
        p.markIssued(900, .06);
        p.takeAtSettle(Debt.Holder.HOUSEHOLDS, 300, 285);
        p.takeAtSettle(Debt.Holder.FIRMS, 100, 96);
        p.takeAtSettle(Debt.Holder.WORLD, 50, 47);
        p.settled();
        p.reopenForCentralBank(110, 101, .06);      // the central bank's own purchase of 110 more, at a price of its own: 9 of discount
        return p;
    }

    static void theEachHoldersOwn() throws Exception {
        out.println("\n--- 15. each holder's discount is its own, at the price it paid (BK2) ---");
        Reopening fix = reopeningFixture("holderscheck-own", false);
        Game city = fix.city();
        Debt line = fix.line();
        Edge[] first = fix.firstSettle();
        final Debt.Holder BANK = Debt.Holder.BANK, HH = Debt.Holder.HOUSEHOLDS, CB = Debt.Holder.CENTRAL_BANK;
        final Debt.Holder FIRMS = Debt.Holder.FIRMS, WORLD = Debt.Holder.WORLD;

        /* ---- the first settle: each holder's own is its face less what it paid ---- */
        out.println("   -- the first settle of a twenty-year line: each holder takes its face at its own price");
        assertTrue("fixture: the treasury sold a twenty-year bond between the presses, and the fixture's settle of it was watched at both edges",
                line != null && first != null && first[0] != null && first[1] != null);
        Edge in = first[0], settled = first[1];
        double sold = in.unsettledFace(), raised = in.due();
        assertTrue("fixture: ...a new line, all of it unsettled going in, and no holder's discount on it yet",
                sold > 0 && sum(in.discount()) == 0 && in.faceOf(BANK) == 0);
        closeRel("fixture: ...the sale's discount is the unsettled sale's: its face less what it raised",
                in.unsettledDiscount(), sold - raised, 1e-9);
        assertTrue("fixture: ...the households and the bank each took part of it, and the central bank none",
                settled.faceOf(HH) > 0 && settled.faceOf(BANK) > MATERIAL_PART * sold && settled.faceOf(CB) == 0);
        for (Debt.Holder h : new Debt.Holder[]{ HH, FIRMS, WORLD }) {
            double face = settled.faceOf(h) - in.faceOf(h), paid = in.paid(h, settled);
            out.printf("   %s took $%,.4fk of face for $%,.4fk: its own discount $%,.6fk%n", h, face, paid, settled.discountOf(h));
            closeRel(h + ": its own discount is the face it took less what it paid for it", settled.discountOf(h), face - paid, 1e-9);
        }
        double bankFace = settled.faceOf(BANK) - in.faceOf(BANK), bankPaid = in.bankPaid(settled);
        out.printf("   BANK took $%,.4fk of face for $%,.4fk: its own discount $%,.6fk%n", bankFace, bankPaid, settled.discountOf(BANK));
        closeRel("BANK: its own discount is the face it took less what it paid, the residual buyer's", settled.discountOf(BANK),
                bankFace - bankPaid, 1e-9);
        close("CENTRAL_BANK: it took none, so it has none of the discount", settled.discountOf(CB), 0, 0);
        closeRel("...and the line's discount left is the five owners' sum", settled.discountLeft(), sum(settled.discount()), 1e-9);
        close("...with nothing of the sale left unsettled", settled.unsettledDiscount(), 0, 0);
        closeRel("...and the five together are the sale's whole discount: its face less what it raised",
                sum(settled.discount()), sold - raised, 1e-9);

        /* ---- a reopening at another price: no owner's discount moves at the sale ---- */
        out.println("   -- the same line reopened at another price: nobody's own moves at the sale, the sale's discount waits for the settle");
        Edge beforeSale = Edge.of(city, line);
        Reopened re = reopen(city, line);
        Edge afterSale = Edge.of(city, line);
        Debt.Sale sale = line.getSales().get(line.getSales().size() - 1);
        double saleDiscount = sale.getFace() - sale.getProceeds();
        assertTrue("fixture: the second sale reopened the same line at a discount and is unsettled: the market owes for it",
                re.sameLine() && saleDiscount > 0 && line.unsettledFace() > 0);
        boolean unmoved = true;
        for (Debt.Holder h : Debt.Holder.values()) unmoved &= afterSale.discountOf(h) == beforeSale.discountOf(h);
        assertTrue("a reopening at another price moves no owner's discount at the sale: the five are what they were, bit for bit", unmoved);
        closeRel("...the unsettled sales' discount is the reopening's face less what it raised", afterSale.unsettledDiscount(), saleDiscount, 1e-9);
        Edge[] edge = watchSettle(city, line);
        play(city);
        city.settleProbeForTest = null;
        closeRel("after its settle the owners' sum, with nothing unsettled, is the line's discount left",
                line.getDiscountLeft(), sum(owned(line)), 1e-9);
        close("...nothing of the sale is left unsettled", line.unsettledDiscount(), 0, 0);
        closeRel("...and at the settle the owners' sum rose by the sale's discount, whole",
                sum(edge[1].discount()) - sum(edge[0].discount()), saleDiscount, 1e-9);

        /* ---- face changes hands at the seller's own discount per face ---- */
        out.println("   -- the desk buying the households' face, and the bank handing face back: the seller's discount per face goes with it");
        double hhFace = line.householdPrincipal(), hhOwn = line.discountOf(HH), bankOwn = line.discountOf(BANK), hhPer = perFace(line, HH);
        assertTrue("fixture: the households hold part of the line, and own discount on it", hhFace > 0 && hhOwn > 0);
        double bought = hhFace / 3, due = hhOwn * bought / hhFace;
        double handed = line.pass(HH, BANK, bought);
        out.printf("   the desk bought $%,.4fk of the households' $%,.4fk: handed $%,.6fk of their $%,.6fk%n", bought, hhFace, handed, hhOwn);
        closeRel("the bank is handed the households' own discount times the face over their holding", handed, due, 1e-12);
        closeRel("...the bank's own discount rose by exactly that", line.discountOf(BANK) - bankOwn, due, 1e-9);
        closeRel("...the households' fell by exactly that", hhOwn - line.discountOf(HH), due, 1e-9);
        closeRel("...and the households' discount per face of what they keep did not move", perFace(line, HH), hhPer, 1e-12);
        double bankPer = perFace(line, BANK), bankHeld = line.heldBy(BANK), hhOwn2 = line.discountOf(HH);
        double back = bankHeld / 4, dueBack = line.discountOf(BANK) * back / bankHeld;
        double handedBack = line.pass(BANK, HH, back);
        closeRel("the bank handing face to the households hands them its own discount per face on it, whatever they paid",
                handedBack, dueBack, 1e-12);
        closeRel("...the households' own rose by exactly that", line.discountOf(HH) - hhOwn2, dueBack, 1e-9);
        closeRel("...and the bank's discount per face of what it keeps did not move", perFace(line, BANK), bankPer, 1e-12);

        /* ---- one month's accretion ---- */
        out.println("   -- one month's accretion: each owner's own wears off by its own over the months left");
        double[] ownBefore = owned(line);
        double pool = line.getDiscountLeft();
        int left = line.getRemainingMonths();
        assertTrue("fixture: months are left past the last, and nothing is unsettled: the old pool's step is its discount over the months left",
                left > 1 && line.unsettledDiscount() == 0);
        // BPM1: the bank's by the interest method, struck here through the treasury's own solver (Debt.effectiveRateOf()) on the
        // bank's slice of the schedule owed: what it carries the slice at times the yield that prices the slice at that, less its coupon.
        double heldFace = line.bankPrincipalPaid(), carrying = heldFace - ownBefore[BANK.ordinal()];
        double share = heldFace / line.getOustandingPrincipal();
        double[] slice = line.scheduleOwed();
        for (int i = 0; i < slice.length; i++) slice[i] *= share;
        double interestStep = carrying * Debt.effectiveRateOf(slice, carrying) / 12 - line.couponOwed() * share;
        assertTrue("fixture: the bank holds settled face of the line, carried at more than nothing, and the line is not callable",
                heldFace > 0 && carrying > 0 && !(line instanceof LongTermBond b && b.isCallable()));
        double step = line.accrete(), fell = 0, othersPool = pool - ownBefore[BANK.ordinal()];
        double[] ownAfter = owned(line);
        for (Debt.Holder h : Debt.Holder.values()) {
            int i = h.ordinal();
            if (h == BANK) {
                closeRel("BANK: its own discount fell by the interest method's step, not by its own over the months left (BPM1)",
                        ownBefore[i] - ownAfter[i], interestStep, 1e-9);
            } else {
                closeRel(h + ": its own discount fell by its own over the months left", ownBefore[i] - ownAfter[i], ownBefore[i] / left, 1e-12);
            }
            fell += ownBefore[i] - ownAfter[i];
        }
        closeRel("the step the line returns is the bank's: the one income books", step, interestStep, 1e-9);
        closeRel("...and the five steps add up to the bank's and the other four's pool over the months left",
                fell, interestStep + othersPool / left, 1e-9);

        /* ---- principal repaid, a buyback of part, a redenomination: on a piece built by hand ---- */
        out.println("   -- a piece sold for 900 of its 1,000, every holder at a price of its own: principal repaid, part bought back, redenominated");
        LongTermBond piece = ownedPiece();
        double[] per = new double[Debt.Holder.values().length];
        for (Debt.Holder h : Debt.Holder.values()) per[h.ordinal()] = perFace(piece, h);
        double[] sorted = per.clone();
        java.util.Arrays.sort(sorted);
        boolean distinct = true;
        for (int i = 1; i < sorted.length; i++) distinct &= sorted[i] - sorted[i - 1] > 1e-3;
        out.printf("   the discount per face: households %.4f, central bank %.4f, businesses %.4f, world %.4f, bank %.4f%n",
                per[HH.ordinal()], per[CB.ordinal()], per[FIRMS.ordinal()], per[WORLD.ordinal()], per[BANK.ordinal()]);
        assertTrue("fixture: the five holders' discounts per face are five different figures", distinct);
        closeRel("fixture: ...and together they are the discount of what was sold: 1,110 of face less the 1,001 it raised",
                sum(owned(piece)), 109, 1e-12);
        double[] own0 = owned(piece);
        double principal0 = piece.getOustandingPrincipal();
        for (Debt.Holder h : new Debt.Holder[]{ HH, CB, FIRMS, WORLD }) piece.repay(h, piece.heldBy(h) * .1);
        piece.outstandingPrincipal -= principal0 * .1;      // every holder's face falls by a tenth, the bank's (the residual) with the piece's
        boolean still = true;
        for (Debt.Holder h : Debt.Holder.values()) still &= piece.discountOf(h) == own0[h.ordinal()];
        assertTrue("principal repaid moves no owner's discount: the five are what they were, bit for bit", still);
        for (Debt.Holder h : Debt.Holder.values()) {
            closeRel(h + ": ...its discount per face rose with its face down by a tenth", perFace(piece, h), per[h.ordinal()] / .9, 1e-12);
        }

        double[] perNow = new double[Debt.Holder.values().length], faceNow = new double[Debt.Holder.values().length];
        for (Debt.Holder h : Debt.Holder.values()) {
            perNow[h.ordinal()] = perFace(piece, h);
            faceNow[h.ordinal()] = piece.heldBy(h);
        }
        double[] own1 = owned(piece);
        double[] sellFace = new double[Debt.Holder.values().length];
        sellFace[BANK.ordinal()] = faceNow[BANK.ordinal()] / 5;
        sellFace[HH.ordinal()] = faceNow[HH.ordinal()] / 4;
        sellFace[FIRMS.ordinal()] = faceNow[FIRMS.ordinal()] / 3;
        sellFace[WORLD.ordinal()] = faceNow[WORLD.ordinal()] / 2;
        piece.retirePart(sellFace[BANK.ordinal()], sellFace[HH.ordinal()], sellFace[FIRMS.ordinal()], sellFace[WORLD.ordinal()]);
        for (Debt.Holder h : new Debt.Holder[]{ BANK, HH, FIRMS, WORLD }) {
            closeRel(h + ": its own share of the discount left with the face it sold back",
                    own1[h.ordinal()] - piece.discountOf(h), perNow[h.ordinal()] * sellFace[h.ordinal()], 1e-12);
        }
        assertTrue("CENTRAL_BANK: the central bank does not sell, so its own discount stays, bit for bit",
                piece.discountOf(CB) == own1[CB.ordinal()]);

        LongTermBond big = ownedPiece();
        big.reopen(100, 88, .06);                                  // an unsettled sale: its discount is the sixth
        double[] own2 = owned(big);
        double unsettled0 = big.unsettledDiscount(), k = 7.25;
        boolean allOwn = true;
        for (double v : own2) allOwn &= v > 0;
        assertTrue("fixture: a sale unsettled, and every owner has discount", unsettled0 > 0 && allOwn);
        big.redenominate(k);
        for (Debt.Holder h : Debt.Holder.values()) {
            closeRel(h + ": redenominated by " + k + ", its own discount scales by it", big.discountOf(h), own2[h.ordinal()] * k, 1e-12);
        }
        closeRel("the unsettled sales' discount scales by it too", big.unsettledDiscount(), unsettled0 * k, 1e-12);
    }

    /* ================= 16. what each sector owes (AP2) ================= */

    /** The months the section 16 city runs before the bank's book is looked at, and the most it may run on for the condition (two sectors in debt). */
    static final int MONTHS_FIRST = 24, MONTHS_MOST = 120;

    /** The months after, one at a time, in each of which the figures are read again: a year, the book changing under them. */
    static final int MONTHS_LOOKED = 12;

    /** How many sectors the bank's book holds a loan of. */
    static int sectorsLent(BusinessDebtManager bank) {
        Set<String> s = new HashSet<>();
        for (BusinessDebt loan : bank.getLoans()) s.add(loan.getSector());
        return s.size();
    }

    /** The most loans the bank's book holds of any one sector: more than one, and the sum's order is a thing to keep. */
    static int mostLoansOfASector(BusinessDebtManager bank) {
        java.util.Map<String, Integer> n = new java.util.HashMap<>();
        int most = 0;
        for (BusinessDebt loan : bank.getLoans()) most = Math.max(most, n.merge(loan.getSector(), 1, Integer::sum));
        return most;
    }

    static void theBook() {
        out.println("\n--- 16. what each sector owes, from one pass over the book, is getPrincipal() to the bit (AP2) ---");
        Set<String> keys = new HashSet<>(Arrays.asList(Sectors.KEYS));
        assertTrue("fixture: Sectors.KEYS holds no key twice (the one pass puts a sector at its first place)", keys.size() == Sectors.KEYS.length);

        GameFiles files = GameFiles.scratch("holderscheck-book");
        Game city = ShortSellingCheck.lineOff(new Game(files));
        city.quietTheWorldForTheD();
        quietly(() -> {
            city.run();
            city.getEconomyManager().getTaxPolicy().reset();
            city.setCashForTest(Founding.WEALTHY_CASH);
            city.getLandManager().setOwnedSqFt(city.getLandManager().getOwnedSqFt() + 50_000_000L);
            city.getForeignAccounts().pinRate(1.0);
            city.getBusinessInvestment().holdSector(Sectors.CONSTRUCTION);
            city.getBusinessInvestment().holdSector(Sectors.HEAVY_INDUSTRY);
            city.buildStack(template(city, "Gravel Road"), 6, true);
            city.buildStack(template(city, "House"), 300, false);
            city.buildStack(template(city, "Convenience Store"), 6, false);
            city.buildStack(template(city, "Industrial Bakery"), 2, false);
            city.buildStack(template(city, "Construction Depot"), 4, false);
            city.buildStack(template(city, "Coal Power Plant"), 1, false);
            city.buildStack(template(city, "Commercial Bank"), 1, false);
            city.simulateMonths(MONTHS_FIRST);
        });
        BusinessDebtManager bank = city.getEconomyManager().getBusinessDebtManager();
        int months = MONTHS_FIRST;
        for (; months < MONTHS_MOST && sectorsLent(bank) < 2; months++) quietly(() -> city.simulateMonths(1));
        int lent = sectorsLent(bank);
        report("fixture: the bank's book holds loans in at least two sectors", lent >= 2,
                bank.getLoans().size() + " loans in " + lent + " sectors after " + months + " months");
        int most = mostLoansOfASector(bank);
        report("fixture: a sector holds several loans, so the order they are summed in is in the figure", most >= 2, most + " loans in the most indebted sector");
        int owing = 0, clear = 0, bonds = 0;
        for (String k : Sectors.KEYS) {
            if (bank.getPrincipal(k) > 0) owing++;
            else if (bank.getPrincipal(k) == 0) clear++;
            if (bank.getBondPrincipal(k) > 0) bonds++;
        }
        out.println("   the book's bonds are held in " + bonds + " sectors");
        report("fixture: one sector owes more than nothing and one owes nothing (both sides of `owed > 0`)", owing >= 1 && clear >= 1,
                owing + " sectors owe, " + clear + " owe nothing, of " + Sectors.KEYS.length);

        double[] owed = bank.getPrincipalsByKey();
        assertTrue("one figure for every sector of Sectors.KEYS", owed.length == Sectors.KEYS.length);
        String[] first = new String[1];
        int apart = sectorsApart(bank, first);
        report("every sector's figure is getPrincipal() to the bit", apart == 0,
                (Sectors.KEYS.length - apart) + " of " + Sectors.KEYS.length + (first[0] == null ? "" : ", first apart: " + first[0]));
        double[] again = bank.getPrincipalsByKey();
        assertTrue("...and a second pass over the book gives the same figures", Arrays.equals(owed, again) && again != owed);

        // The book as it moves: a month at a time, the figures drawn afresh each time (a sum of several loans is not exact, so its order is in its bits).
        int monthsLooked = 0, monthsApart = 0, sectorsLooked = 0;
        for (int m = 0; m < MONTHS_LOOKED; m++) {
            quietly(() -> city.simulateMonths(1));
            int a = sectorsApart(bank, first);
            monthsLooked++;
            sectorsLooked += Sectors.KEYS.length;
            if (a > 0) monthsApart++;
        }
        report("...and in each of the months after, every sector's figure is getPrincipal() to the bit", monthsApart == 0,
                monthsLooked + " months, " + sectorsLooked + " figures, " + bank.getLoans().size() + " loans in " + sectorsLent(bank)
                        + " sectors at the last" + (first[0] == null ? "" : ", first apart: " + first[0]));

        // Bonds on the book. This city's sectors issue none, so a face is laid over the city's own bond market for two sectors: one with
        // loans (its bonds added after the loans' sum, as getPrincipal() adds them) and one with none (its bonds alone). Faces of a third
        // and a twenty-first of the loans, so neither sum is exact and its order is in its bits.
        BondMarket market = city.getBondMarket();
        String withLoans = null, alone = null;
        for (String k : Sectors.KEYS) {
            if (withLoans == null && bank.getLoanPrincipal(k) > 0) withLoans = k;
            if (alone == null && bank.getLoanPrincipal(k) == 0) alone = k;
        }
        if (withLoans == null || alone == null) {
            report("fixture: a sector with loans and one without, for the bonds", false, withLoans + " with, " + alone + " without");
            return;
        }
        final String lentKey = withLoans, bareKey = alone;
        final double faceLent = bank.getLoanPrincipal(lentKey) / 3, faceBare = faceLent / 7;
        BusinessDebtManager.BondBook laid = new BusinessDebtManager.BondBook() {
            @Override public double principal(String s) { return market.principal(s) + (s.equals(lentKey) ? faceLent : s.equals(bareKey) ? faceBare : 0); }
            @Override public double monthlyCoupon(String s) { return market.monthlyCoupon(s); }
            @Override public double writeDown(String s, double scale) { return market.writeDown(s, scale); }
        };
        bank.setBondMarket(laid, market);
        int bonded = 0;
        for (String k : Sectors.KEYS) if (bank.getBondPrincipal(k) > 0) bonded++;
        report("fixture: with bonds laid on, a sector holds bonds beside its loans and one holds bonds alone",
                bonded >= 2 && bank.getBondPrincipal(lentKey) > 0 && bank.getBondPrincipal(bareKey) > 0,
                bonded + " sectors hold bonds: " + lentKey + " " + bank.getBondPrincipal(lentKey) + " beside its loans, " + bareKey + " "
                        + bank.getBondPrincipal(bareKey) + " alone");
        int bondsApart = sectorsApart(bank, first);
        report("...and every sector's figure, its bonds added, is getPrincipal() to the bit", bondsApart == 0,
                (Sectors.KEYS.length - bondsApart) + " of " + Sectors.KEYS.length + (first[0] == null ? "" : ", first apart: " + first[0]));
        bank.setBondMarket(market, market);
    }

    /** How many sectors' getPrincipalsByKey() figures are not getPrincipal() to the bit; `first` takes a line on the first that is not. */
    static int sectorsApart(BusinessDebtManager bank, String[] first) {
        double[] owed = bank.getPrincipalsByKey();
        int apart = 0;
        first[0] = null;
        for (int i = 0; i < Sectors.KEYS.length && i < owed.length; i++) {
            double each = bank.getPrincipal(Sectors.KEYS[i]);
            if (Double.doubleToRawLongBits(owed[i]) != Double.doubleToRawLongBits(each)) {
                apart++;
                if (first[0] == null) first[0] = Sectors.KEYS[i] + " " + owed[i] + " against " + each;
            }
        }
        return apart;
    }
}
