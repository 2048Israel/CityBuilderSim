package ham.citybuildersim;

import java.io.OutputStream;
import java.io.PrintStream;

/**
 * Proves the city's fund, the bank's rescue for its shares, the preferred a standing bank asks for, and the Insane founding (0.7.14). Not part of the game.
 *
 * WHY THIS EXISTS. Until 0.7.14 the city rescued its bank with a gift - capital
 * for no shares, the owners keeping theirs, the hole "absorbed from outside"
 * by creditors who were the central bank's window - and could buy nothing of
 * its own city's companies. Jerus: "City takes the shares", "Treasury setting,
 * auto", "Preferred shares", "Rule plus your hand", "New issues only",
 * "Central bank advances it", a dial "default 0, max 300%" of "the year's
 * surplus", "Home only", and an Insane start: "0 cash, 0 vault, and a 20y bond
 * 3% for the initial land cost". Each is a rule with a source, and each is a
 * fixture here that causes the condition rather than waiting for a run to.
 *
 * What it has to prove, a section each:
 *
 *   1. A failed bank, automatic: resolved the month it fails - every share
 *      the city's, taken from the households, the world and the fund's own
 *      market book; the city paid the hole and the capital to reopen, from
 *      its cash first and the rest advanced by the central bank past its
 *      ceiling; the bank open again the same month; nothing from outside the
 *      city, the world's loss a valuation; the audit closes. Twelve banks
 *      frozen on holes in the trillions are each resolved once, and open.
 *   2. On the button: frozen, carrying its hole, until pressed - then the same.
 *   3. Dilution: the bank's new shares go to others, the city's stake falls,
 *      and the fund never takes a new issue (the book passes it over).
 *   4. The preferred, TARP's terms: sized within 1-3% of risk-weighted
 *      assets, 3% and the rest left to its own share issues when that does
 *      not reach its target; 5%, then 9% from the fifth anniversary; arrears
 *      block the common dividend, and nothing is paid under the target; no
 *      buybacks and no rise in the common dividend a share for three years;
 *      warrants struck at last month's price, exercised at expiry if still
 *      out and in the money; cancelled at a failure.
 *   5. Repaid at its third anniversary (Jerus: "Sell new shares to repay"):
 *      whole, at par with its unpaid dividends, from the bank's capital over
 *      its target and then an offering of new common to the public - none
 *      to the city, whose stake falls by exactly the dilution; under its
 *      target it is repaid all the same and its equity ends where it was;
 *      the warrants bought back at their Black-Scholes value after the last
 *      block; the equity's parts move by exactly those causes; an offering
 *      half taken up pays half and the rest the next month; through a save;
 *      a failed bank repays nothing.
 *   6. The offer: raised at the month's end, in the inbox; declined, asked
 *      again a quarter later; a pending offer survives a save.
 *   7. The dial: 0, 100% and 300% of a year's surplus; the one-month floor; a
 *      deficit year saves nothing; the surplus used once with the rollover,
 *      the dial's share first.
 *   8. The rule: 70/30, the 10% limit, the rebalancing band, cash that
 *      cannot be placed waits, and a holding over 10% is asked down to the
 *      limit and no further; since 0.7.48 (C3) its bid stands at the desk's
 *      ask.
 *  8b. The city's mark (0.7.48, C4): a holding whose quote is a last trade
 *      older than Exchange.STALE_MARK_MONTHS is marked at fair value; one
 *      whose book has a bid and an ask resting is marked at that quote
 *      however old the last trade (EM2); trading reads the quote.
 *   9. The transfer at the default withdrawal, Norway's 3% a year, from cash
 *      only.
 *  9b. The withdrawal dial (0.7.48, C1; Jerus: "even 0 or 10% a month"): at
 *      the default it is the transfer to the bit; whole steps from nothing
 *      to MAX_WITHDRAWAL_STEPS; at nothing it pays and sells nothing; over
 *      the default what the cash cannot cover is sold from the market book
 *      at the step, pro rata - since 0.7.102 asked at the desk's bid (A21),
 *      where at fair value nobody bid - and paid at the next month's top, it
 *      buys nothing, and the rescue book is never sold; at or under the
 *      default a short is not paid.
 *  9c. The idle cash (RB1; Jerus, 2026-11-02, "Sell the excess"): the cash past
 *      the room its caps leave is the budget's, a 24th of it a month
 *      (IDLE_TRANSFER_SHARE), or the dial's share if that is more, and nothing
 *      at a dial of nothing: the figure on numbers written by hand, the due on
 *      the constants, a city paid in past its rooms, through a save.
 *  9f. The value after last month's toRaise (RB2): the city, each preview dial and settlement strike dueAt() on the same reduced value.
 *  10. The hand: its orders at fair value, or at a price the player names,
 *      and one cancelled before the step (0.7.39); pay-in and draw-out off
 *      the surplus.
 *  11. Every piece round-trips through a save; an older save loads empty.
 *  12. Insane: nothing in the treasury or the vault; one dollar bond abroad at
 *      3% for twenty years at the land's value - since 0.7.106 the plots its
 *      centre holds, as the land office charges ground, the founding
 *      screen's figure for its world; a day-0 city is quoted both
 *      of the build screen's offers, and the build screen and the land office
 *      ask for funding at D$0; borrowed, it runs and its audit closes.
 *  13. Insane, never borrowing (0.7.15, Jerus: "Play runs on advances"): at
 *      day 0 its ceiling is nothing, so a purchase and a discretionary line
 *      are refused and a promise is paid past it; the time skip runs it a
 *      year, the audit closing every month; month one pays the land bond's
 *      coupon from nothing and month two's settle advances the whole
 *      shortfall; nothing discretionary is spent past the room it had; and
 *      what it owes the central bank at the end is printed.
 *
 * Every city here plays with the owner line off (BO1-S, ShortSellingCheck.lineOff): the fund buys
 * the households' shares, and in this harness's town of nine adults, under OwnerHousehold.OWNER_ADULT_SHARE,
 * no company lists and no household holds one. The line's own claims are OwnerCheck's.
 *
 * THE CITY EVERY SECTION STARTS FROM (FS13, 2026-11-20; PK1). main() founds a town of 6 Gravel Roads, 300 Houses, 6 Convenience Stores, 2 Industrial
 * Bakeries, 4 Construction Depots and a Coal Power Plant, and builds it a Commercial Bank at the founding with the rest: the town builds none of its own
 * (its one branch is the investor's, BusinessInvestment.planBank(), when the branch is wanted and staffable), so the standing bank and its owners - the
 * households first, the world for the rest, Game.capitaliseBank() - are the fixture's. It plays FOUNDING_MONTHS and saves, and every section copies the
 * save. The count of months is a stage of the founding, not a month picked because the town's path passed at it (WG2's 73 did, and 74 alone of 74-80).
 *
 * WHAT SECTIONS 8, 9b AND 9e CAUSE (FS13, 2026-11-20; PK1). 8: the desk's inventory is handed to the world so the rule's bids rest (emptyTheDesk()), and the households
 * are handed the 15% of a company the band's fixtures take (handTheHouseholds()). 9b: the bank's capital is raised until the desk's bid is every share of both
 * companies the fund holds that is not its own (giveTheDeskRoom()), and the twin at the default has its bank under its target, paying no dividend into the fund's
 * cash. 9e: the world bids fair value for what the fund asks of the company, every month. The laws are unmoved; none of these reads what the town's path left.
 *
 * @author Jerus
 */
public class FundCheck {

    static int fails = 0;
    static PrintStream out;
    static PrintStream quiet;

    static void check(String label, boolean ok) {
        if (!ok) fails++;
        out.printf("%-96s %s%n", label, ok ? "OK" : "FAIL");
    }

    static void close(String label, double actual, double expected, double tol) {
        boolean ok = Math.abs(actual - expected) <= tol;
        if (!ok) {
            fails++;
            out.printf("%-96s FAIL  %,.6f != %,.6f%n", label, actual, expected);
        } else {
            out.printf("%-96s OK%n", label);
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

    /** One month, pressed, and whether its audit closed: the playtest's own test (LongPlaytest.audit()). */
    static boolean play(Game g) {
        quietly(g::toggleNextMonth);
        MoneyAudit.Result r = g.getLastMoneyAudit();
        return Math.abs(r.residual) <= MoneyAudit.CENT || r.relative() <= 1e-7;
    }

    static GameFiles files;

    /** The months the fixture town is played before it is saved: a stage of the founding, never a month picked because the town's path passes at it (PK1). */
    static final int FOUNDING_MONTHS = 72;

    /** What the founding's order for the bank answered: the fixture fails if it was not a built bank. */
    static Game.BuildResult bankBuilt;

    /** A copy of the fixture city, loaded from its save: every scenario starts from the same city. */
    static Game copy() {
        Game g = ShortSellingCheck.lineOff(new Game(files));
        g.holdCausesOfDeathOff();   // R0b call 7: as the city (main()); the hold is not saved
        quietly(() -> g.loadGameSave(1));
        return g;
    }

    /** Takes the bank to `equity` by losing money between two presses - a loss nobody is paid for, which the next strike does not see. */
    static void takeEquityTo(Bank bank, double equity) {
        bank.setCash(bank.getCash() - (bank.equity() - equity));
    }

    /**
     * ...TO A LEVEL OF ITS OWN MEASURE, AS THE MOVE LEAVES IT - RE-CAUSED
     * (0.7.19). The loss is taken out of the bank's cash, and cash is in the
     * leverage ratio's exposure (Bank.exposure()): where that minimum binds,
     * taking the bank to 95% of its minimum lowers the minimum with it, and
     * the bank can end over the new one - equity $561k against a minimum of
     * $436k, measured, in this town's month 73. It binds here since 0.7.19:
     * the bank gathers all its customers' deposits (Bank, THE DEPOSITS ARE
     * NOT CAPPED BY BRANCHES), and the town's risk-weighted assets came to
     * $5,454k against $8,047k at 0.7.18, so the leverage measure ($591k)
     * took over from the risk-weighted one ($644k then). So every fixture
     * that takes the bank to a multiple of its own minimum or target takes it
     * there as the move leaves them: again and again until it stands still -
     * the measure moves by a few percent of what the cash does, so it closes
     * in a handful of steps. The levels, and every assertion on them, are as
     * they were.
     */
    static void takeEquityToOwn(Bank bank, java.util.function.ToDoubleFunction<Bank> level) {
        for (int i = 0; i < 500; i++) {
            double want = level.applyAsDouble(bank);
            if (Math.abs(bank.equity() - want) <= 1e-12 * Math.max(1, Math.abs(want))) return;
            takeEquityTo(bank, want);
        }
        throw new IllegalStateException("fixture: the bank's equity did not settle at its own level");
    }

    public static void main(String[] args) {
        out = System.out;
        quiet = new PrintStream(OutputStream.nullOutputStream());

        /* ================= the city ================= */
        out.println("--- a city with a bank built at its founding, owned by somebody other than the city ---");
        files = GameFiles.scratch("fundcheck");
        Game city = ShortSellingCheck.lineOff(new Game(files));
        // R0b call 7: the causes of 1900 held off, before a month, here and in every city loaded from it (copy(), and the loads below). The
        // rule's bids of section 8 stand at the desk's ask on this town's 72 months, sized on today's deaths; on 1900's causes a bid of the
        // fund's rested at another price ("the rule's bid stands at the desk's ask").
        city.holdCausesOfDeathOff();
        quietly(() -> {
            city.run();
            // THE DEFAULTS PUT BACK IN THE FIXTURE (R0, a fixture condition; OP1): section 3 below holds the city's shares in the bank to "what
            // it took" through two months, and in the town this was written against (every tax open from month 1) its rule bought none of the
            // bank's shares from the market in them; until OP1 a 1900 town with no income taxes to 1916-20 played its 72 months differently and
            // the fund bought 7.4 of them (0.02% of an issue of 32,000). Since OP1 every lever is open from the founding, and the defaults are
            // put back before a month has run.
            city.getEconomyManager().getTaxPolicy().reset();
            city.getForeignAccounts().pinRate(1.0);
            city.buildStack(template(city, "Gravel Road"), 6, true);
            city.buildStack(template(city, "House"), 300, false);
            city.buildStack(template(city, "Convenience Store"), 6, false);
            city.buildStack(template(city, "Industrial Bakery"), 2, false);
            city.buildStack(template(city, "Construction Depot"), 4, false);
            city.buildStack(template(city, "Coal Power Plant"), 1, false);
            // FS13, 2026-11-20: THE BANK IS THE FIXTURE'S, BUILT AT THE FOUNDING WITH THE REST OF THE TOWN (PK1). The town builds no bank of its own: its one
            // branch was the investor's (BusinessInvestment.planBank(), when the branch is wanted and staffable), and a count of months was picked at which that
            // branch stood and the households or the world held its shares - 73 passed (WG2, 2026-11-10), 74 alone of 74-80. A Commercial Bank built here
            // opens its branch when it is finished, and the branch's paid-in capital is sold as shares, the households first and the world for the rest
            // (Game.capitaliseBank()), so the standing bank and its owners are caused, and the count of months is the stage and no more.
            // FC2, 2026-11-23: THE BANK'S QUOTE HANDED TO THE FOUNDING'S CASH WHERE THE TOWN'S ORDERS LEFT IT SHORT. The bank is ordered behind the
            // 300 Houses, the shops, the depots and the plant, and priced on the queue they make; on FC2's path the work past the threshold went to the
            // foreign crews at their price, the orders before it took the founding's cash, and "the founding's order for a Commercial Bank was placed"
            // failed. Ordered first instead, it opened in an empty town and sold 3,389 shares where this one sells 32,000, and the sections that read
            // its shareholders moved. So it stays where it is, and the treasury is handed what its quote asks over the cash the town's orders left, and
            // no more: on any path the order is placed, and a path that leaves the cash for it is handed nothing.
            Game.BuildQuote bankQuote = city.quoteBuild(template(city, "Commercial Bank"), 1);
            if (bankQuote.total > city.getCash()) city.setCashForTest(bankQuote.total);
            bankBuilt = city.buildStack(template(city, "Commercial Bank"), 1, false);
            city.simulateMonths(FOUNDING_MONTHS);
            city.saveGame(1);
        });
        Bank b0 = city.getBank();
        out.printf("   m%d: %,.0f branch(es), equity $%,.0fk, %,.0f bank shares (households %,.0f, abroad %,.0f), treasury $%,.0fk%n",
                city.getMonth(), b0.getBranches(), b0.equity(), city.getEquity().getShares(Equity.BANK),
                city.getHouseholdBalance().sharesHeld(Equity.BANK), city.getEquity().getForeignShares(Equity.BANK),
                city.getCash());
        check("fixture: the founding's order for a Commercial Bank was placed", bankBuilt == Game.BuildResult.SUCCESS);
        check("fixture: a standing bank, owned by somebody other than the city", b0.getBranches() >= 1 && !b0.isInsolvent()
                && city.getHouseholdBalance().sharesHeld(Equity.BANK) + city.getEquity().getForeignShares(Equity.BANK) > 0
                && city.getEquity().getCityShares(Equity.BANK) == 0);
        check("fixture: a constructor city resolves on the button and its fund's dial is 0",
                city.getRescueMode() == TreasuryFund.RescueMode.BUTTON && city.getFundDial() == 0);

        resolvedAutomatically();
        resolvedOnTheButton();
        thePreferred();
        theHoldingsInTheBank();
        theRepayment();
        theOffer();
        theDial();
        theRule();
        theStaleMark();
        theTransfer();
        theWithdrawal();
        whatItEarns();
        theIdleCash();
        theIdleCashAfterToRaise();
        theRealRun();
        theValueAfterToRaise();
        theHand();
        theSave();
        insane();
        insaneOnAdvances();

        out.println(fails == 0 ? "\nAll checks passed." : "\n" + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    /* ================= 1. automatic ================= */

    static void resolvedAutomatically() {
        out.println("\n--- 1. a failed bank, automatic: resolved for its shares the month it fails ---");
        Game g = copy();
        g.setRescueMode(TreasuryFund.RescueMode.AUTOMATIC);
        Bank bank = g.getBank();
        CentralBank cb = g.getCentralBank();
        int failuresBefore = bank.getFailures();
        // A hole ten times what the central bank would advance for anything
        // but a promise, and a treasury holding a quarter of the bill.
        double hole = 10 * Math.max(1_000, cb.ceiling());
        takeEquityTo(bank, -hole);
        g.setCashForTest(.25 * (hole + bank.resolutionExitEquity()));
        check("fixture: the bank has lost more than it owns", bank.isInsolvent());
        boolean audited = play(g);
        TreasuryFund.Resolution r = g.getLastResolution();
        check("the month resolved it", r != null && r.month() == g.getMonth());
        if (r == null) return;
        out.printf("   paid $%,.0fk: hole $%,.0fk + capital $%,.0fk; $%,.0fk from cash, $%,.0fk advanced; took %,.0f shares"
                        + " (households %,.0f, abroad %,.0f, the fund's %,.0f); the old owners lost $%,.0fk%n",
                r.paid(), r.shortfall(), r.exitCapital(), r.fromCash(), r.advanced(), r.shares(),
                r.householdsShares(), r.worldShares(), r.fundShares(), r.ownersLost());
        close("the city paid the hole the bank failed with and the capital to reopen", r.paid(),
                r.shortfall() + r.exitCapital(), 1e-6);
        close("...the hole as the bank recorded it failing", r.shortfall(), bank.getShortfallThisMonth(), 1e-6);
        check("...its cash first, and the rest for the central bank to advance",
                r.fromCash() > 0 && r.advanced() > 0 && Math.abs(r.fromCash() + r.advanced() - r.paid()) < 1e-6);
        close("every share passed to the city: the households', the world's and the fund's own",
                r.householdsShares() + r.worldShares() + r.fundShares(), r.shares(), 1e-6 * Math.max(1, r.shares()));
        // FS13, 2026-11-20: THE REGISTER'S UNIT IS READ, NOT HOPED FOR (PK1). The resolution is at the month's head (resolveIfAutomatic()) and the exchange
        // splits or consolidates the bank's shares after it, in the same month (Exchange.splitWhatNeedsIt(): every count on the register moves by split[c],
        // a price outside the wage band's), so what the city took is counted in the unit the month's end leaves when the month split. A fixture that waited
        // for a month with no split was reading the town's price against its wage; the book is counted in the unit the register is in, whatever the path did.
        double splitThisMonth = g.getExchange().getSplit(Equity.BANK);
        double rescueUnit = splitThisMonth != 0 ? splitThisMonth : 1;
        close("...and it holds every one it took, in its rescue book",
                g.getEquity().getCityRescueShares(Equity.BANK), r.shares() * rescueUnit, 1e-6 * Math.max(1, r.shares() * rescueUnit));
        check("the bank failed once and is open again the same month", bank.getFailures() == failuresBefore + 1
                && !bank.isInsolvent() && !bank.lendsOnlyToKeepBorrowersGoing());
        close("nothing arrived from outside the city: no creditor absorbed a hole", bank.getResolutionLossThisMonth(), 0, 0);
        check("the audit closed on the month of the resolution", audited);
        close("...and declared the world's loss as a valuation, at its last price",
                g.getLastMoneyAudit().valuationIn - g.getBondMarket().getWorldWrittenOff()
                        - bank.getFoundingSettlement() - g.getEconomyManager().getOverdraftForgiven()
                        - bank.getResolutionLossThisMonth(), r.worldValue(), 1e-6);
        check("the treasury's journal says what the city put in",
                journalHas(g, "Resolved the bank for its shares", -r.paid()));
        // ...and the rest advanced at the next settle, past the ceiling.
        boolean audited2 = play(g);
        check("the next month's settle advanced the treasury past the central bank's ceiling",
                cb.getAdvancedToTreasury() > 0 && cb.getAdvancesToTreasury() > cb.ceiling());
        check("...and its audit closed too", audited2);
        check("the inbox said what happened, and it is settled the month after",
                g.getInbox().all().stream().anyMatch(n -> n.getKey().equals("resolved")));

        // A hole in the trillions (round 2): the rounding of the payment is bigger than a billionth,
        // and a resolution paid to exactly the exit level must still leave the bank open, paid once.
        boolean rounded = false, open = true, frozen = true;
        for (int k = 0; k < 12; k++) {
            Game t = copy();
            Bank tb = t.getBank();
            takeEquityTo(tb, -(1.7 + .37 * k) * 1e12);
            tb.resolveIfFailed();
            frozen &= tb.isInResolution();
            quietly(() -> t.resolveBank());
            rounded |= Math.abs(tb.equity() - tb.resolutionExitEquity()) > 1e-9;
            open &= !tb.isInsolvent() && !t.canResolveBank() && t.getFund().getResolutions().size() == 1;
        }
        check("fixture: twelve banks frozen on holes in the trillions", frozen);
        check("fixture: ...and after the resolution, equity misses the exit level by more than a billionth", rounded);
        check("...and the resolution still leaves the bank open, paid for once", open);
    }

    static boolean journalHas(Game g, String label, double amount) {
        for (TreasuryJournal.Entry e : g.getTreasuryJournal()) {
            if (e.label().equals(label) && Math.abs(e.amount() - amount) < 1e-6) return true;
        }
        return false;
    }

    /* ================= 2. the button, and 3. dilution ================= */

    static void resolvedOnTheButton() {
        out.println("\n--- 2. on the button: frozen, carrying its hole, until the player presses ---");
        Game g = copy();
        Bank bank = g.getBank();
        Equity register = g.getEquity();
        check("fixture: the setting is the button", g.getRescueMode() == TreasuryFund.RescueMode.BUTTON);
        takeEquityTo(bank, -5_000);
        double households = g.getHouseholdBalance().sharesHeld(Equity.BANK);
        boolean audited = play(g);
        check("a month on, it is frozen and nobody has resolved it", bank.isInsolvent() && bank.isInResolution()
                && bank.lendsOnlyToKeepBorrowersGoing() && g.getFund().getResolutions().isEmpty());
        check("...its hole carried, not absorbed: its equity is still under nothing", bank.equity() < 0
                && bank.getResolutionLossThisMonth() == 0);
        check("...the owners still own it", g.getHouseholdBalance().sharesHeld(Equity.BANK)
                + g.getEquity().getForeignShares(Equity.BANK) > 0 && g.getEquity().getCityShares(Equity.BANK) == 0);
        check("...and the month's audit closed", audited);
        int failures = bank.getFailures();
        play(g);
        check("another month: still frozen, the failure counted once", bank.isInResolution() && bank.getFailures() == failures);

        double needed = g.bankRecapitalisationNeeded();
        double shares = register.getShares(Equity.BANK);
        double paid = g.resolveBank();
        out.printf("   pressed at m%d: paid $%,.0fk for %,.0f shares; the households had %,.0f of them%n",
                g.getMonth(), paid, shares, households);
        close("pressed: the city paid the hole and the capital to reopen", paid, needed, 1e-6);
        check("the old owners hold nothing: no household, nobody abroad",
                g.getHouseholdBalance().sharesHeld(Equity.BANK) == 0 && register.getForeignShares(Equity.BANK) == 0);
        close("the city holds every share, the count in issue unmoved", register.getCityShares(Equity.BANK), shares, 1e-9);
        check("...and the bank is open again", !bank.isInsolvent());
        check("the next month's audit closes", play(g));

        out.println("\n--- 3. dilution: the bank's new shares go to others, and the city's stake falls ---");
        double cityHeld = register.getCityShares(Equity.BANK);
        double before = register.getShares(Equity.BANK);
        close("fixture: the city holds all of it", g.cityStakeInBank(), 1, 1e-12);
        // A second branch: its capital is sold as new shares, households first
        // and the world for the rest (Game.capitaliseBank()) - an issue. The
        // households are handed savings to buy with: a young city's have none
        // past their cushion, and the world will not buy a bank that has just
        // failed. Outside the audited pools, so the month's audit is untouched.
        for (Household cell : g.getHouseholdBalance().cellsForMarket()) {
            if (!cell.isEmpty()) cell.savings += 1_000;
        }
        g.getLandManager().setOwnedSqFt(g.getLandManager().getOwnedSqFt() + 1_000_000L);
        /*
         * ...AND A BRANCH THIS TOWN'S FEES COVER, RE-CAUSED (0.7.19). Every
         * branch past the first stands only while its customers' account fees
         * cover what it cost to run last month, and closes when they do not (Bank,
         * THE BRANCHES, BY THEIR CUSTOMERS): this town's few hundred
         * households pay a sliver of a branch's staff, so the second branch
         * put up below closed the next month, before it was capitalised, and
         * no share was sold. The question here is who buys a new branch's
         * shares, so the town's branches are made cheap enough for its fees
         * to carry two - no posts, no operating cost, a building a hundredth
         * the size - as BankCheck section 19 makes its own, and a month is
         * played so the cost the rule reads is theirs.
         */
        BuildingsTemplate cheap = g.getBuildingManager().getTemplateByName("Commercial Bank");
        for (JobType j : JobType.values()) cheap.setJobs(j, 0);
        cheap.setUpkeep(0);
        // ...a thousandth the size since the rebates (revised 0.7.19): the
        // landlords' lower rent left this town 16 fee-paying households at
        // month 77 against 30, and fees of $0.20k against a hundredth-size
        // branch's repairs of $0.18k covered one branch, not two.
        // FS13, 2026-11-20: ...AND NOTHING AT ALL, SO THE FEES COVER ANY NUMBER OF BRANCHES AT ANY MONTH (PK1). A thousandth of a branch's repairs
        // still stood against the fees of however many households the played town housed that month (the fee-paying households were 16 against 30 at
        // two months of the path), and the premise was a ratio of the path's two figures. A branch's repairs are its non-material cost and its materials
        // at the maintenance rate (EconomyManager.chargeMaintenance()): with its cash cost and its materials nothing, and no posts and no operating cost
        // above, the later branch's cost is nothing (Bank.laterBranchCost()), and a bank with nothing known to cost is covered without bound
        // (branchesTheFeesCover() reads Double.MAX_VALUE).
        cheap.setCashCost(0);
        cheap.setConstructionMaterials(0);
        play(g);
        before = register.getShares(Equity.BANK);
        close("fixture: a later branch costs this bank nothing to keep", g.getBank().laterBranchCost(), 0, 0);
        check("fixture: the town's fees would cover a second branch", g.getBank().branchesTheFeesCover() >= 2);
        // BA1, 2026-11-04: the branch is paid out of the treasury, and what the resolution above left in it is a few dollars either side of
        // nothing: +4.79k on main at month 77, -4.20k under BA1 (the town takes another course from month 1 there). The build screen then
        // answered NEEDS_FUNDING and no second branch stood. The treasury is handed the branch's price if it
        // holds less, as the households are handed savings above: the question here is who buys the new branch's shares, not what it cost.
        g.setCashForTest(Math.max(g.getCash(), cheap.getCashCost()));
        // ...AND THE FUND KEPT FROM THE MARKET (BA1, 2026-11-04). The bank pays its owners on last month's profit after tax, and the city's
        // share of the dividend is the fund's cash: the build month's profit was +2.97k under BA1 (a dividend of 1.34k, the fund's 0.48k
        // after it bought 6.35 shares, all from holders of the new issue, the city having held every other) and -0.40k on main (no dividend, the fund
        // at 0.000 and buying nothing). Which side of nothing a branch's first month falls on is the town's, not this section's question,
        // which is that the city takes no part in the issue. The withdrawal over its default (as section 9b sets it) is the fund's rule
        // buying nothing (TreasuryFund.sellsToPay()), whatever it was paid.
        g.setFundWithdrawal((TreasuryFund.DEFAULT_WITHDRAWAL_STEPS + 1) * TreasuryFund.WITHDRAWAL_STEP);
        check("fixture: the fund's rule buys nothing, its withdrawal over the default", g.getFund().sellsToPay());
        final Game.BuildResult[] built = new Game.BuildResult[1];
        quietly(() -> built[0] = g.buildStack(g.getBuildingManager().getTemplateByName("Commercial Bank"), 1, true));
        check("fixture: a second branch stands", built[0] == Game.BuildResult.SUCCESS);
        play(g);
        double after = register.getShares(Equity.BANK);
        out.printf("   a branch opened: %,.0f shares -> %,.0f; the city's %,.0f, its stake %.1f%%%n",
                before, after, register.getCityShares(Equity.BANK), g.cityStakeInBank() * 100);
        check("fixture: the bank sold new shares", after > before);
        close("the city bought none of them: its shares are what it took", register.getCityShares(Equity.BANK), cityHeld, 1e-9);
        check("...so its stake fell", g.cityStakeInBank() < 1 - 1e-9);
        close("...to what it holds over what is in issue", g.cityStakeInBank(), cityHeld / after, 1e-12);

        // THE BOOK PASSES A NEW ISSUE OVER FOR THE FUND: the desk's ask in the
        // bank's own shares is an issue, and the clearing refuses it to the
        // city (Exchange.Settle.mayTrade()) - the book's own mechanism, on a
        // book of its own, and the same refusal the exchange's clearing makes.
        OrderBook book = new OrderBook("Bank");
        OrderBook.Clearing refusesTheCity = new OrderBook.Clearing() {
            @Override public double capacity(String who, OrderBook.Side side, double price) { return 1_000; }
            @Override public void settle(String buyer, String seller, double q, double price) { }
            @Override public boolean mayTrade(String buyer, String seller) {
                return !(Exchange.isFund(buyer) && Exchange.DESK.equals(seller));
            }
        };
        book.submit(Exchange.DESK, OrderBook.Side.SELL, 1.0, 10, 1, refusesTheCity);
        check("the fund's bid over the desk's new-issue ask does not fill",
                book.submit(Exchange.FUND, OrderBook.Side.BUY, 1.1, 5, 1, refusesTheCity, false).isEmpty());
        check("...by rule or by hand", book.submit(Exchange.FUND_HAND, OrderBook.Side.BUY, 1.1, 5, 1, refusesTheCity, false).isEmpty());
        check("...and the ask keeps its place for a household's bid, which does",
                book.submit(Exchange.CELL + "x", OrderBook.Side.BUY, 1.1, 5, 1, refusesTheCity, false).size() == 1);
    }

    /* ================= 4. the preferred ================= */

    static void thePreferred() {
        out.println("\n--- 4. the preferred: TARP's terms ---");
        Game g = copy();
        Bank bank = g.getBank();
        takeEquityToOwn(bank, own -> .95 * own.minimumEquity());
        check("fixture: a standing bank under its minimum", bank.wantsPreferred());
        double rwa = bank.getWeightedBook();
        double size = bank.preferredOfferSize();
        double need = bank.recapitalisationNeeded();
        out.printf("   it asks $%,.0fk against $%,.0fk to its target, on $%,.0fk of risk-weighted assets (%.2f%%)%n",
                size, need, rwa, size / rwa * 100);
        check("its size is at least 1% of its risk-weighted assets and at most 3%",
                size >= Bank.PREFERRED_MIN_SHARE * rwa - 1e-9 && size <= Bank.PREFERRED_MAX_SHARE * rwa + 1e-9);
        close("...what takes it back to its target, inside that band", size,
                Math.max(Bank.PREFERRED_MIN_SHARE * rwa, Math.min(Bank.PREFERRED_MAX_SHARE * rwa, need)), 1e-9);
        // Deeper under: 3% does not reach the target, and it says so.
        double keep = bank.getCash();
        takeEquityToOwn(bank, own -> .2 * own.minimumEquity());
        check("deeper under, it asks for 3% and says the rest is its own share issues'",
                bank.preferredOfferCapped() && Math.abs(bank.preferredOfferSize() - Bank.PREFERRED_MAX_SHARE * rwa) < 1e-9
                        && bank.preferredOfferShortOfTarget() > 0);
        bank.setCash(keep);

        // Accepted, between two presses: the treasury pays, a purchase.
        quietly(() -> g.getFund().noteOffered(g.getMonth()));
        g.setCashForTest(size * 3);
        double price = g.getExchange().price(Equity.BANK);
        double cashBefore = g.getCash();
        check("accepted", g.acceptPreferredOffer());
        Bank.Preferred p = bank.getPreferred().get(0);
        close("the treasury paid its par, a purchase", cashBefore - g.getCash(), size, 1e-9);
        close("...and it is an equity line of its own, the city's", bank.preferredOutstanding(), size, 1e-9);
        close("its warrants are struck at last month's price", p.strike(), price, 1e-12);
        close("...on shares worth 15% of the preferred at it", p.warrantShares() * price, Bank.WARRANT_SHARE * size, 1e-9);
        check("...for ten years", p.warrantsExpire() - p.issued() == Bank.WARRANT_TERM_MONTHS);
        close("its dividend is 5% a year until the fifth anniversary", p.rate(p.issued() + Bank.PREFERRED_STEP_MONTHS - 1),
                Bank.PREFERRED_RATE, 0);
        close("...and 9% from it", p.rate(p.issued() + Bank.PREFERRED_STEP_MONTHS), Bank.PREFERRED_STEP_RATE, 0);

        // Arrears: a month under its target pays nothing and owes it - the bank's
        // own rule for a distribution, "under its target it keeps everything".
        int m0 = p.issued();
        bank.setMonth(m0 + 1);
        check("fixture: its target is over its minimum", bank.targetEquity() > bank.minimumEquity());
        takeEquityToOwn(bank, own -> .5 * (own.minimumEquity() + own.targetEquity()));
        double paid = bank.payPreferredDividends();
        close("a month over its minimum but under its target pays the preferred nothing", paid, 0, 0);
        close("...and owes a twelfth of 5% of its par", bank.getPreferredArrears(), size * Bank.PREFERRED_RATE / 12, 1e-9);
        takeEquityToOwn(bank, own -> 2 * own.targetEquity());
        check("with a dividend unpaid, the common gets nothing however much it holds", bank.dividendDue(1_000_000) == 0);
        bank.setMonth(m0 + 2);
        paid = bank.payPreferredDividends();
        close("the next month pays the arrears and the month's, cumulative", paid, 2 * size * Bank.PREFERRED_RATE / 12, 1e-9);
        check("...and the common is paid again", bank.dividendDue(1_000) > 0);

        // Consent: three years, no buyback and no rise in the dividend a share.
        bank.setMonth(m0 + Bank.PREFERRED_CONSENT_MONTHS - 1);
        check("over its target but in its third year, it buys no share back", !bank.buysBackOwnShares());
        double shares = g.getEquity().getShares(Equity.BANK);
        double capped = bank.payOwners(1_000_000, shares);
        close("...and pays its common no more a share than the year before the city bought in",
                capped, Math.min(bank.dividendDue(1_000_000) + capped, p.capPerShare() * shares), 1e-6);
        bank.setMonth(m0 + Bank.PREFERRED_CONSENT_MONTHS);
        check("from the third anniversary it may", bank.buysBackOwnShares());

        // Warrants at expiry, unredeemed: a cashless exercise.
        Bank e = new Bank();
        e.injectCapital(80_000);
        e.refresh(1, 10_000_000, 0, 200_000, 0, 0);
        e.setMonth(10);
        double n = e.issuePreferred(1_000, 2.0, 0, 1_000_000);
        e.setMonth(10 + Bank.WARRANT_TERM_MONTHS);
        // REV-FWR1 3: the shares a cash exercise at the strike nets once the bank buys back, at the price after it, what it was paid -
        // M (1 - K (N + M) / (N S + K M)) - the shares the warrants' diluted mark is worth after the exercise.
        close("at expiry in the money, the city nets the shares a cash exercise and a buyback at the price after it would leave",
                e.exerciseExpiredWarrants(4.0, 1_000_000), n * (1 - 2.0 * (1_000_000 + n) / (1_000_000 * 4.0 + 2.0 * n)), 1e-9);
        check("...and the preferred stays", e.preferredOutstanding() == 1_000);
        // The review's own bank: 100 shares, 25 of them the city's, warrants on 20 at a strike of 1, a share at 2. Marked at 12.50
        // (75 / 120 of 20 x 1), the first reading took 10 shares worth 20 at the old price.
        Bank rv = new Bank();
        rv.injectCapital(80_000);
        rv.refresh(1, 10_000_000, 0, 200_000, 0, 0);
        rv.setMonth(10);
        double w20 = rv.issuePreferred(1_000, 1.0, 0, 100);
        rv.setMonth(10 + Bank.WARRANT_TERM_MONTHS);
        close("fixture: the review's bank, warrants on 20 of its 100 shares marked at 12.50", rv.warrantValue(2.0, .3, .02, 100, 25),
                12.5, 1e-12);
        double q = rv.exerciseExpiredWarrants(2.0, 100);
        out.printf("   the review's bank: warrants on %.0f exercised for %.4f shares; a share %.4f after%n", w20, q, 2.0 * 100 / (100 + q));
        close("...exercised, they net 9.09 shares: 20 x (1 - 120 / 220)", q, 20 * (1 - 1.0 * 120 / 220), 1e-12);
        close("...worth, at the price after them, what the warrants were marked at: the city's 62.50 before and after",
                (25 + q) * 2.0 * 100 / (100 + q), 25 * 2.0 + 12.5, 1e-12);
        // REV-FWR1 delta 3 3: staggered expiries. The same bank with two blocks of 10 at a strike of 1, the second written a month
        // after the first, so at the first's expiry one is due and one survives; and the two written together, both due at once.
        double[] staggered = twoBlocks(1), together = twoBlocks(0);
        out.printf("   two blocks of %.0f and %.0f, one due: %.4f shares (100/21 = %.4f); both due together: %.4f (100/11 = %.4f)%n",
                staggered[1], staggered[2], staggered[0], 100.0 / 21, together[0], 100.0 / 11);
        close("two blocks, only the first due: the city nets the shares a cash exercise of that block alone nets, worked in steps",
                staggered[0], cashExercise(100, 2.0, staggered[1], 1.0), 1e-12);
        check("...and the survivor stays out, its warrants as they were", staggered[3] == staggered[2] && staggered[2] > 0);
        close("two blocks due together are solved as one: the cash exercise of both", together[0],
                cashExercise(100, 2.0, together[1] + together[2], 1.0), 1e-12);

        // Cancelled at a failure.
        takeEquityTo(bank, -1_000);
        double par = bank.preferredOutstanding();
        // (The fixture's own losses, set by hand, are unexplained by any cause:
        // what is asserted is that the resolution routes every one of its own.)
        double splitBefore = bank.equitySplitResidual();
        g.resolveBank();
        check("a failure cancels the preferred and its warrants: the hole took them", bank.getPreferred().isEmpty()
                && Math.abs(g.getLastResolution().preferredCancelled() - par) < 1e-9);
        close("...and the equity's parts move by exactly the resolution's causes: the preferred to retained,"
                + " the old paid-in written off, the city's paid in", bank.equitySplitResidual(), splitBefore, 1e-6);
        close("...the old owners' paid-in gone: paid in is what the city paid", bank.paidInCapital(),
                g.getLastResolution().paid(), 1e-6);
    }

    /**
     * The review's bank (100 shares, a share at 2) with two blocks of 10 warrants at a strike of 1, the second written `apart` months
     * after the first, exercised at the first's expiry: {the shares the city nets, the first block's warrants, the second's, the
     * warrants still out after}.
     */
    static double[] twoBlocks(int apart) {
        Bank b = new Bank();
        b.injectCapital(80_000);
        b.refresh(1, 10_000_000, 0, 200_000, 0, 0);
        b.setMonth(10);
        double m1 = b.issuePreferred(10 / Bank.WARRANT_SHARE, 1.0, 0, 100);
        b.setMonth(10 + apart);
        double m2 = b.issuePreferred(10 / Bank.WARRANT_SHARE, 1.0, 0, 100);
        b.setMonth(10 + Bank.WARRANT_TERM_MONTHS);
        double q = b.exerciseExpiredWarrants(2.0, 100);
        return new double[] { q, m1, m2, b.warrantSharesOut() };
    }

    /**
     * A cash exercise worked in its steps: the holder pays `m` x the strike for `m` new shares, the bank of `n` shares at `price` is
     * then worth n price + m strike across n + m shares, and it buys back what it was paid at that price. The shares the holder nets.
     */
    static double cashExercise(double n, double price, double m, double strike) {
        double paid = m * strike, after = (n * price + paid) / (n + m);
        return m - paid / after;
    }

    /* ================= 4b. what the city holds in its bank ================= */

    /** The bank's quote put at `price` between two presses: its book emptied, its last trade and its fair value there, so the quote and the city's mark are both `price` (FWR1). */
    static void quoteAt(Exchange x, double price) {
        x.bookOf(Equity.BANK).clear();
        x.bookOf(Equity.BANK).seedLastPrice(price);
        x.setFairForCheck(Equity.BANK, price);
    }

    /** A loaded copy of a scratch slot, as the city is loaded (copy()). */
    static Game load(int slot) {
        Game g = ShortSellingCheck.lineOff(new Game(files));
        g.holdCausesOfDeathOff();   // R0b call 7: as the city (main()); the hold is not saved
        quietly(() -> g.loadGameSave(slot));
        return g;
    }

    /** Repair scenarios reuse only the scratch autosave and Slot 10, after the previous scenario has consumed its pair. */
    static void saveRepairFixture(Game city, int slot, String label) {
        check("fixture: " + label + " uses a supported scratch autosave or Slot 10",
                GameFiles.isValidSlot(slot) && (slot == GameFiles.AUTOSAVE_SLOT || slot == 10));
        GameFiles.Result[] saved = new GameFiles.Result[1];
        quietly(() -> saved[0] = city.saveGame(slot));
        check("fixture: " + label + " writes its complete native pair", saved[0] != null && saved[0].whole());
        if (saved[0] != null && !saved[0].whole()) out.println("   fixture save: " + saved[0].message());
    }

    static Game loadRepairFixture(int slot, String label) {
        check("fixture: " + label + " reloads a supported scratch autosave or Slot 10",
                GameFiles.isValidSlot(slot) && (slot == GameFiles.AUTOSAVE_SLOT || slot == 10));
        Game city = load(slot);
        check("fixture: " + label + " physically reloads without refusal", city.getLoadFailure() == null);
        if (city.getLoadFailure() != null) out.println("   fixture reload: " + city.getLoadFailure());
        return city;
    }

    /**
     * The city's warrants on its bank worked out here, apart from Bank's code (REV-FWR1 8): every block still out a Black-Scholes call
     * on the share at `price`, no dearer than the share, and Hull's dilution over the shares the city does not hold.
     */
    static double warrantsByHand(Game g, double price) {
        double n = g.getEquity().getShares(Equity.BANK), h = g.getEquity().getCityShares(Equity.BANK);
        double out = g.getBank().warrantSharesOut();
        return n > h && price > 0 ? (n - h) / (n + out) * callsByHand(g, price) : 0;
    }

    /** ...the calls alone, undiluted: what main's code marked the warrants at before FWR1. */
    static double callsByHand(Game g, double price) {
        Bank bank = g.getBank();
        double calls = 0, sigma = g.bankVolatility(), r = g.getDebtManager().getPolicyRate();
        for (Bank.Preferred p : bank.getPreferred()) {
            if (!p.warrantsOut() || !(p.warrantShares() > 0)) continue;
            double years = Math.max(0, p.warrantsExpire() - bank.getMonth()) / 12.0;
            calls += p.warrantShares() * Math.min(price, TreasuryFund.callValue(price, p.strike(), r, sigma, years));
        }
        return calls;
    }

    /** What the fund holds, its warrants worked here (warrantsByHand()) and the rest at the city's marks: the value its transfer is struck on. */
    static double fundByHand(Game g) {
        return g.getFund().getCash() + g.fundSharesValue() + g.fundBondsValue() + g.getBank().preferredOutstanding()
                + warrantsByHand(g, g.getExchange().cityMark(Equity.BANK)) + g.getBank().packages().heldBy(LoanPackage.Buyer.FUND);
    }

    /**
     * The line an older save's pending transfer is reduced to at its load, worked here from the dials (REV-FWR1 delta 3 1, 2): the
     * larger of the dial's top step and IDLE_TRANSFER_SHARE, of the fund at the city's marks (fundByHand()) and what the month
     * paid. Not the most the fund could have owed: an older save does not record what its transfer was struck on (delta 5 1).
     */
    static double mostOwed(Game g) {
        double share = Math.max(TreasuryFund.MAX_WITHDRAWAL_STEPS * TreasuryFund.WITHDRAWAL_STEP, TreasuryFund.IDLE_TRANSFER_SHARE);
        return share * (fundByHand(g) + g.getFund().getTransferPaid());
    }

    /** A month's transfer at the fund's dial on a fund of `value`, worked here from the dials: the dial's share of what is invested and the larger of the dial and IDLE_TRANSFER_SHARE of the idle cash. */
    static double dueByHand(Game g, double value) {
        double w = g.getFund().getWithdrawalSteps() * TreasuryFund.WITHDRAWAL_STEP, idle = g.fundIdleCash();
        double i = idle > 0 ? Math.min(idle, value) : 0;
        return value > 0 && w > 0 ? w * (value - i) + Math.max(w, TreasuryFund.IDLE_TRANSFER_SHARE) * i : 0;
    }

    /**
     * HIS TEST AT ONE EVENT (Jerus, 2026-12-14; REV-FWR1 8): on the register as it stands, everything the city holds in its bank, its
     * shares at the city's mark, its preferred at par and its warrants at the fund's mark, is worth no more than the bank, every share
     * at the same mark and the preferred; the warrants reach no more than WARRANT_MAX_SHARE of the shares in issue and are worth no
     * more than the part of the other owners' shares they could ever take; and the fund's mark on them is the one worked here.
     * One line a event; an event that breaks any of it is added to `broken`.
     */
    static void hisTest(Game g, String event, java.util.List<String> broken) {
        Bank bank = g.getBank();
        double n = g.getEquity().getShares(Equity.BANK), h = g.getEquity().getCityShares(Equity.BANK);
        double mark = g.getExchange().cityMark(Equity.BANK), reach = bank.warrantSharesOut();
        double warrants = g.fundWarrantsValue(), byHand = warrantsByHand(g, mark);
        double holdings = h * mark + g.fundPreferredValue() + warrants, worth = n * mark + bank.preferredOutstanding();
        double part = Bank.WARRANT_MAX_SHARE / (1 + Bank.WARRANT_MAX_SHARE) * Math.max(0, n - h) * mark;
        boolean ok = holdings <= worth * (1 + 1e-12) && reach <= Bank.WARRANT_MAX_SHARE * n * (1 + 1e-12)
                && warrants <= part * (1 + 1e-12) + 1e-12 && Math.abs(warrants - byHand) <= 1e-9 * Math.max(1, byHand);
        out.printf("   %-32s %,16.0f shares, warrants on %,15.0f at %.4g: the city's $%,.0fk of $%,.0fk%s%n",
                event, n, reach, mark, holdings, worth, ok ? "" : "  BROKEN");
        if (!ok) broken.add(event);
    }

    /**
     * 4b. WHAT THE CITY HOLDS IN ITS BANK IS NEVER WORTH MORE THAN THE BANK (FWR1; Jerus, 2026-12-14: "is the bank even worth 300T?").
     * His city bought five blocks of the bank's preferred while its quote sat at the floor: their warrants reached 2.04 trillion shares,
     * two splits of ten made it 204 trillion, and once the bank was recapitalised they were marked at about $220 trillion, 194,329,910.9
     * years of its revenue on Government > Overview. The fixture causes it the same way: the city already holding a quarter of the bank,
     * as an exercise leaves it (Equity.issueToCityRescue()); the quote at the exchange's floor; five purchases through the offer; two
     * splits of ten by the exchange's own rule; then the quote stepped up a decade at a time to a thousand times the bank's own; a
     * consolidation and the climb again. His test (hisTest()) is asserted after EVERY event that moves the bank's shares or the
     * warrants' price (REV-FWR1 8): each purchase, split, consolidation and price, an offering, the desk's retirement, the exercise and
     * every load. The transfer is asserted against the figure worked here (dueByHand()), never its own preview; an old save is loaded,
     * re-saved and loaded again, and the two play the next month to the cent; the buyback is asked at a stale quote.
     */
    static void theHoldingsInTheBank() {
        out.println("\n--- 4b. what the city holds in its bank is never worth more than the bank (FWR1: \"is the bank even worth 300T?\") ---");
        Game g = copy();
        Bank bank = g.getBank();
        Exchange x = g.getExchange();
        Equity e = g.getEquity();
        java.util.List<String> broken = new java.util.ArrayList<>();
        double before = x.price(Equity.BANK), floor = x.valuationFloor();
        check("fixture: the bank's quote stands well over the exchange's floor before it falls", before > 1_000 * floor);
        e.issueToCityRescue(Equity.BANK, e.getShares(Equity.BANK) / 3);
        check("fixture: the city holds a quarter of its bank", Math.abs(g.cityStakeInBank() - .25) < 1e-12);
        // REV-FWR1 delta 3 6: the cap is named only where it is the reason. A bank over its target asks for nothing, the room all there.
        takeEquityToOwn(bank, own -> 2 * own.targetEquity());
        check("fixture: a bank over its target asks for nothing, its shares have a price, and the room under the fifth is all there",
                bank.preferredOfferSize() == 0 && g.preferredOfferStrike() > 0 && bank.warrantSharesOut() == 0
                        && bank.warrantRoom(e.getShares(Equity.BANK)) > 0);
        check("its offer says it brings no warrants because it asks for nothing, not the cap: \"" + g.preferredOfferNoWarrants() + "\"",
                g.preferredOfferNoWarrants().contains("asks for nothing") && !g.preferredOfferNoWarrants().contains("%"));
        quoteAt(x, floor);
        check("fixture: the bank's quote sits at the exchange's floor", x.price(Equity.BANK) == floor && x.atFloor(Equity.BANK));
        hisTest(g, "at the floor", broken);
        boolean bought = true;
        double paid = 0;
        for (int i = 0; i < 5; i++) {
            takeEquityToOwn(bank, own -> .95 * own.minimumEquity());
            quietly(() -> g.getFund().noteOffered(g.getMonth()));
            double size = bank.preferredOfferSize();
            g.setCashForTest(2 * size);
            bought &= size > 0 && g.acceptPreferredOffer();
            paid += size;
            hisTest(g, "purchase " + (i + 1) + " at the floor", broken);
        }
        check("fixture: the city bought five blocks of the bank's preferred at the floor", bought && bank.getPreferred().size() == 5);
        double n0 = e.getShares(Equity.BANK);
        out.printf("   five blocks, $%,.0fk in all, at a quote of %.3g: warrants on %,.0f shares, %,.0f in issue%n",
                paid, floor, bank.warrantSharesOut(), n0);
        check("the warrants reach no more than WARRANT_MAX_SHARE of the bank's shares in issue, every block together",
                bank.warrantSharesOut() <= Bank.WARRANT_MAX_SHARE * n0 * (1 + 1e-12));
        // REV-FWR1 10: the next offer says truly why it brings none.
        check("the next offer says it brings no warrants because the city's already reach the fifth: \"" + g.preferredOfferNoWarrants() + "\"",
                g.preferredOfferWarrantValue() == 0 && g.preferredOfferNoWarrants().contains(String.format("%.0f%%", Bank.WARRANT_MAX_SHARE * 100)));

        // Two splits of ten by the exchange's own rule, as his bank's were: the quote at twenty times the split's yardstick, twice.
        double wage = g.getPopulationManager().getAverageWage();
        double yard = wage * Math.sqrt(Exchange.SPLIT_AT * Exchange.CONSOLIDATE_BELOW);
        double split = 1;
        for (int i = 0; i < 2; i++) {
            quoteAt(x, 20 * yard);
            g.splitSharesForCheck();
            split *= x.getSplit(Equity.BANK);
            hisTest(g, "split " + (i + 1) + ", ten for one", broken);
        }
        double n = e.getShares(Equity.BANK);
        check("fixture: the bank split its shares ten for one, twice", split == 100 && Math.abs(n - 100 * n0) <= 1e-9 * n);

        // Recapitalised a decade at a time, from the floor to a thousand times the bank's own quote before it fell, through the bank's
        // own and ten times it; at each price the transfer the fund would pay is the dial's share of what it holds, worked here.
        java.util.List<Double> ladder = new java.util.ArrayList<>();
        double own = before / split, top = 1_000 * own;
        for (double p = floor; p < top; p *= 10) ladder.add(p);
        ladder.addAll(java.util.List.of(own, 10 * own, top));
        boolean preview = true;
        for (double price : ladder) {
            quoteAt(x, price);
            hisTest(g, String.format("recovered to %.3g", price), broken);
            double due = dueByHand(g, fundByHand(g) - Math.max(0, g.getFund().getToRaise()));
            preview &= Math.abs(g.fundTransferDue() - due) <= 1e-9 * Math.max(1, due);
        }
        check("at every price the transfer the fund shows is the dial's share of what it holds, its warrants worked out apart", preview);
        double due = dueByHand(g, fundByHand(g) - Math.max(0, g.getFund().getToRaise()));
        double sent = g.getFund().payTransfer(g.fundValue(), g.fundIdleCash(), CityCalendar.yearOf(g.getMonth()));
        g.setCashForTest(g.getCash() + sent);
        close("...and the transfer it pays, at a thousand times the bank's own quote, is due on that figure", g.getFund().getTransferDue(),
                due, 1e-9 * Math.max(1, due));

        // A consolidation by the exchange's own rule, the quote under its line, and the climb again in the new count.
        quoteAt(x, wage * Exchange.CONSOLIDATE_BELOW / 2);
        g.splitSharesForCheck();
        double k = x.getSplit(Equity.BANK);
        check("fixture: the bank consolidated its shares by the exchange's rule", k > 0 && k < 1);
        hisTest(g, String.format("consolidated, one for %,.0f", 1 / k), broken);
        double nc = e.getShares(Equity.BANK), ownc = own / k;
        for (double price : new double[] { floor, ownc / 100, ownc, 1_000 * ownc }) {
            quoteAt(x, price);
            hisTest(g, String.format("again at %.3g", price), broken);
        }
        quoteAt(x, ownc);

        // AN OLD SAVE: every block's warrants as the rule before FWR1 wrote them, WARRANT_SHARE x par at the strike (the floor, carried
        // through the splits). A city the rule writes, saved and loaded, is as it was, and the two play the same month.
        double ruled = bank.warrantSharesOut(), old = 0;
        double[] shares = new double[5];
        boolean[] outs = new boolean[5];
        quietly(() -> g.saveGame(7));
        for (int i = 0; i < 5; i++) {
            Bank.Preferred p = bank.getPreferred().get(i);
            shares[i] = p.warrantShares;
            outs[i] = p.warrantsOut;
            p.warrantShares = Bank.WARRANT_SHARE * p.par / p.strike;
            p.warrantsOut = true;
            old += p.warrantShares;
        }
        quietly(() -> g.saveGame(6));
        // ...and his city's own month on them as main's code wrote it (REV-FWR1 2, 9): the dial over the default and the fund's cash
        // out, the transfer struck on the warrants undiluted at the old count, so the fund owes it as toRaise; main's wealth letter
        // on that figure, idle cash; and a debt that leaves the government, the warrants mended, owing years of its revenue, as his.
        // The fund's cash is a hundredth of its worth, which the month pays of the due (REV-FWR1 delta 4 3: the letter says what the
        // line was worked on, what was paid included); after the transfer the fund's worth again in cash, paid in by hand, which
        // the player may draw between the load and a save (delta 4 1).
        g.fundDrawOut(g.getFund().getCash());
        double keep = .01 * g.fundValue();
        g.setCashForTest(g.getCash() + keep);
        g.fundPayIn(keep);
        g.setFundWithdrawal(TreasuryFund.MAX_WITHDRAWAL_STEPS * TreasuryFund.WITHDRAWAL_STEP);
        double mainMark = callsByHand(g, x.cityMark(Equity.BANK));
        g.getFund().payTransfer(g.fundValue() - g.fundWarrantsValue() + mainMark, g.fundIdleCash(), CityCalendar.yearOf(g.getMonth()));
        double cushion = g.fundValue();
        g.setCashForTest(g.getCash() + cushion);
        g.fundPayIn(cushion);
        GovernmentView gv = GovernmentView.of(g);
        g.getDebtManager().getDebt().add(new LongTermBond(gv.netWealth() + 3 * gv.annualRevenue(), 120, g.getMonth(), .04));
        Notice standing = standingWealth(g);
        if (standing != null) standing.markResolved(g.getMonth());
        g.getInbox().all().add(new Notice(Inbox.WEALTH_BAND_PREFIX + GovernmentView.Band.HOARDING, "Government wealth: idle cash",
                java.util.List.of("The government holds 194329910.9 years of its revenue. Its wealth band is idle cash."), g.getMonth()));
        double oldToRaise = g.getFund().getToRaise();
        check("fixture: on the old count, undiluted, the fund owes its whole transfer but what its cash paid, and the wealth letter says"
                + " idle cash", g.getFund().sellsToPay() && oldToRaise > 0 && g.getFund().getTransferPaid() == keep && standingWealth(g) != null
                && standingWealth(g).getKey().equals(Inbox.WEALTH_BAND_PREFIX + GovernmentView.Band.HOARDING));
        // ...and the bank under its minimum, asking again, main's letter promising warrants on the room the old rule never ran out of
        // (REV-FWR1 delta 3 6): the load must withdraw or restate it, for the cancelled count leaves no room.
        double equityThen = bank.equity();
        takeEquityToOwn(bank, b -> .95 * b.minimumEquity());
        quietly(() -> g.getFund().noteOffered(g.getMonth()));
        Notice promise = g.getInbox().live("preferred");
        if (promise != null) promise.markResolved(g.getMonth());
        String promised = String.format("with warrants on $%,.0fk of its shares at $%.4gk.", Bank.WARRANT_SHARE * bank.preferredOfferSize(),
                g.preferredOfferStrike());
        g.getInbox().all().add(new Notice("preferred", "The bank asks the city to buy its preferred shares",
                java.util.List.of("The bank fell under its minimum capital and asks the city to", promised), g.getMonth()));
        check("fixture: the bank asks the city for preferred, and main's letter promises warrants on it",
                g.isPreferredOfferPending() && bank.preferredOfferSize() > 0 && g.getInbox().live("preferred") != null
                        && String.join(" ", g.getInbox().live("preferred").getBody()).contains("with warrants on"));
        // ...saved as main saved it, with nothing of what the due was struck on (REV-FWR1 delta 3 1, 2); and twice more, the old
        // demand standing: once with the warrants bought back before the save, so the load has nothing to cancel, and once with the
        // dial turned to What it earns.
        g.getFund().forgetTransferBaseForCheck();
        quietly(() -> g.saveGame(8));
        for (int i = 0; i < 5; i++) bank.getPreferred().get(i).warrantsOut = false;
        quietly(() -> g.saveGame(10));
        for (int i = 0; i < 5; i++) bank.getPreferred().get(i).warrantsOut = true;
        g.setFundWithdrawalRule(TreasuryFund.WithdrawalRule.WHAT_IT_EARNS);
        // Slot 10 retains the bought-back fixture; the autosave holds this one until both are loaded below, before any month runs.
        saveRepairFixture(g, GameFiles.AUTOSAVE_SLOT, "What it earns legacy demand");
        g.setFundWithdrawalRule(TreasuryFund.WithdrawalRule.SHARE_OF_WORTH);
        for (int i = 0; i < 5; i++) {
            bank.getPreferred().get(i).warrantShares = shares[i];
            bank.getPreferred().get(i).warrantsOut = outs[i];
        }
        takeEquityToOwn(bank, b -> equityThen);
        g.getFund().noteLapsed();
        g.getInbox().live("preferred").markResolved(g.getMonth());
        Game back = load(6), kept = load(7), his = load(8), boughtBack = load(10);
        Game turned = loadRepairFixture(GameFiles.AUTOSAVE_SLOT, "What it earns legacy demand");
        out.printf("   an old save's warrants on %,.0f shares load on %,.0f; the rule writes %,.0f, of %,.0f in issue%n",
                old, back.getBank().warrantSharesOut(), ruled, nc);
        check("a save whose warrants reach past every share in issue loads with them held to WARRANT_MAX_SHARE of the shares,"
                + " oldest block first: as the rule writes them", Math.abs(back.getBank().warrantSharesOut() - ruled) <= 1e-12 * ruled
                && Math.abs(back.getBank().getPreferred().get(0).warrantShares() - ruled) <= 1e-12 * ruled);
        check("a city the rule wrote loads with its warrants as they were, and nothing cancelled",
                kept.getBank().warrantSharesOut() == ruled && kept.warrantsCutAtLoadForCheck() == 0);
        hisTest(back, "an old save, loaded", broken);
        hisTest(kept, "the rule's save, loaded", broken);

        // His city's save: the letter, the band and the transfer struck again on the mended count.
        hisTest(his, "his city's save, loaded", broken);
        Notice letter = his.getInbox().live(Inbox.REPAIRED_AT_LOAD);
        String said = letter == null ? "" : String.join(" ", letter.getBody());
        check("the load writes the player a letter, in plain words, of what it cancelled, what is left and the transfer it cut: \""
                + said + "\"", letter != null && !letter.isRead() && said.contains(String.format("%,.0f", his.warrantsCutAtLoadForCheck()))
                && said.contains(String.format("%,.0f", ruled)) && said.contains(String.format("%.0f%%", Bank.WARRANT_MAX_SHARE * 100))
                && said.contains("did not record the fund's value when the transfer was calculated")
                && said.contains("We reduced the amount due from") && said.contains("already paid this month stands"));
        // REV-FWR1 delta 4 3: the letter's percentage is on the base the line was worked on, said as it is: what the fund holds now
        // and what the month paid; and the due is that percentage of that base.
        double[] hisCut = his.transferCutAtLoadForCheck();
        double hisShare = Math.max(TreasuryFund.MAX_WITHDRAWAL_STEPS * TreasuryFund.WITHDRAWAL_STEP, TreasuryFund.IDLE_TRANSFER_SHARE);
        double hisBase = fundByHand(his) + his.getFund().getTransferPaid();
        check("...on the base it worked the line on, said plainly: \"" + String.format("%.0f%% of %s", hisShare * 100, Formats.INSTANCE.sum(hisBase))
                + "\", what the fund holds now and what it paid this month", hisCut != null && hisCut.length == 7
                && Math.abs(hisCut[5] - hisBase) <= 1e-9 * hisBase && his.getFund().getTransferPaid() > 0
                && said.contains(String.format("%.0f%% of %s", hisShare * 100, Formats.INSTANCE.sum(hisCut[5])))
                && said.contains("We used the " + Formats.INSTANCE.sum(hisCut[5] - hisCut[6]) + " held at load plus the "
                        + Formats.INSTANCE.sum(hisCut[6]) + " already paid"));
        close("...and the due is that percentage of that base", his.getFund().getTransferDue(), hisShare * hisCut[5], 1e-9 * hisCut[5]);
        // REV-FWR1 delta 6: the unpaid amount the month carries, said as the next month treats it. The month saved already offered
        // the fund's shares and bonds for it; the next pays as much of it as the fund's cash allows, first (TreasuryFund.payTransfer()).
        String carried = String.format("We reduced the unpaid amount carried into next month from %s to %s. The fund will pay as much of"
                + " that amount as its available cash allows.", Formats.INSTANCE.sum(hisCut[2]), Formats.INSTANCE.sum(hisCut[3]));
        check("...and of the unpaid amount it carries, what was reduced and what the next month does with it: \"" + carried + "\"",
                hisCut[2] > hisCut[3] && hisCut[3] > 0 && said.contains(carried) && !said.contains("next month by selling"));
        double owed = Math.max(his.getFund().getTransferPaid(), mostOwed(his));
        close("the month's transfer is reduced to the line, worked here: 10% of what the fund held at load and what it paid", his.getFund().getTransferDue(),
                owed, 1e-9 * Math.max(1, owed));
        close("...and what the fund still owes of it, under that line, stays owed: arrears it cannot tell from real", his.getFund().getToRaise(),
                owed - his.getFund().getTransferPaid(), 1e-9 * Math.max(1, owed));
        check("...a fraction of what the old count had it owe", his.getFund().getToRaise() > 0 && his.getFund().getToRaise() < oldToRaise / 1_000);
        Notice offer = his.getInbox().live("preferred");
        String terms = offer == null ? "" : String.join(" ", offer.getBody());
        check("the bank's letter asking for preferred, which promised warrants, is restated on the room the load left: none, and why: \""
                + terms + "\"", offer != null && his.isPreferredOfferPending() && his.preferredOfferSize() > 0 && !terms.contains("with warrants on")
                && terms.contains(String.format("no warrants because existing warrants already cover the %.0f%% share limit", Bank.WARRANT_MAX_SHARE * 100)));
        // REV-FWR1 delta 3 1, 2: the same demand with the warrants bought back before the save, or the dial turned to What it earns.
        // Neither a count past the fifth nor the dial tells the load what the due was struck on; the line holds all the same.
        for (Game c : new Game[] { boughtBack, turned }) {
            String which = c == boughtBack ? "the warrants bought back before the save" : "the dial turned to What it earns";
            double line = Math.max(c.getFund().getTransferPaid(), mostOwed(c)) - c.getFund().getTransferPaid();
            Notice l = c.getInbox().live(Inbox.REPAIRED_AT_LOAD);
            String w = l == null ? "" : String.join(" ", l.getBody());
            check(which + ": the load reduces what the fund still owes to the line, worked here",
                    c.transferCutAtLoadForCheck() != null && Math.abs(c.getFund().getToRaise() - line) <= 1e-9 * Math.max(1, line)
                    && c.getFund().getToRaise() < oldToRaise / 1_000);
            check("...and its letter says so, the cap on the warrants named only where it was the reason: \"" + w + "\"",
                    l != null && w.contains("did not record the fund's value") && w.contains("We reduced the amount due from")
                    && w.contains("We reduced the unpaid amount carried into next month from")
                    && w.contains("The fund will pay as much of that amount as its available cash allows.")
                    && (c == boughtBack ? c.warrantsCutAtLoadForCheck() == 0 && !w.contains("20%")
                            : c.warrantsCutAtLoadForCheck() > 0 && w.contains("20%")));
            // REV-FWR1 delta 4 1: the repair is made once. The player draws the fund's cash and saves before the month moves; the
            // base the load assessed crosses the save, so the load after cuts nothing again, and the next month pays the line late.
            double owes = c.getFund().getToRaise(), drawn = c.getFund().getCash();
            c.fundDrawOut(drawn);
            check("fixture: drawn, what the fund holds now would put the line under what the load left it owing",
                    drawn > 0 && mostOwed(c) - c.getFund().getTransferPaid() < owes);
            // Both source fixtures are owned in memory; this pair's reload and month finish before Slot 10 is reused.
            final int slot = 10;
            saveRepairFixture(c, slot, which + ", drawn before the month moves");
            Game r = loadRepairFixture(slot, which + ", drawn before the month moves");
            check("...drawn and saved before the month moves, the load cuts nothing again: the base and what it owes as they were",
                    r.transferCutAtLoadForCheck() == null && r.getFund().getToRaise() == owes
                    && r.getFund().getTransferBase() == c.getFund().getTransferBase() && Double.isFinite(r.getFund().getTransferBase()));
            // ...and the next month pays what it still owes, first, at the most that line: the fund given the cash to pay it.
            double purse = 2 * owes + 1;
            r.setCashForTest(r.getCash() + purse);
            r.fundPayIn(purse);
            boolean closed = play(r);
            close("...the next month it pays that line late, and not the old demand", r.getFund().getTransferPaidLate(), owes, 1e-9 * Math.max(1, owes));
            check("...its audit closed", closed);
        }
        // AN OLDER SAVE THE LOAD CUTS NOTHING OF (REV-FWR1 delta 4 2): the rule's city, the bank asking, its warrants under the
        // fifth by half the shares main's letter promises (WARRANT_SHARE of the offer at the strike), so the room left reaches half
        // that promise; the month's transfer struck again at the default dial on the fund as the quotes above left it (the rule's
        // was struck before they fell, and is past the line), so it is under the line; saved with no base, and main's letters on
        // main's figures: that promise, the wealth letter and the alert's month at the undiluted wealth.
        Game under = load(7);
        under.getFund().payTransfer(under.fundValue(), under.fundIdleCash(), CityCalendar.yearOf(under.getMonth()));
        Bank ub = under.getBank();
        takeEquityToOwn(ub, b -> .95 * b.minimumEquity());
        quietly(() -> under.getFund().noteOffered(under.getMonth()));
        double mainPromise = Bank.WARRANT_SHARE * ub.preferredOfferSize(), strikeNow = under.preferredOfferStrike();
        double fifth = Bank.WARRANT_MAX_SHARE * under.getEquity().getShares(Equity.BANK), outNow = ub.warrantSharesOut();
        double scale = (fifth - .5 * mainPromise / strikeNow) / outNow;
        for (Bank.Preferred p : ub.getPreferred()) p.warrantShares *= scale;
        double roomLeft = under.preferredOfferWarrantValue();
        String mainWords = "with warrants on " + Formats.INSTANCE.sum(mainPromise) + " of its shares";
        mainLetters(under, mainWords);
        check(String.format("fixture: an older save under the cap (%.6f of the fifth), the room left (%s) less than main's letter promises"
                + " (%s), the transfer (%.4g, toRaise %.4g) under the line (%.4g); the alert's month main's (%.4g)", ub.warrantSharesOut() / fifth,
                Formats.INSTANCE.sum(roomLeft), Formats.INSTANCE.sum(mainPromise), under.getFund().getTransferDue(), under.getFund().getToRaise(),
                mostOwed(under), wealthTrendLast(under)),
                scale > 0 && scale < 1 && roomLeft > 0 && roomLeft < mainPromise
                && !Formats.INSTANCE.sum(roomLeft).equals(Formats.INSTANCE.sum(mainPromise))
                && under.getFund().getTransferDue() <= mostOwed(under) && under.getFund().getToRaise() == 0
                && wealthTrendLast(under) == MAIN_YEARS);
        under.getFund().forgetTransferBaseForCheck();
        saveRepairFixture(under, 10, "under-cap legacy letters");
        Game quiet = loadRepairFixture(10, "under-cap legacy letters");
        check("an older save under the cap loads with nothing cut, and no letter of a repair: cut " + quiet.warrantsCutAtLoadForCheck()
                + ", transfer " + java.util.Arrays.toString(quiet.transferCutAtLoadForCheck()),
                quiet.warrantsCutAtLoadForCheck() == 0 && quiet.transferCutAtLoadForCheck() == null
                && quiet.getInbox().live(Inbox.REPAIRED_AT_LOAD) == null);
        Notice asked = quiet.getInbox().live("preferred");
        String askedTerms = asked == null ? "" : String.join(" ", asked.getBody());
        check("...yet the bank's letter is restated on the room left, not main's promise: \"" + askedTerms + "\"",
                askedTerms.contains("with warrants on " + Formats.INSTANCE.sum(quiet.preferredOfferWarrantValue())) && !askedTerms.contains(mainWords));
        GovernmentView qv = GovernmentView.of(quiet);
        Notice qBand = standingWealth(quiet);
        String qSaid = qBand == null ? "" : String.join(" ", qBand.getBody());
        check("...the wealth letter is struck on the mended wealth, main's undiluted one settled: \"" + qSaid + "\"",
                qBand != null && qBand.getKey().equals(Inbox.WEALTH_BAND_PREFIX + qv.band())
                && qSaid.contains(GovernmentView.yearsWords(qv.wealthYears())) && !qSaid.contains("194329910.9"));
        double qMeasured = Double.NaN;
        for (Alerts.Reading r : Alerts.measure(quiet)) if (r.kind() == Alerts.Kind.WEALTH) qMeasured = r.value();
        check("...and the alert's month reads the mended wealth, not main's: " + wealthTrendLast(quiet),
                wealthTrendLast(quiet) == qMeasured && wealthTrendLast(quiet) != MAIN_YEARS);
        check("...and the load records the base it assessed: the city is a recorded one from then on",
                Double.isFinite(quiet.getFund().getTransferBase()));
        // REV-FWR1 delta 5 2: an older save's wealth letter is taken again as a month takes it, through the band it holds. The rule's
        // city in debt to half the margin under half a year of its revenue, thin by the bands, its standing letter sound, and
        // nothing for the load to cut (its month's transfer struck again on the fund as it stands): loaded, the letter stays sound,
        // refreshed, and no thin letter is raised.
        Game held = load(7);
        held.getFund().payTransfer(held.fundValue(), held.fundIdleCash(), CityCalendar.yearOf(held.getMonth()));
        double soundAt = GovernmentView.SOUND_MIN * (1 - GovernmentView.BAND_MARGIN / 2);
        for (int i = 0; i < 4; i++) {
            GovernmentView hv = GovernmentView.of(held);
            double over = (hv.wealthYears() - soundAt) * hv.annualRevenue();
            if (!(over > 1e-9 * hv.annualRevenue())) break;
            held.getDebtManager().getDebt().add(new LongTermBond(over, 120, held.getMonth(), .04));
        }
        double heldYears = GovernmentView.of(held).wealthYears();
        Notice wasStanding = standingWealth(held);
        if (wasStanding != null) wasStanding.markResolved(held.getMonth());
        held.getInbox().all().add(new Notice(Inbox.WEALTH_BAND_PREFIX + GovernmentView.Band.SOUND, "Government wealth: sound",
                java.util.List.of("The government holds 0.6 years of its revenue. Its wealth band is sound."), held.getMonth()));
        check(String.format("fixture: an older save whose wealth, %.4f years, is thin by the bands and within the margin of its sound letter",
                heldYears), GovernmentView.bandFor(heldYears) == GovernmentView.Band.THIN
                && GovernmentView.bandFrom(GovernmentView.Band.SOUND, heldYears) == GovernmentView.Band.SOUND);
        held.getFund().forgetTransferBaseForCheck();
        saveRepairFixture(held, 10, "sound legacy wealth letter");
        Game heldBack = loadRepairFixture(10, "sound legacy wealth letter");
        Notice keptBand = standingWealth(heldBack);
        String keptSaid = keptBand == null ? "" : String.join(" ", keptBand.getBody());
        boolean thinRaised = heldBack.getInbox().live(Inbox.WEALTH_BAND_PREFIX + GovernmentView.Band.THIN) != null;
        check("loaded, its sound letter stays sound, refreshed on the wealth, and no thin letter is raised: \"" + keptSaid + "\"",
                heldBack.warrantsCutAtLoadForCheck() == 0 && heldBack.transferCutAtLoadForCheck() == null
                && keptBand != null && keptBand.getKey().equals(Inbox.WEALTH_BAND_PREFIX + GovernmentView.Band.SOUND) && !thinRaised
                && keptSaid.contains(GovernmentView.yearsWords(GovernmentView.of(heldBack).wealthYears())));
        // REV-FWR1 delta 5 3: a small cancellation is counted as it is. The reviewer's bank: warrants on 20.25 of its 100 shares.
        Bank quarter = new Bank();
        quarter.injectCapital(80_000);
        quarter.refresh(1, 10_000_000, 0, 200_000, 0, 0);
        quarter.setMonth(10);
        quarter.issuePreferred(1_000, 1.0, 0, 100);
        quarter.getPreferred().get(0).warrantShares = 20.25;
        double quarterCut = quarter.repairWarrants(100);
        Inbox small = new Inbox();
        small.repairedAtLoad(10, quarterCut, quarter.warrantSharesOut(), 100, 1.0, null, Currency.DANZIK);
        Notice smallLetter = small.live(Inbox.REPAIRED_AT_LOAD);
        String smallSaid = smallLetter == null ? "" : String.join(" ", smallLetter.getBody());
        close("warrants on 20.25 of 100 shares lose a quarter of a share at the load", quarterCut, .25, 1e-12);
        check("...and the letter counts it as it is, 0.25 and not 0: \"" + smallSaid + "\"",
                smallSaid.contains("So 0.25 warrant shares were cancelled") && smallSaid.contains("warrants on 20 shares"));
        // REV-FWR1 delta 6: a carry cut to nothing, the month's due down to what it had paid: the letter says none carries over.
        Inbox none = new Inbox();
        none.repairedAtLoad(10, 0, 0, 100, 0, new double[] { 500, 40, 460, 0, 30, 300, 40 }, Currency.DANZIK);
        Notice noneLetter = none.live(Inbox.REPAIRED_AT_LOAD);
        String noneSaid = noneLetter == null ? "" : String.join(" ", noneLetter.getBody());
        check("a carry cut to nothing reads \"No unpaid amount carries over.\", and nothing of a payment to come: \"" + noneSaid + "\"",
                noneSaid.contains("what the fund had already paid. No unpaid amount carries over.") && !noneSaid.contains("will pay")
                && !noneSaid.contains("carried into next month"));
        GovernmentView view = GovernmentView.of(his);
        Notice band = standingWealth(his);
        check("fixture: mended, the government owes years of its revenue, as his did", view.wealthYears() < -1);
        check("the government's wealth letter is struck again on the mended wealth: " + (band == null ? "none" : band.getTitle()),
                band != null && band.getKey().equals(Inbox.WEALTH_BAND_PREFIX + view.band())
                && String.join(" ", band.getBody()).contains(GovernmentView.yearsWords(view.wealthYears())));
        String line = "";
        for (Alerts.Reading r : Alerts.measure(his)) if (r.kind() == Alerts.Kind.WEALTH) line = r.line();
        String words = GovernmentView.yearsWords(view.wealthYears());
        check("...and its alert reads the same: \"" + line + "\"",
                line.equals(Character.toUpperCase(words.charAt(0)) + words.substring(1)));
        // Re-saved and loaded again, the repaired city is the one the load made: it plays the same next month to the cent. The
        // fund's cash drawn first (REV-FWR1 delta 4 1), which would put the line under what it owes were the load to strike it again.
        his.fundDrawOut(his.getFund().getCash());
        check("fixture: drawn, what the fund holds would put the line under what his city owes",
                mostOwed(his) - his.getFund().getTransferPaid() < his.getFund().getToRaise());
        quietly(() -> his.saveGame(9));
        Game again = load(9);
        check("the repaired city, saved again, loads with nothing more to cancel or cut", again.warrantsCutAtLoadForCheck() == 0
                && again.transferCutAtLoadForCheck() == null
                && again.getBank().warrantSharesOut() == his.getBank().warrantSharesOut()
                && again.getFund().getToRaise() == his.getFund().getToRaise()
                && again.getFund().getTransferBase() == his.getFund().getTransferBase());
        boolean audits = play(back) & play(kept) & play(his) & play(again);
        check("...and the four cities play the next month with their audits closed", audits);
        close("the repaired city and its reload: the fund's worth, to the cent", again.fundValue(), his.fundValue(), MoneyAudit.CENT);
        close("...the fund's cash", again.getFund().getCash(), his.getFund().getCash(), MoneyAudit.CENT);
        close("...the bank's equity", again.getBank().equity(), his.getBank().equity(), MoneyAudit.CENT);
        close("...the treasury", again.getCash(), his.getCash(), MoneyAudit.CENT);
        close("the old save and the rule's, to the cent: the fund's worth", back.fundValue(), kept.fundValue(), MoneyAudit.CENT);
        close("...the bank's equity", back.getBank().equity(), kept.getBank().equity(), MoneyAudit.CENT);
        close("...the treasury", back.getCash(), kept.getCash(), MoneyAudit.CENT);

        // THE EXERCISE AT EXPIRY, still out and in the money (REV-FWR1 3): the city takes the shares its warrants were marked at, and
        // the price moves for them, so its holding is worth after it what it was before.
        quoteAt(x, 10 * ownc);
        int month = bank.getMonth();
        Bank.Preferred first = bank.getPreferred().get(0);
        bank.setMonth(first.warrantsExpire());
        double reach = bank.warrantSharesOut(), strike = first.strike(), s0 = x.cityMark(Equity.BANK), nb = e.getShares(Equity.BANK);
        double h0 = e.getCityShares(Equity.BANK), held0 = h0 * s0 + g.fundWarrantsValue();
        check("fixture: one block holds every warrant out, in the money", first.warrantShares() == reach && reach > 0 && s0 > strike);
        // REV-FWR1 delta 3 4: the player's hand has a share resting on the book at twice the price, which the quote does not read
        // (a resting ask over the last trade bounds nothing); the exercise leaves it as it was placed.
        OrderBook gbook = x.bookOf(Equity.BANK);
        gbook.submit(Exchange.FUND_HAND, OrderBook.Side.SELL, 2 * s0, 1, g.getMonth(), null);
        double taken = g.exerciseWarrantsForCheck();
        boolean asPlaced = false;
        for (OrderBook.Order o : gbook.asks())
            asPlaced |= o.who().equals(Exchange.FUND_HAND) && o.price() == 2 * s0 && o.quantity() == 1;
        check("the order resting on the book, the player's, stays at the price and the count it was placed at", asPlaced);
        double s1 = x.cityMark(Equity.BANK), n1 = e.getShares(Equity.BANK);
        bank.setMonth(month);
        // A cash exercise at the strike and the bank buying back what it was paid at the price after: the shares the city nets.
        double cash = reach * (1 - strike * (nb + reach) / (nb * s0 + strike * reach));
        out.printf("   at expiry: %,.0f new shares on warrants reaching %,.0f, of %,.0f in issue; a share %.4g, then %.4g%n",
                taken, reach, nb, s0, s1);
        close("at expiry the city nets the shares a cash exercise and a buyback at the price after it would leave", taken, cash,
                1e-9 * cash);
        close("...the price of a share moved for them: the bank worth what it was across the new shares", s1, s0 * nb / (nb + taken),
                1e-12 * s0);
        close("...so the city's holding is worth after it what its shares and warrants were before", (h0 + taken) * s1 + g.fundWarrantsValue(),
                held0, 1e-9 * held0);
        check("...and its new shares are on the register", Math.abs(n1 - nb - taken) <= 1e-9 * n1);
        hisTest(g, "the exercise at expiry", broken);

        // THE DESK'S RETIREMENT once the consent has lapsed (REV-FWR1 5): with the warrants on the fifth it may retire none of the
        // bank's own shares however much capital it has; after an offering, no more than leaves them within the fifth.
        Game r = copy();
        Bank rb = r.getBank();
        Exchange rx = r.getExchange();
        Equity re = r.getEquity();
        double rn = re.getShares(Equity.BANK);
        rb.issuePreferred(1_000, rx.price(Equity.BANK) / 1e12, 0, rn);
        rb.setMonth(rb.getMonth() + Bank.PREFERRED_CONSENT_MONTHS);
        takeEquityToOwn(rb, b -> 2 * b.targetEquity() + 1_000);
        double atFifth = rx.deskCanBuy(re, Equity.BANK);
        for (Bank.Preferred p : rb.getPreferred()) p.warrantsOut = false;
        double without = rx.deskCanBuy(re, Equity.BANK);
        for (Bank.Preferred p : rb.getPreferred()) p.warrantsOut = true;
        check("fixture: past the consent, over its target, the desk would buy its own shares back; the warrants sit on the fifth",
                rb.buysBackOwnShares() && without > 0 && Math.abs(rb.warrantSharesOut() - Bank.WARRANT_MAX_SHARE * rn) <= 1e-12 * rn);
        check("with the warrants on the fifth the desk retires none of the bank's shares", atFifth <= 1e-9 * rn);
        double wanted = .05 * rn * rx.price(Equity.BANK);
        handSavingsToTake(r, wanted);
        double raised = r.capitaliseBankForTest(wanted);
        hisTest(r, "an offering", broken);
        double may = rx.deskCanBuy(re, Equity.BANK), room = rb.retireRoom(re.getShares(Equity.BANK));
        check("fixture: the offering raised new shares, so there is room to retire some", raised > 0 && room > 0);
        check("after it the desk retires no more than leaves the warrants within the fifth", may > 0 && may <= room * (1 + 1e-12));
        re.cancelOwn(Equity.BANK, may);
        hisTest(r, "the desk's retirement", broken);

        // THE BUYBACK, once no preferred is left, at a quote a year stale (REV-FWR1 1): every block due and redeemed from its capital
        // over its target, then the warrants at the fund's mark, fair value, never the stale last trade. Its played month may have
        // split or consolidated the shares: the quote is put at the same worth of the bank in its own count.
        Bank bb = back.getBank();
        Exchange bx = back.getExchange();
        double bn = back.getEquity().getShares(Equity.BANK), bheld = back.getEquity().getCityShares(Equity.BANK);
        double bfair = 10 * ownc * nc / bn, breach = bb.warrantSharesOut();
        quoteAt(bx, 10 * bfair);
        bx.bookOf(Equity.BANK).setLastTradeMonthForCheck(back.getMonth() - Exchange.STALE_MARK_MONTHS - 6);
        bx.setFairForCheck(Equity.BANK, bfair);
        check("fixture: the quote is a last trade over a year old at ten times fair value, so the city marks the bank at fair value",
                bx.markedAtFair(Equity.BANK) && bx.price(Equity.BANK) == 10 * bfair && bx.cityMark(Equity.BANK) == bfair);
        bb.setMonth(bb.getPreferred().get(bb.getPreferred().size() - 1).issued() + Bank.PREFERRED_REDEEM_MONTHS);
        double par = bb.preferredOutstanding(), arrears = bb.getPreferredArrears(), warrants = back.fundWarrantsValue();
        double byHand = warrantsByHand(back, bfair), atQuote = back.fundWarrantsValueAt(10 * bfair);
        check("fixture: at the stale quote the warrants would read more than at the mark", atQuote > 1.5 * warrants);
        takeEquityToOwn(bb, b -> b.targetEquity() + 2 * (par + arrears + atQuote));
        double equityBefore = bb.equity(), splitBefore = bb.equitySplitResidual();
        back.settleThePreferred();
        out.printf("   the buyback: $%,.0fk for warrants on %,.0f shares, of a bank with %,.0f in issue at a mark of %.4g (a stale quote of %.4g)%n",
                bb.getWarrantsBoughtBackThisMonth(), breach, bn, bfair, 10 * bfair);
        check("fixture: with every block redeemed, the warrants were bought back and none is left out",
                bb.preferredOutstanding() == 0 && bb.warrantSharesOut() == 0 && warrants > 0);
        close("the bank pays for them the fund's mark at fair value, worked here, not the stale quote", bb.getWarrantsBoughtBackThisMonth(),
                byHand, 1e-9 * Math.max(1, byHand));
        check("...which is no more than the part of the other owners' shares they could ever take",
                bb.getWarrantsBoughtBackThisMonth() <= fair4b() * (bn - bheld) * bfair * (1 + 1e-12));
        close("the bank's equity fell by exactly what it paid", equityBefore - bb.equity(), par + arrears + byHand, 1e-6 * Math.max(1, byHand));
        close("...and its three parts moved by exactly those causes", bb.equitySplitResidual(), splitBefore, 1e-6 * Math.max(1, byHand));

        // REV-FWR1 delta 3 5: the same stale quote with nothing over the bank's target, so the redemption and the buyback are both
        // paid by an offering of new shares to the public. It sells them at the mark the buyback reads, fair value, never at the
        // stale trade, which would sell the subscribers a tenth of the shares their money buys.
        Game o = load(6);
        Bank ob = o.getBank();
        Exchange ox = o.getExchange();
        Equity oe = o.getEquity();
        double on = oe.getShares(Equity.BANK), ofair = 10 * ownc * nc / on;
        quoteAt(ox, 10 * ofair);
        ox.bookOf(Equity.BANK).setLastTradeMonthForCheck(o.getMonth() - Exchange.STALE_MARK_MONTHS - 6);
        ox.setFairForCheck(Equity.BANK, ofair);
        ob.setMonth(ob.getPreferred().get(ob.getPreferred().size() - 1).issued() + Bank.PREFERRED_REDEEM_MONTHS);
        takeEquityToOwn(ob, b -> b.targetEquity());
        double owing = ob.preferredOutstanding() + ob.getPreferredArrears() + o.fundWarrantsValueAt(10 * ofair);
        handSavingsToTake(o, owing);
        check("fixture: a quote a year old at ten times fair value, the bank at its target, every block due",
                ox.markedAtFair(Equity.BANK) && ox.cityMark(Equity.BANK) == ofair && !(ob.equity() > ob.targetEquity() + 1e-9));
        o.settleThePreferred();
        double sold = oe.getShares(Equity.BANK) - on, raisedThere = ob.getRepaymentRaisedThisMonth();
        out.printf("   the offering: $%,.0fk for %,.0f new shares, %.4g a share at a mark of %.4g (a stale quote of %.4g)%n",
                raisedThere, sold, raisedThere / sold, ofair, 10 * ofair);
        check("fixture: the redemption and the buyback were paid by an offering of new shares", raisedThere > 0 && sold > 0
                && ob.preferredOutstanding() == 0 && ob.warrantSharesOut() == 0 && ob.getWarrantsBoughtBackThisMonth() > 0);
        close("the offering that pays for them sells its shares at the mark the buyback reads, fair value, not the stale trade",
                raisedThere / sold, ofair, 1e-9 * ofair);
        hisTest(o, "the buyback paid by an offering", broken);

        check("his test held after every event: " + (broken.isEmpty() ? "all of them" : "broken at " + broken), broken.isEmpty());
    }

    /** The most of the other owners' shares the warrants could ever take: M / (N + M) at M = WARRANT_MAX_SHARE x N. */
    static double fair4b() { return Bank.WARRANT_MAX_SHARE / (1 + Bank.WARRANT_MAX_SHARE); }

    /** The government's wealth in years of its revenue as main's undiluted warrants made it in his city (REV-FWR1). */
    static final double MAIN_YEARS = 194329910.9;

    /**
     * Main's letters on main's figures, as an older save carries them (REV-FWR1 delta 4 2): the bank's offer promising `promise`,
     * the wealth letter at MAIN_YEARS, idle cash, and the WEALTH alert's month taken at that figure.
     */
    static void mainLetters(Game g, String promise) {
        Notice live = g.getInbox().live("preferred");
        if (live != null) live.markResolved(g.getMonth());
        g.getInbox().all().add(new Notice("preferred", "The bank asks the city to buy its preferred shares",
                java.util.List.of("The bank fell under its minimum capital and asks the city to", promise + "."), g.getMonth()));
        Notice standing = standingWealth(g);
        if (standing != null) standing.markResolved(g.getMonth());
        g.getInbox().all().add(new Notice(Inbox.WEALTH_BAND_PREFIX + GovernmentView.Band.HOARDING, "Government wealth: idle cash",
                java.util.List.of("The government holds " + MAIN_YEARS + " years of its revenue. Its wealth band is idle cash."), g.getMonth()));
        for (Alerts.Reading r : Alerts.measure(g)) {
            if (r.kind() != Alerts.Kind.WEALTH) continue;
            Alerts.Reading main = new Alerts.Reading(r.kind(), r.holds(), r.bad(), MAIN_YEARS, r.steps(), r.higherWorse(), r.atLeast(),
                    r.unit(), r.title(), "Holds " + MAIN_YEARS + " years of its revenue", r.count(), r.pages(), r.need(), r.said(), r.headline());
            quietly(() -> g.getAlerts().take(java.util.List.of(main), g.getMonth(), g.getInbox()));
        }
    }

    /** The WEALTH alert's figure for its newest month, as the card's line keeps it: not a number with none. */
    static double wealthTrendLast(Game g) {
        for (Alerts.Standing st : g.getAlerts().all()) {
            if (st.kind() != Alerts.Kind.WEALTH) continue;
            double[] t = st.trend();
            return t.length == 0 ? Double.NaN : t[t.length - 1];
        }
        return Double.NaN;
    }

    /** The government's standing wealth letter (Inbox's), or null. */
    static Notice standingWealth(Game g) {
        Notice found = null;
        for (Notice n : g.getInbox().all()) if (!n.isResolved() && n.getKey().startsWith(Inbox.WEALTH_BAND_PREFIX)) found = n;
        return found;
    }

    /* ================= 5. the repayment ================= */

    /**
     * Section 5's city with the par issued at its third anniversary: the city given a fifth of the common after it when
     * `cityFifth`, and the bank's equity taken to `ofTarget` of its target.
     */
    static Game repaymentFixture(double par, boolean cityFifth, double ofTarget) {
        Game g = copy();
        Bank bank = g.getBank();
        Equity reg = g.getEquity();
        int m = g.getMonth();
        bank.setMonth(m - Bank.PREFERRED_REDEEM_MONTHS);
        bank.issuePreferred(par, g.getExchange().price(Equity.BANK), 0, reg.getShares(Equity.BANK));
        bank.setMonth(m);
        if (cityFifth) reg.issueToCityRescue(Equity.BANK, .25 * reg.getShares(Equity.BANK));
        takeEquityToOwn(bank, own -> ofTarget * own.targetEquity());
        return g;
    }

    /**
     * The bank's shares in issue after `twin` offers `amount` of new common alone at the city's mark, as the repayment's offerings
     * sell (REV-FWR1 delta 3 5), its households handed savings to take `savings`.
     */
    static double sharesAfterOffering(Game twin, double amount, double savings) {
        handSavingsToTake(twin, savings);
        double raised = twin.capitaliseBankForTest(amount, twin.getExchange().cityMark(Equity.BANK));
        check("the twin's offering raised the whole of it", Math.abs(raised - amount) <= 1e-6);
        return twin.getEquity().getShares(Equity.BANK);
    }

    /**
     * HOUSEHOLDS THAT WOULD TAKE THE WHOLE OFFERING THEMSELVES (FS13, 2026-11-20; PK1). The households buy what is offered out of the savings past
     * three months of their take-home, SHARE_OF_EXCESS of it, and only the cells without a debt, a lockout or a short (HouseholdBalance.subscribe()); the
     * world buys the rest only if the bank's last twelve months' payout beats its own rate by FOREIGN_PREMIUM (Equity.offer()), which is the played
     * bank's record. A flat $1,000 a household took the whole offering at one month count and $472k of $1,150k at two others, the world refusing the
     * rest. Each cell with people in it is handed the cushion and enough past it that its own share of the excess alone is the amount, so whichever
     * cells the subscription finds eligible, the households take it all and the world's record is not asked. Outside the audited pools, between presses.
     */
    static void handSavingsToTake(Game g, double amount) {
        for (Household cell : g.getHouseholdBalance().cellsForMarket()) {
            if (cell.isEmpty()) continue;
            cell.savings += HouseholdBalance.SHARE_CUSHION_MONTHS * Math.max(0, cell.disposable)
                    + amount / (HouseholdBalance.SHARE_OF_EXCESS * cell.households);
        }
    }

    /**
     * THE PREFERRED REPAID AT ITS THIRD ANNIVERSARY (Jerus: "Sell new shares
     * to repay"): whole, at par with its unpaid dividends, from the bank's
     * capital over its target and then an offering of new common to the
     * public; the warrants after the last block, at their fair value.
     */
    static void theRepayment() {
        out.println("\n--- 5. repaid at its third anniversary: its capital over target, then new shares to the public ---");

        // (a) Out of its capital over its target, with a month's dividend owed, and the warrants after it.
        Game g = copy();
        Bank bank = g.getBank();
        int m = g.getMonth();
        double price = g.getExchange().price(Equity.BANK);
        double par = 1_000;
        bank.setMonth(m - Bank.PREFERRED_REDEEM_MONTHS);
        bank.issuePreferred(par, price, 0, g.getEquity().getShares(Equity.BANK));
        bank.setMonth(m - 1);
        takeEquityToOwn(bank, own -> own.targetEquity());
        bank.payPreferredDividends();
        double arrears = bank.getPreferredArrears();
        bank.setMonth(m);
        check("fixture: a block three years old, a month's dividend on it unpaid",
                arrears > 0 && bank.getPreferred().get(0).due(m) && !bank.getPreferred().get(0).due(m - 1));
        double warrants = g.fundWarrantsValue();
        takeEquityToOwn(bank, own -> own.targetEquity() + 2 * (par + arrears + warrants));
        double equityBefore = bank.equity(), sharesBefore = g.getEquity().getShares(Equity.BANK);
        double fundBefore = g.getFund().getCash(), split = bank.equitySplitResidual();
        g.settleThePreferred();
        check("at its third anniversary a block is redeemed whole", bank.preferredOutstanding() == 0);
        close("...at par with its unpaid dividends, to the city's fund",
                g.getFund().getCash() - fundBefore - warrants, par + arrears, 1e-9);
        check("...out of its capital over its target: nothing raised, no new share",
                bank.getRepaymentRaisedThisMonth() == 0 && g.getEquity().getShares(Equity.BANK) == sharesBefore);
        check("its unpaid dividends paid with it, as a dividend", bank.getPreferredArrears() == 0
                && Math.abs(bank.getPreferredDividendsThisMonth() - arrears) < 1e-9);
        check("...and the city's consent lifts with it", !bank.inConsentPeriod());
        check("fixture: its warrants were worth something", warrants > 0);
        close("with no preferred left, the warrants are bought back at their fair value",
                bank.getWarrantsBoughtBackThisMonth(), warrants, 1e-9);
        check("...and nothing is left out", bank.warrantSharesOut() == 0 && bank.getPreferred().isEmpty());
        close("the bank's equity fell by exactly what it paid", equityBefore - bank.equity(), par + arrears + warrants, 1e-6);
        close("...and its three parts moved by exactly those causes: par off the preferred, the dividend out of"
                + " retained, the warrants off paid-in", bank.equitySplitResidual(), split, 1e-6);

        // (b) Nothing over its target: an offering to the public for all of it, and the city's stake diluted.
        // The city holds a fifth of the common (a fixture of a holding), and the households have
        // savings past their cushion to buy with - outside the audited pools, between presses.
        Game h = repaymentFixture(par, true, 1);
        Bank hb = h.getBank();
        Equity reg = h.getEquity();
        double s0 = reg.getShares(Equity.BANK), city0 = reg.getCityShares(Equity.BANK), hReach = hb.warrantSharesOut();
        // REV-FWR1 4 and 8: the buyback values the warrants at the city's mark on the register as it stands after the par's own
        // offering, whose new shares raise the other owners' part of the bank the warrants are diluted against. That register is
        // read apart, from a twin of this city that offers the par alone before anything values a warrant, and the warrants are
        // worked by hand on it: (N - H) / (N + M) of the calls, at the twin's N.
        double hCalls = callsByHand(h, h.getExchange().cityMark(Equity.BANK));
        double n1 = sharesAfterOffering(repaymentFixture(par, true, 1), par, par + hCalls);
        double hWarrants = hCalls * (n1 - city0) / (n1 + hReach);
        handSavingsToTake(h, par + hCalls);
        double abroad0 = reg.getForeignShares(Equity.BANK), home0 = h.getHouseholdBalance().sharesHeld(Equity.BANK);
        double hFund = h.getFund().getCash(), hSplit = hb.equitySplitResidual();
        h.settleThePreferred();
        double raised = hb.getRepaymentRaisedThisMonth();
        double s1 = reg.getShares(Equity.BANK);
        out.printf("   no spare capital: raised $%,.0fk in new shares for $%,.0fk of preferred and $%,.0fk of warrants;"
                        + " shares %,.1f -> %,.1f, the city's stake %.1f%% -> %.1f%%%n",
                raised, par, hWarrants, s0, s1, city0 / s0 * 100, h.cityStakeInBank() * 100);
        check("with nothing over its target, it is still redeemed whole", hb.preferredOutstanding() == 0);
        close("...by an offering sized to what it owes: the par, then the warrants' value on the register the par's shares left",
                raised, par + hWarrants, 1e-6);
        close("...whose shares went to the households and the world",
                (h.getHouseholdBalance().sharesHeld(Equity.BANK) - home0) + (reg.getForeignShares(Equity.BANK) - abroad0),
                s1 - s0, 1e-9);
        check("...none to the city", reg.getCityShares(Equity.BANK) == city0 && s1 > s0);
        close("so the city's stake fell by exactly the dilution", h.cityStakeInBank(), city0 / s1, 1e-12);
        close("the fund was paid the par and the warrants", h.getFund().getCash() - hFund, par + hWarrants, 1e-6);
        close("the bank ends at its target, where it began", hb.equity(), hb.targetEquity(), 1e-6);
        close("...its three parts still footing: the new common paid in, the par off the preferred",
                hb.equitySplitResidual(), hSplit, 1e-6);

        // (b2) Under its target at the anniversary: the offering pays the whole of it and the bank
        // ends where it was - the repayment spends only what is over the target, and the offering
        // is not a recapitalisation.
        Game w = repaymentFixture(par, false, .8);
        Bank wb = w.getBank();
        // ...the warrants worked by hand on the register a twin's offering of the par alone leaves, as in (b).
        double wCalls = callsByHand(w, w.getExchange().cityMark(Equity.BANK)), wCity = w.getEquity().getCityShares(Equity.BANK);
        double wn = sharesAfterOffering(repaymentFixture(par, false, .8), par, par + wCalls);
        double wWarrants = wCalls * (wn - wCity) / (wn + wb.warrantSharesOut());
        handSavingsToTake(w, par + wCalls);
        double wEquity = wb.equity();
        w.settleThePreferred();
        check("under its target, it is redeemed whole all the same", wb.preferredOutstanding() == 0);
        close("...the offering raising exactly what it pays", wb.getRepaymentRaisedThisMonth(), par + wWarrants, 1e-6);
        close("...and its equity where it was, still under its target", wb.equity(), wEquity, 1e-6);

        // (c) Played, with a save in the middle: the month repays it, raises what its capital does not
        // cover, and its audit closes; a reload does the same month the same way.
        Game p = copy();
        Bank pb = p.getBank();
        int pm = p.getMonth();
        double big = .1 * pb.equity();
        pb.setMonth(pm + 1 - Bank.PREFERRED_REDEEM_MONTHS);
        pb.issuePreferred(big, p.getExchange().price(Equity.BANK), 0, p.getEquity().getShares(Equity.BANK));
        pb.setMonth(pm);
        for (Household cell : p.getHouseholdBalance().cellsForMarket()) {
            if (!cell.isEmpty()) cell.savings += 1_000;
        }
        takeEquityToOwn(pb, own -> own.targetEquity());
        quietly(() -> p.saveGame(4));
        Game q = ShortSellingCheck.lineOff(new Game(files));
        q.holdCausesOfDeathOff();   // R0b call 7: as the city (main()); the hold is not saved
        quietly(() -> q.loadGameSave(4));
        close("a save before the anniversary carries the block", q.getBank().preferredOutstanding(), big, 1e-9);
        check("played: the month it comes due, its audit closes", play(p));
        check("...and the preferred is repaid", pb.preferredOutstanding() == 0 && pb.getPreferredRedeemedThisMonth() > 0);
        check("...partly with new shares sold that month", pb.getRepaymentRaisedThisMonth() > 0);
        check("the reloaded city's month closes too", play(q));
        close("...and repays the same", q.getBank().getPreferredRedeemedThisMonth(), pb.getPreferredRedeemedThisMonth(), 1e-9);
        close("...raising the same", q.getBank().getRepaymentRaisedThisMonth(), pb.getRepaymentRaisedThisMonth(), 1e-9);
        close("...to the same shares in issue", q.getEquity().getShares(Equity.BANK), p.getEquity().getShares(Equity.BANK), 1e-9);
        close("...and the same fund", q.getFund().getCash(), p.getFund().getCash(), 1e-6);

        // (d) An offering the public takes only half of pays half - the dividends first - and the block
        // stays due; the warrants' likewise buys back half of them; a bank that is not standing makes no
        // offering at all.
        Bank u = new Bank();
        u.injectCapital(80_000);
        u.refresh(1, 10_000_000, 0, 200_000, 0, 0);
        u.setMonth(100);
        double uShares = 600;   // FWR1: a bank of 600 shares, so the warrants' 75 dilute them by a ninth
        u.issuePreferred(1_000, 2.0, 0, uShares);
        u.setMonth(100 + Bank.PREFERRED_REDEEM_MONTHS);
        takeEquityToOwn(u, own -> own.targetEquity());
        // REV-FWR1 4: every offering issues its shares at 3 a share, so the register moves as the bank's would.
        double[] uReg = { uShares };
        double[] half = u.redeemDuePreferred(x -> { u.injectCapital(0, x / 2); uReg[0] += x / 2 / 3; return x / 2; });
        close("an offering half taken up repays half", half[1], 500, 1e-9);
        check("...and the rest stays due, to be repaid the next month", Math.abs(u.preferredOutstanding() - 500) < 1e-9
                && u.getPreferred().get(0).due(100 + Bank.PREFERRED_REDEEM_MONTHS));
        close("...when it is", u.redeemDuePreferred(x -> { u.injectCapital(0, x); uReg[0] += x / 3; return x; })[1], 500, 1e-9);
        // ...and so are the warrants: an offering half taken up buys back half their value, every block cut
        // by the same fraction, and pays out all it raised - none of it is kept as the bank's capital. Diluted
        // (FWR1), half their value is not half their shares: what is left is worth exactly the half not paid, on the register
        // after the offering's new shares (REV-FWR1 4).
        double wAll = u.warrantValue(3, .3, .03, uReg[0], 0), uEquity = u.equity();
        check("fixture: with the preferred gone its warrants are worth something, and nothing is over its target",
                u.preferredOutstanding() == 0 && wAll > 0 && !(uEquity > u.targetEquity() + 1e-9));
        check("fixture: on a bank of 600 shares their dilution is real", wAll < .95 * u.warrantValue(3, .3, .03, 1e12, 0));
        int shortBefore = u.getRepaymentShortLifetime();
        double regBefore = uReg[0];
        double wHalf = u.repurchaseWarrants(3, .3, .03, () -> uReg[0], () -> 0,
                x -> { u.injectCapital(0, x / 2); uReg[0] += x / 2 / 3; return x / 2; });
        check("fixture: the offering issued new shares", uReg[0] > regBefore);
        close("an offering half taken up for the warrants buys back half their value", wHalf, wAll / 2, 1e-9);
        close("...every block cut alike, so what is left out is worth exactly the half not paid, on the register after the offering",
                u.warrantValue(3, .3, .03, uReg[0], 0), wAll / 2, 1e-9);
        close("...and pays out all it raised: the bank's equity where it was", u.equity(), uEquity, 1e-9);
        check("...counted as a repayment left part-paid", u.getRepaymentShortLifetime() == shortBefore + 1);
        close("the rest the next month", u.repurchaseWarrants(3, .3, .03, () -> uReg[0], () -> 0,
                x -> { u.injectCapital(0, x); uReg[0] += x / 3; return x; }), wAll / 2, 1e-9);
        check("...and none is left out", u.warrantSharesOut() == 0 && u.getPreferred().isEmpty());
        Bank f = new Bank();
        f.injectCapital(80_000);
        f.refresh(1, 10_000_000, 0, 200_000, 0, 0);
        f.setMonth(100);
        f.issuePreferred(1_000, 2.0, 0, 1_000_000);
        f.setMonth(100 + Bank.PREFERRED_REDEEM_MONTHS);
        takeEquityTo(f, -500);
        f.resolveIfFailed();
        final boolean[] asked = new boolean[1];
        double[] frozen = f.redeemDuePreferred(x -> { asked[0] = true; return x; });
        check("a failed bank repays nothing and offers no share", frozen[1] == 0 && !asked[0]
                && f.preferredOutstanding() == 1_000);
    }

    /* ================= 6. the offer ================= */

    /** The bank taken to half its own minimum, as the move leaves it, and `lower` more. */
    static void takeToHalfItsMinimumPlus(Bank bank, double lower) {
        takeEquityToOwn(bank, own -> .5 * own.minimumEquity() + lower);
    }

    /**
     * The `lower`, from the guess given, that a month leaves the bank standing and under its minimum (FS13, 2026-11-20): tried on reloads of `g` saved
     * as it stands, each one taken to half its minimum plus the guess and played, the guess moved by how far the month left it from half its minimum.
     * The last guess after eight tries if none stood under, which the section's own fixtures then fail on.
     */
    static double startThatLeavesUnder(Game g, double lower) {
        quietly(() -> g.saveGame(5));
        for (int i = 0; i < 8; i++) {
            Game probe = ShortSellingCheck.lineOff(new Game(files));
            probe.holdCausesOfDeathOff();   // R0b call 7: as the city (main()); the hold is not saved
            quietly(() -> probe.loadGameSave(5));
            Bank pb = probe.getBank();
            takeToHalfItsMinimumPlus(pb, lower);
            play(probe);
            if (!pb.isInsolvent() && pb.equity() > 0 && pb.equity() < pb.minimumEquity()) return lower;
            lower += .5 * pb.minimumEquity() - pb.equity();
        }
        return lower;
    }

    static void theOffer() {
        out.println("\n--- 6. the offer: in the inbox, a quarter after it is declined, and through a save ---");
        /*
         * ...AT HALF ITS MINIMUM AS THE MONTH WILL LEAVE IT (0.7.17). The bank
         * was taken to half its minimum at the top of the month, and the
         * month did the rest. Since every building gets the crew it can use
         * (BuildingManager, EVERY BUILDING GETS THE CREW IT CAN USE) this
         * town's month seventy-four provisions $613k against a borrower's
         * loans, a one-off - it was $1k to $4k a month either side - and at
         * half its minimum that took the bank under water: insolvent, which
         * is sections 1 and 2's case, not an offer. So the same month is run
         * first on a copy, and the bank is taken to half its minimum as that
         * month leaves it. The premise - a standing bank under its minimum
         * asks - is untouched.
         */
        Game dry = copy();
        double dryBefore = dry.getBank().equity();
        play(dry);
        double monthMoves = dry.getBank().equity() - dryBefore;
        /*
         * ...AND THE START THAT LEAVES IT THERE, FOUND ON A RELOAD OF THE GAME ITSELF (FS13, 2026-11-20; PK1). The month the dry run measured is the
         * month of a bank at its full equity; the bank started at half its minimum does not lose the same (the town played to month 60 lost $71.8k
         * dry and $55.8k from there, and ended at $26.3k over a minimum of $20.7k, not under it), nor does the next month of the quarter lose what
         * the first did. So before each month the start is found on a reload of the game as it stands: moved by what the month left the bank short
         * of half its minimum, until the month ends it under its minimum and standing - a few months on reloads, the fixed-point move
         * takeEquityToOwn() makes for the minimum - and a bank no start could leave there fails the fixtures below.
         */
        Game g = copy();
        Bank bank = g.getBank();
        double lower = startThatLeavesUnder(g, -Math.min(0, monthMoves));
        takeToHalfItsMinimumPlus(bank, lower);
        play(g);
        check("fixture: the bank stands, under its minimum, at the month's end",
                bank.getBranches() >= 1 && !bank.isInsolvent() && bank.equity() > 0 && bank.equity() < bank.minimumEquity());
        check("a standing bank under its minimum asks, at the month's end", g.isPreferredOfferPending()
                && g.getFund().getOfferMonth() == g.getMonth());
        check("...and the inbox has it, the popup Jerus asked for", g.getInbox().live("preferred") != null);
        g.declinePreferredOffer();
        int declined = g.getMonth();
        /*
         * ...AND KEPT STANDING THROUGH THE QUARTER, RE-CAUSED (0.7.19). Its
         * branch paid its template's operating cost in 0.7.19's first pass
         * (Bank, payRunning()), and at this size the bank lost about $210k a
         * month (measured then): from half its minimum it was insolvent the
         * month after the city declined - a failed bank, sections 1 and 2's
         * case, which asks for nothing. So each month of the quarter starts
         * it where the first did, at half its minimum less a month of what
         * the month does to it, and it stands under its minimum through all
         * three. (Since the revision, "Exempt first branch", the charter pays
         * none of that cost; the quarter is kept as it was re-caused.)
         */
        boolean stoodUnder = true;
        for (int i = 0; i < 2; i++) {
            takeToHalfItsMinimumPlus(bank, startThatLeavesUnder(g, lower));
            play(g);
            stoodUnder &= !bank.isInsolvent() && bank.equity() > 0 && bank.equity() < bank.minimumEquity();
        }
        check("fixture: it stood, under its minimum, at the end of both months", stoodUnder);
        check("declined, it does not ask for two months", !g.isPreferredOfferPending());
        takeToHalfItsMinimumPlus(bank, startThatLeavesUnder(g, lower));
        play(g);
        check("...and asks again a quarter after", g.isPreferredOfferPending() && g.getMonth() - declined == TreasuryFund.OFFER_AGAIN_MONTHS);
        quietly(() -> g.saveGame(2));
        Game back = ShortSellingCheck.lineOff(new Game(files));
        back.holdCausesOfDeathOff();   // R0b call 7: as the city (main()); the hold is not saved
        quietly(() -> back.loadGameSave(2));
        check("a pending offer survives a save, its month and the refusal before it",
                back.isPreferredOfferPending() && back.getFund().getOfferMonth() == g.getFund().getOfferMonth()
                        && back.getFund().getDeclinedMonth() == declined);
    }

    /* ================= 7. the dial ================= */

    static void theDial() {
        out.println("\n--- 7. the dial: a share of the year's surplus, the floor, and the surplus used once ---");
        double[] zero = TreasuryFund.payIn(0, 1_000, 1_000, 10_000, 100);
        double[] whole = TreasuryFund.payIn(1, 1_000, 1_000, 10_000, 100);
        double[] triple = TreasuryFund.payIn(TreasuryFund.MAX_DIAL, 1_000, 1_000, 10_000, 100);
        check("at 0 it takes nothing", zero[0] == 0 && zero[1] == 0);
        check("at 100% it takes the year's surplus, all from the surplus", whole[0] == 1_000 && whole[1] == 0);
        check("at 300% three times it, the extra from the treasury's cash", triple[0] == 1_000 && triple[1] == 2_000);
        double[] floored = TreasuryFund.payIn(TreasuryFund.MAX_DIAL, 1_000, 1_000, 1_800, 100);
        close("never taking the treasury under a month of its spending", floored[0] + floored[1], 1_700, 1e-9);
        check("...the surplus's part first", floored[0] == 1_000);
        double[] deficit = TreasuryFund.payIn(TreasuryFund.MAX_DIAL, -500, 0, 10_000, 100);
        check("a deficit year saves nothing", deficit[0] == 0 && deficit[1] == 0);
        double[] used = TreasuryFund.payIn(1, 1_000, 300, 10_000, 100);
        close("...and what the rollover already netted of it is not taken again", used[0], 300, 1e-9);
        close("through the year the rollover leaves the dial's share of the year so far",
                TreasuryFund.reservedFor(.5, 800), 400, 1e-9);
        check("...nothing at a dial of 0, which is 0.7.13's rollover", TreasuryFund.reservedFor(0, 800) == 0);

        // In a city: December closes, the next press pays in before the rollover.
        Game g = copy();
        g.setFundDial(1);
        int guard = 0;
        while (CityCalendar.monthOfYear(g.getMonth()) != 12 && guard++ < 24) play(g);
        double year = g.surplusOverLastYear();
        double unused = year - g.getRollover().usedInYear(g.getMonth());
        double floor = g.monthOfSpending();
        double cash = g.getCash();
        double[] expect = TreasuryFund.payIn(1, year, unused, cash, floor);
        int yearEnd = g.getMonth();
        out.printf("   m%d, December: the year's surplus $%,.0fk, a month's spending $%,.0fk, the treasury $%,.0fk%n",
                yearEnd, year, floor, cash);
        play(g);
        TreasuryFund f = g.getFund();
        check("the press after December closed paid the dial's share in", f.getLastPayInMonth() == yearEnd);
        close("...what the rule says, from the surplus", f.getLastPayInFromSurplus(), expect[0], 1e-6);
        check("...entered on the rollover's ledger, so the rollover cannot net it again",
                expect[0] <= 0 || g.getRollover().usedInYear(yearEnd + 1) >= expect[0] - 1e-6);
    }

    /* ================= 8. the rule ================= */

    /**
     * THE DESK HOLDS NOTHING, CAUSED (FS13, 2026-11-20; PK1). A rule's bid at the desk's ask is met by the desk's inventory first, and the town's desk holds nearly
     * the whole of some companies (Exchange.postDesk() offers all it holds at the ask): on 60 months of founding it held 49,152 of Industry's 50,160 shares
     * and the fund's bid for them was filled whole, while Construction's, the Bank's and Freight's, where it held nothing, rested. Every listed company's desk
     * inventory is handed to the world, the register's other explicit holder (the households' holding is the rest, so the register's identity is kept; BankFailureCheck
     * moves the world's and the desk's shares the same way), so the desk has nothing to meet a bid with and the rule's bid rests in what the others do not offer.
     */
    static void emptyTheDesk(Game g) {
        Equity reg = g.getEquity();
        for (int c = 0; c < Sectors.KEYS.length; c++) {
            double held = Math.max(0, reg.getDealerShares(c));
            if (c == Equity.BANK || !(held > 0)) continue;
            reg.moveDesk(c, -held);
            reg.moveForeign(c, held);
        }
    }

    /**
     * THE HOUSEHOLDS HOLD AT LEAST `share` OF A COMPANY, CAUSED (FS13, 2026-11-20; PK1): what they lack is taken from the desk's inventory and then from the world's, as
     * holdings handed over whole - the cells' count a household up by the same, no money moved, the register's identity kept (the households' holding is what the
     * desk's, the world's and the fund's leave of the shares in issue, Equity.domesticShares()). False when the desk's and the world's together hold less than they lack.
     */
    static boolean handTheHouseholds(Game g, int c, double share) {
        Equity reg = g.getEquity();
        double lack = share * reg.getShares(c) - g.getHouseholdBalance().sharesHeld(c);
        if (lack <= 0) return true;
        double fromDesk = Math.min(lack, Math.max(0, reg.getDealerShares(c)));
        double fromWorld = Math.min(lack - fromDesk, Math.max(0, reg.getForeignShares(c)));
        if (fromDesk + fromWorld < lack * (1 - 1e-12)) return false;
        double people = 0;
        for (Household cell : g.getHouseholdBalance().cellsForMarket()) if (!cell.isEmpty()) people += cell.households;
        if (!(people > 0)) return false;
        reg.moveDesk(c, -fromDesk);
        reg.moveForeign(c, -fromWorld);
        for (Household cell : g.getHouseholdBalance().cellsForMarket()) if (!cell.isEmpty()) cell.shares[c] += lack / people;
        return true;
    }

    static void theRule() {
        out.println("\n--- 8. the rule: 70/30, the 10% limit, the band, and cash that waits ---");
        Game g = copy();
        Equity register = g.getEquity();
        // FS13, 2026-11-20: THE DESK HOLDS NOTHING (PK1), so a rule bid has nothing of its inventory to fill against and rests (emptyTheDesk()).
        emptyTheDesk(g);
        double lump = 1_000_000;
        g.setCashForTest(g.getCash() + lump);
        g.fundPayIn(lump);
        play(g);
        TreasuryFund f = g.getFund();
        Exchange ex = g.getExchange();
        double shares = g.fundMarketSharesValue(), bonds = g.fundBondsValue(), cash = f.getCash();
        double v = shares + bonds + cash;
        double bidShares = 0;
        boolean capped = true;
        for (int c = 0; c < Equity.COMPANIES.length; c++) {
            double resting = ex.bookOf(c).resting(Exchange.FUND, OrderBook.Side.BUY);
            bidShares += resting * ex.fair(c);
            capped &= register.getCityMarketShares(c) + resting
                    <= TreasuryFund.OWNERSHIP_LIMIT * register.getShares(c) + 1e-6;
        }
        out.printf("   after a step: shares $%,.0fk held and $%,.0fk bid, bonds $%,.0fk, cash $%,.0fk%n",
                shares, bidShares, bonds, cash);
        check("it bids for shares up to 70% of its market book and cash, and no further",
                shares + bidShares <= TreasuryFund.EQUITY_WEIGHT * v + 1e-6 * v);
        check("...never for more than 10% of any company", capped);
        check("what does not fit waits as its cash", cash > 0);
        check("...and nothing was lost in the placing: at the marks it is what was paid in, less its transfer",
                v + f.getTransferPaid() >= lump * (1 - 1e-9));
        // THE RULE'S BID (0.7.48, C3): at the desk's ask as postDesk() strikes it - fair value plus half the
        // spread, the cheapest price anybody stands ready to sell at - not at fair value, where it met nobody.
        int ruleBids = 0;
        boolean atTheAsk = true;
        for (int c = 0; c < Equity.COMPANIES.length; c++) {
            for (OrderBook.Order b : ex.bookOf(c).bids()) {
                if (!b.who().equals(Exchange.FUND)) continue;
                ruleBids++;
                atTheAsk &= b.price() == ex.fair(c) * (1 + Exchange.SPREAD / 2);
            }
        }
        check("fixture: the rule's bids rest on the books, the desk holding nothing to fill them with", ruleBids > 0);
        check("the rule's bid stands at the desk's ask", atTheAsk && TreasuryFund.RULE_PREMIUM == Exchange.SPREAD / 2);

        // The band: the fund given its market book in shares and no cash.
        Game h = copy();
        Equity reg = h.getEquity();
        int company = -1;
        // ...the largest by its shares of those listed besides the Bank, the households handed 15% of it (EM2; FS13, 2026-11-20, PK1): what the fixtures below hand the
        // fund is the households' to hand, and the largest by its shares alone was a company the desk holds nearly all of, since the quote moved the splits - so
        // what they lack of 15% is handed them out of the desk's inventory and the world's (handTheHouseholds()), not looked for in the town's holders.
        for (int c = 0; c < Sectors.KEYS.length; c++) {
            if (c != Equity.BANK && reg.getShares(c) > 0 && h.getExchange().fair(c) > 0
                    && (company < 0 || reg.getShares(c) > reg.getShares(company))) company = c;
        }
        close("the excess is what takes it back to 70%", TreasuryFund.sharesOver(80, 10, 10), 80 - 70, 1e-12);
        check("...and inside the band nothing is sold", TreasuryFund.sharesOver(74, 16, 10) == 0
                && TreasuryFund.bondsOver(66, 24, 10) == 0);
        close("four points under 70%, it sells the bonds over their 30%", TreasuryFund.bondsOver(60, 40, 0), 10, 1e-12);
        check("...but a fund short of shares only for want of a seller sells nothing", TreasuryFund.bondsOver(10, 0, 90) == 0);

        check("fixture: a listed company the households hold 15% of", company >= 0 && handTheHouseholds(h, company, .15));
        if (company < 0) return;
        double take = .05 * reg.getShares(company);
        double households = h.getHouseholdBalance().sharesHeld(company);
        check("fixture: a listed company whose households can hand the fund 5% of it", households >= take);
        // The households hand it over whole-cell by share: the register's
        // identity kept, no money moved - a fixture of a holding, not a trade.
        double k = 1 - take / households;
        for (Household cell : h.getHouseholdBalance().cellsForMarket()) cell.shares[company] *= k;
        reg.moveCity(company, take);
        play(h);
        double left = reg.getCityMarketShares(company);
        double asked = h.getExchange().bookOf(company).resting(Exchange.FUND, OrderBook.Side.SELL);
        out.printf("   the fund held %,.0f shares and nothing else; after the step %,.0f, and %,.0f asked%n",
                take, left, asked);
        check("over 74% in shares, it asks for the excess", asked > 0 || left < take);
        final int listed = company;
        check("...at fair value", h.getExchange().bookOf(listed).asks().stream()
                .filter(o -> o.who().equals(Exchange.FUND)).allMatch(o -> Math.abs(o.price() - h.getExchange().fair(listed)) < 1e-12));
        // The band's two triggers, exactly: GPFG's 74% and four points under 70%.

        // Over the limit without buying - a company's buyback retires shares under the fund -
        // with its mix inside the band: it offers a tenth of the excess over 10% a month
        // (LIMIT_SALE_SHARE, RB1), first of the month's posts, and only that.
        Game o = copy();
        Equity ro = o.getEquity();
        double over = .15 * ro.getShares(company);
        double inIssueO = ro.getShares(company);
        // FS13, 2026-11-20: the households are handed twice the 15% it takes, as the copy above is handed its 15%, so what they give is theirs to give (handTheHouseholds()).
        handTheHouseholds(o, company, 2 * .15);
        double theirs = o.getHouseholdBalance().sharesHeld(company);
        check("fixture: the households can hand the fund 15% of the company", theirs >= over);
        double ko = 1 - over / theirs;
        for (Household cell : o.getHouseholdBalance().cellsForMarket()) cell.shares[company] *= ko;
        ro.moveCity(company, over);
        double lump2 = 4 * over * o.getExchange().fair(company);
        o.setCashForTest(o.getCash() + lump2);
        o.fundPayIn(lump2);
        check("fixture: its shares are inside the band, so it has no mix to sell for",
                TreasuryFund.sharesOver(over * o.getExchange().price(company), 0, lump2) == 0);
        int monthO = o.getMonth();
        play(o);
        double leftO = ro.getCityMarketShares(company);
        double askedO = o.getExchange().bookOf(company).resting(Exchange.FUND, OrderBook.Side.SELL);
        double offeredO = soldOrAsked(o, company, over);
        final int listedO = company;
        // ...what filled of it is on the fund's record at the price it filled at: the rule's rows for the company since the step began.
        double filledUnits = 0, filledMoney = 0;
        for (FundLedger.Activity a : o.getFund().getLedger().getActivity()) {
            if (a.month >= monthO && !a.hand && FundLedger.SELL.equals(a.kind) && FundLedger.shareKey(Equity.COMPANIES[company]).equals(a.key)) {
                filledUnits += a.units; filledMoney += a.money;
            }
        }
        out.printf("   its record: %.4f shares sold for %.4f%n", filledUnits, filledMoney);
        out.printf("   the fund held 15%% of %s; after the step %.4f%%, %.4f%% of it asked, %.4f%% sold or asked of %.4f%% expected; shares %,.0f then %,.0f%n",
                Equity.COMPANIES[company], leftO / ro.getShares(company) * 100, askedO / ro.getShares(company) * 100,
                offeredO / ro.getShares(company) * 100, TreasuryFund.limitSale(over, inIssueO) / ro.getShares(company) * 100,
                inIssueO, ro.getShares(company));
        close("over 10% of a company, it offers a tenth of the excess (LIMIT_SALE_SHARE) a month", offeredO,
                TreasuryFund.limitSale(over, inIssueO), 1e-6 * inIssueO);
        // RB3: at the market - the book's last trade held between the desk's bid and fair value (ExchangeCheck 7c holds each side of it).
        double fairO = o.getExchange().fair(listedO), bidO = fairO * (1 - TreasuryFund.RULE_PREMIUM);
        check("...at the market: the last trade, held between the desk's bid and fair value (RB3)", o.getExchange().bookOf(listedO).asks().stream()
                .filter(a -> a.who().equals(Exchange.FUND)).allMatch(a -> a.price() >= bidO * (1 - 1e-12) && a.price() <= fairO * (1 + 1e-12))
                && (filledUnits <= 0 || (filledMoney / filledUnits >= bidO * (1 - 1e-9) && filledMoney / filledUnits <= fairO * (1 + 1e-9)))
                && (askedO > 0 || filledUnits > 0));
    }

    /* ================= 8b. the city's mark (0.7.48, C4) ================= */

    static void theStaleMark() {
        out.println("\n--- 8b. the city's mark: a quote that is a last trade a year old gives way to fair value; a bid and an ask resting do not ---");
        Game g = copy();
        Equity reg = g.getEquity();
        Exchange ex = g.getExchange();
        int company = -1;
        for (int c = 0; c < Sectors.KEYS.length; c++) {
            if (reg.getShares(c) > 0 && ex.hasTraded(c) && ex.lastTrade(c) != ex.fair(c)
                    && g.getHouseholdBalance().sharesHeld(c) >= .05 * reg.getShares(c)
                    && (company < 0 || reg.getShares(c) > reg.getShares(company))) company = c;
        }
        check("fixture: a listed company that has traded away from its fair value", company >= 0);
        double take = .05 * reg.getShares(company), households = g.getHouseholdBalance().sharesHeld(company);
        double keep = 1 - take / households;
        for (Household cell : g.getHouseholdBalance().cellsForMarket()) cell.shares[company] *= keep;
        reg.moveCity(company, take);
        int last = ex.bookOf(company).lastTradeMonth();
        double traded = ex.lastTrade(company), fair = ex.fair(company);
        check("fixture: the fund holds it and nothing else", g.fundValue() == g.fundCompanyValue(company) && take > 0);

        // A book with a bid and an ask resting, the middle of them neither the last trade nor fair value: a bid under fair value and an ask over
        // it, the cells' and the world's, put on an emptied book (EM2: the quote is the middle while both rest, and is current however old the last trade).
        OrderBook book = ex.bookOf(company);
        book.withdrawAll();
        Household holder = null;
        for (Household cell : g.getHouseholdBalance().cells()) {
            if (cell.households() > 0 && (holder == null || cell.shares[company] * cell.households() > holder.shares[company] * holder.households())) holder = cell;
        }
        // FS13, 2026-11-20: THE MIDDLE ON THE OTHER SIDE OF FAIR VALUE FROM THE LAST TRADE (PK1). The bid at 97% and the ask at 105% of fair value have their
        // middle at 101%, which is the desk's own ask (Exchange.SPREAD / 2 over fair): a company whose last trade was at the desk's ask, as one was in the
        // town played to month 60, had a quote equal to its last trade and the premise "neither that trade nor fair value" was not true. The middle is put
        // on the side of fair value the trade is not on: at 98% of it for a trade at or over fair value, at 101% for a trade under it, so it differs from
        // the trade by a hundredth of fair value at least and from fair value by a hundredth, whichever side the path left the trade on.
        boolean tradedOver = traded >= fair;
        double bid = fair * (tradedOver ? .95 : .97), ask = fair * (tradedOver ? 1.01 : 1.05);
        int now = last + Exchange.STALE_MARK_MONTHS + 1;
        ex.attach(reg, g.getHouseholdBalance(), g.getBank(), null, now);
        ex.tradeForCheck(company, Exchange.WORLD, OrderBook.Side.BUY, bid, 1);
        ex.tradeForCheck(company, Exchange.CELL + holder.key(), OrderBook.Side.SELL, ask, 1);
        double quote = (bid + ask) / 2;
        check("fixture: a bid and an ask rest on it, the last trade older than STALE_MARK_MONTHS, and the middle of them is neither that trade nor fair value",
                book.bestBid() == bid && book.bestAsk() == ask && book.lastTradeMonth() == last
                        && now - last > Exchange.STALE_MARK_MONTHS && Math.abs(quote - traded) > 1e-9 && Math.abs(quote - fair) > 1e-9);
        check("a holding whose last trade is older than STALE_MARK_MONTHS but whose book has a bid and an ask resting is marked at the quote, not at fair value",
                !ex.markedAtFair(company) && ex.cityMark(company) == quote && g.fundCompanyValue(company) == take * quote
                        && g.fundValue() == take * quote && FundView.sharePosition(g, company, false).price() == quote);

        // Nothing resting: the quote is the last trade, and that is marked at fair value once it is a year old and a month.
        book.withdrawAll();
        // A year with no trade, then a month more: the exchange's clock moved on, its book left alone.
        ex.attach(reg, g.getHouseholdBalance(), g.getBank(), null, last + Exchange.STALE_MARK_MONTHS);
        boolean aYear = ex.cityMark(company) == traded && !ex.markedAtFair(company)
                && g.fundCompanyValue(company) == take * traded;
        ex.attach(reg, g.getHouseholdBalance(), g.getBank(), null, last + Exchange.STALE_MARK_MONTHS + 1);
        out.printf("   %s last traded m%d at %.6f, fair %.6f: the fund's holding $%,.3fk a year on, $%,.3fk a month later%n",
                Equity.COMPANIES[company], last, traded, fair, take * traded, g.fundCompanyValue(company));
        check("fixture: no side rests, so the quote is the last trade", ex.quoteIsLastTrade(company) && ex.price(company) == traded);
        check("a holding whose last trade is older than STALE_MARK_MONTHS is marked at fair value", aYear
                && ex.markedAtFair(company) && ex.cityMark(company) == fair
                && g.fundCompanyValue(company) == take * fair && g.fundValue() == take * fair
                && FundView.sharePosition(g, company, false).price() == fair);
        check("...and the price trading reads is still the last trade", ex.price(company) == traded);
    }

    /* ================= 9. the transfer ================= */

    /**
     * A pay-in the rule can place (RB1): `wanted` when the fund's cash with it is within the room its share bids and its bond bids have
     * left (Exchange.fundShareRoom() and BondMarket.fundBondRoom(): none of the cash is idle, TreasuryFund.idleCash()), else half the room
     * that is left - the hand's reserve aside.
     */
    static double placeablePayIn(Game g, double wanted) {
        double left = Math.max(0, g.getExchange().fundShareRoom() + g.getBondMarket().fundBondRoom(g.getMonth())
                - Math.max(0, g.getFund().getCash()));
        return wanted <= left ? wanted : left / 2;
    }

    static void theTransfer() {
        out.println("\n--- 9. the transfer at Norway's 3%, the default: a twelfth a month, from its cash only ---");
        Game g = copy();
        // RB1: a pay-in the rule can place. Past the room its caps leave, the cash is idle and is withdrawn at IDLE_TRANSFER_SHARE
        // (section 9c), not the dial: the transfer is struck on what the rule holds, as this section is about.
        double payIn = placeablePayIn(g, 10_000 * PriceLevel.FACTOR);
        g.setCashForTest(g.getCash() + payIn);
        g.fundPayIn(payIn);
        double value = g.fundValue();
        double due = TreasuryFund.transferOn(value);
        double treasury = g.getCash();
        out.printf("   paid in $%,.3fk of the $%,.3fk wanted: the rule's rooms are $%,.3fk in shares and $%,.3fk in bonds%n",
                payIn / 1000, 10_000 * PriceLevel.FACTOR / 1000, g.getExchange().fundShareRoom() / 1000,
                g.getBondMarket().fundBondRoom(g.getMonth()) / 1000);
        check("fixture: a pay-in the rule can place, so none of the fund's cash is idle before the month", payIn > 0 && g.fundIdleCash() == 0);
        play(g);
        TreasuryFund f = g.getFund();
        check("fixture: ...and none of the month's transfer was struck on idle cash", f.getTransferFromIdle() == 0);
        close("a twelfth of 3% of all it is worth", f.getTransferDue(), due, 1e-9);
        close("...paid from its cash", f.getTransferPaid(), due, 1e-9);
        close("...a revenue line in the budget", g.getEconomyManager().getNationalAccounts().getFundTransfer(), due, 1e-9);
        // A fund with nothing in cash pays nothing: at the default its rule never sells to pay.
        TreasuryFund bare = new TreasuryFund();
        close("a fund worth something with no cash pays nothing", bare.payTransfer(1_000_000, 2000), 0, 0);
        close("...and says so", bare.getTransferShort(), TreasuryFund.transferOn(1_000_000), 1e-12);
        bare.receive(100);
        close("with some cash, what it has", bare.payTransfer(1_000_000, 2000), 100, 1e-12);
        check("fixture: the treasury was not what paid it", treasury > 0);
    }

    /* ================= 9b. the withdrawal dial (0.7.48, C1) ================= */

    /**
     * THE DESK'S ROOM TO BUY EVERY SHARE OF A COMPANY THAT IS NOT ITS OWN, CAUSED (FS13, 2026-11-20; PK1). The desk posts its bid first in the month's step
     * (Exchange.postDesk()), sized by what its capital carries, POSITION_LIMIT and BOOK_LIMIT (Exchange.deskCanBuy()); the leavers' and the households' sales
     * then cross it before the fund's ask is posted, last (postFund()), so what the bid had left for the fund's ask was whatever the town's holders did not
     * take: 0.0000 of both holdings sold on 72 months and on 60, the desk's bid for 28,820 shares of Construction, read before the step, rested on no book after it. The bank's capital is
     * raised, as takeEquityTo() lowers it (Bank.setCash), until the bid is every share of the company the desk does not hold - the model's own limit, the
     * shares that are not its own - and once more by the same: the others' whole holdings fall short of that by the fund's own, so no seller can use the bid
     * up before the fund's ask, and a month's movement of the quote or of the bank's equity cannot take the room back. Returns whether the room is whole in
     * every company given.
     */
    static boolean giveTheDeskRoom(Game g, int[] companies) {
        Equity reg = g.getEquity();
        Exchange ex = g.getExchange();
        Bank bank = g.getBank();
        double bidCash = 0;
        for (int c : companies) {
            if (c < 0 || ex.atFloor(c)) return false;
            bidCash += Math.max(0, reg.getShares(c) - Math.max(0, reg.getDealerShares(c))) * ex.fair(c) * (1 - Exchange.SPREAD / 2);
        }
        bank.setCash(bank.getCash() + Math.max(0, bidCash - bank.stableDeskRoom()));
        for (int i = 0; i < 60; i++) {
            boolean whole = true;
            for (int c : companies) whole &= ex.deskCanBuy(reg, c) >= (reg.getShares(c) - Math.max(0, reg.getDealerShares(c))) * (1 - 1e-12);
            bank.setCash(bank.getCash() + bank.equity());
            if (whole) return bank.stableDeskRoom() >= bidCash;
        }
        return false;
    }

    /**
     * A FUND HOLDING TWO COMPANIES ON ITS MARKET BOOK AND A RESCUE BOOK SIX
     * TIMES THAT, WITH NO CASH: each company's households hand it 5% of the
     * company (a fixture of a holding, not a trade, as section 8's band) and
     * the bank issues the rescue book its shares, as warrants exercised do.
     * With no cash the month's withdrawal is all short, and with the rescue
     * book in the value it is more than the band would sell.
     */
    static int[] holdTwoAndARescueBook(Game g) {
        Equity reg = g.getEquity();
        Exchange ex = g.getExchange();
        int[] two = { -1, -1 };
        int k = 0;
        double market = 0;
        for (int c = 0; c < Sectors.KEYS.length && k < 2; c++) {
            if (c == Equity.BANK || !(reg.getShares(c) > 0) || ex.atFloor(c)) continue;
            double take = .05 * reg.getShares(c), households = unencumberedShares(g.getHouseholdBalance(), c);
            // HO1: in a town where the desk holds nearly all of a listed company the households are handed what they lack of it, as the band's copy is (handTheHouseholds()).
            if (households < take && handTheHouseholds(g, c, 2 * .05)) households = unencumberedShares(g.getHouseholdBalance(), c);
            if (households < take) continue;
            double fraction = take / households, actual = 0, basis = 0;
            for (Household cell : g.getHouseholdBalance().cellsForMarket()) {
                if (!(cell.households() > 0)) continue;
                double held = cell.shares[c];
                double after = Math.max(cell.taxShares[c], held - Math.max(0, held - cell.taxShares[c]) * fraction);
                double given = held - after;
                double cost = FundLedger.basisReleased(cell.basis[c], given, held);
                cell.shares[c] = after;
                cell.basis[c] -= cost;
                actual += given * cell.households();
                basis += cost * cell.households();
            }
            close("the opening market holding receives its full five percent from genuinely free units", actual, take, 1e-9);
            reg.moveCity(c, actual);
            g.getFund().getLedger().receivedShareInKind(Equity.COMPANIES[c], actual, basis, g.getMonth());
            market += actual * ex.price(c);
            two[k++] = c;
        }
        if (k == 2 && ex.price(Equity.BANK) > 0) reg.issueToCityRescue(Equity.BANK, 6 * market / ex.price(Equity.BANK));
        return two;
    }

    /** Print the native gates, so a missing bid cannot be mistaken for a cash shortage. */
    static void withdrawalRoom(Game g, int[] companies, String when) {
        for (int c : companies) if (c >= 0)
            out.printf("   %s %s: fair %.12g, floor %s, float %.12g, bid room %.12g; bank cash %.12g, equity %.12g, stable cash %.12g%n",
                    when, Equity.COMPANIES[c], g.getExchange().fair(c), g.getExchange().atFloor(c),
                    g.getEquity().getShares(c) - Math.max(0, g.getEquity().getDealerShares(c)),
                    g.getExchange().deskCanBuy(g.getEquity(), c), g.getBank().getCash(), g.getBank().equity(), g.getBank().stableDeskRoom());
    }

    /** The factor the step's split or consolidation left on a company's count of shares (Exchange.getSplit()), 1 when it had none: what a count read before the step is multiplied by to be read after it. */
    static double splitUnit(Game g, int c) {
        return g.getExchange().getSplit(c) != 0 ? g.getExchange().getSplit(c) : 1;
    }

    /** What the rule has on a company's book or sold off it since `before` shares: the step's sale, filled or resting. */
    static double soldOrAsked(Game g, int c, double before) {
        return before - g.getEquity().getCityMarketShares(c) + g.getExchange().bookOf(c).resting(Exchange.FUND, OrderBook.Side.SELL);
    }

    /**
     * WHAT IT EARNS (UX22, docs/queue/UX22.md, "Two model changes"): the fund's second withdrawal rule pays the treasury the month's dividends
     * and coupons, so it never draws down. The fixture pays in what the rule can place, at the default, and plays until a month's income came in
     * (the companies' and the bank's dividends, the bonds' coupons: the town's own); then the rule is What it earns. Each month after, the
     * transfer is the month before's dividends plus coupons to the bit, paid whole from the cash kept back from the rule's bids
     * (TreasuryFund.cashForTheRule()), nothing sold to pay; and the fund keeps this month's income for the next. A twin at the share of worth
     * pays its share, which is not the income - so the rule is what moved the transfer.
     */
    static void whatItEarns() {
        out.println("\n--- the fund's withdrawal rule, What it earns (UX22) ---");
        check("a new fund pays a share of its worth", new TreasuryFund().getWithdrawalRule() == TreasuryFund.WithdrawalRule.SHARE_OF_WORTH
                && !new TreasuryFund().paysWhatItEarns());
        Game earns = copy(), twin = copy();
        for (Game x : java.util.List.of(earns, twin)) {
            double payIn = placeablePayIn(x, 1_000_000 * PriceLevel.FACTOR);
            x.setCashForTest(x.getCash() + payIn);
            x.fundPayIn(payIn);
        }
        // Played at the default until a month's income came in, the twin beside it month for month.
        int played = 0;
        while (played < 12 && !(earns.getFund().getMonthDividends() + earns.getFund().getMonthCoupons() > 0)) {
            play(earns);
            play(twin);
            played++;
        }
        double income = earns.getFund().getMonthDividends() + earns.getFund().getMonthCoupons();
        out.printf("   after %d months: dividends $%,.2fk, coupons $%,.2fk, worth $%,.2fk, cash $%,.2fk%n", played,
                earns.getFund().getMonthDividends(), earns.getFund().getMonthCoupons(), earns.fundValue(), earns.getFund().getCash());
        check("fixture: the fund holds the town's paper and a month's income came in", income > 0 && earns.fundSharesValue() + earns.fundBondsValue() > 0);
        earns.setFundWithdrawalRule(TreasuryFund.WithdrawalRule.WHAT_IT_EARNS);
        check("the rule is set, and recorded as the player's", earns.getFundWithdrawalRule() == TreasuryFund.WithdrawalRule.WHAT_IT_EARNS
                && earns.getFund().paysWhatItEarns() && !earns.getFund().sellsToPay());
        close("between months what it owes is the month's income", earns.fundTransferDue(), income, 0);
        boolean exact = true, whole = true, unsold = true, kept = true, audited = true;
        double paidSum = 0, earnedSum = 0;
        boolean twinShares = true;
        for (int m = 0; m < 3; m++) {
            double owed = earns.getFund().getMonthDividends() + earns.getFund().getMonthCoupons();
            double twinIncome = twin.getFund().getMonthDividends() + twin.getFund().getMonthCoupons();
            audited &= play(earns);
            play(twin);
            twinShares &= twin.getFund().getTransferDue() > 0 && twin.getFund().getTransferDue() != twinIncome;
            TreasuryFund f = earns.getFund();
            out.printf("   month %d: owed $%,.4fk, due $%,.4fk, paid $%,.4fk, the budget's line $%,.4fk; this month's income $%,.4fk, cash $%,.4fk%n",
                    m + 1, owed, f.getTransferDue(), f.getTransferPaid(), earns.getEconomyManager().getNationalAccounts().getFundTransfer(),
                    f.getMonthDividends() + f.getMonthCoupons(), f.getCash());
            exact &= f.getTransferDue() == owed && f.getTransferPaid() == owed
                    && earns.getEconomyManager().getNationalAccounts().getFundTransfer() == owed && f.getTransferFromIdle() == 0;
            whole &= f.getTransferShort() == 0;
            unsold &= f.getToRaise() == 0 && f.getTransferPaidLate() == 0;
            // ...and this month's income is held for the next month's transfer: the rule bid none of it.
            kept &= f.getCash() + 1e-9 >= f.getMonthDividends() + f.getMonthCoupons() && f.cashForTheRule()
                    == Math.max(0, Math.max(0, f.getCash()) - f.handReserve() - f.earnedOwed());
            paidSum += f.getTransferPaid();
            earnedSum += owed;
        }
        check("each month the treasury receives exactly the month before's dividends plus coupons", exact);
        check("...paid whole, from the cash kept back", whole);
        check("...and nothing is sold to pay it", unsold);
        check("this month's income is kept from the rule's bids for the next transfer", kept);
        check("so what it paid is what it earned, and its worth does not fall by the withdrawal", paidSum == earnedSum && paidSum > 0);
        check("every month's audit closed", audited);
        check("its twin at the share of worth pays a share of its worth, not its income", twinShares);
        // Back to the share of worth: the dial's steps were kept.
        earns.setFundWithdrawalRule(TreasuryFund.WithdrawalRule.SHARE_OF_WORTH);
        check("back to the share of worth, the dial's steps as they were", !earns.getFund().paysWhatItEarns()
                && earns.getFund().getWithdrawalSteps() == TreasuryFund.DEFAULT_WITHDRAWAL_STEPS
                && earns.getFund().earnedOwed() == 0 && earns.fundTransferDue() == earns.getFund().dueOn(earns.fundValue(), earns.fundIdleCash()));
    }

    static void theWithdrawal() {
        out.println("\n--- the withdrawal dial ---");
        TreasuryFund dial = new TreasuryFund();
        boolean bit = dial.getWithdrawalSteps() == TreasuryFund.DEFAULT_WITHDRAWAL_STEPS
                && dial.getWithdrawal() == TreasuryFund.TRANSFER_RATE / TreasuryFund.YEAR_MONTHS;
        for (double v : new double[] { 0, 1, 12_345.678, 9.87e9, 1e-7, -5 }) bit &= dial.withdrawalOn(v) == TreasuryFund.transferOn(v);
        Game live = copy();
        double livePayIn = placeablePayIn(live, 10_000 * PriceLevel.FACTOR);
        live.setCashForTest(live.getCash() + livePayIn);
        live.fundPayIn(livePayIn);
        check("fixture: a pay-in the rule can place, so none of the fund's cash is idle (RB1)", livePayIn > 0 && live.fundIdleCash() == 0);
        bit &= live.fundTransferDue() == TreasuryFund.transferOn(live.fundValue()) && !live.getFund().sellsToPay();
        check("at the default the withdrawal is today's transfer to the bit", bit);
        boolean whole = true;
        for (int k = 0; k <= TreasuryFund.MAX_WITHDRAWAL_STEPS; k++) {
            dial.setWithdrawal(k * TreasuryFund.WITHDRAWAL_STEP);
            whole &= dial.getWithdrawalSteps() == k && dial.getWithdrawal() == k * TreasuryFund.WITHDRAWAL_STEP;
            dial.setWithdrawal((k + .4) * TreasuryFund.WITHDRAWAL_STEP);
            whole &= dial.getWithdrawalSteps() == Math.min(k, TreasuryFund.MAX_WITHDRAWAL_STEPS);
        }
        dial.setWithdrawal(-.01);
        whole &= dial.getWithdrawalSteps() == 0 && dial.getWithdrawal() == 0;
        dial.setWithdrawal(.5);
        whole &= dial.getWithdrawalSteps() == TreasuryFund.MAX_WITHDRAWAL_STEPS;
        dial.setWithdrawal(1.6 * TreasuryFund.WITHDRAWAL_STEP);
        whole &= dial.getWithdrawalSteps() == 2;
        check("the dial takes whole steps from nothing to MAX_WITHDRAWAL_STEPS", whole);
        close("...the most of them 10% of its value a month",
                TreasuryFund.MAX_WITHDRAWAL_STEPS * TreasuryFund.WITHDRAWAL_STEP, .10, 1e-15);

        // At nothing: a fund with cash, which the rule places, pays nothing and asks nothing.
        Game zero = copy();
        zero.setCashForTest(zero.getCash() + 1_000_000 * PriceLevel.FACTOR);
        zero.fundPayIn(1_000_000 * PriceLevel.FACTOR);
        zero.setFundWithdrawal(0);
        play(zero);
        TreasuryFund z = zero.getFund();
        double askedZero = 0;
        for (int c = 0; c < Equity.COMPANIES.length; c++) askedZero += zero.getExchange().bookOf(c).resting(Exchange.FUND, OrderBook.Side.SELL);
        for (CorporateBond b : zero.getBondMarket().getBonds()) askedZero += zero.getBondMarket().bookOf(b).resting(BondMarket.FUND, OrderBook.Side.SELL);
        check("fixture: at nothing the fund holds cash its rule places", z.getCash() > 0 && z.getWithdrawalSteps() == 0);
        check("at nothing it pays nothing and sells nothing", z.getTransferDue() == 0 && z.getTransferPaid() == 0
                && z.getToRaise() == 0 && zero.getEconomyManager().getNationalAccounts().getFundTransfer() == 0
                && z.getMonthSold() == 0 && askedZero == 0);

        // Over the default with cash: the cash pays the month, and the rule buys nothing; its twin at the default buys.
        Game spend = copy(), twin = copy();
        for (Game x : java.util.List.of(spend, twin)) {
            x.setCashForTest(x.getCash() + 1_000_000 * PriceLevel.FACTOR);
            x.fundPayIn(1_000_000 * PriceLevel.FACTOR);
        }
        spend.setFundWithdrawal((TreasuryFund.DEFAULT_WITHDRAWAL_STEPS + 1) * TreasuryFund.WITHDRAWAL_STEP);
        play(spend);
        play(twin);
        double bidSpend = 0, bidTwin = 0;
        for (int c = 0; c < Equity.COMPANIES.length; c++) {
            bidSpend += spend.getExchange().bookOf(c).resting(Exchange.FUND, OrderBook.Side.BUY);
            bidTwin += twin.getExchange().bookOf(c).resting(Exchange.FUND, OrderBook.Side.BUY);
        }
        for (CorporateBond b : spend.getBondMarket().getBonds()) bidSpend += spend.getBondMarket().bookOf(b).resting(BondMarket.FUND, OrderBook.Side.BUY);
        for (CorporateBond b : twin.getBondMarket().getBonds()) bidTwin += twin.getBondMarket().bookOf(b).resting(BondMarket.FUND, OrderBook.Side.BUY);
        check("fixture: its twin at the default bids for its book with the same cash",
                bidTwin > 0 || twin.getFund().getMonthBought() > 0);
        check("it buys nothing while over the default", spend.getFund().sellsToPay() && bidSpend == 0
                && spend.getFund().getMonthBought() == 0 && spend.getFund().getToRaise() == 0
                && spend.getFund().getTransferPaid() == spend.getFund().getTransferDue());

        // Over the default with no cash: the month's withdrawal is sold for, and paid at the next top.
        Game over = copy();
        int[] two = holdTwoAndARescueBook(over);
        check("fixture: a market book in two companies, a rescue book, no cash and no bonds",
                two[1] >= 0 && over.getFund().getCash() == 0 && over.fundBondsValue() == 0
                        && over.fundRescueSharesValue() > 0);
        over.setFundWithdrawal(TreasuryFund.MAX_WITHDRAWAL_STEPS * TreasuryFund.WITHDRAWAL_STEP);
        double a0 = over.getEquity().getCityMarketShares(two[0]), b0 = over.getEquity().getCityMarketShares(two[1]);
        double rescue0 = over.getEquity().getCityRescueShares(Equity.BANK);
        check("fixture: the desk's bid is every share of both companies that is not its own, before the fund's ask comes to it",
                giveTheDeskRoom(over, two));
        withdrawalRoom(over, two, "before withdrawal");
        play(over);
        withdrawalRoom(over, two, "after withdrawal");
        check("fixture: both actual withdrawal holdings remain eligible for the native fund ask", !over.getExchange().atFloor(two[0]) && !over.getExchange().atFloor(two[1]));
        // FS13, 2026-11-20: THE RESCUE BOOK IS COUNTED IN THE UNIT THE MONTHS LEAVE (PK1), as section 1 counts what the city took. The exchange splits or
        // consolidates the bank's shares by a power of ten when its price leaves the wage band (Exchange.splitWhatNeedsIt()) and every count on the register
        // moves with it, the rescue book's too; the bank's price here is what the town's own bank earned and what the book's issue diluted it to, so whether
        // a month splits it was the town's. The law is that none of the book was sold: it stands at what it was, times each month's split.
        double rescueAfter = rescue0 * (over.getExchange().getSplit(Equity.BANK) != 0 ? over.getExchange().getSplit(Equity.BANK) : 1);
        TreasuryFund o = over.getFund();
        double ua = splitUnit(over, two[0]), ub = splitUnit(over, two[1]);
        double fa = soldOrAsked(over, two[0], a0 * ua) / (a0 * ua), fb = soldOrAsked(over, two[1], b0 * ub) / (b0 * ub);
        out.printf("   at %s a month: due $%,.1fk, paid $%,.1fk, to raise $%,.1fk; %.4f of each holding sold or asked (%.4f, %.4f)%n",
                DecisionLog.pct2(o.getWithdrawal()), o.getTransferDue(), o.getTransferPaid(), o.getToRaise(), fa, fa, fb);
        check("fixture: its cash could not cover the month, all of it to raise", o.getTransferPaid() == 0
                && o.getToRaise() == o.getTransferDue() && o.getToRaise() > 0);
        final Exchange ox = over.getExchange();
        /*
         * ...ASKED AT THE DESK'S BID SINCE 0.7.102 (Jerus's A21). Before, "...asked
         * at fair value": nobody bid there, and SaveFileCheck's town at 10% asked
         * D$467k and was paid D$52k. Now a step under it, fair value less
         * RULE_PREMIUM - the desk's bid, the mirror of the rule's buy at its ask
         * (C3): every share still resting rests there, and every share sold was
         * sold no lower, since nothing crosses under an ask.
         */
        boolean atTheBid = true;
        for (int c : two) atTheBid &= ox.bookOf(c).asks().stream().filter(x -> x.who().equals(Exchange.FUND))
                .allMatch(x -> Math.abs(x.price() - ox.fair(c) * (1 - TreasuryFund.RULE_PREMIUM)) < 1e-12);
        double soldA = a0 * ua - over.getEquity().getCityMarketShares(two[0]), soldB = b0 * ub - over.getEquity().getCityMarketShares(two[1]);
        out.printf("   sold at the step: %.4f and %.4f of the two holdings, the rest asked at the desk's bid%n", soldA / (a0 * ua), soldB / (b0 * ub));
        check("over the default, what the cash cannot cover is sold from the market book at the step, pro rata",
                Math.abs(fa - fb) <= 1e-9 && fa > 1 - TreasuryFund.EQUITY_WEIGHT && fa <= 1);
        check("...asked at the desk's bid, fair value less RULE_PREMIUM, where at fair value nobody bid", atTheBid
                && TreasuryFund.RULE_PREMIUM == Exchange.SPREAD / 2);
        check("...and the desk's bid meets it at the step: some of it sold, into the fund's cash", (soldA > 0 || soldB > 0)
                && o.getCash() > 0);
        // A bid caused: the world takes whatever still rests at the fund's own price, the fund's asks and any that stand ahead of them at it
        // (EM1: the cells that hold a little of the company rebalance at the market, which is that price, and are first in the queue).
        for (int c : two) {
            double price = ox.fair(c) * (1 - TreasuryFund.RULE_PREMIUM), resting = 0;
            for (OrderBook.Order ask : ox.bookOf(c).asks()) if (ask.price() <= price) resting += ask.quantity();
            if (resting > 0) ox.tradeForCheck(c, Exchange.WORLD, OrderBook.Side.BUY, price, resting);
        }
        check("fixture: a bid took every share the fund asked", ox.bookOf(two[0]).resting(Exchange.FUND, OrderBook.Side.SELL) == 0
                && ox.bookOf(two[1]).resting(Exchange.FUND, OrderBook.Side.SELL) == 0 && o.getCash() > 0);
        double owed = o.getToRaise(), cashThen = o.getCash(), shortThen = o.getTransfersShort(), paidThen = o.getTransfersPaid();
        play(over);
        rescueAfter *= over.getExchange().getSplit(Equity.BANK) != 0 ? over.getExchange().getSplit(Equity.BANK) : 1;
        double late = Math.min(owed, cashThen);
        close("...and paid at the next month's top", o.getTransferPaidLate(), late, 1e-9);
        close("...to the treasury with the month's own", over.getEconomyManager().getNationalAccounts().getFundTransfer(),
                late + o.getTransferPaid(), 1e-9);
        close("...off the short it was counted in", o.getTransfersShort(), shortThen - late + o.getTransferDue() - o.getTransferPaid(), 1e-6);
        close("...and into the paid", o.getTransfersPaid(), paidThen + late + o.getTransferPaid(), 1e-6);
        check("the rescue book is never sold to pay it", Math.abs(over.getEquity().getCityRescueShares(Equity.BANK) - rescueAfter) <= 1e-9 * Math.max(1, rescueAfter)
                && ox.bookOf(Equity.BANK).resting(Exchange.FUND, OrderBook.Side.SELL) == 0);

        // The same fund at the default: the short is not paid, and the only sale is the band's.
        Game rule = copy();
        int[] same = holdTwoAndARescueBook(rule);
        // FS13, 2026-11-20: THE BANK IS TAKEN UNDER ITS TARGET, SO THAT THE FUND HAS NO CASH BY THE STEP (PK1). The band asks only while the fund's shares are over
        // REBALANCE_OVER of its book and cash, and the cash that arrives in the month is the dividends of what it holds - the rescue book's from the bank, which pays
        // owners what it has over its target (Bank.dividendDue()): on 60 months it paid D$35.8k on a rescue book the market book's D$39.7k was weighed against, the
        // mix fell to 54%, and the rule bought where the band would have asked. A bank between its minimum and its target pays nothing (Bank.Payout.REBUILDING).
        takeEquityToOwn(rule.getBank(), bk -> .5 * (bk.minimumEquity() + bk.targetEquity()));
        check("fixture: the bank is rebuilding its capital, between its minimum and its target, so it pays its owners nothing",
                rule.getBank().payoutStance() == Bank.Payout.REBUILDING);
        double r0 = rule.getEquity().getCityMarketShares(same[0]);
        play(rule);
        TreasuryFund r = rule.getFund();
        double short1 = r.getTransfersShort();
        double fr = soldOrAsked(rule, same[0], r0 * splitUnit(rule, same[0])) / (r0 * splitUnit(rule, same[0]));
        check("fixture: at the default its cash could not cover the month either", r.getTransferPaid() == 0 && short1 > 0);
        play(rule);
        check("at or under the default a short is not paid", r.getToRaise() == 0 && r.getTransferPaidLate() == 0
                && Math.abs(r.getTransfersShort() - (short1 + r.getTransferDue() - r.getTransferPaid())) <= 1e-9);
        // The band asks the excess over EQUITY_WEIGHT of its book and cash, and the month's dividends are cash by the step.
        check("...and what it asked is the band's, no more than its 30% - under what the withdrawal asked of the same fund",
                fr > 0 && fr <= 1 - TreasuryFund.EQUITY_WEIGHT + 1e-12 && fr < fa);
    }

    /* ================= 9c. the idle cash (RB1) ================= */

    /**
     * THE CASH PAST THE ROOM ITS CAPS LEAVE (RB1). Past the 10% limit on every company and the bonds on the books, the fund's
     * rule has nowhere to put what is paid in, and the cash used to pile up. It is the budget's now, a 24th a month
     * (TreasuryFund.IDLE_TRANSFER_SHARE), or the dial's share if that is more. (a) the figure itself on numbers written by hand, (b) the
     * due on the constants, (c) a city paid in past its rooms: the figure, the strike, the budget's line, the dial at nothing, a save.
     */
    static void theIdleCash() {
        out.println("\n--- 9c. the idle cash: what is past the room its caps leave goes to the budget, a 24th a month (RB1) ---");
        double inf = Double.POSITIVE_INFINITY;

        // (a) idleCash on numbers written by hand: cash 100, the rooms its share bids and its bond bids have left.
        double cash = 100, reserve = 10, shareRoom = 20, bondRoom = 30;
        close("a share room that is not a number reads as unlimited: nothing is idle",
                TreasuryFund.idleCash(cash, 0, Double.NaN, bondRoom), 0, 0);
        close("...so does a bond room that is not a number",
                TreasuryFund.idleCash(cash, 0, shareRoom, Double.NaN), 0, 0);
        close("an unlimited share room takes the whole cash: nothing is idle", TreasuryFund.idleCash(cash, 0, inf, 0), 0, 0);
        close("...so does an unlimited bond room", TreasuryFund.idleCash(cash, 0, 0, inf), 0, 0);
        close("no room at all: the cash less the hand's reserve is idle",
                TreasuryFund.idleCash(cash, reserve, 0, 0), cash - reserve, 1e-12);
        close("rooms that sum to less than the free cash: what is past them is idle",
                TreasuryFund.idleCash(cash, reserve, shareRoom, bondRoom), cash - reserve - shareRoom - bondRoom, 1e-12);
        close("rooms that sum to the free cash leave none idle",
                TreasuryFund.idleCash(cash, reserve, cash - reserve - bondRoom, bondRoom), 0, 1e-12);
        close("a reserve larger than the cash leaves nothing free, so nothing idle",
                TreasuryFund.idleCash(cash, 1.5 * cash, 0, 0), 0, 0);
        // The mix is not read: a fund of cash alone, its cash far past 30% of its value, with rooms that cover it - a share room alone
        // takes the whole of it though the 70/30 would keep a bond side - has none idle.
        close("the mix is not read: a share room that covers the cash leaves none idle, though no bond has a room",
                TreasuryFund.idleCash(cash, 0, cash, 0), 0, 0);

        // (b) the due against the constants.
        double step = TreasuryFund.WITHDRAWAL_STEP, share = TreasuryFund.IDLE_TRANSFER_SHARE;
        int def = TreasuryFund.DEFAULT_WITHDRAWAL_STEPS, max = TreasuryFund.MAX_WITHDRAWAL_STEPS;
        double value = 1_000_000, idle = 300_000;
        double wd = def * step;
        check("fixture: at the default the dial takes less of the idle cash than the 24th", wd > 0 && wd < share);
        check("fixture: at the most of the dial it takes more than the 24th", max * step > share);
        check("with none idle the due is transferOn() at the default, to the bit",
                TreasuryFund.dueAt(def, value, 0) == TreasuryFund.transferOn(value)
                        && TreasuryFund.dueAt(def, value, -5) == TreasuryFund.transferOn(value)
                        && TreasuryFund.dueAt(def, value, Double.NaN) == TreasuryFund.transferOn(value)
                        && TreasuryFund.idlePartAt(def, value, 0) == 0);
        close("at the default with idle cash: the dial's share of the rest and the 24th of the idle",
                TreasuryFund.dueAt(def, value, idle), wd * (value - idle) + share * idle, 1e-9);
        check("...which is more than the dial's share of the whole value", TreasuryFund.dueAt(def, value, idle) > wd * value);
        close("...the part of it on the idle cash is the 24th of it", TreasuryFund.idlePartAt(def, value, idle), share * idle, 1e-9);
        check("at a dial of nothing nothing is withdrawn, idle or not",
                TreasuryFund.dueAt(0, value, idle) == 0 && TreasuryFund.idlePartAt(0, value, idle) == 0);
        close("at the most of the dial the idle cash is withdrawn at the dial, as the rest",
                TreasuryFund.dueAt(max, value, idle), max * step * value, 1e-9);
        close("...and its part is the dial's share of it", TreasuryFund.idlePartAt(max, value, idle), max * step * idle, 1e-9);
        close("idle cash above the fund's value is held to it",
                TreasuryFund.dueAt(def, value, 3 * value), TreasuryFund.dueAt(def, value, value), 0);
        close("...and then the whole value is withdrawn at the 24th",
                TreasuryFund.dueAt(def, value, 3 * value), share * value, 1e-9);
        check("a fund worth nothing is due nothing", TreasuryFund.dueAt(def, 0, idle) == 0 && TreasuryFund.dueAt(def, -1, idle) == 0);

        // (c) a city paid in past what the rule can place.
        Game g = copy();
        double rooms = g.getExchange().fundShareRoom() + g.getBondMarket().fundBondRoom(g.getMonth());
        check("fixture: the rule's rooms are a number, finite", Double.isFinite(rooms) && rooms > 0);
        double payIn = 4 * rooms;
        g.setCashForTest(g.getCash() + payIn);
        g.fundPayIn(payIn);
        double idleBefore = g.fundIdleCash();
        check("fixture: paid in past its rooms, the fund holds idle cash, and no more than its cash",
                idleBefore > 0 && idleBefore <= g.getFund().getCash());
        int steps = g.getFund().getWithdrawalSteps();
        check("fixture: the dial is at the default", steps == def);
        check("the due the city reads is the model's, on the fund as it stands",
                g.fundTransferDue() == TreasuryFund.dueAt(steps, g.fundValue(), g.fundIdleCash()));
        check("...its idle part likewise", g.fundTransferFromIdleDue() == TreasuryFund.idlePartAt(steps, g.fundValue(), g.fundIdleCash())
                && g.fundTransferFromIdleDue() > 0);
        check("...and more than the dial would have taken of the whole", g.fundTransferDue() > TreasuryFund.transferOn(g.fundValue()));
        check("fixture: nothing has been paid from idle cash yet", g.getFund().getTransfersFromIdle() == 0);
        boolean closed = play(g);
        TreasuryFund f = g.getFund();
        check("the month's audit closes with the idle cash paid out", closed);
        check("the month's transfer has a part struck on the idle cash", f.getTransferFromIdle() > 0);
        check("...which is part of the due, and the life total holds it",
                f.getTransferFromIdle() <= f.getTransferDue() && f.getTransfersFromIdle() >= f.getTransferFromIdle());
        close("...the budget's line is what the fund paid", g.getEconomyManager().getNationalAccounts().getFundTransfer(),
                f.getTransferPaid(), 1e-9);
        check("...and the fund paid it all, from its cash", f.getTransferPaid() > 0 && f.getTransferShort() == 0);

        // ...through a save.
        quietly(() -> g.saveGame(3));
        Game back = ShortSellingCheck.lineOff(new Game(files));
        back.holdCausesOfDeathOff();   // R0b call 7: as the city (main()); the hold is not saved
        quietly(() -> back.loadGameSave(3));
        check("the idle cash's part of the transfer, this month's and the life total, comes back from a save",
                back.getFund().getTransferFromIdle() == f.getTransferFromIdle()
                        && back.getFund().getTransfersFromIdle() == f.getTransfersFromIdle());

        // A dial at nothing withdraws nothing, though cash lies idle.
        Game z = copy();
        z.setCashForTest(z.getCash() + payIn);
        z.fundPayIn(payIn);
        z.setFundWithdrawal(0);
        check("fixture: the dial is at nothing and cash lies idle", z.getFund().getWithdrawalSteps() == 0 && z.fundIdleCash() > 0);
        check("at a dial of nothing the city is due nothing, and nothing of it from idle cash",
                z.fundTransferDue() == 0 && z.fundTransferFromIdleDue() == 0);
        play(z);
        check("...and the month pays none", z.getFund().getTransferDue() == 0 && z.getFund().getTransferPaid() == 0
                && z.getFund().getTransferFromIdle() == 0 && z.getFund().getTransfersFromIdle() == 0);
    }

    /* ================= 9d. the idle cash after last month's toRaise (RB1-R) ================= */

    /** How many times the bond room before the month 9d lifts the fund's first month's due (all of it short) to, so the room a month on, which may be over it by the month's new bonds, is still under the toRaise. */
    static final double BOND_ROOM_MARGIN = 3;

    /**
     * THE CASH THE TOP OF THE MONTH PAYS LAST MONTH'S toRaise FROM IS NOT IDLE (RB1-R). Over the default, payTransfer() pays last
     * month's toRaise out of the cash first, and struck the due on an idle figure read before that: with the dial under 17 steps
     * (the idle part going at the 24th, more than the dial) the cash that left as late was charged again as idle, the due was
     * overstated, and what the cash could not cover became the next toRaise. The figure is read on the cash less toRaise now
     * (Game.fundIdleCash()), and the preview reads the same.
     */
    static void theIdleCashAfterToRaise() {
        out.println("\n--- 9d. the idle cash is read after last month's toRaise (RB1-R) ---");
        double step = TreasuryFund.WITHDRAWAL_STEP, share = TreasuryFund.IDLE_TRANSFER_SHARE;
        int def = TreasuryFund.DEFAULT_WITHDRAWAL_STEPS;
        int s = def;
        while ((s + 1) * step < share && s + 1 <= TreasuryFund.MAX_WITHDRAWAL_STEPS) s++;
        check("fixture: S is over the default, its share of the dial is under the 24th and one more step's is not",
                s > def && s * step < share && (s + 1) * step >= share);

        Game g = copy();
        int[] two = holdTwoAndARescueBook(g);
        check("fixture: a market book in two companies, a rescue book, no cash", two[1] >= 0 && g.getFund().getCash() == 0
                && g.fundRescueSharesValue() > 0);
        // FC2, 2026-11-23: THE RESCUE BOOK IS SIZED TO THE BOND MARKET, SO THE MONTH'S SHORTFALL IS OVER THE BOND ROOM ON ANY PATH. The book is six times the market
        // book whatever the town's bonds are, and the shortfall is the dial's share of the fund's value with no cash (the month's due, all of it short): on FC2's path
        // the town's bonds stood at D$154 of room (29 live bonds, D$165 and 31 a month on) against a fund of D$707 (D$606 of it rescue) and a toRaise of D$28, so the
        // bond room was 5.8 times the toRaise and the bound could not tell the old read, off by the toRaise, from the new. The Bank's rescue shares are lifted, as the
        // helper issues them, until the dial's share of the fund's value is BOND_ROOM_MARGIN times the room before the month (the toRaise D$461 against D$165 now);
        // the room a month on is the room before it and what the month's bonds add (7% here), so the toRaise is over it with the margin to spare, whichever
        // way the town's bonds went.
        double bondRoomBefore = g.getBondMarket().fundBondRoom(g.getMonth());
        double valueWanted = BOND_ROOM_MARGIN * bondRoomBefore / (s * step), valueHad = g.fundValue();
        if (valueWanted > valueHad)
            g.getEquity().issueToCityRescue(Equity.BANK, (valueWanted - valueHad) / g.getExchange().cityMark(Equity.BANK));
        check("fixture: the fund's value is over what makes the month's due the margin over the bond room", g.fundValue() * s * step >= BOND_ROOM_MARGIN * bondRoomBefore * (1 - 1e-12));
        g.setFundWithdrawal(s * step);
        check("fixture: the dial is at S steps, over the default", g.getFund().getWithdrawalSteps() == s && g.getFund().sellsToPay());
        play(g);
        TreasuryFund f = g.getFund();
        check("fixture: its cash could not cover the month, so there is a toRaise", f.getToRaise() > 0);

        double rooms = g.getExchange().fundShareRoom() + g.getBondMarket().fundBondRoom(g.getMonth());
        check("fixture: the rule's rooms are a number, finite", Double.isFinite(rooms) && rooms > 0);
        double payIn = 4 * rooms + f.getToRaise();
        g.setCashForTest(g.getCash() + payIn);
        g.fundPayIn(payIn);
        double toRaise = f.getToRaise(), cash = f.getCash();
        double shareRoom = g.getExchange().fundShareRoom(), bondRoom = g.getBondMarket().fundBondRoom(g.getMonth());
        double idleWhole = TreasuryFund.idleCash(cash, f.handReserve(), shareRoom, bondRoom);
        double idle = TreasuryFund.idleCash(cash - toRaise, f.handReserve(), shareRoom, bondRoom);
        check("fixture: paid in past its rooms, the cash is over the toRaise and the whole cash has idle cash in it",
                toRaise > 0 && cash > toRaise && idleWhole > 0);
        check("the idle cash is the model's on the cash less last month's toRaise, to the bit", g.fundIdleCash() == idle);
        check("...and less than the idle cash on the whole cash, which counted the toRaise as idle", idle < idleWhole);

        PolicyPreview.Withdrawal w = PolicyPreview.fundWithdrawalAt(g, g.getFundWithdrawal());
        double value = g.fundValue() - Math.max(0, toRaise);
        double due = TreasuryFund.dueAt(s, value, idle);
        check("the preview's due at the dial in force is the city's, and the model's on the idle cash after toRaise",
                w.due() == g.fundTransferDue() && w.due() == due);
        check("...and what its cash pays of it is the due or the cash after toRaise, the less of the two",
                w.fromCash() == Math.min(due, cash - toRaise));

        // The month at the top: the same figures, by payTransfer(). The cash, the value and the share room are as the preview read them;
        // what the month's prices, rates and clock move before the step's top is the bond room (fundBondRoom(month): measured at 1% of it
        // here, $28 of $2.65k, and the due with it). So the month's figures are the preview's to the bond room, whole - the tightest
        // bound the model gives without a hook in the month - and the old read, which counted the toRaise as idle, is off by far more.
        check("fixture: the bond room is under the toRaise, so the bound tells the old read from the new", bondRoom < toRaise);
        double idlePart = TreasuryFund.idlePartAt(s, value, idle);
        boolean closed = play(g);
        check("the month's audit closes", closed);
        double paidLate = f.getTransferPaidLate();
        close("the month's due is the model's on the idle cash after toRaise (and so the preview's), to the 24th less the dial of the bond room",
                f.getTransferDue(), due, (share - s * step) * bondRoom);
        close("...its idle part is the model's on the idle cash after toRaise, to the 24th of the bond room (all of it paid)",
                f.getTransferFromIdle(), idlePart, share * bondRoom);
        close("last month's toRaise was paid first, from the cash", paidLate, Math.min(toRaise, cash), 0);
        close("...the month's own due was paid from what was left", f.getTransferPaid(),
                Math.max(0, Math.min(f.getTransferDue(), cash - paidLate)), 0);
        close("...and the new toRaise is what its cash could not cover of the month", f.getToRaise(),
                f.getTransferDue() - f.getTransferPaid(), 0);
        check("fixture: its cash covered the month, so none is to raise", f.getToRaise() == 0 && f.getTransferShort() == 0);
    }

    /* ================= 9e. a real run at the default dial (RB1-R) ================= */

    /**
     * How many months 9e plays: 240 is twenty years, 5 seconds; the counts (the cap sale in 230 months, the idle transfer in 90) would allow 120 with
     * margin, and the longer run gives the fixed point more buybacks to be held to. MEASURED (RB1-R): on its own this town's fund reaches no cap in 600 months - it holds
     * the Bank at its 10% from the first month and the Bank never buys back, and the companies that do buy back are held under 1% - so the
     * run places the fund at the limit of the company that buys back (see theRealRun()) and the cap sale has a buyback to answer.
     */
    static final int MONTHS_9E = 240;

    /** How many months 9e's probe of a copy plays to see which company buys its own shares back (the one the fund is then placed in). */
    static final int PROBE_MONTHS_9E = 24;

    /** Actual free units: a cell's per-household shares less its tagged subset, times its positive count. */
    static double unencumberedShares(HouseholdBalance balance, int company) {
        double free = 0;
        for (Household cell : balance.cellsForMarket()) if (cell.households() > 0)
            free += Math.max(0, cell.shares[company] - cell.taxShares[company]) * cell.households();
        return free;
    }

    /** A paired opening secured claim, leaving enough genuinely free units for the measured gift. */
    static boolean causeFreeSecuredDonor(Game g, int company, double take) {
        HouseholdBalance balance = g.getHouseholdBalance();
        double spare = unencumberedShares(balance, company) - take;
        double price = Math.min(g.getExchange().price(company), g.getExchange().fair(company));
        if (!(spare > 0) || !(price > 0)) return false;
        for (Household cell : balance.cellsForMarket()) {
            double count = cell.households();
            if (!(count >= HouseholdBalance.EMPTY_CELL) || !(cell.shares[company] > cell.taxShares[company])) continue;
            double tagBefore = cell.taxShares[company], claimBefore = cell.taxClaim[company];
            double room = Math.min((cell.shares[company] - tagBefore) * count, spare);
            double tagAfter = tagBefore + room / (4 * count);
            double claimAfter = claimBefore + (tagAfter - tagBefore) * price / 2;
            if (!(tagAfter > tagBefore) || !(claimAfter > claimBefore) || !Double.isFinite(claimAfter)) continue;
            cell.taxShares[company] = tagAfter;
            cell.taxClaim[company] = claimAfter;
            double[] secured = balance.securedTaxesToSave();
            secured[company] += (claimAfter - claimBefore) * count;
            balance.restoreSecuredTaxes(secured);
            out.printf("   opening secured donor: households %.12g, held %.12g, tagged %.12g, claim %.12g, free total %.12g, gift %.12g%n",
                    count, cell.shares[company], tagAfter, claimAfter, unencumberedShares(balance, company), take);
            close("the opening secured liability has its matching government receivable", balance.getCapitalTaxOutstanding(), balance.securedClaimCounterpart(), MoneyAudit.CENT);
            return tagAfter < cell.shares[company] && unencumberedShares(balance, company) >= take;
        }
        return false;
    }

    static boolean sameBits(double[] before, double[] after) {
        if (before.length != after.length) return false;
        for (int i = 0; i < before.length; i++)
            if (Double.doubleToRawLongBits(before[i]) != Double.doubleToRawLongBits(after[i])) return false;
        return true;
    }

    /**
     * A REAL RUN AT THE DEFAULT DIAL: THE CAP SALE AND THE IDLE TRANSFER FIRE, AND NO HOLDING PASSES THE FIXED POINT (RB1-R). The cap sale
     * fires only when a buyback lifts a holding the fund has at the limit, and this town's fund is at the limit of the Bank alone, which
     * never buys back. So the fixture places it: a probe of a copy finds the company, not the Bank, that retires the most of its own
     * shares (Exchange.getBuybackToHouseholds() and the others), among companies whose households have enough actual unencumbered
     * units. The households hand the fund only those free units, pro rata, with their existing average basis; every secured claim
     * and tagged unit stays with its donor. The holding reaches TreasuryFund.OWNERSHIP_LIMIT - a fixture, not a trade. Then the city
     * pays in four times its rooms, the rule fills them and some cash is idle, and the town plays as itself for MONTHS_9E: the company's
     * buybacks are its own. A buyback cannot outrun the rule's tenth of the excess a month: the most the fund holds of any company is
     * L x s / (s - b) for the fastest b a month can retire (LongPlaytest's fixed point, the buyback filled at the desk's bid, the
     * emigrants' price, the cheapest, which retires the most shares for the money).
     */
    static void theRealRun() {
        out.println("\n--- 9e. a real run at the default dial: the cap sale and the idle transfer fire, and no holding passes the fixed point (RB1-R) ---");
        double limit = TreasuryFund.OWNERSHIP_LIMIT;
        // The company that buys back: a probe on a copy, by the model's own getters, over those a holding can be placed in.
        Game probe = copy();
        double[] retired = new double[Equity.COMPANIES.length];
        for (int m = 0; m < PROBE_MONTHS_9E; m++) {
            play(probe);
            Exchange px = probe.getExchange();
            for (int c = 0; c < retired.length; c++) retired[c] += px.getBuybackToHouseholds(c) + px.getBuybackToDesk(c) + px.getBuybackAbroad(c);
        }
        Game g = copy();
        Equity reg = g.getEquity();
        int buyer = -1;
        double mostRetired = 0;
        for (int c = 0; c < retired.length; c++) {
            if (c == Equity.BANK || !(reg.getShares(c) > 0) || !(g.getExchange().fair(c) > 0)) continue;
            double take = limit * reg.getShares(c) - reg.getCityMarketShares(c);
            if (!(take > 0) || !(unencumberedShares(g.getHouseholdBalance(), c) >= take)) continue;
            double rate = retired[c] / reg.getShares(c);
            if (rate > mostRetired) { mostRetired = rate; buyer = c; }
        }
        check("fixture: a company that is not the Bank buys back in the probe, and its households hold enough actual unencumbered shares for the limit", buyer >= 0);
        if (buyer < 0) throw new IllegalStateException("Opening cap fixture has no observed buyback company with enough unencumbered shares");
        double take = limit * reg.getShares(buyer) - reg.getCityMarketShares(buyer);
        HouseholdBalance balance = g.getHouseholdBalance();
        check("fixture: a paired opening secured claim leaves a nonempty donor's free units available for the actual cap gift",
                causeFreeSecuredDonor(g, buyer, take));
        Household[] donors = balance.cellsForMarket();
        double free = unencumberedShares(balance, buyer);
        double[] cellsBefore = balance.toCellSaveArray(), expectedCells = cellsBefore.clone();
        double[] claimsBefore = balance.securedTaxesToSave(), taxesBefore = balance.investmentTaxesToSave();
        double[] cashBefore = {g.getCash(), g.getFund().getCash(), g.getBank().getCash()};
        double issuedBefore = reg.getShares(buyer);
        double stockBefore = balance.sharesHeld(buyer) + reg.getCityMarketShares(buyer);
        double donorBasisBefore = 0;
        for (Household cell : donors) donorBasisBefore += cell.basis[buyer] * cell.households();
        double[] sharesLeft = new double[donors.length], basisOut = new double[donors.length];
        double[] given = new double[donors.length];
        int lastFree = -1;
        for (int i = 0; i < donors.length; i++)
            if (donors[i].households() > 0 && donors[i].shares[buyer] > donors[i].taxShares[buyer]) lastFree = i;
        double left = take, roomLeft = free, actualTaken = 0;
        boolean outgoingFree = true, encumberedDonor = false;
        double basisMoved = 0;
        double savingsBeforeGift = balance.totalSavings();
        double oldFundCost = g.getFund().getLedger().acbHeld();
        // The opening fixture has a real paired lien. It stays backed; only the donor's free units can leave.
        for (int i = 0; i < donors.length; i++) {
            Household cell = donors[i];
            double count = cell.households(), held = cell.shares[buyer], tagged = cell.taxShares[buyer];
            if (!(count > 0) || !(held > tagged)) continue;
            double freeEach = Math.max(0, held - tagged), room = freeEach * count;
            double wanted = Math.min(room, Math.max(0, i == lastFree ? left : left * room / roomLeft));
            sharesLeft[i] = Math.max(tagged, held - Math.min(freeEach, wanted / count));
            given[i] = held - sharesLeft[i]; // the actual representable units removed, not an invented rounding balance
            if (given[i] > 0) out.printf("   cap donor: households %.12g, held %.12g, tagged %.12g, claim %.12g, free %.12g, given %.12g%n",
                    count, held, tagged, cell.taxClaim[buyer], freeEach, given[i]);
            basisOut[i] = FundLedger.basisReleased(cell.basis[buyer], given[i], held);
            outgoingFree &= Double.isFinite(count) && Double.isFinite(given[i]) && given[i] >= 0
                    && given[i] <= freeEach && tagged >= 0 && sharesLeft[i] >= tagged
                    && Double.isFinite(basisOut[i]) && basisOut[i] >= 0 && basisOut[i] <= cell.basis[buyer];
            encumberedDonor |= given[i] > 0 && count >= HouseholdBalance.EMPTY_CELL && cell.taxClaim[buyer] > 0 && tagged > 0;
            actualTaken += given[i] * count;
            basisMoved += basisOut[i] * count;
            left -= given[i] * count;
            roomLeft -= room;
        }
        outgoingFree &= Double.isFinite(actualTaken) && Math.abs(actualTaken - take) <= 1e-9;
        check("fixture: every outgoing unit is actually free, its donor's tagged shares stay fully backed, and the allocation reaches the cap quantity", outgoingFree);
        if (!outgoingFree) throw new IllegalStateException("Opening cap fixture cannot transfer the required unencumbered units");
        check("fixture: a nonempty donor with a live secured claim supplies free units while retaining its claim and tagged backing", encumberedDonor);
        for (int i = 0; i < donors.length; i++) if (given[i] > 0) {
            Household cell = donors[i];
            expectedCells[i * HouseholdBalance.CELL_SLOTS + HouseholdBalance.CELL_SLOTS_BEFORE_SHARES + buyer] = sharesLeft[i];
            expectedCells[i * HouseholdBalance.CELL_SLOTS + HouseholdBalance.CELL_SLOTS_BEFORE_BASIS + buyer] = cell.basis[buyer] - basisOut[i];
            cell.shares[buyer] = sharesLeft[i];
            cell.basis[buyer] -= basisOut[i];
        }
        reg.moveCity(buyer, actualTaken);
        g.getFund().getLedger().receivedShareInKind(Equity.COMPANIES[buyer], actualTaken, basisMoved, g.getMonth());
        check("the opening allocation changes only its donors' selected shares and released basis: every cash, count, debt, card, claim, tag and other cell stock is bit unchanged",
                sameBits(expectedCells, balance.toCellSaveArray()));
        check("every government claim, departing claim/tag and investment-tax entry is bit unchanged",
                sameBits(claimsBefore, balance.securedTaxesToSave()) && sameBits(taxesBefore, balance.investmentTaxesToSave()));
        check("treasury, fund and bank cash are bit unchanged by the in-kind allocation",
                sameBits(cashBefore, new double[] {g.getCash(), g.getFund().getCash(), g.getBank().getCash()}));
        check("the in-kind allocation leaves the company's issued shares bit unchanged",
                Double.doubleToRawLongBits(issuedBefore) == Double.doubleToRawLongBits(reg.getShares(buyer)));
        boolean backed = true;
        double donorBasisAfter = 0;
        for (Household cell : donors) {
            if (cell.households() > 0) backed &= cell.shares[buyer] >= cell.taxShares[buyer];
            donorBasisAfter += cell.basis[buyer] * cell.households();
        }
        check("all retained tagged shares still have their donor's actual share backing", backed);
        close("the donor and fund share stocks are conserved by the actual free-unit transfer",
                balance.sharesHeld(buyer) + reg.getCityMarketShares(buyer), stockBefore, 1e-9);
        close("the combined donor and fund acquisition basis is conserved",
                donorBasisAfter + g.getFund().getLedger().acbHeld(), donorBasisBefore + oldFundCost, 1e-9);
        close("the opening holding moves actual acquisition cost in kind", g.getFund().getLedger().acbHeld() - oldFundCost, basisMoved, 1e-9);
        close("the opening in-kind allocation does not invent purchase cash", balance.totalSavings(), savingsBeforeGift, 0);
        close("fixture: the fund holds the limit of it, " + Equity.COMPANIES[buyer],
                reg.getCityMarketShares(buyer) / reg.getShares(buyer), limit, 1e-12);

        check("fixture: the dial is at the default", g.getFund().getWithdrawalSteps() == TreasuryFund.DEFAULT_WITHDRAWAL_STEPS);
        double rooms = g.getExchange().fundShareRoom() + g.getBondMarket().fundBondRoom(g.getMonth());
        check("fixture: the rule's rooms are a number, finite", Double.isFinite(rooms) && rooms > 0);
        double payIn = 4 * rooms;
        g.setCashForTest(g.getCash() + payIn);
        g.fundPayIn(payIn);
        check("fixture: paid in past its rooms, the fund holds idle cash", g.fundIdleCash() > 0);

        double fastest = Exchange.BUYBACK_PACE / 12 / (1 - Exchange.SPREAD / 2);
        double fixedPoint = TreasuryFund.OWNERSHIP_LIMIT * TreasuryFund.LIMIT_SALE_SHARE / (TreasuryFund.LIMIT_SALE_SHARE - fastest);
        int capMonths = 0, idleMonths = 0, closedMonths = 0, buybackMonths = 0, unmet = 0;
        double most = 0;
        long t0 = System.nanoTime();
        for (int m = 0; m < MONTHS_9E; m++) {
            double heldBefore = reg.getCityMarketShares(buyer), splitBefore = g.getExchange().getSplitFactor(buyer);
            if (play(g)) closedMonths++;
            if (g.getExchange().getFundLimitAsked() > 0) capMonths++;
            if (g.getFund().getTransferFromIdle() > 0) idleMonths++;
            Exchange ex = g.getExchange();
            // ...what the company retired, from whoever sold it: the register's count (the exchange's counts leave out a sale of the fund's).
            double retiredM = reg.getBoughtBackThisMonth(buyer), askedM = ex.getFundLimitAsked(buyer);
            if (retiredM > 0) buybackMonths++;
            // RB3, 2026-11-20: THE TOWN'S OWN SALE, AS THE MODEL MAKES IT. FS13 had the world bid fair value for every ask at or under it each month, since left to the
            // town nobody bought the fund's ask at fair value on 60 months of founding and on 84: the book's last trade stood under fair value (0.01039 against 0.01050),
            // the leavers asked 270 to 400 shares a month at the desk's bid, the buyback took theirs first, the fund's ask grew unfilled (68 to 83 shares a month), and
            // its holding rose to 11.17% of the company on 60, 11.14% on 84, past the fixed point of 10.92% (FS13's notes, ★g). The over-limit sale now asks the market,
            // first (Exchange.limitAsk(), ExchangeCheck 7c), and that premise is gone: in a month the company buys back, the fund's ask is the first it meets, so the fund
            // sells what it asked, or all the buyback's money bought where that was less (on 72 months of founding, m182: 8.94 shares of 17.14 asked, all 8.94 retired).
            // ...a month the company split or consolidated counts its shares in two units, and is left out.
            boolean split = ex.getSplitFactor(buyer) != splitBefore;
            if (askedM > 0 && retiredM > 0 && !split && heldBefore - reg.getCityMarketShares(buyer) < Math.min(askedM, retiredM) * (1 - 1e-9)) unmet++;
            for (int c = 0; c < Equity.COMPANIES.length; c++) {
                double shares = g.getEquity().getShares(c);
                if (shares > 0) most = Math.max(most, g.getEquity().getCityMarketShares(c) / shares);
            }
        }
        double seconds = (System.nanoTime() - t0) / 1e9;
        out.printf("   %d months in %.1fs: the cap sale asked in %d, the idle cash paid in %d, %s bought back in %d; the most of any company the fund held %.4f%%, the fixed point %.4f%%; the fund short of its ask in %d%n",
                MONTHS_9E, seconds, capMonths, idleMonths, Equity.COMPANIES[buyer], buybackMonths, most * 100, fixedPoint * 100, unmet);
        check("the dial stayed at the default", g.getFund().getWithdrawalSteps() == TreasuryFund.DEFAULT_WITHDRAWAL_STEPS);
        check("every month's audit closed", closedMonths == MONTHS_9E);
        check("the cap sale fired: the rule asked shares past the limit in some month", capMonths > 0);
        check("the idle transfer fired: a month's transfer had a part struck on the idle cash", idleMonths > 0);
        check("in every month the company bought back over the limit, it met the fund's ask first: the fund sold what it asked, or all that was retired (RB3)",
                unmet == 0);
        check("no company was held past the fixed point", most <= fixedPoint * (1 + 1e-9));
    }

    /* ================= 9f. the value after last month's toRaise (RB2) ================= */

    static void theValueAfterToRaise() {
        out.println("\n--- 9f. the withdrawal's value excludes last month's toRaise (RB2) ---");
        Game g = copy();
        int[] two = holdTwoAndARescueBook(g);
        TreasuryFund f = g.getFund();
        int steps = TreasuryFund.MAX_WITHDRAWAL_STEPS;
        g.setFundWithdrawal(steps * TreasuryFund.WITHDRAWAL_STEP);
        check("fixture: two market holdings and a rescue book, with no cash at an over-default dial",
                two[1] >= 0 && f.getCash() == 0 && g.fundRescueSharesValue() > 0 && f.sellsToPay());
        play(g);
        double carried = f.getToRaise();
        double rooms = g.getExchange().fundShareRoom() + g.getBondMarket().fundBondRoom(g.getMonth());
        double payIn = carried + 4 * Math.max(1, rooms);
        g.setCashForTest(g.getCash() + payIn);
        g.fundPayIn(payIn);
        double cash = f.getCash(), raw = g.fundValue(), idle = g.fundIdleCash();
        double value = raw - Math.max(0, carried);
        double due = TreasuryFund.dueAt(steps, value, idle);
        out.printf("   month %d: value %.9f, carried %.9f, adjusted %.9f, idle %.9f, due %.9f (raw %.9f)%n",
                g.getMonth(), raw, carried, value, idle, due, TreasuryFund.dueAt(steps, raw, idle));
        check("fixture: carried withdrawal, cash covering it, and positive invested value and idle cash",
                carried > 0 && cash > carried && value > idle && idle > 0);
        check("fixture: charging the raw value would charge the carried money again", TreasuryFund.dueAt(steps, raw, idle) > due);
        close("the city's due excludes the carried withdrawal from value", g.fundTransferDue(), due, 0);
        close("with the dial stopped the preview projects only the value after the carried withdrawal",
                PolicyPreview.fundWithdrawalAt(g, 0).yearOn(), value, Math.ulp(value));
        for (int dial : new int[]{steps, TreasuryFund.DEFAULT_WITHDRAWAL_STEPS}) {
            PolicyPreview.Withdrawal preview = PolicyPreview.fundWithdrawalAt(g, dial * TreasuryFund.WITHDRAWAL_STEP);
            double expected = TreasuryFund.dueAt(dial, value, idle);
            close("the preview at " + dial + " steps excludes the carried withdrawal from value", preview.due(), expected, 0);
            close("the preview pays that due from cash after the carried withdrawal", preview.fromCash(), Math.min(expected, cash - carried), 0);
        }
        // A disposable fixture settles the exact same inputs, before the month's markets can move them.
        double paid = f.payTransfer(raw, idle, CityCalendar.yearOf(g.getMonth()));
        close("settlement strikes the due on the value after the carried withdrawal", f.getTransferDue(), due, 0);
        close("settlement pays last month's withdrawal first", f.getTransferPaidLate(), carried, 0);
        close("settlement pays the new due from the remaining cash", f.getTransferPaid(), Math.min(due, cash - carried), 0);
        close("the cash leaving is exactly the late payment and the new payment", paid, carried + f.getTransferPaid(), 0);
        close("only the unpaid part of the new due is carried forward", f.getToRaise(), due - f.getTransferPaid(), 0);

        // The illiquid book cannot fund the late payment: reserve the whole promise, not just cash actually paid late.
        Game dryCity = copy();
        holdTwoAndARescueBook(dryCity);
        dryCity.setFundWithdrawal(steps * TreasuryFund.WITHDRAWAL_STEP);
        TreasuryFund dry = dryCity.getFund();
        double gross = dryCity.fundValue();
        dry.payTransfer(gross, dryCity.fundIdleCash(), CityCalendar.yearOf(dryCity.getMonth()));
        double owed = dry.getToRaise();
        check("fixture: the illiquid book leaves a positive withdrawal unpaid and no cash", owed > 0 && dry.getCash() == 0);
        dry.startMonth();
        close("the unpaid withdrawal survives the fund's month opening", dry.getToRaise(), owed, 0);
        double dryDue = TreasuryFund.dueAt(steps, gross - Math.max(0, owed), dryCity.fundIdleCash());
        close("with no cash, the city's due still reserves the whole carried promise", dryCity.fundTransferDue(), dryDue, 0);
        close("with no cash, the preview still reserves the whole carried promise",
                PolicyPreview.fundWithdrawalAt(dryCity, dryCity.getFundWithdrawal()).due(), dryDue, 0);
        dry.payTransfer(gross, dryCity.fundIdleCash(), CityCalendar.yearOf(dryCity.getMonth()));
        close("fixture: no cash of last month's promise could be paid late", dry.getTransferPaidLate(), 0, 0);
        close("settlement reserves the full promise even when none of it can be paid late", dry.getTransferDue(), dryDue, 0);
    }

    /* ================= 10. the hand ================= */

    /** A fixed issuer with opening capital, listed natively before the hand's interval (FS13H). */
    static Game handCity(String label) {
        Game g = ShortSellingCheck.lineOff(new Game(GameFiles.scratch("fundcheck-hand-" + label)));
        quietly(g::run);
        double openingIssuerCash = 50_000 * PriceLevel.FACTOR;
        double raised = g.getEquity().offer(0, openingIssuerCash, 0, g.getHouseholdBalance(), DebtManager.WORLD_BASE_RATE);
        Sector issuer = g.getSectors().byKey(Equity.COMPANIES[0]);
        issuer.setCash(issuer.getCash() + raised);
        close("fixture: the hand's Retail issuer raises its declared opening cash through its first offering", raised, openingIssuerCash, 0);
        close("fixture: the native offering issues exactly the shares its capital paid for",
                g.getEquity().getShares(0) * g.getEquity().foundingPrice(), raised, 1e-9);
        check("fixture: the world actually holds the new issue, and the fund holds none",
                g.getEquity().getForeignShares(0) == g.getEquity().getShares(0) && g.getEquity().getCityShares(0) == 0);
        quietly(() -> g.fundPayIn(2 * TreasuryFund.OWNERSHIP_LIMIT * openingIssuerCash));
        check("fixture: the hand keeps the ordinary default withdrawal rule", g.getFund().getWithdrawalSteps() == TreasuryFund.DEFAULT_WITHDRAWAL_STEPS);
        check("fixture: the hand's opening month closes its audit", play(g));
        check("fixture: the fixed issuer is listed, live and leaves room for both hand tickets",
                g.getEquity().getShares(0) > 0 && !g.getExchange().atFloor(0)
                        && g.getExchange().fundRoom(g.getEquity(), g.getFund(), 0)
                                > 2 * 100 * PriceLevel.FACTOR / (g.getExchange().fair(0) * .9));
        return g;
    }

    static void theHand() {
        out.println("\n--- 10. the hand: its orders at fair value, and pay-in and draw-out off the surplus ---");
        Game a = copy(), b = copy();
        double x = 50_000 * PriceLevel.FACTOR;   // today's figure, priced at the founding's level (EP1)
        a.setCashForTest(a.getCash() + x);
        b.setCashForTest(b.getCash() + x);
        a.fundPayIn(x);
        play(a);
        play(b);
        // FC2 and REV-FC2b, 2026-11-23: AT THE DEFAULT DIAL, THE PLAYER'S CASE, THE TWINS DIFFER BY THE TRANSFER AND BY THE HOUSEHOLDS' TAXES ON WHAT THE FUND'S
        // BUYING MOVED. On FC2's path a's fund bought 5,016 Industry shares, 3.66 of Retail and a sliver of Freight with its pay-in, and the households' sales
        // realised other gains than b's: the capital gains tax was D$0.0826 in a and D$0.1167 in b, so the balance differed by D$39.0966 where the transfer
        // paid differed by D$39.1307. That is the market's effect of the fund's buying, booked as the households' tax, not the pay-in's on the budget: the
        // law reads both taxes on the shares (NationalAccounts.getCapitalGainsTax(), getDividendTax()) from the model and asserts the pay-in moves nothing more.
        NationalAccounts na = a.getEconomyManager().getNationalAccounts(), nb = b.getEconomyManager().getNationalAccounts();
        double gainsMoved = na.getCapitalGainsTax() - nb.getCapitalGainsTax(), dividendsMoved = na.getDividendTax() - nb.getDividendTax();
        out.printf("  at the default: the balance %,.6f and %,.6f, the transfer paid %,.6f and %,.6f, the households' capital gains tax %,.6f and %,.6f, their dividend tax %,.6f and %,.6f%n",
                na.getBalance(), nb.getBalance(), a.getFund().getTransferPaid(), b.getFund().getTransferPaid(),
                na.getCapitalGainsTax(), nb.getCapitalGainsTax(), na.getDividendTax(), nb.getDividendTax());
        close("a pay-in is not spending: at the default dial the budget moves by the fund's transfer on it and by the households' taxes on the shares its buying moved, read from the model, and nothing more",
                na.getBalance() - nb.getBalance(), (a.getFund().getTransferPaid() - b.getFund().getTransferPaid()) + gainsMoved + dividendsMoved, 1e-6);
        // ...and over the default the rule buys nothing (sellsToPay(): the dial spends the fund), so the twins' markets are alike and the transfer is all that is
        // between them; the cash x is far over the month's due at the dial, so the fund sells nothing either (the fixture below). These twins are two more copies
        // of the founding; a itself plays on at the default for what follows.
        Game pa = copy(), pb = copy();
        for (Game t : java.util.List.of(pa, pb)) {
            t.setFundWithdrawal((TreasuryFund.DEFAULT_WITHDRAWAL_STEPS + 1) * TreasuryFund.WITHDRAWAL_STEP);
            t.setCashForTest(t.getCash() + x);
        }
        pa.fundPayIn(x);
        play(pa);
        play(pb);
        double marketHeld = 0;
        for (Game t : java.util.List.of(pa, pb)) {
            marketHeld += t.getBondMarket().faceHeldByCity();
            for (int c = 0; c < Equity.COMPANIES.length; c++) marketHeld += t.getEquity().getCityMarketShares(c);
        }
        check("fixture: over the default the rule buys nothing, so neither twin's fund holds a share or a bond of the market, and a's holds its cash",
                pa.getFund().sellsToPay() && pb.getFund().sellsToPay() && marketHeld == 0 && pa.getFund().getCash() > 0
                        && pa.getFund().getToRaise() == 0 && pb.getFund().getToRaise() == 0);
        double surplusA = pa.getEconomyManager().getNationalAccounts().getBalance();
        double surplusB = pb.getEconomyManager().getNationalAccounts().getBalance();
        close("...and over the default, where the fund buys nothing, the budget moves by the fund's transfer on the pay-in and nothing more",
                surplusA - surplusB, pa.getFund().getTransferPaid() - pb.getFund().getTransferPaid(), 1e-6);
        check("...and the journal names it", journalHas(a, "Paid into the fund", -x));
        double drawn = a.fundDrawOut(1_000 * PriceLevel.FACTOR);
        check("a draw-out moves what the fund's cash holds back", drawn == 1_000 * PriceLevel.FACTOR);
        // The played town's Retail may be at its cap or at the floor. The hand needs a live issuer with room;
        // cause that opening state separately, keeping the played twins' money and tax laws above (FS13H).
        Game hand = handCity("orders");
        hand.fundBuyShares(0, 100 * PriceLevel.FACTOR);
        check("the hand's order waits for the step", hand.getFund().getHandOrders().size() == 1);
        check("the hand's fair-value step closes its audit", play(hand));
        check("...and is posted at it, at fair value", hand.getFund().getHandOrders().isEmpty()
                && hand.getFund().getPosted().size() == 1
                && hand.getExchange().bookOf(0).bids().stream().anyMatch(o -> o.who().equals(Exchange.FUND_HAND))
                && hand.getExchange().bookOf(0).bids().stream().filter(o -> o.who().equals(Exchange.FUND_HAND))
                        .allMatch(o -> Math.abs(o.price() - hand.getExchange().fair(0)) < 1e-12));
        // 0.7.39 (the project's spec-fund-0739.md, D2 and D3): a price the player names, and an order cancelled before the step.
        double limit = hand.getExchange().fair(0) * .9;
        check("fixture: the live issuer still has room and cash for the limit and cancellation tickets",
                !hand.getExchange().atFloor(0)
                        && hand.getExchange().fundRoom(hand.getEquity(), hand.getFund(), 0) > 2 * 100 * PriceLevel.FACTOR / limit
                        && hand.getFund().getCash() > 2 * 100 * PriceLevel.FACTOR);
        hand.fundBuyShares(0, 100 * PriceLevel.FACTOR, limit);
        hand.fundBuyShares(0, 100 * PriceLevel.FACTOR);
        check("fixture: two orders wait for the step, one at a price the player named",
                hand.getFund().getHandOrders().size() == 2 && hand.getFund().getHandOrders().get(0).limit() == limit);
        check("...and the second can be cancelled", hand.fundCancelOrder(1) && hand.getFund().getHandOrders().size() == 1);
        check("the hand's limit step closes its audit", play(hand));
        check("a limit posts at its limit", hand.getFund().getPosted().size() == 1
                && hand.getFund().getPosted().get(0).price() == limit
                && hand.getExchange().bookOf(0).bids().stream().anyMatch(o -> o.who().equals(Exchange.FUND_HAND))
                && hand.getExchange().bookOf(0).bids().stream().filter(o -> o.who().equals(Exchange.FUND_HAND))
                        .allMatch(o -> o.price() == limit));
        check("a cancelled order never reaches the step", hand.getFund().getHandOrders().isEmpty()
                && hand.getFund().getPosted().stream().noneMatch(o -> o.limit() == 0));

        Game capped = handCity("cap");
        Exchange ex = capped.getExchange();
        TreasuryFund fund = capped.getFund();
        double cap = TreasuryFund.OWNERSHIP_LIMIT * capped.getEquity().getShares(0), price = ex.fair(0);
        double cashBefore = fund.getCash(), worldBefore = capped.getEquity().getForeignShares(0);
        check("fixture: the fresh fund holds none of the control before its cap purchases", capped.getEquity().getCityMarketShares(0) == 0);
        // Only opening orders on this fresh fixture's book are withdrawn; no holding or cost basis is removed.
        ex.bookOf(0).withdrawAll();
        // The actual world holding, and the fund's cash and ledger, all go through the clearing.
        ex.tradeForCheck(0, Exchange.WORLD, OrderBook.Side.SELL, price, cap);
        ex.tradeForCheck(0, Exchange.FUND_HAND, OrderBook.Side.BUY, price, cap);
        close("fixture: native purchases put the control exactly at its ownership cap", capped.getEquity().getCityMarketShares(0), cap, 1e-9);
        close("the cap purchases debit actual fund cash", cashBefore - fund.getCash(), cap * price, 1e-9);
        close("the cap purchases take actual world holdings", worldBefore - capped.getEquity().getForeignShares(0), cap, 1e-9);
        FundLedger.Lot lot = fund.getLedger().lot(FundLedger.shareKey(Equity.COMPANIES[0]));
        check("the cap purchases carry their actual cost into the fund ledger", lot != null && Math.abs(lot.acb() - cap * price) < 1e-9);
        check("fixture: the live control has no ownership room", !ex.atFloor(0) && ex.fundRoom(capped.getEquity(), fund, 0) <= OrderBook.DUST);
        double bought = fund.getSharesBought();
        capped.fundBuyShares(0, 100 * PriceLevel.FACTOR, price * .9);
        check("the no-room control's step closes its audit", play(capped));
        check("a hand buy with no room is rejected, with its cap reason in the ledger", fund.getPosted().isEmpty()
                && ex.bookOf(0).bids().stream().noneMatch(o -> o.who().equals(Exchange.FUND_HAND))
                && fund.getLedger().getActivity().stream().anyMatch(row -> row.month() == capped.getMonth()
                        && row.hand() && row.buy() && row.kind().equals(FundLedger.LAPSED)
                        && FundLedger.shareKey(Equity.COMPANIES[0]).equals(row.key()) && row.limit() == price * .9
                        && ("no room under the " + Math.round(TreasuryFund.OWNERSHIP_LIMIT * 100) + "% cap").equals(row.note())));
        close("the rejected ticket buys no shares", fund.getSharesBought(), bought, 0);
        close("the rejected ticket leaves the control's actual holding at the cap", capped.getEquity().getCityMarketShares(0), cap, 1e-9);
    }

    /* ================= 11. the save ================= */

    static void theSave() {
        out.println("\n--- 11. every piece through a save, and an older save's fund ---");
        Game g = copy();
        g.setRescueMode(TreasuryFund.RescueMode.AUTOMATIC);
        g.setFundDial(2.5);
        g.setCashForTest(g.getCash() + 100_000 * PriceLevel.FACTOR);
        g.fundPayIn(60_000 * PriceLevel.FACTOR);
        play(g);
        Bank bank = g.getBank();
        takeEquityToOwn(bank, own -> .9 * own.minimumEquity());
        quietly(() -> g.getFund().noteOffered(g.getMonth()));
        g.acceptPreferredOffer();
        takeEquityToOwn(bank, own -> own.minimumEquity());
        bank.payPreferredDividends();
        g.fundBuyShares(0, 500 * PriceLevel.FACTOR);
        quietly(() -> g.saveGame(3));
        Game back = ShortSellingCheck.lineOff(new Game(files));
        back.holdCausesOfDeathOff();   // R0b call 7: as the city (main()); the hold is not saved
        quietly(() -> back.loadGameSave(3));
        TreasuryFund f = g.getFund(), r = back.getFund();
        check("the dial and the rescue setting", r.getDial() == 2.5 && r.getRescueMode() == TreasuryFund.RescueMode.AUTOMATIC);
        close("its cash", r.getCash(), f.getCash(), 1e-9);
        boolean shares = true;
        for (int c = 0; c < Equity.COMPANIES.length; c++) {
            shares &= Math.abs(back.getEquity().getCityShares(c) - g.getEquity().getCityShares(c)) < 1e-9
                    && Math.abs(back.getEquity().getCityRescueShares(c) - g.getEquity().getCityRescueShares(c)) < 1e-9;
        }
        check("its shares, both books, on the register", shares);
        close("its bonds, on the bonds", back.getBondMarket().faceHeldByCity(), g.getBondMarket().faceHeldByCity(), 1e-9);
        close("the preferred", back.getBank().preferredOutstanding(), bank.preferredOutstanding(), 1e-9);
        close("...its arrears", back.getBank().getPreferredArrears(), bank.getPreferredArrears(), 1e-9);
        check("...its anniversary and warrants", back.getBank().getPreferred().size() == bank.getPreferred().size()
                && back.getBank().getPreferred().get(0).issued() == bank.getPreferred().get(0).issued()
                && back.getBank().getPreferred().get(0).warrantShares() == bank.getPreferred().get(0).warrantShares());
        check("the player's order waiting for the step", r.getHandOrders().size() == 1
                && r.getHandOrders().get(0).amount() == f.getHandOrders().get(0).amount());
        check("its record of the offers", r.getOffersAccepted() == f.getOffersAccepted()
                && r.getAcceptedMonth() == f.getAcceptedMonth());
        close("its value", back.fundValue(), g.fundValue(), 1e-6);
        check("fixture: the month just closed paid a transfer and bought something", f.getTransferDue() > 0
                && f.getMonthBought() > 0);
        check("...and the month's transfer and flows, which the Fund page reads, come back with it",
                r.getTransferDue() == f.getTransferDue() && r.getTransferPaid() == f.getTransferPaid()
                        && r.getMonthDividends() == f.getMonthDividends() && r.getMonthCoupons() == f.getMonthCoupons()
                        && r.getMonthPrincipal() == f.getMonthPrincipal() && r.getMonthBought() == f.getMonthBought()
                        && r.getMonthSold() == f.getMonthSold());
        check("...and the part of it struck on the idle cash, this month's and the life total (RB1)",
                r.getTransferFromIdle() == f.getTransferFromIdle() && r.getTransfersFromIdle() == f.getTransfersFromIdle());
        TreasuryFund old = new TreasuryFund();
        old.restore(null);
        check("a save from before the fund loads it empty, the dial at 0, the rescue on the button",
                old.isEmpty() && old.getDial() == 0 && old.getRescueMode() == TreasuryFund.RescueMode.BUTTON
                        && !old.isOfferPending());
    }

    /* ================= 12. Insane ================= */

    static void insane() {
        out.println("\n--- 12. Insane: nothing, and the ground owed abroad ---");
        Founding insane = Founding.named("Insane", Founding.Preset.INSANE, WorldEconomy.DEFAULT_MEAN_INFLATION);
        check("D$0 and US$0 read back as Insane", Founding.Preset.of(0, 0) == Founding.Preset.INSANE
                && insane.problem() == null);
        check("...and a custom founding still takes at least D$6M", Founding.cashProblem(Founding.MIN_CASH - 1) != null);
        Game g = ShortSellingCheck.lineOff(new Game(GameFiles.scratch("fundcheck-insane"), insane));
        quietly(g::run);
        check("the treasury holds nothing and the vault nothing",
                g.getCash() == 0 && g.getForeignAccounts().getReservesUsd() == 0);
        Debt land = null;
        int pieces = 0;
        for (Debt d : g.getDebtManager().getDebt()) { land = d; pieces++; }
        check("it owes one piece of paper", pieces == 1);
        check("...a dollar term loan abroad", land instanceof LongTermBond && land.isForeign());
        LongTermBond bond = (LongTermBond) land;
        close("...at 3%", bond.getCouponRate(), Founding.INSANE_LAND_COUPON, 1e-15);
        check("...for twenty years", bond.getDuration() == Founding.INSANE_LAND_YEARS * 12);
        // 0.7.106 (Jerus's B): for the plots it owns, not STARTING_SQ_FT's square feet - its centre as the
        // land office charges ground, the founding lake its first water plant needs among them (A24).
        CityLand centre = g.getLandManager().getCityLand();
        close("...for the plots it was founded on, as the land office charges ground, at the opening dollar price",
                bond.principalInCurrency(), LandMarket.openingUsdPerSqFt() * (centre.centreKm2(CityLand.DRY)
                        + LandMarket.FRESH_PRICE_SHARE * centre.centreKm2(CityLand.FRESH)
                        + LandMarket.SEA_PRICE_SHARE * centre.centreKm2(CityLand.SEA)) * LandManager.SQ_FT_PER_KM2, 1e-9);
        close("...the figure the founding screen quotes for its world", bond.principalInCurrency(),
                Founding.landBondUsd(g.getFounding().getWorldSeed()), 0);
        check("...more than STARTING_SQ_FT at that price: its dry plots are a little more, and its lake is in it",
                bond.principalInCurrency() > LandManager.STARTING_SQ_FT * LandMarket.openingUsdPerSqFt()
                        && centre.centreKm2(CityLand.FRESH) >= LandManager.FOUNDING_FRESH_KM2);
        out.printf("   the land bond: US$%,.0fk face, worth US$%,.0fk on the world's curve; the window abroad: %s%n",
                bond.principalInCurrency(), g.getDebtManager().marketValue(bond) / Math.max(1e-9, g.getForeignAccounts().getRate()),
                g.foreignWindowOpen() ? "open" : "shut - " + g.foreignWindowReason());
        // 0.7.14 asserted here that the clock and the time skip refused this city until it
        // borrowed; Jerus's "Play runs on advances" and "Skip runs too" (0.7.15) took both
        // stops out, and section 13 runs it unborrowed instead.
        final int[] ran = new int[1];
        double village = Founding.whatItBuys(g.getBuildingManager().getTemplates(), 0, 0).village();
        DebtQuote quote = g.quoteLongBondForCash(village, Game.BUILD_BOND_YEARS, Game.BUILD_BOND_GRANULE);
        out.printf("   day 0: the village invoiced $%,.0fk; the %d-year bond for it at %.2f%%, $%,.0fk of face%n",
                village, Game.BUILD_BOND_YEARS, quote.marketRate() * 100, quote.faceValue());
        check("a day-0 city is quoted a bond", !quote.isEmpty() && quote.cashReceived() >= village);
        DebtQuote note = g.quoteTBill(village, Game.BUILD_NOTE_MONTHS, Game.BUILD_NOTE_GRANULE);
        out.printf("   ...the %d-month note for it at %.2f%%, $%,.0fk of face%n", Game.BUILD_NOTE_MONTHS,
                note.marketRate() * 100, note.faceValue());
        check("...and the note", !note.isEmpty() && note.cashReceived() >= village);
        BuildingsTemplate house = template(g, "House");
        check("the build screen at D$0: a house asks for funding, the whole of it",
                g.buildStack(house, 1, false) == Game.BuildResult.NEEDS_FUNDING && g.buildFundingGap(house, 1) > 0);
        java.util.List<Integer> plot = g.nextLandParcels(1);
        check("the land office at D$0: a plot asks for funding, and is quoted both offers",
                !plot.isEmpty() && g.landNeedsFunding(plot) && g.landCashGap(plot) > 0
                        && !g.quoteLongBondForCash(g.landCashGap(plot), Game.BUILD_BOND_YEARS, Game.BUILD_BOND_GRANULE).isEmpty()
                        && !g.quoteTBill(g.landCashGap(plot), Game.BUILD_NOTE_MONTHS, Game.BUILD_NOTE_GRANULE).isEmpty());
        quietly(() -> g.handleLongBondForCash(village, Game.BUILD_BOND_YEARS, Game.BUILD_BOND_GRANULE));
        check("borrowed, the treasury holds cash", g.getCash() > 0);
        quietly(() -> ran[0] = g.simulateMonths(1));
        check("...a month", ran[0] == 1);
        MoneyAudit.Result r = g.getLastMoneyAudit();
        check("...and its audit closes", Math.abs(r.residual) <= MoneyAudit.CENT || r.relative() <= 1e-7);
    }

    /* ================= 13. Insane, never borrowing (0.7.15) ================= */

    /**
     * Jerus, asked whether play should work before the city borrows: "Play
     * works from day one. The central bank covers what the treasury must pay,
     * which starts with just the land bond's coupon; optional spending is
     * refused." And of the time skip, "Skip runs too". So an Insane city that
     * never borrows is played a year through the skip, as a player leaving it
     * alone would.
     */
    static void insaneOnAdvances() {
        out.println("\n--- 13. Insane, never borrowing: play runs on the central bank's advances ---");
        Founding insane = Founding.named("Insane", Founding.Preset.INSANE, WorldEconomy.DEFAULT_MEAN_INFLATION);
        Game g = ShortSellingCheck.lineOff(new Game(GameFiles.scratch("fundcheck-insane-advances"), insane));
        quietly(g::run);
        CentralBank cb = g.getCentralBank();
        check("day 0: nothing in the treasury and no revenue behind it, so the central bank's ceiling is nothing",
                g.getCash() == 0 && cb.ceiling() == 0);
        check("...and nothing that is not a promise may be spent", g.discretionaryRoom() == 0);
        Game twin = ShortSellingCheck.lineOff(new Game(GameFiles.scratch("fundcheck-insane-twin"), insane));
        quietly(twin::run);
        check("...a purchase asked of it is refused whole, and nothing is owed for it",
                twin.treasuryPays(TreasuryLine.BUILDINGS, 1_000) == 0 && twin.getCash() == 0 && twin.getArrearsTotal() == 0);
        check("...a discretionary line is refused, and owed as arrears",
                twin.treasuryPays(TreasuryLine.CITY_REPAIRS, 1_000) == 0 && twin.getCash() == 0
                        && twin.getArrearsTotal() == 1_000);
        check("...and a promise is paid past it, taking the treasury under nothing",
                twin.treasuryPays(TreasuryLine.PENSIONS, 1_000) == 1_000 && twin.getCash() == -1_000);

        LongTermBond land = (LongTermBond) g.getDebtManager().getDebt().get(0);
        double couponUsd = Founding.landBondUsd(g.getLandManager().getCityLand()) * Founding.INSANE_LAND_COUPON / 12;
        int monthsLeft = land.getRemainingMonths();
        boolean everyMonthRan = true, everyAuditClosed = true, everyCoupon = true, withinRoom = true;
        double cashAfterOne = Double.NaN, paidInOne = Double.NaN, rateInOne = Double.NaN, advancedInTwo = Double.NaN;
        double mostOwed = 0;
        int mostOwedMonth = 0;
        final int[] ran = new int[1];
        for (int m = 1; m <= 12; m++) {
            double rate = g.getForeignAccounts().getRate();
            double room = g.discretionaryRoom();
            quietly(() -> ran[0] = g.simulateMonths(1));
            everyMonthRan &= ran[0] == 1;
            MoneyAudit.Result r = g.getLastMoneyAudit();
            everyAuditClosed &= (Math.abs(r.residual) <= MoneyAudit.CENT || r.relative() <= 1e-7)
                    && Math.abs(g.getPostAuditDrift()) <= MoneyAudit.CENT;
            double paid = g.getForeignInterestPaidThisMonth();
            everyCoupon &= Math.abs(paid - couponUsd * rate) <= 1e-9 * Math.max(1, paid);
            NationalAccounts books = g.getEconomyManager().getNationalAccounts();
            double discretionary = books.getCapitalSpending() + books.getLandPurchases()
                    + books.getStudentGrants() + books.getSubsidies();
            withinRoom &= discretionary <= room + 1e-9;
            if (m == 1) { cashAfterOne = g.getCash(); paidInOne = paid; rateInOne = rate; }
            if (m == 2) advancedInTwo = cb.getAdvancedToTreasury();
            if (cb.getAdvancesToTreasury() > mostOwed) { mostOwed = cb.getAdvancesToTreasury(); mostOwedMonth = g.getMonth(); }
        }
        check("an Insane city that never borrowed runs twelve months through the time skip", everyMonthRan && g.getMonth() == 13);
        check("...and the audit closes every month, nothing moving after it", everyAuditClosed);
        close("month one pays the land bond's coupon, a twelfth of INSANE_LAND_COUPON on its face at the month's rate",
                paidInOne, couponUsd * rateInOne, 1e-9);
        check("...from a treasury that held nothing, which the month leaves overdrawn", cashAfterOne < 0);
        close("month two's settle: the central bank advances the whole shortfall", advancedInTwo, -cashAfterOne, 1e-9);
        check("every month's coupon is paid, the land bond owed whole and never missed",
                everyCoupon && land.getRemainingMonths() == monthsLeft - 12
                        && land.principalInCurrency() == Founding.landBondUsd(g.getLandManager().getCityLand())
                        && g.getDebtManager().getDefaultScar() == 0);
        check("nothing that is not a promise was spent past the room the month opened with", withinRoom);
        check("...and it borrowed nothing: the land bond is still all it owes",
                g.getDebtManager().getDebt().size() == 1);
        out.printf("   after a year: owes the central bank $%,.2fk (at most $%,.2fk, m%d); the treasury holds $%,.0fk;"
                        + " %d people%n", cb.getAdvancesToTreasury(), mostOwed, mostOwedMonth, g.getCash(),
                g.getPopulationManager().getPopulation());
    }
}
