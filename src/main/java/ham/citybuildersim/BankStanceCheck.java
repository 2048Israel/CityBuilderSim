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

    public static void main(String[] args) throws Exception {
        straddling();
        releaseAndReads();
        offers();
        savedHold();
        System.out.println(fails == 0 ? "BankStanceCheck ALL OK" : "BankStanceCheck FAIL " + fails);
        System.exit(fails == 0 ? 0 : 1);
    }
}
