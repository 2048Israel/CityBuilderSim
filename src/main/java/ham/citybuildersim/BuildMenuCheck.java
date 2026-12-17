package ham.citybuildersim;

import ham.citybuildersim.ui.BuildTiles;
import ham.citybuildersim.ui.UserInterface;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Verifies that every building in the game can describe itself. Not part of the
 * game.
 *
 * WHY THIS EXISTS
 *
 * The build menu's info card carries no written text at all - every sentence on
 * it is derived from the building's own fields, so that no description can ever
 * describe a building as it was two rebalances ago. That buys accuracy at the
 * cost of a specific new failure: production1 is tonnes of ore in a mine,
 * construction points in a depot, kilowatts in a power plant and units of food
 * in a mill, and capacity is people in a house, shelf stock in a shop,
 * warehouse space in a mill and treatments in a clinic. A card that reads the
 * wrong one produces a confident sentence about the wrong number, which is
 * worse than no sentence at all - and it produces it silently, because the
 * string still formats.
 *
 * So this prints the description of every building, which is how a person
 * checks the mapping, and asserts the things a person would not notice: that
 * every building says SOMETHING, that no sentence carries a null or a NaN, and
 * that every JobType has a label. The last one is the trap with a fuse on it -
 * add a JobType and the card silently falls back to printing the enum constant
 * at a player.
 *
 * It exits 1 on any failure (BMD1): until 2026-11-30 it printed "4 check(s)
 * failed" for the Research Labs' empty cards and ended 0, so the suite, the
 * gate and the judge all read it green.
 */
public class BuildMenuCheck {

    private static int failures = 0;

    private static void check(boolean condition, String what) {
        if (!condition) {
            System.out.println("  FAIL: " + what);
            failures++;
        }
    }

    /** A sentence whose first figure is nothing: "Carries 0 trips a month.", "Generates 0.0 kW of electricity." (BMD1: what the transit lines and the substations said). */
    private static final Pattern NOTHING = Pattern.compile("^(?:Adds|Carries|Desalinates|Generates|Grows|Handles|Hauls|Holds|Keeps|Looks after|Makes|Sells|Treats|Washes"
            + "|(?:Monthly (?:production|grocery capacity|capacity(?: at full staffing)?|desalination|processing)|Annual (?:average power|capacity)|Maximum generation"
            + "|Transmission capacity|Rail capacity|Construction capacity|Petrol capacity|Fresh water treatment|Depot capacity"
            + "|Forest growth|City crude oil reserve|Housing|Places|Storage|Staffed cells|Burial plots) ·)"
            + "(?: up to)? 0(?:\\.0+)? .*");

    /** A count of a thing of itself: "120 cars of cars a month" (BMD1). */
    private static final Pattern OF_ITSELF = Pattern.compile(".*\\b(\\w+) of \\1\\b.*");

    /**
     * What is wrong with one building's sentences, empty for none.
     *
     * EVERY BUILDING, not most of them. A category with no branch in
     * whatItDoes() falls through the switch and produces an empty card -
     * which looks, on screen, exactly like a building that has nothing
     * to say about itself. That is the failure this catches, and it is
     * the one that arrives with the next new category.
     */
    static List<String> faults(BuildingsTemplate t, List<String> lines) {
        List<String> out = new ArrayList<>();
        if (lines.isEmpty()) out.add(t.getName() + " (" + t.getCategory() + ") describes itself as nothing");
        for (String line : lines) {
            if (line.contains("null")) out.add(t.getName() + ": a null reached the card");
            if (line.contains("NaN")) out.add(t.getName() + ": a NaN reached the card");
            if (line.contains("Infinity")) out.add(t.getName() + ": an infinity reached the card");
            if (!line.endsWith(".") && !line.endsWith("\"")) out.add(t.getName() + ": a sentence that does not end");
            if (NOTHING.matcher(line).matches()) out.add(t.getName() + ": says it does nothing: " + line);
            if (OF_ITSELF.matcher(line).matches()) out.add(t.getName() + ": counts a thing of itself: " + line);
        }
        return out;
    }

    /** A Research Lab's card in one state of its field's prize: its posts, its field, its owner and the prize, and the state's own sentence. */
    private static void lab(Game game, BuildingsTemplate t, String state, String says) {
        List<String> lines = new UserInterface(game).whatItDoes(t);
        String words = String.join(" ", lines);
        for (String fault : faults(t, lines)) check(false, state + ": " + fault);
        check(words.contains(Research.LAB_POSTS + " research posts in " + t.getResearches().name().toLowerCase(java.util.Locale.ROOT) + "."),
                state + ": " + t.getName() + " does not say its posts and its field: " + words);
        check(words.contains("prize") && words.contains("The lab share goes to " + t.getSector()),
                state + ": " + t.getName() + " does not say who a prize is paid to: " + words);
        String last = lines.isEmpty() ? "" : lines.get(lines.size() - 1);
        check(last.contains(says), state + ": " + t.getName() + " ends on \"" + last + "\", not \"" + says + "\"");
    }

    public static void main(String[] args) {

        Game game = new Game(GameFiles.scratch("buildmenucheck"));
        UserInterface ui = new UserInterface(game);
        BuildingManager bm = game.getBuildingManager();
        // A raw Game holds no templates until something asks for them; the real
        // game does this on the new-game path.
        if (bm.getTemplates().isEmpty()) bm.initializeTemplates();

        System.out.println("=== WHAT THE CARD SAYS ===\n");

        for (BuildAdvice.Category c : BuildAdvice.categories()) {
            String name = c.name().equals(BuildAdvice.ROADS) ? "Output or staffing" : c.cityBuilds() ? "Output" : "Staffing";
            check(BuildTiles.Show.STAFF.label(c).equals(name)
                    && BuildTiles.noneShown(BuildTiles.Show.STAFF, false, "", c).contains("the " + name + " filter")
                    && BuildTiles.noneShown(BuildTiles.Show.STAFF, false, "missing", c).contains(name + ", "),
                    c.name() + " and both empty lists must name " + name);
        }
        BuildAdvice.Category infrastructure = BuildAdvice.category(BuildAdvice.ROADS);
        BuildingsTemplate road = bm.getTemplateByName("Gravel Road"), berth = bm.getTemplateByName("Bulk Berth");
        check(infrastructure.holds(road) && infrastructure.holds(berth)
                && BuildCard.kindOf(road) == BuildCard.Kind.CITY && BuildCard.kindOf(berth) == BuildCard.Kind.BERTHS,
                "Infrastructure mixes a road tested on output and a berth tested on staffing");
        String tip = BuildTiles.staffTip(infrastructure);
        check(BuildTiles.Show.STAFF.label(infrastructure).equals("Output or staffing")
                && tip.contains("Output must reach 99.5% of capacity for streets, highways and transit.")
                && tip.contains("Staffing estimates include arrivals and must cover at least 99.5% of port jobs.")
                && tip.contains("Bridges and the Strategic Reserve need no staff."),
                "Infrastructure's filter must name both output and staffing: " + tip);
        int described = 0, solar = 0, bridges = 0;
        for (BuildingsTemplate t : bm.getTemplates()) {

            List<String> lines = ui.whatItDoes(t);

            System.out.println(t.getName() + "   [" + t.getCategory()
                    + (t.getCare() == CareType.NONE ? "" : " / " + t.getCare()) + "]");
            for (String line : lines) System.out.println("    " + line);
            System.out.println();

            for (String fault : faults(t, lines)) check(false, fault);
            if (!lines.isEmpty()) described++;

            if (t.isSolar()) {
                solar++;
                String reference = ham.citybuildersim.ui.Money.power(NewUnit.standing(t).getProduction1());
                check(lines.stream().anyMatch(line -> line.startsWith("Reference power · " + reference + ".")
                        && line.contains("latitude, tracking and month"))
                        && PowerDispatch.solarYear(Double.NaN, false) == PowerDispatch.SOLAR_US_FIXED
                        && PowerDispatch.solarYear(Double.NaN, true) == 1,
                        t.getName() + " must identify the reference output before local adjustments: " + lines);
            }
            if (t.isBridge()) {
                bridges++;
                Currency original = Currency.writing();
                try {
                    Currency.use(Currency.typed("Test", "TST", "¤", true));
                    Formats formats = Formats.INSTANCE;
                    Currency local = Currency.writing();
                    String rates = String.format("founding US dollars per m². At depths up to %.0f m, the rate is %s. "
                            + "At the Confederation Bridge’s %.0f m depth, it is %s.", BridgeWorks.BASE_DEPTH_M,
                            formats.usdPrice(BridgeWorks.BASE_USD_PER_M2 / 1000, local), BridgeWorks.CONFEDERATION_DEPTH_M,
                            formats.usdPrice(BridgeWorks.CONFEDERATION_USD_PER_M2 / 1000, local));
                    check(ui.whatItDoes(t).stream().anyMatch(line -> line.contains(rates) && !line.contains("¤")),
                            t.getName() + " must keep both construction benchmarks in founding US dollars");
                } finally {
                    Currency.use(original);
                }
            }

            // A new city has no trade yet. Each railway still adds its full design capacity.
            if (t.getCategory() == BuildingType.RAIL) {
                String capacity = "Rail capacity · " + ham.citybuildersim.ui.Money.formatter.format(t.getRailCapacity()) + " t/month";
                check(t.getRailCapacity() > 0 && lines.stream().anyMatch(line -> line.startsWith(capacity)),
                        t.getName() + " does not give its positive monthly capacity: " + lines);
                check(game.getSectors().freight().getTradeTonnes() == 0 && lines.contains("Monthly trade · 0 t. Rail can cover 0 t."),
                        t.getName() + " does not show both zero trade figures at founding: " + lines);
            }

            // A healthcare building's card has to come from its CARE type, not
            // its category - a cemetery and a hospital are the same category and
            // could not be less alike.
            if (t.getCategory() == BuildingType.HEALTHCARE) {
                check(t.getCare() != CareType.NONE,
                        t.getName() + " is healthcare with no care type, so its card"
                        + " cannot say what it is for");
                check(!ui.whatCareItGives(t).isEmpty(),
                        t.getName() + " has care type " + t.getCare()
                        + " and no sentence for it");
            }
        }

        check(solar > 0 && bridges > 0, "the catalogue must exercise solar and bridge cards");
        System.out.println("Buildings described: " + described
                + " of " + bm.getTemplates().size());

        /* -----------------------------------------------------------------
           A BROKEN DESCRIPTION IS A FAULT (BMD1)

           The laws above, each caused: a description broken one way is one
           fault, and the same building's own is none.
           ----------------------------------------------------------------- */
        System.out.println("\n=== A BROKEN DESCRIPTION ===");
        BuildingsTemplate any = bm.getTemplateByName("House");
        check(faults(any, ui.whatItDoes(any)).isEmpty(), "the House's own description is at fault");
        check(faults(any, List.of()).size() == 1, "an empty description is no fault");
        for (String broken : new String[] {"Carries 0 trips a month.", "Generates 0.0 kW of electricity.", "Hauls up to 0 tonnes a month.",
                "Rail capacity · 0 t/month.", "Monthly capacity at full staffing · 0 patients.", "Forest growth · 0 m³/month.",
                "Monthly production · 0 tonnes of steel.", "Maximum generation · 0.0 kW.", "Monthly capacity · 0 trips.",
                "Makes 120 cars of cars a month.", "Makes 120 null a month.", "Makes NaN cars a month.", "Makes Infinity cars a month.", "Makes 120 cars"}) {
            System.out.println("  " + broken);
            check(faults(any, List.of(broken)).size() == 1, "\"" + broken + "\" is no fault");
        }
        check(faults(any, List.of("Carries 0.5 trips a month.", "Monthly production · 0.5 tonnes of steel.",
                "Monthly trade · 0 t. Rail can cover 0 t.", "Holds 120 cars of steel.")).isEmpty(), "a half and a good of another are faults");

        /* -----------------------------------------------------------------
           WHAT A LAB SAYS (BMD1)

           A lab is posts of one field that work the problems the field's
           prize pays for (Research, R4). So its card names its posts, its
           field and who a purse goes to, and ends on what there is to work on
           now: nothing in a city founded the default way; in one founded the
           1900 way nothing without a prize, nothing a prize too small pays
           for, and with one that pays the problem a new lab would take
           (Research.labTarget()).
           ----------------------------------------------------------------- */
        System.out.println("\n=== THE LABS ===");
        Game city1900 = new Game(GameFiles.scratch("buildmenucheck-1900"), Founding.defaults().withUnfitted(true));
        if (city1900.getBuildingManager().getTemplates().isEmpty()) city1900.getBuildingManager().initializeTemplates();
        // A month, so that there are wages to price a post at: a city that has played none has none, and no problem is worth a prize.
        city1900.simulateMonths(1);
        double[] wages = city1900.getPopulationManager().getWagesPerType();
        int paying = 0;
        for (ResearchCatalog.Field f : ResearchCatalog.Field.values()) {
            BuildingsTemplate t = city1900.labTemplate(f);
            lab(game, game.labTemplate(f), "the default city", "The default start has no eligible projects.");
            lab(city1900, t, "no prize", "No prize is set for " + f.name().toLowerCase(java.util.Locale.ROOT));
            city1900.getResearch().setPrize(f, Double.MIN_NORMAL);
            check(city1900.getResearch().labTarget(f, city1900.getMonth(), wages) == null, "fixture: the smallest prize pays for a problem in " + f);
            lab(city1900, t, "a prize too small", "No current project qualifies");
            city1900.getResearch().setPrize(f, 1e9);
            ResearchCatalog.Entry target = city1900.getResearch().labTarget(f, city1900.getMonth(), wages);
            lab(city1900, t, "a prize that pays", target == null ? "No current project qualifies" : target.name());
            if (target != null) paying++;
            System.out.println("  " + t.getName() + ": " + new UserInterface(city1900).whatItDoes(t));
        }
        check(paying > 0, "fixture: no field has a problem a prize pays for");

        /* -----------------------------------------------------------------
           EVERY JOB TYPE HAS A NAME

           jobLabel() falls back to the lowercased enum constant, which means a
           new JobType does not break the card - it just puts UNIV_HIGHTECH_ENG
           in front of a player. A fallback that produces something plausible is
           exactly the kind that never gets noticed, so it is asserted here
           instead.
           ----------------------------------------------------------------- */
        System.out.println("\n=== JOB LABELS ===");
        for (JobType job : JobType.values()) {
            String label = ui.jobLabel(job);
            System.out.printf("  %-22s %s%n", job.name(), label);
            /*
             * NOT "the label differs from the enum constant". DIPLOMA's correct
             * written label IS "diploma", so that assertion fails on a label
             * that is right - the same trap as asserting a measurement is not
             * equal to a constant it can legitimately sit on. What actually
             * distinguishes a written label from a fallen-through enum name is
             * the shape: an enum constant carries underscores and shouts.
             */
            check(!label.contains("_"),
                    job.name() + " kept its underscore - the card is showing the enum"
                    + " constant, not a label");
            check(label.equals(label.toLowerCase()),
                    job.name() + " label is not written in lower case like its neighbours");
            check(label.length() <= 18, job.name() + " label is too long for the row");
        }

        /* -----------------------------------------------------------------
           THE TWO PRICES AGREE WITH THE TILL

           The row quotes calculateTotalCost(), which is the method
           processBuildOrder() charges with - so the quote and the debit cannot
           drift. What CAN drift is the claim the row makes about the two being
           equal: it showed one figure when the yard covered the materials and
           two when it did not (the 0.7.21 tile's sticker, then its all-in;
           since 0.7.25 every card shows both, the all-in first), and if that
           test disagreed with the arithmetic the player would see "$1,400"
           and be charged $3,200.

           AND THE ARITHMETIC IS THE TAXED PRICE (0.7.21; Jerus: "Update to the
           taxed price"). Since 0.7.19 the quote carries the builders' sales
           tax, grossed up so the builders keep exactly the work (Game, THE
           BUILDERS' PRICE; the project's the-price-keeps-up.md, section 2):

               G = (N + imports + plant x (1 - rM)) / (1 - rB)

           N the work - the template's cash cost with its labour at today's
           builders' wages (BuildingManager.nonMaterialCost()); the material
           beyond the yard, split between the plant and the world as the
           market would sell it (Markets.quote()); rB and rM the builders' and
           the plant's effective sales rates, each held to [0,
           TaxPolicy.MAX_INCOME_TAX] as the quote holds them. Worked here from
           those inputs, never read back off the quote it tests - a check that
           reads the answer it tests checks nothing. Until 0.7.21 the
           expectation was the sticker plus the material at the import price,
           and every building failed it from 0.7.19 on (73 checks).

           ...AND A PAVED ROAD'S BITUMEN (0.7.83, batch O6; Game, BITUMEN FOR
           THE PAVING): the builders buy its surface's binder with the order -
           Game.bitumenFor(t) tonnes, split between the refiners and the world
           as the market would sell it - and bill it the same way, the
           refiners' part net of the credit at their rate rR:

               G = (N + imports + plant x (1 - rM) + bitumen's world + refiners' x (1 - rR)) / (1 - rB)

           Nothing for every building but a Paved Road and an Elevated
           Highway, so the rest are the formula above to the bit. Until 0.7.83
           the two roads were the formula above, and failed it from then on.
           ----------------------------------------------------------------- */
        System.out.println("\n=== THE PRICE COLUMN ===");
        double stock = bm.getConstructionMaterials();
        double price = bm.getConstructionMaterialPrice();
        System.out.printf("  yard holds %,.0f materials at $%.2f%n%n", stock, price);

        TaxPolicy tax = game.getEconomyManager().getTaxPolicy();
        double rB = Math.max(0, Math.min(TaxPolicy.MAX_INCOME_TAX,
                tax.effectiveSalesRate(game.getSectors().construction())));
        double rM = Math.max(0, Math.min(TaxPolicy.MAX_INCOME_TAX,
                tax.effectiveSalesRate(game.getSectors().materials())));
        double rR = Math.max(0, Math.min(TaxPolicy.MAX_INCOME_TAX,
                tax.effectiveSalesRate(game.getSectors().refining())));
        System.out.printf("  the builders' sales rate %.2f%%, the plant's %.2f%%%n%n", rB * 100, rM * 100);

        int twoPrices = 0;
        for (BuildingsTemplate t : bm.getTemplates()) {
            double sticker = t.getCashCost();
            double allIn = game.calculateTotalCost(t, 1);
            double work = bm.nonMaterialCost(t);
            double beyond = Math.max(t.getConstructionMaterials() - stock, 0);
            Markets.Draw bought = game.getMarkets().quote(Good.MATERIALS, beyond, game.getSectors());
            Markets.Draw binder = game.getMarkets().quote(Good.BITUMEN, game.bitumenFor(t), game.getSectors());
            double expected = (work + bought.importCost() + bought.localCost() * (1 - rM)
                    + binder.importCost() + binder.localCost() * (1 - rR)) / (1 - rB);

            check(Math.abs(allIn - expected) < 1e-9,
                    t.getName() + ": quoted " + allIn + ", arithmetic says " + expected);
            check(allIn >= sticker - 1e-9,
                    t.getName() + ": the all-in price is BELOW the sticker price");

            if (allIn > sticker + .5) {
                twoPrices++;
                System.out.printf("  %-30s $%,.0f > $%,.0f%n", t.getName(), sticker, allIn);
            }
        }
        System.out.println("\n  " + twoPrices + " of " + bm.getTemplates().size()
                + " cost more than their sticker price on month one");

        /* -----------------------------------------------------------------
           THE RECEIPT SERIAL COUNTS

           The indicator flashes when the serial differs from the one the window
           last showed, which is the whole reason it is a serial and not a
           comparison of the receipt's contents: build the same thing twice and
           every field is identical. So the serial has to actually move on a
           second identical build, and NOT move on a refused one.
           ----------------------------------------------------------------- */
        System.out.println("\n=== THE RECEIPT SERIAL ===");

        BuildingsTemplate house = null;
        for (BuildingsTemplate t : bm.getTemplates()) {
            if (t.getName().equals("House")) house = t;
        }
        check(house != null, "the House template is missing");

        int before = game.getReceiptSerial();
        game.buildStack(house, 1, false);
        int first = game.getReceiptSerial();
        game.buildStack(house, 1, false);
        int second = game.getReceiptSerial();

        System.out.println("  serial: " + before + " -> " + first + " -> " + second);
        check(first == before + 1, "a build did not move the receipt serial");
        check(second == first + 1,
                "an IDENTICAL second build did not move the serial - the indicator"
                + " would treat it as already seen");
        check(game.getBuildQuantity() == 1, "the receipt lost the quantity");

        // A refusal is not a receipt. Ordering a hundred thousand houses fails
        // on cash, and the indicator must not flash for something that did not
        // happen.
        int beforeRefusal = game.getReceiptSerial();
        game.buildStack(house, 1_000_000, false);
        System.out.println("  after a refused order: " + game.getReceiptSerial());
        check(game.getReceiptSerial() == beforeRefusal,
                "a REFUSED build moved the receipt serial - the dot would flash for"
                + " a purchase that never happened");
        check(!game.hasNewReceipt(), "a refused build left a receipt standing");

        /* -----------------------------------------------------------------
           THE BUILD TAB'S PAGES (0.7.24)

           Jerus: "when you start the game you start in residential so the
           player without reading thinks he needs to building houses", and
           "Yes, rename them". Build opens on an Overview now, and the strip
           after it is the model's list (BuildAdvice.categories(), which
           BuildAdviceCheck holds: fourteen, every building in one) under the
           new names. Nothing above this section named a category, so none of
           it moved; this holds the window to the model, labels and order.
           ----------------------------------------------------------------- */
        System.out.println("\n=== THE BUILD TAB'S PAGES ===");
        List<String> pages = ui.buildPages();
        System.out.println("  " + pages);
        check(!pages.isEmpty() && pages.get(0).equals(BuildAdvice.OVERVIEW),
                "Build's first page is " + (pages.isEmpty() ? "nothing" : pages.get(0)) + ", not the Overview");
        check(BuildAdvice.OVERVIEW.equals(ui.buildOpensOn()),
                "a fresh window opens Build on " + ui.buildOpensOn() + ", not the Overview");
        List<BuildAdvice.Category> model = BuildAdvice.categories();
        check(pages.size() == model.size() + 1,
                "the strip has " + (pages.size() - 1) + " categories and the model " + model.size());
        for (int i = 0; i < model.size() && i + 1 < pages.size(); i++) {
            check(pages.get(i + 1).equals(model.get(i).name()),
                    "the strip's place " + (i + 1) + " reads " + pages.get(i + 1) + ", the model's " + model.get(i).name());
        }
        for (String old : new String[] {"Residential", "Commercial", "Industrial", "Roads & transit", "Rail", "Services"}) {
            check(!pages.contains(old), "the strip still reads " + old);
        }
        // ...and since FR4 (2026-10-19) the city's roads tab reads Infrastructure and the railway's Freight (BuildAdvice.ROADS and RAIL).
        check(pages.contains(BuildAdvice.ROADS) && pages.contains(BuildAdvice.RAIL),
                "the strip reads " + BuildAdvice.ROADS + " and " + BuildAdvice.RAIL + ": " + pages);

        System.out.println();
        if (failures == 0) {
            System.out.println("All checks passed");
        } else {
            System.out.println(failures + " check(s) failed");
        }
        System.exit(failures > 0 ? 1 : 0);
    }
}
