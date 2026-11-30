package ham.citybuildersim;

import java.util.Arrays;

/**
 * The bank's restoration stance holds through a temporary return over its minimum (BKH1).
 * WHY. The same alternate-equity fixture flickers under main's live classification;
 * the monthly restoration decision must enter immediately and wait only on release.
 */
public final class BankStanceCheck {
    static int fails;

    static void check(String label, boolean ok) {
        System.out.println(label + (ok ? " OK" : " FAIL"));
        if (!ok) fails++;
    }

    static void strike(Bank bank, int month) {
        bank.setMonth(month);
        bank.strikePayoutStance();
    }

    static void equityAt(Bank bank, double amount) {
        bank.setCash(bank.getCash() + amount - bank.equity());
    }

    static void straddling() throws Exception {
        System.out.println("--- 1. alternate closes either side of the minimum enter once and hold ---");
        Bank bank = BankCheck.lentOut(200_000, 1_000_000);
        equityAt(bank, bank.targetEquity());
        strike(bank, 0);
        Bank.Payout last = bank.payoutStance();
        int changes = 0, crossings = 0;
        boolean entered = true;
        for (int month = 1; month <= 12; month++) {
            double minimum = bank.minimumEquity();
            boolean under = month % 2 == 1;
            equityAt(bank, minimum * (under ? .99 : 1.01));
            check("fixture m" + month + ": equity is " + (under ? "under" : "over") + " the minimum",
                    under ? bank.equity() < bank.minimumEquity() : bank.equity() > bank.minimumEquity());
            crossings++;
            strike(bank, month);
            Bank.Payout now = bank.payoutStance();
            if (now != last) changes++;
            entered &= now == Bank.Payout.UNDER_MINIMUM;
            System.out.printf("m%d equity=%.9f minimum=%.9f target=%.9f stance=%s%n",
                    month, bank.equity(), bank.minimumEquity(), bank.targetEquity(), now);
            last = now;
        }
        check("all twelve closes cross the minimum, without smoothing the equity", crossings == 12);
        check("the first shortfall enters at once and every straddling close stays on the plan", entered);
        check("the alternate-equity fixture changes stance exactly once", changes == 1);
        System.out.println("stance changes=" + changes);
    }

    static Bank under() {
        Bank bank = BankCheck.lentOut(200_000, 1_000_000);
        equityAt(bank, bank.minimumEquity() * .99);
        strike(bank, 1);
        return bank;
    }

    static void releaseAndReads() {
        System.out.println("--- 2. adequate capital releases after the hold; entry and all reads are immediate ---");
        Bank bank = under();
        check("the first under-minimum close is restricted at once", bank.payoutStance() == Bank.Payout.UNDER_MINIMUM);
        for (int adequate = 1; adequate <= Bank.RESTORATION_MONTHS; adequate++) {
            equityAt(bank, bank.targetEquity() * 2);
            strike(bank, adequate + 1);
            boolean last = adequate == Bank.RESTORATION_MONTHS;
            check("adequate close " + adequate + " has exactly the required stance",
                    last ? bank.payoutStance() != Bank.Payout.UNDER_MINIMUM
                            : bank.payoutStance() == Bank.Payout.UNDER_MINIMUM);
            int count = bank.adequateCapitalMonths();
            Bank.Payout stance = bank.payoutStance();
            double[] before = bank.capitalRecordToSave();
            for (int read = 0; read < 20; read++) {
                bank.payoutDecision(); bank.status(); bank.dividendDue(10_000);
                bank.depositRateAt(.05); bank.lendingStance(); bank.preferredOfferSize();
                bank.mayOfferPreferred(); bank.lendsOnlyToKeepBorrowersGoing();
                bank.strikePayoutStance(); // Even a duplicate close cannot count a second month.
            }
            check("reads and duplicate close " + adequate + " leave the saved decision unchanged",
                    count == bank.adequateCapitalMonths() && stance == bank.payoutStance()
                            && Arrays.equals(before, bank.capitalRecordToSave()));
            if (!last) {
                check("capital above target still pays no common dividend during close " + adequate,
                        bank.dividendDue(10_000) == 0 && !bank.buysBackOwnShares()
                                && bank.lendsOnlyToKeepBorrowersGoing() && bank.lendingGrowthLimit() == 0);
            }
        }
        check("restored capital can pay its ordinary dividend", bank.dividendDue(10_000) > 0);
        equityAt(bank, bank.minimumEquity() * .99);
        strike(bank, Bank.RESTORATION_MONTHS + 2);
        check("a new true fall enters on that very close, with no release grace",
                bank.payoutStance() == Bank.Payout.UNDER_MINIMUM && bank.adequateCapitalMonths() == 0);

        Bank belowTarget = under();
        for (int adequate = 1; adequate <= Bank.RESTORATION_MONTHS; adequate++) {
            equityAt(belowTarget, (belowTarget.minimumEquity() + belowTarget.targetEquity()) / 2);
            strike(belowTarget, adequate + 1);
            check("fixture: adequate close " + adequate + " is genuinely above minimum and below target",
                    belowTarget.equity() >= belowTarget.minimumEquity() && belowTarget.equity() < belowTarget.targetEquity());
            check("adequate capital below target holds until the exact required close " + adequate,
                    adequate < Bank.RESTORATION_MONTHS ? belowTarget.payoutStance() == Bank.Payout.UNDER_MINIMUM
                            : belowTarget.payoutStance() == Bank.Payout.REBUILDING);
        }
        check("the duration rule releases a bank still rebuilding its own target, without permitting a payout",
                belowTarget.adequateCapitalMonths() == 0 && !belowTarget.wantsPreferred()
                        && belowTarget.dividendDue(10_000) == 0);
    }

    static void offers() {
        System.out.println("--- 3. one complete capital offer belongs to one held spell ---");
        Bank bank = under();
        check("the plan can make its first offer", bank.wantsPreferred() && bank.mayOfferPreferred());
        bank.notePreferredOffered();
        for (int month = 2; month <= 8; month++) {
            equityAt(bank, bank.minimumEquity() * (month % 2 == 0 ? 1.01 : .99));
            strike(bank, month);
            check("straddling close " + month + " keeps the offer's stance and makes no duplicate",
                    bank.wantsPreferred() && !bank.mayOfferPreferred());
        }
        Bank deep = under();
        equityAt(deep, deep.minimumEquity() * .1);
        double needed = deep.targetEquity() - deep.equity();
        double size = deep.preferredOfferSize();
        check("fixture: the deep shortfall exceeds the old program's three-percent cap",
                needed > .03 * deep.getWeightedBook());
        check("one issue funds the full restoration target, including a deep shortfall", size >= needed);
        deep.issuePreferred(size, 1, 0);
        check("the money actually raised leaves adequate capital", deep.equity() >= deep.minimumEquity());
        deep.notePreferredOffered();
        for (int adequate = 1; adequate <= Bank.RESTORATION_MONTHS; adequate++) strike(deep, adequate + 1);
        check("sustained adequate capital releases the funded bank and ends its offer",
                deep.payoutStance() != Bank.Payout.UNDER_MINIMUM && !deep.wantsPreferred()
                        && !deep.mayOfferPreferred() && deep.preferredOfferSize() == 0);
        Bank leverage = new Bank();
        double deposits = Bank.PAID_IN_PER_BRANCH * Bank.RESTORATION_MONTHS;
        leverage.refresh(1, 0, 0, 0, 0, 0);
        leverage.setForeignDeposits(deposits);
        leverage.setCash(deposits * (1 + leverage.leverageMinimum() / 2));
        strike(leverage, 1);
        check("fixture: a cash-only book is under minimum with leverage binding",
                leverage.leverageBinds() && leverage.getWeightedBook() == 0
                        && leverage.equity() > 0 && leverage.equity() < leverage.minimumEquity());
        double exposure = leverage.exposure(), issue = leverage.preferredOfferSize();
        System.out.printf("leverage before: equity=%.17g exposure=%.17g minimum=%.17g target=%.17g leverageTarget=%.17g issue=%.17g%n",
                leverage.equity(), exposure, leverage.minimumEquity(), leverage.targetEquity(), leverage.leverageTarget(), issue);
        leverage.issuePreferred(issue, 1, 0);
        System.out.printf("leverage after: equity=%.17g exposure=%.17g target=%.17g gap=%.17g targetUlp=%.17g%n",
                leverage.equity(), leverage.exposure(), leverage.targetEquity(), leverage.equity() - leverage.targetEquity(),
                Math.ulp(leverage.targetEquity()));
        check("the actual leverage-bound preferred issue reaches its target even after the issue cash raises exposure",
                issue > 0 && leverage.exposure() > exposure
                        && leverage.equity() >= leverage.minimumEquity() && leverage.equity() >= leverage.targetEquity());
    }

    static void savedHold() {
        System.out.println("--- 4. the saved hold resumes to the bit; an old record starts from its equity ---");
        Bank bank = under();
        bank.notePreferredOffered();
        for (int month = 2; month <= 5; month++) {
            equityAt(bank, bank.targetEquity() * 1.1);
            strike(bank, month);
        }
        double[] saved = bank.capitalRecordToSave();
        Bank back = BankCheck.lentOut(200_000, 1_000_000);
        equityAt(back, bank.equity());
        back.setMonth(5);
        back.restoreCapitalRecord(saved);
        back.initializePayoutStance(false);
        check("mid-hold record restores every saved bit and remembers its answered offer",
                Arrays.equals(saved, back.capitalRecordToSave()) && !back.mayOfferPreferred()
                        && back.payoutStance() == Bank.Payout.UNDER_MINIMUM && back.adequateCapitalMonths() == 4);
        boolean same = true;
        for (int month = 6; month <= Bank.RESTORATION_MONTHS + 2; month++) {
            strike(bank, month); strike(back, month);
            same &= bank.payoutStance() == back.payoutStance()
                    && Arrays.equals(bank.capitalRecordToSave(), back.capitalRecordToSave());
        }
        check("uninterrupted and restored holds release on the same close, to the bit", same);
        double[] old = Arrays.copyOf(saved, 3 + 4 * Bank.YEAR_MONTHS);
        back.restoreCapitalRecord(old); // Warm load: it must forget the city it had been playing.
        equityAt(back, back.minimumEquity() * .99);
        back.setMonth(80);
        back.initializePayoutStance(true);
        check("an old save under minimum starts from the restored equity and keeps its pending offer",
                back.payoutStance() == Bank.Payout.UNDER_MINIMUM && back.adequateCapitalMonths() == 0
                        && !back.mayOfferPreferred());
        back.restoreCapitalRecord(old);
        equityAt(back, back.targetEquity() * 1.1);
        back.initializePayoutStance(false);
        check("an old save above target carries no invented restoration hold",
                back.payoutStance() != Bank.Payout.UNDER_MINIMUM && back.adequateCapitalMonths() == 0);
    }

    /** A standing bank is built by the fixture, rather than waiting for a city's investor. */
    static Game nativeCity(String label) {
        return SaveFileCheck.quietlyGet(() -> {
            Game g = new Game(GameFiles.scratch("bank-stance-" + label));
            g.run();
            g.setCashForTest(Founding.WEALTHY_CASH);
            g.buildStack(SaveFileCheck.template(g, "Commercial Bank"), 1, true);
            g.toggleNextMonth();
            return g;
        });
    }

    /**
     * A stale desk carrying value is lost by Exchange.takeMonth's actual markSecurities
     * writer, after the first resolve and the old dividend phase. Cash leaves the
     * requested equity after that loss; no held decision or monthly guard is reset.
     */
    static double lateDeskClose(Game g, double equityAfterMark) {
        Bank b = g.getBank();
        double shock = Math.max(b.topEquity(), Math.max(Math.abs(b.equity()), b.minimumEquity()))
                * Bank.RESTORATION_MONTHS;
        b.restoreSecurities(b.getSecurities() + shock);
        equityAt(b, shock + equityAfterMark);
        check("fixture: before the late desk loss the native bank is solvent and above target",
                !b.isInsolvent() && b.equity() > b.targetEquity());
        SaveFileCheck.quietly(g::toggleNextMonth);
        System.out.printf("native m%d late mark %.9f equity %.9f minimum %.9f target %.9f stance %s%n",
                g.getMonth(), b.getMarkChange(), b.equity(), b.minimumEquity(), b.targetEquity(),
                b.payoutStance().name().toLowerCase(java.util.Locale.ROOT));
        check("fixture: the native exchange's hard mark writer booked the late loss", b.getMarkChange() < -shock / 2);
        return shock;
    }

    /**
     * Solve the fixture's cash, not the assertion: native running/funding costs can exceed
     * half a young bank's minimum. Fresh copies of one snapshot bound the same raw
     * positive-under-minimum premise; neither the held enum nor the offer chooses a try.
     * BUTTON on the copies exposes a negative result instead of hiding it with a rescue.
     */
    static void lateUnderClose(Game g) throws java.io.IOException {
        SaveFileCheck.quietly(() -> g.saveGame(SaveFileCheck.HAND_SLOT, "late mark fixture"));
        g.awaitSaves();
        double afterMark = g.getBank().minimumEquity() / 2;
        for (int attempt = 0; attempt < Bank.RESTORATION_MONTHS; attempt++) {
            Game probe = new Game(GameFiles.scratch("bank-late-mark-bound"));
            SaveFileCheck.copyBankSave(g, probe);
            SaveFileCheck.quietly(() -> probe.loadGameSave(SaveFileCheck.HAND_SLOT));
            probe.setRescueMode(TreasuryFund.RescueMode.BUTTON);
            lateDeskClose(probe, afterMark);
            Bank b = probe.getBank();
            if (!b.isInsolvent() && b.equity() > 0 && b.equity() < b.minimumEquity()) break;
            afterMark += b.minimumEquity() / 2 - b.equity();
        }
        lateDeskClose(g, afterMark);
    }

    static void nativeReads(Game g) {
        Bank b = g.getBank();
        double[] before = b.capitalRecordToSave();
        double[] lines = b.monthLinesToSave();
        double[] pools = MoneyAudit.pools(g);
        for (int read = 0; read < 20; read++) {
            b.payoutDecision(); b.status(); b.lendingStance();
            g.isPreferredOfferPending(); g.preferredOfferSize();
            PolicyPreview.realDepositRateAt(g, .05);
            PolicyPreview.spendFactorAt(g, .05);
            PolicyPreview.taxTake(g, g.getEconomyManager().getTaxPolicy());
            PolicyPreview.ruleAt(g, DebtManager.Strictness.values()[0]);
        }
        check("native advice and PolicyPreview reads preserve every capital bit, statement line and money pool",
                Arrays.equals(before, b.capitalRecordToSave()) && Arrays.equals(lines, b.monthLinesToSave())
                        && Arrays.equals(pools, MoneyAudit.pools(g)));
        check("the native bank's advice agrees with its held restoration restriction",
                b.payoutDecision().contains("restoration") && b.lendingStance().contains("restoring")
                        && b.dividendDue(b.getPayoutProfit()) == 0 && !b.buysBackOwnShares());
    }

    static void adequateNativeClose(Game g) {
        Bank b = g.getBank();
        equityAt(b, Math.max(b.topEquity(), b.targetEquity()) * Bank.RESTORATION_MONTHS);
        SaveFileCheck.quietly(g::toggleNextMonth);
        check("fixture: the native adequate close really finishes above target", b.equity() > b.targetEquity());
    }

    static double[] creditEvidence(Game g) {
        BusinessDebtManager credit = g.getEconomyManager().getBusinessDebtManager();
        double[] evidence = new double[Sectors.KEYS.length * 4 + 2];
        int i = 0;
        evidence[i++] = credit.getCapitalGrowth();
        evidence[i++] = credit.projectRoom();
        for (String sector : Sectors.KEYS) {
            evidence[i++] = credit.wasRefusedForCapital(sector) ? 1 : 0;
            evidence[i++] = credit.wasProjectRefusedForCapital(sector) ? 1 : 0;
            evidence[i++] = credit.wasMortgageRefusedForCapital(sector) ? 1 : 0;
            evidence[i++] = credit.getLineLentRationed(sector);
        }
        return evidence;
    }

    static void creditReadersAgree(Game g) {
        Bank b = g.getBank();
        BusinessDebtManager credit = g.getEconomyManager().getBusinessDebtManager();
        check("the completed native credit desk agrees with the final held or released lending rule",
                credit.getCapitalGrowth() == b.lendingGrowthLimit()
                        && credit.isKeepGoingOnly() == b.lendsOnlyToKeepBorrowersGoing());
        if (b.payoutStance() != Bank.Payout.UNDER_MINIMUM && b.settledProjectHeadroom() > 0) {
            check("the released native credit desk exposes the bank's restored project allowance", credit.projectRoom() > 0);
        }
        double[] capital = b.capitalRecordToSave(), evidence = creditEvidence(g), pools = MoneyAudit.pools(g);
        for (int read = 0; read < 20; read++) {
            b.lendingStance(); b.payoutDecision();
            PolicyPreview.realDepositRateAt(g, g.getDebtManager().getPolicyRate());
            PolicyPreview.spendFactorAt(g, g.getDebtManager().getPolicyRate());
            for (String sector : Sectors.KEYS) credit.projectLoanRoom(sector, Bank.PAID_IN_PER_BRANCH);
        }
        check("completed-month advice and preview reads preserve capital, credit refusals, rationed flows and money",
                Arrays.equals(capital, b.capitalRecordToSave()) && Arrays.equals(evidence, creditEvidence(g))
                        && Arrays.equals(pools, MoneyAudit.pools(g)));
    }

    /** The final books with only this month's arriving hot deposits removed, using the bank's own minimum. */
    static double minimumWithoutArrival(Game g) {
        Bank b = g.getBank();
        double cash = b.getCash(), deposits = b.getForeignDeposits();
        double arrival = g.getCapitalFlows().getArrived() - g.getCapitalFlows().getDeparted();
        try {
            b.setCash(cash - arrival);
            b.setForeignDeposits(deposits - arrival);
            return b.minimumEquity();
        } finally {
            b.setForeignDeposits(deposits);
            b.setCash(cash);
        }
    }

    /** Bound raw equity between the minimum before and after the native late hot-deposit writer. */
    static void lateMinimum() throws java.io.IOException {
        System.out.println("--- 6. equity-neutral late hot deposits raise the final capital minimum ---");
        Game g = nativeCity("late-minimum");
        g.getDebtManager().setPolicyRate(DebtManager.MAX_POLICY_RATE);
        SaveFileCheck.quietly(() -> g.saveGame(SaveFileCheck.HAND_SLOT, "late minimum fixture"));
        g.awaitSaves();
        double afterMark = g.getBank().minimumEquity();
        boolean bounded = false;
        for (int attempt = 0; attempt < Bank.RESTORATION_MONTHS; attempt++) {
            Game probe = new Game(GameFiles.scratch("bank-late-minimum-bound"));
            SaveFileCheck.copyBankSave(g, probe);
            SaveFileCheck.quietly(() -> probe.loadGameSave(SaveFileCheck.HAND_SLOT));
            probe.setRescueMode(TreasuryFund.RescueMode.BUTTON);
            lateDeskClose(probe, afterMark);
            Bank b = probe.getBank();
            double beforeMinimum = minimumWithoutArrival(probe);
            System.out.printf("late minimum bound: arrival=%.12g equity=%.12g beforeMinimum=%.12g finalMinimum=%.12g%n",
                    probe.getCapitalFlows().getArrived(), b.equity(), beforeMinimum, b.minimumEquity());
            if (b.equity() > 0 && b.equity() >= beforeMinimum && b.equity() < b.minimumEquity()) {
                bounded = true;
                break;
            }
            afterMark += (beforeMinimum + b.minimumEquity()) / 2 - b.equity();
        }
        check("fixture: raw equity is bounded between the native pre-arrival and final minimum", bounded);
        lateDeskClose(g, afterMark);
        Bank b = g.getBank();
        double without = minimumWithoutArrival(g);
        check("fixture: the native hot-money writer actually arrived and raised the minimum after the late desk loss",
                g.getCapitalFlows().getArrived() > 0 && g.getCapitalFlows().getDeparted() == 0
                        && b.getHotMoneyIn() == g.getCapitalFlows().getArrived() && b.getHotMoneyOut() == 0
                        && b.getForeignDeposits() == g.getCapitalFlows().getStock()
                        && b.minimumEquity() > without && b.equity() >= without);
        check("the late minimum increase enters UNDER_MINIMUM on this close, despite adequate equity before arrival",
                b.equity() > 0 && b.equity() < b.minimumEquity()
                        && b.payoutStance() == Bank.Payout.UNDER_MINIMUM && g.isPreferredOfferPending());
        check("the final minimum, held decision, common payout and offer agree",
                b.getDividendsPaid() == 0 && g.getEquity().getDividendThisMonth(Equity.BANK) == 0
                        && b.wantsPreferred() && b.preferredOfferSize() > 0);
    }

    static void nativeClose() throws java.io.IOException {
        System.out.println("--- 5. the native Game close shares its final late-loss decision with payouts, offers and advice ---");
        Game pending = nativeCity("pending");
        Bank b = pending.getBank();
        check("fixture: the bank is standing and its common shares are issued",
                b.getBranches() > 0 && pending.getEquity().getShares(Equity.BANK) > 0 && b.minimumEquity() > 0);
        lateUnderClose(pending);
        check("a late native loss enters UNDER_MINIMUM and posts its offer on that very close",
                b.equity() > 0 && b.equity() < b.minimumEquity()
                        && b.payoutStance() == Bank.Payout.UNDER_MINIMUM && pending.isPreferredOfferPending());
        check("the actual common payout and register both retain zero after the late loss",
                b.getDividendsPaid() == 0 && pending.getEquity().getDividendThisMonth(Equity.BANK) == 0);
        nativeReads(pending);
        creditReadersAgree(pending);
        for (int adequate = 1; adequate <= Bank.RESTORATION_MONTHS; adequate++) {
            adequateNativeClose(pending);
            boolean released = adequate == Bank.RESTORATION_MONTHS;
            check("native adequate close " + adequate + " holds or releases the pending offer with the stance",
                    released ? b.payoutStance() != Bank.Payout.UNDER_MINIMUM && !pending.isPreferredOfferPending()
                            : b.payoutStance() == Bank.Payout.UNDER_MINIMUM && pending.isPreferredOfferPending()
                                    && b.getDividendsPaid() == 0 && b.adequateCapitalMonths() == adequate);
        }
        check("the released native bank actually pays its common owners",
                b.getDividendsPaid() > 0 && pending.getEquity().getDividendThisMonth(Equity.BANK) == b.getDividendsPaid());
        creditReadersAgree(pending);

        for (boolean accept : new boolean[] { false, true }) {
            Game answered = nativeCity(accept ? "accepted" : "declined");
            Bank bank = answered.getBank();
            lateUnderClose(answered);
            check("fixture: the native offer is waiting before its answer", answered.isPreferredOfferPending());
            if (accept) check("fixture: the native preferred offer is accepted", answered.acceptPreferredOffer());
            else answered.declinePreferredOffer();
            int accepted = answered.getFund().getOffersAccepted();
            int declined = answered.getFund().getOffersDeclined();
            double preferred = bank.preferredOutstanding();
            for (int adequate = 1; adequate < Bank.RESTORATION_MONTHS; adequate++) {
                adequateNativeClose(answered);
                check("answered native spell " + accept + " close " + adequate + " makes no duplicate offer or answer",
                        bank.payoutStance() == Bank.Payout.UNDER_MINIMUM && !answered.isPreferredOfferPending()
                                && !bank.mayOfferPreferred() && answered.getFund().getOffersAccepted() == accepted
                                && answered.getFund().getOffersDeclined() == declined && bank.preferredOutstanding() == preferred
                                && bank.getDividendsPaid() == 0 && bank.getPreferredDividendsThisMonth() == 0);
            }
            if (accept) check("preferred accrued at its original phase while the held plan prevented cash settlement",
                    bank.getPreferredArrears() > 0 && preferred > 0);
            nativeReads(answered);
        }

        for (TreasuryFund.RescueMode mode : TreasuryFund.RescueMode.values()) {
            Game failed = nativeCity("late-resolution-" + mode);
            failed.setRescueMode(mode);
            Bank bank = failed.getBank();
            int failures = bank.getFailures();
            double hole = Math.max(bank.topEquity(), Math.abs(bank.equity())) * Bank.RESTORATION_MONTHS;
            lateDeskClose(failed, -hole / 2);
            check("late native loss is counted as a failure in its own month (" + mode + ")", bank.getFailures() == failures + 1);
            check("final native strike sees the same month's resolution outcome (" + mode + ")",
                    mode == TreasuryFund.RescueMode.AUTOMATIC
                            ? !bank.isInsolvent() && bank.equity() >= bank.minimumEquity()
                                    && bank.payoutStance() != Bank.Payout.FAILED
                            : bank.isInsolvent() && bank.payoutStance() == Bank.Payout.FAILED);
        }
    }

    public static void main(String[] args) throws Exception {
        straddling();
        releaseAndReads();
        offers();
        savedHold();
        nativeClose();
        lateMinimum();
        System.out.println(fails == 0 ? "BankStanceCheck ALL OK" : "BankStanceCheck FAIL " + fails);
        System.exit(fails == 0 ? 0 : 1);
    }
}
