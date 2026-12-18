package ham.citybuildersim;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.function.ToDoubleFunction;
import java.util.function.ToIntFunction;

/**
 * The city's buildings: the catalogue of templates, the stacks standing and
 * on site with the contracts the builders are working to and who placed
 * them, the yard's material, and what the work costs today
 * (nonMaterialCost(), since 0.7.19).
 *
 * @author Jerus
 */
public class BuildingManager {

    private List<BuildingsTemplate> templates;
    private List<BuildingsStacks> stacks;
    private List<BuildingInstance> instances;
    private JobType[] jobTypes = JobType.values();
    /**
     * How many founding endowments the city holds (FW9, 2026-10-25): the
     * hundred household places, the doctor, the nursery, the almshouse, the
     * churchyard and the constabulary a city is founded with
     * (getTotalHouseCapacity(), Healthcare.foundingCapacity(),
     * SafetyType.foundingCapacity()). One for every city a player founds. A
     * harness's copy of a city K times over (ScaleCheck.scale()) holds K, as
     * it holds K times the buildings: an endowment that stayed one city's was
     * a K-th of what the copy's people were founded on, and the copy lost its
     * people to it. Saved (DataSave.foundingEndowments); a save without it
     * holds one.
     */
    private long foundingEndowments = 1;
    /**
     * The schools and the faculty the city was founded with (EDU2; FoundingSchools): one set for each founding endowment, as the care and
     * the police are. NONE until a founding or a load says otherwise. Saved (DataSave.foundingSchools).
     */
    private FoundingSchools foundingSchools = FoundingSchools.NONE;
    /**
     * The yard's stock, in units: a long since SQ1b, as every figure a draw reads or reduces is (takeFromYard()), so that a
     * month's draw past 2^31 units takes its share of it without a narrowing on the way.
     */
    private long constructionMaterials;
    /**
     * What a unit of construction material costs, in the city's money.
     *
     * Imported - see ConstructionHandler, which only charges for the shortfall
     * local plants cannot cover - so it is a world price and moves with the
     * exchange rate. A devaluation makes building dearer, which is one of the
     * first things a real currency crisis does to a city.
     *
     * $18,000 A UNIT since 2026-09-10, from $2,000. The unit is defined by the
     * House: it takes ten of them, and a real house's materials are about
     * $180,000, so a unit is a tenth of a house's worth of structure. At
     * $2,000 the whole of a House's materials were 4% of what it cost, a
     * Coal Power Plant's were 6%, and eight small buildings wanted more
     * material than the real building costs in total (a Home Daycare asked
     * for $80,000 of it for a $147,000 conversion). See
     * claude/the-rebalance-stage-two.md, which found it and left it for its
     * own pass.
     *
     * EVERY TEMPLATE'S SPLIT WAS RE-DERIVED WITH IT and every template's
     * TOTAL held to the dollar: units = round(total x share / 18), cash =
     * total - 18 x units, where share is the material share of a real
     * building's capital cost - 40% for a building (residential, commercial,
     * institutional, the water plant), 25% for a plant (process equipment is
     * the cost, structure the rest), 60% for a road, which is its materials.
     * A House is 10 units still; a Studio block is 320 where it was 680; the
     * Coal Power Plant is 19,848 where it was 40,000. The fields are money
     * against materials again, and both halves mean what they say.
     *
     * Only the fields are in thousands: this constant is $18,000 written as
     * the game writes money, at today's price level; it is read from Good.MATERIALS
     * (whose constructor prices it at the founding's, EP1) and not written a second time.
     */
    public static final double MATERIALS_WORLD_PRICE = Good.MATERIALS.worldImportPrice();
    private double materialsCost = MATERIALS_WORLD_PRICE;

    /* =====================================================================
       THE LABOUR IN A PRICE KEEPS UP WITH WAGES (0.7.19)

       Jerus chose "Builders' prices keep up": "The labour part of building
       and repair prices rises with wages, materials are paid at the price
       when they're used, and sales tax is in the builder's quote."

       WHAT IT REPLACED. The non-material part of every contract and repair
       bill was the template's cashCost, in founding dollars, moved only by a
       currency reform. In Jerus's 0.7.14 city the builders were paid 4.25 a
       point for a Low-Rise against a labour cost of 5.28, and lost $600M a
       month (the trace's Q5).

       WHAT MOVES, AND WHAT DOES NOT. Only the LABOUR in cashCost: a building's
       points at what the builders' own crews cost a point. A Construction
       Depot's jobs (35 unskilled, 15 diploma) paid the founding ladder
       (PayTier) cost $188.6k a month for 400 points - 0.47 a point - and
       that much of a template's cashCost per point is its labour, at
       founding; today it is the same posts at today's wages. The rest of
       cashCost - the overhead, the equipment and the margin, most of it
       (Low-Rise: all but 1,132 of 10,196) - stays at its founding value
       (struck at the expected price level since 0.7.42 - THE CASH IS STRUCK
       AT THE EXPECTED LEVEL, below). Indexing
       the whole of cashCost by the wage index was measured by hand first
       and rejected: in Jerus's city it would have been 13.5 times cashCost
       in month 1793 - a windfall, not a price.

       THE SPLIT IS THE MODEL'S OWN. StatCan's Building Construction Price
       Index is an OUTPUT price index - contractors' selling prices for model
       buildings, "materials, labour, equipment, ... taxes, and contractor's
       overhead and profit" - and its technical note publishes no labour and
       material weights ("Weights are derived from detailed cost analysis of
       each structure", Statistics Canada 62-007-X, non-residential building
       construction price indexes, technical note). So the index family
       followed is the input-cost escalation of the labour component alone -
       the labour term of a price-adjustment formula, the way StatCan's
       construction union wage rate index is the labour input - with the
       builders' own wages as the index and their own founding wage bill a
       point as the weight.

       WHERE IT IS READ: what a building costs to put up or to repair - the
       builders' quote (Game.quoteBuild()), the repair bills
       (EconomyManager.maintenanceBillFor()), and the planners' costing of
       both. NOT the book values below, which carry a building at its cash
       cost and its materials at market as they did: a valuation is not a
       price the builders charge, and moving it would move every balance
       sheet, collateral and assessment in the city with it.

       A REFORM IS A CHANGE OF UNITS: the founding wage bill is struck in
       today's unit (the unit supplied beside it), so the index is a ratio a
       reform does not move, and cashCost is reformed with the templates.
       ===================================================================== */

    /** What the builders' crews cost a point of output, today and at the founding ladder, both in today's money. Supplied by Game; a manager with none prices every template at its cash cost. */
    public interface BuildersWages {
        /** A depot's posts at today's wages, over its points. */
        double perPointToday();
        /** ...and at the founding ladder, PayTier, in today's unit. */
        double perPointAtFounding();
    }

    private BuildersWages buildersWages;

    public void setBuildersWages(BuildersWages wages) { this.buildersWages = wages; }

    /** What the builders' crews cost a point today (a depot's posts at today's wages, over its points): the bill a rushed site's overtime premium is struck on (0.7.22). Zero with no wages to read. */
    public double buildersWagePerPoint() {
        return buildersWages == null ? 0 : Math.max(0, buildersWages.perPointToday());
    }

    /** The builders' labour index: their wage bill a point today over at founding. One with no wages to read. */
    public double buildersWageIndex() {
        if (buildersWages == null) return 1;
        return buildersWageIndex(buildersWages.perPointAtFounding());
    }

    private double buildersWageIndex(double then) {
        double now = buildersWages.perPointToday();
        // Before the labour market has priced anybody (a city not yet stepped)
        // there is no wage today to read, and the price is the founding one.
        return then > 0 && now > 0 && Double.isFinite(now) ? now / then : 1;
    }

    /**
     * The non-material part of what one of these costs to build today (0.7.19):
     * its cash cost, with its labour - its points at the builders' founding
     * wage bill a point, never more than the whole cash cost - at today's
     * builders' wages. The rest is its founding value. See THE LABOUR IN A
     * PRICE KEEPS UP WITH WAGES.
     */
    public double nonMaterialCost(BuildingsTemplate t) {
        return nonMaterialCost(t.getCashCost(), t.getConstructionPoints());
    }

    /**
     * ...for one building of an order's fitout (R1e): the same arithmetic on its own cash cost and points, the template's
     * shell and the pieces it comes with (Fitout); the template's own figures, to the bit, for the whole template.
     */
    public double nonMaterialCost(Fitout fit) {
        return nonMaterialCost(fit.cashCost(), fit.points());
    }

    /** A lower shell bill at either side of the builders' founding wages, valid for every equipment choice. */
    double nonMaterialFloor(Fitout bare) {
        return Math.min(nonMaterialCost(bare), nonMaterialCost(bare.cashCost(), bare.template().getConstructionPoints()));
    }

    private double nonMaterialCost(double cash, double points) {
        if (buildersWages == null) return cash;
        double then = buildersWages.perPointAtFounding();
        if (!(then > 0)) return cash;
        return nonMaterialCost(cash, points, then, buildersWageIndex(then));
    }

    private double nonMaterialCost(double cash, double points, double then, double wageIndex) {
        // The cash cost is struck at the expected price level (0.7.42), so its
        // founding labour is the cash over that level, taken out at the level
        // and put back at today's wages - see THE CASH IS STRUCK AT THE
        // EXPECTED LEVEL.
        double labourThen = Math.min(cash / expectedLevel, points * then);
        return cash - labourThen * expectedLevel + labourThen * wageIndex;
    }

    /** Each template in one price calculation uses the same depot crew and wages. */
    private java.util.function.ToDoubleFunction<BuildingsTemplate> nonMaterialCosts() {
        double then = buildersWages == null ? 0 : buildersWages.perPointAtFounding();
        if (!(then > 0)) return BuildingsTemplate::getCashCost;
        double index = buildersWageIndex(then);
        return t -> nonMaterialCost(t.getCashCost(), t.getConstructionPoints(), then, index);
    }

    /** ...its labour part alone, at today's wages. */
    public double labourCost(BuildingsTemplate t) {
        double cash = t.getCashCost();
        if (buildersWages == null) return 0;
        double then = buildersWages.perPointAtFounding();
        if (!(then > 0)) return 0;
        return Math.min(cash / expectedLevel, t.getConstructionPoints() * then) * buildersWageIndex();
    }

    /*
     * THE CASH IS STRUCK AT THE EXPECTED LEVEL (0.7.42, the anchor). A
     * template's cash cost is founding / unit x the expected price level since
     * Game re-strikes it every month (Game.restrikeMoneyConstants()), so the
     * labour in it is not the labour at founding any more: at a level of 1.3
     * the same points at founding wages are a smaller share of a larger cash
     * figure. The founding labour is read off the cash over the level, capped
     * at the cash over the level as it was capped at the cash, and the
     * non-labour rest stays at the level - so labour moves with wages and the
     * rest with expectations, and neither is counted twice. At a level of 1.0
     * both read exactly as they did.
     */

    /** The expected price level the templates' cash was last struck at (Expectations.getStruckLevel(), the level the last month ended on); 1.0 until Game re-strikes. Derived each month and on a load, never saved. */
    private double expectedLevel = 1.0;

    /** Told by Game with every re-strike of the templates; anything not positive is ignored. */
    public void setExpectedLevel(double level) {
        if (level > 0 && Double.isFinite(level)) expectedLevel = level;
    }

    /** The level the cash costs are struck at. */
    public double getExpectedLevel() { return expectedLevel; }

    /** ...and with its materials at the world's price today: what it would cost to put up now, before the sales tax. The repair bill's shape (EconomyManager.maintenanceBillFor() prices the material at the price it is handed); nothing calls it yet. */
    public double structureCost(BuildingsTemplate t) {
        return nonMaterialCost(t) + t.getConstructionMaterials() * materialsCost;
    }

    /**
     * What the builders are paid for a point of work, beyond its material and
     * its sales tax (0.7.19): the non-material price of the work on site,
     * averaged over the points still owed; with nothing on site, of the
     * repairs - the standing city's mix, which is the work a depot does when
     * there is no queue. What a depot's profit estimate earns a point
     * (sectors.Construction.estimatedMonthlyProfit()). Zero with nothing
     * standing and nothing on site. Before any scarcity premium (FC1): what
     * nonMaterialPricePerPoint() and the foreign contractor's price are struck on.
     */
    public double basePricePerPoint() {
        // Found once in a reading of the advice (AP12, WorksValue's THE DEAREST READS): every order it quotes asks for it.
        WorksValue.Reading held = WorksValue.readingOf(this);
        return held == null ? pricePerPointOf(nonMaterialCosts())
                : held.figure(WorksValue.Figure.BASE_PRICE_PER_POINT, () -> pricePerPointOf(nonMaterialCosts()));
    }

    /**
     * ...the same work at the founding's wages and level (FC2): each template's cash cost as the catalogue states it, in
     * founding dollars (BuildingsTemplate.getFoundingCashCost(), which the price level and a currency reform never move) -
     * the city's price for a point before any inflation of its own, which the world's base price for the same work
     * starts from (worldPricePerPoint()). Zero where basePricePerPoint() is. WHY founding dollars (REV-FC2, the second
     * review): FC2 read the cash over the expected level it is struck at, the same figure in today's unit, and E converts
     * into today's unit too, so a reform by a thousand moved the world's price a millionfold and the foreign crews'
     * first share a thousandfold (DenominationCheck's reformed twin parted from its twin the month after).
     */
    public double basePricePerPointAtFounding() {
        return pricePerPointOf(BuildingsTemplate::getFoundingCashCost);
    }

    /** basePricePerPoint()'s average, each template's non-material cost read by `costOf`: over the points owed on site, or the standing city's mix with nothing on site. */
    private double pricePerPointOf(java.util.function.ToDoubleFunction<BuildingsTemplate> costOf) {
        double value = 0, points = 0;
        for (BuildingsStacks stack : stacks) {
            BuildingsTemplate t = stack.getBuilding();
            int per = t.getConstructionPoints();
            if (stack.getUnderConstruction() <= 0 || per <= 0) continue;
            double owed = stack.pointsOnSite() - stack.getConstructionProgress();
            if (owed <= 0) continue;
            value += owed * costOf.applyAsDouble(t) / per;
            points += owed;
        }
        if (points > 0) return value / points;
        return standingPricePerPointOf(costOf);
    }

    /**
     * ...over the standing city's mix alone, whatever is on site (GDV2): each template's cost by its count standing, over
     * their points; zero with nothing standing. pricePerPointOf()'s reading with nothing on site, and what a point the
     * builders sell abroad is priced on (exportPriceAtFounding()).
     */
    private double standingPricePerPointOf(java.util.function.ToDoubleFunction<BuildingsTemplate> costOf) {
        double value = 0, points = 0;
        for (BuildingsStacks stack : stacks) {
            BuildingsTemplate t = stack.getBuilding();
            if (stack.getQuantity() <= 0 || t.getConstructionPoints() <= 0) continue;
            value += stack.getQuantity() * costOf.applyAsDouble(t);
            points += stack.getQuantity() * (double) t.getConstructionPoints();
        }
        return points > 0 ? value / points : 0;
    }

    /**
     * The world's base price for a point of the same work, in the city's money (FC2): the founding's price for it
     * (basePricePerPointAtFounding(); the D$ opened at par, ForeignAccounts.OPENING_PARITY) carried at the world's level
     * and converted at the rate the goods are struck at (EconomyManager.getExchangeRate(): the D$ times the world's
     * level) - E times the world's base, in BuildersShort's words. The city's own inflation does not move it; the D$ and
     * the world's do.
     */
    public double worldPricePerPoint() {
        return exchangeRate * basePricePerPointAtFounding();
    }

    /** The rate the goods are struck at, as EconomyManager last handed it (setExchangeRate()): the D$ per US$ times the world's level. */
    public double getExchangeRate() { return exchangeRate; }

    /**
     * What a depot earns a point of work (FC1): basePricePerPoint() with the
     * scarcity premium the orders pay while the builders are short
     * (scarcityPremium()) - what Construction.estimatedMonthlyProfit() reads, so
     * the premium pays for the builders' own depots. Never the foreign
     * contractor's multiple: the builders do not earn its price.
     */
    public double nonMaterialPricePerPoint() {
        return basePricePerPoint() * (1 + scarcityPremium());
    }

    public void setExchangeRate(double rate) {
        this.materialsCost = MATERIALS_WORLD_PRICE * (rate > 0 ? rate : 1);
        // ...and kept, for the world's price of a point (FC2; worldPricePerPoint()): handed with every strike and on a load.
        this.exchangeRate = rate > 0 ? rate : 1;
    }

    /** The rate the goods are struck at (FC2): 1 until EconomyManager hands one. Derived each month and on a load, never saved. */
    private double exchangeRate = 1;

    public BuildingManager() {
        templates = new ArrayList<>();
        stacks = new ArrayList<>();
        instances = new ArrayList<>();
    }

    /* -------------------------------------------------------------------------
       WATER DRAW, per building, in units of 10,000 gallons/month.

       This is the building's OWN use - landscaping, cooling, cleaning, process
       water - on top of the per-resident draw the population contributes
       separately (see UtilitiesHandler.WATER_PER_PERSON). Residential numbers
       are therefore small and fall per capita as density rises: a House with a
       yard is .05/person, an apartment block .024/person.

       Industry is where water actually bites, and that is true to life:
       textile dyeing and food processing are two of the most water-intensive
       industries there are, and thermoelectric cooling is the single largest
       category of freshwater withdrawal in the US - hence the coal plant's 400,
       until PW2 (2026-11-23): a steam plant now draws its cooling once-through
       from the sea, a lake or a river the city owns (cooling(), NO_WATER) and
       nothing from the city's supply, which could not carry a tower's.
       ------------------------------------------------------------------------- */

    /**
     * Loads every building the game knows about.
     *
     * Tries buildings.json first - the editable data file, so a balance pass is
     * an edit and a restart rather than an edit and a rebuild. Falls back to the
     * definitions written out below if the file is missing or unusable, which
     * means a typo in the data file costs you the data file and not the game.
     *
     * The built-ins are also the reference: BuildingDataCheck asserts the JSON
     * produces templates identical to them, so the two cannot silently drift.
     */
    public void initializeTemplates() {

        List<BuildingsTemplate> loaded = new BuildingCatalog().load();

        if (loaded != null && !loaded.isEmpty()) {
            templates.addAll(loaded);
            return;
        }

        System.out.println("Using built-in building definitions.");
        initializeBuiltInTemplates();
    }

    /**
     * The definitions as code. Kept as the fallback rather than deleted, so
     * there is always a working set of buildings even with no data file at all.
     */
    public void initializeBuiltInTemplates() {

        // Every figure below is today's, as the data file writes it; the set is priced at the founding's level once, after the last is added (EP1).
        final int firstBuiltIn = templates.size();

        //Residential Buildings
        /*
         * HOUSING IS CHEAP TO BUILD, AND THAT IS NOT A BALANCE TWEAK.
         *
         * Rent stopped being charged per head and became one cheque per home,
         * which cut what a landlord collects by about two thirds. Measured
         * straight afterwards: the advisor stopped building apartments
         * ENTIRELY - 62 low-rise blocks over four thousand months became zero -
         * and put the money into steel instead.
         *
         * So the three residential templates carry a third of the construction
         * points and materials they used to. Same cash price, per Jerus: the
         * capital outlay is unchanged, what fell is the EFFORT. Which is the
         * right lever, because effort was the binding one - a low-rise block
         * needed 7,000 points against a mid-game city's 35 a month, or two
         * hundred months of every builder in the city on one building, and
         * `orderSize` refuses anything over twelve.
         *
         * A third, because that is what rent fell by. Not a number chosen to
         * make the playtest come out well.
         */
        /*
         * SIX, not four, since 2026-09-07 (Jerus: "houses should be able to
         * house 6... houses should also be higher rent cost"). A House is the
         * only home in the game big enough for a large family or a
         * five-adult flatshare - both exist as household shapes and neither
         * fitted anything - and because rent is charged per person of dwelling
         * capacity, a bigger house is a dearer one by construction. It is the
         * family building now, and it costs like one.
         */
        BuildingsTemplate house = new BuildingsTemplate("House", BuildingType.RESIDENTIAL);
        house.setSector("Real Estate");
        house.setCapacity(6);
        house.setDwellings(1);
        house.makes(Good.HOUSING, 1);
        house.setCashCost(266);
        house.setConstructionPoints(10);
        house.setConstructionMaterials(10);
        house.setElectricityConsumption(1);
        house.setWaterConsumption(.2);
        house.setLandSqFt(8000);
        house.setRoadLoad(2);
        house.setId(0);
        templates.add(house);

        BuildingsTemplate studioApartments = new BuildingsTemplate("Studio Apartments", BuildingType.RESIDENTIAL);
        /*
         * TWO TO A UNIT since 2026-09-07, and it is the reason the building
         * stopped being pointless. Eighty one-person flats cost $25,000 a
         * resident against a House's $7,500, so nothing could make them the
         * right answer at any land price - backlog I1, "strictly dominated". A
         * studio that takes a couple is both what a studio actually is and
         * $12,500 a resident on a sixth of a House's land.
         *
         * WHAT THESE THREE COST IN REAL MONEY, at founding prices, because the
         * fields below are in thousands and nobody can balance in thousands.
         *
         * BEFORE (and why it was wrong):
         *
         *     House       $53,640 for one 6-person home    =  $8,940 a head
         *     Studio    $3,371,375 for 80 2-person homes   = $21,071 a head
         *     Low-Rise $11,127,300 for 63 4-person homes   = $44,156 a head
         *
         * A FIVE-FOLD SPREAD IN COST PER HEAD, with the studio near the cheap
         * end. In reality the spread is almost flat and runs the OTHER WAY -
         * about $75,000 a head for a detached house, $90,000 for a studio unit,
         * $67,500 for a low-rise flat - because a studio is nearly all kitchen
         * and bathroom, which is where the money in a dwelling is, and a house
         * amortises one of each over six people.
         *
         * That inversion was the whole reason nothing ever built a Low-Rise: a
         * low-rise door cost 4.2x a studio door for a unit holding twice as
         * many people, where a real two-bedroom is 1.6-1.8x a studio. The
         * previous note here said the fix was to raise the studio and the house
         * rather than cut the low-rise - "cutting the one honest number to
         * match two wrong ones" - and left it as a rebalance wanting
         * measurement.
         *
         * AFTER (2026-09-09), measured with RealismCheck against North
         * American build costs:
         *
         *     House      $449,640 for one 6-person home    = $74,940 a head
         *     Studio   $14,401,375 for 80 2-person homes   = $90,009 a head
         *     Low-Rise $17,017,300 for 63 4-person homes   = $67,529 a head
         *
         * All three within 0.1% of the real figure, the spread flat, and the
         * studio correctly the DEAREST per head.
         *
         * ONLY cashCost moved that night. constructionPoints and
         * constructionMaterials are PHYSICAL QUANTITIES - the yard's labour
         * and the units of material it consumes - and multiplying those by
         * eight would have cut the city's building rate eightfold and
         * octupled the import bill, which is a pacing change and a trade
         * shock, not a price. So for a day the split inside a building was
         * money against quantity rather than labour against materials.
         *
         * THE MATERIALS HALF CAUGHT UP ON 2026-09-10. The unit of material is
         * $18,000 now (see MATERIALS_WORLD_PRICE) and every template's units
         * were re-derived at the real material share of its cost, with the
         * TOTAL held to the dollar - so the three figures above are still the
         * three figures, and a House is $266k of work and ten units of
         * material at $18k, which is $180k of structure, which is what a
         * house is made of. The points did not move; they are the build rate.
         *
         * See claude/reading-the-numbers.md.
         */
        studioApartments.setSector("Real Estate");
        studioApartments.setCapacity(160);
        studioApartments.makes(Good.HOUSING, 80);
        studioApartments.setDwellings(80);
        studioApartments.setCashCost(8628);
        studioApartments.setConstructionPoints(680);
        studioApartments.setConstructionMaterials(320);
        studioApartments.setElectricityConsumption(8);
        studioApartments.setWaterConsumption(2);
        // ITS STAFF (HD1, 2026-10-29): one office post and one maintenance post, both a diploma - RealEstate's javadoc has the rule.
        studioApartments.setJobs(JobType.DIPLOMA, 2);
        studioApartments.setLandSqFt(25000);
        studioApartments.setRoadLoad(35);
        studioApartments.setId(1);
        templates.add(studioApartments);

        BuildingsTemplate lowRiseApartments = new BuildingsTemplate("Low-Rise Apartments", BuildingType.RESIDENTIAL);
        /*
         * FOUR TO A FLAT since 2026-09-07 (Jerus: "low rise should be four").
         * Sixty-three flats rather than a hundred, for the same 252 people -
         * the block did not get bigger, its units did, which is what makes it
         * the dense answer for a FAMILY. A studio cannot take one at all and a
         * House needs five and a half times the land per resident.
         *
         * Deliberately not a hundred four-person flats. That would be 400
         * people on 60,000 sq ft - 150 a head, undercutting the studio's 156 -
         * and a studio has to be the cheapest ground in the game or the whole
         * point of a tiny flat is gone.
         */
        lowRiseApartments.setSector("Real Estate");
        lowRiseApartments.setCapacity(252);
        lowRiseApartments.makes(Good.HOUSING, 63);
        lowRiseApartments.setDwellings(63);
        lowRiseApartments.setCashCost(10196);
        lowRiseApartments.setConstructionPoints(2400);
        lowRiseApartments.setConstructionMaterials(377);
        lowRiseApartments.setElectricityConsumption(25);
        lowRiseApartments.setWaterConsumption(6);
        // ITS STAFF (HD1, 2026-10-29): one office post and one maintenance post, both a diploma - RealEstate's javadoc has the rule.
        lowRiseApartments.setJobs(JobType.DIPLOMA, 2);
        lowRiseApartments.setLandSqFt(60000);
        lowRiseApartments.setRoadLoad(100);
        lowRiseApartments.setId(6);
        templates.add(lowRiseApartments);

        /* =====================================================================
           HEALTHCARE

           Four functions, fourteen buildings, small to very large. The city
           builds all of them and none of them pays for itself.

           CAPACITY IS THE AGE BAND IT SERVES, which is the whole reason these
           are interesting: childcare counts babies and children, senior care
           counts seniors, and general care counts everyone. An ageing city
           needs beds it did not need twenty years ago, so the pyramid finally
           decides what has to be built rather than just being looked at.

           WHERE THE TOP OF THE WAGE LADDER FINALLY WORKS. COLLEGE_HEALTH and
           UNIV_DOCTOR have sat in JobType unused since the beginning - six of
           the eleven job types were never employed by anything. A doctor costs
           $8,000 a month against an unskilled $800, so a hospital's payroll is
           unlike anything else in the game, and that is correct: healthcare is
           expensive because of who works there.

           THE TWO WAYS TO BURY SOMEBODY are a genuine trade, per Jerus:
           cemeteries turn a profit and consume land permanently, crematoria run
           at breakeven on almost no land but burn a great deal of electricity.
           A Municipal Cemetery is 2,000,000 sq ft - the largest footprint in
           the game - and costs less to build than a nursing home.

           AND NOW THEY ARE WIRED IN. General care sets the workforce's sick
           rate; childcare and senior care move the death rate in their bands
           (drastically for infants, gently for seniors); senior coverage makes
           the whole city more attractive to migrants; the cemeteries and the
           crematoria decide what happens to the dead, and a city that has
           neither makes the living ill. The whole service is paid for out of
           the treasury, minus what patients and funerals bring back - see
           Healthcare, and claude/healthcare-funded.md.

           The one thing UPKEEP is charged on. getUpkeep() had two callers in
           the entire codebase before this - a debug println and
           BuildingDataCheck - so every building's upkeep in this file was a
           wish. Healthcare pays its own.
           ===================================================================== */

        /* ----- childcare, resized (0.7.71, batch N2) -----

           Jerus: "one city had 5k daycares and 2k residential buildings,
           hilarious, the numbers children and housing wise make sense ... i
           think we need to resize those, daycares are childcares and
           childcares are even bigger." A Home Daycare (8 places, $147k all
           in, 18.4 a place) was the cheapest a place to put up, so the build
           advice ordered them by the hundred: 629 in his city of 24,000
           (runs/fixN2-notes.md). Since 0.7.71 the three ids are three
           centres, the same ids, so a city's buildings keep their type and
           take the new size (Jerus: "keep them as they are"):

             id 15  Small Childcare Centre    80 places  (was Home Daycare, 8)
             id 16  Childcare Centre         220 places  (was Neighbourhood Daycare, 60)
             id 17  Large Childcare Centre   360 places  (was Childcare Centre, 220)

           THE SIZES. 80: the most a Quebec childcare installation may take
           (Educational Childcare Act, CQLR c. S-4.1.1), and one room of each
           age at Ontario's largest groups - 10 infants, 15 toddlers, 24
           preschoolers, 30 school-age, 79 (O. Reg. 137/15, Schedule 1). 220:
           this file's own Childcare Centre, figure for figure. 360: the size
           China's Kindergarten Work Regulations hold a kindergarten to
           ("generally not more than 360 children", Ministry of Education,
           2016, art. 11).

           THE FIGURES are the model's own scale curve: each one - the price
           all in, upkeep, power, water, land, road load and each job type -
           on the power law through this file's two centres before 0.7.71 (60
           places and 220), at each size; points ten a place, as both were;
           the price split 40% material as every building (MATERIALS_WORLD_PRICE).
           So a place costs less, needs less upkeep, ground and staff, the
           bigger the centre: 27.4 / 24.9 / 23.7 thousand a place all in,
           392 / 318 / 287 sq ft, one adult to 4.0 / 4.15 / 4.3 children -
           the model's ratios, which Ontario's for under-sixes bracket (three
           to ten infants, one to eight preschoolers). A Home Daycare was a
           home (its 8 to 60 cost more a place, not less); a centre is not.
           ----- */

        BuildingsTemplate smallChildcare = new BuildingsTemplate("Small Childcare Centre", BuildingType.HEALTHCARE)
                .setCapacity(80)
                .setCashCost(1308)
                .setConstructionPoints(800)
                .setConstructionMaterials(49)
                .setUpkeep(28)
                .setElectricityConsumption(16)
                .setWaterConsumption(5)
                .setLandSqFt(31400)
                .setRoadLoad(18)
                .setJobs(JobType.NO_DIPLOMA, 13)
                .setJobs(JobType.DIPLOMA, 6)
                .setJobs(JobType.COLLEGE_HEALTH, 1)
                .setCare(CareType.CHILDCARE)
                .setId(15);
        templates.add(smallChildcare);

        BuildingsTemplate childcareCentre = new BuildingsTemplate("Childcare Centre", BuildingType.HEALTHCARE)
                .setCapacity(220)
                .setCashCost(3272)
                .setConstructionPoints(2200)
                .setConstructionMaterials(122)
                .setUpkeep(70)
                .setElectricityConsumption(40)
                .setWaterConsumption(12)
                .setLandSqFt(70000)
                .setRoadLoad(40)
                .setJobs(JobType.NO_DIPLOMA, 34)
                .setJobs(JobType.DIPLOMA, 16)
                .setJobs(JobType.COLLEGE_HEALTH, 3)
                .setCare(CareType.CHILDCARE)
                .setId(16);
        templates.add(childcareCentre);

        BuildingsTemplate largeChildcare = new BuildingsTemplate("Large Childcare Centre", BuildingType.HEALTHCARE)
                .setCapacity(360)
                .setCashCost(5117)
                .setConstructionPoints(3600)
                .setConstructionMaterials(190)
                .setUpkeep(109)
                .setElectricityConsumption(63)
                .setWaterConsumption(18)
                .setLandSqFt(103400)
                .setRoadLoad(60)
                .setJobs(JobType.NO_DIPLOMA, 54)
                .setJobs(JobType.DIPLOMA, 25)
                .setJobs(JobType.COLLEGE_HEALTH, 5)
                .setCare(CareType.CHILDCARE)
                .setId(17);
        templates.add(largeChildcare);

        BuildingsTemplate walkInClinic = new BuildingsTemplate("Walk-in Clinic", BuildingType.HEALTHCARE)
                .setSince("B4")
                .setCapacity(2500)
                .setCashCost(1501)
                .setConstructionPoints(1200)
                .setConstructionMaterials(55)
                .setUpkeep(45)
                .setElectricityConsumption(30)
                .setWaterConsumption(5)
                .setLandSqFt(20000)
                .setRoadLoad(30)
                .setJobs(JobType.DIPLOMA, 4)
                .setJobs(JobType.COLLEGE_HEALTH, 5)
                .setJobs(JobType.UNIV_DOCTOR, 2)
                .setCare(CareType.GENERAL)
                .setId(18);
        templates.add(walkInClinic);

        BuildingsTemplate communityHealthCentre = new BuildingsTemplate("Community Health Centre", BuildingType.HEALTHCARE)
                .setCapacity(12000)
                .setCashCost(9569)
                .setConstructionPoints(8000)
                .setConstructionMaterials(355)
                .setUpkeep(190)
                .setElectricityConsumption(160)
                .setWaterConsumption(30)
                .setLandSqFt(90000)
                .setRoadLoad(90)
                .setJobs(JobType.NO_DIPLOMA, 12)
                .setJobs(JobType.DIPLOMA, 20)
                .setJobs(JobType.COLLEGE_HEALTH, 26)
                .setJobs(JobType.COLLEGE_BUSINESS, 3)
                .setJobs(JobType.UNIV_DOCTOR, 8)
                .setCare(CareType.GENERAL)
                .setId(19);
        templates.add(communityHealthCentre);

        BuildingsTemplate generalHospital = new BuildingsTemplate("General Hospital", BuildingType.HEALTHCARE)
                .setCapacity(40000)
                .setCashCost(149870)
                .setConstructionPoints(52000)
                .setConstructionMaterials(5550)
                .setUpkeep(700)
                .setElectricityConsumption(900)
                .setWaterConsumption(180)
                .setLandSqFt(500000)
                .setRoadLoad(300)
                .setJobs(JobType.NO_DIPLOMA, 60)
                .setJobs(JobType.DIPLOMA, 90)
                .setJobs(JobType.COLLEGE_HEALTH, 150)
                .setJobs(JobType.COLLEGE_BUSINESS, 12)
                .setJobs(JobType.UNIV_SCIENCE, 6)
                .setJobs(JobType.UNIV_DOCTOR, 45)
                .setCare(CareType.GENERAL)
                .setId(20);
        templates.add(generalHospital);

        BuildingsTemplate regionalMedicalCentre = new BuildingsTemplate("Regional Medical Centre", BuildingType.HEALTHCARE)
                .setCapacity(120000)
                .setCashCost(719620)
                .setConstructionPoints(140000)
                .setConstructionMaterials(26652)
                .setUpkeep(2100)
                .setElectricityConsumption(2600)
                .setWaterConsumption(520)
                .setLandSqFt(1400000)
                .setRoadLoad(700)
                .setJobs(JobType.NO_DIPLOMA, 150)
                .setJobs(JobType.DIPLOMA, 240)
                .setJobs(JobType.COLLEGE_HEALTH, 420)
                .setJobs(JobType.COLLEGE_BUSINESS, 30)
                .setJobs(JobType.UNIV_SCIENCE, 20)
                .setJobs(JobType.UNIV_HIGHTECH_ENG, 6)
                .setJobs(JobType.UNIV_DOCTOR, 130)
                .setCare(CareType.GENERAL)
                .setId(21);
        templates.add(regionalMedicalCentre);

        BuildingsTemplate homeCareService = new BuildingsTemplate("Home Care Service", BuildingType.HEALTHCARE)
                .setCapacity(400)
                .setCashCost(533)
                .setConstructionPoints(500)
                .setConstructionMaterials(20)
                .setUpkeep(30)
                .setElectricityConsumption(15)
                .setWaterConsumption(3)
                .setLandSqFt(15000)
                .setRoadLoad(45)
                .setJobs(JobType.NO_DIPLOMA, 22)
                .setJobs(JobType.DIPLOMA, 12)
                .setJobs(JobType.COLLEGE_HEALTH, 4)
                .setCare(CareType.SENIOR)
                .setId(22);
        templates.add(homeCareService);

        BuildingsTemplate assistedLivingResidence = new BuildingsTemplate("Assisted Living Residence", BuildingType.HEALTHCARE)
                .setSince("M8")
                .setCapacity(90)
                .setCashCost(13783)
                .setConstructionPoints(5000)
                .setConstructionMaterials(510)
                .setUpkeep(150)
                .setElectricityConsumption(110)
                .setWaterConsumption(40)
                .setLandSqFt(80000)
                .setRoadLoad(25)
                .setJobs(JobType.NO_DIPLOMA, 24)
                .setJobs(JobType.DIPLOMA, 10)
                .setJobs(JobType.COLLEGE_HEALTH, 4)
                .setCare(CareType.SENIOR)
                .setId(23);
        templates.add(assistedLivingResidence);

        BuildingsTemplate nursingHome = new BuildingsTemplate("Nursing Home", BuildingType.HEALTHCARE)
                .setCapacity(220)
                .setCashCost(36554)
                .setConstructionPoints(14000)
                .setConstructionMaterials(1354)
                .setUpkeep(380)
                .setElectricityConsumption(280)
                .setWaterConsumption(95)
                .setLandSqFt(160000)
                .setRoadLoad(55)
                .setJobs(JobType.NO_DIPLOMA, 70)
                .setJobs(JobType.DIPLOMA, 34)
                .setJobs(JobType.COLLEGE_HEALTH, 18)
                .setJobs(JobType.UNIV_DOCTOR, 2)
                .setCare(CareType.SENIOR)
                .setId(24);
        templates.add(nursingHome);

        BuildingsTemplate longTermCareComplex = new BuildingsTemplate("Long-Term Care Complex", BuildingType.HEALTHCARE)
                .setCapacity(650)
                .setCashCost(101893)
                .setConstructionPoints(38000)
                .setConstructionMaterials(3774)
                .setUpkeep(1000)
                .setElectricityConsumption(750)
                .setWaterConsumption(260)
                .setLandSqFt(380000)
                .setRoadLoad(130)
                .setJobs(JobType.NO_DIPLOMA, 200)
                .setJobs(JobType.DIPLOMA, 100)
                .setJobs(JobType.COLLEGE_HEALTH, 55)
                .setJobs(JobType.COLLEGE_BUSINESS, 5)
                .setJobs(JobType.UNIV_DOCTOR, 6)
                .setCare(CareType.SENIOR)
                .setId(25);
        templates.add(longTermCareComplex);

        BuildingsTemplate crematorium = new BuildingsTemplate("Crematorium", BuildingType.HEALTHCARE)
                .setCapacity(120)
                .setCashCost(2988)
                .setConstructionPoints(2500)
                .setConstructionMaterials(111)
                .setUpkeep(90)
                .setElectricityConsumption(220)
                .setWaterConsumption(8)
                .setLandSqFt(30000)
                .setRoadLoad(20)
                .setJobs(JobType.NO_DIPLOMA, 5)
                .setJobs(JobType.DIPLOMA, 3)
                .setCare(CareType.CREMATION)
                .setId(26);
        templates.add(crematorium);

        BuildingsTemplate memorialCemetery = new BuildingsTemplate("Memorial Cemetery", BuildingType.HEALTHCARE)
                .setCapacity(12000)
                .setCashCost(10084)
                .setConstructionPoints(900)
                .setConstructionMaterials(374)
                .setUpkeep(25)
                .setElectricityConsumption(6)
                .setWaterConsumption(20)
                .setLandSqFt(400000)
                .setRoadLoad(15)
                .setJobs(JobType.NO_DIPLOMA, 8)
                .setJobs(JobType.DIPLOMA, 2)
                .setCare(CareType.BURIAL)
                .setId(27);
        templates.add(memorialCemetery);

        BuildingsTemplate municipalCemetery = new BuildingsTemplate("Municipal Cemetery", BuildingType.HEALTHCARE)
                .setCapacity(60000)
                .setCashCost(49852)
                .setConstructionPoints(3200)
                .setConstructionMaterials(1846)
                .setUpkeep(80)
                .setElectricityConsumption(15)
                .setWaterConsumption(90)
                .setLandSqFt(2000000)
                .setRoadLoad(30)
                .setJobs(JobType.NO_DIPLOMA, 26)
                .setJobs(JobType.DIPLOMA, 6)
                .setJobs(JobType.COLLEGE_BUSINESS, 2)
                .setCare(CareType.BURIAL)
                .setId(28);
        templates.add(municipalCemetery);

        // Commercial Buildings
        BuildingsTemplate convienceStore = new BuildingsTemplate("Convenience Store", BuildingType.COMMERCIAL);
        convienceStore.setSector("Retail");
        convienceStore.setCoverage(480);
        /*
         * THE SHELF IS MEASURED IN KILOGRAMS NOW, AND THAT IS WHY THE STOCK
         * FIGURE MOVED BY FIFTY.
         *
         * It used to hold 1,400 UNITS of FOOD, where a unit was a person fed
         * for a month. The thirteen goods are kilograms, and one person-month
         * is exactly 50kg of them (consumption.json's reference quantities sum
         * to that), so the same shelf is 70,000kg. Left at 1,400 the shop
         * could stock a tenth of the drinks its customers wanted and delivered
         * 20%% of demand for ever - which is what InfrastructureCheck caught,
         * on a city with roads and a city without scoring exactly alike
         * because both were starved by the shelf rather than by the road.
         */
        convienceStore.setStock(70000);
        convienceStore.makes(Good.GROCERIES, 480);
        convienceStore.uses(Good.GRAINS, 1440);
        convienceStore.uses(Good.BREAD, 1680);
        convienceStore.uses(Good.DAIRY_EGGS, 3840);
        convienceStore.uses(Good.VEGETABLES, 3360);
        convienceStore.uses(Good.FRUIT, 2400);
        convienceStore.uses(Good.MEAT, 2160);
        convienceStore.uses(Good.FISH, 576);
        convienceStore.uses(Good.FATS, 384);
        convienceStore.uses(Good.PROCESSED_MEAT, 480);
        convienceStore.uses(Good.READY_MEALS, 720);
        convienceStore.uses(Good.BAKERY, 720);
        convienceStore.uses(Good.SNACKS, 480);
        convienceStore.uses(Good.DRINKS, 5760);
        convienceStore.setCashCost(442);
        convienceStore.setConstructionPoints(120);
        convienceStore.setConstructionMaterials(17);
        convienceStore.setElectricityConsumption(6);
        convienceStore.setWaterConsumption(1);
        convienceStore.setLandSqFt(5000);
        convienceStore.setRoadLoad(10);
        convienceStore.setJobs(JobType.NO_DIPLOMA, 2);
        convienceStore.setJobs(JobType.DIPLOMA, 3);
        convienceStore.setId(2);
        templates.add(convienceStore);

        BuildingsTemplate smallGroceryStore = new BuildingsTemplate("Small Grocery Store", BuildingType.COMMERCIAL);
        smallGroceryStore.setSector("Retail");
        smallGroceryStore.setCoverage(1600);
        smallGroceryStore.setStock(350000);
        smallGroceryStore.makes(Good.GROCERIES, 1600);
        smallGroceryStore.uses(Good.GRAINS, 4800);
        smallGroceryStore.uses(Good.BREAD, 5600);
        smallGroceryStore.uses(Good.DAIRY_EGGS, 12800);
        smallGroceryStore.uses(Good.VEGETABLES, 11200);
        smallGroceryStore.uses(Good.FRUIT, 8000);
        smallGroceryStore.uses(Good.MEAT, 7200);
        smallGroceryStore.uses(Good.FISH, 1920);
        smallGroceryStore.uses(Good.FATS, 1280);
        smallGroceryStore.uses(Good.PROCESSED_MEAT, 1600);
        smallGroceryStore.uses(Good.READY_MEALS, 2400);
        smallGroceryStore.uses(Good.BAKERY, 2400);
        smallGroceryStore.uses(Good.SNACKS, 1600);
        smallGroceryStore.uses(Good.DRINKS, 19200);
        smallGroceryStore.setCashCost(3478);
        smallGroceryStore.setConstructionPoints(800);
        smallGroceryStore.setConstructionMaterials(128);
        smallGroceryStore.setElectricityConsumption(35);
        smallGroceryStore.setWaterConsumption(6);
        smallGroceryStore.setLandSqFt(40000);
        smallGroceryStore.setRoadLoad(55);
        smallGroceryStore.setJobs(JobType.NO_DIPLOMA, 15);
        smallGroceryStore.setJobs(JobType.DIPLOMA, 10);
        smallGroceryStore.setJobs(JobType.COLLEGE_BUSINESS, 2);
        smallGroceryStore.setId(5);
        templates.add(smallGroceryStore);

        //Industrial Buildings
        /* =====================================================================
           WHAT A LIGHT-INDUSTRY WORKER MAKES IN A MONTH

           Jerus, 2026-09-10: "min wage i had to lower it like in game cause all
           the industries were bankrupt via wages while the entire populaition
           was becoming rich." He was right that they were bankrupt and right to
           lower it; the wages were not the fault.

           Measured on his month-1124 save, the sector's income statement:

             revenue      1,965,209        payroll   1,467,035   = 74.7%
             operating income  +328,446    interest   -932,223

           Operating income was POSITIVE. What killed INDUSTRY was debt service,
           not pay - see the note in DebtManager. But 74.7% of revenue going out
           as wages is why it had no room to carry any debt at all, and why
           doubling the wage back to its default turned +328,446 into -1,070,000
           and made the sector unbuildable. Three anchors, taken separately, all
           say the same thing about output per worker:

             PAYROLL SHARE. US food manufacturing pays about $85bn of wages on
             about $1,000bn of shipments - 8.5%, or 11% counting all
             compensation. Retail here runs 22.5%, heavy industry 11.9%, mining
             29.4%: every other sector in this game is already in its real band.
             Only this one is not, and closing 74.7% to ~15% needs 4.2x.

             EMPLOYMENT SHARE. Food manufacturing employs 0.5% of the US
             population, consumer manufacturing as a whole about 1.4%. His city
             ran 810 industry jobs against 34,649 people - 2.3%, or 4.3x the
             food figure.

             TONNES PER WORKER. A unit here feeds one person for about two
             months (16,620 units a month fed 34,649 people), so at ~70kg of
             food a person it is about 0.146 tonnes. A plant at 6,000 units was
             therefore doing 10,500 tonnes a year with 270 staff - 39 tonnes a
             head, against roughly 235 in US food manufacturing. 6x.

           4.2, 4.3 and 6. Taking the middle at FIVE, and applying it to output
           rather than to the wage bill, because the wage table is the one thing
           in this game that is already on real published figures (see PayTier)
           and the output was never anchored to anything at all.

           At 5x, one plant's payroll is 8% of its revenue at the import price
           and 14% at the price the local market has actually been clearing at -
           both inside the real band - and it stays under 30% at DOUBLE the
           current wage, which is what makes the minimum-wage dial usable again.

           The jobs are UNCHANGED. A plant of this size and staffing was not
           over-manned; it was producing about a fifth of what a plant that size
           produces. A city needs fewer of them now, which is the correct
           consequence and not a side effect to be tuned away.

           THE WAREHOUSE MOVES WITH IT, and has to. `capacity` on an industrial
           template is storage, and IndustrialHandler.trimInventory() WRITES OFF
           whatever will not fit - so a plant making five times as much into the
           same shed destroys most of it every month. Raising output alone left
           the fixture city importing 4,186k where it used to import 1,344k and
           exporting 566k where it used to export 5,545k: it had turned a food
           exporter into a food importer by giving it more food. ForeignCheck
           caught it on the trade balance, which is what that assertion is for.
           Both sheds keep the months of stock they held before - three for the
           plant, two and three quarters for the mill.
           ===================================================================== */
        /*
         * THE INDUSTRIAL BAKERY, WHICH USED TO BE A TEXTILE MILL THAT MADE FOOD.
         *
         * It was a copy-paste: a textile mill with a food line on it, and
         * nobody noticed for as long as "food" was one good. When the shelf
         * was itemised on 2026-09-15 the line had to name a real product, and
         * a mill that turns crops into cloth does not exist. Jerus's call: it
         * is a bakery, and the plant below is the small one.
         *
         * THE ID IS KEPT. Deleting building 3 would have orphaned every save
         * that contains one - saves are keyed by id and the catalog says so.
         * A rename costs nothing and a deletion costs somebody's city.
         *
         * NOTE FOR A BALANCE PASS, NOT TOUCHED HERE: building 7 below is 48%
         * of this one's cash cost, half its land and 83% of its jobs, and it
         * out-produces it. That was true before this change and is not part of
         * it.
         */
        BuildingsTemplate texttileMill = new BuildingsTemplate("Industrial Bakery", BuildingType.INDUSTRIAL);
        texttileMill.setSector("Industry");
        texttileMill.setStock(829000);
        texttileMill.setCashCost(18717);
        texttileMill.setConstructionPoints(1800);
        texttileMill.setConstructionMaterials(347);
        /*
         * BREAD AND THE THINGS NEXT TO IT ON THE COUNTER, SPLIT SEVEN TO THREE
         * - roughly the 3.5kg and 1.5kg a person eats of each in a month.
         *
         * THESE OVENS MADE NOTHING FOR ONE BATCH, and the reason was the
         * engine rather than the trade. getMarginalCostPerUnit() divided the
         * whole line's electricity, water and input bill by ONE good's output,
         * so a plant with two outputs was charged its entire cost twice over
         * and neither cleared its own marginal cost: 858,000kg of nameplate
         * capacity and zero produced, while the city imported bread beside it.
         * Every BUILDING in this game makes one good, which is what made this
         * look like a new path - but the cost methods are the SECTOR's, and
         * Business Services and Manufacturing have been quietly charging each
         * of their goods the whole line's bill since they shipped.
         * Sector.costShareOf() splits it now, for all three.
         *
         * 52.5% of the crop's mass. THE YIELD IS STRUCK FROM THE MARGIN, NOT
         * THE MILLING: a real wheat-to-bread yield of about 74% gave both
         * ovens a 60% operating margin and made this the most profitable
         * building in the game, which Agriculture's own header records as a
         * bug it held once already. This leaves the crop bill at 29% of
         * revenue - the band every other plant occupies, and where these two
         * sat before they stopped making FOOD.
         */
        texttileMill.makes(Good.BREAD, 213000);
        texttileMill.makes(Good.BAKERY, 91000);
        // 579 tonnes of crops. The mills bought nothing at all until 2026-09-13.
        texttileMill.uses(Good.CROPS, 579);
        texttileMill.setElectricityConsumption(40);
        texttileMill.setWaterConsumption(60);
        texttileMill.setLandSqFt(80000);
        texttileMill.setRoadLoad(40);
        texttileMill.setJobs(JobType.NO_DIPLOMA, 45);
        texttileMill.setJobs(JobType.DIPLOMA, 20);
        texttileMill.setId(3);
        templates.add(texttileMill);

        /* =====================================================================
           A FIFTH OF THE SIZE, EVERYTHING IN PROPORTION. The morning of
           2026-09-10 found the plant under-producing five-fold and raised its
           output to 30,000 with the jobs unchanged - the right productivity,
           at a size the city cannot use: 30,000 units is more than a city of
           twenty thousand eats, so the one plant it owned sat with its shed
           permanently full, set its own price by the surplus, and could never
           be shed because floor(spare / 30,000) is zero when you own one.

           Same output per worker, same cost per unit, same shed-months of
           stock - every figure divided by five, so a city holds three to five
           of these and can shed one. Costed linearly: a real small plant is
           somewhat dearer per unit than a large one, and that is an economy of
           scale for later, not a reason to keep a plant nobody can build.
           ===================================================================== */
        /** The small bakery. Same trade as building 3, on a smaller footprint. */
        BuildingsTemplate foodProcessingPlant = new BuildingsTemplate("Bakery", BuildingType.INDUSTRIAL);
        foodProcessingPlant.setSector("Industry");
        foodProcessingPlant.setStock(996000);
        foodProcessingPlant.setCashCost(8994);
        foodProcessingPlant.setConstructionPoints(700);
        foodProcessingPlant.setConstructionMaterials(166);
        foodProcessingPlant.makes(Good.BREAD, 232000);
        foodProcessingPlant.makes(Good.BAKERY, 100000);
        foodProcessingPlant.uses(Good.CROPS, 632);   // the same 74% yield
        foodProcessingPlant.setElectricityConsumption(24);
        foodProcessingPlant.setWaterConsumption(30);
        foodProcessingPlant.setLandSqFt(40000);
        foodProcessingPlant.setRoadLoad(40);
        foodProcessingPlant.setJobs(JobType.NO_DIPLOMA, 28);
        foodProcessingPlant.setJobs(JobType.DIPLOMA, 24);
        foodProcessingPlant.setJobs(JobType.COLLEGE_ENGINEERING, 2);
        foodProcessingPlant.setId(7);
        templates.add(foodProcessingPlant);

        /* =====================================================================
           THE MATERIALS PLANT MAKES 160 UNITS A MONTH, from 400 (2026-09-10).

           The unit went from $2,000 to $18,000 and the plant's output had to be
           looked at again, because at 400 units it was absurd in both
           directions. At $2,000 it made $800k of material a month with 250
           people on the payroll - $969k a month of wages at the real ladder -
           so it lost money before it paid for power, and nothing ever built
           one. At $18,000, 400 units is $7.2M a month of free material for a
           $60M building: a ten-month payback on something the player buys
           once and keeps for ever.

           WHAT 160 IS. A real building-materials producer turns over about
           1.4x its capital a year, and this one would - $86M on $60M - but it
           does not BUY anything in this model: no cement, no logs, no
           aggregate, no steel, which in a real plant is 55-65% of what it
           sells. So the plant cannot be credited with what it sells; it can be
           credited with what it ADDS, which is the remaining 35-40%. That is
           $30M a year, $2.9M a month, 160 units. Net of wages, power and the
           property tax it returns about 34% a year, which is inside the band
           this game's other businesses run in (a mill 28-55%, a mine ~37%).

           If the plant ever buys its inputs abroad - a real import line on the
           balance of payments - the 400 comes back with them.
           ===================================================================== */
        BuildingsTemplate constructionMaterialsPlant = new BuildingsTemplate("Construction Materials Plant", BuildingType.CONSTRUCTION);
        constructionMaterialsPlant.setSector("Materials");
        constructionMaterialsPlant.setStock(480);
        constructionMaterialsPlant.setCashCost(44904);
        constructionMaterialsPlant.setConstructionPoints(9000);
        constructionMaterialsPlant.setConstructionMaterials(831);
        constructionMaterialsPlant.makes(Good.MATERIALS, 160);
        constructionMaterialsPlant.setElectricityConsumption(200);
        constructionMaterialsPlant.setWaterConsumption(80);
        constructionMaterialsPlant.setLandSqFt(300000);
        constructionMaterialsPlant.setRoadLoad(350);
        constructionMaterialsPlant.setJobs(JobType.NO_DIPLOMA, 160);
        constructionMaterialsPlant.setJobs(JobType.DIPLOMA, 80);
        constructionMaterialsPlant.setJobs(JobType.COLLEGE_ENGINEERING, 10);
        constructionMaterialsPlant.setId(8);
        templates.add(constructionMaterialsPlant);

        BuildingsTemplate constructionDepot = new BuildingsTemplate("Construction Depot", BuildingType.CONSTRUCTION);
        constructionDepot.setSector("Construction");
        constructionDepot.setCashCost(1482);
        constructionDepot.setConstructionPoints(400);
        constructionDepot.setConstructionMaterials(55);
        constructionDepot.makes(Good.BUILDING_WORK, 400);
        constructionDepot.setElectricityConsumption(25);
        constructionDepot.setWaterConsumption(3);
        constructionDepot.setLandSqFt(60000);
        constructionDepot.setRoadLoad(90);
        constructionDepot.setJobs(JobType.NO_DIPLOMA, 35);
        constructionDepot.setJobs(JobType.DIPLOMA, 15);
        constructionDepot.setId(4);
        templates.add(constructionDepot);

        // The Builders' Yard (PT1-M4, id 143): the depot at two fifths, the
        // building every city is founded with (Game.foundingYard()).
        BuildingsTemplate buildersYard = new BuildingsTemplate("Builders' Yard", BuildingType.CONSTRUCTION);
        buildersYard.setSector("Construction");
        buildersYard.setCashCost(593);
        buildersYard.setConstructionPoints(160);
        buildersYard.setConstructionMaterials(22);
        buildersYard.makes(Good.BUILDING_WORK, 160);
        buildersYard.setElectricityConsumption(10);
        buildersYard.setWaterConsumption(1);
        buildersYard.setLandSqFt(24000);
        buildersYard.setRoadLoad(36);
        buildersYard.setJobs(JobType.NO_DIPLOMA, 14);
        buildersYard.setJobs(JobType.DIPLOMA, 6);
        buildersYard.setId(143);
        templates.add(buildersYard);

        // ELECTRICTY buildings
        /* ------------------------------------------------------------------
           THE COAL POWER PLANT, refigured (PW2; spec-electricity 2.3). A 325 MW
           unit, kept, at EIA's new coal plant, $3,271 a kW in 2023 dollars
           [S8]: $1.06B all-in, 776,914 of cash at the Wind Farm's old cash
           per dollar (HY1's rule, 23,240 for $31.8M), its points the old coal
           plant's points to cash (120,000 over 1,071,816) and its materials
           1.85% of cash. Available 85% (NETL's design capacity factor [S9]):
           325,000 kW x 0.85 x 730 / 720 = 280,087 a month on average. 200
           acres (400 for 650 MW [S10]), 60 months to build [S10]. It draws
           its cooling once-through from the sea, a lake or a river the city
           owns (cooling(), refused NO_WATER without one) and takes nothing
           from the city's water: a tower would consume 500 gallons a MWh
           [S5], 10,085 units a month, more than the city's fresh limit could
           carry. Its posts and its own load are kept.
           ------------------------------------------------------------------ */
        BuildingsTemplate coalPowerplant = new BuildingsTemplate("Coal Power Plant", BuildingType.ELECTRICITY)
                .setSince(1900)                     // a kind since before 1900; a 325 MW unit first ran in 1960 (Eddystone)
                .setCashCost(776914)                // $1.06B all-in at $3,271/kW
                .setConstructionPoints(86983)       // the old coal plant's points to cash
                .setConstructionMaterials(14373)    // 1.85% of cash
                .setProduction1(280087)             // 325 MW, available 85%
                .setNameplate(325000)
                .setFuel("THERMAL_COAL")
                .setHeatRate(8490)                  // Btu a kWh, 40.2% [S8]
                .setVariableUpkeep(9.37)            // $ a MWh [S8]
                .setCooling(true)                   // once-through on owned water
                .setBuildMonths(60)                 // [S10]
                .setElectricityConsumption(15)
                .setWaterConsumption(0)             // its cooling is the owned water's, not the city's
                .setLandSqFt(8712000)               // 200 acres [S10]
                .setRoadLoad(120)
                .setJobs(JobType.NO_DIPLOMA, 40)
                .setJobs(JobType.DIPLOMA, 20)
                .setJobs(JobType.COLLEGE_ENGINEERING, 6)
                .setJobs(JobType.UNIV_SCIENCE, 2)
                .setId(9);

        templates.add(coalPowerplant);

        /* ---------------------------- WIND ----------------------------
           Jerus, 2026-09-09: "a windmill or windmill farm, or you think better
           no? Cause cost wise its trash right."

           It is not trash - it is the cheap one, and that was the whole problem
           with adding it. EIA AEO2025 puts onshore wind at $1,489/kW against
           ultra-supercritical coal at $4,103/kW, both in 2023 dollars. Derate
           for capacity factor (wind ~40%, coal ~85%) and wind is still about a
           quarter cheaper per unit of energy actually DELIVERED, before coal
           buys a single tonne of fuel.

           WHICH IS EXACTLY WHY IT COULD NOT SIMPLY BE CHEAPER POWER. A building
           that wins on every axis makes the other one dead, and this project
           has spent two days digging out of that: Low-Rise Apartments were
           never built because the cost ladder was inverted, and Studio
           Apartments sat in the backlog as "strictly dominated" for months.

           So it loses on the two axes the model already has, and needs no new
           mechanic for either:

             LAND. NREL's direct-impact figure for wind is about 1.85 acres per
             MW - the pads, the access roads and the substation, which is what a
             city actually has to buy; the rest of a wind lease stays farmland.
             At 2 acres/MW this farm sits on 40 acres for 8,100 units of power,
             where the Coal Power Plant sits on 46 acres for 280,000. That is
             roughly THIRTY TIMES the ground per unit, and this game has a land
             market whose price climbs with the city ($0.46/sq ft at founding,
             about $46 in a big one). The crossover lands near $8.50/sq ft: wind
             wins on cheap ground and loses on dear ground, which is a band,
             exactly like the three roads.

             JOBS. A coal plant here employs 68. Real wind O&M is about 0.2-0.3
             permanent jobs per MW, so a 20 MW farm is a handful of turbine
             technicians - seven, generously. This city wants employers, and
             this is not one.

           AND IT IS THE SMALL PLANT THE GAME HAS BEEN MISSING. The 4,000-month
           playtest sat at 2-3% power utilisation for its entire life, because a
           325 MW coal plant is the only generator in the game and a city of
           77,000 needs a fraction of one. This farm is 20 MW, $31.8M and 1,800
           construction points - a founding city can buy it in money AND in
           time, where the coal plant is 300 months of a founding yard.

           NO INTERMITTENCY SYSTEM, deliberately. The capacity factor is baked
           into production1 the same way the coal plant's 85% already is:
           20 MW x 40% x 730 hours = 5.84 GWh a month, and one electricity unit
           is 720 kWh a month (derived from the Steel Foundry's documented
           450 kWh a tonne - see RealismCheck). Weather and storage are a
           different game.
           ------------------------------------------------------------------ */
        // PW2 refigured it (spec-electricity 2.3): EIA's $1,712 a kW [S1], 33.8% a year [S3], 2 posts (wind employs
        // 21.8 a TWh [S13] x 0.059 TWh), 36 months to build [S1]; land and nameplate kept. The weather is PW1's
        // dispatch (PowerDispatch.windAt()); the paragraphs above are its first day, 2026-09-09.
        BuildingsTemplate windFarm = new BuildingsTemplate("Wind Farm", BuildingType.ELECTRICITY)
                .setSince("E16")
                .setCashCost(25023)                 // $34.2M all-in at $1,712/kW
                .setConstructionPoints(2802)        // the coal plant's old points to cash
                .setConstructionMaterials(463)      // 1.85% of cash
                .setProduction1(6854)               // 20 MW at a 33.8% capacity factor
                .setNameplate(20000)
                .setVariable("wind")
                .setBuildMonths(36)                 // [S1]
                .setElectricityConsumption(1)       // its own parasitic load
                .setWaterConsumption(0)             // none, which is half the point
                .setLandSqFt(1742400)               // 40 acres - 2 per MW
                .setRoadLoad(5)
                // Its two posts are the site's turbine technicians, a trade (BLS: wind turbine service technicians enter with a
                // postsecondary nondegree award), not an engineer: one engineering post in two, in a town short of engineers,
                // drew the utilities' pooled fill down by more than the farm adds (WorksFinanceCheck's oracle, PW2).
                .setJobs(JobType.DIPLOMA, 2)
                .setId(41);

        templates.add(windFarm);

        // WATER buildings
        //
        // Costed off a real ~20 MGD conventional treatment plant serving about
        // 100,000 people, which runs ~$95M all-in. As with House, cashCost is
        // only part of that: the materials are bought at market price
        // (22,000 x $2k = $44M) and the labour is paid by the construction
        // sector, so cash covers the equipment, land and engineering.
        //
        // constructionPoints is also the build-time knob. At 44,000 it is
        // roughly a third of the coal plant's 120,000 - a long project, but
        // the city hits the water wall well before it can afford a power
        // plant, so it needs to be reachable sooner.
        BuildingsTemplate waterTreatmentPlant = new BuildingsTemplate("Water Treatment Plant", BuildingType.WATER)
                .setCashCost(65784)
                .setConstructionPoints(44000)
                .setConstructionMaterials(2436)
                .setProduction1(60000) // water output
                // Water and wastewater are typically 2-4% of a city's electrical
                // load. 900 against ~25,000 houses' worth of draw sits in that band.
                .setElectricityConsumption(900)
                .setWaterConsumption(20) // filter backwash and process losses
                .setLandSqFt(800000)
                .setRoadLoad(15)
                .setJobs(JobType.NO_DIPLOMA, 8)
                .setJobs(JobType.DIPLOMA, 14)          // certified operators, the bulk of the crew
                .setJobs(JobType.COLLEGE_ENGINEERING, 4)
                .setJobs(JobType.UNIV_SCIENCE, 3)      // water quality lab
                .setId(10);

        templates.add(waterTreatmentPlant);

        /*
         * THE DESALINATION PLANT (0.7.59, batch J2; spec-land 2.3 and star 8).
         * The water plant's output, crew, ground and road load, drawing the
         * sea, so the fresh water limit does not reach it - and it needs owned
         * sea to stand on (Game.hasCoastFor()). Twice the water plant's cost:
         * seawater reverse osmosis runs two to five times a conventional
         * plant, and the game's plant is already US$5.6M per MGD, so this is
         * US$11M per MGD, the low end. Its power is the honest cost: 2,271,246
         * m3 a month at 3.5 kWh a m3 (the middle of SWRO's 3 to 4) over 730.5
         * hours is 10,880 kW, where the water plant's 900 kW works out at
         * 0.29 kWh a m3, a real conventional figure.
         */
        BuildingsTemplate desalinationPlant = new BuildingsTemplate("Desalination Plant", BuildingType.WATER)
                .setSince("E6")
                .setSource(BuildingsTemplate.Source.SEA)
                .setCashCost(131568)
                .setConstructionPoints(88000)
                .setConstructionMaterials(4872)
                .setProduction1(60000)
                .setElectricityConsumption(10880)
                .setWaterConsumption(20)
                .setLandSqFt(800000)
                .setRoadLoad(15)
                .setJobs(JobType.NO_DIPLOMA, 8)
                .setJobs(JobType.DIPLOMA, 14)
                .setJobs(JobType.COLLEGE_ENGINEERING, 4)
                .setJobs(JobType.UNIV_SCIENCE, 3)
                .setId(73);

        templates.add(desalinationPlant);

        /* ------------------------------ STEEL ------------------------------
           Real electric-arc ratios, on a deliberately small plant: 1.1 tonnes
           of scrap per tonne of steel, about 450 kWh a tonne, a couple of cubic
           metres of make-up water a tonne.

           ON SCRAP SINCE 0.7.120 (batch I3; Jerus's Q4, "split";
           materials-chains-research.md 2.4): id 11, the Steel Foundry until
           then, is the Electric Arc Furnace, and both furnaces take SCRAP,
           which until then was IRON's import price. Their consumables are the
           study's running cost less wages, power and water - electrodes,
           refractories and alloys, about D$20 a tonne: 187k a month for the
           furnace, 708k for the mill, at the game's founding wages and
           tariffs. At steel's world price (.650 / .470) they earn -0.5% of
           their cost a month on imported scrap exporting, 0.2% and 0.4%
           replacing imported steel, 0.7% and 1.0% on the city's own scrap
           (the study's 2.5): thin, and left as they are (its 10.2).

           Until then: scrap in at $400 a tonne, steel out at $500 - a $100
           conversion margin, roughly half what a real mill clears, because a
           small distant producer is a price taker at both ends. They were
           here to employ people. The city's return is the payroll, the wage
           tax on it, and everything those wages buy.
           ------------------------------------------------------------------ */
        BuildingsTemplate steelFoundry = new BuildingsTemplate("Electric Arc Furnace", BuildingType.HEAVY_INDUSTRY)
                .setSince("PE1")
                .setCashCost(22471)
                .setConstructionPoints(1400)
                .setConstructionMaterials(416)
                .setSector("Heavy Industry")
                .makes(Good.STEEL, 1200)            // tonnes of steel a month
                .uses(Good.SCRAP, 1320)             // tonnes of scrap that takes
                .setElectricityConsumption(750)
                .setWaterConsumption(65)
                .setConsumables(24.13)              // 187 - 152.12 wages - 7.5 power - 3.25 water
                .setLandSqFt(90000)
                .setRoadLoad(110)
                .setJobs(JobType.NO_DIPLOMA, 22)
                .setJobs(JobType.DIPLOMA, 12)
                .setJobs(JobType.COLLEGE_ENGINEERING, 4)
                .setId(11);

        templates.add(steelFoundry);

        BuildingsTemplate steelMiniMill = new BuildingsTemplate("Steel Mini-Mill", BuildingType.HEAVY_INDUSTRY)
                .setSince("E13")
                .setCashCost(89864)
                .setConstructionPoints(9000)
                .setConstructionMaterials(1664)
                .setSector("Heavy Industry")
                .makes(Good.STEEL, 6000)
                .uses(Good.SCRAP, 6600)
                // An arc furnace is the largest single electrical load a city
                // this size can build. That is the point of it as a mechanic.
                .setElectricityConsumption(3700)
                .setWaterConsumption(320)
                .setConsumables(119.7)              // 708 - 535.3 wages - 37 power - 16 water
                .setLandSqFt(400000)
                .setRoadLoad(500)
                .setJobs(JobType.NO_DIPLOMA, 70)
                .setJobs(JobType.DIPLOMA, 45)
                .setJobs(JobType.COLLEGE_ENGINEERING, 12)
                .setJobs(JobType.UNIV_SCIENCE, 3)
                .setId(12);

        templates.add(steelMiniMill);

        /* --------------------------- INFRASTRUCTURE ---------------------------
           Roads, as a building, because that is what makes them cost anything.

           A road order goes through the construction sector like everything
           else: it consumes materials, occupies the build queue, and pays the
           builders. That is the whole reason for modelling public works this
           way - it makes them a demand-side lever on a private industry rather
           than a number the player raises for free.

           No jobs, on any of them. Nobody staffs a road; the construction crews
           that build it are already paid, and pretending a highway has an
           operating payroll would put wages in the economy that no employer is
           paying.

           =====================================================================
           THREE ROADS, AND WHY THERE ARE THREE

           Jerus: "one that is construction points cheap to build, but more land
           intensive, one that is land cheap but costly and construction
           intensive." Which is the real engineering trade: you can spend ground,
           or you can spend money and labour to avoid spending ground, and a city
           changes its mind about which it would rather spend as it fills up.

           Before this there was one road, so congestion had exactly one answer
           and the answer got worse as the city grew - the 4,000-month playtest
           ends at 42-71% road throughput with population still climbing, and the
           reason is that the only road on offer eats a quarter of a million
           square feet a time in a city that has run out of room.

           WHAT MAKES THIS THREE CHOICES AND NOT ONE CHOICE WITH DECORATION

           The trap is Studio Apartments: a building that loses to something else
           at every price is not an option, it is a mistake the player can make.
           So these are costed so each one is the cheapest per trip carried
           across a band of land prices, and InfrastructureCheck asserts it -
           at today's materials price the crossovers are about $16.50 and $28.50
           a square foot, against a ground price that starts at $0.70 and climbs
           as the city crowds onto its land (LandMarket, THE CROWDING PREMIUM,
           since 0.7.55; until then with every block owned and every thousand
           residents).

               under $16.50/sq ft ......... Gravel Road
               $16.50 to $28.50/sq ft ..... Paved Road
               over $28.50/sq ft .......... Elevated Highway

           Per 1,000 trips of capacity, which is the only way to compare them:

                              cash   points  materials       land   power
               Gravel        2,000    1,556      2,222    500,000     5.6
               Paved         2,917    3,333      4,167    208,333    33.3
               Elevated      5,333    6,667      5,333     42,000    90.0

           Read across: the gravel road is the cheapest thing in the game to
           BUILD and the most expensive to FIND ROOM FOR; the elevated highway is
           the reverse, twelve times more land-efficient and four times slower to
           put up. The paved road is neither and wins the middle.

           The power column is the third cost and it is deliberate. An elevated
           highway is lit end to end and pumped and signalled; a gravel road is
           lit by headlights. So digging your way out of a land shortage lands
           the bill on the power station instead - which is the point. There is
           no free direction.
           ---------------------------------------------------------------- */

        /*
           The cheap one. Grade a strip, lay aggregate, and let it be wide -
           which is exactly why it needs half a million square feet for 900
           trips. Two thirds less construction work than a paved road per trip
           carried, and two and a half times the ground.
        */
        BuildingsTemplate gravelRoad = new BuildingsTemplate("Gravel Road", BuildingType.INFRASTRUCTURE)
                .setCapacity(900)
                .setCashCost(2326)
                .setConstructionPoints(1400)
                .setConstructionMaterials(193)
                .setElectricityConsumption(5)   // barely lit
                .setLandSqFt(450000)
                .setRoadLoad(0)                 // a road does not drive on itself
                .setRepairsPerYear(.03)         // its own repairs, 0.7.103: buildings.json's "repairs"
                .setId(29);

        templates.add(gravelRoad);

        /*
           The one that was here first. Its TOTAL is unchanged - $13.5M, about
           1.7x a real figure, held there on purpose so the three bands below
           stay where three-roads.md put them.

           Deliberately materials-heavy and cash-light next to the power plant:
           a road is mostly aggregate and labour, not equipment. Sixty percent
           of it is material - 450 units at $18,000 is $8.1M against $5.4M of
           cash - which means the first road a city needs is also the thing
           that makes the materials plant worth building.

           Renamed from "Road Network" when it stopped being the only road. The
           id is untouched, so every existing save loads it into the same slot -
           saves key on id, never on the name.
        */
        BuildingsTemplate pavedRoad = new BuildingsTemplate("Paved Road", BuildingType.INFRASTRUCTURE)
                .setCapacity(1200)              // road capacity provided
                .setCashCost(5400)
                .setConstructionPoints(4000)
                .setConstructionMaterials(450)
                .setElectricityConsumption(40)  // street lighting and signals
                .setLandSqFt(250000)
                .setRoadLoad(0)                 // a road does not drive on itself
                .setFreightGrade(.35)           // kerbed and signalled; a lorry still stops at junctions
                .setRepairsPerYear(.02)         // its own repairs, 0.7.103: buildings.json's "repairs"
                .setId(13);

        templates.add(pavedRoad);

        /*
           The expensive one, and the only road a built-out city can still put
           up. 63,000 square feet is a column every so often instead of a
           right-of-way - a quarter of a paved road's footprint for a quarter
           more capacity.

           10,000 construction points is several months of the entire city's
           output, and that is meant: being out of room is a late-game problem,
           and a late-game city has builders idle and nothing urgent to point
           them at. It stays inside the existing 12-month order cap.
        */
        BuildingsTemplate elevatedHighway = new BuildingsTemplate("Elevated Highway", BuildingType.INFRASTRUCTURE)
                .setCapacity(1500)
                .setCashCost(9600)
                .setConstructionPoints(10000)
                .setConstructionMaterials(800)
                .setElectricityConsumption(135) // lit, pumped and signalled end to end
                .setLandSqFt(63000)
                .setRoadLoad(0)                 // a road does not drive on itself
                .setFreightGrade(1.0)           // grade-separated: no junction shares it
                .setRepairsPerYear(.0125)       // its own repairs, 0.7.103: buildings.json's "repairs"
                .setId(30);

        templates.add(elevatedHighway);

        /* ===================================================================
           THE THINGS THAT CARRY PEOPLE (2026-09-16)

           The land ladder these sit on was already in this file and nobody had
           pointed at it. Per unit of capacity:

             Gravel Road        500 sq ft      $2.58
             Paved Road         208            $4.50
             Elevated Highway    42            $6.40

           Twelve times the capacity per acre for two and a half times the
           price. Transit is the same trade taken two rungs further, which is
           what makes it the answer to the thing that actually stops a mature
           city: land at eighty-eight percent with nothing built for a decade.

           THEY ARE PUBLIC. Jerus: "transit is public, so thats the
           government." The city builds them, the city pays for them, and the
           fare is the player's to set - see TaxPolicy. Roads work exactly this
           way already and have since they were buildings.

           AND THEY CARRY NOTHING BUT PEOPLE, which is not a limitation to be
           designed around but the point: a city cannot solve an ore problem
           with a tram. See InfrastructureManager and Traffic.
           =================================================================== */

        /*
         * BUS NETWORK. Depots, shelters and the buses themselves - and it runs
         * on the road, which is why it is the one transit mode with a road load
         * of its own. The cheapest way to move people and the one that helps
         * least when the streets are already full, which is exactly what a bus
         * is.
         */
        BuildingsTemplate busNetwork = new BuildingsTemplate("Bus Network", BuildingType.INFRASTRUCTURE)
                .setTransitCapacity(2500)
                .setCashCost(12000)
                .setConstructionPoints(2200)
                .setConstructionMaterials(280)
                .setElectricityConsumption(60)
                .setWaterConsumption(12)
                .setLandSqFt(20000)             // a depot and a few hundred shelters
                .setRoadLoad(120)               // the buses are on the road too
                .setJobs(JobType.NO_DIPLOMA, 210)
                .setJobs(JobType.DIPLOMA, 40)
                .setId(59);

        templates.add(busNetwork);

        /*
         * LIGHT RAIL. Its own right of way at street level: eight times a bus
         * network's capacity on twice the land and five times the money, and
         * it is not in traffic. The middle rung, and the first one that is
         * cheaper per rider than it is per acre.
         */
        BuildingsTemplate lightRail = new BuildingsTemplate("Light Rail Line", BuildingType.INFRASTRUCTURE)
                .setTransitCapacity(8000)
                .setCashCost(64000)
                .setConstructionPoints(14000)
                .setConstructionMaterials(1900)
                .setElectricityConsumption(420)
                .setWaterConsumption(20)
                .setLandSqFt(45000)
                .setRoadLoad(30)                // stations and the vans that service them
                .setJobs(JobType.NO_DIPLOMA, 180)
                .setJobs(JobType.DIPLOMA, 90)
                .setJobs(JobType.COLLEGE_ENGINEERING, 14)
                .setId(60);

        templates.add(lightRail);

        /*
         * METRO LINE. Thirty thousand journeys a month on thirty thousand
         * square feet, which is FIVE HUNDRED TIMES a gravel road's capacity per
         * acre for four times its price per rider. The whole ladder in one
         * building: a city that has run out of ground and not out of money
         * builds this, and a city with ground to spare never should.
         */
        BuildingsTemplate metro = new BuildingsTemplate("Metro Line", BuildingType.INFRASTRUCTURE)
                .setTransitCapacity(30000)
                .setCashCost(320000)
                .setConstructionPoints(62000)
                .setConstructionMaterials(9400)
                .setElectricityConsumption(1850)
                .setWaterConsumption(90)
                .setLandSqFt(30000)             // entrances and vents; the rest is underneath
                .setRoadLoad(60)
                .setJobs(JobType.NO_DIPLOMA, 520)
                .setJobs(JobType.DIPLOMA, 260)
                .setJobs(JobType.COLLEGE_ENGINEERING, 48)
                .setId(61);

        templates.add(metro);

        /* ------------------------------- RAIL -------------------------------
           Freight rail, and the first thing the city does NOT build.

           Jerus: "you build roads obviously but rail is its own sector... it
           wants and will do everything possible to stay profitable and maximize
           profits", and "no at first, rail doesnt even build, everything is
           exported by truck, which is obviously more expensive and road
           demanding." So these are financed by the investor against a business
           case like a steel mill, they are owned by sectors.Freight, and a city
           that never builds one trades exactly as it always did.

           WHAT ONE IS WORTH, AT THE PLAYTEST'S OWN NUMBERS. The 4,000-month
           city ships 1,166,821 tonnes a month across its boundary - 99.7% of it
           bulk, and 97% of that steel in and fabricated steel out - and pays
           $372m of freight on it against a GDP of $592m. A lorry charges about
           $319 a tonne. At 60% of that a Freight Line's 100,000 tonnes is
           $19.1m a month of haulage, which is why these cost what they cost:
           the capital is the only thing standing between a player and the
           whole of that bill.

           THE LADDER IS PER TONNE, like every other ladder in this catalogue.
           $5,600 of capital per tonne a month on a spur, $5,200 on a line,
           $4,960 on a terminal - bigger is cheaper, and bigger is also 1,482
           posts, which is the largest single hiring commitment in the game.

           AND THEY ARE ENORMOUS ON THE GROUND. Seven and a half million square
           feet for a terminal, against two million for a Coal Power Plant, the
           largest thing here before today. That is the trade Jerus asked for:
           rail takes bulk freight off the road and hands back a lot of the land
           it saved, so a city buys track with ground as well as money.

           AND THE LADDER HAS A STATION IN IT SINCE FR7 (2026-10-18). The three
           rungs were once one ladder of tonnes with nothing tying a spur or a
           line to a yard. The Rail Terminal is now a STATION (stationTonnes), a
           fourth building, the Rail Depot (id 141, at the end of this catalogue
           because ids are permanent), is the small one, and the Rail Spur is a
           SIDING into one works: tonnes are railed through stations, except
           bulk at a siding (sectors.Freight, THE STATIONS).
           ------------------------------------------------------------------ */

        /*
         * RAIL SPUR. A siding, a small yard and enough track to reach it - what
         * a city lays when its first mill starts shipping and the lorries are
         * charging the world's price to move it.
         */
        BuildingsTemplate railSpur = new BuildingsTemplate("Rail Spur", BuildingType.RAIL)
                .setSector("Freight")
                .setRailCapacity(50000)         // tonnes across the boundary a month
                .setSiding(true)                // a siding into one works (FR7): bulk rides it without a station
                .setCashCost(140000)
                .setConstructionPoints(21000)
                .setConstructionMaterials(4500)
                .setElectricityConsumption(600)
                .setWaterConsumption(30)
                .setLandSqFt(700000)
                // Mostly the drayage between the siding and the works, which is
                // still a lorry - see Freight's header and BuildingsTemplate.loadOf.
                .setRoadLoad(500)
                .setJobs(JobType.NO_DIPLOMA, 120)
                .setJobs(JobType.DIPLOMA, 45)
                .setJobs(JobType.COLLEGE_ENGINEERING, 8)
                .setId(62);

        templates.add(railSpur);

        /*
         * FREIGHT LINE. Real main line: four times the spur's tonnage for less
         * than four times its money, and the rung a trading city actually lives
         * on.
         */
        BuildingsTemplate freightLine = new BuildingsTemplate("Freight Line", BuildingType.RAIL)
                .setSector("Freight")
                .setRailCapacity(200000)
                .setCashCost(520000)
                .setConstructionPoints(78000)
                .setConstructionMaterials(16500)
                .setElectricityConsumption(2300)
                .setWaterConsumption(110)
                .setLandSqFt(2400000)
                .setRoadLoad(2000)
                .setJobs(JobType.NO_DIPLOMA, 430)
                .setJobs(JobType.DIPLOMA, 165)
                .setJobs(JobType.COLLEGE_ENGINEERING, 30)
                .setId(63);

        templates.add(freightLine);

        /*
         * RAIL TERMINAL. A quarter of a million tonnes a month, 186,000
         * construction points - a year and a half of everything the playtest
         * city can build - and seven and a half million square feet. The
         * biggest single decision in the game.
         */
        BuildingsTemplate railTerminal = new BuildingsTemplate("Rail Terminal", BuildingType.RAIL)
                .setSector("Freight")
                .setRailCapacity(500000)
                .setStationTonnes(500000)       // a station (FR7): the yard where cars from sidings are sorted
                .setCashCost(1240000)
                .setConstructionPoints(186000)
                .setConstructionMaterials(39000)
                .setElectricityConsumption(5600)
                .setWaterConsumption(260)
                .setLandSqFt(5500000)
                .setRoadLoad(4900)
                .setJobs(JobType.NO_DIPLOMA, 1020)
                .setJobs(JobType.DIPLOMA, 390)
                .setJobs(JobType.COLLEGE_ENGINEERING, 72)
                .setId(64);

        templates.add(railTerminal);

        /* --------------------------- AUTOMOTIVE ---------------------------
           The top of the chain, and the biggest payroll on it.

           THE RECIPE IS THE MECHANIC. A car is 3.5 tonnes of fabricated steel
           and 400kg of machinery; a van is 5 and 600; a wagon set is 120 and
           20. Neither input can be bought from the world at any price - see
           Good's header - so every one of these plants is a bet that the city
           already has fabrication shops and a machine works behind it. That is
           the longest dependency in the game: a mine, a mill, a fabricator, a
           machine works, and then this.

           WHAT THE NUMBERS ARE ANCHORED ON. Revenue per worker, against the
           bakeries, exactly as Food Processing was: about $17k a head a month,
           which is where every maker in this catalogue sits. At a mid-band car
           price of $40k an Assembly Plant's five hundred cars is $20m a month
           against 1,180 posts - $16.9k a head - and the parts are $17k a car
           at mid-band prices, about 42% of revenue, falling to 28% in a city
           whose fabricators are competing. That gap IS the cluster reward.

           AND THEY ARE ENORMOUS EMPLOYERS. An Assembly Plant is 1,180 posts,
           the second largest single hiring commitment in the game after a rail
           terminal, and it needs 80% of them staffable before it is ordered.
           A city builds this when it has people, not when it has money.
           ------------------------------------------------------------------ */

        /*
         * VEHICLE WORKS. The small rung: a coachbuilder rather than a
         * production line, and the one a city can put up before it has twelve
         * hundred spare workers.
         */
        BuildingsTemplate vehicleWorks = new BuildingsTemplate("Vehicle Works", BuildingType.AUTOMOTIVE)
                .setSector("Automotive")
                .makes(Good.CARS, 120)                  // cars a month
                .uses(Good.FABRICATED_STEEL, 420)       // 3.5 t a car
                .uses(Good.MACHINERY, 48)               // 400 kg a car
                .uses(Good.LUBRICANTS, 120 * ham.citybuildersim.sectors.Automotive.LUBRICANT_LITRES_A_VEHICLE)   // 0.7.83: 8 L a car
                .setCashCost(15324)
                .setConstructionPoints(1686)
                .setConstructionMaterials(367)
                .setConsumables(1520.7)   // MA3: its industry's purchases (BEA 3361MV) less its recipe's goods, proto.py
                .setElectricityConsumption(600)
                .setWaterConsumption(45)
                .setLandSqFt(500000)
                .setRoadLoad(150)
                .setStock(360)                          // three months on the lot
                .setJobs(JobType.NO_DIPLOMA, 100)
                .setJobs(JobType.DIPLOMA, 55)
                .setJobs(JobType.COLLEGE_ENGINEERING, 13)
                .setJobs(JobType.UNIV_SCIENCE, 2)
                .setId(65);

        templates.add(vehicleWorks);

        /* ===================================================================
           THE LUXURY SHOPS (2026-09-17)

           They make nothing and that is the point. A boutique buys a watch
           from the world and sells it over a counter, and the only thing it
           adds - the only thing this city can be SHORT of - is the counter.
           See Good.LUXURY_TRADE and LuxuryRetail.

           COVERAGE PER DOLLAR IS DELIBERATELY WORSE THAN A GROCER'S. A
           Convenience Store covers 480 people for $442k; a Boutique covers 13
           pieces for $1,180k. Selling somebody a watch takes more floor, more
           staff and more of both per customer than selling them bread, and a
           city that wants to spend its money has to build for it rather than
           have it happen.

           ...AND A POST SELLS ABOUT 1.6 PIECES A MONTH (LQ2). Until
           LX1 a Boutique covered 320 pieces with seven posts, so its payroll
           was 1-2% of its margin where BEA's other retail pays 41.7%; the
           coverage was struck to eight staff. LQ2's lower margin a piece is
           0.537 of LX1's, so coverage rises by 1.86, from 7 to 13, to keep
           payroll over margin at BEA's 41.7%; the building and posts are held
           (LuxuryRetail, WHAT A POST SELLS).
           =================================================================== */
        BuildingsTemplate boutique = new BuildingsTemplate("Boutique", BuildingType.LUXURY)
                .setSector("Luxury Retail")
                .makes(Good.LUXURY_TRADE, 13)           // customers served a month
                .uses(Good.LUXURIES, 13)                // one piece each, bought in
                .setCashCost(1180)
                .setConstructionPoints(190)
                .setConstructionMaterials(26)
                .setElectricityConsumption(9)
                .setWaterConsumption(1)
                .setLandSqFt(6000)
                .setRoadLoad(8)
                .setStock(39)                           // three months on the shelf
                .setJobs(JobType.NO_DIPLOMA, 2)
                .setJobs(JobType.DIPLOMA, 5)
                .setJobs(JobType.COLLEGE_BUSINESS, 1)
                .setId(69);
        boutique.setCoverage(13);
        templates.add(boutique);

        /*
         * ...AND THE BIG ONE. Eleven times the customers on eighteen times
         * the money, so it is the worse buy per dollar at every size: the
         * planner scores coverage x margin over cost (LuxuryRetail.plan()),
         * 149 over $21,600 against the Boutique's 13 over $1,180 (0.0069 a
         * dollar against 0.0110), and reads no
         * city size, so it never chooses one while a Boutique can be staffed;
         * one stands only where something else places it (LX1's notes, a call).
         * Its 91 posts cover 149 pieces a month since LQ2, about 1.6 a post
         * like the Boutique. Both coverages rise by 1.86 as the margin a
         * piece falls to 0.537, retaining BEA's 41.7% payroll share. LX1 had
         * cut it from 4,200 to 80 pieces.
         */
        BuildingsTemplate departmentStore = new BuildingsTemplate("Department Store", BuildingType.LUXURY)
                .setSector("Luxury Retail")
                .makes(Good.LUXURY_TRADE, 149)
                .uses(Good.LUXURIES, 149)
                .setCashCost(21600)
                .setConstructionPoints(2900)
                .setConstructionMaterials(560)
                .setElectricityConsumption(130)
                .setWaterConsumption(18)
                .setLandSqFt(90000)
                .setRoadLoad(70)
                .setStock(447)
                .setJobs(JobType.NO_DIPLOMA, 34)
                .setJobs(JobType.DIPLOMA, 46)
                .setJobs(JobType.COLLEGE_BUSINESS, 9)
                .setJobs(JobType.UNIV_FINANCE, 2)
                .setId(70);
        departmentStore.setCoverage(149);
        templates.add(departmentStore);


        /* ===================================================================
           THE KITCHENS (2026-09-18)

           COVERAGE HERE IS MEALS A MONTH, NOT PEOPLE A MONTH, and every
           arithmetic in this sector turns on the difference. A person eats
           NINETY meals in a month and buys ONE basket, so a Diner's 13,500
           covers a hundred and fifty person-months of food and serves four
           hundred and fifty covers a day. Read as customers it would look
           ninety times the business it is.

           WHAT THEY BUY IS THE REFERENCE BASKET, to the kilogram, scaled to
           the person-months their meals come to: the Convenience Store's
           thirteen lines divided by its 480 and multiplied back up. That is
           not decoration. A meal out REPLACES groceries - Jerus's own rule -
           and it can only replace them honestly if it is made of the same
           food in the same proportions. A restaurant that bought a cheaper
           basket would be feeding people a different meal and the substitution
           underneath the whole sector would be a fiction.

           A KITCHEN IS NOT A WAREHOUSE. Stock is about a month and a half of
           throughput where a shop carries three; food goes off, and a
           restaurant that held a quarter's dinners would be a restaurant
           throwing most of them away.

           AND THE SIZE IS SET BY THE PAYROLL, WHICH IS WHAT CAUGHT THE FIRST
           TRY. The trade's own ratio is food about a third of the ticket and
           labour about another third - so a kitchen's FOOD BILL should be
           about its WAGE BILL, and that is what fixes how many meals a
           building with eight staff has to serve. Measured at the founding
           city's prices, a person-month of food costs $197 and a meal $2.19,
           so eight staff at $30.8k a month need a hundred and fifty
           person-months through the kitchen - 13,500 meals.

           THE FIRST PASS HAD A DINER AT 2,700 MEALS, sized off nothing but a
           guess at what a small restaurant looks like, and it bought $5.9k of
           food a month against $30.8k of wages. It could not have paid them in
           any city at any margin the band allows, and nothing outside
           RestaurantsCheck would have said so. Same lesson as the eleventh
           sector's four calibration passes: revenue per worker is the ratio
           that decides whether a maker survives a city growing up.

           EVEN SIZED PROPERLY THEY ARE THE LOWEST REVENUE-PER-WORKER BUSINESS
           IN THE CATALOGUE - about $12k a head against a Steel Foundry's $34k
           - and that is what a restaurant is. What a city buys here is
           somewhere to eat, and somewhere to eat is mostly people.
           =================================================================== */
        BuildingsTemplate diner = new BuildingsTemplate("Diner", BuildingType.HOSPITALITY)
                .setSector("Restaurants")
                .makes(Good.MEALS, 13500)            // meals served a month
                .uses(Good.GRAINS, 450)
                .uses(Good.BREAD, 525)
                .uses(Good.DAIRY_EGGS, 1200)
                .uses(Good.VEGETABLES, 1050)
                .uses(Good.FRUIT, 750)
                .uses(Good.MEAT, 675)
                .uses(Good.FISH, 180)
                .uses(Good.FATS, 120)
                .uses(Good.PROCESSED_MEAT, 150)
                .uses(Good.READY_MEALS, 225)
                .uses(Good.BAKERY, 225)
                .uses(Good.SNACKS, 150)
                .uses(Good.DRINKS, 1800)
                .setCashCost(1100)
                .setConstructionPoints(280)
                .setConstructionMaterials(40)
                .setElectricityConsumption(22)
                .setWaterConsumption(8)
                .setLandSqFt(5000)
                .setRoadLoad(14)
                .setStock(12000)
                .setJobs(JobType.NO_DIPLOMA, 3)
                .setJobs(JobType.DIPLOMA, 1)
                .setId(71);
        diner.setCoverage(13500);
        templates.add(diner);

        /*
         * ...AND THE ONE A CITY EATS AT. Three times the meals on three and a
         * third times the money, so it is the worse buy per cover until the
         * city is large enough to fill it - the same shape the Department
         * Store takes against the Boutique, and for the same reason.
         */
        BuildingsTemplate restaurant = new BuildingsTemplate("Restaurant", BuildingType.HOSPITALITY)
                .setSector("Restaurants")
                .makes(Good.MEALS, 40500)            // meals served a month
                .uses(Good.GRAINS, 1350)
                .uses(Good.BREAD, 1575)
                .uses(Good.DAIRY_EGGS, 3600)
                .uses(Good.VEGETABLES, 3150)
                .uses(Good.FRUIT, 2250)
                .uses(Good.MEAT, 2025)
                .uses(Good.FISH, 540)
                .uses(Good.FATS, 360)
                .uses(Good.PROCESSED_MEAT, 450)
                .uses(Good.READY_MEALS, 675)
                .uses(Good.BAKERY, 675)
                .uses(Good.SNACKS, 450)
                .uses(Good.DRINKS, 5400)
                .setCashCost(3600)
                .setConstructionPoints(900)
                .setConstructionMaterials(130)
                .setElectricityConsumption(68)
                .setWaterConsumption(24)
                .setLandSqFt(14000)
                .setRoadLoad(42)
                .setStock(36000)
                .setJobs(JobType.NO_DIPLOMA, 8)
                .setJobs(JobType.DIPLOMA, 3)
                .setJobs(JobType.COLLEGE_BUSINESS, 1)
                .setId(72);
        restaurant.setCoverage(40500);
        templates.add(restaurant);

        /*
         * ASSEMBLY PLANT. The real thing: four times the works on four times
         * the money, and the single largest industrial payroll a city of this
         * size can carry.
         */
        BuildingsTemplate assemblyPlant = new BuildingsTemplate("Assembly Plant", BuildingType.AUTOMOTIVE)
                .setSince("PE13")
                .setSector("Automotive")
                .makes(Good.CARS, 500)
                .uses(Good.FABRICATED_STEEL, 1750)
                .uses(Good.MACHINERY, 200)
                .uses(Good.LUBRICANTS, 500 * ham.citybuildersim.sectors.Automotive.LUBRICANT_LITRES_A_VEHICLE)   // 0.7.83: 8 L a car
                .setCashCost(63849)
                .setConstructionPoints(7021)
                .setConstructionMaterials(1531)
                .setConsumables(6336.4)   // MA3: its industry's purchases (BEA 3361MV) less its recipe's goods, proto.py
                .setElectricityConsumption(2600)
                .setWaterConsumption(190)
                .setLandSqFt(1800000)
                .setRoadLoad(610)
                .setStock(1500)
                .setJobs(JobType.NO_DIPLOMA, 415)
                .setJobs(JobType.DIPLOMA, 225)
                .setJobs(JobType.COLLEGE_ENGINEERING, 52)
                .setJobs(JobType.UNIV_SCIENCE, 8)
                .setId(66);

        templates.add(assemblyPlant);

        /*
         * COMMERCIAL VEHICLE PLANT. Vans and trucks - heavier, dearer, and
         * bought by a business rather than a household.
         */
        BuildingsTemplate vanPlant = new BuildingsTemplate("Commercial Vehicle Plant", BuildingType.AUTOMOTIVE)
                .setSector("Automotive")
                .makes(Good.VANS, 150)
                .uses(Good.FABRICATED_STEEL, 750)       // 5 t a van
                .uses(Good.MACHINERY, 90)               // 600 kg a van
                .uses(Good.LUBRICANTS, 150 * ham.citybuildersim.sectors.Automotive.LUBRICANT_LITRES_A_VEHICLE)   // 0.7.83: a car's 8 L a van (star O6)
                .setCashCost(34978)
                .setConstructionPoints(3842)
                .setConstructionMaterials(840)
                .setConsumables(4004.8)   // MA3: its industry's purchases (BEA 3361MV) less its recipe's goods, proto.py
                .setElectricityConsumption(1200)
                .setWaterConsumption(90)
                .setLandSqFt(950000)
                .setRoadLoad(290)
                .setStock(450)
                .setJobs(JobType.NO_DIPLOMA, 195)
                .setJobs(JobType.DIPLOMA, 106)
                .setJobs(JobType.COLLEGE_ENGINEERING, 25)
                .setJobs(JobType.UNIV_SCIENCE, 4)
                .setId(67);

        templates.add(vanPlant);

        /*
         * LOCOMOTIVE WORKS. Four wagon sets a month - a locomotive and what it
         * pulls - and the most expensive single thing anybody in this game
         * sells. The railway's supplier, once the railway needs one.
         */
        BuildingsTemplate locoWorks = new BuildingsTemplate("Locomotive Works", BuildingType.AUTOMOTIVE)
                .setSector("Automotive")
                .makes(Good.ROLLING_STOCK, 4)
                .uses(Good.FABRICATED_STEEL, 480)       // 120 t a set
                .uses(Good.MACHINERY, 80)               // 20 t a set
                .setCashCost(31516)
                .setConstructionPoints(3467)
                .setConstructionMaterials(756)
                .setConsumables(3923.7)   // MA3: its industry's purchases (BEA 3361MV) less its recipe's goods, proto.py
                .setElectricityConsumption(1100)
                .setWaterConsumption(80)
                .setLandSqFt(800000)
                .setRoadLoad(295)
                .setStock(12)
                .setJobs(JobType.NO_DIPLOMA, 180)
                .setJobs(JobType.DIPLOMA, 100)
                .setJobs(JobType.COLLEGE_ENGINEERING, 26)
                .setJobs(JobType.UNIV_SCIENCE, 4)
                .setId(68);

        templates.add(locoWorks);

        /* ------------------------------ MINING ------------------------------
           An iron mine, and the biggest employer in the game.

           The profit is the smaller half of why it exists. 396 jobs against a
           Food Processing Plant's 270 - and population here is capped at jobs
           times 2.25, so one mine is worth about nine hundred residents to a
           city that can house them. The 4,000-month playtest froze every city
           at 297 jobs; a single mine is larger than that whole equilibrium.

           The economics, at the mid-band ore price of $360 a tonne:

               revenue   1,330 t x $360        =  $478.8k
               payroll   300 x $800 + 70 x $1,500 + 6 x $4,000 = $369k
               power     1,200 kW              =   $12k
               water     90 units              =    $4.5k
               ---------------------------------------------
               about $63k a month on an asset costing about $2.2M

           Just under 3% a month, which is a real industrial return. Exporting
           everything instead - a mine in a city with no mills - clears about
           $10k, which is thin but positive: worth building first, much better
           once the mills follow.
           ------------------------------------------------------------------ */
        /*
         * THE MINE IS A VOLUME BUSINESS, AND IT WAS NOT PRICED AS ONE
         *
         * It used to lift 1,330 tonnes a month with 376 people on shift - three
         * and a half tonnes per worker per month, which is not a mine, it is a
         * quarry with a shovel. That single number was what made the whole ore
         * economy marginal: at $290 of cost in every tonne, ore could never be
         * cheap enough to make steel worth building AND dear enough to make the
         * mine worth building. The band had nowhere to sit.
         *
         * 2,500 tonnes for the same crew puts the cost at $159 a tonne, which
         * leaves room underneath it for a floor at $200. That is what lets both
         * halves work at once:
         *
         *   selling every tonne abroad at the floor    NET  $103.5k/month
         *   with one mill next door, ore at $269       NET  $276.0k/month
         *
         * The first of those is the important one. A mine is now profitable with
         * nobody to sell to locally, so an investor will sink one on the strength
         * of the export market alone and the mills follow the ore rather than the
         * other way round.
         *
         * Power and water rise with the tonnage; the workforce, the footprint and
         * the site do not. Same hole in the ground, worked properly.
         *
         * ...AND EIGHT TIMES THE TONNAGE SINCE 0.7.120 (batch I3; Jerus's Q5,
         * 2026-10-08: "20,000 t a month with the same 60 posts, at D$45M";
         * materials-chains-research.md 2.4). 2,500 t was 500 t a post a year
         * against a real 4,800 (Rana Gruber) to 72,000 (Gudai-Darri), and a
         * site of 15 Mt lasted it 500 years. 20,000 t is 4,000 t a post a year,
         * the small end of real; it burns 3 L of diesel a tonne (2-3 real),
         * draws 600 kW and 20 units of water, and buys explosives and wear
         * parts abroad, about D$10 a tonne - the consumables, the study's
         * D$469k a month of running less its wages, power, water and diesel.
         * Its cost is the old one's cash, points and material each x 4.632,
         * D$45M all in, 2.2 years of what it ships abroad; its road load the
         * old one's a tonne. At ore's world price (.115 / .085) it earns 2.7%
         * of its cost a month exporting and 4.1% replacing imported ore (the
         * study's 2.5): a mine is always worth sinking, and the field is the
         * gate (US$0.40 a tonne in the ground, Resource.IRON).
         */
        BuildingsTemplate ironMine = new BuildingsTemplate("Iron Mine", BuildingType.MINING)
                .setCashCost(33749)             // 7,286 x 4.632 (0.7.120): with its points and material, D$45M
                .setConstructionPoints(7411)    // 1,600 x 4.632
                .setConstructionMaterials(625)  // 135 x 4.632
                .setSector("Mining")
                .makes(Good.IRON, 20000)        // tonnes of ore a month (2,500 to 0.7.119)
                .uses(Good.DIESEL, 60000)       // litres: 3 a tonne, to dig and haul
                .setElectricityConsumption(600)
                .setWaterConsumption(20)
                .setConsumables(199.8)          // 469 - 226.2 wages - 6 power - 1 water - 36 diesel
                .setLandSqFt(400000)
                .setRoadLoad(3360)              // every tonne leaves by truck: 420 for 2,500 t, x 8
                .setJobs(JobType.NO_DIPLOMA, 45)
                .setJobs(JobType.DIPLOMA, 12)
                .setJobs(JobType.COLLEGE_ENGINEERING, 3)
                .setSite(Resource.IRON, Deposit.FieldType.HEMATITE, 1, 1)   // one site of a hematite field (0.7.124; ANY from 0.7.110)
                .setId(14);

        templates.add(ironMine);

        /* ------------------------------ FUEL (0.7.62) ------------------------------
           spec-land 2.7. An Oil Well lifts 415 t of crude a month - a hundred
           barrels a day at 7.33 barrels a tonne over 30.44 days - from an owned
           oil site, on a two-acre pad (87,120 sq ft), with three people on it.
           Its road load is the Iron Mine's a tonne (420 for 2,500 t: 70 for 415).
           SINCE 0.7.84 (batch O7; spec-oil 2.6, the research's Q13) ONE POST, a
           diploma's: a real well takes 0.2-0.4 full-time workers [W12], and the
           three were a mine's crew. Its lift declines from the month it opens
           (sectors.Oil, THE WELLS DECLINE), and it stands only on a dry site.

           An Oil Refinery is a modular plant of 2,000 barrels a day: 8,300 t of
           crude a month (2,000 x 30.44 / 7.33), on twenty acres, with 25M L of
           tanks. Its road load is the Steel Mini-Mill's a tonne moved, in and
           out (500 for 12,600 t: 659 for 16,600).

           SINCE 0.7.76 (batch O1) IT MAKES NOTHING OF ITS OWN: it was 8,300,000 L
           of FUEL, a thousand litres a tonne. It is a crude unit, and what its
           crude becomes - petrol, diesel and the rest of the barrel - is the
           sector's slate of it (sectors.Refining, THE SLATE); its tanks are
           shared among the products as its run is.
           ------------------------------------------------------------------------- */
        BuildingsTemplate oilWell = new BuildingsTemplate("Oil Well", BuildingType.MINING)
                .setCashCost(2000)
                .setConstructionPoints(400)
                .setConstructionMaterials(50)
                .setSector("Oil")
                .makes(Good.CRUDE, 415)         // tonnes of crude a month
                .setElectricityConsumption(30)
                .setWaterConsumption(5)
                .setLandSqFt(87120)
                .setRoadLoad(70)
                .setJobs(JobType.DIPLOMA, 1)      // one post since 0.7.84 (two NO_DIPLOMA and one DIPLOMA until then)
                .setSite(Resource.OIL, null, 1, 1)    // one dry oil site (0.7.110)
                .setId(74);

        templates.add(oilWell);

        BuildingsTemplate oilRefinery = new BuildingsTemplate("Oil Refinery", BuildingType.HEAVY_INDUSTRY)
                .setCashCost(60000)
                .setConstructionPoints(30000)
                .setConstructionMaterials(1000)
                .setSector("Refining")
                .uses(Good.CRUDE, 8300)         // tonnes of crude a month; its products are the slate of it
                .setElectricityConsumption(1000)
                .setWaterConsumption(250)
                .setLandSqFt(870000)
                .setRoadLoad(659)
                .setJobs(JobType.NO_DIPLOMA, 50)
                .setJobs(JobType.DIPLOMA, 30)
                .setJobs(JobType.COLLEGE_ENGINEERING, 15)
                .setJobs(JobType.UNIV_SCIENCE, 5)
                .setId(75);
        oilRefinery.setStock(25000000);

        templates.add(oilRefinery);

        /* ------------------- THE REFINERY'S UNITS (0.7.80, batch O4) -------------------
           docs/studies/spec-oil.md 2.3. The Oil Refinery above is the small
           crude unit; the Crude Unit is the large one, 100,000 barrels a day:
           50 of its crude (415,000 t), its road load (32,950) and its tanks
           (1.25B L), D$400M [the research's 2.4], 160 posts, 4,400 kW, 40 ha.

           Behind the crude units, seven kinds of conversion unit in two sizes
           each (sectors.RefineryFlow.Kind), each taking a stream of the crude
           units' run - its feed, in litres a month - and buying nothing:
             - the large unit at the research's 2.4: barrels a day, capital,
               posts, kW and land; the small at one 2,000 b/d plant's stream of
               its feed on medium crude (for alkylation, a small cracking
               unit's cracked gas);
             - feed: barrels a day x 30.44 days x 158.987 L, to the litre;
             - small capital: large x (small / large)^0.485, the exponent
               measured between the Oil Refinery's D$60M at 2,000 b/d and the
               Crude Unit's D$400M at 100,000; the cash cost is the capital,
               the materials a sixtieth of it and the points half, the Oil
               Refinery's own ratios;
             - small posts 10 (the low end of [R5]'s 10-15 operators), the
               skills at the Oil Refinery's 50/30/15/5%, a part post going to
               the largest remainder (on a tie, the less skilled: star O4-4);
             - small power the large unit's x the size ratio [R6], water a
               quarter of a unit a kW (the Oil Refinery's), land the large
               unit's x the capital ratio;
             - no road load and no tanks: the feed comes by pipe from the crude
               units, and what they make goes to the crude units' tanks.
           ------------------------------------------------------------------------- */
        BuildingsTemplate crudeUnit = new BuildingsTemplate("Crude Unit", BuildingType.HEAVY_INDUSTRY)
                .setCashCost(400000)
                .setConstructionPoints(200000)
                .setConstructionMaterials(6667)
                .setSector("Refining")
                .uses(Good.CRUDE, 415000)       // tonnes of crude a month: 50 Oil Refineries' worth
                .setElectricityConsumption(4400)
                .setWaterConsumption(1100)
                .setLandSqFt(4305564)
                .setRoadLoad(32950)
                .setJobs(JobType.NO_DIPLOMA, 80)
                .setJobs(JobType.DIPLOMA, 48)
                .setJobs(JobType.COLLEGE_ENGINEERING, 24)
                .setJobs(JobType.UNIV_SCIENCE, 8)
                .setId(76);
        crudeUnit.setStock(1250000000);
        templates.add(crudeUnit);

        BuildingsTemplate smallReformer = new BuildingsTemplate("Small Reformer", BuildingType.HEAVY_INDUSTRY)
                .setSince("PE27")
                .setCashCost(16200)
                .setConstructionPoints(8100)
                .setConstructionMaterials(270)
                .setSector("Refining")
                .setRefineryUnit(ham.citybuildersim.sectors.RefineryFlow.Kind.REFORMER, 1161495)   // litres of feed a month: 240 b/d
                .setElectricityConsumption(29)
                .setWaterConsumption(7.25)
                .setLandSqFt(64583)
                .setJobs(JobType.NO_DIPLOMA, 5)
                .setJobs(JobType.DIPLOMA, 3)
                .setJobs(JobType.COLLEGE_ENGINEERING, 2)
                .setId(77);
        templates.add(smallReformer);

        BuildingsTemplate reformer = new BuildingsTemplate("Reformer", BuildingType.HEAVY_INDUSTRY)
                .setSince("PE27")
                .setCashCost(108000)
                .setConstructionPoints(54000)
                .setConstructionMaterials(1800)
                .setSector("Refining")
                .setRefineryUnit(ham.citybuildersim.sectors.RefineryFlow.Kind.REFORMER, 58074771)   // litres of feed a month: 12,000 b/d
                .setElectricityConsumption(1450)
                .setWaterConsumption(362.5)
                .setLandSqFt(430556)
                .setJobs(JobType.NO_DIPLOMA, 15)
                .setJobs(JobType.DIPLOMA, 9)
                .setJobs(JobType.COLLEGE_ENGINEERING, 5)
                .setJobs(JobType.UNIV_SCIENCE, 1)
                .setId(78);
        templates.add(reformer);

        BuildingsTemplate smallCrackingUnit = new BuildingsTemplate("Small Cracking Unit", BuildingType.HEAVY_INDUSTRY)
                .setSince("PE11")
                .setCashCost(19782)
                .setConstructionPoints(9891)
                .setConstructionMaterials(330)
                .setSector("Refining")
                .setRefineryUnit(ham.citybuildersim.sectors.RefineryFlow.Kind.CRACKER, 2322991)   // litres of feed a month: 480 b/d
                .setElectricityConsumption(74)
                .setWaterConsumption(18.5)
                .setLandSqFt(121675)
                .setJobs(JobType.NO_DIPLOMA, 5)
                .setJobs(JobType.DIPLOMA, 3)
                .setJobs(JobType.COLLEGE_ENGINEERING, 2)
                .setId(79);
        templates.add(smallCrackingUnit);

        BuildingsTemplate crackingUnit = new BuildingsTemplate("Cracking Unit", BuildingType.HEAVY_INDUSTRY)
                .setSince("PE11")
                .setCashCost(105000)
                .setConstructionPoints(52500)
                .setConstructionMaterials(1750)
                .setSector("Refining")
                .setRefineryUnit(ham.citybuildersim.sectors.RefineryFlow.Kind.CRACKER, 72593464)   // litres of feed a month: 15,000 b/d
                .setElectricityConsumption(2300)
                .setWaterConsumption(575)
                .setLandSqFt(645835)
                .setJobs(JobType.NO_DIPLOMA, 20)
                .setJobs(JobType.DIPLOMA, 12)
                .setJobs(JobType.COLLEGE_ENGINEERING, 6)
                .setJobs(JobType.UNIV_SCIENCE, 2)
                .setId(80);
        templates.add(crackingUnit);

        BuildingsTemplate smallHydrocracker = new BuildingsTemplate("Small Hydrocracker", BuildingType.HEAVY_INDUSTRY)
                .setSince("E7")
                .setCashCost(19035)
                .setConstructionPoints(9518)
                .setConstructionMaterials(317)
                .setSector("Refining")
                .setRefineryUnit(ham.citybuildersim.sectors.RefineryFlow.Kind.HYDROCRACKER, 2322991)   // litres of feed a month: 480 b/d
                .setElectricityConsumption(228)
                .setWaterConsumption(57)
                .setLandSqFt(123428)
                .setJobs(JobType.NO_DIPLOMA, 5)
                .setJobs(JobType.DIPLOMA, 3)
                .setJobs(JobType.COLLEGE_ENGINEERING, 2)
                .setId(81);
        templates.add(smallHydrocracker);

        BuildingsTemplate hydrocracker = new BuildingsTemplate("Hydrocracker", BuildingType.HEAVY_INDUSTRY)
                .setSince("E7")
                .setCashCost(83000)
                .setConstructionPoints(41500)
                .setConstructionMaterials(1383)
                .setSector("Refining")
                .setRefineryUnit(ham.citybuildersim.sectors.RefineryFlow.Kind.HYDROCRACKER, 48395643)   // litres of feed a month: 10,000 b/d
                .setElectricityConsumption(4750)
                .setWaterConsumption(1187.5)
                .setLandSqFt(538196)
                .setJobs(JobType.NO_DIPLOMA, 18)
                .setJobs(JobType.DIPLOMA, 10)
                .setJobs(JobType.COLLEGE_ENGINEERING, 5)
                .setJobs(JobType.UNIV_SCIENCE, 2)
                .setId(82);
        templates.add(hydrocracker);

        BuildingsTemplate smallAlkylationUnit = new BuildingsTemplate("Small Alkylation Unit", BuildingType.HEAVY_INDUSTRY)
                .setSince("PE25")
                .setCashCost(18845)
                .setConstructionPoints(9422)
                .setConstructionMaterials(314)
                .setSector("Refining")
                .setRefineryUnit(ham.citybuildersim.sectors.RefineryFlow.Kind.ALKYLATION, 580748)   // litres of feed a month: 120 b/d
                .setElectricityConsumption(60)
                .setWaterConsumption(15)
                .setLandSqFt(52915)
                .setJobs(JobType.NO_DIPLOMA, 5)
                .setJobs(JobType.DIPLOMA, 3)
                .setJobs(JobType.COLLEGE_ENGINEERING, 2)
                .setId(83);
        templates.add(smallAlkylationUnit);

        BuildingsTemplate alkylationUnit = new BuildingsTemplate("Alkylation Unit", BuildingType.HEAVY_INDUSTRY)
                .setSince("PE25")
                .setCashCost(115000)
                .setConstructionPoints(57500)
                .setConstructionMaterials(1917)
                .setSector("Refining")
                .setRefineryUnit(ham.citybuildersim.sectors.RefineryFlow.Kind.ALKYLATION, 24197821)   // litres of feed a month: 5,000 b/d
                .setElectricityConsumption(2500)
                .setWaterConsumption(625)
                .setLandSqFt(322917)
                .setJobs(JobType.NO_DIPLOMA, 15)
                .setJobs(JobType.DIPLOMA, 9)
                .setJobs(JobType.COLLEGE_ENGINEERING, 5)
                .setJobs(JobType.UNIV_SCIENCE, 1)
                .setId(84);
        templates.add(alkylationUnit);

        BuildingsTemplate smallCoker = new BuildingsTemplate("Small Coker", BuildingType.HEAVY_INDUSTRY)
                .setSince("PE23")
                .setCashCost(18671)
                .setConstructionPoints(9336)
                .setConstructionMaterials(311)
                .setSector("Refining")
                .setRefineryUnit(ham.citybuildersim.sectors.RefineryFlow.Kind.COKER, 2177804)   // litres of feed a month: 450 b/d
                .setElectricityConsumption(68)
                .setWaterConsumption(17)
                .setLandSqFt(191400)
                .setJobs(JobType.NO_DIPLOMA, 5)
                .setJobs(JobType.DIPLOMA, 3)
                .setJobs(JobType.COLLEGE_ENGINEERING, 2)
                .setId(85);
        templates.add(smallCoker);

        BuildingsTemplate coker = new BuildingsTemplate("Coker", BuildingType.HEAVY_INDUSTRY)
                .setSince("PE23")
                .setCashCost(84000)
                .setConstructionPoints(42000)
                .setConstructionMaterials(1400)
                .setSector("Refining")
                .setRefineryUnit(ham.citybuildersim.sectors.RefineryFlow.Kind.COKER, 48395643)   // litres of feed a month: 10,000 b/d
                .setElectricityConsumption(1500)
                .setWaterConsumption(375)
                .setLandSqFt(861113)
                .setJobs(JobType.NO_DIPLOMA, 20)
                .setJobs(JobType.DIPLOMA, 12)
                .setJobs(JobType.COLLEGE_ENGINEERING, 6)
                .setJobs(JobType.UNIV_SCIENCE, 2)
                .setId(86);
        templates.add(coker);

        BuildingsTemplate smallLubePlant = new BuildingsTemplate("Small Lube Plant", BuildingType.HEAVY_INDUSTRY)
                .setCashCost(18019)
                .setConstructionPoints(9010)
                .setConstructionMaterials(300)
                .setSector("Refining")
                .setRefineryUnit(ham.citybuildersim.sectors.RefineryFlow.Kind.LUBE, 2322991)   // litres of feed a month: 480 b/d
                .setElectricityConsumption(360)
                .setWaterConsumption(90)
                .setLandSqFt(215509)
                .setJobs(JobType.NO_DIPLOMA, 5)
                .setJobs(JobType.DIPLOMA, 3)
                .setJobs(JobType.COLLEGE_ENGINEERING, 2)
                .setId(87);
        templates.add(smallLubePlant);

        BuildingsTemplate lubePlant = new BuildingsTemplate("Lube Plant", BuildingType.HEAVY_INDUSTRY)
                .setCashCost(36000)
                .setConstructionPoints(18000)
                .setConstructionMaterials(600)
                .setSector("Refining")
                .setRefineryUnit(ham.citybuildersim.sectors.RefineryFlow.Kind.LUBE, 9679129)   // litres of feed a month: 2,000 b/d
                .setElectricityConsumption(1500)
                .setWaterConsumption(375)
                .setLandSqFt(430556)
                .setJobs(JobType.NO_DIPLOMA, 15)
                .setJobs(JobType.DIPLOMA, 9)
                .setJobs(JobType.COLLEGE_ENGINEERING, 5)
                .setJobs(JobType.UNIV_SCIENCE, 1)
                .setId(88);
        templates.add(lubePlant);

        BuildingsTemplate smallAsphaltUnit = new BuildingsTemplate("Small Asphalt Unit", BuildingType.HEAVY_INDUSTRY)
                .setCashCost(2152)
                .setConstructionPoints(1076)
                .setConstructionMaterials(36)
                .setSector("Refining")
                .setRefineryUnit(ham.citybuildersim.sectors.RefineryFlow.Kind.ASPHALT, 2177804)   // litres of feed a month: 450 b/d
                .setElectricityConsumption(9)
                .setWaterConsumption(2.25)
                .setLandSqFt(85792)
                .setJobs(JobType.NO_DIPLOMA, 5)
                .setJobs(JobType.DIPLOMA, 3)
                .setJobs(JobType.COLLEGE_ENGINEERING, 2)
                .setId(89);
        templates.add(smallAsphaltUnit);

        BuildingsTemplate asphaltUnit = new BuildingsTemplate("Asphalt Unit", BuildingType.HEAVY_INDUSTRY)
                .setCashCost(5400)
                .setConstructionPoints(2700)
                .setConstructionMaterials(90)
                .setSector("Refining")
                .setRefineryUnit(ham.citybuildersim.sectors.RefineryFlow.Kind.ASPHALT, 14518693)   // litres of feed a month: 3,000 b/d
                .setElectricityConsumption(60)
                .setWaterConsumption(15)
                .setLandSqFt(215278)
                .setJobs(JobType.NO_DIPLOMA, 5)
                .setJobs(JobType.DIPLOMA, 3)
                .setJobs(JobType.COLLEGE_ENGINEERING, 2)
                .setId(90);
        templates.add(asphaltUnit);

        /* ----------------------- THE FILLING STATION (0.7.83) -----------------------
           Jerus (2026-10-08): "fuel isnt cheap, we are going to add another
           building, the pump ... its owned by grocery stores". The grocers'
           forecourt - the fuel-only kiosk of runs/research-pump.md 7, since the
           shop beside it is the grocery store already in the game: US$0.5M
           all in ([16]'s fuel-only kiosk, $0.25-1.8M; the research's estimate),
           split as the Convenience Store's cash and material are (star O6); three
           posts (the research's 2-4 for a fuel-only kiosk, est.); 4,000 m2 of
           ground, an acre ([18]: 0.4 ha the common plot); 350,000 litres a month
           at its typical throughput ([6][14][20]: 288,000-310,000 average, range
           200,000-600,000). Power, water and road load are the Convenience
           Store's (star O6: the research gives none). It sells what Retail
           draws at wholesale; see sectors.Retail, THE FORECOURTS.
           ---------------------------------------------------------------------------- */
        BuildingsTemplate fillingStation = new BuildingsTemplate("Filling Station", BuildingType.COMMERCIAL)
                .setSince("PB1")
                .setSector("Retail")
                .setCashCost(302)
                .setConstructionPoints(80)
                .setConstructionMaterials(11)
                .setElectricityConsumption(6)
                .setWaterConsumption(1)
                .setLandSqFt(43056)
                .setRoadLoad(10)
                .setPumpLitres(350000)
                .setJobs(JobType.NO_DIPLOMA, 2)
                .setJobs(JobType.DIPLOMA, 1)
                .setId(91);
        templates.add(fillingStation);

        /* ------------------ THE TANK FARM AND THE STRATEGIC RESERVE (0.7.85) ------------------
           Batch O8 (docs/studies/spec-oil.md 2.8; the research's 4.5 and Q14).
           A tank farm of 500,000 m3 - 500,000,000 litres of room, about 3.1M
           barrels - on 10 ha ([P13]: 27 ha of tanks for 1.3M m3; 1,076,391 sq
           ft), for D$190M (the research's estimate at US$60 a barrel of room,
           star; the one figure found, Edmonton's Base Line Terminal at about
           $150 a barrel all in [S1], is its upper bound), split as the
           refiners' units are (O4): the cash cost the capital, material a
           sixtieth of it and points a half, id 75's ratios. Ten posts (est.,
           spec-oil 6), in the units' mix, 5/3/2. No power, water or road load:
           the research gives none, and the crude it holds is the crude units'
           own, moved by their pumps and their lorries (star).
             - The TANK FARM is the refiners' (sectors.Refining, THE TANK FARM):
               with one standing they keep a month of their crude units' crude
               on hand, and their products share the rest of the room.
             - The STRATEGIC RESERVE is the city's, with the same tanks, ground
               and price, and no posts (star O8-2: the treasury pays a crew only
               in its five services, and a post nobody pays would be wages from
               nowhere): the city fills it with crude and releases it in the
               month's crude market (StrategicReserve).
           ------------------------------------------------------------------------------------------ */
        BuildingsTemplate tankFarm = new BuildingsTemplate("Tank Farm", BuildingType.HEAVY_INDUSTRY)
                .setSector("Refining")
                .setCashCost(190000)
                .setConstructionPoints(95000)
                .setConstructionMaterials(3167)
                .setElectricityConsumption(0)
                .setWaterConsumption(0)
                .setLandSqFt(1076391)
                .setJobs(JobType.NO_DIPLOMA, 5)
                .setJobs(JobType.DIPLOMA, 3)
                .setJobs(JobType.COLLEGE_ENGINEERING, 2)
                .setId(92);
        tankFarm.setStock(500000000);   // litres of tank room: 500,000 m3
        templates.add(tankFarm);

        BuildingsTemplate strategicReserve = new BuildingsTemplate("Strategic Reserve", BuildingType.HEAVY_INDUSTRY)
                .setCashCost(190000)
                .setConstructionPoints(95000)
                .setConstructionMaterials(3167)
                .setElectricityConsumption(0)
                .setWaterConsumption(0)
                .setLandSqFt(1076391)
                .setId(93);
        strategicReserve.setStock(500000000);   // litres of crude: 429,185 t
        templates.add(strategicReserve);

        /* ---------------------------- THE PORTS (0.7.86) ----------------------------
           Batch O9 (docs/studies/spec-oil.md 2.9; the research's 4.1 and Q9).
           Four sea terminals, the city's (no sector), each one berth of one
           kind of cargo (as O9 made it; SL1, below, gave each several) on
           owned coast (Game.hasCoastFor()), its tonnes a year
           (Ports): a Tanker Terminal 3.25 Mt [P1][P2], D$96M [P11], 7 posts
           [P13][P28], 4 ha (est.); a Bulk Terminal 27.5 Mt [P3][P5], D$2,310M
           (US$84 a tonne-year [P3]), 234 posts [P22], 22 ha [P14]; a
           Container Terminal 0.75M TEU at 9 t [P6][P7][P43], D$461M [P7],
           585 posts [P25][P26], 20 ha [P15]; a General Cargo Terminal 0.45 Mt
           [P6][P8], D$70M [P9], 11 posts [P27], 1 ha [P12]. Split as the
           refiners' units are (O4): the cash cost the capital, material a
           sixtieth and points a half. The posts in a Rail Terminal's mix (a
           freight terminal: 1,020 / 390 / 72), by largest remainder (O4-4).
           No power, water or road load: the research gives none (star).
           FR3 (2026-10-19, docs/queue/FR3.md 2): a fifth, the BULK BERTH (id
           142, after FR2's 139-140; FR7 takes 141), a small grab-worked dry
           bulk quay, 2.5 Mt a year, D$60M, 27 posts, 2 ha, that takes
           Handysize and Supramax only; the Bulk Terminal takes Panamax and
           Capesize ("ships" in its port line), and the dry bulk calls are
           made in the classes of the largest berth standing.
           SL1 (2026-10-28; Jerus: "there are two billion ports, basically im
           asking that not that many ports are needed, aka one port can sustain
           alot"): the four terminals above are now one large modern real
           terminal each, of several berths, not one berth - the default
           playtest stood 35 General Cargo Terminals at 544,000 people, all full
           (450,000 t a year against a city's break-bulk trade of about 2.5 t a
           person a month), and a 10-billion city would have wanted ~680,000.
           Ids stay; the tonnes a year and every cost line move by one ratio
           (new tonnes over old, each rounded to the whole number, a job line at
           least 1; O9's split kept exactly - material a sixtieth of the new
           cash, points a half - so the General Cargo Terminal's odd 311,111 is
           311,112 and the Container Terminal's material 27,660), so the price
           and the port dues a tonne stay as they were and only the step grows:
             - Tanker Terminal 3.25 -> 30 Mt: Westridge Marine Terminal (Trans
               Mountain; 3 Aframax berths, 630,000 bbl a day = 31 Mt a year;
               Kinder Morgan Canada 10-K, FY2017), Maasvlakte Olie Terminal
               (Rotterdam; ~30 Mt), BTC Ceyhan (2 VLCC berths, 50 Mt design,
               ~30 Mt in 2022);
             - Bulk Terminal 27.5 -> 50 Mt: Abbot Point / NQXT (2 Capesize
               berths, 50 Mt a year nameplate), against NCIG Newcastle (66 Mt
               on 3 berths) and Richards Bay Coal Terminal (91 Mt on 6 berths);
             - Container Terminal 0.75M -> 2.7M TEU (24.3 Mt at 9 t): APM
               Terminals Maasvlakte II (opened 2015; 86 ha, a 1,000 m
               deep-sea quay, 8 STS cranes, 2.7 Mteu);
             - General Cargo Terminal 0.45 -> 2 Mt: PSA Breakbulk Antwerp
               (1,319 m of quay, 25.9 ha, ~2 Mt a year of steel and metals),
               against BLG Neustaedter Hafen, Bremen (~1.4 Mt on 2.1 km).
           The Bulk Berth stays as it is: dry bulk's small terminal for the
           young city. Both the test player and the advice choose the
           largest paying terminal once uncovered tonnes justify an order
           (Ports.payingTerminal()). Whole sea trade may qualify the first
           of a template (SL1). Uncovered tonnes must pay back a repeat
           (PTW1). The uncovered tonnes set how many to order, with a
           minimum of one (Ports.orderCount()).
           ------------------------------------------------------------------------------ */
        templates.add(new BuildingsTemplate("Tanker Terminal", BuildingType.PORTS)
                .setCashCost(886154)
                .setConstructionPoints(443077)
                .setConstructionMaterials(14769)
                .setElectricityConsumption(0)
                .setWaterConsumption(0)
                .setLandSqFt(3974363)
                .setJobs(JobType.NO_DIPLOMA, 46)
                .setJobs(JobType.DIPLOMA, 18)
                .setBerth(Ports.Cargo.LIQUID, 30000000)
                .setId(94));
        templates.add(new BuildingsTemplate("Bulk Terminal", BuildingType.PORTS)
                .setCashCost(4200000)
                .setConstructionPoints(2100000)
                .setConstructionMaterials(70000)
                .setElectricityConsumption(0)
                .setWaterConsumption(0)
                .setLandSqFt(4305564)
                .setJobs(JobType.NO_DIPLOMA, 293)
                .setJobs(JobType.DIPLOMA, 113)
                .setJobs(JobType.COLLEGE_ENGINEERING, 20)
                .setBerth(Ports.Cargo.DRY_BULK, 50000000)
                .setBerthShips(Ports.BULK_TERMINAL_SHIPS)
                .setId(95));
        templates.add(new BuildingsTemplate("Container Terminal", BuildingType.PORTS)
                .setSince("E5")
                .setCashCost(1659600)
                .setConstructionPoints(829800)
                .setConstructionMaterials(27660)
                .setElectricityConsumption(0)
                .setWaterConsumption(0)
                .setLandSqFt(7750015)
                .setJobs(JobType.NO_DIPLOMA, 1451)
                .setJobs(JobType.DIPLOMA, 554)
                .setJobs(JobType.COLLEGE_ENGINEERING, 101)
                .setBerth(Ports.Cargo.CONTAINER, 24300000)
                .setId(96));
        templates.add(new BuildingsTemplate("General Cargo Terminal", BuildingType.PORTS)
                .setCashCost(311112)
                .setConstructionPoints(155556)
                .setConstructionMaterials(5185)
                .setElectricityConsumption(0)
                .setWaterConsumption(0)
                .setLandSqFt(478396)
                .setJobs(JobType.NO_DIPLOMA, 36)
                .setJobs(JobType.DIPLOMA, 13)
                .setBerth(Ports.Cargo.GENERAL, 2000000)
                .setId(97));
        templates.add(new BuildingsTemplate("Bulk Berth", BuildingType.PORTS)
                .setCashCost(60000)
                .setConstructionPoints(30000)
                .setConstructionMaterials(1000)
                .setElectricityConsumption(0)
                .setWaterConsumption(0)
                .setLandSqFt(215000)
                .setJobs(JobType.NO_DIPLOMA, 19)
                .setJobs(JobType.DIPLOMA, 7)
                .setJobs(JobType.COLLEGE_ENGINEERING, 1)
                .setBerth(Ports.Cargo.DRY_BULK, 2500000)
                .setBerthShips(java.util.List.of(Ports.Ship.HANDYSIZE, Ports.Ship.SUPRAMAX))
                .setId(142));

        /* ------------------------- THE OIL AT SEA (0.7.91) -------------------------
           Batch O10 (docs/studies/spec-oil.md 2.7, 2.11; the research's 3.1-3.2
           and 4.5), the Oil sector's, standing at sea on none of the city's dry
           ground (BuildingsTemplate.standsAtSea()):
             - an OFFSHORE PLATFORM, a fixed steel jacket on a shallow sea field
               (150 m at most) with slots for 12 wells: D$18M, [W13]'s jacket;
               12 posts, 6 aboard on a two-on, two-off rota (est., [W14][W27]),
               in the refiners' units' mix by largest remainder, ties to the
               less skilled (O4-4): 6/4/2; no power or water, its own;
             - a PLATFORM WELL in one of its slots, one a sea site of the
               field: D$14M ([W13]: US$13-15M a well); 415 t a month, a Gulf
               shelf well's hundred barrels a day [W15], held three years and
               then 8.5% less a year (sectors.Oil, THE WELLS DECLINE); one post,
               a diploma's, as a land well's;
             - a kilometre of CRUDE PIPELINE: D$4.5M at sea and D$3M on land
               (the research's estimate on [S2]'s US$7.5M a km); no posts or
               power, its running cost the house's repairs and property tax.
           Split as the sector's own Oil Well is (id 74: D$2M, 50 units of
           material, 400 points): the cash cost the capital, material a
           fortieth of it and points a fifth (star; the refiners' units and the
           ports took the Oil Refinery's sixtieth and half).
           ------------------------------------------------------------------------------ */
        templates.add(new BuildingsTemplate("Offshore Platform", BuildingType.MINING)
                .setSector("Oil")
                .setCashCost(18000)
                .setConstructionPoints(3600)
                .setConstructionMaterials(450)
                .setElectricityConsumption(0)
                .setWaterConsumption(0)
                .setJobs(JobType.NO_DIPLOMA, 6)
                .setJobs(JobType.DIPLOMA, 4)
                .setJobs(JobType.COLLEGE_ENGINEERING, 2)
                .setOffshore(BuildingsTemplate.Offshore.PLATFORM, 12, 0)
                .setSite(Resource.OIL, null, 0, 0)    // on an oil field, taking none of its sites (0.7.110)
                .setId(98));
        templates.add(new BuildingsTemplate("Platform Well", BuildingType.MINING)
                .setSector("Oil")
                .makes(Good.CRUDE, 415)
                .setCashCost(14000)
                .setConstructionPoints(2800)
                .setConstructionMaterials(350)
                .setElectricityConsumption(0)
                .setWaterConsumption(0)
                .setJobs(JobType.DIPLOMA, 1)
                .setOffshore(BuildingsTemplate.Offshore.WELL, 0, 0)
                .setSite(Resource.OIL, null, 1, 1)
                .setId(99));
        templates.add(new BuildingsTemplate("Crude Pipeline", BuildingType.MINING)
                .setSector("Oil")
                .setCashCost(4500)
                .setConstructionPoints(900)
                .setConstructionMaterials(113)
                .setElectricityConsumption(0)
                .setWaterConsumption(0)
                .setOffshore(BuildingsTemplate.Offshore.PIPELINE, 0, 3000)
                .setId(100));

        /* ------------------- THE INTEGRATED ROUTE (0.7.123, batch I4) -------------------
           Iron & Steel's seven other works (docs/studies/spec-materials.md 2.2;
           materials-chains-research.md 2.4, 1.6 and 2.7), ids 101 to 107:
             - a SCRAP YARD buys the city's old steel (OldMetal: its scrapped
               cars, its demolitions, its fabricators' offcuts and its worn-out
               wagon sets) at 70% of scrap's export price and sorts and shears
               it into SCRAP, 10,500 t into 10,000;
             - a PELLETISING PLANT fires ore into pellets with a little thermal
               coal (since 1955, Silver Bay: research-design.md's E4);
             - the COKE OVENS bake coking coal into coke, 1.35 t a tonne, and
               burn their own gas for 8,000 kW against a 2,200 kW draw;
             - a MINI BLAST FURNACE and a BLAST FURNACE (its sinter plant in it)
               smelt ore with coke and limestone into pig iron, the big one's
               top-gas turbine making 60,000 kW against its 51,400;
             - the OXYGEN STEEL SHOP (its caster and hot strip mill in it) blows
               pig iron and a quarter as much scrap into steel with lime, making
               25,000 kW of its 51,600 (since 1952, Linz: E1);
             - the LARGE MINI-MILL melts 137,500 t of scrap a month (since 1969,
               the scrap mini-mill: E13).
           Their figures are the study's; the house conventions (spec 2.2) make
           the rest: cash the all-in cost over 1.3, material a sixtieth of the
           cash, points a half; posts at the heavy plants' split (54/35/9/2, the
           Steel Mini-Mill's), largest remainder, ties to the less skilled;
           water the Mini-Mill's 320 for 3,700 kW; ground the study's hectares;
           road load the Steel Foundry's 110 for 2,520 t in and out; stock three
           months of a stockable output (the coke); consumables the study's
           running cost less wages, the power bought, and water - so its four
           cases hold at parity (MaterialsCheck 11). "since" the year each first
           existed, 1900 - the start year - for one that stood before it.
           ------------------------------------------------------------------------------ */
        templates.add(new BuildingsTemplate("Scrap Yard", BuildingType.HEAVY_INDUSTRY)   // turns the city's old steel into scrap (OldMetal)
                .setCashCost(26918)
                .setConstructionPoints(13459)
                .setConstructionMaterials(449)
                .setSector("Heavy Industry")
                .makes(Good.SCRAP, 10000)
                .setOldMetal(Good.STEEL, 10500)
                .setElectricityConsumption(550)
                .setWaterConsumption(48)
                .setConsumables(83.28)
                .setLandSqFt(204514)
                .setRoadLoad(895)
                .setJobs(JobType.NO_DIPLOMA, 22)
                .setJobs(JobType.DIPLOMA, 14)
                .setJobs(JobType.COLLEGE_ENGINEERING, 3)
                .setJobs(JobType.UNIV_SCIENCE, 1)
                .setSince(1900)
                .setId(101));
        templates.add(new BuildingsTemplate("Pelletising Plant", BuildingType.HEAVY_INDUSTRY)   // ore into pellets, burning thermal coal
                .setCashCost(207684)
                .setConstructionPoints(103842)
                .setConstructionMaterials(3462)
                .setSector("Heavy Industry")
                .makes(Good.PELLETS, 150000)
                .uses(Good.IRON, 150000)
                .uses(Good.THERMAL_COAL, 4500)
                .setElectricityConsumption(5750)
                .setWaterConsumption(497)
                .setConsumables(302.79)
                .setLandSqFt(1614587)
                .setRoadLoad(13292)
                .setJobs(JobType.NO_DIPLOMA, 81)
                .setJobs(JobType.DIPLOMA, 53)
                .setJobs(JobType.COLLEGE_ENGINEERING, 13)
                .setJobs(JobType.UNIV_SCIENCE, 3)
                .setSince("E4")
                .setId(102));
        templates.add(new BuildingsTemplate("Coke Ovens", BuildingType.HEAVY_INDUSTRY)   // coking coal into coke, its gas its own power
                .setCashCost(203070)
                .setConstructionPoints(101535)
                .setConstructionMaterials(3385)
                .setSector("Heavy Industry")
                .makes(Good.MET_COKE, 40000)
                .uses(Good.COKING_COAL, 54000)
                .setElectricityConsumption(2200)
                .setGen(8000)
                .setWaterConsumption(190)
                .setConsumables(420.02)
                .setStock(120000)
                .setLandSqFt(968752)
                .setRoadLoad(4103)
                .setJobs(JobType.NO_DIPLOMA, 108)
                .setJobs(JobType.DIPLOMA, 70)
                .setJobs(JobType.COLLEGE_ENGINEERING, 18)
                .setJobs(JobType.UNIV_SCIENCE, 4)
                .setSince(1900)
                .setId(103));
        templates.add(new BuildingsTemplate("Mini Blast Furnace", BuildingType.HEAVY_INDUSTRY)   // ore, coke and limestone into pig iron
                .setCashCost(41544)
                .setConstructionPoints(20772)
                .setConstructionMaterials(692)
                .setSector("Heavy Industry")
                .makes(Good.PIG_IRON, 15000)
                .uses(Good.IRON, 24000)
                .uses(Good.MET_COKE, 6750)
                .uses(Good.LIMESTONE, 3750)
                .setElectricityConsumption(2050)
                .setWaterConsumption(177)
                .setConsumables(223.79)
                .setLandSqFt(398265)
                .setRoadLoad(2161)
                .setJobs(JobType.NO_DIPLOMA, 81)
                .setJobs(JobType.DIPLOMA, 53)
                .setJobs(JobType.COLLEGE_ENGINEERING, 13)
                .setJobs(JobType.UNIV_SCIENCE, 3)
                .setSince(1900)
                .setId(104));
        templates.add(new BuildingsTemplate("Blast Furnace", BuildingType.HEAVY_INDUSTRY)   // with its sinter plant, its top-gas turbine its power
                .setCashCost(1038456)
                .setConstructionPoints(519228)
                .setConstructionMaterials(17308)
                .setSector("Heavy Industry")
                .makes(Good.PIG_IRON, 250000)
                .uses(Good.IRON, 387500)
                .uses(Good.MET_COKE, 85000)
                .uses(Good.THERMAL_COAL, 37500)
                .uses(Good.LIMESTONE, 62500)
                .setElectricityConsumption(51400)
                .setGen(60000)
                .setWaterConsumption(4445)
                .setConsumables(6554.87)
                .setLandSqFt(6458346)
                .setRoadLoad(35903)
                .setJobs(JobType.NO_DIPLOMA, 648)
                .setJobs(JobType.DIPLOMA, 420)
                .setJobs(JobType.COLLEGE_ENGINEERING, 108)
                .setJobs(JobType.UNIV_SCIENCE, 24)
                .setSince(1900)
                .setId(105));
        templates.add(new BuildingsTemplate("Oxygen Steel Shop", BuildingType.HEAVY_INDUSTRY)   // with its caster and hot strip mill
                .setCashCost(1384614)
                .setConstructionPoints(692307)
                .setConstructionMaterials(23077)
                .setSector("Heavy Industry")
                .makes(Good.STEEL, 290000)
                .uses(Good.PIG_IRON, 246500)
                .uses(Good.SCRAP, 72500)
                .uses(Good.LIME, 17400)
                .setElectricityConsumption(51600)
                .setGen(25000)
                .setWaterConsumption(4463)
                .setConsumables(17726.53)
                .setLandSqFt(9041685)
                .setRoadLoad(27343)
                .setJobs(JobType.NO_DIPLOMA, 972)
                .setJobs(JobType.DIPLOMA, 630)
                .setJobs(JobType.COLLEGE_ENGINEERING, 162)
                .setJobs(JobType.UNIV_SCIENCE, 36)
                .setSince(1900)
                .setId(106));
        templates.add(new BuildingsTemplate("Large Mini-Mill", BuildingType.HEAVY_INDUSTRY)   // scrap into steel, a modern arc-furnace plant
                .setCashCost(923070)
                .setConstructionPoints(461535)
                .setConstructionMaterials(15385)
                .setSector("Heavy Industry")
                .makes(Good.STEEL, 125000)
                .uses(Good.SCRAP, 137500)
                .setElectricityConsumption(77000)
                .setWaterConsumption(6659)
                .setConsumables(2356.09)
                .setLandSqFt(4951399)
                .setRoadLoad(11458)
                .setJobs(JobType.NO_DIPLOMA, 216)
                .setJobs(JobType.DIPLOMA, 140)
                .setJobs(JobType.COLLEGE_ENGINEERING, 36)
                .setJobs(JobType.UNIV_SCIENCE, 8)
                .setSince("E13")
                .setId(107));

        /* ------------------- IRON MINING BY TYPE AND SIZE (0.7.124, batch I5) -------------------
           docs/studies/spec-materials.md 2.2 and 2.4; the study's
           (materials-chains-research.md) 1.3, 1.4 and 2.4. Iron's fields are
           of two types, at real shares (Deposit.type(): three in four hematite,
           shipped as dug; one in four magnetite, about 30% iron, concentrated
           about 3:1), and real mines come in two sizes (Jerus's Q19). Each mine
           stands on its type (LandManager.fits(): a works of 20 sites on 20
           free sites of one field of its type), and the sector builds the one
           that earns most on its cost among those that fit:
             - the LARGE OPEN-PIT MINE, a typical modern hematite pit: 500,000 t
               of ore a month on 20 sites, its diesel the Iron Mine's 3 L a
               tonne;
             - the MAGNETITE MINE & CONCENTRATOR, the smallest real magnetite
               operation: 20,000 t of concentrate from 60,000 t of rock on one
               site (dig 3), its grinding 3,000 kW;
             - the LARGE MAGNETITE COMPLEX: 400,000 t of concentrate from 1.2 Mt
               of rock on 20 sites, 52,000 kW and 7,900 units of water.
           The house conventions (spec 2.2) make the rest, as they did I4's:
           cash the all-in cost over 1.3, material a sixtieth of the cash,
           points a half; the study's posts; ground the iron site's 400,000 sq
           ft a site (the study's 74 ha for 20 is that, rounded); road load the
           tonnes in and out at the Iron Mine's 420 for 2,500 t, its diesel's
           1,180 L a tonne in it (the ore alone, 84,000, would not split into
           its three streams to the bit: TradeCostCheck); DIESEL only where the
           study names it, the Iron Mine, and its large sibling scaled by tonnes
           - the magnetite works none, their running cost all power and
           consumables, so their four cases hold (MaterialsCheck 15);
           consumables the study's running cost less wages, power, water and
           diesel at D$0.60. "since": 1900 for
           the open pit (the Mesabi's stood before it), 1955 for the two
           magnetite works (taconite concentrated at Silver Bay: research E4).
           ------------------------------------------------------------------------------ */
        templates.add(new BuildingsTemplate("Large Open-Pit Mine", BuildingType.MINING)   // a modern hematite pit, 20 sites of one field
                .setCashCost(769222)
                .setConstructionPoints(384611)
                .setConstructionMaterials(12821)
                .setSector("Mining")
                .makes(Good.IRON, 500000)
                .uses(Good.DIESEL, 1500000)     // the Iron Mine's 3 L a tonne
                .setElectricityConsumption(3000)
                .setWaterConsumption(300)
                .setConsumables(2847.6)         // 5,420 - 1,627.4 wages - 30 power - 15 water - 900 diesel
                .setLandSqFt(8000000)
                .setRoadLoad(84214)             // 500,000 t out and 1,271 t of diesel in, at the Iron Mine's 420 for 2,500 t
                .setJobs(JobType.NO_DIPLOMA, 240)
                .setJobs(JobType.DIPLOMA, 110)
                .setJobs(JobType.COLLEGE_ENGINEERING, 40)
                .setJobs(JobType.UNIV_SCIENCE, 10)
                .setSite(Resource.IRON, Deposit.FieldType.HEMATITE, 20, 1)
                .setSince(1900)
                .setId(108));
        templates.add(new BuildingsTemplate("Magnetite Mine & Concentrator", BuildingType.MINING)   // rock ground and concentrated 3:1
                .setCashCost(46158)
                .setConstructionPoints(23079)
                .setConstructionMaterials(769)
                .setSector("Mining")
                .makes(Good.IRON, 20000)        // tonnes of concentrate, from 60,000 t of rock
                .setElectricityConsumption(3000)
                .setWaterConsumption(400)
                .setConsumables(389.9)          // 951 - 511.1 wages - 30 power - 20 water
                .setLandSqFt(400000)
                .setRoadLoad(3360)
                .setJobs(JobType.NO_DIPLOMA, 60)
                .setJobs(JobType.DIPLOMA, 40)
                .setJobs(JobType.COLLEGE_ENGINEERING, 15)
                .setJobs(JobType.UNIV_SCIENCE, 5)
                .setSite(Resource.IRON, Deposit.FieldType.MAGNETITE, 1, 3)
                .setSince("E4")
                .setId(109));
        templates.add(new BuildingsTemplate("Large Magnetite Complex", BuildingType.MINING)   // 1.2 Mt of rock a month on 20 sites of one field
                .setCashCost(846146)
                .setConstructionPoints(423073)
                .setConstructionMaterials(14103)
                .setSector("Mining")
                .makes(Good.IRON, 400000)
                .setElectricityConsumption(52000)
                .setWaterConsumption(7900)
                .setConsumables(6595.7)         // 9,580 - 2,069.3 wages - 520 power - 395 water
                .setLandSqFt(8000000)
                .setRoadLoad(67200)
                .setJobs(JobType.NO_DIPLOMA, 280)
                .setJobs(JobType.DIPLOMA, 150)
                .setJobs(JobType.COLLEGE_ENGINEERING, 55)
                .setJobs(JobType.UNIV_SCIENCE, 15)
                .setSite(Resource.IRON, Deposit.FieldType.MAGNETITE, 20, 3)
                .setSince("E4")
                .setId(110));

        /* ------------------------- COAL MINING (0.7.126, batch I6) -------------------------
           docs/studies/spec-materials.md 2.1, 2.2, 2.10 and 5's I6 row; the
           study's (materials-chains-research.md) 1.3, 1.4 and 3. Coal Mining,
           the sector after the refinery on Sectors.KEYS (its end when it
           came), digs coal's two types of field: thermal, sold as dug, and
           coking, whose raw coal a Coal Preparation Plant washes into coking
           coal (sectors.CoalMining.flow(); Jerus's Q9: a separate building).
           Its four, the study's 3.3:
             - the SURFACE COAL MINE: 100,000 t of thermal coal a month on one
               thermal site, 2.3 L of diesel a tonne;
             - the LARGE SURFACE MINE, a dragline pit: 800,000 t on four sites
               of one thermal field, the same diesel a tonne;
             - the UNDERGROUND COAL MINE, a longwall: 250,000 t of raw coal on
               one coking site, 80% of the seam, 29,000 kW;
             - the COAL PREPARATION PLANT: washes 500,000 t of raw coal a month
               ("wash") into 275,000 t of coking coal and 100,000 t of thermal,
               125,000 t to spoil; it buys and makes no good of its own.
           The house conventions (spec 2.2), as I4's and I5's rows: cash the
           all-in cost over 1.3, material a sixtieth of the cash, points a half;
           the study's posts and split where it gives them (the surface mine's
           50/22/6/2), else its family's by largest remainder (the large pit and
           the longwall the large mines' 60/27.5/10/2.5, the plant the heavy
           plants' 54/35/9/2); water the Steel Mini-Mill's 320 for 3,700 kW (the
           study gives none); ground a coal site's 1 km2 a site, the plant's
           the study's 19 ha; road load the tonnes in and out at the Iron
           Mine's 420 for 2,500 t (mines, their diesel at 1,180 L a tonne) or the
           Steel Foundry's 110 for 2,520 t (the plant); stock three months of
           what each makes (the plant both coals); diesel where the study names
           it, the surface mine, and its large sibling scaled by tonnes - the
           longwall none; consumables the study's running cost less wages,
           power, water and diesel at D$0.60. A coal site's seam is dug at 1/.95
           a tonne at the surface and 1/.80 underground (spec 2.4). "since":
           1900 for all four - surface and underground mines and washeries
           stood before the start; the longwall's shields are research's E15
           (1975), equipment on the mine, not the building.
           ------------------------------------------------------------------------------ */
        templates.add(new BuildingsTemplate("Surface Coal Mine", BuildingType.MINING)   // a thermal field's coal, sold as dug
                .setCashCost(92316)
                .setConstructionPoints(46158)
                .setConstructionMaterials(1538)
                .setSector("Coal Mining")
                .makes(Good.THERMAL_COAL, 100000)
                .uses(Good.DIESEL, 230000)      // 2.3 L a tonne (the study's 3.3)
                .setElectricityConsumption(800)
                .setWaterConsumption(69)
                .setConsumables(599.15)         // 1,070 - 321.4 wages - 8 power - 3.45 water - 138 diesel
                .setLandSqFt(10763910)          // one coal site, 1 km2
                .setRoadLoad(16833)             // 100,000 t out and 195 t of diesel in, at the Iron Mine's 420 for 2,500 t
                .setStock(300000)
                .setJobs(JobType.NO_DIPLOMA, 50)
                .setJobs(JobType.DIPLOMA, 22)
                .setJobs(JobType.COLLEGE_ENGINEERING, 6)
                .setJobs(JobType.UNIV_SCIENCE, 2)
                .setSite(Resource.COAL, Deposit.FieldType.THERMAL, 1, 1 / .95)
                .setSince(1900)
                .setId(111));
        templates.add(new BuildingsTemplate("Large Surface Mine", BuildingType.MINING)   // a dragline pit on four sites of one thermal field
                .setCashCost(730778)
                .setConstructionPoints(365389)
                .setConstructionMaterials(12179)
                .setSector("Coal Mining")
                .makes(Good.THERMAL_COAL, 800000)
                .uses(Good.DIESEL, 1840000)     // the surface mine's 2.3 L a tonne
                .setElectricityConsumption(6000)
                .setWaterConsumption(519)
                .setConsumables(2955.15)        // 5,570 - 1,424.9 wages - 60 power - 25.95 water - 1,104 diesel
                .setLandSqFt(43055642)          // four coal sites
                .setRoadLoad(134662)
                .setStock(2400000)
                .setJobs(JobType.NO_DIPLOMA, 210)
                .setJobs(JobType.DIPLOMA, 96)
                .setJobs(JobType.COLLEGE_ENGINEERING, 35)
                .setJobs(JobType.UNIV_SCIENCE, 9)
                .setSite(Resource.COAL, Deposit.FieldType.THERMAL, 4, 1 / .95)
                .setSince(1900)
                .setId(112));
        templates.add(new BuildingsTemplate("Underground Coal Mine", BuildingType.MINING)   // a longwall on a coking field: raw coal
                .setCashCost(615392)
                .setConstructionPoints(307696)
                .setConstructionMaterials(10256)
                .setSector("Coal Mining")
                .makes(Good.THERMAL_COAL, 250000)   // raw coal: thermal until a plant washes it (sectors.CoalMining.flow())
                .setElectricityConsumption(29000)
                .setWaterConsumption(2508)
                .setConsumables(3727.2)         // 5,770 - 1,627.4 wages - 290 power - 125.4 water
                .setLandSqFt(10763910)
                .setRoadLoad(42000)
                .setStock(750000)
                .setJobs(JobType.NO_DIPLOMA, 240)
                .setJobs(JobType.DIPLOMA, 110)
                .setJobs(JobType.COLLEGE_ENGINEERING, 40)
                .setJobs(JobType.UNIV_SCIENCE, 10)
                .setSite(Resource.COAL, Deposit.FieldType.COKING, 1, 1 / .80)
                .setSince(1900)
                .setId(113));
        templates.add(new BuildingsTemplate("Coal Preparation Plant", BuildingType.MINING)   // washes the coking mines' raw coal
                .setCashCost(115386)
                .setConstructionPoints(57693)
                .setConstructionMaterials(1923)
                .setSector("Coal Mining")
                .setWash(500000)                // t of raw coal a month: 275,000 coking + 100,000 thermal + 125,000 spoil
                .setElectricityConsumption(4000)
                .setWaterConsumption(346)
                .setConsumables(512.08)         // 774 - 204.62 wages - 40 power - 17.3 water
                .setLandSqFt(2045143)           // the study's 19 ha
                .setRoadLoad(38194)             // 500,000 t in and 375,000 t out, at the Steel Foundry's 110 for 2,520 t
                .setStock(1125000)
                .setJobs(JobType.NO_DIPLOMA, 27)
                .setJobs(JobType.DIPLOMA, 18)
                .setJobs(JobType.COLLEGE_ENGINEERING, 4)
                .setJobs(JobType.UNIV_SCIENCE, 1)
                .setSince(1900)
                .setId(114));

        /* --------------------- QUARRYING AND CEMENT & CONCRETE (0.7.131, batch I7) ---------------------
           docs/studies/spec-materials.md 2.1, 2.2, 2.4, 2.10 and 5's I7 row; the
           study's (materials-chains-research.md) 1.4 and 6. Quarrying, on
           Sectors.KEYS after Coal Mining (its end when it came), digs stone's two
           types of field - limestone, the kilns' and furnaces' feed, and hard
           rock - and Cement & Concrete, after it, burns limestone into lime and
           cement. Their six, the study's 6.4:
             - the QUARRY: 40,000 t a month on one stone site of either type,
               packed onto limestone first - its stone limestone on a limestone
               field, aggregate on hard rock (sectors.Quarrying); its row makes
               AGGREGATE, stone's pricing good;
             - the LARGE QUARRY: 250,000 t on three sites of one field, the same;
             - the DIMENSION STONE QUARRY: 1,000 t of blocks on one hard-rock
               site, 3 t of rock a tonne;
             - the CEMENT PLANT: 25,000 t of cement from 30,000 t of limestone,
               3,750 t of aggregate and 3,350 t of thermal coal;
             - the LARGE CEMENT PLANT: five times that;
             - the LIME KILN: 18,000 t of quicklime from 32,400 t of limestone and
               3,600 t of thermal coal.
           The house conventions (spec 2.2), as I4's to I6's rows: cash the all-in
           cost over 1.3, material a sixtieth of the cash, points a half, cash
           taking the material's rounding; the study's posts split by its
           families by largest remainder, ties to the less skilled (the Quarry and
           the Dimension Stone Quarry the mines' 75/20/5/0, the Large Quarry the
           large mines' 60/27.5/10/2.5, the three plants the heavy plants'
           54/35/9/2); power the research's kWh a unit over the 730 hours of a
           month the study reads its own kW at (its 2.2: 3,700 kW for 6,000 t is
           450 kWh a tonne) - crushing 1.7 kWh a tonne of stone dug, the middle
           of its 1.6-1.8 [S18], the Dimension Stone Quarry on its 3,000 t of
           rock; cement 91 kWh a tonne [S31]; the Lime Kiln, which the study
           gives none, at the Pelletising Plant's 5,750 kW for 150,000 t, the
           study's other kiln; water the Steel Mini-Mill's 320 for 3,700 kW;
           ground a stone site's 0.1 km2 a site, the plants the Steel Foundry's
           ground per D$ of cost; road load the tonnes in and out at the Iron
           Mine's 420 for 2,500 t (quarries: what leaves) or the Steel Foundry's
           110 for 2,520 t (plants); stock three months of cement, the one
           stockable output; no diesel - the study names none; consumables the
           study's running cost less wages, power and water. "since": 1900 for
           all but the Large Cement Plant, 1902 (Edison's long kilns at New
           Village, research-1900.md 1.2).
           ------------------------------------------------------------------------------ */
        templates.add(new BuildingsTemplate("Quarry", BuildingType.MINING)   // one stone site of either type, limestone first
                .setCashCost(11544)
                .setConstructionPoints(5772)
                .setConstructionMaterials(192)
                .setSector("Quarrying")
                .makes(Good.AGGREGATE, 40000)
                .setElectricityConsumption(93)
                .setWaterConsumption(8)
                .setConsumables(79.35)          // the study's 6.4 runs, 163 - 82.32 wages - 0.93 power - 0.40 water
                .setLandSqFt(1076391)           // one stone site, 0.1 km2
                .setRoadLoad(6720)              // 40,000 t out, at the Iron Mine's 420 for 2,500 t
                .setJobs(JobType.NO_DIPLOMA, 17)
                .setJobs(JobType.DIPLOMA, 4)
                .setJobs(JobType.COLLEGE_ENGINEERING, 1)
                .setSite(Resource.STONE, null, 1, 1)
                .setSince(1900)
                .setId(115));
        templates.add(new BuildingsTemplate("Large Quarry", BuildingType.MINING)   // three sites of one stone field
                .setCashCost(69228)
                .setConstructionPoints(34614)
                .setConstructionMaterials(1154)
                .setSector("Quarrying")
                .makes(Good.AGGREGATE, 250000)
                .setElectricityConsumption(582)
                .setWaterConsumption(50)
                .setConsumables(464.08)         // 981 - 508.60 wages - 5.82 power - 2.50 water
                .setLandSqFt(3229173)           // three stone sites
                .setRoadLoad(42000)             // 250,000 t out
                .setJobs(JobType.NO_DIPLOMA, 75)
                .setJobs(JobType.DIPLOMA, 34)
                .setJobs(JobType.COLLEGE_ENGINEERING, 13)
                .setJobs(JobType.UNIV_SCIENCE, 3)
                .setSite(Resource.STONE, null, 3, 1)
                .setSince(1900)
                .setId(116));
        templates.add(new BuildingsTemplate("Dimension Stone Quarry", BuildingType.MINING)   // one hard-rock site, 3 t of rock a tonne of blocks
                .setCashCost(4614)
                .setConstructionPoints(2307)
                .setConstructionMaterials(77)
                .setSector("Quarrying")
                .makes(Good.DIMENSION_STONE, 1000)
                .setElectricityConsumption(7)
                .setWaterConsumption(1)
                .setConsumables(39.9)           // 104 - 63.98 wages - 0.07 power - 0.05 water
                .setLandSqFt(1076391)           // one stone site
                .setRoadLoad(168)               // 1,000 t of blocks out
                .setJobs(JobType.NO_DIPLOMA, 13)
                .setJobs(JobType.DIPLOMA, 3)
                .setJobs(JobType.COLLEGE_ENGINEERING, 1)
                .setSite(Resource.STONE, Deposit.FieldType.HARD_ROCK, 1, 3)
                .setSince(1900)
                .setId(117));
        templates.add(new BuildingsTemplate("Cement Plant", BuildingType.HEAVY_INDUSTRY)   // limestone, aggregate and coal into cement
                .setCashCost(92316)
                .setConstructionPoints(46158)
                .setConstructionMaterials(1538)
                .setSector("Cement & Concrete")
                .makes(Good.CEMENT, 25000)
                .uses(Good.LIMESTONE, 30000)
                .uses(Good.AGGREGATE, 3750)
                .uses(Good.THERMAL_COAL, 3350)
                .setElectricityConsumption(3116)
                .setWaterConsumption(269)
                .setConsumables(212.01)         // 501 - 244.38 wages - 31.16 power - 13.45 water
                .setLandSqFt(360493)            // the Steel Foundry's ground per D$ of cost
                .setRoadLoad(2711)              // 37,100 t in and 25,000 t out, at the Steel Foundry's 110 for 2,520 t
                .setStock(75000)
                .setJobs(JobType.NO_DIPLOMA, 33)
                .setJobs(JobType.DIPLOMA, 21)
                .setJobs(JobType.COLLEGE_ENGINEERING, 5)
                .setJobs(JobType.UNIV_SCIENCE, 1)
                .setSince(1900)
                .setId(118));
        templates.add(new BuildingsTemplate("Large Cement Plant", BuildingType.HEAVY_INDUSTRY)   // five Cement Plants' cement - Edison's long kilns, 1902
                .setCashCost(384620)
                .setConstructionPoints(192310)
                .setConstructionMaterials(6410)
                .setSector("Cement & Concrete")
                .makes(Good.CEMENT, 125000)
                .uses(Good.LIMESTONE, 150000)
                .uses(Good.AGGREGATE, 18750)
                .uses(Good.THERMAL_COAL, 16750)
                .setElectricityConsumption(15582)
                .setWaterConsumption(1348)
                .setConsumables(891.92)         // 1,730 - 614.86 wages - 155.82 power - 67.40 water
                .setLandSqFt(1502053)           // the Steel Foundry's ground per D$ of cost
                .setRoadLoad(13554)             // 185,500 t in and 125,000 t out
                .setStock(375000)
                .setJobs(JobType.NO_DIPLOMA, 81)
                .setJobs(JobType.DIPLOMA, 53)
                .setJobs(JobType.COLLEGE_ENGINEERING, 13)
                .setJobs(JobType.UNIV_SCIENCE, 3)
                .setSince("PE4")
                .setId(119));
        templates.add(new BuildingsTemplate("Lime Kiln", BuildingType.HEAVY_INDUSTRY)   // limestone and coal into quicklime
                .setCashCost(57684)
                .setConstructionPoints(28842)
                .setConstructionMaterials(962)
                .setSector("Cement & Concrete")
                .makes(Good.LIME, 18000)
                .uses(Good.LIMESTONE, 32400)
                .uses(Good.THERMAL_COAL, 3600)
                .setElectricityConsumption(690)
                .setWaterConsumption(60)
                .setConsumables(102.86)         // 298 - 185.24 wages - 6.90 power - 3.00 water
                .setLandSqFt(225308)            // the Steel Foundry's ground per D$ of cost
                .setRoadLoad(2357)              // 36,000 t in and 18,000 t out
                .setJobs(JobType.NO_DIPLOMA, 24)
                .setJobs(JobType.DIPLOMA, 16)
                .setJobs(JobType.COLLEGE_ENGINEERING, 4)
                .setJobs(JobType.UNIV_SCIENCE, 1)
                .setSince(1900)
                .setId(120));

        /* --------------------- COPPER MINING AND COPPER REFINING (0.7.133, batch I8) ---------------------
           docs/studies/spec-materials.md 2.1, 2.2, 2.4, 2.9 and 5's I8 row; the
           study's (materials-chains-research.md) 1.4 and 4. Copper Mining, on
           the end of Sectors.KEYS with Copper Refining, after Cement &
           Concrete, digs copper's two types of field - sulphide, floated into
           concentrate at the mine, and oxide, leached to cathode there - and
           Copper Refining, after it, smelts, refines and rolls it;
           Manufacturing draws the rod into wire and cable. Their eight, the
           study's 4.3:
             - the COPPER MINE & MILL: 2,200 t of concentrate a month on one
               sulphide site, .341 t of the field's copper a tonne;
             - the LARGE COPPER MINE: 26,400 t on eight sites of one sulphide
               field, the same;
             - the LEACH & SX-EW PLANT: 1,000 t of cathode on one oxide site, 1.4 t
               a tonne, from 3,500 t of acid;
             - the COPPER SMELTER: 9,750 t of anode and 29,700 t of sulphuric acid
               from 33,000 t of concentrate;
             - the ELECTROLYTIC REFINERY: 9,700 t of cathode from 9,750 t of anode;
             - the SCRAP COPPER REFINERY: 4,000 t of cathode from 4,400 t of the
               city's old copper (its oldMetal) and scrap past it;
             - the ROD MILL: 8,000 t of rod from 8,016 t of cathode;
             - the WIRE & CABLE WORKS, Manufacturing's: 2,000 t of wire and cable
               from 2,000 t of rod, its insulation in its upkeep.
           The house conventions (spec 2.2), as I4's to I7's rows: cash the all-in
           cost over 1.3, material a sixtieth of the cash, points a half, cash
           taking the material's rounding; the study's posts split by its
           families by largest remainder, ties to the less skilled (the Copper
           Mine & Mill the mines' 75/20/5/0, the Large Copper Mine and the leach
           plant the large mines' 60/27.5/10/2.5, the four works the heavy
           plants' 54/35/9/2, the wire works the light plants' 50/46/4/0); power
           the study's kW; water the Steel Mini-Mill's 320 for 3,700 kW, the study
           giving none; ground a copper site's 0.5 km2 a site, the works the Steel
           Foundry's ground per D$ of cost and the wire works the Fabrication
           Shop's; road load the tonnes out (mines; the leach plant's acid in too)
           at the Iron Mine's 420 for 2,500 t, or in and out at the Steel
           Foundry's 110 for 2,520 t (plants); stock three months of cathode, the
           one stockable output; no diesel - the study names none. The study's
           4.3 gives no running cost, so each row's is the middle of the range on
           which all four of its 4.4 returns round to the table - the scrap
           refinery's from its stated -0.02% in case A - and the consumables that
           running cost less wages, power and water. "since": 1900 for all but
           the Large Copper Mine, 1906 (Bingham Canyon, research-1900.md 1.2),
           and the Leach & SX-EW Plant, 1968 (Bluebird, research-design.md E12).
           ------------------------------------------------------------------------------ */
        templates.add(new BuildingsTemplate("Copper Mine & Mill", BuildingType.MINING)   // one sulphide site: ore floated to concentrate at the mine
                .setCashCost(123082)
                .setConstructionPoints(61541)
                .setConstructionMaterials(2051)
                .setSector("Copper Mining")
                .makes(Good.COPPER_CONC, 2200)
                .setElectricityConsumption(5500)
                .setWaterConsumption(476)
                .setConsumables(981.3)          // runs 1,512.5 (the study's 4.4) - 452.40 wages - 55.00 power - 23.80 water
                .setLandSqFt(5381955)           // one copper site, 0.5 km2
                .setRoadLoad(370)               // 2,200 t of concentrate out, at the Iron Mine's 420 for 2,500 t
                .setJobs(JobType.NO_DIPLOMA, 90)
                .setJobs(JobType.DIPLOMA, 24)
                .setJobs(JobType.COLLEGE_ENGINEERING, 6)
                .setSite(Resource.COPPER, Deposit.FieldType.SULPHIDE, 1, 0.341)
                .setSince(1900)
                .setId(121));
        templates.add(new BuildingsTemplate("Large Copper Mine", BuildingType.MINING)   // eight sites of one sulphide field: an open pit, Bingham Canyon 1906
                .setCashCost(1538462)
                .setConstructionPoints(769231)
                .setConstructionMaterials(25641)
                .setSector("Copper Mining")
                .makes(Good.COPPER_CONC, 26400)
                .setElectricityConsumption(60000)
                .setWaterConsumption(5189)
                .setConsumables(9260.65)        // 11,950 - 1,829.90 wages - 600.00 power - 259.45 water
                .setLandSqFt(43055642)          // eight copper sites
                .setRoadLoad(4435)              // 26,400 t of concentrate out
                .setJobs(JobType.NO_DIPLOMA, 270)
                .setJobs(JobType.DIPLOMA, 124)
                .setJobs(JobType.COLLEGE_ENGINEERING, 45)
                .setJobs(JobType.UNIV_SCIENCE, 11)
                .setSite(Resource.COPPER, Deposit.FieldType.SULPHIDE, 8, 0.341)
                .setSince("PE8")
                .setId(122));
        templates.add(new BuildingsTemplate("Leach & SX-EW Plant", BuildingType.MINING)   // one oxide site: ore leached with acid to cathode at the mine, 1968
                .setCashCost(192310)
                .setConstructionPoints(96155)
                .setConstructionMaterials(3205)
                .setSector("Copper Mining")
                .makes(Good.COPPER, 1000)
                .uses(Good.ACID, 3500)
                .setElectricityConsumption(6000)
                .setWaterConsumption(519)
                .setConsumables(1025.35)        // 1,722.5 - 611.20 wages - 60.00 power - 25.95 water
                .setLandSqFt(5381955)           // one copper site
                .setRoadLoad(756)               // 1,000 t of cathode out and 3,500 t of acid in
                .setStock(3000)
                .setJobs(JobType.NO_DIPLOMA, 90)
                .setJobs(JobType.DIPLOMA, 41)
                .setJobs(JobType.COLLEGE_ENGINEERING, 15)
                .setJobs(JobType.UNIV_SCIENCE, 4)
                .setSite(Resource.COPPER, Deposit.FieldType.OXIDE, 1, 1.4)
                .setSince("E12")
                .setId(123));
        templates.add(new BuildingsTemplate("Copper Smelter", BuildingType.HEAVY_INDUSTRY)   // concentrate into anode, and acid from its gas
                .setCashCost(384620)
                .setConstructionPoints(192310)
                .setConstructionMaterials(6410)
                .setSector("Copper Refining")
                .makes(Good.ANODE, 9750)
                .makes(Good.ACID, 29700)
                .uses(Good.COPPER_CONC, 33000)
                .setElectricityConsumption(13400)
                .setWaterConsumption(1159)
                .setConsumables(2189.37)        // 5,253 - 2,871.68 wages - 134.00 power - 57.95 water
                .setLandSqFt(1502053)           // the Steel Foundry's ground per D$ of cost
                .setRoadLoad(3163)              // 33,000 t in and 39,450 t out, at the Steel Foundry's 110 for 2,520 t
                .setJobs(JobType.NO_DIPLOMA, 378)
                .setJobs(JobType.DIPLOMA, 245)
                .setJobs(JobType.COLLEGE_ENGINEERING, 63)
                .setJobs(JobType.UNIV_SCIENCE, 14)
                .setSince(1900)
                .setId(124));
        templates.add(new BuildingsTemplate("Electrolytic Refinery", BuildingType.HEAVY_INDUSTRY)   // anode into cathode
                .setCashCost(138456)
                .setConstructionPoints(69228)
                .setConstructionMaterials(2308)
                .setSector("Copper Refining")
                .makes(Good.COPPER, 9700)
                .uses(Good.ANODE, 9750)
                .setElectricityConsumption(6000)
                .setWaterConsumption(519)
                .setConsumables(553.57)         // 1,460 - 820.48 wages - 60.00 power - 25.95 water
                .setLandSqFt(540739)            // the Steel Foundry's ground per D$ of cost
                .setRoadLoad(849)               // 9,750 t in and 9,700 t out
                .setStock(29100)
                .setJobs(JobType.NO_DIPLOMA, 108)
                .setJobs(JobType.DIPLOMA, 70)
                .setJobs(JobType.COLLEGE_ENGINEERING, 18)
                .setJobs(JobType.UNIV_SCIENCE, 4)
                .setSince(1900)
                .setId(125));
        templates.add(new BuildingsTemplate("Scrap Copper Refinery", BuildingType.HEAVY_INDUSTRY)   // the city's old copper and scrap into cathode
                .setCashCost(215380)
                .setConstructionPoints(107690)
                .setConstructionMaterials(3590)
                .setSector("Copper Refining")
                .makes(Good.COPPER, 4000)
                .uses(Good.COPPER_SCRAP, 4400)
                .setOldMetal(Good.COPPER, 4400)
                .setElectricityConsumption(5500)
                .setWaterConsumption(476)
                .setConsumables(876.72)         // 1,776 (the study's -0.02%) - 820.48 wages - 55.00 power - 23.80 water
                .setLandSqFt(841150)            // the Steel Foundry's ground per D$ of cost
                .setRoadLoad(367)               // 4,400 t in and 4,000 t out
                .setStock(12000)
                .setJobs(JobType.NO_DIPLOMA, 108)
                .setJobs(JobType.DIPLOMA, 70)
                .setJobs(JobType.COLLEGE_ENGINEERING, 18)
                .setJobs(JobType.UNIV_SCIENCE, 4)
                .setSince(1900)
                .setId(126));
        templates.add(new BuildingsTemplate("Rod Mill", BuildingType.HEAVY_INDUSTRY)   // cathode into wire rod
                .setCashCost(34614)
                .setConstructionPoints(17307)
                .setConstructionMaterials(577)
                .setSector("Copper Refining")
                .makes(Good.COPPER_ROD, 8000)
                .uses(Good.COPPER, 8016)
                .setElectricityConsumption(1100)
                .setWaterConsumption(95)
                .setConsumables(500.57)         // 846 - 329.68 wages - 11.00 power - 4.75 water
                .setLandSqFt(135185)            // the Steel Foundry's ground per D$ of cost
                .setRoadLoad(699)               // 8,016 t in and 8,000 t out
                .setJobs(JobType.NO_DIPLOMA, 43)
                .setJobs(JobType.DIPLOMA, 28)
                .setJobs(JobType.COLLEGE_ENGINEERING, 7)
                .setJobs(JobType.UNIV_SCIENCE, 2)
                .setSince(1900)
                .setId(127));
        templates.add(new BuildingsTemplate("Wire & Cable Works", BuildingType.HEAVY_INDUSTRY)   // rod into wire and cable, Manufacturing's
                .setCashCost(84620)
                .setConstructionPoints(42310)
                .setConstructionMaterials(1410)
                .setSector("Manufacturing")
                .makes(Good.WIRE_CABLE, 2000)
                .uses(Good.COPPER_ROD, 2000)
                .setElectricityConsumption(2500)
                .setWaterConsumption(216)
                .setConsumables(3176.2)         // 4,820 - 1,608.00 wages - 25.00 power - 10.80 water: its insulation
                .setLandSqFt(1660377)           // the Fabrication Shop's ground per D$ of cost
                .setRoadLoad(175)               // 2,000 t in and 2,000 t out
                .setJobs(JobType.NO_DIPLOMA, 200)
                .setJobs(JobType.DIPLOMA, 184)
                .setJobs(JobType.COLLEGE_ENGINEERING, 16)
                .setSince(1900)
                .setId(128));

        /* --------------------- FORESTRY (0.7.138, batch I9) ---------------------
           docs/studies/spec-materials.md 2.1, 2.2, 2.11 and 5's I9 row; the
           study's (materials-chains-research.md) 5.4 and 5.7; the zoning study's
           8.4 and Jerus's A12 (2026-10-10). Forestry, on the end of Sectors.KEYS
           after Copper Refining, cuts the forest the law lets it cut and plants on
           its zone. Its four:
             - the LOGGING CAMP: 1,000 m3 of sawlogs and 1,000 of pulpwood a month;
             - the HARVESTING OPERATION: 6,250 and 6,250, a harvester and
               forwarder, 1973 (research-design.md E14);
             - the TREE PLANTATION: 1,000 ha growing 20 m3 a ha a year;
             - the WOODLOT: 100 ha the same (A12), so a small zone fills in steps.
           The house conventions (spec 2.2), as I4's to I8's rows: cash the all-in
           cost over 1.3, material a sixtieth of the cash, points a half, cash
           taking the material's rounding; the study's posts split by the mines'
           75/20/5/0 by largest remainder, ties to the less skilled, the woodlot one
           post (half the plantation's tenth, rounded up to a person); no power or
           water - the study gives none, the crews' machines burn their own fuel
           and the plantations are hand work - so the consumables are the study's
           running cost less wages (the woodlot a tenth of the plantation's); the
           crews' ground the Steel Foundry's per D$ of cost, a plantation's its
           hectares; road load the logs out at 0.9 t a cubic metre at the Iron
           Mine's 420 for 2,500 t; no stock - logs are a flow good; no diesel, the
           study naming none. "since": 1900 but the Harvesting Operation's 1973.
           ------------------------------------------------------------------------------ */
        templates.add(new BuildingsTemplate("Logging Camp", BuildingType.MINING)   // a crew on the forest: 1,000 m3 of sawlogs and 1,000 of pulpwood a month
                .setCashCost(2316)
                .setConstructionPoints(1158)
                .setConstructionMaterials(38)
                .setSector("Forestry")
                .makes(Good.SAWLOGS, 1000)
                .makes(Good.PULPWOOD, 1000)
                .setElectricityConsumption(0)
                .setWaterConsumption(0)
                .setConsumables(18.82)          // runs 61 (the study's 5.4) - 42.18 wages: the saws' fuel and wear
                .setLandSqFt(9012)              // the Steel Foundry's ground per D$ of cost: its landing
                .setRoadLoad(302)               // 1,800 t of logs out, at the Iron Mine's 420 for 2,500 t
                .setJobs(JobType.NO_DIPLOMA, 8)
                .setJobs(JobType.DIPLOMA, 2)
                .setJobs(JobType.COLLEGE_ENGINEERING, 1)
                .setSince(1900)
                .setId(129));
        templates.add(new BuildingsTemplate("Harvesting Operation", BuildingType.MINING)   // a harvester and forwarder crew, 1973 (PIKA 75)
                .setCashCost(11544)
                .setConstructionPoints(5772)
                .setConstructionMaterials(192)
                .setSector("Forestry")
                .makes(Good.SAWLOGS, 6250)
                .makes(Good.PULPWOOD, 6250)
                .setElectricityConsumption(0)
                .setWaterConsumption(0)
                .setConsumables(148.52)         // 217 - 68.48 wages: the machines' diesel and wear
                .setLandSqFt(45062)             // the Steel Foundry's ground per D$ of cost
                .setRoadLoad(1890)              // 11,250 t of logs out
                .setJobs(JobType.NO_DIPLOMA, 13)
                .setJobs(JobType.DIPLOMA, 4)
                .setJobs(JobType.COLLEGE_ENGINEERING, 1)
                .setSince("E14")
                .setId(130));
        templates.add(new BuildingsTemplate("Tree Plantation", BuildingType.MINING)   // 1,000 ha planted on Forestry's zone, 20 m3 a ha a year
                .setCashCost(1532)
                .setConstructionPoints(766)
                .setConstructionMaterials(26)
                .setSector("Forestry")
                .setElectricityConsumption(0)
                .setWaterConsumption(0)
                .setConsumables(5.66)           // 24 - 18.34 wages: seedlings and their care
                .setLandSqFt(107639104)         // its 1,000 ha
                .setRoadLoad(0)                 // nothing to ship: its wood is the forest's
                .setJobs(JobType.NO_DIPLOMA, 4)
                .setJobs(JobType.DIPLOMA, 1)
                .setSince(1900)
                .setId(131));
        templates.add(new BuildingsTemplate("Woodlot", BuildingType.MINING)   // a 100-ha woodlot (Jerus's A12), a tenth of a plantation
                .setCashCost(146)
                .setConstructionPoints(73)
                .setConstructionMaterials(3)
                .setSector("Forestry")
                .setElectricityConsumption(0)
                .setWaterConsumption(0)
                .setConsumables(0.566)          // a tenth of the plantation's: its seedlings
                .setLandSqFt(10763910)          // its 100 ha
                .setRoadLoad(0)                 // nothing to ship
                .setJobs(JobType.NO_DIPLOMA, 1)
                .setSince(1900)
                .setId(132));

        /* --------------------- WOOD PRODUCTS (0.7.140, batch I10) ---------------------
           docs/studies/spec-materials.md 2.1, 2.2, 2.7, 2.8 and 5's I10 row; the
           study's (materials-chains-research.md) 1.6 and 5.3 to 5.6. Wood
           Products, on the end of Sectors.KEYS after Forestry, makes goods of its
           logs. Its six, the study's 5.4:
             - the SAWMILL: 2,080 m3 of lumber and 1,640 m3 of residues (chips and
               sawdust) from 4,000 m3 of sawlogs;
             - the LARGE SAWMILL: 20,020 and 15,785 from 38,500;
             - the PANEL MILL: 15,000 m3 of OSB from 27,750 m3 of pulpwood, its
               resin in its upkeep;
             - the PULP MILL: 11,000 t of pulp from 28,000 m3 of pulpwood and
               21,500 m3 of residues, its black liquor and bark burned for its own
               power: 13,500 kW, all sold (the study's 1.6);
             - the PAPER MILL: 5,500 t of paper from 5,775 t of pulp, its drying
               steam 850,000 L of fuel oil (the study's 5.6, Q16);
             - the WOOD PELLET MILL: 6,000 t of pellets from 13,200 m3 of residues.
           The house conventions (spec 2.2), as I4's to I9's rows: cash the all-in
           cost over 1.3, material a sixtieth of the cash, points a half, cash
           taking the material's rounding; posts split by their families by
           largest remainder, ties to the less skilled - the sawmills, the panel
           mill and the pellet mill the heavy plants' 54/35/9/2, the pulp mill pulp
           and paper's 42/37/17/4, the paper mill the study's own 50/45/20/5;
           power the research's kWh a unit over the study's 730-hour month - the
           sawmills 104 a m3 of lumber (the middle of 99-109 [W27]), the panel mill
           207 a m3 [W34], the pellet mill the Pelletising Plant's 5,750 kW for
           150,000 t (the spec's "pellets est." is not in the tree) - the paper
           mill the study's 4,900 kW, and the pulp mill none bought, its boiler
           meeting its draw; water the study's for the pulp and paper mills, else
           the Steel Mini-Mill's 320 for 3,700 kW; ground the paper mill's 19 ha,
           the rest the Steel Foundry's per D$ of cost; road load the tonnes in
           and out (lumber 0.5 t a m3, OSB 0.62, logs and residues 0.9) at the
           Steel Foundry's 110 for 2,520 t; stock three months of each stockable
           output; consumables the study's running cost less wages, the power
           bought and water - and the paper mill's fuel at the middle of fuel
           oil's band, the study naming no price. "since": 1900 but the Panel
           Mill, E19 at 1981 (FPL-GTR-59), and Wood Pellet Mill, E20 at retained
           1970 (FPL-RP-656 dates only the decade; R2e).
           ------------------------------------------------------------------------------ */
        templates.add(new BuildingsTemplate("Sawmill", BuildingType.HEAVY_INDUSTRY)   // sawlogs into lumber, chips and sawdust
                .setCashCost(11544)
                .setConstructionPoints(5772)
                .setConstructionMaterials(192)
                .setSector("Wood Products")
                .makes(Good.LUMBER, 2080)
                .makes(Good.RESIDUES, 1640)
                .uses(Good.SAWLOGS, 4000)
                .setElectricityConsumption(296)
                .setWaterConsumption(26)
                .setConsumables(28.3)           // runs 177 (the study's 5.4) - 144.44 wages - 2.96 power - 1.30 water
                .setLandSqFt(45062)             // the Steel Foundry's ground per D$ of cost
                .setRoadLoad(267)               // 3,600 t of logs in, 1,040 t of lumber and 1,476 t of residues out
                .setStock(6240)
                .setJobs(JobType.NO_DIPLOMA, 19)
                .setJobs(JobType.DIPLOMA, 12)
                .setJobs(JobType.COLLEGE_ENGINEERING, 3)
                .setJobs(JobType.UNIV_SCIENCE, 1)
                .setSince(1900)
                .setId(133));
        templates.add(new BuildingsTemplate("Large Sawmill", BuildingType.HEAVY_INDUSTRY)   // the same at ten times the scale
                .setCashCost(115386)
                .setConstructionPoints(57693)
                .setConstructionMaterials(1923)
                .setSector("Wood Products")
                .makes(Good.LUMBER, 20020)
                .makes(Good.RESIDUES, 15785)
                .uses(Good.SAWLOGS, 38500)
                .setElectricityConsumption(2852)
                .setWaterConsumption(247)
                .setConsumables(267.83)         // 844 - 535.30 wages - 28.52 power - 12.35 water
                .setLandSqFt(450616)            // the Steel Foundry's ground per D$ of cost
                .setRoadLoad(2570)              // 34,650 t in, 24,217 t out, at the Steel Foundry's 110 for 2,520 t
                .setStock(60060)
                .setJobs(JobType.NO_DIPLOMA, 70)
                .setJobs(JobType.DIPLOMA, 45)
                .setJobs(JobType.COLLEGE_ENGINEERING, 12)
                .setJobs(JobType.UNIV_SCIENCE, 3)
                .setSince(1900)
                .setId(134));
        templates.add(new BuildingsTemplate("Panel Mill", BuildingType.HEAVY_INDUSTRY)   // OSB, commercial 1981 (FPL-GTR-59, E19)
                .setCashCost(107690)
                .setConstructionPoints(53845)
                .setConstructionMaterials(1795)
                .setSector("Wood Products")
                .makes(Good.PANELS, 15000)
                .uses(Good.PULPWOOD, 27750)
                .setElectricityConsumption(4253)
                .setWaterConsumption(368)
                .setConsumables(888.83)         // 1,360 - 410.24 wages - 42.53 power - 18.40 water: its resin
                .setLandSqFt(420575)            // the Steel Foundry's ground per D$ of cost
                .setRoadLoad(1496)              // 24,975 t in, 9,300 t out
                .setStock(45000)
                .setJobs(JobType.NO_DIPLOMA, 54)
                .setJobs(JobType.DIPLOMA, 35)
                .setJobs(JobType.COLLEGE_ENGINEERING, 9)
                .setJobs(JobType.UNIV_SCIENCE, 2)
                .setSince("E19")
                .setId(135));
        templates.add(new BuildingsTemplate("Pulp Mill", BuildingType.HEAVY_INDUSTRY)   // pulpwood and residues cooked into pulp; its liquor and bark its own power
                .setCashCost(200006)
                .setConstructionPoints(100003)
                .setConstructionMaterials(3333)
                .setSector("Wood Products")
                .makes(Good.PULP, 11000)
                .uses(Good.PULPWOOD, 28000)
                .uses(Good.RESIDUES, 21500)
                .setElectricityConsumption(0)
                .setGen(13500)                  // 11,000 t of pulp at 0.9 MWh a tonne [W42], all sold
                .setWaterConsumption(11600)
                .setConsumables(713.76)         // 2,170 - 876.24 wages - 580.00 water; no power bought
                .setLandSqFt(781067)            // the Steel Foundry's ground per D$ of cost
                .setRoadLoad(2425)              // 44,550 t in, 11,000 t out
                .setStock(33000)
                .setJobs(JobType.NO_DIPLOMA, 84)
                .setJobs(JobType.DIPLOMA, 74)
                .setJobs(JobType.COLLEGE_ENGINEERING, 34)
                .setJobs(JobType.UNIV_SCIENCE, 8)
                .setSince(1900)
                .setId(136));
        templates.add(new BuildingsTemplate("Paper Mill", BuildingType.HEAVY_INDUSTRY)   // pulp into paper, its drying steam on fuel oil
                .setCashCost(115386)
                .setConstructionPoints(57693)
                .setConstructionMaterials(1923)
                .setSector("Wood Products")
                .makes(Good.PAPER, 5500)
                .uses(Good.PULP, 5775)
                .uses(Good.FUEL_OIL, 850000)
                .setElectricityConsumption(4900)
                .setWaterConsumption(1450)
                .setConsumables(338.7475)       // 1,380 - 526.50 wages - 49.00 power - 72.50 water - 393.25 fuel
                .setLandSqFt(2045143)           // its 19 ha (the study's 5.6)
                .setRoadLoad(529)               // 5,775 t of pulp and 842 t of fuel oil in, 5,500 t out
                .setStock(16500)
                .setJobs(JobType.NO_DIPLOMA, 50)
                .setJobs(JobType.DIPLOMA, 45)
                .setJobs(JobType.COLLEGE_ENGINEERING, 20)
                .setJobs(JobType.UNIV_SCIENCE, 5)
                .setSince(1900)
                .setId(137));
        templates.add(new BuildingsTemplate("Wood Pellet Mill", BuildingType.HEAVY_INDUSTRY)   // residues pressed into pellets
                .setCashCost(23070)
                .setConstructionPoints(11535)
                .setConstructionMaterials(385)
                .setSector("Wood Products")
                .makes(Good.WOOD_PELLETS, 6000)
                .uses(Good.RESIDUES, 13200)
                .setElectricityConsumption(230)
                .setWaterConsumption(20)
                .setConsumables(54.64)          // 183 - 125.06 wages - 2.30 power - 1.00 water
                .setLandSqFt(90123)             // the Steel Foundry's ground per D$ of cost
                .setRoadLoad(780)               // 11,880 t in, 6,000 t out
                .setStock(18000)
                .setJobs(JobType.NO_DIPLOMA, 16)
                .setJobs(JobType.DIPLOMA, 10)
                .setJobs(JobType.COLLEGE_ENGINEERING, 3)
                .setJobs(JobType.UNIV_SCIENCE, 1)
                .setSince("E20")
                .setId(138));

        /* ----------------------- HAULAGE (FR2, 2026-10-18) -----------------------
           The trucks that carry the city leg of every bulk tonne, and the plant
           that makes them. Every figure and its source is in docs/queue/FR2.md,
           section 2 (the spec's R# are its Sources list); (est.) below is a
           figure derived or estimated, from what the line says.

           THE TRUCK DEPOT (id 139, Freight's, the new category HAULAGE). Keeps
           100 trucks (D6, est.), with a driver to each - 100 on the DIPLOMA tier,
           a licence and a school, not a degree - and about 25 mechanics, three
           of them the fleet's engineers (est.). D$12M and about 4 ha (430,000
           sq ft, est.); a workshop and a wash bay's 150 kW and 10 units of
           water (est.). Its construction points and materials are the
           Commercial Vehicle Plant's .11 and .024 of its cash, the game's own
           ratios. Its road load is its posts at the vehicle plants' ratio,
           about .9 a post (290 for 330 posts): the trucks' own load is the bulk
           stream's, as now.

           THE HEAVY TRUCK PLANT (id 140, Automotive's). The spec gives no
           figures: they are the Commercial Vehicle Plant's, scaled by the value
           of what it makes - 6 trucks at D$215k is D$1.29M a month against 150
           vans at D$68.1k, D$10.2M: 0.126 of the van plant (est.). Six a month
           is 55-70% of a mature city's replacement trucks (400-500 trucks, 120
           months' life, so 3.3-4.2 a month), as the Locomotive Works runs at
           about half: a larger plant would never be built, and the world sells
           trucks to a city without one. Its inputs are a truck's own weight in
           parts: 10 t of fabricated steel, 2 t of machinery (engine, gearbox,
           axles) and 40 L of lubricants, 15 t of tare in all (est.). */
        templates.add(new BuildingsTemplate("Truck Depot", BuildingType.HAULAGE)   // where the city's trucks are kept
                .setSector("Freight")
                .setTruckRoom(100)
                .setCashCost(12000)
                .setConstructionPoints(1320)
                .setConstructionMaterials(290)
                .setElectricityConsumption(150)
                .setWaterConsumption(10)
                .setLandSqFt(430000)
                .setRoadLoad(110)
                .setJobs(JobType.DIPLOMA, 122)
                .setJobs(JobType.COLLEGE_ENGINEERING, 3)
                .setId(139));
        templates.add(new BuildingsTemplate("Heavy Truck Plant", BuildingType.AUTOMOTIVE)   // the Commercial Vehicle Plant's, 0.126 of it
                .setSector("Automotive")
                .makes(Good.TRUCKS, 6)
                .uses(Good.FABRICATED_STEEL, 60)        // 10 t a truck
                .uses(Good.MACHINERY, 12)               // 2 t a truck: engine, gearbox, axles
                .uses(Good.LUBRICANTS, 6 * ham.citybuildersim.sectors.Automotive.LUBRICANT_LITRES_A_TRUCK)   // 40 L a truck
                .setCashCost(4415)
                .setConstructionPoints(487)
                .setConstructionMaterials(106)
                .setConsumables(552.1)   // MA3: its industry's purchases (BEA 3361MV) less its recipe's goods, proto.py
                .setElectricityConsumption(150)
                .setWaterConsumption(11)
                .setLandSqFt(120000)
                .setRoadLoad(37)
                .setStock(18)                            // three months
                .setJobs(JobType.NO_DIPLOMA, 25)
                .setJobs(JobType.DIPLOMA, 13)
                .setJobs(JobType.COLLEGE_ENGINEERING, 3)
                .setJobs(JobType.UNIV_SCIENCE, 1)
                .setId(140));

        /* ----------------------- THE RAIL DEPOT (FR7, 2026-10-18) -----------------------
           The railway's first station: a small goods yard, a few sidings, a
           shed and a team track, where the cars from a city's sidings are
           sorted into trains. Jerus, 2026-10-18: "a small freight station
           first". Every figure and its reasoning is in docs/queue/FR7.md,
           section 1.1; (est.) below is derived from the Rail Terminal's.

           IT IS A TENTH OF A TERMINAL, which is 50,000 of the terminal's
           500,000 tonnes (est.): its construction points and materials, its
           power and water, its ground, its road load and its posts are the
           terminal's x 0.1, rounded to whole numbers (the 72 college posts
           are 7). Its CASH is not: the rail ladder is per tonne and the
           smaller rung is dearer (the spur 2.8 a tonne, the line 2.6, the
           terminal 2.48), so the depot, the smallest station, prices at the
           spur's 2.8 a tonne - 140,000 for 50,000 - and the terminal stays
           the cheapest tonne of station there is.

           IT IS TRACK AS WELL (railCapacity 50,000): a station's own is its
           connection to the main line, so it counts in Freight.trackTonnes()
           and in the wagon sets the track needs. What makes it a station is
           stationTonnes, the tonnes a month it sorts (Freight, THE STATIONS).
           It is appended at the end because ids are permanent (141), where
           its neighbours the spur, the line and the terminal are 62 to 64. */
        templates.add(new BuildingsTemplate("Rail Depot", BuildingType.RAIL)   // a small goods yard: sidings, a shed, a team track
                .setSector("Freight")
                .setRailCapacity(50000)         // a station's own track, its connection to the main line
                .setStationTonnes(50000)        // tonnes a month it sorts: a tenth of the terminal's
                .setCashCost(140000)            // the spur's 2.8 a tonne - the ladder is per tonne
                .setConstructionPoints(18600)   // the terminal's x 0.1
                .setConstructionMaterials(3900)
                .setElectricityConsumption(560)
                .setWaterConsumption(26)
                .setLandSqFt(550000)
                .setRoadLoad(490)
                .setJobs(JobType.NO_DIPLOMA, 102)
                .setJobs(JobType.DIPLOMA, 39)
                .setJobs(JobType.COLLEGE_ENGINEERING, 7)
                .setId(141));

        /* ---------------------------- EDUCATION ----------------------------
           The other half of the labour market.

           Until these existed every skilled worker in the game had arrived from
           somewhere else. The city could attract a doctor and could never make
           one, so the eleven job types were a demand curve with no domestic
           supply behind it - and a measured city of 9,016 staffed 220 doctor
           posts out of a pool of labourers because nothing said it could not.

           HOW A SCHOOL WORKS. Capacity is PLACES, and throughput is places
           divided by the length of the course (EducationType.months()) - so a
           university with 2,000 seats and a four-year degree graduates about
           forty a month, not two thousand. The lag is not a special rule, it is
           that arithmetic, and the lag is the whole character of the mechanic.

           THE BASIC LADDER IS A PIPELINE. Elementary and middle school serve
           CHILD, high school serves TEEN, and the pipeline is only as wide as
           its narrowest stage: a city with elementary places for every child
           and one high school does not produce half-educated adults, it
           produces as many diplomas as the high school can seat.

           THE FOUR PROFESSIONAL SCHOOLS RAISE NOBODY'S LEVEL. They license one
           job type each. A city without a medical school can have all the
           graduates it likes and not one of them can be a doctor - the posts
           sit empty and the only doctors it will ever have are the ones who
           moved there.

           AND NOTHING REFUSES TO BE BUILT. Jerus: "basically there would be one
           student in the whole grad school, so cost ineffective basically." A
           Medical School is $78M to build and $1,150k a month to run before its
           280 staff are paid, against a throughput of six doctors a month at
           full enrolment. In a town of forty thousand it enrols nobody and
           costs the same. The eight-hundred-thousand-population figure everyone
           quotes is not a rule anywhere in this file; it is where the
           arithmetic stops being stupid.
           ------------------------------------------------------------------ */

        BuildingsTemplate elementarySchool = new BuildingsTemplate("Elementary School", BuildingType.EDUCATION)
                .setTeaches(EducationType.ELEMENTARY)
                .setCapacity(600)                // places
                .setCashCost(17984)
                .setConstructionPoints(1800)
                .setConstructionMaterials(666)
                .setUpkeep(38)
                .setElectricityConsumption(22)
                .setWaterConsumption(6)
                .setJobs(JobType.NO_DIPLOMA, 8)
                .setJobs(JobType.DIPLOMA, 14)
                .setJobs(JobType.COLLEGE_BUSINESS, 26)
                .setLandSqFt(60000)
                .setRoadLoad(45)
                .setId(31);

        templates.add(elementarySchool);

        BuildingsTemplate middleSchool = new BuildingsTemplate("Middle School", BuildingType.EDUCATION)
                .setTeaches(EducationType.MIDDLE)
                .setCapacity(500)                // places
                .setCashCost(19188)
                .setConstructionPoints(2100)
                .setConstructionMaterials(710)
                .setUpkeep(44)
                .setElectricityConsumption(26)
                .setWaterConsumption(7)
                .setJobs(JobType.NO_DIPLOMA, 8)
                .setJobs(JobType.DIPLOMA, 12)
                .setJobs(JobType.COLLEGE_BUSINESS, 28)
                .setLandSqFt(70000)
                .setRoadLoad(50)
                .setId(32);

        templates.add(middleSchool);

        BuildingsTemplate highSchool = new BuildingsTemplate("High School", BuildingType.EDUCATION)
                .setTeaches(EducationType.HIGH)
                .setCapacity(900)                // places
                .setCashCost(44966)
                .setConstructionPoints(4200)
                .setConstructionMaterials(1665)
                .setUpkeep(96)
                .setElectricityConsumption(60)
                .setWaterConsumption(15)
                .setJobs(JobType.NO_DIPLOMA, 16)
                .setJobs(JobType.DIPLOMA, 24)
                .setJobs(JobType.COLLEGE_BUSINESS, 52)
                .setJobs(JobType.COLLEGE_ENGINEERING, 8)
                .setLandSqFt(140000)
                .setRoadLoad(110)
                .setId(33);

        templates.add(highSchool);

        BuildingsTemplate communityCollege = new BuildingsTemplate("Community College", BuildingType.EDUCATION)
                .setTeaches(EducationType.COLLEGE)
                .setCapacity(700)                // places
                .setCashCost(32957)
                .setConstructionPoints(6000)
                .setConstructionMaterials(1220)
                .setUpkeep(145)
                .setElectricityConsumption(90)
                .setWaterConsumption(20)
                .setJobs(JobType.NO_DIPLOMA, 18)
                .setJobs(JobType.DIPLOMA, 30)
                .setJobs(JobType.COLLEGE_BUSINESS, 40)
                .setJobs(JobType.COLLEGE_ENGINEERING, 10)
                .setJobs(JobType.UNIV_SCIENCE, 6)
                .setLandSqFt(180000)
                .setRoadLoad(150)
                .setId(34);

        templates.add(communityCollege);

        BuildingsTemplate university = new BuildingsTemplate("University", BuildingType.EDUCATION)
                .setTeaches(EducationType.UNIVERSITY)
                .setCapacity(2000)                // places
                .setCashCost(209837)
                .setConstructionPoints(26000)
                .setConstructionMaterials(7771)
                .setUpkeep(620)
                .setElectricityConsumption(380)
                .setWaterConsumption(90)
                .setJobs(JobType.NO_DIPLOMA, 70)
                .setJobs(JobType.DIPLOMA, 95)
                .setJobs(JobType.COLLEGE_BUSINESS, 110)
                .setJobs(JobType.COLLEGE_ENGINEERING, 30)
                .setJobs(JobType.UNIV_SCIENCE, 44)
                .setJobs(JobType.UNIV_POLICY, 12)
                .setLandSqFt(620000)
                .setRoadLoad(520)
                .setId(35);

        templates.add(university);

        BuildingsTemplate medicalSchool = new BuildingsTemplate("Medical School", BuildingType.EDUCATION)
                .setTeaches(EducationType.MEDICAL)
                .setCapacity(420)                // places
                .setCashCost(167873)
                .setConstructionPoints(44000)
                .setConstructionMaterials(6217)
                .setUpkeep(1150)
                .setElectricityConsumption(520)
                .setWaterConsumption(190)
                .setJobs(JobType.NO_DIPLOMA, 40)
                .setJobs(JobType.DIPLOMA, 70)
                .setJobs(JobType.COLLEGE_HEALTH, 120)
                .setJobs(JobType.UNIV_DOCTOR, 34)
                .setJobs(JobType.UNIV_SCIENCE, 16)
                .setLandSqFt(480000)
                .setRoadLoad(380)
                .setId(36);

        templates.add(medicalSchool);

        BuildingsTemplate lawSchool = new BuildingsTemplate("Law School", BuildingType.EDUCATION)
                .setTeaches(EducationType.LAW)
                .setCapacity(360)                // places
                .setCashCost(41941)
                .setConstructionPoints(20000)
                .setConstructionMaterials(1554)
                .setUpkeep(520)
                .setElectricityConsumption(190)
                .setWaterConsumption(42)
                .setJobs(JobType.NO_DIPLOMA, 14)
                .setJobs(JobType.DIPLOMA, 34)
                .setJobs(JobType.COLLEGE_BUSINESS, 40)
                .setJobs(JobType.UNIV_LAW, 26)
                .setJobs(JobType.UNIV_POLICY, 8)
                .setLandSqFt(190000)
                .setRoadLoad(170)
                .setId(37);

        templates.add(lawSchool);

        BuildingsTemplate businessSchool = new BuildingsTemplate("Business School", BuildingType.EDUCATION)
                .setTeaches(EducationType.BUSINESS)
                .setCapacity(480)                // places
                .setCashCost(59960)
                .setConstructionPoints(18000)
                .setConstructionMaterials(2220)
                .setUpkeep(460)
                .setElectricityConsumption(175)
                .setWaterConsumption(38)
                .setJobs(JobType.NO_DIPLOMA, 13)
                .setJobs(JobType.DIPLOMA, 30)
                .setJobs(JobType.COLLEGE_BUSINESS, 46)
                .setJobs(JobType.UNIV_FINANCE, 24)
                .setJobs(JobType.UNIV_POLICY, 6)
                .setLandSqFt(175000)
                .setRoadLoad(165)
                .setId(38);

        templates.add(businessSchool);

        BuildingsTemplate instituteOfTechnology = new BuildingsTemplate("Institute of Technology", BuildingType.EDUCATION)
                .setTeaches(EducationType.ENGINEERING)
                .setCapacity(520)                // places
                .setCashCost(41926)
                .setConstructionPoints(33000)
                .setConstructionMaterials(1552)
                .setUpkeep(780)
                .setElectricityConsumption(640)
                .setWaterConsumption(70)
                .setJobs(JobType.NO_DIPLOMA, 22)
                .setJobs(JobType.DIPLOMA, 44)
                .setJobs(JobType.COLLEGE_ENGINEERING, 64)
                .setJobs(JobType.UNIV_HIGHTECH_ENG, 28)
                .setJobs(JobType.UNIV_SCIENCE, 18)
                .setLandSqFt(300000)
                .setRoadLoad(240)
                .setId(39);

        templates.add(instituteOfTechnology);

        /* ------------------------------ SAFETY ------------------------------
           Police and prisons (2026-09-11). Jerus: "crime is a function of
           unemployment, and tight or under households, we need police, and
           also prison." See Crime for what they do; this is what they cost.

           CAPACITY IS OFFICERS OR CELLS. Coverage is staffed officers against
           Crime.FULL_OFFICERS_PER_100K a hundred thousand people - twice
           Canada's 180 (StatCan, 2025) - so a Police Station keeps a city of
           33,000 at full coverage and 67,000 at Canada's level. A cell holds
           one prisoner for a six-month sentence.

           OFFICERS ARE COLLEGE JOBS. The Police Foundations diploma is a
           college programme and the game has no protective-services type, so
           the nearest post is COLLEGE_BUSINESS; correctional officers are
           DIPLOMA. Civilians are a third of police staff in Canada (75,107
           officers beside about 37,000 civilians).

           WHAT THEY COST. Every template totals cashCost + 18 x materials, at
           the 60/40 split of work against material the other city buildings
           carry:
             Police Headquarters  $180M, Halifax's proposed HQ (2026)
             Police Station       $45M, a divisional station a quarter its size
             Jail                 $360M, 300 beds at Ontario's $1.2M a bed
                                  (2,500 beds for $3bn, 2026)
             Penitentiary         $600M, 600 beds at $1.0M, for its scale
           and to run, payroll plus upkeep: about $74,000 a prisoner a year in
           the jail and $85,000 in the penitentiary at full, against $67,000
           provincial (2011-12) and $115,000 federal (2016). The upkeep is
           what feeds them - a prisoner buys nothing in the shops.
           ------------------------------------------------------------------ */

        BuildingsTemplate policeStation = new BuildingsTemplate("Police Station", BuildingType.SAFETY)
                .setSafety(SafetyType.POLICE)
                .setCapacity(120)                // officers
                .setCashCost(27000)
                .setConstructionPoints(5000)
                .setConstructionMaterials(1000)
                .setUpkeep(260)
                .setElectricityConsumption(60)
                .setWaterConsumption(6)
                .setJobs(JobType.NO_DIPLOMA, 12)
                .setJobs(JobType.DIPLOMA, 40)
                .setJobs(JobType.COLLEGE_BUSINESS, 120)
                .setLandSqFt(60000)
                .setRoadLoad(150)
                .setId(42);

        templates.add(policeStation);

        BuildingsTemplate policeHeadquarters = new BuildingsTemplate("Police Headquarters", BuildingType.SAFETY)
                .setSafety(SafetyType.POLICE)
                .setCapacity(500)                // officers
                .setCashCost(108000)
                .setConstructionPoints(22000)
                .setConstructionMaterials(4000)
                .setUpkeep(1200)
                .setElectricityConsumption(300)
                .setWaterConsumption(30)
                .setJobs(JobType.NO_DIPLOMA, 40)
                .setJobs(JobType.DIPLOMA, 170)
                .setJobs(JobType.COLLEGE_BUSINESS, 500)
                .setJobs(JobType.UNIV_SCIENCE, 20)
                .setJobs(JobType.UNIV_LAW, 8)
                .setJobs(JobType.UNIV_POLICY, 12)
                .setLandSqFt(180000)
                .setRoadLoad(520)
                .setId(43);

        templates.add(policeHeadquarters);

        BuildingsTemplate jail = new BuildingsTemplate("Jail", BuildingType.SAFETY)
                .setSafety(SafetyType.PRISON)
                .setCapacity(300)                // cells
                .setCashCost(216000)
                .setConstructionPoints(38000)
                .setConstructionMaterials(8000)
                .setUpkeep(650)
                .setElectricityConsumption(420)
                .setWaterConsumption(95)
                .setJobs(JobType.NO_DIPLOMA, 40)
                .setJobs(JobType.DIPLOMA, 190)
                .setJobs(JobType.COLLEGE_HEALTH, 14)
                .setJobs(JobType.COLLEGE_BUSINESS, 16)
                .setJobs(JobType.UNIV_POLICY, 4)
                .setLandSqFt(450000)
                .setRoadLoad(70)
                .setId(44);

        templates.add(jail);

        BuildingsTemplate penitentiary = new BuildingsTemplate("Penitentiary", BuildingType.SAFETY)
                .setSafety(SafetyType.PRISON)
                .setCapacity(600)                // cells
                .setCashCost(360000)
                .setConstructionPoints(62000)
                .setConstructionMaterials(13333)
                .setUpkeep(1500)
                .setElectricityConsumption(900)
                .setWaterConsumption(200)
                .setJobs(JobType.NO_DIPLOMA, 90)
                .setJobs(JobType.DIPLOMA, 400)
                .setJobs(JobType.COLLEGE_HEALTH, 36)
                .setJobs(JobType.COLLEGE_BUSINESS, 44)
                .setJobs(JobType.UNIV_DOCTOR, 4)
                .setJobs(JobType.UNIV_POLICY, 16)
                .setLandSqFt(1300000)
                .setRoadLoad(140)
                .setId(45);

        templates.add(penitentiary);

        /* =====================================================================
           THE BANK

           One building, and every loan in the city goes through it - the
           sectors', the treasury's bonds and the households' credit alike. What
           it buys is not a service the way a clinic or a school is: it is the
           price of borrowing. Until 0.7.7 a city with no branch paid eighteen
           points over the odds on everything it owed, because a bank with no
           capacity is infinitely strained and Bank.ratePremium() fell straight
           out of that. Since then a loan is priced from what it costs (Bank,
           WHAT A LOAN COSTS), and a city with no branch is lent the central
           bank's window money at that price; a branch brings the savers'
           deposits and the capital that let the bank lend on its own.

           It is also the first real employer of UNIV_FINANCE. There were
           sixty-four such posts in the whole building set before this and
           twenty-four of them were in a research institute, which made a
           finance degree a qualification for almost nothing.
           ===================================================================== */
        BuildingsTemplate bank = new BuildingsTemplate("Commercial Bank", BuildingType.COMMERCIAL);
        bank.setCapacity(0);
        bank.setCashCost(5681);
        bank.setConstructionPoints(4200);
        bank.setConstructionMaterials(211);
        bank.setUpkeep(190);
        bank.setElectricityConsumption(60);
        bank.setWaterConsumption(12);
        bank.setLandSqFt(45000);
        bank.setRoadLoad(60);
        /* =====================================================================
           TWENTY-NINE STAFF - 278, then 69, now the figure the world has

           The 278 was a building nobody had costed. The 69 was the first honest
           attempt at it, made the day the bank got an income statement, and it
           was measured against ONE MONTH of one branch. Over 1,202 months the
           answer is much harsher and it is the largest single number in the
           bank's life:

             interest earned      18,055,807
             payroll             -32,461,669     180% of every dollar it earned
             write-offs          -18,449,110     102%
             deposit interest     -2,945,257      16%
             wholesale funding      -239,812       1%
             = lifetime profit   -36,040,041

           A real bank's ENTIRE non-interest expense is 55-65% of revenue, of
           which payroll is a bit over half. This bank's wage bill alone was
           nearly twice its revenue, and 926 of the 944 months in which no loan
           was written off at all still ran a loss - 98%. The bankruptcies are
           the visible shocks; the machine underneath never worked at any book
           size it was allowed to reach.

           THREE ANCHORS, and they only reconcile if BOTH constants move:

             STAFF PER BRANCH. US commercial banking employs about 2.05m people
             across roughly 71,000 branches - 29 each, and that figure already
             carries every head-office, IT and back-office job spread over the
             counters, which is the right comparison because this game has one
             banking building and not three. 69 -> 29 is 2.4x.

             DEPOSITS PER BRANCH. About $18tn across the same 71,000 branches is
             $253M each. Bank.DEPOSITS_PER_BRANCH said $60M. That is 4.2x, and
             it moved with this.

             ASSETS PER EMPLOYEE. US banking holds about $24tn against those
             2.05m people - $11.7M each. This city ran $12.28bn of deposits
             across 150 branches of 69 - $1.19M each. That is 9.8x, and
             2.4 x 4.2 = 10.1. The staffing anchor and the deposit anchor
             multiply out to the productivity one, which is what says the two of
             them together are the whole of the gap rather than either alone.

           PAID_IN_PER_BRANCH was checked at the same time and left where it
           was: $2.2tn of US bank equity over 71,000 branches is $31M, and it
           says $32M. It was already right - see the note there.

           Still a substantial white-collar employer, and still an employer whose
           business case needs a loan book worth banking - which is the decision
           this building is meant to be. Since 0.7.19 the case for a branch past
           the first is its customers' account fees instead (Bank, THE BRANCHES,
           BY THEIR CUSTOMERS), and DEPOSITS_PER_BRANCH is retired: every deposit
           reaches the bank, online.
           ===================================================================== */
        bank.setJobs(JobType.NO_DIPLOMA, 2);
        bank.setJobs(JobType.DIPLOMA, 9);
        bank.setJobs(JobType.COLLEGE_BUSINESS, 13);
        bank.setJobs(JobType.UNIV_FINANCE, 4);
        bank.setJobs(JobType.UNIV_LAW, 1);
        bank.setId(40);
        templates.add(bank);

        /* =====================================================================
           BUSINESS SERVICES - THE THREE THE WORLD PAYS FOR

           The first private buildings in the game whose customer is not in the
           city. Everything else a business builds here sells to the people who
           live here, or sells a physical good dug out of the ground under them;
           these sell a month of somebody's work to a client somewhere else,
           which is the only kind of job creation that does not need the city to
           be bigger first.

           Every figure is sourced except one, and the exception is named. Per
           seat: 165 sq ft of floor (JLL's 2025 benchmark), 250 sq ft of LOT by
           analogy with the Police Headquarters at 240 per job - the same kind
           of building, multi-storey and mostly parking - 0.80 power units
           (EIA CBECS: 6,900 kWh a year per office worker, so 0.79 kW
           continuous) and 0.80 of road load, commuters with no freight. A
           three-hundred-seat centre draws a THIRD of the Steel Foundry's 750
           for eight times the jobs, which is this sector in one line.

           Cost is $550 a square foot all-in: fit-out is $307 sourced (Cushman
           & Wakefield 2026 Toronto, including the 22% furniture line; JLL's
           guide agrees at $295 for medium quality) and THE SHELL IS AN ESTIMATE
           at about $245. Every fit-out guide in existence prices the tenant
           interior only, on a building that already stands, and no sourced
           Canadian base-building figure could be found. That is the one number
           here to revisit. Split 40% material at $18,000 a unit, the standing
           convention for a building rather than a plant, and points at $8.4k of
           all-in cost each, the median across the buildings that already carry
           a building's 40% share.

           Three hundred seats is Nova Scotia's own average: 15,693 call-centre
           workers across 53 centres in 2007 is 296 apiece, and 3,700 across 13
           in 1999 is 285. A hundred and twenty for the engineering office is
           the middle of what Stantec's 32,000 staff across hundreds of offices
           implies - an inference, not a benchmark.

           No upkeep: this sector pays the same 1%-a-year maintenance every
           other building pays, and upkeep is the city's own line.
           ===================================================================== */
        BuildingsTemplate contactCentre = new BuildingsTemplate("Contact Centre", BuildingType.BUSINESS_SERVICES)
                .setSince("B2")
                .setCapacity(300)                   // seats
                .setCashCost(16335)
                .setConstructionPoints(3240)
                .setConstructionMaterials(605)
                .setUpkeep(0)
                .setSector("Business Services")
                .makes(Good.SUPPORT_WORK, 300)      // seat-months a month
                .setElectricityConsumption(240)
                .setWaterConsumption(6)
                .setLandSqFt(75000)
                .setRoadLoad(240)
                .setJobs(JobType.NO_DIPLOMA, 255)   // agents
                .setJobs(JobType.DIPLOMA, 36)       // team leads
                .setJobs(JobType.COLLEGE_BUSINESS, 9)
                .setId(46);

        templates.add(contactCentre);

        BuildingsTemplate sharedServices = new BuildingsTemplate("Shared Services Centre", BuildingType.BUSINESS_SERVICES)
                .setSince("B6")
                .setCapacity(300)                   // seats
                .setCashCost(16335)
                .setConstructionPoints(3240)
                .setConstructionMaterials(605)
                .setUpkeep(0)
                .setSector("Business Services")
                .makes(Good.BACK_OFFICE_WORK, 300)
                .setElectricityConsumption(240)
                .setWaterConsumption(6)
                .setLandSqFt(75000)
                .setRoadLoad(240)
                .setJobs(JobType.DIPLOMA, 90)
                .setJobs(JobType.COLLEGE_BUSINESS, 180)
                /* UNIV_POLICY, not UNIV_FINANCE, and the first draft had finance.
                   Finance is GATED on a Business School, so thirty posts of it
                   in an ungated building is a trap twice over: the seats can
                   never be staffed, which drags the whole centre's fill rate,
                   AND the licence premium takes that wage to four times the
                   band because posts outrun holders. Measured over 333 years:
                   payroll went to 95% of revenue and the sector went bust
                   nineteen times. Administration, which needs no licence, is
                   also the truer description of a shared-services back office. */
                .setJobs(JobType.UNIV_POLICY, 30)
                .setId(47);

        templates.add(sharedServices);

        /* ---------------------------------------------------------------------
           And the one with a gate on it. Seventy-eight licensed engineers, at
           senior professional pay, so this is also the most expensive payroll
           in the sector - and the licence premium (posts over holders, up to
           four times the band) bites first and hardest on a city that has no
           Institute of Technology.

           The premium alone is not enough to stop it being built, though,
           because the investment planner costs a building at nameplate and
           ignores the fill rate. So the licence is a hard refusal: see
           BuildingsTemplate.requiresLicence and Game.LICENCE_COVER_TO_OPEN.
           --------------------------------------------------------------------- */
        BuildingsTemplate engineeringOffice = new BuildingsTemplate("Engineering Services Office", BuildingType.BUSINESS_SERVICES)
                .setCapacity(120)                   // seats
                .setCashCost(6534)
                .setConstructionPoints(1300)
                .setConstructionMaterials(242)
                .setUpkeep(0)
                .setSector("Business Services")
                .makes(Good.ENGINEERING_WORK, 120)
                .setElectricityConsumption(96)
                .setWaterConsumption(2)
                .setLandSqFt(30000)
                .setRoadLoad(96)
                .setJobs(JobType.DIPLOMA, 12)
                .setJobs(JobType.COLLEGE_ENGINEERING, 30)
                .setJobs(JobType.UNIV_HIGHTECH_ENG, 78)
                .setRequiresLicence(JobType.UNIV_HIGHTECH_ENG)
                .setId(48);

        templates.add(engineeringOffice);

        /* =====================================================================
           MANUFACTURING - WHAT THE CITY MAKES OUT OF ITS OWN STEEL

           The ninth sector's three plants, and the first buildings in the game
           that BUY a traded good another sector makes. Everything here follows
           from two world prices and one wage schedule; nothing is a round
           number chosen to make a plant work.

           HOW TO READ THE ARITHMETIC, per plant, at founding (exchange rate 1)
           and with steel at the 1.284 import ceiling, which is what a city with
           no mills of its own pays:

                                 sells     steel      wages    left over
             Fabrication Shop    $2,652k    61.0%      20.4%      18.5%
             Fabrication Works   $6,630k    61.0%      16.7%      22.2%
             Machine Works       $1,620k    20.7%      49.1%      30.2%

           Every one of those is before power, water, repairs, property tax and
           interest, which together come to two or three points. A Steel Foundry
           on imported scrap leaves 31% by the same measure and MiningCheck
           calls that an electric-arc mill's margin, so the two fabrication
           plants are DELIBERATELY thinner than an ordinary plant on imported
           steel - and both go to 29% and 33% on local steel in the middle of
           the band, and to 39% and 43% on steel at its export floor. That
           spread is the mine-and-mill story one link up the chain and it is
           what the sector is for.

           THE TWO ARE BOUNDED BY DIFFERENT THINGS, which is the design and not
           a detail - see sectors.Manufacturing. Fabrication lives and dies on
           the steel price; the machine works lives and dies on the wage bill
           and the currency, like a contact centre but at a machinist's wage.

           WHERE THE FIGURES COME FROM

           Output per head. US Census NAICS 332, fabricated metal product
           manufacturing: $442.6bn of shipments over 1.44m employees is $307k a
           head a year. NAICS 333, machinery: $364k. The ratio between them,
           1.19, is the ratio between the Fabrication Shop's $19.6k a head a
           month and what a Machine Works would bill at the same productivity -
           and the Machine Works is set deliberately BELOW that, at $9.4k,
           because a plant in this game buys steel and nothing else. A real
           machine builder buys castings, motors, bearings and electronics from
           suppliers who are somewhere else; this one has no suppliers, so it
           employs the people who would have been at them. That is why its wage
           bill is half of revenue where a fabricator's is a fifth, and it is
           the honest consequence of the model rather than a thumb on it.

           Payroll share. NAICS 332 payroll is 19-22% of shipments and NAICS 333
           is about 18.5% - the Fabrication Shop's 20.4% and the Works' 16.7%
           are those numbers. The Machine Works' 49% is not, for the reason
           above, and it is the number to watch in a playtest.

           Capital, and this is the number that was wrong first. A structural
           fabrication shop - a clear-span bay with overhead cranes, a CNC beam
           line, welding and blast-and-paint - is quoted at $15-25m for a
           hundred-odd staff, and $16.0m was written down here on that basis. At
           $16.0m a Fabrication Shop clears 3.1% of its build cost a MONTH even
           on imported steel, which is a 37% annual return on the most expensive
           thing an investor can buy, and the first fixture that ran with it put
           up eleven thousand tonnes of capacity in thirty-six months in a town
           of seven hundred houses. It was the most profitable building in the
           game by a factor of three.

           Capital at ONE TIMES ANNUAL REVENUE, and the brake is the GROUND
           rather than the price. Jerus's call, 2026-09-13, taken against four
           measured calibrations over sixteen seeds of 333 years each:

                                median pop    smallest    price index   currency
             no ninth sector        16,834      13,764        0.799       0.603
             1x revenue            190,228     123,489        0.967       0.780
             2x revenue             89,700      65,938        0.888       0.675
             3x revenue             65,730      57,035        0.835       0.606

           WHAT THAT TABLE ACTUALLY SAYS, and it is not what it was run to
           find out: the price does not decide whether a city makes it, only
           how big it gets. Every calibration takes off in 16 of 16. Making the
           plants dearer does not restore the possibility of failure, it
           COMPRESSES the outcome - at 3x every one of sixteen cities lands
           between 57,035 and 80,003. Once a city can sell labour-embodied
           goods to somebody who is not here, the plateau has no bite, and that
           is the finding rather than the dial.

           So the dial was set where the ECONOMY reads best: at 1x the price
           index settles at 0.967 and the currency at 0.780, which is the
           closest this project has come to price stability and to a currency
           that stops appreciating - both of them standing problems with their
           own write-ups (claude/why-there-is-no-inflation.md). A sector that
           fixes two of those and makes the city five times bigger is worth
           having at its strong setting.

           AND THE LAND IS WHAT LIMITS IT. Jerus again: gate it on ground, so
           the city has to choose between a factory and a neighbourhood. A
           fabricator is the honest place for that - a shop is a clear-span bay
           with a LAYDOWN YARD around it, twenty tonnes of beam waiting to be
           cut and twenty more waiting for a truck, and real structural
           fabricators sit on ten to thirty acres. At 400 sq ft a tonne a month
           the two sheds become the most ground-hungry buildings in the game
           per post - 3,556 and 4,167 sq ft against a Steel Foundry's 2,368 and
           a Contact Centre's 250. The Machine Works is the opposite and is
           meant to be: machining happens indoors, so it is DENSER than the
           foundry at 1,282 (867 before MA3's crew), and pays for that in power instead at 7.0 kW a post.

           MEASURED, and the gate is a price rather than a wall: land use ends
           at 88-91% either way, but the ground under the marginal plant costs
           what a mature city charges for it. Median population 190,228 falls
           to 127,651, the cost of ground per person of housing goes from 10.59
           to 11.97 - so the tenants feel it, which is the choice being asked
           for - and the price index holds at 0.975. Doubling the land again
           takes the median to 86,580 and the index back down to 0.931, and
           puts housing findings in eleven seeds instead of three: that is the
           gate overshooting into the thing it was meant to price.

                                build cost      land   imported steel   mid band
             Fabrication Shop      $31.8m     480,000       1.55%/mo     2.41%/mo
             Fabrication Works     $79.6m   1,150,000       1.86%/mo     2.72%/mo
             Machine Works         $19.4m     150,000       2.51%/mo     2.81%/mo

           MA3 (2026-12-07, docs/studies/manufacturing-margin.md 7.4): the
           table above is the old design's. Each is built since at its
           industry's assets a sale (the 2022 Economic Census: fabricated metal
           0.41 of a year's shipments, machinery 0.33), $12.9m, $32.4m and
           $10.2m all-in, and buys what its industry buys besides its steel
           (consumables, BEA's use tables); ManufacturingCheck's "the three
           plants" holds the figures. The ground is still the brake.

           Fabrication is still the one that wants a mill next door - the gap
           from imported steel to local is most of a point, where the machine
           works, whose steel is only a fifth of what it spends, barely moves.
           That is the mine-and-mill story one link further up and the first
           reason in this game to put three things near each other.

           Split 30% material for the two sheds and 25% for the machine plant,
           which is the plant convention rather than the building one (the Steel
           Foundry is 25%). Points at $13.0k for the sheds and $17.0k for the
           machine plant, between the Contact Centre's $8.4k and the Foundry's
           $21.4k, which is where a building that is half shed and half
           equipment belongs. The LAND is not in any of that: a lot is bought
           at the going rate on the day the plant is ordered, and taxed every
           month after, which is exactly why it works as the brake.

           Steel in. 1.05 tonnes a tonne fabricated - real shop yield is 92-97%
           - and 1.45 for machinery, where the swarf goes.

           FILED UNDER HEAVY_INDUSTRY, not under a category of its own, and
           that is a change from how Business Services was added. Business
           Services got its own row because the thing a player has to
           understand about it is the one thing it does not share with a mill.
           A fabrication shop shares everything with a mill except the input:
           it is heavy, it is dirty, it is on the same kind of lot, it sells to
           the same foreign buyers, and it is the building a player is looking
           for when they go and look at the mills. BuildingType is only the
           build-menu group and the tax band - the property tax is struck per
           SECTOR, not per type (TaxPolicy.effectiveMonthlyPropertyRate) - so
           sharing the category costs nothing and puts the three plants on the
           shelf next to the two mills that feed them.
           ===================================================================== */
        BuildingsTemplate fabricationShop = new BuildingsTemplate("Fabrication Shop", BuildingType.HEAVY_INDUSTRY)
                .setCashCost(9059).setConstructionPoints(995).setConstructionMaterials(216)
                .setConsumables(145.7)   // MA3: its industry's purchases (BEA 332) less its recipe's goods, proto.py
                .setSector("Manufacturing")
                .makes(Good.FABRICATED_STEEL, 1200).uses(Good.STEEL, 1260)
                .uses(Good.LUBRICANTS, 1200 * ham.citybuildersim.sectors.Manufacturing.LUBRICANT_LITRES_A_TONNE_FABRICATED)   // 0.7.83: 2 L a tonne
                .setElectricityConsumption(190).setWaterConsumption(18)
                .setLandSqFt(480000).setRoadLoad(200)
                .setJobs(JobType.NO_DIPLOMA, 68)
                .setJobs(JobType.DIPLOMA, 62)
                .setJobs(JobType.COLLEGE_ENGINEERING, 5).setId(49);

        templates.add(fabricationShop);

        /* ---------------------------------------------------------------------
           The machine plant, and the one that does NOT want a yard. Eight
           hundred and twenty kilowatts against the shop's hundred and ninety -
           7.0 a post on MA3's crew (4.7 on the old), where a contact centre draws 0.8 and a steel foundry
           19.7 - because machine tools, heat treatment and compressed air run
           all shift, and a quarter of the shop's ground per POST, because all
           of it happens under a roof. It is the rung a city with no room left
           can still build.

           Twenty NO_DIPLOMA against seventy-one DIPLOMA and twenty-three
           COLLEGE_ENGINEERING since MA3, a machine shop's crew for what it
           sells (the 2022 Economic Census's 332710, US$197.4 thousand a worker
           a year; thirty, a hundred and five and thirty-four before), which is the whole
           difference from the shop next door: this one wants machinists and
           technicians, so it is the rung a city with a college can build and
           the fabrication shop is the one it can build first.

           UNIV_SCIENCE and not UNIV_HIGHTECH_ENG for the three design posts,
           because high-tech engineering is GATED on an Institute of Technology
           and gated posts in an ungated building is the trap the Shared
           Services Centre paid for: the seats can never be staffed, which drags
           the whole plant's fill rate, and the licence premium takes that wage
           to four times the band because posts outrun holders. Measured over
           333 years it put payroll at 95% of revenue and sent that sector bust
           nineteen times. Applied science needs no licence, and a production
           engineer in a machine shop is not a P.Eng. signing drawings.
           --------------------------------------------------------------------- */
        BuildingsTemplate machineWorks = new BuildingsTemplate("Machine Works", BuildingType.HEAVY_INDUSTRY)
                .setCashCost(7612).setConstructionPoints(597).setConstructionMaterials(141)
                .setConsumables(822.2)   // MA3: its industry's purchases (BEA 333) less its recipe's goods, proto.py
                .setSector("Manufacturing")
                .makes(Good.MACHINERY, 180).uses(Good.STEEL, 261)
                .uses(Good.LUBRICANTS, 180 * ham.citybuildersim.sectors.Manufacturing.LUBRICANT_LITRES_A_TONNE_OF_MACHINERY)   // 0.7.83: 10 L a tonne
                .setElectricityConsumption(820).setWaterConsumption(24)
                .setLandSqFt(150000).setRoadLoad(190)
                .setJobs(JobType.NO_DIPLOMA, 20)
                .setJobs(JobType.DIPLOMA, 71)
                .setJobs(JobType.COLLEGE_ENGINEERING, 23)
                .setJobs(JobType.UNIV_SCIENCE, 3).setId(50);

        templates.add(machineWorks);

        /* ---------------------------------------------------------------------
           And the same trade at scale. Two and a half times the shop's output
           on two times its people, which is what a beam line and a bigger
           crane bay buy you; the payroll share falls from 20.4% to 16.7% and
           that is the whole of the economy of scale.

           TWO HUNDRED AND SEVENTY-SIX POSTS on twenty-six acres, which makes
           this a late-game object by arithmetic rather than by a gate: the
           building is $32.4m since MA3 ($79.6m before) and the ground under it is whatever a city that
           has already grown charges for eleven and a half city blocks. The
           staffing floor still does more work here than anywhere in the game
           bar the Contact Centre - see Sector.MIN_STAFFABLE_TO_ORDER for what
           happened the last time a three-hundred-post building could be
           ordered into a village.
           --------------------------------------------------------------------- */
        BuildingsTemplate fabricationWorks = new BuildingsTemplate("Fabrication Works", BuildingType.HEAVY_INDUSTRY)
                .setCashCost(22648).setConstructionPoints(2489).setConstructionMaterials(539)
                .setConsumables(364.1)   // MA3: its industry's purchases (BEA 332) less its recipe's goods, proto.py
                .setSector("Manufacturing")
                .makes(Good.FABRICATED_STEEL, 3000).uses(Good.STEEL, 3150)
                .uses(Good.LUBRICANTS, 3000 * ham.citybuildersim.sectors.Manufacturing.LUBRICANT_LITRES_A_TONNE_FABRICATED)   // 0.7.83: 2 L a tonne
                .setElectricityConsumption(440).setWaterConsumption(40)
                .setLandSqFt(1150000).setRoadLoad(480)
                .setJobs(JobType.NO_DIPLOMA, 142)
                .setJobs(JobType.DIPLOMA, 122)
                .setJobs(JobType.COLLEGE_ENGINEERING, 11)
                .setJobs(JobType.UNIV_SCIENCE, 1).setId(51);

        templates.add(fabricationWorks);

        /* =====================================================================
           AGRICULTURE - THE GROUND UNDER THE LOAF

           The tenth sector's three, and the first buildings in this game whose
           cost is not the building. A Mixed Farm's shed and machinery come to
           $1.19m; the twenty-four city blocks under it come to $3.1m in a young
           city and $144m in a grown one. Everything interesting about this
           sector is that second number.

           HOW TO READ IT, per building, with crops in the middle of their band:

                                 grows      posts    power    ground    a month
             Mixed Farm            500 t        5     25 kW    55 ac    $144k
             Grain Farm          1,200 t        8     60 kW   165 ac    $346k
             Greenhouse Complex  2,400 t       45  2,500 kW     9 ac    $691k

           FIVE PEOPLE ON FIFTY-FIVE ACRES, AND FORTY-FIVE ON NINE. That
           contrast is the sector in one line and both halves of it are real: a
           mixed field farm of this size in Nova Scotia is one or two full-time
           people and some seasonal help, and a hectare of Dutch glass is about
           one person per quarter acre, picking by hand. Five and eight are
           already generous against the field figures; forty-five is what the
           glass actually takes.

           The first cut had eighteen and twenty-six, which was six times a real
           farm's crew, and it is what killed the sector in its first measured
           run - a field cannot carry an industrial payroll on a commodity
           price. Labour is now about a seventh of what a field sells and power
           a five-hundredth, which is Jerus's brief exactly ("labour and energy
           cheap") and is also what farming is: roughly 9% of a Canadian farm's
           cash costs are wages and 4% fuel and electricity. What a farm spends
           is ground and machinery, and the game charges it for the ground
           twice: once at the going rate when the lot is bought, and again every
           month as property tax on what that lot would fetch.

           WHICH MAKES THE SECTOR A CLOCK. At a young city's $1.30 a square foot
           all three clear about two and a half percent of what they cost a
           month, which is the best return on the board. At a grown city's $60:

                                 early     late      and why
             Mixed Farm          2.49%    0.074%     twenty-four blocks of ground
             Grain Farm          2.35%    0.075%     seventy-two blocks
             Greenhouse Complex  2.57%    0.96%      four blocks

           Thirteen times, and it is the whole late game of this sector. A field
           is the cheap way to grow food in a town and an impossible way to grow
           it in a city; glass is the reverse. That is the Netherlands, and
           Leamington, and every acre under plastic anybody ever put next to a
           city instead of away from one.

           WHAT A CITY CAN ACTUALLY FEED ITSELF. A city of 130,000 eats 130,000
           units of food a month, which is 20,000 tonnes of crops at six and a
           half units to the tonne. In fields that is forty Mixed Farms on 96
           million square feet, against the 150 million a city that size owns -
           so a city CANNOT grow its own dinner without giving up most of itself,
           and the crop market has an import ceiling for exactly that reason. In
           glass the same 20,000 tonnes is thirteen complexes on five million
           square feet, or three percent of the city. The whole sector is that
           comparison.

           THE YIELDS ARE COMPRESSED AND THERE IS NO HONEST WAY ROUND IT. A
           Mixed Farm grows 106 tonnes an acre a year where a real mixed farm
           grows two to four. Every plant in this game is compressed - a Steel
           Foundry does 1,200 tonnes a month on two acres where a real mini-mill
           needs fifty - but heavy industry is compressed about twenty-five times
           and this is compressed about fifty. It has to be, because agriculture
           is a REGIONAL land use and this game's map is a city: at real
           intensity one farm would be four hundred blocks and feed two hundred
           people. Compressed, the decision survives - fields or houses, and how
           much of your dinner you are willing to buy from strangers - and the
           decision is the point.

           Water is small on purpose and it is the one figure here that is not
           what it looks like. Irrigation is most of the fresh water anybody uses
           anywhere, but a farm takes it from a river or a well; it does not buy
           it from the city at $5 a thousand gallons. What these three draw is
           what they take off the mains - the yard, the dairy, the packing shed,
           and for the greenhouse a recirculating system that really is on
           treated water.
           ===================================================================== */
        BuildingsTemplate mixedFarm = new BuildingsTemplate("Mixed Farm", BuildingType.AGRICULTURE)
                .setCashCost(240).setConstructionPoints(25).setConstructionMaterials(4)
                .setSector("Agriculture")
                /*
                 * A MIXED FARM IS CALLED MIXED BECAUSE IT KEEPS ANIMALS.
                 * It made crops and nothing else until 2026-09-16, which made
                 * it a small Grain Farm rather than a different trade. Its crop
                 * line falls from 125 to 69 because most of what it grows now
                 * goes into its own animals instead of to market - the revenue
                 * is the same, the goods are not.
                 */
                .makes(Good.CROPS, 69)
                .makes(Good.DAIRY_EGGS, 5000)
                .makes(Good.MEAT, 1400).setStock(15000)
                // its tractors' fuel (R1c): buildings.json's readme, RECIPES
                .uses(Good.DIESEL, 1770).uses(Good.PETROL, 300)
                .setElectricityConsumption(8).setWaterConsumption(30)
                .setLandSqFt(600000).setRoadLoad(8)
                .setJobs(JobType.NO_DIPLOMA, 2)
                .setJobs(JobType.DIPLOMA, 1).setId(52);

        templates.add(mixedFarm);

        /* ---------------------------------------------------------------------
           And the same thing at three times the size on two and a half times as
           few people an acre, which is what a combine is for. Seventy-two city
           blocks - by a wide margin the largest footprint in the game, past the
           coal station's twenty - for twenty-six posts and sixty kilowatts. A
           grain farm is the purest statement this sector makes: it is ground,
           and almost nothing else.
           --------------------------------------------------------------------- */
        BuildingsTemplate grainFarm = new BuildingsTemplate("Grain Farm", BuildingType.AGRICULTURE)
                .setCashCost(1200).setConstructionPoints(100).setConstructionMaterials(17)
                .setSector("Agriculture")
                .makes(Good.CROPS, 500).setStock(1500)
                .uses(Good.DIESEL, 7080).uses(Good.PETROL, 1190)   // its tractors' fuel (R1c)
                .setElectricityConsumption(25).setWaterConsumption(70)
                .setLandSqFt(2400000).setRoadLoad(18)
                .setJobs(JobType.NO_DIPLOMA, 3)
                .setJobs(JobType.DIPLOMA, 1).setId(53);

        templates.add(grainFarm);

        /* ---------------------------------------------------------------------
           And the one that escapes the clock. Twenty times a field's yield off
           an acre, paid for in glass, people and electricity: $13.5m of
           structure where a Mixed Farm is $1.2m, forty-five posts against
           eighteen, and two and a half megawatts against twenty-five kilowatts -
           a hundred times the power for three times the crop, which is heating
           and lighting and is the actual trade a greenhouse makes.

           Real Dutch and Ontario glass runs about $1.5m an acre to build and
           uses roughly 400 kWh a square metre a year between heat and light.
           Nine acres at those figures is this building.

           It is never the cheap way to grow anything. It is simply the only way
           left once the ground is worth more than the harvest, and a city that
           has built its last field will build these instead - which is the
           sector having a late game at all.
           --------------------------------------------------------------------- */
        BuildingsTemplate greenhouse = new BuildingsTemplate("Greenhouse Complex", BuildingType.AGRICULTURE)
                .setCashCost(5600).setConstructionPoints(410).setConstructionMaterials(104)
                .setSector("Agriculture")
                /*
                 * GLASS EXISTS TO GROW SALAD, and a Greenhouse Complex making
                 * "crops" was the same abstraction as a Textile Mill making
                 * "food". Vegetables and fruit, seven to three by value, at the
                 * revenue it always had.
                 */
                .makes(Good.VEGETABLES, 154000)
                .makes(Good.FRUIT, 47500).setStock(300000)
                .setElectricityConsumption(940).setWaterConsumption(150)
                .setLandSqFt(150000).setRoadLoad(34)
                .setJobs(JobType.NO_DIPLOMA, 12)
                .setJobs(JobType.DIPLOMA, 4)
                .setJobs(JobType.COLLEGE_ENGINEERING, 1).setId(54);

        templates.add(greenhouse);

        /* =====================================================================
           THE LIVESTOCK FARM, AND WHY IT IS THE DEAREST THING IN THE CATALOGUE
           PER ACRE.

           Jerus's rule for the whole of agriculture: "just purely $ math, if its
           more cost effective then it feeds itself... just that it usually
           isnt". So nothing here is aimed at a self-sufficiency figure. The
           yields are struck off real revenue per acre relative to grain, and
           the capital is struck off what a real dairy operation costs per acre -
           roughly FIVE TIMES a grain farm's, because a milking parlour, the
           herd and its quota are most of the money and the ground is not.

           What falls out: revenue of about 840 a month against a build cost of
           13,000, which is 6.5% - against the Grain Farm's 18% and about the
           Greenhouse's 7%. Livestock is the worst business per dollar on the
           menu, which is the answer the arithmetic gives rather than one that
           was chosen, and it is why a city usually buys its meat from the world.

           PASTURE-FED, so it takes no feed line. That is honest for the
           Maritimes, and it is also what keeps Agriculture from being a sector
           that makes CROPS and uses CROPS at the same time - which the market
           would clear, but which would hand the greenhouse's vegetables a share
           of the cows' feed bill through the joint-cost split. The land IS the
           feed bill here, and there is a lot of it.
           ===================================================================== */
        BuildingsTemplate livestockFarm = new BuildingsTemplate("Livestock Farm", BuildingType.AGRICULTURE)
                .setCashCost(13000).setConstructionPoints(1080).setConstructionMaterials(184)
                .setSector("Agriculture")
                .makes(Good.DAIRY_EGGS, 210000)
                .makes(Good.MEAT, 30000).setStock(400000)
                .uses(Good.DIESEL, 26850).uses(Good.PETROL, 4510)  // its tractors' fuel (R1c)
                .setElectricityConsumption(120).setWaterConsumption(600)
                .setLandSqFt(5227200).setRoadLoad(40)
                .setJobs(JobType.NO_DIPLOMA, 9)
                .setJobs(JobType.DIPLOMA, 3).setId(55);

        templates.add(livestockFarm);

        /* =================================================================
           THE ELEVENTH SECTOR'S THREE PLANTS (2026-09-16)

           Jerus: "a new sector which makes the ready meals, processed meals,
           snacks, drinks, and cooking fats". Those five are 16.3kg of the
           reference basket's 50 and $51.40 of its $161.75 - a third of the
           shelf - and every gram of them was imported until today.

           THE YIELDS ARE STRUCK OFF REAL PROCESS FIGURES, then the crew is
           struck so the margin lands in the band every other plant occupies.
           That order matters, and the bakeries' own note says why: a real
           wheat-to-bread yield gave both ovens a 60% margin and made them the
           most profitable buildings in the game. Yield first, margin second.

           AND THE CAPITAL IS ONE YEAR OF REVENUE, which is Manufacturing's
           measured calibration rather than the ovens'. Priced off the
           Industrial Bakery instead - twenty-eight months of revenue - every
           one of these was refused by servicesItsOwnDebt() for four thousand
           months running: "not even one would cover its interest". A real food
           manufacturer carries five to eight months of revenue in assets, so
           twelve is generous and twenty-eight was the outlier. The ovens are
           the thing out of line here, not these.

           EACH PLANT SERVES ABOUT TWO AND A HALF THOUSAND PEOPLE, deliberately
           small. An
           Industrial Bakery feeds sixty thousand, which is most of a playtest
           city, and a plant a young city cannot fill is a plant a young city
           never builds - the Grain Farm's problem, one sector over. Three
           small rungs let a city of two thousand buy its first one and a city
           of a hundred thousand buy forty - the way a Convenience Store covers
           four hundred and eighty people rather than the whole town.

           AND THIS SECTOR CANNOT EXPORT ITS WAY OUT, which is the fact that
           forced the size. The world sells raw meat at $7.00 and buys processed
           meat at $5.60: a plant that imports its input at the ceiling and
           ships its output at the floor earns 27 CENTS A TONNE before wages.
           It is the mirror of Business Services, whose customer is only ever
           foreign - this one's customer is only ever here. A plant bigger than
           the city it stands in has nowhere to put the surplus, which is why
           the first version, sized at forty thousand people, ran a loss every
           month from the month it opened.

           EACH PLANT HAS ITS OWN COST STORY, which is the whole point of three
           rather than one - the same "two brakes" argument Manufacturing made:

             Meat Works      46% of revenue is MEAT. The meat price decides it.
             Snack & Oils    19% crops, the rest labour and the fryers.
             Bottling Plant   4% crops, and the first real water bill in the
                              game - a drink is mostly water.

           SIZED BY REVENUE PER WORKER, and the first three passes were not.

           The measure that matters for a maker in this economy is what one
           plant sells a month divided by how many people run it, because the
           wage is the one cost that follows the city up. Here is the game's
           own catalogue, at mid-band prices, on the day these were written:

             Bakery                $17.8k a head    pay 22% of revenue
             Industrial Bakery     $13.5k           pay 28%
             Steel Foundry         $33.6k           pay 12%
             Fabrication Shop      $19.6k           pay 20%
             Iron Mine             $11.5k           pay 33%

           The first calibration of these three came in at $10.7k, $6.3k and
           $6.0k a head - pay at 35%, 59% and 61% of revenue. A Bottling Plant
           was six people producing thirty tonnes a month, which is a tonne a
           day: a craft operation, not a plant. It cleared $12k a month at a
           founding city's wages and lost $20k at a grown one's, and the run
           showed exactly that - built at month 271, under water by month 288,
           the sector bankrupt with the plant still standing.

           These three are at $17.1k, $16.8k and $18.0k a head, pay 21-22% at
           mid-band and 28% at the export floor. The nameplates are two to
           four times the first pass against the same order of staff, which is
           also what a real line looks like.
           ================================================================= */

        /*
         * MEAT WORKS. 1.2kg of finished product per kilo of meat, which is the
         * rusk, the brine and the water a real sausage carries; a ready meal is
         * a quarter meat, two fifths vegetables and a tenth dry grains by
         * purchased weight. 12.5 tonnes out of 9.75 in, and the basket says
         * that feeds about five thousand people.
         *
         * THE DEAREST INPUT BILL OF ANY BUILDING IN THE GAME as a share of
         * what it sells: 46% at mid-band, and it stays 46% at the floor
         * because meat and sausage move together. That is the whole business.
         * On a city's own herd it clears about a quarter of revenue; on meat
         * landed at the world's ceiling the input bill alone is 73% and there
         * is nothing left for the wages. See sectors.FoodProcessing.
         */
        BuildingsTemplate meatWorks = new BuildingsTemplate("Meat Works", BuildingType.INDUSTRIAL)
                .setCashCost(1023).setConstructionPoints(98).setConstructionMaterials(19)
                .setSector("Food Processing")
                .makes(Good.PROCESSED_MEAT, 5000)
                .makes(Good.READY_MEALS, 7500).setStock(25000)
                .uses(Good.MEAT, 6000)
                .uses(Good.VEGETABLES, 3000)
                .uses(Good.GRAINS, 750)
                .setElectricityConsumption(8).setWaterConsumption(6)
                .setLandSqFt(6000).setRoadLoad(4)
                .setJobs(JobType.NO_DIPLOMA, 4)
                .setJobs(JobType.DIPLOMA, 1).setId(56);
        templates.add(meatWorks);

        /*
         * SNACK & OILS PLANT. Four kilos of potatoes make a kilo of crisps and
         * a tonne of oilseed presses to 420kg of oil; blended over a mixed line
         * that is three tonnes of crops a tonne of output. The crop bill is
         * small - 19% - and the fryers and the packing hall are not, which is
         * what makes this the labour-and-power rung. Eighteen tonnes a month
         * feeds about ten thousand people of both.
         *
         * THE WIDEST MARK-UP IN THE CATALOGUE, and it is not an accident of
         * the price table: crisps really are $10 a kilo made out of $0.44
         * potatoes. What stops it being a money printer is the band - a city
         * whose plants cover its own appetite pushes snacks down towards the
         * $6.20 floor, and the sales tax falls on value added, which is nearly
         * all of what this plant is.
         */
        BuildingsTemplate snackPlant = new BuildingsTemplate("Snack & Oils Plant", BuildingType.INDUSTRIAL)
                .setCashCost(1207).setConstructionPoints(116).setConstructionMaterials(22)
                .setSector("Food Processing")
                .makes(Good.SNACKS, 10000)
                .makes(Good.FATS, 8000).setStock(48000)
                .uses(Good.CROPS, 54)
                .setElectricityConsumption(15).setWaterConsumption(5)
                .setLandSqFt(7000).setRoadLoad(5)
                .setJobs(JobType.NO_DIPLOMA, 5)
                .setJobs(JobType.DIPLOMA, 1).setId(57);
        templates.add(snackPlant);

        /*
         * BOTTLING PLANT. A drink is about an eighth sugar and concentrate and
         * the rest water, so the crop line is a rounding error - 4% - and the
         * water line is real: forty units a month on $72k of revenue, eight
         * times a bakery's intensity per dollar and the first building in the
         * game whose utility bill is worth reading. Twelve kilos a head a
         * month is what the basket says a city drinks, so sixty tonnes serves
         * about five thousand people.
         *
         * WHICH MAKES IT THE WAGE PLANT. With almost no input bill to credit
         * against the sales tax, nearly everything this plant sells is value
         * added, and the two things that can eat it are the payroll and the
         * tax rate. A player who wants to know what a sales tax does to a
         * business can watch it here first.
         */
        BuildingsTemplate bottling = new BuildingsTemplate("Bottling Plant", BuildingType.INDUSTRIAL)
                .setCashCost(864).setConstructionPoints(83).setConstructionMaterials(16)
                .setSector("Food Processing")
                .makes(Good.DRINKS, 60000).setStock(162000)
                .uses(Good.CROPS, 8)
                .setElectricityConsumption(4).setWaterConsumption(40)
                .setLandSqFt(5000).setRoadLoad(8)
                .setJobs(JobType.NO_DIPLOMA, 3)
                .setJobs(JobType.DIPLOMA, 1).setId(58);
        templates.add(bottling);

        /* ------------------------------------------------------------------
           HYDRO STATION (HY1, id 144). Canada's power was mostly hydro from
           1900 (133,000 kW by 1900, over 90% of capacity 1920-50: the
           research's P1.12), and the game had only coal and wind. One
           station is one generating set and its share of the dam: 10 MW
           nameplate at a 45% capacity factor (IRENA's world figure for hydro
           in recent years), so 4.5 MW on average - the Wind Farm's
           arithmetic, 4,500 kW x 730 h / 720 kWh, is 4,560 units. 10 MW is a
           1900 station: Shawinigan's first was about 7.5 MW (c. 1901),
           Niagara's Adams station of 1895 ten sets of about 3.7 MW each.

           IRENA 2022, Renewable Power Generation Costs in 2021; credit and
           publication terms: tools/world/ATTRIBUTION.txt (CRL2).
           WHAT IT COSTS. $3,000 a kW, against IRENA's world average of about
           $2,135 (2021, rising), since small stations and Canada's run
           dearer: 21,920 at the Wind Farm's cash per dollar ($30.0M; the
           Wind Farm's 23,240 is $31.8M). Its construction points are the
           coal plant's points to cash (120,000 over 1,071,816 of cash),
           2,450; its materials the two plants' 1.85% of cash, 406. Per unit
           of average power it costs 4.8 of cash, the Wind Farm 2.9 and the
           coal plant 3.8, and the game has no intermittency, so the advice
           chooses wind over it almost everywhere: the real figures, kept.
           Its day is the 1900 city, when coal's fuel is dear.

           WHERE IT STANDS. It takes nothing from the river (water 0) and
           draws 20 of its own power. It stands on any ground, steep too, as
           a mine does (Game.standsAnywhere()): a dam's wings stand on the
           valley's sides, 10 acres of them, the powerhouse and the yard.
           And it needs a river with a drop on the ground the city owns, a
           station a slot of the river's mean power (HydroSites, "hydro"):
           an order past the slots is refused NO_RIVER. Five posts: two with
           no diploma, two with a diploma, an engineer.
           ------------------------------------------------------------------ */
        BuildingsTemplate hydroStation = new BuildingsTemplate("Hydro Station", BuildingType.ELECTRICITY)
                .setHydro(true)                     // needs a river with a drop the city owns
                .setCashCost(21920)                 // $30.0M all-in at $3,000/kW
                .setConstructionPoints(2450)        // the coal plant's points to cash
                .setConstructionMaterials(406)      // 1.85% of cash, as both plants'
                .setProduction1(4560)               // 10 MW at a 45% capacity factor
                .setNameplate(10000)                // PW1: its sets' rating
                .setVariableUpkeep(1.71)            // PW1: $ a MWh [S1]
                .setElectricityConsumption(20)      // its own load
                .setWaterConsumption(0)             // it takes nothing from the river
                .setLandSqFt(435600)                // 10 acres: dam wings, powerhouse, yard
                .setRoadLoad(5)
                .setJobs(JobType.NO_DIPLOMA, 2)
                .setJobs(JobType.DIPLOMA, 2)
                .setJobs(JobType.COLLEGE_ENGINEERING, 1)
                .setSince(1900)                     // it stood before: Appleton 1882, Niagara 1895
                .setId(144);
        templates.add(hydroStation);

        /* ------------------------------------------------------------------
           THE LONG BRIDGES (ET6, ids 145 to 147). A Highway Bridge, a Rail
           Bridge and a Road Bridge, each ordered toward a far landmass the
           model surveys a crossing to (BridgeSurvey): water that is fresh or
           shallow all the way, no longer than 36 km, from the city's own dry
           ground across the water to its own buildable ground on a landmass it
           has linked. A standing bridge links the two landmasses (Bridges,
           Landmasses.Joins). Each prices its TWO LANDINGS only, one plot
           (30 m) of deck at each end at the base rate of BridgeWorks - the
           Highway's 23.18 m deck, the Rail's the same at 1.42 times a metre,
           the Road's 12.2 m - on the 19,375 sq ft the two plots take (900 m2
           each); the span, which has a length and a depth only the survey
           knows, is billed per order (Game.bridgeWorksFor()). The points and
           the materials are the Elevated Highway's to its cash (10,000 and 800
           to 9,600). A bridge has no capacity, uses no power or water, and is
           not a highway (isHighway() is false), so it is no run. The Highway
           Bridge is dated as the Elevated Highway is (undated); the Rail and
           the Road Bridge 1900, when the Forth Bridge (1890) stood.
           ------------------------------------------------------------------ */
        templates.add(new BuildingsTemplate("Highway Bridge", BuildingType.INFRASTRUCTURE)
                .setBridge(BridgeWorks.Kind.HIGHWAY)
                .setCashCost(3743)                  // $3.74M: two plots of deck, 60 m x 23.18 m, at $2,691 a m2
                .setConstructionPoints(3899)        // the Elevated Highway's points to cash
                .setConstructionMaterials(312)      // ...and its materials to cash
                .setLandSqFt(19375)                 // two plots of 900 m2
                .setRepairsPerYear(.0125)           // the Elevated Highway's own
                .setId(145));
        templates.add(new BuildingsTemplate("Rail Bridge", BuildingType.INFRASTRUCTURE)
                .setBridge(BridgeWorks.Kind.RAIL)
                .setCashCost(5315)                  // $5.31M: the highway's deck at 1.42 times a metre
                .setConstructionPoints(5536)
                .setConstructionMaterials(443)
                .setLandSqFt(19375)
                .setRepairsPerYear(.0125)
                .setSince(1900)                     // the Forth Bridge stood in 1890
                .setId(146));
        templates.add(new BuildingsTemplate("Road Bridge", BuildingType.INFRASTRUCTURE)
                .setBridge(BridgeWorks.Kind.ROAD)
                .setCashCost(1970)                  // $1.97M: two plots of a 12.2 m deck
                .setConstructionPoints(2052)
                .setConstructionMaterials(164)
                .setLandSqFt(19375)
                .setRepairsPerYear(.0125)
                .setSince(1900)
                .setId(147));

        /* ------------------------------------------------------------------
           THE RESEARCH LABS (R4, ids 148 to 151; docs/studies/research-design.md 5.3). A Business Services building of Research.LAB_POSTS (100)
           research posts of one field, one template a field, that investors order while a field's prize pays for its posts (Game.considerLabs())
           and shed when it has nothing left to chase; no ordinary planner offers one (BusinessServices.plan() keeps out of getResearches()).
           Its income is a prize, so it makes no good and needs no licence. Its jobs are Research.labJobs(field) (the two researcher types and the
           field's support staff); the rest is the Engineering Services Office's (id 48) times the study's 12 / 10.9, the lab's D$ 12M against
           that office's D$ 10.9M for 120 staff.
           ------------------------------------------------------------------ */
        templates.add(new BuildingsTemplate("Engineering Research Lab", BuildingType.BUSINESS_SERVICES)
                .setSector("Business Services")
                .setResearches(ResearchCatalog.Field.ENGINEERING)
                .setCapacity(100)                   // research posts: Research.LAB_POSTS
                .setCashCost(7193)                  // the Engineering Services Office's 6,534 x 12 / 10.9
                .setConstructionPoints(1431)
                .setConstructionMaterials(266)
                .setUpkeep(0)
                .setElectricityConsumption(106)
                .setWaterConsumption(2)
                .setLandSqFt(33000)
                .setRoadLoad(106)
                .setJobs(JobType.COLLEGE_ENGINEERING, 43)
                .setJobs(JobType.UNIV_SCIENCE, 50)
                .setJobs(JobType.UNIV_HIGHTECH_ENG, 50)
                .setId(148));
        templates.add(new BuildingsTemplate("Medical Research Lab", BuildingType.BUSINESS_SERVICES)
                .setSector("Business Services")
                .setResearches(ResearchCatalog.Field.MEDICINE)
                .setCapacity(100)                   // research posts: Research.LAB_POSTS
                .setCashCost(7193)                  // the Engineering Services Office's 6,534 x 12 / 10.9
                .setConstructionPoints(1431)
                .setConstructionMaterials(266)
                .setUpkeep(0)
                .setElectricityConsumption(106)
                .setWaterConsumption(2)
                .setLandSqFt(33000)
                .setRoadLoad(106)
                .setJobs(JobType.COLLEGE_HEALTH, 43)
                .setJobs(JobType.UNIV_DOCTOR, 50)
                .setJobs(JobType.UNIV_SCIENCE, 50)
                .setId(149));
        templates.add(new BuildingsTemplate("Business Research Lab", BuildingType.BUSINESS_SERVICES)
                .setSector("Business Services")
                .setResearches(ResearchCatalog.Field.BUSINESS)
                .setCapacity(100)                   // research posts: Research.LAB_POSTS
                .setCashCost(7193)                  // the Engineering Services Office's 6,534 x 12 / 10.9
                .setConstructionPoints(1431)
                .setConstructionMaterials(266)
                .setUpkeep(0)
                .setElectricityConsumption(106)
                .setWaterConsumption(2)
                .setLandSqFt(33000)
                .setRoadLoad(106)
                .setJobs(JobType.DIPLOMA, 20)
                .setJobs(JobType.UNIV_FINANCE, 50)
                .setJobs(JobType.UNIV_POLICY, 50)
                .setId(150));
        templates.add(new BuildingsTemplate("Law Research Lab", BuildingType.BUSINESS_SERVICES)
                .setSector("Business Services")
                .setResearches(ResearchCatalog.Field.LAW)
                .setCapacity(100)                   // research posts: Research.LAB_POSTS
                .setCashCost(7193)                  // the Engineering Services Office's 6,534 x 12 / 10.9
                .setConstructionPoints(1431)
                .setConstructionMaterials(266)
                .setUpkeep(0)
                .setElectricityConsumption(106)
                .setWaterConsumption(2)
                .setLandSqFt(33000)
                .setRoadLoad(106)
                .setJobs(JobType.DIPLOMA, 20)
                .setJobs(JobType.UNIV_LAW, 50)
                .setJobs(JobType.UNIV_POLICY, 50)
                .setId(151));
        /* ---------------- GOLD MINE AND MILL (GD4, next permanent id after R4) ---------------- */
        templates.add(new BuildingsTemplate("Gold Mine & Mill", BuildingType.MINING)
                .setSector("Gold Mining")
                .setCashCost(123082)
                .setConstructionPoints(61541)
                .setConstructionMaterials(2051)
                .makes(Good.GOLD, 300000 / GoldPrice.GRAMS_PER_TROY_OUNCE)
                .uses(Good.ACID, 30)
                .uses(Good.DIESEL, 90000)
                .setElectricityConsumption(5500)
                .setWaterConsumption(476)
                .setConsumables(1720)
                .setLandSqFt(1076391)
                .setRoadLoad(40)
                .setJobs(JobType.NO_DIPLOMA, 90)
                .setJobs(JobType.DIPLOMA, 24)
                .setJobs(JobType.COLLEGE_ENGINEERING, 6)
                .setSite(Resource.GOLD, Deposit.FieldType.NONE, 1, 1)
                .setSince(1900)
                .setId(152));
        /* ---------------- THE NEAR FUTURE (R6b, 2026-11-16; docs/studies/research-near-future.md 3, docs/queue/R6b-notes.md)

           Two works a near-future row opens, which a city founded the default way never knows (ResearchCatalog.NEAR_FUTURE; Game.knows()).
           The SULPHIDE LEACH & SX-EW PLANT (FE2, Nov 2025, Johnson Camp): the Leach & SX-EW Plant's figures on one sulphide site, its dig the
           builder's "recovery rates of up to 85% from primary sulphides" (Rio Tinto, 4 Dec 2025: CopperMining.SULPHIDE_LEACH_RECOVERY) and its
           water the builder's "71 litres per kilogram copper", 71,000 m3 a month for 1,000 t in units of 10,000 US gallons (est. else: the
           oxide plant's acid, power, staff and cost; no figure for them is published). The HYDROGEN STEEL WORKS (FE4, projected 2028, Boden):
           electrolysers, a shaft furnace and its arc furnaces in one, pellets and power into steel; 100,000 t a month, LKAB's HYBRIT value
           chain of 1.2 Mt of crude steel a year; 3.48 MWh a tonne of liquid steel (Vogl, Ahman and Nilsson 2018), in units of 720 kWh;
           pellets at 1/0.65 a tonne (E4's 65% Fe); its cost, staff, ground, roads, consumables and water composed as 0.4 of a Blast Furnace
           (the shaft furnace and electrolysers in its place, for 100,000 t of iron) and 0.8 of a Large Mini-Mill (its arc furnaces), plus
           electrolysis water at 9 kg a kg of 54 kg of hydrogen a tonne (all est.: no builder has published these). */
        templates.add(new BuildingsTemplate("Sulphide Leach & SX-EW Plant", BuildingType.MINING)   // one sulphide site: ore heap-leached to cathode, no smelter, 2025
                .setCashCost(192310)
                .setConstructionPoints(96155)
                .setConstructionMaterials(3205)
                .setSector("Copper Mining")
                .makes(Good.COPPER, 1000)
                .uses(Good.ACID, 3500)
                .setElectricityConsumption(6000)
                .setWaterConsumption(1876)          // 71 L a kg: 71,000,000 L over 37,854 L a unit
                .setConsumables(1025.35)
                .setLandSqFt(5381955)               // one copper site
                .setRoadLoad(756)
                .setStock(3000)
                .setJobs(JobType.NO_DIPLOMA, 90)
                .setJobs(JobType.DIPLOMA, 41)
                .setJobs(JobType.COLLEGE_ENGINEERING, 15)
                .setJobs(JobType.UNIV_SCIENCE, 4)
                .setSite(Resource.COPPER, Deposit.FieldType.SULPHIDE, 1, ham.citybuildersim.sectors.CopperMining.SULPHIDE_LEACH_DIG)
                .setSince("FE2")
                .setId(153));
        templates.add(new BuildingsTemplate("Hydrogen Steel Works", BuildingType.HEAVY_INDUSTRY)   // pellets and power into steel, no coke, projected 2028
                .setCashCost(1153838)
                .setConstructionPoints(576919)
                .setConstructionMaterials(19231)
                .setSector("Heavy Industry")
                .makes(Good.STEEL, 100000)
                .uses(Good.PELLETS, 153846)          // 1/0.65 t of 65% Fe pellets a tonne
                .setElectricityConsumption(483333)   // 3.48 MWh a tonne over 720 kWh a unit
                .setWaterConsumption(8389)
                .setConsumables(4506.82)
                .setLandSqFt(6544457)
                .setRoadLoad(11080)
                .setJobs(JobType.NO_DIPLOMA, 432)
                .setJobs(JobType.DIPLOMA, 280)
                .setJobs(JobType.COLLEGE_ENGINEERING, 72)
                .setJobs(JobType.UNIV_SCIENCE, 16)
                .setSince("FE4")
                .setId(154));
        // PW5: a district's wires and transformers, $440M, with the study's 40% materials split.
        templates.add(new BuildingsTemplate("Substation", BuildingType.ELECTRICITY)
                .setCashCost(264000).setConstructionPoints(132000).setConstructionMaterials(9778)
                .setCapacity((int) (Substations.SUBSTATION_MW * 1000)).setLandSqFt(217800).setRoadLoad(140)
                .setJobs(JobType.DIPLOMA, 100).setJobs(JobType.COLLEGE_ENGINEERING, 30)
                .setJobs(JobType.UNIV_HIGHTECH_ENG, 10).setSince(1900).setId(Substations.ID));
        // ASH1: a city distribution substation of a few MW, the Substation's cost, land and crew at 5% per MW (1924 Portland and Midwest cases).
        templates.add(new BuildingsTemplate("Distribution Substation", BuildingType.ELECTRICITY)
                .setCashCost(13200).setConstructionPoints(6600).setConstructionMaterials(489)
                .setCapacity((int) (Substations.DISTRIBUTION_MW * 1000)).setLandSqFt(10890).setRoadLoad(7)
                .setJobs(JobType.DIPLOMA, 5).setJobs(JobType.COLLEGE_ENGINEERING, 2)
                .setSince(1900).setId(Substations.DISTRIBUTION_ID));
        HousingForms.installFallback(templates);

        /* ------------------------------------------------------------------
           THE POWER PLANTS AND THEIR FUELS (PW2, ids 167 to 171; RES3 takes
           156 to 166). Spec-electricity 2.3's rows, each today's plant, each
           priced by HY1's rule (the all-in cost at 23,240 of cash for $31.8M,
           the old coal plant's points to cash, materials 1.85% of cash), each
           running at nameplate x its availability x 730 / 720 on average, and
           each burning its fuel from the market by the MWh at its heat rate
           (PowerDispatch.heatContentMJ(): 283 litres of fuel oil, 298 and 260
           of diesel, 0.750 t of pellets). Each is offered from its year
           (Q2), each stands no sooner than its months (buildMonths(), the
           crews' cap), and the steam plants - the oil and the biomass, as
           coal - stand only on owned sea, lake or river (cooling(),
           NO_WATER). The starred figures are the study's own estimates,
           named in its table, the posts among them; a fuelled row's own load
           and road load are the coal plant's per MW, the solar farm's the wind
           farm's (1 and 5).
           ------------------------------------------------------------------ */
        // A 100 MW oil steam plant from 1900: no source prices a new one, so NETL's subcritical coal plant [S9], $3,054/kW, is the upper bound.
        templates.add(new BuildingsTemplate("Oil-Fired Plant", BuildingType.ELECTRICITY)
                .setCashCost(223192).setConstructionPoints(24988).setConstructionMaterials(4129)
                .setProduction1(86181).setNameplate(100000).setFuel("FUEL_OIL").setHeatRate(11227).setVariableUpkeep(9.68)
                .setCooling(true).setBuildMonths(48).setElectricityConsumption(5).setWaterConsumption(0)
                .setJobs(JobType.NO_DIPLOMA, 12).setJobs(JobType.DIPLOMA, 6).setJobs(JobType.COLLEGE_ENGINEERING, 2)
                .setLandSqFt(1306800).setRoadLoad(37).setSince(1900).setId(167));
        // Four engines, 21 MW, from 1910 [S10, the gas-engine case, $1,810/kW in 2019 dollars], cooled in a closed loop: no water.
        templates.add(new BuildingsTemplate("Diesel Station", BuildingType.ELECTRICITY)
                .setCashCost(27778).setConstructionPoints(3110).setConstructionMaterials(514)
                .setProduction1(19163).setNameplate(21000).setFuel("DIESEL").setHeatRate(10847).setVariableUpkeep(5.69)
                .setBuildMonths(30).setElectricityConsumption(1).setWaterConsumption(0)
                .setJobs(JobType.NO_DIPLOMA, 1).setJobs(JobType.DIPLOMA, 2)
                .setLandSqFt(435600).setRoadLoad(8).setSince(1910).setId(168));
        // Two aeroderivatives, 100 MW, from 1949 (Belle Isle) at EIA's $2,275/kW [S1], burning diesel at its gas heat rate [S10].
        templates.add(new BuildingsTemplate("Oil-Fired Turbine", BuildingType.ELECTRICITY)
                .setCashCost(166261).setConstructionPoints(18615).setConstructionMaterials(3076)
                .setProduction1(91250).setNameplate(100000).setFuel("DIESEL").setHeatRate(9447).setVariableUpkeep(5.97)
                .setBuildMonths(24).setElectricityConsumption(5).setWaterConsumption(0)
                .setJobs(JobType.NO_DIPLOMA, 2).setJobs(JobType.DIPLOMA, 3).setJobs(JobType.COLLEGE_ENGINEERING, 1)
                .setLandSqFt(435600).setRoadLoad(37).setSince(1949).setId(169));
        // 50 MW on wood pellets, from 1970 with the Wood Pellet Mill, at EIA's $4,843/kW and 13,300 Btu a kWh [S1].
        templates.add(new BuildingsTemplate("Biomass Plant", BuildingType.ELECTRICITY)
                .setCashCost(176967).setConstructionPoints(19813).setConstructionMaterials(3274)
                .setProduction1(43090).setNameplate(50000).setFuel("WOOD_PELLETS").setHeatRate(13300).setVariableUpkeep(5.93)
                .setCooling(true).setBuildMonths(60).setElectricityConsumption(2).setWaterConsumption(0)
                .setJobs(JobType.NO_DIPLOMA, 15).setJobs(JobType.DIPLOMA, 7).setJobs(JobType.COLLEGE_ENGINEERING, 2)
                .setJobs(JobType.UNIV_SCIENCE, 1)
                .setLandSqFt(4356000).setRoadLoad(18).setSince(1970).setId(170));
        // 50 MW of panels, from 1982 (Lugo), at EIA's $1,484/kW [S1] and the US fleet's 24.0% a year [S3]; the sun's shape is PowerDispatch's.
        templates.add(new BuildingsTemplate("Solar Farm", BuildingType.ELECTRICITY)
                .setCashCost(54227).setConstructionPoints(6071).setConstructionMaterials(1003)
                .setProduction1(12167).setNameplate(50000).setVariable("solar")
                .setBuildMonths(24).setElectricityConsumption(1).setWaterConsumption(0)
                .setJobs(JobType.DIPLOMA, 3).setJobs(JobType.COLLEGE_ENGINEERING, 1)
                .setLandSqFt(14505480).setRoadLoad(5).setSince(1982).setId(171));
        /* PW9: a town's reciprocating steam station, on a new permanent id.
           WHY: the 1902 central-station census counted 3,620 stations (815 municipal), about 377 kW of primary power each;
           1907's 4,714 averaged about 638 kW (US Census, Central Electric Light and Power Stations 1907, table 1,
           https://archive.org/details/centralelectricl00unitrich; the 1902 report: https://archive.org/details/centralelectric00goog).
           Peabody's utility records 850 kW and June 1891 approval to September 1892 operation (15 months):
           https://pmlp.com/226/Our-History. Engineering News, 1900-07-26: $100/kW for boilers, engines and dynamos;
           $85,000 in 1900 dollars is $3.284M at the catalogue's 2025 level, split by HY1's rule.
           EPA, Steam Electric Development Document (1974), IV: 1900's heat rate 75,000 Btu/kWh
           (https://nepis.epa.gov/Exe/ZyPURL.cgi?Dockey=9100Z5L9.TXT).
           New orders end in 1914: ASME's Coolspring history dates internal-combustion competition for all but the largest
           installations by 1915; steam turbines dominate the large ones (https://www.asme.org/about-asme/engineering-history/landmarks/215-coolspring-power-museum).
           Nine posts: three engineer/fireman/oiler watch teams, based on N. M. Argabrite's firsthand small-powerhouse account,
           National Safety News, January 1936, p.10 (https://cdn.toxicdocs.org/VJ/VJR5dMp3DX8eeO9XOmYkraQ7o/VJR5dMp3DX8eeO9XOmYkraQ7o.pdf).
           Three eight-hour watches are the staffing allowance; the source describes twelve-hour duty in many plants, not an 850 kW headcount.
           Availability 85%, repairs/MWh the coal row's; one acre is an estimate (PW9 notes).
           Census/EPA: US public domain; Engineering News: expired US copyright; Peabody/ASME/Argabrite: facts only, no copied text. */
        templates.add(new BuildingsTemplate("Small Steam Station", BuildingType.ELECTRICITY)
                .setCashCost(2400).setConstructionPoints(269).setConstructionMaterials(44)
                .setProduction1(733).setNameplate(850).setFuel("THERMAL_COAL").setHeatRate(75000).setVariableUpkeep(9.37)
                .setCooling(true).setBuildMonths(15).setElectricityConsumption(1).setWaterConsumption(0)
                .setJobs(JobType.NO_DIPLOMA, 6).setJobs(JobType.DIPLOMA, 3)
                .setLandSqFt(43560).setRoadLoad(1).setSince(1900).setUntil(1914).setId(172));
        //add more buildings; next Building ID is 173
        for (int i = firstBuiltIn; i < templates.size(); i++) templates.get(i).pricedAtFoundingLevel();
    }

    public void finalUpdateBuildings() {
        constructionMaterials += getConstructionMaterialsProduction();
    }

    //getters
    public double getConstructionMaterialPrice(){
        return materialsCost;
    }
    
    
    /** The template ids of the stacks, in the order they stand: the order each was first bought (0.7.43; DataSave.getStackOrder()). */
    public int[] stackOrder() {
        int[] ids = new int[stacks.size()];
        for (int k = 0; k < ids.length; k++) ids[k] = stacks.get(k).getBuilding().getId();
        return ids;
    }

    /**
     * Stands the stacks in a saved order (0.7.43): each in the place its id
     * holds in `ids`, any the order does not name after them in the order
     * they stand. The load path's restore is by id, and the month's crews are
     * shared out in this order - see DataSave.getStackOrder().
     */
    public void orderStacks(int[] ids) {
        if (ids == null || ids.length == 0) return;
        java.util.Map<Integer, Integer> place = new java.util.HashMap<>();
        for (int k = 0; k < ids.length; k++) place.putIfAbsent(ids[k], k);
        java.util.List<BuildingsStacks> ordered = new ArrayList<>(stacks);
        ordered.sort(java.util.Comparator.comparingInt(
                s -> place.getOrDefault(s.getBuilding().getId(), Integer.MAX_VALUE)));
        stacks.clear();
        stacks.addAll(ordered);
        postsMoved();
    }

    private java.util.function.Consumer<BuildingsStacks> onScrap = s -> { };
    private final HousingInventory housing = new HousingInventory(() -> stacks, () -> foundingEndowments);

    /** Physical recipe cohorts and their aggregate titles/occupants (RES2). */
    public HousingInventory getHousingInventory() { return housing; }

    /** The fitting queue follows every stack's removals, told the stack after its counts fell; installed again by Game when its world is rebuilt (R1d). */
    public void setOnScrap(java.util.function.Consumer<BuildingsStacks> listener) {
        onScrap = listener;
        for (BuildingsStacks stack : stacks) stack.setOnScrap(s -> onScrap.accept(s));
    }

    public void addStack(BuildingsTemplate template, long quantity, boolean noConstruction) {
        addStack(template, quantity, noConstruction, null);
    }

    /**
     * ...with the order's fitout (R1e; Fitout): a fitout the order chose goes on site as the stack's newest lot (BuildingsStacks,
     * THE ORDERS' EQUIPMENT ON SITE), which keeps its set and owes its points until it finishes. None, or one no one chose, puts
     * the buildings up as before. An instant build ignores it: it comes as placed.
     */
    public void addStack(BuildingsTemplate template, long quantity, boolean noConstruction, Fitout fit) {
        // Every order moves the posts held for a pass (AP5, THE POSTS HELD FOR ONE PASS): raised after it, whichever way it went.
        try {
            placeStack(template, quantity, noConstruction, fit);
        } finally {
            postsMoved();
        }
    }

    private void placeStack(BuildingsTemplate template, long quantity, boolean noConstruction, Fitout fit) {

        if (template.getName() == null) {
            System.out.println("error");
            return;
        }

        // The materials are the caller's business since the sector template:
        // Game.drawMaterials() takes them from the yard, the plant and the
        // world before the order reaches here. See Markets.draw().

        for (BuildingsStacks stack : stacks) {
            if (stack.getName().equals(template.getName())) {

                if (noConstruction) {
                    stack.addQuantity(quantity);
                } else {
                    stack.startConstruction(quantity, fit);
                }
                return;
            }
        }

        // Stack does not exist
        BuildingsStacks newStack = new BuildingsStacks(template, 0);
        template.attachCrewStack(newStack);
        newStack.setOnScrap(s -> onScrap.accept(s));
        stacks.add(newStack);
        newStack.bindHousing(n -> housing.mayRemove(newStack, n), housing::physicalChanged);

        if (noConstruction) {
            newStack.addQuantity(quantity);
        } else {
            newStack.startConstruction(quantity, fit);
        }
    }

    /**
     * Puts a foothill site's preparation on the template's stack as owed work (ET2; SitePreparation): called by
     * Game once the order's stack exists (addStack()), with the points its quote carried. The stack owes them before
     * its first building finishes (BuildingsStacks.addPreparation()), and nothing is owed for no points.
     */
    public void addPreparation(BuildingsTemplate template, double points) {
        if (!(points > 0)) return;
        BuildingsStacks stack = getStack(template);
        if (stack != null) stack.addPreparation(points);
    }

    /** Every template, in load order. */
    public List<BuildingsTemplate> getTemplates() {
        return templates;
    }

    /** The city's live knowledge (R2b); a standalone catalogue keeps every template available. */
    private java.util.function.Predicate<BuildingsTemplate> templateKnown = t -> true;

    /**
     * ...and whether the city will know a template a number of months from now, by the calendar as it stands (PW3, THE NEED DATE in
     * BuildAdvice: a plant the menu brings in time is one a planner can weigh). Until Game supplies it, the menu as it is now.
     */
    private java.util.function.BiPredicate<BuildingsTemplate, Integer> templateKnownIn = (t, months) -> templateKnown.test(t);

    /** Supplied by Game once, reading the current month and local discoveries on every query; a menu fixed here stays fixed ahead. */
    public void setTemplateKnown(java.util.function.Predicate<BuildingsTemplate> known) {
        templateKnown = java.util.Objects.requireNonNull(known);
        templateKnownIn = (t, months) -> known.test(t);
    }

    /** The calendar ahead, supplied by Game after setTemplateKnown(): whether `t` is known `months` from now. */
    public void setTemplateKnownIn(java.util.function.BiPredicate<BuildingsTemplate, Integer> knownIn) {
        templateKnownIn = java.util.Objects.requireNonNull(knownIn);
    }

    /** One rule for candidate lists and orders; the complete catalogue remains available for saves and accounting. */
    public boolean isTemplateKnown(BuildingsTemplate t) { return templateKnown.test(t); }

    /** Whether `t` will be known `months` from now (now itself for 0 or less). */
    public boolean isTemplateKnownIn(BuildingsTemplate t, int months) {
        return months <= 0 ? isTemplateKnown(t) : templateKnownIn.test(t, months);
    }

    /** Every building the city knows how to build now, in catalogue order (R2b). */
    public List<BuildingsTemplate> getKnownTemplates() {
        List<BuildingsTemplate> result = new ArrayList<>();
        for (BuildingsTemplate t : templates) if (isTemplateKnown(t)) result.add(t);
        return result;
    }

    public List<BuildingsTemplate> getTemplatesByCategory(EnumSet<BuildingType> categories) {
        List<BuildingsTemplate> result = new ArrayList<>();

        for (BuildingsTemplate t : templates) {
            if (categories.contains(t.getCategory()) && isTemplateKnown(t)) {
                result.add(t);
            }
        }

        return result;
    }

    public void addInstance(BuildingsTemplate template) {
        instances.add(new BuildingInstance(template));
        postsMoved();
    }

    /* =====================================================================
       EVERY BUILDING GETS THE CREW IT CAN USE (0.7.17)

       Jerus: "Builders' output split by buildings on site (every site gets a
       crew), and no more parking points on building types with nothing left
       to build" - and then, told what one crew a building did to his
       universities, "a university gets a bigger crew than a house".

       WHAT IT WAS: an equal share per building TYPE on site (backlog item 2,
       "per stack, not per work remaining"). In Jerus's year-149 city four
       types were on site - the builders' own one-depot order, 219 Low-Rise
       blocks, 47 care complexes and 7 universities - so the depot, owed 400
       points, took a quarter of the sites' output, about 10,700 points, and
       carried the other 10,300 as progress on a stack with nothing left on
       it. The landlords' 219 blocks got the same quarter as the one depot:
       about 250 homes a month. 7.82M points sat parked like that on stacks
       with nothing on site - a hundred and eighty months of the sites'
       output - and the next order on such a stack opened on its first month
       on points nobody had worked that month (the tracer's notes, Q3).

       WHAT IT IS: the month's site output, after the repairs, shared by the
       CREW EACH BUILDING CAN USE - its buildings on site times the points one
       of them takes to build raised to CREW_SCALE_EXPONENT, the whole
       building and not what it still owes (weightOf()). A bigger building
       gets a bigger crew, but less than in proportion to its size: a
       university, 26,000 points, has about eighteen times the crew of a
       depot's 400 (sixty-five times its points), and a stack of two hundred
       houses of ten points has two hundred houses' crews. No stack takes
       more than it still owes (its buildings on site times their points,
       less the progress it has); what a satisfied stack does not take goes
       to the others by the same rule, until the output is spent or every
       site has what it owes: water-filling, one rate a unit of weight,
       capped per stack. Output no site can use this month is IDLE - the
       crews had nothing to do, and Construction reads it as utilisation
       (recogniseWork()) - and never banked.

       WHY THAT EXPONENT. Bromilow's time-cost law: a building's construction
       time grows with its cost as T = K x C^B, with B about 0.30 (Bromilow,
       Australian building contracts; 0.32 for Malaysian public projects,
       Chan 1999, International Journal of Project Management). The crew a
       building can use is its work over its time, C / T, which grows as
       C^(1 - B). Only the exponent is taken, as the weight the output is
       shared by: K, the natural pace a building could go at alone, is not
       modelled, and nothing caps a site's crew at it.

       WHY THE WHOLE BUILDING AND NOT WHAT IS LEFT OF IT. The rule was
       briefly the points each stack still owed, and a crew that shrinks with
       the work it has left never finishes: a stack's last building got its
       remainder times the output over everything owed, so it lost the same
       fraction every month and finished only in a month whose output
       covered every site in the city. In Jerus's city twelve sites sat one
       building from done for years, his last university among them. A crew
       the size of the building does not shrink as the building nears
       completion; the last building of a stack finishes in its share's own
       time.

       THE FIRST VERSION of this section gave every building one crew,
       whatever its size: a lone university beside two hundred blocks of
       flats got one block's share, and took ninety months in Jerus's city
       where it had taken twenty-one. The second gave every building a crew
       in proportion to its points, and a coal plant of 120,000 points on
       site beside a founding's six shops of 120 took all but a
       four-hundredth of the output: the shops did not open for a decade.
       One crew a building and a crew in proportion are the exponent at 0
       and at 1; Bromilow's sits between them.

       AND NOT A CREW EVERY ORDER FIRST. Jerus's own hybrid - "every order
       has at least one crew, and then spare crews are assigned ... sort of
       like a pyramid": a depot's worth of the site output to every building
       on site, the rest by these weights - was built and measured against
       this rule (the round's notes, fourth revision). It cleared every small
       building a large order starved in the checks, and in the default city
       it did what one crew a building did: the builders bought depots for
       the small orders that rushed through, then stood laid off to the core
       crew for most of the run - thirteen banks failed over eight cities
       against four, and unemployment moved half as much again in a month
       (p95 2.6 points against 1.9). His call was this rule if it held,
       small orders waiting behind large ones accepted; it held.

       AND THE PLAYER'S HAND ON IT (0.7.22). The rule stays everyone's, but
       the player may set the order the city's own sites take the city's
       share in, top down, and put one of them on overtime; nobody else's
       share moves by either. Its demolitions are sites like any other,
       crewed by this rule (demolitionWeight()). See THE PLAYER'S HAND ON THE
       QUEUE, below.
       ===================================================================== */

    /**
     * The power of a building's construction points its crew grows by: 1 -
     * Bromilow's B. Bromilow's time-cost law, T = K x C^B, puts a building's
     * construction time at its cost to the power B = 0.30 (Bromilow,
     * Australian building contracts; 0.32 for Malaysian public projects,
     * Chan 1999, Int. J. Project Management); the crew it can use is C / T,
     * which grows as C^(1 - B). See EVERY BUILDING GETS THE CREW IT CAN USE.
     */
    public static final double CREW_SCALE_EXPONENT = 0.70;

    /**
     * Each stack's share of the month's site output, in the order of the
     * stacks, by the rule above.
     *
     * @param siteOutput  the points the sites have this month, after repairs
     * @param extra       a template to count as if ordered too, or null - what
     *                    a sector's sites would get WITH the order it is
     *                    weighing (siteShareOfSector(), the only caller that
     *                    passes one)
     * @param extraCount  how many of it
     * @return one share per stack, and one more after them for the extra
     *         template when it has no stack yet - then, since 0.7.22, one
     *         for each of the city's demolitions on site
     */
    public double[] siteShares(double siteOutput, BuildingsTemplate extra, int extraCount) {
        int n = stacks.size();
        boolean extraHasStack = false;
        // ...and after the extra's slot, the city's demolitions on site
        // (0.7.22; ConstructionControl, D. DEMOLISH), served by the same rule.
        // None in a city that has ordered none, and the arrays are then the
        // rule's own, to the bit.
        java.util.List<ConstructionControl.Demolition> demolitions = control.demolitions();
        int d = demolitions.size();
        double[] weight = new double[n + 1 + d];
        double[] owed = new double[n + 1 + d];
        for (int k = 0; k < n; k++) {
            BuildingsStacks s = stacks.get(k);
            long building = s.getUnderConstruction();
            double points = s.getBuilding().getConstructionPoints();
            double extraPoints = 0;
            if (extra != null && extraCount > 0 && s.getBuilding() == extra) {
                extraHasStack = true;
                building += extraCount;
                owed[k] = extraPoints = extraCount * points;
            }
            if (building <= 0) continue;
            owed[k] += homeOwedOf(s);
            // ...never more in a month than its build time allows (PW2): its points on site, the extra's with them, over its months.
            owed[k] = capped(owed[k], homeCapOf(s, extraPoints));
            weight[k] = weightOf(s.getBuilding(), building);
        }
        if (extra != null && extraCount > 0 && !extraHasStack) {
            owed[n] = extraCount * (double) extra.getConstructionPoints();
            owed[n] = capped(owed[n], monthCap(extra, owed[n]));
            weight[n] = weightOf(extra, extraCount);
        }
        for (int j = 0; j < d; j++) {
            ConstructionControl.Demolition site = demolitions.get(j);
            owed[n + 1 + j] = site.owed();
            weight[n + 1 + j] = demolitionWeight(site);
        }
        return waterFill(Math.max(0, siteOutput), weight, owed);
    }

    /**
     * A demolition's crew by the rule above (0.7.22): its buildings times the
     * crew one of them can use, by the points its own demolition is - the
     * whole of them, as a building's crew is struck on the whole building.
     */
    static double demolitionWeight(ConstructionControl.Demolition site) {
        if (site == null || site.buildings <= 0 || !(site.points > 0)) return 0;
        return site.buildings * Math.pow(site.points / site.buildings, CREW_SCALE_EXPONENT);
    }

    /** The month's site output by the rule above, one share per stack. */
    public double[] siteShares(double siteOutput) {
        double[] withExtra = siteShares(siteOutput, null, 0);
        return java.util.Arrays.copyOf(withExtra, stacks.size());
    }

    /**
     * One rate per unit of weight, each claimant capped at what it is owed,
     * and what a capped claimant leaves shared among the rest by the same
     * rule - the order a claimant runs out in is the order of owed over
     * weight, so they are taken in that order.
     */
    static double[] waterFill(double output, double[] weight, double[] owed) {
        int n = weight.length;
        double[] share = new double[n];
        Integer[] order = new Integer[n];
        int live = 0;
        double weights = 0;
        for (int k = 0; k < n; k++) {
            if (weight[k] > 0 && owed[k] > 0) {
                order[live++] = k;
                weights += weight[k];
            }
        }
        Integer[] claim = java.util.Arrays.copyOf(order, live);
        java.util.Arrays.sort(claim, (a, b) -> Double.compare(owed[a] / weight[a], owed[b] / weight[b]));
        double left = output;
        for (int i = 0; i < claim.length && left > 0 && weights > 0; i++) {
            int k = claim[i];
            double rate = left / weights;
            double take = Math.min(owed[k], rate * weight[k]);
            share[k] = take;
            left -= take;
            weights -= weight[k];
        }
        return share;
    }

    /** A stack's crew by the rule above: its buildings on site times the crew one of them can use, its points to CREW_SCALE_EXPONENT. */
    static double weightOf(BuildingsTemplate t, long buildingsOnSite) {
        return buildingsOnSite * Math.pow(t.getConstructionPoints(), CREW_SCALE_EXPONENT);
    }

    /**
     * Months an order would wait at this month's shares (0.7.17): what its
     * stack would owe with it - the order's points, and whatever of the same
     * building is on site ahead of it - over the share that stack would get
     * of the site output with the order counted, BEFORE any cap. That is the
     * rule's own arithmetic held steady: the stack's points over its weight's
     * share of everything on site plus the order, by weightOf(). Output freed by a site
     * finishing would make it sooner, orders placed later would make it
     * later; neither is guessed at. For every planner's lead time and order
     * size (BusinessInvestment.leadTime(), orderSize()) and the build quote
     * (Game.quoteMonths()). MAX_VALUE with no output.
     */
    public double waitFor(BuildingsTemplate t, long quantity, double siteOutput) {
        return waitFor(t, quantity, 0, siteOutput);
    }

    /** ...with `extraPoints` more owed on the order's site than its buildings' own (ET2: a foothill pad's preparation, SitePreparation); waitFor() exactly for none. */
    public double waitFor(BuildingsTemplate t, long quantity, double extraPoints, double siteOutput) {
        if (t == null || quantity < 1) return 0;
        return priorityWait(waitWith(t, quantity, extraPoints, siteOutput), siteOutput);
    }

    /**
     * Months what is already on site of one building would wait at this
     * month's shares (0.7.20): waitFor()'s rule with no order added - the
     * stack's own points still owed over its weight's share of everything on
     * site. For the build card's "N on site", the Needs-you line and the
     * construction panel, so a site and an order are timed by one
     * definition. 0 with none on site; MAX_VALUE with no output. Reads.
     */
    public double waitOnSite(BuildingsTemplate t, double siteOutput) {
        if (t == null) return 0;
        return priorityWait(waitWith(t, 0, 0, siteOutput), siteOutput);
    }

    /** waitFor()'s arithmetic, for an order of `quantity` - none, for what is on site alone - and `extraPoints` more owed on its site (ET2); never sooner than its build time allows (PW2, floorWait()). */
    private double waitWith(BuildingsTemplate t, long quantity, double extraPoints, double siteOutput) {
        double months = crewWait(t, quantity, extraPoints, siteOutput);
        return months == Double.MAX_VALUE ? months : Math.max(months, floorWait(t, quantity, extraPoints));
    }

    /* ----- the build-time floor (PW2) -----
       Bromilow's rule gives a building the crew its points can use, and a city
       with builders to spare could stand a coal plant in a month. A power
       plant has a build time no crew beats (BuildingsTemplate.buildMonths(),
       spec-electricity 2.3): a stack of one is worked no faster than its
       points over its months a month, so one building stands in its months at
       the soonest. Its site is pooled and finishes front first, as every
       stack does: an order of n stands whole in no fewer than its months, its
       first building sooner, and a building added to a site already begun
       shares the site's pace. The cap is a site's demand in the crews' rule,
       not a crew of its own: what it cannot take this month goes to the other
       sites by the same water-filling. A building with no build time is
       uncapped, to the bit. A site's preparation (a foothill pad, the works,
       a bridge: owed as progress below nothing, BuildingsStacks.addPreparation())
       is not held to it: the crews take it as fast as the rule gives them, and
       the buildings' own points then stand in their months (found when a wind
       farm on unprepared ground was quoted 418 months, its preparation counted
       against the cap of its 6,854 points). */

    /** The most a site of this building may be worked in a month: its points on site over its build time; unbounded for a building with none (PW2). */
    static double monthCap(BuildingsTemplate t, double pointsOnSite) {
        int months = t == null ? 0 : t.buildMonths();
        return months > 0 ? Math.max(0, pointsOnSite) / months : Double.POSITIVE_INFINITY;
    }

    /** A site's cap (PW2): its buildings' points on site, and `extraPoints` more of them, over their build time, and all the preparation it still owes. */
    static double siteCap(BuildingsStacks s, double extraPoints) {
        return monthCap(s.getBuilding(), s.pointsOnSite() + extraPoints) + Math.max(0, -s.getConstructionProgress());
    }

    /**
     * The points a stack owes that the city's crews' rule shares (FC2b): all it owes, less what is handed to the foreign
     * crews on it (ConstructionControl, G. ABROAD) - the same figure as before for a site with none handed, to the bit.
     */
    private double homeOwedOf(BuildingsStacks s) {
        double owed = Math.max(0, s.pointsOnSite() - s.getConstructionProgress());
        ConstructionControl.Abroad rec = control.abroadOf(ConstructionControl.keyOf(s.getBuilding()));
        return rec == null ? owed : Math.max(0, owed - rec.owed);
    }

    /**
     * siteCap() less the foreign crews' month on the site (FC2b): a site's build time is the site's, both crews together
     * (PW2), so what they build of it in a month - the least of what they owe and their pace - is not the city's crews' to
     * take. siteCap() itself with none handed.
     */
    private double homeCapOf(BuildingsStacks s, double extraPoints) {
        double cap = siteCap(s, extraPoints);
        ConstructionControl.Abroad rec = control.abroadOf(ConstructionControl.keyOf(s.getBuilding()));
        return rec == null ? cap : Math.max(0, cap - Math.min(rec.owed, rec.pace));
    }

    /** What a site may take this month: all it owes when that is within its cap (a hair over is rounding, and taken, so the last month finishes it rather than holding it a month for the hair), else the cap. */
    static double capped(double owed, double cap) {
        return owed <= cap * (1 + 1e-9) ? owed : cap;
    }

    /** The order's own build-time floor (PW2), including the cap shrinking as units open; preparation stays in the crews' wait and negative extra points are equipment left off. */
    double floorWait(BuildingsTemplate t, long quantity, double extraPoints) {
        if (t == null || t.buildMonths() <= 0) return 0;
        BuildingsStacks s = getStack(t);
        boolean on = s != null && s.getUnderConstruction() > 0;
        double order = quantity > 0 ? quantity * (double) t.getConstructionPoints() : 0;
        double added = Math.max(0, order + Math.min(0, extraPoints));
        long count = (on ? s.getUnderConstruction() : 0) + Math.max(0, quantity);
        return siteFloor(t, s, Math.max(0, quantity), added, on ? Math.max(0, s.getConstructionProgress()) : 0, count);
    }

    /**
     * The site's own build-time clock, projecting the existing monthly cap as completed units leave it (SW4).
     * Prefix points retain the lots' equipment; preparation is left to the crews' wait. No site or contract is advanced.
     */
    private static double siteFloor(BuildingsTemplate t, BuildingsStacks s, long more, double added,
                                    double progress, long first) {
        if (t == null || t.buildMonths() <= 0) return 0;
        long on = s == null ? 0 : Math.max(0, s.getUnderConstruction()), count = on + more;
        first = Math.min(first, count);
        if (first <= 0) return 0;
        double perNew = more > 0 ? added / more : 0;
        java.util.function.LongToDoubleFunction prefix = n -> (on > 0 ? s.pointsOfFirst(Math.min(n, on)) : 0)
                + Math.max(0, n - on) * perNew;
        double total = prefix.applyAsDouble(count), target = prefix.applyAsDouble(first), elapsed = 0;
        long opened = 0;
        while (opened < first) {
            double removed = prefix.applyAsDouble(opened), remaining = total - removed;
            double need = target - removed - progress;
            if (!(need > 0) || !(remaining > 0)) return elapsed;
            // Once only one unit remains, its cap cannot shrink again. This also keeps a long single-unit quote constant-time.
            if (count - opened == 1) return floorMonth(elapsed + t.buildMonths() * need / remaining);
            double work = capped(Math.max(0, remaining - progress), monthCap(t, remaining));
            if (!(work > 0)) return Double.MAX_VALUE;
            if (progress + work >= target - removed)
                // A positive hair left at the previous tick still opens on this tick, including readers using ceil(months - 1e-9).
                return Math.max(Math.nextUp(elapsed + 1e-9), elapsed + Math.min(1, need / work));
            progress += work;
            long low = opened, high = count;
            while (low < high) {
                long span = high - low, middle = low + span / 2 + span % 2;
                if (prefix.applyAsDouble(middle) - removed <= progress) low = middle;
                else high = middle - 1;
            }
            progress -= prefix.applyAsDouble(low) - removed;
            opened = low;
            elapsed++;
        }
        return elapsed;
    }

    /** A clock's integer month kept whole past floating-point arithmetic, as the opening readers' ceil(months - 1e-9). */
    private static double floorMonth(double months) {
        double whole = Math.rint(months);
        return Math.abs(months - whole) <= 1e-9 ? whole : months;
    }

    /** waitWith() before PW2: the crews' wait alone, no build time counted. */
    private double crewWait(BuildingsTemplate t, long quantity, double extraPoints, double siteOutput) {
        if (!(siteOutput > 0)) return Double.MAX_VALUE;
        // ...the first group's, with a depot served first on site or a depot
        // weighed that would be (0.7.130).
        if (firstOn(t, quantity)) {
            String key = ConstructionControl.keyOf(t);
            double months = firstWait(key, withMore(t, quantity, orderPoints(t, quantity, extraPoints)),
                    !isOnSite(t), false, siteOutput);
            return Double.isNaN(months) ? Double.MAX_VALUE : months;
        }
        return ruleWait(t, quantity, extraPoints, siteOutput);
    }

    /**
     * The points an order of `quantity` owes: its buildings' own, and `extraPoints` more on its site (ET2) - the buildings' alone, to the
     * bit, for none. A negative extra is the work of the pieces the order leaves off (R1e, Game.quoteBuild()), never below nothing.
     */
    private static double orderPoints(BuildingsTemplate t, long quantity, double extraPoints) {
        double points = quantity * (double) t.getConstructionPoints();
        if (extraPoints > 0) return points + extraPoints;
        return extraPoints < 0 ? Math.max(0, points + extraPoints) : points;
    }

    /** The crews' rule's own wait, held steady, for an order of `quantity` - none, for what is on site alone: waitWith() before 0.7.130, and still, with no depot served first - and `extraPoints` more owed on its site (ET2). */
    private double ruleWait(BuildingsTemplate t, long quantity, double extraPoints, double siteOutput) {
        if (!(siteOutput > 0)) return Double.MAX_VALUE;
        double others = 0, aheadOwed = 0;
        long aheadUnits = 0;
        java.util.List<double[]> floored = null;
        for (BuildingsStacks s : stacks) {
            long on = s.getUnderConstruction();
            if (on <= 0) continue;
            if (s.getBuilding() == t) {
                aheadUnits = on;
                aheadOwed = Math.max(0, s.pointsOnSite() - s.getConstructionProgress());
            } else {
                double w = weightOf(s.getBuilding(), on);
                others += w;
                if (s.getBuilding().buildMonths() > 0) {
                    if (floored == null) floored = new java.util.ArrayList<>();
                    floored.add(new double[] {w, capped(Math.max(0, s.pointsOnSite() - s.getConstructionProgress()), siteCap(s, 0))});
                }
            }
        }
        // ...and the city's demolitions on site (0.7.22), whose crews are
        // struck by the same rule. None unless the city has ordered one.
        for (ConstructionControl.Demolition site : control.demolitions()) {
            if (site.owed() > 0) others += demolitionWeight(site);
        }
        // In a long since 0.7.54: an order is sized by halving from what it
        // needs (BusinessInvestment.orderSize()), up to 2,147,483,647 at 5
        // billion people, which on top of a site would wrap an int.
        double mine = weightOf(t, (long) aheadUnits + quantity);
        if (!(mine > 0)) return 0;
        double owedWith = aheadOwed + orderPoints(t, quantity, extraPoints);
        // ...but a site the build-time floor holds (PW2) is held there for its whole build, not a month: what its cap
        // leaves goes to the rest by weight, as siteShares() gives it, the least-capped first. With none held, to the bit.
        if (floored != null) {
            floored.sort(java.util.Comparator.comparingDouble(f -> f[1] / f[0]));
            double left = siteOutput, weights = others + mine;
            boolean held = false;
            for (double[] f : floored) {
                if (!(left / weights * f[0] > f[1])) break;
                left -= f[1];
                weights -= f[0];
                held = true;
            }
            if (held) return owedWith * weights / (left * mine);
        }
        return owedWith * (others + mine) / (siteOutput * mine);
    }

    /** One stack's share of the month's site output, by the rule above. */
    public double shareOf(BuildingsStacks site, double siteOutput) {
        int k = stacks.indexOf(site);
        return k < 0 ? 0 : siteShares(siteOutput)[k];
    }

    /**
     * What one sector's sites would get of the month's site output, with an
     * order counted as though it were already on site (0.7.17). Written as
     * the pace the landlords held their orders by; nothing reads it as
     * shipped - their months were the builders' whole site output against
     * what their own sites owed (withinMonthsOfWork(), pointsOwedBySector()),
     * and since BA1 nothing holds their orders by the month at all: the
     * price of a point and the interest on the wait ration them (see
     * BusinessInvestment, EVERY BUSINESS MAY BUILD AHEAD). TODO(docs): whether
     * it is kept for a reader to come or left over from the round's earlier
     * reading is not said.
     */
    public double siteShareOfSector(String sector, double siteOutput, BuildingsTemplate extra, int extraCount) {
        double[] share = siteShares(siteOutput, extra, extraCount);
        double total = 0;
        for (int k = 0; k < stacks.size(); k++) {
            if (sector.equals(stacks.get(k).getBuilding().getSector())) total += share[k];
        }
        if (extra != null && sector.equals(extra.getSector())) total += share[stacks.size()];
        return total;
    }

    /** Points one sector's sites still owe (0.7.17). */
    public double pointsOwedBySector(String sector) {
        double total = 0;
        for (BuildingsStacks s : stacks) {
            if (s.getUnderConstruction() <= 0 || !sector.equals(s.getBuilding().getSector())) continue;
            total += Math.max(0, s.pointsOnSite()
                    - s.getConstructionProgress());
        }
        return total;
    }

    /**
     * Months until a site's last building finishes at a given per-site
     * output: the points still owed over the pace. NaN when nothing is
     * moving, so the screen can say why rather than print 2147483647.
     * Nothing calls it since 0.7.20, when the construction panel took the
     * quote's wait (Game.onSiteMonths()).
     */
    public double monthsLeft(BuildingsStacks site, double perSiteOutput) {
        if (perSiteOutput <= 0 || site.getUnderConstruction() <= 0) return Double.NaN;
        double owed = site.pointsOnSite()
                - site.getConstructionProgress();
        return Math.ceil(Math.max(0, owed) / perSiteOutput);
    }

    /**
     * Runs the month's construction and reports what actually opened.
     *
     * Returns rather than logging here, because BuildingManager has no clock -
     * the month a completion happened in is Game's to know, and handing this
     * class the month just so it could stamp a log entry would be the wrong
     * dependency in the wrong direction.
     *
     * Instances are advanced but not reported. They are latent (nothing calls
     * addInstance() yet) and the aggregation helpers already skip them - see
     * backlog item 4 - so reporting them would be the only place in the codebase
     * pretending that path is live.
     */
    public java.util.List<Completion> advanceConstruction(int constructionOutput) {
        return advanceConstruction(constructionOutput, 0);
    }

    /**
     * ...with `foreignPoints` of the month the foreign contractor's (FC1b; SimulationEngine passes his offer): the
     * sites take the whole month as before, and a rushed site's overtime is struck on the city's own crews' part of
     * its share alone (plan()).
     */
    public java.util.List<Completion> advanceConstruction(int constructionOutput, int foreignPoints) {
        return advanceConstruction(constructionOutput, foreignPoints, 0);
    }

    /**
     * ...and his book's price a point, {@code foreignPrice} (R1g; SimulationEngine passes his offer's): the sites earn his
     * points at it - THE CONTRACTOR'S POINTS EARNED AT HIS PRICE, below. No price, or no points of his, and the month is
     * the one it was.
     */
    public java.util.List<Completion> advanceConstruction(int constructionOutput, int foreignPoints, double foreignPrice) {

        java.util.List<Completion> finished = new java.util.ArrayList<>();
        materialsDue = 0;
        revenueDue = 0;
        pointsBuilt = 0;
        abroadPointsBuilt = 0;
        abroadBill = 0;
        foreignEarned = 0;
        homeEarned = 0;
        homeAllowance = 0;
        foreignMaterial = 0;
        contractsDue.clear();
        controlEvents = new ConstructionControl.Events();

        // A site handed to the foreign crews (FC2b) that has no buildings on site any more has nothing left to build: its
        // record ends (a site stopped or emptied some other way than the month's advance).
        for (ConstructionControl.Abroad a : new java.util.ArrayList<>(control.abroadSites())) {
            BuildingsStacks site = stackOfKey(a.key);
            if (site == null || site.getUnderConstruction() <= 0) control.endAbroad(a.key);
        }

        // The player's hand on the queue (0.7.22): an order set, a rush, a
        // cancel or a demolition. Without one - and without the model's own
        // three rules below, death care, the water works (SW2) and the builders'
        // depots first - the month below is the one it always was - see THE
        // PLAYER'S HAND ON THE QUEUE.
        boolean engaged = control.engaged();
        Plan plan = null;
        lastPlan = null;

        if (getUnderConstruction() != 0 || !control.demolitions().isEmpty()) {
            // Every building gets the crew it can use, and no stack more than
            // it owes - see EVERY BUILDING GETS THE CREW IT CAN USE above -
            // and, once the player has a hand on it, the city's share in the
            // city's order and its rushed sites on overtime (plan()); and
            // while the dead wait, the city's death care first in that share
            // (0.7.129, DEATH CARE FIRST WHILE THE DEAD WAIT), and after it the
            // water works while water is short and the player has set no order
            // (SW2, THE WATER WORKS FIRST WHILE WATER IS SHORT); and the
            // builders' own depots off the top of the month, with that death
            // care beside them (0.7.130, THE BUILDERS' OWN DEPOTS FIRST).
            boolean planned = engaged || !deathCareFirst().isEmpty() || !waterFirst().isEmpty() || !buildersOwnOnSite().isEmpty();
            if (planned) plan = lastPlan = plan(constructionOutput, foreignPoints);
            double[] share = planned ? plan.work : siteShares(constructionOutput);
            for (int k = 0; k < stacks.size(); k++) {
                BuildingsStacks stack = stacks.get(k);
                String siteKey = ConstructionControl.keyOf(stack.getBuilding());
                ConstructionControl.Abroad rec = control.abroadOf(siteKey);
                double abroadOffer = rec == null ? 0 : Math.min(rec.owed, rec.pace);
                java.util.Set<String> looseFit = null;
                if (newUnitGame != null && stack.getLooseOnSite() > 0
                        && stack.getConstructionProgress() + share[k] + abroadOffer >= stack.pointsOfFirst(1))
                    looseFit = StackCrew.looseFit(newUnitGame, stack);
                if (rec == null) {
                    stack.advanceConstruction(share[k]);
                    pointsBuilt += stack.getLastApplied();
                } else {
                    // The part handed to the foreign crews (FC2b) is built at the pace struck at the handover, apart from
                    // the share the city's crews' rule gave the rest: pointsBuilt stays the city's crews' and FC2's pooled work.
                    stack.advanceConstruction(share[k], abroadOffer, rec.owed, rec.materials);
                    double abroad = stack.getLastAbroadApplied();
                    rec.owed = Math.max(0, rec.owed - abroad);
                    rec.materials = Math.max(0, rec.materials - stack.getLastAbroadMaterials());
                    pointsBuilt += stack.getLastApplied() - abroad;
                    abroadPointsBuilt += abroad;
                    abroadBill += abroad * rec.pricePerPoint;
                    if (rec.owed <= 1e-9 || stack.getUnderConstruction() <= 0 || !stack.hasAbroad()) control.endAbroad(siteKey);
                }
                materialsDue += stack.getMaterialsDue();
                revenueDue += stack.getRevenueDue();
                homeEarned += stack.getLastHomeEarned();
                homeAllowance += stack.getLastHomeAllowance();
                contractsDue.addAll(stack.getDues());
                if (stack.getLastFinished() > 0) {
                    // ...with what each order's buildings come without, as their lots froze it (R1e), and those no order fitted out.
                    finished.add(new Completion(stack.getBuilding().getName(), stack.getLastFinished(),
                            stack.getLastFinishedLoose(), stack.getLastFinishedWithout(), stack.getBuilding().getHousingRecipe(), looseFit));
                }
                // ...and the gravel roads whose paving opened with them (0.7.70).
                retirePaved(stack);
                // ...and the run the panel reads its "done of total" off.
                ConstructionControl.Run run = control.runOf(stack.getBuilding().getId());
                if (run != null) {
                    run.built += stack.getLastFinished();
                    if (stack.getUnderConstruction() <= 0) control.endRun(run.templateId);
                }
            }
            for (BuildingInstance inst : instances) {
                inst.advanceConstruction();
            }
            if (engaged) {
                advanceDemolitions(plan);
                stopCancelled();
                controlEvents.overtime.addAll(plan.overtime);
                controlEvents.overtimePoints = plan.overtimePoints;
            }
            if (HIS_PRICE && foreignPoints > 0 && foreignPrice > 0) earnAtHisPrice(constructionOutput - foreignPoints, foreignPoints, foreignPrice);
        }
        if (engaged) {
            java.util.Set<String> worked = new java.util.HashSet<>();
            if (plan != null) for (ConstructionControl.Overtime o : plan.overtime) worked.add(o.key());
            control.afterMonth(worked, new java.util.HashSet<>(siteKeysOnSite()), citySiteKeys());
        }

        return finished;
    }

    /**
     * Units of material this month's building work drew on, summed over the
     * sites by advanceConstruction() - the builders' purchase for the month,
     * which Game.drawSiteMaterials() takes from the yard, the plant and the
     * world. Read once; the next month's advance sets it again.
     */
    private double materialsDue;

    public double takeMaterialsDue() {
        double d = materialsDue;
        materialsDue = 0;
        return d;
    }

    /** ...and what the same work earned of the builders' contracts. See BuildingsStacks.contractValue. */
    private double revenueDue;

    /**
     * The points this month's advance actually put into buildings (0.7.17):
     * the site output less what no site could use. Construction reads it as
     * the month's work, and the rest as its crews standing idle.
     */
    private double pointsBuilt;

    public double getPointsBuilt() { return pointsBuilt; }

    /**
     * The foreign crews' work on the sites handed them this month, in points, and what the builders owe them for it
     * (FC2b; ConstructionControl, G. ABROAD): apart from pointsBuilt, which stays the city's crews' and FC2's pooled work.
     * SimulationEngine passes them to Construction.payCrewsOnSites(). Reset with pointsBuilt at the top of the month.
     */
    private double abroadPointsBuilt, abroadBill;

    /** The foreign crews' work on the sites handed them this month, in points (FC2b). */
    public double getAbroadPointsBuilt() { return abroadPointsBuilt; }

    /** What the builders owe the foreign crews for it, in the city's money (FC2b): the points built at each site's price. */
    public double getAbroadBill() { return abroadBill; }

    /*
     * ===== THE CONTRACTOR'S POINTS EARNED AT HIS PRICE (R1g, 2026-11-25; docs/queue/R1g-notes.md, the second negative GDP) =====
     *
     * The pooled contractor (FC1, FC2) bills the builders his book's price for every point he builds (Game.settleForeignCrews()),
     * and the payers whose orders claimed his book paid that price in their quotes (REV-FC2; BuildingsStacks.getAbroadClaim()).
     * His crews spread over the sites as the month is (plan()), and every site earns its points at its own rate, the value
     * of its contracts by the points it owes: the home price on all but the part claimed. So a month he built most of
     * earned his points at the sites' blended rate and billed them at his: the 1900 village, whose own crews are a handful,
     * imported his 400 points at 168 and earned less for them at m15 of seeds 4-7, and its GDP went negative. A builder
     * passing a subcontract through recognises its revenue by the costs put in place (the input method of percentage of
     * completion): the month the subcontractor's dear work goes in is the month its price is earned.
     *
     * So, after the sites and the demolitions have earned their own: his points built (Game.settleForeignCrews()'s, the
     * points past the city's own month and its overtime, never more than he offered), billed at his price; less what his
     * share of the month's points earned at the sites' rates (his crews on every site alike), their material apart - the
     * allowance for it priced into the contracts, which pays for the material as Game.settleSiteContracts()'s escalation
     * settles the rest, and not for his work (the orchestrator, 2026-11-25: a point of his reads value added near nothing,
     * its output his bill and its material, the material intermediate and his bill the import); the rest - the premium his
     * payers paid - is earned now out of the home contracts of the sites that claimed his book, by claim, and those
     * contracts owe it less after (BuildingsStacks.earnAhead()): earned sooner, never more. No claim on any site, and it
     * is earned by the points the month built on each. A site's contracts are the ceiling, the material allowance still in
     * them apart (FC3: it pays for the material still to be drawn): what none has left is not earned, and the bill stands. A
     * month that earned more than his bill gives nothing back.
     */

    /** R1g's switch (on unless -Dr1g.hisprice=off; ForeignCrewsCheck section 9 plays a twin with it off): the sites earn the contractor's points at his price. */
    public static boolean HIS_PRICE = !"off".equalsIgnoreCase(System.getProperty("r1g.hisprice", "on").trim());

    /** What the month's points earned of the sites' contracts at their own rates, the parts handed abroad (FC2b) apart: the stacks' home parts and the demolitions. */
    private double homeEarned;

    /** ...and of it the material allowance the home contracts priced in (BuildingsStacks.getLastHomeAllowance(); a demolition draws none). */
    private double homeAllowance;

    /** ...and what the sites earned for the contractor's points this month, their material apart (R1g): his bill, but where the claiming sites' contracts ran out first. */
    private double foreignEarned;

    /** ...and the material allowance his share of the month's points earned with it, on top. */
    private double foreignMaterial;

    public double getForeignEarned() { return foreignEarned; }

    public double getForeignMaterial() { return foreignMaterial; }

    /** The founding-money rounding cutoff for the premium left to distribute to sites. */
    private static final double PREMIUM_DUST = 1e-9;
    private double premiumDust = PREMIUM_DUST;

    void seedMoneyTolerance(double unit) {
        premiumDust = PREMIUM_DUST / unit;
    }

    /** The premium, his bill less what his share of the month earned at the sites' rates, its material apart, earned ahead from the claiming sites. See the banner above. */
    private void earnAtHisPrice(int siteOutput, int foreignPoints, double foreignPrice) {
        double ownMonth = siteOutput + controlEvents.overtimePoints;
        double built = Math.max(0, Math.min(pointsBuilt - Math.max(0, ownMonth), foreignPoints));
        if (!(built > 0) || !(pointsBuilt > 0)) return;
        double bill = built * foreignPrice, share = built / pointsBuilt;
        foreignMaterial = Math.max(0, homeAllowance * share);
        double onSites = Math.max(0, homeEarned - homeAllowance) * share;
        foreignEarned = Math.min(onSites, bill);
        double premium = bill - onSites;
        if (!(premium > 0)) return;
        double[] weight = new double[stacks.size()];
        double claims = 0;
        for (int k = 0; k < stacks.size(); k++) {
            BuildingsStacks s = stacks.get(k);
            // ...the sites with points owed, as liveClaims() reads them: a finished site's claim is stale, and a load reads none for it.
            weight[k] = s.owedPoints() > 0 && s.getHomeSpare() > 0 ? s.getAbroadClaim() : 0;
            claims += weight[k];
        }
        if (!(claims > 0)) {
            for (int k = 0; k < stacks.size(); k++) {
                BuildingsStacks s = stacks.get(k);
                weight[k] = s.getHomeSpare() > 0 ? Math.max(0, s.getLastApplied() - s.getLastAbroadApplied()) : 0;
            }
        }
        // ...by weight, and what a site's contracts could not take goes round the others still holding some.
        for (int round = 0; round < stacks.size() && premium > premiumDust; round++) {
            double total = 0;
            for (int k = 0; k < stacks.size(); k++) if (weight[k] > 0 && stacks.get(k).getHomeSpare() > 0) total += weight[k];
            if (!(total > 0)) break;
            double left = premium;
            for (int k = 0; k < stacks.size(); k++) {
                BuildingsStacks s = stacks.get(k);
                if (!(weight[k] > 0) || !(s.getHomeSpare() > 0)) continue;
                int before = s.getDues().size();
                double taken = s.earnAhead(left * weight[k] / total);
                if (!(taken > 0)) continue;
                premium -= taken;
                revenueDue += taken;
                foreignEarned += taken;
                contractsDue.addAll(s.getDues().subList(before, s.getDues().size()));
            }
        }
    }

    /* =====================================================================
       THE PLAYER'S HAND ON THE QUEUE (0.7.22)

       The crew rule above, with what the player has done to it: the city's
       share in the city's order (A), its rushed sites on overtime (B), its
       cancelled orders stopped at the month's end (C), and its demolitions
       on site beside everything else (D). The rules, their sources and the
       state are ConstructionControl's; the money is Game's (THE PLAYER'S
       HAND ON THE QUEUE there), settled off the events the advance leaves
       (takeControlEvents()). Nothing here runs in a city where the player
       has done none of it: advanceConstruction() asks control.engaged()
       first, and siteShares() appends no demolition it has not got - except
       the city's death care served first while the dead wait (0.7.129,
       DEATH CARE FIRST WHILE THE DEAD WAIT, below), its water works while
       water is short (SW2, THE WATER WORKS FIRST WHILE WATER IS SHORT, below)
       and the builders' own depots (0.7.130, THE BUILDERS' OWN DEPOTS FIRST,
       below), served first,
       which are the model's rules, not the player's hand, and plan the month
       the same way.
       ===================================================================== */

    /** The player's hand on the queue: the order, the rushes, the shells, the demolitions and the buy-outs. */
    private final ConstructionControl control = new ConstructionControl();

    public ConstructionControl getControl() { return control; }

    /** What this month's advance left for Game to settle: the overtime worked, the orders stopped, the demolitions done. */
    private ConstructionControl.Events controlEvents = new ConstructionControl.Events();

    public ConstructionControl.Events takeControlEvents() {
        ConstructionControl.Events e = controlEvents;
        controlEvents = new ConstructionControl.Events();
        return e;
    }

    /** The overtime's points this month past the sites' shares - negative from a rush's third month on. Read beside getPointsBuilt(). */
    public double getOvertimePoints() { return controlEvents.overtimePoints; }

    /**
     * One month's crews, site by site, as the advance applies them: the rule's
     * share, the city's in the city's order, and a rushed site's month on
     * overtime. One slot per stack in the stacks' order, one empty slot (the
     * rule's slot for an order being weighed), then one per demolition.
     * Since 0.7.129 it also says whether the city's death care was served
     * first because the dead wait (deathCareFirst, line()), and since 0.7.130
     * whether the builders' own depots were, off the top of the month and
     * beside that death care (buildersFirst; THE BUILDERS' OWN DEPOTS FIRST);
     * since SW2 whether its water works were, while water is short
     * (waterFirst; THE WATER WORKS FIRST WHILE WATER IS SHORT).
     */
    public static final class Plan {
        public final java.util.List<String> keys;
        /** The site output it was struck on. */
        public final double output;
        /** Points owed; the rule's share (siteShares()); the share after the first group and the city's order; the work, overtime in. */
        public final double[] owed, rule, share, work;
        public final java.util.List<ConstructionControl.Overtime> overtime;
        public final double overtimePoints;
        /** The city's death-care sites served first because the dead wait, in the order served (0.7.129); empty when the rule is off. */
        public final java.util.List<String> deathCareFirst;
        /** ...and the dead lying unburied that put them there, as Healthcare counted them last month; 0 when the rule is off. */
        public final double unburied;
        /** The builders' own sites served off the top of the month (0.7.130), in the stacks' order; empty when none is on site. */
        public final java.util.List<String> buildersFirst;
        /** ...and the buildings on them: the depots the line counts. */
        public final long buildersOnSite;
        /** The city's water works served first because water is short (SW2), in the order served, and the points of each served first; empty when the rule is off. */
        public final java.util.Map<String, Double> waterFirst;
        /** ...and the share of the water asked that was served, which put them there; 1 when the rule is off. */
        public final double waterServed;
        Plan(java.util.List<String> keys, double output, double[] owed, double[] rule, double[] share, double[] work,
             java.util.List<ConstructionControl.Overtime> overtime, double overtimePoints,
             java.util.List<String> deathCareFirst, double unburied,
             java.util.List<String> buildersFirst, long buildersOnSite,
             java.util.Map<String, Double> waterFirst, double waterServed) {
            this.keys = keys; this.output = output; this.owed = owed; this.rule = rule; this.share = share;
            this.work = work; this.overtime = overtime; this.overtimePoints = overtimePoints;
            this.deathCareFirst = java.util.Collections.unmodifiableList(deathCareFirst);
            this.unburied = deathCareFirst.isEmpty() ? 0 : unburied;
            this.buildersFirst = java.util.Collections.unmodifiableList(buildersFirst);
            this.buildersOnSite = buildersFirst.isEmpty() ? 0 : buildersOnSite;
            this.waterFirst = java.util.Collections.unmodifiableMap(waterFirst);
            this.waterServed = waterFirst.isEmpty() ? 1 : waterServed;
        }
        /**
         * The construction page's line where the order shows: DEATH_CARE_FIRST and
         * how many lie unburied (0.7.129); BUILDERS_FIRST and their depots on
         * site, with the death care beside them while the dead wait (0.7.130);
         * WATER_FIRST and the share of the water asked that is served (SW2), after
         * either; null when no rule is on.
         */
        public String line() {
            String first = deadAndDepotsLine();
            if (waterFirst.isEmpty()) return first;
            String water = String.format(java.util.Locale.CANADA, "%s: %,.0f%% of the water asked is served, so the water"
                    + " works that would cover it take the city's crews before its other sites.", WATER_FIRST,
                    Math.min(99, Math.floor(waterServed * 100)));
            return first == null ? water : first + " " + water;
        }
        private String deadAndDepotsLine() {
            if (buildersFirst.isEmpty() && deathCareFirst.isEmpty()) return null;
            if (buildersFirst.isEmpty()) {
                return String.format(java.util.Locale.CANADA, "%s: %,.0f lie unburied, so the city's cemeteries and"
                        + " crematoria take its crews before its other sites.", DEATH_CARE_FIRST, Math.ceil(unburied));
            }
            String depots = buildersOnSite == 1 ? "1 depot" : String.format(java.util.Locale.CANADA, "%,d depots", buildersOnSite);
            if (deathCareFirst.isEmpty()) {
                return String.format(java.util.Locale.CANADA, "%s: %s on site that the crews' rule would hold past"
                        + " %.0f months, so they build it before every other site.", BUILDERS_FIRST, depots,
                        BusinessInvestment.BACKLOG_MONTHS_BEFORE_EXPANDING);
            }
            return String.format(java.util.Locale.CANADA, "%s, and death care beside them: %s on site that the crews'"
                    + " rule would hold past %.0f months, and %,.0f dead unburied, so the depots and the city's cemeteries"
                    + " and crematoria share the crews before every other site.", BUILDERS_FIRST, depots,
                    BusinessInvestment.BACKLOG_MONTHS_BEFORE_EXPANDING, Math.ceil(unburied));
        }
        /** This month's share of the crews, before any overtime. */
        public double shareOf(String key) { int i = keys.indexOf(key); return i < 0 ? 0 : share[i]; }
        /** ...and the work the site does on it, overtime included. */
        public double workOf(String key) { int i = keys.indexOf(key); return i < 0 ? 0 : work[i]; }
        /** Points still owed. */
        public double owedOf(String key) { int i = keys.indexOf(key); return i < 0 ? 0 : owed[i]; }
        /** The crews' rule's share, before the city's order. */
        public double ruleOf(String key) { int i = keys.indexOf(key); return i < 0 ? 0 : rule[i]; }
        /** The month's overtime on one site, or null. */
        public ConstructionControl.Overtime overtimeOf(String key) {
            for (ConstructionControl.Overtime o : overtime) if (o.key().equals(key)) return o;
            return null;
        }
    }

    /**
     * The month's crews at this site output, as the advance would apply
     * them: siteShares(), then the city's share in the city's order
     * (applyPriority()), then each rushed site's month on overtime. Reads;
     * changes nothing - the construction page shows it, the advance applies
     * it.
     */
    public Plan plan(double siteOutput) { return plan(siteOutput, 0); }

    /**
     * ...with `foreignPoints` of `siteOutput` the foreign contractor's (FC1b): the shares are the whole month's, and a
     * rushed site's overtime is struck on the city's own crews' part of its share alone - the month's own points over
     * all of them, his crews spread over the sites as the month is (Overtime.own()).
     */
    public Plan plan(double siteOutput, double foreignPoints) {
        int n = stacks.size();
        java.util.List<ConstructionControl.Demolition> demolitions = control.demolitions();
        int d = demolitions.size();
        java.util.List<String> keys = new java.util.ArrayList<>(n + 1 + d);
        double[] owed = new double[n + 1 + d];
        for (int k = 0; k < n; k++) {
            BuildingsStacks s = stacks.get(k);
            keys.add(ConstructionControl.keyOf(s.getBuilding()));
            if (s.getUnderConstruction() > 0) {
                // ...the home part of it: what is handed to the foreign crews (FC2b) is theirs, not the city's crews' to share.
                owed[k] = homeOwedOf(s);
                // ...and no more than its build time allows in a month, in the player's order or on overtime (PW2).
                owed[k] = capped(owed[k], homeCapOf(s, 0));
            }
        }
        keys.add("");
        for (int j = 0; j < d; j++) {
            keys.add(demolitions.get(j).key());
            owed[n + 1 + j] = demolitions.get(j).owed();
        }
        double[] rule = siteShares(siteOutput, null, 0);
        double[] share = rule.clone();
        java.util.List<String> city = citySiteKeys();
        double[] weight = new double[keys.size()];
        for (int k = 0; k < n; k++) {
            BuildingsStacks s = stacks.get(k);
            if (s.getUnderConstruction() > 0) weight[k] = weightOf(s.getBuilding(), s.getUnderConstruction());
        }
        for (int j = 0; j < d; j++) weight[n + 1 + j] = demolitionWeight(demolitions.get(j));
        java.util.List<String> dead = deathCareAmong(city);
        java.util.List<String> order = firstTheDead(control.effectiveOrder(city), dead);
        // The builders' own depots on site (0.7.130): with the death care while
        // the dead wait, one first group off the top of the whole month, shared
        // among them by the crews' rule; the rest of the month to every other
        // site by the rule, and the city's part of it in the player's order.
        java.util.List<String> first = firstGroup();
        java.util.List<String> builders = new java.util.ArrayList<>();
        long buildersOn = 0;
        // ...and the water works while water is short (SW2), never with the player's order set.
        java.util.Map<String, Double> water = waterFirst();
        if (!first.isEmpty()) {
            share = firstOffTheTop(siteOutput, weight, owed, keys, first);
            if (control.isPrioritySet()) {
                java.util.List<String> rest = new java.util.ArrayList<>(control.effectiveOrder(city));
                rest.removeAll(first);
                applyPriority(share, owed, keys, rest);
            } else if (!water.isEmpty()) {
                java.util.List<String> rest = new java.util.ArrayList<>(city);
                rest.removeAll(first);
                applyCityFirst(share, owed, weight, keys, java.util.List.of(), water, rest);
            }
            for (String k : first) {
                if (!addsToTheBuilders(k)) continue;
                builders.add(k);
                buildersOn += stackOfKey(k).getUnderConstruction();
            }
        }
        // While the dead wait, the city's death care first in its share (0.7.129):
        // with the player's order, at its top; without one, top down before the
        // rest of the city's sites share what is left by the crews' rule.
        else if (control.isPrioritySet()) applyPriority(share, owed, keys, order);
        // ...and after it the water works while water is short (SW2), never with the player's order set.
        else if (!dead.isEmpty() || !water.isEmpty()) {
            applyCityFirst(share, owed, weight, keys, order.subList(0, dead.size()), water, city);
        }

        double[] work = share.clone();
        java.util.List<ConstructionControl.Overtime> overtime = new java.util.ArrayList<>();
        double extra = 0;
        double perPoint = buildersWages == null ? 0 : Math.max(0, buildersWages.perPointToday());
        // The city's own crews' part of the month (FC1b): exactly one with no contractor beside them, so such a month
        // is worked to the bit as it always was.
        double ownPart = foreignPoints > 0 && siteOutput > 0
                ? Math.max(0, Math.min(1, (siteOutput - foreignPoints) / siteOutput)) : 1;
        for (ConstructionControl.Rush r : control.rushes()) {
            if (!r.on || !city.contains(r.key)) continue;
            int i = keys.indexOf(r.key);
            // A month whose share already finishes the site, or that gives it
            // no crews of the city's own, is not worked on overtime.
            double own = i < 0 ? 0 : share[i] * ownPart;
            if (i < 0 || !(share[i] > 0) || share[i] >= owed[i] || !(own > 0)) continue;
            int month = r.months + 1;
            // Only the city's crews work the extra hours: the contractor's part of the share is worked as it is.
            work[i] = Math.min(owed[i], (share[i] - own) + own * ConstructionControl.overtimeOutput(month));
            overtime.add(new ConstructionControl.Overtime(r.key, nameOfSite(r.key), month, share[i], work[i],
                    perPoint, ConstructionControl.premiumShare() * own * perPoint, own));
            extra += work[i] - share[i];
        }
        return new Plan(keys, siteOutput, owed, rule, share, work, overtime, extra,
                new java.util.ArrayList<>(order.subList(0, dead.size())), unburiedNow(), builders, buildersOn,
                water, waterServedNow());
    }

    /** The plan the last month's advance applied, or null when the player's hand was not on the queue and nothing was served first - no death care (0.7.129), no depot of the builders' (0.7.130), no water works (SW2): a month's reading, not saved. */
    private Plan lastPlan;

    public Plan getLastPlan() { return lastPlan; }

    /**
     * A. The city's share, in the city's order: what the rule gave the
     * city's sites, together, handed out again top down - the first what it
     * still owes, at most, then the next. Every other slot is left as the
     * rule set it.
     */
    static void applyPriority(double[] share, double[] owed, java.util.List<String> keys, java.util.List<String> order) {
        double pool = 0;
        for (String key : order) {
            int i = keys.indexOf(key);
            if (i >= 0) pool += share[i];
        }
        for (String key : order) {
            int i = keys.indexOf(key);
            if (i < 0) continue;
            double give = Math.max(0, Math.min(owed[i], pool));
            share[i] = give;
            pool -= give;
        }
    }

    /** The city's own sites on site, in the stacks' order and then the demolitions': the ones its order is set over. */
    public java.util.List<String> citySiteKeys() {
        java.util.List<String> out = new java.util.ArrayList<>();
        for (BuildingsStacks s : stacks) if (s.isCitysOwn()) out.add(ConstructionControl.keyOf(s.getBuilding()));
        for (ConstructionControl.Demolition site : control.demolitions()) out.add(site.key());
        return out;
    }

    /**
     * ...and with these sites of the city's ordered (null for none): the order
     * citySiteKeys() gives once they are placed, so a quote and the plan that
     * follows it read one (SW2) - a building standing at its stack's place, one
     * the city has none of after every stack, a demolition last.
     */
    java.util.List<String> citySiteKeysWith(String... ordered) {
        java.util.List<String> more = new java.util.ArrayList<>();
        for (String k : ordered) if (k != null && !more.contains(k)) more.add(k);
        if (more.isEmpty()) return citySiteKeys();
        java.util.List<String> out = new java.util.ArrayList<>();
        for (BuildingsStacks s : stacks) {
            String k = ConstructionControl.keyOf(s.getBuilding());
            boolean ours = more.remove(k) && s.getUnderConstruction() <= 0;
            if (ours || s.isCitysOwn()) out.add(k);
        }
        for (String k : more) if (ConstructionControl.templateIdOf(k) >= 0) out.add(k);
        more.removeIf(k -> ConstructionControl.templateIdOf(k) >= 0);
        for (ConstructionControl.Demolition site : control.demolitions()) {
            more.remove(site.key());
            out.add(site.key());
        }
        out.addAll(more);
        return out;
    }

    /**
     * ...in the order the city's crews serve them: the player's, or the
     * stacks' order with none set - and while the dead wait, the city's
     * death care at its top (0.7.129, DEATH CARE FIRST WHILE THE DEAD WAIT);
     * and a depot of the city's own, which goes first with the builders'
     * (0.7.130, THE BUILDERS' OWN DEPOTS FIRST), at the top beside it; and
     * after them its water works while water is short and the player has set
     * no order (SW2), which an arrow may move: the order is then the player's.
     */
    public java.util.List<String> cityOrder() {
        java.util.List<String> city = citySiteKeys();
        java.util.List<String> first = firstGroup();
        java.util.List<String> order = control.effectiveOrder(city);
        java.util.Map<String, Double> water = waterFirst();
        if (!water.isEmpty()) order = firstTheDead(order, new java.util.ArrayList<>(water.keySet()));
        return firstTheDead(order, first.isEmpty() ? deathCareAmong(city) : first);
    }

    /** How many of the city's order head it because they are served first (0.7.130): its death care while the dead wait, and its depots - what the page's arrows keep within. */
    public int cityOrderFirst() {
        java.util.List<String> city = citySiteKeys();
        java.util.List<String> first = firstGroup();
        java.util.List<String> top = first.isEmpty() ? deathCareAmong(city) : first;
        int n = 0;
        for (String k : city) if (top.contains(k)) n++;
        return n;
    }

    /* ---------------------------------------------------------------------
       DEATH CARE FIRST WHILE THE DEAD WAIT (0.7.129, batch T1-B)

       While anybody lies unburied (Healthcare.getUnburied() above 0, as last
       month settled it), the city's own death-care sites - every stack of
       the city's whose template serves the dead, by its care type, BURIAL or
       CREMATION (servesTheDead()) - are served first out of the city's share
       of the crews: each takes what it still owes, or what is left of the
       share if less, before the rest of the city's order. With the player's
       order set, they head it and the rest follow in the player's order
       (applyPriority() over firstTheDead()); with none, the rest share what
       is left by the crews' rule (applyDeathCareFirst()). Only the city's
       sites move: the rule's share every other owner's site gets is the
       crews' rule's, to the bit, as under the player's order. Once nobody
       lies unburied, or no death care of the city's is on site, the order is
       what it was, to the bit - the advance takes the path it took before.

       WHY. Batch T1 traced Jerus's construction-bound city (the project's
       why-the-builders-stall.md): its cemeteries full and no crematorium,
       97,200 dead at Healthcare's cap added Health's capped 15 points to the
       sick rate, which cut the builders to 0.812 of their nameplate; the
       repairs took 81% of it, so about 420 points a month reached 26 sites,
       and the Municipal Cemetery that would have buried the dead got 0.31%
       of them - 1.4 points a month, a thousand months. Dead, sick, no site
       output, no cemetery: nothing in the model broke the circle. Moving the
       cemetery to the top of the city's order by hand opened it in about
       twelve months on a copy of his city (option A). Jerus chose this rule,
       A done by the model (2026-10-10, "1 both yes"): the loop is the bug.

       THE PLAYER'S ORDER does not hold the death care down while the dead
       wait. An order set months before the cemeteries filled says nothing
       about the dead, and the page's line says the rule is on; the death care
       owes little beside a city's other sites (the trace's cemetery 1,393
       points of 2.79 million), so what the rest of the order gives up is
       bounded, and only while the dead wait.

       ONE WAIT. Every wait reads it (handWait()): a death-care site is timed
       as the top of the city's order, and with no order set, every other
       city site waits for the death care ahead of it at the city's pace and
       then by the rule - so the page, the panel, a card and a city order's
       quote, which automatic building sizes its orders by, agree.
       DeathCareFirstCheck holds it, on a fixture that causes the trap.
       --------------------------------------------------------------------- */

    /** The page's words for the rule, which Plan.line() opens with: what it does and when. */
    public static final String DEATH_CARE_FIRST = "Death care first while the dead wait";

    /** The dead lying unburied, as Game hands them (Healthcare.getUnburied()); null - a harness's bare manager - reads none. */
    private java.util.function.DoubleSupplier unburied;

    /** Told by Game: where the dead lying unburied are read from (0.7.129). */
    public void setUnburied(java.util.function.DoubleSupplier unburied) { this.unburied = unburied; }

    /** The dead lying unburied, as last month settled them; 0 without the hook. */
    public double unburiedNow() {
        if (unburied == null) return 0;
        double u = unburied.getAsDouble();
        return u > 0 ? u : 0;
    }

    /** Whether a template serves the dead: its care type is burial or cremation. */
    public static boolean servesTheDead(BuildingsTemplate t) {
        return t != null && (t.getCare() == CareType.BURIAL || t.getCare() == CareType.CREMATION);
    }

    /** ...and a site's key: a stack of such a template. A demolition never does. */
    public boolean servesTheDead(String key) {
        int id = ConstructionControl.templateIdOf(key);
        return id >= 0 && servesTheDead(getTemplate(id));
    }

    /**
     * Of these sites, the ones served first while the dead wait - those that
     * serve the dead, in the order given - or none when nobody lies unburied.
     */
    java.util.List<String> deathCareAmong(java.util.List<String> sites) {
        java.util.List<String> out = new java.util.ArrayList<>();
        if (!(unburiedNow() > 0)) return out;
        for (String k : sites) if (servesTheDead(k)) out.add(k);
        return out;
    }

    /**
     * The city's death-care sites served first this month, in the order
     * served: empty when nobody lies unburied or none is on site - the rule
     * is then off, and nothing it touches moves.
     */
    public java.util.List<String> deathCareFirst() {
        if (!(unburiedNow() > 0)) return new java.util.ArrayList<>();
        java.util.List<String> city = citySiteKeys();
        java.util.List<String> dead = deathCareAmong(city);
        if (dead.isEmpty()) return dead;
        return new java.util.ArrayList<>(firstTheDead(control.effectiveOrder(city), dead).subList(0, dead.size()));
    }

    /** An order with `dead` taken to its top, each group in the order it had; the order itself with none. */
    static java.util.List<String> firstTheDead(java.util.List<String> order, java.util.List<String> dead) {
        if (dead.isEmpty()) return order;
        java.util.List<String> out = new java.util.ArrayList<>(order.size());
        for (String k : order) if (dead.contains(k)) out.add(k);
        for (String k : order) if (!dead.contains(k)) out.add(k);
        return out;
    }

    /**
     * The city's share with no order of the player's, while the dead wait:
     * what the rule gave the city's sites, together, handed first to the
     * death care top down - each what it still owes, at most, of what is
     * left - and what remains shared among the city's other sites by the
     * crews' rule (waterFill(), each by its crew's weight and no more than
     * it owes). Every slot not the city's is left as the rule set it.
     */
    static void applyDeathCareFirst(double[] share, double[] owed, double[] weight, java.util.List<String> keys,
                                    java.util.List<String> dead, java.util.List<String> city) {
        applyCityFirst(share, owed, weight, keys, dead, java.util.Map.of(), city);
    }

    /**
     * ...and after the death care the water works while water is short (SW2):
     * each the points it is served first, at most, of what is left, and the
     * rest of what it owes beside the city's other sites by the crews' rule.
     * With no water works served first, the death care's split to the bit.
     */
    static void applyCityFirst(double[] share, double[] owed, double[] weight, java.util.List<String> keys,
                               java.util.List<String> dead, java.util.Map<String, Double> water, java.util.List<String> city) {
        double pool = 0;
        for (String key : city) {
            int i = keys.indexOf(key);
            if (i >= 0) pool += share[i];
        }
        for (String key : dead) {
            int i = keys.indexOf(key);
            if (i < 0) continue;
            double give = Math.max(0, Math.min(owed[i], pool));
            share[i] = give;
            pool -= give;
        }
        double[] taken = new double[share.length];
        for (java.util.Map.Entry<String, Double> e : water.entrySet()) {
            int i = keys.indexOf(e.getKey());
            if (i < 0) continue;
            taken[i] = Math.max(0, Math.min(Math.min(owed[i], e.getValue()), pool));
            pool -= taken[i];
        }
        java.util.List<Integer> rest = new java.util.ArrayList<>();
        for (String key : city) {
            int i = keys.indexOf(key);
            if (i >= 0 && !dead.contains(key)) rest.add(i);
        }
        double[] w = new double[rest.size()], o = new double[rest.size()];
        for (int j = 0; j < rest.size(); j++) { w[j] = weight[rest.get(j)]; o[j] = owed[rest.get(j)] - taken[rest.get(j)]; }
        double[] fill = waterFill(Math.max(0, pool), w, o);
        for (int j = 0; j < rest.size(); j++) share[rest.get(j)] = taken[rest.get(j)] + fill[j];
    }

    /* ---------------------------------------------------------------------
       THE WATER WORKS FIRST WHILE WATER IS SHORT (SW2, 2026-11-30)

       While the city's water is short (less made than asked, as last month
       settled it), the city's own water works on site are served first out of
       the city's share of the crews, after any death care and any depots
       served first: works by works in the stacks' order, the buildings that
       would cover what is still short at what one more of them would treat
       (WaterSettled.treats(), the advice's unit before the fresh water's
       limit), the fresh works no more between them than the fresh water left
       under it, and the points until the last of those opens (waterFirst()).
       The shortage, the fresh water left and what one more treats are the last
       month's, struck once its services settle and saved (WaterSettled): no
       purchase, load or preview moves them. What a works owes past those points
       shares the rest of the city's month with its other sites by the crews'
       rule (applyCityFirst()). Every other owner's site keeps the rule's
       share to the bit. A works that would add nothing - nobody to staff it,
       no fresh water left for it - does not go first, nor one being
       cancelled, nor one of another owner's or with a part of it abroad
       (not a city site). Once water is served, or with no works of the city's
       on site, the order is what it was, to the bit.

       WHY. A first Water Treatment Plant is 44,000 points, which the crews'
       rule gave its crew's share of. On 0.9.235, ZERO_HOT, 402 months, four
       seeds of sixteen were short with a works of the city's on site: seed 3
       for 8 months, 5 for 15, 6 for 25 and 7 for 11, served 33% to 44% for
       most of them. The works had 41%, 81%, 60% and 73% of the city's points
       in them, which were 29%, 72%, 14% and 37% of all the builders did; the
       city's power works, ports, roads and police had the rest of its points.
       (SW1's on earlier models: 103 to 2,540 points a month, 12 to 52 months.)
       With the rule those waits are 8, 12, 10 and 9 months (seed 3's ended
       with its mills' demand, not its works), and the runs of the other
       twelve seeds are the same to the byte.
       FC3 (0.9.237) moved every path; on it three seeds of the sixteen were
       short with a works on site, 4 for 26 months, 5 for 6 and 13 for 13 (the
       works 41%, 48% and 76% of the city's points), and with the rule for 13,
       6 and 10, the other thirteen the same to the byte.

       STRICT, NOT A SHARE. With half of the city's share of the month the
       works' own and the rest by the rule, the four waits were 8, 15, 15 and
       10 months and seed 3's works opened 3 months later than by the whole of
       it: the rule gives the works over half already, so half moves little.
       What the whole holds back is the city's own: power served no less while
       the rule was on in any of the four, streets 0.81 against 0.91 in seed 3
       for its nine months, police 0.11 against 0.52 in seed 6 for its eleven;
       a station's and a road's months, against water for everybody; on
       0.9.237 half gave 16, 6 and 13 months, and seed 4's police station was
       held back longest: served 0.12 over the thirty months from its first
       with the rule, 0.25 at half, 0.61 without, against water at 0.75, 0.69
       and 0.47 and a fifth more GDP a month at either. The
       private builders' orders keep their crews: seed 6's plant still waits
       behind the 77% that were theirs.

       THE PLAYER'S ORDER IS HIS. With an order of the city's sites set, no
       works goes first: the player puts it where they like, and an arrow on
       the page, which moves the works the rule put at the top, sets an order
       and so ends the rule until the order is reset (moveSite()). The death
       care heads an order (above), because an order set before the dead
       waited says nothing of them; a shortage of water is an alert while it
       lasts, and whose order it is can move the works in it. The construction
       page's line says when the rule is on (Plan.line(), WATER_FIRST).

       ONE WAIT. Every wait reads it as it does death care's (handOn(),
       handWait(), firstWait(), joined()), and so do an order's quote
       (quoteCityMonths()), the auto-builder's reading of a site and the
       works' value (siteStamp()); a site not placed yet stands in the order
       it will once it is (citySiteKeysWith()), its preparation first, and a
       power plant's is no sooner than its build time allows (PW2; floorWait(),
       unitFloor()), which the hand's and the first group's quotes had left out
       while its site's wait and its crews held to it. WaterFirstCheck holds it, on a town
       it keeps short: the works opens in 9 months with the rule and 31 without.
       How often it acts is LongPlaytest's line "water works first".
       --------------------------------------------------------------------- */

    /** The page's words for the rule, which Plan.line() gives its sentence under. */
    public static final String WATER_FIRST = "Water works first while water is short";

    /** The city's water as its last month settled it, as Game hands it; null - a harness's bare manager - reads none short. */
    private java.util.function.Supplier<WaterSettled> water;

    /** Told by Game: where the city's settled water is read from (SW2). */
    public void setWater(java.util.function.Supplier<WaterSettled> water) { this.water = water; }

    /** The city's water as its last month settled it; none short without the hook. */
    private WaterSettled waterNow() {
        WaterSettled w = water == null ? null : water.get();
        return w == null ? WaterSettled.NONE : w;
    }

    /** The units of water a month asked and not served, as last month settled them; 0 without the hook. */
    public double waterShortNow() { return waterNow().shortUnits; }

    /** The share of the water asked that was served then; 1 without the hook. */
    private double waterServedNow() { return waterNow().served; }

    /** Whether the rule may run: water is short, and the player has set no order of the city's sites. */
    private boolean waterRuleOn() { return !control.isPrioritySet() && waterShortNow() > 0; }

    /** Whether a template treats water: a water works, fresh or sea. */
    public static boolean treatsWater(BuildingsTemplate t) { return t != null && t.getCategory() == BuildingType.WATER; }

    /**
     * The city's water works served first this month, in the order served,
     * and the points of each: empty when water is not short, when the player
     * has set an order, or when none of the city's on site would add any.
     */
    public java.util.Map<String, Double> waterFirst() {
        if (!waterRuleOn()) return java.util.Map.of();
        boolean any = false;
        for (BuildingsStacks s : stacks) any |= s.getUnderConstruction() > 0 && treatsWater(s.getBuilding());
        return any ? waterFirst(citySiteKeys(), quotedSites(null, 0, 0), null, 0, 0) : java.util.Map.of();
    }

    /**
     * ...of these city sites, as `by` has them ({crew's weight, points owed},
     * a quoted site's in place of what is on site): works by works, the
     * buildings that would cover what is still short at what one would treat,
     * the fresh works no more between them than the fresh water left, and the
     * points until the last of those opens - an order's preparation before
     * them all, as it is owed once placed (addPreparation()): of `quantity` of
     * `additional` at `orderPoints`, or of the quoted site's own.
     */
    private java.util.Map<String, Double> waterFirst(java.util.List<String> city, java.util.Map<String, double[]> by,
                                                     BuildingsTemplate additional, long quantity, double orderPoints) {
        java.util.Map<String, Double> out = new java.util.LinkedHashMap<>();
        if (!waterRuleOn()) return out;
        WaterSettled now = waterNow();
        java.util.List<String> keys = new java.util.ArrayList<>();
        java.util.List<BuildingsTemplate> works = new java.util.ArrayList<>();
        for (String key : city) {
            int id = ConstructionControl.templateIdOf(key);
            BuildingsTemplate t = id < 0 ? null : getTemplate(id);
            double[] site = by.get(key);
            if (!treatsWater(t) || site == null || !(site[1] > 0) || control.cancelling().contains(key)) continue;
            keys.add(key);
            works.add(t);
        }
        long[] on = new long[works.size()];
        double[] each = new double[on.length];
        boolean[] sea = new boolean[on.length];
        for (int k = 0; k < on.length; k++) {
            BuildingsTemplate t = works.get(k);
            // ...the buildings on it, read back off its crew's weight (weightOf()), as firstWait() reads a depot's.
            on[k] = Math.round(by.get(keys.get(k))[0] / Math.pow(t.getConstructionPoints(), CREW_SCALE_EXPONENT));
            each[k] = now.treats(t);
            sea[k] = t.isSeaWater();
        }
        long[] cover = worksToCover(now.shortUnits, now.freshLeft, on, each, sea);
        for (int k = 0; k < on.length; k++) {
            long n = cover[k];
            if (n <= 0) continue;
            BuildingsTemplate t = works.get(k);
            BuildingsStacks s = getStack(t);
            long standing = s == null ? 0 : Math.max(0, s.getUnderConstruction());
            double points = standing > 0 ? s.pointsOfFirst(Math.min(n, standing)) - s.getConstructionProgress() : 0;
            if (n > standing) points += (n - standing) * (double) t.getConstructionPoints();
            // ...what its order owes past its buildings' own points: a foothill pad's preparation, owed before any of them, or less
            // of a shell half built; or less for the equipment left off (R1e), each building's own, so the ordered ones' in n alone.
            double[] site = by.get(keys.get(k));
            long more = on[k] - standing;
            double extra = more <= 0 ? 0 : t == additional ? orderPoints - quantity * (double) t.getConstructionPoints()
                    : site[1] - (standing > 0 ? Math.max(0, s.pointsOnSite() - s.getConstructionProgress()) : 0) - more * (double) t.getConstructionPoints();
            points += extra < 0 && site.length == 2 ? extra * Math.max(0, n - standing) / more : extra;
            out.put(keys.get(k), Math.max(0, Math.min(points, site[1])));
        }
        return out;
    }

    /**
     * How many of each works on site would cover what is short, works by
     * works in this order: `on` of each, one of which treats `each` a month,
     * the `sea` ones without limit and the others, whatever their kind, no
     * more between them than the fresh water left. 0 of a works that would
     * add nothing, and of any once what is short is covered.
     */
    static long[] worksToCover(double shortUnits, double freshLeft, long[] on, double[] each, boolean[] sea) {
        long[] out = new long[on.length];
        double left = shortUnits, fresh = freshLeft;
        for (int k = 0; k < on.length && left > 0; k++) {
            double room = sea[k] ? Double.POSITIVE_INFINITY : fresh;
            if (!(each[k] > 0) || !(room > 0)) continue;
            out[k] = (long) Math.min(on[k], Math.ceil(Math.min(left, room) / each[k]));
            double adds = Math.min(out[k] * each[k], room);
            left -= adds;
            if (!sea[k]) fresh -= adds;
        }
        return out;
    }

    /** The city's points ahead of a site's own by the rule, the part of its own served first with them: the death care's and the works' served first, or for one of those works no more than what comes before it and its own when all `owed` is in it (SW2). */
    private static double behindTheFirst(String key, double owed, double deadOwed, java.util.Map<String, Double> water) {
        double ahead = deadOwed;
        boolean whole = water.containsKey(key) && owed <= water.get(key);
        for (java.util.Map.Entry<String, Double> e : water.entrySet()) {
            boolean me = e.getKey().equals(key);
            ahead += me ? Math.min(owed, e.getValue()) : e.getValue();
            if (me && whole) break;
        }
        return ahead;
    }

    /** ...and what a site owes past what is served first: all of it for any but the works served first (SW2). */
    private static double restOf(String key, double owed, java.util.Map<String, Double> water) {
        Double first = water.get(key);
        return first == null ? owed : Math.max(0, owed - first);
    }


    /* ---------------------------------------------------------------------
       THE BUILDERS' OWN DEPOTS FIRST (0.7.130, batch T1-C)

       A depot on site - a stack of a template that adds to the builders'
       capacity (addsToTheBuilders(): the Construction sector's, and it makes
       building work), whoever paid for it - that the crews' rule would
       starve is served off the top of the month's site output, before the
       rule shares the rest: it takes what it still owes, or the whole month
       if less (goesFirst(), the two tests below). While the
       dead wait, the city's death care is served beside it, at the same
       priority: the FIRST GROUP, the depots and the death care together, is
       served first, and shares what it takes among its sites by the crews'
       rule (waterFill(), each by its crew's weight and no more than it owes),
       so neither leads the other. What is left of the month goes to every
       other site by the rule, and the city's part of it in the player's
       order when one is set (firstOffTheTop(), then applyPriority()). With
       no depot on site, death care first is T1-B's rule as it was, out of
       the city's share (DEATH CARE FIRST WHILE THE DEAD WAIT, above).

       ONLY A DEPOT THE RULE WOULD STARVE. A depot goes first only while the
       crews' rule would keep it on site longer than the months the builders
       expand at (BusinessInvestment.BACKLOG_MONTHS_BEFORE_EXPANDING, its
       wait held steady at their month for the sites with every post offered,
       Game.getBuildingOutputAtEveryPost(), through setSitesAtEveryPost()):
       a depot that cannot open inside the queue it was ordered to clear is
       the stall the trace found, one the rule opens in time is not. Served
       first whenever on site, the first version moved every city: in the
       ensemble's first ten cities its builders had twice the nameplate and,
       though fewer banks failed (85 against 115), unemployment's monthly
       move was half as much again (p95 4.80 points against 3.28) - 0.7.17's
       signature (EVERY BUILDING GETS THE CREW IT CAN USE, above); in the
       default playtest the builders laid crews off in 3,133 months of 3,993
       (1,885 before), and three harnesses' played towns took other paths.
       Starved alone, the trap's arithmetic is the same: a depot owing 400 at
       79 points a month waits 327 months by the rule.

       ONLY A DEPOT THE CITY COULD STAFF. A depot goes first only while the
       city could staff the depots on site - the test the builders' own plan
       asks before it orders one (Sector.staffing(), MIN_STAFFABLE_TO_ORDER,
       through the hook Game sets: buildersCouldStaff()). Otherwise it waits by
       the crews' rule, as before. Measured, not guessed: in a new town whose
       founding ordered four depots (MortgageCheck's), the first opened in the
       second month among 106 people, the builders' fill fell to 0.16, and
       since that fill is what their whole month is worked at, the works
       department's with it (Game.getConstructionOutput()), the month fell
       under the repairs: no site advanced again and nobody came. Crewed by
       the rule the depots opened from the ninth month, at 382 people.

       WHY. Batch T1 traced Jerus's construction-bound city (the project's
       why-the-builders-stall.md, section 3): its repairs took 0.81 of the
       builders' nameplate and the dead the rest, so about 420 points a month
       reached 26 sites. The builders' plan saw the queue (4,690 months of it)
       and ordered a depot - one at a time (MAX_CONCURRENT_ORDERS then; the
       builders' own rule since BA1, sectors.Construction) - and the
       depot waited in the same queue at its crew's weight, 400 to the power
       0.70, 66.3 of 90,640: 0.4 points a month. Their gate said "already
       building" in 119 of 120 months; the new depot had 31.4 of its 400
       points after 80. The builders grew 4.5 depots per 100 months in every
       era, healthy or not, which is how repairs came to 0.81 of nameplate.
       Off the top, the depot takes 400 of the 420 and opens the month after
       it is ordered: at most a depot a month (the planner orders one), each
       adding its points at the crews' work ratio to every month after. Jerus
       chose it (2026-10-10, "1 both yes": option C, its own batch, with the
       ensemble and retirement watched), and placed it beside the death care
       (2026-10-11, "basically theyll priotozie those two buildings at the
       same time").

       HOW IT REACHES ACROSS OWNERS. Every crew on every site is the
       builders': the city's share, the landlords' and each sector's are
       what the crews' rule hands each owner of the builders' month. The
       builders building their own yard first is the builders' call on all
       of it, so the depot is served off the whole month, not out of an
       owner's share - and the death care, at its priority, is served out of
       the same whole month beside it. The city's own order still sets only
       the city's part of what is left.

       ONE WAIT. Every wait reads it while a depot is served first, or a
       depot quoted would be (firstWait()): a site of the first group by the
       crews' rule among the group, every other one behind the group's points
       at the month's whole pace and then as it would wait among the rest.
       BuildersFirstCheck holds it, on a fixture that causes the stall.
       --------------------------------------------------------------------- */

    /** Whether the rule is on: always, in the game; a harness's twin turns it off to measure the city without it. */
    private boolean buildersFirstOn = true;

    /** Harnesses only (BuildersFirstCheck): the twin without the rule, its depots crewed by the crews' rule alone - the counterfactual. Nothing in the game calls it. */
    void setBuildersFirstForTest(boolean on) { buildersFirstOn = on; }

    /** The page's words for the rule, which Plan.line() opens with when a depot is on site. */
    public static final String BUILDERS_FIRST = "The builders' own depots first";

    /** Whether a template adds to the builders' capacity: the Construction sector's, and it makes building work - a depot. */
    public static boolean addsToTheBuilders(BuildingsTemplate t) {
        return t != null && "Construction".equals(t.getSector()) && t.makes(Good.BUILDING_WORK) > 0;
    }

    /** ...and a site's key: a stack of such a template. A demolition never does. */
    public boolean addsToTheBuilders(String key) {
        int id = ConstructionControl.templateIdOf(key);
        return id >= 0 && addsToTheBuilders(getTemplate(id));
    }

    /** Whether the city could staff n of the builders' depots, by their own plan's test (Sector.staffing(), MIN_STAFFABLE_TO_ORDER), as Game hands it; null - a bare manager - says yes. */
    private java.util.function.BiPredicate<BuildingsTemplate, Long> buildersCouldStaff;

    /** Told by Game: how the builders' planner tests a depot's posts against the city's workers (0.7.130). */
    public void setBuildersCouldStaff(java.util.function.BiPredicate<BuildingsTemplate, Long> couldStaff) {
        this.buildersCouldStaff = couldStaff;
    }

    /** The builders' month for the sites with every post offered, as Game hands it (Game.getBuildingOutputAtEveryPost(), their planner's figure); null - a bare manager - reads none, and every depot is starved. */
    private java.util.function.DoubleSupplier sitesAtEveryPost;

    /** Told by Game: where the builders' month for the sites, every post offered, is read from (0.7.130). */
    public void setSitesAtEveryPost(java.util.function.DoubleSupplier sites) { this.sitesAtEveryPost = sites; }

    /** Finite work done ahead of sites, rather than a permanent reduction in throughput (R1d review). */
    private java.util.function.DoubleSupplier priorityWork = () -> 0;

    public void setPriorityWork(java.util.function.DoubleSupplier points) { priorityWork = points; }

    private double priorityPoints() { return Math.max(0, priorityWork.getAsDouble()); }

    /** The local crews alone fit equipment; a foreign contractor cannot work this delay off. */
    private double priorityWait(double wait, double siteOutput) {
        double points = priorityPoints();
        if (!(points > 0) || !(wait > 0) || wait == Double.MAX_VALUE) return wait;
        double local = Math.min(siteOutput, Math.max(0, sitesAtEveryPost == null ? siteOutput : sitesAtEveryPost.getAsDouble()));
        if (!(local > 0)) return wait; // foreign crews keep building while local crews cannot fit anything
        double foreign = Math.max(0, siteOutput - local);
        double delay = foreign > 0 ? Math.min(points / siteOutput, wait * local / foreign) : points / local;
        return Math.min(Double.MAX_VALUE, wait + delay);
    }

    /** The builders' whole month with every post offered, before the repairs, as Game hands it (Game.getConstructionOutputAtEveryPost(), FC1); null - a bare manager - reads none, and the premium and the foreign contractor are off. */
    private java.util.function.DoubleSupplier outputAtEveryPost;

    /** Told by Game: where the builders' whole month, every post offered, is read from (FC1). */
    public void setOutputAtEveryPost(java.util.function.DoubleSupplier output) { this.outputAtEveryPost = output; }

    /** Whether both months are known (FC1): with either unset - a bare manager in a harness - there is no premium and no foreign contractor, and every price reads what it read before. */
    private boolean buildersMonthKnown() { return buildersShortOn && sitesAtEveryPost != null && outputAtEveryPost != null; }

    /**
     * Whether the builders' scarcity price and the foreign contractor are on (FC1): always, in the game. Harnesses only
     * turn it off, for the whole JVM (AllChecks runs each harness in its own), so every city they found or load reads
     * alike: a fixture town whose claim is about something other than building, which FC1's price moves onto another
     * path (HoldersCheck, DenominationCheck, MonetaryCheck, SectorStatementCheck, and MapCheck through its section 2h;
     * since FC2's foreign crews BuildersFirstCheck and ForeignCheck, and for one section each SaveFileCheck's brake
     * town, GapOrderCheck's trap and ForeignCrewsCheck's twin: their notes say why) - every order's multiple then exactly 1
     * and the contractor never taking orders. Nothing in the game sets it.
     */
    static boolean buildersShortOn = true;

    /** Where the foreign crews' book is read from (FC2; sectors.Construction.getForeignBook()), as Game hands it; null - a bare manager - reads none. */
    private java.util.function.DoubleSupplier foreignBook;

    /** Told by Game: where the points the foreign crews have taken and not yet built are read from (FC2). */
    public void setForeignBook(java.util.function.DoubleSupplier book) { this.foreignBook = book; }

    /** The points the foreign crews have taken and not yet built (FC2): nothing with no book to read. */
    public double foreignBookPoints() {
        double b = foreignBook == null ? 0 : foreignBook.getAsDouble();
        return b > 0 && Double.isFinite(b) ? b : 0;
    }

    /**
     * The queue the city's own builders hold (FC2): everything owed on site and the work ahead of the sites, less the
     * foreign crews' book - their points are theirs to build, at their own month - and the work handed to them on the sites
     * (FC2b; ConstructionControl.abroadOwedTotal()): it is not the builders' queue at home. Never negative.
     */
    public double queueAtHome() {
        return Math.max(0, getRemainingConstructionPoints() + priorityPoints() - foreignBookPoints() - control.abroadOwedTotal());
    }

    /**
     * The months of work queued at the pace the builders leave the sites (BuildersShort.monthsQueued(): the queue at home
     * as it stands over the sites' month, every post offered); 0 with no month to read. Since FC2 the foreign crews'
     * book is not in it (queueAtHome()): the city's own builders' wait, which their premium prices.
     */
    public double monthsQueued() {
        if (!buildersMonthKnown()) return 0;
        return BuildersShort.monthsQueued(queueAtHome(), sitesAtEveryPost.getAsDouble());
    }

    /**
     * The premium a point's work carries over its price for the queue as it stands (BuildersShort.premium()), as a share of
     * the price; 0 with no month to read, and 0 while the builders have no month at all, every post offered - the founding's
     * first, before any depot works: nobody's repairs took anything, so they are not short (foreignTradeOn()).
     */
    public double scarcityPremium() {
        if (!foreignTradeOn()) return 0;
        return BuildersShort.premium(monthsQueued());
    }

    /**
     * What work built at home is multiplied by (REV-FC2, the second review): one and the builders' own premium on the
     * queue at home, never the foreign crews' share - a restart's shell, a demolition and a paving, which no quote puts
     * abroad (Game.quoteRestart(), demolitionPrice(), quotePaving()). Within the threshold it is orderPriceMultiplier().
     */
    public double homePriceMultiplier() { return 1 + scarcityPremium(); }

    /**
     * An order just billed on t's site (REV-FC2, the second review): {@code billed} points of it on site, {@code abroad}
     * of them handed to the foreign crews' book (Game.processBuildOrder(), buildFor(), after Construction.handAbroad()).
     * The site's claim on his book grows by those points, at the claims' scale against his book before them, so every
     * other site's work on his book is what it was. An empty book, or one no site with points owed claims, starts again.
     */
    public void noteAbroad(BuildingsTemplate t, double billed, double abroad) {
        BuildingsStacks s = t == null ? null : getStack(t);
        if (s == null || !(abroad > 0)) return;
        boolean before = s.owedPoints() - Math.max(0, billed) > 1e-9;
        double book = foreignBookPoints(), was = Math.max(0, book - abroad);
        double claims = liveClaims() - (before ? 0 : s.getAbroadClaim());
        if (!(was > 0) || !(claims > 0)) {
            for (BuildingsStacks x : stacks) x.setAbroadClaim(0);
            s.setAbroadClaim(abroad);
        } else {
            s.setAbroadClaim((before ? s.getAbroadClaim() : 0) + claims * abroad / was);
        }
    }

    /** The claims on the foreign crews' book of every site with points owed (noteAbroad()), in their own unit. */
    private double liveClaims() {
        double sum = 0;
        for (BuildingsStacks s : stacks) if (s.owedPoints() > 0) sum += s.getAbroadClaim();
        return sum;
    }

    /** A site's work on the foreign crews' book, in points (REV-FC2, the second review): his book in proportion to its claim; nothing for a site with no points owed. */
    private double claimedPoints(BuildingsStacks s, double claims) {
        if (s == null || !(s.owedPoints() > 0) || !(s.getAbroadClaim() > 0) || !(claims > 0)) return 0;
        return foreignBookPoints() * s.getAbroadClaim() / claims;
    }

    /**
     * The points of t's site on the foreign crews' book (REV-FC2, the second review): his book in proportion to the
     * site's claim, never more than the points the site owes - what a cancel of it takes off his book once his month is
     * off it (stopCancelled(), Game.settleConstructionControl()). None for a site whose orders were all quoted at home.
     */
    public double abroadOwedOf(BuildingsTemplate t) {
        BuildingsStacks s = t == null ? null : getStack(t);
        return s == null ? 0 : Math.min(s.owedPoints(), claimedPoints(s, liveClaims()));
    }

    /** Each site's work on the foreign crews' book in points, by template id, for the save: only the sites with some. They sum to his book. */
    public java.util.Map<Integer, Double> getAbroadOwedById() {
        java.util.Map<Integer, Double> out = new java.util.TreeMap<>();
        double claims = liveClaims();
        for (BuildingsStacks s : stacks) {
            double points = claimedPoints(s, claims);
            if (points > 0) out.put(s.getBuilding().getId(), points);
        }
        return out;
    }

    /**
     * ...and the claims themselves, in their own unit, for the save (R1g): the sites the points above carry. The points
     * are the claims rescaled to his book, the same shares but not the same bits, and the premium his payers paid is
     * shared by the claims (earnAtHisPrice()), so a city loaded from the points alone parted from its twin in the last
     * bit of the month's work two months on (WorldMoneysCheck). Written always, an empty map when none.
     */
    public java.util.Map<Integer, Double> getAbroadClaimById() {
        java.util.Map<Integer, Double> out = new java.util.TreeMap<>();
        double claims = liveClaims();
        for (BuildingsStacks s : stacks) if (claimedPoints(s, claims) > 0) out.put(s.getBuilding().getId(), s.getAbroadClaim());
        return out;
    }

    /** ...restored over the points where the save carries them (R1g); a save from before the key (null) keeps the points as the claims. */
    public void restoreAbroadClaims(java.util.Map<Integer, Double> byId) {
        if (byId == null) return;
        for (BuildingsStacks s : stacks) {
            Double v = byId.get(s.getBuilding().getId());
            if (v != null) s.setAbroadClaim(v);
        }
    }

    /**
     * ...and restored from it, the points the claims. A save written before REV-FC2's second review has no key (null):
     * every site with points owed claims his book in proportion to them, as FC1b's cancel cut a site's points left.
     */
    public void restoreAbroadOwed(java.util.Map<Integer, Double> byId) {
        for (BuildingsStacks s : stacks) {
            Double v = byId == null ? null : byId.get(s.getBuilding().getId());
            s.setAbroadClaim(v != null ? v : byId == null ? s.owedPoints() : 0);
        }
    }

    /**
     * Whether the builders' price and the foreign crews are in force (FC2): both months known (buildersMonthKnown()) and a
     * month of the builders' at all, every post offered. Off for a bare manager, a fixture town with the switch off
     * (buildersShortOn) and the founding's first month, when no depot works yet: no premium, nothing abroad, no export.
     */
    public boolean foreignTradeOn() {
        return buildersMonthKnown() && outputAtEveryPost.getAsDouble() > 0;
    }

    /**
     * The foreign crews' terms as the city stands (FC2), each month read once - a read of the sites' month is the city's
     * repairs worked out again, and a quote is struck often: the sites' and the builders' month at every post, the queue
     * at home, the base and the world's price for a point, the excess share at the curve's first point and the threshold
     * it sets, the queue at home past it (overflow; since REV-FC2 it stays the city's builders', its payers quoted it at
     * home), the contractor's month on his book as the next offer strikes it, and the excess share at that month. Null
     * with no trade on (foreignTradeOn()).
     */
    public record ForeignTerms(double sites, double output, double queueAtHome, double base, double world,
                               double firstShare, double thresholdMonths, double overflow, double month, double share) {
        /** The months queued at home (BuildersShort.monthsQueued()). */
        public double monthsQueued() { return BuildersShort.monthsQueued(queueAtHome, sites); }
    }

    /**
     * An order's work abroad (REV-FC2's P1): its work past the threshold, point for point (BuildersShort.homeUnits(): the
     * building the threshold falls in split, its points past it abroad), the buildings with any of it, and the share
     * the foreign crews take them at - what the quote prices them at (orderPriceMultiplier()) and what the order hands
     * the crews' book when it is billed (Game.processBuildOrder(), buildFor(); Construction.handAbroad()), so the payer
     * pays what its work costs abroad and the builders pass it on to the cent. The order on site, as {@code of}'s work,
     * in the base a point and the world's (REV-FC2, the second review: both, so E x / p and the threshold are what they
     * read once the order is placed; the base and the world's as they stand with no template), and so in E x / p and the
     * threshold; its first building on the queue at home with {@code pointsAhead} more - what the orders before it in a
     * run put there - less {@code abroadAhead} of them those orders hand abroad (homeUnits()); his month on his book,
     * those and this order's points abroad, and the share the supply curve gives it. Null with no trade on.
     */
    public record OrderAbroad(double fromMonths, double stepMonths, double thresholdMonths, long buildings, double points,
                              double month, double share) { }

    public OrderAbroad abroadOfOrder(double pointsAhead, double abroadAhead, double pointsEach, long n, BuildingsTemplate of) {
        return abroadOfOrder(pointsAhead, abroadAhead, pointsEach, n, of, java.util.Map.of());
    }

    /**
     * ...with {@code siteAhead}, the points the orders before it in a run put on site, by template (REV-FC2, the second
     * review; Game.buildRunInvoice()): each on its own template's stack, as placing them would, so the threshold a run's
     * order is quoted on is the one it reads placed after them. WHY: the order's own points stood in for the run's
     * before it, so a depot after six farms was struck on seven depots' mix, and the run's invoice parted from its orders
     * placed in turn (FitoutCheck section 9, BuildCardCheck section 9).
     */
    public OrderAbroad abroadOfOrder(double pointsAhead, double abroadAhead, double pointsEach, long n, BuildingsTemplate of,
                                     java.util.Map<BuildingsTemplate, Double> siteAhead) {
        return abroadOfOrder(foreignTerms(), pointsAhead, abroadAhead, pointsEach, n, of, siteAhead);
    }

    /** One read-only quantity search shares the current terms across all its quotes. */
    OrderAbroad abroadOfOrder(ForeignTerms now, double pointsEach, long n, BuildingsTemplate of) {
        return abroadOfOrder(now, 0, 0, pointsEach, n, of, java.util.Map.of());
    }

    /** A fit decision holds the current terms while each alternative projects its own order and the run's earlier sites. */
    OrderAbroad abroadOfOrder(ForeignTerms now, double pointsAhead, double abroadAhead, double pointsEach, long n,
                              BuildingsTemplate of, java.util.Map<BuildingsTemplate, Double> siteAhead) {
        if (now == null) return null;
        double ahead = Double.isNaN(pointsAhead) ? 0 : Math.max(0, pointsAhead);
        double away = Double.isNaN(abroadAhead) ? 0 : Math.max(0, Math.min(ahead, abroadAhead));
        double each = Double.isNaN(pointsEach) ? 0 : Math.max(0, pointsEach);
        long count = Math.max(1, n);
        double own = each * count;
        boolean placed = of != null && of.getConstructionPoints() > 0 && own > 0 && Double.isFinite(own);
        java.util.Map<BuildingsTemplate, Double> site = new java.util.LinkedHashMap<>();
        if (placed && siteAhead != null) siteAhead.forEach((t, p) -> { if (t != null && p != null && p > 0) site.merge(t, p, Double::sum); });
        if (placed) site.merge(of, own, Double::sum);
        double base = placed ? pricePerPointWith(nonMaterialCosts(), site) : now.base();
        double world = placed ? exchangeRate * pricePerPointWith(BuildingsTemplate::getFoundingCashCost, site) : now.world();
        double first = BuildersShort.excessShare(world, base);
        double threshold = BuildersShort.thresholdMonths(first);
        double from = BuildersShort.monthsQueued(now.queueAtHome() + ahead - away, now.sites());
        double step = now.sites() > 0 ? each / now.sites() : Double.NaN;
        double home = BuildersShort.homeUnits(from, step, count, threshold);
        double points = Math.max(0, count - home) * each;
        long abroad = points > 0 ? count - (long) Math.floor(home) : 0;
        double month = BuildersShort.foreignMonth(foreignBookPoints() + away + points, threshold, largestDepotPoints());
        // ...the crews' supply curve counts their month on the sites handed them too (FC2b); the record's month stays his book's.
        return new OrderAbroad(from, step, threshold, abroad, points, month,
                BuildersShort.excessAt(first, month + control.abroadMonth(), now.output()));
    }

    /** The base a point of t's work is priced on, before any premium: its non-material cost over its points, as basePricePerPoint() weighs each stack on site; NaN for no template or no points. */
    public double basePerPointOf(BuildingsTemplate t) {
        if (t == null || t.getConstructionPoints() <= 0) return Double.NaN;
        return nonMaterialCost(t) / t.getConstructionPoints();
    }

    /**
     * pricePerPointOf() with {@code added} more owed on site, points by template (REV-FC2): what it reads once the orders
     * are placed - the base a point (basePricePerPoint()) and, at the founding's, the world's (worldPricePerPoint()), so
     * the threshold an order is quoted on is the threshold read after it stands. Each template's points join its own
     * stack, as addStack() puts them (one stack a template, by name), and a template with none is a new stack at the
     * end, so the sum runs in the order the placed city's does. WHY the world's too: struck on the base with the order
     * and the world's without it, a cheap plant's order read its threshold at the cap where the city, once it stood,
     * read 20.53 months (ForeignCheck's founded town).
     */
    private double pricePerPointWith(java.util.function.ToDoubleFunction<BuildingsTemplate> costOf,
                                     java.util.Map<BuildingsTemplate, Double> added) {
        java.util.Map<String, BuildingsTemplate> byName = new java.util.LinkedHashMap<>();
        java.util.Map<String, Double> left = new java.util.LinkedHashMap<>();
        added.forEach((t, p) -> { byName.putIfAbsent(t.getName(), t); left.merge(t.getName(), p, Double::sum); });
        double value = 0, owedAll = 0;
        for (BuildingsStacks stack : stacks) {
            BuildingsTemplate t = stack.getBuilding();
            int per = t.getConstructionPoints();
            Double more = left.remove(t.getName());
            double a = more == null ? 0 : more;
            if ((stack.getUnderConstruction() <= 0 && !(a > 0)) || per <= 0) continue;
            double owed = (stack.pointsOnSite() + a) - stack.getConstructionProgress();
            if (owed <= 0) continue;
            value += owed * costOf.applyAsDouble(t) / per;
            owedAll += owed;
        }
        for (java.util.Map.Entry<String, Double> e : left.entrySet()) {
            BuildingsTemplate t = byName.get(e.getKey());
            int per = t.getConstructionPoints();
            double a = e.getValue();
            if (per <= 0 || !(a > 0)) continue;
            value += a * costOf.applyAsDouble(t) / per;
            owedAll += a;
        }
        return owedAll > 0 ? value / owedAll : pricePerPointOf(costOf);
    }

    /** The terms now; null with no trade on. */
    public ForeignTerms foreignTerms() {
        if (!foreignTradeOn()) return null;
        double sites = sitesAtEveryPost.getAsDouble(), output = outputAtEveryPost.getAsDouble();
        double home = queueAtHome(), base = basePricePerPoint(), world = worldPricePerPoint();
        double first = BuildersShort.excessShare(world, base);
        double threshold = BuildersShort.thresholdMonths(first);
        double overflow = BuildersShort.overflow(home, sites, threshold);
        // REV-FC2: his book only - an order hands him its work abroad when it is billed (abroadOfOrder()), and the work at
        // home past the threshold is its payers' at the home price, which they were quoted.
        double month = BuildersShort.foreignMonth(foreignBookPoints(), threshold, largestDepotPoints());
        // ...the supply curve counts the crews' month on the sites handed them too (FC2b); the month itself stays his book's
        // (foreignMonthNow() reads it as orders' wait output: the sites' crews serve no new order).
        return new ForeignTerms(sites, output, home, base, world, first, threshold, overflow, month,
                BuildersShort.excessAt(first, month + control.abroadMonth(), output));
    }

    /**
     * What a payer's share of one site's work would cost and take abroad now (FC2b; ConstructionControl, G. ABROAD): the
     * payer's home contract's share of the site, its points, the units of material they draw, the buildings that share
     * stands for, the foreign crews' pace on it and the months it takes them (BuildersShort.sitePace(), monthsAbroad())
     * against the months it waits at home (siteMonths(), endless when nothing moves), the base a point, the home premium
     * on it as it stands, the crews' excess at their month with this work in it, what they bill a point, and the extra
     * over the home price - the city's money, before the builders' tax: points x base x what the crews' excess is over the
     * premium (never under nothing). Read by the payer's test (and the Construction screen); Game strikes the handover on it.
     */
    public record AbroadTerms(String key, int templateId, String building, String payer, double share, double points,
                              double materials, double buildings, double pace, double monthsAbroad, double monthsHome,
                              double base, double premiumHome, double excess, double pricePerPoint, double extra) { }

    /**
     * The terms a payer's share of template t's site would be handed to the foreign crews on, now (FC2b), its months at
     * home read at {@code waitOutput} (siteMonths()). Null with no trade on, no stack or nothing on site, a record
     * already standing for the site, a payer with no home contract on it, or points that come to nothing. The pooled
     * claim of FC2 stays on his book: the share is of the points owed at home, less what is handed abroad already.
     */
    public AbroadTerms abroadTermsOf(BuildingsTemplate t, String payer, double waitOutput) {
        if (t == null || payer == null || !foreignTradeOn()) return null;
        BuildingsStacks stack = getStack(t);
        if (stack == null || stack.getUnderConstruction() <= 0) return null;
        String key = ConstructionControl.keyOf(t);
        if (control.abroadOf(key) != null) return null;
        double share = stack.homePointsShare(payer);
        if (!(share > 0)) return null;
        double owedAll = stack.owedPoints();
        double homeOwed = Math.max(0, owedAll - abroadOwedOf(t)); // ...FC2's pooled claim stays on his book
        double points = share * homeOwed;
        if (!(points > 0) || !Double.isFinite(points) || !(owedAll > 0)) return null;
        double materials = stack.handedUnits(payer, points);    // ...the payer's own: the units the points take with them (FC3)
        // ...the buildings its points finish sooner: the site's by the points owed, so FC2's pooled claim, which stays on his book, is not counted.
        double buildings = stack.getUnderConstruction() * points / owedAll;
        double pace = BuildersShort.sitePace(points, thresholdMonths(), largestDepotPoints(), monthCap(t, stack.pointsOnSite()));
        double monthsAbroad = BuildersShort.monthsAbroad(points, pace);
        double home = siteMonths(key, waitOutput);
        double monthsHome = Double.isNaN(home) || home >= Double.MAX_VALUE ? Double.POSITIVE_INFINITY : home;
        double base = basePricePerPoint();
        double premiumHome = scarcityPremium();
        ForeignTerms ft = foreignTerms();
        double excess = BuildersShort.excessAt(ft.firstShare(), ft.month() + control.abroadMonth() + pace, ft.output());
        double pricePerPoint = base * (1 + excess);
        double extra = points * base * Math.max(0, excess - premiumHome);
        return new AbroadTerms(key, t.getId(), t.getName(), payer, share, points, materials, buildings, pace,
                monthsAbroad, monthsHome, base, premiumHome, excess, pricePerPoint, extra);
    }

    /**
     * The books' half of a handover (FC2b): the part of the payer's home contract the points handed are of its own points of
     * the site moves to the foreign crews' part (BuildingsStacks.handAbroad(); FC3: the rest stays at home, with FC2's pooled
     * claim), what it paid over is booked to it (bookAbroad()), and the site's record is made and
     * kept (ConstructionControl.addAbroad()), owing the points the terms give and the units its contract moved, at the pace and
     * price they struck; returned. The payer's payment and the builders' bill are Game's. Null for a site that is not there. Every
     * figure it keeps is finite (REV-FC2b-1): the record is saved, and the save's Gson refuses an infinity.
     */
    public ConstructionControl.Abroad handSiteAbroad(AbroadTerms a, int month, double paid, double interestSaved,
                                                     double earningsForward) {
        if (a == null) return null;
        BuildingsStacks stack = stackOfKey(a.key());
        if (stack == null) return null;
        double units = stack.handAbroad(a.payer(), a.points());
        stack.bookAbroad(a.payer(), paid);
        ConstructionControl.Abroad r = new ConstructionControl.Abroad();
        r.key = a.key();
        r.templateId = a.templateId();
        r.building = a.building();
        r.payer = a.payer();
        r.month = month;
        r.points = finiteOr0(a.points());
        r.owed = r.points;
        r.materials = finiteOr0(units);     // ...what its contract moved (REV-FC3): the draws and the payer's dues are one figure
        r.pace = finiteOr0(a.pace());
        r.pricePerPoint = finiteOr0(a.pricePerPoint());
        r.paid = finiteOr0(paid);
        // ...a wait at home that never ends is siteMonths()' never, Double.MAX_VALUE: the save's Gson writes no infinity (REV-FC2b-1).
        r.monthsHome = a.monthsHome() < Double.MAX_VALUE ? a.monthsHome() : Double.MAX_VALUE;
        r.monthsAbroad = a.monthsAbroad() < Double.MAX_VALUE ? a.monthsAbroad() : Double.MAX_VALUE;
        r.interestSaved = finiteOr0(interestSaved);
        r.earningsForward = finiteOr0(earningsForward);
        control.addAbroad(r);
        return r;
    }

    /** A figure for the saved record (REV-FC2b-1): itself when finite, else nothing - the save's Gson refuses an infinity or a NaN. */
    private static double finiteOr0(double x) { return Double.isFinite(x) ? x : 0; }

    /** The foreign crews' excess share at the curve's first point (BuildersShort.excessShare(): E x / p, capped). */
    public double foreignExcessShare() {
        return BuildersShort.excessShare(worldPricePerPoint(), basePricePerPoint());
    }

    /** The months queued at home past which an order's work goes abroad (BuildersShort.thresholdMonths() at foreignExcessShare()). */
    public double thresholdMonths() {
        return BuildersShort.thresholdMonths(foreignExcessShare());
    }

    /** The queue at home past the threshold, in points (BuildersShort.overflow()): work its payers were quoted at home, which the city's builders keep (REV-FC2); nothing with no trade on. */
    public double overflowAtHome() {
        ForeignTerms t = foreignTerms();
        return t == null ? 0 : t.overflow();
    }

    /**
     * The foreign crews' month as the next offer would strike it now (BuildersShort.foreignMonth()): their book, in the
     * threshold's months, never under the builders' largest depot; nothing with no trade on.
     * What an order's wait is read at beside the sites' month (Game.orderWaitOutput()) - so where the sites get nothing,
     * every order the city places goes abroad, and his month is never under that depot even with nothing on his book
     * yet: the order he would take is what he would bring the crews for (FC1's trap, where every wait read endless).
     */
    public double foreignMonthNow() {
        ForeignTerms t = foreignTerms();
        if (t == null) return 0;
        return t.sites() > 0 ? t.month() : Math.max(t.month(), largestDepotPoints());
    }

    /** Their excess share at that month (BuildersShort.excessAt(), the supply curve): what the work an order sends abroad now pays over the base price; the first point's with no trade on. */
    public double foreignExcessNow() {
        ForeignTerms t = foreignTerms();
        return t == null ? foreignExcessShare() : t.share();
    }

    /** What the foreign crews ask a point of work now, in the city's money (FC2): the base price and their excess at their month; nothing with no trade on. */
    public double foreignPricePerPoint() {
        ForeignTerms t = foreignTerms();
        return t == null ? 0 : t.base() * (1 + t.share());
    }

    /**
     * What a point the city's builders sell abroad fetches now, in the city's money (FC2): the world's base for the work
     * and the city's own excess on it (BuildersShort.exportShare()); nothing with no trade on, or while the queue at home
     * is past the knee - the builders sell only points their own queue does not want (Game.settleForeignCrews()).
     */
    public double exportPricePerPoint() {
        return exportPriceOf(foreignTerms());
    }

    /**
     * ...on these terms: nothing with no trade on or past the knee; else exportPriceAtFounding() converted at the rate the
     * goods are struck at (getExchangeRate()), the city's money.
     */
    public double exportPriceOf(ForeignTerms t) {
        if (t == null || t.monthsQueued() > BuildersShort.KNEE_MONTHS) return 0;
        return exchangeRate * exportPriceAtFounding();
    }

    /**
     * What a point the builders sell abroad fetches, in founding dollars (GDV2): the world's base price for the standing
     * city's mix of work (its founding cost a point, BuildingsTemplate.getFoundingCashCost()) and the city's own excess on
     * it (BuildersShort.exportShare(), its base for the same mix over E times the world's), never the mix on site at home.
     * Founding dollars, which the price level and a currency reform never move, so a contract signed at it is paid at the
     * month's rate (sectors.Construction.workAbroad()). Zero with nothing standing.
     * WHY the standing mix (GDV1, docs/studies/GDV1.md): FC2 priced it on the points owed on site, so the same ~250 points
     * a month fetched a tenth as much while a road or a water plant was on site as with a row of houses or nothing; the
     * crews' receipts swung tenfold with no change in their work, 61% of the young city's GDP swing. A contractor's price
     * abroad is the contract's (BPM6, chapter 10), not whatever it happens to be building at home. The foreign crews' price for
     * work at home keeps the on-site mix: that is the work it buys (foreignTerms()).
     */
    public double exportPriceAtFounding() {
        double world = standingPricePerPointOf(BuildingsTemplate::getFoundingCashCost);
        if (!(world > 0)) return 0;
        double base = standingPricePerPointOf(nonMaterialCosts());
        return world * (1 + BuildersShort.exportShare(exchangeRate * world, base));
    }

    /** Whether an order placed now sends work abroad (FC2): the queue at home is at the threshold or past it; never with no trade on. */
    public boolean ordersGoAbroad() {
        ForeignTerms t = foreignTerms();
        // ...at or past it, as BuildersShort.homeUnits() reads it (REV-FC2, the second review: the split leaves it at it).
        return t != null && !(t.monthsQueued() < t.thresholdMonths() - BuildersShort.AT_THRESHOLD);
    }

    /** What an order's non-material price (the work, the foothill's preparation, a run's works, a span, deep water) is multiplied by, struck once per quote on the queue as it stands: one and the premium at home, or the foreign crews' excess for the work past the threshold; exactly 1 with no trade on (foreignTradeOn()). Never the repairs' or a valuation's. */
    public double orderPriceMultiplier() { return orderPriceMultiplier(0); }

    /** ...with `pointsAhead` more on the queue than it holds: what the orders before this one in a run put there, which a run's invoice prices it on (Game.buildRunInvoice()). */
    public double orderPriceMultiplier(double pointsAhead) { return orderPriceMultiplier(pointsAhead, 0, 1); }

    /** ...for an order of `n` buildings of `pointsEach` points on the base as it stands (the founding's village, Founding.whatItBuys()): the four-figure form with no base a point to read. */
    public double orderPriceMultiplier(double pointsAhead, double pointsEach, long n) {
        return orderPriceMultiplier(pointsAhead, pointsEach, n, null);
    }

    /**
     * ...for an order of `n` buildings of `pointsEach` points (BA1): each building priced on the queue at home the ones
     * before it in the order leave, at the premium while it stands within the threshold and at the foreign crews' excess
     * past it (FC2; BuildersShort.meanShare()), the first at the queue plus `pointsAhead`. The threshold and the share
     * abroad are the order's (REV-FC2's P1, abroadOfOrder(), as `of`'s work on site, it and the ones before it): the share the supply curve gives the month its buildings past the threshold make him run,
     * which they are handed to him at when it is billed, so the payer pays what its work costs abroad.
     * For no points, exactly the multiple above.
     */
    public double orderPriceMultiplier(double pointsAhead, double pointsEach, long n, BuildingsTemplate of) {
        return orderPriceMultiplier(pointsAhead, 0, pointsEach, n, of);
    }

    /** ...with {@code abroadAhead} of the points ahead handed abroad by the orders before it in a run (abroadOfOrder(); Game.buildRunInvoice()): what placing it after them asks. */
    public double orderPriceMultiplier(double pointsAhead, double abroadAhead, double pointsEach, long n, BuildingsTemplate of) {
        return orderPriceMultiplier(pointsAhead, abroadAhead, pointsEach, n, of, java.util.Map.of());
    }

    /** ...with the points the orders before it in a run put on site, by template (abroadOfOrder()'s six-argument form). */
    public double orderPriceMultiplier(double pointsAhead, double abroadAhead, double pointsEach, long n, BuildingsTemplate of,
                                       java.util.Map<BuildingsTemplate, Double> siteAhead) {
        return orderPriceMultiplier(abroadOfOrder(pointsAhead, abroadAhead, pointsEach, n, of, siteAhead), n);
    }

    /**
     * ...on the order's terms abroad already read (AP8): Game.quoteBuild() reads abroadOfOrder() once for the multiple
     * and the quote's work abroad, the same arguments, rather than once each (AP7's profile: 6.0% of slot 9's window
     * thread at 50x). abroadOfOrder() changes nothing it reads, so one reading is the two. None (no foreign trade): 1.
     */
    public double orderPriceMultiplier(OrderAbroad a, long n) {
        if (a == null) return 1;
        return BuildersShort.multiplier(a.fromMonths(), a.stepMonths(), n, a.thresholdMonths(), a.share());
    }

    /**
     * Lower scarcity multiple for a fixed fit throughout a count interval.
     * The first foreign share is a ratio of two sums of fixed site weights plus
     * this order's points times constant prices, so its extrema are at the ends.
     */
    double lowerOrderScarcityMultiplier(ForeignTerms terms, Fitout fit, long low, long high) {
        if (terms == null || fit.points() <= 0) return 1;
        BuildingsTemplate template = fit.template();
        OrderAbroad first = abroadOfOrder(terms, fit.points(), low, template);
        OrderAbroad last = low == high ? first : abroadOfOrder(terms, fit.points(), high, template);
        if (low == high) return orderPriceMultiplier(first, low);
        double from = first.fromMonths(), step = first.stepMonths();
        double early = Math.min(first.thresholdMonths(), last.thresholdMonths());
        double late = Math.max(first.thresholdMonths(), last.thresholdMonths());
        double leastHome = BuildersShort.homeUnits(from, step, low, early);
        double mostHome = BuildersShort.homeUnits(from, step, high, late);
        // The guaranteed foreign share grows with both its first price and the
        // book it serves. Count only work abroad even under the latest threshold.
        double away = Math.max(0, low - mostHome);
        double month = BuildersShort.foreignMonth(foreignBookPoints() + away * fit.points(), late, largestDepotPoints());
        double share = BuildersShort.excessAt(BuildersShort.premium(early), month + control.abroadMonth(), terms.output());
        // Both guaranteed costs are totals for the whole interval. The unknown
        // work costs at least zero and is left out. Domestic work is priced
        // by the same sum/integral; check both sides of their crossover.
        long full = (long) Math.floor(leastHome);
        double home = full * BuildersShort.meanPremium(from, step, full)
                + (leastHome - full) * BuildersShort.premium(from + full * step);
        long integrated = BuildersShort.EXACT_SUM_MOST + 1;
        if (full < integrated && mostHome >= integrated)
            home = Math.min(home, integrated * BuildersShort.meanPremium(from, step, integrated));
        double floor = 1 + (home + away * share) / high;
        return Double.isFinite(floor) ? Math.max(1, floor * (1 - 1e-12)) : 1;
    }

    /** Even the largest eligible crew share in the range must finish the
     * points already on the site and the smallest order in the range. */
    double orderWaitFloor(BuildingsTemplate t, long lo, long hi, double points, double output) {
        if (addsToTheBuilders(t) || firstOn(null, 0)) return 0;
        BuildingsStacks stack = getStack(t);
        double ahead = stack == null || stack.getUnderConstruction() <= 0 ? 0
                : Math.max(0, stack.pointsOnSite() - stack.getConstructionProgress());
        double owed = ahead + hi * points;
        if (!(owed > 0)) return 0;
        // Under weighted water filling, increasing a site's weight leaves
        // every other site's allocation unchanged or lower, including sites
        // capped by a build time. Its own share cannot fall.
        double extra = hi * (points - t.getConstructionPoints());
        return ruleWait(t, hi, extra, output) * ((ahead + lo * points) / owed) * (1 - 1e-12);
    }

    /** Points still owed on the builders' own sites served first (buildersOwnOnSite()): buildings on site over their points, less progress, as basePricePerPoint() counts each stack. */
    public double buildersOwnOwed() {
        if (!buildersFirstOn) return 0;
        double owed = 0;
        for (BuildingsStacks s : stacks) {
            int per = s.getBuilding().getConstructionPoints();
            if (s.getUnderConstruction() <= 0 || per <= 0 || !goesFirst(s.getBuilding(), 0)) continue;
            owed += Math.max(0, s.pointsOnSite() - s.getConstructionProgress());
        }
        return owed;
    }

    /** The points to build the builders' largest depot: the most construction points among the templates that add to their capacity (addsToTheBuilders()); 0 with none. */
    public double largestDepotPoints() {
        double largest = 0;
        for (BuildingsTemplate t : templates) {
            if (addsToTheBuilders(t)) largest = Math.max(largest, t.getConstructionPoints());
        }
        return largest;
    }

    /**
     * Whether t's site, with `extra` more of it ordered, goes first: the rule
     * on, t a template that adds to the builders, the city able to staff what
     * would be on site (buildersCouldStaff()), and that site starved - the
     * crews' rule would keep it on site longer than the months the builders
     * expand at (ruleWait() past BusinessInvestment.BACKLOG_MONTHS_BEFORE_EXPANDING,
     * at their month for the sites with every post offered). Never anything else.
     */
    public boolean goesFirst(BuildingsTemplate t, long extra) {
        return goesFirst(t, extra, null);
    }

    /** The same eligibility and starvation test on a quoted queue, before first-unit progress replaces full-site points. */
    private boolean goesFirst(BuildingsTemplate t, long extra, java.util.Map<String, double[]> projected) {
        if (!buildersFirstOn || !addsToTheBuilders(t)) return false;
        BuildingsStacks s = getStack(t);
        long n = Math.max(0, extra) + (s == null ? 0 : Math.max(0, s.getUnderConstruction()));
        if (n < 1) return false;
        if (buildersCouldStaff != null && !buildersCouldStaff.test(t, n)) return false;
        if (sitesAtEveryPost == null) return true;
        double sites = sitesAtEveryPost.getAsDouble();
        if (!(sites > 0)) return true;
        if (projected == null)
            return ruleWait(t, Math.max(0, extra), 0, sites) > BusinessInvestment.BACKLOG_MONTHS_BEFORE_EXPANDING;
        double[] mine = projected.get(ConstructionControl.keyOf(t));
        if (mine == null || !(mine[0] > 0)) return false;
        double others = 0;
        for (double[] site : projected.values()) if (site != mine) others += site[0];
        double wait = mine[1] * (others + mine[0]) / (sites * mine[0]);
        return wait > BusinessInvestment.BACKLOG_MONTHS_BEFORE_EXPANDING;
    }

    /** The builders' own sites served first, in the stacks' order: every stack that adds to their capacity with buildings on site, whoever paid for them, while the city could staff them (goesFirst()). */
    public java.util.List<String> buildersOwnOnSite() {
        java.util.List<String> out = new java.util.ArrayList<>();
        if (!buildersFirstOn) return out;
        for (BuildingsStacks s : stacks) {
            if (s.getUnderConstruction() > 0 && goesFirst(s.getBuilding(), 0)) {
                out.add(ConstructionControl.keyOf(s.getBuilding()));
            }
        }
        return out;
    }

    /**
     * The first group this month, in the order the sites stand: the
     * builders' own sites on site, and while the dead wait the city's death
     * care beside them - or none, when no depot is on site (death care first
     * is then the city's alone, out of its share).
     */
    public java.util.List<String> firstGroup() {
        java.util.List<String> depots = buildersOwnOnSite();
        if (depots.isEmpty()) return depots;
        java.util.List<String> dead = deathCareAmong(citySiteKeys());
        java.util.List<String> out = new java.util.ArrayList<>();
        for (String k : siteKeysOnSite()) if (depots.contains(k) || dead.contains(k)) out.add(k);
        return out;
    }

    /**
     * The month with the first group served off its top: of the whole
     * output, the group takes what it owes, or all of it if less, shared
     * among its sites by the crews' rule (waterFill(), each by its crew's
     * weight and no more than it owes); what is left goes to every other
     * site by the same rule. One share per slot, in the slots' order.
     */
    static double[] firstOffTheTop(double output, double[] weight, double[] owed, java.util.List<String> keys,
                                   java.util.List<String> first) {
        int n = weight.length;
        double[] top = new double[n], others = new double[n];
        for (int i = 0; i < n; i++) {
            if (first.contains(keys.get(i))) top[i] = weight[i]; else others[i] = weight[i];
        }
        double[] share = waterFill(Math.max(0, output), top, owed);
        double taken = 0;
        for (double v : share) taken += v;
        double[] rest = waterFill(Math.max(0, output - taken), others, owed);
        for (int i = 0; i < n; i++) share[i] += rest[i];
        return share;
    }

    /** Every site with work on it: the stacks with buildings on site, and the demolitions. */
    public java.util.List<String> siteKeysOnSite() {
        java.util.List<String> out = new java.util.ArrayList<>();
        for (BuildingsStacks s : stacks) if (s.getUnderConstruction() > 0) out.add(ConstructionControl.keyOf(s.getBuilding()));
        for (ConstructionControl.Demolition site : control.demolitions()) out.add(site.key());
        return out;
    }

    /** Whether a site is the city's own: a stack whose every order on site is the city's, or a demolition. */
    public boolean isCitySite(String key) {
        if (control.demolitionOf(key) != null) return true;
        BuildingsStacks s = stackOfKey(key);
        return s != null && s.isCitysOwn();
    }

    /** The stack a site's key names, or null. */
    public BuildingsStacks stackOfKey(String key) {
        int id = ConstructionControl.templateIdOf(key);
        BuildingsTemplate t = id < 0 ? null : getTemplate(id);
        return t == null ? null : getStack(t);
    }

    /** A site's name: its building's, "Demolishing" before a demolition's. */
    public String nameOfSite(String key) {
        ConstructionControl.Demolition d = control.demolitionOf(key);
        if (d != null) return "Demolishing " + d.building;
        BuildingsStacks s = stackOfKey(key);
        return s == null ? key : s.getName();
    }

    /** D. The month's work on the demolitions, and the ones it finished: earned in proportion, all of it on the last point, as a stack's contract is. */
    private void advanceDemolitions(Plan plan) {
        int base = stacks.size() + 1;
        java.util.List<ConstructionControl.Demolition> sites = new java.util.ArrayList<>(control.demolitions());
        for (int j = 0; j < sites.size(); j++) {
            ConstructionControl.Demolition site = sites.get(j);
            double owedNow = site.owed();
            double applied = Math.max(0, Math.min(plan.work[base + j], owedNow));
            boolean done = applied >= owedNow;
            double earned = done ? site.value
                    : owedNow > 0 ? Math.min(site.value, site.value * applied / owedNow) : 0;
            site.progress = done ? site.points : site.progress + applied;
            site.value = Math.max(0, site.value - earned);
            pointsBuilt += applied;
            revenueDue += earned;
            homeEarned += earned;
            if (done) {
                control.removeDemolition(site);
                controlEvents.completed.add(new ConstructionControl.Completed(site));
            }
        }
    }

    /**
     * C. The orders cancelled during the month, stopped at its end: the
     * month's work was done and billed above; what is on site comes off
     * into a shell, and what the city's contract has left is the refund
     * Game pays back. A site that finished this month, or is no longer the
     * city's alone, has nothing to stop.
     */
    private void stopCancelled() {
        for (String key : new java.util.ArrayList<>(control.cancelling())) {
            BuildingsStacks s = stackOfKey(key);
            if (s == null || !s.isCitysOwn()) continue;
            BuildingsTemplate t = s.getBuilding();
            // A Paved Road site that paves is not stopped (0.7.70; Game.cancelSite() refuses it).
            if (control.paving() > 0 && ConstructionControl.PAVE_TO.equals(t.getName())) continue;
            double pointsLeft = Math.max(0, s.pointsOnSite()
                    - s.getConstructionProgress());
            // ...read while it is still on site: a depot served first was never on the contractor's book (FC1b).
            boolean servedFirst = goesFirst(t, 0);
            // ...and its share of the foreign crews' book (REV-FC2, the second review; noteAbroad()): its claim over the
            // claims of the sites still owing points, none for an order quoted at home. Game.settleConstructionControl()
            // takes that share of his book once his month is off it (he settles after the sites advance), never more than
            // its points left; its claim goes with it, so a second site stopped is read against the rest, cut after it.
            double claims = liveClaims();
            double bookShare = claims > 0 && s.owedPoints() > 0 ? Math.min(1, s.getAbroadClaim() / claims) : 0;
            s.setAbroadClaim(0);
            // ...and the equipment its orders froze (R1e), before the stop clears it.
            List<BuildingsStacks.Lot> lots = s.getLots();
            double[] stopped = s.stopForShell();
            control.endRun(t.getId());
            ConstructionControl.Shell shell = control.addShell(t, (int) stopped[0], stopped[1], stopped[2], 0, lots);
            controlEvents.refunds.add(new ConstructionControl.Refund(t.getId(), t.getName(), (int) stopped[0],
                    stopped[3], stopped[4], pointsLeft, shell, servedFirst, bookShare));
        }
        control.clearCancelling();
    }

    /**
     * F. THE PAVING (0.7.70): of the Paved Roads that opened off the front
     * of their site this month, those past each paving's place are its own
     * (ConstructionControl.pavedOf()), and that many gravel roads retire as
     * they open - the road carried its traffic until then. The event carries
     * the ground the land ledger frees, which Game releases
     * (settleConstructionControl()): the retired gravel roads' ground less
     * the opened Paved Roads', which took none while they were on site
     * (getTotalLandFootprint()). See ConstructionControl, F.
     */
    private void retirePaved(BuildingsStacks stack) {
        if (stack.getLastFinished() <= 0 || control.paving() <= 0
                || !ConstructionControl.PAVE_TO.equals(stack.getBuilding().getName())) return;
        long paved = control.pavedOf(stack.getLastFinished());
        if (paved <= 0) return;
        BuildingsTemplate gravel = getTemplateByName(ConstructionControl.PAVE_FROM);
        long retired = retire(gravel, paved);
        double freed = (gravel == null ? 0 : gravel.getLandSqFt() * (double) retired)
                - stack.getBuilding().getLandSqFt() * (double) paved;
        controlEvents.paved.add(new ConstructionControl.Paved(retired, freed));
    }

    /** A shell put back on site (Game.restartShell()): its buildings, the work in them and what they still owe, onto its stack. */
    public void resumeShell(ConstructionControl.Shell shell) {
        BuildingsTemplate t = getTemplate(shell.templateId);
        if (t == null) return;
        BuildingsStacks s = getStack(t);
        if (s == null) {
            addStack(t, 0, true);
            s = getStack(t);
        }
        // ...its points left built at home (REV-FC2, the second review: a restart is quoted at home), no claim on his book.
        s.resumeShell(shell.buildings, shell.progress, shell.materialsOwed, shell.lots);
        control.removeShell(shell);
    }

    /* ---------------------------------------------------------------------
       ONE WAIT FOR A SITE (0.7.22, after the docs pass). Everything that
       times something on site, or about to be, reads it through here: the
       construction page, the right panel, a build card's "N on site" and the
       Needs-you line (Game.siteMonths(), Game.onSiteMonths()), and the
       quotes - a city order's (Game.quoteCityMonths(), in the build quote),
       a shell's restart (restartWait()) and a demolition's
       (waitForDemolition()). So a city site the player's order starves
       reads the same wherever it is shown. The docs pass found two clocks:
       the page timed the city's sites in the player's order while the panel,
       the card, the Needs-you line and the quote kept the crews' rule.

       WITH NO ORDER SET AND NO RUSH ON IT, a site's wait is the rule's own,
       and for a stack it is waitWith(), to the bit what it always was - and
       since 0.7.129 with no death care of the city's served first while the
       dead wait, which times the city's sites as an order would (DEATH CARE
       FIRST WHILE THE DEAD WAIT; handWait()), nor since SW2 any water works
       of its while water is short (THE WATER WORKS FIRST WHILE WATER IS
       SHORT). Only
       the player's hand times it otherwise (handWait()): a city site while
       an order is set, by everything ahead of it in the order and itself
       over the city's share of the crews; a rushed one at each coming
       month's overtime factor, from the month it is in. A city order joins
       its building's site where it stands in the order, or - with nothing of
       it on site - a new city site at the bottom of the order. And since
       0.7.130, while a depot is on site or a depot is what is quoted, every
       wait is the first group's (firstWait(); THE BUILDERS' OWN DEPOTS
       FIRST), the hand's within it.
       --------------------------------------------------------------------- */

    /**
     * Whether the player's hand times this site: a city site while an order
     * is set, or a rushed one - or, since 0.7.129, any city site while the
     * city's death care is served first (DEATH CARE FIRST WHILE THE DEAD WAIT),
     * or its water works are (SW2, THE WATER WORKS FIRST WHILE WATER IS SHORT).
     */
    private boolean handOn(String key) {
        return (control.isRushed(key) || control.isPrioritySet() || !deathCareFirst().isEmpty() || !waterFirst().isEmpty())
                && citySiteKeys().contains(key);
    }

    /**
     * Months a site on site would take at today's queue: its points over its
     * weight's share of everything on site, by the rule held steady - or as
     * the player's hand times it (handWait()). 0 with nothing of it on site;
     * NaN with no output.
     */
    public double siteMonths(String key, double siteOutput) {
        if (!(siteOutput > 0)) return Double.NaN;
        ConstructionControl.Demolition d = control.demolitionOf(key);
        BuildingsStacks s = d == null ? stackOfKey(key) : null;
        if (d == null && (s == null || s.getUnderConstruction() <= 0)) return 0;
        // ...the first group's, with a depot on site (0.7.130).
        double floor = s == null ? 0 : floorWait(s.getBuilding(), 0, 0);
        if (firstOn(null, 0)) return priorityWait(floored(firstWait(key, null, false, false, siteOutput), floor), siteOutput);
        // The rule's wait, to the bit, with the player's hand off the site.
        if (s != null && !handOn(key)) return priorityWait(waitWith(s.getBuilding(), 0, 0, siteOutput), siteOutput);
        return priorityWait(floored(handWait(key, null, false, siteOutput), floor), siteOutput);
    }

    /** A wait no sooner than its build time's floor (PW2); NaN and MAX_VALUE pass as they are. */
    private static double floored(double wait, double floor) {
        return Double.isNaN(wait) || wait == Double.MAX_VALUE ? wait : Math.max(wait, floor);
    }

    /**
     * The quoted opening of the nth unit already on a site. Earlier priority
     * work keeps its whole wait, and this site's existing crew weight stays
     * with it. Reads the same first-group, priority and overtime arithmetic
     * as siteMonths(), with only the target's points changed (HW1).
     */
    public double siteUnitMonths(BuildingsTemplate t, long units, double siteOutput) {
        BuildingsStacks s = t == null ? null : getStack(t);
        if (s == null || s.getUnderConstruction() <= 0 || units <= 0) return 0;
        if (!(siteOutput > 0)) return Double.NaN;
        long on = s.getUnderConstruction();
        double owed = Math.max(0, s.pointsOnSite() - s.getConstructionProgress());
        double points = Math.max(0, s.pointsOfFirst(Math.min(units, on))
                - s.getConstructionProgress());
        if (!(points > 0) || !(owed > 0)) return 0;
        String key = ConstructionControl.keyOf(t);
        double[] mine = {weightOf(t, on), points};
        double wait;
        if (firstOn(null, 0)) wait = floored(firstWait(key, mine, false, false, siteOutput), unitFloor(s, units, 0));
        else if (handOn(key)) wait = floored(handWait(key, mine, false, siteOutput), unitFloor(s, units, 0));
        else wait = floored(crewWait(t, 0, 0, siteOutput) * points / owed, unitFloor(s, units, 0));
        return wait == Double.MAX_VALUE ? Double.NaN : priorityWait(wait, siteOutput);
    }

    /**
     * The first `units` on a site's own build-time clock (PW2), with `more` ordered: floorWait()'s monthly cap, shrinking as
     * completed units leave; preparation stays in the crews' wait. Zero for a building with no build time (SW2, SW4).
     */
    private static double unitFloor(BuildingsStacks s, long units, long more) {
        return unitFloor(s, units, more, Math.max(0, more) * (double) s.getBuilding().getConstructionPoints());
    }

    /** The future lot's own points, with equipment left off counted once; preparation does not raise its cap. */
    private static double unitFloor(BuildingsStacks s, long units, long more, double added) {
        BuildingsTemplate t = s.getBuilding();
        return siteFloor(t, s, Math.max(0, more), Math.max(0, added),
                Math.max(0, s.getConstructionProgress()), Math.min(units, s.getUnderConstruction()));
    }

    /**
     * What siteUnitMonths() reads that can be read cheaply, as values a later stamp equals only if none of it has moved
     * (AP1: WorksValue holds the site's completion schedule while the stamp holds): each stack on site, its buildings,
     * progress, points and whose order it is; the player's hand (the order, the rushes and their months, the cancels,
     * the demolitions, the pavings); the builders-first switch, the dead waiting and the priority work. The output on
     * site is the caller's argument, and the caller stamps it. What it cannot read cheaply, the builders' staffing
     * behind goesFirst(), moves inside one pass only through what is on site, which it holds.
     */
    java.util.List<Object> siteStamp() {
        java.util.List<Object> s = new java.util.ArrayList<>();
        for (BuildingsStacks st : stacks) {
            if (st.getUnderConstruction() <= 0) continue;
            s.add(st.getBuilding());
            s.add(st.getUnderConstruction());
            s.add(st.getConstructionProgress());
            s.add(st.pointsOnSite());
            s.add(st.isCitysOwn());
        }
        s.add(control.isPrioritySet());
        s.add(new java.util.ArrayList<>(control.savedOrder()));
        for (ConstructionControl.Rush r : control.rushes()) {
            s.add(r.key);
            s.add(r.on);
            s.add(r.months);
        }
        s.add(new java.util.ArrayList<>(control.cancelling()));
        for (ConstructionControl.Demolition d : control.demolitions()) {
            s.add(d.key());
            s.add(d.owed());
        }
        s.add(control.paving());
        s.add(buildersFirstOn);
        s.add(unburiedNow());
        s.add(waterShortNow());
        s.add(waterFirst());
        s.add(priorityPoints());
        return s;
    }

    /** Completion of currently pending units after one additional city order, with its full preparation points. */
    public double siteUnitMonthsAfter(BuildingsTemplate t, long units, double siteOutput,
                                      BuildingsTemplate additional, long quantity, double additionalPoints) {
        if (additional == null || quantity <= 0) return siteUnitMonths(t, units, siteOutput);
        BuildingsStacks stack = t == null ? null : getStack(t);
        if (stack == null || stack.getUnderConstruction() <= 0 || units <= 0) return 0;
        if (!(siteOutput > 0)) return Double.NaN;
        long on = stack.getUnderConstruction();
        double firstPoints = stack.pointsOfFirst(Math.min(units, on)) - stack.getConstructionProgress();
        if (additional == t) firstPoints += additionalPoints - quantity * (double) t.getConstructionPoints();
        firstPoints = Math.max(0, firstPoints);
        if (!(firstPoints > 0)) return 0;
        long after = (long) on + (additional == t ? quantity : 0);
        double[] mine = {weightOf(t, after), firstPoints};
        String key = ConstructionControl.keyOf(t);
        double wait;
        java.util.Map<String, double[]> projected = quotedSites(additional, quantity, additionalPoints);
        double floor = additional == t ? unitFloor(stack, units, quantity,
                Math.min(quantity * (double) t.getConstructionPoints(), Math.max(0, additionalPoints))) : unitFloor(stack, units, 0);
        if (!buildersFirstAfter(projected, additional, quantity).isEmpty())
            wait = floored(firstWait(key, mine, false, false, siteOutput, additional, quantity, additionalPoints), floor);
        else if (handOn(key) || unburiedNow() > 0 && servesTheDead(additional) || waterRuleOn() && treatsWater(additional))
            wait = floored(handWait(key, mine, false, siteOutput, additional, quantity, additionalPoints), floor);
        else {
            double totalWeight = 0;
            for (double[] site : projected.values()) totalWeight += site[0];
            java.util.Map<String, Double> rates = cappedWaitRates(projected, key, siteOutput, additional, quantity, additionalPoints);
            wait = floored(mine[0] > 0 ? rates == null ? firstPoints * totalWeight / (siteOutput * mine[0])
                    : firstPoints / rates.get(key) : Double.NaN, floor);
        }
        return wait == Double.MAX_VALUE ? Double.NaN : priorityWait(wait, siteOutput);
    }

    /** A prefix of the combined old and prospective city site: full batch crew load and queue ahead, and the shared prefix clock. */
    public double cityOrderUnitMonths(BuildingsTemplate t, long quantity, long unit, double siteOutput,
                                      double points, double ownPoints) {
        if (t == null || quantity < 1 || unit < 1) return 0;
        if (!(siteOutput > 0)) return Double.NaN;
        BuildingsStacks stack = getStack(t);
        long on = stack == null ? 0 : Math.max(0, stack.getUnderConstruction());
        unit = Math.min(unit, on + quantity);
        double progress = on > 0 ? stack.getConstructionProgress() : 0;
        ownPoints = Math.max(0, ownPoints);
        points = Math.max(ownPoints, points);
        double target = Math.max(0, (on > 0 ? stack.pointsOfFirst(Math.min(unit, on)) : 0) - progress
                + points - ownPoints + ownPoints * Math.max(0, unit - on) / quantity);
        double[] mine = { weightOf(t, on + quantity), target };
        String key = ConstructionControl.keyOf(t);
        java.util.Map<String, double[]> projected = quotedSites(t, quantity, points);
        double floor = siteFloor(t, stack, quantity, ownPoints, Math.max(0, progress), unit);
        double wait;
        if (!buildersFirstAfter(projected, t, quantity).isEmpty())
            wait = firstWait(key, mine, on == 0, true, siteOutput, t, quantity, points);
        else if (joined(t, quantity, points) != null)
            wait = handWait(key, mine, on == 0, siteOutput, t, quantity, points);
        else {
            double totalWeight = 0;
            for (double[] site : projected.values()) totalWeight += site[0];
            java.util.Map<String, Double> rates = cappedWaitRates(projected, key, siteOutput, t, quantity, points);
            wait = mine[0] > 0 ? rates == null ? target * totalWeight / (siteOutput * mine[0])
                    : target / rates.get(key) : Double.NaN;
        }
        return wait == Double.MAX_VALUE ? Double.NaN : priorityWait(floored(wait, floor), siteOutput);
    }

    /** The competing weight for a new ordinary site. NaN when the city can put a group ahead of it. */
    double ordinaryNewSiteOtherWeight(BuildingsTemplate t) {
        if (isOnSite(t) || control.isPrioritySet() || priorityPoints() > 0 || unburiedNow() > 0 || waterRuleOn()
                || addsToTheBuilders(t)) return Double.NaN;
        if (buildersFirstOn)
            for (BuildingsStacks stack : stacks)
                if (stack.getUnderConstruction() > 0 && addsToTheBuilders(stack.getBuilding())) return Double.NaN;
        double weight = 0;
        for (double[] site : quotedSites(null, 0, 0).values()) weight += site[0];
        return weight;
    }

    /**
     * The soonest the first `units` on t's site can open with part of the site handed to the foreign crews (FC2b, G. ABROAD;
     * REV-PW9-G 5): the city's crews build no more of a site than it owes less the part abroad (homeOwedOf()), so the points of
     * those units past that wait for the foreign crews, at the pace struck at the handover (advanceConstruction()) - the rule
     * Game.sitePaceMonths() reads for the whole site (REV-ASH1 4). Infinite where they are owed and the pace is nothing; 0 for a
     * site with none handed, or units the city's part covers. A floor for the crews' quotes (siteUnitMonths(),
     * siteUnitMonthsAfter()), which time all of a site's points at the city's crews' share.
     */
    public double abroadUnitFloor(BuildingsTemplate t, long units) {
        BuildingsStacks s = t == null ? null : getStack(t);
        if (s == null || s.getUnderConstruction() <= 0 || units <= 0) return 0;
        ConstructionControl.Abroad rec = control.abroadOf(ConstructionControl.keyOf(t));
        if (rec == null) return 0;
        double owed = Math.max(0, s.pointsOnSite() - s.getConstructionProgress());
        double abroad = Math.min(owed, Math.max(0, rec.owed));
        double points = Math.max(0, s.pointsOfFirst(Math.min(units, s.getUnderConstruction())) - s.getConstructionProgress());
        double past = points - (owed - abroad);
        if (!(past > 1e-9)) return 0;
        return rec.pace > 0 ? past / rec.pace : Double.POSITIVE_INFINITY;
    }

    /**
     * Months n buildings of t would take if the city ordered them now: with
     * no order set and no rush on t's site, waitFor() exactly - the quote's
     * wait since 0.7.17; otherwise as the hand times it, the order joining
     * t's site where it stands, or a new city site at the bottom of the
     * order. MAX_VALUE with no output.
     */
    public double cityOrderWait(BuildingsTemplate t, long quantity, double siteOutput) {
        return cityOrderWait(t, quantity, 0, siteOutput);
    }

    /** ...with `extraPoints` more owed on its site than its buildings' own (ET2: a foothill pad's preparation, SitePreparation); cityOrderWait() exactly for none. */
    public double cityOrderWait(BuildingsTemplate t, long quantity, double extraPoints, double siteOutput) {
        if (t == null || quantity < 1) return 0;
        if (!(siteOutput > 0)) return Double.MAX_VALUE;
        double points = orderPoints(t, quantity, extraPoints);
        // ...the first group's, with a depot served first on site or a depot
        // quoted that would be (0.7.130).
        if (firstOn(t, quantity)) {
            return priorityWait(floored(firstWait(ConstructionControl.keyOf(t), withMore(t, quantity, points),
                    !isOnSite(t), true, siteOutput), floorWait(t, quantity, extraPoints)), siteOutput);
        }
        double[] mine = joined(t, quantity, points);
        if (mine == null) return waitFor(t, quantity, extraPoints, siteOutput);
        // ...and no sooner than its build time allows (PW2), as siteMonths() times it once placed (REV-SW2-C).
        return priorityWait(floored(handWait(ConstructionControl.keyOf(t), mine, !isOnSite(t), siteOutput), floorWait(t, quantity, extraPoints)), siteOutput);
    }

    /**
     * Months a shell of n buildings owing `owedPoints` would take if it were
     * restarted now (0.7.22), beside whatever of it is on site already: by
     * the rule as waitFor() times an order, or as the hand times it, as
     * cityOrderWait(). MAX_VALUE with no output.
     */
    public double restartWait(BuildingsTemplate t, long n, double owedPoints, double siteOutput) {
        return restartWait(t, n, owedPoints, siteOutput, t == null ? 0 : Math.max(0, n) * (double) t.getConstructionPoints());
    }

    /** A fitted shell's own points before progress, supplied by Game.shellPoints (R1e, REV-SW3). */
    public double restartWait(BuildingsTemplate t, long n, double owedPoints, double siteOutput, double ownPoints) {
        if (!(siteOutput > 0)) return Double.MAX_VALUE;
        if (t == null || n < 1 || !(owedPoints > 0)) return 0;
        double floor = shellFloor(t, n, owedPoints, ownPoints);
        if (firstOn(t, n)) return priorityWait(floored(firstWait(ConstructionControl.keyOf(t), aShells(withMore(t, n, owedPoints)), !isOnSite(t), true, siteOutput), floor), siteOutput);
        double[] mine = joined(t, n, owedPoints);
        if (mine == null) return siteMonthsWith(t, n, owedPoints, siteOutput, ownPoints);
        return priorityWait(floored(handWait(ConstructionControl.keyOf(t), aShells(mine), !isOnSite(t), siteOutput), floor), siteOutput);
    }

    /** A restarted shell keeps the build time of its unbuilt buildings; preparation stays in the crews' wait (SW4). */
    private double shellFloor(BuildingsTemplate t, long n, double owedPoints, double ownPoints) {
        BuildingsStacks s = getStack(t);
        boolean on = s != null && s.getUnderConstruction() > 0;
        double added = Math.max(0, ownPoints);
        double progress = (on ? Math.max(0, s.getConstructionProgress()) : 0) + Math.max(0, added - owedPoints);
        return siteFloor(t, s, n, added, progress, (on ? s.getUnderConstruction() : 0) + n);
    }

    /** A site with a shell's buildings on it, marked: the points built of them are its site's, off its front, where an order's left off are each building's (waterFirst()). */
    private static double[] aShells(double[] site) { return new double[] { site[0], site[1], 1 }; }

    private boolean isOnSite(BuildingsTemplate t) {
        BuildingsStacks s = getStack(t);
        return s != null && s.getUnderConstruction() > 0;
    }

    /**
     * What t's site would be with n more of it owing `owed` more points on it
     * - {its crew's weight, its points owed} - when the player's hand times
     * it: a city site (or none, which the city's order would make one) while
     * an order is set, or a rushed one, or while the dead wait one that
     * serves them or waits behind the death care on site (0.7.129), or while
     * water is short one that would be served first for it or waits behind
     * the works on site that are (SW2). Null when the rule times it.
     */
    private double[] joined(BuildingsTemplate t, long n, double owed) {
        BuildingsStacks s = getStack(t);
        boolean onSite = s != null && s.getUnderConstruction() > 0;
        if (onSite && !s.isCitysOwn()) return null;
        String key = ConstructionControl.keyOf(t);
        // ...or the dead wait, and it serves them or waits behind the death care on site (0.7.129).
        boolean deadFirst = unburiedNow() > 0 && (servesTheDead(t) || !deathCareFirst().isEmpty());
        double[] with = withMore(t, n, owed);
        // ...or water is short, and it waits behind the works on site that treat it or would be one served first (SW2).
        boolean waterFirst = waterRuleOn() && !waterFirst().isEmpty();
        if (!waterFirst && waterRuleOn() && treatsWater(t)) {
            java.util.Map<String, double[]> by = quotedSites(null, 0, 0);
            by.put(key, with);
            waterFirst = !waterFirst(citySiteKeysWith(key), by, null, 0, 0).isEmpty();
        }
        if (!control.isPrioritySet() && !(onSite && control.isRushed(key)) && !deadFirst && !waterFirst) return null;
        return with;
    }

    /** Points owed on every site, demolitions included: everything owed. */
    public double pointsOwedOnSite() { return getRemainingConstructionPoints() + priorityPoints(); }

    /**
     * Months a demolition of `points` over n buildings would take if ordered
     * now, at today's queue (0.7.22): its own crew (demolitionWeight()) by
     * the rule held steady - and with the city's order set, behind
     * everything the city has on site, since a new site of the city's joins
     * the bottom of its order (handWait()). MAX_VALUE with no output.
     */
    public double waitForDemolition(long n, double points, double siteOutput) {
        if (!(siteOutput > 0)) return Double.MAX_VALUE;
        if (!(points > 0) || n < 1) return 0;
        ConstructionControl.Demolition probe = new ConstructionControl.Demolition();
        probe.buildings = n;
        probe.points = points;
        double[] mine = { demolitionWeight(probe), points };
        if (firstOn(null, 0)) return priorityWait(firstWait("D?", mine, true, true, siteOutput), siteOutput);
        return priorityWait(handWait("D?", mine, true, siteOutput), siteOutput);
    }

    /**
     * Months n buildings of t owing `owedPoints` would take if put on site
     * now - a shell restarted (0.7.22): beside whatever of it is on site
     * already, as waitFor() times an order. The rule's arithmetic; the
     * hand's is restartWait(). MAX_VALUE with no output.
     */
    public double siteMonthsWith(BuildingsTemplate t, long n, double owedPoints, double siteOutput) {
        return siteMonthsWith(t, n, owedPoints, siteOutput, t == null ? 0 : Math.max(0, n) * (double) t.getConstructionPoints());
    }

    /** A shell whose fitout leaves equipment off keeps only its actual own points in the floor (REV-SW3). */
    public double siteMonthsWith(BuildingsTemplate t, long n, double owedPoints, double siteOutput, double ownPoints) {
        double wait = siteMonthsWithRaw(t, n, owedPoints, siteOutput);
        return priorityWait(t == null || n < 1 || !(owedPoints > 0) ? wait : floored(wait, shellFloor(t, n, owedPoints, ownPoints)), siteOutput);
    }

    private double siteMonthsWithRaw(BuildingsTemplate t, long n, double owedPoints, double siteOutput) {
        if (!(siteOutput > 0)) return Double.MAX_VALUE;
        if (t == null || n < 1 || !(owedPoints > 0)) return 0;
        if (firstOn(t, n)) return firstWait(ConstructionControl.keyOf(t), withMore(t, n, owedPoints), !isOnSite(t), false, siteOutput);
        // The same rule as once resumed, including the other sites' capped shares (REV-SW3).
        return ruleWait(t, n, owedPoints - n * (double) t.getConstructionPoints(), siteOutput);
    }

    /** Full pending crew weights and points after one quoted additional city order. */
    private java.util.Map<String, double[]> quotedSites(BuildingsTemplate additional, long quantity, double points) {
        java.util.Map<String, double[]> by = new java.util.LinkedHashMap<>();
        for (BuildingsStacks s : stacks) {
            long on = s.getUnderConstruction();
            if (on <= 0) continue;
            double o = Math.max(0, s.pointsOnSite() - s.getConstructionProgress());
            by.put(ConstructionControl.keyOf(s.getBuilding()), new double[] { weightOf(s.getBuilding(), on), o });
        }
        for (ConstructionControl.Demolition site : control.demolitions()) {
            by.put(site.key(), new double[] { site.owed() > 0 ? demolitionWeight(site) : 0, site.owed() });
        }
        if (additional != null && quantity > 0) {
            String extraKey = ConstructionControl.keyOf(additional);
            BuildingsStacks stack = getStack(additional);
            long on = stack == null ? 0 : Math.max(0, stack.getUnderConstruction());
            double owed = by.containsKey(extraKey) ? by.get(extraKey)[1] : 0;
            by.put(extraKey, new double[] {weightOf(additional, (long) on + quantity), owed + Math.max(0, points)});
        }
        return by;
    }

    /**
     * THE HAND'S ARITHMETIC: every site on site, its crew's weight and its
     * points owed - `key`'s replaced by `mine` when it is given, and added at
     * the bottom of the city's order when it is a new site of the city's -
     * then the key's months by the rule held steady, or, a city site while an
     * order is set, everything ahead of it in the order and itself over the
     * city's share; a rushed site at each coming month's overtime factor.
     * While the dead wait (0.7.129) the city's death care heads the order -
     * a death-care site is timed as the order times its top, with or
     * without the player's - and with no order set, any other city site
     * waits for the death care's points at the city's pace, then by the rule.
     * While water is short and no order is set (SW2) the works served first
     * come after the death care, and every other city site after them.
     * NaN when its pace is nothing; MAX_VALUE past a hundred years.
     */
    private double handWait(String key, double[] mine, boolean isNew, double siteOutput) {
        return handWait(key, mine, isNew, siteOutput, null, 0, 0);
    }

    private double handWait(String key, double[] mine, boolean isNew, double siteOutput,
                            BuildingsTemplate additional, long quantity, double points) {
        java.util.Map<String, double[]> by = quotedSites(additional, quantity, points);
        if (mine != null) by.put(key, mine);
        double[] me = by.get(key);
        if (me == null || !(me[1] > 0)) return 0;
        double total = 0;
        for (double[] v : by.values()) total += v[0];
        java.util.List<String> city = citySiteKeysWith(isNew ? key : null,
                additional != null && quantity > 0 ? ConstructionControl.keyOf(additional) : null);
        // While the dead wait, the city's death care heads its order (0.7.129); and while water is short its works come next (SW2).
        java.util.List<String> dead = deathCareAmong(city);
        java.util.Map<String, Double> water = waterFirst(city, by, additional, quantity, points);
        java.util.Map<String, Double> rates = cappedWaitRates(by, key, siteOutput, additional, quantity, points);
        double cityPace = 0;
        if (rates != null) for (String k : city) cityPace += rates.getOrDefault(k, 0.0);
        double months;
        if (city.contains(key) && (control.isPrioritySet() || dead.contains(key))) {
            double cityWeight = 0;
            for (String k : city) { double[] v = by.get(k); if (v != null) cityWeight += v[0]; }
            double pace = rates == null ? siteOutput * cityWeight / total : cityPace;
            if (!(pace > 0)) return Double.NaN;
            months = queuedWait(firstTheDead(control.effectiveOrder(city), dead), by, key, pace, additional, quantity, points);
        } else if (city.contains(key) && (!dead.isEmpty() || !water.isEmpty())) {
            // With no order set, a city site behind the death care: the death
            // care's points at the city's pace, which it takes whole until it
            // is done, and then its own by the rule held steady - and behind
            // the water works served first (SW2) as behind the death care.
            double cityWeight = 0, deadOwed = 0;
            for (String k : city) { double[] v = by.get(k); if (v != null) cityWeight += v[0]; }
            for (String k : dead) { double[] v = by.get(k); if (v != null) deadOwed += v[1]; }
            double pace = rates == null ? siteOutput * cityWeight / total : cityPace;
            if (!(pace > 0) || !(me[0] > 0)) return Double.NaN;
            months = behindTheFirst(key, me[1], deadOwed, water) / pace
                    + (rates == null ? restOf(key, me[1], water) * total / (siteOutput * me[0]) : restOf(key, me[1], water) / rates.get(key));
        } else {
            if (!(me[0] > 0)) return Double.NaN;
            months = rates == null ? me[1] * total / (siteOutput * me[0]) : me[1] / rates.get(key);
        }
        return onOvertime(key, me[1], months, isNew, city);
    }

    /** A site's monthly cap in this quotation; preparation is crews' work, equipment left off is not (SW4). */
    private double quotedCap(String key, double owed, BuildingsTemplate additional, long quantity, double points) {
        int id = ConstructionControl.templateIdOf(key);
        BuildingsTemplate t = id < 0 ? null : getTemplate(id);
        if (t == null || t.buildMonths() <= 0) return Double.MAX_VALUE;
        BuildingsStacks s = getStack(t);
        boolean on = s != null && s.getUnderConstruction() > 0;
        double own = on ? s.pointsOnSite() : 0, preparation = on ? Math.max(0, -s.getConstructionProgress()) : 0;
        if (t == additional && quantity > 0) {
            double ordered = quantity * (double) t.getConstructionPoints();
            own += Math.min(ordered, Math.max(0, points));
            preparation += Math.max(0, points - ordered);
        }
        return capped(owed, monthCap(t, own) + preparation);
    }

    /**
     * The city's held pool through its prefix: a capped site ahead takes its cap and leaves the rest for the next (REV-SW3).
     * Pure scalar phases, with no site or order advanced. Own crew/cap changes beyond this held projection remain SW5.
     */
    private double queuedWait(java.util.List<String> order, java.util.Map<String, double[]> by, String key, double pace,
            BuildingsTemplate additional, long quantity, double points) {
        int target = order.indexOf(key);
        if (target < 0 || !(pace > 0)) return Double.NaN;
        double[] owed = new double[target + 1], caps = new double[target + 1], rate = new double[target + 1];
        double ahead = 0;
        boolean held = false;
        for (int i = 0; i <= target; i++) {
            double[] v = by.get(order.get(i));
            owed[i] = v == null ? 0 : Math.max(0, v[1]);
            ahead += owed[i];
            caps[i] = i == target ? Double.MAX_VALUE : quotedCap(order.get(i), owed[i], additional, quantity, points);
            if (owed[i] > 0 && caps[i] < pace) held = true;
        }
        if (!held) return ahead / pace; // preserve the uncapped queue's arithmetic
        double elapsed = 0;
        for (int phase = 0; phase <= target && owed[target] > 0; phase++) {
            double left = pace, next = Double.MAX_VALUE;
            int completed = -1;
            for (int i = 0; i <= target; i++) {
                rate[i] = owed[i] > 0 ? Math.min(left, caps[i]) : 0;
                left -= rate[i];
                if (rate[i] > 0 && owed[i] / rate[i] < next) {
                    next = owed[i] / rate[i];
                    completed = i;
                }
            }
            if (completed < 0) return Double.NaN;
            if (completed == target) return elapsed + next;
            for (int i = 0; i <= target; i++) owed[i] = Math.max(0, owed[i] - next * rate[i]);
            owed[completed] = 0;
            elapsed += next;
        }
        return elapsed;
    }

    /** Rule-held rates with the other sites' build-time caps, as ruleWait counts them; null preserves its uncapped arithmetic (SW4). */
    private java.util.Map<String, Double> cappedWaitRates(java.util.Map<String, double[]> by, String key,
            double output, BuildingsTemplate additional, long quantity, double points) {
        java.util.List<String> cappedSites = new java.util.ArrayList<>();
        java.util.Map<String, Double> caps = new java.util.HashMap<>();
        double weights = 0;
        for (java.util.Map.Entry<String, double[]> e : by.entrySet()) {
            String k = e.getKey();
            double[] v = e.getValue();
            weights += v[0];
            if (k.equals(key) || !(v[0] > 0)) continue;
            double cap = quotedCap(k, v[1], additional, quantity, points);
            if (cap == Double.MAX_VALUE) continue;
            caps.put(k, cap);
            cappedSites.add(k);
        }
        cappedSites.sort(java.util.Comparator.comparingDouble(k -> caps.get(k) / by.get(k)[0]));
        java.util.Map<String, Double> rates = new java.util.HashMap<>();
        double left = output;
        for (String k : cappedSites) {
            double w = by.get(k)[0], cap = caps.get(k);
            if (!(left / weights * w > cap)) break;
            rates.put(k, cap);
            left -= cap;
            weights -= w;
        }
        if (rates.isEmpty()) return null;
        for (java.util.Map.Entry<String, double[]> e : by.entrySet())
            rates.putIfAbsent(e.getKey(), weights > 0 ? left * e.getValue()[0] / weights : 0);
        return rates;
    }

    /** A wait worked on overtime when the site is a rushed city site on site: the same pace, at each coming month's factor; the wait itself otherwise. */
    private double onOvertime(String key, double owed, double months, boolean isNew, java.util.List<String> city) {
        if (isNew || !control.isRushed(key) || !city.contains(key) || !(months > 0)) return months;
        double pace = owed / months, left = owed;
        int from = control.monthsOnOvertime(key);
        for (int m = 1; m <= 1200; m++) {
            double step = pace * ConstructionControl.overtimeOutput(from + m);
            if (step >= left) return m - 1 + left / step;
            left -= step;
        }
        return Double.MAX_VALUE;
    }

    /** Whether a wait is the first group's (0.7.130): a depot of the builders' on site served first, or `quantity` more of `t` that would be. */
    private boolean firstOn(BuildingsTemplate t, long quantity) {
        if (!buildersFirstOn) return false;
        if (!buildersOwnOnSite().isEmpty()) return true;
        return quantity > 0 && goesFirst(t, quantity);
    }

    /** Builders promoted by the complete prospective queue, including depots starved only by the additional reserve. */
    private java.util.Set<String> buildersFirstAfter(java.util.Map<String, double[]> projected,
                                                    BuildingsTemplate additional, long quantity) {
        java.util.Set<String> group = new java.util.HashSet<>();
        for (String key : projected.keySet()) {
            int id = ConstructionControl.templateIdOf(key);
            BuildingsTemplate t = id < 0 ? null : getTemplate(id);
            if (goesFirst(t, t == additional ? quantity : 0, projected)) group.add(key);
        }
        return group;
    }

    /** t's site with n more of it owing `owed` more points on it: {its crew's weight, its points owed}. */
    private double[] withMore(BuildingsTemplate t, long n, double owed) {
        BuildingsStacks s = getStack(t);
        long on = s == null ? 0 : Math.max(0, s.getUnderConstruction());
        double aheadOwed = on > 0 ? Math.max(0, s.pointsOnSite() - s.getConstructionProgress()) : 0;
        return new double[] { weightOf(t, (long) on + n), aheadOwed + owed };
    }

    /**
     * THE FIRST GROUP'S ARITHMETIC (0.7.130): every site on site with its
     * crew's weight and its points owed - `key`'s replaced by `mine` when it
     * is given, a new one added - and the first group: the builders' own
     * sites, and while the dead wait the city's death care (with `key` among
     * them when it is one; a new site is the city's when `cityOrder`). Then a
     * site of the group by the crews' rule among the group held steady - its
     * points over its weight's share of the whole month; any other, the
     * group's points at the month's whole pace and then its own as it waits
     * among the rest: by the rule, or a city site while the player's order
     * is set, everything of the city's ahead of it in the order over the
     * city's share of the rest, or behind the water works served first while
     * water is short (SW2); a rushed one at each coming month's overtime
     * factor. NaN when its pace is nothing; MAX_VALUE past a hundred years.
     */
    private double firstWait(String key, double[] mine, boolean isNew, boolean cityOrder, double siteOutput) {
        return firstWait(key, mine, isNew, cityOrder, siteOutput, null, 0, 0);
    }

    private double firstWait(String key, double[] mine, boolean isNew, boolean cityOrder, double siteOutput,
                             BuildingsTemplate additional, long quantity, double points) {
        if (!(siteOutput > 0)) return Double.NaN;
        java.util.Map<String, double[]> by = quotedSites(additional, quantity, points);
        boolean prospective = additional != null && quantity > 0;
        java.util.Set<String> group = prospective ? buildersFirstAfter(by, additional, quantity) : new java.util.HashSet<>();
        if (!prospective) for (BuildingsStacks stack : stacks)
            if (stack.getUnderConstruction() > 0 && goesFirst(stack.getBuilding(), 0))
                group.add(ConstructionControl.keyOf(stack.getBuilding()));
        if (mine != null) {
            by.put(key, mine);
            if (!prospective) {
                // ...a depot among them when the city could staff all of it: its
                // buildings, read back off its crew's weight (weightOf()).
                int id = ConstructionControl.templateIdOf(key);
                BuildingsTemplate t = id < 0 ? null : getTemplate(id);
                BuildingsStacks st = t == null ? null : getStack(t);
                long n = t == null ? 0 : Math.round(mine[0] / Math.pow(t.getConstructionPoints(), CREW_SCALE_EXPONENT));
                group.remove(key);
                if (goesFirst(t, n - (st == null ? 0 : Math.max(0, st.getUnderConstruction())))) group.add(key);
            }
        }
        double[] me = by.get(key);
        if (me == null || !(me[1] > 0)) return 0;
        java.util.List<String> city = citySiteKeysWith(isNew && cityOrder ? key : null,
                additional != null && quantity > 0 ? ConstructionControl.keyOf(additional) : null);
        group.addAll(deathCareAmong(city));
        java.util.List<String> others = new java.util.ArrayList<>(city);
        others.removeAll(group);
        java.util.Map<String, Double> water = waterFirst(others, by, additional, quantity, points);
        double groupWeight = 0, groupOwed = 0, restWeight = 0;
        java.util.Map<String, double[]> firstSites = new java.util.LinkedHashMap<>(), restSites = new java.util.LinkedHashMap<>();
        for (java.util.Map.Entry<String, double[]> e : by.entrySet()) {
            String k = e.getKey();
            if (group.contains(k)) {
                groupWeight += e.getValue()[0];
                groupOwed += e.getValue()[1];
                firstSites.put(k, e.getValue());
            } else {
                restWeight += e.getValue()[0];
                restSites.put(k, e.getValue());
            }
        }
        java.util.Map<String, Double> rates = cappedWaitRates(group.contains(key) ? firstSites : restSites,
                key, siteOutput, additional, quantity, points);
        double cityPace = 0;
        if (rates != null) for (String k : city) if (!group.contains(k)) cityPace += rates.getOrDefault(k, 0.0);
        double months;
        if (group.contains(key)) {
            if (!(me[0] > 0)) return Double.NaN;
            months = rates == null ? me[1] * groupWeight / (siteOutput * me[0]) : me[1] / rates.get(key);
        } else if (city.contains(key) && control.isPrioritySet()) {
            double cityWeight = 0;
            for (String k : city) { double[] v = by.get(k); if (v != null && !group.contains(k)) cityWeight += v[0]; }
            java.util.List<String> order = new java.util.ArrayList<>(control.effectiveOrder(city));
            order.removeAll(group);
            double pace = rates != null ? cityPace : restWeight > 0 ? siteOutput * cityWeight / restWeight : 0;
            if (!(pace > 0)) return Double.NaN;
            months = groupOwed / siteOutput + queuedWait(order, restSites, key, pace, additional, quantity, points);
        } else if (city.contains(key) && !water.isEmpty()) {
            // ...behind the water works served first out of the city's part of the rest (SW2).
            double cityWeight = 0;
            for (String k : city) { double[] v = by.get(k); if (v != null && !group.contains(k)) cityWeight += v[0]; }
            double pace = rates != null ? cityPace : restWeight > 0 ? siteOutput * cityWeight / restWeight : 0;
            if (!(pace > 0) || !(me[0] > 0)) return Double.NaN;
            months = groupOwed / siteOutput + behindTheFirst(key, me[1], 0, water) / pace
                    + (rates == null ? restOf(key, me[1], water) * restWeight / (siteOutput * me[0]) : restOf(key, me[1], water) / rates.get(key));
        } else {
            if (!(me[0] > 0) || !(restWeight > 0)) return Double.NaN;
            months = groupOwed / siteOutput
                    + (rates == null ? me[1] * restWeight / (siteOutput * me[0]) : me[1] / rates.get(key));
        }
        return onOvertime(key, me[1], months, isNew, city);
    }

    /* ---------------------------------------------------------------------
       THE POSTS A SECTOR OFFERS (0.7.17, revised to Jerus's answer): the
       builders lay off crews their work does not need
       (sectors.Construction, THE CREWS THE WORK NEEDS), so the posts the
       labour market is offered are fewer than their depots have. Both counts
       of those posts - the city's (getTotalJobs()) and the sector's own wage
       bill (Construction.updateWages()) - take the same whole number per
       job type through postsOffered(), or the households would be paid for
       posts no employer pays for. A sector the hook says nothing about
       offers every post.

       ...AND BY JOB TYPE SINCE FR2 (2026-10-18): Freight's Truck Depots offer
       a driver's post for each truck they keep, not for each place in the
       yard (sectors.Haulage.strikeDrivers()), and the drivers are one tier of
       the sector's posts, so its share is a job type's. The builders' share
       is every type's, as it was.
       --------------------------------------------------------------------- */

    /** The share of a sector's posts of a job type it offers this month; null offers every post. */
    private java.util.function.ToDoubleBiFunction<String, JobType> offeredShare;

    /** A share for every job type of a sector alike (the builders'). */
    public void setOfferedShare(java.util.function.ToDoubleFunction<String> offeredShare) {
        this.offeredShare = offeredShare == null ? null : (sector, type) -> offeredShare.applyAsDouble(sector);
    }

    /** ...and one a job type at a time (FR2: Freight's drivers). */
    public void setOfferedShareByType(java.util.function.ToDoubleBiFunction<String, JobType> offeredShare) {
        this.offeredShare = offeredShare;
    }

    /** The whole posts offered of a job type's posts at a share: rounded once, the same way everywhere. */
    public static long postsOffered(long posts, double share) {
        if (!(share < 1)) return posts;
        return Math.round(posts * Math.max(0, share));
    }

    /** A sector's share of its posts of a job type on offer: 1 without the hook. */
    public double offeredShareOf(String sector, JobType type) {
        if (offeredShare == null || sector == null) return 1;
        double share = offeredShare.applyAsDouble(sector, type);
        return share >= 0 ? Math.min(1, share) : 1;
    }

    /**
     * The posts a sector offers this month, per job type - the posts of the
     * buildings it owns at its share of each, and the crews it works for the
     * city (the ports', FR3) whole: a lay-off is struck on a sector's own
     * buildings, as getPostsWithheld() counts it.
     */
    public long[] getPostsOfferedBySector(String sector) {
        long[] posts = getJobArrayBySector(sector);
        long[] crews = getCrewArrayBySector(sector);
        JobType[] types = JobType.values();
        for (int i = 0; i < posts.length; i++) {
            posts[i] = postsOffered(posts[i] - crews[i], offeredShareOf(sector, types[i])) + crews[i];
        }
        // ...the city's sector also lacks the grid units' posts the wires' load does not call for (ASH1, THE GRID UNITS' POSTS).
        if (isGridSector(sector)) for (int i = 0; i < posts.length; i++) posts[i] -= gridWithheld(gridPosts(types[i]));
        return posts;
    }

    /**
     * Clears progress a stack carries past what it owes - all of it on a
     * stack with nothing on site - and says how many points that was (0.7.17).
     *
     * FOR THE LOAD PATH. A save written before every building got a crew can
     * carry output parked on a stack: the equal share per type gave a
     * one-building order far more than it owed, and the stack kept the rest
     * as progress. Under the rule it could never have been built up, so it
     * is not kept. It MOVES NO MONEY: material is drawn and contracts are
     * earned by a stack on the points it is owed (BuildingsStacks
     * .advanceConstruction() caps both at them), so parked points drew no
     * material, earned no revenue and are in no contract; the order book,
     * the work-in-progress valuation and the audit's pools never read
     * progress. Only points go.
     */
    public double clearBankedProgress() {
        double cleared = 0;
        for (BuildingsStacks stack : stacks) cleared += stack.clearBankedProgress();
        return cleared;
    }

    public double takeRevenueDue() {
        double d = revenueDue;
        revenueDue = 0;
        return d;
    }

    /** ...and payer by payer (0.7.19): each order's share of the month's work, units and allowance. See BuildingsStacks.Contract. */
    private final java.util.List<BuildingsStacks.Due> contractsDue = new java.util.ArrayList<>();

    public java.util.List<BuildingsStacks.Due> takeContractsDue() {
        java.util.List<BuildingsStacks.Due> d = new java.util.ArrayList<>(contractsDue);
        contractsDue.clear();
        return d;
    }

    /** One building type and how many of it opened this month. */
    public static final class Completion {

        public final String building;
        public final long quantity;
        /** This one completion delivers quantity times this mix; null for non-housing. */
        public final HousingRecipe housingRecipe;
        /** Of those, the ones no order fitted out (loose on site, BuildingsStacks): what they come with is decided at the finish (R1e). */
        public final long loose;
        /** ...and of the rest, how many came without each piece, by id, as their orders froze them: unmodifiable (R1e). */
        public final java.util.Map<String, Long> without;
        /** Legacy fit at the start of its opening pass, before newer lots from this stack finish. */
        final java.util.Set<String> looseFit;

        /** `quantity` opened, every one loose: a finish decided at the finish, as before R1e. */
        Completion(String building, long quantity) {
            this(building, quantity, quantity, java.util.Map.of());
        }

        Completion(String building, long quantity, long loose, java.util.Map<String, Long> without) {
            this(building, quantity, loose, without, null);
        }

        Completion(String building, long quantity, long loose, java.util.Map<String, Long> without, HousingRecipe housingRecipe) {
            this(building, quantity, loose, without, housingRecipe, null);
        }

        Completion(String building, long quantity, long loose, java.util.Map<String, Long> without, HousingRecipe housingRecipe,
                   java.util.Set<String> looseFit) {
            this.housingRecipe = housingRecipe;
            this.building = building;
            this.quantity = quantity;
            this.loose = Math.max(0, Math.min(quantity, loose));
            this.looseFit = looseFit;
            this.without = without == null || without.isEmpty() ? java.util.Map.of()
                    : java.util.Collections.unmodifiableMap(new java.util.TreeMap<>(without));
        }
    }

    public void displayAllBuildings() {
        System.out.println("--- Aggregated Buildings ---");
        for (BuildingsStacks stack : stacks) {
            System.out.println(stack.getName() + " x" + stack.getQuantity()
                    + " (Under Construction: " + stack.getUnderConstruction() + ")");
        }
    }
    //getters

    /** How many finished buildings of this name the city has. */
    public long countByName(String name) {
        long total = 0;
        for (BuildingsStacks stack : stacks) {
            if (stack.getBuilding().getName().equals(name)) total += stack.getQuantity();
        }
        return total;
    }

    /**
     * How many of one named building are on site right now.
     *
     * Per NAME rather than per category, because the advisor's "already
     * building" guard is a question about the thing being ordered. Asked by
     * category, it told the bank planner that a city with a grocery store going
     * up was too busy to open a branch - which is how a city with $5.8B of loans
     * and no bank at all came to sit at the punitive rate for four thousand
     * months without ever ordering the building that would fix it.
     */
    public long underConstructionByName(String name) {
        long total = 0;
        for (BuildingsStacks stack : stacks) {
            if (stack.getBuilding().getName().equals(name)) total += stack.getUnderConstruction();
        }
        return total;
    }

    public BuildingsTemplate getTemplateByName(String name) {
        for (BuildingsTemplate t : templates) {
            if (t.getName().equalsIgnoreCase(name)) {
                return t;
            }
        }
        return null;
    }

    public long[] getTotalJobs() {
        // NOTE: this used to loop over `stacks` directly and never counted
        // `instances`, while getTotalJobs(JobType) below does include instances.
        // That meant this array and a per-type lookup could silently disagree.
        // Include instances as the per-type lookup does. The posts past the
        // buildings read the farms' horses: one live reading for this call,
        // not a complete sector walk for every job type (AP6).
        JobType[] jobTypes = JobType.values();
        long[] past = postsPast == null ? null : postsPast.get();
        long[] total = new long[jobTypes.length];
        for (int i = 0; i < jobTypes.length; i++) {
            total[i] = getTotalJobsAtEveryPost(jobTypes[i]) - getPostsWithheld(jobTypes[i])
                    + (past == null || i >= past.length ? 0 : past[i]);
        }
        return total;
    }

    /**
     * The stacks that currently have at least one building in progress, for the
     * construction panel in the UI. Returns a copy of the list, so callers can't
     * mutate the manager's stacks; the BuildingsStacks objects themselves are
     * live and read-only via their getters.
     */
    public List<BuildingsStacks> getStacksUnderConstruction() {
        List<BuildingsStacks> result = new ArrayList<>();
        for (BuildingsStacks stack : stacks) {
            if (stack.getUnderConstruction() > 0) {
                result.add(stack);
            }
        }
        return result;
    }

    /**
     * Construction points still owed on everything on site.
     *
     * Divided by the city's monthly output this is the queue length in months,
     * which is what tells the construction sector whether it is the bottleneck.
     */
    public double getRemainingConstructionPoints() {
        double total = 0;
        for (BuildingsStacks stack : stacks) {
            long building = stack.getUnderConstruction();
            if (building <= 0) continue;

            // progress is against the current unit only; the rest are untouched.
            total += stack.pointsOnSite() - stack.getConstructionProgress();
        }
        // ...and the city's demolitions on site (0.7.22), work like any other.
        for (ConstructionControl.Demolition site : control.demolitions()) total += site.owed();
        return Math.max(total, 0);
    }

    /**
     * Production capacity of one category that is ON SITE but not finished.
     *
     * SUPPLY THAT IS COMING, and leaving it out is what makes a sector build the
     * same shortage three times. The planner reads what the city PRODUCES,
     * decides it is short, and orders - and then does the same thing again next
     * month, because the plants it ordered are still going up and have not
     * started producing. Measured: food plants went 1 -> 3 -> 4 against a
     * shortage that one and a half would have covered, and the resulting glut
     * halved the local price, put the sector below cost, and retired the lot.
     *
     * A hog cycle, in the textbook sense, and the textbook cause: acting on a
     * price signal without counting the capacity your last decision already put
     * in the ground.
     */
    public double productionUnderConstruction(BuildingType category) {
        double total = 0;
        for (BuildingsStacks stack : stacks) {
            if (stack.getBuilding().getCategory() != category) continue;
            total += stack.getUnderConstruction() * stack.getBuilding().getProduction1();
        }
        return total;
    }

    /**
     * Stacks of one category with work still on site.
     *
     * Used to stop a sector queueing a second building while the first is still
     * going up - without it a business would re-read the same unmet demand every
     * month and order against it again, because the capacity it already paid for
     * does not show up until it opens.
     */
    public int getUnderConstructionByCategory(BuildingType category) {
        int count = 0;
        for (BuildingsStacks stack : stacks) {
            if (stack.getBuilding().getCategory() == category
                    && stack.getUnderConstruction() > 0) {
                count++;
            }
        }
        return count;
    }

    /**
     * Materials already bought for buildings that are not finished yet.
     *
     * WHY GDP NEEDS THIS. Materials for a whole order are imported and paid for
     * the moment the player confirms it, but the buildings they become are
     * recognised as investment only as the work is put in place - months later
     * for a large order. Measured without this, the import lands as a straight
     * hit to output in the month the city invests the MOST, which is how a city
     * ordering eight thousand houses reported negative production.
     *
     * They are work in progress: bought, embedded in something unfinished, and
     * not yet output. Counting them as inventory holds the import and the
     * building it becomes in the same accounts until the building is done.
     */
    public double getMaterialsInProgress() {
        double units = 0;
        for (BuildingsStacks stack : getStacksUnderConstruction()) {
            units += (double) stack.getUnderConstruction()
                    * stack.getBuilding().getConstructionMaterials();
        }
        return units;
    }

    /**
     * Jobs that will exist once everything on site is finished.
     *
     * Real estate needs this. Population is capped at jobs x 2.25, so housing
     * demand is a function of the JOB market - and by the time an apartment
     * block is up, the mill that was being built alongside it is staffed. An
     * investor looking only at jobs that exist today is reading a number that is
     * already out of date by exactly the lead time of its own project, and it
     * under-builds every time the city is growing, which is every time it
     * matters.
     */
    public long getJobsUnderConstruction() {
        long jobs = 0;
        for (BuildingsStacks stack : getStacksUnderConstruction()) {
            BuildingsTemplate t = stack.getBuilding();
            if (newUnitGame != null && newUnitGame.foundedUnfitted() && t.hasRecipeChoice()) {
                for (long posts : StackCrew.onSite(newUnitGame, stack)) jobs += posts;
            } else jobs += stack.getUnderConstruction() * t.getTotalJobs();
        }
        return jobs;
    }

    /** Homes that will exist once everything on site is finished. */
    public long getHouseCapacityUnderConstruction() {
        long capacity = 0;
        for (BuildingsStacks stack : getStacksUnderConstruction()) {
            if (stack.getBuilding().getCategory() == BuildingType.RESIDENTIAL) {
                capacity += (long) stack.getUnderConstruction() * stack.getBuilding().getCapacity();
            }
        }
        return capacity;
    }

    public int getUnderConstruction() {
        int sum = 0;
        for (BuildingsStacks stack : stacks) {
            if (stack.getIfUnderConstruction()) {
                sum += 1;
            }
        }

        return sum;
    }
    public String getName(BuildingsTemplate selected){
        return selected.getName();
    }

    public long getTotalJobs(JobType type) {
        // ...less the posts a sector does not offer this month (0.7.17): see
        // THE POSTS A SECTOR OFFERS; and the posts it runs past its buildings' (R0c).
        return getTotalJobsAtEveryPost(type) - getPostsWithheld(type) + getPostsPast(type);
    }

    /**
     * The posts per job type the sectors run past their buildings' (R0c, the horse form; sectors.Agriculture): Game hands in Sectors.postsPastBuildings(),
     * null for none. WHY HERE: the labour market reads the city's posts through getTotalJobs(), and a farm run on horses pays for more hands than its
     * buildings have, so the count the households are offered has to add them or they would be paid for fewer posts than the sector's payroll is
     * struck on (THE POSTS A SECTOR OFFERS, the same agreement the other way). No hook, or none past, is 0.
     */
    private java.util.function.Supplier<long[]> postsPast;

    public void setPostsPast(java.util.function.Supplier<long[]> hook) {
        this.postsPast = hook;
    }

    /** The posts of a job type the sectors run past their buildings' (setPostsPast()): 0 with none. */
    public long getPostsPast(JobType type) {
        if (postsPast == null) return 0;
        long[] past = postsPast.get();
        return past == null || type.ordinal() >= past.length ? 0 : past[type.ordinal()];
    }

    /** Every post of a job type the city's buildings have, offered this month or not (0.7.17). */
    public long getTotalJobsAtEveryPost(JobType type) {
        // The stacks' posts held for the auto-builder's pass (AP5, THE POSTS HELD FOR ONE PASS); the instances are read live.
        HeldPosts held = heldPosts();
        long total = held != null ? WorksValue.compared(held.everyPost[type.ordinal()], () -> stacksPosts(type)) : stacksPosts(type);
        for (BuildingInstance inst : instances) total += inst.getJobs(type);
        return total;
    }

    /** Every post of a job type the stacks have, summed afresh. */
    private long stacksPosts(JobType type) {
        long total = 0;
        for (BuildingsStacks stack : stacks) total += stack.getTotalJobs(type);
        return total;
    }

    /* ----- THE POSTS HELD FOR ONE PASS (AP5, 2026-11-26) -----
       The auto-builder's pass asked getTotalJobs() (a map of the sectors' posts for every job type) and totalBySector() (a
       walk of the stacks) again for every candidate it valued: 22.5% of slot 9's FX thread at 50x. While a WorksValue scope
       is open for this city on this thread they read what is held here, built once from the stacks: each job type's posts,
       each sector's posts of each type, and each sector's stacks in the list's order. It is keyed on POSTS_EDITS, read
       before it is built and raised after every change to what it is read from: a stack's buildings (BuildingsStacks:
       addQuantity, increaseQuantity, removeQuantity, a building finished), a building's posts (BuildingsTemplate: setJobs,
       runRecipes), the sector a building is grouped under (setSector), the list (addStack, so every order, orderStacks,
       clearStacks) and the instances (addInstance). A stack's template is set once, at its making. The
       shares offered and the posts past the buildings are read live; the sums are longs and totalBySector() adds the same
       terms in the same order, so every figure is the bare one to the bit. ----- */

    /** Raised after every change to the stacks' posts or the list of stacks, in any city (AP5): transient, never saved. */
    private static final java.util.concurrent.atomic.AtomicLong POSTS_EDITS = new java.util.concurrent.atomic.AtomicLong();

    /** A stack's buildings, a building's posts or the list of stacks has changed: posts held for a pass are read afresh (AP5). */
    static void postsMoved() { POSTS_EDITS.incrementAndGet(); }

    /** The stacks' posts and ordered sector groups (AP5/AP6), with the count of edits they were read at. */
    static final class HeldPosts {
        final long at;
        /** Each job type's posts over the stacks, by ordinal. */
        final long[] everyPost;
        /** The grid units' posts (Substations.isSubstation) of each job type, by ordinal: a stack sum like the sectors', the share applied live (ASH1). */
        final long[] grid;
        /** Each owning sector's posts of each job type, by ordinal. */
        final java.util.Map<String, long[]> bySector = new java.util.LinkedHashMap<>();
        /** Each owning sector's stacks, in the list's order. */
        final java.util.Map<String, List<BuildingsStacks>> stacksOf = new java.util.HashMap<>();

        HeldPosts(long at, List<BuildingsStacks> stacks) {
            this.at = at;
            JobType[] types = JobType.values();
            everyPost = new long[types.length];
            grid = new long[types.length];
            java.util.Map<String, List<BuildingsStacks>> own = new java.util.HashMap<>();
            for (BuildingsStacks stack : stacks) {
                String sector = stack.getBuilding().getSector();
                boolean wires = Substations.isSubstation(stack.getBuilding());
                long[] posts = bySector.computeIfAbsent(sector, k -> new long[types.length]);
                for (JobType type : types) {
                    long n = stack.getTotalJobs(type);
                    everyPost[type.ordinal()] += n;
                    posts[type.ordinal()] += n;
                    if (wires) grid[type.ordinal()] += n;
                }
                own.computeIfAbsent(sector, k -> new ArrayList<>()).add(stack);
            }
            for (java.util.Map.Entry<String, List<BuildingsStacks>> e : own.entrySet())
                stacksOf.put(e.getKey(), List.copyOf(e.getValue()));
        }
    }

    /* ----- THE MONTH'S SECTOR WALKS (AP6, 2026-11-26)
       Private investment repeats the same raw-post maps outside a valuation pass. Keep AP5's raw sums and ordered
       groups between calls too, keyed on every stack/template/list edit. Offered shares, posts past the
       buildings, instances, quantities and template getters in sector totals remain live. No figure is regrouped
       or rounded differently. A grouping can survive a month boundary when none of its inputs moved. ----- */
    // Owned by the manager (not a thread's map, which could retain a discarded city through stack callbacks).
    // The raw sums/groups are never written after construction; publish the complete value to other readers.
    private transient volatile HeldPosts monthPosts;

    /** The pass's posts, or the month's outside it, rebuilt after an edit; null only for an explicit bare reading. */
    private HeldPosts heldPosts() {
        if (WorksValue.bareReading()) return null;
        WorksValue.Scope s = WorksValue.heldFor(this);
        long at = POSTS_EDITS.get();
        if (s == null) {
            HeldPosts held = monthPosts;
            if (held == null || held.at != at) {
                held = new HeldPosts(at, stacks);
                monthPosts = held;
            }
            return held;
        }
        if (s.posts == null || s.posts.at != at) {
            s.posts = new HeldPosts(at, stacks);
            s.postsRead++;
        }
        return s.posts;
    }

    /**
     * The posts of a job type the sectors are not offering this month (0.7.17):
     * the builders' laid-off crews. Summed per sector first, so the rounding
     * is postsOffered()'s on the sector's own count, the one its wage bill
     * takes.
     *
     * A PLANNER COUNTS THEM AS JOBS. A post laid off for want of work is a
     * job that comes back with the work, so what the city's planners weigh is
     * every post, these included: the landlords (sectors.RealEstate) still
     * count every post; the staffing gate (Sector.staffing()) counts a working
     * builder's laid-off posts, and since IC1 not an idle builder's, which are
     * spare for it (Sector, AN IDLE BUILDER'S CREWS ARE SPARE). Only the
     * labour market and the wage bills take the posts offered.
     *
     * KEYED BY THE OWNER, NOT THE OPERATOR (FR3): a sector lays off the posts
     * of the buildings it owns (the builders' crews, Freight's drivers on its
     * depots), and the crews it works for the city (the berths') are offered
     * whole - so a terminal's posts, which have no owner, are never withheld
     * and the count agrees with Freight's wage bill (Freight.updateWages()).
     * A post is counted once, whoever pays it.
     */
    public long getPostsWithheld(JobType type) {
        return getPostsWithheld(type, heldPosts());
    }

    private long getPostsWithheld(JobType type, HeldPosts held) {
        // ...and the grid units' posts the wires' load does not call for (ASH1, THE GRID UNITS' POSTS), whether or not a sector hook is set.
        if (held != null) {
            long withheld = gridWithheld(held.grid[type.ordinal()]);
            if (offeredShare != null) {
                for (java.util.Map.Entry<String, long[]> e : held.bySector.entrySet()) {
                    long posts = e.getValue()[type.ordinal()];
                    if (posts != 0) withheld += posts - postsOffered(posts, offeredShareOf(e.getKey(), type));
                }
            }
            return WorksValue.compared(withheld, () -> getPostsWithheld(type));
        }
        java.util.Map<String, Long> bySector = new java.util.HashMap<>();
        long wires = 0;
        for (BuildingsStacks stack : stacks) {
            long posts = stack.getTotalJobs(type);
            if (posts == 0) continue;
            if (offeredShare != null) bySector.merge(stack.getBuilding().getSector(), posts, Long::sum);
            if (Substations.isSubstation(stack.getBuilding())) wires += posts;
        }
        long withheld = gridWithheld(wires);
        for (java.util.Map.Entry<String, Long> e : bySector.entrySet()) {
            withheld += e.getValue() - postsOffered(e.getValue(), offeredShareOf(e.getKey(), type));
        }
        return withheld;
    }

    /** Read the job counts and their total together, with the same rounding as a single job's count. */
    long getPostsWithheld(JobType[] jobs, long[] byJob) {
        HeldPosts held = heldPosts();
        long total = 0;
        for (JobType job : jobs) {
            long withheld = getPostsWithheld(job, held);
            byJob[job.ordinal()] = withheld;
            total += withheld;
        }
        return total;
    }

    /**
     * The posts of a job type one sector does not offer this month: getPostsWithheld(type) for that sector alone (IC1). The grid units' own
     * sector (the city's, "") also holds back their posts the wires' load does not call for (ASH1), so the sectors' figures add to the total.
     */
    public long getPostsWithheld(String sector, JobType type) {
        if (sector == null) return 0;
        long wires = 0;
        if (isGridSector(sector)) {
            wires = gridWithheld(gridPosts(type));
            if (offeredShare == null) return wires;
        } else if (offeredShare == null) {
            return 0;
        }
        HeldPosts held = heldPosts();
        if (held != null) {
            long[] own = held.bySector.get(sector);
            long posts = own == null ? 0 : own[type.ordinal()];
            return WorksValue.compared(wires + (posts == 0 ? 0 : posts - postsOffered(posts, offeredShareOf(sector, type))),
                    () -> getPostsWithheld(sector, type));
        }
        long posts = 0;
        for (BuildingsStacks stack : stacks) {
            if (sector.equals(stack.getBuilding().getSector())) posts += stack.getTotalJobs(type);
        }
        return wires + (posts == 0 ? 0 : posts - postsOffered(posts, offeredShareOf(sector, type)));
    }

    /* ----- THE GRID UNITS' POSTS (ASH1 finding 9, 2026-11-27) -----
       The Substation (100 MW, 140 posts) and the Distribution Substation (5 MW, 7 posts) offered every post whatever the wires carried:
       a 100 MW Substation in a 12 MW town took about 9% of its diploma holders and carried nothing more for them. A distribution
       utility's line crews, troublemen and meter readers scale with the load and the customers served (US Census of Electrical
       Industries 1917; BLS Bulletin 944, 1948), so the grid units offer their posts at the share of the carry the last dispatch's peak
       half-block used, struck as the month begins and saved (UtilitiesHandler.getWiresShare(), handed in by Game: the month counts
       and pays its posts before its own dispatch, REV-ASH1 1), rounded once on the stacks' sum as a sector's share is
       (postsOffered()). The rest are withheld like the builders' laid-off crews: the labour market (getTotalJobs()), the utility payroll
       (getJobArrayPerCategory()) and Substations.costs() (getGridPostsOffered()) take the posts offered. The carry does not depend on
       staffing. The raw stack sums are held with the sectors' (HeldPosts.grid); the share is read live (it moves once a month, before
       any pass), never held. ----- */

    /** The share of the grid units' posts the wires call for: handed in by Game; null offers every post. */
    private java.util.function.DoubleSupplier gridShare;

    /** The hook for the share of the wires' carry the last dispatch used (ASH1); null offers every post of the grid units. */
    public void setGridShare(java.util.function.DoubleSupplier share) {
        this.gridShare = share;
    }

    /** The share of the grid units' posts offered this month: 1 without the hook or for a reading that is not a share. */
    private double gridShareNow() {
        if (gridShare == null) return 1;
        double share = gridShare.getAsDouble();
        return share >= 0 ? Math.min(1, share) : 1;
    }

    /** The posts of the grid units' sector are the city's: a building nobody in the private sector owns. */
    private static boolean isGridSector(String sector) {
        return sector != null && sector.isEmpty();
    }

    /** The posts of a job type the grid units are not offering this month, from their whole count. */
    private long gridWithheld(long posts) {
        return posts == 0 ? 0 : posts - postsOffered(posts, gridShareNow());
    }

    /** Every post of a job type the grid units have, offered or not: the held stack sum in a pass, the walk of the stacks otherwise. */
    long gridPosts(JobType type) {
        HeldPosts held = heldPosts();
        if (held != null) return WorksValue.compared(held.grid[type.ordinal()], () -> gridPosts(type));
        long posts = 0;
        for (BuildingsStacks stack : stacks) {
            if (Substations.isSubstation(stack.getBuilding())) posts += stack.getTotalJobs(type);
        }
        return posts;
    }

    /** The posts of a job type the grid units offer this month, at the share of the wires' carry used: what their payroll is struck on (Substations.costs()). */
    public long getGridPostsOffered(JobType type) {
        return postsOffered(gridPosts(type), gridShareNow());
    }

    /** Signed change in grid posts offered at today's share, after both templates' ordered closures. */
    long[] gridPostsOfferedChange(Game game, BuildingsTemplate unit, long count) {
        BuildingsTemplate other = getTemplate(unit.getId() == Substations.ID ? Substations.DISTRIBUTION_ID : Substations.ID);
        long[] before = StackCrew.standing(game, unit, 0);
        long[] after = StackCrew.standing(game, unit, count);
        long[] otherPosts = other == null ? new long[before.length] : StackCrew.standing(game, other, 0);
        double share = gridShareNow();
        for (int i = 0; i < after.length; i++) {
            after[i] = postsOffered(after[i] + otherPosts[i], share) - postsOffered(before[i] + otherPosts[i], share);
        }
        return after;
    }

    /** getPostsWithheld() over every job type. */
    public long getPostsWithheld() {
        long withheld = 0;
        for (JobType type : JobType.values()) withheld += getPostsWithheld(type);
        return withheld;
    }

    /**
     * How many separate HOMES the city has, each holding one household.
     *
     * The other way of counting housing, and the one the demographics model
     * uses: capacity says how many people fit, this says how many front doors
     * there are. A city can have room for ten thousand people and only two
     * thousand homes, and which of those binds is a different question with a
     * different answer.
     *
     * FALLS BACK RATHER THAN RETURNING ZERO for residential buildings whose data
     * predates the dwellings field. A building that houses people but declares
     * no homes would otherwise read as uninhabitable, which is worse than an
     * estimate - four people to a home is the House's own ratio and the least
     * surprising guess available.
     */
    public long getTotalHomes() {
        return housing.homes();
    }

    /**
     * The city's finished homes, counted by how big a household each one takes.
     *
     * Index is the unit size in people; index 0 is unused. What FamilyModel
     * needs to put households behind doors that actually fit them, rather than
     * against one pooled count that let a family of six into a studio.
     */
    public long[] homesBySize() {
        return housing.homesBySize();
    }

    /** Homes that will exist once everything on site is finished. */
    public long getHomesUnderConstruction() {
        return housing.pipelineHomes();
    }

    /** How many founding endowments the city holds: 1 for a founded city, K for a harness's copy K times over (FW9; see the field). */
    public long getFoundingEndowments() { return foundingEndowments; }

    /** The load's (and ScaleCheck's) way to hold K endowments: the city's hundred places and its founding care and police, K times over. */
    public void setFoundingEndowments(long endowments) { this.foundingEndowments = Math.max(1, endowments); }

    /** The schools and the faculty the city was founded with (EDU2; FoundingSchools). */
    public FoundingSchools getFoundingSchools() { return foundingSchools; }

    /** The founding's (Game.buildWorld()) and the load's way to say which founding schools the city holds. */
    public void setFoundingSchools(FoundingSchools schools) { this.foundingSchools = schools == null ? FoundingSchools.NONE : schools; }

    /** The founding schools' places at a level, every endowment's (EDU2): the part of getStaffedEducationPlaces() and getBuiltEducationPlaces() no building gives. */
    public double foundingPlaces(EducationType type) { return foundingSchools.places(type) * foundingEndowments; }

    /** The founding faculty of a university-band kind, every endowment's (EDU2). */
    public double foundingStaff(JobType type) { return foundingSchools.staff(type) * foundingEndowments; }

    /** The household places: the founding hundred (per endowment, FW9) and every residential building's. */
    public long getTotalHouseCapacity() {
        return housing.capacity();
    }

    /*Commercial Methods
    
    
    ---------------------------------------------------------------------------
    
    
     */
    public long getTotalStoreCoverage() {
        return getTotalByCategoryInteger(BuildingType.COMMERCIAL, BuildingsTemplate::getCoverage);
    }

    /** Shelf room across the shops, in units. The stores' `stock` field since the sector template. */
    public long getTotalStoreCapacity() {
        return (long) totalBySector("Retail", BuildingsTemplate::getStock);
    }

    /**
     * The public works yard: it produces this many units of materials a month on its own.
     *
     * IT MOVED WITH THE POINTS on 2026-09-09, as the other half of one build
     * rate: raising one without the other would have quadrupled how fast the
     * city could build and left it importing four times as much material to do
     * it. It STAYS at PT1-M4 (2026-10-23), when the free points were retired
     * and the city founds with a Builders' Yard of 160 points instead
     * (Game.foundingYard()): the pair is no longer one build rate - 36 units
     * cover the material of 3.6 Houses a month, against the yard's 16 -
     * but the yard's material is not the builders' earning: an order's invoice
     * already leaves out what the yard covers (Founding.orderCost(),
     * Game.quoteBuild()), so the free material is the order placer's, not
     * Construction's margin, and it is held at what it is worth (below). Whether
     * a free yard of material should outlive the free points is Jerus's call
     * (the batch's notes).
     *
     * 320 -> 36 on 2026-09-10, WITH THE UNIT, NOT AGAINST IT. The unit of
     * material went from $2,000 to $18,000 (see MATERIALS_WORLD_PRICE), so the
     * yard's free output is held at what it was WORTH - 320 x $2,000 = $640k a
     * month, 36 x $18,000 = $648k - and not at what it counted. Holding the
     * count would have handed a founding city $5.8M of free material a month
     * against a founding GDP of $5.5M, which is not a works yard, it is a
     * second endowment nobody decided on.
     *
     * What that means physically: the yard used to cover the materials of 32
     * Houses a month and now covers 3.6, because a House's materials used to
     * be 4% of its cost and are now the real 40%. The materials are not
     * scarcer; the old figure was a tenth of what a house is made of.
     */
    public static final int BASE_MATERIALS = 36;

    /**
     * The nameplate of the builders' yards and depots, and nothing else since
     * PT1-M4 (2026-10-23): the municipal works department's free 400 points
     * are retired, and the city founds with a Builders' Yard instead
     * (Game.foundingYard()).
     *
     * The works department put up 100 points a month with no posts behind
     * them, raised to 400 on 2026-09-09 because the opening decade waited on
     * the first depot. It went because Construction was paid for points
     * nobody worked: PT1's month 183 had $377k of the month at a 72% margin
     * with 0 workers.
     */
    public long getTotalConstructionCapacity() {
        // NOTE: getProduction1() is a double; the original loop truncated it via
        // implicit int += double narrowing. Casting explicitly here to keep that
        // same truncating behavior rather than silently changing it to round.
        return (long) totalBySector("Construction", t -> t.makes(Good.BUILDING_WORK));
    }

    /**
     * THE YARD'S OWN OUTPUT, and only that, since the sector template. The
     * Construction Materials Plant sells what it makes on the materials
     * market now (see sectors.Materials); the public works yard still turns
     * out its BASE_MATERIALS a month for free, drawn first by every order.
     */
    public int getConstructionMaterialsProduction() {
        return BASE_MATERIALS;
    }

    /*
    ---------------------------------------------------------------------------
     */

 /*Industrial methods
    
    
    ---------------------------------------------------------------------------
    
    
     */
    /** Kilograms of bakery goods the city's own ovens turn out a month. */
    public long getFoodProduction() {
        return (long) totalBySector("Industry", t -> t.makes(Good.BREAD) + t.makes(Good.BAKERY));
    }

    public long getFoodCapacity() {
        return (long) totalBySector("Industry", BuildingsTemplate::getStock);
    }

    /* =====================================================================
       BY SECTOR (2026-09-11, the sector template)

       The same sums as the category ones below, keyed by the owning sector's
       name rather than the menu group. A Sector reads everything about its
       own buildings through these - capacity, posts, land, book value, sites
       - and nothing else in the game has to know which buildings are whose.
       ===================================================================== */

    /** Finished buildings only: quantity times the getter, over the sector's stacks. */
    public double totalBySector(String sector, ToDoubleFunction<BuildingsTemplate> getter) {
        if (WorksValue.bareReading()) return totalBySectorDrawn(sector, getter);
        double total = 0;
        for (BuildingsStacks stack : getSectorStacks(sector))
            total += stack.getQuantity() * getter.applyAsDouble(stack.getBuilding());
        return WorksValue.compared(total, () -> totalBySectorDrawn(sector, getter));
    }

    /** The ungrouped sum, in the original list order (AP6): the bare figure held readings are checked against. */
    double totalBySectorDrawn(String sector, ToDoubleFunction<BuildingsTemplate> getter) {
        double total = 0;
        for (BuildingsStacks stack : stacks) {
            BuildingsTemplate t = stack.getBuilding();
            if (!t.getSector().equals(sector)) continue;
            total += stack.getQuantity() * getter.applyAsDouble(t);
        }
        return total;
    }

    /**
     * A sector's own stacks, in the city's list order; immutable grouping, live stacks (AP6).
     * Membership is a snapshot at this reading: call again after an edit to obtain the new grouping.
     */
    public List<BuildingsStacks> getSectorStacks(String sector) {
        if (WorksValue.bareReading()) {
            List<BuildingsStacks> own = new ArrayList<>();
            for (BuildingsStacks stack : stacks)
                if (stack.getBuilding().getSector().equals(sector)) own.add(stack);
            return List.copyOf(own);
        }
        return heldPosts().stacksOf.getOrDefault(sector, List.of());
    }

    /**
     * How many finished buildings, in every sector, have a template this accepts
     * (FR7): Freight counts the bulk works a spur could be laid into.
     */
    public long standingWhere(java.util.function.Predicate<BuildingsTemplate> which) {
        long total = 0;
        for (BuildingsStacks stack : stacks) {
            if (which.test(stack.getBuilding())) total += stack.getQuantity();
        }
        return total;
    }

    /** Buildings on site only - what is coming. */
    public double underConstructionBySector(String sector, ToDoubleFunction<BuildingsTemplate> getter) {
        double total = 0;
        for (BuildingsStacks stack : stacks) {
            BuildingsTemplate t = stack.getBuilding();
            if (!t.getSector().equals(sector)) continue;
            total += stack.getUnderConstruction() * getter.applyAsDouble(t);
        }
        return total;
    }

    /*
     * WHAT IS ON SITE, AS IT WILL OPEN (QN1, 2026-11-19). A building under construction opens on the recipe and the
     * pieces a new building gets (Game.fitWhatFinished(), the saved process), not on the standing fleet's mix: its
     * posts, output and input ahead are a new building's (NewUnit), resolved by Game (setNewUnits()) for each stack
     * with buildings on site. The stack, its template and what it is keyed by are untouched; what is standing keeps
     * the installed figures (totalBySector()).
     */
    private Game newUnitGame;

    /** The game resolves a new building and the eventual crew of its construction sites. */
    void setNewUnitGame(Game game) {
        newUnitGame = game;
    }

    /** One new building of `t` as it would open now (NewUnit.of()); null for none. */
    public NewUnit newUnit(BuildingsTemplate t) { return NewUnit.of(newUnitGame, t, 1); }

    /** Buildings on site only, each read as the new building it will open as (QN1): a sector's posts, output and input to come. */
    public double underConstructionOfNew(String sector, java.util.function.ToDoubleFunction<NewUnit> getter) {
        double total = 0;
        for (BuildingsStacks stack : stacks) {
            BuildingsTemplate t = stack.getBuilding();
            if (!t.getSector().equals(sector) || stack.getUnderConstruction() == 0) continue;
            total += stack.getUnderConstruction() * getter.applyAsDouble(newUnit(t));
        }
        return total;
    }

    /** Orders on site for a sector, in buildings. */
    public long getUnderConstructionBySector(String sector) {
        long total = 0;
        for (BuildingsStacks stack : stacks) {
            if (stack.getBuilding().getSector().equals(sector)) total += stack.getUnderConstruction();
        }
        return total;
    }

    /**
     * The posts of one tier that a sector's buildings under construction will offer when they open.
     * Sector.staffing() counts them as spoken for, since with more than
     * one order on site two of them must not be staffed from the same spare workers.
     */
    public double postsOnSite(String sector, JobType job) {
        return siteJobArray(sector, null)[job.ordinal()];
    }

    /** Committed crew change since the last hiring pass, with any site in the request omitted. */
    double[] siteJobArray(String sector, BuildingsTemplate excluded) {
        double[] posts = new double[JobType.values().length];
        var paidFits = newUnitGame == null ? java.util.Set.<Integer>of() : newUnitGame.getFittings().templatesOnSite();
        if (newUnitGame != null && FleetEconomics.hasSectorForms(sector)) {
            boolean hasCommitment = false;
            for (BuildingsStacks stack : stacks) {
                BuildingsTemplate t = stack.getBuilding();
                if (!FleetEconomics.covers(t, sector)) continue;
                if (paidFits.contains(t.getId()) || stack.getUnderConstruction() > 0 && t != excluded
                        && !getControl().isCancelling(ConstructionControl.keyOf(t))) {
                    hasCommitment = true;
                    break;
                }
            }
            if (!hasCommitment) return posts;
            var before = new java.util.LinkedHashMap<BuildingsTemplate, FleetEconomics.State>();
            var after = new java.util.LinkedHashMap<BuildingsTemplate, FleetEconomics.State>();
            for (BuildingsStacks stack : stacks) {
                BuildingsTemplate t = stack.getBuilding();
                if (!FleetEconomics.covers(t, sector)) continue;
                String[] ids = t.runningRecipeIds();
                before.put(t, FleetEconomics.installed(stack, ids));
                after.put(t, StackCrew.committed(newUnitGame, stack, t != excluded, ids));
            }
            long[] change = FleetEconomics.sectorChange(newUnitGame, sector, before, after);
            for (int i = 0; i < posts.length; i++) posts[i] = change[i];
            return posts;
        }
        for (BuildingsStacks stack : stacks) {
            BuildingsTemplate t = stack.getBuilding();
            if (!t.getSector().equals(sector)) continue;
            long count = t == excluded ? 0 : stack.getUnderConstruction();
            if (count == 0 && !paidFits.contains(t.getId())) continue;
            if (newUnitGame == null) {
                for (JobType job : JobType.values()) posts[job.ordinal()] += count * (double) t.getJobs(job);
            } else {
                String[] ids = t.runningRecipeIds();
                long[] committed = FleetEconomics.crewAt(newUnitGame, t, StackCrew.committed(newUnitGame, stack, t != excluded, ids));
                for (JobType job : JobType.values()) posts[job.ordinal()] += committed[job.ordinal()] - stack.getTotalJobs(job);
            }
        }
        return posts;
    }

    double committedLicencePosts(JobType licence) {
        double posts = 0;
        for (String sector : Sectors.KEYS) posts += postsOnSite(sector, licence);
        return posts;
    }

    /**
     * The posts a sector's finished buildings offer, per tier: the buildings
     * it OPERATES (BuildingsTemplate.getOperator()), which are its own and,
     * for Freight, the city's sea terminals (FR3, the landlord port, docs/queue
     * /FR3.md 3). A post is counted for whoever pays it; the owner's land,
     * value, repairs, power and tax stay on totalBySector() and the rest.
     */
    public long[] getJobArrayBySector(String sector) {
        long[] out = new long[JobType.values().length];
        for (BuildingsStacks stack : stacks) {
            BuildingsTemplate t = stack.getBuilding();
            if (!t.getOperator().equals(sector)) continue;
            for (JobType j : JobType.values()) out[j.ordinal()] += stack.getTotalJobs(j);
        }
        return out;
    }

    /** ...the posts of the buildings the sector OWNS (the old reading, before the ports' crews moved): its depots' and its track's, not the berths' crews it works for the city (FR3). */
    public long[] getOwnedJobArrayBySector(String sector) {
        long[] out = new long[JobType.values().length];
        for (BuildingsStacks stack : stacks) {
            BuildingsTemplate t = stack.getBuilding();
            if (!t.getSector().equals(sector)) continue;
            for (JobType j : JobType.values()) out[j.ordinal()] += stack.getTotalJobs(j);
        }
        return out;
    }

    /** ...and the posts it works but does not own, per tier: the crews of the city's berths for Freight (FR3), none for any other sector. Its operated posts less its owned. */
    public long[] getCrewArrayBySector(String sector) {
        long[] out = new long[JobType.values().length];
        for (BuildingsStacks stack : stacks) {
            BuildingsTemplate t = stack.getBuilding();
            if (!t.getOperator().equals(sector) || t.getSector().equals(sector)) continue;
            for (JobType j : JobType.values()) out[j.ordinal()] += stack.getTotalJobs(j);
        }
        return out;
    }

    /** The posts of the city's sea terminals that handle one kind of cargo, per tier (FR3): the crews of that kind's berths, for the Ports division's per-kind figures. */
    public long[] getCrewArrayByCargo(Ports.Cargo kind) {
        long[] out = new long[JobType.values().length];
        for (BuildingsStacks stack : stacks) {
            BuildingsTemplate t = stack.getBuilding();
            if (!t.isPort() || t.berthCargo() != kind) continue;
            for (JobType j : JobType.values()) out[j.ordinal()] += stack.getTotalJobs(j);
        }
        return out;
    }

    /** Square feet a sector holds, standing and on site - the plot is occupied the day it is bought. */
    public double getLandSqFtBySector(String sector) {
        double total = 0;
        for (BuildingsStacks stack : stacks) {
            BuildingsTemplate t = stack.getBuilding();
            if (!t.getSector().equals(sector)) continue;
            total += t.getLandSqFt() * (stack.getQuantity() + stack.getUnderConstruction());
        }
        return total;
    }

    /**
     * ...the part of it that works stand on (ET3: `works` is Game.standsAnywhere()), which the books attribute to the
     * steep ground first (EconomyManager.landByReliefOf()); getLandSqFtBySector() less this is its buildings'.
     */
    public double getWorksLandSqFtBySector(String sector, java.util.function.Predicate<BuildingsTemplate> works) {
        double total = 0;
        for (BuildingsStacks stack : stacks) {
            BuildingsTemplate t = stack.getBuilding();
            if (!t.getSector().equals(sector) || !works.test(t)) continue;
            total += t.getLandSqFt() * (stack.getQuantity() + stack.getUnderConstruction());
        }
        return total;
    }

    /** Finished and unfinished together, at cash plus materials at market - what the sector's buildings are worth. */
    public double getBuildingsValueBySector(String sector) {
        double total = 0;
        for (BuildingsStacks stack : stacks) {
            BuildingsTemplate t = stack.getBuilding();
            if (!t.getSector().equals(sector)) continue;
            total += (stack.getQuantity() + stack.getUnderConstruction())
                    * (t.getCashCost() + t.getConstructionMaterials() * materialsCost);
        }
        return total;
    }

    /**
     * The construction materials in a sector's buildings, finished and on
     * site, in units (0.7.75, the sector statements' R6): what
     * getBuildingsValueBySector() prices at today's materials, so a move in
     * that price moves the sector's buildings by this many times it.
     */
    public double getBuildingMaterialsBySector(String sector) {
        double total = 0;
        for (BuildingsStacks stack : stacks) {
            BuildingsTemplate t = stack.getBuilding();
            if (!t.getSector().equals(sector)) continue;
            total += (stack.getQuantity() + stack.getUnderConstruction()) * (double) t.getConstructionMaterials();
        }
        return total;
    }

    /** People a sector's buildings hold, sites included. See getCapacityInPortfolio. */
    public long getCapacityInPortfolioBySector(String sector) {
        if (Sectors.REAL_ESTATE.equals(sector))
            return (long) housing.ownedCapacity(HousingInventory.Owner.REAL_ESTATE, true);
        long total = 0;
        for (BuildingsStacks stack : stacks) {
            BuildingsTemplate t = stack.getBuilding();
            if (!t.getSector().equals(sector)) continue;
            total += (long) (stack.getQuantity() + stack.getUnderConstruction()) * t.getCapacity();
        }
        return total;
    }

    /** Every template a sector may build now: unknown buildings never reach any sector's planner (R2b). */
    public List<BuildingsTemplate> getTemplatesBySector(String sector) {
        List<BuildingsTemplate> out = new ArrayList<>();
        for (BuildingsTemplate t : templates) if (t.getSector().equals(sector) && isTemplateKnown(t)) out.add(t);
        return out;
    }

    /** Every sector name any template answers to, for the catalogue check. */
    public java.util.Set<String> sectorsNamed() {
        java.util.Set<String> out = new java.util.LinkedHashSet<>();
        for (BuildingsTemplate t : templates) if (t.isOwnedBySector()) out.add(t.getSector());
        return out;
    }

    /*
    ---------------------------------------------------------------------------
     */

 /*Universal methods
    
    
    ---------------------------------------------------------------------------
    
    
     */
    public double getTotalByCategoryDouble(BuildingType category, ToDoubleFunction<BuildingsTemplate> getter) {
        double total = 0;

        for (BuildingsStacks stack : stacks) {
            BuildingsTemplate building = stack.getBuilding();

            if (building.getCategory() == category) {
                total += stack.getQuantity() * getter.applyAsDouble(building);
            }
        }

        return total;
    }
    
    public long getTotalByCategoryInteger(BuildingType category, ToIntFunction<BuildingsTemplate> getter) {
        long total = 0;

        for (BuildingsStacks stack : stacks) {
            BuildingsTemplate building = stack.getBuilding();

            if (building.getCategory() == category) {
                total += (long) stack.getQuantity() * getter.applyAsInt(building);
            }
        }

        return total;
    }

    public double getTotalDouble(ToDoubleFunction<BuildingsTemplate> getter) {
        double total = 0;

        for (BuildingsStacks stack : stacks) {
            BuildingsTemplate building = stack.getBuilding();

            total += stack.getQuantity() * getter.applyAsDouble(building);

        }

        return total;
    }

    /**
     * People a category's buildings hold, plus those its SITES will hold.
     *
     * MATCHES getLandSqFtByCategory below, deliberately. The property tax bill
     * is assessed on every plot the category occupies, finished or not, so any
     * per-capacity figure struck against that bill has to count the same
     * buildings - otherwise a large order on site puts its whole ground rent
     * on the handful of finished units.
     *
     * Measured before this existed, on CreditCheck's fixture: 2,500 houses on
     * site and 26 standing priced the rent floor at $2.40 a head against a
     * going rate of $0.08, and the city fell from 22 residents to 5.
     */
    public long getCapacityInPortfolio(BuildingType category) {
        long total = 0;
        for (BuildingsStacks stack : stacks) {
            if (stack.getBuilding().getCategory() != category) continue;
            total += (long) (stack.getQuantity() + stack.getUnderConstruction())
                    * stack.getBuilding().getCapacity();
        }
        return total;
    }

    /**
     * Square feet of lot held by one category, standing and under construction.
     *
     * Under-construction land counts because the plot was bought and allocated
     * the day the order was placed - a half-built plant is occupying and owing
     * tax on its site exactly like a finished one.
     */
    public double getLandSqFtByCategory(BuildingType category) {
        double total = 0;
        for (BuildingsStacks stack : stacks) {
            if (stack.getBuilding().getCategory() == category) {
                total += stack.getBuilding().getLandSqFt()
                        * (stack.getQuantity() + stack.getUnderConstruction());
            }
        }
        return total;
    }

    /** ...the part of a category's land that works stand on (ET3: `works` is Game.standsAnywhere()); getLandSqFtByCategory() less this is its buildings'. */
    public double getWorksLandSqFtByCategory(BuildingType category, java.util.function.Predicate<BuildingsTemplate> works) {
        double total = 0;
        for (BuildingsStacks stack : stacks) {
            BuildingsTemplate t = stack.getBuilding();
            if (t.getCategory() != category || !works.test(t)) continue;
            total += t.getLandSqFt() * (stack.getQuantity() + stack.getUnderConstruction());
        }
        return total;
    }

    /**
     * How many people the city's finished buildings of one care type have room
     * for.
     *
     * FINISHED ONLY, unlike getLandSqFtByCategory. A half-built hospital treats
     * nobody, and the whole point of the number is that the city has to have
     * actually paid for and completed the capacity before it counts. Land is the
     * opposite case - a site is occupied the day it is bought - which is why the
     * two methods differ and why this comment exists.
     *
     * Keyed on the care type rather than the category, so a future non-HEALTHCARE
     * building that happens to provide care (a company clinic, say) counts
     * without this method changing.
     *
     * The founding endowment it starts from is one for each the city holds
     * (getFoundingEndowments(), FW9): one for a founded city, K for a copy.
     */
    public double getCareCapacity(CareType care) {
        if (care == null || care == CareType.NONE) return 0;

        // The doctor, the nursery, the almshouse and the churchyard the city was
        // founded with, exactly as getTotalHouseCapacity() starts at 100 and the
        // road network at 400, one set for each founding endowment the city holds
        // (FW9: one for a founded city, K for a copy K times over). See
        // Healthcare.foundingCapacity().
        double total = Healthcare.foundingCapacity(care) * foundingEndowments;
        for (BuildingsStacks stack : stacks) {
            if (stack.getBuilding().getCare() == care) {
                total += stack.getQuantity() * (double) stack.getBuilding().getCapacity();
            }
        }
        return total;
    }

    /**
     * The same capacity, discounted by how much of it is actually staffed.
     *
     * A General Hospital with no doctors was treating forty thousand people.
     * Every other sector's output is cut by its fill rate - the mills, the
     * shops, the mines, the crews - and care was the one thing in the game you
     * could get for free by pouring concrete.
     *
     * Staffing is worked out PER BUILDING from its own job mix rather than from
     * one city-wide average, because a healthcare building's mix is unlike
     * anything else: a Walk-in Clinic is two doctors and five nurses, and if the
     * city has no doctors that clinic is shut whatever the unskilled fill rate
     * says. A building with no jobs at all counts as fully staffed, which is the
     * right answer for a cemetery that needs nobody.
     *
     * The founding endowment is undiscounted and one for each the city holds
     * (getFoundingEndowments(), FW9).
     *
     * @param jobFillRate the per-JobType fill, from PopulationManager
     */
    public double getStaffedCareCapacity(CareType care, double[] jobFillRate) {
        if (care == null || care == CareType.NONE) return 0;
        if (jobFillRate == null) return getCareCapacity(care);

        // Undiscounted, because nobody is on the payroll for it - the founding
        // endowment is not a building and has no fill rate to be short of. One
        // for each endowment the city holds (FW9).
        double total = Healthcare.foundingCapacity(care) * foundingEndowments;
        for (BuildingsStacks stack : stacks) {
            BuildingsTemplate t = stack.getBuilding();
            if (t.getCare() != care) continue;

            double posts = 0, staffed = 0;
            for (JobType job : JobType.values()) {
                double n = t.averageJobs(job);
                if (n == 0) continue;
                posts += n;
                staffed += n * (job.ordinal() < jobFillRate.length
                        ? jobFillRate[job.ordinal()] : 1);
            }

            double staffing = posts > 0 ? staffed / posts : 1;
            total += stack.getQuantity() * (double) t.getCapacity() * staffing;
        }
        return total;
    }

    /**
     * School places, discounted by how much of the teaching staff turned up.
     *
     * The same method as getStaffedCareCapacity() and for the same reason: a
     * university with no professors teaches nobody, and pouring concrete should
     * not produce graduates any more than it produces treatments. Staffing is
     * worked out per building from its own job mix, because a school's mix is
     * particular - a Medical School is 34 doctors in 280 posts, and a city with
     * no doctors cannot run one whatever its unskilled fill rate says.
     *
     * FINISHED ONLY, like care capacity. A half-built school teaches nobody.
     *
     * AND THE FOUNDING SCHOOLS' (EDU2), undiscounted and one set for each
     * founding endowment, as the founding care is in getStaffedCareCapacity():
     * a school the city builds adds to them.
     */
    public double[] getStaffedEducationPlaces(double[] jobFillRate) {

        double[] places = foundingPlaces();

        for (BuildingsStacks stack : stacks) {
            BuildingsTemplate t = stack.getBuilding();
            EducationType teaches = t.getTeaches();
            if (teaches == EducationType.NONE) continue;

            double posts = 0, staffed = 0;
            for (JobType job : JobType.values()) {
                double n = t.averageJobs(job);
                if (n == 0) continue;
                posts += n;
                staffed += n * (jobFillRate != null && job.ordinal() < jobFillRate.length
                        ? jobFillRate[job.ordinal()] : 1);
            }
            double staffing = posts > 0 ? staffed / posts : 1;

            places[teaches.ordinal()] +=
                    stack.getQuantity() * (double) t.getCapacity() * staffing;
        }
        return places;
    }

    /**
     * Officers or cells, discounted by how much of the staff turned up.
     *
     * The same method as getStaffedCareCapacity() and for the same reason: a
     * police station with nobody on shift patrols nothing, and a jail with no
     * guards holds nobody. Per building, from its own job mix. The founding
     * constabulary is not a building and is not discounted - see
     * SafetyType.foundingCapacity() - and the city holds one for each founding
     * endowment (FW9: one for a founded city, K for a copy K times over).
     *
     * FINISHED ONLY. A half-built jail holds nobody.
     */
    public double getStaffedSafetyCapacity(SafetyType safety, double[] jobFillRate) {
        if (safety == null || safety == SafetyType.NONE) return 0;
        double total = safety.foundingCapacity() * foundingEndowments;
        for (BuildingsStacks stack : stacks) {
            BuildingsTemplate t = stack.getBuilding();
            if (t.getSafety() != safety) continue;

            double posts = 0, staffed = 0;
            for (JobType job : JobType.values()) {
                double n = t.averageJobs(job);
                if (n == 0) continue;
                posts += n;
                staffed += n * (jobFillRate != null && job.ordinal() < jobFillRate.length
                        ? jobFillRate[job.ordinal()] : 1);
            }
            double staffing = posts > 0 ? staffed / posts : 1;
            total += stack.getQuantity() * (double) t.getCapacity() * staffing;
        }
        return total;
    }

    /** ...and without the discount: what the buildings would hold, the founding constabulary included (one for each founding endowment, FW9). */
    public double getSafetyCapacity(SafetyType safety) {
        if (safety == null || safety == SafetyType.NONE) return 0;
        double total = safety.foundingCapacity() * foundingEndowments;
        for (BuildingsStacks stack : stacks) {
            if (stack.getBuilding().getSafety() == safety) {
                total += stack.getQuantity() * (double) stack.getBuilding().getCapacity();
            }
        }
        return total;
    }

    /** The officers of the founding constabulary (UX9): not a building, on nobody's payroll (SafetyType.foundingCapacity()), one endowment's for each founding the city holds (FW9). */
    public double getFoundingOfficers() { return SafetyType.POLICE.foundingCapacity() * foundingEndowments; }

    /** The wage bill of just the police, or just the prisons. */
    public double getSafetyPayroll(SafetyType safety, double[] wagePerType, double[] jobFillRate) {
        if (safety == null || safety == SafetyType.NONE || wagePerType == null) return 0;
        double payroll = 0;
        for (BuildingsStacks stack : stacks) {
            BuildingsTemplate t = stack.getBuilding();
            if (t.getSafety() != safety) continue;
            payroll += stack.getQuantity() * jobBill(t, wagePerType, jobFillRate);
        }
        return payroll;
    }

    /** ...and their upkeep. */
    public double getSafetyUpkeep(SafetyType safety) {
        if (safety == null || safety == SafetyType.NONE) return 0;
        double upkeep = 0;
        for (BuildingsStacks stack : stacks) {
            if (stack.getBuilding().getSafety() != safety) continue;
            upkeep += stack.getBuilding().getUpkeep() * stack.getQuantity();
        }
        return upkeep;
    }

    /** The founding schools' places by level, every endowment's (EDU2). */
    private double[] foundingPlaces() {
        double[] places = new double[EducationType.values().length];
        for (EducationType t : EducationType.values()) places[t.ordinal()] = foundingPlaces(t);
        return places;
    }

    /** Places without the staffing discount - what the buildings would seat, and the founding schools' (EDU2). */
    public double[] getBuiltEducationPlaces() {
        double[] places = foundingPlaces();
        for (BuildingsStacks stack : stacks) {
            BuildingsTemplate t = stack.getBuilding();
            if (t.getTeaches() == EducationType.NONE) continue;
            places[t.getTeaches().ordinal()] +=
                    stack.getQuantity() * (double) t.getCapacity();
        }
        return places;
    }

    /**
     * The healthcare service's wage bill, with the fill rate applied.
     *
     * Charged to the city, which is the whole point - see Healthcare. Computed
     * here rather than in EconomyManager because this is where the job arrays
     * live, and computing it anywhere else would be a second copy of a sum that
     * has to agree with getJobArrayPerCategory().
     */
    public double getCategoryPayroll(BuildingType category,
                                     double[] wagePerType, double[] jobFillRate) {
        if (wagePerType == null) return 0;

        long[] jobs = getJobArrayPerCategory(category);
        double payroll = 0;
        for (int i = 0; i < jobs.length && i < wagePerType.length; i++) {
            double fill = (jobFillRate != null && i < jobFillRate.length) ? jobFillRate[i] : 1;
            payroll += jobs[i] * wagePerType[i] * fill;
        }
        return payroll;
    }

    /* ===================================================================
       THE SAME TWO SUMS, NARROWED TO ONE SERVICE.

       READ-ONLY, and nothing below changes a thing. Payroll and upkeep are
       charged to the city by CATEGORY - all of healthcare together, all of
       education together - which is the right unit to bill and the wrong unit
       to explain. "Health costs $20.5M a month" is not something a player can
       act on; "childcare is $3.1M of it and covers half the children" is.

       Keyed on the care type and the course exactly as getStaffedCareCapacity
       and getStaffedEducationPlaces are, so a building that provides care
       counts here whatever category it was filed under.
       =================================================================== */

    /** The wage bill of just the buildings providing one kind of care. */
    public double getCarePayroll(CareType care, double[] wagePerType, double[] jobFillRate) {
        if (care == null || care == CareType.NONE || wagePerType == null) return 0;
        double payroll = 0;
        for (BuildingsStacks stack : stacks) {
            BuildingsTemplate t = stack.getBuilding();
            if (t.getCare() != care) continue;
            payroll += stack.getQuantity() * jobBill(t, wagePerType, jobFillRate);
        }
        return payroll;
    }

    /** ...and what those same buildings cost to keep standing. */
    public double getCareUpkeep(CareType care) {
        if (care == null || care == CareType.NONE) return 0;
        double upkeep = 0;
        for (BuildingsStacks stack : stacks) {
            if (stack.getBuilding().getCare() != care) continue;
            upkeep += stack.getQuantity() * stack.getBuilding().getUpkeep();
        }
        return upkeep;
    }

    /** The wage bill of just the schools teaching one course. */
    public double getSchoolPayroll(EducationType teaches,
                                   double[] wagePerType, double[] jobFillRate) {
        if (teaches == null || teaches == EducationType.NONE || wagePerType == null) return 0;
        double payroll = 0;
        for (BuildingsStacks stack : stacks) {
            BuildingsTemplate t = stack.getBuilding();
            if (t.getTeaches() != teaches) continue;
            payroll += stack.getQuantity() * jobBill(t, wagePerType, jobFillRate);
        }
        return payroll;
    }

    /** ...and their upkeep. */
    public double getSchoolUpkeep(EducationType teaches) {
        if (teaches == null || teaches == EducationType.NONE) return 0;
        double upkeep = 0;
        for (BuildingsStacks stack : stacks) {
            if (stack.getBuilding().getTeaches() != teaches) continue;
            upkeep += stack.getBuilding().getUpkeep() * stack.getQuantity();
        }
        return upkeep;
    }

    /** One building's monthly wage bill, with the fill rate applied per post. */
    private static double jobBill(BuildingsTemplate t,
                                  double[] wagePerType, double[] jobFillRate) {
        double bill = 0;
        for (JobType job : JobType.values()) {
            double n = t.averageJobs(job);
            if (n == 0) continue;
            int i = job.ordinal();
            double fill = (jobFillRate != null && i < jobFillRate.length) ? jobFillRate[i] : 1;
            bill += n * (i < wagePerType.length ? wagePerType[i] : 0) * fill;
        }
        return bill;
    }

    /** What the standing buildings of one category cost to run each month. */
    public double getUpkeepByCategory(BuildingType category) {
        return getTotalByCategoryDouble(category, BuildingsTemplate::getUpkeep);
    }

    /**
     * Gross book value of everything standing in a category: cash paid plus the
     * materials it consumed, valued at market.
     *
     * cashCost alone is NOT the cost of a building - it is only the part paid in
     * cash, with materials bought separately and construction labour billed to
     * the construction sector. Using cashCost as book value would have put the
     * Water Treatment Plant on the books at $45M when it cost about $95M.
     *
     * Construction labour is still excluded, so this understates true cost. There
     * is no depreciation either, so it is gross rather than net book value.
     */
    public double getBookValueByCategory(BuildingType category) {
        return getTotalByCategoryDouble(
                category,
                t -> t.getCashCost() + t.getConstructionMaterials() * materialsCost);
    }

    /** The same, for the buildings one sector owns - finished ones only. */
    public double getBookValueBySector(String sector) {
        return totalBySector(sector,
                t -> t.getCashCost() + t.getConstructionMaterials() * materialsCost);
    }

    /**
     * What the terminals of one kind of cargo standing are worth on the books
     * (FR3, docs/queue/FR3.md 2, port dues): each PORTS building with a berth
     * of this kind at its cash cost plus its materials at market, as
     * getBookValueByCategory() values it, but only that kind's. The capital the
     * kind's port dues recover over PORT_LIFE_MONTHS (sectors.PortDivision).
     */
    public double getPortBookValueByCargo(Ports.Cargo kind) {
        double total = 0;
        for (BuildingsStacks stack : stacks) {
            BuildingsTemplate t = stack.getBuilding();
            if (!t.isPort() || t.berthCargo() != kind) continue;
            total += stack.getQuantity() * (t.getCashCost() + t.getConstructionMaterials() * materialsCost);
        }
        return total;
    }

    /**
     * What a category has PAID FOR and not yet got: buildings on site, at the
     * same valuation the finished ones carry.
     *
     * CONSTRUCTION IN PROGRESS IS AN ASSET, and it was on nobody's balance
     * sheet. A business pays for a building in full the month it orders it and
     * the book value above counts only what has finished - so for the whole
     * build the money was gone and the asset was not there, and a sector that
     * had borrowed to build was insolvent by the ratio the next month. Traced
     * on the playtest's own founding: Industry ordered its first plant on
     * $10.8M of credit at month 3, was written down to nothing at month 4
     * (principal $10.8M against assets of -$61), and the bank ate the whole
     * loan before the plant had opened at month 6. That is the "firm being
     * refinanced on a loop" the credit write-ups kept finding: every plant a
     * sector ever built on credit defaulted a month later, for the length of
     * the project.
     *
     * Real books carry it as construction in progress. So do these now.
     */
    public double getWorkInProgressByCategory(BuildingType category) {
        double total = 0;
        for (BuildingsStacks stack : stacks) {
            BuildingsTemplate t = stack.getBuilding();
            if (t.getCategory() != category || stack.getUnderConstruction() <= 0) continue;
            total += stack.getUnderConstruction()
                    * (t.getCashCost() + t.getConstructionMaterials() * materialsCost);
        }
        return total;
    }

    /** Finished and unfinished together - what the sector's buildings are worth. */
    public double getBuildingsValueByCategory(BuildingType category) {
        return getBookValueByCategory(category) + getWorkInProgressByCategory(category);
    }

    /**
     * The same array, for one named building rather than a whole category.
     *
     * Exists so the bank can be charged its own tellers. Its jobs are part of
     * the commercial category's payroll, and telling the two apart is the whole
     * of what a bank's income statement needs that the category total cannot
     * give it.
     */
    public long[] getJobArrayByName(String name) {
        long[] jobs = new long[JobType.values().length];
        for (BuildingsStacks stack : stacks) {
            if (!stack.getBuilding().getName().equals(name)) continue;
            for (int j = 0; j < jobs.length; j++) {
                jobs[j] += stack.getTotalJobs(jobTypes[j]);
            }
        }
        return jobs;
    }

    public long[] getJobArrayPerCategory(BuildingType category) {
        long[] jobs = new long[JobType.values().length];
        long[] wires = new long[jobs.length];

        for (int i = 0; i < stacks.size(); i++) {

            if (stacks.get(i).getBuilding().getCategory() == category) {
                boolean grid = Substations.isSubstation(stacks.get(i).getBuilding());

                for (int j = 0; j < jobs.length; j++) {
                    long n = stacks.get(i).getTotalJobs(jobTypes[j]);
                    jobs[j] += n;
                    if (grid) wires[j] += n;
                }

            }
        }

        // The grid units' posts the wires' load does not call for are nobody's: the utility payroll and its fill are struck on the posts offered (ASH1).
        for (int j = 0; j < jobs.length; j++) jobs[j] -= gridWithheld(wires[j]);
        return jobs;
    }

    /*
    ---------------------------------------------------------------------------
     */
    public long getConstructionMaterials() {
        return constructionMaterials;
    }

    public int getStackIndex(BuildingsTemplate template) {
        return template.getId();

    }

    public BuildingsTemplate getTemplate(int i) {
        for (BuildingsTemplate template : templates) {
            if (template.getId() == i) {
                return template;
            }
        }
        return null;
    }

    /** How many of template id {@code i} are finished and standing. */
    public long getQuantity(int i) {
        for (BuildingsStacks stack : stacks) {
            if (stack.getBuilding().getId() == i) {
                return stack.getQuantity();
            }
        }
        return 0;
    }

    public int getTemplateCount() {
        return templates.size();
    }

    public double[] getConstructionProgress() {
        double[] progress = new double[stacks.size()];

        for (int i = 0; i < stacks.size(); i++) {
            progress[i] = stacks.get(i).getConstructionProgress();
        }

        return progress;
    }

    /**
     * Every square foot the city has committed to buildings - standing and on
     * site both, since a half-built plant is occupying its plot.
     *
     * A load uses this as the allocation for a save without that key, or as
     * the footprint delta since a new save was written (AW2). New saves keep
     * the ledger's gap: fixture stacks may have been injected without taking ground.
     */
    public double getTotalLandFootprint() {
        double total = 0;
        for (BuildingsStacks stack : stacks) {
            total += stack.getBuilding().getLandSqFt()
                    * (stack.getQuantity() + stack.getUnderConstruction());
        }
        // ...and the ground a stopped shell or a demolition on site still holds
        // (0.7.22; ConstructionControl): the city's until the shell is
        // demolished and the demolition done.
        for (ConstructionControl.Shell shell : control.shells()) {
            BuildingsTemplate t = getTemplate(shell.templateId);
            if (t != null) total += t.getLandSqFt() * shell.buildings;
        }
        for (ConstructionControl.Demolition site : control.demolitions()) {
            // ...once its buildings have closed: until the month starts they
            // stand on their stack and hold it there.
            if (!site.closing) total += site.landSqFt;
        }
        // ...less the Paved Roads on site that are pavings (0.7.70;
        // ConstructionControl, F): each stands on its gravel road's ground,
        // which the gravel road holds until it opens.
        if (control.paving() > 0) {
            BuildingsTemplate paved = getTemplateByName(ConstructionControl.PAVE_TO);
            if (paved != null) total -= paved.getLandSqFt() * (double) control.paving();
        }
        return total;
    }

    /**
     * The part of getTotalLandFootprint() that the buildings `works` picks stand on (ET2): the same sum, over the
     * standing and on site, the stopped shells and the demolitions on site, of those templates alone - the ground
     * LandManager counts as works's (Game.standsAnywhere()), which a load without it puts back. A paving's gravel
     * road is never one.
     */
    public double getWorksLandFootprint(java.util.function.Predicate<BuildingsTemplate> works) {
        double total = 0;
        for (BuildingsStacks stack : stacks) {
            if (works.test(stack.getBuilding())) {
                total += stack.getBuilding().getLandSqFt() * (stack.getQuantity() + stack.getUnderConstruction());
            }
        }
        for (ConstructionControl.Shell shell : control.shells()) {
            BuildingsTemplate t = getTemplate(shell.templateId);
            if (t != null && works.test(t)) total += t.getLandSqFt() * shell.buildings;
        }
        for (ConstructionControl.Demolition site : control.demolitions()) {
            if (!site.closing && works.test(getTemplate(site.templateId))) total += site.landSqFt;
        }
        return total;
    }

    /**
     * Scraps finished buildings. The counterpart to addStack(), and the first
     * thing in the game that makes the city smaller.
     *
     * Only COMPLETED buildings go: a half-built one has a construction contract
     * behind it that has been partly billed and partly delivered, and unwinding
     * that is a different problem from a firm deciding it owns too much.
     *
     * The stack is left in place even when it empties, because the save format
     * indexes construction arrays by stack position and removing one would
     * shift every index after it. That is backlog item 5 biting from a new
     * direction. An empty stack is harmless within a city, but its place in
     * the list is part of how the month shares out the crews, so a load
     * stands it again where the save's stack order names it (0.7.103;
     * Game's load path, SaveFileCheck 8b).
     *
     * @return how many were actually scrapped, which may be fewer than asked
     */
    public long retire(BuildingsTemplate template, long quantity) {

        if (template == null || quantity <= 0) {
            return 0;
        }

        for (BuildingsStacks stack : stacks) {
            if (stack.getBuilding().getId() == template.getId()) {

                long scrapped = Math.min(quantity, stack.getQuantity());
                if (scrapped > 0) {
                    stack.removeQuantity(scrapped);
                }
                return scrapped;
            }
        }
        return 0;
    }

    /** How many of this kind may be taken down: all that stand, less the structures of homes a family or an estate holds the title to (HO1). Reads. */
    public long removable(BuildingsTemplate template) {
        BuildingsStacks stack = template == null ? null : getStack(template);
        return stack == null ? 0 : housing.removable(stack);
    }

    /** How many stacks exist, for callers checking a save's arrays line up. */
    public int getStackCount() {
        return stacks.size();
    }

    /**
     * Every stack, in the order the month shares the crews out over them (R1; EquipmentForms): a read-only view of the live list, so a caller that
     * adds a stack while walking it is walking a changed list. The stacks themselves are live; read them through their getters.
     */
    public List<BuildingsStacks> getStacksView() {
        return java.util.Collections.unmodifiableList(stacks);
    }

    /**
     * The buildings each stack lacks a piece of equipment on, by template id and then by the piece's id, for the save (R1; BuildingsStacks'
     * unfitted counts): only the templates with any, so a city with none unfitted writes none and an old save, which has none, reads as every
     * building fitted. A fresh map, not the stacks' own.
     */
    public java.util.Map<Integer, java.util.Map<String, Long>> getUnfittedById() {
        java.util.Map<Integer, java.util.Map<String, Long>> out = new java.util.TreeMap<>();
        for (BuildingsStacks stack : stacks) {
            if (stack.hasUnfitted()) out.put(stack.getBuilding().getId(), new java.util.TreeMap<>(stack.getUnfittedView()));
        }
        return out;
    }

    /**
     * ...and back onto the stacks the load path has put up (R1): each template's counts, clamped to what stands. A template this catalogue no
     * longer has, a stack the save did not put up and a piece the template no longer carries are skipped: a count for a piece nobody can fit
     * would hold a form's share up for ever. Null restores nothing.
     */
    public void restoreUnfitted(java.util.Map<Integer, java.util.Map<String, Long>> byId) {
        if (byId == null) return;
        for (java.util.Map.Entry<Integer, java.util.Map<String, Long>> e : byId.entrySet()) {
            if (e.getKey() == null || e.getValue() == null) continue;
            BuildingsTemplate t = getTemplate(e.getKey());
            BuildingsStacks stack = t == null ? null : getStack(t);
            if (stack == null) continue;
            for (java.util.Map.Entry<String, Long> piece : e.getValue().entrySet()) {
                if (piece.getKey() == null || piece.getValue() == null || t.getEquipment(piece.getKey()) == null) continue;
                stack.setUnfitted(piece.getKey(), piece.getValue());
            }
        }
    }

    /**
     * The equipment each site's orders froze, by template id (R1e; BuildingsStacks' lots), for the save: only the sites with a lot, so a
     * city founded the default way writes none and an old save, which has none, reads every building on site as loose - the whole
     * template, its pieces decided at the finish, as it was ordered. Copies, not the stacks' own.
     */
    public java.util.Map<Integer, List<BuildingsStacks.Lot>> getLotsById() {
        java.util.Map<Integer, List<BuildingsStacks.Lot>> out = new java.util.TreeMap<>();
        for (BuildingsStacks stack : stacks) {
            List<BuildingsStacks.Lot> lots = stack.getLots();
            if (!lots.isEmpty()) out.put(stack.getBuilding().getId(), lots);
        }
        return out;
    }

    /**
     * ...and back onto the sites the load path has put up (R1e), after their counts (restoreConstruction()): each lot clamped to what is
     * on site, a piece the template no longer carries dropped (Fitout.without()); a template this catalogue no longer has and a stack the
     * save did not put up are skipped. Null restores nothing.
     */
    public void restoreLots(java.util.Map<Integer, List<BuildingsStacks.Lot>> byId) {
        if (byId == null) return;
        for (java.util.Map.Entry<Integer, List<BuildingsStacks.Lot>> e : byId.entrySet()) {
            if (e.getKey() == null || e.getValue() == null) continue;
            BuildingsTemplate t = getTemplate(e.getKey());
            BuildingsStacks stack = t == null ? null : getStack(t);
            if (stack != null) stack.restoreLots(e.getValue());
        }
    }

    public long[] getUnderConstructionArray() {
        long[] progress = new long[stacks.size()];

        for (int i = 0; i < stacks.size(); i++) {
            progress[i] = stacks.get(i).getUnderConstruction();
        }

        return progress;
    }

    /* ----------------------------------------------------------------------
     * Construction state for the save, keyed by template id.
     *
     * The pair below this (getConstructionProgress / getUnderConstructionArray)
     * returns one entry per STACK, in whatever order the player happened to
     * build things. The load path recreates stacks in template-id order and
     * only for templates with a completed quantity - so a building that was
     * purely under construction left no stack at all, every later position
     * shifted, and the arrays were refused wholesale. That is why in-progress
     * construction never survived a save.
     *
     * Keyed by id, the way buildings[] already is, position stops mattering.
     * The old methods are kept because saves written before this change are
     * still in the old shape and the load path still has to read them.
     * -------------------------------------------------------------------- */

    /**
     * The highest id in the catalogue, not the number of templates.
     *
     * These are not the same thing and assuming they are is a live hazard: ids
     * come from buildings.json, so deleting one building leaves twelve
     * templates whose ids still run to 12, and an array sized by the count is
     * one short of the id it has to hold.
     */
    public int getMaxTemplateId() {
        int max = -1;
        for (BuildingsTemplate template : templates) {
            max = Math.max(max, template.getId());
        }
        return max;
    }

    public double[] getConstructionProgressById() {
        double[] out = new double[getMaxTemplateId() + 1];
        for (BuildingsStacks stack : stacks) {
            int id = stack.getBuilding().getId();
            if (id >= 0 && id < out.length) {
                out[id] = stack.getConstructionProgress();
            }
        }
        return out;
    }

    public long[] getUnderConstructionById() {
        long[] out = new long[getMaxTemplateId() + 1];
        for (BuildingsStacks stack : stacks) {
            int id = stack.getBuilding().getId();
            if (id >= 0 && id < out.length) {
                out[id] = stack.getUnderConstruction();
            }
        }
        return out;
    }

    /** Material the sites still have to draw, by template id. See BuildingsStacks.materialsOwed. */
    public double[] getMaterialsOwedById() {
        double[] out = new double[getMaxTemplateId() + 1];
        for (BuildingsStacks stack : stacks) {
            int id = stack.getBuilding().getId();
            if (id >= 0 && id < out.length) {
                out[id] = stack.getMaterialsOwed();
            }
        }
        return out;
    }

    /** Material delivered to a template's sites from the yard: off what they owe. See Game.deliverYardToSites. */
    public void deliverToSites(BuildingsTemplate template, double units) {
        BuildingsStacks stack = getStack(template);
        if (stack != null) stack.deliverMaterials(units);
    }

    /** The builders' price for an order, on the stack it was placed on. See BuildingsStacks.contractValue. */
    public void bookContract(BuildingsTemplate template, double amount) {
        BuildingsStacks stack = getStack(template);
        if (stack != null) stack.bookContract(amount);
    }

    /** ...and who placed it, with the material units it will draw beyond the yard and the allowance priced in for them (0.7.19), and the share of the tax on it the payer gets back (EconomyManager.taxRecoveredShare()). */
    public void bookContract(BuildingsTemplate template, String payer, double recovered,
                             double amount, double units, double allowance) {
        BuildingsStacks stack = getStack(template);
        if (stack != null) stack.bookContract(payer, recovered, amount, units, allowance);
        // ...and on the run the construction page reads "paid" off (0.7.22).
        if (stack != null && amount > 0) control.runFor(template.getId()).billed += amount;
    }

    /**
     * The points an order of {@code payer}'s put on site (FC2b), booked after its contract (bookContract()): what a payer's
     * share of a shared site is read by (BuildingsStacks.homePointsShare()).
     */
    public void noteContractPoints(BuildingsTemplate t, String payer, double points) {
        BuildingsStacks stack = t == null ? null : getStack(t);
        if (stack != null) stack.addPoints(payer, points);
    }

    /** One payer's contract on one template's sites, as the save carries it (0.7.19). */
    public static final class ContractRecord {
        public int templateId;
        public String payer;
        public boolean creditable;
        /** The share of the tax on it the payer gets back; absent from a save written before the rebates, which read it off creditable. */
        public Double recovered;
        public double value, units, allowance;
        /** The points of work its orders put on site still owed (FC2b); absent from an older save, which reads none. */
        public double points;
        /** Whether it is a contract handed to the foreign crews (FC2b; BuildingsStacks.getAbroadContracts()), not a home one. */
        public boolean abroad;
    }

    /** Every payer's contract on site, for the save. */
    public java.util.List<ContractRecord> getContractRecords() {
        java.util.List<ContractRecord> out = new java.util.ArrayList<>();
        for (BuildingsStacks stack : stacks) {
            for (BuildingsStacks.Contract c : stack.getContracts()) {
                ContractRecord r = new ContractRecord();
                r.templateId = stack.getBuilding().getId();
                r.payer = c.payer;
                r.creditable = c.creditable;
                r.recovered = c.getRecovered();
                r.value = c.getValue();
                r.units = c.getUnits();
                r.allowance = c.getAllowance();
                r.points = c.getPoints();
                out.add(r);
            }
            // ...and the ones handed to the foreign crews (FC2b), marked.
            for (BuildingsStacks.Contract c : stack.getAbroadContracts()) {
                ContractRecord r = new ContractRecord();
                r.templateId = stack.getBuilding().getId();
                r.payer = c.payer;
                r.creditable = c.creditable;
                r.recovered = c.getRecovered();
                r.value = c.getValue();
                r.units = c.getUnits();
                r.allowance = c.getAllowance();
                r.points = c.getPoints();
                r.abroad = true;
                out.add(r);
            }
        }
        return out;
    }

    /** ...and back onto the stacks the load path has put up. */
    public void restoreContractRecords(java.util.List<ContractRecord> records) {
        if (records == null) return;
        for (ContractRecord r : records) {
            if (r == null || r.payer == null) continue;
            BuildingsTemplate t = getTemplate(r.templateId);
            BuildingsStacks stack = t == null ? null : getStack(t);
            double recovered = r.recovered != null ? r.recovered : (r.creditable ? 1 : 0);
            if (stack != null) stack.restoreContract(r.payer, recovered, r.value, r.units, r.allowance, r.points, r.abroad);
        }
    }

    /**
     * Every stack's contract read as one payer's, for a save from before the
     * payers were kept (0.7.19; Game, OLD CONTRACTS): the whole contract
     * left, the material its sites still owe, and an allowance of the
     * contract less the work still owed at the cash cost it was priced at,
     * and the share of the tax its payer gets back on a building of it.
     * A stack that already has its payers is left alone.
     */
    public void inferContracts(java.util.function.Function<BuildingsTemplate, String> payerOf,
                               java.util.function.ToDoubleBiFunction<String, BuildingsTemplate> recovers) {
        for (BuildingsStacks stack : stacks) {
            if (!stack.getContracts().isEmpty()) continue;
            double left = stack.getContractValue();
            double units = stack.getMaterialsOwed();
            if (left <= 0 && units <= 0) continue;
            BuildingsTemplate t = stack.getBuilding();
            int per = t.getConstructionPoints();
            double owed = stack.pointsOnSite() - stack.getConstructionProgress();
            double work = per > 0 ? t.getCashCost() * Math.max(0, owed) / per : 0;
            String payer = payerOf.apply(t);
            stack.restoreContract(payer, recovers.applyAsDouble(payer, t), left, units, Math.max(0, left - work));
        }
    }

    /** One order book, spread over the sites by the points they still owe. For a save from before the book was kept per stack. */
    public void spreadContracts(double unearned) {
        if (unearned <= 0) return;
        double owed = getRemainingConstructionPoints();
        if (owed <= 0) return;
        for (BuildingsStacks stack : stacks) {
            double points = stack.pointsOnSite()
                    - stack.getConstructionProgress();
            if (points > 0) stack.setContractValue(unearned * points / owed);
        }
    }

    /** The builders' contracts still on site, by template id. */
    public double[] getContractValueById() {
        double[] out = new double[getMaxTemplateId() + 1];
        for (BuildingsStacks stack : stacks) {
            int id = stack.getBuilding().getId();
            if (id >= 0 && id < out.length) {
                out[id] = stack.getContractValue();
            }
        }
        return out;
    }

    /** ...and in total, for the screens. */
    public double getMaterialsOwed() {
        double total = 0;
        for (BuildingsStacks stack : stacks) total += stack.getMaterialsOwed();
        return total;
    }

    /**
     * Puts a template's in-progress work back onto its stack.
     *
     * Deliberately does not create the stack: the load path decides what exists,
     * and a restore that quietly conjures a stack for an id the save no longer
     * recognises would hide a real problem. Returns false in that case instead.
     */
    public boolean restoreConstruction(int templateId, long underConstruction,
                                       double progress, double materialsOwed, double contractValue) {
        for (BuildingsStacks stack : stacks) {
            if (stack.getBuilding().getId() == templateId) {
                stack.setUnderConstruction(underConstruction);
                stack.setConstructionProgress(progress);
                stack.setMaterialsOwed(materialsOwed);
                stack.setContractValue(contractValue);
                return true;
            }
        }
        return false;
    }

    public void setConstructionProgress(double[] progress) {
        if (progress.length != stacks.size()) {
            throw new IllegalArgumentException("Array length must match number of stacks.");
        }

        for (int i = 0; i < stacks.size(); i++) {
            stacks.get(i).setConstructionProgress(progress[i]);
        }
    }

    public void setUnderConstructionArray(int[] progress) {
        if (progress.length != stacks.size()) {
            throw new IllegalArgumentException("Array length must match number of stacks.");
        }

        for (int i = 0; i < stacks.size(); i++) {
            stacks.get(i).setUnderConstruction(progress[i]);
        }
    }

    public void setConstructionMaterials(long constructionMaterials) {
        this.constructionMaterials = constructionMaterials;
    }

    public void clearStacks() {
        housing.clear();
        stacks.clear();
        postsMoved();
    }

    /**
     * Takes the order's materials out of the yard, importing whatever is short.
     *
     * MOVES STOCK, DOES NOT BILL (backlog item 1)
     *
     * This used to also write the import bill into a `cost` field, drained by a
     * getSetCost() that every caller had to remember to call. Three things were
     * wrong with that at once:
     *
     *   - it was `cost =`, not `cost +=`, so two orders short of materials in
     *     one month lost the first bill entirely
     *   - the drain lived inside calculateTotalCost(), which is the QUOTE the
     *     build screen shows. Asking the price changed the price: after a
     *     private investor built six stores, the player's quote for their own
     *     twenty houses read $2,600, and reading it a second time read $1,800.
     *     The $800 difference was the investor's materials, about to be charged
     *     to the city because buildFor() never drained the field
     *   - and it was a second, redundant copy of a number every caller already
     *     computes for itself: processBuildOrder(), buildFor() and
     *     calculateTotalCost() each work out the shortage from the same yard
     *     stock and the same order, and each bills its own payer for it
     *
     * So the field is gone rather than patched. The yard is stock, the bill is
     * the caller's, and a quote is a quote.
     */
    public void handleConstructionMaterials(long required) {
        takeFromYard(required);
    }

    /**
     * Takes what the yard has, up to what was asked. The rest is the
     * caller's to find - from the materials plant or the world, through
     * Markets.draw() - and the caller bills whoever is building.
     *
     * @return units actually taken from the yard
     */
    public long takeFromYard(long required) {
        long taken = Math.max(0L, Math.min(required, constructionMaterials));
        constructionMaterials -= taken;
        return taken;
    }

    public BuildingsStacks getStack(BuildingsTemplate template) {
        for (BuildingsStacks stack : stacks) {
            if (template.equals(stack.getBuilding())) {
                return stack;
            }
        }

        return null;
    }

    private static final NumberFormat formatter = NumberFormat.getNumberInstance(Locale.CANADA);

    static {
        formatter.setMaximumFractionDigits(2);
        formatter.setMinimumFractionDigits(0);
    }

    public void resetBuildingManager() {
        clearStacks();
        // The yard's founding stock: one month of its own output, which is what
        // Game.newGame() seeds too. This read 80 - the base yard before it was
        // quadrupled, in units that were then repriced - and had no callers.
        constructionMaterials = BASE_MATERIALS;
    }


    /** Every template's price, and the materials the city is holding, in the new unit. */
    public void redenominate(double scale) {
        premiumDust *= scale;
        for (BuildingsTemplate t : templates) {
            if (t != null) t.redenominate(scale);
        }
        for (BuildingsStacks s : stacks) s.redenominate(scale);
        control.redenominate(scale);
        materialsCost *= scale;
        abroadBill *= scale;
        // ...and the rate kept for the world's price of a point (REV-FC2, the second review): the D$ per US$ is in today's
        // unit, EconomyManager.redenominate() scales its own and hands it on at the next strike only, so until then the
        // builders read the old unit's rate - the materials' price, struck from it, is scaled on the line above.
        exchangeRate *= scale;
    }


    /** Re-seeds every template's price at a given unit - since 0.7.42 the unit over the expected price level, every month (Game.restrikeMoneyConstants()). See Denomination. */
    public void seedConstants(double unit) {
        for (BuildingsTemplate t : templates) {
            if (t != null) t.seedConstants(unit);
        }
    }

}
