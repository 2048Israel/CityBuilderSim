package ham.citybuildersim;


/**
 * One kind of building, and what it costs to put up.
 *
 * MONEY HERE IS IN THOUSANDS OF DOLLARS, and this is the file where that
 * matters most, because it is the file somebody opens to balance the game.
 * Money.toDollars() multiplies by a thousand on the way to the screen,
 * so:
 *
 *     cashCost 30           is  $30,000
 *     cashCost 125,000      is  $125,000,000   (a Coal Power Plant)
 *     upkeep 190            is  $190,000 a month
 *
 * constructionPoints, capacity, dwellings and landSqFt are NOT money and do not
 * convert - ten points is ten points, 8,000 sq ft is 8,000 sq ft.
 *
 * The scale exists to delay floating-point error: four thousand months of
 * arithmetic in thousands stays in a range where a double has digits to spare.
 *
 * claude/reading-the-numbers.md carries every building's price in real dollars
 * next to what the real thing costs, which is the table to balance against.
 *
 * @author Jerus
 */
public class BuildingsTemplate {
    String name;

    /** What the buyer pays in cash, in THOUSANDS. 30 is $30,000. See above. */
    double cashCost;
    int constructionPoints;
    int capacity;

    /**
     * How many separate HOMES this building contains, each holding one household.
     *
     * Distinct from capacity, which is how many PEOPLE fit. A House is one home
     * for up to four; a Studio block is eighty one-person homes; a Low-Rise is a
     * hundred homes averaging two and a half. Zero for anything that is not
     * residential, and zero for a residential building in an older data file -
     * see BuildingManager.getTotalHomes(), which falls back rather than
     * pretending a building with no dwellings declared houses nobody.
     */
    int dwellings;
    double upkeep;
    int constructionMaterials;
    int electricityConsumption;
    // double, not int: a single House draws a fraction of a unit. Rounding that
    // to an int would either zero out residential water or overstate it 3x.
    double waterConsumption;

    /**
     * Lot footprint in square feet. The city has to own this much unallocated
     * land before the building can go up, whoever is paying for it.
     */
    double landSqFt;

    /**
     * Trips this building puts on the road network every month.
     *
     * The same shape as electricityConsumption and waterConsumption: a demand
     * every building makes on a shared municipal capacity, whatever its
     * category. Unlike those two it is not billed to anyone - nobody pays a
     * road bill - so the only way it shows up is as congestion.
     */
    double roadLoad;
    int coverage;
    double production1;
    double production2;
    double productionModifier1;
    double productionModifier2;
    boolean nationalized = false;

    /**
     * What a healthcare building is for; NONE for everything else.
     *
     * Deliberately not derived from the name. "Nursing Home" and "Home Daycare"
     * both contained "Home" (and "Small Childcare Centre" and "Community Health
     * Centre" share "Centre" since 0.7.71 renamed the daycares), and a rule that
     * reads the label is a rule that breaks the first time somebody renames a
     * building or translates the game - as 0.7.71 did.
     */
    private CareType care = CareType.NONE;

    /**
     * What a school teaches; NONE for everything else.
     *
     * The same field as `care` and for the same reason. "Medical School" and
     * "Middle School" both end in the same word and do entirely different
     * things - one licenses a profession, the other moves a twelve-year-old one
     * step along - and a rule that reads the label breaks the first time
     * somebody renames a building or translates the game.
     */
    private EducationType teaches = EducationType.NONE;

    /**
     * What a safety building is for - officers or cells - and NONE for
     * everything else. The same field as `care` and `teaches`, for the same
     * reason. See SafetyType.
     */
    private SafetyType safety = SafetyType.NONE;

    /**
     * The field a Research Lab researches (R4, buildings.json's "researches"); null for everything else. A lab is a Business Services building of
     * Research.LAB_POSTS posts of one field whose income is a prize, not what it makes, so no ordinary planner offers it and Game.considerLabs() orders it.
     * The same kind of field as `teaches`, for the same reason: a rule that read the name would break the first time somebody renamed a building.
     */
    private ResearchCatalog.Field researches = null;

    /* =======================================================================
       WHERE A WATER WORKS DRAWS FROM (0.7.59, batch J2; spec-land 2.3)

       A Water Treatment Plant treats fresh water - a lake or the founding
       river the city owns - and since 0.7.59 it can treat no more than the
       city's fresh water yields (UtilitiesHandler.FRESH_UNITS_PER_KM2 a
       square kilometre). A Desalination Plant draws the sea instead: the
       limit does not reach it, and it needs owned sea to stand on
       (Game.hasCoastFor()). Declared in buildings.json as "source": "SEA";
       absent is FRESH, which is what every building that is not a water
       works carries and never reads. The same field as `care`, for the same
       reason: a rule that reads the label breaks at the first rename.
       ======================================================================= */

    /** What a water works draws: FRESH water, held to the city's limit, or the SEA, which is not. */
    public enum Source { FRESH, SEA }

    private Source source = Source.FRESH;

    /* =======================================================================
       A BUILDING THE CITY CANNOT STAFF SHOULD NOT BE BUILDABLE (2026-09-12)

       The licence a building's practice is built on, or null for the forty-six
       that need none. An Engineering Services Office is seventy-eight licensed
       engineers; a city with no Institute of Technology and no engineers among
       its arrivals cannot open one, and should be told so rather than sinking
       ten million into a building that stands empty.

       Why a hard gate and not just the price: the licence premium already
       punishes posts over holders - up to four times the band - so an
       understaffed office IS unprofitable. But the investment planner costs a
       new building at nameplate capacity and ignores the fill rate (a standing
       open item), so it would order one anyway and the office would sit there
       paying maintenance and property tax on nothing.

       This is the second instance of the rule. The first is the mine's deposit,
       which was hard-coded on BuildingType.MINING in Game rather than declared
       here; since 0.7.110 it is declared in this field's shape (site(), THE
       SITE IT STANDS ON).
       ======================================================================= */
    private JobType requiresLicence = null;

    private int id;

    /* =====================================================================
       WHO OWNS IT, AND WHAT IT MAKES (2026-09-11, the sector template).

       A building belongs to one sector by the sector's saved name - "Industry",
       "Mining" - or to nobody, which is the city (roads, schools, the two
       plants) or the bank (by name). The category above stays as the
       build-menu group and the band the property tax is assessed on; it
       stopped being the owner the day there could be a thousand owners.

       What it makes and what it uses are in UNITS of a good a month, per
       building, at nameplate: a Steel Foundry makes 1,200 tonnes of STEEL and
       uses 1,320 tonnes of IRON. The price of a tonne is a fact about steel,
       not about the foundry, and lives on the Good - which is why
       production1/2 and their modifiers are gone from every sector building
       and kept only for the utilities, whose kilowatts are not a good anybody
       trades.

       `stock` is the room it has for what it holds - the plant's warehouse,
       the shop's shelf - in units.
       ===================================================================== */
    private String sector = "";
    // Not final since R1c: runRecipes() swaps in whole new maps (a screen's thread iterating goodsMade() keeps the map it was given), where a
    // clear-and-fill would break its iteration. Nothing else replaces them.
    private volatile java.util.Map<Good, Double> makes = new java.util.EnumMap<>(Good.class);
    private volatile java.util.Map<Good, Double> uses = new java.util.EnumMap<>(Good.class);
    private double stock;

    public BuildingsTemplate setSector(String sector) {
        this.sector = sector == null ? "" : sector;
        BuildingManager.postsMoved();   // the posts held for a pass are grouped by the owning sector: read afresh (AP5)
        return this;
    }

    public BuildingsTemplate makes(Good good, double unitsAMonth) {
        if (good != null && unitsAMonth > 0) makes.put(good, unitsAMonth);
        return this;
    }

    public BuildingsTemplate uses(Good good, double unitsAMonth) {
        if (good != null && unitsAMonth > 0) uses.put(good, unitsAMonth);
        return this;
    }

    public BuildingsTemplate setStock(double units) {
        this.stock = Math.max(0, units);
        return this;
    }

    /** The owning sector's key, or "" for a building nobody in the private sector owns. */
    public String getSector() { return sector; }

    public boolean isOwnedBySector() { return !sector.isEmpty(); }

    /**
     * The key of the sector that WORKS the building and pays its posts: Freight
     * for a sea terminal (BuildingType.PORTS), getSector() for every other
     * building. The owner (getSector()) keeps the land, the building's value,
     * its repairs, power, water and tax; the operator keeps the crew.
     *
     * WHY (FR3, the landlord port, docs/queue/FR3.md 3): the four terminals
     * were the city's end to end, their dockers paid with the transit bill.
     * A landlord port splits the two: the city builds and keeps the berths,
     * Freight's Ports division works them. A terminal has no owning sector, so
     * "" would be its operator too and nobody would pay the crew; this is the
     * one place that says who does. "" for a city building nobody operates.
     */
    public String getOperator() {
        return category == BuildingType.PORTS ? ham.citybuildersim.Sectors.FREIGHT : sector;
    }

    /**
     * Whether a building's power and water are invoiced to anybody: the
     * buildings a sector owns, including rental homes billed to Real Estate.
     * Since PW8 the households pay the power of the homes they live in
     * themselves (HomePower), so Real Estate is billed it less that: the
     * vacant doors, the estates' and leavers' homes and its other buildings
     * stay its own, and the homes' water with them. City buildings and
     * the bank remain outside this billed category. See
     * EconomyManager.setElectricityConsumption().
     */
    public static boolean isBilledForUtilities(BuildingsTemplate t) {
        return t != null && t.isOwnedBySector();
    }

    /**
     * Whether a building takes its power at high voltage (spec-electricity 2.6): Heavy Industry and Mining are the two classes
     * that pay the energy and the long wires alone, not the street's, so the utility bills them at the industry price.
     */
    public static boolean isHighVoltage(BuildingsTemplate t) {
        return t != null && (t.getCategory() == BuildingType.HEAVY_INDUSTRY || t.getCategory() == BuildingType.MINING);
    }

    /** Units of a good this building makes a month at nameplate. Zero for a good it does not make. */
    public double makes(Good good) { return makes.getOrDefault(good, 0.0); }

    /** Units of a good this building uses a month at nameplate. */
    public double uses(Good good) { return uses.getOrDefault(good, 0.0); }

    public java.util.Map<Good, Double> goodsMade() { return java.util.Collections.unmodifiableMap(makes); }
    public java.util.Map<Good, Double> goodsUsed() { return java.util.Collections.unmodifiableMap(uses); }

    /** Room for what it holds, in units. */
    public double getStock() { return stock; }

    /** The same, asked per good: a building has one warehouse and it holds whatever the building holds. */
    public double stocks(Good good) { return stock; }

    /* ----- A REFINERY'S CONVERSION UNIT (0.7.80, batch O4; docs/studies/spec-oil.md 2.3) -----
       A reformer, a cracking unit, a coker and the rest buy nothing and make
       nothing of their own: each takes one stream of the crude units' run - its
       feed, in litres a month at nameplate - and the refinery's flow
       (sectors.RefineryFlow) says what comes of it. So the template says only
       which kind of unit it is and how much feed it takes ("refinery":
       {"unit": "REFORMER", "feed": 1161495} in buildings.json); every other
       building has no unit and no feed. A crude unit is not one of these: it
       still says the crude it uses. */
    private ham.citybuildersim.sectors.RefineryFlow.Kind refineryUnit;
    private double feedPerMonth;

    /** Makes this a refinery's conversion unit of a kind, taking `litresAMonth` of its feed stream at nameplate. */
    public BuildingsTemplate setRefineryUnit(ham.citybuildersim.sectors.RefineryFlow.Kind unit, double litresAMonth) {
        this.refineryUnit = unit;
        this.feedPerMonth = unit == null ? 0 : Math.max(0, litresAMonth);
        return this;
    }

    /** The kind of conversion unit this is, or null for every building that is not one. */
    public ham.citybuildersim.sectors.RefineryFlow.Kind refineryUnit() { return refineryUnit; }

    /** Litres a month of its feed stream a conversion unit takes at nameplate; 0 for every other building. */
    public double feedPerMonth() { return feedPerMonth; }

    /* ----- A FILLING STATION'S PUMPS (0.7.83, batch O6; runs/research-pump.md 7) -----
       A Filling Station buys and makes nothing of its own on a market: the
       grocers' forecourts draw the drivers' petrol at wholesale and sell it to
       them at the pump (sectors.Retail, THE FORECOURTS), and what a station
       adds is the litres a month it can sell at its typical throughput
       ("pump": 350000 in buildings.json). Every other building has none. */
    private double pumpLitres;

    /** Makes this a filling station that sells `litresAMonth` at its typical throughput. */
    public BuildingsTemplate setPumpLitres(double litresAMonth) {
        this.pumpLitres = Double.isFinite(litresAMonth) ? Math.max(0, litresAMonth) : 0;
        return this;
    }

    /** Litres a month a filling station sells at its typical throughput; 0 for every other building. */
    public double pumpLitres() { return pumpLitres; }

    /* ----- A ROAD'S OWN REPAIRS (0.7.103, batch P4; Jerus's A11, 2026-10-10) -----
       Every building is repaired at RealEstate.MAINTENANCE_PER_YEAR of what it
       cost to put up a year, a real order with the builders in its own inputs
       (EconomyManager.maintenanceBillFor()). At that one rate gravel was the
       cheaper road to keep, which real gravel is not, so each road kind has
       its own share ("repairs" in buildings.json), from the Canadian
       Infrastructure Report Card 2016's target reinvestment rates a year, a
       share of replacement value (its Key Messages, Figure 4; it says there
       are "no formal industry-recognized target reinvestment rates", the
       figures informative only - checked by Jerus, 2026-10-10): roads and
       sidewalks 2.0% to 3.0%, the Gravel Road at the top (3%: its surface is
       renewed far oftener) and the Paved Road at the bottom (2%); bridges 1.0%
       to 1.5%, the Elevated Highway - a bridge end to end - at the middle
       (1.25%). Every other building has none and is repaired at the house
       rate. */
    private double repairsPerYear;

    /** Gives this building its own repairs a year, a share of what it cost to put up; 0 or less is none (the house rate). */
    public BuildingsTemplate setRepairsPerYear(double shareAYear) {
        this.repairsPerYear = Double.isFinite(shareAYear) ? Math.max(0, shareAYear) : 0;
        return this;
    }

    /** Whether this building has a repairs share of its own (0.7.103: the three road kinds). */
    public boolean hasOwnRepairs() { return repairsPerYear > 0; }

    /** Its repairs a year, a share of what it cost to put up: its own, or RealEstate.MAINTENANCE_PER_YEAR. */
    public double repairsPerYear() {
        return repairsPerYear > 0 ? repairsPerYear : ham.citybuildersim.sectors.RealEstate.MAINTENANCE_PER_YEAR;
    }

    /**
     * A GRAVEL ROAD'S REPAIRS AT THE TRAFFIC ON ITS STREET (FR7 2.2, Jerus's
     * star 5, 2026-10-18): its share a year, repairsPerYear(), up to the
     * load of InfrastructureManager.GRAVEL_QUIET_VEHICLES_A_DAY, and past it
     * that share times the square of the load over it
     * (InfrastructureManager.gravelWearAt()) - so paving follows the traffic
     * and not the price of land. Exactly repairsPerYear() on a quiet street.
     *
     * @param streetUtilisation the streets' load over their capacity
     *                          (InfrastructureManager.getUtilisation())
     */
    public double gravelRepairsAt(double streetUtilisation) {
        double wear = InfrastructureManager.gravelWearAt(streetUtilisation);
        return wear > 1 ? repairsPerYear() * wear : repairsPerYear();
    }

    /**
     * ...and any building's repairs a year at the traffic on the streets: the
     * Gravel Road's rise with it (gravelRepairsAt()), the Paved Road's, the
     * highway's and every other building's are flat (repairsPerYear()).
     */
    public double repairsPerYearAt(double streetUtilisation) {
        return ConstructionControl.paves(this) ? gravelRepairsAt(streetUtilisation) : repairsPerYear();
    }

    /* ----- A SEA TERMINAL'S BERTH (0.7.86, batch O9; docs/studies/spec-oil.md 2.9) -----
       A terminal is one berth of one kind of cargo (Ports.Cargo) and handles
       its berth's tonnes a year ("port": {"cargo": "LIQUID", "tonnes":
       30000000} in buildings.json): what share of that kind's trade goes by
       sea is Ports' arithmetic on the berths standing. Every other building
       has no berth. */
    private Ports.Cargo berthCargo;
    private double berthTonnesAYear;

    /** Makes this a berth of a kind of cargo, handling `tonnesAYear` of it. */
    public BuildingsTemplate setBerth(Ports.Cargo cargo, double tonnesAYear) {
        this.berthCargo = cargo;
        this.berthTonnesAYear = cargo == null || !Double.isFinite(tonnesAYear) ? 0 : Math.max(0, tonnesAYear);
        return this;
    }

    /** The kind of cargo a terminal's berth handles, or null for every building that is not a berth. */
    public Ports.Cargo berthCargo() { return berthCargo; }

    /** Tonnes a year a terminal's berth handles; 0 for every other building. */
    public double berthTonnesAYear() { return berthTonnesAYear; }

    /*  Which classes call (FR3 2026-10-19, docs/queue/FR3.md 2 and call 6): a
        berth may take only some of the classes of its kind ("port": {... ,
        "ships": ["HANDYSIZE", "SUPRAMAX"]} in buildings.json). WHY: the Bulk
        Berth is a grab-worked quay for small carriers and the Bulk Terminal
        the deep-water one for Panamax and Capesize; with no list a terminal
        takes every class of its kind, as the tanker, container and general
        terminals do. Read by Ports.shipsOf(); never saved. */
    private java.util.List<Ports.Ship> berthShips = java.util.List.of();

    /** Limits this berth to these classes of its cargo; an empty list lifts the limit. */
    public BuildingsTemplate setBerthShips(java.util.List<Ports.Ship> ships) {
        this.berthShips = ships == null ? java.util.List.of() : java.util.List.copyOf(ships);
        return this;
    }

    /** The classes this berth takes, smallest first as the list gives them; empty when it takes every class of its kind (Ports.shipsOf() answers either way). */
    public java.util.List<Ports.Ship> berthShips() { return berthShips; }

    /** Whether this is a sea terminal (0.7.86): a PORTS building with a berth. */
    public boolean isPort() { return category == BuildingType.PORTS && berthCargo != null && berthTonnesAYear > 0; }

    /** Whether an order for this has to stand on owned sea: a desalination plant (0.7.59) and a sea terminal (0.7.86). */
    public boolean needsCoast() { return isSeaWater() || isPort(); }

    /* ----- THE OIL AT SEA (0.7.91, batch O10; docs/studies/spec-oil.md 2.7, 2.11) -----
       Three of the Oil sector's buildings stand at sea, not on the city's
       dry ground ("offshore": {"kind": "PLATFORM", "slots": 12} in
       buildings.json): an Offshore Platform, a steel jacket on a shallow
       sea field with slots for wells; a Platform Well, which lifts crude in
       one of them; and a Crude Pipeline, counted in kilometres, which takes
       a field's crude ashore in place of the shuttle tankers ("onshore" is
       its kilometre's cash on land, the template's own cash being a
       kilometre at sea). sectors.Oil keeps where each stands. Every other
       building is none of them. */

    /** What a building at sea is: a platform's jacket, a well in one of its slots, or a kilometre of crude pipeline. */
    public enum Offshore { PLATFORM, WELL, PIPELINE }

    private Offshore offshore;
    private int platformSlots;
    private double onshoreCashPerKm;

    /** Makes this one of the oil buildings at sea: a PLATFORM with `slots` for wells, a WELL, or a PIPELINE whose kilometre on land costs `onshoreCash` (thousands). */
    public BuildingsTemplate setOffshore(Offshore kind, int slots, double onshoreCash) {
        this.offshore = kind;
        this.platformSlots = kind == Offshore.PLATFORM ? Math.max(0, slots) : 0;
        this.onshoreCashPerKm = kind == Offshore.PIPELINE && Double.isFinite(onshoreCash) ? Math.max(0, onshoreCash) : 0;
        return this;
    }

    /** Which of the buildings at sea this is, or null for every building on the ground. */
    public Offshore offshore() { return offshore; }

    /** Whether this stands at sea (an Offshore Platform, a Platform Well, a Crude Pipeline): not on the city's dry ground, nor drawn on its land. */
    public boolean standsAtSea() { return offshore != null; }

    /** Whether this is an offshore platform's jacket. */
    public boolean isPlatform() { return offshore == Offshore.PLATFORM; }

    /** Whether this is a well in a platform's slot. */
    public boolean isPlatformWell() { return offshore == Offshore.WELL; }

    /** Whether this is a kilometre of crude pipeline. */
    public boolean isPipeline() { return offshore == Offshore.PIPELINE; }

    /** The wells a platform's jacket holds: 12 for the Offshore Platform; 0 for every other building. */
    public int platformSlots() { return platformSlots; }

    /** A pipeline's kilometre on land, in thousands (its own cash is a kilometre at sea); 0 for every other building. */
    public double onshoreCashPerKm() { return onshoreCashPerKm; }

    /* ----- THE SITE IT STANDS ON (0.7.110, batch I1; docs/studies/spec-materials.md 2.4, 2.5) -----
       A mine or a well stands on its resource's sites ("site": {"resource":
       "IRON", "type": "ANY", "sites": 1, "dig": 1} in buildings.json): the
       resource, the type of field it needs (Deposit.FieldType, or ANY), how
       many of the field's sites it takes, and dig, the tonnes of field a
       unit it makes takes out (1 for the ore a mine lifts as it lies; the
       materials chains' works more: magnetite rock 3, coal 1/.95 at the
       surface). What Game.siteOf() reads - until 0.7.110 the rule was the
       good it makes - and LandManager.fits() packs. The Iron Mine stands on
       ANY until batch I5; an Offshore Platform's jacket stands on an oil
       field and takes none of its sites (its wells do). Every other building
       stands on none. */

    /** The site a building stands on: its resource, the type of field it needs (null for ANY), the sites it takes and the tonnes of field a unit it makes takes out. */
    public record Site(Resource resource, Deposit.FieldType type, int sites, double dig) {
        /** Whether it stands on a field of any type. */
        public boolean any() { return type == null; }
    }

    private Site site;

    /** Makes this stand on `sites` of a resource's sites of a type (null for ANY), taking `dig` of the field a unit it makes; a type not the resource's reads as ANY. */
    public BuildingsTemplate setSite(Resource resource, Deposit.FieldType type, int sites, double dig) {
        if (resource == null || !resource.inFields()) {
            this.site = null;
            return this;
        }
        Deposit.FieldType t = type != null && resource.typesOf().contains(type) && resource.hasTypes() ? type : null;
        this.site = new Site(resource, t, Math.max(0, sites), Double.isFinite(dig) ? Math.max(0, dig) : 0);
        return this;
    }

    /** The site it stands on, or null for a building that stands on no resource's sites. */
    public Site site() { return site; }

    /* ----- THE POWER A WORKS MAKES ITSELF (0.7.112, batch I2; docs/studies/spec-materials.md 2.5, 2.8) -----
       A real integrated steelworks makes most of its own electricity from its
       furnace and oven gas, and a kraft pulp mill burns its black liquor and
       sells about 0.9 MWh a tonne of pulp (the study's 1.6, Q20). So a
       building may make power ("gen" in buildings.json, kW - the study's
       Coke Ovens 8,000, its Blast Furnace 60,000): it buys
       from the grid only what it draws past that (powerBought()) and sells
       the grid what it makes past its draw (powerSold()), at the tariff -
       the sector's bill and Sector.Statement.powerSold, the grid's
       consumption and UtilitiesHandler.setWorksPower(). Since 0.7.123 (batch
       I4) three do - the Coke Ovens 8,000, the Blast Furnace 60,000 and the
       Oxygen Steel Shop 25,000 - and the Pulp Mill will (I10). Every other
       building's draw is its whole draw, to the bit. */
    private double gen;

    /** Makes this building make `kw` of power a month itself; 0 or less is none. */
    public BuildingsTemplate setGen(double kw) {
        this.gen = Double.isFinite(kw) ? Math.max(0, kw) : 0;
        return this;
    }

    /** kW of power it makes itself; 0 for every building but the Coke Ovens, the Blast Furnace and the Oxygen Steel Shop (0.7.123). */
    public double getGen() { return gen; }

    /** kW it buys from the grid: its draw past what it makes - its whole draw, exactly, when it makes none. */
    public double powerBought() {
        return gen > 0 ? Math.max(0, electricityConsumption - gen) : electricityConsumption;
    }

    /** kW it sells the grid: what it makes past its draw; nothing when it makes none. */
    public double powerSold() {
        return gen > 0 ? Math.max(0, gen - electricityConsumption) : 0;
    }

    /* ----- WHAT IT DRAWS SHORT OF FULL (PL1, 2026-11-30; PowerDraw) -----
       The three figures above are a building's at full. At an activity short
       of it (0 to 1, what the month made of it over its nameplate, or its
       staffing where it makes nothing sold: Sector.settleActivity()) it draws
       its standing share and the rest in proportion, and the power it makes
       itself, which is its own furnaces' and ovens' gas, falls with the run.
       The two are not one activity: the draw is what it asks the grid for and
       the run what it made, which a brownout cuts (Sector.powerRun()). At
       full each is the figure above, to the bit. */

    /** kW it draws at an activity, before what it makes itself: its whole draw at full, its standing share (PowerDraw.standing()) at none. */
    public double drawAt(double activity) {
        return electricityConsumption * PowerDraw.factor(this, activity);
    }

    /** kW of power it makes itself at an activity: in proportion to the run its gas comes out of. */
    public double genAt(double activity) {
        return gen * PowerDraw.activity(activity);
    }

    /** kW it buys from the grid at an activity it runs whole: powerBought(activity, activity). */
    public double powerBought(double activity) { return powerBought(activity, activity); }

    /** kW it buys from the grid drawing at one activity and making what it makes itself at a run: drawAt() past genAt(); powerBought(), to the bit, at full. */
    public double powerBought(double activity, double run) {
        if (PowerDraw.activity(activity) >= 1 && PowerDraw.activity(run) >= 1) return powerBought();
        return gen > 0 ? Math.max(0, drawAt(activity) - genAt(run)) : drawAt(activity);
    }

    /** kW it sells the grid at an activity it runs whole: powerSold(activity, activity). */
    public double powerSold(double activity) { return powerSold(activity, activity); }

    /** kW it sells the grid drawing at one activity and making what it makes itself at a run: genAt() past drawAt(); powerSold(), to the bit, at full. */
    public double powerSold(double activity, double run) {
        if (PowerDraw.activity(activity) >= 1 && PowerDraw.activity(run) >= 1) return powerSold();
        return gen > 0 ? Math.max(0, genAt(run) - drawAt(activity)) : 0;
    }

    /* ----- WHAT A WORKS BUYS ABROAD THAT IS NOT A GOOD (0.7.112, batch I2; docs/studies/spec-materials.md 2.5) -----
       A works burns through refractories, reagents, explosives, rolls and
       spares the model keeps no market for. The study costs them as the rest
       of its running costs at parity ("consumables" in buildings.json, in
       thousands of the WORLD's money a month at nameplate), so a works pays
       them abroad at the exchange factor, at the share of nameplate it runs:
       a service bought from the world (Sector.bookImportedService(),
       "Consumables"), an import in the money audit's TRADE scope, as the
       shuttle tankers' freight has been since 0.7.91. The materials chains'
       rows bring them: the Iron Mine and the two arc furnaces since 0.7.120
       (batch I3), the integrated route's seven since 0.7.123 (I4). */
    private double consumables;

    /** Gives this building `worldThousands` a month of consumables at nameplate, in the world's money; 0 or less is none. */
    public BuildingsTemplate setConsumables(double worldThousands) {
        this.consumables = Double.isFinite(worldThousands) ? Math.max(0, worldThousands) : 0;
        return this;
    }

    /** Its consumables a month at nameplate, thousands of the world's money; 0 for every building but the materials chains' rows (the iron rows since 0.7.120, the integrated route's since 0.7.123). */
    public double getConsumables() { return consumables; }

    /* ----- THE OLD METAL A YARD TAKES (0.7.123, batch I4; docs/studies/spec-materials.md 2.5, 2.9) -----
       The city's old steel - its scrapped cars, its demolitions, its
       fabricators' offcuts, its railway's worn-out sets - is not a good: it
       is a pool that arises each month (OldMetal), and a Scrap Yard buys
       from it ("oldMetal": {"STEEL": 10500} in buildings.json, tonnes a
       month at nameplate) to make SCRAP. Keyed by the metal - STEEL now,
       COPPER with the copper chain (batch I8). Every other building takes
       none. */
    private final java.util.Map<Good, Double> oldMetal = new java.util.EnumMap<>(Good.class);

    /** Makes this building take `tonnesAMonth` of the city's old metal of a kind at nameplate; 0 or less is none. */
    public BuildingsTemplate setOldMetal(Good metal, double tonnesAMonth) {
        if (metal == null) return this;
        if (Double.isFinite(tonnesAMonth) && tonnesAMonth > 0) oldMetal.put(metal, tonnesAMonth);
        else oldMetal.remove(metal);
        return this;
    }

    /** Tonnes of the city's old metal of this kind it takes a month at nameplate; 0 for every building but a yard. */
    public double oldMetal(Good metal) { return oldMetal.getOrDefault(metal, 0.0); }

    /** Every kind of old metal it takes, tonnes a month at nameplate; empty for every building but a yard. */
    public java.util.Map<Good, Double> oldMetalTaken() { return java.util.Collections.unmodifiableMap(oldMetal); }

    /* ----- THE EQUIPMENT IT CAN BE FITTED WITH (R1, 2026-11-05; research-design.md 2.1-2.2) -----
       A building may carry pieces of equipment ("equipment" in buildings.json,
       read by BuildingCatalog.readEquipment()): the electric motor drive on a
       factory, the motor truck on a depot, the tractor on a farm. Each ends a
       1900 form (Equipment.Form), so that the count of this template's
       buildings still unfitted (BuildingsStacks.getUnfitted()) sets that form's
       share (EquipmentForms). Most templates carry none. */
    private java.util.List<Equipment> equipment = java.util.List.of();

    /** Gives this building its equipment, in the order given; a copy, and null or empty is none. */
    public BuildingsTemplate setEquipment(java.util.List<Equipment> pieces) {
        this.equipment = pieces == null ? java.util.List.of() : java.util.List.copyOf(pieces);
        return this;
    }

    /** The pieces of equipment it can be fitted with, in the file's order; unmodifiable, empty for most buildings. */
    public java.util.List<Equipment> getEquipment() { return equipment; }

    /** The piece of this id, or null if the building carries none of it. */
    public Equipment getEquipment(String id) {
        for (Equipment e : equipment) if (e.getId().equals(id)) return e;
        return null;
    }

    /* ----- THE WAYS IT RUNS (R1c, 2026-11-05; research-design.md 2.1) -----
       A building may know several recipes ("recipes" in buildings.json, read by
       BuildingCatalog.readRecipes(); Recipe): what it uses, what it makes, who
       it needs and what it draws, each with the year it is known from and,
       perhaps, a piece of equipment it needs. The top-level figures of the
       template are the DEFAULT recipe, the one entry of a list that states no
       figure; a template with no list has that one recipe alone. In a city
       founded the 1900 way (Game.foundedUnfitted()) Recipes
       chooses, for the part of a stack that has the recipe piece fitted and the
       part that has not, the best recipe each can run at the city's prices, and
       sets this template's LIVE figures (makes, uses, jobs, electricity, gen,
       water, consumables) to the mix of the two weighted by their buildings
       (runRecipes()): everything that reads a building's figures reads the
       template, and a city's templates are its own, so the figures read are the
       recipe the buildings run and no reader changed. The default's figures,
       held in the list, are the top level as the file wrote it, which the live
       figures are set back to. */
    private java.util.List<Recipe> recipes;
    private String recipePieceId;
    private java.util.List<RecipeChange> recipeChanges = java.util.List.of();
    private Recipe runningFleet;
    // Live crew context and cached counts are rebuilt by the recipe pass after loading.
    private transient Game crewGame;
    private transient BuildingsStacks crewStack;
    private transient boolean crewChanged;
    private transient long[] changedCrew;
    private double recipeProduction, recipeLand;
    private Site recipeSite;
    private double steamRailShare;
    private double crackerPetrol = 0.55;

    /** Independent discovery undos, in code order, anchored to the immutable default. */
    public java.util.List<RecipeChange> getRecipeChanges() { return recipeChanges; }

    /** Installs independent changes before the template first runs. */
    public BuildingsTemplate setRecipeChanges(java.util.List<RecipeChange> changes) {
        if (recipes == null) recipes = java.util.List.of(Recipe.topLevelOf(this));
        recipeChanges = changes.stream().sorted(java.util.Comparator.comparing(RecipeChange::code)).toList();
        recipeProduction = production1;
        recipeLand = landSqFt;
        recipeSite = site;
        return this;
    }

    /** Whether an independent recipe change needs this piece. */
    public boolean changeNeeds(String piece) {
        return recipeChanges.stream().anyMatch(c -> piece.equals(c.piece()));
    }

    /** Utility output before any undo. */
    double recipeProduction() { return recipeProduction; }

    /** Ground before any undo. */
    double recipeLand() { return recipeLand; }

    /** The immutable modern extraction coefficient and site identity. */
    Site recipeSite() { return recipeSite; }

    /** Share of rail engines on steam, for the actual fuel invoice. */
    public double steamRailShare() { return steamRailShare; }

    /** Petrol per litre fed to this cracking unit after the chosen process. */
    public double crackerPetrol() { return crackerPetrol; }

    /** Sets the non-goods figures of the independent changes. */
    void runRecipeExtras(double production, double land, double steamRail, double petrol, double dig) {
        production1 = production;
        landSqFt = land;
        steamRailShare = steamRail;
        crackerPetrol = petrol;
        if (recipeSite != null) site = new Site(recipeSite.resource(), recipeSite.type(), recipeSite.sites(), dig);
    }

    private volatile String runsFitted, runsUnfitted;

    /**
     * Gives this building its recipes, in the order given; a copy, and null or empty is none (the one implicit default, its top level). Needs its
     * equipment set first. Does not touch the live figures: Recipes.apply() sets them.
     *
     * @throws IllegalArgumentException for a list that has not exactly one default, two recipes of one id, a recipe that needs a piece the building
     *                                  does not carry, or recipes that need two different pieces (at most one piece per template is the recipe
     *                                  piece); the catalogue reports it and drops the list
     */
    public BuildingsTemplate setRecipes(java.util.List<Recipe> list) {
        runsFitted = null;
        runsUnfitted = null;
        if (list == null || list.isEmpty()) {
            this.recipes = null;
            this.recipePieceId = null;
            return this;
        }
        java.util.Set<String> ids = new java.util.HashSet<>();
        int defaults = 0;
        String piece = null;
        for (Recipe r : list) {
            if (r == null) throw new IllegalArgumentException("a recipe is missing");
            if (!ids.add(r.getId())) throw new IllegalArgumentException("two recipes are called \"" + r.getId() + "\"");
            if (r.isDefault()) defaults++;
            String needs = r.getNeedsEquipment();
            if (needs == null) continue;
            if (getEquipment(needs) == null) throw new IllegalArgumentException("\"" + r.getId() + "\" needs \"" + needs + "\", which " + name + " does not carry");
            if (piece != null && !piece.equals(needs)) throw new IllegalArgumentException("recipes need two pieces of equipment (" + piece + ", " + needs + ")");
            piece = needs;
        }
        if (defaults != 1) throw new IllegalArgumentException("a list of recipes has " + defaults + " defaults, not one");
        this.recipes = java.util.List.copyOf(list);
        this.recipePieceId = piece;
        return this;
    }

    /** The calendar applies where there is no equipment path. Haulage counts the Truck Depot's own crews. */
    boolean qualificationsByYear() {
        return equipment.isEmpty() && truckRoom == 0;
    }

    /** Its recipes in the file's order; unmodifiable. A building with no list has one, its top level with undated qualifications. */
    public java.util.List<Recipe> getRecipes() {
        return recipes != null ? recipes : java.util.List.of(Recipe.topLevelOf(this));
    }

    /** The recipe of this id, or null if the building knows none of it. */
    public Recipe getRecipe(String id) {
        if (id != null && id.contains("~")) return RecipeChanges.decode(this, id);
        if (recipes == null) return Recipe.DEFAULT_ID.equals(id) ? Recipe.topLevelOf(this) : null;
        for (Recipe r : recipes) if (r.getId().equals(id)) return r;
        return null;
    }

    /** The default recipe: its top level, today's way (the one entry of a list that states no figure). */
    public Recipe defaultRecipe() {
        if (recipes != null) for (Recipe r : recipes) if (r.isDefault()) return r;
        return Recipe.topLevelOf(this);
    }

    /** Whether it has a choice of ways to run: an independent change or a list with more than the default in it. */
    public boolean hasRecipeChoice() { return !recipeChanges.isEmpty() || recipes != null && recipes.size() > 1; }

    /** The id of the piece of equipment its recipes need (at most one per template), or null where none does. */
    public String recipePieceId() { return recipePieceId; }

    /** The piece of equipment its recipes need, the template's "recipe piece": the buildings that have it run the recipes that need it, those that have not the ones that need nothing; null where no recipe needs one. */
    public Equipment recipePiece() { return recipePieceId == null ? null : getEquipment(recipePieceId); }

    /**
     * Sets this building's live figures to the recipes its two parts run, weighted by their buildings: `fitted` for `fittedBuildings` and
     * `unfitted` for `unfittedBuildings` (a part with no building weighs nothing; with none at all the fitted part's recipe, what a new building
     * fitted would run). A null recipe is the default. Mixed fleets retain their whole crew as well as the per-building figures.
     */
    public void runRecipes(Recipe fitted, long fittedBuildings, Recipe unfitted, long unfittedBuildings) {
        Recipe a = fitted != null ? fitted : defaultRecipe();
        Recipe b = unfitted != null ? unfitted : defaultRecipe();
        calendarDiplomaTransfer = 0;
        runsFitted = a.getId();
        runsUnfitted = b.getId();
        long na = Math.max(0, fittedBuildings), nb = Math.max(0, unfittedBuildings);
        if (na + nb == 0) na = 1;
        if (nb == 0 || a.getId().equals(b.getId())) {
            setFigures(a);
            return;
        }
        if (na == 0) {
            setFigures(b);
            return;
        }
        setFigures(RecipeChanges.compose(this, a, na, b, nb, java.util.Map.of(), a.getId()));
    }

    /** Sets the live figures to one recipe's, to the bit. */
    private void setFigures(Recipe r) {
        java.util.Map<Good, Double> made = new java.util.EnumMap<>(Good.class), used = new java.util.EnumMap<>(Good.class);
        made.putAll(r.makes());
        used.putAll(r.uses());
        this.makes = made;
        this.uses = used;
        for (JobType type : JobType.values()) jobsByEducation[type.ordinal()] = r.getJobs(type);
        runningFleet = r.hasFleetJobs() ? r : null;
        crewChanged = false;
        changedCrew = null;
        BuildingManager.postsMoved();   // the posts held for a pass are read afresh (AP5)
        this.electricityConsumption = r.getElectricity();
        this.gen = r.getGen();
        this.waterConsumption = r.getWater();
        this.consumables = r.getConsumables();
    }

    /** Retains the saved process decisions when independent equipment changes live figures. */
    void setRunningRecipeIds(String[] ids) {
        runsFitted = ids[0];
        runsUnfitted = ids[1];
    }

    /** The ids of the recipes the fitted part and the unfitted part last ran (runRecipes()), in that order; the default's where it has run none. A fresh array. */
    public String[] runningRecipeIds() {
        String fallback = defaultRecipe().getId();
        return new String[] { runsFitted == null ? fallback : runsFitted, runsUnfitted == null ? fallback : runsUnfitted };
    }

    /** Whether this recipe list has reached production since it was installed. */
    boolean hasRunningRecipes() { return runsFitted != null && runsUnfitted != null; }

    /* ----- WHEN IT FIRST EXISTED (0.7.123, batch I4; R2, 2026-11-05; research-design.md 2.1, 7) -----
       The research study (Jerus's start year 1900, 2026-10-10) asks every
       building after the start to say when it came ("since" in
       buildings.json): a building whose date is past the city's calendar
       will be one research or the world brings, later. Written at first on
       the rows the materials chains add, as a YEAR, so the catalogue
       carried its dates before research needed them (the orchestrator's
       recommendation on the study's Q3: today's row shape, and "since" on
       each new row - not the study's recipes list). A row that stood before
       1900 carries the start year itself; an undated row (nothing says when
       it came) is always known - every row before batch I4, and the ones R2
       left. Since R2 (slice B) the date may also be a CODE of the research
       catalogue ("PE4", research.json): the discovery that opens the
       building, known from its entry's month, history's (knownAt()); the
       year (getSince()) is then its entry's. WHAT READS IT: nothing in a
       city founded the default way, which has every building fitted and
       chooses none; R2b gates a 1900 city's orders by knownAt(). */
    private int since;
    private String sinceText = "";
    // PW9, REV-PW9 P1-b: an obsolete station remains in service, but the catalogue stops taking new orders.
    private int until;

    /** Last calendar year for new orders, inclusive; zero means no end. Standing and pending units keep operating. */
    public BuildingsTemplate setUntil(int year) { until = Math.max(0, year); return this; }

    public int getUntil() { return until; }

    /** Whether new orders remain available at this date, independent of when the technology was discovered. */
    public boolean offeredAt(int gameMonth) { return until == 0 || CityCalendar.yearOf(gameMonth) <= until; }

    /** Dates this building by a year: the year it first existed, the start year (1900) for one that stood before it; 0 or less is undated. */
    public BuildingsTemplate setSince(int year) {
        return setSince(year > 0 ? Integer.toString(year) : "");
    }

    /**
     * Dates this building by a year ("1902") or a research catalogue code ("PE4"): blank, null or a year of 0 or less is undated. A code that is
     * not in the catalogue is kept as written, reads as year 0 and is never known (BuildingCatalog reports it).
     */
    public BuildingsTemplate setSince(String text) {
        String s = text == null ? "" : text.trim();
        Integer asYear = s.isEmpty() ? null : Equipment.yearOf(s);
        if (asYear != null) {
            this.since = Math.max(0, asYear);
            this.sinceText = this.since > 0 ? Integer.toString(this.since) : "";
        } else {
            ResearchCatalog.Entry entry = s.isEmpty() ? null : ResearchCatalog.get().entry(s);
            this.since = entry == null ? 0 : entry.year();
            this.sinceText = s;
        }
        return this;
    }

    /** The year it first existed (a code's entry's year; 0 for a code that is not in the catalogue), or 0 for a row not yet dated. */
    public int getSince() { return since; }

    /** What the row says, as written: "" undated, "1902" a year, "PE4" a catalogue code. */
    public String getSinceText() { return sinceText; }

    /** Whether the catalogue offers it at a game month (month 1 = January 1900): from its year/code's month through its last order year, if any. */
    public boolean knownAt(int gameMonth) {
        return offeredAt(gameMonth) && (sinceText.isEmpty() || gameMonth >= ResearchCatalog.knownFrom(sinceText));
    }

    /**
     * Whether it is known at a game month in a city whose research may have found its code first (R3): knownAt(int), or from the month the city
     * found the code (Research.knownFrom()), while it remains offered. No research reads history's; a year is never found.
     */
    public boolean knownAt(int gameMonth, Research found) {
        return offeredAt(gameMonth) && (found == null ? knownAt(gameMonth)
                : sinceText.isEmpty() || gameMonth >= found.knownFrom(sinceText));
    }

    /* ----- THE RAW COAL A PREPARATION PLANT WASHES (0.7.126, batch I6; docs/studies/spec-materials.md 2.5, 2.10) -----
       A coking field's coal comes out of the ground raw - run-of-mine, ash
       and rock in it - and sells as thermal coal, tonne for tonne, until a
       Coal Preparation Plant washes it ("wash": 500000 in buildings.json,
       tonnes of raw coal a month at nameplate) into coking coal and thermal
       coal, the rest to spoil (sectors.CoalMining.flow(): the study's 3.3,
       275,000 t of coking and 100,000 t of thermal out of 500,000 t raw).
       Raw coal is not a good: it is a stream inside Coal Mining, as the
       refinery's cuts are, so the plant buys and makes nothing of its own
       and its owner's flow says what comes of it (Jerus's Q9, 2026-10-08: a
       separate building). Every other building washes none. */
    private double wash;

    /** Makes this a preparation plant washing `tonnesAMonth` of raw coal a month at nameplate; 0 or less is none. */
    public BuildingsTemplate setWash(double tonnesAMonth) {
        this.wash = Double.isFinite(tonnesAMonth) ? Math.max(0, tonnesAMonth) : 0;
        return this;
    }

    /** Tonnes of raw coal it washes a month at nameplate; 0 for every building but the Coal Preparation Plant (0.7.126). */
    public double getWash() { return wash; }



    //enums
    int[] jobsByEducation = new int[JobType.values().length];
    private int calendarDiplomaTransfer;
    private BuildingType category;
    
    //barebones constructor
    public BuildingsTemplate(String name, BuildingType category) {
        this.name = name;
        this.category = category;
    }
   /* 
    //partial constructor
    public BuildingsTemplate(String name, double cashCost, int constructionPoints,
            String category, double upkeep, int capacity, int constructionMaterials,
            int electricityConsumption) {
        this.name = name;
        this.cashCost = cashCost;
        this.constructionPoints = constructionPoints;
        this.category = category;
        this.upkeep = upkeep;
        this.capacity = capacity;
        this.constructionMaterials = constructionMaterials;
        this.electricityConsumption = electricityConsumption;
      
        //defualt 0 jobs
        for(int i = 0; i < jobsByEducation.length; i++) jobsByEducation[i] = 0;
    }
    
    //full constructor
    public BuildingsTemplate(String name, double cashCost, int constructionPoints,
            String category, double upkeep, int capacity, int constructionMaterials,
            int electricityConsumption, int coverage, double production1, 
            double production2, double productionModifier1, double productionModifier2) {
        this.name = name;
        this.cashCost = cashCost;
        this.constructionPoints = constructionPoints;
        this.category = category;
        this.upkeep = upkeep;
        this.capacity = capacity;
        this.constructionMaterials = constructionMaterials;
        this.electricityConsumption = electricityConsumption;
        this.coverage = coverage;
        this.production1 = production1;
        this.production2 = production2;
        this.productionModifier1 = productionModifier1;
        this.productionModifier2 = productionModifier2;
      
        //defualt 0 jobs
        for(int i = 0; i < jobsByEducation.length; i++) jobsByEducation[i] = 0;
        
    }
    */
    // setters (method chaining)

    public BuildingsTemplate setJobs(JobType type, int number) {
        jobsByEducation[type.ordinal()] = number;
        runningFleet = null;
        if (type == JobType.DIPLOMA || type == JobType.NO_DIPLOMA) calendarDiplomaTransfer = 0;
        BuildingManager.postsMoved();   // the posts held for a pass are read afresh (AP5)
        return this;
    }

    public BuildingsTemplate setCashCost(double cashCost) {
        this.cashCost = cashCost;
        // A price set by hand is today's price: its founding figure follows,
        // so the month's re-strike keeps it (0.7.42; see seedConstants()).
        if (!Double.isNaN(foundingCashCost)) foundingCashCost = cashCost * struckAt;
        return this;
    }

    /**
     * THE FUNNEL FOR THE BUILDINGS' MONEY (EP1, Jerus 2026-10-30: "1900 price level"). The data file and the built-in definitions both write
     * today's figures, thousands at 2025's price level; this prices the cash cost, the upkeep, the consumables and a pipeline's kilometre on land
     * at the founding's, each times PriceLevel.FACTOR, once, where the template is made (BuildingCatalog.readBuilding and the end of BuildingManager.initializeBuiltInTemplates),
     * before anything is seeded, so the founding figures the seeding captures are already the founding's. Points, materials and every physical
     * quantity are untouched: only the dollars move, and the dollars a build also pays (the materials' price, the builders' wages) carry the
     * same factor from Good and PayTier, so a house costs the same share of a wage that it did.
     */
    BuildingsTemplate pricedAtFoundingLevel() {
        this.cashCost *= PriceLevel.FACTOR;
        this.upkeep *= PriceLevel.FACTOR;
        this.consumables *= PriceLevel.FACTOR;
        this.onshoreCashPerKm *= PriceLevel.FACTOR;
        // ...and a recipe's consumables, the same figure in the same units, once (R1c): the default's, which are the top level's, stay equal to it.
        if (recipes != null) {
            java.util.List<Recipe> priced = new java.util.ArrayList<>();
            for (Recipe r : recipes) priced.add(r.withConsumablesTimes(PriceLevel.FACTOR));
            this.recipes = java.util.List.copyOf(priced);
        }
        return this;
    }

    public BuildingsTemplate setConstructionPoints(int constructionPoints) {
        this.constructionPoints = constructionPoints;
        return this;
    }

    public BuildingsTemplate setCapacity(int capacity) {
        this.capacity = capacity;
        return this;
    }

    public BuildingsTemplate setUpkeep(double upkeep) {
        this.upkeep = upkeep;
        // ...and the same for the upkeep (0.7.42).
        if (!Double.isNaN(foundingUpkeep)) foundingUpkeep = upkeep * struckAt;
        return this;
    }

    /**
     * Sets the cash cost and the upkeep from figures in founding money (R1g's dated home, Recipes.dateHomes()): the founding figures exactly
     * these, today's struck from them at the unit the template was last struck at, as seedConstants() does. A home dated again and again so
     * stands where one dated once at the same scale does, to the bit, where setCashCost() times a ratio would drift a bit a month.
     */
    public BuildingsTemplate setFoundingCosts(double cash, double upkeep) {
        rememberFounding();
        foundingCashCost = cash;
        foundingUpkeep = upkeep;
        cashCost = cash / struckAt;
        this.upkeep = upkeep / struckAt;
        return this;
    }

    public BuildingsTemplate setConstructionMaterials(int constructionMaterials) {
        this.constructionMaterials = constructionMaterials;
        return this;
    }

    public BuildingsTemplate setElectricityConsumption(int electricityConsumption) {
        this.electricityConsumption = electricityConsumption;
        return this;
    }

    public BuildingsTemplate setWaterConsumption(double waterConsumption) {
        this.waterConsumption = waterConsumption;
        return this;
    }

    public BuildingsTemplate setLandSqFt(double landSqFt) {
        this.landSqFt = landSqFt;
        return this;
    }

    public BuildingsTemplate setRoadLoad(double roadLoad) {
        this.roadLoad = roadLoad;
        return this;
    }

    public BuildingsTemplate setCoverage(int coverage) {
        this.coverage = coverage;
        return this;
    }

    public BuildingsTemplate setProduction1(double production1) {
        this.production1 = production1;
        return this;
    }

    public BuildingsTemplate setProduction2(double production2) {
        this.production2 = production2;
        return this;
    }

    public BuildingsTemplate setProductionModifier1(double productionModifier1) {
        this.productionModifier1 = productionModifier1;
        return this;
    }

    public BuildingsTemplate setProductionModifier2(double productionModifier2) {
        this.productionModifier2 = productionModifier2;
        return this;
    }

    public BuildingsTemplate setNationalized(boolean nationalized) {
        this.nationalized = nationalized;
        return this;
    }

    public BuildingsTemplate setId(int id) {
        this.id = id;
        return this;
    }

    public BuildingsTemplate setCare(CareType care) {
        this.care = care == null ? CareType.NONE : care;
        return this;
    }

    public BuildingsTemplate setSafety(SafetyType safety) {
        this.safety = safety == null ? SafetyType.NONE : safety;
        return this;
    }

    public BuildingsTemplate setTeaches(EducationType teaches) {
        this.teaches = teaches == null ? EducationType.NONE : teaches;
        return this;
    }

    /** The field this Research Lab researches (R4); null clears it. */
    public BuildingsTemplate setResearches(ResearchCatalog.Field field) {
        this.researches = field;
        return this;
    }

    public BuildingsTemplate setSource(Source source) {
        this.source = source == null ? Source.FRESH : source;
        return this;
    }

    /** What it draws from: FRESH for every building but a desalination plant (see the field's note). */
    public Source getSource() {
        return source;
    }

    /** A water works that draws the sea: a Desalination Plant (0.7.59). */
    public boolean isSeaWater() {
        return category == BuildingType.WATER && source == Source.SEA;
    }

    /** A water works that draws fresh water, held to the city's limit: a Water Treatment Plant. */
    public boolean isFreshWater() {
        return category == BuildingType.WATER && source == Source.FRESH;
    }
    
    //getters
    public double getCashCost() {
        return cashCost;
    }

    /**
     * The cash cost as the catalogue states it (ET2): buildings.json's figure, in thousands of founding dollars,
     * before the unit and the expected price level it is struck at (seedConstants()) - which the price level and a
     * currency reform never move. The cash cost itself where none was struck. SitePreparation prices a foothill pad
     * in points against a House's, so the points do not drift with prices.
     */
    public double getFoundingCashCost() {
        return Double.isNaN(foundingCashCost) ? cashCost : foundingCashCost;
    }

    /** The upkeep as the catalogue states it, in founding money, as getFoundingCashCost() states the cash cost; the upkeep itself where none was struck. */
    public double getFoundingUpkeep() {
        return Double.isNaN(foundingUpkeep) ? upkeep : foundingUpkeep;
    }

    public int getConstructionPoints() {
        return constructionPoints;
    }

    private HousingRecipe housingRecipe;

    /** Fixed dwelling/rights metadata, separate from the structure's physical recipe. */
    public HousingRecipe getHousingRecipe() {
        if (getCategory() != BuildingType.RESIDENTIAL) return null;
        return housingRecipe == null ? HousingRecipe.compatible(this) : housingRecipe;
    }

    public BuildingsTemplate setHousingRecipe(HousingRecipe recipe) {
        if (getCategory() != BuildingType.RESIDENTIAL || recipe == null
                || recipe.doors() != getDwellings() || recipe.capacity() != getCapacity())
            throw new IllegalArgumentException("Housing mix differs from physical template");
        housingRecipe = recipe;
        return this;
    }

    public int getDwellings() {
        return dwellings;
    }

    public BuildingsTemplate setDwellings(int dwellings) {
        this.dwellings = dwellings;
        return this;
    }

    /**
     * How big a household one of these units takes, in people.
     *
     * THE SIZE OF THE FLAT, not of the building. Capacity is how many the block
     * holds; this is how many fit behind one front door, and until 2026-09-07
     * nothing in the game knew the difference - homes were a pooled count, so a
     * family of six could "live" in a studio because the city had eighty spare
     * doors somewhere.
     *
     * Rounded to the nearest person. A Low-Rise averages two and a half, which
     * is a real mix of flats rather than a half-person, and three is the size
     * that mix will take: the block is a little crowded when every unit is
     * full, which is true of low-rise blocks. Falling back to four for anything
     * that declares no dwellings is the House's own ratio and the same guess
     * BuildingManager.getTotalHomes() already makes.
     */
    public int homeSize() {
        if (getCategory() != BuildingType.RESIDENTIAL || capacity <= 0) return 0;
        if (dwellings <= 0) return 4;
        return Math.max(1, (int) Math.round(capacity / (double) dwellings));
    }

    /**
     * True for a flat too small to put a child in.
     *
     * Jerus: "only single adults can occupy them, or well two people, so any
     * other structure is not allowed." Derived from the size rather than
     * flagged per building, so the rule holds for any one- or two-person unit
     * anybody adds later - a constant nobody has to remember to set.
     */
    public boolean adultsOnly() {
        int size = homeSize();
        return size > 0 && size <= 2;
    }

    public int getCapacity() {
        return capacity;
    }

    public double getUpkeep() {
        return upkeep;
    }

    public int getConstructionMaterials() {
        return constructionMaterials;
    }

    public int getElectricityConsumption() {
        return electricityConsumption;
    }

    public double getWaterConsumption() {
        return waterConsumption;
    }

    public double getLandSqFt() {
        return landSqFt;
    }

    public double getRoadLoad() {
        return roadLoad;
    }

    /* =======================================================================
       WHAT A MODE IS GOOD AT (2026-09-16)

       Two numbers that turn three identical roads into three different modes.
       Everything standing today reads zero for both and behaves exactly as it
       always has; see InfrastructureManager for why every mode is written as a
       RELIEF on an unchanged baseline rather than as a penalty on it.
       ======================================================================= */

    private double freightGrade;
    private double transitCapacity;

    /**
     * How much of this road is built for lorries, 0 to 1.
     *
     * A gravel road is 0 and a highway is 1, and the thing it buys is not
     * capacity - that is the `capacity` field and always was - but the fact
     * that a tonne of ore on a grade-separated highway costs the network less
     * than the same tonne through streets that also have school runs on them.
     * Ore is the traffic most improved by not sharing, which is why this
     * relieves BULK hardest and GOODS a little.
     */
    public BuildingsTemplate setFreightGrade(double grade) {
        this.freightGrade = Math.max(0, Math.min(1, grade));
        return this;
    }

    public double getFreightGrade() { return freightGrade; }

    /**
     * Whether this is a highway (FR7, 2026-10-18): a road that is fully
     * grade-separated, a freight grade of 1. It carries the city's through
     * trips and gives no access, so its capacity is not the streets'
     * (InfrastructureManager, STREETS AND HIGHWAYS, TWO NEEDS). Only the
     * Elevated Highway is one; the Paved Road's 0.35 is a street.
     */
    public boolean isHighway() { return freightGrade >= 1; }

    /**
     * Commuter journeys a month this carries OFF the road, if it is transit.
     *
     * Zero for everything that is not, which is everything that existed before
     * today. It is deliberately not the same field as `capacity`: road
     * capacity is a pool anything may use and this is a pool only people may
     * use, and adding them would let a metro line carry ore.
     */
    public BuildingsTemplate setTransitCapacity(double riders) {
        this.transitCapacity = Math.max(0, riders);
        return this;
    }

    public double getTransitCapacity() { return transitCapacity; }

    /** True for a building whose whole purpose is carrying people. */
    public boolean isTransit() { return transitCapacity > 0; }

    private double railCapacity;

    /**
     * Tonnes a month this can haul across the city boundary, if it is rail.
     *
     * Separate from transitCapacity for the reason that one is separate from
     * `capacity`: they are three different pools and a thing that can carry
     * one of them cannot carry the others. A metro does not move ore and a
     * freight line does not move commuters.
     */
    public BuildingsTemplate setRailCapacity(double tonnes) {
        this.railCapacity = Math.max(0, tonnes);
        return this;
    }

    public double getRailCapacity() { return railCapacity; }

    private double stationTonnes;

    /**
     * Tonnes a month a station sorts (FR7, 2026-10-18): the Rail Depot's
     * 50,000 and the Rail Terminal's 500,000; none for every other building.
     *
     * WHY IT IS ITS OWN FIELD AND NOT railCapacity READ TWICE. railCapacity
     * is the track, and a station's own is still track - its connection to
     * the main line - but track alone carries nothing: cars from a siding are
     * sorted into trains at a yard, so what a city rails past its works' own
     * sidings is capped by the stations it has (sectors.Freight, THE
     * STATIONS). Before FR7 the three rail rungs were one ladder of tonnes
     * and nothing tied a spur or a line to a yard.
     */
    public BuildingsTemplate setStationTonnes(double tonnes) {
        this.stationTonnes = Math.max(0, tonnes);
        return this;
    }

    public double getStationTonnes() { return stationTonnes; }

    /** True for a building that is a station: it sorts tonnes (getStationTonnes() &gt; 0). */
    public boolean isStation() { return stationTonnes > 0; }

    private boolean siding;

    /**
     * Whether this track is a siding into one works (FR7): the Rail Spur, and
     * no other. A siding's tonnes are loaded at the works' own loop and run
     * as a unit train that needs no yard, so bulk may be railed up to the
     * spurs' capacity without a station (sectors.Freight, THE STATIONS).
     */
    public BuildingsTemplate setSiding(boolean siding) {
        this.siding = siding;
        return this;
    }

    public boolean isSiding() { return siding; }

    private boolean hydro;

    /**
     * Whether this power station needs a river with a drop on the ground the city owns (HY1): the Hydro Station, and no
     * other. Declared in buildings.json as "hydro": true. Its order is held to the slots the city's hydro sites hold
     * (Game.hydroSlotsFree(), HydroSites), refused NO_RIVER past them, and it stands on any ground, steep too, as a
     * mine does (Game.standsAnywhere()).
     */
    public BuildingsTemplate setHydro(boolean hydro) {
        this.hydro = hydro;
        return this;
    }

    public boolean isHydro() { return hydro; }

    /* ===== THE POWER ROWS (PW1; spec-electricity 2.3, 2.5) ===== */

    /** A power station's nameplate, kW: what it can put out in an hour, past its average (production1). Absent: its production1 (buildings.json "nameplate"). */
    private double nameplate;

    /** The good a fuelled station burns, by its Good name ("THERMAL_COAL"); blank for one that burns none (buildings.json "fuel"). */
    private String fuel = "";

    /** A fuelled station's heat rate, Btu of fuel a kWh, as the sources state it (buildings.json "heatRate"). */
    private double heatRate;

    /** A station's variable upkeep, US$ a MWh at today's level (buildings.json "variableUpkeep"). */
    private double variableUpkeep;

    /** What kind of weather-bound output a station makes: "wind" for the Wind Farm, blank for the rest (buildings.json "variable"). */
    private String variable = "";

    public BuildingsTemplate setNameplate(double kw) { this.nameplate = kw; return this; }
    public BuildingsTemplate setFuel(String good) { this.fuel = good == null ? "" : good; return this; }
    public BuildingsTemplate setHeatRate(double btuPerKwh) { this.heatRate = btuPerKwh; return this; }
    public BuildingsTemplate setVariableUpkeep(double usdPerMwh) { this.variableUpkeep = usdPerMwh; return this; }
    public BuildingsTemplate setVariable(String kind) { this.variable = kind == null ? "" : kind; return this; }

    /** The station's nameplate, kW: the row's, or with none its production1. */
    public double getNameplate() { return nameplate > 0 ? nameplate : getProduction1(); }

    /** The good the station burns; null when it burns none or names one the game does not have. */
    public Good getFuel() {
        if (fuel == null || fuel.isBlank()) return null;
        try {
            return Good.valueOf(fuel.trim());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    public double getHeatRate() { return heatRate; }

    public double getVariableUpkeep() { return variableUpkeep; }

    /** Whether this station's output is the wind's, shaped by the weather (PowerDispatch.windAt()). */
    public boolean isWind() { return "wind".equals(variable); }

    /** Whether this station's output is the sun's, shaped by the day and the weather (PowerDispatch.solarAt(); PW2): buildings.json "variable": "solar". */
    public boolean isSolar() { return "solar".equals(variable); }

    /**
     * The share of its average a station counts as firm alone (PW3): a wind farm's and a solar farm's output in the year's peak hours
     * over its average with no other variable row standing, at the US fleet's place on a tracker (PowerDispatch.windCredit(0),
     * solarCredit(NaN, true, 0)); every other row all of it. A city's own reads its place and share (BuildAdvice.credit()).
     */
    public double credit() {
        return isWind() ? PowerDispatch.windCredit(0) : isSolar() ? PowerDispatch.solarCredit(Double.NaN, true, 0) : 1;
    }

    /* ----- THE COOLING WATER AND THE BUILD-TIME FLOOR (PW2, 2026-11-23; spec-electricity 2.3) -----
       A steam plant (the coal, the oil-fired and the biomass plant; PW4's reactor) is cooled by water drawn once-through from
       the sea, a lake or a river the city owns, and takes nothing from the city's water: EIA's plant data has a tower-cooled
       coal plant consume 500 gallons a MWh, 10,085 of the game's water units a month at a 325 MW plant's full run, past what
       the fresh water limit (J2) carries [S5]. So it stands only where the city owns water, and an order without is refused
       NO_WATER (Game.hasCoolingFor()), beside HY1's NO_RIVER. A dry-cooled row is later work.

       And a power plant takes its months whatever the crews (Bromilow's rule gives a building its crew by its points,
       BuildingManager.CREW_SCALE_EXPONENT): EIA's and Sargent & Lundy's lead times, a coal plant's 60 months, a turbine's 24
       [S1, S10]. A stack of a row with buildMonths is worked no faster than its points on site over those months
       (BuildingManager.monthCap()), so one ordered alone stands no sooner, and a quote waits no less. Absent, no floor. */

    /** Whether it is cooled by water the city owns (buildings.json "cooling": true). */
    private boolean cooling;

    /** The fewest months it is built in, whatever the crews; 0 for no floor (buildings.json "buildMonths"). */
    private int buildMonths;

    public BuildingsTemplate setCooling(boolean cooling) { this.cooling = cooling; return this; }

    public BuildingsTemplate setBuildMonths(int months) { this.buildMonths = Math.max(0, months); return this; }

    /** Whether it needs owned sea, lake or river to cool it (PW2): the steam rows. */
    public boolean cooling() { return cooling; }

    /** The fewest months it is built in, whatever the crews; 0 for none (PW2). */
    public int buildMonths() { return buildMonths; }

    /** Units of fuel the station burns a kWh: its heat rate over the fuel's heat content; 0 with no fuel, no heat rate or no heat content. */
    public double fuelPerKwh() {
        double content = PowerDispatch.heatContentMJ(getFuel());
        if (!(heatRate > 0) || !(content > 0)) return 0;
        return heatRate * PowerDispatch.MJ_PER_BTU / content;
    }

    private BridgeWorks.Kind bridge;

    /**
     * Which long bridge this is (ET6): the Highway Bridge, the Rail Bridge and the Road Bridge, and no other building. Declared
     * in buildings.json as "bridge": "HIGHWAY" | "RAIL" | "ROAD". A bridge's template prices its two landings only, one plot of
     * deck at each end; the span is billed per order, by the length and the depth of the crossing the model surveys
     * (BridgeSurvey, BridgeWorks), and an order is refused NO_BRIDGE where the survey finds none (Game.hasBridgeFor()).
     * It has no capacity: it joins two landmasses (Bridges), it carries nothing the roads' arithmetic counts.
     */
    public BuildingsTemplate setBridge(BridgeWorks.Kind kind) {
        this.bridge = kind;
        return this;
    }

    /** The kind of long bridge this is, or null for every other building. */
    public BridgeWorks.Kind bridgeKind() { return bridge; }

    /** Whether this is a long bridge (ET6). */
    public boolean isBridge() { return bridge != null; }

    private double truckRoom;

    /**
     * Trucks a Truck Depot keeps (FR2): Freight's Haulage division's room;
     * none for every other building.
     */
    public BuildingsTemplate setTruckRoom(double trucks) {
        this.truckRoom = Math.max(0, trucks);
        return this;
    }

    public double getTruckRoom() { return truckRoom; }

    /* =======================================================================
       WHAT KIND OF TRAFFIC THIS BUILDING MAKES (2026-09-16)

       roadLoad is one number and it always meant two things. These three split
       it - and they SPLIT it, they do not replace it. loadOf(COMMUTERS) +
       loadOf(GOODS) + loadOf(BULK) is getRoadLoad() exactly, for every
       building, so the network sums to what it always summed to and this
       whole step is a decomposition rather than a rebalance. Which mode
       carries which stream is step three; this is the plumbing under it.

       WHERE THE SHARES COME FROM, AND IT IS NOT A GUESS. Least squares against
       the catalogue itself, on the three things a building obviously has:

           roadLoad  =  0.726 x jobs  +  0.878 x homes  +  0.0386 x tonnes/mo

       R-squared 0.74 over the fifty-six buildings that load a road at all. Two
       things are worth reading out of that fit.

       ONE: the implied rate is 0.0386/0.726, or ONE WORKER PER NINETEEN TONNES
       A MONTH. A truck carries about twenty. Nobody set out to encode that -
       it fell out of numbers that were tuned one building at a time over
       months - and it is the strongest evidence available that the existing
       table was already a freight model that nobody had written down. The
       constant below is twenty rather than nineteen because a truckload is a
       reason and a regression coefficient is not; the shares move by under a
       percentage point either way.

       TWO: the residuals are all explainable and all in the same direction.
       An Iron Mine is +280 over the fit, because heavy vehicles on an unpaved
       approach are worse than their tonnage; a Penitentiary is -288 and a
       Long-Term Care Complex -136, because their occupants do not commute
       however many staff they have; a University is +258 and a Medical School
       +177, because students travel and this fit only counts wages. Every one
       of those is a real fact the fit cannot see.

       AND NONE OF IT MATTERS HERE, which is the point of splitting rather than
       replacing. The fit supplies the SHARE; the stored roadLoad supplies the
       MAGNITUDE. A mine keeps its 420 and simply learns that 69% of it is ore.
       ======================================================================= */

    /** One worker's monthly travel, as tonnes of freight. A truckload. See above. */
    public static final double TONNES_PER_WORKER = 20;

    /** A home's monthly travel, as workers. Commuting, plus the shopping and the school run. */
    public static final double WORKERS_PER_HOME = 1.2;

    /**
     * This building's road load, split by what is actually moving.
     *
     * The three sum to getRoadLoad(). A building with jobs and no throughput
     * is all commuters, which is every school, hospital, prison and office in
     * the game; a building with neither - and there are none today - would be
     * called commuters rather than divided by zero.
     */
    public double loadOf(Traffic stream) {
        if (stream == null || roadLoad <= 0) return 0;

        double commuters = WORKERS_PER_HOME * makes(Good.HOUSING);
        for (JobType job : JobType.values()) commuters += getJobs(job);

        /*
         * A RAIL TERMINAL'S THROUGHPUT IS BULK ON THE ROAD, at one end of it.
         * The wagon does the long haul and a lorry does the last mile between
         * the siding and the works, so a terminal that would otherwise read as
         * a pure office - it makes nothing and uses nothing - reads as what it
         * is: a few hundred people and a very great many trucks. Zero for
         * every building that is not rail, so nothing else moved by a bit.
         */
        double goods = 0, bulk = railCapacity / TONNES_PER_WORKER;
        for (java.util.Map<Good, Double> side : java.util.List.of(makes, uses)) {
            for (java.util.Map.Entry<Good, Double> e : side.entrySet()) {
                Traffic t = e.getKey().traffic();
                if (t == null) continue;
                double tonnes = e.getValue() * e.getKey().tonnesPerUnit() / TONNES_PER_WORKER;
                if (t == Traffic.BULK) bulk += tonnes; else goods += tonnes;
            }
        }

        double total = commuters + goods + bulk;
        if (total <= 0) return stream == Traffic.COMMUTERS ? roadLoad : 0;

        /*
         * THE LAST STREAM TAKES THE REMAINDER rather than its own share, so
         * the three add to roadLoad to the bit rather than to within three
         * roundings of it. The network's total is what has to be preserved and
         * this is the cheapest way to make that arithmetic rather than a
         * tolerance. The remainder is taken from the two shares' sum, in
         * the order they are added back (LX1, 2026-11-17): taken one at a
         * time it was rounded twice, and the Boutique's 8 of road load on
         * 7 pieces came back as 7.999999999999999.
         */
        double asCommuters = roadLoad * commuters / total;
        double asGoods = roadLoad * goods / total;
        switch (stream) {
            case COMMUTERS: return asCommuters;
            case GOODS:     return asGoods;
            default:        return roadLoad - (asCommuters + asGoods);
        }
    }

    public int getCoverage() {
        return coverage;
    }

    public double getProduction1() {
        return production1;
    }

    public double getProduction2() {
        return production2;
    }

    public double getProductionModifier1() {
        return productionModifier1;
    }

    public double getProductionModifier2() {
        return productionModifier2;
    }

    public boolean getNationalized() {
        return nationalized;
    }
    public int getJobs(JobType type) {
        return JobQualifications.posts(type, undatedJobs(type), calendarDiplomaTransfer);
    }

    /** Standing labour demand uses the fleet's own crew, including individual reclassifications. */
    long standingJobs(JobType type, long quantity) {
        if (crewChanged && crewStack.getQuantity() == quantity) return changedCrew()[type.ordinal()];
        if (runningFleet == null) return quantity * getJobs(type);
        return runningFleet.fleetJobs(type, quantity) + quantity * JobQualifications.posts(type, 0, calendarDiplomaTransfer);
    }

    /** One standing unit's payroll share when the fleet has an unequal crew mix. */
    double averageJobs(JobType type) {
        if (crewChanged && crewStack.getQuantity() > 0) return changedCrew()[type.ordinal()] / (double) crewStack.getQuantity();
        if (runningFleet == null) return getJobs(type);
        return runningFleet.averageJobs(type) + JobQualifications.posts(type, 0, calendarDiplomaTransfer);
    }

    /** The live stack whose crew the recipe pass supplied. */
    void bindCrew(Game game, BuildingsStacks stack) {
        crewGame = game;
        crewStack = stack;
    }

    /** A template may first reach the recipe pass before it has any stack. */
    void attachCrewStack(BuildingsStacks stack) {
        if (crewGame != null && crewStack == null) crewStack = stack;
    }

    /** A physical edit invalidates the whole crew even when the recipe selection stays the same. */
    void clearFleetJobs(BuildingsStacks stack) {
        if (stack == crewStack) {
            crewChanged = true;
            changedCrew = null;
        } else if (crewStack == null) runningFleet = null;
    }

    /** Detaches the old city's crew before the stacks are replaced. Fitted cities use the catalogue process. */
    void restoreCrew(boolean historical) {
        crewGame = null;
        crewStack = null;
        crewChanged = false;
        changedCrew = null;
        if (historical) return;
        if (hasRunningRecipes()) {
            setFigures(defaultRecipe());
            runsFitted = null;
            runsUnfitted = null;
            if (!recipeChanges.isEmpty())
                runRecipeExtras(recipeProduction, recipeLand, 0, 0.55, recipeSite == null ? 0 : recipeSite.dig());
        }
        dateJobs(1);
    }

    private long[] changedCrew() {
        if (changedCrew == null) changedCrew = RecipeChanges.crewAt(crewGame, this, crewStack.getUnfittedView(),
                crewStack.getQuantity(), runningRecipeIds());
        return changedCrew;
    }

    /** The selected recipe's jobs before the historical city's qualification adjustment. */
    int undatedJobs(JobType type) {
        return jobsByEducation[type.ordinal()];
    }

    /** Applies the month's qualification adjustment to the standing process crew. */
    void dateJobs(double share) {
        int transfer = JobQualifications.transferred(undatedJobs(JobType.DIPLOMA), share);
        if (transfer == calendarDiplomaTransfer) return;
        calendarDiplomaTransfer = transfer;
        BuildingManager.postsMoved();
    }
    
    public String getName() {
        return this.name;
    }
    
    public BuildingType getCategory() {
        return category;
    }
    
    public int getId(){
        return id;
    }

    public CareType getCare() {
        return care;
    }

    /** The licence this building's practice needs, or null. See the field's note. */
    public BuildingsTemplate setRequiresLicence(JobType licence) {
        this.requiresLicence = licence;
        return this;
    }

    /** The licence this building's practice needs, or null if it needs none. */
    public JobType getRequiresLicence() { return requiresLicence; }

    /** How many posts here need that licence - what the gate is measured against. */
    public int getLicensedPosts() {
        return requiresLicence == null ? 0 : getJobs(requiresLicence);
    }

    public SafetyType getSafety() {
        return safety;
    }

    public EducationType getTeaches() {
        return teaches;
    }

    /** The field this building is a Research Lab of (R4), or null for every other building. */
    public ResearchCatalog.Field getResearches() {
        return researches;
    }
 
   
        
    
    //sum of all jobs
    public int getTotalJobs() {
        int sum = 0;
        for (int j: jobsByEducation) sum += j;
        return sum;
    }

    /**
     * What a building costs and what it costs to run, in the new unit.
     *
     * THIS IS THE ONE THAT WOULD HAVE BITTEN HARDEST. Building costs live in
     * buildings.json in founding dollars, so a city that lopped two zeros and
     * left them alone would find a House costing a hundred times its real price
     * the next morning - the same trap as every other money constant, except
     * this one is in a data file where nobody would think to look for it.
     *
     * Everything else on a template is physical: capacity, dwellings,
     * construction points, materials, square feet, road load, production. None
     * of it moves.
     */
    public void redenominate(double scale) {
        rememberFounding();
        cashCost *= scale;
        upkeep   *= scale;
        if (scale > 0) struckAt /= scale;
    }


    /**
     * What this building cost when the catalogue was read, before any currency
     * reform - so a reformed city that reloads can divide it again.
     *
     * buildings.json is in FOUNDING dollars and is re-read from scratch every
     * time a game starts, so the save carries the UNIT and this carries the
     * price the unit applies to. Keeping the founding figure rather than
     * scaling in place is what makes seedConstants() idempotent: applying the
     * same unit twice is a no-op, which is what a re-seed has to be.
     */
    private double foundingCashCost = Double.NaN;
    private double foundingUpkeep   = Double.NaN;

    /**
     * What the founding figures were last divided by to give today's: the
     * unit over the expected price level at the last re-seed, over any reform
     * since. A price set by hand (setCashCost(), setUpkeep() - a fixture's,
     * or the catalogue's before any seed) is today's price, and its founding
     * figure is it times this, so the next re-seed lands on it.
     *
     * WHY (0.7.42): Game re-strikes every template at the expected price
     * level at the top of every month (Game.restrikeMoneyConstants()), where
     * it re-seeded only on the load of a reformed city before. A price set
     * by hand after the first re-seed was undone at the next month's top -
     * BankCheck's branch, made dear or free on purpose, was back at the
     * catalogue's price a month later.
     */
    private double struckAt = 1;

    /** Re-seeds this template's price at a given unit (since 0.7.42, the unit over the expected price level). See Denomination. */
    public void seedConstants(double unit) {
        if (Double.isNaN(foundingCashCost)) {
            foundingCashCost = cashCost;
            foundingUpkeep   = upkeep;
        }
        cashCost = foundingCashCost / unit;
        upkeep   = foundingUpkeep / unit;
        struckAt = unit;
    }

    /**
     * ...and a reform moves the founding figure with it, so that a LATER
     * re-seed at the new unit lands in the same place. Without this, a city
     * that reformed twice and then reloaded would divide by the second unit
     * from a base that had already been divided by the first.
     */
    private void rememberFounding() {
        if (Double.isNaN(foundingCashCost)) {
            foundingCashCost = cashCost;
            foundingUpkeep   = upkeep;
        }
    }

}
