package ham.citybuildersim;

import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.List;

/**
 * Proves the central bank's books: that money is made and destroyed on them
 * and nowhere else, every price 0.7.0 hangs off the policy rate, and its two
 * dials - the holdings (0.7.1) and the advances ceiling (0.7.2). Not part of
 * the game.
 *
 * WHY THIS EXISTS. Jerus: "the feds sheet would show how much debt it holds,
 * like debt to itself aka money printing." Until 0.7.0 the city's central bank
 * was the rest of the world - the bank placed its spare cash abroad and funded
 * its shortfalls abroad - and the treasury's overdraft was an emergency note
 * with no limit, which compounded a broke seed to $193 quadrillion once the
 * bank really paid for it. The central bank brings all of it home, and a
 * balance sheet that makes money is exactly the kind of thing that must be
 * checked to the cent: a dollar it makes that the audit does not see is a
 * dollar from nowhere with an official name on it.
 *
 * What it has to prove, a section each, every one a fixture that causes the
 * condition rather than waiting for it:
 *
 *   1. Money made less money destroyed is the change in M0, every month, and
 *      the audit's own MONEY lines say the same - on a city played through
 *      every kind of flow the central bank has, and a month holding most of
 *      them at once.
 *   2. The bank earns exactly the policy rate on its reserves, and what it
 *      pays savers rises with it.
 *   3. The window prices at the policy rate plus the penalty, and its
 *      interest is the central bank's - and a failed bank's window debt is
 *      advanced and charged nothing (0.7.1: decided, see Bank.fundToCover()).
 *   4. The city's note prices at policy + spreads (+ the bank's strain
 *      premium, until 0.7.7), with no discount under the dial, and never
 *      under what the money costs the bank.
 *   5. A broke treasury draws advances at the policy rate, repays them from
 *      cash first, and the remittance carries the interest back less what
 *      reserves cost - and a buyback pays the bank that held the bond.
 *   6. The ceiling binds, and the arrears rule pays the promises, refuses the
 *      rest, books what it refused, and pays it down first when cash returns -
 *      and since 0.7.55 a sector paid arrears shows them on its cash-flow
 *      statement, which still reconciles.
 *   7. The autopilot: the rule moves the dial, the player's hand stops it, and
 *      the toggle survives a save - as does a dial at 0%. (FS10: on a year of
 *      prices restored to the index from a save array, not played for.)
 *   8. A reform scales the money figures and not the ratios.
 *   9. Everything above survives a save.
 *  10. A save from before the central bank founds one empty and runs, a save
 *      carrying a note runs it off, and a new game after a load founds a
 *      fresh bank. (FS10: the note is sold to the households of a town whose
 *      cells shop, standTheTown().)
 *
 * And since 0.7.1, the holdings dial - Jerus: "the central bank would buy
 * gbonds or sell gbonds from thin air ... like QE and QT" - on a city of its
 * own whose bank holds a twenty-year bond:
 *
 *  11. With the dial at 30% the central bank buys QE_SPEED of it a month from
 *      the bank, at the curve's market value, in money it makes; the bank's
 *      book falls by the face; the long end of the curve sits exactly
 *      compression(240) under the table and the note does not move.
 *  12. The coupon on its share is paid it and destroyed, is in the month's
 *      profit, and reaches the treasury as the remittance the month after.
 *  13. The dial to nothing sells the book back over 1/QE_SPEED months, the
 *      bank pays what the central bank destroys, and the curve returns to
 *      the table.
 *  14. The holdings survive a save.
 *  15. A hundred-to-one reform scales the holdings and not the dial.
 *
 * And since 0.7.2, the ceiling as a dial - batch B found six months of
 * revenue "binds within months of first drawing in a small city":
 *
 *  16. A city opens at DEFAULT_ADVANCES_MONTHS; set to twelve, the ceiling
 *      doubles and a treasury that was at the old ceiling draws again; the
 *      setting survives a save, a save from before it reads the default, and
 *      a reform does not move it.
 *
 * And since 0.7.15, the dial to the whole of the paper - Jerus: "central bank
 * bond holding can ve 100% if one wants" - and the floor split by who holds
 * it, on bare debt markets whose holdings are set exactly (HoldersCheck 9
 * plays the purchase from the households):
 *
 *  17. The dial takes MAX_QE_SHARE, all of it, and no more; the compression
 *      at a quarter is what it was, half the premium, and at 50%, 75% and
 *      100% the whole premium - 0.7.14's full compression, nothing more.
 *  18. With the bank at the window (its money costing the policy rate and
 *      the penalty), the floor with the central bank holding nothing is
 *      0.7.14's to the bit; holding all of the paper, the policy rate;
 *      between, proportional to its share of all the city's paper - the
 *      notes it never buys counted - and the short end moves with it.
 *
 * And since 0.7.15, the central bank rolling its own - Jerus,
 * "Build the rollover fix", the way the Federal Reserve Bank of New York's
 * "FAQs: Treasury Rollovers" says the Desk does - on a city with a two-year
 * serial the households, the bank and the central bank hold part of:
 *
 *  19. At its dial, the par it holds of a maturing slice is added on to the
 *      rollover's issue, at the issue's price, the issue sized for the rest;
 *      the bank's book of the new paper excludes it, the market paid for its
 *      own part only, and the treasury repaid it its maturing par, so it
 *      holds what it held - and a month on buys its dial's share of what the
 *      roll capitalised, not its par back. A player's issue in the gap
 *      carries its par the same way; by hand with nothing sold, and under
 *      its dial (QT), its holding runs off; a little over its dial, that much
 *      runs off and the rest is rolled; holding all of the paper, its par is
 *      issued it alone. Every month closes the audit, and a save and load
 *      keeps the new paper's holders and its book.
 *
 * And last year's surplus paying it too - Jerus's "Surplus pays everyone" -
 * on a city whose two-year serial is small against the surplus it runs, the
 * central bank at its dial:
 *
 *  20. Last year's surplus nets all of what falls due, the market's part
 *      first and then the central bank's par: a surplus the size of the
 *      slice pays it all, the central bank's par repaid and no add-on
 *      issued; a smaller one, past the market's part, leaves the central
 *      bank the remainder to roll, issued it alone - which leaves it over
 *      its dial, and the holdings step sells the excess to the bank. The
 *      one ledger carries what was netted once; every month closes the
 *      audit; a save and load keeps the paper, the book and the ledger.
 *      (FS10: the serial is sized from the surplus the town ran, a tenth of
 *      it, and the central bank's part is its dial's: each premise is a
 *      fixture line, no Observation.)
 *
 * And since 0.7.52, how strict the rule holds the target - Jerus: "beside the
 * target inflation, how strict, very strict then it trys to have it below the
 * target, very loose and the target is a suggestion" (DebtManager, HOW
 * STRICT):
 *
 *  21. At Standard the rule is the 0.7.51 line to the bit, on a grid of
 *      targets and inflations, the odd values and a hundred thousand drawn
 *      ones, and a new city's rule, advice, neutral rate and holdingRate()
 *      are the old ones; a strict step on its aim - never under
 *      MIN_INFLATION_TARGET - sets the neutral real rate plus the aim, a
 *      loose one holds the neutral rate from the target to its band's top
 *      and answers only the excess past it, and since 0.7.81 - Jerus:
 *      "loose yes, its just doesnt mind high inflation as much, but low
 *      inflation definitely" - under the target a loose step is Standard's
 *      rule to the bit, its money never dearer than Standard's at any
 *      inflation, while over the target the loose steps, and everywhere the
 *      strict ones, are the 0.7.52 rule to the bit; every step's weight is
 *      over one, and over the target the rate rises with each step; the
 *      words say what it aims at.
 *      Then a probe city - the playtest's founding and rhythm (its seed 7's
 *      shape since FR7, seed 5's from 0.7.139, seed 8's from 0.7.102, seed 11's from 0.7.67, seed 2's from 0.7.58, seed 5's before) to month STRICT_BRANCH at Standard - played on STRICT_HORIZON
 *      months from one save at each end and at Standard: the Policy tab's
 *      preview (PolicyPreview.ruleAt()) at the step in force is the rule's
 *      own; very strict holds prices lower than Standard - read since CB1
 *      over twelve cities, this one's founding shape and eleven more
 *      (STRICT_SHAPES), each played the same way, at the median and in
 *      STRICT_SHARE of them, for a city's path and not the rule reversed it
 *      in the probe city six times (the list above), and one city reversed
 *      by hand leaves the line green while the share holds - and since FS10
 *      that sign over twenty years, the D$'s answer to the dearer money, is a
 *      finding printed (with the D$ held it is 11 of 24; since SCT1 its
 *      other twenty-three cities are played only with -Dcbs.strictCities=true,
 *      the suite reading the probe city's gap at every shape), the line asserted
 *      being the rule's half on a bare rule: very strict's money dearer than
 *      Standard's over the reading where the two cross, cheaper under it, the
 *      same on it; the very loose
 *      twin, reading inflation under its target in some months and over it
 *      in others (a fourth game, the same twin met by a fall in the world's
 *      prices, causes both - the city's path alone gave it only one side
 *      once FR2 moved it, 0.8.5), set Standard's rate to the bit in every
 *      month under it and money cheaper than Standard's rule in every month
 *      over it (0.7.81; until then very loose was held to lie on the side of
 *      Standard its band put it - over the target dearer prices, under it
 *      lower, where it held the neutral rate and Standard eased);
 *      neither end's rate reaches the dial's stop, and no spiral inside a
 *      full miss off the target (since FS10 the rule's half on a bare rule:
 *      weight over one at a full miss, the stop far past it; the last year is
 *      a finding); and very loose costs trust through the lean (since FS10
 *      caused on a bare Expectations fed a basket inside its band, the cost
 *      none on the target; the twins' trust is printed). The dial is a decision, survives a
 *      save, and a save without it, or with a name this build does not
 *      know, reads Standard.
 *
 * And, since BK2 gave each holder its own discount on a line (BK1-C):
 *
 *  22. The central bank's par rolled into a line the households hold part
 *      of: a two-year line the households and the bank each hold part of,
 *      and a first two-year bond the central bank holds all of, falling due
 *      next month. Its par alone, with nothing for the market to be sold,
 *      and its add-on to a sale of the line made by hand in the gap, each
 *      join the line with its face and its own discount (par less what it
 *      paid) while the households', the bank's and the others' own do not
 *      move across the roll, and the bank's book and unearned discount do
 *      not either: the month re-strikes nothing, its equity movement and
 *      split close, and the audit closes. (FS10: the households' part is
 *      caused by a town whose cells shop, standTheTown(), asserted by
 *      assertTheCellsShop().)
 *
 * The numbers are labels, not the running order. The run prints 2, 3 and 4
 * first, on bare objects; then it builds a city, where 1 is held on every
 * month the harness plays and its closing assertions - every kind of flow
 * seen, every month closed - print after 5, which supplies the treasury's
 * kinds; then 6, 7, 9 and 8, because 8's reform scales the advances and
 * arrears 9's fixture leaves behind; then 10; and 11 to 22 last, in order.
 * The city of 1 to 10 and section 22's town are built by standTheTown(): the
 * shops, bakery and bank stand at once, as the roads do, so that their
 * households' cells settle, shop and save (FS10; queued, they held 1.5 of 6.4
 * households in such cells). Sections 11 to 20 build their own, as they did.
 *
 * @author Jerus
 */
public class CentralBankCheck {

    static int fails = 0;

    /** How far a year of prices has risen in section 7's fixture: well over the rule's own target, so the rule answers it with something other than the dial it is put at. */
    static final double YEAR_RISE = .10;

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
            out.printf("%-66s FAIL  %,.6f != %,.6f%n", label, actual, expected);
        } else {
            out.printf("%-66s OK%n", label);
        }
    }

    static BuildingsTemplate template(Game game, String name) {
        for (BuildingsTemplate t : game.getBuildingManager().getTemplates()) {
            if (t.getName().equals(name)) return t;
        }
        throw new IllegalStateException("no template named " + name);
    }

    static void quietly(Runnable r) {
        System.setOut(quiet);
        try { r.run(); } finally { System.setOut(out); }
    }

    /**
     * The town sections 1-10 and 22 stand on, built to have households in cells that shop: the roads, shops, bakery and bank all
     * standing at once, as the roads always did (FS10). Queued, the town held 16 people in 5.8 households to month 97: under HS2's
     * stages no cell of that holds half a household (HouseholdBalance.EMPTY_CELL), and an empty cell buys no groceries and holds no
     * savings. The orders for the Houses, the depot and the plant are refused for land (BuildResult.NO_LAND) standing as they were
     * queued; they stay as the build every town of this harness asks for. Call inside quietly().
     */
    static void standTheTown(Game city, int months) {
        city.run();
        city.getForeignAccounts().pinRate(1.0);
        city.buildStack(template(city, "Gravel Road"), 6, true);
        city.buildStack(template(city, "House"), 300, true);
        city.buildStack(template(city, "Convenience Store"), 6, true);
        city.buildStack(template(city, "Industrial Bakery"), 2, true);
        city.buildStack(template(city, "Construction Depot"), 4, true);
        city.buildStack(template(city, "Coal Power Plant"), 1, true);
        city.buildStack(template(city, "Commercial Bank"), 1, true);
        city.simulateMonths(months);
    }

    /** The households of the cells that settle (at or over HouseholdBalance.EMPTY_CELL) and of all of them. */
    static double[] householdsInCells(Game city) {
        double settled = 0, all = 0;
        for (Household c : city.getHouseholdBalance().cells()) {
            all += c.households;
            if (!c.isEmpty()) settled += c.households;
        }
        return new double[] {settled, all};
    }

    /**
     * The fixture line of a town: its cells shop. The price index struck its basket from the shelf (shopping through the settling
     * months, then a year: PriceIndex.hasRate()), most of the households stand in cells that settle, and they hold savings past
     * their cushion to put into paper. Queued, the town held 1.5 of 6.4 households in such cells and no year of prices.
     */
    static void assertTheCellsShop(String town, Game city) {
        double[] hh = householdsInCells(city);
        HouseholdBalance hb = city.getHouseholdBalance();
        out.printf("   %s: %.1f of %.1f households in cells at or over %.1f; savings $%,.1fk, spare for paper $%,.1fk; the index %s%n",
                town, hh[0], hh[1], HouseholdBalance.EMPTY_CELL, hb.totalSavings(), hb.spareForPaper(),
                city.getPriceIndex().hasRate() ? "has a year" : "has no year yet");
        assertTrue("fixture: " + town + "'s households shop - the index priced a year of baskets",
                city.getPriceIndex().isBased() && city.getPriceIndex().hasRate());
        assertTrue("fixture: " + town + "'s households are mostly in cells that settle (at or over HouseholdBalance.EMPTY_CELL)",
                hh[0] > hh[1] / 2);
        assertTrue("fixture: " + town + "'s households hold savings past their cushion",
                hb.totalSavings() > 0 && hb.spareForPaper() > 0);
    }

    /* =====================================================================
       ONE MONTH, AUDITED - the identity section 1 asserts, held on every
       month this harness plays, with the kinds of flow counted.
       ===================================================================== */

    static final String[] KINDS = { "interest on reserves", "lent at the window",
            "repaid at the window", "the window's interest", "printed for the treasury",
            "repaid by the treasury", "the advances' interest", "the remittance" };
    static final boolean[] seen = new boolean[KINDS.length];
    static int monthsPlayed, monthsBroken, mostKindsInAMonth;
    static double worstResidual;

    static int kindsThisMonth(CentralBank cb) {
        double[] amounts = { cb.getInterestOnReserves(), cb.getAdvancedToBank(),
                cb.getRepaidByBank(), cb.getWindowInterest(), cb.getAdvancedToTreasury(),
                cb.getRepaidByTreasury(), cb.getAdvancesInterest(), cb.getRemitted() };
        int kinds = 0;
        for (int k = 0; k < amounts.length; k++) {
            if (amounts[k] > 0) { kinds++; seen[k] = true; }
        }
        return kinds;
    }

    /** Every played month's next press, as quoted between months, against the month's (pressAudit()): REV-GM1 deltas 2 to 4. */
    static int monthsAudited, monthsRoomQuoted, monthsRoomOver, monthsSaleQuoted, monthsSaleCut, monthsSaleFits, monthsCutAtPress,
            monthsBuyQuoted, monthsWordsBound, monthsFaceMoved;

    /** The words that would make the screen's line a bound on what the press books (claimsNoBound()). */
    static final String[] BOUND_WORDS = { "at least", "at most", "no less than", "no more than", "or more", "or less", "up to",
            "a floor", "a ceiling", "never more", "never less" };

    /** True when a line of the screen's claims no bound on the press: none of BOUND_WORDS. */
    static boolean claimsNoBound(String words) {
        String lower = words.toLowerCase(java.util.Locale.ROOT);
        for (String b : BOUND_WORDS) if (lower.contains(b)) return false;
        return true;
    }

    /**
     * One played month's press against its quote (REV-GM1 deltas 2 to 4: a promise the month breaks is the fault). The room the quote
     * read (Game.pressRoom() between months) is no more than the press met (Game.getPressRoomMet()): the room is the model's floor. The
     * face is not: the month restrikes the curve before the press prices the paper, so a sale's face moves with the rate, whether the room
     * cut it today or the press meets the room first. So the screen's words for every move (HoldingsPlan.saleWords(), buyWords()) claim
     * no bound and give the face as "about". Not the proceeds: a rate rise lowers them under any quote.
     */
    static void pressAudit(Game g, double roomQuoted, Game.HoldingsPlan quoted) {
        double met = g.getPressRoomMet();
        monthsAudited++;
        if (roomQuoted > 0) monthsRoomQuoted++;
        if (met < roomQuoted) {
            monthsRoomOver++;
            out.printf("   m%d: the quote read a room of %.6f, the press met %.6f%n", g.getMonth(), roomQuoted, met);
        }
        if (quoted == null || !quoted.movesTheBank()) return;
        Game.HoldingsPlan pressed = g.getPressPlanMet();
        String words;
        if (quoted.centralBankBuys()) {
            monthsBuyQuoted++;
            words = quoted.buyWords("F");
        } else {
            monthsSaleQuoted++;
            if (Math.abs(pressed.face() - quoted.face()) > 1e-9 * quoted.face()) monthsFaceMoved++;
            if (quoted.roomCut()) monthsSaleCut++;
            else {
                monthsSaleFits++;
                if (pressed.roomCut()) monthsCutAtPress++;
            }
            words = quoted.saleWords("F");
        }
        if (!claimsNoBound(words) || !words.startsWith("about F ")) {
            monthsWordsBound++;
            out.printf("   m%d: the screen said \"%s\" (F = %.6f of face); the press booked %.6f of face for %.6f%n", g.getMonth(), words,
                    quoted.face(), pressed.face(), pressed.price());
        }
    }

    /** Section 10: the smallest issues worth selling the bank is given room for before its note is sold. */
    static final int NOTE_ROOM = 40;

    /** Plays a month and holds it to the identities. Returns how many kinds of flow it had. */
    static int play(Game g) {
        double m0Before = g.getCentralBank().m0();
        // The next press as the Policy screen quotes it between months (REV-GM1 delta 2), held to what the month's press meets and books.
        double roomQuoted = g.pressRoom();
        Game.HoldingsPlan[] quoted = new Game.HoldingsPlan[1];
        quietly(() -> quoted[0] = g.holdingsPlan());
        quietly(g::toggleNextMonth);
        pressAudit(g, roomQuoted, quoted[0]);
        CentralBank cb = g.getCentralBank();
        MoneyAudit.Result r = g.getLastMoneyAudit();
        double made = cb.getIssued() - cb.getRetired();
        boolean closes = Math.abs(r.residual) <= MoneyAudit.CENT || r.relative() <= 1e-7;
        boolean sameMoney = Math.abs(r.moneyMade() - made) <= MoneyAudit.CENT / 2;
        boolean m0Moved = Math.abs((cb.m0() - m0Before) - made) <= MoneyAudit.CENT / 2;
        // Equity less the vault, with what it paid in new money for the vault's dollars added back (FX8: the strong edge's purchases), net of what the gold it paid out retired (FB14).
        boolean keptNothing = Math.abs(cb.equity() - cb.getVault() + cb.vaultInNewMoney()
                - (cb.getRemittanceDue() - cb.getLossCarried())) <= MoneyAudit.CENT;
        monthsPlayed++;
        worstResidual = Math.max(worstResidual, Math.abs(r.residual));
        if (!(closes && sameMoney && m0Moved && keptNothing)) {
            monthsBroken++;
            out.printf("   m%d: residual %.4f, audit made %.4f, bank made %.4f, M0 moved %.4f, kept %.4f%n",
                    g.getMonth(), r.residual, r.moneyMade(), made, cb.m0() - m0Before,
                    cb.equity() - cb.getVault() + cb.vaultInNewMoney() - (cb.getRemittanceDue() - cb.getLossCarried()));
        }
        int kinds = kindsThisMonth(cb);
        mostKindsInAMonth = Math.max(mostKindsInAMonth, kinds);
        return kinds;
    }

    /** The same native resolution/collateral case, also called by the short bank-rules harness. */
    static void resolutionWindowLaw() {
    // A FAILED BANK AT THE WINDOW (0.7.1, decided rather than forgotten):
    // the resolution sets its equity to zero, and it is charged no
    // interest on what it still owes past its deposits - see the note in
    // Bank.fundToCover(). The advance stands; the charge does not.
    Bank failed = new Bank();
    failed.refresh(1, 100_000, 0, 500_000, 0, 0);
    failed.injectCapital(50_000);
    CentralBank lender = new CentralBank();
    lender.setWindowCapacity(failed::windowCreditLimit);
    failed.setSettledWindow(lender::getAdvancesToBank);
    failed.setWindowInterestDue(lender::getWindowInterestDue);
    // BFW1: foreign lenders lend a sound bank and hold that stock when it fails; they lend a failed bank nothing new,
    // and the window is asked for the rest against its collateral.
    failed.setCash(-450_000);
    lender.settleWindow(failed.windowFunding());
    failed.settleForeignFunding(lender.getAdvancesToBank());
    double lentSound = failed.getForeignWholesale();
    failed.setCash(-600_000);
    failed.resolveIfFailed();
    assertTrue("fixture: the bank has failed with a real outstanding loan book and a foreign stock lent while it was sound",
            failed.isInsolvent() && failed.getFailures() == 1 && failed.wholesaleFunding() > 0 && lentSound > 0);
    lender.settleWindow(failed.windowFunding());
    failed.settleForeignFunding(lender.getAdvancesToBank());
    double foreignOutstanding = failed.getForeignWholesale();
    close("the market holds what it lent the sound bank, and lends the failed one nothing more", foreignOutstanding, lentSound, 0);
    double lockedRate = failed.getForeignFundingRate();
    failed.setForeignFundingRate(.07);
    double failedWholesale = failed.wholesaleFunding();
    failed.fundToCover(.05);
    close("the existing central-bank standstill charges no window interest", failed.getWindowFundingCost(), 0, 0);
    close("foreign creditors retain their interest claim in resolution, at the rate their stock is locked at",
            failed.getForeignFundingCost(), foreignOutstanding * lockedRate / 12, 1e-9);
    close("the failed bank's funding quote still records its foreign bill",
            failed.fundingRate(), foreignOutstanding * lockedRate / failedWholesale, 1e-12);
    double limit = failed.windowCreditLimit(), heldBeforeProbe = lender.getAdvancesToBank();
    assertTrue("fixture: resolution still has positive native collateral capacity to test", limit > heldBeforeProbe);
    double probe = lender.advanceToBank(2 * limit);
    close("a resolution draw is clipped at the same raw collateral ceiling Game uses", probe, limit - heldBeforeProbe, 1e-9);
    assertTrue("resolution does not waive the collateral limit", lender.getAdvancesToBank() <= failed.windowCreditLimit());
    }

    public static void main(String[] args) throws Exception {

        out = System.out;
        quiet = new PrintStream(new OutputStream() { @Override public void write(int b) { } });

        /* ================= 2. reserves earn the policy rate ================= */
        out.println("--- 2. the bank earns exactly the policy rate on its reserves ---");

        Bank low = new Bank();
        low.refresh(1, 100_000, 0, 0, 0, 0);
        low.injectCapital(50_000);
        double reservesLow = low.cashReserves();
        low.fundToCover(.03);
        close("its spare cash is paid the policy rate, a month of it",
                low.getPlacementIncome(), reservesLow * .03 / 12, 1e-9);

        Bank high = new Bank();
        high.refresh(1, 100_000, 0, 0, 0, 0);
        high.injectCapital(50_000);
        high.fundToCover(.10);
        close("...at 10% as at 3%", high.getPlacementIncome(), reservesLow * .10 / 12, 1e-9);
        // 0.7.7: savers are paid the share of the dial the bank's funding
        // asks for, moved DEPOSIT_RATE_SPEED of the way from where it was -
        // nothing, for a bank this new. It was DEPOSIT_PASS_THROUGH of what
        // the reserves earned.
        close("savers are paid the share of the dial its funding asks for, a step of the way there",
                high.depositRate(), Bank.DEPOSIT_RATE_SPEED * high.depositShare() * .10, 1e-12);
        assertTrue("...out of what its reserves earn",
                high.depositInterest() <= high.getPlacementIncome() + 1e-9);
        assertTrue("...so the deposit rate rises with the dial",
                high.depositRate() > low.depositRate() && low.depositRate() > 0);
        out.printf("   deposit rate %.3f%% at a 3%% dial, %.3f%% at 10%%%n",
                low.depositRate() * 100, high.depositRate() * 100);

        CentralBank books = new CentralBank();
        books.payInterestOnReserves(high.getPlacementIncome());
        close("...paid in money the central bank made", books.m0(), high.getPlacementIncome(), 1e-9);

        /* ================= 3. the window ================= */
        out.println("\n--- 3. the window prices at policy plus the penalty ---");

        Bank unsecured = new Bank();
        unsecured.refresh(1, 100_000, 0, 0, 0, 0);
        unsecured.setCash(-400_000);
        close("an unsupported cash shortfall is not window collateral", unsecured.windowFunding(), 0, 0);

        Bank short_ = new Bank();
        short_.refresh(1, 100_000, 0, 500_000, 0, 0);
        short_.injectCapital(50_000);
        short_.setCash(-400_000);
        short_.setForeignFundingRate(.07);
        CentralBank window = new CentralBank();
        window.setWindowCapacity(short_::windowCreditLimit);
        short_.setSettledWindow(window::getAdvancesToBank);
        short_.setWindowInterestDue(window::getWindowInterestDue);
        double wholesale = short_.wholesaleFunding();
        double atWindow = short_.windowFunding();
        double collateral = short_.windowCollateral();
        assertTrue("fixture: eligible loans cause both secured and foreign funding",
                atWindow > 0 && atWindow < wholesale && atWindow <= collateral);
        double poolBeforeFunding = short_.getCash();
        window.settleWindow(atWindow);
        short_.settleForeignFunding(window.getAdvancesToBank());
        assertTrue("fixture: both tranches are actual liabilities before the bill",
                window.getAdvancesToBank() == atWindow && short_.getForeignWholesale() == wholesale - atWindow
                        && window.getAdvancesToBank() > 0 && short_.getForeignWholesale() > 0);
        short_.fundToCover(.05, window.getWindowDeferred(), window.getAdvancesToBank());
        window.payInterestOnReserves(short_.getPlacementIncome());
        short_.payWindowInterest(window.chargeWindow(short_.getWindowFundingCost()));
        close("the secured tranche pays policy plus the penalty",
                short_.getWindowFundingCost(), atWindow * (.05 + CentralBank.WINDOW_PENALTY) / 12, 1e-9);
        close("the unsupported tranche pays the wholesale rate abroad",
                short_.getForeignFundingCost(), (wholesale - atWindow) * .07 / 12, 1e-9);
        close("both funding bills add to the whole cost exactly once", short_.getFundingCost(),
                short_.getWindowFundingCost() + short_.getForeignFundingCost(), 1e-9);
        close("the funding rate is the weighted price of its actual two tranches",
                short_.fundingRate(), (atWindow * (.05 + CentralBank.WINDOW_PENALTY)
                        + (wholesale - atWindow) * .07) / wholesale, 1e-12);
        close("...and a borrowing bank has no reserves earning interest", short_.getPlacementIncome(), 0, 0);

        close("the advance is money made", window.getIssued(), atWindow, 1e-9);
        close("only the window interest is central-bank income and destroyed",
                window.getWindowInterest(), short_.getWindowFundingCost(), 1e-9);
        close("M0 is what it lent less what it was paid",
                window.m0(), atWindow - short_.getWindowFundingCost(), 1e-9);
        close("the same collected window cash is retired once", window.getWindowInterestCollected(), short_.getWindowFundingCost(), 1e-9);
        close("the actual H/F pool closes on funding flows and both paid bills, to the cent",
                short_.getCash() + window.getAdvancesToBank() + short_.getForeignWholesale() - poolBeforeFunding,
                window.getAdvancedToBank() - window.getRepaidByBank() - window.getWindowInterestCollected()
                        + window.getInterestOnReserves() + short_.getForeignWholesaleIn() - short_.getForeignWholesaleOut()
                        - short_.getForeignFundingCost() - short_.depositInterest(), MoneyAudit.CENT);
        window.settleWindow(atWindow / 2);
        close("a smaller secured shortfall is a repayment", window.getRepaidByBank(), atWindow / 2, 1e-9);

        // RES3: a bank pays the window back only out of reserves there are. A central bank that lent 100 and was paid 80 of it in
        // interest holds 20 of reserves; the bank's shortfall gone, it repays 20, and the 80 it could not stays owed for the next settle.
        CentralBank spent = BankRulesCheck.deferredWindow().window();
        assertTrue("fixture: the setup month is filed and its previous-month flows are known", spent.knowsLastMonth());
        close("the previous month's repayment past the reserves paid the 20 they held", spent.lastMonth(CentralBank.Line.REPAID_BY_BANK), 20, 1e-12);
        close("the next month starts with no second repayment", spent.getRepaidByBank(), 0, 0);
        close("...and M0 does not go below nothing", spent.m0(), 0, 0);
        close("...and the rest stays owed at the window", spent.getAdvancesToBank(), 80, 1e-12);
        close("...the same 80 is still deferred", spent.getWindowDeferred(), 80, 1e-12);
        spent.payInterestOnReserves(30);
        spent.settleWindow(0);
        close("...repaid as reserves come", spent.getAdvancesToBank(), 50, 1e-12);
        close("the current month's repayment is the new 30 reserves, not last month's 20", spent.getRepaidByBank(), 30, 1e-12);
        close("...the 50 still owed is deferred and reserves are empty", spent.getWindowDeferred(), 50, 1e-12);
        close("...the new repayment does not rewrite the filed 20", spent.lastMonth(CentralBank.Line.REPAID_BY_BANK), 20, 1e-12);
        close("a settle the reserves took whole leaves nothing deferred", window.getWindowDeferred(), 0, 0);

        // RES3 (REV-RES3b's P1): the advance a settle left owed is priced the next month on both books. A bank with no deposits
        // owed the window 100 and its funding came back; the central bank, its reserves spent to 20, took 20 and deferred 80. The
        // month after, in Game's order, the bank is charged the window's rate on the 80 - 0.6833 at 10% - and the central bank books
        // the same interest out of reserves it does not have, so lends it at the window: the deferred 80 stands, the interest is
        // owed in the bank's own tranche, and its pool and M0 move by what they declared, to the cent.
        BankRulesCheck.WindowFixture owedFixture = BankRulesCheck.deferredWindow();
        CentralBank owedAt = owedFixture.window();
        Bank owing = owedFixture.bank();
        assertTrue("fixture: real collateral, 80 deferred and no reserves before the next bill",
                owedAt.getAdvancesToBank() == 80 && owedAt.getWindowDeferred() == 80 && owedAt.getReserves() == 0
                        && owing.windowCreditLimit() >= 80 && owing.windowFunding() == 0);
        double windowRate = .10 + CentralBank.WINDOW_PENALTY;
        double poolBefore = owing.getCash() + owedAt.getAdvancesToBank(), m0Before = owedAt.m0();
        owing.fundToCover(.10, owedAt.getWindowDeferred(), owedAt.getAdvancesToBank());
        owedAt.payInterestOnReserves(owing.getPlacementIncome());
        owing.payWindowInterest(owedAt.chargeWindow(owing.getWindowFundingCost()));
        owedAt.settleWindow(owing.windowFunding());
        double poolMoved = owing.getCash() + owedAt.getAdvancesToBank() - poolBefore;
        out.printf("   the month after: charged %.4f at %.2f%%, the window lent %.4f, %.4f deferred, M0 %.4f%n", owing.getFundingCost(),
                windowRate * 100, owedAt.getAdvancedToBank(), owedAt.getWindowDeferred(), owedAt.m0());
        // BWP1: the 80 is past due, so OC10 4.2's increment falls on it once, over its base rate (80 at 5% a year is 0.3333 a month).
        close("the month after, the bank is charged the window's rate on the advance still owed (80 at 10% is 0.6833) and the past-due increment on it",
                owing.getFundingCost(), 80 * windowRate / 12 + 80 * CentralBank.WINDOW_ARREARS_PENALTY / 12, 1e-12);
        close("...all of it on the advance owed past its tranche, its base and its increment",
                owing.getWindowOwedCost() + owing.getWindowPastDueCost(), owing.getFundingCost(), 1e-15);
        close("...and the central bank books the same interest", owedAt.getWindowInterest(), owing.getFundingCost(), 0);
        close("...and sufficient collateral actually collects the complete invoice", owedAt.getWindowInterestCollected(), owedAt.getWindowInterest(), 0);
        close("...out of reserves it lends at the window where it has none, so M0 does not go below nothing", owedAt.m0(), 0, MoneyAudit.CENT);
        close("...the interest owed in the bank's own tranche, and the 80 still deferred", owedAt.getWindowDeferred(), 80, 1e-9);
        close("the bank's pool, its cash and what it owes the window, moves by what it declared, to the cent", poolMoved,
                owedAt.getAdvancedToBank() - owedAt.getRepaidByBank() - owedAt.getWindowInterestCollected() + owedAt.getInterestOnReserves()
                        - owing.depositInterest(), MoneyAudit.CENT);
        close("...and M0 by money made less money destroyed", owedAt.m0() - m0Before, owedAt.getIssued() - owedAt.getRetired(), MoneyAudit.CENT);

        // REV-RES3b's fourth look: each dollar the window holds is priced once. The same 80 deferred, and the next month new lending
        // lifts the bank's tranche to 30, then to 80, into the deferred balance: the window lends only the shortfall at its settle, so
        // it still holds 80, and the charge is on 80 (0.6833 at 10%), the tranche's 30 and the 50 past it - not 110 or 160.
        for (double grown : new double[] { 30, 80 }) {
            BankRulesCheck.WindowFixture heldFixture = BankRulesCheck.deferredWindow();
            CentralBank heldAt = heldFixture.window();
            Bank lending = heldFixture.bank();
            lending.setCash(-grown);
            assertTrue("fixture: 80 deferred and the window holding 80, the tranche grows to " + (int) grown + " ("
                    + heldAt.getWindowDeferred() + " deferred, " + heldAt.getAdvancesToBank() + " held, " + lending.wholesaleFunding() + " wholesale)",
                    heldAt.getWindowDeferred() == 80 && heldAt.getAdvancesToBank() == 80 && lending.wholesaleFunding() == grown);
            double lentBefore = lending.getCash() + heldAt.getAdvancesToBank(), m0Was = heldAt.m0();
            lending.fundToCover(.10, heldAt.getWindowDeferred(), heldAt.getAdvancesToBank());
            heldAt.payInterestOnReserves(lending.getPlacementIncome());
            lending.payWindowInterest(heldAt.chargeWindow(lending.getWindowFundingCost()));
            heldAt.settleWindow(lending.windowFunding());
            String at = " (the tranche at " + (int) grown + ")";
            close("the window's charge is on the 80 it holds, each dollar once, and the increment on the part past the tranche" + at,
                    lending.getFundingCost(), 80 * windowRate / 12 + (80 - grown) * CentralBank.WINDOW_ARREARS_PENALTY / 12, 1e-12);
            close("...the part past the tranche what the tranche has not grown back into" + at, lending.getWindowOwedCost(),
                    (80 - grown) * windowRate / 12, 1e-12);
            close("...and the central bank books the same interest" + at, heldAt.getWindowInterest(), lending.getFundingCost(), 0);
            close("...and sufficient collateral collects that whole invoice" + at, heldAt.getWindowInterestCollected(), heldAt.getWindowInterest(), 0);
            close("...the deferred balance down by what the tranche took up" + at, heldAt.getWindowDeferred(), 80 - grown, 1e-9);
            close("...the pool moving by what it declared, to the cent" + at, lending.getCash() + heldAt.getAdvancesToBank() - lentBefore,
                    heldAt.getAdvancedToBank() - heldAt.getRepaidByBank() - heldAt.getWindowInterestCollected() + heldAt.getInterestOnReserves()
                            - lending.depositInterest(), MoneyAudit.CENT);
            close("...and M0 by money made less money destroyed, at or above nothing" + at, heldAt.m0() - m0Was,
                    heldAt.getIssued() - heldAt.getRetired(), MoneyAudit.CENT);
        }

        resolutionWindowLaw();

        /* ================= 4. the city's paper ================= */
        out.println("\n--- 4. the city's note prices at policy + spreads ---");

        DebtManager market = new DebtManager();
        market.setPolicyRate(.05);
        market.setGDP(9_068);
        market.setTaxRevenue(1_916);
        market.setCashPosition(0);
        market.setCostOfFunds(0);
        market.updateInterest();
        close("the floor is the policy rate itself", market.floorRate(), .05, 1e-12);
        close("...so a debt-free city is quoted the dial",
                market.getRate(), .05, 1e-12);
        market.addLongTermBond(300_000, 240, 1, .05);
        market.updateInterest();
        close("...and one that owes, the dial plus both spreads",
                market.getRate(),
                .05 + market.gdpSpread() + market.revenueSpread(), 1e-12);
        assertTrue("...where the spreads are real, not zero",
                market.gdpSpread() + market.revenueSpread() > 0);
        close("the ceiling sits on the dial too, not under it",
                market.ceilingRate(), .05 + 2 * DebtManager.maxSpreadPerMeasure(), 1e-12);
        close("what a different dial would be quoted is the same sum",
                market.rateAtPolicy(.08), .08 + market.gdpSpread() + market.revenueSpread(),
                1e-12);
        market.setCostOfFunds(.07);
        close("...and nothing lends the city below what the money costs the bank",
                market.floorRate(), .07 + Bank.MIN_MARGIN, 1e-12);

        /* ================= the city ================= */
        out.println("\n--- a city with a bank in it ---");

        GameFiles files = GameFiles.scratch("centralbankcheck");
        Game city = new Game(files);
        // Roads first, and standing at once: nobody but the city owns
        // them, so the treasury has repairs of its own to pay - or to be
        // refused, in section 6. The shops, bakery and bank stand at once
        // too, so that its households' cells settle and shop (FS10).
        quietly(() -> standTheTown(city, 72));
        Bank bank = city.getBank();
        CentralBank cb = city.getCentralBank();
        DebtManager ledger = city.getDebtManager();
        out.printf("   m%d: %,.0f branch(es), cash $%,.0fk, deposits gathered $%,.0fk, treasury $%,.0fk%n",
                city.getMonth(), bank.getBranches(), bank.getCash(), bank.depositsGathered(),
                city.getCash());
        assertTrue("fixture: the city has a bank", bank.getBranches() >= 1 && !bank.isInsolvent());
        assertTrue("fixture: and a year of revenue for the ceiling", cb.trailingRevenue() > 0);
        assertTheCellsShop("the city", city);

        /* ================= 1 and 5. every kind of flow ================= */
        out.println("\n--- 1. money made less money destroyed is the change in M0 ---");

        // Reserves: shareholders capitalise the bank until it has spare cash -
        // the treasury did, by a gift, until 0.7.14, when the gift went (the
        // city's capital is a resolution's or the preferred's now, and neither
        // is on offer to a standing bank over its minimum).
        final double[] putIn = new double[1];
        quietly(() -> {
            putIn[0] = bank.borrowings() + 150_000;
            bank.injectCapital(0, putIn[0]);
        });
        double put = putIn[0];
        assertTrue("fixture: the bank has spare cash to be paid on", put > 0 && bank.cashReserves() > 0);
        play(city);
        close("the central bank paid exactly what the bank booked on its reserves",
                cb.getInterestOnReserves(), bank.getPlacementIncome(), 1e-9);
        assertTrue("...and it paid something", cb.getInterestOnReserves() > 0);

        // The window: the treasury sells the bank more paper than it has money
        // for - twice over since 0.7.1, because the households take up to half
        // of an issue at the settle (HouseholdBalance.MAX_HOUSEHOLD_PAPER_SHARE)
        // and the bank is the buyer of what is left. Twenty years: one of the
        // five terms (LongTermBond.MATURITIES).
        double ask = (bank.cashReserves() + bank.depositsGathered() + 100_000)
                / (1 - HouseholdBalance.MAX_HOUSEHOLD_PAPER_SHARE);
        quietly(() -> city.handleLongBondLogic(ask, 20, 100 * PriceLevel.FACTOR));
        Debt bond = null;
        for (Debt d : ledger.getDebt()) if (!d.isForeign()) bond = d;
        assertTrue("fixture: the treasury sold the bank a bond", bond != null);
        play(city);
        assertTrue("the bank bought it at the window", cb.getAdvancedToBank() > 0);
        double foreignCarried = bank.getForeignWholesale(), carriedRate = bank.getForeignFundingRate();   // BFW1: the rate it is locked at
        assertTrue("the issue's settled foreign liability is finite and nonnegative", Double.isFinite(foreignCarried) && foreignCarried >= 0);
        out.printf("   after the issue: actual window %.12g, foreign %.12g; this settled foreign stock is priced next month%n",
                cb.getAdvancesToBank(), foreignCarried);
        close("the whole bill is the secured and foreign bills, to the cent",
                bank.getFundingCost(), bank.getWindowFundingCost() + bank.getForeignFundingCost(), 1e-9);
        close("only the secured interest is the central bank's, to the cent",
                cb.getWindowInterest(), bank.getWindowFundingCost(), 1e-9);

        /* ---- 5. the treasury runs dry ---- */
        out.println("\n--- 5. a broke treasury draws advances, and repays them first ---");

        /*
         * A GAP BIG ENOUGH, AT A DIAL HIGH ENOUGH, that a month of the
         * advances' interest is twice the loss the central bank is carrying -
         * so the month after next remits something, and the remittance is
         * shown arriving rather than asserted at zero.
         */
        ledger.setPolicyRate(DebtManager.MAX_POLICY_RATE);
        double gap = Math.max(300_000, 2 * 12 * cb.getLossCarried() / DebtManager.MAX_POLICY_RATE);
        city.setCashForTest(-gap);
        play(city);
        close("the following existing month prices the foreign principal it actually carried at the rate it was locked at",
                bank.getForeignFundingCost(), foreignCarried * carriedRate / 12, 1e-9);
        close("the shortfall is advanced whole, net of the remittance that arrived first",
                cb.getAdvancedToTreasury(), gap - cb.getRemitted(), 1e-6);
        close("...and owed", cb.getAdvancesToTreasury(), cb.getAdvancedToTreasury(), 1e-6);
        assertTrue("...and journalled as printing on the bridge",
                journalAmount(city, "Advanced by the central bank (printed)") > 0);

        // The month's close struck a profit or a loss; next month pays it.
        double owed = cb.getAdvancesToTreasury();
        double dueStruck = cb.getRemittanceDue();
        double policy = ledger.getPolicyRate();
        double half = owed / 2;
        city.setCashForTest(half);
        double lossBefore = cb.getLossCarried();
        int kinds = play(city);
        close("the advances' interest is the policy rate on what was owed",
                cb.getAdvancesInterest(), owed * policy / 12, 1e-6);
        close("the remittance is last month's profit, as struck", cb.getRemitted(), dueStruck, 1e-9);
        close("cash above zero repays the advances before anything else",
                cb.getRepaidByTreasury(),
                Math.min(owed, half - owed * policy / 12 + dueStruck), 1e-6);
        List<TreasuryJournal.Entry> journal = city.getTreasuryJournal();
        assertTrue("...the first thing the month's journal records",
                !journal.isEmpty() && journal.get(0).label().equals("Repaid the central bank"));
        double profit = cb.getWindowInterest() + cb.getAdvancesInterest() - cb.getInterestOnReserves();
        close("the month's profit is the interest it took less what reserves cost",
                cb.monthProfit(), profit, 1e-9);
        close("...and it is owed back to the treasury once any loss is made good",
                cb.getRemittanceDue(), Math.max(0, profit - lossBefore), 1e-9);
        close("...or carried, if it was a loss",
                cb.getLossCarried(), Math.max(0, lossBefore - profit), 1e-9);
        out.printf("   the treasury's month held %d kinds of the central bank's flow%n", kinds);

        assertTrue("fixture: a profit was struck to remit", cb.getRemittanceDue() > 0);
        double dueNext = cb.getRemittanceDue();

        // A buyback pays the bank that held the bond - its share of it, since
        // 0.7.1, the households theirs (HoldersCheck). The treasury is given
        // the money first, because its cash is part of what the market prices.
        double principal = bond.getOustandingPrincipal();
        double bankFace = bond.bankPrincipal();
        double bankUnearned = bond.unaccretedOn(Debt.Holder.BANK, bankFace);
        city.setCashForTest(2 * principal);
        double bankCash = bank.getCash(), bankBook = bank.getCityBook(), bankEquity = bank.equity();
        double price = city.quoteRepurchase(bond);
        // CD4: the bank is paid the price of its own slices (the quote struck before the buy; it offers at fair, D34),
        // not a pro rata share of one price over every holder's face.
        Buyback.Result deal = city.quoteBuyback(bond, principal, Double.NaN);
        double paid = city.repurchaseDebt(bond);
        double bankPrice = deal.bankPaid();
        close("a buyback: the bank's share of the price goes to its cash", bank.getCash() - bankCash,
                bankPrice, 1e-6);
        close("...its book drops by its share of the principal", bankBook - bank.getCityBook(),
                bankFace, 1e-6);
        close("...and the difference against what it carried the paper at is its gain or loss",
                bank.equity() - bankEquity, bankPrice - (bankFace - bankUnearned), 1e-6);
        close("...and was the price quoted", paid, price, 1e-9);
        ledger.setPolicyRate(DebtManager.NEUTRAL_RATE);
        play(city);
        assertTrue("with the bond sold back, the bank repays the window", cb.getRepaidByBank() > 0);
        close("...and the month's profit reaches the treasury the month after",
                cb.getRemitted(), dueNext, 1e-9);
        close("...as a revenue line on its budget",
                city.getEconomyManager().getNationalAccounts().getCentralBankRemittance(), dueNext, 1e-9);

        // Section 1's closing assertions, under section 1's own title: they
        // print after 5 because 5 supplies the treasury's kinds (0.7.1 - they
        // used to sit under 5's heading).
        out.println("\n--- 1, closed: every kind of flow, and every month ---");
        for (int k = 0; k < KINDS.length; k++) {
            assertTrue("the run had " + KINDS[k], seen[k]);
        }
        /*
         * FIVE IS AS MANY AS ONE MONTH CAN HOLD. Two pairs of the eight exclude
         * each other: at the settle the bank either has spare cash, which earns
         * interest on reserves, or is past its deposits, which the window
         * charges - and the treasury either draws or repays. So the fullest
         * month is one side of each pair with the three that always can.
         */
        out.printf("   the fullest month held %d of the %d kinds%n", mostKindsInAMonth, KINDS.length);
        assertTrue("...and a month with five kinds at once, which is all a month can hold",
                mostKindsInAMonth >= 5);
        assertTrue(String.format("every month of %d closed the audit, and M0 moved by exactly the"
                + " money made", monthsPlayed), monthsBroken == 0);

        /* ================= 6. the ceiling and the arrears ================= */
        out.println("\n--- 6. the ceiling binds, and the promises are paid first ---");

        double ceiling = cb.ceiling();
        city.setCashForTest(-(1.5 * ceiling + cb.getAdvancesToTreasury()));
        play(city);
        out.printf("   owes $%,.0fk against a ceiling of $%,.0fk%n", cb.getAdvancesToTreasury(), cb.ceiling());
        assertTrue("fixture: the advances are past the ceiling", cb.ceilingBound());
        assertTrue("fixture: the city owns something that needs repairing",
                city.getEconomyManager().getCityMaintenanceBill() > 0);
        close("its repairs were refused, cash being nothing",
                city.getCityMaintenancePaid(), 0, 1e-9);
        double owedRepairs = city.getArrearsByLine().getOrDefault(TreasuryLine.CITY_REPAIRS, 0.0);
        close("...and owed to the builders as arrears",
                owedRepairs, city.getEconomyManager().getCityMaintenanceBill(), 1e-6);
        close("...who were paid the rest of the bill and not that part",
                city.getSectors().construction().getRepairsThisMonth(),
                city.getEconomyManager().getMaintenanceBillTotal() - owedRepairs, 1e-6);

        // A promise the size of the ceiling itself, so there is no mistaking
        // what the next month's advance is for.
        city.setCashForTest(0);
        double promise = cb.ceiling();
        close("a promise is paid whatever the treasury holds",
                city.treasuryPays(TreasuryLine.PENSIONS, promise), promise, 0);
        close("...overdrawing it", city.getCash(), -promise, 1e-9);
        double arrearsBefore = city.getArrearsTotal();
        close("a discretionary line is refused",
                city.treasuryPays(TreasuryLine.BUSINESS_SUBSIDIES, 500 * PriceLevel.FACTOR,
                        city.getSectors().retail().key()), 0, 0);
        close("...and the refusal is owed", city.getArrearsTotal() - arrearsBefore, 500 * PriceLevel.FACTOR, 1e-9);
        close("a purchase is refused and nothing is owed",
                city.treasuryPays(TreasuryLine.LAND, 500 * PriceLevel.FACTOR) + (city.getArrearsTotal() - arrearsBefore - 500 * PriceLevel.FACTOR),
                0, 1e-9);
        final Game.BuildResult[] built = new Game.BuildResult[1];
        double cashNow = city.getCash();
        quietly(() -> built[0] = city.buildStack(template(city, "Gravel Road"), 1, false));
        assertTrue("...a building the treasury cannot pay for is not ordered",
                built[0] != Game.BuildResult.SUCCESS && city.getCash() == cashNow);
        close("...nor capital put into the bank", city.treasuryPays(TreasuryLine.BANK_CAPITAL, 1_000 * PriceLevel.FACTOR), 0, 0);
        close("...nor reserves bought", city.buyForeignCurrency(1_000 * PriceLevel.FACTOR), 0, 0);

        play(city);
        assertTrue("the promise's overdraft is advanced past the ceiling",
                cb.getAdvancedToTreasury() > 0 && cb.getAdvancesToTreasury() > cb.ceiling());

        out.println("\n--- ...and the arrears are paid down first when cash returns ---");
        /*
         * THE ORDER, BY A FIXTURE (0.7.102). It was read off the journal's
         * order, "Repaid the central bank" before "Paid down arrears"; since
         * Jerus's A15 the arrears paid down are a budget line and not
         * journalled. So: cash for half the advances, and nothing is paid
         * down - the cash repays the central bank first.
         */
        double halfOwed = cb.getAdvancesToTreasury() / 2;
        double arrearsWaiting = city.getArrearsTotal();
        city.setCashForTest(halfOwed);
        play(city);
        double repaidFirst = 0;
        for (TreasuryJournal.Entry e : city.getTreasuryJournal()) {
            if (e.label().equals("Repaid the central bank")) repaidFirst -= e.amount();
        }
        assertTrue("fixture: cash for half what the central bank is owed, and arrears waiting", halfOwed > 0 && arrearsWaiting > 0);
        assertTrue("the cash repays the central bank first, and nothing is paid down while it is owed",
                repaidFirst > 0 && city.getArrearsPaidThisMonth() == 0
                        && city.getEconomyManager().getNationalAccounts().getArrearsPaid() == 0);
        double arrearsOwed = city.getArrearsTotal();
        double grantArrears = city.getArrearsByLine().getOrDefault(TreasuryLine.STUDENT_GRANTS, 0.0);
        assertTrue("fixture: the treasury owes arrears", arrearsOwed > 0);
        double advancesOwed = cb.getAdvancesToTreasury();
        String builders = city.getSectors().construction().key(), shops = city.getSectors().retail().key();
        double owedBuilders = city.getArrearsOwedTo(builders), owedShops = city.getArrearsOwedTo(shops);
        assertTrue("fixture: the builders are owed their repairs and the shops their subsidy",
                owedBuilders > 0 && owedShops >= 500 * PriceLevel.FACTOR);
        city.setCashForTest(advancesOwed * 1.2 + arrearsOwed + 200_000 * PriceLevel.FACTOR);
        play(city);
        /*
         * ...IN FULL, OR TO THE LAST OF WHAT IT MADE (GM1, 2026-12-13). The
         * fixture's cash is set, not earned: this city owes D$49,088k and the
         * bank has made D$48,901k (M0), and the month's interest retires
         * D$123k more, remitted only at the month's close. The bank takes
         * back no more than it made: M0 stops at nothing (it was D$-65k here
         * before GM1) and the rest stays on the overdraft.
         */
        // REV-GM1: against the reserves the repayment met at settlement (later flows move M0), and the exact remainder, a debt.
        double repaid = cb.getRepaidByTreasury(), met = cb.getRepaymentMet(), advanced = cb.getAdvancedToTreasury();
        assertTrue("fixture: the reserves the repayment met were fewer than the treasury owed", met > 0 && met < advancesOwed + advanced);
        close("the central bank took back the reserves it met at settlement, and no more", repaid, met, 0);
        close("...the rest is still owed, to the cent: what was owed and advanced, less the repayment",
                cb.getAdvancesToTreasury(), advancesOwed + advanced - repaid, MoneyAudit.CENT);
        assertTrue("...a debt, not a balance forgiven", cb.getAdvancesToTreasury() > MoneyAudit.CENT);
        assertTrue("...and M0 is not under nothing", cb.m0() >= 0);
        close("...and then the arrears", city.getArrearsTotal(), grantArrears, 1e-6);
        close("...every dollar of them", city.getArrearsPaidThisMonth(), arrearsOwed - grantArrears, 1e-6);
        /*
         * ...ON THE BUDGET'S LINE SINCE 0.7.102 (Jerus's A15: every monthly
         * treasury flow inside the budget's totals). Before: "...in that
         * order", read off the journal, which named them "Paid down arrears"
         * after "Repaid the central bank" (the order is the fixture above now).
         * The students' arrears are paid with their grant, on its line.
         */
        journal = city.getTreasuryJournal();
        boolean named = false;
        for (TreasuryJournal.Entry e : journal) named |= e.label().equals("Paid down arrears");
        close("...on the budget's own line, \"Arrears paid down\": what reached the businesses' tills",
                city.getEconomyManager().getNationalAccounts().getArrearsPaid(), arrearsOwed - grantArrears, 1e-6);
        assertTrue("...so the journal names none of it", !named);
        assertTrue(String.format("...and the audit closed on all %d months", monthsPlayed),
                monthsBroken == 0);

        // 0.7.55: until now the cash reached the till and no line of its
        // statement, and unexplained() held it (fixH2's finding).
        out.println("\n--- ...and a sector paid arrears shows them on its statement (0.7.55) ---");
        SectorBooks.SectorMonth builtBooks = city.getSectorBooks().get(builders);
        SectorBooks.SectorMonth shopBooks = city.getSectorBooks().get(shops);
        close("the builders' cash-flow statement carries the arrears paid them",
                builtBooks.arrearsPaid(), owedBuilders, 1e-6);
        close("...and the shops' theirs", shopBooks.arrearsPaid(), owedShops, 1e-6);
        // ...ON THE STATEMENT ITSELF (0.7.102, Jerus's A17: "add the line"). It has been a row of the cash flow
        // since 0.7.55; held here on the row the Sectors screen draws, not only on the books' figure.
        SectorStatements.Table builtCash = SectorStatements.cashFlow(builtBooks, city.getSectorBooks().previous(
                city.getSectors().construction()));
        close("...on the row its cash-flow statement draws, \"Arrears the city paid\", in its operating cash",
                builtCash.now(SectorStatements.CASH_ARREARS), owedBuilders, 1e-6);
        double onStatements = 0, worstGap = 0;
        boolean allClose = true;
        for (Sector s : city.getSectors().all()) {
            SectorBooks.SectorMonth m = city.getSectorBooks().get(s);
            onStatements += m.arrearsPaid();
            worstGap = Math.max(worstGap, Math.abs(m.unexplained()));
            if (!(Math.abs(m.unexplained()) <= MoneyAudit.tolerance(1e-6, m.unexplainedScale()))) allClose = false;
        }
        close("...every dollar paid down to a till is on a statement", onStatements,
                city.getArrearsPaidThisMonth(), 1e-6);
        out.printf("   the largest gap on any sector's statement: %.3g%n", worstGap);
        assertTrue("...and every sector's statement reconciles to its cash", allClose);

        /* ================= 7. the autopilot ================= */
        out.println("\n--- 7. the rule moves the dial, and the player's hand stops it ---");

        // FS10: A YEAR OF PRICES, CAUSED (it was played for, up to 60 months, from WG2): the index restored from a save array
        // that carries a year of readings, the oldest YEAR_RISE under the newest, as CurrencyCheck puts the city on a year of
        // inflation. No month count decides hasRate().
        PriceIndex prices = city.getPriceIndex();
        double[] pricesSaved = prices.toSaveArray();
        int pricesSeen = Math.max((int) Math.round(pricesSaved[4]), PriceIndex.WINDOW + 1);
        double pricesNow = prices.getIndex();
        pricesSaved[4] = pricesSeen;
        for (int k = 0; k < PriceIndex.WINDOW; k++) pricesSaved[5 + k] = pricesNow;
        pricesSaved[5 + pricesSeen % PriceIndex.WINDOW] = pricesNow / (1 + YEAR_RISE);
        // ASH2: the rule reads the core (ruleInflation()), its count and ring the array's last 1 + WINDOW slots (PriceIndex.CORE_TAIL): the year goes on it too.
        int coreAt = pricesSaved.length - PriceIndex.WINDOW;
        int coreSeen = Math.max((int) Math.round(pricesSaved[coreAt - 1]), PriceIndex.WINDOW + 1);
        double coreNow = prices.getCoreIndex();
        pricesSaved[coreAt - 1] = coreSeen;
        for (int k = 0; k < PriceIndex.WINDOW; k++) pricesSaved[coreAt + k] = coreNow;
        pricesSaved[coreAt + coreSeen % PriceIndex.WINDOW] = coreNow / (1 + YEAR_RISE);
        prices.restore(pricesSaved);
        out.printf("   the price index restored to a year of prices: %.1f%% on the year, read at the month's open%n",
                prices.inflation() * 100);

        ledger.setPolicyRate(.20);
        ledger.setAutopilot(true);
        assertTrue("fixture: there is a year of prices to read", city.getPriceIndex().hasRate());
        close("fixture: the year reads the rise it was given", city.getPriceIndex().inflation(), YEAR_RISE, 1e-9);
        close("fixture: ...and so does the rule's reading, the core's (ruleInflation())", city.getPriceIndex().ruleInflation(), YEAR_RISE, 1e-9);
        double inflation = city.getPriceIndex().ruleInflation();
        double advised = ledger.advisedPolicyRate(inflation);
        assertTrue("fixture: the rule wants something else", Math.abs(advised - .20) > 1e-6);
        double said = ledger.ruledDial(inflation, 0);
        play(city);
        // ASH2: the rule smooths: its month moves the dial RULE_CLOSE of the way from where the player left it to the rule's rate, on the quarter point nearest.
        close("with the rule's hand on it, the month opens with the dial where the rule's month says (ruledDial(), read before it)",
                ledger.getPolicyRate(), said, 0);
        assertTrue("...moved from the player's 20% toward the rule's rate, and not past it",
                Math.abs(ledger.getPolicyRate() - advised) < Math.abs(.20 - advised) && (ledger.getPolicyRate() - advised) * (.20 - advised) >= 0);
        ledger.takeTheDial(.07);
        assertTrue("the player's hand takes it back", !ledger.isAutopilot());
        play(city);
        close("...and the rule leaves it where the player put it", ledger.getPolicyRate(), .07, 1e-12);

        ledger.setAutopilot(true);
        final Game[] back = new Game[1];
        quietly(() -> {
            city.saveGame(4, "the rule's hand");
            back[0] = new Game(files);
            back[0].loadGameSave(4);
        });
        assertTrue("the toggle survives a save", back[0].getDebtManager().isAutopilot());
        ledger.takeTheDial(0);
        quietly(() -> {
            city.saveGame(5, "a dial at zero");
            back[0] = new Game(files);
            back[0].loadGameSave(5);
        });
        assertTrue("...off, too", !back[0].getDebtManager().isAutopilot());
        close("...and a dial at 0% reloads at 0%, not the 3% default",
                back[0].getDebtManager().getPolicyRate(), 0, 0);
        ledger.takeTheDial(.04);

        /* ================= 9. the save ================= */
        out.println("\n--- 9. everything survives a save ---");

        // Something to carry: the treasury broke again, arrears owed.
        city.setCashForTest(-(1.5 * cb.ceiling()));
        play(city);
        city.setCashForTest(0);
        city.treasuryPays(TreasuryLine.CONSTRUCTION_SUBSIDY, 250 * PriceLevel.FACTOR);
        assertTrue("fixture: advances and arrears to carry",
                cb.getAdvancesToTreasury() > 0 && city.hasArrears());
        quietly(() -> {
            city.saveGame(6, "the central bank's books");
            back[0] = new Game(files);
            back[0].loadGameSave(6);
        });
        Game reloaded = back[0];
        double[] was = cb.toSaveArray(), is = reloaded.getCentralBank().toSaveArray();
        boolean same = was.length == is.length;
        for (int i = 0; same && i < was.length; i++) same = Math.abs(was[i] - is[i]) <= 1e-9;
        assertTrue("the central bank's whole balance sheet reloads exactly", same);
        close("...M0", reloaded.getCentralBank().m0(), cb.m0(), 1e-9);
        close("...what the treasury owes it", reloaded.getCentralBank().getAdvancesToTreasury(),
                cb.getAdvancesToTreasury(), 1e-9);
        close("...the ceiling", reloaded.getCentralBank().ceiling(), cb.ceiling(), 1e-9);
        assertTrue("...and the arrears, line by line",
                reloaded.getArrearsByLine().equals(city.getArrearsByLine()));
        close("...and M2", reloaded.getM2(), city.getM2(), 1e-6);
        double[] m0History = reloaded.getHistorySave().aligned("m0");
        close("...and a year of M0 behind it", m0History[m0History.length - 1],
                Math.round(cb.m0() * 100) / 100.0, .005);

        /* ================= 8. a currency reform ================= */
        out.println("\n--- 8. a reform scales the money and not the ratios ---");

        double m0 = cb.m0(), adv = cb.getAdvancesToTreasury(), window_ = cb.getAdvancesToBank();
        double loss = cb.getLossCarried(), ceil = cb.ceiling(), unpaid = city.getArrearsTotal();
        double printed = cb.getPrintedLifetime(), m2 = city.getM2(), rate = ledger.getPolicyRate();
        final boolean[] reformed = new boolean[1];
        quietly(() -> reformed[0] = city.reformCurrencyForTest(100));
        assertTrue("fixture: the reform happened", reformed[0]);
        close("M0 is a hundredth", cb.m0(), m0 / 100, 1e-6);
        close("...the treasury's advances", cb.getAdvancesToTreasury(), adv / 100, 1e-6);
        close("...the bank's at the window", cb.getAdvancesToBank(), window_ / 100, 1e-6);
        close("...the loss carried", cb.getLossCarried(), loss / 100, 1e-6);
        close("...printed since founding", cb.getPrintedLifetime(), printed / 100, 1e-6);
        close("...the ceiling", cb.ceiling(), ceil / 100, 1e-6);
        close("...and the arrears", city.getArrearsTotal(), unpaid / 100, 1e-6);
        close("but the policy rate is the policy rate", ledger.getPolicyRate(), rate, 0);
        close("...the advances against the ceiling are where they were",
                cb.getAdvancesToTreasury() / cb.ceiling(), adv / ceil, 1e-9);
        close("...and M0 against M2", cb.m0() / city.getM2(), m0 / m2, 1e-9);
        int brokenBefore = monthsBroken;
        play(city);
        assertTrue("...and the first month in the new money closes", monthsBroken == brokenBefore);

        /* ================= 10. an old save ================= */
        out.println("\n--- 10. a save from before the central bank founds an empty one ---");

        /*
         * The bank is in resolution here and bids nothing (Game.auctionBidders()), so it is brought back into business first
         * (ASH4-A, 2026-11-30), with room over Bank.RISK_CITY for the note. Under Auction.MAX_SPARE_IN_ONE_ISSUE the households bid a
         * quarter of a spare of 1.20 (0.30) and the firms 0.06. Until REV-CUR1 delta 2 (3) that was short of the smallest issue
         * worth selling, Game.minimumIssueSize(), its floor left unscaled by the reform above at 1.29, and without the bank the sale
         * booked nothing; the floor is the founding's in today's unit now (0.0129), and the bank's bid stays as the note's fixture.
         */
        Bank thin = city.getBank();
        thin.injectCapital(Math.max(0, thin.resolutionExitEquity() - thin.equity())
                + NOTE_ROOM * city.minimumIssueSize() * Bank.RISK_CITY * thin.capitalMinimum());
        thin.resolveIfFailed();
        assertTrue("fixture: the bank is in business, so it bids for the note", !thin.isInsolvent());
        quietly(() -> city.handleTBillLogic(20_000 * PriceLevel.FACTOR, Game.BUILD_NOTE_MONTHS, 1000.0 * PriceLevel.FACTOR));
        int notesBefore = 0;
        double unsettledBefore = 0;
        for (Debt d : ledger.getDebt()) {
            if (!(d instanceof ShortTermTBill)) continue;
            notesBefore++;
            unsettledBefore += d.getSettleDue();
        }
        assertTrue("fixture: the city carries a note", notesBefore > 0);
        assertTrue("fixture: ...sold and not yet settled when the city is saved", unsettledBefore > 0);
        quietly(() -> city.saveGame(7, "before the central bank"));
        com.google.gson.JsonObject json = com.google.gson.JsonParser.parseString(
                Files.readString(files.saveFile(7))).getAsJsonObject();
        for (String key : new String[] {"centralBank", "treasuryArrearsKeys",
                "treasuryArrearsAmounts", "policyAutopilot"}) {
            assertTrue("fixture: the save carried " + key, json.has(key));
            json.remove(key);
        }
        Files.writeString(files.saveFile(7), json.toString());
        quietly(() -> {
            back[0] = new Game(files);
            back[0].loadGameSave(7);
        });
        Game old = back[0];
        assertTrue("it loads", old.getLoadFailure() == null && old.getMonth() > 1);
        CentralBank founded = old.getCentralBank();
        close("with an empty central bank: nothing made", founded.m0(), 0, 0);
        close("...nothing advanced", founded.getAdvancesToTreasury() + founded.getAdvancesToBank(), 0, 0);
        close("...nothing printed", founded.getPrintedLifetime(), 0, 0);
        assertTrue("...nothing owed in arrears", !old.hasArrears());
        assertTrue("...and the player's hand on the dial", !old.getDebtManager().isAutopilot());
        java.util.List<Debt> unsettled = new java.util.ArrayList<>();
        double unsettledLoaded = 0;
        for (Debt d : old.getDebtManager().getDebt()) {
            if (!(d instanceof ShortTermTBill) || !(d.getSettleDue() > 0)) continue;
            unsettled.add(d);
            unsettledLoaded += d.getSettleDue();
        }
        close("the loaded city owes its buyers what the note's sale left unsettled", unsettledLoaded, unsettledBefore, 1e-6);
        assertTrue("...so it carries a note to settle", !unsettled.isEmpty());
        int brokenOld = monthsBroken;
        play(old);
        for (Debt d : unsettled) {
            double held = 0;
            for (Debt.Holder h : Debt.Holder.values()) held += d.heldBy(h);
            assertTrue("the note settled after the load: nothing owed, nothing unsettled", d.getSettleDue() == 0 && d.unsettledFace() == 0);
            close("...and its holders hold all of it", held, d.getOustandingPrincipal(), 1e-6);
        }
        for (int i = 0; i < Game.BUILD_NOTE_MONTHS; i++) play(old);
        assertTrue("and it runs, closing the audit and the M0 identity every month",
                monthsBroken == brokenOld);
        int notesAfter = 0;
        for (Debt d : old.getDebtManager().getDebt()) if (d instanceof ShortTermTBill) notesAfter++;
        assertTrue("...and runs its note off", notesAfter < notesBefore);

        old.interruptPressForTest();
        quietly(old::newGame);
        close("a new game after a load founds a fresh central bank",
                old.getCentralBank().m0() + old.getCentralBank().getPrintedLifetime(), 0, 0);
        assertTrue("...with nothing owed", !old.hasArrears());
        // REV-GM1 delta 3: the press's month phase (Game.pressRoom()) is the instance's; a month interrupted between the treasury's
        // settlement and the press leaves it behind, and a new game or a load on the same Game begins between months.
        assertTrue("...and the treasury's settlement ahead of the next press, whatever the month before left (REV-GM1 delta 3)",
                old.isTreasuryAhead());
        old.interruptPressForTest();
        quietly(() -> old.loadGame(7));
        assertTrue("a load on the same Game begins between months too, the treasury's settlement ahead",
                old.getLoadFailure() == null && old.isTreasuryAhead());

        theHoldingsDial(files);
        theCeilingDial(files);
        theWholeBook();
        theSplitFloor();
        theRolloverAtIssue();
        theSurplusPaysEveryone();
        theParRolledIntoAHeldLine();
        howStrict();

        out.println("\n--- the next press as quoted, over every played month: never more than the press met (GM1, REV-GM1 deltas 2 to 4) ---");
        assertTrue(String.format("the room the quote read was never more than the press met (%d months played, %d with room quoted)",
                monthsAudited, monthsRoomQuoted), monthsRoomOver == 0 && monthsRoomQuoted > 0);
        assertTrue(String.format("...and the screen's words for every sale and purchase claimed no bound the booking could break, both kinds of"
                + " sale among them (%d months quoted a sale: %d cut to the room, %d within it, %d of those cut at the press; %d a purchase;"
                + " the face booked moved from the quote's in %d)", monthsSaleQuoted, monthsSaleCut, monthsSaleFits, monthsCutAtPress,
                monthsBuyQuoted, monthsFaceMoved), monthsWordsBound == 0 && monthsSaleCut > 0 && monthsSaleFits > 0);

        out.println(fails == 0 ? "\nAll checks passed." : "\n" + fails + " FAILED");
        System.exit(fails);
    }

    /* =====================================================================
       11-15. THE HOLDINGS DIAL (0.7.1) - QE and QT, on a city of its own.
       ===================================================================== */

    /**
     * The long end's shape: the premium at twenty years less what the holdings
     * compress - the twenty-year rate less the dial the market expects over
     * those years and the credit spread (the curve taken apart, CD1). Until
     * CD1 it was read as the twenty-year rate over the note's, which was the
     * same figure while the curve sat on the dial in parallel; the dial the
     * market expects now moves the two apart (spec-city-debt section 3).
     */
    static double shape20(DebtManager m) {
        return m.curveRate(240) - m.expectedDialOver(240) - m.creditSpread();
    }

    static void theHoldingsDial(GameFiles files) throws Exception {
        out.println("\n--- 11. the holdings dial buys the bank's term paper with money it makes ---");

        Game city = new Game(files);
        quietly(() -> {
            city.run();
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
        Bank bank = city.getBank();
        CentralBank cb = city.getCentralBank();
        DebtManager ledger = city.getDebtManager();

        /*
         * A BANK HOLDING $1,000k OF TWENTY-YEAR PAPER, ALL OF IT: the issue's
         * yield is marked at nothing over the bank's deposit rate, so the
         * households - who take their share at the settle when the paper pays
         * them more than the bank does (HoldersCheck) - take none, and the
         * bank is the whole of the market the dial buys from.
         */
        quietly(() -> city.handleLongBondLogic(1_000 * PriceLevel.FACTOR, 20, 100 * PriceLevel.FACTOR));
        Debt bond = null;
        for (Debt d : ledger.getDebt()) if (DebtManager.isTermPaper(d)) bond = d;
        assertTrue("fixture: the treasury sold a twenty-year bond", bond != null);
        bond.markIssued(bond.getSettleDue(), 0);
        // ...and the auction allotted them none (CD2: what the households take is
        // their allotment now, not a share the issue yield gives).
        bond.allotHouseholdsFace = bond.allotHouseholdsCash = 0;
        // ...nor the businesses nor the world (PT1-M4): the auction allots a sliver (0.05 of the 1,000 here) to
        // businesses with spare cash and to the world, which the settle then keeps off the bank's book. The bank is meant
        // to be the whole of the market here, so those two allotments are struck out as the households' is.
        bond.allotFirmsFace = bond.allotFirmsCash = 0;
        bond.allotWorldFace = bond.allotWorldCash = 0;
        play(city);
        close("fixture: ...and the bank holds all of it", bond.bankPrincipal(),
                bond.getOustandingPrincipal(), 1e-9);
        close("fixture: ...and the central bank none", cb.getPaperHeld(), 0, 0);
        close("with nothing held, the long end is the table's premium over the note",
                shape20(ledger), DebtManager.TERM_PREMIUM_20Y, 1e-12);

        // The dial at 30%, and what one month of it should buy, at the market
        // value the operation will see at the top of the month.
        cb.setTargetShare(.30);
        double term = ledger.termPrincipal();
        double face = CentralBank.QE_SPEED * .30 * term;
        city.strikeTheCurve();   // the expectations the top will strike first (CD1)
        double price = ledger.marketValue(bond) * face / bond.getOustandingPrincipal();
        double unearned = bond.unaccretedOn(Debt.Holder.BANK, face);
        double bookBefore = ledger.bankPrincipal();
        double m0Before = cb.m0(), discountBefore = cb.getPaperDiscount();
        play(city);
        close("after one month the central bank holds QE_SPEED x 30% of it, at face",
                cb.getPaperHeld(), face, 1e-6);
        close("...which is what the paper says it holds", ledger.centralBankPrincipal(), cb.getPaperHeld(), 1e-9);
        close("it paid the market value at the curve", cb.getBoughtPaper(), price, 1e-6);
        close("...and the bank was paid exactly that", bank.getPaperSoldToCentralBank(), price, 1e-6);
        close("...money it made: the audit's issue carries the price",
                cb.getIssued() - (cb.getInterestOnReserves() + cb.getAdvancedToBank()
                        + cb.getAdvancedToTreasury() + cb.getRemitted()), price, 1e-6);
        close("...and M0 moved by exactly what it made less what it destroyed",
                cb.m0() - m0Before, cb.getIssued() - cb.getRetired(), 1e-6);
        close("the bank's book fell by the face", bookBefore - ledger.bankPrincipal(), face, 1e-6);
        close("...and its book on the bank's own sheet with it", bank.getCityBook(), ledger.bankPrincipal(), 1e-6);
        close("the bank booked its gain against what it carried the paper at",
                bank.getPaperGains(), price - (face - unearned), 1e-6);
        // CBAC1: the central bank carries its paper at amortised cost, as the Fed does (its "unamortized premiums" and discounts on
        // securities held outright): what it paid is its cost, and the premium or discount is earned off over the life.
        close("...and the central bank booked nothing for what it bought: no gain or loss on paper",
                cb.getPaperGains(), 0, 1e-6);
        close("...its own discount the face less the price, less the month's step on it (CBAC1)",
                cb.getPaperDiscount() - discountBefore, face - price - cb.getPaperAccreted(), 1e-6);
        double share = cb.getPaperHeld() / ledger.termPrincipal();
        close("compression(240) is the twenty-year premium times the share held over the share it is whole at",
                ledger.compression(240),
                DebtManager.TERM_PREMIUM_20Y * share / CentralBank.FULL_COMPRESSION_SHARE * CentralBank.QE_COMPRESSION, 1e-12);
        close("the twenty-year rate sits exactly compression(240) under the table",
                shape20(ledger), DebtManager.TERM_PREMIUM_20Y - ledger.compression(240), 1e-12);
        close("...and the note carries none of it", ledger.compression(6), 0, 0);
        close("...so the short end is where it was: the dial and the spreads",
                ledger.curveRate(0) - ledger.floorRate()
                        - ledger.gdpSpread() - ledger.revenueSpread(), 0, 1e-12);

        /* ---- 12. the coupon on its share ---- */
        out.println("\n--- 12. the coupon on its share is the central bank's, destroyed, and remitted ---");
        double lossBefore = cb.getLossCarried();
        play(city);
        double heldNow = bond.centralBankPrincipal();
        double coupon = bond.getMonthlyInterestExpense() * heldNow / bond.getOustandingPrincipal();
        close("the coupon on its share arrived at the central bank", cb.getPaperCoupons(), coupon, 1e-6);
        assertTrue("...and was destroyed with the rest of what it took back",
                cb.getPaperCoupons() > 0 && cb.getRetired() >= cb.getPaperCoupons());
        double profit = cb.getWindowInterest() + cb.getAdvancesInterest() + cb.getPaperCoupons() + cb.getPaperAccreted()
                + cb.getPaperGains() - cb.getInterestOnReserves();
        close("the month's profit carries it", cb.monthProfit(), profit, 1e-9);
        double due = cb.getRemittanceDue();
        close("...owed back to the treasury once any loss is made good", due,
                Math.max(0, profit - lossBefore), 1e-9);
        play(city);
        close("...and remitted the month after", cb.getRemitted(), due, 1e-9);

        /* ---- 13. QT ---- */
        out.println("\n--- 13. the dial to nothing sells it back, and the curve returns to the table ---");
        double held = cb.getPaperHeld();
        assertTrue("fixture: the central bank holds some of the bond", held > 0);
        cb.setTargetShare(0);
        double retiredForIt = 0, bankPaid = 0;
        int months = 0;
        int speedMonths = (int) Math.ceil(1 / CentralBank.QE_SPEED);
        for (; months < speedMonths && cb.getPaperHeld() > 0; months++) {
            play(city);
            retiredForIt += cb.getSoldPaper();
            bankPaid += bank.getPaperBoughtFromCentralBank();
        }
        out.printf("   sold $%,.2fk of face back in %d month(s)%n", held, months);
        close("the dial to 0 sells it all back within the speed's months", cb.getPaperHeld(), 0, 1e-9);
        close("...the paper agrees", ledger.centralBankPrincipal(), 0, 1e-9);
        assertTrue("...a step at a time, not in one month", months > 1);
        close("money retired equals what the bank paid", retiredForIt, bankPaid, 1e-9);
        close("...and the curve returns to the table", shape20(ledger), DebtManager.TERM_PREMIUM_20Y, 1e-12);

        /* ---- 14. the save ---- */
        out.println("\n--- 14. the holdings survive a save ---");
        cb.setTargetShare(.30);
        play(city);
        play(city);
        assertTrue("fixture: holdings to carry", cb.getPaperHeld() > 0);
        // Half way through a move: the dial turned down while the setting
        // before it still sets the pace. A reload that forgot the setting
        // before would step at the new dial's pace alone (the 0.7.1 docs pass
        // found the load path doing exactly that).
        cb.setTargetShare(.10);
        assertTrue("fixture: the dial was moved, so the setting before it is not the dial",
                cb.getPreviousTarget() != cb.getTargetShare() && cb.getPreviousTarget() > 0);
        double stepBefore = cb.stepFor(ledger.termPrincipal());
        final Game[] back = new Game[1];
        quietly(() -> {
            city.saveGame(8, "the holdings");
            back[0] = new Game(files);
            back[0].loadGameSave(8);
        });
        CentralBank reloaded = back[0].getCentralBank();
        close("the paper it holds", reloaded.getPaperHeld(), cb.getPaperHeld(), 1e-9);
        close("...the dial", reloaded.getTargetShare(), cb.getTargetShare(), 0);
        close("...and the setting before it, which sets the pace", reloaded.getPreviousTarget(),
                cb.getPreviousTarget(), 0);
        close("...so the reloaded city steps at the same pace",
                reloaded.stepFor(back[0].getDebtManager().termPrincipal()), stepBefore, 1e-9);
        close("...what the paper says it holds", back[0].getDebtManager().centralBankPrincipal(),
                ledger.centralBankPrincipal(), 1e-9);
        close("...and the long end of the curve", shape20(back[0].getDebtManager()), shape20(ledger), 1e-12);

        /* ---- 15. a reform ---- */
        out.println("\n--- 15. a reform scales the holdings and not the dial ---");
        double paper = cb.getPaperHeld(), dial = cb.getTargetShare(), comp = ledger.compression(240);
        double onPaper = ledger.centralBankPrincipal();
        final boolean[] reformed = new boolean[1];
        quietly(() -> reformed[0] = city.reformCurrencyForTest(100));
        assertTrue("fixture: the reform happened", reformed[0]);
        close("the paper it holds is a hundredth", cb.getPaperHeld(), paper / 100, 1e-9);
        close("...on the paper too", ledger.centralBankPrincipal(), onPaper / 100, 1e-9);
        close("the dial does not move", cb.getTargetShare(), dial, 0);
        close("...nor the compression it buys", ledger.compression(240), comp, 1e-12);
        int brokenBefore = monthsBroken;
        play(city);
        assertTrue("...and the first month in the new money closes", monthsBroken == brokenBefore);
        assertTrue(String.format("every month the holdings were played closed the audit, and M0"
                + " moved by exactly the money made (%d months in all)", monthsPlayed), monthsBroken == 0);

        /* ---- 15b. a sale is paid in reserves (GM1) ---- */
        out.println("\n--- 15b. a sale fetches no more than the reserves it is paid in (GM1, CentralBank's NO MORE THAN IT MADE) ---");
        cb.setTargetShare(0);
        Game.HoldingsPlan ask = city.holdingsPlan();
        assertTrue("fixture: with the dial at nothing it plans a sale of the paper it holds", !ask.centralBankBuys() && ask.movesTheBank() && ask.price() > 0);
        // The reserves taken down to a fifth of what that sale fetches by the bank's own retirement for gold (goldPaidOut() at a reprice,
        // settleGoldRedeemed() at the next top; FB14), as a Gold city's sales take its money home.
        double keep = ask.price() / 5;
        cb.goldPaidOut(cb.getReserves() - keep);
        cb.settleGoldRedeemed();
        close("fixture: the reserves are a fifth of what the sale would fetch", cb.getReserves(), keep, 1e-9);
        Game.HoldingsPlan cut = city.holdingsPlan();
        assertTrue(String.format("the sale is cut to what the reserves pay for (%.6f of %.6f)", cut.price(), city.pressRoom()),
                cut.roomCut() && cut.price() <= city.pressRoom() && cut.price() > keep * (1 - 1e-6));
        assertTrue("...on less face than the dial asked", cut.face() < ask.face());
        double cutPieces = 0;
        for (double f : cut.faceOf()) cutPieces += f;
        close("...and the face it books is the face its pieces move, to the bit (REV-GM1)", cut.face(), cutPieces, 0);
        // REV-GM1: the next press quoted on what the top of the month leaves. The gold the mint paid out at a reprice is retired there,
        // before the holdings step (Game, settleGoldRedeemed()), so the Policy screen promises no more than will be sold.
        cb.goldPaidOut(keep / 2);
        Game.HoldingsPlan quoted = city.holdingsPlan();
        assertTrue(String.format("the next press is quoted on the reserves the gold's retirement leaves (%.6f of %.6f, REV-GM1)", quoted.price(), keep / 2),
                quoted.price() <= keep / 2 && quoted.price() > keep / 2 * (1 - 1e-6));
        cb.settleGoldRedeemed();
        close("...which is the sale planned once it is retired", city.holdingsPlan().price(), quoted.price(), 1e-12 * keep);
        // REV-GM1 delta 3: a sale the room cuts, played across a rate cut. The quote prices the paper on today's curve; the month
        // restrikes the curve (strikeTheCurve()) before the press prices it, so the face the room buys moves with the rate, and the
        // screen's words are an estimate with no bound (HoldingsPlan.saleWords()).
        // The cut is taken in two steps, half here and half in the month after (REV-GM1 delta 4).
        ledger.setAutopilot(false);
        double rateBefore = ledger.getPolicyRate();
        Game.HoldingsPlan capped = city.holdingsPlan();
        assertTrue("fixture: the next press's sale is cut to the room", capped.roomCut() && capped.movesTheBank());
        ledger.setPolicyRate((rateBefore + DebtManager.MIN_POLICY_RATE) / 2);
        assertTrue(String.format("fixture: the dial is cut before the month (%.4f to %.4f)", rateBefore, ledger.getPolicyRate()),
                ledger.getPolicyRate() < rateBefore - .01);
        String cappedWords = capped.saleWords("F");
        play(city);
        Game.HoldingsPlan pressed = city.getPressPlanMet();
        double quotedEach = capped.price() / capped.face(), pressedEach = pressed.face() > 0 ? pressed.price() / pressed.face() : 0;
        out.printf("   quoted %.6f of face for %.6f; the press booked %.6f of face for %.6f%n", capped.face(), capped.price(), pressed.face(),
                pressed.price());
        assertTrue(String.format("fixture: the month priced the paper anew at the press (%.6f a unit of face quoted, %.6f booked)", quotedEach,
                pressedEach), pressed.face() > 0 && Math.abs(pressedEach / quotedEach - 1) > 1e-4);
        assertTrue("the screen's words for a sale the room cuts claim no bound the booking could break (REV-GM1 delta 3): \"" + cappedWords + "\"",
                claimsNoBound(cappedWords));
        assertTrue("...they give the face as an estimate at today's prices, the price set at the press",
                cappedWords.startsWith("about F ") && cappedWords.contains("today's prices") && cappedWords.contains(Game.HoldingsPlan.ESTIMATE_WORDS));
        // REV-GM1 delta 4: a sale that fits the room today and meets it at the press. The dial's second cut goes in first, as a player's
        // would, so the quote is the one the screen shows. The mint's payment (mintGold(), GD4) gives the bank room for the whole sale; the
        // gold it pays out (goldPaidOut(), FB14) takes the room down to a hair over that sale. The month restrikes the curve before the
        // press, the paper costs more there, and the press cuts the sale to the room (cutSaleToRoom()). An exact face would have broken.
        double fitsBy = .002;
        ledger.setPolicyRate(DebtManager.MIN_POLICY_RATE);
        cb.mintGold(2 * ask.price());
        Game.HoldingsPlan whole = city.holdingsPlan();
        assertTrue("fixture: the mint's payment leaves room for the whole sale", !whole.roomCut() && whole.movesTheBank() && !whole.centralBankBuys());
        cb.goldPaidOut(city.pressRoom() - whole.price() * (1 + fitsBy));
        cb.settleGoldRedeemed();
        Game.HoldingsPlan fits = city.holdingsPlan();
        double roomToday = city.pressRoom();
        assertTrue(String.format("fixture: the next press's sale fits the room today (%.6f of %.6f)", fits.price(), roomToday),
                !fits.roomCut() && fits.movesTheBank() && !fits.centralBankBuys() && fits.price() < roomToday
                        && fits.price() > roomToday * (1 - 2 * fitsBy));
        String fitsWords = fits.saleWords("F");
        play(city);
        Game.HoldingsPlan atPress = city.getPressPlanMet();
        out.printf("   quoted %.6f of face for %.6f in a room of %.6f; the press booked %.6f of face for %.6f in a room of %.6f%n", fits.face(),
                fits.price(), roomToday, atPress.face(), atPress.price(), city.getPressRoomMet());
        assertTrue("fixture: the press met the room first, on the month's curve, and booked less face than quoted",
                atPress.roomCut() && atPress.face() < fits.face());
        assertTrue("the screen's words for a sale that fits the room today claim no bound either (REV-GM1 delta 4): \"" + fitsWords + "\"",
                claimsNoBound(fitsWords));
        assertTrue("...and give its face as an estimate at today's prices, the price set at the press",
                fitsWords.startsWith("about F ") && fitsWords.contains("today's prices") && fitsWords.contains(Game.HoldingsPlan.PRICE_WORDS));
        // REV-GM1 delta 2, the reviewer's second case, played (15b's city plays three months: the suite's budget, 2026-12-11): the treasury
        // owes the bank all its reserves and more, and holds the cash to repay it. settleTreasury() takes every reserve back before the
        // holdings step, so the quote is no sale, and the month books no less (the purchases at issue after the repayment may leave it
        // some to sell: the quote is a floor). Every played month holds its quote the same way (pressAudit()).
        // Played before the coupon below, which books the bank's income outside a month, where no month's profit would see it.
        cb.goldPaidOut(cb.getReserves());
        cb.settleGoldRedeemed();
        cb.advanceToTreasury(keep);
        city.setCashForTest(Math.max(city.getCash(), 4 * cb.getAdvancesToTreasury()));
        assertTrue("fixture: the treasury owes the bank all its reserves and more, and holds the cash to repay it",
                cb.getReserves() > 0 && cb.getAdvancesToTreasury() >= cb.getReserves() && city.getCash() >= cb.getAdvancesToTreasury());
        Game.HoldingsPlan owedFirst = city.holdingsPlan();
        close("the next press is quoted no sale: the treasury's repayment takes every reserve first (REV-GM1 delta 2)", owedFirst.price(), 0, 0);
        play(city);
        double booked = cb.getSoldPaper();
        assertTrue(String.format("...and the month booked no less than it quoted (%.6f)", booked),
                booked >= owedFirst.price());
        // REV-GM1: a payment past the reserves through the treasury's own cash and journal - a coupon on the paper the bank holds, three
        // times its reserves - not the bank's word for them (GoldStandardCheck 16). No month is played after it.
        if (cb.getReserves() < keep / 2) cb.advanceToTreasury(keep / 2 - cb.getReserves());
        assertTrue("fixture: the bank holds reserves for the coupon to pass", cb.getReserves() > 0);
        Debt couponed = null;
        for (Debt d : city.holdingsPlan().pieces()) if (d.centralBankPrincipal() > 0) { couponed = d; break; }
        assertTrue("fixture: the central bank holds a piece for a coupon", couponed != null);
        if (couponed != null) {
            double outstanding = couponed.getOustandingPrincipal(), reservesThen = cb.getReserves();
            double owed = 3 * reservesThen * outstanding / couponed.centralBankPrincipal();
            double toBank = owed * couponed.centralBankPrincipal() / outstanding;
            double outside = owed * couponed.householdPrincipal() / outstanding + toBank + owed * couponed.firmPrincipal() / outstanding
                    + owed * couponed.worldPrincipal() / outstanding;
            city.setCashForTest(Math.max(city.getCash(), 10 * owed));
            double cashThen = city.getCash(), journalThen = lentBackLine(city), advancedThen = cb.getAdvancedToTreasury();
            city.payDomesticCoupon(couponed, owed);
            double lent = cb.getAdvancedToTreasury() - advancedThen;
            close("fixture: the coupon passes the reserves, and the bank lends the rest back", lent, toBank - reservesThen, 1e-9 * toBank);
            close("the treasury's cash moved by the coupon less what the bank lent it back (its cash, not the bank's word)",
                    city.getCash() - cashThen, lent - outside, 1e-9 * owed);
            close("...and its journal names the advance", lentBackLine(city) - journalThen, lent, 1e-9 * owed);
            close("...and M0 is nothing, to the bit", cb.m0(), 0, 0);
        }
    }

    /** What this month's treasury journal holds on the line Game.centralBankLentBack() writes (GM1). */
    static double lentBackLine(Game city) {
        double sum = 0;
        for (TreasuryJournal.Entry e : city.getTreasuryJournalBook().thisMonth())
            if (e.label().equals(Game.CENTRAL_BANK_LENT_BACK)) sum += e.amount();
        return sum;
    }

    /* =====================================================================
       16. THE CEILING AS A DIAL (0.7.2) - on a city of its own, with no road
       or grant of the city's that a refusal could leave owed, so the only
       thing between the treasury and a draw is the ceiling.
       ===================================================================== */

    static void theCeilingDial(GameFiles files) throws Exception {
        out.println("\n--- 16. the ceiling is the player's dial, up to three years of revenue ---");

        Game city = new Game(files);
        quietly(() -> {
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
            city.simulateMonths(30);
        });
        CentralBank cb = city.getCentralBank();
        close("a city opens at the default", cb.getAdvancesCeilingMonths(),
                CentralBank.DEFAULT_ADVANCES_MONTHS, 0);
        assertTrue("fixture: a year of revenue to set it on, nothing owed, nothing in arrears",
                cb.trailingRevenue() > 0 && cb.getAdvancesToTreasury() == 0 && !city.hasArrears());

        /*
         * AT THE OLD CEILING: overdrawn by exactly six months of revenue, so
         * the room for anything that is not a promise is nothing. A purchase
         * (land: refused, nothing owed) is how the room is read.
         */
        double atSix = cb.ceiling();
        close("...which is DEFAULT_ADVANCES_MONTHS of trailing revenue", atSix,
                CentralBank.DEFAULT_ADVANCES_MONTHS * cb.trailingRevenue(), 1e-9);
        city.setCashForTest(-atSix);
        close("fixture: overdrawn by the whole ceiling, the treasury has no room",
                city.discretionaryRoom(), 0, 1e-6);
        close("...so a purchase is refused", city.treasuryPays(TreasuryLine.LAND, 500 * PriceLevel.FACTOR), 0, 0);

        cb.setAdvancesCeilingMonths(12);
        close("set to twelve months, the ceiling doubles", cb.ceiling(), 2 * atSix, 1e-6);
        close("...and the room is the six months it added", city.discretionaryRoom(), atSix, 1e-6);
        close("...so the same purchase is paid, overdrawing further",
                city.treasuryPays(TreasuryLine.LAND, 500 * PriceLevel.FACTOR), 500 * PriceLevel.FACTOR, 0);
        double drawBefore = cb.getAdvancesToTreasury();
        play(city);
        out.printf("   drew $%,.0fk at the top of the month against a ceiling of $%,.0fk (twelve months)%n",
                cb.getAdvancedToTreasury(), cb.ceiling());
        assertTrue("a treasury that was at the old ceiling draws past it",
                cb.getAdvancesToTreasury() - drawBefore > atSix);
        assertTrue("...and is still inside the new one", !cb.ceilingBound());
        cb.setAdvancesCeilingMonths(CentralBank.MAX_ADVANCES_CEILING * 10);
        close("the dial stops at MAX_ADVANCES_CEILING", cb.getAdvancesCeilingMonths(),
                CentralBank.MAX_ADVANCES_CEILING, 0);
        cb.setAdvancesCeilingMonths(-3);
        close("...and at nothing below", cb.getAdvancesCeilingMonths(), 0, 0);
        cb.setAdvancesCeilingMonths(12);

        final Game[] back = new Game[1];
        quietly(() -> {
            city.saveGame(9, "the ceiling at a year");
            back[0] = new Game(files);
            back[0].loadGameSave(9);
        });
        close("the setting survives a save", back[0].getCentralBank().getAdvancesCeilingMonths(), 12, 0);
        close("...and so the ceiling", back[0].getCentralBank().ceiling(), cb.ceiling(), 1e-9);

        com.google.gson.JsonObject json = com.google.gson.JsonParser.parseString(
                Files.readString(files.saveFile(9))).getAsJsonObject();
        assertTrue("fixture: the save carried the dial under its own key", json.has("advancesCeilingMonths"));
        json.remove("advancesCeilingMonths");
        Files.writeString(files.saveFile(9), json.toString());
        quietly(() -> {
            back[0] = new Game(files);
            back[0].loadGameSave(9);
        });
        close("a save from before the dial reads the default: six months, the constant it was",
                back[0].getCentralBank().getAdvancesCeilingMonths(), CentralBank.DEFAULT_ADVANCES_MONTHS, 0);

        double ceilingBefore = cb.ceiling();
        final boolean[] reformed = new boolean[1];
        quietly(() -> reformed[0] = city.reformCurrencyForTest(100));
        assertTrue("fixture: the reform happened", reformed[0]);
        close("a reform does not move the dial: months are not money", cb.getAdvancesCeilingMonths(), 12, 0);
        close("...while the ceiling, which is money, is a hundredth", cb.ceiling(), ceilingBefore / 100, 1e-6);
        assertTrue(String.format("every month the ceiling was played closed the audit, and M0"
                + " moved by exactly the money made (%d months in all)", monthsPlayed), monthsBroken == 0);
    }

    /** The amount on last month's journal line with this label, or 0. */
    static double journalAmount(Game g, String label) {
        for (TreasuryJournal.Entry e : g.getTreasuryJournal()) {
            if (e.label().equals(label)) return e.amount();
        }
        return 0;
    }

    /* =====================================================================
       17-18. THE WHOLE BOOK AND THE SPLIT FLOOR (0.7.15), on bare debt
       markets whose holdings are set to the exact share - the paper's own
       holder field, moved as the open-market operation moves it.
       ===================================================================== */

    static void theWholeBook() {
        out.println("\n--- 17. the dial takes the whole of the paper, and the compression is whole from half ---");
        CentralBank bare = new CentralBank();
        bare.setTargetShare(1.0);
        close("the dial takes MAX_QE_SHARE", bare.getTargetShare(), CentralBank.MAX_QE_SHARE, 0);
        close("...which is all of the term paper, Jerus's 100%", CentralBank.MAX_QE_SHARE, 1.0, 0);
        bare.setTargetShare(1.5);
        close("...and no more", bare.getTargetShare(), CentralBank.MAX_QE_SHARE, 0);
        bare.restoreTargetShare(1.0);
        close("...as the load path restores it, unclamped at a half", bare.getTargetShare(), 1.0, 0);

        DebtManager market = new DebtManager();
        Debt bond = market.addLongTermBond(1_000, 240, 1, .05);
        double full = DebtManager.termPremium(240) * CentralBank.QE_COMPRESSION;
        close("fixture: twenty-year paper carries the table's twenty-year premium",
                DebtManager.termPremium(240), DebtManager.TERM_PREMIUM_20Y, 0);
        bond.moveToCentralBank(250);
        close("at a quarter held, half the premium, as it always was",
                market.compression(240), full * .25 / CentralBank.FULL_COMPRESSION_SHARE, 0);
        for (double held : new double[] { .5, .75, 1.0 }) {
            bond.moveToCentralBank(1_000 * held - bond.centralBankPrincipal());
            close(String.format("at %.0f%% held, the whole premium: 0.7.14's full compression", held * 100),
                    market.compression(240), full, 0);
        }
        close("...so the long end over the note is flat at the whole book",
                market.curveRate(240) - market.curveRate(6), 0, 1e-15);
    }

    static void theSplitFloor() {
        out.println("\n--- 18. the floor is split by who holds the paper ---");
        double policy = .05;
        // A bank at the window: its money costs the policy rate and the window's penalty.
        double costOfFunds = policy + CentralBank.WINDOW_PENALTY;
        double bankFloor = Math.max(policy, costOfFunds + Bank.MIN_MARGIN);   // the floor until 0.7.15
        DebtManager market = new DebtManager();
        market.setPolicyRate(policy);
        market.setGDP(9_068);
        market.setTaxRevenue(1_916);
        market.setCashPosition(0);
        market.setCostOfFunds(costOfFunds);
        Debt term = market.addLongTermBond(750, 240, 1, .05);
        Debt note = market.addShortTermTBill(250, 6, 1);
        market.updateInterest();
        assertTrue("fixture: the bank at the window - its cost of funds over the policy rate",
                market.getCostOfFunds() > market.getPolicyRate());
        close("the central bank holding nothing, the floor is 0.7.14's, to the bit",
                market.floorRate(), bankFloor, 0);
        close("...and so is the bank's own floor beside it", market.bankFloorRate(), bankFloor, 0);
        double shortEndBefore = market.curveRate(6) - market.gdpSpread() - market.revenueSpread();

        term.moveToCentralBank(750);
        close("fixture: it holds all the term paper", market.centralBankShareOfTerm(), 1, 0);
        close("...which is three quarters of the city's paper, the note the bank's",
                market.centralBankShareOfPaper(), .75, 0);
        close("the floor is the policy rate on its share and the bank's on the rest",
                market.floorRate(), policy + .25 * (bankFloor - policy), 1e-15);
        close("...and the bank's own floor has not moved", market.bankFloorRate(), bankFloor, 0);
        close("the short end moves with it: the note sits on the split floor",
                market.curveRate(6) - market.gdpSpread() - market.revenueSpread(), market.floorRate(), 1e-15);
        assertTrue("...lower than it was with the bank holding everything",
                market.floorRate() < shortEndBefore);
        close("what another dial would be quoted splits the same way",
                market.rateAtPolicy(.06) - market.gdpSpread() - market.revenueSpread(),
                .06 + .25 * (Math.max(.06, costOfFunds + Bank.MIN_MARGIN) - .06), 1e-15);

        boolean proportional = true;
        for (double held : new double[] { .25, .5, .75 }) {
            term.moveToCentralBank(1_000 * held - term.centralBankPrincipal());
            double s = market.centralBankShareOfPaper();
            proportional &= s == held
                    && Math.abs(market.floorRate() - (policy + (1 - s) * (bankFloor - policy))) <= 1e-15;
        }
        assertTrue("in between, proportional: a quarter, a half and three quarters held", proportional);

        // All of the paper: no note outstanding, and the central bank holding every term piece.
        DebtManager whole = new DebtManager();
        whole.setPolicyRate(policy);
        whole.setGDP(9_068);
        whole.setTaxRevenue(1_916);
        whole.setCashPosition(0);
        whole.setCostOfFunds(costOfFunds);
        Debt only = whole.addLongTermBond(1_000, 240, 1, .05);
        only.moveToCentralBank(1_000);
        close("the central bank holding all of it, the floor is the policy rate",
                whole.floorRate(), policy, 0);
        close("...whatever the bank's money costs it", whole.bankFloorRate(), bankFloor, 0);
        whole.setCostOfFunds(costOfFunds + .10);
        close("...even ten points dearer", whole.floorRate(), policy, 0);
    }

    /* =====================================================================
       19. THE CENTRAL BANK ROLLS ITS OWN, AT ISSUE (0.7.15, round 2) - a
       city with a two-year serial the households, the bank and the central
       bank each hold part of, saved three months before its first slice and
       played to it once for every case, each from that save.
       ===================================================================== */

    /** The scratch slot this section's saves go to - the assistant's slot, in a scratch folder. */
    static final int ROLL_SLOT = 10;

    /** The face of section 20's serial against last year's unused surplus: a tenth of it, small against the surplus the town ran. */
    static final double SERIAL_OF_SURPLUS = .10;

    /** The serial the fixture sold: the one piece of the city's paper that is a serial and started before the month the fixture saved in. */
    static Debt fixtureSerial(Game g, int soldIn) {
        for (Debt d : g.getDebtManager().getDebt()) {
            if (d instanceof MediumTermBond && !d.isForeign() && d.getMonthStarted() == soldIn) return d;
        }
        return null;
    }

    /** The city's own paper sold at the last press or between it and the one before - started the month before this one. */
    static java.util.List<Debt> soldAtTheLastPress(Game g) {
        java.util.List<Debt> sold = new java.util.ArrayList<>();
        for (Debt d : g.getDebtManager().getDebt()) {
            if (!d.isForeign() && d.getMonthStarted() == g.getMonth() - 1) sold.add(d);
        }
        return sold;
    }

    /** What the central bank paid a unit of face for a piece at its issue: what the treasury was paid for it over its face, which the add-on does not move. */
    static double issuePricePerFace(Debt d) {
        return 1 - d.getIssueDiscount() / d.getOustandingPrincipal();
    }

    /** The fixture as saved, loaded fresh, and played to the gap before its first slice. */
    static Game toTheSlice(GameFiles files, int soldIn) {
        Game g = new Game(files);
        quietly(() -> g.loadGameSave(ROLL_SLOT));
        Debt serial = fixtureSerial(g, soldIn);
        while (!(serial.principalDueNextMonth() > 0)) play(g);
        return g;
    }

    /** What a month's dead leave of the city's paper, as a share of what the households hold of it: an estate the fixture hands to the treasury's custody. */
    static final double ESTATE_OF_PAPER = .001;

    /**
     * FC2, 2026-11-23: an estate of the city's own paper that no household inherits, handed to the treasury's custody between two presses,
     * as HouseholdBalance's census does when a death leaves no working heir (passOn(); CapitalGainsCheck's custody fixtures make it by
     * emptying every working cell). Section 19's town is the queued one (standTheTown's note), thin enough that with FC2's trade switched
     * off in a probe, its 32 working cells held 3.2 households between them, a tenth of one each and under EMPTY_CELL, so the
     * estates of months 63 to 69 reached the custody and 3.8e-5 of the serial's face was consolidated a month; on FC2's path the town
     * held 15.7 households in 48 working cells, some at or over half a household, so each estate had an heir and the custody
     * received nothing in those months (nothing consolidated, no cash, no dollars), while the households held $139k of the serial.
     * Whether a death has an heir is a matter of how many households the cells hold, which no fixture of this section is about, so
     * the fixture causes it: the households give up ESTATE_OF_PAPER of their paper, cell by cell as a death does, and the custody
     * receives that face, reserved against the serial and consolidated after the holdings step. The households' cells and the
     * paper's household face stay equal, since both lose it.
     */
    static void anEstateWithNoHeir(Game g) {
        HouseholdBalance households = g.getHouseholdBalance();
        double held = households.totalPaper();
        for (Household c : households.cells()) c.paper *= 1 - ESTATE_OF_PAPER;
        double estate = held - households.totalPaper();
        double[] none = new double[Equity.COMPANIES.length];
        g.getEstateCustody().receive(0, none, none.clone(), new java.util.LinkedHashMap<>(), 0, 0, 0, estate);
    }

    static void theRolloverAtIssue() throws Exception {
        out.println("\n--- 19. what the central bank holds of a maturing piece it takes again at issue, par for par ---");
        GameFiles files = GameFiles.scratch("centralbankcheck-rollover");
        Game city = new Game(files);
        quietly(() -> {
            city.run();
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
        city.setRolloverMode(Rollover.Mode.SAME_STRUCTURE);
        final int soldIn = city.getMonth();
        // A five-year amortizing bond, the shortest the lineup sells (CD2; the two-year serial was off it), and
        // three times what the households can pay: they bid by their rule at the auction's yield and are held
        // by their purse, not by half the issue (D32), so a smaller issue left the bank nothing to hold.
        double purse = city.getHouseholdBalance().spareForPaper();
        quietly(() -> city.handleMediumBondLogic(Math.max(20_000, purse * 3), 5, 100 * PriceLevel.FACTOR));
        Debt serial = fixtureSerial(city, soldIn);
        assertTrue("fixture: the treasury sold a five-year serial", serial != null);
        play(city);                                        // the settle: the households take their share
        /*
         * THE DIAL LEAVES THE BANK A PART WHATEVER THE HOUSEHOLDS TAKE (0.7.102). It was .5: the households take
         * at most HouseholdBalance.MAX_HOUSEHOLD_PAPER_SHARE of an issue at its settle, half, so a central bank
         * buying half of what was left from the market left the bank nothing whenever they took their whole half -
         * which they did once 0.7.102's books moved the city (they took $5,176k of the $20,000k before, $10,000k
         * after), and the fixture stopped causing the three holders it is about. Four fifths of the rest: .4.
         */
        double dial = (1 - HouseholdBalance.MAX_HOUSEHOLD_PAPER_SHARE) * .8;
        city.getCentralBank().setTargetShare(dial);
        // FC2, 2026-11-23: handed over before the last press only, as the fixture below reads that month's consolidation (earlier ones
        // would shrink the term book the bank bought its dial's share of, and the share it holds would no longer be the dial's of it).
        while (serial.getRemainingMonths() > 53) play(city);
        anEstateWithNoHeir(city);
        play(city);                                        // three months before its first slice (49 months left)
        assertTrue("fixture: the households, the bank and the central bank each hold part of it",
                serial.householdPrincipal() > 0 && serial.bankPrincipal() > 0 && serial.centralBankPrincipal() > 0);
        // HT1: own paper inherited without an heir is consolidated after the holdings step.
        // This town has just this serial: its actual retired face reconciles the closing
        // term book to the book on which the bank bought its dial's share, with no cash.
        double retired = city.getEstateCustody().paperConsolidated();
        assertTrue("fixture: the only term piece is the serial and actual inherited face was consolidated",
                city.getDebtManager().getDebt().size() == 1 && retired > 0);
        close("fixture: the bank bought its dial's share before actual own-paper consolidation",
                city.getCentralBank().getPaperHeld(), dial * (city.getDebtManager().termPrincipal() + retired), 1e-6);
        quietly(() -> city.saveGame(ROLL_SLOT, "three months before the slice"));
        out.printf("   m%d: the serial $%,.0fk - the households $%,.0fk, the bank $%,.0fk, the central bank $%,.0fk%n",
                city.getMonth(), serial.getOustandingPrincipal(), serial.householdPrincipal(),
                serial.bankPrincipal(), serial.centralBankPrincipal());

        /* ---- at its dial: its par added on to the rollover's issue ---- */
        Game a = toTheSlice(files, soldIn);
        Debt sa = fixtureSerial(a, soldIn);
        CentralBank cba = a.getCentralBank();
        a.setCashForTest(0);                               // no cash for S to net: the market's part is issued
        atItsHoldingsDial(a);                              // the at-dial case, after the real closing retirement
        double atDial = cba.getTargetShare();
        double slice = sa.principalDueNextMonth();
        double itsPar = slice * sa.centralBankPrincipal() / sa.getOustandingPrincipal();
        double heldBefore = cba.getPaperHeld();
        double termBeforeRoll = a.getDebtManager().termPrincipal();
        double oldFaceBeforeRoll = sa.getOustandingPrincipal();
        Rollover.Plan plan = a.rolloverPlan();
        assertTrue("fixture: a slice falls due next month and the central bank holds part of it",
                itsPar > 0 && itsPar < slice && a.centralBankOverItsDial() == 0);
        close("the plan names its par in what falls due", plan.centralBankDue(), itsPar, 1e-9);
        close("...and, at its dial, rolls all of it", plan.centralBankPar(), itsPar, 0);
        close("...so the market's issue is sized for the rest, less what is netted", plan.toRoll(),
                slice - itsPar - plan.netted(), 1e-9);
        assertTrue("fixture: ...nothing netted, and the rest is issued", plan.netted() == 0 && plan.issues().size() == 1);
        // FC2, 2026-11-23: the roll month's estate, handed over after the plan is read (the roll strikes the central bank's par before the
        // month consolidates it): see anEstateWithNoHeir for why the town's own deaths no longer cause it.
        anEstateWithNoHeir(a);
        play(a);
        java.util.List<Debt> sold = soldAtTheLastPress(a);
        assertTrue("the rollover sold one piece, a serial like the one falling due",
                sold.size() == 1 && sold.get(0) instanceof MediumTermBond);
        Debt fresh = sold.get(0);
        close("it holds exactly its maturing par of the new paper, from issue", fresh.centralBankPrincipal(), itsPar, 1e-6);
        close("...which is what its books say it rolled", cba.getParAtIssue(), itsPar, 1e-6);
        close("...paid at the issue's price on each unit of face", cba.getBoughtAtIssue(),
                itsPar * issuePricePerFace(fresh), 1e-6);
        assertTrue("...under par, as the market paid", cba.getBoughtAtIssue() < itsPar);
        close("the bank's book of the new issue excludes its par: the bank, the households, the businesses and the world hold the market's face",
                fresh.bankPrincipal() + fresh.householdPrincipal() + fresh.firmPrincipal() + fresh.worldPrincipal(),
                fresh.getOustandingPrincipal() - itsPar, 1e-6);
        assertTrue("...and the households took part of it", fresh.householdPrincipal() > 0);
        close("...for which they, the businesses, the world and the bank paid what the rollover raised, and no more",
                a.getCityPaperSettled() + a.getHouseholdsBoughtPaper() + a.getFirmsBoughtPaper() + a.getWorldBoughtPaper(),
                a.getRollover().getLastRaised(), 1e-6);
        close("...which is what the bank's own book carries", a.getBank().getCityBook(),
                a.getDebtManager().bankBook(), 1e-6);
        close("...and the households' cells hold what the paper says they do",
                a.getHouseholdBalance().totalPaper(), a.getDebtManager().householdPrincipal(), 1e-6);
        close("the treasury repaid it its maturing par, as it always has", cba.getPaperRedeemed(), itsPar, 1e-6);
        close("so it holds what it held: the replacement in, the maturing par out", cba.getPaperHeld(), heldBefore, 1e-6);
        double termNow = a.getDebtManager().termPrincipal();
        // Gross issue and actual cash principal are recorded flows. Inherited own
        // paper is consolidated BEFORE principal processing: it shrinks the old
        // serial's schedule, so the previewed slice is not the cash actually paid.
        assertTrue("fixture: the fresh roll records both its actual market sale and central-bank add-on",
                fresh.getSales() != null && fresh.getSales().size() == 2
                        && fresh.getSales().stream().anyMatch(sale -> Debt.CENTRAL_BANK_ADD_ON.equals(sale.getHow())));
        double grossIssued = fresh.getSales().stream().mapToDouble(Debt.Sale::getFace).sum();
        double retiredInRoll = a.getEstateCustody().paperConsolidated();
        double principalPaid = a.getCityPrincipalRepaidThisMonth();
        out.printf("   roll: previewed slice %.12g, actual cash principal %.12g, inherited face retired %.12g, gross new face %.12g%n",
                slice, principalPaid, retiredInRoll, grossIssued);
        assertTrue("fixture: native inherited retirement reduces the old serial's actual principal payment",
                retiredInRoll > 0 && principalPaid > 0 && principalPaid < slice);
        close("the early inherited retirement leaves the newly settled issue whole",
                fresh.getOustandingPrincipal(), grossIssued, 1e-6);
        close("the old serial releases actual cash principal and actual noncash inherited face",
                oldFaceBeforeRoll - sa.getOustandingPrincipal(), principalPaid + retiredInRoll, 1e-6);
        close("term face conserves the actual gross issue, cash principal and native inherited retirement",
                termNow, termBeforeRoll + grossIssued - principalPaid - retiredInRoll, 1e-6);
        double capitalised = grossIssued - principalPaid;
        double heldNow = cba.getPaperHeld();
        play(a);
        close("a month on it buys its dial's share of what the roll capitalised less actual consolidated face, and not its par back",
                cba.getPaperHeld() - heldNow, atDial * (capitalised - retiredInRoll), 1e-6);
        close("...which puts it at its dial of the term paper", cba.getPaperHeld(), atDial * termNow, 1e-6);

        /* ---- by hand: an issue in the gap carries its par on top ---- */
        Game h = toTheSlice(files, soldIn);
        h.setRolloverMode(Rollover.Mode.MANUAL);
        Debt sh = fixtureSerial(h, soldIn);
        atItsHoldingsDial(h);
        double handPar = sh.principalDueNextMonth() * sh.centralBankPrincipal() / sh.getOustandingPrincipal();
        close("by hand, the plan still names its par", h.rolloverPlan().centralBankPar(), handPar, 1e-9);
        quietly(() -> h.handleLongBondLogic(5_000 * PriceLevel.FACTOR, 20, 100 * PriceLevel.FACTOR));
        play(h);
        java.util.List<Debt> byHand = soldAtTheLastPress(h);
        assertTrue("fixture: by hand, the one term loan the player sold in the gap",
                byHand.size() == 1 && byHand.get(0) instanceof LongTermBond);
        close("the player's issue the month its holding falls due carries its par on top",
                byHand.get(0).centralBankPrincipal(), handPar, 1e-6);
        close("...at that issue's price on each unit of face", h.getCentralBank().getBoughtAtIssue(),
                handPar * issuePricePerFace(byHand.get(0)), 1e-6);

        /* ---- by hand, nothing sold: no issue, and it runs off ---- */
        Game m = toTheSlice(files, soldIn);
        m.setRolloverMode(Rollover.Mode.MANUAL);
        Debt sm = fixtureSerial(m, soldIn);
        double offPar = sm.principalDueNextMonth() * sm.centralBankPrincipal() / sm.getOustandingPrincipal();
        double heldM = m.getCentralBank().getPaperHeld();
        play(m);
        close("by hand with nothing sold, there is nothing to add it on to", m.getCentralBank().getParAtIssue(), 0, 0);
        close("...and its holding runs off, repaid it", m.getCentralBank().getPaperRedeemed(), offPar, 1e-6);
        close("...off its book", heldM - m.getCentralBank().getPaperHeld(), offPar, 1e-6);

        /* ---- its QT: the dial under what it holds, and it runs off ---- */
        Game q = toTheSlice(files, soldIn);
        q.getCentralBank().setTargetShare(0);
        Debt sq = fixtureSerial(q, soldIn);
        q.setCashForTest(0);
        double qtSlice = sq.principalDueNextMonth();
        double qtPar = qtSlice * sq.centralBankPrincipal() / sq.getOustandingPrincipal();
        assertTrue("fixture: its dial under what it holds, by more than its par in the slice",
                q.centralBankOverItsDial() >= qtPar && qtPar > 0);
        Rollover.Plan qtPlan = q.rolloverPlan();
        close("in its QT the plan rolls nothing of its own", qtPlan.centralBankPar(), 0, 0);
        close("...all of its par runs off", qtPlan.centralBankRunsOff(), qtPar, 1e-9);
        close("...and the market's issue is sized for all of what falls due, less what is netted",
                qtPlan.toRoll(), qtSlice - qtPlan.netted(), 1e-9);
        play(q);
        close("it takes nothing at issue", q.getCentralBank().getParAtIssue(), 0, 0);
        double qtOnNew = 0;
        for (Debt d : soldAtTheLastPress(q)) qtOnNew += d.centralBankPrincipal();
        close("...holds none of the new paper", qtOnNew, 0, 0);
        close("...and what it held of the slice is repaid it", q.getCentralBank().getPaperRedeemed(), qtPar, 1e-6);

        /* ---- at the margin: a little over its dial, that much runs off ---- */
        Game p = toTheSlice(files, soldIn);
        Debt sp = fixtureSerial(p, soldIn);
        p.setCashForTest(0);
        double pSlice = sp.principalDueNextMonth();
        double pPar = pSlice * sp.centralBankPrincipal() / sp.getOustandingPrincipal();
        double pHeld = p.getCentralBank().getPaperHeld();
        p.getCentralBank().setTargetShare((pHeld - pPar / 2) / p.getDebtManager().termPrincipal());
        double over = p.centralBankOverItsDial();
        assertTrue("fixture: over its dial by less than its par in the slice", over > 0 && over < pPar);
        Rollover.Plan pPlan = p.rolloverPlan();
        close("over its dial, it rolls its par less how far over it is", pPlan.centralBankPar(), pPar - over, 1e-6);
        close("...that much runs off", pPlan.centralBankRunsOff(), over, 1e-6);
        close("...and the market's issue is sized for the rest", pPlan.toRoll(),
                pSlice - pPlan.centralBankPar() - pPlan.netted(), 1e-9);
        play(p);
        double pOnNew = 0;
        for (Debt d : soldAtTheLastPress(p)) pOnNew += d.centralBankPrincipal();
        close("it holds that much of the new paper", pOnNew, pPar - over, 1e-6);
        close("...so what it held past its dial ran off, and the rest was rolled",
                p.getCentralBank().getPaperHeld(), pHeld - over, 1e-6);

        /* ---- all of the paper: nothing for the market, its par alone ---- */
        Game w = toTheSlice(files, soldIn);
        Debt sw = fixtureSerial(w, soldIn);
        w.getCentralBank().setTargetShare(1.0);
        w.setRolloverMode(Rollover.Mode.SAME_STRUCTURE);
        // The dial at the whole of it from here, played to the next slice, a year on.
        play(w);
        while (!(sw.principalDueNextMonth() > 0)) play(w);
        w.setCashForTest(0);
        close("fixture: it holds all of the term paper", w.getDebtManager().centralBankShareOfTerm(), 1, 1e-12);
        double allPar = sw.principalDueNextMonth();
        double wHeld = w.getCentralBank().getPaperHeld();
        Rollover.Plan wPlan = w.rolloverPlan();
        close("the plan rolls all of what falls due as its own", wPlan.centralBankPar(), allPar, 1e-9);
        // Nothing to roll is nothing to a rounding's width, the section's 1e-9 as on the lines above: on FR2's path the plan's
        // sum of what falls due less the central bank's par left 1.8e-12 of $10,000k, one step of a double there, and an exact
        // zero asserted the arithmetic's luck and not the plan.
        assertTrue("...so there is nothing for the market to be sold", wPlan.issues().isEmpty() && Math.abs(wPlan.toRoll()) < 1e-9);
        play(w);
        java.util.List<Debt> alone = soldAtTheLastPress(w);
        assertTrue("the rollover issues it one serial like the one falling due",
                alone.size() == 1 && alone.get(0) instanceof MediumTermBond
                        && alone.get(0).getDuration() == sw.getDuration());
        close("...its par exactly, all of it the central bank's", alone.get(0).centralBankPrincipal(), allPar, 1e-6);
        close("...none of it the bank's", alone.get(0).bankPrincipal(), 0, 1e-9);
        close("...paid for at its quote's price on each unit of face", w.getCentralBank().getBoughtAtIssue(),
                allPar * issuePricePerFace(alone.get(0)), 1e-6);
        assertTrue("...under par, and settled: nobody owes for it", w.getCentralBank().getBoughtAtIssue() < allPar
                && alone.get(0).getSettleDue() == 0);
        close("so it holds what it held, the whole of the term paper", w.getCentralBank().getPaperHeld(), wHeld, 1e-6);
        close("...all of it", w.getDebtManager().centralBankShareOfTerm(), 1, 1e-12);

        /* ---- a save and load after the roll: it keeps it all, and both go on the same ---- */
        final Game[] back = new Game[1];
        quietly(() -> {
            a.saveGame(ROLL_SLOT, "rolled at issue");
            back[0] = new Game(files);
            back[0].loadGameSave(ROLL_SLOT);
        });
        Game twin = back[0];
        Debt freshBack = null;
        for (Debt d : twin.getDebtManager().getDebt()) {
            if (d.getMonthStarted() == fresh.getMonthStarted() && d instanceof MediumTermBond) freshBack = d;
        }
        assertTrue("through a save: the new paper is there", freshBack != null);
        close("...the central bank's par in it", freshBack.centralBankPrincipal(), fresh.centralBankPrincipal(), 0);
        close("...the households'", freshBack.householdPrincipal(), fresh.householdPrincipal(), 0);
        close("...its discount still to accrete", freshBack.getDiscountLeft(), fresh.getDiscountLeft(), 0);
        close("...the central bank's book", twin.getCentralBank().getPaperHeld(), cba.getPaperHeld(), 0);
        close("...what it has rolled at issue since founding", twin.getCentralBank().getParAtIssueLifetime(),
                cba.getParAtIssueLifetime(), 0);
        close("...and paid for it", twin.getCentralBank().getBoughtAtIssueLifetime(), cba.getBoughtAtIssueLifetime(), 0);
        play(a);
        play(twin);
        close("a month on, both hold the same", twin.getCentralBank().getPaperHeld(), cba.getPaperHeld(), 1e-9);
        close("...and have made the same money", twin.getCentralBank().m0(), cba.m0(), 1e-6);

        assertTrue(String.format("every month of the rollover's branches closed the audit, and M0"
                + " moved by exactly the money made (%d months in all)", monthsPlayed), monthsBroken == 0);
    }

    /** Cause the rollover's at-dial premise on the actual book, as section22's held-line fixture does. No holding or cash is changed. */
    static void atItsHoldingsDial(Game g) {
        double held = g.getCentralBank().getPaperHeld(), term = g.getDebtManager().termPrincipal();
        assertTrue("fixture: a finite positive holding share can cause the at-dial rollover",
                term > 0 && held > 0 && Double.isFinite(held / term) && held / term <= CentralBank.MAX_QE_SHARE);
        g.getCentralBank().setTargetShare(held / term);
        assertTrue("fixture: the at-dial rollover has no holding above its actual target", g.centralBankOverItsDial() == 0);
    }

    /* =====================================================================
       22. THE CENTRAL BANK'S PAR ROLLED INTO A LINE THE HOUSEHOLDS HOLD PART
       OF (BK2, BK1-C) - section 19 reaches the roll into a line (the
       central bank's par alone into the benchmark line, or its add-on to a
       sale that reopened one) only with fresh pieces. Here a two-year bond
       line the households and the bank each hold part of, and a first
       two-year bond the central bank holds all of, falling due next month;
       saved at that press, and played once for each way into the line.
       ===================================================================== */

    /** The term of the fixture's bonds, in years: the shortest term bond the lineup sells, so the city's own sales build the whole fixture in two years. */
    static final int LINE_YEARS = 2;

    /** The most months the dial at all of the paper is given to take the whole of the first bond into the central bank's book (HoldersCheck 11 reaches it in a year or so). */
    static final int TAKE_ALL_MONTHS = 14;

    /** The city's own piece that is on the book now and was not before: the one a sale made. */
    static Debt pieceSince(DebtManager ledger, java.util.List<Debt> before) {
        Debt found = null;
        for (Debt d : ledger.getDebt()) if (!d.isForeign() && !before.contains(d)) found = d;
        return found;
    }

    /** A line as the section reads it at one moment: its face, each holder's own discount (Debt.Holder order), the bank's face of it, and the bank's book and unearned discount over all the paper. */
    record LineNow(double face, double[] discounts, double bankFace, double householdFace, double centralBankFace,
                   double bankBook, double bankUnearned, double discountLeft, int sales, String lastHow,
                   double householdsHeld, double deskPaid) {
        double of(Debt.Holder h) { return discounts[h.ordinal()]; }
    }

    static LineNow lineNow(Game g, Debt line) {
        Debt.Holder[] holders = Debt.Holder.values();
        double[] discounts = new double[holders.length];
        for (Debt.Holder h : holders) discounts[h.ordinal()] = line.discountOf(h);
        java.util.List<Debt.Sale> sales = line.getSales();
        return new LineNow(line.getOustandingPrincipal(), discounts, line.bankPrincipal(), line.householdPrincipal(),
                line.centralBankPrincipal(), g.getDebtManager().bankBook(), g.getDebtManager().bankUnearnedDiscount(), line.getDiscountLeft(),
                sales.size(), sales.isEmpty() ? "" : sales.get(sales.size() - 1).getHow(),
                // BPM1: what the households held of every line, and what the desk has paid them since the bank's month began
                // (Bank.startMonth(), before the probe): the price of the face they sold it, which the bank carries at its cost.
                g.getDebtManager().householdPrincipal(), g.getBank().getPaperBoughtFromHouseholds());
    }

    /** A month played, with the line read going in and read once the central bank's face has joined it: after the roll and the holdings step, before the households' settle and the month's accretion (Game.settleProbeForTest). */
    record RolledMonth(LineNow going, LineNow rolled) { }

    static RolledMonth playRolling(Game g, Debt line) {
        LineNow going = lineNow(g, line);
        final LineNow[] mid = new LineNow[1];
        g.settleProbeForTest = after -> { if (!after) mid[0] = lineNow(g, line); };
        try { play(g); } finally { g.settleProbeForTest = null; }
        return new RolledMonth(going, mid[0]);
    }

    /** How far the policy rate is put up after the line is sold, so that the line stands at the coupon of lower rates and its reopening comes in under par (HoldersCheck 12 puts it up the same four points). */
    static final double RATES_UP = .04;

    /**
     * The saved fixture, loaded fresh: the press at which the first bond's last month is paid, with the rates up and the curve struck on them,
     * and the treasury's cash at nothing so that no surplus nets the central bank's par.
     */
    static Game atTheRollPress(GameFiles files) {
        Game g = new Game(files);
        g.holdCausesOfDeathOff();
        quietly(() -> g.loadGameSave(ROLL_SLOT));
        g.setRolloverMode(Rollover.Mode.SAME_STRUCTURE);
        g.getDebtManager().setPolicyRate(g.getDebtManager().getPolicyRate() + RATES_UP);
        g.strikeTheCurve();
        g.setCashForTest(0);
        return g;
    }

    /** The first bond: the term bond of the fixture's years that falls due next month. */
    static Debt fallingDue(Game g) {
        for (Debt d : g.getDebtManager().getDebt()) {
            if (d instanceof LongTermBond && !d.isForeign() && d.getDuration() == LINE_YEARS * 12
                    && d.principalDueNextMonth() > 0) return d;
        }
        return null;
    }

    /** Whether any of the city's term paper was sold between the presses and has yet to settle: what the central bank's par is added on to. */
    static boolean soldBetweenPresses(Game g) {
        for (Debt d : g.getDebtManager().getDebt()) if (DebtManager.isTermPaper(d) && d.getSettleDue() > 0) return true;
        return false;
    }

    static void theParRolledIntoAHeldLine() throws Exception {
        out.println("\n--- 22. the central bank's par rolled into a line the households hold part of: its face and its own discount"
                + " join the line, and the bank's books do not move (BK1-C) ---");
        GameFiles files = GameFiles.scratch("centralbankcheck-parline");
        Game city = new Game(files);
        // R0b call 7: the causes of death held off, as HoldersCheck 12's reopening fixture holds them, so that no household sells its
        // part of the line back to the bank between the sale and the roll: the households' discount is read against itself.
        city.holdCausesOfDeathOff();
        quietly(() -> standTheTown(city, 60));
        city.setRolloverMode(Rollover.Mode.SAME_STRUCTURE);
        DebtManager ledger = city.getDebtManager();
        CentralBank cb = city.getCentralBank();
        assertTheCellsShop("the town", city);

        /* ---- the fixture, built from the city's own sales: the first bond, all of it the central bank's ---- */
        java.util.List<Debt> had = new java.util.ArrayList<>(ledger.getDebt());
        final double askFirst = Math.max(20_000, city.getHouseholdBalance().spareForPaper() * 3);
        quietly(() -> city.handleLongBondLogic(askFirst, LINE_YEARS, 100 * PriceLevel.FACTOR));
        Debt first = pieceSince(ledger, had);
        assertTrue("fixture: the treasury sold a two-year term bond", first != null && first.getDuration() == LINE_YEARS * 12);
        play(city);                                        // the settle: the households and the bank take it
        cb.setTargetShare(1.0);
        int taking = 0;
        while (first.centralBankPrincipal() < first.getOustandingPrincipal() * (1 - 1e-12) && taking++ < TAKE_ALL_MONTHS) play(city);
        close("fixture: the central bank took the whole of the first bond, through its dial", first.centralBankPrincipal(),
                first.getOustandingPrincipal(), 1e-9 * first.getOustandingPrincipal());
        while (first.getRemainingMonths() > 2) play(city);

        /* ---- ...then a line sold with two months left on it, which the roll will reopen: the households and the bank take it ---- */
        had = new java.util.ArrayList<>(ledger.getDebt());
        final double askLine = Math.max(20_000, city.getHouseholdBalance().spareForPaper() * 3);
        quietly(() -> city.handleLongBondLogic(askLine, LINE_YEARS, 100 * PriceLevel.FACTOR));
        Debt line = pieceSince(ledger, had);
        assertTrue("fixture: the treasury sold a new line of the same term with the first bond two months from its end",
                line != null && line != first && line.getDuration() == LINE_YEARS * 12 && ledger.benchmarkLine(LINE_YEARS) == line
                        && first.getRemainingMonths() == 2);
        // The dial at the share it holds of the book with the line in it, so that the holdings step buys none of the line off the
        // households or the bank: what the section reads is the roll's own, not the dial's.
        cb.setTargetShare(cb.getPaperHeld() / ledger.termPrincipal());
        play(city);                                        // the line settles; the first bond has one month left
        assertTrue("fixture: the households and the bank each hold part of the line",
                line.householdPrincipal() > 0 && line.bankPrincipal() > 0);
        assertTrue("fixture: the first bond is in its last month, and the line is the benchmark the roll will reopen",
                first.principalDueNextMonth() > 0 && ledger.benchmarkLine(LINE_YEARS) == line);
        quietly(() -> city.saveGame(ROLL_SLOT, "the press before the first bond is paid"));
        out.printf("   m%d: the line $%,.0fk - the households $%,.0fk, the bank $%,.0fk; the first bond $%,.0fk, the central bank's%n",
                city.getMonth(), line.getOustandingPrincipal(), line.householdPrincipal(), line.bankPrincipal(),
                first.getOustandingPrincipal());

        /* ---- its par alone: nothing is sold between the presses, the market's part of what falls due is nothing ---- */
        out.println("   -- the rollover with nothing for the market to be sold: the central bank's par alone into the line");
        Game alone = atTheRollPress(files);
        Debt aLine = alone.getDebtManager().benchmarkLine(LINE_YEARS), aFirst = fallingDue(alone);
        assertTrue("fixture: the benchmark line is a two-year line the households and the bank each hold part of",
                aLine != null && aLine.householdPrincipal() > 0 && aLine.bankPrincipal() > 0);
        assertTrue("fixture: the central bank holds the first bond, which falls due next month and is not the line",
                aFirst != null && aFirst != aLine && aFirst.centralBankPrincipal() > 0);
        Rollover.Plan alonePlan = alone.rolloverPlan();
        // FC2, 2026-11-23: the plan reads the central bank's part of a piece as principal * held / out, which is a unit in the last place
        // over the principal when it holds all of it: $20,000.152511469427k falls due and $20,000.15251146943k of it is the central bank's,
        // so the market's part is -3.6e-12 and the plan's netted part of the par +3.6e-12, with the press's cash at 0 (atTheRollPress) and
        // last year's surplus at -$172.1k, which nets nothing. The cash paying the par down is not what happened: no cash is left to net
        // it and no surplus, and the premise is caused on any path. The exact zero was only the figure main's doubles gave, so it reads
        // within the rounding the market clause below already allows (1e-9 of a $20,000k par).
        assertTrue("fixture: the plan rolls the central bank's whole par, nets none of it and leaves the market nothing",
                alonePlan.centralBankPar() > 0 && Math.abs(alonePlan.centralBankNetted()) < 1e-9 && alonePlan.issues().isEmpty()
                        && Math.abs(alonePlan.toRoll()) < 1e-9);
        assertTrue("fixture: nothing is sold between the presses", !soldBetweenPresses(alone));
        assertTrue("fixture: ...and the central bank's book is at its dial, so none of it runs off or is bought on",
                alone.centralBankOverItsDial() == 0);
        double alonePar = alonePlan.centralBankPar();
        RolledMonth aloneMonth = playRolling(alone, aLine);
        aboutTheRoll("par alone", alone, aLine, aloneMonth, alonePar, Debt.CENTRAL_BANK_AT_PAR);

        /* ---- its add-on: the treasury reopens the line between the presses while the central bank has par falling due ---- */
        out.println("   -- the treasury reopens the line by hand in the gap: the central bank's par added on to the reopened sale");
        Game added = atTheRollPress(files);
        Debt dLine = added.getDebtManager().benchmarkLine(LINE_YEARS), dFirst = fallingDue(added);
        int pieces = added.getDebtManager().getDebt().size();
        final double askMore = Math.max(20_000, added.getHouseholdBalance().spareForPaper() * 2);
        quietly(() -> added.handleLongBondLogic(askMore, LINE_YEARS, 100 * PriceLevel.FACTOR));
        added.setCashForTest(0);                           // the sale raised cash; none to net the central bank's par
        assertTrue("fixture: the sale reopened the same line - no new piece - and has yet to settle",
                dLine != null && added.getDebtManager().getDebt().size() == pieces
                        && added.getDebtManager().benchmarkLine(LINE_YEARS) == dLine && dLine.getSettleDue() > 0
                        && dLine.unsettledFace() > 0);
        assertTrue("fixture: the households and the bank each hold part of the line, and the central bank the first bond",
                dLine.householdPrincipal() > 0 && dLine.bankPrincipal() > 0 && dFirst != null && dFirst != dLine
                        && dFirst.centralBankPrincipal() > 0);
        added.getCentralBank().setTargetShare(added.getCentralBank().getPaperHeld() / added.getDebtManager().termPrincipal());
        Rollover.Plan addPlan = added.rolloverPlan();
        // FC2, 2026-11-23: within rounding, as for the plan above (3.6e-12 netted here too, with the cash set to 0 just above).
        assertTrue("fixture: the plan rolls the central bank's whole par, nets none of it, and sells the market nothing more",
                addPlan.centralBankPar() > 0 && Math.abs(addPlan.centralBankNetted()) < 1e-9 && addPlan.issues().isEmpty()
                        && Math.abs(addPlan.toRoll()) < 1e-9);
        assertTrue("fixture: term paper was sold between the presses, and the central bank is at its dial",
                soldBetweenPresses(added) && added.centralBankOverItsDial() == 0);
        double addPar = addPlan.centralBankPar();
        RolledMonth addedMonth = playRolling(added, dLine);
        aboutTheRoll("add-on", added, dLine, addedMonth, addPar, Debt.CENTRAL_BANK_ADD_ON);

        assertTrue(String.format("every month of the section closed the audit, and M0 moved by exactly the money made"
                + " (%d months in all)", monthsPlayed), monthsBroken == 0);
    }

    /** What the central bank's par did to the line in the month it joined it, read at the probe, and what the month left of the bank's books. */
    static void aboutTheRoll(String how, Game g, Debt line, RolledMonth m, double par, String saleReads) {
        LineNow going = m.going(), rolled = m.rolled();
        CentralBank cb = g.getCentralBank();
        Bank bank = g.getBank();
        assertTrue(how + ": the probe read the line between the roll and the settle", rolled != null);
        if (rolled == null) return;
        double paid = cb.getBoughtAtIssue();
        double scale = Math.max(1, par);
        close(how + ": the central bank rolled its par at issue, all of it", cb.getParAtIssue(), par, 1e-9 * scale);
        double expectedCb = Math.max(0, going.of(Debt.Holder.CENTRAL_BANK) + par - paid);
        out.printf("   %s: par $%,.4fk, paid $%,.4fk; the central bank's own discount on the line $%,.4fk to $%,.4fk;"
                        + " the households' $%,.4fk, the bank's $%,.4fk%n", how, par, paid,
                going.of(Debt.Holder.CENTRAL_BANK), rolled.of(Debt.Holder.CENTRAL_BANK),
                rolled.of(Debt.Holder.HOUSEHOLDS), rolled.of(Debt.Holder.BANK));
        assertTrue(how + ": the roll was under par, so there is a discount for it to carry", paid < par);

        /* ---- the face joined the line ---- */
        close(how + ": the line's face grew by the central bank's par", rolled.face() - going.face(), par, 1e-9 * scale);
        assertTrue(how + ": ...its last sale reads \"" + saleReads + "\"",
                rolled.sales() == going.sales() + 1 && saleReads.equals(rolled.lastHow()));
        close(how + ": ...the central bank holds that much of the line more", rolled.centralBankFace() - going.centralBankFace(),
                par, 1e-9 * scale);

        /* ---- its own discount joined, the others' did not move ---- */
        // The households' desk may sell the bank part of their face in the stretch of the month before the probe (a household on its way
        // out, or the spread gone: HouseholdBalance's paper desk), and the face carries the households' discount per face with it. That is
        // not the roll's, and it is accounted: what is asserted is that the roll moved nothing else.
        double hhFace = going.householdFace(), hhPerFace = hhFace > 0 ? going.of(Debt.Holder.HOUSEHOLDS) / hhFace : 0;
        // BPM1: the desk takes that face at its cost (Game.desksBuysHouseholdPaper(), one price a face over every line it buys that
        // month), so the bank's own discount on it is the face less what the bank paid for it, not the households' handed on: theirs
        // leaves with their face (Debt.sell()). A discount is a yield adjustment from the date of purchase (the OCC's Bank Accounting
        // Advisory Series, 1A question 16).
        double deskFace = hhFace - rolled.householdFace(), deskAll = going.householdsHeld() - rolled.householdsHeld();
        double deskPerFace = deskAll > 0 ? rolled.deskPaid() / deskAll : 0;
        double deskDiscount = deskFace - deskFace * deskPerFace;
        close(how + ": the central bank's own discount on the line rose by the par less what it paid (not under nothing)",
                rolled.of(Debt.Holder.CENTRAL_BANK), expectedCb, 1e-9 * scale);
        close(how + ": the households' own discount per face did not move across the roll (read before the settle and the month's accretion)",
                rolled.of(Debt.Holder.HOUSEHOLDS), hhPerFace * rolled.householdFace(), 1e-9 * scale);
        close(how + ": the bank's own did not move but by the face the households' desk sold it less what it paid for that face (BPM1: at its cost; "
                        + String.format("$%,.4fk", deskFace) + " of face)",
                rolled.of(Debt.Holder.BANK), going.of(Debt.Holder.BANK) + deskDiscount, 1e-9 * scale);
        close(how + ": the businesses' and the world's did not move either",
                rolled.of(Debt.Holder.FIRMS) + rolled.of(Debt.Holder.WORLD),
                going.of(Debt.Holder.FIRMS) + going.of(Debt.Holder.WORLD), 1e-9 * scale);
        // BPM1: ...and by what the desk's face carries at the bank's cost over what it carried at the households' (nothing if no desk).
        close(how + ": the line's discount left grew by the central bank's, and by the desk's face at the bank's cost over the households'",
                rolled.discountLeft() - going.discountLeft(),
                expectedCb - going.of(Debt.Holder.CENTRAL_BANK) + deskDiscount - deskFace * hhPerFace, 1e-9 * scale);

        /* ---- the bank's books did not move ---- */
        close(how + ": the bank's face of the line grew by the desk's face and nothing from the roll", rolled.bankFace(),
                going.bankFace() + deskFace, 1e-9 * scale);
        close(how + ": ...so did its book of the city's paper", rolled.bankBook(), going.bankBook() + deskFace,
                1e-9 * Math.max(1, going.bankBook()));
        close(how + ": ...and its unearned discount over all of it, by the desk's discount", rolled.bankUnearned(),
                going.bankUnearned() + deskDiscount, 1e-9 * Math.max(1, going.bankUnearned()));
        close(how + ": so the month re-struck nothing of the bank's discount", bank.getDiscountRestruck(), 0, 1e-9);
        Bank.EquityMovement moved = bank.equityMovement();
        close(how + ": the bank's equity movement leaves nothing unexplained that month", moved.residual(), 0,
                Math.max(1e-6, 1e-9 * moved.scale()));
        close(how + ": ...and its equity's two parts and the preferred add up to its equity", bank.equitySplitResidual(), 0,
                Math.max(1e-6, 1e-9 * Math.abs(bank.equity())));
        MoneyAudit.Result audit = g.getLastMoneyAudit();
        assertTrue(how + ": the money audit closed that month", Math.abs(audit.residual) <= MoneyAudit.tolerance(audit.moved()));
    }

    /* =====================================================================
       20. THE SURPLUS PAYS EVERYONE (0.7.15, round 3) - a city with a
       two-year serial small against the surplus it runs, the central bank
       at its dial, saved at the press before the first slice; each case
       from that save.
       ===================================================================== */

    static void theSurplusPaysEveryone() throws Exception {
        out.println("\n--- 20. last year's surplus pays the market's part first, then the central bank's par ---");
        GameFiles files = GameFiles.scratch("centralbankcheck-surplus");
        Game city = new Game(files);
        quietly(() -> {
            city.run();
            // THE DEFAULTS PUT BACK IN THE FIXTURE (BA1, 2026-11-05; from R0 to OP1 a 1900 city was dated on Canada's policy): this fixture's
            // premise is a surplus over the last year to pay a slice with, and the town it was written against taxes from month 1. Until OP1 a
            // 1900 town had no income tax to 1916-17 and no sales tax to 1920: its treasury ran D$135.7k under over months 61 to 72 (against the
            // slice of D$5.2k), where main's path ran D$250.6k over. Since OP1 every lever is open from the founding, and the defaults are put
            // back before a month has run (MonetaryCheck 5).
            city.getEconomyManager().getTaxPolicy().reset();
            city.getForeignAccounts().pinRate(1.0);
            /* ...AND EVERY SECTOR HELD, SO THE TREASURY KEEPS ITS SURPLUS (GW1). The fixture's premise is last year's surplus, and its question is how that
               surplus pays a slice, not what the businesses build. On GW1's path (the staffing gate counts the workers an order's posts would draw,
               Sector.GATE_DRAW_MONTHS) the businesses order their buildings earlier and borrow for them, and at month 72 the city read a slice of
               D$5.2k against last year's surplus, unused, of D$-18.8k; with every sector held (a held sector still books, trades and pays its people,
               and never asks to build) the same town reads D$81.5k, over the slice. */
            for (String key : Sectors.KEYS) city.getBusinessInvestment().holdSector(key);
            // Six depots stand beside the four ordered (PT1-M4): the works department that built 400 points a month for a
            // city nobody staffed is retired, and the founding yard's 160 points built this city's houses so slowly that it
            // had 20 people at month 72, a year of deficit (D$-523k) and no surplus to pay a slice of D$200k with.
            // Builders enough to raise the houses (addStack(t, n, true), as foundingDepot() once stood its one) bring
            // 654 people at month 72 and a surplus over the last year of D$3.7M.
            city.buildStack(template(city, "Construction Depot"), 6, true);
            city.buildStack(template(city, "Gravel Road"), 6, true);
            city.buildStack(template(city, "House"), 300, false);
            city.buildStack(template(city, "Convenience Store"), 6, false);
            city.buildStack(template(city, "Industrial Bakery"), 2, false);
            city.buildStack(template(city, "Construction Depot"), 4, false);
            city.buildStack(template(city, "Coal Power Plant"), 1, false);
            city.buildStack(template(city, "Commercial Bank"), 1, false);
            city.simulateMonths(60);
        });
        city.setRolloverMode(Rollover.Mode.SAME_STRUCTURE);
        final int soldIn = city.getMonth();
        // FS10: THE SERIAL SIZED FROM THE SURPLUS THE TOWN RAN, not a fixed 400 that the played surplus happened to cover: a slice is
        // never more than the serial, so a serial of a tenth of last year's unused surplus has its slice well under it, and the
        // fixture line below asserts it at the press.
        final double unusedAtSale = city.operatingSurplusOverLastYear() - city.getRollover().usedInYear(city.getMonth())
                - city.fundReservation();
        assertTrue("fixture: the town ran a surplus over its last year to size the serial from", unusedAtSale > 0);
        final double face = SERIAL_OF_SURPLUS * unusedAtSale, unit = 100 * PriceLevel.FACTOR;   // the sale rounds its face to the unit
        quietly(() -> city.handleMediumBondLogic(face, 2, unit));
        Debt serial = fixtureSerial(city, soldIn);
        assertTrue("fixture: the treasury sold a small two-year serial",
                serial != null && serial.getDuration() == 2 * 12 && serial.getOustandingPrincipal() > 0
                        && serial.getOustandingPrincipal() <= face + unit);
        if (serial == null) return;
        play(city);
        // The central bank's part is its dial's: set before the months to the slice, and its holdings step buys the serial up to it.
        double dial = .5;
        city.getCentralBank().setTargetShare(dial);
        // The slice falls due a year on: played to it, at most the serial's own term, and a fixture that fails when it does not come.
        for (int waited = 0; !(serial.principalDueNextMonth() > 0) && waited < serial.getDuration(); waited++) play(city);
        assertTrue("fixture: the serial's first slice falls due next month", serial.principalDueNextMonth() > 0);
        double slice = serial.principalDueNextMonth();
        double itsPar = slice * serial.centralBankPrincipal() / serial.getOustandingPrincipal();
        double market = slice - itsPar;
        double unused = city.operatingSurplusOverLastYear() - city.getRollover().usedInYear(city.getMonth())
                - city.fundReservation();
        out.printf("   m%d: the slice $%,.1fk, the central bank's par in it $%,.1fk; last year's surplus unused $%,.1fk%n",
                city.getMonth(), slice, itsPar, unused);
        assertTrue("fixture: the central bank at its dial holds part of the slice",
                itsPar > 0 && itsPar < slice && city.centralBankOverItsDial() == 0);
        assertTrue("fixture: last year's surplus, unused, is more than all of the slice", unused >= slice);
        quietly(() -> city.saveGame(ROLL_SLOT, "at the press before the slice"));

        /* ---- a surplus the size of the slice pays it all ---- */
        Game big = new Game(files);
        quietly(() -> big.loadGameSave(ROLL_SLOT));
        Debt sb = fixtureSerial(big, soldIn);
        CentralBank cbb = big.getCentralBank();
        big.setCashForTest(10 * slice);                    // the cash no bound: S is the slice
        Rollover.Plan bigPlan = big.rolloverPlan();
        close("S nets all of what falls due", bigPlan.netted(), slice, 1e-9);
        close("...the market's part first, then all of the central bank's par", bigPlan.centralBankNetted(), itsPar, 1e-9);
        close("...so it rolls nothing at issue", bigPlan.centralBankPar(), 0, 0);
        assertTrue("...and nothing is sold to the market", bigPlan.issues().isEmpty() && bigPlan.toRoll() == 0);
        double heldBig = cbb.getPaperHeld();
        play(big);
        close("no add-on is issued", cbb.getParAtIssue(), 0, 0);
        assertTrue("...nor any other paper", soldAtTheLastPress(big).isEmpty());
        close("its maturing par is paid off, repaid it at the maturity", cbb.getPaperRedeemed(), itsPar, 1e-6);
        close("...and off its book", heldBig - cbb.getPaperHeld(), itsPar, 1e-6);
        close("the one ledger carries what was netted, once", big.getRollover().getLastNetted(), slice, 1e-9);
        close("...and the serial is down by the slice", sb.getOustandingPrincipal(), serial.getOustandingPrincipal() - slice, 1e-6);

        /* ---- a smaller surplus: the market's part, then part of the central bank's ---- */
        Game small = new Game(files);
        quietly(() -> small.loadGameSave(ROLL_SLOT));
        CentralBank cbs = small.getCentralBank();
        double s = market + itsPar / 2;
        small.setCashForTest(s);                           // the cash the bound: S is the market's part and half the par
        Rollover.Plan smallPlan = small.rolloverPlan();
        close("with less, S is what the treasury can net", smallPlan.netted(), s, 1e-9);
        close("...the market's part netted first, then what is left of S off the central bank's par",
                smallPlan.centralBankNetted(), s - market, 1e-9);
        close("...and it rolls the remainder", smallPlan.centralBankPar(), itsPar - (s - market), 1e-9);
        assertTrue("...with nothing sold to the market", smallPlan.issues().isEmpty() && smallPlan.toRoll() == 0);
        double heldSmall = cbs.getPaperHeld();
        play(small);
        close("the add-on is the remainder", cbs.getParAtIssue(), itsPar - (s - market), 1e-6);
        java.util.List<Debt> alone = soldAtTheLastPress(small);
        assertTrue("...issued it alone, one serial like the one falling due",
                alone.size() == 1 && alone.get(0) instanceof MediumTermBond);
        close("...its face the remainder", alone.get(0).getOustandingPrincipal(), itsPar - (s - market), 1e-6);
        close("...all of it the central bank's but what the step then sold on to the bank",
                alone.get(0).centralBankPrincipal() + alone.get(0).bankPrincipal(), itsPar - (s - market), 1e-6);
        close("...at its quote's price on each unit of face", cbs.getBoughtAtIssue(),
                (itsPar - (s - market)) * issuePricePerFace(alone.get(0)), 1e-6);
        close("its whole maturing par is repaid it", cbs.getPaperRedeemed(), itsPar, 1e-6);
        // The market's part paid down, the paper is smaller and the remainder leaves the
        // central bank over its dial; the holdings step sells the excess to the bank, as it
        // sells any holding over the dial.
        assertTrue("with the market's part paid down, the remainder left it over its dial, and the step sold to the bank",
                cbs.getSoldPaper() > 0);
        close("...back to its dial's share of the term paper", cbs.getPaperHeld(),
                dial * small.getDebtManager().termPrincipal(), 1e-6);
        close("...its book what it held, less the part of its par the surplus paid, less what it sold",
                cbs.getPaperHeld(), heldSmall - (s - market) - (alone.get(0).bankPrincipal()), 1e-6);
        close("the one ledger carries S, once", small.getRollover().getLastNetted(), s, 1e-9);

        /* ---- a save and load after it ---- */
        final Game[] back = new Game[1];
        quietly(() -> {
            small.saveGame(ROLL_SLOT, "the surplus paid part of it");
            back[0] = new Game(files);
            back[0].loadGameSave(ROLL_SLOT);
        });
        Game twin = back[0];
        Debt aloneBack = soldAtTheLastPress(twin).isEmpty() ? null : soldAtTheLastPress(twin).get(0);
        assertTrue("through a save: the paper issued it alone is there", aloneBack != null);
        close("...its par the central bank's", aloneBack.centralBankPrincipal(), alone.get(0).centralBankPrincipal(), 0);
        close("...the central bank's book", twin.getCentralBank().getPaperHeld(), cbs.getPaperHeld(), 0);
        close("...what it has rolled at issue since founding", twin.getCentralBank().getParAtIssueLifetime(),
                cbs.getParAtIssueLifetime(), 0);
        close("...and the ledger: what the year's surplus has paid",
                twin.getRollover().usedInYear(twin.getMonth()), small.getRollover().usedInYear(small.getMonth()), 0);
        play(small);
        play(twin);
        close("a month on, both hold the same", twin.getCentralBank().getPaperHeld(), cbs.getPaperHeld(), 1e-9);
        close("...and have made the same money", twin.getCentralBank().m0(), cbs.m0(), 1e-6);

        assertTrue(String.format("every month of the surplus's branches closed the audit, and M0"
                + " moved by exactly the money made (%d months in all)", monthsPlayed), monthsBroken == 0);
    }

    /* =====================================================================
       21. HOW STRICT (0.7.52) - the dial beside the target (DebtManager,
       HOW STRICT): Standard is the old rule to the bit, each step's shape
       is its constants', and in a probe city the ends hold prices lower and
       higher than Standard without a spiral.
       ===================================================================== */

    /** The rule as it was until 0.7.51, written out: the neutral rate, the target's distance from the default, and TAYLOR_WEIGHT on the gap. */
    static double oldRule(double inflation, double target) {
        return DebtManager.NEUTRAL_RATE + (target - DebtManager.DEFAULT_INFLATION_TARGET)
                + DebtManager.TAYLOR_WEIGHT * (inflation - target);
    }

    /**
     * The rule at a step as it was from 0.7.52 to 0.7.80, written out: struck at the aim, on the gap past the band either
     * side of it, at the step's weight. Over the target the loose steps, and everywhere the strict ones, are still this
     * (0.7.81); under the target a loose step is Standard's.
     */
    static double rule052(double inflation, double target, DebtManager.Strictness s) {
        double aim = s.aim(target);
        double gap = inflation - aim;
        double band = s.band();
        double answered = Math.abs(gap) <= band ? 0 : gap - Math.copySign(band, gap);
        return DebtManager.NEUTRAL_RATE + (aim - DebtManager.DEFAULT_INFLATION_TARGET) + s.weight * answered;
    }

    /** Equal to the bit (a NaN as any NaN). */
    static boolean bits(double a, double b) { return Double.doubleToLongBits(a) == Double.doubleToLongBits(b); }

    /** The month the probe city leaves Standard at: a mature city, the inflation ensemble's month for its policies. */
    static final int STRICT_BRANCH = 600;

    /** How long each of its twins plays on from there: twenty years, the inflation ensemble's window after its month 600. */
    static final int STRICT_HORIZON = 240;

    /**
     * How far the world's prices fall, in the first month of the fourth game's twenty years (worldPricesFall): the
     * cause of the very loose twin's months under its target, which the probe city's own path gave it in some builds
     * and not in others (howStrict(), THE FOURTH GAME). A tenth, a fifth and two-fifths each put the twin under its
     * target for months in both of the builds the fall was tried on (the one before and the one after Freight's
     * trucks were priced as bought); a fifth is the size used, and put it under in eight and in nine of the first
     * STRICT_FALL_WINDOW months in those two builds.
     */
    static final double STRICT_WORLD_FALL = .20;

    /** The months after the fall in which the fixture needs the very loose twin under its target: the fall's own, before the currency has answered. */
    static final int STRICT_FALL_WINDOW = 24;

    /** The probe city's houses before the next twenty: seed 7's shape since FR7 (probeCity()). */
    static final int PROBE_HOUSES = 43;

    /** ...and the months it plays before them, seed 7's four. */
    static final int PROBE_MONTHS = 4;

    /**
     * The founding shapes very strict is measured against Standard in: the playtest's seeds 0 to 23, with
     * 40 + seed % 4 houses, 3 + (seed / 4) % 3 months before the next 20 + (seed / 12) % 3 houses.
     * CB2 keeps CB1's twelve shapes and adds the next twelve, without selecting cities by their inflation;
     * each is played to STRICT_BRANCH, then its very strict and Standard twins for STRICT_HORIZON months.
     */
    static final int[][] STRICT_SHAPES = { {40, 3, 20}, {41, 3, 20}, {42, 3, 20}, {43, 3, 20},
            {40, 4, 20}, {41, 4, 20}, {42, 4, 20}, {43, 4, 20},
            {40, 5, 20}, {41, 5, 20}, {42, 5, 20}, {43, 5, 20},
            {40, 3, 21}, {41, 3, 21}, {42, 3, 21}, {43, 3, 21},
            {40, 4, 21}, {41, 4, 21}, {42, 4, 21}, {43, 4, 21},
            {40, 5, 21}, {41, 5, 21}, {42, 5, 21}, {43, 5, 21} };

    /**
     * The share of STRICT_SHAPES' cities in which very strict must hold prices lower than Standard: three in four,
     * retained after CB2 measured all 24 shapes at month 600 for 240 months on RT2 main (0.9.113), with all 24 holding.
     * The unchanged share now needs 18 of 24, allowing six reversals instead of three; lowering it to the proposed
     * two in three is not supported by today's zero reversals. See docs/queue/CB2-notes.md for every city's reading.
     */
    static final double STRICT_SHARE = .75;

    /** The property that plays STRICT_SHAPES' other cities for FS10's finding (SCT1: off in the suite, where they read the probe city's gap). */
    static final String STRICT_CITIES = "cbs.strictCities";

    /**
     * A fall in the world's price level by `fall` (a fraction of it), at once: the level and the newest of the
     * thirteen months it keeps (WorldEconomy.toSaveArray(), the level first, the ring oldest first, then the mean,
     * the shock's factor and the trend's three), the headline rate and the mean as they were. The harnesses' way to a world price level
     * (OilCheck.noRefinery() sets one through restore() as well); what follows is the model's own - imports
     * cheaper at once, then the currency answering the new parity. Through shockLevel() first (WN4): on the
     * US's path the next month is the path's times the factor, and a level set through restore() alone is forgotten.
     */
    static void worldPricesFall(Game g, double fall) {
        WorldEconomy world = g.getWorldEconomy();
        world.shockLevel(1 - fall);
        double[] saved = world.toSaveArray();
        saved[2 + WorldEconomy.LEVEL_RING] = saved[0];
        world.restore(saved);
    }

    /**
     * The very loose twin's months by the side of its target the rule read (0.7.81): in a month under it the rate
     * is Standard's, to the bit; in one over it, money cheaper than Standard's rule at that reading - inside the
     * band the neutral rate. One game's tally; howStrict() keeps one for the twin of the three and one for the
     * fourth game, met by a fall in the world's prices. ASH2: the rule smooths, so the rate is the one its shadow
     * closes on (advisedPolicyRate() at the reading, read before the month), and the dial, the rule's month toward
     * it, is tallied apart (ruledDial(), read before the month).
     */
    static final class LooseMonths {
        int months, ruled, under, underSoon, underAsStandard, over, overCheaper, past;

        /** One month taken: `read` is what the autopilot read at the top of it (Game.nextMonth(), THE AUTOPILOT), `aimed` the rule's rate at it and `said` the rule's month, both read before it. */
        void take(Game g, double read, double aimed, double said, double target, int month) {
            double set = g.getDebtManager().getPolicyRate(), holding = g.getDebtManager().holdingRate(read);
            months++;
            if (bits(set, said)) ruled++;
            if (read < target) {
                under++;
                if (month <= STRICT_FALL_WINDOW) underSoon++;
                if (bits(aimed, holding)) underAsStandard++;
            } else if (read > target) {
                over++;
                if (aimed < holding) overCheaper++;
                if (read > target + DebtManager.Strictness.VERY_LOOSE.band()) past++;
            }
        }
    }

    static void howStrict() throws Exception {
        out.println("\n--- 21. how strict: Standard is the old rule to the bit, loose minds low inflation as Standard does, and neither end spirals ---");
        DebtManager.Strictness standard = DebtManager.Strictness.STANDARD;
        DebtManager.Strictness strictest = DebtManager.Strictness.VERY_STRICT;
        DebtManager.Strictness loosest = DebtManager.Strictness.VERY_LOOSE;

        /* ---- Standard is the 0.7.51 line, to the bit ---- */
        int points = 0, differ = 0;
        double[] odd = { Double.NaN, 0.0, -0.0, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY, Double.MIN_VALUE, -Double.MIN_VALUE };
        for (int t = 0; t <= Math.round(DebtManager.MAX_INFLATION_TARGET / .005); t++) {
            double target = t * .005;
            for (int k = -400; k <= 2000; k++) {
                double inflation = k * .0005;
                points++;
                if (!bits(DebtManager.ruleRate(inflation, target, standard), oldRule(inflation, target))) differ++;
            }
            for (double inflation : odd) {
                points++;
                if (!bits(DebtManager.ruleRate(inflation, target, standard), oldRule(inflation, target))) differ++;
            }
            points++;
            if (!bits(DebtManager.ruleRate(target, target, standard), oldRule(target, target))) differ++;
        }
        java.util.Random draw = new java.util.Random(52);
        for (int i = 0; i < 100_000; i++) {
            double target = draw.nextDouble() * DebtManager.MAX_INFLATION_TARGET, inflation = draw.nextDouble() * 3 - 1;
            points++;
            if (!bits(DebtManager.ruleRate(inflation, target, standard), oldRule(inflation, target))) differ++;
        }
        assertTrue(String.format("at Standard the rule is the 0.7.51 line to the bit (%,d points, %d differ)", points, differ),
                differ == 0);
        DebtManager fresh = new DebtManager();
        boolean asItWas = fresh.getStrictness() == standard;
        for (double target : new double[] { DebtManager.MIN_INFLATION_TARGET, DebtManager.DEFAULT_INFLATION_TARGET, .05,
                DebtManager.MAX_INFLATION_TARGET }) {
            fresh.setInflationTarget(target);
            asItWas &= bits(fresh.neutralRate(), oldRule(target, target));
            for (int k = -400; k <= 2000; k++) {
                double inflation = k * .0005, old = oldRule(inflation, target);
                double clamped = Math.max(DebtManager.MIN_POLICY_RATE, Math.min(DebtManager.MAX_POLICY_RATE, old));
                asItWas &= bits(fresh.ruleRate(inflation), old) && bits(fresh.advisedPolicyRate(inflation), clamped)
                        && bits(fresh.holdingRate(inflation), clamped);
            }
        }
        assertTrue("...and a new city's is Standard: its rule, advice, neutral rate and holdingRate() are the old", asItWas);

        /* ---- each step's shape, from its constants ---- */
        double target = DebtManager.DEFAULT_INFLATION_TARGET;
        double neutral = DebtManager.NEUTRAL_RATE + (target - DebtManager.DEFAULT_INFLATION_TARGET);
        close("very strict aims STRICTEST_AIM under the target", strictest.aim(target), target - DebtManager.STRICTEST_AIM, 0);
        close("...never under MIN_INFLATION_TARGET: at half that target it aims at the bottom",
                strictest.aim(DebtManager.STRICTEST_AIM / 2), DebtManager.MIN_INFLATION_TARGET, 0);
        boolean onAim = true, inBand = true, past = true, principle = true, rises = true;
        for (DebtManager.Strictness s : DebtManager.Strictness.values()) {
            principle &= s.weight > 1;
            double aim = s.aim(target), band = s.band();
            if (s.slack < 0) {
                onAim &= Math.abs(DebtManager.ruleRate(aim, target, s)
                        - (DebtManager.NEUTRAL_RATE + (aim - DebtManager.DEFAULT_INFLATION_TARGET))) <= 1e-15;
            }
            if (band > 0) {
                for (double inside : new double[] { 0, band / 2, band }) {
                    inBand &= DebtManager.ruleRate(target + inside, target, s) == neutral;
                }
                past &= Math.abs(DebtManager.ruleRate(target + band + .01, target, s) - neutral - s.weight * .01) <= 1e-15;
            }
            if (s.ordinal() > 0) {
                DebtManager.Strictness looser = DebtManager.Strictness.values()[s.ordinal() - 1];
                rises &= DebtManager.ruleRate(target + .03, target, s) > DebtManager.ruleRate(target + .03, target, looser);
            }
        }
        assertTrue("a strict step on its aim sets the neutral real rate plus the aim", onAim);
        assertTrue("a loose step holds the neutral rate from the target to the top of its band", inBand);
        assertTrue("...and past the top answers only the excess, at its weight", past);
        /*
         * ...AND UNDER THE TARGET A LOOSE STEP IS STANDARD'S RULE (0.7.81, batch N6). Jerus: "loose yes, its just
         * doesnt mind high inflation as much, but low inflation definitely". Until 0.7.81 its band lay either side of
         * the target, and "...past it answers only the excess, at its weight, either way" was this section's label:
         * under the target it held the neutral rate where Standard eased. Now the band is over the target only, and
         * under it the loose steps cut as Standard does, to the bit (DebtManager, LOOSE MINDS LOW INFLATION).
         */
        int below = 0, belowDiffer = 0, dearer = 0, kept052 = 0, kept052Differ = 0;
        for (DebtManager.Strictness s : DebtManager.Strictness.values()) {
            for (int t = 0; t <= Math.round(DebtManager.MAX_INFLATION_TARGET / .005); t++) {
                double tg = t * .005;
                for (int k = -400; k <= 2000; k++) {
                    double inflation = k * .0005, rate = DebtManager.ruleRate(inflation, tg, s);
                    double standardRate = DebtManager.ruleRate(inflation, tg, standard);
                    if (s.band() > 0 && inflation < tg) {
                        below++;
                        if (!bits(rate, standardRate)) belowDiffer++;
                    } else {
                        kept052++;
                        if (!bits(rate, rule052(inflation, tg, s))) kept052Differ++;
                    }
                    if (s.band() > 0 && rate > standardRate) dearer++;
                }
            }
        }
        assertTrue(String.format("...and under the target a loose step is Standard's rule to the bit: it minds low inflation as"
                + " Standard does (0.7.81; %,d points, %d differ)", below, belowDiffer), below > 0 && belowDiffer == 0);
        assertTrue(String.format("...so at no inflation is a loose step's money dearer than Standard's (%d points are)", dearer), dearer == 0);
        assertTrue(String.format("over the target the loose steps, and everywhere the strict ones, are the 0.7.52 rule to the bit"
                + " (%,d points, %d differ)", kept052, kept052Differ), kept052Differ == 0);
        assertTrue("every step's weight is over one: past its band, inflation makes money dearer", principle);
        assertTrue("three points over the target, each step sets more than the one looser", rises);
        assertTrue("the words: Standard aims at the target",
                DebtManager.aimWords(target, standard).equals("aims at 2.0%"));
        assertTrue("...very strict under it, at its aim: " + DebtManager.aimWords(target, strictest),
                DebtManager.aimWords(target, strictest).equals(String.format("aims under 2.0%%, at %.1f%%",
                        (target - DebtManager.STRICTEST_AIM) * 100)));
        assertTrue("...very loose acts only past its band, or under the target (0.7.81; under the band until then): "
                        + DebtManager.aimWords(target, loosest),
                DebtManager.aimWords(target, loosest).equals(String.format("acts only past %.1f%% (or under %.1f%%)",
                        (target + DebtManager.LOOSEST_BAND) * 100, target * 100)));

        /* ---- the probe city ---- */
        GameFiles files = GameFiles.scratch("howstrict");
        Game city = probeCity(files);
        long probePeople = city.getPopulationManager().getPopulation();
        out.printf("   the probe city at m%d: %,d people, inflation %.2f%%, the dial %.2f%%, trust %.3f%n", city.getMonth(),
                probePeople, city.getPriceIndex().inflation() * 100,
                city.getDebtManager().getPolicyRate() * 100, city.getExpectations().getCredibility());
        assertTrue("fixture: the city is at its branch, on the rule, at Standard and the default target",
                city.getMonth() == STRICT_BRANCH && city.getDebtManager().isAutopilot()
                        && city.getDebtManager().getStrictness() == standard && city.getDebtManager().getInflationTarget() == target);
        quietly(() -> city.saveGame(9, "the branch"));
        DebtManager.Strictness[] ends = { strictest, standard, loosest };
        double[] inflation = new double[3], topRate = new double[3], lastYear = new double[3], trust = new double[3];
        double[] meanRate = new double[3];
        Game[] twins = new Game[3];
        boolean previewIsTheRule = true;
        // The very loose twin's months by the side of its target the rule read (0.7.81): under it Standard's rate, to the
        // bit; over it money cheaper than Standard's rule at that reading - inside the band the neutral rate.
        LooseMonths plain = new LooseMonths(), fall = new LooseMonths();
        for (int e = 0; e < ends.length; e++) {
            final int i = e;
            quietly(() -> {
                twins[i] = new Game(files);
                twins[i].holdCausesOfDeathOff();   // R0b call 7: as the probe city; the hold is not saved
                twins[i].loadGameSave(9);
                twins[i].getDebtManager().setStrictness(ends[i]);
            });
            Game g = twins[i];
            double start = g.getPriceIndex().getIndex(), yearAgo = start;
            for (int m = 1; m <= STRICT_HORIZON; m++) {
                if (m == STRICT_HORIZON - 11) yearAgo = g.getPriceIndex().getIndex();
                // What the autopilot reads at the top of the month (Game.nextMonth(), THE AUTOPILOT): the core since ASH2.
                double read = g.getPriceIndex().ruleInflation();
                double aimed = g.getDebtManager().advisedPolicyRate(read), said = g.getDebtManager().ruledDial(read, 0);
                strictMonth(g);
                if (ends[i] == loosest) plain.take(g, read, aimed, said, target, m);
                topRate[i] = Math.max(topRate[i], g.getDebtManager().getPolicyRate());
                meanRate[i] += g.getDebtManager().getPolicyRate() / STRICT_HORIZON;
                trust[i] += g.getExpectations().getCredibility() / STRICT_HORIZON;
            }
            inflation[i] = Math.pow(g.getPriceIndex().getIndex() / start, 12.0 / STRICT_HORIZON) - 1;
            lastYear[i] = g.getPriceIndex().getIndex() / yearAgo - 1;
            PolicyPreview.RuleAt preview = PolicyPreview.ruleAt(g, ends[i]);
            DebtManager rule = g.getDebtManager();
            previewIsTheRule &= preview.aims().equals(rule.aimWords()) && bits(preview.onTarget(), rule.ruleRate(target))
                    && bits(preview.advised(), rule.advisedPolicyRate(g.getPriceIndex().ruleInflation()));
            out.printf("   %-11s %s: inflation %.3f%% a year over the %d months, the last year %.2f%%, the dial at most %.2f%%"
                    + " and %.3f%% on average, trust %.3f on average; %,d people at the end%n", ends[i].words, DebtManager.aimWords(target, ends[i]),
                    inflation[i] * 100, STRICT_HORIZON, lastYear[i] * 100, topRate[i] * 100, meanRate[i] * 100, trust[i],
                    g.getPopulationManager().getPopulation());
        }
        /*
         * THE FOURTH GAME: the very loose twin met in its first month by a fall in the world's prices (0.8.5, batch FR2).
         * Which side of its target the three twins read is the city's path, and the path moves with every change to the
         * model: with FR2's trucks (the Freight sector) the very loose twin read over its target in all 240 months and
         * under it in none, so "it minds low inflation as Standard does" had no month to be read in; with the next
         * commit, Freight's trucks priced as they are bought, it read under it in 48 and over it in 192. A fixture that
         * rests on that cannot say it has seen the rule on both sides, so the fixture causes it: the same save, loaded
         * again at the very loose step, with the world's prices down STRICT_WORLD_FALL at once. Imports are cheaper from
         * that month, and the year-on-year reading is under the target from the second month for eight or nine, as low as
         * -5%; then the currency answers the new parity and the reading goes past the band, and it comes back under the
         * target in later months of the path. The three twins above are left on their own path, so what they compare - the
         * order of the ends' prices, their last years and their trust - is as it was; this game only adds its months to
         * the rule's two assertions below, which are about the rule and not about a path.
         */
        Game[] fallen = new Game[1];
        quietly(() -> {
            fallen[0] = new Game(files);
            fallen[0].holdCausesOfDeathOff();   // R0b call 7: as the probe city; the hold is not saved
            fallen[0].loadGameSave(9);
            fallen[0].getDebtManager().setStrictness(loosest);
        });
        double fallTop = 0;
        worldPricesFall(fallen[0], STRICT_WORLD_FALL);
        for (int m = 1; m <= STRICT_HORIZON; m++) {
            double read = fallen[0].getPriceIndex().ruleInflation();
            double aimed = fallen[0].getDebtManager().advisedPolicyRate(read), said = fallen[0].getDebtManager().ruledDial(read, 0);
            strictMonth(fallen[0]);
            fall.take(fallen[0], read, aimed, said, target, m);
            fallTop = Math.max(fallTop, fallen[0].getDebtManager().getPolicyRate());
        }
        out.printf("   %-11s after a %.0f%% fall in the world's prices: under its target in %d months of %d (%d of them in the first %d)"
                + " and over it in %d (past its band in %d), the dial at most %.2f%%; the twin without the fall, %d and %d (%d)%n",
                loosest.words, STRICT_WORLD_FALL * 100, fall.under, STRICT_HORIZON, fall.underSoon, STRICT_FALL_WINDOW, fall.over,
                fall.past, fallTop * 100, plain.under, plain.over, plain.past);
        assertTrue("the Policy tab's preview at the step in force is the rule's own, to the bit", previewIsTheRule);
        /* ---- very strict against Standard over twenty-four cities (CB2) ---- */
        // One city carried this claim, and that city was re-picked six times as batches moved its path (probeCity()): the
        // claim is the policy's, not the city's, so it is read over STRICT_SHAPES - the probe city's own twins for its
        // shape, the other twenty-three founded, played to the branch and twinned the same way - at the median and in a share.
        // SCT1 (2026-12-12): the twenty-three other cities feed only the finding and their own fixture (about 570 s of the gate box's
        // 740 for this harness), so they are played when the finding is asked for (STRICT_CITIES); otherwise every shape reads the probe
        // city's own gap, the finding says it was not read, and the line's fixtures below run on the same twenty-four as before.
        boolean everyCity = Boolean.getBoolean(STRICT_CITIES);
        GameFiles cityFiles = GameFiles.scratch("howstrict-cities");
        int shapes = STRICT_SHAPES.length;
        double[] gaps = new double[shapes];
        boolean eachAtBranch = true;
        int held = 0;
        for (int c = 0; c < shapes; c++) {
            int houses = STRICT_SHAPES[c][0], months = STRICT_SHAPES[c][1], laterHouses = STRICT_SHAPES[c][2];
            CityGap one;
            int atMonth;
            boolean probeShape = houses == PROBE_HOUSES && months == PROBE_MONTHS && laterHouses == 20;
            if (probeShape || !everyCity) {
                one = new CityGap(houses, months, laterHouses, probePeople, inflation[0], inflation[1]);
                atMonth = city.getMonth();
                if (!probeShape) {
                    gaps[c] = one.gap();
                    if (gaps[c] < 0) held++;
                    continue;
                }
            } else {
                Game shaped = shapedCity(cityFiles, houses, months, false, laterHouses);
                eachAtBranch &= shaped.getMonth() == STRICT_BRANCH && shaped.getDebtManager().isAutopilot()
                        && shaped.getDebtManager().getStrictness() == standard
                        && shaped.getDebtManager().getInflationTarget() == target;
                double[] pair = strictAgainstStandard(shaped, cityFiles);
                one = new CityGap(houses, months, laterHouses, shaped.getPopulationManager().getPopulation(), pair[0], pair[1]);
                atMonth = shaped.getMonth();
            }
            gaps[c] = one.gap();
            if (gaps[c] < 0) held++;
            out.printf("   %d houses, %d months, then %d houses: %,d people at m%d; very strict %.3f%% a year, Standard %.3f%%, %+.3f points%n",
                    one.houses(), one.months(), one.laterHouses(), one.people(), atMonth, one.strict() * 100, one.standard() * 100, one.gap() * 100);
        }
        LongPlaytest.cleanUp(cityFiles.getDirectory().getParent());
        if (everyCity) assertTrue("fixture: each city of the set is at its branch, on the rule, at Standard and the default target", eachAtBranch);
        else out.printf("   the other %d cities not played (the finding below is the probe city's at every shape): -D%s=true plays them%n", shapes - 1, STRICT_CITIES);
        // FS10 (CB2's median and share): whether very strict's dearer money held a city's prices lower over twenty years is the D$'s
        // answer to it, a path's - with the D$ held at the branch's rate the 24 twins' sign was 11 of 24, the median over zero (the pin takes the
        // rate's channel away) - so the 24 gaps are a finding, and the rule's half of the claim is asserted on a bare rule.
        if (everyCity) out.printf("   finding (read, not asserted): very strict held prices lower than Standard over the horizon in %d of %d cities, the median %+.3f points a year"
                + " (STRICT_SHARE wants %d)%n", held, shapes, median(gaps) * 100, strictNeed(shapes));
        else out.printf("   finding not read (-D%s=true reads it): the probe city's very strict ran %+.3f points a year from Standard%n", STRICT_CITIES, gaps[0] * 100);
        strictRuleHalf();
        assertTrue("STRICT_SHARE is over a half, so a set that holds the share holds the median too", STRICT_SHARE > .5);
        // The line itself, from both sides: the measured gaps each made very strict's cheaper, then reversed by hand one at a
        // time in the list's order (very strict dearer there by what it was cheaper - the city's two inflations swapped).
        double[] reversed = new double[shapes];
        boolean exactlyTheShare = true, someRed = false;
        boolean oneReversedHolds = false;
        int most = shapes - strictNeed(shapes);
        for (int k = 0; k <= shapes; k++) {
            for (int c = 0; c < shapes; c++) {
                double cheaper = gaps[c] == 0 ? -Double.MIN_VALUE : -Math.abs(gaps[c]);
                reversed[c] = c < k ? -cheaper : cheaper;
            }
            boolean holds = strictHolds(reversed);
            if (k == 1) oneReversedHolds = holds;
            exactlyTheShare &= holds == (shapes - k >= strictNeed(shapes));
            someRed |= !holds;
        }
        assertTrue(String.format("fixture: one city reversed by hand, very strict dearer there, leaves the line green while the share"
                + " holds (%d of %d hold, %d needed)", shapes - 1, shapes, strictNeed(shapes)), oneReversedHolds);
        assertTrue(String.format("...and enough reversed turn it red: green at every count that leaves the share (up to %d reversed),"
                + " red from %d reversed on", most, most + 1), exactlyTheShare && someRed);
        /*
         * ...AND VERY LOOSE MINDS LOW INFLATION AS STANDARD DOES, AND HIGH INFLATION LESS (0.7.81, batch N6). Until
         * 0.7.80 very loose held the neutral rate inside its band either side of the target, and this asserted it lay on
         * the side of Standard that band put it (0.7.79, star O3-1): over the target Standard's dearer money held prices
         * lower; under it - where the probe city has run since 0.7.78 (Standard 1.590% a year) - Standard eased while very
         * loose held, and very loose held them lower (1.501%). Under the target very loose now cuts as Standard does,
         * so that order is gone with the rule that made it. What the rule now says is asserted in the run itself, month
         * by month, on the very loose twin (and on the fourth game's, which causes both of its sides): the twins part
         * from the first month (the branch reads 2.45%, over the target), so which of them ends the twenty years with
         * the dearer prices is the city's path - on 0.7.81 a grocery price shock in the very loose twin's fifth year
         * (its fifth-year reading 9.96%, Standard's 0.67%), met past the band and followed by a fall
         * (runs/fixN6-notes.md) - and not the rule's.
         */
        assertTrue(String.format("fixture: the very loose twin met by a %.0f%% fall in the world's prices read inflation under its target"
                + " in %d months (%d in the first %d, the fall's own) and over it in %d (past its band in %d)", STRICT_WORLD_FALL * 100,
                fall.under, fall.underSoon, STRICT_FALL_WINDOW, fall.over, fall.past),
                fall.underSoon > 0 && fall.under > 0 && fall.over > 0);
        int under = plain.under + fall.under, over = plain.over + fall.over;
        int underAsStandard = plain.underAsStandard + fall.underAsStandard, overCheaper = plain.overCheaper + fall.overCheaper;
        assertTrue(String.format("...and in every month under its target, in it and in the twin without the fall, it set Standard's rate,"
                + " to the bit (%d of %d): it minds low inflation as Standard does", underAsStandard, under),
                underAsStandard == under);
        assertTrue(String.format("...and in every month over it, money cheaper than Standard's rule at that reading (%d of %d): it"
                + " minds high inflation less", overCheaper, over), overCheaper == over);
        assertTrue(String.format("...and in every month of both the dial was the rule's month at that reading, as ruledDial() said before it,"
                + " to the bit (%d of %d): the rule smooths toward that rate (ASH2)", plain.ruled + fall.ruled, plain.months + fall.months),
                plain.ruled + fall.ruled == plain.months + fall.months && plain.months + fall.months > 0);
        double fullMiss = Expectations.TOLERANCE + Expectations.MISS_SCALE;
        for (int i : new int[] { 0, 2 }) {
            assertTrue(ends[i].words + ": the dial never reaches its stop", topRate[i] < DebtManager.MAX_POLICY_RATE);
            // FS10: the last year is the path's, read here and not asserted; "no spiral" is the rule's half, on a bare rule.
            out.printf("   finding (read, not asserted): %s's last year was %.2f%%, %s a full miss (%.1f points) of the %.1f%% target%n", ends[i].words,
                    lastYear[i] * 100, Math.abs(lastYear[i] - target) <= fullMiss ? "within" : "past", fullMiss * 100, target * 100);
            noSpiralHalf(ends[i]);
        }
        // FS10: the twins' trust (printed above) is the path's; the cost is caused on a bare Expectations fed one basket.
        looseCostsTrust();

        /* ---- the dial is a decision, and the save carries it ---- */
        Game strict = twins[0];
        boolean logged = false;
        for (DecisionLog.Entry d : strict.getDecisions().entries()) {
            logged |= d.label().equals("Central bank strictness to " + strictest.words);
        }
        assertTrue("setting it is a decision on the central bank's record", logged);
        final Game[] back = new Game[1];
        quietly(() -> {
            strict.saveGame(9, "very strict");
            back[0] = new Game(files);
            back[0].loadGameSave(9);
        });
        assertTrue("it survives a save", back[0].getDebtManager().getStrictness() == strictest);
        com.google.gson.JsonObject json = com.google.gson.JsonParser.parseString(
                Files.readString(files.saveFile(9))).getAsJsonObject();
        assertTrue("fixture: the save carries it by name", json.has("policyStrictness")
                && json.get("policyStrictness").getAsString().equals(strictest.name()));
        json.remove("policyStrictness");
        Files.writeString(files.saveFile(9), json.toString());
        quietly(() -> {
            back[0] = new Game(files);
            back[0].loadGameSave(9);
        });
        assertTrue("a save without it reads Standard", back[0].getLoadFailure() == null
                && back[0].getDebtManager().getStrictness() == standard);
        assertTrue("...as does a name this build does not know", DebtManager.Strictness.named("SEVERE") == standard
                && DebtManager.Strictness.named(null) == standard);
        LongPlaytest.cleanUp(files.getDirectory().getParent());
    }

    /**
     * The probe city: the playtest's founding (LongPlaytest.founding()) in
     * its seed 7's shape since FR7 - 43 houses, then four months before
     * the next 20 (seed 5's, 41 and four months, from 0.7.139; seed 8's, 40
     * and five months, from 0.7.102) - and its
     * rhythm (LongPlaytest.main's skips, schools and advice) to
     * STRICT_BRANCH, on the rule at the default target and Standard.
     *
     * A SEED WHOSE CITY IS CALM: from its month 600 the twins keep the same
     * people and only the rule differs, so what the dial does to prices is
     * not lost in a different city. Of the six seeds probed for 0.7.52 (the
     * same branch and horizon), four held this order at both ends; seed 1's
     * loose end ran 0.06 points under Standard, and seed 0's city -
     * shrinking, with over a fifth of its workers out of work - ran both
     * ends the other way. Seed 5's city was the calm one then. Since the
     * playtest's player keeps its ground ahead (0.7.58, batch J1d) the
     * cities are others: seed 5's twins end 795 people apart (6,694 to
     * 7,489) and its loose end ran under Standard, and the calmest of the
     * six is seed 2's - 10,635 to 10,636 people, 6.7% out of work - which
     * holds the order (runs/fixJ1d-notes.md). Since the player prices its
     * room to grow from that line and orders no more transit than its
     * riders fill (0.7.67, batch M3b) the cities are others again: seed
     * 2's is 29.0% out of work at month 600 and its loose end runs 0.02
     * points under Standard, as do four more of the six. The calmest of
     * the six, seed 3's (its twins 5,052 people each), holds the order but
     * keeps inflation inside the target's tolerance under every step (2.13
     * to 2.38% a year), so its very loose twin leans on nothing and trusts
     * the bank exactly as Standard's does (0.948931 both): it cannot show
     * what the lean costs. Of the sixteen shapes the inflation ensemble
     * plays, the calmest that shows every premise is seed 11's - its twins
     * 8,577 to 8,578 people, 18.5% out of work (seed 10's as calm, 20.7%
     * out of work) - and it holds every assertion: 2.987% < 3.321% <
     * 4.137%, the very loose twin's trust 0.624 against 0.933
     * (runs/fixM3b-notes.md).
     *
     * SEED 8'S SINCE 0.7.102, for seed 3's old reason. Once what borrowing
     * costs up front was expensed and the sheet read at the close (Jerus's
     * A16), seed 11's city reached month 600 at 0.50% a year and its twins
     * kept inside the target's tolerance (1.797 to 1.946% a year): its very
     * loose twin trusted the bank exactly as Standard's did (0.942153 both),
     * and "very loose costs trust" could not be shown. Of the sixteen shapes
     * probed on 0.7.102 (runs/fixP3-notes.md), eleven hold every premise;
     * the calmest of them that shows the lean plainly is seed 8's - its twins
     * 9,194 to 9,196 people - at 2.567% < 2.838% < 3.323% a year, the very
     * loose twin's trust 0.753 against 0.932 (seed 3's twins are as calm,
     * 4,783 to 4,784, but the lean costs them 0.915 against 0.949).
     *
     * ...AND STILL SEED 8'S AT 0.7.103 (each road kind's own repairs and the
     * test player's roads by need, Jerus's A11 of 2026-10-10): of the sixteen
     * shapes probed again (runs/fixP4-notes.md), eleven hold every premise,
     * seed 8's among them - its twins 4,156 to 4,157 people, 2.213% < 2.531%
     * < 2.930% a year, the very loose twin's trust 0.806 against 0.948.
     *
     * SEED 5'S SINCE 0.7.139 (batch CC1, childcare at real demand: the
     * founding village's childcare fees on fewer places move every city from
     * month 4). Seed 8's city reached month 600 at 5,782 people and its very
     * loose twin read inflation over the target in all 240 months, so "it
     * minds low inflation as Standard does" had no month to be read in. Of
     * the sixteen shapes probed (scratch-cc1/probe3, this check with the
     * shape changed, every assertion read), ten hold every premise; seeds 0
     * and 1 are the calmest (twins 7,378 to 7,383 and 7,112 to 7,115
     * people) but their very loose twin reads under the target in one month
     * of 240; seed 5's is the calmest past that - its twins 5,789 to 5,813
     * people, 2.386% < 2.710% < 3.159% a year, the very loose twin under its
     * target in 17 months and its trust 0.776 against 0.925 (seed 10's twins
     * are as calm, 2,996 to 3,012, but the lean costs them 0.943 against
     * 0.944).
     *
     * SEED 7'S SINCE FR7 (the roads as two needs, gravel's repairs rising with
     * its traffic, the railway's stations: the playtest's roads moved every
     * city from its first look at them). Seed 5's city reached month 600 at
     * 7,120 people - 4,600 before FR7 - after a hundred-odd months without a
     * look, its roads at 72.5% and 18% out of work, and with nothing built
     * in the twins it came apart on that: the twins ended 4,351 (Standard),
     * 5,680 (very strict) and 6,402 (very loose) people, Standard's dearer
     * prices the city's path and not the rule's, and "very strict holds
     * prices lower than Standard" read 1.868% against 1.662%. The premise is
     * not the city's: of the sixteen shapes probed on FR7's tree (this check
     * with the shape changed, every assertion of the section read) fifteen
     * hold it (very strict under Standard by 0.1 to 0.8 points), and seed
     * 5's is the one that does not;
     * fourteen hold every premise, seed 11's missing only a month the very
     * loose twin read under its target in. The calmest that shows the lean
     * plainly is seed 7's - its twins 3,292 to 3,301 people, 2.668% < 3.014%
     * < 3.907% a year, the very loose twin under its target in 26 months of
     * the 240, its trust 0.530 against 0.864 (seed 4's twins are as calm,
     * 7,991 to 7,992, but its very loose twin reads under its target in five
     * months).
     *
     * ONE CITY OF TWELVE FOR THE STRICT LINE SINCE CB1 (Jerus, 2026-11-01: a
     * check whose claim is about policy reads it over many cities, not the
     * path of one). Each re-pick above was a city whose path, not the rule,
     * moved a premise, and "very strict holds prices lower than Standard" was
     * one of them; EP1 measured it at 22 of 24 price levels and in 11 of 12
     * founding shapes, its sign flipping between two price levels 3e-10 apart
     * (docs/queue/EP1-notes.md, 11). So that line is read over STRICT_SHAPES,
     * this city's shape and eleven more played as this one is, at the median
     * and in STRICT_SHARE of them. On main the evening before CB1 all twelve
     * held it (very strict under Standard by 0.05 to 0.74 points a year); on
     * CB1's tree, after LD2, BD1, FC1b and DM1, ten do, the median 0.42
     * points under, and two shapes (42 houses and 3 months, 41 and 4) run the
     * other way by 0.43 and 0.53 - the draw the line now reads past, while
     * this city's own twins hold it by 0.43. This city keeps
     * what is about its own twins - the very loose twin's months by its
     * target, the fourth game, the dial's stop (and, since FS10, only prints
     * its last year and trust: the rule's halves of those are on bare rules) -
     * and a batch that moves its path may still re-pick it for those.
     */
    static Game probeCity(GameFiles files) {
        // R0b call 7: the probe city's causes of 1900 held off, before a month, as are its twins and the fourth game (loaded from its save:
        // the hold is not saved). Its premise is a calm path (see above, re-picked six times), sized on today's deaths; on 1900's causes its
        // very strict twin read -4.28% in the last year where the target is 2%, and "within a full miss of the target, no spiral" failed.
        // The other shapes of the set keep the deaths of 1900: they are the policy's claim read over many cities.
        // R0g measured the -4.28% over all twelve STRICT_SHAPES with the causes on (docs/queue/R0g-notes.md): every very strict
        // twin's last year was within a full miss (-1.47% to 4.57%; this shape's own 1.19% on R0g's tree). It was this one city's
        // path on R0b's tree, not 1900's deaths tipping the bank into a spiral; the hold stays for the calm path its premises need.
        return shapedCity(files, PROBE_HOUSES, PROBE_MONTHS, true);
    }

    /**
     * A city founded in the given shape - `houses` before the next twenty, `months` played before them - and played as
     * the probe city is (probeCity()) to STRICT_BRANCH.
     */
    static Game shapedCity(GameFiles files, int houses, int months) {
        return shapedCity(files, houses, months, false);
    }

    /** ...with the causes of 1900 held off from the first month where asked (probeCity()). */
    static Game shapedCity(GameFiles files, int houses, int months, boolean causesHeldOff) {
        return shapedCity(files, houses, months, causesHeldOff, 20);
    }

    /** ...with the second House tranche of the playtest's seed, preserving the first twelve cities at twenty. */
    static Game shapedCity(GameFiles files, int houses, int months, boolean causesHeldOff, int laterHouses) {
        Game g = new Game(files, LongPlaytest.founding());
        if (causesHeldOff) g.holdCausesOfDeathOff();
        PrintStream was = LongPlaytest.out;
        LongPlaytest.out = quiet;
        try {
            quietly(() -> {
                g.run();
                g.getDebtManager().setInflationTarget(DebtManager.DEFAULT_INFLATION_TARGET);
                g.getDebtManager().setAutopilot(true);
                g.setRolloverMode(LongPlaytest.ROLLOVER);
                g.setRescueMode(LongPlaytest.RESCUE_AUTO ? TreasuryFund.RescueMode.AUTOMATIC : TreasuryFund.RescueMode.BUTTON);
                g.setFundDial(LongPlaytest.FUND_DIAL);
                LongPlaytest.villageBuild(g, "House", houses);
                LongPlaytest.villageBuild(g, "Convenience Store", 3);
                LongPlaytest.villageBuild(g, "Mixed Farm", 2);
                LongPlaytest.run(g, months);
                LongPlaytest.villageBuild(g, "House", laterHouses);
                LongPlaytest.run(g, 4);
                LongPlaytest.villageBuild(g, "Convenience Store", 2);
                LongPlaytest.villageBuild(g, "Construction Depot", 1);
                LongPlaytest.run(g, 5);
                LongPlaytest.advise(g);
                LongPlaytest.run(g, 6);
                LongPlaytest.ensureSchools(g);
                int stop = 0;
                while (g.getMonth() < STRICT_BRANCH) {
                    stop++;
                    int skip = switch (stop % 6) { case 0 -> 100; case 1 -> 12; case 2 -> 24; case 3 -> 60; case 4 -> 6; default -> 120; };
                    playTo(g, skip);
                    if (g.getMonth() >= STRICT_BRANCH) break;
                    LongPlaytest.ensureSchools(g);
                    for (int move = 0; move < LongPlaytest.movesPerLook(); move++) {
                        if (LongPlaytest.advise(g) == null) break;
                        playTo(g, 1);
                    }
                    playTo(g, 2);
                }
            });
        } finally {
            LongPlaytest.out = was;
        }
        return g;
    }

    /** Up to `months` of the playtest's months, never past STRICT_BRANCH. */
    static void playTo(Game g, int months) {
        for (int i = 0; i < months && g.getMonth() < STRICT_BRANCH; i++) LongPlaytest.run(g, 1);
    }

    /** One of a twin's months: the playtest's month, with nothing built. */
    static void strictMonth(Game g) {
        PrintStream was = LongPlaytest.out;
        LongPlaytest.out = quiet;
        try {
            quietly(() -> LongPlaytest.run(g, 1));
        } finally {
            LongPlaytest.out = was;
        }
    }

    /** One city's very strict and Standard inflation a year over STRICT_HORIZON, and its people at the branch. */
    record CityGap(int houses, int months, int laterHouses, long people, double strict, double standard) {
        /** How far under Standard very strict ran, in a year's inflation: negative when it held prices lower. */
        double gap() { return strict - standard; }
    }

    /** The city saved at its branch, then its very strict and its Standard twin played STRICT_HORIZON months: their inflation a year, {strict, standard}. */
    static double[] strictAgainstStandard(Game city, GameFiles files) {
        quietly(() -> city.saveGame(9, "the branch"));
        DebtManager.Strictness[] ends = { DebtManager.Strictness.VERY_STRICT, DebtManager.Strictness.STANDARD };
        double[] inflation = new double[ends.length];
        for (int e = 0; e < ends.length; e++) {
            final int i = e;
            Game[] twin = new Game[1];
            quietly(() -> {
                twin[0] = new Game(files);
                twin[0].loadGameSave(9);
                twin[0].getDebtManager().setStrictness(ends[i]);
            });
            Game g = twin[0];
            double start = g.getPriceIndex().getIndex();
            for (int m = 1; m <= STRICT_HORIZON; m++) strictMonth(g);
            inflation[i] = Math.pow(g.getPriceIndex().getIndex() / start, 12.0 / STRICT_HORIZON) - 1;
        }
        return inflation;
    }

    /** How many of `cities` must hold the claim: STRICT_SHARE of them, rounded up. */
    static int strictNeed(int cities) { return (int) Math.ceil(STRICT_SHARE * cities); }

    /** The median of `xs`, of a sorted copy: the mean of the two middle values when there is an even number. */
    static double median(double[] xs) {
        double[] sorted = xs.clone();
        Arrays.sort(sorted);
        int mid = sorted.length / 2;
        return sorted.length % 2 == 1 ? sorted[mid] : (sorted[mid - 1] + sorted[mid]) / 2;
    }

    /** Whether very strict held prices lower than Standard over the set: the median gap under zero and at least strictNeed() of the gaps under it. */
    static boolean strictHolds(double[] gaps) {
        int under = 0;
        for (double gap : gaps) if (gap < 0) under++;
        return median(gaps) < 0 && under >= strictNeed(gaps.length);
    }

    /**
     * Very strict's half of "it holds prices lower than Standard" (CB2's median and share over STRICT_SHAPES, FS10): the rule's own, on
     * ruleRate() at every target, from both sides of the reading where very strict's line and Standard's cross - very strict's money dearer
     * over it, cheaper under it, the same on it. The two lines are aim + weight x (reading - aim) and target + weight' x (reading - target)
     * (the neutral rate and the target's distance from the default are in both), so the constants put the crossing at
     * STRICTEST_AIM x (STRICTEST_WEIGHT - 1) / (STRICTEST_WEIGHT - TAYLOR_WEIGHT) under the target: a city on its target or over it is
     * on the dearer side. What the dearer money does to the prices over twenty years is the D$'s answer, which a pin removes (the section's finding).
     */
    static void strictRuleHalf() {
        DebtManager.Strictness strictest = DebtManager.Strictness.VERY_STRICT, standard = DebtManager.Strictness.STANDARD;
        double[] away = { 1e-6, 1e-4, .005, .01, .03, .10 };
        int dearerPoints = 0, dearer = 0, cheaperPoints = 0, cheaper = 0, crossings = 0, same = 0;
        for (int t = 0; t <= Math.round(DebtManager.MAX_INFLATION_TARGET / .005); t++) {
            double target = t * .005;
            double cross = crossing(target);
            crossings++;
            if (Math.abs(DebtManager.ruleRate(cross, target, strictest) - DebtManager.ruleRate(cross, target, standard)) <= 1e-12) same++;
            for (double d : away) {
                dearerPoints++;
                if (DebtManager.ruleRate(cross + d, target, strictest) > DebtManager.ruleRate(cross + d, target, standard)) dearer++;
                cheaperPoints++;
                if (DebtManager.ruleRate(cross - d, target, strictest) < DebtManager.ruleRate(cross - d, target, standard)) cheaper++;
            }
        }
        double target = DebtManager.DEFAULT_INFLATION_TARGET;
        double cross = target - DebtManager.STRICTEST_AIM * (DebtManager.STRICTEST_WEIGHT - 1)
                / (DebtManager.STRICTEST_WEIGHT - DebtManager.TAYLOR_WEIGHT);
        assertTrue(String.format("fixture: at the default target the two rules cross at %.1f%%, under the target by STRICTEST_AIM x (STRICTEST_WEIGHT - 1)"
                + " / (STRICTEST_WEIGHT - TAYLOR_WEIGHT): a city on its target or over it is on very strict's dearer side", cross * 100),
                Math.abs(crossing(target) - cross) <= 1e-12 && cross < target
                        && DebtManager.ruleRate(target, target, strictest) > DebtManager.ruleRate(target, target, standard));
        assertTrue(String.format("very strict holds prices lower than Standard, the rule's half: its money is dearer than Standard's over the reading where"
                + " they cross, at every target (%d of %d points, six distances)", dearer, dearerPoints), dearer == dearerPoints);
        assertTrue(String.format("...cheaper under it (%d of %d)", cheaper, cheaperPoints), cheaper == cheaperPoints);
        assertTrue(String.format("...and the same on it (%d of %d targets, to 1e-12)", same, crossings), same == crossings);
    }

    /** The reading at which very strict's rule and Standard's set the same rate at `target`, from the constants (strictRuleHalf()). */
    static double crossing(double target) {
        DebtManager.Strictness strictest = DebtManager.Strictness.VERY_STRICT, standard = DebtManager.Strictness.STANDARD;
        double aim = strictest.aim(target);
        return (target * (1 - standard.weight) + aim * (strictest.weight - 1)) / (strictest.weight - standard.weight);
    }

    /**
     * "No spiral" at an end of the dial (FS10): the rule's half of "its last year is within a full miss of the target". At a full miss over
     * the target - past the band of the loose end - each point of inflation sets weight points of rate, over one, so the real rate rises
     * as inflation does, and the rule calls for the dial's stop only at a reading far past the full miss: just under it the rule is short
     * of the stop, just over it past. The last year itself is the path's and is read in the section.
     */
    static void noSpiralHalf(DebtManager.Strictness s) {
        double target = DebtManager.DEFAULT_INFLATION_TARGET, fullMiss = Expectations.TOLERANCE + Expectations.MISS_SCALE;
        double aim = s.aim(target), band = s.band(), over = target + fullMiss;
        double slope = (DebtManager.ruleRate(over + .01, target, s) - DebtManager.ruleRate(over, target, s)) / .01;
        double stop = aim + band + (DebtManager.MAX_POLICY_RATE - DebtManager.NEUTRAL_RATE - (aim - DebtManager.DEFAULT_INFLATION_TARGET)) / s.weight;
        boolean bothSides = DebtManager.ruleRate(stop - 1e-6, target, s) < DebtManager.MAX_POLICY_RATE
                && DebtManager.ruleRate(stop + 1e-6, target, s) > DebtManager.MAX_POLICY_RATE;
        assertTrue(String.format("fixture: %s's full miss over the target (%.1f%%) is past what it lets be, its aim and band (to %.1f%%)", s.words, over * 100,
                (aim + band) * 100), over > aim + band);
        assertTrue(String.format("...and its last year is within a full miss of the target, no spiral - the rule's half: at a full miss over it each point of"
                + " inflation sets %.2f points of rate, and the rule calls for the dial's stop only at %.0f%%, far past the full miss", slope, stop * 100),
                Math.abs(slope - s.weight) <= 1e-9 && slope > 1 && bothSides && stop > over);
    }

    /**
     * A bank at `s` over STRICT_HORIZON months of a basket rising `annual` a year (FS10): a bare PriceIndex, Expectations and DebtManager, the
     * bank setting its rule's advice each month as the autopilot does (Game.nextMonth()) and Expectations read as the city reads it. Returns
     * the credibility on average, the last month's lean, and what the basket's year read at the end.
     */
    static double[] trustOnAPath(DebtManager.Strictness s, double annual) {
        PriceIndex index = new PriceIndex();
        int m = 0;
        while (!index.isBased()) index.takeMonth(.3, .4, 100, 100, ++m);
        Expectations x = new Expectations();
        x.reset();
        DebtManager bank = new DebtManager();
        bank.setStrictness(s);
        double target = bank.getInflationTarget();
        double level = 1, monthly = Math.pow(1 + annual, 1.0 / 12), trust = 0;
        for (int k = 0; k < STRICT_HORIZON; k++) {
            if (k > 0) {
                level *= monthly;
                index.takeMonth(.3 * level, .4 * level, 100, 100, ++m);
            }
            double read = index.hasRate() ? index.inflation() : target;
            x.takeMonth(index, target, bank.advisedPolicyRate(read), bank.neutralRate(), bank.holdingRate(read));
            trust += x.getCredibility() / STRICT_HORIZON;
        }
        return new double[] { trust, x.getLean(), index.inflation() };
    }

    /**
     * "Very loose costs trust, through the lean measured against holding the target" (FS10): on a basket rising inside very loose's band and
     * over the tolerance, Standard's rate is what holding the target takes (lean all the way, no trust lost) and very loose's is the neutral rate
     * (no lean, trust lost at the miss's share); on the target neither costs any. Caused on a bare Expectations; the twins' own trust is the path's.
     */
    static void looseCostsTrust() {
        DebtManager.Strictness standard = DebtManager.Strictness.STANDARD, loosest = DebtManager.Strictness.VERY_LOOSE;
        double target = DebtManager.DEFAULT_INFLATION_TARGET;
        double annual = target + (Expectations.TOLERANCE + DebtManager.LOOSEST_BAND) / 2;
        double[] held = trustOnAPath(standard, annual), leaned = trustOnAPath(loosest, annual);
        assertTrue(String.format("fixture: a basket rising %.1f%% a year reads over the %.1f%% target by more than the tolerance and inside very loose's band"
                + " (the year reads %.3f%% at the end)", annual * 100, target * 100, leaned[2] * 100),
                annual - target > Expectations.TOLERANCE && annual - target <= loosest.band() && Math.abs(leaned[2] - annual) <= 1e-9);
        assertTrue(String.format("...Standard's rate is what holding the target takes, so it leans all the way (%.3f), very loose's is the neutral rate inside its"
                + " band, so it does not (%.3f)", held[1], leaned[1]), Math.abs(held[1] - 1) <= 1e-12 && leaned[1] == 0);
        assertTrue(String.format("very loose costs trust, through the lean measured against holding the target (trust %.3f on average against Standard's %.3f)",
                leaned[0], held[0]), leaned[0] < held[0]);
        double[] steady = trustOnAPath(standard, target), steadyLoose = trustOnAPath(loosest, target);
        assertTrue(String.format("...and on the target it costs none: the two banks trust alike to the bit (%.6f)", steady[0]),
                bits(steady[0], steadyLoose[0]));
    }
}
