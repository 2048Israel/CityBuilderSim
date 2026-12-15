package ham.citybuildersim;

/**
 * The figures a household's books draw on People's Household money (HHS1), docked beside the panel and in Wide: the shares of
 * take-home, the months owed, the ledger's gap from the month derived from the tier's totals, a tier's take-home, the plan held
 * below the want, a cell's part of the city's households and people, what one of them is worth with every debt off, and the month's
 * shortfall with the months of savings behind it.
 *
 * WHY (REV-HHS1 delta 3's 1). Until then PeopleScreen worked these out itself: each share a division of two figures in dollars, the
 * months owed the debt over the take-home, the gap a subtraction, a tier's take-home a sum of two of its rows, the plan's cap a
 * comparison of two money figures. The house rule is that a screen formats and the model says; every figure here is a public
 * getter's (Household, HouseholdAccounts.Statement, HouseholdAccounts' rows, HouseholdBalance's cells) put together, never a
 * formula of the month's own. The screen's arithmetic left is formatting: a share as a percentage, model money as dollars, a bar
 * part's width, and whether a figure rounds to nothing.
 *
 * Money is the model's, thousands a household. Pure: it reads the city and changes nothing.
 */
public final class HouseholdBooks {

    /** Half a dollar, in the model's thousands: a plan this much below the want, or a bill this much unfunded, is not a rounding. */
    public static final double HALF_DOLLAR = .0005;

    /** A dollar, in the model's thousands: the least two take-homes may differ by and be two figures (the gap's rule, with GAP_SHARE). */
    public static final double DOLLAR = .001;

    /** The part of take-home two take-homes may differ by and still be one figure, read with DOLLAR (whichever is larger). */
    public static final double GAP_SHARE = .01;

    /** A whole below this has nothing to be a part of: the share is NaN (the screen's dash). Thousands, so a billionth of a dollar. */
    public static final double NO_WHOLE = 1e-12;

    private final Household ledger;
    private final boolean family;
    private final double income, tax, takeHome, bills, fees, shopping, left, worth, shortfall, cover;

    private HouseholdBooks(Household ledger, boolean family, double income, double tax, double takeHome, double bills, double fees,
                           double shopping, double left, double worth, double shortfall, double cover) {
        this.ledger = ledger;
        this.family = family;
        this.income = income;
        this.tax = tax;
        this.takeHome = takeHome;
        this.bills = bills;
        this.fees = fees;
        this.shopping = shopping;
        this.left = left;
        this.worth = worth;
        this.shortfall = shortfall;
        this.cover = cover;
    }

    /**
     * A family's books: the month is its statement (income, tax, rent, fees, shopping, left), the ledger its cell's, `cover` the model's
     * months of cover for the cell (HouseholdBalance.monthsOfCover(), the matrix's own), the shortfall what the statement leaves below nothing.
     */
    public static HouseholdBooks of(HouseholdBalance bal, HouseholdAccounts.Statement s, Household ledger, double cover) {
        return new HouseholdBooks(ledger, true, s.income(), s.tax(), s.takeHome(), s.rent(), s.fees(), s.shopping(), s.left(),
                worthOf(bal, ledger), Math.max(0, -s.left()), cover);
    }

    /**
     * The books of a kind outside the families: no statement, so the month is the ledger's own. Its money to spend is both what comes
     * in and take-home (no tax is drawn off it here), its bills are Household.bills(), its spending the plan; it keeps no figure for
     * what is left after the plan, so left() is NaN. Its shortfall and months of cover are the matrix's and the grid's: the retired
     * through their statement at the tier they left (HouseholdAccounts.cellStatement(), HouseholdBalance.monthsOfCover(), as the
     * matrix's retired cell), everybody else against a full basket (afterFixed() less subsistence(), the grid's row), their savings over
     * the shortfall by monthsOfCover()'s own rule (coverOf()).
     */
    public static HouseholdBooks outside(HouseholdBalance bal, HouseholdAccounts hh, FamilyModel families, Household ledger) {
        double short_, cover;
        FamilyStructure shape = ledger.shape();
        PayTier former = ledger instanceof RetiredHousehold r ? r.formerTier() : null;
        if (former != null && hh != null && families != null) {
            short_ = Math.max(0, -hh.cellStatement(families, shape, former).left());
            cover = bal.monthsOfCover(families, hh, shape, former);
        } else {
            double month = ledger.afterFixed() - ledger.subsistence();
            short_ = Math.max(0, -month);
            cover = coverOf(ledger.savings(), month);
        }
        return new HouseholdBooks(ledger, false, ledger.disposable(), 0, ledger.disposable(), ledger.bills(), 0, ledger.planned(), Double.NaN,
                worthOf(bal, ledger), short_, cover);
    }

    /** What one of them is worth with every debt off: financialAssets() less the cards (debt()) and the student loan (studentDebt()). */
    public static double worthOf(HouseholdBalance bal, Household c) {
        return bal.financialAssets(c) - c.debt() - c.studentDebt();
    }

    /** The other financial holdings at the same marks as financialAssets(). */
    public static double paperAndAbroad(HouseholdBalance bal, Household cell) {
        return bal.paperValue(cell) + bal.bondsValue(cell) + bal.abroadValue(cell);
    }

    /** Share of the baskets needed at the last sale that the household got. */
    public static double basketsShare(Household c) { return part(c.groceriesGot(), c.groceriesNeed()); }

    /** The working tier's mean, each stage and shape counted by households, including those with negative worth. */
    public static double meanWorth(HouseholdBalance bal, PayTier tier) {
        double homes = 0, worth = 0;
        for (Household c : bal.cells()) {
            if (c.tier() != tier || !(c.households() > 0)) continue;
            homes += c.households();
            worth += c.households() * worthOf(bal, c);
        }
        return homes > 0 ? worth / homes : Double.NaN;
    }

    /**
     * Months of cover by HouseholdBalance.monthsOfCover()'s own rule, for a ledger with no matrix cell: what they have put by over what the
     * month leaves below nothing; infinite where it leaves nothing short, 0 short with nothing put by.
     */
    public static double coverOf(double savings, double month) {
        return month >= 0 ? Double.POSITIVE_INFINITY : Math.max(0, savings) / -month;
    }

    public Household ledger()  { return ledger; }
    /** True for a family's books (a statement behind them), false for a kind outside the families. */
    public boolean family()    { return family; }
    public double income()     { return income; }
    public double tax()        { return tax; }
    /** What the shares are of: the statement's take-home (Statement.takeHome()), or the ledger's money to spend outside the families. */
    public double takeHome()   { return takeHome; }
    /** Rent for a family; Household.bills() (rent, fees and interest) outside the families. */
    public double bills()      { return bills; }
    public double fees()       { return fees; }
    /** The statement's shopping for a family; the plan (Household.planned()) outside the families. */
    public double shopping()   { return shopping; }
    /** What the month leaves; NaN outside the families. */
    public double left()       { return left; }
    /** What one of them is worth, every debt off (worthOf()): the savings and holdings at their marks, less the cards and the student loan. */
    public double worth()      { return worth; }
    /** What the month leaves them short, 0 where it is not: the statement's for a family, the matrix's or the grid's outside the families. */
    public double shortfall()  { return shortfall; }
    /** How many months what they have put by carries that shortfall: infinite where never short, NaN where nobody lives (monthsOfCover()). */
    public double cover()      { return cover; }

    private static double part(double part, double whole) { return Math.abs(whole) < NO_WHOLE ? Double.NaN : part / whole; }

    /** Tax and contributions over what they earn; NaN with nothing earned. */
    public double taxShare()      { return part(tax, income); }
    /** The bills (rent, for a family) over take-home; NaN with no take-home. */
    public double billsShare()    { return part(bills, takeHome); }
    public double feesShare()     { return part(fees, takeHome); }
    public double shoppingShare() { return part(shopping, takeHome); }
    /** What the month leaves over take-home; NaN outside the families, or with no take-home. */
    public double keepShare()     { return part(left, takeHome); }
    /** What they owe lenders (Household.debt()) in months of take-home; NaN with no take-home. */
    public double monthsOwed()    { return part(ledger.debt(), takeHome); }

    /** The ledger's own take-home, as it was written during the month (Household.disposable()). */
    public double ledgerTakeHome() { return ledger.disposable(); }
    /** How far the ledger's take-home is from the month's (either way): 0 outside the families, where the two are one. */
    public double ledgerApart()    { return family ? Math.abs(ledger.disposable() - takeHome) : 0; }
    /** True where the two differ by more than a rounding: a dollar, or GAP_SHARE of take-home if that is more. */
    public boolean ledgerDiffers() { return ledgerApart() > Math.max(DOLLAR, Math.abs(takeHome) * GAP_SHARE); }

    /** A ledger's plan held more than half a dollar below its want (Household.planned() against want()). */
    public static boolean planBelowWant(Household c) { return c.planned() < c.want() - HALF_DOLLAR; }
    /** A ledger's plan held below the want with no bill left unfunded: Household.plan() stopped it at what they could pay for. */
    public static boolean planCapped(Household c)    { return planBelowWant(c) && c.unfunded() <= HALF_DOLLAR; }
    /** Fewer baskets got at the last sale than were needed (groceriesGot() under groceriesNeed()). */
    public static boolean groceriesShort(Household c) { return c.groceriesGot() < c.groceriesNeed() * (1 - 1e-9); }

    /** A cell's households over every cell's; NaN in a city with none. */
    public static double householdsShare(HouseholdBalance bal, Household cell) {
        double all = 0;
        for (Household c : bal.cells()) all += c.households();
        return all < 1e-9 ? Double.NaN : cell.households() / all;
    }

    /** A cell's people over every cell's; NaN in a city with none. */
    public static double peopleShare(HouseholdBalance bal, Household cell) {
        double all = 0;
        for (Household c : bal.cells()) all += c.people();
        return all < 1e-9 ? Double.NaN : cell.people() / all;
    }

    /**
     * A pay tier's take-home: the row's take-home before the food vouchers (getRowDisposable()) and the vouchers (rowFoodHelp()),
     * which the accounts keep apart; the flow's take-home band is the same sum.
     */
    public static double tierTakeHome(HouseholdAccounts hh, int row) {
        return hh.getRowDisposable(row) + hh.rowFoodHelp(row);
    }
}
