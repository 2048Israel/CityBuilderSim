package ham.citybuildersim;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Capacity planning for the private sector.
 *
 * Each month every business looks at the demand it can see, forecasts where
 * that demand will be by the time a new building could actually open, and
 * expands if the extra capacity would pay for itself. This is the ordinary
 * operations question - how much capacity do I need, and when do I have to
 * start building it - rather than anything clever.
 *
 * THREE PIECES
 *
 *   1. DEMAND. Each sector measures a different thing, and getting this right
 *      matters more than the forecast does. Real estate looks at JOBS, not
 *      population - population is min(housing, jobs x 2.25), so a landlord
 *      that watched population would conclude demand had stopped exactly
 *      when it was the one causing the shortage. Retail looks at customers
 *      against store coverage. A maker looks at what its market wants
 *      against what it can make.
 *
 *   2. LEAD TIME. A building takes as long as its share of the builders'
 *      site output needs to finish it (leadTime(), BuildingManager.waitFor();
 *      constructionPoints / cityOutput until 0.7.17), so demand is projected
 *      to completion plus a planning horizon.
 *
 *   3. THE BRAKE. Businesses here borrow freely, so something has to stop a
 *      loss-making expansion spiral: a project must service its own debt -
 *      since 0.7.113 the interest on its whole cost, whoever pays (Jerus's
 *      decisions A and A13; Game.consider(), ON ITS WHOLE COST), where until
 *      then a project the till paid for was asked nothing.
 *      That is a business test rather than a credit limit, which is the
 *      honest place for it - the lender is willing, the business shouldn't be.
 *      Since 0.7.11 a landlord's home is asked the mortgage lender's test
 *      instead (Mortgage.decide()); every other order still asks this one.
 *      Both read the rate less the inflation the owners expect since 0.7.42
 *      and 0.7.44 (THE HURDLE IS REAL, realTestRate()).
 *
 * SINCE THE SECTOR TEMPLATE (2026-09-11) this class is the shared
 * arithmetic and the two generic rules - the maker's expansion and the two
 * ways to shrink. Each sector's own decision is Sector.plan(); the landlords,
 * the shops, the builders, the mills and the mines override it, and a
 * sector that is a factory does not. The bank's branch has its own planner
 * here because the bank is not a sector.
 */
public class BusinessInvestment {

    /** The least months of demand growth to build ahead of, on top of the lead time: what a building that opens inside it plans for (horizonFor() grows it with a lead time past it, since BA1). */
    public static final double PLANNING_HORIZON = 6;

    /** How many months of population history to measure the trend over. */
    public static final int TREND_WINDOW = 12;

    /** The furthest past an order's opening that a sector plans its demand growth: a trend read over TREND_WINDOW months is not projected further than that past the opening (BA1). */
    public static final double HORIZON_MOST = TREND_WINDOW;

    /**
     * The months of demand growth a sector plans past an order's opening, for a building that takes {@code lead} months
     * (BA1): a horizon that grows with how long its buildings take. PLANNING_HORIZON for a building that opens inside it,
     * the lead itself past that, and never more than HORIZON_MOST; HORIZON_MOST for a lead that is not a number or is
     * endless. A works that takes two years is therefore ordered for the demand a year after it opens, not six months.
     */
    public static double horizonFor(double lead) {
        if (Double.isNaN(lead) || Double.isInfinite(lead)) return HORIZON_MOST;
        return Math.min(HORIZON_MOST, Math.max(PLANNING_HORIZON, lead));
    }

    /**
     * The lead whose demand growth is planned over {@code months} (BA1): the inverse of {@code lead + horizonFor(lead)}, which
     * rises strictly with the lead, so a figure that only carries the sum (BuildAdvice.Ahead.months()) can say when its order
     * opens - BuildAdvice and AutoBuilder read it where they once took the months less HORIZON. Not under nothing.
     */
    public static double leadFor(double months) {
        if (months <= 2 * PLANNING_HORIZON) return Math.max(0, months - PLANNING_HORIZON);
        if (months <= 2 * HORIZON_MOST) return months / 2;
        return months - HORIZON_MOST;
    }

    /** Below this much spare capacity (as a fraction of demand), start building. */
    public static final double TARGET_HEADROOM = .05;

    /** A project must clear its interest by this much to be worth doing. */
    public static final double PROFIT_OVER_INTEREST = 1.25;

    /* =====================================================================
       SECTORS A FIXTURE HAS ASKED TO SIT OUT (2026-09-13)

       FOR HARNESSES, AND FOR ONE REASON: a fixture that measures one chain
       cannot have a second one growing inside it. MiningCheck's foundry
       fixture is the case that forced this. It measures what a mine is worth
       to a mill, and its own header already pins the exchange rate and the
       world's price level because "both pins, or neither means anything" -
       then the ninth sector arrived, started bidding for steel, and took the
       steel price from its $847 export floor to $1,240 in both the mining
       city and the control. The margin being measured moved four points and
       the gap between the two moved seven, and neither had anything to do
       with ore.

       This is the SECOND time a new sector has walked into somebody else's
       fixture, so it is a lever rather than a patch. A harness names the
       sectors its question is not about; nothing in the game calls it and a
       real city never holds anything.

       IT DOES NOT STOP A SECTOR EXISTING. A held sector still books, still
       trades, still pays its people - it simply never asks to build, which
       leaves it at whatever the fixture put up by hand. That is what a
       control is. (Since 0.7.105 held refiners also hold their run where
       the fixture left it - sectors.Refining, THE RUN: what they run is
       their decision too.)
       ===================================================================== */
    private final java.util.Set<String> held = new java.util.LinkedHashSet<>();

    /** Harnesses only: this sector will not ask to build for the rest of the run. */
    public void holdSector(String key) { if (key != null) held.add(key); }

    /** Harnesses only (0.7.91, WellCheck): this sector asks to build again. */
    public void releaseSector(String key) { if (key != null) held.remove(key); }

    /** Whether a sector has been held out by a fixture. */
    public boolean isHeld(String key) { return key != null && held.contains(key); }

    /*
     * THE BANK'S BRANCHES, HELD (ST3, 2026-11-09). A branch is retail's
     * building, but the bank opens it (planBank()) and closes it
     * (Game.closeBranches()) by rules of its own, so holding retail held
     * neither. ScaleCheck section 9 holds every sector in a city and in its
     * copy 1,000 times over, and the copy's bank still closed 975 of its 1,000
     * branches in its first month where the city's one, the first, never
     * closes (RE2's notes): a branch is one building at any K, as a planner's
     * order is. Harnesses only, like holdSector(); not saved.
     */
    private boolean branchesHeld;

    /** Harnesses only (ST3): the bank's branches neither open nor close for the rest of the run. */
    public void holdBranches() { branchesHeld = true; }

    /** Whether a fixture has held the bank's branches (holdBranches()). */
    public boolean areBranchesHeld() { return branchesHeld; }

    /** Months of construction backlog above which the builders build themselves more capacity. */
    public static final double BACKLOG_MONTHS_BEFORE_EXPANDING = 9;

    private final BuildingManager buildingManager;
    private final EconomyManager economyManager;

    private final List<Long> populationHistory = new ArrayList<>();

    /** Consecutive months each sector has lost money. Resets on a profitable one. */
    private final java.util.Map<String, Integer> lossMonths = new java.util.HashMap<>();

    /** Consecutive months each sector's plant has run at an operating loss, the old metal it sold left out (AQ1): the streak both distress rules read (QR1), apart from lossMonths, which interest alone can keep climbing. */
    private final java.util.Map<String, Integer> operatingLossMonths = new java.util.HashMap<>();

    /* What the city has left to sell, and what it is charging for it. */
    private double landAvailable;
    private double landPricePerSqFt;

    public void setLandAvailable(double sqFt, double pricePerSqFt) {
        this.landAvailable = sqFt;
        this.landPricePerSqFt = pricePerSqFt;
        this.landAvailableForWorks = Double.NaN;
        this.landAvailableForRuns = Double.NaN;
    }

    /**
     * ...and what a works that may stand anywhere has (ET2, Game.standsAnywhere(); LandManager.freeForAnyone(true)):
     * the steep ground no building may have too. NaN until handed in, which is the same figure as the buildings'
     * (setLandAvailable() clears it), as it is wherever the land is flat.
     */
    private double landAvailableForWorks = Double.NaN;

    /** The ground free for anyone for a works that may stand anywhere, square feet - handed in after setLandAvailable(). */
    public void setLandAvailableForWorks(double sqFt) {
        this.landAvailableForWorks = sqFt;
    }

    /**
     * ...and what a run has (ET4, Game.isRun(); LandManager.freeForAnyone(Use.RUN)): a railway line is laid across every
     * class of ground in the city's proportions, as much of it as the room the buildings leave it. NaN until handed in,
     * which is the buildings' figure (setLandAvailable() clears it), as it is wherever the land is flat.
     */
    private double landAvailableForRuns = Double.NaN;

    /** The ground free for anyone for a run, square feet - handed in after setLandAvailable(). */
    public void setLandAvailableForRuns(double sqFt) {
        this.landAvailableForRuns = sqFt;
    }

    /** The ground free for anyone that this building may take: a works's (ET2) or a run's (ET4) where one is handed in, the buildings' otherwise. */
    private double landAvailableFor(BuildingsTemplate template) {
        if (Game.standsAnywhere(template) && !Double.isNaN(landAvailableForWorks)) return landAvailableForWorks;
        if (Game.isRun(template) && !Double.isNaN(landAvailableForRuns)) return landAvailableForRuns;
        return landAvailable;
    }

    /*
     * THE INVESTORS' GROUND BY ZONE (0.7.107, batch Z1; Jerus's Z3 and Z4).
     * landAvailable is the ground free for anyone; a zoned sector sees that
     * and what its zone holds (plotsAvailableFor()), builds there first, and
     * where it does its ground costs the zone's price (getCostOf()) and is
     * assessed at it (standingCostOf(), through
     * EconomyManager.groundPriceFor()). Handed in with the land each time a
     * sector plans (Game.refreshLand(), LandManager.zoneLand()); empty, every
     * read is what it always was.
     */
    private java.util.Map<String, double[]> zoneLand = java.util.Map.of();

    /** Each zoned sector's {held square feet, price share} (LandManager.zoneLand()); empty or null for none. */
    public void setZoneLand(java.util.Map<String, double[]> zones) {
        this.zoneLand = zones == null ? java.util.Map.of() : zones;
    }

    /** What a sector's zone holds for it, square feet; 0 with none. */
    public double zoneHeldFor(String sector) {
        double[] z = sector == null ? null : zoneLand.get(sector);
        return z == null ? 0 : z[0];
    }

    /** ...and what the other sectors' zones hold: ground this one cannot have. */
    private double zonedForOthers(String sector) {
        double others = 0;
        for (java.util.Map.Entry<String, double[]> e : zoneLand.entrySet()) {
            if (!e.getKey().equals(sector)) others += e.getValue()[0];
        }
        return others;
    }

    /** What the engine decided, and why - surfaced on the sector screens. */
    public static class Decision {

        public final String sector;
        public final BuildingsTemplate template;
        public final long quantity;
        public final String reason;
        private final MoneyText reasonText;
        public final boolean build;

        /**
         * True when the ONLY thing stopping this was nowhere to put it - the
         * one refusal the player can personally clear, by annexing.
         */
        public final boolean landBlocked;

        /**
         * The staffing test that refused this, when it was a hold for want of
         * workers (Sector.Staffing), with the building and the sector it was
         * asked of; null for every other decision. Game.consider() hands it
         * to WantedPosts (LD1), which prices the posts it would have opened.
         */
        public final Sector.Staffing heldForStaff;

        public Decision(String sector, BuildingsTemplate template, long quantity,
                        String reason, boolean build) {
            this(sector, template, quantity, reason, build, false);
        }

        public Decision(String sector, BuildingsTemplate template, long quantity, MoneyText reason, boolean build) {
            this(sector, template, quantity, reason.render(), reason, build, false, null, null, 0, null, null, false, null);
        }

        public Decision(String sector, BuildingsTemplate template, long quantity,
                        String reason, boolean build, boolean landBlocked) {
            this(sector, template, quantity, reason, build, landBlocked, null);
        }

        /**
         * The piece of equipment this decision FITS to a standing building of `template` instead of building one (R1b; EquipmentFit.choose()); null for
         * every decision that builds or holds. Game.consider() sends a decision with a piece to Game.fit().
         */
        public final Equipment piece;
        final FleetPlan refitPlan;

        private Decision(String sector, BuildingsTemplate template, long quantity,
                         String reason, boolean build, boolean landBlocked, Sector.Staffing heldForStaff) {
            this(sector, template, quantity, reason, null, build, landBlocked, heldForStaff, null, 0, null, null, false, null);
        }

        private Decision(String sector, BuildingsTemplate template, long quantity, String reason, MoneyText reasonText, boolean build,
                         boolean landBlocked, Sector.Staffing heldForStaff, Equipment piece, long closes,
                         Sector staffingSector, StaffingWindow staffingWindow, boolean farmFloor, FleetPlan refitPlan) {
            this.sector = sector;
            this.template = template;
            this.quantity = quantity;
            this.reason = reason;
            this.reasonText = reasonText;
            this.build = build;
            this.landBlocked = landBlocked;
            this.heldForStaff = heldForStaff;
            this.piece = piece;
            this.refitPlan = refitPlan;
            this.closes = closes;
            this.staffingSector = staffingSector;
            this.staffingWindow = staffingWindow;
            this.farmFloor = farmFloor;
        }

        /*
         * EVERY COUNT BUILT PASSES THE GATES IT WAS ORDERED UNDER, ASKED OF THAT COUNT (REV-ASH3, its third look, 2026-11-28).
         * An order the money cuts (Game.consider(): the slice that carries its interest and a retry at the door; the landlords'
         * halving in considerOnMortgage()) is cut to a count that passes each gate itself, never one inferred from a
         * neighbour. The shops' closing count can pass on its own, and changes in the crew and migration draw can let
         * a larger order pass after a smaller one fails (Sector.staffableCount()). A bond's cheaper rate can likewise
         * open an interest window past the till's. An order carries its planner's staffing test of each count. The second look
         * cut a shop's order under its closing count to the most of the first stretch, and that count could fail the
         * interest test the order passed: a Retail order whose slices 5 to 10 pass on a bond, 1 to 4 failing, cut to 4.
         */

        /** The count that closes the town's gap of a shop's order at or past it (Retail.plan(); the advisor's words); 0 for every other order. */
        public final long closes;

        /** The planner's staffing test, asked of each count that might be built. */
        private final Sector staffingSector;
        private final StaffingWindow staffingWindow;
        final boolean farmFloor;

        /** The fields underwrite every count at the export floor, including a cash-funded trim. */
        public Decision atFarmFloor() {
            return new Decision(sector, template, quantity, reason, reasonText, build, landBlocked, heldForStaff, piece,
                    closes, staffingSector, staffingWindow, true, refitPlan);
        }

        /** This order, carrying its planner's staffing test and the count that closes the town's gap (zero for none). */
        Decision staffedBy(Sector employer, long closes) {
            return new Decision(sector, template, quantity, reason, reasonText, build, landBlocked, heldForStaff, piece,
                    closes, employer, staffingWindow, farmFloor, refitPlan);
        }

        /** AshbourneMendsCheck's two deliberate staffing windows. */
        Decision withStaffingWindow(long staffedThrough, long closes) {
            return new Decision(sector, template, quantity, reason, reasonText, build, landBlocked, heldForStaff, piece,
                    closes, staffingSector, new StaffingWindow(staffedThrough, closes), farmFloor, refitPlan);
        }

        private record StaffingWindow(long through, long from) {
            boolean includes(long lo, long hi) { return lo <= through || hi >= from; }
        }

        /** A planner's smaller limit on this order, with the gate it was ordered under. */
        public Decision withQuantity(long count) {
            return new Decision(sector, template, count, reason, reasonText, build, landBlocked, heldForStaff, piece,
                    closes <= count ? closes : 0, staffingSector, staffingWindow, farmFloor, refitPlan);
        }

        /** Whether `n` of this order pass the staffing test it was ordered under, asked of `n` itself where the planner gave its test. */
        public boolean staffs(long n) {
            return (staffingWindow == null || staffingWindow.includes(n, n))
                    && (staffingSector == null || staffingSector.staffing(template, n).passes());
        }

        Sector.StaffingSearch staffingSearch() {
            return staffingSector == null ? null : staffingSector.staffingSearch(template);
        }

        boolean hasStaffingGate() { return staffingSector != null || staffingWindow != null; }

        boolean staffs(long n, Sector.StaffingSearch search) {
            return (staffingWindow == null || staffingWindow.includes(n, n)) && (search == null || search.passes(n));
        }

        boolean staffs(OpeningOrder order, Sector.StaffingSearch search) {
            long n = order.count();
            return (staffingWindow == null || staffingWindow.includes(n, n))
                    && (search == null || search.passes(n, order.crew()));
        }

        boolean mayStaff(long lo, long hi, Sector.StaffingSearch search) {
            return (staffingWindow == null || staffingWindow.includes(lo, hi)) && (search == null || search.mayPass(lo, hi));
        }

        /** The month's decision is to fit one building of `t` with `piece` (R1b; quantity 1, and `build` is true: it spends); the reason in the planner's words. */
        public static Decision fit(String sector, BuildingsTemplate t, Equipment piece, String reason) {
            return new Decision(sector, t, 1, reason, null, true, false, null, piece, 0, null, null, false, null);
        }

        static Decision fit(String sector, FleetPlan plan, MoneyText reason) {
            return new Decision(sector, plan.template(), 1, reason.render(), reason, true, false, null, plan.refitPiece(),
                    0, null, null, false, plan);
        }

        public static Decision fit(String sector, BuildingsTemplate t, Equipment piece, MoneyText reason) {
            return new Decision(sector, t, 1, reason.render(), reason, true, false, null, piece, 0, null, null, false, null);
        }

        /** The advisor can file this reason and later read it in the city's current unit. */
        public MoneyText reasonText() { return reasonText == null ? MoneyText.text(String.valueOf(reason)) : reasonText; }

        public static Decision no(String sector, String reason) {
            return new Decision(sector, null, 0, reason, false);
        }

        public static Decision no(String sector, MoneyText reason) {
            return new Decision(sector, null, 0, reason, false);
        }

        /** Held back by the staffing test; the reason is the test's own words, and the test rides along (LD1). */
        public static Decision unstaffed(String sector, Sector.Staffing held, String reason) {
            return new Decision(sector, null, 0, reason, false, false, held);
        }

        /** Wanted to build, had nowhere to put it. */
        public static Decision noLand(String sector, String reason) {
            return new Decision(sector, null, 0, reason, false, true);
        }
    }

    public BusinessInvestment(BuildingManager buildingManager, EconomyManager economyManager) {
        this.buildingManager = buildingManager;
        this.economyManager = economyManager;
    }

    /** Call once a month, before the sectors are asked what they want to build. */
    public void recordMonth(long population) {
        populationHistory.add(population);
        while (populationHistory.size() > TREND_WINDOW) {
            populationHistory.remove(0);
        }
    }

    /**
     * Average monthly population change over the window. Reads zero while
     * housing is capped out, which is correct: the trend is what has
     * actually been happening.
     */
    public double getPopulationGrowth() {
        if (populationHistory.size() < 2) return 0;
        long first = populationHistory.get(0);
        long last = populationHistory.get(populationHistory.size() - 1);
        return (last - first) / (double) (populationHistory.size() - 1);
    }

    /**
     * The most people this city could physically hold once everything on
     * site is finished. A trend needs a ceiling: population has no inertia,
     * so a step in housing reads as a rate in a twelve-month window, and
     * retail once forecast its way to seventeen times the coverage anyone
     * could shop in. Housing only, deliberately - the job ceiling is one the
     * employing sectors move by building, and capping them with it makes
     * them throttle themselves.
     */
    public double reachablePopulation() {
        return buildingManager.getTotalHouseCapacity()
                + buildingManager.getHouseCapacityUnderConstruction();
    }

    /**
     * Months before an order of this building would actually open: the wait
     * it would have at this month's shares of the site output
     * (BuildingManager.waitFor() - everything on site plus the order, by
     * the crew each can use, under EVERY BUILDING GETS THE CREW IT CAN USE).
     *
     * THE REAL WAIT, NOT THE ORDER'S OWN POINTS (0.7.17). It was the order's
     * points over the builders' whole output, repairs and all, as though the
     * order had the builders to itself; with the output shared among
     * everything on site, a plant ordered into a long queue waited for years
     * while the planner read months. With nothing else on site the two are
     * the same figure.
     *
     * @param siteOutput the builders' output for the sites after the repairs,
     *                   with every post offered (Game.getBuildingOutputAtEveryPost())
     */
    public double leadTime(BuildingsTemplate template, long quantity, double siteOutput) {
        if (siteOutput <= 0) return Double.MAX_VALUE;
        // ...on the work its buildings would owe with the equipment they would come with (R1e), as the quote's wait reads it.
        return leadTime(template, quantity, siteOutput, template == null ? null : fitoutOf(template, Math.max(1, quantity)));
    }

    public double leadTime(BuildingsTemplate template, long quantity, double siteOutput, Fitout fit) {
        if (siteOutput <= 0) return Double.MAX_VALUE;
        if (fit == null || fit.isWhole()) return buildingManager.waitFor(template, quantity, siteOutput);
        return buildingManager.waitFor(template, quantity, -(quantity * fit.pointsLeftOff()), siteOutput);
    }

    /**
     * How many of a building to order: enough to close the gap, floored at one
     * and never more plots than the city has land to sell. Since BA1 that is
     * all: it was no more than would open inside MAX_ORDER_MONTHS at the wait
     * leadTime() reads (0.7.17; before it twelve months of the builders' whole
     * output), halved by the wait, and the landlords' months of work besides.
     * A sector that is short orders what it is short of, and what rations the
     * queue is its price (EVERY BUSINESS MAY BUILD AHEAD, below). Floored at
     * one because a sector that has decided it is short should place an order
     * even when the builders are backed up. Land is the exception and the only
     * thing that can return zero.
     *
     * At a few billion people what an order needs can pass an int: the cast
     * saturates at 2,147,483,647 rather than wrapping, and the order is then
     * what the plots allow (ScaleCheck's 5 billion copy sizes one from there).
     */
    public int orderSize(double shortfall, double capacityPerUnit, BuildingsTemplate template) {
        int needed = (capacityPerUnit > 0) ? (int) Math.ceil(shortfall / capacityPerUnit) : 1;
        return Math.min(Math.max(1, needed), plotsAvailableFor(template));
    }

    /*
     * THE ORDER IS THE GAP, NOT ONE (OG1, 2026-11-22). Jerus: "in big cities,
     * even if building on depot every month its not enough, same with every
     * other sector ... one a month is simply not enough in big cities". Since
     * BA1 every planner counts its own buildings on site, so a planner that
     * ordered one building a month met a gap of several plants one plant a
     * month: in main's playtest Manufacturing ordered one in 441 months (65
     * running), the builders one depot in 284 (42), Food Processing one plant
     * in 214 (21) while it imported up to eight plants' worth, Automotive one
     * in 121 (21). A planner whose test measures a gap of demand now orders
     * it - Food Processing as many plants as the city already eats, the n-th
     * passing with the n - 1 before it counted - cut to the plots and to what
     * the city could staff together (gapOrder()), and consider() rations it
     * as BA1 meant: each building priced on the queue the ones before it
     * leave, the interest on the whole order's wait, dear contracts; the
     * builders order to the work the city sends them (THE WORK THE CITY SENDS
     * THE BUILDERS, below; Construction.depotsForTheQueue()). The staffing
     * gate is not a gap: with the draw it grows with the posts (GW1), and in
     * that playtest it passed every plot there was, 1,180 depots or 61
     * Fabrication Works at once. So the planners whose buildings sell to the
     * world and meet no gap of their own still order one: sized to the
     * workers or the steel they could take, Manufacturing and Automotive
     * ordered 8,107 and 5,928 to main's 502 and 339 on the same playtest, and
     * Manufacturing stood at 7.1 million a month to main's 1.4 (OG1's notes).
     */

    /**
     * The largest n of up to {@code most} for which {@code passes} holds, a test that holds of an order of n only if it
     * holds of every smaller one (the n-th building passes with the n - 1 before it counted); at least one, which the
     * caller's plan has already passed. Found by halving (OG1).
     */
    public static long largestThatPasses(long most, java.util.function.LongPredicate passes) {
        long lo = 1, hi = Math.max(1, most);
        while (lo < hi) {
            long mid = lo + (hi - lo + 1) / 2;
            if (passes.test(mid)) lo = mid; else hi = mid - 1;
        }
        return lo;
    }

    /**
     * An order of {@code wanted} of {@code t} for {@code sector}, the gap its plan measured (OG1, THE ORDER IS THE GAP):
     * no more than the plots the city has for it nor than it could staff together (Sector.staffableCount()), and at
     * zero when none can be built.
     */
    public long gapOrder(Sector sector, BuildingsTemplate t, long wanted) {
        return sector.staffableCount(t, Math.min(wanted, plotsAvailableFor(t)));
    }

    /*
     * THE WORK THE CITY SENDS THE BUILDERS (OG1, 2026-11-22). The builders'
     * order is sized to the work a typical month orders of them, not to the
     * queue standing: depots outlive the queue that called for them, and a
     * subsidised builder never sells one, so a first cut that sized them to
     * the queue - the sites' month that would work it down to the knee in a
     * year - reached 7,771 depots by month 2,400 of the playtest to main's
     * 299, three times the depots a head, its sites doing 1.7 million points
     * a month with nothing queued: one playtest move put 18 million points on
     * site in a month and the builders grew to clear it in a year, then stood.
     * Each month's work is read as the points owed on everyone else's sites as
     * the month's advance begins less what they owed when the last advance
     * ended (SimulationEngine): the orders placed between the two - the
     * businesses', the city's and the player's - and the builders' own depots
     * left out, so an order of depots is never read as work that calls for
     * more. Kept TREND_WINDOW months and saved (DataSave, buildersWork), so a
     * loaded city sizes its next order as the unbroken one does; a city that
     * has not yet kept MIN_MONTHS_OF_SITE_WORK of them orders one depot, as
     * before OG1.
     */

    /** The months of site work kept before the builders size an order to their median (OG1): half the window. */
    public static final int MIN_MONTHS_OF_SITE_WORK = TREND_WINDOW / 2;

    /** The points each recent month ordered of the builders, their own depots left out, oldest first (OG1). */
    private final List<Double> siteWorkOrdered = new ArrayList<>();
    /** What everyone else's sites owed when the last advance ended; NaN before the first (OG1). */
    private double othersOwedAfterAdvance = Double.NaN;

    /** The points owed on every site but the builders' own depots and yards (OG1): the queue less pointsOwedBySector(CONSTRUCTION). */
    public double othersOwedOnSite() {
        return Math.max(0, buildingManager.getRemainingConstructionPoints()
                - buildingManager.pointsOwedBySector(Sectors.CONSTRUCTION));
    }

    /** Call once a month as the sites' advance begins (SimulationEngine): the month's orders join the record. */
    public void beforeSitesAdvance() {
        if (Double.isNaN(othersOwedAfterAdvance)) return;
        siteWorkOrdered.add(Math.max(0, othersOwedOnSite() - othersOwedAfterAdvance));
        while (siteWorkOrdered.size() > TREND_WINDOW) siteWorkOrdered.remove(0);
    }

    /** ...and once as it ends: what the sites still owe is where the next month's orders are counted from. */
    public void afterSitesAdvance() {
        othersOwedAfterAdvance = othersOwedOnSite();
    }

    /**
     * The work a typical month orders of the builders (OG1): the median of the months kept, so one month's spike - a
     * playtest move of 18 million points - is worked off rather than built for; NaN under MIN_MONTHS_OF_SITE_WORK.
     */
    public double typicalMonthOfSiteWork() {
        if (siteWorkOrdered.size() < MIN_MONTHS_OF_SITE_WORK) return Double.NaN;
        double[] months = siteWorkOrdered.stream().mapToDouble(Double::doubleValue).sorted().toArray();
        int mid = months.length / 2;
        return months.length % 2 == 1 ? months[mid] : (months[mid - 1] + months[mid]) / 2;
    }

    public List<Double> getSiteWorkOrdered() { return new ArrayList<>(siteWorkOrdered); }

    /** The point the next month's orders count from, null before the first advance (a save's form: a JSON number is never NaN). */
    public Double getOthersOwedAfterAdvance() { return Double.isNaN(othersOwedAfterAdvance) ? null : othersOwedAfterAdvance; }

    /** A save's record (DataSave.buildersWork); a save from before OG1 has none and starts it again. */
    public void restoreSiteWork(List<Double> ordered, Double owedAfterAdvance) {
        siteWorkOrdered.clear();
        if (ordered != null) for (Double d : ordered) if (d != null && d >= 0) siteWorkOrdered.add(d);
        while (siteWorkOrdered.size() > TREND_WINDOW) siteWorkOrdered.remove(0);
        othersOwedAfterAdvance = owedAfterAdvance == null ? Double.NaN : owedAfterAdvance;
    }

    /*
     * THE WAIT GROWS WITH THE ORDER (0.7.54; read by carryOf() since BA1).
     * orderSize() once counted up from one building, reading the wait for
     * each, until it passed the months an order could take; the order grows
     * with the city, and at 1.1 billion people that loop took 94% of a month
     * (the project's spec-scale.md, section 4), so it halved, which found the
     * same order because the wait strictly grows with it. It reads no wait
     * since BA1, but the proof is still why the carry of THE INTEREST ON THE
     * WAIT rises with the order, and so why Game.consider() and
     * Mortgage.decide() may search an order's size by halving.
     *
     * The proof, from BuildingManager.waitWith(). With u of the building on
     * site owing a = max(0, u p - progress) of its points p, the others'
     * crews O >= 0 and c = p^CREW_SCALE_EXPONENT, an order of q waits
     *
     *     W(q) = (a + q p) (O + (u + q) c) / (S (u + q) c).
     *
     * Put m = u + q and g = u p - a, which is at least 0 (progress is never
     * negative, and a is 0 when it is past u p). Then a + q p = m p - g and
     *
     *     S W = m p - g + O p / c - g O / (m c),
     *     S dW/dm = p + g O / (m^2 c) > 0.
     *
     * So the wait rises with every building added, by at least p / S, which
     * is at least one part in (m + O / c) of itself - one in ten billion for
     * a stack of 10^9 behind the crews of 10^10 more, and more than a hundred
     * thousand times the rounding of the seven operations in it that read q.
     * The first order past any month is therefore the one the count stopped
     * at.
     * OrderSearchCheck holds the two to the same order over a long run.
     */

    /**
     * HARNESSES ONLY (0.7.54): told every order the searches decide -
     * Game.consider() and Mortgage.decide() through Game.watchOrders() (and
     * orderSize() here, until BA1 took the wait out of it) - with what each
     * was asked, so a harness can ask the countdown they replaced the same
     * question at the same moment (OrderSearchCheck, ScaleCheck). Also told
     * which proposals the planner reads (AP9). Nothing in the game sets one.
     */
    public interface OrderWatch {
        /** BusinessInvestment.newUnit(): the proposal the planner actually received. */
        default void proposalRead(NewUnit unit) { }
        /** Game.consider(): the order, the till it was judged on, one building's profit, and what was found. */
        default void invested(Decision decision, double cash, double perUnitProfit, Game.Afford found) { }
        /** ...with the earnings the buyer reads for each candidate count. */
        default void invested(Decision decision, double cash, java.util.function.LongToDoubleFunction earns, Game.Afford found) {
            invested(decision, cash, earns.applyAsDouble(1), found);
        }
        /** Work done by each independent financing search, with the actual order's kind. */
        default void sliceSearched(Decision decision, Game.SlicePhase phase, Game.SliceWork work) { }
        /** Actual build attempts, and the cheaper paid-invoice tests between them. */
        default void fundingRetried(Decision decision, Game.FundingRetry work) { }
        /** The planner's own staffing search, before offering the order to the lender. */
        default void staffingSearched(Sector sector, BuildingsTemplate template, Sector.StaffingWork work) { }
        /** Game.considerOnMortgage(): what Mortgage.decide() was asked, and its answer. */
        default void mortgaged(long asked, java.util.function.LongToDoubleFunction costOf, double cash,
                               double noiPerUnit, double annualRate, Mortgage.Decision found) { }
        /** ...with the lender's own reading of each size it was shown, noiOf(n) a building's rent less its carry in an order of n
         *  (Mortgage.decide() reads each slice at its own rent roll, RES3c); noiPerUnit is the whole order's. By default the above. */
        default void mortgaged(long asked, java.util.function.LongToDoubleFunction costOf, java.util.function.LongToDoubleFunction noiOf,
                               double cash, double noiPerUnit, double annualRate, Mortgage.Decision found) {
            mortgaged(asked, costOf, cash, noiPerUnit, annualRate, found);
        }
    }

    private OrderWatch orderWatch;

    /** Harnesses only: see OrderWatch; Game.watchOrders() sets it. */
    public void watchOrders(OrderWatch watch) { this.orderWatch = watch; }

    OrderWatch orderWatch() { return orderWatch; }

    /* =====================================================================
       EVERY BUSINESS MAY BUILD AHEAD (BA1, 2026-11-02)

       Jerus, 2026-11-01: "why bounded? why not let contracts flow? market
       after is efficient, too much and contracts get expensive thus business
       stop trying to place orders until contracts arent so expensive".

       THE CAPS THAT WENT. Every sector but the landlords could hold one
       order on site (MAX_CONCURRENT_ORDERS, "already building", since the
       sector template), sized to open inside MAX_ORDER_MONTHS (12) of the
       builders' work (orderSize()), and a maker refused a plant whose lead
       time passed them. The landlords held work by the month since 0.7.17
       (Jerus: "Landlords may hold orders worth a number of months of
       building work, instead of one order at a time"): at most 12 months of
       the builders' site output on their sites (withinMonthsOfWork()). All of
       it is gone.

       WHAT RATIONS THE QUEUE INSTEAD. First the price of a point (FC1,
       BuildersShort): a premium on the builders' price that rises with the
       months of work queued over the sites' month, which every planner pays
       through getCostOf(). Each building of an order is priced on the queue
       the ones before it leave (BuildersShort.meanPremium(), AN ORDER'S OWN
       BUILDINGS), and each order of a month on the queue the orders before
       it put there, so a month's orders cannot all take the cheap price
       before it moves. Then the interest on the wait (THE INTEREST ON THE
       WAIT, below): an order pays up front for a building delivered when the
       queue reaches it, and has to earn the interest on that wait. A flood of
       orders makes the next one dearer and later until the orders stop, which
       is the market Jerus asked for.

       WHY. One order at a time held the landlords "already building" for
       fifty months in his year-149 city, and held a growing sector to one
       plant on site while demand outran it. The months of work were the
       first answer for the landlords; a price that reads the whole queue is
       the answer for every sector, and the landlords' months were a second
       rationing on top of it.

       The refiners' crude units keep their own count (sectors.Refining, a
       unit count, not a cap on orders), and the builders one depot on site at
       a time (sectors.Construction, ONE DEPOT AT A TIME: their depots go first
       off the top of the month, and seven sharing it opened none for years). The city's automatic orders have no
       profit test to ration them and keep their cut (AutoBuilder.ORDER_MONTHS).
       ===================================================================== */

    /**
     * Months of the builders' site output a sector's sites owe (0.7.17): the
     * points owed over the output. NaN with nothing on site or no output.
     */
    public double monthsOfWorkOnSite(String sector, double siteOutput) {
        double owed = buildingManager.pointsOwedBySector(sector);
        return owed > 0 && siteOutput > 0 ? owed / siteOutput : Double.NaN;
    }

    /**
     * How many orders a sector holds on site (BA1): its stacks with buildings under construction. For the planner's line
     * on the screens, which says how many orders the sector has and how far ahead it is building (monthsAheadOf()).
     */
    public int ordersOnSite(String sector) {
        int orders = 0;
        for (BuildingsStacks stack : buildingManager.getStacksUnderConstruction()) {
            if (stack.getBuilding().getSector().equals(sector)) orders++;
        }
        return orders;
    }

    /**
     * How far ahead a sector is building (BA1): the longest wait any of its stacks on site has at this month's shares of
     * the site output (BuildingManager.waitOnSite(), the build card's "N on site"), in months. NaN with nothing on site;
     * Double.MAX_VALUE when the sites get no output at all.
     *
     * @param siteOutput the builders' output for the sites after the repairs, every post offered (Game.getBuildingOutputAtEveryPost())
     */
    public double monthsAheadOf(String sector, double siteOutput) {
        double longest = Double.NaN;
        for (BuildingsStacks stack : buildingManager.getStacksUnderConstruction()) {
            BuildingsTemplate t = stack.getBuilding();
            if (!t.getSector().equals(sector)) continue;
            double wait = buildingManager.waitOnSite(t, siteOutput);
            if (Double.isNaN(longest) || wait > longest) longest = wait;
        }
        return longest;
    }

    /** How many of these the city currently has room for. */
    public int plotsAvailableFor(BuildingsTemplate template) {
        double land = template.getLandSqFt();
        if (land <= 0) return Integer.MAX_VALUE;
        // ...on the ground free for anyone and, since 0.7.107, what its zone holds for it.
        if (zoneLand.isEmpty()) return (int) Math.floor(landAvailableFor(template) / land);
        return (int) Math.floor((landAvailableFor(template) + zoneHeldFor(template.getSector())) / land);
    }

    /** Why a sector could not build, when land is what stopped it - with the numbers, because the player can fix this one: "no land - needs 743 m\u00b2, 301 m\u00b2 free" (in square feet until 0.7.68; LandManager.areaWords()); since 0.7.107 with what the other sectors' zones hold ("...; 55.9 km\u00b2 is zoned for others"). */
    public String landReason(BuildingsTemplate template) {
        String why = "no land - needs " + LandManager.areaWords(template.getLandSqFt()) + ", "
                + LandManager.areaWords(landAvailableFor(template) + zoneHeldFor(template.getSector())) + " free";
        double others = zoneLand.isEmpty() ? 0 : zonedForOthers(template.getSector());
        String reason = others > 0 ? why + "; " + zonedForOthersWords(others) : why;
        // ...and, since ET5, the ground the city owns across the water that no port links: owned, but not room.
        return unlinkedFree > 0 ? reason + "; " + LandmassView.unlinkedWords(unlinkedFree, unlinkedNames) : reason;
    }

    /*
     * THE GROUND ACROSS THE WATER (ET5, 2026-10-25). The dry ground the city owns on landmasses it has not linked is
     * owned and counted, but no room for a building (LandManager's linked view), so it is not in landAvailable. A refusal
     * says so - "...; 12.0 km² is free on Island 2, which no port links" - instead of reading as a city with no ground at
     * all. Handed in with the land each time a sector plans (Game.refreshLand()); 0 and empty, every read is what it was.
     */
    private double unlinkedFree;
    private String unlinkedNames = "";

    /** The unbuilt dry ground the city owns on landmasses it has not linked, square feet, and their names for a sentence (LandManager.getUnlinkedFreeSqFt(), getUnlinkedNames()); 0 and empty for none. */
    public void setUnlinkedLand(double sqFt, String names) {
        this.unlinkedFree = sqFt > 0 ? sqFt : 0;
        this.unlinkedNames = names == null ? "" : names;
    }

    /** What the other sectors' zones hold, as a land refusal names it (0.7.107's words, shared since 0.7.109 with the build card's own land gate and the "Could not build" word): "55.9 km² is zoned for others". */
    public static String zonedForOthersWords(double sqFt) {
        return LandManager.areaWords(sqFt) + " is zoned for others";
    }

    /* =====================================================================
       RETIREMENT

       Everything here could grow and nothing could shrink, so a sector that
       had built capacity it no longer needed carried it - and its payroll,
       and its property tax - forever, borrowing to pay for it. A firm in that
       position sells what it is not using: it must be LOSING MONEY and have
       been for a while, it must have capacity it is genuinely not using by a
       wide margin, and it must not be building something. It can never
       scrap capacity that is IN USE - empty housing can go; housing with
       people in it cannot, whatever the books say.
       ===================================================================== */

    /** Consecutive loss-making months before a sector starts selling capacity. */
    public static final int RETIREMENT_LOSS_MONTHS = 6;

    /** Capacity has to exceed demand by this much before any of it is spare. */
    public static final double RETIREMENT_SLACK = .25;

    /** Most of its excess a sector will scrap in one month. Shrinking is gradual. */
    public static final double MAX_RETIREMENT_FRACTION = .25;

    /**
     * Months of operating and net losses before a sector that is overdrawn and refused credit
     * starts liquidating plant it is actually using. Two years: the runway a
     * firm burns before it is wound up, and the time a founding plant needs
     * for the city to grow into it. From 0.7.11 to 0.7.18 it was also the
     * bank's fuse for closing a branch whose book did not keep its staff;
     * since 0.7.19 a branch answers to its customers' fees, at once
     * (Bank.branchesToClose()).
     */
    public static final int DISTRESS_LOSS_MONTHS = 24;

    /**
     * The months a price taker takes to sell its biggest holding once its plant has run at an operating loss DISTRESS_LOSS_MONTHS running (its own saved streak, getOperatingLossMonths(), the old metal it sold left out, not the net-loss streak that interest alone can keep climbing) while a lender covers it, the shortfall desk's principal for the sector above zero (AQ1, ★): a twenty-fourth of it a month, the losses' runway again.
     * Below twenty-four buildings that is one building on each count of those operating-loss months that is a multiple of ceil(BLEED_MONTHS / held)
     * past DISTRESS_LOSS_MONTHS, the step read off the holding that month (no saved state: a reload keeps it), so eight held go at
     * counts 24, 28, 32, 34, 36, 40, 48 and 72. Sector.bleedsWhileLent() says which sectors; a sector living on its own cash is not lent and does not bleed;
     * overdrawn with no lender, any sector past the same operating-loss runway sells MAX_RETIREMENT_FRACTION a month (QR1).
     */
    public static final int BLEED_MONTHS = DISTRESS_LOSS_MONTHS;

    /** Call once a month with each sector's net income. */
    public void recordSectorResult(String sector, double netIncome) {
        if (netIncome < 0) {
            lossMonths.put(sector, lossMonths.getOrDefault(sector, 0) + 1);
        } else {
            lossMonths.put(sector, 0);
        }
    }

    /**
     * Call once a month with each sector, after its statement is closed: adds a month to its operating-loss streak when its running result (operating income less the old metal it sold to the Scrap Yards, the sale of a scrapped plant not being the running of one) is below zero, else resets it (AQ1).
     */
    public void recordOperatingResult(Sector sector) {
        Sector.Statement s = sector.statement();
        double running = s.operatingIncome - s.otherParts.getOrDefault(OldMetal.SOLD, 0.0);
        String key = sector.key();
        if (running < 0) {
            operatingLossMonths.put(key, operatingLossMonths.getOrDefault(key, 0) + 1);
        } else {
            operatingLossMonths.put(key, 0);
        }
    }

    /**
     * A sector that has just opened something starts its count again.
     *
     * The months a plant is on site are months of interest with no revenue,
     * and they counted: the seventh sector's first plant took six months to
     * build, arrived with six months of losses already on the clock, was
     * sold back the month it opened for being "capacity nobody uses" - it
     * had made one month of material - and the sector, with a loan and no
     * plant, was written down the month after. Measured, in the first city
     * that ever built one. A firm that has just expanded is given the six
     * months it asked for; what it does with them is its own affair.
     */
    public void noteOpened(String sector) {
        if (sector != null) {
            lossMonths.put(sector, 0);
            operatingLossMonths.put(sector, 0);
        }
    }

    /*
     * THE TWO HISTORIES, CARRIED. Both are things that HAPPENED and cannot be
     * read off the balances a month ended in. lossMonths is the sharper: a
     * save that forgot the streak reset the clock, a save-scumming exploit
     * hiding inside a forgotten field. Saved as a map keyed by sector NAME.
     */

    public java.util.Map<String, Integer> getLossMonthsState() {
        return new java.util.HashMap<>(lossMonths);
    }

    public void restoreLossMonths(java.util.Map<String, Integer> saved) {
        lossMonths.clear();
        if (saved != null) lossMonths.putAll(saved);
    }

    /** The operating-loss streaks as saved, keyed by sector name (AQ1). */
    public java.util.Map<String, Integer> getOperatingLossMonthsState() {
        return new java.util.HashMap<>(operatingLossMonths);
    }

    /** Puts the saved operating-loss streaks back; a save written before AQ1 has none and the streak starts again at 0 (AQ1). */
    public void restoreOperatingLossMonths(java.util.Map<String, Integer> saved) {
        operatingLossMonths.clear();
        if (saved != null) operatingLossMonths.putAll(saved);
    }

    public java.util.List<Long> getPopulationHistory() {
        return new ArrayList<>(populationHistory);
    }

    public void restorePopulationHistory(java.util.List<Long> saved) {
        populationHistory.clear();
        if (saved == null) return;
        for (Long p : saved) if (p != null) populationHistory.add(p);
        while (populationHistory.size() > TREND_WINDOW) populationHistory.remove(0);
    }

    public int getLossMonths(String sector) {
        return lossMonths.getOrDefault(sector, 0);
    }

    /** The months in a row a sector's plant has run at an operating loss, the old metal it sold left out (AQ1). */
    public int getOperatingLossMonths(String sector) {
        return operatingLossMonths.getOrDefault(sector, 0);
    }

    /**
     * Whether a sector should sell capacity, and how much.
     *
     * @param demand   what is actually being used - customers served, people
     *                 housed, units wanted, construction points queued
     * @param capacity what the sector could serve if everything ran
     * @return a Decision whose quantity is buildings to scrap; build is
     *         false and reason says why not when nothing should go
     */
    public Decision planRetirement(Sector sector, double demand, double capacity, long ordersInFlight) {

        String key = sector.key();
        if (ordersInFlight > 0) return Decision.no(key, "building, not shrinking");

        int losses = getLossMonths(key);
        // ...save a works' kind idle over its year (CY1; ProcessingSector.idleBuildings()): its IDLE_MONTHS are its own losing months. The
        // sector's streak starts again on any paying month, so a sector on a three-month cycle never sold its idle works (MaterialsCheck 22).
        boolean idleKind = sector instanceof ham.citybuildersim.sectors.ProcessingSector p && p.idleBuildings() > 0;
        if (losses < RETIREMENT_LOSS_MONTHS && !idleKind) {
            return Decision.no(key, losses == 0 ? "profitable" : losses + " months of losses");
        }

        if (capacity <= demand * (1 + RETIREMENT_SLACK)) {
            return Decision.no(key, "losing money, but nothing spare to sell");
        }

        /*
         * The biggest holding - the thing there is most of is the thing to
         * thin out, and it keeps the choice predictable. Housing is the
         * exception and had to become one: "most of" counts BUILDINGS, and a
         * House is one door while a studio block is eighty, so a landlord
         * once demolished family doors every month it lost money while
         * building studios every month it did not. A holding is only
         * sheddable if the sector says so - see Sector.mayRetire().
         */
        BuildingsTemplate worst = null;
        long mostHeld = 0;
        boolean refused = false;
        for (BuildingsTemplate template : buildingManager.getTemplatesBySector(key)) {
            // ...a home sold standing (RES5) counts what its owner holds outside its sale; it is never retired for its parts.
            boolean standing = sector.sellsStanding(template);
            if (!standing && !sector.mayRetire(template)) { refused = true; continue; }
            long held = standing ? sector.standingHeld(template) : buildingManager.getQuantity(template.getId());
            if (held > mostHeld) {
                mostHeld = held;
                worst = template;
            }
        }

        if (worst == null) return Decision.no(key, sector.noRetirementReason(false));

        double unitsEach = sector.unitsOf(worst);
        if (unitsEach <= 0) return Decision.no(key, "nothing measurable to sell");

        // Never cut into what is being used.
        double keepAtLeast = Math.max(demand * (1 + TARGET_HEADROOM), demand);
        double sheddable = capacity - keepAtLeast;

        long wanted = (long) Math.floor(sheddable / unitsEach);
        long gradual = (long) Math.ceil(mostHeld * MAX_RETIREMENT_FRACTION);
        long quantity = Math.max(0, Math.min(wanted, Math.min(gradual, mostHeld)));
        quantity = Math.max(0, Math.min(quantity, sector.limitSpareRetirement(worst, quantity, keepAtLeast)));

        if (quantity <= 0) {
            return Decision.no(key, refused && mostHeld == 0
                    ? sector.noRetirementReason(false)
                    : "losing money, but nothing spare to sell");
        }

        // ...an idle kind sold on its own months says so (CY1), not the sector's streak it did not wait on.
        String why = idleKind && losses < RETIREMENT_LOSS_MONTHS
                ? String.format("%s idle %d months over its year", worst.getName(),
                        ((ham.citybuildersim.sectors.ProcessingSector) sector).idleMonths(worst))
                : String.format("%d months of losses", losses);
        return new Decision(key, worst, quantity,
                String.format("%s, %,.0f capacity against %,.0f used", why, capacity, demand),
                true);
    }

    /*
     * WHAT A SECTOR IN DISTRESS MAY SELL IS ANYTHING IT MAKES WITH (0.7.12
     * round 7). The rule sold only plant that counts toward the sector's own
     * measure (Sector.unitsOf()), which for a factory is the nameplate of its
     * PLANNING good - the first thing it makes. That is the right measure for
     * the spare-capacity rule, which weighs that good's demand against that
     * good's capacity. It is the wrong one here: a sector that makes two or
     * three things holds plant that makes only the second or third, and the
     * distress rule could never sell it. Round 6 found it on seed 4:
     * Business Services held one Shared Services Centre (back-office work;
     * its planning good is support work), lost money for 1,123 months in a
     * row at a payroll twice its revenue, lived on interim loans and was
     * backstopped nine times, and the rule that should have wound it up
     * after twenty-four read the centre as "nothing left to sell". Six
     * sectors make more than one good (Agriculture, Automotive, Business
     * Services, Industry, Food Processing, Manufacturing). A building that
     * makes anything its sector sells is its plant, and a sector in distress
     * sells it.
     */
    private static boolean makesWhatItSells(Sector sector, BuildingsTemplate template) {
        for (Good g : sector.goodsMade()) if (template.makes(g) > 0) return true;
        return false;
    }

    /**
     * Whether a sector that cannot pay its way and cannot borrow should shed
     * capacity anyway. THE RULE FOR A FIRM IN DISTRESS: the spare-capacity
     * rule has nothing to say to a sector using all of its plant and losing
     * money on every unit, and until 2026-09-10 neither did anything else -
     * three sectors ended a 4,000-month run at billions of negative cash,
     * owed to nobody, with mining wages still paid 1,400 months after the
     * ore ran out. A firm with no money and no lender lays people off, and
     * here the jobs come with the plant. Since AQ1 a price taker whose plant
     * has run at an operating loss DISTRESS_LOSS_MONTHS running (its own saved
     * streak, the old metal it sold left out) sells too while the shortfall
     * desk still lends it, principal above zero, a BLEED_MONTHS-th of its
     * holding a month; its own cash is not a lender. Since QR1 the overdrawn
     * rule also requires that operating-loss streak: interest alone does not
     * liquidate paying plant; the existing bank restructuring handles debt
     * the business cannot service (docs/queue/QR1-notes.md, WHY).
     *
     * @param cash the sector's balance after this month's credit settled
     */
    public Decision planDistressRetirement(Sector sector, double cash, long ordersInFlight) {

        String key = sector.key();
        if (ordersInFlight > 0) return Decision.no(key, "building, not shrinking");

        int losses = getLossMonths(key);
        if (losses < DISTRESS_LOSS_MONTHS) {
            return Decision.no(key, losses == 0 ? "profitable" : losses + " months of losses");
        }
        int opLosses = getOperatingLossMonths(key);
        if (opLosses < DISTRESS_LOSS_MONTHS) {
            return Decision.no(key, opLosses + " months of operating losses");
        }

        /*
         * A PRICE TAKER BLEEDS WHILE IT IS LENT (AQ1, 2026-11-17). Waiting for
         * the refusal let a sector with no demand reading hold every building
         * through years of losses the shortfall desk lent it (Business
         * Services on main's AUTO2 seed 2: 101 months, $409M) and then sell a
         * quarter of its biggest holding a month: 6,000 posts in twelve
         * months, the town from 8% to 38% out of work. Its plant having run at
         * an operating loss DISTRESS_LOSS_MONTHS running (its own saved streak,
         * the old metal it sold left out, not the net-loss streak that interest
         * alone keeps climbing) while the shortfall desk lent it (its principal
         * above zero; a sector's own cash is not a lender), it sells its
         * biggest holding over BLEED_MONTHS instead; overdrawn with no lender,
         * the quarter below after the same operating-loss runway (QR1).
         */
        boolean bleed = cash >= 0;
        boolean lent = economyManager.getBusinessDebtManager().getPrincipal(key) > 0;
        if (bleed && !(sector.bleedsWhileLent() && lent)) {
            return Decision.no(key, "losing money, but still solvent");
        }

        BuildingsTemplate worst = null;
        long mostHeld = 0;
        for (BuildingsTemplate template : buildingManager.getTemplatesBySector(key)) {
            boolean standing = sector.sellsStanding(template);   // RES5, as above
            if (!standing && !sector.mayRetire(template)) continue;
            // Only plant that contributes to the sector's own measure -
            // ...or makes anything it sells (0.7.12 round 7): see below.
            if (sector.unitsOf(template) <= 0 && !makesWhatItSells(sector, template)) continue;
            long held = standing ? sector.standingHeld(template) : buildingManager.getQuantity(template.getId());
            if (held > mostHeld) {
                mostHeld = held;
                worst = template;
            }
        }

        if (worst == null) return Decision.no(key, sector.noRetirementReason(true));

        if (bleed) {
            // A BLEED_MONTHS-th of the holding a month, in whole buildings; below one a month, one building on the
            // counts that are a multiple of the step past the dial, read off the saved operating-loss streak so a reload keeps it.
            long every = (BLEED_MONTHS + mostHeld - 1) / mostHeld;
            if (every > 1 && (opLosses - DISTRESS_LOSS_MONTHS) % every != 0) {
                return Decision.no(key, String.format("%d months of operating losses its lender covered: one %s every %d months of them",
                        opLosses, worst.getName(), every));
            }
            long quantity=sector.limitSpareRetirement(worst,Math.max(1,mostHeld/BLEED_MONTHS),0);
            if(quantity<=0)return Decision.no(key,sector.noRetirementReason(true));
            return new Decision(key, worst, quantity,
                    String.format("%d months of operating losses its lender covered", opLosses),
                    true);
        }

        long quantity = Math.min(mostHeld,
                Math.max(1, (long) Math.ceil(mostHeld * MAX_RETIREMENT_FRACTION)));
        quantity=sector.limitSpareRetirement(worst,quantity,0);
        if(quantity<=0)return Decision.no(key,sector.noRetirementReason(true));

        MoneyText.Writer w = new MoneyText.Writer();
        return new Decision(key, worst, quantity, w.keep(String.format(
                "%d months of losses, %s overdrawn and no lender", losses, w.wholeThousands(-cash))), true);
    }

    /* =====================================================================
       THE MAKER'S RULE - the default Sector.plan()

       IndustrialHandler's planner, generalised: demand for the good against
       capacity and pipeline, the price against cost, the best template by
       income over cost, the order sized to the gap.
       ===================================================================== */

    public Decision planMaker(Sector sector, Game game) {

        String key = sector.key();
        Good good = sector.planningGood();
        if (good == null || !good.traded()) return Decision.no(key, "nothing to plan for");

        GoodsMarket market = economyManager.getMarkets().get(good);
        double price = market.getLocalPrice();
        double costPerUnit = knownCost(sector.getCostPerUnit(good));
        // The sites' output after the repairs, at every post (0.7.17): what an
        // order's wait is read against (leadTime()), and an order is work the
        // builders hire back for; see Game.getBuildingOutputAtEveryPost().
        double output = game.getBuildingOutputAtEveryPost();

        /*
         * WHAT IS ALREADY COMING COUNTS AS SUPPLY. Without the pipeline the
         * sector orders for the same shortage every month until the first
         * plant opens, and the price makes that fatal: supply at twice
         * demand halves the price, the sector goes under water, the plants
         * retire, the shortage returns, and it starts again.
         */
        double currentOutput = sector.getCapacity(good) + sector.getPipeline(good);

        // No point adding capacity to sell below cost.
        if (costPerUnit > 0 && price <= costPerUnit) return Decision.no(key, "price below cost");

        /*
         * DEMAND is what the market wanted last month, and what the city
         * actually consumed - local units taken plus what was imported to
         * make up the difference - is a floor on it. A projection can be
         * wrong; last month's consumption happened.
         *
         * THE WORLD IS NOT DEMAND. The first draft of this rule let a maker
         * whose good the world buys count the export price as a reason to
         * build - "a good exportable above cost is never ahead of demand" -
         * and the first probe city built FIFTY-ONE food plants in three
         * years, every one of them shipping its whole nameplate abroad at
         * the floor and every one of them losing money on the property tax
         * and the repairs the per-unit cost does not carry. Exporting spare
         * nameplate is what a plant does with a slack month (see
         * Sector.getExportBoundOutput); it is not what a plant is built for.
         * A sector that IS a price-taking exporter - the mines, the mills -
         * overrides plan() and says so.
         */
        /*
         * ...AND SMOOTHED OVER A YEAR, since the first probe. Material is
         * drawn on order, so the founding month's two hundred houses read as
         * three thousand units a month of demand, the seventh sector ordered
         * a $60M plant against it, and the plant sat on site for five years
         * behind those very houses while the sector borrowed its interest.
         * See GoodsMarket.getDemandTrend(): a year's average of the larger
         * of what was wanted and what was taken.
         *
         * AND NEVER MORE THAN THIS MONTH. A year's average carries a burst
         * for a year: the same city's first plant, once built, read a
         * trend of two hundred a month off one month of twelve hundred, and
         * ordered a second plant while the current month wanted twenty-nine.
         * A maker expands when demand is high AND has been high; either
         * alone is a burst or a memory of one.
         */
        Forecast terms = forecastTerms(sector, market);
        double demand = terms.value();

        BuildingsTemplate best = null;
        double bestScore = 0;
        double demandAtOpening = 0;
        int bestQuantity = 0;
        Sector.Staffing staffingHold = null;

        /*
         * THE FORECAST IS CAPPED BY WHERE THE PEOPLE COULD LIVE, exactly as
         * retail's is (see Retail.plan and reachablePopulation()): a young
         * city's trend is a step read as a rate, and a lead time with no
         * builders behind it is infinite. The first probe city, at month
         * three, with its works yard not yet staffed, forecast "Infinity
         * units a month against 0 made" and ordered two hundred and
         * ninety-eight food plants - every plot it owned. The demand a
         * maker plans against can grow by at most the ratio of the people
         * the city could house to the people it has. Since 0.7.51 that line
         * is growthFactor(), which the city's build advice reads too.
         */
        for (BuildingsTemplate t : buildingManager.getTemplatesBySector(key)) {
            // One new building as it would open (QN1, NewUnit): the output it is sized by is its own recipe's, not the fleet's mix.
            NewUnit unit = newUnit(t, 1);
            if (unit.makes(good) <= 0) continue;

            /*
             * A FIRST PLANT HAS TO HAVE SOMETHING TO DO. A sector with nothing
             * running would build against any demand at all - one unit a
             * month clears "ahead of zero" - and a materials plant is 160
             * units, 250 staff and $60M. It was built for a city drawing
             * thirty a month and lost money every month it stood. Each
             * sector says what share of a plant's nameplate the city has to
             * be taking before its first one is worth sinking; the default is
             * none, which is what the food industry has always done.
             */
            if (currentOutput <= 0 && demand < unit.makes(good) * sector.firstPlantUtilisation()) {
                // ...in words that say what it counted, where the customers' book held it (MTI1): a book is not a month's purchases.
                String book = terms.book() ? sector.visibleDemandWords(good.planningMonths()) : null;
                return Decision.no(key, String.format("%,.0f %s/mo%s is not enough for a first %s",
                        demand, Formats.plural(good.unit()), book == null ? "" : " (" + book + ")", t.getName()));
            }

            double lead = leadTime(t, 1, output);
            if (lead == Double.MAX_VALUE) return Decision.no(key, "nobody to build it");
            /*
             * A PLANT THE BUILDERS COULD NOT FINISH INSIDE A YEAR IS ASKED
             * TO EARN ITS WAIT (BA1). A materials plant is 9,000 points; a
             * founding city's works yard does four hundred a month with a
             * queue in front of it. The sector would pay interest on the
             * whole price for two years before it earned a cent, and it did
             * - it was written down in year four with the plant still on
             * site - so until BA1 such a plant was refused outright (more
             * than MAX_ORDER_MONTHS of lead). Now it is asked what it was
             * always costing: the interest on the whole price over the wait
             * (Game.consider(), THE INTEREST ON THE WAIT), which a plant
             * years out seldom earns, and one that does is worth building.
             * The builders expand off their own backlog (see
             * sectors.Construction), and the city grows into the plant. The
             * demand it is planned for is projected over a horizon that
             * grows with the lead (horizonFor()).
             */
            double months = lead + horizonFor(lead);
            double projected = demand * growthFactor(months);

            if (projected <= currentOutput * (1 + TARGET_HEADROOM)) continue;

            int wanted = orderSize(projected - currentOutput, unit.makes(good), t);
            // A first plant is one plant. Give the new trade a month of its own before sizing a batch.
            if (currentOutput <= 0 && wanted > 1) wanted = 1;
            int staffed = sector.staffableCount(t, wanted);
            if (staffed == 0) {
                Sector.Staffing one = sector.staffing(t, 1);
                if (wanted > 0 || !one.passes()) {
                    staffingHold = Sector.Staffing.held(staffingHold, one);
                    continue;
                }
            }

            // A land hold still identifies a profitable possible building.
            OpeningOrder candidate = order(sector, t, Math.max(1, staffed));
            double monthlyIncome = candidate.profit();
            double cost = candidate.cashCost();
            if (cost <= 0 || monthlyIncome <= 0) continue;

            double score = monthlyIncome / cost;
            if (score > bestScore) {
                bestScore = score;
                best = t;
                bestQuantity = staffed;
                demandAtOpening = projected;
            }
        }

        if (best == null) {
            return staffingHold != null ? Decision.unstaffed(key, staffingHold, staffingHold.why())
                    : Decision.no(key, "output ahead of demand");
        }

        if (bestQuantity <= 0) return Decision.noLand(key, landReason(best));

        double pipeline = sector.getPipeline(good);
        return sector.staffedOrder(new Decision(key, best, bestQuantity,
                pipeline > 0
                        ? String.format("%,.0f %s/mo forecast against %,.0f made and %,.0f coming",
                                demandAtOpening, Formats.plural(good.unit()), currentOutput - pipeline, pipeline)
                        : String.format("%,.0f %s/mo forecast against %,.0f made",
                                demandAtOpening, Formats.plural(good.unit()), currentOutput),
                true));
    }

    /**
     * The demand a maker plans against: the smaller of the trend and this
     * month (high AND been high - see planMaker), and no more than the
     * sector can see on its customers' books over the months the trend
     * looks back (Good.planningMonths - and WILL stay high, for a sector
     * whose customers order ahead; see Sector.visibleDemandOver). One
     * figure for the planner and the profit estimate both, since 2026-09-11:
     * the estimate used to price a plant's whole nameplate at home against
     * the raw trend while the planner had already halved it, and the
     * seventh sector built on the estimate.
     *
     * NOT A MONTH'S PURCHASES (MTI1, 2026-12-02). Every unit the city
     * bought abroad is in the first two terms: the market's take is the
     * larger of what was asked and what was filled, and a builder's draw
     * from the world reaches the ask at the strike (GoodsMarket.closeMonth).
     * The third is a different measure, a stock read as a rate: the
     * customers' book spread over the months the plan looks at. The young
     * town of UX19B's mockups planned on 57.262 units owed over 36 months
     * plus 10.427 of repairs, 12 a month, and its builders drew the same
     * 57 abroad later that month, all at once, on order (SectorFlow's In
     * shows them as the month's imports). The two do not foot and are not
     * meant to: forecastTerms() says which term held the figure.
     */
    public double forecast(Sector sector, GoodsMarket market) {
        return forecastTerms(sector, market).value();
    }

    /**
     * The three readings forecast() takes the smallest of, and that figure: the take's trend over the
     * months the good plans on (GoodsMarket.getDemandTrend(), every unit filled at home or abroad and
     * every draw); this month's take (the larger of the ask and the fills); and what the sector's
     * customers' books show over those months (Sector.visibleDemandOver(), MAX_VALUE where a sector
     * reads no book). The arithmetic is forecast()'s own, in its order.
     */
    public Forecast forecastTerms(Sector sector, GoodsMarket market) {
        double trend = market.getDemandTrend();
        double month = Math.max(market.getDemand(), market.getLocalFilled() + market.getImported());
        double visible = sector.visibleDemandOver(market.good().planningMonths(), economyManager);
        return new Forecast(trend, month, visible, Math.min(Math.min(trend, month), visible));
    }

    /**
     * What a maker's investors count, a month (MTI1): the three readings and the smallest, which is the
     * forecast. book() is whether the customers' book held it, the reading a month's purchases are
     * furthest from: a book drawn in one month reads as that month's imports and as a thirty-sixth of
     * them here.
     */
    public record Forecast(double trend, double month, double visible, double value) {
        /** Whether the customers' book is the reading that held the forecast: below both takes. */
        public boolean book() { return visible < Math.min(trend, month); }
    }

    /**
     * THE CITY'S FUTURE, READ ONE WAY (0.7.51): how much bigger demand will
     * be in `months`, by the population trend over the window - never below
     * today, and never past where the people could live (the cap above
     * planMaker()'s loop: reachablePopulation() over the people there are).
     * planMaker() sizes a plant by it, and BuildAdvice.opening() sizes the
     * city's own orders by it, so the firms and the city read one future.
     */
    public double growthFactor(double months) {
        double pop = populationHistory.isEmpty() ? 0 : populationHistory.get(populationHistory.size() - 1);
        double growthCap = pop > 0 ? Math.max(1, reachablePopulation() / pop) : 1;
        return Math.min(growthCap, Math.max(1, 1 + growthShare() * months));
    }

    /** The population trend as a share a month, for projecting a good's demand forward. */
    private double growthShare() {
        double pop = populationHistory.isEmpty() ? 0 : populationHistory.get(populationHistory.size() - 1);
        return pop > 0 ? getPopulationGrowth() / pop : 0;
    }

    /**
     * A break-even that a sector with nothing running cannot state. Producing
     * nothing returns MAX_VALUE, which would block the city's FIRST plant
     * forever; with no output there is no cost basis yet, so that case is
     * no known cost rather than an impossible one.
     */
    private static double knownCost(double raw) {
        return (raw == Double.MAX_VALUE || raw < 0 || !Double.isFinite(raw)) ? 0 : raw;
    }





    /** The resolved unit's traded output less traded inputs at full planned production. */
    double makerMarginAtMost(Sector sector, NewUnit t) {
        return marginAtMost(sector, t, makerMargin(sector, t, t.goodsMade(), 1, null));
    }

    /** A fixed recipe's full-output margin per building at this opening count. */
    double makerMarginPerBuilding(Sector sector, NewUnit unit, long count) {
        return makerMargin(sector, unit, unit.goodsMade(), count, null) / count;
    }

    private double makerMargin(Sector sector, NewUnit t, Map<Good, Double> made, long count, OpeningOrder order) {
        Markets markets = economyManager.getMarkets();
        double gross = 0;
        Map<Good, Double> outputs = made == null ? t.goodsMade() : made;
        boolean marketable = order != null && made == null;
        // A farm can release captive crops even when the new template grows none.
        boolean farm = marketable && Sectors.AGRICULTURE.equals(sector.key());
        Iterable<Good> goods = farm ? sector.goodsMade() : outputs.keySet();
        FleetEconomics farmChange = farm && order.unit().quote() != null ? order.unit().quote().economics() : null;
        for (Good g : goods) {
            if (!g.traded()) continue;
            GoodsMarket m = markets.get(g);
            double units = marketable ? order.marketable(g) : outputs.get(g) * count;
            if (units == 0) continue;
            double room = makerRoom(sector, g);
            if (order != null && g == order.promisedGood) room = Math.max(0, room - order.promisedOutput);
            double atHome = Math.min(units, room);
            if (g == Good.CROPS && farmChange != null) {
                double demand = Math.max(0, forecast(sector, m));
                double committed = farmChange.marketableCropsBefore();
                if (g == order.promisedGood) committed += order.promisedOutput;
                // Compare the same home demand before and after the sector's captive feed changes.
                atHome = Math.min(demand, committed + units) - Math.min(demand, committed);
            }
            double abroad = g.exportable() ? units - atHome : 0;
            gross += atHome * m.getLocalPrice();
            /*
             * GUARDED, BECAUSE ZERO TIMES NOT-A-NUMBER IS NOT-A-NUMBER. A good
             * the world will not buy has an export price of NaN, and this line
             * used to multiply it by an `abroad` that was already zero for
             * exactly that reason - which poisoned the whole estimate and with
             * it the score the planner sorts on. Found the day rolling stock
             * became the first stockable good with no export market: every
             * Locomotive Works in the catalogue was valued at NaN, and
             * NaN > bestScore is false, so it read as "never worth building"
             * rather than as the arithmetic mistake it was.
             */
            if (abroad != 0) gross += abroad * Math.max(0, m.netExportPrice());
        }
        double inputs = 0;
        for (java.util.Map.Entry<Good, Double> e : t.goodsUsed().entrySet()) {
            Good g = e.getKey();
            if (!g.traded()) continue;
            inputs += count * e.getValue() * markets.get(g).getLocalPrice();
        }
        return gross - inputs;
    }

    double makerRoom(Sector sector, Good good) {
        return Math.max(0, forecast(sector, economyManager.getMarkets().get(good))
                - sector.getCapacity(good) - sector.getPipeline(good));
    }

    /** The operating rate lies in [0,1] for the first unit and is fixed for a sector already running. */
    public double marginAtMost(Sector sector, NewUnit unit, double fullMargin) {
        return sector.runsNothing() ? Math.max(0, fullMargin) : fullMargin * sector.plannedRate(unit);
    }

    /**
     * What a building costs its owner just for standing: the repairs and
     * the property tax, at today's prices and the sector's own rate. Not
     * in runningCostOf() because the bank's branch is priced there too and
     * the bank pays its repairs a different way; every sector's plant pays
     * these two on its statement whatever it makes.
     */
    public double standingCostOf(Sector sector, BuildingsTemplate t) {
        double materialPrice = Math.max(0, buildingManager.getConstructionMaterialPrice());
        double materials = t.getConstructionMaterials() * materialPrice;
        double structure = t.getCashCost() + materials;
        // The repairs as the builders bill them, net of the tax the owner
        // claims back (0.7.19; EconomyManager.maintenanceBillFor(),
        // ownersRepairCost() - no rebate reaches a repair); the property tax
        // on the roll's value, below.
        double repairs = economyManager.ownersRepairCost(t, sector.key(),
                buildingManager.nonMaterialCost(t) + materials)
                * ham.citybuildersim.sectors.RealEstate.MAINTENANCE_PER_YEAR / 12;
        // The land half at whatever share of it the roll carries for this
        // sector - one for everybody but the fields. A planner that ignored the
        // farmland relief would refuse to sink a farm the city had just voted
        // not to tax. See TaxPolicy.assessedLandShare.
        // ...and since 0.7.107 at its zone's price while its zone holds the plot (EconomyManager.groundPriceFor(), Z4).
        double onRoll = economyManager.getTaxPolicy().assessedLandShare(sector.key());
        double assessed = structure
                + t.getLandSqFt() * economyManager.groundPriceFor(t) * onRoll;
        double tax = assessed * economyManager.getTaxPolicy().effectiveMonthlyPropertyRate(sector);
        return repairs + tax;
    }

    /* =====================================================================
       THE BANK'S BRANCH - not a sector, so its planner lives here
       ===================================================================== */

    /**
     * Whether to open another bank branch. ITS OWN PLANNER: a branch first
     * lived inside the shops' decision as an early return, and a young city
     * that wanted one and could not afford it simply stopped building shops.
     * It is still RETAIL's money - a bank is a commercial building - but it
     * no longer spends retail's one decision a month. Built for its
     * CUSTOMERS since 0.7.19: only while there are more than
     * Bank.CUSTOMERS_PER_BRANCH for every branch standing and the month's
     * fees would cover every branch with another (Bank.wantsBranch(), THE
     * BRANCHES, BY THEIR CUSTOMERS); on the strain until then.
     *
     * NEVER FOR A BANK UNDER ITS MINIMUM since round 2 of 0.7.11 - the
     * larger of its two minimums (Bank.wantsBranch()). And the other way is
     * not planned here: a branch whose fees do not cover it is closed in
     * Game.runRetirement() (Bank.branchesToClose()).
     *
     * AND A BRANCH THE CITY COULD STAFF (0.7.19), like every other planner
     * that builds posts (Sector.staffing(), asked of retail, whose money it
     * is): its twenty-nine posts went up without the question until then.
     */
    public Decision planBank() {

        String sector = economyManager.getSectors().retail().key();

        if (bank == null) return Decision.no(sector, "no bank");
        if (branchesHeld) return Decision.no(sector, "the branches are held");

        if (buildingManager.underConstructionByName("Commercial Bank") > 0) {
            return Decision.no(sector, "a branch is already going up");
        }
        // The branches STANDING, as the city counts them - one that opened
        // last month included (Bank, THE BRANCHES, BY THEIR CUSTOMERS).
        long standing = buildingManager.countByName("Commercial Bank");
        if (!bank.wantsBranch(standing)) {
            MoneyText why = bank.branchHoldText(standing);
            return why == null ? Decision.no(sector, "no branch wanted") : Decision.no(sector, why);
        }

        BuildingsTemplate branch = buildingManager.getTemplateByName("Commercial Bank");
        if (branch == null) return Decision.no(sector, "no branch to build");

        // ...and one the city could staff (0.7.18's test, asked of the branch
        // since 0.7.19; see Sector.staffing()).
        Sector.Staffing staffing = economyManager.getSectors().retail().staffing(branch, 1);
        if (!staffing.passes()) return Decision.unstaffed(sector, staffing, staffing.why(branch.getName()));

        // With no bank the city's credit is lent from outside it, priced as the
        // central bank's window money since 0.7.7 - not at a punitive rate,
        // which is what this said until it was pointed out (the 0.7.7 docs
        // pass).
        return new Decision(sector, branch, 1, bank.branchOpenText(standing), true);
    }

    /* =====================================================================
       THE BRAKE
       ===================================================================== */

    /**
     * Whether a project can carry the debt it needs: if the new capacity
     * cannot out-earn the interest on the money that built it, by a margin,
     * the business declines the project even though the lender would fund it.
     * The interest at the real rate since 0.7.42 (realTestRate(), THE HURDLE
     * IS REAL).
     * Every order but a landlord's home since 0.7.11, which is bought on an
     * insured mortgage and asked the mortgage lender's test instead
     * (Mortgage.decide(), in Game.consider()).
     *
     * @param amountBorrowed what the interest is struck on: since 0.7.113 an
     *        order's whole cost, whoever pays (Game.consider(), ON ITS WHOLE
     *        COST; sectors.SpreadPlanner's ON_ITS_WHOLE_COST) - what it would
     *        borrow until then, so nothing was asked of what the till paid for
     */
    public boolean servicesItsOwnDebt(double estimatedMonthlyProfit,
                                      double amountBorrowed, double annualRate) {
        return amountBorrowed <= 0 || estimatedMonthlyProfit >= interestHurdle(amountBorrowed, annualRate);
    }

    /**
     * The monthly profit servicesItsOwnDebt() asks for on {@code amountBorrowed}
     * at {@code annualRate}: the interest at the real rate, times
     * PROFIT_OVER_INTEREST; minus infinity when nothing is borrowed (anything
     * carries it). Out of servicesItsOwnDebt so Game.noteStaffingHold() can
     * ask how far over the hurdle a building that was held for want of
     * workers would be (LD1, WantedPosts) with the arithmetic the test uses.
     */
    public double interestHurdle(double amountBorrowed, double annualRate) {
        if (amountBorrowed <= 0) return Double.NEGATIVE_INFINITY;
        // In real terms since 0.7.42: see THE HURDLE IS REAL.
        return amountBorrowed * realTestRate(annualRate) / 12 * PROFIT_OVER_INTEREST;
    }

    /*
     * THE HURDLE IS REAL (0.7.42, the anchor; star 7). The debt is nominal and
     * the profits grow with prices, so a project is tested against the rate
     * LESS the inflation its owners expect - a 6% loan in a city expecting 2%
     * costs 4% in what the profits will buy - floored at REAL_HURDLE_FLOOR of
     * the rate, so expected inflation near the rate never makes borrowing
     * free. Game hands expected inflation in every month once the basket is
     * based (setExpectedInflation()); until then, and in a fixture that never
     * hands it, it is 0 and the test is the nominal one it always was.
     * Measured in the prototype as neutral to positive for growth.
     *
     * AND SINCE 0.7.44 THE LANDLORDS' LENDER ASKS IT TOO (star 7 extended):
     * the mortgage lender's test, which replaces this one for a landlord's
     * home, reads the payment at realTestRate() of the insured rate - see
     * Game.considerOnMortgage(), THE LENDER'S TEST IS REAL.
     */

    /**
     * The rate a project is tested at: this one less the inflation its owners
     * expect, never under REAL_HURDLE_FLOOR of it. What servicesItsOwnDebt()
     * reads, and the landlords' mortgage lender since 0.7.44.
     */
    public double realTestRate(double annualRate) {
        return Math.max(annualRate * REAL_HURDLE_FLOOR, annualRate - expectedInflation);
    }

    /** The least of the rate a project is tested against, however much inflation its owners expect: a quarter of it. */
    public static final double REAL_HURDLE_FLOOR = .25;

    /** Expected inflation, a fraction a year, as Game last handed it; 0 for the nominal test. Derived, never saved. */
    private double expectedInflation;

    /** Told each month by Game (Expectations.getExpectedInflation() once the basket is based, 0 before). */
    public void setExpectedInflation(double expected) {
        this.expectedInflation = Double.isFinite(expected) ? expected : 0;
    }

    /** What servicesItsOwnDebt() takes off the rate, a fraction a year. */
    public double getExpectedInflation() { return expectedInflation; }

    /* =====================================================================
       THE INTEREST ON THE WAIT (BA1, 2026-11-02)

       An order pays its whole cost up front and earns nothing until its
       buildings open, which with no cap on orders can be years out: the
       builders reach it when the queue before it is done. The brake asked an
       order to earn the interest on its cost as though it opened tomorrow
       (servicesItsOwnDebt()); that is the interest of an order with no wait,
       and Jerus's "business stop trying to place orders until contracts
       arent so expensive" needs the wait to count.

       THE ARITHMETIC. A perpetuity of P a month starting W months out is
       worth (P / i) (1 + i)^-W at a monthly rate i (the real test rate over
       twelve, realTestRate()). It carries a cost C when that is at least C,
       that is when

           P >= C i (1 + i)^W,

       the hurdle on the cost grown over the wait, and servicesItsOwnDebt()
       already asks P of C i PROFIT_OVER_INTEREST. So the test is the old one
       on C times the carry (1 + i)^W (waitCarry()): at no wait the carry is
       exactly 1 and the test is what it was.

       THE WAIT IS THE ORDER'S WHOLE WAIT, leadTime(): the months until its
       LAST building opens (BuildingManager.waitFor()), not the mean of its
       buildings' openings. That is conservative for an order of many, which
       open one by one, and DECIDED so (THE WAIT GROWS WITH THE ORDER).
       Game.consider() also reads the payroll at each quantity. The landlord's
       order is asked the lender's test on its shortfall grown by the same
       carry (Mortgage.decide()).
       ===================================================================== */

    /** The site output an order's wait is read at (Game.orderWaitOutput()); null in a bare fixture, where no wait is known and every carry is 1. */
    private java.util.function.DoubleSupplier orderWaitOutput;

    /** Hands in the site output an order's wait is read at (Game.orderWaitOutput()); null clears it, and every carry is exactly 1 again. */
    public void setOrderWaitOutput(java.util.function.DoubleSupplier output) { this.orderWaitOutput = output; }

    /**
     * What a cost grows to over a wait of `months` at the real test rate of `annualRate`: (1 + i)^months for i the
     * monthly real rate (realTestRate()). Exactly 1 for no wait (months at or under nothing, or NaN) and for a real
     * rate at or under nothing; infinite for a wait that never ends (Double.MAX_VALUE, which leadTime() reads for no
     * builders, or infinite).
     */
    public double waitCarry(double annualRate, double months) {
        if (Double.isNaN(months) || !(months > 0)) return 1;
        double monthly = realTestRate(annualRate) / 12;
        if (!(monthly > 0)) return 1;
        if (months >= Double.MAX_VALUE) return Double.POSITIVE_INFINITY;
        return Math.pow(1 + monthly, months);
    }

    /**
     * The carry of an order of `n` of `t` (waitCarry() over leadTime(): the whole wait, the months until its last building
     * opens, at this month's site output as Game hands it in), times dearOf() while contracts are dear (DEAR CONTRACTS),
     * which the cost an order is tested on is multiplied by: Game.consider() on its slices, the lender's test
     * (Mortgage.decide()), the build card's INTEREST gate. Exactly 1 where no output is handed in (a bare fixture), for no
     * template and for fewer than one.
     *
     * @param annualRate the rate the order is judged at, nominal: realTestRate() is applied here, as servicesItsOwnDebt() applies it
     */
    public double carryOf(BuildingsTemplate t, long n, double annualRate) {
        if (orderWaitOutput == null || t == null || n < 1) return 1;
        // ...and while contracts are dear, by what waiting for them to be cheap would save (DEAR CONTRACTS, below).
        return waitCarry(annualRate, leadTime(t, n, orderWaitOutput.getAsDouble())) * dearOf(t, n);
    }

    /* =====================================================================
       DEAR CONTRACTS (BA1, 2026-11-04)

       Jerus, 2026-11-01: "too much and contracts get expensive thus business
       stop trying to place orders until contracts arent so expensive". The
       price of a point and the interest on the wait were not enough. The
       ensemble's queue ran to 58 months at its p90 (FC1's: 21), and busts went
       from 16 to 25. The works flooded it: heavy industry held up to half the
       points queued past 24 months. Their steel sells at the world's price, so
       a plant on site does not lower what the next one earns, and at queues
       of 36 months and more their orders still cleared the money test by 1.5
       to 2 times, with the premium (FC1's ceiling is +80% on the work) and
       the carry (1.4 to 1.7) counted.

       What was missing is "until contracts arent so expensive": a business
       can wait. An order placed into a dear queue opens little sooner than
       one placed once the queue has run down, and the later one pays no
       premium. So every money test asks the order to carry its cost grown
       once more by the order's own multiple on the builders' price
       (dearOf(): BuildingManager.orderPriceMultiplier(), the mean over its
       buildings, the very figure its price reads). It is folded into
       carryOf(), so every test that reads the interest on the wait reads it:
       consider()'s slices, the spread planners' money gate, Oil's, the build
       card's and the landlords' lender. At or under the knee a point carries
       no premium, the multiple is exactly 1 and nothing changes; the young
       city's orders are FC1's. The order's own multiple is read for each
       quantity in Game.consider().

       Measured on AUTO2's 16 seeds: the queue's p90 went from 58 to 44
       months, busts from 25 in 13 seeds to 14 in 11, and people at m240,
       m600 and m1200 from 3,242, 12,754 and 79,501 to 3,872, 14,673 and
       82,850. The multiple squared cut the queue further (p90 38), with no
       fewer busts (19).
       ===================================================================== */

    /**
     * What a money test grows an order's cost by while contracts are dear (DEAR CONTRACTS): the order's own multiple on
     * the builders' price (BuildingManager.orderPriceMultiplier() for `n` of `t`'s points), counted once more. Exactly 1 at
     * or under the knee, with no builders' month to read (a bare fixture), for no template and for fewer than one.
     */
    public double dearOf(BuildingsTemplate t, long n) {
        if (t == null || n < 1) return 1;
        // ...its buildings' points as their equipment takes them (R1e), as getCostOf() prices them.
        return buildingManager.orderPriceMultiplier(0, fitoutOf(t, n).points(), n, t);
    }

    /** The household mix, so a residential building can be priced on who would actually live in it. */
    private FamilyModel families;
    public void setFamilies(FamilyModel families) { this.families = families; }
    public FamilyModel families() { return families; }

    /** The bank, so the advisor can see when credit has got dear. */
    private Bank bank;
    public void setBank(Bank bank) {
        this.bank = bank;
        // ...and the bank's opening gate prices a new branch's own crew (QN1): C_new - C, nothing in a city founded the default way.
        if (bank != null) bank.setNewBranchExtra(() -> newBranchExtra(newUnit(buildingManager.getTemplateByName("Commercial Bank"), 1)));
    }

    /*
     * A NEW BUILDING'S FIGURES (QN1, 2026-11-19): every estimate, gate and future total here reads one new building of a
     * template as a NewUnit - the recipe, posts, draw, output and input the building would open with - resolved by Game
     * (NewUnit.of()); a bare planner reads the template as it stands. The template itself is what is ordered and kept.
     */
    private Game newUnitGame;

    /** The city whose fittings and committed stacks the planner reads. */
    void setNewUnitGame(Game game) {
        newUnitGame = game;
    }

    /** A read of one exact order, with the equipment selected for that count. */
    public OpeningOrder order(Sector owner, BuildingsTemplate template, long count) {
        return order(owner, newUnit(template, count), count);
    }

    public OpeningOrder order(String payer, BuildingsTemplate template, long count) {
        return order(economyManager.getSectors().byKey(payer), template, count);
    }

    public OpeningOrder order(BuildingsTemplate template, long count) {
        return order(template.getSector(), template, count);
    }

    public OpeningOrder order(NewUnit unit, long count) {
        return order(economyManager.getSectors().byKey(unit.template().getSector()), unit, count);
    }

    /** Read an exact order whose physical alternative has already been supplied. */
    public OpeningOrder order(Sector owner, NewUnit unit, long count) {
        return new OpeningOrder(owner, unit, count, null);
    }

    OpeningOrder orderAfter(Sector owner, BuildingsTemplate template, long count, Good promisedGood, double promisedOutput) {
        return new OpeningOrder(owner, newUnit(template, count), count, null, promisedGood, promisedOutput);
    }

    final OpeningOrder order(Sector owner, long count, Fitout fit) {
        return new OpeningOrder(owner, NewUnit.withFit(newUnitGame, fit), count, fit);
    }

    public OpeningOrder order(Sector owner, Game.BuildQuote invoice) {
        FleetPlan plan = invoice.plan();
        return new OpeningOrder(owner, NewUnit.withFit(newUnitGame, plan.fit()), plan.count(), plan.fit(), null, 0, invoice);
    }

    /**
     * Short-lived opening appraisal. Physical, cash and operating reads are lazy and share one
     * fixed fit. Keep it within the planner, display reading or financing attempt that asked for it.
     */
    public final class OpeningOrder {
        private final Sector owner;
        private final NewUnit unit;
        private final long count;
        private final Fitout fit;
        private final FleetPlan physicalPlan;
        private final Good promisedGood;
        private final double promisedOutput;
        private Game.BuildQuote paidInvoice;
        private Double land;
        private Double earned;
        private Double running;
        private Double farmFloorProfit;
        private Sector.Staffing staffing;

        private OpeningOrder(Sector owner, NewUnit physical, long count, Fitout fit) {
            this(owner, physical, count, fit, null, 0);
        }

        private OpeningOrder(Sector owner, NewUnit physical, long count, Fitout fit, Good promisedGood, double promisedOutput) {
            this(owner, physical, count, fit, promisedGood, promisedOutput, null);
        }

        private OpeningOrder(Sector owner, NewUnit physical, long count, Fitout fit, Good promisedGood, double promisedOutput,
                             Game.BuildQuote invoice) {
            if (physical == null || count <= 0) throw new IllegalArgumentException("an opening needs a unit and a positive count");
            this.owner = owner;
            this.count = count;
            this.promisedGood = promisedGood;
            this.promisedOutput = promisedOutput;
            physical = openingUnitAt(newUnitGame, physical, count);
            this.fit = fit != null ? fit : physical.fitted() == null ? Fitout.whole(physical.template())
                    : Fitout.fromFitted(physical.template(), physical.fitted());
            this.paidInvoice = invoice;
            this.physicalPlan = invoice != null ? invoice.plan() : newUnitGame == null ? null
                    : newUnitGame.planOpening(this.fit, count, Landmasses.CHOSEN);
            this.unit = physical.quote() instanceof SiteCrew || newUnitGame == null ? physical
                    : new NewUnit(physical, new OpeningCrew(newUnitGame, physical, count, physicalPlan, this));
        }

        public NewUnit unit() { return unit; }
        public BuildingsTemplate template() { return unit.template(); }
        public Fitout fit() { return fit; }
        public long count() { return count; }
        public FleetPlan plan() { return physicalPlan; }
        FleetEconomics economics() { return unit.quote() == null ? null : unit.quote().economics(); }

        boolean matchesPayer(Game game, Investor payer) {
            return newUnitGame == game && owner != null && owner == game.getSectors().byKey(payer.getName());
        }

        public long[] crew() {
            return unit.quote() == null ? StackCrew.linear(template(), count) : unit.quote().crew().clone();
        }

        public Sector.Staffing staffing() {
            if (staffing == null) staffing = owner == null ? Sector.Staffing.ANY : owner.staffing(this);
            return staffing;
        }

        public double payroll() {
            return count * wageBillFor(unit);
        }

        public double runningCosts() {
            if (running == null) running = count * runningCostOf(unit);
            return running;
        }

        FleetEconomics.PowerChange power() { return projectedPower(unit); }

        public double goodsUsed(Good good) { return count * unit.uses(good); }

        public double marketable(Good good) {
            FleetEconomics change = unit.quote() == null ? null : unit.quote().economics();
            return change == null || owner == null || !Sectors.AGRICULTURE.equals(owner.key())
                    ? count * unit.makes(good) : change.marketable(good);
        }

        /** The invoice charged at the build door. Zero plant/ground estimate when no city was wired. */
        Game.BuildQuote invoice() {
            if (paidInvoice == null && physicalPlan != null) paidInvoice = newUnitGame.quoteBuildWithPlan(physicalPlan);
            return paidInvoice;
        }

        public double landCost() {
            if (land == null) land = newUnitGame == null ? groundCostOf(template(), count) : plan().landCost();
            return land;
        }

        public double cashCost() {
            return newUnitGame == null ? getCostOf(template(), count) : invoice().total + landCost();
        }

        double testedCapital(ham.citybuildersim.sectors.SpreadPlanner.MoneyGate gate, double till) {
            return gate.testedOn(cashCost(), till);
        }

        public double profit() {
            if (earned == null) earned = profitAsGiven(this);
            return earned;
        }

        /** Traded goods valued once against the maker's common market, then the full operating bill. */
        public double makerProfit(Map<Good, Double> outputPerBuilding) {
            double margin = makerMargin(owner, unit, outputPerBuilding, count, this);
            return margin * owner.plannedRate(unit) - runningCosts() - count * standingCostOf(owner, template());
        }

        public double makerProfit() { return makerProfit(null); }

        /** Underwrite the whole crop order at the export price it can receive after it fills the local market. */
        public double monthlyAtFarmFloor() {
            if (farmFloorProfit != null) return farmFloorProfit;
            Markets markets = economyManager.getMarkets();
            double revenue = 0;
            for (Good good : owner.goodsMade()) {
                double price = markets.get(good).netExportPrice();
                if (Double.isFinite(price)) revenue += marketable(good) * Math.max(0, price);
            }
            for (Good good : unit.goodsUsed().keySet()) {
                if (good.traded()) revenue -= goodsUsed(good) * markets.get(good).getLocalPrice();
            }
            farmFloorProfit = revenue - runningCosts() - count * standingCostOf(owner, template());
            return farmFloorProfit;
        }

        public boolean passesFarmFloor() {
            double rate = economyManager.getBusinessDebtManager().getRate(owner.key());
            return servicesItsOwnDebt(monthlyAtFarmFloor(), cashCost(), rate);
        }

        /** The regulated freight account's marginal variable contribution at current held trucks and demand. */
        public double haulageContribution() {
            FleetEconomics change = unit.quote() == null ? null : unit.quote().economics();
            return change == null ? 0 : change.haulageContribution();
        }
    }


    public NewUnit newUnit(BuildingsTemplate t, long count) {
        NewUnit unit = NewUnit.of(newUnitGame, t, count);
        if (orderWatch != null) orderWatch.proposalRead(unit);
        return unit;
    }

    /**
     * What a new branch's own crew costs over a later branch's cached cost (QN1; Bank.newBranchCost()): the proposed
     * branch's added payroll less one share of the standing branches' payroll. Only the branch being opened carries it;
     * the standing branches keep the cost they paid.
     */
    double newBranchExtra(NewUnit branch) {
        if (branch == null || !branch.proposed()) return 0;
        return wageBillFor(quotedOpeningUnit(newUnitGame, branch)) - standingWageBill(branch.template());
    }


    /** The marginal payroll per building of the opening quote, or of one fresh order. */
    private double wageBillFor(NewUnit t) {
        if (t.quote() != null) return t.quote().payrollPerUnit();
        // A recipe or fitting is being appraised as supplied before a physical opening is selected.
        if (!hasOpeningChange(t) || NewUnit.resolving() || LicenceFees.pricing()) {
            return standingWageBill(t.template());
        }
        return wageBill(StackCrew.opening(newUnitGame, t, 1));
    }

    private boolean hasOpeningChange(NewUnit unit) {
        return unit != null && newUnitGame != null && (unit.proposed() || FleetEconomics.hasSectorForms(unit.template()));
    }

    /** One share of the payroll of the supplied operating fleet. */
    double standingWageBill(BuildingsTemplate t) {
        double bill = 0;
        double[] wages = economyManager.getWageRates();
        if (wages == null) return 0;
        for (JobType job : JobType.values()) {
            if (job.ordinal() < wages.length) bill += wages[job.ordinal()] * t.averageJobs(job);
        }
        return bill;
    }

    private double wageBill(long[] crew) {
        return FleetEconomics.payroll(crew, economyManager.getWageRates(), null);
    }





    /** The settlement and crew for the requested count. */
    NewUnit openedUnit(Game game, NewUnit unit, long count) {
        if (game == null || unit == null) return unit;
        if (unit.quote() != null && unit.quote().count() == count) return unit;
        unit = openingUnitAt(game, unit, count);
        Fitout fit = unit.fitted() == null ? Fitout.whole(unit.template()) : Fitout.fromFitted(unit.template(), unit.fitted());
        return new NewUnit(unit, new OpeningCrew(game, unit, count, game.planOpening(fit, count, Landmasses.CHOSEN)));
    }

    /** A per-building read uses the order's quoted or selected count. */
    NewUnit quotedOpeningUnit(Game game, NewUnit unit) {
        return unit == null || unit.quote() != null ? unit : openedUnit(game, unit, unit.openingCount());
    }

    private static NewUnit openingUnitAt(Game game, NewUnit unit, long count) {
        if (unit.quote() instanceof SiteCrew site && site.count() != count)
            return NewUnit.of(game, unit.template(), count);
        return unit.atOpeningCount(game, count);
    }

    /** Earnings of each slice, at the resolved unit's operating figures and the crew the slice adds. */
    OrderEarnings orderEarnings(Game game, Decision decision) {
        Sector owner = economyManager.getSectors().byKey(decision.sector);
        return new OrderEarnings(game, owner, newUnit(decision.template, 1));
    }

    /** A payer owns a points share of the joint site. Equipment belongs to the FIFO lots, which carry no payer. */
    double siteEarnings(Game game, BuildingsStacks stack, String payer, double shareBuildings) {
        BuildingsTemplate t = stack.getBuilding();
        long count = stack.getUnderConstruction();
        if (count <= 0 || !(shareBuildings > 0)) return 0;
        double share = shareBuildings / count;
        if (!FleetEconomics.hasSectorForms(t) && (!game.foundedUnfitted() || !t.hasRecipeChoice()))
            return siteProfit(order(payer, t, count)) * share;

        Sector owner = economyManager.getSectors().byKey(payer);
        long loose = stack.getLooseOnSite();
        Set<String> legacy = StackCrew.looseFit(game, stack);
        NewUnit looseUnit = loose == 0 ? null : legacy != null ? NewUnit.withFit(game, Fitout.fromFitted(t, legacy)) : newUnit(t, loose);
        String[] ids = t.hasRunningRecipes() ? t.runningRecipeIds() : RecipeChanges.newChoices(game, t, Recipes.pricesOf(game, t));
        FleetEconomics economics = StackCrew.siteEconomics(game, stack, looseUnit, ids);
        long[] posts = economics.crew();
        SiteCrew crew = new SiteCrew(posts, wageBill(posts) / count, economics, count);
        Map<Set<String>, Long> quantities = new LinkedHashMap<>();
        if (loose > 0 && looseUnit != null && looseUnit.fitted() != null)
            quantities.put(Fitout.fromFitted(t, looseUnit.fitted()).without(), loose);
        else if (loose > 0) quantities.put(Set.of(), loose);
        for (BuildingsStacks.Lot lot : stack.getLots())
            quantities.merge(lot.fitOf(t).without(), lot.buildings, Long::sum);
        if (quantities.size() == 1) {
            NewUnit unit = RecipeChanges.siteUnit(game, t, quantities.keySet().iterator().next(), ids);
            return siteProfit(order(owner, new NewUnit(unit, crew), count)) * share;
        }

        Map<String, Long> missing = new LinkedHashMap<>();
        double royalties = 0;
        for (Map.Entry<Set<String>, Long> kind : quantities.entrySet()) {
            for (String piece : kind.getKey()) missing.merge(piece, kind.getValue(), Long::sum);
            NewUnit unit = new NewUnit(RecipeChanges.siteUnit(game, t, kind.getKey(), ids), crew);
            double fee = nativeLicence ? LicenceFees.forNew(game, unit) : licenceCost == null ? 0 : licenceCost.applyAsDouble(unit);
            royalties += kind.getValue() * fee;
        }
        NewUnit unit = new NewUnit(RecipeChanges.siteUnit(game, t, missing, count, ids), crew);
        OpeningOrder order = order(owner, unit, count);
        order.running = count * runningCostOf(unit, royalties / count);
        return siteProfit(order) * share;
    }

    private double siteProfit(OpeningOrder order) {
        if (order.owner instanceof ham.citybuildersim.sectors.Retail retail
                && ham.citybuildersim.sectors.Retail.isStation(order.template())) {
            return retail.stationEarns(order.template(), this, order.count(), order.fit(), order.count()) - order.payroll();
        }
        return order.profit();
    }

    private record SiteCrew(long[] crew, double payrollPerUnit, FleetEconomics economics, long count) implements NewUnit.OpeningQuote {}

    private double profitAsGiven(OpeningOrder order) {
        Sector owner = order.owner;
        NewUnit unit = order.unit;
        BuildingsTemplate t = unit.template();
        if (bank != null && "Commercial Bank".equals(t.getName())) {
            // ...at what a branch past the charter carries, its operating cost
            // with it (revised 0.7.19: the charter is exempt from that).
            double cost = bank.laterBranchCost();
            double total = order.count * (cost <= 0 ? t.getUpkeep() : cost);
            if (cost <= 0) total += order.payroll();
            else if (unit.proposed()) total += order.payroll() - order.count * standingWageBill(t);
            long standing = buildingManager.countByName("Commercial Bank");
            return bank.feesForNewBranches(standing, order.count) - total;
        }
        return owner == null ? 0 : owner.openingProfit(unit, this, order);
    }

    /** The sector's estimate calls for payroll only where its own formula pays it. */
    final class OrderEarnings {
        private final Game game;
        private final Sector owner;
        private final NewUnit priced;
        private final OpeningCrew crew;
        private final boolean quantityFit;
        private List<OrderEarnings> fitAlternatives;
        private boolean fixed;
        private final double profitPerUnit;
        private boolean readBounds;
        private boolean payrollOnly;
        private boolean branch;
        private double standingBranchPayroll;
        private double equipmentRoyalty;
        private double cropFeedValue;
        private OperatingCeiling ceiling;
        private double[] wages;

        OrderEarnings(Game game, Sector owner, NewUnit unit) {
            this(game, owner, unit, unit != null && unit.proposed() && EquipmentFit.choosesForOrder(game, unit.template()));
        }

        private OrderEarnings(Game game, Sector owner, NewUnit unit, boolean quantityFit) {
            this.game = game;
            this.owner = owner;
            this.quantityFit = quantityFit;
            crew = unit == null || game == null ? null : new OpeningCrew(game, unit, 1);
            priced = unit;
            profitPerUnit = Double.NaN;
        }

        OrderEarnings(double fixedProfit) {
            game = null;
            owner = null;
            priced = null;
            crew = null;
            quantityFit = false;
            fixed = true;
            profitPerUnit = fixedProfit;
        }

        double fixedProfitPerUnit() { return fixed ? profitPerUnit : Double.NaN; }

        boolean hasFixedProfit() { return fixed; }

        private void readBounds() {
            readBounds = true;
            if (crew == null) return;
            if (quantityFit) {
                fitAlternatives = StackCrew.openingUnits(game, priced).stream()
                        .map(unit -> new OrderEarnings(game, owner, unit, false)).toList();
                return;
            }
            BuildingsTemplate t = priced.template();
            if (bank != null && "Commercial Bank".equals(t.getName())) {
                // The branch's own fee quote is fixed. Its adjustment to the cached cost is signed.
                double fees = bank.feesPerBranchWithAnother(buildingManager.countByName("Commercial Bank"));
                double cost = bank.laterBranchCost();
                double base = cost <= 0 ? t.getUpkeep() : cost;
                standingBranchPayroll = cost <= 0 ? 0 : standingWageBill(t);
                ceiling = new OperatingCeiling(fees, base, 0, 0);
                branch = true;
                payrollOnly = true;
            } else if (owner instanceof ham.citybuildersim.sectors.Retail retail) {
                double margin = ham.citybuildersim.sectors.Retail.isStation(t) ? retail.stationMarginAtCapacity(t)
                        : retail.grossMargin(t, BusinessInvestment.this);
                ceiling = new OperatingCeiling(margin, 0, 0, 0);
                payrollOnly = true;
            } else if (owner != null) {
                ceiling = owner.openingEarningsCeiling(priced, BusinessInvestment.this);
                if (ceiling != null && ceiling.payrollShare == null && licenceCost != null) ceiling = null;
                if (ceiling != null && Sectors.AGRICULTURE.equals(owner.key())) {
                    FleetEconomics prior = crew.projection().economics(0);
                    if (prior != null) {
                        GoodsMarket crops = economyManager.getMarkets().get(Good.CROPS);
                        double value = Math.max(crops.getLocalPrice(), Math.max(0, crops.netExportPrice()));
                        double rate = owner.runsNothing() ? 1 : owner.plannedRate(priced);
                        cropFeedValue = prior.horseFeedBefore() * value * rate;
                    }
                }
                if (ceiling != null && ceiling.payrollShare == null && nativeLicence && t.isOwnedBySector()) {
                    Sector royaltyOwner = economyManager.getSectors().byKey(t.getSector());
                    if (royaltyOwner != null) equipmentRoyalty =
                            crew.projection().equipmentRoyaltyBefore(royaltyOwner.getOperatingRate());
                }
            }
            if (ceiling != null) wages = economyManager.getWageRates();
        }

        boolean hasRange() {
            if (!readBounds) readBounds();
            return quantityFit ? fitAlternatives.stream().allMatch(OrderEarnings::hasRange) : ceiling != null;
        }

        double upperPerUnit(long lo, long hi) {
            if (fixed) return profitPerUnit;
            if (!hasRange()) return Double.NaN;
            if (quantityFit) {
                // An exact count uses one of these fittings. Each margin bounds its own recipe, signed jobs and royalties.
                double highest = Double.NEGATIVE_INFINITY;
                for (OrderEarnings alternative : fitAlternatives)
                    highest = Math.max(highest, alternative.upperPerUnit(lo, hi));
                return highest;
            }
            if (hi > crew.projection().room()) return Double.NaN;
            RecipeChanges.CrewRange quantity = new RecipeChanges.CrewRange(lo, hi);
            RecipeChanges.CrewRange payroll = RecipeChanges.CrewRange.point(0);
            if (wages != null) {
                RecipeChanges.CrewRange[] posts = crew.projection().range(lo, hi);
                // Released posts reduce the payroll of the whole fleet, just as at an exact count.
                for (int j = 0; j < Math.min(posts.length, wages.length); j++)
                    payroll = payroll.plus(posts[j].times(wages[j]));
                payroll = payroll.over(quantity);
            }
            if (payrollOnly) {
                if (branch) {
                    // The cached branch cost adds (its new payroll less its share of the standing payroll).
                    return RecipeChanges.CrewRange.point(ceiling.revenue).minus(
                            RecipeChanges.CrewRange.point(ceiling.standing).plus(
                                    payroll.minus(RecipeChanges.CrewRange.point(standingBranchPayroll)))).high();
                }
                return RecipeChanges.CrewRange.point(ceiling.revenue).minus(payroll).high();
            }
            if (ceiling.payrollShare != null) return ceiling.lessRunningCosts(payroll.times(ceiling.payrollShare));
            // An added farm can free at most all the crop feed the pre-opening fleet consumes.
            // Credit it in the most favorable per-unit bound at the smallest count in this range.
            RecipeChanges.CrewRange feedCredit = RecipeChanges.CrewRange.point(cropFeedValue).over(quantity);
            // Every other royalty is nonnegative. The equipment bill can fall, by no more than its old bill.
            RecipeChanges.CrewRange running = payroll
                    .minus(RecipeChanges.CrewRange.point(equipmentRoyalty).over(quantity))
                    .plus(RecipeChanges.CrewRange.point(priced.getElectricityConsumption()
                            * economyManager.getPowerPriceFor(priced.template())))
                    .plus(RecipeChanges.CrewRange.point(priced.getWaterConsumption()
                            * economyManager.getPricePerWaterUnit()));
            OperatingCeiling relevant = owner.refineOpeningEarningsCeiling(priced, BusinessInvestment.this,
                    lo, hi, ceiling);
            return relevant.lessRunningCosts(running.minus(feedCredit));
        }

        double profitAt(long n) {
            return profitAt(n, null);
        }

        double profitAt(long n, Fitout fit) {
            if (n <= 0) return 0;
            return fixed ? profitPerUnit * n : candidate(n, fit).profit();
        }

        /** The chosen operating recipe, with the crew and fleet change of the entire candidate. */
        NewUnit candidateAt(long quantity) {
            return candidate(quantity, null).unit();
        }

        OpeningOrder candidate(long quantity, Fitout fit) {
            if (fit != null) return order(owner, quantity, fit);
            NewUnit unit = quantityFit ? NewUnit.of(game, priced.template(), quantity) : priced;
            return order(owner, unit, quantity);
        }
    }

    /** An upper operating margin followed by lower costs, subtracted in the same order as the estimate. */
    public record OperatingCeiling(double revenue, double standing, double otherCost, double freight,
                                  Double payrollShare) {
        public OperatingCeiling(double revenue, double standing, double otherCost, double freight) {
            this(revenue, standing, otherCost, freight, null);
        }

        /** Use the payroll share directly where every other running cost can only decrease earnings. */
        public static OperatingCeiling payrollOnly(double revenue, double standing, double payrollShare) {
            return new OperatingCeiling(revenue, standing, 0, 0, payrollShare);
        }

        private double lessRunningCosts(RecipeChanges.CrewRange running) {
            return RecipeChanges.CrewRange.point(revenue).minus(running)
                    .minus(RecipeChanges.CrewRange.point(standing))
                    .minus(RecipeChanges.CrewRange.point(otherCost))
                    .minus(RecipeChanges.CrewRange.point(freight)).high();
        }
    }

    private final class OpeningCrew implements NewUnit.OpeningQuote {
        private final Game game;
        private final NewUnit unit;
        private final long count;
        private long[] posts;
        private double perUnit;
        private StackCrew.Opening projection;
        private FleetEconomics economics;
        private final FleetPlan plan;
        private final OpeningOrder order;

        OpeningCrew(Game game, NewUnit unit, long count) {
            this(game, unit, count, null);
        }

        OpeningCrew(Game game, NewUnit unit, long count, FleetPlan plan) {
            this(game, unit, count, plan, null);
        }

        OpeningCrew(Game game, NewUnit unit, long count, FleetPlan plan, OpeningOrder order) {
            this.game = game;
            this.unit = unit;
            this.count = count;
            this.plan = plan;
            this.order = order;
        }

        double capitalPerUnit() {
            double capital = order == null ? game.quoteBuildWithPlan(plan).total + plan.landCost() : order.cashCost();
            return capital / count;
        }

        @Override public long[] crew() {
            if (posts == null) {
                FleetEconomics change = economics();
                posts = change == null ? projection().at(count) : change.crew();
                perUnit = wageBill(posts) / count;
            }
            return posts;
        }

        private StackCrew.Opening projection() {
            if (projection == null) projection = plan == null ? new StackCrew.Opening(game, unit) : plan.opening(unit);
            return projection;
        }

        @Override public double payrollPerUnit() {
            crew();
            return perUnit;
        }

        @Override public FleetEconomics economics() {
            if (economics == null) economics = plan == null ? projection().economics(count) : plan.economics(unit);
            return economics;
        }

        @Override public long count() {
            return count;
        }
    }

    /**
     * A sector's operating rate as a planning figure: what it is, unless the
     * sector has nothing running yet, in which case a plant that does not
     * exist runs at nameplate on paper.
     */
    public static double operatingRateOf(double rate) {
        return (Double.isFinite(rate) && rate > 0) ? Math.min(1, rate) : 1;
    }

    private java.util.function.ToDoubleFunction<NewUnit> licenceCost;
    private java.util.function.ToDoubleFunction<BuildingsTemplate> standingLicenceCost = t -> 0;
    private boolean nativeLicence;

    /** The city's typed opening royalty. */
    void useLicenceCosts() {
        nativeLicence = true;
        licenceCost = null;
    }

    /** A harness can supply its own rent, with no bound inferred from the native royalty. */
    public void setLicenceCost(java.util.function.ToDoubleFunction<NewUnit> cost) {
        nativeLicence = false;
        licenceCost = cost;
    }

    /** The corresponding royalty for an installed building's standing valuation. */
    public void setStandingLicenceCost(java.util.function.ToDoubleFunction<BuildingsTemplate> cost) {
        standingLicenceCost = cost == null ? t -> 0 : cost;
    }


    /** ...for one new building already resolved (QN1): its own posts, draw and water, and the rent LicenceFees.forNew() strikes on it. */
    private double runningCostOf(NewUnit t) {
        double fee = nativeLicence ? LicenceFees.forNew(newUnitGame, t)
                : licenceCost == null ? 0 : licenceCost.applyAsDouble(t);
        return runningCostOf(t, fee);
    }

    /** A sector's per-building operating bill at the selected count. */
    public double openingRunningCostPerUnit(NewUnit unit) {
        return runningCostOf(quotedOpeningUnit(newUnitGame, unit));
    }

    /** One building's share of capital at the selected count. */
    public double openingCapitalPerUnit(NewUnit unit) {
        if (unit.quote() instanceof OpeningCrew opening && opening.plan != null) return opening.capitalPerUnit();
        long count = unit.openingCount();
        return order(unit, count).cashCost() / count;
    }


    /** The same operating costs with the installed entry's standing royalty (R2c). */
    public double standingRunningCostOf(BuildingsTemplate t) {
        return runningCostOf(NewUnit.standing(t), standingWageBill(t), standingLicenceCost.applyAsDouble(t));
    }

    private double runningCostOf(NewUnit t, double fee) {
        return runningCostOf(t, wageBillFor(t), fee);
    }

    private double runningCostOf(NewUnit t, double payroll, double fee) {
        if (fee != 0) payroll += fee;
        double power = t.getElectricityConsumption() * economyManager.getPowerPriceFor(t.template());
        FleetEconomics.PowerChange change = projectedPower(t);
        if (change != null) {
            power = change.cost(coalPrice()) / t.openingCount();
        } else if (!t.proposed() && t.quote() == null && newUnitGame != null) {
            Sector owner = economyManager.getSectors().ownerOf(t.template());
            if (owner != null && owner.getSteamShare() > 0) {
                double raw = t.powerBought(), steam = owner.getSteamShare();
                power = EquipmentForms.gridDraw(raw, steam) * economyManager.getPowerPriceFor(t.template())
                        + EquipmentForms.steamCoal(raw, steam) * coalPrice();
            }
        }
        return payroll + power + t.getWaterConsumption() * economyManager.getPricePerWaterUnit();
    }

    private double coalPrice() { return Recipes.pricesOf(newUnitGame).good().applyAsDouble(Good.THERMAL_COAL); }

    private static FleetEconomics.PowerChange projectedPower(NewUnit unit) {
        if (unit.quote() instanceof OpeningCrew opening && opening.plan != null) return opening.plan.power(unit);
        if (unit.quote() instanceof SiteCrew site && site.economics() != null)
            return site.economics().openingPower(FleetPlan.ProjectedCity.EMPTY);
        return null;
    }

    /**
     * Cash price of a building, matching what Game charges: the builders'
     * price for the work - its labour at today's wages (0.7.19) - plus any
     * materials that have to be bought beyond the city's yard, at the
     * market price, with the builders' sales tax on both, plus the land.
     * What the owner pays up front and finances: the tax a business claims
     * back comes back as the work is billed, after the loan is written.
     * A highway's or a railway's cuts, viaducts and tunnels on the city's slopes (ET4) are among the builders'
     * work, taxed with it, as the quote has them (runWorksCost). A floating platform's, and its wells', deep-water works
     * (DW1) are too, at `deepFactor` times a jacket's price (1 and no works at a depth a jacket stands in). The work
     * and the works carry the builders' scarcity multiple (FC1), the mean over the order's buildings, each on the queue the
     * ones before it leave (BA1); the material and the ground do not.
     */
    private double totalCostOf(BuildingsTemplate t, long quantity, double deepFactor) {
        // The work's price carries the builders' scarcity multiple (FC1; BuildersShort), as the quote does, so a planner
        // sees what it will pay and backs off while the builders are short; the material and the ground do not. Each building
        // of the order is priced on the queue the ones before it leave (BA1; BuildersShort.meanPremium()), as the quote prices them.
        // ...on the equipment the order's buildings would come with (R1e; Game hands in Fitout.of()), as the quote prices it:
        // the template's own cash and points for the whole template, to the bit.
        Fitout fit = fitoutOf(t, quantity);
        // ...its work past the threshold at the share the order itself makes the foreign crews ask (REV-FC2), as the quote has it.
        double scarcity = buildingManager.orderPriceMultiplier(0, fit.points(), quantity, t);
        return totalCostOf(fit, quantity, deepFactor, scarcity);
    }

    private double totalCostOf(Fitout fit, long quantity, double deepFactor, double scarcity) {
        BuildingsTemplate t = fit.template();
        double cashEach = buildingManager.nonMaterialCost(fit);
        // A chosen carry-in is paid at the order, at its own delivered price and tax.
        double delivery = newUnitGame == null ? 0 : FleetPlan.openingDelivery(newUnitGame, fit, quantity, FleetPlan.ProjectedCity.EMPTY).total();
        double stock = buildingManager.getConstructionMaterials();
        double required = t.getConstructionMaterials() * (double) quantity;
        double shortfall = Math.max(required - stock, 0);
        double works = Game.isRun(t) ? runWorksCost.applyAsDouble(t, quantity) : 0;
        if (deepFactor > 1) works += deepWaterPrice.moneyBeforeTax(t, quantity, deepFactor);
        // (Summed in the order it always was, so a multiple of one is the old price to the last bit.)
        return economyManager.withBuildersTax(cashEach * quantity * scarcity
                        + shortfall * buildingManager.getConstructionMaterialPrice() + works * scarcity)
                + groundCostOf(t, quantity) + delivery;
    }

    record OrderTerms(double scarcity, Fitout fit) { }

    /** One quantity search observes the same builders and works until it returns. */
    final class OrderCosts {
        private final BuildingsTemplate template;
        private final double minimumPoints;
        private final BuildingManager.ForeignTerms foreign;
        private final double deepFactor;
        private final double output;
        private final boolean canWorkOvertime;

        OrderCosts(BuildingsTemplate template) {
            this.template = template;
            minimumPoints = EquipmentFit.choosesForOrder(newUnitGame, template)
                    ? Fitout.fromFitted(template, Set.of()).points() : fitoutOf(template, 1).points();
            foreign = buildingManager.foreignTerms();
            deepFactor = deepWaterFactorOf(template);
            output = orderWaitOutput == null ? 0 : orderWaitOutput.getAsDouble();
            BuildingsStacks site = buildingManager.getStack(template);
            canWorkOvertime = site != null && site.isCitysOwn()
                    && buildingManager.getControl().isRushed(ConstructionControl.keyOf(template));
        }

        double estimatedCost(long quantity) { return estimatedCost(quantity, terms(quantity)); }

        double estimatedCost(long quantity, OrderTerms terms) {
            return totalCostOf(terms.fit(), quantity, deepFactor, terms.scarcity());
        }

        OrderTerms terms(long quantity) {
            Fitout fit = fitoutOf(template, quantity);
            BuildingManager.OrderAbroad abroad = buildingManager.abroadOfOrder(foreign, fit.points(), quantity, template);
            double scarcity = buildingManager.orderPriceMultiplier(abroad, quantity);
            return new OrderTerms(scarcity, fit);
        }

        java.util.function.DoubleUnaryOperator carryByRate(long quantity, OrderTerms quote) {
            if (orderWaitOutput == null) return rate -> 1;
            double months = output <= 0 ? Double.MAX_VALUE : leadTime(template, quantity, output, quote.fit());
            return rate -> waitCarry(rate, months) * quote.scarcity();
        }

        /** Every ordinary crew together gives a minimum wait, unless a joined city site can run on overtime. */
        double waitCarryFloor(long quantity, long hi, double annualRate, boolean sharedSite) {
            if (orderWaitOutput == null) return 1;
            // The exact quote reads an endless wait when repairs leave no site output, even at a rush site.
            if (output <= 0) return waitCarry(annualRate, Double.MAX_VALUE);
            if (canWorkOvertime || !(minimumPoints > 0)) return 1;
            double wait = quantity * minimumPoints / output * (1 - 1e-12);
            if (sharedSite && !EquipmentFit.choosesForOrder(newUnitGame, template))
                wait = Math.max(wait, buildingManager.orderWaitFloor(template, quantity, hi, minimumPoints, output));
            return waitCarry(annualRate, wait);
        }
    }

    /**
     * The equipment a new building of a template would come with if ordered now (R1e; Fitout.of(), wired by Game): what the
     * quote prices and the site keeps, so what a business reckons is what it is charged. The whole template until handed in.
     */
    private java.util.function.BiFunction<BuildingsTemplate, Long, Fitout> fitout = (t, quantity) -> Fitout.whole(t);

    /** Hands in the fitout of a new building (Game: Fitout.of()); null clears it. */
    public void setFitout(java.util.function.BiFunction<BuildingsTemplate, Long, Fitout> fit) {
        this.fitout = fit == null ? (t, quantity) -> Fitout.whole(t) : fit;
    }

    private Fitout fitoutOf(BuildingsTemplate t, long quantity) {
        Fitout fit = fitout.apply(t, Math.max(1, quantity));
        return fit == null || fit.template() != t ? Fitout.whole(t) : fit;
    }

    /**
     * What the cuts, viaducts and tunnels of an order of a run would cost the builders' customer before the builders'
     * tax (ET4; Game.runWorksCost(), wired by Game): the Freight sector's investor sees what a rail line costs on the
     * hills. Nothing until handed in, as on a city of flat ground.
     */
    private java.util.function.ToDoubleBiFunction<BuildingsTemplate, Long> runWorksCost = (t, n) -> 0;

    /** Hands in the price of a run's works on the city's slopes (Game.runWorksCost()); null clears it. */
    public void setRunWorksCost(java.util.function.ToDoubleBiFunction<BuildingsTemplate, Long> price) {
        this.runWorksCost = price == null ? (t, n) -> 0 : price;
    }

    /**
     * The ground under an order, as Game.buildFor() charges it: the part its
     * sector's zone holds at the zone's price, the rest at the going price
     * (0.7.107, LandManager.priceFor(sqFt, sector)); with no zone, the going
     * price.
     */
    private double groundCostOf(BuildingsTemplate t, long quantity) {
        double[] z = zoneLand.isEmpty() ? null : zoneLand.get(t.getSector());
        if (z == null) return t.getLandSqFt() * quantity * landPricePerSqFt;
        double sqFt = t.getLandSqFt() * quantity;
        double inZone = Math.min(sqFt, Math.max(0, z[0]));
        return (sqFt - inZone) * landPricePerSqFt + inZone * (z[1] * landPricePerSqFt);
    }

    public double getCostOf(BuildingsTemplate t, long quantity) {
        return totalCostOf(t, quantity, deepWaterFactorOf(t));
    }

    /** With plain ground and no special works or variable builder premium, all three cost terms only grow. */
    boolean hasMonotoneOrderCost(BuildingsTemplate t) {
        return !EquipmentFit.choosesForOrder(newUnitGame, t) && !Game.isRun(t) && !t.isPlatform() && !t.isPlatformWell() && !buildingManager.foreignTradeOn()
                && !zoneLand.containsKey(t.getSector()) && t.getLandSqFt() >= 0 && landPricePerSqFt >= 0
                && buildingManager.nonMaterialCost(fitoutOf(t, 1)) >= 0 && economyManager.withBuildersTax(1) >= 0
                && t.getConstructionMaterials() >= 0 && buildingManager.getConstructionMaterialPrice() >= 0;
    }

    /** A lower bound on the cost per unit at this or any larger plain order. */
    double orderCostPerUnitFloor(BuildingsTemplate t, long n) {
        if (Game.isRun(t) || t.isPlatform() || t.isPlatformWell()) return Double.NaN;
        double work = EquipmentFit.choosesForOrder(newUnitGame, t)
                ? buildingManager.nonMaterialFloor(Fitout.fromFitted(t, Set.of())) : buildingManager.nonMaterialCost(fitoutOf(t, 1));
        double materialPrice = buildingManager.getConstructionMaterialPrice();
        double stock = buildingManager.getConstructionMaterials();
        double[] zone = zoneLand.get(t.getSector());
        double land = t.getLandSqFt() * landPricePerSqFt;
        if (zone != null) land *= Math.min(1, zone[1]);
        if (!(work >= 0 && materialPrice >= 0 && stock >= 0 && land >= 0 && economyManager.withBuildersTax(1) >= 0))
            return Double.NaN;
        // Builder scarcity only adds to the work. Yard stock is spread over at least n units.
        double material = Math.max(0, t.getConstructionMaterials() - stock / n) * materialPrice;
        return economyManager.withBuildersTax(work + material) + land;
    }

    /**
     * What the deep-water works of an order of `quantity` of a platform or its well cost the builders' customer before
     * the builders' tax at `factor` times a jacket's price (DW1; Game.deepWater(), wired by Game): the quote's own
     * arithmetic, so what a business reckons is what the quote charges.
     */
    @FunctionalInterface
    public interface DeepWaterPrice {
        double moneyBeforeTax(BuildingsTemplate t, long quantity, double factor);
    }

    private DeepWaterPrice deepWaterPrice = (t, n, f) -> 0;

    /** Hands in the price of a floating platform's deep-water works (Game.deepWater()); null clears it. */
    public void setDeepWaterPrice(DeepWaterPrice price) {
        this.deepWaterPrice = price == null ? (t, n, f) -> 0 : price;
    }

    /** How many times a jacket's price the next unit of an order of this costs at sea (DW1; sectors.Oil.deepWaterFactor()): 1 for every template but an Offshore Platform and its well, and for those in a sea a jacket stands in. */
    private double deepWaterFactorOf(BuildingsTemplate t) {
        if (t == null || !(t.isPlatform() || t.isPlatformWell())) return 1;
        Sectors sectors = economyManager.getSectors();
        ham.citybuildersim.sectors.Oil oil = sectors == null ? null : sectors.oil();
        return oil == null ? 1 : oil.deepWaterFactor(t);
    }

    /**
     * getCostOf() with the deep-water works priced at `deepFactor` times a jacket's price rather than at the depth of the
     * next unit (DW1): the Oil planner judges a platform and its wells together, on the field it would stand them in.
     * getCostOf() exactly at 1.
     */
    public double getCostOfAt(BuildingsTemplate t, long quantity, double deepFactor) {
        return totalCostOf(t, quantity, deepFactor);
    }

    /**
     * How many of this building the city's yard of construction materials
     * covers before getCostOf() buys the rest at the market - where its cost
     * turns steeper; Integer.MAX_VALUE for a building that needs none. For
     * the refusal's test at prime (Game, THE LARGEST SLICE, WITHOUT COUNTING
     * TO IT).
     */
    public int yardCovers(BuildingsTemplate t) {
        double per = t.getConstructionMaterials();
        if (!(per > 0)) return Integer.MAX_VALUE;
        double covered = Math.floor(Math.max(0, buildingManager.getConstructionMaterials()) / per);
        return (int) Math.min(Integer.MAX_VALUE, covered);
    }
}
