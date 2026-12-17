/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ham.citybuildersim;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.DoubleSupplier;
import java.util.function.IntSupplier;
import java.util.function.ToDoubleFunction;
import java.util.function.Supplier;

/**
 *
 * @author Jerus
 */
public class UtilitiesHandler {

    public double production;
    /**
     * The kilowatts on site, plants and the founding grid. A new city starts
     * with the grid (PW1, 2026-11-11): the founding month's build step runs
     * before the first services update, and at 0 the advice read power as
     * short with no draw at all and ordered a plant - on PW1's ranking a
     * Coal Power Plant, 27.7k of an island's 64k, 125.7 months to build, so
     * the island's link waited (IslandLinkCheck 9, LandmassCheck 12).
     */
    public double baseProduction = BASE_GRID_KW;
    public double consumption;
    /** The load a forecast plans for (PL1; ServicesManager.updateProduction(), Sector.plannedActivity()): the draw itself where nobody has set another. */
    private double plannedConsumption;
    public double energyRatio;

    /* =====================================================================
       WATER SUPPLY

       Deliberately production-side only for now. Nothing draws water yet, so
       waterRatio sits at 1 and throttles nothing - consumption is the next
       piece of work, and sewage after that.

       Structured to mirror electricity exactly (base + labour fill -> output
       -> ratio against demand) so that wiring consumption in later is a
       matter of feeding setWaterConsumption(), not reworking this.
       ===================================================================== */

    /**
     * What the city can draw before it builds anything: the legacy wells and
     * the old municipal intake. Same role as the 10,000 kW the grid starts
     * with - enough to get going, nowhere near enough to grow into.
     */
    private static final double BASE_WATER_SUPPLY = 8000;

    /** The kilowatts the grid starts with, before a power plant is built (setWattsProduction()). */
    private static final double BASE_GRID_KW = 10000;

    /**
     * How many founding endowments the city holds (FW9, 2026-10-25;
     * BuildingManager.getFoundingEndowments()): 1 for a founded city. The
     * grid's 10,000 kW and the wells' 8,000 units are one founded city's, as
     * its hundred household places are, and a harness's copy K times over holds
     * K of them: the playtest's town at month 812 lives on the grid and the
     * wells almost alone, and its copy with one of each had 0.2% of its power
     * and 0.3% of its water in its first month. Set by ServicesManager each
     * time the services update.
     */
    private long foundingEndowments = 1;

    public void setFoundingEndowments(long endowments) { this.foundingEndowments = Math.max(1, endowments); }

    private double baseGrid()  { return BASE_GRID_KW * foundingEndowments; }
    public double getFoundingGridKw() { return baseGrid(); }
    private double baseWater() { return BASE_WATER_SUPPLY * foundingEndowments; }

    /**
     * Per-resident draw, in units of 10,000 gallons/month. 0.3 units = 3,000
     * gallons = about 100 gallons/day, the standard US residential figure.
     *
     * This is the people; each building adds its own draw on top (landscaping,
     * cooling, process water). Between them a House and its four residents come
     * to ~1.1 units = ~92 gal/person/day all in.
     */
    private static final double WATER_PER_PERSON = .3;

    /**
     * $50 per unit, i.e. $5 per 1,000 gallons. Real US municipal water runs
     * $4-6 per 1,000 gallons, so this is close to life and - deliberately -
     * affordable next to the wage table: a household of four pays about $55 a
     * month against the lowest full-time wage of $800.
     *
     * Today's figure, priced at the founding's level (times PriceLevel.FACTOR, EP1).
     * Since PW1-W the water's tariff before its works' power: the price a unit is
     * this and, while the sea's water is needed, the sea works' power over the water
     * the sea delivers, or spread over the water served while they stand mostly idle
     * (THE WATER'S POWER, below).
     */
    private double pricePerWaterUnit = .05 * PriceLevel.FACTOR;

    /* =====================================================================
       THE FRESH WATER LIMIT (0.7.59, batch J2; spec-land 2.3 and star 7)

       A Water Treatment Plant treats fresh water, and since the city's land
       is on the world (0.7.57) the city owns a measured area of lake and
       river. The plants together can treat no more than that area yields a
       month - the fresh cap - and the rest of their nameplate idles:

           fresh cap  = FRESH_UNITS_PER_KM2 x owned fresh km2 + the rights
           production = (the wells + desalination) x fill
                        + min(the fresh plants x fill, the fresh cap)

       The wells' BASE_WATER_SUPPLY is groundwater, outside the cap, so at
       zero fill production is still the wells', as before. A desalination
       plant draws the sea and the cap does not reach it. The rights are what
       an older city already pumped beyond its lakes (Game.getFreshRights()),
       so loading one idles nothing it had. Nothing is stored: the cap is the
       land's and the rights', read again each month (setFreshCap()).

       WITH THE CAP NOT BINDING THIS IS THE OLD FORMULA TO THE BIT - the
       nameplate total plus the wells times the fill, as it always was -
       and a handler nobody has told about any land (a bare fixture, as
       WaterCheck's first sections build) has an infinite cap.
       ===================================================================== */

    /**
     * Units of fresh water a month one square kilometre of owned lake or
     * river yields: the world's renewable river runoff (about 42,700 km3 a
     * year, Shiklomanov) over the world's river and stream area (773,000 km2,
     * Allen & Pavelsky 2018) is 5.524e7 m3 a km2 a year, 4.603e6 m3 a month,
     * or 121,600 units of 37.854 m3 (10,000 gallons). One Water Treatment
     * Plant's 60,000 needs 0.49 km2 of it.
     */
    public static final double FRESH_UNITS_PER_KM2 = 121_600;

    public double waterProduction;
    public double baseWaterProduction;

    /** The fresh plants' nameplate and the desalination plants', standing - the two parts of baseWaterProduction past the wells (0.7.59). */
    private double freshNameplate, desalNameplate;

    /** What the city's fresh water yields a month, the rights included; infinite until the city's land says otherwise (setFreshCap()). */
    private double freshCap = Double.POSITIVE_INFINITY;

    /** This month's fresh water treated - the fresh plants at their staffing, held to the cap - and the sea desalinated. */
    private double freshDrawn, desalOutput;
    public double buildingWaterDraw;
    public double residentWaterDraw;

    /**
     * The slice of demand that is actually invoiced: commercial and industrial
     * buildings. Residents draw the majority of the city's water but have no
     * cash to pay with, so billing them would be revenue from nowhere.
     */
    public double billedWaterDraw;
    public double waterConsumption;
    public double waterRatio = 1;

    //jobs
    private double[] utilityWages = new double[11];
    private long[] utilityJobs = new long[11];

    // Same payroll, split by which utility the job belongs to, so the report
    // can show two businesses rather than one lump.
    private double[] electricityWages = new double[11];
    private double[] waterWages = new double[11];
    private double[] fillRate = new double[11];

    private double averageUtilityFill = 1;

    public UtilitiesHandler() {

    }

    //updaters
    public void updateUtilitiesHandler() {
        updateEnergyRatio();
        updateWaterRatio();
    }

    //getters
    public double getEnergyRatio() {
        return energyRatio;
    }

    /** What commerce and light industry pay a kW a month: the struck book's commerce price (THE MERIT ORDER, PW1); the founding tariff until a month is struck. */
    public double getPricerPerWatt() {
        return struck.commercePrice;
    }

    /* -----------------------------------------------------------------------
       READ-ONLY ACCESSORS for the utilities screen. printUtilitiesInfo() is
       already a pure printer - it only reads these same fields - so the screen
       reads them live too and the two always agree.
       ----------------------------------------------------------------------- */
    public double getProduction()          { return production; }
    public double getBaseProduction()      { return baseProduction; }
    public double getConsumption()         { return consumption; }
    /** kW the city would draw with no works' month cut by its orders (PL1): the load a forecast plans for, at or over the draw, never under it. */
    public double getPlannedConsumption()  { return plannedConsumption; }
    public double getAverageUtilityFill()  { return averageUtilityFill; }

    public double getWaterProduction()     { return waterProduction; }
    public double getBaseWaterProduction() { return baseWaterProduction; }
    public double getWaterConsumption()    { return waterConsumption; }
    public double getBuildingWaterDraw()   { return buildingWaterDraw; }
    public double getResidentWaterDraw()   { return residentWaterDraw; }
    public double getBilledWaterDraw()     { return billedWaterDraw; }
    public double getUnbilledWaterDraw()   { return waterConsumption - billedWaterDraw; }
    public double getWaterRatio()          { return waterRatio; }

    /** The fresh water limit this month: FRESH_UNITS_PER_KM2 x the owned lakes and river, plus the rights (0.7.59); infinite when no land was given. */
    public double getFreshCap()            { return freshCap; }
    /** The Water Treatment Plants' nameplate, standing. */
    public double getFreshNameplate()      { return freshNameplate; }
    /** The fresh water treated this month: the fresh plants at their staffing, held to the cap. */
    public double getFreshDrawn()          { return freshDrawn; }
    /** The Desalination Plants' nameplate, standing. */
    public double getDesalNameplate()      { return desalNameplate; }
    /** The sea desalinated this month: their nameplate at the staffing. */
    public double getDesalOutput()         { return desalOutput; }

    /** Whether the fresh water limit holds the plants back this month: what they would treat at their staffing is more than the cap. */
    public boolean isFreshCapped() {
        return freshNameplate * averageUtilityFill > freshCap;
    }

    /** The share of what the fresh plants would treat at their staffing that the limit idles, 0 to 1: the Services page's "62% of the plants' nameplate idle". */
    public double getFreshIdleShare() {
        double could = freshNameplate * averageUtilityFill;
        return could > 0 ? Math.max(0, 1 - freshDrawn / could) : 0;
    }

    /** The fresh water a plant more would add at the staffing: what is left under the cap, never below nothing. */
    public double getFreshHeadroom() {
        return Math.max(0, freshCap - freshNameplate * averageUtilityFill);
    }

    /** What the works would produce fully staffed, held to the fresh water limit: the Services page's "at full staff" (0.7.59; baseWaterProduction until then). */
    public double getWaterAtFullStaff() {
        return freshNameplate > freshCap ? baseWater() + desalNameplate + freshCap : baseWaterProduction;
    }

    /**
     * The water the works produce at a staffing, by the rule above, from
     * its parts: the nameplate and the wells times the fill, unless the
     * fresh plants' share would pass the cap, when the wells and the sea are
     * times the fill and the fresh water is the cap; at no staffing at all,
     * the wells. updateWaterRatio()'s rule, written once for BuildAdvice to
     * reckon an order with and WaterCheck to assert against (the handler
     * keeps its own uncapped line, which sums the nameplate as it always
     * did).
     */
    public static double waterOutput(double fresh, double desal, double fill, double cap) {
        return waterOutput(fresh, desal, fill, cap, 1);
    }

    /** ...for a city holding that many founding endowments (FW9): the wells are one endowment's, times them. */
    public static double waterOutput(double fresh, double desal, double fill, double cap, long endowments) {
        double wells = BASE_WATER_SUPPLY * endowments;
        if (fill == 0) return wells;
        if (fresh * fill > cap) return (wells + desal) * fill + cap;
        return (fresh + desal + wells) * fill;
    }
    /** What a unit of water is billed at: the tariff and the struck book's water power a unit delivered (PW1-W); the tariff alone until a month strikes one. */
    public double getPricePerWaterUnit()   { return pricePerWaterUnit + getWaterPowerPerUnit(); }
    /** What a planner prices a unit of water at (PW1-R, REV-PW1-R): the tariff and the works' power a unit at the struck commerce price, the year's mean, the season left out, so a works' choice does not swing with the month; the bills charge getPricePerWaterUnit(), the season in. */
    public double getMeanPricePerWaterUnit() { return pricePerWaterUnit + (latestWater == null ? 0 : latestWater.marginalKwPerUnit() * struck.commercePrice); }
    /** The water's tariff before its works' power: main's constant, $50 a unit at the founding's level. */
    public double getWaterTariff()         { return pricePerWaterUnit; }

    /**
     * SERVED (0.7.41): what the grid generates over what the city asks of
     * it, unclamped - energyRatio's own fraction without its cap at 1, so
     * past 100% it keeps counting the headroom - CityNeeds.servedShare(): +∞
     * with nothing asked, 0 with an ask and nothing generating. What every
     * power gauge reads.
     */
    public double getPowerServed()         { return CityNeeds.servedShare(production, consumption); }
    /** ...and what the water works treat over what the city asks of them, waterRatio's fraction unclamped. */
    public double getWaterServed()         { return CityNeeds.servedShare(waterProduction, waterConsumption); }

    /* -----------------------------------------------------------------------
       Split books. The two utilities share one workforce and one fill rate, but
       the report shows them as separate businesses that then total, so revenue
       and payroll have to be attributable to one side or the other.
       ----------------------------------------------------------------------- */

    /**
     * The month's electricity bill - only the draw somebody is actually invoiced
     * for, and only the fraction delivered.
     *
     * THIS USED TO READ `min(consumption, production) * pricePerWatt`, where
     * `consumption` is EVERY STANDING BUILDING. Only four categories are ever
     * charged - commercial, industrial, heavy industry and mining - so houses,
     * the construction depot, the materials plant, the coal plant, the 900W
     * water treatment plant and the road network all drew power that the utility
     * booked as revenue and nobody paid. Measured on a small city: 73% of the
     * draw was unbilled, and the revenue went to the treasury through
     * getServiceNetIncome(). Money from nowhere, scaling with the housing stock.
     *
     * It is the same bug water was already fixed for, and the fix is a copy of
     * that one: bill the billed draw, and apply the ratio on BOTH sides so a
     * brownout charges customers for what they received rather than what they
     * asked for. The comment in EconomyManager.setElectricityConsumption() has
     * said "water is billed to the sectors that draw it, exactly as power is"
     * for months. It was not.
     */
    public double getElectricityRevenue() {
        if (billedByStatement) return billedElectricityRevenue;
        // ...and on the kWh served, the season's draw (PW1-R).
        return Math.min(billedElectricityDraw * energyRatio, production) * struck.season * getPricePerWatt();
    }

    /*
     * WHAT THE CUSTOMERS WERE ACTUALLY CHARGED, since 2026-09-06.
     *
     * The two formulas here and in getWaterRevenue() recompute the bill from
     * the draw, the ratio and the price - and they were struck at the END of
     * the month, after updateServices() had moved the ratio, while the four
     * sectors were charged at the START of the month against last month's
     * ratio. Whenever a brownout began or ended, the utility booked a
     * different number from the one its customers paid. ConservationCheck
     * did not see it because its fixture's ratios never move; MoneyAudit saw
     * it on the first run. The customers' statements are the fact, so Game
     * hands their total in and the utility books that.
     */
    private boolean billedByStatement;
    private double billedElectricityRevenue;
    private double billedWaterRevenue;

    public void setBilledRevenue(double electricity, double water) {
        this.billedByStatement = true;
        this.billedElectricityRevenue = electricity;
        this.billedWaterRevenue = water;
    }

    /** ...and what the works sold it of their own power, as their statements booked it (0.7.112; THE POWER THE WORKS MAKE, below). */
    public void setBilledRevenue(double electricity, double water, double powerBought) {
        setBilledRevenue(electricity, water);
        this.billedPowerBought = Double.isFinite(powerBought) ? Math.max(0, powerBought) : 0;
    }

    /* =====================================================================
       THE POWER THE WORKS MAKE (0.7.112, batch I2;
       docs/studies/spec-materials.md 2.8, the study's 1.6)

       A works may make its own power (BuildingsTemplate.getGen()): it draws
       from the grid only what it needs past that, so the grid's consumption
       is every building's net draw (ServicesManager), and what it makes past
       its own draw it sells the grid (setWorksPower()). That surplus is added
       to what the grid generates - unscaled by the utility's staffing, since
       the works' own crews made it - and the utility pays the works for it at
       the tariff, out of its takings: the electricity income is the bills
       less the payroll less the power bought (getPowerBought()), which the
       works' statements booked (Sector.Statement.powerSold), handed in with
       the bills (setBilledRevenue()). No building made power until 0.7.123
       (batch I4: the Coke Ovens, the Blast Furnace and the Oxygen Steel
       Shop); while none of them stands, the grid and the utility's books are
       what they were, to the bit.
       ===================================================================== */

    /** kW the works make past their own draws, standing: added to the grid's generation. Set by ServicesManager. */
    private double worksPower;

    /** What the works' statements booked as power sold to the grid this month: what the utility pays them. */
    private double billedPowerBought;

    /** The surplus the works make past their own draws, kW (ServicesManager, from the buildings standing). */
    public void setWorksPower(double kw) {
        this.worksPower = Double.isFinite(kw) ? Math.max(0, kw) : 0;
    }

    /** kW the works sell the grid: added to what it generates. */
    public double getWorksPower() { return worksPower; }

    /** What the utility pays the works for their power this month: the statements' figure, or with none handed in the surplus at the tariff. */
    public double getPowerBought() {
        if (billedByStatement) return billedPowerBought;
        return worksPower > 0 ? worksPower * getWorksPricePerWatt() : 0;
    }

    /** What the four charged categories draw. Set by ServicesManager. */
    public double billedElectricityDraw;

    public void setBilledElectricityDraw(double draw) {
        this.billedElectricityDraw = Math.max(0, draw);
    }
    public double getBilledElectricityDraw()   { return billedElectricityDraw; }
    public double getUnbilledElectricityDraw() {
        return Math.max(0, consumption - billedElectricityDraw);
    }

    /**
     * What unbilled homes draw, power and water: residential buildings not
     * already invoiced to a sector. Real Estate's rental homes are in the
     * billed category. ServicesManager sets this remaining draw so the
     * Services screen can split the unbilled buildings between homes
     * and the city's own buildings (in the 2,400-month playtest city the
     * water plants alone draw more power than every home). A read; nothing
     * is billed by it, and it is not saved - the month recomputes it from
     * the standing stock, as it does the billed draws.
     */
    private double homesElectricityDraw, homesWaterDraw;

    public void setHomesDraw(double electricity, double water) {
        this.homesElectricityDraw = Math.max(0, electricity);
        this.homesWaterDraw = Math.max(0, water);
    }
    public double getHomesElectricityDraw() { return homesElectricityDraw; }
    public double getHomesWaterDraw()       { return homesWaterDraw; }

    /**
     * Only the billed slice, and only the fraction actually delivered - during
     * rationing customers receive waterRatio of what they asked for and are
     * charged for that, which is also exactly what the commercial and industrial
     * handlers book as their water expense. The two sides tie out.
     */
    public double getWaterRevenue() {
        if (billedByStatement) return billedWaterRevenue;
        return billedWaterDraw * waterRatio * getPricePerWaterUnit();
    }

    /*
     * PER JOB TYPE since 0.7.17, as every employer's payroll is: each type's
     * wage for the posts of that type filled, which is what the households in
     * them are paid. It was the wage bill times the utilities' AVERAGE fill -
     * see Sector.getPayroll() for what that charged and who it paid. The
     * average stays where it belongs, on what the plants produce
     * (updateUtilitiesHandler()).
     */
    public double getElectricityPayroll() {
        return staffed(electricityWages);
    }

    public double getWaterPayroll() {
        return staffed(waterWages);
    }

    /** A wage bill by job type, at each type's own fill. */
    private double staffed(double[] bill) {
        double total = 0;
        if (bill == null) return 0;
        for (int i = 0; i < bill.length && i < fillRate.length; i++) total += bill[i] * fillRate[i];
        return total;
    }

    public double getElectricityIncome() {
        double income = getElectricityRevenue() - getElectricityPayroll();
        // ...less the power it bought from the works (0.7.112): taken only when there is some, so a month without is struck as it was.
        double bought = getPowerBought();
        if (bought != 0) income -= bought;
        // ...and the fuel and the upkeep its plants burned abroad and at home (PW1), taken only when there is some, so a month without is struck as it was.
        double fuelBill = getFuelBill();
        if (fuelBill != 0) income -= fuelBill;
        // ...and the freight the haul charged for that fuel (PFR1), taken only when there is some, so a month without is struck as it was.
        double fuelFreight = getFuelFreight();
        if (fuelFreight != 0) income -= fuelFreight;
        // ...and what the water's books paid it for the water works' power (PW1-W), taken only when there is some.
        return waterPowerPaid != 0 ? income + waterPowerPaid : income;
    }

    public double getWaterIncome() {
        double income = getWaterRevenue() - getWaterPayroll();
        // ...less its works' power, bought of the power's books at the commerce price (PW1-W): the same sum the power's books take, so the two utilities' net moves by nothing.
        return waterPowerPaid != 0 ? income - waterPowerPaid : income;
    }

    private static double sum(double[] a) {
        double total = 0;
        if (a != null) for (double v : a) total += v;
        return total;
    }

    public double getUtilityPayroll() {
        return getElectricityPayroll() + getWaterPayroll();
    }

    public double getUtilityRevenue() {
        return getElectricityRevenue() + getWaterRevenue();
    }

    /* =====================================================================
       THE MERIT ORDER (PW1, 2026-11-11; spec-electricity 2.2, 2.6; Jerus's Q1: "Market price")

       The month's power is dispatched (PowerDispatch) rather than summed: the works' surplus
       first, the wind at its weather, the hydro stations levelling the load with their water,
       the fuelled plants by marginal cost, and each half-block of the month clears at the last
       plant it ran. What the month cost to make is the price the customers pay.

       THE STRUCK BOOK is that price, kept. updateEnergyRatio() dispatches twice a month and its
       price moves with the fleet and the fuel; the sectors are billed at the START of the month,
       against a price that must not move under them, and the utility pays the works at the END at
       the price their statements were booked at. So the month's clearing is struck once
       (strikePower()) into a Book, and the book is what every bill, the advice and the screens
       read until the next strike: the commerce price (the energy and all the wires), the industry
       price (the energy and the long wires alone: Heavy Industry and Mining take power at high
       voltage, spec 2.6), the price of a kW of the works' surplus, and the month's kWh by kind
       and fuel by good, for the fuel to be drawn from the market (setFuelPaid(), a later slice).
       Until a month is struck the book holds the founding tariff, "still at founding: no month
       has cleared".

       THE LAG (REV-PW1's lows, PW1-R). The book a statement is struck at was dispatched at the end
       of the month before the one it bills, at that month's calendar: July's statement (struck at
       the top of August) is billed at June's dispatch, its ratio, its price and its season, 1.088
       and not July's 1.193 on the north's calendar. The fuel bought at the same strike
       (Game.buyPowerFuel()) is that dispatch's, so the bills and the fuel agree on its kWh, a
       bill being the kWh served, draw x ratio x season x the price a kW of the mean (Book.season):
       the month's power lags the calendar by a month, and the utility's margin takes none of it.
       SimulationEngine.updateEconomy() calls strikePower(), Game.buyPowerFuel() setFuelPaid(); the
       money constants are re-struck by Game.restrikeMoneyConstants().
       ===================================================================== */

    /** The founding tariff a kW a month, D$10 at the founding's level, held by the struck book until a month has cleared (the tariff the game had before PW1). */
    public static final double FOUNDING_TARIFF = .01 * PriceLevel.FACTOR;

    static final String WORKS_ROW = "works", GRID_ROW = "grid";

    /** What a short half-block clears at, and what the long and the street wires charge a kWh delivered: city money, struck by seedConstants(). */
    private double voll = PowerDispatch.VOLL_A_KWH, transmission = PowerDispatch.TRANSMISSION_A_KWH, distribution = PowerDispatch.DISTRIBUTION_A_KWH;

    /** The power plants standing and how many of each (ServicesManager); null until handed in. */
    private Map<BuildingsTemplate, Long> plants;

    /** Where the month's fuel price, the exchange rate and the calendar month come from; null for a bare fixture (the world's price, at par, no season). */
    private ToDoubleFunction<Good> fuelPriceSource;
    /** What the haul of a unit of a fuel costs the plants, city money (PFR1); null: nothing. */
    private ToDoubleFunction<Good> fuelFreightSource;
    private DoubleSupplier exchangeRateSource;
    private IntSupplier calendarMonth;

    /** The month last dispatched, and the rows it ran. */
    private PowerDispatch.Month latest = new PowerDispatch.Month();
    private List<PowerDispatch.Row> latestRows = new ArrayList<>();

    /** Observation sources only: the absolute dispatch month and the existing build advice's firm supply. */
    private IntSupplier observationMonth;
    private DoubleSupplier firmSupply;
    private DispatchRecord latestRecord;
    private int paidDispatchMonth = -1;
    private int fuelPaidMonth = -1;
    private PowerDispatch.Month pendingLoadedMonth;
    private DispatchRecord pendingLoadedRecord;
    private Supplier<Substations.Costs> gridCostSource;
    private Substations.Costs latestGridCosts, pendingLoadedGridCosts;

    /** Real city grid costs; a bare dispatch fixture without a city keeps its unconstrained wires. */
    public void setGridCostSource(Supplier<Substations.Costs> source) { gridCostSource = source; }

    private Supplier<PlantCosts> plantCostSource;

    /** The standing plants' capital and repairs, read at each strike for the homes' tariff (PW8, plantCosts()); a bare fixture without a city has none. */
    public void setPlantCostSource(Supplier<PlantCosts> source) { plantCostSource = source; }

    /* ----- THE WATER'S POWER (PW1-W, 2026-11-23; Jerus's Q1 for power: "Market price") -----
     *
     * The water works (the Water Treatment Plants, the Desalination Plants) drew their power as the city's own buildings, billed to
     * nobody: PW1 then billed every customer at the merit order's price and both wires while the water still sold at its constant tariff,
     * so a Desalination Plant's 10,880 kW cost more than its water earned and a patented one earned no licence (PublicLicenceCheck 5 and
     * 6, REV-PW1c). Now the sea's water is priced as PW1 prices power, at its margin. The city's water is of two kinds, the land's (the
     * founding wells and the fresh works) first and then the sea's, the order updateWaterRatio() and waterOutput() already make it in.
     * While the sea's water is needed, the price a unit is the tariff and the sea works' draw, whole, at the commerce price of the book
     * struck (energy and both wires, what BuildAdvice costs the city's works at), over the water the sea delivers: the water at the
     * margin covers its works' power, and the land's water earns the rest. That holds while the sea delivers at least SEA_MARGIN_SHARE of
     * its output at the fill. Under it the sea works stand mostly idle, and their whole draw over a sliver of water would have no bound
     * (one unit past the land's water would pay all of it on every unit served): their power is spread over the water served instead,
     * recovered once, but over no more than that share of their output: a unit pays at most their power over the water served, which
     * is at least the land's, or over that share where the city serves more (REV-PW1-W 1). At the share the sea's water and that share of its output are one divisor, so the price has no step
     * there. While the land's water serves, the price is the tariff, which pays the fresh works' power (900 kW for their 60,000 units,
     * against the sea's 10,880): put on top, even spread over the water served as the idle sea's is, it was 1.43 times the tariff in
     * SubstationCheck's works town and priced its coal chain out (PW5-F1). The water's books buy all the works' power, the land's and
     * the sea's, of the power's books at that commerce price, paid at the top of the next month with the fuel (Game.buyPowerFuel()),
     * inside the treasury's pool: the power's books take what the water's pay, so the utilities' net moves by nothing, and what reaches
     * the treasury is the customers' water bills. The draw is whole, not at the month's ratio: a short grid rations the works' power
     * but not their water (updateWaterRatio() reads the staffing fill alone), so the water they make is costed at the power it needs.
     */

    /**
     * The share of the sea works' output at the fill the sea must deliver to be the water's margin alone: at it or past it the sea's
     * water pays their power, under it their power is spread over the water served, over no more than this share of that output.
     */
    public static final double SEA_MARGIN_SHARE = .5;

    /** kW the fresh works and the sea's works draw from the grid, standing (ServicesManager, the WATER category's power bought). */
    private double freshWorksDraw, seaWorksDraw;

    /**
     * One update's water works: their draw (kW), the water each kind delivered (units), the land's (the founding wells' and the fresh
     * works') first, then the sea's, and the sea works' output at the fill (units).
     */
    public record WaterDraw(double freshKw, double seaKw, double landDelivered, double seaDelivered, double seaOutput) {
        /** The sea works' draw a unit while the sea delivers (THE WATER'S POWER); 0 while the land's water serves, its tariff paying its works' power. */
        double marginalKwPerUnit() {
            if (seaDelivered <= 0) return 0;
            return seaKw / Math.max(seaDelivered, Math.min(landDelivered + seaDelivered, SEA_MARGIN_SHARE * seaOutput));
        }
    }

    /** The update last made, what the month's water is priced on, and the one a load brings back (restorePendingPower()). */
    private WaterDraw latestWater, pendingLoadedWater;

    /** What the water's books paid the power's for the works' power this month, city money (setWaterPowerPaid()). */
    private double waterPowerPaid;

    public void setWaterWorksDraw(double freshKw, double seaKw) {
        freshWorksDraw = Double.isFinite(freshKw) ? Math.max(0, freshKw) : 0;
        seaWorksDraw = Double.isFinite(seaKw) ? Math.max(0, seaKw) : 0;
    }

    public double getWaterWorksDraw() { return freshWorksDraw + seaWorksDraw; }

    /** The last update's water works; null before the first update. */
    public WaterDraw getLatestWaterDraw() { return latestWater; }

    /** The water's power a unit: the sea works' draw a unit while the sea delivers, served at the book's season (PW1-R) and the struck commerce price; 0 while the land's water serves and before any update. */
    public double getWaterPowerPerUnit() { return latestWater == null ? 0 : latestWater.marginalKwPerUnit() * struck.season * struck.commercePrice; }

    /** All the water works' power, the kWh served them at the book's season (PW1-R) and the struck commerce price, what the water's books owe the power's for the month of the last update. */
    public double getWaterPowerBill() { return latestWater == null ? 0 : (latestWater.freshKw() + latestWater.seaKw()) * struck.season * struck.commercePrice; }

    /** What the water's books pay the power's this month for the works' power (Game.buyPowerFuel(), the month just ended's bill, before the next strike). */
    public void setWaterPowerPaid(double paid) { waterPowerPaid = Double.isFinite(paid) ? Math.max(0, paid) : 0; }

    public double getWaterPowerPaid() { return waterPowerPaid; }

    /**
     * What power nets from outside the city (UX20, REV-UX20): its books' net income, which carries the water works'
     * payment to it (getElectricityIncome()), less that payment, made inside the city and counted nowhere in the
     * treasury. Reads; changes nothing. Services' Utilities pages lead each book with it.
     */
    public double getPowerNetOutside() { return getElectricityIncome() - waterPowerPaid; }

    /** ...and what water nets from outside: its books' net income (less the same payment) with the payment put back; the two together are getServiceNetIncome()'s pair, the transfer in neither. */
    public double getWaterNetOutside() { return getWaterIncome() + waterPowerPaid; }


    public void setPowerObservationSources(IntSupplier month, DoubleSupplier firm) {
        observationMonth = month;
        firmSupply = firm;
    }

    /** Reserved aggregate row ids; catalogue rows keep their permanent nonnegative ids. */
    public static final int WORKS_ID = -1, GRID_ID = -2, FIXTURE_ID = -3;

    /** One catalogue row's actual run and clearing receipts, not its profit or its fuel purchase bill. */
    public record RowRecord(int id, int sourceIndex, PowerDispatch.Kind kind, Good fuel, double offeredKw, double nameplateKw,
            double waterKwh, double fuelPerKwh, double upkeepPerKwh,
            double kwh, double fuelUnits, double receipts, double marginal, double upkeepWorld, List<Double> runKw) {
        public RowRecord { runKw = List.copyOf(runKw); }
        RowRecord scaled(double scale) {
            return new RowRecord(id, sourceIndex, kind, fuel, offeredKw, nameplateKw, waterKwh, fuelPerKwh, upkeepPerKwh, kwh, fuelUnits, receipts * scale,
                    marginal * scale, upkeepWorld, runKw);
        }
    }

    /** Immutable bounded aggregates, captured at dispatch, before another month can change fleet, fuel or prices. */
    public record DispatchRecord(int month, double firmKw, List<RowRecord> rows) {
        public DispatchRecord { rows = List.copyOf(rows); }
        DispatchRecord scaled(double scale) {
            return new DispatchRecord(month, firmKw, rows.stream().map(r -> r.scaled(scale)).toList());
        }
    }

    /** The month last struck: the founding tariff until one is. */
    private Book struck = Book.founding();

    /** The fuel the plants burned and the upkeep they paid, in city money: at home, abroad, and the upkeep (set by setFuelPaid()). */
    private double fuelLocal, fuelImported, upkeepPaid;

    /** ...and the imported part good by good, for the Trade tab (Sectors.tradeByGood(); its sum is fuelImported). */
    private Map<String, Double> fuelImportedByGood = new LinkedHashMap<>();

    /**
     * THE PLANTS' FUEL AS A SHIPPER (PFR1; Shipper): the units the plants' fuel was bought at home and landed from abroad, good by good, in
     * the month the haul bills, and the freight the haul charged for them, in city money, in total and by what it was billed as. Game.buyPowerFuel()
     * resets it and fills it from each draw, just before the haul (Freight.haul(), which bills it beside the sectors' rows at the same shares),
     * so the plants' coal from the city's own mine is hauled like any works' and no row crosses a save; only the freight paid is saved.
     */
    public static final class FuelRow implements Shipper {
        private final double[] local = new double[Good.values().length], imported = new double[Good.values().length];
        private double freight;
        private final Map<String, Double> freightBy = new LinkedHashMap<>();

        @Override public String key() { return Trade.CITY; }
        @Override public double unitsBoughtLocal(Good g) { return g == null ? 0 : local[g.ordinal()]; }
        @Override public double unitsImported(Good g) { return g == null ? 0 : imported[g.ordinal()]; }

        /** The plants ship nothing abroad. */
        @Override public double unitsExported(Good g) { return 0; }

        /** The haul's bill for the plants' fuel: added to the freight paid and to the line it was billed as. */
        @Override public void billForService(String supplier, String what, double amount) {
            if (!(amount > 0) || !Double.isFinite(amount)) return;
            freight += amount;
            freightBy.merge(what == null ? "Services" : what, amount, Double::sum);
        }

        /** Empties the row for a new month: no units and no freight paid. */
        public void reset() {
            java.util.Arrays.fill(local, 0);
            java.util.Arrays.fill(imported, 0);
            freight = 0;
            freightBy.clear();
        }

        /** One draw's units, bought at home and landed from abroad, added to the month's. */
        public void add(Good g, double localUnits, double importedUnits) {
            if (g == null) return;
            if (localUnits > 0 && Double.isFinite(localUnits)) local[g.ordinal()] += localUnits;
            if (importedUnits > 0 && Double.isFinite(importedUnits)) imported[g.ordinal()] += importedUnits;
        }

        /** The month's freight paid, in city money. */
        public double freightPaid() { return freight; }

        /** ...and by what it was billed as, in the order it was billed: a view, not a copy. */
        public Map<String, Double> freightPaidBy() { return java.util.Collections.unmodifiableMap(freightBy); }

        /** The freight a save carried, put back (a save from before PFR1 carried none: 0, what that build paid). */
        void restoreFreight(double paid, Map<String, Double> by) {
            freight = Double.isFinite(paid) && paid > 0 ? paid : 0;
            freightBy.clear();
            if (by != null) {
                for (Map.Entry<String, Double> e : by.entrySet()) {
                    Double v = e.getValue();
                    if (e.getKey() != null && v != null && Double.isFinite(v) && v > 0) freightBy.put(e.getKey(), v);
                }
            }
        }

        /** A change of unit: the freight paid in the new money. */
        void scale(double scale) {
            freight *= scale;
            freightBy.replaceAll((k, v) -> v * scale);
        }
    }

    /** The plants' fuel row the freight bills (above). */
    private final FuelRow fuelRow = new FuelRow();

    /** The plants' fuel row: reset and filled by Game.buyPowerFuel(), billed by Freight.haul(). */
    public FuelRow fuelRow() { return fuelRow; }

    /** The power plants standing and how many of each. */
    public void setPlants(Map<BuildingsTemplate, Long> standing) {
        this.plants = standing == null ? null : new LinkedHashMap<>(standing);
    }

    /** The city's price of a unit of a fuel; null: the world's price (which already carries PriceLevel.FACTOR). */
    public void setFuelPrice(ToDoubleFunction<Good> cityPrice) { this.fuelPriceSource = cityPrice; }

    /**
     * What the haul of a unit of a fuel costs the plants, city money: a unit's tonnes times Haulage's leg price of a received tonne, as the works are
     * weighed (ProcessingSector's legs); null: nothing (a bare fixture). The merit order and the planner price the fuel delivered (PFR1).
     */
    public void setFuelFreight(ToDoubleFunction<Good> freight) { this.fuelFreightSource = freight; }

    /** City money per world thousand of the founding's dollars (Markets.getExchangeRate(): city money a dollar times the world's price level, the D$ the goods are struck at); null: 1, at par. */
    public void setExchangeRate(DoubleSupplier rate) { this.exchangeRateSource = rate; }

    /** The calendar month, 1 to 12, for the season; null: no season. */
    public void setCalendarMonth(IntSupplier month) { this.calendarMonth = month; }

    /** Where the city stands and what its solar farms stand on (PW3): its latitude (NaN for a generated world, the US fleet's) and whether the tracker (research E25) is known; null: NaN, and tracked (today's figures). */
    private DoubleSupplier latitudeSource;
    private java.util.function.BooleanSupplier trackerSource;

    /** The city's latitude and whether its solar farms track the sun (PW3): the wind's, the sun's and the river's months are read there. */
    public void setPlace(DoubleSupplier latitude, java.util.function.BooleanSupplier trackers) {
        this.latitudeSource = latitude;
        this.trackerSource = trackers;
    }

    /** The city's latitude, NaN for a generated world or a bare fixture. */
    public double latitude() {
        double lat = latitudeSource == null ? Double.NaN : latitudeSource.getAsDouble();
        return Double.isFinite(lat) ? lat : Double.NaN;
    }

    /** Whether the city's solar farms track the sun (research E25 known); a bare fixture's do, today's figure. */
    public boolean trackers() { return trackerSource == null || trackerSource.getAsBoolean(); }

    /** The calendar month dispatched, 1 to 12; 0 for a fixture with no calendar (no season, no weather by month). */
    private int monthOfYear() { return calendarMonth == null ? 0 : calendarMonth.getAsInt(); }

    /** A plant's own staffing (PW3, PW1-P's fifth gap): its posts' fill at the city's fill rate by job; the pooled fill for a handler never given the rates. */
    private double ownFill(BuildingsTemplate t, double pooled) {
        return fillRate == null || !fillRatesGiven ? pooled : BuildAdvice.staffing(t, fillRate);
    }

    /** The fill a plant of this kind runs at in the merit order (PW3): its own posts' at the city's fill rate by job, the pooled utility fill for a handler never given the rates. */
    public double plantFill(BuildingsTemplate t) { return ownFill(t, averageUtilityFill); }

    private double fuelPrice(Good g) {
        return fuelPriceSource != null ? fuelPriceSource.applyAsDouble(g) : g.worldImportPrice();
    }

    /** What the haul of a unit of a fuel costs the plants, city money (setFuelFreight()); 0 for no source, and for a figure not finite or below zero. */
    private double fuelFreight(Good g) {
        if (fuelFreightSource == null || g == null) return 0;
        double v = fuelFreightSource.applyAsDouble(g);
        return Double.isFinite(v) && v > 0 ? v : 0;
    }

    double exchangeRate() {
        return exchangeRateSource != null ? exchangeRateSource.getAsDouble() : 1;
    }

    /** Re-seeds the money constants at a given unit: the dial over the unit, as Bank.seedConstants() does (the later slice calls it from Game.restrikeMoneyConstants()). */
    public void seedConstants(double unit) {
        if (!(unit > 0) || !Double.isFinite(unit)) return;
        voll         = PowerDispatch.VOLL_A_KWH / unit;
        transmission = PowerDispatch.TRANSMISSION_A_KWH / unit;
        distribution = PowerDispatch.DISTRIBUTION_A_KWH / unit;
    }

    public PowerDispatch.Month getLatestMonth() { return latest; }

    /**
     * The share of the wires' carry the last dispatch's peak half-block used: its highest half-block load over the carry it ran against,
     * at most 1 (ASH1 finding 9: a 100 MW Substation in a 12 MW town took 140 posts and carried nothing more for them; real distribution
     * utilities' line crews, troublemen and meter readers scale with the load and the customers served, US Census of Electrical Industries
     * 1917, BLS Bulletin 944, 1948). The month's posts are offered at it as struck when the month began (getWiresShare()), not read live.
     * 1 before any dispatch, with no grid costs (a bare fixture) or with a carry that is zero or infinite. Reads the last dispatch
     * (`latest`, `latestGridCosts`), which the save carries (PowerState.pendingMonth, pendingGridCosts).
     */
    public double getWiresUsed() {
        if (latestGridCosts == null || latest == null) return 1;
        double carry = latestGridCosts.carryKw();
        if (!(carry > 0) || Double.isInfinite(carry)) return 1;
        double peak = 0;
        for (double load : latest.load) peak = Math.max(peak, load);
        return Math.min(1, peak / carry);
    }

    /**
     * The share the grid units offer their posts at this month (BuildingManager.setGridShare(), THE GRID UNITS' POSTS): getWiresUsed() as the
     * month began (strikeWiresShare(), Game.nextMonth()), held until the next month's. WHY held (REV-ASH1 1): the month counts its posts and pays
     * them (SimulationEngine.updatePopulation(), updateServices()) before its own dispatch, which then finds the month's load; read live, the
     * share a reload's rebuild counted the posts at was the closing dispatch's, not the one the month counted and paid them at, so a load,
     * season or carry that moved in the month changed a reloaded city's staffing, fill and utility payroll. Saved (PowerState.wiresShare);
     * 1 in a new city and in a save from before ASH1, whose month offered every post.
     */
    private double wiresShare = 1;

    public double getWiresShare() { return wiresShare; }

    /** Strikes the month's share from the last dispatch (getWiresUsed()): once a month, as it begins and before its posts are counted (Game.nextMonth()). */
    public void strikeWiresShare() { wiresShare = getWiresUsed(); }

    public List<PowerDispatch.Row> getLatestRows() { return latestRows; }

    /** A month's price and what it was made of: what the bills and the screens read. Public fields, for the save. */
    public static final class Book {
        /** The month's ratio served, and its energy price a kWh delivered. */
        public double ratio, energyPrice;
        /** City money a kW a month: commerce and light industry (the energy and all the wires), Heavy Industry and Mining (the energy and transmission), and the works' surplus. */
        public double commercePrice, industryPrice, worksPrice;
        /**
         * The dispatch's season, its load over the year's mean (PowerDispatch.Month.season): the prices are a kW of the year's mean draw,
         * and a bill is the kWh served, draw x ratio x season x price (PW1-R); 1 in the founding book and in a save from before it.
         */
        public double season = 1;
        /** Per half-block: the price a kWh, the load, and what was left unserved, kW. */
        public double[] price = new double[PowerDispatch.HALVES], load = new double[PowerDispatch.HALVES], unserved = new double[PowerDispatch.HALVES];
        /** The month's kWh asked, served and curtailed, and made by the fuelled plants, the wind, the hydro, the works and the founding grid. */
        public double askedKwh, servedKwh, curtailedKwh, fuelledKwh, windKwh, hydroKwh, worksKwh, gridKwh;
        /** ...and by the sun (PW2); absent in an older save, which had no solar farm. */
        public double solarKwh;
        /** The variable upkeep the plants ran up, thousands of the WORLD's money. */
        public double upkeepWorld;
        /** Fuel burned: good name to units. */
        public LinkedHashMap<String, Double> fuel = new LinkedHashMap<>();
        /** True once a month has been struck into this book; false in the founding book, for the screens to say "still at founding". */
        public boolean cleared;
        /** Optional observations: absent in older saves, never back-filled from the ending fleet. */
        public DispatchRecord dispatch;
        public int struckMonth = -1;
        public double transmissionPrice, distributionPrice;
        /** The grid costs captured with this dispatch; paid by existing city flows, recovered in the wires' tariff. */
        public Substations.Costs gridCosts;
        /**
         * The dearest plant that ran in this dispatch (kWh made), past the founding grid and the works: whether one did, its offer, city
         * money a kWh made (zero a valid one, at or past VOLL its own), and its name. An observation since the homes' tariff is the cost
         * of service (PW8, 2026-12-09): LongPlaytest names the plant. A save from before PW8 reads none until the next strike.
         */
        public boolean dearestRan;
        public double dearestOffer;
        public String dearestPlant;
        /**
         * The homes' cost of service struck with this dispatch (PW8): what the plants that ran spent on the kWh they made, city money
         * (each fuelled row's kWh at its offer, the fuel, its freight and the variable upkeep; a station's at its upkeep), and the
         * standing plants' capital and repairs at the strike (plantCosts()). A save from before it reads none until the next strike.
         */
        public double plantsRunning;
        public PlantCosts plantCosts;

        /** The book before any month has cleared: the founding tariff, ratio 1, nothing made. */
        public static Book founding() {
            Book b = new Book();
            b.ratio = 1;
            b.commercePrice = b.industryPrice = b.worksPrice = FOUNDING_TARIFF;
            return b;
        }

        Book copy() {
            Book b = new Book();
            b.ratio = ratio; b.energyPrice = energyPrice; b.season = season;
            b.commercePrice = commercePrice; b.industryPrice = industryPrice; b.worksPrice = worksPrice;
            b.price = price.clone(); b.load = load.clone(); b.unserved = unserved.clone();
            b.askedKwh = askedKwh; b.servedKwh = servedKwh; b.curtailedKwh = curtailedKwh;
            b.fuelledKwh = fuelledKwh; b.windKwh = windKwh; b.hydroKwh = hydroKwh; b.worksKwh = worksKwh; b.gridKwh = gridKwh;
            b.solarKwh = solarKwh;
            b.upkeepWorld = upkeepWorld;
            b.fuel = new LinkedHashMap<>(fuel);
            b.cleared = cleared;
            b.dispatch = dispatch; b.struckMonth = struckMonth;
            b.gridCosts = gridCosts;
            b.transmissionPrice = transmissionPrice; b.distributionPrice = distributionPrice;
            b.dearestRan = dearestRan; b.dearestOffer = dearestOffer; b.dearestPlant = dearestPlant;
            b.plantsRunning = plantsRunning; b.plantCosts = plantCosts;
            return b;
        }
    }

    private static void scale(Book b, double scale) {
        if (b.gridCosts != null) b.gridCosts = b.gridCosts.scaled(scale);
        b.transmissionPrice *= scale; b.distributionPrice *= scale; b.dearestOffer *= scale;
        b.plantsRunning *= scale;
        if (b.plantCosts != null) b.plantCosts = b.plantCosts.scaled(scale);
        if (b.dispatch != null) b.dispatch = b.dispatch.scaled(scale);
        b.energyPrice *= scale; b.commercePrice *= scale; b.industryPrice *= scale; b.worksPrice *= scale;
        for (int s = 0; s < b.price.length; s++) b.price[s] *= scale;
    }

    /** Strikes the month last dispatched into the book: a new object each time, sharing nothing with the dispatch. */
    public void strikePower() {
        PowerDispatch.Month m = latest;
        Book b = new Book();
        b.ratio = m.ratio;
        b.season = m.season;
        b.dispatch = latestRecord;
        b.struckMonth = observationMonth == null ? -1 : observationMonth.getAsInt();
        b.gridCosts = latestGridCosts;
        b.plantCosts = plantCostSource == null ? null : plantCostSource.get();
        double wires = latestGridCosts != null && m.servedKwh > 0
                ? latestGridCosts.total() / (m.servedKwh * (1 - PowerDispatch.GRID_LOSSES)) : 0;
        double longWires = latestGridCosts == null ? transmission : wires * Substations.TRANSMISSION_SHARE;
        double streetWires = latestGridCosts == null ? distribution : wires * (1 - Substations.TRANSMISSION_SHARE);
        b.transmissionPrice = longWires; b.distributionPrice = streetWires;
        b.energyPrice = m.energyPrice;
        // Commerce and light industry pay the energy and all the wires; Heavy Industry and Mining take power at high voltage and pay the energy and the long wires alone (spec 2.6).
        b.commercePrice = (m.energyPrice + longWires + streetWires) * PowerDispatch.MONTH_HOURS;
        b.industryPrice = (m.energyPrice + longWires) * PowerDispatch.MONTH_HOURS;
        // The works are paid what their kWh cleared at; with none standing, the generation price (the energy less the losses it carries).
        PowerDispatch.Row works = null;
        for (PowerDispatch.Row r : latestRows) if (r.kind == PowerDispatch.Kind.MUST_RUN && WORKS_ROW.equals(r.name)) works = r;
        b.worksPrice = works != null && works.kw > 0 ? works.earned / works.kw
                : m.energyPrice * (1 - PowerDispatch.GRID_LOSSES) * PowerDispatch.MONTH_HOURS;
        b.price = m.price.clone(); b.load = m.load.clone(); b.unserved = m.unserved.clone();
        b.askedKwh = m.askedKwh; b.servedKwh = m.servedKwh; b.curtailedKwh = m.curtailedKwh;
        for (PowerDispatch.Row r : latestRows) {
            switch (r.kind) {
                case MUST_RUN -> b.worksKwh += r.kwh;
                case WIND -> b.windKwh += r.kwh;
                case SOLAR -> b.solarKwh += r.kwh;
                case HYDRO -> b.hydroKwh += r.kwh;
                case FUELLED -> { if (GRID_ROW.equals(r.name)) b.gridKwh += r.kwh; else b.fuelledKwh += r.kwh; }
            }
            if (r.fuel != null && r.fuelUnits > 0) b.fuel.merge(r.fuel.name(), r.fuelUnits, Double::sum);
            b.upkeepWorld += r.kwh * r.upkeepPerKwh;
            // The homes' cost of service: what each plant that ran spent on its kWh (PW8), and the dearest of them, an observation.
            if (r.kwh > 0 && !GRID_ROW.equals(r.name) && !WORKS_ROW.equals(r.name)) {
                b.plantsRunning += r.kwh * (r.kind == PowerDispatch.Kind.HYDRO ? r.upkeepPerKwh * exchangeRate() : r.marginal);
                if (!b.dearestRan || r.marginal > b.dearestOffer) { b.dearestRan = true; b.dearestOffer = r.marginal; b.dearestPlant = r.name; }
            }
        }
        b.cleared = true;
        struck = b;
    }

    public Book getStruckBook() { return struck; }

    /** True while no month has been struck: the prices are the founding tariff (the book's own flag, so a load keeps it). */
    public boolean isFoundingBook() { return !struck.cleared; }

    /** What the month's energy cleared at, city money (thousands) a MWh delivered. */
    public double getEnergyPricePerMwh() { return struck.energyPrice * 1000; }

    /** Units of a good the plants burned in the month last struck (tonnes, for coal). */
    public double getFuelBurned(Good g) { return struck.fuel.getOrDefault(g.name(), 0.0); }

    /** kWh of the wind and the works' surplus turned away in the month last struck, for want of a load. */
    public double getCurtailedKwh() { return struck.curtailedKwh; }

    /** kWh of the load left unserved in the month last struck, summed over its six half-blocks. */
    public double getUnservedKwh() {
        double kwh = 0;
        for (int s = 0; s < struck.unserved.length; s++) kwh += struck.unserved[s] * PowerDispatch.halfHours(s);
        return kwh;
    }

    /** How many of the month's six half-blocks left some load unserved. */
    public int getHalfBlocksShort() {
        int n = 0;
        for (double u : struck.unserved) if (u > 0) n++;
        return n;
    }

    /** The struck book's season, the month's load over the year's mean: a kW drawn is billed season x the price a kW a month (PW1-R). */
    public double getPowerSeason() { return struck.season; }

    /** What commerce and light industry pay a kW a month (the struck commerce price). */
    public double getPricePerWatt() { return struck.commercePrice; }

    /** What Heavy Industry and Mining pay a kW a month (the energy and the long wires). */
    public double getIndustryPricePerWatt() { return struck.industryPrice; }

    /**
     * The margin over the year's peak hour a commission lets into the homes' rate base (PW8, the orchestrator's call of 2026-12-09):
     * plant used and useful in serving the load earns its depreciation and return, and the rest is disallowed, its owner bearing it
     * (Bonbright, Principles of Public Utility Rates, 1961, the used-and-useful test); the load's need is its peak and the planning
     * reserve, NERC's 15% reference margin level, the planner's own reserve test (PowerDispatch.RESERVE).
     */
    public static final double USEFUL_RESERVE = PowerDispatch.RESERVE;

    /**
     * The standing plants' month for the homes' cost of service (PW8), city money: their capital recovered as a level annuity, and
     * their repairs. The firm kW they are weighed against is the struck dispatch's own (getStruckFirmKw()), never this record's.
     */
    public record PlantCosts(double capital, double repairs) {
        PlantCosts scaled(double scale) { return new PlantCosts(capital * scale, repairs * scale); }
    }

    /**
     * What plantCosts holds for a city (PW8). The game keeps no book and no age for a plant, so its rate base is its replacement cost:
     * every standing plant past the substations (what the merit order runs, ServicesManager) at its structure with the builders' tax,
     * as Substations.costs() values the wires. Over BuildAdvice.lifeFactorAsPriced() months it is a level annuity at the planner's real
     * rate over its life, the capital the planner weighed when it built the plant: the depreciation and a return on the declining book,
     * averaged over the life (a real rate on a book at today's prices; a nominal one would count the inflation twice). Its repairs at
     * repairsPerYear(), as the wires'.
     */
    public static PlantCosts plantCosts(Game game) {
        BuildingManager bm = game.getBuildingManager();
        double life = BuildAdvice.lifeFactorAsPriced(game);
        double value = 0, repairs = 0;
        for (BuildingsTemplate t : bm.getTemplates()) {
            if (t.getCategory() != BuildingType.ELECTRICITY || Substations.isSubstation(t)) continue;
            long n = bm.getQuantity(t.getId());
            if (n <= 0) continue;
            double v = n * game.getEconomyManager().withBuildersTax(bm.structureCost(t));
            value += v;
            repairs += v * t.repairsPerYear() / 12;
        }
        return new PlantCosts(life > 0 ? value / life : 0, repairs);
    }

    /**
     * What a kWh delivered costs on the homes' tariff's rule, city money, the figure the yearly rate case is heard on (PW8, RateCase;
     * the orchestrator's call of 2026-12-09, replacing (C)'s price level). It is the cost of service: a revenue requirement over the kWh
     * sold, as a commission sets a residential rate, the running costs, the depreciation and a return on the rate base over the kWh
     * (Bonbright, Principles of Public Utility Rates, 1961; a return that keeps the utility's credit, FPC v. Hope Natural Gas Co., 320
     * U.S. 591, 1944; Boiteux's Tarif Vert for EDF priced the long-run development cost, not the year's dearest offer). Here: the
     * plants' month (getPlantsCostOfService()) over the kWh delivered, which puts it over the lines' losses, plus the long and the
     * street wires a kWh as commerce pays them; all of the one dispatch the book struck, the plants' capital struck with it. A short
     * half-block's VOLL is no cost of the utility's and never in it. Nothing with no kWh delivered. WHY not the offer of the dearest
     * plant that ran, call (C) of 2026-12-08: with a Small Steam Station at the margin it set the tariff at 1.66-1.82x the kept cost,
     * and the young city paid the modern share of its spending from 1970 (PW8 notes, 12).
     */
    public double getTariffPricePerKwh() {
        double kwh = getDeliveredKwh();
        return kwh > 0 ? getPlantsCostOfService() / kwh + struck.transmissionPrice + struck.distributionPrice : 0;
    }

    /**
     * The month's cost of service past the wires, city money (PW8): the plants' payroll (the electricity payroll less the grid units'
     * posts, which the wires carry), what the plants that ran spent on their kWh in the struck dispatch (Book.plantsRunning), and the
     * used and useful share (getUsefulShare()) of the standing plants' capital and repairs struck with it. The founding grid makes its
     * kWh at nothing, and the power bought of the works is left out, bought at the clearing price, VOLL's blocks with it; the kWh of both
     * are in the kWh delivered.
     */
    public double getPlantsCostOfService() {
        Substations.Costs wires = struck.gridCosts;
        PlantCosts p = struck.plantCosts;
        double payroll = Math.max(0, getElectricityPayroll() - (wires == null ? 0 : wires.payroll()));
        return payroll + struck.plantsRunning + (p == null ? 0 : getUsefulShare() * (p.capital() + p.repairs()));
    }

    /**
     * The share of the standing plants' capital and repairs let into the cost of service (PW8): the year's peak hour of the draw the
     * book struck, with USEFUL_RESERVE over it, over the struck dispatch's firm kW (getStruckFirmKw()), at most all of it; 1 with no
     * plant costs struck or no firm kW recorded. A city that stands more than its load needs bills its homes for the need's share
     * alone, and a plant its posts cannot staff stands no capacity it does not supply (REV-PW8's delta, P1: the firm kW was each
     * plant's whole output, so an unstaffed plant disallowed capital it did not displace).
     */
    public double getUsefulShare() {
        double firm = getStruckFirmKw();
        if (struck.plantCosts == null || !(firm > 0)) return 1;
        return Math.min(1, getStruckDrawKw() * PowerDispatch.PLAN_PEAK_HOUR * (1 + USEFUL_RESERVE) / firm);
    }

    /**
     * The firm kW the struck dispatch recorded (DispatchRecord.firmKw(), the Services screen's firm capacity): the build advice's firm
     * supply at the dispatch, the founding grid's, the works' and each plant's output at its credit and its posts' fill
     * (BuildAdvice.firmFill()); -1 with none recorded (no dispatch struck, or a bare handler without the source).
     */
    public double getStruckFirmKw() { return struck.dispatch == null ? -1 : struck.dispatch.firmKw(); }

    /** The draw the struck dispatch served from, the year's mean kW at the meter: the kWh it asked less the losses, over its season and the month's hours (the blocks' loads average 1). */
    public double getStruckDrawKw() {
        return struck.season > 0 ? struck.askedKwh * (1 - PowerDispatch.GRID_LOSSES) / (struck.season * PowerDispatch.MONTH_HOURS) : 0;
    }

    /** The standing plants' capital and repairs struck with the book (PW8); null before a city's first strike, in a save from before it, or with no city. */
    public PlantCosts getStruckPlantCosts() { return struck.plantCosts; }

    /** What the plants that ran spent on the kWh they made in the struck dispatch, city money (PW8, Book.plantsRunning). */
    public double getPlantsRunning() { return struck.plantsRunning; }

    /** True when a plant past the founding grid and the works ran in the struck dispatch: an observation since the tariff is the cost of service (PW8), getDearestOffer() its dearest offer. */
    public boolean isTariffAtOffer() { return struck.dearestRan; }

    /**
     * The offer of the dearest plant that ran in the month last struck (kWh made), past the founding grid and the works: city money a kWh
     * made, 0 with none or with only the wind, the sun and the water (isTariffAtOffer() tells the two apart). At or past VOLL when such a
     * plant ran (HomePowerCheck 7(m)); the delivered price, losses and wires on it, can pass VOLL's energy-only figure in any month, the
     * wires' carry over a founding month's few kWh does in HomePowerCheck's dear town.
     */
    public double getDearestOffer() { return struck.dearestOffer; }

    /** The plant getDearestOffer() is the offer of, null with none: what a home's kWh is priced at (LongPlaytest's band). */
    String getDearestPlant() { return struck.dearestPlant; }

    /**
     * The month's cost of service as kept, the power bought of the works left out, city money: the payroll (the grid units' posts in it),
     * the plants' fuel and upkeep as paid and the fuel's freight, and the wires' capital and repairs the treasury carries
     * (Substations.Costs); the plants' capital out. What LongPlaytest prints the homes' tariff against (PW8).
     */
    public double getCostOfServiceBeforeScarcity() {
        Substations.Costs wires = struck.gridCosts;
        double grid = wires == null ? 0 : wires.capital() + wires.repairs();
        return getElectricityPayroll() + getFuelBill() + getFuelFreight() + grid;
    }

    /** kWh the grid delivered its customers in the month last struck: what it served, less the lines' losses (the kWh a bill is metered on). */
    public double getDeliveredKwh() { return struck.servedKwh * (1 - PowerDispatch.GRID_LOSSES); }

    /** What the utility pays the works a kW of surplus a month. */
    public double getWorksPricePerWatt() { return struck.worksPrice; }

    /**
     * The fuel the plants burned this month and the upkeep they ran up, in city money: at home, abroad, and the upkeep (a later
     * slice draws them from the market at the top of the month). The utility's income is taken by their sum.
     */
    public void setFuelPaid(double local, double imported, double upkeep) {
        setFuelPaid(local, imported, upkeep, Map.of());
    }

    /** ...with the imported part good by good (Game.buyPowerFuel()). */
    public void setFuelPaid(double local, double imported, double upkeep, Map<String, Double> importedByGood) {
        paidDispatchMonth = struck.dispatch == null ? -1 : struck.dispatch.month();
        fuelPaidMonth = observationMonth == null ? -1 : observationMonth.getAsInt();
        this.fuelLocal = Double.isFinite(local) ? local : 0;
        this.fuelImported = Double.isFinite(imported) ? imported : 0;
        this.upkeepPaid = Double.isFinite(upkeep) ? upkeep : 0;
        this.fuelImportedByGood = new LinkedHashMap<>();
        if (importedByGood != null) {
            for (Map.Entry<String, Double> e : importedByGood.entrySet()) {
                Double v = e.getValue();
                if (v != null && Double.isFinite(v) && v > 0) fuelImportedByGood.put(e.getKey(), v);
            }
        }
    }

    /** The fuel bought from the world this month, good by good (the Good's name), in city money. */
    public Map<String, Double> getFuelImportedByGood() { return java.util.Collections.unmodifiableMap(fuelImportedByGood); }

    public double getFuelLocal() { return fuelLocal; }
    public double getFuelImported() { return fuelImported; }
    public double getUpkeepPaid() { return upkeepPaid; }
    public double getFuelBill() { return fuelLocal + fuelImported + upkeepPaid; }

    /** The freight the haul charged for the plants' fuel this month (PFR1), in city money: taken off the electricity income beside the fuel bill. */
    public double getFuelFreight() { return fuelRow.freightPaid(); }

    /** ...and by what it was billed as (the railway's, Haulage's, the ports', the outside carriers'), in the order it was billed. */
    public Map<String, Double> getFuelFreightBy() { return fuelRow.freightPaidBy(); }

    /** What the plants' legs past the city's trucks are billed as (REV-PFR1 P2; Haulage.OUTSIDE_AS is this): carriers hired from outside the city, paid abroad. */
    public static final String OUTSIDE_HAULAGE = "Outside haulage";

    /** The part of getFuelFreight() paid abroad (REV-PFR1 P2): the plants' legs past the city's trucks, hired from outside carriers. */
    public double getFuelFreightAbroad() { return fuelRow.freightPaidBy().getOrDefault(OUTSIDE_HAULAGE, 0.0); }
    public int getPaidDispatchMonth() { return paidDispatchMonth; }
    public int getFuelPaidMonth() { return fuelPaidMonth; }

    /** What the save keeps of the merit order: the struck book and the fuel paid (a later slice wires it to DataSave). */
    public static final class PowerState {
        public Book struck;
        public double fuelLocal, fuelImported, upkeepPaid;
        public Map<String, Double> fuelImportedByGood;
        /** The freight the haul charged the plants' fuel this month, in city money, and by what it was billed as (PFR1); absent in a save from before it: 0, what that build paid. */
        public double fuelFreight;
        public Map<String, Double> fuelFreightBy;
        public int paidDispatchMonth = -1;
        public int fuelPaidMonth = -1;
        /** The completed closing dispatch, still awaiting the next strike; optional in older saves. */
        public PowerDispatch.Month pendingMonth;
        public DispatchRecord pendingDispatch;
        public Substations.Costs pendingGridCosts;
        /** What the water's books paid the power's this month for the works' power, and the update the next strike prices it on (PW1-W); absent in older saves. */
        public double waterPowerPaid;
        /** The held tariff in local money per water unit, excluding the struck power charge. */
        public double waterTariff;
        public WaterDraw pendingWater;
        /** The share of the wires' carry the month's grid posts were offered at (getWiresShare(), ASH1); absent in a save from before it, NaN here, which loads as 1. */
        public double wiresShare = Double.NaN;
    }

    public PowerState toPowerState() {
        PowerState s = new PowerState();
        s.struck = struck.copy();
        s.fuelLocal = fuelLocal; s.fuelImported = fuelImported; s.upkeepPaid = upkeepPaid;
        s.fuelImportedByGood = new LinkedHashMap<>(fuelImportedByGood);
        s.fuelFreight = fuelRow.freightPaid();
        s.fuelFreightBy = new LinkedHashMap<>(fuelRow.freightPaidBy());
        s.paidDispatchMonth = paidDispatchMonth;
        s.fuelPaidMonth = fuelPaidMonth;
        s.pendingMonth = latest.copy(); s.pendingDispatch = latestRecord;
        s.pendingGridCosts = latestGridCosts;
        s.waterPowerPaid = waterPowerPaid; s.waterTariff = pricePerWaterUnit; s.pendingWater = latestWater;
        s.wiresShare = wiresShare;
        return s;
    }

    /** True from a load whose save carried no struck book until seedLoadedRatio() has given the founding book the ratio the load computed. */
    private boolean seedOnLoad;

    /**
     * A save from before PW1 carries no book (REV-PW1c): it loads the founding book, and here, on the load path after updateServices() has
     * dispatched the loaded city, that book takes the ratio just computed, the one the load handed the sectors before PW1 (they then take back
     * the ratios their month ran at, Sector.restoreBills(), and bill the first month at them and the founding tariff, as before PW1); the next
     * month strikes its own book. Does nothing after a save that carried one, or once done.
     */
    public void seedLoadedRatio() {
        if (!seedOnLoad) return;
        seedOnLoad = false;
        struck.ratio = energyRatio;
    }

    /** Restores the completed closing flow after the load's LAST derived-services rebuild, for the next strike. */
    public void restorePendingPower() {
        // Derived services have just rebuilt. Their new dispatch cannot replace the completed flow the next strike consumes.
        if (pendingLoadedMonth != null && pendingLoadedRecord != null) {
            latest = pendingLoadedMonth; latestRecord = pendingLoadedRecord;
            latestGridCosts = pendingLoadedGridCosts;
            latestRows = new ArrayList<>();
            for (RowRecord r : latestRecord.rows().stream().sorted(java.util.Comparator.comparingInt(RowRecord::sourceIndex)).toList()) {
                String name = r.id() == WORKS_ID ? WORKS_ROW : r.id() == GRID_ID ? GRID_ROW : "plants";
                if (plants != null) for (BuildingsTemplate t : plants.keySet()) if (t.getId() == r.id()) { name = t.getName(); break; }
                PowerDispatch.Row row = switch (r.kind()) {
                    case MUST_RUN -> PowerDispatch.Row.mustRun(name, r.offeredKw());
                    case WIND -> PowerDispatch.Row.wind(name, r.offeredKw());
                    case SOLAR -> PowerDispatch.Row.solar(name, r.offeredKw());
                    case HYDRO -> PowerDispatch.Row.hydro(name, r.offeredKw(), r.waterKwh(), r.upkeepPerKwh());
                    case FUELLED -> PowerDispatch.Row.fuelled(name, r.offeredKw(), r.marginal(), r.fuel(), r.fuelPerKwh(), r.upkeepPerKwh());
                };
                for (int s = 0; s < PowerDispatch.HALVES; s++) row.gen[s] = r.runKw().get(s);
                row.kwh = r.kwh(); row.fuelUnits = r.fuelUnits(); row.earned = r.receipts();
                latestRows.add(row);
            }
            energyRatio = latest.ratio;
        }
        // ...and the water's update the next strike prices the works' power on (PW1-W); an older save has none and keeps the rebuild's, from the same stock.
        if (pendingLoadedWater != null) latestWater = pendingLoadedWater;
        pendingLoadedWater = null;
        pendingLoadedMonth = null; pendingLoadedRecord = null;
        pendingLoadedGridCosts = null;
    }

    /** Restores a save's book and fuel paid; a save with none (null, or no book) leaves the founding book. */
    public void restorePowerState(PowerState s) {
        struck = s == null || s.struck == null ? Book.founding() : s.struck.copy();
        seedOnLoad = s == null || s.struck == null;
        pendingLoadedMonth = s == null || s.pendingMonth == null ? null : s.pendingMonth.copy();
        pendingLoadedRecord = s == null ? null : s.pendingDispatch;
        pendingLoadedGridCosts = s == null ? null : s.pendingGridCosts;
        pendingLoadedWater = s == null ? null : s.pendingWater;
        waterPowerPaid = s == null ? 0 : s.waterPowerPaid;
        // ...and the share the saved month offered its grid posts at, before the load's rebuild counts them (ASH1); every post in a save from before it.
        wiresShare = s == null || !(s.wiresShare >= 0 && s.wiresShare <= 1) ? 1 : s.wiresShare;
        if (s == null) { fuelLocal = fuelImported = upkeepPaid = 0; fuelRow.reset(); paidDispatchMonth = fuelPaidMonth = -1; return; }
        pricePerWaterUnit = s.waterTariff;
        setFuelPaid(s.fuelLocal, s.fuelImported, s.upkeepPaid, s.fuelImportedByGood);
        fuelRow.reset();
        fuelRow.restoreFreight(s.fuelFreight, s.fuelFreightBy);
        paidDispatchMonth = s.paidDispatchMonth;
        fuelPaidMonth = s.fuelPaidMonth;
    }

    //setters
    public void setWattsProduction(double watts) {
        this.baseProduction = watts + baseGrid();
    }

    /** The city's draw, kW; the load a forecast plans for is the same one until setPlannedConsumption(). */
    public void setWattsConsumption(double watts) {
        this.consumption = watts;
        this.plannedConsumption = watts;
    }

    /** The load a forecast plans for (PL1), kW: set beside the draw. */
    public void setPlannedConsumption(double watts) {
        this.plannedConsumption = watts;
    }

    public void setWaterProduction(double water) {
        this.baseWaterProduction = water + baseWater();
    }

    /** The two parts of that nameplate (0.7.59): the fresh plants' and the desalination plants'. Set beside it by ServicesManager. */
    public void setWaterSources(double fresh, double desal) {
        this.freshNameplate = Math.max(0, fresh);
        this.desalNameplate = Math.max(0, desal);
    }

    /** The fresh water limit, from the city's land and rights (Game.getFreshCap()); infinite for none. */
    public void setFreshCap(double cap) {
        this.freshCap = Double.isNaN(cap) ? Double.POSITIVE_INFINITY : Math.max(0, cap);
    }

    /** Summed draw of every building standing, from the templates. */
    public void setBuildingWaterDraw(double water) {
        this.buildingWaterDraw = water;
    }

    /** The commercial + industrial slice, i.e. the part with a paying customer. */
    public void setBilledWaterDraw(double water) {
        this.billedWaterDraw = water;
    }

    /**
     * The people. Kept separate from the building draw so the report can show
     * which of the two is actually eating the supply - that is the difference
     * between "stop building housing" and "stop building food plants".
     */
    public void setPopulation(long population) {
        this.residentWaterDraw = population * WATER_PER_PERSON;
    }

    public void setPricePerWaterUnit(double price) {
        this.pricePerWaterUnit = price;
    }

    //passers
    //calculators
    /**
     * The month dispatched (PW1, THE MERIT ORDER): the rows the city's plants make, run against the grid's draw by PowerDispatch;
     * energyRatio is the energy served over the energy asked, and production the power offered, as the screens have read it.
     */
    public void updateEnergyRatio() {
        double fill = averageUtilityFill;
        int month = monthOfYear();
        // PW9: the founding endowment has no posts. Pooling it with the first small station's staff fabricated a loss larger
        // than that station adds. Keep it fixed; synthetic fixture output uses the pool, real plants their own posts' fill.
        production = baseGrid() + (plants == null ? (baseProduction - baseGrid()) * fill : 0);
        // ...and what the works sell the grid, whatever the utility's staffing (0.7.112, THE POWER THE WORKS MAKE).
        if (worksPower > 0) production += worksPower;

        List<PowerDispatch.Row> rows = new ArrayList<>();
        if (worksPower > 0) rows.add(PowerDispatch.Row.mustRun(WORKS_ROW, worksPower));
        // ...the grid the city was founded with: free, as it has always been, and at the founding's size whatever the staffing.
        rows.add(PowerDispatch.Row.fuelled(GRID_ROW, baseGrid(), 0, null, 0, 0));
        if (plants == null) {
            // A handler nobody has told of its plants (a bare fixture): what setWattsProduction() was given, free to run, as it was.
            double watts = (baseProduction - baseGrid()) * fill;
            if (watts > 0) rows.add(PowerDispatch.Row.fuelled("plants", watts, 0, null, 0, 0));
        } else {
            for (Map.Entry<BuildingsTemplate, Long> e : plants.entrySet()) {
                BuildingsTemplate t = e.getKey();
                long n = e.getValue() == null ? 0 : e.getValue();
                if (n <= 0) continue;
                double own = ownFill(t, fill);
                rows.add(rowFor(t, n, 0, own, month));
                // A station's month is its water, its production1 over the month, whatever its staffing's share of its nameplate.
                production += t.getProduction1() * n * (t.isHydro() ? (own > 0 ? 1 : 0) : own);
            }
        }
        latestGridCosts = gridCostSource == null ? null : gridCostSource.get();
        latest = PowerDispatch.dispatch(rows, consumption, PowerDispatch.season(month, latitude()), voll,
                latestGridCosts == null ? Double.POSITIVE_INFINITY : latestGridCosts.carryKw());
        latestRows = rows;
        energyRatio = latest.ratio;
        // Keep the dispatch's own order and figures; no screen runs the dispatch or reprices a row.
        List<RowRecord> records = new ArrayList<>();
        for (int index : latest.getMeritOrder()) {
            PowerDispatch.Row r = rows.get(index);
            int id = WORKS_ROW.equals(r.name) ? WORKS_ID : GRID_ROW.equals(r.name) ? GRID_ID : FIXTURE_ID;
            double nameplate = r.kw;
            if (plants != null) for (Map.Entry<BuildingsTemplate, Long> e : plants.entrySet()) {
                if (!e.getKey().getName().equals(r.name)) continue;
                id = e.getKey().getId();
                nameplate = e.getKey().getNameplate() * e.getValue();
                break;
            }
            List<Double> run = new ArrayList<>();
            for (double kw : r.gen) run.add(kw);
            records.add(new RowRecord(id, index, r.kind, r.fuel, r.kw, nameplate, r.waterKwh, r.fuelPerKwh, r.upkeepPerKwh, r.kwh, r.fuelUnits,
                    r.earned, r.marginal, r.kwh * r.upkeepPerKwh, run));
        }
        latestRecord = new DispatchRecord(observationMonth == null ? -1 : observationMonth.getAsInt(),
                firmSupply == null ? -1 : firmSupply.getAsDouble(), records);
    }

    /**
     * The row n of a template make at this staffing, their output at nameplate moved by extraKw (0: the row the month runs, to the bit).
     * The upkeep is US$ a MWh at today's level (buildings.json): over 1e6 thousands a kWh, times FACTOR the founding's dollars, as a good's
     * world price is struck; the exchange rate (the world's price level in it) then makes it the month's city money, as it does the fuel's.
     * PW1: read as today's dollars it was 38.6 times too dear, nine-tenths of a coal plant's marginal.
     */
    private PowerDispatch.Row rowFor(BuildingsTemplate t, long n, double extraKw, double fill, int month) {
        double plate = t.getProduction1() * n + extraKw;
        double kw = plate * fill, upkeep = t.getVariableUpkeep() / 1e6 * PriceLevel.FACTOR, perKwh = t.fuelPerKwh();
        double lat = latitude();
        if (t.isHydro()) {
            // A station's month is its water (its production1 over the month, times the river's month: PW3), levelled under its nameplate and its staffing; a move moves both by the station's own proportion.
            double average = plate * (fill > 0 ? 1 : 0) * PowerDispatch.hydroMonth(month, lat);
            double extraCap = extraKw != 0 && t.getProduction1() > 0 ? extraKw * t.getNameplate() / t.getProduction1() : 0;
            return PowerDispatch.Row.hydro(t.getName(), (t.getNameplate() * n + extraCap) * fill, average * PowerDispatch.MONTH_HOURS, upkeep);
        }
        // PW3: the wind's month, and the sun's month at the city's latitude on the rack it stands on.
        if (t.isWind()) return PowerDispatch.Row.wind(t.getName(), kw * PowerDispatch.windMonth(month, lat));
        if (t.isSolar()) return PowerDispatch.Row.solar(t.getName(), kw * PowerDispatch.solarMonth(month, lat, trackers()));
        if (perKwh > 0) return PowerDispatch.Row.fuelled(t.getName(), kw, marginalOf(t), t.getFuel(), perKwh, upkeep);
        return PowerDispatch.Row.fuelled(t.getName(), kw, 0, null, 0, 0);
    }

    /** What a kWh a plant runs costs this month, city money: a fuelled row's marginalOf() (its fuel delivered), a station's variable upkeep at the exchange rate (its water is free), a wind or solar farm's nothing. */
    public double runningPerKwh(BuildingsTemplate t) {
        return t.isHydro() ? t.getVariableUpkeep() / 1e6 * PriceLevel.FACTOR * exchangeRate() : marginalOf(t);
    }

    /**
     * What a kWh of a fuelled plant costs to run this month, city money: its fuel DELIVERED (the city's price at the mine and the haul, as the EIA
     * prices a plant's fuel: setFuelPrice(), setFuelFreight()) and its variable upkeep at the exchange rate; 0 for a row that burns nothing.
     */
    public double marginalOf(BuildingsTemplate t) {
        double perKwh = t.fuelPerKwh(), upkeep = t.getVariableUpkeep() / 1e6 * PriceLevel.FACTOR;
        return perKwh > 0 ? (fuelPrice(t.getFuel()) + fuelFreight(t.getFuel())) * perKwh + upkeep * exchangeRate() : 0;
    }

    /**
     * The kW the grid delivers its customers with one template's output at nameplate moved by moveKw (PW1-L): the month's dispatch run
     * again on the rows it ran, at the same draw, season, cap price and wires, that template's row made at its output moved (a template
     * with no row gains one; a bare fixture's single row of plants takes the move), and the draw delivered at the ratio it comes to, as
     * the bills deliver it. The flat rule it replaces (output capped by the draw) served every kW of the month alike, so a plant read as
     * idle in a month whose calm peak it carried. The month's own rows are copied, never run again: the struck figures stand.
     */
    public double deliveredWith(BuildingsTemplate t, double moveKw) {
        double fill = averageUtilityFill;
        List<PowerDispatch.Row> rows = new ArrayList<>();
        boolean moved = false;
        for (PowerDispatch.Row r : latestRows) {
            if (t != null && plants != null && !moved && t.getName().equals(r.name)) {
                long n = 0;
                for (Map.Entry<BuildingsTemplate, Long> e : plants.entrySet())
                    if (e.getKey().getId() == t.getId() && e.getValue() != null) n = e.getValue();
                // The row's own price and fuel, at the output moved.
                PowerDispatch.Row own = rowFor(t, n, moveKw, ownFill(t, fill), monthOfYear());
                rows.add(r.offering(own.kw, own.waterKwh));
                moved = true;
            } else if (t != null && plants == null && !moved && "plants".equals(r.name)) {
                // A handler nobody has told of its plants: its one row of plants, free to run, takes the move, as the flat rule moved its output.
                rows.add(r.offering(r.kw + moveKw * fill, 0));
                moved = true;
            } else {
                rows.add(r.offering(r.kw, r.waterKwh));
            }
        }
        if (!moved && moveKw > 0 && t != null)
            rows.add(plants == null ? PowerDispatch.Row.fuelled("plants", moveKw * fill, 0, null, 0, 0) : rowFor(t, 0, moveKw, ownFill(t, fill), monthOfYear()));
        PowerDispatch.Month m = PowerDispatch.dispatch(rows, consumption, PowerDispatch.season(monthOfYear(), latitude()), voll,
                latestGridCosts == null ? Double.POSITIVE_INFINITY : latestGridCosts.carryKw());
        return consumption * m.ratio;
    }

    /**
     * What the city's power costs to run for a year at today's draw with these plants added (PW3, the planner's spread): the twelve
     * calendar months dispatched on the plants standing plus `added`, each month's load, wind, sun and water at the city's place, and the
     * twelve summed - a fuelled row's kWh at its marginal cost, a station's at its variable upkeep, and every kWh left unserved at the
     * cap price (voll). City money a year. Nothing struck moves: the rows are made fresh and dispatched aside.
     */
    public double yearRunning(Map<BuildingsTemplate, Long> added) {
        double fill = averageUtilityFill, carry = latestGridCosts == null ? Double.POSITIVE_INFINITY : latestGridCosts.carryKw();
        Map<BuildingsTemplate, Long> fleet = new LinkedHashMap<>();
        if (plants != null) fleet.putAll(plants);
        if (added != null) for (Map.Entry<BuildingsTemplate, Long> e : added.entrySet()) if (e.getValue() != null) fleet.merge(e.getKey(), e.getValue(), Long::sum);
        double cost = 0;
        for (int month = 1; month <= 12; month++) {
            List<PowerDispatch.Row> rows = new ArrayList<>();
            if (worksPower > 0) rows.add(PowerDispatch.Row.mustRun(WORKS_ROW, worksPower));
            rows.add(PowerDispatch.Row.fuelled(GRID_ROW, baseGrid(), 0, null, 0, 0));
            if (plants == null) {
                double watts = (baseProduction - baseGrid()) * fill;
                if (watts > 0) rows.add(PowerDispatch.Row.fuelled("plants", watts, 0, null, 0, 0));
            }
            for (Map.Entry<BuildingsTemplate, Long> e : fleet.entrySet()) {
                long n = e.getValue() == null ? 0 : e.getValue();
                if (n > 0) rows.add(rowFor(e.getKey(), n, 0, ownFill(e.getKey(), fill), month));
            }
            PowerDispatch.Month m = PowerDispatch.dispatch(rows, consumption, PowerDispatch.season(month, latitude()), voll, carry);
            for (PowerDispatch.Row r : rows) {
                cost += r.kwh * r.marginal;
                if (r.kind == PowerDispatch.Kind.HYDRO) cost += r.kwh * r.upkeepPerKwh * exchangeRate();
            }
            for (int s = 0; s < PowerDispatch.HALVES; s++) cost += m.unserved[s] * PowerDispatch.halfHours(s) * voll;
        }
        return cost;
    }

    public void updateWaterRatio() {

        waterConsumption = buildingWaterDraw + residentWaterDraw;

        waterProduction = baseWaterProduction * averageUtilityFill;
        freshDrawn = freshNameplate * averageUtilityFill;
        desalOutput = desalNameplate * averageUtilityFill;

        // ...unless the fresh plants would treat more than the city's fresh
        // water yields: then they treat the cap and the rest idles (0.7.59,
        // THE FRESH WATER LIMIT). Not binding, the line above is the old
        // formula to the bit.
        if (freshDrawn > freshCap) {
            freshDrawn = freshCap;
            waterProduction = (baseWater() + desalNameplate) * averageUtilityFill + freshCap;
        }

        // The legacy wells keep running with nobody on shift, same as the base grid.
        if (averageUtilityFill == 0) {
            waterProduction = baseWater();
            freshDrawn = 0;
            desalOutput = 0;
        }

        // Nothing consumes water yet, so this would be 0/0 -> NaN, and a NaN
        // ratio silently poisons everything downstream that multiplies by it
        // the moment consumption is wired up. Guard on demand instead.
        waterRatio = (waterConsumption > 0)
                ? Math.min(waterProduction / waterConsumption, 1)
                : 1;
        // ...and the month's water works, which price the month's water (PW1-W, THE WATER'S POWER) while the sea's is needed: the land's water first, the wells'
        // and the fresh works', then the sea's, each kind's delivered the demand it takes past the kind before it.
        double served = Math.min(waterConsumption, waterProduction), land = Math.min(waterConsumption, waterProduction - desalOutput);
        latestWater = new WaterDraw(freshWorksDraw, seaWorksDraw, Math.max(0, land), Math.max(0, served - land), desalOutput);
    }

    /**
     * Both utilities consolidated. Water now contributes revenue and payroll
     * here, so this is no longer electricity alone.
     */
    public double getUtilityIncome() {
        return getElectricityIncome() + getWaterIncome();
    }

    /**
     * NOTE: this now takes the electricity and water job arrays separately
     * rather than one combined array. The fill rate and the total payroll are
     * unchanged - they are computed off the sum - but the report needs to
     * attribute payroll to one utility or the other, and that is impossible to
     * recover once the arrays have been added together.
     */
    public void updateUtilitiyWages(double[] wages, long[] electricityJobs, long[] waterJobs) {

        if (wages == null || electricityJobs == null || waterJobs == null || utilityWages == null) {
            System.out.println("null stores");
            System.out.println(wages + " " + electricityJobs + " " + waterJobs + " " + utilityWages);
            return; // nothing to update print error

        }

        int length = Math.min(
                Math.min(wages.length, utilityWages.length),
                Math.min(electricityJobs.length, waterJobs.length));

        long[] jobs = new long[utilityJobs.length];
        for (int i = 0; i < length; i++) {
            jobs[i] = electricityJobs[i] + waterJobs[i];
        }
        utilityJobs = jobs;

        for (int i = 0; i < length; i++) {
            utilityWages[i] = 0;
            electricityWages[i] = 0;
            waterWages[i] = 0;
        }
        for (int i = 0; i < length; i++) {
            electricityWages[i] += wages[i] * electricityJobs[i];
            waterWages[i]       += wages[i] * waterJobs[i];
            utilityWages[i]     += wages[i] * jobs[i];

        }
        double totalFilled = 0;
        long totalJobsUtility = 0;

        if (fillRate != null) {

            for (int i = 0; i < jobs.length; i++) {
                totalFilled += fillRate[i] * jobs[i];// filled positions
                totalJobsUtility += jobs[i];
            }

            if (totalJobsUtility == 0) {
                averageUtilityFill = 1;  // no jobs means fully filled by default
            }

            if (totalJobsUtility != 0) {
                averageUtilityFill = totalFilled / totalJobsUtility;

            }
        } else {
            System.out.println("fillRate is null");
        }
    }

    public void updateJobFillRate(double[] fillRate) {

        System.arraycopy(fillRate, 0, this.fillRate, 0, fillRate.length);
        fillRatesGiven = true;
    }

    /** Whether the city's fill rates by job have been handed in (updateJobFillRate()): until they are, every plant runs at the pooled fill. */
    private boolean fillRatesGiven;

    //printers
    public void printUtilitiesInfo() {

        System.out.println("\n====================== MUNICIPAL UTILITIES REPORT ======================");

        /* -------------------------------------------------------------------
       ELECTRIC POWER
       ------------------------------------------------------------------- */
        System.out.println("\n------------------ ELECTRIC POWER GENERATION AUTHORITY ------------------");

        /* 1. Grid Status */
        System.out.println("\nGRID STATUS");
        System.out.printf("Grid Satisfaction:        %.1f%%%n", energyRatio * 100);
        System.out.printf("System Stability:         %s%n", (energyRatio >= 1.0 ? "STABLE" : "BROWNOUT"));

        /* 2. Energy Load Analysis */
        System.out.println("\nENERGY LOAD ANALYSIS");
        System.out.printf("Total Grid Consumption:   %s kW%n", formatter.format(consumption));
        System.out.printf("Maximum Generation:       %s kW%n", formatter.format(baseProduction));
        System.out.printf("Current Power Output:     %s kW%n", formatter.format(production));

        double elecRev = getElectricityRevenue();
        double elecPay = getElectricityPayroll();

        System.out.println("\nINCOME STATEMENT (ELECTRIC POWER)");
        System.out.printf("  Electricity Sales:              %s%n", Currency.writing().write(formatter.format(elecRev)));
        System.out.printf("  Payroll Expense:                -%s%n", Currency.writing().write(formatter.format(elecPay)));
        System.out.printf("  NET INCOME (ELECTRIC):          %s%n", Currency.writing().write(formatter.format(elecRev - elecPay)));

        if (energyRatio < 1.0) {
            System.out.println("\n[CRITICAL] ELECTRICAL GRID SHORTAGE");
            System.out.printf("Additional Capacity Needed:       %s kW%n",
                    formatter.format(consumption - production));
            System.out.println("Industrial and Commercial efficiency may be reduced.");
        }

        /* -------------------------------------------------------------------
       WATER
       ------------------------------------------------------------------- */
        System.out.println("\n----------------------- MUNICIPAL WATER AUTHORITY -----------------------");

        System.out.println("\nSUPPLY STATUS");
        System.out.printf("Supply Satisfaction:      %.1f%%%n", waterRatio * 100);
        System.out.printf("System Status:            %s%n", (waterRatio >= 1.0 ? "ADEQUATE" : "RATIONING"));

        System.out.println("\nWATER LOAD ANALYSIS");
        System.out.printf("Resident Draw:            %s units%n", formatter.format(residentWaterDraw));
        System.out.printf("Building Draw:            %s units%n", formatter.format(buildingWaterDraw));
        System.out.printf("Total Draw:               %s units%n", formatter.format(waterConsumption));
        System.out.printf("  of which billed:        %s units%n", formatter.format(billedWaterDraw));
        System.out.printf("  of which unbilled:      %s units%n", formatter.format(getUnbilledWaterDraw()));
        System.out.printf("Maximum Capacity:         %s units%n", formatter.format(baseWaterProduction));
        if (isFreshCapped()) {
            System.out.printf("Fresh Water Limit:        %s units (%.0f%% of the plants' nameplate idle)%n",
                    formatter.format(freshCap), getFreshIdleShare() * 100);
        }
        System.out.printf("Current Output:           %s units%n", formatter.format(waterProduction));
        System.out.printf("Price per Unit:           %s%n", Currency.writing().write(formatter.format(pricePerWaterUnit)));

        double waterRev = getWaterRevenue();
        double waterPay = getWaterPayroll();

        System.out.println("\nINCOME STATEMENT (WATER)");
        System.out.println("  (Only commercial and industrial draw is invoiced -");
        System.out.println("   households have no cash, so resident water is unbilled.)");
        System.out.printf("  Water Sales:                    %s%n", Currency.writing().write(formatter.format(waterRev)));
        System.out.printf("  Payroll Expense:                -%s%n", Currency.writing().write(formatter.format(waterPay)));
        if (waterPowerPaid != 0) System.out.printf("  The Works' Power:               -%s%n", Currency.writing().write(formatter.format(waterPowerPaid)));
        System.out.printf("  NET INCOME (WATER):             %s%n", Currency.writing().write(formatter.format(getWaterIncome())));

        if (waterRatio < 1.0) {
            System.out.println("\n[CRITICAL] WATER SUPPLY SHORTAGE");
            System.out.printf("Additional Capacity Needed:       %s units%n",
                    formatter.format(waterConsumption - waterProduction));
            System.out.println("Industrial and Commercial output is reduced.");
        }

        /* -------------------------------------------------------------------
       CONSOLIDATED
       ------------------------------------------------------------------- */
        System.out.println("\n-------------------------- RESOURCE UTILIZATION -------------------------");
        System.out.printf("Labor Fill Rate:          %.1f%%%n", averageUtilityFill * 100);
        System.out.println("(One workforce runs both utilities, so this fill rate gates them together.)");

        double totalRev = elecRev + waterRev;
        double totalPay = elecPay + waterPay;
        double netIncome = totalRev - totalPay;

        System.out.println("\n------------------ CONSOLIDATED (ALL UTILITIES) ------------------------");
        System.out.printf("Total Revenue:                    %s%n", Currency.writing().write(formatter.format(totalRev)));
        System.out.printf("Total Operating Expenses:         -%s%n", Currency.writing().write(formatter.format(totalPay)));
        System.out.printf("NET INCOME (UTILITIES):           %s%n", Currency.writing().write(formatter.format(netIncome)));

        /* Tax Summary */
        double taxIncome = netIncome; //* pTaxRate;

        System.out.println("\n----------------------------- TAX SUMMARY -----------------------------");
        System.out.printf("Utility Net Income:               %s%n", Currency.writing().write(formatter.format(netIncome)));
        System.out.printf("Government Tax Revenue:           %s%n", Currency.writing().write(formatter.format(taxIncome)));

        System.out.println("=======================================================================\n");
    }

    //miscelanous
    private static final NumberFormat formatter = NumberFormat.getNumberInstance(Locale.CANADA);

    static {
        formatter.setMaximumFractionDigits(2);
        formatter.setMinimumFractionDigits(0);
    }


    /** The utilities' prices and this month's bills, in the new unit. */
    public void redenominate(double scale) {
        voll         *= scale;
        transmission *= scale;
        distribution *= scale;
        scale(struck, scale);
        if (latestRecord != null) latestRecord = latestRecord.scaled(scale);
        if (latestGridCosts != null) latestGridCosts = latestGridCosts.scaled(scale);
        if (pendingLoadedGridCosts != null) pendingLoadedGridCosts = pendingLoadedGridCosts.scaled(scale);
        // ...and the month last dispatched, which strikePower() would read in the old unit.
        latest.energyPrice *= scale;
        for (int s = 0; s < latest.price.length; s++) latest.price[s] *= scale;
        // ...its rows too, their running cost a kWh with what they earned: left in the old unit, the struck plants' running cost and the
        // homes' cost of service read a hundred times over in the reform's month, and a rate case heard on that year set the tariff 1.6x (CUR1).
        List<PowerDispatch.Row> rows = new ArrayList<>(latestRows.size());
        for (PowerDispatch.Row r : latestRows) rows.add(r.scaled(scale));
        latestRows = rows;
        fuelLocal    *= scale;
        fuelImported *= scale;
        fuelImportedByGood.replaceAll((good, cost) -> cost * scale);
        upkeepPaid   *= scale;
        fuelRow.scale(scale);
        waterPowerPaid *= scale;
        pricePerWaterUnit *= scale;
        billedElectricityRevenue *= scale;
        billedWaterRevenue       *= scale;
        billedPowerBought        *= scale;
        for (int i = 0; i < utilityWages.length; i++)     utilityWages[i]     *= scale;
        for (int i = 0; i < electricityWages.length; i++) electricityWages[i] *= scale;
        for (int i = 0; i < waterWages.length; i++)       waterWages[i]       *= scale;
    }

}
