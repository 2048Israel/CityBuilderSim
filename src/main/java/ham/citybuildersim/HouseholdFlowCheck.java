package ham.citybuildersim;

import ham.citybuildersim.ui.Pieces;

import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.ToDoubleFunction;

/**
 * Money follows people: the households' balance carries each month's own flows
 * - the retiring, the ageing on, the dead and the leavers - with the stocks
 * they hold, before the census pool nets what is left (HS1).
 *
 * WHY, AND WHAT THE OLD READING GOT WRONG. The pool sees only each cell's net
 * change, so a retiring couple's savings stayed in their pay row for whoever
 * joined it, a household coming into the retired row was handed whatever the
 * strangers leaving other rows released, the survivor of a senior couple kept
 * half, and a leaver's money stayed in the city whenever any cell grew. Every
 * fixture below CAUSES one flow and puts a competing claimant in the same
 * tier, a cell that grows by exactly the households the flow takes out of the
 * row, so a pool that read the net change alone would hand the money to the
 * wrong cell. Sections 1 to 7 run the month's census alone
 * (HouseholdBalance.censusOnly()), with no month settled and nobody arriving
 * with a buffer, so every figure is exact; section 8 counts the flows in a
 * real city's months.
 *
 * WHAT THIS HAS TO PROVE:
 *
 *   1. A QUIET MONTH MOVES NOTHING. A balance holding stocks, no flow set and
 *      a census equal to its counts comes out with every stock's total as it
 *      was and every flow record at nought.
 *
 *   2. A RETIREMENT AND AN AGEING ON CARRY THE CELL'S AVERAGE, stock by stock,
 *      into the retired cell of the SAME FORMER TIER, and the cell they leave
 *      keeps its average on fewer households.
 *
 *   3. A PARTNER'S DEATH LEAVES THE SURVIVOR EVERYTHING: the household goes
 *      whole to the alone cell of its row and tier, a working couple with a
 *      child to the single parents; nothing is written off and no estate
 *      passes.
 *
 *   4. AN ESTATE REACHES THE TIER'S WORKING HOUSEHOLDS, the debt settled
 *      from the savings, the shortfall and the student loan written off, the
 *      rest passed in kind by grown-ups - and, with no heir of the tier, to
 *      every working cell.
 *
 *   5. A LEAVER TAKES THE AVERAGE OUT of the city, stock by stock, into the
 *      record of each, and the evicted who give up leave the cell they were
 *      taken from.
 *
 *   6. EVERY STOCK IS CONSERVED, all the flows at once on one mixed fixture,
 *      with a reshuffle no flow explains: what is held after, and what left
 *      the city, is what was held before.
 *
 *   7. THE ORPHANS WEIGH BY THEIR PEOPLE (OH1): a shrinking orphan cell's
 *      stocks go to the city and no longer vanish, and a growing one claims
 *      from the pool and makes nothing - but never a debt, a student loan or
 *      a car (HS1's review).
 *
 *   8. COUNTED IN A REAL RUN: the flows move savings in a city's months, and
 *      the pool is left what no flow explains.
 *
 *   9. WHAT A HOUSEHOLD REMEMBERS GOES WITH IT (PH1). The last sale as it
 *      lived it, the year's investment income its food assistance is judged
 *      on and the most it may owe were its cell's, so a household was counted
 *      hungry, means-tested and rationed at the figures of whoever stood in
 *      its cell before it: 103 people off EI came into a cell of 2^-43
 *      households whose last month was hungry, and were. The fixtures move
 *      households into that dust, into a real cell that went hungry, and out
 *      of one; people who came from outside the city bought nothing at its
 *      last sale; a widow's meal is for one; and a quiet month counts what it
 *      counted. The month is settled whole (HouseholdBalance.advanceMonth())
 *      with nothing in it but the census.
 */
public class HouseholdFlowCheck {

    static int fails = 0;
    static PrintStream out;
    static PrintStream quiet;

    /** How close two figures must be, relative to the larger of the want and one: a stock is carried as an average times a count, so it is exact to the cent far inside this. */
    static final double TOLERANCE = 1e-9;

    static void check(String label, double got, double want) {
        boolean ok = Math.abs(got - want) <= TOLERANCE * Math.max(1, Math.abs(want));
        if (!ok) fails++;
        out.printf("%-72s %s  %,.6f against %,.6f%n", label, ok ? "OK" : "FAIL", got, want);
    }

    static void assertTrue(String label, boolean ok) {
        if (!ok) fails++;
        out.printf("%-72s %s%n", label, ok ? "OK" : "FAIL");
    }

    static void quietly(Runnable r) {
        PrintStream real = System.out;
        System.setOut(quiet);
        try { r.run(); } finally { System.setOut(real); }
    }

    /** One stock across every cell: per household times households. */
    static double across(HouseholdBalance b, ToDoubleFunction<Household> perHousehold) {
        double total = 0;
        for (Household c : b.cells()) total += perHousehold.applyAsDouble(c) * c.households();
        return total;
    }

    /** One cell's total of a stock. */
    static double total(Household c, ToDoubleFunction<Household> stock) {
        return stock.applyAsDouble(c) * c.households();
    }

    /** Every company's shares in one cell, a household's. */
    static double sharesOf(Household c) {
        double sum = 0;
        for (double s : c.shares) sum += s;
        return sum;
    }

    /** The stocks the conservation reads, named: the paper is left out (a bare fixture's leavers' paper has no record). */
    static final String[] STOCK_NAMES = {"savings", "debt", "shares, every company", "dollars abroad", "student loans", "cars"};
    static final List<ToDoubleFunction<Household>> STOCKS = List.of(
            c -> c.savings, c -> c.debt, HouseholdFlowCheck::sharesOf, c -> c.abroad, c -> c.studentDebt, c -> c.cars);

    static final String[] KINDS = {"retiring", "ageing on", "partner dies", "dying alone", "leaving", "moving up"};

    /** What the cell holds, a household's of each stock. */
    static Household holds(Household c, double savings, double debt, double shares, double abroad,
                           double loans, double cars, double paper) {
        c.savings = savings;
        c.debt = debt;
        c.shares[0] = shares;
        c.abroad = abroad;
        c.studentDebt = loans;
        c.cars = cars;
        c.paper = paper;
        return c;
    }

    /** A cell holding some of everything, in proportion to k. */
    static Household fill(Household c, double k) {
        return holds(c, 100 * k, 10 * k, 3 * k, 2 * k, k, .5 * k, 4 * k);
    }

    /** What the city holds of each stock in STOCKS. */
    static double[] held(HouseholdBalance b) {
        double[] h = new double[STOCKS.size()];
        for (int k = 0; k < h.length; k++) h[k] = across(b, STOCKS.get(k));
        return h;
    }

    static double sharesTakenAway(HouseholdBalance b) {
        double sum = 0;
        for (int k = 0; k < Equity.COMPANIES.length; k++) sum += b.getSharesTakenAway(k);
        return sum;
    }

    /** What left the city of each stock in STOCKS, the estates' repayments among the savings and the debt. */
    static double[] left(HouseholdBalance b) {
        return new double[] {
            b.getTakenAway() + b.getEstateRepaid(),
            b.getWrittenOff() + b.getEstateRepaid(),
            sharesTakenAway(b),
            b.getAbroadTakenAway(),
            b.getStudentDebtTakenAway(),
            b.getCarsTakenAway() };
    }

    /** True when no cell of the shape, but the ones named, holds a household or a stock. */
    static boolean nothingElseIn(HouseholdBalance b, FamilyStructure shape, Household... except) {
        for (Household c : b.cells(shape)) {
            boolean named = false;
            for (Household e : except) named |= e == c;
            if (!named && (c.households() > 0 || b.holdsAnything(c))) return false;
        }
        return true;
    }

    /**
     * A fixture: a balance, and the census the month ends on. A cell put in
     * with cell() is expected to be as many households at the census; expect()
     * says otherwise. A retired shape's census is one total, at tier slot 0,
     * as FamilyModel counts it; the balance splits it across the former
     * tiers. An outside cell (the out of work, the students, the orphans) is
     * expected as it stands unless expectOutside() says otherwise.
     */
    static final class Town {
        final HouseholdBalance bal = new HouseholdBalance();
        private final double[][] census = new double[FamilyStructure.values().length][PayTier.values().length];
        /** The young's census, cell by cell (HS2): the census above is the established's and the retired's. */
        private final double[][] youngCensus = new double[FamilyStructure.values().length][PayTier.values().length];
        private final Map<Household, Double> outside = new IdentityHashMap<>();

        /** A young working cell of this many households (HS2), expected to be as many at the census. */
        Household youngCell(FamilyStructure shape, PayTier tier, double households) {
            Household c = bal.cell(shape, tier, AdultStage.YOUNG);
            c.households = households;
            youngCensus[shape.ordinal()][tier.ordinal()] = households;
            return c;
        }

        /** A family cell of this many households, expected to be as many at the census. */
        Household cell(FamilyStructure shape, PayTier tier, double households) {
            Household c = bal.cell(shape, tier);
            c.households = households;
            if (shape.isRetired()) census[shape.ordinal()][0] += households;
            else census[shape.ordinal()][tier.ordinal()] = households;
            return c;
        }

        /** The census's count for a working cell. */
        Town expect(FamilyStructure shape, PayTier tier, double households) {
            census[shape.ordinal()][tier.ordinal()] = households;
            return this;
        }

        /** ...a retired shape's total, every former tier together. */
        Town expectRetired(FamilyStructure shape, double total) {
            census[shape.ordinal()][0] = total;
            return this;
        }

        /** An outside cell of this many households, expected to be as many. */
        Household outsideCell(Household c, double households) {
            c.households = households;
            return c;
        }

        /** The census's count for an outside cell. */
        Town expectOutside(Household c, double households) {
            outside.put(c, households);
            return this;
        }

        /** Every count the census holds, scaled: the reshuffles no flow explains. */
        Town drift(double factor) {
            for (double[] row : census) for (int t = 0; t < row.length; t++) row[t] *= factor;
            for (double[] row : youngCensus) for (int t = 0; t < row.length; t++) row[t] *= factor;
            for (Household c : bal.cells()) {
                if (c.shape() == null) outside.putIfAbsent(c, c.households() * factor);
            }
            return this;
        }

        /** The month's census alone, as the balance reads it. */
        void run() {
            bal.setOutsideCensus(c -> outside.getOrDefault(c, c.households()));
            bal.censusOnly(census());
        }

        /** The month settled with nothing in it but the census: what counts the hungry (PH1). */
        void settle() {
            bal.setOutsideCensus(c -> outside.getOrDefault(c, c.households()));
            double[] none = new double[HouseholdBalance.ROWS];
            bal.advanceMonth(census(), none, 0, none, none, 0, 0, 1);
        }

        private HouseholdBalance.Census census() {
            // By adult stage since HS2: the young's cells their own census, the rest the census above.
            return (shape, tier, stage) -> stage == AdultStage.YOUNG && !shape.isRetired()
                    ? youngCensus[shape.ordinal()][tier.ordinal()]
                    : stage == AdultStage.YOUNG ? 0 : census[shape.ordinal()][tier.ordinal()];
        }
    }

    /** A cell whose last sale left `shortBy` of its baskets unbought, and `shortAtFull` of them with the shelves full. */
    static Household ate(Household c, double shortBy, double shortAtFull) {
        c.groceriesNeed = c.headcount();
        c.groceriesGot = c.headcount() * (1 - shortBy);
        c.groceriesAsked = c.headcount() * (1 - shortAtFull);
        return c;
    }

    /** The households PH1's dust cell held: what a pool's last digit made of nobody. */
    static final double DUST = 0x1p-43;

    /** True for a figure that is nought to the tolerance. */
    static boolean isZero(double x) {
        return Math.abs(x) <= TOLERANCE;
    }

    public static void main(String[] args) throws Exception {

        out = System.out;
        quiet = new PrintStream(new OutputStream() { @Override public void write(int b) { } });

        /* ==================== 1. a quiet month moves nothing ==================== */
        out.println("--- a quiet month moves nothing ---");

        Town calm = new Town();
        fill(calm.cell(FamilyStructure.COUPLE, PayTier.SKILLED, 100), 3);
        fill(calm.cell(FamilyStructure.SINGLE_ADULT, PayTier.UNSKILLED, 40), 1);
        fill(calm.cell(FamilyStructure.COUPLE_CHILD, PayTier.COLLEGE, 25), 5);
        fill(calm.cell(FamilyStructure.SENIOR_COUPLE, PayTier.UNSKILLED, 30), 2);
        fill(calm.cell(FamilyStructure.SENIOR_ALONE, PayTier.COLLEGE, 20), 4);
        fill(calm.cell(FamilyStructure.ELDER_ALONE, PayTier.SKILLED, 10), 6);
        fill(calm.cell(FamilyStructure.ELDER_COUPLE, PayTier.PROFESSIONAL, 6), 7);
        fill(calm.outsideCell(calm.bal.unemployed(UnemployedHousehold.Status.OFF_EI), 12), 1);
        fill(calm.outsideCell(calm.bal.unemployed(UnemployedHousehold.Status.ON_EI), 15), 2);
        fill(calm.outsideCell(calm.bal.students(), 9), 3);
        fill(calm.outsideCell(calm.bal.orphans(AgeBand.CHILD), 8), 1);

        double[] before = held(calm.bal);
        double paperBefore = across(calm.bal, c -> c.paper);
        int cellCount = calm.bal.cells().size();
        double[] households = new double[cellCount];
        double[] savingsEach = new double[cellCount];
        for (int i = 0; i < cellCount; i++) {
            households[i] = calm.bal.cells().get(i).households();
            savingsEach[i] = calm.bal.cells().get(i).savings;
        }
        assertTrue("fixture: the balance holds savings, debt, shares, abroad, loans and cars",
                before[0] > 0 && before[1] > 0 && before[2] > 0 && before[3] > 0 && before[4] > 0 && before[5] > 0);

        calm.run();

        double[] after = held(calm.bal);
        for (int k = 0; k < after.length; k++) {
            check("no flow, no change: the city's " + STOCK_NAMES[k], after[k], before[k]);
        }
        check("...and its paper", across(calm.bal, c -> c.paper), paperBefore);
        boolean stayed = true;
        for (int i = 0; i < cellCount; i++) {
            Household c = calm.bal.cells().get(i);
            stayed &= Math.abs(c.households() - households[i]) <= TOLERANCE * Math.max(1, households[i])
                    && Math.abs(c.savings - savingsEach[i]) <= TOLERANCE * Math.max(1, savingsEach[i]);
        }
        assertTrue("...every cell with its households and its savings a household", stayed);
        boolean quietRecords = true;
        for (int kind = 0; kind < HouseholdBalance.FLOW_KINDS; kind++) {
            quietRecords &= isZero(calm.bal.getFlowHouseholds(kind)) && isZero(calm.bal.getFlowSavings(kind));
        }
        assertTrue("...and every flow record at nought", quietRecords);
        assertTrue("...the estates' and the leavers' records at nought",
                isZero(calm.bal.getEstateRepaid()) && isZero(calm.bal.getEstateWrittenOff())
                        && isZero(calm.bal.getEstatePassed()) && isZero(calm.bal.getTakenAway())
                        && isZero(calm.bal.getWrittenOff()) && isZero(calm.bal.getPoolSavings()));

        /* ======= 2. a retirement and an ageing on carry the average ======= */
        out.println("\n--- a retirement and an ageing on carry the cell's average into the former tier ---");

        // A tenth of the adults retire. The couples are the households the claimant's row would be paid out of.
        final double RETIRE = .1;
        final double PROFESSIONALS = 100, SKILLED_COUPLES = 100;
        Town retiring = new Town();
        Household professionals = holds(retiring.cell(FamilyStructure.COUPLE, PayTier.PROFESSIONAL, PROFESSIONALS),
                1000, 50, 4, 30, 20, 1.5, 7);
        Household skilled = holds(retiring.cell(FamilyStructure.COUPLE, PayTier.SKILLED, SKILLED_COUPLES),
                300, 0, 0, 0, 0, 0, 0);
        Household claimant = retiring.cell(FamilyStructure.SINGLE_ADULT, PayTier.PROFESSIONAL, 0);
        double leaving = RETIRE * PROFESSIONALS, leavingSkilled = RETIRE * SKILLED_COUPLES;
        retiring.expect(FamilyStructure.COUPLE, PayTier.PROFESSIONAL, PROFESSIONALS - leaving)
                .expect(FamilyStructure.COUPLE, PayTier.SKILLED, SKILLED_COUPLES - leavingSkilled)
                .expect(FamilyStructure.SINGLE_ADULT, PayTier.PROFESSIONAL, 20)
                .expectRetired(FamilyStructure.SENIOR_COUPLE, leaving + leavingSkilled);
        retiring.bal.setFlows(RETIRE, 0, 0, 0, 0, 0, 0);
        retiring.run();

        Household seniorProf = retiring.bal.cell(FamilyStructure.SENIOR_COUPLE, PayTier.PROFESSIONAL);
        Household seniorSkilled = retiring.bal.cell(FamilyStructure.SENIOR_COUPLE, PayTier.SKILLED);
        check("the professionals' retirees are households of the senior couples' professional cell",
                seniorProf.households(), leaving);
        check("...holding ten times a professional couple's savings",
                total(seniorProf, c -> c.savings), leaving * 1000);
        check("...ten times its debt", total(seniorProf, c -> c.debt), leaving * 50);
        check("...its shares", total(seniorProf, c -> c.shares[0]), leaving * 4);
        check("...its dollars abroad", total(seniorProf, c -> c.abroad), leaving * 30);
        check("...its student loans", total(seniorProf, c -> c.studentDebt), leaving * 20);
        check("...its cars", total(seniorProf, c -> c.cars), leaving * 1.5);
        check("...and its paper", total(seniorProf, c -> c.paper), leaving * 7);
        check("the skilled retirees are households of the skilled senior cell",
                seniorSkilled.households(), leavingSkilled);
        check("...holding ten times a skilled couple's savings",
                total(seniorSkilled, c -> c.savings), leavingSkilled * 300);
        assertTrue("no other retired cell holds a household or a stock",
                nothingElseIn(retiring.bal, FamilyStructure.SENIOR_COUPLE, seniorProf, seniorSkilled)
                        && nothingElseIn(retiring.bal, FamilyStructure.SENIOR_ALONE)
                        && nothingElseIn(retiring.bal, FamilyStructure.ELDER_ALONE)
                        && nothingElseIn(retiring.bal, FamilyStructure.ELDER_COUPLE));
        check("the professional couples keep their households less the retirees",
                professionals.households(), PROFESSIONALS - leaving);
        check("...and their savings a household", professionals.savings, 1000);
        check("...their debt", professionals.debt, 50);
        check("...their shares", professionals.shares[0], 4);
        check("...and their cars", professionals.cars, 1.5);
        check("the claimant's row, grown by the households that came in, holds no savings",
                claimant.savings * claimant.households(), 0);
        check("...though it has its households", claimant.households(), 20);
        check("the retiring households, counted", retiring.bal.getFlowHouseholds(HouseholdBalance.RETIRING),
                leaving + leavingSkilled);
        check("...and the savings they carried",
                retiring.bal.getFlowSavings(HouseholdBalance.RETIRING), leaving * 1000 + leavingSkilled * 300);
        check("...the pool handed nobody any", retiring.bal.getPoolSavings(), 0);

        // A quarter of the seniors living alone age on: into the elder cells of the tier they are in.
        final double AGE_ON = .25;
        Town ageing = new Town();
        Household seniorSk = holds(ageing.cell(FamilyStructure.SENIOR_ALONE, PayTier.SKILLED, 40), 600, 20, 2, 0, 0, 1, 0);
        Household seniorUn = holds(ageing.cell(FamilyStructure.SENIOR_ALONE, PayTier.UNSKILLED, 40), 100, 0, 0, 0, 0, 0, 0);
        double agedSk = AGE_ON * 40, agedUn = AGE_ON * 40;
        ageing.expectRetired(FamilyStructure.SENIOR_ALONE, 80 - agedSk - agedUn)
                .expectRetired(FamilyStructure.ELDER_ALONE, agedSk + agedUn);
        ageing.bal.setFlows(0, AGE_ON, 0, 0, 0, 0, 0);
        ageing.run();

        Household elderSk = ageing.bal.cell(FamilyStructure.ELDER_ALONE, PayTier.SKILLED);
        Household elderUn = ageing.bal.cell(FamilyStructure.ELDER_ALONE, PayTier.UNSKILLED);
        check("the skilled seniors who age on are households of the skilled elder cell", elderSk.households(), agedSk);
        check("...holding a skilled senior's savings", total(elderSk, c -> c.savings), agedSk * 600);
        check("...its debt", total(elderSk, c -> c.debt), agedSk * 20);
        check("...its shares", total(elderSk, c -> c.shares[0]), agedSk * 2);
        check("...and its car", total(elderSk, c -> c.cars), agedSk);
        check("the unskilled who age on are the unskilled elder cell's", elderUn.households(), agedUn);
        check("...holding an unskilled senior's savings", total(elderUn, c -> c.savings), agedUn * 100);
        check("the seniors left keep their savings a household",
                seniorSk.savings, 600);
        check("...the unskilled theirs", seniorUn.savings, 100);
        check("the seniors left are the ones who did not age on", seniorSk.households(), 40 - agedSk);
        check("the ageing households, counted", ageing.bal.getFlowHouseholds(HouseholdBalance.AGEING_ON), agedSk + agedUn);
        check("...and the savings they carried",
                ageing.bal.getFlowSavings(HouseholdBalance.AGEING_ON), agedSk * 600 + agedUn * 100);

        /* ======= 3. a partner's death leaves the survivor everything ======= */
        out.println("\n--- a partner's death leaves the survivor everything ---");

        // A tenth of the seniors, and of the adults, die: one of a couple, in each couple that loses one.
        final double DIES = .1;
        final double SENIOR_COUPLES = 100, WORKING_COUPLES = 100;
        Town widowing = new Town();
        Household couples = holds(widowing.cell(FamilyStructure.SENIOR_COUPLE, PayTier.SKILLED, SENIOR_COUPLES),
                800, 0, 2, 0, 0, 1, 3);
        Household parentsCouples = holds(widowing.cell(FamilyStructure.COUPLE_CHILD, PayTier.UNSKILLED, WORKING_COUPLES),
                300, 20, 1, 0, 0, 1, 0);
        // A death is one person, in a different couple each: 20 of the 200 seniors die, and 20 couples become 20 alone.
        double widowed = DIES * SENIOR_COUPLES * 2;
        double widowedWorking = DIES * WORKING_COUPLES * 2;
        widowing.expectRetired(FamilyStructure.SENIOR_COUPLE, SENIOR_COUPLES - widowed)
                .expectRetired(FamilyStructure.SENIOR_ALONE, widowed)
                .expect(FamilyStructure.COUPLE_CHILD, PayTier.UNSKILLED, WORKING_COUPLES - widowedWorking)
                .expect(FamilyStructure.SINGLE_PARENT, PayTier.UNSKILLED, widowedWorking);
        widowing.bal.setFlows(0, 0, DIES, DIES, 0, 0, 0);
        widowing.run();

        Household widows = widowing.bal.cell(FamilyStructure.SENIOR_ALONE, PayTier.SKILLED);
        check("the senior survivors are households of the skilled senior alone cell", widows.households(), widowed);
        check("...each with the couple's whole savings", widows.savings, 800);
        check("...its shares", widows.shares[0], 2);
        check("...its car", widows.cars, 1);
        check("...and its paper", widows.paper, 3);
        check("the couples left keep 800 each too", couples.savings, 800);
        check("...on the households that did not lose a partner", couples.households(), SENIOR_COUPLES - widowed);
        Household singleParents = widowing.bal.cell(FamilyStructure.SINGLE_PARENT, PayTier.UNSKILLED);
        assertTrue("a working couple with a child leaves a single parent, not a single adult",
                FamilyStructure.COUPLE_CHILD.dependants() > 0
                        && widowing.bal.cell(FamilyStructure.SINGLE_ADULT, PayTier.UNSKILLED).households() == 0);
        check("the working survivors are households of the single parents", singleParents.households(), widowedWorking);
        check("...each with the couple's whole savings", singleParents.savings, 300);
        check("...its debt", singleParents.debt, 20);
        check("...and its car", singleParents.cars, 1);
        check("the working couples keep 300 each", parentsCouples.savings, 300);
        check("nothing is written off", widowing.bal.getWrittenOff(), 0);
        check("...no estate passes", widowing.bal.getEstatePassed(), 0);
        check("...none repays the bank", widowing.bal.getEstateRepaid(), 0);
        check("the partners' deaths, counted in households",
                widowing.bal.getFlowHouseholds(HouseholdBalance.PARTNER_DIES), widowed + widowedWorking);
        check("...and the savings that moved with the survivors",
                widowing.bal.getFlowSavings(HouseholdBalance.PARTNER_DIES), widowed * 800 + widowedWorking * 300);
        check("...the pool handed nobody any", widowing.bal.getPoolSavings(), 0);

        /* ======= 4. an estate reaches the tier's working households ======= */
        out.println("\n--- an estate reaches the tier's working households ---");

        // Elders living alone die. Their college estate has heirs of its tier; the senior professionals' has none.
        final double ELDER_DIES = .2;
        final double COLLEGE_ELDERS = 50, PROFESSIONAL_ELDERS = 10;
        Town estates = new Town();
        Household collegeElders = holds(estates.cell(FamilyStructure.ELDER_ALONE, PayTier.COLLEGE, COLLEGE_ELDERS),
                500, 100, 2, 0, 20, 0, 0);
        Household proElders = holds(estates.cell(FamilyStructure.ELDER_ALONE, PayTier.SENIOR_PROFESSIONAL, PROFESSIONAL_ELDERS),
                50, 200, 5, 0, 0, 0, 0);
        Household heirCouples = holds(estates.cell(FamilyStructure.COUPLE, PayTier.COLLEGE, 30), 100, 0, 1, 0, 0, 0, 0);
        Household heirSingles = holds(estates.cell(FamilyStructure.SINGLE_ADULT, PayTier.COLLEGE, 40), 60, 0, 1, 0, 0, 0, 0);
        Household strangers = holds(estates.cell(FamilyStructure.COUPLE, PayTier.SKILLED, 30), 70, 0, 1, 0, 0, 0, 0);
        double deadCollege = ELDER_DIES * COLLEGE_ELDERS, deadPro = ELDER_DIES * PROFESSIONAL_ELDERS;
        estates.expectRetired(FamilyStructure.ELDER_ALONE, COLLEGE_ELDERS + PROFESSIONAL_ELDERS - deadCollege - deadPro);
        double sharesBefore = across(estates.bal, HouseholdFlowCheck::sharesOf);
        double savingsBefore = across(estates.bal, c -> c.savings);
        double heirsSavingsBefore = total(heirCouples, c -> c.savings) + total(heirSingles, c -> c.savings);
        estates.bal.setFlows(0, 0, 0, 0, ELDER_DIES, 0, 0);
        estates.run();

        double repaid = deadCollege * Math.min(500, 100) + deadPro * Math.min(50, 200);
        double writtenOff = deadPro * (200 - 50);
        double passed = deadCollege * (500 - 100);
        double heirWeight = 30 * 2 + 40 * 1;                      // grown-ups of the college working households
        double allWeight = heirWeight + 30 * 2;                   // ...and of every working household
        check("the estates repay the bank out of the dead's savings", estates.bal.getEstateRepaid(), repaid);
        check("...it is in the month's total repaid", estates.bal.totalRepaid(), repaid);
        check("the debt their savings did not cover is written off", estates.bal.getEstateWrittenOff(), writtenOff);
        check("...and is in the written off", estates.bal.getWrittenOff(), writtenOff);
        check("the savings passed to the heirs are what the debts left", estates.bal.getEstatePassed(), passed);
        check("...each college couple's household gains its grown-ups' share",
                heirCouples.savings, 100 + passed * 2 / heirWeight);
        check("...each college single adult's household gains its share",
                heirSingles.savings, 60 + passed * 1 / heirWeight);
        check("...and the heirs hold exactly what was passed",
                total(heirCouples, c -> c.savings) + total(heirSingles, c -> c.savings) - heirsSavingsBefore, passed);
        check("the skilled couples, another tier, gain no savings", strangers.savings, 70);
        check("the student loans are written off with the leavers'",
                estates.bal.getStudentDebtTakenAway(), deadCollege * 20);
        check("the elders left keep their savings a household", collegeElders.savings, 500);
        check("...their debt", collegeElders.debt, 100);
        check("...on the households that did not die", collegeElders.households(), COLLEGE_ELDERS - deadCollege);
        check("...and the senior professionals theirs", proElders.households(), PROFESSIONAL_ELDERS - deadPro);
        check("the estates, counted in households", estates.bal.getFlowHouseholds(HouseholdBalance.DYING_ALONE),
                deadCollege + deadPro);
        check("...and the savings the dead held",
                estates.bal.getFlowSavings(HouseholdBalance.DYING_ALONE), deadCollege * 500 + deadPro * 50);
        check("the college estate's shares go to the college working households, by grown-ups",
                heirCouples.shares[0], 1 + deadCollege * 2 * 2 / heirWeight + deadPro * 5 * 2 / allWeight);
        check("...a single adult's household gains half a couple's",
                heirSingles.shares[0], 1 + deadCollege * 2 * 1 / heirWeight + deadPro * 5 * 1 / allWeight);
        check("the senior professionals' estate has no heir of its tier: every working cell shares it, by grown-ups",
                strangers.shares[0], 1 + deadPro * 5 * 2 / allWeight);
        check("the shares are conserved across the city", across(estates.bal, HouseholdFlowCheck::sharesOf), sharesBefore);
        check("...and none left it", sharesTakenAway(estates.bal), 0);
        check("the savings after, with what repaid the bank, are the savings before",
                across(estates.bal, c -> c.savings) + estates.bal.getEstateRepaid(), savingsBefore);

        /* ======= 5. a leaver takes the average out ======= */
        out.println("\n--- a leaver takes the average out of the city ---");

        // A tenth of everyone leaves. The single adults the census adds are the claimant the pool would pay out of the leavers'.
        final double LEAVE = .1;
        Town leavers = new Town();
        Household leavingCouples = holds(leavers.cell(FamilyStructure.COUPLE, PayTier.UNSKILLED, 100),
                200, 40, 1, 10, 5, 1, 0);
        Household leavingSeniors = holds(leavers.cell(FamilyStructure.SENIOR_ALONE, PayTier.UNSKILLED, 50),
                900, 0, 0, 0, 0, 0, 0);
        Household newcomers = leavers.cell(FamilyStructure.SINGLE_ADULT, PayTier.UNSKILLED, 0);
        double goneCouples = LEAVE * 100, goneSeniors = LEAVE * 50;
        leavers.expect(FamilyStructure.COUPLE, PayTier.UNSKILLED, 100 - goneCouples)
                .expectRetired(FamilyStructure.SENIOR_ALONE, 50 - goneSeniors)
                .expect(FamilyStructure.SINGLE_ADULT, PayTier.UNSKILLED, 10);
        leavers.bal.setFlows(0, 0, 0, 0, 0, LEAVE, 0);
        leavers.run();

        check("the savings that left the city are the leavers' averages",
                leavers.bal.getTakenAway(), goneCouples * 200 + goneSeniors * 900);
        check("...the debt, written off", leavers.bal.getWrittenOff(), goneCouples * 40);
        check("...the shares", leavers.bal.getSharesTakenAway(0), goneCouples * 1);
        check("...the dollars abroad", leavers.bal.getAbroadTakenAway(), goneCouples * 10);
        check("...the student loans", leavers.bal.getStudentDebtTakenAway(), goneCouples * 5);
        check("...and the cars", leavers.bal.getCarsTakenAway(), goneCouples * 1);
        check("the cells they left keep their averages: couples", leavingCouples.savings, 200);
        check("...the seniors", leavingSeniors.savings, 900);
        check("...on the households that stayed", leavingCouples.households(), 100 - goneCouples);
        check("the newcomers hold their households but none of the leavers' savings",
                newcomers.savings * newcomers.households(), 0);
        check("the leavers, counted in households", leavers.bal.getFlowHouseholds(HouseholdBalance.LEAVING),
                goneCouples + goneSeniors);
        check("...and the savings they took", leavers.bal.getFlowSavings(HouseholdBalance.LEAVING),
                goneCouples * 200 + goneSeniors * 900);

        // The evicted who give up leave the cell Unemployment took them from. Alone: the share leaving applies to this cell too.
        Town evicted = new Town();
        UnemployedHousehold offEi = evicted.bal.unemployed(UnemployedHousehold.Status.OFF_EI);
        holds(evicted.outsideCell(offEi, 20), 30, 0, 0, 0, 0, 0, 0);
        final double EVICTED = 4;
        evicted.expectOutside(offEi, 20 - EVICTED);
        evicted.bal.setFlows(0, 0, 0, 0, 0, 0, EVICTED);
        evicted.run();
        check("the evicted who gave up leave: households out of the cell off benefits",
                evicted.bal.getFlowHouseholds(HouseholdBalance.LEAVING), EVICTED);
        check("...taking the cell's savings with them", evicted.bal.getTakenAway(), EVICTED * 30);
        check("...the cell keeps its average", offEi.savings, 30);
        check("...on the households that stayed", offEi.households(), 20 - EVICTED);

        /* ======= 6. every stock is conserved ======= */
        out.println("\n--- every stock is conserved, all the flows at once ---");

        Town mix = new Town();
        holds(mix.cell(FamilyStructure.COUPLE, PayTier.PROFESSIONAL, 100), 1000, 50, 4, 30, 20, 1.5, 7);
        holds(mix.cell(FamilyStructure.COUPLE, PayTier.SKILLED, 100), 300, 10, 1, 0, 0, 1, 2);
        holds(mix.cell(FamilyStructure.COUPLE_CHILD, PayTier.UNSKILLED, 100), 300, 20, 1, 0, 0, 1, 0);
        holds(mix.cell(FamilyStructure.COUPLE, PayTier.UNSKILLED, 100), 200, 40, 1, 10, 5, 1, 0);
        holds(mix.cell(FamilyStructure.COUPLE, PayTier.COLLEGE, 30), 100, 0, 1, 0, 0, 1, 1);
        holds(mix.cell(FamilyStructure.SINGLE_ADULT, PayTier.COLLEGE, 40), 60, 5, 1, 0, 0, 0, 0);
        holds(mix.cell(FamilyStructure.COUPLE_BABY, PayTier.SKILLED, 50), 400, 30, 2, 0, 0, 1, 0);
        holds(mix.cell(FamilyStructure.COUPLE_CHILD, PayTier.SKILLED, 20), 200, 0, 0, 0, 0, 1, 0);
        holds(mix.cell(FamilyStructure.SENIOR_COUPLE, PayTier.SKILLED, 100), 800, 0, 2, 0, 0, 1, 3);
        holds(mix.cell(FamilyStructure.SENIOR_ALONE, PayTier.UNSKILLED, 50), 900, 0, 0, 0, 0, 0, 0);
        holds(mix.cell(FamilyStructure.ELDER_ALONE, PayTier.COLLEGE, 50), 500, 100, 2, 0, 20, 0, 0);
        holds(mix.cell(FamilyStructure.ELDER_ALONE, PayTier.SENIOR_PROFESSIONAL, 10), 50, 200, 5, 0, 0, 0, 0);
        holds(mix.cell(FamilyStructure.ELDER_COUPLE, PayTier.UNSKILLED, 12), 250, 20, 1, 5, 0, .5, 0);
        holds(mix.outsideCell(mix.bal.unemployed(UnemployedHousehold.Status.ON_EI), 15), 80, 5, 1, 0, 2, 0, 0);
        holds(mix.outsideCell(mix.bal.unemployed(UnemployedHousehold.Status.OFF_EI), 20), 30, 0, 0, 0, 0, 0, 0);
        holds(mix.outsideCell(mix.bal.students(), 12), 40, 0, 0, 0, 8, 0, 0);
        holds(mix.outsideCell(mix.bal.orphans(AgeBand.CHILD), 10), 5, 0, 3, 0, 0, 0, 0);
        // ...and a young family, who move up at 35 (HS2).
        holds(mix.youngCell(FamilyStructure.COUPLE_BABY, PayTier.SKILLED, 30), 150, 10, 1, 0, 0, 1, 0);
        // The census's own reshuffles, no flow explains them: everyone's count drifts, and a baby's couple grows a child.
        final double DRIFT = .98;
        mix.drift(DRIFT);
        mix.expect(FamilyStructure.SINGLE_ADULT, PayTier.PROFESSIONAL, 20)
                .expect(FamilyStructure.SINGLE_PARENT, PayTier.UNSKILLED, 20)
                .expect(FamilyStructure.SINGLE_ADULT, PayTier.UNSKILLED, 10)
                .expect(FamilyStructure.COUPLE_BABY, PayTier.SKILLED, 40)
                .expect(FamilyStructure.COUPLE_CHILD, PayTier.SKILLED, 30);

        double[] heldBefore = held(mix.bal);
        mix.bal.setFlows(.1, .1, .1, .1, .2, .05, 4, .1, .1);
        mix.run();
        double[] heldAfter = held(mix.bal);
        double[] gone = left(mix.bal);
        for (int k = 0; k < heldAfter.length; k++) {
            check("what is held of " + STOCK_NAMES[k] + ", and what left, is what was held",
                    heldAfter[k] + gone[k], heldBefore[k]);
        }
        boolean everyFlowRan = true;
        for (int kind = 0; kind < HouseholdBalance.FLOW_KINDS; kind++) {
            everyFlowRan &= mix.bal.getFlowHouseholds(kind) > 0;
        }
        assertTrue("fixture: every kind of flow moved households", everyFlowRan);
        assertTrue("...money left the city and an estate repaid the bank",
                mix.bal.getTakenAway() > 0 && mix.bal.getEstateRepaid() > 0 && mix.bal.getWrittenOff() > 0);
        assertTrue("...and the pool still had a reshuffle to net", mix.bal.getPoolSavings() > 0);
        // HL2: the census's own two lines are deleted, every cell weighing in the savings pool; what they watched is the savings held.
        check("no savings stranded by the census and none made by it: the savings held, and what left, are what was held",
                heldAfter[0] + gone[0], heldBefore[0]);

        /* ======= 7. the orphans weigh by their people ======= */
        out.println("\n--- the orphans weigh by their people ---");

        // Ten households of orphans shrink to four, and the unskilled single adults grow by the six: the households the pool pays the released out to.
        Town fading = new Town();
        Household children = holds(fading.outsideCell(fading.bal.orphans(AgeBand.CHILD), 10), 5, 0, 3, 0, 0, 0, 0);
        Household singles = fading.bal.cell(FamilyStructure.SINGLE_ADULT, PayTier.UNSKILLED);
        final double ORPHANS_LEFT = 6;
        fading.expectOutside(children, 10 - ORPHANS_LEFT)
                .expect(FamilyStructure.SINGLE_ADULT, PayTier.UNSKILLED, ORPHANS_LEFT);
        double fadingShares = across(fading.bal, HouseholdFlowCheck::sharesOf);
        double[] fadingHeld = held(fading.bal);
        fading.run();

        check("the register is whole: the shares across the city are as they were",
                across(fading.bal, HouseholdFlowCheck::sharesOf), fadingShares);
        check("...the shrinking orphans keep theirs, per household", children.shares[0], 3);
        check("...and the households that grew hold the shares the orphans released",
                total(singles, c -> c.shares[0]), ORPHANS_LEFT * 3);
        check("...none left the city", sharesTakenAway(fading.bal), 0);
        check("the released savings reached them too", total(singles, c -> c.savings), ORPHANS_LEFT * 5);
        check("no savings are stranded in a pool nobody is handed: the savings held, and what left, are what was held",
                held(fading.bal)[0] + left(fading.bal)[0], fadingHeld[0]);

        // Five households of orphans arrive, holding something, while the unskilled couples with a child shrink by five.
        // The couples owe, and drive: what they release of that is no child's to claim (HS1's review).
        Town arriving = new Town();
        Household youngsters = holds(arriving.outsideCell(arriving.bal.orphans(AgeBand.CHILD), 4), 5, 0, 1, 0, 0, 0, 0);
        Household fathers = holds(arriving.cell(FamilyStructure.COUPLE_CHILD, PayTier.UNSKILLED, 20), 200, 30, 4, 0, 10, 1.5, 0);
        final double ORPHANS_ARRIVE = 5;
        arriving.expectOutside(youngsters, 4 + ORPHANS_ARRIVE)
                .expect(FamilyStructure.COUPLE_CHILD, PayTier.UNSKILLED, 20 - ORPHANS_ARRIVE);
        double youngSavings = total(youngsters, c -> c.savings), youngShares = total(youngsters, c -> c.shares[0]);
        double[] arrivingHeld = held(arriving.bal);
        arriving.run();

        double released = ORPHANS_ARRIVE * 200;
        check("a growing orphan cell makes no savings: the savings held, and what left, are what was held",
                held(arriving.bal)[0] + left(arriving.bal)[0], arrivingHeld[0]);
        check("...it claimed from the pool: the savings it gained are what the pool handed it",
                total(youngsters, c -> c.savings) - youngSavings, arriving.bal.getPoolSavings());
        assertTrue("...and it gained some", arriving.bal.getPoolSavings() > 0);
        check("...what it gained and what left the city are what the couples released",
                arriving.bal.getPoolSavings() + arriving.bal.getTakenAway(), released);
        check("...the shares likewise: the cell's gain and what left are what the couples released",
                total(youngsters, c -> c.shares[0]) - youngShares + arriving.bal.getSharesTakenAway(0),
                ORPHANS_ARRIVE * 4);
        check("the couples keep their savings a household", fathers.savings, 200);
        check("a growing orphan cell claims none of the couples' debt", youngsters.debt, 0);
        check("...none of their student loans", youngsters.studentDebt, 0);
        check("...and none of their cars", youngsters.cars, 0);
        check("...the cars the couples released are kept or left the city, none made or lost",
                total(fathers, c -> c.cars) + total(youngsters, c -> c.cars) + arriving.bal.getCarsTakenAway(), 20 * 1.5);

        /* ======= 8. counted in a real run ======= */
        out.println("\n--- counted in a real run ---");

        // A founded city, as RestaurantsCheck builds one: a temporary folder, never a save slot.
        Path dir = TempDirs.create("householdflowcheck");
        GameFiles files = new GameFiles(dir.resolve("data"), dir.resolve("no-legacy"));
        Game game = new Game(files);
        quietly(game::run);
        quietly(() -> {
            game.getGovernmentInvestor().spend(-4_000_000 * PriceLevel.FACTOR);
            game.getLandManager().setOwnedSqFt(game.getLandManager().getOwnedSqFt() + 20_000_000L);
            LongPlaytest.build(game, "House", 60);
            LongPlaytest.build(game, "Convenience Store", 4);
            LongPlaytest.build(game, "Mixed Farm", 3);
            LongPlaytest.build(game, "Coal Power Plant", 1);
            LongPlaytest.build(game, "Water Treatment Plant", 1);
            LongPlaytest.build(game, "Paved Road", 6);
            game.simulateMonths(3);
        });

        /** Months counted: five years, enough for a pyramid's retirements and deaths to come round. */
        final int MONTHS = 60;
        double[] movedHouseholds = new double[HouseholdBalance.FLOW_KINDS];
        double[] movedSavings = new double[HouseholdBalance.FLOW_KINDS];
        double pooled = 0, heirsGot = 0, bankGot = 0, lost = 0;
        for (int m = 0; m < MONTHS; m++) {
            quietly(() -> game.simulateMonths(1));
            HouseholdBalance books = game.getHouseholdBalance();
            for (int kind = 0; kind < HouseholdBalance.FLOW_KINDS; kind++) {
                movedHouseholds[kind] += books.getFlowHouseholds(kind);
                movedSavings[kind] += books.getFlowSavings(kind);
            }
            pooled += books.getPoolSavings();
            heirsGot += books.getEstatePassed();
            bankGot += books.getEstateRepaid();
            lost += books.getEstateWrittenOff();
        }
        double byFlow = 0;
        for (double s : movedSavings) byFlow += s;
        out.printf("   %d months: what the flows carried, and what the pool handed what no flow explained%n", MONTHS);
        out.printf("   %-14s %16s %20s%n", "flow", "households", "savings carried");
        for (int kind = 0; kind < HouseholdBalance.FLOW_KINDS; kind++) {
            out.printf("   %-14s %,16.2f %,20.2f%n", KINDS[kind], movedHouseholds[kind], movedSavings[kind]);
        }
        out.printf("   %-14s %16s %,20.2f%n", "the pool", "", pooled);
        out.printf("   the flows moved %.1f%% of the savings that changed cells, the pool the rest%n",
                byFlow + pooled > 0 ? 100 * byFlow / (byFlow + pooled) : 0.0);
        HouseholdBalance last = game.getHouseholdBalance();
        out.printf("   estates: %,.2f of savings passed to heirs, %,.2f repaid the bank, %,.2f written off%n",
                heirsGot, bankGot, lost);
        out.printf("   net worth a household against a working one's: the retired %.2f, seniors alone %.2f,"
                + " elder couples %.2f%n", last.getRetiredToWorkingNetWorth(),
                last.getSeniorsAloneToWorkingNetWorth(), last.getElderCouplesToWorkingNetWorth());

        assertTrue("the retirements and the deaths moved households in the city's months",
                movedHouseholds[HouseholdBalance.RETIRING] + movedHouseholds[HouseholdBalance.PARTNER_DIES]
                        + movedHouseholds[HouseholdBalance.DYING_ALONE] > 0);
        assertTrue("...and moved savings with them",
                movedSavings[HouseholdBalance.RETIRING] + movedSavings[HouseholdBalance.PARTNER_DIES]
                        + movedSavings[HouseholdBalance.DYING_ALONE] > 0);

        /* ======= 9. what a household remembers goes with it (PH1) ======= */
        out.println("\n--- what a household remembers goes with it ---");

        final double SHORT = .5, AT_FULL = .25;
        final double LOOKING = 200, MOVED = 103, STOOD = 10;

        // PH1's own month: nobody off EI but the dust, which went hungry, and 103 of those on EI past their claims.
        Town dust = new Town();
        Household fed = ate(dust.outsideCell(dust.bal.unemployed(UnemployedHousehold.Status.ON_EI), LOOKING), 0, 0);
        Household hungry = ate(dust.outsideCell(dust.bal.unemployed(UnemployedHousehold.Status.OFF_EI), DUST), SHORT, AT_FULL);
        dust.expectOutside(fed, LOOKING - MOVED).expectOutside(hungry, MOVED);
        dust.settle();
        check("fixture: the 103 are in the cell the dust went hungry in", hungry.households(), MOVED);
        check("...fed at the last sale, they are not hungry", dust.bal.getHungryPeople(), 0);
        check("...nor would they be at full shelves", dust.bal.getHungryAtFullShelves(), 0);

        // A real cell that went hungry: its own people are counted, and nobody who came into it.
        Town joined = new Town();
        Household stayFed = ate(joined.outsideCell(joined.bal.unemployed(UnemployedHousehold.Status.ON_EI), LOOKING), 0, 0);
        Household went = ate(joined.outsideCell(joined.bal.unemployed(UnemployedHousehold.Status.OFF_EI), STOOD), SHORT, AT_FULL);
        double heads = went.headcount();
        joined.expectOutside(stayFed, LOOKING - MOVED).expectOutside(went, STOOD + MOVED);
        joined.settle();
        check("households into a cell that went hungry: its own are the hungry", joined.bal.getHungryPeople(), STOOD * heads * SHORT);
        check("...and at full shelves", joined.bal.getHungryAtFullShelves(), STOOD * heads * AT_FULL);

        // ...and the other way: the hungry who change cell are still hungry.
        Town left = new Town();
        Household wentShort = ate(left.outsideCell(left.bal.unemployed(UnemployedHousehold.Status.ON_EI), LOOKING), SHORT, AT_FULL);
        Household full = ate(left.outsideCell(left.bal.unemployed(UnemployedHousehold.Status.OFF_EI), STOOD), 0, 0);
        left.expectOutside(wentShort, LOOKING - MOVED).expectOutside(full, STOOD + MOVED);
        left.settle();
        check("households out of a cell that went hungry are hungry where they came to", left.bal.getHungryPeople(), LOOKING * heads * SHORT);
        check("...and at full shelves", left.bal.getHungryAtFullShelves(), LOOKING * heads * AT_FULL);

        // Nobody the city lost is hungry in it, and nobody it gained was at its last sale.
        Town grown = new Town();
        Household more = ate(grown.cell(FamilyStructure.COUPLE, PayTier.SKILLED, 100), SHORT, AT_FULL);
        Household fewer = ate(grown.cell(FamilyStructure.SINGLE_ADULT, PayTier.SKILLED, 40), SHORT, AT_FULL);
        grown.expect(FamilyStructure.COUPLE, PayTier.SKILLED, 160);
        grown.settle();
        check("sixty couples new to the city bought nothing at its last sale",
                grown.bal.getHungryPeople(), (100 * more.headcount() + 40 * fewer.headcount()) * SHORT);
        Town away = new Town();
        ate(away.cell(FamilyStructure.COUPLE, PayTier.SKILLED, 100), SHORT, AT_FULL);
        away.expect(FamilyStructure.COUPLE, PayTier.SKILLED, 60);
        away.settle();
        check("forty couples who left it are not hungry in it", away.bal.getHungryPeople(), 60 * more.headcount() * SHORT);

        // A widow's meal is for one; the couple's dead is not hungry.
        Town widow = new Town();
        Household pairs = ate(widow.cell(FamilyStructure.SENIOR_COUPLE, PayTier.SKILLED, 100), SHORT, AT_FULL);
        double bereaved = .1 * 200;
        widow.expectRetired(FamilyStructure.SENIOR_COUPLE, 100 - bereaved).expectRetired(FamilyStructure.SENIOR_ALONE, bereaved);
        widow.bal.setFlows(0, 0, 0, .1, 0, 0, 0);
        widow.settle();
        check("fixture: twenty of the couples lost one", pairs.households(), 100 - bereaved);
        check("...by the flow, and not the pool", widow.bal.getFlowHouseholds(HouseholdBalance.PARTNER_DIES), bereaved);
        check("a widow is counted for herself, at the meal the two of them had",
                widow.bal.getHungryPeople(), ((100 - bereaved) * 2 + bereaved) * SHORT);

        // ...and into a cell with people of its own (REV-MKR2): twenty wholly hungry widows among the fed are twenty hungry.
        double lived = 20, died = .1 * lived;
        for (boolean hungryPairs : new boolean[] { true, false }) {
            Town among = new Town();
            ate(among.cell(FamilyStructure.SENIOR_COUPLE, PayTier.SKILLED, 100), hungryPairs ? 1 : 0, hungryPairs ? .5 : 0);
            Household alone = ate(among.cell(FamilyStructure.SENIOR_ALONE, PayTier.SKILLED, lived), hungryPairs ? 0 : 1, hungryPairs ? 0 : .5);
            Household heirs = ate(among.cell(FamilyStructure.COUPLE, PayTier.SKILLED, 10), 0, 0);
            among.expectRetired(FamilyStructure.SENIOR_COUPLE, 100 - bereaved).expectRetired(FamilyStructure.SENIOR_ALONE, lived - died + bereaved);
            among.bal.setFlows(0, 0, 0, .1, 0, 0, 0);
            among.settle();
            double pairsLeft = (100 - bereaved) * 2, ownLeft = lived - died, all = pairsLeft + bereaved + ownLeft + 10 * heirs.headcount();
            double hungryNow = hungryPairs ? pairsLeft + bereaved : ownLeft;
            String who = hungryPairs ? " (the widows went hungry)" : " (the others did)";
            check("fixture: twenty widows joined the " + ownLeft + " left of twenty who lived alone" + who, alone.households(), ownLeft + bereaved);
            check("...by the flow, and not the pool" + who, among.bal.getFlowHouseholds(HouseholdBalance.PARTNER_DIES), bereaved);
            check("the hungry are the hungry, and nobody beside them" + who, among.bal.getHungryPeople(), hungryNow);
            check("...and at full shelves" + who, among.bal.getHungryAtFullShelves(), hungryNow * .5);
            check("...of everybody left, whom the sale measured" + who, among.bal.getHungerRate(), hungryNow / all);
        }

        // The pool the same: a household that comes out of it into a smaller home brings the people who live there.
        Town reshuffled = new Town();
        Household parents = ate(reshuffled.cell(FamilyStructure.COUPLE_CHILD, PayTier.SKILLED, 100), 1, 1);
        Household flats = ate(reshuffled.cell(FamilyStructure.SINGLE_ADULT, PayTier.SKILLED, 40), 0, 0);
        reshuffled.expect(FamilyStructure.COUPLE_CHILD, PayTier.SKILLED, 80).expect(FamilyStructure.SINGLE_ADULT, PayTier.SKILLED, 80);
        reshuffled.settle();
        check("fixture: twenty hungry couples with a child are forty singles among forty fed", flats.households(), 80);
        assertTrue("...and there were more at their table than the forty", 20 * parents.headcount() > 40);
        check("the forty are hungry, and the forty they joined are not", reshuffled.bal.getHungryPeople(), 80 * parents.headcount() + 40);

        // No history is not "fed" (REV-MKR2): who came since is in neither half of the share.
        check("sixty couples nobody fed yet do not water the share down", grown.bal.getHungerRate(), SHORT);
        check("...nor is it struck on them", grown.bal.getHungerPricedOut(), AT_FULL);
        Town influx = new Town();
        Household here = ate(influx.cell(FamilyStructure.COUPLE, PayTier.SKILLED, 10), 0, 0);
        Household came = influx.cell(FamilyStructure.SINGLE_ADULT, PayTier.UNSKILLED, 0);
        influx.expect(FamilyStructure.SINGLE_ADULT, PayTier.UNSKILLED, 1000);
        influx.settle();
        check("fixture: a thousand came into a cell that had nobody in it", came.households(), 1000);
        assertTrue("an influx there is no food for yet: the ten who were here are fed, and that is the reading",
                influx.bal.isHungerMeasured() && influx.bal.getHungerRate() == 0);
        check("...of their own number, and the thousand are the ones it has none of", influx.bal.getMeasuredPeople(), 10 * here.headcount());
        check("......by name", influx.bal.getUnmeasuredPeople(), 1000 * came.headcount());
        String food = CityNeeds.food(influx.bal).reading(), note = Pieces.goingShortNote(influx.bal);
        Pieces.Hunger card = Pieces.hunger(influx.bal);
        String missing = String.format("%,.0f not measured yet", 1000 * came.headcount());
        out.println("   " + food + " | " + note + " | " + card.figure() + " | " + card.sentence());
        assertTrue("FOOD calls only the ones measured fed, and shows how many are not", food.equals("everybody measured fed · " + missing));
        assertTrue("...nor does the sidebar's circle call the city fed", CityNeeds.figure(CityNeeds.food(influx.bal), null).equals("measured fed"));
        assertTrue("GOING SHORT says it of them, and shows the rest", note.equals("everybody measured can eat · " + missing));
        assertTrue("WHO GOES WITHOUT the same, the figure and the sentence", card.figure().equals("nobody measured ate less than a basket")
                && card.sentence().startsWith("Everybody measured") && card.sentence().contains(missing));
        assertTrue("...and no word says it of everybody here", !food.contains("everybody fed") && !note.contains("everybody can eat")
                && !card.sentence().contains("Everybody was"));
        ate(here, 0, 0);
        ate(came, 1, 0);
        influx.settle();
        check("...and after their first sale, which had nothing for them, the thousand are hungry", influx.bal.getHungryPeople(), 1000 * came.headcount());
        check("......of everybody the sale measured", influx.bal.getHungerRate(), 1000 * came.headcount() / (1000 * came.headcount() + 10 * here.headcount()));
        check("......for want of stock: at full shelves they would have eaten", influx.bal.getHungerPricedOut(), 0);
        assertTrue("...everybody here is measured now, and the words show nobody missing", influx.bal.getUnmeasuredPeople() < 1e-9
                && CityNeeds.unmeasured(influx.bal).isEmpty() && !CityNeeds.food(influx.bal).reading().contains("measured"));
        ate(here, 0, 0);
        ate(came, 0, 0);
        influx.settle();
        assertTrue("...and once a sale fed them all, everybody is fed, with nobody left out of it", CityNeeds.food(influx.bal).reading().equals("everybody fed")
                && CityNeeds.figure(CityNeeds.food(influx.bal), null).equals("all fed")
                && Pieces.goingShortNote(influx.bal).equals("everybody can eat")
                && Pieces.hunger(influx.bal).sentence().equals("Everybody was handed a basket a head or ate out."));
        Town founded = new Town();
        founded.expect(FamilyStructure.COUPLE, PayTier.SKILLED, 100);
        founded.settle();
        check("fixture: a hundred couples came to an empty town", founded.bal.cell(FamilyStructure.COUPLE, PayTier.SKILLED).households(), 100);
        assertTrue("a town of newcomers alone has no reading: no share, no hungry, and not a fed city",
                !founded.bal.isHungerMeasured() && founded.bal.getHungerRate() == 0 && founded.bal.getHungryPeople() == 0
                        && founded.bal.getHungerPricedOut() == 0 && founded.bal.getHungerShortOfStock() == 0);
        founded.settle();
        assertTrue("...nor after a month with no sale in it", !founded.bal.isHungerMeasured());
        ate(founded.bal.cell(FamilyStructure.COUPLE, PayTier.SKILLED), SHORT, AT_FULL);
        founded.settle();
        assertTrue("...and has one from its first sale", founded.bal.isHungerMeasured() && Math.abs(founded.bal.getHungerRate() - SHORT) < TOLERANCE);

        Town still = new Town();
        Household a = ate(still.cell(FamilyStructure.COUPLE, PayTier.SKILLED, 100), SHORT, AT_FULL);
        Household b = ate(still.cell(FamilyStructure.SINGLE_ADULT, PayTier.UNSKILLED, 40), .2, .1);
        Household o = ate(still.outsideCell(still.bal.unemployed(UnemployedHousehold.Status.OFF_EI), STOOD), .9, .8);
        double atHunger = 100 * a.headcount() * SHORT + 40 * b.headcount() * .2 + STOOD * o.headcount() * .9;
        double atFull = 100 * a.headcount() * AT_FULL + 40 * b.headcount() * .1 + STOOD * o.headcount() * .8;
        still.settle();
        check("a quiet month counts every cell at its own outcome", still.bal.getHungryPeople(), atHunger);
        check("...and at full shelves", still.bal.getHungryAtFullShelves(), atFull);

        // The year's income and the ceiling on debt, in the same move, with the stocks they move as.
        Town kept = new Town();
        Household rich = holds(kept.outsideCell(kept.bal.unemployed(UnemployedHousehold.Status.ON_EI), LOOKING), 100, 40, 0, 0, 0, 0, 0);
        Household poor = holds(kept.outsideCell(kept.bal.unemployed(UnemployedHousehold.Status.OFF_EI), STOOD), 5, 4, 0, 0, 0, 0, 0);
        for (Household c : kept.bal.cells()) c.capitalCeiling = 0;
        rich.meansIncome = 7;
        poor.meansIncome = 1;
        rich.capitalCeiling = 50;
        poor.capitalCeiling = 5;
        kept.expectOutside(rich, LOOKING - MOVED).expectOutside(poor, STOOD + MOVED);
        kept.run();
        check("the year's investment income comes with the household", poor.meansIncome, (STOOD * 1 + MOVED * 7) / (STOOD + MOVED));
        check("...as its savings do", poor.savings, (STOOD * 5 + MOVED * 100) / (STOOD + MOVED));
        check("...and what it leaves behind is its cell's as it was", rich.meansIncome, 7);
        check("the most it may owe comes with it too", poor.capitalCeiling, (STOOD * 5 + MOVED * 50) / (STOOD + MOVED));
        assertTrue("...and neither is made nor lost, and no ceiling is under the debt it is struck on",
                Math.abs(across(kept.bal, c -> c.meansIncome) - (LOOKING * 7 + STOOD)) < 1e-9
                        && Math.abs(across(kept.bal, c -> c.capitalCeiling) - (LOOKING * 50 + STOOD * 5)) < 1e-9
                        && poor.capitalCeiling >= poor.debt && rich.capitalCeiling >= rich.debt);
        Town free = new Town();
        Household any = holds(free.outsideCell(free.bal.unemployed(UnemployedHousehold.Status.ON_EI), LOOKING), 1, 1, 0, 0, 0, 0, 0);
        Household to = free.outsideCell(free.bal.unemployed(UnemployedHousehold.Status.OFF_EI), STOOD);
        free.expectOutside(any, LOOKING - MOVED).expectOutside(to, STOOD + MOVED);
        free.run();
        assertTrue("with the rule off no household has a ceiling, before or after",
                Double.isInfinite(any.capitalCeiling) && Double.isInfinite(to.capitalCeiling));

        out.println();
        if (fails == 0) {
            out.println("Money follows people: each flow carries its cell's average, and nothing is made or lost.");
        } else {
            out.println(fails + " check(s) failed.");
            System.exit(1);
        }
    }
}
