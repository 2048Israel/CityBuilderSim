package ham.citybuildersim;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * The budget's lines as Government's Revenue and Spending list them (UX20, docs/queue/UX20.md 4 and 8): every
 * line a figure NationalAccounts keeps, in the order the pages have always drawn them, and which of what came in
 * is a tax.
 *
 * <p>WHY. The two lists were the screen's (GovernmentScreen.revenueNames(), revenueAmounts(), spendingNames(),
 * spendingAmounts(), 0.7.31 to 0.9.262), and UX20 draws the month as a flow (GovernmentFlow) and puts what is not a
 * tax apart (mockup 10). Three readers of one list want it in the model, where a check reads it without the toolkit
 * and the flow, the rows and the head cannot list different lines. The lists add up to the totals under them
 * (NationalAccounts.getTotalRevenue(), getTotalExpenses()); BooksPanelCheck holds that.
 *
 * <p>Pure: reads the accounts handed in and changes nothing.
 */
public final class BudgetLines {
    private BudgetLines() { }

    /** One line: its name as the pages print it, its month's amount in the game's thousands, and whether it is a tax. */
    public record Line(String name, double amount, boolean tax) { }

    /** Revenue's line names, in the order the list and the ring have always kept (a new line goes on the end). */
    public static final List<String> REVENUE = List.of("Business tax", "Sales tax", "Wage tax",
            "Property tax", "Pension contributions", "EI premiums", "Utility income",
            "Healthcare fees", "School fees", "Land sold", "Health premiums",
            "Student loan interest", "Central bank remittance", "Mortgage insurance premiums",
            "Transfer from the fund", "Transit fares", "Crude sold from the reserve", "Fuel duty", "Port dues",
            "Capital gains tax", "Dividend tax", "Unclaimed estates and receipts");

    /**
     * Which of Revenue's lines are taxes: what a rate on Policy › Taxes levies, on profit, sales, pay, property, a
     * gain, a dividend, fuel or a berth. The rest came in without a tax (mockup 10's "Not taxes"): the services'
     * own charges, the central bank's profit, what was sold, the fund's transfer, the insurance's premiums, the
     * graduates' interest and what nobody claimed. ★ UX20: the levies on pay (contributions, EI and health premiums)
     * count as taxes, because a rate on Policy sets each.
     */
    public static final Set<String> TAXES = Set.of("Business tax", "Sales tax", "Wage tax", "Property tax",
            "Pension contributions", "EI premiums", "Health premiums", "Fuel duty", "Port dues",
            "Capital gains tax", "Dividend tax");

    /** Spending's line names, in the order the list and the ring have always kept. */
    public static final List<String> SPENDING = List.of("Pensions", "EI", "Student grants", "Healthcare", "Education",
            "Police and prisons", "Buildings", "Land bought", "Interest on the city's paper",
            "Interest to the central bank", "Subsidies", "Mortgage insurance claims", "Food assistance",
            "Transit", "Repairs", "Arrears paid down", "Crude for the reserve",
            "Inflation uplift on linked bonds", "Patent licences", "Research", "Fees nobody paid");

    /** Revenue's amounts, a line each in REVENUE's order: together NationalAccounts.getTotalRevenue(). */
    public static List<Double> revenueAmounts(NationalAccounts na) {
        return List.of(
                na.getTaxBusiness() + na.getTaxIndustrial(),
                na.getTaxSales(),
                na.getTaxWage(),
                na.getPropertyTax(),
                na.getContributions(),
                na.getEiPremiums(),
                na.getUtilityIncome(),
                na.getHealthFees(),
                na.getEducationFees(),
                na.getLandSales(),
                na.getHealthPremiums(),
                na.getStudentLoanInterest(),
                na.getCentralBankRemittance(),
                na.getMortgagePremiums(),
                na.getFundTransfer(),
                na.getTransitFares(),
                na.getReserveCrudeSold(),
                na.getFuelDuty(),
                na.getPortDues(), na.getCapitalGainsTax(), na.getDividendTax(), na.getUnclaimedReceipts());
    }

    /** Spending's amounts, a line each in SPENDING's order: together NationalAccounts.getTotalExpenses(). */
    public static List<Double> spendingAmounts(NationalAccounts na) {
        return List.of(
                na.getPensions(),
                na.getEiBenefits(),
                na.getStudentGrants(),
                na.getHealthSpending(),
                na.getEducationSpending(),
                na.getSafetySpending(),
                na.getCapitalSpending(),
                na.getLandPurchases(),
                na.getInterestExpense(),
                na.getCentralBankInterest(),
                na.getSubsidies(),
                na.getMortgageClaims(),
                na.getFoodAssistance(),
                na.getTransitSpending(),
                na.getCityRepairs(),
                na.getArrearsPaid(),
                na.getReserveCrudeBought(),
                na.getInflationUplift(),
                na.getPublicIpCharges(),
                na.getResearchSpending(),
                na.getFeesUnpaid());
    }

    /** Revenue's lines, named and marked, in REVENUE's order. */
    public static List<Line> revenue(NationalAccounts na) {
        List<Double> amounts = revenueAmounts(na);
        List<Line> out = new ArrayList<>(REVENUE.size());
        for (int i = 0; i < REVENUE.size(); i++) out.add(new Line(REVENUE.get(i), amounts.get(i), TAXES.contains(REVENUE.get(i))));
        return out;
    }

    /** Spending's lines, in SPENDING's order (none is a tax). */
    public static List<Line> spending(NationalAccounts na) {
        List<Double> amounts = spendingAmounts(na);
        List<Line> out = new ArrayList<>(SPENDING.size());
        for (int i = 0; i < SPENDING.size(); i++) out.add(new Line(SPENDING.get(i), amounts.get(i), false));
        return out;
    }

    /** What the taxes took in this month: Revenue's tax lines together. */
    public static double taxes(NationalAccounts na) {
        double sum = 0;
        for (Line l : revenue(na)) if (l.tax()) sum += l.amount();
        return sum;
    }

    /** ...and what came in that is not a tax: the rest of getTotalRevenue(). */
    public static double notTaxes(NationalAccounts na) {
        double sum = 0;
        for (Line l : revenue(na)) if (!l.tax()) sum += l.amount();
        return sum;
    }

    /** The gains the month's result carries below the operating lines, no cash (NationalAccounts.getBalance()): their names. */
    public static final String RETIRED_GAIN = "Gain (loss) on debt retired", EXCHANGE_GAIN = "Exchange gain (loss) on foreign debt",
            CUSTODY_GAIN = "Gain (loss) on its own paper come to it";

    /** ...and their amounts, in that order: getBalance() less what came in and plus what was paid out. */
    public static List<Line> gains(NationalAccounts na) {
        return List.of(new Line(RETIRED_GAIN, na.getRetiredGain(), false),
                new Line(EXCHANGE_GAIN, na.getDebtExchangeGain(), false),
                new Line(CUSTODY_GAIN, na.getCustodyDebtGain(), false));
    }
}
