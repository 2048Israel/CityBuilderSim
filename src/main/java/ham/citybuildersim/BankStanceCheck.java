package ham.citybuildersim;

import java.util.Arrays;

/**
 * The bank's stance holds across its minimum: a capital plan begins at the first close under it and ends after a year of closes in a row at or over it (BKH1).
 *
 * WHY. The stance was read fresh from each month's equity, so a bank crossing its
 * minimum month by month swung UNDER_MINIMUM <-> REBUILDING and took its capital
 * offer and its alert with it (docs/queue/BKH1.md).
 *
 * WHAT THIS HAS TO PROVE
 *   1. Equity crossing the minimum every month changes the stance once, where the
 *      old rule, counted on the same fixture, changes it every month.
 *   2. A fall is read at once, between two closes too, and no bank and a failed one
 *      always read as they are; the plan ends after RESTORATION_MONTHS closes in a
 *      row at or over the minimum, no sooner; reads and a second strike move nothing.
 *   3. On the plan it makes no distribution: no dividend, common or preferred, no
 *      buyback, no redemption, no warrant bought back. Off it, each is made.
 *   4. Its lending does not read the plan: the curve and the keep-going rule are
 *      those of a bank with the same books and no plan.
 *   5. The offer is the size main's rule gives, to the cent, and takes the bank to
 *      its target when that is inside the rule's band.
 *   6. The save carries the plan to the bit; an old record starts from its equity.
 *   7. In a played city: the offer stands with the plan, answered or not, and ends
 *      with it; the dividend is where it was, before the late losses; a failure and
 *      a resolution read at once; the credit desk lends on the plan.
 *   8. A minimum raised by the month's hot money is read at that same close.
 */
public final class BankStanceCheck {
    static int fails;

    /** The shares in issue a bare bank's preferred is written and its warrants valued against: enough that the room under Bank.WARRANT_MAX_SHARE never binds here (FWR1). */
    static final double SHARES = 1_000_000;

    static void check(String label, boolean ok) {
        System.out.println(label + (ok ? " OK" : " FAIL"));
        if (!ok) fails++;
    }

    static void close(String label, double got, double want, double tolerance) {
        boolean ok = Math.abs(got - want) <= tolerance;
        check(label + (ok ? "" : String.format(" (%.17g against %.17g)", got, want)), ok);
    }

    static void strike(Bank bank, int month) {
        bank.setMonth(month);
        bank.strikePayoutStance();
    }

    static void equityAt(Bank bank, double amount) {
        bank.setCash(bank.getCash() + amount - bank.equity());
    }

    /** Halfway from the minimum to the target. */
    static double mid(Bank bank) {
        return (bank.minimumEquity() + bank.targetEquity()) / 2;
    }

    /** A standing bank with a book, its capital over its target: no plan, nothing struck. */
    static Bank sound() {
        Bank bank = BankCheck.lentOut(200_000, 1_000_000);
        equityAt(bank, bank.targetEquity() * 1.001);
        return bank;
    }

    /** ...and one whose month 1 closed under its minimum. */
    static Bank under() {
        Bank bank = sound();
        equityAt(bank, bank.minimumEquity() * .99);
        strike(bank, 1);
        return bank;
    }

    static void straddling() {
        System.out.println("--- 1. closes either side of the minimum: one change of stance, where the old rule changes every month ---");
        Bank bank = sound();
        strike(bank, 0);
        Bank.Payout held = bank.payoutStance(), old = bank.capitalStanceNow();
        check("fixture: it starts over its target, off any plan", held == Bank.Payout.PAYING && !bank.onCapitalPlan());
        int changes = 0, oldChanges = 0;
        boolean entered = true;
        for (int month = 1; month <= 12; month++) {
            boolean under = month % 2 == 1;
            equityAt(bank, bank.minimumEquity() * (under ? .99 : 1.01));
            check("fixture m" + month + ": equity is " + (under ? "under" : "over") + " the minimum, under the target",
                    (under ? bank.equity() < bank.minimumEquity() : bank.equity() > bank.minimumEquity())
                            && bank.equity() < bank.targetEquity());
            strike(bank, month);
            Bank.Payout now = bank.payoutStance(), was = bank.capitalStanceNow();
            if (now != held) changes++;
            if (was != old) oldChanges++;
            entered &= now == Bank.Payout.UNDER_MINIMUM;
            System.out.printf("m%d equity=%.6f minimum=%.6f target=%.6f old=%s held=%s%n",
                    month, bank.equity(), bank.minimumEquity(), bank.targetEquity(),
                    was.name().toLowerCase(java.util.Locale.ROOT), now.name().toLowerCase(java.util.Locale.ROOT));
            held = now;
            old = was;
        }
        check("the old rule, the equity read fresh, changes at all twelve closes", oldChanges == 12);
        check("the first close under enters at once and every straddling close stays", entered);
        check("the held stance changes exactly once", changes == 1);
        System.out.println("stance changes: old " + oldChanges + ", held " + changes);
    }

    static void entryAndRelease() {
        System.out.println("--- 2. a fall is read at once, anywhere; the plan ends after a year of closes in a row over the minimum ---");
        Bank press = sound();
        strike(press, 0);
        equityAt(press, press.minimumEquity() * .99);
        check("between two closes, a bank put under its minimum reads it at once", press.payoutStance() == Bank.Payout.UNDER_MINIMUM
                && press.isUnderMinimum() && press.wantsPreferred() && !press.onCapitalPlan());
        equityAt(press, press.targetEquity() * 1.01);
        check("...and put back before any close, starts no plan", press.payoutStance() != Bank.Payout.UNDER_MINIMUM && !press.onCapitalPlan());

        Bank bank = under();
        check("the first close under is on the plan at once", bank.onCapitalPlan() && bank.payoutStance() == Bank.Payout.UNDER_MINIMUM);
        for (int closes = 1; closes <= Bank.RESTORATION_MONTHS; closes++) {
            equityAt(bank, bank.targetEquity() * 2);
            strike(bank, closes + 1);
            boolean last = closes == Bank.RESTORATION_MONTHS;
            check("close " + closes + " over its target " + (last ? "ends the plan" : "keeps it"),
                    bank.onCapitalPlan() == !last && (bank.payoutStance() == Bank.Payout.UNDER_MINIMUM) == !last
                            && bank.adequateCapitalMonths() == (last ? 0 : closes));
            double[] before = bank.capitalRecordToSave();
            for (int read = 0; read < 20; read++) {
                bank.payoutDecision(); bank.status(); bank.dividendDue(10_000); bank.payoutStance();
                bank.depositRateAt(.05); bank.lendingStance(); bank.preferredOfferSize();
                bank.isUnderMinimum(); bank.lendsOnlyToKeepBorrowersGoing(); bank.buysBackOwnShares();
                bank.strikePayoutStance(); // A second strike of the same month counts no second close.
            }
            check("...and reads and a second strike move none of it", Arrays.equals(before, bank.capitalRecordToSave()));
        }
        equityAt(bank, bank.minimumEquity() * .99);
        strike(bank, Bank.RESTORATION_MONTHS + 2);
        check("a new fall enters on that very close", bank.onCapitalPlan() && bank.adequateCapitalMonths() == 0);

        Bank band = under();
        for (int closes = 1; closes <= Bank.RESTORATION_MONTHS; closes++) {
            equityAt(band, mid(band));
            strike(band, closes + 1);
            check("fixture: close " + closes + " is over the minimum and under the target",
                    band.equity() >= band.minimumEquity() && band.equity() < band.targetEquity());
        }
        check("a year of closes over the minimum ends it under the target too: rebuilding", band.payoutStance() == Bank.Payout.REBUILDING);

        Bank again = under();
        for (int closes = 1; closes < Bank.RESTORATION_MONTHS; closes++) { equityAt(again, mid(again)); strike(again, closes + 1); }
        check("fixture: one close short of the year", again.adequateCapitalMonths() == Bank.RESTORATION_MONTHS - 1);
        equityAt(again, again.minimumEquity() * .99);
        strike(again, Bank.RESTORATION_MONTHS + 1);
        check("a close under starts the year again", again.onCapitalPlan() && again.adequateCapitalMonths() == 0);

        Bank failed = under();
        equityAt(failed, -1);
        check("broken between two closes, a bank on its plan reads failed at once",
                failed.payoutStance() == Bank.Payout.FAILED && !failed.onCapitalPlan() && !failed.wantsPreferred());
        failed.resolveIfFailed();
        failed.takeResolutionCapital(failed.recapitalisationNeeded());
        check("...and once resolved, reads as its new capital is, the plan gone with the failure",
                !failed.isInsolvent() && !failed.onCapitalPlan() && failed.payoutStance() == failed.capitalStanceNow()
                        && failed.payoutStance() != Bank.Payout.UNDER_MINIMUM);
        Bank closed = under();
        closed.refresh(0, 0, 0, 0, 0, 0);
        check("no bank reads as no bank at once", closed.payoutStance() == Bank.Payout.NO_BANK && !closed.onCapitalPlan());
    }

    /** Two banks with the same books, at twice the target: one on its plan, one off it. */
    static void distributions() {
        System.out.println("--- 3. on the plan it makes no distribution; off it, with the same books, each is made ---");
        Bank on = under(), off = sound();
        strike(off, 1);
        for (Bank b : new Bank[] { on, off }) {
            equityAt(b, b.targetEquity() * 2);
            strike(b, 2);
        }
        check("fixture: the two stand alike over their target, one on its plan", on.onCapitalPlan() && !off.onCapitalPlan()
                && on.equity() == off.equity() && on.targetEquity() == off.targetEquity() && on.equity() > on.targetEquity());
        check("no common dividend on the plan", on.dividendDue(10_000) == 0);
        check("...and one off it", off.dividendDue(10_000) > 0);
        check("no buyback on the plan", !on.buysBackOwnShares());
        check("...and one off it", off.buysBackOwnShares());
        for (Bank b : new Bank[] { on, off }) {
            b.issuePreferred(1_000, 1, 0, SHARES);
            b.setMonth(3);
        }
        double paidOn = on.payPreferredDividends(), paidOff = off.payPreferredDividends();
        close("the preferred's dividend accrues on the plan, unpaid", on.getPreferredArrears(), 1_000 * Bank.PREFERRED_RATE / 12, 1e-9);
        check("...and is paid off it", paidOn == 0 && paidOff > 0 && off.getPreferredArrears() == 0);
        int due = 2 + Bank.PREFERRED_REDEEM_MONTHS;
        boolean[] asked = { false, false };
        for (Bank b : new Bank[] { on, off }) b.setMonth(due);
        check("fixture: both blocks are due", on.getPreferred().get(0).due(due) && off.getPreferred().get(0).due(due) && on.onCapitalPlan());
        double[] redeemedOn = on.redeemDuePreferred(x -> { asked[0] = true; return x; });
        double[] redeemedOff = off.redeemDuePreferred(x -> { asked[1] = true; return x; });
        check("no redemption on the plan, and no offering made for one", redeemedOn[0] == 0 && redeemedOn[1] == 0 && !asked[0]
                && on.preferredOutstanding() == 1_000);
        check("...and the whole block off it", redeemedOff[1] == 1_000 && off.preferredOutstanding() == 0);
        // The warrants that outlive their block: the plan holds their buyback too.
        Bank warrants = sound();
        strike(warrants, 1);
        equityAt(warrants, warrants.targetEquity() * 2);
        warrants.issuePreferred(1_000, 1, 0, SHARES);
        warrants.setMonth(1 + Bank.PREFERRED_REDEEM_MONTHS);
        warrants.redeemDuePreferred(null);
        check("fixture: the block is gone and its warrants are out", warrants.preferredOutstanding() == 0 && warrants.warrantSharesOut() > 0
                && warrants.warrantValue(2, .3, .02, SHARES, 0) > 0);
        equityAt(warrants, warrants.minimumEquity() * .99);
        strike(warrants, 2 + Bank.PREFERRED_REDEEM_MONTHS);
        equityAt(warrants, warrants.targetEquity() * 2);
        check("no warrant bought back on the plan", warrants.onCapitalPlan() && warrants.repurchaseWarrants(2, .3, .02, () -> SHARES, () -> 0, null) == 0
                && warrants.warrantSharesOut() > 0);
        for (int closes = 1; closes <= Bank.RESTORATION_MONTHS; closes++) strike(warrants, 2 + Bank.PREFERRED_REDEEM_MONTHS + closes);
        check("...and all of them off it", !warrants.onCapitalPlan() && warrants.repurchaseWarrants(2, .3, .02, () -> SHARES, () -> 0, null) > 0
                && warrants.warrantSharesOut() == 0);
    }

    static void lending() {
        System.out.println("--- 4. its lending does not read the plan: the live curve's, as a bank's with the same books and no plan ---");
        for (String at : new String[] { "under the minimum", "between the minimum and the target", "at twice the target" }) {
            Bank on = under(), off = sound();
            strike(off, 1);
            for (Bank b : new Bank[] { on, off })
                equityAt(b, at.startsWith("under") ? b.minimumEquity() * .9 : at.startsWith("between") ? mid(b) : 2 * b.targetEquity());
            check("fixture: " + at + ", the same books, one on its plan", on.onCapitalPlan() && !off.onCapitalPlan() && on.equity() == off.equity()
                    && on.minimumEquity() == off.minimumEquity());
            double growth = on.lendingGrowthLimit();
            check(at + " the month's growth is the curve's", growth == off.lendingGrowthLimit()
                    && (at.startsWith("under") ? growth == 0 : at.startsWith("between") ? growth > 0 && growth < Double.POSITIVE_INFINITY
                    : growth == Double.POSITIVE_INFINITY));
            if (growth > 0 && Double.isFinite(growth)) {
                String limit = String.format("%.2f%%", growth * 100);
                for (Bank bank : new Bank[] {on, off})
                    check("the monthly limit exempts working capital and allows excess interest, capital plan " + bank.onCapitalPlan(),
                            bank.status().contains(limit) && bank.status().contains("Working capital loans are exempt. Interest can exceed this limit."));
            }
            check(at + " it lends only to keep borrowers going when a bank with no plan does",
                    on.lendsOnlyToKeepBorrowersGoing() == off.lendsOnlyToKeepBorrowersGoing()
                            && on.lendsOnlyToKeepBorrowersGoing() == at.startsWith("under"));
            check(at + " the project room, the branch rule and the words are the same", on.projectHeadroom() == off.projectHeadroom()
                    && on.lendingStance().equals(off.lendingStance())
                    && java.util.Objects.equals(on.branchHoldReason(), off.branchHoldReason()));
        }
    }

    static void offers() {
        System.out.println("--- 5. the offer is main's size to the cent, and takes the bank to its target inside the rule's band ---");
        Bank bank = under();
        double rwa = bank.getWeightedBook(), least = Bank.PREFERRED_MIN_SHARE * rwa, most = Bank.PREFERRED_MAX_SHARE * rwa;
        check("fixture: an offer may be more than its least", most > least && least > 0);
        // Each need, by hand: the rule's least, inside the band, and the most. The plan holds through all three.
        double[][] cases = { { .5 * least, least }, { .5 * (least + most), .5 * (least + most) }, { 2 * most, most } };
        for (double[] c : cases) {
            equityAt(bank, bank.targetEquity() - c[0]);
            check("fixture: it stands, on its plan", bank.equity() > 0 && bank.onCapitalPlan());
            close(String.format("%.0f short of its target it asks %.0f", c[0], c[1]), bank.preferredOfferSize(), c[1], 1e-6);
        }
        check("past the most it says so", bank.preferredOfferCapped());
        close("...and what is left to its own share issues", bank.preferredOfferShortOfTarget(), most, 1e-6);
        equityAt(bank, bank.minimumEquity() * .99);
        close("under its minimum the need is the city's figure", bank.preferredOfferSize(),
                Math.max(least, Math.min(most, bank.recapitalisationNeeded())), 0);
        equityAt(bank, mid(bank));
        close("...and over it on the plan, what it is short of the same target", bank.preferredOfferSize(),
                Math.max(least, Math.min(most, bank.targetEquity() - bank.equity())), 0);
        equityAt(bank, bank.targetEquity() * 1.001);
        check("over its target it asks for nothing, and still wants its plan's offer to stand", bank.preferredOfferSize() == 0 && bank.wantsPreferred());

        double need = .5 * (least + most), target = bank.targetEquity();
        equityAt(bank, target - need);
        bank.issuePreferred(bank.preferredOfferSize(), 1, 0, SHARES);
        close("bought, its equity is its target", bank.equity(), target, 1e-6);
        Bank off = sound();
        strike(off, 1);
        equityAt(off, mid(off));
        check("off the plan a bank between its minimum and its target asks for nothing", !off.wantsPreferred() && off.preferredOfferSize() == 0);
    }

    static void savedHold() {
        System.out.println("--- 6. the saved plan resumes to the bit; an old record starts from its equity ---");
        Bank bank = under();
        for (int month = 2; month <= 5; month++) {
            equityAt(bank, bank.targetEquity() * 1.1);
            strike(bank, month);
        }
        double[] saved = bank.capitalRecordToSave();
        Bank back = sound();
        equityAt(back, bank.equity());
        back.setMonth(5);
        back.restoreCapitalRecord(saved);
        back.initializePayoutStance();
        check("the record mid-plan restores every saved bit", Arrays.equals(saved, back.capitalRecordToSave())
                && back.onCapitalPlan() && back.adequateCapitalMonths() == 4);
        boolean same = true;
        for (int month = 6; month <= Bank.RESTORATION_MONTHS + 1; month++) {
            strike(bank, month); strike(back, month);
            same &= bank.payoutStance() == back.payoutStance() && Arrays.equals(bank.capitalRecordToSave(), back.capitalRecordToSave());
        }
        check("played on, the restored plan ends on the same close, to the bit", same && !bank.onCapitalPlan());
        double[] old = Arrays.copyOf(saved, Bank.CAPITAL_RECORD);
        back.restoreCapitalRecord(old); // A warm load: it forgets the city it had been playing.
        equityAt(back, back.minimumEquity() * .99);
        back.setMonth(80);
        back.initializePayoutStance();
        check("an old record under its minimum starts a plan from its own equity", back.onCapitalPlan() && back.adequateCapitalMonths() == 0);
        back.restoreCapitalRecord(old);
        equityAt(back, back.targetEquity() * 1.1);
        back.initializePayoutStance();
        check("...and one over it starts none", !back.onCapitalPlan() && back.payoutStance() != Bank.Payout.UNDER_MINIMUM);
        back.restoreCapitalRecord(saved);
        back.reset();
        Bank fresh = new Bank();
        fresh.reset();
        check("a new city's bank carries none of it", !back.onCapitalPlan() && back.adequateCapitalMonths() == 0
                && Arrays.equals(back.capitalRecordToSave(), fresh.capitalRecordToSave()));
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
     * writer, after the first resolve and the dividend. Cash leaves the requested equity
     * after that loss; nothing of the plan is set by hand.
     */
    static double lateDeskClose(Game g, double equityAfterMark) {
        Bank b = g.getBank();
        double shock = Math.max(b.topEquity(), Math.max(Math.abs(b.equity()), b.minimumEquity())) * Bank.RESTORATION_MONTHS;
        b.restoreSecurities(b.getSecurities() + shock);
        equityAt(b, shock + equityAfterMark);
        check("fixture: before the late desk loss the native bank is solvent and above target",
                !b.isInsolvent() && b.equity() > b.targetEquity());
        SaveFileCheck.quietly(g::toggleNextMonth);
        System.out.printf("native m%d late mark %.9f equity %.9f minimum %.9f target %.9f stance %s plan %d%n",
                g.getMonth(), b.getMarkChange(), b.equity(), b.minimumEquity(), b.targetEquity(),
                b.payoutStance().name().toLowerCase(java.util.Locale.ROOT), b.adequateCapitalMonths());
        check("fixture: the native exchange's hard mark writer booked the late loss", b.getMarkChange() < -shock / 2);
        return shock;
    }

    /**
     * Solve the fixture's cash, not the assertion: what the month costs a young bank can
     * exceed half its minimum. Fresh copies of one snapshot bound the raw equity the month
     * closes at; neither the plan nor the offer chooses a try, and BUTTON on the copies
     * shows a negative result instead of hiding it with a rescue.
     */
    static void lateCloseAt(Game g, java.util.function.Predicate<Bank> there, java.util.function.ToDoubleFunction<Bank> aim) throws java.io.IOException {
        SaveFileCheck.quietly(() -> g.saveGame(SaveFileCheck.HAND_SLOT, "late mark fixture"));
        g.awaitSaves();
        double afterMark = aim.applyAsDouble(g.getBank());
        for (int attempt = 0; attempt < 3 * Bank.RESTORATION_MONTHS; attempt++) {
            Game probe = new Game(GameFiles.scratch("bank-late-mark-bound"));
            SaveFileCheck.copyBankSave(g, probe);
            SaveFileCheck.quietly(() -> probe.loadGameSave(SaveFileCheck.HAND_SLOT));
            probe.setRescueMode(TreasuryFund.RescueMode.BUTTON);
            lateDeskClose(probe, afterMark);
            Bank b = probe.getBank();
            if (!b.isInsolvent() && b.equity() > 0 && there.test(b)) break;
            afterMark += aim.applyAsDouble(b) - b.equity();
        }
        lateDeskClose(g, afterMark);
    }

    /** A month that closes under the minimum, its bank solvent. */
    static void lateUnderClose(Game g) throws java.io.IOException {
        lateCloseAt(g, b -> b.equity() < b.minimumEquity(), b -> b.minimumEquity() / 2);
        Bank b = g.getBank();
        check("fixture: the native close is under the minimum, the bank solvent", b.equity() > 0 && b.equity() < b.minimumEquity());
    }

    /** A month that closes between the minimum and the target. */
    static void bandClose(Game g) throws java.io.IOException {
        lateCloseAt(g, b -> b.equity() > b.minimumEquity() && b.equity() < b.targetEquity(), BankStanceCheck::mid);
        Bank b = g.getBank();
        check("fixture: the native close is between the minimum and the target", b.equity() > b.minimumEquity() && b.equity() < b.targetEquity());
    }

    /** A month that closes far over the target. */
    static void adequateNativeClose(Game g) {
        Bank b = g.getBank();
        equityAt(b, Math.max(b.topEquity(), b.targetEquity()) * Bank.RESTORATION_MONTHS);
        SaveFileCheck.quietly(g::toggleNextMonth);
        check("fixture: the native adequate close really finishes above target", b.equity() > b.targetEquity());
    }

    static void nativeReads(Game g) {
        Bank b = g.getBank();
        double[] before = b.capitalRecordToSave();
        double[] lines = b.monthLinesToSave();
        double[] pools = MoneyAudit.pools(g);
        boolean pending = g.isPreferredOfferPending();
        for (int read = 0; read < 20; read++) {
            b.payoutDecision(); b.status(); b.lendingStance();
            g.isPreferredOfferPending(); g.preferredOfferSize(); g.preferredOfferShortBy();
            PolicyPreview.realDepositRateAt(g, .05);
            PolicyPreview.spendFactorAt(g, .05);
            PolicyPreview.taxTake(g, g.getEconomyManager().getTaxPolicy());
            PolicyPreview.ruleAt(g, DebtManager.Strictness.values()[0]);
        }
        check("native reads and the policy preview leave the plan, the month's lines, the offer and every pool as they were",
                Arrays.equals(before, b.capitalRecordToSave()) && Arrays.equals(lines, b.monthLinesToSave())
                        && Arrays.equals(pools, MoneyAudit.pools(g)) && pending == g.isPreferredOfferPending());
    }

    /** The credit desk's rule at the month just played: what its bank's live capital gave it, never the plan. */
    static void deskLends(Game g, String when) {
        BusinessDebtManager credit = g.getEconomyManager().getBusinessDebtManager();
        check(when + " the credit desk lends freely on the plan", g.getBank().onCapitalPlan()
                && credit.getCapitalGrowth() == Double.POSITIVE_INFINITY && !credit.isKeepGoingOnly());
    }

    static void nativeClose() throws java.io.IOException {
        System.out.println("--- 7. a played city: the offer stands with the plan, and only distributions wait ---");
        Game pending = nativeCity("pending");
        Bank b = pending.getBank();
        check("fixture: the bank stands, its common shares issued", b.getBranches() > 0
                && pending.getEquity().getShares(Equity.BANK) > 0 && b.minimumEquity() > 0);
        adequateNativeClose(pending);
        check("fixture: off the plan it pays its owners", !b.onCapitalPlan() && b.getDividendsPaid() > 0);
        lateUnderClose(pending);
        check("a late native loss is on the plan and posts its offer on that very close",
                b.equity() > 0 && b.equity() < b.minimumEquity() && b.onCapitalPlan() && pending.isPreferredOfferPending());
        check("...after the dividend of a month that began off it, paid where main pays it", b.getDividendsPaid() > 0
                && pending.getEquity().getDividendThisMonth(Equity.BANK) == b.getDividendsPaid());
        check("the offer is main's size of the need", pending.preferredOfferSize() == Math.max(Bank.PREFERRED_MIN_SHARE * b.getWeightedBook(),
                Math.min(Bank.PREFERRED_MAX_SHARE * b.getWeightedBook(), b.recapitalisationNeeded())));
        nativeReads(pending);
        int made = pending.getFund().getOffersMade();
        adequateNativeClose(pending);
        check("over its target on the plan: the offer stands, asks for nothing, and pressed, stays",
                b.onCapitalPlan() && pending.isPreferredOfferPending() && pending.preferredOfferSize() == 0
                        && pending.preferredOfferShortBy() == 0 && !pending.acceptPreferredOffer() && pending.isPreferredOfferPending());
        check("...and nothing is paid to the owners", b.getDividendsPaid() == 0 && pending.getEquity().getDividendThisMonth(Equity.BANK) == 0);
        adequateNativeClose(pending);
        deskLends(pending, "a month begun over its target,");
        bandClose(pending);
        check("between its minimum and its target the same offer stands and asks for what it is short of the target",
                b.onCapitalPlan() && pending.isPreferredOfferPending() && pending.preferredOfferSize() > 0
                        && pending.preferredOfferSize() == Math.max(Bank.PREFERRED_MIN_SHARE * b.getWeightedBook(),
                        Math.min(Bank.PREFERRED_MAX_SHARE * b.getWeightedBook(), b.targetEquity() - b.equity())));
        lateUnderClose(pending);
        check("a close under again starts the year again, the same offer still there", b.adequateCapitalMonths() == 0
                && pending.isPreferredOfferPending() && pending.getFund().getOffersMade() == made);
        for (int closes = 1; closes <= Bank.RESTORATION_MONTHS; closes++) {
            adequateNativeClose(pending);
            boolean ends = closes == Bank.RESTORATION_MONTHS;
            check("native close " + closes + " over the minimum " + (ends ? "ends the plan and its offer" : "keeps both, and pays nothing"),
                    b.onCapitalPlan() == !ends && pending.isPreferredOfferPending() == !ends && b.getDividendsPaid() == 0);
        }
        adequateNativeClose(pending);
        check("released, the next month pays its owners again", b.getDividendsPaid() > 0
                && pending.getEquity().getDividendThisMonth(Equity.BANK) == b.getDividendsPaid());

        Game declined = nativeCity("declined");
        Bank d = declined.getBank();
        lateUnderClose(declined);
        check("fixture: an offer to decline", declined.isPreferredOfferPending());
        declined.declinePreferredOffer();
        for (int month = 1; month <= TreasuryFund.OFFER_AGAIN_MONTHS; month++) {
            bandClose(declined);
            boolean quarter = month == TreasuryFund.OFFER_AGAIN_MONTHS;
            check("declined, " + month + " month" + (month == 1 ? "" : "s") + " on, over its minimum on the plan: " + (quarter ? "it asks again" : "it does not ask"),
                    d.onCapitalPlan() && !d.isUnderMinimum() && declined.isPreferredOfferPending() == quarter);
        }
        declined.declinePreferredOffer();
        for (int month = 1; month <= TreasuryFund.OFFER_AGAIN_MONTHS; month++) adequateNativeClose(declined);
        check("a quarter on, at its target, there is nothing to ask for", d.onCapitalPlan() && !declined.isPreferredOfferPending());
        nativeReads(declined);

        Game bought = nativeCity("accepted");
        Bank a = bought.getBank();
        lateUnderClose(bought);
        check("the city buys the offer at its size", bought.isPreferredOfferPending() && bought.preferredOfferSize() > 0 && bought.acceptPreferredOffer());
        double preferred = a.preferredOutstanding();
        for (int month = 1; month <= TreasuryFund.OFFER_AGAIN_MONTHS + 1; month++) bandClose(bought);
        check("bought, past the quarter and over its minimum, it does not ask again on the plan", a.onCapitalPlan()
                && !bought.isPreferredOfferPending() && a.preferredOutstanding() == preferred);
        check("...the preferred's dividend accruing, unpaid", a.getPreferredArrears() > 0 && a.getPreferredDividendsThisMonth() == 0);
        lateUnderClose(bought);
        check("...and under its minimum again, it does", bought.isPreferredOfferPending());
        nativeReads(bought);

        for (TreasuryFund.RescueMode mode : TreasuryFund.RescueMode.values()) {
            Game failed = nativeCity("late-resolution-" + mode);
            failed.setRescueMode(mode);
            Bank f = failed.getBank();
            String on = mode == TreasuryFund.RescueMode.AUTOMATIC ? " (the rescue automatic)" : " (the rescue on the button)";
            lateUnderClose(failed);
            check("fixture: on its plan before the failure" + on, f.onCapitalPlan() && failed.isPreferredOfferPending());
            int failures = f.getFailures();
            double hole = Math.max(f.topEquity(), Math.abs(f.equity())) * Bank.RESTORATION_MONTHS;
            lateDeskClose(failed, -hole / 2);
            check("a late failure is counted in its own month, and ends the plan and its offer" + on,
                    f.getFailures() == failures + 1 && !f.onCapitalPlan() && !failed.isPreferredOfferPending());
            if (mode == TreasuryFund.RescueMode.AUTOMATIC) {
                check("resolved the same month, it reads as it stands, not under its minimum", !f.isInsolvent()
                        && f.equity() >= f.minimumEquity() && f.payoutStance() == f.capitalStanceNow());
            } else {
                check("on the button it reads broken", f.isInsolvent() && f.payoutStance() == Bank.Payout.FAILED);
                SaveFileCheck.quietly(failed::resolveBank);
                check("...and the press that resolves it is read at once, before any close", !f.isInsolvent()
                        && f.payoutStance() != Bank.Payout.FAILED && f.payoutStance() == f.capitalStanceNow());
                equityAt(f, -1);
                check("...as is one that breaks it", f.payoutStance() == Bank.Payout.FAILED);
            }
        }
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
        System.out.println("--- 8. the month's hot money raises the minimum, and that same close reads it ---");
        Game g = nativeCity("late-minimum");
        g.getDebtManager().setPolicyRate(DebtManager.MAX_POLICY_RATE);
        SaveFileCheck.quietly(() -> g.saveGame(SaveFileCheck.HAND_SLOT, "late minimum fixture"));
        g.awaitSaves();
        double afterMark = g.getBank().minimumEquity();
        boolean bounded = false;
        for (int attempt = 0; attempt < 3 * Bank.RESTORATION_MONTHS; attempt++) {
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
        check("fixture: the native hot-money writer arrived and raised the minimum after the late desk loss",
                g.getCapitalFlows().getArrived() > 0 && g.getCapitalFlows().getDeparted() == 0
                        && b.getHotMoneyIn() == g.getCapitalFlows().getArrived() && b.getHotMoneyOut() == 0
                        && b.getForeignDeposits() == g.getCapitalFlows().getStock()
                        && b.minimumEquity() > without && b.equity() >= without);
        check("the close is on the plan and posts its offer, over the minimum before the arrival",
                b.equity() > 0 && b.equity() < b.minimumEquity() && b.onCapitalPlan() && g.isPreferredOfferPending()
                        && b.wantsPreferred() && b.preferredOfferSize() > 0);
    }

    public static void main(String[] args) throws Exception {
        straddling();
        entryAndRelease();
        distributions();
        lending();
        offers();
        savedHold();
        nativeClose();
        lateMinimum();
        System.out.println(fails == 0 ? "BankStanceCheck ALL OK" : "BankStanceCheck FAIL " + fails);
        System.exit(fails == 0 ? 0 : 1);
    }
}
