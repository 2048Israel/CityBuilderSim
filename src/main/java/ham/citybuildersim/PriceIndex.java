package ham.citybuildersim;

/**
 * What a month costs a household, against what it cost at founding.
 *
 * WHY THIS EXISTS. LabourMarket.updateCostOfLiving() was being handed the
 * EXCHANGE RATE as a stand-in for a price index - a placeholder written in
 * phase 2 and flagged as one, on the reasoning that the world's own prices do
 * not move so the rate is the only thing changing what an import costs. That
 * was true while imports were the only price in the game that moved. It stopped
 * being true the moment the shelf price became cost-plus, and it was never true
 * of rent, which follows the unskilled wage and therefore follows wages
 * chasing... the exchange rate. A loop with a placeholder in it.
 *
 * A REAL INDEX IS A FIXED BASKET, PRICED REPEATEDLY. That is the whole idea and
 * it is the part people get wrong: you do not re-weight as spending shifts,
 * because then a household that switched to cheaper food would show no
 * inflation while eating worse. The basket is fixed - after SETTLING_MONTHS
 * of real shopping, not at founding (see there) - and priced every month
 * afterwards, for REBASE_MONTHS; then it is struck again on what the city
 * spends by then and CHAINED to the old one, so the level runs on unbroken
 * (0.7.43; for good until then - see THE BASKET IS CHAINED below).
 *
 * THE BASKET IS MEASURED, NOT INVENTED. The weights come from what this game's
 * households actually spent - over the trailing twelve months since 0.7.43,
 * in the base month alone until then - rather than from a constant somebody
 * picked. A city whose families spend two thirds of their money on food has
 * a food-weighted index, and it should, because that is whose cost of living
 * this is.
 *
 * @author Jerus
 */
public class PriceIndex {

    /** Months of index kept, so a year-on-year rate can be struck. */
    public static final int WINDOW = 13;

    /** Below this founding price or expenditure, a component has no usable observation. */
    public static final double MIN_BASE = 1e-9;

    /** The minimum usable index or ratio. */
    private static final double MIN_RATIO = 1e-9;
    private double minMoney = MIN_BASE;

    void seedMoneyTolerance(double unit) {
        minMoney = MIN_BASE / unit;
    }

    private double componentFloor(int component) {
        return component == SERVICES ? MIN_RATIO : minMoney;
    }

    /**
     * Months of real shopping before the basket is fixed.
     *
     * A CPI's base period has to be a period the city actually lived through
     * normally, and a city three months old is not that. Based too early the
     * weights came out 4% food and 96% rent - because a founding city has
     * hundreds of homes paying rent and a handful of customers - and a basket
     * that is 96% rent is a basket that does not notice food.
     *
     * That is not a cosmetic error. The shelf price went from 0.30 to 0.54 in
     * the run that produced those weights and the index recorded 0.0%
     * inflation, so wages never chased anything, so nothing in the domestic
     * economy absorbed the cost of imports - and the whole adjustment fell on
     * the currency, which ran to its 4.0 ceiling and stayed there. A mis-based
     * index does not make the numbers slightly wrong; it makes a different
     * economy.
     */
    public static final int SETTLING_MONTHS = 24;

    /* ======================================================================
       WHAT IS IN THE BASKET (0.7.43; the project's spec-inflation.md 2.8)

       Groceries and rent until 0.7.43: two prices, and neither of them read
       anybody's money, while the two that did - a meal out and a piece over
       a luxury counter - were not in the index at all. Nine components now,
       each priced every month against its price at the link:

           index = link x sum over k of weight_k x price_k / base_k

       the shelf price, the average rent actually paid, a meal
       (Restaurants.getSellPrice()), a luxury piece (LuxuryRetail
       .getSellPrice()), the services a household is billed for - a fee
       index of its own over the clinic's fee for a general visit, the
       tuition for a seat, the fare for a ride and the bank's account fee,
       each weighted by its share of what the households paid in fees. A
       component with no price this month holds its last one. New cars use the
       actual seller bill per car; petrol uses tax-inclusive pump/queue prices
       compared at the preceding observed channel litres. Lamp oil and home coal
       use their separate actual tax-inclusive bills per litre and tonne.
       These are saved flows; no mixed-unit home-fuel average is used.

       THE WEIGHTS are the trailing twelve months of actual household
       expenditure, including the full seller value of financed new cars and
       petrol once, separately from groceries. No luxury share is truncated.
       Source: U.S. Bureau of Labor Statistics, CPI calculation, expenditure
       reference weights: https://www.bls.gov/opub/hom/cpi/calculation.htm
       BLS public-domain material, credited here (https://www.bls.gov/bls/linksite.htm).
       This expenditure principle supplies no numerical target or link cadence:
       the city's existing REBASE_MONTHS and fixed quantities remain in force.
       ====================================================================== */

    /** The components, in the order every array here keeps them. */
    public static final int GROCERIES = 0, RENT = 1, MEALS = 2, LUXURY = 3, SERVICES = 4, NEW_CARS = 5, PETROL = 6, LAMP_OIL = 7, HOME_COAL = 8;

    /** How many there are. */
    public static final int COMPONENTS = 9;

    /** Their names, for the year book and the screens. */
    public static final String[] COMPONENT_NAMES = { "groceries", "rent", "meals", "luxury", "services", "new cars", "petrol", "lamp oil", "home coal" };

    /** The fee lines inside SERVICES, in the order the fee arrays here keep them. */
    public static final int HEALTH_FEE = 0, TUITION = 1, FARE = 2, ACCOUNT_FEE = 3;

    /** How many there are. */
    public static final int FEE_LINES = 4;

    /** Months of spending a basket's weights are struck on: the trailing year. A one-month rebase was measured to give food a weight of nothing in a crash month. */
    public static final int WEIGHT_MONTHS = 12;

    /** Months between one basket and the next: ten years. */
    public static final int REBASE_MONTHS = 120;

    /** Historical display API only; no expenditure cap is applied. Retained for existing screen callers. */
    @Deprecated
    public static final double LUXURY_WEIGHT_CAP = .15;

    private int shoppingMonths;

    /** The two-component basket a save from before 0.7.43 carried: read once, to strike the level the first chain-link starts from. */
    private double baseFood, baseRent;
    private double foodWeight = .5, rentWeight = .5;
    private boolean based;

    /** Each component's price at the link, its weight, its last price seen, and its price over its base this month. */
    private final double[] base = new double[COMPONENTS];
    private final double[] weight = new double[COMPONENTS];
    private final double[] last = new double[COMPONENTS];
    private final double[] relative = { 1, 1, 1, 1, 1, 1, 1, 1, 1 };

    /** The level the basket was linked at - 1 for a city's first - and the month it was. */
    private double link = 1;
    private int linkedAt;

    /** True on a save from before 0.7.43 until its first month links the basket. Saved as the marker's absence. */
    private boolean linkPending;

    /**
     * Each component's own level at the link, chained (0.7.45): what its
     * relative is multiplied by to give its price against founding, unbroken
     * across every link (getComponentLevel()). Bookkeeping for City History's
     * lines - nothing in the index reads it.
     */
    private final double[] componentLink = { 1, 1, 1, 1, 1, 1, 1, 1, 1 };

    /**
     * The most of the basket rent may be in the level the currency's parity is
     * struck from: a third, about its share in real consumer price indexes
     * (Jerus, 2026-10-21, XR1, "Basket, rent capped"). Rent is what no border
     * arbitrages, and in a city's own basket it ran 41% to 80% of the weight
     * (docs/studies/spec-exchange-rates.md, section 3.2); the other four
     * parts are scaled up to fill the rest. The index itself keeps the basket
     * as the households spend it.
     */
    public static final double RENT_CAP = 1 / 3.0;

    /**
     * The level the capped basket was linked at (XR1): the capped level on
     * the basket just left at this month's prices, or the index's own level
     * at the first basing and on a link pending, so the capped level runs on
     * unbroken across every rebasing as the index does. Saved, after
     * componentLink.
     */
    private double parityLink = 1;

    /* ----- THE CORE THE RATE RULE READS (ASH2, 2026-11-28) -----

       Jerus's Ashbourne findings 14 and 14b: a world food shock took the
       year's inflation to 14.7%, and the rule, reading it, set 22.4% while
       the last month ran at 7.1% a year; unemployment reached 16%. A central
       bank looks through a shock to food and fuel and answers what it does
       to the rest (Mishkin 2007: core is "a better guide to where headline
       inflation itself is heading"; Bernanke, Gertler and Watson 1997: the
       answer to an oil shock caused much of its recession). So the index
       keeps a second level beside its own, as it keeps the capped one: the
       basket less food (groceries, meals), energy (petrol, lamp oil, home
       coal) and the city's own fees (services, the dials the city sets:
       "inside the loop", HG1) - the Czech National Bank's core, less food,
       fuels and administered prices. Rent, luxury and new cars are in it,
       weighed as the basket weighs them, priced from the same relatives,
       linked at every rebasing where the core on the old basket stands, so
       it runs on unbroken. A basket with nothing in the core moves the core
       as the whole basket moves. Saved, after the relatives; the year of it
       the rule reads is its own ring, and a save from before it reads the
       headline until it has a year (ruleInflation()). */

    /** The level the core was linked at: the core on the basket just left at this month's prices, or the index's level at the first basing and on a link pending. */
    private double coreLink = 1;
    /** The core this month, and a ring of its last WINDOW readings, as history keeps the index's; how many it has taken. */
    private double coreIndex = 1;
    private final double[] coreHistory = new double[WINDOW];
    private int coreSeen;

    /** Whether a component is out of the core the rate rule reads (ASH2): food (groceries, meals), energy (petrol, lamp oil, home coal) and the city's own fees (services). */
    public static boolean outOfCore(int component) {
        return component == GROCERIES || component == MEALS || component == PETROL || component == LAMP_OIL
                || component == HOME_COAL || component == SERVICES;
    }

    /** Each fee line's price at the link, its share of the fees then, and its last price seen. */
    private final double[] feeBase = new double[FEE_LINES];
    private final double[] feeShare = new double[FEE_LINES];
    private final double[] feeLast = new double[FEE_LINES];

    /** The trailing year of what the households spent on each component, and on each fee line, as rings; how many months they hold. */
    private final double[][] spendRing = new double[WEIGHT_MONTHS][COMPONENTS];
    private final double[][] feeRing = new double[WEIGHT_MONTHS][FEE_LINES];
    private int ringMonths;

    private double index = 1.0;
    private final double[] history = new double[WINDOW];
    private int monthsSeen;

    /* ======================================================================
       THE HIGH AND LOW WATER MARKS

       Jerus, 2026-09-14, after the price index turned out to be reported
       nowhere except at month four thousand: "something as well that stores
       the highest price index and lowest".

       WHY A CITY NEEDS THEM. Every price figure this project has ever quoted
       is the level on the last month of the run, and the level does not sit
       still: measured across sixteen seeds, cities that FINISH between 0.84
       and 1.26 times founding prices peak at a median of 1.62 and as high as
       3.78 on the way, and one seed swung +298% inside ten years. A seed that
       ends at 0.98 spent a century near 2.0 and nothing anywhere said so.

       An endpoint is one sample of a path that swings sixty percent. These two
       numbers are the path's shape in the only two readings that survive not
       having been there - and they are the cheapest possible instrument, being
       two comparisons a month.

       CARRIED, because they are a record and not a derivation. Nothing in the
       state a month ended in can reconstruct what the level was in month 2,950.
       See claude/the-cities-that-empty-out.md.
       ====================================================================== */

    private double peak = 1.0, trough = 1.0;
    private int peakMonth, troughMonth;

    /**
     * Prices the basket for the month: groceries and rent alone, the two
     * components the index had until 0.7.43 - meals, luxury and services
     * unpriced and unspent on. For a caller with nothing else to say.
     *
     * @param shelfPrice what a unit costs in the shops
     * @param rentPrice  what a home costs to rent
     * @param foodSpend  what households spent on food this month
     * @param rentSpend  what they paid in rent
     * @param month      the city's month, so the marks can say WHEN
     */
    public void takeMonth(double shelfPrice, double rentPrice,
                          double foodSpend, double rentSpend, int month) {
        takeMonth(new double[] { shelfPrice, rentPrice, 0, 0, 0, 0, 0, 0, 0 },
                new double[] { foodSpend, rentSpend, 0, 0, 0, 0, 0, 0, 0 },
                new double[FEE_LINES], new double[FEE_LINES], month);
    }

    /**
     * Prices the basket for the month.
     *
     * @param prices    each component's price this month, in COMPONENTS order;
     *                  SERVICES is not read - its price is the fee index
     *                  struck here from `fees`
     * @param spends    what the households spent on each this month; SERVICES
     *                  is not read - it is the sum of `feeSpends`
     * @param fees      each fee line's price this month, in FEE_LINES order
     * @param feeSpends what the households paid on each fee line this month
     * @param month     the city's month, so the marks can say WHEN
     */
    public void takeMonth(double[] prices, double[] spends, double[] fees, double[] feeSpends, int month) {

        double shelfPrice = prices[GROCERIES], rentPrice = prices[RENT];
        // A month with no rent priced is no month (a city with no homes); one with no shelf price is still priced,
        // on what the city does buy (HG1: a town with no shop based nothing for 79 months).
        if (rentPrice <= minMoney) return;

        // The month's prices, each held at its last where it has none.
        for (int k = 0; k < COMPONENTS; k++) {
            if (k != SERVICES && prices[k] > minMoney && Double.isFinite(prices[k])) last[k] = prices[k];
        }
        for (int j = 0; j < FEE_LINES; j++) {
            if (fees[j] > minMoney && Double.isFinite(fees[j])) feeLast[j] = fees[j];
        }
        // ...and the month's spending, into the trailing year.
        double[] spent = spendRing[ringMonths % WEIGHT_MONTHS];
        double[] feesSpent = feeRing[ringMonths % WEIGHT_MONTHS];
        double services = 0;
        for (int j = 0; j < FEE_LINES; j++) {
            feesSpent[j] = Math.max(0, feeSpends[j]);
            services += feesSpent[j];
        }
        for (int k = 0; k < COMPONENTS; k++) spent[k] = k == SERVICES ? services : Math.max(0, spends[k]);
        ringMonths++;

        if (!based) {
            /*
             * THE MONTH THE BASKET IS FIXED. Not month one - a city one month
             * old has no households, no rent and no sales, and basing an index
             * on that would divide the whole game by a rounding error. The
             * base is the SETTLING_MONTHS-th month with real spending in it
             * (see there; it was the first until the settling went in), and
             * everything afterwards is measured against what a family paid
             * then.
             */
            /*
             * BOTH HALVES, NOT EITHER. Requiring only a non-zero total based
             * the basket on the first month with rent in it - which is before
             * the first month with SALES in it - and produced a basket of 0%
             * food and 100% rent.
             *
             * That is not merely a bad weighting, it is a closed loop with no
             * input: rent follows the unskilled wage, the wage follows the cost
             * of living, the cost of living follows the index, and the index
             * was rent. Nothing outside it could move it, so it sat at exactly
             * 1.000 with 0.0% inflation for four thousand months while the
             * shelf price went from 0.30 to 0.54 in plain sight.
             *
             * A basket has to be based on a month the city actually shopped in.
             * The weights are the trailing year's (0.7.43), and a component
             * nobody has bought yet - no kitchens, no counters - is in it at
             * nothing until the next basket.
             *
             * THE OTHER HALF NEED NOT BE GROCERIES (HG1, 2026-11-28).
             * Jerus's 1900 city had no shop for 79 months, so no month had
             * both halves and the index never based: the rule read no
             * inflation and the header said "rate in ~37 mo" for ever. The
             * half beside rent is now groceries or any good with prices from
             * outside the loop (goodsBought(): meals, luxury, cars, petrol,
             * lamp oil, home coal - each carries the world's food, fuel or
             * materials in its price), never rent alone and never the city's
             * own fees. Groceries that appear after such a basing join it once
             * a whole year of them is in the weights (groceriesJoin()).
             */
            double food = Math.max(0, spends[GROCERIES]);
            double rent = Math.max(0, spends[RENT]);
            if (rent <= minMoney) return;
            if (!(food > minMoney && shelfPrice > minMoney) && !goodsBought(prices, spends)) return;
            if (++shoppingMonths < SETTLING_MONTHS) return;
            based = true;
            relink(month, 1.0);
            peak = trough = 1.0;
            peakMonth = troughMonth = month;
        } else if (linkPending) {
            /*
             * THE FIRST MONTH OF A SAVE FROM BEFORE 0.7.43: the two-component
             * basket it carried strikes this month's level, and the new
             * basket is linked at it - so the level runs on unbroken, and the
             * thirteen-month ring keeps the year's rate across the link. The
             * weights are the trailing year's, which on such a save is this
             * month alone.
             */
            double level = foodWeight * (baseFood > minMoney && shelfPrice > minMoney ? shelfPrice / baseFood : 1)
                    + rentWeight * (baseRent > minMoney ? rentPrice / baseRent : 1);
            relink(month, level > MIN_RATIO && Double.isFinite(level) ? level : index);
        } else if (month - linkedAt >= REBASE_MONTHS || groceriesJoin()) {
            // A new basket every REBASE_MONTHS, linked at the level the old
            // one strikes this month (THE BASKET IS CHAINED) - and as soon as
            // a basket struck with no groceries has a year of them (HG1).
            relink(month, levelOnThisBasket());
        }

        index = levelOnThisBasket();
        // ...and the core, from the relatives levelOnThisBasket() has just struck, into its own ring (ASH2).
        coreIndex = coreLevelOnThisBasket();
        coreHistory[coreSeen % WINDOW] = coreIndex;
        coreSeen++;

        /*
         * ...and the marks, which only mean anything once the basket is based.
         * Before that the index is a placeholder 1.0 and recording it would
         * stamp both marks on a city that has not shopped yet.
         */
        if (index > peak)   { peak = index;   peakMonth = month; }
        if (index < trough) { trough = index; troughMonth = month; }

        // A ring of the last thirteen readings; the oldest is a year ago.
        history[monthsSeen % WINDOW] = index;
        monthsSeen++;
    }

    /* ======================================================================
       THE BASKET IS CHAINED (0.7.43)

       A fixed basket is right for a decade and wrong for a century: a city
       whose families came to eat out half their meals is not measured by
       what it ate at founding. So the basket is struck again every
       REBASE_MONTHS on what was spent over the trailing year, each component
       based at its price that month, and the level the old basket reached is
       carried as the LINK: the new basket opens at exactly that level, so the
       index never jumps, and the ring of thirteen readings behind the year's
       rate is the ring of the level, so the rate does not jump either. A
       save from before 0.7.43 is linked the same way on its first month.
       ====================================================================== */

    /**
     * Whether the month bought a good beside groceries and rent at a price (HG1): meals, luxury, new cars, petrol,
     * lamp oil or home coal - the half of a basing that carries prices from outside the rent-wage loop when the city
     * has no groceries yet. Never SERVICES: the city's own fees are inside the loop.
     */
    private boolean goodsBought(double[] prices, double[] spends) {
        for (int k = 0; k < COMPONENTS; k++) {
            if (k == GROCERIES || k == RENT || k == SERVICES) continue;
            if (spends[k] > minMoney && prices[k] > minMoney && Double.isFinite(prices[k])) return true;
        }
        return false;
    }

    /**
     * Whether groceries join the basket this month (HG1): it was struck with none in its weights, and now every month
     * of the trailing year (WEIGHT_MONTHS) bought them at a price - so they come in at a whole year's weight, linked at
     * the level the basket strikes (relink()), rather than waiting REBASE_MONTHS for the next basket.
     */
    private boolean groceriesJoin() {
        if (weight[GROCERIES] > 0 || !(last[GROCERIES] > minMoney) || ringMonths < WEIGHT_MONTHS) return false;
        for (double[] month : spendRing) if (!(month[GROCERIES] > minMoney)) return false;
        return true;
    }

    /** The level this month on the basket in force: the link times each component's price over its base, weighted. */
    private double levelOnThisBasket() {
        double sum = 0, weights = 0;
        for (int k = 0; k < COMPONENTS; k++) {
            double price = k == SERVICES ? feeLevel() : last[k];
            relative[k] = base[k] > componentFloor(k) ? price / base[k] : 1;
            if (!(weight[k] > 0)) continue;
            sum += weight[k] * relative[k];
            weights += weight[k];
        }
        return weights > 0 ? link * sum / weights : link;
    }

    /**
     * The weights of the basket in force with rent held to RENT_CAP (XR1): rent
     * at the cap and every other weight scaled so the components add to what they did
     * - when rent weighs more than the cap and the others weigh something;
     * otherwise the weights as they stand.
     */
    private double[] cappedWeights() {
        double[] cw = weight.clone();
        double rest = 0;
        for (int k = 0; k < COMPONENTS; k++) if (k != RENT) rest += weight[k];
        if (weight[RENT] > RENT_CAP && rest > 0) {
            double scale = (1 - RENT_CAP) / rest;
            for (int k = 0; k < COMPONENTS; k++) cw[k] = k == RENT ? RENT_CAP : weight[k] * scale;
        }
        return cw;
    }

    /** The level this month on the basket in force with rent capped: parityLink times each component's relative, weighted by cappedWeights() - parityLink with no weights yet. Reads the relatives as last struck. */
    private double cappedLevelOnThisBasket() {
        double[] cw = cappedWeights();
        double sum = 0, weights = 0;
        for (int k = 0; k < COMPONENTS; k++) {
            if (!(cw[k] > 0)) continue;
            sum += cw[k] * relative[k];
            weights += cw[k];
        }
        return weights > 0 ? parityLink * sum / weights : parityLink;
    }

    /** The core this month on the basket in force (ASH2): coreLink times each core component's relative, weighted as the basket weighs it - the whole basket's relative with nothing in the core, coreLink with no weights yet. Reads the relatives as last struck. */
    private double coreLevelOnThisBasket() {
        double sum = 0, weights = 0, all = 0, allWeights = 0;
        for (int k = 0; k < COMPONENTS; k++) {
            if (!(weight[k] > 0)) continue;
            all += weight[k] * relative[k];
            allWeights += weight[k];
            if (outOfCore(k)) continue;
            sum += weight[k] * relative[k];
            weights += weight[k];
        }
        if (weights > 0) return coreLink * sum / weights;
        return allWeights > 0 ? coreLink * all / allWeights : coreLink;
    }

    /** The services price: each fee line's price over its price at the link, weighted by its share of the fees then - 1 at the link, and with no fees, for ever. */
    private double feeLevel() {
        double sum = 0, shares = 0;
        for (int j = 0; j < FEE_LINES; j++) {
            if (!(feeShare[j] > 0) || !(feeBase[j] > minMoney)) continue;
            sum += feeShare[j] * feeLast[j] / feeBase[j];
            shares += feeShare[j];
        }
        return shares > 0 ? sum / shares : 1;
    }

    /**
     * Strikes a new basket: the weights from the trailing year's spending
     * (this month's alone with no year yet), each component
     * based at its price now - and the link, the level the basket opens at.
     */
    private void relink(int month, double level) {
        /*
         * THE CAPPED LEVEL RUNS ON TOO (XR1): read first, before any base or
         * weight below moves. On a rebasing the relatives are this month's
         * (levelOnThisBasket() struck them just before), so the capped level
         * on the basket being left, at this month's prices, is where the
         * capped level opens on the new one and never jumps. At the first
         * basing there are no weights yet, and on a link pending the old
         * basket is the two-component one: both open at the index's level.
         */
        double oldWeights = 0;
        for (double w : weight) oldWeights += w;
        parityLink = based && !linkPending && oldWeights > 0 ? cappedLevelOnThisBasket() : level;
        // ...and the core the rate rule reads (ASH2), by the same reasoning.
        coreLink = based && !linkPending && oldWeights > 0 ? coreLevelOnThisBasket() : level;
        /*
         * EACH COMPONENT'S OWN LEVEL RUNS ON (0.7.45): its level on the old
         * basket this month - its link times its price over its old base -
         * is where it opens on the new one, read before anything below moves
         * a base. A component the old basket did not price enters at the
         * level the basket is linked at; a save from before 0.7.43 links its
         * groceries and rent from the two-component basket it carried, and
         * the rest at the link. Bookkeeping: nothing in the index reads it.
         */
        for (int k = 0; k < COMPONENTS; k++) {
            double price = k == SERVICES ? feeLevel() : last[k];
            componentLink[k] = based && !linkPending && base[k] > componentFloor(k) && price > componentFloor(k)
                    ? componentLink[k] * price / base[k] : level;
        }
        if (linkPending) {
            if (baseFood > minMoney && last[GROCERIES] > minMoney) componentLink[GROCERIES] = last[GROCERIES] / baseFood;
            if (baseRent > minMoney && last[RENT] > minMoney) componentLink[RENT] = last[RENT] / baseRent;
        }
        double[] spend = new double[COMPONENTS];
        double[] feeSpend = new double[FEE_LINES];
        int months = Math.min(ringMonths, WEIGHT_MONTHS);
        for (int m = 0; m < months; m++) {
            for (int k = 0; k < COMPONENTS; k++) spend[k] += spendRing[m][k];
            for (int j = 0; j < FEE_LINES; j++) feeSpend[j] += feeRing[m][j];
        }
        // The fee lines first: a line with no price is in the services basket at nothing.
        double fees = 0;
        for (int j = 0; j < FEE_LINES; j++) {
            if (!(feeLast[j] > minMoney)) feeSpend[j] = 0;
            fees += feeSpend[j];
        }
        for (int j = 0; j < FEE_LINES; j++) {
            feeShare[j] = fees > 0 ? feeSpend[j] / fees : 0;
            feeBase[j] = feeLast[j];
        }
        // ...then the components: one with no price is in the basket at nothing.
        spend[SERVICES] = fees;
        for (int k = 0; k < COMPONENTS; k++) {
            if (k != SERVICES && !(last[k] > minMoney)) spend[k] = 0;
            spend[k] = Math.max(0, spend[k]);
        }
        double total = 0;
        for (double amount : spend) total += amount;
        for (int k = 0; k < COMPONENTS; k++) {
            weight[k] = total > minMoney ? spend[k] / total : (k == GROCERIES ? 1 : 0);
            base[k] = k == SERVICES ? 1 : last[k];
        }
        foodWeight = weight[GROCERIES];
        rentWeight = weight[RENT];
        baseFood = base[GROCERIES];
        baseRent = base[RENT];
        link = level;
        linkedAt = month;
        linkPending = false;
    }

    /** The dearest the basket has ever been, against founding. */
    public double getPeak()      { return peak; }
    /** ...and the month it happened. */
    public int getPeakMonth()    { return peakMonth; }
    /** The cheapest it has ever been. */
    public double getTrough()    { return trough; }
    public int getTroughMonth()  { return troughMonth; }

    /**
     * Peak over trough - how far the level has travelled, in one number.
     *
     * The reading that says whether an endpoint is worth quoting. A city at
     * 1.02 that has never left 0.95-1.10 and a city at 1.02 that went to 3.78
     * and came back are the same number and not the same place to live.
     */
    public double swing() { return trough > MIN_RATIO ? peak / trough : 1; }

    /** The basket now, against the basket at founding. 1.0 is no change. */
    public double getIndex() { return index; }

    public boolean isBased() { return based; }

    /** How the basket is split: groceries and rent, as the basket in force weighs them - fixed at a link, re-weighted only at the next (0.7.43; never until then). */
    public double getFoodWeight() { return foodWeight; }
    public double getRentWeight() { return rentWeight; }

    /** One component's weight in the basket in force (COMPONENTS order). */
    public double getWeight(int component) { return weight[component]; }

    /** One component's price this month over its price at the link: 1 at the link, and for a component not in the basket. */
    public double getRelative(int component) { return relative[component]; }

    /** One component's price at the link (the services' fee index: 1). */
    public double getBase(int component) { return base[component]; }

    /** The price used in the current relative, for comparisons at a common physical basket. Pure. */
    public double getComponentPrice(int component) { return component == SERVICES ? feeLevel() : last[component]; }

    /** The level the basket in force was linked at: 1 for a city's first basket. */
    public double getLink() { return link; }

    /**
     * The currency's parity level (XR1): the basket with rent held to RENT_CAP,
     * chained and priced as the index is - the level the capped basket was
     * linked at times each component's price over its base, weighted by
     * getParityWeight(). It equals getIndex() while rent weighs the cap or
     * less, and 1 before the basket is based. Pure.
     */
    public double getParityLevel() { return based ? cappedLevelOnThisBasket() : 1; }

    /** One component's weight in the basket parity is struck from: the basket in force with rent held to RENT_CAP (COMPONENTS order; they add to what the basket's do). Pure. */
    public double getParityWeight(int component) { return cappedWeights()[component]; }

    /** True when the basket in force has rent over RENT_CAP, so the level parity is struck from holds it down to the cap (XR1). Pure. */
    public boolean isRentCapped() { return weight[RENT] > RENT_CAP; }

    /** The month the basket in force was linked: the base month, or the last chain-link. */
    public int getLinkedMonth() { return linkedAt; }

    /** One fee line's share of the services price (FEE_LINES order). */
    public double getFeeShare(int line) { return feeShare[line]; }

    /** One fee's price at the link, for comparisons with the same quantities across baskets. Pure. */
    public double getFeeBase(int line) { return feeBase[line]; }

    /** One fee's latest price used by the index. Pure. */
    public double getFeePrice(int line) { return feeLast[line]; }

    /** True on a save from before 0.7.43 until its first month links the current basket. */
    public boolean isLinkPending() { return linkPending; }

    /**
     * One component's own price level against founding, chained across every
     * link (0.7.45; COMPONENTS order): its level at the link times its
     * relative - so a basket struck again does not reset it to 1, as the
     * relative does. 1 before the basket is based. Pure.
     */
    public double getComponentLevel(int component) { return componentLink[component] * relative[component]; }

    /** Historical display API: actual reference expenditures are never capped. Pure. */
    public boolean isLuxuryCapped() { return false; }

    /**
     * Inflation over the last twelve months.
     *
     * YEAR ON YEAR, NOT MONTH ON MONTH, and it matters here more than most
     * places: a single month in this game contains a construction order, a
     * harvest and a shipping bill, and the month-on-month rate is mostly those.
     * A year is the shortest window in which the number means "prices are
     * rising" rather than "something happened in March".
     */
    public double inflation() {
        if (monthsSeen <= WINDOW) return 0;
        double thenIdx = history[monthsSeen % WINDOW];
        if (thenIdx <= MIN_RATIO) return 0;
        return index / thenIdx - 1;
    }

    /** True once there is a year of readings and the rate means anything. */
    public boolean hasRate() { return monthsSeen > WINDOW; }

    /**
     * The index as it read `ago` months before its latest reading (0: the latest), off the ring of the last WINDOW, which a save keeps
     * (toSaveArray()); NaN where the ring holds no reading that old. Game.realAnnualisedGdp() reads it for a month the graph lacks (GDV2).
     */
    public double indexMonthsAgo(int ago) {
        if (ago < 0 || ago >= Math.min(monthsSeen, WINDOW)) return Double.NaN;
        return history[(monthsSeen - 1 - ago) % WINDOW];
    }

    /** The core over the last twelve months (ASH2): the basket less food, energy and the city's fees, year on year, as inflation() is; 0 without a year of it. */
    public double coreInflation() {
        if (coreSeen <= WINDOW) return 0;
        double thenIdx = coreHistory[coreSeen % WINDOW];
        if (thenIdx <= MIN_RATIO) return 0;
        return coreIndex / thenIdx - 1;
    }

    /** True once the core has a year of its own readings: with hasRate() in a city that kept it from the start, a year after the first month on this build in a save from before it. */
    public boolean hasCoreRate() { return coreSeen > WINDOW; }

    /**
     * The inflation the city's rate rule reads (ASH2): the core's year, or the
     * headline's while the core has no year of its own (a save from before
     * it, for a year). The rule's every reader reads this - the autopilot,
     * the curve's strike, what holding the target takes, the screens - so the
     * advice on show is the advice the dial follows. 0 without a rate, as
     * inflation() is.
     */
    public double ruleInflation() { return hasCoreRate() ? coreInflation() : inflation(); }

    /** The core's level this month, against founding, chained as the index is (ASH2). */
    public double getCoreIndex() { return coreIndex; }

    /** The core's share of the basket in force (ASH2): the weights of the components in it. */
    public double getCoreWeight() {
        double w = 0;
        for (int k = 0; k < COMPONENTS; k++) if (!outOfCore(k) && weight[k] > 0) w += weight[k];
        return w;
    }

    /**
     * How many more months before hasRate() (0.7.20): the settling months
     * still to come, then the readings after the basket is fixed - for the
     * header, which says when the first rate comes rather than printing a
     * placeholder as though it were a reading. A month with no shopping in
     * it does not count towards the settling, so before the shops open this
     * is the least it can be. Reads; changes nothing.
     */
    public int monthsUntilRate() {
        if (hasRate()) return 0;
        if (!based) return Math.max(0, SETTLING_MONTHS - shoppingMonths) + WINDOW;
        return WINDOW + 1 - monthsSeen;
    }

    /* -------------------------------- carrying -------------------------------- */

    /** The slots a save carried before the chained basket (0.7.43): the two-component basket, the ring, the marks and the settling count. */
    public static final int SLOTS_BEFORE_CHAIN = 5 + WINDOW + 5;

    /** What follows them in a save from 0.7.43 on, so an older array - which ends there - is told apart from one that goes on. */
    public static final double CHAIN_MARKER = 743;

    /** The chained basket's slots behind the marker as 0.7.43 wrote them: the link, its month, the pending flag, the bases, weights and last prices, the fee lines', and the trailing year. */
    static final int CHAIN_TAIL_0743 = 4 + COMPONENTS * 3 + FEE_LINES * 3 + 1 + WEIGHT_MONTHS * (COMPONENTS + FEE_LINES);

    /** The core's slots at the end (ASH2): its link, its count of readings and its ring. */
    static final int CORE_TAIL = 2 + WINDOW;

    public double[] toSaveArray() {
        int tail = CHAIN_TAIL_0743 + COMPONENTS + 1 + COMPONENTS + CORE_TAIL;
        double[] out = new double[SLOTS_BEFORE_CHAIN + tail];
        out[0] = based ? 1 : 0;
        out[1] = baseFood;
        out[2] = baseRent;
        out[3] = foodWeight;
        out[4] = monthsSeen;
        System.arraycopy(history, 0, out, 5, WINDOW);
        out[5 + WINDOW]     = peak;
        out[5 + WINDOW + 1] = peakMonth;
        out[5 + WINDOW + 2] = trough;
        out[5 + WINDOW + 3] = troughMonth;
        /*
         * THE SETTLING COUNT, AT THE END (0.7.12, round 2). It used to ride
         * in the based flag - irrelevant once based, and a save taken before
         * basing restarted the settling period. That made a city saved in its
         * first two years base its index two years later than the city it was
         * saved from, and the reload did not replay: the index, and every wage
         * indexed to it, parted a few months on. At the end so an older save,
         * which is shorter, still reads; it restarts the count as it always did.
         */
        out[5 + WINDOW + 4] = shoppingMonths;
        /*
         * ...AND THE CHAINED BASKET, BEHIND A MARKER (0.7.43): the link and
         * its month, whether it is still to come, each component's base,
         * weight and last price, each fee line's, and the trailing year of
         * spending its next weights are struck on - a flow, carried.
         */
        int i = SLOTS_BEFORE_CHAIN;
        out[i++] = CHAIN_MARKER;
        out[i++] = link;
        out[i++] = linkedAt;
        out[i++] = linkPending ? 1 : 0;
        for (int k = 0; k < COMPONENTS; k++) { out[i++] = base[k]; out[i++] = weight[k]; out[i++] = last[k]; }
        for (int j = 0; j < FEE_LINES; j++) { out[i++] = feeBase[j]; out[i++] = feeShare[j]; out[i++] = feeLast[j]; }
        out[i++] = ringMonths;
        for (int m = 0; m < WEIGHT_MONTHS; m++) {
            for (int k = 0; k < COMPONENTS; k++) out[i++] = spendRing[m][k];
            for (int j = 0; j < FEE_LINES; j++) out[i++] = feeRing[m][j];
        }
        // ...and each component's chained level at the link (0.7.45), after the ring.
        for (int k = 0; k < COMPONENTS; k++) out[i++] = componentLink[k];
        // ...and the capped level's link (XR1), after those.
        out[i++] = parityLink;
        // Ratios stay fixed through a reform; redividing the scaled prices can
        // change their last bit and therefore the parity the next month reads.
        for (int k = 0; k < COMPONENTS; k++) out[i++] = relative[k];
        // ...and the core the rate rule reads (ASH2): its link, how many readings it has taken, and its ring - a flow, carried.
        out[i++] = coreLink;
        out[i++] = coreSeen;
        System.arraycopy(coreHistory, 0, out, i, WINDOW);
        return out;
    }

    public void restore(double[] saved) {
        if (saved == null || saved.length < 5 + WINDOW) return;
        based = saved[0] > .5;
        baseFood = saved[1];
        baseRent = saved[2];
        foodWeight = saved[3];
        rentWeight = 1 - foodWeight;
        monthsSeen = (int) Math.round(saved[4]);
        System.arraycopy(saved, 5, history, 0, WINDOW);
        /*
         * The index itself is restruck on the first tick from prices the city
         * still has - but the HISTORY cannot be, and without it a reloaded city
         * reports zero inflation for a year however fast prices are moving. A
         * flow cannot be reconstructed from the state a month ended in.
         */
        if (monthsSeen > 0) index = history[(monthsSeen - 1) % WINDOW];

        /*
         * THE CHAINED BASKET (0.7.43), or - on an older save, which has no
         * marker - the two-component basket it carried, linked on the first
         * month it plays (linkPending): the components priced from then
         * on, the level unbroken.
         */
        restoreChain(saved);
        // rentWeight = 1 - foodWeight, above, is the two-part basket's rule; a based index with no link pending runs the
        // chained basket, whose rent weight is its own (relink() sets it so): the old rule read 0.771 where the live city read 0.436 (FW6).
        if (based && !linkPending) rentWeight = weight[RENT];

        /*
         * A save from before the marks existed has no tail. Opening them on the
         * restored index rather than on 1.0 is the honest answer: the city's
         * real high and low are unknowable from that save, and claiming it had
         * never been anywhere but today's level would be a made-up record.
         */
        if (saved.length < 5 + WINDOW + 4) {
            peak = trough = index;
            peakMonth = troughMonth = 0;
            return;
        }
        peak        = saved[5 + WINDOW];
        peakMonth   = (int) Math.round(saved[5 + WINDOW + 1]);
        trough      = saved[5 + WINDOW + 2];
        troughMonth = (int) Math.round(saved[5 + WINDOW + 3]);
        shoppingMonths = saved.length > 5 + WINDOW + 4
                ? (int) Math.round(saved[5 + WINDOW + 4]) : 0;
    }

    /** The chained basket behind the marker, or a link pending on an older save; the array is read whole or not at all. */
    private void restoreChain(double[] saved) {
        clearChain();
        boolean withCore = saved.length == SLOTS_BEFORE_CHAIN + CHAIN_TAIL_0743 + COMPONENTS + 1 + COMPONENTS + CORE_TAIL;
        boolean withRelatives = withCore || saved.length == SLOTS_BEFORE_CHAIN + CHAIN_TAIL_0743 + COMPONENTS + 1 + COMPONENTS;
        boolean withParity = withRelatives || saved.length == SLOTS_BEFORE_CHAIN + CHAIN_TAIL_0743 + COMPONENTS + 1;
        boolean withLevels = withParity || saved.length == SLOTS_BEFORE_CHAIN + CHAIN_TAIL_0743 + COMPONENTS;
        if ((saved.length != SLOTS_BEFORE_CHAIN + CHAIN_TAIL_0743 && !withLevels)
                || saved[SLOTS_BEFORE_CHAIN] != CHAIN_MARKER) {
            linkPending = based;
            return;
        }
        int i = SLOTS_BEFORE_CHAIN + 1;
        link = saved[i++];
        linkedAt = (int) Math.round(saved[i++]);
        linkPending = saved[i++] > .5;
        for (int k = 0; k < COMPONENTS; k++) { base[k] = saved[i++]; weight[k] = saved[i++]; last[k] = saved[i++]; }
        for (int j = 0; j < FEE_LINES; j++) { feeBase[j] = saved[i++]; feeShare[j] = saved[i++]; feeLast[j] = saved[i++]; }
        ringMonths = (int) Math.round(saved[i++]);
        for (int m = 0; m < WEIGHT_MONTHS; m++) {
            for (int k = 0; k < COMPONENTS; k++) spendRing[m][k] = saved[i++];
            for (int j = 0; j < FEE_LINES; j++) feeRing[m][j] = saved[i++];
        }
        // Each component's chained level (0.7.45); a save from 0.7.43 or 0.7.44
        // has none, and its components run on from the level of the link.
        for (int k = 0; k < COMPONENTS; k++) {
            double level = withLevels ? saved[i++] : link;
            componentLink[k] = level > 0 && Double.isFinite(level) ? level : link;
        }
        // The capped level's link (XR1); an older array has none, and the capped
        // level runs on from the level of the link (the rent cap binds from then).
        double capped = withParity ? saved[i++] : link;
        parityLink = capped > 0 && Double.isFinite(capped) ? capped : link;
        // Carry the held ratios exactly, including through a reform.
        // Arrays without them retain the existing reconstruction.
        for (int k = 0; k < COMPONENTS; k++) {
            double price = k == SERVICES ? feeLevel() : last[k];
            relative[k] = withRelatives ? saved[i++] : base[k] > componentFloor(k) ? price / base[k] : 1;
        }
        // The core (ASH2); an older array has none: it runs on from the level of the link, and its
        // year is to come, so the rule reads the headline until it has one (ruleInflation()).
        if (withCore) {
            double cl = saved[i++];
            coreLink = cl > 0 && Double.isFinite(cl) ? cl : link;
            coreSeen = (int) Math.round(saved[i++]);
            System.arraycopy(saved, i, coreHistory, 0, WINDOW);
            if (coreSeen > 0) coreIndex = coreHistory[(coreSeen - 1) % WINDOW];
        } else {
            coreLink = link;
        }
    }

    /** Nothing linked, nothing spent: a basket still to be struck. */
    private void clearChain() {
        link = 1;
        parityLink = 1;
        coreLink = 1;
        coreIndex = 1;
        coreSeen = 0;
        java.util.Arrays.fill(coreHistory, 0);
        linkedAt = 0;
        linkPending = false;
        java.util.Arrays.fill(base, 0);
        java.util.Arrays.fill(weight, 0);
        java.util.Arrays.fill(last, 0);
        java.util.Arrays.fill(relative, 1);
        java.util.Arrays.fill(feeBase, 0);
        java.util.Arrays.fill(feeShare, 0);
        java.util.Arrays.fill(feeLast, 0);
        java.util.Arrays.fill(componentLink, 1);
        for (double[] row : spendRing) java.util.Arrays.fill(row, 0);
        for (double[] row : feeRing) java.util.Arrays.fill(row, 0);
        ringMonths = 0;
    }

    /** The basket's base prices, in the new unit.
     *
     * THE INDEX ITSELF MUST NOT MOVE. It is a ratio of today's basket to the
     * base year's, and a reform divides both. Scaling the bases and leaving the
     * index alone is what keeps that true - and getting it backwards would put
     * a hundredfold step in the city's inflation rate on the month of the
     * reform, which is the one number a currency reform must never touch.
     *
     * Every base and last price in money moves (0.7.43): the monetary components'
     * and the four fee lines'. The services' base is its fee index, 1 - a
     * ratio, which stays; the spending behind the weights is money and moves
     * with them, which leaves every weight it strikes where it was.
     */
    public void redenominate(double scale) {
        minMoney *= scale;
        baseFood *= scale;
        baseRent *= scale;
        for (int k = 0; k < COMPONENTS; k++) {
            if (k == SERVICES) continue;
            base[k] *= scale;
            last[k] *= scale;
        }
        for (int j = 0; j < FEE_LINES; j++) {
            feeBase[j] *= scale;
            feeLast[j] *= scale;
        }
        for (double[] row : spendRing) for (int k = 0; k < COMPONENTS; k++) row[k] *= scale;
        for (double[] row : feeRing) for (int j = 0; j < FEE_LINES; j++) row[j] *= scale;
        // The marks are ratios like the index, and move for the same reason it
        // does: they do not. A reform divides the basket and its base together.
    }

}
