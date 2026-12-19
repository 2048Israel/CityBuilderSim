package ham.citybuildersim;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * The private economy: every sector, every market, the credit desk, the
 * tax policy and the national accounts, and the month they run in.
 *
 * SINCE THE SECTOR TEMPLATE (2026-09-11) this class holds a REGISTRY and
 * loops it. It used to hold five handlers by name and loop them by hand in
 * eleven places - pricing credit, charging property tax, pushing balance
 * sheets, settling loans, striking VAT, banking the month, restoring a save
 * - and each of those was a place a seventh sector would have been
 * forgotten. See Sectors, Sector and claude/the-sector-template.md.
 *
 * WHAT IS STILL HERE BY NAME: the two housing figures the landlords need
 * from the family model and the land office (see updateHousing()), and
 * the shops' budget constraint, which Game hands in from the households.
 * Both are inputs to a sector that is not a factory, and they arrive here
 * because this class already talks to everything that produces them.
 *
 * @author Jerus
 */
public class EconomyManager {

    /* ===================================================================
       THE CITY'S PARTS
       =================================================================== */

    private final BuildingManager buildingManager;
    private final Markets markets = new Markets();
    private final Sectors sectors;
    private final BusinessDebtManager businessDebtManager;
    private final TaxPolicy taxPolicy = new TaxPolicy();
    private final SalesTaxLedger salesTaxLedger = new SalesTaxLedger();
    private final NationalAccounts nationalAccounts = new NationalAccounts();

    public EconomyManager(BuildingManager buildingManager) {
        this.buildingManager = buildingManager;
        this.sectors = new Sectors(buildingManager, markets);
        this.businessDebtManager = new BusinessDebtManager();
        businessDebtManager.setSectors(sectors.keys());
    }

    public Sectors getSectors()                          { return sectors; }
    public Markets getMarkets()                          { return markets; }
    public GoodsMarket getMarket(Good g)                 { return markets.get(g); }
    public BusinessDebtManager getBusinessDebtManager()  { return businessDebtManager; }
    public TaxPolicy getTaxPolicy()                      { return taxPolicy; }
    public SalesTaxLedger getSalesTaxLedger()            { return salesTaxLedger; }
    public NationalAccounts getNationalAccounts()        { return nationalAccounts; }
    public BuildingManager getBuildingManager()          { return buildingManager; }

    /** A sector by its saved name, or null. */
    public Sector sector(String key) { return sectors.byKey(key); }

    /* ===================================================================
       WHAT THE CITY TELLS THE ECONOMY EACH MONTH
       =================================================================== */

    private double cash;
    private long totalJobs;
    private long population;
    private long households;
    private double totalWage;
    private final double[] fillRate = new double[11];

    /** What ONE job of each tier costs a month, as PopulationManager last set it. */
    private final double[] wageRates = new double[11];

    /** The wage bill per job type, staffed, for the banded wage tax. */
    private double[] staffedWagePerType = new double[JobType.values().length];

    /** The bank's posts, so its tellers can be charged to the bank and not to the shops. */
    private long[] bankJobs;

    public void setTotalJobs(long jobs)       { totalJobs = jobs; }
    public void setPopulation(long pop)       { population = pop; }
    public void setHouseholds(long houseCap)  { households = houseCap; }
    public void setCash(int money)            { cash = money; }
    public void setTotalWage(double wage)     { totalWage = wage; }

    /**
     * The city's own crude for the month's accounts (0.7.85; StrategicReserve):
     * the tonnes its strategic reserve holds - among the goods held, beside
     * the sectors' - and what the strike settled of its fill bought abroad
     * and its release shipped, among the imports and the exports. Told by
     * Game before updateNationalAccounts().
     */
    private double cityCrudeTonnes, cityCrudeImports, cityCrudeExports;

    public void setCityCrude(double tonnes, double imports, double exports) {
        cityCrudeTonnes = Double.isFinite(tonnes) ? Math.max(0, tonnes) : 0;
        cityCrudeImports = Double.isFinite(imports) ? Math.max(0, imports) : 0;
        cityCrudeExports = Double.isFinite(exports) ? Math.max(0, exports) : 0;
    }

    /** What the utility bought across the edge this month, city money: the coal from the world and the plants' variable upkeep (PW1). Told by Game before updateNationalAccounts(). */
    private double utilityImports;

    public void setUtilityImports(double imports) {
        utilityImports = Double.isFinite(imports) ? Math.max(0, imports) : 0;
    }
    public void setWageDetail(double[] staffedPerType) {
        if (staffedPerType != null) this.staffedWagePerType = staffedPerType.clone();
    }
    public double[] getStaffedWagePerType()   { return staffedWagePerType.clone(); }

    /** The payroll bases are kept separately because overtime is summed differently in the total. */
    record TaxPayroll(double total, double[] staffed) { }

    TaxPayroll taxPayrollForSave() {
        return new TaxPayroll(totalWage, getStaffedWagePerType());
    }

    void restoreTaxPayroll(TaxPayroll saved) {
        if (saved == null || saved.staffed() == null || saved.staffed().length != JobType.values().length) return;
        setTotalWage(saved.total());
        setWageDetail(saved.staffed());
    }
    public long getPopulation()               { return population; }

    public void updateJobFillRate(double[] fill) {
        if (fill == null) return;
        System.arraycopy(fill, 0, fillRate, 0, Math.min(fill.length, fillRate.length));
        for (Sector s : sectors.all()) s.updateJobFillRate(fillRate);
    }

    /**
     * The wage schedule, handed to every sector with its own posts.
     *
     * @param wagePerType what one post of each tier costs a month
     * @param bankPosts   the bank's posts, which belong to no sector
     */
    public void updateWages(double[] wagePerType, long[] bankPosts) {
        if (wagePerType == null) return;
        System.arraycopy(wagePerType, 0, wageRates, 0, Math.min(wagePerType.length, wageRates.length));
        this.bankJobs = bankPosts;
        for (Sector s : sectors.all()) {
            s.updateJobFillRate(fillRate);
            s.updateWages(wageRates, s.postsPerTier());
        }
    }

    /** A copy, so nothing downstream can quietly rewrite the schedule. */
    public double[] getWageRates() { return wageRates.clone(); }

    /**
     * What the bank's own staff cost this month. A Commercial Bank is a
     * COMMERCIAL building with no sector, so its posts are in nobody's
     * payroll but the bank's - charged by Game through Bank.payRunning().
     */
    public double getBankPayroll() {
        if (bankJobs == null) return 0;
        double total = 0;
        int n = Math.min(bankJobs.length, wageRates.length);
        for (int i = 0; i < n; i++) total += bankJobs[i] * wageRates[i] * fillRate[i];
        return total;
    }

    /* ----------------------------- utilities ----------------------------- */

    private double pricePerWatt;
    /** The struck book's other two prices (PW1): Heavy Industry and Mining, and what a works' surplus is paid. */
    private double pricePerWattIndustry, pricePerWattWorks;
    private double pricePerWaterUnit;

    public double getPricePerWatt()      { return pricePerWatt; }
    public double getIndustryPricePerWatt() { return pricePerWattIndustry; }
    public double getWorksPricePerWatt() { return pricePerWattWorks; }
    /** The water's price a unit as the planners read it (and Recipes.pricesOf() with them): the year's mean, the season out (PW1-R); the sectors are billed at their own, the season in. */
    public double getPricePerWaterUnit() { return pricePerWaterUnit; }

    /** What a planner values a building's power draw at: the industry price for Heavy Industry and Mining, the commerce price for the rest. */
    public double getPowerPriceFor(BuildingsTemplate t) {
        return BuildingsTemplate.isHighVoltage(t) ? pricePerWattIndustry : pricePerWatt;
    }

    /** One price for all three (a fixture's): commerce, industry and the works' surplus. */
    public void setPricePerWatt(double price) {
        setPowerPrices(price, price, price);
    }

    /** The utility's struck book (PW1): what commerce and light industry pay, what Heavy Industry and Mining pay, what a works' surplus is paid; each city money a kW a month. */
    public void setPowerPrices(double commerce, double industry, double works) {
        pricePerWatt = commerce;
        pricePerWattIndustry = industry;
        pricePerWattWorks = works;
        for (Sector s : sectors.all()) s.setPowerPrices(commerce, industry, works);
    }

    /** The struck book's season (PW1-R), the month's load over the year's mean: each sector's bill is its draw x ratio x season x its price. Set beside setPowerPrices() wherever the book's prices are handed down, the month's strike and the load path. */
    public void setPowerSeason(double season) {
        for (Sector s : sectors.all()) s.setPowerSeason(season);
    }

    /** One water price for the bills and the planners (a fixture's, or a city with no season to tell them apart). */
    public void setPricePerWaterUnit(double price) {
        setPricePerWaterUnit(price, price);
    }

    /** The water's two prices (PW1-R, REV-PW1-R): each sector billed at the month's, the works' power served at the book's season; the planners at the year's mean, so a works' choice does not swing with the month. */
    public void setPricePerWaterUnit(double billed, double planned) {
        pricePerWaterUnit = planned;
        for (Sector s : sectors.all()) s.setPricePerWaterUnit(billed);
    }

    public void setEnergyRatio(double ratio) { for (Sector s : sectors.all()) s.setEnergyRatio(ratio); }
    public void setWaterRatio(double ratio)  { for (Sector s : sectors.all()) s.setWaterRatio(ratio); }
    /** The road network's throughput, handed to everyone whose goods move on it. */
    public void setRoadRatio(double ratio)   { for (Sector s : sectors.all()) s.setRoadRatio(ratio); }

    /**
     * ...and the same thing done properly, once the streams exist: each sector
     * feels the congestion IT generates.
     *
     * A contact centre is three hundred people and nothing shipped. A steel
     * mill is 83% ore. They stand in the same city on the same roads and they
     * do not have the same problem - the office's people can be on a tram
     * while the mill's lorries sit in the same jam they always did - and a
     * single city-wide ratio could not say so. The mix is the sector's own
     * buildings, which is the only honest measure of what it puts on the road.
     *
     * A SECTOR WITH NOTHING STANDING READS ONE, not zero: it is not being held
     * up by traffic, it simply is not there.
     */
    public void setRoadRatio(InfrastructureManager roads, BuildingManager buildings) {
        if (roads == null || buildings == null) return;
        for (Sector s : sectors.all()) {
            double[] mix = new double[Traffic.values().length];
            for (Traffic stream : Traffic.values()) {
                final Traffic t = stream;
                mix[t.ordinal()] = buildings.totalBySector(s.key(), b -> b.loadOf(t));
            }
            s.setRoadRatio(roads.throughputFor(mix));
        }
    }
    /** What is left of the workforce once this month's illness is taken off. Never touches payroll. See Health. */
    public void setHealthRatio(double ratio) { for (Sector s : sectors.all()) s.setHealthRatio(ratio); }

    /** What the sectors are currently running at, for the harnesses. */
    public double getHealthRatio() { return sectors.retail().getHealthRatio(); }

    /** The kW of the households' homes the grid lights (HomePower.electrifiedKw()), which they pay for and Real Estate does not; 0 until the game wires it (PW8). */
    private java.util.function.DoubleSupplier householdsHomesKw = () -> 0;

    public void setHouseholdsHomesKw(java.util.function.DoubleSupplier kw) { householdsHomesKw = kw == null ? () -> 0 : kw; }

    /** The homes' tariff, city money a kWh delivered (HomePower.rateCase(), PW8): what a home's power is valued at in its carry; 0 until the game wires it. */
    private java.util.function.DoubleSupplier homesTariff = () -> 0;

    public void setHomesTariff(java.util.function.DoubleSupplier perKwh) { homesTariff = perKwh == null ? () -> 0 : perKwh; }

    /** The share of the households' homes the grid lights (HomePower.electrifiedShare(), PW8): the share of a home's power its tenant pays the utility; 1 until the game wires it. */
    private java.util.function.DoubleSupplier homesElectrified = () -> 1;

    public void setHomesElectrifiedShare(java.util.function.DoubleSupplier share) { homesElectrified = share == null ? () -> 1 : share; }

    /** The share of a home's power its tenant pays the utility, the homes the grid lights: 0 to 1, the nearest end outside it, 0 for not a number (HomePower.measure()'s rule). */
    public double homesElectrifiedShare() {
        double s = homesElectrified.getAsDouble();
        return Double.isFinite(s) ? Math.max(0, Math.min(1, s)) : 0;
    }

    /**
     * Whether a new home is held to the tenant's whole cost of it (housingBuildHurdle(), PW8): true in every game. A check's or a probe's
     * switch, as Game.setOrderGate() is: false puts back the hurdle PW8 first shipped, the carry alone against the rent alone, the
     * counterfactual the young city's overbuild was traced on. Not saved: nothing in the game sets it.
     */
    private boolean tenantsWholeCost = true;

    /** A check's or a probe's: see tenantsWholeCost. Nothing in the game calls it. */
    public void setTenantsWholeCost(boolean on) { tenantsWholeCost = on; }

    /** Whether a new home is held to its tenant's whole cost: true unless a check or a probe said otherwise. */
    public boolean tenantsWholeCost() { return tenantsWholeCost; }

    /**
     * Every sector's draw, off its own buildings. Billed to the sectors that
     * draw it, water exactly as power is.
     *
     * Rental homes are billed to Real Estate like its other operating costs,
     * less the power of the homes the households live in: since PW8 their
     * households pay that to the utility themselves (HomePower), so it leaves
     * Real Estate's draw by the kW the households' homes were measured at.
     * The vacant doors, the estates' and leavers' homes and Real Estate's
     * other buildings stay Real Estate's, and so does the homes' water.
     * Buildings owned by the city or the bank remain unbilled here.
     */
    public void setElectricityConsumption() {
        // Read once: the measure walks the leases and the homes held (PW8).
        double homesKw = Math.max(0, householdsHomesKw.getAsDouble());
        for (Sector s : sectors.all()) {
            // ...each building's draw past the power it makes itself, and beside it what it makes past its
            // draw, sold to the grid (0.7.112, batch I2; Sector, THE POWER ITS WORKS MAKE THEMSELVES), at the activity the month settled (PL1).
            double kw = buildingManager.totalBySector(s.key(), t -> BuildingsTemplate.isBilledForUtilities(t) ? s.powerBought(t) : 0);
            double atRun = buildingManager.totalBySector(s.key(),
                    t -> BuildingsTemplate.isBilledForUtilities(t) ? s.plannedPowerBought(t) : 0);
            // PW8: the households' homes pay their own power, the share the grid lights, so it is not Real Estate's (the other sectors have no
            // such home); the lamp-lit share stays Real Estate's, billed to it as on main, so no kW served goes unbilled (REV-PW8 P1-1).
            if (sectors.realEstate().key().equals(s.key())) {
                kw = Math.max(0, kw - homesKw);
                atRun = Math.max(0, atRun - homesKw);
            }
            s.setElectricityConsumption(kw);
            s.setPowerSurplus(buildingManager.totalBySector(s.key(),
                    t -> BuildingsTemplate.isBilledForUtilities(t) ? s.powerSold(t) : 0));
            // ...the draw of the run its line is costed at, no order cutting it (PL1; Sector.getElectricityCostAtRun()).
            s.setElectricityAtRun(atRun);
            // ...and the share of that draw its Heavy Industry and Mining buildings take at high voltage (PW1; Sector.getElectricityCost()).
            double hvKw = buildingManager.totalBySector(s.key(),
                    t -> BuildingsTemplate.isBilledForUtilities(t) && BuildingsTemplate.isHighVoltage(t) ? s.powerBought(t) : 0);
            s.setHighVoltageShare(kw > 0 ? hvKw / kw : 0);
            s.setWaterConsumption(buildingManager.totalBySector(s.key(),
                    t -> BuildingsTemplate.isBilledForUtilities(t) ? t.getWaterConsumption() : 0));
        }
    }

    /** The month's power the works sold the grid, as the sectors' statements booked it (0.7.112): what the city's utility pays them. */
    public double getSectorPowerSold() {
        double total = 0;
        for (Sector s : sectors.all()) total += s.statement().powerSold;
        return total;
    }

    /** The month's power bills, as the sectors' statements booked them. */
    public double getSectorElectricityCharges() {
        double total = 0;
        for (Sector s : sectors.all()) total += s.statement().electricity;
        return total;
    }

    /** The month's water bills, likewise. */
    public double getSectorWaterCharges() {
        double total = 0;
        for (Sector s : sectors.all()) total += s.statement().water;
        return total;
    }

    /* ----------------------------- the world ----------------------------- */

    /**
     * Every world price in the game is quoted by the world in ITS money and
     * converted at this rate - times the world's own price level, which is
     * how world inflation rides in. Struck by Game.startOfMonthUpdate()
     * before anything is priced (strikeExchangeRate(), since AN1 the D$ the
     * goods are struck at rather than the D$ itself).
     */
    private double exchangeRate = 1.0;

    public void setExchangeRate(double rate) {
        this.exchangeRate = rate > 0 ? rate : 1.0;
        markets.setExchangeRate(this.exchangeRate);
        buildingManager.setExchangeRate(this.exchangeRate);
    }

    public double getExchangeRate() { return exchangeRate; }

    /* ===== THE D$ THE GOODS ARE STRUCK AT (AN1, 2026-10-22) =====
     *
     * Jerus, 2026-10-22: "Fix hyperinflation first". Since XR1 the D$ follows
     * its parity one for one, and until AN1 every traded price - the dock's
     * imports and exports, the band the city's own goods trade in, the
     * materials in a building's cost - was struck at the D$ of the month. So a
     * price rise moved parity, the D$ followed it, imports dearer, prices rose
     * again: the 0.7.2 ring, with no lag anywhere in it. The default playtest
     * ran 1.7e9 times its founding prices, the D$ at its 1e9 guard from m2160
     * (docs/queue/XR1-notes.md, section 3).
     *
     * So the goods are struck at a D$ that follows the D$ slowly: each month
     * they close PASS_THROUGH of the gap, in logs. The world's own price level
     * still rides in at once - it is the world's repricing, in its own money -
     * and only the D$'s moves are smoothed. A step in the D$ reaches every
     * traded price in full, half of it in two years; a D$ that keeps falling
     * is followed at a lag, which is what holds a price level that has
     * started to chase its own currency. The D$ itself, its parity and every
     * conversion of money (the vault, the debts, the land office) stay at the
     * D$ of the month: XR1's float is untouched.
     *
     * WHY ON THE GOODS AND NOT THE SHELF ALONE: measured on the default
     * playtest (docs/queue/AN1-notes.md), a lag on the grocery shelf's cost
     * alone left prices at 3.7e7 times founding; the ring runs through every
     * traded price, so the lag has to as well.
     */

    /**
     * How much of the gap, in logs, between the D$ the city's goods were last struck at and today's D$ they close in a month: a thirty-sixth, so half of a move in two years and 29% of it in the first - the dock's 64% in a year (Campa and Goldberg 2005) reaching a shelf whose price is half the import (est.), since nothing here keeps a local share of it.
     */
    public static final double PASS_THROUGH = 1 / 36.0;

    /** The D$ per US$ the goods were last struck at; 0 until the first strike, which strikes at the D$ itself. Saved (DataSave.struckRate). */
    private double struckRate;

    /** The speed the goods follow the D$ at: PASS_THROUGH, unless a harness's twin is told otherwise (not saved; a reload strikes at PASS_THROUGH). */
    private double passThroughSpeed = PASS_THROUGH;

    /**
     * The month's strike: the goods' D$ moves PASS_THROUGH of the way to
     * `rate` in logs (at once on the first strike, or after a save that did
     * not carry it), and every world price is struck at it times the world's
     * own price level.
     */
    public void strikeExchangeRate(double rate, double worldLevel) {
        if (rate > 0) struckRate = struckRate > 0 ? passThrough(struckRate, rate, passThroughSpeed) : rate;
        setExchangeRate(struckRate * worldLevel);
    }

    /** The rule alone: `struck` moved `speed` of the way to `rate`, in logs. */
    public static double passThrough(double struck, double rate, double speed) {
        return Math.exp(Math.log(struck) + speed * (Math.log(rate) - Math.log(struck)));
    }

    /** The D$ per US$ the goods were last struck at (0 before the first strike). */
    public double getStruckRate() { return struckRate; }

    /** The load path's half: the D$ the goods were struck at when the city was saved (0 on a save without it: the next strike is at the D$). */
    public void setStruckRate(double rate) { this.struckRate = rate > 0 ? rate : 0; }

    /** For a harness's twin only: the speed its goods follow the D$ at (one is the rule before AN1). */
    void setPassThroughForTest(double speed) { this.passThroughSpeed = speed; }

    /* ------------------------------ the land ------------------------------ */

    /**
     * What the city currently charges for a square foot, so assessed values
     * track the price the player sets. A real reassessment with teeth both
     * ways: raising the land price raises what every landowner owes.
     */
    private double landPricePerSqFt;

    public void setLandPricePerSqFt(double price) { this.landPricePerSqFt = price; }
    public double getLandPricePerSqFt()           { return landPricePerSqFt; }

    /**
     * What a sector's land is worth at the city's current price - on its books; the roll reads assessedLandValueOf() since 0.7.107.
     * Since ET3 a city with foothill or steep ground values it by the ground it stands on (landByReliefOf()): each class at its
     * own price (priceOfClass()). A city with neither, or before the land is pushed, the one price, as it always was.
     */
    public double landValueOf(Sector s) {
        if (!valuesByRelief()) return buildingManager.getLandSqFtBySector(s.key()) * landPricePerSqFt;
        return valueOfAreas(landByReliefOf(s));
    }

    /*
     * ZONED GROUND IS ASSESSED AT THE ZONE'S PRICE (0.7.107, batch Z1; Jerus's
     * Z4: "so that some industries can build even tho land is expensive and
     * property tax would kill them"), as FARMLAND_RELIEF assesses the fields
     * at use value: the ground a sector has built on in its zone at the
     * zone's price share of the going price, the rest at the going price.
     * Its books keep the going price (landValueOf()), as the fields' do under
     * the relief: the roll is the tax's, not the sheet's. A new building's
     * ground reads its zone's price while its zone holds the plot
     * (groundPriceFor()), as the investors build there first. With no zones,
     * both are the going price to the bit.
     */

    /** The city's zones, and what each holds of the free ground (LandManager.heldBy()); Game wires both, a bare economy has none. */
    private Zoning zoning;
    private java.util.function.ToDoubleFunction<String> zoneHeld;

    public void setZoning(Zoning zoning, java.util.function.ToDoubleFunction<String> held) {
        this.zoning = zoning;
        this.zoneHeld = held;
    }

    /** A sector's land as the roll values it, before the share the roll carries: its zone's used ground at the zone's price, the rest at the going price. */
    public double assessedLandValueOf(Sector s) {
        Zoning.Zone z = zoning == null ? null : zoning.zone(s.key());
        if (z == null || !(z.usedSqFt() > 0)) return landValueOf(s);
        double all = buildingManager.getLandSqFtBySector(s.key());
        double inZone = Math.min(all, z.usedSqFt());
        // ...in a city with foothill or steep ground the zone's share applies to every class alike (ET3), as LandManager.priceFor() prices a plot.
        if (valuesByRelief()) return all > 0 ? landValueOf(s) * ((all - inZone) + inZone * z.priceShare()) / all : 0;
        return (all - inZone) * landPricePerSqFt + inZone * z.priceShare() * landPricePerSqFt;
    }

    /** What a square foot of ground under one more of these costs its owner and is assessed at: its zone's price while the zone holds its plot, the going price past it - never below nothing. */
    public double groundPriceFor(BuildingsTemplate t) {
        // ...in a city with foothill or steep ground, the price a square foot of the plot would fall on (ET3: LandManager.priceFor() over its size, zone included), the one number buildFor() charges.
        if (valuesByRelief() && plotPrice != null && t != null && t.getLandSqFt() > 0) {
            double byClass = plotPrice.applyAsDouble(t);
            if (byClass >= 0 && Double.isFinite(byClass)) return byClass;
        }
        double going = Math.max(0, landPricePerSqFt);
        if (zoning == null || t == null || !zoning.hasZones()) return going;
        Zoning.Zone z = zoning.zone(t.getSector());
        if (z == null || zoneHeld == null || zoneHeld.applyAsDouble(t.getSector()) < t.getLandSqFt()) return going;
        return going * z.priceShare();
    }

    /** What a city-owned category's land is worth (by the ground it stands on in a city with foothill or steep ground, ET3). */
    public double landValueOf(BuildingType category) {
        if (!valuesByRelief()) return buildingManager.getLandSqFtByCategory(category) * landPricePerSqFt;
        return valueOfAreas(landByReliefOf(category));
    }

    /* ------------------------------ the land by class of ground (ET3, 2026-10-25) ------------------------------

       THE BOOKS VALUE A BUSINESS'S LAND BY THE GROUND IT STANDS ON (spec-earth2-terrain 5.3). LandManager prices
       three classes of ground (flat, foothill, steep: the residual rule, 5.1) and splits the city's one pool of
       built ground by use (BUILDABLE BY SLOPE): works on the steep first, buildings on the flat first. Nothing
       records which sector's plot lies on which class, so a sector's land is attributed PRO RATA: its buildings'
       ground at the city's buildings' mix (flat, foothill), its works' (Game.standsAnywhere()) at the city's works'
       mix (steep, foothill, flat), and (ET4) its runs' - the Freight sector's railway track, the city's highways
       (Game.isRun()) - at the city's runs' mix (flat, foothill, steep: the city's proportions of them). Summed over every sector and the city's own categories the areas by class are the
       split's own (LandClassCheck). Game pushes the class prices and the use with the land's price each month
       (setLandByRelief()) and the use again as the books close (setLandUse()); a city that owns neither foothill nor steep ground, or a bare
       economy that was pushed none, values every square foot at the one price by the OLD EXPRESSION, to the bit. */

    private boolean landFlatOnly = true;
    private double foothillPricePerSqFt, steepPricePerSqFt;
    private LandManager.ReliefUse landUse;
    private java.util.function.Predicate<BuildingsTemplate> worksTest = t -> false;
    private java.util.function.Predicate<BuildingsTemplate> runsTest = t -> false;
    private java.util.function.ToDoubleFunction<BuildingsTemplate> plotPrice;

    /** Wired once by Game: which templates are works (Game.standsAnywhere()) and which are runs (Game.isRun(), ET4), and what a square foot of one more of a template's plot costs where it would fall (LandManager.priceFor() over its size). */
    public void wireLandByRelief(java.util.function.Predicate<BuildingsTemplate> works,
                                 java.util.function.Predicate<BuildingsTemplate> runs,
                                 java.util.function.ToDoubleFunction<BuildingsTemplate> plotPricePerSqFt) {
        this.worksTest = works != null ? works : t -> false;
        this.runsTest = runs != null ? runs : t -> false;
        this.plotPrice = plotPricePerSqFt;
    }

    /**
     * The land office's classes of ground as the books are to read them: whether the city owns only flat ground, what a
     * square foot of foothill and of steep ground sells at (LandManager.getFoothillPricePerSqFt(),
     * getSteepPricePerSqFt(); flat's is getLandPricePerSqFt()), and the ground in use by class (LandManager.reliefUse()).
     */
    public void setLandByRelief(boolean flatOnly, double foothillPrice, double steepPrice, LandManager.ReliefUse use) {
        this.foothillPricePerSqFt = foothillPrice;
        this.steepPricePerSqFt = steepPrice;
        setLandUse(flatOnly, use);
    }

    /** ...the ground alone, the prices as they were pushed: Game reads it again as the month closes, when the month's orders have put up their buildings. */
    public void setLandUse(boolean flatOnly, LandManager.ReliefUse use) {
        this.landFlatOnly = flatOnly;
        this.landUse = use;
    }

    /** Whether the books value land by class: the city owns foothill or steep ground and its use has been pushed. */
    public boolean valuesByRelief() { return landUse != null && !landFlatOnly; }

    /** The price a square foot of one class of ground is valued at: 0 flat (getLandPricePerSqFt()), 1 foothill, 2 steep and very steep. */
    public double priceOfClass(int c) {
        return c == 1 ? foothillPricePerSqFt : c == 2 ? steepPricePerSqFt : landPricePerSqFt;
    }

    /** The class areas {flat, foothill, slope} of `buildings` square feet of buildings' ground, `works` of works' and `runs` of runs' (ET4), pro rata to the city's use of each. A mix with no ground in use puts its ground on flat. */
    private double[] landByRelief(double buildings, double works, double runs) {
        double b = landUse.buildings(), w = landUse.works(), r = landUse.runs();
        // ...each class its own share of the ground (so a class the split leaves empty is empty, not a rounding), a mix with nothing in use all flat.
        double bFlat = b > 0 ? buildings * landUse.buildingsFlat() / b : buildings;
        double bFoot = b > 0 ? buildings * landUse.buildingsFoothill() / b : 0;
        double wFlat = w > 0 ? works * landUse.worksFlat() / w : works;
        double wFoot = w > 0 ? works * landUse.worksFoothill() / w : 0;
        double wSlope = w > 0 ? works * landUse.worksSlope() / w : 0;
        double rFlat = r > 0 ? runs * landUse.runsFlat() / r : runs;
        double rFoot = r > 0 ? runs * landUse.runsFoothill() / r : 0;
        double rSlope = r > 0 ? runs * landUse.runsSlope() / r : 0;
        return new double[] { bFlat + wFlat + rFlat, bFoot + wFoot + rFoot, wSlope + rSlope };
    }

    /** A sector's land, square feet, by the ground it stands on: {flat, foothill, slope} - its buildings' ground at the city's buildings' mix, its works' at the city's works', its runs' (ET4) at the city's runs' (above). Sums to getLandSqFtBySector(). */
    public double[] landByReliefOf(Sector s) {
        double all = buildingManager.getLandSqFtBySector(s.key());
        if (!valuesByRelief()) return new double[] { all, 0, 0 };
        double works = Math.min(all, buildingManager.getWorksLandSqFtBySector(s.key(), worksTest));
        double runs = Math.min(all - works, buildingManager.getWorksLandSqFtBySector(s.key(), runsTest));
        return landByRelief(Math.max(0, all - works - runs), works, runs);
    }

    /** ...and a city-owned category's, the same way. */
    public double[] landByReliefOf(BuildingType category) {
        double all = buildingManager.getLandSqFtByCategory(category);
        if (!valuesByRelief()) return new double[] { all, 0, 0 };
        double works = Math.min(all, buildingManager.getWorksLandSqFtByCategory(category, worksTest));
        double runs = Math.min(all - works, buildingManager.getWorksLandSqFtByCategory(category, runsTest));
        return landByRelief(Math.max(0, all - works - runs), works, runs);
    }

    /** Areas {flat, foothill, slope} at the three class prices. */
    private double valueOfAreas(double[] a) {
        return a[0] * landPricePerSqFt + a[1] * foothillPricePerSqFt + a[2] * steepPricePerSqFt;
    }

    /* ===================================================================
       HOUSING - what the landlords need from the family model and the land office
       =================================================================== */

    private double householdCount;
    private double marginalHousingCost;
    private double occupiedHomes;
    private double studioSeekers, familySeekers, studioSeekerHeads, familySeekerHeads;

    public void setHouseholdCount(double count)       { this.householdCount = count; }
    public void setMarginalHousingCost(double perCap) { this.marginalHousingCost = perCap; }
    public double getMarginalHousingCost()            { return marginalHousingCost; }
    public void setOccupiedHomes(double occupied)     { this.occupiedHomes = occupied; }
    public void setHousingSeekers(double studio, double family, double studioHeads, double familyHeads) {
        this.studioSeekers = Math.max(0, studio);
        this.familySeekers = Math.max(0, family);
        this.studioSeekerHeads = Math.max(0, studioHeads);
        this.familySeekerHeads = Math.max(0, familyHeads);
    }
    public double getStudioSeekers() { return studioSeekers; }
    public double getFamilySeekers() { return familySeekers; }

    /**
     * Hands the landlords and the shops what the month looks like: how many
     * people there are, how many doors, who is chasing them and what a new
     * home costs. SET here; the rent WALKS at the bottom of the month, in
     * the sector's own endOfMonth() - setting state is not advancing it.
     */
    public void updateHousing() {
        var re = sectors.realEstate();
        re.setPopulation(population);
        re.setHousehold(households);
        re.setHomes(buildingManager.getTotalHomes());
        re.setOccupiedHomes(occupiedHomes);
        re.setHouseholdCount(householdCount);
        re.setMarginalHousingCost(marginalHousingCost);
        repriceHousingCosts();

        long[] bySize = buildingManager.homesBySize();
        long studioDoors = 0, familyDoors = 0;
        for (int size = 1; size < bySize.length; size++) {
            if (size <= FamilyModel.STUDIO_MAX_SIZE) studioDoors += bySize[size];
            else                                     familyDoors += bySize[size];
        }
        re.setSegments(studioDoors, familyDoors, studioSeekers, familySeekers,
                studioSeekerHeads, familySeekerHeads);

        sectors.retail().setPopulation(population);
    }

    /**
     * What one of these has to earn a month before it is worth putting up.
     *
     * ZERO PROFIT, PLUS A MARGIN. Jerus: "theyll rent at zero profit, but
     * they wont build more if new rent is zero profit." Maintenance on the
     * structure, property tax on the whole asset with its plot, and then a
     * margin. NO INTEREST IN THIS NUMBER: whether the building pays is this
     * question; whether the company can carry the loan is the lender's -
     * servicesItsOwnDebt()'s for a loan, and for a landlord's mortgage since
     * 0.7.11 the debt coverage on housingCarry() - and asking it twice
     * answered no both times.
     *
     * THE TENANT'S WHOLE COST OF THE HOME (PW8, the orchestrator's call on
     * the young city's lag, 2026-12-08). The margin is struck on the carry
     * and the home's power (housingCarryParts().power(), its draw at the
     * homes' tariff), and a new block clears it on its rent and the power
     * bill its tenants pay the utility together (housingTenantsBill(),
     * HousingMarket.Forecast.take()). A developer underwrites on what a
     * tenant can pay to live there, gross of utilities: HUD's Fair Market
     * Rents are gross rents, the shelter rent plus every tenant-paid utility
     * but the telephone, television and internet (huduser.gov, the FMR
     * overview), and a tax-credit home's rent limit is a gross rent with
     * the utility allowance in it, the landlord's rent the limit less what
     * the tenant pays the utility (26 U.S.C. 42(g)(2)(B)(ii), 26 CFR
     * 1.42-10). The rent floor and the lender's net operating income stay
     * without the power: those are the landlord's own costs. WHY: PW8 took
     * the power out of the carry when the tenant began to pay it, and with
     * it out of the hurdle, so a block cleared on its rent alone what it had
     * cleared on its rent and its power. Real Estate built the young city
     * ahead of its people: home capacity 1.43x main's at month 240, and
     * 29-35% of its homes empty in months 240-360 against main's 16-21%
     * (the lag's trace, 8 seeds, PW8-notes 10).
     */
    public double housingBuildHurdle(BuildingsTemplate t) {
        if (!tenantsWholeCost) return housingCarry(t) * (1 + ham.citybuildersim.sectors.RealEstate.BUILD_MARGIN);
        CarryParts p = housingCarryParts(t);
        return (p.total() + p.power()) * (1 + ham.citybuildersim.sectors.RealEstate.BUILD_MARGIN);
    }

    /**
     * What the tenants of one of these, every door let, pay the utility a month for its power: the carry's power part at the share of
     * the homes the grid lights (the lamp-lit share's power is Real Estate's own, setElectricityConsumption()). What a new
     * block's rent is cleared with against housingBuildHurdle(); 0 while a check or a probe holds the old hurdle (tenantsWholeCost).
     */
    public double housingTenantsBill(BuildingsTemplate t) {
        return tenantsWholeCost ? housingCarryParts(t).power() * homesElectrifiedShare() : 0;
    }

    /**
     * What a door's tenant pays the utility a month for a kW of its home's draw, the year's mean month at the homes' tariff and the
     * share the grid lights: housingTenantsBill() a kW, for the doors a forecast lets (HousingMarket.Forecast.take()). 0 while a check
     * or a probe holds the old hurdle.
     */
    public double homesBillPerKw() {
        return tenantsWholeCost ? homesTariff.getAsDouble() * PowerDispatch.MONTH_HOURS * homesElectrifiedShare() : 0;
    }

    /**
     * WHAT ONE OF THESE COSTS TO HOLD A MONTH, before any interest: its
     * maintenance, RealEstate.MAINTENANCE_PER_YEAR on the structure, and its
     * property tax, the property rate on the structure and its plot. The
     * carry housingBuildHurdle() puts a margin on, and the one a mortgage
     * lender takes off the rent to find the building's net operating income
     * (Game.consider(), 0.7.11) - one piece of arithmetic for both.
     */
    public double housingCarry(BuildingsTemplate t) {
        return housingCarryParts(t).total();
    }

    /**
     * housingCarry()'s five parts (HO1), so that what an owner reimburses Real Estate at cost - the repairs, the staff, the power and the
     * water - and what it pays the treasury itself, the property tax, can be told apart. total() adds them in the order housingCarry() always
     * did, less the power: the tenant pays its own power since PW8 (HomePower), so it is no part of what a home costs to hold, and power()
     * stays for the readers of the draw (the heat the lender counts), at the homes' tariff (RateCase), what the home is billed at.
     */
    public record CarryParts(double repairs, double tax, double payroll, double power, double water) {
        public double total() { return repairs + tax + payroll + water; }
    }

    /** housingCarry()'s parts for one template: all nothing for a null one, a bare economy, or a template with no value. */
    public CarryParts housingCarryParts(BuildingsTemplate t) {
        if (t == null || buildingManager == null) return new CarryParts(0, 0, 0, 0, 0);
        double materials = t.getConstructionMaterials() * Math.max(0, buildingManager.getConstructionMaterialPrice());
        double structure = housingStructureValue(t);
        // ...its plot at its zone's price while the landlords' zone holds it (0.7.107, groundPriceFor()).
        double land = housingLandValue(t);
        double full = structure + land;
        if (full <= 0) return new CarryParts(0, 0, 0, 0, 0);
        double monthlyPropertyRate = taxPolicy.effectiveMonthlyPropertyRate(sectors.realEstate());
        // The repairs as the builders bill them (0.7.19): the labour at
        // today's wages and the tax a landlord cannot claim back - see
        // maintenanceBillFor(). The property tax on the roll's value, which
        // is the structure's book value (BuildingManager) and its plot.
        double repairBase = ownersRepairCost(t, sectors.realEstate().key(),
                buildingManager.nonMaterialCost(t) + materials);
        double payroll=0;
        for(JobType job:JobType.values())if(job.ordinal()<wageRates.length)payroll+=t.averageJobs(job)*wageRates[job.ordinal()];
        return new CarryParts(repairBase * ham.citybuildersim.sectors.RealEstate.MAINTENANCE_PER_YEAR / 12,
                full * monthlyPropertyRate, payroll,
                // ...the power at the homes' tariff a kW of the year's mean (PW8): what the home pays the utility, the heat its lender counts,
                // on the draw the year lets it (RealEstate.drawScale(), 1 but in a city founded the 1900 way before December 2000).
                t.getElectricityConsumption() * sectors.realEstate().drawScale(t) * homesTariff.getAsDouble() * PowerDispatch.MONTH_HOURS,
                t.getWaterConsumption()*getPricePerWaterUnit());
    }

    /**
     * A landlord's home's structure at its market value (RES3c, the orchestrator's call on REV-RES3z's block, 2026-11-25): its cash cost
     * with every material at the market's price, the base housingCarry() strikes the repairs and the property tax on, and with
     * housingLandValue() the base a landlord's gross yield is struck on (HousingMarket.quote()). WHY: the class asks were struck on the
     * door, which charges only the materials beyond the builders' yard, so a 1900 city's dated Low-Rise block, whose 141 materials the
     * yard held, asked a yield on 141 and paid a carry struck on about 233: rent 1.088 a month against carry 1.176, and the lender read
     * a negative rent (CreditCrunchCheck section 4). A gross yield is on what the property is worth, the base its repairs and tax are on.
     */
    public double housingStructureValue(BuildingsTemplate t) {
        if (t == null || buildingManager == null) return 0;
        return t.getCashCost() + t.getConstructionMaterials() * Math.max(0, buildingManager.getConstructionMaterialPrice());
    }

    /** ...and its plot at its zone's price while the landlords' zone holds it (0.7.107, groundPriceFor()). */
    public double housingLandValue(BuildingsTemplate t) {
        if (t == null || buildingManager == null) return 0;
        return t.getLandSqFt() * groundPriceFor(t);
    }

    /** The cheapest way to house one more person, land included, per segment. */
    public void repriceHousingCosts() {
        var re = sectors.realEstate();
        double materialPrice = Math.max(0, buildingManager.getConstructionMaterialPrice());
        double bestFull = 0, bestStructure = 0, bestLand = 0, bestStudio = 0, bestFamily = 0;
        for (BuildingsTemplate t : buildingManager.getTemplates()) {
            if (t == null || !re.key().equals(t.getSector()) || t.getCapacity() <= 0) continue;
            // ...at what the landlord pays the builders for it (0.7.19), less
            // the rebate on a new rental home (THE REBATES ON A NEW HOME).
            double structure = ownersBuildCost(t, re.key(),
                    buildingManager.nonMaterialCost(t) + t.getConstructionMaterials() * materialPrice) / t.getCapacity();
            double land = t.getLandSqFt() * groundPriceFor(t) / t.getCapacity();
            double full = structure + land;
            if (full <= 0) continue;
            if (bestFull <= 0 || full < bestFull) {
                bestFull = full; bestStructure = structure; bestLand = land;
            }
            if (t.homeSize() <= FamilyModel.STUDIO_MAX_SIZE) {
                if (bestStudio <= 0 || full < bestStudio) bestStudio = full;
            } else {
                if (bestFamily <= 0 || full < bestFamily) bestFamily = full;
            }
        }
        re.setHousingCosts(bestStructure, bestLand);
        re.setSegmentHousingCosts(bestStudio, bestFamily);
        re.setOwnedHousingCapacity(buildingManager.getHousingInventory().ownedCapacity(HousingInventory.Owner.REAL_ESTATE, true));
        // HO1: ...and the places the others hold of what it operates, for its rent floor (RealEstate.rentBreakEven()).
        double heldElsewhere = 0;
        for (HousingInventory.Owner o : HousingInventory.Owner.values())
            if (o != HousingInventory.Owner.REAL_ESTATE) heldElsewhere += buildingManager.getHousingInventory().ownedCapacity(o, true);
        re.setHeldElsewhereCapacity(heldElsewhere);
    }

    /* ===================================================================
       CASH BY NAME - the seam almost everything routes through
       =================================================================== */

    public double getSectorCash(String key) {
        Sector s = sectors.byKey(key);
        return s == null ? 0 : s.getCash();
    }

    public void setSectorCash(String key, double cash) {
        Sector s = sectors.byKey(key);
        if (s != null) s.setCash(cash);
    }

    /* ===================================================================
       THE MONTH, AT THE TOP
       =================================================================== */

    /**
     * Prices this month's business credit and hands every sector its
     * interest bill BEFORE the statements run, so the figures they bank are
     * net of it.
     *
     * @param primeRate the bank's prime this month (Bank.prime(), 0.7.7) -
     *                  every sector's own spread sits on it; the city's
     *                  rate until 0.7.7
     */
    public void updateBusinessCredit(double primeRate) {
        updateBusinessCredit(primeRate, businessDebtManager.getInsuredMortgageRate());
    }

    /**
     * ...and the insured mortgage's rate beside prime (0.7.11,
     * Bank.insuredMortgageRate()): what a landlord's new mortgage is written
     * at and a term that ends renews at.
     */
    public void updateBusinessCredit(double primeRate, double insuredMortgageRate) {
        businessDebtManager.setInsuredMortgageRate(insuredMortgageRate);
        businessDebtManager.setPrimeRate(primeRate);
        /*
         * THE LENDER READS THE SHEETS VALUED THIS MONTH (0.7.12 round 8; Jerus,
         * "Fix it in round 8"). They were valued at the END of this call, after
         * the refresh, so all month the lender read them as the last
         * insolvency check had left them: last month's land price and
         * materials, and none of the plant handed over since - the building a
         * sector bought after that check, a site the player laid between
         * months. Round 4 valued them first only in a city's first month
         * (Real Estate, Retail and Industry had defaulted in the first month
         * of HealthCheck's city for want of a sheet). Round 7 found the same
         * thing every month: a sector whose first plant arrived between months
         * read as owning nothing at its first settle and defaulted on its
         * first bill - RailCheck's railway $930, RestaurantsCheck's kitchens
         * $8.70 - and a sector that had just borrowed for a building was read
         * at the ceiling with the loan and without the building. So the
         * sheets are valued first, every month, the way the insolvency check
         * values them (settleInsolvency()), and the lender, its prices, its
         * ceiling and its default point read them. The push that closed this
         * call went with it: nothing below moves what it values.
         */
        pushBalanceSheetInputs();
        refreshCreditAssets();
        businessDebtManager.updateRates();
        for (Sector s : sectors.all()) {
            s.setInterestExpense(businessDebtManager.getMonthlyInterest(s.key()));
            // ...and the same bill by instrument, for the statements (0.7.74, R1): read, never acted on.
            interestByKind.put(s.key(), businessDebtManager.interestByKind(s.key()));
        }
    }

    /**
     * Tells the credit manager what each sector is worth right now - its
     * own sheet plus what it holds abroad, which a lender that ignored
     * would call a rich sector broke. And since 0.7.44 net of what it owes
     * its suppliers, with what its buyers owe it: the lender reads each side
     * of the grocers' trade credit as if it were not there, so cash a
     * supplier is still owed is not lent against twice (SupplierCredit).
     */
    public void refreshCreditAssets() {
        for (Sector s : sectors.all()) {
            BalanceSheet sheet = s.getBalanceSheet();
            businessDebtManager.setAssets(s.key(),
                    sheet.getTotalAssets() - sheet.getTradePayables() + getForeignAssets(s.key())
                            + getBondAssets(s.key()));
            businessDebtManager.setCash(s.key(), s.getCash());
            businessDebtManager.setRetirementRecovery(s.key(), s.retirementRecovery());
        }
    }

    /** Book values and outstanding debt, refreshed onto each set of books. Buildings finished AND on site. */
    public void pushBalanceSheetInputs() {
        for (Sector s : sectors.all()) {
            // ...Real Estate's less the homes it has sold (HO1; homesHeldElsewhere()): none, for every other sector and while no home is.
            Held held = heldOf(s);
            double land = landValueOf(s);
            double buildings = buildingManager.getBuildingsValueBySector(s.key());
            if (held != null) {
                land -= heldLandValue(s, held.sqFt(), false);
                buildings -= held.book();
            }
            s.setBalanceSheetInputs(land, buildings, businessDebtManager.getPrincipal(s.key()));
            // ...and the same debt by kind and by when it falls due, for the statements (0.7.74, R2).
            debtByKind.put(s.key(), businessDebtManager.debtByKind(s.key(), creditMonth));
            // ...what had moved it so far, and what its land and buildings were priced at (0.7.75, R7 and R6).
            debtMovedAtSheet.put(s.key(), businessDebtManager.debtMovedByKind(s.key()));
            valuedAt.put(s.key(), new double[] { buildingManager.getLandSqFtBySector(s.key()) - (held == null ? 0 : held.sqFt()), landPricePerSqFt,
                    buildingManager.getBuildingMaterialsBySector(s.key()) - (held == null ? 0 : held.materials()), buildingManager.getConstructionMaterialPrice() });
            // ...and, in a city with foothill or steep ground, the same land by class and the three prices it was valued at (ET3).
            if (valuesByRelief()) {
                double[] a = landByReliefOf(s);
                // ...the homes sold taken off the classes pro rata, as heldLandValue() takes them off the value.
                double all = held == null ? 0 : buildingManager.getLandSqFtBySector(s.key());
                if (all > 0) for (int c = 0; c < a.length; c++) a[c] *= Math.max(0, 1 - held.sqFt() / all);
                valuedByClass.put(s.key(), new double[] { a[0], a[1], a[2], landPricePerSqFt, foothillPricePerSqFt, steepPricePerSqFt });
            } else {
                valuedByClass.remove(s.key());
            }
        }
    }

    /* ------------------- the statements' splits (0.7.74, R1 and R2) -------------------

       What the Sectors screen's formal statements split the interest line
       and the debt line into, read where the lines themselves are set: the
       interest bill by instrument where updateBusinessCredit() hands each
       sector its bill, and the debt by kind and when it falls due where
       pushBalanceSheetInputs() sets the sheet's - so each adds up to the
       figure it splits, frozen as the month's books will read it (the
       nameOtherRevenue lesson: a live read describes the next month).
       SectorBooks copies them as it takes the month - since 0.7.102 off the
       push Game.recordMonth() makes at the month's close (A16, F-S1-2), so
       the debt and its split are what it owes as the month closes, not as the
       insolvency settle left it before the month's building loans. Nothing
       reads them back and they are not saved. */

    private final Map<String, double[]> interestByKind = new LinkedHashMap<>();
    private final Map<String, double[][]> debtByKind = new LinkedHashMap<>();

    /** The month of the last credit settle, which the bonds' maturities are read against (settleBusinessCredit()). */
    private int creditMonth;

    /** One sector's interest bill this month by kind (BusinessDebtManager.DEBT_KINDS), or null before one was handed. */
    public double[] getInterestByKind(String key) { return interestByKind.get(key); }

    /** One sector's debt by kind as its sheet was last pushed - {owed, within a year, within five} and since 0.7.75 its rate and when the last of it falls due (BusinessDebtManager.OWED to RUNS_TO) - or null before one was. */
    public double[][] getDebtByKind(String key) { return debtByKind.get(key); }

    /*
     * ...AND, SINCE 0.7.75, WHAT HAD MOVED IT AND WHAT THE SHEET WAS PRICED AT
     * (the sector statements' R7 and R6), read at the same push: the running
     * totals of its principal borrowed, repaid and written off by kind
     * (BusinessDebtManager.debtMovedByKind()), which the books difference a
     * month apart for the debt schedule's roll-forward - from sheet to sheet;
     * and its land's square feet and price a square foot, and the materials
     * in its buildings and their price - the two products the sheet's land
     * and the materials part of its buildings are - for the equity
     * statement's revaluation. Read, never acted on; not saved.
     */
    private final Map<String, double[][]> debtMovedAtSheet = new LinkedHashMap<>();
    private final Map<String, double[]> valuedAt = new LinkedHashMap<>();
    private final Map<String, double[]> valuedByClass = new LinkedHashMap<>();

    /** What had moved one sector's debt so far when its sheet was last pushed (R7): {borrowed, repaid, written off} by kind, or null before one was. */
    public double[][] getDebtMovedAtSheet(String key) { return debtMovedAtSheet.get(key); }

    /** ...and its land and buildings as the sheet priced them (R6): {land, sq ft; its price a sq ft; the materials in its buildings, units; their price a unit}, or null. */
    public double[] getValuedAt(String key) { return valuedAt.get(key); }

    /** ...and, where the city has foothill or steep ground (ET3), the same land by class as the sheet valued it: {flat, foothill, slope square feet; flat, foothill, slope price a square foot}, or null. Its products add to the sheet's land. */
    public double[] getValuedByClass(String key) { return valuedByClass.get(key); }

    /* ------------------------------ property tax ------------------------------ */

    private double totalPropertyTax;
    private final Map<String, Double> propertyTaxBySector = new LinkedHashMap<>();

    /**
     * Land at today's price plus FINISHED buildings at replacement cost. Sites
     * are not assessed.
     *
     * THE LAND HALF IS SCALED BY WHAT THE ROLL ACTUALLY CARRIES (2026-09-13),
     * which is one for every sector but the fields. A farm's ground is worth
     * what a developer would pay for it and grows what a farmer can grow on it,
     * and taxing the first drives out the second long before the city reaches
     * the fence - so the player has a dial. See TaxPolicy.assessedLandShare.
     */
    public double getAssessedValue(Sector s) {
        // ...and its zone's ground at the zone's price since 0.7.107 (Z4; assessedLandValueOf()).
        // ...less the homes Real Estate has sold, which their owners are taxed on (HO1; homesHeldElsewhere()).
        return assessedLandValueOf(s) * taxPolicy.assessedLandShare(s.key())
                + buildingManager.getBookValueBySector(s.key()) - heldRoll(s, taxPolicy);
    }

    /** The same for a city-owned category, which the city does not tax but a screen may want to show. */
    public double getAssessedValue(BuildingType category) {
        return landValueOf(category) + buildingManager.getBookValueByCategory(category);
    }

    /** One month's property tax on a sector, at its own rate. */
    public double getPropertyTaxFor(Sector s) {
        return taxPolicy.propertyTaxOn(getAssessedValue(s), s.key());
    }

    /**
     * Hands each sector its property tax bill for the month. Runs with the
     * interest bill, before the statements, for the same reason: what a
     * sector banks has to already be net of what it owes.
     */
    public void chargePropertyTax() {
        totalPropertyTax = 0;
        propertyTaxBySector.clear();
        for (Sector s : sectors.all()) {
            double bill = getPropertyTaxFor(s);
            s.setPropertyTaxExpense(bill);
            propertyTaxBySector.put(s.key(), bill);
            totalPropertyTax += bill;
        }
    }

    public double getTotalPropertyTax()            { return totalPropertyTax; }
    public void setTotalPropertyTax(double value)  { this.totalPropertyTax = value; }
    public double getPropertyTaxCharged(String key){ return propertyTaxBySector.getOrDefault(key, 0.0); }

    /* ------------------- THE HOMES REAL ESTATE NO LONGER OWNS (HO1) -------------------

       Real Estate is the OPERATOR of every residential building - it places the repairs, pays the staff and the utilities, and
       an owner reimburses it at cost (housingCarryParts()) - but it stops OWNING what it sells to households. Its books and
       its property tax roll are the OWNED homes' only: setHomesHeldElsewhere() says, template by template, what share of the
       finished homes' whole capital, structure and land, is somebody else's, and the three readers of what Real Estate owns
       take that share off through the one pair of helpers below - heldOf() and heldLandValue().

       READ THROUGH THEM: getAssessedValue(Sector) and so getPropertyTaxFor() and chargePropertyTax(), propertyTaxUnder() (the
       policy preview's roll), and pushBalanceSheetInputs() - the sheet's land and buildings, the equity statement's valuedAt()
       and valuedByClass(), and so the assets the lender and the bank read of the sector (updateBusinessCredit() pushes
       sheet.getTotalAssets()). LEFT ALONE: housingCarry() and what a new home must earn (a building's own cost to hold, whoever
       holds it); the physical readers BuildingManager.getBookValueBySector()/getBuildingsValueBySector()/getLandSqFtBySector()
       (the stock as it stands, for the zone's built ground, the builders' counts and a buy-out's share); and Game.retire()'s
       empty-borrower test. With no provider, or one that answers nothing, every figure is the old expression to the bit. */

    private java.util.function.ToDoubleFunction<BuildingsTemplate> homesHeldElsewhere;

    /**
     * Wires the share of each residential template's finished homes that Real Estate no longer owns, 0 to 1 of their whole
     * capital (null: none). Game wires it once when it builds the world, a live read of the housing inventory. Nothing is pushed here:
     * the sheets read it at their next push, the roll at the next bill. (It is no longer the switch that stops Real Estate retiring a home
     * for money: that is the law of the city now, mayRetireForMoney() and RealEstate.mayRetire().)
     */
    public void setHomesHeldElsewhere(java.util.function.ToDoubleFunction<BuildingsTemplate> share) {
        this.homesHeldElsewhere = share;
    }

    /** Whether a building of this template may be retired for money: never a home, held with its carrying bills (HO1; the one test Game.retire() and Real Estate's rules ask). */
    public boolean mayRetireForMoney(BuildingsTemplate t) {
        return t == null || t.getHousingRecipe() == null;
    }

    /** What Real Estate no longer owns, summed over its residential templates: their book value (finished, at today's materials), the materials in it and its ground. */
    private record Held(double book, double materials, double sqFt) { }

    /** The share x finished homes of every residential template Real Estate has sold, or null when it has sold none (or this is not Real Estate). */
    private Held heldOf(Sector s) {
        if (homesHeldElsewhere == null || buildingManager == null || !sectors.realEstate().key().equals(s.key())) return null;
        double price = buildingManager.getConstructionMaterialPrice();
        double book = 0, materials = 0, sqFt = 0;
        for (BuildingsStacks stack : buildingManager.getSectorStacks(s.key())) {
            BuildingsTemplate t = stack.getBuilding();
            if (t.getHousingRecipe() == null) continue;
            double x = homesHeldElsewhere.applyAsDouble(t);
            if (!(x > 0)) continue;
            x = Math.min(1, x);
            book += x * stack.getQuantity() * (t.getCashCost() + t.getConstructionMaterials() * price);
            materials += x * stack.getQuantity() * (double) t.getConstructionMaterials();
            sqFt += x * stack.getQuantity() * t.getLandSqFt();
        }
        return book > 0 || sqFt > 0 ? new Held(book, materials, sqFt) : null;
    }

    /** What that ground is worth of the sector's land: at the books' price, or as the roll values it (assessedLandValueOf(), before the share the roll carries) - pro rata over all of its ground. */
    private double heldLandValue(Sector s, double heldSqFt, boolean asTheRollValuesIt) {
        double all = buildingManager.getLandSqFtBySector(s.key());
        if (!(heldSqFt > 0) || !(all > 0)) return 0;
        if (!asTheRollValuesIt && !valuesByRelief()) return heldSqFt * landPricePerSqFt;
        return (asTheRollValuesIt ? assessedLandValueOf(s) : landValueOf(s)) * Math.min(1, heldSqFt / all);
    }

    /** What the roll loses of one sector under a policy: the homes' book value and their ground at the roll's value, on that policy's share of the land. Nothing for any sector but Real Estate. */
    private double heldRoll(Sector s, TaxPolicy p) {
        Held held = heldOf(s);
        return held == null ? 0 : held.book() + heldLandValue(s, held.sqFt(), true) * p.assessedLandShare(s.key());
    }

    /** The structure and land of the homes Real Estate has sold, as its books value them: what has left its balance sheet. Nothing while none are. */
    public double homesHeldElsewhereValue() {
        Sector re = sectors.realEstate();
        Held held = heldOf(re);
        return held == null ? 0 : held.book() + heldLandValue(re, held.sqFt(), false);
    }

    /** One month's property tax on those homes at Real Estate's own rate: what it no longer pays, and the owners will pay the treasury themselves. */
    public double propertyTaxOnHomesHeldElsewhere() { return propertyTaxOnHomesHeldElsewhere(taxPolicy); }

    /** What their owners are assessed on for it: the roll that is not Real Estate's. */
    public double assessedHomesHeldElsewhere() { return heldRoll(sectors.realEstate(), taxPolicy); }

    /** ...and under a policy: the owners' line of the preview (PolicyPreview.taxTake()), as propertyTaxUnder() is each sector's. */
    public double propertyTaxOnHomesHeldElsewhere(TaxPolicy p) {
        Sector re = sectors.realEstate();
        return p.propertyTaxOn(heldRoll(re, p), re.key());
    }

    /**
     * Pays principal off a sector's mortgages from its own till (HO1): what BusinessDebtManager.prepayMortgages() pays, taken out of
     * the sector's cash as a scheduled principal is, and handed to the bank at the month's settle with the rest of what was repaid
     * (getRepaidThisMonth()). The caller holds the cash: a till is not capped here. Returns what was paid.
     */
    public double prepayMortgagesFromCash(String sector, double amount) {
        double paid = businessDebtManager.prepayMortgages(sector, amount);
        if (paid > 0) setSectorCash(sector, getSectorCash(sector) - paid);
        return paid;
    }

    /* ------------------------------ maintenance ------------------------------ */

    /**
     * EVERY BUILDING IN THE CITY, BILLED FOR STANDING THERE. Jerus: "all
     * buildings need maintenance, and make sure they get billed." A real
     * order with the builders - money, materials and points - priced in the
     * building's own inputs at today's material price, one percent a year of
     * what it cost to put up - since 0.7.103 each road kind at its own share
     * (BuildingsTemplate.repairsPerYear()). The sectors bear their own; the
     * city bears the buildings nobody else owns; the bank bears its branches.
     */
    private static final BuildingType[] CITY_MAINTAINED = {
        BuildingType.ELECTRICITY, BuildingType.WATER, BuildingType.INFRASTRUCTURE,
        BuildingType.HEALTHCARE,  BuildingType.EDUCATION, BuildingType.SAFETY,
        // ...and the city's sea terminals (0.7.86, batch O9): nothing with none standing.
        BuildingType.PORTS
    };

    private double maintenanceBillTotal;
    private double maintenanceMaterialsTotal;
    private double maintenancePointsTotal;
    private double cityMaintenanceBill;
    private double bankMaintenanceBill;
    private final Map<String, Double> maintenanceBySector = new LinkedHashMap<>();

    private static final double MAINTENANCE_RATE = ham.citybuildersim.sectors.RealEstate.MAINTENANCE_PER_YEAR / 12;

    /*
     * THE REPAIR BILL KEEPS UP TOO (0.7.19; Game, THE BUILDERS' PRICE). Its
     * non-material part is the buildings' cash cost with its labour at
     * today's builders' wages (BuildingManager.nonMaterialCost()) - it was
     * the founding cash cost, and in Jerus's city the $119.5M a month of it
     * was 13.5 times short of the crews' wages by month 1793 - and the bill
     * carries the sales tax the builders remit on it (withBuildersTax()). A
     * business that makes taxable supplies claims that tax back, as an input
     * (settleSalesTax()); the city, the bank and the landlords bear it - the
     * landlords' rebates are on new homes, not on repairs to them (see THE
     * REBATES ON A NEW HOME, AND THE CITY'S).
     */

    /*
     * EACH ROAD KIND ITS OWN SHARE (0.7.103, batch P4; Jerus's A11): a
     * building with a repairs share of its own (BuildingsTemplate
     * .repairsPerYear(), the three roads) is charged at it; every other at
     * MAINTENANCE_RATE, summed first and charged once as before, so a figure
     * with no road in it is what it was to the bit (repaired()).
     */

    /*
     * GRAVEL'S REPAIRS RISE WITH ITS TRAFFIC (FR7 2.2, Jerus's star 5,
     * 2026-10-18): a Gravel Road is charged at the share of
     * BuildingsTemplate.gravelRepairsAt() at the streets' utilisation as it
     * stands (InfrastructureManager.getUtilisation(), read live through the
     * supplier Game hands over when it is made). READ LIVE, NOT TOLD AT THE
     * CHARGE: the slice told it at Game.chargeBuildingMaintenance() and kept
     * it, so every repair bill read before the charge (the auto-builder's
     * budget, the builders' materials) read last month's street in a city
     * played on and none in one loaded - AutoBuildCheck 4's saved city
     * ordered differently from its twin at its 604th month (the review).
     * Quiet streets, or no supplier, charge the flat share exactly as before.
     */
    private java.util.function.DoubleSupplier streetUtilisation = () -> 0;

    /** Where the streets' utilisation the road repairs are charged at is read from (FR7 2.2): Game's InfrastructureManager, live. */
    public void setStreetUtilisation(java.util.function.DoubleSupplier utilisation) {
        streetUtilisation = utilisation == null ? () -> 0 : utilisation;
    }

    /** The streets' utilisation as the repairs read it: 0 when it is not a number. */
    private double streetUtilisation() {
        double u = streetUtilisation.getAsDouble();
        return Double.isFinite(u) ? Math.max(0, u) : 0;
    }

    /** A month's repairs of `cost` over the buildings `total` sums: the house rate on those without a share of their own, and each with one at its own over twelve. */
    private double repaired(java.util.function.ToDoubleFunction<java.util.function.ToDoubleFunction<BuildingsTemplate>> total,
                            java.util.function.ToDoubleFunction<BuildingsTemplate> cost) {
        double house = total.applyAsDouble(t -> t.hasOwnRepairs() ? 0 : cost.applyAsDouble(t)) * MAINTENANCE_RATE;
        double own = total.applyAsDouble(t -> t.hasOwnRepairs()
                ? cost.applyAsDouble(t) * t.repairsPerYearAt(streetUtilisation()) / 12 : 0);
        return house + own;
    }

    /** The month's repair bill for one sector, in money - materials priced in, and the builders' sales tax. */
    public double maintenanceBillFor(Sector s, double materialPrice) {
        double cash = repaired(f -> buildingManager.totalBySector(s.key(), f), buildingManager::nonMaterialCost);
        double mats = repaired(f -> buildingManager.totalBySector(s.key(), f), BuildingsTemplate::getConstructionMaterials);
        double bill = withBuildersTax(cash + mats * Math.max(0, materialPrice));
        return Double.isFinite(bill) && bill > 0 ? bill : 0;
    }

    /** The same for a city-owned category - since 0.7.103 each road kind at its own share. */
    public double maintenanceBillFor(BuildingType category, double materialPrice) {
        double cash = repaired(f -> buildingManager.getTotalByCategoryDouble(category, f),
                t -> t.isOwnedBySector() ? 0 : buildingManager.nonMaterialCost(t));
        double mats = repaired(f -> buildingManager.getTotalByCategoryDouble(category, f),
                t -> t.isOwnedBySector() ? 0 : t.getConstructionMaterials());
        double bill = withBuildersTax(cash + mats * Math.max(0, materialPrice));
        return Double.isFinite(bill) && bill > 0 ? bill : 0;
    }

    /** The month's repair bill for the city's roads and transit lines (BuildingType.INFRASTRUCTURE) at today's material price: the roads' upkeep, the first line of Infrastructure's books (UX9). */
    public double getRoadUpkeep() {
        return maintenanceBillFor(BuildingType.INFRASTRUCTURE, Math.max(0, buildingManager.getConstructionMaterialPrice()));
    }

    /** ...and for the city's sea terminals (BuildingType.PORTS): the ports' upkeep, which their dues (getPortDues()) come back against (UX9). */
    public double getPortUpkeep() {
        return maintenanceBillFor(BuildingType.PORTS, Math.max(0, buildingManager.getConstructionMaterialPrice()));
    }

    /**
     * What the city's roads, transit and ports leave it in a month (UX9): the fares and the port dues, less the roads' upkeep, the
     * transit bill and the ports' upkeep. Negative while they cost more than they bring in, as they do in most cities; the last line of
     * Infrastructure's books.
     */
    public double getInfrastructureNet() {
        return transitFares + getPortDues() - getRoadUpkeep() - transitBill - getPortUpkeep();
    }

    /* ------------------------ the builders' sales tax ------------------------ */

    /** What the builders charge their sales tax at. */
    public double buildersSalesRate() {
        return Math.max(0, Math.min(TaxPolicy.MAX_INCOME_TAX, taxPolicy.effectiveSalesRate(sectors.construction())));
    }

    /**
     * A price before the builders' sales tax, with it passed on (0.7.19): the
     * builders remit their rate on what they bill, so what they bill for a
     * price p that is theirs to keep is p / (1 - rate). See Game, THE
     * BUILDERS' PRICE.
     */
    public double withBuildersTax(double beforeTax) {
        return beforeTax / (1 - buildersSalesRate());
    }

    /**
     * What Real Estate bills owners for its own people's work on their homes (HO1): a taxable service at cost, so the bill is the pay with the
     * sector's sales tax passed on, as withBuildersTax() passes the builders', and what it keeps after remitting the tax is the pay.
     */
    public double managementBill(double payroll) {
        return payroll / (1 - Math.max(0, Math.min(TaxPolicy.MAX_INCOME_TAX, taxPolicy.effectiveSalesRate(sectors.realEstate()))));
    }

    /**
     * WHETHER AN OWNER CLAIMS THE TAX ON ITS BUILDINGS BACK (0.7.19). Jerus:
     * "Businesses claim it back: input tax credits on buildings and repairs
     * for businesses; the city and households bear the tax." The GST/HST
     * rule: a registrant claims an input tax credit for the tax paid on
     * capital real property it uses primarily in its commercial activities
     * (CRA, Guide RC4022, "Claiming ITCs for capital real property"; Excise
     * Tax Act s. 169(1)), and a "commercial activity" excludes the making of
     * exempt supplies (ETA s. 123(1)), so property used to make them earns
     * no credit. Repairs are an input, credited the same way. Here: a sector that makes a taxable
     * good claims; the landlords, whose residential rent is an exempt supply
     * (Good.taxExempt(); ETA Schedule V, Part I), do not; nor the bank's
     * branch, which retail pays for but the bank uses to supply financial
     * services, exempt too (ETA Schedule V, Part VII); nor the city. (The
     * landlords' rebates on a new home, since the revision, are not a
     * credit and are apart: THE REBATES ON A NEW HOME, AND THE CITY'S.)
     */
    public boolean claimsTaxOnBuildings(String owner, BuildingsTemplate t) {
        if (t != null && "Commercial Bank".equals(t.getName())) return false;
        Sector s = owner == null ? null : sectors.byKey(owner);
        return s != null && makesTaxableSupplies(s);
    }

    /** A sector with a good the sales tax touches. */
    private static boolean makesTaxableSupplies(Sector s) {
        for (Good g : s.goodsMade()) if (!g.taxExempt()) return true;
        return false;
    }

    /**
     * What a building's price before the builders' tax costs this owner in
     * the end: the price, and whatever of the tax on it the owner does not
     * get back - none of it for a business that claims it, none for a
     * landlord's purpose-built rental, the tax less a new rental's rebate
     * for any other home, all of it for everyone else. See
     * taxRecoveredShare().
     */
    public double ownersBuildCost(BuildingsTemplate t, String owner, double beforeTax) {
        double gross = withBuildersTax(beforeTax);
        double share = taxRecoveredShare(owner, t, gross - beforeTax);
        if (share <= 0) return gross;
        if (share >= 1) return beforeTax;
        return beforeTax + (gross - beforeTax) * (1 - share);
    }

    /**
     * ...and a REPAIR bill's (0.7.19, revised): the bill itself when the
     * owner claims the tax on it back as an input, the bill with the tax
     * when it cannot. No rebate reaches a repair: a landlord's rent is an
     * exempt supply, so the tax on keeping a rental up is the landlord's to
     * bear (CRA RC4231 counts only a substantial renovation - "generally,
     * 90% or more of the interior ... removed or replaced" - as new housing).
     */
    public double ownersRepairCost(BuildingsTemplate t, String owner, double beforeTax) {
        return claimsTaxOnBuildings(owner, t) ? beforeTax : withBuildersTax(beforeTax);
    }

    /* =====================================================================
       THE REBATES ON A NEW HOME, AND THE CITY'S (0.7.19, revised)

       Jerus, 2026-09-30: "Both rebates (Recommended)". The builders' tax on
       a new home, and on the city's own works, is given back as Canada gives
       it back.

       THE LANDLORDS. A new rental building that is PURPOSE-BUILT RENTAL
       HOUSING gets 100% of the GST (or the federal part of the HST) back:
       "at least 4 residential units each with a private kitchen, a private
       bathroom, and a private living area", or "at least 10 residential
       units", "at least 90%" of them held for long-term rental (CRA, "GST/HST
       purpose-built rental housing rebate", 2026-06-21; Excise Tax Act
       s. 256.2(3.1)-(3.2); RC4231). A home here is a household's own
       dwelling - it cooks, washes and lives in it - and every home the
       landlords own is let, so the test is the template's dwellings: a
       building of PBRH_MIN_UNITS or more qualifies (Studio Apartments, 80;
       Low-Rise Apartments, 63) and a House, one, does not. The rebate's
       window - construction begun after September 13, 2023 and before 2031 -
       is not read off the calendar, which is presentation only (CityCalendar):
       the rebate is the city's law for as long as the game runs.

       A home that is not purpose-built rental gets the NEW RESIDENTIAL RENTAL
       PROPERTY rebate, where its value allows (RC4231; ETA s. 256.2(3)(a)):
       A x ($450,000 - B) / $100,000 a unit, A the lesser of $6,300 and 36% of
       the tax on the unit, B the greater of $350,000 and the unit's fair
       market value - "the value of the building, the applicable land, and
       all other structures", without the tax. The dollar figures are
       founding money at the month's price index in today's unit, as every
       sourced figure here is (the law has held them since 2000, but a
       figure that inflation erodes to nothing over a game's centuries would
       be a date, not a rule). A House's structure and plot are about $454k
       at founding, past the $450k where the rebate is gone, so a House
       mostly bears its tax, as a single house does.

       Either is claimed AFTER THE TAX IS PAID, on what was paid: the source
       gives the landlord two years from the month the tax becomes payable,
       and here it is claimed at the first strike after each part of the work
       is billed - the capital credit's path (settleSalesTax()), the earliest
       the source allows. The treasury pays it out of the sales tax it
       collects, so it is declared where the tax is. No rebate reaches the
       landlords' repairs (ownersRepairCost()).

       THE CITY. A municipality gets 100% of the GST back on what it buys
       (CRA RC4034, "GST/HST public service bodies' rebate", 2025-05-29:
       municipalities, 100% of the GST or the federal part of the HST - 57.14%
       of the provincial part in Nova Scotia, 78% in Ontario), claimed after
       the claim period in which the tax was paid. Here the city IS the
       taxing authority: the builders remit the tax on the city's own work,
       its escalation and its repairs to the treasury, at the strike after
       the work is billed - the same money at the same time a rebate claimed
       after paying would bring back. So the city's rebate is already how the
       money moves, and no line is added for it: one would be the treasury
       paying itself. What the city does carry is the tax on an order it has
       paid for and the builders have not yet billed, as every owner carries
       it (the order pays its whole quote up front).
       ===================================================================== */

    /** A building with this many dwellings or more is purpose-built rental housing (CRA: "at least 4 residential units each with a private kitchen, a private bathroom, and a private living area"). */
    public static final int PBRH_MIN_UNITS = 4;
    /** The new residential rental property rebate's share of the tax on a unit: 36% (Excise Tax Act section 256.2(3)(a); CRA RC4231). */
    public static final double NRRP_SHARE = .36;
    /** ...and its most a unit, in founding thousands: $6,300. Today's figure, priced at the founding's level (times PriceLevel.FACTOR, EP1). */
    public static final double NRRP_CAP = 6.3 * PriceLevel.FACTOR;
    /** ...in full for a unit worth up to this, in founding thousands: $350,000. Today's figure, priced at the founding's level (times PriceLevel.FACTOR, EP1). */
    public static final double NRRP_FULL_BELOW = 350 * PriceLevel.FACTOR;
    /** ...and none for a unit worth this or more: $450,000. Today's figure, priced at the founding's level (times PriceLevel.FACTOR, EP1). */
    public static final double NRRP_NONE_FROM = 450 * PriceLevel.FACTOR;

    /** Today's money for a founding dollar: the month's price index over the unit. Supplied by Game; one without it. */
    private java.util.function.DoubleSupplier foundingToToday = () -> 1;
    public void setFoundingToToday(java.util.function.DoubleSupplier s) { if (s != null) foundingToToday = s; }

    /** Whether this building is one of the landlords' homes. */
    public boolean isLandlordsHome(String owner, BuildingsTemplate t) {
        return t != null && t.getDwellings() > 0 && owner != null && owner.equals(sectors.realEstate().key());
    }

    /** Whether a home of this template is purpose-built rental housing. See THE REBATES ON A NEW HOME. */
    public static boolean isPurposeBuiltRental(BuildingsTemplate t) {
        return t != null && t.getDwellings() >= PBRH_MIN_UNITS;
    }

    /**
     * The new residential rental property rebate on one building of this
     * template, on this much tax paid on it, in today's money: A x ($450,000
     * - B) / $100,000 a unit (THE REBATES ON A NEW HOME). The unit's value is
     * its structure at today's price before the tax, and its plot.
     */
    public double rentalPropertyRebate(BuildingsTemplate t, double taxPerBuilding) {
        int units = t == null ? 0 : t.getDwellings();
        if (units <= 0 || !(taxPerBuilding > 0)) return 0;
        double scale = Math.max(0, foundingToToday.getAsDouble());
        if (!(scale > 0)) return 0;
        double structure = buildingManager.nonMaterialCost(t)
                + t.getConstructionMaterials() * Math.max(0, buildingManager.getConstructionMaterialPrice());
        double value = (structure + t.getLandSqFt() * Math.max(0, landPricePerSqFt)) / units;
        double a = Math.min(NRRP_CAP * scale, NRRP_SHARE * taxPerBuilding / units);
        double b = Math.max(NRRP_FULL_BELOW * scale, value);
        double rebate = a * (NRRP_NONE_FROM * scale - b) / ((NRRP_NONE_FROM - NRRP_FULL_BELOW) * scale);
        return Double.isFinite(rebate) && rebate > 0 ? rebate * units : 0;
    }

    /**
     * The share of the builders' tax on a new building that its owner gets
     * back (0.7.19, revised): all of it for a business that claims it as a
     * credit (claimsTaxOnBuildings()) and for a landlord's purpose-built
     * rental; the new rental property rebate's share of it for any other
     * home the landlords build; none for the bank's branch, and none for the
     * city, whose rebate is the tax coming home (THE REBATES ON A NEW HOME,
     * AND THE CITY'S).
     *
     * @param taxPerBuilding the builders' tax paid on one building
     */
    public double taxRecoveredShare(String owner, BuildingsTemplate t, double taxPerBuilding) {
        if (claimsTaxOnBuildings(owner, t)) return 1;
        if (!isLandlordsHome(owner, t)) return 0;
        if (isPurposeBuiltRental(t)) return 1;
        if (!(taxPerBuilding > 0)) return 0;
        return Math.max(0, Math.min(1, rentalPropertyRebate(t, taxPerBuilding) / taxPerBuilding));
    }

    /** The material UNITS the whole city's repairs consume this month - each road kind at its own share (0.7.103). */
    public double maintenanceMaterialsTotal() {
        double mats = repaired(buildingManager::getTotalDouble, BuildingsTemplate::getConstructionMaterials);
        return Double.isFinite(mats) && mats > 0 ? mats : 0;
    }

    /** The builders' time the whole city's repairs consume this month - each road kind at its own share (0.7.103). */
    public double maintenancePointsTotal() {
        double pts = repaired(buildingManager::getTotalDouble, BuildingsTemplate::getConstructionPoints);
        return Double.isFinite(pts) && pts > 0 ? pts : 0;
    }

    /**
     * Hands every owner its repair bill for the month. No money moves here:
     * the figure is assigned, each income statement subtracts it, and what
     * a sector banks is already net of it. Game.chargeBuildingMaintenance()
     * owns the other half - the materials really consumed, the builders
     * really paid.
     *
     * @param materialPrice what a unit of construction material costs today
     */
    public void chargeMaintenance(double materialPrice) {
        maintenanceBySector.clear();
        maintenanceBillTotal = 0;
        cityMaintenanceBill = 0;
        bankMaintenanceBill = 0;

        for (Sector s : sectors.all()) {
            double bill = maintenanceBillFor(s, materialPrice);
            s.setMaintenanceExpense(bill);
            maintenanceBySector.put(s.key(), bill);
            maintenanceBillTotal += bill;
        }
        for (BuildingType category : CITY_MAINTAINED) {
            double bill = maintenanceBillFor(category, materialPrice);
            cityMaintenanceBill += bill;
            maintenanceBillTotal += bill;
        }
        // ...and the bank's branches, which are commercial buildings nobody in the private sector owns.
        BuildingsTemplate branch = buildingManager.getTemplateByName("Commercial Bank");
        if (branch != null) {
            long n = buildingManager.getQuantity(branch.getId());
            double bill = withBuildersTax(n * (buildingManager.nonMaterialCost(branch)
                    + branch.getConstructionMaterials() * Math.max(0, materialPrice)) * MAINTENANCE_RATE);
            if (Double.isFinite(bill) && bill > 0) {
                bankMaintenanceBill = bill;
                maintenanceBillTotal += bill;
            }
        }
        maintenanceMaterialsTotal = maintenanceMaterialsTotal();
        maintenancePointsTotal = maintenancePointsTotal();
    }

    /** Every owner's repair bill added up - what the builders are owed. */
    public double getMaintenanceBillTotal()      { return maintenanceBillTotal; }
    /** The share of it the treasury pays, because the city owns those buildings. */
    public double getCityMaintenanceBill()       { return cityMaintenanceBill; }
    /** The share the bank pays, for its branches. */
    public double getBankMaintenanceBill()       { return bankMaintenanceBill; }
    /**
     * ...AND WHAT THESE BRANCHES COST TO RUN (0.7.19): the template's upkeep,
     * a branch's rent, systems and supplies, which was charged to nobody
     * until then. Not a repair, so not the builders': the bank pays it with
     * its staff at the settle (Bank.payRunning()), on the branches standing
     * THEN - so a branch the fee rule closed this month (Game.closeBranches())
     * is not paid for, as its staff are not. The repairs were billed at the
     * top of the month, on the buildings that stood for the builders to
     * repair.
     *
     * THE CHARTER PAYS NONE OF IT (revised; Jerus, 2026-09-30, "Exempt first
     * branch"): of the branches standing, one is the charter - they are a
     * count, not named buildings - and the operating cost is the rest's. See
     * Bank, THE BRANCHES, BY THEIR CUSTOMERS.
     */
    public double bankOperatingCost(long branches) {
        if (branches <= 1) return 0;
        double running = (branches - 1) * bankOperatingCostPerLaterBranch();
        return Double.isFinite(running) && running > 0 ? running : 0;
    }

    /** ...what one branch past the charter carries of it: the template's upkeep. */
    public double bankOperatingCostPerLaterBranch() {
        BuildingsTemplate branch = buildingManager.getTemplateByName("Commercial Bank");
        if (branch == null) return 0;
        double upkeep = branch.getUpkeep();
        return Double.isFinite(upkeep) && upkeep > 0 ? upkeep : 0;
    }
    /** Material UNITS, not money - the yard has to find these. */
    public double getMaintenanceMaterialsTotal() { return maintenanceMaterialsTotal; }
    /** Builders' time, which comes straight off what the city can put up. */
    public double getMaintenancePointsTotal()    { return maintenancePointsTotal; }
    /** One sector's bill, for the screens. */
    public double getMaintenanceCharge(String key){ return maintenanceBySector.getOrDefault(key, 0.0); }

    /* ------------------------------ the strike ------------------------------ */

    /**
     * Strikes every sector's statement, settles the VAT from the same
     * figures, and banks the month. Once, at the top of the month, after
     * the bills are set. See Sector.strike() and bank(). Then the grocers'
     * suppliers' credit, both sides (0.7.44; settleSupplierCredit()).
     */
    public void strikeSectors() {
        for (Sector s : sectors.all()) {
            s.setTaxRate(taxPolicy.effectiveProfitRate(s));
            s.strike();
        }
        settleSalesTax();
        settleSupplierCredit();
    }

    /**
     * THE SUPPLIERS' CREDIT, SETTLED AT THE STRIKE (0.7.44; SupplierCredit).
     * The month just banked charged each buyer the whole of its stock bill
     * and paid each supplier the whole of its sale. For a buyer whose
     * suppliers waited, this hands back to its till what it bought on their
     * credit at the clearing the strike banked, and takes from it what it
     * owed from the clearing before - the stock that has since been sold -
     * and does the opposite to each local supplier, by its share: so the
     * cash a supplier is not yet paid stays in the buyer's till, and both
     * pools move at once, inside the money audit's window. The world's share
     * has no pool here; MoneyAudit declares it, a financial flow in when it
     * is taken and out when it is repaid ("SupplierCredit").
     */
    void settleSupplierCredit() {
        for (Sector s : sectors.all()) {
            SupplierCredit credit = s.supplierCredit();
            if (credit == null) continue;
            credit.strike();
            double moved = 0;
            for (String supplier : credit.suppliers()) {
                double net = credit.owedTo(supplier) - credit.repaidTo(supplier);
                if (net == 0) continue;
                moved += net;
                Sector seller = sectors.byKey(supplier);
                if (seller != null) seller.addCash(-net);
            }
            if (moved != 0) s.addCash(moved);
        }
    }

    /**
     * The month's sales tax, STRUCK FROM THE TRADES. A sale to a local
     * buyer at the seller's rate; an export zero-rated; a purchase from a
     * local supplier credited at THE SUPPLIER's rate, which is what it
     * actually remitted; an import charged at the buyer's own. Housing is
     * an exempt supply, so the landlords' sales are neither charged nor
     * credited (Good.taxExempt()). This was eleven hand-written lines with
     * three known asymmetries; it is one loop now.
     */
    public double settleSalesTax() {

        salesTaxLedger.startMonth();
        Map<String, Double> capitalCredit = new LinkedHashMap<>();

        for (Sector s : sectors.all()) {
            Sector.Statement st = s.statement();
            double taxable = st.localSales - exemptSales(s);
            salesTaxLedger.recordSales(s.key(), taxable + st.otherRevenue
                    - st.upkeepAsAgent                         // what it paid on as an agent is another's sale, taxed where that one sold it (HO1)
                    + st.unpaidExempt);                        // ...and a rent nobody paid, taken off with the credit note, was never taxed (HL2, REV-HL2)
            salesTaxLedger.recordExport(s.key(), st.exports);
            for (Map.Entry<String, Double> e : st.purchasesBySupplier.entrySet()) {
                Sector supplier = sectors.byKey(e.getKey());
                double rate = supplier == null ? 0 : taxPolicy.effectiveSalesRate(supplier);
                salesTaxLedger.recordInputTax(s.key(), e.getValue() * rate);
            }
            salesTaxLedger.chargeImport(s.key(), st.imports, taxPolicy);
            /*
             * THE TAX ON A BUILDING IS CLAIMED BACK (0.7.19), by a business
             * that makes taxable supplies (claimsTaxOnBuildings()): on the
             * builders' work on its premises and the escalation on it, as the
             * work is billed, at the builders' rate - a capital credit, handed
             * to the till apart (Sector.bank()) - and on its repair bill, an
             * input like any other. A landlord's rebate on a new rental home
             * (revised) comes the same way, without the repairs: the share of
             * the work the rebate reaches is recorded as its capital purchase
             * (Game.settleSiteContracts()) and credited here at the builders'
             * rate.
             */
            double capital = 0;
            for (Map.Entry<String, Double> e : st.capitalBySupplier.entrySet()) {
                Sector supplier = sectors.byKey(e.getKey());
                double rate = supplier == null ? 0 : taxPolicy.effectiveSalesRate(supplier);
                capital += e.getValue() * rate;
            }
            if (capital != 0) {
                salesTaxLedger.recordCapitalInputTax(s.key(), capital);
                capitalCredit.put(s.key(), capital);
            }
            if (makesTaxableSupplies(s)) {
                salesTaxLedger.recordInputTax(s.key(), st.maintenance * buildersSalesRate());
            }
        }

        salesTax = salesTaxLedger.settle(taxPolicy);

        // AND THE SECTORS PAY IT, ON THEIR OWN INCOME STATEMENTS, and bank
        // the month net of both taxes - one movement, one place, one set of
        // numbers.
        for (Sector s : sectors.all()) {
            s.bank(salesTaxLedger.getNet(s.key()), capitalCredit.getOrDefault(s.key(), 0.0));
        }

        return salesTax;
    }

    /** The exempt part of a sector's local sales: what it sold of goods the tax never touches. */
    private double exemptSales(Sector s) {
        return exemptOf(s, s.statement().localSales);
    }

    /** ...of these local sales: all of them for a sector making only exempt goods, none otherwise. */
    private static double exemptOf(Sector s, double localSales) {
        boolean anyExempt = false;
        for (Good g : s.goodsMade()) if (g.taxExempt()) anyExempt = true;
        if (!anyExempt) return 0;
        // A sector making only exempt goods sold nothing taxable; one making
        // both would need the split by good, which no sector does today.
        for (Good g : s.goodsMade()) if (!g.taxExempt()) return 0;
        return localSales;
    }

    /**
     * The sales tax a sector's month owes SO FAR, off its ledger as it stands
     * (0.7.12 round 6): settleSalesTax()'s arithmetic for one sector - its
     * taxable sales at its own rate, less the credit on what it bought at
     * each supplier's; an import's tax is charged and credited, and nets to
     * nothing. Read by what it can pay for as the markets clear
     * (purchaseBudget()), where every purchase still to come can only add a
     * credit.
     */
    private double salesTaxSoFar(Sector s, Sector.Ledger p) {
        double taxable = p.localSales - exemptOf(s, p.localSales) + p.otherRevenue - p.upkeepAsAgent + p.unpaidExempt;
        double due = Math.max(0, taxable) * taxPolicy.effectiveSalesRate(s);
        for (Map.Entry<String, Double> e : p.purchasesBySupplier.entrySet()) {
            Sector supplier = sectors.byKey(e.getKey());
            double rate = supplier == null ? 0 : taxPolicy.effectiveSalesRate(supplier);
            if (e.getValue() > 0) due -= e.getValue() * rate;
        }
        // ...and the credits on its buildings and its repairs (0.7.19), which
        // settleSalesTax() nets inside the same remittance.
        for (Map.Entry<String, Double> e : p.capitalBySupplier.entrySet()) {
            Sector supplier = sectors.byKey(e.getKey());
            double rate = supplier == null ? 0 : taxPolicy.effectiveSalesRate(supplier);
            due -= e.getValue() * rate;
        }
        if (makesTaxableSupplies(s)) due -= s.getMaintenanceExpense() * buildersSalesRate();
        return due;
    }

    /** Whoever the city owes this month, or null. See SalesTaxLedger. */
    public String getDeepestRefundSector()        { return salesTaxLedger.deepestRefund(); }
    public double getSectorSalesTax(String key)   { return salesTaxLedger.getNet(key); }
    public double getSectorSalesTax(Sector s)     { return salesTaxLedger.getNet(s.key()); }

    /* ===================================================================
       INSOLVENCY, at the bottom of the investment step
       =================================================================== */

    private double overdraftForgivenThisMonth;
    private final Map<String, Double> overdraftForgivenBySector = new LinkedHashMap<>();
    private final Map<String, Double> overdraftForgivenThisMonthBySector = new LinkedHashMap<>();

    /**
     * End of the month: work out who is beyond saving and write their debt
     * down to what their assets support - since 0.7.8 each sector's slice of
     * defaulted firms, since 0.7.12 round 4 the part that could not pay its
     * month where that is more, and the whole-sector restructure for a
     * sector with nothing left or, since round 5, one nobody would make an
     * interim loan to (BusinessDebtManager.restructureInsolventSectors()).
     * THE INTERIM LOAN'S CASH is handed to the till here (round 5), and
     * THE OVERDRAFT A RESTRUCTURE FORGAVE is put back into the sector's
     * balance here - it arrives from the creditors who ate it, and
     * MoneyAudit declares it as such.
     *
     * @return total written off this month
     */
    public double settleInsolvency() {
        pushBalanceSheetInputs();
        refreshCreditAssets();
        businessDebtManager.advanceBlocks();
        double writtenOff = businessDebtManager.restructureInsolventSectors();

        overdraftForgivenThisMonth = 0;
        overdraftForgivenThisMonthBySector.clear();
        for (Sector s : sectors.all()) {
            /*
             * INTERIM FINANCING (0.7.12, round 5): what the month's bills left
             * unpaid after its default, lent to the sector ranked first - the
             * loan written with the month's lending, which the bank pays out
             * at the settle, its fee kept back; the till is handed the rest,
             * which is the overdraft it closes. Nothing forgiven.
             */
            double interim = businessDebtManager.takeInterimHanded(s.key());
            if (interim > 0) {
                s.addCash(interim);
                GameLog.note(String.format(
                        "%s could not pay its bills: its creditors took a loss, and the bank lent the %s still unpaid as interim financing, ranked ahead of its other debt.",
                        s.key(), Formats.INSTANCE.sum(interim)));
            }
            double forgiven = businessDebtManager.takeOverdraftForgiven(s.key());
            overdraftForgivenThisMonthBySector.put(s.key(), forgiven);
            if (forgiven > 0) {
                s.addCash(forgiven);
                overdraftForgivenThisMonth += forgiven;
                overdraftForgivenBySector.merge(s.key(), forgiven, Double::sum);
                GameLog.note(String.format(
                        "%s went bankrupt: %s of bills it could not pay were written off.",
                        s.key(), Formats.INSTANCE.sum(forgiven)));
            }
        }
        return writtenOff;
    }

    public double getOverdraftForgiven() { return overdraftForgivenThisMonth; }
    public double getOverdraftForgivenThisMonth(String key) { return overdraftForgivenThisMonthBySector.getOrDefault(key, 0.0); }
    public double getOverdraftForgivenTotal(String key)     { return overdraftForgivenBySector.getOrDefault(key, 0.0); }

    /**
     * Repay what matured - and since 0.7.11 the principal a mortgage's
     * payment took - then borrow if that left the sector short. A maturing
     * loan is usually rolled; a mortgage renews.
     *
     * A SHORT SECTOR SELLS WHAT IT HOLDS FIRST (0.7.12 round 4, CAN'T PAY
     * MEANS DEFAULT - see BusinessDebtManager): by the households' waterfall
     * (Household.settle()), its dollars abroad, then the other sectors' bonds
     * at the price that yields its own borrowing rate
     * (BondMarket.sellForCompany()) - a company holds no shares but its own,
     * which it retires. Then the lender. What is still short is the month's
     * defaults' (settleInsolvency()), and what the month asked it to pay is
     * struck here for them.
     */
    public void settleBusinessCredit(int month) {
        creditMonth = month;
        businessDebtManager.processMonth();
        // ...and since 0.7.12 every bond that falls due is paid from its
        // issuer's till to its holders first, so what the till could not pay
        // is the shortfall desk's below - a loan, or a new bond.
        if (bondMarket != null) bondMarket.redeemMaturing(month);
        for (Sector s : sectors.all()) {
            double matured = businessDebtManager.takeMaturedPrincipal(s.key());
            businessDebtManager.setMonthObligations(s.key(), monthObligations(s, matured));
            double cash = s.getCash() - matured;
            // BF1: a subtraction's rounding is not a cash shortfall. A hair
            // below zero otherwise draws BUFFER_MONTHS of losses, while the
            // same books in another money unit draw nothing.
            if (cash < 0 && -cash <= MoneyAudit.tolerance(0, businessDebtManager.getMonthObligations(s.key()))) cash = 0;
            if (cash < 0) {
                double need = -cash;
                if (outward != null) need -= outward.recall(s.key(), need, this);
                if (need > 0 && bondMarket != null) {
                    bondMarket.sellForCompany(s.key(), need, businessDebtManager.getRate(s.key()));
                }
                cash = s.getCash() - matured;
            }
            // Liquidation cash pays the retired claim before a new loan or a default slice can reuse it.
            if (cash > 0) cash = Math.max(0, cash - businessDebtManager.settleRetiringLoans(s.key(), cash));
            double loss = Math.max(-s.getNetIncome(), 0);
            double lent = businessDebtManager.coverShortfall(s.key(), cash, loss, month);
            // ...less the loan's fee, which the bank keeps back (0.7.7);
            // and a bond's proceeds, net of its costs, where the desk found
            // one cheaper or the bank would not lend (0.7.12). A company
            // that bought the issue paid from its own till, which the market
            // debited: an earlier sector's after its turn, a later one's
            // before it is read.
            cash += lent - BusinessDebtManager.feeOn(lent) + businessDebtManager.takeBondProceeds(s.key());
            s.setCash(cash);
        }
        pushBalanceSheetInputs();
    }

    /**
     * What the month asked a sector to pay (round 4): the costs on this
     * month's statement - the goods it paid for this month, its payroll,
     * utilities and repairs - its interest and its taxes, and the principal
     * that fell due, its loans' and mortgages' and its bonds'. The cash-flow
     * test's denominator (BusinessDebtManager.cannotPayShare()).
     */
    double monthObligations(Sector s, double matured) {
        Sector.Statement st = s.statement();
        // ...the stock its suppliers are waiting for is not paid this month,
        // and what it owed them from the month before is (0.7.44; SupplierCredit).
        double stock = st.inputs - st.paidEarlier - s.getTradeCreditTaken() + s.getTradeCreditRepaid();
        double costs = Math.max(0, stock) + Math.max(0, st.payroll)
                + Math.max(0, st.electricity) + Math.max(0, st.water) + Math.max(0, st.maintenance)
                + Math.max(0, st.interest) + Math.max(0, st.propertyTax) + Math.max(0, st.salesTax)
                + Math.max(0, st.profitTax);
        double bonds = bondMarket == null ? 0 : bondMarket.getRepaid(s.key());
        return costs + Math.max(0, matured) + Math.max(0, bonds);
    }

    /* ===================================================================
       WHAT THE BANK PAID THE SECTORS FOR THE MONEY IN THEIR TILLS
       =================================================================== */

    private final Map<String, Double> depositInterestPaid = new LinkedHashMap<>();

    public void clearDepositInterest() { depositInterestPaid.clear(); }

    public void recordDepositInterest(String sector, double amount) {
        if (sector == null || !(amount > 0)) return;
        depositInterestPaid.merge(sector, amount, Double::sum);
    }

    public double getDepositInterestPaid(String sector) {
        return depositInterestPaid.getOrDefault(sector, 0.0);
    }

    /* ===================================================================
       THE OWNERS AND THE MONEY ABROAD
       =================================================================== */

    private OutwardInvestment outward;
    public void setOutwardInvestment(OutwardInvestment outward) { this.outward = outward; }
    public OutwardInvestment getOutwardInvestment() { return outward; }

    /** The share of its terms (what the settle leaves it, what it could raise) under which a purchase budget is arithmetic noise and reads nothing (est.: a double carries sixteen digits, and a budget is the sum of two figures of the order of its costs). */
    public static final double BUDGET_NOISE = 1e-12;

    /**
     * WHAT A SECTOR CAN PAY FOR AS THE MARKETS CLEAR (0.7.12 round 6) - see
     * Sector, BUY ONLY WHAT IT CAN PAY FOR.
     *
     * THE TILL THE NEXT STRIKE WILL FIND, before anything bought now: its
     * cash, plus what the month has booked in and less what it has booked
     * out so far, since the ledger banks both at the strike - and less what
     * it owes its suppliers, plus what its buyers owe it, which the strike
     * settles too (0.7.44).
     *
     * LESS WHAT IT CANNOT AVOID, which the strike and the settle take before
     * any purchase's bill is read: this month's payroll, power and water, at
     * what the strike will charge; the repairs, the property tax and the
     * services it is billed for, at the month last struck, since each is
     * charged again at the top of the next; its interest, at today's rates;
     * its sales tax on the month so far (salesTaxSoFar()) and its profit tax
     * on the month so far with all of that taken off - both the most they can
     * come to, since a purchase still to come adds a credit and a cost; the
     * principal that falls due at the settle, its loans' and its bonds'; and
     * the dividend its owners are paid out of the till after the markets
     * clear (Game.payDividends()), which the month pays before the
     * purchase's bill arrives.
     *
     * PLUS WHAT THE SETTLE COULD RAISE, in its own order: its dollars
     * abroad, the other sectors' bonds it holds (at face, as its lender reads
     * them), and the working-capital line
     * (BusinessDebtManager.workingCapitalLine()).
     *
     * AND, FOR A BUYER WITH A SUPPLIER CREDIT (the grocers, 0.7.44), WHAT ITS
     * SUPPLIERS WILL WAIT FOR, on top of all that once it is floored at
     * nothing: the stock it buys is paid for by its own sale (SupplierCredit).
     *
     * AN ESTIMATE, AND NOTHING NEW IN IT: every figure is one a statement, a
     * lender or a market already computes. Infinite - nobody is limited -
     * when the books do not come to a finite figure.
     *
     * @param dividend what its owners are due this month (Game.dividendDueFor())
     * @param month    the month the markets are clearing in
     */
    public double purchaseBudget(Sector s, double dividend, int month) {
        double[] own = ownBudget(s, dividend, month);
        if (!Double.isFinite(own[0])) return Double.POSITIVE_INFINITY;
        /*
         * ...AND WHAT ITS SUPPLIERS WILL WAIT FOR (0.7.44), a buyer with a
         * supplier credit's - opened here for the clearing, beside the till it
         * will have at the settle - on top of what its till and its lender
         * cover, and not netted against the bills those could not: it buys
         * stock and nothing else, and the sale of that stock repays it. See
         * SupplierCredit, THE CREDIT IS THE STOCK'S.
         */
        SupplierCredit credit = s.supplierCredit();
        return credit == null ? own[0] : own[0] + credit.open(supplierCreditLimit(s), own[1]);
    }

    /** purchaseBudget() as a reading (PL1): the same figure, and no supplier's credit opened, so a budget that is not the clearing's leaves the clearing's credit as it stands. */
    public double readPurchaseBudget(Sector s, double dividend, int month) {
        double own = ownBudget(s, dividend, month)[0];
        if (!Double.isFinite(own)) return Double.POSITIVE_INFINITY;
        return s.supplierCredit() == null ? own : own + supplierCreditLimit(s);
    }

    /** {what its till and its lender cover, to no less than nothing or infinite; the till the settle will find}: purchaseBudget() before its suppliers' credit, read and nothing moved. */
    private double[] ownBudget(Sector s, double dividend, int month) {
        String k = s.key();
        Sector.Statement st = s.statement();
        Sector.Ledger p = s.pending();
        double services = 0;
        for (double v : st.otherInputs.values()) services += v;
        services = Math.max(0, services - st.paidEarlier);
        double costs = Math.max(0, p.purchases()) + Math.max(0, s.getPayroll())
                + Math.max(0, s.getElectricityCostAtRun()) + Math.max(0, s.getWaterCost())
                + Math.max(0, st.maintenance) + services
                + Math.max(0, businessDebtManager.getMonthlyInterest(k)) + Math.max(0, st.propertyTax);
        double salesTax = Math.max(0, salesTaxSoFar(s, p));
        double preTax = p.revenue() - costs - salesTax;
        double profitTax = Math.max(0, preTax * taxPolicy.effectiveProfitRate(s));
        // ...less what it owes its suppliers and plus what its buyers owe it,
        // which the next strike settles (0.7.44; SupplierCredit).
        double till = s.getCash() + preTax - profitTax - s.getTradePayable() + s.getTradeReceivable();
        double due = businessDebtManager.principalDueNextMonth(k)
                + (bondMarket == null ? 0 : bondMarket.maturingFace(k, month + 1));
        double atSettle = till - due - Math.max(0, dividend);
        double raised = Math.max(0, getForeignAssets(k)) + Math.max(0, getBondAssets(k))
                + businessDebtManager.workingCapitalLine(k, atSettle, due);
        double budget = atSettle + raised;
        /*
         * ...A DIFFERENCE UNDER THE NOISE OF ITS TERMS IS NOTHING (XR4, found by DenominationCheck's decade). A sector in default whose only bill is
         * its interest has it covered exactly by the interest reserve its lender allows (the line is that interest grossed up for the fee, less the
         * fee), so the budget is the sum of two equal figures of opposite sign: exactly nothing in one unit of money and an ulp of the bill in
         * another - 7e-15 D$ in the city whose twin, reformed, read 0. That dust is no budget, but it funds a share of the orders, a share of a
         * share of a truck, and a market with a demand of 3e-17 trucks and no supply strikes at its ceiling and not in the middle of its band:
         * the price of trucks doubled in the one city and not the other, and the twins parted from that month.
         */
        if (Math.abs(budget) <= BUDGET_NOISE * (Math.abs(atSettle) + Math.abs(raised))) budget = 0;
        return new double[] { Double.isFinite(budget) ? Math.max(0, budget) : Double.POSITIVE_INFINITY, atSettle };
    }

    /** What a buyer's suppliers will wait for this clearing: the grocers' (Retail.supplierCreditLimit()); nothing for anybody else. */
    private static double supplierCreditLimit(Sector s) {
        return s instanceof ham.citybuildersim.sectors.Retail r ? r.supplierCreditLimit() : 0;
    }

    /** What one sector holds abroad, in the city's money at the rate it was last valued at. */
    public double getForeignAssets(String sector) {
        return outward == null ? 0 : outward.localValue(sector);
    }

    /* The bond market (0.7.12), wired by Game: its maturities are paid at the credit settle, and the other sectors' bonds a company holds are among its assets. */
    private BondMarket bondMarket;
    public void setBondMarket(BondMarket market) { this.bondMarket = market; }
    public BondMarket getBondMarket() { return bondMarket; }

    /**
     * What one sector holds of the other sectors' bonds, at face - an asset beside its cash and what it holds abroad (0.7.12)
     * - and, since CD2 (slice 4), of the city's own paper, at face: the books carry both as bonds it holds
     * (OutwardInvestment, THE CITY'S PAPER), and the lender and the sector's budget count them among what it could raise.
     */
    public double getBondAssets(String sector) {
        return (bondMarket == null ? 0 : bondMarket.faceHeldBy(sector))
                + (outward == null ? 0 : outward.paperOf(sector));
    }

    private Equity equity;
    public void setEquity(Equity equity) { this.equity = equity; }
    public Equity getEquity() { return equity; }

    private final Map<String, Double> equityRaised = new LinkedHashMap<>();
    private final Map<String, Double> dividendsPaid = new LinkedHashMap<>();
    private final Map<String, Double> sharesBoughtBack = new LinkedHashMap<>();

    public void clearEquityFlows() { equityRaised.clear(); dividendsPaid.clear(); sharesBoughtBack.clear(); stolen.clear(); }

    /** Taken from each sector's till by thieves this month. See Crime. Cleared with the equity flows, at the top of the month. */
    private final Map<String, Double> stolen = new LinkedHashMap<>();
    public void recordStolen(String sector, double amount) {
        if (sector == null || !(amount > 0)) return;
        stolen.merge(sector, amount, Double::sum);
    }
    public double getStolen(String sector) { return stolen.getOrDefault(sector, 0.0); }
    public void recordSharesBoughtBack(String sector, double amount) {
        if (sector == null || !(amount > 0)) return;
        sharesBoughtBack.merge(sector, amount, Double::sum);
    }
    public double getSharesBoughtBack(String sector) { return sharesBoughtBack.getOrDefault(sector, 0.0); }
    public void recordEquityRaised(String sector, double amount) {
        if (sector == null || !(amount > 0)) return;
        equityRaised.merge(sector, amount, Double::sum);
    }
    public void recordDividendPaid(String sector, double amount) {
        if (sector == null || !(amount > 0)) return;
        dividendsPaid.merge(sector, amount, Double::sum);
    }
    public double getEquityRaised(String sector)  { return equityRaised.getOrDefault(sector, 0.0); }
    public double getDividendsPaid(String sector) { return dividendsPaid.getOrDefault(sector, 0.0); }

    /* ===================================================================
       THE MONTH, IN THE MIDDLE AND AT THE BOTTOM
       =================================================================== */

    /** The economy's inputs for the month, set from the simulation. Capacities are read live off the buildings. */
    public void updateEcon() {
        updateHousing();
    }

    /**
     * The bottom of the month: every market clears, every maker produces.
     * See Markets.clearMonth(). NOT on the load path - a market clearing IS
     * a month passing, which is the trap the old refreshEconPrices() existed
     * to avoid.
     */
    public void finalEconUpdate(Game game) {
        markets.clearMonth(sectors, game);
        this.interest = 0;
        setElectricityConsumption();
    }

    /** What the load path needs of the bottom of the month, and nothing else: the draw the expense lines need. */
    public void refreshEconPrices() {
        setElectricityConsumption();
    }

    /* ===================================================================
       THE CITY'S BOOKS
       =================================================================== */

    private double salesTax;
    private double totalWageTax;
    private double totalBankTax;
    private double totalContributions;
    private double interest;
    // CD9 (CD7-E, 2026-11-08): the month's coupons abroad, every money's, in D$: the foreign paper's interest, paid at once
    // (Game.payForeignInterest through TreasuryLine.FOREIGN_INTEREST) and handed here where the budget's interest is struck
    // (Game.strikeGovernmentBooks()). EARNED's expenses carry it, as the budget's interest does; the cash does not pay it again.
    private double foreignInterest;
    private double utilityIncome = 0;
    private double debt = 0;
    private double GDP;
    private double yearGDP;

    public void setBankTax(double amount) { this.totalBankTax = Math.max(0, amount); }
    public double getBankTax()            { return totalBankTax; }

    /** The profit tax one sector paid this month, as its statement carries it. */
    public double getProfitTax(Sector s) { return s.getProfitTax(); }

    /** Every sector's profit tax but the food industry's, plus the bank's - the "business tax" line. */
    public double getBusinessTax() {
        double total = totalBankTax;
        for (Sector s : sectors.all()) if (s != sectors.industry()) total += s.getProfitTax();
        return total;
    }

    /** The food industry's, on its own line, as the screens have always shown it. */
    public double getIndustrialTax() { return sectors.industry().getProfitTax(); }
    public double getHeavyIndustryTax() { return sectors.heavyIndustry().getProfitTax() + sectors.mining().getProfitTax(); }
    public double getConstructionTax()  { return sectors.construction().getProfitTax(); }
    public double getSalesTax()   { return salesTax; }
    public double getWageTax()    { return totalWageTax; }
    public double getUtilityIncome() { return utilityIncome; }

    /** The banded wage tax on one sector's payroll, asked of the policy rather than multiplied out in the UI. */
    public double wageTaxOnPayroll(double[] payrollPerType) {
        return taxPolicy.wageTaxOn(payrollPerType, null);
    }

    public double getTaxIncome() { return taxTake(true); }

    /**
     * The same take at today's rates, WRITING NOTHING (0.7.31, the Government
     * spec's B8): what Game.getIncome() - the header's EARNED - reads every
     * time the header draws. getTaxIncome() strikes the month's wage tax,
     * contributions and premiums into their fields as it sums them, which the
     * month needs and a getter must not do; read from a screen it rewrote four
     * of the budget's lines at whatever the dials said that moment. The sum
     * is the same arithmetic, so the figure is the same to the bit.
     */
    public double getTaxIncomeNow() { return taxTake(false); }

    /** The tax take, summed; struck into the month's fields only when `strike`. */
    private double taxTake(boolean strike) {
        double profit = 0;
        for (Sector s : sectors.all()) profit += s.getProfitTax();
        // Banded, and summed job type by job type rather than as one total
        // times an average - averaging throws away the distinction the
        // bands exist to express.
        double wageTax = taxPolicy.wageTaxOn(staffedWagePerType, null);
        // Pension contributions, taken off the same staffed wage bill. Revenue, and NOT a tax.
        double contributions = SocialSecurity.contributionsOn(totalWage, taxPolicy.getContributionRate());
        // ...and the EI premium, off the same bill, the same way (2026-09-11).
        double eiPremiums = Math.max(0, totalWage) * taxPolicy.getEiPremiumRate();
        /*
         * ...AND THE HEALTH PREMIUM (2026-09-19), off the same bill again:
         * every wage, employee side, no cap - the EI premium's own base (the
         * insurable cap is on EI's BENEFIT, not its premium). Revenue against
         * the health service's cost, with no automatic balancing: a surplus
         * or a shortfall is the treasury's, per Jerus. Zero at the default,
         * and x + 0.0 is x, so a city that charges none is the city it was.
         */
        double healthPremiums = Math.max(0, totalWage) * taxPolicy.getHealthPremiumRate();
        if (strike) {
            totalWageTax = wageTax;
            totalContributions = contributions;
            totalEiPremiums = eiPremiums;
            totalHealthPremiums = healthPremiums;
        }
        // Property tax and sales tax are NOT recomputed here: the sectors
        // were billed them and bore them, and the city collects the figure
        // the businesses paid.
        return profit + wageTax + salesTax + totalPropertyTax
                + contributions + eiPremiums + healthcareFees + educationFees
                + transitFares + totalBankTax + healthPremiums
                // ...and the fuel duty the drivers paid at the pump (0.7.103), as the fares are taken in.
                + getFuelDuty()
                // ...and the port dues Freight paid on its berths' tonnes (FR3): a pool paying a pool.
                + getPortDues();
    }

    /**
     * THE FUEL DUTY (0.7.103, batch P4; Jerus's A7): what the drivers paid
     * the treasury a litre on their petrol this month, struck at the pump
     * (sectors.Retail.sellFuel(), at 6d) and read from the forecourts' month
     * - saved among Retail's extras, so the tax take, the budget's line and
     * the audit read one figure on both paths. Nothing at the default dial.
     */
    public double getFuelDuty() {
        double d = sectors.retail().getFuelDuty();
        return Double.isFinite(d) && d > 0 ? d : 0;
    }

    /**
     * THE PORT DUES (FR3, docs/queue/FR3.md 1 and 3; D9): what Freight's Ports
     * division paid the city this month on the tonnes that crossed its berths
     * (sectors.PortDivision.getDuesPaid()), struck in Freight.haul() before the
     * sectors strike - so Freight's cash falls by them at its strike (an input
     * named "Port dues", Sector.payTheCity()) and the treasury takes them here
     * the same month, with the tax take, as the fuel duty is. Saved among
     * Freight's extras, so the tax take, the budget's line and the audit read
     * one figure on both paths. Nothing with no berth or the dial at 0.
     */
    public double getPortDues() {
        ham.citybuildersim.sectors.Freight f = sectors.freight();
        double d = f == null ? 0 : f.portDivision().getDuesPaid();
        return Double.isFinite(d) && d > 0 ? d : 0;
    }

    /* ------------------- WHAT THE POLICY TAB ASKS (0.7.36) -------------------
     *
     * The tax take, the three payroll lines and the pensions under ANOTHER
     * policy - a detached copy the Policy tab has put a staged set of dials
     * through (TaxPolicy.copy(), PolicyPreview) - struck on this month's
     * books by the month's own rules, so the tab's "before -> after" is the
     * model's arithmetic and not the screen's. Pure: nothing here writes a
     * field. At this city's own policy each line is the figure the month
     * booked - property's struck on the roll as it stands, which land changing
     * hands since the charge can move: PolicyPreviewCheck holds every one of
     * them to it.
     */

    /** One sector's profit tax under a policy (M2): its last struck pre-tax income at that policy's rate, nothing on a loss - Sector.strike()'s rule. */
    public double profitTaxUnder(Sector s, TaxPolicy p) {
        return Math.max(s.statement().preTaxIncome * p.effectiveProfitRate(s), 0);
    }

    /**
     * One sector's sales tax under a policy (M2): its net remittance scaled by
     * the ratio of the two rates, or its taxable sales at the rate when it was
     * charged nothing. SCALED, NOT RECOMPUTED (the Policy spec's D11): the
     * credits in the net are what its suppliers charged it, at their own
     * rates, so the ratio is exact while every sector's sales rate moves by
     * the same factor - a base move with no offsets - and an estimate when
     * only some move. The Policy tab's (i) says so.
     */
    public double salesTaxUnder(Sector s, TaxPolicy p) {
        double now = taxPolicy.effectiveSalesRate(s);
        double at = p.effectiveSalesRate(s);
        return now > 1e-9 ? salesTaxLedger.getNet(s.key()) * at / now
                          : salesTaxLedger.getTaxableSales(s.key()) * at;
    }

    /** One sector's property tax under a policy (M2): its land at today's price on that policy's roll share - its zone's ground at the zone's since 0.7.107 - and its finished buildings, at that policy's monthly rate - getPropertyTaxFor()'s rule. */
    public double propertyTaxUnder(Sector s, TaxPolicy p) {
        double roll = assessedLandValueOf(s) * p.assessedLandShare(s.key())
                + buildingManager.getBookValueBySector(s.key()) - heldRoll(s, p);
        return p.propertyTaxOn(roll, s.key());
    }

    /** One wage band's wage tax under a policy (M2): every job type in it, staffed, at that policy's rate for the band - TaxPolicy.wageTaxPerTier()'s rule. */
    public double wageTaxUnder(WageBand band, TaxPolicy p) {
        return Math.max(0, payrollIn(band)) * p.effectiveWageRate(band);
    }

    /** The staffed payroll one wage band carries this month: what its wage tax is struck on. */
    public double payrollIn(WageBand band) {
        double total = 0;
        for (int i = 0; i < staffedWagePerType.length && i < JobType.values().length; i++) {
            if (staffedWagePerType[i] > 0 && WageBand.of(JobType.values()[i]) == band) total += staffedWagePerType[i];
        }
        return total;
    }

    /** The wage bill the pension contribution and both premiums are struck on (M3): the month's total wage, as getTaxIncome() reads it. */
    public double getWageBill() { return Math.max(0, totalWage); }

    /** A premium at this rate off that bill (M3): the EI and health premiums' own rule. */
    public double premiumAt(double rate) { return Math.max(0, totalWage) * rate; }

    /** Pension contributions at this rate off that bill (M3): SocialSecurity's own rule. */
    public double contributionsAt(double rate) { return SocialSecurity.contributionsOn(totalWage, rate); }

    /** What the pensions would come to under a policy (M4): today's seniors at its pension. */
    public double pensionsPaidUnder(TaxPolicy p) { return Math.max(0, seniors) * p.pensionPerSenior(); }

    /* ------------------- EI and the student grant (2026-09-11) ------------------- */

    private double totalEiPremiums;
    private double eiBenefits;
    private double studentGrants;

    /** The month's health premium off every wage, struck in getTaxIncome() beside the EI premium (2026-09-19). */
    private double totalHealthPremiums;

    /** What the health premium raised this month, employee side, off the whole wage bill. */
    public double getHealthPremiums() { return totalHealthPremiums; }

    /**
     * The interest the graduates paid the treasury on their student loans
     * this month (2026-09-21): a revenue line beside the premiums, set by
     * Game off the household ledger the month it is struck. NOT in
     * getTaxIncome(), because Game moves the cash for it where it moves the
     * principal - see syncHouseholdAccounts - and a line in both would arrive
     * twice; the budget carries it through NationalAccounts.
     */
    private double studentLoanInterest;

    /**
     * THE CENTRAL BANK'S TWO BUDGET LINES (0.7.0), set by Game where the
     * central bank settles with the treasury at the top of the month: the
     * remittance in, the interest on the advances out. NOT in getTaxIncome()
     * or getExpenses(), for the student-loan interest's reason: Game moves
     * the cash for both there, and a line in both places would arrive twice.
     */
    private double centralBankRemittance, centralBankInterest;

    public void setCentralBankLines(double remittance, double interest) {
        this.centralBankRemittance = Math.max(0, remittance);
        this.centralBankInterest = Math.max(0, interest);
    }

    public double getCentralBankRemittance() { return centralBankRemittance; }
    public double getCentralBankInterest()   { return centralBankInterest; }

    /** THE TRANSFER FROM THE CITY'S FUND (0.7.14), set by Game where the treasury settles, for the central bank's lines' reason: Game moves the cash there. See NationalAccounts.setFundTransfer(). */
    private double fundTransfer;

    public void setFundTransfer(double transfer) { this.fundTransfer = Math.max(0, transfer); }
    public double getFundTransfer()              { return fundTransfer; }

    /** FOOD ASSISTANCE (0.7.43), set by Game where the treasury pays it, after the month's sale - for the central bank's lines' reason: Game moves the cash there. See NationalAccounts.setFoodAssistance(). */
    private double foodAssistance;

    public void setFoodAssistance(double paid) { this.foodAssistance = Math.max(0, paid); }
    public double getFoodAssistance()          { return foodAssistance; }

    /**
     * THE FOUR LINES 0.7.102 TOOK INSIDE THE BUDGET'S TOTALS (A15), set by
     * Game where the treasury pays or takes them, for the central bank's
     * lines' reason: the repairs to the city's own buildings as paid
     * (chargeBuildingMaintenance()), the arrears it paid down to the
     * businesses (settleTreasury()), and the strategic reserve's crude bought
     * and sold (settleReserve()). See NationalAccounts, EVERY MONTHLY
     * TREASURY FLOW INSIDE THE BUDGET'S TOTALS.
     */
    private double cityRepairsPaid, arrearsPaidDown, reserveCrudeBought, reserveCrudeSold;

    public void setCityRepairsPaid(double paid)  { this.cityRepairsPaid = Math.max(0, paid); }
    public void setArrearsPaidDown(double paid)  { this.arrearsPaidDown = Math.max(0, paid); }
    public void setReserveCrude(double bought, double sold) {
        this.reserveCrudeBought = Math.max(0, bought);
        this.reserveCrudeSold = Math.max(0, sold);
    }
    public double getCityRepairsPaid()  { return cityRepairsPaid; }
    public double getArrearsPaidDown()  { return arrearsPaidDown; }

    /** The licence the city's own patented works paid abroad at the last strike (R2c-P; Game.settlePublicLicences()), a budget line, an import and part of the services valued at cost. */
    private double publicIpCharges;

    /** Sets the month's public works' licence (R2c-P); a figure that is not finite or is below 0 is 0. */
    public void setPublicIpCharges(double charges) { this.publicIpCharges = Double.isFinite(charges) ? Math.max(0, charges) : 0; }
    public double getPublicIpCharges() { return publicIpCharges; }

    /** Sets the month's student-loan interest, the treasury's. See Game.getStudentLoanInterest(). */
    public void setStudentLoanInterest(double interest) { this.studentLoanInterest = Math.max(0, interest); }

    /** What the graduates paid in interest on their student loans this month. */
    public double getStudentLoanInterest() { return studentLoanInterest; }

    /** The month's EI bill and grant bill as the treasury paid them: set by Game where it pays them, at the top of the month (payEiBenefits() since 0.7.3, payStudentGrants() since 0.7.1), and on the load path. */
    public void setOutsidePayments(double eiBenefits, double studentGrants) {
        this.eiBenefits = Math.max(0, eiBenefits);
        this.studentGrants = Math.max(0, studentGrants);
    }

    public double getEiPremiums()    { return totalEiPremiums; }
    public double getEiBenefits()    { return eiBenefits; }
    public double getStudentGrants() { return studentGrants; }

    /** What the premiums cover of the EI bill. 1 when nobody is drawing it. */
    public double getEiCoverage() {
        return eiBenefits > 0 ? totalEiPremiums / eiBenefits : 1;
    }

    /* ----------------------------- the services ----------------------------- */

    private double healthcareBill, healthcareFees;
    public void setHealthcare(double grossCost, double fees) {
        this.healthcareBill = Math.max(0, grossCost);
        this.healthcareFees = fees;
    }
    public double getHealthcareBill() { return healthcareBill; }
    public double getHealthcareFees() { return healthcareFees; }
    public double getHealthcareNet()  { return healthcareBill - healthcareFees; }

    private double educationBill, educationFees;
    public void setEducation(double grossCost, double fees) {
        this.educationBill = Math.max(0, grossCost);
        this.educationFees = fees;
    }
    public double getEducationBill() { return educationBill; }
    public double getEducationFees() { return educationFees; }
    public double getEducationNet()  { return educationBill - educationFees; }

    /**
     * What the police and the prisons cost this month: payroll and upkeep, no
     * fees - nobody pays to be policed or jailed. See Crime.
     */
    private double safetyBill;
    public void setSafety(double grossCost) { this.safetyBill = Math.max(0, grossCost); }
    public double getSafetyBill() { return safetyBill; }

    /**
     * What the city's research grants cost this month (R3; Game.settleResearchBill()): the pay of the posts they bought (inside the households'
     * wage bill already, PopulationManager.getTotalWage() counts the posts as jobs) and the laboratories' other costs, which together are the
     * posts' bill (Research.bill()). Nothing at a grant of 0, which is every city's default. Paid by the treasury as a promise
     * (TreasuryLine.RESEARCH), carried by getExpenses() and the national accounts (NationalAccounts.setResearchSpending()).
     */
    private double researchPayroll, researchCosts;
    public void setResearch(double payroll, double costs) {
        this.researchPayroll = Double.isFinite(payroll) && payroll > 0 ? payroll : 0;
        this.researchCosts = Double.isFinite(costs) && costs > 0 ? costs : 0;
    }
    public double getResearchPayroll() { return researchPayroll; }
    public double getResearchCosts()   { return researchCosts; }
    public double getResearchBill()    { return researchPayroll + researchCosts; }

    /* =======================================================================
       THE TRANSIT BOOKS (2026-09-16)

       The fourth thing the city builds for itself, and the FIRST ONE THAT CAN
       PAY FOR ITSELF. Jerus: "yes riders pay, yes its adjustable, to the point
       you can even make it profitable by alot."

       That is deliberately unlike the other three. Nobody pays to be policed;
       a patient pays something and never enough; a school charges a fee that
       is a rounding error against its wage bill. A tram is different because
       the person on it chose to be, so a fare is a price rather than a charge,
       and a city that sets it high enough is running a business. (To a car
       owner, since 0.7.49: a commuter with no car of their own has no choice,
       and to them it is a charge - see below.)

       AND THE PRICE HAS A COST, which is what stops it being free money: a
       fare high enough to turn a profit is a fare people will not pay, and
       everybody who will not pay it is back in a car on the road the transit
       was built to relieve. The revenue line and the congestion line move
       against each other, and that is the whole decision. See
       InfrastructureManager.ridershipAt() and TaxPolicy.getTransitFare().
       Since 0.7.49 only the owners have a car to go back to: the commuters
       with no car of their own ride at any fare, so a dearer fare takes more
       of their money instead (InfrastructureManager, WHO RIDES, BY WHAT THEY
       PAY).

       PAID SINCE 0.7.49 (B9). The bill below was struck every month and read
       by the national accounts alone: nobody paid it, so the crews' wages
       reached the households from nowhere, and the fares reached the cash
       outside the budget. The treasury pays it now as a promise
       (TreasuryLine.TRANSIT), getExpenses() carries it, and the budget
       carries both the bill and the fares (NationalAccounts' transit pair).
       ======================================================================= */

    private double transitBill, transitFares;
    public void setTransit(double grossCost, double fares) {
        this.transitBill = Math.max(0, grossCost);
        this.transitFares = Math.max(0, fares);
    }
    public double getTransitBill()  { return transitBill; }

    /** The part of the transit bill that is upkeep (HL1): the infrastructure's and the ports', bought of Business Services; the rest is the crews' wages. */
    private double transitUpkeep;

    /** Sets the month's transit upkeep, clamped to [0, the bill] (HL1). */
    public void setTransitUpkeep(double upkeep) {
        this.transitUpkeep = Math.max(0, Math.min(transitBill, upkeep));
    }

    /** The transit bill's upkeep (HL1), never more than the bill. */
    public double getTransitUpkeep() { return Math.min(transitBill, transitUpkeep); }

    /** The transit bill's wages (HL1): what is left of the bill once the upkeep is taken out. */
    public double getTransitWages()  { return transitBill - getTransitUpkeep(); }
    public double getTransitFares() { return transitFares; }

    /** Negative when the fare more than covers the wages, which a player can arrange. */
    public double getTransitNet()   { return transitBill - transitFares; }

    /** ...with another month of fares against this month's bill (0.7.38): the fare dial card's net, its fares InfrastructureManager.faresAt(). Pure. */
    public double transitNetAt(double fares) { return transitBill - Math.max(0, fares); }

    /** What the city paid this month to hold protected sectors at break-even. Reporting only; the cash already left. */
    private double subsidiesPaid;
    public void setSubsidiesPaid(double v) { this.subsidiesPaid = Math.max(0, v); }
    public double getSubsidiesPaid()       { return subsidiesPaid; }

    /* ------------------------------ pensions ------------------------------ */

    private double seniors;
    public void setSeniors(double seniors)   { this.seniors = Math.max(0, seniors); }
    public double getSeniors()               { return seniors; }
    public double getContributions()         { return totalContributions; }
    public double getPensionsPaid()          { return Math.max(0, seniors) * taxPolicy.pensionPerSenior(); }
    public double getPensionShortfall()      { return Math.max(0, getPensionsPaid() - totalContributions); }
    public double getPensionCoverage() {
        double owed = getPensionsPaid();
        if (owed <= 0) return 1;
        return totalContributions / owed;
    }

    /** What the city pays out this month. */
    public double getExpenses() {
        return interest + foreignInterest + getPensionsPaid() + eiBenefits + studentGrants + healthcareBill + educationBill
                + safetyBill
                // ...and the research grants' posts and laboratories (R3): none at a grant of 0.
                + getResearchBill()
                // ...and transit's wages and upkeep (0.7.49, B9), paid by the treasury since.
                + transitBill;
    }

    /**
     * The month's coupons abroad, every money's, in D$ (CD9, CD7-E): in getExpenses(), so EARNED carries the interest the budget
     * does - the foreign coupon is in the budget's interest and was not in EARNED, which left getEarnedResidual() at about minus
     * the coupon every month. NOT in getInterestAccrued(): that is the domestic coupon's bank share, which the month-end cash path
     * pays (Game.finalUpdateEconomy()), while the foreign coupon was paid at once at the coupon and the cash must not pay it twice.
     */
    public double getForeignInterest() { return foreignInterest; }
    public void setForeignInterest(double value) { this.foreignInterest = Double.isFinite(value) ? Math.max(0, value) : 0; }

    /** The interest alone, which is the only part of getExpenses() that is CARRIED (CD9: the domestic coupon's, not the foreign one in getForeignInterest()). */
    public double getInterestAccrued() { return interest; }
    public void setInterest(double value) { this.interest = value; }
    public void updateInterestExpense(double interest) { this.interest += interest; }

    public double getTotalIncome() { return getTaxIncome() - getExpenses(); }

    public void setUtilityIncome(double income) { this.utilityIncome = income; }
    public void setDebt(double debt)            { this.debt = debt; }

    /* ===================================================================
       THE NATIONAL ACCOUNTS
       =================================================================== */

    /**
     * Measures the month's output and the government's books, from the
     * statements the sectors have just struck.
     *
     * Only FINAL sales count: what the shops and the landlords sold to
     * households is C; a mill's sale to a shop is intermediate. Exports are
     * every sector's sales to the world; imports are every sector's
     * purchases from it, split into the three lines the screen has always
     * shown - food (the shops'), materials (the builders'), raw material
     * (everyone else's).
     */
    public void updateNationalAccounts(double constructionWorkDone,
                                       double governmentServices,
                                       double interest,
                                       double capitalSpending,
                                       double landSales,
                                       double landPurchases,
                                       double propertyTax) {

        var retail = sectors.retail();
        var construction = sectors.construction();
        /*
         * CONSUMPTION IS WHAT HOUSEHOLDS BOUGHT, AND THAT IS MORE THAN ONE
         * SECTOR NOW (2026-09-17).
         *
         * This read Retail alone, which was true for as long as Retail was the
         * only thing a household could buy from. The luxury shops broke it in
         * the worst possible way: their IMPORTS land in net exports, which is
         * in GDP, and their SALES landed nowhere - so a city that took up
         * shopping reported NEGATIVE GDP sixty times over a run, worst at
         * -4,193 with raw imports of 8,636 against exports of 1. The goods
         * arrived and nobody had bought them.
         *
         * Named rather than summed over every sector, because two of the
         * others sell to households and are not goods consumption: Real Estate
         * is the housing line right below, and Automotive's cars go through
         * the market rather than a shop. Anything new that sells over a
         * counter belongs here the day it is written.
         */
        double retailSales = retail.statement().salesToHouseholds
                + sectors.businessServices().statement().salesToHouseholds
                + sectors.luxuryRetail().statement().salesToHouseholds
                // ...and a dinner, which is consumption bought over a counter
                // like the other two. See the note above.
                + sectors.restaurants().statement().salesToHouseholds
                // ...and the drivers' fuel off the refiners' shelf (0.7.62), over
                // the pump's counter: without it a refinery's crude imports would
                // land in net exports with the fuel they became bought by nobody.
                // The world's part of their fuel is in neither C nor the imports.
                // Their petrol since 0.7.76: the only product a household buys - and since 0.7.83 bought
                // at the grocers' pumps (Retail.sellFuel()), so in Retail's sales above, the refiners'
                // a sale to the grocers.
                + sectors.refining().statement().salesToHouseholds;
        double rentPaid = sectors.realEstate().statement().salesToHouseholds;

        /*
         * THIRTEEN GOODS, AND STILL A VOLUME - WHICH IS THE WHOLE POINT.
         *
         * Kilograms of grain do not add to kilograms of fish, so the obvious
         * move is to value each good's stock at its own price and hand the
         * accounts the money. THAT IS THE BUG NationalAccounts.update() WARNS
         * AGAINST IN THE LINES THAT RECEIVE THIS: "a change in PRICE is neither
         * production nor consumption, and measuring the change in value rather
         * than in volume booked every price move as production". Done that way,
         * every wobble in the food market becomes output.
         *
         * So the thirteen are aggregated at FIXED WEIGHTS - each good's world
         * import price, which is a constant of the model and cannot move - to
         * make one volume index that behaves exactly as a count of loaves did.
         * The deflator beside it is what that volume costs in this city today,
         * so the accounts still multiply a change in volume by a price, which
         * is the shape the comment asks for.
         *
         * MATERIALS IS STILL ONE GOOD and is still counted in bricks.
         */
        double foodUnits = 0, foodWrittenOff = 0, foodAtLocal = 0;
        double materialUnits = 0, materialWrittenOff = 0;
        for (Sector s : sectors.all()) {
            for (Good fg : ham.citybuildersim.sectors.Retail.SHELF) {
                double held = s.getStock(fg) + s.getPantry(fg);
                foodUnits      += held * fg.worldImportPrice();
                // ...and what the strike kept of the month's write-offs (0.7.136, batch FX1), at the same weights:
                // the row it read until then had been cleared by strikeSectors() before the accounts are struck,
                // so food's add-back read zero. See NationalAccounts, EVERY TERM ADDS ITS WRITE-OFF BACK.
                foodWrittenOff += s.writtenOffStruck(fg) * fg.worldImportPrice();
                foodAtLocal    += held * Math.max(0, markets.get(fg).getLocalPrice());
            }
            materialUnits += s.getStock(Good.MATERIALS);
            // ...and the plants' shed written off with them (0.7.136), as food's is.
            materialWrittenOff += s.writtenOffStruck(Good.MATERIALS);
        }
        double foodPrice = foodUnits > 0 ? foodAtLocal / foodUnits : 0;
        double materialPrice = markets.get(Good.MATERIALS).getLocalPrice();

        /*
         * AND THE LUXURY SHELF, which is one good counted in pieces and needs
         * no weighting. Summed over every sector rather than off the boutiques
         * for the same reason the two above are: the accounts want the city's
         * stock, not one sector's, and a loop cannot forget a sector that
         * starts holding the good later. See the note in NationalAccounts for
         * why a month of imports read as negative output without this.
         */
        double luxuryUnits = 0, luxuryWrittenOff = 0;
        for (Sector s : sectors.all()) {
            luxuryUnits += s.getStock(Good.LUXURIES) + s.getPantry(Good.LUXURIES);
            // ...and the pieces written off (0.7.136): none while no sector makes them, the rule kept all the same.
            luxuryWrittenOff += s.writtenOffStruck(Good.LUXURIES);
        }
        // At what a piece costs to bring in, not at the local price: a month
        // nobody bid struck "the middle" of a band with no maker in it, and
        // valued the shelf at half of anything anybody paid. See
        // LuxuryRetail.landedCost().
        double luxuryPrice = ham.citybuildersim.sectors.LuxuryRetail.landedCost(
                markets.get(Good.LUXURIES));

        /*
         * ...AND EVERY OTHER GOOD A SECTOR HOLDS (0.7.58): the farms' crops,
         * every sector's vans and the railway's rolling stock, each good's
         * units summed over every sector's stock and pantry, at what one
         * costs to bring in today - see NationalAccounts, EVERY OTHER GOOD A
         * SECTOR HOLDS IS THE FIFTH TERM, for the month it read as -16,056.
         */
        double[] heldUnits = new double[NationalAccounts.HELD.length];
        double[] heldWrittenOff = new double[NationalAccounts.HELD.length];
        double[] heldPrices = new double[NationalAccounts.HELD.length];
        for (int i = 0; i < NationalAccounts.HELD.length; i++) {
            Good g = NationalAccounts.HELD[i];
            for (Sector s : sectors.all()) {
                heldUnits[i] += s.getStock(g) + s.getPantry(g);
                // ...and what went with a yard sold back in the month struck (0.7.133): see NationalAccounts,
                // A YARD SOLD BACK FULL IS WRITTEN OFF, NOT UNPRODUCED. Kept past the strike, which has cleared the rows by now.
                heldWrittenOff[i] += s.writtenOffStruck(g);
            }
            // ...and the city's own crude, its strategic reserve (0.7.85).
            if (g == Good.CRUDE && cityCrudeTonnes > 0) heldUnits[i] += cityCrudeTonnes;
            heldPrices[i] = heldPrice(markets.get(g));
        }

        double exports = 0, rawImports = 0;
        for (Sector s : sectors.all()) {
            exports += s.statement().exports;
            if (s != retail && s != construction) rawImports += s.statement().imports;
        }
        // ...less the bank's upkeep Business Services bought abroad (HL1, 2026-11-11, the review's finding). The rule is the drivers'
        // fuel's, above: what is in no final term is not taken off as an import either. The bank is not the government, so its
        // operating cost is in no G, and nobody buys its output over a counter, so it is in no C; the world's part of it is in
        // neither C nor the imports. The money audit and the balance of payments still see the import, because the cash did leave
        // (the sector's own statement keeps it). The five services' upkeep stays in: it is in G.
        rawImports -= sectors.businessServices().statement().otherInputs
                .getOrDefault(ham.citybuildersim.sectors.BusinessServices.BANK_UPKEEP_SUPPLIES, 0.0);
        // ...and the reserve's crude across the edge, as the strike settled it (0.7.85).
        if (cityCrudeExports > 0) exports += cityCrudeExports;
        if (cityCrudeImports > 0) rawImports += cityCrudeImports;
        // ...and the coal the utility bought abroad and the upkeep it paid abroad (PW1; Game.buyPowerFuel()).
        if (utilityImports > 0) rawImports += utilityImports;
        // ...and the licence the city's own patented works paid abroad, as the strike settled it (R2c-P).
        if (publicIpCharges > 0) rawImports += publicIpCharges;
        double foodImports = retail.statement().imports;
        double materialImports = construction.statement().imports;

        nationalAccounts.update(retailSales, rentPaid,
                constructionWorkDone,
                foodUnits, foodWrittenOff, foodPrice,
                materialUnits, materialWrittenOff, materialPrice,
                luxuryUnits, luxuryWrittenOff, luxuryPrice,
                governmentServices,
                foodImports, materialImports,
                rawImports, exports,
                heldUnits, heldWrittenOff, heldPrices,
                sectors.goldMining().statement().localSales);

        nationalAccounts.updateGovernment(
                getBusinessTax(), getIndustrialTax(), salesTax, totalWageTax,
                utilityIncome, landSales, propertyTax,
                interest, capitalSpending, landPurchases,
                totalContributions, getPensionsPaid(),
                healthcareFees, healthcareBill,
                educationFees, educationBill,
                subsidiesPaid);
        nationalAccounts.setOutsideLines(totalEiPremiums, eiBenefits, studentGrants,
                totalHealthPremiums, studentLoanInterest);
        nationalAccounts.setSafetySpending(safetyBill);
        nationalAccounts.setResearchSpending(getResearchBill());
        nationalAccounts.setTransitLines(transitBill, transitFares);
        nationalAccounts.setFuelDuty(getFuelDuty());
        nationalAccounts.setPortDues(getPortDues());
        nationalAccounts.setCentralBankLines(centralBankRemittance, centralBankInterest);
        nationalAccounts.setFundTransfer(fundTransfer);
        nationalAccounts.setFoodAssistance(foodAssistance);
        nationalAccounts.setCityRepairs(cityRepairsPaid);
        nationalAccounts.setArrearsPaid(arrearsPaidDown);
        nationalAccounts.setReserveCrude(reserveCrudeBought, reserveCrudeSold);
        nationalAccounts.setPublicIpCharges(publicIpCharges);
        setMortgageInsuranceLines();

        GDP = nationalAccounts.getGdp();
    }

    /**
     * What one unit of a held good is counted at (0.7.58): what one costs to
     * bring in this month (GoodsMarket.landedPrice()) - the local price while
     * somebody in the city has it on offer, the import price while nobody
     * does - and the import price, then the local price, when that reads no
     * price at all: a good with no market yet is counted at nothing.
     */
    static double heldPrice(GoodsMarket m) {
        if (m == null) return 0;
        double p = m.landedPrice();
        if (!(p > 0) || !Double.isFinite(p)) p = m.importPrice();
        if (!(p > 0) || !Double.isFinite(p)) p = m.getLocalPrice();
        return p > 0 && Double.isFinite(p) ? p : 0;
    }

    /**
     * The month's strike, with the debt's two lines (CD3): the discount the
     * city's paper amortised (DebtManager.getAmortisedBooked()), which is the
     * non-cash part of the budget's interest, and the gain on paper retired in
     * the window. `interestPaid` is the cash coupons, as before; the budget's
     * interest is that and the amortisation together
     * (NationalAccounts.getInterestExpense()).
     */
    public void refreshGovernmentAccounts(double landSales, double capitalSpending,
                                          double landPurchases, double interestPaid,
                                          double interestNotCash, double retiredGain) {
        refreshGovernmentAccounts(landSales, capitalSpending, landPurchases, interestPaid);
        nationalAccounts.setDebtBooks(interestNotCash, retiredGain);
    }

    /**
     * ...and the inflation uplift on linked bonds (CD5): the month's indexation booked
     * (DebtManager.getUpliftBooked()), an expense that is not cash, and the part of it paid in cash
     * in a linker's last month (getUpliftPaid()). `interestPaid` is then the cash coupons LESS the uplift
     * paid, which is the uplift line's and not the interest's
     * (NationalAccounts.getInflationUplift()).
     */
    public void refreshGovernmentAccounts(double landSales, double capitalSpending,
                                          double landPurchases, double interestPaid,
                                          double interestNotCash, double retiredGain,
                                          double inflationUplift, double upliftPaid) {
        refreshGovernmentAccounts(landSales, capitalSpending, landPurchases, interestPaid, interestNotCash, retiredGain);
        nationalAccounts.setInflationUplift(inflationUplift, upliftPaid);
    }

    /**
     * Repopulates the government's revenue and expenditure block after a
     * load, and nothing else - running the whole measure would be running
     * a month of the economy with the calendar standing still.
     *
     * It leaves the debt's two lines (CD3) alone: the load path's floor has
     * no month of the paper's books to re-derive them from, and the saved
     * block that replaces it carries them. The strike is the six-argument
     * overload above.
     */
    public void refreshGovernmentAccounts(double landSales, double capitalSpending,
                                          double landPurchases, double interestPaid) {
        getTaxIncome();
        nationalAccounts.updateGovernment(
                getBusinessTax(), getIndustrialTax(), salesTax, totalWageTax,
                utilityIncome, landSales, getTotalPropertyTax(),
                interestPaid, capitalSpending, landPurchases,
                totalContributions, getPensionsPaid(),
                healthcareFees, healthcareBill,
                educationFees, educationBill,
                subsidiesPaid);
        nationalAccounts.setOutsideLines(totalEiPremiums, eiBenefits, studentGrants,
                totalHealthPremiums, studentLoanInterest);
        nationalAccounts.setSafetySpending(safetyBill);
        nationalAccounts.setResearchSpending(getResearchBill());
        nationalAccounts.setTransitLines(transitBill, transitFares);
        nationalAccounts.setFuelDuty(getFuelDuty());
        nationalAccounts.setPortDues(getPortDues());
        nationalAccounts.setCentralBankLines(centralBankRemittance, centralBankInterest);
        nationalAccounts.setFundTransfer(fundTransfer);
        nationalAccounts.setFoodAssistance(foodAssistance);
        nationalAccounts.setCityRepairs(cityRepairsPaid);
        nationalAccounts.setArrearsPaid(arrearsPaidDown);
        nationalAccounts.setReserveCrude(reserveCrudeBought, reserveCrudeSold);
        nationalAccounts.setPublicIpCharges(publicIpCharges);
        setMortgageInsuranceLines();
    }

    /**
     * THE MORTGAGE INSURANCE'S TWO BUDGET LINES (0.7.11), off the lender's
     * month: the premiums on the mortgages written, which the treasury took
     * as each was written, and the claims - what the month's write-downs took
     * off insured mortgages, which the treasury paid the bank whole, a claim
     * being a promise (TreasuryLine.MORTGAGE_INSURANCE_CLAIMS). Not in
     * getTaxIncome() or getExpenses(), for the central bank's lines' reason:
     * Game moves the cash where they happen.
     */
    private void setMortgageInsuranceLines() {
        nationalAccounts.setMortgageInsuranceLines(businessDebtManager.getPremiumsThisMonth(),
                businessDebtManager.getInsuredWrittenOffThisMonth());
    }

    public double getLastFoodVolume() { return nationalAccounts.getLastFoodVolume(); }

    /**
     * A NEW SLOT RATHER THAN A CHANGED ONE, because slot 11 changed SCALE.
     *
     * It counted units of FOOD until 2026-09-15 and holds a thirteen-good
     * volume index after it - still a volume, but weighted, so an old file's
     * loaf count read into it would put one month's inventory investment out
     * by the weighting. The index goes in a new slot at the tail and a file
     * without it reads zero, which is exactly the fallback a pre-13-slot file
     * already had.
     */
    public void restoreNationalAccounts(double[] a) {
        if (a == null || a.length < 11) return;
        boolean hasUnits = a.length >= 13;
        boolean hasFoodValue = a.length >= 14;
        /*
         * SLOT 14 IS THE LUXURY SHELF, appended the day the good was written
         * (2026-09-17) and read as zero by every file without it - which is
         * every file older than the sector, and those cities held none. Same
         * tail-append the food index got in slot 13, and for the same reason:
         * a reloaded city that thinks last month's stock was zero counts its
         * whole stockroom as this month's production.
         */
        boolean hasLuxury = a.length >= 15;
        nationalAccounts.restore(a[0], hasFoodValue ? a[13] : 0,
                a[2], a[3], a[4], a[5], a[6], a[7], a[8], a[9], a[10],
                hasUnits ? a[12] : 0, hasLuxury ? a[14] : 0, hasUnits);
        /*
         * SLOTS 15 ON ARE THE OTHER GOODS HELD (0.7.58), one each in
         * NationalAccounts.HELD's order. A file without them - every file
         * older than the term - leaves the baseline unknown, and the first
         * month books no change in them rather than every fleet in the city.
         */
        int heldAt = 15, held = Math.min(NationalAccounts.HELD.length, a.length - heldAt);
        // ...the three a 0.7.58-0.7.61 file carries, without FUEL's (0.7.62): see restoreHeld(); a
        // 0.7.62-0.7.75 file's FUEL is PETROL's and DIESEL's by now (FuelSplit, 0.7.76).
        nationalAccounts.restoreHeld(held >= NationalAccounts.HELD_BEFORE_FUEL
                ? java.util.Arrays.copyOfRange(a, heldAt, heldAt + held) : null);
        int valuablesAt = heldAt + NationalAccounts.HELD.length;
        nationalAccounts.restoreValuables(a.length > valuablesAt ? a[valuablesAt] : 0);
        // ...and the slot after it, the homes' power in C (PW8): a file without it read none, and had none.
        nationalAccounts.restoreHomesPower(a.length > valuablesAt + 1 ? a[valuablesAt + 1] : 0);
    }

    /** The homes' power the month's settlement billed, into the month's C (PW8, REV-PW8 P1-3; NationalAccounts.bookHomesPower()). */
    public void bookHomesPower(double billed) { nationalAccounts.bookHomesPower(billed); }

    public double[] getNationalAccountsState() {
        double[] base = new double[] {
            nationalAccounts.getGdp(),
            nationalAccounts.getLastFoodVolume(),
            nationalAccounts.getConsumptionGoods(),
            nationalAccounts.getConsumptionHousing(),
            nationalAccounts.getInvestmentConstruction(),
            nationalAccounts.getInvestmentInventories(),
            nationalAccounts.getGovernment(),
            nationalAccounts.getImportsFood(),
            nationalAccounts.getImportsMaterials(),
            nationalAccounts.getImportsRawMaterial(),
            nationalAccounts.getExports(),
            nationalAccounts.getLastFoodVolume(),
            nationalAccounts.getLastMaterialUnits(),
            nationalAccounts.getLastFoodVolume(),    // slot 13 - see restoreNationalAccounts()
            nationalAccounts.getLastLuxuryUnits()     // slot 14 - and the same note
        };
        // ...and slots 15 on, the other goods held (0.7.58), in HELD's order.
        double[] held = nationalAccounts.getLastHeldUnits();
        double[] out = java.util.Arrays.copyOf(base, base.length + held.length + 2);
        System.arraycopy(held, 0, out, base.length, held.length);
        out[base.length + held.length] = nationalAccounts.getInvestmentValuables();
        out[base.length + held.length + 1] = nationalAccounts.getConsumptionPower();   // PW8
        return out;
    }

    double[] governmentMonthToSave()          { return nationalAccounts.governmentToSave(); }

    void restoreGovernmentMonth(double[] m) {
        nationalAccounts.restoreGovernment(m);
        // The rebuild used today's dials. The next settlement takes the amounts the completed payroll owed.
        totalWageTax = nationalAccounts.getTaxWage();
        totalContributions = nationalAccounts.getContributions();
        totalEiPremiums = nationalAccounts.getEiPremiums();
        totalHealthPremiums = nationalAccounts.getHealthPremiums();
        subsidiesPaid = nationalAccounts.getSubsidies();
    }

    public double getMonthGdp() { return nationalAccounts.getGdp(); }

    /**
     * A month of output over the last twelve (GDV2): NationalAccounts.getAnnualisedGdp() over twelve - the year the strip
     * shows and the city's debt is set against, a younger city's scaled up to a year. What every model reader of GDP
     * takes: the debt's price (Game.priceTheDebtMarket(), Borrowing), the bond buyers (Auction, BondMarket, Buyback,
     * through the readings), the hot money (CapitalFlows) and the foreign accounts (ForeignAccounts.takeMonth()).
     * WHY (GDV1, docs/studies/GDV1.md): they read the one month, getMonthGdp(), times twelve, and a grown city's GDP
     * swings 19% a month on its builders' bursts, so a burst that put 40% on a month made the city look 40% richer to
     * all of them that month. A debt ratio is set against a year of output: a calendar year's GDP for the EU's deficit
     * and debt (Eurostat, EDP), the sum of the last four quarters for a quarterly ratio (Eurostat, quarterly government
     * debt). The cost, accepted: a trailing year lags a fast-growing city (10% a month reads about 38% under its pace).
     */
    public double getMonthGdpOverYear() { return nationalAccounts.getAnnualisedGdp() / 12; }
    public double getYearGdp()  { return yearGDP; }
    public double getGDP()      { return GDP; }
    /** The income rate - the three income taxes together, TaxPolicy.getIncomeTaxRate(): the profit rate once they have parted (0.7.4). */
    public double getTaxRate()  { return taxPolicy.getIncomeTaxRate(); }

    public void setPreviousGdp(HistorySave historySave, int currentMonth) {
        yearGDP = nationalAccounts.getAnnualGdp();
        if (yearGDP == 0) {
            yearGDP = GDP;
            // Called after this month's accounts close, before its graph point is recorded.
            for (double value : historySave.monthlyWindow("gdp", currentMonth - 1, YearBook.MONTHS_A_YEAR - 1))
                if (!Double.isNaN(value)) yearGDP += value;
        }
    }

    /* ===================================================================
       CONVENIENCES - the prices the screens and the harnesses ask for by name
       =================================================================== */

    /** What one person-month of food costs the shops at today's market prices. */
    public double getFoodLocalPrice() { return sectors.retail().getFoodPrice(); }
    public double getIronLocalPrice() { return markets.get(Good.IRON).getLocalPrice(); }

    /** Every warehouse and shelf of food in the city, in KILOGRAMS across the thirteen. */
    public long getFoodUnitsHeld() {
        double kg = 0;
        for (Sector s : sectors.all()) {
            for (Good fg : ham.citybuildersim.sectors.Retail.SHELF) kg += s.getStock(fg) + s.getPantry(fg);
        }
        return (long) Math.floor(kg);
    }

    /* ===================================================================
       SAVE AND RESTORE
       =================================================================== */

    public List<SectorState> getSectorStates()          { return sectors.toState(); }
    public void restoreSectorStates(List<SectorState> s) { sectors.restore(s); pushBalanceSheetInputs(); }

    /** The month's bills back over the rebuild's re-derivation, and the total they add to. */
    public void restoreSectorBills(List<SectorState> saved) {
        if (saved == null) return;
        totalPropertyTax = 0;
        for (SectorState st : saved) {
            if (st == null) continue;
            Sector s = sectors.byKey(st.key);
            if (s == null) continue;
            s.restoreBills(st);
            propertyTaxBySector.put(s.key(), s.getPropertyTaxExpense());
            maintenanceBySector.put(s.key(), s.getMaintenanceExpense());
            totalPropertyTax += s.getPropertyTaxExpense();
        }
    }
    public List<Markets.State> getMarketStates()        { return markets.toState(); }
    public void restoreMarketStates(List<Markets.State> s) { markets.restore(s); }

    public SalesTaxLedger.State getSalesTaxState()      { return salesTaxLedger.toState(); }

    /** The month's VAT back, AND the total that came out of it - one fact. */
    public boolean restoreSalesTaxState(SalesTaxLedger.State state) {
        if (!salesTaxLedger.restore(state)) return false;
        salesTax = salesTaxLedger.getTotalRemitted();
        return true;
    }

    /* ===================================================================
       PRINTERS, RESET, THE REFORM
       =================================================================== */

    public void printWageTaxInfo() {
        System.out.printf("\nTOTAL WAGE TAX INCOME: %s%n", Currency.writing().write(formatter.format(totalWageTax)));
    }

    /** The financial report the Reports setting prints each month; its GDP lines read what the screens show (GDV2, REV-GDV2 10): the month, the year (NationalAccounts.getAnnualisedGdp()) and per person over the year's people (Game.getGdpPerPerson(), handed in). */
    public void printCityStats(double gdpPerPerson) {
        System.out.println("\n====================== CITY FINANCIAL REPORT ======================");
        double totalRev = getBusinessTax() + getIndustrialTax() + salesTax + totalWageTax;
        System.out.println("\n--------------------------- REVENUES ---------------------------");
        System.out.printf("Business Tax Revenue:        %s%n", Currency.writing().write(formatter.format(getBusinessTax()) + " Thousand"));
        System.out.printf("Industrial Tax Revenue:      %s%n", Currency.writing().write(formatter.format(getIndustrialTax()) + " Thousand"));
        System.out.printf("Sales Tax Revenue:           %s%n", Currency.writing().write(formatter.format(salesTax) + " Thousand"));
        System.out.printf("Wage Tax Revenue:            %s%n", Currency.writing().write(formatter.format(totalWageTax) + " Thousand"));
        if (utilityIncome >= 0) {
            System.out.printf("Municipal Services Profit:    %s%n", Currency.writing().write(formatter.format(utilityIncome) + " Thousand"));
            totalRev += utilityIncome;
        }
        System.out.println("---------------------------------------------------------------");
        System.out.printf("TOTAL GOVERNMENT REVENUE:    %s%n", Currency.writing().write(formatter.format(totalRev) + " Thousand"));
        double totalExp = 0;
        System.out.println("\n--------------------------- EXPENSES ---------------------------");
        if (utilityIncome < 0) {
            System.out.printf("Municipal Services Loss:      %s%n", Currency.writing().write(formatter.format(utilityIncome) + " Thousand"));
            totalExp -= utilityIncome;
        }
        System.out.printf("Debt Interest Payments:      %s%n", Currency.writing().write(formatter.format(interest) + " Thousand"));
        totalExp += interest;
        System.out.println("---------------------------------------------------------------");
        System.out.printf("TOTAL GOVERNMENT EXPENSES:   %s%n", Currency.writing().write(formatter.format(totalExp) + " Thousand"));
        System.out.println("\n----------------------- BUDGET BALANCE ------------------------");
        System.out.printf("Monthly Budget Balance:      %s%n", Currency.writing().write(formatter.format(totalRev - totalExp) + " Thousand"));
        System.out.println("\n--------------------- ECONOMIC INDICATORS ---------------------");
        double year = nationalAccounts.getAnnualisedGdp();
        System.out.printf("Monthly GDP:                 %s%n", Currency.writing().write(formatter.format(getMonthGdp()) + " Thousand"));
        System.out.printf("Annualized GDP:              %s%n", Currency.writing().write(formatter.format(year) + " Thousand"));
        if (gdpPerPerson > 0) {
            System.out.printf("GDP per Capita:              %s%n", Currency.writing().write(formatter.format(gdpPerPerson * 1000)));
        }
        System.out.println(debtToGdpLine(debt, year));
        System.out.println("================================================================\n");
    }

    /** The report's debt-to-GDP line: a dash, not "NaN%", while there is no GDP to divide by (months 1 and 2). */
    static String debtToGdpLine(double debt, double yearGdp) {
        double ratio = debt / yearGdp * 100;
        return "Debt-to-GDP Ratio:           " + (Double.isFinite(ratio) ? String.format("%.2f%%", ratio) : "—");
    }

    public void resetEconomyManager() {
        cash = 0;
        totalJobs = 0;
        population = 0;
        households = 0;
        totalWageTax = 0;
        interest = 0;
        foreignInterest = 0;
        totalWage = 0;
        totalPropertyTax = 0;
        salesTax = 0;
        cityCrudeTonnes = cityCrudeImports = cityCrudeExports = 0;
        utilityImports = 0;
        publicIpCharges = 0;
        sectors.reset();
        markets.reset();
        salesTaxLedger.reset();
    }

    private static final NumberFormat formatter = NumberFormat.getNumberInstance(Locale.CANADA);

    static {
        formatter.setMaximumFractionDigits(2);
        formatter.setMinimumFractionDigits(0);
    }

    /**
     * Every figure the economy manager holds, and every sector and market
     * under it, in the new unit. The markets first: the price a month was
     * traded at and their copy of the exchange rate both move, or the
     * national accounts value the change in the food warehouse at a hundred
     * times the right price for one month and book it as production.
     */
    public void redenominate(double scale) {
        cash *= scale;
        landPricePerSqFt *= scale;
        foothillPricePerSqFt *= scale;
        steepPricePerSqFt *= scale;
        // ...and the statements' reads at the last push (0.7.75): money moves, square feet and units do not.
        for (double[][] m : debtMovedAtSheet.values()) for (double[] row : m) for (int i = 0; i < row.length; i++) row[i] *= scale;
        for (double[][] schedule : debtByKind.values()) {
            scaleArray(schedule[BusinessDebtManager.OWED], scale);
            scaleArray(schedule[BusinessDebtManager.WITHIN_YEAR], scale);
            scaleArray(schedule[BusinessDebtManager.WITHIN_FIVE], scale);
        }
        for (double[] amounts : interestByKind.values()) scaleArray(amounts, scale);
        for (double[] v : valuedAt.values()) { v[1] *= scale; v[3] *= scale; }
        for (double[] v : valuedByClass.values()) { v[3] *= scale; v[4] *= scale; v[5] *= scale; }
        totalPropertyTax *= scale;
        totalBankTax *= scale;
        totalWageTax *= scale;
        interest *= scale;
        foreignInterest *= scale;
        totalWage *= scale;
        cityCrudeImports *= scale;
        utilityImports *= scale;
        cityCrudeExports *= scale;
        GDP *= scale;
        yearGDP *= scale;
        salesTax *= scale;
        utilityIncome *= scale;
        debt *= scale;
        marginalHousingCost *= scale;
        healthcareBill *= scale;   healthcareFees *= scale;
        educationBill  *= scale;   educationFees  *= scale;
        safetyBill     *= scale;
        researchPayroll *= scale;  researchCosts *= scale;
        subsidiesPaid  *= scale;
        totalContributions *= scale;
        totalEiPremiums *= scale;  eiBenefits *= scale;  studentGrants *= scale;
        totalHealthPremiums *= scale;  studentLoanInterest *= scale;
        centralBankRemittance *= scale;  centralBankInterest *= scale;
        fundTransfer *= scale;
        foodAssistance *= scale;
        cityRepairsPaid *= scale;  arrearsPaidDown *= scale;
        reserveCrudeBought *= scale;  reserveCrudeSold *= scale;
        publicIpCharges *= scale;
        // ...and the month's transit wages and fares (B6, 0.7.47): the next
        // month bills the households last month's fares (Game.startOfMonthUpdate,
        // households.setTransitFares()), and in the old unit a reform by a
        // thousand billed every working row a thousand times its ride.
        transitBill *= scale;
        transitUpkeep *= scale;
        transitFares *= scale;
        exchangeRate *= scale;
        struckRate *= scale;   // the D$ the goods are struck at is a rate in today's unit too (AN1)
        pricePerWatt *= scale;
        pricePerWattIndustry *= scale;
        pricePerWattWorks *= scale;
        pricePerWaterUnit *= scale;
        scaleArray(wageRates, scale);
        scaleArray(staffedWagePerType, scale);
        propertyTaxBySector.replaceAll((k, v) -> v * scale);
        maintenanceBySector.replaceAll((k, v) -> v * scale);
        maintenanceBillTotal *= scale;
        cityMaintenanceBill *= scale;
        bankMaintenanceBill *= scale;
        equityRaised.replaceAll((k, v) -> v * scale);
        dividendsPaid.replaceAll((k, v) -> v * scale);
        sharesBoughtBack.replaceAll((k, v) -> v * scale);
        stolen.replaceAll((k, v) -> v * scale);
        depositInterestPaid.replaceAll((k, v) -> v * scale);
        overdraftForgivenBySector.replaceAll((k, v) -> v * scale);
        overdraftForgivenThisMonthBySector.replaceAll((k, v) -> v * scale);
        overdraftForgivenThisMonth *= scale;

        taxPolicy.redenominate(scale);
        markets.redenominate(scale);
        sectors.redenominate(scale);
        businessDebtManager.redenominate(scale);
        salesTaxLedger.redenominate(scale);
        nationalAccounts.redenominate(scale);
    }

    private static void scaleArray(double[] values, double scale) {
        if (values == null) return;
        for (int i = 0; i < values.length; i++) values[i] *= scale;
    }
}
