package ham.citybuildersim;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.DoubleFunction;

/**
 * What the Policy tab's minimum-wage page draws (WS1): the floor against the going rate and the unskilled wage, against the average wage and the world's
 * nations, what a full-time floor job pays for, who is paid it or near it, the tie, the move a staged floor makes, every job's target at the two floors,
 * the joined market, and the words that go beside them. A read of the city at one moment and a staged floor; nothing kept, nothing booked, no JavaFX.
 *
 * WHY (WS1; docs/studies/spec-wages.md 3.6). The page's rule is the screens' rule - every figure through a public model getter, never recomputed in the
 * screen - and the page needs a dozen figures that no one getter holds: the floor's share of the going rate and of the average wage, the cover of a
 * floor job, the workers a staged floor lifts and what they are paid at the two targets, the nations the gauge is drawn against. They are made once, here,
 * where a harness (PolicyPreviewCheck) can hold each to a hand sum of the model's own getters, and the screen only paints them. The words take the
 * screen's money writer as an argument, so the model makes no "$" of its own and one writer serves the whole page.
 *
 * A NUMBER THAT HAS NO MEANING IS NaN, NOT 0: a share of an average nobody is paid, a share of a going rate of nothing, an average pay of no workers.
 * The screen writes NaN as a dash (Formats), and a 0 would be read as a fact.
 */
public final class FloorView {

    /** The right end of the gauge against the going rate: 1.5 times it, over the floor a player would ever mean to set. */
    public static final double GAUGE_TOP = 1.5;

    /** Under this share of the going rate the floor never binds: the market alone stops at it (LabourMarket.MIN_MULTIPLE). */
    public static final double NEVER_UNDER = LabourMarket.MIN_MULTIPLE;

    /** Over this share of the going rate the floor binds even when hands are short: the going rate is what the market pays at exactly enough workers. */
    public static final double ALWAYS_OVER = 1.0;

    /** The nation at this percentile (nearest rank, counted from the lowest ratio) is the bottom of the middle band of nations. */
    public static final double BAND_LOW_PERCENTILE = .10;

    /** The nation at this percentile (nearest rank) is the top of the middle band of nations. */
    public static final double BAND_HIGH_PERCENTILE = .90;

    /** The world file's id for Canada, the nation the page names beside the lowest and the highest. */
    public static final String CANADA = "CAN";

    /** What a job's row says when the city has no posts of it. */
    public static final String NO_POSTS_WORDS = "no posts here";

    /** Where a floor sits against the going rate: it never binds, binds only while hands are plentiful, or binds always. */
    public enum Zone { NEVER, GLUT, ALWAYS }

    /** A nation with a minimum-wage-to-average-wage figure in the world file (key "kaitz"). */
    public record Nation(String id, String name, double kaitz) { }

    /** One job type's row: its posts and fill, its wage, its target at the floor in force and at the staged floor, whether the staged floor moves it. */
    public record JobRow(JobType job, long posts, double filled, double wage, double targetNow, double targetStaged, boolean moved, boolean noPosts) { }

    /** The zone a share of the going rate falls in: under NEVER_UNDER never, over ALWAYS_OVER always, else GLUT; null when the share is not a number. */
    public static Zone zoneOf(double shareOfGoingRate) {
        if (Double.isNaN(shareOfGoingRate)) return null;
        if (shareOfGoingRate < NEVER_UNDER) return Zone.NEVER;
        if (shareOfGoingRate > ALWAYS_OVER) return Zone.ALWAYS;
        return Zone.GLUT;
    }

    private static final Formats FORMAT = Formats.INSTANCE;

    private final WageBand lowestBand = WageBand.values()[0];

    private final double stagedFloor;

    // Against the going rate.
    private final double goingRate, floor, staged, unskilledWage, held, heldNow;
    private final double floorOverGoing, stagedOverGoing, unskilledOverGoing;

    // Against the average wage, the nations.
    private final double averageWage, floorOverAverage, stagedOverAverage, heldNowOverAverage, lowBandsShare;
    private final List<Nation> nations;
    private final Nation lowestNation, highestNation, canada, bandLow, bandHigh;
    private final int nationsInBand;

    // What a full-time floor job pays for.
    private final double payslipShare, takeHome, rent, food, fees, costSum, left, cover;

    // Who is near it.
    private final double[] paid, near;
    private final double paidTotal, nearTotal, postsFilled, everyoneElse;

    // The tie.
    private final LabourMarket.FloorTie tie;
    private final double tieShare, enteringShare;

    // The preview, the floor's own move only.
    private final double lifted, liftedShare, liftedPayNow, liftedPayThen, payrollNow, payrollThen, payrollMove;

    // ...and its hold next month (WGB1).
    private final double liftedNext, liftedNextShare, liftedPayToday, liftedPayNext, payrollNextNow, payrollNextThen, liftedAnyway, anywayTarget;
    private final double floorNextNow, floorNextThen, passingNext, passingPay, fallingNext, fallingShare, stagedTieShare;

    // Per job, and the joined market.
    private final List<JobRow> jobs;
    private final boolean joined;

    /** The page's figures for a city and a staged real floor, in founding money as the dial holds it (the floor in force, LabourMarket.getMinimumWage(), when nothing is staged). */
    public static FloorView of(Game g, double stagedFloor) {
        return new FloorView(g, stagedFloor);
    }

    private FloorView(Game g, double stagedFloor) {
        this.stagedFloor = stagedFloor;
        LabourMarket market = g.getLabourMarket();
        PopulationManager people = g.getPopulationManager();

        goingRate = market.cashGoingRate();
        floor = market.cashMinimumWage();
        staged = market.cashAt(stagedFloor);
        // The floors as the dial holds them (REV-WGB1): under the tie to the average wage the share is held to its bounds, so a dial past 70% of the
        // average holds the floor at 70% of it; the dial itself under the other ties. What the shares, the zones, the rows and the year read.
        double cappedNow = PolicyPreview.floorCappedAt(g, market.getMinimumWage()), cappedThen = PolicyPreview.floorCappedAt(g, stagedFloor);
        held = market.cashAt(cappedThen);
        heldNow = market.cashAt(cappedNow);
        unskilledWage = market.getWage(JobType.NO_DIPLOMA);
        floorOverGoing = over(floor, goingRate);
        stagedOverGoing = over(held, goingRate);
        unskilledOverGoing = over(unskilledWage, goingRate);

        // Every job: posts and the posts filled as getJobsFilled() counts them (posts x fill rate, unrounded).
        long[] posts = people.getJobs();
        double[] fill = people.getJobFillRate();
        List<JobRow> rows = new ArrayList<>();
        double filledTotal = 0, lowBandsFilled = 0;
        for (JobType job : JobType.values()) {
            int i = job.ordinal();
            long n = i < posts.length ? posts[i] : 0;
            double filled = i < posts.length && i < fill.length ? posts[i] * fill[i] : 0;
            double now = market.targetWageAt(job, cappedNow);
            double then = market.targetWageAt(job, cappedThen);
            rows.add(new JobRow(job, n, filled, market.getWage(job), now, then, PolicyPreview.floorMoves(now, then), n == 0));
            filledTotal += filled;
            if (WageBand.of(job).ordinal() < 2) lowBandsFilled += filled;
        }
        jobs = Collections.unmodifiableList(rows);
        postsFilled = filledTotal;
        lowBandsShare = over(lowBandsFilled, filledTotal);

        // The average wage, and the floor's share of it.
        averageWage = people.getAverageWage();
        boolean employed = averageWage > 0 && Double.isFinite(averageWage);
        floorOverAverage = employed ? floor / averageWage : Double.NaN;
        stagedOverAverage = employed ? held / averageWage : Double.NaN;
        heldNowOverAverage = employed ? heldNow / averageWage : Double.NaN;

        // The nations: every one with a finite ratio, lowest first.
        List<Nation> found = new ArrayList<>();
        for (WorldMeasures.Place place : WorldMeasures.load().nations()) {
            double ratio = place.value("kaitz");
            if (Double.isFinite(ratio)) found.add(new Nation(place.id(), place.name(), ratio));
        }
        found.sort(Comparator.comparingDouble(Nation::kaitz).thenComparing(Nation::id));
        nations = Collections.unmodifiableList(found);
        lowestNation = found.isEmpty() ? null : found.get(0);
        highestNation = found.isEmpty() ? null : found.get(found.size() - 1);
        Nation can = null;
        for (Nation n : found) if (CANADA.equals(n.id())) can = n;
        canada = can;
        bandLow = found.isEmpty() ? null : found.get(nearestRank(BAND_LOW_PERCENTILE, found.size()) - 1);
        bandHigh = found.isEmpty() ? null : found.get(nearestRank(BAND_HIGH_PERCENTILE, found.size()) - 1);
        int inside = 0;
        if (bandLow != null) for (Nation n : found) if (n.kaitz() >= bandLow.kaitz() && n.kaitz() <= bandHigh.kaitz()) inside++;
        nationsInBand = inside;

        // What a full-time floor job pays for: the take-home at the lowest band's payslip, against a person living alone.
        HouseholdAccounts households = g.getHouseholds();
        payslipShare = g.getEconomyManager().getTaxPolicy().payslipShare(lowestBand);
        takeHome = floor * (1 - payslipShare);
        rent = households.rentPerHousehold();
        food = households.shoppingPerHead();
        fees = households.feesPerHead();
        costSum = rent + food + fees;
        left = takeHome - costSum;
        cover = PolicyPreview.floorJobCover(g);

        // Who is paid the floor, who is a little over it, and everyone else.
        paid = people.workersPaidTheFloor(market);
        near = people.workersNearTheFloor(market);
        double paidSum = 0, nearSum = 0;
        for (double v : paid) paidSum += v;
        for (double v : near) nearSum += v;
        paidTotal = paidSum;
        nearTotal = nearSum;
        everyoneElse = postsFilled - paidSum - nearSum;

        // The tie, and the share choosing the average wage now would hold.
        tie = market.getFloorTie();
        tieShare = market.getTieShare();
        enteringShare = employed
                ? Math.max(LabourMarket.MIN_TIE_SHARE, Math.min(LabourMarket.MAX_TIE_SHARE, floorOverAverage))
                : LabourMarket.DEFAULT_TIE_SHARE;

        // The staged floor's own move.
        PolicyPreview.FloorMove move = PolicyPreview.floorMoveAt(g, stagedFloor);
        lifted = move.workers();
        liftedShare = over(move.workers(), postsFilled);
        liftedPayNow = move.workers() > 0 ? move.payNow() / move.workers() : Double.NaN;
        liftedPayThen = move.workers() > 0 ? move.payThen() / move.workers() : Double.NaN;
        payrollNow = move.billNow();
        payrollThen = move.billThen();
        payrollMove = move.billThen() - move.billNow();

        // ...and its hold next month: the floor as the month strikes it, today's group under it by band, and those falling to it (REV-WGB1).
        PolicyPreview.FloorHold hold = PolicyPreview.floorHoldAt(g, stagedFloor);
        liftedNext = hold.workers();
        liftedNextShare = over(hold.workers(), postsFilled);
        liftedPayToday = hold.workers() > 0 ? hold.payToday() / hold.workers() : Double.NaN;
        liftedPayNext = hold.workers() > 0 ? hold.payNext() / hold.workers() : Double.NaN;
        payrollNextNow = hold.billNow();
        payrollNextThen = hold.billThen();
        liftedAnyway = hold.anyway();
        anywayTarget = hold.anyway() > 0 ? hold.anywayTarget() / hold.anyway() : Double.NaN;
        floorNextNow = hold.floorNow();
        floorNextThen = hold.floorThen();
        passingNext = hold.passing();
        passingPay = hold.passing() > 0 ? hold.passingPay() / hold.passing() : Double.NaN;
        fallingNext = hold.falling();
        fallingShare = over(hold.falling(), postsFilled);
        stagedTieShare = tie == LabourMarket.FloorTie.AVERAGE_WAGE ? market.tieShareSetAt(stagedFloor) : Double.NaN;

        joined = people.fillByBand().joinedAbove(lowestBand);
    }

    /** a over b, NaN when b is not a positive finite number. */
    private static double over(double a, double b) {
        return b > 0 && Double.isFinite(b) ? a / b : Double.NaN;
    }

    /** The 1-based rank of the nearest-rank percentile p among n: ceil(p x n), at least 1 (a hair under it, so an exact product does not round up). */
    private static int nearestRank(double p, int n) {
        return Math.max(1, Math.min(n, (int) Math.ceil(p * n - 1e-9)));
    }

    /* =====================================================================
       AGAINST THE GOING RATE
       ===================================================================== */

    /** The staged floor as the dial holds it: real, in founding money. */
    public double stagedFloor() { return stagedFloor; }
    /** The going rate in today's money: LabourMarket.cashGoingRate(). */
    public double goingRate() { return goingRate; }
    /** The floor in force in today's money: LabourMarket.cashMinimumWage(). */
    public double floor() { return floor; }
    /** The staged floor in today's money, the dial's reading: LabourMarket.cashAt(stagedFloor). */
    public double staged() { return staged; }
    /**
     * The floor the staged dial holds, in today's money (REV-WGB1): LabourMarket.cashAt(PolicyPreview.floorCappedAt()). Under the tie to the average wage
     * the share held to its bounds (a dial at 150% of the average holds the floor at 70% of it); staged() exactly under the other ties.
     */
    public double held() { return held; }

    /**
     * Whether the staged dial and the floor in force give the same floor next month (REV-WGB1): under the tie to the average wage, two settings past
     * 70% of the average; then nobody's pay moves and the card says unchanged. PolicyPreview.floorMoves() on floorNextNow() and floorNextThen().
     */
    public boolean nextUnchanged() { return !PolicyPreview.floorMoves(floorNextNow(), floorNextThen()); }
    /** ...and the floor in force as the tie holds it next month (cashAt(floorCappedAt()) at the floor in force); floor() exactly under the other ties. */
    public double heldNow() { return heldNow; }
    /** What the unskilled job is paid now: the lowest band's job, LabourMarket.getWage(NO_DIPLOMA). */
    public double unskilledWage() { return unskilledWage; }
    /** The floor over the going rate; NaN when the going rate is nothing. */
    public double floorOverGoing() { return floorOverGoing; }
    /** The floor the staged dial holds over the going rate (held()). */
    public double stagedOverGoing() { return stagedOverGoing; }
    /** The unskilled wage over the going rate. */
    public double unskilledOverGoing() { return unskilledOverGoing; }
    /** The zone the floor in force falls in; null when its share is not a number. */
    public Zone floorZone() { return zoneOf(floorOverGoing); }
    /** The zone the floor the staged dial holds falls in. */
    public Zone stagedZone() { return zoneOf(stagedOverGoing); }

    /** The floor the month strikes from the floor in force (heldNow()) over the going rate, and its zone (REV-WGB1: under the tie, after Apply, not the setting's). */
    public double heldNowOverGoing() { return over(heldNow, goingRate); }

    /** ...its zone. */
    public Zone heldNowZone() { return zoneOf(heldNowOverGoing()); }

    /** ...over the average wage; NaN with nobody employed. */
    public double heldNowOverAverage() { return heldNowOverAverage; }

    /** The zone a figure in today's money stands in, by its share of the going rate (zoneOf(): the one boundary, equality in the glut). */
    public Zone zoneAt(double cash) { return zoneOf(over(cash, goingRate)); }

    /* =====================================================================
       AGAINST THE AVERAGE WAGE, AND THE NATIONS
       ===================================================================== */

    /** The average wage: PopulationManager.getAverageWage(), the wage bill over the posts filled (the Rankings'); 0 with nobody employed. */
    public double averageWage() { return averageWage; }
    /** The floor's share of the average wage; NaN with nobody employed. */
    public double floorOverAverage() { return floorOverAverage; }
    /** The share of the average wage the staged dial holds the floor at (held(): under the tie, within its bounds); NaN with nobody employed. */
    public double stagedOverAverage() { return stagedOverAverage; }
    /** The share of the posts filled that are in the two lowest wage bands (why a city reads high against the average wage); NaN with none filled. */
    public double lowBandsShare() { return lowBandsShare; }
    /** The world file's nations with a minimum-wage-to-average-wage figure, lowest first. */
    public List<Nation> nations() { return nations; }
    /** The nation with the lowest ratio; null with none. */
    public Nation lowestNation() { return lowestNation; }
    /** The nation with the highest ratio; null with none. */
    public Nation highestNation() { return highestNation; }
    /** Canada (CANADA); null when the file has no ratio for it. */
    public Nation canada() { return canada; }
    /** The nation at BAND_LOW_PERCENTILE: the bottom of the middle band; null with no nations. */
    public Nation bandLow() { return bandLow; }
    /** The nation at BAND_HIGH_PERCENTILE: the top of the middle band; null with no nations. */
    public Nation bandHigh() { return bandHigh; }
    /** How many nations have a ratio inside the middle band, its two ends included. */
    public int nationsInBand() { return nationsInBand; }

    /* =====================================================================
       WHAT A FULL-TIME FLOOR JOB PAYS FOR
       ===================================================================== */

    /** The share of a lowest-band payslip that does not reach the worker (TaxPolicy.payslipShare()). */
    public double payslipShare() { return payslipShare; }
    /** The floor less the payslip's share. */
    public double takeHome() { return takeHome; }
    /** A home's rent: HouseholdAccounts.rentPerHousehold(). */
    public double rent() { return rent; }
    /** A person's basket: HouseholdAccounts.shoppingPerHead(). */
    public double food() { return food; }
    /** A person's fees: HouseholdAccounts.feesPerHead(). */
    public double fees() { return fees; }
    /** Rent, food and fees: what living alone costs (HouseholdAccounts.costOfLivingAlone()). */
    public double costSum() { return costSum; }
    /** What is left of the take-home after them; negative when the floor does not carry a person. */
    public double left() { return left; }
    /** The take-home over what living alone costs: PolicyPreview.floorJobCover(). */
    public double cover() { return cover; }

    /* =====================================================================
       WHO IS NEAR IT
       ===================================================================== */

    /** The posts filled that the floor is what pays, in this band (PopulationManager.workersPaidTheFloor()). */
    public double paid(WageBand band) { return paid[band.ordinal()]; }
    /** The posts filled that are paid a little over the floor, in this band (PopulationManager.workersNearTheFloor()). */
    public double near(WageBand band) { return near[band.ordinal()]; }
    /** The posts filled in this band that are paid the floor or a little over it: paid(band) and near(band) together. */
    public double atOrNear(WageBand band) { return paid[band.ordinal()] + near[band.ordinal()]; }
    /** The posts filled that the floor is what pays, in every band. */
    public double paidTotal() { return paidTotal; }
    /** The posts filled that are paid a little over it, in every band. */
    public double nearTotal() { return nearTotal; }
    /** The posts filled, unrounded: posts times fill rate over every job, as PopulationManager.getJobsFilled() counts them. */
    public double postsFilled() { return postsFilled; }
    /** The posts filled that are neither paid the floor nor near it. */
    public double everyoneElse() { return everyoneElse; }
    /** The posts paid the floor over the posts filled; NaN with none filled. */
    public double paidShare() { return over(paidTotal, postsFilled); }

    /**
     * The most a worker paidTotal() counts is paid (REV-WGB1): the floor in force as set times 1 + PINNED_TOLERANCE, LabourMarket.isPaidTheFloor()'s rule.
     * Anyone paid less is counted too, so after Apply, before the month strikes the floor, a worker paid under the setting is among them.
     */
    public double paidUpTo() { return floor * (1 + LabourMarket.PINNED_TOLERANCE); }

    /** Whom paidTotal() counts, in words (REV-WGB1), the one limit the tile, the sentence under the knob and the line under the tiles all say. */
    public static final String PAID_LIMIT = "paid up to " + Math.round(LabourMarket.PINNED_TOLERANCE * 100) + "% above the set minimum";

    /** ...and whom nearTotal() counts (LabourMarket.isNearTheFloor()): the band past that limit. */
    public static final String NEAR_LIMIT = "paid more than " + Math.round(LabourMarket.PINNED_TOLERANCE * 100) + "% and up to "
            + Math.round(LabourMarket.NEAR_FLOOR * 100) + "% above the set minimum";

    /** A figure in today's money over the going rate; NaN when the going rate is not a positive number (REV-WGB1: the page compares a setting's with next month's). */
    public double overGoing(double cash) { return over(cash, goingRate); }

    /** ...over the average wage; NaN with nobody employed. */
    public double overAverage(double cash) { return averageWage > 0 && Double.isFinite(averageWage) ? cash / averageWage : Double.NaN; }
    /** The posts paid a little over the floor, over the posts filled; NaN with none filled. */
    public double nearShare() { return over(nearTotal, postsFilled); }
    /** The posts neither paid the floor nor near it, over the posts filled; NaN with none filled. */
    public double everyoneElseShare() { return over(everyoneElse, postsFilled); }

    /* =====================================================================
       THE TIE
       ===================================================================== */

    /** What the floor keeps pace with now. */
    public LabourMarket.FloorTie tie() { return tie; }
    /** The share of the average wage the tie asks (kept, unused, under another tie). */
    public double tieShare() { return tieShare; }
    /** The share choosing the average wage now would hold: the floor's share of it, held to the tie's range; the default share with nobody employed. */
    public double enteringShare() { return enteringShare; }

    /* =====================================================================
       THE PREVIEW: THE FLOOR'S OWN MOVE
       ===================================================================== */

    /** The posts filled in the jobs the staged floor moves (PolicyPreview.floorMoveAt()). */
    public double lifted() { return lifted; }
    /** Those workers over the posts filled; NaN with none filled. */
    public double liftedShare() { return liftedShare; }
    /** Their average monthly pay at the floor in force; NaN with none lifted. */
    public double liftedPayNow() { return liftedPayNow; }
    /** Their average monthly pay at the staged floor; NaN with none lifted. */
    public double liftedPayThen() { return liftedPayThen; }
    /** The city's wage bill a month at every job's target at the floor in force, the posts filled (FloorMove.billNow()). */
    public double payrollNow() { return payrollNow; }
    /** ...and at every job's target at the staged floor, once wages have walked there (FloorMove.billThen()). */
    public double payrollThen() { return payrollThen; }
    /** The city's wage bill a month once wages have walked to the staged floor, less what it is at the floor in force. */
    public double payrollMove() { return payrollMove; }

    /**
     * Today's group (REV-WGB1): for a raised floor the posts filled paid under it today, as the month strikes it (floorNextThen()), whatever their wages
     * do next month; for a lowered one the posts filled paid less next month (PolicyPreview.floorHoldAt()).
     */
    public double liftedNext() { return liftedNext; }
    /** Those workers over the posts filled; NaN with none filled. */
    public double liftedNextShare() { return liftedNextShare; }
    /** Their average monthly pay today; NaN with none in the group. */
    public double liftedPayToday() { return liftedPayToday; }
    /** Their average monthly pay next month at the staged floor; NaN with none in the group. */
    public double liftedPayNext() { return liftedPayNext; }
    /** The city's wage bill next month at the floor in force, the posts filled (FloorHold.billNow()). */
    public double payrollNextNow() { return payrollNextNow; }
    /** ...and at the staged floor (FloorHold.billThen()). */
    public double payrollNextThen() { return payrollNextThen; }
    /** The posts filled among those a raised floor raises to it next month whose own targets are over it: rising there anyway (FloorHold.anyway()). */
    public double liftedAnyway() { return liftedAnyway; }
    /** Their average target, the same at both floors; NaN with none. */
    public double anywayTarget() { return anywayTarget; }
    /** The floor in today's money next month at the floor in force, as the month strikes it (PolicyPreview.floorNextAt(): the tie to the average wage). */
    public double floorNextNow() { return floorNextNow; }
    /** ...and with the staged floor set today: under the tie it can differ from staged() (a share held at MAX_TIE_SHARE). */
    public double floorNextThen() { return floorNextThen; }
    /** Whether the staged floor, as the month strikes it, is over the floor in force's next month (the rows read "under the new floor today"). */
    public boolean raisedNext() { return floorNextThen > floorNextNow && PolicyPreview.floorMoves(floorNextNow, floorNextThen); }
    /** The posts filled in today's group whose wages pass the raised floor next month on their own (FloorHold.passing()). */
    public double passingNext() { return passingNext; }
    /** Their average pay next month, the same at both floors; NaN with none. */
    public double passingPay() { return passingPay; }
    /** The posts filled paid over the raised floor today whose wages fall under it next month, so it holds them at it (FloorHold.falling()). */
    public double fallingNext() { return fallingNext; }
    /** Those workers over the posts filled; NaN with none filled. */
    public double fallingShare() { return fallingShare; }
    /** A count of people over the posts filled (REV-WGB1: each row's count with its own share, so a row reading 0 before reads 0, not the share after); NaN with none filled. */
    public double ofFilled(double count) { return over(count, postsFilled); }

    /* =====================================================================
       PER JOB, AND THE JOINED MARKET
       ===================================================================== */

    /** Every job type's row, in JobType order. */
    public List<JobRow> jobs() { return jobs; }
    /** One job type's row. */
    public JobRow job(JobType job) { return jobs.get(job.ordinal()); }
    /** Whether diploma holders fill the unskilled posts: the lowest band filled as one market with the band above it (BandFill.joinedAbove()). */
    public boolean joined() { return joined; }
    /** The wage the two bands share when they are one market (the unskilled wage); NaN when they are not. */
    public double joinedWage() { return joined ? unskilledWage : Double.NaN; }

    /* =====================================================================
       THE WORDS
       ===================================================================== */

    /**
     * Whom paidTotal() counts, exactly (REV-WGB1): the workers paid up to PINNED_TOLERANCE above the floor in force as set (PAID_LIMIT, paidUpTo()), not those
     * paid the floor itself; or that nobody is, and what unskilled work goes for. `money` is the screen's money writer.
     */
    public String holdsWords(DoubleFunction<String> money) {
        long n = Math.round(paidTotal);
        if (n >= 1) return FORMAT.count(n) + " " + (n == 1 ? "worker is " : "workers are ") + PAID_LIMIT + ": " + money.apply(paidUpTo()) + " a month or less.";
        return "Nobody is " + PAID_LIMIT + ": unskilled work goes for " + money.apply(unskilledWage) + ".";
    }

    /**
     * What today's group under a raised floor was doing without it (WGB1, REV-WGB1), one line: those whose wages pass it next month on their own (the
     * same pay at either floor), and those it raises whose own targets are over it, so it brings the raise sooner. Null when the floor is not raised
     * or neither is anyone.
     */
    public String anywayWords(DoubleFunction<String> money) {
        long group = Math.round(liftedNext), pass = Math.round(passingNext), n = Math.round(liftedAnyway);
        if (!raisedNext() || pass + n < 1) return null;
        String passWords = pass < 1 ? null : pass >= group
                ? "Their wages rise past it next month on their own: " + money.apply(passingPay) + " at either floor."
                : FORMAT.count(pass) + " of them rise past it next month on their own: " + money.apply(passingPay) + " at either floor.";
        if (n < 1) return passWords;
        if (passWords == null && n >= group) {
            return "Their wages were rising to " + money.apply(anywayTarget) + " anyway, at either floor: the floor brings the raise sooner.";
        }
        String anyway = FORMAT.count(n) + (passWords == null ? " of them were rising to " : " more were rising to ") + money.apply(anywayTarget) + " anyway, at either floor.";
        return passWords == null ? anyway : passWords + " " + anyway;
    }

    /**
     * That the tie to the average wage strikes the staged floor at another figure next month (REV-WGB1): a floor staged at the average wage holds the
     * share at MAX_TIE_SHARE, and the month sets the floor at that share of the average before the wages are walked. Null when the month keeps it.
     */
    public String tieWords(DoubleFunction<String> money) {
        if (tie != LabourMarket.FloorTie.AVERAGE_WAGE || !PolicyPreview.floorMoves(staged, floorNextThen)) return null;
        String bound = stagedTieShare >= LabourMarket.MAX_TIE_SHARE ? "at most " + FORMAT.pct(LabourMarket.MAX_TIE_SHARE) + " of it"
                : stagedTieShare <= LabourMarket.MIN_TIE_SHARE ? "at least " + FORMAT.pct(LabourMarket.MIN_TIE_SHARE) + " of it" : null;
        return "Tied to the average wage, the floor " + (bound == null ? "is " : "can be " + bound + ": ") + money.apply(floorNextThen) + " from next month.";
    }

    /** That diploma holders fill the unskilled posts, so both bands pay the one wage; null when the bands are not one market. */
    public String joinedWords(DoubleFunction<String> money) {
        if (!joined) return null;
        WageBand above = WageBand.values()[lowestBand.ordinal() + 1];
        return "One market: " + above.label().toLowerCase(Locale.ROOT) + " holders fill the unskilled posts, so both pay " + money.apply(unskilledWage) + ".";
    }

    /** Why the gauge against the average wage reads high, when it does (the floor's share of it is over the middle band's top); null otherwise. */
    public String readsHighWords() {
        if (bandHigh == null || Double.isNaN(floorOverAverage) || !(floorOverAverage > bandHigh.kaitz())) return null;
        return "This city reads high because " + FORMAT.pct(lowBandsShare) + " of its posts are unskilled or diploma posts, paid near the floor; "
                + "the gauge against unskilled work is the one that says whether the floor bites.";
    }
}
