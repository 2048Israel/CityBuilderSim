package ham.citybuildersim;

import java.util.function.Consumer;
import java.util.function.ToDoubleBiFunction;
import java.util.function.ToDoubleFunction;

/**
 * The households' balance sheet: what they have saved, what they owe, and what
 * happens in the month they cannot cover the shop.
 *
 * ==================== WHY THIS EXISTS ====================
 *
 * Retail demand was `min(storeCoverage, population)` - a headcount, with no
 * reference whatever to what anybody earned. So the shops sold the same basket
 * to an unskilled single adult on $552 and to an Elite household on $18,673,
 * and the household screen carried a five-line paragraph admitting it:
 *
 *     "Nothing in the model ties spending to income yet - rent is the same per
 *      head for everyone and so is the weekly shop - so a poor household is
 *      charged what a rich one is. Those deficits are a missing budget
 *      constraint, not a result."
 *
 * A deficit that nothing funds is money from nowhere. This is the constraint.
 *
 * ==================== THE WATERFALL ====================
 *
 * Jerus's design, and it is the right shape: a household short of money does
 * not simply eat less. It spends its savings, then it borrows, and only when
 * both are gone does it go without - at which point going without is a health
 * problem rather than an accounting one.
 *
 *     payslip  ->  rent  ->  fees (healthcare, tuition, interest)  ->  food
 *
 *     food short?   savings first, then credit, then go hungry
 *     food spare?   pay down the debt first, then bank it
 *
 *     ...and the clinic's fee is the one bill that gives way before food
 *     (2026-09-19): a household that has run through its income, its
 *     savings, its shares and its credit and would still eat less skips
 *     the care bill first, and that share of its people goes untreated.
 *     See Household.affordCare().
 *
 * Debt before hunger and repayment before saving are both deliberate: they are
 * what a household actually does, and each is the direction that makes the
 * failure arrive slowly enough for the player to see it coming. The waterfall
 * itself lives in Household.settle(); this class decides what each household
 * is handed and adds up what they did.
 *
 * ==================== SIXTY-EIGHT CELLS, NOT SEVEN ROWS ====================
 *
 * Jerus, 2026-09-10: "I need it per household and pay tier type."
 *
 * Until then the stocks were kept per pay tier - seven rows - and the header
 * here argued that the shape could not carry a stock because FamilyModel
 * rebuilds every household from scratch each month: "a stock attached to
 * 'unskilled couple with a teen' would be a stock of nothing, handed to a
 * different set of people every month." The tier survived; the shape did not.
 *
 * It does now, because the money follows the people. Every cell of the family
 * matrix is a Household object with its own savings, debt and credit line, and
 * when the monthly rebuild moves households between cells - a child ages into
 * a teen, five singles take a flatshare, a worker retires - their money moves
 * with them. See followThePeople(). What used to be seven rows of arrays is
 * sixty-eight objects (ninety-nine since HS1, a hundred and forty-one since
 * HS2's young working cells) this class holds, sums and
 * strikes; the row getters the screens read are sums of the cells, and the
 * tier is a view rather than the unit.
 *
 * ==================== PER HOUSEHOLD, NOT PER CELL ====================
 *
 * The stocks are kept PER HOUSEHOLD, which is the one decision here worth
 * arguing about. A cell total would be diluted every month the city grew: a
 * hundred arrivals would halve the average family's savings without anybody
 * spending a penny, and the screen would show a city getting poorer for
 * growing. Per household, a newcomer arrives with what a household like theirs
 * has, which is both truer and the only version whose figure means anything on
 * a screen.
 *
 * ==================== WHAT IT IS NOT ====================
 *
 * Still outside the POOLS, and reconciled against them since HL1 (2026-11-11).
 * Households have never been one of MoneyAudit's pools - wages leaving the
 * city's businesses leave the audited system, and rent and shopping arrive back
 * into it - so savings and household debt sit outside the pools' identity by
 * construction, exactly as they did when they were invisible. What changes is
 * that they are now written down, and that MoneyAudit.Households strikes a
 * second identity beside the pools': the change in what the households hold is
 * what the pools paid them less what they paid the pools. The lines of this
 * class that no pool answered (getUnfunded(), getUnsettledIncome() and the
 * rest) were that identity's OWN terms: open faults the audit named and
 * measured. HL2 (2026-12-10) mended them: what nobody paid is a credit note on
 * the sellers (getUnpaidSales()), the census makes and strands nothing, and
 * the own lines left are held at nought.
 */
public class HouseholdBalance {

    /**
     * One row per pay tier, the retired, and since 2026-09-11 the out of work,
     * the students and the orphans - the same shape as HouseholdAccounts.
     */
    public static final int ROWS = Household.ROWS;

    /** The rows before the people outside the families had books: the six tiers and the retired. */
    public static final int ROWS_BEFORE_OUTSIDE = Household.RETIRED_ROW + 1;

    /* ------------------------------- the dials ------------------------------- */

    /**
     * How many months of take-home a household can owe before the lender stops.
     *
     * Six is roughly half a year's income, which is about where unsecured
     * consumer credit actually stops for somebody with no assets. It is also the
     * number that sets how long a household can be short before the hunger
     * starts: an unskilled single adult short $117 a month hits the ceiling in
     * about twenty months, which is slow enough to be a warning and fast enough
     * to matter inside a playthrough.
     */
    public static final double CREDIT_LIMIT_MONTHS = 6;

    /*
     * WHAT A HOUSEHOLD PAYS OVER ITS BANK'S RATE STARTED AT THREE POINTS -
     * BASE_SPREAD, over the city's own borrowing rate - until 0.7.7. The
     * start is the bank's household rate now (Bank.householdRate(): its
     * funds-transfer price, running costs, expected loss and capital at
     * RISK_HOUSEHOLD), and the slope below is the household's own risk on it.
     */

    /**
     * Extra spread per month of income owed.
     *
     * A household at the ceiling - six months of income in debt - pays its
     * bank's household rate plus 6 x this, nine points over it. That is a
     * credit card, which is what this is. The slope is what makes the debt
     * compound faster the deeper it goes, and it is why a household that starts
     * borrowing to eat rarely stops.
     */
    public static final double RISK_SLOPE = .015;

    /** Nobody is charged more than this, however deep they are. */
    public static final double MAX_RATE = Bank.CARD_RATE_CAP;

    /**
     * How much of the money above subsistence a household spends.
     *
     * WITHOUT THIS THE RICH BANK EVERYTHING. Demand was one basket per person,
     * so a College household with $3,800 spare after the bills bought $713 of
     * goods and saved the rest - measured at $715,012 per household after three
     * hundred months, and $4.0M for an Elite one. Numbers like that are not a
     * balance problem, they are a missing behaviour: a household with money
     * spends more of it, on more and better things, and the shops sell them.
     *
     * 0.80 puts a high earner's saving rate near 16-19%, which is the top end
     * of what real households manage. The floor underneath it is subsistence -
     * one basket a head, the old headcount demand - so the poor still want
     * exactly what they always wanted, and only the top of the distribution
     * moves. Which is the point: this is the other half of "spending follows
     * income", and without it the constraint only ever bites downward.
     */
    public static final double MARGINAL_PROPENSITY = .80;

    /* =====================================================================
       AND A HOUSEHOLD SPENDS OUT OF WHAT IT HAS, NOT ONLY OUT OF WHAT IT
       EARNS (2026-09-17)

       Jerus, having been shown where the money went: yes, "a wealth term in
       the plan".

       WHY NOTHING ELSE COULD HAVE WORKED, and it was measured in that order
       rather than argued. Two changes went in first. Paying the foreign coupon
       home instead of rolling it abroad took household net worth from 5,380
       months of the city's GDP to 3,412. Then letting dividends and that coupon
       into the spending plan - which is plainly right and which Jerus asked for
       - put it back up to 5,465, HIGHER than where it started.

       THAT IS NOT A PARADOX AND IT IS THE WHOLE LESSON. Investment income is a
       FLOW. Spending more of a flow makes the city bigger; a bigger city pays
       more wages and more dividends; MARGINAL_PROPENSITY saves a fifth of all
       of it. Every term in the ratio grew together and the ratio did not move.
       A STOCK THAT COMPOUNDS CAN ONLY BE BOUNDED BY A DRAIN THAT READS THE
       STOCK. Nothing that reads a flow can do it, however large.

       FOUR PENCE IN THE POUND A YEAR is where the empirical work sits - the
       marginal propensity to consume out of wealth is measured at three to five
       cents on the dollar a year across a lot of countries and a lot of decades
       - and it is a pure ratio, so a currency reform cannot touch it.

       AND IT IS SELF-STABILISING, which is the property to want. The households'
       money abroad compounds at the world's rate on the share they keep there:
       about 1.6% a year, mechanically, whatever the city does. A drain of four
       percent a year on the whole stock beats that at every level, so the stock
       has a ceiling instead of an exponent - and the richer the households get,
       the harder they spend, which is both true of people and the only shape
       that closes the loop.
       ===================================================================== */

    /**
     * What share of its net worth a household spends in a month, over and above
     * what it spends out of income.
     *
     * A third of a percent a month is four percent a year, the middle of the
     * measured range. A pure number: both sides are money and a reform moves
     * neither.
     */
    public static final double WEALTH_SPENT_A_MONTH = .0033;

    /**
     * What share of the income a household does NOT spend on food goes over a
     * luxury counter instead of into the bank.
     *
     * A LUXURY IS A GOOD WHOSE SHARE RISES WITH INCOME - that is the
     * definition, and it is the other half of Engel's law, which this model
     * has only ever had the food half of. `want` above takes
     * MARGINAL_PROPENSITY of the surplus for the grocer and the shape of
     * Consumption's basket means most of that is refused past appetite; what
     * is left is the income a rich household has and a poor one does not.
     * Half of it, here.
     *
     * AND IT IS A SHARE RATHER THAN A CURVE, deliberately, for now. The
     * genuinely income-elastic part of this is the wealth term beside it,
     * which is unbounded and is where the fortunes go; this line is the
     * ordinary earner buying something nice, and a constant is an honest
     * description of that until something measures otherwise.
     */
    public static final double LUXURY_SHARE_OF_SURPLUS = .5;

    /* =====================================================================
       ...AND WHAT IT SPENDS EATING OUT (2026-09-18)

       A QUARTER OF THE SAME SURPLUS, so the two together take three quarters
       of it and a household that got everything it asked for still banks the
       rest. Smaller than the counter's half, because eating out has a ceiling
       the counter does not: a person eats ninety meals a month and a fortune
       buys DEARER ones, not more of them. See Household.plan().

       NO WEALTH TERM for the same reason, which is the whole difference
       between this sector and the boutiques as a drain on the hoard - and the
       reason this is the one that feeds anybody.
       ===================================================================== */
    public static final double MEAL_SHARE_OF_SURPLUS = .25;

    /**
     * ...and the share of a FORTUNE'S monthly spend that goes on a table.
     *
     * Half of what the counter gets, and additive with it rather than a
     * partition of it - the same "adds without subtracting" the luxury term
     * itself was written under. Without this the sector has no demand at all
     * in any city rich enough to matter, because `want` carries the wealth
     * term and the surplus is therefore zero; see Household.plan().
     */
    public static final double MEAL_SHARE_OF_WEALTH = .5;

    /* =====================================================================
       AND THE CEILING, WHICH IS IN MEALS AND NOT IN MONEY (2026-09-18)

       A person eats ninety meals a month whatever they are worth, and a third
       of them is one a day - about the most anybody eats out. This is what
       stops a fortune buying a ninety-first dinner, and it is the reason the
       wealth term above is safe: money says what a household CAN spend, and
       appetite says how many dinners it can actually get through.

       THE SAME SHAPE CONSUMPTION PUTS ON THE BASKET, and for the same reason -
       a rich household buys a DEARER meal, which the margin gives it, not
       more of them. Applied at the counter rather than in the plan because
       that is the only place a meal has a price.
       ===================================================================== */
    public static final double MOST_MEALS_EATEN_OUT = 1 / 3.0;

    /* =====================================================================
       AND IT IS NOT ENOUGH, WHICH IS THE REAL ANSWER (2026-09-17)

       This term does what it was built to do and the stock still diverges: 85
       months of GDP at month 240, 3,982 by month 3,840. Slower than before -
       5,072 without it - and the same exponent.

       SO THE COEFFICIENT WAS PUSHED TO THIRTY-SIX PERCENT A YEAR, nine times
       the empirical range and far past anything defensible, purely to find out
       whether the consumption side CAN bound this. It cannot. The stock came
       down a great deal, wandered instead of climbing smoothly - and ended at
       946 months, still rising. What fell instead was DELIVERY: the shops got
       from 76% of what was planned to 57%.

       BECAUSE THE BINDING CONSTRAINT IS NOT THE CONSUMPTION FUNCTION. It is
       that the city cannot sell its households what they already want to buy.
       A quarter of every plan goes undelivered at the honest coefficient and
       nearly half at the absurd one, and WHATEVER IS NOT DELIVERED IS BANKED,
       by construction - settle() has nowhere else to put it. Wanting to spend
       more money in a city with nothing left on the shelf does not spend it;
       it just moves the shortage.

       The households are not hoarding because they are misers. They are
       hoarding because there is nothing to buy. That is a supply question and
       it is the next one - see the design note
       claude/the-savings-that-cannot-be-spent.md, which asked half of it
       before any of this was measured.
       ===================================================================== */

    /* =====================================================================
       AND WHAT IT SPENDS ANSWERS THE REAL RATE (0.7.3)

       Jerus's design for the central bank, the-central-bank.md section 9:
       "for the rate to bite at home, a household's saving must answer the
       real return" - so a hike moves consumption and not only credit.

       WHY. Until this the only household decision that read a rate was where
       to keep the money: at home or abroad, and since 0.7.1 whether to take
       the city's paper. A hike moved credit and, since 0.7.2, the currency;
       it did not move a dollar of what anybody spent. MonetaryCheck section
       6 measured it - one founding held at 3, 10, 20 and 40%, inflation
       +0.02, +0.01, -0.38 and -0.98% a year: about a point across the whole
       range, all of it through the currency.

       WHAT MOVES IS THE DISCRETIONARY PART, AND ONLY THAT. Subsistence is a
       basket a head, and nobody eats less of it because the bank pays more.
       Everything above it - the propensity's share of what is left after the
       bills, the wealth term, and the surplus the luxury counter and the
       table spend out of - is multiplied by one factor,

           spendFactor = 1 - SAVING_RESPONSE x the real deposit rate,

       held between SPEND_FLOOR and SPEND_CEILING. What is not spent is
       banked by settle(), which is what saving is.

       WHY THE DEPOSIT RATE AND NOT THE CURVE. The marginal saver's return is
       what the bank pays on savings: it is paid on every balance, every
       month, and it is the rate on the money a household is deciding whether
       to spend. The city's paper is taken at issue only, by the households
       that take it, and the world's rate is reached through investAbroad()'s
       own choice, which answers to it already. One rate, one dial.

       REAL, ex ante since 0.7.42: the deposit rate less the inflation the
       city expects, as the real rate differential reads it (the year-on-year
       rate the parity reads, until then) - Game.realDepositRate(), one
       definition for the month and for the monetary page. Struck once a
       month by Game before the households plan and handed in
       (setSpendFactor()). Nothing is saved - the load path derives it again
       from the deposit rate and the anchor a save restores - and a caller
       that hands nothing plans at 1, which is the model as it was.
       ===================================================================== */

    /** How hard a household's spending above subsistence answers the real deposit rate: at 1.0 ten points of real return cut it by a tenth and ten points of negative real return raise it by a tenth (provisional - Jerus's number to settle). */
    public static final double SAVING_RESPONSE = 1.0;

    /** The least share of its spending above subsistence a household keeps however well saving pays: half - no real return makes a household spend nothing above a basket a head. */
    public static final double SPEND_FLOOR = .5;

    /** The most it spends however badly saving pays: half as much again - no negative real return makes a household spend without limit. */
    public static final double SPEND_CEILING = 1.5;

    /**
     * The share of its spending above subsistence a household keeps at this
     * real deposit rate (annual, a fraction): 1 at zero, less when saving
     * pays, more when it costs, between SPEND_FLOOR and SPEND_CEILING. A
     * rate that is not a number is no return at all.
     */
    public static double spendFactor(double realDepositRate) {
        if (!Double.isFinite(realDepositRate)) return 1;
        return Math.max(SPEND_FLOOR, Math.min(SPEND_CEILING,
                1 - SAVING_RESPONSE * realDepositRate));
    }

    /**
     * A month's savings a founding city's households already have.
     *
     * Not zero, because a city where every household is one bad month from the
     * food bank on the day it is founded reads as a bug rather than as poverty -
     * and because people who move somewhere new have, by revealed preference,
     * been able to afford to.
     */
    public static final double OPENING_BUFFER_MONTHS = 1.5;

    /* =====================================================================
       BANKRUPTCY

       Jerus: "if families get hit with too much debt they go bankrupt and reset
       their financial position... wiped, locked out, but only some leave."

       Which is the missing end of the waterfall. Before this a tier that ran
       out of savings and credit simply sat at its ceiling for the rest of the
       game, going hungry, paying interest it could not afford on a debt that
       could never be repaid - a permanent condition rather than an event, and
       nothing in the model ever closed it out.

       HC1 makes that consequence a share inside each cell. Late balances cure
       or charge off; the charged-off share's savings repay its debt first,
       the bank takes the remaining book loss, that share is shut out for a
       year on the stock's decay, and a quarter leave. Its neighbours keep
       their own cards. A cell-wide income ceiling no longer triggers discharge.
       ===================================================================== */

    /** Months a discharged household cannot borrow. */
    public static final int LOCKOUT_MONTHS = 12;

    /** ...and the share of them who give up on the city entirely. */
    public static final double LEAVE_ON_BANKRUPTCY = .25;

    /* ------------------------------- the cells ------------------------------- */

    /**
     * Every meaningful cell of the family matrix, in one fixed order: the
     * working shapes by declaration, each across the six tiers - the
     * established's eleven, then the young's seven (HS2) - then the four
     * retired shapes, each across the six tiers its households retired from
     * (HS1), then the nine outside the families and the owners. A hundred and
     * forty-one: 108 working. Looked up by shape and tier through `index`
     * (the established and the retired) and `youngIndex`, and by name through
     * key() on the save path.
     */
    private final Household[] cells;
    private final java.util.Map<String, Household> bondCellIndex;
    private final int[][] index =
            new int[FamilyStructure.values().length][PayTier.values().length];
    /** The young's cells by shape and tier (HS2): -1 for a shape the young do not form (AdultStage.forms). */
    private final int[][] youngIndex =
            new int[FamilyStructure.values().length][PayTier.values().length];
    private final java.util.List<Household> view;
    private final int[] unemployedIndex = new int[UnemployedHousehold.Status.values().length];
    private int studentIndex;
    private final int[] orphanIndex = new int[AgeBand.values().length];
    private int prisonerIndex;
    private int ownerIndex;

    /**
     * True when a listing company's founders' shares go to the owner families
     * (BO1) and not to every household. OFF by default, so a bare fixture
     * keeps today's grant by grown-ups (the households study: "With no owner
     * household (a bare fixture), today's rule"); Game switches it on.
     */
    private boolean ownerLine;

    private TaxPolicy investmentPolicy = new TaxPolicy();
    private java.util.function.BiConsumer<String, Double> investmentTaxReceipt = (line, amount) -> {};
    private java.util.function.IntToDoubleFunction investmentPrice = c -> 0;
    /** Fixed tax-book slots: two receipts, two call counts, domestic/foreign gains receipts, assessment, loss, consolidation. */
    public static final int TAX_FLOW_SLOTS = 9;
    private static final int CG = 0, DIV = 1, GAINS_CALLS = 2, DIV_CALLS = 3,
            DOMESTIC_CG = 4, FOREIGN_CG = 5, ASSESSED = 6, CLAIM_LOSS = 7, CONSOLIDATED = 8;
    private final double[] taxFlows = new double[TAX_FLOW_SLOTS], pendingTaxFlows = new double[TAX_FLOW_SLOTS];
    private boolean taxWindow = true;
    private final double[] governmentClaim = new double[Equity.COMPANIES.length];
    private final double[] departingTaxShares = new double[Equity.COMPANIES.length];
    private final double[] departingTaxClaim = new double[Equity.COMPANIES.length];
    private boolean departuresHandedOff = true;
    private Equity investmentRegister;
    private java.util.function.IntToDoubleFunction sharesShort = c -> 0;

    /** Wires HT1 to the city's policy, live quotes and actual treasury receipts. */
    public void setInvestmentTaxes(TaxPolicy policy, java.util.function.IntToDoubleFunction prices,
                                   java.util.function.BiConsumer<String, Double> receipt) {
        investmentPolicy = policy; investmentPrice = prices; investmentTaxReceipt = receipt;
    }
    public void attachInvestmentRegister(Equity register, java.util.function.IntToDoubleFunction shorts) {
        investmentRegister = register; sharesShort = shorts;
        register.attachTaxBook(this);
    }
    private void taxFlow(int slot, double amount) { (taxWindow ? taxFlows : pendingTaxFlows)[slot] += amount; }
    public void beginTaxMonth() {
        if (taxWindow) return;
        System.arraycopy(pendingTaxFlows, 0, taxFlows, 0, TAX_FLOW_SLOTS);
        java.util.Arrays.fill(pendingTaxFlows, 0); taxWindow = true;
    }
    public void closeTaxMonth() { taxWindow = false; }
    private void resetTaxBook() {
        java.util.Arrays.fill(taxFlows, 0); java.util.Arrays.fill(pendingTaxFlows, 0);
        java.util.Arrays.fill(governmentClaim, 0); java.util.Arrays.fill(departingTaxShares, 0);
        java.util.Arrays.fill(departingTaxClaim, 0); departuresHandedOff = true; taxWindow = true;
    }
    private void startDepartures() {
        if (!departuresHandedOff && investmentRegister != null) investmentRegister.followEmigrants(this, sharesShort);
        for (double claim : departingTaxClaim) if (!departuresHandedOff && claim > 0)
            throw new IllegalStateException("Unhanded secured departure cannot be discarded");
        java.util.Arrays.fill(departingTaxShares, 0); java.util.Arrays.fill(departingTaxClaim, 0);
        departuresHandedOff = false;
    }
    boolean departuresHandedOff() { return departuresHandedOff; }
    void departuresHandedOff(boolean done) { departuresHandedOff = done; }
    double departingTaxShares(int c) { return departingTaxShares[c]; }
    double departingTaxClaim(int c) { return departingTaxClaim[c]; }

    /** Working households use their job band's rate; every other holder uses the wage base. */
    double investmentWageRate(Household c) {
        if (c instanceof WorkingHousehold) for (JobType job : JobType.values()) if (PayTier.of(job) == c.tier())
            return investmentPolicy.effectiveWageRate(WageBand.of(job));
        return investmentPolicy.getWageTaxRate();
    }
    private void receiveInvestmentTax(boolean gain, double amount) { receiveInvestmentTax(gain, amount, false); }
    private void receiveInvestmentTax(boolean gain, double amount, boolean foreign) {
        taxFlow(gain ? CG : DIV, amount);
        if (gain) taxFlow(foreign ? FOREIGN_CG : DOMESTIC_CG, amount);
        if (amount != 0) investmentTaxReceipt.accept(gain ? "Capital gains tax" : "Dividend tax", amount);
    }
    /** Actual collection of an existing claim, not another assessment. */
    void collectForeignTax(int company, double amount) {
        governmentClaim[company] -= amount; receiveInvestmentTax(true, amount, true);
    }
    void extinguishForeignTax(int company, double amount) { loseClaim(company, amount); }
    private void loseClaim(int company, double amount) {
        if (!(amount > 0)) return;
        governmentClaim[company] -= amount; taxFlow(CLAIM_LOSS, amount);
    }
    private double collectClaim(Household c, int company, double available) {
        double paid = Math.min(c.taxClaim[company], Math.max(0, available));
        c.taxClaim[company] -= paid; governmentClaim[company] -= paid * c.households;
        receiveInvestmentTax(true, paid * c.households);
        if (c.taxClaim[company] == 0) c.taxShares[company] = 0;
        return paid;
    }
    private void extinguishClaim(Household c, int company) {
        loseClaim(company, c.taxClaim[company] * c.households);
        c.taxClaim[company] = c.taxShares[company] = 0;
    }

    /** A month's losses offset gains in either fill order; only unused losses survive. */
    double realizeGain(Household c, double gain) {
        double taxable;
        if (gain >= 0) {
            double used = Math.min(c.lossCarried, gain); c.lossCarried -= used; taxable = gain - used;
        } else {
            double refund = Math.min(c.taxedGains, -gain); c.lossCarried += -gain - refund; taxable = -refund;
        }
        c.taxedGains += taxable;
        double tax = taxable * investmentPolicy.getCapitalGainsInclusion() * investmentWageRate(c);
        taxFlow(GAINS_CALLS, 1); taxFlow(ASSESSED, tax * c.households);
        receiveInvestmentTax(true, tax * c.households); return tax;
    }
    double sellShares(Household c, int company, double quantity, double price) {
        double held = c.shares[company], tagged = c.taxShares[company];
        double sold = Math.min(held, Math.max(0, quantity));
        double taggedSold = held > 0 ? tagged * Math.min(1, sold / held) : 0;
        double out = FundLedger.basisReleased(c.basis[company], sold, held);
        c.basis[company] -= out; c.shares[company] = Math.max(0, held - sold);
        double proceeds = sold * price;
        double net = proceeds - realizeGain(c, proceeds - out);
        double collected = collectClaim(c, company, sold > 0 ? Math.max(0, net) * taggedSold / sold : 0);
        if (c.taxClaim[company] > 0) {
            c.taxShares[company] = Math.max(0, tagged - taggedSold);
            if (sold == held || taggedSold == tagged) extinguishClaim(c, company);
        }
        return net - collected;
    }
    public double getCapitalGainsTax() { return taxFlows[CG]; }
    public double getDividendTax() { return taxFlows[DIV]; }
    public double getDomesticCapitalGainsTax() { return taxFlows[CG] - taxFlows[FOREIGN_CG]; }
    public double getForeignCapitalGainsTax() { return taxFlows[FOREIGN_CG]; }
    public double getCapitalTaxAssessed() { return taxFlows[ASSESSED]; }
    public double getCapitalTaxWrittenOff() { return taxFlows[CLAIM_LOSS]; }
    public double getCapitalTaxConsolidated() { return taxFlows[CONSOLIDATED]; }
    public long getGainAssessments() { return (long) taxFlows[GAINS_CALLS]; }
    public long getDividendAssessments() { return (long) taxFlows[DIV_CALLS]; }
    public double getCapitalTaxOutstanding() { return java.util.Arrays.stream(governmentClaim).sum(); }
    public double securedClaimCounterpart() {
        double total = investmentRegister == null ? 0 : investmentRegister.foreignTaxOutstanding();
        for (Household c : cells) for (double claim : c.taxClaim) total += claim * c.households;
        if (!departuresHandedOff) for (double claim : departingTaxClaim) total += claim;
        return total;
    }
    public double[] investmentTaxesToSave() {
        double[] out = new double[2 * TAX_FLOW_SLOTS + 1];
        System.arraycopy(taxFlows, 0, out, 0, TAX_FLOW_SLOTS);
        System.arraycopy(pendingTaxFlows, 0, out, TAX_FLOW_SLOTS, TAX_FLOW_SLOTS);
        out[out.length - 1] = taxWindow ? 1 : 0; return out;
    }
    public void restoreInvestmentTaxes(double[] state) {
        java.util.Arrays.fill(taxFlows, 0); java.util.Arrays.fill(pendingTaxFlows, 0);
        taxWindow = false;
        if (state == null || (state.length != 4 && state.length != 2 * TAX_FLOW_SLOTS + 1)) return;
        // The original four slots keep their meanings; absent appended fields remain zero.
        System.arraycopy(state, 0, taxFlows, 0, Math.min(TAX_FLOW_SLOTS, state.length));
        if (state.length > TAX_FLOW_SLOTS) {
            System.arraycopy(state, TAX_FLOW_SLOTS, pendingTaxFlows, 0, TAX_FLOW_SLOTS);
            taxWindow = state[state.length - 1] > 0;
        }
    }
    public double[] securedTaxesToSave() {
        int n = Equity.COMPANIES.length; double[] out = new double[4 * n + 1];
        System.arraycopy(governmentClaim, 0, out, 0, n); System.arraycopy(departingTaxShares, 0, out, n, n);
        System.arraycopy(departingTaxClaim, 0, out, 2*n, n); System.arraycopy(lastSharesTakenAway, 0, out, 3*n, n);
        out[4*n] = departuresHandedOff ? 1 : 0; return out;
    }
    public void restoreSecuredTaxes(double[] state) {
        java.util.Arrays.fill(governmentClaim, 0); java.util.Arrays.fill(departingTaxShares, 0);
        java.util.Arrays.fill(departingTaxClaim, 0); departuresHandedOff = true;
        int n = Equity.COMPANIES.length;
        if (state == null || state.length != 4*n+1) return;
        System.arraycopy(state, 0, governmentClaim, 0, n); System.arraycopy(state, n, departingTaxShares, 0, n);
        System.arraycopy(state, 2*n, departingTaxClaim, 0, n); System.arraycopy(state, 3*n, lastSharesTakenAway, 0, n);
        departuresHandedOff = state[4*n] > 0;
    }

    private EstateCustody custody;
    private BondMarket custodyBonds;
    public void attachCustody(EstateCustody owner, BondMarket market) { custody = owner; custodyBonds = market; }

    /** One transferred fraction, assessed before pooling; no person/estate history is retained. */
    private final class Deemed {
        final double[][] security = new double[4][Equity.COMPANIES.length];
        double loss, cashTax;
        Deemed(Household from, double count, double cash) { this(from, count, cash, true); }
        Deemed(Household from, double count, double cash, boolean collectCash) {
            double gain = 0, positives = 0; double[] positive = new double[Equity.COMPANIES.length];
            for (int c = 0; c < positive.length; c++) {
                security[0][c] = from.shares[c] * count;
                security[1][c] = security[0][c] * Math.max(0, investmentPrice.applyAsDouble(c));
                security[2][c] = from.taxShares[c] * count; security[3][c] = from.taxClaim[c] * count;
                double g = security[1][c] - from.basis[c] * count;
                gain += g; positive[c] = Math.max(0, g); positives += positive[c];
            }
            loss = Math.max(0, from.lossCarried * count - gain);
            double assessed = Math.max(0, gain - from.lossCarried * count)
                    * investmentPolicy.getCapitalGainsInclusion() * investmentWageRate(from);
            cashTax = collectCash ? Math.min(assessed, Math.max(0, cash)) : 0;
            taxFlow(GAINS_CALLS, 1); taxFlow(ASSESSED, assessed);
            receiveInvestmentTax(true, cashTax);
            double deferred = assessed - cashTax, left = deferred;
            int last = -1; for (int c = 0; c < positive.length; c++) if (positive[c] > 0) last = c;
            for (int c = 0; c < positive.length; c++) if (positive[c] > 0) {
                double unpaid = c == last ? left : Math.min(left, deferred * positive[c] / positives);
                left -= unpaid; governmentClaim[c] += unpaid;
                security[3][c] += unpaid;
                if (unpaid > 0) security[2][c] = security[0][c]; // union, never double-tag existing units
            }
        }
        double stock(Stock st, Household from, double count) {
            if (st.securityCompany() >= 0) return security[st.securityPart()][st.securityCompany()];
            return st.lossStock() ? loss : st.get(from) * count;
        }
        void leave() {
            for (int c = 0; c < departingTaxShares.length; c++) {
                departingTaxShares[c] += security[2][c]; departingTaxClaim[c] += security[3][c];
            }
        }
    }

    /**
     * Per company: -1 when it has no owner family; 0 or more when it has one,
     * and then the number is the months its fair value has sat at the
     * exchange's floor (the family gives up after OwnerHousehold.OWNER_BROKE_MONTHS).
     * Indexed like Equity.COMPANIES. Saved: see ownerLineForSave().
     */
    private final int[] ownerFloorMonths = newOwnerLine();

    private static int[] newOwnerLine() {
        int[] line = new int[Equity.COMPANIES.length];
        java.util.Arrays.fill(line, -1);
        return line;
    }

    /**
     * How many households are in each cell the family matrix does not hold -
     * the out of work, the students, the orphans. Set by Game off Unemployment,
     * the students and FamilyModel; nobody in them by default, so a fixture
     * that never sets it has the city it always had.
     */
    private ToDoubleFunction<Household> outsideCensus = c -> 0;

    public void setOutsideCensus(ToDoubleFunction<Household> census) {
        this.outsideCensus = census == null ? c -> 0 : census;
    }

    /**
     * The share of a door's rent one household of a cell pays: 1 alone in its
     * own home, a fifth sharing, half doubled up, none with no door. Set by
     * Game off the housing match; everybody pays a whole door by default.
     */
    private ToDoubleFunction<Household> rentShares = c -> 1;
    /** RES3 actual class bill per household; NaN retains the bare-model pooled-rent API. */
    private ToDoubleFunction<Household> rentBills = c -> Double.NaN;
    public void setRentBills(ToDoubleFunction<Household> bills) { rentBills=bills; }
    /** RES4: the bays a cell's households lease, per household per month; a fixed bill beside the rent, 0 until the game wires it. */
    private ToDoubleFunction<Household> parkingBills = c -> 0;
    public void setParkingBills(ToDoubleFunction<Household> bills) { parkingBills=bills; }
    /** RES4: a cell's parking bill per household: never negative, and 0 where the function gives nothing finite. */
    private double parkingBill(Household c) {
        double v = parkingBills.applyAsDouble(c);
        return Double.isFinite(v) ? Math.max(0, v) : 0;
    }
    /**
     * PW8: the power of the homes a cell's households live in, per household per month, a fixed bill beside the parking, booked in full by the
     * utility; what a household cannot fund is its Unfunded line, as every bill a seller books in full (HL1). 0 until the game wires it.
     */
    private ToDoubleFunction<Household> powerBills = c -> 0;
    public void setPowerBills(ToDoubleFunction<Household> bills) { powerBills=bills; }
    /** PW8: a cell's power bill per household: never negative, and 0 where the function gives nothing finite. */
    private double powerBill(Household c) {
        double v = powerBills.applyAsDouble(c);
        return Double.isFinite(v) ? Math.max(0, v) : 0;
    }
    /** RES4: a cell's whole parking bill struck for the month (its leases' bills, whatever its households), for the cell with none left to bill; 0 until the game wires it. */
    private ToDoubleFunction<Household> parkingTotals = c -> 0;
    public void setParkingTotals(ToDoubleFunction<Household> totals) { parkingTotals=totals; }
    private double parkingTotal(Household c) {
        double v = parkingTotals.applyAsDouble(c);
        return Double.isFinite(v) ? Math.max(0, v) : 0;
    }
    /** REV-RES4: a cell's whole rent struck for the month (its leases' rents, whatever its households), for the cell with none left to bill; 0 until the game wires it. */
    private ToDoubleFunction<Household> rentTotals = c -> 0;
    public void setRentTotals(ToDoubleFunction<Household> totals) { rentTotals=totals; }
    private double rentTotal(Household c) {
        double v = rentTotals.applyAsDouble(c);
        return Double.isFinite(v) ? Math.max(0, v) : 0;
    }
    /**
     * RES3: the board the last clearing's boarders owe their hosts, struck once the stock has followed the people, on
     * the census the leases were struck on (REV-RES3b on 19fcb37f0), and billed the rents' own way (REV-RES3b on
     * 0925f4661): each boarder cell's billed in its rent line, each host cell's credited in full as the month's income,
     * both by cell, and a departed boarder's on the rents' own line (unsettled, getUnsettledRent()). The load path
     * re-plans on the month's as struck (struck, saved by the market), as it does on the rest of the settled month.
     */
    public record BoardStrike(java.util.Map<String,Double> billed, java.util.Map<String,Double> received, double unsettled) {
        public static final BoardStrike NONE = new BoardStrike(java.util.Map.of(), java.util.Map.of(), 0);
        double out(Household c) { return c.households > 0 ? billed.getOrDefault(c.key(), 0.0) / c.households : 0; }
        double in(Household c) { return c.households > 0 ? received.getOrDefault(c.key(), 0.0) / c.households : 0; }
    }
    private java.util.function.Function<HouseholdBalance,BoardStrike> board = b -> BoardStrike.NONE;
    private java.util.function.Supplier<BoardStrike> boardStruck = () -> BoardStrike.NONE;
    public void setBoard(java.util.function.Function<HouseholdBalance,BoardStrike> strike, java.util.function.Supplier<BoardStrike> struck) {
        this.board=strike; this.boardStruck=struck;
    }
    /** The board already settled on the ledgers. Never next month's bill. */
    BoardStrike settledBoard() { return boardStruck.get(); }

    /** The student's large finite treasury allowance is money too, and follows the city's unit. */
    public void setMoneyUnitSource(java.util.function.DoubleSupplier source){for(Household c:cells)if(c instanceof StudentHousehold s)s.setMoneyUnitSource(source);}
    private double rentBill(Household c,double pooled) {
        double typed=rentBills.applyAsDouble(c);
        return Double.isFinite(typed)?Math.max(0,typed):pooled*Math.max(0,rentShares.applyAsDouble(c));
    }
    /** The RENTING households a cell holds in the staged census (HO1: the cell's less its owners), the housing budget of each, and how many households of the cell own their home: the projected owners() x the projected households. */
    public record HousingResources(double count,double budget,double owners) {
        public HousingResources(double count,double budget) { this(count,budget,0); }
    }
    /** An incoming worker starts without the city's existing household debts; all recurring fees and food still have a payer. */
    public double incomingHousingBudget(Household c,double netWage,HouseholdAccounts accounts,double foodPrice) {
        return incomingHousingBudget(c,netWage,accounts,foodPrice,spendFactor);
    }
    public double incomingHousingBudget(Household c,double netWage,HouseholdAccounts accounts,double foodPrice,double plannedFactor) {
        int r=c.row();double people=accounts.getRowPeople(r);
        double fees=accounts.getRowHealthcare(r)+accounts.getRowTuition(r)+accounts.getRowFares(r)+accounts.getRowFuel(r)+accounts.getRowHomeFuel(r);
        return housingBid(Math.max(0,netWage*c.earningWeight()-(people>0?fees*c.headcount()/people:0)-accountFee-c.baskets()*Math.max(0,foodPrice)),0,plannedFactor);
    }
    /** Saving changes an additional housing bid, while a funded current lease remains committed and cash is the ceiling. */
    private static double housingBid(double resources,double committedRent,double factor){
        if(!Double.isFinite(factor)||factor>=1||factor<=0)return resources;
        double committed=Math.min(resources,Math.max(0,committedRent));
        return committed+factor*Math.max(0,resources-committed);
    }
    /** Quotes the staged census against paid source income and recurring fees without moving live stocks. */
    public java.util.Map<String,HousingResources> strikeHousingBudgets(FamilyModel families,HouseholdAccounts accounts,double foodPrice,
                                                                     ToDoubleFunction<Household> chargedRent) {
        return strikeHousingBudgets(families,accounts,foodPrice,chargedRent,c->Double.NaN);
    }
    /** Current scheduled wages/pensions precede the later cash strike; old row totals describe last month's people. */
    public java.util.Map<String,HousingResources> strikeHousingBudgets(FamilyModel families,HouseholdAccounts accounts,double foodPrice,
                                                                     ToDoubleFunction<Household> chargedRent,ToDoubleFunction<Household> currentIncome) {
        return strikeHousingBudgets(families,accounts,foodPrice,chargedRent,currentIncome,Double.NaN);
    }
    /** Live housing reserves the opening card balance's contractual bill at the bank's current price. */
    public java.util.Map<String,HousingResources> strikeHousingBudgets(FamilyModel families,HouseholdAccounts accounts,double foodPrice,
                                                                     ToDoubleFunction<Household> chargedRent,ToDoubleFunction<Household> currentIncome,double cardFundingRate) {
        return strikeHousingBudgets(families,accounts,foodPrice,chargedRent,currentIncome,cardFundingRate,spendFactor);
    }
    /** Housing bids read this month's ex-ante saving response before the later household cash strike. */
    public java.util.Map<String,HousingResources> strikeHousingBudgets(FamilyModel families,HouseholdAccounts accounts,double foodPrice,
                                                                     ToDoubleFunction<Household> chargedRent,ToDoubleFunction<Household> currentIncome,double cardFundingRate,double plannedFactor) {
        double[] fresh=takeCensus(families),income=new double[ROWS],fees=new double[ROWS];
        for(int r=0;r<ROWS;r++){
            income[r]=accounts.getRowDisposable(r);
            fees[r]=accounts.getRowHealthcare(r)+accounts.getRowTuition(r)+accounts.getRowFares(r)
                    +accounts.getRowFuel(r)+accounts.getRowHomeFuel(r);
        }
        // HF1: the earners' and the out of work at the tables' parts of a tier row, as splitIncome() pays them.
        double[] atTable=atTableOf(families);
        double[] sourceWeight=new double[ROWS],freshWeight=new double[ROWS],sourceTable=new double[ROWS],freshTable=new double[ROWS];
        for(int i=0;i<cells.length;i++){
            Household c=cells[i];
            double earning=c.earningWeight()*(1-atTable[i]),tabled=c.grownUps()*atTable[i];
            sourceWeight[c.row()]+=c.households()*earning;
            sourceTable[c.row()]+=c.households()*tabled;
            freshTable[c.row()]+=fresh[i]*tabled;
            freshWeight[c.row()]+=fresh[i]*earning;
        }
        double[] bills=splitByPeople(fresh,fees);
        assignTreatment(fresh, bills, null, accounts.treatmentOnEi());
        Household[] housingCells=housingCensusCells(families,fresh);
        java.util.Map<String,HousingResources> result=new java.util.LinkedHashMap<>();
        // ...a boarder's board is the housing rent it now is (RES3, REV-RES3b on d713bb421): the settlement billed it in the
        // rent line (afterFixed), so it is taken back with the landlord's bill, not left a fixed expense beside the rent.
        BoardStrike boarded=boardStruck.get();
        for(int i=0;i<cells.length;i++){
            Household c=housingCells[i],live=cells[i];
            double liveRent=chargedRent.applyAsDouble(live)+boarded.out(live);
            double committedRent=Math.min(liveRent,chargedRent.applyAsDouble(c)+boarded.out(c));
            double scheduled=currentIncome.applyAsDouble(c);
            // An opening paid pool cannot concentrate on fewer recipients or fund extra arrivals.
            int r=c.row();
            double table=sourceTable[r]>0?tableBenefits[r]:0;
            double paidIncome=(sourceWeight[r]>0?(income[r]-table)*c.earningWeight()*(1-atTable[i])
                    /Math.max(sourceWeight[r],freshWeight[r]):0)
                    +(sourceTable[r]>0?table*c.grownUps()*atTable[i]/Math.max(sourceTable[r],freshTable[r]):0);
            double recurringIncome=Double.isFinite(scheduled)?Math.max(0,scheduled):paidIncome;
            // HO1: the renters' fixed bills leave out the owners' (the settlement billed them with the fees): the budget is a renting household's.
            double actualFixed=Math.max(0,live.disposable()-live.afterFixed()-liveRent-ownerBill.getOrDefault(live.key(),0.0));
            stampCredit(c);
            double cardService=Double.isFinite(cardFundingRate)?c.cardMinimumAt(cardFundingRate,recurringIncome):c.interest()+c.minimumPrincipal();
            // Recurring service fees keep the billed source's per-head rate through a census change.
            double sourceHeads=accounts.getRowPeople(c.row());
            double recurringFees=sourceHeads>0?fees[c.row()]*c.headcount()/sourceHeads:bills[i];
            double projected=recurringFees+Math.max(0,accountFee)+cardService
                    +c.studentInterestAt(studentLoanRate)+Math.min(c.studentDebt(),c.studentRepayment());
            double budget=Math.max(0,recurringIncome-Math.max(actualFixed,projected)-c.baskets()*Math.max(0,foodPrice)
                    +c.savings()/HousingMarket.SAVINGS_MONTHS);
            budget=housingBid(budget,committedRent,plannedFactor);
            // The student facility available from founding funds housing shortfalls too.
            // It is settled as treasury lending in the normal household strike.
            if(c instanceof StudentHousehold)budget+=Math.max(0,cells[i].planningRoom());
            // ...and the households that rent are the cell's less its owners (HO1: the projected owners times the projected households).
            double owners=c.owners()*c.households();
            result.put(c.key(),new HousingResources(Math.max(0,fresh[i]-owners),budget,owners));
        }
        return result;
    }

    /** The kinds a census quote's homes are: those that stand, and those lost. */
    private static final Household.HomeKey EVERY_HOME=new Household.HomeKey(0,null,false),EVERY_HOME_LOST=EVERY_HOME.destroyed();
    /** A derived census quote: route actual saved stocks on a detached ledger, never arrivals' future cash. */
    Household[] housingCensusCells(FamilyModel families,double[] fresh) {
        HouseholdBalance projected=new HouseholdBalance();
        if(!projected.restoreCells(cellKeys(),toCellSaveArray(),Equity.COMPANIES))
            throw new IllegalStateException("Cannot project housing census stocks");
        projected.restoreBondsByCell(bondsByCellToSave());
        projected.restoreFlows(flowsToSave());
        projected.restoreInvestmentTaxes(investmentTaxesToSave());
        projected.restoreSecuredTaxes(securedTaxesToSave());
        projected.investmentPolicy=investmentPolicy;
        projected.investmentPrice=investmentPrice;
        projected.localPerUsd=localPerUsd;
        projected.paperRatio=paperRatio;
        projected.bondRatio=bondRatio;
        projected.minMove=minMove;
        projected.graduating=graduating;
        projected.studentLoanRate=studentLoanRate;
        projected.credit=credit;
        for(int i=0;i<cells.length;i++)projected.cells[i].dependants=cells[i].dependants;
        // The owners' homes (HO1) are not in the cell save array: what they come to, every kind that stands in one and every kind lost in another, so the
        // projected flows move the owners as the live ones will (AP11: a quote reads no kind, and bills no loan).
        for(Household c:cells){
            Household p=projected.cellByKey(c.key());
            if(p==null)throw new IllegalStateException("Cannot project housing census stocks");
            p.homes.clear();
            for(java.util.Map.Entry<Household.HomeKey,Household.HomePosition> e:c.homes.entrySet())p.homes.computeIfAbsent(e.getKey().lost()?EVERY_HOME_LOST:EVERY_HOME,k->new Household.HomePosition()).addSums(e.getValue(),1);
        }
        // Counterparties and receipts deliberately stay detached: this is a quote,
        // not a tax payment, security trade, inheritance booking or a cash settlement.
        Plan plan=projected.planFlows(families,false);
        housingRoute=projected.route(fresh,plan);
        projected.followThePeople(fresh,new double[cells.length],plan,true);
        return projected.cells;
    }

    /* ----- the doors follow the people (RES3c, 2026-11-25) ----- */
    /**
     * Who changes cell this month, for the typed market's leases (HousingMarket.carry()): each cell's households
     * coming into the month (before), and the households it sends to each other cell (moved).
     */
    public record HousingRoute(java.util.Map<String,Double> before,java.util.Map<String,java.util.Map<String,Double>> moved) {
        public static final HousingRoute NONE=new HousingRoute(java.util.Map.of(),java.util.Map.of());
    }
    /** The route the last housing quote struck (strikeHousingBudgets()): a quote's, not saved, struck again each month. */
    private HousingRoute housingRoute=HousingRoute.NONE;
    public HousingRoute housingRoute(){return housingRoute;}
    /**
     * The month's moves between cells as the money takes them: the flows' own (ageing on, retiring, a partner's
     * death), then the census's net change routed as SecurityRoute routes a stock with every household weighing one,
     * within the stock group first and then across the city. Leavers, estates and a loss no cell gains go nowhere.
     */
    private HousingRoute route(double[] fresh,Plan plan){
        int n=cells.length;double[] after=new double[n],arriving=new double[n],delta=new double[n];
        java.util.Map<String,Double> before=new java.util.TreeMap<>();
        java.util.Map<String,java.util.Map<String,Double>> moved=new java.util.TreeMap<>();
        for(int i=0;i<n;i++){after[i]=cells[i].households;before.put(cells[i].key(),cells[i].households);}
        for(Move m:plan.moves){after[m.from]-=m.out;if(m.to<0)continue;arriving[m.to]+=m.in;
            double h=Math.min(m.out,m.in);
            if(m.to!=m.from&&h>0)moved.computeIfAbsent(cells[m.from].key(),k->new java.util.TreeMap<>()).merge(cells[m.to].key(),h,Double::sum);}
        double[] loss=new double[Household.STOCK_GROUPS],gain=new double[Household.STOCK_GROUPS];
        for(int i=0;i<n;i++){after[i]=Math.max(0,after[i])+arriving[i];delta[i]=fresh[i]-after[i];
            if(delta[i]<0)loss[cells[i].stockGroup()]-=delta[i];else if(delta[i]>0)gain[cells[i].stockGroup()]+=delta[i];}
        double[] lossLeft=new double[n],gainLeft=new double[n];
        for(int i=0;i<n;i++){int r=cells[i].stockGroup();double row=Math.min(loss[r],gain[r]);
            if(delta[i]<0){double sent=row>0?-delta[i]*row/loss[r]:0;lossLeft[i]=-delta[i]-sent;
                if(sent>0)for(int j=0;j<n;j++)if(delta[j]>0&&cells[j].stockGroup()==r)
                    moved.computeIfAbsent(cells[i].key(),k->new java.util.TreeMap<>()).merge(cells[j].key(),sent*delta[j]/gain[r],Double::sum);}
            else if(delta[i]>0)gainLeft[i]=delta[i]*(row>0?1-row/gain[r]:1);}
        double cityLoss=0,cityGain=0;for(int i=0;i<n;i++){cityLoss+=lossLeft[i];cityGain+=gainLeft[i];}
        double city=Math.min(cityLoss,cityGain);
        if(city>0)for(int i=0;i<n;i++)if(lossLeft[i]>0){double sent=lossLeft[i]*city/cityLoss;
            for(int j=0;j<n;j++)if(gainLeft[j]>0)
                moved.computeIfAbsent(cells[i].key(),k->new java.util.TreeMap<>()).merge(cells[j].key(),sent*gainLeft[j]/cityGain,Double::sum);}
        return new HousingRoute(before,moved);
    }

    public void setRentShares(ToDoubleFunction<Household> shares) {
        this.rentShares = shares == null ? c -> 1 : shares;
    }

    /**
     * Dependants living in each cell the family matrix does not hold.
     *
     * A LIVE FUNCTION, like the census and the rent shares beside it, and for
     * the same reason: it is FamilyModel's figure, re-derived every month, and
     * a copy kept here would be a second version of it that drifts. Set by Game
     * off FamilyModel.dependantsPerOutsideHousehold(); nobody has anybody by
     * default, so a fixture that never sets it has the city it always had.
     */
    private ToDoubleFunction<Household> outsideDependants = c -> 0;

    public void setOutsideDependants(ToDoubleFunction<Household> kin) {
        this.outsideDependants = kin == null ? c -> 0 : kin;
    }

    /* =====================================================================
       THE PRICE AT THE CLINIC DOOR (2026-09-19)

       Jerus: a household that cannot pay the clinic's fee "goes without
       care", not without food. The rule is one household's and lives in
       Household.affordCare(); this is where the cells are handed what they
       need to apply it and where its two consequences land:

         THE SPLIT. The row's health bill follows the heads WHO PAID at the
         row level - HouseholdAccounts weights each row's people by
         carePaidShare(), so a row the price turned away is billed less -
         and within the row it follows heads as it always has. That second
         half is an approximation, the same one the split has always made,
         and it is kept deliberately: a re-split of the care part by paying
         heads within the row was written, and DenominationCheck went red a
         decade after a reform. The payers' bills rounded differently in
         the two units, a hair of borrowing came out positive in one twin
         and exactly zero in the other, and the gate on holding money
         abroad reads that sign. The bill follows heads; the people it is
         for are relieved at the row. The waiver makes one exception:
         treatment in the out-of-work row falls only on those still on EI.

         THE TEST. After every cell has settled and planned, each is asked
         what share of its FULL-SERVICE treatment bill fits after a basket
         for everybody in it - see the banner in Household. What it answers
         is read by Game.careAffordability() in the middle of the month, and
         becomes the share of its people the clinics treat. Treatment only:
         the funeral levy is on the same line of the statement but a fee of
         nothing must leave nobody priced out.

       The two bills arrive by row from HouseholdAccounts, through
       setCareBills(), for the strike that follows; a harness that never
       calls it gets the books it always got, with everybody served.
       ===================================================================== */

    /** This month's treatment fees by row, as the households were billed them, or null for a caller that does not price care. */
    private double[] careBillByRow;

    /** ...and the treatment bill the same rows would have faced at full service. */
    private double[] careBillFullByRow;

    /** The care bills the households skipped this month, summed over the city: what they ate instead. */
    private double lastCareSkipped;
    private boolean careWaiver;
    private double treatmentOnEi, unpaidTreatmentOnEi;

    /** Today's access rule and the previous month's bill can differ after a policy change. */
    void setCareWaiver(boolean waive, HouseholdAccounts accounts) {
        careWaiver = waive;
        treatmentOnEi = accounts.treatmentOnEi();
    }

    double unpaidTreatmentOnEi() { return unpaidTreatmentOnEi; }

    /** Remove the per-head treatment charge from the mixed row and put it on the one paying cell. */
    private void assignTreatment(double[] fresh, double[] fees, double[] billed, double treatment) {
        if (!(treatment > 0)) return;
        int payer = unemployedIndex[UnemployedHousehold.Status.ON_EI.ordinal()];
        double heads = 0;
        for (int i : unemployedIndex) heads += fresh[i] * cells[i].headcount();
        if (!(heads > 0)) return;
        for (int i : unemployedIndex) {
            double due = i == payer && fresh[i] > 0 ? treatment / fresh[i] : 0;
            fees[i] += due - treatment * cells[i].headcount() / heads;
            if (billed != null) billed[i] = due;
        }
    }

    /**
     * Hands the strike the month's treatment bills, by row: what the
     * households were billed (HouseholdAccounts.getRowCareBilled) and what
     * the same rows would have been billed at full service
     * (getRowCareFull). One strike's worth: advanceMonth() consumes them.
     */
    public void setCareBills(double[] treatmentBilled, double[] treatmentAtFullService) {
        this.careBillByRow = padRows(treatmentBilled);
        this.careBillFullByRow = padRows(treatmentAtFullService);
    }

    /**
     * Of a row's people, the share who paid for care at the last strike -
     * people-weighted over its cells, 1 for a row with nobody in it. What
     * HouseholdAccounts splits the next bill by.
     */
    public double carePaidShare(int row) {
        double people = 0, paid = 0;
        for (Household c : cells) {
            if (c.row() != row) continue;
            double n = c.people();
            people += n;
            paid += n * c.carePaid;
        }
        return people > 0 ? paid / people : 1;
    }

    /** The same, for every row at once, in row order. */
    public double[] carePaidShares() {
        double[] out = new double[ROWS];
        for (int r = 0; r < ROWS; r++) out[r] = carePaidShare(r);
        return out;
    }

    /** What the city's households skipped of their care bills this month, in money - and ate instead. */
    public double getCareSkipped() { return lastCareSkipped; }

    /* ----------------------- the student loan's rate (2026-09-21) -----------------------
     * The treasury's annual rate on a graduate's loan, told to every cell
     * before it settles or re-strikes, as the exchange rate is: a policy,
     * saved on TaxPolicy and handed in by Game each month and after a load.
     * A harness that never sets it gets the interest-free loan it always
     * had. See Household's THE LOAN'S RATE.
     */
    private double studentLoanRate = TaxPolicy.DEFAULT_STUDENT_LOAN_RATE;

    /** Sets the annual rate the graduates are charged this month. See TaxPolicy.getStudentLoanRate(). */
    public void setStudentLoanRate(double annual) {
        studentLoanRate = Math.max(0, Math.min(TaxPolicy.MAX_STUDENT_LOAN_RATE, annual));
    }

    /**
     * THE CITY'S LENDING RULES (HO4): the bank's CreditRules, read live, so a cap or a minimum the player moves reaches the next
     * settlement. Game hands in the bank's once (setCreditRules()); a fixture that never does has its own, at the defaults.
     */
    private CreditRules credit = new CreditRules();

    /** Reads the card's cap and minimum from these rules from now on. */
    public void setCreditRules(CreditRules rules) { credit = rules == null ? new CreditRules() : rules; }

    /** The rules the card is read by. */
    public CreditRules creditRules() { return credit; }

    /**
     * Stamps the card's cap and minimum on a cell before it settles, restrikes or is quoted, as the student loan's rate is; and what the bank's sales of
     * card loans do to them (LP1): the share it sold of the year's new card credit and the laxity of the card book, nothing where it has no book of sales.
     */
    private void stampCredit(Household c) {
        c.cardRateCap = credit.cardRateCap();
        c.cardMinimum = credit.cardMinimum();
        if (bank != null) {
            c.cardSoldShare = bank.packages().lambda(LoanPackage.Kind.CARDS);
            c.cardLaxity = bank.packages().bookLaxity(LoanPackage.Kind.CARDS);
        }
    }

    /* ---------------------- the bank's account fee (0.7.7) ----------------------
     * A month's fee on every housed household, in today's money - Game sets
     * it from Bank.accountFee() at the month's price index before the cells
     * settle, on both paths. Paid with the other fixed bills, so a household
     * that cannot meet it draws on its savings and its credit as it would for
     * the clinic's. housedShares says how much of a cell has a home: 1 for a
     * household in one (alone or sharing), 0 for the orphans, the prisoners
     * and the unhoused; set by Game off the same housing match the rent
     * shares come from. Nobody pays by default, so a fixture that never sets
     * it has the city it always had.
     */
    private double accountFee;
    private ToDoubleFunction<Household> housedShares = c -> 0;

    public void setAccountFee(double perHousehold) { this.accountFee = Math.max(0, perHousehold); }
    public double getAccountFee() { return accountFee; }

    /**
     * THE BANK'S CAPITAL RULE FOR THE MONTH (0.7.8), from
     * Bank.lendingGrowthLimit() and lendsOnlyToKeepBorrowersGoing(), set by
     * Game at the top of the month before any family borrows: each cell may
     * owe at most what it owes now, grown by the month's limit - nothing
     * more under the minimum, no limit while the bank lends freely. A
     * family's month of interest is outside it (Household.fundShortfall()),
     * and the car loans read it too (wantOf()). A balance nobody sets lends
     * freely, which is what the harnesses that build one by hand had.
     */
    public void setCapitalRule(double monthlyGrowth, boolean keepGoingOnly) {
        boolean free = !keepGoingOnly && Double.isInfinite(monthlyGrowth);
        double growth = keepGoingOnly || Double.isNaN(monthlyGrowth) ? 0 : Math.max(0, monthlyGrowth);
        for (Household c : cells) {
            c.capitalCeiling = free ? Double.POSITIVE_INFINITY : c.debt * (1 + growth);
        }
    }

    /**
     * Harness-only lender input for a native window with no card offers or
     * draws. This is not an exclusion stock: census and monthly cures must
     * not reopen the fixture's lender. All cells exist from construction,
     * including the empty cells that later receive arrivals. Not saved;
     * a fixture loading another city must supply its lender again.
     */
    void setCardLenderOpenForHarness(boolean open) {
        for (Household c : cells) c.cardLenderOpenForHarness = open;
    }

    /** What the bank sets aside against the families' debt (0.7.8), summed cell by cell - see Household.lossAllowance(). */
    public double lossAllowance() { return sum(Household::lossAllowance); }

    /** ...and how much of their debt is in cells that are in trouble. */
    public double debtInTrouble() { return sum(Household::debtInTrouble); }

    public void setHousedShares(ToDoubleFunction<Household> shares) {
        this.housedShares = shares == null ? c -> 0 : shares;
    }

    /** The fee one household is charged: every positive weighted household pays for its housed share. */
    private double accountFeeFor(Household c, double households) {
        if (!(households > 0) || accountFee <= 0) return 0;
        return accountFee * Math.max(0, Math.min(1, housedShares.applyAsDouble(c)));
    }

    /**
     * What each row's households will be charged in account fees this month,
     * on this census: the figure the household books show on their own line
     * (HouseholdAccounts.setAccountFees()), struck BEFORE the cells settle -
     * the books are split first - by the same census, the same emptiness and
     * the same fee the settle charges, so the two agree to the cent.
     */
    public double[] accountFeesByRow(ToDoubleBiFunction<FamilyStructure, PayTier> census) {
        double[] out = new double[ROWS];
        if (census == null) return out;
        double[] fresh = takeCensus(census);
        for (int i = 0; i < cells.length; i++) {
            out[cells[i].row()] += fresh[i] * accountFeeFor(cells[i], fresh[i]);
        }
        return out;
    }

    /** What the households paid the bank in account fees this month: the sum the bank takes. */
    public double totalAccountFees() { return sum(Household::totalAccountFees); }

    /** ...and the loan fees the bank added to what they owe on the credit they drew this month. The cars' are their own figures - see getCarLoanFees(). */
    public double totalLoanFees() { return sum(Household::totalLoanFees); }

    /** The annual rate the cells were last told. */
    public double getStudentLoanRate() { return studentLoanRate; }

    /* ------------------------------- the month ------------------------------- */

    private double lastWrittenOff;
    /** What the month's bankrupt households' savings repaid the bank before the rest of their debt was written off (HL1; Household.discharge()), in total: part of totalRepaid(). */
    private double lastSeized;
    private double lastLeaving;
    private double lastEvicted;
    private double lastStudentDebtTakenAway;
    private double lastTakenAway;
    /** What the month's newcomers brought as their opening buffer (OPENING_BUFFER_MONTHS): money from abroad into the savings. Not saved (HL1). */
    private double lastArrivedWith;
    /*
     * WHAT THE SETTLEMENT FOUND NOBODY PAID, OR NOBODY WAS HANDED (HL1, 2026-11-11; HL2, 2026-12-10). HL1 named these as the households'
     * own lines, money their settling made or lost with no pool on the other side. HL2 mended them: what no household paid of what the
     * sellers booked is a credit note on the sellers (getUnpaidSales(), Game.syncHouseholdAccounts()), and the census's two lines are
     * gone, every cell weighing in the savings pool. The three "unsettled" figures left name a row handed money with no household in
     * it to settle, which no measured city has had; MoneyAudit.households() notes them and LongPlaytest holds its own sum at nought.
     * Reset with the month, scaled with the others, not saved.
     */
    /** Bills the sellers booked in full and a household could not fund (Household.settle, unfunded), summed over the households: since HL2 a credit note on the sellers (getUnpaidSales()). */
    private double lastUnfunded;
    /** ...the part of it past each cell's shopping, the bills a cell could not fund once its shopping is counted unpaid first (HL2's measure of whether "Retail's first" ever spills). */
    private double lastUnfundedBeyondShopping;

    /**
     * The bills a cell's unfunded hole falls on, each written off by its own seller (HL2, REV-HL2); PAST_THE_BILLS is a hole deeper than
     * the bills, a take-home below nothing. The card's interest and the student loan's instalment are not among them: what a cell could
     * not fund of those stays owed (getCardInterestKept(), getInstalmentKept()).
     */
    public enum Unpaid { SHOPPING, RENT, BOARD, ROW_FEES, ACCOUNT_FEE, PARKING, POWER, STUDENT_INTEREST, PAST_THE_BILLS }

    /**
     * ...the same hole bill by bill (HL2, REV-HL2: each seller writes off its own bad debt). A cell's unfunded falls on its shopping
     * first; past it its owners' bills take theirs (payOwnerBills(), REV-HL2 r3) and the fixed bills share the rest (spreadUnfunded(),
     * REV-HL2 r2); summed over the households, and the row fees by row too, for Game.routeUnpaid() to split among their sellers. The
     * parts add up to getUnfunded(); the rows' fees add up to getUnpaid(ROW_FEES) and the fees of the rows with nobody left in them to
     * charge, getFeesToNobody() (REV-HL2's dry run).
     */
    private final double[] lastUnpaid = new double[Unpaid.values().length];
    private final double[] lastUnpaidRowFees = new double[ROWS];
    /** Row take-home with no positive recipient weight: the row total less what actual households settled. */
    private double lastUnsettledIncome;
    /** ...the fees the row was billed for treatment and tuition that no settled cell was charged. */
    private double lastUnsettledFees;
    /** ...and the fees of a row with no household left in it to charge, given back to their sellers as an unfunded bill is (REV-HL2's dry run). */
    private double lastFeesToNobody;
    /** ...the row's shopping that no settled cell paid: the sellers booked the sale, the cell that was to pay it was skipped. */
    private double lastUnsettledShopping;
    /** Rent booked without a positive household recipient; retained as an explicit reconciliation guard. */
    private double lastUnsettledRent;
    /** RES4: the parking the month's settled cells were billed (per-household bill times households), in the fixed bills with the fees. */
    private double lastParkingBilled;
    /** PW8: the power the month's settled cells were billed for their homes (per-household bill times households), in the fixed bills with the fees... */
    private double lastPowerBilled;
    /** ...and the same by the row, for the row's own statement (HouseholdAccounts.getRowPower()). */
    private final double[] lastPowerByRow = new double[ROWS];
    private double graduating;
    private double lastGraduated;
    private double lastDepositInterest;
    private double lastDelivered = 1;
    private double plannedSpend;
    private double hungryPeople;
    /** Everybody here at the census the hunger was struck on, whether the last sale measured them or not. */
    private double totalPeople;
    /** The people the hunger was measured on (PH1): nobody is no reading. Saved on its own (hungerMeasuredToSave()). */
    private double measuredPeople;
    /** ...of whom hungry even had the shops handed over all that was planned: the money half (0.7.27). */
    private double hungryAtFullShelves;

    public HouseholdBalance() {
        java.util.List<Household> built = new java.util.ArrayList<>();
        for (int[] row : index) java.util.Arrays.fill(row, -1);
        for (FamilyStructure shape : FamilyStructure.values()) {
            if (shape.isRetired()) continue;
            for (PayTier tier : PayTier.values()) {
                index[shape.ordinal()][tier.ordinal()] = built.size();
                built.add(new WorkingHousehold(shape, tier));
            }
        }
        // ...the young's, after the established's (HS2): seven shapes, six tiers each.
        for (int[] row : youngIndex) java.util.Arrays.fill(row, -1);
        for (FamilyStructure shape : FamilyStructure.values()) {
            if (shape.isRetired() || !AdultStage.YOUNG.forms(shape)) continue;
            for (PayTier tier : PayTier.values()) {
                youngIndex[shape.ordinal()][tier.ordinal()] = built.size();
                built.add(new WorkingHousehold(shape, tier, AdultStage.YOUNG));
            }
        }
        for (FamilyStructure shape : FamilyStructure.values()) {
            if (!shape.isRetired()) continue;
            // By the tier its people retired from (HS1): four shapes, six cells each.
            for (PayTier tier : PayTier.values()) {
                index[shape.ordinal()][tier.ordinal()] = built.size();
                built.add(new RetiredHousehold(shape, tier));
            }
        }
        // The people outside the families, after them, so every family cell
        // keeps its place. See Household's rows.
        for (UnemployedHousehold.Status s : UnemployedHousehold.Status.values()) {
            unemployedIndex[s.ordinal()] = built.size();
            built.add(new UnemployedHousehold(s));
        }
        studentIndex = built.size();
        built.add(new StudentHousehold());
        java.util.Arrays.fill(orphanIndex, -1);
        for (AgeBand b : new AgeBand[] { AgeBand.BABY, AgeBand.CHILD, AgeBand.TEEN }) {
            orphanIndex[b.ordinal()] = built.size();
            built.add(new OrphanHousehold(b));
        }
        // ...and the prisoners' ledger, last, so every cell before it keeps its place.
        prisonerIndex = built.size();
        built.add(new PrisonerHousehold());
        // ...and the owner families after them (BO1), the same reason.
        ownerIndex = built.size();
        built.add(new OwnerHousehold());
        cells = built.toArray(new Household[0]);
        bondCellIndex = java.util.HashMap.newHashMap(cells.length);
        for (Household c : cells) bondCellIndex.put(c.bondParticipant(), c);
        view = java.util.Collections.unmodifiableList(java.util.Arrays.asList(cells));
        carsToReplace = new double[cells.length];
    }

    /* =====================================================================
       EVERY HOUSEHOLD, OR ONE OF THEM

       "That way it's a lot easier to sum everything up, or modify across all."
       These are the sum and the modify.
       ===================================================================== */

    /** The cell for this shape at this tier: for a retired shape, the tier its people retired from (HS1); for a working shape, the established's (HS2: cell(shape, tier, stage) for either). */
    public Household cell(FamilyStructure shape, PayTier tier) {
        return cells[index[shape.ordinal()][tier.ordinal()]];
    }

    /** A working shape's cell at a tier for one adult stage (HS2), or null where the stage forms no such shape; a retired shape's is its cell(shape, tier) whatever the stage. */
    public Household cell(FamilyStructure shape, PayTier tier, AdultStage stage) {
        if (shape.isRetired() || stage == AdultStage.ESTABLISHED) return cell(shape, tier);
        int i = youngIndex[shape.ordinal()][tier.ordinal()];
        return i < 0 ? null : cells[i];
    }

    /** Every working cell of a shape at a tier, the established's first (HS2): what a screen's one cell of the matrix is the sum of. */
    public java.util.List<Household> stagesOf(FamilyStructure shape, PayTier tier) {
        java.util.List<Household> out = new java.util.ArrayList<>(2);
        for (AdultStage g : new AdultStage[] { AdultStage.ESTABLISHED, AdultStage.YOUNG }) {
            Household c = cell(shape, tier, g);
            if (c != null && (g == AdultStage.ESTABLISHED || !out.contains(c))) out.add(c);
        }
        return out;
    }

    /**
     * Months of cover (UX20, docs/queue/UX20.md 7): what a matrix cell's households have put by, per household
     * across stagesOf(), over the month's shortfall its statement shows (HouseholdAccounts.cellStatement()'s left
     * over, below nothing: a retired cell's is the slot's, the statement its left over prints, REV-UX20). Infinity for a cell that is never short (left over at or above nothing), NaN for a
     * cell nobody lives in, 0 for one short with nothing put by. Reads; changes nothing. WHY: Household money's
     * "months of cover" view of the matrix wants how long a short cell can carry on, and a screen that divided
     * savings by the shortfall itself would be the arithmetic the page is not allowed to keep.
     */
    public double monthsOfCover(FamilyModel families, HouseholdAccounts accounts, FamilyStructure shape, PayTier tier) {
        return cover(stagesOf(shape, tier), accounts.cellStatement(families, shape, tier).left());
    }

    /**
     * Months of cover for one adult stage's cell of a shape at a tier (cell(shape, tier, stage)), the matrix's band
     * row uses that stage's own savings and paid food help. NaN where the stage forms no such shape or nobody lives in it.
     */
    public double monthsOfCover(FamilyModel families, HouseholdAccounts accounts, FamilyStructure shape, PayTier tier, AdultStage stage) {
        Household c = cell(shape, tier, stage);
        if (c == null) return Double.NaN;
        HouseholdAccounts.Statement s = shape.isRetired() ? accounts.cellStatement(families, shape, tier)
                : accounts.statementFor(families, shape, tier, stage);
        return cover(java.util.List.of(c), s.left());
    }

    /** Months of cover of these cells at this left over: their savings a household over the shortfall; NaN with no household, infinite where never short. */
    private static double cover(java.util.List<Household> cells, double left) {
        if (cells.size() == 1) {
            Household cell = cells.getFirst();
            // A single ledger already has savings per household. Use the same arithmetic as its detail view.
            return cell.households() > 0 ? HouseholdBooks.coverOf(cell.savings(), left) : Double.NaN;
        }
        double homes = 0, putBy = 0;
        for (Household c : cells) {
            homes += c.households();
            putBy += c.households() * c.savings();
        }
        if (!(homes > 0)) return Double.NaN;
        if (left >= 0) return Double.POSITIVE_INFINITY;
        return Math.max(0, putBy / homes) / -left;
    }

    /**
     * A retired shape's cells, one for each tier its people retired from, in
     * tier order (HS1: there was one cell a shape, cell(shape), until the
     * retired kept their former tier). A row of the screens is their sum.
     */
    public java.util.List<Household> cells(FamilyStructure shape) {
        if (!shape.isRetired()) {
            throw new IllegalArgumentException(shape + " is a working shape: one cell a tier, cell(shape, tier)");
        }
        java.util.List<Household> out = new java.util.ArrayList<>(PayTier.values().length);
        for (PayTier t : PayTier.values()) out.add(cells[index[shape.ordinal()][t.ordinal()]]);
        return out;
    }

    /** Households of a retired shape, every former tier together. */
    public double retiredHouseholds(FamilyStructure shape) {
        double n = 0;
        for (Household c : cells(shape)) n += c.households;
        return n;
    }

    /**
     * A retired cell's share of its shape's households, every former tier
     * together, as the last census left them: a sixth each when the shape is
     * empty, so the shares always add to one. 1 for any other cell. For a
     * reader that has the census by shape and needs it by cell (Game's doors).
     */
    public double tierShareOf(Household c) {
        if (!(c instanceof RetiredHousehold)) return 1;
        double all = retiredHouseholds(c.shape());
        return all > 0 ? c.households / all : 1.0 / PayTier.values().length;
    }

    /** The out-of-work cell in this situation. */
    public UnemployedHousehold unemployed(UnemployedHousehold.Status status) {
        return (UnemployedHousehold) cells[unemployedIndex[status.ordinal()]];
    }

    /** The students' cell. */
    public StudentHousehold students() { return (StudentHousehold) cells[studentIndex]; }

    /** The orphans of a child band, or null for a band that has none. */
    public OrphanHousehold orphans(AgeBand band) {
        int i = orphanIndex[band.ordinal()];
        return i < 0 ? null : (OrphanHousehold) cells[i];
    }

    /** The prisoners' ledger. */
    public PrisonerHousehold prisoners() { return (PrisonerHousehold) cells[prisonerIndex]; }

    /** The owner families' ledger: one two-adult household per company with a family. */
    public OwnerHousehold owners() { return (OwnerHousehold) cells[ownerIndex]; }

    /** Switches the owner line on or off (BO1); see ownerLine. Game switches it on. */
    public void setOwnerLine(boolean on) { ownerLine = on; }

    public boolean isOwnerLine() { return ownerLine; }

    /** How many companies have an owner family. */
    public int ownerFamilies() {
        int n = 0;
        for (int m : ownerFloorMonths) if (m >= 0) n++;
        return n;
    }

    /** True when this company (Equity.COMPANIES index) has an owner family. */
    public boolean hasOwnerFamily(int company) { return ownerFloorMonths[company] >= 0; }

    /** The line's state for the save: company key to months at the floor, only the companies with a family, in company order. */
    public java.util.Map<String, Integer> ownerLineForSave() {
        java.util.Map<String, Integer> line = new java.util.LinkedHashMap<>();
        for (int c = 0; c < ownerFloorMonths.length; c++) {
            if (ownerFloorMonths[c] >= 0) line.put(Equity.COMPANIES[c], ownerFloorMonths[c]);
        }
        return line;
    }

    /** Restores the line from a save; null or a missing key means no family, an unknown key is skipped. */
    public void restoreOwnerLine(java.util.Map<String, Integer> line) {
        java.util.Arrays.fill(ownerFloorMonths, -1);
        if (line == null) return;
        for (java.util.Map.Entry<String, Integer> e : line.entrySet()) {
            if (e.getKey() == null || e.getValue() == null) continue;
            for (int c = 0; c < Equity.COMPANIES.length; c++) {
                if (Equity.COMPANIES[c].equals(e.getKey())) {
                    ownerFloorMonths[c] = Math.max(0, e.getValue());
                    break;
                }
            }
        }
    }

    /**
     * A YEAR AT THE FLOOR SENDS A FAMILY BACK (BO1; Jerus, 2026-11-02: "if
     * sector goes broke he just joins the regular pop pool"). Once a month,
     * for each company with a family: its fair value at the exchange's floor
     * (the predicate: Exchange.atFloor) is one more month at it, and at
     * OwnerHousehold.OWNER_BROKE_MONTHS the family leaves the line; a month
     * off the floor starts the count again. The family is dropped here and the
     * census, next month, takes its two adults out of the owner cell: see
     * followThePeople(). A company not in issue (the predicate listed) is
     * not at any floor: it is waiting for its family, which the census
     * forms while the owner cell is empty; once the cell holds families and
     * the company has still not listed, the listing was not retried and the
     * family it reserved is let go (the stranger's review, 2026-11-10: it
     * sat out of the labour force for a year at a floor it never had).
     * Nothing with the line off.
     */
    public void tallyOwnersAtFloor(java.util.function.IntPredicate atFloor, java.util.function.IntPredicate listed) {
        if (!ownerLine) return;
        for (int c = 0; c < ownerFloorMonths.length; c++) {
            if (ownerFloorMonths[c] < 0) continue;
            if (!listed.test(c)) {
                if (owners().isEmpty()) continue;
                ownerFloorMonths[c] = -1;
                System.out.println("The family reserved to own " + Equity.COMPANIES[c] + " rejoins the working population: the company did not list once its family was there.");
                continue;
            }
            if (!atFloor.test(c)) {
                ownerFloorMonths[c] = 0;
                continue;
            }
            ownerFloorMonths[c]++;
            if (ownerFloorMonths[c] >= OwnerHousehold.OWNER_BROKE_MONTHS) {
                ownerFloorMonths[c] = -1;
                System.out.println("The owner family of " + Equity.COMPANIES[c] + " rejoins the working population: the company's fair value sat at the exchange's floor for "
                        + OwnerHousehold.OWNER_BROKE_MONTHS + " months running.");
            }
        }
    }

    /**
     * A company whose equity was taken (a failed bank's resolution) has
     * nothing left to own: its family leaves the line at once, for the working
     * population (BO1). No family, nothing to do.
     */
    public void ownerCompanyFailed(int company) {
        if (ownerFloorMonths[company] < 0) return;
        ownerFloorMonths[company] = -1;
        System.out.println("The owner family of " + Equity.COMPANIES[company] + " rejoins the working population: the company failed and its equity was taken (a bank's resolution).");
    }

    /** Every cell, in the fixed order. Read-only. */
    public java.util.List<Household> cells() { return view; }

    public int cellCount() { return cells.length; }

    public void forEach(Consumer<Household> action) {
        for (Household c : cells) action.accept(c);
    }

    /** Adds a figure up across every cell. */
    public double sum(ToDoubleFunction<Household> figure) {
        double total = 0;
        for (Household c : cells) total += figure.applyAsDouble(c);
        return total;
    }

    /** ...or across one row: a tier's cells, or the retired. */
    public double sumRow(int row, ToDoubleFunction<Household> figure) {
        double total = 0;
        for (Household c : cells) if (c.row() == row) total += figure.applyAsDouble(c);
        return total;
    }

    /** Households in the row: the denominator of every per-household row figure. */
    public double rowHouseholds(int row) {
        return sumRow(row, Household::households);
    }

    /** A row total, per household of the row. Zero for an empty row. */
    private double perHousehold(int row, ToDoubleFunction<Household> perCell) {
        double homes = rowHouseholds(row);
        if (homes <= 0) return 0;
        double total = 0;
        for (Household c : cells) {
            if (c.row() == row) total += perCell.applyAsDouble(c) * c.households;
        }
        return total / homes;
    }

    /* =====================================================================
       THE MONTH

       Settles the month that just ran, then plans the next one. Both here,
       because the plan IS the settlement's other half: what a household can
       spend next month is exactly what this month left it holding.

       WHAT IT IS HANDED. The census is who lives here now, by cell -
       FamilyModel.get, with the retired at tier index 0 by that class's
       convention. The money comes as ROW totals, straight off the books
       HouseholdAccounts keeps: the tier's take-home, its fees, what it
       actually spent in the shops. Split here, by the one rule that makes the
       sum of the cells the row exactly - income by grown-ups, fees by people,
       the shop by who planned to spend - so nothing on the city's books is
       re-derived and every figure on the tier row is the sum of the cells
       under it.
       ===================================================================== */

    /**
     * @param census           households in each cell, as FamilyModel::get
     * @param rowDisposable    row total of wages + pensions - tax - contributions
     * @param rentPerHousehold what one let home pays, the same for all of them
     * @param rowFees          row total of healthcare fees and tuition
     * @param rowShopping      row total actually spent in the shops this month
     * @param foodPricePerHead one person's monthly basket at today's shelf price
     * @param riskFreeAnnual   the bank's household rate, which each household's
     *                         months owed sit on (Bank.householdRate() since
     *                         0.7.7; the city's own borrowing rate before it)
     * @param supplyRatio      the share of the baskets asked for at the price that
     *                         the shops handed over (Retail.getHouseholdShare();
     *                         of what was planned until 0.7.43) - the screens'
     *                         figure, which the hunger no longer reads
     */
    public void advanceMonth(ToDoubleBiFunction<FamilyStructure, PayTier> census,
                             double[] rowDisposable, double rentPerHousehold,
                             double[] rowFees, double[] rowShopping,
                             double foodPricePerHead, double riskFreeAnnual,
                             double supplyRatio) {

        rowDisposable = padRows(rowDisposable);
        rowFees = padRows(rowFees);
        rowShopping = padRows(rowShopping);
        if (census == null || rowDisposable == null || rowDisposable.length != ROWS) {
            return;   // refused whole, per the standing rule on state arrays
        }

        // The month's flows first, used up here (HS1): the census splits the
        // retired across their former tiers by the households after them.
        Plan plan = planFlows(census, true);
        double[] fresh = takeCensus(census, plan.after);

        /*
         * HUNGER, BEFORE ANYTHING IS OVERWRITTEN.
         *
         * What each household was handed at the last sale against the baskets
         * it needs (0.7.43; its plan times the supply ratio until then). Two
         * failures make it, and they are different - one is a household priced
         * out, the other is a city with no stock - so a player who fixes the
         * wrong one gets nowhere. Measured against a basket a head, because a
         * household that wanted a better television and bought a worse one is
         * not hungry.
         */
        hungryPeople = 0;
        totalPeople = 0;
        measuredPeople = 0;
        hungryAtFullShelves = 0;
        lastWrittenOff = 0;
        lastSeized = 0;
        lastLeaving = 0;
        lastEvicted = 0;
        lastTakenAway = 0;
        lastArrivedWith = 0;
        lastUnfunded = 0;
        lastUnfundedBeyondShopping = 0;
        java.util.Arrays.fill(lastUnpaid, 0);
        lastCardInterestKept = 0;
        lastInstalmentKept = 0;
        java.util.Arrays.fill(lastUnpaidRowFees, 0);
        unpaidTreatmentOnEi = 0;
        lastUnsettledIncome = 0;
        lastUnsettledFees = 0;
        lastFeesToNobody = 0;
        lastUnsettledShopping = 0;
        lastUnsettledRent = 0;
        lastParkingBilled = 0;
        lastPowerBilled = 0;
        java.util.Arrays.fill(lastPowerByRow, 0);
        clearOwnerMonth();
        // The month's flows and the estates (HS1), struck again by followThePeople().
        java.util.Arrays.fill(lastFlowHouseholds, 0);
        java.util.Arrays.fill(lastFlowSavings, 0);
        lastEstateRepaid = 0;
        lastEstateWrittenOff = 0;
        lastEstatePassed = 0;
        beginTaxMonth();
        startDepartures();
        lastPoolSavings = 0;
        lastAbroadTakenAway = 0;
        lastCareSkipped = 0;
        java.util.Arrays.fill(lastSharesTakenAway, 0);
        for (Household c : cells) { c.dividends = 0; c.taxedGains = 0; }
        /*
         * WHAT THE SHOPS ACTUALLY HANDED OVER, as a share of what was asked
         * for at the price (2026-09-17; Retail.getHouseholdShare(), sold over
         * the baskets demanded at the shelf price since 0.7.43). It used to
         * be getSupplyRatio(), whose denominator the shops had already capped
         * at their own coverage. Since 0.7.43 it is the screen's figure and
         * nothing more: the eating below reads the baskets each household was
         * actually handed, which add up to what was sold by construction.
         */
        double delivered = Math.max(0, Math.min(1, supplyRatio));
        lastDelivered = delivered;
        /* =================================================================
           ...AND A MEAL OUT IS FOOD (2026-09-18)

           Jerus's rule for the kitchens: *a meal out replaces groceries*. This
           line is where it is true of anything. A restaurant meal is one
           ninetieth of a person-month of eating, and one person-month of
           eating costs `foodPricePerHead` - so what the household ate out is
           worth that much of the subsistence it would otherwise have had to
           buy at a shop.

           IT IS PRICED AT THE GROCER'S, NOT AT THE RESTAURANT'S, and that is
           the whole of the honesty here. A kitchen charges two and a half to
           five times what the food in the plate cost, and NONE of that markup
           is nourishment: it is wages, rent and somebody else's washing up.
           Counting the ticket would have a city fill its stomachs by putting
           its prices up.

           WHAT THIS BUYS THE MODEL is a second door. Retail's binding
           constraint is coverage times the operating rate - people the shops
           can physically serve - and a city at that wall has been unable to
           feed anybody a different way. Now it can build kitchens, and they
           compete for the same thirteen foods, which is exactly the pressure
           on the food price Jerus asked for when he chose to let the basket
           get dearer rather than bigger.

           A MONTH LATE, AND ON THE RIGHT SIDE OF THE BOUNDARY. `ate` is
           already last month's - the baskets each household was handed at last
           month's sale (last month's plan against last month's delivery until
           0.7.43) - so last month's meals belong beside it. See
           Household.mealsEaten.
           ================================================================= */
        /*
         * IN BASKETS SINCE 0.7.43 (spec-inflation.md 4.2). What a household
         * ate is the baskets the shops handed it at the last sale
         * (allocateGroceries()) and the meals it ate out, a ninetieth of a
         * basket each, against the baskets it needed at that sale - all three
         * positions the sale wrote, so a reload counts what the live city
         * counts (a cell struck empty at the plan and grown since needed
         * nothing at the sale, whatever a re-struck plan says) - the same comparison the
         * money one was, with the price taken out of both sides. It used to be
         * the plan times the share delivered, in money, against subsistence:
         * one share for the whole city, so the shortage fell on everybody
         * alike; the allocation prices the poorest out first now, and this is
         * where that shows.
         */
        double basketsPerMeal = ham.citybuildersim.sectors.Restaurants.PERSON_MONTHS_PER_MEAL;
        lastMealsEaten = 0;
        for (int i = 0; i < cells.length; i++) {
            Household c = cells[i];
            totalPeople += fresh[i] * c.headcount();
            lastMealsEaten += c.mealsEaten * c.households;
            double ate = c.groceriesGot + c.mealsEaten * basketsPerMeal;
            // Struck per household of the cell the sale fed, carried with them through the census, and counted there (PH1;
            // countHunger()). A cell the sale asked nothing of was not measured by it.
            c.fedPeople = c.groceriesNeed > 0 ? c.headcount() : 0;
            c.wentShort = ate < c.groceriesNeed ? c.fedPeople * (1 - ate / c.groceriesNeed) : 0;
            /*
             * ...AND THE SAME AT FULL SHELVES (0.7.27): what the household
             * would have been short of had the shops handed over every basket
             * it asked for at the price they charged (groceriesAsked, 0.7.43;
             * its plan until then). That is the money half of the hunger
             * above - priced out; the rest is the shelves. The People page
             * splits GOING SHORT by it, so a player can tell the two failures
             * apart. Nothing reads it in the month.
             */
            double askedFed = c.groceriesAsked + c.mealsEaten * basketsPerMeal;
            c.shortAtFullShelves = askedFed < c.groceriesNeed ? c.fedPeople * (1 - askedFed / c.groceriesNeed) : 0;
            /*
             * READ, THEN CLEARED, here rather than in clearWorking(), because
             * this field is the one thing in the cell that is deliberately a
             * month old. Leaving it would feed a household the same dinner
             * every month for ever.
             */
            c.mealsEaten = 0;
        }

        /*
         * WHO DID THE SHOPPING, decided before anything is overwritten.
         *
         * The row's takings are split across its cells by the baskets each
         * was handed at the sale (0.7.43; by the plan until then) - a cell
         * that was priced out is a cell that bought less, not one that ran a
         * deficit, and since every basket was charged the one price, each
         * cell pays exactly its baskets at it. With nothing handed over yet
         * (the founding month) the split follows people, which is what the
         * model did before there was a budget.
         */
        double[] shopWeight = new double[cells.length];
        double[] rowShopWeight = new double[ROWS];
        boolean[] rowHasPlan = new boolean[ROWS];
        for (Household c : cells) {
            if (c.groceriesGot * c.households > 0) rowHasPlan[c.row()] = true;
        }
        for (int i = 0; i < cells.length; i++) {
            Household c = cells[i];
            shopWeight[i] = rowHasPlan[c.row()] ? c.groceriesGot * c.households : fresh[i] * c.headcount();
            rowShopWeight[c.row()] += shopWeight[i];
        }

        /* ---- what each cell is handed, per household ---- */
        double[] payShare = new double[cells.length], ei = new double[cells.length];
        double[] disposablePer = splitIncome(census, fresh, rowDisposable, payShare, ei);
        double[] feesPer = splitByPeople(fresh, rowFees);
        /*
         * ...AND THE TWO TREATMENT BILLS BESIDE THEM (2026-09-19), per
         * household by the same heads: what the row was billed for treatment
         * and what it would have been billed at full service, for the
         * affordability test at the bottom of the loop. Only the waiver
         * changes which people within a row receive the bill.
         */
        double[] careBilledPer = careBillByRow == null ? new double[cells.length]
                : splitByPeople(fresh, careBillByRow);
        double[] careFullPer = careBillFullByRow == null ? new double[cells.length]
                : splitByPeople(fresh, careBillFullByRow);
        assignTreatment(fresh, feesPer, careBilledPer, treatmentOnEi);
        careBillByRow = null;
        careBillFullByRow = null;
        double[] buffer = new double[cells.length];
        for (int i = 0; i < cells.length; i++) {
            buffer[i] = Math.max(0, disposablePer[i]) * OPENING_BUFFER_MONTHS;
        }

        /* ---- the stock belongs to the people, not to the cells ---- */
        followThePeople(fresh, buffer, plan);
        countHunger();
        // ...the board, on the census the clearing struck its leases on, billed with the rents (RES3, HousingMarket.strikeBoard()).
        BoardStrike boarded = board.apply(this);
        lastUnsettledRent += boarded.unsettled();

        /* ---- and every household's month ---- */
        plannedSpend = 0;
        // HL1 (2026-11-11): what the rows were handed, to set against what the cells that settled were (the difference is the cells too small to settle).
        double settledIncome = 0, settledFees = 0, settledShopping = 0;
        boolean[] rowHeld = new boolean[ROWS];   // a row with a household in it to charge its fees (REV-HL2's dry run)
        for (int i = 0; i < cells.length; i++) {
            Household c = cells[i];
            if (!(c.households > 0)) {
                // Exact zero has no recipient. Positive fractional households
                // received their weighted income and owe their actual bills.
                // REV-RES4: ...and so the rent struck on a cell with no household left to bill is its whole struck rent, not the per-household
                // bill times none (always zero: the landlords booked it and no household paid it); a bay booked on it is unsettled beside it.
                lastUnsettledRent += rentTotal(c);
                lastUnsettledRent += parkingTotal(c);
                c.clearWorking();
                continue;
            }
            double spentPer = rowShopping == null || rowShopWeight[c.row()] <= 0 ? 0
                    : rowShopping[c.row()] * shopWeight[i] / rowShopWeight[c.row()] / c.households;

            c.rentShare = Math.max(0, rentShares.applyAsDouble(c));
            // ...and a boarder's board, the second part of its rent line, owed its hosts (RES3).
            double rentOwn = rentBill(c,rentPerHousehold), boardOut = boarded.out(c);
            double rentDue = rentOwn + boardOut;
            c.studentLoanRate = studentLoanRate;
            stampCredit(c);
            // ...and the bank's account fee with the other fixed bills (0.7.7).
            double accountDue = accountFeeFor(c, c.households);
            // RES4: the bays its households lease, a fixed bill the next housing budget sees as it sees fuel.
            double parkingDue = parkingBill(c);
            // PW8: ...and the power of the homes they live in, a fixed bill beside it, booked in full by the utility.
            double powerDue = powerBill(c);
            // HO1: the owners' bills of the opening positions, fixed bills with the others: the mortgage, and per home the tax, the fee and the costs.
            java.util.List<OwnerLine> ownerLines = ownerLinesOf(c);
            double ownerDue = 0;
            for (OwnerLine l : ownerLines) ownerDue += l.total();
            // ...the owners' own apart: who still owes on a home it lost rents, and pays it out of a renter's budget.
            double ownHomes = 0;
            for (OwnerLine l : ownerLines) if (!l.key.lost()) ownHomes += l.total();
            if (ownHomes > 0) ownerBill.put(c.key(), ownHomes);
            double feesDue = feesPer[i] + accountDue + parkingDue + powerDue + ownerDue;
            lastParkingBilled += parkingDue * c.households;
            lastPowerBilled += powerDue * c.households;
            lastPowerByRow[c.row()] += powerDue * c.households;
            // ...a host's board, its boarders' rent lines, credited in full as the month's income, as a landlord books a rent (RES3).
            c.settle(disposablePer[i] + boarded.in(c), rentDue, feesDue, spentPer,
                    foodPricePerHead, riskFreeAnnual, liquidity, localPerUsd);
            // HO1: what an owner cell could not fund of its bills is arrears on its homes, never a bill paid to anyone: off its unfunded line.
            // ...its hole past its shopping only (REV-HL2 r3): the shops go unpaid first, then the mortgage, the first of the priority debts.
            if (ownerDue > 0) payOwnerBills(c, ownerLines, ownerDue, spentPer);
            c.accountFee = accountDue;
            // Capture the instalment charged here. keepOwed can return unpaid principal to the loan
            // below, reducing studentRepaid without reducing the bill that came off afterFixed.
            c.allocation = new Household.Allocation(payShare[i], ei[i], rentDue, feesPer[i], accountDue, parkingDue,
                    powerDue, ownerDue, c.minimumPaid() + c.studentRepaid() + c.studentInterest());
            // HL1 (2026-11-11): the bills a household could not fund (the sellers booked them in full), and what this cell was handed of the rows' totals.
            // ...less what of it stays owed, the card's interest and the student instalment (REV-HL2 r2): no seller's sale went unpaid, and
            // spreadUnfunded() takes both off the cell's unfunded (REV-HL2 r3), owed and not gone without, so the eviction and isCutOff() read the rest.
            spreadUnfunded(c, spentPer, rentOwn, boardOut, feesPer[i], accountDue, parkingDue, powerDue);
            lastUnfunded += c.unfunded * c.households;
            lastUnfundedBeyondShopping += Math.max(0, c.unfunded - spentPer) * c.households;
            settledIncome += disposablePer[i] * c.households;
            settledFees += feesPer[i] * c.households;
            settledShopping += spentPer * c.households;
            rowHeld[c.row()] = true;

            /*
             * EVICTION (2026-09-11). Jerus: once EI is over and the savings are
             * gone, a share leaves and the rest are unhoused. The cells are
             * averages, so the share of the fixed bills nobody could fund is
             * the share of the households who could not pay them - a level
             * struck from the month, not a rate typed in. Unemployment moves
             * them next month.
             *
             * ...AND ON THE TYPED MARKET, THE DOOR IT COULD NOT FUND (RES3,
             * 2026-11-25). Main's rentDue > 0 reads "holds a home": every
             * housed cell pays a pooled share. The typed market bills only a
             * door a household funds, so a household past EI whose savings
             * are gone owes none (a guest, or nobody's tenant) and was never
             * struck: on the 1900 city 250 such households piled up past EI
             * by m270 (main 8.9) and unemployment stood at 27% (main 12.5%).
             * The clearing has already refused it the door, so the unfunded
             * test alone strikes it, and Unemployment moves it as main's.
             */
            if (c.canBeEvicted() && c.unfunded > 0 && (rentDue > 0 || Double.isFinite(rentBills.applyAsDouble(c)))) {
                double bills = rentDue + feesDue - ownerDue + c.interest;      // HO1: an owner's arrears are not an eviction
                c.evicted = c.households * Math.min(1, c.unfunded / bills);
                lastEvicted += c.evicted;
            }

            lastWrittenOff += c.chargeOff();
            lastSeized += c.seizedSavings * c.households;
            lastLeaving += c.bankrupt * LEAVE_ON_BANKRUPTCY;

            // The food assistance voucher, on the month just settled, before
            // the plan adds it to the money the household takes to the grocer -
            // its means test on the year's investment income, smoothed here
            // once a month (0.7.45; see MEANS_INCOME_MONTHS).
            c.meansIncome += (Math.max(0, c.investmentIncome) - c.meansIncome) / MEANS_INCOME_MONTHS;
            c.voucher = foodAssistanceFor(c, foodPricePerHead);
            plannedSpend += c.plan(localPerUsd, paperRatio, spendFactor, bondRatio) * c.households;

            /*
             * AND WHETHER IT CAN AFFORD THE CLINIC (2026-09-19), asked last,
             * of the plan just struck: what fits after a basket for everybody
             * is paid, and the rest of its people go without care rather
             * than without food. See Household.affordCare(). With no bill -
             * a caller that does not price care, or a fee scale of 0 -
             * everybody is served.
             */
            boolean covered = careWaiver && UnemployedHousehold.eligibleForCareWaiver(c);
            c.affordCare(covered ? 0 : careFullPer[i], careBilledPer[i]);
            lastCareSkipped += c.careSkipped * c.households;
        }
        /*
         * WHAT THE ROWS WERE HANDED THAT NO CELL TOOK (HL1, 2026-11-11). The
         * pools paid the rows' take-home and billed their fees and their
         * shopping in full. Every positive household settles its share; a row
         * with no recipient weight hands nothing to anybody. The difference
         * remains explicit in the household identity. The account fee is not in it:
         * it is charged and booked for settled cells alike.
         */
        homeMonth();                // HO1: ...and the owners' loans are a month on, every cell's bill paid or behind
        lastUnsettledIncome += sumOfRows(rowDisposable) - settledIncome;
        /*
         * ...AND THE FEES OF A ROW WITH NOBODY LEFT IN IT (REV-HL2's dry run, 2026-12-11). The clinic's and the schools' fees, the
         * fares and the fuel are a row's from the month before, so a row whose people all left or moved a tier since is billed with
         * no household in it to charge: LandmassCheck's Rotterdam city, 1.63 on row 3 in m1178 of 1,200, the own line's one month.
         * A bill nobody was there to pay was never paid: it goes back to its seller as an unfunded row's fees do (Game.routeUnpaid(),
         * the city its part, Retail the rest), and the own line keeps what a row with households in it left unhanded, a fault.
         */
        double feesToNobody = 0;
        for (int r = 0; rowFees != null && r < ROWS && r < rowFees.length; r++) {
            if (rowHeld[r] || !(rowFees[r] > 0)) continue;
            lastUnpaidRowFees[r] += rowFees[r];
            feesToNobody += rowFees[r];
        }
        lastFeesToNobody += feesToNobody;
        lastUnsettledFees += sumOfRows(rowFees) - settledFees - feesToNobody;
        lastUnsettledShopping += sumOfRows(rowShopping) - settledShopping;

        /*
         * AND THE MONTH'S INVESTMENT INCOME IS SPENT ONCE (2026-09-17).
         *
         * Cleared HERE, after every cell has planned, and not at the top of
         * this method beside `c.dividends = 0`. Two reasons, and the second is
         * the one that would have cost a day:
         *
         * IT HAS TO SURVIVE UNTIL plan(), which runs at the bottom of the loop
         * above. Clearing it at the top would hand every household a zero.
         *
         * AND THE LOAD PATH MUST REPRODUCE THE SAME PLAN. The restrike loop in
         * planOnly() re-plans without coming through here, so anything
         * plan() reads has to be a SAVED stock that a reload restores
         * unchanged - which is why investmentIncome is saved and why nothing
         * clears it except this line. A field cleared inside plan() would give
         * one answer live and another on reload, and LongPlaytest compares
         * those two every single month.
         *
         * (One input breaks the rule since 0.7.3: the spend factor, which is
         * not saved. The load path strikes it on the deposit rate and the
         * index the save restored - the month's closing figures, the ones the
         * NEXT month's plan is struck at - so a reloaded plan is not the saved
         * month's to the bit. The design note, the-demand-channel.md section
         * 4, reads it as harmless because the retail capacity is carried; it
         * is on the list.)
         */
        for (Household c : cells) c.investmentIncome = 0;
    }

    /**
     * A seven-row array - the tiers and the retired, from a caller written
     * before the people outside the families had rows - padded with empty
     * rows (or a ten-row one from before the prisons, an eleven-row one from
     * before the owner families). Nobody is in them unless the outside census says so.
     */
    private static double[] padRows(double[] rows) {
        if (rows == null || (rows.length != ROWS_BEFORE_OUTSIDE
                && rows.length != Household.ROWS_BEFORE_PRISON && rows.length != Household.ROWS_BEFORE_OWNER)) return rows;
        return java.util.Arrays.copyOf(rows, ROWS);
    }

    /** The sum of a row array, nothing for no array (HL1: what the rows were handed, against what the cells took). */
    private static double sumOfRows(double[] rows) {
        double sum = 0;
        if (rows != null) for (double r : rows) sum += r;
        return sum;
    }

    /**
     * A census by adult stage (HS2): the working households of a shape at a
     * tier in one stage. It is a census by shape and tier too, the stages
     * summed, so every reader of one reads it; FamilyModel is one. A census
     * by shape and tier alone - a harness's by-hand counts - is read as every
     * working household established (byStage()), which is the city before
     * the stages.
     */
    @FunctionalInterface
    public interface Census extends ToDoubleBiFunction<FamilyStructure, PayTier> {
        double households(FamilyStructure shape, PayTier tier, AdultStage stage);

        /** The share of a cell's grown-ups out of work at its table (HF1): no earners, and the tier row's EI theirs. None by default. */
        default double outOfWorkAtTable(FamilyStructure shape) { return 0; }

        @Override default double applyAsDouble(FamilyStructure shape, PayTier tier) {
            double sum = 0;
            for (AdultStage g : AdultStage.values()) sum += households(shape, tier, g);
            return sum;
        }
    }

    /** A census read by stage: itself when it is one, and otherwise its counts all established. */
    static Census byStage(ToDoubleBiFunction<FamilyStructure, PayTier> census) {
        if (census == null || census instanceof Census) return (Census) census;
        return (shape, tier, stage) -> stage == AdultStage.ESTABLISHED ? census.applyAsDouble(shape, tier) : 0;
    }

    /** Who lives in each cell now, in cell order: the month's flows planned and not used up, for a reader before the month (the account fees). */
    private double[] takeCensus(ToDoubleBiFunction<FamilyStructure, PayTier> census) {
        return takeCensus(census, planFlows(census, false).after);
    }

    /**
     * Who lives in each cell now, in cell order. FamilyModel counts the
     * retired by shape alone (at tier index 0); each shape's count is split
     * across the tiers its people retired from by the households the month's
     * flows leave in each (HS1, MONEY FOLLOWS PEOPLE), so a tier's share of a
     * shape moves only by the flows - the retirees it took in, the survivors,
     * the aged-on, the dead and the leavers - and the census's own reshuffles
     * scale every tier of the shape alike.
     *
     * @param after every cell's households after the month's flows (Plan.after)
     */
    private double[] takeCensus(ToDoubleBiFunction<FamilyStructure, PayTier> census, double[] after) {
        double[] fresh = new double[cells.length];
        PayTier retiredSlot = PayTier.values()[0];
        Census staged = byStage(census);
        for (int i = 0; i < cells.length; i++) {
            Household c = cells[i];
            if (c.shape() == null) {
                fresh[i] = Math.max(0, outsideCensus.applyAsDouble(c));
                // Struck with the count, from the same month's rebuild.
                c.dependants = Math.max(0, outsideDependants.applyAsDouble(c));
            } else if (c instanceof WorkingHousehold w) {
                // Each stage's cell its own stage's households (HS2).
                fresh[i] = Math.max(0, staged.households(w.shape(), w.tier(), w.stage()));
            }
        }
        double[] mix = null;
        for (FamilyStructure s : FamilyStructure.values()) {
            if (!s.isRetired()) continue;
            double total = Math.max(0, census.applyAsDouble(s, retiredSlot));
            double held = 0;
            for (PayTier t : PayTier.values()) held += after[index[s.ordinal()][t.ordinal()]];
            for (PayTier t : PayTier.values()) {
                int i = index[s.ordinal()][t.ordinal()];
                if (held > 0) {
                    fresh[i] = total * after[i] / held;
                } else {
                    if (mix == null) mix = retiredMix(after, fresh);
                    fresh[i] = total * mix[t.ordinal()];
                }
            }
        }
        return fresh;
    }

    /**
     * The tiers a retired shape with nobody in it yet is split by: every
     * retired household's after the flows, by people; in a city with none
     * (a founding), the working census's grown-ups this month, so the first
     * retirees retired from the founding's own jobs; with neither, the unskilled.
     */
    private double[] retiredMix(double[] after, double[] fresh) {
        double[] w = new double[PayTier.values().length];
        double sum = 0;
        for (int i = 0; i < cells.length; i++) {
            if (cells[i] instanceof RetiredHousehold r) {
                double x = after[i] * r.grownUps();
                w[r.formerTier().ordinal()] += x;
                sum += x;
            }
        }
        if (!(sum > 0)) {
            for (int i = 0; i < cells.length; i++) {
                if (cells[i] instanceof WorkingHousehold c) {
                    double x = fresh[i] * c.grownUps();
                    w[c.tier().ordinal()] += x;
                    sum += x;
                }
            }
        }
        if (!(sum > 0)) {
            w[PayTier.UNSKILLED.ordinal()] = 1;
            return w;
        }
        for (int t = 0; t < w.length; t++) w[t] /= sum;
        return w;
    }

    /**
     * A row's take-home, per household of each of its cells.
     *
     * By grown-ups: the tier's wage bill divided among its earners, the
     * pension bill among its pensioners. A couple takes home twice a single
     * adult's pay at the same tier, which is most of why the two can afford
     * such different lives - and it is the same arithmetic
     * HouseholdAccounts.statementFor() shows the player, so the cell's books
     * and the screen's statement agree.
     */
    private double[] splitIncome(ToDoubleBiFunction<FamilyStructure, PayTier> census, double[] fresh, double[] rowTotal,
                                 double[] payShare, double[] ei) {
        double[] atTable = atTableOf(census);
        double[] rowWeight = new double[ROWS], rowTable = new double[ROWS];
        for (int i = 0; i < cells.length; i++) {
            rowWeight[cells[i].row()] += fresh[i] * cells[i].earningWeight() * (1 - atTable[i]);
            rowTable[cells[i].row()] += fresh[i] * cells[i].grownUps() * atTable[i];
        }
        double[] per = new double[cells.length];
        for (int i = 0; i < cells.length; i++) {
            Household c = cells[i];
            int r = c.row();
            // HF1: a tier row's EI is its tables' out of work's, the rest its earners'; with nobody at a table, all the earners'.
            double table = rowTable[r] > 0 ? tableBenefits[r] : 0;
            payShare[i] = rowWeight[r] > 0 ? c.earningWeight() * (1 - atTable[i]) / rowWeight[r] : 0;
            ei[i] = rowTable[r] > 0 ? table * c.grownUps() * atTable[i] / rowTable[r] : 0;
            // Keep the settlement's multiply before the divide, including its rounding.
            per[i] = (rowWeight[r] > 0 ? (rowTotal[r] - table) * c.earningWeight() * (1 - atTable[i]) / rowWeight[r] : 0) + ei[i];
        }
        return per;
    }

    /*
     * THE OUT OF WORK AT A FAMILY'S TABLE (HF1, FamilyModel's banner on the out of work): a family's adult who
     * lost a job is no earner at its tier, and the family's income is its earners' wages and that adult's
     * benefit. The tier rows' benefit is that EI and nothing else (HouseholdAccounts.setOutsideMoney's rows),
     * told here by Game each month and on the load path; the census says what share of each cell's grown-ups
     * are at its table. Zero, as before HF1, until told.
     */
    private final double[] tableBenefits = new double[ROWS];

    /** The rows' EI at the families' tables (HF1): a tier row's benefit, none on any other row. */
    public void setTableBenefits(double[] rowBenefits) {
        java.util.Arrays.fill(tableBenefits, 0);
        if (rowBenefits == null) return;
        for (PayTier t : PayTier.values()) {
            if (t.ordinal() < rowBenefits.length) tableBenefits[t.ordinal()] = Math.max(0, rowBenefits[t.ordinal()]);
        }
    }

    /** Each cell's share of its grown-ups out of work at its table, by the census (HF1); none but in a working cell. */
    private double[] atTableOf(ToDoubleBiFunction<FamilyStructure, PayTier> census) {
        double[] out = new double[cells.length];
        if (!(census instanceof Census c)) return out;
        for (int i = 0; i < cells.length; i++) {
            if (cells[i] instanceof WorkingHousehold && cells[i].shape() != null) {
                out[i] = Math.max(0, Math.min(1, c.outOfWorkAtTable(cells[i].shape())));
            }
        }
        return out;
    }

    /** A row's fees, per household of each of its cells, by the people in them. */
    private double[] splitByPeople(double[] fresh, double[] rowTotal) {
        double[] per = new double[cells.length];
        if (rowTotal == null) return per;
        double[] rowWeight = new double[ROWS];
        for (int i = 0; i < cells.length; i++) {
            rowWeight[cells[i].row()] += fresh[i] * cells[i].headcount();
        }
        for (int i = 0; i < cells.length; i++) {
            Household c = cells[i];
            per[i] = rowWeight[c.row()] > 0
                    ? rowTotal[c.row()] * c.headcount() / rowWeight[c.row()] : 0;
        }
        return per;
    }

    /* =====================================================================
       THE STOCK BELONGS TO THE PEOPLE, NOT TO THE CELLS

       FamilyModel re-allocates every household from the pyramid and the job
       mix each month, so a cell's count moves for reasons that have nothing
       to do with anybody arriving or leaving: a child turns thirteen and a
       COUPLE_CHILD becomes a COUPLE_TEEN; five single adults take a flatshare;
       a job mix that shifts a point moves a point of every shape up a tier; a
       worker turns sixty-five. The people in those households are the same
       people with the same money, and a ledger that let a cell's stock
       evaporate every time its count fell would be a ledger of nothing - which
       is exactly why the stocks used to be kept per tier.

       So when a cell loses households, what they had goes into a pool: their
       savings and their debt, at the cell's own average. The cells that gained
       households draw on it. Within the tier first - a family's child ageing
       is the commonest move by far and it never crosses a tier - and then
       across the city, for the retirements and the job changes. Only what no
       cell claims has actually left the city, and only a gain no pool covers
       is a genuine arrival:

           left the city   savings gone with them; debt written off to the bank,
                           which is a real loss to whoever lent it
           arrived         no debt, and the same opening buffer a founding
                           household gets - people who move somewhere new have,
                           by revealed preference, been able to afford to

       Which is what the old per-row rule did at the row's edge, now done at
       the city's edge, with everything inside it conserved.

       WEIGHTED BY GROWN-UPS, not by households. Five singles becoming one
       flatshare is five households lost and one gained; counted by household
       four of them would have "left the city" and the flatshare would inherit
       a fifth of their money. Counted by the adults in them it is five for
       five, and the flatshare carries five wallets. A couple splitting is two
       for two; a child arriving brings nothing and takes nothing; one of a
       senior couple dying leaves half the position to the survivor and takes
       the other half out - because that is who carries the money.
       ===================================================================== */

    /** The bonds' ids in the order stocks() last listed them, one stock each from its named slot. */
    private int[] bondStockIds = new int[0];

    /** One stock a household carries, for followThePeople() to move. */
    private interface Stock {
        double get(Household c);
        void set(Household c, double perHousehold);
        /** A stock an orphan never claims from the pool (HS1's review): a debt, a loan or a car - no credit, no licence. */
        default boolean notAChildsToClaim() { return false; }
        /** The share holding whose distribution this basis follows, or -1 for another stock. */
        default int securityCompany() { return -1; }
        default int securityPart() { return -1; }
        default boolean lossStock() { return false; }
        /** Borrower status ends with the borrower; an estate settles the debt separately. */
        default boolean borrowerStatus() { return false; }
        /** A charged-off household leaves with no card debt or active card status. */
        default double bankruptPosition(Household c) { return get(c); }
        default int custodyKind() { return 0; } // 1 USD, 2 cars, 3 city paper
        default int bondId() { return -1; }
    }

    /**
     * Every stock a household carries, in the order followThePeople() moves
     * them and foldEmptyCells() folds them. Adding a stock is adding it here.
     *
     * @param named where to write the two positions the census names - the
     *              student loan's at [0] and the city's paper's at [1] - or null
     */
    private java.util.List<Stock> stocks(int[] named) {
        java.util.List<Stock> stocks = new java.util.ArrayList<>();
        stocks.add(savingsStock());
        stocks.add(new Stock() {
            public double get(Household c) { return c.debt; }
            public void set(Household c, double v) { c.debt = v; }
            public double bankruptPosition(Household c) { return 0; }
            public boolean notAChildsToClaim() { return true; }
        });
        for (int k = 0; k < Equity.COMPANIES.length; k++) {
            final int company = k;
            stocks.add(new Stock() {
                public double get(Household c) { return c.shares[company]; }
                public void set(Household c, double v) { c.shares[company] = v; }
                public int securityCompany() { return company; }
                public int securityPart() { return 0; }
            });
        }
        stocks.add(new Stock() {
            public double get(Household c) { return c.abroad; }
            public void set(Household c, double v) { c.abroad = v; }
            public int custodyKind() { return 1; }
        });
        // The student loan follows the graduate into a family - and out of
        // the city with one who leaves, which the treasury writes off.
        //
        // ITS POSITION IN THE LIST IS NOW NAMED. It used to be "the last one",
        // read off stocks.size() - 1 inside followThePeople()'s loop, true for
        // exactly as long as it was last. The car that follows it would have
        // silently taken the graduates' census and moved the loans on the
        // plain one - nobody's loan wrong by much, everybody's loan wrong.
        if (named != null) named[0] = stocks.size();
        stocks.add(new Stock() {
            public double get(Household c) { return c.studentDebt; }
            public void set(Household c, double v) { c.studentDebt = v; }
            public boolean notAChildsToClaim() { return true; }
        });
        /*
         * AND THE CAR GOES WITH THE PEOPLE (2026-09-16), which is the whole
         * reason it is a household stock rather than a city-wide count. A
         * couple who move in together have two cars between them and then one
         * household; five flatmates who split have a car each. Nobody had to
         * write that down - the pool does not know what it is moving,
         * which is what the note at the top of this section promised the day
         * the shares were added.
         */
        stocks.add(new Stock() {
            public double get(Household c) { return c.cars; }
            public void set(Household c, double v) { c.cars = v; }
            public int custodyKind() { return 2; }
            public boolean notAChildsToClaim() { return true; }
        });
        // ...and the city's paper (0.7.1), named like the loans, not "the last one".
        if (named != null) named[1] = stocks.size();
        stocks.add(new Stock() {
            public double get(Household c) { return c.paper; }
            public void set(Household c, double v) { c.paper = v; }
            public int custodyKind() { return 3; }
        });
        /*
         * ...and the businesses' bonds (0.7.12), BOND BY BOND since round 2:
         * the cell holds each bond itself now (Household.bondFace), so each is
         * its own stock and follows its holders like a company's shares - a
         * household that moves cell takes its bonds with it, and what nobody
         * claims left the city, bond by bond (BondMarket.householdLeft()).
         * Named from here: the first bond's slot, in bondStockIds' order.
         */
        java.util.TreeSet<Integer> ids = new java.util.TreeSet<>();
        for (Household c : cells) ids.addAll(c.bondFace.keySet());
        if (named != null && named.length > 2) named[2] = stocks.size();
        int[] order = new int[ids.size()];
        int j = 0;
        for (int id : ids) {
            final int bond = id;
            order[j++] = id;
            // Set without the total, which followThePeople() recounts once
            // every bond has moved: a recount per bond per cell is the
            // square of the bonds a cell holds, every month.
            stocks.add(new Stock() {
                public double get(Household c) { return c.bondFace(bond); }
                public int bondId() { return bond; }
                public void set(Household c, double v) { c.putBondFace(bond, v); }
            });
        }
        for (int k = 0; k < Equity.COMPANIES.length; k++) {
            final int company = k;
            stocks.add(new Stock() {
                public double get(Household c) { return c.basis[company]; }
                public void set(Household c, double v) { c.basis[company] = v; }
                public int securityCompany() { return company; }
                public int securityPart() { return 1; }
            });
        }
        for (int k = 0; k < Equity.COMPANIES.length; k++) {
            final int company = k;
            stocks.add(new Stock() {
                public double get(Household c) { return c.taxShares[company]; }
                public void set(Household c, double v) { c.taxShares[company] = v; }
                public int securityCompany() { return company; }
                public int securityPart() { return 2; }
            });
            stocks.add(new Stock() {
                public double get(Household c) { return c.taxClaim[company]; }
                public void set(Household c, double v) { c.taxClaim[company] = v; }
                public int securityCompany() { return company; }
                public int securityPart() { return 3; }
            });
        }
        stocks.add(new Stock() {
            public boolean lossStock() { return true; }
            public double get(Household c) { return c.lossCarried; }
            public void set(Household c, double v) { c.lossCarried = v; }
        });
        stocks.add(new Stock() {
            public double get(Household c) { return c.revolving; }
            public void set(Household c, double v) { c.revolving = v; }
            public double bankruptPosition(Household c) { return 0; }
            public boolean borrowerStatus() { return true; }
            public boolean notAChildsToClaim() { return true; }
        });
        stocks.add(new Stock() {
            public double get(Household c) { return c.lateDebt; }
            public void set(Household c, double v) { c.lateDebt = v; }
            public double bankruptPosition(Household c) { return 0; }
            public boolean borrowerStatus() { return true; }
            public boolean notAChildsToClaim() { return true; }
        });
        stocks.add(new Stock() {
            public double get(Household c) { return c.lateShare; }
            public void set(Household c, double v) { c.lateShare = v; }
            public double bankruptPosition(Household c) { return 0; }
            public boolean borrowerStatus() { return true; }
            public boolean notAChildsToClaim() { return true; }
        });
        stocks.add(new Stock() {
            public double get(Household c) { return c.shutOut; }
            public void set(Household c, double v) { c.shutOut = v; }
            public double bankruptPosition(Household c) { return 1; }
            public boolean borrowerStatus() { return true; }
            public boolean notAChildsToClaim() { return true; }
        });
        if (named != null) memories(stocks);
        bondStockIds = order;
        return stocks;
    }

    /** The savings, stock 0 of stocks() (named so an estate's cash can move it alone). */
    private static Stock savingsStock() {
        return new Stock() {
            public double get(Household c) { return c.savings; }
            public void set(Household c, double v) { c.savings = v; }
            public double bankruptPosition(Household c) {
                return c.bankruptcyLeaving > 0 ? Math.min(c.savings / c.bankruptcyLeaving,
                        c.bankruptcyCash / c.bankruptcyLeaving) : 0;
            }
        };
    }

    /**
     * What a household remembers and takes with it when it changes cell (PH1),
     * carried as its stocks are and never a holding: the year's investment
     * income its food assistance is judged on, and the most it may owe on the
     * bank's capital rule. Its last sale is its people's, not a figure each
     * household holds, and is carried beside the stocks (carryMeal()).
     * WHY: each was the cell's, so an arrival was means-tested and rationed at
     * the figures of whoever stood in the cell before it, as it was counted
     * hungry (docs/queue/PH1.md).
     *
     * Laid in stocks(), BEFORE the place a later block takes at its end: a
     * list whose last stocks are found from its end (HO1's HomeSlots) finds
     * none of these there. A newcomer brings neither. The ceiling ends with
     * the household, as a borrower's status does; the year's income goes with
     * the holdings it came from, to the heirs.
     */
    private void memories(java.util.List<Stock> stocks) {
        stocks.add(new Memory(c -> c.meansIncome, (c, v) -> c.meansIncome = v, false));
        // The ceiling moves as the debt it is struck on does. Free is every cell's alike (setCapitalRule()), and no position.
        for (Household c : cells) if (Double.isInfinite(c.capitalCeiling)) return;
        stocks.add(new Memory(c -> c.capitalCeiling, (c, v) -> c.capitalCeiling = v, true));
    }

    /** One of memories(): whether it is an allowance of debt, which ends with the household, a child never claims and a charged-off household leaves without. */
    private record Memory(ToDoubleFunction<Household> read, java.util.function.ObjDoubleConsumer<Household> write,
                          boolean credit) implements Stock {
        public double get(Household c) { return read.applyAsDouble(c); }
        public void set(Household c, double v) { write.accept(c, v); }
        public double bankruptPosition(Household c) { return credit ? 0 : get(c); }
        public boolean borrowerStatus() { return credit; }
        public boolean notAChildsToClaim() { return credit; }
    }

    /* ----- the last sale, carried with its people (PH1) ----- */

    /** The figures of a meal, per household of the cell: the people a last sale measured, those who went short at it, and those who would have at full shelves. */
    private static double[] meal(Household c) { return new double[] { c.fedPeople, c.wentShort, c.shortAtFullShelves }; }

    private static void meal(Household c, double[] v) { c.fedPeople = v[0]; c.wentShort = v[1]; c.shortAtFullShelves = v[2]; }

    /**
     * Adds the meals of households leaving a cell to `into`, in people: those
     * still there of a household that grew smaller, each at its outcome.
     * WHY HERE, BEFORE THE MEALS ARE ANYBODY ELSE'S (REV-MKR2, 2026-11-30): a
     * survivor brought its whole household's meal and was cut to itself only
     * after it was one average with the cell it came to, so twenty hungry
     * widows among twenty fed singles counted as 26.67 hungry: the fed lost a
     * meal for the widows' dead.
     *
     * @param room the people the households they became have
     */
    private static void carryMeal(double[] into, Household from, double households, double room) {
        double[] v = meal(from);
        shareOf(v, v[0] * households, room);
        for (int k = 0; k < v.length; k++) into[k] += v[k] * households;
    }

    /** A meal of `people`, cut to the ones there is room for. */
    private static void shareOf(double[] meal, double people, double room) {
        if (people > room) for (int k = 0; k < meal.length; k++) meal[k] *= room / people;
    }

    /** Puts the meals brought, in people, with a cell's own: `before` households of it, `now` with the ones who came. */
    private static void addMeal(Household c, double before, double now, double[] brought) {
        double[] v = meal(c);
        for (int k = 0; k < v.length; k++) v[k] = (v[k] * before + brought[k]) / now;
        meal(c, v);
    }

    /** The meals the pool moves (the reshuffles no flow explains), by the savings' own route: released at the average, claimed by grown-ups, nothing with a newcomer. */
    private void poolMeals(double[] fresh, double[] before, SecurityRoute route) {
        double[][] row = new double[Household.STOCK_GROUPS][3];
        double[] city = new double[3];
        for (int i = 0; i < cells.length; i++) if (route.delta[i] < 0) {
            double[] v = meal(cells[i]);
            int r = cells[i].stockGroup();
            for (int k = 0; k < v.length; k++) {
                row[r][k] += v[k] * -route.delta[i] * route.rowKeep[r];
                city[k] += v[k] * -route.delta[i] * (1 - route.rowKeep[r]) * route.cityKeep;
            }
        }
        for (int i = 0; i < cells.length; i++) if (route.delta[i] > 0 && fresh[i] > 0) {
            double[] got = new double[3];
            for (int k = 0; k < got.length; k++) got[k] = row[cells[i].stockGroup()][k] * route.rowReceipt[i] + city[k] * route.cityReceipt[i];
            shareOf(got, got[0], route.claimed[i] * cells[i].headcount());
            addMeal(cells[i], before[i], fresh[i], got);
        }
    }

    /** One existing row/city routing calculation shared by every component of each security. */
    private final class SecurityRoute {
        final double[] delta = new double[cells.length], rowKeep = new double[Household.STOCK_GROUPS],
                rowReceipt = new double[cells.length], cityReceipt = new double[cells.length], gone = new double[cells.length],
                claimed = new double[cells.length];   // the households that came out of the pools: the cell's growth less the newcomers
        final double cityKeep;
        SecurityRoute(double[] fresh, double[] before, Stock stock) {
            double[] loss = new double[Household.STOCK_GROUPS], gain = new double[Household.STOCK_GROUPS], moved = new double[Household.STOCK_GROUPS];
            for (int i = 0; i < cells.length; i++) {
                delta[i] = fresh[i] - before[i]; double weight = Math.abs(delta[i]) * poolWeight(cells[i], stock);
                if (delta[i] < 0) loss[cells[i].stockGroup()] += weight; else gain[cells[i].stockGroup()] += weight;
            }
            double cityLoss = 0, cityGain = 0;
            for (int r = 0; r < loss.length; r++) {
                moved[r] = Math.min(loss[r], gain[r]); rowKeep[r] = loss[r] > 0 ? Math.min(1, moved[r]/loss[r]) : 0;
                cityLoss += Math.max(0, loss[r] - moved[r]); cityGain += Math.max(0, gain[r] - moved[r]);
            }
            double cityMoved = Math.min(cityLoss, cityGain);
            cityKeep = cityLoss > 0 ? Math.min(1, cityMoved/cityLoss) : 0;
            double cityShare = cityGain > 0 ? Math.min(1, cityMoved/cityGain) : 0;
            for (int i = 0; i < cells.length; i++) {
                int r = cells[i].stockGroup();
                if (delta[i] < 0) gone[i] = -delta[i] * (1-rowKeep[r]) * (1-cityKeep);
                if (!(delta[i] > 0)) continue;
                double weight = delta[i] * poolWeight(cells[i], stock);
                double fromRow = gain[r] > 0 ? Math.min(weight, weight*moved[r]/gain[r]) : 0;
                double rest = Math.max(0, weight-fromRow), fromCity = Math.min(rest, rest*cityShare);
                rowReceipt[i] = moved[r] > 0 ? fromRow/moved[r] : 0;
                cityReceipt[i] = cityMoved > 0 ? fromCity/cityMoved : 0;
                claimed[i] = weight > 0 ? delta[i] * (fromRow+fromCity) / weight : 0;
            }
        }
        void move(double[] fresh, double[] before) {
            for (int company = 0; company < Equity.COMPANIES.length; company++) {
                double[][] row = new double[4][Household.STOCK_GROUPS]; double[] city = new double[4];
                for (int i = 0; i < cells.length; i++) if (delta[i] < 0) {
                    int r = cells[i].stockGroup(); double count = -delta[i];
                    double[] values = security(cells[i], company);
                    for (int part = 0; part < 4; part++) {
                        row[part][r] += values[part]*count*rowKeep[r];
                        city[part] += values[part]*count*(1-rowKeep[r])*cityKeep;
                    }
                }
                for (int i = 0; i < cells.length; i++) if (delta[i] > 0 && fresh[i] > 0) {
                    double[] values = security(cells[i], company); int r = cells[i].stockGroup();
                    for (int part = 0; part < 4; part++) values[part] = Math.max(0,
                            (values[part]*before[i] + row[part][r]*rowReceipt[i] + city[part]*cityReceipt[i])/fresh[i]);
                    security(cells[i], company, values);
                }
            }
        }
    }
    private static double[] security(Household h, int c) { return new double[] {h.shares[c], h.basis[c], h.taxShares[c], h.taxClaim[c]}; }
    private static void security(Household h, int c, double[] v) {
        h.shares[c]=v[0]; h.basis[c]=v[1]; h.taxShares[c]=v[2]; h.taxClaim[c]=v[3];
    }
    private boolean spreadSecurity(int company, double[] amount, int group) {
        double held = 0, live = 0;
        for (Household d : cells) if (!d.isEmpty() && (group < 0 || d.stockGroup() == group)) {
            held += d.shares[company]*d.households; live += d.households;
        }
        if (!(live > 0)) return false;
        double[] weights = new double[cells.length];
        for (int i=0;i<cells.length;i++) {
            Household d=cells[i]; if (d.isEmpty() || (group >= 0 && d.stockGroup()!=group)) continue;
            weights[i]=held>0 ? d.shares[company]/held : 1/live;
        }
        for (int i=0;i<cells.length;i++) if (weights[i]>0) {
            double[] values=security(cells[i],company);
            for(int part=0;part<4;part++) values[part]+=amount[part]*weights[i];
            security(cells[i],company,values);
        }
        return true;
    }

    /**
     * Moves every stock with the people, then sets every cell's count.
     *
     * Savings, debt, and the shares in each company - the same pool, the same
     * weights, one at a time. Adding a stock is adding it to stocks();
     * the arithmetic does not know what it is moving.
     *
     * @param fresh  households in each cell now
     * @param buffer what a newly arrived household of each cell brings, in savings
     * @param plan   the month's flows (planFlows()), carried before the pool
     */
    private void followThePeople(double[] fresh, double[] buffer, Plan plan) {
        followThePeople(fresh,buffer,plan,false);
    }

    private void followThePeople(double[] fresh, double[] buffer, Plan plan, boolean quote) {
        int[] named = new int[3];
        java.util.List<Stock> stocks = stocks(named);
        final int loanSlot = named[0];
        final int paperSlot = named[1];
        final int bondSlot = named[2];

        int n = cells.length;
        // The month's flows carry their money first (HS1, MONEY FOLLOWS
        // PEOPLE); the pool moves what they left, from the households after them.
        double[] flowLeft = new double[stocks.size()];
        HomeCarry homes = new HomeCarry(n);
        double[] before = carryTheFlows(plan, stocks, flowLeft, loanSlot,quote,homes);
        double[] beforeLoans = carryGraduatesLoans(before);

        /*
         * A FAMILY LEAVING THE OWNER LINE TAKES NO SHARES (BO1): its company
         * is broke and its shares worthless, and the other stakes stay with
         * the families whose companies live. So while the owner cell shrinks
         * and stays a cell, the share stocks move as if it had not (its
         * households "before" are what they are now: no delta, nothing
         * released into the pool), and afterwards its per-household stake is
         * raised by before / now, so the line's total of each company is what
         * it was. Everything else the leaver takes at the cell's average, as
         * anyone does. A cell that empties is today's rule for all of it.
         */
        double[] beforeShares = before;
        boolean ownersLeave = fresh[ownerIndex] < before[ownerIndex] && fresh[ownerIndex] >= EMPTY_CELL;
        if (ownersLeave) {
            beforeShares = before.clone();
            beforeShares[ownerIndex] = fresh[ownerIndex];
        }

        SecurityRoute securityRoute = new SecurityRoute(fresh, beforeShares, stocks.get(2));
        SecurityRoute cashRoute = new SecurityRoute(fresh, before, stocks.get(0));
        double[][] securitiesOut = new double[4][Equity.COMPANIES.length];
        double poolTax = 0;
        for (int i = 0; i < n; i++) if (securityRoute.gone[i] > 0) {
            // Only cash actually leaving from this same source can pay; owner retention can make the two anonymous pools differ.
            Deemed d = new Deemed(cells[i], securityRoute.gone[i], cells[i].savings * Math.min(securityRoute.gone[i], cashRoute.gone[i]));
            poolTax += d.cashTax; d.leave();
            for (int part = 0; part < 4; part++) for (int c = 0; c < Equity.COMPANIES.length; c++)
                securitiesOut[part][c] += d.security[part][c];
        }
        double[] left = new double[stocks.size()];
        for (int k = 0; k < stocks.size(); k++) {
            Stock st = stocks.get(k);
            if (st.securityCompany() >= 0) left[k] = flowLeft[k] + securitiesOut[st.securityPart()][st.securityCompany()];
            else left[k] = flowLeft[k] + moveStock(st, fresh, k == loanSlot ? beforeLoans : before, k == 0 ? buffer : null);
        }
        left[0] -= poolTax;
        poolMeals(fresh, before, cashRoute);
        // The homes (HO1) move by the same weights, their loans with them, and those that left the city - leavers', bankrupt leavers' and what no cell
        // claimed - are final now: the home market takes them as outbound.
        moveHomes(plan, homes, fresh, before, quote);
        securityRoute.move(fresh, beforeShares);
        if (ownersLeave) {
            double keep = before[ownerIndex] / fresh[ownerIndex];
            for (int k = 0; k < Equity.COMPANIES.length; k++) {
                cells[ownerIndex].shares[k] *= keep;
                cells[ownerIndex].basis[k] *= keep;
                cells[ownerIndex].taxShares[k] *= keep; cells[ownerIndex].taxClaim[k] *= keep;
            }
        }
        // Each cell's bonds total, from the bonds that moved (round 2).
        if (bondStockIds.length > 0) for (Household c : cells) c.recountBonds();
        // What nobody claimed has left the city: the savings with them, the
        // debt on the bank, the shares to wherever they went - held abroad
        // from now on, as far as the register is concerned.
        lastTakenAway += left[0];
        lastWrittenOff += left[1];
        for (int k = 0; k < Equity.COMPANIES.length; k++) lastSharesTakenAway[k] = left[2 + k];
        // ...and the dollars they held abroad go with them: already abroad,
        // so nothing crosses the border - a stock that changes hands.
        lastAbroadTakenAway = left[2 + Equity.COMPANIES.length];
        lastStudentDebtTakenAway = left[3 + Equity.COMPANIES.length];
        // ...and the cars drove out of the city with their owners. Not written
        // off and not sold: a car that left is simply not here any more, which
        // is why nothing but the road reads this.
        lastCarsTakenAway = left[4 + Equity.COMPANIES.length];
        /*
         * ...AND THE CITY'S PAPER IS SOLD ON THE WAY OUT (0.7.1). The shares a
         * leaver held are held abroad from then on, as far as the register is
         * concerned; the city's paper is not - it is on the city's own books,
         * split by holder, and a fourth holder "somewhere else" would be paid
         * coupons nobody could see. So a household that leaves sells what it
         * held to the bank's desk at the month's value first, and the cash
         * leaves with its savings. Without a desk (a bare fixture) it simply
         * goes, which a bare fixture's paper - none - never notices.
         */
        double paperGone = left[paperSlot];
        if (paperGone > 0 && paperDesk != null) {
            double cash = paperGone * paperRatio;
            // The pool has moved the stocks but not yet the cell counts. Read the
            // surviving book at the fresh counts, plus the face leaving it.
            double heldBefore = paperGone;
            for (int i = 0; i < n; i++) heldBefore += cells[i].paper * fresh[i];
            paperDesk.buy(paperGone, cash, heldBefore);
            lastTakenAway += cash;
        }
        /*
         * ...AND THEIR BONDS ARE HELD FROM ABROAD (0.7.12), as a leaver's
         * shares are: the world is one of a bond's holders, so nothing has to
         * be sold on the way out - nobody is obliged to buy - and the face
         * simply moves from the households' to the world's, bond by bond
         * since round 2.
         */
        lastBondsTakenAway = 0;
        for (int b = 0; b < bondStockIds.length; b++) {
            double gone = left[bondSlot + b];
            if (!(gone > 0)) continue;
            lastBondsTakenAway += gone;
            if (bondMarket != null) bondMarket.householdLeft(bondStockIds[b], gone);
        }

        for (int i = 0; i < n; i++) {
            // A cell that lost households keeps its average: the ones who
            // stayed have what they had.
            cells[i].households = fresh[i];
            if (fresh[i] <= 0) cells[i].clearAll();
        }
        // Clear only cells with no remaining owner; positive fractions retain their positions.
        foldEmptyCells(stocks, quote);
        // HL2 (item 7): ...and each bond's households' face is the cells' own once they have moved: what the record holds that no
        // cell does is held from abroad, as a leaver's is (BondMarket.followCells()). Never from a quote's detached ledger.
        if (!quote && bondMarket != null) bondMarket.followCells();
    }

    /* =====================================================================
       POSITIVE WEIGHTED HOUSEHOLDS OWN THEIR POSITIONS (RES3)

       Income and actual bills use count-weighted recipients, including quarters
       and halves. Folding a positive owner's savings, cards or student loans
       before settlement transferred its position to a neighbour while leaving
       its income and lease in place. Preserve those owners on both the month
       and load/replan paths; the census pool above already moves the exact
       released and claimed positions when their counts actually change.

       EMPTY_CELL still bounds the separate eligibility paths. In particular,
       creditByWeight must not divide a whole cell-weight payment by a dust
       count (DenominationCheck, 0.7.2). That optional credit guard does not
       erase a positive recipient's existing assets, liabilities or supplied bills.
       ===================================================================== */

    /** Minimum cohort for the existing optional eligibility paths; actual positive financial recipients still settle. */
    public static final double EMPTY_CELL = .5;

    /** Ownerless cells whose remaining positions were cleared. */
    private int lastCellsFolded;

    /**
     * Clears ownerless positions while preserving every positive weighted owner.
     * Kept on both the month and load paths and directly exercised by the harnesses.
     *
     * @return how many cells held something to fold
     */
    int foldEmptyCells() { return foldEmptyCells(stocks(null), false); }

    private int foldEmptyCells(java.util.List<Stock> stocks, boolean quote) {
        lastCellsFolded = 0;
        boolean anyLive = false;
        for (Household d : cells) if (!d.isEmpty()) { anyLive = true; break; }
        if (!anyLive) return 0;             // nobody left to hold it: it stays where it is
        for (Household c : cells) {
            if (c.households > 0) continue;
            boolean held = false;
            // A home is never spread over the other cells' owners (HO1): a cell of nobody owns none (they went with its people: moveHomes()).
            c.homes.clear();
            for (int company = 0; company < Equity.COMPANIES.length; company++) {
                double[] amount = security(c, company); boolean any = false;
                for (int part = 0; part < 4; part++) { amount[part] *= c.households; any |= amount[part] != 0; }
                security(c, company, new double[4]);
                if (!any) continue;
                held = true;
                if (!spreadSecurity(company, amount, c.stockGroup())) spreadSecurity(company, amount, -1);
            }
            for (Stock s : stocks) {
                if (s.securityCompany() >= 0) continue;
                double amount = s.get(c) * c.households;
                s.set(c, 0);
                if (amount == 0) continue;
                held = true;
                if (!spread(s, amount, c.stockGroup())) spread(s, amount, -1);
            }
            if (held) lastCellsFolded++;
        }
        // Each cell's bonds total, from the bonds the fold moved (round 2:
        // the bond stocks are set without it - see stocks()).
        if (lastCellsFolded > 0) for (Household c : cells) c.recountBonds();
        return lastCellsFolded;
    }

    /**
     * One stock's amount onto the cells that are not empty, in one stock
     * group (or the whole city, for -1): pro rata to what each holds of it,
     * or by households when none holds any.
     *
     * @return false when the group has no cell that is not empty, and nothing moved
     */
    private boolean spread(Stock s, double amount, int group) {
        /*
         * Each cell's holding read ONCE (HS2, 2026-11-19): a bond's is a map
         * lookup, read up to four times a cell, and the fold spreads every
         * bond of every cell that empties over every cell of its group. HS2's
         * young cells, smaller, empty more often: the books took 30 ms of a
         * 66 ms month at m600. The same figures, to the bit.
         */
        double[] had = spreadHad.length == cells.length ? spreadHad : (spreadHad = new double[cells.length]);
        double base = 0, live = 0;
        for (int i = 0; i < cells.length; i++) {
            Household d = cells[i];
            if (d.isEmpty() || (group >= 0 && d.stockGroup() != group)) continue;
            double v = s.get(d);
            had[i] = v;
            live += d.households;
            if (v > 0) base += v * d.households;
        }
        if (!(live > 0)) return false;
        if (base > 0) {
            double scale = 1 + amount / base;
            for (int i = 0; i < cells.length; i++) {
                Household d = cells[i];
                if (d.isEmpty() || (group >= 0 && d.stockGroup() != group)) continue;
                if (had[i] > 0) s.set(d, had[i] * scale);
            }
        } else {
            double each = amount / live;
            for (int i = 0; i < cells.length; i++) {
                Household d = cells[i];
                if (d.isEmpty() || (group >= 0 && d.stockGroup() != group)) continue;
                s.set(d, had[i] + each);
            }
        }
        return true;
    }

    /** spread()'s reads of the cells' holdings, one array kept rather than one a call. */
    private double[] spreadHad = new double[0];

    /** True when the cell holds any stock at all, including a positive fractional owner. For the harnesses. */
    boolean holdsAnything(Household c) {
        for (Stock s : stocks(null)) if (s.get(c) != 0) return true;
        return !c.homes.isEmpty();
    }

    /** Ownerless cells whose remaining weighted positions were folded this month. */
    public int getCellsFolded() { return lastCellsFolded; }

    /* =====================================================================
       MONEY FOLLOWS PEOPLE (HS1, 2026-11-18)

       Jerus: "the elderly are routinely broke." The pool above sees only each
       cell's net change, so the month's own moves never carried their money:
       a retiring couple's savings stayed in their pay row for whoever joined
       it, and the retired row was handed the dead's and the strangers' money
       the census happened to release. At month 2,400 of the playtest city a
       household coming into the retired row got 29% of a working household's
       average, 94% of it from strangers leaving other rows; when one of a
       senior couple died the survivor kept half; a leaver's money stayed in
       the city whenever any cell grew (savings left in 2 months of 12 while
       1,250 people left a month). At month 4,000 a senior living alone held
       9% of a working household's net worth (the households study, 1-2).

       So the month's own flows move first, before the pool, each carrying
       the average of every stock in stocks() from the cell it leaves - the
       pattern carryGraduatesLoans() set for the graduates' loans - and the
       pool nets only what they did not explain, the reshuffles nobody can
       trace (a child ageing, five singles taking a flatshare, the job mix):

         retiring        an adult's share of the household, from the working
                         cells and the out of work, into the senior cells of
                         the tier they left (the out of work: the unskilled,
                         their stock group)
         ageing on       a senior's, into the elder cells of the same tier
         moving up       a young household's, whole, into the established
                         cell of its shape and tier when its grown-ups turn
                         35 (HS2); the established are the ones who retire
         a partner dies  the whole household into the alone cell of its own
                         row and tier: THE SURVIVOR KEEPS EVERYTHING (Canada's
                         spousal rollover)
         dying alone     an ESTATE: the debt settled from the savings - a
                         repayment the bank books, in totalRepaid() - the rest
                         of the debt and the student loan written off as a
                         leaver's are, and everything else passed in kind to
                         the working households of the dead's former tier, by
                         grown-ups (Jerus, 2026-11-02: "estates to the same
                         former tier"); with none in the tier, the city's
                         working households. Since HS2 the heirs' adult
                         stage first within the tier: a retiree's and a
                         young adult's to the established, an established
                         adult's to the young (heirsOf())
         leaving         the share out of the city, booked exactly as the
                         pool's unclaimed rest always was: the savings through
                         the balance of payments ("- households LeftWith",
                         HL1's migrants' line), the debt written off, the
                         shares and the bonds held from abroad, the city's
                         paper sold to the desk on the way out

       WHO, AND HOW MANY. The demographics hand on SHARES of each band
       (setFlows(); PopulationCohorts.deathShare() and the rest: who died,
       aged on and left, over what the band opened the month with), and each
       cell loses its people at its band's share - the compartment model's
       own rule, every member of a band alike. The evicted who give up leave
       the out-of-work cell whose EI has run out, where Unemployment took them
       from. A destination of two shapes (the senior cells, the elder cells)
       takes the flow by the census's own growth there, and by grown-ups
       where nothing grew. Struck at the demographics, read at the next
       census, and SAVED between them (flowsToSave()): a save is always taken
       holding a month's flows, as it is the graduates.

       ORDER-FREE AND EXACT. Every outflow is taken at the cell's average at
       the start of the month, so a source keeps its average on fewer
       households; then every inflow is added; then the estates. Each flow
       subtracts what it adds, the shares clamp so no cell loses more
       households than it has, and every position stays at or above nought
       (moveStock's 2026-09-16 rule). A stock added to stocks() later is
       carried for free.

       NOT TRACED, and left to the pool as before: the students (their loans
       go at graduation, carryGraduatesLoans()), the prisoners (Crime's count,
       not the pyramid's), the orphans (no grown-up carries their money) and
       the owner families (BO1's line moves by its own rules). Deaths alone
       leave no estate when no working household is left to inherit one: the
       pool's rule, as before.
       ===================================================================== */

    /** Slots of the month's flows, as setFlows() strikes them and flowsToSave() writes them: the shares of a band, and the evicted who left, a share of the out of work off benefits: every slot a share, so a scaled city's save needs none of them scaled (ScaleCheck). Since HS2 the established's own retiring share and the young's moving up, after them: FLOW_RETIRE stays every adult's, the share the out of work retire at. */
    static final int FLOW_RETIRE = 0, FLOW_AGE_ON = 1, FLOW_DIE_ADULT = 2, FLOW_DIE_SENIOR = 3,
            FLOW_DIE_ELDER = 4, FLOW_LEAVE = 5, FLOW_EVICTED = 6,
            FLOW_RETIRE_ESTABLISHED = 7, FLOW_AGE_UP = 8, FLOW_SLOTS = 9;

    /** The month's flows, as the demographics struck them, waiting for the next census. Saved. */
    private final double[] flows = new double[FLOW_SLOTS];

    /** The kinds of flow, for the month's record (getFlowHouseholds(), getFlowSavings()); MOVING_UP is the young turning 35 (HS2). */
    public static final int RETIRING = 0, AGEING_ON = 1, PARTNER_DIES = 2, DYING_ALONE = 3, LEAVING = 4,
            MOVING_UP = 5, FLOW_KINDS = 6;

    private final double[] lastFlowHouseholds = new double[FLOW_KINDS];
    private final double[] lastFlowSavings = new double[FLOW_KINDS];
    /** What the estates repaid the bank out of the dead's savings this month: part of totalRepaid(). */
    private double lastEstateRepaid;
    /** ...the debt their savings did not cover, written off with the leavers' (in getWrittenOff()). */
    private double lastEstateWrittenOff;
    /** ...the savings passed in kind to the heirs. */
    private double lastEstatePassed;
    /** Savings the pool moved between cells this month, from its row and city pools: what the flows did not explain. */
    private double lastPoolSavings;

    /**
     * Hands the month's flows to the next census (HS1), from the pyramid's own
     * month: the shares of the adults who retired and of the seniors who aged
     * on, of each band who died, the share of every band the month's net
     * migration took away, and the adults who left on their own account (the
     * evicted who gave up). Struck once a month by Game after the households
     * are rebuilt; used once, by the next advanceMonth().
     */
    public void setFlows(PopulationCohorts cohorts) {
        if (cohorts == null) return;
        setFlows(cohorts.promotedShare(AgeBand.ADULT), cohorts.promotedShare(AgeBand.SENIOR),
                cohorts.deathShare(AgeBand.ADULT), cohorts.deathShare(AgeBand.SENIOR),
                cohorts.deathShare(AgeBand.ELDER), cohorts.getLeftShare(), cohorts.getLeft(AgeBand.ADULT),
                // The stages' own (HS2): the established retire, the young move up.
                cohorts.promotedShare(AdultStage.ESTABLISHED), cohorts.promotedShare(AdultStage.YOUNG));
    }

    /** The same, by hand: for a harness that causes one flow at a time. The established retire at the adults' share and nobody moves up: the city before the stages. */
    void setFlows(double retire, double ageOn, double dieAdult, double dieSenior, double dieElder,
                  double leave, double evictedLeft) {
        setFlows(retire, ageOn, dieAdult, dieSenior, dieElder, leave, evictedLeft, retire, 0);
    }

    /**
     * ...and with the stages' own (HS2): the share of the established who
     * retire, and of the young who turn 35 and move up to the established
     * cell of their shape and tier.
     */
    void setFlows(double retire, double ageOn, double dieAdult, double dieSenior, double dieElder,
                  double leave, double evictedLeft, double retireEstablished, double ageUp) {
        flows[FLOW_RETIRE_ESTABLISHED] = clampShare(retireEstablished);
        flows[FLOW_AGE_UP] = clampShare(ageUp);
        flows[FLOW_RETIRE] = clampShare(retire);
        flows[FLOW_AGE_ON] = clampShare(ageOn);
        flows[FLOW_DIE_ADULT] = clampShare(dieAdult);
        flows[FLOW_DIE_SENIOR] = clampShare(dieSenior);
        flows[FLOW_DIE_ELDER] = clampShare(dieElder);
        flows[FLOW_LEAVE] = clampShare(leave);
        // The evicted who left are people off the out-of-work cell off benefits, held as a share of it.
        Household offEi = cells[unemployedIndex[UnemployedHousehold.Status.OFF_EI.ordinal()]];
        double offEiPeople = offEi.households * offEi.grownUps();
        flows[FLOW_EVICTED] = evictedLeft > 0 && offEiPeople > 0 ? Math.min(1, evictedLeft / offEiPeople) : 0;
    }

    private static double clampShare(double s) { return s > 0 ? Math.min(1, s) : 0; }

    /** The month's flows waiting for the next census, in FLOW_ slot order: for the save. */
    public double[] flowsToSave() { return flows.clone(); }

    /** ...and back; null or short (a save from before HS1, or HS2's nine slots) leaves none waiting: the first census back moves money by the pool alone. */
    public void restoreFlows(double[] saved) {
        java.util.Arrays.fill(flows, 0);
        if (saved == null || saved.length < FLOW_SLOTS) return;
        for (int k = 0; k < FLOW_SLOTS; k++) flows[k] = saved[k] > 0 ? saved[k] : 0;   // a NaN or a negative: none
    }

    /** Households, by the flow's kind (RETIRING and the rest), that the last census's flows carried out of the cells they left. */
    public double getFlowHouseholds(int kind) { return lastFlowHouseholds[kind]; }
    /** ...and the savings they carried with them. */
    public double getFlowSavings(int kind)    { return lastFlowSavings[kind]; }
    /** The last census's estates: what they repaid the bank, what was written off, and the savings the heirs were handed. */
    public double getEstateRepaid()     { return lastEstateRepaid; }
    public double getEstateWrittenOff() { return lastEstateWrittenOff; }
    public double getEstatePassed()     { return lastEstatePassed; }
    /** Savings the census's pool moved between cells at the last census: what no flow explained. */
    public double getPoolSavings()      { return lastPoolSavings; }

    /* ----- the retired's money against the working's (HS1) -----
       The study's measure (spec-households.md 2.6, "savings less debt"):
       a retired household's net worth over a working one's, the working
       being the six tiers' rows. No-argument, so the ensemble's
       -Densemble.extra reads them by name; zero while the working hold
       nothing. */

    /** Every retired household's net worth, per household, over a working household's. */
    public double getRetiredToWorkingNetWorth() { return netWorthOver(c -> c.row() == Household.RETIRED_ROW); }
    /** The seniors living alone, the same way: the cell the study found poorest. */
    public double getSeniorsAloneToWorkingNetWorth() {
        return netWorthOver(c -> c.shape() == FamilyStructure.SENIOR_ALONE);
    }
    /** The elder couples, the same way. */
    public double getElderCouplesToWorkingNetWorth() {
        return netWorthOver(c -> c.shape() == FamilyStructure.ELDER_COUPLE);
    }

    private double netWorthOver(java.util.function.Predicate<Household> which) {
        double working = 0, workingHomes = 0, these = 0, theseHomes = 0;
        for (Household c : cells) {
            if (c.row() < Household.RETIRED_ROW) {
                working += c.netWorth() * c.households;
                workingHomes += c.households;
            }
            if (which.test(c)) {
                these += c.netWorth() * c.households;
                theseHomes += c.households;
            }
        }
        if (workingHomes <= 0 || theseHomes <= 0 || working <= 0) return 0;
        return (these / theseHomes) / (working / workingHomes);
    }

    /** One flow out of a cell: households out of `from`, into `to` (a cell), or out of the city, or an estate to `tier` - to the heirs' adult stage there first, `heirs` (HS2; -1 for either). */
    private static final class Move {
        final int kind, from, to, tier, heirs;
        double out, in;
        boolean bankrupt;
        Move(int kind, int from, int to, int tier, double out, double in) {
            this(kind, from, to, tier, -1, out, in);
        }
        Move(int kind, int from, int to, int tier, int heirs, double out, double in) {
            this.kind = kind; this.from = from; this.to = to; this.tier = tier; this.heirs = heirs;
            this.out = out; this.in = in;
        }
    }

    /** A Move's destination when it leaves the city, or is an estate. */
    private static final int OUT_OF_THE_CITY = -1, AN_ESTATE = -2;

    /** The month's flows, planned off the households coming in: the moves, and every cell's households after them. */
    private static final class Plan {
        final java.util.List<Move> moves = new java.util.ArrayList<>();
        final double[] after;
        Plan(double[] after) { this.after = after; }
    }

    /**
     * The month's flows as moves between cells, struck off each cell's
     * households coming into the month and the flows setFlows() handed on -
     * used up only for the month itself (useUp), so the account fees struck
     * before it read the same split. Nothing moves yet: the census needs the retired's
     * households after the flows to split each shape across its tiers
     * (takeCensus()), before followThePeople() carries the money.
     */
    private Plan planFlows(ToDoubleBiFunction<FamilyStructure, PayTier> census, boolean useUp) {
        int n = cells.length;
        double[] b0 = new double[n];
        for (int i = 0; i < n; i++) b0[i] = cells[i].households;
        Plan plan = new Plan(b0.clone());
        for (int i = 0; i < n; i++) {
            double gone = Math.min(b0[i], Math.max(0, cells[i].bankruptcyLeaving) * b0[i]);
            if (gone > 0) {
                Move m = new Move(LEAVING, i, OUT_OF_THE_CITY, -1, gone, 0);
                m.bankrupt = true; plan.moves.add(m);
            }
        }
        double retire = flows[FLOW_RETIRE], ageOn = flows[FLOW_AGE_ON], leave = flows[FLOW_LEAVE];
        double evicted = flows[FLOW_EVICTED];
        double retireEstablished = flows[FLOW_RETIRE_ESTABLISHED], ageUp = flows[FLOW_AGE_UP];
        double[] die = new double[AgeBand.values().length];
        die[AgeBand.ADULT.ordinal()] = flows[FLOW_DIE_ADULT];
        die[AgeBand.SENIOR.ordinal()] = flows[FLOW_DIE_SENIOR];
        die[AgeBand.ELDER.ordinal()] = flows[FLOW_DIE_ELDER];
        if (useUp) java.util.Arrays.fill(flows, 0);
        if (retire + ageOn + leave + evicted + die[AgeBand.ADULT.ordinal()]
                + die[AgeBand.SENIOR.ordinal()] + die[AgeBand.ELDER.ordinal()]
                + retireEstablished + ageUp <= 0 && plan.moves.isEmpty()) return plan;

        double[] toSenior = shapeShares(census, b0, AgeBand.SENIOR);
        double[] toElder = shapeShares(census, b0, AgeBand.ELDER);
        int offEi = unemployedIndex[UnemployedHousehold.Status.OFF_EI.ordinal()];

        for (int i = 0; i < n; i++) {
            Household c = cells[i];
            double h = b0[i] * (1 - Math.min(1, Math.max(0, c.bankruptcyLeaving)));
            if (!(h > 0)) continue;
            int g = c.grownUps();
            if (c instanceof WorkingHousehold w) {
                /*
                 * THE TWO STAGES' OWN FLOWS (HS2). The established retire at
                 * their own share, 1/420 a month at a settled city's; the
                 * young retire none and move up whole, at 1/204, to the
                 * established cell of their shape and tier, carrying every
                 * stock as a retiree does. Both die at the adults' share.
                 */
                PayTier t = w.tier();
                dying(plan, i, h, die[AgeBand.ADULT.ordinal()], t);
                if (w.stage() == AdultStage.ESTABLISHED) {
                    if (retireEstablished > 0) into(plan, RETIRING, i, retireEstablished * h, g, toSenior, t);
                } else if (ageUp > 0) {
                    int to = index[w.shape().ordinal()][t.ordinal()];
                    plan.moves.add(new Move(MOVING_UP, i, to, -1, ageUp * h, ageUp * h));
                }
                if (leave > 0) plan.moves.add(new Move(LEAVING, i, OUT_OF_THE_CITY, -1, leave * h, 0));
            } else if (c instanceof UnemployedHousehold) {
                // The out of work retire, die and inherit with the unskilled: their stock group. At every adult's share, being of either stage.
                PayTier t = PayTier.values()[c.stockGroup()];
                dying(plan, i, h, die[AgeBand.ADULT.ordinal()], t);
                if (retire > 0) into(plan, RETIRING, i, retire * h, g, toSenior, t);
                if (leave > 0) plan.moves.add(new Move(LEAVING, i, OUT_OF_THE_CITY, -1, leave * h, 0));
                if (i == offEi && evicted > 0) plan.moves.add(new Move(LEAVING, i, OUT_OF_THE_CITY, -1, evicted * h, 0));
            } else if (c instanceof RetiredHousehold r) {
                AgeBand band = c.shape().membersOf(AgeBand.SENIOR) > 0 ? AgeBand.SENIOR : AgeBand.ELDER;
                PayTier t = r.formerTier();
                dying(plan, i, h, die[band.ordinal()], t);
                if (band == AgeBand.SENIOR && ageOn > 0) into(plan, AGEING_ON, i, ageOn * h, g, toElder, t);
                if (leave > 0) plan.moves.add(new Move(LEAVING, i, OUT_OF_THE_CITY, -1, leave * h, 0));
            }
        }

        // No cell loses more households than it has: a source's moves are scaled together.
        double[] out = new double[n];
        double[] discharged = new double[n];
        for (Move m : plan.moves) out[m.from] += m.out;
        for (Move m : plan.moves) if (m.bankrupt) discharged[m.from] += m.out;
        for (Move m : plan.moves) {
            if (!m.bankrupt && out[m.from] > b0[m.from]) {
                double keep = Math.max(0, b0[m.from] - discharged[m.from]) / (out[m.from] - discharged[m.from]);
                m.out *= keep;
                m.in *= keep;
            }
        }
        for (Move m : plan.moves) {
            plan.after[m.from] -= m.out;
            if (m.to >= 0) plan.after[m.to] += m.in;
        }
        for (int i = 0; i < n; i++) if (plan.after[i] < 0) plan.after[i] = 0;
        return plan;
    }

    /**
     * The band's dead in one cell: in a couple, one of them, and the household
     * goes whole to the alone cell of its row and tier - the survivor keeps
     * everything; otherwise an estate, their share of the household, to the
     * former tier's heirs, any tier's with none of theirs, and out of the
     * city with nobody left to inherit (passOn()).
     */
    private void dying(Plan plan, int i, double h, double share, PayTier tier) {
        if (!(share > 0)) return;
        Household c = cells[i];
        double dead = share * h * c.grownUps();
        if (c.grownUps() == 2) {
            int to = aloneOf(c);
            if (to >= 0) plan.moves.add(new Move(PARTNER_DIES, i, to, -1, dead, dead));
            return;
        }
        plan.moves.add(new Move(DYING_ALONE, i, AN_ESTATE, tier.ordinal(), heirsOf(c), dead / c.grownUps(), 0));
    }

    /**
     * The adult stage an estate goes to first, in the dead's own tier (HS2):
     * a retiree's to the established, their children's age; an established
     * adult's to the young, theirs; a young adult's to the established, their
     * parents' (a call of the batch's: the study names the first two). The
     * out of work's to either. -1 for either.
     */
    private static int heirsOf(Household c) {
        if (c instanceof RetiredHousehold) return AdultStage.ESTABLISHED.ordinal();
        if (c instanceof WorkingHousehold w) {
            return (w.stage() == AdultStage.ESTABLISHED ? AdultStage.YOUNG : AdultStage.ESTABLISHED).ordinal();
        }
        return -1;
    }

    /** People going on to the shapes of a band at the tier they left: `households` of cell i, each `grownUps` people, split by the shapes' shares. */
    private void into(Plan plan, int kind, int i, double households, int grownUps, double[] shares, PayTier tier) {
        for (FamilyStructure s : FamilyStructure.values()) {
            double w = shares[s.ordinal()];
            if (!(w > 0)) continue;
            int to = index[s.ordinal()][tier.ordinal()];
            double people = households * grownUps * w;
            plan.moves.add(new Move(kind, i, to, -1, households * w, people / cells[to].grownUps()));
        }
    }

    /** The alone cell a couple's survivor goes to, in its row and tier: the senior or elder alone, a single adult, or a single parent where there were children. -1 for none. */
    private int aloneOf(Household c) {
        FamilyStructure s = c.shape();
        if (c instanceof RetiredHousehold r) {
            FamilyStructure alone = s == FamilyStructure.SENIOR_COUPLE ? FamilyStructure.SENIOR_ALONE
                    : s == FamilyStructure.ELDER_COUPLE ? FamilyStructure.ELDER_ALONE : null;
            return alone == null ? -1 : index[alone.ordinal()][r.formerTier().ordinal()];
        }
        if (!(c instanceof WorkingHousehold w) || s.earners() != 2) return -1;
        FamilyStructure alone = s.dependants() > 0 ? FamilyStructure.SINGLE_PARENT : FamilyStructure.SINGLE_ADULT;
        // ...in the couple's own stage (HS2): the young form both alone shapes.
        return w.stage() == AdultStage.YOUNG ? youngIndex[alone.ordinal()][w.tier().ordinal()]
                : index[alone.ordinal()][w.tier().ordinal()];
    }

    /**
     * The shares of a band's people that go to each retired shape holding the
     * band: by the census's own growth in the shape this month, by its
     * grown-ups where nothing grew, by the census where it holds nobody yet,
     * and to the alone shape when there is no census at all.
     */
    private double[] shapeShares(ToDoubleBiFunction<FamilyStructure, PayTier> census, double[] b0, AgeBand band) {
        int shapes = FamilyStructure.values().length;
        double[] grew = new double[shapes], held = new double[shapes], counted = new double[shapes];
        FamilyStructure alone = null;
        for (FamilyStructure s : FamilyStructure.values()) {
            if (!s.isRetired() || s.membersOf(band) <= 0) continue;
            if (alone == null || s.size() < alone.size()) alone = s;
            int g = RetiredHousehold.pensionersIn(s);
            double now = census == null ? 0 : Math.max(0, census.applyAsDouble(s, PayTier.values()[0]));
            double before = 0;
            for (PayTier t : PayTier.values()) before += b0[index[s.ordinal()][t.ordinal()]];
            grew[s.ordinal()] = Math.max(0, now - before) * g;
            held[s.ordinal()] = before * g;
            counted[s.ordinal()] = now * g;
        }
        for (double[] w : new double[][] { grew, held, counted }) {
            double sum = 0;
            for (double x : w) sum += x;
            if (sum > 0) {
                double[] out = new double[shapes];
                for (int k = 0; k < shapes; k++) out[k] = w[k] / sum;
                return out;
            }
        }
        double[] out = new double[shapes];
        if (alone != null) out[alone.ordinal()] = 1;
        return out;
    }

    /**
     * Carries the plan's money (see the banner above): every outflow at its
     * cell's average coming in, then every inflow, then the estates. What
     * leaves the city is added to `left`, stock by stock, to be booked with
     * what the pool leaves unclaimed; an estate's unpaid debt goes there too,
     * written off, and its student loan with the leavers'.
     *
     * @return every cell's households after the flows: the pool's "before"
     */
    private double[] carryTheFlows(Plan plan, java.util.List<Stock> stocks, double[] left, int loanSlot, boolean quote, HomeCarry homes) {
        int n = cells.length, k = stocks.size();
        double[] b = new double[n];
        for (int i = 0; i < n; i++) b[i] = cells[i].households;
        if (plan == null || plan.moves.isEmpty()) return b;
        // Discharged households leave first, from their source cell and with
        // their own zero card balance. Re-average only the survivors before
        // ageing, estates and the anonymous census pools can move their books.
        for (Move m : plan.moves) if (m.bankrupt) {
            Household c = cells[m.from];
            double count = b[m.from], remaining = count - m.out;
            double[] departing = new double[k], opening = new double[k];
            for (int s = 0; s < k; s++) {
                opening[s] = stocks.get(s).get(c);
                departing[s] = stocks.get(s).bankruptPosition(c) * m.out;
            }
            Deemed d = new Deemed(c, m.out, departing[0]);
            for (int s = 0; s < k; s++) {
                Stock st = stocks.get(s);
                left[s] += st.securityCompany() >= 0 || st.lossStock()
                        ? d.stock(st, c, m.out) : departing[s];
                st.set(c, remaining > 0 ? Math.max(0, (opening[s] * count - departing[s]) / remaining) : 0);
            }
            // a home leaves at the cell's average (HO1): those who stay have what they had, and a cell nobody is left in has none
            if (!quote) for (java.util.Map.Entry<Household.HomeKey, Household.HomePosition> h : c.homes.entrySet()) captureOutboundHomes(h.getKey(), h.getValue(), m.out);
            if (!(remaining > 0)) c.homes.clear();
            left[0] -= d.cashTax; d.leave();
            lastFlowHouseholds[LEAVING] += m.out;
            lastFlowSavings[LEAVING] += departing[0];
            b[m.from] = remaining;
            c.bankruptcyLeaving = c.bankruptcyCash = 0;
        }
        double[] after = b.clone(), arriving = new double[n];
        for (Move m : plan.moves) if (!m.bankrupt) { after[m.from] -= m.out; if (m.to >= 0) arriving[m.to] += m.in; }
        for (int i = 0; i < n; i++) after[i] = Math.max(0, after[i]) + arriving[i];
        double[][] in = new double[n][];
        double[][] meals = new double[n][];
        double[] inHouseholds = new double[n];
        // By the tier, and the heirs' stage within it (HS2): slot 0 either, then each stage.
        int heirSlots = AdultStage.values().length + 1;
        double[][] estate = new double[PayTier.values().length * heirSlots][];

        for (Move m : plan.moves) {
            if (m.bankrupt) continue;
            Household from = cells[m.from];
            lastFlowHouseholds[m.kind] += m.out;
            lastFlowSavings[m.kind] += from.savings * m.out;
            if (m.to >= 0) {
                if (in[m.to] == null) in[m.to] = new double[k];
                for (int s = 0; s < k; s++) in[m.to][s] += stocks.get(s).get(from) * m.out;
                if (meals[m.to] == null) meals[m.to] = new double[3];
                carryMeal(meals[m.to], from, m.out, m.in * cells[m.to].headcount());
                inHouseholds[m.to] += m.in;
            } else if (m.to == OUT_OF_THE_CITY) {
                Deemed d = new Deemed(from, m.out, from.savings * m.out);
                for (int s = 0; s < k; s++) left[s] += d.stock(stocks.get(s), from, m.out);
                if (!quote) for (java.util.Map.Entry<Household.HomeKey, Household.HomePosition> h : from.homes.entrySet()) captureOutboundHomes(h.getKey(), h.getValue(), m.out);
                left[0] -= d.cashTax; d.leave();
            } else {
                int slot = m.tier * heirSlots + m.heirs + 1;
                if (estate[slot] == null) estate[slot] = new double[k];
                double[] e = estate[slot];
                // The debt is settled from the savings; the rest of it, and the student loan, are written off.
                double saved = from.savings * m.out, owed = from.debt * m.out;
                double repaid = Math.min(saved, owed);
                // ...and what it owes on a home it lost (HO1), a personal debt: out of what is left, the rest the lender's to write off (HomeMarket.takeIn()).
                double onLost = 0;
                for (java.util.Map.Entry<Household.HomeKey, Household.HomePosition> h : from.homes.entrySet()) if (h.getKey().lost()) onLost += h.getValue().owed() * m.out;
                double paidOnLost = Math.min(saved - repaid, onLost);
                lastEstateRepaid += repaid;
                lastEstateWrittenOff += owed - repaid;
                AdultStage heirs = m.heirs < 0 ? null : AdultStage.values()[m.heirs];
                boolean unclaimed = !hasHeir(PayTier.values()[m.tier], heirs, after);
                Deemed d = new Deemed(from, m.out, saved - repaid - paidOnLost, !unclaimed);
                if (unclaimed && custodyBonds != null)
                    custodyBonds.transferRecordedCouponToCustody(from.key(), m.out / from.households);
                e[0] += saved - repaid - paidOnLost - d.cashTax;
                left[1] += owed - repaid;
                left[loanSlot] += from.studentDebt * m.out;
                for (int s = 2; s < k; s++) {
                    Stock st = stocks.get(s);
                    if (s != loanSlot && !st.borrowerStatus()) e[s] += d.stock(st, from, m.out);
                }
                // A home is not handed to the heirs in kind (HO1): the estate's capture books it, live only, for the home market to sell.
                if (!quote) for (java.util.Map.Entry<Household.HomeKey, Household.HomePosition> h : from.homes.entrySet())
                    captureEstateHomes(from.key(), h.getKey(), h.getValue(), m.out, h.getKey().lost() && onLost > 0 ? paidOnLost * (h.getValue().owed() * m.out / onLost) : 0);
            }
        }
        for (Move m : plan.moves) if (!m.bankrupt) b[m.from] -= m.out;
        for (int i = 0; i < n; i++) {
            if (b[i] < 0) b[i] = 0;
            if (in[i] == null) continue;
            double now = b[i] + inHouseholds[i];
            if (!(now > 0)) continue;
            Household c = cells[i];
            for (int s = 0; s < k; s++) {
                Stock st = stocks.get(s);
                double position = (st.get(c) * b[i] + in[i][s]) / now;
                st.set(c, position > 0 ? position : 0);
            }
            addMeal(c, b[i], now, meals[i]);
            homes.stay[i] = b[i]; homes.now[i] = now;              // the homes follow, a kind at a time: moveHomes()
            b[i] = now;
        }
        for (int slot = 0; slot < estate.length; slot++) {
            if (estate[slot] != null) {
                int heirs = slot % heirSlots - 1;
                passOn(estate[slot], PayTier.values()[slot / heirSlots],
                        heirs < 0 ? null : AdultStage.values()[heirs], b, stocks, left,quote);
            }
        }
        return b;
    }

    /**
     * An estate, in kind, to the working households of the tier by grown-ups
     * - those of the heirs' adult stage first (HS2), then the tier's either -
     * with none, the city's; with none at all (no heir after the flows), out
     * with the leavers.
     */
    private void passOn(double[] e, PayTier tier, AdultStage heirs, double[] b, java.util.List<Stock> stocks, double[] left, boolean quote) {
        // ...counted as passed only when an heir had it: with none, it went out with the rest (LeftWith).
        if (heirsTake(e, tier, heirs, b, stocks)) { lastEstatePassed += e[0]; return; }
        passToCustody(e, stocks, quote);
    }

    /** passOn()'s heirs: the estate's stocks, in kind, onto the pass's households by grown-ups; false when no pass has one. */
    private boolean heirsTake(double[] e, PayTier tier, AdultStage heirs, double[] b, java.util.List<Stock> stocks) {
        for (int pass = heirs == null ? 1 : 0; pass < 3; pass++) {
            double weight = 0;
            for (int i = 0; i < cells.length; i++) {
                if (heirOf(cells[i], b[i], pass, tier, heirs)) weight += b[i] * cells[i].grownUps();
            }
            if (!(weight > 0)) continue;
            for (int i = 0; i < cells.length; i++) {
                Household c = cells[i];
                if (!heirOf(c, b[i], pass, tier, heirs)) continue;
                double share = c.grownUps() / weight;     // per household of the cell: b[i] * grownUps / weight of it, over b[i]
                for (int s = 0; s < e.length; s++) {
                    if (e[s] == 0) continue;
                    Stock st = stocks.get(s);
                    st.set(c, st.get(c) + e[s] * share);
                }
            }
            return true;
        }
        return false;
    }

    /** passOn()'s last resort: with no heir at all the estate goes to the custody owner, in kind. */
    private void passToCustody(double[] e, java.util.List<Stock> stocks, boolean quote) {
        // A quote excludes the same no-heir property from household resources without booking its treasury transfer.
        if(quote)return;
        if (custody == null) throw new IllegalStateException("No receiving owner for an unclaimed estate");
        double[] units = new double[Equity.COMPANIES.length], basis = units.clone(), claims = units.clone();
        java.util.Map<Integer, Double> bonds = new java.util.LinkedHashMap<>();
        double dollars = 0, cars = 0, paper = 0, loss = 0;
        for (int s = 0; s < e.length; s++) {
            Stock st = stocks.get(s); int company = st.securityCompany();
            if (company >= 0) {
                if (st.securityPart() == 0) units[company] = e[s];
                if (st.securityPart() == 1) basis[company] = e[s];
                if (st.securityPart() == 3) claims[company] = e[s];
            }
            if (st.bondId() >= 0 && e[s] != 0) bonds.put(st.bondId(), e[s]);
            if (st.custodyKind() == 1) dollars = e[s];
            if (st.custodyKind() == 2) cars = e[s];
            if (st.custodyKind() == 3) paper = e[s];
            if (st.lossStock()) loss = e[s];
        }
        custody.receive(e[0], units, basis, bonds, dollars, cars, loss, paper);
        // Only after receiving the actual property, cancel the treasury's self-claims without tax cash.
        for (int company = 0; company < claims.length; company++) {
            governmentClaim[company] -= claims[company]; taxFlow(CONSOLIDATED, claims[company]);
        }
    }

    /** Whether a cell inherits in a pass of passOn(): 0 the tier's heirs' stage, 1 the tier's, 2 the city's working households. */
    private boolean hasHeir(PayTier tier, AdultStage heirs, double[] counts) {
        for (int pass = heirs == null ? 1 : 0; pass < 3; pass++) {
            double weight = 0;
            for (int i = 0; i < cells.length; i++) if (heirOf(cells[i], counts[i], pass, tier, heirs)) weight += counts[i] * cells[i].grownUps();
            if (weight > 0) return true;
        }
        return false;
    }
    private static boolean heirOf(Household c, double households, int pass, PayTier tier, AdultStage heirs) {
        if (!(c instanceof WorkingHousehold w) || c.isEmpty() || !(households > 0)) return false;
        if (pass == 2) return true;
        if (w.tier() != tier) return false;
        return pass == 1 || w.stage() == heirs;
    }

    /**
     * The graduates' student loans, handed to the working families before the
     * census moves anything. See setGraduates().
     *
     * Straight to the families, by grown-ups, and not through the pool: the
     * pool is anonymous, and in a college that takes in as many as it lets out
     * the only household claiming what the graduates released would be the
     * freshers. Only the loan goes this way. Their savings and everything else
     * still move on the net change, as every other household's do.
     *
     * @param before every cell's households coming into the month
     * @return the same, less the graduates on the students cell - the loans
     *         the census still has to move are carried by the ones who stayed
     */
    private double[] carryGraduatesLoans(double[] before) {
        double[] out = before.clone();
        lastGraduated = 0;
        double leaving = graduating;
        graduating = 0;
        Household s = students();
        if (s == null || leaving <= 0 || s.households <= 0) return out;

        // Weighed by the households the pool will read the loans on, after the
        // month's flows (HS1): weighed by the counts coming in, a family the
        // flows had shrunk carried less of the loan than it was handed.
        double weight = 0;
        for (int i = 0; i < cells.length; i++) {
            Household c = cells[i];
            if (c instanceof WorkingHousehold && !c.isEmpty()) weight += before[i] * c.grownUps();
        }
        if (weight <= 0) return out;            // nobody working to carry it: it stays with the students

        double graduates = Math.min(leaving, s.households);
        double carried = s.studentDebt * graduates;
        for (int i = 0; i < cells.length; i++) {
            Household c = cells[i];
            if (c instanceof WorkingHousehold && !c.isEmpty() && before[i] > 0) {
                c.studentDebt += carried * c.grownUps() / weight;
            }
        }
        for (int i = 0; i < cells.length; i++) {
            if (cells[i] == s) out[i] = s.households - graduates;
        }
        lastGraduated = graduates;
        return out;
    }

    /**
     * What a household of a cell weighs in the pool: its grown-ups, and a
     * cell with none (the orphans) by its people (OH1). Weighed by grown-ups
     * alone, a shrinking orphan cell released into a pool nobody was handed -
     * its shares left the register with no line to say so (ShortSellingCheck,
     * R0b-S) - and a growing one claimed nothing and stretched what it held
     * over more children.
     *
     * Only for what a child can hold (HS1's review): the savings, the shares,
     * the money abroad, the paper and the bonds. A debt, a student loan or a
     * car an orphan cell never claims - they have no credit and no licence
     * (OrphanHousehold) - so those stay with the grown-ups who can carry them.
     */
    private static int poolWeight(Household c, Stock stock) {
        return c.grownUps() > 0 ? c.grownUps() : stock.notAChildsToClaim() ? 0 : c.size();
    }

    /**
     * One stock through the pool: released by the cells that shrank at their
     * own average, claimed by the cells that grew - within the row first, then
     * across the city - and what nobody claimed returned.
     *
     * @param before  the households each cell's stock was carried by coming in:
     *                the cell's count, except where some already left with it
     *                (the graduates and their loans - see carryGraduatesLoans())
     * @param arrival what a household nobody released brings of this stock,
     *                per cell, or null for nothing
     * @return the total of this stock that left the city
     */
    private double moveStock(Stock stock, double[] fresh, double[] before, double[] arrival) {
        int n = cells.length;
        // A stock group a row, and the retired one a former tier (HS1): Household.STOCK_GROUPS.
        double[] rowLoss = new double[Household.STOCK_GROUPS];
        double[] rowGain = new double[Household.STOCK_GROUPS];
        double[] rowPool = new double[Household.STOCK_GROUPS];

        // Matched within the cell's stock group first - its own row, except for
        // the out of work, who move with the unskilled tier. See Household.stockGroup().
        double[] delta = new double[n];
        for (int i = 0; i < n; i++) {
            Household c = cells[i];
            delta[i] = fresh[i] - before[i];
            double weight = Math.abs(delta[i]) * poolWeight(c, stock);
            if (delta[i] < 0) {
                rowLoss[c.stockGroup()] += weight;
                rowPool[c.stockGroup()] += stock.get(c) * -delta[i];
            } else if (delta[i] > 0) {
                rowGain[c.stockGroup()] += weight;
            }
        }

        /* =================================================================
           EVERY SHARE HERE IS A FRACTION, AND IS HELD TO BEING ONE (2026-09-16)

           `moved` is a MINIMUM of the two sides, so every ratio below is at
           most one on paper - and `weight * moved / gain` with moved == gain
           can still come back a ULP ABOVE `weight`, which makes `rest`
           a hair NEGATIVE. A negative share hands a cell a negative slice of
           the pool, and from then on the cell is carrying a signed residue
           instead of a position.

           WHY THAT IS NOT HARMLESS, AND HOW IT WAS FOUND. The residue is
           1e-29 of a dollar and nothing reads it as money - but something
           reads its SIGN. investAbroad() asks `c.debt <= 0` to decide whether
           a household may keep money abroad, and a negative dust reads
           debt-free while a positive dust reads indebted. DenominationCheck
           ran a city and its reformed twin exactly together for 158 months
           and then parted: the reform changed the last bit of this
           cancellation, four retired cells flipped, their money abroad came
           home at HOME_SPEED, the financial account moved by thousands, and
           with it the exchange rate - which is every import and export price
           in the city. By the decade the two were 2-4% apart on population,
           GDP, rent, the price level and the bank. NINE FIXTURES IN TEN NEVER
           SAW IT; the sign of a residue is luck and this fixture was unlucky.

           THE CLAMPS ARE EXACT AND FREE OF UNITS. A cell cannot take more
           than its own weight from its own row, and a pool cannot hand out
           more than it holds. No tolerance, no figure in dollars - a bound in
           absolute money is the mistake this project keeps finding, and the
           way not to make it again is not to write a number at all.
           ================================================================= */

        /* ---- within each row first ---- */
        double[] rowMoved = new double[Household.STOCK_GROUPS];
        double cityPool = 0, cityLoss = 0, cityGain = 0;
        for (int r = 0; r < Household.STOCK_GROUPS; r++) {
            double moved = Math.min(rowLoss[r], rowGain[r]);
            rowMoved[r] = moved;
            // A group's pool is only ever filled by a cell that weighs (HL2: poolWeight() is positive for every cell of the savings
            // stock, which is not notAChildsToClaim()), so a pool with savings in it always has a loss to hand it out by.
            if (rowLoss[r] > 0) {
                double kept = Math.min(1, moved / rowLoss[r]);
                cityPool += rowPool[r] * (1 - kept);
                rowPool[r] *= kept;
                cityLoss += Math.max(0, rowLoss[r] - moved);
            }
            cityGain += Math.max(0, rowGain[r] - moved);
        }

        /* ---- then across the city ---- */
        double cityMoved = Math.min(cityLoss, cityGain);
        double cityKept = cityLoss > 0 ? Math.min(1, cityMoved / cityLoss) : 0;
        double gone = cityPool * (1 - cityKept);
        cityPool *= cityKept;
        double cityShare = cityGain > 0 ? Math.min(1, cityMoved / cityGain) : 0;

        /* ---- and hand it out ---- */
        for (int i = 0; i < n; i++) {
            Household c = cells[i];
            if (delta[i] <= 0 || poolWeight(c, stock) <= 0) {
                // A growing cell with no weight claims nothing: a debt, a loan or a car no child claims. Of the savings every cell
                // weighs (OH1), so none keeps its per-household savings on more households (HL1's CensusCreated, deleted by HL2).
                continue;
            }
            int r = c.stockGroup();
            double weight = delta[i] * poolWeight(c, stock);
            double fromRow = rowGain[r] > 0 ? Math.min(weight, weight * rowMoved[r] / rowGain[r]) : 0;
            double rest = Math.max(0, weight - fromRow);
            double fromCity = Math.min(rest, rest * cityShare);
            double newcomers = Math.max(0, rest - fromCity) / poolWeight(c, stock);

            double received = (rowMoved[r] > 0 ? rowPool[r] * fromRow / rowMoved[r] : 0)
                    + (cityMoved > 0 ? cityPool * fromCity / cityMoved : 0);
            // What no flow explained (HS1): the savings the pool handed a cell that grew.
            if (arrival != null) lastPoolSavings += received;
            // A child arriving alone brings no savings of its own (OH1).
            double brought = arrival == null || c.grownUps() <= 0 ? 0 : newcomers * arrival[i];
            // Non-zero only for the savings stock (HL1): the month's opening buffers, summed for the audit's "+ households ArrivedWith".
            lastArrivedWith += brought;

            /*
             * AND THE POSITION IS CLAMPED ON THE WAY IN (2026-09-16).
             *
             * Every stock this method moves is a thing a household HOLDS -
             * savings, debt, shares in a company, dollars abroad, a student
             * loan - and not one of them can be less than nothing. The share
             * clamps above stop a cell taking a negative SLICE; this stops a
             * cell ending up with a negative POSITION, which is the same
             * defect one step further on and reachable by a different route:
             * a pool that is itself a hair negative divides out into every
             * cell that draws on it, month after month.
             *
             * Found by the eight-seed ensemble on the day the railway started
             * buying locomotives. Seed 2 carried `debt -4.61e-19` on one cell
             * for THREE THOUSAND MONTHS - 35,199 flagged months against the
             * dozen the known rounding noise produces - because once a cell
             * holds a signed dust it hands it on to everyone it shares a pool
             * with. Nothing about rolling stock was wrong; the trajectory
             * simply put a cell somewhere the old residue could persist.
             *
             * WHY THE SIGN MATTERS WHEN THE MAGNITUDE CANNOT: investAbroad()
             * asks `c.debt <= 0` to decide whether a household may hold money
             * abroad, so a negative dust reads debt-free and a positive one
             * reads indebted. See the header above this loop for the 158-month
             * divergence that cost.
             *
             * Exact, and free of units, for the reason written up there: a
             * bound in absolute money is the mistake this project keeps
             * finding, and the way not to make it again is not to write a
             * number at all.
             */
            double position = (stock.get(c) * before[i] + received + brought) / fresh[i];
            stock.set(c, position > 0 ? position : 0);
        }
        return gone;
    }

    /**
     * The cells' homes as a table while a month's people move: the kinds anybody owns, in their order, and each cell's positions by the kind's
     * place (null when it has none). Read once, for a kind looked up in every cell's tree for every move was most of what a move cost (AP11).
     */
    private final class HomeTable {
        final Household.HomeKey[] kinds;
        final Household.HomePosition[][] of = new Household.HomePosition[cells.length][];

        HomeTable() {
            // every cell's kinds are in one order, so each is walked beside the list of them all
            java.util.List<Household.HomeKey> met = new java.util.ArrayList<>();
            for (Household c : cells) {
                int at = 0;
                for (Household.HomeKey k : c.homes.keySet()) {
                    at = place(met, at, k);
                    if (at == met.size() || !met.get(at).equals(k)) met.add(at, k);
                }
            }
            kinds = met.toArray(new Household.HomeKey[0]);
            for (int i = 0; i < cells.length; i++) {
                of[i] = new Household.HomePosition[kinds.length];
                int at = 0;
                for (java.util.Map.Entry<Household.HomeKey, Household.HomePosition> e : cells[i].homes.entrySet()) of[i][at = place(met, at, e.getKey())] = e.getValue();
            }
        }

        /** The first place from `at` on that is not before the kind. */
        private static int place(java.util.List<Household.HomeKey> kinds, int at, Household.HomeKey k) {
            while (at < kinds.size() && kinds.get(at) != k && kinds.get(at).compareTo(k) < 0) at++;
            return at;
        }

        /** A cell's position of a kind is this one now (nothing, when it is empty), in the cell too. */
        void put(int cell, int kind, Household.HomePosition p) {
            java.util.TreeMap<Household.HomeKey, Household.HomePosition> homes = cells[cell].homes;
            if (p.isEmpty()) { homes.remove(kinds[kind]); p = null; }
            else if (of[cell][kind] != p) homes.put(kinds[kind], p);
            of[cell][kind] = p;
        }
    }

    /** Where the flows' moves left the cells that anybody arrived in, for their homes to follow: the households that stayed, and those there are now (0: nobody arrived). */
    private static final class HomeCarry {
        final double[] stay, now;
        HomeCarry(int n) { stay = new double[n]; now = new double[n]; }
    }

    /**
     * The homes follow the people (HO1), a kind at a time and its loans contract by contract with it: first the flows' moves, as carryTheFlows() moves a
     * stock (a kind the cell holds or the arrivals bring, at the cell's average of the two), then the census's, as moveStock() does, by the weights a stock
     * no orphan claims moves by - one route for every kind, struck once. What no cell claims leaves the city: the outbound capture has it (live only). The
     * sums over the loans move in the loans' own shares, and the contracts' month strikes them again (homeMonth()). A cell of nobody but orphans claims
     * none; its own homes are spread over what it is now. No cell ends with more homes than households.
     *
     * A FLATSHARE IS MADE OF RENTERS (HousingMarket.emergencySharing() pools the households with no home of their own), five of a stage's singles at their tier,
     * and what it is again when it dissolves: so the two are one cell of single adults to the census's change, and what they hold is the singles' who live
     * alone, a home each, and only what is over that the flats'. Nobody sells a home, or is given one, because strangers moved in together or apart.
     *
     * WHY A KIND AT A TIME: a kind's loans in every cell fit a core's own cache and a city's do not, and
     * the sums the moves are worked out in are the same few for every kind (AP11: they were made again for every move, 20 MB a month of them).
     */
    private void moveHomes(Plan plan, HomeCarry carried, double[] fresh, double[] before, boolean quote) {
        int n = cells.length, rows = Household.STOCK_GROUPS;
        if (!quote) stageMoved.clear();                                     // a month the market did not read is not carried into the next
        HomeTable homes = new HomeTable();
        if (homes.kinds.length == 0) return;
        // the single adults of a stage and a tier, those alone and those five to a flat, are counted as one where there are any of the flats
        double[] was = before, now = fresh;
        java.util.List<int[]> flats = new java.util.ArrayList<>();
        for (int[] pair : flatshares()) {
            int alone = pair[0], flat = pair[1];
            if (!(before[flat] > 0 || fresh[flat] > 0)) continue;
            if (flats.isEmpty()) { was = before.clone(); now = fresh.clone(); }
            flats.add(pair);
            was[alone] += before[flat] * cells[flat].grownUps(); now[alone] += fresh[flat] * cells[flat].grownUps();
            was[flat] = now[flat] = 0;
        }
        double[] delta = new double[n], weight = new double[n], rowLoss = new double[rows], rowGain = new double[rows], moved = new double[rows], kept = new double[rows];
        int[] group = new int[n];
        for (int i = 0; i < n; i++) {
            Household c = cells[i];
            group[i] = c.stockGroup();
            delta[i] = now[i] - was[i];
            weight[i] = Math.abs(delta[i]) * c.grownUps();
            if (delta[i] < 0) rowLoss[group[i]] += weight[i];
            else if (delta[i] > 0) rowGain[group[i]] += weight[i];
        }
        double cityLoss = 0, cityGain = 0;
        for (int r = 0; r < rows; r++) {
            moved[r] = Math.min(rowLoss[r], rowGain[r]);
            kept[r] = rowLoss[r] > 0 ? Math.min(1, moved[r] / rowLoss[r]) : 0;
            if (rowLoss[r] > 0) cityLoss += Math.max(0, rowLoss[r] - moved[r]);
            cityGain += Math.max(0, rowGain[r] - moved[r]);
        }
        double cityMoved = Math.min(cityLoss, cityGain), cityKept = cityLoss > 0 ? Math.min(1, cityMoved / cityLoss) : 0;
        double cityShare = cityGain > 0 ? Math.min(1, cityMoved / cityGain) : 0;
        // a cell's part of what its row's movers brought, and of what the rows could not place, per household of it now
        double[] ofRow = new double[n], ofCity = new double[n];
        for (int i = 0; i < n; i++) {
            if (!(delta[i] > 0)) continue;
            int r = group[i];
            double fromRow = rowGain[r] > 0 ? Math.min(weight[i], weight[i] * moved[r] / rowGain[r]) : 0;
            double rest = Math.max(0, weight[i] - fromRow), fromCity = Math.min(rest, rest * cityShare);
            ofRow[i] = moved[r] > 0 ? kept[r] * (fromRow / moved[r]) : 0;
            ofCity[i] = cityMoved > 0 ? cityKept * (fromCity / cityMoved) : 0;
        }
        java.util.List<Move> moves = new java.util.ArrayList<>();
        if (plan != null) for (Move m : plan.moves) if (!m.bankrupt && m.to >= 0 && !cells[m.from].homes.isEmpty()) moves.add(m);
        Household.HomePosition[] in = new Household.HomePosition[n], pool = new Household.HomePosition[rows];
        for (int i = 0; i < n; i++) in[i] = new Household.HomePosition();
        for (int r = 0; r < rows; r++) pool[r] = new Household.HomePosition();
        Household.HomePosition city = new Household.HomePosition();
        boolean[] brought = new boolean[n], lost = new boolean[rows];
        for (int k = 0; k < homes.kinds.length; k++) {
            // the flows: everybody who moves takes the kind with them from what their cell held before anybody arrived
            java.util.Arrays.fill(brought, false);
            for (Move m : moves) {
                Household.HomePosition p = homes.of[m.from][k];
                if (p == null) continue;
                if (!brought[m.to]) { in[m.to].clear(); brought[m.to] = true; }
                in[m.to].addScaled(p, m.out);
                // HO2: the homes a stage's movers brought, for the market to see whether the stage they came into would live in them
                if (!quote && isStageMove(m.kind) && !homes.kinds[k].lost() && p.homes * m.out > 0)
                    stageMoved.computeIfAbsent(cells[m.to].key(), x -> new java.util.TreeMap<>()).merge(homes.kinds[k], p.homes * m.out, Double::sum);
            }
            for (int i = 0; i < n; i++) {
                Household.HomePosition had = homes.of[i][k];
                if (!(carried.now[i] > 0) || had == null && !brought[i]) continue;
                homes.put(i, k, (had == null ? new Household.HomePosition() : had).blend(carried.stay[i] / carried.now[i], brought[i] ? in[i] : null, 1 / carried.now[i]));
            }
            // what the flats hold is the single adults'
            for (int[] pair : flats) {
                Household.HomePosition alone = homes.of[pair[0]][k], flat = homes.of[pair[1]][k];
                if (alone == null && flat == null || !(was[pair[0]] > 0)) continue;
                homes.put(pair[0], k, (alone == null ? new Household.HomePosition() : alone).blend(before[pair[0]] / was[pair[0]], flat, before[pair[1]] / was[pair[0]]));
                if (flat != null) homes.put(pair[1], k, new Household.HomePosition());
            }
            // the census's change
            java.util.Arrays.fill(lost, false);
            city.clear();
            for (int i = 0; i < n; i++) {
                Household.HomePosition p = homes.of[i][k];
                if (p == null || !(delta[i] < 0)) continue;
                int r = group[i];
                if (!lost[r]) { pool[r].clear(); lost[r] = true; }
                pool[r].addScaled(p, -delta[i]);
            }
            for (int r = 0; r < rows; r++) if (lost[r]) city.addScaled(pool[r], 1 - kept[r]);
            if (!quote) captureOutboundHomes(homes.kinds[k], city, 1 - cityKept);
            for (int i = 0; i < n; i++) {
                if (!(delta[i] > 0)) continue;
                Household.HomePosition had = homes.of[i][k];
                boolean row = lost[group[i]] && ofRow[i] > 0;
                if (had == null && !row && !(ofCity[i] > 0)) continue;
                Household.HomePosition p = had == null ? new Household.HomePosition() : had.blend(was[i] / now[i], null, 0);
                if (row) p.addScaled(pool[group[i]], ofRow[i] / now[i]);
                if (ofCity[i] > 0) p.addScaled(city, ofCity[i] / now[i]);
                homes.put(i, k, p);
            }
        }
        for (int[] pair : flats) ownersAlone(homes, pair[0], pair[1], now[pair[0]], fresh);
        // Two households that own and become one live in one home: what a cell then has over a home a household is sold, the share of every
        // kind of it, and the proceeds are the cell's (HomeMarket.Kind.SPARE). A second home let is HO2's.
        for (int i = 0; i < n; i++) {
            double held = fresh[i] > 0 ? cells[i].owners() : 0;
            if (!(held > 1 + HOME_DUST)) continue;
            for (java.util.Map.Entry<Household.HomeKey, Household.HomePosition> e : cells[i].homes.entrySet()) {
                if (e.getKey().lost()) continue;
                if (!quote) captureSpareHomes(cells[i].key(), e.getKey(), e.getValue(), fresh[i] * (1 - 1 / held));
                e.getValue().blend(1 / held, null, 0);
            }
        }
    }

    /** Every cell's sums struck from its loans (HomePosition.restate()): after anything that moved them, or a month of their contracts. */
    private void restateHomes() {
        for (Household c : cells) for (java.util.Map.Entry<Household.HomeKey, Household.HomePosition> e : c.homes.entrySet())
            e.getValue().restate(homeContracts, e.getKey().insured());
    }

    /** Shares of each company that left the city with their holders this month. */
    private final double[] lastSharesTakenAway = new double[Equity.COMPANIES.length];
    public double getSharesTakenAway(int company) { return lastSharesTakenAway[company]; }

    /* =====================================================================
       THE CARS (2026-09-16)

       Jerus, on how ownership should work: "income decides who can afford
       one, good transit makes people not bother" - and, on what it should do
       to the street, "if everyone has cars then road demand is enormous".

       WHAT THE MEASUREMENT SAID BEFORE A LINE OF THIS WAS WRITTEN, because it
       decided the shape. A six-hundred-month city: an UNSKILLED couple takes
       home $4,880 a month, banks $3,160 of it, and is sitting on $799,100 -
       a hundred and sixty-four months of income. Every cell in the city is
       between a hundred and three hundred months. Total household savings
       $17.6bn against zero household debt.

       That is not a rich city, it is a city WITH NOTHING TO BUY. Rent is
       rent, the grocery basket is capped at what a person eats, and every
       dollar past those two has had nowhere to go since the game was written.
       A car is the first durable this city has ever been able to own, and the
       pile is why affordability barely binds in a mature one and binds hard
       in a young one - which is exactly the right way round and took no
       tuning at all.

       SO THE CONSTRAINT IS NOT MONEY, IT IS TIME. Everybody could buy a car
       this month; nobody does, because that is not how a country motorises.
       CAR_ADOPTION spreads it over about three decades of game time, and the
       fleet then holds itself up against CAR_LIFE_MONTHS for ever after. The
       road feels the level, the industry feels the flow, and the two settle
       at different times - which is the interesting part.

       WHAT REPLACEMENT IS NOT THROTTLED BY. A household whose car has died
       buys another at once; only a household that has NEVER owned one waits
       its turn. Put the diffusion rate on both and the fleet plateaus at 78%
       for ever, which is an arithmetic accident of two constants and not a
       fact about anywhere.
       ===================================================================== */

    /** How long a car lasts. Fifteen years, and then it is replaced or it is not. */
    public static final double CAR_LIFE_MONTHS = 180;

    /**
     * What share of the households who have never owned a car buy one in a
     * month, before they are asked whether they can afford it.
     *
     * A DIFFUSION RATE AND NOT A PREFERENCE. Two percent is a half-life of
     * about thirty-five months, so a city that could motorise instantly takes
     * something like three decades to get most of the way - which is roughly
     * what motorisation took everywhere it happened, and is slow enough that a
     * player watches it rather than being handed it.
     */
    public static final double CAR_ADOPTION = .02;

    /**
     * How much of the wanting a fully-served transit system takes away.
     *
     * The other half of Jerus's rule. This is the ONLY place transit touches
     * the decision to BUY; what it does to the decision to DRIVE, on a given
     * morning, with a car already in the drive, is InfrastructureManager's and
     * is a different mechanism. Since 0.7.49 it is scaled by the share of the
     * households to whom a month's pass beats a car's full monthly cost
     * (Motoring, THE BUYER WEIGHS THE FARE): at the default fare that share
     * is 1 and the ceiling is what it was.
     *
     * IT IS A CEILING ON OWNERSHIP AND NOT A BRAKE ON ADOPTION, and the
     * difference is the whole of whether a player has a move here. Scaled
     * against the RATE it only delays: a well-served city motorises at half
     * speed and arrives at the same place a few decades later, so transit buys
     * a postponement and nothing else. Against the LEVEL it is a decision - a
     * city whose lines could carry everybody tops out at half a car per
     * household, for ever, because half of its households never bother owning
     * one.
     *
     * AND IT WORKS BACKWARDS TOO, which is the part worth building for. A city
     * that motorises first and builds its metro afterwards does not lose its
     * cars overnight; it stops REPLACING them, and the fleet decays over
     * CAR_LIFE_MONTHS toward what the new ceiling allows. Fifteen years to
     * unmotorise, which is about what it takes.
     */
    public static final double TRANSIT_DETERRENT = .5;

    /* =====================================================================
       AND THEY BORROW FOR IT (2026-09-17)

       Jerus: "make it so that citizens the car requirements are lowered and
       instead they finance with the bank."

       WHAT WAS WRONG WITH THE FIRST VERSION, and it is worse than a high bar.
       A household had to have the WHOLE price in spare savings, and - this is
       the part that reads as a bug rather than a dial - it was refused
       outright if it owed a single dollar to anybody. `c.debt > 0` was in the
       gate, copied from the share offer, where it belongs: a family that
       cannot pay its grocer has no business speculating on equities. A car is
       not a speculation. Nobody on earth buys one that way, and a family that
       is $40 down on a bad month is not thereby barred from driving to work.

       SO A HOUSEHOLD PAYS WHAT IT HAS AND BORROWS THE DIFFERENCE, against the
       SAME credit room the grocery waterfall uses - no new ceiling, no new
       field, no second debt to save. A family that can buy the car outright
       still does, and still owes nothing.

       WHICH IS DELIBERATELY NOT "A FIFTH DOWN AND FOUR FIFTHS BORROWED", and
       that was the first draft, and the ensemble threw it out. These
       households are cash-RICH and income-POOR: a hundred and sixty months of
       take-home in savings against a credit line of six. Making the loan
       mandatory moved the binding constraint off the thing they have and onto
       the thing they have not, and ownership at month 266 fell from 42% to
       11% - the opposite of what was asked for. Pay-what-you-have reduces
       exactly to the old cash rule when the credit line is zero, so it cannot
       refuse a purchase the rule it replaced would have allowed. That is the
       property to preserve if this is ever touched again.

       WHERE IT ACTUALLY BITES is the young city and not the rich one. Eight of
       the playtest's seeds run four thousand months and seven of them come out
       bit-identical, because a mature city's households are never short of the
       cash; the education fixture's city, which is poor and growing, diverges
       in month EIGHT and buys nearly twice the cars by month ten. Lowering a
       requirement can only show up where the requirement was binding.

       WHAT THAT COSTS THE HOUSEHOLD, deliberately: a family carrying a car
       loan is four months closer to its ceiling, so the month it goes short it
       reaches the discharge sooner. Household debt in this game has been
       exactly zero in every measured city; this is the first thing that puts a
       real credit cycle on the residents, and a city where everybody financed
       a car is a city with something to lose. That is the game.
       ===================================================================== */

    /**
     * The least of a car's price a household must find in cash before a lender
     * will put up the rest.
     *
     * A MINIMUM AND NOT AN INSTALMENT. A household hands over every dollar it
     * has spare and borrows what is left, so most buyers put down far more
     * than this; what the fifth does is stop a family with nothing borrowing a
     * car into existence. The deposit is a test of savings and savings are a
     * test of income, so Jerus's rule - "income decides who can afford one" -
     * survives the change intact. It is the level it bites at that moved.
     */
    public static final double CAR_DEPOSIT = .20;

    /**
     * How much of what a household could still borrow a lender will actually
     * advance against a car.
     *
     * NO UNDERWRITER LENDS YOU YOUR LAST DOLLAR, which is the honest reading
     * and is genuinely how car finance works: the line is sized so that the
     * borrower can still absorb a bad month, because a borrower who cannot is
     * a borrower who defaults. Half leaves a financed household three months
     * of its six-month ceiling free.
     *
     * AND IT WAS FOUND BY A HARNESS RATHER THAN REASONED TO, which is worth
     * saying. Without it, every financed household parked itself within a
     * whisker of BANKRUPT_AT_MONTHS - the discharge fires at
     * `debt >= 5.88 x disposable` - and a currency reform sent the two cities
     * to opposite sides of that comparison within a year. DenominationCheck
     * went red on nine assertions: bit-identical the month after the reform,
     * 9% apart on output a year later, which is the signature of a discrete
     * decision taken differently once rather than of an arithmetic that
     * drifts. The comparison itself is sound - both sides are money, so a
     * reform moves them together - and a threshold grazed by every household
     * every month will be crossed differently eventually whatever the
     * arithmetic. The fix is not to sharpen the knife; it is to stop standing
     * on it.
     */
    public static final double CAR_CREDIT_SHARE = .5;

    /* =====================================================================
       THE SECOND-HAND MARKET (2026-09-17)

       Jerus: "if they are doing bad they cut back expenses, sell their cars or
       go for cheaper groceries and so on."

       WHAT A HOUSEHOLD IN TROUBLE DID BEFORE THIS. The waterfall in
       Household.settle() was savings, then the paper abroad, then the shares,
       then the credit line, then going without - and a CAR was in none of it.
       A family could sell every share it owned, draw its last dollar of credit
       and then go hungry with five months of take-home parked in the drive,
       for fifteen years, until the thing wore out. That is not poverty; that is
       an asset the model could not see.

       SO THEY SELL IT, AND SOMEBODY BUYS IT. Jerus's call, and the harder of
       the two: the alternative was selling it abroad, which is one line and a
       lie - a city's used cars are bought by the people who live in it. The
       fleet does not shrink when a household sells; it CHANGES HANDS, from a
       family that cannot keep it to one that could never have afforded a new
       one. Which is the actual social fact about used cars and is worth having
       in a game about who can afford what.

       AND THE PRICE IS STRUCK, NOT SET, which is where the mechanic comes from.
       It is the same rule GoodsMarket.strike() uses - a floor, a ceiling, and a
       position between them off demand against supply - so it falls out for
       free that A CITY CANNOT SELL ITS WAY OUT OF A GENERAL CRASH. When one
       family is short it offers one car into a market full of buyers and gets
       near the ceiling. When the whole city is short every family offers at
       once, nobody is buying, and the price collapses to scrap. Personal bad
       luck is insurable; a downturn is not. Nobody had to write that down.

       WHERE IT SITS IN THE MONTH, and this is the part that needed care.
       Motoring.month() runs AFTER the household ledger, so by the time this clears,
       every cell's month has been struck: afterFixed, savings, subsistence and
       the credit room are all this month's. A household sells when the month
       AHEAD does not add up - when savings and the whole credit line together
       will not buy the food - so the cash is in the bank before the bills it
       is for. That is a household seeing it coming, which is what people do,
       and it means not one line of the settle waterfall had to change.

       THE SELLERS CANNOT ALSO BE THE BUYERS, and that is free too. wantOf()
       has always refused a cell that is going short, and a cell short of bare
       subsistence is going short by definition - planned is the smaller of
       want and what it can spend, so if it cannot afford subsistence it cannot
       afford want either. A household selling its car this month cannot buy a
       new one this month, and nothing had to be added to say so.
       ===================================================================== */

    /**
     * What a scrapper pays, as a share of a new car.
     *
     * THE FLOOR OF THE BAND, and a share rather than an amount because a bound
     * in absolute money is not a bound - it is a bug waiting for a reform. See
     * the twenty-five constants of that family. A car has metal in it and the
     * metal is worth something, so this is where the price goes when there is
     * nobody at all on the other side.
     */
    public static final double USED_CAR_FLOOR = .15;

    /**
     * ...and what one fetches when buyers are queueing, on the same terms.
     *
     * NEVER THE PRICE OF A NEW ONE. Seventy percent is a two- or three-year-old
     * car in a tight market, and the gap between this and 1.0 is what the
     * showroom sells: a warranty, a choice of colour, and nobody else's miles.
     */
    public static final double USED_CAR_CEILING = .70;

    /** What died this month, per cell, waiting to be replaced. Within-month working. */
    private final double[] carsToReplace;

    /** ...and the cars whose owners left the city. */
    private double lastCarsTakenAway;

    public double getCarsTakenAway() { return lastCarsTakenAway; }

    /** Every car in the city. */
    public double totalCars() { return sum(Household::totalCars); }

    /*
     * WHO HAS A CAR OF THEIR OWN (0.7.49), Jerus's arithmetic per cell: "if
     * one household category has 3k workers and 2k cars, then well, 1k has
     * to take transit cause they have no choice". The working cells only
     * (rows under RETIRED_ROW): each household's grown-ups are its commuters,
     * and it holds at most one car, so a couple's second earner and four of
     * five flatmates have none. Pure reads of the cells; see
     * InfrastructureManager, WHO RIDES, BY WHAT THEY PAY.
     */

    /** The working cells' commuters by row: households times grown-ups. */
    public double[] commuteWorkersByRow() {
        double[] w = new double[Household.ROWS];
        for (Household c : cells) {
            if (!c.isEmpty() && c.row() < Household.RETIRED_ROW) w[c.row()] += c.households * c.grownUps();
        }
        return w;
    }

    /** ...and the cars they hold by row, at most one per grown-up: households times the lesser of the two. */
    public double[] commuteCarsByRow() {
        double[] k = new double[Household.ROWS];
        for (Household c : cells) {
            if (!c.isEmpty() && c.row() < Household.RETIRED_ROW) {
                k[c.row()] += c.households * Math.min(c.cars, c.grownUps());
            }
        }
        return k;
    }

    /** The share of those commuters with no car of their own; 1 with no commuters. */
    public double captiveShare() {
        double[] w = commuteWorkersByRow(), k = commuteCarsByRow();
        double workers = 0, cars = 0;
        for (int r = 0; r < w.length; r++) { workers += w[r]; cars += k[r]; }
        return workers > 0 ? Math.max(0, workers - cars) / workers : 1;
    }

    /** Cars per household, 0 to 1 - what the road reads. */
    public double carsPerHousehold() {
        double homes = sum(Household::households);
        return homes > 0 ? Math.min(1, totalCars() / homes) : 0;
    }

    /**
     * Fifteen years on, every car in the city is scrapped.
     *
     * Runs whether or not anything can be bought to replace it, because that
     * is what makes ownership something a city can LOSE: a crash that empties
     * the savings does not take the cars away this month, it takes them away
     * over the fifteen years nobody can replace one.
     *
     * @return cars scrapped
     */
    public double wearOutCars() {
        double gone = 0;
        for (int i = 0; i < cells.length; i++) {
            Household c = cells[i];
            double worn = c.cars > 0 ? c.cars / CAR_LIFE_MONTHS : 0;
            carsToReplace[i] = worn;
            if (worn <= 0) continue;
            c.cars = Math.max(0, c.cars - worn);
            gone += worn * c.households;
        }
        return gone;
    }

    /**
     * What the Scrap Yards paid for the steel in the cars scrapped this month
     * (0.7.123, batch I4; OldMetal): into savings, each cell its share by the
     * cars it scrapped at the month's top (wearOutCars()) - by households
     * where none was, which no yard buys from. Not income in the month's
     * waterfall: a sale of something the household owned, as a used car's
     * is (clearUsedCars()).
     *
     * @return what was credited: all of it, or nothing in a city with no households
     */
    public double creditScrappedCars(double total) {
        if (!(total > 0) || !Double.isFinite(total)) return 0;
        double cars = 0, homes = 0;
        for (int i = 0; i < cells.length; i++) {
            Household c = cells[i];
            if (c.isEmpty()) continue;
            cars += carsToReplace[i] * c.households;
            homes += c.households;
        }
        if (!(cars > 0) && !(homes > 0)) return 0;
        for (int i = 0; i < cells.length; i++) {
            Household c = cells[i];
            if (c.isEmpty()) continue;
            double share = cars > 0 ? carsToReplace[i] * c.households / cars : c.households / homes;
            if (share > 0) c.savings += total * share / c.households;
        }
        return total;
    }

    /**
     * What the households would buy this month at this price, before the
     * market says how many there are.
     *
     * THE SAME FOUR GATES THE SHARE OFFER USES - no debt, not locked out, not
     * going short, and a household that can hold anything at all - and the
     * same cushion, which was Jerus's call the day the shares went in: one
     * rule for idle money, and the rich still buy more because they have more
     * past it.
     *
     * AFFORDABILITY IS A FRACTION RATHER THAN A CLIFF. A cell is an average of
     * thousands of households, so "this cell can afford four tenths of a car
     * each" is the honest reading of "two fifths of these households can
     * afford one" - and it is the reading that makes a poor city motorise
     * slowly instead of all at once on the month its savings cross a line.
     *
     * @param price   what one car costs here
     * @param ceiling cars per household this city will own at all: 1 where
     *                nobody has a tram - see TRANSIT_DETERRENT
     * @return cars, city-wide
     */
    public double carsWanted(double price, double ceiling) {
        if (!(price > 0)) return 0;
        double total = 0;
        for (int i = 0; i < cells.length; i++) total += wantOf(i, price, ceiling);
        return total;
    }

    /* =====================================================================
       WHOLE CARS, AND WHY THE FLOOR IS LOAD-BEARING (2026-09-16)

       The affordability test is a MONEY RATIO - what a household has spare,
       over what a car costs - and it comes out of this method as a PHYSICAL
       QUANTITY that the road, the goods market and the trade balance all then
       read. Nothing else in this file does that. Every other household
       decision multiplies money by a scale-free fraction and stays money.

       A currency reform divides every amount by a hundred, and (a/100)/(b/100)
       is not a/b - it is a/b give or take a unit in the last place. So a
       reformed city wanted an ulp more or less of a car than the plain one,
       bought it from a different place, and the two cities' trade balances
       parted company: DenominationCheck went red on sixteen assertions, the
       first of them the exchange rate four decimals in, one month after the
       reform.

       THIS IS THE MONEY-CONSTANT FAMILY WEARING A NEW COAT. The other
       twenty-three are absolute amounts that a reform walks past a threshold;
       this one is scale-INVARIANT in arithmetic and not in floating point, and
       it bites for the same reason: a quantity crossing from the money world
       into the physical one has to cross at a grain coarser than the dust.

       So a cell buys WHOLE CARS. It is also the truer statement - a cell is
       thousands of households and "four hundred and seven cars" is what
       happens - and the grain is far coarser than any rounding: a cell that
       wants 407.0000000000001 cars and one that wants 406.9999999999999 both
       buy 406, which is the same answer the shops reach by flooring a basket
       count (see Retail.sellOwnPriced) and for exactly the same reason.
       ===================================================================== */

    /** What one cell would buy this month, in whole cars. */
    private double wantOf(int i, double price, double ceiling) {
        Household c = cells[i];
        /*
         * THE DEBT GATE IS GONE and the lockout is not. Owing money is no bar
         * to buying a car - see CAR_DEPOSIT - but having been DISCHARGED is,
         * because a discharged household cannot borrow at all for a year, and
         * creditRoom() below already returns zero for one. Going short still
         * bars it: a family that cannot buy its groceries this month is not
         * signing a finance agreement this month either.
         */
        if (c.isEmpty() || !c.canInvest() || c.shutOut >= 1 || c.isGoingShort()) return 0;
        double spare = (c.savings - spendingCushion(c)) * c.households;
        if (spare <= 0) return 0;
        /*
         * THE ROOM IS MEASURED TO THE CEILING, which is what makes a tram
         * something other than a delay - and it is also what lets a fleet
         * SHRINK. A city that motorised and then built a metro has cars above
         * its new ceiling: room is zero, so the month's scrapped cars are not
         * replaced and the fleet walks down to the ceiling over the life of a
         * car. Nothing special had to be written for that; it falls out of
         * replacement being room-limited like everything else.
         */
        double room = Math.max(0, Math.max(0, Math.min(1, ceiling)) - c.cars) * c.households;
        double want = carsToReplace[i] * c.households + room * CAR_ADOPTION;
        /*
         * CASH PLUS WHAT A LENDER WILL FIND, AND A DEPOSIT TEST ON TOP - and
         * the first draft of this was a fixed fifth down and the rest borrowed,
         * which MADE THINGS WORSE and was caught by the ensemble. This model's
         * households are cash-rich and income-poor: they are sitting on a
         * hundred and sixty months of take-home and their credit line is six.
         * Replacing "have the price in savings" with "have a fifth of it and
         * borrow four fifths against income" moved the binding constraint from
         * the thing they have to the thing they have not, and car ownership at
         * month 266 went from 42% to 11%. Jerus asked for the requirement to be
         * LOWERED.
         *
         * So a household pays what it has and borrows the difference. The two
         * limits are what the money stretches to at all, and the deposit test
         * that stops a family borrowing a car into existence with nothing down.
         * With no credit line the first reduces to spare/price, which is
         * exactly the old rule - so this can never refuse a purchase the cash
         * test alone would have allowed.
         */
        double credit = CAR_DEPOSIT >= 1 ? 0
                : c.lendableRoom(c.disposable) * CAR_CREDIT_SHARE * c.households;
        double onMoney = (spare + credit) / price;
        double onDeposit = spare / (price * CAR_DEPOSIT);
        return Math.floor(Math.min(Math.min(want, room), Math.min(onMoney, onDeposit)));
    }

    /**
     * Hands out the cars the market actually had, pro rata over who wanted
     * them, and takes the money out of savings.
     *
     * OUT OF SAVINGS AND NOT OFF THE INCOME STATEMENT, which is the same
     * treatment a cell's share purchase on the book (Exchange) and
     * investAbroad() give: a household turning money
     * into a thing it owns is a portfolio move, not consumption. The month's
     * books do not see it and the balance sheet does - savings down, a car up
     * - which is what happened.
     *
     * @return cash spent
     */
    public double takeCars(double units, double price, double ceiling) {
        return takeCars(units, price, price, ceiling);
    }

    /**
     * Hands out the cars a draw sized at one price brought in at another: each
     * household's want read at {@code wantPrice}, the price the draw was sized
     * at, and its bill at {@code price}, what the draw cost.
     *
     * WHY: Motoring sizes the draw at the quote's price per car, the cars
     * wanted at the shelf's price blended over shelf and world, and bills the
     * take at the draw's own, the cars it could afford blended the same way.
     * In exact arithmetic the draw's is never the dearer: fewer cars than the
     * quote's take more of their share from the shelf when the world is dearer,
     * and more take more from the world when it is cheaper, so a shelf short of
     * the wanted cars and holding the affordable ones makes the draw's the
     * shelf's own price, real money under the quote's. In doubles the draw's
     * can be a few bits dearer. At AUTO2 seed 6 month 655 (OE1's ensemble, F1)
     * the quote read a car a few bits under the price a household's money
     * stretched to, so 26 cars were drawn; the take read the want at the
     * draw's price, where that household's money stretched to one car fewer,
     * and placed 25. The 26th was booked to the seller and paid by nobody:
     * $11.42 of the households' money gone off every named line. Reading the
     * want at the price the draw was sized at makes the take's want the draw's
     * units by construction, so every car drawn is a car placed and paid for
     * (OE1 ★). Where the draw's price is the cheaper by real money, the take
     * read at it wanted more cars than were drawn and spread them pro rata;
     * read at the quote's it gives each household the whole cars it was sized
     * for. Who gets the cars moves in a month a car plant's shelf runs short;
     * what is paid does not.
     *
     * @return cash spent
     */
    public double takeCars(double units, double price, double wantPrice, double ceiling) {
        if (!(units > 0) || !(price > 0) || !(wantPrice > 0)) return 0;
        lastCarsBought = 0;
        lastCarsFinanced = 0;
        lastCarLoanFees = 0;
        double bought = 0, financed = 0, carFees = 0;
        double[] want = new double[cells.length];
        double total = 0;
        for (int i = 0; i < cells.length; i++) {
            want[i] = wantOf(i, wantPrice, ceiling);
            total += want[i];
        }
        if (total <= 0) return 0;
        /*
         * ONE IN THE ORDINARY CASE, and that is worth saying out loud. Cars are
         * importable, so Markets.draw() always returns the units it was asked
         * for - the shelf for what the shelf holds and the world for the rest -
         * and the ratio below is exactly 1. It is here for the day something
         * stops that being true, not for today.
         */
        double scale = Math.min(1, units / total);
        double spent = 0;
        for (int i = 0; i < cells.length; i++) {
            if (want[i] <= 0) continue;
            Household c = cells[i];
            double got = want[i] * scale / c.households;
            // A position, and a position cannot be negative or past its
            // ceiling - the clamp every stock in this file carries, and for
            // the reason HouseholdBalance.moveStock's note gives.
            c.cars = Math.max(0, Math.min(1, c.cars + got));
            /*
             * THE SELLER IS PAID IN FULL; THE HOUSEHOLD PAYS WHAT IT HAS AND
             * BORROWS THE DIFFERENCE. A family that can buy the car outright
             * does, and owes nothing - which is why this change cannot make
             * anybody worse off than the cash rule it replaced. The rest is a
             * loan: the bank's cash goes out of the door the same month
             * (Motoring.month tells it so), the debt sits in the same ledger the
             * grocery borrowing does, and the existing waterfall charges the
             * interest and takes the repayments without knowing what the money
             * was for.
             */
            double bill = got * price;
            double inHand = Math.max(0,
                    c.savings - spendingCushion(c));
            double cash = Math.min(bill, inHand);
            double lent = bill - cash;
            c.savings = Math.max(0, c.savings - cash);
            // ...and the bank's loan fee added to what is owed (0.7.7), as on
            // the credit line. See Household.fundShortfall().
            c.debt += lent * (1 + Bank.LOAN_FEE);
            if (lent > 0) c.revolving += Math.min(Math.max(0, c.cardAccess(c.disposable) - c.revolving), got);
            c.boundCards();
            financed += lent * c.households;
            carFees += lent * Bank.LOAN_FEE * c.households;
            spent += got * price * c.households;
            bought += got * c.households;
        }
        lastCarsBought = bought;
        lastCarsFinanced = financed;
        lastCarLoanFees = carFees;
        return spent;
    }

    /* ---------------------- the second-hand market ---------------------- */

    /**
     * How far ahead a household looks before it decides the car has to go.
     *
     * SIX MONTHS, WHICH IS CREDIT_LIMIT_MONTHS, and the two being the same
     * number is the point rather than a coincidence: a household looks as far
     * ahead as its bank does. A family whose wage no longer covers the food
     * does not sell the car on the first thin month - it eats the savings, and
     * it draws the credit line, exactly as the settle waterfall says. What
     * makes it sell is arithmetic it can do itself: this gap, every month, for
     * half a year, against everything it has and everything it can borrow.
     *
     * AND THE FIRST VERSION OF THIS LOOKED ONE MONTH AHEAD, which sounded
     * strict and honest and was neither. Measured over twelve hundred months of
     * a city played from new: a car-owning cell was SHORT OF THE SHOP in 520 of
     * them and a discharge fired in 513, while the one-month test found only 40
     * - so households went bankrupt with the car still in the drive, thirteen
     * times for every one that sold it. The whole point of the asset is that it
     * is there to be sold BEFORE the crash, and a test that only fires in the
     * month the money actually runs out cannot do that.
     */
    public static final double CAR_SALE_HORIZON_MONTHS = CREDIT_LIMIT_MONTHS;

    /**
     * What one cell would put up for sale this month, in whole cars.
     *
     * THE TEST IS THE MODEL'S OWN WORDS FOR TROUBLE. "Short of the shop" -
     * afterFixed below subsistence - is the same condition discharge() uses,
     * and it means the wage, after the rent and the fees and the interest, no
     * longer buys the food. A household there is living on its savings and its
     * credit line and has a countable number of months before both are gone.
     *
     * JERUS'S ORDERING SURVIVES, AND THIS IS WHERE IT LIVES: savings, then the
     * paper, then the shares, then credit, and the car after all of them. It is
     * in the second line rather than the first - the need is what half a year of
     * the gap comes to LESS everything saved and everything borrowable, so a
     * household that can ride it out on what it has offers nothing at all, and
     * only one that cannot offers anything.
     *
     * AND IT SELLS WHAT IT NEEDS, NOT WHAT IT HAS. The need valued at the FLOOR
     * - what a scrapper would pay - because a family deciding whether to put the
     * car up does not know what it will fetch and will not bet the half-year on
     * the optimistic answer. One car at the floor is many months of food, so a
     * cell a little short offers a FRACTION of its fleet: the share of its
     * households who cannot manage. A city does not dump its cars on one bad
     * month, which it would if this offered the lot.
     *
     * A PURE NUMBER, TWICE OVER: money over a price in money, and a share of a
     * fleet. Neither moves when the currency does.
     */
    private double offerOf(int i, double floorPrice) {
        Household c = cells[i];
        if (c.isEmpty() || !(c.cars > 0) || !(floorPrice > 0)) return 0;
        double gap = c.subsistence - Math.max(0, c.afterFixed);
        if (gap <= 0) return 0;
        double need = CAR_SALE_HORIZON_MONTHS * gap
                - Math.max(0, c.savings) - c.lendableRoom(c.disposable);
        if (need <= 0) return 0;
        // Whole cars, for the reason the note above wantOf() gives: a quantity
        // crossing from the money world into the physical one crosses at a
        // grain coarser than the dust.
        return Math.floor(Math.min(c.cars, need / floorPrice) * c.households);
    }

    /* =====================================================================
       GROCERIES AT A PRICE, AND FOOD ASSISTANCE (0.7.43)

       The project's spec-inflation.md 2.6 and 2.9. The grocer used to be
       handed `want` in money - subsistence and most of what was left over,
       the wealth term included - so the city asked for fourteen to seventeen
       times the baskets it could eat, and the shelf's price answered a head
       count capped by the shops' coverage rather than anybody's money. A
       household now asks for what it eats, at a price:

           q(p) = min( need x min(1, (p_sat / p) ^ GROCERY_ELASTICITY),
                       foodMoney / p )

       a basket a head at most (Engel's law by construction: the richer
       shelf is Consumption's composition, not a second stomach), all of it
       up to the satiation price - Retail's SATIATION_MULTIPLE over its floor
       - and a little less above it, and never more than its money buys. The
       city's demand is the cells' sum, and it falls as the price rises, so
       there is one price at which it meets what the shops can hand over
       (Retail.sellOwnPriced()).

       FOOD ASSISTANCE is the treasury's voucher toward a household's
       groceries (TaxPolicy.getFoodAssistance(), 0 by default): the dial's
       share of its baskets at the shelf price, for a household whose baskets
       would take more than FOOD_ASSISTANCE_MEANS_SHARE of what it has after
       its fixed bills and its investment income (smoothed over a year since
       0.7.45, MEANS_INCOME_MONTHS). It is added to the money
       the household bids with, and paid only on the baskets it actually got
       - into its savings at the till, by the treasury in the same month
       (Game, TreasuryLine.FOOD_ASSISTANCE).
       ===================================================================== */

    /**
     * A household is eligible for food assistance when a basket a head would
     * take more than this share of what it has after its fixed bills and its
     * investment income over the year: half. Targets those priced out first (spec star 8),
     * and takes in everybody with nothing after their fixed bills - the
     * unemployed off EI, the orphans, students without grant cover.
     */
    public static final double FOOD_ASSISTANCE_MEANS_SHARE = .5;

    /**
     * Months the means test's investment income is smoothed over, as an
     * exponential average - a twelfth of the gap a month, the year
     * Expectations smooths inflation over (0.7.45; the UI spec's B16). A
     * coupon or a dividend lands in one month, and a test that read that
     * month alone took a whole row in and out of assistance: the unemployed
     * of the 2,400-month research city at a half dial were 11,203-14,172
     * eligible, then none for seven months, then 13,691 again - $3.2M a month
     * paid, then $3k, then $3.2M. Read only by the test: the plan's own
     * reading of the month's income is untouched, and at a dial of 0 nothing
     * reads it at all.
     */
    public static final int MEANS_INCOME_MONTHS = 12;

    /** The price a full basket is still wanted at, in today's money: told by Retail at its sale and by Game where the households plan (Retail.getSatiationPrice()). */
    private double satiationPrice;

    /** The food assistance dial, 0 to 1: the share of an eligible household's baskets the treasury's voucher covers. Told by Game where the households plan. */
    private double foodAssistance;

    /** What the treasury paid toward the households' groceries at the last sale, and the baskets that bought. */
    private double lastFoodAssistancePaid, lastFedByAssistance;

    public void setSatiationPrice(double price) { if (price > 0 && Double.isFinite(price)) satiationPrice = price; }
    public double getSatiationPrice() { return satiationPrice; }

    public void setFoodAssistance(double share) {
        foodAssistance = Double.isFinite(share) ? Math.max(0, Math.min(1, share)) : 0;
    }
    public double getFoodAssistance() { return foodAssistance; }

    /** What the treasury paid toward the groceries at the last sale: every voucher, up to the baskets got at the price charged. Game pays it. */
    public double getFoodAssistancePaid() { return lastFoodAssistancePaid; }

    /** ...and the baskets that bought, at the price charged. */
    public double getFedByAssistance() { return lastFedByAssistance; }

    /** Restore the voucher payment and the baskets it bought at the last sale. */
    void restoreFoodAssistance(double paid, double baskets) {
        lastFoodAssistancePaid = paid;
        lastFedByAssistance = baskets;
    }

    /**
     * What one of these households would buy at this price, in baskets: the
     * curve in the banner. Nothing for an empty cell, a household that needs
     * nothing, or no price.
     */
    public double groceryDemandOf(Household c, double price) {
        if (!(c.households > 0) || !(price > 0) || !(c.need > 0)) return 0;
        double appetite = satiationPrice > 0
                ? Math.min(1, Math.pow(satiationPrice / price,
                        ham.citybuildersim.sectors.Retail.GROCERY_ELASTICITY))
                : 1;
        return Math.min(c.need * appetite, Math.max(0, c.foodMoney) / price);
    }

    /** What the city's households would buy at this price, in baskets: every cell's demand times its households. Falls as the price rises. */
    public double groceriesWanted(double price) {
        double total = 0;
        for (Household c : cells) total += groceryDemandOf(c, price) * c.households;
        return total;
    }

    /** The baskets the city's households need, one a head: what the demand is a share of. */
    public double groceriesNeeded() {
        double total = 0;
        for (Household c : cells) if (c.households > 0) total += c.need * c.households;
        return total;
    }

    /**
     * Hands out the baskets the shops sold, and pays the vouchers on them.
     *
     * THE POOREST ARE PRICED OUT FIRST. Each cell gets its demand at the
     * ALLOCATION price, scaled so the cells add up to what was sold: at the
     * clearing price when the shelf charged less than it (a shortage), so the
     * households whose money runs out first are the ones who go without -
     * which is what a price does and a queue does not - and at the price
     * charged otherwise. Every basket is paid for at the price charged.
     *
     * @param sold     baskets the shops handed over
     * @param pAlloc   the price the shortage is shared out at: the larger of
     *                 the clearing price and the price charged
     * @param pCharged what a basket cost at the till
     */
    public void allocateGroceries(double sold, double pAlloc, double pCharged) {
        lastFoodAssistancePaid = 0;
        lastFedByAssistance = 0;
        double total = groceriesWanted(pAlloc);
        double scale = total > 0 && sold > 0 ? sold / total : 0;
        for (Household c : cells) {
            c.groceriesGot = groceryDemandOf(c, pAlloc) * scale;
            c.groceriesAsked = groceryDemandOf(c, pCharged);
            c.groceriesNeed = c.households > 0 ? c.need : 0;
            c.assistance = 0;
            if (!(c.voucher > 0) || !(c.groceriesGot > 0) || !(pCharged > 0)) continue;
            double aid = Math.min(c.voucher, c.groceriesGot * pCharged);
            c.assistance = aid;
            c.savings += aid;
            lastFoodAssistancePaid += aid * c.households;
            lastFedByAssistance += aid / pCharged * c.households;
        }
    }

    /**
     * The voucher one of these households holds at this shelf price: the
     * dial's share of its baskets at the price, when they would take more
     * than FOOD_ASSISTANCE_MEANS_SHARE of what it has after its fixed bills
     * and its investment income; nothing otherwise, or at a dial of 0.
     */
    public double foodAssistanceFor(Household c, double price) {
        return foodAssistanceFor(c, price, foodAssistance);
    }

    /** ...at a dial of the caller's: the Policy tab's preview (PolicyPreview.foodAssistanceAt()). */
    double foodAssistanceFor(Household c, double price, double share) {
        if (!(share > 0) || c.isEmpty() || !(price > 0)) return 0;
        double basket = c.baskets() * price;
        // The investment income smoothed over the year, not the month's (0.7.45, MEANS_INCOME_MONTHS).
        double means = c.afterFixed + Math.max(0, c.meansIncome);
        if (basket <= FOOD_ASSISTANCE_MEANS_SHARE * means) return 0;
        return share * basket;
    }

    /**
     * What the vouchers would have paid at the last sale at another dial: each
     * eligible household's voucher at that share, up to the baskets it got at
     * the price - the same rule allocateGroceries() pays by, against the
     * baskets of the sale that has happened. A preview, not a forecast: a
     * voucher bids, so the baskets would have moved too.
     */
    public double foodAssistanceAt(double share, double price) {
        double total = 0;
        for (Household c : cells) {
            double voucher = foodAssistanceFor(c, price, share);
            if (voucher > 0) total += Math.min(voucher, c.groceriesGot * price) * c.households;
        }
        return total;
    }

    /** Households whose baskets would take more than FOOD_ASSISTANCE_MEANS_SHARE of their means at this price: who a voucher would go to. */
    public double householdsEligibleForFoodAssistance(double price) {
        double total = 0;
        for (Household c : cells) if (foodAssistanceFor(c, price, 1) > 0) total += c.households;
        return total;
    }

    /** What the treasury paid toward each row's groceries at the last sale, row by row: the cells that were paid, summed. The household books' line. */
    public double[] foodAssistanceByRow() {
        double[] out = new double[ROWS];
        for (Household c : cells) out[c.row()] += c.assistance * c.households;
        return out;
    }

    /* ----------------- who goes without, read for the screens (0.7.45) -----------------
       Pure reads of the last sale's positions, which add up to the city's
       own figures: the rows' baskets to what Retail sold, the rows' vouchers
       to what the treasury paid. */

    /** The baskets one row of households needed at the last sale, asked for at the price, and got; its households, those a voucher would go to at a price, and those a voucher was paid to. */
    public record GroceryRow(int row, double need, double asked, double got,
                             double households, double eligible, double aided) {
        /** Baskets got per basket needed: 1 is fed. */
        public double gotShare()   { return need > 0 ? got / need : 1; }
        /** Baskets asked for at the price per basket needed: under 1 is priced out. */
        public double askedShare() { return need > 0 ? asked / need : 1; }
    }

    /** Every row's groceries at the last sale, with who a voucher would go to at this price (ROWS order). */
    public GroceryRow[] groceriesByRow(double price) {
        double[] need = new double[ROWS], asked = new double[ROWS], got = new double[ROWS];
        double[] households = new double[ROWS], eligible = new double[ROWS], aided = new double[ROWS];
        for (Household c : cells) {
            if (!(c.households > 0)) continue;
            int r = c.row();
            need[r] += c.groceriesNeed * c.households;
            asked[r] += c.groceriesAsked * c.households;
            got[r] += c.groceriesGot * c.households;
            households[r] += c.households;
            if (foodAssistanceFor(c, price, 1) > 0) eligible[r] += c.households;
            if (c.assistance > 0) aided[r] += c.households;
        }
        GroceryRow[] out = new GroceryRow[ROWS];
        for (int r = 0; r < ROWS; r++) out[r] = new GroceryRow(r, need[r], asked[r], got[r], households[r], eligible[r], aided[r]);
        return out;
    }

    /** The households a voucher was paid to at the last sale. */
    public double getHouseholdsAssisted() {
        double total = 0;
        for (Household c : cells) if (c.assistance > 0) total += c.households;
        return total;
    }

    /** The baskets the vouchers would have paid for at the last sale at another dial: foodAssistanceAt() at the price, in baskets. */
    public double foodAssistanceBasketsAt(double share, double price) {
        return price > 0 ? foodAssistanceAt(share, price) / price : 0;
    }

    /* =====================================================================
       THE LUXURY COUNTER (2026-09-17)

       The same three-step every household purchase in this file uses - ask
       what they want at a price, hand out what the seller had, take the money
       - and the third one written, after the shares and the cars. See
       LuxuryRetail for why the good exists at all.
       ===================================================================== */

    /**
     * What the city's households would buy at this price, in whole pieces.
     *
     * THE MONEY IS ADDED UP FIRST AND THE FLOOR HAPPENS ONCE, which is the
     * twenty-sixth sighting of the money-constant family and the subtlest one
     * yet. The first draft floored each CELL's budget over the price - sixty-
     * eight crossings from the money world into the physical one every month -
     * and DenominationCheck came apart 6e-05 at a time. The arithmetic is
     * scale-invariant and the floating point is not: (a/100)/(b/100) differs
     * from a/b in the last bit, and a floor turns a last-bit difference into a
     * whole piece whenever the quotient lands near an integer. Sixty-eight
     * chances a month for four thousand months is not a small number.
     *
     * One crossing for the whole city is the same construction
     * Retail.sellOwnPriced() uses on the grocery basket, and for the same
     * reason. The cells still get their share: takeLuxuries() splits what was
     * bought pro rata over the BUDGETS, which are money and stay money.
     */
    public double luxuriesWanted(double price) {
        if (!(price > 0)) return 0;
        return Math.floor(luxuryBudget() / price);
    }

    /** What the city's households would put over a counter, in money. */
    private double luxuryBudget() {
        double total = 0;
        for (Household c : cells) total += luxuryBudgetOf(c);
        return total;
    }

    /**
     * What one cell would buy, in whole pieces.
     *
     * THE GATES ARE THE CAR'S, LESS THE CAR'S CEILING. Not locked out, not
     * going short, able to hold anything at all, and money past the cushion -
     * a household that cannot buy its groceries this month is not buying a
     * watch this month either. What it does NOT have is a room-left term: a
     * fleet has a ceiling of one car per household and a collection has none,
     * which is the whole reason this good is here.
     */
    private double luxuryBudgetOf(Household c) {
        if (c.isEmpty() || !c.canInvest() || c.shutOut >= 1 || c.isGoingShort()) return 0;
        if (!(c.luxuryWant > 0)) return 0;
        double spare = (c.savings - spendingCushion(c)) * c.households;
        if (spare <= 0) return 0;
        return Math.min(c.luxuryWant * c.households, spare);
    }

    /**
     * Hands out the pieces the shops actually had, pro rata over who wanted
     * them, and takes the money out of savings.
     *
     * OUT OF SAVINGS AND NOT OFF THE INCOME STATEMENT, the same treatment the
     * shares and the cars get - except that unlike a car, a watch is not an
     * asset this model tracks. It is bought, the money is gone, and what the
     * household has instead is not written down anywhere. That is a deliberate
     * simplification and it is the honest one for a consumption good: the
     * point of buying it was to have spent the money.
     *
     * @return cash spent
     */
    public double takeLuxuries(double units, double price) {
        lastLuxuriesBought = 0;
        lastLuxurySpend = 0;
        if (!(units > 0) || !(price > 0)) return 0;

        double[] budget = new double[cells.length];
        double total = 0;
        for (int i = 0; i < cells.length; i++) {
            budget[i] = luxuryBudgetOf(cells[i]);
            total += budget[i];
        }
        if (total <= 0) return 0;

        // Pro rata over the BUDGETS. What each cell gets is its share of the
        // pieces the shops had, which is money over money and needs no floor
        // of its own - see luxuriesWanted().
        double spent = 0, bought = 0;
        for (int i = 0; i < cells.length; i++) {
            if (budget[i] <= 0) continue;
            Household c = cells[i];
            double got = units * (budget[i] / total) / c.households;
            double bill = got * price;
            c.savings = Math.max(0, c.savings - bill);
            spent += bill * c.households;
            bought += got * c.households;
        }
        lastLuxuriesBought = bought;
        lastLuxurySpend = spent;
        return spent;
    }

    /* =====================================================================
       THE TABLE (2026-09-18)

       The luxury counter's three-step, one sector later: ask what the city
       wants at a price, hand out what the kitchens could serve, take the
       money. What is different is the third line of it - see the hunger
       measure in advanceMonth(), where a meal counts as food.
       ===================================================================== */

    /**
     * What the city's households would eat out at this price, in whole meals.
     *
     * ONE FLOOR FOR THE CITY, for the reason written in full above
     * luxuriesWanted(): a floor on a ratio of two money quantities is the
     * money-constant family's quietest coat, and doing it per cell gives a
     * reform sixty-eight chances a month to turn a last-bit difference into a
     * whole meal.
     */
    public double mealsWanted(double price) {
        if (!(price > 0)) return 0;
        /*
         * MONEY FIRST, THEN APPETITE, AND ONE FLOOR OVER BOTH. What a city can
         * pay for divided by what a meal costs, capped at a third of the meals
         * its people eat at all - see MOST_MEALS_EATEN_OUT. The cap is struck
         * for the CITY rather than per cell, like the floor and for the same
         * reason: sixty-eight crossings from money into meals a month is
         * sixty-eight chances for a reform to move one of them.
         */
        double appetite = 0;
        for (Household c : cells) {
            appetite += c.people() * ham.citybuildersim.sectors.Restaurants.MEALS_A_PERSON_MONTH;
        }
        return Math.floor(Math.min(mealBudget() / price, appetite * MOST_MEALS_EATEN_OUT));
    }

    /** What the city's households would put on a table, in money. */
    private double mealBudget() {
        double total = 0;
        for (Household c : cells) total += mealBudgetOf(c);
        return total;
    }

    /**
     * What one cell would spend eating out.
     *
     * THE SAME GATES AS THE COUNTER, and the awkward one is deliberate: a
     * household that is `isGoingShort()` - that could not fund its own plan
     * this month - does not go out to dinner. It is tempting to argue the
     * opposite, that a household which could not get groceries is exactly the
     * one that would eat out, and in a city at the supply wall that is a real
     * story. It is not this one: `isGoingShort()` is about MONEY, not about
     * shelves, and a household short of money is short of it at a restaurant
     * too. The shelf story belongs in what the shops could deliver, and that
     * is measured elsewhere.
     */
    private double mealBudgetOf(Household c) {
        if (c.isEmpty() || !c.canInvest() || c.shutOut >= 1 || c.isGoingShort()) return 0;
        if (!(c.mealWant > 0)) return 0;
        double spare = (c.savings - spendingCushion(c)) * c.households;
        if (spare <= 0) return 0;
        return Math.min(c.mealWant * c.households, spare);
    }

    /**
     * Hands out the meals the kitchens actually served, pro rata over who
     * wanted them, takes the money out of savings and REMEMBERS THE MEALS.
     *
     * The remembering is what makes this different from the counter. A watch
     * is bought and gone; a dinner was eaten, and next month's hunger measure
     * has to know it - see advanceMonth(), and Household.mealsEaten for why it
     * is a month late and why that is the honest side of the boundary.
     *
     * @return cash spent
     */
    public double takeMeals(double meals, double price) {
        lastMealsBought = 0;
        lastMealSpend = 0;
        if (!(meals > 0) || !(price > 0)) return 0;

        double[] budget = new double[cells.length];
        double total = 0;
        for (int i = 0; i < cells.length; i++) {
            budget[i] = mealBudgetOf(cells[i]);
            total += budget[i];
        }
        if (total <= 0) return 0;

        double spent = 0, eaten = 0;
        for (int i = 0; i < cells.length; i++) {
            if (budget[i] <= 0) continue;
            Household c = cells[i];
            double got = meals * (budget[i] / total) / c.households;
            double bill = got * price;
            c.savings = Math.max(0, c.savings - bill);
            c.mealsEaten += got;
            spent += bill * c.households;
            eaten += got * c.households;
        }
        lastMealsBought = eaten;
        lastMealSpend = spent;
        return spent;
    }

    private double lastMealsBought, lastMealSpend, lastMealsEaten;

    /**
     * The month starts with no meals bought (FW6, 2026-10-25). takeMeals() clears them only when it is called, and the
     * counter's dine() returns before it when no kitchen is priced, wanted or served, so the price index's spend
     * (Game.indexSpends()) booked an older month's meals as this month's - and a city loaded, which holds none, booked 0.
     */
    public void clearMealsBought() {
        lastMealsBought = 0;
        lastMealSpend = 0;
    }

    /** Meals the city ate out in the month the hunger measure just read. */
    public double getMealsEaten() { return lastMealsEaten; }

    /** Meals the households ate out this month. */
    public double getMealsBought() { return lastMealsBought; }

    /** ...and what they paid for them. */
    public double getMealSpend() { return lastMealSpend; }

    private double lastLuxuriesBought, lastLuxurySpend;

    /** ...and none of the pieces (FW6, 2026-10-25): see clearMealsBought(), and the counter's shop(). */
    public void clearLuxuriesBought() {
        lastLuxuriesBought = 0;
        lastLuxurySpend = 0;
    }

    /** Pieces the households took this month. */
    public double getLuxuriesBought() { return lastLuxuriesBought; }

    /** ...and what they paid for them. */
    public double getLuxurySpend()    { return lastLuxurySpend; }

    /** What every household in the city would like to put over a counter this month. */
    public double getLuxuryWant() { return sum(c -> c.luxuryWant); }

    /** What the city's households would put up for sale at this floor. */
    public double carsOffered(double floorPrice) {
        double total = 0;
        for (int i = 0; i < cells.length; i++) total += offerOf(i, floorPrice);
        return total;
    }

    /**
     * Clears the month's second-hand market: strikes a price, moves the cars
     * that find a buyer, and pays the households that sold them.
     *
     * THE TWO-PASS SHAPE IS Motoring.month()'s OWN, and deliberately so. Demand
     * depends on the price and the price depends on demand, which is a circle
     * every market in this game has had to break: GoodsMarket strikes off an
     * intended demand and then sells at the struck price, and the new-car path
     * three lines below quotes, re-asks at the quote, and then draws. This does
     * the same - probe the middle of the band, strike, then ask again at what
     * was struck - so a reader who understands one understands all three.
     *
     * THE MONEY IS A TRANSFER AND THE AUDIT SHOULD SEE NOTHING. Buyers' savings
     * fall and sellers' rise by the same figure, both inside the household
     * pool; the only cash that crosses a boundary is what a buyer BORROWED,
     * which leaves the bank and is declared the way a new car's finance already
     * is. See Motoring.month().
     *
     * @param newPrice what a new car costs this month
     * @param ceiling  cars per household this city will own at all
     * @return cars that changed hands
     */
    public double clearUsedCars(double newPrice, double ceiling) {
        lastUsedOffered = 0;
        lastUsedTraded = 0;
        lastUsedSpend = 0;
        lastUsedFinanced = 0;
        lastUsedLoanFees = 0;
        lastUsedPrice = 0;
        lastUsedNewPrice = 0;
        // Only the sellers are written to below, so the rest have to be told
        // that this month they sold nothing.
        for (Household c : cells) c.carsSold = 0;
        if (!(newPrice > 0)) return 0;

        lastUsedNewPrice = newPrice;
        double lo = newPrice * USED_CAR_FLOOR, hi = newPrice * USED_CAR_CEILING;

        double[] offer = new double[cells.length];
        double supply = 0;
        for (int i = 0; i < cells.length; i++) {
            offer[i] = offerOf(i, lo);
            supply += offer[i];
        }
        lastUsedOffered = supply;
        if (supply <= 0) return 0;

        /*
         * THE POSITION, ON GoodsMarket.strike()'s OWN TERMS, special cases and
         * all. There is always supply here - the guard above saw to it - so the
         * no-makers branch cannot fire, and the one that matters is the other:
         * a city where everybody is selling and nobody is buying puts the
         * position at zero and the price at the floor. That is the crash.
         */
        double demand = carsWanted((lo + hi) / 2, ceiling);
        double position = demand <= 0 ? 0 : demand / (demand + supply);
        double price = lo + (hi - lo) * position;
        lastUsedPrice = price;

        double taken = Math.min(supply, carsWanted(price, ceiling));
        if (taken <= 0) return 0;

        /*
         * THE BUYERS FIRST, through the same takeCars() a new car goes through:
         * the same whole-car floor, the same cushion, the same deposit test,
         * and the same lender finding the difference. A used car is a car.
         */
        double spent = takeCars(taken, price, ceiling);
        double traded = lastCarsBought;
        if (!(traded > 0)) return 0;

        /*
         * ...AND THE SELLERS ARE PAID, pro rata over what each offered, into
         * savings - which is where a sale of anything a household owns lands.
         * It is the same treatment the shares get: turning a thing you own back
         * into money is a balance-sheet move and the month's income statement
         * does not see it.
         */
        double scale = traded / supply;
        for (int i = 0; i < cells.length; i++) {
            if (offer[i] <= 0) continue;
            Household c = cells[i];
            double sold = offer[i] * scale / c.households;
            c.cars = Math.max(0, c.cars - sold);
            c.savings += sold * price;
            c.carsSold = sold * c.households;
        }

        lastUsedTraded = traded;
        lastUsedSpend = spent;
        lastUsedFinanced = lastCarsFinanced;
        lastUsedLoanFees = lastCarLoanFees;
        return traded;
    }

    private double lastUsedOffered, lastUsedTraded, lastUsedSpend,
            lastUsedFinanced, lastUsedPrice, lastUsedNewPrice;

    /** Cars put up for sale this month, whether or not anybody took them. */
    public double getUsedCarsOffered() { return lastUsedOffered; }

    /** ...and the ones that found a buyer. */
    public double getUsedCarsTraded() { return lastUsedTraded; }

    /** What they went for. Zero in a month with no market at all. */
    public double getUsedCarPrice() { return lastUsedPrice; }

    /**
     * ...as a share of what a NEW one cost the month it was struck, which is
     * the only honest denominator and is between USED_CAR_FLOOR and
     * USED_CAR_CEILING by construction.
     *
     * A READER WHO DIVIDES BY TODAY'S SHOWROOM PRICE GETS A LIE, and it was
     * printed once: the playtest read the CARS market AFTER motoring had
     * finished with it, the new price had moved underneath, and the summary
     * announced a used car going for 74% of a new one against a ceiling of 70%.
     * The band was never breached; the division was.
     */
    public double getUsedCarShare() {
        return lastUsedNewPrice > 0 ? lastUsedPrice / lastUsedNewPrice : 0;
    }

    /** What the buyers paid, all in. */
    public double getUsedCarSpend() { return lastUsedSpend; }

    /**
     * ...and what of that a lender advanced, which the bank has to be told
     * about in the same month. See Motoring.month().
     */
    public double getUsedCarsFinanced() { return lastUsedFinanced; }

    /** ...and the bank's fee on that, added to what the buyers owe (0.7.7). */
    public double getUsedCarLoanFees() { return lastUsedLoanFees; }
    private double lastUsedLoanFees;

    private double lastCarsBought;
    private double lastCarsFinanced;

    /** Cars the households actually took this month. See takeCars(). */
    public double getCarsBought() { return lastCarsBought; }

    /**
     * ...and what of that a lender advanced, which the bank has to be told
     * about in the same month or the money audit sees a pool fall for no
     * reason. See Motoring.month().
     */
    public double getCarsFinanced() { return lastCarsFinanced; }

    /** ...and the bank's fee on it, added to what the buyers owe rather than paid (0.7.7). The bank books it with the lending - see Motoring.month(). */
    public double getCarLoanFees() { return lastCarLoanFees; }
    private double lastCarLoanFees;


    /* =====================================================================
       THE MARKET

       Where a household's shares can be sold and bought. Set by Game once
       the exchange exists; null in a fixture with no market, in which case
       the waterfall goes from savings straight to credit as it did before.
       ===================================================================== */

    private Exchange exchange;
    private Equity register;
    private Bank bank;
    private Household.Liquidity liquidity;

    public void setMarket(Exchange exchange, Equity register, Bank bank) {
        this.exchange = exchange;
        this.register = register;
        this.bank = bank;
        rebuildLiquidity();
    }

    /**
     * The waterfall's two sales, in one object: the city's paper to the bank's
     * desk first (0.7.1), then shares on the exchange. Null with neither, in
     * which case the waterfall goes from savings to credit as it always did.
     */
    private void rebuildLiquidity() {
        boolean shares = exchange != null && register != null && bank != null;
        if (!shares && paperDesk == null && bondMarket == null) { liquidity = null; return; }
        liquidity = new Household.Liquidity() {
            @Override public double sell(Household cell, double needPer) {
                return shares ? exchange.sellForHousehold(register, bank, HouseholdBalance.this, cell, needPer) : 0;
            }
            @Override public double sellPaper(Household cell, double needPer) {
                return sellPaperToDesk(cell, needPer);
            }
            @Override public double sellBonds(Household cell, double needPer) {
                return bondMarket == null ? 0 : bondMarket.sellForCell(cell, needPer, cell.rate);
            }
        };
    }

    /**
     * The cells, for the exchange and the bond market to post their orders
     * from (0.7.12 round 2: each household type is its own participant).
     * The array itself, in the census order the saves name them in; a market
     * reads and settles against them, and adds or removes none.
     */
    Household[] cellsForMarket() { return cells; }

    /** A split or consolidation: every household's count of the company by the factor. */
    public void splitShares(int company, double k) {
        if (!(k > 0) || k == 1) return;
        for (Household c : cells) { c.shares[company] *= k; c.taxShares[company] *= k; }
        lastSharesTakenAway[company] *= k;
    }

    /** What the households' shares are worth at the exchange's price - the last trade on each book, or fair value before one. */
    public double marketValueOfShares() {
        if (exchange == null || register == null) return 0;
        return exchange.marketValueOfHouseholds(register, this);
    }

    /** What the households raised this month selling shares to cover the shop. */
    public double totalSold() {
        double total = 0;
        for (Household c : cells) total += c.sold * c.households;
        return total;
    }

    /* =====================================================================
       THE WORLD'S PAPER

       The households' savings follow the sectors' rule (OutwardInvestment):
       money at a counter paying nothing, while the world pays two percent,
       buys the world's paper, and comes home when the bank pays better or
       the household needs it. The same dials, deliberately - one rule for
       idle money, wherever it sits.

       WHY, measured: the exchange returned the sectors' hoard to the
       households - $16-28bn of dividends and buybacks a run - and the
       households kept it at the bank, so the surplus the sectors had been
       recycling abroad sat at home, and the currency did what it does with a
       surplus nobody recycles: eight seeds went from 10% off parity to 31%
       past it, exports halved, unemployment 11% -> 18%. The money changed
       hands and lost its door. This is the door.
       ===================================================================== */

    /* =====================================================================
       THE ROUNDING FLOOR, AND WHY IT IS SEEDED (2026-09-16)

       A household move smaller than a trillionth of a dollar is the
       arithmetic's own dust, and moving it writes a line into the balance of
       payments for nothing. So it is swept to zero - and it was swept at a
       FIXED 1e-12, which makes it a money constant that a currency reform
       never reseeded. That is the FOURTH of these the project has found, after
       Equity.FOUNDING_PRICE, Exchange.MIN_FAIR and OutwardInvestment.MIN_MOVE,
       whose note describes this exact symptom - and this is the sector rule's
       own twin, on the households, written the day the households were given
       the same door and given a bare literal instead of the seeded field
       sitting twenty lines away in OutwardInvestment.

       WHAT IT WOULD COST, and an honest note about how it was found. After a
       hundred-to-one reform every amount is a hundred times smaller, so a
       household move the plain city makes is swept away in the reformed one:
       that cell's savings and its dollars abroad differ from then on. THIS IS
       NOT WHAT BROKE DenominationCheck ON 2026-09-16 - it was found while
       chasing that, seeded, and the divergence did not move by a digit. The
       cause was the cancellation dust in moveStock() above. It is fixed here
       anyway because it is unambiguously the same bug as the seeded field
       twenty lines away in OutwardInvestment, and leaving a known-wrong
       constant in because today's harness cannot see it is how the other four
       survived as long as they did.

       THE DOLLAR FLOOR BELOW IS NOT THIS BUG. `abroad` is in dollars and a
       reform does not move dollars - see Household.redenominate(), whose note
       says so - so 1e-15 there is scale-invariant and stays a literal.
       ===================================================================== */
    public static final double MIN_MOVE = PriceLevel.atFounding(1e-12);

    /** The founding-money floor in the current unit. See MIN_MOVE. */
    private double minMove = MIN_MOVE;

    /** Re-seeds the floor at a given unit. See Denomination. */
    public void seedConstants(double unit) {
        minMove = MIN_MOVE / (unit > 0 ? unit : 1);
    }

    /**
     * WHETHER A CELL OWES ANYTHING, READ AT THE SAME FLOOR (0.7.12 round 6).
     *
     * Three doors ask it - money abroad (investAbroad()), the city's paper
     * and the businesses' bonds (mayBuyPaper()), and a share offer
     * (subscribe()) - and each asked `c.debt <= 0`: zero, which is a money
     * threshold like any other and the one a residue lands either side of.
     * Round 5 found a retired cell owing 8.8e-17 of a dollar in
     * DenominationCheck's reformed city from month 131 and nothing in the
     * plain one; barred from the bonds in one twin only, it moved the cells'
     * bond weights and the two cities parted. Jerus, 2026-09-25: "Make both
     * scale with the currency, the way the tree's other money thresholds do."
     * So a debt no larger than the rounding floor above - MIN_MOVE of a
     * founding dollar, seeded with the unit - is the arithmetic's dust and
     * not a debt, at every denomination.
     */
    boolean owes(Household c) { return c.debt > minMove; }

    /** Share whose cash may buy investments: cards/exclusion belong to their holders, not every neighbour (HC1). */
    public double debtFreeShare(Household c) {
        // A raw indebted fixture without a supplied holder distribution is
        // conservatively ineligible; this does not invent or convert holders.
        if (owes(c) && !(c.revolving > 0)) return 0;
        return Math.max(0, Math.min(1, 1 - (owes(c) ? c.revolving : 0) - c.shutOut));
    }

    /** Local currency per dollar, this month: what the paper abroad is worth here. Set by Game before the strike. */
    private double localPerUsd = ForeignAccounts.OPENING_RATE;

    public void setExchangeRate(double localPerUsd) {
        if (localPerUsd > 0) this.localPerUsd = localPerUsd;
    }

    public double getExchangeRate() { return localPerUsd; }

    /** Dollars the households that left this month took with them. Nothing crosses the border. */
    private double lastAbroadTakenAway;

    /** The existing foreign coupon is paid home; the USD principal stays abroad. */
    static double foreignCouponUsd(double dollars, double worldRate) { return dollars * Math.max(0, worldRate) / 12; }

    /**
     * Every household decides where to keep its idle money: what is past the
     * cushion goes abroad towards the target share, a little a month; what
     * is abroad comes home when the target falls. HC1 uses the debt-free,
     * unexcluded share's cash budget, and none while going short. The coupon is paid home; the
     * USD principal stays abroad. Called once a month, after the shares have traded and before
     * the audit strikes.
     *
     * @param depositRate what the bank pays savers, annual
     * @param worldRate   what the world pays, annual
     * @param rate        local currency per dollar, this month
     */
    public void investAbroad(double depositRate, double worldRate, double rate) {
        if (!(rate > 0)) return;
        localPerUsd = rate;
        double spread = Math.max(0, worldRate - Math.max(0, depositRate));
        double targetShare = Math.min(OutwardInvestment.MAX_SHARE, spread * OutwardInvestment.APPETITE);
        for (Household c : cells) {
            if (c.isEmpty()) continue;

            /* =============================================================
               THE COUPON IS PAID HOME, NOT ROLLED (2026-09-17)

               Jerus, on being shown where the money went: "pay it home as
               income."

               WHAT ROLLING IT COST, measured over one four-thousand-month run.
               Cumulative foreign coupons came to $2,649bn against $584bn of
               every wage the city ever paid - four and a half times the entire
               wage bill, twenty times the dividends, and seven times everything
               ever spent in the shops. It overtook wages around month 2,400 and
               ran away afterwards. Household net worth, which sat at a
               textbook-perfect 45 months of GDP at month 480, was at 5,072 by
               month 3,840 and still climbing. Past about two centuries the city
               stopped being an economy and became a rentier fund with a town
               attached.

               THE ENGINE WAS THIS LINE. Households hold about 79% of their
               wealth abroad at the world's 2%, and the coupon was added to the
               pile where it was earned. That is wealth compounding at 1.58% a
               year MECHANICALLY - independent of the city, of the player, of
               whether anybody works. Over 333 years, 193 times, which is
               exactly the curve that was measured.

               AND PAYING IT HOME DOES NOT ON ITS OWN STOP THE COMPOUNDING, so
               this is honest about what it is: the coupon lands in savings,
               savings past the cushion go abroad again at OUT_SPEED, and the
               same loop turns a little slower. What it BUYS is that the money
               is now somewhere a household can spend it, somewhere the
               statement shows it, and somewhere the plan can see it. It is the
               change the other two need to exist. A coupon is income, not a
               bigger bond.
               ============================================================= */
            double earnedUsd = foreignCouponUsd(c.abroad, worldRate);
            c.foreignInterest = earnedUsd * rate;
            c.savings += c.foreignInterest;
            c.investmentIncome += c.foreignInterest;

            // A prisoner's money is held where it is. See PrisonerHousehold.
            if (!c.canInvest()) continue;

            double held = c.abroad * rate;
            double freeShare = debtFreeShare(c);
            boolean eligible = freeShare > 0 && !c.isGoingShort();

            double cushion = cushion(c);
            double spare = c.savings - cushion;
            double target = eligible && spare + held > 0 ? (spare + held) * targetShare * freeShare : 0;
            double gap = target - held;
            double move;
            if (gap > 0) {
                move = Math.min(gap * OutwardInvestment.OUT_SPEED, Math.max(0, spare));
            } else {
                move = Math.max(gap * OutwardInvestment.HOME_SPEED, -held);
            }
            if (Math.abs(move) < minMove) continue;
            c.savings -= move;
            c.abroad += move / rate;
            if (c.abroad < 1e-15) c.abroad = 0;
            if (move > 0) c.sentAbroad += move; else c.broughtHome += -move;

        }
    }

    /** Dollars every household holds abroad. */
    public double totalAbroadUsd() {
        double total = 0;
        for (Household c : cells) total += c.abroad * c.households;
        return total;
    }

    /** ...worth this much at home, at the month's rate. */
    public double totalAbroadValue() { return totalAbroadUsd() * localPerUsd; }

    /** Sent abroad this month, all households, local money. For MoneyAudit. */
    public double getSentAbroad() {
        double total = 0;
        for (Household c : cells) total += c.sentAbroad * c.households;
        return total;
    }

    /** Brought home this month - to keep to the target or to eat - all households, local money. For MoneyAudit. */
    public double getBroughtHome() {
        double total = 0;
        for (Household c : cells) total += c.broughtHome * c.households;
        return total;
    }

    /** What the world paid the households this month, rolled abroad. For MoneyAudit, twice. */
    public double getForeignInterest() {
        double total = 0;
        for (Household c : cells) total += c.foreignInterest * c.households;
        return total;
    }

    /** Dollars that left with the households that left this month. */
    public double getAbroadTakenAway() { return lastAbroadTakenAway; }

    /* =====================================================================
       THE CITY'S PAPER, AT HOME (0.7.1)

       Jerus, on who holds the city's bonds: "yes households should be able to
       hold." The fourth thing a household keeps its money in, beside the
       bank balance, the shares and the dollars abroad - and the one that
       makes the city's borrowing a bond market rather than a loan from its
       own bank.

       AT ISSUE. The treasury sells between two presses and the paper settles
       at the next month; the households take their share there, before the
       bank pays (Game, THE HOUSEHOLDS TAKE THEIR SHARE). How much: a share of
       the issue rising with the spread between the paper's yield and what the
       bank pays savers - the shape investAbroad() gives the world's paper,
       with its own two dials below - and only what each cell's savings past
       the cushion can pay, pro rata. The COMMERCIAL BANK IS THE RESIDUAL
       BUYER, at the quoted yield, as it always was. (Since CD2 the rule is
       the households' BID at the auction, at the yield that clears it
       (Auction.householdsAt(), D32), they are allotted what they bid, and
       the settle collects what they can pay of that allotment: Game.)

       ON THE WAY BACK. The bank's desk buys it back at the month's market
       value - one ratio, the households' book at the curve over its face
       (setPaperRatio()), plain, no half-spread: the desk earns or loses the
       difference against what its book carries the paper at, which is its
       spread. Three callers: the waterfall, where a household short of money
       sells its paper BEFORE its shares (paper is the nearer thing to cash);
       the portfolio choice, where a spread that has gone - the paper yielding
       no more than the bank pays - sends it home at OutwardInvestment's
       HOME_SPEED, the pace the dollars come home at; and a household leaving
       the city, which sells on the way out rather than carrying the city's
       paper off to wherever it went. And since 0.7.15 the central bank,
       whose holdings dial reaches past what the bank holds: what the bank
       cannot sell it, the households do, pro rata across the cells at the
       curve's market value, by the path a buyback takes
       (creditPaperBuyback()).

       THE SUM OF EVERY CELL'S PAPER IS DebtManager.householdPrincipal(),
       exactly: every one of these moves the cells and the paper by the same
       face, and HoldersCheck and LongPlaytest assert it.
       ===================================================================== */

    /** The share of an issue the households take, per unit of spread between its yield and the deposit rate: 20 - a fifth of an issue for each point. The city's auction bids it at its own clearing yield (Auction.householdsAt(), D32); the businesses' bonds at theirs (BondMarket). */
    public static final double HOUSEHOLD_PAPER_APPETITE = 20;

    /** ...and, for a BUSINESS issue, never more than this share of one: half, because a bond market with no bank in it is no longer the bank's market (BondMarket). The city's own paper has no such cap since CD2 (D32): the households bid by their rule at the auction's yield, out of savings past the cushion, up to the issue, and since ASH4-A one issue of the city's takes at most Auction.MAX_SPARE_IN_ONE_ISSUE of that spare, in money; a business's bond has no such cap. */
    public static final double MAX_HOUSEHOLD_PAPER_SHARE = .5;

    /**
     * Where the households' paper is sold, for what, and what it does to the
     * paper on the other side. Game's desk books the bank's end and takes the
     * face off every piece of paper's household share pro rata.
     */
    public interface PaperDesk {
        /** The desk buys face / heldBefore of the opening household book for this much cash. */
        void buy(double face, double cash, double heldBefore);
    }

    private PaperDesk paperDesk;

    /** The desk as set, for a harness that watches what it buys (BondPremiumCheck section 3). */
    PaperDesk paperDesk() { return paperDesk; }

    public void setPaperDesk(PaperDesk desk) {
        this.paperDesk = desk;
        rebuildLiquidity();
    }

    /**
     * What a dollar of face of the households' paper is worth this month: the
     * households' book at the curve over its face (DebtManager
     * .householdBookRatio()), struck once a month by Game before the
     * households' strike and SAVED, because the plan reads it and the load
     * path must re-strike the plan the live path struck. 1 - at face - with
     * nothing held and on an old save.
     */
    private double paperRatio = 1;

    public void setPaperRatio(double ratio) {
        paperRatio = Double.isFinite(ratio) && ratio > 0 ? ratio : 1;
    }

    public double getPaperRatio() { return paperRatio; }

    /**
     * The month's spend factor (0.7.3): what share of its spending above
     * subsistence every household plans, struck by Game once a month on the
     * real deposit rate (Game.spendFactor()) before the households plan -
     * see the banner AND WHAT IT SPENDS ANSWERS THE REAL RATE. NOT saved:
     * the load path strikes it again from the deposit rate and the price
     * index the save restores. 1 - the plan as it was - for a caller that
     * hands nothing.
     */
    private double spendFactor = 1;

    public void setSpendFactor(double factor) {
        spendFactor = Double.isFinite(factor) && factor > 0 ? factor : 1;
    }

    /** The factor the last plan was struck at. */
    public double getSpendFactor() { return spendFactor; }

    /** Every cell's paper, at face - DebtManager.householdPrincipal() from the other side. */
    public double totalPaper() { return sum(Household::totalPaper); }

    /** ...at this month's market value. The neighbour of marketValueOfShares() and totalAbroadValue(). */
    public double marketValueOfPaper() { return totalPaper() * paperRatio; }

    /** Sold to the desk this month, all households, in cash. */
    public double totalPaperSold() {
        double total = 0;
        for (Household c : cells) total += c.paperSold * c.households;
        return total;
    }

    /** Coupons and principal the city paid the households on their paper this month. */
    public double totalPaperIncome() {
        double total = 0;
        for (Household c : cells) total += c.paperIncome * c.households;
        return total;
    }

    private boolean mayBuyPaper(Household c) {
        return !c.isEmpty() && c.canInvest() && debtFreeShare(c) > 0 && !c.isGoingShort();
    }

    private double spareFor(Household c) {
        return Math.max(0, c.savings - cushion(c)) * debtFreeShare(c);
    }

    /** What every eligible household could put into paper: savings past the cushion, in total. */
    public double spareForPaper() {
        double total = 0;
        for (Household c : cells) if (mayBuyPaper(c)) total += spareFor(c) * c.households;
        return total;
    }

    /**
     * The households buy at issue: this much cash in total, from each eligible
     * cell pro rata to what is past its cushion, for this much face per dollar.
     *
     * @return the cash paid, which is what the bank does not have to pay
     */
    public double buyAtIssue(double cash, double facePerCash) {
        if (!(cash > 0) || !(facePerCash > 0)) return 0;
        double spare = spareForPaper();
        if (spare <= 0) return 0;
        double take = Math.min(cash, spare);
        double paid = 0;
        for (Household c : cells) {
            if (!mayBuyPaper(c)) continue;
            double share = spareFor(c) * c.households;
            if (share <= 0) continue;
            double each = take * share / spare / c.households;
            c.savings -= each;
            c.paper += each * facePerCash;
            paid += each * c.households;
        }
        return paid;
    }

    /** Pro rata to the paper held: what a dollar of face in the households' book is spread as, cell by cell. */
    private double paperWeight(Household c, double total) {
        return total > 0 && c.households > 0 ? c.paper * c.households / total : 0;
    }

    /** A coupon on the households' share, into savings and the month's investment income, pro rata to the paper. Untaxed, as the foreign coupon is. */
    public void creditPaperCoupon(double total) {
        if (!(total > 0)) return;
        double held = totalPaper();
        if (held <= 0) return;
        for (Household c : cells) {
            double w = paperWeight(c, held);
            if (w <= 0) continue;
            double each = total * w / c.households;
            c.savings += each;
            c.investmentIncome += each;
            c.paperIncome += each;
        }
    }

    /** Principal on their share, into savings with the paper down by the same, pro rata. */
    public void creditPaperPrincipal(double face) {
        if (!(face > 0)) return;
        double held = totalPaper();
        if (held <= 0) return;
        for (Household c : cells) {
            double w = paperWeight(c, held);
            if (w <= 0) continue;
            double each = face * w / c.households;
            c.paper = Debt.moved(c.paper, -each);
            c.savings += each;
            c.paperIncome += each;
        }
    }

    /**
     * A bond bought back: this much of their face off the paper, this much of
     * the price into savings, pro rata. Since 0.7.15 also the central bank's
     * purchase of their term paper once the bank has none left to sell it
     * (Game.buyPaperFromHouseholds()): a sale of theirs, pro rata across the
     * cells, at the curve's market value - the same move, so there is one.
     */
    public void creditPaperBuyback(double face, double price) {
        double held = totalPaper();
        if (held <= 0 || !(face > 0)) return;
        for (Household c : cells) {
            double w = paperWeight(c, held);
            if (w <= 0) continue;
            c.paper = Debt.moved(c.paper, -face * w / c.households);
            c.savings += Math.max(0, price) * w / c.households;
        }
    }

    /** One cell sells to the desk for up to needPer a household. @return cash raised, per household */
    private double sellPaperToDesk(Household c, double needPer) {
        if (paperDesk == null || !(needPer > 0) || c.paper <= 0 || c.isEmpty()) return 0;
        double cashPer = Math.min(needPer, c.paper * paperRatio);
        double facePer = Math.min(c.paper, cashPer / paperRatio);
        cashPer = facePer * paperRatio;
        double heldBefore = totalPaper();
        c.paper -= facePer;
        paperDesk.buy(facePer * c.households, cashPer * c.households, heldBefore);
        return cashPer;
    }

    /**
     * THE SPREAD HAS GONE: when the households' paper yields no more than the
     * bank pays savers, the target for it is nothing, and they sell a little a
     * month - HOME_SPEED of it, the pace the dollars abroad come home at -
     * into savings. A prisoner's money stays where it is. While the spread
     * lasts they hold what they bought; they buy only at issue.
     *
     * @return cash raised
     */
    public double sellPaperForSpread(double bookYield, double depositRate) {
        if (paperDesk == null || bookYield > Math.max(0, depositRate)) return 0;
        double raised = 0, faceSold = 0, heldBefore = totalPaper();
        for (Household c : cells) {
            if (c.isEmpty() || !c.canInvest() || c.paper <= 0) continue;
            double facePer = c.paper * OutwardInvestment.HOME_SPEED;
            if (facePer * paperRatio < minMove) continue;
            double cashPer = facePer * paperRatio;
            c.paper -= facePer;
            c.savings += cashPer;
            c.paperSold += cashPer;
            faceSold += facePer * c.households;
            raised += cashPer * c.households;
        }
        if (faceSold > 0) paperDesk.buy(faceSold, raised, heldBefore);
        return raised;
    }

    /* =====================================================================
       THE BUSINESSES' BONDS, AT HOME (0.7.12)

       The fifth thing a household keeps its money in, and SINCE ROUND 2 THE
       CELL'S OWN (Jerus: "Each household type trades"): every cell holds each
       bond itself, per household (Household.bondFace), and the market's
       record of the households' face in a bond (CorporateBond.households) is
       always the sum of the cells'. What a cell buys at issue is paid out of
       its own savings past the cushion; on the order book it posts its own
       bids and asks (BondMarket, THE PARTICIPANTS); and a coupon, a principal
       and a default land on what each cell itself holds. Round 1 kept one
       pool with a claim per cell on it; an old save's pool is handed to the
       cells by those claims when it loads (claimPooledBonds()).
       ===================================================================== */

    private BondMarket bondMarket;

    public void setBondMarket(BondMarket market) {
        this.bondMarket = market;
        rebuildLiquidity();
    }

    /**
     * What a dollar of face of the households' bonds is worth this month:
     * every cell's holdings at the bonds' value over their face, struck by the
     * market at its step and SAVED, because the plan reads it and the load
     * path must re-strike the plan the live path struck. 1 with nothing held.
     */
    private double bondRatio = 1;

    public void setBondRatio(double ratio) {
        bondRatio = Double.isFinite(ratio) && ratio > 0 ? ratio : 1;
    }

    public double getBondRatio() { return bondRatio; }

    /** The face that left the city this month with its holders, every bond together. */
    private double lastBondsTakenAway;
    public double getBondsTakenAway() { return lastBondsTakenAway; }

    /** Every cell's bonds, at face: the households' face in every bond. */
    public double totalBonds() { return sum(Household::totalBonds); }

    /** ...at this month's value. */
    public double marketValueOfBonds() { return totalBonds() * bondRatio; }

    /** Sold this month, in cash, and the coupons and principal received. */
    public double totalBondsSold() {
        double total = 0;
        for (Household c : cells) total += c.bondsSold * c.households;
        return total;
    }

    public double totalBondIncome() {
        double total = 0;
        for (Household c : cells) total += c.bondIncome * c.households;
        return total;
    }

    /** One row's bonds, per household of the row. */
    public double getBonds(int row) { return perHousehold(row, Household::bonds); }

    /** Every cell's face in one bond, together. */
    public double bondFaceHeld(int id) {
        double t = 0;
        for (Household c : cells) t += c.bondFace(id) * c.households;
        return t;
    }

    /** The cell with this key, or null - from an index built once, because the markets ask on every fill. */
    public Household cellByKey(String key) {
        if (cellIndex == null) {
            cellIndex = new java.util.HashMap<>();
            for (Household c : cells) cellIndex.put(c.key(), c);
        }
        return key == null ? null : cellIndex.get(key);
    }
    private java.util.Map<String, Household> cellIndex;

    /** The cell for a full bond order name. Census and restore change the same cells in place. */
    Household cellByBondParticipant(String who) {
        return bondCellIndex.get(who);
    }

    /** What every eligible household could put into bonds: savings past the cushion - the city's paper's rule. */
    public double bondSpare() { return spareForPaper(); }

    /** ...one cell's, every household of it: nothing for a cell that may not buy (the city's paper's eligibility). */
    public double bondSpare(Household c) { return mayBuyPaper(c) ? spareFor(c) * c.households : 0; }

    /**
     * A new issue's households' part, at issue: this much cash out of every
     * eligible cell's savings past its cushion, pro rata, for this much face
     * of the bond, which each cell holds in the same proportion.
     *
     * @return the cash paid - `cash`, unless the households have less
     */
    public double payForBonds(int id, double cash, double face) {
        if (!(cash > 0) || !(face > 0)) return 0;
        double spare = spareForPaper();
        if (spare <= 0) return 0;
        double take = Math.min(cash, spare);
        double facePerCash = face / cash;
        double paid = 0;
        for (Household c : cells) {
            if (!mayBuyPaper(c)) continue;
            double share = spareFor(c) * c.households;
            if (share <= 0) continue;
            double each = take * share / spare / c.households;
            c.savings -= each;
            c.putBondFace(id, c.bondFace(id) + each * facePerCash);
            c.recountBonds();
            paid += each * c.households;
        }
        return paid;
    }

    /**
     * THE MONTH'S COUPONS, to the cells that held the bonds at the record
     * date (BondMarket.strikeCoupons()): into savings and the month's
     * investment income. A cell the census emptied since holds nothing to be
     * paid in: its coupons are spread over the cells that are left, by
     * households, as a folded cell's stocks are. Untaxed, as the city's
     * paper's coupon is.
     *
     * @return what the cells were credited in all: the shares that reached a cell, the
     *         orphaned part too when a live cell took it, 0 for the part nobody took (HL1)
     */
    public double creditBondCoupons(java.util.Map<String, Double> dueByCell) {
        if (dueByCell == null || dueByCell.isEmpty()) return 0;
        double credited = 0;
        double orphaned = 0;
        for (java.util.Map.Entry<String, Double> e : dueByCell.entrySet()) {
            double v = e.getValue() == null ? 0 : e.getValue();
            if (!(v > 0)) continue;
            Household c = cellByKey(e.getKey());
            if (c == null || !(c.households > 0)) { orphaned += v; continue; }
            double each = v / c.households;
            c.savings += each;
            c.investmentIncome += each;
            c.bondIncome += each;
            credited += v;
        }
        if (orphaned > 0) {
            double live = 0;
            for (Household c : cells) if (!c.isEmpty()) live += c.households;
            if (live <= 0) return credited;
            for (Household c : cells) {
                if (c.isEmpty()) continue;
                double each = orphaned / live;
                c.savings += each;
                c.investmentIncome += each;
                c.bondIncome += each;
            }
            credited += orphaned;
        }
        return credited;
    }

    /** One bond's principal at maturity: every cell paid its own face of it, into savings, and the bond gone from it. @return what the cells were paid in all */
    public double creditBondPrincipal(int id) {
        double paid = 0;
        for (Household c : cells) {
            double each = c.bondFace(id);
            if (!(each > 0)) continue;
            c.putBondFace(id, 0);
            c.recountBonds();
            c.savings += each;
            c.bondIncome += each;
            paid += each * c.households;
        }
        return paid;
    }

    /**
     * A default on one issuer's bonds together: every cell's face of each down
     * to this share, and its total recounted once - a slice writes an issuer's
     * bonds down every month it is past the curve's floor, and a recount per
     * bond per cell was a quarter of the playtest's time. No cash moves.
     */
    public void writeDownBonds(java.util.Collection<Integer> ids, double keep) {
        double k = Math.max(0, Math.min(1, keep));
        for (Household c : cells) {
            if (c.bondFace.isEmpty()) continue;
            boolean touched = false;
            for (int id : ids) {
                double f = c.bondFace(id);
                if (!(f > 0)) continue;
                c.putBondFace(id, f * k);
                touched = true;
            }
            if (touched) c.recountBonds();
        }
    }

    /** A default on one bond: every cell's face of it down to this share. No cash moves. @return the face the cells lost */
    public double writeDownBonds(int id, double keep) {
        double lost = 0;
        double k = Math.max(0, Math.min(1, keep));
        for (Household c : cells) {
            double f = c.bondFace(id);
            if (!(f > 0)) continue;
            c.putBondFace(id, f * k);
            c.recountBonds();
            lost += f * (1 - k) * c.households;
        }
        return lost;
    }

    /* ---- the cells' bonds in a save, by the cell's name ---- */

    /** Every cell's bonds, per household, by the cell's key and the bond's id: the save's (0.7.12 round 2). */
    public java.util.Map<String, java.util.Map<String, Double>> bondsByCellToSave() {
        java.util.Map<String, java.util.Map<String, Double>> out = new java.util.LinkedHashMap<>();
        for (Household c : cells) {
            if (c.bondFace.isEmpty()) continue;
            java.util.Map<String, Double> m = new java.util.LinkedHashMap<>();
            for (java.util.Map.Entry<Integer, Double> e : c.bondFace.entrySet()) m.put(String.valueOf(e.getKey()), e.getValue());
            out.put(c.key(), m);
        }
        return out;
    }

    /**
     * ...back, by name: a cell this build does not have is dropped, as the
     * cell arrays' rule is, and a bond id that does not parse is skipped.
     * Every cell's total is recounted from what came back.
     */
    public void restoreBondsByCell(java.util.Map<String, java.util.Map<String, Double>> saved) {
        for (Household c : cells) c.bondFace.clear();
        if (saved != null) {
            for (java.util.Map.Entry<String, java.util.Map<String, Double>> e : saved.entrySet()) {
                Household c = cellByKey(e.getKey());
                if (c == null || e.getValue() == null) continue;
                for (java.util.Map.Entry<String, Double> f : e.getValue().entrySet()) {
                    try {
                        double v = f.getValue() == null ? 0 : f.getValue();
                        if (v > 0) c.bondFace.put(Integer.parseInt(f.getKey()), v);
                    } catch (NumberFormatException ignored) { }
                }
            }
        }
        for (Household c : cells) c.recountBonds();
    }

    /**
     * A SAVE FROM ROUND 1 held the households' bonds as one pool, each cell
     * with a claim on it at face (Household.bonds): the pool is handed to the
     * cells by those claims - every bond's households' face split across the
     * cells in proportion to each cell's claim - so a cell holds a share of
     * every bond that its claim was a share of the pool. Nothing moves in
     * money; each cell's total is what its claim was.
     *
     * @param poolById the households' face in each bond, by its id
     */
    public void claimPooledBonds(java.util.Map<Integer, Double> poolById) {
        double claims = 0;
        for (Household c : cells) claims += Math.max(0, c.bonds) * c.households;
        for (Household c : cells) c.bondFace.clear();
        if (poolById == null || !(claims > 0)) { for (Household c : cells) c.recountBonds(); return; }
        for (Household c : cells) {
            double claim = Math.max(0, c.bonds);
            if (!(claim > 0) || c.households <= 0) continue;
            for (java.util.Map.Entry<Integer, Double> e : poolById.entrySet()) {
                double pool = e.getValue() == null ? 0 : e.getValue();
                if (pool > 0) c.bondFace.put(e.getKey(), pool * claim / claims);
            }
        }
        for (Household c : cells) c.recountBonds();
    }

    /* ------------------------ the people outside the families ------------------------ */

    /** Out-of-work households that lost their home this month. Unemployment moves them. */
    public double getEvicted() { return lastEvicted; }

    /** Student loans drawn this month, all students - the treasury's money out. */
    public double totalStudentBorrowed() { return sum(c -> c.studentBorrowed * c.households); }

    /** ...and repaid by graduates, the treasury's money back: principal, which is what the journal's line carries. */
    public double totalStudentRepaid()   { return sum(c -> c.studentRepaid * c.households); }

    /** ...and the interest the graduates paid on top of it this month: the treasury's revenue. See setStudentLoanRate(). */
    public double totalStudentInterest() { return sum(c -> c.studentInterest * c.households); }

    /** What a month's interest would come to at an annual rate, on the balances that are charged it - for a screen previewing a rate. */
    public double studentInterestAt(double annualRate) {
        return sum(c -> c.studentInterestAt(annualRate) * c.households);
    }

    /** What every household owes the treasury in student loans. */
    public double totalStudentDebt()     { return sum(Household::totalStudentDebt); }

    /** ...and the part of it that is in repayment: the graduates' balances, which the rate is charged on. */
    public double totalGraduateDebt() {
        return sum(c -> c instanceof WorkingHousehold ? c.totalStudentDebt() : 0);
    }

    /** Student loans that left the city with graduates who left. The treasury's loss. */
    public double getStudentDebtTakenAway() { return lastStudentDebtTakenAway; }

    /**
     * THE GRADUATES LEAVE THE STUDENT BODY WITH THEIR LOANS.
     *
     * followThePeople() moves money on the NET change in each cell, which is
     * right for a family whose child turned thirteen and wrong for a college.
     * A college that takes in forty a month and lets forty out has a student
     * body that never changes size, so on the net rule nothing ever left it:
     * measured on OutsideCheck's college city, 7,530 lent over fifteen years
     * and 1 repaid, because the loans never reached a household that repays.
     *
     * So the loans take the GROSS flow: each month the ones who finished carry
     * their share of the students' loans to the working families, who repay a
     * 114th a month, and the census moves only what is left - the loans of
     * the students who stayed - on the net change as before.
     *
     * @param people who finished a course, and so left the students cell,
     *               since the census it was struck against. Used once, by the
     *               next advanceMonth().
     */
    public void setGraduates(double people) { graduating = Math.max(0, people); }

    /** Students who left the student body with what they carried, at the last month's census. */
    public double getLastGraduated() { return lastGraduated; }

    /** The students who finished and wait for the next census to carry their loans (setGraduates()). */
    public double getGraduating() { return graduating; }

    /**
     * ...AND BOTH ACROSS A SAVE (0.7.63). The month sets the first at its
     * demographics and the next month's census reads it, so every save is
     * taken holding one, and the load left it at nothing: the graduates'
     * loans stayed with the students for the first month back and the
     * working families repaid that much less - 0.93% of Jerus's repayments
     * and interest, his treasury 7,447 units short a month after a reload
     * (batch L; the second is the record the census leaves, for the screens).
     */
    public double[] graduatesToSave() { return new double[] { graduating, lastGraduated }; }

    /** ...and back; null, a save from before 0.7.63, leaves both at nothing, as every load until then did. */
    public void restoreGraduates(double[] saved) {
        if (saved == null || saved.length < 2) return;
        graduating = Math.max(0, saved[0]);
        lastGraduated = Math.max(0, saved[1]);
    }

    /* ------------------------- what the bank is owed ------------------------- */

    /** Written off this month, which is the bank's loss. */
    public double getWrittenOff()      { return lastWrittenOff; }

    /** What the month's bankrupt households' savings repaid the bank with, before the rest was written off (HL1): already in totalRepaid(). */
    public double getSeizedAtBankruptcy() { return lastSeized; }

    /** Savings that left the city with the households that left. Not a loss to anybody here. */
    public double getTakenAway()       { return lastTakenAway; }

    /** What the month's newcomers brought as their opening buffer (OPENING_BUFFER_MONTHS): money from abroad into the savings. */
    public double getArrivedWith()     { return lastArrivedWith; }

    /** Bills the sellers booked in full and the households could not fund, this month, summed over the households (HL1; since HL2 in getUnpaidSales()). */
    public double getUnfunded()          { return lastUnfunded; }

    /** ...the part of it past each cell's shopping (HL2): the bills, not the groceries, a cell could not fund. */
    public double getUnfundedBeyondShopping() { return lastUnfundedBeyondShopping; }

    /** ...the part of it on one bill (HL2, REV-HL2), summed over the households: what that bill's seller was not paid this month. */
    public double getUnpaid(Unpaid part)     { return lastUnpaid[part.ordinal()]; }

    /** ...the row fees' part on one row (the care, tuition, fares and fuel a row is billed, Game.syncHouseholdAccounts()). */
    public double getUnpaidRowFees(int row)  { return row >= 0 && row < ROWS ? lastUnpaidRowFees[row] : 0; }

    /** ...the card interest the cells could not fund, this month, summed over the households: kept on the cards' balance, the bank lending it (REV-HL2 r2). */
    public double getCardInterestKept()  { return lastCardInterestKept; }

    /** ...the student instalments the cells could not fund, this month, summed over the households: back on the loans as arrears (REV-HL2 r2). */
    public double getInstalmentKept()    { return lastInstalmentKept; }

    /** The card interest and the student instalments the month's cells could not fund and still owe (REV-HL2 r2). Reset with the month, scaled, not saved. */
    private double lastCardInterestKept, lastInstalmentKept;

    /**
     * Lays a settled cell's unfunded hole on the bills it netted (HL2, REV-HL2; REV-HL2 r2), its shopping first, and adds the parts to the
     * month's, per household as settle() was handed them or struck them; the part that stays owed comes off the cell's unfunded.
     *
     * THE SHOPPING FIRST. settle() charges the fixed bills to the income first (afterFixed) and funds only the gap past them, so a cell
     * whose income covered its rent paid its rent: what it could not fund is the shopping, and only a take-home short of the fixed bills
     * themselves leaves one of those unpaid. The pro-rata spread of the first build booked part of every hole as unpaid rent (30%) and
     * gave the shops 42-46% where the first build had measured 57-64% of the hole inside the shopping, so landlords, the city and the
     * bank wrote off bills that had been paid. Reality is settle()'s: a family in distress pays the rent and the power and goes without
     * at the shops (the UK's "priority debts", the heat-or-eat studies, settle()'s "the household went without").
     *
     * PAST IT, PRO RATA over the fixed bills: the rent and the board, the row's fees, the bank's account fee, the bays, the power, the
     * card's interest and the student loan's interest and instalment, which settle() charged together. A hole deeper than all of them is
     * PAST_THE_BILLS.
     *
     * ...AND TWO OF THEM STAY OWED. A lender does not forgive a missed payment: the card's interest goes on the card's balance, the
     * student instalment back on the loan as arrears (Household.keepOwed()), so neither is a write-off nor an unpaid sale. Owed, not
     * gone without, both come off the cell's unfunded (REV-HL2 r3): isCutOff() and the eviction read what the cell went without. The
     * student loan's interest is given up, as before: the treasury books what it was paid.
     */
    private void spreadUnfunded(Household c, double shopping, double rent, double board, double rowFees, double accountFee, double parking, double power) {
        double hole = Math.max(0, c.unfunded);
        if (!(hole > 0)) return;
        double hh = c.households;
        double toShops = Math.min(hole, Math.max(0, shopping));
        lastUnpaid[Unpaid.SHOPPING.ordinal()] += toShops * hh;
        double past = hole - toShops;
        if (!(past > 0)) return;
        double[] bill = new double[Unpaid.values().length];
        bill[Unpaid.RENT.ordinal()] = Math.max(0, rent);
        bill[Unpaid.BOARD.ordinal()] = Math.max(0, board);
        bill[Unpaid.ROW_FEES.ordinal()] = Math.max(0, rowFees);
        bill[Unpaid.ACCOUNT_FEE.ordinal()] = Math.max(0, accountFee);
        bill[Unpaid.PARKING.ordinal()] = Math.max(0, parking);
        bill[Unpaid.POWER.ordinal()] = Math.max(0, power);
        bill[Unpaid.STUDENT_INTEREST.ordinal()] = Math.max(0, c.studentInterest());
        double cardInterest = Math.max(0, c.interest()), instalment = Math.max(0, c.studentRepaid());
        double bills = cardInterest + instalment;
        for (double b : bill) bills += b;
        double share = bills > 0 ? Math.min(1, past / bills) : 0;
        for (int k = 0; k < bill.length; k++) lastUnpaid[k] += bill[k] * share * hh;
        lastUnpaid[Unpaid.PAST_THE_BILLS.ordinal()] += Math.max(0, past - bills) * hh;
        lastUnpaidRowFees[c.row()] += bill[Unpaid.ROW_FEES.ordinal()] * share * hh;
        if (treatmentOnEi > 0 && c == unemployed(UnemployedHousehold.Status.ON_EI)) {
            unpaidTreatmentOnEi = treatmentOnEi * share;
        }
        double interestKept = cardInterest * share, instalmentKept = instalment * share;
        c.keepOwed(interestKept, instalmentKept);
        c.unfunded = Math.max(0, c.unfunded - interestKept - instalmentKept);
        lastCardInterestKept += interestKept * hh;
        lastInstalmentKept += instalmentKept * hh;
    }

    /**
     * What the month's settlement found nobody paid of what the sellers booked as sold to the households (HL2, call 1): the bills a
     * household could not fund, the shopping no settled cell was there to pay, and the fees of a row with nobody left in it to
     * charge (getFeesToNobody()). A sale nobody paid for was never a sale:
     * Game.routeUnpaid() gives each bill's share (getUnpaid()) back to its own seller, the sectors' by a credit note
     * (Sector.bookUnpaidSales()), the city's out of its cash, the bank's, the utility's and the student loans' booked paid only.
     */
    public double getUnpaidSales()       { return lastUnfunded + lastUnsettledShopping + lastFeesToNobody; }

    /** The fees of the month's rows with no household left in them to charge, given back to their sellers in getUnpaidSales() (REV-HL2's dry run). */
    public double getFeesToNobody()      { return lastFeesToNobody; }

    /** Income the month's rows were handed with no positive recipient weight (HL1 reconciliation). */
    public double getUnsettledIncome()   { return lastUnsettledIncome; }

    /** Fees the month's rows were billed that no settled cell was charged (HL1: an open fault, named for HL2). */
    public double getUnsettledFees()     { return lastUnsettledFees; }

    /** Shopping the month's rows were billed for that no settled cell paid (HL1; since HL2 in getUnpaidSales()). */
    public double getUnsettledShopping() { return lastUnsettledShopping; }

    /** Rent booked without a positive household recipient (HL1 reconciliation). */
    public double getUnsettledRent()     { return lastUnsettledRent; }

    /** RES4: the parking the month's settled cells were billed: Real Estate's bays let plus the common accounts' receipts. */
    public double getLastParkingBilled() { return lastParkingBilled; }

    /** RES4: the month's parking bill put back from a save (REV-RES4); a save without it reads 0, as does a figure that is not finite or is negative. */
    public void restoreParkingBilled(double saved) { lastParkingBilled = Double.isFinite(saved) && saved > 0 ? saved : 0; }

    /** PW8: the power the month's settled cells were billed for their homes: the utility's revenue from the households. */
    public double getLastPowerBilled() { return lastPowerBilled; }

    /** PW8: ...and what one row's cells were billed of it (0 for a row that is not one). */
    public double getLastPowerByRow(int row) { return row >= 0 && row < lastPowerByRow.length ? lastPowerByRow[row] : 0; }

    /** PW8: the month's power bill put back from a save; a save without it reads 0, as does a figure that is not finite or is negative. */
    public void restorePowerBilled(double saved) { lastPowerBilled = Double.isFinite(saved) && saved > 0 ? saved : 0; }

    /**
     * ...what of it the utility was paid (HL2, REV-HL2): the bill less the unfunded share of it (getUnpaid(POWER)), which the cells could
     * not fund and the utility writes off as its own, so it books the rest (Game's utility billing, MoneyAudit's "+ utilities HomePower").
     */
    public double getLastPowerPaid() { return lastPowerBilled - lastUnpaid[Unpaid.POWER.ordinal()]; }

    /** ...and the unpaid share a save carries (HL2, REV-HL2), for the load path's billing to book the paid part; a save from before has none. */
    public void restorePowerUnpaid(double saved) { lastUnpaid[Unpaid.POWER.ordinal()] = Double.isFinite(saved) && saved > 0 ? Math.min(saved, lastPowerBilled) : 0; }

    /** PW8: the month's power bill by the row put back from a save; a save without it (null), or a figure that is not finite or is negative, reads 0. */
    public void restorePowerByRow(double[] saved) {
        for (int r = 0; r < lastPowerByRow.length; r++)
            lastPowerByRow[r] = saved != null && r < saved.length && Double.isFinite(saved[r]) && saved[r] > 0 ? saved[r] : 0;
    }

    /** PW8: one cell's non-lost homes its households live in, as the home class and the count of them (per household times the cell's households). */
    public record HeldHome(String cell, HousingInventory.Key home, double homes) { }

    /**
     * The homes the households hold and live in, cell by cell and class by class (PW8): what HomePower draws the owners' power on. A lost
     * home is the estate's or the lender's, which nobody lives in, and is not here; an insured class and an uninsured one are two entries.
     */
    public java.util.List<HeldHome> homesLivedIn() {
        java.util.List<HeldHome> out = new java.util.ArrayList<>();
        for (Household c : cells) {
            if (!(c.households > 0) || c.homes.isEmpty()) continue;
            for (java.util.Map.Entry<Household.HomeKey, Household.HomePosition> e : c.homes.entrySet()) {
                Household.HomeKey k = e.getKey();
                double homes = e.getValue().homes * c.households;
                if (k.lost() || !(homes > 0)) continue;
                out.add(new HeldHome(c.key(), new HousingInventory.Key(k.recipe(), k.dwelling()), homes));
            }
        }
        return out;
    }

    /** Households discharged this month, and the share of them leaving the city. */
    public double getBankrupt(int row) { return sumRow(row, Household::bankrupt); }
    public double getLeavingCity()     { return sum(c -> c.bankruptcyLeaving * c.households); }

    /** The actual source families, rather than a city-wide average household size. */
    public record BankruptcyDepartures(double[] ages, double[] stages) {
        public double people() { return java.util.Arrays.stream(ages).sum(); }
    }

    /** Bound one source-preserving departure plan to the people still alive this month. */
    public BankruptcyDepartures prepareBankruptcyDepartures(PopulationCohorts cohorts) {
        double[] ages = new double[AgeBand.values().length], stages = new double[AdultStage.values().length];
        for (Household c : cells) {
            double count = c.bankruptcyLeaving * c.households;
            if (!(count > 0)) continue;
            if (c.shape() != null) {
                for (AgeBand a : AgeBand.values()) ages[a.ordinal()] += count * c.shape().membersOf(a);
                ages[AgeBand.CHILD.ordinal()] += count * Math.max(0, c.headcount() - c.shape().size());
            } else {
                ages[AgeBand.ADULT.ordinal()] += count * c.grownUps();
                ages[AgeBand.CHILD.ordinal()] += count * Math.max(0, c.headcount() - c.grownUps());
            }
            double adults = count * (c.shape() == null ? c.grownUps() : c.shape().membersOf(AgeBand.ADULT));
            if (c instanceof WorkingHousehold w) stages[w.stage().ordinal()] += adults;
            else for (AdultStage s : AdultStage.values()) stages[s.ordinal()] += adults
                    * (cohorts.get(AgeBand.ADULT) > 0 ? cohorts.get(s) / cohorts.get(AgeBand.ADULT) : 0);
        }
        double keep = 1;
        for (AgeBand a : AgeBand.values()) if (ages[a.ordinal()] > 0)
            keep = Math.min(keep, cohorts.get(a) / ages[a.ordinal()]);
        for (AdultStage s : AdultStage.values()) if (stages[s.ordinal()] > 0)
            keep = Math.min(keep, cohorts.get(s) / stages[s.ordinal()]);
        keep = Math.max(0, Math.min(1, keep));
        for (Household c : cells) { c.bankruptcyLeaving *= keep; c.bankruptcyCash *= keep; }
        for (int i = 0; i < ages.length; i++) ages[i] *= keep;
        for (int i = 0; i < stages.length; i++) stages[i] *= keep;
        return new BankruptcyDepartures(ages, stages);
    }

    /** Migration may cap total departures; apply that same cap to every source and its cash. */
    public BankruptcyDepartures limitBankruptcyDepartures(BankruptcyDepartures plan, double admitted) {
        double keep = plan.people() > 0 ? Math.max(0, Math.min(1, admitted / plan.people())) : 1;
        if (keep == 1) return plan;
        for (Household c : cells) { c.bankruptcyLeaving *= keep; c.bankruptcyCash *= keep; }
        double[] ages = plan.ages().clone(), stages = plan.stages().clone();
        for (int i = 0; i < ages.length; i++) ages[i] *= keep;
        for (int i = 0; i < stages.length; i++) stages[i] *= keep;
        return new BankruptcyDepartures(ages, stages);
    }

    /** True when any cell of the row the bank has stopped lending to is still locked out. */
    public boolean isLockedOut(int row){ return getLockout(row) > 0; }

    /** Legacy row indicator: a shut-out share exists; the actual position is Household.shutOut(). */
    public int getLockout(int row) {
        int longest = 0;
        for (Household c : cells) {
            if (c.row() == row && !c.isEmpty()) longest = Math.max(longest, c.lockout());
        }
        return longest;
    }

    /** Everything the households owe the bank. */
    public double bookOwed() { return totalDebt(); }

    /** What the households owe on their home mortgages (HO1) of one kind, insured or not: every cell's position balance times its households, over the kinds whose HomeKey says so (a lost home's debt has no insurer). */
    public double homeMortgageBalance(boolean insured) {
        return sum(c -> {
            double t = 0;
            for (java.util.Map.Entry<Household.HomeKey, Household.HomePosition> e : c.homePositions().entrySet())
                if (e.getKey().covered() == insured) t += e.getValue().balance;
            return t * c.households();
        });
    }

    /** ...the part of the uninsured owed on homes that are gone: a debt no property secures, whatever the loan was (HomeKey.lost). */
    public double lostHomeBalance() {
        return sum(c -> {
            double t = 0;
            for (java.util.Map.Entry<Household.HomeKey, Household.HomePosition> e : c.homePositions().entrySet())
                if (e.getKey().lost()) t += e.getValue().balance;
            return t * c.households();
        });
    }

    /** What the households owe on the loans of one contract kind (LP1), the HomeKey's insured flag, lost homes' debts included: a loan stays on its contract's side when its home is destroyed, as the packages sold on it do. */
    public double homeLoanBalance(boolean insured) {
        return sum(c -> {
            double t = 0;
            for (java.util.Map.Entry<Household.HomeKey, Household.HomePosition> e : c.homePositions().entrySet())
                if (e.getKey().insured() == insured) t += e.getValue().balance;
            return t * c.households();
        });
    }

    /**
     * What the bank holds of what is owed on lost homes of one contract kind (LP1): each lost position's balance less what the packages own of its loans on each contract
     * (its dollars first lent there times what one owes times the contract's sold share, soldShares indexed from homeContracts().first(insured)), the late principal
     * (the bank's advance, never sold) left whole, each position floored at nothing.
     */
    public double heldLostBalance(boolean insured, double[] soldShares) {
        int first = homeContracts.first(insured);
        double[] owes = homeContracts.owes(insured);
        return sum(c -> {
            double t = 0;
            for (java.util.Map.Entry<Household.HomeKey, Household.HomePosition> e : c.homePositions().entrySet()) {
                if (!e.getKey().lost() || e.getKey().insured() != insured) continue;
                Household.HomePosition p = e.getValue();
                double sold = 0;
                if (p.lent != null)
                    for (int j = 0; j < p.lent.length; j++) {
                        int at = p.from + j - first;
                        if (p.lent[j] != 0 && at >= 0 && at < owes.length && at < soldShares.length) sold += p.lent[j] * p.unit * owes[at] * soldShares[at];
                    }
                t += Math.max(0, p.balance - sold);
            }
            return t * c.households();
        });
    }

    /**
     * The city's dollars first lent on each live contract of one kind (LP1), indexed from homeContracts().first(insured): every cell's
     * positions of the kind (the HomeKey's insured flag, the contract's own kind) times the cell's households, as homeMortgageBalance()
     * counts them. The sum of each times what a dollar first lent owes (homeContracts().owes), plus the principal that fell due unpaid
     * (HomePosition.latePrincipal), is homeMortgageBalance(insured), less the debt on homes that are lost, which it counts as uninsured.
     */
    public double[] lentByContract(boolean insured) {
        int first = homeContracts.first(insured), n = homeContracts.of(insured).size();
        double[] out = new double[n];
        for (Household c : cells) {
            double households = c.households();
            if (!(households > 0)) continue;
            for (java.util.Map.Entry<Household.HomeKey, Household.HomePosition> e : c.homePositions().entrySet()) {
                if (e.getKey().insured() != insured) continue;
                Household.HomePosition p = e.getValue();
                if (p.lent == null) continue;
                for (int j = 0; j < p.lent.length; j++) {
                    int at = p.from + j - first;
                    if (p.lent[j] != 0 && at >= 0 && at < n) out[at] += p.lent[j] * p.unit * households;
                }
            }
        }
        return out;
    }

    /**
     * The census alone (HS1): the month's flows used up, the pool, the fold -
     * no month settled and nobody arriving with a buffer, so a harness reads
     * what the people carried to the cent (HouseholdFlowCheck). The records
     * followThePeople() adds to are cleared first, as advanceMonth() clears
     * them; the rest of the month's are left as they stood.
     */
    void censusOnly(ToDoubleBiFunction<FamilyStructure, PayTier> census) {
        if (census == null) return;
        lastWrittenOff = 0;
        lastTakenAway = 0;
        lastArrivedWith = 0;
        java.util.Arrays.fill(lastFlowHouseholds, 0);
        java.util.Arrays.fill(lastFlowSavings, 0);
        lastEstateRepaid = 0;
        lastEstateWrittenOff = 0;
        lastEstatePassed = 0;
        beginTaxMonth();
        startDepartures();
        lastPoolSavings = 0;
        lastAbroadTakenAway = 0;
        java.util.Arrays.fill(lastSharesTakenAway, 0);
        Plan plan = planFlows(census, true);
        double[] fresh = takeCensus(census, plan.after);
        followThePeople(fresh, new double[cells.length], plan);
    }

    /**
     * The plan alone, without settling a month.
     *
     * FOR THE LOAD PATH, and it is not a nicety. Savings and debt are saved;
     * the plan is a flow and is not, so a reloaded city had lastPlanned all
     * zeros - which meant HouseholdAccounts.updateByTier() fell back to
     * splitting the shopping by HEADCOUNT for exactly one month, the tiers'
     * books came out different from the live city's, and everything downstream
     * of them differed with it. Caught by SaveFileCheck to the cent once rent
     * started depending on the household mix. The seventh time this codebase
     * has been bitten by rebuilding a flow instead of re-striking it.
     *
     * Calling advanceMonth() here instead would settle a month that has already
     * been settled - a second draw on the same savings - and would move the
     * stock with a census the save was not struck against.
     */
    public void planOnly(ToDoubleBiFunction<FamilyStructure, PayTier> census,
                         double[] rowDisposable, double rentPerHousehold,
                         double[] rowFees, double foodPricePerHead, double riskFreeAnnual) {

        rowDisposable = padRows(rowDisposable);
        rowFees = padRows(rowFees);
        if (census == null || rowDisposable == null || rowDisposable.length != ROWS) {
            return;
        }

        double[] fresh = takeCensus(census);
        double[] payShare = new double[cells.length], ei = new double[cells.length];
        double[] disposablePer = splitIncome(census, fresh, rowDisposable, payShare, ei);
        double[] feesPer = splitByPeople(fresh, rowFees);
        assignTreatment(fresh, feesPer, null, treatmentOnEi);

        // Restore the same positive owners and positions the monthly settlement used.
        for (int i = 0; i < cells.length; i++) cells[i].households = fresh[i];
        foldEmptyCells();

        plannedSpend = 0;
        // ...the board as the settled month struck it, saved (RES3): a host's income and a boarder's rent line.
        BoardStrike boarded = boardStruck.get();
        for (int i = 0; i < cells.length; i++) {
            Household c = cells[i];
            if (!(c.households > 0)) { c.clearWorking(); continue; }
            c.rentShare = Math.max(0, rentShares.applyAsDouble(c));
            c.studentLoanRate = studentLoanRate;
            stampCredit(c);
            double rent = rentBill(c,rentPerHousehold) + boarded.out(c);
            double account = accountFeeFor(c, c.households), parking = parkingBill(c), power = powerBill(c);
            c.restrike(disposablePer[i] + boarded.in(c), rent, feesPer[i] + account + parking + power,
                    foodPricePerHead, riskFreeAnnual);
            c.allocation = new Household.Allocation(payShare[i], ei[i], rent, feesPer[i], account, parking, power, 0,
                    c.minimumPrincipal() + c.studentRepaid() + c.studentInterest());
            c.voucher = foodAssistanceFor(c, foodPricePerHead);
            plannedSpend += c.plan(localPerUsd, paperRatio, spendFactor, bondRatio) * c.households;
        }
    }

    /* ------------------------------- reading ------------------------------- */

    /** What the shops can sell next month, in money. The budget constraint itself. */
    public double getSpendingCapacity() { return plannedSpend; }

    /** What they would spend if money were no object - the demand behind the cap. */
    public double getWantedSpend() { return sum(Household::totalWant); }

    /** One basket a head, per household of the row: what going short is measured against. */
    public double getSubsistence(int row) { return perHousehold(row, Household::subsistence); }

    /**
     * The share of each row's groceries, for splitting what retail actually
     * sold back across the rows.
     *
     * This is what makes the tier table honest: the shops' takings are divided
     * by who could afford to shop, not by headcount, so a tier that cannot pay
     * shows up as buying less rather than as an unexplained deficit. By the
     * baskets each row was handed at the last sale since 0.7.43 - every basket
     * went at one price, so that is each row's share of the takings exactly;
     * by the plan until then.
     */
    public double[] plannedShare() {
        double[] out = new double[ROWS];
        double total = 0;
        for (Household c : cells) {
            double got = c.groceriesGot * c.households;
            out[c.row()] += got;
            total += got;
        }
        if (total > 0) for (int r = 0; r < ROWS; r++) out[r] /= total;
        else java.util.Arrays.fill(out, 0);
        return out;
    }

    /**
     * The hungry, on the census the month settles (PH1): each cell's people at
     * the last sale as they lived it, whichever cell they bought from, out of
     * the people it measured. Who came to the city since bought nothing at it,
     * and is in neither: no history is not "fed" (REV-MKR2, 2026-11-30: they
     * were in the denominator, and watered the share down). Counted from their
     * first sale.
     */
    private void countHunger() {
        for (Household c : cells) {
            if (c.households > 0) {
                measuredPeople += c.households * c.fedPeople;
                hungryPeople += c.households * c.wentShort;
                hungryAtFullShelves += c.households * c.shortAtFullShelves;
            }
            meal(c, new double[3]);
        }
    }

    /**
     * Whether the last sale measured anybody who is here: without one the
     * hunger has no reading (a city's first month, or a city of newcomers
     * alone), and no screen may say that everybody eats.
     */
    public boolean isHungerMeasured() { return measuredPeople > 0; }

    /** The people here the last sale measured: what the hunger is a share of. */
    public double getMeasuredPeople() { return measuredPeople; }

    /** The people here it did not, who buy their own food: who came since. No reader may say they eat. The prison feeds its own. */
    public double getUnmeasuredPeople() {
        double fedInside = 0;
        for (Household c : cells) if (c.baskets() <= 0) fedInside += c.households * c.headcount();
        return Math.max(0, totalPeople - fedInside - measuredPeople);
    }

    /**
     * Share of the people the last sale measured who went short of food, 0-1.
     * What the health service and the causes of death read. With no reading
     * (isHungerMeasured()) 0: nobody is sick or dies of a hunger nobody
     * measured; a reader with words for it asks first.
     */
    public double getHungerRate() {
        return isHungerMeasured() ? Math.min(1, hungryPeople / measuredPeople) : 0;
    }

    public double getHungryPeople()          { return hungryPeople; }

    /**
     * Of getHungerRate(), the share of the city short of a basket that could
     * not afford one at the price - the money half, at full shelves - and the
     * share the shelves left short (0.7.45): the two add to the rate. Struck
     * where the rate is, at the top of the month on the last sale.
     */
    public double getHungerPricedOut() {
        return isHungerMeasured() ? Math.min(getHungerRate(), Math.min(hungryAtFullShelves, hungryPeople) / measuredPeople) : 0;
    }

    /** ...and the rest of it: the shelves ran short. */
    public double getHungerShortOfStock() { return Math.max(0, getHungerRate() - getHungerPricedOut()); }

    /**
     * Of getHungryPeople(), the ones who would have gone hungry even with
     * the shelves full: the baskets they asked for at the price (0.7.43;
     * their own plan until then), every one handed over, came up short of a
     * basket - the money half of the hunger (0.7.27), priced out. The rest
     * went short because the shops could not hand over what was asked for
     * (getDeliveredShare()). Counted the same way, people times how far
     * short, and saved with it.
     */
    public double getHungryAtFullShelves()  { return hungryAtFullShelves; }

    /**
     * The share of what households asked for at the price (0.7.43; what they
     * planned to buy until then) that the shops could hand over - and
     * therefore which of the two hungers is biting.
     *
     * A household short of money and a city short of stock both come out as
     * hunger, and a player who fixes the wrong one gets nowhere. This is the
     * figure that tells them apart: at 1.0 the shelves were full and anybody
     * still hungry could not afford to eat.
     */
    public double getDeliveredShare() { return lastDelivered; }

    /**
     * Interest the bank paid on what these households have saved.
     *
     * Credited straight to the accounts, in proportion to what is in them, which
     * is what "interest on your savings" means. It is not spending money and it
     * is not counted as income in the month's waterfall: it accrues, and it is
     * there next month when the family needs it.
     *
     * Small, and compounding, and the only thing in this model that ever made
     * saving worth doing on its own.
     */
    public void creditDepositInterest(double total) {
        for (Household c : cells) c.depositIncome = 0;
        if (total <= 0) return;
        double base = totalSavings();
        if (base <= 0) return;
        for (Household c : cells) {
            if (c.savings <= 0 || !(c.households > 0)) continue;
            double share = c.totalSavings() / base;
            c.depositIncome = total * share / c.households;
            c.savings += c.depositIncome;
        }
        lastDepositInterest = total;
    }

    /* =====================================================================
       THEFT (2026-09-11)

       Jerus: crime is "theft, people leaving, violence", and the stolen money
       "goes to the offenders". Two halves, both here because both are cells'
       savings: what is taken, from every household in proportion to what it
       has saved, and what the offenders' households are handed, in proportion
       to how much of the crime is theirs. Every dollar stays on the books - a
       theft moves money, it does not destroy it. See Crime.
       ===================================================================== */

    /**
     * Takes up to `total` from the households' savings, each cell in
     * proportion to what it has saved. A prisoner's savings are held in the
     * ledger and are not there to take.
     *
     * @return what was actually taken, which is less than asked when the city
     *         has less saved than that
     */
    public double takeFromSavings(double total) {
        if (!(total > 0)) return 0;
        double base = 0;
        for (Household c : cells) {
            if (!c.canInvest() || c.isEmpty() || c.savings <= 0) continue;
            base += c.savings * c.households;
        }
        if (base <= 0) return 0;
        double taken = Math.min(total, base);
        double share = taken / base;
        for (Household c : cells) {
            if (!c.canInvest() || c.isEmpty() || c.savings <= 0) continue;
            c.savings -= c.savings * share;
        }
        return taken;
    }

    /**
     * Of a weight per cell, in the cells' order, the part creditByWeight
     * would pay: the cells with households in them (HS2, 2026-11-19). Zero
     * when the array is not one per cell.
     *
     * WHY. The theft took first and credited after, and creditByWeight
     * pays nothing when every weighted cell is empty - so in a city whose
     * only live cells were the retired, nobody's offenders, the month's
     * proceeds left the homes and the tills and arrived nowhere, and HL1's
     * identity lost them. HS2's young cells, split off the working ones,
     * are small enough in a small city to be empty all at once. The theft
     * asks this first and steals nothing when it is zero.
     */
    public double creditableWeight(double[] weight) {
        if (weight == null || weight.length != cells.length) return 0;
        double sum = 0;
        for (int i = 0; i < cells.length; i++) {
            if (!cells[i].isEmpty() && weight[i] > 0) sum += weight[i];
        }
        return sum;
    }

    /**
     * Credits `total` to the cells in proportion to a weight per cell, in the
     * cells' order - what the offenders' households took home.
     *
     * @return what was credited: all of it, or nothing if no cell has weight
     */
    public double creditByWeight(double total, double[] weight) {
        if (!(total > 0)) return 0;
        double sum = creditableWeight(weight);
        if (sum <= 0) return 0;
        for (int i = 0; i < cells.length; i++) {
            Household c = cells[i];
            if (c.isEmpty() || !(weight[i] > 0)) continue;
            c.savings += total * weight[i] / sum / c.households;
        }
        return total;
    }

    /** What the bank paid the city's savers this month. */
    public double getDepositInterest() { return lastDepositInterest; }

    /* =====================================================================
       THE OFFER

       Jerus: "each household type gets the offer and based on their situation
       and their cash available they accept or decline, or put how much."

       The situation: no debt, not locked out, not going short, and savings
       past a cushion. The cash available: what is past the cushion. Every
       household uses the same rule - one cushion, one fraction, the retired
       included - which was Jerus's call against a keener rich; the rich still
       buy more because they have more past the cushion.
       ===================================================================== */

    /** Months of take-home, or of the month's outgoings where they are more (cushion()), a household keeps in the bank before it buys a share; months of take-home its spending budgets leave there (spendingCushion()). */
    public static final double SHARE_CUSHION_MONTHS = 3;

    /**
     * The cushion itself, per household: SHARE_CUSHION_MONTHS of the larger of its take-home and its month's outgoings
     * (Household.everyday: its recurring bills, then the basket and what income adds to it, the wealth term apart). Every path that
     * decides how savings are held reads this one: a share, the city's paper and a business's bonds, money sent abroad,
     * an offering, and the shares sold to refill it (Exchange). What a household spends - a car, the meals, the
     * luxuries - reads spendingCushion(), take-home's.
     *
     * WHY (ASH4, Jerus's Ashbourne finding 5): it was take-home alone, and take-home is wages, a pension or a benefit
     * (splitIncome), so a family that lives on its dividends - the owner families, whose earning weight is nothing -
     * had a cushion of nothing, and its whole balance counted as spare. In Ashbourne (slot 2, months 193-196) six
     * owner families held 70% of the households' deposits, and one 30-year city bond took 91% of the deposits in
     * three months. A transaction balance pays the months ahead's outgoings, so when a household spends more than it
     * takes home, its cushion is sized on what it spends; a saver's is what it always was.
     *
     * AND NOT ON WHAT IT HOLDS (REV-ASH4's third look): the first mend read `planned`, and `planned` carries the grocer's
     * wealth term (a want the shops refuse: Household.plan()), so a fortune's cushion grew with the fortune - a buffer of
     * three months of a bill nobody pays. Over the 80-run ensemble a city's climb from 3,000 people to 10,000 took a
     * median 21 months longer, outside three null draws (+4.5, -10.5, +6.5). A buffer stock is months of expenses (the
     * Fed's SHED: "three months of expenses"; Carroll, QJE 1997): it moves with what a household spends, never with
     * what it holds.
     *
     * AND THE RENT FIRST (its fourth look): the basket alone left out the bills settle() takes before anything is spent,
     * so a family with no take-home and no investment income kept three months of groceries, a bond could take next
     * month's rent, and a higher rent could lower the reserve. Expenses are the rent and the bills before they are food
     * (SHED's "expenses"; an emergency fund's essentials: housing and utilities, then food): the cushion is never less
     * than three months of Household.bills().
     *
     * AND ONLY HOW SAVINGS ARE HELD (the orchestrator's call on its ensemble, 2026-11-28): spendingCushion().
     */
    public static double cushion(Household c) {
        return SHARE_CUSHION_MONTHS * Math.max(0, Math.max(c.disposable, c.everyday));
    }

    /**
     * The cushion a household's spending leaves in the bank, per household: SHARE_CUSHION_MONTHS of its take-home, the
     * rule cushion() had before ASH4, unchanged. A car (its want and the part of its bill paid in cash), the luxuries
     * and the meals are bought out of savings past this one.
     *
     * WHY (ASH4, the orchestrator's call on its ensemble, 2026-11-28, by check reality): these budgets read cushion(),
     * so the rent held back a family's meals, watches and cars, and the city spent less. Over the 80-run ensemble the
     * climb to 10,000 people took a median 24 months longer than main's, outside three null draws (+4.5, -10.5, +6.5);
     * the default city stood at 611k people at month 2,400 against main's 4.27M, with 16 banks failed against 2. A
     * precautionary buffer decides how savings are held - deposits against paper and shares - not the grocery bill: a
     * household that keeps three months of its expenses in the bank instead of in a bond spends what it spent before.
     */
    public static double spendingCushion(Household c) {
        return SHARE_CUSHION_MONTHS * Math.max(0, c.disposable);
    }

    /** The share of what is past the cushion it puts into one offering. */
    public static final double SHARE_OF_EXCESS = .30;

    /**
     * Puts an offering to every household, and takes up what they will buy.
     *
     * Pro rata when they would buy more than is offered, so a small offering
     * is not taken entirely by whichever cell the loop reached first. Savings
     * go down by what was paid and the shares go up by what it bought; net
     * worth does not move.
     *
     * @param company  Equity.COMPANIES index
     * @param offered  the money the company is asking for
     * @param price    per share
     * @return the money taken up
     */
    public double subscribe(int company, double offered, double price) {
        if (offered <= 0 || !(price > 0)) return 0;

        double[] want = new double[cells.length];
        double total = 0;
        for (int i = 0; i < cells.length; i++) {
            want[i] = offeringWant(cells[i]);
            total += want[i];
        }
        if (total <= 0) return 0;

        double scale = Math.min(1, offered / total);
        double taken = 0;
        for (int i = 0; i < cells.length; i++) {
            if (want[i] <= 0) continue;
            Household c = cells[i];
            double paidPer = want[i] * scale / c.households;
            c.savings -= paidPer;
            c.shares[company] += paidPer / price;
            c.basis[company] += paidPer;
            taken += paidPer * c.households;
        }
        return taken;
    }

    /**
     * What the households would put into an offering today, in all (REV-FC2b): subscribe()'s own weighing, cell by cell, of
     * a share (SHARE_OF_EXCESS) of what a cell that may buy shares holds past SHARE_CUSHION_MONTHS of its take-home, by its
     * debt-free share. The most an offering of any size raises from them; OrderDoorCheck's fixture reads it.
     */
    public double offeringMeans() {
        double total = 0;
        for (Household c : cells) total += offeringWant(c);
        return total;
    }

    /** One cell's want for an offering, as subscribe() weighs it: nothing for a cell that may not, or will not, buy. */
    private double offeringWant(Household c) {
        if (c.isEmpty() || !c.canInvest() || debtFreeShare(c) <= 0 || c.isGoingShort()) return 0;
        // The owner line takes no offering (BO1): its stakes dilute.
        if (!c.tradesShares()) return 0;
        double cushion = cushion(c);
        double excess = c.savings - cushion;
        if (excess <= 0) return 0;
        return excess * SHARE_OF_EXCESS * c.households * debtFreeShare(c);
    }

    /**
     * Hands out a company's founding shares to the people who founded it.
     *
     * A company's first offering finds equity already on its books - the
     * stores and homes the founding endowment built - and owned by nobody.
     * Somebody has to own it or the first buyer is handed it for free, so it
     * goes to the city's households, by grown-ups: the founders own what
     * they founded. Nothing is paid; net worth rises by what was always
     * theirs and was never written down. See Equity.offer().
     *
     * BO1: with the owner line on, they go to the OWNER FAMILIES alone - one
     * cell, each family an equal part of every founding stake - and not to
     * every household. The company's family is reserved here (its place in the
     * line), and when the owner cell is still empty nothing is credited and
     * the answer is false: the census forms the family next month, and the
     * caller waits (the grant runs at Game.payDividends, after the month's
     * census). The family's own household dilutes the stake equally once it
     * arrives, followThePeople conserving the cell's total.
     *
     * @return true when the founders' shares were issued (or there was
     *         nothing to issue); false when the company waits for its family
     */
    public boolean grantFounders(int company, double shares) {
        return grantFounders(company, shares, Equity.FOUNDING_PRICE);
    }

    public boolean grantFounders(int company, double shares, double price) {
        if (!(shares > 0)) return true;
        if (ownerLine) {
            if (ownerFloorMonths[company] < 0) ownerFloorMonths[company] = 0;
            Household o = owners();
            if (o.isEmpty()) return false;
            o.shares[company] += shares / o.households;
            o.basis[company] += shares * price / o.households;
            return true;
        }
        double weight = 0;
        for (Household c : cells) if (!c.isEmpty()) weight += c.households * c.grownUps();
        if (weight <= 0) return true;
        for (Household c : cells) {
            if (c.isEmpty()) continue;
            c.shares[company] += shares * c.grownUps() / weight;
            c.basis[company] += shares * price * c.grownUps() / weight;
        }
        return true;
    }

    /**
     * Pays every household its dividend, straight into its savings.
     *
     * @return what the city's households received in total
     */
    public double creditDividend(int company, double perShare) {
        if (!(perShare > 0)) return 0;
        double paid = 0;
        for (Household c : cells) {
            if (!(c.households > 0) || c.shares[company] <= 0) continue; // a fractional cell keeps its shares, so it is paid at home (REV-RES3z)
            double each = c.shares[company] * perShare;
            double tax = each * investmentPolicy.dividendTaxRate(investmentWageRate(c), Equity.COMPANIES[company]);
            receiveInvestmentTax(false, tax * c.households);
            taxFlow(DIV_CALLS, 1);
            double retained = collectClaim(c, company, (each - tax) * c.taxShares[company] / c.shares[company]);
            c.savings += each - tax - retained;
            c.dividends += each - tax - retained;
            // ...and the household knows it has it, next time it plans a month.
            // See Household.investmentIncome.
            c.investmentIncome += each - tax - retained;
            paid += each * c.households;
        }
        return paid;
    }

    /**
     * Pays every household the lending fee on the shares of one company it
     * lends, per share it holds, straight into its savings (EM2): the world
     * pays it for the shares it sold short, which the cells lend pro rata to
     * what each holds (Exchange.strikeLending()). Income from investing, so a
     * household plans on it as on a dividend (Household.investmentIncome) -
     * but not a dividend, which is a company's: it is no part of
     * `dividends`, and the company paid nothing.
     *
     * @return what the city's households received in total
     */
    public double creditLendingFee(int company, double perShare) {
        if (!(perShare > 0)) return 0;
        double paid = 0;
        for (Household c : cells) {
            if (!(c.households > 0) || c.shares[company] <= 0) continue; // ...and so is its lending fee (REV-RES3z)
            double each = c.shares[company] * perShare;
            double retained = collectClaim(c, company, each * c.taxShares[company] / c.shares[company]);
            c.savings += each - retained;
            c.investmentIncome += each - retained;
            paid += each * c.households;
        }
        return paid;
    }

    /**
     * EVERY CELL GIVES UP ITS SHARES OF ONE COMPANY, for nothing: a failed
     * bank's resolution (0.7.14; Equity.takeAllForCity() - the old owners
     * are wiped out, CDIC). There are no disposal proceeds. In an open tax
     * month the realised loss can refund current tax; between presses it
     * carries forward without refunding stale gains. What leavers took is
     * the world's now, and goes with the world's.
     *
     * @return the shares the households held, all cells together
     */
    public double surrenderShares(int company) {
        double gone = sharesHeld(company);
        for (Household c : cells) {
            extinguishClaim(c, company);
            if (c.basis[company] > 0) {
                if (taxWindow) c.savings -= realizeGain(c, -c.basis[company]);
                else c.lossCarried += c.basis[company];
            }
            c.shares[company] = 0;
            c.basis[company] = 0;
        }
        if (!departuresHandedOff) loseClaim(company, departingTaxClaim[company]);
        departingTaxShares[company] = departingTaxClaim[company] = 0;
        lastSharesTakenAway[company] = 0;
        return gone;
    }

    /** Shares of this company the city's households hold between them. */
    public double sharesHeld(int company) {
        double total = 0;
        for (Household c : cells) total += c.shares[company] * c.households;
        return total;
    }

    /** What the households were paid in dividends this month. */
    public double totalDividends() {
        double total = 0;
        for (Household c : cells) total += c.dividends * c.households;
        return total;
    }

    /* ---- the row, per household of it: what the screens and the fixtures read ---- */

    public double getSavings(int row)        { return perHousehold(row, Household::savings); }

    /** Households this row was struck for - the multiplier on every per-row figure. */
    public double getHouseholds(int row)     { return rowHouseholds(row); }
    public double getDebt(int row)           { return perHousehold(row, Household::debt); }
    public double getAfterFixed(int row)     { return perHousehold(row, Household::afterFixed); }
    /** What one household of the row had to spend this month, from its own ledger (0.7.27: Policy's pension lines foot on it). */
    public double getDisposable(int row)     { return perHousehold(row, Household::disposable); }
    /** ...and its rent, fees and interest: what came off that before the shop - the ledger's own, so the three foot. */
    public double getFixedCosts(int row)     { return perHousehold(row, c -> c.disposable() - c.afterFixed()); }
    public double getInterest(int row)       { return perHousehold(row, Household::interest); }

    /**
     * What one household of a row would have had to spend with the row's
     * income moved by `rowChange` (0.7.36, the Policy spec's M11): the move
     * split across the row's cells by advanceMonth()'s own rule - splitIncome(),
     * by each cell's earning weight over the whole row's, nothing to a cell
     * too small to strike - on the households as the month counted them, and
     * averaged per household as getDisposable() is. At no move it IS
     * getDisposable(row). The Policy tab asks it of the retired row with the
     * pension bill moved, which is the whole of that row's income
     * (HouseholdAccounts: rowPensions[RETIRED], no wage). Only what the
     * household has: what it then has left after rent and bills is not
     * projected, because its interest is struck on its income
     * (Household.settle()). Pure.
     */
    public double disposableWithRowMoved(int row, double rowChange) {
        double homes = rowHouseholds(row);
        if (homes <= 0) return 0;
        double weight = 0;
        for (Household c : cells) if (c.row() == row) weight += c.households * c.earningWeight();
        double total = 0;
        for (Household c : cells) {
            if (c.row() != row) continue;
            double per = c.disposable();
            if (!c.isEmpty() && weight > 0) per += rowChange * c.earningWeight() / weight;
            total += per * c.households;
        }
        return total / homes;
    }
    public double getDrawn(int row)          { return perHousehold(row, Household::drawn); }

    /** What this row wanted, could not fund, and did not get. See Household.unfunded. */
    public double getUnfunded(int row)       { return perHousehold(row, Household::unfunded); }

    /** True when the bank has stopped lending to any cell of this row - ceiling or lockout. */
    public boolean isCutOff(int row) {
        for (Household c : cells) if (c.row() == row && c.isCutOff()) return true;
        return false;
    }
    public double getBorrowed(int row)       { return perHousehold(row, Household::borrowed); }
    public double getRepaid(int row)         { return perHousehold(row, Household::repaid); }
    public double getBanked(int row)         { return perHousehold(row, Household::banked); }
    public double getWant(int row)           { return perHousehold(row, Household::want); }
    public double getPlanned(int row)        { return perHousehold(row, Household::planned); }
    public double getRate(int row)           { return perHousehold(row, Household::rate); }

    /** True when this row is buying less food than it wants. */
    public boolean isGoingShort(int row) {
        double want = sumRow(row, Household::totalWant);
        return want > 0 && sumRow(row, Household::totalPlanned) < want - moneyDust;
    }

    /** City totals, for the headline lines on the screen. */
    public double totalSavings()  { return sum(Household::totalSavings); }
    public double totalDebt()     { return sum(Household::totalDebt); }
    public double totalInterest() { return sum(Household::totalInterest); }

    /**
     * What the families' credit lines cost them this month on average: each
     * cell's rate weighted by what it owes - the bank's household rate plus
     * RISK_SLOPE for every month of income owed, capped at MAX_RATE
     * (Household.settle()). The Bank tab's rung for the families. Nothing
     * with nobody owing.
     */
    public double averageRate() {
        double owed = totalDebt();
        return owed > 0 ? sum(c -> c.rate() * c.totalDebt()) / owed : 0;
    }

    /** New lending to families this month - the bank's money out the door. */
    public double totalBorrowed() { return sum(Household::totalBorrowed); }

    /** ...and what came back: the cells' repayments and the estates' (HS1, the dead's debt settled from their savings). */
    public double totalRepaid()   { return sum(Household::totalRepaid) + lastEstateRepaid; }

    /** What every household in the city has, less what it owes. */
    public double totalNetWorth() { return totalSavings() - totalDebt(); }

    /* ------------------------------- saving -------------------------------
     *
     * A STOCK, so it has to be carried. Savings and debt are the two things on
     * this screen that are not derived from the month - rebuilding them from
     * the state a month ended in is exactly the reconstruction this codebase
     * has been caught by six times. Most of the last-month working is NOT
     * saved: it is a flow, it is recomputed on the first tick, and carrying it
     * would be carrying an answer nobody would re-ask.
     *
     * TWO ARRAYS. The cells are the state now and go under their own key,
     * named cell by cell (see cellKeys()), so a shape added to the enum or
     * moved within it cannot read one cell's money into another's. The row
     * array is still written, as the SUM of the cells, for one reason: a build
     * from before the cells reads it and restores the rows it knows, so an old
     * build opening a new save loses nothing it can hold. A new build opening
     * an old save seeds every cell of a row with the row's position - see
     * restore(). Neither direction moves SAVE_FORMAT.
     */

    /** The row array an older build reads: ROWS*8+5 since 0.7.27 (ROWS*8+3 before), per household of the row. */
    public double[] toSaveArray() {
        double[] out = new double[ROWS * 8 + 5];
        for (int r = 0; r < ROWS; r++) {
            out[r]            = getSavings(r);
            out[ROWS + r]     = getDebt(r);
            // The lockout is a countdown, which is a STOCK: a tier discharged
            // last month is eleven months from borrowing again, and a save
            // that forgot it would hand that tier a fresh line of credit.
            out[ROWS * 2 + r] = getLockout(r);
            /*
             * ...AND THE HOUSEHOLD COUNTS THE STOCKS ARE PER. The per-household
             * figures times this array are the city's whole stock of household
             * money, and unsaved it read a third out for one month after every
             * load - $1.29M against $966k - which came out as a wrong bank
             * profit, a wrong bank tax and $13 of treasury a month later. What
             * SaveFileCheck caught.
             */
            out[ROWS * 3 + r] = rowHouseholds(r);
            /*
             * ...AND THE WORKING THE NEXT MONTH IS READ AGAINST. The shops size
             * their month against getSpendingCapacity() and getWantedSpend(),
             * the advisor against the same two, all before the tick that would
             * recompute them; a reloaded city planned its twelfth month against
             * a rebuilt eleventh and came out $13 adrift on a $690.7M treasury.
             * Small, and it compounds.
             */
            out[ROWS * 4 + r] = getWant(r);
            out[ROWS * 5 + r] = getPlanned(r);
            out[ROWS * 6 + r] = getInterest(r);
            out[ROWS * 7 + r] = getSubsistence(r);
        }
        out[ROWS * 8]     = plannedSpend;
        out[ROWS * 8 + 1] = hungryPeople;
        out[ROWS * 8 + 2] = totalPeople;
        /*
         * ...AND THE TWO HALVES OF THE HUNGER (0.7.27, SAVE_FORMAT 30): the
         * share the shops handed over, which read 1 after every load until a
         * month ran, and the hungry at full shelves. The cells' array does
         * not carry them; this one is restored on every load.
         */
        out[ROWS * 8 + 3] = lastDelivered;
        out[ROWS * 8 + 4] = hungryAtFullShelves;
        return out;
    }

    /** Figures carried per cell before the shares were appended (2026-09-10, evening). */
    public static final int CELL_SLOTS_BEFORE_SHARES = 8;

    /** ...and before the dollars abroad were (2026-09-11). */
    public static final int CELL_SLOTS_BEFORE_ABROAD = CELL_SLOTS_BEFORE_SHARES + Equity.COMPANIES.length;

    /** ...and before the student loans were (2026-09-11, afternoon). */
    public static final int CELL_SLOTS_BEFORE_STUDENT_DEBT = CELL_SLOTS_BEFORE_ABROAD + 1;

    /** ...and before the cars were (2026-09-16). */
    public static final int CELL_SLOTS_BEFORE_CARS = CELL_SLOTS_BEFORE_STUDENT_DEBT + 1;

    /** ...and before the month's investment income was (2026-09-17). */
    public static final int CELL_SLOTS_BEFORE_INVESTMENT_INCOME = CELL_SLOTS_BEFORE_CARS + 1;

    /**
     * ...and the dinners, appended 2026-09-18.
     *
     * A save from before the kitchens existed has households that ate out
     * nothing last month, which is exactly true of that city. The reader
     * checks the width, so SAVE_FORMAT does not move - the same tail-append
     * the cars and the investment income got.
     */
    public static final int CELL_SLOTS_BEFORE_MEALS = CELL_SLOTS_BEFORE_INVESTMENT_INCOME + 1;

    /**
     * ...and the share of the cell's people who paid for care, appended
     * 2026-09-19.
     *
     * A save from before the clinic had a price has households that all
     * paid, which is exactly true of that city; the reader checks the width
     * and reads 1 for them, so SAVE_FORMAT does not move.
     */
    public static final int CELL_SLOTS_BEFORE_CARE = CELL_SLOTS_BEFORE_MEALS + 1;

    /**
     * ...and the city's paper, appended 2026-09-22 (0.7.1).
     *
     * A save from before the households could hold the city's paper has
     * households that hold none, which is exactly true of that city: the
     * reader checks the width and reads 0, so SAVE_FORMAT does not move.
     */
    public static final int CELL_SLOTS_BEFORE_PAPER = CELL_SLOTS_BEFORE_CARE + 1;

    /**
     * ...and the cell's bonds at face, all together, appended 0.7.12: since
     * round 2 the sum of what it holds bond by bond (saved under its own key,
     * householdBondsByCell), and in a round-1 save its claim on the
     * households' one pool, which the load hands out by (claimPooledBonds()).
     *
     * A save from before the businesses issued bonds has households that
     * hold none, which is exactly true of that city: the reader checks the
     * width and reads 0, so SAVE_FORMAT does not move.
     */
    public static final int CELL_SLOTS_BEFORE_BONDS = CELL_SLOTS_BEFORE_PAPER + 1;

    /**
     * ...and the last sale's groceries, appended 0.7.43: the baskets each
     * household got, the baskets it asked for at the price, the baskets it
     * needed, and the food assistance paid on them - written at the bottom of
     * the month and read at the next one's top (the hunger, the shop split),
     * so they cross a save.
     *
     * A save from before has none; the reader checks the width and seeds
     * the baskets from the measure that save's hunger was struck on
     * (seedGroceries()), so its first month eats as it did - no SAVE_FORMAT
     * bump.
     */
    public static final int CELL_SLOTS_BEFORE_GROCERIES = CELL_SLOTS_BEFORE_BONDS + 1;

    /**
     * ...and the investment income the food assistance means test reads,
     * smoothed over MEANS_INCOME_MONTHS, appended 0.7.45. A save from before
     * has none, and seeds it at the month's investment income it carries -
     * the figure that save's test read - so its first month tests as it did.
     */
    public static final int CELL_SLOTS_BEFORE_MEANS_INCOME = CELL_SLOTS_BEFORE_GROCERIES + 4;

    /**
     * ...and before each cell's income after its fixed bills was carried (A4).
     * Struck by the month (Household.settle()) from that month's
     * disposable income, rent and fees, and read between presses by the food
     * assistance's means test; a reload struck it again from the moment of
     * loading (Household.restrike(), on the rebuild's planOnly()), which is
     * not the month's. A save from before keeps that re-strike, as it always did.
     */
    public static final int CELL_SLOTS_BEFORE_AFTER_FIXED = CELL_SLOTS_BEFORE_MEANS_INCOME + 1;

    /** Figures carried per cell, in the order toCellSaveArray() writes them: the eight, a share count per company, the dollars abroad, the student loan, the cars, the month's investment income, the month's meals eaten out, the share who paid for care, the city's paper, its bonds, the last sale's baskets got, asked and needed and its food assistance, the means test's smoothed investment income, and the month's income after its fixed bills. */
    public static final int CELL_SLOTS_BEFORE_BASIS = CELL_SLOTS_BEFORE_AFTER_FIXED + 1;
    /** Basis by company, loss carry and the current month's taxable gains appended by HT1. */
    public static final int CELL_SLOTS_BEFORE_SECURED_TAX = CELL_SLOTS_BEFORE_BASIS + Equity.COMPANIES.length + 2;
    /** The tagged units and limited claims, appended after the basis checkpoint. */
    public static final int CELL_SLOTS_BEFORE_CARDS = CELL_SLOTS_BEFORE_SECURED_TAX + 2 * Equity.COMPANIES.length;
    /** Four card stocks, ten settled figures and two pending departure positions (HC1). */
    public static final int CELL_SLOTS_BEFORE_EVERYDAY = CELL_SLOTS_BEFORE_CARDS + 16;
    /** The plan's everyday spending, the cushion's measure of spending (ASH4); an older save reads it as nothing until the month plans. */
    public static final int CELL_SLOTS = CELL_SLOTS_BEFORE_EVERYDAY + 1;

    /** The name of every cell, in the order toCellSaveArray() writes them. */
    public double totalEmergencyBills() {
        double sum = 0; for (Household c : cells) sum += c.emergencyBill * c.households; return sum;
    }

    public DebtStatistics.Snapshot debtStatistics() { return DebtStatistics.of(this, null, null); }

    private java.util.function.DoubleSupplier carAssetPrice = () -> 0;
    private java.util.function.DoubleSupplier assetExchangeRate = () -> localPerUsd;

    /** The city's current used-car mark, injected like its rent/census readers. */
    public void setCarAssetPrice(java.util.function.DoubleSupplier price) { carAssetPrice = price == null ? () -> 0 : price; }

    /** Closing exchange rate for valuing assets, distinct from the settlement's opening rate. */
    public void setAssetExchangeRate(java.util.function.DoubleSupplier rate) { assetExchangeRate = rate; }

    /** The assets this model has: financial holdings and cars; owner homes arrive with HO1. */
    public double assets(Household c) {
        return financialAssets(c) + c.cars * Math.max(0, carAssetPrice.getAsDouble());
    }

    /** A cell's financial assets at this month's marks, per household (HC2). */
    public double financialAssets(Household c) {
        double assets = c.savings + c.abroad * Math.max(0, assetExchangeRate.getAsDouble())
                + c.paper * Math.max(0, paperRatio) + c.bonds * Math.max(0, bondRatio);
        if (exchange != null) for (int company = 0; company < c.shares.length; company++) {
            assets += c.shares[company] * Math.max(0, exchange.price(company));
        }
        return Math.max(0, assets);
    }

    /*
     * The holdings one at a time, for the books (REV-HHS1 delta 2's 1): financialAssets()'s own terms, written again rather than read by it
     * so the month's sum stays as it was; PanelPagesCheck 12c and 12d hold them to it.
     */

    /** One company's shares a cell holds, per household, at the quote: financialAssets()'s own term, 0 with no market. */
    public double shareValue(Household c, int company) {
        return exchange == null ? 0 : c.shares[company] * Math.max(0, exchange.price(company));
    }

    /** A cell's shares at the quote, per household: the books' "Shares, at the quote" (REV-HHS1 delta 2's 1: the screen summed them itself). */
    public double sharesValue(Household c) {
        double value = 0;
        for (int company = 0; company < c.shares.length; company++) value += shareValue(c, company);
        return value;
    }

    /** A cell's part of one company's shares in issue, per household, 0 to 1: 0 where none are in issue or there is no register. */
    public double stakeIn(Household c, int company) {
        double issued = register == null ? 0 : register.getShares(company);
        return issued > 0 ? c.shares[company] / issued : 0;
    }

    /**
     * A cell's money abroad in local money, per household, at the closing rate the assets are marked at: financialAssets()'s own term
     * (REV-HHS1-c round 2's 2: the books valued it at the settlement's opening rate, and missed the worth by the month's move).
     */
    public double abroadValue(Household c) { return c.abroad * Math.max(0, assetExchangeRate.getAsDouble()); }

    /** A cell's city paper at this month's value, per household (THE CITY'S PAPER, AT HOME): financialAssets()'s own term. */
    public double paperValue(Household c) { return c.paper * Math.max(0, paperRatio); }

    /** A cell's businesses' bonds at this month's value, per household: financialAssets()'s own term. */
    public double bondsValue(Household c) { return c.bonds * Math.max(0, bondRatio); }

    /** The months a cell's student loan has to run at this month's repayment, per household; infinite where nothing came off it (the books' "left to run", REV-HHS1 delta 2's 1: the screen divided them itself). */
    public double studentMonthsToRun(Household c) { return c.studentRepaid() > 0 ? c.studentDebt() / c.studentRepaid() : Double.POSITIVE_INFINITY; }

    public String[] cellKeys() {
        String[] keys = new String[cells.length];
        for (int i = 0; i < cells.length; i++) keys[i] = cells[i].key();
        return keys;
    }

    /** CELL_SLOTS per cell, in cellKeys() order, then the three city figures. */
    public double[] toCellSaveArray() {
        double[] out = new double[cells.length * CELL_SLOTS + 3];
        int i = 0;
        for (Household c : cells) {
            out[i++] = c.savings;
            out[i++] = c.debt;
            out[i++] = 0; // reserved: former cell-wide countdown
            out[i++] = c.households;
            out[i++] = c.want;
            out[i++] = c.planned;
            out[i++] = c.interest;
            out[i++] = c.subsistence;
            for (double held : c.shares) out[i++] = held;
            out[i++] = c.abroad;
            out[i++] = c.studentDebt;
            out[i++] = c.cars;
            out[i++] = c.investmentIncome;
            out[i++] = c.mealsEaten;
            out[i++] = c.carePaid;
            out[i++] = c.paper;
            out[i++] = c.bonds;
            out[i++] = c.groceriesGot;
            out[i++] = c.groceriesAsked;
            out[i++] = c.groceriesNeed;
            out[i++] = c.assistance;
            out[i++] = c.meansIncome;
            out[i++] = c.afterFixed;
            for (double basis : c.basis) out[i++] = basis;
            out[i++] = c.lossCarried;
            out[i++] = c.taxedGains;
            for (double units : c.taxShares) out[i++] = units;
            for (double claim : c.taxClaim) out[i++] = claim;
            out[i++] = c.revolving; out[i++] = c.lateDebt; out[i++] = c.lateShare; out[i++] = c.shutOut;
            out[i++] = c.minimumPaid; out[i++] = c.emergencyBill; out[i++] = c.cardWrittenOff;
            out[i++] = c.disposable; out[i++] = c.bankrupt;
            out[i++] = c.minimumDue;
            out[i++] = c.depositIncome;
            out[i++] = c.studentRepaid; out[i++] = c.studentInterest;
            out[i++] = c.rate;
            out[i++] = c.bankruptcyLeaving; out[i++] = c.bankruptcyCash;
            out[i++] = c.everyday;
        }
        out[i++] = plannedSpend;
        out[i++] = hungryPeople;
        out[i]   = totalPeople;
        return out;
    }

    /**
     * Puts the cells back, by name.
     *
     * A key this build has no cell for is skipped - a shape that no longer
     * exists - and a cell the save does not name keeps whatever restore() put
     * in it from the rows, which for a save from this build is nothing: an
     * empty cell, filled by the first census as an arrival. Refused whole when
     * the array is not the keys' length.
     *
     * @return false if nothing was restored
     */
    public boolean restoreCells(String[] keys, double[] saved, String[] savedCompanies) {
        if (keys == null || saved == null || keys.length == 0) return false;
        /* =====================================================================
           THE SLOT COUNT ALONE DOES NOT SAY WHAT THE SLOTS ARE (2026-09-12)

           Eight a cell from the morning the cells went in, eight plus a share
           per company from the evening, those plus the dollars abroad from the
           next day, and those plus the student debt. Any of them restores what
           it carries; a save without shares has households that own none.

           But the share block is as wide as Equity.COMPANIES, which is the
           SECTORS PLUS THE BANK - so adding a sector moves every width after
           it. Eighteen slots meant "the full array" while there were seven
           sectors and means "the array before student debt" now there are
           eight, and the old reading of a format-21 save would have taken its
           eight holdings plus its dollars abroad as nine holdings, and its
           student debt as its dollars abroad. Silent corruption of every
           household's portfolio, with no refusal - and bumping SAVE_FORMAT
           would not have caught it, because older saves always loaded (until
           0.7.108, whose floor, OLDEST_LOADABLE_FORMAT, refuses one a bump
           raises it past).

           So the widths are computed from the company list THE SAVE WAS WRITTEN
           WITH, which the save already carries (DataSave.getEquityKeys), and
           the holdings are mapped BY NAME rather than by position. A save from
           before the eighth sector restores its eight holdings correctly and
           owns none of the ninth company, which is exactly true of that city.
           ===================================================================== */
        int savedShares = savedCompanies == null ? Equity.COMPANIES.length : savedCompanies.length;
        final int wasBeforeShares  = CELL_SLOTS_BEFORE_SHARES;
        final int wasBeforeAbroad  = wasBeforeShares + savedShares;
        final int wasBeforeStudent = wasBeforeAbroad + 1;
        final int wasBeforeCars    = wasBeforeStudent + 1;
        final int wasBeforeIncome  = wasBeforeCars + 1;
        final int wasBeforeMeals   = wasBeforeIncome + 1;
        final int wasBeforeCare    = wasBeforeMeals + 1;
        final int wasBeforePaper   = wasBeforeCare + 1;
        final int wasBeforeBonds   = wasBeforePaper + 1;
        final int wasBeforeGroceries = wasBeforeBonds + 1;
        final int wasBeforeMeans   = wasBeforeGroceries + 4;
        final int wasBeforeAfterFixed = wasBeforeMeans + 1;
        final int wasBeforeBasis   = wasBeforeAfterFixed + 1;
        final int wasBeforeSecured = wasBeforeBasis + savedShares + 2;
        final int wasBeforeCards   = wasBeforeSecured + 2 * savedShares;
        final int wasBeforeEveryday = wasBeforeCards + 16;
        final int wasFull          = wasBeforeEveryday + 1;

        int slots = (saved.length - 3) / keys.length;
        if (saved.length != keys.length * slots + 3
                || (slots != wasFull && slots != wasBeforeEveryday && slots != wasBeforeCards && slots != wasBeforeSecured && slots != wasBeforeBasis && slots != wasBeforeAfterFixed
                    && slots != wasBeforeMeans && slots != wasBeforeGroceries
                    && slots != wasBeforeBonds && slots != wasBeforePaper
                    && slots != wasBeforeCare && slots != wasBeforeMeals
                    && slots != wasBeforeIncome && slots != wasBeforeCars
                    && slots != wasBeforeStudent && slots != wasBeforeAbroad
                    && slots != wasBeforeShares)) {
            return false;
        }

        // Where each saved holding belongs in today's register, by name. -1 is
        // a company this build no longer lists: that holding is dropped, the
        // same way a cell key this build has no cell for is skipped.
        int[] shareSlot = new int[savedShares];
        for (int k = 0; k < savedShares; k++) {
            shareSlot[k] = -1;
            String name = savedCompanies == null || k >= savedCompanies.length
                    ? (k < Equity.COMPANIES.length ? Equity.COMPANIES[k] : null)
                    : savedCompanies[k];
            if (name == null) continue;
            for (int c = 0; c < Equity.COMPANIES.length; c++) {
                if (Equity.COMPANIES[c].equals(name)) { shareSlot[k] = c; break; }
            }
        }
        java.util.Map<String, Household> byKey = new java.util.HashMap<>();
        for (Household c : cells) byKey.put(c.key(), c);

        int i = 0;
        for (String key : keys) {
            Household c = byKey.get(key);
            if (c == null) { i += slots; continue; }
            c.savings     = saved[i++];
            c.debt        = saved[i++];
            i++; // reserved: former cell-wide countdown
            c.households  = saved[i++];
            c.want        = saved[i++];
            c.planned     = saved[i++];
            c.interest    = saved[i++];
            c.subsistence = saved[i++];
            java.util.Arrays.fill(c.shares, 0);
            c.abroad = 0;
            c.studentDebt = 0;
            /*
             * A CITY FROM BEFORE CARS EXISTED OWNS NONE, and that zero is the
             * whole of why this batch could be measured at all: the road
             * multiplier and the transit rule below are both exactly 1 at zero
             * ownership, so an old save reloads into a city that behaves to
             * the bit as it did the day it was written, and then starts buying.
             */
            c.cars = 0;
            if (slots >= wasBeforeAbroad) {
                for (int k = 0; k < savedShares; k++) {
                    double held = saved[i++];
                    if (shareSlot[k] >= 0) c.shares[shareSlot[k]] = held;
                }
            }
            if (slots >= wasBeforeStudent) c.abroad = Math.max(0, saved[i++]);
            if (slots >= wasBeforeCars) c.studentDebt = Math.max(0, saved[i++]);
            if (slots >= wasBeforeIncome) c.cars = Math.max(0, saved[i++]);
            // A save from before this field has households that received no
            // investment income last month, which is exactly true of that city
            // - nothing in it was ever going to spend any.
            if (slots >= wasBeforeMeals) c.investmentIncome = Math.max(0, saved[i++]);
            // ...and a city from before the kitchens ate out nothing.
            c.mealsEaten = 0;
            if (slots >= wasBeforeCare) c.mealsEaten = Math.max(0, saved[i++]);
            // ...and one from before the clinic had a price paid for all of
            // its care: 1, which is exactly what that city did.
            c.carePaid = 1;
            if (slots >= wasBeforePaper) c.carePaid = Math.max(0, Math.min(1, saved[i++]));
            // ...and one from before the city's paper could be held at home
            // holds none of it: the bank held everything (0.7.1).
            c.paper = 0;
            if (slots >= wasBeforeBonds) c.paper = Math.max(0, saved[i++]);
            // ...and one from before the businesses' bonds holds none (0.7.12).
            c.bonds = 0;
            if (slots >= wasBeforeGroceries) c.bonds = Math.max(0, saved[i++]);
            // ...and one from before groceries had a price ate what its own
            // hunger measure said (0.7.43; see seedGroceries()).
            if (slots >= wasBeforeMeans) {
                c.groceriesGot   = Math.max(0, saved[i++]);
                c.groceriesAsked = Math.max(0, saved[i++]);
                c.groceriesNeed  = Math.max(0, saved[i++]);
                c.assistance     = Math.max(0, saved[i++]);
            } else {
                seedGroceries(c);
            }
            // ...and one from before 0.7.45 tested its means on the month's
            // investment income alone: seeded at that, so it tests as it did.
            c.meansIncome = slots >= wasBeforeAfterFixed ? Math.max(0, saved[i++]) : Math.max(0, c.investmentIncome);
            // ...and the month's income after its fixed bills (A4, 0.7.46),
            // over the rebuild's re-strike from the moment of loading - this
            // runs after it. One from before keeps the re-strike, as it did.
            if (slots >= wasBeforeBasis) c.afterFixed = saved[i++];
            java.util.Arrays.fill(c.basis, 0);
            c.lossCarried = c.taxedGains = 0;
            if (slots >= wasBeforeSecured) {
                for (int k = 0; k < savedShares; k++) {
                    double cost = saved[i++];
                    if (shareSlot[k] >= 0) c.basis[shareSlot[k]] = Math.max(0, cost);
                }
                c.lossCarried = Math.max(0, saved[i++]);
                c.taxedGains = Math.max(0, saved[i++]);
            }
            java.util.Arrays.fill(c.taxShares, 0); java.util.Arrays.fill(c.taxClaim, 0);
            if (slots >= wasBeforeCards) {
                for (int k = 0; k < savedShares; k++) { double value = saved[i++]; if (shareSlot[k] >= 0) c.taxShares[shareSlot[k]] = value; }
                for (int k = 0; k < savedShares; k++) { double value = saved[i++]; if (shareSlot[k] >= 0) c.taxClaim[shareSlot[k]] = value; }
            }
            if (slots >= wasBeforeEveryday) {
                c.revolving = saved[i++]; c.lateDebt = saved[i++]; c.lateShare = saved[i++]; c.shutOut = saved[i++];
                c.minimumPaid = saved[i++]; c.emergencyBill = saved[i++]; c.cardWrittenOff = saved[i++];
                c.disposable = saved[i++]; c.bankrupt = saved[i++];
                c.minimumDue = saved[i++];
                c.depositIncome = saved[i++];
                c.studentRepaid = saved[i++]; c.studentInterest = saved[i++];
                c.rate = saved[i++];
                c.bankruptcyLeaving = saved[i++]; c.bankruptcyCash = saved[i++];
            }
            c.everyday = slots >= wasFull ? saved[i++] : 0;
        }
        plannedSpend = saved[i++];
        hungryPeople = saved[i++];
        totalPeople  = saved[i];
        measuredPeople = measuredAsItWas();
        return true;
    }

    /** The measured people to a save (REV-MKR2, 2026-11-30): beside the two arrays, whose slot for the people stays everybody here. */
    public double hungerMeasuredToSave() { return measuredPeople; }

    /** ...and back, after the cells: null on a save from before it, which keeps measuredAsItWas(). */
    public void restoreHungerMeasured(Double saved) {
        if (saved != null) measuredPeople = saved > 0 ? saved : 0;
    }

    /**
     * The measured people of a save that does not say: everybody it counted,
     * as it read its own hunger, in a city that has made a sale; nobody in one
     * that has made none, which read as fed and had fed nobody.
     */
    private double measuredAsItWas() {
        for (Household c : cells) if (c.households > 0 && c.groceriesNeed > 0) return totalPeople;
        return 0;
    }

    /**
     * Puts a ROW array back, seeding every cell of the row with the row's
     * position: the save from a build that kept the stocks per tier.
     *
     * @param saved  ROWS*8+5 from this build (0.7.27: the two halves of the
     *               hunger after the working), ROWS*8+3 from a build with the
     *               row working, or ROWS*3 from
     *               one before the household counts and the working were
     *               appended; each of the three with eleven rows too, from
     *               before the owner families (BO1), or with ten or seven
     *               from before the prisons or the people outside. A short
     *               array restores what it carries and leaves the rest to
     *               the rebuild.
     * @param census the household counts to seed the cells with, or null to
     *               leave them empty for the plan to fill - see Game's load
     *               path, which restores once before the family model is back
     *               and once after.
     */
    public void restore(double[] saved, ToDoubleBiFunction<FamilyStructure, PayTier> census) {
        if (saved == null) return;
        /*
         * THE ROW ARRAY FROM TODAY'S BUILD, OR FROM ONE BEFORE THE PEOPLE
         * OUTSIDE THE FAMILIES had rows (seven: the tiers and the retired).
         * A seven-row array restores the rows it knows; the new rows wait for
         * the census, as arrivals.
         */
        int rows;
        boolean current;
        int beforePrison = Household.ROWS_BEFORE_PRISON;
        int beforeOwner = Household.ROWS_BEFORE_OWNER;
        // ...and since 0.7.27 the two halves of the hunger after the working.
        boolean halves = saved.length == ROWS * 8 + 5 || saved.length == beforeOwner * 8 + 5;
        if (saved.length == ROWS * 8 + 5)                     { rows = ROWS; current = true; }
        else if (saved.length == ROWS * 8 + 3)                { rows = ROWS; current = true; }
        else if (saved.length == ROWS * 3)                    { rows = ROWS; current = false; }
        // ...or from before the owner families had a row (BO1): every 0.9.88 save, one row short, the owners' empty.
        else if (saved.length == beforeOwner * 8 + 5)         { rows = beforeOwner; current = true; }
        else if (saved.length == beforeOwner * 8 + 3)         { rows = beforeOwner; current = true; }
        else if (saved.length == beforeOwner * 3)             { rows = beforeOwner; current = false; }
        // ...or from the day before the prisons, with no prisoners' row.
        else if (saved.length == beforePrison * 8 + 3)        { rows = beforePrison; current = true; }
        else if (saved.length == beforePrison * 3)            { rows = beforePrison; current = false; }
        else if (saved.length == ROWS_BEFORE_OUTSIDE * 8 + 3) { rows = ROWS_BEFORE_OUTSIDE; current = true; }
        else if (saved.length == ROWS_BEFORE_OUTSIDE * 3)     { rows = ROWS_BEFORE_OUTSIDE; current = false; }
        else return;   // refused whole
        double[] fresh = census == null ? new double[cells.length] : takeCensus(census);
        for (int i = 0; i < cells.length; i++) {
            Household c = cells[i];
            int r = c.row();
            c.households = fresh[i];
            if (r >= rows) continue;
            // Clamped on the way back in, for the reason every other write to
             // a position is: a saved dust is still a dust. See moveStock().
            c.savings = Math.max(0, saved[r]);
            c.debt = Math.max(0, saved[rows + r]);
            // Former row lockout has no role in the share-based card ledger.
            if (current) {
                c.want        = saved[rows * 4 + r];
                c.planned     = saved[rows * 5 + r];
                c.interest    = saved[rows * 6 + r];
                c.subsistence = saved[rows * 7 + r];
            }
        }
        if (current) {
            plannedSpend = saved[rows * 8];
            hungryPeople = saved[rows * 8 + 1];
            totalPeople  = saved[rows * 8 + 2];
        }
        if (halves) {
            lastDelivered       = Math.max(0, Math.min(1, saved[rows * 8 + 3]));
            hungryAtFullShelves = Math.max(0, saved[rows * 8 + 4]);
        }
        // The last sale's baskets, from the measure this save's hunger was
        // struck on; restoreCells() overrides them where the save has them.
        for (Household c : cells) seedGroceries(c);
        measuredPeople = measuredAsItWas();
    }

    /**
     * The last sale's baskets for a household from a save before 0.7.43,
     * which carries the money measure its hunger was struck on: its plan
     * times the share the shops handed over, against subsistence - turned
     * into baskets by the same price on both sides. So the first month after
     * the load counts the hunger that save would have counted; the sale at
     * its bottom is the first at a price. No voucher was ever paid.
     */
    private void seedGroceries(Household c) {
        double n = c.subsistence > 0 ? c.baskets() : 0;
        double planned = c.subsistence > 0 ? c.planned / c.subsistence : 1;
        c.groceriesGot   = n * Math.max(0, Math.min(1, planned * lastDelivered));
        c.groceriesAsked = n * Math.max(0, Math.min(1, planned));
        c.groceriesNeed  = n;
        c.assistance     = 0;
    }

    /** The row array alone, with no census: the cells wait for the plan to count them. */
    public void restore(double[] saved) { restore(saved, null); }

    /**
     * The households' stocks and this month's working, in the new unit.
     *
     * Rates, lockouts, household counts and headcounts do not move; the
     * delivered share is a share.
     */
    public void redenominate(double scale) {
        for (int k = 0; k < TAX_FLOW_SLOTS; k++) if (k != GAINS_CALLS && k != DIV_CALLS) {
            taxFlows[k] *= scale; pendingTaxFlows[k] *= scale;
        }
        for (int c = 0; c < governmentClaim.length; c++) { governmentClaim[c] *= scale; departingTaxClaim[c] *= scale; }
        for (int r = 0; r < tableBenefits.length; r++) tableBenefits[r] *= scale;
        accountFee *= scale;
        minMove *= scale;
        moneyDust *= scale;
        lastWrittenOff *= scale;
        lastSeized *= scale;
        lastTakenAway *= scale;
        lastArrivedWith *= scale;
        lastUnfunded *= scale;
        lastUnfundedBeyondShopping *= scale;
        for (int k = 0; k < lastUnpaid.length; k++) lastUnpaid[k] *= scale;
        lastCardInterestKept *= scale;
        lastInstalmentKept *= scale;
        for (int r = 0; r < ROWS; r++) lastUnpaidRowFees[r] *= scale;
        lastUnsettledIncome *= scale;
        lastUnsettledFees *= scale;
        lastFeesToNobody *= scale;
        lastUnsettledShopping *= scale;
        lastUnsettledRent *= scale;
        lastParkingBilled *= scale;
        lastPowerBilled *= scale;
        for (int r = 0; r < lastPowerByRow.length; r++) lastPowerByRow[r] *= scale;
        scaleOwnerMonth(scale);
        // The flows' record and the estates are money; the households they counted are not (HS1).
        for (int k = 0; k < FLOW_KINDS; k++) lastFlowSavings[k] *= scale;
        lastEstateRepaid *= scale;
        lastEstateWrittenOff *= scale;
        lastEstatePassed *= scale;
        lastPoolSavings *= scale;
        lastStudentDebtTakenAway *= scale;
        lastBondsTakenAway *= scale;
        localPerUsd *= scale;
        plannedSpend *= scale;
        lastDepositInterest *= scale;
        lastCareSkipped *= scale;
        treatmentOnEi *= scale;
        unpaidTreatmentOnEi *= scale;
        // The grocer's prices and the vouchers paid are money (0.7.43); the
        // baskets they bought are not.
        satiationPrice *= scale;
        lastFoodAssistancePaid *= scale;
        lastMealSpend *= scale;
        lastLuxurySpend *= scale;
        lastCarsFinanced *= scale;
        lastCarLoanFees *= scale;
        lastUsedSpend *= scale;
        lastUsedFinanced *= scale;
        lastUsedLoanFees *= scale;
        lastUsedPrice *= scale;
        lastUsedNewPrice *= scale;
        // The homes' totals still waiting for the market are money too (HO1): cost, mortgage and arrears; the homes and the homes behind are counts.
        for (java.util.TreeMap<Household.HomeKey, Household.HomePosition> m : homesToEstate.values()) for (Household.HomePosition p : m.values()) p.money(scale);
        for (Household.HomePosition p : homesOutbound.values()) p.money(scale);
        for (java.util.TreeMap<Household.HomeKey, Household.HomePosition> m : homesSpare.values()) for (Household.HomePosition p : m.values()) p.money(scale);
        for (java.util.TreeMap<Household.HomeKey, Double> m : estateHomeCash.values()) m.replaceAll((k, v) -> v * scale);
        forEach(c -> c.redenominate(scale));
    }

    /** A stage's and a tier's single adults: the cell of those alone and the cell of their flatshares, for every pair of them (places in `cells`). */
    private int[][] flatshares() {
        if (flatshares == null) {
            java.util.List<int[]> pairs = new java.util.ArrayList<>();
            for (int i = 0; i < cells.length; i++) if (cells[i] instanceof WorkingHousehold w && w.shape() == FamilyStructure.SINGLE_ADULT)
                for (int j = 0; j < cells.length; j++) if (cells[j] instanceof WorkingHousehold f && f.shape() == FamilyStructure.SHARED_ADULTS
                        && f.tier() == w.tier() && f.stage() == w.stage()) pairs.add(new int[] {i, j});
            flatshares = pairs.toArray(new int[0][]);
        }
        return flatshares;
    }
    private int[][] flatshares;

    /** What the single adults of a pair hold, a position per adult of `adults`, is theirs who live alone, to a home each; the flats hold what is over that. */
    private void ownersAlone(HomeTable homes, int alone, int flat, double adults, double[] fresh) {
        double held = cells[alone].owners() * adults, room = fresh[alone], share = !(held > room * (1 + HOME_DUST)) ? 1 : room / held;
        if (!(adults > 0)) return;
        if (!(fresh[alone] > 0)) share = 0;
        if (!(fresh[flat] > 0)) share = 1;
        for (int k = 0; k < homes.kinds.length; k++) {
            Household.HomePosition p = homes.of[alone][k];
            if (p == null) continue;
            if (share < 1) homes.put(flat, k, p.scaled(adults * (1 - share) / fresh[flat]));
            homes.put(alone, k, share > 0 ? p.blend(adults * share / fresh[alone], null, 0) : new Household.HomePosition());
        }
    }

    /* =====================================================================
       HOMES OWNED (HO1)

       A cell's owners hold their homes as POSITIONS, by kind (Household.HomeKey): the homes, what they cost, the
       mortgage and its weights, and the arrears, each PER HOUSEHOLD of the cell like every other figure here. No home
       and no mortgage has an identity: a loan is dollars on its contract (HomeContracts), one for the loans of a month,
       a kind and a rate. A household that changes cell takes its homes and its loans on each contract at the cell's
       average, by the flows and the pool every stock moves by (moveHomes()); one that joins a flatshare had none.

       WHAT THE PEOPLE CANNOT TAKE WITH THEM IS CAPTURED, in totals, for the home market to settle the same month:
       an estate's homes (a household that dies alone: its mortgage is secured on the home and settled from its sale,
       not from the savings), the homes that leave the city (leavers, bankrupt leavers, what no cell claims) and the
       spare ones of households that became one (over a home a household of the cell).
       Nothing is lost on the way: for every kind and every field, the cells' totals before are the
       cells' totals after, plus the three captures. A couple's survivor keeps the home.
       A quote (housingCensusCells()) captures nothing.

       A HOME DESTROYED is its owners' no more and what was owed on it is (REV-HO1's second look, 3): a kind of its own
       (HomeKey.lost) that holds the loans, on their contracts, and what was behind, and no home. It is billed and paid as
       it was, defaults as an owner's arrears do (takeDefaults()) and is settled out of the savings of one who dies.
       ===================================================================== */

    /** Homes the people left behind, in totals (the position per household times the households that moved): `cell` is the source cell's key, and null for the homes that left the city. */
    public record HomeFlow(String cell, Household.HomeKey key, Household.HomePosition total, double cash) {
        public HomeFlow(String cell, Household.HomeKey key, Household.HomePosition total) { this(cell, key, total, 0); }
    }

    /** The loans' contracts (HO1): what a dollar first lent on each owes and pays, which the positions' loans are counted on. */
    private final HomeContracts homeContracts = new HomeContracts();
    public HomeContracts homeContracts() { return homeContracts; }

    /** This month's estates' homes by the source cell's key and the kind, in the order the flows struck them; the live ledger's only. */
    private final java.util.Map<String, java.util.TreeMap<Household.HomeKey, Household.HomePosition>> homesToEstate = new java.util.LinkedHashMap<>();
    /** ...and the homes that left the city, by kind. */
    private final java.util.TreeMap<Household.HomeKey, Household.HomePosition> homesOutbound = new java.util.TreeMap<>();
    /** ...and the homes a cell had over one a household once its people had moved, by the cell's key and the kind. */
    private final java.util.Map<String, java.util.TreeMap<Household.HomeKey, Household.HomePosition>> homesSpare = new java.util.LinkedHashMap<>();
    /** ...and the homes the month's stage movers carried into a cell, by its key and the kind, a count (HO2: takeStageMoves()). */
    private final java.util.Map<String, java.util.TreeMap<Household.HomeKey, Double>> stageMoved = new java.util.LinkedHashMap<>();

    /** Founding-money slack for spending and amounts recovered from a save. */
    private static final double MONEY_DUST = 1e-9;
    private double moneyDust = MONEY_DUST;

    void seedMoneyTolerance(double unit) {
        moneyDust = MONEY_DUST / unit;
    }

    /** How far, relative to the figure, a total taken apart into households and put back may differ before addHomes() or a restore calls it more than there is. */
    private static final double HOME_DUST = 1e-9;

    /** ...and what the estates had to pay on the homes they had lost. */
    private final java.util.Map<String, java.util.TreeMap<Household.HomeKey, Double>> estateHomeCash = new java.util.LinkedHashMap<>();

    /** An estate's homes: `households` of the cell's, and what they leave to pay on one lost. The capture is of sums: a loan called is owed, on no schedule. */
    private void captureEstateHomes(String cell, Household.HomeKey key, Household.HomePosition p, double households, double cash) {
        if (!(households > 0)) return;
        homesToEstate.computeIfAbsent(cell, k -> new java.util.TreeMap<>()).computeIfAbsent(key, k -> new Household.HomePosition()).addSums(p, households);
        if (cash > 0) estateHomeCash.computeIfAbsent(cell, k -> new java.util.TreeMap<>()).merge(key, cash, Double::sum);
    }

    /** Leavers' homes: `households` of a cell's (package: HomeMarketCheck makes a leaver's). */
    void captureOutboundHomes(Household.HomeKey key, Household.HomePosition p, double households) {
        if (!(households > 0) || p.isEmpty()) return;
        homesOutbound.computeIfAbsent(key, k -> new Household.HomePosition()).addSums(p, households);
    }

    /** A cell's spare homes: what `households` of it would hold, which is what it has over one a household. Sums, as the others are: the loans are repaid at the sale. */
    private void captureSpareHomes(String cell, Household.HomeKey key, Household.HomePosition p, double households) {
        if (!(households > 0) || p.isEmpty()) return;
        homesSpare.computeIfAbsent(cell, k -> new java.util.TreeMap<>()).computeIfAbsent(key, k -> new Household.HomePosition()).addSums(p, households);
    }

    /**
     * Where the people of a cell are, in shares that come to one: the cell, while it has any; else the cells of its row, by their grown-ups, as the
     * census's change places them first; else the city's. Nothing when there is nobody. What an emptied cell is owed and owes goes by them (HomeMarket's
     * spare homes, which a cell of two or three households may be empty of before they sell). A cell the city has not, as a save could name, has no
     * row: the city's.
     */
    java.util.Map<String, Double> whereTheyAre(String cell) {
        Household c = cellByKey(cell);
        if (c != null && c.households > 0) return java.util.Map.of(c.key(), 1.0);
        for (boolean row : new boolean[] {true, false}) {
            if (row && c == null) continue;
            java.util.Map<String, Double> shares = new java.util.LinkedHashMap<>();
            double all = 0;
            for (Household h : cells) if (h.households > 0 && h.grownUps() > 0 && (!row || h.stockGroup() == c.stockGroup())) all += h.households * h.grownUps();
            if (!(all > 0)) continue;
            for (Household h : cells) if (h.households > 0 && h.grownUps() > 0 && (!row || h.stockGroup() == c.stockGroup())) shares.put(h.key(), h.households * h.grownUps() / all);
            return shares;
        }
        return java.util.Map.of();
    }

    /**
     * HO2: the homes the month's stage movers carried into each cell (MOVING_UP, RETIRING, AGEING_ON: isStageMove()), by the cell's key and the
     * kind, a count; the moves cleared. The market reads them in the same month (HomeMarket.trades()) and asks whether the stage they came into
     * would live in them: nothing is saved, because a month that strikes them takes them before it ends.
     */
    public java.util.Map<String, java.util.TreeMap<Household.HomeKey, Double>> takeStageMoves() {
        java.util.Map<String, java.util.TreeMap<Household.HomeKey, Double>> out = new java.util.LinkedHashMap<>(stageMoved);
        stageMoved.clear();
        return out;
    }

    /** Whether a flow is a household moving into another stage of its life (HO2): the young turning 35, the established retiring, the seniors turning elders. */
    static boolean isStageMove(int kind) { return kind == MOVING_UP || kind == RETIRING || kind == AGEING_ON; }

    /**
     * HO2: `homes` of a cell's homes of one kind put up to trade, as a share of the kind (its loans, its arrears and its cost with them, the
     * cell's average, as every capture is), in totals; the share stays the cell's no more. Null when the cell has none of the kind. The loans
     * are repaid at the sale, as a spare home's are: the bank keeps them on its book until then.
     */
    public HomeFlow tradeHomes(String cell, Household.HomeKey key, double homes) {
        Household c = cellByKey(cell);
        Household.HomePosition p = c == null || key.lost() ? null : c.homes.get(key);
        if (p == null || !(p.homes > 0) || !(c.households > 0) || !(homes > 0)) return null;
        double held = p.homes * c.households, f = homes >= held * (1 - HOME_DUST) ? 1 : homes / held;
        Household.HomePosition total = new Household.HomePosition().addSums(p, f * c.households);
        if (f == 1) c.homes.remove(key);
        else p.blend(1 - f, null, 0);
        return new HomeFlow(cell, key, total);
    }

    /** The homes a cell's households had over one each, in totals with their cell, and the capture cleared: the home market sells them for it. */
    public java.util.List<HomeFlow> takeHomesSpare() {
        java.util.List<HomeFlow> out = new java.util.ArrayList<>();
        for (java.util.Map.Entry<String, java.util.TreeMap<Household.HomeKey, Household.HomePosition>> e : homesSpare.entrySet())
            for (java.util.Map.Entry<Household.HomeKey, Household.HomePosition> k : e.getValue().entrySet()) out.add(new HomeFlow(e.getKey(), k.getKey(), k.getValue()));
        homesSpare.clear();
        return out;
    }

    /** The homes the month's estates left (a household that died alone), in totals with their source cell, and the capture cleared: the home market sells them. */
    public java.util.List<HomeFlow> takeHomesToEstate() {
        java.util.List<HomeFlow> out = new java.util.ArrayList<>();
        for (java.util.Map.Entry<String, java.util.TreeMap<Household.HomeKey, Household.HomePosition>> e : homesToEstate.entrySet())
            for (java.util.Map.Entry<Household.HomeKey, Household.HomePosition> k : e.getValue().entrySet())
                out.add(new HomeFlow(e.getKey(), k.getKey(), k.getValue(),
                        estateHomeCash.containsKey(e.getKey()) ? estateHomeCash.get(e.getKey()).getOrDefault(k.getKey(), 0.0) : 0));
        homesToEstate.clear();
        estateHomeCash.clear();
        return out;
    }

    /** The homes that left the city (leavers, bankrupt leavers, what no cell claimed, an ownerless cell's), in totals with no cell, and the capture cleared. */
    public java.util.List<HomeFlow> takeHomesOutbound() {
        java.util.List<HomeFlow> out = new java.util.ArrayList<>();
        for (java.util.Map.Entry<Household.HomeKey, Household.HomePosition> k : homesOutbound.entrySet())
            out.add(new HomeFlow(null, k.getKey(), k.getValue()));
        homesOutbound.clear();
        return out;
    }

    private Household homeCell(String cell) {
        Household c = cellByKey(cell);
        if (c == null) throw new IllegalArgumentException("No household cell " + cell);
        return c;
    }

    private static void checkHomeAmounts(Household.HomePosition p, String what) { checkHomeAmounts(p, what, 0); }

    /** ...and less than nothing only by `slack`, what a subtraction of two equal sums leaves in a saved row (HOME_DUST). */
    private static void checkHomeAmounts(Household.HomePosition p, String what, double slack) {
        for (int k = 0; k < Household.HomePosition.FIELDS; k++) {
            double v = p.field(k);
            if (!Double.isFinite(v) || v < -slack) throw new IllegalArgumentException(what + " field " + k + " is " + v);
        }
        if (p.lent != null) for (double v : p.lent) if (!Double.isFinite(v) || v < 0) throw new IllegalArgumentException(what + " loan is " + v);
    }

    /**
     * A purchase: `total` homes of one kind (totals, not per household) go to the cell's owners, at the cell's average,
     * and the cash they paid comes out of the cell's savings. Refused (nothing changes) for an unknown or empty cell, a
     * figure that is negative or not finite, a balance or a payment that is not its loans' on their contracts
     * (HomePosition.lend()), more cash than the cell has saved, or more homes than the cell has households to own them.
     */
    public void addHomes(String cell, Household.HomeKey key, Household.HomePosition total, double cashFromSavings) { addHomes(cell, key, total, cashFromSavings, 0); }

    /**
     * ...and as a stage's traders buy (HO2, REV-HO2's delta): `leaving` of the cell's homes (totals), its traders' old ones, which the market
     * sells once this purchase is booked (HomeMarket.closeBatch()), count as gone from the room its households have to own homes.
     */
    public void addHomes(String cell, Household.HomeKey key, Household.HomePosition total, double cashFromSavings, double leaving) {
        Household c = homeCell(cell);
        if (key == null || total == null) throw new IllegalArgumentException("No home to add");
        checkHomeAmounts(total, "A home purchase's");
        Household.HomePosition on = total.copy();
        on.restate(homeContracts, key.insured());
        if (Math.abs(on.balance - total.balance) > HOME_DUST * total.balance || Math.abs(on.payment - total.payment) > HOME_DUST * total.payment)
            throw new IllegalArgumentException("A home purchase owes " + total.balance + " and its contracts " + on.balance);
        if (!Double.isFinite(cashFromSavings) || cashFromSavings < 0) throw new IllegalArgumentException("A home purchase's cash is " + cashFromSavings);
        double h = c.households;
        if (!(h > 0)) throw new IllegalArgumentException("Cell " + cell + " has no households to own a home");
        double have = c.savings * h;
        if (cashFromSavings > have * (1 + HOME_DUST)) throw new IllegalArgumentException("Cell " + cell + " has saved " + have + ", not " + cashFromSavings);
        if (c.owners() + (total.homes - Math.max(0, leaving)) / h > 1 + HOME_DUST)
            throw new IllegalArgumentException("Cell " + cell + " has no households left to own " + total.homes + " more homes");
        Household.HomePosition add = total.scaled(1 / h);
        if (!add.isEmpty()) {
            c.homes.computeIfAbsent(key, k -> new Household.HomePosition()).addScaled(add, 1);      // its sums are its loans' (asked above), so the two together are
        }
        c.savings = Math.max(0, c.savings - cashFromSavings / h);
    }

    /**
     * The homes in arrears that default: `rate` of the homes behind, in every cell. Each takes its share of the
     * position's homes, cost, mortgage and weights, and rate of what is owed (the arrears belong to the homes behind);
     * the cell's shut-out share rises by the households that defaulted, capped at 1: they rent, shut out of credit as
     * a card charge-off is. One who still owes on a home lost is behind, and defaults, the same way (HomeKey.lost: no home
     * goes with it). What comes to less than a rounding of a home in a cell (HOME_DUST) waits: half of a small city's rows have a
     * billionth of a home behind, each of them a foreclosure and a sale a month (AP11). Returns what was taken, in totals with its
     * source cell, for the home market to sell or to write off.
     */
    public java.util.List<HomeFlow> takeDefaults(double rate) {
        return takeDefaults(rate, rate);
    }

    /**
     * ...at one rate for the positions on an insured mortgage (their HomeKey's insured flag) and another for the rest: a bank that passes
     * on the risk of loans with no insurer makes worse ones (LP1, LoanPackage.LAX_PD).
     */
    public java.util.List<HomeFlow> takeDefaults(double insuredRate, double uninsuredRate) {
        return takeDefaults(insuredRate, uninsuredRate, null);
    }

    /**
     * ...and, on an uninsured mortgage, a rate of each contract's own: `tilt` is what the uninsured rate is times, for the contract of each
     * place from homeContracts().first(false) (LoanPackage.Book.laxTilt(), at the laxity it was made at: a prudent vintage does not default at
     * a lax one's rate, nor a lax one at a prudent book's); null for none. A position whose contracts all have one tilt defaults as one at the
     * uninsured rate times it. One whose contracts differ defaults at the rate of their mean tilt, weighed by what is owed on each, and each
     * contract loses a share of its own loans (tilt over the mean, times the position's), so that the shares weighed by balance are the position's
     * (LP1).
     */
    public java.util.List<HomeFlow> takeDefaults(double insuredRate, double uninsuredRate, double[] tilt) {
        for (double r : new double[] {insuredRate, uninsuredRate})
            if (!Double.isFinite(r) || r < 0 || r > 1) throw new IllegalArgumentException("A default rate is " + r);
        boolean flat = true;                                                              // no tilt, or every contract at one (a city that never sold: all 1)
        if (tilt != null) for (double t : tilt) {
            if (!Double.isFinite(t) || t < 0) throw new IllegalArgumentException("A default tilt is " + t);
            flat &= t == 1;
        }
        if (flat) tilt = null;
        java.util.List<HomeFlow> out = new java.util.ArrayList<>();
        if (insuredRate == 0 && uninsuredRate == 0) return out;
        double[] shares = null;                                                           // each contract's share of its loans that goes, in a position whose tilts differ
        for (Household c : cells) {
            if (!(c.households > 0)) continue;
            double defaulted = 0;
            String cell = c.key();
            for (java.util.Iterator<java.util.Map.Entry<Household.HomeKey, Household.HomePosition>> it = c.homes.entrySet().iterator(); it.hasNext(); ) {
                java.util.Map.Entry<Household.HomeKey, Household.HomePosition> e = it.next();
                Household.HomePosition p = e.getValue();
                double held = e.getKey().lost() ? p.lost : p.homes;
                if (!(p.behind > 0) || !(held > 0)) continue;
                double rate = e.getKey().insured() ? insuredRate : uninsuredRate, mean = 1;
                boolean mixed = false;
                if (tilt != null && !e.getKey().insured()) {
                    double[] t = p.tiltOf(homeContracts, false, tilt);                    // mean, lowest, highest
                    mixed = t[2] > t[1];
                    mean = mixed ? t[0] : t[1];
                    rate = Math.min(1, uninsuredRate * mean);
                }
                double g = rate * p.behind, share = Math.min(1, g / held);
                if (!(g * c.households > HOME_DUST)) continue;                    // a rounding of a home: it stays behind, and is cured or grows
                Household.HomePosition gone;
                if (mixed) {
                    if (shares == null) shares = new double[tilt.length];
                    int at = p.from - homeContracts.first(false);
                    for (int i = 0; i < p.lent.length; i++) {
                        int j = at + i;
                        if (j >= 0 && j < tilt.length) shares[j] = share >= 1 ? 1 : Math.min(1, share * tilt[j] / mean);
                    }
                    gone = p.takeDefaultByContract(g, rate, e.getKey().lost(), homeContracts, false, shares);
                } else gone = p.takeDefault(g, share, rate, e.getKey().lost());
                if (p.isEmpty()) it.remove();
                defaulted += g;
                out.add(new HomeFlow(cell, e.getKey(), gone.blend(c.households, null, 0)));
            }
            if (defaulted > 0) c.shutOut = Math.min(1, c.shutOut + defaulted);
        }
        return out;
    }

    /**
     * Homes of a recipe destroyed (HO1; HomeMarket.destroyed()): the share of every cell's positions in it that goes, every total of it in
     * that share, its loans too, and what went, in totals with its source cell. Nothing is paid here: the market pays what it can of what is
     * owed on them, and what it cannot stays owed (oweOnLost()).
     */
    java.util.List<HomeFlow> loseHomes(int recipe, double share) {
        if (!Double.isFinite(share) || share < 0 || share > 1) throw new IllegalArgumentException("A share of homes lost is " + share);
        java.util.List<HomeFlow> out = new java.util.ArrayList<>();
        if (share == 0) return out;
        for (Household c : cells) for (java.util.Iterator<java.util.Map.Entry<Household.HomeKey, Household.HomePosition>> it = c.homes.entrySet().iterator(); it.hasNext(); ) {
            java.util.Map.Entry<Household.HomeKey, Household.HomePosition> e = it.next();
            if (e.getKey().recipe() != recipe || e.getKey().lost()) continue;
            Household.HomePosition p = e.getValue(), gone = p.scaled(share);
            gone.restate(homeContracts, e.getKey().insured());
            if (share == 1) it.remove();
            else {
                e.setValue(p.scaled(1 - share));
                e.getValue().restate(homeContracts, e.getKey().insured());
            }
            if (c.households > 0 && gone.homes > 0) out.add(new HomeFlow(c.key(), e.getKey(), gone.scaled(c.households)));
        }
        return out;
    }

    /**
     * ...and what is still owed on them, a total: a personal debt of the households whose homes they were (REV-HO1's second look, 3). The same loans on
     * the same contracts - the rate, the months left, the payment on what is left - and what was behind. They are not shut out of credit for it: that is a
     * default's, if it comes to one.
     */
    void oweOnLost(String cell, Household.HomeKey key, Household.HomePosition total) {
        Household c = homeCell(cell);
        if (!key.lost() || !(c.households > 0) || total.homes > 0) throw new IllegalArgumentException("Not a lost home's debt: " + key + " in " + cell);
        checkHomeAmounts(total, "A lost home's debt");
        if (!(total.owed() > 0)) return;
        c.homes.computeIfAbsent(key, k -> new Household.HomePosition()).addScaled(total, 1 / c.households).restate(homeContracts, key.insured());
    }

    /** What some of a cell's households pay out of their savings, a total: no more than `households` of them have saved. Returns what was paid. */
    double payFromSavings(String cell, double amount, double saved) {
        Household c = homeCell(cell);
        if (!(amount > 0) || !(c.households > 0)) return 0;
        double paid = Math.min(Math.min(amount, Math.max(0, saved)), Math.max(0, c.savings) * c.households);
        c.savings = Math.max(0, c.savings - paid / c.households);
        return paid;
    }

    /** A defaulted seller's surplus: the amount, shared over the cell's households, into their savings. */
    public void receiveCash(String cell, double amount) {
        Household c = homeCell(cell);
        if (!Double.isFinite(amount) || amount < 0) throw new IllegalArgumentException("Cash to receive is " + amount);
        if (!(c.households > 0)) throw new IllegalArgumentException("Cell " + cell + " has no households to receive cash");
        c.savings += amount / c.households;
    }

    /**
     * An estate's net home proceeds, paid as passOn() pays the cash of an estate: to the heirs of the source cell's tier
     * and stage first, then the tier's, then the city's working households, by grown-ups; with none, to the custody.
     */
    public void receiveEstateCash(String cell, double amount) {
        receiveEstateCash(java.util.Collections.singletonMap(cell, amount));
    }

    /**
     * Several cells' estate cash, each paid as receiveEstateCash(cell, amount) pays it, in the map's order: the census and the one stock
     * a dollar estate moves (the savings; the others have no part in it) are built once for the month's whole list, not once per cell.
     * Every cell and amount is checked before any is paid.
     */
    public void receiveEstateCash(java.util.Map<String, Double> amounts) {
        Household[] sources = new Household[amounts.size()];
        double[] sums = new double[sources.length];
        int n = 0;
        for (java.util.Map.Entry<String, Double> a : amounts.entrySet()) {
            sources[n] = homeCell(a.getKey());
            double amount = a.getValue();
            if (!Double.isFinite(amount) || amount < 0) throw new IllegalArgumentException("Estate cash to receive is " + amount);
            sums[n++] = amount;
        }
        double[] b = null;
        java.util.List<Stock> savings = null;
        for (int k = 0; k < n; k++) {
            if (sums[k] == 0) continue;
            Household src = sources[k];
            PayTier tier = src instanceof WorkingHousehold w ? w.tier()
                    : src instanceof UnemployedHousehold ? PayTier.values()[src.stockGroup()]
                    : src instanceof RetiredHousehold r ? r.formerTier() : null;      // none: the city's working households
            int heirsAt = heirsOf(src);
            AdultStage heirs = heirsAt < 0 ? null : AdultStage.values()[heirsAt];
            if (b == null) {
                b = new double[cells.length];
                for (int i = 0; i < b.length; i++) b[i] = cells[i].households;
                savings = java.util.List.of(savingsStock());
            }
            double[] e = { sums[k] };
            if (!heirsTake(e, tier, heirs, b, savings)) {
                if (custody == null) throw new IllegalStateException("No receiving owner for an unclaimed estate");
                passToCustody(e, savings, false);
            }
        }
    }

    /** One cell's owned homes in a save, PER HOUSEHOLD of the cell (Gson-friendly: public fields, no constructor). */
    public static final class HomeRow {
        public String cell;
        public int recipe;
        public String dwelling;
        public boolean insured, lost;
        public double homes, basis, behind, owedLoan, owedFee, owedTax, owedCost, latePrincipal, lateRate, lostHomes;
        /** The dollars first lent on the kind's contracts from `from` on (DataSave's homeContracts are the contracts); none without a loan. */
        public int from;
        @com.google.gson.annotations.JsonAdapter(Packed.class) public double[] lent;
        /** What each of them is times, and the sums over the loans as they stood (none in a row without a loan, or an edited one's: struck from the loans then). */
        public double unit, balance, rateWeight, payment;
    }

    /**
     * A row's contracts as one Base64 string of their doubles' bits, in order (HO1): a city of owners holds up to 360 in each of some thousands of
     * rows, and the save wrote each on its own line (24 MB of a 35 MB save at month 913; packed, less than half).
     */
    static final class Packed extends com.google.gson.TypeAdapter<double[]> {
        @Override public void write(com.google.gson.stream.JsonWriter out, double[] v) throws java.io.IOException {
            if (v == null) { out.nullValue(); return; }
            java.nio.ByteBuffer bytes = java.nio.ByteBuffer.allocate(v.length * Double.BYTES);
            for (double d : v) bytes.putDouble(d);
            out.value(java.util.Base64.getEncoder().encodeToString(bytes.array()));
        }
        @Override public double[] read(com.google.gson.stream.JsonReader in) throws java.io.IOException {
            if (in.peek() == com.google.gson.stream.JsonToken.NULL) { in.nextNull(); return null; }
            try {
                byte[] bytes = java.util.Base64.getDecoder().decode(in.nextString());
                if (bytes.length % Double.BYTES != 0) throw new com.google.gson.JsonParseException("A home row's loans are cut short");
                java.nio.ByteBuffer b = java.nio.ByteBuffer.wrap(bytes);
                double[] v = new double[bytes.length / Double.BYTES];
                for (int i = 0; i < v.length; i++) v[i] = b.getDouble();
                return v;
            } catch (IllegalArgumentException e) { throw new com.google.gson.JsonParseException("A home row's loans cannot be read", e); }
        }
    }

    /** Every position in the cells, per household, cell by cell and kind by kind, for the save. */
    public java.util.List<HomeRow> homePositionsForSave() {
        java.util.List<HomeRow> rows = new java.util.ArrayList<>();
        for (Household c : cells) for (java.util.Map.Entry<Household.HomeKey, Household.HomePosition> e : c.homes.entrySet()) {
            HomeRow r = new HomeRow();
            r.cell = c.key(); r.recipe = e.getKey().recipe(); r.dwelling = e.getKey().dwelling(); r.insured = e.getKey().insured(); r.lost = e.getKey().lost();
            Household.HomePosition p = e.getValue();
            r.homes = p.homes; r.basis = p.basis; r.behind = p.behind; r.lostHomes = p.lost;
            r.owedLoan = p.owedLoan; r.owedFee = p.owedFee; r.owedTax = p.owedTax; r.owedCost = p.owedCost;
            r.latePrincipal = p.latePrincipal; r.lateRate = p.lateRate;
            if (p.lent != null) { r.from = p.from; r.lent = p.lent.clone(); r.unit = p.unit; }
            r.balance = p.balance; r.rateWeight = p.rateWeight; r.payment = p.payment;
            rows.add(r);
        }
        return rows;
    }

    /**
     * Loads the positions a save held, replacing every cell's: the whole list is checked first and nothing changes
     * if any row is refused (an unknown cell, a figure negative or not finite, a loan on a contract the list has not, a cell with
     * more homes than households). Rows of one cell and kind are one position. Null clears them all.
     */
    public void restoreHomePositions(java.util.List<HomeRow> rows, java.util.List<HomeContracts.Contract> contracts) {
        HomeContracts on = new HomeContracts();
        on.restore(contracts);
        java.util.Map<String, java.util.TreeMap<Household.HomeKey, Household.HomePosition>> loaded = new java.util.LinkedHashMap<>();
        if (rows != null) for (HomeRow r : rows) {
            if (r == null) throw new IllegalArgumentException("A home row is missing");
            Household c = homeCell(r.cell);
            if (r.dwelling == null) throw new IllegalArgumentException("A home row of " + r.cell + " has no dwelling");
            Household.HomePosition p = new Household.HomePosition();
            p.homes = r.homes; p.basis = r.basis; p.behind = r.behind; p.lost = r.lostHomes;
            p.owedLoan = r.owedLoan; p.owedFee = r.owedFee; p.owedTax = r.owedTax; p.owedCost = r.owedCost;
            p.latePrincipal = r.latePrincipal; p.lateRate = r.lateRate;
            if (r.lent != null && r.lent.length > 0) {
                p.from = r.from; p.lent = r.lent.clone();
                if (!Double.isFinite(r.unit) || r.unit < 0) throw new IllegalArgumentException("A home row of " + r.cell + " has loans times " + r.unit);
                p.unit = r.unit > 0 ? r.unit : 1;
                for (int i = 0; i < p.lent.length; i++) if (p.lent[i] != 0 && on.get(r.insured, r.from + i) == null)
                    throw new IllegalArgumentException("A home row of " + r.cell + " has a loan on contract " + (r.from + i) + ", which is none");
            }
            p.balance = r.balance; p.rateWeight = r.rateWeight; p.payment = r.payment;
            checkHomeAmounts(p, "A home row of " + r.cell, HOME_DUST);
            loaded.computeIfAbsent(c.key(), k -> new java.util.TreeMap<>())
                    .merge(new Household.HomeKey(r.recipe, r.dwelling, r.insured, r.lost), p, (held, more) -> held.addScaled(more, 1));
        }
        for (java.util.Map.Entry<String, java.util.TreeMap<Household.HomeKey, Household.HomePosition>> e : loaded.entrySet()) {
            double owners = 0;
            for (Household.HomePosition p : e.getValue().values()) owners += p.homes;
            if (owners > 1 + HOME_DUST) throw new IllegalArgumentException("Cell " + e.getKey() + " has " + owners + " homes per household");
        }
        for (Household c : cells) c.homes.clear();
        homeContracts.restore(contracts);
        for (java.util.Map.Entry<String, java.util.TreeMap<Household.HomeKey, Household.HomePosition>> e : loaded.entrySet()) {
            Household c = cellByKey(e.getKey());
            for (java.util.Map.Entry<Household.HomeKey, Household.HomePosition> k : e.getValue().entrySet())
                if (!k.getValue().isEmpty()) c.homes.put(k.getKey(), k.getValue());
        }
        // the sums a save held, to the bit, so a city loaded plays as it would have; struck from the loans where they are not the loans' (a row with none of them)
        for (Household c : cells) for (java.util.Map.Entry<Household.HomeKey, Household.HomePosition> e : c.homes.entrySet()) {
            Household.HomePosition p = e.getValue(), struck = p.copy();
            struck.restate(homeContracts, e.getKey().insured());
            if (!close(p.balance, struck.balance) || !close(p.rateWeight, struck.rateWeight) || !close(p.payment, struck.payment)) p.restate(homeContracts, e.getKey().insured());
        }
    }

    private boolean close(double held, double struck) {
        return Math.abs(held - struck) <= HOME_DUST * Math.max(Math.abs(struck), moneyDust);
    }

    /* ----- the owners' bills (HO1) -----
       Each month's settlement bills every position of the cell as it opens: the mortgages' own level payments (the sum of its loans' on their
       contracts, the interest on what each owes first and the rest of it principal), and per home the unit charges Game struck last month (tax to the treasury, the common fee to the recipe's account, the
       private costs to Real Estate), and a share (HomeMarket.CURE) of everything already owed. They are fixed bills with the fees. What the
       cell's owners could not fund (their share of its unfunded hole, capped at the bill) is not paid to anybody: it becomes arrears on the
       positions (the interest, the charges and the principal due, all of it owed beside the loans' schedule; homes behind) and leaves the unfunded
       line, since no recipient booked it. The rest is paid in the same proportion by every part, and recorded by recipient for Game to post. */

    /** The charge per home of a kind that the owners are billed this month (HomeMarket's unit charges struck last month): none for a kind the market has no row for. */
    private java.util.function.Function<Household.HomeKey, HomeMarket.Charge> homeCharges = k -> null;
    /** ...and the rate a renewing contract reprices to today, insured or not (Bank.homeMortgageRate at the policy rate): none keeps each contract's own. */
    private java.util.function.ToDoubleFunction<Boolean> homeRate = null;

    /** Sets where the owners' unit charges and the day's mortgage rate come from: Game sets them before each settlement. Null charges are none. */
    public void setHomeTerms(java.util.function.Function<Household.HomeKey, HomeMarket.Charge> charges, java.util.function.ToDoubleFunction<Boolean> rate) {
        this.homeCharges = charges == null ? k -> null : charges;
        this.homeRate = rate;
    }

    /** One position's bill for the month, per household of its cell: the loans' payments split into interest and principal, the unit charges on its homes, and the cure of what is owed. */
    private static final class OwnerLine {
        final Household.HomeKey key;
        final Household.HomePosition p;
        final double interest, principal, tax, fee, cost, cureLate, cureLoan, cureTax, cureFee, cureCost, cure;
        OwnerLine(Household.HomeKey key, Household.HomePosition p, HomeMarket.Charge ch) {
            this.key = key; this.p = p;
            interest = Math.max(0, p.rateWeight) / 12;
            // what is scheduled: the payments less the interest on what the contracts owe (the overdue principal bears interest beside them)
            principal = Math.max(0, Math.min(p.balance - p.latePrincipal, p.payment - (p.rateWeight - p.lateRate) / 12));
            tax = ch == null ? 0 : p.homes * ch.tax();
            fee = ch == null ? 0 : p.homes * ch.fee();
            cost = ch == null ? 0 : p.homes * ch.ownerCost();
            cure = key.lost() && !(p.balance > p.latePrincipal) ? 1 : HomeMarket.CURE;       // a lost home's loans repaid, what was behind is due
            cureLate = cure * p.latePrincipal; cureLoan = cure * p.owedLoan; cureTax = cure * p.owedTax;
            cureFee = cure * p.owedFee; cureCost = cure * p.owedCost;
        }
        double total() { return interest + principal + tax + fee + cost + cureLate + cureLoan + cureTax + cureFee + cureCost; }
    }

    private java.util.List<OwnerLine> ownerLinesOf(Household c) {
        java.util.List<OwnerLine> out = new java.util.ArrayList<>();
        for (java.util.Map.Entry<Household.HomeKey, Household.HomePosition> e : c.homes.entrySet()) {
            Household.HomePosition p = e.getValue();
            if (!(p.homes > 0) && !(p.owed() > 0)) continue;
            OwnerLine l = new OwnerLine(e.getKey(), p, homeCharges.apply(e.getKey()));
            if (l.total() > 0) out.add(l);
        }
        return out;
    }

    /** What a cell's owners were billed this month per household of the cell, by cell: the housing quote leaves it out of the renters' fixed bills. */
    private final java.util.Map<String, Double> ownerBill = new java.util.HashMap<>();
    /** The month's owner bills paid, totals over the households: the bank's principal and interest by whether the loan is insured, the treasury's tax, the common accounts' fees by recipe, Real Estate's costs. */
    private final double[] ownerPrincipalPaid = new double[2], ownerInterestPaid = new double[2];
    private double ownerTaxPaid, ownerBilled;
    private final ByRecipe ownerFeesPaid = new ByRecipe(), ownerCostsPaid = new ByRecipe();

    /** A sum of money a recipe, by its id. */
    private static final class ByRecipe {
        private double[] sum = new double[0];
        private boolean[] has = new boolean[0];
        void add(int recipe, double v) {
            if (recipe >= sum.length) { sum = java.util.Arrays.copyOf(sum, recipe + 1); has = java.util.Arrays.copyOf(has, recipe + 1); }
            sum[recipe] += v;
            has[recipe] = true;
        }
        void clear() { sum = new double[0]; has = new boolean[0]; }
        void scale(double f) { for (int i = 0; i < sum.length; i++) sum[i] *= f; }
        double total() { double t = 0; for (int i = 0; i < sum.length; i++) if (has[i]) t += sum[i]; return t; }
        java.util.TreeMap<Integer, Double> map() {
            java.util.TreeMap<Integer, Double> m = new java.util.TreeMap<>();
            for (int i = 0; i < sum.length; i++) if (has[i]) m.put(i, sum[i]);
            return m;
        }
    }

    /** ...and not paid (arrears, never booked by a recipient): the interest, the principal that stays in the balance, the tax, the fees and the costs, totals. */
    private double unpaidInterest, unpaidPrincipal, unpaidTax, unpaidFees, unpaidCosts;

    private void clearOwnerMonth() {
        ownerBill.clear();
        java.util.Arrays.fill(ownerPrincipalPaid, 0);
        java.util.Arrays.fill(ownerInterestPaid, 0);
        ownerTaxPaid = ownerBilled = 0;
        ownerFeesPaid.clear();
        ownerCostsPaid.clear();
        unpaidInterest = unpaidPrincipal = unpaidTax = unpaidFees = unpaidCosts = 0;
    }

    private void scaleOwnerMonth(double scale) {
        for (java.util.Map.Entry<String, Double> e : ownerBill.entrySet()) e.setValue(e.getValue() * scale);
        for (int k = 0; k < 2; k++) { ownerPrincipalPaid[k] *= scale; ownerInterestPaid[k] *= scale; }
        ownerTaxPaid *= scale; ownerBilled *= scale;
        ownerFeesPaid.scale(scale);
        ownerCostsPaid.scale(scale);
        unpaidInterest *= scale; unpaidPrincipal *= scale; unpaidTax *= scale; unpaidFees *= scale; unpaidCosts *= scale;
    }

    /**
     * Pays a cell's owner bills after its settlement: the unpaid part is the lesser of the bill and the cell's unfunded hole past its
     * `shopping` (REV-HL2 r3: the family goes without at the shops before it misses its mortgage, the first of the priority debts, as
     * spreadUnfunded() lays the rest) times the share
     * of its households that were billed (the hole is spread over its households), the paid fraction f of every part is recorded for its
     * recipient, and the rest is arrears (the interest, tax, fee and cost owed, and the principal overdue at its own rate; homes behind rise
     * with the share unpaid and fall as the owed is cured). The contracts' month is the whole city's, after the cells' (homeMonth()).
     */
    private void payOwnerBills(Household c, java.util.List<OwnerLine> lines, double bill, double shopping) {
        double unpaid = Math.min(bill, Math.max(0, c.unfunded - Math.max(0, shopping)) * Math.min(1, c.owners() + c.owingOnLost()));
        double f = bill > 0 ? Math.max(0, Math.min(1, 1 - unpaid / bill)) : 1;
        double hh = c.households;
        for (OwnerLine l : lines) {
            Household.HomePosition p = l.p;
            int ins = l.key.covered() ? 1 : 0;
            ownerPrincipalPaid[ins] += hh * f * (l.principal + l.cureLate);
            ownerInterestPaid[ins] += hh * f * (l.interest + l.cureLoan);
            ownerTaxPaid += hh * f * (l.tax + l.cureTax);
            ownerCostsPaid.add(l.key.recipe(), hh * f * (l.cost + l.cureCost));
            ownerFeesPaid.add(l.key.recipe(), hh * f * (l.fee + l.cureFee));
            ownerBilled += hh * l.total();
            unpaidInterest += hh * (1 - f) * (l.interest + l.cureLoan);
            unpaidPrincipal += hh * (1 - f) * (l.principal + l.cureLate);
            unpaidTax += hh * (1 - f) * (l.tax + l.cureTax);
            unpaidFees += hh * (1 - f) * (l.fee + l.cureFee);
            unpaidCosts += hh * (1 - f) * (l.cost + l.cureCost);
            // the arrears: what was not paid of this month's payment and charges joins what is owed, and the cure takes its share off
            p.owedLoan = Math.max(0, p.owedLoan + (1 - f) * l.interest - f * l.cureLoan);
            p.owedTax = Math.max(0, p.owedTax + (1 - f) * l.tax - f * l.cureTax);
            p.owedFee = Math.max(0, p.owedFee + (1 - f) * l.fee - f * l.cureFee);
            p.owedCost = Math.max(0, p.owedCost + (1 - f) * l.cost - f * l.cureCost);
            p.lateRate = Math.max(0, p.lateRate * (1 - f * l.cure) + (f < 1 ? (1 - f) * p.principalRate(homeContracts, l.key.insured()) : 0));
            p.latePrincipal = Math.max(0, p.latePrincipal + (1 - f) * l.principal - f * l.cureLate);
            // the homes behind ramp toward the share of the homes whose bill went unpaid, over ARREARS_MONTHS (one missed month is not a default of most homes), and cure with what is paid
            double target = l.total() > 0 ? p.holders() * (1 - f) : 0;
            double behind = Math.max(0, p.behind);
            behind = target >= behind ? behind + (target - behind) / HomeMarket.ARREARS_MONTHS : Math.max(target, behind * (1 - HomeMarket.CURE * f));
            p.behind = Math.min(p.holders(), behind);
        }
        c.unfunded = Math.max(0, c.unfunded - unpaid);
    }

    /**
     * The loans' month, once the cells' bills are paid: every contract a payment on and one whose term has ended at the day's rate
     * (HomeContracts.advance()), the cells' sums struck from them, and a lost home's debt that is paid off dropped.
     */
    private void homeMonth() {
        homeContracts.advance(homeRate);
        restateHomes();
        int[] lowest = {Integer.MAX_VALUE, Integer.MAX_VALUE};
        for (Household c : cells) {
            c.homes.entrySet().removeIf(e -> e.getKey().lost() && !(e.getValue().owed() > 0));
            for (java.util.Map.Entry<Household.HomeKey, Household.HomePosition> e : c.homes.entrySet())
                if (e.getValue().lent != null) lowest[e.getKey().insured() ? 1 : 0] = Math.min(lowest[e.getKey().insured() ? 1 : 0], e.getValue().from);
        }
        for (int k = 0; k < 2; k++) homeContracts.free(k == 1, lowest[k]);      // ...and a contract nobody owes on any more is freed
    }

    /** One cell's owner bills alone, with `hole` a household it could not fund, settled as advanceMonth() settles them and the loans' month with them, and what they came to a household: the harness's month, of a city of one owner cell. */
    double settleOwners(Household c, double hole) { return settleOwners(c, hole, 0); }

    /** ...with `shopping` a household's shopping that month, which the hole falls on before the owner bills (REV-HL2 r3). */
    double settleOwners(Household c, double hole, double shopping) {
        java.util.List<OwnerLine> lines = ownerLinesOf(c);
        double bill = 0;
        for (OwnerLine l : lines) bill += l.total();
        c.unfunded = hole;
        if (bill > 0) payOwnerBills(c, lines, bill, shopping);
        homeMonth();
        return bill;
    }

    /** The month's owner bills PAID, totals over the households (HO1): the principal the bank was paid, of insured loans or all of them. */
    public double homeBillsPrincipal(boolean insured) { return ownerPrincipalPaid[insured ? 1 : 0]; }
    public double homeBillsPrincipal() { return ownerPrincipalPaid[0] + ownerPrincipalPaid[1]; }
    /** ...the interest, of insured loans or all of them (the cure of what was owed on a loan is interest). */
    public double homeBillsInterest(boolean insured) { return ownerInterestPaid[insured ? 1 : 0]; }
    public double homeBillsInterest() { return ownerInterestPaid[0] + ownerInterestPaid[1]; }
    /** ...the property tax, for the treasury. */
    public double homeBillsTax() { return ownerTaxPaid; }
    /** ...the common fees by recipe, for the common accounts (a copy), and their sum. */
    public java.util.Map<Integer, Double> homeBillsFees() { return ownerFeesPaid.map(); }
    public double homeBillsFeesTotal() { return ownerFeesPaid.total(); }
    /** ...the private costs, for Real Estate. */
    public double homeBillsCosts() { return ownerCostsPaid.total(); }
    /** ...by the building they are for (HomeMarket.serviceOf() tells the manager's own work in them from what it paid on). */
    public java.util.Map<Integer, Double> homeBillsCostsByRecipe() { return ownerCostsPaid.map(); }
    /** Everything the month's owners were billed, and what they paid; the difference is the unpaid. */
    public double homeBillsBilled() { return ownerBilled; }
    public double homeBillsPaid() { return homeBillsPrincipal() + homeBillsInterest() + ownerTaxPaid + homeBillsFeesTotal() + homeBillsCosts(); }
    /** The month's owner bills NOT paid, by part: arrears on the positions, no recipient's income (the interest and the cure of the loan, the principal that stays in the balance, tax, fees, costs), and their sum. */
    public double homeBillsUnpaidInterest() { return unpaidInterest; }
    public double homeBillsUnpaidPrincipal() { return unpaidPrincipal; }
    public double homeBillsUnpaidTax() { return unpaidTax; }
    public double homeBillsUnpaidFees() { return unpaidFees; }
    public double homeBillsUnpaidCosts() { return unpaidCosts; }
    public double homeBillsUnpaid() { return unpaidInterest + unpaidPrincipal + unpaidTax + unpaidFees + unpaidCosts; }
    /** What a cell's owners were billed this month per household of the cell (0 for a cell with none, or one skipped by the settlement). */
    public double ownerBillOf(String cell) { return ownerBill.getOrDefault(cell, 0.0); }

    /** One cell's owner households of one class (insured or not): the homes they hold, one household living in each, and what each home costs its owner a month at the positions NOW (the mortgage, the tax, the fee and the costs, and a cure of what is owed). */
    public record OwnerCohort(String cell, HousingInventory.Key home, double homes, double billPerHome) { }

    /**
     * The owner cohorts, cell by cell and class by class (HO1): what Parking asks of the households that live in the homes they own, the
     * cars of whom lease the pool's bays past the home's own like a renter's. The bill is struck from the positions as they stand (a buyer
     * of this month included), at the charges the settlement was billed with. A cell with no owner has none.
     */
    public java.util.List<OwnerCohort> ownerCohorts() {
        java.util.List<OwnerCohort> out = new java.util.ArrayList<>();
        for (Household c : cells) {
            if (!(c.households > 0) || c.homes.isEmpty()) continue;
            // the kinds of one class come together (HomeKey's order): the uninsured, the insured
            String cell = c.key();
            HousingInventory.Key home = null;
            double held = 0, bill = 0;
            for (java.util.Map.Entry<Household.HomeKey, Household.HomePosition> e : c.homes.entrySet()) {
                Household.HomeKey k = e.getKey();
                Household.HomePosition p = e.getValue();
                double homes = p.homes * c.households;
                if (!(homes > 0)) continue;
                if (home == null || home.recipe() != k.recipe() || !java.util.Objects.equals(home.dwelling(), k.dwelling())) {
                    if (home != null) out.add(new OwnerCohort(cell, home, held, bill / held));
                    home = new HousingInventory.Key(k.recipe(), k.dwelling());
                    held = bill = 0;
                }
                held += homes;
                bill += new OwnerLine(k, p, homeCharges.apply(k)).total() * c.households;
            }
            if (home != null) out.add(new OwnerCohort(cell, home, held, bill / held));
        }
        return out;
    }

    /** The share of one cell's households that own their home, per household of the cell. */
    public double owners(String cell) { return homeCell(cell).owners(); }

    /** The households that own their home, in the whole city. */
    public double ownerHouseholds() {
        double t = 0;
        for (Household c : cells) t += c.owners() * c.households;
        return t;
    }

}
