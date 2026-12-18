package ham.citybuildersim;

import java.io.OutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;


/**
 * A credit crunch and the city's homes (MC1, 2026-11-20): a bank whose
 * leverage ratio binds, standing in its band between its leverage minimum and
 * its target, the landlords' insured mortgages refused at its door for its
 * capital, and the owners asked for what the till lacks on the order.
 *
 * WHY: CU2's 80-run ensemble found SHOCK seed 13 with up to 174 households
 * with neither a home nor one to double up in (m738-776, F1's one finding):
 * every month from m705 to m772 the landlords' plan asked for 20-33 Low-Rise
 * Apartments, and the door refused each order for the bank's capital
 * (BusinessDebtManager.canFundMortgage(), MORTGAGE_CAPITAL) while its leverage
 * ratio bound. One block was built in 70 months. The owners were asked only
 * for the down payment, which buys nothing when the bank lends nothing; HN1's
 * door buys outright only what the till already holds. Now, while the bank's
 * capital rule has no room for the order's mortgage, the owners are asked for
 * what the till lacks on the order (Game.consider(), ...AND THE WHOLE ORDER
 * WHILE THE BANK IS SHORT; docs/queue/MC1-notes.md has the three candidates).
 * This harness builds the crunch itself rather than waiting for a played path
 * to reach one: a desk and a bank by hand for the test, and a played city
 * whose bank its restore setters hold halfway down its leverage band, its
 * homes cut at the start to the doubling valve's last few households.
 *
 * WHY THE HOLD MOVES CASH AND DEPOSITS FROM ABROAD TOGETHER (FS9: the
 * played city moved under it with HN1-A, seed 13 standing at 483
 * households at m150 where it stood at 930): the desks' capital rule is
 * struck inside the month, in Game.startOfMonthUpdate() (strikeBankBonds(),
 * lendingGrowthLimit(), lendsOnlyToKeepBorrowersGoing(), leverageBinds()),
 * and the bank's equity and exposure hardly move between the hold before
 * the month and that strike. What had moved was the book: it weighs nearly
 * all of the bank's exposure, so the risk-based requirement (CAPITAL_RATIO
 * of the weighted book) was the larger of the two, and a hold by cash alone
 * set the leverage ratio to the band while the leverage requirement did not
 * bind: the rule was the risk weights', the bank under its risk minimum
 * and lending only to keep borrowers going, most months. The hold now
 * brings the exposure to BINDS_BY times what the risk weights ask (cash,
 * funded by deposits from abroad, which weigh nothing) and sets the equity
 * by the deposits, so the leverage requirement is the larger and the ratio
 * stands in its band at the strike. Game.nextMonth() sets the deposits
 * from abroad back to the hot money's stock after the strike, so the bank
 * a month ends on is not the one its rule was struck on: section 4 holds
 * and strikes again before its order.
 *
 * What this has to prove:
 *   1. the door's capital test asked first (mortgageShortOfCapital()) says
 *      what the door says, records nothing, and is no while the risk weights
 *      bind, the lender is shut, the landlord is banned or past its default
 *      point; the owners are asked for the whole order (ownersAskOnMortgage())
 *      only while it says short, on the loan the door is asked for once the
 *      down payment is in, never on the cost less a till under the down
 *      payment (REV-MC1);
 *   2. the fixture: a played city whose bank's leverage requirement is the
 *      larger and its ratio held in its band before every month of the crunch
 *      (so the rule the month strikes is the band's), its landlords asking for homes the
 *      lender's own test passes and the bank has no capital to lend on (the tenants
 *      given the means until they have: HO1, fundTheTenants()), ground for GROUND_BLOCKS of their blocks
 *      stood before every month (FS9: HT1's path left them none for 25 months),
 *      its households doubled up to within a few of the valve's ceiling;
 *   3. through the crunch the owners put in what the till lacked, homes are
 *      built, no month leaves more households with no home
 *      (FamilyModel.getStillUnplaced()) than the crunch's first, each month over
 *      WATCH is one the bank was short for the landlords' order, and once the
 *      owners' first homes stand none is over WATCH (LongPlaytest's watch; R1g:
 *      a crunch that stops building leaves newcomers with no home until it
 *      resumes, Calgary 1905-1913, section 3's banner), and no
 *      month the door trimmed is left marked as held for the bank's capital;
 *   4. an order of six caused at the crunch's end (REV-FB15), since the
 *      played crunch asks for one block at a time once the door prices it,
 *      the bank held in its band and the rule struck on it by hand just
 *      before, the yard emptied and the planner's land refreshed after the
 *      plots bought, so the door buys the materials at the market's quote and
 *      the planner at the yard's world price, and the two part (either way: FS9):
 *      the lender reads it, and the owners are offered what the till lacks,
 *      at the door's own price (FB15, HN1-A; red on main's classes); where
 *      their issue falls short, the door trims for the bank's capital what
 *      equity did not cover, builds what the till buys, and leaves it
 *      unmarked (HN1, REV-HN1-1).
 */
public final class CreditCrunchCheck {

    static PrintStream out;
    static int fails;

    static final String RE = Sectors.REAL_ESTATE;

    static void check(String label, boolean ok) {
        out.println((ok ? "  ok   " : "  FAIL ") + label);
        if (!ok) fails++;
    }

    public static void main(String[] args) throws Exception {
        out = System.out;
        Locale.setDefault(Locale.ROOT);
        theTestAskedFirst();
        theRescue();
        theSavedDialRescues();
        thePlayedCrunch();
        out.println(fails == 0 ? "\nCreditCrunchCheck: all passed" : "\nCreditCrunchCheck: " + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    /** The saved leverage dial's two bounds: the native exit proves the quote, without copying its algebra. */
    static void theSavedDialRescues() throws Exception {
        out.println("\n--- 1d. saved leverage bounds: caused premises, then minimal native rescues ---");
        BankRules.Dial dial = BankRules.Dial.LEVERAGE_MINIMUM;
        double large = 100 * Bank.PAID_IN_PER_BRANCH;
        double hole = Bank.PAID_IN_PER_BRANCH / 10;
        for (double bound : new double[]{dial.min, dial.max}) {
            String label = BankRules.reading(dial, bound);
            GameFiles files = GameFiles.scratch("credit-rescue-dial");
            Game saved = new Game(files);
            Game g = new Game(files);
            PrintStream quiet = new PrintStream(OutputStream.nullOutputStream());
            try {
                System.setOut(quiet);
                saved.run();
                saved.getBank().rules().set(dial, bound);
                saved.saveGame(10, "CreditCrunchCheck's saved leverage bound");
                g.loadGameSave(10);
            } finally { System.setOut(out); quiet.close(); }
            double[] rules = g.getBank().rules().toSave();
            check("dial " + label + " fixture guard: native save/load retains the bound in the live rule and saved array",
                    g.getBank().leverageMinimum() == bound && rules[dial.ordinal()] == bound);
            Bank bank = failedBank(large, 0, 0);
            bank.rules().restore(rules);
            java.lang.reflect.Field field = Game.class.getDeclaredField("bank");
            field.setAccessible(true);
            field.set(g, bank);
            double cash = bank.getCash(), exposure = bank.exposure(), equity = bank.equity();
            double quote = g.bankRecapitalisationNeeded();
            int failures = bank.getFailures();
            check("dial " + label + " fixture guard: an actual failure at the persisted bound is leverage-bound above the branch floor",
                    bank.isInResolution() && failures == 1 && cents(equity + hole)
                    && bank.leverageMinimum() == bound && bank.leverageBinds() && bank.getWeightedBook() == 0
                    && bank.borrowings() == 0 && cents(exposure - large)
                    && bank.resolutionExitEquity() > Bank.PAID_IN_PER_BRANCH && quote > hole);

            Bank partial = failedBank(large, 0, 0);
            partial.rules().restore(rules);
            partial.takeResolutionCapital(quote - MoneyAudit.CENT);
            check("dial " + label + " regression: a cent below the quote remains frozen below its native post-payment exit",
                    partial.isInResolution() && partial.equity() < partial.resolutionExitEquity()
                    && cents(partial.getCash() - cash - quote + MoneyAudit.CENT)
                    && cents(partial.equity() - equity - quote + MoneyAudit.CENT));

            double treasury = g.getCash(), pooled = MoneyAudit.pooled(g);
            double paid;
            try { System.setOut(quiet = new PrintStream(OutputStream.nullOutputStream())); paid = g.resolveBank(); }
            finally { System.setOut(out); quiet.close(); }
            TreasuryFund.Resolution r = g.getLastResolution();
            out.printf(Locale.ROOT, "   saved dial %s: quote %.17g paid %.17g equity %.17g exit %.17g frozen %s; treasury %.17g -> %.17g, cash %.17g -> %.17g, exposure %.17g -> %.17g, advanced %.17g%n",
                    label, quote, paid, bank.equity(), bank.resolutionExitEquity(), bank.isInResolution(),
                    treasury, g.getCash(), cash, bank.getCash(), exposure, bank.exposure(), r == null ? Double.NaN : r.advanced());
            check("dial " + label + " regression: the native game rescue reopens at exactly its post-payment exit without excess capital",
                    paid > 0 && cents(paid - quote) && !bank.isInsolvent()
                    && cents(bank.equity() - bank.resolutionExitEquity()) && bank.getFailures() == failures);
            check("dial " + label + " regression: the resolved bank cannot charge the treasury a second time",
                    !g.canResolveBank() && g.resolveBank() == 0 && g.getLastResolution() == r);
            check("dial " + label + ": the actual treasury and bank transfer conserves cash and reconciles equity and the sheet to the cent",
                    cents(g.getCash() - treasury + paid) && cents(bank.getCash() - cash - paid)
                    && cents(bank.equity() - equity - paid) && cents(MoneyAudit.pooled(g) - pooled)
                    && cents(bank.totalAssets() - bank.totalLiabilities() - bank.equity()) && cents(bank.sheetResidual()));
            check("dial " + label + ": native cash-first advance, hole, exit and rescue shares book every dollar paid",
                    r != null && cents(r.paid() - paid) && cents(r.fromCash() - Math.min(Math.max(0, treasury), paid))
                    && cents(r.advanced() - (paid - Math.min(Math.max(0, treasury), paid)))
                    && cents(r.shortfall() - hole) && cents(r.shortfall() + r.exitCapital() - paid)
                    && r.shares() > 0 && cents(r.shares() - g.getEquity().getShares(Equity.BANK))
                    && g.getHouseholdBalance().sharesHeld(Equity.BANK) == 0);
        }
    }

    /* =====================================================================
       1. THE DOOR'S CAPITAL TEST, ASKED FIRST - a desk and a bank by hand
       ===================================================================== */

    /** What the landlords owe before the month, and what they own: room to spare under the default point. */
    static final double OWED = 1_000_000, OWNED = 100_000_000;

    /**
     * A bank of one branch whose whole exposure is its cash, funded by deposits
     * from abroad: nothing weighs, so its leverage requirement is the larger,
     * and its leverage ratio stands where its liabilities put it - x of the way
     * from LEVERAGE_RATIO_MIN to its leverage target.
     */
    static Bank bankAt(double x, double exposure) {
        Bank bank = new Bank();
        bank.refresh(1, 0, 0, 0, 0, 0);
        bank.setCash(exposure);
        for (int i = 0; i < 4; i++) {
            double ratio = Bank.LEVERAGE_RATIO_MIN + x * (bank.leverageTarget() - Bank.LEVERAGE_RATIO_MIN);
            bank.setForeignDeposits(exposure * (1 - ratio));
        }
        return bank;
    }

    /** The landlords' shortfall whose mortgage's principal is this (Mortgage.loanFor(), the premium added). */
    static double shortfallFor(double principal) {
        return principal / (1 + Mortgage.premiumRate()) * (1 - Bank.LOAN_FEE * (1 + Mortgage.premiumRate()));
    }

    /** The landlords' desk, owing OWED on an insured mortgage, under that bank's rule for the month. */
    static BusinessDebtManager deskUnder(Bank bank) {
        BusinessDebtManager desk = new BusinessDebtManager();
        desk.setInsuredMortgageRate(.04);
        desk.setAssets(RE, OWNED);
        desk.issueMortgage(RE, shortfallFor(OWED), 0);
        desk.startAuditMonth();
        desk.setCapitalRule(bank.lendingGrowthLimit(), bank.lendsOnlyToKeepBorrowersGoing(), bank.leverageBinds());
        desk.setProjectBudget(bank);
        return desk;
    }

    /** The door's answer on a mortgage of this principal, on a building costing plenty more. */
    static boolean door(BusinessDebtManager desk, double principal) {
        double shortfall = shortfallFor(principal);
        return desk.canFundMortgage(RE, shortfall, shortfall * 10);
    }

    static void theTestAskedFirst() {
        out.println("--- 1. the door's capital test asked first says what the door says, and records nothing ---");
        Bank half = bankAt(.5, 10_000_000);
        BusinessDebtManager desk = deskUnder(half);
        double ask = OWED * .05;
        out.printf("   in the band: leverage ratio %.4f, minimum %.4f, target %.4f%n",
                half.leverageRatio(), Bank.LEVERAGE_RATIO_MIN, half.leverageTarget());
        check("fixture: the bank's leverage requirement is the larger and it stands in its band",
                half.leverageBinds() && desk.isInsuredRationed() && !desk.isKeepGoingOnly()
                        && half.leverageRatio() < half.leverageTarget());
        boolean first = desk.mortgageShortOfCapital(RE, shortfallFor(ask));
        check("in the band the test asked first says the bank has no capital for the mortgage", first);
        check("...and records no refusal", !desk.wasMortgageRefusedForCapital(RE) && !desk.wasRefusedForCapital(RE));
        check("...where the door refuses the same mortgage for the bank's capital",
                !door(desk, ask) && BusinessDebtManager.MORTGAGE_CAPITAL.equals(desk.getMortgageRefusal()));

        Bank over = bankAt(1.5, 10_000_000);
        BusinessDebtManager overDesk = deskUnder(over);
        double room = over.leverageHeadroom();
        check("fixture: over its target the bank has finite room for insured growth (BF1)",
                Double.isInfinite(overDesk.getCapitalGrowth()) && over.leverageBinds() && room > 0);
        check("over the target a mortgage within the room: the test says no shortage, and the door writes it",
                !overDesk.mortgageShortOfCapital(RE, shortfallFor(room * .5)) && door(overDesk, room * .5));
        check("...one past the room: the test says short, and the door refuses it for the bank's capital",
                overDesk.mortgageShortOfCapital(RE, shortfallFor(room * 2)) && !door(overDesk, room * 2)
                        && BusinessDebtManager.MORTGAGE_CAPITAL.equals(overDesk.getMortgageRefusal()));

        BusinessDebtManager risk = deskUnder(half);
        risk.setCapitalRule(0, true, false);
        check("while the risk weights bind, the insured mortgage is not rationed: no shortage",
                !risk.isInsuredRationed() && !risk.mortgageShortOfCapital(RE, shortfallFor(ask)) && door(risk, ask));
        BusinessDebtManager shut = deskUnder(half);
        shut.setLendingOpen(false);
        check("...and with the lender shut the door's no is not the capital's: no shortage",
                !shut.mortgageShortOfCapital(RE, shortfallFor(ask)) && !door(shut, ask)
                        && BusinessDebtManager.MORTGAGE_BANK_SHUT.equals(shut.getMortgageRefusal()));
        check("...and nothing to borrow is no shortage", !desk.mortgageShortOfCapital(RE, 0));

        BusinessDebtManager banned = deskUnder(half);
        banned.restoreCreditRecord(java.util.Map.of(), java.util.Map.of(RE, 12));
        check("a landlord banned from borrowing is refused for the ban, not the capital: no shortage",
                banned.isBorrowingBlocked(RE) && !banned.mortgageShortOfCapital(RE, shortfallFor(ask))
                        && !door(banned, ask) && BusinessDebtManager.MORTGAGE_BANNED.equals(banned.getMortgageRefusal()));
        BusinessDebtManager broke = deskUnder(half);
        broke.setAssets(RE, OWED / 2);
        broke.setCash(RE, 0);
        check("...nor one past its default point: no shortage",
                !broke.mortgageShortOfCapital(RE, shortfallFor(ask)) && !door(broke, ask)
                        && BusinessDebtManager.MORTGAGE_PAST_DEFAULT_POINT.equals(broke.getMortgageRefusal()));

        out.println("\n--- 1b. the owners are asked for the whole order only while the door would refuse its mortgage for the bank's capital ---");
        double cost = OWED * .2, down = Mortgage.ownFundsFor(cost), held = down / 2;
        check("in the band the owners are asked for what the till lacks on the whole order",
                Math.abs(desk.ownersAskOnMortgage(RE, cost, held) - (cost - held)) < 1e-6);
        check("...and a banned landlord's owners for what it lacks on the down payment, as before",
                Math.abs(banned.ownersAskOnMortgage(RE, cost, held) - (down - held)) < 1e-6);
        check("...as are the owners of a landlord the risk weights leave unrationed",
                Math.abs(risk.ownersAskOnMortgage(RE, cost, held) - (down - held)) < 1e-6);
        /* The door is asked for the loan on the cost less the down payment the owners put in first: a
           till under the down payment must not price the loan on the cost less the till (REV-MC1). */
        BusinessDebtManager fresh = deskUnder(over);
        // An order whose two loans, each a constant times its cost, stand the same ratio either side of the room.
        double prem = 1 + Mortgage.premiumRate();
        double between = room / (prem * Math.sqrt(Mortgage.loanFor(1) * Mortgage.loanFor(1 - Mortgage.ownFundsFor(1))));
        double doorPrincipal = Mortgage.loanFor(between - Mortgage.ownFundsFor(between)) * prem;
        double tillPrincipal = Mortgage.loanFor(between) * prem;
        out.printf(Locale.ROOT, "   over the target, room %.0f: an order of %.0f, its down payment %.0f, the till empty;"
                + " the door's loan %.0f, the loan on the cost less the till %.0f%n",
                room, between, Mortgage.ownFundsFor(between), doorPrincipal, tillPrincipal);
        check("fixture: the bank's room lies between the door's loan and the loan on the cost less the till",
                doorPrincipal < room && room < tillPrincipal);
        double owners = fresh.ownersAskOnMortgage(RE, between, 0);
        check("...so the owners are asked for the down payment only",
                Math.abs(owners - Mortgage.ownFundsFor(between)) < 1e-6);
        check("...and the door writes the mortgage on the rest",
                fresh.canFundMortgage(RE, between - owners, between));
    }

    /** A failed bank whose cash and books are explicit; no failure or recovery flag is forced. */
    static Bank failedBank(double cash, double book, double weighted) {
        Bank bank = new Bank();
        bank.refresh(1, 0, 0, book, 0, 0);
        bank.setWeightedBook(weighted, 0, 0);
        bank.setCash(cash);
        bank.setForeignDeposits(bank.exposure() - bank.borrowings() + Bank.PAID_IN_PER_BRANCH / 10);
        bank.resolveIfFailed();
        return bank;
    }

    static boolean cents(double amount) {
        return Double.isFinite(amount) && Math.round(amount / MoneyAudit.CENT) == 0;
    }

    /** MA2: a resolution must fund its own effect on leverage exposure, with no forced thaw or unbooked cash. */
    static void theRescue() throws Exception {
        out.println("\n--- 1c. a failed bank's paid rescue meets the post-payment exit and conserves the transfer ---");
        double hole = Bank.PAID_IN_PER_BRANCH / 10;
        double large = 100 * Bank.PAID_IN_PER_BRANCH;
        double[][] cases = {{large, 0, 0}, {-hole, large, 0}, {-large, large, 0},
                {0, large, large}, {Bank.PAID_IN_PER_BRANCH, 0, 0}};
        String[] names = {"cash adds exposure", "overdraft cleared", "overdraft remains", "risk weights", "branch floor"};
        for (int i = 0; i < cases.length; i++) {
            double[] c = cases[i];
            Bank bank = failedBank(c[0], c[1], c[2]);
            double before = bank.equity(), cash = bank.getCash(), exposure = bank.exposure();
            double need = bank.recapitalisationNeeded();
            int failures = bank.getFailures();
            check("rescue " + names[i] + ": fixture actually failed and carries its hole",
                    bank.isInResolution() && failures == 1 && cents(before + hole) && need > hole);
            Bank partial = failedBank(c[0], c[1], c[2]);
            partial.takeResolutionCapital(need - MoneyAudit.CENT);
            check("rescue " + names[i] + ": a cent short remains frozen below its actual exit",
                    partial.isInResolution() && partial.equity() < partial.resolutionExitEquity()
                    && cents(partial.getCash() - cash - (need - MoneyAudit.CENT))
                    && cents(partial.equity() - before - (need - MoneyAudit.CENT)));
            bank.takeResolutionCapital(need);
            out.printf(Locale.ROOT, "   rescue %s: cash %.17g -> %.17g, exposure %.17g -> %.17g; paid %.17g, equity %.17g, exit %.17g, frozen %s%n",
                    names[i], cash, bank.getCash(), exposure, bank.exposure(), need, bank.equity(), bank.resolutionExitEquity(), bank.isInResolution());
            check("rescue " + names[i] + ": the quoted payment reopens at the native exit, with the failure retained",
                    !bank.isInsolvent() && bank.equity() >= bank.resolutionExitEquity() - MoneyAudit.CENT / 2
                    && bank.getFailures() == failures);
            boolean caused = switch (i) {
                case 0 -> bank.exposure() > exposure;
                case 1 -> cash < 0 && bank.getCash() > 0 && bank.exposure() > exposure;
                case 2 -> bank.getCash() < 0 && bank.exposure() == exposure;
                case 3 -> !bank.leverageBinds() && cents(bank.resolutionExitEquity() - Bank.CAPITAL_RATIO * c[2] * Bank.RESOLUTION_EXIT_BUFFER);
                default -> cents(bank.resolutionExitEquity() - Bank.PAID_IN_PER_BRANCH);
            };
            check("rescue " + names[i] + ": the named post-payment cash or capital premise actually holds", caused);
            check("rescue " + names[i] + ": cash, equity, liabilities and the balance sheet reconcile to the cent",
                    cents(bank.getCash() - cash - need) && cents(bank.equity() - before - need)
                    && cents(bank.totalAssets() - bank.totalLiabilities() - bank.equity()) && cents(bank.sheetResidual()));
        }
        // A bank can earn part of its way back while still frozen: the quote credits capital already held.
        Bank earned = failedBank(large, 0, 0);
        earned.takeResolutionCapital(2 * hole);
        check("rescue: a positive-equity bank below its exit still remains in resolution", earned.equity() > 0 && earned.isInResolution());
        double held = earned.equity(), needed = earned.recapitalisationNeeded();
        earned.takeResolutionCapital(needed);
        check("rescue: the quote credits existing positive equity and exactly funds the remaining exit",
                !earned.isInsolvent() && cents(earned.equity() - held - needed)
                && cents(earned.equity() - earned.resolutionExitEquity()));
        Bank standing = bankAt(-HOLD, large);
        check("rescue: a standing bank under its minimum retains the original target shortfall quote",
                !standing.isInResolution() && standing.equity() > 0 && standing.equity() < standing.minimumEquity()
                && cents(standing.recapitalisationNeeded() - (standing.targetEquity() - standing.equity())));
        standing = bankAt(1 + HOLD, large);
        check("rescue: an adequately capitalised standing bank is asked for nothing", !standing.isInsolvent() && standing.recapitalisationNeeded() == 0);
        for (double cashShare : new double[]{1, .5, 0}) {
            Game g = new Game(GameFiles.scratch("credit-rescue"));
            PrintStream quiet = new PrintStream(OutputStream.nullOutputStream());
            try { System.setOut(quiet); g.run(); } finally { System.setOut(out); quiet.close(); }
            Bank bank = failedBank(large, 0, 0);
            java.lang.reflect.Field field = Game.class.getDeclaredField("bank");
            field.setAccessible(true);
            field.set(g, bank);
            double quote = g.bankRecapitalisationNeeded();
            g.setCashForTest(cashShare * quote);
            double treasury = g.getCash(), bankCash = bank.getCash(), pooled = MoneyAudit.pooled(g);
            int failures = bank.getFailures();
            double paid;
            try { System.setOut(quiet = new PrintStream(OutputStream.nullOutputStream())); paid = g.resolveBank(); }
            finally { System.setOut(out); quiet.close(); }
            TreasuryFund.Resolution r = g.getLastResolution();
            String label = cashShare == 1 ? "treasury cash" : cashShare == 0 ? "treasury advance" : "cash plus advance";
            check("native rescue " + label + ": the public quote pays once and the bank actually reopens",
                    paid > 0 && cents(paid - quote) && !bank.isInsolvent() && !g.canResolveBank()
                    && bank.getFailures() == failures && g.resolveBank() == 0);
            check("native rescue " + label + ": the treasury pays every dollar credited to the bank, conserving the pools",
                    cents(g.getCash() - treasury + paid) && cents(bank.getCash() - bankCash - paid)
                    && cents(MoneyAudit.pooled(g) - pooled) && cents(bank.sheetResidual()));
            check("native rescue " + label + ": cash first and the advance cover the recorded hole and exit capital",
                    r != null && cents(r.paid() - paid) && cents(r.fromCash() - Math.min(treasury, paid))
                    && cents(r.advanced() - (paid - Math.min(treasury, paid)))
                    && cents(r.shortfall() + r.exitCapital() - paid) && cents(r.shortfall() - hole)
                    && g.getHouseholdBalance().sharesHeld(Equity.BANK) == 0 && r.shares() > 0);
            Bank recovered = failedBank(large, 0, 0);
            field.set(g, recovered);
            // A real internal interest transfer, after the failure check but before the recovery check.
            double interest = 2 * recovered.recapitalisationNeeded();
            double poolsBeforeInterest = MoneyAudit.pooled(g);
            g.setCashForTest(g.getCash() - interest);
            recovered.takeInterest(interest);
            check("native rescue " + label + ": retained earnings really fund an already-sufficient frozen bank",
                    recovered.isInResolution() && recovered.equity() > recovered.resolutionExitEquity()
                    && recovered.recapitalisationNeeded() == 0 && cents(MoneyAudit.pooled(g) - poolsBeforeInterest));
            double poolsAfterInterest = MoneyAudit.pooled(g), recoveredCash = recovered.getCash();
            double shares = g.getEquity().getShares(Equity.BANK);
            check("native rescue " + label + ": already-sufficient capital recovers without another payment or ownership change",
                    g.resolveBank() == 0 && !recovered.isInsolvent() && recovered.getFailures() == 1
                    && recovered.getCash() == recoveredCash && g.getLastResolution() == r
                    && g.getEquity().getShares(Equity.BANK) == shares && cents(MoneyAudit.pooled(g) - poolsAfterInterest));
        }
    }

    /* =====================================================================
       2-3. A PLAYED CITY, ITS BANK HELD IN ITS BAND
       ===================================================================== */

    /** The ensemble's seed CU2 found the crunch on (SHOCK seed 13, the AUTO2 path before its shock). */
    static final int SEED = 13;
    /** The crunch, months already run: from the city's first years of growth, before its bank's leverage first binds on its own. */
    static final int FROM = 150, TO = 270;
    /** Where the bank is held: halfway from its leverage minimum to its target. */
    static final double HOLD = .5;
    /** ★ The households the placement may still take when the crunch starts: the homes cut to the doubling valve's last few. */
    static final double MARGIN = 12;
    /** The ensemble's AUTO2: the autopilot at this target, every month (Ensemble.TARGET). */
    static final double TARGET = .02;

    /** One crunch month as it ended. */
    record Month(int month, double unplaced, double seekersUnhoused, double doubled, double households, long homes, int written,
                 boolean refusedForCapital, long asked, boolean shortOfCapital, boolean qualified, double raised, boolean rationed,
                 double growth, boolean keepGoing, double ratio, double target, String line) { }

    static final List<Month> months = new ArrayList<>();
    static long askedThisMonth;
    static boolean shortThisMonth;
    /** What the lender's watch read the last order at, its whole cost (Game.lenderReads()' costOf). */
    static double lenderCost = Double.NaN;
    /** ...and the lender's own reading of it (R1g): how many its test passed, the rent a unit it read, at the rate it tested. */
    static long lenderPassed;
    static double lenderNoi = Double.NaN, lenderRate = Double.NaN;
    static double roomAtStart = Double.NaN, roomAfterCut = Double.NaN;
    static double singleDoorRoom = Double.POSITIVE_INFINITY;
    static long cutHomes;

    /** ★ How far over the risk-based requirement the hold puts the leverage requirement: the book may weigh a quarter more by the strike. */
    static final double BINDS_BY = 1.25;
    /** The leverage ratio the last hold left, which is what the month's rule is struck on (the month's end reads the hot money's reset). */
    static double heldRatio = Double.NaN;

    /**
     * The restore setters: the bank's cash and its deposits from abroad moved, its book as it is, so that its leverage
     * requirement is the larger (BINDS_BY over the risk-based one: the cash and the deposits both come in at no weight)
     * and its leverage ratio stands HOLD of its band up. Cash for the exposure, the deposits for the equity.
     * The played city's own bank sits under its risk weights (its book weighs more than LEVERAGE_RATIO_MIN/CAPITAL_RATIO of its exposure), so
     * the cash alone, which moves the ratio but not the requirement that binds, held it in the wrong band (FS9).
     */
    static void holdInBand(Bank bank) {
        holdInBand(bank, 0);
    }

    /** ...with what the bank pays out of its cash before the rule is struck held in it too, so that the rule finds it HOLD of its band up. */
    static void holdInBand(Bank bank, double dueBeforeTheRule) {
        double ratio = Bank.LEVERAGE_RATIO_MIN + HOLD * (bank.leverageTarget() - Bank.LEVERAGE_RATIO_MIN);
        double owedAtHome = bank.totalLiabilities() - bank.borrowings() - Math.max(0, bank.getForeignDeposits());
        double book = bank.exposure() - bank.cashReserves();
        double wanted = BINDS_BY * Bank.CAPITAL_RATIO * bank.getWeightedBook() / Bank.LEVERAGE_RATIO_MIN;
        double exposure = Math.max(wanted, Math.max(book, owedAtHome / (1 - ratio)));
        bank.setCash(exposure - book + dueBeforeTheRule);
        bank.setForeignDeposits(exposure * (1 - ratio) - owedAtHome);
    }

    /**
     * The played month's hold: the bank HOLD of its band up as the month's rule reads it, after the profit tax the month's top
     * charges from its cash first (Bank.chargeTax(), in the audit window, before startOfMonthUpdate() strikes the rule; Bank.taxAt()
     * is that bill, at the model's own rate). Returns the leverage ratio the rule is struck on.
     * WHY (RES3c, 2026-11-25): since call A the overcrowded need homes too, and seed 13's town, before the House's ground was stood
     * (cutToTheValve()), built 285 homes to 717 in the crunch where it had built 268 to 566; its bank's profit tax grew with its book,
     * and at m267 it took 37.76 of the equity at the month's top (Bank.taxAt() at the hold read the same 37.76) where the half band
     * the hold left was 33.49 over the minimum: the rule found the bank under it, lending only to keep borrowers going, in the one
     * month the fixture says it stood in its band. The header's "equity and exposure hardly move between the hold and that strike"
     * was the old town's. The town with the House's ground pays no profit tax in the crunch, so this hold is the old one there.
     */
    static double holdInBand(Game g) {
        Bank bank = g.getBank();
        double due;
        try {
            java.lang.reflect.Method rate = Game.class.getDeclaredMethod("bankProfitTaxRate");
            rate.setAccessible(true);
            due = bank.taxAt((Double) rate.invoke(g));
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
        holdInBand(bank, due);
        return (bank.equity() - due) / (bank.exposure() - due);
    }

    /** ★ The ground stood before each crunch month, in blocks of Low-Rise Apartments: section 4's order, so the landlords never wait on land. */
    static final long GROUND_BLOCKS = CreditCrunchCheck.ORDER;
    /** The crunch months that began with ground for GROUND_BLOCKS blocks, and the plots bought for it. */
    static int groundMonths, groundPlots;

    /**
     * The city buys the cheapest plots (Game.buyLandBlock(), the player's own purchase, MAX_PLOTS at most a month)
     * until the landlords' zone holds GROUND_BLOCKS blocks. WHY (FS9): on HT1's path seed 13's landlords asked for
     * nothing in m197-221, the planner refusing for no land (5,570 square metres needed, 1,600-1,800 free), and the
     * households with no home rose to 9.1: section 3's law read whether the played town happened to have ground.
     */
    static void standGround(Game g) {
        BuildingsTemplate block = LongPlaytest.template(g, "Low-Rise Apartments");
        if (block == null) { check("fixture: ground preparation has the apartment template", false); return; }
        int plots = 0;
        while (!ground(g, block, GROUND_BLOCKS) && plots < MAX_PLOTS) {
            LandParcel offered = g.getLandManager().getMarket().cheapest();
            if (offered == null) {
                if (g.buyLandBlock()) { plots++; continue; } // native refresh, and a purchase if already affordable
                offered = g.getLandManager().getMarket().cheapest();
            }
            if (offered == null) break;
            if (!g.canAffordParcel(offered)) {
                double cost = offered.localPrice(g.getForeignAccounts().getRate());
                out.printf("   ground endowment m%d: parcel %s, native price %.12g, cash before %.12g%n",
                        g.getMonth(), offered.getId(), cost, g.getCash());
                g.setCashForTest(Math.max(g.getCash(), cost));
            }
            if (!g.buyLandBlock()) {
                out.printf("   ground purchase refused m%d: parcel %s, price %.12g, cash %.12g, affordable %s%n",
                        g.getMonth(), offered.getId(), offered.localPrice(g.getForeignAccounts().getRate()), g.getCash(), g.canAffordParcel(offered));
                break;
            }
            plots++;
        }
        groundPlots += plots;
        if (ground(g, block, GROUND_BLOCKS)) groundMonths++;
        else out.printf("   ground still unavailable m%d: purchases %d/%d, need %.12g, free for use %.12g%n",
                g.getMonth(), plots, MAX_PLOTS, block.getLandSqFt() * (double) GROUND_BLOCKS,
                g.getLandManager().freeFor(block.getSector(), Game.groundUse(block)));
    }

    /** The seekers' households (FamilyModel.Seeker) past their own ceiling, two to a door up to half the group: no door. */
    static double seekersUnhoused(FamilyModel fm) {
        double n = 0;
        for (FamilyModel.Seeker s : FamilyModel.Seeker.values()) n += fm.getSeekersUnhoused(s);
        return n;
    }

    /** The households placed nowhere that LongPlaytest's watch flags past (its audit's "households with no home"): one, the rounding. */
    static final double WATCH = 1;

    /** The households the placement could still take against the homes standing. */
    static double room(Game g) {
        FamilyModel.Room r = g.getFamilies().roomLeft(g.getBuildingManager().homesBySize());
        return r == null ? 0 : r.households();
    }

    /** The landlords' homes retired, larger mixes before single doors, while MARGIN households of room remain. */
    static void cutToTheValve(Game g) {
        BuildingManager bm = g.getBuildingManager();
        // The played catalogue can contain only multi-home forms. Stand a paid single door so this fixture can measure
        // the room quantum of the one-house bound, rather than assuming that a door means one household slot. The
        // House where the city knows it; R1g's 1900 city does not, so its own single door (a cottage of HOMES_1900).
        BuildingsTemplate single = null;
        for (BuildingsTemplate t : bm.getTemplatesBySector(g.getSectors().realEstate().key()))
            if (t.getDwellings() == 1 && (!g.foundedUnfitted() || t.knownAt(g.getMonth(), g.getResearch()))
                    && (single == null || "House".equals(t.getName()))) single = t;
        check("fixture: the city knows a single-door home (" + (single == null ? "none" : single.getName()) + ")", single != null);
        if (single == null) return;
        // Its ground, as the player stands it (standGround(): the cheapest plots, Game.buyLandBlock()). WHY (RES3c, 2026-11-25): since
        // call A the overcrowded need homes too (Game.getHouseholdsWantingAHome()), and seed 13's town had built to its ground by m150
        // (280 square feet free): the House was refused for no land, and the one house's room went unmeasured.
        for (int plots = 0; !ground(g, single, 1) && plots < MAX_PLOTS && g.buyLandBlock(); plots++) { }
        g.setCashForTest(Math.max(g.getCash(), g.quoteBuild(single, 1).total));
        double withoutIt = room(g);
        check("fixture: a paid single-door home stands before trimming the capacity buffer",
                g.buildStack(single, 1, true) == Game.BuildResult.SUCCESS);
        roomAtStart = room(g);
        // One house's room: what the door just stood added, and what any single door the cut retires takes away; the
        // cut need not reach a single door to know it (RES3c: tenure left the 1900 city's cut short of one at m150).
        singleDoorRoom = roomAtStart > withoutIt ? roomAtStart - withoutIt : Double.POSITIVE_INFINITY;
        java.util.List<BuildingsTemplate> homes = new java.util.ArrayList<>(bm.getTemplatesBySector(g.getSectors().realEstate().key()));
        homes.sort(java.util.Comparator.comparingInt(BuildingsTemplate::getDwellings).reversed());
        // ...the landlords' own (HO1), and the room a dwelling takes with it the most any has taken so far: the families who own
        // theirs stay, so a retired block's tenants press on fewer homes and take more than two households of room a dwelling.
        // The last step is a single door's own: what the last one took, or the one just stood added, which the assertion measures by.
        double perDwelling = 2;
        for (BuildingsTemplate t : homes) {
            boolean door = t.getDwellings() == 1;
            while (bm.removable(t) > 0 && room(g) - (door && Double.isFinite(singleDoorRoom) ? singleDoorRoom : perDwelling * t.getDwellings()) >= MARGIN) {
                double before = room(g);
                if (bm.retire(t, 1) < 1) break;
                cutHomes += t.getDwellings();
                double removedRoom = before - room(g);
                perDwelling = Math.max(perDwelling, removedRoom / t.getDwellings());
                if (door && removedRoom > 0) singleDoorRoom = removedRoom;
            }
        }
        // A home takes more room the fewer are left, so the last cut may take more than the one before it did (HO1's AP11 town: 11.7 left): what it
        // took too much of stands again, a single door at a time, as the one above was stood.
        for (double before; (before = room(g)) < MARGIN; ) {
            g.setCashForTest(Math.max(g.getCash(), g.quoteBuild(single, 1).total));
            if (g.buildStack(single, 1, true) != Game.BuildResult.SUCCESS || !(room(g) > before)) break;
            cutHomes--;
            singleDoorRoom = room(g) - before;
        }
        roomAfterCut = room(g);
    }

    /** ★ The most months' take-home the tenants are given for the landlords to be asked for homes the lender passes: HousingMarket funds a year's housing out of savings. */
    static final int TENANT_MONTHS = 2 * HousingMarket.SAVINGS_MONTHS;
    /** The months' take-home given so far; whether a qualified order has met the bank's want of capital, in the month and yet. */
    static int tenantMonths;
    static boolean qualifiedThisMonth, qualifiedYet;

    /**
     * The order caused: until the landlords have asked for homes the lender's own test passes and the bank has no capital to lend on, every household is
     * given a month's take-home before each crunch month, TENANT_MONTHS times at most. A home's would-be tenants bid what their income leaves and a year's
     * part of what they have saved (HousingMarket.SAVINGS_MONTHS), so the rent a block would let for, which the planner and the lender read, rises with it.
     * WHY (HO1, REV-HO1's second look, 4): the fixture found its landlords asking in the town main's seed 13 happened to be. Of two builds of HO1 that
     * differ by what becomes of 1e-9 of a home, one's town at m150 had room for 312.4 households and asked in 23 crunch months with the bank short, the
     * other's for 466.7, and after the homes cut its rent paid no block: one month asked, none short. The bank's capital was not what held that town.
     */
    static void fundTheTenants(Game g) {
        if (qualifiedYet || g.getMonth() <= FROM || tenantMonths >= TENANT_MONTHS) return;
        tenantMonths++;
        giveTakeHome(g);
    }

    /** Every household given a month's take-home: how fundTheTenants() and section 4's order (MED2) fund the tenants. */
    static void giveTakeHome(Game g) {
        for (Household c : g.getHouseholdBalance().cells())
            if (c.households() > 0 && c.disposable() > 0) g.getHouseholdBalance().receiveCash(c.key(), c.households() * c.disposable());
    }

    static void thePlayedCrunch() throws Exception {
        PrintStream quiet = new PrintStream(new OutputStream() { @Override public void write(int b) { } });
        System.setProperty("playtest.seed", Integer.toString(SEED));
        GameFiles files = GameFiles.scratch("creditcrunch");
        crunchFiles = files;
        final Game g;
        PrintStream was = LongPlaytest.out;
        LongPlaytest.out = quiet;
        System.setOut(quiet);
        try {
            g = new Game(files, LongPlaytest.played(null));
            g.run();
            g.watchOrders(new BusinessInvestment.OrderWatch() {
                @Override public void mortgaged(long asked, java.util.function.LongToDoubleFunction costOf, double cash,
                                                double noiPerUnit, double annualRate, Mortgage.Decision found) {
                    askedThisMonth += Math.max(0, asked);
                    BusinessDebtManager desk = g.getEconomyManager().getBusinessDebtManager();
                    double cost = costOf.applyAsDouble(Math.max(1, asked));
                    lenderCost = cost;
                    lenderPassed = found == null ? 0 : found.quantity();
                    lenderNoi = noiPerUnit;
                    lenderRate = annualRate;
                    if (desk.mortgageShortOfCapital(RE, cost - Math.max(cash, Mortgage.ownFundsFor(cost)))) shortThisMonth = true;
                    if (lenderPassed > 0) {
                        double passed = costOf.applyAsDouble(lenderPassed);
                        if (desk.mortgageShortOfCapital(RE, passed - Math.max(cash, Mortgage.ownFundsFor(passed)))) qualifiedThisMonth = true;
                    }
                }
            });
            foundAndPlay(g, () -> {
                int m = g.getMonth();
                BusinessDebtManager desk = g.getEconomyManager().getBusinessDebtManager();
                FamilyModel fm = g.getFamilies();
                Bank bank = g.getBank();
                if (m > FROM) {
                    months.add(new Month(m, fm.getStillUnplaced(), seekersUnhoused(fm), fm.getDoubledUpHouseholds(), fm.totalHouseholds(),
                            g.getBuildingManager().getTotalHomes(), desk.getMortgagesWrittenThisMonth(),
                            desk.wasMortgageRefusedForCapital(RE), askedThisMonth, shortThisMonth,
                            qualifiedThisMonth, g.getEconomyManager().getEquityRaised(RE), desk.isInsuredRationed(),
                            desk.getCapitalGrowth(), desk.isKeepGoingOnly(), heldRatio, bank.leverageTarget(),
                            g.getLastInvestment(RE)));
                }
                askedThisMonth = 0;
                shortThisMonth = false;
                if (qualifiedThisMonth) qualifiedYet = true;
                qualifiedThisMonth = false;
            }, () -> {
                if (g.getMonth() == FROM) cutToTheValve(g);
                if (g.getMonth() >= FROM) {
                    standGround(g);
                    fundTheTenants(g);
                    heldRatio = holdInBand(g);
                }
            });
        } finally {
            LongPlaytest.out = was;
            System.setOut(out);
        }

        out.printf("%nthe ensemble's seed %d, its bank held %.0f%% of the way up its leverage band, months %d-%d%n",
                SEED, HOLD * 100, FROM + 1, TO);
        out.printf(Locale.ROOT, "   at m%d the placement had room for %.1f households; %,d homes retired left %.1f (a one-door trim removed %.9g households of room)%n",
                FROM, roomAtStart, cutHomes, roomAfterCut, singleDoorRoom);
        for (Month r : months) {
            if (r.month % 6 == 0 || r.unplaced > 1 || r.written > 0 || r.raised > 0)
                out.printf(Locale.ROOT, "   m%d: %,.0f households, %,d homes, %,.0f doubled up, %.1f with no home;"
                                + " asked %d%s, raised %.0f, %d mortgage(s); leverage %.4f of %.4f%n",
                        r.month, r.households, r.homes, r.doubled, r.unplaced, r.asked,
                        r.shortOfCapital ? " (bank short)" : "", r.raised, r.written, r.ratio, r.target);
        }

        out.println("\n--- 2. the fixture: leverage binding, the bank in its band, the landlords asking, households waiting ---");
        int rationed = 0, inBand = 0, asking = 0, shortMonths = 0, qualified = 0;
        for (Month r : months) {
            if (r.rationed) rationed++;
            if (!r.keepGoing && r.growth > 0 && !Double.isInfinite(r.growth)) inBand++;
            else out.printf(Locale.ROOT, "   out-of-band fixture at m%d: growth %.12g, keepGoing %s, leverage %.12g of %.12g%n",
                    r.month, r.growth, r.keepGoing, r.ratio, r.target);
            if (r.asked > 0) asking++;
            if (r.shortOfCapital) shortMonths++;
            if (r.qualified) qualified++;
        }
        out.printf("   %d crunch months: %d rationed on the leverage ratio, %d in the band, %d with the landlords asking,"
                + " %d of them with the bank short of capital for the order (in %d for what the lender passed of it); the tenants given %d month(s)' take-home%n",
                months.size(), rationed, inBand, asking, shortMonths, qualified, tenantMonths);
        check("fixture: the city played every month of the crunch", months.size() == TO - FROM);
        check("fixture: every month the bank's leverage ratio bound, so the rule rationed the insured mortgages",
                rationed == months.size());
        check("fixture: every month the bank stood in its band, the rule neither free nor keeping borrowers going",
                inBand == months.size());
        check("fixture: the landlords asked for homes the bank had no capital to lend on",
                shortMonths > 0 && asking > 0);
        check("...a qualified order: what the lender's own test passed of it, the bank had no capital to lend on", qualified > 0);
        out.printf("   %d of %d crunch months began with ground for %d blocks; %d plots bought for it%n",
                groundMonths, TO - FROM, GROUND_BLOCKS, groundPlots);
        check("fixture: every month of the crunch began with ground for GROUND_BLOCKS blocks of Low-Rise Apartments",
                groundMonths == TO - FROM);
        check("fixture: the homes cut left the placement room for MARGIN households and less than one house more",
                cutHomes > 0 && Double.isFinite(singleDoorRoom) && roomAfterCut >= MARGIN
                        && roomAfterCut - MARGIN < singleDoorRoom && roomAfterCut < roomAtStart);

        /*
         * ----- the households with no home: bounded by the crunch's first month, and cleared by the owners' homes (R1g, 2026-11-25) -----
         * Restated from "no month leaves more than one" (LongPlaytest's watch, unmoved since HT1). On the 1900 city R1g plays, the cut
         * leaves MARGIN households of room as Room.households() counts the arrivals' mix, but the month after it 15.1 households have no
         * door, the doubling valve at its ceiling (178 of 355 doubled up, FamilyModel's half the households plus one, no seeker among them);
         * the bank, short of capital, writes no mortgage for thirty-eight months, and they stay until the owners' first block, mortgaged at
         * m189, stands (m190), then none again to TO (the material form's run, R1g's last). That is the real law: a credit crunch that stops
         * the building leaves newcomers without a home until building resumes, and adds none past what it began with. Calgary, 1905-1913
         * (The City of Calgary's First Boom and Bust, Alberta's Real Estate Heritage, Heritage Community Foundation, after J. Peach 1993): the
         * 1905-1909 housing shortage left some newcomers living in tents, and in the 1913 bust the collapse "caused building permits to
         * drop to 8.5 million dollars in 1913" from over 20 million in 1912; "This in turn created high unemployment." Today's city (-Dplaytest.founded=today) holds 0.00.
         */
        out.println("\n--- 3. the owners put in what the till lacked, homes are built, and the households left with no home clear ---");
        double raised = 0, worst = 0;
        int worstMonth = -1, firstBuilt = -1, lastUnhoused = -1, unhousedNotShort = 0;
        Month opened = months.isEmpty() ? null : months.get(0);
        long homesFrom = opened == null ? 0 : opened.homes, homesTo = homesFrom;
        for (Month r : months) {
            raised += r.raised;
            homesTo = Math.max(homesTo, r.homes);
            if (firstBuilt < 0 && r.homes > homesFrom) firstBuilt = r.month;
            if (r.unplaced > worst) { worst = r.unplaced; worstMonth = r.month; }
            if (r.unplaced > WATCH) {
                lastUnhoused = r.month;
                if (!(r.shortOfCapital && r.asked > 0)) unhousedNotShort++;
            }
        }
        out.printf(Locale.ROOT, "   the owners put in %.0f; homes %,d to %,d, the first built standing at m%d; the most households with no home"
                        + " %.2f (m%d), %.2f in the crunch's first month (m%d, %.2f of them seekers), the last month over the watch m%d%n",
                raised, homesFrom, homesTo, firstBuilt, worst, worstMonth, opened == null ? Double.NaN : opened.unplaced,
                opened == null ? -1 : opened.month, opened == null ? Double.NaN : opened.seekersUnhoused, lastUnhoused);
        check("the landlords' owners were asked, and put money in, while the bank was short", raised > 0);
        check("...and homes were built in the crunch", homesTo > homesFrom);
        check("no month of the crunch leaves more households with no home than its first month, before any home could be built (R1g)",
                opened != null && worst <= opened.unplaced);
        check("...every month leaving more than WATCH with no home is one the landlords asked for homes the bank was short of capital for",
                unhousedNotShort == 0);
        check("...and they clear: once the owners' first homes stand, no month leaves more than WATCH with no home (LongPlaytest's watch)",
                firstBuilt > 0 && lastUnhoused < firstBuilt);

        // The played crunch's own capital trims (HN1), as it happened to ask: printed, and asserted on the order caused below.
        int capitalTrims = 0, leftMarked = 0;
        for (Month r : months) {
            if (r.line == null || !r.line.contains("(trimmed from ") || !r.line.contains("the bank is short of capital")) continue;
            if (r.refusedForCapital) leftMarked++;
            if (++capitalTrims <= 3) out.printf(Locale.ROOT, "   m%d: raised %.0f; %s%n", r.month, r.raised, r.line);
        }
        out.printf("   the played crunch: %d order(s) the door trimmed for the bank's capital, %d left marked as held for it%n",
                capitalTrims, leftMarked);
        check("...and no played month the door trimmed is left marked as held for the bank's capital (REV-HN1-1)", leftMarked == 0);

        theShortIssue(g);
    }

    /* =====================================================================
       4. AN ORDER THE OWNERS' ISSUE FALLS SHORT OF - caused at TO
       ===================================================================== */

    /** ★ The order caused (REV-FB15): main's seed 13 asked for up to six blocks while its bank was short (m190-194). */
    static final long ORDER = 6;
    /** ★ The till the order meets, in the door's price of one block: one block outright, whatever the issue brings. */
    static final double TILL = 1.5;
    /** The plots the fixture may buy for the order's ground. */
    static final int MAX_PLOTS = 60;
    /**
     * ★ The insured mortgage rate the order is read at (R1g): a calm market's, so the lender's test passes more of the
     * order than the till buys outright and what trims it is the bank's capital. The played crunch's own rate at TO moves
     * with the city: on R1g's seed 13 the autopilot's inflation rule (the currency floating) ran the policy rate to 0.26 on
     * 18% inflation at m270, a real rate for that (US 1981: fed funds about 19% on about 11%), and the lender passed one
     * block, the till's. It caps the played city's own rate, and a calmer city's own is the calm market's (ASH4, 2026-11-28):
     * on ASH4's seed 13 m270 is calm (policy 0.0148, its insured 0.0238, inflation expected 0.0080), where 0.08 tested at
     * 0.0720 real on a block's rent of 0.261 a month, two blocks' cover 0.600 of the 1.20 asked, and the lender passed the
     * till's one; at the city's own 0.0238 two blocks' cover is 1.36 (main 0.9.221's city: 0.1994, held at 0.08, 3 passed).
     */
    static final double ORDER_RATE = .08;
    /** The step the insured rate is lowered by from ORDER_RATE until the lender passes more than the till buys outright (ASH3). */
    static final double RATE_STEP = .01;
    /** The lowest insured rate section 4 holds the order at (ASH3): 2%, about the lowest US insured mortgage rate of 2020-21. */
    static final double RATE_FLOOR = .02;
    /** The most bank offers the owners make before the landlords ask (ASH3), each with their whole offering budget: each leaves about three quarters of it, so 24 bring a budget down by a thousand times. */
    static final int BANK_OFFERS = 24;

    /** How many of ORDER the lender's own test passes at RATE_FLOOR on a till of TILL blocks, the insured rate put back after (MED2). */
    static long passesAtTheFloor(Game g, BuildingsTemplate block) throws Exception {
        BusinessDebtManager desk = g.getEconomyManager().getBusinessDebtManager();
        double rate = desk.getInsuredMortgageRate();
        desk.setInsuredMortgageRate(RATE_FLOOR);
        try {
            return lenderPasses(g, block, TILL * door(g, block, 1));
        } finally {
            desk.setInsuredMortgageRate(rate);
        }
    }

    /** The played crunch's scratch files, where section 4 saves the city its twin is loaded from (MED2). */
    static GameFiles crunchFiles;
    /** The scratch slot of the twin's save. */
    static final int TWIN_SLOT = 1;

    /**
     * What passesAtTheFloor() reads on a twin of the city (MED2): saved, loaded, its vacant doors retired, its yard emptied and
     * its land refreshed as section 4 does before the order, so the city itself is left as it was.
     */
    static long passesOnATwin(Game g, BuildingsTemplate block) throws Exception {
        PrintStream shown = System.out;
        PrintStream quiet = new PrintStream(new OutputStream() { @Override public void write(int b) { } });
        System.setOut(quiet);
        try {
            g.saveGame(TWIN_SLOT, "CreditCrunchCheck's twin");
            Game twin = new Game(crunchFiles);
            twin.loadGameSave(TWIN_SLOT);
            retireVacant(twin);
            twin.getBuildingManager().setConstructionMaterials(0);
            java.lang.reflect.Method refreshLand = Game.class.getDeclaredMethod("refreshLand");
            refreshLand.setAccessible(true);
            refreshLand.invoke(twin);
            return passesAtTheFloor(twin, LongPlaytest.template(twin, block.getName()));
        } finally {
            System.setOut(shown);
        }
    }

    /** Every home the landlords may retire, retired, its ground released: the doors it removed (section 4's replacement demand). */
    static long retireVacant(Game g) {
        long doors = 0;
        for(BuildingsTemplate t:g.getBuildingManager().getTemplatesBySector(RE)){
            if(t.getHousingRecipe()==null)continue;
            var stack=g.getBuildingManager().getStack(t);if(stack==null)continue;
            long n=stack.getQuantity();
            while(n>0&&!g.getBuildingManager().getHousingInventory().mayRemove(stack,n))n--;
            long removed=g.getBuildingManager().retire(t,n);
            doors+=removed*t.getDwellings();
            g.getLandManager().release(removed*t.getLandSqFt(),t.getSector(),Game.groundUse(t));
        }
        return doors;
    }

    /** The till and the dollars abroad of the landlords, what the order's own funds are read from (section 4). */
    static double held(EconomyManager em) { return em.getSectorCash(RE) + em.getForeignAssets(RE); }

    /** How many of ORDER the lender's own test passes now, read and not asked: Game.lenderReads(), as consider() reads it, at this cash. */
    static long lenderPasses(Game g, BuildingsTemplate block, double cash) throws Exception {
        java.lang.reflect.Method reads = Game.class.getDeclaredMethod("lenderReads", BuildingsTemplate.class, long.class,
                double.class, java.util.function.LongToDoubleFunction.class);
        reads.setAccessible(true);
        var landlord = g.getSectors().realEstate();
        HousingMarket.Forecast forecast = landlord.forecast();
        java.util.function.LongToDoubleFunction rentOf = n -> landlord.rentForOrder(block, n, g.getBusinessInvestment(), forecast) / n;
        Object reading = reads.invoke(g, block, ORDER, cash, rentOf);
        java.lang.reflect.Method decision = reading.getClass().getDeclaredMethod("decision");
        decision.setAccessible(true);
        return ((Mortgage.Decision) decision.invoke(reading)).quantity();
    }

    /**
     * Since FB15 the played crunch asks for one block at a time while the bank
     * is short, and an order of one has no half to trim to: the door's trim
     * for the capital where the owners' issue fell short (MC1, HN1) would be
     * watched over no order at all. So the order is caused, at the crunch's
     * end: ORDER blocks, put to Game.consider() (by reflection, as
     * OrderDoorCheck does) on ground bought for them and a till of TILL
     * blocks, the owners asked for what it lacks on the order. The bank is
     * held in its band again just before, and the desks' capital rule
     * struck on it by the calls Game.startOfMonthUpdate() strikes it with,
     * since the month's end has left the bank where its hot money's reset
     * puts it, not where the rule was struck (FS9), and the insured rate held
     * at ORDER_RATE (the played city's own when lower, ASH4), so the lender passes more than the till buys (R1g). The yard is emptied, so
     * the builders buy the order's materials at the market's quote and the
     * door's price is not the planner's.
     */
    static void theShortIssue(Game g) throws Exception {
        out.println("\n--- 4. an order the owners' issue falls short of, the bank short: the door trims it for the capital ---");
        EconomyManager em = g.getEconomyManager();
        BusinessDebtManager desk = em.getBusinessDebtManager();
        BuildingsTemplate block = LongPlaytest.template(g, "Low-Rise Apartments");
        // Cause actual replacement demand for this hand order. Standing homes
        // and funded sites otherwise reserve its prospective tenants first;
        // a vacancy cannot supply the lender with fictitious occupied proceeds.
        /*
         * ...AND TENANTS WHO BID ITS CARRY (MED2, 2026-12-03). The doors retired below give the order its tenants; what they bid
         * is theirs. On main's seed 13 at TO a block's rent read 0.861 a month over its carry. On MED2's path (the causes of 1900
         * kill more of the 1900 town: 587 households at TO where main's held 1,273) the landlords' forecast wanted 5 blocks
         * after the retirement, but its tenants bid 0.708 a door for one block and 0.493 over six, on a carry of 0.660: the
         * second block lost money at any rate, and the lender passed the till's one at the floor (-0.167 a month). What the
         * played crunch gives its tenants (fundTheTenants(), REV-HO1's second look) is given here: a month's take-home to every
         * household and the month played (a household's bid is struck at the month's clearing), until the lender's own test
         * at RATE_FLOOR passes more than the till buys outright, TENANT_MONTHS times at most. Read on a twin of the city, loaded
         * from its save, with the vacant doors retired and the yard emptied as below: a month played after the retirement
         * writes the doors off the landlords' books and puts them past their default point, which no order of this section
         * may be (one funded month after it did on MED2's path: the next slice no longer short of capital).
         */
        int funded = 0;
        long twinPasses = passesOnATwin(g, block);
        while (funded < TENANT_MONTHS && twinPasses <= 1) {
            giveTakeHome(g);
            holdInBand(g);
            PrintStream was = LongPlaytest.out, shown = System.out;
            PrintStream quiet = new PrintStream(new OutputStream() { @Override public void write(int b) { } });
            LongPlaytest.out = quiet;
            System.setOut(quiet);
            try { LongPlaytest.runPlayer(g, 1); } finally { System.setOut(shown); LongPlaytest.out = was; }
            funded++;
            twinPasses = passesOnATwin(g, block);
        }
        out.printf(Locale.ROOT, "   the order's tenants: %d month(s) of take-home given, to m%d; on the city's twin at %.4f the lender passes %d of the %d"
                + " on a till of %.1f blocks%n", funded, g.getMonth(), RATE_FLOOR, twinPasses, ORDER, TILL);
        long replacementDoors = retireVacant(g);
        check("fixture: the hand order has actual replacement demand from removed homes",replacementDoors>=ORDER*block.getDwellings());
        int plots = 0;
        while (!ground(g, block, ORDER) && plots < MAX_PLOTS && g.buyLandBlock()) plots++;
        // The yard empty: the order's materials come in at their landed price, over the planner's (the yard short of its materials).
        g.getBuildingManager().setConstructionMaterials(0);
        // The planner reads the land as the month's plan does, refreshed before it asks (Game.runPrivateInvestment()): after the plots.
        java.lang.reflect.Method refreshLand = Game.class.getDeclaredMethod("refreshLand");
        refreshLand.setAccessible(true);
        refreshLand.invoke(g);
        // Cause the issue quote from this fixture's changed homes, land, yard and till,
        // through the real market's participants and settlement, once, without another month.
        // Do not put the till or any holding back after its trades.
        em.setSectorCash(RE, TILL * door(g, block, 1));
        int marketMonth = g.getMonth();
        java.lang.reflect.Method market = Game.class.getDeclaredMethod("tradeShares");
        market.setAccessible(true);
        market.invoke(g);
        ownersBuyBankCapital(g);
        /*
         * ...AS OFTEN AS IT TAKES (ASH3, 2026-11-29). The owners' issue is to fall short of the next slice, so what they have left to
         * offer after the bank's must be under what the till lacks for two blocks. One bank offer takes their whole budget and leaves
         * them about three quarters of it: 45.5 after 60.9 on the gate box's path (the next slice lacking 146), and 386.8 after 510.7
         * on a laptop's run of the same commit (lacking 151), where the owners' issue would have bought the second block outright. The
         * played crunch at m270 is not the same city from machine to machine (the box's and the laptop's part from m156). So the owners
         * buy the bank's shares again, each time with their whole budget, until what is left is under half the gap, at most BANK_OFFERS
         * times (the first offer's laws asserted above; the later ones are the same door): the slice then still asks the bank for a
         * mortgage it is short of capital for.
         */
        int offers = 1;
        java.lang.reflect.Method capitalise = Game.class.getDeclaredMethod("capitaliseBank", double.class);
        capitalise.setAccessible(true);
        while (offers < BANK_OFFERS && g.getHouseholdBalance().offeringMeans() >= (door(g, block, 2) - held(em)) / 2) {
            capitalise.invoke(g, g.getHouseholdBalance().offeringMeans());
            offers++;
        }
        out.printf(Locale.ROOT, "   the owners made %d bank offer(s); left to offer %.1f, the next slice lacking %.1f%n",
                offers, g.getHouseholdBalance().offeringMeans(), door(g, block, 2) - held(em));
        check("fixture: the native market preparation keeps the hand order at the same played month", g.getMonth() == marketMonth);
        Bank bank = g.getBank();
        // The real market can change the desk's mark and the bank's capital: cause and
        // strike the original band on that actual resulting book, not on a stale snapshot.
        holdInBand(bank);
        strikeTheRule(g);
        double playedRate = desk.getInsuredMortgageRate(), playedPolicy = g.getDebtManager().getPolicyRate();
        desk.setInsuredMortgageRate(Math.min(ORDER_RATE, playedRate));
        /*
         * ...OR CALMER (ASH3, 2026-11-29). The lender is to pass more of the order than the till buys outright, and what it passes is
         * the rent over the payment at the real rate (Mortgage.decide(): the rent tested at the insured rate less expected inflation).
         * At ORDER_RATE the lender passed 3 on main's gate (a block's rent 0.558, tested at 0.0473) and on a laptop's run of ASH3's
         * commit (0.415 at 0.0539), and 1, the till's, on the gate box's (0.268 at 0.0586: the founding years ran another way, the
         * crunch at 4% inflation where main's ran at 14%). A lender sees half the rent and lends on fewer blocks. So from the rate
         * ASH4 holds it at (ORDER_RATE, or the played city's own when that is lower: ORDER_RATE's note) the rate is held
         * at the first of its steps down by RATE_STEP, to RATE_FLOOR, at which the lender's own reading (Game.lenderReads(),
         * as consider() reads it, at the till before the owners' issue) passes more than one block: a calm market's still.
         */
        while (lenderPasses(g, block, held(em)) <= 1 && desk.getInsuredMortgageRate() - RATE_STEP >= RATE_FLOOR - 1e-12) {
            desk.setInsuredMortgageRate(desk.getInsuredMortgageRate() - RATE_STEP);
        }
        double growth = desk.getCapitalGrowth();
        boolean bandsRule = bank.leverageBinds() && bank.leverageRatio() > Bank.LEVERAGE_RATIO_MIN
                && bank.leverageRatio() < bank.leverageTarget() && desk.isInsuredRationed()
                && growth > 0 && !Double.isInfinite(growth) && !desk.isKeepGoingOnly();
        out.printf(Locale.ROOT, "   the bank held at leverage %.4f of %.4f (minimum %.4f); the rule struck: insured %s, growth %.4f, %s%n",
                bank.leverageRatio(), bank.leverageTarget(), Bank.LEVERAGE_RATIO_MIN,
                desk.isInsuredRationed() ? "rationed" : "free", growth, desk.isKeepGoingOnly() ? "keeping borrowers going" : "lending in its band");
        double whole = door(g, block, ORDER), held = em.getSectorCash(RE) + em.getForeignAssets(RE);
        double asked = desk.ownersAskOnMortgage(RE, whole, held), raisedBefore = em.getEquityRaised(RE);
        double plan = g.getBusinessInvestment().getCostOf(block, ORDER);
        int company = Equity.indexOf(RE);
        boolean groundForAll = ground(g, block, ORDER), quote = company >= 0 && g.getExchange().quoteSupportsIssue(company);
        double offeredBefore = company >= 0 ? g.getEquity().getOfferedThisMonth(company) : 0;
        out.printf(Locale.ROOT, "   issue quote m%d: price %.17g, fair %.17g, native threshold %.17g, supported %s%n",
                g.getMonth(), g.getExchange().price(company), g.getExchange().fair(company),
                g.getExchange().fair(company) * (1 - Exchange.BUYBACK_TOLERANCE), quote);
        check("fixture: the prepared native quote supports the actual positive issue asked on this six-block order", quote && asked > 0);
        // A shortage on six is insufficient: the first mortgage-bearing slice after
        // a positive issue must still fail for capital. Read both native allowances.
        double firstMore = door(g, block, 2);
        double homeMeans = g.getHouseholdBalance().offeringMeans();
        double raisedHomeBefore = g.getEquity().getRaisedHomeThisMonth(company);
        double raisedAbroadBefore = g.getEquity().getRaisedAbroadThisMonth(company);
        java.lang.reflect.Method insuredRoom = BusinessDebtManager.class.getDeclaredMethod("insuredProjectRoom");
        insuredRoom.setAccessible(true);
        double sectorRoom = desk.capitalRoom(RE), sharedRoom = (double) insuredRoom.invoke(desk);
        double effectiveRoom = Math.min(sectorRoom, sharedRoom);
        double raiseBoundary = firstMore - held - shortfallFor(effectiveRoom);
        double homeOnlyGap = Math.max(0, firstMore - held - homeMeans);
        boolean stillShortAfterHome = desk.mortgageShortOfCapital(RE, homeOnlyGap);
        out.printf(Locale.ROOT, "   smallest mortgage slice: cost2=%.17g held=%.17g homeMeans=%.17g sectorPrincipal=%.17g sectorRoom=%.17g insuredRoom=%.17g capitalRaiseBoundary=%.17g homeOnlyGap=%.17g principal=%.17g capitalShort=%s%n",
                firstMore, held, homeMeans, desk.getLoanPrincipal(RE), sectorRoom, sharedRoom, raiseBoundary,
                homeOnlyGap, Mortgage.loanFor(homeOnlyGap) * (1 + Mortgage.premiumRate()), stillShortAfterHome);
        check("fixture: after the native household issue means the next slice still lacks mortgage capital",
                held >= door(g, block, 1) && firstMore > held && homeMeans > 0 && stillShortAfterHome);
        askedThisMonth = 0;
        shortThisMonth = false;
        lenderCost = Double.NaN;
        lenderPassed = 0;
        lenderNoi = Double.NaN;
        lenderRate = Double.NaN;
        java.lang.reflect.Method investor = Game.class.getDeclaredMethod("sectorInvestor", String.class);
        investor.setAccessible(true);
        java.lang.reflect.Method consider = Game.class.getDeclaredMethod("consider", BusinessInvestment.Decision.class, Investor.class);
        consider.setAccessible(true);
        consider.invoke(g, new BusinessInvestment.Decision(RE, block, ORDER, "CreditCrunchCheck's order of " + ORDER, true),
                investor.invoke(g, RE));
        double raised = em.getEquityRaised(RE) - raisedBefore;
        double offered = company >= 0 ? g.getEquity().getOfferedThisMonth(company) - offeredBefore : 0;
        double homeRaised = g.getEquity().getRaisedHomeThisMonth(company) - raisedHomeBefore;
        double abroadRaised = g.getEquity().getRaisedAbroadThisMonth(company) - raisedAbroadBefore;
        out.printf(Locale.ROOT, "   actual smallest-slice funding: homeRaised=%.17g abroadRaised=%.17g heldPlusRaised=%.17g cost2=%.17g gap2=%.17g principal2=%.17g PREsectorRoom=%.17g PREinsuredRoom=%.17g PREraiseBoundary=%.17g%n",
                homeRaised, abroadRaised, held + raised, firstMore, Math.max(0, firstMore - held - raised),
                Mortgage.loanFor(Math.max(0, firstMore - held - raised)) * (1 + Mortgage.premiumRate()), sectorRoom, sharedRoom, raiseBoundary);
        check("fixture: the native partial issue stays within the measured household budget",
                abroadRaised == 0 && homeRaised > 0 && homeRaised <= homeMeans + 1e-9 * homeMeans);
        String line = g.getLastInvestment(RE);
        out.printf(Locale.ROOT, "   m%d: %d %s at %.1f at the door, %.1f planned, the till %.1f (%d plots bought); the lender read %.1f;"
                        + " the owners were offered %.1f of the %.1f it lacked and put in %.1f; the door asked for %d%s%n     \"%s\"%n",
                g.getMonth(), ORDER, block.getName(), whole, plan, held, plots, lenderCost, offered, asked, raised,
                askedThisMonth, shortThisMonth ? ", the bank short of capital for its mortgage" : "", line);
        check("fixture: the bank held in its band and the rule struck on it: leverage binding, the insured mortgages rationed,"
                + " growth finite and above nothing, not keeping borrowers going", bandsRule);
        check("fixture: ground for the order, a quote that supports an issue, and the bank short of capital for the order's mortgage",
                groundForAll && quote && askedThisMonth == ORDER && shortThisMonth);
        out.printf(Locale.ROOT, "   the lender's test passed %d of the %d, a block's rent read %.3f a month at %.4f a year tested (insured held at %.4f,"
                        + " the played city's %.4f on a policy rate of %.4f; inflation %.4f, expected %.4f)%n",
                lenderPassed, ORDER, lenderNoi, lenderRate, desk.getInsuredMortgageRate(), playedRate, playedPolicy,
                g.getPriceIndex().inflation(), g.getBusinessInvestment().getExpectedInflation());
        check("fixture: the lender's test passes more than the till buys outright, so the door asks the bank for a mortgage", lenderPassed > 1);
        out.printf(Locale.ROOT, "   the door %s the planner by %.1f%%%n", whole > plan ? "over" : "under", 100 * Math.abs(whole - plan) / plan);
        check("fixture: the door's price of the order is not the planner's (the yard emptied: its materials at the market's quote)",
                Math.abs(whole - plan) > 1e-6 * plan);
        // FB15 (HN1-A, REV-FB15-2): what consider() itself did, so the line fails if the order is priced at the plan again.
        check("the lender read the order at the door's own price, and the owners were offered what the till lacked at it (HN1-A)",
                Math.abs(lenderCost - whole) <= 1e-9 * whole && offered >= asked - 1e-6 && asked > whole - held - 1e-6);
        check("fixture: ...and their issue fell short of it", raised > 0 && raised < offered - 1e-6);
        check("the door trimmed the order for the bank's capital, what equity did not cover, and built what the till buys",
                line != null && line.startsWith("Built ") && line.contains("(trimmed from " + ORDER + " - the bank is short of capital"));
        check("...and is not left marked as held for the bank's capital (REV-HN1-1)", !desk.wasMortgageRefusedForCapital(RE));
    }

    /** Owners commit one native offering budget to bank shares before the landlords ask; cash, shares and basis all settle. */
    static void ownersBuyBankCapital(Game g) throws Exception {
        double priorMeans = g.getHouseholdBalance().offeringMeans();
        double priorPooled = MoneyAudit.pooled(g);
        double priorSavings = g.getHouseholdBalance().totalSavings();
        double priorHome = g.getEquity().getRaisedHomeThisMonth(Equity.BANK);
        double priorAbroad = g.getEquity().getRaisedAbroadThisMonth(Equity.BANK);
        double priorShares = g.getEquity().getShares(Equity.BANK);
        double priorHeld = g.getHouseholdBalance().sharesHeld(Equity.BANK);
        double priorBasis = g.getHouseholdBalance().cells().stream().mapToDouble(c -> c.basis[Equity.BANK] * c.households).sum();
        // The price the month's own offer reads (Game.capitaliseBank()): the bank's traded price once its shares have traded, else its book's.
        boolean traded = g.getExchange().hasTraded(Equity.BANK);
        double offerPrice = traded ? g.getExchange().price(Equity.BANK) : bookOfferPrice(g);
        // The bank's cash with its sign (HO1): one that owes its central bank holds no reserves, and the owners' money pays that off first.
        double priorBankCash = g.getBank().getCash();
        java.lang.reflect.Method capitalise = Game.class.getDeclaredMethod("capitaliseBank", double.class);
        capitalise.setAccessible(true);
        double bankRaised = (double) capitalise.invoke(g, priorMeans);
        double homePaid = g.getEquity().getRaisedHomeThisMonth(Equity.BANK) - priorHome;
        double abroadPaid = g.getEquity().getRaisedAbroadThisMonth(Equity.BANK) - priorAbroad;
        double issued = g.getEquity().getShares(Equity.BANK) - priorShares;
        out.printf(Locale.ROOT, "   the bank's shares %s; %.6g held at home; the offer's price %.9g, %.9g paid a new share%n",
                traded ? "traded" : "never traded", priorHeld, offerPrice, issued > 0 ? homePaid / issued : Double.NaN);
        /*
         * ASH4 (2026-11-28) restated: was check("fixture: the prior bank offer issues new shares in a listed bank at its native
         * traded price", priorShares > 0 && g.getExchange().hasTraded(Equity.BANK)). A trade is no law of this city: under ASH4's
         * cushion (three months of take-home or of outgoings, the larger) seed 13's owners hold 27.20 to offer at m270 against
         * main 0.9.221's 509.92, no household holds a bank share (main: 22,212) and its book has never traded (main: traded);
         * a listing held abroad that no saver at home trades is priced off its book. What the fixture needs is the
         * month's own offer: at the traded price once traded and the book's before, so the line fails if capitaliseBank() prices
         * an untraded bank at the exchange's quote, or a traded one at its book.
         */
        check("fixture: the prior bank offer issues new shares in a listed bank at the month's own offer price (traded, else its book's)",
                priorShares > 0 && offerPrice > 0 && issued > 0 && Math.abs(homePaid / issued - offerPrice) <= 1e-9 * offerPrice);
        double bought = g.getHouseholdBalance().sharesHeld(Equity.BANK) - priorHeld;
        double basisAdded = g.getHouseholdBalance().cells().stream().mapToDouble(c -> c.basis[Equity.BANK] * c.households).sum() - priorBasis;
        double remainingMeans = g.getHouseholdBalance().offeringMeans();
        double pooledDelta = MoneyAudit.pooled(g) - priorPooled;
        double savingsDelta = g.getHouseholdBalance().totalSavings() - priorSavings;
        out.printf(Locale.ROOT, "   prior native bank offer: means=%.17g homePaid=%.17g abroadPaid=%.17g received=%.17g remainingMeans=%.17g pooledDelta=%.17g savingsDelta=%.17g residual=%.17g%n",
                priorMeans, homePaid, abroadPaid, bankRaised, remainingMeans, pooledDelta, savingsDelta, pooledDelta + savingsDelta);
        check("fixture: one actual household-funded bank offer issues shares and credits the bank's cash",
                priorMeans > 0 && Math.abs(homePaid - priorMeans) < 1e-9 * priorMeans && abroadPaid == 0
                && Math.abs(bankRaised - homePaid) < 1e-9 * priorMeans
                && bought > 0 && Math.abs(issued - bought) < 1e-9 * Math.max(1, issued)
                && Double.isFinite(basisAdded) && Math.round((basisAdded - homePaid) / MoneyAudit.CENT) == 0
                && Math.round((g.getBank().getCash() - priorBankCash - homePaid) / MoneyAudit.CENT) == 0);
        check("fixture: that native capital purchase transfers the owners' savings to the bank, conserving money to the cent",
                Double.isFinite(pooledDelta) && Double.isFinite(savingsDelta)
                && Math.round((pooledDelta - homePaid) / MoneyAudit.CENT) == 0
                && Math.round((savingsDelta + homePaid) / MoneyAudit.CENT) == 0
                && Math.round((pooledDelta + savingsDelta) / MoneyAudit.CENT) == 0);
        check("fixture: the subscribing owners retain a positive smaller offering budget", remainingMeans > 0 && remainingMeans < priorMeans);
    }

    /** The bank's offer price off its book, as Equity.offer() prices a listing with no market price: Equity.priceOf() on the bank's equity, at the world's base rate (Game.capitaliseBank()). */
    static double bookOfferPrice(Game g) throws Exception {
        java.lang.reflect.Field listings = Equity.class.getDeclaredField("listings");
        listings.setAccessible(true);
        Object bank = java.lang.reflect.Array.get(listings.get(g.getEquity()), Equity.BANK);
        java.lang.reflect.Method priceOf = Equity.class.getDeclaredMethod("priceOf", bank.getClass(), double.class, double.class);
        priceOf.setAccessible(true);
        return (double) priceOf.invoke(g.getEquity(), bank, Math.max(0, g.getBank().equity()), DebtManager.WORLD_BASE_RATE);
    }

    /** The desks' capital rule struck from the bank as it stands, by the calls Game.startOfMonthUpdate() makes (strikeBankBonds() is its own). */
    static void strikeTheRule(Game g) throws Exception {
        java.lang.reflect.Method bonds = Game.class.getDeclaredMethod("strikeBankBonds");
        bonds.setAccessible(true);
        bonds.invoke(g);
        Bank bank = g.getBank();
        double growth = bank.lendingGrowthLimit();
        boolean keepGoingOnly = bank.lendsOnlyToKeepBorrowersGoing();
        BusinessDebtManager desk = g.getEconomyManager().getBusinessDebtManager();
        desk.setCapitalRule(growth, keepGoingOnly, bank.leverageBinds());
        desk.setProjectBudget(bank);
        g.getHouseholdBalance().setCapitalRule(growth, keepGoingOnly);
    }

    /** What buildFor() charges for n: the builders' quote and the ground at its zone's price (Game.doorPriceOf() since FB15). */
    static double door(Game g, BuildingsTemplate t, long n) {
        return g.quoteBuild(t, n).total + g.getLandManager().priceFor(t.getLandSqFt() * n, t.getSector(), Game.groundUse(t));
    }

    static boolean ground(Game g, BuildingsTemplate t, long n) {
        return g.getLandManager().canAllocate(t.getLandSqFt() * n, t.getSector(), Game.groundUse(t));
    }

    /* =====================================================================
       THE FOUNDING AND THE RHYTHM - the ensemble's foundAndPlay(), as
       HousingDoorCheck plays it (the driver in tools/ensemble/), the AUTO2
       policy's setups, to TO; before each month the hold, after it the watch.
       ===================================================================== */

    static boolean stuck;

    static void run(Game g, int months, Runnable after, Runnable before) {
        for (int i = 0; i < months && !stuck && g.getMonth() < TO; i++) {
            int was = g.getMonth();
            DebtManager dm = g.getDebtManager();
            if (dm.getInflationTarget() != TARGET) dm.setInflationTarget(TARGET);
            if (!dm.isAutopilot()) dm.setAutopilot(true);
            before.run();
            LongPlaytest.runPlayer(g, 1);
            if (g.getMonth() == was) stuck = true;
            after.run();
        }
    }

    static void foundAndPlay(Game g, Runnable after, Runnable before) {
        int seed = SEED;
        g.getDebtManager().setInflationTarget(TARGET);
        g.getDebtManager().setAutopilot(true);
        g.setRolloverMode(LongPlaytest.ROLLOVER);
        g.setRescueMode(LongPlaytest.RESCUE_AUTO ? TreasuryFund.RescueMode.AUTOMATIC : TreasuryFund.RescueMode.BUTTON);
        g.setFundDial(LongPlaytest.FUND_DIAL);
        LongPlaytest.seedMarket(g, seed);
        if (LongPlaytest.FOUNDING == Founding.Preset.INSANE) LongPlaytest.borrowForTheVillage(g);
        LongPlaytest.startAutomaticWorks(g);
        LongPlaytest.villageBuild(g, "House", 40 + seed % 4);
        LongPlaytest.villageBuild(g, "Convenience Store", 3);
        LongPlaytest.villageBuild(g, "Mixed Farm", 2);
        run(g, 3 + (seed / 4) % 3, after, before);
        LongPlaytest.villageBuild(g, "House", 20 + (seed / 12) % 3);
        run(g, 4, after, before);
        LongPlaytest.villageBuild(g, "Convenience Store", 2);
        LongPlaytest.villageBuild(g, "Construction Depot", 1);
        run(g, 5, after, before);
        LongPlaytest.advise(g);
        run(g, 6, after, before);
        LongPlaytest.ensureSchools(g);

        int stop = 0;
        while (g.getMonth() < TO && !stuck) {
            stop++;
            int skip = switch (stop % 6) {
                case 0 -> 100;
                case 1 -> 12;
                case 2 -> 24;
                case 3 -> 60;
                case 4 -> 6;
                default -> 120;
            };
            skip = Math.min(skip, LongPlaytest.longestSkip());
            run(g, skip, after, before);
            if (g.getMonth() >= TO || stuck) break;
            LongPlaytest.ensureSchools(g);
            for (int move = 0; move < LongPlaytest.movesPerLook(); move++) {
                if (LongPlaytest.advise(g) == null) break;
                run(g, 1, after, before);
            }
            run(g, 2, after, before);
            if (stop % 19 == 0) {
                DebtManager m = g.getDebtManager();
                if (m.foreignWindowOpen() && m.foreignRate() < m.getRate()) {
                    double ask = Math.max(5_000, g.getEconomyManager().getMonthGdp() * .5
                            / Math.max(.01, LongPlaytest.fxRate(g)));
                    if (LongPlaytest.BORROW_AT_HOME) {
                        g.handleLongBondLogic(ask * Math.max(.01, LongPlaytest.fxRate(g)), 20, 100);
                    } else {
                        g.handleForeignLogic("Term", ask, 20, 100, false);
                    }
                }
            }
            if (stop % 13 == 0) {
                LandParcel spare = g.getLandManager().getMarket().bestValue();
                if (spare != null && spare.localPrice(g.getForeignAccounts().getRate()) < g.getCash() * .1) {
                    g.buyLandParcel(spare.getId());
                }
            }
            if (stop % 19 == 0) {
                BuildingsTemplate house = LongPlaytest.template(g, "House");
                if (house != null && g.getBuildingManager().getQuantity(house.getId()) > 60) {
                    g.homesDestroyed(house, 10);   // as LongPlaytest's (HO1)
                }
            }
        }
    }
}
