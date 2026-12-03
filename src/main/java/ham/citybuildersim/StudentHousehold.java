package ham.citybuildersim;

/**
 * Full-time students, as one ledger.
 *
 * Jerus, 2026-09-11, asked where the students go now the out of work have
 * books of their own: "new category". They were counted as unemployed -
 * PopulationManager.getUnemployed() never took them off the workforce - and
 * lived in family households whose tier's wages they shared.
 *
 * WHAT A STUDENT LIVES ON, per Jerus: their own savings, a grant, and a
 * student loan. The grant is the Canada Student Grant ($525 a month of study,
 * 2026-27), paid by the treasury - by default as a share of the unskilled
 * wage until 0.7.19, and since then as that $525 in founding money kept up
 * with the price index (TaxPolicy, THE GRANT FOLLOWS PRICES); since
 * 2026-09-21 it is whatever TaxPolicy's grant basis and amount strike (a
 * share of the wage, a fixed sum, a share of last month's surplus, a share
 * of the course's tuition). The loan is the treasury's too
 * and, for now, it never runs out - "can't run out, for now" - so where a
 * family would go to the bank's credit line and then go without, a student
 * draws a loan for whatever is still short. They pay their own tuition. The
 * loan is carried into a family when they graduate, and repaid there out of
 * wages, with interest at the city's rate from then and not before; see
 * WorkingHousehold.studentRepayment() and Household's THE LOAN'S RATE.
 *
 * They live in a home of their own, like the unemployed - a studio, or five
 * to a home with other students.
 */
public class StudentHousehold extends Household {

    /** A loan that covers anything is the plan's to count on; large, not infinite, so the arithmetic stays finite. */
    private static final double UNLIMITED = 1e15;
    /** Derived city context, also supplied after a load; no independent saved monetary stock. */
    private java.util.function.DoubleSupplier moneyUnit = () -> 1;
    void setMoneyUnitSource(java.util.function.DoubleSupplier source){moneyUnit=source==null?()->1:source;}

    public StudentHousehold() {
        super(null);
    }

    @Override public PayTier tier()      { return null; }
    @Override public int row()           { return STUDENT_ROW; }
    @Override public boolean isRetired() { return false; }
    @Override public int grownUps()      { return 1; }
    @Override public int size()          { return 1; }

    @Override public String label() { return "Full-time students"; }
    @Override public String key()   { return "STUDENT"; }

    /**
     * The student loan: whatever is still short, from the treasury, at no interest while they study. Every city makes these loans from
     * founding (OP1); OP2 retires the dormant opening flag left by that change.
     */
    @Override
    protected double fundShortfall(double still, double disposablePer) {
        if (!(still > 0)) return 0;
        studentBorrowed += still;
        studentDebt += still;
        return still;
    }

    @Override protected double planningRoom() { return UNLIMITED/moneyUnit.getAsDouble(); }
}
