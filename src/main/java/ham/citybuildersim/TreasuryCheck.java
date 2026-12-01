package ham.citybuildersim;

/**
 * Plays a city and audits what the screens say the treasury did. Not part of
 * the game.
 *
 * WHY THIS EXISTS. Jerus: "show how much was the actual month change, like in
 * the next month button it shows 3k but sometimes cause of land buybacks or
 * sales it was actually more or less." The dome (the header's TREASURY tile
 * since 0.7.21, its money block since 0.7.24) and the Government Overview
 * now both print a measured cash movement, and a measured figure that is
 * measured wrongly is worse than the estimate it replaced - it looks
 * authoritative.
 *
 * The nine things it will not let past:
 *
 *   1. THE WINDOW CLOSES. Each month's opening balance is the previous month's
 *      closing balance, with no gap. If it ever is not, a month of the player's
 *      own land and building decisions has fallen down the crack between two
 *      windows and the figure on the button is understated by exactly that.
 *
 *   2. THE CLOSING BALANCE IS THE CASH. Whatever the recorder wrote down is
 *      what getCash() says a moment later.
 *
 *   3. THE BRIDGE FOOTS. Surplus, plus paper issued, less principal repaid,
 *      plus the "everything else" row, equals the change. That is an identity
 *      by construction - which is the point: if it ever breaks, the screen is
 *      drawing four rows that do not add to the total printed under them.
 *
 *   4. IT SURVIVES A SAVE. The reconciliation is on the first screen a
 *      returning player opens, so it has to be there before a month is played.
 *
 *   5. AND ON A CITY NOBODY TOUCHED, THE RESIDUAL ROW IS ITS STUDENTS' LOANS.
 *      This one is new, and it is the assertion this harness was built to earn
 *      the right to make. The "everything else" row is real money in a played
 *      city - reserves bought, bonds retired early, capital put into the bank -
 *      but none of those happen on their own, so a hands-off run has nothing to
 *      put in it and every dollar must be described by the budget or its
 *      borrowing. One thing does since EDU2: the founding college's students
 *      are lent to, principal and no budget line, which the journal names.
 *
 *      It did not used to be. Three things were wrong, all found by asking why
 *      this row was not zero:
 *
 *        - the government's books were struck from a stash taken half a tick
 *          early, so 116 of 120 months reported the PREVIOUS month's land and
 *          buildings, largest $118.42k
 *        - the bank's profit tax reached the treasury's cash and appeared on no
 *          budget, which was the whole of what was left: 110 months adrift by
 *          exactly the bank's tax and by nothing else
 *        - a subsidy left the treasury on the spot and was on no budget either,
 *          which nothing caught because the dial is off by default. Hence the
 *          second city below, which turns it on.
 *
 *   6. AND THE ROW OPENS. Since 2026-09-18 the "everything else" row is a
 *      TreasuryJournal - capital into the bank, reserves, a buyback, the
 *      students' loans, and the two lines the budget balance omits - with a
 *      "Not accounted for" line under it. The third city below does each of
 *      those things between two presses and asserts the line it left, that
 *      what IS on the budget (land, a building) is not named twice, that the
 *      bridge still foots with the journal and the residual in it, that the
 *      residual is smaller than what the journal explained - and what it is:
 *      the first coupon, booked the month it is charged and paid the month
 *      after - and that the whole journal comes back from a save line for
 *      line. The "Raised by issuing paper" row is asserted here too, because
 *      until this batch it read $0 on every month the city borrowed.
 *
 *   7. AND WHAT FALLS DUE ROLLS AS THE SETTING SAYS (0.7.13, section 7).
 *      Rollover.netting() on the brief's own figures; then played cities,
 *      each fixture causing its condition: a city in surplus (FS13: its taxes
 *      at the most, its notes sized from the year's surplus, its ledger leaving
 *      half of the first note to net) whose surplus
 *      nets part of a note and the rest rolls into the same note, sized so
 *      its cash covers it and so of a face above that cash - the discount
 *      borrowed into the debt - with the ledger netting a surplus once, and
 *      its twins as 12-month notes and by hand; a city in deficit (the cost
 *      of five roads against the year's surplus, its months of falling due
 *      counted from the paper it issued) where
 *      everything rolls, a dollar note at home with the window abroad shut
 *      and a serial's instalment into a new serial of its term; a dollar
 *      note rolled abroad in dollars, and its twin, the same note whose
 *      service is over the share of exports the window shuts at (TW1, FS13:
 *      each twin's exports set by hand from the note's service, just under and
 *      just over the share, and its ledger holding the year's surplus, so the
 *      dollar note rolls abroad in the one and at home in the other); every press
 *      audited, and the setting, the ledger and the record through a save.
 *
 *   8. AND EARNED WALKS TO THE BUDGET (0.7.31, section 8). The Government
 *      tab draws three figures - EARNED (Game.getIncome(), the header's),
 *      the budget's SURPLUS and what the cash BANKED - and the steps between
 *      them. The second walk is the bridge above; the first is
 *      Game.getEarnedToBudget(), the budget's lines EARNED leaves out (and
 *      until 0.7.49 the fares it kept and the budget did not), with
 *      Game.getEarnedResidual() for what they leave.
 *      Every month of both played cities the walk comes to the budget and a
 *      city nobody touched leaves nothing - the subsidised one with its
 *      subsidies a step; then the one thing the residual is for: a dial moved
 *      between presses moves EARNED, read at today's rates, and not the
 *      budget, so the residual is exactly the move, struck nowhere (B8), and
 *      the next press takes it away.
 *
 *   9. AND THE CITY'S PAPER IS ON ITS BOOKS AT AMORTISED COST (CD3,
 *      spec-city-debt.md section 5; section 9 below). Jerus's D10: each piece
 *      carried at what its sale raised and stepped every month by its
 *      effective interest less its payments, the budget's interest that
 *      interest, the discount amortised the bridge's not-cash row. The
 *      study's calm ten-year to its own table; a premium, a bill and an
 *      amortizing bond each closing to nothing; a reopened line as one
 *      carrying value and one blended rate; dollar paper in dollars, read in
 *      D$ at the month's D$ and not the goods' struck rate; a played city
 *      whose budget's interest is the cash coupons and the discount
 *      amortised every month with the bridge footing; a buyback that gains
 *      the carrying value less the price, through a save; and the balance at
 *      the carrying value with the fair value a note.
 *
 * @author Jerus
 */
public class TreasuryCheck {

    static int fails = 0;

    /** Everything here is in thousands, so a tenth of a cent is plenty. */
    static final double TOLERANCE = 1e-6;

    static void near(String what, int month, double actual, double expected) {
        if (Math.abs(actual - expected) <= TOLERANCE) return;
        if (fails < 12) {
            System.out.printf("  FAIL  %-28s month %3d: %,.6f, expected %,.6f%n",
                    what, month, actual, expected);
        }
        fails++;
    }

    /**
     * ...and the journal's reconciliation, which subtracts one cash balance
     * from another (0.7.54): MoneyAudit.tolerance(TOLERANCE, the treasury's
     * size) - TOLERANCE exactly below 2^27 units (1.3e8), from there 64 of a
     * double's steps at the size (MoneyAudit.ULP_STEPS, since 0.7.64; 8 at
     * 0.7.63) up to 1e10 units, ten trillion dollars, where a part in a
     * trillion of the size is still under a cent, and past that the larger
     * of the two. At ten billion people the balances are 1e13 to 1e15 units,
     * where a double's own step is 0.002 to 0.125 of one.
     */
    static void near(String what, int month, double actual, double expected, double size) {
        if (Math.abs(actual - expected) <= MoneyAudit.tolerance(TOLERANCE, size)) return;
        if (fails < 12) {
            System.out.printf("  FAIL  %-28s month %3d: %,.6f, expected %,.6f%n",
                    what, month, actual, expected);
        }
        fails++;
    }

    /** The treasury's size this month, for the journal's reconciliation: the larger of its opening and closing balances. */
    static double treasurySize(Game g) {
        return Math.max(Math.abs(g.getTreasuryOpening()), Math.abs(g.getTreasuryClosing()));
    }

    /**
     * Two figures that must agree to a part in a billion of the figures they
     * are made of (0.7.31): the walk from EARNED to the budget adds a dozen
     * figures in the millions, so an absolute tenth of a cent is too fine.
     */
    static void nearOf(String what, int month, double actual, double expected, double size) {
        if (Math.abs(actual - expected) <= 1e-9 * Math.max(1, size)) return;
        if (fails < 12) {
            System.out.printf("  FAIL  %-28s month %3d: %,.6f, expected %,.6f%n",
                    what, month, actual, expected);
        }
        fails++;
    }

    /**
     * The walk from EARNED to the budget, as the Government tab draws it:
     * {EARNED, the steps summed, what they leave, the budget's balance, the
     * size of the figures in it}.
     */
    static double[] earnedWalk(Game g) {
        double steps = 0, size = 0;
        for (TreasuryJournal.Entry e : g.getEarnedToBudget()) {
            steps += e.amount();
            size += Math.abs(e.amount());
        }
        double earned = g.getIncome();
        double balance = g.getEconomyManager().getNationalAccounts().getBalance();
        return new double[] { earned, steps, g.getEarnedResidual(), balance,
                size + Math.abs(earned) + Math.abs(balance) };
    }

    /** A fact that is either so or not, printed either way so the run reads as a list. */
    static void check(String what, boolean ok) {
        if (!ok) fails++;
        System.out.printf("  %-62s %s%n", what, ok ? "OK" : "FAIL");
    }

    /** The journal line with this label, or null when the month has none. */
    static TreasuryJournal.Entry line(java.util.List<TreasuryJournal.Entry> journal, String label) {
        for (TreasuryJournal.Entry e : journal) if (e.label().equals(label)) return e;
        return null;
    }

    /** The amount on the journal line with this label, or 0 when there is none. */
    static double amount(java.util.List<TreasuryJournal.Entry> journal, String label) {
        TreasuryJournal.Entry e = line(journal, label);
        return e == null ? 0 : e.amount();
    }

    static final String STUDENTS = "Lent to students, net of repayments";

    /** The month's principal repaid by the city's students less what they were lent: a hands-off city's one movement that is no budget line (EDU2). */
    static double studentsNet(Game g) { return g.getStudentLoansRepaid() - g.getStudentLoansLent(); }

    static BuildingsTemplate template(Game game, String name) {
        for (BuildingsTemplate t : game.getBuildingManager().getTemplates()) {
            if (t.getName().equals(name)) return t;
        }
        throw new IllegalStateException("no template named " + name);
    }

    /**
     * A hands-off city is one whose player presses nothing, and the bank's button is the one thing newGame() leaves pressed for him: it sets the
     * treasury to resolve a failed bank the month it fails (TreasuryFund.RescueMode.AUTOMATIC, 0.7.14), which puts capital into the bank - "Resolved the
     * bank for its shares" in the journal, 927k in the default city at month 93 - and the premise of 5 is that none of those happen on their own. A
     * default city's bank does fail by itself in a fair share of hands-off runs of 120 months (8 of 24 Random seeds on LD2's tree, 14 of 24 with LD1's
     * bid switched off: not the bid's doing but the sawmills', whose loans default - LD2's notes 5, queued as BF1), so the premise cannot rest on its not failing; the setting is put
     * back to the button, the bare constructor city's, and the bank that fails waits, frozen, as the player has not come. The bridge's identity is the
     * same in either (the journal's line named the whole of the 927k: "Not accounted for" was nothing).
     */
    static void nobodyPressesTheBankButton(Game g) {
        g.setRescueMode(TreasuryFund.RescueMode.BUTTON);
    }

    public static void main(String[] args) {

        Game game = new Game(GameFiles.scratch("treasury-check"));
        game.newGame();
        openTheLevers(game);
        nobodyPressesTheBankButton(game);

        System.out.println("Playing 120 months and auditing the treasury bridge.");

        double previousClosing = Double.NaN;
        double biggestRest = 0;
        int monthsWithRest = 0;
        int monthsWithSteps = 0;
        int monthsLending = 0;

        for (int i = 0; i < 120; i++) {

            game.toggleNextMonth();
            int month = game.getMonth();

            /* ------------------- 1. no gap between windows ------------------- */
            if (!Double.isNaN(previousClosing)) {
                near("window opens where it closed", month,
                        game.getTreasuryOpening(), previousClosing);
            }

            /* ------------------- 2. the closing IS the cash ------------------- */
            near("closing balance is the cash", month,
                    game.getTreasuryClosing(), game.getCash());

            /* ---------------------- 3. the bridge foots ---------------------- */
            near("the bridge foots", month,
                    game.getTreasurySurplus()
                            + game.getTreasuryRaised()
                            - game.getTreasuryRepaid()
                            + game.getTreasuryUnexplained(),
                    game.getTreasuryChange());

            /* -------- 5. and on a hands-off city there is nothing in it but the students' loans -------- */
            double rest = game.getTreasuryUnexplained() - studentsNet(game);
            near("nothing the budget cannot explain", month, rest, 0, treasurySize(game));
            near("...the students' loans named", month, amount(game.getTreasuryJournal(), STUDENTS), studentsNet(game));
            if (game.getStudentLoansLent() > 0) monthsLending++;
            if (Math.abs(rest) > .5) {
                monthsWithRest++;
                if (Math.abs(rest) > Math.abs(biggestRest)) biggestRest = rest;
            }

            /* ---- 8. and EARNED walks to the budget, nothing left for the dials ---- */
            double[] walk = earnedWalk(game);
            nearOf("EARNED, its steps and the dials come to the budget", month,
                    walk[0] + walk[1] + walk[2], walk[3], walk[4]);
            nearOf("...and on a hands-off city the dials leave nothing", month, walk[2], 0, walk[4]);
            if (Math.abs(walk[1]) > .5) monthsWithSteps++;

            previousClosing = game.getTreasuryClosing();
        }
        check("fixture: the founding college's students were lent to (EDU2), in " + monthsLending + " of the 120 months", monthsLending > 60);

        /* ===================================================================
           AND AGAIN WITH THE SUBSIDY DIAL ON.

           A subsidy is the one budget line that moves cash from inside a method
           nobody would think to look in: paySubsidyIfOwed() does `cash -= owed`
           as it decides, months before anything strikes a book. It was on no
           budget at all until this run was written, and the reason nobody
           noticed is directly above - the dial is off unless a player turns it
           on, so the hands-off city could not see it.
           =================================================================== */
        System.out.println("\nAnd again with every sector auto-subsidised.");

        Game funded = new Game(GameFiles.scratch("treasury-subsidy"));
        funded.newGame();
        nobodyPressesTheBankButton(funded);
        for (String sector : Sectors.KEYS) {
            funded.setAutoSubsidised(sector, true);
        }

        double paidOut = 0;
        double previousFunded = Double.NaN;
        int subsidyMonths = 0;
        for (int i = 0; i < 120; i++) {
            funded.toggleNextMonth();
            int month = funded.getMonth();
            paidOut += funded.getTotalSubsidyPaid();

            if (!Double.isNaN(previousFunded)) {
                near("subsidised: window opens where it closed", month,
                        funded.getTreasuryOpening(), previousFunded);
            }
            near("subsidised: the bridge foots", month,
                    funded.getTreasurySurplus()
                            + funded.getTreasuryRaised()
                            - funded.getTreasuryRepaid()
                            + funded.getTreasuryUnexplained(),
                    funded.getTreasuryChange());
            near("subsidised: nothing the budget cannot explain", month,
                    funded.getTreasuryUnexplained() - studentsNet(funded), 0, treasurySize(funded));
            double[] walk = earnedWalk(funded);
            nearOf("subsidised: EARNED, its steps and the dials come to the budget", month,
                    walk[0] + walk[1] + walk[2], walk[3], walk[4]);
            nearOf("subsidised: ...the subsidies one of the steps, and the dials leave nothing", month,
                    walk[2], 0, walk[4]);
            for (TreasuryJournal.Entry e : funded.getEarnedToBudget()) {
                if (e.label().equals("Subsidies") && e.amount() < 0) subsidyMonths++;
            }
            previousFunded = funded.getTreasuryClosing();
        }
        System.out.printf("   %d of 120 months had a subsidy among the steps from EARNED to the budget.%n",
                subsidyMonths);
        if (subsidyMonths == 0) {
            System.out.println("  FAIL  fixture: no month carried a subsidy step, so the walk was not tested with one");
            fails++;
        }
        System.out.printf("   the dial cost the city $%,.0fk over 120 months, "
                + "and every dollar of it is on a budget line.%n", paidOut);
        if (paidOut <= 0) {
            System.out.println("  FAIL  fixture: nothing was ever subsidised, "
                    + "so this proves nothing");
            fails++;
        }

        /* ===================================================================
           AND IT HAS TO SURVIVE A SAVE.

           The bridge is on the Government Overview page, which is one of the
           first things a returning player opens. Blank until you have played a
           month is blank exactly when it is wanted.
           =================================================================== */
        System.out.println("\nSaving and reloading...");

        double savedChange = game.getTreasuryChange();
        double savedClosing = game.getTreasuryClosing();
        game.saveGame(1);

        Game reloaded = new Game(game.getGameFiles());
        reloaded.loadGame(1);

        if (!reloaded.hasTreasuryMonth()) {
            System.out.println("  FAIL  no treasury month after a reload");
            fails++;
        }
        near("survives a save", game.getMonth(),
                reloaded.getTreasuryChange(), savedChange);
        near("...and its closing balance", game.getMonth(),
                reloaded.getTreasuryClosing(), savedClosing);

        /* ---- and so does the budget the bridge is measured against ----

           The surplus row is NationalAccounts.getBalance(), which is struck
           inside the tick from four accumulators that are zeroed the instant it
           is struck. A reloaded city cannot rebuild it from them - they are
           empty - so the four figures are carried in the save and handed back to
           refreshGovernmentAccounts(). Without that the returning player's first
           screen showed a month with no land, no buildings and no interest in
           it, and a bridge whose named rows did not describe its own total. */
        near("...and the budget behind it", game.getMonth(),
                reloaded.getEconomyManager().getNationalAccounts().getBalance(),
                game.getEconomyManager().getNationalAccounts().getBalance());
        near("...including what the city spent on buildings", game.getMonth(),
                reloaded.getEconomyManager().getNationalAccounts().getCapitalSpending(),
                game.getEconomyManager().getNationalAccounts().getCapitalSpending());
        near("...and what it paid in interest", game.getMonth(),
                reloaded.getEconomyManager().getNationalAccounts().getInterestExpense(),
                game.getEconomyManager().getNationalAccounts().getInterestExpense());

        /* ------------- and the first month back still has no gap ------------- */
        reloaded.toggleNextMonth();
        near("window survives a reload", reloaded.getMonth(),
                reloaded.getTreasuryOpening(), savedClosing);

        /* ===================================================================
           AND THE ROW OPENS.

           Jerus: "it just says 'everything else' - that should be expandable,
           cause a lot of times that's where a bunch of important things
           happen." A third city does, between two presses, every one of the
           things that row is for, and the month is read line by line.

           TICKED ONCE FIRST, on purpose: a new city's first window opens at
           the cash as it stands at the top of its first tick, so anything
           bought before that tick is on the first month's budget and not in
           its window - a residual of exactly the purchase, once, on every new
           city. Not this section's question; noted in the batch's hand-back.
           =================================================================== */
        System.out.println("\n--- and the row that says \"everything else\" opens into lines ---");

        Game opened = new Game(GameFiles.scratch("treasury-journal"));
        opened.newGame();
        opened.toggleNextMonth();
        opened.getLandManager().setOwnedSqFt(opened.getLandManager().getOwnedSqFt() + 50_000_000L);

        // ...between the presses: the player's month.
        LandParcel plot = opened.getLandListing().get(0);
        // In local money at the day's rate: the plot is priced in dollars (0.7.6).
        double landCharged = plot.localPrice(opened.getForeignAccounts().getRate());
        check("fixture: the land office listed a plot the city can afford",
                landCharged > 0 && landCharged < opened.getCash() && opened.buyLandParcel(plot.getId()));

        BuildingsTemplate house = template(opened, "House");
        double buildingCharged = house.getCashCost() * 10;
        check("fixture: the city paid for ten houses",
                opened.buildStack(house, 10, true) == Game.BuildResult.SUCCESS);

        // Into the city's fund (0.7.14), where capital into the bank went until
        // the gift went: a movement of the treasury's between presses that is
        // neither a budget line nor paper, and so the journal's, as the
        // reserves bought and sold below are.
        double capitalPut = opened.fundPayIn(5_000 * PriceLevel.FACTOR);
        double reservesBought = opened.buyForeignCurrency(2_000 * PriceLevel.FACTOR) + opened.buyForeignCurrency(1_000 * PriceLevel.FACTOR);
        double reservesSold = opened.sellForeignCurrency(500 * PriceLevel.FACTOR);
        check("fixture: 5,000 went into the city's fund and reserves were bought twice and sold once",
                capitalPut == 5_000 * PriceLevel.FACTOR && PriceLevelCheck.sameMoney(reservesBought, 3_000 * PriceLevel.FACTOR) && reservesSold == 500 * PriceLevel.FACTOR);

        // Two issues, so the raised row has something to carry and the
        // buyback has a bond to retire that is not the one paying the coupon.
        double raisedForReal = 0;
        double cashBeforeNote = opened.getCash();
        opened.handleTBillLogic(10_000 * PriceLevel.FACTOR, 6, 1000 * PriceLevel.FACTOR);
        raisedForReal += opened.getCash() - cashBeforeNote;
        double cashBeforeBond = opened.getCash();
        opened.handleMediumBondLogic(20_000 * PriceLevel.FACTOR, 10, 1000 * PriceLevel.FACTOR);
        raisedForReal += opened.getCash() - cashBeforeBond;
        check("fixture: the city issued a note and a serial bond", raisedForReal > 0);

        Debt note = null;
        for (Debt d : opened.getDebtManager().getDebt()) if (d instanceof ShortTermTBill) note = d;
        double boughtBack = note == null ? 0 : opened.repurchaseDebt(note);
        check("fixture: and bought the note straight back", boughtBack > 0);

        opened.toggleNextMonth();
        int m = opened.getMonth();
        java.util.List<TreasuryJournal.Entry> journal = opened.getTreasuryJournal();
        NationalAccounts books = opened.getEconomyManager().getNationalAccounts();
        for (TreasuryJournal.Entry e : journal) {
            System.out.printf("     %-40s %,14.4f%n", e.label(), e.amount());
        }
        System.out.printf("     %-40s %,14.4f%n", "Not accounted for", opened.getTreasuryResidual());

        /* ---- what is on the budget is carried by the bridge's first row, not named twice ---- */
        near("the land is on the budget's own line", m, books.getLandPurchases(), landCharged);
        check("...so the journal does not name it a second time",
                line(journal, "Bought land") == null);
        near("the houses are on the budget's own line", m, books.getCapitalSpending(), buildingCharged);
        check("...so the journal does not name them a second time",
                line(journal, "Paid for buildings") == null);

        /* ---- what is not on the budget is in the journal, by name, signed as the treasury saw it ---- */
        near("the journal carries what was paid into the city's fund", m,
                amount(journal, "Paid into the fund"), -capitalPut);
        near("...the reserves bought, two purchases folded into one line", m,
                amount(journal, "Bought reserves"), -reservesBought);
        near("...the reserves sold, on a line of their own", m,
                amount(journal, "Sold reserves"), reservesSold);
        near("...and the bond bought back, for what it cost", m,
                amount(journal, "Bought back a bond"), -boughtBack);
        near("...and of the students' loans what they were lent and repaid", m, amount(journal, STUDENTS), studentsNet(opened));

        /* ---- the raised row carries the issues, which until this batch it did not ---- */
        near("the paper raised is on the bridge's own row, not in the journal", m,
                opened.getTreasuryRaised(), raisedForReal);

        /* ---- and the bridge foots, with the journal and the residual in it ---- */
        double explained = 0;
        for (TreasuryJournal.Entry e : journal) explained += e.amount();
        near("the bridge foots through the journal", m,
                opened.getTreasurySurplus() + opened.getTreasuryNotCash()
                        + opened.getTreasuryRaised() - opened.getTreasuryRepaid()
                        + explained + opened.getTreasuryResidual(),
                opened.getTreasuryChange(), treasurySize(opened));
        check("the journal explained more than it left over",
                Math.abs(opened.getTreasuryResidual()) < Math.abs(explained));
        /*
         * AND WHAT IS LEFT OVER IS NAMED HERE TOO. The books charge the first
         * coupon in the month the bond is issued - processAllDebts() runs after
         * the cash is struck - and the cash pays it the month after, through
         * getExpenses(). So the residual on an issue month is the interest
         * line, exactly, and nothing else: the timing difference the note
         * under the bridge talks about, measured rather than assumed.
         *
         * ...THE BANK'S SHARE OF IT (0.7.3). Since 0.7.1 the households and
         * the central bank are paid their share of a coupon in the month
         * (Game, THE HOLDERS ARE PAID), so only the bank's share is a month
         * late. This fixture's households took none of the paper until
         * 0.7.3 only because the founding bank quoted them 7,567% on their
         * deposits, which no issue could beat; with the quote held to what
         * the bank charges they take a sliver at the settle, and their
         * coupon is not part of the timing.
         *
         * ...THE COUPON IN CASH (CD3). The budget's interest is the effective
         * interest since CD3, the coupon and the discount amortised; the
         * amortisation is no cash and sits on the bridge's own row
         * (getTreasuryNotCash()), so the timing is the cash coupon's.
         */
        near("...and what it left over is the first coupon's timing, to the cent: the bank's share of it", m,
                opened.getTreasuryResidual(), books.getInterestPaidInCash()
                        - opened.getCouponsToHouseholds() - opened.getCouponsToFirms()
                        - opened.getCentralBank().getPaperCoupons());

        /* ---- and a month that has no journal has no lines, so the row stays shut ---- */
        Game plain = new Game(GameFiles.scratch("treasury-plain"));
        plain.newGame();
        plain.toggleNextMonth();
        plain.toggleNextMonth();
        check("a city that did nothing has an empty journal, and the row stays a row",
                plain.getTreasuryJournal().isEmpty() && !plain.getTreasuryJournalBook().hasLines());

        /* ---- and it comes back from a save, line for line ---- */
        // A movement between the strike and the save, so the month in
        // progress has something to lose too - and a note, so the raised
        // counter has.
        double lateReserves = opened.buyForeignCurrency(700);
        double cashBeforeLateNote = opened.getCash();
        opened.handleTBillLogic(5_000 * PriceLevel.FACTOR, 6, 1000 * PriceLevel.FACTOR);
        double lateRaised = opened.getCash() - cashBeforeLateNote;
        opened.saveGame(2);
        Game backAgain = new Game(opened.getGameFiles());
        backAgain.loadGame(2);
        java.util.List<TreasuryJournal.Entry> was = journal;
        java.util.List<TreasuryJournal.Entry> now = backAgain.getTreasuryJournal();
        boolean lineForLine = was.size() == now.size();
        for (int i = 0; lineForLine && i < was.size(); i++) {
            lineForLine = was.get(i).label().equals(now.get(i).label())
                    && Math.abs(was.get(i).amount() - now.get(i).amount()) <= TOLERANCE;
        }
        check("last month's journal survives a save, line for line, in order", lineForLine && !now.isEmpty());
        near("...and so does the residual under it", m,
                backAgain.getTreasuryResidual(), opened.getTreasuryResidual());
        near("...and the paper raised on the row above", m,
                backAgain.getTreasuryRaised(), opened.getTreasuryRaised());
        near("...and the month in progress, which the next strike will count", m,
                amount(backAgain.getTreasuryJournalBook().thisMonth(), "Bought reserves"), -lateReserves);
        backAgain.toggleNextMonth();
        near("...so the reserves bought before the save are on the next month's line", backAgain.getMonth(),
                amount(backAgain.getTreasuryJournal(), "Bought reserves"), -lateReserves);
        near("...and the note issued before the save is on its raised row", backAgain.getMonth(),
                backAgain.getTreasuryRaised(), lateRaised);

        // An older save carries no journal at all, and has to load as an empty one.
        backAgain.getTreasuryJournalBook().restore(null, null, null, null);
        check("a save from before the journal loads with an empty journal, not a broken one",
                backAgain.getTreasuryJournal().isEmpty()
                        && backAgain.getTreasuryJournalBook().thisMonth().isEmpty());

        /* ============ 7. ROLLING WHAT FALLS DUE (0.7.13) ============ */
        rolling();

        /* ============ 8. FROM EARNED TO THE BUDGET (0.7.31) ============ */
        earned();

        /* ============ 9. THE CITY'S PAPER ON AMORTISED COST (CD3) ============ */
        books();

        /* ===================================================================
           THE REPORT.

           Not an assertion. The residual row is real money the budget does not
           describe, and how often it is big is a fact about the model that is
           worth printing every time this runs.
           =================================================================== */
        System.out.printf("%n%d of 120 months moved the balance by something other than the students' loans, "
                + "the budget and its borrowing.%n", monthsWithRest);
        System.out.printf("The largest was %,.2f thousand.%n", biggestRest);
        System.out.printf("%d of 120 months had a step between EARNED and the budget.%n", monthsWithSteps);

        System.out.println(fails == 0
                ? "\nThe treasury bridge closes, foots, opens and survives a save, EARNED walks to the budget,"
                        + " and the city's paper is on its books at amortised cost."
                : "\n" + fails + " FAILED");

        if (fails > 0) System.exit(1);
    }

    /* ===================================================================
       7. ROLLING WHAT FALLS DUE (0.7.13).

       Jerus: "the game checks whats going to mature next month, and issues
       what the treasury is lacking" - net of last year's surplus, in the same
       structure or as 12-month notes, or by hand (Rollover, and Game's
       ROLLING WHAT FALLS DUE). First the arithmetic on the brief's own
       figures; then played cities, each fixture causing its condition:
         - a city that ran a surplus, two notes falling due in consecutive
           months: the surplus nets part of the first and the rest rolls into
           the same note, sized so its cash covers it - so its face is more
           than what it replaces, the note's discount borrowed into the debt
           (Jerus's choice, round 2); the second reads the ledger and nets
           nothing the first netted. Its twins, the setting changed: the same
           sum as a 12-month note, and by hand nothing;
         - a city that built roads this year, so its year is a deficit,
           holding a note, a dollar note and a two-year serial: everything
           rolls, its cash covering what fell due and its face more than that
           cash every month - the dollar note, the window abroad shut by its own rule
           (it owes dollars and sells nothing abroad), into local paper of
           its term, which the log says; the serial's instalment into a new
           serial of its original term;
         - the surplus city later, exporting and its year's surplus netted
           already, a dollar note falling due: it rolls abroad, in dollars, of
           a bigger dollar face than the one it replaces; and its twin, a save of
           it with the note sized over the share of exports the window shuts
           at, the window shut as it falls due: it rolls at home (TW1);
         - every press closes its audit, the bridge's rows carry what was
           raised and repaid, and the ledger survives a save.
       =================================================================== */

    /* ===================================================================
       8. FROM EARNED TO THE BUDGET (0.7.31).

       The played cities above hold the walk every month. Here the one thing
       its residual is for, caused: a city nobody touched leaves nothing; five
       points more wage tax between two presses moves EARNED - read at
       today's rates - and not the budget, struck at the month's, so the
       residual is exactly that move; reading EARNED strikes nothing into the
       month's wage tax (B8: it did, every time the header drew); and the next
       press strikes the month at the new rate and the residual goes.
       =================================================================== */

    static void earned() {
        System.out.println("\n--- 8. from EARNED to the budget ---");

        Game city = founded("treasury-earned");
        for (int i = 0; i < 24; i++) press(city);
        int m = city.getMonth();
        double[] still = earnedWalk(city);
        nearOf("a city nobody touched: the dials leave nothing", m, still[2], 0, still[4]);

        TaxPolicy policy = city.getEconomyManager().getTaxPolicy();
        double earnedBefore = city.getIncome();
        double struckBefore = city.getEconomyManager().getWageTax();
        policy.setWageTaxRate(policy.getWageTaxRate() + .05);
        double earnedAfter = city.getIncome();
        double[] moved = earnedWalk(city);
        System.out.printf("   month %d: EARNED %,.2fk -> %,.2fk on five points of wage tax; the budget %,.2fk%n",
                m, earnedBefore, earnedAfter, moved[3]);
        check("fixture: five points more wage tax moves EARNED with no month played",
                earnedAfter > earnedBefore + 1 * PriceLevel.FACTOR);   // a thousand of today's money, at the founding's level (EP1)
        nearOf("...and not the budget it walks to", m, moved[3], still[3], moved[4]);
        nearOf("...so the dials leave exactly the move", m, moved[2], -(earnedAfter - earnedBefore), moved[4]);
        check("...and reading EARNED struck nothing into the month's wage tax",
                city.getEconomyManager().getWageTax() == struckBefore);

        press(city);
        double[] next = earnedWalk(city);
        nearOf("a press strikes the month at the new rate, and the dials leave nothing again",
                city.getMonth(), next[2], 0, next[4]);

        /*
         * ...AND THE FOOD VOUCHERS ARE A STEP (0.7.45; the UI spec's B1, D7):
         * paid at the sale, as the subsidies are, and outside EARNED - so
         * until they were a step they sat in the residual as "today's dials"
         * on a city nobody had touched since it set the dial.
         */
        policy.setFoodAssistance(.5);
        double paid = 0;
        for (int i = 0; i < 120 && !(paid > 0); i++) {
            press(city);
            paid = city.getEconomyManager().getNationalAccounts().getFoodAssistance();
        }
        double[] aided = earnedWalk(city);
        System.out.printf("   month %d: food assistance at half paid %,.2fk; the dials leave %,.4fk%n",
                city.getMonth(), paid, aided[2]);
        check("fixture: food assistance at half, and the month's vouchers paid at the sale", paid > 0);
        nearOf("...a step on EARNED's walk, so with the dial set a month ago the dials leave nothing",
                city.getMonth(), aided[2], 0, aided[4]);
        check("...the step is the vouchers the treasury paid", amount(city.getEarnedToBudget(), "Food assistance") == -paid);

        /*
         * ...AND THE BUSES' BILL IS PAID (0.7.49, B9). Transit's wages and
         * upkeep were struck every month and paid by nobody, and the fares
         * reached the cash outside the budget - journalled on the way to the
         * cash, and a step of their own on the walk from EARNED. A founded
         * town with two Bus Networks, played until they carry people and
         * their crews draw wages, then a year: the budget carries the bill
         * and the fares, the cash moved by both (the bridge closes with
         * nothing left after the journal - which named the buses' repairs
         * until 0.7.102, a budget line since (below) - and no fares in it), and EARNED,
         * which subtracts the bill with the running programmes, walks to
         * the budget with no fares step and nothing left for the dials.
         */
        Game buses = founded("treasury-buses");
        buses.setCashForTest(Founding.WEALTHY_CASH);
        buses.getLandManager().setOwnedSqFt(buses.getLandManager().getOwnedSqFt() + 100_000_000L);
        quietly(() -> buses.buildStack(template(buses, "Bus Network"), 2, true));
        for (int i = 0; i < 60 && !(buses.getInfrastructureManager().getTransitRiders() > 0
                && buses.getEconomyManager().getTransitBill() > 0 && buses.getEconomyManager().getTransitFares() > 0); i++) {
            press(buses);
        }
        EconomyManager be = buses.getEconomyManager();
        System.out.printf("   month %d: %,.0f riders, the bill %,.2fk, fares %,.2fk%n", buses.getMonth(),
                buses.getInfrastructureManager().getTransitRiders(), be.getTransitBill(), be.getTransitFares());
        check("fixture: the buses carry people, and their crews draw wages",
                buses.getInfrastructureManager().getTransitRiders() > 0 && be.getTransitBill() > 0
                        && be.getTransitFares() > 0);
        boolean billPaid = true, earnedCounts = true, noFaresStep = true;
        boolean repairsInside = true, repairsStep = true;
        double repairsPaid = 0;
        for (int i = 0; i < 12; i++) {
            press(buses);
            NationalAccounts bna = be.getNationalAccounts();
            /*
             * ...AND THEIR REPAIRS ARE A BUDGET LINE (0.7.102, Jerus's A15:
             * "i see maintenance is out of the budget even tho its a monthly
             * thing"). Before, the journal named them "Repaired the city's own
             * buildings" every month and the budget's totals left them out; now
             * the spending total carries what the treasury paid, the journal
             * names nothing, and the walk from EARNED has a Repairs step.
             */
            double repairs = buses.getCityMaintenancePaid();
            repairsPaid += repairs;
            repairsInside &= bna.getCityRepairs() == repairs
                    && line(buses.getTreasuryJournal(), "Repaired the city's own buildings") == null;
            repairsStep &= amount(buses.getEarnedToBudget(), "Repairs") == -repairs;
            double bill = be.getTransitBill();
            double[] walk = earnedWalk(buses);
            billPaid &= bill > 0 && bna.getTransitSpending() == bill && bna.getTransitFares() == be.getTransitFares()
                    && Math.abs(buses.getTreasuryResidual()) <= MoneyAudit.tolerance(TOLERANCE, treasurySize(buses))
                    && line(buses.getTreasuryJournal(), "Took in transit fares") == null;
            double programmes = be.getInterestAccrued() + be.getPensionsPaid() + be.getEiBenefits()
                    + be.getStudentGrants() + be.getHealthcareBill() + be.getEducationBill() + be.getSafetyBill();
            earnedCounts &= Math.abs(be.getExpenses() - programmes - bill) <= 1e-9 * Math.max(1, be.getExpenses())
                    && Math.abs(walk[2]) <= 1e-9 * Math.max(1, walk[4]);
            for (TreasuryJournal.Entry e : buses.getEarnedToBudget()) {
                noFaresStep &= !e.label().toLowerCase(java.util.Locale.ROOT).contains("fare");
            }
        }
        check("the treasury pays transit's bill and the bridge closes with it", billPaid);
        check("...EARNED counts the bill, and walks to the budget with nothing for the dials", earnedCounts);
        check("...and the walk has no fares step: the budget carries them", noFaresStep);
        System.out.printf("   the year's repairs to the city's own buildings: %,.2fk%n", repairsPaid);
        check("fixture: the city paid to repair its own buildings that year", repairsPaid > 0);
        check("its repairs are inside the budget's spending, as paid, and the journal names none (0.7.102)", repairsInside);
        check("...and the walk from EARNED takes them as a step of their own", repairsStep);
    }

    /**
     * THE DEFAULTS PUT BACK IN THE FIXTURE (R0, OP1): this harness audits the treasury's bridge with its taxes, premiums and grant flowing, and
     * until OP1 on history's dates they were shut until 1916-1966 (held at zero, their setters refusing). Since OP1 every lever is open from the
     * founding, and the defaults are put back before a month has run.
     */
    static void openTheLevers(Game g) {
        g.getEconomyManager().getTaxPolicy().reset();
    }

    /** A city founded as a player founds one: newGame(), so it rolls in the same structure. */
    static Game founded(String label) {
        Game g = new Game(GameFiles.scratch(label));
        g.newGame();
        openTheLevers(g);
        return g;
    }

    /** One press, its printing kept - the log is where a rollover says what it did. */
    static String press(Game g) {
        java.io.PrintStream out = System.out;
        java.io.ByteArrayOutputStream said = new java.io.ByteArrayOutputStream();
        System.setOut(new java.io.PrintStream(said));
        try { g.toggleNextMonth(); } finally { System.setOut(out); }
        return said.toString();
    }

    /** Some quiet work: an issue's receipt, a save. */
    static void quietly(Runnable work) {
        java.io.PrintStream out = System.out;
        System.setOut(new java.io.PrintStream(java.io.OutputStream.nullOutputStream()));
        try { work.run(); } finally { System.setOut(out); }
    }

    /** The piece of paper of this type, term and currency issued in this month, or null. */
    static Debt paper(Game g, String type, int months, int started, boolean foreign) {
        for (Debt d : g.getDebtManager().getDebt()) {
            if (d.getType().equals(type) && d.getDuration() == months && d.getMonthStarted() == started
                    && d.isForeign() == foreign) return d;
        }
        return null;
    }

    /** The press closed its audit, and nothing moved after it struck. */
    static boolean audited(Game g) {
        return Math.abs(g.getLastMoneyAudit().relative()) < 1e-9 && Math.abs(g.getPostAuditDrift()) < 1e-6;
    }

    static void rolling() {
        System.out.println("\n--- 7. the rollover's arithmetic, on the brief's figures ---");

        double nets = Rollover.netting(100_000, 0, 300_000, 1_200_000);
        check("D$1.2B falling due, D$300M in cash, a D$100M surplus: it nets D$100M",
                Math.abs(nets - 100_000) < 1e-9);
        Rollover.Plan brief = new Rollover.Plan(Rollover.Mode.SAME_STRUCTURE, 1_200_000, 0, 100_000, 0,
                300_000, nets, java.util.List.of());
        check("...and rolls D$1.1B", Math.abs(brief.toRoll() - 1_100_000) < 1e-9);
        check("the same surplus, netted already in the year, nets nothing again",
                Rollover.netting(100_000, 100_000, 300_000, 1_200_000) == 0);
        check("a deficit year nets nothing, so everything rolls",
                Rollover.netting(-50_000, 0, 300_000, 1_200_000) == 0);
        check("...a surplus nets no more than the treasury holds",
                Rollover.netting(100_000, 0, 30_000, 1_200_000) == 30_000);
        check("...nor more than falls due", Rollover.netting(100_000, 0, 300_000, 40_000) == 40_000);

        System.out.println("\n--- a city in surplus, two notes falling due in a row ---");

        Game same = founded("treasury-roll-same");
        /*
         * ...WITH THE BAKERY ITS MAKERS USED TO ORDER (0.7.18, re-caused). The
         * last section asks this city to roll a dollar note, which it may only
         * do while it sells abroad, and it sold abroad because its food industry
         * ordered a bakery in month five, before anybody was there to staff it,
         * and shipped what the town could not eat. Every planner that builds
         * posts asks the city for the workers first now (Jerus: "the makers
         * check whether they can staff a building before building it"), and a
         * town of fifty has none spare, so nothing was made or sold abroad by
         * month twenty. The questions here are the treasury's, not the
         * bakery's, so the city puts up on its first day, finished, out of its
         * own cash, what its planners ordered in its first half-year before
         * 0.7.18 - the bakery, a diner and a boutique - and so do its two
         * twins, which must stay the same city.
         */
        Game bills = founded("treasury-roll-bills");
        Game byHand = founded("treasury-roll-hand");
        for (Game g : new Game[] { same, bills, byHand }) {
            // The employers need actual homes before workers can arrive and pay the taxes that cause the surplus.
            quietly(() -> check("fixture: forty starting Houses stand for the rollover town's workers",
                    g.buildStack(g.getBuildingManager().getTemplateByName("House"), 40, true) == Game.BuildResult.SUCCESS));
            for (String early : new String[] { "Bakery", "Diner", "Boutique" }) {
                quietly(() -> g.buildStack(g.getBuildingManager().getTemplateByName(early), 1, true));
            }
        }
        check("fixture: a new game rolls in the same structure",
                same.getRolloverMode() == Rollover.Mode.SAME_STRUCTURE);
        bills.setRolloverMode(Rollover.Mode.TWELVE_MONTH_BILL);
        byHand.setRolloverMode(Rollover.Mode.MANUAL);
        Game[] three = { same, bills, byHand };
        /*
         * ...THE YEAR'S SURPLUS CAUSED, AND THE NOTES SIZED FROM IT (FS13, 2026-11-20). This section used to read whatever surplus the
         * played city made over its year and ask it for two flat notes, and "the city ran a surplus" and "it nets part of what falls
         * due" were the path's: a note of 20,000 FACTOR is part of a surplus of a hundred-odd thousand only while the city makes that
         * much. Now the three twins' income taxes are at the most the model lets them be (TaxPolicy.MAX_INCOME_TAX) from the first
         * month, and each note's cash is NOTE_IN_SURPLUSES of the year's surplus read the month it is issued, so that whatever the
         * surplus is, the note falling due is a few times it and the netting is a part of it and no more.
         */
        for (Game g : three) g.getEconomyManager().getTaxPolicy().setIncomeTaxRate(TaxPolicy.MAX_INCOME_TAX);
        for (Game g : three) for (int i = 0; i < 12; i++) press(g);
        // A producing town still needs its startup deficit to leave the trailing year. Cause a positive surplus before sizing paper from it.
        for (int extra = 0; same.surplusOverLastYear() <= 0 && extra < 12; extra++)
            for (Game g : three) press(g);
        check("fixture: the producing rollover twins have a positive trailing-year surplus before their first note",
                java.util.Arrays.stream(three).allMatch(g -> g.surplusOverLastYear() > 0));
        double surplusAtFirst = Math.max(0, same.surplusOverLastYear());
        for (Game g : three) quietly(() -> g.handleTBillLogic(NOTE_IN_SURPLUSES * surplusAtFirst, 3, Game.BUILD_NOTE_GRANULE));
        for (Game g : three) press(g);
        double surplusAtSecond = Math.max(0, same.surplusOverLastYear());
        for (Game g : three) quietly(() -> g.handleTBillLogic(NOTE_IN_SURPLUSES * surplusAtSecond, 3, Game.BUILD_NOTE_GRANULE));
        for (Game g : three) press(g);

        int m = same.getMonth();
        Debt first = paper(same, "NOTE", 3, m - 2, false), second = paper(same, "NOTE", 3, m - 1, false);
        check(String.format("fixture: the first note falls due next month, the second the month after (surpluses %.9g / %.9g)",
                        surplusAtFirst, surplusAtSecond),
                first != null && second != null && first.getRemainingMonths() == 1 && second.getRemainingMonths() == 2);
        if (first == null || second == null) return;  // The failed fixture has no note whose netting or rollover can be compared.
        /*
         * ...AND THE NETTING A PART OF THE NOTE BY CONSTRUCTION (FS13, 2026-11-20). Rollover.netting() is the least of what is left of the
         * surplus, the cash and what falls due, and the notes are sized from the surplus of two months ago: a surplus that grew past
         * the note's multiple of it since would net the whole note and leave nothing to roll. So the ledger is given, in the three
         * twins alike, a netting that leaves no more than half of what falls due unused (useOfTheYearsSurplus()), as if an earlier
         * rollover this year had netted the rest: what is left to net is then a part of the note, whatever the surplus is.
         */
        double firstDue = same.rolloverPlan().due();
        for (Game g : three) useOfTheYearsSurplus(g, firstDue / 2);
        Rollover.Plan p1 = same.rolloverPlan();
        System.out.printf("   month %d: %,.2fk falls due; the year's surplus %,.2fk; cash %,.2fk; nets %,.2fk%n",
                m, p1.due(), p1.surplus(), p1.cash(), p1.netted());
        near("what falls due next month is the first note's face", m, p1.due(), first.getFaceValue());
        check("fixture: the city ran a surplus over the year", p1.surplus() > 0);
        near("it nets the surplus not netted yet, capped by the cash and what falls due", m, p1.netted(),
                Rollover.netting(same.operatingSurplusOverLastYear(), same.getRollover().usedInYear(m), same.getCash(), p1.due()));
        check("fixture: which is part of what falls due, so the rest rolls", p1.netted() > 0 && p1.netted() < p1.due());
        check("...into one issue: a 3-month note at home, the paper falling due",
                p1.issues().size() == 1 && p1.issues().get(0).type().equals("Note")
                        && p1.issues().get(0).term() == 3 && !p1.issues().get(0).foreign());
        near("...its cash what falls due less what is netted", m, p1.issues().get(0).cash(), p1.due() - p1.netted());
        check("...and the face its quote gives for that cash more than it: a note sells at a discount",
                p1.issues().get(0).face() > p1.issues().get(0).cash());
        Rollover.Plan b1 = bills.rolloverPlan();
        near("12-month notes: the same sum rolls", m, b1.toRoll(), p1.toRoll());
        check("...as one 12-month note at home", b1.issues().size() == 1 && b1.issues().get(0).type().equals("Note")
                && b1.issues().get(0).term() == Rollover.BILL_MONTHS && !b1.issues().get(0).foreign());
        Rollover.Plan h1 = byHand.rolloverPlan();
        near("by hand: the same falls due", m, h1.due(), p1.due());
        check("...and it nets and issues nothing", h1.netted() == 0 && h1.issues().isEmpty());
        int handDebts = byHand.getDebtManager().getDebt().size();
        double owedBefore = same.getDebtManager().getDomesticPrincipal();

        double rollLot = same.fundingLot("Note");
        for (Game g : three) press(g);
        m = same.getMonth();
        Rollover roll = same.getRollover();
        Debt rolledNote = paper(same, "NOTE", 3, m - 1, false);
        check("the press rolls it: a new 3-month note, issued the month before the maturity", rolledNote != null);
        check("...whose cash covers what was to roll", roll.getLastRaised() >= p1.toRoll() - 1e-6);
        check("...by less than a granule of face", roll.getLastRaised() - p1.toRoll() <= rollLot);
        check("...raised under its face",
                rolledNote != null && roll.getLastRaised() > 0 && roll.getLastRaised() < rolledNote.getFaceValue());
        near("...by exactly its own discount and costs", m, roll.getLastRaised(),
                rolledNote == null ? 0 : rolledNote.getFaceValue() - rolledNote.getIssueDiscount());
        near("the record keeps the face it booked", m, roll.getLastIssued(),
                rolledNote == null ? 0 : rolledNote.getFaceValue());
        check("...and the note that fell due was paid", !same.getDebtManager().getDebt().contains(first));
        double owedAfter = same.getDebtManager().getDomesticPrincipal();
        near("so rolling moved the debt by the new face less the one it paid", m, owedAfter,
                owedBefore - p1.due() + (rolledNote == null ? 0 : rolledNote.getFaceValue()));
        check("...more than the netting alone would leave: the note's discount is borrowed into the debt",
                owedAfter > owedBefore - p1.netted() + 1e-6);
        near("the ledger keeps what it netted, the month it ran", m, roll.usedInYear(m - 1), p1.used() + p1.netted());
        near("the bridge's raised row is what it raised", m, same.getTreasuryRaised(), roll.getLastRaised());
        near("...and its repaid row the note that fell due", m, same.getTreasuryRepaid(), p1.due());
        check("...and the month closes its audit", audited(same));
        Debt bill = paper(bills, "NOTE", Rollover.BILL_MONTHS, m - 1, false);
        check("12-month notes: a 12-month note, the month before the maturity, its cash covering what was to roll",
                bill != null && bills.getRollover().getLastRaised() >= b1.toRoll() - 1e-6);
        check("...and its month closes its audit", audited(bills));
        check("by hand: nothing issued, the note paid out of cash",
                byHand.getDebtManager().getDebt().size() == handDebts - 1 && byHand.getRollover().getLastMonth() < 0);
        check("...and its month closes its audit", audited(byHand));

        Rollover.Plan p2 = same.rolloverPlan();
        System.out.printf("   month %d: %,.2fk falls due; the year's surplus %,.2fk, %,.2fk of it netted; nets %,.2fk%n",
                m, p2.due(), p2.surplus(), p2.used(), p2.netted());
        near("the second note falls due the month after", m, p2.due(), second.getFaceValue());
        near("...and the ledger carries the first netting into its year", m, p2.used(), p1.used() + p1.netted());
        near("...so it nets only the surplus not netted already", m, p2.netted(),
                Rollover.netting(p2.surplus(), p2.used(), p2.cash(), p2.due()));
        check("the surplus nets once: the two months net no more than a year's surplus between them",
                p1.netted() + p2.netted() <= Math.max(p1.surplus(), p2.surplus()) + 1e-6);
        press(same);
        check("...and that month closes its audit too", audited(same));

        java.util.function.Supplier<Game> reload = () -> {
            quietly(() -> same.saveGame(10));
            Game back = new Game(same.getGameFiles());
            quietly(() -> back.loadGameSave(10));
            return back;
        };
        Game back = reload.get();
        check("the setting survives a save", back.getRolloverMode() == same.getRolloverMode());
        check("...the ledger, month by month",
                java.util.Arrays.equals(back.getRollover().ledgerToSave(), same.getRollover().ledgerToSave())
                        && same.getRollover().ledgerToSave().length > 0);
        check("...and the record", java.util.Arrays.equals(back.getRollover().recordToSave(),
                same.getRollover().recordToSave()));
        near("...so a reloaded city reads the year's netting the live one does", same.getMonth(),
                back.rolloverPlan().used(), same.rolloverPlan().used());

        System.out.println("\n--- a city that built this year: a deficit, and everything rolls ---");

        Game roads = founded("treasury-roll-roads");
        press(roads);
        BuildingsTemplate road = template(roads, "Paved Road");
        roads.getLandManager().setOwnedSqFt(roads.getLandManager().getOwnedSqFt() + road.getLandSqFt() * 10);
        /*
         * ...THE DEFICIT CAUSED BY THE BUILD, AND THE MONTHS COUNTED FROM THE PAPER (FS13, 2026-11-20). The five roads are what makes the
         * year a deficit: what the build is struck at (Game.quoteBuild()) is set against the year's surplus before it, both the model's own
         * figures. And the months in which something falls due are counted from the pieces this fixture issues, not from the months the
         * played city happened to roll in: a note of T months falls due when one month of it is left and, rolled into a note of its term
         * in the month before, T-1 months on again; a serial's instalment when its remaining months are one over a whole year.
         * The deficit in each of those months is asserted as a fixture of its own, and the city sells nothing abroad by the exports set
         * to nothing before the dollar note and before each plan (the month overwrites them at its step 156), not by the path's.
         *
         * ...AND SINCE ASH3 THE DEFICIT IS THE OPERATING BALANCE'S (Ashbourne finding 10). The rollover nets against the year's
         * surplus with the city's capital spending added back (Game.operatingSurplusOverLastYear()), as governments net against
         * the operating balance, so five roads alone no longer make the year a deficit for it: the roads stay, and the year
         * reads them as capital (asserted below, the real effect), and the deficit is caused by operations, every tax rate the
         * city levies set to nothing for the year, while its services, its upkeep and its interest are still paid.
         */
        double roadsCost = roads.quoteBuild(road, 5).total, surplusBeforeRoads = roads.surplusOverLastYear();
        check("fixture: it builds five roads this year", roads.buildStack(road, 5, false) == Game.BuildResult.SUCCESS);
        TaxPolicy untaxed = roads.getEconomyManager().getTaxPolicy();
        untaxed.setIncomeTaxRate(0); untaxed.setSalesTaxRate(0); untaxed.setProfitTaxRate(0);
        untaxed.setWageTaxRate(0); untaxed.setPropertyTaxRate(0);
        check("fixture: ...which cost more than the year's surplus before them, so the year is a deficit", roadsCost > surplusBeforeRoads);
        sellsNothingAbroad(roads);
        check("fixture: the window abroad is open while it owes nothing abroad", roads.foreignWindowOpen());
        quietly(() -> roads.handleForeignLogic("Note", 2_000 * PriceLevel.FACTOR, 6, Game.BUILD_NOTE_GRANULE, false));
        check("fixture: ...and shut once it owes dollars and sells nothing abroad", !roads.foreignWindowOpen());
        quietly(() -> roads.handleTBillLogic(5_000 * PriceLevel.FACTOR, 3, Game.BUILD_NOTE_GRANULE));
        // Five years, the shortest amortizing bond the lineup sells (CD2): a serial rolls into the nearest of
        // 5 to 30, and a two-year one is off it. Its instalments fall due on the same anniversaries.
        quietly(() -> roads.handleMediumBondLogic(10_000 * PriceLevel.FACTOR, 5, Game.BUILD_BOND_GRANULE));
        int issuedAt = roads.getMonth();
        Debt dollars = paper(roads, "NOTE", 6, issuedAt, true);
        Debt serial = paper(roads, "SERIAL", 60, issuedAt, false);
        Debt shortNote = paper(roads, "NOTE", 3, issuedAt, false);
        int presses = 12;
        java.util.TreeSet<Integer> dollarMonths = noteDueMonths(dollars == null ? 0 : dollars.getRemainingMonths(), presses);
        java.util.TreeSet<Integer> shortMonths = noteDueMonths(shortNote == null ? 0 : shortNote.getRemainingMonths(), presses);
        java.util.TreeSet<Integer> serialMonths = serialDueMonths(serial == null ? 0 : serial.getRemainingMonths(), presses);
        java.util.TreeSet<Integer> expectedMonths = new java.util.TreeSet<>(dollarMonths);
        expectedMonths.addAll(shortMonths);
        expectedMonths.addAll(serialMonths);
        check("fixture: each piece it issued falls due in the year: the dollar note, the 3-month note and the serial's instalment",
                !dollarMonths.isEmpty() && !shortMonths.isEmpty() && !serialMonths.isEmpty());
        java.util.TreeSet<Integer> fellDueIn = new java.util.TreeSet<>();

        int rolledMonths = 0;
        boolean inDeficit = true, nettedNothing = true, allRolled = true, allAudited = true, dollarsAtHome = false, logSaid = false;
        boolean serialRolled = false, allCapitalised = true;
        double capitalRead = 0;
        for (int i = 0; i < presses; i++) {
            sellsNothingAbroad(roads);
            Rollover.Plan p = roads.rolloverPlan();
            int now = roads.getMonth();
            boolean dollarsDue = dollars != null && roads.getDebtManager().getDebt().contains(dollars)
                    && dollars.getRemainingMonths() == 1;
            boolean serialDue = serial != null && serial.getRemainingMonths() % 12 == 1;
            String log = press(roads);
            capitalRead = Math.max(capitalRead, roads.operatingSurplusOverLastYear() - roads.surplusOverLastYear());
            if (!(p.due() > 0)) continue;
            rolledMonths++;
            fellDueIn.add(i);
            if (!(p.surplus() < 0)) inDeficit = false;
            if (p.netted() != 0) nettedNothing = false;
            if (Math.abs(p.toRaise() - p.due()) > 1e-6 || roads.getRollover().getLastRaised() < p.due() - 1e-6) allRolled = false;
            if (!(roads.getRollover().getLastIssued() > roads.getRollover().getLastRaised())) allCapitalised = false;
            if (!audited(roads)) allAudited = false;
            if (dollarsDue) {
                dollarsAtHome = paper(roads, "NOTE", 6, now, false) != null
                        && roads.getDebtManager().getForeignPrincipalUsd() == 0;
                logSaid = log.contains("the window abroad is shut");
            }
            if (serialDue) serialRolled = paper(roads, "SERIAL", 60, now, false) != null;
        }
        System.out.printf("   %d month(s) rolled, %d by its paper's schedules (%s); the year's surplus %,.2fk at the end; the roads cost %,.2fk against %,.2fk%n",
                rolledMonths, expectedMonths.size(), expectedMonths, roads.surplusOverLastYear(), roadsCost, surplusBeforeRoads);
        check("fixture: something fell due in the deficit year, in the months its paper's schedules say and no others",
                rolledMonths == expectedMonths.size() && fellDueIn.equals(expectedMonths));
        check("fixture: the year is a deficit in every month something falls due", inDeficit);
        check("a deficit year nets nothing", nettedNothing);
        check("...so everything that fell due rolled, and its cash covered it", allRolled);
        check("...each month's new face more than the cash it raised: the interest capitalised", allCapitalised);
        check("the dollar note, the window shut, rolled into a local note of its term", dollarsAtHome);
        check("...and the log says why", logSaid);
        check("the serial's instalment rolled into a new serial of its original term", serialRolled);
        check("...and every month closed its audit", allAudited);
        // The real effect (ASH3): the roads were capital, so the year the rollover reads stood above the budget's balance by the
        // capital the history records for those months, and the roads made that positive.
        check("the roads are capital: the rollover's year read above the budget's by the capital spent on them", capitalRead > 0);

        System.out.println("\n--- the surplus city, exporting: a dollar note rolls abroad, in dollars ---");

        /*
         * RT2, re-caused (FS13, 2026-11-20): this section pressed the city to month 60 because that city sold abroad and m20 did not, and
         * what it sold and whether its window was open were the path's. The city now stays where the last section left it, and its
         * exports are set by hand (DebtManager.setTrade(), the import cover as it stands): first to a level the dollar note is issued
         * at, then to the share of a year of them that the note's service is to be. The month overwrites them at its step 156 (the
         * path's exports), after the rollover has run at step 8, so a value set between two presses is what the next press's
         * rollover and every plan and quote before it read, and it is set again before each press and before the plan is read.
         */
        /*
         * ...AND THE WINDOW IS CAUSED, NOT GIVEN (TW1). This section used to ask the city for a flat D$500k six-month note
         * and then assert the window open as the note fell due, and nothing here made it so: the window's own test
         * (DebtManager.foreignWindowReason()) shuts it when the next year's service on what is owed abroad is more than
         * WINDOW_SHUT_SERVICE_SHARE of a year's exports, and the exports are the path's. On TQ1's path before main's
         * 0.9.130 they were small enough to shut it ("65% of exports already goes to foreign creditors", five assertions
         * red); on the merged tree DQ1's young-town borrowing and CU2's chained world prices opened it again. So the
         * exports are sized from the note, to a share of that constant, in two twins - the city, and a save of it taken
         * the same month - the one at OPEN_SHARE of it and the other at SHUT_SHARE of it, from just under it and just over
         * it, and neither's window depends on what the path gives.
         */
        quietly(() -> same.saveGame(10));
        Game shutTwin = new Game(same.getGameFiles());
        quietly(() -> shutTwin.loadGameSave(10));
        check("fixture: its twin, from a save of it, is the same city: the same month, exports and D$",
                shutTwin.getMonth() == same.getMonth()
                        && shutTwin.getDebtManager().getMonthlyExports() == same.getDebtManager().getMonthlyExports()
                        && shutTwin.getForeignAccounts().getRate() == same.getForeignAccounts().getRate());
        /*
         * ...WITH THE D$ HELD where it stands, in both (ForeignAccounts.pinRate(), 9d's lever): the service on a dollar note is owed in
         * dollars, so it is read in local money at the month's rate, and the first run of this fixture saw the rate move a third in the
         * five months to maturity - the share the note was sized to, 22.5% of exports, read 30.0% as it fell due, the exports not
         * having moved at all. Left floating, the share at the maturity is the market's and not the fixture's.
         */
        for (Game g : new Game[] { same, shutTwin }) g.getForeignAccounts().pinRate(g.getForeignAccounts().getRate());
        for (Game g : new Game[] { same, shutTwin }) sellsAbroad(g);
        check("fixture: it sells abroad now, and the window is open",
                same.getDebtManager().getMonthlyExports() > 0 && same.foreignWindowOpen());
        Debt abroad = dollarNoteAtShare(same, OPEN_SHARE);
        Debt shutAbroad = dollarNoteAtShare(shutTwin, SHUT_SHARE);
        check("fixture: it owes a dollar note", abroad != null);
        check("fixture: ...and its twin one", shutAbroad != null);
        System.out.printf("   month %d: exports %,.2fk a year; the note's service %.1f%% of them in the city, %.1f%% in its twin"
                        + " (the window shuts above %.0f%%)%n", same.getMonth(),
                same.getDebtManager().getMonthlyExports() * 12, 100 * serviceShare(same), 100 * serviceShare(shutTwin),
                100 * DebtManager.WINDOW_SHUT_SERVICE_SHARE);
        while (abroad != null && abroad.getRemainingMonths() > 1) {
            pressAtShare(same, OPEN_SHARE);
            pressAtShare(shutTwin, SHUT_SHARE);
        }
        /*
         * ...AND THE YEAR'S SURPLUS USED UP BEFORE IT FALLS DUE (0.7.18, re-caused; FS13, 2026-11-20). Rolled whole needs nothing of
         * the year's surplus left to net, and this city had netted its surplus in month fifteen and run another since - a history, not a
         * cause; 0.7.18 then spent it on elevated highways, twice what the city made last month besides, a margin of the path's. Now the
         * month it falls due the ledger is given a netting of the whole of the year's surplus (Rollover.restoreLedger()), as if a
         * rollover had netted it, so that the used is the surplus and more, and nothing is left to net by construction.
         */
        for (Game g : new Game[] { same, shutTwin }) useOfTheYearsSurplus(g, 0);
        check("fixture: the year's surplus is used up in the ledger, so none of it is left to net",
                same.getRollover().usedInYear(same.getMonth()) >= same.operatingSurplusOverLastYear());
        check("fixture: ...and so is its twin's",
                shutTwin.getRollover().usedInYear(shutTwin.getMonth()) >= shutTwin.operatingSurplusOverLastYear());
        tradeAtShare(same, OPEN_SHARE);
        tradeAtShare(shutTwin, SHUT_SHARE);
        Rollover.Plan pd = same.rolloverPlan();
        Rollover.Issue inDollars = null;
        for (Rollover.Issue issue : pd.issues()) if (issue.foreign()) inDollars = issue;
        System.out.printf("   month %d: %,.2fk falls due, %,.2fk of it abroad; nets %,.2fk; service %.1f%% of exports; the smallest issue %,.2fk; window %s%n",
                same.getMonth(), pd.due(), pd.dueAbroad(), pd.netted(), 100 * serviceShare(same), same.minimumIssueSize(),
                same.foreignWindowOpen() ? "open" : "shut: " + same.foreignWindowReason());
        check("fixture: the next year's service on the note is under the share of exports the window shuts at",
                serviceShare(same) < DebtManager.WINDOW_SHUT_SERVICE_SHARE);
        check("fixture: the window is open as it falls due", same.foreignWindowOpen());
        check("fixture: what falls due abroad is more than the smallest issue the rollover makes, so it has a dollar issue to make",
                pd.dueAbroad() > same.minimumIssueSize());
        check("fixture: the year's surplus is netted already, so it rolls whole", pd.netted() < 1e-6);
        check("the dollar note rolls abroad, as a 6-month dollar note",
                inDollars != null && inDollars.type().equals("Note") && inDollars.term() == 6);
        int at = same.getMonth();
        double usdBefore = same.getDebtManager().getForeignPrincipalUsd();
        press(same);
        Debt rolled = paper(same, "NOTE", 6, at, true);
        check("...issued abroad the month before the one falling due", rolled != null);
        check("...the one falling due paid, and the city owes the new one in dollars",
                !same.getDebtManager().getDebt().contains(abroad) && rolled != null
                        && Math.abs(same.getDebtManager().getForeignPrincipalUsd() - rolled.faceInCurrency()) < 1e-6
                        && usdBefore > 0);
        check("...its cash covering what fell due", same.getRollover().getLastRaised() >= pd.due() - 1e-6);
        check("...so a bigger dollar face than the one it replaced: its discount borrowed too",
                rolled != null && rolled.faceInCurrency() > abroad.faceInCurrency());
        check("...and the month closes its audit", audited(same));

        System.out.println("\n--- ...and its twin, the same note over the threshold: the window shut, the dollar note rolls at home ---");

        // The twin has waited at the month before the maturity while the city rolled; its plan is read as the city's was.
        Rollover.Plan ps = shutTwin.rolloverPlan();
        Rollover.Issue atHome = null;
        boolean anyAbroad = false;
        for (Rollover.Issue issue : ps.issues()) {
            if (issue.foreign()) anyAbroad = true;
            if (issue.atHomeForDollars() > 0) atHome = issue;
        }
        String why = shutTwin.foreignWindowReason();
        System.out.printf("   month %d: %,.2fk falls due, %,.2fk of it abroad; nets %,.2fk; service %.1f%% of exports; the smallest issue %,.2fk; window %s%n",
                shutTwin.getMonth(), ps.due(), ps.dueAbroad(), ps.netted(), 100 * serviceShare(shutTwin), shutTwin.minimumIssueSize(),
                shutTwin.foreignWindowOpen() ? "open" : "shut: " + why);
        check("fixture: the next year's service on the note is over the share of exports the window shuts at",
                serviceShare(shutTwin) > DebtManager.WINDOW_SHUT_SERVICE_SHARE);
        check("fixture: what falls due abroad is more than the smallest issue the rollover makes, so it has an issue to make at home",
                ps.dueAbroad() > shutTwin.minimumIssueSize());
        check("fixture: the window is shut as it falls due, by that share of exports and no other reason",
                !shutTwin.foreignWindowOpen() && why != null && why.contains("of exports already goes to foreign creditors"));
        check("fixture: the year's surplus is netted already, so the note rolls whole", ps.netted() < 1e-6);
        check("the plan issues nothing abroad: the window is shut", !anyAbroad);
        check("...it rolls the one dollar note at home, as a 6-month note of its term",
                atHome != null && atHome.atHomeForDollars() == 1 && atHome.type().equals("Note") && atHome.term() == 6
                        && !atHome.foreign());
        check("...and says why: the window abroad is shut", atHome != null && atHome.why(ps.mode()).contains("the window abroad is shut"));
        int atShut = shutTwin.getMonth();
        String pressSaid = press(shutTwin);
        Debt rolledAtHome = paper(shutTwin, "NOTE", 6, atShut, false);
        check("...issued at home the month before the one falling due", rolledAtHome != null);
        check("...the dollar note paid, and the city owes no dollars",
                !shutTwin.getDebtManager().getDebt().contains(shutAbroad)
                        && shutTwin.getDebtManager().getForeignPrincipalUsd() == 0);
        check("...its cash covering what fell due", shutTwin.getRollover().getLastRaised() >= ps.due() - 1e-6);
        check("...and the log says why", pressSaid.contains("the window abroad is shut"));
        check("...and the month closes its audit", audited(shutTwin));
    }

    /**
     * The share of the share the window shuts at that the six-month dollar note's next year of service is, in the city whose window must be open:
     * just under it (FS13: the exports are set by hand, so the share can be brought close to the threshold from below).
     */
    static final double OPEN_SHARE = .9;

    /** ...and in its twin, whose window must be shut by that share alone: just over it. Both are fractions of DebtManager.WINDOW_SHUT_SERVICE_SHARE. */
    static final double SHUT_SHARE = 1.1;

    /** The dollar note's size, in times the smallest issue the rollover makes (Game.minimumIssueSize()), so that what falls due abroad is an issue it can make. */
    static final double DOLLAR_NOTE_IN_MINIMUMS = 10;

    /** Each of the two notes falling due in the city in surplus has a cash of this many of the year's surplus, so that a surplus netted against it is part of it. */
    static final double NOTE_IN_SURPLUSES = 3;

    /**
     * What the window's own test reads (DebtManager.foreignWindowReason()): the next year's service on what the city owes abroad, as a share of
     * a year's exports. The window shuts above DebtManager.WINDOW_SHUT_SERVICE_SHARE.
     */
    static double serviceShare(Game g) {
        double annual = g.getDebtManager().getMonthlyExports() * 12;
        return annual > 0 ? g.getDebtManager().nextYearService() / annual : Double.POSITIVE_INFINITY;
    }

    /** The city sells nothing abroad (FS13): its exports set by hand to nothing (DebtManager.setTrade(), the import cover as it stands), so that owing dollars shuts its window by that alone, whatever the path's exports are. */
    static void sellsNothingAbroad(Game g) {
        g.getDebtManager().setTrade(0, g.getDebtManager().getImportCover());
    }

    /** The dollar note's face, in US$: DOLLAR_NOTE_IN_MINIMUMS of the smallest issue the rollover makes, at the month's D$. */
    static double dollarNoteUsd(Game g) {
        return g.getForeignAccounts().toUsd(DOLLAR_NOTE_IN_MINIMUMS * g.minimumIssueSize());
    }

    /**
     * The city sells abroad (FS13): its exports set by hand (DebtManager.setTrade(), the import cover as it stands) to the level at which a
     * year of the dollar note's face would be OPEN_SHARE of the share the window shuts at - a level the window is open at, where the city owes
     * nothing abroad, whatever the path's exports are.
     */
    static void sellsAbroad(Game g) {
        DebtManager debt = g.getDebtManager();
        double face = g.getForeignAccounts().toLocal(dollarNoteUsd(g));
        debt.setTrade(face / (OPEN_SHARE * DebtManager.WINDOW_SHUT_SERVICE_SHARE) / 12, debt.getImportCover());
    }

    /**
     * The exports set by hand so that the next year's service on what the city owes abroad is exactly {@code of} times WINDOW_SHUT_SERVICE_SHARE of
     * a year of them (DebtManager.nextYearService(), the sum the window's own test reads): the share is the fixture's, not the path's. The month
     * overwrites the exports at its step 156, after the rollover (step 8), so this is set again before each press and before a plan is read.
     */
    static void tradeAtShare(Game g, double of) {
        DebtManager debt = g.getDebtManager();
        double service = debt.nextYearService();
        if (service > 0) debt.setTrade(service / (of * DebtManager.WINDOW_SHUT_SERVICE_SHARE) / 12, debt.getImportCover());
    }

    /** One press with the exports set to the share first, its printing kept. */
    static String pressAtShare(Game g, double of) {
        tradeAtShare(g, of);
        return press(g);
    }

    /**
     * A six-month dollar note on a city that sells abroad (sellsAbroad()), its size the fixture's (dollarNoteUsd()), and then its exports set so that
     * the next year's service on it is {@code of} times WINDOW_SHUT_SERVICE_SHARE of a year of them (the coupons come to a little more than the
     * face): the fixture sets the share the window reads, so that it is open or shut by construction and not by the exports the path happened to
     * give (TW1). The window is open as the note is issued, owing nothing abroad yet, in both twins. Null when it was not issued.
     */
    static Debt dollarNoteAtShare(Game g, double of) {
        double usd = dollarNoteUsd(g);
        quietly(() -> g.handleForeignLogic("Note", usd, 6, PriceLevel.FACTOR, false));
        Debt note = paper(g, "NOTE", 6, g.getMonth(), true);
        tradeAtShare(g, of);
        return note;
    }

    /**
     * The year's surplus used in the ledger, all but {@code leavingUnused} of it, by construction (FS13): the ledger is given, in this month, the
     * netting that brings what it holds (Rollover.usedInYear()) up to the surplus less that (Rollover.restoreLedger()), as if a rollover earlier in
     * the year had netted it, so that Rollover.netting() reads at most {@code leavingUnused} left to net - nothing, at 0, where what falls due
     * rolls whole. What the ledger holds already is kept.
     */
    static void useOfTheYearsSurplus(Game g, double leavingUnused) {
        double[] held = g.getRollover().ledgerToSave();
        double more = g.operatingSurplusOverLastYear() - leavingUnused - g.getRollover().usedInYear(g.getMonth());
        if (!(more > 0)) return;
        double[] now = java.util.Arrays.copyOf(held, held.length + 2);
        now[held.length] = g.getMonth();
        now[held.length + 1] = more;
        g.getRollover().restoreLedger(now);
    }

    /**
     * The plan-months, counted from the first press, at which a note of {@code term} months falls due in a run of {@code presses}: when one month of
     * it is left, and then again every term-1 months, as it rolls into a note of its term in the month before. A note of one month or less never
     * falls due after the rollover rolled it, and no more is counted.
     */
    static java.util.TreeSet<Integer> noteDueMonths(int term, int presses) {
        java.util.TreeSet<Integer> months = new java.util.TreeSet<>();
        for (int k = 1; term > 1 && k * (term - 1) < presses; k++) months.add(k * (term - 1));
        return months;
    }

    /** ...and a serial's: its instalments fall due when its remaining months are one over a whole year, the harness's own reading of the paper's schedule. */
    static java.util.TreeSet<Integer> serialDueMonths(int remaining, int presses) {
        java.util.TreeSet<Integer> months = new java.util.TreeSet<>();
        for (int i = 0; i < presses; i++) if ((remaining - i) % 12 == 1) months.add(i);
        return months;
    }

    /* ===================================================================
       9. THE CITY'S PAPER ON AMORTISED COST (CD3, spec-city-debt.md section 5).

       Jerus's D10, "effective interest": every piece of the city's paper is
       carried at what its sale raised and stepped each month by the interest
       it truly costs less what it pays (Debt, THE CITY'S BOOKS). A bill that
       pays no coupon used to read as free money in the budget; a bond sold
       under par as dear as a par one; a buyback gained the face less the
       price, whatever the books held it at. Seven things the books must now
       keep, each on a fixture that causes its case:

         a. THE CALM TEN-YEAR, on the study's own table: the effective rate is
            the yield at which the payments owed are worth what was raised,
            the first month costs what the table says, and over its life the
            expenses are the coupons and the discount, no more, the carrying
            value closing to nothing.
         b. A PREMIUM, A BILL AND AN AMORTIZING BOND: each closes to nothing;
            the premium costs less than its coupon every month, the bill's
            whole cost is its discount, the amortizing bond's carrying value
            falls with its slices.
         c. A REOPENED LINE (D16): one carrying value and one rate, between
            the two sales' own, closing as the one piece it is.
         d. DOLLAR PAPER keeps its books in dollars and shows them in D$ at
            the month's D$ - not the goods' struck rate (AN1): the expense
            does not move when the D$ does, the carrying value does, by the
            revaluation.
         e. A PLAYED CITY, month after month: the budget's interest is the
            cash coupons and the discount amortised, the amortisation is the
            bridge's not-cash row, and the bridge foots with it.
         f. A BUYBACK gains the carrying value less the price, not the face
            less it, and the gain reaches the next month's books through a
            save.
         g. THE BALANCE carries the paper at the carrying value; its fair
            value is a note, and not in the books.

       The pieces of a, b and c are built as the game builds them
       (DebtManager.add..., markIssued()) on a manager of their own and
       stepped by the month's own processAllDebts(); a scratch city is only
       the payer of their coupons. The cities of d to g are played.
       =================================================================== */

    /** How many things the books part asserted, for its report line. */
    static int booksAsserted = 0;

    /** One fact of the books, printed either way. */
    static void books(String what, boolean ok) {
        booksAsserted++;
        check(what, ok);
    }

    /** Two figures of the books that must agree to a tolerance, printed either way with the figures on a failure. */
    static void booksNear(String what, double actual, double expected, double tolerance) {
        booksAsserted++;
        boolean ok = Math.abs(actual - expected) <= tolerance;
        if (!ok) {
            fails++;
            System.out.printf("  %-62s FAIL  %,.9f, expected %,.9f (+/- %g)%n", what, actual, expected, tolerance);
        } else {
            System.out.printf("  %-62s OK%n", what);
        }
    }

    /**
     * A piece's months on a manager's books, stepped by the manager's own
     * processAllDebts() - the books, the accretion and the month's payments
     * in the game's order - with what each month left: {expense, coupon,
     * amortised, carrying at the close, carrying at the opening}, in local
     * money, and the worst gap between the carrying value and what the
     * payments still owed are worth at the effective rate, and between the
     * manager's totals and the piece's own figures (the piece is the only
     * one on its manager).
     */
    static final class Life {
        final DebtManager manager;
        final Game payer;
        final Debt piece;
        final java.util.List<double[]> rows = new java.util.ArrayList<>();
        int months;
        double sumExpense, sumCoupon, sumAmortised;
        double worstPvGap, worstTotalsGap;

        Life(DebtManager manager, Game payer, Debt piece) {
            this.manager = manager;
            this.payer = payer;
            this.piece = piece;
        }

        /** Steps n months, or to the piece's end when n is negative. */
        void step(int n) {
            for (int i = 0; (n < 0 || i < n) && manager.getDebt().contains(piece); i++) {
                double opening = piece.getCarryingValue();
                quietly(() -> manager.processAllDebts(payer));
                months++;
                double expense = piece.getLastInterestExpense(), coupon = piece.getLastCoupon();
                double amortised = piece.getLastAmortised(), closing = piece.getCarryingValue();
                rows.add(new double[] { expense, coupon, amortised, closing, opening });
                sumExpense += expense;
                sumCoupon += coupon;
                sumAmortised += amortised;
                worstTotalsGap = Math.max(worstTotalsGap, Math.max(Math.abs(manager.getInterestBooked() - expense),
                        Math.max(Math.abs(manager.getAmortisedBooked() - amortised),
                                Math.abs(manager.getCouponBooked() - coupon))));
                if (manager.getDebt().contains(piece)) {
                    worstPvGap = Math.max(worstPvGap, Math.abs(piece.carryingInCurrency()
                            - Debt.presentValue(piece.scheduleOwed(), piece.getEffectiveRate())));
                }
            }
        }

        /** The month's row, counted from 1. */
        double[] month(int m) { return rows.get(m - 1); }

        /** True when the carrying value closed every month from..to lower than it opened. */
        boolean falls(int from, int to) {
            for (int m = from; m <= to; m++) if (!(month(m)[3] < month(m)[4])) return false;
            return true;
        }

        /** ...and higher. */
        boolean rises(int from, int to) {
            for (int m = from; m <= to; m++) if (!(month(m)[3] > month(m)[4])) return false;
            return true;
        }
    }

    static void books() {
        System.out.println("\n--- 9. the city's paper on amortised cost (CD3) ---");
        Game payer = founded("treasury-books-payer");
        payer.setCashForTest(1e12);
        calmTenYear(payer);
        premiumBillAmortizing(payer);
        reopenedLine(payer);
        dollarPaper();
        playedCity();
        buyback();
        balance();
        System.out.printf("%n   the books part asserted %d things.%n", booksAsserted);
    }

    /**
     * g. The balance (spec-city-debt.md 5.4): the city's paper at face less
     * the unamortised discount - the carrying value - and, as a note, its
     * fair value, which a government discloses and does not book. THE FIXTURE
     * CAUSES BOTH: three pieces sold under par, so there is a discount to be
     * unamortised and a carrying value under the face, and the policy rate
     * moved after, so the market's value of them moves and the books' does not.
     */
    static void balance() {
        System.out.println("\n--- 9g. the balance: the paper at its carrying value, the fair value a note ---");
        Game city = founded("treasury-books-balance");
        press(city);
        quietly(() -> {
            city.handleTBillLogic(10_000 * PriceLevel.FACTOR, 6, 1000 * PriceLevel.FACTOR);
            city.handleMediumBondLogic(20_000 * PriceLevel.FACTOR, 10, 1000 * PriceLevel.FACTOR);
            city.handleLongBondLogic(30_000 * PriceLevel.FACTOR, 5, 1000 * PriceLevel.FACTOR);
        });
        for (int i = 0; i < 3; i++) press(city);
        DebtManager manager = city.getDebtManager();
        NationalAccounts na = city.getEconomyManager().getNationalAccounts();
        double sumCarrying = 0, sumFair = 0;
        boolean allUnder = true;
        for (Debt d : manager.getDebt()) {
            sumCarrying += d.getCarryingValue();
            sumFair += manager.marketValue(d);
            allUnder &= d.getCarryingValue() < d.getOustandingPrincipal();
        }
        books("fixture: a bill, an amortizing bond and a term bond on the books, each carried under its face",
                manager.getDebt().size() == 3 && allUnder);
        booksNear("the balance carries the city's paper at the sum of each piece's carrying value", manager.getCarryingValue(), sumCarrying, 1e-9);
        double discount = manager.getAllPrincipal() - manager.getCarryingValue();
        books("...so the paper's face less its carrying value is the discount not yet amortised, and there is some", discount > 1);
        double amortisedBefore = manager.getAmortisedBooked();
        press(city);
        booksNear("...and a month wears it off by what the month amortised (no piece repaid a slice in it)",
                manager.getAllPrincipal() - manager.getCarryingValue(), discount - manager.getAmortisedBooked(), 1e-6);
        books("fixture: the month amortised something, and the discount is still not gone",
                amortisedBefore > 0 && manager.getAllPrincipal() - manager.getCarryingValue() > 1);

        double fair = manager.getFairValue();
        double sumFairNow = 0;
        for (Debt d : manager.getDebt()) sumFairNow += manager.marketValue(d);
        booksNear("the fair value is the market's value of each piece, summed", fair, sumFairNow, 1e-9);
        books("fixture: and it is not the carrying value: the market and the books value the paper differently",
                Math.abs(fair - manager.getCarryingValue()) > 1);

        // Move the curve and nothing else: the dial, repriced as the buyback screen reprices it.
        double carryingBefore = manager.getCarryingValue(), interestBefore = manager.getInterestBooked();
        double balanceBefore = na.getBalance(), netBefore = city.getNetPosition();
        double[] eachBefore = new double[manager.getDebt().size()];
        for (int i = 0; i < eachBefore.length; i++) eachBefore[i] = manager.getDebt().get(i).getCarryingValue();
        manager.setPolicyRate(manager.getPolicyRate() + .04);
        city.quoteRepurchase(manager.getDebt().get(0));
        books("the fair value moved with the curve: dearer money, less for the paper", manager.getFairValue() < fair - 1);
        boolean eachSame = true;
        for (int i = 0; i < eachBefore.length; i++) eachSame &= manager.getDebt().get(i).getCarryingValue() == eachBefore[i];
        books("...and no piece's carrying value moved", eachSame);
        booksNear("...nor the carrying value on the balance", manager.getCarryingValue(), carryingBefore, 0);
        booksNear("...nor the month's interest on the books", manager.getInterestBooked(), interestBefore, 0);
        booksNear("...nor the budget's result", na.getBalance(), balanceBefore, 0);
        booksNear("...nor the city's net position, what its cash holds against what it owes", city.getNetPosition(), netBefore, 0);
    }

    /**
     * f. A buyback between two presses: the gain the screen quotes is the
     * piece's carrying value less the price - not its face less the price,
     * which is the gain only on paper carried at its face - it reaches the
     * next month's books as the gain on debt retired, the bridge foots, and
     * it comes back from a save taken between the buyback and the press.
     * THE FIXTURE CAUSES THE DIFFERENCE: a term bond and a bill, sold under
     * par and three months old, so the books carry each at less than its face.
     */
    static void buyback() {
        System.out.println("\n--- 9f. a buyback gains the carrying value less the price, through a save ---");
        Game city = founded("treasury-books-buyback");
        press(city);
        quietly(() -> {
            city.handleLongBondLogic(30_000 * PriceLevel.FACTOR, 5, 1000 * PriceLevel.FACTOR);
            city.handleTBillLogic(10_000 * PriceLevel.FACTOR, 12, 1000 * PriceLevel.FACTOR);
        });
        for (int i = 0; i < 3; i++) press(city);
        Debt bond = null, bill = null;
        for (Debt d : city.getDebtManager().getDebt()) {
            if (d instanceof LongTermBond) bond = d;
            if (d instanceof ShortTermTBill) bill = d;
        }
        books("fixture: the term bond and the bill are on the books, three months old", bond != null && bill != null);
        double face = bond.getOustandingPrincipal(), carrying = bond.getCarryingValue();
        double price = city.quoteRepurchase(bond);
        double gain = city.repurchaseGain(bond);
        System.out.printf("   the bond: face %,.2fk, carried at %,.2fk, bought back for %,.2fk; a gain of %,.2fk on the books, %,.2fk on its face%n",
                face, carrying, price, gain, face - price);
        books("fixture: the bond is carried under its face, sold away from par: the face and the carrying value differ, and the gain is a gain", face - carrying > 1 && Math.abs(gain) > 1);
        booksNear("the gain the screen quotes is the carrying value less the price", gain, carrying - price, 1e-9);
        books("...and not the face less the price, which differs from it by the unamortised discount",
                Math.abs(gain - (face - price)) > 1 && Math.abs((face - price) - gain - (face - carrying)) < 1e-9);

        double billCarrying = bill.getCarryingValue(), billFace = bill.getOustandingPrincipal();
        double billPrice = city.quoteRepurchase(bill);
        double billGain = city.repurchaseGain(bill);
        books("the bill, sold at a discount, is no different: its gain is its carrying value less its price too",
                billFace - billCarrying > 1 && Math.abs(billGain - (billCarrying - billPrice)) < 1e-9);

        double paid = city.repurchaseDebt(bond);
        booksNear("the treasury paid the price the screen quoted", paid, price, 1e-9);
        books("fixture: the bond is off the books and the bill is not", !city.getDebtManager().getDebt().contains(bond)
                && city.getDebtManager().getDebt().contains(bill));

        // A save between the buyback and the press: the gain is pending, and has to come back with the city.
        city.saveGame(2);
        Game back = new Game(city.getGameFiles());
        back.loadGame(2);
        press(city);
        press(back);
        for (Game g : new Game[] { city, back }) {
            String who = g == city ? "the live city" : "the city reloaded between the buyback and the press";
            NationalAccounts na = g.getEconomyManager().getNationalAccounts();
            booksNear(who + ": the next month's gain on debt retired is the gain the screen quoted", na.getRetiredGain(), gain, 1e-9);
            booksNear("...the budget's result carries it, below the operating lines: the totals do not",
                    na.getBalance() - (na.getTotalRevenue() - na.getTotalExpenses()), na.getRetiredGain(), 1e-9);
            booksNear("...the bridge's not-cash row takes it out again, with the discount amortised, since the price was the cash",
                    g.getTreasuryNotCash(), na.getInterestNotCash() - na.getRetiredGain(), 1e-9);
            double journal = 0;
            for (TreasuryJournal.Entry e : g.getTreasuryJournal()) journal += e.amount();
            booksNear("...and the bridge foots with the gain in it", g.getTreasurySurplus() + g.getTreasuryNotCash() + g.getTreasuryRaised()
                    - g.getTreasuryRepaid() + journal + g.getTreasuryResidual(), g.getTreasuryChange(), MoneyAudit.tolerance(TOLERANCE, treasurySize(g)));
            booksNear("...the journal names the price paid, not the gain", amount(g.getTreasuryJournal(), "Bought back a bond"), -price, 1e-9);
        }
        booksNear("the reloaded city's whole month is the live city's, in the gain and in the bridge's not-cash row", back.getTreasuryNotCash(),
                city.getTreasuryNotCash(), 1e-6);
        press(city);
        booksNear("the month after, the gain is not counted again", city.getEconomyManager().getNationalAccounts().getRetiredGain(), 0, 1e-9);
    }

    /**
     * e. A played city, 30 months, selling paper under par all the way (a
     * bill, an amortizing bond and a term bond to begin with, a bill every
     * half-year after): every month the budget's interest is the cash
     * coupons and the discount amortised, the amortisation is the manager's,
     * it is the bridge's not-cash row, and the bridge foots with it.
     */
    static void playedCity() {
        System.out.println("\n--- 9e. a played city, 30 months of paper sold under par: the interest, the not-cash row, the bridge ---");
        Game city = founded("treasury-books-played");
        press(city);
        quietly(() -> {
            city.handleTBillLogic(10_000 * PriceLevel.FACTOR, 6, 1000 * PriceLevel.FACTOR);
            city.handleMediumBondLogic(20_000 * PriceLevel.FACTOR, 10, 1000 * PriceLevel.FACTOR);
            city.handleLongBondLogic(30_000 * PriceLevel.FACTOR, 5, 1000 * PriceLevel.FACTOR);
        });
        int under = 0;
        for (Debt d : city.getDebtManager().getDebt()) if (d.getCarryingValue() < d.getOustandingPrincipal()) under++;
        books("fixture: a bill, an amortizing bond and a term bond, all sold under par", city.getDebtManager().getDebt().size() == 3 && under == 3);
        NationalAccounts na = city.getEconomyManager().getNationalAccounts();
        DebtManager manager = city.getDebtManager();
        double worstSplit = 0, worstManager = 0, worstRow = 0, worstBridge = 0, worstTiming = 0, biggestRest = 0;
        double sumNotCash = 0, bankShareBefore = 0;
        int monthsAmortising = 0;
        for (int i = 0; i < 30; i++) {
            if (i % 6 == 5) quietly(() -> city.handleTBillLogic(10_000 * PriceLevel.FACTOR, 6, 1000 * PriceLevel.FACTOR));
            press(city);
            int m = city.getMonth();
            worstSplit = Math.max(worstSplit, Math.abs(na.getInterestExpense() - (na.getInterestPaidInCash() + na.getInterestNotCash())));
            worstManager = Math.max(worstManager, Math.abs(na.getInterestNotCash() - manager.getAmortisedBooked()));
            worstRow = Math.max(worstRow, Math.abs(city.getTreasuryNotCash() - (na.getInterestNotCash() - na.getRetiredGain())));
            double journal = 0;
            for (TreasuryJournal.Entry e : city.getTreasuryJournal()) journal += e.amount();
            worstBridge = Math.max(worstBridge, Math.abs(city.getTreasurySurplus() + city.getTreasuryNotCash()
                    + city.getTreasuryRaised() - city.getTreasuryRepaid() + journal + city.getTreasuryResidual()
                    - city.getTreasuryChange()) / Math.max(1, treasurySize(city)));
            // What the residual is, every month: the coupon timing and nothing else. The books charge the coupon in the month
            // it falls due and the cash pays the bank its share the month after (the existing section 6 measures it in the
            // issue month), so the residual is the change in the bank's share. The amortisation, which is no cash, is the
            // bridge's own row and leaves nothing in it.
            double bankShare = na.getInterestPaidInCash() - city.getCouponsToHouseholds() - city.getCouponsToFirms()
                    - city.getCouponsToWorld() - city.getCentralBank().getPaperCoupons();
            worstTiming = Math.max(worstTiming, Math.abs(city.getTreasuryResidual() - (bankShare - bankShareBefore)));
            bankShareBefore = bankShare;
            biggestRest = Math.max(biggestRest, Math.abs(city.getTreasuryResidual()));
            sumNotCash += na.getInterestNotCash();
            if (na.getInterestNotCash() > 0) monthsAmortising++;
        }
        books("fixture: the discount wore off in every month of the 30", monthsAmortising == 30 && sumNotCash > 0);
        booksNear("every month the budget's interest is the cash coupons and the discount amortised", worstSplit, 0, 1e-6);
        booksNear("...the discount amortised is the manager's, month by month", worstManager, 0, 1e-6);
        booksNear("...and the bridge's not-cash row is the budget's amortisation less the gain on debt retired", worstRow, 0, 1e-6);
        booksNear("...and the bridge foots with the not-cash row in it (the part of a billion of the treasury's size)", worstBridge, 0, 1e-9);
        booksNear("...and what the bridge leaves over is the bank's coupon timing and nothing else, every month: the amortisation left none", worstTiming, 0, MoneyAudit.tolerance(TOLERANCE, treasurySize(city)));
        System.out.printf("   %,.2fk of discount amortised over the 30 months; the bridge left over at most %,.4fk, a month's coupon timing%n", sumNotCash, biggestRest);
    }

    /** The one piece of paper a city owes, or null when it owes none or several. */
    static Debt onlyPiece(Game g) {
        return g.getDebtManager().getDebt().size() == 1 ? g.getDebtManager().getDebt().get(0) : null;
    }

    /**
     * d. Dollar paper (spec-city-debt.md 5, and the study's currency note): the
     * books are kept in dollars - the carrying value, the expense, the
     * amortisation - and read in D$ at the rate the paper is valued at, which
     * is the month's D$ (DebtManager.setExchangeRate(foreign.getRate())), not
     * the D$ the goods are struck at (EconomyManager, THE D$ THE GOODS ARE
     * STRUCK AT, AN1), which follows it at a lag. THE FIXTURE CAUSES BOTH:
     * two twin cities pin the D$ at the same rate and each borrows the same
     * dollar bond; one then has its D$ moved by half, and the goods' struck
     * rate is left behind both D$s by the pin itself. Twins, because the
     * claim is that the dollar books are THE SAME wherever the D$ is.
     */
    static void dollarPaper() {
        System.out.println("\n--- 9d. dollar paper: the books in dollars, read at the month's D$ and not the struck rate ---");
        double r0 = 1.25, r1 = r0 * 1.5;
        Game still = founded("treasury-books-usd-still"), moved = founded("treasury-books-usd-moved");
        Game[] twins = { still, moved };
        for (Game g : twins) {
            press(g);
            g.getForeignAccounts().pinRate(r0);
            press(g);
        }
        books("fixture: the D$ is pinned at the same rate in both cities, and the window abroad is open in both",
                still.getForeignAccounts().getRate() == r0 && moved.getForeignAccounts().getRate() == r0
                        && still.foreignWindowOpen() && moved.foreignWindowOpen());
        String[] said = new String[2];
        for (int i = 0; i < 2; i++) {
            Game g = twins[i];
            java.util.concurrent.atomic.AtomicReference<String> r = new java.util.concurrent.atomic.AtomicReference<>();
            quietly(() -> r.set(g.handleForeignLogic("Term", 20_000 * PriceLevel.FACTOR, 5, 100 * PriceLevel.FACTOR, false)));
            said[i] = r.get();
        }
        Debt a = onlyPiece(still), b = onlyPiece(moved);
        books("fixture: each city borrowed the one five-year dollar bond", a != null && b != null && a.isForeign() && b.isForeign()
                && said[0].startsWith("Issued abroad") && said[1].startsWith("Issued abroad"));
        books("fixture: the same bond in both, sold away from par, so there is a discount to amortise",
                a.faceInCurrency() == b.faceInCurrency() && a.carryingInCurrency() == b.carryingInCurrency()
                        && Math.abs(a.faceInCurrency() - a.carryingInCurrency()) > 1);
        System.out.printf("   US$%,.2f of face raised US$%,.2f; effective %.4f%%, coupon %.4f%%%n", a.faceInCurrency(),
                a.carryingInCurrency(), a.getEffectiveRate() * 100, ((LongTermBond) a).couponRate() * 100);

        double usdCarriedAtMove = b.carryingInCurrency(), localCarriedAtMove = b.getCarryingValue();
        // The D$ moves as the month's reprice moves it, and the debt is told at once with the stock of dollars
        // owed (Game, the line after repriceCurrency()): the paper is valued at the rate the next month pays at.
        moved.getForeignAccounts().pinRate(r1);
        moved.getDebtManager().setExchangeRate(r1);
        moved.getForeignAccounts().takeForeignDebt(moved.getDebtManager().getForeignPrincipalUsd(), r1);
        books("fixture: then the D$ moves by half in one city and stays in the other, and the debt is told",
                still.getForeignAccounts().getRate() == r0 && moved.getForeignAccounts().getRate() == r1
                        && b.getExchangeRate() == r1 && a.getExchangeRate() == r0);
        booksNear("the move left the dollar books alone: the carrying value in dollars is what it was", b.carryingInCurrency(), usdCarriedAtMove, 0);
        booksNear("...and moved the carrying value in D$ by the revaluation, in the ratio of the two D$s", b.getCarryingValue(), localCarriedAtMove * r1 / r0, 1e-9);
        double worstExpenseGap = 0, worstCarryGap = 0, worstRecurrence = 0, worstRead = 0, worstRatio = 0;
        double nearestStruck = Double.MAX_VALUE, worstManager = 0;
        for (int month = 1; month <= 14; month++) {
            double[] payment = { a.scheduleOwed()[0], b.scheduleOwed()[0] };
            double[] before = { a.carryingInCurrency(), b.carryingInCurrency() };
            press(still);
            press(moved);
            Debt[] pieces = { a, b };
            for (int i = 0; i < 2; i++) {
                Game g = twins[i];
                Debt d = pieces[i];
                double rate = g.getForeignAccounts().getRate();
                // The books in dollars follow the carrying recurrence alone, whatever the D$ did...
                worstRecurrence = Math.max(worstRecurrence,
                        Math.abs(d.carryingInCurrency() - (before[i] + d.lastExpenseOwn - payment[i])));
                // ...and are read in D$ at the month's D$.
                worstRead = Math.max(worstRead, Math.max(
                        Math.abs(d.getCarryingValue() - d.carryingInCurrency() * rate),
                        Math.max(Math.abs(d.getLastInterestExpense() - d.lastExpenseOwn * rate),
                                Math.abs(d.getExchangeRate() - rate))));
                worstManager = Math.max(worstManager, Math.abs(g.getDebtManager().getInterestBooked() - d.getLastInterestExpense()));
                nearestStruck = Math.min(nearestStruck, Math.abs(g.getEconomyManager().getStruckRate() - rate));
            }
            worstExpenseGap = Math.max(worstExpenseGap, Math.abs(a.lastExpenseOwn - b.lastExpenseOwn));
            worstCarryGap = Math.max(worstCarryGap, Math.abs(a.carryingInCurrency() - b.carryingInCurrency()));
            worstRatio = Math.max(worstRatio, Math.abs(b.getCarryingValue() / a.getCarryingValue() - r1 / r0));
        }
        books("fixture: the goods' struck rate stayed away from the D$ in both cities, every month", nearestStruck > 1e-3);
        booksNear("the expense in dollars is the same wherever the D$ is: the weaker D$ moved none of it", worstExpenseGap, 0, 1e-9);
        booksNear("...and so is the carrying value in dollars", worstCarryGap, 0, 1e-9);
        booksNear("the dollar books follow the carrying recurrence alone: carrying + expense - payment, every month", worstRecurrence, 0, 1e-9);
        booksNear("the D$ books are the dollars read at the month's D$ (the carrying value, the expense, the rate the paper is valued at)",
                worstRead, 0, 1e-9);
        booksNear("...so the D$ carrying value moved by the revaluation, in the ratio of the two D$s, every month", worstRatio, 0, 1e-9);
        double rateNow = moved.getForeignAccounts().getRate(), struckNow = moved.getEconomyManager().getStruckRate();
        books("...at the D$ and not at the rate the goods are struck at, which would read it differently",
                Math.abs(b.getCarryingValue() - b.carryingInCurrency() * struckNow) > 1
                        && Math.abs(b.getCarryingValue() - b.carryingInCurrency() * rateNow) < 1e-6);
        booksNear("the manager's interest booked for the month is the piece's, in D$", worstManager, 0, 1e-9);
    }

    /** a. The study's calm ten-year (spec-city-debt.md 5.1): D$300M of 3.5% sold at 99.148 for D$297.4M, effective 3.602%. Units are D$ thousands. */
    static void calmTenYear(Game payer) {
        System.out.println("\n--- 9a. the calm ten-year, on the study's table ---");
        DebtManager manager = new DebtManager();
        double face = 300_000, price = .99148 * face;
        LongTermBond bond = (LongTermBond) manager.addLongTermBond(face, 120, 0, .035);
        bond.markIssued(price, .036);
        books("fixture: it sold under par, D$297.4M raised of D$300M", price < face && Math.abs(price - 297_444) < 1e-6);
        booksNear("the books open at what the sale raised", bond.getCarryingValue(), price, 1e-9);
        booksNear("its effective rate is the yield at which the payments it owes are worth what was raised",
                Debt.presentValue(bond.scheduleOwed(), bond.getEffectiveRate()), price, 1e-6);
        booksNear("...and it is the study's 3.602%", bond.getEffectiveRate(), .03602, 5e-6);
        books("...dearer than the coupon it prints: a bond sold under par costs more than its coupon",
                bond.getEffectiveRate() > bond.couponRate());
        double coupon = bond.getMonthlyInterestExpense();

        Life life = new Life(manager, payer, bond);
        life.step(1);
        booksNear("month 1 costs the study's D$893k", life.month(1)[0], 893, 1);
        booksNear("...of which the coupon, D$875k", life.month(1)[1], 875, 1e-9);
        booksNear("...the coupon the piece owed, to the cent", life.month(1)[1], coupon, 1e-9);
        booksNear("...and D$18k is the discount wearing off", life.month(1)[2], 18, 1);
        life.step(23);
        booksNear("month 24 costs the study's D$894k", life.month(24)[0], 894, 1);
        booksNear("...and is carried at the study's D$297.9M", life.month(24)[3], 297_900, 50);
        life.step(36);
        booksNear("month 60 costs the study's D$896k", life.month(60)[0], 896, 1);
        booksNear("...and is carried at the study's D$298.6M", life.month(60)[3], 298_600, 50);
        life.step(59);
        booksNear("month 119 costs the study's D$900k", life.month(119)[0], 900, 1);
        booksNear("...and is carried at the study's D$300.0M, the face repaid the next month", life.month(119)[3], 300_000, 50);
        double beforeLast = life.month(119)[3];
        booksNear("just before its last payment it is carried at what that payment is worth", beforeLast,
                Debt.presentValue(new double[] { face + coupon }, bond.getEffectiveRate()), 1e-6);
        books("...within a coupon of the face", Math.abs(beforeLast - face) <= coupon);
        life.step(-1);
        books("it ran its 120 months and came off the books", life.months == 120 && !manager.getDebt().contains(bond));
        booksNear("after the last payment nothing is carried", bond.carryingInCurrency(), 0, 0);
        booksNear("over its life the expenses are the coupons and the discount: sum of expenses = sum of coupons + (face - proceeds)",
                life.sumExpense, life.sumCoupon + (face - price), 1e-6);
        booksNear("...the discount wore off in full: the amortised sum to face less proceeds", life.sumAmortised, face - price, 1e-6);
        booksNear("every month the carrying value was what the payments still owed were worth at the effective rate", life.worstPvGap, 0, 1e-6);
        booksNear("...and the manager's month totals were the piece's, every month", life.worstTotalsGap, 0, 1e-9);
        books("the carrying value rose every month to the last, as the discount wore off", life.rises(1, 119));
    }

    /** b. A premium, a bill and an amortizing bond: each closes; the premium's amortised is below nothing, the bill's whole cost its discount, the serial's carrying value falls with its slices. */
    static void premiumBillAmortizing(Game payer) {
        System.out.println("\n--- 9b. a premium, a bill and an amortizing bond ---");

        DebtManager premiums = new DebtManager();
        double pFace = 100_000, pPrice = 104_000;
        LongTermBond dear = (LongTermBond) premiums.addLongTermBond(pFace, 60, 0, .06);
        dear.markIssued(pPrice, .045);
        books("fixture: a 6% bond sold over par, a coupon over the day's yield", pPrice > pFace && dear.getCarryingValue() > pFace);
        books("its effective rate is under its coupon: a premium costs the city less than it pays", dear.getEffectiveRate() < dear.couponRate());
        Life dl = new Life(premiums, payer, dear);
        dl.step(-1);
        books("it ran its 60 months", dl.months == 60 && !premiums.getDebt().contains(dear));
        boolean belowNothing = true;
        for (double[] row : dl.rows) if (!(row[2] < 0 && row[0] < row[1])) belowNothing = false;
        books("every month its amortised is below nothing: the expense is under the coupon", belowNothing);
        books("...and the carrying value fell every month, from over par toward the face", dl.falls(1, 59));
        booksNear("over its life the expenses are the coupons less the premium: sum of expenses = sum of coupons + (face - proceeds)",
                dl.sumExpense, dl.sumCoupon + (pFace - pPrice), 1e-6);
        books("...which is less than the coupons it paid", dl.sumExpense < dl.sumCoupon);
        booksNear("it closes to nothing", dear.carryingInCurrency(), 0, 0);
        booksNear("every month its carrying value was what the payments still owed were worth", dl.worstPvGap, 0, 1e-6);

        DebtManager bills = new DebtManager();
        double bFace = 50_000, bPrice = 49_000;
        ShortTermTBill bill = (ShortTermTBill) bills.addShortTermTBill(bFace, 6, 0);
        bill.markIssued(bPrice, .03);
        books("fixture: a six-month bill that pays no coupon and sold under its face",
                bill.getMonthlyInterestExpense() == 0 && bPrice < bFace);
        Life bl = new Life(bills, payer, bill);
        bl.step(1);
        books("a bill is not free money: its first month costs interest although it pays no coupon",
                bl.month(1)[0] > 0 && bl.month(1)[1] == 0);
        bl.step(-1);
        books("it ran its 6 months", bl.months == 6 && !bills.getDebt().contains(bill));
        booksNear("its whole cost is its discount: the sum of expenses is face less proceeds", bl.sumExpense, bFace - bPrice, 1e-6);
        booksNear("...and with no coupon every month's expense is amortised", bl.sumAmortised, bl.sumExpense, 1e-9);
        books("...the carrying value rose every month toward the face", bl.rises(1, 5));
        booksNear("it closes to nothing", bill.carryingInCurrency(), 0, 0);
        booksNear("every month its carrying value was what the payments still owed were worth", bl.worstPvGap, 0, 1e-6);

        DebtManager serials = new DebtManager();
        double sFace = 120_000, sPrice = 118_800;
        MediumTermBond serial = (MediumTermBond) serials.addMediumTermBond(sFace, 60, 0, .04);
        serial.markIssued(sPrice, .042);
        int slices = serial.getSlicesRemaining();
        double slice = serial.getPrincipalPerSlice();
        books("fixture: a five-year amortizing bond of five yearly slices, sold under par",
                slices == 5 && slice > 0 && sPrice < sFace);
        Life sl = new Life(serials, payer, serial);
        sl.step(-1);
        books("it ran its 60 months", sl.months == 60 && !serials.getDebt().contains(serial));
        boolean fallsWithSlice = true, risesBetween = true;
        double worstSliceGap = 0;
        for (int m = 1; m <= 59; m++) {
            boolean sliceMonth = m % 12 == 0;
            double[] row = sl.month(m);
            if (sliceMonth) {
                fallsWithSlice &= row[3] < row[4];
                worstSliceGap = Math.max(worstSliceGap, Math.abs((row[4] - row[3]) - (slice - row[2])));
            } else {
                risesBetween &= row[3] > row[4];
            }
        }
        books("its carrying value falls in each month a slice is repaid", fallsWithSlice);
        booksNear("...by the slice less what the month amortised", worstSliceGap, 0, 1e-6);
        books("...and rises in every month between, as the discount wears off", risesBetween);
        booksNear("over its life the expenses are the coupons and the discount: sum of expenses = sum of coupons + (face - proceeds)",
                sl.sumExpense, sl.sumCoupon + (sFace - sPrice), 1e-6);
        booksNear("it closes to nothing", serial.carryingInCurrency(), 0, 0);
        booksNear("every month its carrying value was what the payments still owed were worth", sl.worstPvGap, 0, 1e-6);
    }

    /** c. A reopened line (D16): one carrying value, one blended rate, closing as the one piece. */
    static void reopenedLine(Game payer) {
        System.out.println("\n--- 9c. a reopened line ---");
        DebtManager ledger = new DebtManager();
        double face1 = 200_000, price1 = 196_000, face2 = 100_000, price2 = 103_000;
        LongTermBond line = (LongTermBond) ledger.addLongTermBond(face1, 120, 0, .04);
        line.markIssued(price1, .042);
        double rate1 = line.getEffectiveRate();
        Life life = new Life(ledger, payer, line);
        life.step(6);
        double carriedBefore = line.carryingInCurrency();
        // The second sale on its own: the line's coupon, the months it has left, its own face and what it raised.
        LongTermBond tranche = new LongTermBond(face2, line.getRemainingMonths(), 0, line.couponRate());
        double rate2 = Debt.effectiveRateOf(tranche.scheduleOwed(), price2);
        books("fixture: the first sale was under par and the second over it, so the two sales' own rates differ",
                rate1 > line.couponRate() && rate2 < line.couponRate());

        line.reopen(face2, price2, .035);
        double blended = line.getEffectiveRate();
        booksNear("the carrying value takes in what the second sale raised", line.carryingInCurrency(), carriedBefore + price2, 1e-9);
        booksNear("the rate is solved again on the whole remaining schedule at the new face, against the old carrying value and the new proceeds",
                blended, Debt.effectiveRateOf(line.scheduleOwed(), carriedBefore + price2), 1e-12);
        booksNear("...and it is the yield at which that schedule is worth the carrying value",
                Debt.presentValue(line.scheduleOwed(), blended), line.carryingInCurrency(), 1e-6);
        books("...between the two sales' own rates", blended > Math.min(rate1, rate2) && blended < Math.max(rate1, rate2));
        life.step(-1);
        books("the line ran its 120 months as one piece", life.months == 120 && !ledger.getDebt().contains(line));
        booksNear("it closes to nothing", line.carryingInCurrency(), 0, 0);
        booksNear("over its life the expenses are the coupons and the discount of BOTH sales: sum of expenses = sum of coupons + (total face - total proceeds)",
                life.sumExpense, life.sumCoupon + (face1 + face2 - price1 - price2), 1e-6);
        booksNear("every month, before and after the reopening, its carrying value was what the payments still owed were worth",
                life.worstPvGap, 0, 1e-6);

        // The central bank's add-on rides a sale and takes its price (Debt.addOnForCentralBank()).
        DebtManager rides = new DebtManager();
        LongTermBond sold = (LongTermBond) rides.addLongTermBond(face1, 120, 0, .04);
        sold.markIssued(price1, .042);
        double addOn = 50_000;
        sold.addOnForCentralBank(addOn);
        booksNear("an add-on for the central bank is carried at the price of the sale it rides: its face at that price",
                sold.carryingInCurrency(), price1 + addOn * price1 / face1, 1e-6);
        booksNear("...and the rate is solved again on the new face",
                Debt.presentValue(sold.scheduleOwed(), sold.getEffectiveRate()), sold.carryingInCurrency(), 1e-6);
    }
}
