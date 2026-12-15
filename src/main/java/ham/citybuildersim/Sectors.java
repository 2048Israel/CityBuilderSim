package ham.citybuildersim;

import ham.citybuildersim.sectors.Agriculture;
import ham.citybuildersim.sectors.Automotive;
import ham.citybuildersim.sectors.LuxuryRetail;
import ham.citybuildersim.sectors.Restaurants;
import ham.citybuildersim.sectors.BusinessServices;
import ham.citybuildersim.sectors.CementConcrete;
import ham.citybuildersim.sectors.CoalMining;
import ham.citybuildersim.sectors.Construction;
import ham.citybuildersim.sectors.CopperMining;
import ham.citybuildersim.sectors.CopperRefining;
import ham.citybuildersim.sectors.FoodIndustry;
import ham.citybuildersim.sectors.Forestry;
import ham.citybuildersim.sectors.FoodProcessing;
import ham.citybuildersim.sectors.HeavyIndustry;
import ham.citybuildersim.sectors.Manufacturing;
import ham.citybuildersim.sectors.Materials;
import ham.citybuildersim.sectors.Mining;
import ham.citybuildersim.sectors.Oil;
import ham.citybuildersim.sectors.Quarrying;
import ham.citybuildersim.sectors.Freight;
import ham.citybuildersim.sectors.RealEstate;
import ham.citybuildersim.sectors.Refining;
import ham.citybuildersim.sectors.Retail;
import ham.citybuildersim.sectors.WoodProducts;
import ham.citybuildersim.sectors.GoldMining;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Every sector in the city, in one order, by one name.
 *
 * THE REGISTRY. A sector is added here and nowhere else: the credit desk,
 * the register, the exchange, the savings abroad, the tax policy, the VAT,
 * the books, the audit, the screens and the save all enumerate this list.
 * Until 2026-09-11 the same six were named in eleven loops in
 * EconomyManager, a six-way switch in SectorBooks, thirteen enumerations in
 * UserInterface and a hundred and ninety reaches in the harnesses - see
 * claude/the-sector-template.md.
 *
 * THE ORDER IS THE ORDER. Equity's company index, the households' share
 * arrays and the audit's pool list all follow it, so a sector goes on the
 * END like a BuildingType. The first six are the six the game had, in the
 * order BusinessDebtManager.SECTORS listed them; Materials is the seventh
 * (Jerus: "a seventh sector"), Business Services the eighth and Manufacturing
 * the ninth - the two whose customer is not in the city - and Agriculture the
 * tenth, which is the only one whose cost is the ground it stands on.
 *
 * THE UNUSUAL ONES have typed accessors, because the households pay rent to
 * one and buy groceries from another, the city hands its build orders to a
 * third, and the two export sectors each answer a question no other sector
 * can. Everything else reaches a sector by name.
 */
public final class Sectors {

    /**
     * The names, in the order, known before any instance exists - for the
     * things that size an array by the count at construction (Equity's
     * company list, the households' share cells) and cannot wait for a
     * registry to be built. The constructor checks the instances match.
     */
    public static final String RETAIL = "Retail", REAL_ESTATE = "Real Estate", INDUSTRY = "Industry",
            CONSTRUCTION = "Construction", HEAVY_INDUSTRY = "Heavy Industry", MINING = "Mining",
            MATERIALS = "Materials", BUSINESS_SERVICES = "Business Services",
            MANUFACTURING = "Manufacturing", AGRICULTURE = "Agriculture",
            FOOD_PROCESSING = "Food Processing", FREIGHT = "Freight",
            AUTOMOTIVE = "Automotive", LUXURY_RETAIL = "Luxury Retail",
            RESTAURANTS = "Restaurants", OIL = "Oil", REFINING = "Refining",
            // ...and the materials chains' new industries (0.7.126, batch I6; Jerus's Q21, 2026-10-08: iron, coal, stone, copper, wood).
            COAL_MINING = "Coal Mining",
            // ...stone's two (0.7.131, batch I7): the quarries, and the kilns and cement plants.
            QUARRYING = "Quarrying", CEMENT_CONCRETE = "Cement & Concrete",
            // ...copper's two (0.7.133, batch I8): the mines and leach plants, and the smelters, refineries and rod mills.
            COPPER_MINING = "Copper Mining", COPPER_REFINING = "Copper Refining",
            // ...and wood's first (0.7.138, batch I9): the crews that cut the forest, and the plantations they plant.
            FORESTRY = "Forestry",
            // ...and its second (0.7.140, batch I10): the sawmills, the panel, pulp, paper and pellet mills.
            WOOD_PRODUCTS = "Wood Products",
            GOLD_MINING = "Gold Mining";

    /*
     * ON THE END, AND IT HAS TO STAY THAT WAY - but for a softer reason than
     * BuildingType's. Nothing is saved by this array's INDEX: SectorState is
     * keyed by name, Equity.COMPANIES is built from these strings and the
     * household cells carry the company names beside their holdings, so a save
     * written by the ten-sector build restores into the eleven-sector one with
     * the new sector simply empty. What order does decide is the order every
     * screen and every loop walks the sectors in, and appending keeps that
     * stable for anybody reading a saved run beside a live one.
     */
    public static final String[] KEYS = {
        RETAIL, REAL_ESTATE, INDUSTRY, CONSTRUCTION, HEAVY_INDUSTRY, MINING, MATERIALS,
        BUSINESS_SERVICES, MANUFACTURING, AGRICULTURE, FOOD_PROCESSING, FREIGHT, AUTOMOTIVE,
        LUXURY_RETAIL, RESTAURANTS,
        // ...and fuel (0.7.62, batch K; spec-land 2.7): the wells, then the refinery.
        OIL, REFINING,
        // ...and the materials chains' new industries, in Q21's order (0.7.126, batch I6; spec-materials 2.1): coal first.
        COAL_MINING,
        // ...then stone's (0.7.131, batch I7): the quarries, then the kilns and cement plants that burn their limestone.
        QUARRYING, CEMENT_CONCRETE,
        // ...then copper's (0.7.133, batch I8): the mines, then the works that smelt, refine and roll their copper.
        COPPER_MINING, COPPER_REFINING,
        // ...then wood's (0.7.138, batch I9): the crews on the forest the law lets them cut, then (0.7.140, batch I10) the mills
        // that saw, press, pulp and pellet their logs.
        FORESTRY, WOOD_PRODUCTS, GOLD_MINING
    };

    private final List<Sector> all = new ArrayList<>();
    private final Map<String, Sector> byKey = new LinkedHashMap<>();

    private final Retail retail;
    private final RealEstate realEstate;
    private final FoodIndustry industry;
    private final Construction construction;
    private final HeavyIndustry heavyIndustry;
    private final Mining mining;
    private final Materials materials;
    private final BusinessServices businessServices;
    private final Manufacturing manufacturing;
    private final Agriculture agriculture;
    private final FoodProcessing foodProcessing;
    private final Freight freight;
    private final Automotive automotive;
    private final LuxuryRetail luxuryRetail;
    private final Restaurants restaurants;
    private final Oil oil;
    private final Refining refining;
    private final CoalMining coalMining;
    private final Quarrying quarrying;
    private final CementConcrete cementConcrete;
    private final CopperMining copperMining;
    private final CopperRefining copperRefining;
    private final Forestry forestry;
    private final WoodProducts woodProducts;
    private final GoldMining goldMining;

    public Sectors(BuildingManager buildings, Markets markets) {
        retail = add(new Retail(), buildings, markets);
        realEstate = add(new RealEstate(), buildings, markets);
        industry = add(new FoodIndustry(), buildings, markets);
        construction = add(new Construction(), buildings, markets);
        heavyIndustry = add(new HeavyIndustry(), buildings, markets);
        mining = add(new Mining(), buildings, markets);
        materials = add(new Materials(), buildings, markets);
        businessServices = add(new BusinessServices(), buildings, markets);
        manufacturing = add(new Manufacturing(), buildings, markets);
        agriculture = add(new Agriculture(), buildings, markets);
        foodProcessing = add(new FoodProcessing(), buildings, markets);
        freight = add(new Freight(), buildings, markets);
        automotive = add(new Automotive(), buildings, markets);
        luxuryRetail = add(new LuxuryRetail(), buildings, markets);
        restaurants = add(new Restaurants(), buildings, markets);
        oil = add(new Oil(), buildings, markets);
        refining = add(new Refining(), buildings, markets);
        coalMining = add(new CoalMining(), buildings, markets);
        quarrying = add(new Quarrying(), buildings, markets);
        cementConcrete = add(new CementConcrete(), buildings, markets);
        copperMining = add(new CopperMining(), buildings, markets);
        copperRefining = add(new CopperRefining(), buildings, markets);
        forestry = add(new Forestry(), buildings, markets);
        woodProducts = add(new WoodProducts(), buildings, markets);
        goldMining = add(new GoldMining(), buildings, markets);

        if (all.size() != KEYS.length) throw new IllegalStateException("Sectors.KEYS is out of step");
        for (int i = 0; i < KEYS.length; i++) {
            if (!all.get(i).key().equals(KEYS[i])) {
                throw new IllegalStateException("Sectors.KEYS[" + i + "] is " + KEYS[i]
                        + " but the registry has " + all.get(i).key());
            }
        }
    }

    private <T extends Sector> T add(T sector, BuildingManager buildings, Markets markets) {
        if (byKey.containsKey(sector.key())) {
            throw new IllegalStateException("two sectors named " + sector.key());
        }
        sector.attach(buildings, markets);
        all.add(sector);
        byKey.put(sector.key(), sector);
        return sector;
    }

    public List<Sector> all()   { return Collections.unmodifiableList(all); }
    public int size()           { return all.size(); }
    public Sector get(int i)    { return all.get(i); }

    /** The sector with this saved name, or null - a name from a save this build does not have loses that line, not the load. */
    public Sector byKey(String key) { return key == null ? null : byKey.get(key); }

    /** The posts per job type the sectors run past their buildings' (R0c, the horse form; Sector.postsPastBuildings()), summed: null while none does. */
    public long[] postsPastBuildings() {
        long[] total = null;
        for (Sector s : all) {
            long[] past = s.postsPastBuildings();
            if (past == null) continue;
            if (total == null) total = new long[past.length];
            for (int i = 0; i < past.length && i < total.length; i++) total[i] += past[i];
        }
        return total;
    }

    public int indexOf(String key) {
        for (int i = 0; i < all.size(); i++) if (all.get(i).key().equals(key)) return i;
        return -1;
    }

    /** The keys, in order. The same strings BusinessDebtManager, Equity and OutwardInvestment are keyed by. */
    public String[] keys() {
        String[] out = new String[all.size()];
        for (int i = 0; i < out.length; i++) out[i] = all.get(i).key();
        return out;
    }

    public Retail retail()               { return retail; }
    public RealEstate realEstate()       { return realEstate; }
    public FoodIndustry industry()       { return industry; }
    public Construction construction()   { return construction; }
    public HeavyIndustry heavyIndustry() { return heavyIndustry; }
    public Mining mining()               { return mining; }
    public Materials materials()         { return materials; }

    /**
     * Typed, unlike the rest of the ordinary six, because the labour market and
     * the playtest both want to ask it a question no other sector answers: what
     * share of what the world pays is going out in wages. See BusinessServices.
     */
    public BusinessServices businessServices() { return businessServices; }

    /**
     * Typed for the same reason, and for one more: it is the only sector that
     * BUYS a traded good another sector makes, so the mills' screen and the
     * playtest both want to ask it what it is paying for steel. See
     * Manufacturing.
     */
    public Manufacturing manufacturing() { return manufacturing; }

    /**
     * Typed, because the fields answer a question no other sector can: what
     * share of its own dinner the city grows, and what the ground under it is
     * costing. See Agriculture.
     */
    public Agriculture agriculture() { return agriculture; }

    /**
     * Typed, because it is the second sector that BUYS a traded good another
     * sector makes - the Livestock Farm's meat - so the farms' screen and the
     * playtest both want to ask it what it is paying for it. See FoodProcessing.
     */
    public FoodProcessing foodProcessing() { return foodProcessing; }

    /**
     * The Freight sector, the railway's slot (FR2, 2026-10-18). Typed, and for
     * a reason none of the others have: it is the only sector whose price is a
     * fact about every OTHER sector's trade. Game hands it the month at the top
     * of the month, the income statements are billed from it, the road network
     * is relieved by it and the import and export bands move with it. See
     * sectors.Freight.
     */
    public Freight freight() { return freight; }

    /**
     * Typed, because it is the only sector that buys what Manufacturing makes,
     * and the mills' screen and the planner both want to ask what the parts are
     * costing. The same reason Manufacturing and Food Processing are typed.
     * See sectors.Automotive.
     */
    public Automotive automotive() { return automotive; }

    /** ...and the shops that sell the city its watches. See LuxuryRetail. */
    public LuxuryRetail luxuryRetail() { return luxuryRetail; }

    /** ...and the kitchens, which sell the city its own food cooked. See Restaurants. */
    public Restaurants restaurants() { return restaurants; }

    /**
     * Typed, as Mining is, because the ground is its limit: the wells ask the
     * land for the oil they lift, and the refinery's crude comes from them
     * first (0.7.62). See sectors.Oil.
     */
    public Oil oil() { return oil; }

    /** ...and the refinery, whose tanks the drivers and the railway draw their fuel from before the world (0.7.62). See sectors.Refining. */
    public Refining refining() { return refining; }

    /** ...and the coal mines (0.7.126, batch I6), whose two coals come off one flow - the surface mines', and the underground mines' raw coal through the preparation plants. See sectors.CoalMining. */
    public CoalMining coalMining() { return coalMining; }

    /** ...and the quarries (0.7.131, batch I7), whose limestone the kilns and furnaces buy and the rest sells as aggregate. See sectors.Quarrying. */
    public Quarrying quarrying() { return quarrying; }

    /** ...and the kilns and cement plants (0.7.131, batch I7), which burn limestone into lime and cement. See sectors.CementConcrete. */
    public CementConcrete cementConcrete() { return cementConcrete; }

    /** ...and the copper mines (0.7.133, batch I8): a sulphide field's concentrate floated at the mine, an oxide field's cathode leached there. See sectors.CopperMining. */
    public CopperMining copperMining() { return copperMining; }

    /** ...and the smelters, refineries and rod mills (0.7.133, batch I8), which take the mines' concentrate and the city's old copper to cathode and rod. See sectors.CopperRefining. */
    public CopperRefining copperRefining() { return copperRefining; }

    /** ...and the forest's crews (0.7.138, batch I9), who cut the forest the law lets them and plant on its zone - and sell the wood a building clears. */
    public Forestry forestry() { return forestry; }

    /** ...and the mills (0.7.140, batch I10), which saw, press, pulp and pellet the crews' logs, their chips and pulp to their own mills first. See sectors.WoodProducts. */
    public WoodProducts woodProducts() { return woodProducts; }
    public GoldMining goldMining() { return goldMining; }

    /** The city, handed to every sector once it exists. */
    public void attachGame(Game game) {
        for (Sector s : all) s.attachGame(game);
    }

    /** The sector that owns a building, or null for the city's own. */
    public Sector ownerOf(BuildingsTemplate t) {
        return t == null ? null : byKey(t.getSector());
    }

    /* ------------------------------ the loops ------------------------------ */

    public double totalCash() {
        double total = 0;
        for (Sector s : all) total += s.getCash();
        return total;
    }

    public double totalPayroll() {
        double total = 0;
        for (Sector s : all) total += s.getPayroll();
        return total;
    }

    /* ----------------------- the month across the edge, by good ----------------------- */

    /** The name the households' own imports are kept under among a good's buyers: the cars they buy from the world (Game.getHouseholdCarImports()). */
    public static final String HOUSEHOLDS = "Households";

    /** ...and the city's, among crude's buyers and sellers: its strategic reserve (0.7.85; StrategicReserve). */
    public static final String CITY = "City";

    /** ...and the power plants', among their fuels' buyers and the services: the coal from the world and the upkeep abroad (PW1; Game.buyPowerFuel()). */
    public static final String UTILITY = "Utility";

    /**
     * One good across the city's edge in the month the books last struck:
     * what was sold of it abroad and bought of it abroad, in money, and by
     * whom - sector keys, and HOUSEHOLDS among the buyers of cars.
     */
    public record GoodTrade(Good good, double sold, double bought,
                            Map<String, Double> sellers, Map<String, Double> buyers) {
        /** What the city sold of it abroad less what it bought: its row's net. */
        public double net() { return sold - bought; }
    }

    /**
     * The month across the edge by good (0.7.35): every good that crossed
     * it, the imports with no good behind them by the sector that bought
     * them, and the households' cars and - since 0.7.62, when fuel became a
     * good - their fuel, counted among the cars and the fuel bought, with
     * HOUSEHOLDS among the buyers - and since FC2 the exports with no good behind them by the sector that sold them
     * (servicesSold: the builders' spare points worked abroad, sectors.Construction.sellPointsAbroad()), which until then
     * no sector had, so the goods alone were the exports.
     */
    public record TradeByGood(Map<Good, GoodTrade> goods, Map<String, Double> services, double householdCars,
                              double householdFuel, Map<String, Double> servicesSold) {
        /** Everything sold abroad - the goods and the services with no good: the balance of payments' exports, by its own construction. */
        public double sold() {
            double total = 0;
            for (GoodTrade g : goods.values()) total += g.sold();
            for (double v : servicesSold.values()) total += v;
            return total;
        }
        /** Everything bought abroad - the goods, the households' cars among them, and the services with no good: its imports. */
        public double bought() {
            double total = 0;
            for (GoodTrade g : goods.values()) total += g.bought();
            for (double v : services.values()) total += v;
            return total;
        }
        /** ...the one less the other: the trade balance. */
        public double balance() { return sold() - bought(); }
    }

    /**
     * WHAT THE CITY SOLD AND BOUGHT ABROAD, GOOD BY GOOD (0.7.35), read off
     * the statements every sector struck - each line of revenue and of cost
     * split home and abroad as the trade was booked (Sector.Split) - so it
     * foots to the balance of payments exactly: the sold side to the
     * exports, and the bought side, with the imports that have no good and
     * the households' cars, to the imports (ForeignCheck asserts both). NOT
     * the markets' own tally (GoodsMarket.getExported()), which the Trade
     * spec found D$24M short of the exports in the 2,400-month city (its
     * B13). Pure: it reads the struck statements, which a load restores, and
     * writes nothing. The households' fuel was an import with no good under
     * its own name from 0.7.49; it is FUEL's since 0.7.62, the households
     * among its buyers, as their cars are among the cars' - PETROL's since
     * 0.7.76 (batch O1).
     *
     * @param householdCars what the households paid the world for cars this month
     * @param householdFuel ...and for fuel (Game.getHouseholdFuelImports())
     */
    public TradeByGood tradeByGood(double householdCars, double householdFuel) {
        return tradeByGood(householdCars, householdFuel, 0, 0);
    }

    /**
     * ...and the city's own crude across the edge (0.7.85): its strategic
     * reserve's fill bought from the world and - until 0.7.103, when a release
     * the refiners do not take stays in the tanks (Jerus's A8) - its release
     * shipped to it, as the last strike settled them (StrategicReserve), among
     * crude's, CITY among its buyers and sellers - the audit's "- city
     * ReserveFill" and "+ city ReserveSales", so it still foots.
     */
    public TradeByGood tradeByGood(double householdCars, double householdFuel, double cityCrudeBought,
                                   double cityCrudeSold) {
        return tradeByGood(householdCars, householdFuel, cityCrudeBought, cityCrudeSold, Map.of(), 0);
    }

    /**
     * ...and the power plants' (PW1, 2026-11-11): the fuel they bought from
     * the world, good by good, UTILITY among its buyers, and their upkeep
     * abroad and their outside haulage (REV-PFR1 P2), UTILITY's imports with no good - the audit's "- utilities
     * FuelImports", "- utilities PlantUpkeep" and "- utilities OutsideHaulage", so it still foots
     * (ForeignCheck, RailCheck: 9k a month short of the balance of payments
     * without them).
     */
    public TradeByGood tradeByGood(double householdCars, double householdFuel, double cityCrudeBought,
                                   double cityCrudeSold, Map<Good, Double> utilityFuel, double utilityAbroad) {
        Map<Good, double[]> sums = new EnumMap<>(Good.class);
        Map<Good, Map<String, Double>> sellers = new EnumMap<>(Good.class), buyers = new EnumMap<>(Good.class);
        Map<String, Double> services = new LinkedHashMap<>(), servicesSold = new LinkedHashMap<>();
        for (Sector s : all) {
            Sector.Statement st = s.statement();
            double goodsBought = 0, goodsSold = 0;
            for (Map.Entry<Good, Sector.Split> e : st.sold.entrySet()) {
                double v = e.getValue().abroad;
                if (v == 0) continue;
                goodsSold += v;
                sums.computeIfAbsent(e.getKey(), k -> new double[2])[0] += v;
                sellers.computeIfAbsent(e.getKey(), k -> new LinkedHashMap<>()).merge(s.key(), v, Double::sum);
            }
            for (Map.Entry<Good, Sector.Split> e : st.bought.entrySet()) {
                double v = e.getValue().abroad;
                if (v == 0) continue;
                goodsBought += v;
                sums.computeIfAbsent(e.getKey(), k -> new double[2])[1] += v;
                buyers.computeIfAbsent(e.getKey(), k -> new LinkedHashMap<>()).merge(s.key(), v, Double::sum);
            }
            // ...and what it imported that is no good at all: its import line less its goods.
            double serviceImportCost = st.imports - goodsBought;
            if (Math.abs(serviceImportCost) > 1e-9 * Math.abs(st.imports)) services.put(s.key(), serviceImportCost);
            // ...and what it sold abroad that is no good (FC2): its export line less its goods.
            double serviceExportRevenue = st.exports - goodsSold;
            if (Math.abs(serviceExportRevenue) > 1e-9 * Math.abs(st.exports)) servicesSold.put(s.key(), serviceExportRevenue);
        }
        if (householdFuel > 0) {
            sums.computeIfAbsent(Good.PETROL, k -> new double[2])[1] += householdFuel;
            buyers.computeIfAbsent(Good.PETROL, k -> new LinkedHashMap<>()).merge(HOUSEHOLDS, householdFuel, Double::sum);
        }
        if (householdCars > 0) {
            sums.computeIfAbsent(Good.CARS, k -> new double[2])[1] += householdCars;
            buyers.computeIfAbsent(Good.CARS, k -> new LinkedHashMap<>()).merge(HOUSEHOLDS, householdCars, Double::sum);
        }
        if (cityCrudeBought > 0) {
            sums.computeIfAbsent(Good.CRUDE, k -> new double[2])[1] += cityCrudeBought;
            buyers.computeIfAbsent(Good.CRUDE, k -> new LinkedHashMap<>()).merge(CITY, cityCrudeBought, Double::sum);
        }
        if (cityCrudeSold > 0) {
            sums.computeIfAbsent(Good.CRUDE, k -> new double[2])[0] += cityCrudeSold;
            sellers.computeIfAbsent(Good.CRUDE, k -> new LinkedHashMap<>()).merge(CITY, cityCrudeSold, Double::sum);
        }
        for (Map.Entry<Good, Double> e : utilityFuel.entrySet()) {
            double v = e.getValue();
            if (!(v > 0)) continue;
            sums.computeIfAbsent(e.getKey(), k -> new double[2])[1] += v;
            buyers.computeIfAbsent(e.getKey(), k -> new LinkedHashMap<>()).merge(UTILITY, v, Double::sum);
        }
        if (utilityAbroad > 0) services.merge(UTILITY, utilityAbroad, Double::sum);
        Map<Good, GoodTrade> goods = new EnumMap<>(Good.class);
        for (Map.Entry<Good, double[]> e : sums.entrySet()) {
            Good g = e.getKey();
            goods.put(g, new GoodTrade(g, e.getValue()[0], e.getValue()[1],
                    Collections.unmodifiableMap(sellers.getOrDefault(g, new LinkedHashMap<>())),
                    Collections.unmodifiableMap(buyers.getOrDefault(g, new LinkedHashMap<>()))));
        }
        return new TradeByGood(Collections.unmodifiableMap(goods), Collections.unmodifiableMap(services),
                Math.max(0, householdCars), Math.max(0, householdFuel), Collections.unmodifiableMap(servicesSold));
    }

    public List<SectorState> toState() {
        List<SectorState> out = new ArrayList<>();
        for (Sector s : all) out.add(s.toState());
        return out;
    }

    public void restore(List<SectorState> saved) {
        if (saved == null) return;
        for (SectorState s : saved) {
            if (s == null) continue;
            Sector sector = byKey(s.key);
            if (sector != null) sector.restore(s);
        }
    }

    public void reset() {
        for (Sector s : all) s.reset();
    }

    public void redenominate(double scale) {
        for (Sector s : all) s.redenominate(scale);
    }
}
