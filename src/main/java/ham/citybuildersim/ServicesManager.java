package ham.citybuildersim;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.function.ToDoubleFunction;

public class ServicesManager {

    private final BuildingManager buildingManager;

    private final UtilitiesHandler utilitiesHandler;
    private final InfrastructureManager infrastructureManager;

    // universal
    private final double[] fillRate = new double[11];

    // utilities labor - kept split so the utilities report can attribute
    // payroll to electricity or water rather than showing one lump
    private final double[] utilityWages = new double[11];
    private final long[] electricityJobs = new long[11];
    private final long[] waterJobs = new long[11];

    public ServicesManager(BuildingManager buildingManager) {
        this.buildingManager = buildingManager;
        utilitiesHandler = new UtilitiesHandler();
        infrastructureManager = new InfrastructureManager();
    }

    /**
     * Where the fresh water limit comes from (0.7.59, batch J2): the city's
     * land and rights, read each time the services update - Game hands in
     * Game.getFreshCap() - so every path that updates them (the month, the
     * load, the engine) reads today's land. Null, as a bare fixture leaves
     * it, is no limit: the handler's infinite cap. See UtilitiesHandler,
     * THE FRESH WATER LIMIT.
     */
    private DoubleSupplier freshCapSource;

    public void setFreshCapSource(DoubleSupplier source) {
        this.freshCapSource = source;
    }

    /**
     * The steam share of a sector, by its key (R0c, the steam form; Sector.setSteamShare()): Game hands in the sectors' own. A factory that turns
     * its shafts with a steam engine draws that share of its power from no grid, so the grid's demand is its draw less the share - the same draw
     * the sector's bill is struck on. Null, as a bare fixture leaves it, and a share of 0 are no steam: the draw is the building's, to the bit.
     */
    private java.util.function.ToDoubleFunction<String> steamShareSource;

    public void setSteamShareSource(java.util.function.ToDoubleFunction<String> source) {
        this.steamShareSource = source;
    }

    /**
     * The sector of a key, which holds the activity each of its buildings' draw was settled at (PL1; Sector, THE POWER IT DRAWS FOLLOWS WHAT IT
     * DOES): Game hands in the registry's. Null, as a bare fixture leaves it, and a key of no sector (the city's own buildings, the bank) are a
     * building that draws whole.
     */
    private java.util.function.Function<String, Sector> ownerSource;

    public void setOwnerSource(java.util.function.Function<String, Sector> source) {
        this.ownerSource = source;
    }

    /** The sector that holds a building's activity, or null for one that draws whole. */
    private Sector ownerOf(BuildingsTemplate t) {
        return ownerSource == null || !t.isOwnedBySector() ? null : ownerSource.apply(t.getSector());
    }

    /** The share of an unbilled home's own draw the year lets it draw (Sector.drawScale(), PW8): Real Estate's, which holds the year; 1 in a bare fixture. */
    private double homeDrawScale(BuildingsTemplate t) {
        Sector homes = ownerSource == null ? null : ownerSource.apply(Sectors.REAL_ESTATE);
        return homes == null ? 1 : homes.drawScale(t);
    }

    /** What a building draws from the grid at the activity the month settled (Sector.powerBought(), PL1), less the part its sector turns with steam (R0c). */
    private double gridDraw(BuildingsTemplate t) {
        Sector owner = ownerOf(t);
        return lessSteam(t, owner == null ? t.powerBought() : owner.powerBought(t));
    }

    /** ...at the activity a forecast plans for (Sector.plannedActivity(), PL1). */
    private double plannedDraw(BuildingsTemplate t) {
        Sector owner = ownerOf(t);
        return lessSteam(t, owner == null ? t.powerBought() : owner.plannedPowerBought(t));
    }

    /** What a building's works sell the grid at the activity the month settled (Sector.powerSold(), PL1). */
    private double worksPower(BuildingsTemplate t) {
        Sector owner = ownerOf(t);
        return owner == null ? t.powerSold() : owner.powerSold(t);
    }

    /** A building's draw from the grid, less the part its sector turns with steam: the draw itself while no share is set. */
    private double lessSteam(BuildingsTemplate t, double draw) {
        if (steamShareSource == null || !(draw > 0) || !BuildingsTemplate.isBilledForUtilities(t)) return draw;
        double steam = steamShareSource.applyAsDouble(t.getSector());
        return steam > 0 ? draw * (1 - steam) : draw;
    }

    /**
     * The grid units a month the Hydrogen Steel Works fitted with FE10's electrolysers no longer draw, net of their sector's steam share
     * (R6d, REV-R6d P1): EquipmentForms sets it from the works' counts at every pass (HeavyIndustry.getGridUnitsSaved()), and the sector as it settles
     * the activity the works' draw follows (PL1; HeavyIndustry.settleActivity()), 0 in a city founded today's way. The
     * grid is sized and rationed for the power drawn from it, so the saving comes off the city's demand and the draw invoiced, as the sector's own bill
     * takes it off (HeavyIndustry.setElectricityConsumption()). 0, to the bit, with no works fitted.
     */
    private double electrolyserSaving;

    /** ...and what they save of the load a forecast plans for (PL1). */
    private double electrolyserPlanned;

    public void setElectrolyserSaving(double units) {
        setElectrolyserSaving(units, units);
    }

    /** ...at the settled activity, and at the one a forecast plans for (PL1). */
    public void setElectrolyserSaving(double units, double planned) {
        electrolyserSaving = Double.isFinite(units) && units > 0 ? units : 0;
        electrolyserPlanned = Double.isFinite(planned) && planned > 0 ? planned : 0;
    }

    public double getElectrolyserSaving() { return electrolyserSaving; }

    /** A draw the grid is asked for, less the electrolysers' saving, kept at 0 or more; the draw itself, to the bit, while none is saved. */
    private double lessElectrolysers(double draw) {
        return electrolyserSaving > 0 ? Math.max(0, draw - electrolyserSaving) : draw;
    }

    /** ...and the load a forecast plans for, less what they save of it (PL1). */
    private double plannedLessElectrolysers(double draw) {
        return electrolyserPlanned > 0 ? Math.max(0, draw - electrolyserPlanned) : draw;
    }

    // ===============================
    // MAIN UPDATE
    // ===============================

    public void updateServices() {

        updateProduction();
        updateLabor();
        updateHandlers();

    }

    // ===============================
    // UPDATE PHASES
    // ===============================

    private void updateProduction() {

        // The grid and the wells the city was founded with, one set for each founding endowment it holds (FW9, 2026-10-25).
        utilitiesHandler.setFoundingEndowments(buildingManager.getFoundingEndowments());

        // electricity
        updateByCategoryHandlerDouble(
                BuildingType.ELECTRICITY,
                utilitiesHandler::setWattsProduction,
                BuildingsTemplate::getProduction1);

        // ...and the plants themselves, each with its count, for the month's merit order (PW1; UtilitiesHandler, THE MERIT ORDER).
        Map<BuildingsTemplate, Long> plants = new LinkedHashMap<>();
        for (BuildingsTemplate t : buildingManager.getTemplates()) {
            if (t.getCategory() != BuildingType.ELECTRICITY || Substations.isSubstation(t)) continue;
            long n = buildingManager.getQuantity(t.getId());
            if (n > 0) plants.put(t, n);
        }
        utilitiesHandler.setPlants(plants);

        // ...every building's draw past the power it makes itself, and what the works make past their
        // own draws, sold to the grid (0.7.112, batch I2; UtilitiesHandler, THE POWER THE WORKS MAKE):
        // none sold while no works that makes power stands (since 0.7.123 the Coke Ovens, the Blast
        // Furnace and the Oxygen Steel Shop make some), each at the activity its sector settled (PL1).
        // ...less what a sector turns with steam on site (R0c, the steam form) and what the works with FE10's electrolysers no longer draw (R6d): the grid is sized and rationed for the power drawn from it.
        utilitiesHandler.setWattsConsumption(lessElectrolysers(buildingManager.getTotalDouble(this::gridDraw)));
        // ...and the load a forecast plans for: the same buildings with no month's order cutting their run (PL1; UtilitiesHandler.getPlannedConsumption()).
        utilitiesHandler.setPlannedConsumption(Math.max(utilitiesHandler.getConsumption(),
                plannedLessElectrolysers(buildingManager.getTotalDouble(this::plannedDraw))));
        updateHandlerDouble(
                utilitiesHandler::setWorksPower,
                this::worksPower);

        // water
        updateByCategoryHandlerDouble(
                BuildingType.WATER,
                utilitiesHandler::setWaterProduction,
                BuildingsTemplate::getProduction1);

        // ...kept apart by what each draws (0.7.59): the fresh plants, held
        // to the city's fresh water, and the desalination plants, which the
        // limit does not reach. Beside the total above, which stays the sum
        // it always was - an uncapped city's water is the old formula to the bit.
        utilitiesHandler.setWaterSources(
                buildingManager.getTotalByCategoryDouble(BuildingType.WATER,
                        t -> t.isSeaWater() ? 0 : t.getProduction1()),
                buildingManager.getTotalByCategoryDouble(BuildingType.WATER,
                        t -> t.isSeaWater() ? t.getProduction1() : 0));
        utilitiesHandler.setFreshCap(freshCapSource == null
                ? Double.POSITIVE_INFINITY : freshCapSource.getAsDouble());
        // ...and the power the works draw, which the water's books buy of the power's since PW1-W (UtilitiesHandler, THE WATER'S POWER).
        utilitiesHandler.setWaterWorksDraw(buildingManager.getTotalByCategoryDouble(BuildingType.WATER, t -> t.isSeaWater() ? 0 : gridDraw(t)),
                buildingManager.getTotalByCategoryDouble(BuildingType.WATER, t -> t.isSeaWater() ? gridDraw(t) : 0));

        // every building standing draws water, whatever its category - the
        // mirror of the electricity draw above
        updateHandlerDouble(
                utilitiesHandler::setBuildingWaterDraw,
                BuildingsTemplate::getWaterConsumption);

        // Sector-owned buildings are invoiced, including rental homes through
        // Real Estate, less the power of the homes the households live in,
        // which they are billed themselves since PW8 (HomePower): the vacant
        // doors, the estates' and leavers' homes and Real Estate's other
        // buildings stay Real Estate's, and the homes' water. Residents'
        // per-person draw, city buildings and the bank remain unbilled.
        //
        // The sector template replaced a hand-kept list of four categories:
        // every sector's statement charges its own buildings. RES3 includes
        // rental homes in that invoice (BuildingsTemplate.isBilledForUtilities).
        // The old list had at one
        // point left 73% of the city's power billed to nobody while the
        // utility booked revenue on all of it - money from nowhere. The
        // utility's REVENUE is read off the statements themselves (see
        // UtilitiesHandler.setBilledRevenue); these two draws are what the
        // utilities screen shows as "invoiced to somebody".
        utilitiesHandler.setBilledElectricityDraw(lessElectrolysers(
                buildingManager.getTotalDouble(
                        t -> BuildingsTemplate.isBilledForUtilities(t) ? gridDraw(t) : 0)));

        utilitiesHandler.setBilledWaterDraw(
                buildingManager.getTotalDouble(
                        t -> BuildingsTemplate.isBilledForUtilities(t) ? t.getWaterConsumption() : 0));

        // Only unbilled homes belong in this second category. Rental homes
        // already occur in the billed category and must not be counted twice.
        utilitiesHandler.setHomesDraw(
                buildingManager.getTotalDouble(
                        t -> t.getCategory() == BuildingType.RESIDENTIAL && !BuildingsTemplate.isBilledForUtilities(t) ? t.getElectricityConsumption() * homeDrawScale(t) : 0),
                buildingManager.getTotalDouble(
                        t -> t.getCategory() == BuildingType.RESIDENTIAL && !BuildingsTemplate.isBilledForUtilities(t) ? t.getWaterConsumption() : 0));

        updateInfrastructure();
    }

    /**
     * Recomputes the road network from what is standing right now.
     *
     * Capacity comes from the INFRASTRUCTURE buildings, load from every building
     * in the city - the same whole-city sweep the power draw uses, and for the
     * same reason: a house generates traffic exactly as it draws current,
     * whoever owns it.
     *
     * Both read the standing stock only, so a road still under construction
     * carries nothing and a factory still under construction sends no trucks.
     * You cannot relieve congestion by ordering a road, only by finishing one.
     *
     * PUBLIC, AND CALLED TWICE A MONTH ON PURPOSE
     *
     * This is a pure function of the building stock and holds no history, which
     * makes it the one piece of derived state that can safely be recomputed at
     * any point - and it has to be, because the economy reads it mid-month,
     * after construction has completed but before updateServices() runs.
     *
     * Leaving it to the end-of-month sweep alone cost a round trip: the live
     * game ran a month against the network as it stood before that month's
     * buildings opened, while a reloaded save recomputed it from the stock the
     * month ENDED on. Same city, two different sales-tax figures, and the save
     * check caught it as a $0.51 drift in next month's income. Energy and water
     * have the same one-month lag and it has never shown, because it only
     * matters once a ratio is actually below 1 - the reason a sector with
     * nothing in it proves nothing about that sector.
     */
    public void updateInfrastructure() {

        updateByCategoryHandlerDouble(
                BuildingType.INFRASTRUCTURE,
                infrastructureManager::setBuiltCapacity,
                BuildingsTemplate::getCapacity);

        /*
         * THE TOTAL IS THE SWEEP IT HAS ALWAYS BEEN - untouched, on purpose.
         * The three streams below are read beside it rather than summed into
         * it: every template's three loads add to its own roadLoad to the bit,
         * but adding them up per stream is a different floating-point order
         * from adding them up per building, and eight ensemble seeds proved
         * that is enough to make a different city over 333 years. See
         * InfrastructureManager.setBreakdown().
         */
        updateHandlerDouble(
                infrastructureManager::setLoad,
                BuildingsTemplate::getRoadLoad);

        double[] streams = new double[Traffic.values().length];
        for (Traffic stream : Traffic.values()) {
            final Traffic s = stream;
            streams[s.ordinal()] = buildingManager.getTotalDouble(t -> t.loadOf(s));
        }
        infrastructureManager.setBreakdown(streams);

        /*
         * AND WHAT THE CITY HAS BUILT TO CARRY IT WITH. Highway capacity is
         * each road's capacity weighted by how grade-separated it is, so a city
         * of gravel reads zero and nothing about it changes; transit is the
         * plain sum of what the trams and buses could carry, before the road
         * under them is taken into account. See InfrastructureManager.setModes.
         */
        infrastructureManager.setModes(
                buildingManager.getTotalDouble(t -> t.getCapacity() * t.getFreightGrade()),
                buildingManager.getTotalDouble(BuildingsTemplate::getTransitCapacity));

        /*
         * ...AND WHAT SPLITS IT INTO STREETS AND HIGHWAYS (FR7, 2026-10-18):
         * the raw capacity of the highways standing (not weighted by grade,
         * which is the freight relief's), the ground under every standing
         * building, and the road load of the freight gates - the yards, the
         * Truck Depots and the sea terminals send their trips through whole.
         * All pure functions of the stock, so none is saved. See
         * InfrastructureManager, STREETS AND HIGHWAYS, TWO NEEDS.
         */
        infrastructureManager.setThrough(
                buildingManager.getTotalDouble(t -> t.isHighway() ? t.getCapacity() : 0),
                buildingManager.getTotalDouble(BuildingsTemplate::getLandSqFt),
                buildingManager.getTotalByCategoryDouble(BuildingType.RAIL, BuildingsTemplate::getRoadLoad)
                        + buildingManager.getTotalByCategoryDouble(BuildingType.HAULAGE, BuildingsTemplate::getRoadLoad)
                        + buildingManager.getTotalByCategoryDouble(BuildingType.PORTS, BuildingsTemplate::getRoadLoad));
    }

    /** The fare the player set, which decides how many of them ride. See TaxPolicy. */
    public void updateTransitFare(double fare) {
        infrastructureManager.setFare(fare);
    }

    private void updateLabor() {

        utilitiesHandler.updateJobFillRate(fillRate);
        utilitiesHandler.updateUtilitiyWages(utilityWages, electricityJobs, waterJobs);
    }

    private void updateHandlers() {
        utilitiesHandler.updateUtilitiesHandler();
    }

    // ===============================
    // INPUT FROM OTHER SYSTEMS
    // ===============================

    // NOTE: this used to be named updateIndustrialWages() - a copy-paste of
    // EconomyManager's method name that had nothing to do with what this does.
    // It applies the general per-job-tier wage rate array to the utilities'
    // jobs. Construction left here for the sector template (2026-09-11): it
    // is a Sector now, paid through EconomyManager like the other six.
    public void updateServiceWages(double[] wages) {

        copyArray(wages, utilityWages);

        // ELECTRICITY and WATER are staffed out of the same utility payroll and
        // share averageUtilityFill, but are tracked separately so the report can
        // show them as two businesses. UtilitiesHandler sums them for the fill.
        copyArray(
                buildingManager.getJobArrayPerCategory(BuildingType.ELECTRICITY),
                electricityJobs
        );

        copyArray(
                buildingManager.getJobArrayPerCategory(BuildingType.WATER),
                waterJobs
        );
    }

    public void updateJobFillRate(double[] fillRate) {
        copyArray(fillRate, this.fillRate);
    }

    // ===============================
    // GETTERS
    // ===============================

    public UtilitiesHandler getUtilitiesHandler() {
        return utilitiesHandler;
    }

    public InfrastructureManager getInfrastructureManager() {
        return infrastructureManager;
    }

    public double getEnergyRatio() {
        return utilitiesHandler.getEnergyRatio();
    }

    public double getWaterRatio() {
        return utilitiesHandler.getWaterRatio();
    }

    /**
     * What congestion lets the city actually get done, 0.35 to 1.
     *
     * Sits alongside getEnergyRatio() and getWaterRatio() deliberately: three
     * municipal capacities, three throttles on the same private activity, all
     * applied at the same point in the month.
     */
    public double getRoadRatio() {
        return infrastructureManager.getThroughputRatio();
    }

    /**
     * What the CITY earns from the services it owns - now utilities only.
     *
     * Construction used to be subtracted here, so the city paid the
     * construction sector's wages every month on top of paying for the
     * buildings themselves. Construction bills its customers now and settles
     * its own payroll out of that revenue, so taking it off the city's books
     * here would be charging the same wages twice.
     */
    public double getServiceNetIncome() {
        return utilitiesHandler.getUtilityIncome();
    }

    public double getPricePerWatt() {
        return utilitiesHandler.getPricerPerWatt();
    }

    /** The city's price of a fuel the plants burn (PW1); null: the world's. Passed to the utility's merit order. */
    public void setFuelPrice(ToDoubleFunction<Good> cityPrice) {
        utilitiesHandler.setFuelPrice(cityPrice);
    }

    /** City money per world thousand, for the plants' upkeep (PW1); null: 1, at par. */
    public void setExchangeRate(DoubleSupplier rate) {
        utilitiesHandler.setExchangeRate(rate);
    }

    /** The calendar month, 1 to 12, for the season of the month's load (PW1); null: none. */
    public void setCalendarMonth(IntSupplier month) {
        utilitiesHandler.setCalendarMonth(month);
    }

    public double getPricePerWaterUnit() {
        return utilitiesHandler.getPricePerWaterUnit();
    }

    /** The water's price a planner reads, the year's mean (UtilitiesHandler.getMeanPricePerWaterUnit(), PW1-R). */
    public double getMeanPricePerWaterUnit() {
        return utilitiesHandler.getMeanPricePerWaterUnit();
    }

    /** The people's water draw. Buildings are picked up from the templates. */
    public void setPopulation(long population) {
        utilitiesHandler.setPopulation(population);
    }
    

    // ===============================
    // PRINTERS
    // ===============================

    public void printUtilityInfo() {
        utilitiesHandler.printUtilitiesInfo();
    }

    // ===============================
    // GENERIC BUILDING AGGREGATION
    // ===============================

    public void updateByCategoryHandlerDouble(
            BuildingType category,
            DoubleConsumer setter,
            ToDoubleFunction<BuildingsTemplate> getter) {

        setter.accept(
                buildingManager.getTotalByCategoryDouble(category, getter)
        );
    }

    public void updateHandlerDouble(
            DoubleConsumer setter,
            ToDoubleFunction<BuildingsTemplate> getter) {

        setter.accept(
                buildingManager.getTotalDouble(getter)
        );
    }

    // ===============================
    // GAME → HANDLER HELPERS
    // ===============================

    public void updateFromGame(DoubleConsumer setter, double value) {
        setter.accept(value);
    }

    public void updateFromGameInt(IntConsumer setter, int value) {
        setter.accept(value);
    }

    // ===============================
    // ARRAY HELPERS
    // ===============================

    private void copyArray(double[] source, double[] target) {
        System.arraycopy(source, 0, target, 0, Math.min(source.length, target.length));
    }

    private void copyArray(long[] source, long[] target) {
        System.arraycopy(source, 0, target, 0, Math.min(source.length, target.length));
    }

}
