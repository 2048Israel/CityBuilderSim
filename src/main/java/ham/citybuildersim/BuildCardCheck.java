package ham.citybuildersim;

import ham.citybuildersim.sectors.CoalMining;
import ham.citybuildersim.sectors.CopperMining;
import ham.citybuildersim.sectors.CopperRefining;
import ham.citybuildersim.sectors.ExtractionSector;
import ham.citybuildersim.sectors.Forestry;
import ham.citybuildersim.sectors.HeavyIndustry;
import ham.citybuildersim.sectors.Mining;
import ham.citybuildersim.sectors.ProcessingSector;
import ham.citybuildersim.sectors.Quarrying;
import ham.citybuildersim.sectors.SpreadPlanner;
import ham.citybuildersim.sectors.WoodProducts;
import ham.citybuildersim.ui.BuildTiles;
import ham.citybuildersim.ui.BuildingLook;

import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * The build card (0.7.25): BuildCard's figures for every building in
 * buildings.json (143 since FR3, the Bulk Berth) held to
 * the model's own reads - the quote, the land, the staffing tests, the
 * markets, the investors' words and their gates - in a played city.
 *
 * WHY. The card is what a player reads before spending the treasury on a
 * building, and since 0.7.25 every card carries figures the model never
 * printed before: a price per resident or per thousand meals, a maker's
 * value added, land per unit, the investors' word and the first gate this
 * building fails for them. A bar that divided by the wrong figure, a tag on
 * a card that is not the best, an investors' line that claimed an order on
 * site nobody placed, or a "this one:" that named a gate the building
 * passes would be a confident wrong answer on the screen that spends. The
 * screen is checked by eye; this holds what it is drawn from.
 *
 * What this has to prove:
 *   1. EVERY BUILDING HAS A CARD: each of the catalogue's buildings sits in
 *      a group on its category's page - a market building on exactly one -
 *      with a unit above zero or the "adds nothing" state.
 *   2. THE HERO AND THE BARS ARE THE MODEL'S: the hero's figure is the
 *      template's own; bar 1 is the quote at one over the unit, to the bit;
 *      bar 2 is land per unit, the posts the city likely cannot fill per
 *      10,000 served, or the share of an office's posts it could not staff;
 *      value added is the market's prices on what one makes and uses; the
 *      running cost is the upkeep and the filled posts at today's wages.
 *   3. THE TAGS: only the strict best on a bar, only in a group of two or
 *      more, and never in a group of one.
 *   4. THE NOTES: each group's note reads the sector's own figures.
 *   5. THE INVESTORS' LINE: "on site" exactly when an investor's order with
 *      value is on the site (a fixture order by Luxury Retail), not for the
 *      city's own; the word is Game.getLastInvestment() under the slot the
 *      month files it in, the bank's under "Bank"; and after a load, the
 *      bank's planner sees the bank (the load-path fix of 0.7.25).
 *   6. THE GATES: each "this one:" gate caused by a fixture - no deposit,
 *      nobody licensed, a building the city could not staff, no land, a
 *      loss in the investors' estimate - and none for one that passes them.
 *   7. THE VERDICT: the quote line's verdict in buildStack()'s order, and
 *      for each refusal the same answer buildStack() gives.
 *   8. THE WORD'S KIND (0.7.30): every sector's word in the town has a kind
 *      that is not OTHER; an example of every phrase gets its kind, matched
 *      as whole words and in WordKind's order; and a sector's investors are
 *      its own buildings' lines, its word, and "building" while investors
 *      have an order on site.
 *   9. A RUN OF ORDERS (0.7.40): Build's funding page is sized to a run -
 *      its invoice, each order priced on the yard the ones before it leave,
 *      is what placing them in turn charges, to the bit, and more than the
 *      orders quoted alone when the yard covers part; the gap is that less
 *      the cash, an overdraft in full; and the run is walked as buildStack()
 *      checks it - an order short of ground once the ones before it have
 *      theirs, of a deposit or of licences stops it, with buildStack()'s own
 *      answer there.
 *   10. SERVED (0.7.41): every Build ring and NEEDS YOU row that is a
 *       supply against a demand reads supply over demand, unclamped - each
 *       row its owner's getter, to the bit - and CityNeeds' one verdict on
 *       it is NEEDS YOU's own lines turned over: the same colour as the
 *       row's level wherever the row is listed and nothing is on the way, a
 *       tick only at 100% or more, and Jerus's case - general care at 90%,
 *       off the list - amber and "short", shown on Build's tile before its
 *       tick.
 *   11. THE INTEREST ON ITS WHOLE COST (0.7.122): the gate after the loss
 *       is consider()'s brake - PROFIT_OVER_INTEREST times a month's
 *       interest on the whole cost at the rate the order would be judged at
 *       (Game.interestTest()). Every market building the town's investors
 *       would ask it gets the answer consider()'s own search gives an order
 *       of one (Game.sliceFor()), and a landlord's home, which the mortgage
 *       lender decides, has no such gate; a Bakery paid for from its till,
 *       earning over nothing but under its interest at a raised prime, fails
 *       it with the test's own figures and consider() refuses it, and at
 *       today's prime passes it and consider() builds it; a loss fails it
 *       behind the loss; and under a borrowing ban it fails in the ban's
 *       words.
 *   12. THE MATERIALS' CARDS (0.7.142): every materials building - the nine
 *       industries' - is weighed by the rule its sector orders by, to the
 *       bit: a works by its sector's own appraisal (its whole cost with its
 *       vans, the planner's bar, its first gate and its words), a mine,
 *       quarry or washing plant as its plan weighs one, a crew under E, a
 *       planted stand not at all; on three hematite sites by fiat an Iron
 *       Mine fits and a Large Open-Pit Mine and a magnetite works do not, in
 *       the plan's words, each resource named by its type; a Quarry on
 *       limestone makes limestone; a Pelletising Plant on imported ore fails
 *       the money gate and the card's "this one:" is the planner's; a Blast
 *       Furnace's, an Oxygen Steel Shop's and a Pulp Mill's own power are the
 *       template's at the tariff; a Scrap Yard standing buys the city's old
 *       steel at Iron & Steel's price, refused for want of it, and a Scrap
 *       Copper Refinery its copper; every good goes to the sectors whose
 *       buildings use it - the smelter's acid to the leach plants - or ships,
 *       and each of the nine pages says so; on a forest town E's refusal is
 *       Forestry's plan's own words, and its room what E allows; and the
 *       land office's hover by type adds up to every offer's fields, an
 *       offer on each copper type's nearest field all of that type; and
 *       Build's field payback fills a magnetite field with magnetite works,
 *       a hematite field under twenty sites with Iron Mines at the old
 *       rule's figure to the bit.
 *
 *   13. A BERTH'S PAYBACK, THE OWNER AND THE DEPOT'S LINE (FR4): a sea
 *       terminal's card has a payback and no other building's does, and it
 *       is the advice's own - the card says it pays back exactly when
 *       BuildAdvice.portTerminal() would order it, on the same uncovered
 *       tonnes (a berth on site counted), through the dues' break-even, the
 *       dial and the berths standing; its dues rate is the port dues' own
 *       (PortDivision.duesRateOf() once the berth stands), its years the
 *       price over a year's dues less its upkeep, and more tonnes carried
 *       mean fewer years; a kind with no cargo says no payback with no
 *       NaN in any figure it prints; Freight's rail and depot cards are
 *       owned by Freight, and the Truck Depot's line is Haulage's own - the
 *       trucks, the room, the trucks past it, and whether Freight would
 *       order one now.
 *
 *   14. THE LANDLORDS' CARD, THE LENDER'S TEST (I13-L): a landlord's home
 *       is not asked the INTEREST gate, the mortgage lender's test decides
 *       it, and the card asks that as its last gate (LENDER) through
 *       Game.lenderTest(), the call the order makes: only a landlord's home
 *       has the gate; a home the lender refuses on its rent, at a raised
 *       insured rate, fails the card in the lender's words with the test's
 *       own figures and the order, run with the card's funds, is declined
 *       in the same coverage; a home short of the down payment fails it for
 *       that and the order holds; and the same home at today's rate passes
 *       the card and the order builds it on a mortgage.
 *
 *   15. ONE HOUSING FORECAST A READING (KT3): the landlords' homes weighed
 *       together (their Investors page's list, the statement's every gate)
 *       are read on one housing forecast and one home on one, not on three
 *       each; a page's cards are handed one, and no other building reads
 *       any; each home's estimate, rent, gate and lender's answer is to the
 *       bit what it says alone on forecasts of its own; and nothing is kept:
 *       an ask moved, an order on the site, a month played, and the next
 *       reading is the bare one again. An order's rent is read at each size
 *       the lender is shown, and one the lender passes is bought on one
 *       forecast, the lender's.
 *
 *   16. THE PAGE'S TILES (UX7): every kind of every page is one tile, in
 *       its group by BuildCard's heading and its family by BuildingLook's,
 *       Industry's groups in its five families and every other page in one;
 *       a tile's counts are the manager's by the kind's one owner, and a
 *       fold's the sum of its tiles'; of a kind both have ordered, what is on
 *       site is told apart by who pays and what stands is its owner's; a
 *       tile's warning is its investors' estimate at nothing or less, and no
 *       loser is starred: the star is the cheapest of those that pay; a
 *       group's supply line is its note's two figures, a mine's its ore's;
 *       each filter shows exactly its own and says how many, and each sort
 *       orders the tiles in their groups, losing none, the families in
 *       their own order.
 *
 * Every fixture causes its condition.
 */
public class BuildCardCheck {

    static int fails = 0;
    static PrintStream out;
    static PrintStream quiet;

    static void assertTrue(String label, boolean ok) {
        if (!ok) fails++;
        out.printf("%-96s %s%n", label, ok ? "OK" : "FAIL");
    }

    static void report(String label, boolean ok, String detail) {
        if (!ok) fails++;
        out.printf("%-96s %s  %s%n", label, ok ? "OK" : "FAIL", detail);
    }

    static void bits(String label, double actual, double expected) {
        boolean ok = Double.doubleToLongBits(actual) == Double.doubleToLongBits(expected);
        if (!ok) fails++;
        out.printf("%-96s %s  %s against %s%n", label, ok ? "OK" : "FAIL", actual, expected);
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
     * A played town with workers to spare: the founding, then a bank, shops,
     * two bakeries, eight hundred houses, the three basic schools and a college,
     * builders, roads, a clinic, police, power, water and one rail spur
     * standing - and no Institute of Technology, so nobody holds an
     * engineering licence - with land to spare, played two years with every
     * sector held, so no investor's order takes up the people the houses
     * bring (Measured: about 2,400 people, 300 of them out of work. On RES3's
     * typed rents a House holds fewer, and six hundred held 1,784 people and
     * none out of work, every card failing its staffing first; eight hundred
     * hold 2,107 and 71, RES3c 2026-11-25.) Then
     * saved and loaded, which lets every sector go again (a hold is a
     * fixture's, not the city's, and is not saved), and played one month, so
     * each sector has a word for the month - the first month after a load,
     * the one the bank's planner used to spend with no bank.
     */
    static Game town(Path root, String name) {
        GameFiles files = new GameFiles(root.resolve(name), root.resolve(name + "-no-legacy"));
        Game built = new Game(files);
        quietly(() -> {
            built.run();
            built.setCashForTest(Founding.WEALTHY_CASH);
            built.getLandManager().setOwnedSqFt(built.getLandManager().getOwnedSqFt() + 80_000_000L);
            for (Sector s : built.getSectors().all()) built.getBusinessInvestment().holdSector(s.key());
            for (String[] w : new String[][] {
                    { "Industrial Bakery", "2" }, { "Coal Power Plant", "1" }, { "Water Treatment Plant", "1" },
                    { "Commercial Bank", "1" }, { "Convenience Store", "6" }, { "House", "800" },
                    { "Elementary School", "1" }, { "Middle School", "1" }, { "High School", "1" },
                    { "Community College", "1" }, { "Construction Depot", "3" }, { "Paved Road", "2" },
                    { "Walk-in Clinic", "1" }, { "Police Station", "1" }, { "Rail Spur", "1" } }) {
                built.buildStack(template(built, w[0]), Integer.parseInt(w[1]), true);
            }
            built.simulateMonths(24);
            built.setCashForTest(Founding.WEALTHY_CASH);
            built.saveGame(10, "buildcardcheck town");
        });
        Game g = new Game(files);
        quietly(() -> {
            g.loadGameSave(10);
            g.simulateMonths(1);
        });
        return g;
    }

    private static void financingOnFoothill() {
        Game game = new Game(GameFiles.scratch("card-foothill-finance"));
        quietly(game::run);
        double dry = game.getCityLand().totalKm2(CityLand.DRY);
        game.getCityLand().setCentreRelief(new double[] {0, dry, 0, 0, 0});
        game.getLandManager().setAllocatedSqFt(0);
        BuildingsTemplate farm = game.getBuildingManager().getTemplateByName("Mixed Farm");
        var appraisal = BuildCard.appraise(game, farm);
        Game.BuildQuote invoice = game.quoteBuild(farm, 1);
        double required = invoice.total + invoice.plan().landCost();
        assertTrue("the investor's cost and funding split include the actual foothill invoice and land",
                invoice.prepCost > 0 && Math.abs(appraisal.cost() - required) <= 1e-8 * required
                        && Math.abs(appraisal.owners() + appraisal.own() + appraisal.borrowed() - required) <= 1e-8 * required);
    }

    public static void main(String[] args) throws Exception {
        Locale.setDefault(Locale.CANADA);
        out = System.out;
        quiet = new PrintStream(new OutputStream() { @Override public void write(int b) { } });
        financingOnFoothill();
        if (java.util.Arrays.asList(args).contains("foothill-finance")) System.exit(fails == 0 ? 0 : 1);
        Path root = TempDirs.create("buildcardcheck");

        Game g = town(root, "town");
        printTown(g);
        everyBuilding(g);
        heroAndBars(g);
        theTags(g);
        theNotes(g);
        theInvestors(root, g);
        theGates(g);
        theVerdict(g);
        theKinds(g);
        shortWords();
        theRun(g);
        theServed(g);
        theInterest(g);
        theMaterials(g, root);
        theBerthAndTheDepot(root, g);
        // 14 to 16 read a town of their own (HF1, 2026-12-05): section 9 leaves three Houses in the shared town's
        // pipeline, and a town that draws no newcomers has no tenant left for a fourth (theLender's premise line).
        // 16 follows 15 on it as it followed 15 before: its site is told apart by the units left on the contracts,
        // which the month 15 plays bills.
        Game lenderTown = town(root, "lender");
        theLender(lenderTown, g);
        theHomesOnOneForecast(lenderTown);
        theTiles(lenderTown);

        out.println(fails == 0 ? "\nAll checks passed." : "\n" + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    /** Every page's groups: the market's nine, and the city's five ring by ring. */
    static List<BuildCard.Group> allGroups(Game g) {
        List<BuildCard.Group> all = new ArrayList<>();
        for (BuildAdvice.Category c : BuildAdvice.categories()) {
            if (c.cityBuilds()) {
                for (BuildAdvice.Measure m : BuildAdvice.measuresOf(c.name())) all.addAll(BuildCard.groups(g, c.name(), m));
            } else {
                all.addAll(BuildCard.groups(g, c.name(), null));
            }
        }
        return all;
    }

    /** The town as the cards read it, for the record. */
    static void printTown(Game g) {
        out.printf("%n      the town: month %d, %,d people, cash %s, %,.0f sq ft free%n", g.getMonth(),
                g.getPopulationManager().getPopulation(), Formats.INSTANCE.amount(g.getCash()),
                g.getLandManager().getAvailableSqFt());
        for (BuildCard.Group gr : BuildCard.groups(g, BuildAdvice.INDUSTRY, null)) {
            for (BuildCard.Figures f : gr.cards()) {
                BuildCard.Investors i = BuildCard.investors(g, f.template());
                out.printf("      %-26s %-28s %s%,.0f%s · bar1 %.4g · bar2 %.4g · own %s%n", gr.title(),
                        f.template().getName(), f.verb(), f.figure(), f.words(), f.bar1(), f.bar2(),
                        i.own() == null ? "none" : i.own().kind());
            }
        }
    }

    /* ============================ 1. EVERY BUILDING HAS A CARD ============================ */

    static void everyBuilding(Game g) {
        out.println("\n--- 1. every building has a card: a group on its page, and a unit or \"adds nothing\" ---");
        Set<String> market = new HashSet<>(), city = new HashSet<>();
        int marketTwice = 0;
        boolean units = true, named = true;
        for (BuildAdvice.Category c : BuildAdvice.categories()) {
            List<BuildAdvice.Measure> ms = c.cityBuilds() ? BuildAdvice.measuresOf(c.name()) : java.util.Collections.singletonList(null);
            for (BuildAdvice.Measure m : ms) {
                for (BuildCard.Group gr : BuildCard.groups(g, c.name(), m)) {
                    named &= gr.title() != null && !gr.title().isEmpty();
                    for (BuildCard.Figures f : gr.cards()) {
                        String name = f.template().getName();
                        if (c.cityBuilds()) city.add(name);
                        else if (!market.add(name)) marketTwice++;
                        boolean ok = f.unit() > 0 || f.addsNothing();
                        if (!ok) out.println("      no unit: " + name);
                        units &= ok;
                        named &= BuildCard.group(f.template()) != null && !BuildCard.group(f.template()).isEmpty();
                    }
                }
            }
        }
        // ...every building the city knows: in a city founded today's way the catalogue less the near future's (R6b's call 1), which it never knows and no card shows,
        // and since PW2 less the power plants whose year has not come (Jerus's Q2: each from its since), shown on none either.
        int catalogue = 0, nearFuture = 0, notYet = 0;
        boolean nearOnNone = true;
        Set<String> every = new HashSet<>(market);
        every.addAll(city);
        for (BuildingsTemplate t : g.getBuildingManager().getTemplates()) {
            if (g.getBuildingManager().isTemplateKnown(t)) catalogue++;
            else if (ResearchCatalog.nearFuture(t.getSinceText())) { nearFuture++; nearOnNone &= !every.contains(t.getName()); }
            else if (t.getCategory() == BuildingType.ELECTRICITY && !t.knownAt(g.getMonth())) { notYet++; nearOnNone &= !every.contains(t.getName()); }
        }
        assertTrue("every building in the catalogue the city knows (" + catalogue + ") is on a card", every.size() == catalogue);
        assertTrue("...and the near future's (" + nearFuture + ") and the power plants not yet built anywhere (" + notYet + "), which the city does not know, on none",
                nearFuture > 0 && nearFuture + notYet == g.getBuildingManager().getTemplates().size() - catalogue && nearOnNone);
        assertTrue("...a market building on exactly one, in one group (" + market.size() + " market buildings)",
                marketTwice == 0 && market.size() + city.size() == catalogue);
        assertTrue("...and every card and group has a name", named);
        assertTrue("every card has a unit above zero, or reads \"adds nothing\"", units);
        // The market's groups are the design note's: Industry seven, Shops two - Industry nine since 0.7.62, the
        // wells' and the refinery's after the mines' - and since 0.7.85 (batch O8) oil storage after the refinery's,
        // the refiners' Tank Farm and the city's Strategic Reserve measured in tank room, as the filling stations
        // are their own group in litres (0.7.83) - and since 0.7.86 (batch O9) the ports after oil storage, the
        // city's sea terminals measured in their berths' tonnes (spec-oil 4: "plus Ports") - and since 0.7.91 (batch O10) the
        // oil at sea after the wells', the platforms measured in their wells' slots and the pipelines in kilometres.
        List<String> industry = new ArrayList<>(), shops = new ArrayList<>();
        for (BuildCard.Group gr : BuildCard.groups(g, BuildAdvice.INDUSTRY, null)) industry.add(gr.title());
        for (BuildCard.Group gr : BuildCard.groups(g, BuildAdvice.SHOPS, null)) shops.add(gr.title());
        // ...the mills' and the mines' named for their sectors since 0.7.120 (batch I3, Jerus's Q2): "Steel" and "Iron" until then.
        assertTrue("Industry groups follow owning sectors, including Gold Mining - Coal Mining's \"Coal\" since 0.7.126, Quarrying's \"Stone\" and Cement &"
                        + " Concrete's \"Cement\" since 0.7.131, copper's \"Copper\" since 0.7.133, Forestry's \"Wood\" since 0.7.138 - and"
                        + " oil storage (0.7.85), the ports (0.7.86) and the oil at sea's platforms and pipelines (0.7.91): " + industry,
                industry.equals(List.of("Food mills", "Food processing", "Iron & Steel", "Fabrication & machinery", "Iron Mining", "Coal",
                        "Stone", "Cement", "Copper", "Wood", "Oil", "Oil platforms", "Oil pipelines", "Refining", "Oil storage",
                        "Building materials", "Builders", Sectors.GOLD_MINING)));
        // ...less the ports (0.7.86) since FR4 (2026-10-19): the sea terminals and the Strategic Reserve are Infrastructure's, below.
        // ...and the Coal group (0.7.126, batch I6; spec-materials 4: "+ Coal, Copper, Stone, Wood, Cement"): Coal Mining's four.
        List<String> coal = new ArrayList<>();
        for (BuildCard.Group gr : BuildCard.groups(g, BuildAdvice.INDUSTRY, null)) {
            if (gr.title().equals("Coal")) for (BuildCard.Figures f : gr.cards()) coal.add(f.template().getName());
        }
        assertTrue("...the Coal group is Coal Mining's four, in the catalogue's order (0.7.126): " + coal,
                coal.equals(List.of("Surface Coal Mine", "Large Surface Mine", "Underground Coal Mine", "Coal Preparation Plant")));
        // ...and stone's two groups (0.7.131, batch I7; spec-materials 4): Quarrying's three, then Cement & Concrete's three.
        java.util.Map<String, List<String>> stone = new java.util.LinkedHashMap<>();
        for (BuildCard.Group gr : BuildCard.groups(g, BuildAdvice.INDUSTRY, null)) {
            if (!gr.title().equals("Stone") && !gr.title().equals("Cement")) continue;
            List<String> names = new ArrayList<>();
            for (BuildCard.Figures f : gr.cards()) names.add(f.template().getName());
            stone.put(gr.title(), names);
        }
        assertTrue("...the Stone group is Quarrying's three and the Cement group Cement & Concrete's three, in the catalogue's order"
                        + " (0.7.131): " + stone,
                stone.equals(java.util.Map.of("Stone", List.of("Quarry", "Large Quarry", "Dimension Stone Quarry"),
                        "Cement", List.of("Cement Plant", "Large Cement Plant", "Lime Kiln"))));
        // ...and copper's one group (0.7.133, batch I8; spec-materials 4's one word for the chain): Copper Mining's three and Copper
        // Refining's four together, the Wire & Cable Works with Manufacturing's.
        List<String> copper = new ArrayList<>(), fab = new ArrayList<>();
        for (BuildCard.Group gr : BuildCard.groups(g, BuildAdvice.INDUSTRY, null)) {
            if (gr.title().equals("Copper")) for (BuildCard.Figures f : gr.cards()) copper.add(f.template().getName());
            if (gr.title().equals("Fabrication & machinery")) for (BuildCard.Figures f : gr.cards()) fab.add(f.template().getName());
        }
        assertTrue("...the Copper group is Copper Mining's three and Copper Refining's four, in the catalogue's order, and the Wire & Cable"
                        + " Works sits with Manufacturing's (0.7.133): " + copper,
                copper.equals(List.of("Copper Mine & Mill", "Large Copper Mine", "Leach & SX-EW Plant", "Copper Smelter",
                        "Electrolytic Refinery", "Scrap Copper Refinery", "Rod Mill")) && fab.contains("Wire & Cable Works"));
        // ...and Forestry's one group (0.7.138, batch I9; spec-materials 4: "Wood" for Forestry): its two crews and its two
        // planted stands, in the catalogue's order - and since 0.7.140 (batch I10) Wood Products' six mills after them, the chain's
        // one word as copper's two sectors share theirs.
        List<String> wood = new ArrayList<>();
        for (BuildCard.Group gr : BuildCard.groups(g, BuildAdvice.INDUSTRY, null)) {
            if (gr.title().equals("Wood")) for (BuildCard.Figures f : gr.cards()) wood.add(f.template().getName());
        }
        assertTrue("...the Wood group is Forestry's four (0.7.138) and Wood Products' six (0.7.140), in the catalogue's order: " + wood,
                wood.equals(List.of("Logging Camp", "Harvesting Operation", "Tree Plantation", "Woodlot", "Sawmill", "Large Sawmill",
                        "Panel Mill", "Pulp Mill", "Paper Mill", "Wood Pellet Mill")));
        // ...the oil at sea (0.7.91): the wells' group the Oil Well and the Platform Well, the platforms' the jacket in its wells'
        // slots, the pipelines' a kilometre of pipe - all the investors'.
        java.util.Map<String, List<String>> oilGroups = new java.util.LinkedHashMap<>();
        boolean sea = true;
        for (BuildCard.Group gr : BuildCard.groups(g, BuildAdvice.INDUSTRY, null)) {
            if (!gr.title().startsWith("Oil") || gr.title().equals("Oil storage")) continue;
            List<String> names = new ArrayList<>();
            for (BuildCard.Figures f : gr.cards()) {
                names.add(f.template().getName());
                sea &= f.market() && !BuildCard.citys(f.template())
                        && (f.template().isPlatform() ? f.kind() == BuildCard.Kind.SLOTS && f.figure() == f.template().platformSlots()
                        : f.template().isPipeline() ? f.kind() == BuildCard.Kind.PIPE && f.figure() == 1
                        : f.kind() == BuildCard.Kind.MAKER);
            }
            oilGroups.put(gr.title(), names);
        }
        assertTrue("...the wells' group is the Oil Well and the Platform Well, makers both; the platforms' the Offshore Platform"
                + " in its wells' slots; the pipelines' the Crude Pipeline a kilometre: " + oilGroups,
                sea && oilGroups.equals(java.util.Map.of("Oil", List.of("Oil Well", "Platform Well"),
                        "Oil platforms", List.of("Offshore Platform"), "Oil pipelines", List.of("Crude Pipeline"))));
        // ...oil storage the Tank Farm and the Strategic Reserve, the reserve the city's alone (0.7.85).
        BuildCard.Group storage = null;
        for (BuildCard.Group gr : BuildCard.groups(g, BuildAdvice.INDUSTRY, null)) if (gr.title().equals("Oil storage")) storage = gr;
        List<String> stored = new ArrayList<>();
        boolean tanks = storage != null;
        if (storage != null) for (BuildCard.Figures f : storage.cards()) {
            stored.add(f.template().getName());
            tanks &= f.kind() == BuildCard.Kind.TANKS && f.market() == f.template().isOwnedBySector();
        }
        assertTrue("...oil storage is the refiners' Tank Farm alone since FR4, measured in tank room: the Strategic Reserve is"
                + " Infrastructure's, in its own group: " + stored, tanks && stored.equals(List.of("Tank Farm")));
        // ...the ports the sea terminals, the city's alone, measured in their berths' tonnes a year (0.7.86) - Infrastructure's
        // group since FR4 (2026-10-19), after the ring's, whichever ring is picked - and the Bulk Berth (FR3, 0.8.7) a fifth.
        List<String> berthed = new ArrayList<>(), reserved = new ArrayList<>(), spanned = new ArrayList<>(), titles = new ArrayList<>();
        boolean ports = false, reserve = false, bridges = false, inEveryRing = true;
        for (BuildAdvice.Measure ring : BuildAdvice.measuresOf(BuildAdvice.ROADS)) {
            List<String> ringTitles = new ArrayList<>();
            for (BuildCard.Group gr : BuildCard.groups(g, BuildAdvice.ROADS, ring)) ringTitles.add(gr.title());
            inEveryRing &= ringTitles.equals(List.of(ring.label(), "Ports", "Reserve", "Bridges"));
        }
        for (BuildCard.Group gr : BuildCard.groups(g, BuildAdvice.ROADS, null)) {
            titles.add(gr.title());
            if (gr.title().equals("Ports")) {
                ports = true;
                for (BuildCard.Figures f : gr.cards()) {
                    berthed.add(f.template().getName());
                    ports &= f.kind() == BuildCard.Kind.BERTHS && !f.market() && BuildCard.citys(f.template())
                            && f.figure() == f.template().berthTonnesAYear();
                }
            }
            // ...and (ET6) the long bridges, the city's alone, measured in the metres of deck they carry.
            if (gr.title().equals("Bridges")) {
                bridges = true;
                for (BuildCard.Figures f : gr.cards()) {
                    spanned.add(f.template().getName());
                    bridges &= f.kind() == BuildCard.Kind.BRIDGE && !f.market() && BuildCard.citys(f.template())
                            && f.figure() == BridgeWorks.deckWidthM(f.template().bridgeKind());
                }
            }
            if (gr.title().equals("Reserve")) {
                reserve = true;
                for (BuildCard.Figures f : gr.cards()) {
                    reserved.add(f.template().getName());
                    reserve &= f.kind() == BuildCard.Kind.TANKS && !f.market() && BuildCard.citys(f.template())
                            && StrategicReserve.isReserve(f.template());
                }
            }
        }
        assertTrue("Infrastructure's page is its ring's cards, then Ports, then Reserve, then (ET6) Bridges - whichever of the three rings is picked: " + titles,
                inEveryRing && titles.size() == 4 && titles.get(1).equals("Ports") && titles.get(2).equals("Reserve") && titles.get(3).equals("Bridges"));
        assertTrue("...the bridges are the Highway, Rail and Road Bridge (catalogue order), measured in the metres of deck they carry, built by the city alone: " + spanned,
                bridges && spanned.equals(List.of("Highway Bridge", "Rail Bridge", "Road Bridge")));
        assertTrue("...the ports are the Tanker Terminal, the Bulk Berth, the Bulk Terminal, the Container and General Cargo Terminals"
                + " (by kind of cargo, then size), measured in their berths' tonnes a year, built by the city alone: " + berthed,
                ports && berthed.equals(List.of("Tanker Terminal", "Bulk Berth", "Bulk Terminal", "Container Terminal",
                "General Cargo Terminal")));
        assertTrue("...the reserve the Strategic Reserve alone, measured in tank room, the city's: " + reserved,
                reserve && reserved.equals(List.of("Strategic Reserve")));
        // ...Freight's page (FR4; Rail until then): the rungs and the Rail Depot as Rail, the Truck Depot as Haulage (FR2's "Truck depots").
        java.util.Map<String, List<String>> freightGroups = new java.util.LinkedHashMap<>();
        boolean freightKinds = true;
        for (BuildCard.Group gr : BuildCard.groups(g, BuildAdvice.RAIL, null)) {
            List<String> names = new ArrayList<>();
            for (BuildCard.Figures f : gr.cards()) {
                names.add(f.template().getName());
                freightKinds &= f.market() && f.kind() == (gr.title().equals("Haulage") ? BuildCard.Kind.DEPOT : BuildCard.Kind.RAIL);
            }
            freightGroups.put(gr.title(), names);
        }
        assertTrue("Freight is Rail - the Rail Spur, the Freight Line, the Rail Terminal and the Rail Depot - and Haulage - the Truck"
                + " Depot - the investors' both: " + freightGroups, freightKinds && new ArrayList<>(freightGroups.keySet()).equals(List.of("Rail", "Haulage"))
                && freightGroups.get("Rail").equals(List.of("Rail Spur", "Freight Line", "Rail Terminal", "Rail Depot"))
                && freightGroups.get("Haulage").equals(List.of("Truck Depot")));
        List<String> vehicles = new ArrayList<>();
        for (BuildCard.Group gr : BuildCard.groups(g, BuildAdvice.VEHICLES, null)) for (BuildCard.Figures f : gr.cards()) vehicles.add(f.template().getName());
        assertTrue("...and Vehicles holds the Heavy Truck Plant: " + vehicles, vehicles.contains("Heavy Truck Plant"));
        // ...and the grocers' filling stations their own group since 0.7.83 (batch O6), measured in litres.
        assertTrue("Shops is the groceries, the filling stations (0.7.83) and the bank's branches: " + shops,
                shops.equals(List.of("Groceries", "Filling stations", "The bank's branches")));
    }

    /* ============================ 2. THE HERO AND THE BARS ============================ */

    static void heroAndBars(Game g) {
        out.println("\n--- 2. the hero and the bars are the model's: the quote, the land, the staffing, the markets ---");
        double[] fill = g.getPopulationManager().getJobFillRate();
        double[] wages = g.getPopulationManager().getWagesPerType();
        int cards = 0, makers = 0, offices = 0, labs = 0, cityCards = 0, landBars = 0, roadCards = 0, conversion = 0, washers = 0;
        int staffShortCards = 0;
        boolean hero = true, bar1 = true, bar2 = true, va = true, run = true, sticker = true, head = true;
        for (BuildCard.Group gr : allGroups(g)) {
            for (BuildCard.Figures f : gr.cards()) {
                cards++;
                BuildingsTemplate t = f.template();
                Game.BuildQuote q = g.quoteBuild(t, 1);
                sticker &= f.price() == q.total && f.sticker() == q.sticker;
                BuildingsStacks st = g.getBuildingManager().getStack(t);
                long site = st == null ? 0 : st.getUnderConstruction();
                head &= f.owned() == g.getBuildingManager().getQuantity(t.getId()) && f.onSite() == site
                        && f.siteMonths() == (site > 0 ? g.onSitePaceMonths(t) : 0)
                        && f.landFree() == g.getLandManager().getAvailableSqFt();
                double scale = f.kind() == BuildCard.Kind.MEALS || f.kind() == BuildCard.Kind.PUMP
                        || f.kind() == BuildCard.Kind.TANKS || f.kind() == BuildCard.Kind.BERTHS ? 1000 : 1;

                // The hero, off the template's own fields.
                double expectFigure;
                switch (f.kind()) {
                    case HOMES:     expectFigure = t.getCapacity(); break;
                    case CUSTOMERS: case MEALS: expectFigure = t.getCoverage(); break;
                    case BRANCH:    expectFigure = Bank.CUSTOMERS_PER_BRANCH; break;
                    case RAIL:      expectFigure = t.getRailCapacity(); break;
                    // ...a Truck Depot's trucks kept (FR2).
                    case DEPOT:     expectFigure = t.getTruckRoom(); break;
                    // ...a filling station's litres a month at its typical throughput (0.7.83).
                    case PUMP:      expectFigure = t.pumpLitres(); break;
                    // ...oil storage's tank room, in litres (0.7.85).
                    case TANKS:     expectFigure = t.getStock(); break;
                    // ...a sea terminal's berth's tonnes a year (0.7.86).
                    case BERTHS:    expectFigure = t.berthTonnesAYear(); break;
                    // ...an offshore platform's wells' slots, and a pipeline's kilometre (0.7.91).
                    case SLOTS:     expectFigure = t.platformSlots(); break;
                    // ...a long bridge's deck, metres wide (ET6).
                    case BRIDGE:    expectFigure = BridgeWorks.deckWidthM(t.bridgeKind()); break;
                    case PIPE:      expectFigure = 1; break;
                    case POINTS:    expectFigure = t.makes(Good.BUILDING_WORK); break;
                    // ...a crude unit's the crude it refines (0.7.76): its products are the slate of it; a conversion
                    // unit's the feed it upgrades (0.7.80), a stream of the crude units' run.
                    // ...and a coal preparation plant's the raw coal it washes (0.7.126), a stream of the coking mines'.
                    // ...a Research Lab's its posts and a planted stand's its growth (BMD1): neither makes a good.
                    case MAKER: case OFFICE: expectFigure = t.getResearches() != null ? Research.LAB_POSTS
                            : ham.citybuildersim.sectors.Forestry.isStand(t) ? ham.citybuildersim.sectors.Forestry.growthOf(t)
                            : ham.citybuildersim.sectors.Refining.isCrudeUnit(t)
                            ? t.uses(Good.CRUDE) : ham.citybuildersim.sectors.Refining.isConversionUnit(t)
                            ? t.feedPerMonth() : t.getWash() > 0 ? t.getWash() : t.makes(f.good()); break;
                    default: {
                        BuildAdvice.Measure m = measureOf(gr);
                        expectFigure = BuildAdvice.roadKind(m) ? t.getCapacity() : BuildAdvice.unit(g, m, t);   // a street's or (FR7) a highway's: its capacity
                    }
                }
                if (f.figure() != expectFigure) { hero = false; out.println("      hero: " + t.getName()); }

                // Value added, by the markets' own prices - an office's work at what the world pays a seat.
                if (f.inMonths()) {
                    double v = 0;
                    // What it makes: the template's, a crude unit's slate (0.7.76, Refining.madeBy()).
                    for (Map.Entry<Good, Double> e : ham.citybuildersim.sectors.Refining.madeBy(t).entrySet()) {
                        Good good = e.getKey();
                        if (!good.traded()) continue;
                        v += e.getValue() * (f.kind() == BuildCard.Kind.OFFICE
                                ? g.getSectors().businessServices().priceOfSeat(good)
                                : g.getMarkets().get(good).getLocalPrice());
                    }
                    for (Map.Entry<Good, Double> e : t.goodsUsed().entrySet()) {
                        if (e.getKey().traded()) v -= e.getValue() * g.getMarkets().get(e.getKey()).getLocalPrice();
                    }
                    // ...a conversion unit's feed (0.7.80) at what it would make with no unit: residue (4 x fuel oil - diesel) / 3,
                    // the rest its own product's price.
                    if (ham.citybuildersim.sectors.Refining.isConversionUnit(t)) {
                        ham.citybuildersim.sectors.RefineryFlow.Stream feed = t.refineryUnit().feed();
                        double each = feed.residue()
                                ? (4 * g.getMarkets().get(Good.FUEL_OIL).getLocalPrice() - g.getMarkets().get(Good.DIESEL).getLocalPrice()) / 3
                                : g.getMarkets().get(feed.leftover()).getLocalPrice();
                        v -= t.feedPerMonth() * each;
                        conversion++;
                    }
                    // ...and a coal preparation plant's (0.7.126): what it adds to Coal Mining's flow at the markets' prices.
                    if (t.getWash() > 0) {
                        for (Map.Entry<Good, Double> e : g.getSectors().coalMining().madeBy(t).entrySet()) {
                            v += e.getValue() * g.getMarkets().get(e.getKey()).getLocalPrice();
                        }
                        washers++;
                    }
                    if (f.valueAdded() != v || f.unit() != v) { va = false; out.println("      value added: " + t.getName()); }
                    if (f.kind() == BuildCard.Kind.OFFICE) offices++; else makers++;
                    // ...a Research Lab (R4) is an office of Business Services that makes nothing: its value added is nothing, its income a prize.
                    if (t.getResearches() != null) labs++;
                }

                // Bar 1: the quote at one over the unit, to the bit - and a road's (0.7.70), its life
                // (BuildAdvice.lifetime()) over the trips it takes off the road (BuildAdvice.unit()).
                BuildAdvice.Measure ring = f.kind() == BuildCard.Kind.CITY ? measureOf(gr) : null;
                boolean road = ring != null && BuildAdvice.roadKind(ring);   // the streets' cards and (FR7) the highway's
                double off = road ? BuildAdvice.unit(g, ring, t) : Double.NaN;
                double expect1 = road
                        ? (off > 0 ? BuildAdvice.lifetime(g, t, f.landFree(), BuildAdvice.onSite(g, ring)) / off : Double.POSITIVE_INFINITY)
                        : f.kind() == BuildCard.Kind.CITY
                        ? (f.unit() > 0 ? q.total / f.unit() : Double.POSITIVE_INFINITY)
                        : f.unit() > 0 ? q.total / f.unit() * scale : Double.NaN;
                if (road) roadCards++;
                if (Double.doubleToLongBits(f.bar1()) != Double.doubleToLongBits(expect1)) {
                    bar1 = false;
                    out.println("      bar 1: " + t.getName() + " " + f.bar1() + " against " + expect1);
                }

                // Bar 2, by its kind.
                double expect2;
                switch (f.bar2Kind()) {
                    case LAND:
                        landBars++;
                        expect2 = road ? (off > 0 ? t.getLandSqFt() / off : Double.POSITIVE_INFINITY)
                                : f.unit() > 0 ? t.getLandSqFt() / f.unit() * scale : Double.NaN;
                        break;
                    case UNSTAFFABLE:
                        expect2 = f.unit() > 0 ? (1 - BuildCard.ownerOf(g, t).staffing(t, 1).share) * 100 : Double.NaN;
                        break;
                    case UNFILLED:
                        cityCards++;
                        expect2 = f.unit() > 0 ? BuildAdvice.unfilledPosts(t, fill) * 10_000.0 / f.unit() : Double.POSITIVE_INFINITY;
                        break;
                    default:
                        // NONE: a city building with no posts draws no staff bar.
                        cityCards++;
                        expect2 = Double.NaN;
                }
                if (Double.doubleToLongBits(f.bar2()) != Double.doubleToLongBits(expect2)) {
                    bar2 = false;
                    out.println("      bar 2: " + t.getName() + " " + f.bar2() + " against " + expect2);
                }
                boolean kindOk = road ? f.bar2Kind() == BuildCard.Bar2.LAND
                        : f.kind() == BuildCard.Kind.CITY
                        ? f.bar2Kind() == (BuildAdvice.hasPosts(t) ? BuildCard.Bar2.UNFILLED : BuildCard.Bar2.NONE)
                        : f.bar2Kind() == (f.kind() == BuildCard.Kind.OFFICE ? BuildCard.Bar2.UNSTAFFABLE : BuildCard.Bar2.LAND);
                if (!kindOk) { bar2 = false; out.println("      bar 2 kind: " + t.getName()); }

                // The monthly bill uses the same filled-post basis as payroll.
                double bill = t.getUpkeep(), fullPayroll = 0, paidPayroll = 0;
                // The quoted equipment can deliver trucks before the fleet offers these posts.
                NewUnit unit = NewUnit.withFit(g, q.fitout());
                StackCrew.Opening opening = new StackCrew.Opening(g, unit);
                FleetEconomics change = opening.economics(1, q.plan().deliveredTrucks());
                long[] newCrew = change == null ? StackCrew.opening(g, unit, 1) : change.crew();
                for (JobType job : JobType.values()) {
                    if (wages != null && job.ordinal() < wages.length) {
                        double full = newCrew[job.ordinal()] * wages[job.ordinal()];
                        fullPayroll += full;
                        paidPayroll += full * fill[job.ordinal()];
                    }
                }
                bill += paidPayroll;
                if (paidPayroll > 0 && paidPayroll < fullPayroll) staffShortCards++;
                if (Math.abs(f.running() - bill) > 1e-9 * Math.max(1, bill)) { run = false; out.println("      runs: " + t.getName()); }
            }
        }
        out.printf("      %d cards: %d makers and %d offices in value added, %d with a land bar, %d city cards%n",
                cards, makers, offices, landBars, cityCards);
        assertTrue("every card's price and sticker are Game.quoteBuild(t, 1)'s", sticker);
        assertTrue("...its head the count standing, what is on site and its wait, and the land free the city's own", head);
        assertTrue("the hero's figure is the template's own (capacity, coverage, rail, points, its first good, a crude unit's crude,"
                + " a conversion unit's feed, a preparation plant's raw coal, oil storage's tank room, a terminal's berth)"
                + " or a city building's served at today's staffing", hero);
        assertTrue("value added is what one makes less what it uses at the markets' prices, an office's at"
                + " the price of a seat, a conversion unit's less its feed at what that makes unworked, a preparation plant's what it"
                + " adds to coal's flow (" + makers + " makers, " + offices + " offices, " + conversion + " conversion units, " + washers
                + " plant; " + labs + " of the offices Research Labs, which make nothing)",
                va && makers > 0 && offices - labs == 3 && labs == ResearchCatalog.Field.values().length && conversion == 14 && washers == 1);
        assertTrue("bar 1 is the quote at one over the unit, to the bit, on every card but a road's, whose is its life"
                + " over the trips it takes off the road (0.7.70; " + roadCards + " road cards)", bar1 && roadCards > 0);
        assertTrue("bar 2 is land per unit on the market's cards and per trip off on a road's, unstaffable posts of 100"
                + " on an office's, and unfilled posts per 10,000 served on the other city cards'", bar2 && landBars > 0);
        assertTrue("fixture: the cards include paid staff-short works", staffShortCards > 0);
        assertTrue("the running cost is the upkeep and filled posts at today's wages", run);
    }

    static long onSite(BuildingManager bm, BuildingsTemplate t) {
        BuildingsStacks s = bm.getStack(t);
        return s == null ? 0 : s.getUnderConstruction();
    }

    /** The measure a city group was drawn for: the ring whose label is its title. */
    static BuildAdvice.Measure measureOf(BuildCard.Group gr) {
        BuildingsTemplate t = gr.cards().get(0).template();
        BuildAdvice.Category c = BuildAdvice.categoryOf(t.getCategory());
        for (BuildAdvice.Measure m : BuildAdvice.measuresOf(c.name())) if (m.label().equals(gr.title())) return m;
        throw new IllegalStateException("no ring called " + gr.title());
    }

    /* ============================ 3. THE TAGS ============================ */

    static void theTags(Game g) {
        out.println("\n--- 3. the tags: only the strict best on a bar, only in a group of two or more ---");
        int tags = 0, ones = 0, groupsOfMany = 0;
        boolean strict = true, lonely = true;
        for (BuildCard.Group gr : allGroups(g)) {
            if (gr.cards().size() > 1) groupsOfMany++;
            for (int bar = 1; bar <= 2; bar++) {
                double least = Double.NaN, most = Double.NaN;
                for (BuildCard.Figures f : gr.cards()) {
                    double v = bar == 1 ? f.bar1() : f.bar2();
                    if (!Double.isFinite(v)) continue;
                    least = Double.isNaN(least) ? v : Math.min(least, v);
                    most = Double.isNaN(most) ? v : Math.max(most, v);
                }
                for (BuildCard.Figures f : gr.cards()) {
                    double v = bar == 1 ? f.bar1() : f.bar2();
                    boolean tagged = bar == 1 ? gr.best1(f) : gr.best2(f);
                    boolean should = gr.cards().size() > 1 && Double.isFinite(v) && v == least && least < most;
                    if (tagged) tags++;
                    if (tagged != should) { strict = false; out.println("      " + gr.title() + ": " + f.template().getName() + " bar " + bar); }
                    if (gr.cards().size() == 1 && tagged) lonely = false;
                }
            }
            if (gr.cards().size() == 1) {
                ones++;
                BuildCard.Figures f = gr.cards().get(0);
                lonely &= !gr.track() && !gr.best1(f) && !gr.best2(f);
            }
        }
        out.printf("      %d tags in %d groups of two or more; %d groups of one%n", tags, groupsOfMany, ones);
        assertTrue("a tag is on the lowest figure of a bar, strictly below the highest, and on no other", strict && tags > 0);
        assertTrue("a group of one has no tag and draws no track (" + ones + " groups of one)", lonely && ones > 0);
    }

    /* ============================ 4. THE NOTES ============================ */

    static void theNotes(Game g) {
        out.println("\n--- 4. the notes: each group's note reads the sector's own figures ---");
        Sectors s = g.getSectors();
        boolean ok = true;
        int made = 0;
        for (BuildCard.Group gr : allGroups(g)) {
            BuildCard.Note n = gr.note();
            switch (n.kind()) {
                case DOORS:  ok &= n.a() == s.realEstate().doorShortfall(false) && n.b() == s.realEstate().doorShortfall(true); break;
                case SHOPS:  ok &= n.a() == s.retail().getStoreCoverage() && n.b() == s.retail().getPopulation(); break;
                case LUXURY: ok &= n.a() == s.luxuryRetail().getWanted() && n.b() == s.luxuryRetail().coverage(); break;
                case MEALS:  ok &= n.a() == s.restaurants().getWanted() && n.b() == s.restaurants().seats(); break;
                case RAIL:   ok &= n.a() == s.freight().getTradeTonnes() && n.b() == s.freight().getCapacityTonnes(); break;
                case PUMP:   ok &= n.a() == s.retail().getPumpLitres() + s.retail().getQueueLitres()
                                     && n.b() == s.retail().getPumpCapacity() && n.good() == Good.PETROL; break;
                case MADE: {
                    made++;
                    Sector owner = s.ownerOf(gr.cards().get(0).template());
                    ok &= n.good() == owner.planningGood() && n.a() == g.getMarkets().get(n.good()).getDemand()
                            && n.b() == owner.getCapacity(n.good());
                    break;
                }
                default: break;
            }
        }
        boolean homes = BuildCard.groups(g, BuildAdvice.HOMES, null).get(0).note().kind() == BuildCard.NoteKind.DOORS;
        assertTrue("homes' doors, the shops' coverage, the counters', the kitchens', the rail's and each maker"
                + " group's planning good are the sectors' own (" + made + " maker groups)", ok && homes && made > 0);
    }

    /* ============================ 5. THE INVESTORS' LINE ============================ */

    static void theInvestors(Path root, Game g) {
        out.println("\n--- 5. the investors' line: on site only for an investor's order; the word is the month's ---");
        BuildingsTemplate store = template(g, "Department Store"), grocery = template(g, "Small Grocery Store");
        // The words: each market building's is the month's, under the slot Game files it in.
        boolean words = true;
        int said = 0;
        for (BuildAdvice.Category c : BuildAdvice.categories()) {
            if (c.cityBuilds()) continue;
            for (BuildCard.Group gr : BuildCard.groups(g, c.name(), null)) {
                for (BuildCard.Figures f : gr.cards()) {
                    // ...a market card's: the city's own Strategic Reserve (0.7.85) has no investors.
                    if (!f.market()) continue;
                    BuildCard.Investors i = BuildCard.investors(g, f.template());
                    words &= i.word().equals(g.getLastInvestment(i.slot()))
                            && i.slot().equals(ham.citybuildersim.sectors.Retail.isStation(f.template()) ? Game.STATIONS_SLOT
                                    : f.template().isOwnedBySector() ? f.template().getSector() : "Bank");
                    if (!i.word().isEmpty()) said++;
                }
            }
        }
        assertTrue("every market card shows the report from Game.getLastInvestment() under its sector, the branch's under"
                + " \"Bank\" and a filling station's under the forecourts' own (0.7.83; " + said
                + " of them with a word, the month after the load)", words && said > 0);
        assertTrue("...and the bank has a word of its own, filed under \"Bank\": "
                + g.getLastInvestment("Bank"), !g.getLastInvestment("Bank").isEmpty());

        // Fixture: three department stores ordered by Luxury Retail, and two
        // grocery stores by the city - neither on site before.
        BuildingManager bm = g.getBuildingManager();
        assertTrue("fixture: no department store and no grocery store on site before the orders",
                onSite(bm, store) == 0 && onSite(bm, grocery) == 0 && !BuildCard.investors(g, store).theirs());
        boolean[] placed = new boolean[1];
        quietly(() -> {
            g.getSectors().luxuryRetail().addCash(Founding.WEALTHY_CASH);
            placed[0] = g.buildFor(g.getSectorInvestor(g.getSectors().luxuryRetail().key()), store, 3);
            g.buildStack(grocery, 2, false);
        });
        assertTrue("fixture: Luxury Retail's order of three department stores went on site",
                placed[0] && onSite(bm, store) == 3);
        BuildCard.Investors b = BuildCard.investors(g, store), d = BuildCard.investors(g, grocery);
        assertTrue("the department store reads \"Investors are building\", with the three on site and their wait",
                b.theirs() && !b.yoursToo() && b.onSite() == 3
                && Double.doubleToLongBits(b.months()) == Double.doubleToLongBits(g.onSitePaceMonths(store)));
        assertTrue("...and says no \"this one:\" while they are, whatever its gate", !b.showOwn());
        assertTrue("the city's own two grocery stores on site are not an investors' order", !d.theirs() && d.onSite() == 2);
        quietly(() -> g.buildStack(store, 1, false));
        assertTrue("a department store of the city's beside theirs reads \"yours among them\"",
                BuildCard.investors(g, store).yoursToo() && BuildCard.investors(g, store).onSite() == 4);

        // After a load the word is the one saved (0.7.102, A22) - and the bank's planner sees the bank.
        quietly(() -> g.saveGame(10, "buildcardcheck"));
        Game twin = new Game(new GameFiles(root.resolve("town"), root.resolve("town-no-legacy")));
        quietly(() -> twin.loadGameSave(10));
        /*
         * BEFORE 0.7.102: "loaded, no market card has a word until a month runs (the words are not saved)". Jerus's
         * A22 saves them (DataSave.lastInvestment), so a loaded card reads the word its city had, card for card.
         */
        boolean same = true;
        int worded = 0;
        for (BuildingsTemplate t : twin.getBuildingManager().getTemplates()) {
            if (BuildCard.kindOf(t) == BuildCard.Kind.CITY) continue;
            String word = BuildCard.investors(twin, t).word();
            same &= word.equals(BuildCard.investors(g, t).word());
            if (!word.isEmpty()) worded++;
        }
        assertTrue("fixture: the town's market cards had words before the save (" + worded + " after it)", worded > 0);
        assertTrue("loaded, every market card has the word it had: the words are saved (0.7.102)", same
                && twin.getLastInvestments().equals(g.getLastInvestments()));
        assertTrue("...while no month has run since the load (Game.hasMonthRun()), as the month's flows are not saved",
                !twin.hasMonthRun() && g.hasMonthRun());
        BuildCard.Note lux = BuildCard.groups(twin, BuildAdvice.LUXURY, null).get(0).note();
        BuildCard.Note meals = BuildCard.groups(twin, BuildAdvice.RESTAURANTS, null).get(0).note();
        assertTrue("loaded, the customers who came and the meals wanted are not counted yet, not zero (the save"
                + " does not carry the month's flows); the counters and the kitchens are",
                Double.isNaN(lux.a()) && Double.isNaN(meals.a()) && lux.b() == twin.getSectors().luxuryRetail().coverage()
                && meals.b() == twin.getSectors().restaurants().seats());
        String bankNow = twin.getBusinessInvestment().planBank().reason;
        assertTrue("loaded, the bank's planner sees the bank: not \"no bank\" (" + bankNow + ")", !"no bank".equals(bankNow));
        quietly(() -> twin.simulateMonths(1));
        lux = BuildCard.groups(twin, BuildAdvice.LUXURY, null).get(0).note();
        assertTrue("...and a month later they are counted: " + Formats.INSTANCE.count(lux.a()) + " customers came",
                lux.a() == twin.getSectors().luxuryRetail().getWanted());
        assertTrue("...and the month after the load files a word for the bank that is not \"no bank\": "
                + twin.getLastInvestment("Bank"), !twin.getLastInvestment("Bank").isEmpty()
                && !twin.getLastInvestment("Bank").endsWith("no bank"));
    }

    /* ============================ 6. THE GATES ============================ */

    static void theGates(Game g) {
        out.println("\n--- 6. the gates: each \"this one:\" caused by a fixture, in buildStack()'s order ---");
        LandManager land = g.getLandManager();

        // No deposit: the ground's deposits taken away.
        BuildingsTemplate mine = g.getBuildingManager().getTemplate(Mining.IRON_MINE);
        int deposits = land.getIronDeposits();
        double reserve = land.getIronReserveTonnes();
        land.restoreIron(0, reserve);
        BuildCard.Gate gate = BuildCard.investors(g, mine).own();
        assertTrue("with no deposit, the mine's gate is the deposit, with what the city owns and has committed",
                gate != null && gate.kind() == BuildCard.GateKind.DEPOSIT && gate.a() == 0 && gate.b() == g.minesCommitted());
        land.restoreIron(deposits, reserve);

        // Nobody licensed: no Institute of Technology, so no engineering licence.
        BuildingsTemplate eso = template(g, "Engineering Services Office");
        double spare = g.getPopulationManager().spareLicences(eso.getRequiresLicence());
        gate = BuildCard.investors(g, eso).own();
        assertTrue("fixture: the town has no spare " + eso.getRequiresLicence() + " licences (" + spare + ")",
                spare < g.licencesNeededFor(eso, 1));
        assertTrue("the engineering office's gate is the licence: what one needs and what the city has",
                gate != null && gate.kind() == BuildCard.GateKind.LICENCE && gate.licence() == eso.getRequiresLicence()
                && gate.a() == g.licencesNeededFor(eso, 1) && gate.b() == spare);

        // A building the town could not staff, with a year's arrivals either (GW1: the gate counts the draw, Sector.GATE_DRAW_MONTHS; a
        // rail terminal's 1,482 posts it now staffs): a shared services centre, 210 of whose 300 posts are college and university ones,
        // which the draw does not bring at the going rate.
        BuildingsTemplate office = template(g, "Shared Services Centre");
        double graduatePosts = 0, allPosts = 0;
        for (JobType job : JobType.values()) {
            allPosts += office.getJobs(job);
            if (WageBand.of(job) == WageBand.COLLEGE || WageBand.of(job) == WageBand.UNIVERSITY) graduatePosts += office.getJobs(job);
        }
        assertTrue("fixture: more than a fifth of a shared services centre's posts are college and university ones (" + Math.round(graduatePosts)
                + " of " + Math.round(allPosts) + ")", graduatePosts > (1 - Sector.MIN_STAFFABLE_TO_ORDER) * allPosts);
        Sector.Staffing staffing = BuildCard.ownerOf(g, office).staffing(office, 1);
        gate = BuildCard.investors(g, office).own();
        assertTrue("fixture: the town could staff " + Math.round(staffing.shareNow * 100) + "% of a shared services centre now and "
                + Math.round(staffing.share * 100) + "% with a year's arrivals", !staffing.passes());
        assertTrue("its gate is the staffing test, in the test's own words: " + (gate == null ? null : gate.why()),
                gate != null && gate.kind() == BuildCard.GateKind.STAFFING && gate.why().equals(staffing.why(office.getName())));

        // No land: the free ground cut below a house's.
        BuildingsTemplate house = template(g, "House");
        double owned = land.getOwnedSqFt();
        land.setOwnedSqFt(land.getAllocatedSqFt() + house.getLandSqFt() / 2);
        gate = BuildCard.investors(g, house).own();
        assertTrue("with half a house's ground free, the house's gate is the land, with what it needs and what is free",
                gate != null && gate.kind() == BuildCard.GateKind.LAND && gate.a() == house.getLandSqFt()
                && gate.b() == land.getAvailableSqFt());
        land.setOwnedSqFt(owned);

        // A loss: another spur where the rail already carries every tonne the town trades.
        BuildingsTemplate spur = template(g, "Rail Spur");
        ham.citybuildersim.sectors.Freight rail = g.getSectors().freight();
        BuildCard.Investors i = BuildCard.investors(g, spur);
        assertTrue(String.format("fixture: the standing spur carries every tonne the town trades (%,.0f of %,.0f t)",
                rail.getTradeTonnes(), rail.getCapacityTonnes()), rail.getCapacityTonnes() >= rail.getTradeTonnes());
        assertTrue("another spur's gate is a loss, what the investors' estimate says it would lose: "
                + Formats.INSTANCE.amount(-i.estimate()), i.own() != null && i.own().kind() == BuildCard.GateKind.LOSS
                && i.own().a() == -i.estimate() && i.estimate() <= 0
                && i.estimate() == g.getBusinessInvestment().order(rail.key(), spur, 1).profit());
        assertTrue("...worded as a loss, not as no feed: the spur is no refinery's unit (0.7.103)",
                i.own() != null && i.own().why() == null && !BuildCard.unfed(g, spur));

        // THE TWO CARD WORDS (0.7.103, batch P4; Jerus's B). An Oil Well's count is the dry sites alone: "dry" on it.
        BuildingsTemplate well = template(g, "Oil Well");
        gate = BuildCard.investors(g, well).own();
        assertTrue("an Oil Well with no oil site free: its gate is the deposit, its count the dry sites (Game.sitesFor()),"
                + " named so (0.7.103)", !g.hasDepositFor(well, 1) && gate != null
                && gate.kind() == BuildCard.GateKind.DEPOSIT && BuildCard.DRY_OIL.equals(gate.why())
                && gate.a() == g.sitesFor(well) && gate.b() == g.committedFor(well));
        assertTrue("...every gate's report the same, and its card's count says \"dry\" where no other building's does",
                BuildCard.DRY_OIL.equals(BuildCard.appraise(g, well).first().why())
                && " dry".equals(BuildCard.siteCountWord(well)) && BuildCard.siteCountWord(mine).isEmpty()
                && BuildCard.siteCountWord(template(g, "Platform Well")).isEmpty()
                && "iron".equals(BuildCard.depositWordFor(mine, Resource.IRON)));
        // ...and a conversion unit with no crude unit standing: no feed, not a loss.
        BuildingsTemplate lube = template(g, "Small Lube Plant");
        BuildCard.Investors fed = BuildCard.investors(g, lube);
        double crudeUnits = g.getBuildingManager().totalBySector(Sectors.REFINING,
                t -> ham.citybuildersim.sectors.Refining.isCrudeUnit(t) ? 1 : 0);
        assertTrue("fixture: no crude unit stands in the town", crudeUnits == 0 && BuildCard.unfed(g, lube));
        assertTrue("a Small Lube Plant with nothing to feed it: its gate says no feed where it read a loss of "
                + Formats.INSTANCE.amount(-fed.estimate()) + " a month (0.7.103)", fed.own() != null
                && fed.own().kind() == BuildCard.GateKind.LOSS && BuildCard.NO_FEED.equals(fed.own().why())
                && fed.estimate() <= 0 && fed.own().a() == -fed.estimate());
        assertTrue("...and every gate's report the same",
                BuildCard.NO_FEED.equals(BuildCard.appraise(g, lube).first().why()));

        // ...and a building that passes them all has none - since 0.7.122 the last of them consider()'s, the interest on
        // its whole cost, which a landlord's home is not asked (the mortgage lender decides it: since I13-L its last gate).
        int clear = 0;
        boolean none = true;
        for (BuildingsTemplate t : g.getBuildingManager().getTemplates()) {
            if (BuildCard.kindOf(t) == BuildCard.Kind.CITY) continue;
            BuildCard.Investors inv = BuildCard.investors(g, t);
            String owner = inv.owner().key();
            boolean passes = g.hasDepositFor(t, 1) && g.hasLicencesFor(t, 1) && inv.owner().staffing(t, 1).passes()
                    && t.getLandSqFt() <= land.getAvailableSqFt() && inv.estimate() > 0
                    && (g.buysOnMortgage(owner, t) ? g.lenderTest(owner, t).passes()
                        : g.carriesItsWholeCost(owner, t, 1, inv.estimate(), g.getBusinessInvestment().getCostOf(t, 1)));
            if (passes) clear++;
            none &= passes == (inv.own() == null);
        }
        assertTrue("a market building that passes every gate - the interest on its whole cost, or a landlord's home's lender, the last -"
                + " has no \"this one:\", and one that fails one has it (" + clear + " pass)", none && clear > 0);
    }

    /* ============================ 7. THE VERDICT ============================ */

    static void theVerdict(Game g) {
        out.println("\n--- 7. the verdict: in buildStack()'s order, and buildStack()'s own answer ---");
        LandManager land = g.getLandManager();

        BuildingsTemplate mine = g.getBuildingManager().getTemplate(Mining.IRON_MINE);
        int deposits = land.getIronDeposits();
        double reserve = land.getIronReserveTonnes();
        land.restoreIron(0, reserve);
        BuildCard.Verdict v = BuildCard.verdict(g, mine, 1);
        assertTrue("no deposit: the verdict is NO_DEPOSIT, and buildStack() says NO_DEPOSIT",
                v.kind() == BuildCard.VerdictKind.NO_DEPOSIT && g.buildStack(mine, 1, false) == Game.BuildResult.NO_DEPOSIT);
        land.restoreIron(deposits, reserve);

        BuildingsTemplate eso = template(g, "Engineering Services Office");
        v = BuildCard.verdict(g, eso, 1);
        assertTrue("nobody licensed: NO_LICENCE, with the licences it needs, and buildStack() says NO_LICENCE",
                v.kind() == BuildCard.VerdictKind.NO_LICENCE && v.figure() == g.licencesNeededFor(eso, 1)
                && g.buildStack(eso, 1, false) == Game.BuildResult.NO_LICENCE);

        BuildingsTemplate house = template(g, "House");
        double owned = land.getOwnedSqFt();
        land.setOwnedSqFt(land.getAllocatedSqFt() + house.getLandSqFt() * 2.5);
        v = BuildCard.verdict(g, house, 3);
        assertTrue("short of land for three houses: NO_LAND by the quote's shortfall, and buildStack() says NO_LAND",
                v.kind() == BuildCard.VerdictKind.NO_LAND && v.figure() == v.quote().landNeeded - v.quote().landFree
                && v.figure() == house.getLandSqFt() / 2 && g.buildStack(house, 3, false) == Game.BuildResult.NO_LAND);
        land.setOwnedSqFt(owned);

        double cash = g.getCash();
        Game.BuildQuote q = g.quoteBuild(house, 3);
        g.setCashForTest(q.total / 2);
        v = BuildCard.verdict(g, house, 3);
        assertTrue("short of cash: BILL by the quote less the cash, and buildStack() says NEEDS_FUNDING",
                v.kind() == BuildCard.VerdictKind.BILL && v.figure() == v.quote().total - g.getCash()
                && g.buildStack(house, 3, false) == Game.BuildResult.NEEDS_FUNDING);
        g.setCashForTest(cash);

        v = BuildCard.verdict(g, house, 3);
        assertTrue("with all of it: MONTHS, the quote's own wait at today's queue",
                v.kind() == BuildCard.VerdictKind.MONTHS
                && Double.doubleToLongBits(v.figure()) == Double.doubleToLongBits(g.quoteBuild(house, 3).months));
        // The order of the checks: a mine with no deposit and no land is a deposit refusal first.
        land.restoreIron(0, reserve);
        land.setOwnedSqFt(land.getAllocatedSqFt());
        assertTrue("with neither ore nor land, the mine's verdict is the deposit, as buildStack() checks ore first",
                BuildCard.verdict(g, mine, 1).kind() == BuildCard.VerdictKind.NO_DEPOSIT
                && g.buildStack(mine, 1, false) == Game.BuildResult.NO_DEPOSIT);
        land.setOwnedSqFt(owned);
        land.restoreIron(deposits, reserve);
    }

    /* ============================ 8. THE WORD'S KIND ============================ */

    /** The examples: a word shaped as the model files it, and the kind it must read as. */
    static final Object[][] KIND_EXAMPLES = {
            { "Built 2 Industrial Bakery - output short of demand", BuildCard.WordKind.BUILDING },
            { "Built 1 House on an insured mortgage - 73 households need a door a child is allowed in", BuildCard.WordKind.BUILDING },
            { "Scrapped 3 Fabrication Shop - six months of losses (plot back to the city for $1,200)", BuildCard.WordKind.SELLING },
            { "Sold 1 Diner to the city by compulsory purchase, for $40,000", BuildCard.WordKind.SELLING },
            { "Holding: no land - needs 0.0446 km², 0.0301 km² free", BuildCard.WordKind.LAND },
            { "Holding: the city is short of homes - ground is worth more to live on", BuildCard.WordKind.LAND },
            { "Could not build Machine Works - needs 0.0557 km², 0.0301 km² free", BuildCard.WordKind.LAND },
            { "Holding: the city could staff 78% of a Machine Works; it wants 80%", BuildCard.WordKind.STAFF },
            { "Holding: no one could staff an Engineering Office's engineering posts", BuildCard.WordKind.STAFF },
            { "Holding: the city could staff 38% of a Commercial Bank; it wants 80%", BuildCard.WordKind.STAFF },
            { "Holding: 2.0 months of work queued, but the city could staff 40% of a Construction Depot; it wants 80%", BuildCard.WordKind.STAFF },
            { "Holding: 39 more engineering licences before a practice could open", BuildCard.WordKind.LICENCE },
            { "Holding: 1 more medical licence before a practice could open", BuildCard.WordKind.LICENCE },
            { "Holding: no deposit to dig", BuildCard.WordKind.ORE },
            { "Holding: no spare local ore to smelt", BuildCard.WordKind.ORE },
            { "Holding: the ore is worked out", BuildCard.WordKind.ORE },
            { "Holding: the coal is worked out", BuildCard.WordKind.ORE },
            { "Holding: no coking coal left in the city's fields for an Underground Coal Mine", BuildCard.WordKind.ORE },
            { "Holding: no hematite field with 20 free sites for a Large Open-Pit Mine", BuildCard.WordKind.ORE },
            // ...and the wells' (0.7.62).
            { "Holding: no oil deposit to drill", BuildCard.WordKind.ORE },
            { "Holding: every oil deposit is worked out", BuildCard.WordKind.ORE },
            // ...and Forestry's (0.7.138): no forest it may cut, or too little for E's 120 months.
            { "Holding: no forest it may cut", BuildCard.WordKind.ORE },
            { "Holding: the forest it may cut, 137k m³, would last 69 months of the crews' cut with a Logging Camp; it asks 120",
                    BuildCard.WordKind.ORE },
            { "Holding: nothing here fabricates steel, and the world will not sell a beam at any price", BuildCard.WordKind.SUPPLY },
            { "Holding: the city fabricates 900 tonnes a month; the smallest plant would want more than the 300 one plant may take", BuildCard.WordKind.SUPPLY },
            { "Holding: borrowing ban, 12 more months - Steel Foundry would need credit", BuildCard.WordKind.CREDIT },
            { "Holding: the bank is rebuilding its capital and lets a borrower's debt grow 0.50% this month - House would need more credit than that", BuildCard.WordKind.CREDIT },
            { "Holding: it owes 1.62 times what it owns, over its last quarter, past the default point of 1.50 times - the bank lends it nothing, Diner included, until it is under", BuildCard.WordKind.CREDIT },
            { "Holding: needs more of its own for the 15% down payment on 4 House", BuildCard.WordKind.CREDIT },
            { "Declined House - its rent would cover the mortgage 0.92×; the lender asks 1.10×", BuildCard.WordKind.CREDIT },
            { "Holding: the lender will not write the mortgage on House (shut)", BuildCard.WordKind.CREDIT },
            { "Declined Steel Foundry - not even one would cover its interest", BuildCard.WordKind.MONEY },
            { "Holding: price below cost", BuildCard.WordKind.MONEY },
            { "Holding: no margin in it", BuildCard.WordKind.MONEY },
            { "Holding: nothing worth sinking", BuildCard.WordKind.MONEY },
            { "Holding: nothing worth building", BuildCard.WordKind.MONEY },
            { "Holding: the parts cost more than the vehicle fetches", BuildCard.WordKind.MONEY },
            { "Holding: the city eats what a Meat Works makes, but at $4.95 a kilo for meat there is nothing left in it after the wages", BuildCard.WordKind.MONEY },
            { "Holding: haulage at 31% of the lorry rate does not pay for track", BuildCard.WordKind.MONEY },
            { "Holding: rent does not cover a new Studio Apartments", BuildCard.WordKind.MONEY },
            { "Holding: a Meat Works would not clear its own costs at the price", BuildCard.WordKind.MONEY },
            { "Holding: fuel at today's price would not clear a refinery's cost", BuildCard.WordKind.MONEY },
            { "Holding: the ground under a Mixed Farm costs $12,000 and a bad year would leave $3,000 a month on it", BuildCard.WordKind.MONEY },
            { "Holding: the wage bill is above what the world pays for the work", BuildCard.WordKind.MONEY },
            { "Holding: another branch's customers would pay $1.2k a month in fees against the $3.4k a branch costs", BuildCard.WordKind.MONEY },
            { "Holding: coverage ahead of demand", BuildCard.WordKind.ENOUGH },
            { "Holding: already building", BuildCard.WordKind.ENOUGH },
            { "Holding: the network already covers all 2,695 tonnes a month the city trades", BuildCard.WordKind.ENOUGH },
            { "Holding: 0.0 months of work queued", BuildCard.WordKind.ENOUGH },
            { "Holding: 4.2 months of work on site already, of the builders' output", BuildCard.WordKind.ENOUGH },
            { "Holding: 0 units/mo is not enough for a first Construction Materials Plant", BuildCard.WordKind.ENOUGH },
            { "Holding: nothing that adds capacity", BuildCard.WordKind.ENOUGH },
            { "Holding: 2,388 customers at 1 branch - a branch serves 16,000, so there are none for another", BuildCard.WordKind.ENOUGH },
            { "Holding: nothing crosses the city boundary to carry", BuildCard.WordKind.ENOUGH },
            { "Holding: 900 tonnes a month go by lorry; the smallest line wants 40,000 to be worth laying", BuildCard.WordKind.ENOUGH },
            // ...and the refinery's two (0.7.62).
            { "Holding: the city's fuel is covered already, and its wells have no crude to spare", BuildCard.WordKind.ENOUGH },
            { "Holding: 1,234,567 L of fuel and 4,321 t of crude to spare: none for another refinery", BuildCard.WordKind.ENOUGH },
            // ...and the spread planner's (0.7.82): a unit or a package under its hurdle or losing money, and nothing to refine.
            { "Holding: a Small Lube Plant would earn $305.2k a month on $29,145k, which would not clear 1.25 times the interest on"
                    + " what it would borrow ($512.3k)", BuildCard.WordKind.MONEY },
            { "Holding: an Oil Refinery with a Small Lube Plant behind it would lose $523.8k a month on it: it does not pay",
                    BuildCard.WordKind.MONEY },
            { "Holding: 2,910 L of petrol and diesel and 0 t of crude to spare: none for another refinery, and no stream spare for"
                    + " a unit", BuildCard.WordKind.ENOUGH },
            { "Holding: the city's petrol and diesel are covered already, its wells have no crude to spare, and no stream is spare"
                    + " for a unit", BuildCard.WordKind.ENOUGH },
            { "", BuildCard.WordKind.NONE },
            { "Holding: nobody to build it", BuildCard.WordKind.OTHER } };

    static void theKinds(Game g) {
        out.println("\n--- 8. the word's kind: none of the town's words is OTHER; every phrase, whole words, in order ---");
        StringBuilder said = new StringBuilder();
        boolean known = true;
        int words = 0;
        for (Sector s : g.getSectors().all()) {
            String w = g.getLastInvestment(s.key());
            BuildCard.WordKind k = BuildCard.wordKind(w);
            out.printf("      %-18s %-9s %s%n", s.label(), k, w);
            if (w.isEmpty()) continue;
            words++;
            known &= k != BuildCard.WordKind.OTHER && k != BuildCard.WordKind.NONE;
        }
        assertTrue("every sector's word in the town has a kind, none OTHER (" + words + " words)", known && words == g.getSectors().size());
        for (BuildCard.WordKind kind : BuildCard.WordKind.values()) {
            int n = 0;
            boolean ok = true;
            for (Object[] e : KIND_EXAMPLES) {
                if (e[1] != kind) continue;
                n++;
                BuildCard.WordKind got = BuildCard.wordKind((String) e[0]);
                if (got != kind) {
                    ok = false;
                    out.println("      read as " + got + ": " + e[0]);
                }
            }
            assertTrue("every example of " + kind + " reads as " + kind + " (" + n + ")", ok && n > 0);
        }
        assertTrue("whole words: \"more\", \"before\" and \"Convenience Store\" are not ore, \"banks\" is not a bank",
                BuildCard.wordKind("Holding: before more Convenience Store") == BuildCard.WordKind.OTHER
                && BuildCard.wordKind("Holding: the riverbanks") == BuildCard.WordKind.OTHER);
        assertTrue("an order on site is BUILDING whatever the word, and the land-blocked list is LAND",
                BuildCard.wordKind("Holding: no margin in it", true, false) == BuildCard.WordKind.BUILDING
                && BuildCard.wordKind("Holding: no margin in it", false, true) == BuildCard.WordKind.LAND
                && BuildCard.wordKind("Scrapped 1 Diner - losses", false, true) == BuildCard.WordKind.SELLING
                && BuildCard.wordKind("Sold 1 Diner to the city by compulsory purchase", false, true) == BuildCard.WordKind.SELLING
                && BuildCard.wordKind("Scrapped 1 Diner - losses", true, true) == BuildCard.WordKind.BUILDING);

        // Fixture: the landlords order a block of flats, which waits longer than the duplexes after it in the catalogue (KT2).
        BuildingsTemplate flats = template(g, "Low-Rise Apartments"), duplex = template(g, "Duplex");
        boolean[] placed = new boolean[1];
        quietly(() -> {
            g.getSectors().realEstate().addCash(Founding.WEALTHY_CASH);
            placed[0] = g.buildFor(g.getSectorInvestor(g.getSectors().realEstate().key()), flats, 1);
        });
        assertTrue(String.format(java.util.Locale.ROOT, "fixture: the landlords' flats on site wait %.1f months, and the duplexes after them in the catalogue %.1f",
                g.onSitePaceMonths(flats), g.onSitePaceMonths(duplex)), placed[0] && onSite(g.getBuildingManager(), duplex) > 0
                && g.onSitePaceMonths(flats) > g.onSitePaceMonths(duplex));
        // One sector's investors: its own buildings, its word, and building while investors are.
        boolean own = true, same = true, weighsNone = true, weighsEach = true;
        int building = 0, resting = 0;
        for (Sector s : g.getSectors().all()) {
            long before = BuildCard.weighings;
            BuildCard.SectorInvestors si = BuildCard.sectorInvestors(g, s);
            weighsNone &= BuildCard.weighings == before;
            if (si.theirs()) building++; else resting++;
            int mine = 0;
            for (BuildingsTemplate t : g.getBuildingManager().getTemplates()) {
                // ...its market buildings: not the city's own, the Strategic Reserve among them (0.7.85, BuildCard.citys()).
                if (!BuildCard.citys(t) && BuildCard.ownerOf(g, t) == s) mine++;
            }
            List<BuildCard.Investors> weighed = BuildCard.sectorBuildings(g, s);
            weighsEach &= BuildCard.weighings == before + mine;
            own &= si.word().equals(g.getLastInvestment(s.key())) && weighed.size() == mine
                    && si.landBlocked() == g.getLandBlockedSectors().contains(s.key());
            for (BuildCard.Investors i : weighed) own &= i.owner() == s;
            same &= saysWhatTheyWeigh(si, weighed);
        }
        BuildCard.SectorInvestors shops = BuildCard.sectorInvestors(g, g.getSectors().retail());
        boolean branch = false;
        for (BuildCard.Investors i : BuildCard.sectorBuildings(g, shops.owner())) branch |= i.slot().equals("Bank");
        assertTrue("a sector's investors are its own market buildings' lines and its word - Retail's with the bank's branch",
                own && branch);
        assertTrue("...its word, what its investors have on site and the longest wait are read off the sites to the bit what its buildings' "
                + "own lines add up to, for the " + building + " building and the " + resting + " not", same && building > 0 && resting > 0);
        assertTrue("...and weigh no building (a card of the Sectors list shows the word alone, KT2), where its buildings' lines weigh each once",
                weighsNone && weighsEach);
        BuildingsTemplate store = template(g, "Department Store");
        BuildCard.SectorInvestors lux = BuildCard.sectorInvestors(g, g.getSectors().luxuryRetail());
        assertTrue("fixture (section 5): Luxury Retail's three department stores are still on site", onSite(g.getBuildingManager(), store) >= 3);
        long theirSites = 0;
        double wait = 0;
        for (BuildCard.Investors i : BuildCard.sectorBuildings(g, lux.owner())) {
            if (!i.theirs()) continue;
            theirSites += i.onSite();
            wait = Math.max(wait, i.months());
        }
        assertTrue("...so its investors read BUILDING, with what is on site of what they are building ("
                + theirSites + ", the stores among them) and the longest wait, the city's order among them",
                lux.theirs() && lux.kind() == BuildCard.WordKind.BUILDING && lux.yoursToo()
                && lux.onSite() == theirSites && theirSites >= onSite(g.getBuildingManager(), store)
                && Double.doubleToLongBits(lux.months()) == Double.doubleToLongBits(wait) && wait >= g.onSitePaceMonths(store)
                && lux.line().theirs() && lux.line().own() == null && !lux.line().showOwn());
        BuildCard.SectorInvestors mines = BuildCard.sectorInvestors(g, g.getSectors().mining());
        assertTrue("...and a sector with nothing on site does not: " + mines.kind() + ", " + mines.word(),
                !mines.theirs() && mines.kind() == BuildCard.wordKind(mines.word(), false, mines.landBlocked()));
    }
    /** Whether a sector's line, which weighs nothing, says what its weighed buildings' lines add up to: whose orders are on their sites, how much, the longest wait, and the kind that makes (KT2). */
    static boolean saysWhatTheyWeigh(BuildCard.SectorInvestors si, List<BuildCard.Investors> weighed) {
        boolean theirs = false, yours = false;
        long sites = 0;
        double wait = 0;
        for (BuildCard.Investors i : weighed) {
            if (!i.theirs()) continue;
            theirs = true;
            yours |= i.yoursToo();
            sites += i.onSite();
            wait = Math.max(wait, i.months());
        }
        return si.theirs() == theirs && si.yoursToo() == yours && si.onSite() == sites
                && Double.doubleToLongBits(si.months()) == Double.doubleToLongBits(wait)
                && si.kind() == BuildCard.wordKind(si.word(), theirs, si.landBlocked());
    }

    /** The compact card's text-only reader, without constructing a screen or starting the toolkit. */
    static void shortWords() throws ReflectiveOperationException {
        var shortWord = Class.forName("ham.citybuildersim.ui.SectorScreen").getDeclaredMethod("shortWord", String.class);
        shortWord.setAccessible(true);
        assertTrue("the compact card shortens Scrapped at the existing dash, keeping quantity and building",
                "Scrapped 3 Fabrication Shop".equals(shortWord.invoke(null, (String) KIND_EXAMPLES[2][0])));
        String sale = (String) KIND_EXAMPLES[3][0];
        assertTrue("the compact card keeps the full compulsory-purchase Sold line without a dash",
                sale.equals(shortWord.invoke(null, sale)));
        assertTrue("the compact card still shortens Built at the existing dash",
                "Built 2 Industrial Bakery".equals(shortWord.invoke(null, (String) KIND_EXAMPLES[0][0])));
    }

    /* ============================ 9. A RUN OF ORDERS ============================ */

    static Map<BuildingsTemplate, Long> run(Object... pairs) {
        Map<BuildingsTemplate, Long> r = new LinkedHashMap<>();
        for (int i = 0; i < pairs.length; i += 2) r.put((BuildingsTemplate) pairs[i], ((Number) pairs[i + 1]).longValue());
        return r;
    }

    static void theRun(Game g) {
        out.println("\n--- 9. a run of orders: priced and checked as placing them in turn would be, and charged that ---");
        BuildingManager bm = g.getBuildingManager();
        LandManager land = g.getLandManager();
        BuildingsTemplate house = template(g, "House"), road = template(g, "Paved Road"), water = template(g, "Water Treatment Plant");
        BuildingsTemplate mine = g.getBuildingManager().getTemplate(Mining.IRON_MINE), eso = template(g, "Engineering Services Office");
        Map<BuildingsTemplate, Long> three = run(house, 3, road, 2, water, 1);
        double cash = g.getCash();

        // The yard holds the first order's material and half the second's.
        int yard = (int) Math.round(house.getConstructionMaterials() * 3.0 + road.getConstructionMaterials() * 2.0 / 2);
        bm.setConstructionMaterials(yard);
        assertTrue("fixture: the yard holds all of the first order's material and half the second's (" + yard + " units)",
                bm.getConstructionMaterials() == yard && yard > house.getConstructionMaterials() * 3.0
                && yard < house.getConstructionMaterials() * 3.0 + road.getConstructionMaterials() * 2.0);
        double alone = 0;
        for (Map.Entry<BuildingsTemplate, Long> e : three.entrySet()) alone += g.quoteBuild(e.getKey(), e.getValue()).total;
        double invoice = g.buildRunInvoice(three);
        assertTrue("...so the run's invoice is more than its orders quoted alone, which each count the same yard free",
                invoice > alone);
        bits("the run's first order is quoted as it is alone: a run of one is its quote", g.buildRunInvoice(run(house, 3)),
                g.quoteBuild(house, 3).total);

        g.setCashForTest(invoice / 2);
        bits("short of cash: the run's gap is its invoice less the cash", g.buildFundingGap(three), invoice - invoice / 2);
        g.setCashForTest(-1_000);
        bits("overdrawn: the gap counts the overdraft in full, as buildFundingGap() for one order does",
                g.buildFundingGap(three), invoice + 1_000);
        assertTrue("...and what the treasury is overdrawn by is the cash below nothing", g.cashShortfall() == 1_000);
        g.setCashForTest(cash);
        bits("with the cash to cover it, the gap is nothing", g.buildFundingGap(three), 0);
        assertTrue("every order of it passes the checks money cannot fix: buildRunAhead() is all three, buildRunStop() SUCCESS",
                g.buildRunAhead(three) == 3 && g.buildRunStop(three) == Game.BuildResult.SUCCESS);

        // Placed in turn, as Build's goAhead() places a run, against the invoice of the run up to each.
        placedInTurn(g, three, "with the queue past the foreign crews' threshold", true);
        // ...and again with the builders' month longer, so the queue at home is one month of it and every order is the builders' at home.
        bm.setConstructionMaterials(yard);
        double month = bm.queueAtHome();
        bm.setSitesAtEveryPost(() -> month);
        placedInTurn(g, three, "with the queue under the crews' threshold", false);
        bm.setSitesAtEveryPost(g::getBuildingOutputAtEveryPost);

        // Ground: the second order short once the first has taken its own, though each fits alone.
        double owned = land.getOwnedSqFt();
        Map<BuildingsTemplate, Long> ground = run(house, 3, water, 1, road, 1);
        land.setOwnedSqFt(land.getAllocatedSqFt() + water.getLandSqFt() + house.getLandSqFt() * 3 / 2);
        assertTrue("fixture: the free ground holds either of the first two orders alone and not both ("
                + (long) land.getAvailableSqFt() + " sq ft)",
                land.canAllocate(house.getLandSqFt() * 3) && land.canAllocate(water.getLandSqFt())
                && !land.canAllocate(house.getLandSqFt() * 3 + water.getLandSqFt()));
        assertTrue("...so the run goes one order ahead and stops at the second for ground",
                g.buildRunAhead(ground) == 1 && g.buildRunStop(ground) == Game.BuildResult.NO_LAND);
        g.setCashForTest(Founding.WEALTHY_CASH);
        Game.BuildResult[] inTurn = new Game.BuildResult[2];
        quietly(() -> {
            inTurn[0] = g.buildStack(house, 3, false);
            inTurn[1] = g.buildStack(water, 1, false);
        });
        assertTrue("...and placed in turn, buildStack() places the first and says NO_LAND to the second",
                inTurn[0] == Game.BuildResult.SUCCESS && inTurn[1] == Game.BuildResult.NO_LAND);
        land.setOwnedSqFt(owned);

        // A deposit, and licences.
        int deposits = land.getIronDeposits();
        double reserve = land.getIronReserveTonnes();
        land.restoreIron(g.minesCommitted() + 1, Math.max(1, reserve));
        Map<BuildingsTemplate, Long> ore = run(house, 1, mine, 2);
        assertTrue("a run whose second order is two mines, with one deposit free, goes one order ahead and stops for the deposit",
                g.buildRunAhead(ore) == 1 && g.buildRunStop(ore) == Game.BuildResult.NO_DEPOSIT
                && !g.hasDepositFor(mine, 2) && g.hasDepositFor(mine, 1));
        land.restoreIron(deposits, reserve);
        Map<BuildingsTemplate, Long> licensed = run(house, 1, eso, 1);
        assertTrue("a run with an office nobody is licensed for stops there for licences, as buildStack() would",
                g.buildRunAhead(licensed) == 1 && g.buildRunStop(licensed) == Game.BuildResult.NO_LICENCE
                && !g.hasLicencesFor(eso, 1));
        assertTrue("a run whose first order is refused goes nowhere", g.buildRunAhead(run(eso, 1, house, 1)) == 0);
        g.setCashForTest(cash);
    }

    /**
     * The orders of a run placed in turn: what they were charged, added up, is the invoice of the run up to each. To the bit while nothing before it in the run
     * went to the foreign crews. An order after one that did is priced on queueAtHome() + ahead - away in the run and on the sites' own sum as placed: one sum
     * added in two orders, a last digit apart (HO1, 2026-12-01: on this town, its queue of 17,261.3 points at home past the crews' threshold, the third was charged
     * 4,734.516737144496 against 4,734.516737144495, one ulp). Three sums, a step each, is the most that may be.
     */
    static void placedInTurn(Game g, Map<BuildingsTemplate, Long> orders, String when, boolean past) {
        int n = orders.size();
        double[] invoices = new double[n], charged = new double[n], abroad = new double[n];
        Map<BuildingsTemplate, Long> upTo = new LinkedHashMap<>();
        for (Map.Entry<BuildingsTemplate, Long> e : orders.entrySet()) {
            upTo.put(e.getKey(), e.getValue());
            invoices[upTo.size() - 1] = g.buildRunInvoice(upTo);
        }
        boolean[] placed = { true };
        quietly(() -> {
            int k = 0;
            double sum = 0;
            for (Map.Entry<BuildingsTemplate, Long> e : orders.entrySet()) {
                abroad[k] = g.quoteBuild(e.getKey(), e.getValue()).abroadPoints;
                placed[0] &= g.buildStack(e.getKey(), e.getValue(), false) == Game.BuildResult.SUCCESS;
                charged[k++] = sum += g.getTotalBuildingCost();
            }
        });
        assertTrue("fixture: the " + n + " orders were placed " + when, placed[0]);
        double all = 0;
        for (double a : abroad) all += a;
        assertTrue("fixture: " + when + ", " + (past ? "the first order already has work abroad (" + abroad[0] + " points)" : "no order of it has any work abroad"),
                past ? abroad[0] > 0 : all == 0);
        double before = 0;
        for (int k = 0; k < n; k++) {
            String what = "...and what the first " + (k + 1) + " were charged, added in turn, is the invoice of the run up to there";
            if (before == 0) bits(what + " to the bit", charged[k], invoices[k]);
            else assertTrue(what + ", to the last digit of its three sums (" + charged[k] + " against " + invoices[k] + ")",
                    Math.abs(charged[k] - invoices[k]) <= 3 * Math.ulp(invoices[k]));
            before += abroad[k];
        }
    }

    /* ---------------------------------------------------------------------
       10. SERVED (0.7.41). Jerus, playing 0.7.39: the roads read "180%" and
       that was bad, general care read "90%" and that was bad, and Build
       ticked the care. One rule since: supply over demand, "served", higher
       is better, a tick only at 100% or more. The lines are NEEDS YOU's; the
       verdict is them read the other way up, so where a row is listed it
       must be the row's colour - checked on the constants at every load and
       crowd from 25% to 300% and every cover from 25% to 100% - and the
       figures are the owners' own. UX4 (2026-11-30): never red at 100% or
       more - the road's red line is FREE_FLOW, which 111% served is under,
       and a red ring read 104% - so there the verdict is tight, amber, where
       the row's level is red (colour()).
       --------------------------------------------------------------------- */

    /** A row's level as its rings' colour: red only where less than the whole of it is served (UX4). */
    private static int colour(int level, double share) { return level == 2 && share >= 1 ? 1 : level; }

    /**
     * A served row in its own colour: listed with nothing on the way, the
     * row's (amber for red with the whole of it served, UX4); never red off
     * the list; on the way only ever lowers the level. A CARE its fee turns
     * people away from is the one exception (REV-UX4): its level is of the
     * places (A20: a dear fee is no call to build), its colour of who is
     * treated (CityNeeds.treats()), by the same lines, so it can be red off
     * the list and is never better than the list says.
     */
    private static boolean inItsColour(Game g, CityNeeds.Need n) {
        CityNeeds.Served v = n.served();
        if (n.kind() == CityNeeds.Kind.CARE && g.getHealthcare().getPricedOut(n.care()) >= .5) {
            boolean general = n.care() == CareType.GENERAL;
            double yellow = general ? CityNeeds.GENERAL_YELLOW : CityNeeds.OTHER_CARE_YELLOW, red = general ? CityNeeds.GENERAL_RED : CityNeeds.OTHER_CARE_RED;
            return v.level() == (v.share() <= red ? 2 : v.share() < 1 || v.share() <= yellow ? 1 : 0) && v.level() >= colour(n.level(), v.share());
        }
        return n.onSite() == 0 && n.level() > 0 ? v.level() == colour(n.level(), v.share())
                : n.level() == 0 ? v.level() < 2 : v.level() >= colour(n.level(), v.share());
    }

    /** Places for the people and a fee half of them cannot pay: off the list, half served and in that half's colour (REV-UX4). */
    private static void theAffordable(Game g) {
        // 200 places, 100 people, 50 priced out: the list's 150 places cover all, and 50 are treated.
        double half = CityNeeds.servedShare(CityNeeds.treats(200 - 50, 100, 50), 100);
        assertTrue("200 places for 100 people of whom 50 cannot pay: covered on the list, and half of them served, red",
                Health.coverageOf(200 - 50, 100) == 1 && half == .5 && CityNeeds.verdict(CityNeeds.Kind.CARE, CareType.GENERAL, half).level() == 2);
        Healthcare hc = g.getHealthcare();
        double[] held = hc.getAccessState(), month = hc.getState(), fill = g.getPopulationManager().getJobFillRate();
        double pay = .49;   // just under half can pay
        boolean all = true;
        int red = 0;
        for (CareType care : new CareType[] {CareType.CHILDCARE, CareType.GENERAL, CareType.SENIOR}) {
            double people = care.populationServed(g.getCohorts()), beds = g.getBuildingManager().getStaffedCareCapacity(care, fill);
            // The access state's order is what the beds take of the three kinds, then who can pay; the month's, at its end, whom it treated.
            int k = care == CareType.CHILDCARE ? 0 : care == CareType.GENERAL ? 1 : 2;
            double[] dear = held.clone(), treats = month.clone();
            dear[k] = Math.min(beds, people);
            dear[k + 3] = pay;
            treats[Healthcare.STATE_BEFORE_SERVED + k] = dear[k] * pay;
            hc.restoreAccessState(dear);
            hc.restore(treats);
            double priced = hc.getPricedOut(care), treated = people > 0 ? Math.min(1, beds / people) * pay : 1;
            // The list is of the places less the people turned away: off it past its amber line.
            boolean off = Health.coverageOf(beds - priced, people) > (care == CareType.GENERAL ? CityNeeds.GENERAL_YELLOW : CityNeeds.OTHER_CARE_YELLOW);
            for (CityNeeds.Need n : CityNeeds.measure(g, CityNeeds.PLAIN)) {
                if (n.kind() != CityNeeds.Kind.CARE || n.care() != care) continue;
                all &= people > 1 && Math.abs(priced - dear[k] * (1 - pay)) < 1e-9 && inItsColour(g, n)
                        && Math.abs(n.served().share() - treated) < 1e-9 && (!off || n.level() == 0);
                if (off && n.level() == 0 && n.served().level() == 2) red++;
                out.printf("      %s: %.0f staffed places for %.0f, %.0f priced out: served %.1f%%, the list's level %d, the colour's %d%n", care.getLabel(),
                        beds, people, priced, n.served().share() * 100, n.level(), n.served().level());
            }
            hc.restoreAccessState(held);
            hc.restore(month);
        }
        assertTrue("...and in the town each care half its people cannot pay serves half of what its places do, in that share's colour; with places "
                + "enough it is off the list all the same (" + red + " red off the list)", all && red > 0);
    }

    static void theServed(Game g) {
        out.println("\n--- 10. served: every gauge is supply over demand, and one verdict, NEEDS YOU's lines turned over (0.7.41) ---");

        // The lines, read the other way up: a load's level is the verdict on one over it.
        boolean networks = true, roads = true, crowds = true, covers = true, words = true;
        for (int k = 250; k <= 3000; k++) {
            double x = k / 1000.0;
            // ...power's yellow its reserve (PW3: POWER_YELLOW, 1 / (1 + PowerDispatch.RESERVE)), water's NETWORK_YELLOW
            CityNeeds.Served net = CityNeeds.verdict(CityNeeds.Kind.POWER, CareType.NONE, 1 / x);
            networks &= net.level() == colour(CityNeeds.level(x, CityNeeds.POWER_YELLOW, CityNeeds.NETWORK_RED, true), 1 / x);
            CityNeeds.Served wet = CityNeeds.verdict(CityNeeds.Kind.WATER, CareType.NONE, 1 / x);
            networks &= wet.level() == colour(CityNeeds.level(x, CityNeeds.NETWORK_YELLOW, CityNeeds.NETWORK_RED, true), 1 / x);
            CityNeeds.Served road = CityNeeds.verdict(CityNeeds.Kind.ROADS, CareType.NONE, 1 / x);
            roads &= road.level() == colour(CityNeeds.level(x, InfrastructureManager.STRAINED, InfrastructureManager.FREE_FLOW, true), 1 / x);
            CityNeeds.Served seats = CityNeeds.verdict(CityNeeds.Kind.HIGHER_SCHOOL, CareType.NONE, 1 / x);
            int listed = CityNeeds.level(x, CityNeeds.SEATS_YELLOW, CityNeeds.SEATS_RED, true);
            // ...a crowd off the list but over its seats (1 < x < SEATS_YELLOW) is short of 100%: amber, not listed
            crowds &= x > 1 && x < CityNeeds.SEATS_YELLOW ? seats.level() == 1 && listed == 0 : seats.level() == listed;
            if (x <= 1) {
                for (CareType care : new CareType[] {CareType.GENERAL, CareType.CHILDCARE}) {
                    CityNeeds.Served c = CityNeeds.verdict(CityNeeds.Kind.CARE, care, x);
                    int row = care == CareType.GENERAL ? CityNeeds.level(x, CityNeeds.GENERAL_YELLOW, CityNeeds.GENERAL_RED, false)
                            : CityNeeds.level(x, CityNeeds.OTHER_CARE_YELLOW, CityNeeds.OTHER_CARE_RED, false);
                    // ...listed, the row's colour; off the list, green only at 100%, amber short under it
                    covers &= row > 0 ? c.level() == row : c.level() == (x >= 1 ? 0 : 1);
                }
                CityNeeds.Served b = CityNeeds.verdict(CityNeeds.Kind.BASIC_SCHOOLS, CareType.NONE, x);
                int row = CityNeeds.level(x, CityNeeds.SCHOOLS_YELLOW, CityNeeds.SCHOOLS_RED, false);
                covers &= row > 0 ? b.level() == row : b.level() == (x >= 1 ? 0 : 1);
            }
            for (CityNeeds.Served v : new CityNeeds.Served[] {net, road, seats}) {
                words &= v.word().equals(v.level() == 0 ? CityNeeds.ENOUGH : v.share() < 1 ? CityNeeds.SHORT : CityNeeds.TIGHT)
                        && (v.level() != 0 || v.share() >= 1);
                // UX4: "served" is said from 100% and never under it, red never from it, and the arc is whole exactly from it.
                words &= v.words().contains(CityNeeds.SERVED) == (v.share() >= 1) && (v.level() < 2 || v.share() < 1)
                        && (v.arc() == 1) == (v.share() >= 1);
            }
        }
        assertTrue("a network's verdict on what it serves is NEEDS YOU's level on its load, at every load from 25% to 300% (power's yellow its reserve, PW3) - amber where that is red with the whole of it served (UX4)", networks);
        assertTrue("...the road's, on STRAINED and FREE_FLOW", roads);
        assertTrue("...a school's seats, on who would come and be hired over them - and a crowd off the list but over its seats is amber", crowds);
        assertTrue("...care and the basic ladder, listed, the row's level; off the list, green only at 100% and amber under it", covers);
        assertTrue("...and every word is the verdict's: enough only green and at 100% or more, short under 100%, tight from it; \"served\" and a whole arc from 100% and only from it, red never (UX4)", words);

        CityNeeds.Served jerus = CityNeeds.verdict(CityNeeds.Kind.CARE, CareType.GENERAL, .9);
        assertTrue("general care at 90%, past GENERAL_YELLOW and off the list, is amber and short - no tick (Jerus's case)",
                .9 > CityNeeds.GENERAL_YELLOW && jerus.level() == 1 && CityNeeds.SHORT.equals(jerus.word()));
        CityNeeds.Served over = CityNeeds.verdict(CityNeeds.Kind.WATER, CareType.NONE, 1.2);
        assertTrue("a network serving 120%, a fifth in hand, is tight: amber, though over 100%",
                over.level() == 1 && CityNeeds.TIGHT.equals(over.word()));
        // PW3: power wants its reserve in hand (PowerDispatch.RESERVE, NERC's margin), not water's quarter.
        double reserve = 1 + PowerDispatch.RESERVE;
        CityNeeds.Served thin = CityNeeds.verdict(CityNeeds.Kind.POWER, CareType.NONE, reserve * .99);
        CityNeeds.Served kept = CityNeeds.verdict(CityNeeds.Kind.POWER, CareType.NONE, reserve * 1.01);
        assertTrue("power serving just under 1 + RESERVE is tight: amber, though over 100%; just over it, enough",
                thin.level() == 1 && CityNeeds.TIGHT.equals(thin.word()) && kept.level() == 0 && CityNeeds.ENOUGH.equals(kept.word()));
        CityNeeds.Served full = CityNeeds.verdict(CityNeeds.Kind.ROADS, CareType.NONE, 1 / 1.8);
        assertTrue("the road 180% full serves 56%: red, short",
                CityNeeds.servedPct(full.share()).equals("56%") && full.level() == 2 && CityNeeds.SHORT.equals(full.word()));
        assertTrue("nothing asked is all of it met, and nothing supplying an ask is nothing; not a number has no verdict",
                CityNeeds.servedShare(5, 0) == Double.POSITIVE_INFINITY && CityNeeds.servedShare(0, 5) == 0
                && CityNeeds.verdict(CityNeeds.Kind.WATER, CareType.NONE, Double.POSITIVE_INFINITY).enough()
                && CityNeeds.verdict(CityNeeds.Kind.WATER, CareType.NONE, Double.NaN).level() == -1);
        assertTrue("a share just under 100% never prints as 100% (the word would say short beside it)",
                CityNeeds.servedPct(.9996).equals("99%") && CityNeeds.servedPct(1).equals("100%"));

        // The figures are the owners' own, in the town.
        UtilitiesHandler u = g.getServicesManager().getUtilitiesHandler();
        InfrastructureManager road = g.getInfrastructureManager();
        List<CityNeeds.Need> all = CityNeeds.measure(g, CityNeeds.PLAIN);
        // PW1, PW3: power is planned for the year's peak hour, so its row and its ring are the grid's own figure against the peak hour's draw,
        // losses in (PowerDispatch.PLAN_PEAK_HOUR), while no wind or sun stands; a wind or solar farm's average past its credit comes off the
        // firm supply, so with one standing they are at most that figure. PW1-R (REV-PW1's lows): both read what the town holds, not assume it.
        boolean variable = false;
        for (BuildingsTemplate t : g.getBuildingManager().getTemplates())
            variable |= (t.isWind() || t.isSolar()) && g.getBuildingManager().getQuantity(t.getId()) > 0;
        double gridAtPeak = u.getPowerServed() / PowerDispatch.PLAN_PEAK_HOUR;
        // ASH1 finding 1: ...and the row is the lesser of that and the wires' (the grid units' carry over the peak), said "by the wires" when they are the lesser.
        double[] gridPair = BuildAdvice.supplyDemand(g, BuildAdvice.Measure.of(BuildAdvice.Kind.GRID), Map.of());
        double wiresAtPeak = CityNeeds.servedShare(gridPair[0], gridPair[1]);
        out.printf("      the town's plants serve %.1f%% of the peak, its wires %.1f%%%n", gridAtPeak * 100, wiresAtPeak * 100);
        boolean rows = true;
        int servedRows = 0, listedRows = 0;
        for (CityNeeds.Need n : all) {
            CityNeeds.Served v = n.served();
            if (v == null) continue;
            servedRows++;
            if (n.level() > 0) listedRows++;
            double want = switch (n.kind()) {
                // PW1: the POWER row read the handler's average (getPowerServed(), production over consumption); it reads the advice's pair, the firm
                // supply over the calm peak's draw (BuildAdvice.served()), as the cards do. It was held to BuildAdvice.served(), itself (REV-PW1's
                // lows); it is held to the grid's own figure at the peak hour's draw, below (PW1-R).
                case POWER -> Math.min(gridAtPeak, wiresAtPeak);
                case WATER -> u.getWaterServed();
                case ROADS -> road.getServed();
                case CARE -> CityNeeds.careServed(g, n.care(), g.getCohorts(), g.getPopulationManager().getJobFillRate());
                case BASIC_SCHOOLS -> g.getEducation().basicCoverage();
                default -> CityNeeds.servedShare(n.a(), n.b());
            };
            rows &= n.kind() != CityNeeds.Kind.POWER ? Double.doubleToLongBits(v.share()) == Double.doubleToLongBits(want)
                    : variable ? v.share() > 0 && v.share() <= want * (1 + 1e-9) : Math.abs(v.share() / want - 1) < 1e-9;
            rows &= inItsColour(g, n);
            rows &= n.reading().startsWith(n.kind() == CityNeeds.Kind.BASIC_SCHOOLS ? n.school().getLabel().toLowerCase() + " "
                    + CityNeeds.servedPct(v.share()) + " served" : n.kind() == CityNeeds.Kind.HIGHER_SCHOOL ? ""
                    // ...the through need (FR7) reads the through trips on highways, its share held to 100%
                    : n.kind() == CityNeeds.Kind.HIGHWAYS ? (Double.isFinite(v.share())
                            ? CityNeeds.servedPct(Math.min(1, v.share())) + " of through traffic on highways" : "no through traffic")
                    : CityNeeds.servedPct(v.share()) + " served") || n.reading().startsWith("nothing supplying");
        }
        assertTrue("every served NEEDS YOU row (" + servedRows + " in the town, " + listedRows + " listed) reads its owner's "
                + "figure, to the bit (power's the grid's own at the peak hour's draw, to 1e-9, at most it with wind or sun standing: "
                + variable + "), as served, in the colour of its level where it is listed (a care's people are priced out of, of who is treated)",
                rows && servedRows >= 6);
        theAffordable(g);
        // ASH1 finding 1: ...and it says "by the wires", and measures the grid's units, when and only when they serve less of the peak than the plants.
        double[] plantPair = BuildAdvice.supplyDemand(g, BuildAdvice.Measure.of(BuildAdvice.Kind.POWER), Map.of());
        boolean wiresLess = wiresAtPeak < CityNeeds.servedShare(plantPair[0], plantPair[1]);
        CityNeeds.Need powerRow = null;
        for (CityNeeds.Need n : all) if (n.kind() == CityNeeds.Kind.POWER) powerRow = n;
        assertTrue("the POWER row reads \"by the wires\" exactly when the wires serve less of the peak than the plants (the wires' "
                + String.format("%.1f%%, the plants' %.1f%%", wiresAtPeak * 100, CityNeeds.servedShare(plantPair[0], plantPair[1]) * 100) + "), and its advice measure follows",
                powerRow != null && powerRow.wires() == wiresLess && powerRow.reading().contains(CityNeeds.BY_THE_WIRES) == wiresLess
                && BuildAdvice.measureOf(powerRow).kind() == (wiresLess ? BuildAdvice.Kind.GRID : BuildAdvice.Kind.POWER));

        boolean measures = true;
        int counted = 0;
        Set<BuildAdvice.Kind> notServed = new HashSet<>();
        for (String category : new String[] {BuildAdvice.UTILITIES, BuildAdvice.ROADS, BuildAdvice.HEALTHCARE,
                BuildAdvice.EDUCATION, BuildAdvice.SAFETY}) {
            for (BuildAdvice.Measure m : BuildAdvice.measuresOf(category)) {
                double served = BuildAdvice.served(g, m, Map.of());
                if (!BuildAdvice.isServed(m)) {
                    notServed.add(m.kind());
                    measures &= Double.isNaN(served) && BuildAdvice.verdict(g, m, Map.of()) == null;
                    continue;
                }
                double[] sd = BuildAdvice.supplyDemand(g, m, Map.of());
                // A care's places serve the people who can pay (UX4, CityNeeds.treats()); cover(), the advice's share, is of the places.
                double serves = m.kind() == BuildAdvice.Kind.CARE ? CityNeeds.treats(sd[0], sd[1], g.getHealthcare().getPricedOut(m.care())) : sd[0];
                measures &= Double.doubleToLongBits(served) == Double.doubleToLongBits(CityNeeds.servedShare(serves, sd[1]))
                        && (!(sd[1] > 0) || BuildAdvice.cover(g, m, Map.of()) == Math.max(0, Math.min(1, sd[0] / sd[1])));
                counted++;
            }
        }
        measures &= notServed.equals(Set.of(BuildAdvice.Kind.DEATH, BuildAdvice.Kind.POLICE, BuildAdvice.Kind.CELLS));
        assertTrue("every Build ring of power, water, the road, transit, care and the schools (" + counted + ") reads its "
                + "supply over its demand (a care's, of those who can pay: UX4), the arc that held to 0-1; the police, the cells and the dead are not served", measures);
        BuildAdvice.Measure power = BuildAdvice.Measure.of(BuildAdvice.Kind.POWER);
        BuildAdvice.Measure roadM = BuildAdvice.Measure.of(BuildAdvice.Kind.ROADS);
        // ...the ring as the row (above): the grid's own figure at the peak hour's draw with no wind or sun, at most it with either (PW1-R).
        double ring = BuildAdvice.served(g, power, Map.of());
        assertTrue("...power's ring is the grid's own figure at the peak hour's draw (to 1e-9; at most it with wind or sun standing: " + variable
                        + ") and the road's the road's, to the bit; transit has no verdict",
                (variable ? ring > 0 && ring <= gridAtPeak * (1 + 1e-9) : Math.abs(ring / gridAtPeak - 1) < 1e-9)
                && Double.doubleToLongBits(BuildAdvice.served(g, roadM, Map.of())) == Double.doubleToLongBits(road.getServed())
                && BuildAdvice.verdict(g, BuildAdvice.Measure.of(BuildAdvice.Kind.TRANSIT), Map.of()).level() == -1
                && Double.doubleToLongBits(BuildAdvice.served(g, BuildAdvice.Measure.of(BuildAdvice.Kind.TRANSIT), Map.of()))
                        == Double.doubleToLongBits(road.getTransitServed()));
        assertTrue("the curve the Roads page draws against served is the road's flow at what it serves",
                Math.abs(InfrastructureManager.throughputAtServed(road.getServed()) - road.getThroughputRatio()) < 1e-12);

        // Build's tile: a served row off the list that is not enough is shown before the tick (the one need that speaks for the category since UX4: least()).
        CityNeeds.Need short90 = new CityNeeds.Need("GENERAL CARE", "90% served", 0, .89, CityNeeds.Kind.CARE,
                CityNeeds.Go.HEALTHCARE, CareType.GENERAL, EducationType.NONE, .9, CityNeeds.GENERAL_YELLOW,
                CityNeeds.GENERAL_RED, false, 0, Double.NaN, 900, 1000);
        CityNeeds.Need enough = new CityNeeds.Need("CHILDCARE", "100% served", 0, .7, CityNeeds.Kind.CARE,
                CityNeeds.Go.HEALTHCARE, CareType.CHILDCARE, EducationType.NONE, 1, CityNeeds.OTHER_CARE_YELLOW,
                CityNeeds.OTHER_CARE_RED, false, 0, Double.NaN, 1000, 1000);
        assertTrue("fixture: with general care at 90% off the list, NEEDS YOU lists nothing for Healthcare, and the tile shows "
                        + "the care, amber - with every care at 100%, nothing, and the tick",
                CityNeeds.biting(List.of(short90, enough)).isEmpty()
                && CityNeeds.least(List.of(enough, short90), n -> n.go() == CityNeeds.Go.HEALTHCARE) == short90
                && short90.verdictLevel() == 1 && enough.verdictLevel() == 0
                && CityNeeds.least(List.of(enough), n -> n.go() == CityNeeds.Go.HEALTHCARE).verdictLevel() == 0);
    }

    /* ============================ 11. THE INTEREST ON ITS WHOLE COST ============================ */

    /**
     * consider()'s brake on the card (0.7.122, batch C1). Since 0.7.113 every
     * order is asked to earn PROFIT_OVER_INTEREST times a month's interest on
     * its whole cost, whoever pays, at the rate it would be judged at; the
     * card's gates ended at the loss, so a card could pass every one while
     * the investors declined it. The card asks it through Game.interestTest(),
     * and consider()'s own answer for an order of one is Game.sliceFor() -
     * its search, with the till the card's test counts (the sector's cash and
     * what it holds abroad) and the investors' estimate.
     */
    static void theInterest(Game g) {
        out.println("\n--- 11. the interest on its whole cost: consider()'s brake, the card's last gate ---");
        BusinessInvestment plans = g.getBusinessInvestment();
        BusinessDebtManager credit = g.getEconomyManager().getBusinessDebtManager();

        // The town as it stands: every market building's card against consider()'s answer to an order of one.
        int asked = 0, agree = 0, homes = 0, homesNone = 0, short_ = 0;
        List<String> shortOnes = new ArrayList<>();
        for (BuildingsTemplate t : g.getBuildingManager().getTemplates()) {
            if (BuildCard.citys(t)) continue;
            BuildCard.Appraisal a = BuildCard.appraise(g, t);
            String owner = a.owner().key();
            if (g.buysOnMortgage(owner, t)) {
                homes++;
                if (a.at(BuildCard.GateKind.INTEREST) == BuildCard.Mark.NONE) homesNone++;
                continue;
            }
            asked++;
            boolean card = a.at(BuildCard.GateKind.INTEREST) == BuildCard.Mark.PASS;
            boolean built = g.sliceFor(new BusinessInvestment.Decision(owner, t, 1, "the check's", true),
                    tillOf(g, owner)).result().quantity() == 1;
            if (card == built) agree++;
            if (a.estimate() > 0 && !card) {
                short_++;
                shortOnes.add(t.getName());
            }
        }
        out.printf("      %d market buildings asked; %d earn over nothing and under their interest: %s%n", asked, short_,
                shortOnes.isEmpty() ? "none" : String.join(", ", shortOnes));
        assertTrue(String.format("every market building's interest gate is consider()'s answer to an order of one (%d of %d)",
                agree, asked), asked > 0 && agree == asked);
        assertTrue(String.format("...and a landlord's home has no interest gate: the mortgage lender's test decides it (%d of %d)",
                homesNone, homes), homes > 0 && homesNone == homes);

        // Caused: a Bakery the bakers' till pays for, at a prime raised so it earns over nothing but under its interest.
        String bakers = Sectors.INDUSTRY;
        BuildingsTemplate bakery = template(g, "Bakery");
        double cost = OrderSearchCheck.doorCost(g, bakery, 1);
        double cash = g.getEconomyManager().getSectorCash(bakers), prime = credit.getPrimeRate();
        g.getEconomyManager().setSectorCash(bakers, 2 * cost);
        BusinessInvestment.Decision one = new BusinessInvestment.Decision(bakers, bakery, 1, "the check's", true);
        try {
            double earns = plans.order(bakers, bakery, 1).profit();
            BuildCard.Investors before = BuildCard.investors(g, bakery);
            assertTrue(String.format("fixture: at today's prime a Bakery from the bakers' till earns %s a month and passes"
                    + " every gate", Formats.INSTANCE.amount(earns)), earns > 0 && before.own() == null
                    && BuildCard.appraise(g, bakery).at(BuildCard.GateKind.INTEREST) == BuildCard.Mark.PASS);
            assertTrue("...and consider() would build it", g.sliceFor(one, tillOf(g, bakers)).result().quantity() == 1);

            // The rate its earnings would just carry, a year, on its whole cost: prime raised by twice that and by the
            // inflation people expect, so the real rate the test reads is over it whatever the sector's spread.
            double carried = 12 * earns / (BusinessInvestment.PROFIT_OVER_INTEREST * cost);
            credit.setPrimeRate(prime + 2 * carried + plans.getExpectedInflation());
            Game.InterestTest test = g.interestTest(bakers, bakery, 1, earns, cost);
            BuildCard.Investors inv = BuildCard.investors(g, bakery);
            BuildCard.Gate gate = inv.own();
            out.printf("      a Bakery: %s from the till; prime %.4f%% -> %.4f%%; earns %s a month, its interest %s a month"
                    + " at %.4f%% (real %.4f%%), the bar %s%n", Formats.INSTANCE.amount(cost), prime * 100,
                    credit.getPrimeRate() * 100, Formats.INSTANCE.amount(earns), Formats.INSTANCE.amount(test.interest()),
                    test.rate() * 100, test.real() * 100, Formats.INSTANCE.amount(test.needs()));
            assertTrue("fixture: it still earns over nothing, the same estimate, and its interest bar is over that",
                    plans.order(bakers, bakery, 1).profit() == earns && earns > 0 && test.needs() > earns
                    && !test.banned() && !test.carries());
            assertTrue("A BAKERY THAT PAYS BUT NOT ITS INTEREST ON ITS WHOLE COST FAILS THE CARD'S INTEREST GATE, the last",
                    gate != null && gate.kind() == BuildCard.GateKind.INTEREST);
            assertTrue("...with what one would earn and what it must: PROFIT_OVER_INTEREST times a month's interest",
                    gate != null && gate.a() == earns && gate.b() == test.needs()
                    && gate.b() == test.interest() * BusinessInvestment.PROFIT_OVER_INTEREST && gate.why() == null);
            // ...grown over the Bakery's wait since BA1 (THE INTEREST ON THE WAIT): the carry of one at the rate it is judged at.
            double tillRate = credit.projectRate(bakers, 0);
            double bakeryCarry = plans.carryOf(bakery, 1, tillRate);
            assertTrue("fixture: the Bakery waits for the builders, so its cost is grown over the wait (carry over 1, and the card's is the model's)",
                    bakeryCarry > 1 && Double.isFinite(bakeryCarry) && test.carry() == bakeryCarry
                            && gate != null && gate.test() != null && gate.test().carry() == bakeryCarry);
            bits("...its interest struck on its whole cost grown over the wait though the till pays it all, at the real rate the test reads",
                    gate == null || gate.test() == null ? Double.NaN : gate.test().interest(),
                    cost * bakeryCarry * plans.realTestRate(tillRate) / 12);
            bits("...the rate it is judged at the bakers' own, the till paying (projectRate() of nothing)",
                    gate == null || gate.test() == null ? Double.NaN : gate.test().rate(), credit.projectRate(bakers, 0));
            BuildCard.Appraisal a = BuildCard.appraise(g, bakery);
            assertTrue("...and every gate's report the same: it pays, it fails the interest, and that is its first failure",
                    a.at(BuildCard.GateKind.LOSS) == BuildCard.Mark.PASS && a.at(BuildCard.GateKind.INTEREST) == BuildCard.Mark.FAIL
                    && a.failures().size() == 1 && a.first() != null && a.first().kind() == BuildCard.GateKind.INTEREST
                    && a.first().a() == gate.a() && a.first().b() == gate.b());
            Game.Afford refused = g.sliceFor(one, tillOf(g, bakers)).result();
            assertTrue("THE CARD AGREES WITH consider(): the same order of one is refused", refused.quantity() == 0);

            // ...and at today's prime again: the card passes it, and consider() builds it.
            credit.setPrimeRate(prime);
            assertTrue("at today's prime again the card passes it and consider() builds the same order",
                    BuildCard.investors(g, bakery).own() == null && g.sliceFor(one, tillOf(g, bakers), earns).quantity() == 1
                    && BuildCard.appraise(g, bakery).at(BuildCard.GateKind.INTEREST) == BuildCard.Mark.PASS);

            // A borrowing ban: the till cut below its cost, the bakers banned - consider() refuses it, and the card says why.
            g.getEconomyManager().setSectorCash(bakers, cost / 2);
            Map<String, Integer> record = credit.getBlockedMonthsAll();
            Map<String, Integer> banned = new LinkedHashMap<>(record);
            banned.put(bakers, 12);   // a default's ban (BusinessDebtManager.BORROWING_BLOCKED_MONTHS, private)
            credit.restoreCreditRecord(credit.getRestructureCounts(), banned);
            try {
                BuildCard.Gate ban = BuildCard.investors(g, bakery).own();
                assertTrue("fixture: the bakers are under a borrowing ban, and their till holds half a Bakery",
                        credit.isBorrowingBlocked(bakers) && tillOf(g, bakers) < cost);
                assertTrue("under a ban the gate is the interest's, in consider()'s words: \"" + (ban == null ? null : ban.why())
                        + "\"", ban != null && ban.kind() == BuildCard.GateKind.INTEREST && ban.test() != null
                        && ban.test().banned() && ban.why() != null && ban.why().startsWith("borrowing ban, "
                                + credit.getBlockedMonths(bakers) + " more months")
                        && BuildCard.wordKind(ban.why()) == BuildCard.WordKind.CREDIT);
                assertTrue("...and consider() refuses the same order", g.sliceFor(one, tillOf(g, bakers), earns).quantity() == 0);
            } finally {
                credit.restoreCreditRecord(credit.getRestructureCounts(), record);
            }
        } finally {
            credit.setPrimeRate(prime);
            g.getEconomyManager().setSectorCash(bakers, cash);
        }
        assertTrue("...and the bakers' till, prime and record put back", g.getEconomyManager().getSectorCash(bakers) == cash
                && credit.getPrimeRate() == prime && !credit.isBorrowingBlocked(bakers));

        // A loss fails it too, behind the loss: another spur where the rail carries every tonne already.
        BuildCard.Appraisal spur = BuildCard.appraise(g, template(g, "Rail Spur"));
        assertTrue("a spur that would lose money fails the interest too, behind the loss, which stays its first",
                spur.estimate() <= 0 && spur.at(BuildCard.GateKind.LOSS) == BuildCard.Mark.FAIL
                && spur.at(BuildCard.GateKind.INTEREST) == BuildCard.Mark.FAIL
                && spur.first() != null && spur.first().kind() == BuildCard.GateKind.LOSS);
    }

    /** What the card's test counts as the sector's till: its cash and what it holds abroad (Game.interestTest()). */
    static double tillOf(Game g, String sector) {
        return g.getEconomyManager().getSectorCash(sector) + Math.max(0, g.getEconomyManager().getForeignAssets(sector));
    }

    /* ============================ 12. THE MATERIALS' CARDS ============================ */

    /**
     * The materials buildings' cards (0.7.142, batch I13; spec-materials 2.13):
     * each line a fixture causes, each figure against the model's own. Every
     * materials building is weighed by the rule its sector orders by - a
     * works by its sector's own appraisal, a mine, a crew or a washing plant
     * as its plan weighs one; a typed field puts a 20-site works off it in
     * the plan's words, each resource named; a quarry on limestone makes
     * limestone; a works on imported feed fails the money gate, and the
     * card's "this one:" is the planner's; a self-powered works and a yard
     * on the city's old metal read their template and their owner; each good
     * goes to the sectors here whose buildings use it, or ships; E on a
     * forest town is Forestry's plan's own words; and the land office's
     * hover by type adds up to its offer's fields.
     */
    static void theMaterials(Game g, Path root) throws Exception {
        out.println("\n--- 12. the materials' cards: where it stands, how its sector weighs it, its power, old metal, buyers, E ---");
        BuildingManager bm = g.getBuildingManager();
        LandManager land = g.getLandManager();
        BusinessInvestment plans = g.getBusinessInvestment();
        Sectors sectors = g.getSectors();

        // a. Every materials building weighed by its sector's own rule, to the bit.
        int works = 0, mines = 0, crews = 0, stands = 0, washers = 0, others = 0;
        boolean worksSame = true, minesSame = true, onlyThem = true, crewsSame = true;
        List<String> off = new ArrayList<>();
        for (BuildingsTemplate t : bm.getTemplates()) {
            Sector owner = sectors.ownerOf(t);
            BuildCard.Weighed w = BuildCard.weighed(g, t);
            boolean m = owner instanceof ProcessingSector || owner instanceof ExtractionSector;
            if (BuildCard.materials(g, t) != m) onlyThem = false;
            if (!m) {
                if (w != null || !BuildCard.outlets(g, t).isEmpty()) onlyThem = false;
                others++;
                continue;
            }
            if (owner instanceof ProcessingSector p) {
                works++;
                SpreadPlanner.Candidate c = p.appraise(t, plans);
                boolean same = w != null && Double.doubleToLongBits(w.earns()) == Double.doubleToLongBits(c.earns())
                        && Double.doubleToLongBits(w.cost()) == Double.doubleToLongBits(c.cost()) && w.failed() == c.failed()
                        && java.util.Objects.equals(w.why(), Formats.INSTANCE.read(c.why()))
                        && Double.doubleToLongBits(w.hurdle()) == Double.doubleToLongBits(p.planner().hurdle(p, plans, g, c.cost()))
                        && Math.abs(c.cost() - plans.getCostOf(t, 1) - w.fleet()) <= 1e-9 * c.cost()
                        && w.vans() == ProcessingSector.vansFor(t);
                if (!same) { worksSame = false; off.add(t.getName()); }
                continue;
            }
            ExtractionSector e = (ExtractionSector) owner;
            if (owner instanceof Forestry) {
                if (Forestry.isCrew(t)) crews++; else stands++;
                if (Forestry.isCrew(t) == (w == null)) crewsSame = false;
                if (w != null && w.failed() == SpreadPlanner.Gate.FEED
                        == Forestry.roomFor(land.cuttableForest(), g.getSectors().forestry().crewsCut(true), t)) crewsSame = false;
                continue;
            }
            double cost = plans.getCostOf(t, 1) + e.fleetCapital(t);
            boolean same = w != null && Double.doubleToLongBits(w.earns()) == Double.doubleToLongBits(plans.order(e, t, 1).profit())
                    && Double.doubleToLongBits(w.cost()) == Double.doubleToLongBits(cost)
                    && Double.doubleToLongBits(w.hurdle()) == Double.doubleToLongBits(e.planner().hurdle(e, plans, g, cost));
            if (t.getWash() > 0) {
                washers++;
                same &= (w.failed() == SpreadPlanner.Gate.FEED) == !(g.getSectors().coalMining().unwashed() > 0)
                        && (w.failed() != SpreadPlanner.Gate.FEED || BuildCard.NOTHING_TO_WASH.equals(w.why()));
            } else {
                mines++;
                String wanting = e.fieldWanting(t);
                same &= (wanting == null) == g.hasDepositFor(t, 1)
                        && (wanting == null ? w.failed() != SpreadPlanner.Gate.FEED : w.failed() == SpreadPlanner.Gate.FEED && wanting.equals(w.why()));
            }
            if (!same) { minesSame = false; off.add(t.getName()); }
        }
        report("fixture: the catalogue's materials buildings - the nine industries' - and the rest", works > 0 && mines > 0
                && crews == 2 && stands == 2 && washers == 1, String.format("%d works, %d mines and quarries, %d crews, %d stands,"
                + " %d washing plant; %d other buildings", works, mines, crews, stands, washers, others));
        assertTrue("only a materials building is one (its owner a ProcessingSector or an ExtractionSector), and only it is weighed",
                onlyThem);
        assertTrue("a works is weighed as its sector's appraisal weighs it: what it earns, its whole cost with its vans, the"
                + " planner's bar, its first gate and its words (their money as a page reads it), to the bit", worksSame);
        assertTrue("...a mine, a quarry and the washing plant as their plan weighs one - ExtractionSector's estimate on its cost"
                + " and vans, its field (or the raw coal it washes) the feed", minesSame);
        assertTrue("...a crew under E, and a planted stand not at all (Forestry plants it, nothing orders it)", crewsSame);
        if (!off.isEmpty()) out.println("      off: " + off);

        typedField(g);
        moneyGate(g);
        ownPowerAndOldMetal(g);
        whoBuys(g);
        crewRule(root);
        hoverByType(g);
        paybackByType(g);
        paybackOfMixedMineCrews();
    }

    /** b. A typed field: three hematite sites by fiat - the one-site mine fits, the 20-site works not, each resource named. */
    static void typedField(Game g) {
        LandManager land = g.getLandManager();
        BuildingManager bm = g.getBuildingManager();
        Mining mining = (Mining) g.getSectors().byKey(Sectors.MINING);
        int deposits = land.getIronDeposits();
        double reserve = land.getIronReserveTonnes();
        // Ground listed by fiat is the resource's first type (LandManager.restoreSites()).
        land.restoreSites(Resource.IRON, 3, 3 * Resource.IRON.amountPerSite());
        BuildingsTemplate mine = bm.getTemplate(Mining.IRON_MINE), pit = bm.getTemplate(Mining.LARGE_OPEN_PIT),
                magnetite = bm.getTemplate(Mining.MAGNETITE_MINE);
        BuildCard.Stands one = BuildCard.stands(g, mine), big = BuildCard.stands(g, pit), mag = BuildCard.stands(g, magnetite);
        report("fixture: the town holds three iron sites by fiat, all hematite (the first type)",
                land.getSites(Resource.IRON, Deposit.FieldType.HEMATITE) == 3 && land.getSites(Resource.IRON, Deposit.FieldType.MAGNETITE) == 0,
                String.format("%d hematite, %d magnetite", land.getSites(Resource.IRON, Deposit.FieldType.HEMATITE),
                        land.getSites(Resource.IRON, Deposit.FieldType.MAGNETITE)));
        assertTrue("an Iron Mine's card: one hematite site, the city's three by type, its own and those spoken for, what is left -"
                + " each Game's own (sitesFor(), committedFor(), remainingFor()) - and it fits",
                one != null && one.resource() == Resource.IRON && one.type() == Deposit.FieldType.HEMATITE && one.sites() == 1
                && one.byType()[0] == 3 && one.byType()[1] == 0 && one.owned() == g.sitesFor(mine) && one.committed() == g.committedFor(mine)
                && one.left() == g.remainingFor(mine) && one.fits() && g.hasDepositFor(mine, 1) && one.wanting() == null);
        assertTrue("a Large Open-Pit Mine's: twenty sites of one hematite field, which three do not hold - it does not fit"
                + " (Game.hasDepositFor()), in the plan's words: " + (big == null ? null : big.wanting()),
                big != null && big.sites() == 20 && !big.fits() && !g.hasDepositFor(pit, 1)
                && big.wanting() != null && big.wanting().equals(mining.fieldWanting(pit))
                && big.wanting().contains("hematite field with 20 free sites"));
        assertTrue("...a magnetite works on a city of hematite: none of its type, in its words: " + (mag == null ? null : mag.wanting()),
                mag != null && !mag.fits() && mag.byType()[1] == 0 && mag.wanting() != null
                && mag.wanting().equals(mining.fieldWanting(magnetite)) && mag.wanting().contains("magnetite ore"));
        BuildCard.Weighed w = BuildCard.weighed(g, pit);
        assertTrue("...and how its sector weighs it: the field its feed, refused first in the same words",
                w != null && w.failed() == SpreadPlanner.Gate.FEED && w.why().equals(big.wanting()));
        land.restoreIron(deposits, reserve);

        // Each resource named where it read "ore" (the docs pass's flag, CONFIRM 0.7.136-0.7.137 item 8).
        CoalMining coal = g.getSectors().coalMining();
        BuildingsTemplate deep = bm.getTemplate(CoalMining.UNDERGROUND_MINE);
        String coking = coal.fieldWanting(deep);
        assertTrue("the words name each resource by its type: hematite ore, coking coal, sulphide copper ore, limestone - and"
                + " their fields - where coal, stone and copper read \"ore\"",
                "hematite ore".equals(ExtractionSector.oreWords(Resource.IRON, Deposit.FieldType.HEMATITE))
                && "coking coal".equals(ExtractionSector.oreWords(Resource.COAL, Deposit.FieldType.COKING))
                && "sulphide copper ore".equals(ExtractionSector.oreWords(Resource.COPPER, Deposit.FieldType.SULPHIDE))
                && "limestone".equals(ExtractionSector.oreWords(Resource.STONE, Deposit.FieldType.LIMESTONE))
                && "thermal coal field".equals(ExtractionSector.fieldWords(Resource.COAL, Deposit.FieldType.THERMAL))
                && "hard rock field".equals(ExtractionSector.fieldWords(Resource.STONE, Deposit.FieldType.HARD_ROCK))
                && "coal".equals(ExtractionSector.oreWords(Resource.COAL, null)));
        assertTrue("an Underground Coal Mine on a town with no coking coal says so in coal's words, read as the ground (ORE): "
                + coking, coking != null && coking.contains("coking coal") && !coking.contains(" ore ")
                && BuildCard.wordKind(coking) == BuildCard.WordKind.ORE
                && BuildCard.wordKind(big.wanting()) == BuildCard.WordKind.ORE);

        // A quarry on limestone makes limestone: two stone sites by fiat, limestone (the first type).
        Quarrying q = g.getSectors().quarrying();
        int stoneSites = land.getSites(Resource.STONE);
        double stoneLeft = land.getOwnedAmount(Resource.STONE);
        land.restoreSites(Resource.STONE, 2, 2 * Resource.STONE.amountPerSite());
        BuildingsTemplate quarry = bm.getTemplate(Quarrying.QUARRY);
        BuildCard.Stands at = BuildCard.stands(g, quarry);
        double row = quarry.makes(Good.AGGREGATE);
        report("fixture: two stone sites by fiat, limestone; a Quarry's row makes aggregate",
                land.getSites(Resource.STONE, Deposit.FieldType.LIMESTONE) == 2 && row > 0, Formats.INSTANCE.count(row) + " t");
        assertTrue("a Quarry's card: either type, and one more stands on limestone - it makes the row's tonnes of limestone,"
                + " not aggregate (Quarrying.madeBy())", at != null && at.anyType() && at.fits()
                && at.makes().equals(q.madeBy(quarry)) && at.makes().getOrDefault(Good.LIMESTONE, 0.0) == row
                && !at.makes().containsKey(Good.AGGREGATE));
        boolean limeOut = false;
        for (BuildCard.Outlet o : BuildCard.outlets(g, quarry)) limeOut |= o.good() == Good.LIMESTONE;
        assertTrue("...and where it goes is limestone's buyers", limeOut);
        land.restoreSites(Resource.STONE, stoneSites, stoneLeft);
    }

    /** c. A works on imported feed fails the money gate: the card's "this one:" is the planner's, in its words. */
    static void moneyGate(Game g) {
        BusinessInvestment plans = g.getBusinessInvestment();
        BusinessDebtManager credit = g.getEconomyManager().getBusinessDebtManager();
        HeavyIndustry steel = g.getSectors().heavyIndustry();
        BuildingsTemplate pellets = g.getBuildingManager().getTemplate(HeavyIndustry.PELLETISING_PLANT);
        double prime = credit.getPrimeRate();
        BuildCard.Weighed w = BuildCard.weighed(g, pellets);
        // Caused: if it earns over the bar at today's prime, prime raised until it does not.
        if (w.failed() == null && w.earns() > 0) {
            credit.setPrimeRate(prime + 2 * (12 * w.earns() / w.cost()) + plans.getExpectedInflation());
            w = BuildCard.weighed(g, pellets);
        }
        report("fixture: a Pelletising Plant in a town that digs no ore - its feed imported - fails only the money gate",
                g.getSectors().byKey(Sectors.MINING).getCapacity(Good.IRON) == 0 && w.failed() == SpreadPlanner.Gate.MONEY,
                String.format("earns %s on %s, the bar %s; %s", Formats.INSTANCE.amount(w.earns()), Formats.INSTANCE.amount(w.cost()),
                        Formats.INSTANCE.amount(w.hurdle()), w.why()));
        SpreadPlanner.Candidate c = steel.appraise(pellets, plans);
        // City.moneyText includes interest on the wait for this plant (BA1).
        // At chained world prices (CU2) the plant earns, so the refusal names the interest hurdle.
        MoneyText moneyRefusal = steel.planner().city(steel, plans, g).moneyText(pellets, w.earns(), w.cost());
        assertTrue("its refusal is the planner's money gate in its own words (SpreadPlanner.City.moneyText()), on its whole cost - the plant"
                + " alone, no van and no truck in it, since the pellets and their feed are bulk and go by Haulage's trucks (FR2) - with"
                + " its city legs at the quote in what it earns", w.why().equals(Formats.INSTANCE.read(c.refusal(SpreadPlanner.Gate.MONEY)))
                && moneyRefusal != null && w.why().equals(Formats.INSTANCE.read(moneyRefusal.render()))
                && w.fleet() == 0 && w.vans() == 0
                && Math.abs(w.cost() - plans.getCostOf(pellets, 1)) <= 1e-9 * w.cost()
                && ProcessingSector.cityLegs(pellets, 1, steel.legPrice()) > 0);
        BuildCard.Investors inv = BuildCard.investors(g, pellets);
        assertTrue("the card's \"this one:\" is it - the planner asks before consider() - unless the sector's word already"
                + " names it or investors are building one: " + inv.word(), inv.planned() != null
                && inv.showPlanned() == (!inv.theirs() && !inv.word().contains(pellets.getName()))
                && BuildCard.appraise(g, pellets).planned().why().equals(w.why()));
        credit.setPrimeRate(prime);
    }

    /** d. A self-powered works and a yard on the city's old metal: the template's and the owner's own figures. */
    static void ownPowerAndOldMetal(Game g) {
        BuildingManager bm = g.getBuildingManager();
        HeavyIndustry steel = g.getSectors().heavyIndustry();
        BuildingsTemplate furnace = bm.getTemplate(HeavyIndustry.BLAST_FURNACE), shop = bm.getTemplate(HeavyIndustry.OXYGEN_STEEL_SHOP),
                pulp = bm.getTemplate(WoodProducts.PULP_MILL), yard = bm.getTemplate(HeavyIndustry.SCRAP_YARD);
        BuildCard.Power bf = BuildCard.power(g, furnace), os = BuildCard.power(g, shop), pm = BuildCard.power(g, pulp);
        assertTrue(String.format("a Blast Furnace makes %,.0f kW of its own, draws %,d and sells the rest at the works' price: the"
                + " template's (powerSold()) times Iron & Steel's worksTariff()", furnace.getGen(), furnace.getElectricityConsumption()),
                bf != null && bf.gen() == furnace.getGen() && bf.draw() == furnace.getElectricityConsumption()
                && bf.sold() == furnace.powerSold() && bf.sold() > 0 && bf.bought() == 0
                && Double.doubleToLongBits(bf.soldValue()) == Double.doubleToLongBits(furnace.powerSold() * steel.worksTariff()));
        assertTrue("...an Oxygen Steel Shop makes less than it draws, and buys the rest; a Pulp Mill draws none and sells it all;"
                + " a Scrap Yard makes none", os != null && os.sold() == 0 && os.bought() == shop.powerBought() && os.bought() > 0
                && pm != null && pm.draw() == 0 && pm.sold() == pulp.getGen() && BuildCard.power(g, yard) == null);

        OldMetal.Pool pool = g.getOldMetal().steel();
        quietly(() -> g.buildStack(yard, 1, true));
        BuildCard.OldMetalBought o = BuildCard.oldMetal(g, yard);
        report("fixture: a Scrap Yard standing in the town", bm.getQuantity(yard.getId()) >= 1,
                Formats.INSTANCE.count(pool.lastArisen()) + " t of old steel arose last month");
        assertTrue("its card buys the city's old steel: its intake (oldMetal()), Iron & Steel's price - PAY_SHARE of scrap's"
                + " export price - what arose last month, what the yards standing take and the rest, each the model's",
                o != null && o.metal() == Good.STEEL && o.intake() == yard.oldMetal(Good.STEEL)
                && Double.doubleToLongBits(o.price()) == Double.doubleToLongBits(steel.oldSteelPrice())
                && Math.abs(o.price() - OldMetal.PAY_SHARE * g.getMarkets().get(Good.SCRAP).exportPrice()) <= 1e-12 * o.price()
                && o.arisen() == pool.lastArisen() && o.standingTake() == steel.oldSteelIntake()
                && o.standingTake() == bm.getQuantity(yard.getId()) * yard.oldMetal(Good.STEEL)
                && o.spare() == Math.max(0, pool.lastArisen() - steel.oldSteelIntake()));
        BuildCard.Weighed w = BuildCard.weighed(g, yard);
        assertTrue("...and with less old steel arising past the yards standing than one more takes, its sector's feed gate"
                + " refuses it, in its words: " + w.why(), o.spare() >= SpreadPlanner.FEED_GATE * o.intake()
                || w.failed() == SpreadPlanner.Gate.FEED && w.why().startsWith("too little old steel"));
        CopperRefining copper = g.getSectors().copperRefining();
        BuildingsTemplate scrapCu = bm.getTemplate(CopperRefining.SCRAP_REFINERY);
        BuildCard.OldMetalBought cu = BuildCard.oldMetal(g, scrapCu);
        assertTrue("a Scrap Copper Refinery's buys the city's old copper the same way: Copper Refining's price and spare",
                cu != null && cu.metal() == Good.COPPER && cu.intake() == scrapCu.oldMetal(Good.COPPER)
                && Double.doubleToLongBits(cu.price()) == Double.doubleToLongBits(copper.oldCopperPrice())
                && cu.arisen() == g.getOldMetal().copper().lastArisen() && cu.spare() == copper.spareOldCopper()
                && BuildCard.oldMetal(g, furnace) == null);
    }

    /** e. Who buys what it makes: the sectors here whose buildings use a good, its owner's own works first, or it ships. */
    static void whoBuys(Game g) {
        BuildingManager bm = g.getBuildingManager();
        // buyers() against a count of its own: every sector whose catalogue holds a building it knows that uses the good (R6b: not the near future's in a city founded today's way).
        boolean same = true;
        for (Good good : Good.values()) {
            Set<String> expect = new HashSet<>();
            for (BuildingsTemplate t : bm.getTemplates()) {
                Sector s = g.getSectors().ownerOf(t);
                if (bm.isTemplateKnown(t) && t.uses(good) > 0 && s != null && s.key().equals(t.getSector())) expect.add(s.key());
            }
            Set<String> got = new HashSet<>();
            for (BuildCard.Buyer b : BuildCard.buyers(g, good)) {
                got.add(b.sector().key());
                same &= b.takes() == b.sector().getInputAtCapacity(good);
            }
            same &= got.equals(expect);
        }
        assertTrue("every good's buyers are the sectors whose buildings use it, each taking its standing buildings' need at"
                + " nameplate (Sector.getInputAtCapacity())", same);
        BuildingsTemplate smelter = bm.getTemplate(CopperRefining.SMELTER), panels = bm.getTemplate(WoodProducts.PANEL_MILL),
                saw = bm.getTemplate(WoodProducts.SAWMILL);
        BuildCard.Outlet acid = null, anode = null, board = null, chips = null;
        for (BuildCard.Outlet o : BuildCard.outlets(g, smelter)) { if (o.good() == Good.ACID) acid = o; if (o.good() == Good.ANODE) anode = o; }
        for (BuildCard.Outlet o : BuildCard.outlets(g, panels)) if (o.good() == Good.PANELS) board = o;
        for (BuildCard.Outlet o : BuildCard.outlets(g, saw)) if (o.good() == Good.RESIDUES) chips = o;
        CopperMining cm = g.getSectors().copperMining();
        assertTrue("a Copper Smelter's acid goes to copper's leach plants and gold's mill at nameplate; its anode to its"
                + " own refineries first", acid != null && acid.made() == smelter.makes(Good.ACID) && !acid.ships()
                && acid.others().size() == 2 && acid.others().get(0).sector() == cm
                && acid.others().get(0).takes() == cm.getInputAtCapacity(Good.ACID)
                && acid.others().get(1).sector() == g.getSectors().goldMining()
                && acid.others().get(1).takes() == g.getSectors().goldMining().getInputAtCapacity(Good.ACID)
                && anode != null && anode.captive() && anode.ownTakes() == g.getSectors().copperRefining().getInputAtCapacity(Good.ANODE));
        assertTrue("a Panel Mill's panels: nobody here buys them, they ship (until the construction upgrade); a Sawmill's"
                + " residues go to its own mills first", board != null && board.ships() && chips != null && chips.captive()
                && !chips.ships());
        // ...and each of the nine pages ends on who buys what it makes: a line a good, "it ships" exactly when nobody does.
        int pages = 0;
        boolean lines = true;
        for (Sector s : g.getSectors().all()) {
            if (!(s instanceof ProcessingSector || s instanceof ExtractionSector)) continue;
            pages++;
            List<Sector.Line> chain = BuildCard.chainLines(g, s);
            int at = -1;
            for (int i = 0; i < chain.size(); i++) if (chain.get(i).label().startsWith("Who buys it here")) at = i;
            if (at < 0 || chain.size() - at - 1 != s.goodsMade().size()) { lines = false; continue; }
            int i = at + 1;
            for (Good good : s.goodsMade()) {
                boolean nobody = !s.captive(good);
                for (BuildCard.Buyer b : BuildCard.buyers(g, good)) nobody &= b.sector() == s;
                lines &= chain.get(i).label().equals(good.label()) && nobody == chain.get(i).value().endsWith("it ships");
                i++;
            }
        }
        assertTrue("each of the ten industries' pages says who here buys each good it makes, or that it ships", pages == 10 && lines);
    }

    /** f. E on a forest town: the card's crew rule is Forestry's, and its refusal the plan's own words. */
    static void crewRule(Path root) {
        Game f = ForestryCheck.forestTown(new GameFiles(root.resolve("forest"), root.resolve("forest-no-legacy")));
        Forestry fo = f.getSectors().forestry();
        BuildingsTemplate camp = f.getBuildingManager().getTemplate(Forestry.LOGGING_CAMP);
        MaterialsCheck.handWorkers(f);
        // The law leaves 10 km2 cuttable: less than a Logging Camp's 120 months.
        ForestryCheck.protect(f, 10 * ForestryCheck.M3_A_KM2);
        BusinessInvestment.Decision d = fo.plan(f.getBusinessInvestment(), f);
        BuildCard.CrewRule rule = BuildCard.crewRule(f, camp);
        report("fixture: a forest town with 10 km2 cuttable - its plan holds in E's words", !d.build && d.reason.contains("would last")
                && camp == BuildCard.smallestCrew(f), d.reason);
        BuildCard.Weighed w = BuildCard.weighed(f, camp);
        assertTrue("a Logging Camp's card: no room under E, none more, and its refusal the plan's own words, to the letter",
                !rule.room() && rule.more() == 0 && rule.cuttable() == f.getLandManager().cuttableForest()
                && rule.committed() == fo.crewsCut(true) && rule.cut() == Forestry.cutOf(camp)
                && w != null && w.failed() == SpreadPlanner.Gate.FEED && w.why().equals(Formats.INSTANCE.read(d.reason)));
        ForestryCheck.protect(f, f.getLandManager().getRemaining(Resource.FOREST));
        rule = BuildCard.crewRule(f, camp);
        double horizon = Forestry.FOREST_CREW_MONTHS;
        report("the whole forest cuttable: room for N more Logging Camps exactly where E allows N and not N + 1, and it carries"
                        + " cuttable / (120 x a camp's cut) in all", rule.room() && rule.more() > 0
                        && Forestry.roomFor(rule.cuttable(), rule.committed() + (rule.more() - 1) * rule.cut(), camp)
                        && !Forestry.roomFor(rule.cuttable(), rule.committed() + rule.more() * rule.cut(), camp)
                        && rule.carries() == (int) Math.floor(rule.cuttable() / (horizon * rule.cut()))
                        && rule.monthsWith() == rule.cuttable() / (rule.committed() + rule.cut()),
                String.format("%,.0f m3: room for %d more, carries %d", rule.cuttable(), rule.more(), rule.carries()));
    }

    /** g. The land office's hover by type: an offer's fields by type add up to its fields. */
    static void hoverByType(Game g) {
        CityLand land = g.getCityLand();
        World w = World.of(land.key());
        boolean adds = true;
        int offers = 0;
        for (LandParcel p : g.getLandManager().getMarket().getListing()) {
            offers++;
            for (Resource r : Resource.values()) {
                if (!r.inFields()) continue;
                long[] by = land.sitesOnByType(p, r);
                int[] sites = new int[CityLand.KINDS];
                land.fieldsOn(p.getX0(), p.getY0(), p.getX1(), p.getY1(), sites, new double[CityLand.KINDS]);
                long sum = 0;
                for (long n : by) sum += n;
                adds &= sum == sites[r.ordinal()] && sum == p.getSites(r) && by.length == r.typesOf().size();
            }
        }
        assertTrue("every offer standing: its fields of each resource by type add up to its sites (CityLand.fieldsOn()), as"
                + " listed (" + offers + " offers)", offers > 0 && adds);
        // Caused: an offer drawn round the oxide and the sulphide copper fields nearest the town, its ground unowned.
        for (Deposit.FieldType type : new Deposit.FieldType[] { Deposit.FieldType.SULPHIDE, Deposit.FieldType.OXIDE }) {
            Deposit field = unownedNearest(g, w, Resource.COPPER, type, Integer.MAX_VALUE);
            LandParcel p = g.getLandManager().getMarket().measure(new GridOffers.Rect(0, 0, 0, field.x(), field.y(),
                    field.x() + 1, field.y() + 1));
            long[] by = land.sitesOnByType(p, Resource.COPPER);
            int at = Resource.COPPER.typesOf().indexOf(type);
            report("an offer on the " + type.name().toLowerCase(Locale.ROOT) + " field nearest the town: its copper sites, all of"
                            + " that type", by[at] == field.sites() && by[1 - at] == 0 && p.getSites(Resource.COPPER) == field.sites(),
                    String.format("%d site(s) at %d,%d: %d sulphide, %d oxide", field.sites(), field.x(), field.y(), by[0], by[1]));
        }
    }

    /** h. Build's field payback by type (0.7.142): an offer's iron fields weighed by the mine that fits each, not Iron Mines on all. */
    static void paybackByType(Game g) {
        World w = World.of(g.getCityLand().key());
        Deposit hem = unownedNearest(g, w, Resource.IRON, Deposit.FieldType.HEMATITE, 19);
        Deposit mag = unownedNearest(g, w, Resource.IRON, Deposit.FieldType.MAGNETITE, Integer.MAX_VALUE);
        LandMarket market = g.getLandManager().getMarket();
        LandParcel onHem = market.measure(new GridOffers.Rect(0, 0, 0, hem.x(), hem.y(), hem.x() + 1, hem.y() + 1));
        LandParcel onMag = market.measure(new GridOffers.Rect(0, 0, 0, mag.x(), mag.y(), mag.x() + 1, mag.y() + 1));
        List<BuildAdvice.FieldMines> h = BuildAdvice.fieldMines(g, onHem), m = BuildAdvice.fieldMines(g, onMag);
        report("fixture: offers on the nearest hematite field under twenty sites and the nearest magnetite field",
                onHem.getDeposits() == hem.sites() && onMag.getDeposits() == mag.sites(),
                String.format("%d hematite site(s), %d magnetite", hem.sites(), mag.sites()));
        boolean magOnly = !m.isEmpty();
        for (BuildAdvice.FieldMines f : m) magOnly &= f.type() == Deposit.FieldType.MAGNETITE && f.mine() != null
                && f.mine().site().type() == Deposit.FieldType.MAGNETITE && f.count() * f.mine().site().sites() <= f.sites();
        assertTrue("the magnetite field is filled with magnetite works, never an Iron Mine, no more sites than it holds", magOnly);
        double[] byType = BuildAdvice.fieldEarnings(g, onHem), old = BuildAdvice.fieldEarnings(g, hem.sites());
        assertTrue("the hematite field under twenty sites takes Iron Mines alone, and its earnings are the old rule's for its"
                + " sites, to the bit", h.size() == 1 && h.get(0).mine().getId() == Mining.IRON_MINE && h.get(0).count() == hem.sites()
                && byType[0] == old[0] && Double.doubleToLongBits(byType[1]) == Double.doubleToLongBits(old[1]));
        BuildAdvice.Payback p = BuildAdvice.ironPayback(g, onMag);
        double[] e = BuildAdvice.fieldEarnings(g, onMag);
        assertTrue("Build's payback on the magnetite offer is its by-type earnings", p.mines() == (int) e[0] && p.earns() == e[1]);
    }

    static void paybackOfMixedMineCrews() throws Exception {
        Game game = new Game(GameFiles.scratch("field-mixed-crews"), Founding.defaults()
                .withWorldSeed(MiningCheck.IRON_SEED).withUnfitted(true));
        HistoricalRecipeCheck.silent(game::run);
        HistoricalRecipeCheck.allExcept(game, null);
        MaterialsCheck.handWorkers(game);
        BuildingManager buildings = game.getBuildingManager();
        BuildingsTemplate mine = buildings.getTemplate(Mining.IRON_MINE);
        BuildingsStacks stack = buildings.getStack(mine);
        if (stack == null) {
            buildings.addStack(mine, 2, true);
            stack = buildings.getStack(mine);
        } else {
            stack.addQuantity(2 - stack.getQuantity());
        }
        String shovel = mine.recipePieceId();
        stack.setUnfitted(shovel, 2);
        var economy = game.getEconomyManager();
        economy.getMarkets().get(Good.MACHINERY).setLocalPrice(0.0001);
        economy.getMarkets().get(Good.DIESEL).setLocalPrice(0.00001);
        GoodsMarket ore = economy.getMarkets().get(Good.IRON);
        ore.setWorldPrices(Double.NaN, Good.IRON.worldExportPrice() * 1000);
        double[] wages = economy.getWageRates();
        java.util.Arrays.fill(wages, 0.5);
        economy.updateWages(wages, new long[wages.length]);
        HistoricalRecipeCheck.run(game);

        BusinessInvestment plans = game.getBusinessInvestment();
        Sector mining = game.getSectors().mining();
        long[] standing = new long[wages.length];
        for (JobType job : JobType.values()) standing[job.ordinal()] = stack.getTotalJobs(job);
        mining.updateWages(wages, standing);
        NewUnit selected = plans.newUnit(mine, 1);
        double home = plans.forecast(mining, ore) - mining.getCapacity(Good.IRON) - mining.getPipeline(Good.IRON);
        report("fixture: shovel-loaded openings beside two hand-loaded Iron Mines, with two crews available and no home demand",
                selected.proposed() && selected.fitted().contains(shovel) && mining.staffableCount(mine, 2) == 2
                && home <= 0, selected.fitted() + ", staffable " + mining.staffableCount(mine, 2) + ", home " + home);

        World world = World.of(game.getCityLand().key());
        Deposit hem = unownedNearest(game, world, Resource.IRON, Deposit.FieldType.HEMATITE, 19);
        LandParcel offer = game.getLandManager().getMarket().measure(new GridOffers.Rect(0, 0, 0, hem.x(), hem.y(), hem.x() + 1, hem.y() + 1));
        int staffable = mining.staffableCount(mine, hem.sites());
        double first = plans.order(Sectors.MINING, mine, 1).profit();
        double before = minePayroll(stack, wages);
        double[] hired = new double[Math.max(2, staffable) + 1];
        for (int i = 1; i < hired.length; i++) {
            stack.addQuantity(1);
            game.getRecipes().apply(game);
            hired[i] = minePayroll(stack, wages) - before;
        }
        stack.removeQuantity(hired.length - 1);
        stack.setUnfitted(shovel, 2);
        game.getRecipes().apply(game);
        double expected = 2 * first + 2 * hired[1] - hired[2];
        report("fixture: two profitable openings hire a different crew from twice the first", first > 0 && expected > first
                && Math.abs(hired[2] - 2 * hired[1]) > 1e-6, first + ", opening payrolls " + hired[1] + " and " + hired[2]);
        double[] projected = BuildAdvice.fieldEarnings(game, 2);
        report("iron field payback charges for two mines' measured hiring", projected[0] == 2 && Math.abs(projected[1] - expected) < 1e-8,
                projected[1] + " against " + expected);
        BuildAdvice.Payback payback = BuildAdvice.ironPayback(game, offer);
        double forOffer = staffable * (first + hired[1]) - hired[staffable];
        report("the typed offer shown by Build charges for the actual crew of all its profitable mines",
                staffable >= 2 && payback.mines() == staffable && Math.abs(payback.earns() - forOffer) < 1e-8,
                payback.earns() + " against " + forOffer);

        double oneMine = selected.makes(Good.IRON);
        double demand = mining.getCapacity(Good.IRON) + mining.getPipeline(Good.IRON) + oneMine;
        double[] history = ore.getTakenHistory();
        java.util.Arrays.fill(history, demand);
        ore.restoreTakenHistory(history);
        ore.restoreStrike(0, 0, demand);
        double export = ore.netExportPrice();
        ore.setLocalPrice(export * 1.5);
        double premium = oneMine * (ore.getLocalPrice() - export) * mining.plannedRate(selected);
        double room = plans.makerRoom(mining, Good.IRON);
        double[] localPair = BuildAdvice.fieldEarnings(game, 2);
        BuildAdvice.Payback localOffer = BuildAdvice.ironPayback(game, offer);
        report("two proposed mines share room for one at the local price, and the second keeps its full export proceeds",
                Math.abs(room - oneMine) < 1e-8 && premium > 0 && localPair[0] == 2
                        && Math.abs(localPair[1] - expected - premium) < 1e-8,
                "room " + room + ", one mine " + oneMine + ", local premium " + premium + ", pair earns " + localPair[1]);
        report("the typed iron offer sells the same one mine at home and prices all the other mines at export",
                localOffer.mines() == staffable && Math.abs(localOffer.earns() - forOffer - premium) < 1e-8,
                localOffer.earns() + " against " + (forOffer + premium));
    }

    private static double minePayroll(BuildingsStacks stack, double[] wages) {
        double cost = 0;
        for (JobType job : JobType.values()) cost += stack.getTotalJobs(job) * wages[job.ordinal()];
        return cost;
    }

    /** The field of a type nearest the town's founding site whose centre plot nobody owns, of at most `maxSites` sites. */
    static Deposit unownedNearest(Game g, World w, Resource r, Deposit.FieldType type, int maxSites) {
        CityLand land = g.getCityLand();
        long fx = w.foundingX(), fy = w.foundingY();
        int cx = (int) (fx / World.CELL), cy = (int) (fy / World.CELL);
        for (int ring = 0; ring < World.CELLS; ring++) {
            Deposit best = null;
            double far = Double.MAX_VALUE;
            for (int y = cy - ring; y <= cy + ring; y++) {
                for (int x = cx - ring; x <= cx + ring; x++) {
                    if (Math.max(Math.abs(x - cx), Math.abs(y - cy)) != ring) continue;
                    if (x < 0 || y < 0 || x >= World.CELLS || y >= World.CELLS) continue;
                    for (Deposit d : w.fieldsInCell(y * World.CELLS + x, r)) {
                        if (d.type() != type || d.sites() > maxSites || land.ownsPlot(d.x(), d.y())) continue;
                        double dist = Math.hypot(d.x() - fx, d.y() - fy);
                        if (dist < far) { far = dist; best = d; }
                    }
                }
            }
            if (best != null) return best;
        }
        throw new IllegalStateException("no unowned " + type + " field on " + w);
    }

    /* =====================================================================
       13. A BERTH'S PAYBACK, THE OWNER AND THE DEPOT'S LINE (FR4, 2026-10-20)
       ===================================================================== */

    static void theBerthAndTheDepot(Path root, Game town) {
        out.println("\n--- 13. a berth's payback, the owner and the depot's line (FR4) ---");
        berthPayback(root);
        freightsCards(town);
    }

    /** Whether the card's payback for every terminal of the measure's kind says what the advice would do: it pays back (PAYS, or UPKEEP, which the break-even does not see) exactly when portTerminal() orders that terminal, with the others passed over, on the same uncovered tonnes. */
    static boolean agreesWithAdvice(Game g, List<BuildingsTemplate> ports, BuildAdvice.Measure m) {
        Map<BuildingsTemplate, Long> site = BuildAdvice.onSite(g, m);
        double uncovered = BuildAdvice.portUncovered(g, m, site);
        boolean ok = true;
        for (BuildingsTemplate t : ports) {
            if (t.berthCargo() != m.cargo()) continue;
            Set<BuildingsTemplate> others = new HashSet<>(ports);
            others.remove(t);
            boolean advised = BuildAdvice.portTerminal(g, m, site, others) == t;
            BuildAdvice.BerthPayback p = BuildCard.payback(g, t);
            boolean says = p.state() == BuildAdvice.BerthState.PAYS || p.state() == BuildAdvice.BerthState.UPKEEP;
            ok &= advised == says && Double.doubleToLongBits(p.uncovered()) == Double.doubleToLongBits(uncovered);
        }
        return ok;
    }

    static boolean finite(double... v) {
        for (double d : v) if (!Double.isFinite(d)) return false;
        return true;
    }

    static void berthPayback(Path root) {
        GameFiles files = new GameFiles(root.resolve("berthcard"), root.resolve("berthcard-no-legacy"));
        Game g = new Game(files);
        quietly(() -> {
            g.newGame();
            g.setCashForTest(Founding.WEALTHY_CASH * 100);
        });
        BuildingManager bm = g.getBuildingManager();
        BuildingsTemplate berth = template(g, "Bulk Berth"), terminal = template(g, "Bulk Terminal");
        List<BuildingsTemplate> ports = new ArrayList<>();
        for (BuildingsTemplate t : bm.getTemplates()) if (Ports.isPort(t)) ports.add(t);
        Ports.Cargo kind = Ports.Cargo.DRY_BULK;
        BuildAdvice.Measure m = BuildAdvice.Measure.port(kind);
        double berthMonth = Ports.berthMonth(berth), terminalMonth = Ports.berthMonth(terminal);
        double atBerth = Ports.WORTH_A_BERTH * berthMonth, atTerminal = Ports.WORTH_A_BERTH * terminalMonth;
        TaxPolicy dues = g.getEconomyManager().getTaxPolicy();

        // ---- only a terminal's card has one ----
        boolean only = ports.contains(berth) && ports.contains(terminal);
        for (BuildingsTemplate t : bm.getTemplates()) only &= (BuildCard.payback(g, t) != null) == Ports.isPort(t);
        assertTrue("A SEA TERMINAL'S CARD HAS A PAYBACK AND NO OTHER BUILDING'S - the Strategic Reserve's, the Tank Farm's and a"
                + " Paved Road's have none", only && BuildCard.payback(g, template(g, "Strategic Reserve")) == null
                && BuildCard.payback(g, template(g, "Paved Road")) == null);

        // ---- a kind with no cargo: no payback, and no NaN in what the card prints ----
        boolean none = true;
        for (Ports.Cargo k : Ports.Cargo.values()) none &= g.getPorts().carriable(k) == 0;
        assertTrue("fixture: no cargo of any kind has crossed the boundary (a new city), the dues dial at its default",
                none && dues.getPortDues() == TaxPolicy.DEFAULT_PORT_DUES);
        boolean noCargo = true, printable = true;
        for (BuildingsTemplate t : ports) {
            BuildAdvice.BerthPayback p = BuildCard.payback(g, t);
            noCargo &= p.state() == BuildAdvice.BerthState.NO_CARGO && !p.pays() && Double.isNaN(p.years()) && p.carried() == 0
                    && p.dues() == 0 && p.uncovered() == 0 && p.terminal() == t;
            printable &= finite(p.carriable(), p.uncovered(), p.needed(), p.berthMonth(), p.carried(), p.duesRate(), p.dues(),
                    p.upkeep(), p.price(), p.carriedAYear());
        }
        assertTrue("A KIND WITH NO CARGO READS NO PAYBACK: NO_CARGO, no years, no tonnes carried and no dues, for every terminal", noCargo);
        assertTrue("...and not a NaN or an infinity in any other figure the card prints (the years alone are NaN, the sentinel for none)", printable);
        bits("...the price is the one the Build button charges", BuildCard.payback(g, berth).price(), g.quoteBuild(berth, 1).total);

        // ---- the coast, then dry bulk crossing with no berth ----
        PortCheck.quiet = quiet;
        boolean coast = PortCheck.buyCoast(g);
        assertTrue("fixture: the city buys an offer that runs out to the sea", coast && g.hasCoastFor(berth, 1));
        if (!coast) return;
        quietly(() -> g.setCashForTest(Founding.WEALTHY_CASH * 100));

        BuildAdviceCheck.causeDryBulk(g, atBerth);
        BuildAdvice.BerthPayback b = BuildCard.payback(g, berth), tm = BuildCard.payback(g, terminal);
        assertTrue("AT A BERTH'S WORTH_A_BERTH OF TONNES: the Bulk Berth's card PAYS BACK, and the Bulk Terminal's is SHORT of tonnes",
                b.state() == BuildAdvice.BerthState.PAYS && b.pays() && tm.state() == BuildAdvice.BerthState.SHORT && !tm.pays());
        assertTrue("...and the card says what the advice does (portTerminal() orders the Bulk Berth, not the Terminal)",
                agreesWithAdvice(g, ports, m) && BuildAdvice.portTerminal(g, m, Map.of(), Set.of(terminal)) == berth);
        bits("...it carries the tonnes uncovered, all of them, a month", b.carried(), Math.min(berthMonth, atBerth));
        bits("...at the advice's uncovered tonnes", b.uncovered(), BuildAdvice.portUncovered(g, m, BuildAdvice.onSite(g, m)));
        bits("...the tonnes the advice waits for are WORTH_A_BERTH over the dial of its month", b.needed(), Ports.WORTH_A_BERTH / dues.getPortDues() * berthMonth);
        bits("...its dues are the tonnes it carries at the rate struck a tonne", b.dues(), b.carried() * b.duesRate());
        bits("...its years are its price over a year's dues less its upkeep", b.years(), b.price() / ((b.dues() - b.upkeep()) * 12));
        assertTrue("...a payback of years above nothing", b.years() > 0 && Double.isFinite(b.years()) && b.dues() > 0);
        assertTrue("...the shortfall's figures: the Terminal's tonnes needed are the Berth's scaled by their months, its years NaN",
                Math.abs(tm.needed() / b.needed() - terminalMonth / berthMonth) < 1e-9 && Double.isNaN(tm.years()));

        BuildAdviceCheck.causeDryBulk(g, Math.nextDown(atBerth));
        assertTrue("A HAIR UNDER IT: the Bulk Berth is SHORT too, and the card agrees with the advice",
                BuildCard.payback(g, berth).state() == BuildAdvice.BerthState.SHORT && agreesWithAdvice(g, ports, m));

        BuildAdviceCheck.causeDryBulk(g, atTerminal);
        BuildAdvice.BerthPayback b2 = BuildCard.payback(g, berth), tm2 = BuildCard.payback(g, terminal);
        assertTrue("AT THE TERMINAL'S WORTH_A_BERTH: both cards pay back, each judged alone, as portTerminal() asks them with the other"
                + " passed over", b2.pays() && tm2.pays() && agreesWithAdvice(g, ports, m));
        bits("...the Bulk Berth carries its whole month (the tonnes uncovered are more)", b2.carried(), berthMonth);
        assertTrue("...MORE TONNES CARRIED, FEWER YEARS: the Berth at its full month pays back in fewer years than at 60% of it",
                b2.years() < b.years());

        // ---- the dial ----
        double half = Ports.WORTH_A_BERTH / 2 * berthMonth;
        BuildAdviceCheck.causeDryBulk(g, half);
        assertTrue("fixture: half the threshold is no berth's worth at the default dial",
                BuildCard.payback(g, berth).state() == BuildAdvice.BerthState.SHORT);
        dues.setPortDues(2);
        assertTrue("THE DIAL AT 2, AT HALF THE THRESHOLD: the Bulk Berth pays back, and the card agrees with the advice",
                BuildCard.payback(g, berth).pays() && agreesWithAdvice(g, ports, m));
        dues.setPortDues(0);
        BuildAdviceCheck.causeDryBulk(g, atTerminal * 4);
        BuildAdvice.BerthPayback off = BuildCard.payback(g, berth);
        assertTrue("THE DIAL AT 0 - NO DUES, NO PAYBACK: NO_DUES for every terminal however many tonnes, no NaN but the years",
                off.state() == BuildAdvice.BerthState.NO_DUES && Double.isNaN(off.years()) && off.dues() == 0
                        && Double.isNaN(off.needed()) && agreesWithAdvice(g, ports, m));
        dues.setPortDues(TaxPolicy.DEFAULT_PORT_DUES);

        // ---- upkeep ----
        BuildAdviceCheck.causeDryBulk(g, atBerth);
        double kept = berth.getUpkeep();
        berth.setUpkeep(BuildCard.payback(g, berth).dues() * 2);
        BuildAdvice.BerthPayback eaten = BuildCard.payback(g, berth);
        berth.setUpkeep(kept);
        assertTrue("A BERTH WHOSE UPKEEP IS MORE THAN ITS DUES is UPKEEP, no years - the break-even does not see its upkeep, the card does",
                eaten.state() == BuildAdvice.BerthState.UPKEEP && Double.isNaN(eaten.years()) && eaten.upkeep() > eaten.dues());

        // ---- the dues rate is the port dues' own, and a berth standing covers what crosses ----
        double rate = BuildCard.payback(g, berth).duesRate() / dues.getPortDues();
        quietly(() -> {
            bm.addStack(berth, 1, true);
            g.getLandManager().allocate(berth.getLandSqFt());
        });
        double model = g.getSectors().freight().portDivision().duesRateOf(kind, berthMonth);
        assertTrue("THE DUES RATE IS THE PORT DUES' OWN: PortDivision.duesRateOf() with the berth standing is the rate the card struck for"
                + " it before it stood", model > 0 && Math.abs(model - rate) <= 1e-9 * model);
        BuildAdviceCheck.causeDryBulk(g, berthMonth / 2);
        BuildAdvice.BerthPayback covered = BuildCard.payback(g, berth);
        assertTrue("ONE BERTH STANDING FOR TONNES THAT FILL HALF OF IT: COVERED for the Berth and the Terminal - cargo crosses, none is"
                + " left uncovered - and the card agrees with the advice",
                covered.state() == BuildAdvice.BerthState.COVERED && BuildCard.payback(g, terminal).state() == BuildAdvice.BerthState.COVERED
                        && covered.uncovered() == 0 && covered.carriable() > 0 && Double.isNaN(covered.years()) && agreesWithAdvice(g, ports, m));
    }

    /** Freight's cards: owned by Freight (the Rail cards no longer say "the rail sector"), and the Truck Depot's line is Haulage's own. */
    static void freightsCards(Game g) {
        ham.citybuildersim.sectors.Freight fr = g.getSectors().freight();
        ham.citybuildersim.sectors.Haulage h = fr.haulage();
        BuildingManager bm = g.getBuildingManager();

        boolean owned = true, slotted = true;
        List<String> names = new ArrayList<>();
        for (BuildCard.Group gr : BuildCard.groups(g, BuildAdvice.RAIL, null)) {
            for (BuildCard.Figures f : gr.cards()) {
                names.add(f.template().getName());
                owned &= BuildCard.ownerOf(g, f.template()).key().equals(Sectors.FREIGHT)
                        && BuildCard.investors(g, f.template()).owner().key().equals(Sectors.FREIGHT);
                slotted &= BuildCard.slot(f.template()).equals(Sectors.FREIGHT);
            }
        }
        assertTrue("THE RAIL AND DEPOT CARDS ARE OWNED BY FREIGHT - the owner the card names, its investors' line's and the slot the"
                + " month files its word under - " + names, owned && slotted && names.contains("Rail Depot") && names.contains("Truck Depot")
                && names.contains("Rail Spur"));
        // ...the screen words it from the owner, not from a name of its own: the old "the rail sector" is gone from its source.
        Path screen = Path.of("src/main/java/ham/citybuildersim/ui/BuildScreen.java");
        if (Files.exists(screen)) {
            try {
                String source = Files.readString(screen);
                assertTrue("...and Build's source no longer says \"Owned by the rail sector\" (the card's owner line reads the owner's key)",
                        !source.contains("Owned by the rail sector") && source.contains("BuildCard.ownerOf(ui.game, t).key()"));
            } catch (java.io.IOException e) {
                assertTrue("could not read Build's source: " + e, false);
            }
        } else {
            out.println("      (Build's source is not under the working folder: its owner line is not read)");
        }

        // ---- the Truck Depot's line ----
        BuildingsTemplate depot = template(g, "Truck Depot");
        assertTrue("only the Truck Depot has the line: a Rail Spur, a House and the Strategic Reserve have none",
                BuildCard.depot(g, depot) != null && BuildCard.depot(g, template(g, "Rail Spur")) == null
                        && BuildCard.depot(g, template(g, "House")) == null && BuildCard.depot(g, template(g, "Strategic Reserve")) == null);
        double room = depot.getTruckRoom(), margin = ham.citybuildersim.sectors.Haulage.DEPOT_ORDER_MARGIN * room;
        assertTrue("fixture: no Truck Depot stands or is on site, and the margin is a fraction of a depot's room",
                bm.countByName("Truck Depot") == 0 && h.depotRoom() == 0 && margin > 0 && margin < room);
        BuildCard.Depot d = BuildCard.depot(g, depot);
        bits("the line's trucks are Haulage's", d.trucks(), h.trucks());
        bits("...its depots' room", d.room(), h.depotRoom());
        bits("...the trucks past the room, on the street", d.onStreet(), h.onStreet());
        bits("...what it waits for is DEPOT_ORDER_MARGIN of the depot's room", d.waitsFor(), margin);
        assertTrue("...and it would build one exactly when Haulage would order this depot (depotToOrder())", d.wouldBuild() == (h.depotToOrder() == depot));

        double was = h.trucks();
        fr.setPantry(Good.TRUCKS, margin + room + 18);
        d = BuildCard.depot(g, depot);
        bits("with the fleet raised past the margin and no depot standing, every truck is on the street", d.onStreet(), margin + room + 18);
        report("...and the line says Freight would build one exactly when the order's own test does, and here that test says yes",
                d.wouldBuild() == (h.depotToOrder() == depot) && h.depotToOrder() == depot && d.wouldBuild(),
                "depotToOrder " + (h.depotToOrder() == null ? "none" : h.depotToOrder().getName()));
        fr.setPantry(Good.TRUCKS, 4);
        d = BuildCard.depot(g, depot);
        assertTrue("with four trucks and no depot: four over the room, and short of the margin Freight would not build one yet",
                d.onStreet() == 4 && !d.wouldBuild() && h.depotToOrder() == null && d.trucks() < d.waitsFor());
        fr.setPantry(Good.TRUCKS, was);
    }

    /* ============================ 14. THE LANDLORDS' CARD: THE LENDER'S TEST ============================ */

    /** Game.considerOnMortgage(), the landlords' order, run for one home with the funds and the rent given: the order the card is held to. */
    static void landlordsOrder(Game g, BuildingsTemplate home, double cash, double rent) {
        landlordsOrder(g, home, 1, cash, rent);
    }

    /** ...for n of them. */
    static void landlordsOrder(Game g, BuildingsTemplate home, long n, double cash, double rent) {
        try {
            java.lang.reflect.Method order = Game.class.getDeclaredMethod("considerOnMortgage", BusinessInvestment.Decision.class,
                    String.class, double.class, java.util.function.LongToDoubleFunction.class);
            order.setAccessible(true);
            BusinessInvestment.Decision one = new BusinessInvestment.Decision(Sectors.REAL_ESTATE, home, n, "the check's", true);
            HousingMarket.Forecast forecast = g.getSectors().realEstate().forecast();
            java.util.function.LongToDoubleFunction rentOf = count -> forecast == null ? rent : forecast.income(home, count) / count;
            quietly(() -> {
                try {
                    order.invoke(g, one, BuildCard.slot(home), cash, rentOf);
                } catch (ReflectiveOperationException e) {
                    throw new IllegalStateException("the landlords' order could not be run: " + e, e);
                }
            });
        } catch (NoSuchMethodException e) {
            throw new IllegalStateException("the landlords' order could not be found: " + e, e);
        }
    }

    /** Game.consider(), the month's own door, run for one home: the order from the estimate on. */
    static void landlordsConsider(Game g, BuildingsTemplate home) {
        try {
            java.lang.reflect.Method consider = Game.class.getDeclaredMethod("consider", BusinessInvestment.Decision.class, Investor.class);
            consider.setAccessible(true);
            BusinessInvestment.Decision one = new BusinessInvestment.Decision(Sectors.REAL_ESTATE, home, 1, "the check's", true);
            quietly(() -> {
                try {
                    consider.invoke(g, one, g.getSectorInvestor(Sectors.REAL_ESTATE));
                } catch (ReflectiveOperationException e) {
                    throw new IllegalStateException("the landlords' order could not be run: " + e, e);
                }
            });
        } catch (NoSuchMethodException e) {
            throw new IllegalStateException("the landlords' order could not be found: " + e, e);
        }
    }

    /** BuildScreen.lenderWords(), a package-private static of the build screen, read through reflection: it needs no toolkit (RunWorksCheck's way). */
    static String lenderWords(BuildCard.Gate gate) {
        try {
            Class<?> screen = Class.forName("ham.citybuildersim.ui.BuildScreen");
            java.lang.reflect.Method words = screen.getDeclaredMethod("lenderWords", BuildCard.Gate.class);
            words.setAccessible(true);
            return (String) words.invoke(null, gate);
        } catch (ReflectiveOperationException | LinkageError e) {
            return "(BuildScreen.lenderWords() could not be called: " + e + ")";
        }
    }

    /** Section 14 on g, a town of its own; shared is the town sections 1 to 13 read, whose House has no tenant after section 9. */
    static void theLender(Game g, Game shared) {
        out.println("\n--- 14. the landlords' card: the mortgage lender's test, the last gate of a landlord's home (I13-L) ---");
        String re = Sectors.REAL_ESTATE;
        BuildingsTemplate house = template(g, "House");
        BusinessInvestment plans = g.getBusinessInvestment();
        EconomyManager economy = g.getEconomyManager();
        BusinessDebtManager credit = economy.getBusinessDebtManager();

        // The premise of 14 and 15: a town with tenants for one more House (HF1's dry run, 2026-12-05). On HF1's path
        // the shared town at month 26 draws no newcomers: Migration's target is 2,053, under its 2,103 people, with 73
        // out of work and an asked burden of 0.407 (main's town had 57 out of work and 0.368, and its target was 237 over).
        // So a new House lets only to the unhoused left over, and the three Houses section 9 places in its pipeline take
        // them. It let for nothing, and nine lines here read a lender refusing a rent of $0. A real lender refuses a home
        // in a town losing people too. These sections test the lender's sums on a home that lets, so they read a town of
        // their own (main()), and this line says so when a town has no tenant for one.
        {
            double till = economy.getSectorCash(re), cost = g.doorPriceOf(house, 1);
            economy.setSectorCash(re, 2 * Mortgage.ownFundsFor(cost));
            double rent = g.lenderTest(re, house).rent();
            economy.setSectorCash(re, till);
            assertTrue(String.format("fixture: a town with tenants for one more House: one would let for %s a month (Migration's target %.0f,"
                    + " its people %.0f; none of section 9's orders in its pipeline)", Formats.INSTANCE.amount(rent),
                    g.getMigration().getLastTarget(), g.getCohorts().total()), rent > 0);
        }
        // ...and the real effect, where it falls (REV-HF1's P3, 2026-12-05): on the shared town after section 9 a House has
        // no tenant, and the lender reads no rent and refuses it, with all but a hundredth of its cost in the landlords' till.
        {
            EconomyManager sharedEconomy = shared.getEconomyManager();
            BuildingsTemplate sharedHouse = template(shared, "House");
            double till = sharedEconomy.getSectorCash(re), cost = shared.doorPriceOf(sharedHouse, 1);
            sharedEconomy.setSectorCash(re, .99 * cost);
            Game.LenderTest none = shared.lenderTest(re, sharedHouse);
            sharedEconomy.setSectorCash(re, till);
            assertTrue(String.format("fixture: the shared town, section 9's three Houses in its pipeline, has no tenant for one more: one would let for %s"
                    + " (Migration's target %.0f, its people %.0f)", Formats.INSTANCE.amount(none.rent()), shared.getMigration().getLastTarget(),
                    shared.getCohorts().total()), !(none.rent() > 0));
            assertTrue(String.format("A TOWN WITH NO TENANT FOR ONE MORE HOUSE: the lender reads no rent and refuses it, with 99%% of its cost in the till"
                    + " (cover %.2f against %.2f)", none.coverage(), none.asks()), !none.outright() && !none.shortOfDown() && !none.passes());
        }

        // The town as it stands: the gate is a landlord's home's alone, and in INTEREST's place.
        int homes = 0, gated = 0, others = 0, ungated = 0;
        for (BuildingsTemplate t : g.getBuildingManager().getTemplates()) {
            if (BuildCard.citys(t)) continue;
            BuildCard.Appraisal a = BuildCard.appraise(g, t);
            if (g.buysOnMortgage(a.owner().key(), t)) {
                homes++;
                if (a.at(BuildCard.GateKind.LENDER) != BuildCard.Mark.NONE && a.at(BuildCard.GateKind.INTEREST) == BuildCard.Mark.NONE
                        && g.lenderTest(a.owner().key(), t) != null) gated++;
            } else {
                others++;
                if (a.at(BuildCard.GateKind.LENDER) == BuildCard.Mark.NONE && g.lenderTest(a.owner().key(), t) == null) ungated++;
            }
        }
        assertTrue(String.format("every landlord's home has the lender's gate and no interest gate (%d of %d)", gated, homes),
                homes > 0 && gated == homes);
        assertTrue(String.format("...and no other building has it, or a lender's test (%d of %d)", ungated, others),
                others > 0 && ungated == others);
        assertTrue("...so a Bakery's door to the lender's test is closed", g.lenderTest(Sectors.INDUSTRY, template(g, "Industrial Bakery")) == null);

        // The landlords' shares cheap on the book, so their owners are not asked for the down payment (MortgageCheck 3's way): the funds
        // are the till's and its money abroad, and the card's cash is the order's.
        int company = Equity.indexOf(re);
        // EM2: the price is the quote, the middle of the book where a bid and an ask rest, so a last trade seeded under a book that stands
        // moves nothing; the resting orders go first (as the month's start withdraws them) and the quote is the last trade, half of fair value.
        g.getExchange().bookOf(company).withdrawAll();
        g.getExchange().bookOf(company).seedLastPrice(.5 * g.getExchange().fair(company));
        double insured = credit.getInsuredMortgageRate(), till = economy.getSectorCash(re);
        // FB15 (HN1-A): a landlord's home is priced at the door's own price, on the card as at the order.
        double cost = g.doorPriceOf(house, 1), down = Mortgage.ownFundsFor(cost);
        String slot = BuildCard.slot(house);
        BuildCard.Gate gate;
        try {
            assertTrue("fixture: the landlords' owners are not asked for the down payment, and a House costs more than its down payment",
                    g.financingOf(re, house)[1] == 0 && down > 0 && down < cost);

            // 1. The lender refuses it on its rent: a till of twice the down payment, the loan most of the cost.
            economy.setSectorCash(re, 2 * down);
            Game.LenderTest refused = g.lenderTest(re, house);
            out.printf("      a House: %s; down payment %s; the landlord would put in %s; rent %s, net %s a month; insured %.4f%%,"
                    + " tested %.4f%%; loan %s, payment %s, cover %.3f against %.2f%n", Formats.INSTANCE.amount(cost),
                    Formats.INSTANCE.amount(down), Formats.INSTANCE.amount(refused.cash()), Formats.INSTANCE.amount(refused.rent()),
                    Formats.INSTANCE.amount(refused.noi()), refused.insured() * 100, refused.tested() * 100,
                    Formats.INSTANCE.amount(refused.loan()), Formats.INSTANCE.amount(refused.payment()), refused.coverage(), refused.asks());
            assertTrue("fixture: from a till of twice its down payment a House needs a lender, which reads a rent too small for the payment",
                    !refused.outright() && !refused.shortOfDown() && refused.cash() >= down && refused.cash() < cost
                    && refused.noi() > 0 && refused.coverage() < refused.asks() && !refused.passes());
            BuildCard.Appraisal a = BuildCard.appraise(g, house);
            gate = BuildCard.investors(g, house).own();
            assertTrue("THE LENDER REFUSES IT ON ITS RENT: the card's first gate is the lender's, the last, and the INTEREST gate is none",
                    gate != null && gate.kind() == BuildCard.GateKind.LENDER && a.at(BuildCard.GateKind.LENDER) == BuildCard.Mark.FAIL
                    && a.at(BuildCard.GateKind.INTEREST) == BuildCard.Mark.NONE && a.first() != null && a.first().equals(gate));
            assertTrue("...with the cover the rent gives the payment and the cover the lender asks, the test itself beside them",
                    gate != null && gate.a() == refused.coverage() && gate.b() == Mortgage.MORTGAGE_DEBT_COVERAGE && gate.lender() != null
                    && gate.lender().cash() == refused.cash() && gate.lender().decision().equals(refused.decision()));
            String words = gate == null ? "" : lenderWords(gate);
            out.println("      the card says: " + words);
            assertTrue("...in the lender's words, with what it lends, the payment and the cover against what it asks",
                    words.startsWith("Mortgage · $") && words.contains(" · Monthly payment $") && words.contains(" · Insured rate "
                            + String.format("%.2f%%", refused.insured() * 100))
                    && words.contains(String.format("Debt service coverage %.2f× · Minimum %.2f×", refused.coverage(), refused.asks())));
            long before = g.getBuildingManager().getQuantity(house.getId()) + g.getBuildingManager().underConstructionByName("House");
            landlordsOrder(g, house, refused.cash(), refused.rent());
            String said = g.getLastInvestment(slot);
            assertTrue("THE ORDER AGREES: with the card's funds and rent the landlords' order is declined in the same cover, in the lender's line: \""
                    + said + "\"", said != null && said.equals(refused.decision().refusal("House", refused.tested(), refused.insured()))
                    && said.contains(String.format("%.2f×", refused.coverage())));
            assertTrue("...and no House is ordered",
                    g.getBuildingManager().getQuantity(house.getId()) + g.getBuildingManager().underConstructionByName("House") == before);

            // 2. Short of the down payment: half of it in the till.
            economy.setSectorCash(re, down / 2);
            Game.LenderTest shortOf = g.lenderTest(re, house);
            assertTrue("fixture: a till of half the down payment leaves the landlord short of the down payment, and the lender reads no cover",
                    shortOf.shortOfDown() && !shortOf.passes() && shortOf.cash() < down && Double.isNaN(shortOf.coverage()));
            gate = BuildCard.investors(g, house).own();
            assertTrue("SHORT OF THE DOWN PAYMENT IT FAILS THE CARD FOR THAT: the lender's gate with the funds and the down payment",
                    gate != null && gate.kind() == BuildCard.GateKind.LENDER && gate.a() == shortOf.cash() && gate.b() == shortOf.down()
                    && gate.b() == down && BuildCard.appraise(g, house).at(BuildCard.GateKind.LENDER) == BuildCard.Mark.FAIL);
            words = gate == null ? "" : lenderWords(gate);
            out.println("      the card says: " + words);
            assertTrue("...in the lender's words: what it wants of its own and what it would put in",
                    words.startsWith("Required down payment · $") && words.contains(String.format(" (%.0f%%) · Available cash $",
                            (1 - Mortgage.MORTGAGE_MAX_LOAN_TO_COST) * 100)));
            landlordsOrder(g, house, shortOf.cash(), shortOf.rent());
            said = g.getLastInvestment(slot);
            assertTrue("...and the order holds for it, in the same line: \"" + said + "\"",
                    said != null && said.equals(shortOf.decision().refusal("House", shortOf.tested(), shortOf.insured()))
                    && said.startsWith("Holding: needs "));

            // 3. A till of nine tenths of the cost or more: the loan is small, the rent covers it - and a raised insured rate takes that away.
            // OP1: from nine tenths up by hundredths until the rent covers the payment half again what the lender asks, short of the whole
            // cost; with the builders' sales tax open from the founding a tenth of a House is a dearer loan than its rent covered at 1900.
            double share = .9;
            economy.setSectorCash(re, share * cost);
            while (share < .99 && !(g.lenderTest(re, house).coverage() >= 1.5 * Mortgage.MORTGAGE_DEBT_COVERAGE)) {
                share += .01;
                economy.setSectorCash(re, share * cost);
            }
            Game.LenderTest passes = g.lenderTest(re, house);
            assertTrue(String.format("fixture: with %.0f%% of a House in the till the lender is still asked, and the rent covers the payment", share * 100),
                    !passes.outright() && !passes.shortOfDown() && passes.passes() && passes.coverage() >= passes.asks());
            assertTrue("A HOUSE THE LENDER WOULD WRITE PASSES THE CARD: no first gate, the lender's mark a tick",
                    BuildCard.investors(g, house).own() == null
                    && BuildCard.appraise(g, house).at(BuildCard.GateKind.LENDER) == BuildCard.Mark.PASS);
            double rate = insured;
            while (g.lenderTest(re, house).passes() && rate < 1) {
                rate *= 1.25;
                credit.setInsuredMortgageRate(rate);
            }
            Game.LenderTest dear = g.lenderTest(re, house);
            assertTrue(String.format("fixture: the insured rate raised from %.2f%% to %.2f%%, the same funds and rent no longer cover the payment",
                    insured * 100, rate * 100), !dear.passes() && dear.noi() == passes.noi() && dear.cash() == passes.cash()
                    && dear.coverage() < dear.asks());
            gate = BuildCard.investors(g, house).own();
            assertTrue("...so the card fails it at the lender's gate, the cover now the rate's", gate != null
                    && gate.kind() == BuildCard.GateKind.LENDER && gate.a() == dear.coverage());
            landlordsOrder(g, house, dear.cash(), dear.rent());
            said = g.getLastInvestment(slot);
            assertTrue("...and the order is declined in the cover the card read, at the dearer rate: \"" + said + "\"",
                    said != null && said.equals(dear.decision().refusal("House", dear.tested(), dear.insured()))
                    && said.contains(String.format("%.2f×", dear.coverage())));

            // ...and at today's rate again the card passes it and the same order builds it on an insured mortgage.
            credit.setInsuredMortgageRate(insured);
            long standing = g.getBuildingManager().getQuantity(house.getId()) + g.getBuildingManager().underConstructionByName("House");
            Game.LenderTest again = g.lenderTest(re, house);
            boolean cardPasses = BuildCard.investors(g, house).own() == null && BuildCard.appraise(g, house).at(BuildCard.GateKind.LENDER) == BuildCard.Mark.PASS;
            landlordsOrder(g, house, again.cash(), again.rent());
            said = g.getLastInvestment(slot);
            assertTrue("at today's rate again the card passes it, and the order builds one House on an insured mortgage: \"" + said + "\"",
                    again.passes() && cardPasses && said != null
                    && said.startsWith("Built 1 House on an insured mortgage")
                    && g.getBuildingManager().getQuantity(house.getId()) + g.getBuildingManager().underConstructionByName("House") == standing + 1);
        } finally {
            credit.setInsuredMortgageRate(insured);
            economy.setSectorCash(re, till);
        }
    }

    /* ============================ 15. ONE HOUSING FORECAST A READING ============================ */

    /** What something reads, and how many housing forecasts it builds (HousingMarket.forecasts). */
    record Forecasts<T>(T read, long built) { }

    static <T> Forecasts<T> forecasts(java.util.function.Supplier<T> reading) {
        long before = HousingMarket.forecasts;
        T read = reading.get();
        return new Forecasts<>(read, HousingMarket.forecasts - before);
    }

    static boolean sameBits(double a, double b) { return Double.doubleToLongBits(a) == Double.doubleToLongBits(b); }

    /** Mortgage.decide() asked of one home call by call, its rent given: the lender's answer the card has to say. */
    static Mortgage.Decision bareLender(Game g, BuildingsTemplate home, double rent) {
        BusinessInvestment plans = g.getBusinessInvestment();
        double[] f = g.financingOf(Sectors.REAL_ESTATE, home);
        double insured = g.getEconomyManager().getBusinessDebtManager().getInsuredMortgageRate();
        return Mortgage.decide(1, n -> g.doorPriceOf(home, n), f[1] + f[2], rent - g.getEconomyManager().housingCarry(home),
                plans.realTestRate(insured), n -> plans.carryOf(home, n, insured), g.getBank().rules());
    }

    /** The landlords' homes weighed and appraised together, held to each home read alone, on forecasts of its own; the first that differs, or null. Each home's rent is put in the map. */
    static String homesDiffer(Game g, Map<String, Double> rents) {
        Sector landlords = g.getSectors().realEstate();
        HousingMarket market = g.getSectors().realEstate().housingMarket();
        List<BuildCard.Investors> weighed = BuildCard.sectorBuildings(g, landlords);
        List<BuildCard.Appraisal> appraised = BuildCard.appraiseAll(g, landlords);
        for (int k = 0; k < weighed.size(); k++) {
            BuildCard.Investors w = weighed.get(k);
            BuildCard.Appraisal a = appraised.get(k);
            BuildingsTemplate home = template(g, w.building());
            double rent = market.candidateIncome(g, home, 1);
            rents.put(w.building(), rent);
            if (a.template() != home) return w.building() + " is weighed where " + a.template().getName() + " is appraised";
            if (!sameBits(w.estimate(), rent) || !sameBits(a.estimate(), rent)
                    || !sameBits(g.getBusinessInvestment().order(landlords.key(), home, 1).profit(), rent))
                return w.building() + "'s estimate " + w.estimate() + " / " + a.estimate() + " against " + rent;
            if (!w.equals(BuildCard.investors(g, home))) return w.building() + "'s line is not what it says alone";
            if (!a.equals(BuildCard.appraise(g, home))) return w.building() + "'s gates are not what they say alone";
            Mortgage.Decision bare = bareLender(g, home, rent);
            Game.LenderTest alone = g.lenderTest(landlords.key(), home);
            if (!sameBits(alone.rent(), rent) || !alone.decision().equals(bare)
                    || !sameBits(alone.noi(), rent - g.getEconomyManager().housingCarry(home))) return w.building() + "'s lender's test alone is not the bare one";
            BuildCard.Gate said = null;
            for (BuildCard.GateMark m : a.gates()) if (m.kind() == BuildCard.GateKind.LENDER) said = m.failure();
            if (bare.quantity() > 0 ? said != null : said == null || !said.lender().equals(alone))
                return w.building() + "'s lender's gate is not the bare test's";
        }
        return null;
    }

    /** One way the forecast's inputs move, between two readings of the homes: the first reads what stood before it, the second the bare figures after it. */
    static void homesMove(Game g, String what, Runnable move) {
        Map<String, Double> before = new LinkedHashMap<>(), after = new LinkedHashMap<>();
        String first = homesDiffer(g, before);
        quietly(move);
        String then = homesDiffer(g, after);
        int moved = 0;
        for (Map.Entry<String, Double> e : before.entrySet()) if (!sameBits(e.getValue(), after.get(e.getKey()))) moved++;
        out.println("      a House: " + before.get("House") + " then " + after.get("House"));
        assertTrue("fixture: " + what + " moves what " + moved + " of the " + before.size() + " homes would let for", moved > 0);
        if (first != null || then != null) out.println("      before: " + first + "; after: " + then);
        assertTrue("...and the homes weighed together say the bare figures before it and after it", first == null && then == null);
    }

    static void theHomesOnOneForecast(Game g) {
        out.println("\n--- 15. one housing forecast a reading: the homes weighed together, to the bit what each says alone (KT3) ---");
        String re = Sectors.REAL_ESTATE;
        Sector landlords = g.getSectors().realEstate();
        HousingMarket market = g.getSectors().realEstate().housingMarket();
        EconomyManager economy = g.getEconomyManager();
        BuildingsTemplate house = template(g, "House"), bakery = template(g, "Industrial Bakery");
        double till = economy.getSectorCash(re);
        try {
            // A till of twice a House's down payment (section 14): the lender is asked for the rest of it.
            economy.setSectorCash(re, 2 * Mortgage.ownFundsFor(g.doorPriceOf(house, 1)));

            // 1. How many forecasts each reading builds.
            Forecasts<List<BuildCard.Investors>> weighed = forecasts(() -> BuildCard.sectorBuildings(g, landlords));
            Forecasts<List<BuildCard.Appraisal>> appraised = forecasts(() -> BuildCard.appraiseAll(g, landlords));
            int homes = weighed.read().size(), lent = 0, refused = 0;
            for (BuildCard.Investors i : weighed.read()) {
                if (i.own() == null || i.own().kind() == BuildCard.GateKind.LENDER) lent++;
                if (i.own() != null && i.own().kind() == BuildCard.GateKind.LENDER) refused++;
            }
            assertTrue("fixture: the typed market has cleared, " + lent + " of the landlords' " + homes + " homes reach the lender's gate, the last, and "
                    + refused + " are refused at it", market.active() && homes > 1 && lent > 1 && refused > 0);
            assertTrue("THE LANDLORDS' " + homes + " HOMES WEIGHED TOGETHER build one housing forecast (" + weighed.built() + "), as at every gate ("
                    + appraised.built() + ", of " + appraised.read().size() + ")", weighed.built() == 1 && appraised.built() == 1
                    && appraised.read().size() == homes);
            Forecasts<BuildCard.Investors> line = forecasts(() -> BuildCard.investors(g, house));
            Forecasts<BuildCard.Appraisal> gates = forecasts(() -> BuildCard.appraise(g, house));
            Forecasts<Game.LenderTest> test = forecasts(() -> g.lenderTest(re, house));
            assertTrue("...one home weighed, one at every gate and its lender's test one each (" + line.built() + ", " + gates.built() + ", " + test.built()
                    + "), the lender asked in each", line.built() == 1 && gates.built() == 1 && test.built() == 1 && !test.read().outright()
                    && line.read().own() != null && line.read().own().kind() == BuildCard.GateKind.LENDER);
            List<BuildCard.Group> cards = BuildCard.groups(g, BuildAdvice.HOMES, null), shops = BuildCard.groups(g, BuildAdvice.SHOPS, null);
            Forecasts<HousingMarket.Forecast> page = forecasts(() -> BuildCard.homes(g, cards)), other = forecasts(() -> BuildCard.homes(g, shops));
            assertTrue("a page of homes' cards is handed one (" + page.built() + "), a page of shops none (" + other.built() + ")",
                    page.built() == 1 && page.read() != null && other.built() == 0 && other.read() == null);
            Forecasts<Boolean> handed = forecasts(() -> {
                boolean same = true;
                for (BuildCard.Investors i : weighed.read()) same &= i.equals(BuildCard.investors(g, template(g, i.building()), page.read()));
                return same;
            });
            assertTrue("...on which each home's card says what it says weighed together, and builds none of its own (" + handed.built() + ")",
                    handed.read() && handed.built() == 0);
            Forecasts<Boolean> rest = forecasts(() -> {
                for (Sector s : g.getSectors().all()) {
                    if (s == landlords) continue;
                    BuildCard.sectorBuildings(g, s);
                    BuildCard.appraiseAll(g, s);
                }
                return BuildCard.investors(g, bakery, page.read()).equals(BuildCard.investors(g, bakery)) && g.lenderTest(Sectors.INDUSTRY, bakery) == null;
            });
            assertTrue("no other sector's building reads a forecast (" + rest.built() + "), and one in hand changes nothing it says",
                    rest.built() == 0 && rest.read());

            // 2. An order's rent is read at each size the lender is shown (Mortgage.decide()).
            long asked = 4_000;
            boolean[] seen = new boolean[1], bare = { true }, falls = new boolean[1];
            g.watchOrders(new BusinessInvestment.OrderWatch() {
                @Override public void mortgaged(long n, java.util.function.LongToDoubleFunction costOf, java.util.function.LongToDoubleFunction noiOf,
                                                double cash, double noiPerUnit, double annualRate, Mortgage.Decision found) {
                    double carry = economy.housingCarry(house);
                    seen[0] = n == asked;
                    for (long q = asked; q >= 1; q /= 2) bare[0] &= sameBits(noiOf.applyAsDouble(q), market.candidateIncome(g, house, q) / q - carry);
                    bare[0] &= sameBits(noiPerUnit, noiOf.applyAsDouble(asked));
                    falls[0] = noiOf.applyAsDouble(asked) < noiOf.applyAsDouble(1);
                }
            });
            try {
                landlordsOrder(g, house, asked, g.lenderTest(re, house).cash(), market.candidateIncome(g, house, 1));
            } finally {
                g.watchOrders(null);
            }
            assertTrue("fixture: " + asked + " Houses would let for less apiece than one", seen[0] && falls[0]);
            assertTrue("the lender of an order reads the rent at each size it is shown, to the bit the bare reading's", bare[0]);

            // ...and an order is read on one forecast, the lender's, its count asked of itself on the same (Game.lendsOn()): from a till a hundredth
            // short of the whole cost (section 14 builds one House at that).
            economy.setSectorCash(re, .99 * g.doorPriceOf(house, 1));
            long standing = g.getBuildingManager().getQuantity(house.getId()) + g.getBuildingManager().underConstructionByName("House");
            Forecasts<Boolean> order = forecasts(() -> {
                landlordsConsider(g, house);
                return g.getBuildingManager().getQuantity(house.getId()) + g.getBuildingManager().underConstructionByName("House") == standing + 1;
            });
            assertTrue("an order of one House that the lender passes is bought on one forecast (" + order.built() + "): \""
                    + g.getLastInvestment(BuildCard.slot(house)) + "\"", order.read() && order.built() == 1);

            // 3. To the bit what each says alone, and nothing is kept: each thing a forecast reads moves, and the next reading is the bare one.
            homesMove(g, "a House's ask up by half", () -> {
                for (HousingRecipe.Dwelling d : house.getHousingRecipe().mix()) {
                    HousingInventory.Key key = new HousingInventory.Key(house.getId(), d.id());
                    market.setAsk(key, market.price(key) * 1.5);
                }
            });
            homesMove(g, "one more House on the site", () -> g.buildStack(house, 1, true));
            homesMove(g, "a month played, no sector building", () -> {
                List<Sector> stopped = new ArrayList<>();
                for (Sector s : g.getSectors().all()) if (!g.getBusinessInvestment().isHeld(s.key())) stopped.add(s);
                for (Sector s : stopped) g.getBusinessInvestment().holdSector(s.key());
                g.simulateMonths(1);
                for (Sector s : stopped) g.getBusinessInvestment().releaseSector(s.key());
            });
        } finally {
            economy.setSectorCash(re, till);
        }
    }

    /* ============================ 16. THE PAGE'S TILES ============================ */

    static BuildTiles.Page tilesOf(Game g, BuildAdvice.Category c) {
        return BuildTiles.of(g, c, CityNeeds.measure(g, CityNeeds.PLAIN));
    }

    /** How short a group is, as its page sorts by it: a city group's ring, a market one's supply. */
    static double shortBy(BuildTiles.Cluster k) {
        if (k.measure() != null) return Math.max(0, k.level());
        BuildCard.Supply s = k.supply();
        return s == null || !s.isShort() ? 0 : 1 - Math.max(0, Math.min(1, s.made() / s.used()));
    }

    /** Whether its owner buys a kind for what the investors' estimate does not see: a research lab, a tank farm. */
    static boolean unjudged(BuildingsTemplate t) { return ResearchView.isLab(t) || ham.citybuildersim.sectors.Refining.isTankFarm(t); }

    static boolean ordered(List<Double> values) {
        for (int i = 1; i < values.size(); i++) if (values.get(i) < values.get(i - 1)) return false;
        return true;
    }

    /** A page's groups' titles, in its order. */
    static List<String> titles(BuildTiles.Page p) {
        List<String> out = new ArrayList<>();
        for (BuildTiles.Fold f : p.folds()) for (BuildTiles.Cluster k : f.clusters()) out.add(k.title());
        return out;
    }

    static void theTiles(Game g) {
        out.println("\n--- 16. the page's tiles: every kind once, by family and group, the city's told from the market's, and no loser starred (UX7) ---");
        BuildingManager built = g.getBuildingManager();

        // 1. Every kind of every page once, its group BuildCard's and its family BuildingLook's, a fold's groups its family's in the family's order.
        boolean once = true, grouped = true, families = true, inOrder = true, one = true, folded = true, counted = true;
        int kinds = 0, groups = 0;
        BuildTiles.Page industry = null;
        for (BuildAdvice.Category c : BuildAdvice.categories()) {
            BuildTiles.Page p = tilesOf(g, c);
            if (c.name().equals(BuildAdvice.INDUSTRY)) industry = p;
            Set<Integer> want = new HashSet<>();
            for (BuildingsTemplate t : BuildAdvice.templatesOf(c, built)) want.add(t.getId());
            Set<Integer> got = new HashSet<>();
            for (BuildTiles.Tile t : p.tiles()) once &= got.add(t.template().getId());
            once &= got.equals(want);
            kinds += got.size();
            int last = -1;
            for (BuildTiles.Fold f : p.folds()) {
                inOrder &= f.family().ordinal() > last;
                last = f.family().ordinal();
                long citys = 0, markets = 0, site = 0;
                List<Integer> places = new ArrayList<>();
                for (BuildTiles.Cluster k : f.clusters()) {
                    groups++;
                    places.add(f.family().groups().indexOf(k.title()));
                    for (BuildTiles.Tile t : k.tiles()) {
                        grouped &= c.cityBuilds() ? k.measure() == null || k.measure().serves(t.template()) : BuildCard.group(t.template()).equals(k.title());
                        families &= BuildingLook.family(t.template()) == f.family();
                        boolean ours = MapBuildings.ownerOf(g, t.template()) == MapBuildings.Owner.CITY;
                        long stand = built.getQuantity(t.template().getId());
                        counted &= t.citysStanding() == (ours ? stand : 0) && t.marketsStanding() == (ours ? 0 : stand)
                                && t.onSite().all() == built.underConstructionByName(t.name());
                        citys += ours ? stand : 0;
                        markets += ours ? 0 : stand;
                        site += built.underConstructionByName(t.name());
                    }
                }
                inOrder &= f.family().groups().size() < 2 || !places.contains(-1) && places.equals(places.stream().sorted().toList());
                folded &= f.citys() == citys && f.markets() == markets && f.onSite().all() == site && f.kinds() == f.tiles().size();
            }
            one &= c.name().equals(BuildAdvice.INDUSTRY) == p.inFolds() && (!c.cityBuilds() || p.folds().size() == 1 && p.folds().get(0).family() == BuildingLook.Family.CITY);
        }
        out.println("      " + kinds + " kinds in " + groups + " groups; Industry's " + titles(industry).size() + " groups in " + industry.folds().size() + " families");
        assertTrue("EVERY KIND OF EVERY PAGE IS ONE TILE (" + kinds + "), none twice and none left out", once && kinds > 140);
        assertTrue("...each in its group by BuildCard's heading, or its ring, and in its family by BuildingLook's", grouped && families);
        assertTrue("Industry's " + titles(industry).size() + " groups lie in its five families, in the families' order and each family's own, and every other"
                + " page in one", inOrder && one && industry.folds().size() == 5);
        assertTrue("a tile's counts are the manager's, the city's or the market's by the kind's one owner, and what is on site", counted);
        assertTrue("...and a folded family's are the sum of its tiles'", folded);

        // 2. Both own one of a kind: what stands is its owner's, and a site is told apart by who pays.
        BuildingsTemplate house = template(g, "House"), school = template(g, "Elementary School");
        BuildAdvice.Category homes = BuildAdvice.categoryOf(house), education = BuildAdvice.categoryOf(school);
        EconomyManager economy = g.getEconomyManager();
        double till = economy.getSectorCash(Sectors.REAL_ESTATE), cash = g.getCash();
        try {
            long before = built.underConstructionByName("House"), stand = built.getQuantity(house.getId());
            BuildCard.OnSite none = BuildCard.onSite(g, house);
            double rich = 20 * g.doorPriceOf(house, 4);
            economy.setSectorCash(Sectors.REAL_ESTATE, rich);
            landlordsOrder(g, house, 4, rich, g.getSectors().realEstate().housingMarket().candidateIncome(g, house, 1));
            long theirs = built.underConstructionByName("House") - before;
            g.setCashForTest(Founding.WEALTHY_CASH);
            quietly(() -> {
                g.buildStack(house, 3, false);
                g.buildStack(school, 2, false);
            });
            long ours = built.underConstructionByName("House") - before - theirs;
            BuildCard.OnSite both = BuildCard.onSite(g, house);
            out.println("      Houses on site: " + before + " before, the landlords' " + theirs + ", the city's " + ours + "; read " + none + " then " + both);
            assertTrue("fixture: the landlords ordered " + theirs + " Houses and the city " + ours + ", and " + stand + " stand", theirs > 0 && ours == 3 && stand > 0);
            assertTrue("A KIND BOTH HAVE ONE OF: the site is the city's " + both.citys() + " and the market's " + both.markets(),
                    both.citys() == none.citys() + ours && both.markets() == none.markets() + theirs);
            BuildTiles.Page page = tilesOf(g, homes);
            BuildTiles.Tile t = page.tile("House");
            assertTrue("...its tile's standing are all the market's, and it is among the city's own for its order", t.citysStanding() == 0
                    && t.marketsStanding() == stand && t.mine() && t.onSite().equals(both) && page.count(BuildTiles.Show.ALL, true) >= 1
                    && page.shown(BuildTiles.Show.ALL, true, BuildTiles.Sort.ORDER, "").tile("House") != null);
            BuildCard.OnSite schools = BuildCard.onSite(g, school);
            BuildTiles.Tile s = tilesOf(g, education).tile("Elementary School");
            assertTrue("...and a school's site is the city's whole (" + schools + ")", schools.citys() == built.underConstructionByName("Elementary School")
                    && schools.citys() >= 2 && schools.markets() == 0 && s.mine() && s.citysStanding() == built.getQuantity(school.getId()) && s.marketsStanding() == 0);
            assertTrue("a fold's site is told apart as its tiles' are", page.folds().get(0).onSite().citys() == page.tiles().stream().mapToLong(x -> x.onSite().citys()).sum()
                    && page.folds().get(0).onSite().markets() == page.tiles().stream().mapToLong(x -> x.onSite().markets()).sum() && page.folds().get(0).onSite().citys() >= ours);
        } finally {
            economy.setSectorCash(Sectors.REAL_ESTATE, till);
            g.setCashForTest(cash);
        }

        // 3. The marks: a loser by the investors' estimate, and the most per dollar among those that pay.
        int losers = 0, stars = 0, wore = 0, starred = 0, elsewhere = 0, asIfLosing = 0;
        boolean marks = true, least = true, never = true, unjudged = true;
        for (BuildAdvice.Category c : BuildAdvice.categories()) for (BuildTiles.Fold f : tilesOf(g, c).folds()) for (BuildTiles.Cluster k : f.clusters()) {
            int cheapest = -1;
            double low = Double.NaN, lowPays = Double.NaN;
            for (int i = 0; i < k.tiles().size(); i++) {
                BuildTiles.Tile t = k.tiles().get(i);
                // A lab is bought for a prize and a tank farm for the crude held back at a port: neither by this estimate (REV-UX7A).
                boolean other = unjudged(t.template()), loss = t.figures().market() && !other && !(BuildCard.investors(g, t.template()).estimate() > 0);
                marks &= t.loses() == loss && (t.investors() == null) == !t.figures().market();
                if (loss) losers++;
                if (other) {
                    elsewhere++;
                    if (!(BuildCard.investors(g, t.template()).estimate() > 0)) asIfLosing++;
                    unjudged &= !t.loses() && !t.best();
                }
                double v = t.figures().bar1();
                if (!Double.isFinite(v)) continue;
                if (Double.isNaN(low) || v < low) { low = v; cheapest = i; }
                if (!loss && !other && (Double.isNaN(lowPays) || v < lowPays)) lowPays = v;
            }
            if (cheapest >= 0 && k.tiles().size() > 1 && k.tiles().get(cheapest).loses()) wore++;
            int here = 0;
            for (BuildTiles.Tile t : k.tiles()) if (t.best()) {
                here++;
                never &= !t.loses();
                least &= t.figures().bar1() == lowPays;
            }
            least &= here <= 1;
            stars += here;
            if (cheapest >= 0 && k.tiles().get(cheapest).best()) starred++;
        }
        out.println("      " + losers + " kinds would lose, " + wore + " of them the cheapest of their groups; " + stars + " stars, " + starred + " on a group's cheapest");
        assertTrue("a tile's warning is its investors' estimate at nothing or less (" + losers + " kinds), and the city's kinds have none", marks && losers > 0);
        assertTrue("A KIND ITS OWNER BUYS FOR ANOTHER REASON HAS NEITHER MARK: the " + elsewhere + " labs and tank farms, " + asIfLosing + " of them at nothing or less by the estimate",
                unjudged && elsewhere > 1 && asIfLosing > 0);
        assertTrue("fixture: in " + wore + " groups the cheapest of what it adds is one its owner would lose on, the chip's before this", wore > 0);
        assertTrue("NO LOSER IS STARRED, and each of the " + stars + " stars is the cheapest of those that pay", never && least && stars > 0);
        BuildCard.Group three = null;
        for (BuildCard.Group gr : allGroups(g)) {
            Set<Double> bars = new HashSet<>();
            for (BuildCard.Figures f : gr.cards()) if (Double.isFinite(f.bar1())) bars.add(f.bar1());
            if (gr.cards().size() >= 3 && bars.size() == gr.cards().size() && three == null) three = gr;
        }
        assertTrue("fixture: a group of three or more, each at its own price", three != null);
        if (three != null) {
            List<BuildCard.Figures> cards = three.cards();
            List<Integer> by = new ArrayList<>();
            for (int i = 0; i < cards.size(); i++) by.add(i);
            by.sort(java.util.Comparator.comparingDouble(i -> cards.get(i).bar1()));
            boolean[] losing = new boolean[by.size()];
            boolean holds = BuildCard.bestThatPays(three, losing) == by.get(0);
            for (int n = 0; n < by.size(); n++) {
                losing[by.get(n)] = true;
                holds &= BuildCard.bestThatPays(three, losing) == (n + 1 < by.size() ? by.get(n + 1) : -1);
            }
            assertTrue("the star goes from " + cards.get(by.get(0)).template().getName() + " to the next as each would lose, and to none when all would (" + three.title() + ")", holds);
        }

        // 4. A group's supply is its note's two figures, and a mine's its ore's.
        boolean supplied = true;
        int lines = 0, shortLines = 0, mines = 0;
        for (BuildTiles.Fold f : industry.folds()) for (BuildTiles.Cluster k : f.clusters()) {
            BuildCard.Note n = k.group().note();
            BuildCard.Supply s = k.supply();
            Sector owner = g.getSectors().ownerOf(k.group().cards().get(0).template());
            if (n.kind() == BuildCard.NoteKind.MADE) {
                lines++;
                supplied &= s != null && s.used() == n.a() && s.made() == n.b() && s.good() == n.good();
            } else if (s != null && s.good() != null) {
                mines++;
                supplied &= s.used() == g.getMarkets().get(s.good()).getDemand() && s.made() == owner.getCapacity(s.good());
            }
            if (s != null && s.isShort()) shortLines++;
        }
        boolean level = !new BuildCard.Supply(100, 99.9999, null).isShort() && !new BuildCard.Supply(.3, 0, null).isShort() && !new BuildCard.Supply(0, 0, null).isShort()
                && !new BuildCard.Supply(5, 5, null).isShort() && new BuildCard.Supply(100, 99.9999, null).lack() == 0 && new BuildCard.Supply(.3, 0, null).lack() == 0;
        assertTrue("A SHORTFALL OF LESS THAN HALF A UNIT OR A TWENTIETH OF A PERCENT IS NONE: 99.9999 made of 100 used, and none of three tenths of one", level);
        boolean under = new BuildCard.Supply(100, 99, null).isShort() && new BuildCard.Supply(1, 0, null).isShort() && new BuildCard.Supply(1e9, .999e9, null).isShort()
                && Math.abs(new BuildCard.Supply(100, 99, null).lack() - .01) < 1e-9;
        assertTrue("...99 of 100 is, none of one, and 999 million of a billion", under);
        assertTrue("a group's supply line is its note's two figures (" + lines + " groups) and a mine's its ore's own (" + mines + "), " + shortLines + " of them short",
                supplied && lines > 0 && mines > 0 && shortLines > 0);

        // 5. The filters and the sorts: each shows exactly its own, in its own order, the families in theirs.
        boolean filters = true, sorts = true, kept = true, found = true;
        int needed = 0, unneeded = 0, staffed = 0, unstaffed = 0, mine = 0, others = 0;
        for (BuildAdvice.Category c : BuildAdvice.categories()) {
            BuildTiles.Page p = tilesOf(g, c);
            if (c.name().equals(BuildAdvice.ROADS)) {
                var road = p.tile("Gravel Road");
                var berth = p.tile("Bulk Berth");
                assertTrue("Infrastructure names both tests even when all visible tiles pass",
                        road != null && berth != null && road.figures().kind() == BuildCard.Kind.CITY
                        && berth.figures().kind() == BuildCard.Kind.BERTHS
                        && road.infrastructureTest().startsWith("Output ")
                        && berth.infrastructureTest().startsWith("Staffing ")
                        && berth.infrastructureTest().contains("99.5% of jobs, including arrivals"));
                for (BuildTiles.Tile t : p.tiles()) {
                    var f = t.figures();
                    String tip = t.infrastructureTest();
                    boolean output = f.kind() == BuildCard.Kind.CITY;
                    boolean noJobs = !output && t.posts() == 0;
                    assertTrue(t.name() + " names the filter it passes or fails: " + tip,
                            output ? tip.contains("Output") && (!(f.built() > 0) || tip.contains(f.unit() >= .995 * f.built() ? "at least" : "below"))
                            : noJobs ? t.staffed() && tip.equals("Staffing is not required.")
                            : tip.startsWith("Staffing ") && tip.contains(f.staffableWithArrivals() >= .995 ? "at least" : "less than"));
                }
            }
            for (BuildTiles.Tile t : p.tiles()) {
                BuildCard.Figures f = t.figures();
                boolean posts = f.kind() == BuildCard.Kind.CITY ? !(f.built() > 0) || f.unit() >= .995 * f.built()
                        : Double.isNaN(f.staffableWithArrivals()) || f.staffableWithArrivals() >= .995;
                filters &= t.staffed() == posts;
                if (f.kind() == BuildCard.Kind.CITY) filters &= t.needed() == (p.clusterOf(t).level() >= 1);
                if (f.kind() == BuildCard.Kind.MAKER && BuildCard.supplyOf(g, f) != null) {
                    BuildCard.Supply s = BuildCard.supplyOf(g, f);
                    filters &= t.needed() == s.isShort();
                }
                if (f.kind() == BuildCard.Kind.HOMES) {
                    BuildCard.Note n = p.clusterOf(t).group().note();
                    filters &= t.needed() == (n.a() >= .5 || n.b() >= .5);
                }
                if (t.needed()) needed++; else unneeded++;
                if (t.staffed()) staffed++; else unstaffed++;
                if (t.mine()) mine++; else others++;
            }
            for (BuildTiles.Show show : BuildTiles.Show.values()) for (boolean own : new boolean[] { false, true }) {
                List<String> want = new ArrayList<>(), got = new ArrayList<>();
                for (BuildTiles.Tile t : p.tiles()) {
                    boolean passes = show == BuildTiles.Show.ALL || (show == BuildTiles.Show.NEEDED ? t.needed() : t.staffed());
                    if (passes && (!own || BuildCard.citys(t.template()) || t.onSite().citys() > 0)) want.add(t.name());
                }
                for (BuildTiles.Tile t : p.shown(show, own, BuildTiles.Sort.ORDER, null).tiles()) got.add(t.name());
                filters &= want.equals(got) && p.count(show, own) == want.size();
            }
            Set<String> all = new HashSet<>();
            for (BuildTiles.Tile t : p.tiles()) all.add(t.name());
            for (BuildTiles.Sort by : BuildTiles.Sort.values()) {
                BuildTiles.Page q = p.shown(BuildTiles.Show.ALL, false, by, null);
                Set<String> now = new HashSet<>();
                for (BuildTiles.Tile t : q.tiles()) now.add(t.name());
                kept &= now.equals(all) && q.tiles().size() == p.tiles().size() && q.folds().size() == p.folds().size();
                for (int i = 0; kept && i < q.folds().size(); i++) kept &= q.folds().get(i).family() == p.folds().get(i).family();
                for (BuildTiles.Fold f : q.folds()) {
                    List<Double> order = new ArrayList<>();
                    for (BuildTiles.Cluster k : f.clusters()) {
                        List<Double> in = new ArrayList<>();
                        double stand = 0;
                        for (BuildTiles.Tile t : k.tiles()) {
                            double bar = t.figures().bar1();
                            if (by == BuildTiles.Sort.PRICE) in.add(Double.isNaN(bar) ? Double.POSITIVE_INFINITY : bar);
                            if (by == BuildTiles.Sort.STANDING) in.add(-(double) t.figures().owned());
                            if (by == BuildTiles.Sort.COST) in.add(-t.figures().price());
                            if (by == BuildTiles.Sort.POSTS) in.add(-(double) t.posts());
                            if (by == BuildTiles.Sort.OWNER) in.add(t.investors() == null || unjudged(t.template()) ? Double.POSITIVE_INFINITY : -t.investors().estimate());
                            stand += t.figures().owned();
                        }
                        sorts &= ordered(in);
                        if (by == BuildTiles.Sort.SHORTFALL) order.add(-shortBy(k));
                        if (by == BuildTiles.Sort.STANDING) order.add(-stand);
                    }
                    sorts &= ordered(order);
                }
                // ...and every other sort leaves the groups where they were.
                if (by != BuildTiles.Sort.SHORTFALL && by != BuildTiles.Sort.STANDING) sorts &= titles(q).equals(titles(p));
            }
            String first = p.tiles().get(0).name();
            found &= p.shown(BuildTiles.Show.ALL, false, BuildTiles.Sort.ORDER, " no such building ").tiles().isEmpty()
                    && p.shown(BuildTiles.Show.ALL, false, BuildTiles.Sort.ORDER, " " + first.toUpperCase(Locale.ROOT) + " ").tile(first) != null;
        }
        assertTrue("fixture: " + needed + " kinds are needed now and " + unneeded + " not, " + staffed + " can be staffed and " + unstaffed + " not, " + mine
                + " are the city's own and " + others + " not", needed > 0 && unneeded > 0 && staffed > 0 && unstaffed > 0 && mine > 0 && others > 0);
        assertTrue("EACH FILTER SHOWS EXACTLY ITS OWN, and says how many: needed by the ring, the good or the doors, staffed by its posts, the city's own", filters);
        assertTrue("each sort orders the tiles in their groups, and the shortfall and what stands the groups in their families", sorts);
        assertTrue("...losing none, and the families in their own order", kept);
        assertTrue("the words looked for narrow a page to the kinds whose names hold them", found);
    }
}
