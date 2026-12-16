package ham.citybuildersim;

import ham.citybuildersim.ui.FirstHourBench;
import ham.citybuildersim.ui.Money;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * The Build overview's advice (0.7.24): BuildAdvice's rule held to NEEDS
 * YOU's list, to the quote, and to the model's own figures, in a played
 * city - and the categories it is filed under.
 *
 * WHY. WHAT WOULD HELP MOST tells a player what to build and how many, and
 * each card's Build button spends the treasury on that. A rule that read a
 * need NEEDS YOU does not list, counted past what closes it, quoted a price
 * the Build button would not charge, or promised a figure the month would
 * not reach would be a confident wrong answer on the front page of the game.
 * It is advice, not a model change, so nothing in the default playtest
 * reaches it: this is the only place it is played.
 *
 * What this has to prove:
 *   1. THE CATEGORIES: the strip's fourteen, each once, the five renamed by
 *      the old label still landing on the new; every building in exactly one.
 *   2. NEEDS YOU'S NEEDS, IN ITS ORDER: every suggestion is a need NEEDS YOU
 *      lists, one a city-built building answers, in the list's order, at
 *      most three and one per need - and a need it passed over before the
 *      last one it took is one what is on site already answers, or one no
 *      building can help.
 *   3. THE COUNT AND THE PRICE (0.7.51): the count is the least that keeps
 *      the need ahead at its projection after what is on site, at the
 *      staffed capacity the model counts - one fewer does not; the price is
 *      Game.quoteBuild() for it, to the bit; and the building fits the land
 *      the cards before it leave, or none that closes the need does.
 *      3b. THE CASH, NO CAP: every count is what keeps its need ahead
 *      whatever the cash, and the plan needs credit exactly when the cash the
 *      ones before left is short of its quote - by that much; with no cash,
 *      every one, its count unchanged. (Until 0.7.51 the count was cut to
 *      what the cash left afforded.)
 *   4. BEFORE AND AFTER, BY THE MODEL: in a twin of the city, the order and
 *      what is on site built standing and the month's own services pass run
 *      on it, every suggestion's figure is the one the model reads - and the
 *      same for an order of every measure a city category opens on.
 *   5. THE STAFFING WEIGHTING: in a city short of one job type, of two
 *      buildings alike in everything but how many of those posts they have,
 *      the advice takes the one with fewer.
 *   6. NOTHING NEEDED, NOTHING SUGGESTED: a city NEEDS YOU lists no
 *      city-built need for gets no suggestion.
 *   7. LAND COUNTED (0.7.51): a card's figure is, since 0.7.101, its order
 *      over its life - its quote for the count, its ground at landValue()
 *      and its running - over what it will serve over that life, to the bit,
 *      on the land the cards before leave (its quote for one and its ground
 *      over what one serves until then, a road's with its running over its
 *      life since 0.7.70; RoadCheck holds the rest);
 *      with no ground free, the land office's prices at nothing pick the
 *      road that is cheapest to build and keep, and at ten times the price
 *      past which the road that needs the least ground a trip is the
 *      cheapest with it, that road.
 *   8. SLACK BUILT: a served card is at 100% of its demand projected and
 *      SLACK past it, and one fewer does not cover that projected demand.
 *   9. NO HIGHER EDUCATION WITHOUT ITS PIPELINE: a college or university row
 *      wants no more than would come and no more than would be hired, and a
 *      first school half the smallest; a city with students and no posts
 *      for them gets no row and no card until the posts come; and the
 *      playtest's month-9 university is gone.
 *  10. SIZED TO THE PROJECTION: a card's growth is the businesses'
 *      growthFactor() over its wait and their horizon, to the bit, and a
 *      rising population never orders fewer.
 *  11. THE RUN: "Build all three" places the cards' orders in their order,
 *      goes all the way exactly when no card is short of land and otherwise
 *      stops at the first that is, for land; and what it charges is the
 *      header's total, Game.buildRunInvoice().
 *  12. CARE IS THE BEDS LESS THE PRICED OUT (0.7.106, Jerus's A20): with
 *      half of those the beds could take priced out, NEEDS YOU's care row
 *      carries the staffed beds less them and reads them served over its
 *      people, lower than the beds alone; Build's ring reads the same; an
 *      order's after is the beds and its staffed places less the month's
 *      priced out; with nobody priced out, the beds.
 *  13. A BERTH PAYS BACK (FR3): a city with no coast is advised no berth;
 *      with one, a berth is advised once the kind's uncovered tonnes reach
 *      WORTH_A_BERTH / the port dues dial of its month (Ports.berthPaysBack()),
 *      the largest of the kind's terminals that pays back, and none at a dial
 *      of 0.
 *  14. POWER IS PLANNED FOR THE CALM PEAK (PW1): a Wind Farm adds its
 *      average x PowerDispatch.WIND_FIRM, power's figure is the peak block's
 *      draw (PLAN_PEAK) over the firm supply, and Wind Farms whose average
 *      is the shortfall leave it short where a Coal Power Plant of that
 *      average does more.
 *  15. THE POWER ROW IS READ ON THE CALM PEAK (PW1): a city of Wind Farms
 *      whose average covers its draw and whose calm peak does not has its
 *      NEEDS YOU POWER row listed (the firm supply over the peak's draw, the
 *      advice's own pair) and is offered a power card; with the Coal Power
 *      Plants added that clear the figure, neither.
 *  16. warranted() IS READ ONCE IN A SEARCH (AP7): after each writer of
 *      its answer - the people, a build, a demolition, a template off the
 *      menu, a research step, a load - the answer a search holds is the
 *      bare reading's, to the bit, in the card, the count and the valuation.
 *  17. THE QUOTE'S TERMS ABROAD ARE READ ONCE (AP8): an order's terms
 *      abroad read twice are equal, and the multiple struck on one reading is
 *      the six-argument multiple, to the bit, across buildings, counts and
 *      queues ahead, in a town whose builders have staffed sites.
 *
 * Every fixture causes its condition.
 */
public class BuildAdviceCheck {

    static int fails = 0;
    static PrintStream out;
    static PrintStream quiet;

    static void assertTrue(String label, boolean ok) {
        if (!ok) fails++;
        out.printf("%-88s %s%n", label, ok ? "OK" : "FAIL");
    }

    static void close(String label, double actual, double expected, double tol) {
        boolean ok = Math.abs(actual - expected) <= Math.max(tol, Math.abs(expected) * tol);
        if (!ok) fails++;
        out.printf("%-88s %s  %,.9f against %,.9f%n", label, ok ? "OK" : "FAIL", actual, expected);
    }

    static void bits(String label, double actual, double expected) {
        boolean ok = Double.doubleToLongBits(actual) == Double.doubleToLongBits(expected);
        if (!ok) fails++;
        out.printf("%-88s %s  %s against %s%n", label, ok ? "OK" : "FAIL", actual, expected);
    }

    static void quietly(Runnable r) {
        PrintStream real = System.out;
        System.setOut(quiet);
        try { r.run(); } finally { System.setOut(real); }
    }

    static BuildingsTemplate template(Game g, String name) {
        for (BuildingsTemplate t : g.getBuildingManager().getTemplates()) {
            if (t.getName().equals(name)) return t;
        }
        throw new IllegalStateException("no template named " + name);
    }

    /**
     * A played city short of the city's works: about four thousand people in
     * nine hundred houses on one paved road, no clinic or daycare (the
     * founding's own care only), a school of each basic stage, a college, a
     * university and four medical schools
     * (so doctors are short: the schools take more than the city has), no
     * police and home care - every sector held, so nothing is built
     * but by this fixture's hand - played three years; then on site a gravel
     * road and three small childcare centres of the city's own (three Home
     * Daycares until 0.7.71 resized them), and with onSiteClinic
     * a clinic too, so the advice has something on site to count. Measured
     * (the calibration probe): general care at 28% (red; amber with the
     * clinic on site), crime red at 2.7x Canada's, the roads near 400% of
     * capacity, childcare 26%, a person caught and not held - and until
     * 0.7.51 the law school red with no seats for 28, a row NEEDS YOU no
     * longer lists: it wants no more students than the city would hire.
     *
     * NO POLICE, CAUSED (PW2, 2026-11-23). The list ordered two Police
     * Stations, and until PW2 the treasury refused them (NEEDS_FUNDING: the
     * Coal Power Plant at 1,071,816 of cash left too little), so the city
     * calibrated above had none and its crime was red for that. PW2's coal
     * plant at 776,914 left room, the stations stood, and crime read 0.2x
     * Canada's with the cells enough: NEEDS YOU listed three needs a
     * city-built building answers, not five. The fixture orders none, the
     * city it was calibrated on (2.5x Canada's, one caught and not held).
     */
    static Game shortCity(Path root, String name, boolean onSiteClinic) {
        return shortCity(root, name, onSiteClinic, Set.of());
    }

    /** ...without the buildings named in `without` (section 9: the short city with no university). */
    static Game shortCity(Path root, String name, boolean onSiteClinic, Set<String> without) {
        GameFiles files = new GameFiles(root.resolve(name), root.resolve(name + "-no-legacy"));
        Game g = new Game(files);
        quietly(() -> {
            g.run();
            // THE DEFAULTS PUT BACK IN THE FIXTURE (R0, OP1): this city is calibrated as the pre-R0 city played it (every lever open from month
            // 1, as every founding is again since OP1). From R0 to OP1 a city founded in 1900 held its income taxes, wage floor and the rest shut
            // for 16 to 20 years: it filled job types differently (the first one it filled whole was UNIV_HIGHTECH_ENG, of which a clinic has too
            // few posts for section 5's two clones to stand alike) and its loaded twin read 0.3059 for general care against the city's 0.2598.
            // The defaults are put back (reset()) before a month.
            g.getEconomyManager().getTaxPolicy().reset();
            g.setCashForTest(Founding.WEALTHY_CASH);
            g.getLandManager().setOwnedSqFt(g.getLandManager().getOwnedSqFt() + 80_000_000L);
            for (Sector s : g.getSectors().all()) g.getBusinessInvestment().holdSector(s.key());
            for (String[] w : new String[][] {
                    { "Industrial Bakery", "4" }, { "Coal Power Plant", "1" }, { "Water Treatment Plant", "1" },
                    { "Commercial Bank", "1" }, { "Convenience Store", "10" }, { "House", "900" },
                    { "Elementary School", "1" }, { "Middle School", "1" }, { "High School", "1" },
                    { "Community College", "1" }, { "University", "1" }, { "Medical School", "4" },
                    { "Construction Depot", "4" }, { "Paved Road", "1" },
                    { "Home Care Service", "2" } }) {
                if (without.contains(w[0])) continue;
                g.buildStack(template(g, w[0]), Integer.parseInt(w[1]), true);
            }
            g.simulateMonths(36);
            g.setCashForTest(Founding.WEALTHY_CASH);
            g.buildStack(template(g, "Gravel Road"), 1, false);
            g.buildStack(template(g, "Small Childcare Centre"), 3, false);
            if (onSiteClinic) g.buildStack(template(g, "Walk-in Clinic"), 1, false);
        });
        return g;
    }

    /**
     * A smaller city well served: every measure NEEDS YOU watches for a
     * city-built building past its line - care of every kind, a school of
     * every basic stage, a college, a university and a medical school with
     * seats for who would come, police, highways - played two years.
     * Measured: nothing listed but the pensions and the budget.
     */
    static Game servedCity(Path root, String name) {
        GameFiles files = new GameFiles(root.resolve(name), root.resolve(name + "-no-legacy"));
        Game g = new Game(files);
        quietly(() -> {
            g.run();
            g.setCashForTest(Founding.WEALTHY_CASH);
            g.getLandManager().setOwnedSqFt(g.getLandManager().getOwnedSqFt() + 200_000_000L);
            for (Sector s : g.getSectors().all()) g.getBusinessInvestment().holdSector(s.key());
            for (String[] w : new String[][] {
                    { "Industrial Bakery", "2" }, { "Coal Power Plant", "1" }, { "Water Treatment Plant", "1" },
                    { "Commercial Bank", "1" }, { "Convenience Store", "4" }, { "House", "300" },
                    // FR7: four Paved Roads for the streets (it was three Elevated Highways, whose capacity was the one pool's
                    // and is not the streets' now - a highway gives no access), 5,200 trips against 4,900.
                    { "Construction Depot", "2" }, { "Paved Road", "4" },
                    { "Community Health Centre", "1" }, { "Childcare Centre", "2" }, { "Home Care Service", "2" },
                    { "Elementary School", "1" }, { "Middle School", "1" }, { "High School", "1" },
                    { "Community College", "1" }, { "University", "1" }, { "Medical School", "1" },
                    { "Police Station", "1" } }) {
                g.buildStack(template(g, w[0]), Integer.parseInt(w[1]), true);
            }
            g.simulateMonths(24);
        });
        return g;
    }

    public static void main(String[] args) throws Exception {
        Locale.setDefault(Locale.CANADA);
        out = System.out;
        quiet = new PrintStream(new OutputStream() { @Override public void write(int b) { } });
        Path root = TempDirs.create("buildadvicecheck");

        theCategories(root);
        Game g = shortCity(root, "short", true);
        quietly(() -> g.saveGame(10, "buildadvicecheck"));
        List<CityNeeds.Need> all = CityNeeds.measure(g, CityNeeds.PLAIN);
        List<BuildAdvice.Suggestion> advice = BuildAdvice.suggest(g, all);
        printCity(g, all, advice);
        needsYousOrder(g, all, advice);
        theCountAndThePrice(g, advice);
        theCash(root);
        beforeAndAfter(root, g, advice);
        everyMeasure(root, g);
        theStaffingWeighting(root);
        nothingNeeded(root);
        landCounted(root);
        slackBuilt(g, advice);
        thePipeline(root, g, all);
        historicalPipeline();
        sizedToTheProjection(root);
        theRun(root, g, advice);
        thePricedOut(g);
        aBerthPaysBack(root);
        powerForTheCalmPeak(g);
        powerRowOnTheCalmPeak(g);
        warrantHeld(root);
        abroadReadOnce(root);

        out.println(fails == 0 ? "\nAll checks passed." : "\n" + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    /** The city as the advice read it, for the record. */
    static void printCity(Game g, List<CityNeeds.Need> all, List<BuildAdvice.Suggestion> advice) {
        out.printf("%n      the fixture: month %d, %,d people, cash %s%n", g.getMonth(),
                g.getPopulationManager().getPopulation(), Formats.INSTANCE.amount(g.getCash()));
        for (CityNeeds.Need n : CityNeeds.biting(all)) {
            out.printf("      NEEDS YOU %s %-16s %s%n", n.level() == 2 ? "red  " : "amber", n.label(), n.reading());
        }
        for (BuildAdvice.Suggestion s : advice) {
            out.printf("      suggests %s: %,d x %s for %s, %.4f -> on site %.4f -> %.4f (%.4f at opening: %.1f mo, k %.4f)%n",
                    s.need().label(), s.count(), s.template().getName(),
                    Formats.INSTANCE.amount(s.price()), s.before(), s.whenOnSite(), s.after(), s.afterAtOpening(),
                    s.ahead().months(), s.ahead().k());
        }
    }

    /* ============================ 1. THE CATEGORIES ============================ */

    static void theCategories(Path root) {
        out.println("--- 1. the categories: fourteen, each once; every building in exactly one ---");
        List<BuildAdvice.Category> cats = BuildAdvice.categories();
        assertTrue("the strip has fourteen categories", cats.size() == 14);
        Set<String> names = new HashSet<>();
        for (BuildAdvice.Category c : cats) names.add(c.name());
        assertTrue("...each named once", names.size() == cats.size());
        int city = 0;
        for (BuildAdvice.Category c : cats) if (c.cityBuilds()) city++;
        assertTrue("five only the city builds, and they come first", city == 5
                && cats.get(0).cityBuilds() && cats.get(4).cityBuilds() && !cats.get(5).cityBuilds());
        // ...and, since FR4 (2026-10-19), the two renamed back and forth: Roads & transit is Infrastructure again (the constant ROADS
        // holds the string) and Rail is Freight (RAIL); both old labels still land where they did.
        String[][] renamed = { {"Residential", "Homes"}, {"Commercial", "Shops"}, {"Industrial", "Industry"},
                {"Roads & transit", BuildAdvice.ROADS}, {"Rail", BuildAdvice.RAIL}, {"Services", "Offices"} };
        for (String[] r : renamed) {
            BuildAdvice.Category c = BuildAdvice.category(r[0]);
            assertTrue("\"" + r[0] + "\" lands on \"" + r[1] + "\", and is no name of its own",
                    c != null && c.name().equals(r[1]) && !names.contains(r[0]));
        }
        assertTrue("the Overview is no category", BuildAdvice.category(BuildAdvice.OVERVIEW) == null);
        // Every kind of building in exactly one category.
        boolean once = true;
        for (BuildingType type : BuildingType.values()) {
            int in = 0;
            for (BuildAdvice.Category c : cats) if (c.types().contains(type)) in++;
            if (in != 1) { once = false; out.println("      " + type + " is in " + in); }
        }
        assertTrue("every BuildingType is in exactly one category", once);
        Game g = new Game(new GameFiles(root.resolve("catalogue"), root.resolve("catalogue-no-legacy")));
        BuildingManager bm = g.getBuildingManager();
        if (bm.getTemplates().isEmpty()) bm.initializeTemplates();
        boolean every = !bm.getTemplates().isEmpty();
        for (BuildingsTemplate t : bm.getTemplates()) {
            int in = 0;
            for (BuildAdvice.Category c : cats) if (c.holds(t)) in++;
            every &= in == 1;
        }
        assertTrue("every building in the catalogue (" + bm.getTemplates().size() + ") sits in exactly one (Category.holds(): the"
                + " Strategic Reserve, a HEAVY_INDUSTRY building by type, in Infrastructure's alone)", every);
        assertTrue("investors build the market's nine, by BusinessInvestment's own list, and none of the city's five - whose"
                        + " Infrastructure holds the sea terminals (PORTS) since FR4, Industry no longer",
                checkInvestors(cats));
        infrastructureAndFreight(bm, cats);
    }

    /**
     * FR4 (2026-10-19; spec-freight-and-infrastructure 5, board 4): the city's things on one strip - Infrastructure holds the
     * sea terminals and the Strategic Reserve - and the businesses' on theirs: Freight the rail rungs and both depots, Vehicles the
     * Heavy Truck Plant, Industry what investors build. And the model does not move: no port nor reserve is in a remit.
     */
    static void infrastructureAndFreight(BuildingManager bm, List<BuildAdvice.Category> cats) {
        BuildAdvice.Category infra = BuildAdvice.category(BuildAdvice.ROADS), freight = BuildAdvice.category(BuildAdvice.RAIL),
                industry = BuildAdvice.category(BuildAdvice.INDUSTRY), vehicles = BuildAdvice.category(BuildAdvice.VEHICLES);
        assertTrue("the tabs are named as the spec has them: Infrastructure and Freight, the Java names ROADS and RAIL kept",
                BuildAdvice.ROADS.equals("Infrastructure") && BuildAdvice.RAIL.equals("Freight")
                        && infra != null && freight != null && "Roads & transit".equals(infra.was()) && "Rail".equals(freight.was()));
        assertTrue("...Infrastructure is the city's, Freight the investors' (the rail's own tab, as Rail was)",
                infra.cityBuilds() && !freight.cityBuilds() && infra.types().contains(BuildingType.INFRASTRUCTURE)
                        && infra.types().contains(BuildingType.PORTS)
                        && freight.types().equals(EnumSet.of(BuildingType.RAIL, BuildingType.HAULAGE)));
        java.util.Set<String> berths = new HashSet<>();
        boolean portsHome = true, reserveHome = true, tankFarmStays = false;
        int reserves = 0;
        for (BuildingsTemplate t : bm.getTemplates()) {
            if (Ports.isPort(t)) {
                berths.add(t.getName());
                portsHome &= infra.holds(t) && infra.equals(BuildAdvice.categoryOf(t)) && !industry.holds(t);
            }
            if (StrategicReserve.isReserve(t)) {
                reserves++;
                reserveHome &= infra.holds(t) && infra.equals(BuildAdvice.categoryOf(t)) && !industry.holds(t)
                        && BuildAdvice.templatesOf(infra, bm).contains(t) && !BuildAdvice.templatesOf(industry, bm).contains(t);
            }
            if (ham.citybuildersim.sectors.Refining.isTankFarm(t)) tankFarmStays = industry.holds(t) && !infra.holds(t);
        }
        assertTrue("Infrastructure holds the five sea terminals - the Tanker Terminal, the Bulk Berth, the Bulk, Container and"
                        + " General Cargo Terminals - and Industry none: " + berths,
                portsHome && berths.equals(Set.of("Tanker Terminal", "Bulk Berth", "Bulk Terminal", "Container Terminal",
                        "General Cargo Terminal")));
        assertTrue("...and the Strategic Reserve (" + reserves + "), not Industry; the Tank Farm, Refining's, stays in Industry",
                reserves == 1 && reserveHome && tankFarmStays);
        boolean industryPorts = industry.types().contains(BuildingType.PORTS) || industry.cityBuilds();
        for (BuildingsTemplate t : BuildAdvice.templatesOf(industry, bm)) industryPorts |= Ports.isPort(t) || StrategicReserve.isReserve(t);
        assertTrue("Industry holds no PORTS and no reserve: what investors build is all it holds", !industryPorts);
        boolean freightHolds = true, truckPlant = false;
        for (String name : new String[] {"Rail Spur", "Freight Line", "Rail Terminal", "Rail Depot", "Truck Depot"}) {
            BuildingsTemplate t = bm.getTemplateByName(name);
            freightHolds &= t != null && freight.holds(t) && freight.equals(BuildAdvice.categoryOf(t));
        }
        BuildingsTemplate plant = bm.getTemplateByName("Heavy Truck Plant");
        truckPlant = plant != null && vehicles.holds(plant) && vehicles.equals(BuildAdvice.categoryOf(plant));
        assertTrue("Freight holds the rail rungs, the Rail Depot and the Truck Depot", freightHolds);
        assertTrue("...and Vehicles holds the Heavy Truck Plant, Automotive's", truckPlant);

        // THE MODEL DOES NOT MOVE: no port nor reserve is in the auto-builder's remit, and the remit is what it was for every building.
        EnumSet<BuildingType> remitTypes = EnumSet.of(BuildingType.ELECTRICITY, BuildingType.WATER, BuildingType.INFRASTRUCTURE,
                BuildingType.HEALTHCARE, BuildingType.EDUCATION, BuildingType.SAFETY);
        boolean remitKept = true, noPortInRemit = true, portsOrderable = true;
        for (BuildingsTemplate t : bm.getTemplates()) {
            remitKept &= AutoBuilder.inRemit(t) == remitTypes.contains(t.getCategory());
            if (Ports.isPort(t) || StrategicReserve.isReserve(t)) noPortInRemit &= !AutoBuilder.inRemit(t);
            if (Ports.isPort(t)) portsOrderable &= AutoBuilder.orderable(t);
        }
        assertTrue("inRemit() is false for every sea terminal and for the Strategic Reserve, though Infrastructure holds them now",
                noPortInRemit);
        assertTrue("...and for every building it answers what it answered: the city's five types, by type", remitKept);
        assertTrue("...the terminals still orderable() on their payback, as they were", portsOrderable);
        List<BuildAdvice.Kind> rings = new ArrayList<>();
        for (BuildAdvice.Measure m : BuildAdvice.measuresOf(BuildAdvice.ROADS)) rings.add(m.kind());
        assertTrue("measuresOf(ROADS) is the streets, the through traffic and transit, in that order, as it was: " + rings,
                rings.equals(List.of(BuildAdvice.Kind.ROADS, BuildAdvice.Kind.HIGHWAYS, BuildAdvice.Kind.TRANSIT))
                        && BuildAdvice.measuresOf("Roads & transit").equals(BuildAdvice.measuresOf(BuildAdvice.ROADS)));
        boolean portRing = false;
        for (BuildAdvice.Category c : cats) for (BuildAdvice.Measure m : BuildAdvice.measuresOf(c.name())) portRing |= m.kind() == BuildAdvice.Kind.PORT;
        assertTrue("...the ports stay on portMeasures(), in no ring", !portRing && BuildAdvice.measuresOf(BuildAdvice.RAIL).isEmpty()
                && BuildAdvice.portMeasures().get(0).category().equals(BuildAdvice.ROADS));
    }

    static boolean checkInvestors(List<BuildAdvice.Category> cats) {
        EnumSet<BuildingType> theirs = EnumSet.of(BuildingType.RESIDENTIAL, BuildingType.COMMERCIAL,
                BuildingType.INDUSTRIAL, BuildingType.HEAVY_INDUSTRY, BuildingType.MINING, BuildingType.CONSTRUCTION,
                BuildingType.BUSINESS_SERVICES, BuildingType.AGRICULTURE, BuildingType.RAIL, BuildingType.AUTOMOTIVE,
                BuildingType.LUXURY, BuildingType.HOSPITALITY, BuildingType.HAULAGE);   // FR2: the Truck Depot, filed with the railway
        for (BuildAdvice.Category c : cats) {
            // The city's sea terminals were filed in Industry as their own group (0.7.86 to FR4); they are Infrastructure's now,
            // a category the city builds, so every market category's types are all ones investors build and no city
            // category's are. (The Strategic Reserve is a HEAVY_INDUSTRY building by type, filed by Category.holds().)
            boolean market = theirs.containsAll(c.types());
            if (market == c.cityBuilds()) return false;
            if (c.types().contains(BuildingType.PORTS) && !c.name().equals(BuildAdvice.ROADS)) return false;
        }
        return true;
    }

    /* ============================ 2. NEEDS YOU'S NEEDS, IN ITS ORDER ============================ */

    static void needsYousOrder(Game g, List<CityNeeds.Need> all, List<BuildAdvice.Suggestion> advice) {
        out.println("\n--- 2. NEEDS YOU's needs, in its order: at most three, one per need ---");
        List<CityNeeds.Need> biting = CityNeeds.biting(all);
        int cityBuilt = 0;
        for (CityNeeds.Need n : biting) if (n.cityBuilds()) cityBuilt++;
        assertTrue("fixture: NEEDS YOU lists more than three needs a city-built building answers (" + cityBuilt + ")",
                cityBuilt > 3);
        assertTrue("fixture: and something on site answers one of them", onSiteAnswers(g, biting));
        assertTrue("the advice has at most MAX_SUGGESTIONS warranted orders", !advice.isEmpty() && advice.size() <= BuildAdvice.MAX_SUGGESTIONS);
        int last = -1;
        boolean inOrder = true, listed = true, built = true;
        Set<CityNeeds.Need> seen = new HashSet<>();
        for (BuildAdvice.Suggestion s : advice) {
            int at = biting.indexOf(s.need());
            listed &= at >= 0;
            inOrder &= at > last;
            last = at;
            built &= s.need().cityBuilds();
            seen.add(s.need());
        }
        assertTrue("every suggestion is a need NEEDS YOU lists", listed);
        assertTrue("...one a city-built building answers", built);
        assertTrue("...in NEEDS YOU's order, reds first", inOrder);
        assertTrue("...one per need", seen.size() == advice.size());
        boolean passedFairly = true;
        for (int i = 0; i < (advice.size() < BuildAdvice.MAX_SUGGESTIONS ? biting.size() : last); i++) {
            CityNeeds.Need n = biting.get(i);
            if (!n.cityBuilds() || seen.contains(n)) continue;
            BuildAdvice.Measure m = BuildAdvice.measureOf(n);
            // Since 0.7.51 what is on site has to keep it ahead of an order placed now, not just off the list today.
            boolean onSiteCloses = BuildAdvice.ahead(g, m, BuildAdvice.onSite(g, m), BuildAdvice.opening(g, 0));
            boolean noneHelps = true;
            for (BuildingsTemplate t : g.getBuildingManager().getTemplates()) {
                boolean cand = m.kind() == BuildAdvice.Kind.ROADS ? t.getCategory() == BuildingType.INFRASTRUCTURE : m.serves(t);
                if (cand && BuildAdvice.unit(g, m, t) > 0) noneHelps = false;
            }
            out.printf("      passed over %s: on site closes it %s, no building helps %s%n", n.label(), onSiteCloses, noneHelps);
            passedFairly &= onSiteCloses || noneHelps || !BuildAdvice.warranted(g, m);
        }
        assertTrue("a passed-over need is answered on site, no building helps, or its demand is below the useful-work threshold", passedFairly);
    }

    /** Whether any biting city-built need has something on site that serves it. */
    static boolean onSiteAnswers(Game g, List<CityNeeds.Need> biting) {
        for (CityNeeds.Need n : biting) {
            BuildAdvice.Measure m = BuildAdvice.measureOf(n);
            if (m != null && BuildAdvice.units(BuildAdvice.onSite(g, m)) > 0) return true;
        }
        return false;
    }

    /* ============================ 3. THE COUNT AND THE PRICE ============================ */

    static void theCountAndThePrice(Game g, List<BuildAdvice.Suggestion> advice) {
        out.println("\n--- 3. the count keeps the need ahead at its projection; one fewer does not; the price is the quote;"
                + " it fits the land the cards before leave, or no building that closes it does ---");
        boolean anyOnSite = false;
        double landLeft = g.getLandManager().getAvailableSqFt();
        for (BuildAdvice.Suggestion s : advice) {
            BuildAdvice.Measure m = s.measure();
            Map<BuildingsTemplate, Long> site = BuildAdvice.onSite(g, m);
            anyOnSite |= BuildAdvice.units(site) > 0;
            String what = s.need().label() + ", " + s.template().getName();
            assertTrue(what + ": not on credit - the Wealthy city's cash covers its quote", !s.needsCredit() && s.credit() == 0);
            assertTrue(what + ": the count keeps it ahead at its projection",
                    s.closes() && BuildAdvice.maintained(g, m, BuildAdvice.plus(site, s.template(), s.count()), s.ahead()));
            assertTrue(what + ": ...and one fewer does not",
                    !BuildAdvice.maintained(g, m, BuildAdvice.plus(site, s.template(), s.count() - 1), s.ahead()));
            bits(what + ": the price is Game.quoteBuild() for the count", s.price(), g.quoteBuild(s.template(), s.count()).total);
            bits(what + ": before is the figure NEEDS YOU read", s.before(), s.need().value());
            assertTrue(what + ": it fits the land the cards before leave, or no building that closes it does",
                    fitsOrNone(g, s, landLeft));
            // The staffed capacity it counted at is the model's: one more of it, in the model's own sum.
            if (m.kind() != BuildAdvice.Kind.ROADS) {
                close(what + ": a unit at today's staffing is the model's own sum, one more standing",
                        unitByTheModel(twin(g), m, s.template()), s.unit(), 1e-9);
            }
            landLeft = Math.max(0, landLeft - s.landSqFt());
        }
        assertTrue("fixture: at least one suggestion counted what is on site", anyOnSite);
        // BuildAdvice.quoteTotal() (0.7.38): the model adds the quotes up, not the screen.
        double each = 0;
        for (BuildAdvice.Suggestion s : advice) each += g.quoteBuild(s.template(), s.count()).total;
        assertTrue("fixture: more than one suggestion to add up", advice.size() > 1);
        bits("the suggestions' quotes, added, are each one's Game.quoteBuild() in their order",
                BuildAdvice.quoteTotal(advice), each);
    }

    /**
     * The land rule: the chosen building's whole count fits the ground the
     * cards before it leave, unless none that keeps the need ahead would -
     * each counted as the advice counts it, at today's demand with the slack
     * for its wait and then at the demand it opens to.
     */
    static boolean fitsOrNone(Game g, BuildAdvice.Suggestion s, double landLeft) {
        if (s.template().getLandSqFt() * (double) s.count() <= landLeft) return true;
        BuildAdvice.Measure m = s.measure();
        Map<BuildingsTemplate, Long> site = BuildAdvice.onSite(g, m);
        for (BuildingsTemplate t : g.getBuildingManager().getTemplates()) {
            boolean cand = m.kind() == BuildAdvice.Kind.ROADS ? t.getCategory() == BuildingType.INFRASTRUCTURE : m.serves(t);
            if (!cand || !(BuildAdvice.unit(g, m, t) > 0)) continue;
            long[] today = BuildAdvice.count(g, m, site, t, new BuildAdvice.Ahead(0, 1, BuildAdvice.SLACK));
            if (today[0] <= 0) continue;
            long[] c = BuildAdvice.count(g, m, site, t, BuildAdvice.opening(g, g.quoteBuild(t, today[0]).months));
            if (c[1] == 1 && t.getLandSqFt() * (double) c[0] <= landLeft) return false;
        }
        return true;
    }

    /**
     * One building's staffed capacity as the model counts it: the model's
     * getter with one more of it standing in a twin, less the getter before.
     */
    static double unitByTheModel(Game twin, BuildAdvice.Measure m, BuildingsTemplate t) {
        BuildingManager bm = twin.getBuildingManager();
        double[] fill = twin.getPopulationManager().getJobFillRate();
        BuildingsTemplate mine = template(twin, t.getName());
        switch (m.kind()) {
            case CARE: {
                double before = bm.getStaffedCareCapacity(m.care(), fill);
                bm.addStack(mine, 1, true);
                return bm.getStaffedCareCapacity(m.care(), fill) - before;
            }
            case SCHOOL: {
                double before = bm.getStaffedEducationPlaces(fill)[m.school().ordinal()];
                bm.addStack(mine, 1, true);
                return bm.getStaffedEducationPlaces(fill)[m.school().ordinal()] - before;
            }
            case POLICE: case CELLS: {
                SafetyType kind = m.kind() == BuildAdvice.Kind.POLICE ? SafetyType.POLICE : SafetyType.PRISON;
                double before = bm.getStaffedSafetyCapacity(kind, fill);
                bm.addStack(mine, 1, true);
                return bm.getStaffedSafetyCapacity(kind, fill) - before;
            }
            case GRID:
                return mine.getCapacity();
            case POWER: case WATER: {
                // The utilities' generation, one more standing, at that building's own staffing.
                return mine.getProduction1() * BuildAdvice.staffing(mine, fill);
            }
            default:
                return BuildAdvice.unit(twin, m, mine);
        }
    }

    /**
     * THE CASH, NO CAP (0.7.51): with the cash for the first card and half
     * the second, every card is the count that keeps its need ahead, as with
     * the Wealthy cash; the second and after are on credit for exactly what
     * the cash the ones before left does not cover; with none, every one.
     * Until 0.7.51 this section held the cap: the largest cut to what the
     * cash left afforded (BuildAdvice's THE SUGGESTIONS says why it went).
     */
    static void theCash(Path root) {
        out.println("\n--- 3b. the cash: no cap - every count is what keeps it ahead, and the plan needs credit exactly"
                + " when the cash the ones before left is short of its quote ---");
        Game g = shortCity(root, "short-cash", true);
        List<BuildAdvice.Suggestion> rich = BuildAdvice.suggest(g);
        assertTrue("fixture: more than one suggestion (" + rich.size() + ")", rich.size() > 1);
        if (rich.size() < 2) return;
        double cash = rich.get(0).price() + rich.get(1).price() / 2;
        g.setCashForTest(cash);
        List<BuildAdvice.Suggestion> part = BuildAdvice.suggest(g);
        assertTrue("with the cash for the first and half the second, every card is the same building and count as with plenty",
                sameOrders(rich, part));
        assertTrue("fixture: so the first is not on credit and the second is",
                part.size() > 1 && !part.get(0).needsCredit() && part.get(1).needsCredit());
        double left = cash;
        boolean exactly = true, amounts = true;
        for (BuildAdvice.Suggestion s : part) {
            exactly &= s.needsCredit() == (s.price() > left);
            double owed = s.needsCredit() ? s.price() - Math.max(0, left) : 0;
            amounts &= Double.doubleToLongBits(s.credit()) == Double.doubleToLongBits(owed);
            left = Math.max(0, left - s.price());
        }
        assertTrue("...a plan entry needs credit exactly when its quote is more than the cash the ones before left", exactly);
        assertTrue("...and what is on credit is its quote less that cash, to the bit", amounts);
        g.setCashForTest(0);
        List<BuildAdvice.Suggestion> none = BuildAdvice.suggest(g);
        boolean credit = sameOrders(rich, none);
        for (BuildAdvice.Suggestion b : none) {
            credit &= b.needsCredit() && Double.doubleToLongBits(b.credit()) == Double.doubleToLongBits(b.price());
        }
        assertTrue("with no cash, the plan needs credit for each whole quote, its count unchanged", credit);

        // The plan and an individual click answer different questions. Choose the second first.
        g.setCashForTest(rich.get(1).price());
        BuildAdvice.Suggestion second = BuildAdvice.suggest(g).get(1);
        var now = FirstHourBench.recommendation(g, second);
        assertTrue("fixture: the second order would need credit after the first", second.needsCredit() && second.credit() > 0);
        assertTrue("the second order alone spends cash without offering credit: " + now,
                second.price() == g.getCash() && "GO".equals(now.action()) && now.shortfall() == null);

        g.setCashForTest(-20);
        BuildAdvice.Suggestion first = BuildAdvice.suggest(g).get(0);
        var overdrawn = FirstHourBench.recommendation(g, first);
        double gap = g.buildFundingGap(Map.of(first.template(), first.count()));
        assertTrue("a negative treasury increases the amount to finance: " + overdrawn,
                !first.paving() && gap == first.price() + 20 && "CREDIT".equals(overdrawn.action())
                && ("Cash shortfall · " + Money.money(gap) + ". Review funding options.").equals(overdrawn.shortfall())
                && overdrawn.words().contains(overdrawn.shortfall()));
    }

    /** The same buildings, in the same counts, in the same order. */
    static boolean sameOrders(List<BuildAdvice.Suggestion> a, List<BuildAdvice.Suggestion> b) {
        if (a.size() != b.size()) return false;
        for (int i = 0; i < a.size(); i++) {
            if (a.get(i).template() != b.get(i).template() || a.get(i).count() != b.get(i).count()) return false;
        }
        return true;
    }

    /* ============================ 4. BEFORE AND AFTER, BY THE MODEL ============================ */

    /** A twin of the city: the same save, loaded. */
    static Game twin(Game g) {
        Game t = new Game(g.getGameFiles());
        quietly(() -> t.loadGameSave(10));
        return t;
    }

    /**
     * The order and what is on site built standing in a twin, the month's own
     * services pass run on it (SimulationEngine's last steps), and the figure
     * read the way the model reads it.
     *
     * A SCHOOL ABOVE THE LADDER IS READ AGAINST THE CITY'S OWN STUDENTS
     * (0.7.51): its seats are the twin's, and who it would get and hire is
     * CityNeeds.wanted() before the order stands. That counts the posts the
     * city has; a school's own posts - a university's professors are
     * university graduates - would let an order make its own demand. Until
     * 0.7.51 it was who would come, which no building moves.
     */
    static double builtAndRead(Game twin, BuildAdvice.Measure m, Map<BuildingsTemplate, Long> add) {
        BuildingManager bm = twin.getBuildingManager();
        wantBefore = m.kind() == BuildAdvice.Kind.SCHOOL && !m.school().isBasic()
                ? CityNeeds.wanted(twin, m.school(), 0, 1) : Double.NaN;
        for (Map.Entry<BuildingsTemplate, Long> e : add.entrySet()) {
            bm.addStack(template(twin, e.getKey().getName()), e.getValue(), true);
        }
        ServicesManager services = twin.getServicesManager();
        services.updateServiceWages(twin.getPopulationManager().getWagesPerType());
        services.updateJobFillRate(twin.getPopulationManager().getJobFillRate());
        services.updateServices();
        return readByTheModel(twin, m);
    }

    /**
     * The model's firm supply (PW3, PW9): the handler's production - the fixed jobless founding grid, the works' power, each plant at
     * its own posts' fill and a station at its water - less each wind and solar farm's average beyond its credit at the city's share.
     */
    static double modelFirm(Game twin) {
        UtilitiesHandler u = twin.getServicesManager().getUtilitiesHandler();
        BuildingManager bm = twin.getBuildingManager();
        double[] fill = twin.getPopulationManager().getJobFillRate();
        double share = BuildAdvice.variableShare(twin, Map.of()), nonFirm = 0;
        for (BuildingsTemplate t : bm.getTemplates()) {
            if (t.getCategory() == BuildingType.ELECTRICITY && (t.isWind() || t.isSolar())) {
                nonFirm += bm.getQuantity(t.getId()) * t.getProduction1() * BuildAdvice.staffing(t, fill) * (1 - BuildAdvice.credit(twin, t, share));
            }
        }
        return u.getProduction() - nonFirm;
    }

    /** The students a school above the ladder would get and hire, read before the order stood (builtAndRead()). */
    static double wantBefore = Double.NaN;

    /** A measure's figure, read off the model: the handlers' own loads, the education month, the crime month. */
    static double readByTheModel(Game twin, BuildAdvice.Measure m) {
        double[] fill = twin.getPopulationManager().getJobFillRate();
        BuildingManager bm = twin.getBuildingManager();
        switch (m.kind()) {
            case GRID: {
                UtilitiesHandler u = twin.getServicesManager().getUtilitiesHandler();
                double carry = Substations.carryKw(u.getFoundingGridKw(), bm.getQuantity(Substations.ID), bm.getQuantity(Substations.DISTRIBUTION_ID));
                double season = PowerDispatch.season(CityCalendar.monthOfYear(twin.getMonth()));
                return u.getConsumption() * season * PowerDispatch.PLAN_PEAK / carry;
            }
            case POWER: {
                UtilitiesHandler u = twin.getServicesManager().getUtilitiesHandler();
                // PW1, PW3: the year's peak hour's draw (PLAN_PEAK_HOUR) over the model's production less what the standing wind and sun
                // do not deliver in the peak hours (each farm at its own posts' fill, its credit at the city's share).
                return u.getConsumption() * PowerDispatch.PLAN_PEAK_HOUR / modelFirm(twin);
            }
            case WATER: {
                UtilitiesHandler u = twin.getServicesManager().getUtilitiesHandler();
                return u.getWaterConsumption() / u.getWaterProduction();
            }
            case ROADS:
                return twin.getInfrastructureManager().getUtilisation();
            case HIGHWAYS:
                // FR7: the through trips with no highway to take them, over what one highway carries at free flow.
                return twin.getInfrastructureManager().getThroughOverflow() / BuildAdvice.highwayFlow(twin);
            case TRANSIT:
                return twin.getInfrastructureManager().getTransitCover();
            case CARE:
                return CityNeeds.careCover(twin, m.care(), twin.getCohorts(), fill);
            case SCHOOL: {
                if (!m.school().isBasic()) {
                    double seats = bm.getStaffedEducationPlaces(fill)[m.school().ordinal()];
                    return wantBefore / Math.max(seats, 1);
                }
                // The education month itself, on the twin's places: its coverage is the figure.
                quietly(() -> twin.getEducation().advanceMonth(bm.getStaffedEducationPlaces(fill), twin.getCohorts(),
                        twin.getPopulationManager(), twin.getLabourMarket(), 0, 0));
                return twin.getEducation().getCoverage(m.school());
            }
            case POLICE: {
                Crime month = crimeMonth(twin, bm.getStaffedSafetyCapacity(SafetyType.POLICE, fill),
                        bm.getStaffedSafetyCapacity(SafetyType.PRISON, fill), 1);
                return month.getRateVsCanada();
            }
            case CELLS: {
                // Sentences are six months, so the cells' figure is the long run:
                // 24 months of the same crime, the last six averaged.
                Crime month = crimeMonth(twin, bm.getStaffedSafetyCapacity(SafetyType.POLICE, fill),
                        bm.getStaffedSafetyCapacity(SafetyType.PRISON, fill), 0);
                double sum = 0;
                for (int i = 0; i < 24; i++) {
                    advance(twin, month, bm.getStaffedSafetyCapacity(SafetyType.POLICE, fill),
                            bm.getStaffedSafetyCapacity(SafetyType.PRISON, fill));
                    if (i >= 24 - Crime.SENTENCE_MONTHS) sum += month.getNotHeld();
                }
                return sum / Crime.SENTENCE_MONTHS;
            }
            case DEATH: {
                // The healthcare month's settle, on the twin's plots and ovens: the dead left waiting.
                Healthcare month = new Healthcare();
                month.restore(twin.getHealthcare().getState());
                month.advanceMonth(0, 0, null, null, twin.getHealthcare().getDeaths(), .5,
                        bm.getCareCapacity(CareType.BURIAL), bm.getStaffedCareCapacity(CareType.CREMATION, fill));
                return month.getUnburied();
            }
            case PLOTS:
                return twin.getHealthcare().monthsOfPlotsLeft(bm.getCareCapacity(CareType.BURIAL));
            default:
                return Double.NaN;
        }
    }

    /** The city's crime, restored into a fresh Crime and played `months` months on these officers and cells. */
    static Crime crimeMonth(Game twin, double officers, double cells, int months) {
        Crime month = new Crime();
        month.restore(twin.getCrime().getState());
        for (int i = 0; i < months; i++) advance(twin, month, officers, cells);
        return month;
    }

    /** One month of crime on the city's own causes - the adults in each, from the pressure the city's month left. */
    static void advance(Game twin, Crime month, double officers, double cells) {
        Crime city = twin.getCrime();
        Crime.Causes causes = new Crime.Causes();
        for (Crime.Cause c : Crime.Cause.values()) {
            if (c.isGroup()) causes.add(c, city.getPressure(c) / c.weight());
        }
        month.advanceMonth(causes, city.getPopulation(), officers, cells, 0, 0);
    }

    static void beforeAndAfter(Path root, Game g, List<BuildAdvice.Suggestion> advice) {
        out.println("\n--- 4. before and after: the order built in a twin, the figure the model reads ---");
        for (BuildAdvice.Suggestion s : advice) {
            BuildAdvice.Measure m = s.measure();
            Game t = twin(g);
            close("fixture: the twin stands where the city does for " + m.label(),
                    BuildAdvice.figure(t, m, Map.of()), BuildAdvice.figure(g, m, Map.of()), 1e-12);
            double read = builtAndRead(t, m, BuildAdvice.plus(BuildAdvice.onSite(g, m), s.template(), s.count()));
            close(s.need().label() + ": after the on site and " + s.count() + " " + s.template().getName()
                    + ", the figure the model reads", s.after(), read, 1e-9);
        }
    }

    /** Every measure a city category opens on: an order of the first building that serves it, built in a twin. */
    static void everyMeasure(Path root, Game g) {
        out.println("\n--- 4b. every measure: an order of its first building, the twin's figure ---");
        for (BuildAdvice.Category c : BuildAdvice.categories()) {
            for (BuildAdvice.Measure m : BuildAdvice.measuresOf(c.name())) {
                BuildingsTemplate first = null;
                for (BuildingsTemplate t : g.getBuildingManager().getTemplates()) {
                    if (m.serves(t)) { first = t; break; }
                }
                if (first == null) continue;
                int n = m.kind() == BuildAdvice.Kind.CELLS ? 1 : 3;
                Map<BuildingsTemplate, Long> add = BuildAdvice.plus(BuildAdvice.onSite(g, m), first, n);
                double advised = BuildAdvice.figure(g, m, add);
                Game t = twin(g);
                double read = builtAndRead(t, m, add);
                close(c.name() + ", " + m.label() + ": " + n + " " + first.getName() + " - the advice's figure is the model's",
                        advised, read, m.kind() == BuildAdvice.Kind.CELLS ? 1e-6 : 1e-9);
            }
        }
        // ...the grid's second unit, ASH1's Distribution Substation: it extends the network that stands by its own few MW, the Substation (above) replacing it.
        BuildAdvice.Measure wires = BuildAdvice.Measure.of(BuildAdvice.Kind.GRID);
        BuildingsTemplate small = template(g, "Distribution Substation");
        Map<BuildingsTemplate, Long> smalls = BuildAdvice.plus(BuildAdvice.onSite(g, wires), small, 3);
        close("Utilities, Power grid: 3 Distribution Substation - the advice's figure is the model's",
                BuildAdvice.figure(g, wires, smalls), builtAndRead(twin(g), wires, smalls), 1e-9);
        close("Utilities, Power grid: 3 Distribution Substation carry 3 x DISTRIBUTION_MW more than what stands",
                BuildAdvice.supplyDemand(g, wires, smalls)[0] - BuildAdvice.supplyDemand(g, wires, BuildAdvice.onSite(g, wires))[0],
                3 * Substations.DISTRIBUTION_MW * 1000, 1e-9);
        close("Utilities, Power grid: one Distribution Substation is DISTRIBUTION_MW of kW a unit",
                BuildAdvice.unit(g, wires, small), Substations.DISTRIBUTION_MW * 1000, 1e-9);
        close("Utilities, Power grid: one Substation is still SUBSTATION_MW of kW a unit",
                BuildAdvice.unit(g, wires, template(g, "Substation")), Substations.SUBSTATION_MW * 1000, 1e-9);
        // ...and the burial plots, which have a NEEDS YOU row and no ring of their own.
        BuildAdvice.Measure plots = BuildAdvice.Measure.of(BuildAdvice.Kind.PLOTS);
        BuildingsTemplate cemetery = template(g, "Memorial Cemetery");
        Map<BuildingsTemplate, Long> add = BuildAdvice.plus(BuildAdvice.onSite(g, plots), cemetery, 3);
        close("Healthcare, burial plots: 3 Memorial Cemetery - the months of plots left are the model's",
                BuildAdvice.figure(g, plots, add), builtAndRead(twin(g), plots, add), 1e-9);
    }

    /* ============================ 5. THE STAFFING WEIGHTING ============================ */

    /**
     * Two clinics alike in everything - price, capacity, land, posts in all -
     * but how many of the scarcest of the clinic's own posts they need: the
     * fewer serve more. Filled-post payroll and whole-plan cost decide the order (HW1).
     */
    static void theStaffingWeighting(Path root) {
        out.println("\n--- 5. the staffing weighting: short of a job, the building with fewer of those posts ---");
        Game g = shortCity(root, "short-staff", false);
        double[] fill = g.getPopulationManager().getJobFillRate();
        BuildingsTemplate clinic = template(g, "Walk-in Clinic");
        JobType scarce = null, full = null;
        for (JobType j : JobType.values()) {
            double f = fill[j.ordinal()];
            if (clinic.getJobs(j) > 0 && (scarce == null || f < fill[scarce.ordinal()])) scarce = j;
            if (f >= .999 && (full == null)) full = j;
        }
        out.printf("      the clinic's scarcest post: %s at %.3f filled; a job filled whole: %s%n",
                scarce, scarce == null ? 1 : fill[scarce.ordinal()], full);
        if (!Observation.reached("fixture: the city fills one of the clinic's job types short",
                scarce != null && fill[scarce.ordinal()] < .999,
                "section 5 two-clinic staffing weighting")) return;
        if (!Observation.reached("fixture: and one job type whole",
                full != null,
                "section 5 two-clinic staffing weighting")) return;
        if (scarce == null || full == null || fill[scarce.ordinal()] >= .999) return;
        int k = clinic.getJobs(scarce);
        // WG2, 2026-11-10: the one job type this city fills whole is UNIV_HIGHTECH_ENG, of which a clinic has
        // no posts (the scarcest post is UNIV_DOCTOR, at .059, k 2), so the clone that gives up k of them for
        // the scarce post's 2k could not, and the two came out k posts apart (it is the same fixture the R0
        // note in shortCity() records, come back).
        int wholePosts = Math.max(clinic.getJobs(full), k);
        BuildingsTemplate fewer = clone(clinic, "Clinic with fewer", scarce, 0, full, wholePosts + k);
        BuildingsTemplate more = clone(clinic, "Clinic with more", scarce, 2 * k, full, wholePosts - k);
        assertTrue("fixture: the two have the same posts in all", posts(fewer) == posts(more));
        bits("fixture: and the same price", g.quoteBuild(fewer, 1).total, g.quoteBuild(more, 1).total);
        List<BuildingsTemplate> catalogue = g.getBuildingManager().getTemplates();
        // The original is set aside for the comparison; the two take its place.
        catalogue.remove(clinic);
        catalogue.add(more);
        catalogue.add(fewer);
        List<CityNeeds.Need> all = CityNeeds.measure(g, CityNeeds.PLAIN);
        BuildAdvice.Suggestion general = null;
        double cashForGeneral = g.getCash(), landForGeneral = g.getLandManager().getAvailableSqFt();
        for (BuildAdvice.Suggestion s : BuildAdvice.suggest(g, all)) {
            if (s.measure().kind() == BuildAdvice.Kind.CARE && s.measure().care() == CareType.GENERAL) {
                general = s;
                break;
            }
            cashForGeneral = Math.max(0, cashForGeneral - s.price());
            landForGeneral = Math.max(0, landForGeneral - s.landSqFt());
        }
        BuildAdvice.Measure gm = BuildAdvice.Measure.care(CareType.GENERAL);
        out.printf("      fewer: staffing %.4f, a unit %.1f; more: staffing %.4f, a unit %.1f%n",
                BuildAdvice.staffing(fewer, fill), BuildAdvice.unit(g, gm, fewer),
                BuildAdvice.staffing(more, fill), BuildAdvice.unit(g, gm, more));
        assertTrue("the one with fewer of the short posts serves more at today's staffing",
                BuildAdvice.unit(g, gm, fewer) > BuildAdvice.unit(g, gm, more));
        assertTrue("general care is suggested", general != null);
        double least = Double.POSITIVE_INFINITY;
        for (BuildingsTemplate candidate : catalogue) {
            if (!gm.serves(candidate)) continue;
            Set<BuildingsTemplate> skip = new HashSet<>(catalogue);
            skip.remove(candidate);
            BuildAdvice.Suggestion alternative = BuildAdvice.suggestFor(g, null, gm, cashForGeneral,
                    landForGeneral, g.getAutoBuilder().getSlack(), skip, true);
            if (alternative != null && alternative.closes())
                least = Math.min(least, valueFigure(g, alternative, landForGeneral, cashForGeneral)[0]);
        }
        assertTrue("...and its whole plan costs no more than any alternative, including either staffing mix",
                general != null && general.closes() && Double.isFinite(least)
                        && Math.abs(general.value().net() - least) < 1e-9 * Math.max(1, Math.abs(least)));
        catalogue.remove(more);
        catalogue.remove(fewer);
        catalogue.add(clinic);
    }

    static BuildingsTemplate clone(BuildingsTemplate t, String name, JobType a, int na, JobType b, int nb) {
        BuildingsTemplate c = new BuildingsTemplate(name, t.getCategory())
                .setCare(t.getCare()).setCapacity(t.getCapacity()).setCashCost(t.getCashCost())
                .setConstructionPoints(t.getConstructionPoints()).setConstructionMaterials(t.getConstructionMaterials())
                .setUpkeep(t.getUpkeep()).setElectricityConsumption(t.getElectricityConsumption())
                .setWaterConsumption(t.getWaterConsumption()).setLandSqFt(t.getLandSqFt()).setRoadLoad(t.getRoadLoad())
                .setId(t.getId());
        for (JobType j : JobType.values()) c.setJobs(j, t.getJobs(j));
        c.setJobs(a, na);
        c.setJobs(b, nb);
        return c;
    }

    static int posts(BuildingsTemplate t) {
        int n = 0;
        for (JobType j : JobType.values()) n += t.getJobs(j);
        return n;
    }

    /* ============================ 6. NOTHING NEEDED ============================ */

    static void nothingNeeded(Path root) {
        out.println("\n--- 6. nothing needed, nothing suggested ---");
        Game g = servedCity(root, "served");
        List<CityNeeds.Need> all = CityNeeds.measure(g, CityNeeds.PLAIN);
        int cityBuilt = 0;
        for (CityNeeds.Need n : CityNeeds.biting(all)) {
            if (n.cityBuilds()) {
                cityBuilt++;
                out.printf("      still listed: %s · %s%n", n.label(), n.reading());
            }
        }
        out.printf("      the served city: month %d, %,d people%n", g.getMonth(), g.getPopulationManager().getPopulation());
        assertTrue("fixture: NEEDS YOU lists no need a city-built building answers", cityBuilt == 0);
        assertTrue("...and the advice suggests nothing", BuildAdvice.suggest(g, all).isEmpty());
    }

    static boolean bitsEqual(double a, double b) {
        return Double.doubleToLongBits(a) == Double.doubleToLongBits(b);
    }

    /* ============================ 7. LAND COUNTED ============================ */

    /**
     * LAND COUNTED (0.7.51): the short city's cards with the land office's
     * listing at nothing, as it stands, and at ten times its prices (each
     * parcel's dollar price in LandMarket's listing state, scaled): every
     * card's figure is, since 0.7.101 (Jerus's decisions A4 and A19), its
     * order over its life - its quote for the count, its ground
     * (BuildAdvice.landValue()) and lifeFactor() months of running() a
     * building - over what it will serve over that life, year by year as
     * the city grows into it, for power, water, the roads and care, and over
     * what its count adds for the rest (lifeFigure(), recomputed here); until
     * then its quote for one and its ground over what one serves, a road's
     * with its running over its life (0.7.70), a living care building's its
     * order over the places the need lacked (0.7.71) - and
     * its ground is valued on what the cards before it leave. Then with no
     * ground free, so every road's ground is bought at the office: with the
     * office's prices at nothing the road cheapest to build and keep a trip
     * wins, as it did before 0.7.51 - gravel; at ten times the price a
     * square foot past which the road that needs the least ground a trip is
     * the cheapest with its ground over its life, that one - the elevated
     * highway. (The spec's ten times the
     * listing is city2400's; the short city's ground is two hundred times
     * cheaper and its free ground is valued at the lower of the office's
     * price and what a business pays.)
     */
    static void landCounted(Path root) {
        out.println("\n--- 7. land counted: each building priced with its ground at the land office's,"
                + " on the land the cards before leave ---");
        Game g = shortCity(root, "short-land", true);
        LandMarket market = g.getLandManager().getMarket();
        double[][] base = market.getOffersState();
        int nextId = market.getNextOfferId();
        double[] factors = {0, 1, 10};
        String[] roads = new String[factors.length], power = new String[factors.length];
        boolean perBits = true, leftBits = true;
        int cards = 0;
        for (int f = 0; f < factors.length; f++) {
            // The offers' records, each one's dollar price scaled (since 0.7.57 the offers, forty until 0.7.66; the parcels' listing until then).
            market.restoreOffers(scaledOffers(base, factors[f]), nextId);
            double landLeft = g.getLandManager().getAvailableSqFt();
            double cashLeft = g.getCash();
            StringBuilder said = new StringBuilder();
            for (BuildAdvice.Suggestion s : BuildAdvice.suggest(g)) {
                cards++;
                BuildingsTemplate t = s.template();
                // Every card's since 0.7.101: its order over its life for what it will serve, recomputed here.
                double[] value = valueFigure(g, s, landLeft, cashLeft);
                double per = value[1] > 0 ? value[0] / value[1] : Double.POSITIVE_INFINITY;
                perBits &= bitsEqual(s.planValue(), value[0]);
                perBits &= bitsEqual(s.pricePerUnit(), per);
                leftBits &= bitsEqual(s.landValue(), BuildAdvice.landValue(g, s.landSqFt(), landLeft))
                        && bitsEqual(s.landShort(), Math.max(0, s.landSqFt() - landLeft));
                if (s.measure().kind() == BuildAdvice.Kind.ROADS) roads[f] = t.getName();
                if (s.measure().kind() == BuildAdvice.Kind.POWER) power[f] = t.getName();
                said.append(String.format(" [%s: %,d x %s, %,.3f a unit it will serve over its life]", s.need().label(), s.count(),
                        t.getName(), s.pricePerUnit()));
                landLeft = Math.max(0, landLeft - s.landSqFt());
                cashLeft = Math.max(0, cashLeft - s.price());
            }
            out.printf("      the land office at x%s: %s a sq ft;%s%n", factors[f],
                    Formats.INSTANCE.amount(g.getLandManager().getOfficePricePerSqFt()), said);
        }
        market.restoreOffers(base, nextId);
        assertTrue("fixture: cards at nothing, as the listing stands and at ten times", cards > 0);
        assertTrue("every card retains the whole plan's net value and its cost per physical unit, recomputed to the bit", perBits);
        assertTrue("...its ground valued on the land the cards before it leave, and short of that by landShort, to the bit",
                leftBits);

        // No ground free: every road's ground at the land office's price.
        LandManager land = g.getLandManager();
        double owned = land.getOwnedSqFt();
        land.setOwnedSqFt(land.getAllocatedSqFt());
        // Since 0.7.57 the ground set by hand draws the land again and lists
        // its offers afresh from it; the prices below are the listing above's.
        market.restoreOffers(base, nextId);
        BuildAdvice.Measure m = BuildAdvice.Measure.of(BuildAdvice.Kind.ROADS);
        Map<BuildingsTemplate, Long> site = BuildAdvice.onSite(g, m);
        /*
         * FR7 (Jerus's star 4, 2026-10-18) RETIRED THIS BLOCK'S PREMISE: that the Elevated Highway is the cheapest road past
         * a price of ground, and the gravel road at nothing. The highway is not a street (it gives no access), so it is not
         * among the streets' candidates, and a gravel road's repairs rise with the traffic on its street, so on this city's
         * busy streets the paved road is the least at nothing too (RoadCheck 2 holds the quiet side, where gravel wins).
         * It asks now that the streets' card be the least over its life of the streets that keep the road ahead, the ground
         * at nothing, at ten times and at a thousand times the land office's price a square foot - each recomputed here from the
         * complete maintained-service plan, including later additions, financing and actual traffic wear -
         * and that the Paved Road be the leanest in ground. HW1 prices the relief of traffic as roads are
         * added, so the old single-road Paved-at-every-price path is no longer required.
         */
        BuildingsTemplate highway = template(g, "Elevated Highway"), lean = template(g, "Paved Road");

        double[] at = {0, 10, 1000};
        String[] cheapest = new String[at.length], card = new String[at.length];
        boolean thriftiest = BuildAdvice.unit(g, m, highway) == 0;
        double leanGround = lean.getLandSqFt() / BuildAdvice.unit(g, m, lean);
        for (int f = 0; f < at.length; f++) {
            market.restoreOffers(scaledOffers(base, at[f]), nextId);
            double streetCash = g.getCash(), streetLand = land.getAvailableSqFt();
            for (BuildAdvice.Suggestion s : BuildAdvice.suggest(g)) {
                if (s.measure().kind() == BuildAdvice.Kind.ROADS) {
                    card[f] = s.template().getName();
                    break;
                }
                streetCash = Math.max(0, streetCash - s.price());
                streetLand = Math.max(0, streetLand - s.landSqFt());
            }
            double least = Double.POSITIVE_INFINITY;
            for (BuildingsTemplate t : g.getBuildingManager().getTemplates()) {
                if (t.getCategory() != BuildingType.INFRASTRUCTURE || t.isHighway()) continue;
                double u = BuildAdvice.unit(g, m, t);
                if (!(u > 0)) continue;
                long[] today = BuildAdvice.count(g, m, site, t, new BuildAdvice.Ahead(0, 1, BuildAdvice.SLACK));
                if (today[0] <= 0) continue;
                if (BuildAdvice.count(g, m, site, t, BuildAdvice.opening(g, g.quoteBuild(t, today[0]).months))[1] != 1) continue;
                double ga = t.getLandSqFt() / u;
                if (f == 0) thriftiest &= t == lean || ga > leanGround;
                Set<BuildingsTemplate> skip = new HashSet<>(g.getBuildingManager().getTemplates());
                skip.remove(t);
                BuildAdvice.Suggestion candidate = BuildAdvice.suggestFor(g, null, m, streetCash, streetLand,
                        g.getAutoBuilder().getSlack(), skip, true);
                if (candidate != null && candidate.closes() && candidate.planValue() < least) {
                    least = candidate.planValue();
                    cheapest[f] = t.getName();
                }
            }
        }
        market.restoreOffers(base, nextId);
        land.setOwnedSqFt(owned);
        out.printf("      no ground free, the office's prices at x0, x10 and x1000: the streets' card %s, %s, %s; the least over its life, recomputed: %s, %s, %s%n",
                card[0], card[1], card[2], cheapest[0], cheapest[1], cheapest[2]);
        assertTrue("fixture: the Elevated Highway is no candidate for the streets, and of those that keep the road ahead the Paved"
                + " Road needs the least ground a trip", thriftiest);
        boolean agrees = true;
        for (int f = 0; f < at.length; f++) agrees &= card[f] != null && card[f].equals(cheapest[f]);
        assertTrue("the streets' card has the least complete maintained-service plan at every price of ground"
                + " (" + card[0] + ", " + card[1] + ", " + card[2] + ")", agrees);
    }

    /**
     * A card's figure, recomputed here from the model's own pieces (0.7.101,
     * BuildAdvice, A BUILDING OVER ITS LIFE): its order over its life - the
     * quote for its count (Game.quoteBuild(), or Game.quotePave() and the
     * ground a paving frees taken off), its ground at landValue() and
     * lifeFactor() months of running() each - over what it serves a month on
     * average over LIFE_YEARS years, each read at its middle month from its
     * opening at the demand today's grows to on lifeTrend() with the card's
     * slack, as the shortfall without it less the shortfall with it, the
     * year weighted by its twelve months at the life's rate; where the
     * measure has no shortfall (BuildAdvice.weighsServed()) or the order
     * serves none of it, over the count times what one serves.
     */
    static double lifeFigure(Game g, BuildAdvice.Suggestion s, double landLeft) {
        double[] figure = valueFigure(g, s, landLeft);
        return figure[1] > 0 ? figure[0] / figure[1] : Double.POSITIVE_INFINITY;
    }

    static double planFigure(Game g, BuildAdvice.Suggestion s, double landLeft) { return valueFigure(g, s, landLeft)[0]; }

    /** Recompute the invoice, delayed running, actual payroll return and physical relief; no reserve is lost work. */
    static double[] valueFigure(Game g, BuildAdvice.Suggestion s, double landLeft) {
        return valueFigure(g, s, landLeft, g.getCash());
    }

    static double[] valueFigure(Game g, BuildAdvice.Suggestion s, double landLeft, double cashLeft) {
        return AdviceValueOracle.value(g, s, landLeft, cashLeft);
    }

    /** The offers' records with each one's dollar price times f (LandParcel.offerRow(): the price second from the end). */
    static double[][] scaledOffers(double[][] base, double f) {
        double[][] st = new double[base.length][];
        for (int i = 0; i < base.length; i++) {
            st[i] = base[i].clone();
            st[i][LandParcel.OFFER_FIELDS - 2] *= f;
        }
        return st;
    }

    /* ============================ 8. SLACK BUILT ============================ */

    /**
     * SLACK BUILT (0.7.51): a served card - power, water, the road, care,
     * the schools - at 100% or more of its demand at its projection with
     * SLACK on top, not just off NEEDS YOU's list; care's and a basic
     * school's demand there exactly today's times k and 1 + SLACK; and the
     * count the least covering that projected demand with the shared reserve.
     */
    static void slackBuilt(Game g, List<BuildAdvice.Suggestion> advice) {
        out.println("\n--- 8. slack built: a served card at 100% of its demand projected and SLACK past it;"
                + " one fewer misses that projected demand ---");
        boolean more = false;
        for (BuildAdvice.Suggestion s : advice) {
            BuildAdvice.Measure m = s.measure();
            Map<BuildingsTemplate, Long> with = BuildAdvice.plus(BuildAdvice.onSite(g, m), s.template(), s.count());
            String what = s.need().label() + ", " + s.count() + " " + s.template().getName();
            bits(what + ": sized with the player's automatic reserve as its slack", s.ahead().slack(), g.getAutoBuilder().getSlack());
            if (BuildAdvice.isServed(m) && m.kind() != BuildAdvice.Kind.TRANSIT) {
                double[] there = BuildAdvice.supplyDemand(g, m, with, s.ahead());
                assertTrue(what + ": at 100% or more of its demand projected and SLACK past it ("
                        + String.format("%.4f", CityNeeds.servedShare(there[0], there[1])) + ")",
                        CityNeeds.servedShare(there[0], there[1]) >= 1);
                if (m.kind() == BuildAdvice.Kind.CARE || (m.kind() == BuildAdvice.Kind.SCHOOL && m.school().isBasic())) {
                    double[] now = BuildAdvice.supplyDemand(g, m, with);
                    bits(what + ": ...that demand is today's times k and 1 + SLACK", there[1], s.ahead().scale() * now[1]);
                }
                Map<BuildingsTemplate, Long> oneFewer = BuildAdvice.plus(
                        BuildAdvice.onSite(g, m), s.template(), s.count() - 1);
                double[] shortOf = BuildAdvice.supplyDemand(g, m, oneFewer, s.ahead());
                assertTrue(what + ": one fewer misses the full projected demand and shared reserve",
                        CityNeeds.servedShare(shortOf[0], shortOf[1]) < 1);
            }
            long old = BuildAdvice.count(g, m, BuildAdvice.onSite(g, m), s.template())[0];
            if (!BuildAdvice.isServed(m) || m.kind() == BuildAdvice.Kind.TRANSIT) {
                assertTrue(what + ": never fewer than the old rule's count (" + old + ")", s.count() >= old);
            }
            out.println("      " + what + ": the former listing-threshold count was " + old);
            more |= s.count() > old;
        }
        // Whole-plan ranking can select a larger unit whose rounding absorbs the margin.
        // The same city's walk-in-only fallback card still exposes the added buildings.
        BuildAdvice.Measure care = BuildAdvice.Measure.care(CareType.GENERAL);
        BuildingsTemplate clinic = template(g, "Walk-in Clinic");
        Set<BuildingsTemplate> skip = new HashSet<>(g.getBuildingManager().getTemplates());
        skip.remove(clinic);
        BuildAdvice.Suggestion fallback = BuildAdvice.suggestFor(g, null, care, g.getCash(),
                g.getLandManager().getAvailableSqFt(), g.getAutoBuilder().getSlack(), skip, true);
        long oldFallback = BuildAdvice.count(g, care, BuildAdvice.onSite(g, care), clinic)[0];
        assertTrue("fixture: the slack and projection add buildings to a listed or fallback card in the same city",
                more || fallback != null && fallback.count() > oldFallback);
    }

    /* ============================ 9. NO HIGHER EDUCATION WITHOUT ITS PIPELINE ============================ */

    /**
     * NO HIGHER EDUCATION WITHOUT ITS PIPELINE (0.7.51). Every college or
     * university row wants no more than would come and no more than would
     * be hired, to the bit, and with no seats of its kind at least half the
     * smallest school. The short city without its university has students
     * for one and too few posts for its graduates: no row and no card; the
     * posts brought in - Engineering Services Offices, standing - and the
     * row is there. And the playtest's founding at month 9, which the old
     * rule told to build a university, gets none.
     *
     * WG3 (2026-11-25): the founding's students answer to the degree's pay
     * after its cost. Its best ungated degree job pays about 1.2 diplomas,
     * near the break-even of four years out of work, so the founding itself
     * draws no class (Becker 1964; Freeman 1976: enrolment fell when the
     * college premium did): no row, and none of its students without a gain.
     * The hiring guard is still tested on the founding: one degree job is
     * offered at three diplomas, a class would come, its posts would not
     * hire one, and there is still no row.
     */
    static void thePipeline(Path root, Game g, List<CityNeeds.Need> all) {
        out.println("\n--- 9. no higher education without its pipeline: no more wanted than would come or be hired;"
                + " a first school half full ---");
        int[] rows = {0, 0};
        higherRows(g, all, "the short city", rows);

        EducationType uni = EducationType.UNIVERSITY;
        Game u = shortCity(root, "short-no-university", true, Set.of("University"));
        // Its students' fees paid, so more would come than a first university wants (Education.willingShare()).
        u.getEducation().setTuitionSubsidy(1);
        double first = Math.max(CityNeeds.SEATS_FLOOR, CityNeeds.FIRST_SCHOOL_SHARE * CityNeeds.smallestSchool(u, uni));
        double come = CityNeeds.wouldCome(u, uni), hires = CityNeeds.hires(u, uni, 1);
        out.printf("      no university, fees paid: %,.0f would come, %,.0f would be hired, a first university wants %,.0f%n",
                come, hires, first);
        assertTrue("fixture: with no university and its fees paid, more would come than a first one wants", come >= first);
        assertTrue("fixture: ...and its graduates' posts would not fill one", hires < first);
        List<CityNeeds.Need> before = CityNeeds.measure(u, CityNeeds.PLAIN);
        assertTrue("no UNIVERSITY row", schoolRow(before, uni) == null);
        assertTrue("...and no university card", !suggests(u, before, uni));
        BuildingsTemplate office = template(u, "Engineering Services Office");
        int posts = 0;
        for (JobType j : JobType.values()) if (WageBand.of(j) == uni.produces()) posts += office.getJobs(j);
        int offices = 0;
        while (CityNeeds.hires(u, uni, 1) < first && offices < 10_000) {
            u.getBuildingManager().addStack(office, 1, true);
            offices++;
        }
        hires = CityNeeds.hires(u, uni, 1);
        out.printf("      %,d Engineering Services Offices standing, %,d university posts each: %,.0f would be hired%n",
                offices, posts, hires);
        assertTrue("fixture: the offices' posts bring the hires to a first university's", hires >= first);
        List<CityNeeds.Need> after = CityNeeds.measure(u, CityNeeds.PLAIN);
        assertTrue("...and the UNIVERSITY row is there", schoolRow(after, uni) != null);
        higherRows(u, after, "...with the offices", rows);
        assertTrue("fixture: the rows above held a school with seats and one with none", rows[0] > 0 && rows[1] > 0);

        // ...THE FOUNDING ITSELF, FROM THE NINTH TO MONTH 36 (LD1, 2026-10-31): its students follow the degree's pay after cost.
        Game n = founded(root, "founded-native", 9);
        double comeN = CityNeeds.wouldCome(n, uni);
        while (comeN < CityNeeds.SEATS_FLOOR && n.getMonth() < 36) {
            quietly(() -> n.simulateMonths(1));
            comeN = CityNeeds.wouldCome(n, uni);
        }
        LabourMarket nm = n.getLabourMarket();
        SchoolingLadder.View nv = n.getEducation().schoolingLadder(nm, AdultStage.YOUNG);
        double nativeReturn = 0;
        for (AdultStage stage : AdultStage.values()) nativeReturn += n.getEducation().studyReturn(uni, nm, stage);
        out.printf("      the founding at month %d: %,d people, %,.0f would come to a university; its degree pays %.2f diplomas,"
                        + " %+.3f after cost (young)%n", n.getMonth(), n.getPopulationManager().getPopulation(), comeN,
                nv.row(uni).paid() / nv.row(EducationType.HIGH).paid(), nv.gain(uni));
        assertTrue("the founding's would-be students follow the degree's pay after cost: none without a gain",
                nativeReturn > 0 || comeN == 0);
        List<CityNeeds.Need> n9 = CityNeeds.measure(n, CityNeeds.PLAIN);
        assertTrue("the founding gets no university row", schoolRow(n9, uni) == null);
        assertTrue("...and no university card", !suggests(n, n9, uni));

        Game f = founded(root, "founded", 9);
        Education school = f.getEducation();
        LabourMarket market = f.getLabourMarket();
        // Controlled offer: an existing ungated degree job pays three diploma wages; its posts stay unchanged.
        market.getWages()[JobType.UNIV_SCIENCE.ordinal()] = 3 * market.getWage(JobType.DIPLOMA);
        double come9 = CityNeeds.wouldCome(f, uni);
        while (come9 < CityNeeds.SEATS_FLOOR && f.getMonth() < 36) {
            quietly(() -> f.simulateMonths(1));
            come9 = CityNeeds.wouldCome(f, uni);
        }
        long uniPosts = 0;
        long[] jobs = f.getBuildingManager().getTotalJobs();
        for (JobType j : JobType.values()) if (WageBand.of(j) == uni.produces()) uniPosts += jobs[j.ordinal()];
        double hires9 = CityNeeds.hires(f, uni, 1);
        assertTrue("controlled return: eligible adults and native affordability are positive",
                school.eligibleFor(uni, f.getPopulationManager()) > 0 && school.studyAffordability(uni, market) > 0);
        for (AdultStage stage : AdultStage.values())
            assertTrue("controlled return: positive native after-cost return for " + stage,
                    school.studyReturn(uni, market, stage) > 0);
        assertTrue("controlled return: genuine graduate posts and hires both stay below a class",
                uniPosts > 0 && uniPosts < CityNeeds.SEATS_FLOOR && hires9 > 0 && hires9 < CityNeeds.SEATS_FLOOR);
        out.printf("      controlled-return founding at month %d: %,d people, %,.0f would come to a university, %,d university posts%n",
                f.getMonth(), f.getPopulationManager().getPopulation(), come9, uniPosts);
        out.printf("      native cause: eligible %.6f, affordability %.6f, returns young %.6f established %.6f, hires %.6f%n",
                school.eligibleFor(uni, f.getPopulationManager()), school.studyAffordability(uni, market),
                school.studyReturn(uni, market, AdultStage.YOUNG), school.studyReturn(uni, market, AdultStage.ESTABLISHED), hires9);
        assertTrue("fixture: controlled return from the ninth month brings at least a university class by month 36",
                f.getMonth() >= 9 && f.getMonth() <= 36 && come9 >= CityNeeds.SEATS_FLOOR);
        List<CityNeeds.Need> f9 = CityNeeds.measure(f, CityNeeds.PLAIN);
        assertTrue("no university row there", schoolRow(f9, uni) == null);
        assertTrue("...and no university card", !suggests(f, f9, uni));
    }

    /** Every school row above the ladder: no more wanted than would come or be hired, to the bit; with no school of its kind (no seats but the founding schools', EDU2), a first school's. rows[0] counts those with one, rows[1] those without. */
    static void higherRows(Game g, List<CityNeeds.Need> all, String where, int[] rows) {
        for (CityNeeds.Need n : all) {
            if (n.kind() != CityNeeds.Kind.HIGHER_SCHOOL) continue;
            EducationType t = n.school();
            double want = n.b(), come = CityNeeds.wouldCome(g, t), hires = CityNeeds.hires(g, t, 1);
            String what = where + ", " + n.label() + " (" + n.reading() + ")";
            assertTrue(what + ": wanted is no more than would come (" + String.format("%,.0f", come) + ")", want <= come);
            assertTrue(what + ": ...and no more than would be hired (" + String.format("%,.0f", hires) + ")", want <= hires);
            bits(what + ": ...it is the smaller", want, Math.min(come, hires));
            if (n.a() <= g.getBuildingManager().foundingPlaces(t)) {
                assertTrue(what + ": with no seats but the founding schools', at least a class and half the smallest school",
                        want >= Math.max(CityNeeds.SEATS_FLOOR, CityNeeds.FIRST_SCHOOL_SHARE * CityNeeds.smallestSchool(g, t)));
                rows[1]++;
            } else {
                rows[0]++;
            }
        }
    }

    /** R1f: the young historical founding has no university class; its basic-school pipeline still gates advice. */
    static void historicalPipeline() {
        out.println("\n--- 9b. the 1900 city: no university advice ahead of its class ---");
        Game g = new Game(GameFiles.scratch("buildadvicecheck-1900"), LongPlaytest.founding().withUnfitted(true));
        quietly(() -> { g.run(); g.simulateMonths(12); });
        EducationType uni = EducationType.UNIVERSITY;
        double come = CityNeeds.wouldCome(g, uni);
        double first = Math.max(CityNeeds.SEATS_FLOOR, CityNeeds.FIRST_SCHOOL_SHARE * CityNeeds.smallestSchool(g, uni));
        out.printf("   1900 founding at month %d: %.2f would come, first school threshold %.2f%n", g.getMonth(), come, first);
        assertTrue("fixture: the historical founding has no first university class", come < first);
        BuildingsTemplate office = template(g, "Engineering Services Office");
        int offices = 0;
        while (CityNeeds.hires(g, uni, 1) < first && offices < 10_000) {
            g.getBuildingManager().addStack(office, 1, true);
            offices++;
        }
        assertTrue("fixture: degree jobs alone would fill a first university, isolating the missing class",
                CityNeeds.hires(g, uni, 1) >= first && CityNeeds.wouldCome(g, uni) < first);
        List<CityNeeds.Need> needs = CityNeeds.measure(g, CityNeeds.PLAIN);
        assertTrue("the 1900 pipeline offers no university row before its class", schoolRow(needs, uni) == null);
        assertTrue("the 1900 pipeline offers no university card before its class", !suggests(g, needs, uni));
        higherRows(g, needs, "the 1900 founding", new int[2]);
    }

    static CityNeeds.Need schoolRow(List<CityNeeds.Need> all, EducationType t) {
        for (CityNeeds.Need n : all) if (n.kind() == CityNeeds.Kind.HIGHER_SCHOOL && n.school() == t) return n;
        return null;
    }

    static boolean suggests(Game g, List<CityNeeds.Need> all, EducationType t) {
        for (BuildAdvice.Suggestion s : BuildAdvice.suggest(g, all)) {
            if (s.measure().kind() == BuildAdvice.Kind.SCHOOL && s.measure().school() == t) return true;
        }
        return false;
    }

    /** The default playtest's founding (LongPlaytest's own: Standard, its first houses, shops and fields), played to `month`. */
    static Game founded(Path root, String name, int month) {
        Game g = new Game(new GameFiles(root.resolve(name), root.resolve(name + "-no-legacy")), LongPlaytest.founding());
        PrintStream was = LongPlaytest.out;
        LongPlaytest.out = quiet;
        try {
            quietly(() -> {
                g.run();
                LongPlaytest.build(g, "House", 40);
                LongPlaytest.build(g, "Convenience Store", 3);
                LongPlaytest.build(g, "Mixed Farm", 2);
                g.simulateMonths(3);
                LongPlaytest.build(g, "House", 20);
                g.simulateMonths(4);
                LongPlaytest.build(g, "Convenience Store", 2);
                LongPlaytest.build(g, "Construction Depot", 1);
                g.simulateMonths(month - g.getMonth());
            });
        } finally {
            LongPlaytest.out = was;
        }
        return g;
    }

    /* ============================ 10. SIZED TO THE PROJECTION ============================ */

    /**
     * The share of its people the short city's rising history gains a month in section 10, over the businesses' window.
     *
     * WG2, {next}, 2026-11-10: two per cent (k 1.12 over the horizon) until senior care stopped lifting the jobs' draw: the short city
     * then stood at 3,902 people with three cards, Police Station 1, Paved Road 5 and Walk-in Clinic 2, and the trend raised none of
     * them (1, 5 and 2 flat and rising), so the fixture's condition, that the projection raises one count, was not caused. Three per
     * cent (k 1.18) is the least whole per cent that raises one (Paved Road 5 to 6; four, 1.24, the same; six, 1.36, adds a second,
     * Walk-in Clinic 2 to 3), and the claims that follow are as they were.
     */
    static final double RISE_A_MONTH = .03;

    /**
     * SIZED TO THE PROJECTION (0.7.51): the short city's population history
     * rising - RISE_A_MONTH a month over the businesses' window to the
     * people it has - against the same history flat. Every card's growth is
     * BusinessInvestment.growthFactor() over its wait and the horizon they
     * plan past it, to the bit: the wait as it is (BA1 took the twelve-month
     * hold off it), and the horizon the most of PLANNING_HORIZON and the wait
     * but never past HORIZON_MOST (horizonFor(), worked here from the two
     * constants); and no card orders fewer than the flat history's, for the
     * same need and building.
     */
    static void sizedToTheProjection(Path root) {
        out.println("\n--- 10. sized to the projection: the businesses' growthFactor() over the wait and the horizon ---");
        Game g = shortCity(root, "short-grow", true);
        BusinessInvestment bi = g.getBusinessInvestment();
        long pop = g.getPopulationManager().getPopulation();
        List<Long> flat = new ArrayList<>(), rising = new ArrayList<>();
        for (int i = 0; i < BusinessInvestment.TREND_WINDOW; i++) {
            flat.add(pop);
            rising.add(Math.round(pop * (1 - RISE_A_MONTH * (BusinessInvestment.TREND_WINDOW - 1 - i))));
        }
        bi.restorePopulationHistory(flat);
        List<BuildAdvice.Suggestion> still = BuildAdvice.suggest(g);
        bi.restorePopulationHistory(rising);
        List<BuildAdvice.Suggestion> grown = BuildAdvice.suggest(g);
        out.printf("      %,d people, homes for %,.0f; rising %,.1f a month%n", pop, bi.reachablePopulation(), bi.getPopulationGrowth());
        assertTrue("fixture: the rising history is a trend the businesses read", bi.getPopulationGrowth() > 0);
        boolean grows = !grown.isEmpty(), raised = false, compared = false;
        for (BuildAdvice.Suggestion s : grown) {
            String what = s.need().label() + ", " + s.template().getName();
            double wait = Double.isNaN(s.lead()) ? 0 : Math.max(0, s.lead());
            double horizon = Math.min(BusinessInvestment.HORIZON_MOST, Math.max(BusinessInvestment.PLANNING_HORIZON, wait));
            bits(what + ": k is growthFactor(" + String.format("%.2f", wait) + " + the horizon, " + String.format("%.2f", horizon) + ")", s.ahead().k(),
                    bi.growthFactor(wait + horizon));
            grows &= s.ahead().k() > 1;
            for (BuildAdvice.Suggestion f : still) {
                if (f.need().kind() != s.need().kind() || f.measure().equals(s.measure()) == false || f.template() != s.template()) continue;
                compared = true;
                assertTrue(what + ": " + s.count() + " rising, never fewer than flat's " + f.count(), s.count() >= f.count());
                raised |= s.count() > f.count();
            }
        }
        Observation.reached("fixture: every card grows with the trend (k over 1)", grows);
        Observation.reached("fixture: a card of the same building in both", compared);
        Observation.reached("fixture: and the projection raises one count", raised);
    }

    /* ============================ 11. THE RUN ============================ */

    /**
     * THE RUN (0.7.51): "Build all three" places BuildAdvice.run(), the
     * cards' orders in their order. In the short city no card is short of
     * land and the run goes all the way; placed in turn in a twin it charges
     * Game.buildRunInvoice(), the header's total, to the bit. With the
     * ground for the first card alone, the second is short, and the run
     * stops there, for land. (With half the second's as well, the roads
     * card turned to a road that fits: the land rule at work.)
     */
    static void theRun(Path root, Game g, List<BuildAdvice.Suggestion> advice) {
        out.println("\n--- 11. the run: Build all three goes all the way exactly when no card is short of land,"
                + " and charges the header's total ---");
        LinkedHashMap<BuildingsTemplate, Long> run = BuildAdvice.run(advice);
        LinkedHashMap<BuildingsTemplate, Long> mine = new LinkedHashMap<>();
        for (BuildAdvice.Suggestion s : advice) mine.merge(s.template(), s.count(), Long::sum);
        assertTrue("the run is the cards' orders in their order, two of one building added together",
                new ArrayList<>(run.entrySet()).equals(new ArrayList<>(mine.entrySet())));
        boolean anyShort = false;
        for (BuildAdvice.Suggestion s : advice) anyShort |= s.landShort() > 0;
        assertTrue("fixture: the short city has the ground for every card", !anyShort);
        assertTrue("...and the run goes all the way: buildRunAhead() is every order, buildRunStop() SUCCESS",
                g.buildRunAhead(run) == run.size() && g.buildRunStop(run) == Game.BuildResult.SUCCESS);
        double invoice = g.buildRunInvoice(run);
        Game t = twin(g);
        double[] charged = {0};
        boolean[] placed = {true};
        quietly(() -> {
            t.setCashForTest(invoice * 2 + Founding.WEALTHY_CASH);
            for (Map.Entry<BuildingsTemplate, Long> e : run.entrySet()) {
                placed[0] &= t.buildStack(template(t, e.getKey().getName()), e.getValue(), false) == Game.BuildResult.SUCCESS;
                charged[0] += t.getTotalBuildingCost();
            }
        });
        assertTrue("fixture: the run placed in turn in a twin", placed[0]);
        bits("...charges the header's total, Game.buildRunInvoice() of the run, to the bit", charged[0], invoice);

        Game h = shortCity(root, "short-run", true);
        List<BuildAdvice.Suggestion> plenty = BuildAdvice.suggest(h);
        LandManager land = h.getLandManager();
        land.setOwnedSqFt(land.getAllocatedSqFt() + plenty.get(0).landSqFt());
        List<BuildAdvice.Suggestion> cut = BuildAdvice.suggest(h);
        int firstShort = -1;
        for (int i = 0; i < cut.size() && firstShort < 0; i++) if (cut.get(i).landShort() > 0) firstShort = i;
        LinkedHashMap<BuildingsTemplate, Long> stops = BuildAdvice.run(cut);
        out.printf("      ground for the first card alone: %,.0f sq ft free; the first short card: %d of %d%n",
                land.getAvailableSqFt(), firstShort + 1, cut.size());
        assertTrue("fixture: with the ground for the first card alone, a card after it is short of land", firstShort > 0);
        assertTrue("fixture: ...and no two cards are one building, so the run's orders are the cards", stops.size() == cut.size());
        assertTrue("...and the run stops at the first short card, for land",
                h.buildRunAhead(stops) == firstShort && h.buildRunStop(stops) == Game.BuildResult.NO_LAND);
    }

    /* ============================ 12. THE BEDS LESS THE PRICED OUT ============================ */

    /**
     * THE BEDS LESS THE PRICED OUT (0.7.106, batch P5; Jerus's A20 - 0.7.27's
     * D16, "switch"). NEEDS YOU's care rows, Build's rings and an order's
     * after read a kind of care's places as its staffed beds less the people
     * the fee turned away last month (Healthcare.getPricedOut()); the beds
     * alone until then. The fixture causes the priced out: the month's
     * record of the city's care, written by the service's own month
     * (Healthcare.advanceMonth()), with the beds offered to the people they
     * could take and half of them able to pay - after every other section,
     * so nothing else reads it.
     */
    static void thePricedOut(Game g) {
        out.println("\n--- 12. care is the beds less the priced out: NEEDS YOU's row, Build's ring and an order's after ---");
        Healthcare hc = g.getHealthcare();
        BuildingManager bm = g.getBuildingManager();
        double[] fill = g.getPopulationManager().getJobFillRate();
        CareType care = null;
        double beds = 0, people = 0;
        for (CareType c : new CareType[] { CareType.GENERAL, CareType.CHILDCARE, CareType.SENIOR }) {
            double b = bm.getStaffedCareCapacity(c, fill), n = c.populationServed(g.getCohorts());
            if (care == null && b > 0 && b < n) { care = c; beds = b; people = n; }
        }
        if (!Observation.reached("fixture: a kind of care whose staffed beds are short of its people",
                care != null,
                "section 12 priced-out care advice")) return;
        if (care == null) return;
        BuildAdvice.Measure m = BuildAdvice.Measure.care(care);
        double[] offered = new double[CareType.values().length], half = new double[CareType.values().length];
        java.util.Arrays.fill(half, 1);
        offered[care.ordinal()] = Math.min(beds, people);
        half[care.ordinal()] = .5;
        hc.advanceMonth(0, 0, offered, half, 0, 0, bm.getCareCapacity(CareType.BURIAL),
                bm.getStaffedCareCapacity(CareType.CREMATION, fill));
        double priced = hc.getPricedOut(care);
        out.printf("      %s: %,.0f staffed beds for %,.0f, %,.0f priced out%n", care.getLabel(), beds, people, priced);
        close("fixture: the fee turned away half of those the beds could take", priced, .5 * beds, 1e-9);
        CityNeeds.Need row = null;
        for (CityNeeds.Need n : CityNeeds.measure(g, CityNeeds.PLAIN)) {
            if (n.kind() == CityNeeds.Kind.CARE && n.care() == care) row = n;
        }
        assertTrue("fixture: NEEDS YOU has its row", row != null);
        if (row == null) return;
        close("NEEDS YOU'S ROW CARRIES THE BEDS LESS THE PRICED OUT", row.a(), beds - priced, 1e-9);
        close("...and reads them served over its people", CityNeeds.careServed(g, care, g.getCohorts(), fill),
                CityNeeds.servedShare(beds - priced, people), 1e-12);
        assertTrue("...lower than the beds alone read", CityNeeds.careServed(g, care, g.getCohorts(), fill)
                < CityNeeds.servedShare(beds, people));
        close("...the share the month itself applies with the beds short: their cover times the share who could pay",
                CityNeeds.careCover(g, care, g.getCohorts(), fill), Health.coverageOf(beds, people) * .5, 1e-12);
        close("BUILD'S RING READS THE SAME", BuildAdvice.cover(g, m, Map.of()), Health.coverageOf(beds - priced, people), 1e-12);
        BuildingsTemplate t = null;
        for (BuildingsTemplate c : bm.getTemplates()) if (t == null && c.getCare() == care) t = c;
        Map<BuildingsTemplate, Long> one = new LinkedHashMap<>();
        one.put(t, 1L);
        close("AN ORDER'S AFTER: its staffed places added, the month's priced out held",
                BuildAdvice.supplyDemand(g, m, one)[0],
                beds + t.getCapacity() * BuildAdvice.staffing(t, fill) - priced, 1e-9);
        java.util.Arrays.fill(half, 1);
        hc.advanceMonth(0, 0, offered, half, 0, 0, bm.getCareCapacity(CareType.BURIAL),
                bm.getStaffedCareCapacity(CareType.CREMATION, fill));
        close("NOBODY PRICED OUT, THE BEDS, AS BEFORE", BuildAdvice.supplyDemand(g, m, Map.of())[0], beds, 0);
    }

    /* ============================ 13. A BERTH PAYS BACK (FR3) ============================ */

    /**
     * A BERTH PAYS BACK (FR3, docs/queue/FR3.md 6 item 9): the advice offers
     * a berth on its payback, Ports.berthPaysBack() - the kind's uncovered
     * tonnes a month reaching WORTH_A_BERTH / the port dues dial of that
     * berth's month - and of a kind's terminals the largest that pays back.
     * The fixture CAUSES the uncovered dry bulk: a scratch city whose Ports
     * month is begun and told that many tonnes of iron ore crossed the
     * boundary (Ports.tally(), as PortCheck tells it), no berth standing or
     * on site; every threshold is from the constants and Ports.berthMonth().
     */
    static void aBerthPaysBack(Path root) {
        out.println("\n--- 13. a berth pays back (FR3): the Bulk Berth, the Bulk Terminal, the dues dial, the coast ---");
        GameFiles files = new GameFiles(root.resolve("berth"), root.resolve("berth-no-legacy"));
        Game g = new Game(files);
        quietly(() -> {
            g.newGame();
            g.setCashForTest(Founding.WEALTHY_CASH * 100);
        });
        BuildingsTemplate berth = template(g, "Bulk Berth"), terminal = template(g, "Bulk Terminal");
        Ports.Cargo kind = Ports.Cargo.DRY_BULK;
        BuildAdvice.Measure m = BuildAdvice.Measure.port(kind);
        double berthMonth = Ports.berthMonth(berth), terminalMonth = Ports.berthMonth(terminal);
        double atBerth = Ports.WORTH_A_BERTH * berthMonth, atTerminal = Ports.WORTH_A_BERTH * terminalMonth;
        TaxPolicy dues = g.getEconomyManager().getTaxPolicy();
        assertTrue("fixture: the Bulk Berth and the Bulk Terminal are dry bulk berths, the Berth the smaller",
                Ports.isPort(berth) && Ports.isPort(terminal) && berth.berthCargo() == kind && terminal.berthCargo() == kind
                        && berthMonth > 0 && berthMonth < terminalMonth);
        assertTrue("fixture: no berth stands or is on site, and the dues dial is at its default",
                Ports.berths(g.getBuildingManager())[kind.ordinal()] == 0 && Ports.berthsOnSite(g.getBuildingManager())[kind.ordinal()] == 0
                        && dues.getPortDues() == TaxPolicy.DEFAULT_PORT_DUES);

        // No coast: the tonnes that would fill the Bulk Terminal four times over, and no sea to build on.
        causeDryBulk(g, atTerminal * 4);
        assertTrue("fixture: the city owns no sea", g.getLandManager().getSeaKm2() == 0 && !g.hasCoastFor(berth, 1));
        assertTrue("fixture: the uncovered dry bulk is the tonnes told",
                g.getPorts().uncovered(kind, Ports.berths(g.getBuildingManager()), null) == atTerminal * 4);
        assertTrue("A CITY WITH NO COAST IS ADVISED NO BERTH, however many tonnes", ask(g, m) == null);

        // The coast, bought the way PortCheck buys it.
        PortCheck.quiet = quiet;
        boolean coast = PortCheck.buyCoast(g);
        assertTrue("fixture: the city buys an offer that runs out to the sea", coast && g.hasCoastFor(berth, 1));
        if (!coast) return;
        quietly(() -> g.setCashForTest(Founding.WEALTHY_CASH * 100));

        causeDryBulk(g, atBerth);
        BuildAdvice.Suggestion s = ask(g, m);
        assertTrue("A BERTH'S MONTH AT WORTH_A_BERTH: the Bulk Berth is advised, one", s != null && s.template() == berth && s.count() == 1);
        if (s != null) {
            bits("...its card reads the uncovered tonnes now", s.before(), atBerth);
            bits("...and the tonnes left with the berth standing", s.after(), Math.max(0, atBerth - berthMonth));
            bits("...at the price the Build button charges", s.price(), g.quoteBuild(berth, 1).total);
        }
        causeDryBulk(g, Math.nextDown(atBerth));
        assertTrue("JUST UNDER IT: no berth is advised", ask(g, m) == null);
        causeDryBulk(g, atTerminal);
        s = ask(g, m);
        assertTrue("PAST WORTH_A_BERTH OF THE BULK TERMINAL'S MONTH: the largest that pays back, the Bulk Terminal",
                s != null && s.template() == terminal);
        causeDryBulk(g, Math.nextDown(atTerminal));
        s = ask(g, m);
        assertTrue("...a hair under it, the Bulk Berth again", s != null && s.template() == berth);
        causeDryBulk(g, atTerminal);
        assertTrue("...with the Bulk Terminal passed over, the Bulk Berth",
                BuildAdvice.portTerminal(g, m, Map.of(), Set.of(terminal)) == berth);

        // The dial: dues at twice the cost-recovering rate pay a berth back at half the tonnes.
        double half = Ports.WORTH_A_BERTH / 2 * berthMonth;
        causeDryBulk(g, half);
        assertTrue("fixture: half the threshold is no berth's worth at the default dial", ask(g, m) == null);
        dues.setPortDues(2);
        s = ask(g, m);
        assertTrue("THE DIAL AT 2, AT HALF THE THRESHOLD: the Bulk Berth", s != null && s.template() == berth);
        causeDryBulk(g, Math.nextDown(half));
        assertTrue("...a hair under half, none", ask(g, m) == null);
        dues.setPortDues(0);
        causeDryBulk(g, atTerminal * 4);
        assertTrue("THE DIAL AT 0 - no dues, no payback - NONE however many tonnes", ask(g, m) == null);
        dues.setPortDues(TaxPolicy.DEFAULT_PORT_DUES);
        s = ask(g, m);
        assertTrue("...and back at the default the same tonnes advise the Bulk Terminal", s != null && s.template() == terminal);

        // SL1 (2026-10-28): the card offers the COUNT the tonnes pay back (Ports.payingCount()), its price, ground and figures the count's.
        causeDryBulk(g, 2.7 * terminalMonth);
        s = ask(g, m);
        assertTrue("fixture: 2.7 Bulk Terminals' months of uncovered dry bulk pay three back at the default dial",
                Ports.payingCount(2.7 * terminalMonth, terminalMonth, dues.getPortDues()) == 3);
        assertTrue("SL1, 2.7 TERMINALS' MONTHS UNCOVERED: the card offers three Bulk Terminals, one order", s != null && s.template() == terminal && s.count() == 3);
        if (s != null) {
            bits("...at the price the Build button charges for the three", s.price(), g.quoteBuildOn(terminal, 3, Landmasses.RULE).total);
            bits("...the tonnes left with the three standing, none", s.after(), 0);
            assertTrue("...the order closes the measure and its ground is the three terminals'",
                    s.closes() && s.landSqFt() == 3 * terminal.getLandSqFt());
        }

        // SL1: the size follows the kind's whole trade, not what is left uncovered of it.
        double few = 3.5 * berthMonth;
        quietly(() -> g.getBuildingManager().addStack(berth, 2, true));
        causeDryBulk(g, few + 2 * berthMonth);
        assertTrue("fixture: two Bulk Berths stand, the trade (5.5 Bulk Berths' month) is under the Bulk Terminal's break-even, and 3.5 Bulk Berths' month of it is uncovered",
                Ports.berths(g.getBuildingManager())[kind.ordinal()] == 2 * berthMonth && g.getPorts().carriable(kind) < atTerminal
                        && Math.abs(g.getPorts().uncovered(kind, Ports.berths(g.getBuildingManager()), null) - few) < 1e-6);
        s = ask(g, m);
        assertTrue("SL1, THE TRADE UNDER THE BULK TERMINAL'S BREAK-EVEN: the card offers Bulk Berths, three", s != null && s.template() == berth && s.count() == 3);
        quietly(() -> g.getBuildingManager().addStack(berth, 10, true));
        causeDryBulk(g, few + 12 * berthMonth);
        assertTrue("fixture: twelve Bulk Berths stand, the trade is past the Bulk Terminal's break-even, and the same 3.5 Bulk Berths' month is uncovered",
                g.getPorts().carriable(kind) >= atTerminal && Ports.berthPaysBack(g.getPorts().uncovered(kind, Ports.berths(g.getBuildingManager()), null), berthMonth, 1)
                        && !Ports.berthPaysBack(g.getPorts().uncovered(kind, Ports.berths(g.getBuildingManager()), null), terminalMonth, 1));
        s = ask(g, m);
        assertTrue("SL1, THE TRADE PAST IT: the same uncovered tonnes make the card ONE Bulk Terminal, which the Bulk Berths kept off the advice for ever",
                s != null && s.template() == terminal && s.count() == 1);
    }

    static void powerForTheCalmPeak(Game fixture) {
        out.println("\n--- 14. power is planned for the peak (PW1; PW3 the year's peak hour): a wind farm adds its credit there, the figure is the peak hour's draw over the firm supply ---");
        // The short city's twin (it stands staffed, with its Coal Power Plant), six Wind Farms standing in it and the month's services pass run.
        Game g = twin(fixture);
        Map<BuildingsTemplate, Long> six = new LinkedHashMap<>();
        six.put(template(g, "Wind Farm"), 6L);
        builtAndRead(g, BuildAdvice.Measure.of(BuildAdvice.Kind.POWER), six);
        BuildAdvice.Measure power = BuildAdvice.Measure.of(BuildAdvice.Kind.POWER);
        BuildingsTemplate wind = template(g, "Wind Farm"), coal = template(g, "Coal Power Plant"), house = template(g, "House");
        double[] fill = g.getPopulationManager().getJobFillRate();
        double staffWind = BuildAdvice.staffing(wind, fill), staffCoal = BuildAdvice.staffing(coal, fill);
        assertTrue("fixture: the Wind Farm is wind and the Coal Power Plant is not; both can be staffed; six of the one and a plant of the other stand",
                wind.isWind() && !coal.isWind() && staffWind > 0 && staffCoal > 0
                        && g.getBuildingManager().getQuantity(wind.getId()) >= 6 && g.getBuildingManager().getQuantity(coal.getId()) >= 1);

        // (a) the unit: a wind farm's average x its credit at the share with one more standing (PW3: WIND_PEAK_CREDIT, falling with the
        // variable rows' share of the energy), a coal plant's all, each at its own staffing.
        double shareWithOne = BuildAdvice.variableShare(g, Map.of(wind, 1L));
        double credit = PowerDispatch.WIND_PEAK_CREDIT * PowerDispatch.creditFall(shareWithOne);
        // ...in this small city six farms make several times its energy, so the credit is at its floor (PowerPlanCheck walks the line).
        assertTrue(String.format("fixture: seven Wind Farms make %.2f times the city's energy, past CREDIT_HALF: their credit is CREDIT_FLOOR of WIND_PEAK_CREDIT", shareWithOne),
                shareWithOne >= PowerDispatch.CREDIT_HALF && PowerDispatch.creditFall(shareWithOne) == PowerDispatch.CREDIT_FLOOR);
        double perWind = BuildAdvice.unit(g, power, wind) / wind.getProduction1();
        double perCoal = BuildAdvice.unit(g, power, coal) / coal.getProduction1();
        close("(a) a Wind Farm's power unit per kW of its average is its credit at that share (WIND_PEAK_CREDIT x creditFall()) of a Coal Power Plant's, staffing aside",
                perWind / perCoal, credit * staffWind / staffCoal, 1e-12);
        close("...and built() (the card sets it beside unit()) counts the same firm kW, fully staffed",
                BuildAdvice.built(g, power, wind) / wind.getProduction1(), credit, 1e-12);
        bits("...a Coal Power Plant's built() is its whole average", BuildAdvice.built(g, power, coal), coal.getProduction1());

        // (b) the figure: the peak hour's draw over the firm supply, off the handler's own figures.
        UtilitiesHandler u = g.getServicesManager().getUtilitiesHandler();
        Map<BuildingsTemplate, Long> none = new LinkedHashMap<>();
        long windStanding = g.getBuildingManager().getQuantity(wind.getId());
        double shareNow = BuildAdvice.variableShare(g, none);
        double firm = u.getProduction() - windStanding * wind.getProduction1() * staffWind
                * (1 - PowerDispatch.WIND_PEAK_CREDIT * PowerDispatch.creditFall(shareNow));
        double figure = BuildAdvice.figure(g, power, none);
        close("(b) power's figure is the draw x PLAN_PEAK_HOUR over the firm supply (the model's production less the wind's average beyond its credit, at its own posts' fill)",
                figure, u.getConsumption() * PowerDispatch.PLAN_PEAK_HOUR / firm, 1e-9);
        assertTrue("...which is more than the average's draw over its production, the wind standing counted at its average",
                figure > u.getConsumption() / u.getProduction());
        double[] sd = BuildAdvice.supplyDemand(g, power, none);
        close("...and supplyDemand() is the firm supply against the peak hour's draw", sd[0], firm, 1e-9);
        close("...the draw the peak hour's, losses in", sd[1], u.getConsumption() * PowerDispatch.PLAN_PEAK_HOUR, 1e-9);

        // (c) a shortfall of five wind farms' average, caused by homes added to the demand.
        Map<BuildingsTemplate, Long> short1 = new LinkedHashMap<>();
        short1.put(house, 1L);
        double s0 = BuildAdvice.shortfall(g, power, none, BuildAdvice.NOW);
        double perHouse = BuildAdvice.shortfall(g, power, short1, BuildAdvice.NOW) - s0;
        int homes = (int) Math.ceil((5 * wind.getProduction1() - s0) / perHouse);
        Map<BuildingsTemplate, Long> city = new LinkedHashMap<>();
        city.put(house, (long) Math.max(1, homes));
        double short0 = BuildAdvice.shortfall(g, power, city, BuildAdvice.NOW);
        assertTrue("fixture: the homes added leave power short of at least five Wind Farms' average", perHouse > 0 && short0 >= 5 * wind.getProduction1() * .999);
        int windFarms = (int) Math.ceil(short0 / wind.getProduction1());
        Map<BuildingsTemplate, Long> windOrder = new LinkedHashMap<>();
        windOrder.put(wind, (long) windFarms);
        double afterWind = BuildAdvice.shortfall(g, power, BuildAdvice.plus(city, windOrder), BuildAdvice.NOW);
        assertTrue(String.format("(c) %d Wind Farms whose average is the shortfall (%,.0f kW) do not clear it: %,.0f kW short still", windFarms, short0, afterWind),
                windFarms * wind.getProduction1() >= short0 && afterWind > 0);
        int plants = (int) Math.ceil(windFarms * wind.getProduction1() / coal.getProduction1());
        Map<BuildingsTemplate, Long> coalOrder = new LinkedHashMap<>();
        coalOrder.put(coal, (long) plants);
        double afterCoal = BuildAdvice.shortfall(g, power, BuildAdvice.plus(city, coalOrder), BuildAdvice.NOW);
        // ...one plant is more than the wind's average, so what each takes off is read per kW of its own average.
        double windPerKw = (short0 - afterWind) / (windFarms * wind.getProduction1());
        double coalPerKw = (short0 - afterCoal) / (plants * coal.getProduction1());
        assertTrue(String.format("...and %d Coal Power Plant(s), their average no less, take off more: %,.0f kW short against %,.0f, %.3f of an average kW against %.3f",
                plants, afterCoal, afterWind, coalPerKw, windPerKw),
                plants * coal.getProduction1() >= windFarms * wind.getProduction1() && afterCoal < afterWind && coalPerKw > windPerKw);
    }

    /** How many times its production the powered city draws before the Wind Farms are added (section 15): short on the average, so the wind is what clears it. */
    static final double SHORT_ON_THE_AVERAGE = 1.3;

    /**
     * 15. (PW1) The NEEDS YOU row for power was listed on the average (consumption over production, a wind farm at its
     * average): a city of Wind Farms was clear on it while its calm half-blocks were half served, and the Build screen's
     * cards, which the rows drive, never offered it power. It is listed on the pair the advice plans by now.
     */
    static void powerRowOnTheCalmPeak(Game fixture) {
        out.println("\n--- 15. the NEEDS YOU power row is read on the calm peak (PW1): wind farms that cover the average and not the peak are listed and advised ---");
        Game g = twin(fixture);
        BuildAdvice.Measure power = BuildAdvice.Measure.of(BuildAdvice.Kind.POWER);
        BuildingsTemplate wind = template(g, "Wind Farm"), coal = template(g, "Coal Power Plant");
        UtilitiesHandler u = g.getServicesManager().getUtilitiesHandler();
        Map<BuildingsTemplate, Long> none = new LinkedHashMap<>();
        builtAndRead(g, power, none);

        // The fixture, first the draw: the played city has power to spare (it draws a fortieth of its production), so homes are added until the draw is
        // 1.3 times the production - short on the average - and then Wind Farms, whose average is what the old row read.
        BuildingsTemplate house = template(g, "House");
        double c0 = u.getConsumption(), p0 = u.getProduction();
        builtAndRead(g, power, Map.of(house, 1L));
        double perHouse = u.getConsumption() - c0;
        int homes = perHouse > 0 ? (int) Math.ceil((SHORT_ON_THE_AVERAGE * p0 - c0) / perHouse) - 1 : 0;
        if (homes > 0) builtAndRead(g, power, Map.of(house, (long) homes));
        assertTrue(String.format("fixture: the homes (%d) put the draw over the production: %.3f of it", homes + 1, u.getConsumption() / u.getProduction()),
                perHouse > 0 && u.getConsumption() / u.getProduction() >= CityNeeds.NETWORK_RED);

        // ...Wind Farms until the average covers the draw (consumption over production under NETWORK_YELLOW), the first batch
        // sized on the average they add (an underestimate, the posts they open pulling the utilities' fill down), then one at a time.
        int windFarms = 0;
        double perFarm = wind.getProduction1() * u.getAverageUtilityFill();
        int batch = Math.max(0, (int) Math.floor((u.getConsumption() / CityNeeds.NETWORK_YELLOW - u.getProduction()) / perFarm) - 2);
        for (int guard = 0; guard < 600 && u.getConsumption() / u.getProduction() >= CityNeeds.NETWORK_YELLOW; guard++) {
            int n = windFarms == 0 && batch > 0 ? batch : 1;
            builtAndRead(g, power, Map.of(wind, (long) n));
            windFarms += n;
        }
        double average = u.getConsumption() / u.getProduction();
        double figure = BuildAdvice.figure(g, power, none);
        out.printf("      %d Wind Farms added: consumption over production %.3f, the advice's power figure %.3f%n", windFarms, average, figure);
        assertTrue("fixture: wind farms stand (" + g.getBuildingManager().getQuantity(wind.getId()) + ") and the AVERAGE covers the draw: consumption over production "
                + String.format("%.3f", average) + " under NETWORK_YELLOW", windFarms > 0 && average < CityNeeds.NETWORK_YELLOW);
        assertTrue("fixture: ...and the CALM PEAK does not: the advice's power figure " + String.format("%.3f", figure) + " is over NETWORK_YELLOW",
                figure > CityNeeds.NETWORK_YELLOW);

        // ASH1 finding 1: the homes' draw is carried by the founding grid's wires and no more, so here the WIRES serve the least of the peak,
        // and the row, the card and the order's measure read them, not the plants.
        BuildAdvice.Measure wires = BuildAdvice.Measure.of(BuildAdvice.Kind.GRID);
        double[] wd = BuildAdvice.supplyDemand(g, wires, none);
        double[] pd = BuildAdvice.supplyDemand(g, power, none);
        assertTrue(String.format("fixture: the wires serve less of the peak (%.1f%% of %.0f kW) than the plants (%.1f%%)",
                CityNeeds.servedShare(wd[0], wd[1]) * 100, wd[1], CityNeeds.servedShare(pd[0], pd[1]) * 100),
                CityNeeds.servedShare(wd[0], wd[1]) < CityNeeds.servedShare(pd[0], pd[1]));
        List<CityNeeds.Need> shortWires = CityNeeds.measure(g, CityNeeds.PLAIN);
        CityNeeds.Need wiresRow = powerRow(shortWires);
        assertTrue("(w) the POWER row reads the wires' pair and says so: \"" + (wiresRow == null ? null : wiresRow.reading()) + "\"",
                wiresRow != null && wiresRow.wires() && wiresRow.a() == wd[0] && wiresRow.b() == wd[1] && wiresRow.reading().equals(
                        CityNeeds.servedPct(CityNeeds.servedShare(wd[0], wd[1])) + " " + CityNeeds.SERVED + CityNeeds.AT_THE_PEAK_HOUR + CityNeeds.BY_THE_WIRES));
        assertTrue("...red, and NEEDS YOU's: the wires shed load (level " + (wiresRow == null ? -1 : wiresRow.level()) + ")",
                wiresRow != null && wiresRow.level() == 2 && wiresRow.verdictLevel() == 2 && CityNeeds.biting(shortWires).contains(wiresRow));
        assertTrue("...and its advice is measured on the grid's units (BuildAdvice.measureOf())",
                wiresRow != null && BuildAdvice.measureOf(wiresRow).kind() == BuildAdvice.Kind.GRID);
        BuildAdvice.Suggestion wiresCard = null;
        for (BuildAdvice.Suggestion s : BuildAdvice.suggest(g, shortWires)) if (s.measure().kind() == BuildAdvice.Kind.GRID) wiresCard = s;
        assertTrue("...the Build screen offers a grid unit: " + (wiresCard == null ? "none" : wiresCard.count() + " x " + wiresCard.template().getName()),
                wiresCard != null && Substations.isSubstation(wiresCard.template()) && wiresCard.count() >= 1);

        // The rest of the section is the plants' (PW1): carry twice the peak, so that the wires are not what the row reads.
        BuildingsTemplate substation = template(g, "Substation");
        long units = (long) Math.ceil((2 * wd[1] - wd[0]) / Substations.unitKw(substation)) + 1;
        builtAndRead(g, wires, Map.of(substation, units));
        double[] carried = BuildAdvice.supplyDemand(g, wires, none);
        assertTrue(String.format("fixture: %d Substations carry %.0f kW against %.0f kW", units, carried[0], carried[1]), carried[0] >= 2 * carried[1]);

        // (a) the row: listed, on the advice's own pair, in the calm peak's words.
        List<CityNeeds.Need> all = CityNeeds.measure(g, CityNeeds.PLAIN);
        CityNeeds.Need row = powerRow(all);
        double[] sd = BuildAdvice.supplyDemand(g, power, none);
        assertTrue("(a) NEEDS YOU lists the POWER row, though the average is clear", row != null && CityNeeds.biting(all).contains(row));
        assertTrue("...on the firm supply against the peak's draw (supplyDemand()), not production against consumption",
                row != null && row.a() == sd[0] && row.b() == sd[1] && row.a() < u.getProduction());
        assertTrue("...read as served at the calm peak: \"" + (row == null ? null : row.reading()) + "\"",
                row != null && row.reading().equals(CityNeeds.servedPct(CityNeeds.servedShare(sd[0], sd[1])) + " " + CityNeeds.SERVED + CityNeeds.AT_THE_PEAK_HOUR));

        // (b) the card: the Build screen offers power (the cards are driven by the rows).
        BuildAdvice.Suggestion card = powerCard(BuildAdvice.suggest(g, all));
        assertTrue("(b) the advice offers a power card: " + (card == null ? "none" : card.count() + " x " + card.template().getName()),
                card != null && card.template().getCategory() == BuildingType.ELECTRICITY && card.count() >= 1);

        // (c) the Coal Power Plants that clear the figure: neither the row nor the card.
        int plants = 0;
        for (int guard = 0; guard < 200 && BuildAdvice.figure(g, power, none) >= CityNeeds.NETWORK_YELLOW; guard++) {
            builtAndRead(g, power, Map.of(coal, 1L));
            plants++;
        }
        double clear = BuildAdvice.figure(g, power, none);
        out.printf("      %d Coal Power Plants added: the advice's power figure %.3f%n", plants, clear);
        assertTrue("fixture: the Coal Power Plants (" + plants + ") bring the figure under NETWORK_YELLOW: " + String.format("%.3f", clear),
                plants > 0 && clear < CityNeeds.NETWORK_YELLOW);
        all = CityNeeds.measure(g, CityNeeds.PLAIN);
        row = powerRow(all);
        assertTrue("(c) with the figure clear the POWER row is not listed" + (row == null ? "" : " (" + row.reading() + ")"),
                row == null || !CityNeeds.biting(all).contains(row));
        assertTrue("...and the advice offers no power card", powerCard(BuildAdvice.suggest(g, all)) == null);

        // ASH1 findings 1 and 8, "on the way": a twin whose wires are what the row reads counts the grid's units on site and not a plant, and reads the
        // site's pace in this month's plan (Game.onSitePaceMonths()), small sites among it, not the rule's wait.
        Game on = twin(fixture);
        BuildingManager onSites = on.getBuildingManager();
        BuildingsTemplate unit = template(on, "Distribution Substation");
        // This city's repairs take all its builders' month (maintenance over the crews' output), so depots stand until the sites have a share to advance on.
        BuildingsTemplate depot = template(on, "Construction Depot");
        for (int guard = 0; guard < 40 && on.getBuildingOutput() < 1000; guard++) onSites.addStack(depot, 25, true);
        assertTrue("fixture: the twin's POWER row reads the wires and the builders have an output",
                powerRow(CityNeeds.measure(on, CityNeeds.PLAIN)) != null && powerRow(CityNeeds.measure(on, CityNeeds.PLAIN)).wires() && on.getBuildingOutput() > 0);
        onSites.addStack(template(on, "Coal Power Plant"), 1, false);
        assertTrue("(d) a plant on site does not answer the wires: nothing on the way on the POWER row",
                powerRow(CityNeeds.measure(on, CityNeeds.PLAIN)).onSite() == 0);
        onSites.addStack(unit, 3, false);
        int smalls = 0;
        for (BuildingsTemplate t : onSites.getTemplates()) {
            if (smalls >= 30) break;
            if (t.getCategory() != BuildingType.ELECTRICITY && t.getConstructionPoints() > 0 && t.getConstructionPoints() < unit.getConstructionPoints()
                    && (onSites.getStack(t) == null || onSites.getStack(t).getUnderConstruction() == 0)) {
                onSites.addStack(t, 1, false);
                smalls++;
            }
        }
        CityNeeds.Need onRow = powerRow(CityNeeds.measure(on, CityNeeds.PLAIN));
        BuildingManager.Plan month = on.sitesPlan();
        String key = ConstructionControl.keyOf(unit);
        double pace = onSites.getStack(unit).owedPoints() / month.workOf(key);
        out.printf("      %d small sites beside 3 %s: the plan gives it %.0f of %.0f points owed a month, %.2f months; the rule's wait reads %.2f%n",
                smalls, unit.getName(), month.workOf(key), onSites.getStack(unit).owedPoints(), pace, on.onSiteMonths(unit));
        assertTrue("(e) the grid's units on site are the row's on the way: 3, at the pace the month's plan gives them (" + onRow.onSite() + " at " + onRow.onSiteMonths() + ")",
                smalls > 0 && onRow.onSite() == 3 && month.workOf(key) > 0 && Math.abs(on.onSitePaceMonths(unit, month) - pace) <= 1e-9 * pace
                && Math.abs(onRow.onSiteMonths() - pace) <= 1e-9 * pace);
    }

    /** The NEEDS YOU POWER row of a measure, or null when the city draws nothing. */
    static CityNeeds.Need powerRow(List<CityNeeds.Need> all) {
        for (CityNeeds.Need n : all) if (n.kind() == CityNeeds.Kind.POWER) return n;
        return null;
    }

    /** The card among the suggestions that is for power, or null. */
    static BuildAdvice.Suggestion powerCard(List<BuildAdvice.Suggestion> advice) {
        for (BuildAdvice.Suggestion s : advice) if (s.measure().kind() == BuildAdvice.Kind.POWER) return s;
        return null;
    }

    /** Begins the city's Ports month and tells it `tonnes` of iron ore (dry bulk) crossed the boundary inbound, none by sea. */
    static void causeDryBulk(Game g, double tonnes) {
        g.getPorts().beginMonth();
        g.getPorts().tally(Good.IRON, tonnes, 0, 0);
    }

    /* ============================ 16. WARRANTED() READ ONCE IN A SEARCH (AP7) ============================ */

    /**
     * The fixture town of section 16, saved to slot 10 of its scratch folder: the city every writer's own city is loaded from (cityOf()),
     * with what it stands on - the measure, the schools' and the clinics' names, its clinics and the doctor vacancies they leave.
     */
    private record Town(Path root, Game game, BuildAdvice.Measure measure, String schoolName, String clinicName, long clinics, double demand) { }

    /**
     * AP7: BuildAdvice.Warrant reads warranted() at its first ask and holds it for one search or valuation, never between calls. Here the
     * city is a town of four hundred Community Health Centres with no medical school, so the doctors' vacancies are the demand for one,
     * and each writer of the answer moves it across the first-work threshold (BuildAdvice.FIRST_WORK_SHARE of the smallest school): the
     * people, a build, a demolition, a template off the menu, a research step, a load. Before each the three readings (the card, the count,
     * the valuation) are made once held (warm); after it they are made held and made bare (every ask read afresh, the original behaviour),
     * and must be the same to the bit, the held answers having also been read afresh and compared, each block
     * under a probe of its own on its city (BuildAdvice.WarrantProbe, REV-AP7).
     * EACH WRITER RUNS ON A CITY OF ITS OWN (cityOf()): the town saved once and loaded into a Game made for the block, its set-up made
     * before the warm reading, so the warm reading is that city's first held reading of the measure. An answer kept past one search, for a
     * city's whole life, would be the warm reading's, and no writer's block could flip back to it unseen.
     * The research step is the power measure's, not the school's: in a city founded the default way research gates no building but a power
     * plant's (Game's templateKnown), so no finding can move a school's answer there.
     */
    static void warrantHeld(Path root) {
        out.println("\n--- 16. warranted() read once in a search (AP7): after each writer the held answer is the bare reading, to the bit ---");
        ChildcareCheck.quiet = quiet;
        // Four copies with the doors their posts need (RES3: a door holds one household, so 900 Houses a copy leave the builders' posts
        // unstaffed after the repairs, as EssentialWorksCheck.professionalDemand's four copies found).
        Game g = ChildcareCheck.town(root, "warrant-held", 4, EssentialWorksCheck.PROFESSIONAL_TOWN_HOUSES);
        EducationType type = EducationType.MEDICAL;
        BuildAdvice.Measure m = BuildAdvice.Measure.school(type);
        String schoolName = "Medical School", clinicName = "Community Health Centre";
        BuildingManager bm = g.getBuildingManager();
        for (BuildingsTemplate t : bm.getTemplates()) if (t.getTeaches() == type) {
            long n = bm.getQuantity(t.getId());
            if (n > 0) quietly(() -> bm.retire(t, n));
        }
        g.setCashForTest(1e12);
        BuildingsTemplate clinic = bm.getTemplateByName(clinicName);
        quietly(() -> g.buildStack(clinic, 400, true));
        PopulationManager pm = g.getPopulationManager();
        pm.restoreLicensed(new double[JobType.values().length]);
        pm.setStudying(new double[WageBand.values().length]);
        int band = type.requires().ordinal();
        double[] ample = new double[WageBand.values().length];
        ample[band] = pm.getWorkforce() * .9;
        pm.restoreSkilledHeads(ample);
        long clinics = bm.getQuantity(clinic.getId());
        double demand = BuildAdvice.supplyDemand(g, m, Map.of())[1], least = leastServing(g, m);
        double first = BuildAdvice.FIRST_WORK_SHARE * least;
        double willing = g.getEducation().willingShare(type, g.getLabourMarket()) * Education.ENROLMENT_RATE * type.months();
        assertTrue(String.format("fixture: %,d clinics leave doctor vacancies of %.1f, over the first work %.1f of one %s of %.1f seats, and eligible graduates will study",
                clinics, demand, first, schoolName, least), willing > 0 && demand > first * 1.1 && demand > 2 * least && BuildAdvice.warranted(g, m));
        boolean[] saved = {false};
        assertTrue("fixture: the city saves under its scratch folder (" + g.getGameFiles().savesDirectory() + "), never the player's", underScratch(root, g));
        quietly(() -> { g.awaitSaves(); saved[0] = g.saveGame(10, "warrant-held").whole(); });
        assertTrue("fixture: the town is saved to slot 10 of it, the base of every writer's city", saved[0]);
        Town town = new Town(root, g, m, schoolName, clinicName, clinics, demand);
        // The set-ups, from the demand each clinic makes: fewer clinics than the first work needs, and enough more to cross it.
        double per = demand / clinics;
        long fewer = (long) Math.floor(first * .8 / per), more = (long) Math.ceil(first * .4 / per);
        // 1. THE PEOPLE: the doctors the city has, restored from under the first work to over it.
        {
            Game h = cityOf(town, "the people");
            double ready = h.getEducation().willingShare(type, h.getLabourMarket()) * Education.ENROLMENT_RATE * type.months();
            double[] heads = new double[WageBand.values().length];
            heads[band] = first * .9 / ready;
            h.getPopulationManager().restoreSkilledHeads(heads);
            warrantWriter("the people (skilled heads restored across the threshold)", h, m, schoolName, () -> {
                double[] over = new double[WageBand.values().length];
                over[band] = first * 1.1 / ready;
                h.getPopulationManager().restoreSkilledHeads(over);
            });
        }
        // 2. A BUILD: clinics fewer than the first work needs, then enough more finished to cross it.
        {
            Game h = cityOf(town, "a build");
            BuildingsTemplate c = h.getBuildingManager().getTemplateByName(clinicName);
            quietly(() -> h.getBuildingManager().retire(c, clinics - fewer));
            warrantWriter("a build (" + more + " more Community Health Centres finished)", h, m, schoolName,
                    () -> h.buildStack(c, more, true));
        }
        // 3. A DEMOLITION: a city of the clinics that cross it (warranted), and the same clinics taken back.
        {
            Game h = cityOf(town, "a demolition");
            BuildingsTemplate c = h.getBuildingManager().getTemplateByName(clinicName);
            quietly(() -> h.getBuildingManager().retire(c, clinics - fewer - more));
            warrantWriter("a demolition (" + more + " Community Health Centres retired)", h, m, schoolName,
                    () -> h.getBuildingManager().retire(c, more));
        }
        // 4. A TEMPLATE: the only school taken off the menu by its last year, so no school is left to be the first work's measure.
        {
            Game h = cityOf(town, "a template");
            BuildingsTemplate c = h.getBuildingManager().getTemplateByName(clinicName);
            quietly(() -> h.getBuildingManager().retire(c, clinics - fewer));
            BuildingsTemplate school = h.getBuildingManager().getTemplateByName(schoolName);
            int wasUntil = school.getUntil(), past = CityCalendar.yearOf(h.getMonth()) - 1;
            try {
                warrantWriter("a template (the " + schoolName + " off the menu from " + (past + 1) + ")", h, m, schoolName,
                        () -> school.setUntil(past));
            } finally {
                school.setUntil(wasUntil);
            }
            assertTrue("...and the template is back on the menu, as the fixture had it", school.getUntil() == wasUntil
                    && h.getBuildingManager().isTemplateKnown(school) && !BuildAdvice.warranted(h, m));
        }
        warrantResearch(town);
        warrantLoad(town, fewer, more);
        warrantCounts(town);
    }

    /**
     * A city for one writer: the fixture town's save (slot 10) loaded into a Game made for it, so that the first held reading of the measure
     * made in it is the block's warm one. Its set-up, made before that reading, is the block's.
     */
    static Game cityOf(Town town, String what) {
        Game h = new Game(town.game().getGameFiles());
        quietly(() -> h.loadGameSave(10));
        long clinics = h.getBuildingManager().getQuantity(h.getBuildingManager().getTemplateByName(town.clinicName()).getId());
        double demand = BuildAdvice.supplyDemand(h, town.measure(), Map.of())[1];
        assertTrue(String.format("fixture: %s has a city of its own, the town's save loaded (%s): %,d clinics, doctor vacancies of %.1f, warranted",
                what, h.getLoadFailure() == null ? "no failure" : h.getLoadFailure(), clinics, demand),
                h.getLoadFailure() == null && clinics == town.clinics() && Math.abs(demand - town.demand()) <= 1e-9 * town.demand()
                        && BuildAdvice.warranted(h, town.measure()));
        // ...with the town's own licensed and studying, none (a save keeps neither as the fixture set them), and cash to build with.
        h.getPopulationManager().restoreLicensed(new double[JobType.values().length]);
        h.getPopulationManager().setStudying(new double[WageBand.values().length]);
        h.setCashForTest(1e12);
        return h;
    }

    /** Whether the city's saves are under the harness's own scratch root (never the player's folder). */
    static boolean underScratch(Path root, Game g) {
        return g.getGameFiles().savesDirectory().toAbsolutePath().normalize().startsWith(root.toAbsolutePath().normalize());
    }

    /**
     * 5. A RESEARCH STEP, on the power measure (see warrantHeld()), in a city of its own: the Small Steam Station, the least plant, is given
     * a research gate for a code the catalogue brings after this month, so it is off the menu and the least plant left is the Hydro
     * Station's; the city's draw is set between the first work of each; the city's own finding of the code brings the plant back
     * (Research.knownFrom takes the earlier month), the threshold falls under the draw, and power is warranted.
     */
    static void warrantResearch(Town town) {
        Game g = cityOf(town, "a research step");
        BuildAdvice.Measure power = BuildAdvice.Measure.of(BuildAdvice.Kind.POWER);
        BuildingManager bm = g.getBuildingManager();
        BuildingsTemplate steam = bm.getTemplateByName("Small Steam Station");
        UtilitiesHandler u = g.getServicesManager().getUtilitiesHandler();
        Research research = g.getResearch();
        String wasSince = steam.getSinceText();
        int wasYear = steam.getSince();
        double wasWatts = u.getConsumption();
        Map<String, Double> grants = research.grantsForSave();
        Map<String, Integer> was = new java.util.HashMap<>(research.foundHere());
        String code = null;
        for (ResearchCatalog.Entry e : ResearchCatalog.get().entries()) {
            if (ResearchCatalog.knownFrom(e.code()) <= g.getMonth() || research.foundHere(e.code())) continue;
            boolean used = false;
            for (BuildingsTemplate t : bm.getTemplates()) used |= e.code().equals(t.getSinceText());
            if (!used) { code = e.code(); break; }
        }
        assertTrue("fixture: the catalogue has a code no building waits on that it brings after month " + g.getMonth() + " (" + code + ")", code != null);
        if (code == null) return;
        String gate = code;
        try {
            steam.setSince(gate);
            double without = leastServing(g, power), with = Math.min(without, BuildAdvice.built(g, power, steam));
            // The draw: the plan's demand is linear in the city's watts, so two readings give what a watt makes and what none does.
            u.setWattsConsumption(0);
            double idle = BuildAdvice.supplyDemand(g, power, Map.of())[1];
            u.setWattsConsumption(1);
            double perWatt = BuildAdvice.supplyDemand(g, power, Map.of())[1] - idle;
            double want = BuildAdvice.FIRST_WORK_SHARE * Math.sqrt(with * without);
            u.setWattsConsumption(Math.max(0, (want - idle) / perWatt));
            assertTrue(String.format("fixture: the %s gated by %s is off the menu, the least plant left is %.1f and with it %.1f", steam.getName(), gate,
                    without, with), !bm.isTemplateKnown(steam) && with < without && with > 0);
            Map<String, Integer> found = new java.util.HashMap<>(was);
            found.put(gate, g.getMonth());
            warrantWriter("a research step (the city finds " + gate + ", which the " + steam.getName() + " waited on)", g, power, steam.getName(),
                    () -> research.restore(grants, Map.of(), Map.of(), found));
        } finally {
            steam.setSince(wasSince);
            research.restore(grants, Map.of(), Map.of(), was);
            u.setWattsConsumption(wasWatts);
        }
        assertTrue("...and the plant's gate, the city's findings and its draw are as the fixture had them",
                steam.getSinceText().equals(wasSince) && steam.getSince() == wasYear && research.foundHere().equals(was)
                        && u.getConsumption() == wasWatts && bm.isTemplateKnown(steam));
    }

    /**
     * 6. A LOAD, in a city of its own: the city on the clinics under the first work saved to slot 0 (slot 10 is the town's, which the
     * blocks after it load), more finished, warm there, and the save loaded back (its scratch folder, never the player's).
     */
    static void warrantLoad(Town town, long fewer, long more) {
        Game h = cityOf(town, "a load");
        BuildAdvice.Measure m = town.measure();
        BuildingManager bm = h.getBuildingManager();
        BuildingsTemplate clinic = bm.getTemplateByName(town.clinicName());
        quietly(() -> bm.retire(clinic, town.clinics() - fewer));
        boolean was = BuildAdvice.warranted(h, m);
        boolean[] saved = {false};
        assertTrue("fixture: this city saves under its scratch folder (" + h.getGameFiles().savesDirectory() + "), never the player's", underScratch(town.root(), h));
        quietly(() -> { h.awaitSaves(); saved[0] = h.saveGame(0, "warrant-held").whole(); });
        quietly(() -> h.buildStack(clinic, more, true));
        assertTrue("fixture: the " + fewer + " clinics are saved to slot 0, and " + more + " more moved warranted() from " + was + " to "
                + BuildAdvice.warranted(h, m), saved[0] && !was && BuildAdvice.warranted(h, m));
        warrantWriter("a load (the save of " + fewer + " clinics loaded back over " + (fewer + more) + ")", h, m, town.schoolName(),
                () -> h.loadGameSave(0));
        assertTrue("...and the load put back the " + fewer + " clinics", h.getBuildingManager().getQuantity(
                h.getBuildingManager().getTemplateByName(town.clinicName()).getId()) == fewer && BuildAdvice.warranted(h, m) == was);
    }

    /**
     * The counts, and the run, in a city of its own, under its own probe (BuildAdvice.WarrantProbe). One count() search asks the held
     * warrant many times and reads it once; one valuation reads it once as well (its own relief warrant, its count()s handed it); the
     * probe is its city's and its thread's alone; and three passes of the automatic builder with every held answer also read afresh never
     * differ.
     */
    static void warrantCounts(Town town) {
        Game g = cityOf(town, "the counts and the run");
        BuildAdvice.Measure m = town.measure();
        BuildingManager bm = g.getBuildingManager();
        BuildingsTemplate school = bm.getTemplateByName(town.schoolName());
        double demand = BuildAdvice.supplyDemand(g, m, Map.of())[1], seats = BuildAdvice.built(g, m, school);
        assertTrue(String.format("fixture: the city is on its %,d clinics, warranted, with doctor vacancies of %.1f, over two schools of %.1f seats",
                bm.getQuantity(bm.getTemplateByName(town.clinicName()).getId()), demand, seats), BuildAdvice.warranted(g, m) && demand > 2 * seats);
        try (BuildAdvice.WarrantProbe p = BuildAdvice.probe(g)) {
            long[] n = BuildAdvice.count(g, m, Map.of(), Map.of(school, 1L), g.getAutoBuilder().target(), BuildAdvice.MOST, true);
            assertTrue(String.format("one count() search of %,d schools asks its warrant %,d times and reads warranted() %d time",
                    n[0], p.asked, p.read), n[0] > 1 && p.asked > 1 && p.read == 1);
            Map<BuildingsTemplate, Long> site = g.getAutoBuilder().pendingCapacity(g, m);
            long asked = p.asked, read = p.read;
            WorksValue.Value value = WorksValue.of(g, m, site, school, n[0], g.getLandManager().getAvailableSqFt(), g.getCash());
            assertTrue(String.format("one valuation of %,d schools asks its warrant %,d times and reads warranted() %d time (used %.1f)",
                    n[0], p.asked - asked, p.read - read, value.used()), p.asked - asked >= 1 && p.read - read == 1);
            // REV-AP7: the probe is this city's on this thread. Comparing, it counts nothing of the town's own city read on this thread;
            // set to read every ask afresh, it reaches nothing of this city read on another thread, which holds its answer there.
            p.checked = true;
            long mine = p.asked + p.read + p.compared;
            Game other = town.game();
            BuildAdvice.count(other, m, Map.of(), Map.of(other.getBuildingManager().getTemplateByName(town.schoolName()), 1L),
                    other.getAutoBuilder().target(), BuildAdvice.MOST, true);
            long otherCity = p.asked + p.read + p.compared - mine;
            p.bare = true;
            long[] theirs = {-1, -1};
            Thread elsewhere = new Thread(() -> {
                try (BuildAdvice.WarrantProbe q = BuildAdvice.probe(g)) {
                    BuildAdvice.count(g, m, Map.of(), Map.of(school, 1L), g.getAutoBuilder().target(), BuildAdvice.MOST, true);
                    theirs[0] = q.asked;
                    theirs[1] = q.read;
                }
            }, "warrant-probe-elsewhere");
            elsewhere.start();
            try {
                elsewhere.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            long otherThread = p.asked + p.read + p.compared - mine - otherCity;
            p.bare = false;
            assertTrue(String.format("a probe is its city's and its thread's: another city read here counts %d on it; this city read on another"
                    + " thread, with this probe set bare, held its answer there (%,d asks, %d reading) and counts %d here", otherCity, theirs[0],
                    theirs[1], otherThread), otherCity == 0 && otherThread == 0 && theirs[0] > 1 && theirs[1] == 1);
            AutoBuilder ab = g.getAutoBuilder();
            ab.setOn(true, null);
            long compared = p.compared, differed = p.differed;
            for (int pass = 0; pass < 3; pass++) quietly(() -> ab.pass(g));
            assertTrue(String.format("three passes of the automatic builder compared %,d held answers afresh and %,d differed",
                    p.compared - compared, p.differed - differed), p.compared - compared > 0 && p.differed - differed == 0);
            ab.setOn(false, null);
        }
    }

    /**
     * One writer, under a probe of its own on its city: the readings made warm before it, the writer, the fixture's premise (it moved the
     * bare warranted() across the threshold), and after it the readings held and bare, which must be the same to the bit, the held answers
     * read afresh and compared and none different. The plant is fetched by name after the writer, a load having built the city's templates
     * again; a load reads into the same Game, so the probe stays its city's.
     */
    static void warrantWriter(String what, Game g, BuildAdvice.Measure m, String plantName, Runnable writer) {
        try (BuildAdvice.WarrantProbe p = BuildAdvice.probe(g)) {
            boolean before = BuildAdvice.warranted(g, m);
            double demandBefore = BuildAdvice.supplyDemand(g, m, Map.of())[1], firstBefore = BuildAdvice.FIRST_WORK_SHARE * leastServing(g, m);
            readings(p, g, m, g.getBuildingManager().getTemplateByName(plantName), false);
            quietly(writer);
            boolean after = BuildAdvice.warranted(g, m);
            double demandAfter = BuildAdvice.supplyDemand(g, m, Map.of())[1], firstAfter = BuildAdvice.FIRST_WORK_SHARE * leastServing(g, m);
            assertTrue(String.format("fixture: %s moves warranted() %s -> %s (demand %.1f against the first work %.1f, then %.1f against %.1f)",
                    what, before, after, demandBefore, firstBefore, demandAfter, firstAfter), before != after);
            BuildingsTemplate plant = g.getBuildingManager().getTemplateByName(plantName);
            long compared = p.compared, differed = p.differed;
            List<Long> held = readings(p, g, m, plant, false);
            long comparedNow = p.compared - compared, differedNow = p.differed - differed;
            List<Long> bare = readings(p, g, m, plant, true);
            boolean same = held.equals(bare);
            if (!same) {
                int i = 0;
                while (i < Math.min(held.size(), bare.size()) && held.get(i).equals(bare.get(i))) i++;
                out.printf("      the first difference is figure %d of %d held and %d bare%n", i, held.size(), bare.size());
            }
            assertTrue(what + ": the held reading is the bare one, to the bit (" + held.size() + " figures)", same);
            assertTrue(String.format("%s: the held answer was read afresh %,d times and differed %,d", what, comparedNow, differedNow),
                    comparedNow > 0 && differedNow == 0);
        }
    }

    /**
     * The three readings a held warranted() reaches: the Build card the automatic builder reads (one marker for none, else the template, the
     * count and every figure of the card), the count of the plant that keeps the measure maintained, and the maintained-service valuation of
     * one of it at the pending site. `bare` sets the city's probe to read every ask afresh (the original behaviour); otherwise every held
     * answer is also read afresh and compared.
     */
    static List<Long> readings(BuildAdvice.WarrantProbe p, Game g, BuildAdvice.Measure m, BuildingsTemplate plant, boolean bare) {
        p.bare = bare;
        p.checked = !bare;
        double cash = g.getCash(), land = g.getLandManager().getAvailableSqFt();
        List<Long> r = new ArrayList<>();
        BuildAdvice.Suggestion card = BuildAdvice.suggestFor(g, null, m, cash, land, g.getAutoBuilder().getSlack(), Set.of(), false, true);
        if (card == null) r.add(Long.MIN_VALUE);
        else {
            r.add((long) card.template().getId());
            r.add(card.count());
            figures(r, card);
        }
        long[] n = BuildAdvice.count(g, m, Map.of(), Map.of(plant, 1L), g.getAutoBuilder().target(), BuildAdvice.MOST, true);
        r.add(n[0]);
        r.add(n[1]);
        figures(r, WorksValue.of(g, m, g.getAutoBuilder().pendingCapacity(g, m), plant, 1, land, cash));
        return r;
    }

    /** Every number a record holds, doubles as their raw bits, the records inside it too. */
    static void figures(List<Long> into, Record record) {
        for (java.lang.reflect.RecordComponent c : record.getClass().getRecordComponents()) {
            try {
                c.getAccessor().setAccessible(true);
                Object v = c.getAccessor().invoke(record);
                if (v instanceof Double d) into.add(Double.doubleToRawLongBits(d));
                else if (v instanceof Long l) into.add(l);
                else if (v instanceof Integer i) into.add((long) i);
                else if (v instanceof Boolean b) into.add(b ? 1L : 0L);
                else if (v instanceof Record inside) figures(into, inside);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException(e);
            }
        }
    }

    /** The smallest unit any known template of the measure builds (BuildAdvice.warranted()'s own reading), infinite when none. */
    static double leastServing(Game g, BuildAdvice.Measure m) {
        double least = Double.POSITIVE_INFINITY;
        for (BuildingsTemplate t : g.getBuildingManager().getKnownTemplates()) {
            if (!m.serves(t)) continue;
            double unit = BuildAdvice.built(g, m, t);
            if (unit > 0) least = Math.min(least, unit);
        }
        return least;
    }

    /** What the advice offers for a port measure, cash and land to spare. */
    static BuildAdvice.Suggestion ask(Game g, BuildAdvice.Measure m) {
        return BuildAdvice.suggestFor(g, null, m, g.getCash(), g.getLandManager().getAvailableSqFt());
    }

    /* ================= 17. THE QUOTE'S TERMS ABROAD, READ ONCE (AP8) ================= */

    /**
     * Game.quoteBuild() reads an order's terms abroad once since AP8, for its
     * multiple and its work abroad, where it read them once inside
     * orderPriceMultiplier() and once again: the same answer only if a reading
     * changes nothing the next one reads. In a town of its own, every reading
     * read twice with the same arguments, and the multiple struck on one
     * reading against the six-argument multiple as the quote struck it. The
     * queue ahead is counted in months of the builders' sites, so the town
     * must have them staffed: ChildcareCheck's town adds depots until it does
     * (RES3: a door holds one household, and the short city's 900 Houses no
     * longer staff its builders' sites).
     */
    static void abroadReadOnce(Path root) {
        out.println("\n--- 17. the build quote's terms abroad read once: the multiple and the work abroad from one reading (AP8) ---");
        ChildcareCheck.quiet = quiet;
        Game g = ChildcareCheck.town(root, "abroad-once");
        BuildingManager bm = g.getBuildingManager();
        BuildingManager.ForeignTerms now = bm.foreignTerms();
        assertTrue("fixture: the town trades abroad, its builders' sites staffed (" + (now == null ? "no terms" : String.format(Locale.ROOT,
                "%.1f points a month at the sites", now.sites())) + "), so an order has terms abroad", now != null && now.sites() > 0);
        if (now == null) return;
        int read = 0, alike = 0, dearer = 0, abroad = 0;
        HashSet<Long> multiples = new HashSet<>();
        for (String name : new String[] { "House", "Convenience Store", "Coal Power Plant", "Water Treatment Plant" }) {
            BuildingsTemplate t = bm.getTemplateByName(name);
            double each = t.getConstructionPoints();
            for (long n : new long[] { 1, 7, 600 }) {
                for (double monthsAhead : new double[] { 0, 6, 60 }) {
                    double ahead = monthsAhead * now.sites();
                    for (double away : new double[] { 0, ahead / 2 }) {
                        Map<BuildingsTemplate, Double> site = away > 0 ? Map.of(t, 3 * each) : Map.of();
                        BuildingManager.OrderAbroad first = bm.abroadOfOrder(ahead, away, each, n, t, site);
                        BuildingManager.OrderAbroad second = bm.abroadOfOrder(ahead, away, each, n, t, site);
                        double once = bm.orderPriceMultiplier(first, n);
                        double asQuoted = bm.orderPriceMultiplier(ahead, away, each, n, t, site);
                        read++;
                        if (first != null && first.equals(second)
                                && Double.doubleToRawLongBits(once) == Double.doubleToRawLongBits(asQuoted)) alike++;
                        if (once > 1) dearer++;
                        multiples.add(Double.doubleToRawLongBits(once));
                        if (first != null && first.buildings() > 0) abroad++;
                    }
                }
            }
        }
        assertTrue("fixture: the queue ahead moves the multiple, some orders past the threshold and some not (" + multiples.size()
                + " multiples, " + dearer + " of " + read + " orders dearer), "
                + abroad + " with buildings handed abroad", dearer > 0 && dearer < read && multiples.size() > 1 && abroad > 0);
        assertTrue("every reading read again the same to the bit, and its multiple the quote's to the bit: " + alike + " of " + read,
                alike == read && read == 72);
    }
}
