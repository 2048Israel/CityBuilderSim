package ham.citybuildersim;

import ham.citybuildersim.ui.BuildingLook;
import ham.citybuildersim.ui.Icons;
import ham.citybuildersim.ui.Palette;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * The migration's safety net: buildings.json must produce exactly the templates
 * the hardcoded definitions did.
 *
 * Run against the real Gson, not a stub, because the whole risk of moving data
 * out of code is that the two quietly disagree - a field that silently reads
 * zero, an id that lands on the wrong building, a job tier that never loads.
 * Field-by-field equality against the built-ins is the only check that catches
 * that.
 *
 * Since UX6 it holds the catalogue's look as well (look()): a building added to
 * the file is a building a screen draws, so its icon and its colour are read
 * here, beside its numbers.
 */
public class BuildingDataCheck {

    static int fails = 0;

    static void check(String label, double actual, double expected) {
        boolean ok = Math.abs(actual - expected) < 1e-9;
        if (!ok) fails++;
        if (!ok) {
            System.out.printf("  FAIL %-40s %12.3f != %12.3f%n", label, actual, expected);
        }
    }

    /** The building with this id in a list of templates, or null. */
    static BuildingsTemplate byId(List<BuildingsTemplate> data, int id) {
        for (BuildingsTemplate t : data) if (t.getId() == id) return t;
        return null;
    }

    static void assertTrue(String label, boolean ok) {
        if (!ok) fails++;
        System.out.printf("%-56s %s%n", label, ok ? "OK" : "FAIL");
    }

    /** Two money figures built differently (a sum of a price and a price times units, against the study's product) are the same to a billionth: floating point only. */
    static boolean near(double a, double b) {
        return Math.abs(a - b) <= 1e-9 * Math.max(Math.abs(a), Math.abs(b));
    }

    /** A building's cash in the thousands of today's prices, as the data file writes it: the pinned figures below are the study's (EP1: priced at the founding's level, times PriceLevel.FACTOR). */
    static double todays(double atFounding) {
        return atFounding / PriceLevel.FACTOR;
    }

    /** Basic crew totals by recipe, and per-building crew deltas at full and half absence, from dceca0dc5. */
    private static final String HISTORICAL_CREWS = """
            2 PB2=1/1 B5=0/0
            3 electric-drive=0/0
            5 PB2=4/2 B5=2/0
            7 electric-drive=0/0
            8 electric-drive=0/0
            9 PE6=0/0 PE16=0/0
            10 PE5=0/0
            11 E9=5/2
            12 E9=15/7 E18=0/0
            14 shovel=57 hand-loaded=95
            40 B1=3/2 B3=5/2
            46 B1=12/6 B10=36/18
            47 B1=30/15
            49 PE2=496/248 PE22=186/93
            50 PE2=571/286 PE22=214/107 B7=8/4
            51 PE2=976/488 PE22=366/183
            52 tractor=3 horses=3 PE18=4/2 PE20=0/0 E10=0/0 E21=0/0
            53 tractor=4 horses=4 PE17=5/2 binder=14/7 PE20=0/0 E10=0/0 E21=0/0
            55 tractor=12 horses=12 PE18=18/9
            57 PE10=0/0
            62 PE21=0/0
            63 PE21=0/0
            64 PE21=0/0
            65 PE22=165/83 PE13=706/353 E8=200/100 B7=39/19
            66 PE13=2932/1466 E8=830/415 B7=161/80
            67 PE13=1378/689 E8=390/195 B7=76/38
            68 electric-drive=0/0
            73 E22=0/0
            79 PE24=0/0 E11=0/0
            80 PE24=0/0 E11=0/0
            91 B5=0/0
            95 hulett=406 hand=781
            103 by-product=178 beehive=378
            106 basic-oxygen=1602 open-hearth=2088 bessemer=2088 PE19=9450/4725 E9=201/100
            107 E9=45/23 E18=0/0
            108 shovel=350 hand-loaded=1310
            113 machine-cut=350 hand-cut=470 PE15=131/65 E15=952/476
            115 machine-drilled=21 hand-drilled=56
            116 machine-drilled=109 hand-drilled=309
            118 rotary=54 shaft-kiln=74 PE4=0/0 E2=0/0
            119 PE4=0/0 E2=0/0
            120 PE4=0/0
            121 machine-drilled=114 hand-drilled=354 PE7=0/0
            122 PE7=0/0
            128 electric-drive=0/0
            129 PE26=0/0
            133 electric-drive=0/0
            134 electric-drive=0/0
            136 kraft=158 sulphite=158 groundwood=158
            137 electric-drive=0/0
            140 electric-drive=0/0
            141 PE21=0/0
            """;

    /** Original basic fleet sizes at dceca0dc5 for the stage and absence combinations below. */
    private static final String MIXED_CREWS = """
            2 18 42 45
            3 195 455 585
            5 87 189 234
            7 156 364 468
            8 720 1680 2160
            9 180 420 540
            10 66 154 198
            11 111 245 315
            12 390 847 1080
            14 210 246 434 630 549 819
            40 54 98 117
            46 1005 2163 2754
            47 330 693 873
            49 1941 2457 2718
            50 2217 3220 3411
            51 3843 4900 5427
            52 12 18 35 42 45 45
            53 57 36 126 147 135 153
            55 72 90 119 140 144 162
            57 18 42 54
            62 495 1155 1485
            63 1785 4165 5355
            64 4230 9870 12690
            65 1953 5026 5427
            66 6726 17409 19053
            67 3162 8183 8955
            68 840 1960 2520
            73 66 154 198
            79 24 56 72
            80 96 224 288
            91 9 21 27
            95 1593 1968 3220 5089 4032 6651
            103 735 933 1449 2443 1800 3204
            106 34044 16317 24879 40453 53018 62181 43659 57195 66357
            107 1203 2632 3339
            108 2010 2970 3409 8211 4113 10827
            113 3468 4278 4865 6552 5571 7488
            115 99 132 182 357 225 468
            116 528 726 966 1960 1179 2583
            118 183 201 399 497 504 648
            119 402 938 1206
            120 120 280 360
            121 582 822 1036 2240 1269 2943
            122 1182 2758 3546
            128 1152 2688 3456
            129 30 70 90
            133 93 217 279
            134 345 805 1035
            136 474 474 474 1106 1106 1106 1422 1422 1422
            137 285 665 855
            140 114 266 342
            141 423 987 1269
            """;

    private static int basicCrew(Recipe recipe) {
        return recipe.getJobs(JobType.NO_DIPLOMA) + recipe.getJobs(JobType.DIPLOMA);
    }

    private static void historicalCrews(List<BuildingsTemplate> data) {
        System.out.println("\n--- physical crews across the recipe catalogue ---");
        Set<Integer> covered = new TreeSet<>();
        for (String line : HISTORICAL_CREWS.lines().toList()) {
            String[] tokens = line.split(" ");
            BuildingsTemplate template = byId(data, Integer.parseInt(tokens[0]));
            if (template == null) {
                assertTrue("recipe template " + tokens[0] + " still exists", false);
                continue;
            }
            covered.add(template.getId());
            Recipe base = template.defaultRecipe();
            Set<String> changes = new TreeSet<>(), recipes = new TreeSet<>();
            for (int i = 1; i < tokens.length; i++) {
                String[] pair = tokens[i].split("=");
                String code = pair[0], label = template.getName() + " / " + code;
                String[] counts = pair[1].split("/");
                if (counts.length == 1) {
                    recipes.add(code);
                    Recipe recipe = template.getRecipe(code);
                    check(label + " physical crew", recipe == null ? -1 : basicCrew(recipe), Integer.parseInt(counts[0]));
                } else {
                    changes.add(code);
                    for (int denominator = 1; denominator <= 2; denominator++) {
                        Recipe old = RecipeChanges.compose(template, base, Map.of(code, 1.0 / denominator), code);
                        check(label + " crew delta at 1/" + denominator + " absence",
                                basicCrew(old) - basicCrew(base), Integer.parseInt(counts[denominator - 1]));
                    }
                }
            }
            Set<String> actualRecipes = new TreeSet<>(), actualChanges = new TreeSet<>();
            if (template.getRecipes().size() > 1) for (Recipe recipe : template.getRecipes()) actualRecipes.add(recipe.getId());
            for (RecipeChange change : template.getRecipeChanges()) actualChanges.add(change.code());
            if (!actualChanges.equals(changes) || !actualRecipes.equals(recipes)) {
                System.out.println("FAIL " + template.getName() + " recipe coverage: " + actualRecipes + " / " + actualChanges);
                fails++;
            }
        }
        assertTrue("every recipe template has frozen physical crew expectations",
                data.stream().filter(BuildingsTemplate::hasRecipeChoice).map(BuildingsTemplate::getId)
                        .collect(java.util.stream.Collectors.toSet()).equals(covered));
        assertTrue("every recipe template has mixed fleet expectations", mixedCrews(data).equals(covered));
    }

    private static Set<Integer> mixedCrews(List<BuildingsTemplate> data) {
        Set<Integer> covered = new TreeSet<>();
        JobType[] types = JobType.values();
        double[] wages = new double[types.length];
        for (int i = 0; i < types.length; i++) wages[i] = 1 + i;
        Recipes.Prices payrollOnly = new Recipes.Prices(good -> 0, wages, 0, 0, 0);
        BuildingManager buildings = new BuildingManager();
        EconomyManager economy = new EconomyManager(buildings);
        economy.updateWages(wages, new long[types.length]);
        BusinessInvestment investment = new BusinessInvestment(buildings, economy);
        for (String line : MIXED_CREWS.lines().toList()) {
            String[] totals = line.split(" ");
            BuildingsTemplate template = byId(data, Integer.parseInt(totals[0]));
            if (template == null) continue;
            List<Recipe> stages = template.getRecipes();
            List<RecipeChange> changes = template.getRecipeChanges();
            if (totals.length != 1 + 3 * stages.size()) continue;
            covered.add(template.getId());
            int expected = 1;
            for (int quantity : new int[] {3, 7, 9}) {
                for (int stage = 0; stage < stages.size(); stage++) {
                    Recipe main = stages.get(stage), other = stages.get((stage + 1) % stages.size());
                    String label = template.getName() + " " + main.getId() + " fleet of " + quantity;
                    Map<String, Long> absent = new HashMap<>();
                    Map<String, Double> absentProposed = new HashMap<>();
                    double diploma = (quantity - 1L) * main.getJobs(JobType.DIPLOMA) + other.getJobs(JobType.DIPLOMA);
                    double proposedDiploma = main.getJobs(JobType.DIPLOMA);
                    for (int i = 0; i < changes.size(); i++) {
                        RecipeChange change = changes.get(i);
                        int missing = (stage + i + 1) % quantity + 1;
                        absent.put(change.code(), (long) missing);
                        double qualificationDelta = change.jobs().getOrDefault(JobType.DIPLOMA, 0.0) - change.diplomaTransfer();
                        diploma += missing * qualificationDelta;
                        if (missing % 2 == 1) {
                            absentProposed.put(change.code(), 1.0);
                            proposedDiploma += qualificationDelta;
                        }
                    }
                    Recipe mixed = RecipeChanges.compose(template, main, quantity - 1, other, 1, absent, main.getId());
                    int physical = Integer.parseInt(totals[expected++]);
                    long crew = mixed.fleetJobs(JobType.NO_DIPLOMA, quantity) + mixed.fleetJobs(JobType.DIPLOMA, quantity);
                    check(label + " basic posts", crew, physical);
                    check(label + " diploma posts", mixed.fleetJobs(JobType.DIPLOMA, quantity), Math.round(diploma));

                    BuildingsTemplate live = new BuildingsTemplate(template.getName(), template.getCategory());
                    BuildingsStacks stack = new BuildingsStacks(live, quantity);
                    live.runRecipes(mixed, quantity, null, 0);
                    Recipe whole = RecipeChanges.compose(template, main, absentProposed, main.getId());
                    // A standalone catalogue counterfactual before the planner has a city or an order.
                    BuildingsTemplate standalone = new BuildingsTemplate(template.getName(), template.getCategory());
                    standalone.runRecipes(whole, 1, null, 0);
                    check(label + " standalone diploma posts", standalone.getJobs(JobType.DIPLOMA), Math.round(proposedDiploma));
                    double fleetPayroll = 0, proposedPayroll = 0;
                    for (JobType type : types) {
                        long jobs = mixed.fleetJobs(type, quantity);
                        check(label + " stack " + type, stack.getTotalJobs(type), jobs);
                        check(label + " standing average " + type, live.averageJobs(type) * quantity, jobs);
                        check(label + " standalone " + type, standalone.averageJobs(type), whole.getJobs(type));
                        fleetPayroll += jobs * wages[type.ordinal()];
                        proposedPayroll += whole.getJobs(type) * wages[type.ordinal()];
                    }
                    check(label + " standing recipe price", -Recipes.value(mixed, payrollOnly) * quantity, fleetPayroll);
                    check(label + " standing investment payroll", investment.standingWageBill(live) * quantity, fleetPayroll);
                    check(label + " proposed recipe price", -Recipes.value(whole, payrollOnly), proposedPayroll);
                    check(label + " standalone investment payroll", investment.order(standalone, 1).payroll(), proposedPayroll);
                }
            }
        }
        return covered;
    }

    public static void main(String[] args) {

        /* ---------- what the code says ---------- */
        BuildingManager builtIn = new BuildingManager();
        builtIn.initializeBuiltInTemplates();
        List<BuildingsTemplate> code = builtIn.getTemplates();

        /* ---------- what the file says ---------- */
        BuildingCatalog catalog = new BuildingCatalog();
        List<BuildingsTemplate> data = catalog.load();

        System.out.println("--- source ---");
        assertTrue("buildings.json loaded at all", data != null);
        if (data == null) {
            System.out.println("\n1 FAILED - nothing to compare against");
            System.exit(1);
        }
        System.out.println("   from: " + catalog.getSource());
        historicalCrews(data);

        System.out.println("\n--- coverage ---");
        assertTrue("same number of buildings (" + data.size() + ")", data.size() == code.size());
        BuildingsTemplate grid = byId(data, Substations.ID);
        assertTrue("PW5 appends Substation, a city utility carrying the study's peak MW, without generation",
                grid != null && "Substation".equals(grid.getName()) && grid.getCategory() == BuildingType.ELECTRICITY
                        && !grid.isOwnedBySector() && grid.getCapacity() == Substations.SUBSTATION_MW * 1000
                        && grid.getProduction1() == 0 && grid.getTotalJobs() == 140
                        && near(todays(grid.getCashCost()) + todays(BuildingManager.MATERIALS_WORLD_PRICE) * grid.getConstructionMaterials(), 440004));
        BuildingsTemplate dist = byId(data, Substations.DISTRIBUTION_ID);
        double share = Substations.DISTRIBUTION_MW / Substations.SUBSTATION_MW;
        assertTrue("ASH1 appends the Distribution Substation, a few MW of wires at the Substation's price, land, roads and crew per MW (1924 Portland and Midwest stations: no economy of scale)",
                dist != null && "Distribution Substation".equals(dist.getName()) && dist.getCategory() == BuildingType.ELECTRICITY
                        && !dist.isOwnedBySector() && dist.getCapacity() == Substations.DISTRIBUTION_MW * 1000
                        && dist.getProduction1() == 0 && dist.getTotalJobs() == 7
                        && near(dist.getCashCost(), grid.getCashCost() * share)
                        && near(dist.getConstructionPoints(), grid.getConstructionPoints() * share)
                        && Math.abs(dist.getConstructionMaterials() - grid.getConstructionMaterials() * share) <= .5
                        && near(dist.getLandSqFt(), grid.getLandSqFt() * share) && near(dist.getRoadLoad(), grid.getRoadLoad() * share));
        BuildingsTemplate steam = byId(data, 172);
        assertTrue("PW9 appends the period's 850 kW Small Steam Station, coal-fired from 1900 with a 15-month lead",
                steam != null && "Small Steam Station".equals(steam.getName()) && steam.getCategory() == BuildingType.ELECTRICITY
                        && !steam.isOwnedBySector() && steam.getNameplate() == 850 && steam.getProduction1() == 733
                        && steam.getFuel() == Good.THERMAL_COAL && steam.getHeatRate() == 75000 && steam.cooling()
                        && steam.buildMonths() == 15 && steam.getSince() == 1900 && steam.getUntil() == 1914
                        && steam.getJobs(JobType.NO_DIPLOMA) == 6 && steam.getJobs(JobType.DIPLOMA) == 3);

        /* ---------- every field of every building ---------- */
        System.out.println("\n--- field by field, against the built-in definitions ---");

        for (BuildingsTemplate expected : code) {

            BuildingsTemplate actual = null;
            for (BuildingsTemplate t : data) {
                if (t.getId() == expected.getId()) {
                    actual = t;
                    break;
                }
            }

            if (actual == null) {
                fails++;
                System.out.println("  FAIL missing from json: " + expected.getName()
                        + " (id " + expected.getId() + ")");
                continue;
            }

            if (actual.getCategory() == BuildingType.RESIDENTIAL) {
                HousingRecipe housing = actual.getHousingRecipe();
                assertTrue(actual.getName() + " immutable housing mix matches physical data",
                        housing.doors() == actual.getDwellings() && housing.capacity() == actual.getCapacity());
                assertTrue(actual.getName() + " housing metadata matches built-in fallback",
                        housing.equals(expected.getHousingRecipe()));
            }
            String who = expected.getName();

            boolean ok = actual.getName().equals(expected.getName())
                    && actual.getCategory() == expected.getCategory();
            if (!ok) {
                fails++;
                System.out.println("  FAIL " + who + ": name or category differs");
            }

            // The care type is the only field whose WRONG value is a plausible
            // one - every building has a legal CareType, so a hospital filed as
            // NONE reads as a perfectly valid building that happens to treat
            // nobody. Compared explicitly rather than left to the numeric sweep.
            if (actual.getCare() != expected.getCare()) {
                fails++;
                System.out.println("  FAIL " + who + ": care " + actual.getCare()
                        + " != " + expected.getCare());
            }
            if (actual.getTeaches() != expected.getTeaches()) {
                fails++;
                System.out.println("  FAIL " + who + ": teaches " + actual.getTeaches()
                        + " != " + expected.getTeaches());
            }
            // The field a Research Lab researches (R4): a lab that lost its line is a Business Services building no investor orders and no prize reaches.
            if (actual.getResearches() != expected.getResearches()) {
                fails++;
                System.out.println("  FAIL " + who + ": researches " + actual.getResearches()
                        + " != " + expected.getResearches());
            }
            if (actual.getSafety() != expected.getSafety()) {
                fails++;
                System.out.println("  FAIL " + who + ": safety " + actual.getSafety()
                        + " != " + expected.getSafety());
            }
            // What a water works draws (0.7.59): a desalination plant read as
            // FRESH is a legal building that the fresh water limit would hold.
            if (actual.getSource() != expected.getSource()) {
                fails++;
                System.out.println("  FAIL " + who + ": source " + actual.getSource()
                        + " != " + expected.getSource());
            }
            // A refinery's conversion unit (0.7.80): a unit that lost its line
            // reads as a building that takes nothing and makes nothing.
            if (actual.refineryUnit() != expected.refineryUnit()) {
                fails++;
                System.out.println("  FAIL " + who + ": refinery unit " + actual.refineryUnit()
                        + " != " + expected.refineryUnit());
            }
            // ...and what it makes and uses (0.7.62's two wells and refinery were read; now every building).
            if (!actual.goodsMade().equals(expected.goodsMade()) || !actual.goodsUsed().equals(expected.goodsUsed())) {
                fails++;
                System.out.println("  FAIL " + who + ": makes or uses differs");
            }

            int before = fails;

            check(who + " capacity", actual.getCapacity(), expected.getCapacity());
            check(who + " coverage", actual.getCoverage(), expected.getCoverage());
            check(who + " cashCost", actual.getCashCost(), expected.getCashCost());
            check(who + " constructionPoints",
                    actual.getConstructionPoints(), expected.getConstructionPoints());
            check(who + " constructionMaterials",
                    actual.getConstructionMaterials(), expected.getConstructionMaterials());
            check(who + " upkeep", actual.getUpkeep(), expected.getUpkeep());
            check(who + " electricity",
                    actual.getElectricityConsumption(), expected.getElectricityConsumption());
            check(who + " water", actual.getWaterConsumption(), expected.getWaterConsumption());
            check(who + " land", actual.getLandSqFt(), expected.getLandSqFt());
            check(who + " roadLoad", actual.getRoadLoad(), expected.getRoadLoad());
            check(who + " freightGrade", actual.getFreightGrade(), expected.getFreightGrade());
            check(who + " transitCapacity", actual.getTransitCapacity(), expected.getTransitCapacity());
            check(who + " railCapacity", actual.getRailCapacity(), expected.getRailCapacity());
            check(who + " stationTonnes (FR7)", actual.getStationTonnes(), expected.getStationTonnes());
            check(who + " siding (FR7)", actual.isSiding() ? 1 : 0, expected.isSiding() ? 1 : 0);
            check(who + " hydro (HY1)", actual.isHydro() ? 1 : 0, expected.isHydro() ? 1 : 0);
            // ...and a power plant's own figures (PW1, PW2): what it burns and how, its weather, its cooling and its months.
            check(who + " nameplate (PW1)", actual.getNameplate(), expected.getNameplate());
            check(who + " fuel (PW1)", actual.getFuel() == null ? -1 : actual.getFuel().ordinal(), expected.getFuel() == null ? -1 : expected.getFuel().ordinal());
            check(who + " heat rate (PW1)", actual.getHeatRate(), expected.getHeatRate());
            check(who + " variable upkeep (PW1)", actual.getVariableUpkeep(), expected.getVariableUpkeep());
            check(who + " wind or sun (PW1, PW2)", actual.isWind() ? 1 : actual.isSolar() ? 2 : 0, expected.isWind() ? 1 : expected.isSolar() ? 2 : 0);
            check(who + " cooling (PW2)", actual.cooling() ? 1 : 0, expected.cooling() ? 1 : 0);
            check(who + " build months (PW2)", actual.buildMonths(), expected.buildMonths());
            check(who + " bridge (ET6)", actual.bridgeKind() == null ? -1 : actual.bridgeKind().ordinal(), expected.bridgeKind() == null ? -1 : expected.bridgeKind().ordinal());
            check(who + " truckRoom", actual.getTruckRoom(), expected.getTruckRoom());
            check(who + " production1", actual.getProduction1(), expected.getProduction1());
            check(who + " production2", actual.getProduction2(), expected.getProduction2());
            check(who + " stock", actual.getStock(), expected.getStock());
            check(who + " refinery feed", actual.feedPerMonth(), expected.feedPerMonth());
            // ...and a filling station's litres at the pump (0.7.83): one that lost its line sells nothing.
            check(who + " pump", actual.pumpLitres(), expected.pumpLitres());
            // ...and a road kind's own repairs (0.7.103): one that lost its line is repaired at the house's 1%.
            check(who + " repairs", actual.repairsPerYear(), expected.repairsPerYear());
            // ...and a sea terminal's berth (0.7.86): one that lost its line takes nothing off the lorries.
            if (actual.berthCargo() != expected.berthCargo()) {
                fails++;
                System.out.println("  FAIL " + who + ": berth " + actual.berthCargo() + " != " + expected.berthCargo());
            }
            check(who + " berth tonnes", actual.berthTonnesAYear(), expected.berthTonnesAYear());
            // ...and the classes that call at it (FR3): a Bulk Berth that lost its line would take a Capesize.
            if (!actual.berthShips().equals(expected.berthShips())) {
                fails++;
                System.out.println("  FAIL " + who + ": berth ships " + actual.berthShips() + " != " + expected.berthShips());
            }
            // ...and the oil at sea (0.7.91): a platform that lost its line would stand on the land and hold no well.
            if (actual.offshore() != expected.offshore()) {
                fails++;
                System.out.println("  FAIL " + who + ": offshore " + actual.offshore() + " != " + expected.offshore());
            }
            check(who + " platform slots", actual.platformSlots(), expected.platformSlots());
            check(who + " onshore cash a km", actual.onshoreCashPerKm(), expected.onshoreCashPerKm());
            // ...and the site it stands on (0.7.110): a mine that lost its line would stand on no deposit and be no mine.
            if (!java.util.Objects.equals(actual.site(), expected.site())) {
                fails++;
                System.out.println("  FAIL " + who + ": site " + actual.site() + " != " + expected.site());
            }
            // ...and a works' own power and its consumables (0.7.112): one that lost its line would buy all its
            // power and nothing abroad, one that gained a line would make power or pay the world unasked.
            check(who + " gen", actual.getGen(), expected.getGen());
            check(who + " consumables", actual.getConsumables(), expected.getConsumables());
            // ...and the old metal a yard takes and the year it first existed (0.7.123, batch I4): a yard that lost
            // its line would take no old steel and make no scrap; a row that lost its year would read as undated.
            if (!actual.oldMetalTaken().equals(expected.oldMetalTaken())) {
                fails++;
                System.out.println("  FAIL " + who + ": old metal " + actual.oldMetalTaken() + " != " + expected.oldMetalTaken());
            }
            check(who + " since", actual.getSince(), expected.getSince());
            check(who + " last new-order year (PW9)", actual.getUntil(), expected.getUntil());
            // ...and as written (R2): a year or a research.json code, which the year alone cannot tell (PE4 and 1902 are both 1902).
            if (!actual.getSinceText().equals(expected.getSinceText())) {
                fails++;
                System.out.println("  FAIL " + who + ": since as written \"" + actual.getSinceText() + "\" != \"" + expected.getSinceText() + "\"");
            }
            // ...and the raw coal a preparation plant washes (0.7.126, batch I6): a plant that lost its line would wash
            // nothing, and every coking mine's coal would sell raw.
            check(who + " wash", actual.getWash(), expected.getWash());

            // Every job tier, not just the ones the building uses - a tier that
            // silently failed to load would otherwise pass unnoticed.
            for (JobType job : JobType.values()) {
                check(who + " jobs " + job, actual.getJobs(job), expected.getJobs(job));
            }

            if (fails == before) {
                System.out.printf("%-56s OK%n", "  " + who + " (id " + expected.getId() + ")");
            }
        }

        /* ---------- care types line up with the category ----------

           An aggregate assertion cannot see a missing category, so this is
           stated both ways round: no healthcare building may be uncategorised,
           and nothing outside healthcare may claim to treat anybody. The second
           half is the one that catches a copy-paste, which is how a shop would
           end up counting toward hospital beds. */
        System.out.println("\n--- care types ---");
        boolean careSane = true;
        for (BuildingsTemplate t : data) {
            boolean healthcare = t.getCategory() == BuildingType.HEALTHCARE;
            boolean declared = t.getCare() != CareType.NONE;
            if (healthcare != declared) {
                careSane = false;
                System.out.println("  " + t.getName() + ": category "
                        + t.getCategory() + " with care " + t.getCare());
            }
        }
        assertTrue("healthcare declares a care type, nothing else does", careSane);

        // Same assertion, same reason, one category over. A school filed as
        // NONE is a perfectly valid building that happens to teach nobody.
        boolean schoolSane = true;
        for (BuildingsTemplate t : data) {
            boolean education = t.getCategory() == BuildingType.EDUCATION;
            boolean declared = t.getTeaches() != EducationType.NONE;
            if (education != declared) {
                schoolSane = false;
                System.out.println("  " + t.getName() + ": category "
                        + t.getCategory() + " teaching " + t.getTeaches());
            }
        }
        assertTrue("education declares what it teaches, nothing else does", schoolSane);

        // ...and one more over. A police station filed as NONE is a perfectly
        // valid building that happens to patrol nothing.
        boolean safetySane = true;
        int police = 0, prisons = 0;
        for (BuildingsTemplate t : data) {
            boolean safety = t.getCategory() == BuildingType.SAFETY;
            boolean declared = t.getSafety() != SafetyType.NONE;
            if (safety != declared) {
                safetySane = false;
                System.out.println("  " + t.getName() + ": category "
                        + t.getCategory() + " with safety " + t.getSafety());
            }
            if (t.getSafety() == SafetyType.POLICE) police++;
            if (t.getSafety() == SafetyType.PRISON) prisons++;
        }
        assertTrue("safety declares police or prison, nothing else does", safetySane);
        // Jerus: "two of each".
        assertTrue("two police buildings and two prisons", police == 2 && prisons == 2);

        /* ---------- the sea is drawn by water works, and one of them (0.7.59) ----------

           A building that says "source": "SEA" and is not a water works means
           somebody meant something and it does nothing; a water works that
           lost its line reads as fresh and is held to the lakes. Both ways
           round, as care is, and the count Jerus agreed: one desalination
           plant, beside the one water plant. */
        System.out.println("\n--- water sources ---");
        boolean seaSane = true;
        int sea = 0, fresh = 0;
        for (BuildingsTemplate t : data) {
            if (t.getSource() == BuildingsTemplate.Source.SEA && t.getCategory() != BuildingType.WATER) {
                seaSane = false;
                System.out.println("  " + t.getName() + ": category " + t.getCategory() + " draws the sea");
            }
            if (t.isSeaWater()) sea++;
            if (t.isFreshWater()) fresh++;
        }
        assertTrue("only a water works draws the sea", seaSane);
        assertTrue("one water plant on fresh water and one on the sea (" + fresh + ", " + sea + ")",
                fresh == 1 && sea == 1);
        BuildingsTemplate desal = null;
        for (BuildingsTemplate t : data) if (t.getId() == 73) desal = t;
        // ...in all 74 until 0.7.62; the count is fuel's below.
        assertTrue("id 73 is the Desalination Plant",
                desal != null && "Desalination Plant".equals(desal.getName()) && desal.isSeaWater());

        /* ---------- fuel (0.7.62, batch K; spec-land 2.7) ----------

           The Oil Well on an oil site and the refinery the wells feed, at the
           spec's figures: a hundred barrels a day of crude, and a 2,000-barrel
           plant's 8,300 t into a thousand litres a tonne, three months of it
           in its tanks. Owned by the two new sectors, so the investors build
           them, and each the template its sector plans from.

           ...AND SINCE 0.7.76 (batch O1; spec-oil 2.3) THE REFINERY IS A CRUDE
           UNIT: its template takes its crude and makes nothing of its own -
           its products are the sector's slate of that crude - and its tanks
           hold more than the months of its run a maker keeps of a good
           (Sector.STOCK_MONTHS), shared as the run is. */
        System.out.println("\n--- fuel ---");
        BuildingsTemplate well = null, refinery = null;
        for (BuildingsTemplate t : data) {
            if (t.getId() == 74) well = t;
            if (t.getId() == 75) refinery = t;
        }
        assertTrue("id 74 is the Oil Well: MINING, the Oil sector's, 415 t of crude a month and nothing else",
                well != null && "Oil Well".equals(well.getName()) && well.getCategory() == BuildingType.MINING
                        && Sectors.OIL.equals(well.getSector()) && well.makes(Good.CRUDE) == 415
                        && well.goodsMade().size() == 1 && well.goodsUsed().isEmpty());
        assertTrue("id 75 is the Oil Refinery: HEAVY_INDUSTRY, Refining's, a crude unit taking 8,300 t of crude and making"
                        + " nothing of its own (0.7.76: its products are the slate of its crude)",
                refinery != null && "Oil Refinery".equals(refinery.getName())
                        && refinery.getCategory() == BuildingType.HEAVY_INDUSTRY && Sectors.REFINING.equals(refinery.getSector())
                        && refinery.uses(Good.CRUDE) == 8300 && refinery.goodsMade().isEmpty()
                        && ham.citybuildersim.sectors.Refining.isCrudeUnit(refinery));
        double run = 0;
        if (refinery != null) for (double v : ham.citybuildersim.sectors.Refining.madeBy(refinery).values()) run += v;
        assertTrue("...holding more than the months of its run a maker keeps (STOCK_MONTHS) in its tanks",
                refinery != null && run > 0 && refinery.getStock() >= Sector.STOCK_MONTHS * run);

        /* ---------- the refinery's units (0.7.80, batch O4; spec-oil 2.3) ----------

           The Crude Unit, the large crude unit, at 50 Oil Refineries' crude,
           road load and tanks; and behind the crude units fourteen conversion
           units, a small and a large of each of RefineryFlow's seven kinds,
           ids 77 to 90 in the kinds' order, each Refining's, buying and
           making nothing of its own - its feed a stream of the crude units'
           run - with no road load and no tanks. The small one takes less
           feed than the large and costs less, and more for each litre. */
        System.out.println("\n--- the refinery's units ---");
        BuildingsTemplate large = null;
        for (BuildingsTemplate t : data) if (t.getId() == 76) large = t;
        assertTrue("id 76 is the Crude Unit: HEAVY_INDUSTRY, Refining's, a crude unit of 50 Oil Refineries' crude, road load and tanks",
                large != null && refinery != null && "Crude Unit".equals(large.getName())
                        && large.getCategory() == BuildingType.HEAVY_INDUSTRY && Sectors.REFINING.equals(large.getSector())
                        && ham.citybuildersim.sectors.Refining.isCrudeUnit(large) && large.refineryUnit() == null
                        && large.uses(Good.CRUDE) == 50 * refinery.uses(Good.CRUDE) && large.goodsMade().isEmpty()
                        && large.getRoadLoad() == 50 * refinery.getRoadLoad() && large.getStock() == 50 * refinery.getStock());
        boolean units = true, sizes = true;
        ham.citybuildersim.sectors.RefineryFlow.Kind[] kinds = ham.citybuildersim.sectors.RefineryFlow.Kind.values();
        for (int k = 0; k < kinds.length; k++) {
            BuildingsTemplate small = null, big = null;
            for (BuildingsTemplate t : data) {
                if (t.getId() == 77 + 2 * k) small = t;
                if (t.getId() == 78 + 2 * k) big = t;
            }
            for (BuildingsTemplate t : new BuildingsTemplate[] { small, big }) {
                boolean ok = t != null && t.refineryUnit() == kinds[k] && t.getCategory() == BuildingType.HEAVY_INDUSTRY
                        && Sectors.REFINING.equals(t.getSector()) && ham.citybuildersim.sectors.Refining.isConversionUnit(t)
                        && !ham.citybuildersim.sectors.Refining.isCrudeUnit(t) && t.goodsMade().isEmpty() && t.goodsUsed().isEmpty()
                        && t.feedPerMonth() > 0 && t.getRoadLoad() == 0 && t.getStock() == 0;
                if (!ok) {
                    units = false;
                    System.out.println("  not a " + kinds[k] + " unit: " + (t == null ? "missing" : t.getName()));
                }
            }
            if (small == null || big == null) { sizes = false; continue; }
            boolean pair = big.getName().equals(kinds[k].unitName()) && small.getName().equals("Small " + kinds[k].unitName())
                    && small.feedPerMonth() < big.feedPerMonth() && small.getCashCost() < big.getCashCost()
                    && small.getCashCost() / small.feedPerMonth() > big.getCashCost() / big.feedPerMonth();
            if (!pair) {
                sizes = false;
                System.out.println("  the " + kinds[k] + " pair: " + small.getName() + ", " + big.getName());
            }
        }
        assertTrue("ids 77 to 90 are the conversion units, a small and a large of each kind in RefineryFlow.Kind's order:"
                + " Refining's, each fed its stream and buying and making nothing, with no road load and no tanks", units);
        assertTrue("...each pair named for its kind, the small taking less feed for less money and more money a litre", sizes);

        /* ---------- the phase-1 buyers and the forecourt (0.7.83, batch O6) ----------

           LUBRICANTS on the factories that make cars, vans, machinery and
           fabricated steel, at the spec's rates a unit made (spec-oil 2.5):
           Automotive's eight litres a vehicle (a van at a car's, star O6; a
           wagon set none), Manufacturing's ten a tonne of machinery and two a
           tonne of fabricated steel. And id 91, the Filling Station: Retail's,
           COMMERCIAL, selling 350,000 litres a month at the pump
           (runs/research-pump.md 7) and buying and making nothing on a market,
           US$0.5M all in - the research's fuel-only kiosk - on an acre's
           4,000 m2 with three posts. */
        System.out.println("\n--- the phase-1 buyers and the forecourt ---");
        boolean lubricated = true;
        int oiled = 0;
        for (BuildingsTemplate t : data) {
            double rate = Sectors.AUTOMOTIVE.equals(t.getSector())
                    ? (t.makes(Good.CARS) + t.makes(Good.VANS)) * ham.citybuildersim.sectors.Automotive.LUBRICANT_LITRES_A_VEHICLE
                            + t.makes(Good.TRUCKS) * ham.citybuildersim.sectors.Automotive.LUBRICANT_LITRES_A_TRUCK   // FR2: a truck's own fill
                    : Sectors.MANUFACTURING.equals(t.getSector())
                    ? t.makes(Good.MACHINERY) * ham.citybuildersim.sectors.Manufacturing.LUBRICANT_LITRES_A_TONNE_OF_MACHINERY
                            + t.makes(Good.FABRICATED_STEEL) * ham.citybuildersim.sectors.Manufacturing.LUBRICANT_LITRES_A_TONNE_FABRICATED
                    : 0;
            if (t.uses(Good.LUBRICANTS) != rate) {
                lubricated = false;
                System.out.println("  " + t.getName() + ": " + t.uses(Good.LUBRICANTS) + " L of lubricants, not " + rate);
            }
            if (rate > 0) oiled++;
        }
        assertTrue("lubricants on every car, van, truck, machinery and fabrication plant at the spec's rate a unit made, and on"
                + " nothing else (" + oiled + " plants; the Heavy Truck Plant, FR2, the seventh)", lubricated && oiled == 7);
        BuildingsTemplate station = null;
        for (BuildingsTemplate t : data) if (t.getId() == 91) station = t;
        assertTrue("id 91 is the Filling Station: COMMERCIAL, Retail's, 350,000 L a month at the pump, buying and making"
                        + " nothing on a market",
                station != null && "Filling Station".equals(station.getName())
                        && station.getCategory() == BuildingType.COMMERCIAL && Sectors.RETAIL.equals(station.getSector())
                        && station.pumpLitres() == 350_000 && station.goodsMade().isEmpty() && station.goodsUsed().isEmpty()
                        && station.getCoverage() == 0 && ham.citybuildersim.sectors.Retail.isStation(station));
        assertTrue("...US$0.5M all in at founding prices (cash and 18 a unit of material), three posts, an acre's 4,000 m2",
                station != null && near(station.getCashCost() + BuildingManager.MATERIALS_WORLD_PRICE * station.getConstructionMaterials(), 500 * PriceLevel.FACTOR)
                        && station.getTotalJobs() == 3 && Math.round(station.getLandSqFt() / 10.7639104) == 4000);
        int stations = 0;
        for (BuildingsTemplate t : data) if (t.pumpLitres() > 0) stations++;
        assertTrue("...the only building with a pump", stations == 1);
        // EACH ROAD KIND ITS OWN REPAIRS (0.7.103, batch P4; Jerus's A11): the three roads' "repairs", and no other's.
        java.util.Map<String, Double> repairs = new java.util.TreeMap<>();
        for (BuildingsTemplate t : data) if (t.hasOwnRepairs()) repairs.put(t.getName(), t.repairsPerYear());
        assertTrue("the three roads each have their own repairs a year - the Gravel Road 3%, the Paved Road 2%, the Elevated"
                        + " Highway 1.25% - and so do ET6's three long bridges, the Elevated Highway's rate (ids 145 to 147), and no other building: " + repairs,
                repairs.equals(java.util.Map.of("Gravel Road", .03, "Paved Road", .02, "Elevated Highway", .0125,
                        "Highway Bridge", .0125, "Rail Bridge", .0125, "Road Bridge", .0125)));

        /* ---------- the oil storage (0.7.85, batch O8; spec-oil 2.8) ----------

           The refiners' Tank Farm and the city's Strategic Reserve: 500,000 m3 of
           tanks [4.5] on 10 ha [P13], D$190M (the research's US$60 a barrel)
           split as the refiners' units are, cash the capital and material a
           sixtieth, ten posts the farm's and none the reserve's. */
        System.out.println("\n--- the oil storage ---");
        BuildingsTemplate farm = null, store = null;
        for (BuildingsTemplate t : data) {
            if ("Tank Farm".equals(t.getName())) farm = t;
            if ("Strategic Reserve".equals(t.getName())) store = t;
        }
        assertTrue("id 92 is the Tank Farm, the refiners': 500,000 m3 of tanks, refining nothing, buying nothing",
                farm != null && farm.getId() == 92 && Sectors.REFINING.equals(farm.getSector())
                        && farm.getCategory() == BuildingType.HEAVY_INDUSTRY && farm.getStock() == 500_000_000
                        && farm.goodsMade().isEmpty() && farm.goodsUsed().isEmpty() && farm.refineryUnit() == null
                        && ham.citybuildersim.sectors.Refining.isTankFarm(farm) && !StrategicReserve.isReserve(farm));
        assertTrue("...D$190M of capital (US$60 a barrel of room, star), material a sixtieth of it and points a half; ten"
                        + " posts 5/3/2; 10 ha",
                farm != null && farm.getCashCost() == 190_000 * PriceLevel.FACTOR && farm.getConstructionMaterials() == Math.round(190_000 / 60.0)
                        && farm.getConstructionPoints() == 95_000 && farm.getTotalJobs() == 10
                        && farm.getJobs(JobType.NO_DIPLOMA) == 5 && farm.getJobs(JobType.DIPLOMA) == 3
                        && farm.getJobs(JobType.COLLEGE_ENGINEERING) == 2
                        && Math.round(farm.getLandSqFt() / 10.7639104) == 100_000);
        assertTrue("id 93 is the Strategic Reserve, the city's: the farm's tanks, ground and price, and no posts (star O8-2)",
                store != null && farm != null && store.getId() == 93 && !store.isOwnedBySector()
                        && store.getCategory() == BuildingType.HEAVY_INDUSTRY && store.getStock() == farm.getStock()
                        && store.getCashCost() == farm.getCashCost()
                        && store.getConstructionMaterials() == farm.getConstructionMaterials()
                        && store.getConstructionPoints() == farm.getConstructionPoints()
                        && store.getLandSqFt() == farm.getLandSqFt() && store.getTotalJobs() == 0
                        && StrategicReserve.isReserve(store) && !ham.citybuildersim.sectors.Refining.isTankFarm(store));

        /* ---------- the ports (0.7.86, batch O9; spec-oil 2.9) ----------

           Four sea terminals, the city's, a berth each of one kind of cargo,
           their capital split as the refiners' units are (cash the capital,
           material a sixtieth, points a half). PortCheck holds the rest. */
        System.out.println("\n--- the ports ---");
        String[] terminals = { "Tanker Terminal", "Bulk Terminal", "Container Terminal", "General Cargo Terminal" };
        boolean ports = true;
        int berths = 0;
        for (int i = 0; i < terminals.length; i++) {
            BuildingsTemplate t = null;
            for (BuildingsTemplate x : data) if (terminals[i].equals(x.getName())) t = x;
            ports &= t != null && t.getId() == 94 + i && t.getCategory() == BuildingType.PORTS && !t.isOwnedBySector()
                    && t.isPort() && t.berthCargo() == Ports.Cargo.values()[i] && t.goodsMade().isEmpty() && t.goodsUsed().isEmpty()
                    && t.getConstructionMaterials() == Math.round(todays(t.getCashCost()) / 60.0)
                    && near(t.getConstructionPoints(), todays(t.getCashCost()) / 2) && t.getStock() == 0;
        }
        for (BuildingsTemplate t : data) if (t.isPort()) berths++;
        assertTrue("ids 94-97 are the Tanker, Bulk, Container and General Cargo Terminals: the city's, PORTS, a berth each of its"
                + " kind, material a sixtieth of the capital and points a half", ports);
        assertTrue("...and the only buildings with a berth, bar FR3's Bulk Berth (id 142, a fifth)", berths == 5);

        /* ---------- the oil at sea (0.7.91, batch O10; spec-oil 2.7, 2.11) ----------

           The Oil sector's three buildings at sea, on none of the city's dry
           ground: the platform's jacket (D$18M [W13], 12 posts, 6 aboard on a
           two-on, two-off rota, est. [W14][W27], in O4-4's mix), its well
           (D$14M [W13], 415 t, one diploma's post) and a kilometre of pipe
           (D$4.5M at sea, D$3M on land, est. on [S2]); their capital split as
           the sector's own Oil Well's is (id 74: material a fortieth of the
           cash, points a fifth). WellCheck holds the rest. */
        System.out.println("\n--- the oil at sea ---");
        BuildingsTemplate jacket = null, platformWell = null, pipe = null, landWell = null;
        int atSea = 0;
        for (BuildingsTemplate t : data) {
            if (t.getId() == 74) landWell = t;
            if (t.getId() == 98) jacket = t;
            if (t.getId() == 99) platformWell = t;
            if (t.getId() == 100) pipe = t;
            if (t.standsAtSea()) atSea++;
        }
        boolean split = landWell != null;
        for (BuildingsTemplate t : new BuildingsTemplate[] { jacket, platformWell, pipe }) {
            split &= t != null && landWell != null && Sectors.OIL.equals(t.getSector()) && t.getCategory() == BuildingType.MINING
                    && t.getLandSqFt() == 0 && t.getElectricityConsumption() == 0 && t.getWaterConsumption() == 0
                    && t.getConstructionMaterials() == Math.round(t.getCashCost() * landWell.getConstructionMaterials() / landWell.getCashCost())
                    && t.getConstructionPoints() == Math.round(t.getCashCost() * landWell.getConstructionPoints() / landWell.getCashCost());
        }
        assertTrue("ids 98-100 are the oil at sea, the Oil sector's MINING, on no dry ground and with no power or water;"
                + " material and points to the cash as the Oil Well's, a fortieth and a fifth", split);
        assertTrue("id 98 is the Offshore Platform: a jacket of 12 slots, D$18M, 12 posts 6/4/2, lifting nothing itself",
                jacket != null && "Offshore Platform".equals(jacket.getName()) && jacket.isPlatform()
                        && jacket.platformSlots() == 12 && jacket.getCashCost() == 18_000 * PriceLevel.FACTOR && jacket.getTotalJobs() == 12
                        && jacket.getJobs(JobType.NO_DIPLOMA) == 6 && jacket.getJobs(JobType.DIPLOMA) == 4
                        && jacket.getJobs(JobType.COLLEGE_ENGINEERING) == 2 && jacket.goodsMade().isEmpty()
                        && jacket.goodsUsed().isEmpty() && Game.siteOf(jacket) == Resource.OIL);
        assertTrue("id 99 is the Platform Well: D$14M, 415 t of crude a month, one diploma's post, on oil, and no land well",
                platformWell != null && "Platform Well".equals(platformWell.getName()) && platformWell.isPlatformWell()
                        && platformWell.getCashCost() == 14_000 * PriceLevel.FACTOR && platformWell.makes(Good.CRUDE) == 415
                        && platformWell.getTotalJobs() == 1 && platformWell.getJobs(JobType.DIPLOMA) == 1
                        && Game.siteOf(platformWell) == Resource.OIL && !ham.citybuildersim.sectors.Oil.isLandWell(platformWell));
        assertTrue("id 100 is the Crude Pipeline, a kilometre: D$4.5M at sea and D$3M on land, no posts, on no site",
                pipe != null && "Crude Pipeline".equals(pipe.getName()) && pipe.isPipeline() && pipe.getCashCost() == 4_500 * PriceLevel.FACTOR
                        && pipe.onshoreCashPerKm() == 3_000 * PriceLevel.FACTOR && pipe.getTotalJobs() == 0 && Game.siteOf(pipe) == null);
        assertTrue("...and the only buildings at sea", atSea == 3);

        /* ---------- the site each stands on (0.7.110, batch I1) ----------

           Until 0.7.110 Game.siteOf() was a rule on the good a MINING
           building makes (oil for a platform's jacket); now every building
           that stands on sites declares it (spec-materials 2.5), and the
           declaration must give the rule's answer for every building, so
           nothing reads a site differently. The oil's take one each, on
           ANY, a tonne of field a unit - but the jacket, which takes none of
           its field's (its wells do). Since 0.7.124 (batch I5; spec-materials
           2.4, the study's 2.4) iron's four stand on a type: the Iron Mine on
           one hematite site and the Large Open-Pit Mine on twenty, ore as
           dug; the Magnetite Mine & Concentrator on one magnetite site and
           the Large Magnetite Complex on twenty, three tonnes of rock a tonne
           of concentrate. Since 0.7.126 (batch I6; the study's 3.3, spec 2.4)
           coal's three mines do: the Surface Coal Mine on one thermal site and
           the Large Surface Mine on four, 1/.95 t of seam a tonne; the
           Underground Coal Mine on one coking site, 1/.80 - and the Coal
           Preparation Plant on none. Since 0.7.131 (batch I7; the study's 6.4,
           spec 2.4) stone's three: the Quarry on one site and the Large Quarry
           on three of one field, on ANY (packed onto limestone first), a
           tonne of stone a tonne; the Dimension Stone Quarry on one hard-rock
           site, three tonnes of rock a tonne of blocks - the one building on
           a site whose good is not its resource's (stone is priced as
           AGGREGATE, Resource.STONE), so the good rule gave it none. Since
           0.7.133 (batch I8; the study's 4.3, spec 2.4) copper's three: the
           Copper Mine & Mill on one sulphide site and the Large Copper Mine on
           eight of one field, .341 t of the field's copper a tonne of
           concentrate - which is not copper's pricing good, cathode, so the
           good rule gave them none either - and the Leach & SX-EW Plant on one
           oxide site, 1.4 t a tonne of cathode. */
        System.out.println("\n--- the site each building stands on (0.7.110; iron's by type and size, 0.7.124; coal's, 0.7.126; stone's, 0.7.131; copper's, 0.7.133) ---");
        boolean rule = true, shape = true;
        java.util.Map<Integer, String> ironSites = new java.util.TreeMap<>(), coalSites = new java.util.TreeMap<>(),
                stoneSites = new java.util.TreeMap<>(), copperSites = new java.util.TreeMap<>();
        int onSites = 0;
        for (BuildingsTemplate t : data) {
            Resource was = null;
            if (t.getCategory() == BuildingType.MINING) {
                for (Resource r : Resource.values()) if (r.good() != null && t.makes(r.good()) > 0 && was == null) was = r;
                if (was == null && t.isPlatform()) was = Resource.OIL;
            }
            // ...but the Dimension Stone Quarry (0.7.131), whose blocks are not stone's pricing good: the rule gave it no site.
            boolean blocks = t.getId() == ham.citybuildersim.sectors.Quarrying.DIMENSION_STONE_QUARRY;
            // ...and copper's two mines (0.7.133), whose concentrate is not copper's pricing good, cathode: the rule gave them none.
            boolean concentrate = t.makes(Good.COPPER_CONC) > 0;
            // ...and Forestry's crews (0.7.138), whose pulpwood is forest's pricing good: they cut the forest, on no site.
            boolean crew = ham.citybuildersim.sectors.Forestry.isCrew(t);
            rule &= blocks ? was == null && Game.siteOf(t) == Resource.STONE
                    : concentrate ? was == null && Game.siteOf(t) == Resource.COPPER
                    : crew ? was == Resource.FOREST && Game.siteOf(t) == null : Game.siteOf(t) == was;
            BuildingsTemplate.Site site = t.site();
            if (site == null) continue;
            onSites++;
            if (site.resource() == Resource.IRON) {
                ironSites.put(t.getId(), site.type() + " " + site.sites() + " " + site.dig());
                continue;
            }
            if (site.resource() == Resource.COAL) {
                coalSites.put(t.getId(), site.type() + " " + site.sites() + " " + site.dig());
                continue;
            }
            if (site.resource() == Resource.STONE) {
                stoneSites.put(t.getId(), (site.any() ? "ANY" : site.type().name()) + " " + site.sites() + " " + site.dig());
                continue;
            }
            if (site.resource() == Resource.COPPER) {
                copperSites.put(t.getId(), site.type() + " " + site.sites() + " " + site.dig());
                continue;
            }
            if (site.resource() == Resource.GOLD) {
                shape &= t.getId() == ham.citybuildersim.sectors.GoldMining.MINE_AND_MILL
                        && site.any() && site.sites() == 1 && site.dig() == 1;
                continue;
            }
            shape &= site.any() && (t.isPlatform() ? site.sites() == 0 && site.dig() == 0 : site.sites() == 1 && site.dig() == 1);
        }
        assertTrue("every building's site is the one the good rule gave it (Game.siteOf(), to 0.7.109) - but the Dimension Stone"
                + " Quarry's (0.7.131) and copper's two mines' (0.7.133), which the rule gave none, and Forestry's two crews (0.7.138),"
                + " which the rule gave the forest and which cut it on no site", rule);
        assertTrue("...eighteen stand on sites, including GD4 gold - iron's four mines, the Oil Well, the Offshore Platform, the Platform Well, coal's three"
                + " mines, stone's three quarries and copper's four, the Sulphide Leach & SX-EW Plant's one sulphide site among them (seventeen until R6b,"
                + " thirteen until 0.7.133, ten until 0.7.131, seven until 0.7.126)",
                onSites == 18);
        assertTrue("...oil's on ANY, one site and a tonne of field a unit, but the jacket, which takes none", shape);
        java.util.Map<Integer, String> byType = new java.util.TreeMap<>();
        byType.put(ham.citybuildersim.sectors.Mining.IRON_MINE, "HEMATITE 1 1.0");
        byType.put(ham.citybuildersim.sectors.Mining.LARGE_OPEN_PIT, "HEMATITE 20 1.0");
        byType.put(ham.citybuildersim.sectors.Mining.MAGNETITE_MINE, "MAGNETITE 1 3.0");
        byType.put(ham.citybuildersim.sectors.Mining.LARGE_MAGNETITE, "MAGNETITE 20 3.0");
        assertTrue("...iron's on a type, its sites and its dig (0.7.124): the Iron Mine one hematite site and the open pit twenty, ore as"
                + " dug; the magnetite works one and twenty, three tonnes of rock a tonne: " + ironSites, ironSites.equals(byType));
        java.util.Map<Integer, String> coalByType = new java.util.TreeMap<>();
        coalByType.put(ham.citybuildersim.sectors.CoalMining.SURFACE_MINE, "THERMAL 1 " + (1 / .95));
        coalByType.put(ham.citybuildersim.sectors.CoalMining.LARGE_SURFACE_MINE, "THERMAL 4 " + (1 / .95));
        coalByType.put(ham.citybuildersim.sectors.CoalMining.UNDERGROUND_MINE, "COKING 1 " + (1 / .80));
        assertTrue("...coal's on a type, its sites and its dig (0.7.126): the surface mines one and four thermal sites at 1/.95 t of"
                + " seam a tonne, the underground mine one coking site at 1/.80; the preparation plant on none: " + coalSites,
                coalSites.equals(coalByType) && byId(data, ham.citybuildersim.sectors.CoalMining.PREPARATION_PLANT).site() == null);
        java.util.Map<Integer, String> stoneByType = new java.util.TreeMap<>();
        stoneByType.put(ham.citybuildersim.sectors.Quarrying.QUARRY, "ANY 1 1.0");
        stoneByType.put(ham.citybuildersim.sectors.Quarrying.LARGE_QUARRY, "ANY 3 1.0");
        stoneByType.put(ham.citybuildersim.sectors.Quarrying.DIMENSION_STONE_QUARRY, "HARD_ROCK 1 3.0");
        assertTrue("...stone's, its sites and its dig (0.7.131): the Quarry one site and the Large Quarry three, on ANY, a tonne a tonne;"
                + " the Dimension Stone Quarry one hard-rock site, three tonnes of rock a tonne of blocks; the cement plants and the kiln"
                + " on none: " + stoneSites,
                stoneSites.equals(stoneByType) && byId(data, ham.citybuildersim.sectors.CementConcrete.CEMENT_PLANT).site() == null
                        && byId(data, ham.citybuildersim.sectors.CementConcrete.LARGE_CEMENT_PLANT).site() == null
                        && byId(data, ham.citybuildersim.sectors.CementConcrete.LIME_KILN).site() == null);
        java.util.Map<Integer, String> copperByType = new java.util.TreeMap<>();
        copperByType.put(ham.citybuildersim.sectors.CopperMining.MINE_AND_MILL, "SULPHIDE 1 " + ham.citybuildersim.sectors.CopperMining.CONC_DIG);
        copperByType.put(ham.citybuildersim.sectors.CopperMining.LARGE_MINE, "SULPHIDE 8 " + ham.citybuildersim.sectors.CopperMining.CONC_DIG);
        copperByType.put(ham.citybuildersim.sectors.CopperMining.LEACH_PLANT, "OXIDE 1 " + ham.citybuildersim.sectors.CopperMining.LEACH_DIG);
        copperByType.put(ham.citybuildersim.sectors.CopperMining.SULPHIDE_LEACH, "SULPHIDE 1 " + ham.citybuildersim.sectors.CopperMining.SULPHIDE_LEACH_DIG);
        boolean worksOnNone = true;
        for (int id = ham.citybuildersim.sectors.CopperRefining.SMELTER; id <= ham.citybuildersim.sectors.Manufacturing.WIRE_CABLE_WORKS; id++) {
            worksOnNone &= byId(data, id).site() == null;
        }
        assertTrue("...copper's, its sites and its dig (0.7.133): the Copper Mine & Mill one sulphide site and the Large Copper Mine"
                + " eight, .341 t of copper a tonne of concentrate; the Leach & SX-EW Plant one oxide site, 1.4 t a tonne of cathode;"
                + " the Sulphide Leach & SX-EW Plant (R6b, FE2) one sulphide site, 1 / .85 t of copper a tonne of cathode; the four works and the wire works on none: " + copperSites, copperSites.equals(copperByType) && worksOnNone);

        /* ---------- a works' own power and its consumables (0.7.112, batch I2) ----------

           spec-materials 2.5 and 2.8: "gen" (kW a building makes itself) and
           "consumables" (world thousands a month it buys abroad) are read
           from the file like every field, and the shared machinery uses them.
           Since 0.7.123 (batch I4; the study's 1.6, Jerus's Q20) three works
           make power from their gas - the Coke Ovens 8,000 kW, the Blast
           Furnace 60,000 and the Oxygen Steel Shop 25,000 - and every other
           building buys its whole draw and sells none, to the bit. Since
           0.7.120 (batch I3) the iron rows buy consumables - the Iron Mine and
           the two arc furnaces, and since 0.7.123 Iron & Steel's seven new
           works, the study's running cost less their wages, the power they
           buy, water and diesel (MaterialsCheck 9 and 11) - and every other
           pays the world nothing past its goods. */
        System.out.println("\n--- a works' own power and its consumables (0.7.112; the iron rows' consumables, 0.7.120; the gen, 0.7.123) ---");
        boolean wholeDraw = true;
        java.util.Map<Integer, Double> making = new java.util.TreeMap<>();
        java.util.Set<Integer> buying = new java.util.TreeSet<>();
        for (BuildingsTemplate t : data) {
            if (t.getGen() != 0) making.put(t.getId(), t.getGen());
            else wholeDraw &= t.powerBought() == t.getElectricityConsumption() && t.powerSold() == 0;
            if (t.getConsumables() != 0) buying.add(t.getId());
        }
        int ovens = ham.citybuildersim.sectors.HeavyIndustry.COKE_OVENS, furnace = ham.citybuildersim.sectors.HeavyIndustry.BLAST_FURNACE,
                shop = ham.citybuildersim.sectors.HeavyIndustry.OXYGEN_STEEL_SHOP;
        int pulp = ham.citybuildersim.sectors.WoodProducts.PULP_MILL;
        assertTrue("four works make power, the study's 1.6: the Coke Ovens 8,000 kW, the Blast Furnace 60,000, the Oxygen Steel Shop"
                + " 25,000 - and since 0.7.140 the Pulp Mill 13,500, from its liquor and bark: " + making,
                making.equals(java.util.Map.of(ovens, 8000.0, furnace, 60000.0, shop, 25000.0, pulp, 13500.0)));
        BuildingsTemplate ovensT = byId(data, ovens), furnaceT = byId(data, furnace), shopT = byId(data, shop);
        assertTrue("...so the ovens sell the grid 5,800 kW and the furnace 8,600, buying none, and the shop buys 26,600 and sells none"
                        + " (the study's 1.6)",
                ovensT.powerSold() == 5800 && ovensT.powerBought() == 0 && furnaceT.powerSold() == 8600 && furnaceT.powerBought() == 0
                        && shopT.powerBought() == 26600 && shopT.powerSold() == 0);
        BuildingsTemplate pulpT = byId(data, pulp);
        assertTrue("...and the pulp mill draws nothing from the grid - its boiler meets its own draw - and sells it all 13,500 kW (0.7.140)",
                pulpT.getElectricityConsumption() == 0 && pulpT.powerBought() == 0 && pulpT.powerSold() == 13500);
        assertTrue("...and every other building buys its whole draw and sells the grid none, to the bit", wholeDraw);
        java.util.Set<Integer> iron = new java.util.TreeSet<>(List.of(
                ham.citybuildersim.sectors.HeavyIndustry.ARC_FURNACE, ham.citybuildersim.sectors.HeavyIndustry.MINI_MILL,
                ham.citybuildersim.sectors.Mining.IRON_MINE));
        for (int id = ham.citybuildersim.sectors.HeavyIndustry.SCRAP_YARD; id <= ham.citybuildersim.sectors.HeavyIndustry.LARGE_MINI_MILL; id++) iron.add(id);
        for (int id = ham.citybuildersim.sectors.Mining.LARGE_OPEN_PIT; id <= ham.citybuildersim.sectors.Mining.LARGE_MAGNETITE; id++) iron.add(id);
        for (int id = ham.citybuildersim.sectors.CoalMining.SURFACE_MINE; id <= ham.citybuildersim.sectors.CoalMining.PREPARATION_PLANT; id++) iron.add(id);
        for (int id = ham.citybuildersim.sectors.Quarrying.QUARRY; id <= ham.citybuildersim.sectors.CementConcrete.LIME_KILN; id++) iron.add(id);
        for (int id = ham.citybuildersim.sectors.CopperMining.MINE_AND_MILL; id <= ham.citybuildersim.sectors.Manufacturing.WIRE_CABLE_WORKS; id++) iron.add(id);
        for (int id = ham.citybuildersim.sectors.Forestry.LOGGING_CAMP; id <= ham.citybuildersim.sectors.Forestry.WOODLOT; id++) iron.add(id);
        for (int id = ham.citybuildersim.sectors.WoodProducts.SAWMILL; id <= ham.citybuildersim.sectors.WoodProducts.PELLET_MILL; id++) iron.add(id);
        iron.add(ham.citybuildersim.sectors.GoldMining.MINE_AND_MILL);
        iron.add(ham.citybuildersim.sectors.CopperMining.SULPHIDE_LEACH);
        iron.add(ham.citybuildersim.sectors.HeavyIndustry.HYDROGEN_WORKS);   // the Hydrogen Steel Works (R6b, FE4)
        // MA3: Manufacturing's and Automotive's eight works, their industry's other purchases (docs/studies/manufacturing-margin.md 7.4, ★1).
        iron.addAll(List.of(49, 50, 51, 65, 66, 67, 68, 140));
        assertTrue("fifty-two buy consumables, MA3's eight works (49-51, 65-68 and 140: their industry's other purchases) among them, and GD4 gold and R6b's Sulphide Leach & SX-EW Plant (153) and Hydrogen Steel Works (154), the materials chains' rows: the Electric Arc Furnace (11), the Steel Mini-Mill (12) and"
                + " the Iron Mine (14) of batch I3, Iron & Steel's seven of batch I4 (101-107), Iron Mining's three of batch I5 (108-110),"
                + " Coal Mining's four of batch I6 (111-114), stone's six of batch I7 (115-120), copper's eight of batch I8 (121-128,"
                + " the wire works' insulation among them), Forestry's four of batch I9 (129-132: the crews' fuel and wear, the"
                + " stands' seedlings) and Wood Products' six of batch I10 (133-138: the panel mill's resin among them); every other"
                + " none: " + buying,
                buying.equals(iron));

        /* ---------- the old steel a yard takes, and the year each row first existed (0.7.123, batch I4) ----------

           spec-materials 2.5 and 2.9: "oldMetal" is the city's old steel a
           Scrap Yard takes a month at nameplate (OldMetal), the one feed no
           market sells; research-design.md 2.1 (Jerus's start year 1900, the
           orchestrator's recommendation on its Q3): "since" is the year a row
           first existed, written on every row the materials chains add - the
           start year for one that stood before it - and on none before them,
           which read as undated (0). R2 (2026-11-05): a code of research.json
           ("PE4") may stand for the year, and getSince() is then its entry's
           year; the buildings research-1900.md 1.2 says did not exist in 1900
           are dated by the entry that opens each. */
        System.out.println("\n--- the old steel a yard takes, and the year each new row first existed (0.7.123) ---");
        java.util.Map<Integer, Double> takers = new java.util.TreeMap<>(), copperTakers = new java.util.TreeMap<>();
        java.util.Map<Integer, Integer> dated = new java.util.TreeMap<>();
        for (BuildingsTemplate t : data) {
            if (t.oldMetal(Good.STEEL) > 0) takers.put(t.getId(), t.oldMetal(Good.STEEL));
            if (t.oldMetal(Good.COPPER) > 0) copperTakers.put(t.getId(), t.oldMetal(Good.COPPER));
            if (!t.oldMetalTaken().keySet().stream().allMatch(m -> m == Good.STEEL || m == Good.COPPER)) takers.put(-t.getId(), 0.0);
            if (t.getSince() != 0) dated.put(t.getId(), t.getSince());
        }
        BuildingsTemplate yard = byId(data, ham.citybuildersim.sectors.HeavyIndustry.SCRAP_YARD);
        assertTrue("one building takes the city's old steel, the Scrap Yard: 10,500 t a month into 10,000 t of scrap (the study's 2.4): "
                + takers, takers.equals(java.util.Map.of(ham.citybuildersim.sectors.HeavyIndustry.SCRAP_YARD, 10500.0))
                && yard.makes(Good.SCRAP) == 10000 && yard.goodsUsed().isEmpty());
        BuildingsTemplate scrapRefinery = byId(data, ham.citybuildersim.sectors.CopperRefining.SCRAP_REFINERY);
        assertTrue("...and one its old copper (0.7.133), the Scrap Copper Refinery: 4,400 t a month at nameplate, its whole feed - its"
                + " COPPER_SCRAP bought on the market past it - into 4,000 t of cathode; no building takes any other metal: " + copperTakers,
                copperTakers.equals(java.util.Map.of(ham.citybuildersim.sectors.CopperRefining.SCRAP_REFINERY, 4400.0))
                && scrapRefinery.uses(Good.COPPER_SCRAP) == 4400 && scrapRefinery.makes(Good.COPPER) == 4000);
        java.util.Map<Integer, Integer> years = new java.util.TreeMap<>();
        years.put(ham.citybuildersim.sectors.HeavyIndustry.SCRAP_YARD, 1900);
        years.put(ham.citybuildersim.sectors.HeavyIndustry.PELLETISING_PLANT, 1955);
        years.put(ham.citybuildersim.sectors.HeavyIndustry.COKE_OVENS, 1900);
        years.put(ham.citybuildersim.sectors.HeavyIndustry.MINI_BLAST_FURNACE, 1900);
        years.put(ham.citybuildersim.sectors.HeavyIndustry.BLAST_FURNACE, 1900);
        years.put(ham.citybuildersim.sectors.HeavyIndustry.OXYGEN_STEEL_SHOP, 1900);   // R2: its Bessemer and open-hearth recipes are its 1900 ways; E1 dates the recipe, not the building
        years.put(ham.citybuildersim.sectors.HeavyIndustry.LARGE_MINI_MILL, 1969);
        years.put(ham.citybuildersim.sectors.Mining.LARGE_OPEN_PIT, 1900);
        years.put(ham.citybuildersim.sectors.Mining.MAGNETITE_MINE, 1955);
        years.put(ham.citybuildersim.sectors.Mining.LARGE_MAGNETITE, 1955);
        for (int id = ham.citybuildersim.sectors.CoalMining.SURFACE_MINE; id <= ham.citybuildersim.sectors.CoalMining.PREPARATION_PLANT; id++) {
            years.put(id, 1900);
        }
        for (int id = ham.citybuildersim.sectors.Quarrying.QUARRY; id <= ham.citybuildersim.sectors.CementConcrete.LIME_KILN; id++) {
            years.put(id, 1900);
        }
        years.put(ham.citybuildersim.sectors.CementConcrete.LARGE_CEMENT_PLANT, 1902);
        for (int id = ham.citybuildersim.sectors.CopperMining.MINE_AND_MILL; id <= ham.citybuildersim.sectors.Manufacturing.WIRE_CABLE_WORKS; id++) {
            years.put(id, 1900);
        }
        years.put(ham.citybuildersim.sectors.CopperMining.LARGE_MINE, 1906);
        years.put(ham.citybuildersim.sectors.CopperMining.LEACH_PLANT, 1968);
        for (int id = ham.citybuildersim.sectors.Forestry.LOGGING_CAMP; id <= ham.citybuildersim.sectors.Forestry.WOODLOT; id++) {
            years.put(id, 1900);
        }
        years.put(ham.citybuildersim.sectors.Forestry.HARVESTING_OPERATION, 1973);
        for (int id = ham.citybuildersim.sectors.WoodProducts.SAWMILL; id <= ham.citybuildersim.sectors.WoodProducts.PELLET_MILL; id++) {
            years.put(id, 1900);
        }
        years.put(ham.citybuildersim.sectors.WoodProducts.PANEL_MILL, 1981);
        years.put(ham.citybuildersim.sectors.WoodProducts.PELLET_MILL, 1970);
        // R2: the rows research-1900.md 1.2 says did not exist in 1900, dated by the entry that opens each (its year here; the codes are ResearchCheck 7's)
        years.put(11, 1900);    // PE1 Electric Arc Furnace, December 1900
        years.put(12, 1969);    // E13 Steel Mini-Mill
        years.put(18, 1973);    // B4 Walk-in Clinic
        years.put(23, 1981);    // M8 Assisted Living Residence
        years.put(41, 1980);    // E16 Wind Farm
        years.put(46, 1965);    // B2 Contact Centre
        years.put(47, 1982);    // B6 Shared Services Centre
        years.put(66, 1913);    // PE13 Assembly Plant
        years.put(73, 1957);    // E6 Desalination Plant
        years.put(77, 1949);    // PE27 Small Reformer
        years.put(78, 1949);    // PE27 Reformer
        years.put(79, 1913);    // PE11 Small Cracking Unit
        years.put(80, 1913);    // PE11 Cracking Unit
        years.put(81, 1959);    // E7 Small Hydrocracker
        years.put(82, 1959);    // E7 Hydrocracker
        years.put(83, 1938);    // PE25 Small Alkylation Unit
        years.put(84, 1938);    // PE25 Alkylation Unit
        years.put(85, 1929);    // PE23 Small Coker
        years.put(86, 1929);    // PE23 Coker
        years.put(91, 1905);    // PB1 Filling Station
        years.put(96, 1956);    // E5 Container Terminal
        years.put(144, 1900);   // HY1's Hydro Station: it stood before the start (Appleton 1882, Niagara 1895)
        years.put(146, 1900);   // ET6's Rail Bridge and Road Bridge: they stood before the start (the Forth Bridge, 1890); the Highway Bridge is undated, as the Elevated Highway is
        years.put(147, 1900);
        years.put(ham.citybuildersim.sectors.GoldMining.MINE_AND_MILL, 1900);
        years.put(ham.citybuildersim.sectors.CopperMining.SULPHIDE_LEACH, 2025);   // FE2
        years.put(ham.citybuildersim.sectors.HeavyIndustry.HYDROGEN_WORKS, 2028);   // FE4, the Hydrogen Steel Works: a projection
        years.put(Substations.ID, 1900);   // PW5: the district grid is available at founding.
        years.put(Substations.DISTRIBUTION_ID, 1900);   // ASH1: a city distribution substation, the 1924 stations' kind, available at founding.
        for (HousingForms.Form form : HousingForms.ALL) years.put(form.id(),form.since());
        years.put(9, 1900);     // PW2: the Coal Power Plant, a kind before the start (a 325 MW unit first ran in 1960, Eddystone)
        years.put(167, 1900);   // PW2: the Oil-Fired Plant
        years.put(168, 1910);   // PW2: the Diesel Station
        years.put(169, 1949);   // PW2: the Oil-Fired Turbine (Belle Isle)
        years.put(170, 1970);   // PW2: the Biomass Plant, with the Wood Pellet Mill
        years.put(171, 1982);   // PW2: the Solar Farm (Lugo, 1 MW)
        years.put(172, 1900);   // PW9: a small reciprocating steam station (Peabody's 850 kW, 1892)
        assertTrue("RES3's fourteen forms and the seven rows of batch I4 are dated, research-design.md's years - the Pelletising Plant 1955 (E4, Silver Bay), the"
                        + " Oxygen Steel Shop 1900 since R2 (its Bessemer and open-hearth recipes are its 1900 ways, E1 dates its oxygen-converter recipe"
                        + " and not the building; it was 1952, Linz), the Large Mini-Mill 1969 (E13) and the other four 1900, the start year,"
                        + " as standing before it - and batch I5's three: the Large Open-Pit Mine 1900, the two magnetite works 1955 (E4,"
                        + " taconite concentrated at Silver Bay); and batch I6's four 1900, coal's mines and washeries standing before"
                        + " the start (the longwall's shields, E15 1975, equipment on the mine); and batch I7's six 1900 but the Large"
                        + " Cement Plant, 1902 (Edison's long kilns, research-1900.md 1.2); and batch I8's eight 1900 but the Large Copper"
                        + " Mine, 1906 (Bingham Canyon, research-1900.md 1.2), and the Leach & SX-EW Plant, 1968 (E12, Bluebird); and"
                        + " batch I9's four 1900 but the Harvesting Operation, 1973 (E14, PIKA 75) - the Tree Plantation and the Woodlot"
                        + " available from the start (research-1900.md 12); and batch I10's six 1900 but the Panel Mill, 1981 (OSB first commercial, FPL-GTR-59; formerly about"
                        + " 1980), and the Wood Pellet Mill, 1970 (the 1970s) - R2e E19/E20: FPL-GTR-59 dates OSB 1981, FPL-RP-656 dates only the pellet decade; and HY1's"
                        + " Hydro Station, 1900 (standing before it: Appleton 1882, Niagara 1895); and ET6's Rail and Road Bridge, 1900 (the Forth Bridge,"
                        + " 1890), the Highway Bridge undated as the Elevated Highway is; and R2's twenty-one more, undated before, dated by the entry that opens each (the Electric Arc Furnace PE1 1900, the Filling Station PB1 1905,"
                        + " the cracking units PE11 1913, the Assembly Plant PE13 1913, the cokers PE23 1929, the alkylation units PE25 1938, the reformers PE27"
                        + " 1949, the Container Terminal E5 1956, the Desalination Plant E6 1957, the hydrocrackers E7 1959, the Contact Centre B2 1965, the"
                        + " Steel Mini-Mill E13 1969, the Walk-in Clinic B4 1973, the Wind Farm E16 1980, the Assisted Living Residence M8 1981 and the Shared"
                        + " Services Centre B6 1982) and R6b's two near-future buildings, the Sulphide Leach & SX-EW Plant 2025 (FE2) and the Hydrogen Steel Works 2028 (FE4, a projection); the Large Cement Plant, the Large Copper Mine, the pelletising and two magnetite works, the Large"
                        + " Mini-Mill, the Leach & SX-EW Plant and the Harvesting Operation keep their years, now as the codes PE4, PE8, E4, E13, E12 and E14,"
                        + " their years here being their entries'; and PW5's Substation 1900 and ASH1's Distribution Substation 1900; and PW2's power plants, each from its year"
                        + " (spec-electricity 2.3, Q2): the Coal Power Plant 1900 (a kind before the start), the Oil-Fired Plant 1900, the"
                        + " Diesel Station 1910, the Oil-Fired Turbine 1949 (Belle Isle) and the Biomass Plant 1970 (with the Wood Pellet"
                        + " Mill), the Solar Farm 1982 (Lugo); no row"
                        + " before them: " + dated,
                dated.equals(years));

        /* ---------- the raw coal a preparation plant washes (0.7.126, batch I6) ----------

           spec-materials 2.5 and 2.10: "wash" is the raw coal a Coal
           Preparation Plant washes a month at nameplate, read from the file
           like every field (compared above, json against the twin); the plant
           buys and makes no good of its own - its coal is Coal Mining's flow
           (sectors.CoalMining.flow()) - and no other building washes any. */
        System.out.println("\n--- the raw coal a preparation plant washes (0.7.126) ---");
        java.util.Map<Integer, Double> washers = new java.util.TreeMap<>();
        for (BuildingsTemplate t : data) if (t.getWash() != 0) washers.put(t.getId(), t.getWash());
        BuildingsTemplate plant = byId(data, ham.citybuildersim.sectors.CoalMining.PREPARATION_PLANT);
        assertTrue("one building washes raw coal, the Coal Preparation Plant: 500,000 t a month (the study's 3.3), buying and making no"
                        + " good of its own: " + washers,
                washers.equals(java.util.Map.of(ham.citybuildersim.sectors.CoalMining.PREPARATION_PLANT, 500000.0))
                        && plant.goodsMade().isEmpty() && plant.goodsUsed().isEmpty()
                        && Sectors.COAL_MINING.equals(plant.getSector()));

        /* ---------- and every profession has exactly one school ----------

           A job type gated by a school nobody can build is a post that can
           never be filled by a resident, which looks identical to a balance
           problem. Two schools licensing the same profession is the other
           half: harmless today, and the shape of a copy-paste. */
        boolean licences = true;
        for (EducationType type : EducationType.values()) {
            if (!type.isProfessional()) continue;
            int schools = 0;
            for (BuildingsTemplate t : data) if (t.getTeaches() == type) schools++;
            if (schools != 1) {
                licences = false;
                System.out.println("  " + type + " licenses " + type.licenses()
                        + " and has " + schools + " schools");
            }
        }
        assertTrue("every gated profession has exactly one school", licences);

        /* ---------- every list of recipes is one the model can run (R1c) ----------

           A template may carry "recipes" (Recipe; research-design 2.1). The catalogue refuses a list with no default or two, and one that needs two
           pieces, so that what reaches here has one default and at most one recipe piece; what only the file can get wrong is a list with nothing
           a 1900 city can run without the piece (a part would have nothing to run and fall back on a default that needs it). A recipe may make or use a
           good its sector does not declare: the sector declares it when a template first runs the recipe (Sector.declareRecipeGoods()). */
        System.out.println("\n--- recipes ---");
        int lists = 0;
        boolean recipesOk = true;
        for (BuildingsTemplate t : data) {
            if (!t.hasRecipeChoice()) continue;
            lists++;
            int defaults = 0;
            boolean knownWithoutPiece = false;
            java.util.Set<String> pieces = new java.util.HashSet<>();
            for (Recipe r : t.getRecipes()) {
                if (r.isDefault()) defaults++;
                if (r.knownIn(1900) && r.getNeedsEquipment() == null) knownWithoutPiece = true;
                if (r.getNeedsEquipment() != null) {
                    pieces.add(r.getNeedsEquipment());
                    if (t.getEquipment(r.getNeedsEquipment()) == null) {
                        recipesOk = false;
                        System.out.println("  " + t.getName() + " recipe " + r.getId() + " needs " + r.getNeedsEquipment() + ", which it does not carry");
                    }
                }
            }
            if (defaults != 1 || pieces.size() > 1 || !knownWithoutPiece) {
                recipesOk = false;
                System.out.println("  " + t.getName() + ": " + defaults + " defaults, " + pieces.size() + " recipe pieces, a recipe known in 1900 that needs no piece: " + knownWithoutPiece);
            }
        }
        assertTrue("every list of recipes (" + lists + " in the file) has one default, at most one recipe piece, and a way to run in 1900 with no piece",
                recipesOk);

        /* ---------- ids are unique, which the saves depend on ---------- */
        System.out.println("\n--- ids ---");
        boolean unique = true;
        for (int i = 0; i < data.size(); i++) {
            for (int j = i + 1; j < data.size(); j++) {
                if (data.get(i).getId() == data.get(j).getId()) {
                    unique = false;
                    System.out.println("  duplicate id " + data.get(i).getId());
                }
            }
        }
        assertTrue("every id is unique", unique);

        /* ---------- the manager actually uses the file ---------- */
        System.out.println("\n--- BuildingManager uses the catalog ---");
        BuildingManager live = new BuildingManager();
        live.initializeTemplates();
        assertTrue("initializeTemplates() produced the same count",
                live.getTemplates().size() == code.size());
        assertTrue("lookup by id still works",
                live.getTemplate(10) != null
                        && "Water Treatment Plant".equals(live.getTemplate(10).getName()));
        assertTrue("lookup by name still works",
                live.getTemplateByName("House") != null);

        /* ---------- what each looks like ---------- */
        look(data);
        sectorIcons();

        System.out.println(fails == 0
                ? "\nbuildings.json matches the built-in definitions exactly."
                : "\n" + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    /** Every sector its own icon on the Sectors list (UX21): a new sector without a line in Icons.ofSector falls to the generic one and is red here, and so is one that wears another sector's. */
    static void sectorIcons() {
        System.out.println("\n--- every sector its own icon (UX21) ---");
        Sectors sectors = new Sectors(new BuildingManager(), new Markets());
        Map<String, List<String>> byPath = new LinkedHashMap<>();
        List<String> bare = new ArrayList<>();
        for (String key : Sectors.KEYS) {
            String icon = Icons.ofSector(sectors.byKey(key));
            if (icon == null || icon.isBlank() || icon.equals(Icons.SECTOR)) bare.add(key);
            byPath.computeIfAbsent(String.valueOf(icon), k -> new ArrayList<>()).add(key);
        }
        List<String> clashes = new ArrayList<>();
        for (List<String> keys : byPath.values()) {
            if (keys.size() < 2) continue;
            for (int i = 0; i < keys.size(); i++) {
                for (int j = i + 1; j < keys.size(); j++) clashes.add(keys.get(i) + " & " + keys.get(j));
            }
        }
        if (!bare.isEmpty()) System.out.println("  on the generic Icons.SECTOR: " + bare);
        if (!clashes.isEmpty()) System.out.println("  one path: " + clashes);
        assertTrue("none of the " + Sectors.KEYS.length + " sectors wears the generic icon" + (bare.isEmpty() ? "" : ": " + bare), bare.isEmpty());
        assertTrue("no two sectors wear one path" + (clashes.isEmpty() ? "" : ": " + clashes), clashes.isEmpty());
    }

    /* =====================================================================
       THE ICON AND THE COLOUR (UX6, 2026-11-30)

       What a building looks like is BuildingLook's, read off the catalogue
       here because the catalogue is what a new building is added to. The
       paths are read by JavaFX's own reader of SVGPath's content, which
       throws on what SVGPath would log and leave undrawn; no window and no
       toolkit, so it costs the harness nothing.
       ===================================================================== */

    /** How light a colour is against a ground, at the least, to be a line or an icon's stroke (WCAG's ratio; the chart lines' rule). */
    static final double LEGIBLE = 4;

    /** How far apart two families' own colours stand, in hundredths of OKLab: told apart side by side, with their groups' names beside them. */
    static final double FAMILIES_APART = 6;

    /** How far from a verdict every building's colour stands, in hundredths of OKLab. */
    static final double FROM_A_VERDICT = 5;

    /** How much lighter each step of a family is than the one before, in hundredths of OKLab's lightness. */
    static final double STEP = 4.5;

    /** How many pixels of ink two kinds' icons differ by at 20 px, of the hundred or so each draws. */
    static final double TELL_APART = 12;

    static void look(List<BuildingsTemplate> data) {
        System.out.println("\n--- the icon and the colour ---");
        Map<Integer, String> listed = BuildingLook.listed();
        Map<String, String> bases = BuildingLook.bases();

        // every building has both
        int bare = 0;
        for (BuildingsTemplate t : data) {
            var look = BuildingLook.of(t);
            if (look.icon() == null || look.icon().isBlank() || look.colour() == null || !look.colour().matches("#[0-9a-f]{6}")) {
                bare++;
                System.out.println("  " + t.getId() + " " + t.getName() + ": " + look);
            }
        }
        assertTrue("every building in the file has an icon and a colour", bare == 0);

        // no two of a group share both
        Map<String, BuildingsTemplate> seen = new HashMap<>();
        int shared = 0;
        for (BuildingsTemplate t : data) {
            BuildingsTemplate other = seen.put(BuildCard.group(t) + "|" + BuildingLook.of(t), t);
            if (other == null) continue;
            shared++;
            System.out.println("  " + other.getId() + " " + other.getName() + " and " + t.getId() + " " + t.getName() + " share their icon and their colour in "
                    + BuildCard.group(t) + ": the new one's line in BuildingLook's table is owed");
        }
        assertTrue("no two kinds of a group share both", shared == 0);

        // the table's own lines
        Map<Integer, BuildingsTemplate> byId = new HashMap<>();
        Set<String> groups = new LinkedHashSet<>();
        for (BuildingsTemplate t : data) {
            byId.put(t.getId(), t);
            groups.add(BuildCard.group(t));
        }
        int strange = 0;
        for (var e : listed.entrySet()) {
            BuildingsTemplate t = byId.get(e.getKey());
            String line = e.getValue();
            boolean home = t != null && (line.equals(BuildCard.group(t))
                    || "Schools".equals(line) && BuildAdvice.EDUCATION.equals(BuildAdvice.categoryOf(t).name()));
            if (home) continue;
            strange++;
            System.out.println("  the table's " + e.getKey() + " under " + line + ": " + (t == null ? "no such building" : t.getName() + ", which is compared under " + BuildCard.group(t)));
        }
        assertTrue("the table's " + listed.size() + " kinds are buildings of the file, each under its own group", strange == 0);
        Map<String, Integer> worn = new HashMap<>();
        int twice = 0;
        for (int id : listed.keySet()) {
            if (!byId.containsKey(id)) continue;
            Integer other = worn.put(BuildingLook.icon(byId.get(id)), id);
            if (other == null) continue;
            twice++;
            System.out.println("  " + other + " and " + id + " wear one icon");
        }
        assertTrue("no two kinds of the table wear one icon, whatever their groups", twice == 0);

        // the families hold Industry's groups, each once
        List<String> gathered = new ArrayList<>();
        for (var f : BuildingLook.Family.values()) gathered.addAll(f.groups());
        Set<String> industry = new TreeSet<>();
        for (BuildingsTemplate t : data) if (BuildAdvice.INDUSTRY.equals(BuildAdvice.categoryOf(t).name())) industry.add(BuildCard.group(t));
        assertTrue("Industry's " + industry.size() + " groups are each in one family, and the families hold no other",
                gathered.size() == industry.size() && new TreeSet<>(gathered).equals(industry));
        boolean sides = true;
        for (BuildingsTemplate t : data) {
            var f = BuildingLook.family(t);
            if (industry.contains(BuildCard.group(t))) sides &= f.groups().contains(BuildCard.group(t));
            else sides &= f == (BuildAdvice.categoryOf(t).cityBuilds() ? BuildingLook.Family.CITY : BuildingLook.Family.MARKET);
        }
        assertTrue("...and every other building is the city's or the market's, by who builds its category", sides);

        // a building the table has no line for: the same catalogue under ids nobody has
        int lost = 0;
        List<BuildingsTemplate> strangers = new BuildingCatalog().load();
        for (BuildingsTemplate t : strangers) {
            t.setId(t.getId() + 100000);
            String group = BuildCard.group(t);
            String expected = bases.containsKey(group) ? bases.get(group) : Icons.ofCategory(BuildAdvice.categoryOf(t).name());
            var look = BuildingLook.of(t);
            if (!look.icon().equals(expected) || !look.colour().equals(BuildingLook.family(t).colour())
                    || look.icon().equals(Icons.OVERVIEW)) {
                lost++;
                System.out.println("  " + t.getName() + " under an id of its own, in " + group + ": " + look);
            }
        }
        assertTrue("a building the table has no line for gets its group's base glyph and its family's colour", lost == 0 && !strangers.isEmpty());
        Set<String> unlined = new TreeSet<>(groups);
        unlined.removeAll(bases.keySet());
        for (BuildingsTemplate t : data) if (BuildAdvice.EDUCATION.equals(BuildAdvice.categoryOf(t).name())) unlined.remove(BuildCard.group(t));
        assertTrue("every group has a base glyph (a school's is its category's)" + (unlined.isEmpty() ? "" : ": not " + unlined), unlined.isEmpty());

        // the paths
        Map<String, String> paths = new LinkedHashMap<>();
        for (BuildingsTemplate t : data) paths.putIfAbsent(BuildingLook.icon(t), t.getId() + " " + t.getName());
        for (var e : bases.entrySet()) paths.putIfAbsent(e.getValue(), e.getKey() + "'s base glyph");
        int unread = 0, outside = 0;
        for (var e : paths.entrySet()) {
            List<double[]> strokes = strokes(e.getKey());
            if (strokes == null) {
                unread++;
                System.out.println("  " + e.getValue() + ": SVGPath cannot read " + e.getKey());
                continue;
            }
            double[] b = box(strokes);
            if (b[0] >= 1 - 1e-3 && b[1] >= 1 - 1e-3 && b[2] <= 23 + 1e-3 && b[3] <= 23 + 1e-3 && Math.max(b[2] - b[0], b[3] - b[1]) >= 12) continue;
            outside++;
            System.out.printf("  %s: drawn over %.2f..%.2f by %.2f..%.2f%n", e.getValue(), b[0], b[2], b[1], b[3]);
        }
        assertTrue("every path (" + paths.size() + ") reads as SVGPath's content does", unread == 0);
        assertTrue("...and lies on the 24 by 24 grid with its stroke, filling half of it or more", outside == 0);
        int moved = 0;
        for (var e : paths.entrySet()) {
            List<double[]> whole = strokes(e.getKey()), smaller = strokes(Icons.placed(e.getKey(), .5, 3, -1));
            if (whole == null) continue;
            boolean same = smaller != null && !whole.isEmpty();
            if (same) {
                double[] was = box(whole), is = box(smaller);
                for (int i = 0; i < 4; i++) same &= Math.abs(is[i] - (was[i] * .5 + (i % 2 == 0 ? 3 : -1))) < .02;
            }
            if (same) continue;
            moved++;
            System.out.println("  " + e.getValue() + " at half its size and moved: " + Icons.placed(e.getKey(), .5, 3, -1));
        }
        assertTrue("every outline made smaller and moved (Icons.placed) is the same outline, smaller and moved", moved == 0);

        // told apart at 20 px
        Map<String, Map<String, float[]>> drawn = new LinkedHashMap<>();
        for (BuildingsTemplate t : data) {
            List<double[]> strokes = strokes(BuildingLook.icon(t));
            if (strokes != null) drawn.computeIfAbsent(BuildCard.group(t), k -> new LinkedHashMap<>()).put(t.getName(), ink(strokes));
        }
        double nearest = Double.MAX_VALUE;
        String pair = "";
        for (var group : drawn.values()) {
            List<String> names = new ArrayList<>(group.keySet());
            for (int i = 0; i < names.size(); i++) for (int j = i + 1; j < names.size(); j++) {
                double d = 0;
                float[] a = group.get(names.get(i)), b = group.get(names.get(j));
                for (int p = 0; p < a.length; p++) d += Math.abs(a[p] - b[p]);
                if (d < nearest) {
                    nearest = d;
                    pair = names.get(i) + " and " + names.get(j);
                }
            }
        }
        System.out.printf("  the nearest pair at 20 px: %s, %.1f pixels of ink apart%n", pair, nearest);
        assertTrue("any two kinds of a group differ at 20 px by " + (int) TELL_APART + " pixels of ink or more", nearest >= TELL_APART);

        // the colours
        int faint = 0, loud = 0, flat = 0, near = 0;
        var families = BuildingLook.Family.values();
        for (var f : families) {
            double before = -1;
            for (String c : f.steps()) {
                for (String ground : new String[] {Palette.PANEL, Palette.RAISED}) {
                    if (contrast(c, ground) >= LEGIBLE) continue;
                    faint++;
                    System.out.printf("  %s's %s on %s: %.2f to 1%n", f, c, ground, contrast(c, ground));
                }
                for (String verdict : new String[] {Palette.GOOD, Palette.WARN, Palette.BAD}) {
                    if (apart(c, verdict) >= FROM_A_VERDICT) continue;
                    loud++;
                    System.out.printf("  %s's %s and the verdict %s: %.1f apart%n", f, c, verdict, apart(c, verdict));
                }
                double light = 100 * oklab(c)[0];
                if (light - before < STEP && before >= 0) {
                    flat++;
                    System.out.printf("  %s's %s is %.1f lighter than the step before%n", f, c, light - before);
                }
                before = light;
            }
            for (var g : families) {
                if (g.ordinal() <= f.ordinal() || apart(f.colour(), g.colour()) >= FAMILIES_APART) continue;
                near++;
                System.out.printf("  %s and %s: %.1f apart%n", f, g, apart(f.colour(), g.colour()));
            }
        }
        assertTrue("every colour is legible on the panel and on a raised block (" + (int) LEGIBLE + " to 1)", faint == 0);
        assertTrue("...none is near a verdict's", loud == 0);
        assertTrue("...each family's steps lighten one by one", flat == 0);
        assertTrue("...and the families' own colours tell apart", near == 0);
        boolean own = true;
        for (BuildingsTemplate t : data) own &= BuildingLook.family(t).steps().contains(BuildingLook.colour(t));
        assertTrue("every building's colour is one of its family's steps", own);
    }

    /** An SVG path's strokes as JavaFX reads them, each a straight piece from (x, y) to (x, y), its curves flattened to a hundredth of the grid; null for one SVGPath cannot read. */
    static List<double[]> strokes(String path) {
        com.sun.javafx.geom.Path2D read = new com.sun.javafx.geom.Path2D();
        try {
            read.appendSVGPath(path);
        } catch (RuntimeException unreadable) {
            return null;
        }
        List<double[]> out = new ArrayList<>();
        float[] to = new float[6];
        double x = 0, y = 0, startX = 0, startY = 0;
        for (var i = read.getPathIterator(null, .01f); !i.isDone(); i.next()) {
            int kind = i.currentSegment(to);
            double toX = kind == com.sun.javafx.geom.PathIterator.SEG_CLOSE ? startX : to[0];
            double toY = kind == com.sun.javafx.geom.PathIterator.SEG_CLOSE ? startY : to[1];
            if (kind == com.sun.javafx.geom.PathIterator.SEG_MOVETO) {
                startX = toX;
                startY = toY;
            } else out.add(new double[] {x, y, toX, toY});
            x = toX;
            y = toY;
        }
        return out;
    }

    /** The box an outline's strokes lie in: its left, top, right and bottom. */
    static double[] box(List<double[]> strokes) {
        double[] b = {Double.MAX_VALUE, Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
        for (double[] s : strokes) for (int end = 0; end < 4; end += 2) {
            b[0] = Math.min(b[0], s[end]);
            b[1] = Math.min(b[1], s[end + 1]);
            b[2] = Math.max(b[2], s[end]);
            b[3] = Math.max(b[3], s[end + 1]);
        }
        return b;
    }

    /** The ink of an outline at 20 px, two units wide with round ends as Pieces.icon strokes it: each pixel's part covered, at nine points a pixel. */
    static float[] ink(List<double[]> strokes) {
        boolean[] on = new boolean[3600];
        for (double[] s : strokes) {
            double dx = s[2] - s[0], dy = s[3] - s[1], length = dx * dx + dy * dy;
            int left = (int) ((Math.min(s[0], s[2]) - 1) * 2.5), right = (int) ((Math.max(s[0], s[2]) + 1) * 2.5);
            int top = (int) ((Math.min(s[1], s[3]) - 1) * 2.5), bottom = (int) ((Math.max(s[1], s[3]) + 1) * 2.5);
            for (int py = Math.max(0, top); py <= Math.min(59, bottom); py++) for (int px = Math.max(0, left); px <= Math.min(59, right); px++) {
                double x = (px + .5) / 2.5 - s[0], y = (py + .5) / 2.5 - s[1];
                double along = length == 0 ? 0 : Math.max(0, Math.min(1, (x * dx + y * dy) / length));
                if ((x - along * dx) * (x - along * dx) + (y - along * dy) * (y - along * dy) <= 1) on[py * 60 + px] = true;
            }
        }
        float[] out = new float[400];
        for (int i = 0; i < on.length; i++) if (on[i]) out[i / 60 / 3 * 20 + i % 60 / 3] += 1 / 9f;
        return out;
    }

    /** A colour's red, green and blue, as light and not as the byte. */
    static double[] light(String colour) {
        double[] out = new double[3];
        for (int i = 0; i < 3; i++) {
            double c = Integer.parseInt(colour.substring(1 + 2 * i, 3 + 2 * i), 16) / 255.0;
            out[i] = c <= .04045 ? c / 12.92 : Math.pow((c + .055) / 1.055, 2.4);
        }
        return out;
    }

    /** WCAG's contrast of two colours, from 1 to 21. */
    static double contrast(String a, String b) {
        double[] x = light(a), y = light(b);
        double m = .2126 * x[0] + .7152 * x[1] + .0722 * x[2] + .05, n = .2126 * y[0] + .7152 * y[1] + .0722 * y[2] + .05;
        return Math.max(m, n) / Math.min(m, n);
    }

    /** A colour in OKLab: its lightness from 0 to 1, and its two axes of hue. */
    static double[] oklab(String colour) {
        double[] c = light(colour);
        double l = Math.cbrt(.4122214708 * c[0] + .5363325363 * c[1] + .0514459929 * c[2]);
        double m = Math.cbrt(.2119034982 * c[0] + .6806995451 * c[1] + .1073969566 * c[2]);
        double s = Math.cbrt(.0883024619 * c[0] + .2817188376 * c[1] + .6299787005 * c[2]);
        return new double[] {.2104542553 * l + .7936177850 * m - .0040720468 * s,
                1.9779984951 * l - 2.4285922050 * m + .4505937099 * s, .0259040371 * l + .7827717662 * m - .8086757660 * s};
    }

    /** How far apart two colours look, in hundredths of OKLab. */
    static double apart(String a, String b) {
        double[] x = oklab(a), y = oklab(b);
        return 100 * Math.sqrt((x[0] - y[0]) * (x[0] - y[0]) + (x[1] - y[1]) * (x[1] - y[1]) + (x[2] - y[2]) * (x[2] - y[2]));
    }
}
