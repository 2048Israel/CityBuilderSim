package ham.citybuildersim;

import java.util.ArrayList;
import java.util.List;

/** Detail rows and bar scales on the commercial bank's pages. */
public final class BankView {

    private BankView() { }

    /** Whether a monetary amount warrants its own detail row. */
    public static boolean showsMoneyDetail(double amount, double moneyUnit) {
        return Math.abs(amount) > 1e-9 / moneyUnit;
    }

    /** The income statement carries a gains line when either month had a gain or a loss. */
    public static boolean showsGains(Bank bank, Bank.Line line, double moneyUnit) {
        return showsMoneyDetail(bank.thisMonth(line), moneyUnit) || showsMoneyDetail(bank.lastMonth(line), moneyUnit);
    }

    /** A sector's balance on a lending line, this month and a year ago. */
    public record SectorDebt(String sector, double now, double then) { }

    /** The rows in a business loan or interim financing breakdown. */
    public static List<SectorDebt> sectorDebts(Bank bank, Bank.Sheet line, boolean known, double moneyUnit) {
        if (line != Bank.Sheet.BUSINESS_LOANS && line != Bank.Sheet.INTERIM) return List.of();
        List<SectorDebt> rows = new ArrayList<>();
        for (int s = 0; s < Sectors.KEYS.length; s++) {
            double now = line == Bank.Sheet.INTERIM ? bank.getInterimToSector(s) : bank.getLoansToSector(s);
            double then = line == Bank.Sheet.INTERIM ? bank.yearAgoInterimToSector(s) : bank.yearAgoLoansToSector(s);
            if (showsMoneyDetail(now, moneyUnit) || (known && showsMoneyDetail(then, moneyUnit))) {
                rows.add(new SectorDebt(Sectors.KEYS[s], now, then));
            }
        }
        return rows;
    }

    /** Common scale for the bank's branch and payout bars, with room above the larger amount. */
    public static double moneyBarScale(double first, double second, double moneyUnit) {
        return Math.max(Math.max(first, second), 1e-9 / moneyUnit) * 1.05;
    }
}
