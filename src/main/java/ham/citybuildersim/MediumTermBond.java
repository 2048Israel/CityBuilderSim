package ham.citybuildersim;

/**
 * The amortizing bond: the workhorse of municipal finance - at 5 to 30 years in
 * fives, one coupon, each sale its own line (CD2). It was the serial bond; the
 * class keeps its name (spec-city-debt.md, star 3).
 *
 * A single issue is really a stack of maturities. A city raising $10M over ten
 * years does not sell one bond due in 2036; it sells a slice due each year, and
 * pays each slice off as it comes. Principal falls the whole way, so the coupon
 * falls with it, and there is no balloon at the end because there is no lump
 * left to balloon.
 *
 * WHAT THIS REPLACES, AND WHY IT MATTERS MORE THAN IT SOUNDS
 *
 * This was a bullet: coupon on the full face for the whole term, then the entire
 * face out of the treasury in one month. Two things follow from amortising
 * instead, and the second is the one worth having:
 *
 *   1. The city's debt actually goes DOWN as it pays. Outstanding principal is
 *      what the rate curve prices against (getPricedDebt), so a serial bond
 *      gently improves the city's credit over its life, where a bullet held the
 *      rate up until the day it vanished.
 *   2. The coupon falls every year. A serial bond starts dearer than a bullet of
 *      the same size and ends far cheaper, which is exactly the real trade and
 *      is now a real decision against the term bond.
 *
 * ANNUAL SLICES, MONTHLY COUPON, which is how these are actually structured -
 * principal on an anniversary, interest every period on whatever is still out.
 *
 * ONE COUPON, THE STOP (CD2). The coupon used to be the curve's rate for the
 * final maturity, charged on every slice - 7 to 24 basis points too dear on a
 * rising curve. The auction sets it now: the clearing yield itself, which
 * prices the whole schedule at 100 (Auction.amortizingPer100()). An amortizing
 * line is never reopened, because its slices have already started to fall.
 *
 * NOT A MORTGAGE. Level debt service - equal total payments, like a house - is
 * the other common municipal structure and deliberately not this one: it hides
 * how much principal is left behind a flat number, and Jerus asked for the
 * mechanics to stay legible.
 */
public class MediumTermBond extends Debt {

    /** The terms an amortizing bond is sold at, in years (D3): Auction.AMORTIZING_YEARS. A bond already on the books may have any other. */
    public static final int[] YEARS = Auction.AMORTIZING_YEARS;

    /** The one of YEARS nearest this many years; the shorter on a tie. */
    public static int nearestYears(int years) {
        int best = YEARS[0];
        for (int y : YEARS) if (Math.abs(y - years) < Math.abs(best - years)) best = y;
        return best;
    }

    private double monthlyCouponRate;

    /** The one coupon, a year, that the auction set at issue (the stop itself): the screen's name for the bond, "20-year amortizing bond at 4.21%". */
    public double couponRate() {
        return monthlyCouponRate * 12;
    }

    /** Principal repaid on each anniversary. Not final: see repairAfterLoad(). */
    private double principalPerSlice;

    /** Anniversaries left to pay, including the one at maturity. */
    private int slicesRemaining;

    public MediumTermBond(double faceValue, int months, int monthStarted, double couponRate) {
        this(faceValue, months, monthStarted, couponRate, false);
    }

    /** @param foreign true for a bond written in USD. Face and slices are then USD. */
    public MediumTermBond(double faceValue, int months, int monthStarted,
                          double couponRate, boolean foreign) {
        this.foreign = foreign;
        this.faceValue = faceValue;
        this.remainingMonths = months;
        this.duration = months;
        this.monthStarted = monthStarted;
        this.outstandingPrincipal = faceValue;
        this.monthlyCouponRate = couponRate / 12;
        this.type = "SERIAL";

        // At least one slice, so a sub-year bond still repays rather than
        // running to maturity owing everything and paying nothing.
        this.slicesRemaining = Math.max(1, months / 12);
        this.principalPerSlice = faceValue / slicesRemaining;
    }

    /**
     * Rebuilds the amortisation schedule after a load.
     *
     * NEEDED BECAUSE THIS CLASS CHANGED SHAPE. A save written before the serial
     * rewrite has faceValue, remainingMonths and a coupon, and knows nothing
     * about slices - Gson fills what it finds and leaves the rest at zero, which
     * would restore a bond that owes principal and has no schedule to repay it
     * on. It would sit there paying coupon forever and never amortise.
     *
     * Derived from what IS in the save rather than from the original face, so a
     * bond reloaded halfway through its life gets slices sized to what is
     * actually left. A bullet from an older save therefore comes back as a
     * serial bond over its remaining term, which is a real change to what the
     * player owes - but the alternative is a bond that never repays at all, and
     * of the two, honest amortisation is the one that is not broken.
     */
    void repairAfterLoad() {
        if (slicesRemaining > 0 && principalPerSlice > 0) {
            return;
        }
        slicesRemaining = Math.max(1, Math.max(remainingMonths, 1) / 12);
        principalPerSlice = outstandingPrincipal / slicesRemaining;
    }

    /**
     * Coupon every month; principal on each anniversary.
     *
     * The final slice is whatever is actually left rather than
     * principalPerSlice, so rounding cannot leave a city owing $0.003 forever or
     * repaying three cents more than it borrowed.
     */
    @Override
    public void processMonth(Game game) {

        double interest = outstandingPrincipal * monthlyCouponRate;
        if (interest > 0) {
            payCoupon(game, interest);
        }

        remainingMonths--;

        boolean anniversary = (remainingMonths % 12 == 0) || remainingMonths <= 0;

        if (anniversary && slicesRemaining > 0) {
            double due = (slicesRemaining == 1)
                    ? outstandingPrincipal
                    : Math.min(principalPerSlice, outstandingPrincipal);
            payPrincipal(game, due);
            outstandingPrincipal -= due;
            slicesRemaining--;
        }
    }

    @Override
    public double getIssuePrice() {
        return faceValue;
    }

    @Override
    protected double principalOwed(){
        return outstandingPrincipal;
    }

    @Override
    public int getMaturityMonth(){
        return monthStarted+duration;
    }

    @Override
    public boolean isMatured(){
        // The last scheduled slice subtracts the full balance exactly.
        return remainingMonths <= 0 && outstandingPrincipal <= 0;
    }

    @Override
    public String getType(){
        return type;
    }

    /** On what is still out, not on the original face. */
    @Override
    protected double couponOwed(){
        return outstandingPrincipal * monthlyCouponRate;
    }

    /** How much principal is retired on each anniversary. */
    public double getPrincipalPerSlice() {
        return principalPerSlice;
    }

    public int getSlicesRemaining() {
        return slicesRemaining;
    }

    /**
     * Coupon on the declining balance, with a principal slice each anniversary.
     *
     * Walked forward month by month rather than solved, because the balance the
     * coupon is charged on changes underneath it - which is the entire
     * difference between this and a bullet, and precisely what a closed-form
     * annuity cannot see.
     */
    @Override
    protected double[] scheduleOwed() {

        if (remainingMonths <= 0) {
            return new double[0];
        }

        double[] flows = new double[remainingMonths];

        double balance = outstandingPrincipal;
        int slices = slicesRemaining;
        int monthsLeft = remainingMonths;

        for (int i = 0; i < flows.length; i++) {

            flows[i] = balance * monthlyCouponRate;

            monthsLeft--;
            boolean anniversary = (monthsLeft % 12 == 0) || monthsLeft <= 0;

            if (anniversary && slices > 0) {
                double due = (slices == 1) ? balance : Math.min(principalPerSlice, balance);
                flows[i] += due;
                balance -= due;
                slices--;
            }
        }
        return flows;
    }

    /** The coupon on the balance each month, before the slice that month repays: scheduleOwed()'s coupon, with the principal left out. */
    @Override
    protected double[] couponScheduleOwed() {
        if (remainingMonths <= 0) {
            return new double[0];
        }
        double[] flows = new double[remainingMonths];
        double balance = outstandingPrincipal;
        int slices = slicesRemaining;
        int monthsLeft = remainingMonths;
        for (int i = 0; i < flows.length; i++) {
            flows[i] = balance * monthlyCouponRate;
            monthsLeft--;
            boolean anniversary = (monthsLeft % 12 == 0) || monthsLeft <= 0;
            if (anniversary && slices > 0) {
                double due = (slices == 1) ? balance : Math.min(principalPerSlice, balance);
                balance -= due;
                slices--;
            }
        }
        return flows;
    }

    /** The amortisation slice, in the new unit. The coupon RATE does not move. */
    @Override
    protected void redenominateSchedule(double scale) {
        if (!isForeign()) principalPerSlice *= scale;
    }

    /** Part of the piece bought back (CD4, Debt.retirePart()): the slice shrinks with the balance, a dollar piece's too - it is not a change of unit. The number of slices and the coupon RATE do not move. */
    @Override
    protected void shrinkSchedule(double k) {
        principalPerSlice *= k;
    }

}
