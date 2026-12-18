package ham.citybuildersim.sectors;

import ham.citybuildersim.BuildingType;
import ham.citybuildersim.BuildingsTemplate;
import ham.citybuildersim.BusinessInvestment;
import ham.citybuildersim.Formats;
import ham.citybuildersim.Game;
import ham.citybuildersim.Good;
import ham.citybuildersim.NewUnit;
import ham.citybuildersim.GoodsMarket;
import ham.citybuildersim.Markets;
import ham.citybuildersim.Sector;
import ham.citybuildersim.Trade;

import java.util.List;

/**
 * The luxury shops. THE FOURTEENTH SECTOR (2026-09-17, Jerus's call).
 *
 * Jerus: "lets add restuarants as well as luxury stores, these two will absorb
 * some spending as well." And, on how they should price: "supply v demand,
 * thats the most important thing."
 *
 * =========================================================================
 * WHY THIS EXISTS, WHICH IS A MEASUREMENT AND NOT A THEME
 * =========================================================================
 *
 * Until today a household in this game could buy exactly four things: food, a
 * home, a car, and the city's fees. Food is capped by APPETITE - Consumption
 * scales every basket by the lesser of what a household can afford and what it
 * can eat - and a home is one home. So a city whose ordinary unskilled couple
 * earns two hundred and sixty times what subsistence costs had nowhere to put
 * the other ninety-four per cent of its money.
 *
 * It saved it. Household net worth reached FIVE THOUSAND MONTHS of the city's
 * entire output and was still climbing at the end of every run. Three separate
 * attempts to fix that inside the consumption function - paying the foreign
 * coupon home, letting investment income into the plan, a wealth term in the
 * plan itself - moved it and did not stop it, because a drain cannot empty a
 * sealed pipe. The pipe is sealed here.
 *
 * =========================================================================
 * THE SCARCE THING IS THE SHOP, NOT THE WATCH
 * =========================================================================
 *
 * The world has no shortage of watches: LUXURIES is importable at a world
 * price and the city can have as many as it will pay for. What a city can be
 * short of is somewhere to buy one - a counter, a Tuesday, somebody to serve
 * you - and that is a thing a PLAYER BUILDS.
 *
 * So the margin is what gets struck, on the same rule GoodsMarket.strike()
 * uses and the second-hand car market before it: a floor, a ceiling, and a
 * position between them off demand against supply. Which closes the loop
 * Jerus asked for:
 *
 *     crowded shops -> the margin widens -> luxury retail is worth building
 *       -> the investor builds boutiques -> coverage rises -> the margin falls
 *
 * A city that will not build shops cannot spend its money, and will see
 * exactly why on the sector's own screen. That is the mechanic; the absorption
 * is what it is for.
 *
 * =========================================================================
 * AND IT IS AN IMPORT, DELIBERATELY
 * =========================================================================
 *
 * The money LEAVES rather than circulating. A rich city finally runs a
 * current-account deficit instead of the three-century surplus that four
 * addenda of `why-there-is-no-inflation.md` could not shift - and the hoard
 * falls rather than going round again. If a domestic maker ever appears, that
 * is import substitution, and it is something a player should have to earn.
 */
public class LuxuryRetail extends Sector {

    /* =====================================================================
       THE MARGIN, AND WHY IT IS A MULTIPLE RATHER THAN AN AMOUNT

       Both ends are SHARES OF WHAT THE SHOP PAID, which is the money-constant
       rule this project has found twenty-five instances of: a bound written in
       absolute money is not a bound, it is a bug waiting for a reform. A
       multiple of the landed cost moves with the landed cost and needs no
       seeding, and it is also the truer statement - a shop marks up, it does
       not add a fixed number of dollars to a watch.
       ===================================================================== */

    /**
     * What a shop charges over what the piece cost it when nobody would buy
     * at its price: the mark-up at a position of nothing, and the lowest the
     * margin can strike (0.7.19: the position is the buyers AT THE PRICE
     * CHARGED - see strikeMargin() - so this is where a shop sits that
     * nobody would pay even this for).
     */
    public static final double MARGIN_FLOOR = 1.25;

    /**
     * The upper price multiple, settling near 1.89 times landed cost at the
     * planner's TARGET_HEADROOM, against Census ARTS 2022 specialty stores'
     * 1.92 (48% gross margin; LQ2, docs/studies/luxury-budget.md section 4).
     *
     * Buyers at its price approach this bound as they outnumber counters
     * without limit. The gap between this and the floor is the player's signal:
     * a city short of shops watches its margin climb toward here and its
     * luxury sector turn profitable, which is what makes the investor build.
     * Since 0.7.19 it is approached only by buyers who would pay the margin
     * it charges, so a city has to be genuinely short of counters - not of
     * counters at a floor price nobody is charged - to see it.
     */
    public static final double MARGIN_CEILING = 2.5;

    /**
     * The share of the way, in logs, a shop's charged margin moves toward the
     * fixed point its buyers strike in a month: a sixth (0.7.43;
     * spec-inflation.md 2.7). The landed cost passes through at once; only
     * the margin is sticky, with no drift of its own - the landed price,
     * read at today's rate, already carries the currency and the world.
     */
    public static final double MARGIN_SPEED = 1.0 / 6;

    /* =====================================================================
       WHAT A POST SELLS (LX1, 2026-11-17)

       LS1 (docs/studies/spec-labour-share.md) read the shops' payroll at 2.2%
       of their value added, where BEA's other retail pays 41.7%, and found
       the gap in the sales per post: a Boutique covered 320 pieces of a
       $22,000 good a month with seven posts, so each post took 47 mean
       monthly wages of margin a month where BEA's take 2.4. On main after
       CU2 it was 0.5-1.7% and 54-185 wages (docs/queue/LX1-notes.md).

       LQ2 lowers the settled price multiple to the specialty stores': the
       margin a piece is 0.537 of LX1's, so coverage rises by 1.86 to keep
       payroll at BEA's 41.7% share. The Boutique covers 13 with 8 posts and
       the Department Store 149 with its 91 (buildings.json ids 69 and 70),
       about 1.6 pieces a post a month instead of LX1's 0.88.
       The buildings, floor and cost stay as before: 750 square feet and
       $148k a post, beside the Convenience Store's 1,000 and $88k. The
       piece's price is not touched:
       the trade accounts and the household basket read it.

       What it costs the city is posts: the households' luxury budget is
       spent at whatever margin the counters strike, so the workers it pays
       are the budget's share, and the old city grows to staff them.
       LuxuryRetailCheck holds the catalogue and a town's Boutiques to the
       band below.
       ===================================================================== */

    /** BEA's compensation of employees over value added for other retail (4A0), the mean of 2023-2025 (LS1's bea-compensation-share.csv): what a luxury shop's payroll is of its margin less power, water and upkeep, the share the two shops' posts over their coverage are struck to (LX1). */
    public static final double LABOUR_SHARE = .417;

    /** ...and how far either way of it a shop's payroll over its value added may read and still be on BEA's mark: a factor of two, what a piece's landed cost over the mean wage alone moves through one run (1.6 to 3.4 mean monthly wages on main's seed 0, LX1's notes), where the shops stood at 0.02-0.05 of it before LX1. */
    public static final double LABOUR_SHARE_FACTOR = 2;

    /** What one shop's counter is worth a month, before anybody has told it anything. */
    private double sellPrice;

    /** The margin the shops charge, carried month to month (0.7.43); NaN until the first strike, and on a save from before, which opens at the target. */
    private double chargedMargin = Double.NaN;

    /* =====================================================================
       WHAT A PIECE COSTS THE SHOP - AND THE SWING THAT READING THE WRONG
       PRICE MADE

       Round 1 of the bonds batch saw this sector's shelf go $375M, $150M,
       $375M, $150M, month after month; round 6 traced it (the project's
       the-firms-sell-bonds.md, section 4). It was not the order-up-to rule
       overshooting and it was not the design. It was this read.

       The shop used to take its cost as the wholesale market's LOCAL PRICE,
       read at the top of the month - which is the price the market struck at
       LAST month's clearing. LUXURIES has no maker in this city and no export
       floor (the world will not buy them back), so its band runs from zero to
       the import price. A clearing where the shop bid for something has a
       buyer and no maker, and strikes the ceiling: the import price, which is
       what the shop then pays. A clearing where the shop bid for NOTHING has
       nothing on either side, and GoodsMarket.strike() puts a market like that
       in "the middle" of its band - half the import price, a price at which
       not one piece changed hands and at which nobody could buy one.

       The shop read that half as its cost. Its ticket halved, the queue at
       the door doubled, the shelf emptied, it bid, the next clearing struck
       the import price, the ticket doubled, the queue halved, the shelf sat
       over three months of the smaller sales, it bid nothing - and the market
       was back in the middle. Measured on one city (seed 2, months
       1630-1648): cost 3.13 / 6.26 alternating, queue 24,680 / 12,357
       pieces, sold 6,505 / 3,940, cash $25M / nothing, and a cash-flow
       default every other month. No other sector's shelf alternated.

       SO THE COST IS WHAT A PIECE COSTS TO BRING IN THIS MONTH: the local
       price when somebody in the city is offering luxuries - that is the price
       a maker would sell at - and the import price when nobody is, because
       then abroad is the only place a piece comes from. It is the same figure
       the old read gave in every month the shop had bid, and it moves with the
       currency, since importPrice() is the world price at today's rate.
       ===================================================================== */

    /**
     * What one piece costs the shop to bring in: the local price when the city
     * has luxuries on offer, the import price when it has none.
     */
    public static double landedCost(GoodsMarket wholesale) {
        double landed = wholesale.landedPrice();
        if (!(landed > 0)) landed = Good.LUXURIES.worldImportPrice();
        return landed;
    }

    /** The month's reading, for the screen and the harness. */
    private double rMargin = MARGIN_FLOOR, rTargetMargin = MARGIN_FLOOR, rWanted, rServed, rCoverage, rLanded;

    public LuxuryRetail() {
        super("Luxury Retail", "Luxury Retail", BuildingType.LUXURY);
        makes(Good.LUXURY_TRADE);
        uses(Good.LUXURIES);

        /*
         * THREE MONTHS ON THE SHELF, like the vehicles and for the same
         * reason: a watch sits in a case until somebody buys it. A shop that
         * had to import within the month would be a shop that ran out every
         * time the city got richer.
         */
        pantry(Good.LUXURIES, 3);

        blurb("Buys luxuries from the world and sells them over a counter. Makes "
                + "nothing: what it has is somewhere to shop, which is the only "
                + "thing a city short of watches is actually short of.");
    }

    /* ===================================================================
       THE SALE
       =================================================================== */

    /** People the shops can serve a month, off their buildings. */
    public long coverage() {
        return buildings == null ? 0
                : Math.round(buildings.totalBySector(key(), b -> b.getCoverage()));
    }

    /**
     * ...and the people the shops on site will serve once they open (BA1, 2026-11-02): plan()
     * counted the counters standing only while a sector could have one order on site; with no
     * cap on orders it would order the same queue again every month until the first shop
     * opened (BusinessInvestment.planMaker(): WHAT IS ALREADY COMING COUNTS AS SUPPLY).
     * coverage() itself stays what stands, as the screens read it.
     */
    public long coverageOnSite() {
        return buildings == null ? 0
                : Math.round(buildings.underConstructionBySector(key(), b -> b.getCoverage()));
    }

    /** The margin charged this month: a sixth of the way from last month's to the fixed point, in logs (0.7.43). */
    public double getMargin()    { return rMargin; }
    /** The fixed point the buyers struck this month (strikeMargin()), which the charged margin chases. */
    public double getTargetMargin() { return rTargetMargin; }
    public double getWanted()    { return rWanted; }
    public double getServed()    { return rServed; }
    public double getCoverage()  { return rCoverage; }
    public double getLanded()    { return rLanded; }
    public double getSellPrice() { return sellPrice; }

    /*
     * THE MARKUP READS THE CUSTOMERS ACTUALLY SERVED (0.7.19). Jerus, on
     * "Luxury Retail's markup: what should it answer to?": "The markup reads
     * the shoppers who buy at the price actually charged, not a queue
     * counted at the lowest price."
     *
     * WHAT IT REPLACED. The position was struck on the pieces the households
     * would take at MARGIN_FLOOR - a price nobody is ever charged - against
     * the counters. In Jerus's city that queue was 179,854 against 174,400
     * counters, so the margin sat at 2.646; at 2.646 only 50,692 were served,
     * and the planner's "counters ahead of customers" read the same floor
     * queue. The signal was measured at one price and the shop charged
     * another, so it neither closed nor widened, and the sector earned $25.8B
     * a year, 2.5 times any other (the trace's Q6).
     *
     * THE RULE NOW. The same form, the same two constants: margin = FLOOR +
     * (CEILING - FLOOR) x wanted / (wanted + counters). What changed is what
     * "wanted" is: the pieces the households would buy AT THE MARGIN IT
     * STRIKES - the shoppers who buy at the price actually charged, before
     * the counters, the staff and the shelf cap how many of them are served
     * (serve()). A dearer margin loses buyers, so the rule is a fixed point:
     * one margin at which the buyers it leaves put it exactly there. The
     * right-hand side falls as the margin rises and the left rises, so there
     * is exactly one, and strikeMargin() finds it by bisection on the
     * households' own demand (HouseholdBalance.luxuriesWanted()), the curve
     * the counter already sells on. It is the equilibrium the two-pass shape
     * approximated with a floor reading. Since 0.7.43 it is the TARGET: the
     * margin charged moves MARGIN_SPEED of the way to it a month.
     *
     * WHY THE BUYERS AT THE PRICE, AND NOT THE PIECES SERVED. Served is
     * capped by the counters (serve()), so a position on served against the
     * counters could never pass a half, and a planner test on it - "more
     * served than there are counters" - could never fire: no boutique would
     * ever be built again. The buyers at the charged price are the ones a
     * counter would serve if it were there, which is what both the margin
     * and the planner are asking about.
     */

    /** Bisection steps for the margin's fixed point: the floor-to-ceiling span / 2^60 is far below a cent's grain on any landed cost. */
    private static final int MARGIN_STEPS = 60;

    /**
     * Strikes the margin against the buyers at the price it charges and
     * returns what a piece will cost this month. Nothing is sold yet.
     *
     * @param buyersAt pieces the households would buy at a given price a
     *                 piece - HouseholdBalance.luxuriesWanted(), before any cap
     */
    public double strikeMargin(Markets markets, java.util.function.DoubleUnaryOperator buyersAt) {
        long cover = coverage();
        rCoverage = cover;

        double landed = landedCost(markets.get(Good.LUXURIES));
        rLanded = landed;

        /*
         * THE POSITION, ON GoodsMarket.strike()'s OWN TERMS, at the price the
         * margin charges. Nobody who would pay it is a shop at its floor; a
         * queue round the block at that price is a shop near its ceiling; and
         * with no shops at all anyone who would pay is a queue with no door,
         * the ceiling, and no one is served.
         */
        double lo = MARGIN_FLOOR, hi = MARGIN_CEILING;
        if (excess(buyersAt, landed, cover, lo) >= 0) {
            hi = lo;
        } else if (excess(buyersAt, landed, cover, hi) <= 0) {
            lo = hi;
        } else {
            for (int i = 0; i < MARGIN_STEPS; i++) {
                double mid = (lo + hi) / 2;
                if (excess(buyersAt, landed, cover, mid) >= 0) hi = mid; else lo = mid;
            }
        }
        rTargetMargin = hi;
        /*
         * ...AND THE COUNTER CHASES IT (0.7.43): MARGIN_SPEED of the way a
         * month, in logs. Until 0.7.43 the margin charged WAS the fixed point.
         * The buyers counted are the ones at the margin actually charged. The
         * first strike - and a save from before - opens at the fixed point.
         */
        chargedMargin = Double.isNaN(chargedMargin) ? rTargetMargin
                : Math.max(MARGIN_FLOOR, Math.min(MARGIN_CEILING,
                        Retail.stickyPrice(chargedMargin, rTargetMargin, 0, MARGIN_SPEED)));
        rMargin = chargedMargin;
        sellPrice = landed * rMargin;
        rWanted = Math.max(0, buyersAt.applyAsDouble(sellPrice));

        rServed = 0;
        return sellPrice;
    }

    /** The rule's gap at a margin: the margin less what the buyers at its price would strike. Rises with the margin. */
    private static double excess(java.util.function.DoubleUnaryOperator buyersAt, double landed, long cover, double margin) {
        double buyers = Math.max(0, buyersAt.applyAsDouble(landed * margin));
        double position = buyers + cover <= 0 ? 0 : buyers / (buyers + cover);
        return margin - (MARGIN_FLOOR + (MARGIN_CEILING - MARGIN_FLOOR) * position);
    }

    /**
     * ...and sells what the counter and the shelf can actually get through.
     *
     * THE THREE CAPS, and each is a different thing a city can be short of:
     * customers the shops can serve at all, the share of them the shops can
     * get to with the power and the streets and the staff they have, and
     * pieces actually in stock.
     *
     * @return pieces sold
     */
    public double serve(Markets markets, double pieces) {
        long cover = coverage();
        double servable = Math.min(Math.max(0, pieces), cover) * getOperatingRate();
        double onShelf = getPantry(Good.LUXURIES);
        // Whole pieces: a quantity crossing from the money world into the
        // physical one crosses at a grain coarser than the dust. See the note
        // above HouseholdBalance.wantOf().
        double sold = Math.floor(Math.min(servable, onShelf));
        rServed = sold;
        noteShelfShort(Math.floor(servable) - sold, sellPrice);
        if (sold <= 0) return 0;

        Trade t = markets.get(Good.LUXURY_TRADE)
                .record(key(), Trade.HOUSEHOLDS, sold, sellPrice);
        bookSale(t);
        usePantry(Good.LUXURIES, sold);
        return sold;
    }

    /** What the shops hold, in pieces. */
    public double onShelf() { return getPantry(Good.LUXURIES); }

    /**
     * What to restock against, the month-one fallback included.
     *
     * THE SECOND BOOTSTRAP DEADLOCK, and it cost a whole run to find. The
     * pantry restocks against what was USED, and a shop that has never sold
     * anything has used nothing - so it ordered nothing, so it had nothing to
     * sell, so it used nothing. The boutiques went up, sat empty, earned zero
     * against the debt that built them, and the sector defaulted twenty-five
     * times into a hundred-and-twenty-nine-month borrowing ban while four and
     * a half million customers stood outside.
     *
     * So a shop with no sales to go on stocks for every customer it could
     * serve, which is exactly what Retail.recentUse() does and for exactly
     * this reason. The first month is a guess; every month after is a fact.
     */
    @Override
    protected double recentUse(Good g) {
        if (g != Good.LUXURIES) return super.recentUse(g);
        return rServed > 0 ? rServed : coverage();
    }

    /* ===================================================================
       PLANNING - the queue at a door that is not there
       =================================================================== */

    /**
     * Builds against the customers who came AT ITS PRICE, not against a sales
     * record (0.7.19: the buyers at the margin it struck - see strikeMargin() -
     * where it read the queue at the floor price until then).
     *
     * WHY THE DEFAULT COULD NOT WORK, and it was measured before this was
     * written. `planMaker()` scores a sector on what it has been selling, and
     * a sector with no shops has been selling nothing: over four thousand
     * months the city's households came for four and a half MILLION pieces,
     * the margin sat pinned at its 4.00x ceiling every single month for three
     * centuries, and not one boutique was ever built. The price signal was
     * screaming and the thing that was supposed to hear it was deaf, because
     * it was listening for a sales trend that could not exist until somebody
     * went first.
     *
     * THE SIGNAL IS THE QUEUE. `rWanted` is measured whether or not there is
     * anywhere to spend it - the households who would pay the margin the
     * shops struck (strikeMargin()), before the counters cap them - so it is
     * exactly the demand a shop that does not exist yet would serve at the
     * price it would charge. Retail's plan() does the same thing against
     * population; this does it against money that turned up and found the
     * door locked.
     */
    @Override
    public BusinessInvestment.Decision plan(BusinessInvestment plans, Game game) {

        String sector = key();

        // The counters standing and on site (BA1, 2026-11-02; coverageOnSite()).
        long cover = coverage() + coverageOnSite();
        double queue = rWanted;
        if (queue <= cover * (1 + BusinessInvestment.TARGET_HEADROOM)) {
            return BusinessInvestment.Decision.no(sector, "counters ahead of customers");
        }
        if (!(sellPrice > rLanded)) {
            return BusinessInvestment.Decision.no(sector, "no margin in it");
        }

        Staffing staffingHold = null;
        BuildingsTemplate best = null;
        double bestScore = 0;
        int bestQuantity = 0;
        for (BuildingsTemplate t : buildings.getTemplatesBySector(sector)) {
            if (t.getCoverage() <= 0) continue;
            /*
             * WHAT A COUNTER EARNS IS THE MARGIN, not the ticket - a shop that
             * sells a nine-dollar watch for twelve has made three dollars and
             * owes the world nine. Scoring on the ticket would value a
             * boutique at four times what it is worth and build four times too
             * many of them.
             */
            int wanted = plans.orderSize(queue - cover, t.getCoverage(), t);
            int staffed = staffableCount(t, wanted);
            if (staffed == 0) {
                Staffing one = staffing(t, 1);
                if (wanted > 0 || !one.passes()) {
                    staffingHold = Staffing.held(staffingHold, one);
                    continue;
                }
            }
            BusinessInvestment.OpeningOrder order = plans.order(this, t, Math.max(1, staffed));
            double cost = order.cashCost();
            if (cost <= 0) continue;
            double score = order.profit() / cost;
            if (score > bestScore) {
                bestScore = score;
                best = t;
                bestQuantity = staffed;
            }
        }
        if (best == null) {
            if (staffingHold != null) {
                return BusinessInvestment.Decision.unstaffed(sector, staffingHold, staffingHold.why());
            }
            return BusinessInvestment.Decision.no(sector, "nothing worth building");
        }

        if (bestQuantity <= 0) return BusinessInvestment.Decision.noLand(sector, plans.landReason(best));
        return staffedOrder(new BusinessInvestment.Decision(sector, best, bestQuantity,
                String.format("%,.0f customers came against %,d the shops can serve", queue, cover),
                true));
    }

    /**
     * What one more counter would earn a month.
     *
     * THE SECTOR HAS TO VALUE ITS OWN, because the generic estimate reads a
     * maker's sales and this sector has never sold anything until the first
     * shop opens - which is the bootstrap every new sector in this game has
     * hit. It is not enough for plan() to WANT a boutique: consider() checks
     * that the build services its own debt, and it asks this method how much
     * the building earns. Answer nothing and a sector with four and a half
     * million customers at the door never borrows a penny.
     *
     * THE MARGIN, NOT THE TICKET, and net of what it costs to run. A shop that
     * sells a nine-dollar watch for twelve has made three dollars, owes the
     * world nine, and still has to pay its staff and its lights.
     *
     * ...for one new building already resolved (QN1; NewUnit): its own posts, draw and water in what it costs to run.
     */
    @Override
    protected double openingProfit(NewUnit u, BusinessInvestment plans, BusinessInvestment.OpeningOrder order) {
        long n = order.count();
        BuildingsTemplate t = u == null ? null : u.template();
        if (t == null || t.getCoverage() <= 0) return 0;
        double landed = rLanded > 0 ? rLanded : Good.LUXURIES.worldImportPrice();
        double price = sellPrice > 0 ? sellPrice : landed * MARGIN_FLOOR;
        // Only the customers the counter would actually see: a boutique in a
        // city with a hundred spare counters sells nothing.
        double served = Math.min(n * (double) t.getCoverage(), Math.max(0, rWanted - coverage() - coverageOnSite()));
        if (served <= 0) served = t.getCoverage() * .5;
        return served * (price - landed) - order.runningCosts();
    }

    /* ===================================================================
       THE SCREEN
       =================================================================== */

    /** Its formal statements' format (0.7.74, spec-sector-statements 4.6): a merchant, whose middle line is its gross margin. */
    @Override
    public ham.citybuildersim.SectorStatements.Format statementFormat() { return ham.citybuildersim.SectorStatements.Format.MERCHANTS; }

    @Override
    public boolean hasPlantBlock() { return false; }

    @Override
    public List<Line> ownLines(Game game) {
        List<Line> lines = new java.util.ArrayList<>();
        Formats f = Formats.INSTANCE;

        lines.add(Line.head("THE COUNTER"));
        lines.add(Line.of("People the shops can serve", f.count(rCoverage)));
        lines.add(Line.of("...who would buy at the price charged", f.count(rWanted),
                rWanted > rCoverage ? Line.Tone.WARN : Line.Tone.GOOD));
        lines.add(Line.of("...and who was served", f.count(rServed)));
        if (rWanted > rCoverage + .5) {
            lines.add(Line.note(f.count(rWanted - rCoverage)
                    + " customers a month want a shop that is not there. Every one of"
                    + " them is money the city cannot spend."));
        }

        lines.add(Line.head("THE MARGIN, STRUCK AGAINST THE BUYERS AT ITS PRICE"));
        lines.add(Line.of("What a piece cost the shop", f.amount(rLanded)));
        lines.add(Line.of("...and what it sold for", f.amount(sellPrice)));
        lines.add(Line.of("The mark-up", String.format("%.2fx", rMargin),
                rMargin > (MARGIN_FLOOR + MARGIN_CEILING) / 2 ? Line.Tone.WARN : Line.Tone.GOOD));
        lines.add(Line.note(String.format(
                "A quiet shop charges %.2fx what it paid and a crowded one up to %.2fx,"
                + " counting only the shoppers who would pay the mark-up it charges."
                + " Build shops and the mark-up falls; leave them unbuilt and it climbs"
                + " until somebody else builds them.", MARGIN_FLOOR, MARGIN_CEILING)));

        lines.add(Line.head("THE SHELF"));
        lines.add(Line.of("Pieces in stock", f.count(onShelf())));
        return lines;
    }
    /* ===================================================================
       SAVE, RESET (0.7.43)
       =================================================================== */

    /** The charged margin, which next month's strike moves from; not written while it is NaN (a fresh sector), since a save carries no NaN. */
    @Override
    protected void saveExtras(java.util.Map<String, Double> extras) {
        if (!Double.isNaN(chargedMargin)) extras.put("chargedMargin", chargedMargin);
        extras.put("targetMargin", rTargetMargin);
    }

    /** A save from before 0.7.43 has none, and the first strike opens at its fixed point. */
    @Override
    protected void restoreExtras(java.util.Map<String, Double> extras) {
        chargedMargin = extras.getOrDefault("chargedMargin", Double.NaN);
        // ...and the month's two readings, for the screen between presses.
        if (!Double.isNaN(chargedMargin)) rMargin = chargedMargin;
        rTargetMargin = extras.getOrDefault("targetMargin", rMargin);
    }

    @Override
    protected void resetExtras() {
        chargedMargin = Double.NaN;
        rMargin = rTargetMargin = MARGIN_FLOOR;
    }

    @Override
    protected void redenominateExtras(double scale) {
        rLanded *= scale;
        sellPrice *= scale;
    }
}
