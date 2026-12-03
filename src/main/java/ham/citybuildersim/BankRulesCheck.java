package ham.citybuildersim;

import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * The window against collateral and the bank's rules as the player's dials.
 * WHY (CBK3): a capital-only equity desk could be financed without limit at
 * the window. Numbered sections cause collateral, funding and credit limits;
 * the optional evidence run plays a second copy of the supplied autosave.
 * Sections 3f to 3i (WM1/WM2): a collateral reprice is no unlawful loan;
 * foreign repricing is called that month, with each call proved met or owed.
 */
public final class BankRulesCheck {
    static int fails;
    static final PrintStream out = System.out;
    static final PrintStream quiet = new PrintStream(OutputStream.nullOutputStream());

    static void check(String label, boolean ok) {
        if (!ok) fails++;
        out.printf("%-76s %s%n", label, ok ? "OK" : "FAIL");
    }

    static void silently(Runnable action) {
        PrintStream before = System.out;
        System.setOut(quiet);
        try { action.run(); } finally { System.setOut(before); }
    }

    /** Add the displayed liability rows themselves; the model's enum list cannot stand in for a missing visible row. */
    static boolean dueLiabilityRowsFoot(Bank bank) {
        var table = SectorStatements.bankSheet(bank);
        var due = table.row(SectorStatements.sheetId(Bank.Sheet.WINDOW_INTEREST_DUE));
        boolean inside = false;
        double displayed = 0;
        for (var row : table.rows()) {
            if (row.id().equals(SectorStatements.BS_LIABILITIES_HEAD)) { inside = true; continue; }
            if (row.id().equals(SectorStatements.BS_LIABILITIES)) break;
            if (inside && row.kind() == SectorStatements.Kind.LINE && row.shown()) displayed += row.now();
        }
        return bank.getWindowInterestDue() > 0 && due != null && due.shown()
                && due.now() == bank.getWindowInterestDue()
                && Math.abs(displayed - bank.totalLiabilities()) <= MoneyAudit.CENT
                && Math.abs(table.now(SectorStatements.BS_LIABILITIES) - bank.totalLiabilities()) <= MoneyAudit.CENT;
    }

    record WindowFixture(Bank bank, CentralBank window) { }

    /** Native collateral and stable capital; the earlier repayment leaves a real principal claim, not a fresh advance. */
    static WindowFixture deferredWindow() { return deferredWindow(false); }

    static WindowFixture deferredWindow(boolean fullCollateral) {
        Bank bank = new Bank();
        double loans = fullCollateral ? 1024 : 200 / Math.min(1 - Bank.BUSINESS_COLLATERAL_HAIRCUT, 1 - Bank.LOAN_STABLE_SHARE);
        bank.refresh(1, 0, 0, loans, 0, 0);
        CentralBank window = new CentralBank();
        window.startMonth(); // Open the setup month: its later filing must be visible as an actual previous month.
        window.setWindowCapacity(bank::windowCreditLimit);
        bank.setSettledWindow(window::getAdvancesToBank);
        bank.setWindowInterestDue(window::getWindowInterestDue);
        double held = fullCollateral ? Math.scalb(bank.windowCollateral(), -3) : 80;
        bank.setCash(-(held + 20));
        window.settleWindow(bank.windowFunding());
        window.chargeWindow(held);
        // The bank's funding returned before this observation; the central bank has only 20 reserves left to take back.
        bank.setCash(0);
        window.settleWindow(0);
        if (fullCollateral) bank.rules().set(BankRules.Dial.WINDOW_LIMIT, .125);
        bank.startMonth(); window.startMonth();
        return new WindowFixture(bank, window);
    }

    static void windowInterestLaw() {
        out.println("--- 3c. interest owed at a full collateral ceiling, collected only once ---");
        WindowFixture fixture = deferredWindow(true);
        Bank bank = fixture.bank(); CentralBank cb = fixture.window();
        double held = cb.getAdvancesToBank(), foreign = 30, policy = .10;
        bank.setCash(-(held + foreign));
        bank.setForeignFundingRate(.07);
        bank.settleForeignFunding(held);
        bank.startMonth();
        check("fixture: native collateral is fully lent, with zero reserves and a real foreign remainder",
                held > 0 && cb.getReserves() == 0 && cb.getWindowDeferred() == held
                        && bank.windowCreditLimit() == held && bank.windowFunding() == held
                        && bank.getForeignWholesale() == foreign);
        double equity = bank.equity(), pool = bank.getCash() + held + bank.getForeignWholesale();
        double windowBill = held * (policy + bank.rules().get(BankRules.Dial.WINDOW_SPREAD)) / 12;
        double foreignBill = foreign * bank.getForeignFundingRate() / 12;
        bank.fundToCover(policy, cb.getWindowDeferred(), held);
        double paid = cb.chargeWindow(bank.getWindowFundingCost());
        bank.payWindowInterest(paid);
        check("the actual window principal and foreign stock each incur their own bill once",
                bank.getWindowFundingCost() == windowBill && bank.getForeignFundingCost() == foreignBill
                        && bank.getFundingCost() == windowBill + foreignBill && cb.getWindowInterest() == windowBill);
        check("no advance past full collateral, no negative M0 and no invented cash collection",
                paid == 0 && cb.getWindowInterestCollected() == 0 && cb.getAdvancedToBank() == 0
                        && cb.getIssued() == 0 && cb.getRetired() == 0 && cb.m0() == 0 && cb.getAdvancesToBank() == held);
        check("the whole unpaid bill survives as a receivable and the same bank payable",
                cb.getWindowInterestDue() == windowBill && bank.getWindowInterestDue() == windowBill
                        && cb.sheet(CentralBank.Sheet.WINDOW_INTEREST_DUE) == windowBill
                        && bank.sheet(Bank.Sheet.WINDOW_INTEREST_DUE) == windowBill);
        check("positive unpaid interest is a visible bank liability and the displayed rows foot to the model total",
                dueLiabilityRowsFoot(bank));
        check("accrued interest and foreign expense reduce equity exactly to the cent",
                Math.abs(bank.equity() - equity + windowBill + foreignBill) <= MoneyAudit.CENT
                        && Math.abs(bank.sheetResidual()) <= MoneyAudit.CENT);
        double foreignIn = bank.getForeignWholesaleIn(), foreignOut = bank.getForeignWholesaleOut();
        for (int settle = 0; settle < 2; settle++) {
            cb.settleWindow(bank.windowFunding());
            bank.settleForeignFunding(cb.getAdvancesToBank());
        }
        double declared = cb.getAdvancedToBank() - cb.getRepaidByBank() - cb.getWindowInterestCollected()
                + cb.getInterestOnReserves() + bank.getForeignWholesaleIn() - foreignIn
                - bank.getForeignWholesaleOut() + foreignOut - foreignBill - bank.depositInterest();
        check("both principal settles conserve the gross pool with foreign flows to the cent",
                Math.abs(bank.getCash() + cb.getAdvancesToBank() + bank.getForeignWholesale() - pool - declared) <= MoneyAudit.CENT);
        check("neither later settle bills, forgives or collects the interest again",
                bank.getFundingCost() == windowBill + foreignBill && cb.getWindowInterest() == windowBill
                        && cb.getWindowInterestDue() == windowBill && cb.getAdvancesToBank() == held);
        cb.startMonth(); bank.startMonth();
        cb.payInterestOnReserves(windowBill); bank.takeInterest(windowBill);
        double beforePayment = bank.equity();
        bank.payWindowInterest(cb.chargeWindow(0));
        check("later cash collects the old bill without another expense or an unsecured advance",
                cb.getWindowInterestDue() == 0 && cb.getWindowInterest() == 0
                        && cb.getWindowInterestCollected() == windowBill && bank.getFundingCost() == 0
                        && cb.getAdvancedToBank() == 0 && cb.m0() == 0
                        && Math.abs(bank.equity() - beforePayment) <= MoneyAudit.CENT);
        check("collection and accrual remain distinct in the saved last-month flow",
                cb.lastMonth(CentralBank.Line.WINDOW_INTEREST) == windowBill
                        && cb.lastMonth(CentralBank.Line.WINDOW_INTEREST_DUE_CHANGE) == windowBill
                        && cb.thisMonth(CentralBank.Line.WINDOW_INTEREST_DUE_CHANGE) == -windowBill);
    }

    static void windowArrearsLaw() {
        out.println("--- 3e. opening unpaid window interest bears the past-due rate, charged once ---");
        WindowFixture fixture = deferredWindow(true);
        Bank bank = fixture.bank(); CentralBank cb = fixture.window();
        double held = cb.getAdvancesToBank(), policy = .10;
        double rate = policy + bank.rules().get(BankRules.Dial.WINDOW_SPREAD);
        double principalBill = held * rate / 12;
        bank.setCash(-held);
        bank.settleForeignFunding(held);
        bank.fundToCover(policy, cb.getWindowDeferred(), held);
        bank.payWindowInterest(cb.chargeWindow(bank.getWindowFundingCost()));
        check("fixture: full collateral and zero reserves leave the first genuine invoice unpaid",
                cb.getWindowInterestDue() == principalBill && cb.getWindowInterestCollected() == 0
                        && cb.getAdvancesToBank() == held && cb.getReserves() == 0);
        bank.startMonth(); cb.startMonth();
        double openingDue = cb.getWindowInterestDue(), equity = bank.equity();
        double pool = bank.getCash() + held + bank.getForeignWholesale();
        double penaltyBill = openingDue * (rate + CentralBank.WINDOW_ARREARS_PENALTY) / 12;
        bank.fundToCover(policy, cb.getWindowDeferred(), held);
        bank.payWindowInterest(cb.chargeWindow(bank.getWindowFundingCost()));
        double invoice = principalBill + penaltyBill;
        check("only opening arrears add the real past-due charge, on both books exactly once",
                openingDue > 0 && penaltyBill > 0 && bank.getWindowFundingCost() == invoice
                        && cb.getWindowInterest() == invoice && cb.getWindowInterestDue() == openingDue + invoice);
        check("the added arrears expense and both visible liability/asset claims close to the cent",
                Math.abs(bank.equity() - equity + invoice) <= MoneyAudit.CENT
                        && bank.getWindowInterestDue() == cb.getWindowInterestDue() && dueLiabilityRowsFoot(bank));
        for (int settle = 0; settle < 2; settle++) {
            cb.settleWindow(bank.windowFunding());
            bank.settleForeignFunding(cb.getAdvancesToBank());
        }
        check("neither settle rebills arrears or creates unsecured money to pay them",
                cb.getWindowInterest() == invoice && bank.getWindowFundingCost() == invoice
                        && cb.getAdvancesToBank() == held && cb.getAdvancedToBank() == 0
                        && cb.getIssued() == 0 && cb.getRetired() == 0 && cb.m0() == 0
                        && Math.abs(bank.getCash() + held + bank.getForeignWholesale() - pool) <= MoneyAudit.CENT);
        double payoff = cb.getWindowInterestDue();
        bank.startMonth(); cb.startMonth();
        cb.payInterestOnReserves(payoff); bank.takeInterest(payoff);
        bank.payWindowInterest(cb.chargeWindow(0));
        check("actual later cash pays the old claim once, without another invoice",
                cb.getWindowInterestDue() == 0 && cb.getWindowInterest() == 0
                        && cb.getWindowInterestCollected() == payoff && cb.m0() == 0);
        bank.startMonth(); cb.startMonth();
        bank.fundToCover(policy, cb.getWindowDeferred(), held);
        check("paid history earns no further arrears charge at the next opening", bank.getWindowFundingCost() == principalBill);
    }

    /** A native format-67 array fixture before CBK3's appended flow, sheet column and receivable stock. */
    static double[] withoutWindowInterestDue(double[] saved) {
        java.util.ArrayList<Double> old = new java.util.ArrayList<>();
        int prefix = 13 + CentralBank.REVENUE_MONTHS + 14, i = 0;
        while (i < prefix) old.add(saved[i++]);
        int lines = (int) saved[i++]; old.add((double) (lines - 1));
        for (int block = 0; block < 2; block++)
            for (int k = 0; k < lines; k++, i++) if (k < lines - 1) old.add(saved[i]);
        old.add(saved[i++]); // months filed
        int sheets = (int) saved[i++]; old.add((double) (sheets - 1));
        for (int r = 0; r < CentralBank.SHEET_MONTHS; r++)
            for (int k = 0; k < sheets; k++, i++) if (k < sheets - 1) old.add(saved[i]);
        old.add(saved[i++]); // sheets filed
        old.add(saved[i++]); // RES3's deferred principal
        return old.stream().mapToDouble(Double::doubleValue).toArray();
    }

    static void interestCollateralLaw() {
        out.println("--- 3d. old interest encumbers new cash credit; collection is an atomic reclassification ---");
        WindowFixture fixture = deferredWindow();
        Bank bank = fixture.bank(); CentralBank cb = fixture.window();
        bank.rules().set(BankRules.Dial.WINDOW_LIMIT, 0);
        for (int month = 0; month < 45; month++) {
            bank.startMonth(); cb.startMonth();
            bank.fundToCover(.10, cb.getWindowDeferred(), cb.getAdvancesToBank());
            bank.payWindowInterest(cb.chargeWindow(bank.getWindowFundingCost()));
        }
        bank.startMonth(); cb.startMonth();
        double held = cb.getAdvancesToBank(), due = cb.getWindowInterestDue();
        double ceiling = held + due / 2;
        bank.rules().set(BankRules.Dial.WINDOW_LIMIT, ceiling / bank.windowCollateral());
        ceiling = bank.windowCreditLimit();
        bank.setCash(-2 * ceiling);
        check("fixture: recovered collateral cannot cover both the old principal and accrued interest",
                held > 0 && due > 0 && cb.getReserves() == 0 && held < ceiling && held + due > ceiling
                        && bank.windowFunding() > held && bank.equity() > 0);
        double exposure = held + due;
        check("unpaid interest prevents an additional unsupported cash advance", cb.advanceToBank(due) == 0);
        cb.settleWindow(bank.windowFunding());
        check("the late principal settle cannot bypass the same outstanding-interest guard",
                cb.getAdvancesToBank() == held && cb.getWindowInterestDue() == due && cb.getAdvancedToBank() == 0);
        double equity = bank.equity();
        double paid = cb.chargeWindow(0); bank.payWindowInterest(paid);
        check("atomic collection refinances only within raw principal collateral, without increasing total exposure",
                paid > 0 && cb.getAdvancesToBank() <= ceiling + MoneyAudit.CENT
                        && Math.abs(cb.getAdvancesToBank() + cb.getWindowInterestDue() - exposure) <= MoneyAudit.CENT
                        && cb.getIssued() == cb.getRetired() && cb.m0() == 0
                        && cb.getWindowInterest() == 0 && bank.getFundingCost() == 0
                        && Math.abs(bank.equity() - equity) <= MoneyAudit.CENT);
        WindowFixture sound = deferredWindow();
        Bank solvent = sound.bank(); CentralBank lender = sound.window();
        double principal = lender.getAdvancesToBank();
        // BWP1: its 80 is past due, so the bill carries OC10 4.2's increment on it and the spare collateral is 2.
        solvent.rules().set(BankRules.Dial.WINDOW_LIMIT, (principal + 2) / solvent.windowCollateral());
        solvent.fundToCover(.10, lender.getWindowDeferred(), principal);
        double bill = solvent.getWindowFundingCost();
        double collected = lender.chargeWindow(bill); solvent.payWindowInterest(collected);
        check("a sound bank with adequate spare collateral can refinance its whole interest bill",
                solvent.equity() > 0 && bill > 0 && bill < 2 && collected == bill
                        && lender.getWindowInterestDue() == 0 && lender.getAdvancesToBank() == principal + bill
                        && lender.getAdvancesToBank() <= solvent.windowCreditLimit() && lender.m0() == 0
                        && lender.getIssued() == lender.getRetired());
    }

    static boolean windowInterestSaveChecks() throws Exception {
        WindowFixture fixture = deferredWindow();
        Bank bank = fixture.bank(); CentralBank cb = fixture.window();
        double held = cb.getAdvancesToBank();
        bank.rules().set(BankRules.Dial.WINDOW_LIMIT, 0);
        bank.setCash(-30); bank.settleForeignFunding(held);
        for (int month = 0; month < 2; month++) {
            bank.startMonth(); cb.startMonth();
            bank.fundToCover(.10, cb.getWindowDeferred(), held);
            bank.payWindowInterest(cb.chargeWindow(bank.getWindowFundingCost()));
        }
        if (!(cb.getWindowInterestDue() > 0 && bank.getWindowOwedCost() > 0
                && bank.getWindowFundingCost() > held * (.10 + bank.rules().get(BankRules.Dial.WINDOW_SPREAD)) / 12
                && cb.thisMonth(CentralBank.Line.WINDOW_INTEREST_DUE_CHANGE) > 0
                && cb.lastMonth(CentralBank.Line.WINDOW_INTEREST_DUE_CHANGE) > 0)) return false;
        Path root = TempDirs.create("cbk3-window-interest-save");
        GameFiles files = new GameFiles(root.resolve("data"), root.resolve("no-legacy"));
        Game game = new Game(files); silently(game::run);
        game.getCentralBank().restore(cb.toSaveArray());
        game.getBank().restoreMonthLines(bank.monthLinesToSave());
        game.getBank().restoreFunding(bank.fundingToSave());
        game.getBank().rules().restore(bank.rules().toSave());
        double[] expected = game.getCentralBank().toSaveArray();
        double payable = game.getBank().getWindowInterestDue();
        boolean[] wrote = {false};
        silently(() -> wrote[0] = game.saveGame(GameFiles.AUTOSAVE_SLOT, "CBK3 unpaid window interest").ok);
        Game loaded = new Game(files); silently(() -> loaded.loadGameSave(GameFiles.AUTOSAVE_SLOT));
        boolean ok = wrote[0] && payable > 0 && loaded.getBank().getWindowInterestDue() == payable
                && loaded.getBank().getWindowOwedCost() == bank.getWindowOwedCost()
                && java.util.Arrays.equals(expected, loaded.getCentralBank().toSaveArray());
        Bank prefix = new Bank(); prefix.restoreMonthLines(bank.monthLinesToSave());
        prefix.redenominate(.5);
        ok &= prefix.getWindowOwedCost() == bank.getWindowOwedCost() * .5;
        prefix.restoreMonthLines(java.util.Arrays.copyOf(bank.monthLinesToSave(), 65));
        ok &= prefix.getWindowOwedCost() == 0;
        CentralBank scaled = new CentralBank(); scaled.restore(expected); scaled.redenominate(.5);
        ok &= scaled.getWindowInterestDue() == payable * .5
                && scaled.thisMonth(CentralBank.Line.WINDOW_INTEREST_DUE_CHANGE)
                == cb.thisMonth(CentralBank.Line.WINDOW_INTEREST_DUE_CHANGE) * .5;
        scaled.reset(); ok &= scaled.getWindowInterestDue() == 0
                && scaled.thisMonth(CentralBank.Line.WINDOW_INTEREST_DUE_CHANGE) == 0;
        cb.startMonth(); bank.startMonth();
        cb.payInterestOnReserves(payable); bank.takeInterest(payable);
        bank.payWindowInterest(cb.chargeWindow(0));
        game.getCentralBank().restore(cb.toSaveArray());
        game.getBank().restoreMonthLines(bank.monthLinesToSave());
        game.getBank().restoreFunding(bank.fundingToSave());
        silently(() -> wrote[0] = game.saveGame(GameFiles.AUTOSAVE_SLOT, "CBK3 collected old window interest").ok);
        Game collected = new Game(files); silently(() -> collected.loadGameSave(GameFiles.AUTOSAVE_SLOT));
        ok &= wrote[0] && collected.getCentralBank().getWindowInterestDue() == 0
                && collected.getCentralBank().getWindowInterestCollected() == payable
                && collected.getCentralBank().thisMonth(CentralBank.Line.WINDOW_INTEREST_DUE_CHANGE) == -payable
                && collected.getCentralBank().lastMonth(CentralBank.Line.WINDOW_INTEREST_DUE_CHANGE) > 0;
        scaled.restore(cb.toSaveArray()); scaled.redenominate(.5);
        ok &= scaled.thisMonth(CentralBank.Line.WINDOW_INTEREST_DUE_CHANGE) == -payable * .5;
        loaded.getBank().reset();
        ok &= loaded.getBank().getWindowInterestDue() == 0 && loaded.getBank().getOpeningEquity() == 0
                && loaded.getBank().retainedOpening() == 0;
        CentralBank paid = new CentralBank(); paid.setWindowCapacity(() -> 100);
        paid.startMonth(); paid.settleWindow(100); paid.chargeWindow(1); paid.startMonth(); paid.chargeWindow(2);
        CentralBank compatible = new CentralBank(); compatible.restore(withoutWindowInterestDue(paid.toSaveArray()));
        ok &= compatible.getWindowInterestDue() == 0 && compatible.getWindowInterestCollected() == 2
                && compatible.lastMonth(CentralBank.Line.WINDOW_INTEREST) == 1
                && compatible.lastMonth(CentralBank.Line.WINDOW_INTEREST_DUE_CHANGE) == 0;
        game.awaitSaves(); loaded.awaitSaves(); collected.awaitSaves();
        return ok;
    }

    /** Real writer and loader, including an otherwise identical save with the new keys absent. */
    static boolean saveChecks() throws Exception {
        Path root = TempDirs.create("cbk3-save");
        GameFiles files = new GameFiles(root.resolve("data"), root.resolve("no-legacy"));
        Game g = new Game(files);
        silently(g::run);
        for (BankRules.Dial dial : BankRules.Dial.values())
            g.getBank().rules().set(dial, dial.min + (dial.max - dial.min) * .4);
        Bank b = g.getBank();
        b.refresh(1, 1, 0, 40, 0, 0);   // BFW1: solvent, so the market lends it the foreign tranche the save must carry
        b.setCash(-30);
        b.setForeignFundingRate(.08);
        g.getCentralBank().settleWindow(b.windowFunding());
        b.settleForeignFunding(g.getCentralBank().getAdvancesToBank());
        b.fundToCover(.05, g.getCentralBank().getWindowDeferred(), g.getCentralBank().getAdvancesToBank());
        b.payWindowInterest(g.getCentralBank().chargeWindow(b.getWindowFundingCost()));
        g.getCentralBank().settleWindow(b.windowFunding());
        b.settleForeignFunding(g.getCentralBank().getAdvancesToBank());
        double[] expected = b.fundingToSave();
        double[] dials = b.rules().toSave();
        // A nonzero, already closed month's observation must cross the same
        // writer/loader as the bank. ExchangeCheck causes the real limit.
        Exchange.State exchangeState = g.getExchange().toState();
        exchangeState.life[31] = 17;
        exchangeState.last[9] = 3;
        if (!g.getExchange().restore(exchangeState)) return false;
        boolean[] wrote = {false};
        silently(() -> wrote[0] = g.saveGame(GameFiles.AUTOSAVE_SLOT, "CBK3 scratch").ok);
        if (!wrote[0] || !(b.getForeignWholesale() > 0) || !(b.getForeignFundingCost() > 0)) return false;
        Game loaded = new Game(files);
        silently(() -> loaded.loadGameSave(GameFiles.AUTOSAVE_SLOT));
        boolean ok = java.util.Arrays.equals(expected, loaded.getBank().fundingToSave())
                && java.util.Arrays.equals(dials, loaded.getBank().rules().toSave())
                && loaded.getExchange().getLastDeskBound(Exchange.BOUND_STABLE) == 3
                && loaded.getExchange().getLifeDeskBound(Exchange.BOUND_STABLE) == 17;
        com.google.gson.JsonObject old = com.google.gson.JsonParser.parseString(
                Files.readString(files.saveFile(GameFiles.AUTOSAVE_SLOT))).getAsJsonObject();
        check("bank rules are written on the current compatible save format",
                old.get("saveFormat").getAsInt() == GameVersion.SAVE_FORMAT);
        old.remove("bankRules");
        old.remove("bankFunding");
        // A compatible pre-CBK3 save has the original 31 life / 9 last cells.
        com.google.gson.JsonObject oldExchange = old.getAsJsonObject("exchangeState");
        oldExchange.getAsJsonArray("life").remove(31);
        oldExchange.getAsJsonArray("last").remove(9);
        Files.writeString(files.saveFile(GameFiles.AUTOSAVE_SLOT), old.toString());
        Game legacy = new Game(files);
        silently(() -> legacy.loadGameSave(GameFiles.AUTOSAVE_SLOT));
        ok &= java.util.Arrays.equals(new BankRules().toSave(), legacy.getBank().rules().toSave())
                && legacy.getBank().getForeignWholesale() == 0
                && legacy.getBank().getWindowFundingCost() == legacy.getBank().getFundingCost()
                && legacy.getExchange().getLastDeskBound(Exchange.BOUND_STABLE) == 0
                && legacy.getExchange().getLifeDeskBound(Exchange.BOUND_STABLE) == 0;
        // A new city resets settings; an absent array never inherits the last city's rule.
        loaded.getBank().rules().restore(null);
        ok &= java.util.Arrays.equals(new BankRules().toSave(), loaded.getBank().rules().toSave());
        g.awaitSaves(); loaded.awaitSaves(); legacy.awaitSaves();
        return ok;
    }

    /** Reads only the supplied evidence folder; all play and autosaves use a fresh scratch. */
    static void evidence(Path source) throws Exception {
        out.println("--- 6. the copied month-133 city played forward ---");
        Path root = TempDirs.create("cbk3-evidence");
        GameFiles files = new GameFiles(root.resolve("data"), root.resolve("no-legacy"));
        Files.createDirectories(files.savesDirectory());
        for (String name : new String[]{"autosave.json", "autosave-history.json", "autosave-map.bin"})
            Files.copy(source.resolve(name), files.savesDirectory().resolve(name));
        Game g = new Game(files);
        silently(() -> g.loadGameSave(GameFiles.AUTOSAVE_SLOT));
        check("the evidence loaded month 133 on scratch", g.getMonth() == 133);
        Bank bank = g.getBank();
        CentralBank cb = g.getCentralBank();
        out.printf("EVIDENCE start month=%d desk=%.9f cash=%.9f window=%.9f revenue12=%.9f failures=%d%n",
                g.getMonth(), bank.getSecurities(), bank.getCash(), cb.getAdvancesToBank(),
                cb.trailingRevenue() * 12, bank.getFailures());
        int failures = bank.getFailures();
        double revenue = 0, remitted = 0, worstAudit = 0;
        int months = Integer.getInteger("cbs.cbk3.months", 120);
        for (int i = 0; i < months; i++) {
            int before = g.getMonth();
            silently(g::toggleNextMonth);
            check("evidence month advances " + before, g.getMonth() == before + 1);
            revenue += g.getEconomyManager().getNationalAccounts().getTotalRevenue();
            remitted += cb.getRemitted();
            MoneyAudit.Result audit = g.getLastMoneyAudit();
            check("evidence window stays within collateral at month " + g.getMonth(),
                    cb.getAdvancesToBank() <= bank.windowCollateral()
                            * bank.rules().get(BankRules.Dial.WINDOW_LIMIT) + MoneyAudit.CENT);
            check("evidence desk stays outside window funding at month " + g.getMonth(),
                    cb.getAdvancesToBank() <= Math.max(0, bank.wholesaleFunding()
                            - Math.max(0, bank.getSecurities())) + MoneyAudit.CENT);
            check("evidence money audit at month " + g.getMonth(), audit != null
                    && Math.abs(audit.residual) <= MoneyAudit.tolerance(audit.moved()));
            if (audit != null) worstAudit = Math.max(worstAudit, Math.abs(audit.residual));
            if ((i + 1) % 12 == 0)
                out.printf("EVIDENCE month=%d share=%.9f desk=%.9f cash=%.9f window=%.9f failures=%d audit=%.12g%n",
                        g.getMonth(), revenue > 0 ? remitted / revenue : 0,
                        bank.getSecurities(), bank.getCash(), cb.getAdvancesToBank(),
                        bank.getFailures(), worstAudit);
        }
        out.printf("EVIDENCE final months=%d remittance=%.9f revenue=%.9f share=%.9f newFailures=%d audit=%.12g%n",
                months, remitted, revenue, revenue > 0 ? remitted / revenue : 0,
                bank.getFailures() - failures, worstAudit);
        g.awaitSaves();
    }

    static boolean coldCollateralSameBits(double a, double b) {
        return Double.isFinite(a) && Double.isFinite(b)
                && Double.doubleToLongBits(a) == Double.doubleToLongBits(b);
    }

    /** Read only the existing cache to prove that excluded horizons were not fitted; no model test API. */
    static int coldCollateralTreeSteps(DebtManager manager) throws ReflectiveOperationException {
        java.lang.reflect.Field cache = DebtManager.class.getDeclaredField("treeCache");
        cache.setAccessible(true);
        Object entry = cache.get(manager);
        if (entry == null) return 0;
        java.lang.reflect.Field tree = entry.getClass().getDeclaredField("tree");
        tree.setAccessible(true);
        return ((CallTree) tree.get(entry)).steps();
    }

    /** Independent pieces in insertion order: three increasing eligible maxima, then excluded longer pieces. */
    static DebtManager coldCollateralBook(double policy, int[] volatilityReads, boolean eligible) {
        DebtManager manager = new DebtManager();
        manager.setGDP(100_000);
        manager.setTaxRevenue(100_000);
        manager.setPolicyRate(policy);
        if (eligible) {
            // Existing high-coupon paper with genuine FUTURE calls: none can be immediately capped at par.
            LongTermBond first = LongTermBond.callable(120, 12, 0, .30, 4);
            first.householdPrincipal = 30;
            LongTermBond second = LongTermBond.callable(180, 24, 0, .30, 8);
            second.householdPrincipal = 36;
            second.centralBankPrincipal = 45;
            LongTermBond third = LongTermBond.callable(240, 36, 0, .30, 12);
            third.householdPrincipal = 72;
            third.centralBankPrincipal = 24;
            manager.getDebt().add(first);
            manager.getDebt().add(second);
            manager.getDebt().add(third);
        }
        manager.getDebt().add(new ShortTermTBill(40, 3, 0));
        manager.getDebt().add(new LongTermBond(60, 18, 0, .06));
        LongTermBond unheld = LongTermBond.callable(90, 60, 0, .30, 20);
        unheld.householdPrincipal = unheld.getOustandingPrincipal();
        manager.getDebt().add(unheld);
        LongTermBond foreign = LongTermBond.callable(80, 54, 0, .30, 18);
        foreign.foreign = true;
        manager.getDebt().add(foreign);
        manager.getDebt().add(LongTermBond.callable(25, 0, 0, .30, 0));
        // Set last: both books begin with a genuinely cold tree cache.
        manager.setRateVolatility(() -> {
            volatilityReads[0]++;
            return 4 * CallTree.RATE_VOL_FLOOR;
        });
        return manager;
    }

    /** The old public per-paper valuation path, in its original accumulation order. */
    static double coldCollateralReference(DebtManager manager, boolean proveOptionality) {
        double sum = 0;
        for (Debt paper : manager.getDebt()) {
            double face = paper.getOustandingPrincipal(), held = paper.bankPrincipal();
            if (face > 0 && held > 0) {
                double price = manager.marketValue(paper);
                if (proveOptionality && paper instanceof LongTermBond bond && bond.isCallable()
                        && !paper.isForeign() && paper.getRemainingMonths() > 0) {
                    double straight = manager.curve().pv(manager.pricingFlows(paper));
                    check("fixture: a selected callable has a future call, above-par value and a real option at "
                                    + paper.getRemainingMonths() + " months",
                            bond.monthsToFirstCall() > 0 && bond.monthsToFirstCall() < paper.getRemainingMonths()
                                    && Double.isFinite(price) && price > face && price < straight);
                }
                sum += Math.max(0, price) * Math.min(1, held / face);
            }
        }
        return sum;
    }

    static void coldCallableCollateral() throws ReflectiveOperationException {
        out.println("--- cold callable collateral: independent books, one curve/volatility/tree per read ---");
        for (double policy : new double[]{.01, .05, .15}) {
            int[] referenceReads = {0}, optimizedReads = {0};
            DebtManager reference = coldCollateralBook(policy, referenceReads, true);
            DebtManager optimized = coldCollateralBook(policy, optimizedReads, true);
            boolean increasing = true;
            int previous = 0, maxima = 0;
            for (Debt paper : reference.getDebt()) {
                if (paper instanceof LongTermBond bond && bond.isCallable() && !paper.isForeign()
                        && paper.getOustandingPrincipal() > 0 && paper.bankPrincipal() > 0 && paper.getRemainingMonths() > 0) {
                    increasing &= paper.getRemainingMonths() > previous && paper.bankPrincipal() < paper.getOustandingPrincipal();
                    previous = paper.getRemainingMonths();
                    maxima++;
                }
            }
            check("fixture: two independent cold books have three increasing partial callable maxima at " + policy,
                    reference != optimized && reference.getDebt().get(0) != optimized.getDebt().get(0)
                            && increasing && maxima == 3 && previous == 36
                            && coldCollateralTreeSteps(reference) == 0 && coldCollateralTreeSteps(optimized) == 0);
            double expected = coldCollateralReference(reference, true);
            // FIRST valuation of the independent optimized book: never prewarm it with separate prices.
            double actual = optimized.bankCollateralValue();
            check("cold collateral equals the independently priced ordered sum to the bit at " + policy,
                    expected > 0 && coldCollateralSameBits(expected, actual));
            check("reference reads volatility per selected callable; optimized reads it once at " + policy,
                    referenceReads[0] == 3 && optimizedReads[0] == 1);
            check("only the eligible maximum is fitted, not the longer unheld/foreign horizons at " + policy,
                    coldCollateralTreeSteps(reference) == 36 && coldCollateralTreeSteps(optimized) == 36);
            double again = optimized.bankCollateralValue();
            check("a second invocation reuses the existing tree but reads fresh volatility once at " + policy,
                    optimizedReads[0] == 2 && coldCollateralSameBits(actual, again));
            // A real holder mutation between calls must not leave a held portfolio result/snapshot behind.
            reference.getDebt().get(1).householdPrincipal += 7;
            optimized.getDebt().get(1).householdPrincipal += 7;
            double changedExpected = coldCollateralReference(reference, false);
            double changedActual = optimized.bankCollateralValue();
            check("a new read sees changed bank holdings with the same ordered price arithmetic at " + policy,
                    changedExpected < expected && coldCollateralSameBits(changedExpected, changedActual)
                            && referenceReads[0] == 6 && optimizedReads[0] == 3);

            int[] excludedReferenceReads = {0}, excludedReads = {0};
            DebtManager excludedReference = coldCollateralBook(policy, excludedReferenceReads, false);
            DebtManager excluded = coldCollateralBook(policy, excludedReads, false);
            double excludedExpected = coldCollateralReference(excludedReference, false);
            double excludedActual = excluded.bankCollateralValue();
            check("unheld/foreign/matured callables alone cause no volatility read or tree fit at " + policy,
                    coldCollateralSameBits(excludedExpected, excludedActual) && excludedReferenceReads[0] == 0
                            && excludedReads[0] == 0 && coldCollateralTreeSteps(excludedReference) == 0
                            && coldCollateralTreeSteps(excluded) == 0);
        }
    }

    static void coldCallableTreePrefixes() {
        out.println("--- a longer fitted tree prices each shorter callable prefix to the bit ---");
        double[] sloped = new double[YieldCurve.HORIZON];
        for (int t = 0; t < sloped.length; t++) sloped[t] = .025 + .025 * t / (sloped.length - 1);
        YieldCurve[] curves = {
            new YieldCurve(YieldCurve.flatPath(.04), 0, 0, .20, m -> 0),
            new YieldCurve(sloped, .01, 0, .20, m -> 0),
            new YieldCurve(YieldCurve.flatPath(.04), .05, .04, .06, m -> 0)
        };
        String[] names = {"flat", "sloped", "ceiling-clipped"};
        check("fixture: the three curves include flat, genuinely sloped and ceiling-clipped forwards",
                curves[0].isFlat() && !curves[1].isFlat() && curves[2].zero(1) == .06
                        && curves[2].zero(1) < (.04 + .05) + .04);
        for (int c = 0; c < curves.length; c++) {
            for (double sigma : new double[]{CallTree.RATE_VOL_FLOOR, 4 * CallTree.RATE_VOL_FLOOR}) {
                CallTree longest = CallTree.fit(curves[c], sigma, 48);
                for (int months : new int[]{12, 24, 36}) {
                    LongTermBond bond = LongTermBond.callable(CallTree.CALL_PRICE, months, 0, .18, months / 3);
                    double[] flows = bond.remainingCashFlows();
                    double shortPrice = CallTree.fit(curves[c], sigma, months)
                            .price(flows, bond.monthsToFirstCall(), bond.getOustandingPrincipal());
                    double longPrice = longest.price(flows, bond.monthsToFirstCall(), bond.getOustandingPrincipal());
                    double straight = longest.price(flows, -1, 0);
                    String label = names[c] + " sigma=" + sigma + " months=" + months;
                    check("fixture: the shorter prefix has a future call with real optionality: " + label,
                            bond.monthsToFirstCall() > 0 && bond.monthsToFirstCall() < months
                                    && Double.isFinite(longPrice) && longPrice > bond.getOustandingPrincipal()
                                    && longPrice < straight);
                    check("independent short fit and longest-tree prefix agree to the bit: " + label,
                            coldCollateralSameBits(shortPrice, longPrice));
                }
            }
        }
    }

    /** Actual capital actions do not forgive debt; new credit and the next rollover use the live cap. */
    static void rolloverLaw() throws Exception {
        out.println("--- 3b. capital receipts and tighter dials, before the next funding rollover ---");
        for (String action : new String[]{"preferred", "resolution", "limit"}) {
            Path root = TempDirs.create("cbk3-rollover-" + action);
            Game g = new Game(new GameFiles(root.resolve("data"), root.resolve("no-legacy")));
            silently(g::run);
            Bank b = g.getBank();
            CentralBank cb = g.getCentralBank();
            // An inherited desk and a loan book: core stable funding covers
            // the desk, leaving a positive secured advance outside it.
            double loans = 100_000;
            b.refresh(1, 0, 0, loans, 0, 0);
            b.markSecurities(20_000);
            b.setCash(-1);
            double ownEquity = action.equals("resolution") ? -1_000 : .95 * b.minimumEquity();
            // Core stable funds cover more than the loans' RSF but less than
            // a full household-deposit funding: the non-desk cap really binds.
            double core = loans * (Bank.LOAN_STABLE_SHARE + Bank.HOUSEHOLD_STABLE_SHARE) / 2;
            double deposits = Math.max(0, core - Math.max(0, ownEquity)) / Bank.HOUSEHOLD_STABLE_SHARE;
            b.refresh(1, deposits, 0, loans, 0, 0);
            b.setCash(b.getCash() + ownEquity - b.equity());
            b.setForeignFundingRate(.07);
            cb.settleWindow(b.windowFunding());
            b.settleForeignFunding(cb.getAdvancesToBank());
            b.fundToCover(.05, cb.getWindowDeferred(), cb.getAdvancesToBank());
            b.payWindowInterest(cb.chargeWindow(b.getWindowFundingCost()));
            b.closeMonth();
            b.resolveIfFailed();
            cb.settleWindow(b.windowFunding());
            b.settleForeignFunding(cb.getAdvancesToBank());
            double owed = cb.getAdvancesToBank(), foreign = b.getForeignWholesale(), need = b.wholesaleFunding();
            double issued = cb.getIssued(), retired = cb.getRetired(), inventory = b.getSecurities();
            double cost = b.getFundingCost(), foreignCost = b.getForeignFundingCost(), windowCost = b.getWindowFundingCost(), mix = b.foreignShare();
            check(action + ": fixture has positive window credit, a desk and an actual charged cost",
                    owed > 0 && inventory > 0 && cost > 0 && owed <= b.windowFunding() + MoneyAudit.CENT);
            double paid = 0;
            if (action.equals("preferred")) {
                check("preferred: a standing bank really asks for capital", b.wantsPreferred());
                double size = b.preferredOfferSize();
                g.setCashForTest(size * 3);
                g.getFund().noteOffered(g.getMonth());
                double cash = g.getCash() + b.getCash();
                boolean[] accepted = {false};
                silently(() -> accepted[0] = g.acceptPreferredOffer());
                check("preferred: the real treasury-funded offer is accepted", accepted[0]);
                check("preferred: the treasury and bank conserve their cash to the cent",
                        Math.abs(g.getCash() + b.getCash() - cash) <= MoneyAudit.CENT);
                paid = size;
            } else if (action.equals("resolution")) {
                check("resolution: the real button is available on a frozen bank", g.canResolveBank());
                g.setCashForTest((Math.max(0, -b.equity()) + b.resolutionExitEquity()) * 3);
                double cash = g.getCash() + b.getCash();
                double[] rescued = {0};
                silently(() -> rescued[0] = g.resolveBank());
                paid = rescued[0];
                check("resolution: a real rescue conserves treasury and bank cash to the cent",
                        paid > 0 && !b.isInsolvent() && Math.abs(g.getCash() + b.getCash() - cash) <= MoneyAudit.CENT);
            } else {
                b.rules().set(BankRules.Dial.WINDOW_LIMIT, 0);
            }
            check(action + ": the receipt or new rule shrinks the next rollover's cap", b.windowFunding() < owed);
            check(action + ": no shares were bought and no window principal was issued or forgiven",
                    b.getSecurities() == inventory && cb.getAdvancesToBank() == owed
                            && cb.getIssued() == issued && cb.getRetired() == retired && b.getForeignWholesale() == foreign);
            CentralBank probe = new CentralBank(); probe.restore(cb.toSaveArray());
            probe.setWindowCapacity(b::windowCreditLimit);
            double headroom = Math.max(0, b.windowCreditLimit() - owed);
            double testedAdvance = probe.advanceToBank(headroom + 1);
            check(action + ": new credit cannot pass the actual remaining collateral",
                    testedAdvance == headroom && probe.getAdvancesToBank() <= Math.max(owed, b.windowCreditLimit()) + MoneyAudit.CENT);
            check(action + ": stable cash still cannot finance another desk purchase", b.deskCanCarry(inventory, 1, 1) == 0);
            double in = b.getForeignWholesaleIn(), outflow = b.getForeignWholesaleOut();
            double beforeRollover = b.getCash() + owed + foreign;
            cb.settleWindow(b.windowFunding());
            b.settleForeignFunding(cb.getAdvancesToBank());
            double now = cb.getAdvancesToBank(), active = Math.max(0, now - cb.getWindowDeferred());
            check(action + ": the actual rollover obeys collateral and excludes the desk",
                    active <= b.windowFunding() + MoneyAudit.CENT
                            && active <= b.windowCreditLimit() + MoneyAudit.CENT
                            && active <= Math.max(0, b.wholesaleFunding() - Math.max(0, b.getSecurities())) + MoneyAudit.CENT
                            && cb.getWindowDeferred() <= now + MoneyAudit.CENT);
            check(action + ": the foreign remainder is settled, not reconstructed from next month's cash",
                    Math.abs(b.getForeignWholesale() - Math.max(0, b.wholesaleFunding() - now)) <= MoneyAudit.CENT
                            && Math.max(0, now - b.wholesaleFunding()) <= cb.getWindowDeferred() + MoneyAudit.CENT);
            check(action + ": retirement and signed foreign principal conserve the actual gross funding pool",
                    Math.abs(b.getCash() + now + b.getForeignWholesale() - beforeRollover
                            - (cb.getIssued() - issued) + (cb.getRetired() - retired)
                            - (b.getForeignWholesaleIn() - in) + (b.getForeignWholesaleOut() - outflow)) <= MoneyAudit.CENT);
            check(action + ": refinancing does not bill interest twice",
                    b.getFundingCost() == cost && b.getForeignFundingCost() == foreignCost
                            && b.getWindowFundingCost() == windowCost && b.foreignShare() == mix);
            // The monthly predicate remains strict: deliberately bypass the
            // capacity callback to model a broken lender, and require BOTH
            // findings on that bad closed balance. Restore all observer state.
            var previous = new java.util.LinkedHashMap<>(LongPlaytest.findings);
            int audits = LongPlaytest.bankFundingMonths, bound = LongPlaytest.deskStableBoundMonths;
            LongPlaytest.findings.clear();
            cb.setWindowCapacity(() -> Double.POSITIVE_INFINITY);
            cb.advanceToBank(b.windowCollateral() + 1);
            LongPlaytest.auditBankFunding(g);
            check(action + ": a real closed-balance breach still raises both funding findings",
                    LongPlaytest.findings.containsKey("the window lent beyond eligible collateral after haircuts")
                            && LongPlaytest.findings.containsKey("the equity desk was funded at the window"));
            LongPlaytest.findings.clear();
            LongPlaytest.findings.putAll(previous);
            LongPlaytest.bankFundingMonths = audits;
            LongPlaytest.deskStableBoundMonths = bound;
            cb.setWindowCapacity(b::windowCreditLimit);
            cb.settleWindow(b.windowFunding());
            b.settleForeignFunding(cb.getAdvancesToBank());
            g.awaitSaves();
        }
    }

    /* ===== THE MARGIN CALL (WM1, 2026-11-29)
     *
     * A collateral repriced after the month's last settle cuts the cap under a window already struck. Each of the three causes the
     * batches met, on a city of its own and by the model's own month: the peg's break (ASH4), the dollar debt's revaluation (BPM1)
     * and a rise in the rate (ASH4-A, on the paper the rate's own history reprices). The window is judged against the cap of the
     * settle that struck it, and the shortfall at the settle that calls it; and what was really lent past a settle's cap, or
     * really left uncalled, is flagged as it was.
     */

    /** The share of the collateral the player's dial lets the window lend in these cities, so that the cap and not the request strikes the window. */
    static final double HALF_THE_COLLATERAL = .5;
    /** Of a cap: what a settle lends under it, where the cap falls to (under that loan, or just over it), and what is lent after the fall. */
    static final double SETTLE_LENDS = .5, CAP_FALLS_UNDER_THE_LOAN = .4, CAP_FALLS_TO_JUST_OVER_IT = .52, LENT_AFTER = .05;
    /** The city's paper in the bank's hands at a size where the tolerance hides dollars, and the loan made late there. */
    static final double GREAT_PAPER = 4e12, LATE_LOAN = .25;
    /** The bank's own funds against the bond it holds: the rest of the price is borrowed. */
    static final double OWN_SHARE = .05;
    /** The bond the bank holds: its face in months of the city's output and in times its depositors could fund, so it is the window that funds it; and its coupon. */
    static final double BOND_OUTPUT_MONTHS = 24, BOND_OVER_DEPOSITS = 3, BOND_COUPON = .05;
    /** ...its months, long, so a point on the curve is worth something. */
    static final int BOND_MONTHS = 240;
    /** The dollar debt beside it, a share of it: enough to move the spread, and short of where the spread stops rising. */
    static final double DOLLAR_SHARE = .25;

    /** A small town with a branch standing and the market quiet, played this many months. */
    static Game windowTown(String label, int months) {
        Game g = new Game(GameFiles.scratch(label), CurrencyRegimeCheck.steady());
        silently(() -> {
            g.run();
            g.getEconomyManager().getTaxPolicy().reset();
            g.setCashForTest(Founding.WEALTHY_CASH);
            g.getLandManager().setOwnedSqFt(30_000_000);
            g.buildStack(ForeignCheck.template(g, "House"), 300, true);
            g.buildStack(ForeignCheck.template(g, "Convenience Store"), 6, true);
            g.buildStack(ForeignCheck.template(g, "Industrial Bakery"), 2, true);
            g.buildStack(ForeignCheck.template(g, "Construction Depot"), 4, true);
            g.buildStack(ForeignCheck.template(g, "Coal Power Plant"), 1, true);
            g.buildStack(ForeignCheck.template(g, "Commercial Bank"), 1, true);
            g.getForeignAccounts().quietMarket();
        });
        LongPlaytest.WindowWatch.on(g);
        for (int i = 0; i < months; i++) month(g);
        return g;
    }

    /** A month, its settles alone left on the watch. */
    static void month(Game g) {
        LongPlaytest.WindowWatch watch = LongPlaytest.WindowWatch.of(g);
        if (watch != null) {
            watch.settles.clear();
            watch.advances.clear();
        }
        silently(() -> g.simulateMonths(1));
    }

    /** The bond stood in the bank's hands between two presses, bought with borrowed money but for OWN_SHARE of it, and the player's window limit at half the collateral. */
    static void bankHolds(Game g, LongTermBond bond) {
        Bank b = g.getBank();
        g.getDebtManager().getDebt().add(bond);
        double face = bond.getOustandingPrincipal();
        b.setCash(b.getCash() - face - (b.equity() - OWN_SHARE * face));
        b.rules().set(BankRules.Dial.WINDOW_LIMIT, HALF_THE_COLLATERAL);
    }

    static double bondFace(Game g) {
        return BOND_OUTPUT_MONTHS * g.getEconomyManager().getMonthGdp() + BOND_OVER_DEPOSITS * g.getBank().getDeposits();
    }

    /** The findings this month's funding audit raises, read apart from any other run's, whose own are put back. */
    static java.util.Set<String> auditOf(Game g) { return java.util.Set.copyOf(timesSaid(g).keySet()); }

    /** ...and how many times it raises each. */
    static java.util.Map<String, Integer> timesSaid(Game g) {
        var previous = new java.util.LinkedHashMap<>(LongPlaytest.findings);
        int audits = LongPlaytest.bankFundingMonths, bound = LongPlaytest.deskStableBoundMonths;
        LongPlaytest.findings.clear();
        try {
            LongPlaytest.auditBankFunding(g);
            var times = new java.util.TreeMap<String, Integer>();
            LongPlaytest.findings.forEach((label, finding) -> times.put(label, finding.count));
            return times;
        } finally {
            LongPlaytest.findings.clear();
            LongPlaytest.findings.putAll(previous);
            LongPlaytest.bankFundingMonths = audits;
            LongPlaytest.deskStableBoundMonths = bound;
        }
    }

    /** ...and what the audit said of the same month until WM1: the window against its collateral as the month's end left it, nobody having watched a settle. */
    static java.util.Set<String> auditUntilWm1(Game g) {
        var watch = g.getCentralBank().windowProbeForTest;
        g.getCentralBank().windowProbeForTest = null;
        try { return auditOf(g); } finally { g.getCentralBank().windowProbeForTest = watch; }
    }

    static boolean moneyExact(Game g) {
        MoneyAudit.Result audit = g.getLastMoneyAudit();
        return audit != null && Math.abs(audit.residual) <= MoneyAudit.tolerance(audit.moved());
    }

    static boolean sameBits(double a, double b) { return Double.doubleToLongBits(a) == Double.doubleToLongBits(b); }

    /** A city about to reprice: what makes it happen before the press, whether it did, and the cause alone undone and put back for the cap to be read between. */
    record Repricing(String name, Game city, Runnable cause, java.util.function.BooleanSupplier happened, Runnable undo, Runnable redo) { }

    /** The peg that breaks by its vault, with inflation struck: the curve leaves the tied dial for the rule's path (ASH4's m148). */
    static Repricing pegBreak(String label) {
        Game g = windowTown(label, 3);
        ForeignAccounts fx = g.getForeignAccounts();
        DebtManager dm = g.getDebtManager();
        bankHolds(g, new LongTermBond(bondFace(g), BOND_MONTHS, g.getMonth(), BOND_COUPON));
        silently(() -> g.setCurrencyRegime(ForeignAccounts.Regime.PEG));
        // What the market has read of prices, as a year of them would strike it at the month's top.
        g.settleProbeForTest = after -> { if (!after) dm.strikeExpectations(.20, .10); };
        month(g);
        return new Repricing("the peg's break", g, () -> silently(() -> {
            g.repeg(fx.getShadowRate() * Math.exp(-.5));
            g.sellForeignCurrency(fx.getReservesUsd() * fx.getRate());
        }), () -> fx.brokeThisMonth() && fx.getLastBreakCause() == ForeignAccounts.BreakCause.VAULT && fx.getRegime() == ForeignAccounts.Regime.FLOAT,
                () -> dm.setTiedSource(() -> true),
                () -> dm.setTiedSource(() -> fx.getRegime() == ForeignAccounts.Regime.PEG));
    }

    /** The dollar debt told a weaker D$ after the settle: what the city owes, and so its spread and its curve (BPM1's m286 and m213). */
    static Repricing dollarsRevalued(String label) {
        Game g = windowTown(label, 15);
        ForeignAccounts fx = g.getForeignAccounts();
        DebtManager dm = g.getDebtManager();
        silently(() -> g.setCurrencyRegime(ForeignAccounts.Regime.FLOAT));
        fx.pinRate(1);
        bankHolds(g, new LongTermBond(bondFace(g), BOND_MONTHS, g.getMonth(), BOND_COUPON));
        LongTermBond dollars = new LongTermBond(DOLLAR_SHARE * bondFace(g), BOND_MONTHS, g.getMonth(), BOND_COUPON);
        dollars.foreign = true;
        dollars.setExchangeRate(fx.getRate());
        dm.getDebt().add(dollars);
        month(g);
        double before = fx.getRate(), after = before / .8;
        return new Repricing("the dollar debt's revaluation", g, () -> fx.pinRate(after),
                () -> dm.getForeignPrincipalUsd() > 0 && dm.getExchangeRate() == after,
                () -> dm.revalueForeign(before), () -> dm.revalueForeign(after));
    }

    /** A rate raised at a stroke: the month's point enters the rate's own history at its end, and a callable bond is worth what that history's volatility leaves it. */
    static Repricing rateRise(String label) {
        Game g = windowTown(label, 15);
        DebtManager dm = g.getDebtManager();
        silently(() -> g.setCurrencyRegime(ForeignAccounts.Regime.FLOAT));
        g.getForeignAccounts().pinRate(1);
        bankHolds(g, LongTermBond.callable(bondFace(g), BOND_MONTHS, g.getMonth(), BOND_COUPON, g.getMonth() + 60));
        month(g);
        double[] volatility = {g.rateVolatility()};
        double dial = dm.getPolicyRate();
        return new Repricing("a rise in the rate", g, () -> silently(() -> dm.takeTheDial(dial + .05)),
                () -> dm.getPolicyRate() == dial + .05 && g.rateVolatility() > volatility[0],
                () -> dm.setRateVolatility(() -> volatility[0]), () -> dm.setRateVolatility(g::rateVolatility));
    }

    /** The month of the reprice and the month that calls it, judged; drained, the central bank's reserves are spent before the call but for this share of it. */
    static void repricedThenCalled(Repricing r, double reservesLeft) {
        String name = r.name() + (reservesLeft < 1 ? ", the reserves short" : "");
        Game g = r.city();
        Bank b = g.getBank();
        CentralBank cb = g.getCentralBank();
        LongPlaytest.WindowWatch watch = LongPlaytest.WindowWatch.of(g);
        r.cause().run();
        month(g);
        LongPlaytest.WindowWatch.Settle struck = watch.last();
        double window = cb.getAdvancesToBank(), repriced = b.windowCreditLimit();
        out.printf("   %s, m%d: struck at $%,.6fk under $%,.6fk, the collateral $%,.6fk at the close%n",
                name, g.getMonth(), struck.closed(), struck.cap(), repriced);
        check(name + ": fixture: the month settled three times, the last time at the cap, with nothing owed past it",
                  watch.settles.size() == 3 && window > 0 && struck.closed() == window && struck.cap() == window && struck.deferred() == 0);
        check(name + ": fixture: it happened after that settle, and the window now stands over the cap", r.happened().getAsBoolean()
                && window > repriced + MoneyAudit.CENT);
        r.undo().run();
        double without = b.windowCreditLimit();
        r.redo().run();
        check(name + ": fixture: undone alone, it puts the cap back where the settle read it, to the bit",
                sameBits(without, struck.cap()) && sameBits(b.windowCreditLimit(), repriced));
        check(name + ": the month's money is exact", moneyExact(g));
        check(name + ": until WM1 the audit called it lent past the collateral",
                auditUntilWm1(g).contains(LongPlaytest.WINDOW_LENT_PAST));
        int open = LongPlaytest.windowRepricedMonths;
        check(name + ": judged against its own settle's cap, it was not", auditOf(g).isEmpty());
        check(name + ": ...and the month is counted as closed over the repriced collateral", LongPlaytest.windowRepricedMonths == open + 1);

        if (reservesLeft < 1) cb.chargeAdvances(cb.getReserves() - reservesLeft * (window - repriced));
        month(g);
        LongPlaytest.WindowWatch.Settle call = watch.settles.get(0);
        out.printf("   ...m%d: opened on $%,.6fk under $%,.6fk, repaid $%,.6fk, owed $%,.6fk, reserves left $%,.6fk%n",
                g.getMonth(), call.opened(), call.cap(), call.paid(), call.deferred(), call.reservesLeft());
        check(name + ": fixture: the next month's first settle opens on that window, the collateral still short of it",
                  watch.settles.size() == 3 && call.opened() == window && call.shortfall() > MoneyAudit.CENT && cb.getWindowInterestDue() == 0);
        check(name + ": what it repaid or left owed is the shortfall, to the cent",
                Math.abs(call.paid() + call.deferred() - call.shortfall()) <= MoneyAudit.CENT);
        check(name + ": ...and what it leaves lent fits the new cap", call.window() <= call.cap() + MoneyAudit.CENT);
        check(name + (reservesLeft < 1 ? ": ...the part the reserves could not pay owed, and they are spent" : ": ...all of it met, nothing owed"),
                reservesLeft < 1 ? call.paid() > 0 && call.deferred() > MoneyAudit.CENT && call.reservesLeft() == 0 : call.deferred() == 0);
        check(name + ": the month's money is exact again", moneyExact(g));
        int calls = LongPlaytest.windowCalls, owed = LongPlaytest.windowCallsOwed;
        double called = LongPlaytest.windowCalled, paid = LongPlaytest.windowCallsPaid, left = LongPlaytest.windowCallsLeft;
        double totalShort = watch.settles.stream().filter(s -> s.shortfall() > s.cent()).mapToDouble(s -> s.shortfall()).sum();
        long totalCalls = watch.settles.stream().filter(s -> s.shortfall() > s.cent()).count();
        check(name + ": the audit proves the call and flags nothing", auditOf(g).isEmpty());
        check(name + ": ...and counts it: called, repaid and left owed",
                  LongPlaytest.windowCalls == calls + totalCalls && (LongPlaytest.windowCallsOwed > owed) == (reservesLeft < 1)
                          && Math.abs(LongPlaytest.windowCalled - called - totalShort) <= MoneyAudit.CENT
                        && Math.abs(LongPlaytest.windowCalled - called - (LongPlaytest.windowCallsPaid - paid)
                        - (LongPlaytest.windowCallsLeft - left)) <= MoneyAudit.CENT);
        g.settleProbeForTest = null;
    }

    static void repricedWindowLaw() {
        out.println("--- 3f. the history's later callable reprice: judged at its settle, called at the next ---");
        repricedThenCalled(rateRise("wm1-rate"), 1);
    }

    /** A lender that breaks its own rule: the settle closes as the model has it, and this lands before the watch reads what it closed on. */
    static final class BrokenLender extends LongPlaytest.WindowWatch {
        private final int settle;
        private final Runnable breaks;
        private int closes;

        /** Breaks at the close of this settle of the month, counted from nothing. */
        BrokenLender(Game g, int settle, Runnable breaks) {
            super(g);
            this.settle = settle;
            this.breaks = breaks;
            g.getCentralBank().windowProbeForTest = this;
        }

        @Override public void settle(boolean closed) {
            if (closed && closes++ == settle) breaks.run();
            super.settle(closed);
        }
    }

    /** Lends at the window past every limit: the capacity callback broken, then put back. */
    static void lendPast(Game g, double x) {
        CentralBank cb = g.getCentralBank();
        cb.setWindowCapacity(() -> Double.POSITIVE_INFINITY);
        cb.advanceToBank(x);
        cb.setWindowCapacity(g.getBank()::windowCreditLimit);
    }

    /** ...and settles past them. */
    static void settlePast(Game g, double owed) {
        CentralBank cb = g.getCentralBank();
        cb.setWindowCapacity(() -> Double.POSITIVE_INFINITY);
        cb.settleWindow(owed);
        cb.setWindowCapacity(g.getBank()::windowCreditLimit);
    }

    static void lentPastLaw() throws ReflectiveOperationException {
        out.println("--- 3g. a window lent past its own settle's cap is still flagged ---");
        Game g = windowTown("wm1-lent", 3);
        Bank b = g.getBank();
        CentralBank cb = g.getCentralBank();
        bankHolds(g, new LongTermBond(bondFace(g), BOND_MONTHS, g.getMonth(), BOND_COUPON));
        month(g);
        check("fixture: a sound month's window stands at its cap and the audit says nothing",
                cb.getAdvancesToBank() > 0 && cb.getAdvancesToBank() == b.windowCreditLimit() && auditOf(g).isEmpty());
        double cap = b.windowCreditLimit();
        settlePast(g, cap + .5 * MoneyAudit.CENT);
        check("half a cent past its cap is inside the cent", auditOf(g).isEmpty());
        settlePast(g, cap + 2 * MoneyAudit.CENT);
        check("two cents past it is a finding, said once", timesSaid(g).getOrDefault(LongPlaytest.WINDOW_LENT_PAST, 0) == 1);
        settlePast(g, cap + 100);
        b.rules().set(BankRules.Dial.WINDOW_LIMIT, 1);
        check("fixture: the collateral has since come to cover the window, and until WM1 the audit let it by",
                cb.getAdvancesToBank() < b.windowCreditLimit() && !auditUntilWm1(g).contains(LongPlaytest.WINDOW_LENT_PAST));
        check("a window lent past its own settle's cap is a finding though the month's end covers it",
                auditOf(g).contains(LongPlaytest.WINDOW_LENT_PAST));
        b.rules().set(BankRules.Dial.WINDOW_LIMIT, HALF_THE_COLLATERAL);
        cb.settleWindow(b.windowFunding());
        check("fixture: settled back inside it, nothing is said", auditOf(g).isEmpty());
        cb.settleWindow(b.windowFunding());
        lendPast(g, 100);
        check("lent after the settle is lent past its cap too, said once", timesSaid(g).getOrDefault(LongPlaytest.WINDOW_LENT_PAST, 0) == 1);
        cb.settleWindow(b.windowFunding());

        lentIntoAFall(g);
        new BrokenLender(g, 2, () -> lendPast(g, 100));
        month(g);
        check("a real month whose last settle lends $100k past its cap: the money is exact, so only this audit can see it", moneyExact(g));
        check("...and it is a finding", auditOf(g).contains(LongPlaytest.WINDOW_LENT_PAST));
        lentAtScale(g);
    }

    /**
     * REV-WM1: a settle that leaves headroom under its own cap is no cover for what is lent after the collateral has fallen. The settle
     * lends SETTLE_LENDS of a cap; the cap falls under that loan, or to just over it; LENT_AFTER of it is lent past the fallen cap.
     */
    static void lentIntoAFall(Game g) throws ReflectiveOperationException {
        Bank b = g.getBank();
        CentralBank cb = g.getCentralBank();
        BankRules.Dial limit = BankRules.Dial.WINDOW_LIMIT;
        double cap = b.windowCreditLimit(), lent = SETTLE_LENDS * cap;
        for (double falls : new double[]{CAP_FALLS_UNDER_THE_LOAN, CAP_FALLS_TO_JUST_OVER_IT}) {
            String of = falls == CAP_FALLS_UNDER_THE_LOAN ? "fallen under the loan: " : "fallen to just over the loan: ";
            cb.settleWindow(lent);
            b.rules().set(limit, HALF_THE_COLLATERAL * falls);
            check(of + "fixture: the settle left headroom and the cap has fallen since",
                    cb.getAdvancesToBank() == lent && lent < cap && b.windowCreditLimit() < cap);
            check(of + "what stood under the settle's cap is not lending", !auditOf(g).contains(LongPlaytest.WINDOW_LENT_PAST));
            b.rules().set(limit, HALF_THE_COLLATERAL);
            cb.settleWindow(lent);
            b.rules().set(limit, HALF_THE_COLLATERAL * falls);
            lendPast(g, LENT_AFTER * cap);
            check(of + "fixture: lent since, inside the settle's cap and past the fallen one, and main's audit says so",
                    cb.getAdvancesToBank() < cap && cb.getAdvancesToBank() > b.windowCreditLimit() + MoneyAudit.CENT
                            && auditUntilWm1(g).contains(LongPlaytest.WINDOW_LENT_PAST));
            check(of + "it is a finding though the settle's own cap covers it", auditOf(g).contains(LongPlaytest.WINDOW_LENT_PAST));
            b.rules().set(limit, HALF_THE_COLLATERAL);
            cb.settleWindow(lent);
            auditOf(g);
        }

        // ...and lent under the fallen cap and repaid at once: the window ends where the settle left it, over the collateral it was lent past.
        cb.settleWindow(lent);
        b.rules().set(limit, HALF_THE_COLLATERAL * CAP_FALLS_UNDER_THE_LOAN);
        lendPast(g, LENT_AFTER * cap);
        cb.repayFromBank(LENT_AFTER * cap);
        check("lent and repaid after the settle: fixture: the window stands where the settle left it",
                Math.abs(cb.getAdvancesToBank() - lent) < MoneyAudit.CENT);
        check("lent and repaid after the settle: it is a finding", auditOf(g).contains(LongPlaytest.WINDOW_LENT_PAST));
        b.rules().set(limit, HALF_THE_COLLATERAL);
        cb.settleWindow(lent);
        auditOf(g);

        // ...and an advance before the next settle, the cap already fallen, which that settle takes back as it would take a fall's shortfall.
        cb.settleWindow(lent);
        b.rules().set(limit, HALF_THE_COLLATERAL * CAP_FALLS_UNDER_THE_LOAN);
        lendPast(g, LENT_AFTER * cap);
        cb.settleWindow(lent);
        check("lent before the settle that takes it back: fixture: the month's end is inside the cap, so main's audit let it by",
                cb.getAdvancesToBank() <= b.windowCreditLimit() + MoneyAudit.CENT && !auditUntilWm1(g).contains(LongPlaytest.WINDOW_LENT_PAST));
        check("lent before the settle that takes it back: it is a finding", auditOf(g).contains(LongPlaytest.WINDOW_LENT_PAST));
        b.rules().set(limit, HALF_THE_COLLATERAL);
        cb.settleWindow(lent);
        auditOf(g);

        // The controls: the same advance by the model's own lender, inside the cap of its moment, says nothing wherever the cap goes after.
        cb.settleWindow(lent);
        check("lent before the fall: fixture: the advance is lent in full, inside its cap, and says nothing",
                cb.advanceToBank(LENT_AFTER * cap) == LENT_AFTER * cap && cb.getAdvancesToBank() < b.windowCreditLimit() && auditOf(g).isEmpty());
        cb.settleWindow(lent);
        auditOf(g);
        cb.advanceToBank(LENT_AFTER * cap);
        b.rules().set(limit, HALF_THE_COLLATERAL * CAP_FALLS_UNDER_THE_LOAN);
        check("lent before the fall: fixture: the next settle opens on it past the fallen cap",
                cb.getAdvancesToBank() > b.windowCreditLimit() + MoneyAudit.CENT);
        cb.settleWindow(lent);
        check("lent before the fall, called by the settle after it: nothing is said", auditOf(g).isEmpty());
        b.rules().set(limit, HALF_THE_COLLATERAL);
        cb.settleWindow(lent);
        cb.advanceToBank(LENT_AFTER * cap);
        b.rules().set(limit, HALF_THE_COLLATERAL * CAP_FALLS_UNDER_THE_LOAN);
        check("lent before the fall, after the last settle: fixture: main's audit says so", auditUntilWm1(g).contains(LongPlaytest.WINDOW_LENT_PAST));
        check("lent before the fall, after the last settle: nothing is said", auditOf(g).isEmpty());
        cb.settleWindow(lent);
        b.rules().set(limit, HALF_THE_COLLATERAL);
        cb.advanceToBank(LENT_AFTER * cap);
        check("lent into a cap risen past its settle's: fixture: past that one, inside its own",
                cb.getAdvancesToBank() > LongPlaytest.WindowWatch.of(g).last().cap() + MoneyAudit.CENT && cb.getAdvancesToBank() < b.windowCreditLimit());
        check("lent into a cap risen past its settle's: nothing is said", auditOf(g).isEmpty());
        cb.settleWindow(lent);
        auditOf(g);

        // ...and the tranche that grows with no advance: what a settle left owed past its call, counted as funded again.
        java.lang.reflect.Field deferred = CentralBank.class.getDeclaredField("windowDeferred"), reserves = CentralBank.class.getDeclaredField("reserves");
        deferred.setAccessible(true);
        reserves.setAccessible(true);
        cb.settleWindow(lent);
        auditOf(g);
        double books = reserves.getDouble(cb);
        reserves.setDouble(cb, 0);
        cb.settleWindow(SETTLE_LENDS * lent);
        check("the deferred tranche: fixture: the reserves short, the settle left it owed and the audit says nothing",
                cb.getWindowDeferred() > MoneyAudit.CENT && auditOf(g).isEmpty());
        cb.settleWindow(SETTLE_LENDS * lent);
        b.rules().set(limit, HALF_THE_COLLATERAL * CAP_FALLS_UNDER_THE_LOAN);
        check("the deferred tranche: ...and nothing when the cap falls under it", auditOf(g).isEmpty());
        b.rules().set(limit, HALF_THE_COLLATERAL);
        cb.settleWindow(SETTLE_LENDS * lent);
        b.rules().set(limit, HALF_THE_COLLATERAL * CAP_FALLS_UNDER_THE_LOAN);
        deferred.setDouble(cb, 0);
        check("the deferred tranche: fixture: counted as funded, it stands inside the settle's cap and past the fallen one, and main's audit says so",
                lent < cap && lent > b.windowCreditLimit() + MoneyAudit.CENT && auditUntilWm1(g).contains(LongPlaytest.WINDOW_LENT_PAST));
        check("the deferred tranche: it is a finding though the settle's own cap covers it", auditOf(g).contains(LongPlaytest.WINDOW_LENT_PAST));
        reserves.setDouble(cb, books);
        b.rules().set(limit, HALF_THE_COLLATERAL);
        cb.settleWindow(b.windowFunding());
        auditOf(g);
    }

    /**
     * REV-WM1: in a city so large that MoneyAudit.tolerance() hides dollars, a loan of LATE_LOAN past a fallen cap is still lending past
     * it: posted as an advance, counted as funded out of what was owed, or written up with no line at all, repaid or not.
     */
    static void lentAtScale(Game g) throws ReflectiveOperationException {
        LongPlaytest.WindowWatch.on(g);
        Bank b = g.getBank();
        CentralBank cb = g.getCentralBank();
        BankRules.Dial limit = BankRules.Dial.WINDOW_LIMIT;
        b.rules().set(limit, HALF_THE_COLLATERAL);
        b.setGovernmentCollateral(() -> GREAT_PAPER);
        double cap = b.windowCreditLimit(), lent = SETTLE_LENDS * cap;
        java.lang.reflect.Field held = CentralBank.class.getDeclaredField("advancesToBank"), deferred = CentralBank.class.getDeclaredField("windowDeferred"),
                reserves = CentralBank.class.getDeclaredField("reserves");
        for (java.lang.reflect.Field f : new java.lang.reflect.Field[]{held, deferred, reserves}) f.setAccessible(true);
        cb.settleWindow(lent);
        auditOf(g);
        out.printf("   at scale: lent $%,.0fk under $%,.0fk, the tolerance at that size $%,.4fk, the late loan $%,.4fk%n",
                lent, cap, MoneyAudit.tolerance(lent), LATE_LOAN);
        check("at scale: fixture: the late loan is over a cent and inside the tolerance of the window it joins",
                cb.getAdvancesToBank() == lent && LATE_LOAN > 2 * MoneyAudit.CENT && LATE_LOAN < MoneyAudit.tolerance(lent) / 2);
        for (String how : new String[]{"nothing lent", "lent before the fall", "an advance", "an advance, then repaid", "owed, then counted as funded",
                "written up", "written up, then repaid"}) {
            boolean breach = !how.startsWith("nothing") && !how.startsWith("lent"), owed = how.startsWith("owed"), repaid = how.endsWith("repaid");
            b.rules().set(limit, HALF_THE_COLLATERAL);
            cb.settleWindow(lent);
            auditOf(g);
            double books = reserves.getDouble(cb);
            if (owed) {
                cb.settleWindow(lent + LATE_LOAN);
                reserves.setDouble(cb, 0);
            }
            cb.settleWindow(lent);
            if (how.startsWith("lent")) cb.advanceToBank(LATE_LOAN);
            b.rules().set(limit, HALF_THE_COLLATERAL * CAP_FALLS_UNDER_THE_LOAN);
            if (how.startsWith("an ")) lendPast(g, LATE_LOAN);
            if (how.startsWith("written")) held.setDouble(cb, lent + LATE_LOAN);
            if (owed) deferred.setDouble(cb, 0);
            if (repaid) cb.repayFromBank(LATE_LOAN);
            boolean stands = !how.startsWith("nothing") && !repaid;
            check("at scale, " + how + ": fixture: " + (stands ? "the late loan stands past" : "the window is as its settle left it, past")
                            + " the fallen cap, and main's audit says so",
                    Math.abs(cb.getAdvancesToBank() - lent - (stands ? LATE_LOAN : 0)) < MoneyAudit.CENT
                            && cb.getWindowDeferred() == 0 && auditUntilWm1(g).contains(LongPlaytest.WINDOW_LENT_PAST));
            check("at scale, " + how + ": " + (breach ? "it is a finding" : "it is no finding"),
                    auditOf(g).contains(LongPlaytest.WINDOW_LENT_PAST) == breach);
            if (owed) reserves.setDouble(cb, books);
        }
    }

    static void callMissedLaw() throws ReflectiveOperationException {
        out.println("--- 3h. a shortfall the next settle neither meets nor owes is still flagged ---");
        java.lang.reflect.Field deferred = CentralBank.class.getDeclaredField("windowDeferred");
        deferred.setAccessible(true);
        for (String broken : new String[]{"lent straight back", "put off with the reserves there", "written off between the months"}) {
            // WM2 now pays the peg's shortfall before this hook. The history's
            // callable reprice still leaves a real claim for the next settle;
            // cause that claim, retaining every missed-call/write-off assertion.
            Repricing r = rateRise("wm1-missed-" + broken.substring(0, 4).trim());
            Game g = r.city();
            CentralBank cb = g.getCentralBank();
            r.cause().run();
            month(g);
            double window = cb.getAdvancesToBank(), short_ = window - g.getBank().windowCreditLimit();
            check(broken + ": fixture: the collateral fell under the window, and the month itself is sound",
                    r.happened().getAsBoolean() && short_ > MoneyAudit.CENT && auditOf(g).isEmpty());
            String finding;
            if (broken.startsWith("written")) {
                double[] books = cb.toSaveArray();
                books[0] -= short_;
                cb.restore(books);
                finding = LongPlaytest.WINDOW_WRITTEN_OFF;
            } else {
                boolean putOff = broken.startsWith("put");
                new BrokenLender(g, 0, () -> {
                    double back = window - cb.getAdvancesToBank();
                    lendPast(g, back);
                    try { if (putOff) deferred.setDouble(cb, back); } catch (IllegalAccessException e) { throw new IllegalStateException(e); }
                });
                finding = putOff ? LongPlaytest.WINDOW_CALL_SPARED : LongPlaytest.WINDOW_CALL_MISSED;
            }
            month(g);
            LongPlaytest.WindowWatch.Settle call = LongPlaytest.WindowWatch.of(g).settles.get(0);
            out.printf("   %s: opened on $%,.6fk under $%,.6fk, closed on $%,.6fk, owed $%,.6fk%n",
                    broken, call.opened(), call.cap(), call.closed(), call.deferred());
            check(broken + ": fixture: the settle that should have called it did not bring it down by what it was short of",
                    call.paid() < short_ - MoneyAudit.CENT);
            check(broken + ": the month's money is exact and its end is inside the cap: until WM1 the audit let it by",
                    moneyExact(g) && !auditUntilWm1(g).contains(LongPlaytest.WINDOW_LENT_PAST));
            check(broken + ": it is a finding", auditOf(g).equals(java.util.Set.of(finding)));
            g.settleProbeForTest = null;
        }
        // ...and the same month's: the shortfall dropped after its last settle instead of left for the next one to call.
        Repricing r = rateRise("wm1-missed-late");
        CentralBank cb = r.city().getCentralBank();
        r.cause().run();
        month(r.city());
        double[] books = cb.toSaveArray();
        books[0] = r.city().getBank().windowCreditLimit();
        check("written off after the settle: fixture: the collateral fell under the window", r.happened().getAsBoolean()
                && cb.getAdvancesToBank() > books[0] + MoneyAudit.CENT);
        cb.restore(books);
        check("written off after the settle: the window's end is inside the cap: until WM1 the audit let it by",
                !auditUntilWm1(r.city()).contains(LongPlaytest.WINDOW_LENT_PAST));
        check("written off after the settle: it is a finding", auditOf(r.city()).equals(java.util.Set.of(LongPlaytest.WINDOW_WRITTEN_OFF)));
        r.city().settleProbeForTest = null;
    }

    /** Reads the audit the currency consumed, at the opening of the third settle. */
    static final class SameMonthWatch extends LongPlaytest.WindowWatch {
        final Game city;
        MoneyAudit.Result beforeCall;
        MoneyAudit.Households householdsBeforeCall;
        int opened;

        SameMonthWatch(Game city) { super(city); this.city = city; }

        @Override public void settle(boolean closed) {
            if (!closed && ++opened == 3) {
                beforeCall = city.getLastMoneyAudit();
                householdsBeforeCall = city.getLastHouseholdsAudit();
            }
            super.settle(closed);
        }
    }

    /** Every foreign component, including both gross sides: net equality cannot hide a new edge flow. */
    static double[] cityEdge(MoneyAudit.Result a) {
        return new double[] { a.tradeIn, a.tradeOut, a.incomeIn, a.incomeOut, a.financialIn, a.financialOut,
                a.valuationIn, a.valuationOut, a.reserveIn, a.reserveOut, a.tradeBalance(), a.incomeBalance(),
                a.currentAccount(), a.financialAccount(), a.valuationChange(), a.foreignBalance(),
                a.foreignIn(), a.foreignOut(), a.reserveChange() };
    }

    static boolean sameHouseholds(MoneyAudit.Households a, MoneyAudit.Households b) {
        return a.month == b.month && a.detail.equals(b.detail) && a.figures.equals(b.figures)
                && java.util.Arrays.equals(new double[]{a.before, a.after, a.toHouseholds, a.fromHouseholds, a.own, a.residual},
                        new double[]{b.before, b.after, b.toHouseholds, b.fromHouseholds, b.own, b.residual});
    }

    /** A genuine rescue with foreign owners makes clearing between strikes observable. */
    static void resolutionAcrossStrikes() {
        Game g = windowTown("wm2-resolution-strikes", 3);
        Bank b = g.getBank();
        Equity shares = g.getEquity();
        double quote = g.getExchange().price(Equity.BANK);
        if (shares.getForeignShares(Equity.BANK) == 0) {
            double raised = shares.offer(Equity.BANK, Math.max(1, b.equity() * .1), Math.max(0, b.equity()),
                    null, DebtManager.WORLD_BASE_RATE, quote);
            b.injectCapital(0, raised);
            check("WM2 wipe fixture: a founding offer financed actual foreign shares", raised > 0);
        }
        double wiped = shares.getForeignShares(Equity.BANK) * quote;
        check("WM2 wipe fixture: foreign owners hold shares at a positive quote", wiped > 0);
        b.setCash(b.getCash() - b.equity() - 1);
        check("WM2 wipe fixture: a real loss makes the bank resolvable", g.canResolveBank());
        silently(g::resolveBank);
        check("WM2 wipe fixture: the rescue actually wipes that foreign value",
                sameBits(g.getOwnersWipedAbroadThisMonth(), wiped) && shares.getForeignShares(Equity.BANK) == 0);
        SameMonthWatch watch = new SameMonthWatch(g);
        g.getCentralBank().windowProbeForTest = watch;
        month(g);
        var after = g.getLastMoneyAudit();
        check("WM2: both strikes retain the rescue's gross valuation and no-cash counterpart",
                watch.beforeCall != null
                        && sameBits(watch.beforeCall.figure("+ bank OwnersWipedAbroad"), wiped)
                        && sameBits(after.figure("+ bank OwnersWipedAbroad"), wiped)
                        && sameBits(after.figure("- bank OwnersWipedAbroad (no cash)"), wiped)
                        && java.util.Arrays.equals(cityEdge(watch.beforeCall), cityEdge(after)));
        check("WM2: the rescue month conserves money and clears its wipe only after both strikes",
                moneyExact(g) && g.getOwnersWipedAbroadThisMonth() == 0);
        month(g);
        check("WM2: the following month does not declare the wipe again",
                g.getLastMoneyAudit().figure("+ bank OwnersWipedAbroad") == 0 && moneyExact(g));
    }

    /** The fall is caused by the same WM1 fixtures; no cap or collateral is mocked. */
    static void sameMonthRepriced(Repricing r, boolean shortReserves) {
        Game g = r.city();
        CentralBank cb = g.getCentralBank();
        Bank b = g.getBank();
        SameMonthWatch watch = new SameMonthWatch(g);
        cb.windowProbeForTest = watch;
        // Spend reserves between presses, as WM1's owed-call fixture did.
        // The next month opens on this genuine shortage, without an unbooked
        // reserve mutation between its two audit strikes.
        if (shortReserves) cb.chargeAdvances(cb.getReserves() - .1 * cb.getAdvancesToBank());
        r.cause().run();
        long began = System.nanoTime();
        month(g);
        double seconds = (System.nanoTime() - began) / 1e9;
        int fell = g.getMonth();
        double held = cb.getAdvancesToBank(), cap = b.windowCreditLimit();
        String name = r.name() + (shortReserves ? ", reserves short" : "");
        out.printf("   %s, m%d: %d settles, held %.12f, cap %.12f, deferred %.12f; month %.6fs%n",
                name, fell, watch.settles.size(), held, cap, cb.getWindowDeferred(), seconds);
        check(name + ": fixture: the foreign reprice happened in this month", r.happened().getAsBoolean());
        check("WM2: the reprice has a third settle in the same month", watch.settles.size() == 3);
        check("WM2: the month's funded window fits its repriced collateral",
                held - cb.getWindowDeferred() <= cap + MoneyAudit.CENT);
        if (watch.settles.size() == 3) {
            var struck = watch.settles.get(1);
            var call = watch.last();
            out.printf("   called in m%d: opened %.12f, cap %.12f, repaid %.12f, owed %.12f%n",
                    fell, call.opened(), call.cap(), call.paid(), call.deferred());
            check(name + ": fixture: the second settle lent at its cap, before this fall",
                    struck.closed() > 0 && sameBits(struck.closed(), struck.cap()) && struck.deferred() == 0
                            && call.shortfall() > MoneyAudit.CENT);
            r.undo().run();
            double without = b.windowCreditLimit();
            r.redo().run();
            check(name + ": undone alone, the cause restores the earlier cap to the bit",
                    sameBits(without, struck.cap()) && sameBits(b.windowCreditLimit(), cap));
            check(name + ": the same-month shortfall is met or owed to the cent",
                    Math.abs(call.paid() + call.deferred() - call.shortfall()) <= MoneyAudit.CENT);
            check(name + ": reserves pay what they can, and the remainder stays owed",
                    shortReserves ? call.paid() > 0 && call.deferred() > MoneyAudit.CENT && call.reservesLeft() == 0
                            : call.paid() > 0 && call.deferred() == 0);
            MoneyAudit.Result after = g.getLastMoneyAudit();
            check(name + ": the second strike crosses no city edge, every gross and net figure to the bit",
                    watch.beforeCall != null && java.util.Arrays.equals(cityEdge(watch.beforeCall), cityEdge(after)));
            check(name + ": the second strike records the repayment as domestic money destroyed",
                    watch.beforeCall != after && Math.abs(after.moneyOut - watch.beforeCall.moneyOut - call.paid()) <= MoneyAudit.CENT
                            && sameBits(after.moneyIn, watch.beforeCall.moneyIn));
            check(name + ": households' two sides are unchanged to the bit",
                    sameBits(after.toHouseholds, watch.beforeCall.toHouseholds)
                            && sameBits(after.fromHouseholds, watch.beforeCall.fromHouseholds)
                            && sameHouseholds(g.getLastHouseholdsAudit(), watch.householdsBeforeCall));
            check(name + ": money, bank and central bank conserve to the cent",
                    Math.abs(after.residual) <= MoneyAudit.CENT && Math.abs(b.sheetResidual()) <= MoneyAudit.CENT
                            && Math.abs(cb.totalAssets() - cb.totalLiabilities() - cb.sheet(CentralBank.Sheet.EQUITY)) <= MoneyAudit.CENT);
            check(name + ": every observed settle is lawful", auditOf(g).isEmpty());
        }
        month(g);
        var next = watch.settles.get(0);
        out.printf("   m%d: next opening %.12f, cap %.12f, repaid %.12f, owed %.12f%n",
                g.getMonth(), next.opened(), next.cap(), next.paid(), next.deferred());
        check("WM2: the next month opens on the window this month's call left",
                sameBits(next.opened(), held));
        check(name + ": both months' money is exact", moneyExact(g));
        g.settleProbeForTest = null;
    }

    static void sameMonthCallLaw() {
        out.println("--- 3i. the same-month margin call (WM2) ---");
        sameMonthRepriced(pegBreak("wm2-same-month"), false);
        sameMonthRepriced(pegBreak("wm2-same-month-owed"), true);
        sameMonthRepriced(dollarsRevalued("wm2-same-month-dollars"), false);
        resolutionAcrossStrikes();
    }

    public static void main(String[] args) throws Exception {
        out.println("--- 1. the window lends only against haircutted collateral ---");
        Bank b = new Bank();
        b.refresh(1, 100, 0, 1_000, 200, 50);
        b.injectCapital(1_000);
        b.setCash(-2_000);
        CentralBank cb = new CentralBank();
        cb.setWindowCapacity(b::windowFunding);
        double collateral = b.windowCollateral();
        check("the published loan and government margins determine lending value",
                Math.abs(collateral - (1_000 * .70 + 50 * .15 + 200 * .95)) < 1e-12);
        b.setGovernmentCollateral(() -> 100);
        check("government collateral follows market value instead of its carried face",
                Math.abs(b.windowCollateral() - (1_000 * .70 + 50 * .15 + 100 * .95)) < 1e-12);
        b.setGovernmentCollateral(null);
        cb.advanceToBank(collateral * 10);
        check("even a direct advance cannot exceed the collateral", cb.getAdvancesToBank() <= collateral);
        check("a further advance has no room", cb.advanceToBank(1) == 0);
        b.setCash(1);
        cb.settleWindow(1_000);
        check("a repaid shortfall destroys the whole advance", cb.getAdvancesToBank() == 0);
        int[] collateralReads = {0};
        b.setGovernmentCollateral(() -> { collateralReads[0]++; return 100; });
        check("a zero request does not price collateral it cannot borrow against",
                b.windowFunding() == 0 && collateralReads[0] == 0);
        b.setCash(-2_000);
        check("a positive request still prices and obeys eligible collateral",
                b.windowFunding() > 0 && collateralReads[0] == 1
                        && b.windowFunding() <= b.windowCollateral());
        b.setGovernmentCollateral(null);

        out.println("--- 2. the equity desk has a stable cash budget ---");
        b.setCash(-1_700);   // BFW1: solvent, so foreign lenders still fund its desk (an insolvent one's they refuse: WholesaleFundingCheck 3)
        double before = b.windowCollateral();
        b.markSecurities(600);
        check("equity adds no eligible collateral", b.windowCollateral() == before);
        int[] capacityReads = {0};
        cb.setWindowCapacity(() -> { capacityReads[0]++; return b.windowFunding(); });
        double claimBefore = cb.getAdvancesToBank(), issuedBefore = cb.getIssued();
        cb.settleWindow(b.wholesaleFunding());
        check("a settlement reads its collateral capacity once and lends inside it",
                capacityReads[0] == 1 && cb.getAdvancesToBank() > claimBefore
                        && cb.getAdvancesToBank() <= b.windowFunding());
        check("the capped advance issues exactly its actual principal",
                Math.abs((cb.getIssued() - issuedBefore)
                        - (cb.getAdvancesToBank() - claimBefore)) <= MoneyAudit.CENT);
        b.settleForeignFunding(cb.getAdvancesToBank());
        check("the desk's whole unsupported inventory is funded abroad",
                b.getForeignWholesale() >= Math.min(b.wholesaleFunding(), b.getSecurities()));
        check("the window is still inside the collateral after refinancing", cb.getAdvancesToBank() <= b.windowCollateral());
        check("capital without stable cash cannot buy shares", b.deskCanCarry(600, 1, 1) == 0);
        b.setCash(-50);
        double room = b.stableDeskRoom();
        check("core deposits cause a positive but finite desk cash budget", room > 0);
        check("the capital rule also respects that cash budget", b.deskCanCarry(600, 1, 1) <= room);
        b.deskPays(room);
        check("one fill spends the budget for every later name", b.stableDeskRoom() == 0);
        b.receiveHotMoney(1_000);
        b.setForeignDeposits(1_000);
        check("hot money cannot replenish the stable desk budget", b.stableDeskRoom() == 0);

        out.println("--- 3. tighter saved rules constrain their own credit door ---");
        Bank capital = new Bank();
        capital.refresh(1, 100_000, 0, 20_000, 0, 0);
        capital.injectCapital(10_000);
        double capacity = capital.capacity();
        double insuredTarget = capital.leverageTarget();
        capital.rules().set(BankRules.Dial.CAPITAL_MINIMUM, .16);
        check("a higher capital minimum supports less credit", capital.capacity() < capacity);
        check("raising risk capital does not relax the insured-loan leverage target", capital.leverageTarget() >= insuredTarget);
        // A looser risk rule leaves the independent leverage floor in force,
        // both before L8 and with its conservation buffer. The old scaling
        // put the target below this 2.7%-capitalised insured mortgage bank.
        for (boolean conservation : new boolean[]{false, true}) {
            Bank loosened = new Bank();
            loosened.refresh(1, 100_000, 0, 100_000, 0, 0);
            loosened.setWeightedBook(0, 0, 0);
            loosened.setMortgageBook(100_000, 0);
            loosened.setCash(-97_300);
            loosened.hearCapitalRule(conservation);
            loosened.rules().set(BankRules.Dial.CAPITAL_MINIMUM, .04);
            check("a 4% risk minimum preserves the leverage target and top (buffer " + conservation + ")",
                    loosened.leverageTarget() >= loosened.leverageMinimum()
                            && loosened.leverageTop() > loosened.leverageTarget());
            check("a 4% risk minimum cannot grow an insured bank below the leverage floor (buffer " + conservation + ")",
                    loosened.leverageRatio() > 0 && loosened.leverageRatio() < loosened.leverageMinimum()
                            && loosened.lendingGrowthLimit() == 0 && loosened.projectLeverageHeadroom() == 0);
            check("insured credit still carries at least the leverage minimum (buffer " + conservation + ")",
                    loosened.capitalPerDollar(Bank.RISK_INSURED_MORTGAGE) >= loosened.leverageMinimum());
        }
        Bank concentrated = new Bank();
        concentrated.refresh(1, 100_000, 0, 20_000, 0, 0);
        concentrated.setConcentration(java.util.Map.of(Sectors.RETAIL, new Bank.Exposure(20_000, .04, .45)));
        double addOn = concentrated.getConcentrationAddOn(), minimum = concentrated.minimumEquity();
        concentrated.rules().set(BankRules.Dial.CAPITAL_MINIMUM, .16);
        check("a capital change reprices concentration weight at once, preserving its absolute add-on",
                addOn > 0 && Math.abs(concentrated.getConcentrationWeighted() * .16 - addOn) < 1e-10);
        check("concentration does not let a tighter capital rule reduce required equity",
                concentrated.minimumEquity() > minimum);
        capital.rules().reset();
        double leverage = capital.leverageHeadroom();
        capital.rules().set(BankRules.Dial.LEVERAGE_MINIMUM, .06);
        check("a higher leverage floor leaves less exposure room", capital.leverageHeadroom() < leverage);
        capital.rules().reset();
        double target = capital.targetEquity();
        capital.rules().set(BankRules.Dial.COUNTERCYCLICAL, .025);
        check("the countercyclical buffer requires more retained capital", capital.targetEquity() > target);
        capital.rules().reset();
        double funding = capital.fundingLimit();
        capital.rules().set(BankRules.Dial.RESERVE_REQUIREMENT, .20);
        check("reserves withhold deposits from lending", capital.fundingLimit() < funding);
        capital.rules().reset();
        Bank spread = new Bank();
        spread.refresh(1, 10_000, 0, 100_000, 0, 0);
        spread.injectCapital(20_000);
        spread.setCash(-70_000);
        spread.setForeignFundingRate(.07);
        spread.fundToCover(.05);
        spread.closeMonth();
        double prime = spread.prime(.05);
        spread.rules().set(BankRules.Dial.WINDOW_SPREAD, .025);
        check("a higher window spread raises the cost of genuinely window-funded credit",
                spread.windowFunding() > 0 && spread.prime(.05) > prime);
        capital.rules().reset();
        capital.setCash(-200_000);
        double window = capital.windowFunding();
        capital.rules().set(BankRules.Dial.WINDOW_LIMIT, 0);
        check("closing the window removes secured credit without changing collateral",
                window > 0 && capital.windowFunding() == 0 && capital.windowCollateral() > 0);
        BusinessDebtManager business = new BusinessDebtManager();
        business.setAssets(Sectors.RETAIL, 1_000);
        double businessRoom = business.borrowingRoom(Sectors.RETAIL);
        business.rules().set(BankRules.Dial.BUSINESS_LTA, .45);
        check("a tighter business loan-to-assets rule leaves less credit and exposure",
                business.borrowingRoom(Sectors.RETAIL) < businessRoom && businessRoom > 0);
        BankRules mortgage = new BankRules();
        long normal = Mortgage.decide(1, n -> n * 100, 20, 2, .05, n -> 1, mortgage).quantity();
        mortgage.set(BankRules.Dial.MORTGAGE_LTC, .70);
        check("a tighter loan-to-cost cap refuses the insufficient down payment",
                normal == 1 && Mortgage.decide(1, n -> n * 100, 20, 2, .05, n -> 1, mortgage).quantity() == 0);
        mortgage.reset();
        mortgage.set(BankRules.Dial.MORTGAGE_DTI, 2);
        check("a tighter debt-to-income rule refuses excess debt against rent",
                Mortgage.decide(1, n -> n * 100, 20, 2, .05, n -> 1, mortgage).quantity() == 0);
        mortgage.reset();
        java.util.function.LongToDoubleFunction rentRoll = n -> n == 1 ? 2 : 1;
        check("the typed rent-roll path grants a mortgage under the default rules",
                Mortgage.decide(1, n -> n * 100, 20, rentRoll, .05, n -> 1, mortgage).quantity() == normal);
        mortgage.set(BankRules.Dial.MORTGAGE_LTC, .70);
        check("the typed rent-roll path applies the saved down-payment cap",
                Mortgage.decide(1, n -> n * 100, 20, rentRoll, .05, n -> 1, mortgage).quantity() == 0);
        mortgage.reset();
        mortgage.set(BankRules.Dial.MORTGAGE_DTI, 2);
        check("the typed rent-roll path applies the saved income cap",
                Mortgage.decide(1, n -> n * 100, 20, rentRoll, .05, n -> 1, mortgage).quantity() == 0);

        DebtManager quotes = new DebtManager();
        quotes.setPolicyRate(.15);
        double localQuote = quotes.localWholesaleRate(Bank.WHOLESALE_TERM_MONTHS);
        check("foreign local-money term funding cannot use a cheap USD short rate",
                localQuote >= quotes.getPolicyRate() && localQuote > quotes.foreignRate());

        DebtManager collateralBook = new DebtManager();
        collateralBook.getDebt().add(new ShortTermTBill(100, 3, 0));
        collateralBook.getDebt().add(new LongTermBond(200, 48, 0, .06));
        collateralBook.getDebt().add(LongTermBond.callable(300, 60, 0, .07, 24));
        collateralBook.getDebt().add(new LongTermBond(400, 24, 0, .04, true));
        collateralBook.getDebt().get(1).householdPrincipal = 80;
        for (double rate : new double[]{.01, .05, .15}) {
            collateralBook.setPolicyRate(rate);
            double separate = 0;
            for (Debt paper : collateralBook.getDebt()) {
                double face = paper.getOustandingPrincipal(), held = paper.bankPrincipal();
                if (face > 0 && held > 0)
                    separate += Math.max(0, collateralBook.marketValue(paper)) * Math.min(1, held / face);
            }
            check("one-read collateral curve keeps each paper's price to the bit at " + rate,
                    separate > 0 && Double.doubleToLongBits(separate)
                            == Double.doubleToLongBits(collateralBook.bankCollateralValue()));
        }

        rolloverLaw();
        windowInterestLaw();
        windowArrearsLaw();
        int resolutionFails = CentralBankCheck.fails;
        CentralBankCheck.out = out;
        CentralBankCheck.resolutionWindowLaw();
        check("the exact central-bank resolution case enforces Game's raw collateral ceiling", CentralBankCheck.fails == resolutionFails);
        interestCollateralLaw();
        repricedWindowLaw();
        sameMonthCallLaw();
        lentPastLaw();
        callMissedLaw();
        coldCallableCollateral();
        coldCallableTreePrefixes();

        out.println("--- 4. every default is the pre-dial Part 1 rule ---");
        BankRules defaults = new BankRules();
        // The values used by the measured Part 1 city, before exposing the controls.
        // This deliberately fences the numbers as well as checking the owner's declaration.
        double[] measuredDefaults = {.0025, 1, .08, 0, .03, 0, .85, 0, .90, 0};
        check("the dial list matches the measured Part 1 rules", BankRules.Dial.values().length == measuredDefaults.length);
        for (BankRules.Dial dial : BankRules.Dial.values())
            check(dial.label + " starts at the measured Part 1 value",
                    defaults.get(dial) == dial.initial && defaults.get(dial) == measuredDefaults[dial.ordinal()]);
        check("the additional mortgage income limit starts off",
                defaults.get(BankRules.Dial.MORTGAGE_DTI) == 0);
        check("the large-exposure limit starts off, so no firm or group is refused for its size (LE1)",
                defaults.get(BankRules.Dial.LARGE_EXPOSURE) == 0);

        out.println("--- 5. dials and financing survive the real save paths ---");
        check("new fields round-trip and a save with no fields reads the defaults", saveChecks());
        check("unpaid window interest and current/last flows round-trip, reset, scale and default on compatible saves", windowInterestSaveChecks());

        String source = System.getProperty("cbs.cbk3.evidence", "");
        if (!source.isBlank()) evidence(Path.of(source));
        out.printf("BankRulesCheck: %d failures%n", fails);
        System.exit(fails == 0 ? 0 : 1);
    }
}
