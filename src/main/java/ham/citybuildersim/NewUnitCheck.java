package ham.citybuildersim;

import com.google.gson.JsonElement;
import ham.citybuildersim.sectors.SpreadPlanner;
import ham.citybuildersim.ui.KeptBench;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.PrintStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Supplier;

import static ham.citybuildersim.HistoricalRecipeCheck.allExcept;
import static ham.citybuildersim.HistoricalRecipeCheck.at;
import static ham.citybuildersim.HistoricalRecipeCheck.priceForBothReaders;
import static ham.citybuildersim.HistoricalRecipeCheck.run;
import static ham.citybuildersim.HistoricalRecipeCheck.silent;

/**
 * A new building is read as it would run, not as the fleet standing runs: NewUnit beside the template, read by every
 * future-building figure.
 *
 * WHY (QN1, R2e's fifth review). In a city founded the 1900 way a template's live figures are the standing fleet's mix, while
 * a building ordered now is fitted with whatever EquipmentFit.fittedForNew() keeps: a Vehicle Works fleet carrying the
 * welding robot has fewer unskilled posts than the plant that cannot carry the robot's delivered invoice. The investors, the Build card,
 * the order bar, the staffing gate, the posts and draw on site, the bank's new-branch fee gate and the power ahead each
 * quoted the standing fleet. NewUnit.of() resolves one new building's figures where they are
 * read, and the template stays what is ordered, stacked and keyed.
 *
 * No oracle here resolves a proposal. Each expected value is taken from the ACTUAL state a new building runs: the fleet's
 * stack set unfitted for the pieces a new one would not get, the recipes applied, and the template's live figures read
 * there, or a door read through the standing routes (NewUnit.standing(), or the investors' door under
 * NewUnit.standingWhile(): the template as it stands, as main read it), then the fitting restored; or it is composed from
 * the recipe data. A wrong proposal therefore cannot reach both sides (REV-QN1, B). The fleet's own figures appear only as
 * each section's PREMISE: that the expected value differs from what a reader of the fleet would give, so a reader that
 * kept reading the fleet fails.
 *
 * WHAT THIS HAS TO PROVE:
 *
 *   1. A city founded the default way reads every template as it stands (nothing proposed, the same posts, draw, makes and
 *      uses), and no recipeChanges "without" block in buildings.json moves land, which NewUnit does not carry.
 *   2. The rejected welding robot: the actual new plant needs more unskilled workers, and the new unit, the
 *      investors' estimate, the appraisal and the investors' summary all read the new plant's.
 *   3. The staffing boundary with arrivals closed: the Build card carries the new plant's posts and running bill, the
 *      investors' own gate is STAFFING where the fleet's posts would pass, and the order bar counts the posts for two.
 *   4. The pulp mill's saved choice is kept, not re-chosen afresh by the moved prices (a guard).
 *   5. The bank's new-branch estimate and fee gate price the new branch's own clerks once, on the one branch that has them,
 *      and the gate's boundary is told from the removed (N + 1) x (C + extra) one. The same quote is held to the actual
 *      payroll of three branches with one business computer missing.
 *   6. With the robot accepted again the new unit's figures equal the template's, the template being the same object.
 *   7. Identities: the card, the appraisal and the investors keep the catalogue template through a month and a changed
 *      fitting input; the Build screen's own card, drawn kept, keeps the Build button and steps it was drawn with a month
 *      on, whose steps pressed then reprice the order bar at the actual new plants' posts and whose Build button orders the
 *      catalogue template; and the order on site is not touched by reading it.
 *   8. What is on site counts the actual new plants' posts, and the landlords' head shortage counts them too.
 *   9. The power ahead of a queued changed draw: two Cement Plants without their rotary kiln add the shaft kilns' draw,
 *      not the fleet's, and only from their completion.
 *  10. What a queued changed crew asks of the city: two Shared Services Centres without their computer add their own
 *      college posts to the colleges' places (CityNeeds.hires()) and their own posts to the landlords' head shortage.
 *  11. Power ahead: a queued Coal Power Plant whose new unit rejects the turbine and the pulverised coal generates less,
 *      and the power measure reads that generation.
 *  12. The card's goods: a new Electric Arc Furnace without its continuous caster burns fuel oil, and the card's words and
 *      its group's heading say it; a new Logging Camp without its chainsaw cuts less, and the card's outlets and its
 *      sentences say that cut; and a tripwire that no piece changes which goods are made, nor what a building on typed
 *      ground makes, where the heading's made words and stands() would read a new unit and the fleet alike.
 *  13. Held for one pass (AP1, WorksValue.hold()), on section 9's queued plants: inside a scope the power ahead at every
 *      horizon, and a power plant's avoided loss, are the bare figures to the bit; an order, a rush and a priority placed
 *      inside it, and the progress and the builders-first switch moved by hand, are read at the next call; one schedule is
 *      built for the scope with nothing changed on site (a count, WorksValue.SCHEDULES); a second city (saved and loaded),
 *      a second thread, and the second city's hold nested in g's read their own bare figures and leave g's scope as it
 *      was; closed, nothing is held.
 *
 * Sections 7 and 12 draw on the JavaFX toolkit (ui.KeptBench, KeptCheck's way); where it cannot start, their card parts
 * are said to be skipped, section 7 orders through buildStack() and says so, and the rest runs: the harness exits 0
 * without them, as KeptCheck does.
 */
public final class NewUnitCheck {
    static int fails, checks;
    static boolean quietRun;
    static final PrintStream out = System.out;

    static final String ROBOT = "welding-robot";

    static void check(String label, boolean ok, String detail) {
        checks++;
        if (!ok) fails++;
        if (ok && quietRun) return;
        out.println((ok ? "  ok " : "FAIL ") + label + (detail == null || detail.isBlank() ? "" : ": " + detail));
    }

    static void section(String title) { out.println("--- " + title + " ---"); }

    static boolean near(double a, double b) { return HistoricalLicenceCheck.near(a, b); }

    /** Whether two readings differ by more than rounding: the premise that a reader of the fleet would be told apart. */
    static boolean apart(double a, double b) { return Math.abs(a - b) > 1e-6 * Math.max(1, Math.max(Math.abs(a), Math.abs(b))); }

    /* ---------------- the actual state a new building runs ---------------- */

    /** The live figures of a template, and the investors' numbers, read in one state. */
    static final class Ran {
        final int[] jobs = new int[JobType.values().length];
        int total, electricity;
        double gen, production1, estimate, running;

        @Override public String toString() {
            return "posts " + jobs[JobType.NO_DIPLOMA.ordinal()] + "/" + total + ", draw " + electricity + ", gen " + gen
                    + ", production1 " + production1 + ", estimate " + estimate + ", running " + running;
        }
    }

    static Ran ranOf(Game g, BuildingsTemplate t, boolean priced) {
        Ran r = new Ran();
        for (JobType j : JobType.values()) r.jobs[j.ordinal()] = t.getJobs(j);
        r.total = t.getTotalJobs();
        r.electricity = t.getElectricityConsumption();
        r.gen = t.getGen();
        r.production1 = t.getProduction1();
        if (priced) {
            // Through the standing routes (REV-QN1, B): every proposal the investors' door asks for is read as the template
            // stands, so in the physically changed fleet the figure is that fleet's own, whatever a resolved proposal says.
            r.estimate = NewUnit.standingWhile(() -> g.getBusinessInvestment().order(t.getSector(), t, 1).profit());
            r.running = BuildCard.runningCost(g, NewUnit.standing(t));
        }
        return r;
    }

    /** The pieces a new building of t would not get now. */
    static Set<String> rejected(Game g, BuildingsTemplate t) {
        return rejected(g, t, 1);
    }

    static Set<String> rejected(Game g, BuildingsTemplate t, long count) {
        Set<String> kept = EquipmentFit.fittedForNew(g, t, count);
        Set<String> lacking = new TreeSet<>();
        for (Equipment e : t.getEquipment()) if (!kept.contains(e.getId())) lacking.add(e.getId());
        return lacking;
    }

    /**
     * Reads where a new building of t actually runs: the standing fleet's stack set without every piece a new one would not
     * get, the recipes applied, `read` run there, then the fitting put back and applied again.
     */
    static <T> T whereItRuns(Game g, BuildingsTemplate t, Supplier<T> read) {
        BuildingsStacks stack = g.getBuildingManager().getStack(t);
        Set<String> lacking = rejected(g, t);
        Map<String, Long> before = Map.copyOf(stack.getUnfittedView());
        for (String id : lacking) stack.setUnfitted(id, stack.getQuantity());
        run(g);
        try {
            return read.get();
        } finally {
            for (String id : lacking) stack.setUnfitted(id, before.getOrDefault(id, 0L));
            run(g);
        }
    }

    static boolean sameFigures(Game game, NewUnit u, BuildingsTemplate t) {
        long[] opening = !game.foundedUnfitted() && FleetEconomics.hasSectorForms(t)
                ? StackCrew.linear(t, 1) : StackCrew.opening(game, u, 1);
        for (JobType j : JobType.values()) if (opening[j.ordinal()] != t.getJobs(j)) return false;
        for (Good g : Good.values()) if (!near(u.makes(g), t.makes(g)) || !near(u.uses(g), t.uses(g))) return false;
        return java.util.Arrays.stream(opening).sum() == t.getTotalJobs() && u.getElectricityConsumption() == t.getElectricityConsumption()
                && near(u.getWaterConsumption(), t.getWaterConsumption()) && near(u.getGen(), t.getGen())
                && near(u.getConsumables(), t.getConsumables()) && near(u.getProduction1(), t.getProduction1())
                && near(u.steamRailShare(), t.steamRailShare()) && near(u.crackerPetrol(), t.crackerPetrol());
    }

    /** A 1900 city with one fitted Vehicle Works and every discovery known at the robot's date. */
    static final class Cars {
        Game game;
        BuildingsTemplate works;
        BuildingsStacks stack;
        Ran actual;
        double baseCash;
        double rejectedAt;
    }

    static Cars robotTown(String label) throws Exception {
        Cars c = new Cars();
        c.game = HistoricalLicenceCheck.town(label, true);
        allExcept(c.game, "");
        at(c.game, ResearchCatalog.knownFrom("E8"));
        c.works = HistoricalLicenceCheck.stand(c.game, "Vehicle Works", 1);
        c.stack = c.game.getBuildingManager().getStack(c.works);
        run(c.game);
        return c;
    }

    /** Changes the attached parts' native invoice while leaving current goods prices and the fleet's wages alone. */
    static boolean priceOff(Game g, BuildingsTemplate t, String... pieces) {
        List<String> required = List.of(pieces);
        double cash = t.getCashCost();
        for (int step = 0; step < 40 && !rejected(g, t).containsAll(required); step++) {
            cash *= 1.5;
            t.setCashCost(cash);
        }
        return rejected(g, t).containsAll(required);
    }

    static boolean rejectRobot(Cars c) {
        c.baseCash = c.works.getCashCost();
        boolean rejected = priceOff(c.game, c.works, ROBOT);
        c.rejectedAt = c.works.getCashCost();
        return rejected;
    }

    /** The same frozen lot with and without one attached piece, quoted by the native construction door. */
    private static double attachedInvoice(Game g, BuildingsTemplate t, String piece) {
        double complete = g.quoteBuildWithFitout(Fitout.without(t, List.of()), 1).total;
        double bare = g.quoteBuildWithFitout(Fitout.without(t, List.of(piece)), 1).total;
        return complete - bare;
    }

    static final int NO = JobType.NO_DIPLOMA.ordinal();

    /** Whether the toolkit has been tried, and why it is down (null: up); it starts once in a JVM, so sections 7 and 12 share it. */
    static boolean toolkitTried;
    static String toolkitDown;

    /** The JavaFX toolkit, started at the first ask (KeptCheck.startJavaFx()): null when it is up, else why not. */
    static String toolkit() {
        if (!toolkitTried) {
            toolkitTried = true;
            toolkitDown = KeptCheck.startJavaFx();
        }
        return toolkitDown;
    }

    /** The fitted fleet's quote: what the sector says of the fleet's figures, as a reader of the template would have quoted. */
    static double fleetQuote(Game g, BuildingsTemplate t, Sector owner) {
        return g.getBusinessInvestment().order(owner, NewUnit.standing(t), 1).profit();
    }

    /* ---------------- 1 ---------------- */

    static Game standingEverywhere() throws Exception {
        section("1. the default city reads every template as it stands; no undo moves land");
        Game modern = HistoricalLicenceCheck.town("QN1-default", false);
        int templates = 0, choices = 0, proposed = 0, differing = 0;
        for (BuildingsTemplate t : modern.getBuildingManager().getTemplates()) {
            NewUnit u = NewUnit.of(modern, t, 1);
            templates++;
            if (t.hasRecipeChoice()) choices++;
            if (u.proposed()) proposed++;
            if (u.template() != t || !sameFigures(modern, u, t)) differing++;
        }
        check("fixture: a city founded the default way, with templates that have a recipe choice",
                !modern.foundedUnfitted() && choices > 0 && templates > choices, templates + " templates, " + choices + " with a choice");
        check("every template's new unit is standing and carries the template's posts, draw, makes and uses",
                proposed == 0 && differing == 0, proposed + " proposed, " + differing + " differing");
        check("no game, no template: standing figures and null", NewUnit.of(null, modern.getBuildingManager().getTemplates().get(0), 1).template()
                == modern.getBuildingManager().getTemplates().get(0) && NewUnit.of(modern, null, 1) == null, "");

        JsonObject data = JsonParser.parseString(Files.readString(Path.of("src/main/resources/buildings.json"), StandardCharsets.UTF_8)).getAsJsonObject();
        int blocks = 0, moving = 0, loaded = 0, loadedMoving = 0;
        for (JsonElement element : data.getAsJsonArray("buildings")) {
            JsonObject definition = element.getAsJsonObject();
            if (!definition.has("recipeChanges")) continue;
            for (JsonElement change : definition.getAsJsonArray("recipeChanges")) {
                JsonObject without = change.getAsJsonObject().getAsJsonObject("without");
                blocks++;
                if (without.has("land") && without.get("land").getAsDouble() != 0) moving++;
            }
        }
        for (BuildingsTemplate t : modern.getBuildingManager().getTemplates())
            for (RecipeChange change : t.getRecipeChanges()) {
                loaded++;
                if (change.land() != 0) loadedMoving++;
            }
        check("data guard: no recipeChanges 'without' block in buildings.json moves land (NewUnit keeps the template's)",
                blocks > 0 && moving == 0 && loaded == blocks && loadedMoving == 0,
                blocks + " blocks in the file, " + loaded + " loaded, " + moving + "/" + loadedMoving + " moving land");
        return modern;
    }

    /* ---------------- 2 ---------------- */

    static void rejectedRobot(Cars c) throws Exception {
        section("2. the attached robot's invoice is dear, and the new plant needs more hands");
        Game g = c.game;
        BuildingsTemplate w = c.works;
        double[] wages = Recipes.pricesOf(g).wages();
        priceForBothReaders(g, Good.MACHINERY, .01);
        NewUnit kept = NewUnit.of(g, w, 1);
        double initialInvoice = attachedInvoice(g, w, ROBOT);
        boolean flips = rejectRobot(c);
        double dearInvoice = attachedInvoice(g, w, ROBOT);
        check("fixture: the original invoice keeps the robot; the dearer delivered invoice drops it",
                flips && kept.fitted().contains(ROBOT) && initialInvoice > 0 && dearInvoice > initialInvoice
                        && StackCrew.opening(g, kept, 1)[NO] == w.getJobs(JobType.NO_DIPLOMA),
                "attached invoice " + initialInvoice + " to " + dearInvoice + ", cash cost " + c.rejectedAt);
        c.actual = whereItRuns(g, w, () -> ranOf(g, w, true));
        Ran fleet = ranOf(g, w, true);
        Sector owner = g.getSectors().automotive();
        double fleetQuote = fleetQuote(g, w, owner);
        Set<String> lacking = rejected(g, w);
        int modern = w.defaultRecipe().getJobs(JobType.NO_DIPLOMA);
        double extraHands = w.getRecipeChanges().stream().filter(change -> change.piece() != null && lacking.contains(change.piece()))
                .mapToDouble(change -> change.jobs().getOrDefault(JobType.NO_DIPLOMA, 0.0)).sum();
        int transferred = w.getRecipeChanges().stream().filter(change -> change.piece() != null && lacking.contains(change.piece()))
                .mapToInt(RecipeChange::diplomaTransfer).sum();
        check("fixture: the fitted fleet has its modern crew; the actual new plant needs the extra hands for the pieces it lacks",
                fleet.jobs[NO] == modern && c.actual.jobs[NO] == Math.round(modern + extraHands) + transferred && extraHands > 0
                        && lacking.contains(ROBOT) && wages[NO] > 0 && c.stack.getUnfitted(ROBOT) == 0,
                "fleet " + fleet.jobs[NO] + ", actual " + c.actual.jobs[NO] + ", wage " + wages[NO]);
        NewUnit unit = NewUnit.of(g, w, 1);
        long[] opening = vehicleOpening(c, 1);
        long[] forecast = StackCrew.opening(g, unit, 1);
        check("the proposal keeps the catalogue template and prices the posts the plant adds to hiring",
                unit.proposed() && unit.template() == w && java.util.Arrays.equals(forecast, opening),
                "quoted " + java.util.Arrays.toString(forecast) + ", hired " + java.util.Arrays.toString(opening));
        check("premise: the fleet's quote differs from the actual new plant's estimate, so a reader of the fleet fails",
                apart(fleetQuote, c.actual.estimate), "fleet quote " + fleetQuote + ", actual new " + c.actual.estimate);
        double[] quotedWages = g.getEconomyManager().getWageRates();
        double addedPayroll = 0;
        for (int i = 0; i < opening.length; i++) addedPayroll += opening[i] * quotedWages[i];
        double measuredPayroll = addedPayroll;
        NewUnit measured = new NewUnit(unit, new NewUnit.OpeningQuote() {
            @Override public long[] crew() { return opening; }
            @Override public double payrollPerUnit() { return measuredPayroll; }
        });
        double openingProfit = g.getBusinessInvestment().order(owner, measured, 1).profit();
        double investors = g.getBusinessInvestment().order(w.getSector(), w, 1).profit();
        check("the investors price the new plant at the crew it adds beside the fitted plant",
                apart(openingProfit, c.actual.estimate) && near(investors, openingProfit),
                investors + " against " + openingProfit + " (separate crew " + c.actual.estimate + ")");
        BuildCard.Appraisal appraisal = BuildCard.appraise(g, w);
        BuildCard.Investors summary = BuildCard.investors(g, w);
        check("the appraisal and investors' summary price the same added crew",
                near(appraisal.estimate(), openingProfit) && near(summary.estimate(), openingProfit),
                appraisal.estimate() + ", " + summary.estimate() + " against " + openingProfit);
        check("none of them quotes the fleet's", apart(appraisal.estimate(), fleetQuote) && apart(summary.estimate(), fleetQuote)
                && apart(investors, fleetQuote), "fleet " + fleetQuote);
    }

    /* ---------------- 3 ---------------- */

    static void staffingBoundary(Cars c) throws Exception {
        section("3. the staffing boundary, arrivals closed: the card, the investors' gate and the order bar read the proposed posts");
        Game g = c.game;
        BuildingsTemplate w = c.works;
        Sector owner = g.getSectors().automotive();
        for (WageBand band : WageBand.values()) g.getMigration().holdArrivals(band);
        PopulationManager people = g.getPopulationManager();
        double[] existing = people.staffablePostsByBand();
        // Enough skilled heads for either crew, so the unskilled posts decide the result.
        double[] needed = existing.clone();
        // ...and the posts the builders' laid-off crews keep, which the staffing test counts as spoken for.
        for (JobType job : JobType.values())
            needed[WageBand.of(job).ordinal()] += Math.max(c.actual.jobs[job.ordinal()], w.getJobs(job))
                    + g.getBuildingManager().getPostsWithheld(job);
        needed[WageBand.NONE.ordinal()] = 0;
        double[] heads = needed.clone();
        people.restoreWorkforce((long) (10 * Arrays.stream(needed).sum() + 5000));
        for (int pass = 0; pass < 6; pass++) {
            people.restoreSkilledHeads(heads);
            double[] have = people.workforceByBand();
            for (int b = 1; b < heads.length; b++) heads[b] += Math.max(0, needed[b] - have[b]);
        }
        people.restoreSkilledHeads(heads);
        int skilled = (int) Math.ceil(Arrays.stream(heads).sum());
        boolean boundary = false;
        long at = 0;
        // Step up the unskilled workforce to the point where the fitted crew could be filled.
        for (int workers = skilled; workers <= skilled + existing[WageBand.NONE.ordinal()] + 2000 && !boundary; workers += 5) {
            people.restoreWorkforce(workers);
            at = workers;
            boundary = owner.staffing(NewUnit.standing(w), 1).passes() && !owner.staffing(NewUnit.of(g, w, 1), 1).passes();
        }
        check("fixture: a staffing pass for the fitted crew and a fail for the proposed crew, arrivals closed",
                boundary && c.actual.jobs[NO] > w.getJobs(JobType.NO_DIPLOMA), "workforce " + at);
        long[] opened = vehicleOpening(c, 1);
        double actualRunning = w.getUpkeep();
        double[] wages = people.getWagesPerType(), fill = people.getJobFillRate();
        for (JobType job : JobType.values()) actualRunning += opened[job.ordinal()] * wages[job.ordinal()] * fill[job.ordinal()];
        double fleetRunning = BuildCard.runningCost(g, NewUnit.standing(w));
        BuildCard.Figures card = BuildCard.of(g, w, null);
        check("the Build card is of the catalogue template and carries the proposed crew",
                card.template() == w && card.newUnit().template() == w && card.posts(JobType.NO_DIPLOMA) == opened[NO],
                "posts " + card.posts(JobType.NO_DIPLOMA));
        check("premise: the fleet's running bill differs from the actual new plant's", apart(fleetRunning, actualRunning),
                "fleet " + fleetRunning + ", actual new " + actualRunning);
        check("the card's running bill is the actual new plant's, not the fleet's",
                near(card.running(), actualRunning) && apart(card.running(), fleetRunning), card.running() + " against " + actualRunning);
        BuildCard.Investors summary = BuildCard.investors(g, w);
        check("the investors' own gate is STAFFING (the fitted crew would pass it)",
                summary.own() != null && summary.own().kind() == BuildCard.GateKind.STAFFING && owner.staffing(NewUnit.standing(w), 1).passes(),
                summary.own() == null ? "no gate" : String.valueOf(summary.own().kind()));
        Map<BuildingsTemplate, Long> two = Map.of(w, 2L);
        double[] bar = BuildAdvice.needs(g, two);
        double[] old = BuildAdvice.needs(two);
        check("the order bar counts the crew two new plants add and the old overload counts two fitted crews",
                bar[NO] == vehicleOpening(c, 2)[NO] && old[NO] == 2 * w.defaultRecipe().getJobs(JobType.NO_DIPLOMA) && bar[NO] != old[NO],
                "bar " + bar[NO] + ", fleet " + old[NO]);
    }

    /** Reads actual hiring with the resolved units standing beside the fitted plant, then restores the fixture. */
    private static long[] vehicleOpening(Cars c, long count) {
        return hiringWhenAdded(c.game, c.stack, count);
    }

    private static long[] hiringWhenAdded(Game g, BuildingsStacks stack, long count) {
        long[] added = new long[JobType.values().length];
        for (JobType job : JobType.values()) added[job.ordinal()] = -stack.getTotalJobs(job);
        Set<String> missing = rejected(g, stack.getBuilding(), count);
        Map<String, Long> previous = Map.copyOf(stack.getUnfittedView());
        stack.increaseQuantity(count);
        try {
            for (String piece : missing) stack.setUnfitted(piece, previous.getOrDefault(piece, 0L) + count);
            silent(() -> g.getRecipes().apply(g));
            for (JobType job : JobType.values()) added[job.ordinal()] += stack.getTotalJobs(job);
            return added;
        } finally {
            stack.removeQuantity(count);
            for (var entry : previous.entrySet()) stack.setUnfitted(entry.getKey(), entry.getValue());
            silent(() -> g.getRecipes().apply(g));
        }
    }

    static void furnaceOrder(Game g) throws Exception {
        section("two unfitted furnaces open with one crew for the order");
        allExcept(g, "E9");
        at(g, ResearchCatalog.knownFrom("E9") - 1);
        run(g);
        BuildingManager bm = g.getBuildingManager();
        BuildingsTemplate furnace = bm.getTemplateByName("Electric Arc Furnace");
        Sector owner = g.getSectors().byKey(furnace.getSector());
        Map<BuildingsTemplate, Long> order = Map.of(furnace, 2L);
        int diploma = JobType.DIPLOMA.ordinal();
        int handsBand = WageBand.of(JobType.NO_DIPLOMA).ordinal(), diplomaBand = WageBand.of(JobType.DIPLOMA).ordinal();
        long[] before = bm.getJobArrayBySector(owner.key());
        check("fixture: no standing furnaces, and the one-unit bar still says 37 ordinary and 2 diploma posts",
                bm.getQuantity(furnace.getId()) == 0 && BuildAdvice.needs(g, Map.of(furnace, 1L))[NO] == 37
                        && BuildAdvice.needs(g, Map.of(furnace, 1L))[diploma] == 2, "");
        double[] bar = BuildAdvice.needs(g, order);
        Sector.Staffing empty = owner.staffing(furnace, 2);
        PopulationManager people = g.getPopulationManager();
        double[] wageRates = people.getWagesPerType(), wages = wageRates.clone(), fill = people.getJobFillRate().clone();
        BuildAdvice.Ahead opening = BuildAdvice.opening(g, 0);
        double quoted = BuildAdvice.runningChange(g, Map.of(), order, opening);
        double withoutPay;
        Arrays.fill(wageRates, 0);
        try {
            withoutPay = BuildAdvice.runningChange(g, Map.of(), order, opening);
        } finally {
            System.arraycopy(wages, 0, wageRates, 0, wages.length);
        }
        Game.BuildResult[] placed = new Game.BuildResult[1];
        silent(() -> placed[0] = g.buildStack(furnace, 2, false));
        BuildingsStacks stack = bm.getStack(furnace);
        check("fixture: both furnaces go through the build queue", placed[0] == Game.BuildResult.SUCCESS
                && stack != null && stack.getUnderConstruction() == 2, String.valueOf(placed[0]));
        if (stack == null || stack.getUnderConstruction() != 2) return;
        double siteHands = bm.postsOnSite(owner.key(), JobType.NO_DIPLOMA), siteDiplomas = bm.postsOnSite(owner.key(), JobType.DIPLOMA);
        Sector.Staffing onSite = owner.staffingWithCrewsSpare(furnace, 1);
        Sector.Staffing included = owner.staffingWithOwnSites(furnace, 2);
        double[] claimed = people.staffablePostsByBand();
        for (int month = 0; month < 24 && stack.getUnderConstruction() > 0; month++)
            silent(() -> g.fitWhatFinished(bm.advanceConstruction(1_000_000)));
        run(g);
        long hands = stack.getTotalJobs(JobType.NO_DIPLOMA), diplomas = stack.getTotalJobs(JobType.DIPLOMA);
        check("two furnaces actually finish without casters and hire 75 ordinary and 3 diploma posts",
                stack.getQuantity() == 2 && stack.getUnderConstruction() == 0 && stack.getUnfitted("continuous-caster") == 2
                        && hands == 75 && diplomas == 3, hands + "/" + diplomas);
        check("the order bar uses the crew of the actual openings", bar[NO] == hands && bar[diploma] == diplomas,
                bar[NO] + "/" + bar[diploma]);
        check("the staffing gate and the posts on site use the crew of the actual openings",
                empty.wanted()[handsBand] == hands && empty.wanted()[diplomaBand] == diplomas
                        && siteHands == hands && siteDiplomas == diplomas,
                "gate " + empty.wanted()[handsBand] + "/" + empty.wanted()[diplomaBand] + ", site " + siteHands + "/" + siteDiplomas);
        long[] after = bm.getJobArrayBySector(owner.key());
        double payroll = 0;
        boolean agreed = true;
        for (JobType job : JobType.values()) {
            int slot = job.ordinal();
            long opened = after[slot] - before[slot];
            agreed &= opened == stack.getTotalJobs(job);
            claimed[WageBand.of(job).ordinal()] += opened;
            payroll += opened * wages[slot] * fill[slot];
        }
        double[] supply = people.supplyByBand(claimed);
        for (int band = 0; band < supply.length; band++) supply[band] -= claimed[band];
        check("the staffing gate counts the two on-site furnaces once",
                Arrays.equals(empty.spare(), included.spare()) && Arrays.equals(onSite.spare(), supply),
                "spare diploma workers " + onSite.spare()[diplomaBand] + " vs " + supply[diplomaBand]
                        + "; included " + included.spare()[diplomaBand] + " vs " + empty.spare()[diplomaBand]);
        check("the order's monthly operating cost includes the exact opened crew's payroll",
                agreed && near(quoted - withoutPay, payroll), (quoted - withoutPay) + " vs " + payroll);

        Map<BuildingsTemplate, Long> one = Map.of(furnace, 1L);
        stack.removeQuantity(1);
        run(g);
        check("fixture: one casterless furnace offers 37 ordinary and 2 diploma posts",
                stack.getTotalJobs(JobType.NO_DIPLOMA) == 37 && stack.getTotalJobs(JobType.DIPLOMA) == 2, "");
        double[] besideStanding = BuildAdvice.needs(g, one);
        Sector.Staffing standingGate = owner.staffing(furnace, 1);
        check("one extra casterless furnace adds 38 ordinary and 1 diploma posts beside a standing one",
                besideStanding[NO] == 38 && besideStanding[diploma] == 1
                        && standingGate.wanted()[handsBand] == 38 && standingGate.wanted()[diplomaBand] == 1,
                besideStanding[NO] + "/" + besideStanding[diploma] + ", gate "
                        + standingGate.wanted()[handsBand] + "/" + standingGate.wanted()[diplomaBand]);
        check("the card uses the incremental crew's pay beside a standing furnace",
                near(BuildCard.runningCost(g, furnace) - furnace.getUpkeep(),
                        38 * wages[NO] * fill[NO] + wages[diploma] * fill[diploma] + payrollForOtherBands(stack, wages, fill)),
                "running " + BuildCard.runningCost(g, furnace));
        furnaceCard(g, furnace, after, bm.getJobArrayBySector(owner.key()));
        furnacePressure(g, furnace, owner, stack);

        stack.removeQuantity(1);
        run(g);
        silent(() -> placed[0] = g.buildStack(furnace, 1, false));
        check("fixture: one casterless furnace has been ordered with none standing",
                placed[0] == Game.BuildResult.SUCCESS && stack.getUnderConstruction() == 1, String.valueOf(placed[0]));
        double[] besidePending = BuildAdvice.needs(g, one);
        Sector.Staffing pendingGate = owner.staffing(furnace, 1);
        check("one extra casterless furnace also adds 38 ordinary and 1 diploma posts beside the pending one",
                besidePending[NO] == 38 && besidePending[diploma] == 1
                        && pendingGate.wanted()[handsBand] == 38 && pendingGate.wanted()[diplomaBand] == 1,
                besidePending[NO] + "/" + besidePending[diploma] + ", gate "
                        + pendingGate.wanted()[handsBand] + "/" + pendingGate.wanted()[diplomaBand]);
        double stagedQuote = BuildAdvice.runningChange(g, one, order, opening);
        Arrays.fill(wageRates, 0);
        try {
            withoutPay = BuildAdvice.runningChange(g, one, order, opening);
        } finally {
            System.arraycopy(wages, 0, wageRates, 0, wages.length);
        }
        double incrementalPayroll = 38 * wages[NO] * fill[NO] + wages[diploma] * fill[diploma]
                + payrollForOtherBands(stack, wages, fill);
        check("the cost of a second opening uses the payroll difference after a first opening",
                near(stagedQuote - withoutPay, incrementalPayroll), (stagedQuote - withoutPay) + " vs " + incrementalPayroll);
        double undone = BuildAdvice.runningChange(g, order, one, opening);
        check("undoing the second planned opening reverses its operating cost", near(undone, -stagedQuote),
                undone + " vs " + -stagedQuote);
        silent(() -> g.fitWhatFinished(bm.advanceConstruction(1_000_000)));
        if (stack.getQuantity() != 1) {
            check("fixture: the pending casterless furnace opens", false, String.valueOf(stack.getQuantity()));
            return;
        }
        check("the standing crew is correct as soon as construction opens",
                stack.getTotalJobs(JobType.NO_DIPLOMA) == 37 && stack.getTotalJobs(JobType.DIPLOMA) == 2,
                stack.getTotalJobs(JobType.NO_DIPLOMA) + "/" + stack.getTotalJobs(JobType.DIPLOMA));
        run(g);

        // The previously placed order keeps its fitted caster even if one ordered now would leave it off.
        allExcept(g, "");
        at(g, ResearchCatalog.knownFrom("E9"));
        double cash = furnace.getCashCost();
        priceOff(g, furnace, "continuous-caster");
        run(g);
        stack.startConstruction(1, Fitout.without(furnace, List.of()));
        double[] besideFittedSite = BuildAdvice.needs(g, one);
        Sector.Staffing ownSites = owner.staffingWithOwnSites(furnace, 2);
        double siteNo = bm.postsOnSite(owner.key(), JobType.NO_DIPLOMA);
        double siteDip = bm.postsOnSite(owner.key(), JobType.DIPLOMA);
        long[] first = bm.getJobArrayBySector(owner.key());
        silent(() -> placed[0] = g.buildStack(furnace, 1, false));
        check("fixture: the new order keeps its actual unfitted lot behind the fitted unit",
                placed[0] == Game.BuildResult.SUCCESS && stack.getLots().size() == 2, String.valueOf(placed[0]));
        for (int month = 0; month < 24 && stack.getUnderConstruction() > 0; month++)
            silent(() -> g.fitWhatFinished(bm.advanceConstruction(1_000_000)));
        run(g);
        long[] mixed = bm.getJobArrayBySector(owner.key());
        check("the planned and on-site crews together match what the mixed fleet hires",
                stack.getQuantity() == 3 && stack.getUnfitted("continuous-caster") == 2
                        && mixed[NO] - first[NO] == besideFittedSite[NO] + siteNo
                        && mixed[diploma] - first[diploma] == besideFittedSite[diploma] + siteDip
                        && mixed[NO] - first[NO] == ownSites.wanted()[handsBand]
                        && mixed[diploma] - first[diploma] == ownSites.wanted()[diplomaBand],
                (mixed[NO] - first[NO]) + "/" + (mixed[diploma] - first[diploma])
                        + ", site " + siteNo + "/" + siteDip + ", extra " + besideFittedSite[NO] + "/" + besideFittedSite[diploma]);
        stack.removeQuantity(1);
        stack.setUnfitted("continuous-caster", 2);
        furnace.setCashCost(cash);
    }

    private static double payrollForOtherBands(BuildingsStacks stack, double[] wages, double[] fill) {
        double payroll = 0;
        for (JobType job : JobType.values())
            if (job != JobType.NO_DIPLOMA && job != JobType.DIPLOMA)
                payroll += stack.getBuilding().getJobs(job) * wages[job.ordinal()] * fill[job.ordinal()];
        return payroll;
    }

    /** The same card gives the per-order crew in its short line and in its open details. */
    private static void furnaceCard(Game g, BuildingsTemplate furnace, long[] pair, long[] first) throws Exception {
        String down = toolkit();
        if (down != null) {
            out.println("  (no furnace card display: the JavaFX toolkit cannot start here - " + down + ")");
            return;
        }
        int diploma = JobType.DIPLOMA.ordinal();
        long ordinary = pair[NO] - first[NO], qualified = pair[diploma] - first[diploma];
        PopulationManager people = g.getPopulationManager();
        long workforce = people.getWorkforce();
        double[] heads = people.getSkilledHeads().clone();
        double[] wages = people.getWagesPerType(), original = wages.clone();
        people.restoreWorkforce(100_000);
        people.restoreSkilledHeads(new double[] {0, 20_000, 20_000, 10_000});
        Arrays.fill(wages, 0);
        wages[NO] = 3;
        wages[diploma] = 17;
        double expected = ordinary * wages[NO] + qualified * wages[diploma];
        String expectedMoney = ham.citybuildersim.ui.Money.money(expected) + "/mo";
        try {
            KeptCheck.fx(() -> {
                KeptBench bench = new KeptBench(g);
                String name = furnace.getName();
                KeptBench.Page page = bench.build("Build, second furnace", BuildAdvice.categoryOf(furnace).name(),
                        Map.of(name, 2L), Set.of(name));
                bench.home(page);
                bench.drawKept(page);
                bench.passes();
                boolean summary = bench.buildBarSays(unskilled(ordinary) + ", ");
                boolean details = bench.buildCardNeedsSays(unskilled(ordinary) + " · " + qualified + " diploma");
                check("the second furnace's card shows the exact crew in its summary and details",
                        ordinary == 38 && qualified == 1 && summary && details,
                        ordinary + "/" + qualified + ", summary " + summary + ", details " + details);
                check("the two-furnace rendered order bar shows all the incremental posts",
                        bench.buildOrderNeeds().startsWith(unskilled(75) + " · 3 diploma holders · "),
                        bench.buildOrderNeeds());
                String shown = bench.buildStatValue("Wages at full staffing");
                check("the second furnace's card prints the monthly wages of the actual crew",
                        expectedMoney.equals(shown), shown + " against " + expectedMoney);
                return null;
            });
        } finally {
            System.arraycopy(original, 0, wages, 0, wages.length);
            people.restoreWorkforce(workforce);
            people.restoreSkilledHeads(heads);
        }
    }

    /** Measure the whole crews before pricing what a hold can bid for its diploma posts. */
    private static void furnacePressure(Game g, BuildingsTemplate furnace, Sector owner, BuildingsStacks stack) {
        EconomyManager economy = g.getEconomyManager();
        BusinessInvestment plans = g.getBusinessInvestment();
        PopulationManager people = g.getPopulationManager();
        GoodsMarket steel = g.getMarkets().get(Good.STEEL);
        double steelPrice = steel.getLocalPrice(), importPrice = steel.getWorldImportSet(), exportPrice = steel.getWorldExportSet();
        long workforce = people.getWorkforce();
        long[] standing = people.getJobs();
        double[] heads = people.getSkilledHeads().clone(), original = economy.getWageRates();
        long[] next = hiringWhenAdded(g, stack, 1), pair = hiringWhenAdded(g, stack, 2);
        int diploma = JobType.DIPLOMA.ordinal();
        int band = WageBand.DIPLOMA.ordinal();
        double[] wages = original.clone();
        wages[NO] = 3;
        wages[diploma] = 17;
        plans.setOrderWaitOutput(null);
        BusinessDebtManager credit = economy.getBusinessDebtManager();
        double originalPrime = credit.getPrimeRate();
        try {
            HistoricalRecipeCheck.priceForBothReaders(g, Good.STEEL, 10);
            long[] occupied = new long[standing.length];
            occupied[diploma] = 100;
            people.restoreWorkforce(1_000);
            people.restoreSkilledHeads(new double[] {0, 0, 9, 0});
            people.updateJobs(occupied);
            long[] bank = g.getBuildingManager().getJobArrayByName("Commercial Bank");
            economy.updateWages(wages, bank);
            double single = owner.staffed(() -> plans.order(owner.key(), furnace, 1).profit());
            double record = credit.getRecordSurcharge(owner.key());
            double prime = WantedPostsCheck.primeFor(g, furnace, single - 2 * wages[diploma]);
            credit.setPrimeRate(prime - record);
            out.println("  With only the diploma band short, the native gate would allow the order. The test passes that crew to a controlled refusal.");
            for (int count = 1; count <= 2; count++) {
                long[] opened = count == 1 ? next : pair;
                Sector.Staffing natural = owner.staffingWithCrewsSpare(furnace, count);
                double[] wanted = natural.wanted(), spare = natural.spare();
                boolean onlyDiplomaShort = true;
                for (int b = 0; b < wanted.length; b++) {
                    onlyDiplomaShort &= (wanted[b] > Math.max(0, spare[b])) == (b == band);
                }
                double payrollChange = payroll(opened, wages) - count * payroll(next, wages);
                double margin = count * single - payrollChange
                        - plans.interestHurdle(plans.getCostOf(furnace, count), prime);
                check("fixture: only diploma holders are short for a paying order of " + count + " furnaces",
                        natural.passes() && onlyDiplomaShort && opened[diploma] == (count == 1 ? 1 : 3)
                                && wanted[band] == opened[diploma] && margin > 0,
                        "wanted/spare " + Arrays.toString(wanted) + "/" + Arrays.toString(spare) + ", margin " + margin);

                // Ordinary staffing allows this small shortfall. Supply a refusal to exercise the native bid on exactly those bands.
                Sector held = new Sector(owner.key(), furnace.getName(), BuildingType.HEAVY_INDUSTRY) {
                    @Override protected NewUnit newUnit(BuildingsTemplate t) { return owner.newUnit(t); }
                    @Override public double staffed(java.util.function.DoubleSupplier read) { return owner.staffed(read); }
                    @Override protected double openingProfit(NewUnit unit, BusinessInvestment investment, BusinessInvestment.OpeningOrder order) {
                        return investment.order(owner, unit, order.count()).profit();
                    }
                    @Override public Staffing staffingWithCrewsSpare(BuildingsTemplate t, long n) {
                        return new Staffing(natural.share, natural.shareNow, wanted, spare, new double[wanted.length],
                                new boolean[wanted.length], natural.drawn(), this, t, n);
                    }
                };
                WantedPosts requests = g.getWantedPosts();
                requests.beginMonth();
                g.noteStaffingHold(held.staffingWithCrewsSpare(furnace, count));
                WantedPosts.Ask ask = requests.asks().isEmpty() ? null : requests.asks().getFirst();
                double expected = 1 + margin / (opened[diploma] * wages[diploma]);
                check("a hold for " + count + " furnaces bids its exact earnings margin over its diploma payroll",
                        ask != null && ask.posts()[band] == opened[diploma] && near(ask.payFactor(), expected),
                        (ask == null ? "no bid" : Double.toString(ask.payFactor())) + " against " + expected
                                + " (margin " + margin + ", diploma bill " + opened[diploma] * wages[diploma] + ")");
            }
            people.restoreWorkforce(0);
            people.restoreSkilledHeads(new double[heads.length]);
            Sector.Staffing refused = owner.staffing(furnace, 2);
            g.getWantedPosts().beginMonth();
            g.noteStaffingHold(refused);
            check("the same order reaches WantedPosts through a real staffing refusal when the city runs out of workers",
                    !refused.passes() && g.getWantedPosts().getAsked() == 1,
                    "staffable share " + refused.share + ", asks " + g.getWantedPosts().getAsked());
        } finally {
            credit.setPrimeRate(originalPrime);
            steel.setWorldPrices(importPrice, exportPrice);
            steel.setLocalPrice(steelPrice);
            economy.updateWages(original, g.getBuildingManager().getJobArrayByName("Commercial Bank"));
            people.restoreWorkforce(workforce);
            people.restoreSkilledHeads(heads);
            people.updateJobs(standing);
            plans.setOrderWaitOutput(g::orderWaitOutput);
            g.getWantedPosts().beginMonth();
        }
    }

    /* ---------------- 4 ---------------- */

    static void pulpChoice() throws Exception {
        section("4. a pulp mill's saved choice is the new unit's, not a fresh one (a guard)");
        Game g = HistoricalLicenceCheck.town("QN1-pulp", true);
        allExcept(g, "");
        at(g, PolicyDates.monthOf(2000, 1));
        BuildingsTemplate mill = HistoricalLicenceCheck.stand(g, "Pulp Mill", 1);
        priceForBothReaders(g, Good.PULPWOOD, 1000);
        priceForBothReaders(g, Good.RESIDUES, .001);
        run(g);
        String saved = mill.runningRecipeIds()[0];
        priceForBothReaders(g, Good.RESIDUES, 1e6);
        Recipe fresh = Recipes.best(mill, true, g.getMonth(), Recipes.pricesOf(g), g.getResearch());
        silent(() -> g.getRecipes().apply(g));
        double groundwood = mill.getRecipe("groundwood").uses().getOrDefault(Good.RESIDUES, 0.0);
        check("fixture: a Pulp Mill with no independent changes saved kraft; moved residue prices now prefer groundwood, which uses no residues",
                mill.getRecipeChanges().isEmpty() && saved.equals("kraft") && fresh.getId().equals("groundwood") && groundwood == 0,
                saved + " -> " + fresh.getId() + ", groundwood residues " + groundwood);
        NewUnit unit = NewUnit.of(g, mill, 1);
        check("guard: the new pulp mill keeps kraft's figures (residues 21500, the mill's own), whatever a fresh choice would pick",
                mill.uses(Good.RESIDUES) == 21500 && unit.uses(Good.RESIDUES) == 21500 && unit.uses(Good.RESIDUES) == mill.uses(Good.RESIDUES)
                        && "kraft".equals(unit.recipeId()) && sameFigures(g, unit, mill) && unit.template() == mill,
                "residues " + unit.uses(Good.RESIDUES) + ", recipe " + unit.recipeId());
    }

    /* ---------------- 5 ---------------- */

    static void bankClerks() throws Exception {
        section("5. the bank's new branch: its own clerks, once, and the fee gate's boundary");
        Game g = HistoricalLicenceCheck.town("QN1-bank", true);
        allExcept(g, "");
        at(g, Math.max(ResearchCatalog.knownFrom("B1"), ResearchCatalog.knownFrom("B3")));
        BuildingsTemplate branch = g.getBuildingManager().getTemplateByName("Commercial Bank");
        double catalogueCash = branch.getCashCost();
        HistoricalRecipeCheck.fitted(branch, g.getBuildingManager().getStack(branch));
        run(g);
        priceOff(g, branch, "business-computer", "cash-machine");
        double[] wages = Recipes.pricesOf(g).wages();
        BuildingsStacks stack = g.getBuildingManager().getStack(branch);
        long[] firstCrew = hiringWhenAdded(g, stack, 1);
        double extra = 0;
        for (JobType job : JobType.values()) extra += (firstCrew[job.ordinal()] - branch.averageJobs(job)) * wages[job.ordinal()];
        Bank bank = g.getBank();
        long n = g.getBuildingManager().countByName("Commercial Bank");
        double c = bank.laterBranchCost();
        Set<String> kept = EquipmentFit.fittedForNew(g, branch, 1);
        check("fixture: a fitted bank with a branch standing and a cost known; the new branch rejects both machines and hires clerks at positive wages",
                n >= 1 && bank.getBranches() == n && c > 0 && extra > 0 && !kept.contains("business-computer") && !kept.contains("cash-machine"),
                n + " branches, C " + c + ", extra clerks " + extra);
        double expected = bank.feesPerBranchWithAnother(n) - c - extra;
        double fleetEstimate = bank.feesPerBranchWithAnother(n) - c;
        double quote = g.getBusinessInvestment().order(branch.getSector(), branch, 1).profit();
        check("the investors' new-branch estimate carries the new branch's clerks over a later branch's cost",
                near(quote, expected) && apart(quote, fleetEstimate), quote + " against " + expected + " (the fleet's " + fleetEstimate + ")");

        Field fees = Bank.class.getDeclaredField("accountFees");
        Field exempt = Bank.class.getDeclaredField("lastUpkeepPerLater");
        fees.setAccessible(true);
        exempt.setAccessible(true);
        double lastUpkeepPerLater = exempt.getDouble(bank);
        double threshold = n * c + (c + extra) - lastUpkeepPerLater;
        fees.setDouble(bank, threshold + extra / 4);
        double above = bank.getAccountFees();
        boolean coversAbove = bank.feesWouldCoverAnother(n);
        boolean removedRefusesAbove = above + lastUpkeepPerLater < (n + 1) * (c + extra);
        fees.setDouble(bank, threshold - extra / 4);
        double below = bank.getAccountFees();
        boolean coversBelow = bank.feesWouldCoverAnother(n);
        boolean fleetCoversBelow = below + lastUpkeepPerLater >= (n + 1) * c;
        check("fixture: positive fees just above and just below N x C + (C + extra) - the charter's exemption",
                above > 0 && below > 0 && above > below, "above " + above + ", below " + below + ", threshold " + threshold);
        check("just above, the gate lets the branch open; just below, it does not",
                coversAbove && !coversBelow, "above " + coversAbove + ", below " + coversBelow);
        check("premise: the removed (N + 1) x (C + extra) gate would have refused the case above, and the fleet's C would have passed the case below",
                removedRefusesAbove && fleetCoversBelow, "removed refuses above " + removedRefusesAbove + ", fleet C passes below " + fleetCoversBelow);

        BuildingManager bm = g.getBuildingManager();
        stack.addQuantity(3 - n);
        HistoricalRecipeCheck.fitted(branch, stack);
        stack.setUnfitted("business-computer", 1);
        run(g);

        EconomyManager econ = g.getEconomyManager();
        double[] full = new double[JobType.values().length];
        Arrays.fill(full, 1);
        int diploma = JobType.DIPLOMA.ordinal();
        int college = JobType.COLLEGE_BUSINESS.ordinal();
        wages[NO] = 1;
        wages[diploma] = 2;
        wages[college] = 4;
        long[] jobs = bm.getJobArrayByName("Commercial Bank");
        econ.updateJobFillRate(full);
        econ.updateWages(wages, jobs);
        priceOff(g, branch, "business-computer", "cash-machine");
        bank.refresh(3, 0, 0, 0, 0, 0);
        double expectedStanding = 14 * wages[NO] + 22 * wages[diploma]
                + 42 * wages[JobType.COLLEGE_BUSINESS.ordinal()]
                + 12 * wages[JobType.UNIV_FINANCE.ordinal()] + 3 * wages[JobType.UNIV_LAW.ordinal()];
        bank.payRunning(econ.getBankPayroll(), 0, 0, 0);
        bank.closeMonth();
        double later = bank.laterBranchCost();
        check("fixture: one missing computer makes the bank hire 14 ordinary and 22 diploma staff, at different wages",
                jobs[NO] == 14 && jobs[diploma] == 22 && near(later * 3, expectedStanding),
                jobs[NO] + "/" + jobs[diploma] + ", three branches cost " + later * 3 + " against " + expectedStanding);
        BusinessInvestment plans = g.getBusinessInvestment();
        double standingShare = plans.standingWageBill(branch);
        check("a standing branch is priced at its share of the bank's actual payroll",
                near(standingShare, expectedStanding / 3), standingShare + " against " + expectedStanding / 3);
        long[] nextCrew = hiringWhenAdded(g, stack, 1);
        double addedPayroll = payroll(nextCrew, wages);
        check("the fourth branch without either machine hires 19 ordinary, one diploma and 18 college business workers",
                nextCrew[NO] == 19 && nextCrew[diploma] == 1 && nextCrew[college] == 18,
                nextCrew[NO] + "/" + nextCrew[diploma] + "/" + nextCrew[college]);
        double newCost = bank.newBranchCost();
        check("the branch quote replaces the actual standing payroll with the payroll the order adds to hiring",
                near(newCost, addedPayroll), newCost + " against " + addedPayroll);
        threshold = 3 * later + addedPayroll - exempt.getDouble(bank);
        double standaloneThreshold = threshold - wages[NO] - wages[college];
        fees.setDouble(bank, (standaloneThreshold + threshold) / 2);
        below = bank.getAccountFees();
        coversBelow = bank.feesWouldCoverAnother();
        fees.setDouble(bank, threshold + (threshold - standaloneThreshold) / 2);
        above = bank.getAccountFees();
        coversAbove = bank.feesWouldCoverAnother();
        check("the real bank refuses the lower fee that covered a standalone crew, then accepts the higher fee",
                standaloneThreshold < below && below < threshold && threshold < above && !coversBelow && coversAbove,
                "standalone " + standaloneThreshold + ", fees " + below + "/" + above + ", actual hurdle " + threshold
                        + ", covers " + coversBelow + "/" + coversAbove);
        quote = plans.order(branch.getSector(), branch, 1).profit();
        expected = bank.feesPerBranchWithAnother(3) - addedPayroll;
        check("the investors' fourth-branch estimate prices the same payroll once", near(quote, expected), quote + " against " + expected);

        long[] pairCrew = hiringWhenAdded(g, stack, 2);
        double wholeCost = 2 * (bank.laterBranchCost() - standingShare) + payroll(pairCrew, wages);
        double expectedPair = bank.feesPerBranch() * 3 * 2 / 5 - wholeCost;
        double estimatedPair = plans.order(branch, 2).profit();
        check("two new branches divide the actual fee pool five ways and pay the whole added crew",
                near(estimatedPair, expectedPair) && apart(estimatedPair, 2 * quote), estimatedPair + " against " + expectedPair);
        bankCollegeDemand(g, branch, stack);
        stack.removeQuantity(3);
        long[] inIsolation = hiringWhenAdded(g, stack, 1);
        check("the standalone branch hires 18 ordinary, one diploma and 17 college business workers",
                inIsolation[NO] == 18 && inIsolation[diploma] == 1 && inIsolation[college] == 17
                        && near(threshold - standaloneThreshold, addedPayroll - payroll(inIsolation, wages)),
                inIsolation[NO] + "/" + inIsolation[diploma] + "/" + inIsolation[college]);
        branch.setCashCost(catalogueCash);
        signedBankCard(g, branch, stack);
    }

    /** Open the rendered orders' lots and measure the payroll actually debited by the bank at full staffing. */
    private static void signedBankCard(Game g, BuildingsTemplate branch, BuildingsStacks stack) throws Exception {
        section("the signed bank crew on the card and in mixed orders");
        allExcept(g, "B5");
        priceForBothReaders(g, Good.MACHINERY, .001);
        stack.addQuantity(9);
        stack.setUnfitted("cash-machine", 1);
        run(g);
        BuildingManager buildings = g.getBuildingManager();
        BuildingsTemplate store = buildings.getTemplateByName("Convenience Store");
        BuildingsTemplate station = buildings.getTemplateByName("Filling Station");
        Fitout bankFit = Fitout.of(g, branch, 1), storeFit = Fitout.of(g, store, 1), stationFit = Fitout.of(g, station, 1);
        check("fixture: nine computerized branches with one cash machine missing will order a fully fitted tenth",
                stack.getQuantity() == 9 && stack.getUnfitted("business-computer") == 0
                        && stack.getUnfitted("cash-machine") == 1 && bankFit.without().isEmpty(),
                stack.getQuantity() + " branches, " + stack.getUnfittedView() + " standing, new order without " + bankFit.without());

        PopulationManager people = g.getPopulationManager();
        people.restoreWorkforce(100_000);
        people.restoreSkilledHeads(new double[] {0, 20_000, 20_000, 10_000});
        double[] wages = people.getWagesPerType();
        Arrays.fill(wages, 10);
        wages[NO] = 20;
        double[] dearerOrdinary = wages.clone();
        dearerOrdinary[NO] = 50;
        double[] full = new double[wages.length];
        Arrays.fill(full, 1);
        g.getEconomyManager().updateJobFillRate(full);
        List<String> names = List.of(branch.getName(), store.getName(), station.getName());
        long[] standing = buildings.getJobArrayByName(names.get(0));
        long[] shops = buildings.getJobArrayByName(names.get(1));
        long[] fuel = buildings.getJobArrayByName(names.get(2));
        record CardRead(List<String> staff, boolean needs, String wages, String order) {}
        List<CardRead> rendered = new ArrayList<>();
        String down = toolkit();
        if (down == null) {
            KeptCheck.fx(() -> {
                KeptBench bench = new KeptBench(g);
                String category = BuildAdvice.categoryOf(branch).name();
                Map<String, Long> orders = new java.util.LinkedHashMap<>();
                for (String name : names) {
                    orders.put(name, 1L);
                    if (orders.size() == 2) wages[NO] = dearerOrdinary[NO];
                    KeptBench.Page page = bench.build("Build, signed bank order", category, orders, Set.of(names.get(0)));
                    bench.home(page);
                    bench.drawKept(page);
                    rendered.add(new CardRead(bench.buildStaffFigure(),
                            bench.buildCardNeedsSays("7 fewer workers without diplomas · 9 diploma holders · 13 business-college graduates"),
                            bench.buildStatValue("Change in wages"), bench.buildOrderNeeds()));
                }
                return null;
            });
        } else {
            out.println("  (no bank card display: the JavaFX toolkit cannot start here - " + down + ")");
        }
        wages[NO] = 20;

        buildings.addStack(branch, 1, false, bankFit);
        buildings.addStack(store, 1, false, storeFit);
        buildings.addStack(station, 1, false, stationFit);
        silent(() -> g.fitWhatFinished(buildings.advanceConstruction(1_000_000)));
        run(g);
        long[] opened = buildings.getJobArrayByName(names.get(0));
        long[] crew = new long[opened.length];
        for (int i = 0; i < crew.length; i++) crew[i] = opened[i] - standing[i];
        long total = Arrays.stream(crew).sum();
        long mixed = crew[NO] + buildings.getJobArrayByName(names.get(1))[NO] - shops[NO];
        long cancelled = mixed + buildings.getJobArrayByName(names.get(2))[NO] - fuel[NO];
        double actualPayroll = bankCashWages(g, opened, wages) - bankCashWages(g, standing, wages);
        double lowerPayroll = bankCashWages(g, opened, dearerOrdinary) - bankCashWages(g, standing, dearerOrdinary);
        check("the actual tenth branch releases seven ordinary posts and adds 27 elsewhere",
                stack.getQuantity() == 10 && crew[NO] == -7 && total == 20 && near(actualPayroll, payroll(crew, wages)),
                Arrays.toString(crew) + ", net " + total + ", cash payroll change " + actualPayroll);
        check("the opened shop partly offsets the releases and the filling station cancels them",
                mixed == -3 && cancelled == 0, "ordinary " + crew[NO] + " / " + mixed + " / " + cancelled);
        if (down != null) return;

        String money = ham.citybuildersim.ui.Money.money(actualPayroll) + "/mo";
        CardRead card = rendered.getFirst();
        List<String> summary = card.staff();
        check("the native bank card shows net staff with the released jobs in its summary and details",
                summary.size() == 3 && "NET STAFF".equals(summary.getFirst()) && "20".equals(summary.get(1))
                        && summary.getLast().contains("7 fewer workers without diplomas") && card.needs(),
                summary + ", details " + card.needs());
        check("the native Change in wages row matches the marginal cash payroll at full staffing",
                money.equals(card.wages()), card.wages() + " against " + money);
        String savings = "saves " + ham.citybuildersim.ui.Money.money(-lowerPayroll) + "/mo";
        String shown = rendered.get(1).wages();
        check("the native Change in wages row shows savings when the released posts cost the bank more than the hires",
                lowerPayroll < 0 && near(lowerPayroll, payroll(crew, dearerOrdinary)) && savings.equals(shown),
                shown + " against " + savings);
        String bankBar = card.order(), mixedBar = rendered.get(1).order(), cancelledBar = rendered.getLast().order();
        check("the order bar shows one release and the jobs added by the same bank order",
                bankBar.startsWith("7 fewer workers without diplomas · 9 diploma holders · 13 business-college graduates · 1 lawyer · 4 finance graduates · "),
                bankBar);
        check("the mixed order bar nets the releases against the new openings and drops the exact cancellation",
                mixedBar.startsWith("3 fewer workers without diplomas · 10 diploma holders · ")
                        && cancelledBar.startsWith("10 diploma holders · ") && !cancelledBar.contains("workers without diplomas"),
                mixedBar + " / " + cancelledBar);
    }

    private static double bankCashWages(Game g, long[] posts, double[] wages) {
        EconomyManager economy = g.getEconomyManager();
        Bank bank = g.getBank();
        economy.updateWages(wages, posts);
        double cash = bank.getCash();
        bank.payRunning(economy.getBankPayroll(), 0);
        double paid = cash - bank.getCash();
        bank.setCash(cash);
        return paid;
    }

    /** Native college places before and after a site with two saved fittings, compared with each field hired. */
    private static void bankCollegeDemand(Game g, BuildingsTemplate branch, BuildingsStacks stack) {
        BuildingManager bm = g.getBuildingManager();
        PopulationManager people = g.getPopulationManager();
        double[] original = people.getSkilledHeads().clone(), heads = original.clone();
        heads[WageBand.COLLEGE.ordinal()] = 0;
        people.restoreSkilledHeads(heads);
        try {
            double before = CityNeeds.hires(g, EducationType.COLLEGE, 1);
            int business = JobType.COLLEGE_BUSINESS.ordinal();
            long[] standing = bm.getJobArrayByName(branch.getName());
            Fitout manual = Fitout.of(g, branch, 1);
            Fitout fitted = Fitout.without(branch, List.of());
            stack.startConstruction(1, manual);
            double firstPlaces = CityNeeds.hires(g, EducationType.COLLEGE, 1) - before;
            stack.startConstruction(1, fitted);
            DataSave data = new DataSave();
            data.setLotsById(bm.getLotsById());
            var gson = new com.google.gson.Gson();
            stack.restoreLots(List.of());
            bm.restoreLots(gson.fromJson(gson.toJson(data), DataSave.class).getLotsById());
            List<BuildingsStacks.Lot> lots = stack.getLots();
            check("fixture: three branches, one missing its computer, and two distinct saved lots on one site",
                    stack.getQuantity() == 3 && stack.getUnfitted("business-computer") == 1
                            && stack.getUnderConstruction() == 2 && lots.size() == 2
                            && lots.getFirst().fitOf(branch).without().containsAll(List.of("business-computer", "cash-machine"))
                            && lots.getLast().fitOf(branch).without().isEmpty(), lots.size() + " lots");
            double allPlaces = CityNeeds.hires(g, EducationType.COLLEGE, 1) - before;
            silent(() -> g.fitWhatFinished(bm.advanceConstruction((int) manual.points())));
            long[] first = bm.getJobArrayByName(branch.getName());
            check("the fourth branch's queued college demand matches its 18 actual business posts",
                    stack.getQuantity() == 4 && first[business] - standing[business] == 18
                            && near(firstPlaces, first[business] - standing[business]),
                    firstPlaces + " places against " + (first[business] - standing[business]) + " hires");
            silent(() -> g.fitWhatFinished(bm.advanceConstruction(1_000_000)));
            long[] opened = bm.getJobArrayByName(branch.getName());
            long businessHires = opened[business] - standing[business];
            long engineeringHires = opened[JobType.COLLEGE_ENGINEERING.ordinal()] - standing[JobType.COLLEGE_ENGINEERING.ordinal()];
            long healthHires = opened[JobType.COLLEGE_HEALTH.ordinal()] - standing[JobType.COLLEGE_HEALTH.ordinal()];
            check("the two saved lots' college demand matches hiring in business, engineering and health",
                    stack.getQuantity() == 5 && stack.getUnderConstruction() == 0 && businessHires == 33
                            && engineeringHires == 0 && healthHires == 0 && near(allPlaces, businessHires + engineeringHires + healthHires),
                    allPlaces + " places against " + businessHires + "/" + engineeringHires + "/" + healthHires + " hires");
            stack.removeQuantity(2);
            stack.setUnfitted("business-computer", 1);
            stack.setUnfitted("cash-machine", 0);
            run(g);
        } finally {
            people.restoreSkilledHeads(original);
        }
    }

    private static double payroll(long[] crew, double[] wages) {
        double bill = 0;
        for (JobType job : JobType.values()) bill += crew[job.ordinal()] * wages[job.ordinal()];
        return bill;
    }

    static void plannerMargins(Cars c) throws Exception {
        section("the vehicle and machinery planners price the jobs added to their stacks");
        Game g = c.game;
        allExcept(g, "");
        BuildingsTemplate supply = HistoricalLicenceCheck.stand(g, "Fabrication Works", 3);
        BuildingsTemplate machine = HistoricalLicenceCheck.stand(g, "Machine Works", 1);
        BuildingManager bm = g.getBuildingManager();
        bm.setTemplateKnown(t -> t == c.works || t == machine);
        c.stack.removeQuantity(c.stack.getQuantity());
        bm.getStack(machine).removeQuantity(1);
        priceForBothReaders(g, Good.CARS, 500);
        MaterialsCheck.handWorkers(g);
        g.getBusinessInvestment().setLandAvailable(400_000_000, 0);
        run(g);
        check("fixture: the standing fabricators can feed the vehicle candidate",
                g.getSectors().automotive().biggestDrawAllowed(Good.FABRICATED_STEEL, g) >= c.works.uses(Good.FABRICATED_STEEL),
                supply.getName());
        check("fixture: the next Vehicle Works rejects the robot", rejectRobot(c), "cash cost " + c.rejectedAt);
        plannerMargin(g, c.works, false);
        priceForBothReaders(g, Good.MACHINERY, 1000);
        run(g);
        priceOff(g, machine, "carbide-tools");
        plannerMargin(g, machine, true);
    }

    /** The actual crews on both sides of the new opening, then the planner with those first units standing or on site. */
    private static void plannerMargin(Game g, BuildingsTemplate t, boolean queued) {
        BuildingManager bm = g.getBuildingManager();
        BuildingsStacks stack = bm.getStack(t);
        Sector owner = g.getSectors().byKey(t.getSector());
        BusinessInvestment plans = g.getBusinessInvestment();
        long[] inIsolation = hiringWhenAdded(g, stack, 1);
        Set<String> missing = rejected(g, t);
        int preceding = queued ? 2 : 1;
        stack.increaseQuantity(preceding);
        if (queued) for (String piece : missing) stack.setUnfitted(piece, 1);
        silent(() -> g.getRecipes().apply(g));
        long[] added = hiringWhenAdded(g, stack, 1);
        if (queued) {
            stack.removeQuantity(preceding);
            stack.startConstruction(1, Fitout.without(t, missing));
            stack.startConstruction(1, Fitout.without(t, List.of()));
            silent(() -> g.getRecipes().apply(g));
        }

        EconomyManager economy = g.getEconomyManager();
        double[] wages = economy.getWageRates();
        double addedPayroll = payroll(added, wages);
        double payrollGap = addedPayroll - payroll(inIsolation, wages);
        NewUnit unit = plans.newUnit(t, 1);
        NewUnit measured = new NewUnit(unit, new NewUnit.OpeningQuote() {
            @Override public long[] crew() { return added; }
            @Override public double payrollPerUnit() { return addedPayroll; }
        });
        double[] rent = { 0 };
        plans.setLicenceCost(u -> u.template() == t ? rent[0] : 0);
        double beforeRent = plans.order(owner, measured, 1).profit();
        double halfGap = Math.abs(payrollGap) / 2;
        double cost = plans.getCostOf(t, 1);
        check("fixture: " + t.getName() + " can be staffed and built, and its added hires differ from an isolated crew",
                owner.staffing(unit, 1).passes() && plans.plotsAvailableFor(t) >= 1 && cost > 0 && halfGap > 0
                        && (queued ? stack.getUnderConstruction() == preceding : stack.getQuantity() == preceding),
                "staffable " + owner.staffing(unit, 1).share + ", plots " + plans.plotsAvailableFor(t) + ", cost " + cost
                        + ", ordinary hires " + inIsolation[NO] + " vs " + added[NO] + ", payroll difference " + payrollGap
                        + ", missing fittings " + missing);

        rent[0] = beforeRent - halfGap;
        BusinessInvestment.Decision above = owner.plan(plans, g);
        double aboveEarnings = BuildCard.appraise(g, t).estimate();
        rent[0] = beforeRent + halfGap;
        BusinessInvestment.Decision below = owner.plan(plans, g);
        double belowEarnings = BuildCard.appraise(g, t).estimate();
        check(t.getName() + " orders one when the added crew earns a surplus and holds when it would lose money",
                above.build && above.template == t && above.quantity == 1 && !below.build,
                "quote " + aboveEarnings + "/" + belowEarnings + ", isolated " + (payrollGap + halfGap) + "/"
                        + (payrollGap - halfGap) + ", decisions " + above.reason + " / " + below.reason);
        check(t.getName() + " quotes both sides of the planner's boundary at the opened payroll",
                near(aboveEarnings, halfGap) && near(belowEarnings, -halfGap), aboveEarnings + "/" + belowEarnings);

        economy.setSectorCash(owner.key(), 0);
        double needs = g.interestTest(owner.key(), t, 1, beforeRent, cost).needs();
        rent[0] = beforeRent - needs + Math.copySign(halfGap, payrollGap);
        BuildCard.Appraisal appraisal = BuildCard.appraise(g, t);
        double quote = appraisal.estimate();
        Game.InterestTest debt = g.interestTest(owner.key(), t, 1, quote, cost);
        Game.InterestTest isolatedDebt = g.interestTest(owner.key(), t, 1, quote + payrollGap, cost);
        check(t.getName() + " and its card use the opened payroll on the deciding side of the debt hurdle",
                needs > 0 && near(quote, needs - Math.copySign(halfGap, payrollGap))
                        && debt.carries() == (payrollGap < 0) && debt.carries() != isolatedDebt.carries()
                        && appraisal.at(BuildCard.GateKind.INTEREST) == (debt.carries() ? BuildCard.Mark.PASS : BuildCard.Mark.FAIL),
                "quote " + quote + ", hurdle " + needs + ", isolated " + (quote + payrollGap)
                        + ", debt " + debt.carries() + "/" + isolatedDebt.carries());
        plans.setLicenceCost(null);
        if (queued) {
            silent(() -> g.fitWhatFinished(bm.advanceConstruction(1_000_000)));
            run(g);
            check("the Machine Works queue finishes with the same added hires used in the planner fixture",
                    stack.getUnderConstruction() == 0 && stack.getQuantity() == preceding
                            && Arrays.equals(added, hiringWhenAdded(g, stack, 1)), "standing " + stack.getQuantity());
        }
    }

    /* ---------------- 6 ---------------- */

    static void matching(Cars c) throws Exception {
        section("6. with the robot accepted again, the new unit's figures are the template's");
        Game g = c.game;
        BuildingsTemplate w = c.works;
        w.setCashCost(c.baseCash);
        run(g);
        NewUnit unit = NewUnit.of(g, w, 1);
        check("fixture: the original invoice keeps the robot again and the quote is resolved",
                EquipmentFit.fittedForNew(g, w, 1).contains(ROBOT) && unit.proposed() && unit.fitted().contains(ROBOT) && w.getJobs(JobType.NO_DIPLOMA) == 100,
                "fitted " + unit.fitted());
        check("its figures equal the template's and its template is the same object",
                unit.template() == w && sameFigures(g, unit, w) && StackCrew.opening(g, unit, 1)[NO] == 100,
                "unit " + StackCrew.opening(g, unit, 1)[NO] + " against " + w.getJobs(JobType.NO_DIPLOMA));
        BuildCard.Figures card = BuildCard.of(g, w, null);
        check("the card and the investors' estimate then agree with the fleet's own figures",
                card.template() == w && card.posts(JobType.NO_DIPLOMA) == 100
                        && near(g.getBusinessInvestment().order(w.getSector(), w, 1).profit(), fleetQuote(g, w, g.getSectors().automotive())),
                "");
    }

    /** The investment desk's cost (Fitout.of()) and profit (NewUnit.of()), in their raw bits. */
    static long[] investmentQuote(Cars c) {
        BusinessInvestment plans = c.game.getBusinessInvestment();
        return new long[] { Double.doubleToRawLongBits(plans.getCostOf(c.works, 1)),
                Double.doubleToRawLongBits(plans.order(c.works.getSector(), c.works, 1).profit()) };
    }

    static void heldForInvestment(Cars c, Game other) throws Exception {
        section("2b. private investment prices a template's equipment once per decision (AP9)");
        Game g = c.game;
        BuildingsTemplate t = c.works;
        SpreadPlanner.MoneyGate original = g.orderGate();
        int[] priced = {0};
        g.setOrderGate(new SpreadPlanner.MoneyGate() {
            @Override public double testedOn(double cost, double cash) {
                if (NewUnit.resolving()) priced[0]++;
                return original.testedOn(cost, cash);
            }
            @Override public String words() { return original.words(); }
        });
        try {
            Set<String> pieces = EquipmentFit.fittedForNew(g, t, 1);
            int once = priced[0];
            priced[0] = 0;
            long[] bare = investmentQuote(c);
            int barePriced = priced[0];
            long[] standing = NewUnit.standingWhile(() -> investmentQuote(c));
            long[] licence = HeldQuotesCheck.licencePricing(() -> investmentQuote(c));
            check("fixture: the new plant omits the robot, its bare quote prices equipment more than once, and the standing and licence quotes differ",
                    !pieces.contains(ROBOT) && once > 0 && barePriced > once && !Arrays.equals(bare, standing) && !Arrays.equals(bare, licence),
                    "one fit " + once + " pricings, bare " + barePriced);

            priced[0] = 0;
            try (var held = NewUnit.hold(g)) {
                long[] first = investmentQuote(c);
                NewUnit unit = NewUnit.of(g, t, 1);
                long[] second = investmentQuote(c);
                check("cost and profit agree with bare to the bit on both reads, and share one real equipment pricing",
                        Arrays.equals(first, bare) && Arrays.equals(second, bare) && priced[0] == once && unit.fitted().equals(pieces),
                        "held " + priced[0] + " pricings");
                check("a nested reader of the same city reuses its proposal and leaves it held",
                        NewUnit.heldWhile(g, () -> NewUnit.of(g, t, 1)) == unit && NewUnit.of(g, t, 1) == unit, "");
                check("another city prices its own pieces even for the same template object",
                        EquipmentFit.fittedForNew(other, t, 1).contains(ROBOT) && NewUnit.of(g, t, 1) == unit, "");
                boolean[] onThread = {false};
                Thread thread = new Thread(() -> onThread[0] = NewUnit.of(g, t, 1) != unit && Arrays.equals(investmentQuote(c), bare));
                thread.start();
                thread.join();
                check("a simultaneous reader prices its own proposal to the same bits", onThread[0], "");

                priced[0] = 0;
                check("a warm proposal leaves the standing and licence routes on their own figures",
                        Arrays.equals(NewUnit.standingWhile(() -> investmentQuote(c)), standing)
                                && Arrays.equals(HeldQuotesCheck.licencePricing(() -> investmentQuote(c)), licence), "");
                NewUnit.standingWhile(() -> EquipmentFit.fittedForNew(g, t, 1));
                int standingPriced = priced[0];
                HeldQuotesCheck.licencePricing(() -> EquipmentFit.fittedForNew(g, t, 1));
                check("even direct equipment choices inside either pricing use that pricing's inputs",
                        standingPriced > 0 && priced[0] > standingPriced && NewUnit.of(g, t, 1) == unit, "");
            }

            // A writer runs between decisions and restores the original invoice for the attached piece.
            t.setCashCost(c.baseCash);
            long[] affordable = investmentQuote(c);
            RuntimeException endReading = new RuntimeException("fixture ends a warm reading");
            NewUnit[] warm = {null};
            try {
                NewUnit.heldWhile(g, () -> {
                    warm[0] = NewUnit.of(g, t, 1);
                    check("the next decision refits after the price moves, and the proposal-first quote matches bare to the bit",
                            warm[0].fitted().contains(ROBOT) && !Arrays.equals(affordable, bare)
                                    && Arrays.equals(investmentQuote(c), affordable), "");
                    throw endReading;
                });
            } catch (RuntimeException ending) {
                if (ending != endReading) throw ending;
            }
            t.setCashCost(c.rejectedAt);
            NewUnit fresh = NewUnit.of(g, t, 1);
            check("the exceptional exit releases the fitted unit before the next writer and read",
                    fresh != warm[0] && !fresh.fitted().contains(ROBOT) && Arrays.equals(investmentQuote(c), bare), "");
        } finally {
            g.setOrderGate(original);
            t.setCashCost(c.rejectedAt);
        }
    }

    /** The month's real decision readers receive the same fitted unit more than once in a decision. */
    static void investmentPass(Cars c) throws Exception {
        section("14. the month's investment pass reuses proposals in its actual decisions (AP9)");
        Game g = c.game;
        BusinessInvestment plans = g.getBusinessInvestment();
        for (Sector sector : g.getSectors().all()) plans.releaseSector(sector.key());
        Map<NewUnit, Boolean> seen = new IdentityHashMap<>();
        int[] hits = {0};
        plans.watchOrders(new BusinessInvestment.OrderWatch() {
            @Override public void proposalRead(NewUnit unit) {
                if (unit != null && unit.proposed() && seen.put(unit, true) != null) hits[0]++;
            }
        });
        try {
            Method invest = Game.class.getDeclaredMethod("runPrivateInvestment");
            invest.setAccessible(true);
            invest.invoke(g);
        } finally {
            plans.watchOrders(null);
        }
        check("the month's investment readers hit warmed equipment proposals", hits[0] > 0,
                hits[0] + " repeat reads among " + seen.size() + " fitted proposals");
        check("the month's final writing boundary leaves the next equipment read fresh",
                NewUnit.of(g, c.works, 1) != NewUnit.of(g, c.works, 1), "");
    }

    /* ---------------- 7 and 8 ---------------- */

    /** An order on site as the Build card's reads must leave it: the stack, its sites and their contracts. */
    static List<Object> siteSnapshot(Game g, BuildingsTemplate w) {
        BuildingsStacks stack = g.getBuildingManager().getStack(w);
        List<Object> snapshot = new ArrayList<>();
        snapshot.add(stack);
        snapshot.add(stack.getBuilding());
        snapshot.add(stack.getQuantity());
        snapshot.add(stack.getUnderConstruction());
        snapshot.add(Double.doubleToLongBits(g.onSiteMonths(w)));
        for (BuildingsStacks.Contract k : stack.getContracts()) {
            snapshot.add(k);
            snapshot.add(k.payer);
            snapshot.add(Arrays.asList(k.getValue(), k.units, k.allowance, k.recovered));
        }
        return snapshot;
    }

    static void identitiesAndSite() throws Exception {
        section("7. identities: through a month, a changed fitting input and an order on site");
        Cars c = robotTown("QN1-queue");
        Game g = c.game;
        BuildingsTemplate w = c.works;
        HistoricalLicenceCheck.stand(g, "Construction Depot", 4);   // builders, so that a site has a wait
        priceForBothReaders(g, Good.MACHINERY, .01);
        run(g);
        BuildCard.Figures first = BuildCard.of(g, w, null);
        BuildCard.Appraisal appraisal = BuildCard.appraise(g, w);
        BuildCard.Investors summary = BuildCard.investors(g, w);
        check("the card, the appraisal and the investors keep the catalogue template and the new unit has the fleet's 100 hands",
                first.template() == w && first.newUnit().template() == w && appraisal.template() == w && summary.building().equals(w.getName())
                        && first.posts(JobType.NO_DIPLOMA) == 100 && w.getJobs(JobType.NO_DIPLOMA) == 100,
                "posts " + first.posts(JobType.NO_DIPLOMA));
        // The Build screen's own card (REV-QN1, D): the Vehicles page drawn kept with two dialled up and its tile picked
        // (UX7), its card's Build button and its count held from this draw and pressed and typed after a month and a changed fitting input, as a player does.
        String down = toolkit();
        final KeptBench bench = down == null ? KeptCheck.fx(() -> new KeptBench(g)) : null;
        final KeptBench.Page page = bench == null ? null : KeptCheck.fx(() -> bench.build("Build, Vehicles, two Vehicle Works dialled",
                BuildAdvice.VEHICLES, Map.of(w.getName(), 2L)));
        final KeptBench.BuildOrder held = bench == null ? null : KeptCheck.fx(() -> {
            bench.home(page);
            bench.buildPick(w.getName());
            bench.drawKept(page);
            bench.passes();
            return bench.buildOrder(w.getName());
        });
        if (bench == null) out.println("  (no held order: the JavaFX toolkit cannot start here - " + down + ")");
        else check("fixture: the Vehicles page has the catalogue template's card, two dialled up, and 200 hands while the robot pays",
                held != null && held.template() == w && held.button() != null && held.reprice() != null && held.count() != null
                        && KeptCheck.fx(() -> bench.buildBarSays(unskilled(200))), held == null ? "no card" : "");

        if (bench != null) KeptCheck.fx(() -> { silent(() -> g.simulateMonths(1)); return null; });
        else silent(() -> g.simulateMonths(1));
        HistoricalRecipeCheck.fitted(w, c.stack);
        priceForBothReaders(g, Good.MACHINERY, .01);
        run(g);
        BuildCard.Figures later = BuildCard.of(g, w, null);
        check("a month on, a fresh card is of the same template with the current unit",
                later.template() == w && later.newUnit().template() == w && later.posts(JobType.NO_DIPLOMA) == 100
                        && g.getBuildingManager().getStack(w) == c.stack, "posts " + later.posts(JobType.NO_DIPLOMA));
        final KeptBench.BuildOrder kept = bench == null ? null : KeptCheck.fx(() -> {
            bench.drawKept(page);
            bench.passes();
            return bench.buildOrder(w.getName());
        });
        // The redraw makes the card's order afresh (orderControls() under Kept.scope("order")): its reprice is a new one, and the
        // kept nodes - the Build button, the count - carry the new closures (ActionButton.onPress(), the count's keys).
        if (bench != null) check("a month on, the kept page keeps the Build button and the count held from the first draw, on the catalogue template's card",
                kept != null && held != null && kept.button() == held.button() && kept.count() == held.count()
                        && kept.template() == w,
                kept == null ? "no card" : "button " + (kept.button() == held.button() ? "kept" : "redrawn") + ", count "
                        + (kept.count() == held.count() ? "kept" : "redrawn")
                        + ", reprice " + (kept.reprice() == held.reprice() ? "the same" : "made afresh"));
        boolean flips = rejectRobot(c);
        c.actual = whereItRuns(g, w, () -> ranOf(g, w, true));
        BuildCard.Figures dear = BuildCard.of(g, w, null);
        check("fixture: the dearer invoice now drops the robot; a fresh card of the same template has the actual new crew",
                flips && dear.template() == w && dear.newUnit().template() == w && dear.posts(JobType.NO_DIPLOMA) == vehicleOpening(c, 1)[NO]
                        && c.actual.jobs[NO] > w.getJobs(JobType.NO_DIPLOMA) && BuildCard.appraise(g, w).template() == w,
                "posts " + dear.posts(JobType.NO_DIPLOMA) + ", actual " + c.actual.jobs[NO]);

        // The queue: nothing else on site, so what the readers count below is the two plants.
        BuildingManager bm = g.getBuildingManager();
        check("fixture: nothing else on site and nothing pending", bm.getStacksUnderConstruction().isEmpty()
                && bm.getJobsUnderConstruction() == 0 && bm.postsOnSite(w.getSector(), JobType.NO_DIPLOMA) == 0
                && WorksValue.pendingPowerLoad(g, 1000) == 0 && g.getBuildingOutputAtEveryPost() > 0,
                "site output " + g.getBuildingOutputAtEveryPost());
        silent(() -> g.setCashForTest(Founding.WEALTHY_CASH * 100));
        if (bench != null) {
            // The kept card's count, typed between draws as a player types it: three, then two again; each
            // runs what the last draw set, the card's reprice into the order bar. Then the held Build button, the same node, pressed.
            long fleetPosts = w.getJobs(JobType.NO_DIPLOMA);
            String[] words = {unskilled(vehicleOpening(c, 3)[NO]), unskilled(3 * fleetPosts),
                    unskilled(vehicleOpening(c, 2)[NO]), unskilled(2 * fleetPosts)};
            boolean[] bar = KeptCheck.fx(() -> {
                boolean[] at = new boolean[6];
                if (held == null || held.count() == null) return at;   // no count found: the check below fails
                held.count().setText("3");
                at[0] = bench.buildBarSays(words[0]);
                at[1] = bench.buildBarSays(words[1]);
                at[2] = bench.buildDialled(w.getName()) == 3;
                held.count().setText("2");
                at[3] = bench.buildBarSays(words[2]);
                at[4] = bench.buildBarSays(words[3]);
                at[5] = bench.buildDialled(w.getName()) == 2;
                return at;
            });
            check("the kept count reprices the order bar for three proposed crews and then two",
                    bar[0] && !bar[1] && bar[2] && bar[3] && !bar[4] && bar[5],
                    "at three \"" + words[0] + "\" " + bar[0] + ", \"" + words[1] + "\" " + bar[1] + ", dialled 3 " + bar[2]
                            + "; at two \"" + words[2] + "\" " + bar[3] + ", \"" + words[3] + "\" " + bar[4] + ", dialled 2 " + bar[5]);
            if (held != null && held.button() != null) KeptCheck.fx(() -> { silent(() -> KeptBench.click(held.button())); return null; });
        } else {
            silent(() -> g.buildStack(w, 2, false));
        }
        BuildingsStacks site = bm.getStack(w);
        long dialled = bench == null ? 0 : KeptCheck.fx(() -> bench.buildDialled(w.getName()));
        check(bench != null ? "the held Build button, pressed then, orders the catalogue template: two on its own stack's site, and the card's dial back to none"
                        : "with no toolkit, the order is placed by buildStack(), not the card: two of the catalogue template on its own stack's site",
                site == c.stack && site.getBuilding() == w && site.getUnderConstruction() == 2 && dialled == 0,
                "on site " + site.getUnderConstruction() + ", dialled " + dialled);
        List<Object> before = siteSnapshot(g, w);
        BuildCard.of(g, w, null);
        BuildCard.investors(g, w);
        BuildCard.appraise(g, w);
        BuildCard.of(g, w, BuildAdvice.Measure.of(BuildAdvice.Kind.POWER));
        check("with the order on site, the card, the investors and the appraisal leave the stack, its quantity, its sites, the wait and the contracts as they were",
                before.equals(siteSnapshot(g, w)) && site.getUnderConstruction() == 2, "wait " + g.onSiteMonths(w));
        BuildCard.Figures onSite = BuildCard.of(g, w, null);
        check("...and still read the new plant's crew and two units on site",
                onSite.template() == w && onSite.posts(JobType.NO_DIPLOMA) == vehicleOpening(c, 3)[NO] - vehicleOpening(c, 2)[NO]
                        && onSite.onSite() == 2 && onSite.owned() == 1,
                "owned " + onSite.owned() + ", on site " + onSite.onSite());

        long owned = site.getQuantity();
        Game.BuildResult[] placed = new Game.BuildResult[1];
        silent(() -> placed[0] = g.buildStack(w, 1, true));
        check("placing one beside them, with no construction, keeps the stack on its catalogue template and the queue as it was",
                placed[0] == Game.BuildResult.SUCCESS && bm.getStack(w) == c.stack && c.stack.getBuilding() == w
                        && c.stack.getQuantity() == owned + 1 && c.stack.getUnderConstruction() == 2,
                placed[0] + ", owned " + c.stack.getQuantity() + ", on site " + c.stack.getUnderConstruction());

        section("8. what is on site: the actual new plants' posts, and the power ahead from their completion");
        long quotedTotal = bm.getJobsUnderConstruction();
        double quotedHands = bm.postsOnSite(w.getSector(), JobType.NO_DIPLOMA);
        boolean onlyThem = true;
        for (BuildingsStacks s : bm.getStacksUnderConstruction()) onlyThem &= s.getBuilding() == w;
        double latent = g.getSectors().realEstate().latentHeadShortfall();
        double latentWithoutSite = latentWith(g, 0), fleetLatent = latentWith(g, 2.0 * w.getTotalJobs());
        long[] hiredBefore = bm.getJobArrayBySector(w.getSector());
        for (int month = 0; month < 24 && site.getUnderConstruction() > 0; month++)
            silent(() -> g.fitWhatFinished(bm.advanceConstruction(1_000_000)));
        long[] hired = bm.getJobArrayBySector(w.getSector());
        for (int i = 0; i < hired.length; i++) hired[i] -= hiredBefore[i];
        long totalHired = Arrays.stream(hired).sum();
        check("the on-site crew and total jobs agree with actual hiring after both plants finish",
                site.getUnderConstruction() == 0 && site.getQuantity() == owned + 3
                        && quotedTotal == totalHired && quotedHands == hired[NO] && apart(quotedTotal, 2.0 * w.getTotalJobs()),
                "total " + quotedTotal + " against " + totalHired + ", ordinary posts " + quotedHands + " against " + hired[NO]);

        // ...and the homes the posts on site ask for (REV-QN1, C): the landlords count every post on site at 2.25 heads.
        double expectedLatent = latentWithoutSite + totalHired * 2.25 * (1 + BusinessInvestment.TARGET_HEADROOM);
        check("premise: only the two plants are on site, and the fleet's posts would give the landlords another head shortage",
                onlyThem && apart(expectedLatent, fleetLatent), "actual " + expectedLatent + ", fleet " + fleetLatent);
        check("the landlords' head shortage counts the actual new plants' posts on site, not the fleet's",
                near(latent, expectedLatent) && apart(latent, fleetLatent), latent + " against " + expectedLatent + " (fleet's " + fleetLatent + ")");
    }

    /** The order bar's words for this many unskilled posts (BuildScreen.refreshOrderBar(), jobPlural()). */
    static String unskilled(long posts) { return String.format("%,d workers without diplomas", posts); }

    /**
     * The landlords' head shortage with `coming` posts on site, from its parts (RealEstate.latentHeadShortfall()'s arithmetic,
     * no home on site): every post standing, the builders' laid-off crews included, and the coming ones, at 2.25 heads a post,
     * with the headroom over them (RN1-H, 0.9.157: a margin over demand), less the homes.
     */
    static double latentWith(Game g, double coming) {
        BuildingManager bm = g.getBuildingManager();
        double standing = bm.getPostsWithheld();
        for (long n : g.getJobs()) standing += n;
        return (standing + coming) * 2.25 * (1 + BusinessInvestment.TARGET_HEADROOM) - bm.getTotalHouseCapacity();
    }

    /** The power ahead of a queue on a stack: the readings at half the first completion, just before it, at it and past the last. */
    static double[] loadsAhead(Game g, BuildingsTemplate t, StringBuilder said, int[] done) {
        BuildingManager bm = g.getBuildingManager();
        int output = g.getBuildingOutputAtEveryPost();
        double firstDone = bm.siteUnitMonths(t, 1, output), secondDone = bm.siteUnitMonths(t, 2, output);
        double[] months = {firstDone / 2, Math.nextDown(firstDone), firstDone, Math.max(firstDone, secondDone) + 1};
        double[] loads = new double[months.length];
        for (int i = 0; i < months.length; i++) {
            done[i] = (bm.siteUnitMonths(t, 1, output) <= months[i] ? 1 : 0) + (bm.siteUnitMonths(t, 2, output) <= months[i] ? 1 : 0);
            loads[i] = WorksValue.pendingPowerLoad(g, months[i]);
            said.append(" [").append(months[i]).append(": ").append(loads[i]).append(" for ").append(done[i]).append("]");
        }
        return loads;
    }

    /* ---------------- 9 ---------------- */

    static Queued changedDraw() throws Exception {
        section("9. the power ahead: two queued Cement Plants without their rotary kiln draw the shaft kilns' power, from their completion");
        Game g = HistoricalLicenceCheck.town("QN1-kilns", true);
        allExcept(g, "");
        at(g, ResearchCatalog.knownFrom("E2"));
        HistoricalLicenceCheck.stand(g, "Construction Depot", 4);   // builders, so that the sites have a wait
        BuildingsTemplate kiln = HistoricalLicenceCheck.stand(g, "Cement Plant", 1);
        BuildingsStacks stack = g.getBuildingManager().getStack(kiln);
        silent(() -> g.simulateMonths(1));
        // Staff half the depot posts so the model's own output leaves room after repairs for site work.
        Sector builders = g.getSectors().construction();
        double[] fill = new double[JobType.values().length];
        Arrays.fill(fill, .5);
        builders.updateJobFillRate(fill);
        builders.updateWages(g.getEconomyManager().getWageRates(), builders.postsPerTier());
        HistoricalRecipeCheck.fitted(kiln, stack);
        priceForBothReaders(g, Good.MACHINERY, .01);
        run(g);
        Ran fleet = ranOf(g, kiln, false);
        priceOff(g, kiln, "rotary-kiln");
        run(g);
        Set<String> lacking = rejected(g, kiln);
        Ran actual = whereItRuns(g, kiln, () -> ranOf(g, kiln, false));
        check("fixture: the fleet is fitted and on its rotary kiln; a new plant rejects the kiln, and its shaft kilns draw other power than the fleet's",
                lacking.contains("rotary-kiln") && stack.getUnfitted("rotary-kiln") == 0 && kiln.getCategory() != BuildingType.ELECTRICITY
                        && fleet.electricity == kiln.getElectricityConsumption() && actual.electricity > 0 && apart(actual.electricity, fleet.electricity),
                "fleet " + fleet.electricity + " kW, actual new " + actual.electricity + " kW, rejected " + lacking);
        BuildingManager bm = g.getBuildingManager();
        out.printf("CONSTRUCTION districts=%d builders=%d repairs=%.6f site=%d%n", bm.getQuantity(Substations.ID),
                g.getConstructionOutputAtEveryPost(), g.getMaintenancePoints(), g.getBuildingOutputAtEveryPost());
        check("fixture: nothing on site and nothing pending", bm.getStacksUnderConstruction().isEmpty()
                && WorksValue.pendingPowerLoad(g, 1000) == 0 && g.getBuildingOutputAtEveryPost() > 0,
                "site output " + g.getBuildingOutputAtEveryPost() + ": builders " + g.getConstructionOutputAtEveryPost() + " (capacity "
                        + bm.getTotalConstructionCapacity() + ", fill " + g.getSectors().construction().getAverageFill() + ", roads "
                        + g.getRoadRatio() + ") less upkeep " + g.getMaintenancePoints());
        silent(() -> g.setCashForTest(Founding.WEALTHY_CASH * 100));
        Game.BuildResult[] queued = new Game.BuildResult[1];
        silent(() -> queued[0] = g.buildStack(kiln, 2, false));
        StringBuilder said = new StringBuilder();
        int[] done = new int[4];
        double[] loads = loadsAhead(g, kiln, said, done);
        check("fixture: two queued on the plant's own stack, the first finishing before the last",
                queued[0] == Game.BuildResult.SUCCESS && bm.getStack(kiln) == stack && stack.getBuilding() == kiln && stack.getUnderConstruction() == 2
                        && done[0] == 0 && done[1] == 0 && done[2] >= 1 && done[3] == 2, queued[0] + said.toString());
        boolean exact = true;
        for (int i = 0; i < loads.length; i++) exact &= loads[i] == done[i] * (double) actual.electricity;
        check("the power ahead adds the queued plants' own draw only from their completion: none before the first, one at it, both past the last",
                exact && loads[1] == 0 && loads[3] == 2.0 * actual.electricity, said.toString());
        check("...and not the fleet's draw", apart(loads[3], 2.0 * fleet.electricity) && apart(loads[2], done[2] * (double) fleet.electricity),
                "fleet's " + 2.0 * fleet.electricity + " for two");
        return new Queued(g, kiln);
    }

    /* ---------------- 13 ---------------- */

    /** Section 9's city after it: two Cement Plants queued on the plant's own stack, their new units' draw not the fleet's. */
    record Queued(Game g, BuildingsTemplate kiln) { }

    /** Every reading equal to the other to the bit (Double.doubleToLongBits). */
    static boolean sameBits(double[] a, double[] b) {
        if (a.length != b.length) return false;
        for (int i = 0; i < a.length; i++) if (Double.doubleToLongBits(a[i]) != Double.doubleToLongBits(b[i])) return false;
        return true;
    }

    static boolean sameBits(double a, double b) { return Double.doubleToLongBits(a) == Double.doubleToLongBits(b); }

    /** The power ahead at each horizon, read as the caller's scope (or none) has it. */
    static double[] loads(Game g, double[] horizons) {
        double[] out = new double[horizons.length];
        for (int i = 0; i < horizons.length; i++) out[i] = WorksValue.pendingPowerLoad(g, horizons[i]);
        return out;
    }

    /** Horizons from now to a month past the last unit on the kilns' site, by its own quotes: every completion inside them. */
    static double[] horizons(Game g, BuildingsTemplate kiln, int steps) {
        BuildingManager bm = g.getBuildingManager();
        double output = g.getBuildingOutputAtEveryPost(), last = 0;
        long on = bm.getStack(kiln).getUnderConstruction();
        for (long n = 1; n <= on; n++) last = Math.max(last, bm.siteUnitMonths(kiln, n, output));
        double[] out = new double[steps + 1];
        for (int i = 0; i <= steps; i++) out[i] = (last + 1) * (i + 1) / (steps + 1);
        return out;
    }

    static void heldForAPass(Queued q) throws Exception {
        section("13. held for one pass (AP1): inside WorksValue.hold() the power ahead is the bare figure to the bit; an order, a rush"
                + " and a priority on site are read afresh; one schedule is built with nothing changed; closed, nothing is held");
        Game g = q.g();
        BuildingsTemplate kiln = q.kiln();
        BuildingManager bm = g.getBuildingManager();
        String key = ConstructionControl.keyOf(kiln);
        double[] at = horizons(g, kiln, 24);
        double[] bare = loads(g, at);
        double far = at[at.length - 1] * 4;
        check("fixture: no scope open, two plants queued on the city's own site, and the power ahead some draw by the last horizon",
                WorksValue.open() == null && bm.getStack(kiln).getUnderConstruction() == 2 && bm.isCitySite(key) && bare[at.length - 1] > 0,
                "power ahead " + Arrays.toString(bare));

        // 1 and 4: to the bit, with one schedule built for the scope.
        long before = WorksValue.SCHEDULES.get();
        double[] inside, again;
        long built;
        boolean nested;
        try (WorksValue.Scope s = WorksValue.hold(g)) {
            inside = loads(g, at);
            try (WorksValue.Scope inner = WorksValue.hold(g)) { nested = inner == s; }
            again = loads(g, at);
            built = s.built;
            nested &= WorksValue.open() == s;
        }
        long schedules = WorksValue.SCHEDULES.get() - before;
        check("inside a scope the power ahead at each of " + at.length + " horizons is the bare figure to the bit, at the first and second reading",
                sameBits(inside, bare) && sameBits(again, bare), Arrays.toString(inside));
        check("one schedule is built for the scope's " + 2 * at.length + " readings with nothing changed on site, and a scope opened"
                + " inside it is the same one, open past the inner close", built == 1 && schedules == 1 && nested,
                built + " built in the scope, " + schedules + " counted");
        before = WorksValue.SCHEDULES.get();
        loads(g, at);
        long bareBuilt = WorksValue.SCHEDULES.get() - before;
        check("premise: outside a scope each reading builds its own schedule", bareBuilt == at.length, bareBuilt + " for " + at.length);

        // Another city, another thread, and another city's hold nested in g's: none of them reads g's held loads (REV-AP1).
        GameFiles.Result saved = RecipeCheck.save10(g, "AP1 second city");
        Game other = RecipeCheck.load10(g);
        BuildingsTemplate otherKiln = other.getBuildingManager().getTemplateByName(kiln.getName());
        Game.BuildResult[] otherOrder = new Game.BuildResult[1];
        silent(() -> other.setCashForTest(Founding.WEALTHY_CASH * 100));
        silent(() -> otherOrder[0] = other.buildStack(otherKiln, 1, false));
        double[] wide = Arrays.copyOf(at, at.length + 1);   // the 25 horizons and far, past every unit on both sites
        wide[at.length] = far;
        double[] gWide = loads(g, wide);
        double[] otherBare = loads(other, wide);
        check("premise: a second city, g saved and loaded, a third plant ordered there: its power ahead is its own, not g's",
                saved != null && saved.ok && other != g && otherOrder[0] == Game.BuildResult.SUCCESS
                        && other.getBuildingManager().getStack(otherKiln).getUnderConstruction() == 3 && !sameBits(otherBare, gWide),
                otherOrder[0] + ": " + Arrays.toString(otherBare));
        double[] otherInside, gAround;
        long otherBuilt, builtAround;
        try (WorksValue.Scope s = WorksValue.hold(g)) {
            loads(g, wide);
            long b0 = WorksValue.SCHEDULES.get();
            otherInside = loads(other, wide);
            otherBuilt = WorksValue.SCHEDULES.get() - b0;
            gAround = loads(g, wide);
            builtAround = s.built;
        }
        check("the second city read inside g's scope reads its own bare figure to the bit, built afresh at each reading, and g's scope"
                + " builds nothing more", sameBits(otherInside, otherBare) && otherBuilt == wide.length && sameBits(gAround, gWide)
                && builtAround == 1, otherBuilt + " built for the second city's " + wide.length + " readings, " + builtAround + " in g's scope");
        double bareFar = WorksValue.pendingPowerLoad(g, far);
        double[] onThread = new double[1];
        long threadBuilt, builtThread;
        try (WorksValue.Scope s = WorksValue.hold(g)) {
            WorksValue.pendingPowerLoad(g, far);
            long b0 = WorksValue.SCHEDULES.get();
            Thread reader = new Thread(() -> onThread[0] = WorksValue.pendingPowerLoad(g, far), "AP1 second thread");
            reader.start();
            reader.join();
            threadBuilt = WorksValue.SCHEDULES.get() - b0;
            builtThread = s.built;
        }
        check("g read on a second thread while g's scope is open on this one: the bare figure, from a schedule of its own"
                + " (SCHEDULES +1), and the scope builds nothing more", sameBits(onThread[0], bareFar) && threadBuilt == 1 && builtThread == 1,
                onThread[0] + " against " + bareFar + ", " + threadBuilt + " built on the thread, " + builtThread + " in the scope");
        double[] nestedOther, gNested;
        long nestedBuilt, builtNested;
        boolean sameScope, stillOpen;
        try (WorksValue.Scope s = WorksValue.hold(g)) {
            loads(g, wide);
            try (WorksValue.Scope o = WorksValue.hold(other)) {
                sameScope = o == s;
                long b0 = WorksValue.SCHEDULES.get();
                nestedOther = loads(other, wide);
                nestedBuilt = WorksValue.SCHEDULES.get() - b0;
            }
            stillOpen = WorksValue.open() == s;
            gNested = loads(g, wide);
            builtNested = s.built;
        }
        check("the second city's hold nested in g's is g's scope one deeper: the second city reads bare, built afresh at each"
                + " reading, and g's scope stays open and held past the inner close", sameScope && sameBits(nestedOther, otherBare)
                && nestedBuilt == wide.length && stillOpen && sameBits(gNested, gWide) && builtNested == 1 && WorksValue.open() == null,
                nestedBuilt + " built for the second city, " + builtNested + " in g's scope");

        // 2: an order inside the scope.
        silent(() -> g.setCashForTest(Founding.WEALTHY_CASH * 100));
        Game.BuildResult[] ordered = new Game.BuildResult[1];
        double heldBefore, afterOrder;
        long builtOrder;
        try (WorksValue.Scope s = WorksValue.hold(g)) {
            heldBefore = WorksValue.pendingPowerLoad(g, far);
            silent(() -> ordered[0] = g.buildStack(kiln, 1, false));
            afterOrder = WorksValue.pendingPowerLoad(g, far);
            builtOrder = s.built;
        }
        double bareAfter = WorksValue.pendingPowerLoad(g, far);
        check("premise: a third plant ordered moves the power ahead", ordered[0] == Game.BuildResult.SUCCESS
                && bm.getStack(kiln).getUnderConstruction() == 3 && apart(bareAfter, heldBefore), heldBefore + " -> " + bareAfter);
        check("an order inside a scope: the next reading is the bare one after the order, to the bit, from a schedule built anew",
                sameBits(afterOrder, bareAfter) && builtOrder == 2, afterOrder + " against " + bareAfter + ", " + builtOrder + " built");

        // 3: a rush, and then a priority, inside the scope.
        at = horizons(g, kiln, 48);
        double[] unrushed, rushedInside;
        long builtRush;
        try (WorksValue.Scope s = WorksValue.hold(g)) {
            unrushed = loads(g, at);
            g.rushSite(key, true);
            rushedInside = loads(g, at);
            builtRush = s.built;
        }
        double[] rushedBare = loads(g, at);
        check("premise: the city's site is rushed, and the rush moves the power ahead", bm.getControl().isRushed(key)
                && !sameBits(rushedBare, unrushed), Arrays.toString(unrushed) + " -> " + Arrays.toString(rushedBare));
        check("a rush inside a scope: the readings after it are the bare ones to the bit", sameBits(rushedInside, rushedBare)
                && builtRush == 2, builtRush + " built");
        g.rushSite(key, false);
        BuildingsTemplate depot = bm.getTemplateByName("Construction Depot");
        Game.BuildResult[] second = new Game.BuildResult[1];
        silent(() -> second[0] = g.buildStack(depot, 1, false));
        int kilnAt = bm.cityOrder().indexOf(key), depotAt = bm.cityOrder().indexOf(ConstructionControl.keyOf(depot));
        double[] unordered, orderedInside;
        long builtPriority;
        boolean moved;
        try (WorksValue.Scope s = WorksValue.hold(g)) {
            unordered = loads(g, at);
            moved = g.moveSite(key, kilnAt < depotAt ? 1 : -1);
            orderedInside = loads(g, at);
            builtPriority = s.built;
        }
        double[] orderedBare = loads(g, at);
        check("premise: a second city site, the kilns moved past it in the city's order, and the priority moves the power ahead",
                second[0] == Game.BuildResult.SUCCESS && moved && bm.getControl().isPrioritySet() && !sameBits(orderedBare, unordered),
                second[0] + ", kilns " + kilnAt + " depot " + depotAt + ": " + Arrays.toString(unordered) + " -> " + Arrays.toString(orderedBare));
        check("a priority inside a scope: the readings after it are the bare ones to the bit", sameBits(orderedInside, orderedBare)
                && builtPriority == 2, builtPriority + " built");

        // Two stamped inputs moved inside a scope, by no order: the kilns' progress, and the builders-first switch (REV-AP1).
        BuildingsStacks kilns = bm.getStack(kiln);
        double progress = kilns.getConstructionProgress();
        double[] unmoved, movedInside;
        long builtProgress;
        try (WorksValue.Scope s = WorksValue.hold(g)) {
            unmoved = loads(g, at);
            kilns.setConstructionProgress(progress + (kilns.pointsOnSite() - progress) / 2);
            movedInside = loads(g, at);
            builtProgress = s.built;
        }
        double[] movedBare = loads(g, at);
        check("premise: the kilns' work half done moves the power ahead", !sameBits(movedBare, unmoved),
                Arrays.toString(unmoved) + " -> " + Arrays.toString(movedBare));
        check("progress moved inside a scope: the readings after it are the bare ones to the bit, from a schedule built anew",
                sameBits(movedInside, movedBare) && builtProgress == 2, builtProgress + " built");
        kilns.setConstructionProgress(progress);
        double[] firstOn, offInside;
        long builtSwitch;
        try (WorksValue.Scope s = WorksValue.hold(g)) {
            firstOn = loads(g, at);
            bm.setBuildersFirstForTest(false);
            offInside = loads(g, at);
            builtSwitch = s.built;
        }
        double[] offBare = loads(g, at);
        bm.setBuildersFirstForTest(true);
        check("builders first turned off inside a scope: the readings after it are the bare ones to the bit, from a schedule"
                + " built anew", sameBits(offInside, offBare) && builtSwitch == 2 && sameBits(firstOn, loads(g, at)),
                builtSwitch + " built; " + Arrays.toString(firstOn) + " -> " + Arrays.toString(offBare));

        // 5: closed, nothing is held.
        double first = WorksValue.pendingPowerLoad(g, far);
        g.resetSiteOrder();
        silent(() -> g.buildStack(kiln, 1, false));
        double then = WorksValue.pendingPowerLoad(g, far), fresh;
        try (WorksValue.Scope s = WorksValue.hold(g)) { fresh = WorksValue.pendingPowerLoad(g, far); }
        check("closed, nothing is held: no scope open, and a reading after a fourth plant ordered reads it, as a scope opened then does",
                WorksValue.open() == null && bm.getStack(kiln).getUnderConstruction() == 4 && apart(then, first) && sameBits(then, fresh),
                first + " -> " + then);

        // relief()'s own reading of the held schedule and draws: a power plant's avoided loss on a rationed grid, to the bit
        // (EssentialWorksCheck's rationing: twice the production asked, the sectors on half their power), with builders enough
        // that the plants on site open inside the plant's life. Last, as it moves the grid and the crews.
        BuildAdvice.Measure power = BuildAdvice.Measure.of(BuildAdvice.Kind.POWER);
        BuildingsTemplate coal = bm.getTemplateByName("Coal Power Plant");
        HistoricalLicenceCheck.stand(g, "Construction Depot", 40);
        UtilitiesHandler u = g.getServicesManager().getUtilitiesHandler();
        u.setWattsConsumption(Math.max(u.getProduction(), then) * 2);
        for (Sector sector : g.getSectors().all()) sector.setEnergyRatio(.5);
        double avoidedBare = WorksValue.avoided(g, power, Map.of(), Map.of(coal, 1L), 0), avoidedHeld;
        long builtAvoided;
        try (WorksValue.Scope s = WorksValue.hold(g)) {
            avoidedHeld = WorksValue.avoided(g, power, Map.of(), Map.of(coal, 1L), 0);
            builtAvoided = s.built;
        }
        check("premise: on the rationed grid a Coal Power Plant prevents some output loss, with the plants on site drawing ahead",
                avoidedBare > 0 && WorksValue.pendingPowerLoad(g, BuildAdvice.LIFE_MONTHS) > 0,
                "avoided " + avoidedBare + ", production " + u.getProduction() + ", power ahead " + WorksValue.pendingPowerLoad(g, BuildAdvice.LIFE_MONTHS));
        check("...and its avoided loss read inside a scope, from the held schedule and draws, is the bare figure to the bit",
                sameBits(avoidedHeld, avoidedBare) && builtAvoided == 1, avoidedHeld + " against " + avoidedBare + ", " + builtAvoided + " built");
    }

    /* ---------------- 10 ---------------- */

    static void crewDemand() throws Exception {
        section("10. what posts on site ask of the city: two queued Shared Services Centres without their computer, their college places and their homes");
        Game g = HistoricalLicenceCheck.town("QN1-clerks", true);
        allExcept(g, "");
        at(g, Math.max(ResearchCatalog.knownFrom("B6"), ResearchCatalog.knownFrom("B1")));
        HistoricalLicenceCheck.stand(g, "Construction Depot", 4);
        BuildingsTemplate centre = HistoricalLicenceCheck.stand(g, "Shared Services Centre", 1);
        BuildingsStacks stack = g.getBuildingManager().getStack(centre);
        silent(() -> g.simulateMonths(1));
        HistoricalRecipeCheck.fitted(centre, stack);
        priceForBothReaders(g, Good.MACHINERY, .01);
        run(g);
        Ran fleet = ranOf(g, centre, false);
        priceOff(g, centre, "business-computer");
        run(g);
        Set<String> lacking = rejected(g, centre);
        Ran actual = whereItRuns(g, centre, () -> ranOf(g, centre, false));
        double fleetCollege = college(fleet), actualCollege = college(actual);
        check("fixture: the fleet is fitted; a new centre rejects the business computer and has more college posts than the fleet",
                lacking.contains("business-computer") && fleetCollege > 0 && actualCollege > fleetCollege && actual.total > fleet.total,
                "college posts: fleet " + fleetCollege + ", actual new " + actualCollege + "; rejected " + lacking);
        // Nobody college-qualified: every college post, standing or on site, is a place the colleges would fill (CityNeeds.hires()).
        PopulationManager people = g.getPopulationManager();
        double[] heads = people.workforceByBand().clone();
        heads[WageBand.COLLEGE.ordinal()] = 0;
        people.restoreSkilledHeads(heads);
        BuildingManager bm = g.getBuildingManager();
        double before = CityNeeds.hires(g, EducationType.COLLEGE, 1);
        check("fixture: nothing on site, nobody college-qualified, and the colleges' places are the standing college posts",
                bm.getStacksUnderConstruction().isEmpty() && people.workforceByBand()[WageBand.COLLEGE.ordinal()] == 0 && before > 0,
                "places " + before);
        silent(() -> g.setCashForTest(Founding.WEALTHY_CASH * 100));
        Game.BuildResult[] queued = new Game.BuildResult[1];
        silent(() -> queued[0] = g.buildStack(centre, 2, false));
        check("fixture: two queued on the centre's own stack", queued[0] == Game.BuildResult.SUCCESS && bm.getStack(centre) == stack
                && stack.getBuilding() == centre && stack.getUnderConstruction() == 2, queued[0] + ", on site " + stack.getUnderConstruction());
        double places = CityNeeds.hires(g, EducationType.COLLEGE, 1) - before;
        check("the colleges' places grow by the queued centres' own college posts, not the fleet's",
                near(places, 2 * actualCollege) && apart(places, 2 * fleetCollege), places + " against " + 2 * actualCollege + " (fleet's " + 2 * fleetCollege + ")");
        double latent = g.getSectors().realEstate().latentHeadShortfall();
        double expectedLatent = latentWith(g, 2.0 * actual.total), fleetLatent = latentWith(g, 2.0 * fleet.total);
        check("the landlords' head shortage counts the queued centres' own posts, not the fleet's",
                near(latent, expectedLatent) && apart(latent, fleetLatent), latent + " against " + expectedLatent + " (fleet's " + fleetLatent + ")");
    }

    /** A building's posts in the college band (COLLEGE_HEALTH, _BUSINESS, _ENGINEERING), the band a college teaches. */
    static double college(Ran r) {
        double n = 0;
        for (JobType j : JobType.values()) if (WageBand.of(j) == WageBand.COLLEGE) n += r.jobs[j.ordinal()];
        return n;
    }

    /* ---------------- 11 ---------------- */

    static void powerAhead() throws Exception {
        section("11. power ahead: a queued Coal Power Plant that rejects its turbine and its pulverised coal generates less");
        Game g = HistoricalLicenceCheck.town("QN1-power", true);
        allExcept(g, "");
        at(g, Math.max(ResearchCatalog.knownFrom("PE6"), ResearchCatalog.knownFrom("PE16")));
        BuildingsTemplate coal = HistoricalLicenceCheck.stand(g, "Coal Power Plant", 1);
        BuildingsStacks stack = g.getBuildingManager().getStack(coal);
        silent(() -> g.simulateMonths(1));
        HistoricalRecipeCheck.fitted(coal, stack);
        priceForBothReaders(g, Good.MACHINERY, .01);
        run(g);
        Ran fleet = ranOf(g, coal, false);
        priceOff(g, coal, "steam-turbine", "pulverised-coal");
        run(g);
        Set<String> lacking = rejected(g, coal);
        Ran actual = whereItRuns(g, coal, () -> ranOf(g, coal, false));
        check("fixture: the fleet generates more with its turbine and pulverised coal; the new crew has fewer diplomas at the same headcount and draw",
                lacking.equals(Set.of("steam-turbine", "pulverised-coal")) && fleet.production1 > actual.production1 && actual.production1 > 0
                        && fleet.total == actual.total && fleet.jobs[JobType.DIPLOMA.ordinal()] > actual.jobs[JobType.DIPLOMA.ordinal()]
                        && fleet.jobs[NO] < actual.jobs[NO] && fleet.electricity == actual.electricity && fleet.production1 == coal.getProduction1(),
                "fleet " + fleet.production1 + " kW, actual new " + actual.production1 + " kW, rejected " + lacking);
        BuildAdvice.Measure power = BuildAdvice.Measure.of(BuildAdvice.Kind.POWER);
        silent(() -> g.setCashForTest(Founding.WEALTHY_CASH * 100));
        Game.BuildResult[] queued = new Game.BuildResult[1];
        silent(() -> queued[0] = g.buildStack(coal, 1, false));
        Map<BuildingsTemplate, Long> site = BuildAdvice.onSite(g, power);
        check("fixture: one Coal Power Plant is queued and the power measure's on-site map holds it on the catalogue template",
                queued[0] == Game.BuildResult.SUCCESS && site.size() == 1 && site.get(coal) == 1L && site.keySet().iterator().next() == coal,
                queued[0] + ", " + site.size() + " on site");
        UtilitiesHandler u = g.getServicesManager().getUtilitiesHandler();
        double f0 = BuildAdvice.figure(g, power, Map.of());
        double f1 = BuildAdvice.figure(g, power, site);
        double base = u.getBaseProduction();
        // The measure is demand over supply (BuildAdvice.figure()): supply is the base plus what is added, times the pooled fill of
        // both utilities' posts with the added plant's posts at the city's fill; demand gains the added plant's own draw. The
        // expected figure takes the generation, the posts and the draw from the actual new plant, the rest from the city.
        double[] fill = g.getPopulationManager().getJobFillRate();
        BuildingManager bm = g.getBuildingManager();
        double jobs0 = 0;
        for (long n : bm.getJobArrayPerCategory(BuildingType.ELECTRICITY)) jobs0 += n;
        for (long n : bm.getJobArrayPerCategory(BuildingType.WATER)) jobs0 += n;
        double fill0 = u.getAverageUtilityFill(), posts = 0, filled = 0;
        for (JobType j : JobType.values()) {
            posts += actual.jobs[j.ordinal()];
            filled += actual.jobs[j.ordinal()] * fill[j.ordinal()];
        }
        // PW1, 2026-11-20: power is planned for the peak, the draw x the peak's factor over the FIRM supply; PW3: the year's peak hour
        // (PowerDispatch.PLAN_PEAK_HOUR), each plant at its own posts' fill (BuildAdvice.firmFill()). PW9 keeps the jobless founding
        // endowment fixed. A new plant adds its resolved generation at its own fill (coal's credit 1), and its draw counts at the peak.
        double[] today = BuildAdvice.supplyDemand(g, power, Map.of());
        double demand0 = today[1], own = posts > 0 ? filled / posts : 1;
        double firm = today[0];
        double expected = (demand0 + PowerDispatch.PLAN_PEAK_HOUR * actual.electricity) / (firm + actual.production1 * own);
        double fleetReading = (demand0 + PowerDispatch.PLAN_PEAK_HOUR * fleet.electricity) / (firm + fleet.production1 * own);
        check("fixture: the utilities have posts and a fill, and a base to supply from",
                jobs0 > 0 && fill0 > 0 && base > 0 && f0 > 0 && posts > 0, "jobs " + jobs0 + ", fill " + fill0 + ", new plant " + own + ", base " + base + ", figure " + f0);
        check("premise: the fleet's generation would read a different figure than the actual new plant's",
                apart(expected, fleetReading), "expected " + expected + ", fleet " + fleetReading);
        check("the power measure reads the actual new plant's generation (and its draw)",
                near(f1, expected) && apart(f1, fleetReading), f1 + " against " + expected + " (fleet's reading " + fleetReading + ")");

        stack.increaseQuantity(1);
        HistoricalRecipeCheck.fitted(coal, stack);
        stack.setUnfitted("steam-turbine", 1);
        run(g);
        Arrays.fill(fill, 1);
        int diploma = JobType.DIPLOMA.ordinal();
        fill[diploma] = .1;
        double exact = (97 + 23 * fill[diploma] + 16) / 136;
        double rounded = (96 + 24 * fill[diploma] + 16) / 136;
        check("fixture: two coal plants with one turbine missing hire 97 ordinary and 23 diploma staff",
                stack.getTotalJobs(JobType.NO_DIPLOMA) == 97 && stack.getTotalJobs(JobType.DIPLOMA) == 23
                        && apart(exact, rounded),
                stack.getTotalJobs(JobType.NO_DIPLOMA) + "/" + stack.getTotalJobs(JobType.DIPLOMA));
        double advised = BuildAdvice.staffing(coal, fill);
        double unfilled = BuildAdvice.unfilledPosts(coal, fill);
        check("Build advice weights staffing and vacancies by the standing plants' actual posts",
                near(advised, exact) && near(unfilled, 23 * .9 / 2),
                advised + " against " + exact + " (rounded " + rounded + "), vacancies " + unfilled);
        g.getServicesManager().updateJobFillRate(fill);
        silent(() -> g.getServicesManager().updateServices());
        double dispatched = u.getLatestRows().stream().filter(r -> r.name.equals(coal.getName())).mapToDouble(r -> r.kw).sum();
        check("merit dispatch offers the actual staffed coal capacity",
                near(dispatched, 2 * coal.getProduction1() * exact),
                dispatched + " against " + 2 * coal.getProduction1() * exact + " kW");

        demolitionPayroll(g, coal, stack);
    }

    static void demolitionPayroll(Game g, BuildingsTemplate coal, BuildingsStacks stack) throws ReflectiveOperationException {
        BuildingManager bm = g.getBuildingManager();
        PopulationManager people = g.getPopulationManager();
        double[] rates = people.getWagesPerType();
        int diploma = JobType.DIPLOMA.ordinal(), college = JobType.COLLEGE_ENGINEERING.ordinal();
        int science = JobType.UNIV_SCIENCE.ordinal();
        long[] posts = new long[rates.length];
        for (JobType job : JobType.values()) posts[job.ordinal()] = stack.getTotalJobs(job);
        people.updateJobs(posts);
        people.setStudying(null);
        people.setImprisoned(0);
        people.setOwners(0);
        Arrays.fill(people.getLicensedHeads(), 0);
        people.getLicensedHeads()[science] = posts[science];
        double upkeep = coal.getUpkeep();
        long[] diplomaHolders = {posts[diploma], 2, 0};
        String[] staffing = {"full", "partial", "vacant"};
        Game.DemolitionQuote[] quotes = new Game.DemolitionQuote[staffing.length];
        double[][] fills = new double[staffing.length][];
        double[] payrollBefore = new double[staffing.length];
        for (int i = 0; i < staffing.length; i++) {
            long ordinary = diplomaHolders[i] > 0 ? posts[NO] : 0;
            long engineers = diplomaHolders[i] > 0 ? posts[college] : 0;
            long scientists = diplomaHolders[i] > 0 ? posts[science] : 0;
            double[] heads = new double[WageBand.values().length];
            heads[WageBand.of(JobType.DIPLOMA).ordinal()] = diplomaHolders[i];
            heads[WageBand.of(JobType.COLLEGE_ENGINEERING).ordinal()] = engineers;
            heads[WageBand.of(JobType.UNIV_SCIENCE).ordinal()] = scientists;
            people.restoreSkilledHeads(heads);
            people.restoreWorkforce(ordinary + diplomaHolders[i] + engineers + scientists);
            double[] fill = people.getJobFillRate();
            fills[i] = fill;
            boolean expectedFill = switch (staffing[i]) {
                case "full" -> fill[NO] == 1 && fill[diploma] == 1 && fill[college] == 1 && fill[science] == 1;
                case "partial" -> fill[NO] == 1 && fill[diploma] > 0 && fill[diploma] < 1
                        && fill[college] > 0 && fill[college] < 1 && apart(fill[diploma], fill[college])
                        && fill[science] == 1;
                case "vacant" -> fill[NO] == 0 && fill[diploma] == 0 && fill[college] == 0 && fill[science] == 0;
                default -> throw new AssertionError(staffing[i]);
            };
            check("fixture: actual " + staffing[i] + " staffing of the four coal job types",
                    expectedFill, Arrays.toString(fill));
            quotes[i] = g.quoteDemolition(coal, 1);
            payrollBefore[i] = electricityPayroll(g, rates, fill);
            double payrollSaved = 57 * fill[NO] * rates[NO] + 3 * fill[diploma] * rates[diploma]
                    + 6 * fill[college] * rates[college] + 2 * fill[science] * rates[science];
            check("a one-plant demolition removes 68 posts and prices the older crew at " + staffing[i] + " fill",
                    quotes[i].posts() == 68 && near(quotes[i].runningCost(), upkeep + payrollSaved),
                    quotes[i].posts() + " posts, " + quotes[i].runningCost() + " against " + (upkeep + payrollSaved));
        }
        Game.DemolitionQuote both = g.quoteDemolition(coal, 2);
        Game.DemolitionQuote more = g.quoteDemolition(coal, 3);
        check("at zero fill, removing the whole fleet (or asking for more) saves only the standing plants' upkeep",
                both.posts() == 136 && more.posts() == 136 && near(both.runningCost(), 2 * upkeep)
                        && near(more.runningCost(), both.runningCost()) && more.buildings() == 3
                        && more.price().total > both.price().total,
                both.posts() + "/" + more.posts() + " posts, " + both.runningCost() + "/" + more.runningCost());
        check("quoting the plant's demolition leaves its fleet and fitting counts intact",
                stack.getQuantity() == 2 && stack.getUnfittedView().equals(Map.of("steam-turbine", 1L))
                        && stack.getTotalJobs(JobType.NO_DIPLOMA) == 97 && stack.getTotalJobs(JobType.DIPLOMA) == 23, "");

        check("the city can retire one of the two plants", bm.retire(coal, 1) == 1, "");
        check("after a plant closes, the standing per-building crew and hiring use the same snapshot before recipes run",
                near(coal.averageJobs(JobType.NO_DIPLOMA), stack.getTotalJobs(JobType.NO_DIPLOMA))
                        && near(coal.averageJobs(JobType.DIPLOMA), stack.getTotalJobs(JobType.DIPLOMA)),
                coal.averageJobs(JobType.NO_DIPLOMA) + "/" + stack.getTotalJobs(JobType.NO_DIPLOMA));
        silent(() -> g.getRecipes().apply(g));
        check("demolition takes the older plant first and the next recipe apply reads the fitted plant's crew",
                !stack.hasUnfitted() && stack.getTotalJobs(JobType.NO_DIPLOMA) == 40 && stack.getTotalJobs(JobType.DIPLOMA) == 20
                        && near(coal.averageJobs(JobType.NO_DIPLOMA), 40) && near(coal.averageJobs(JobType.DIPLOMA), 20),
                coal.averageJobs(JobType.NO_DIPLOMA) + "/" + coal.averageJobs(JobType.DIPLOMA));
        double payrollSingle = electricityPayroll(g, rates, fills[0]);
        for (int i = 0; i < staffing.length; i++) {
            double saved = payrollBefore[i] - electricityPayroll(g, rates, fills[i]);
            check("the quote's wage saving equals the actual electricity payroll decrease at " + staffing[i] + " fill",
                    near(quotes[i].runningCost() - upkeep, saved), (quotes[i].runningCost() - upkeep) + " against " + saved);
        }
        stack.increaseQuantity(1);
        stack.setUnfitted("steam-turbine", 1);
        silent(() -> g.getRecipes().apply(g));
        people.restoreWorkforce(Arrays.stream(posts).sum());
        people.inferBandShareFromJobs();
        Game.DemolitionQuote first = g.quoteDemolition(coal, 1);
        boolean[] ordered = new boolean[2];
        silent(() -> ordered[0] = g.demolish(coal, 1));
        Game.DemolitionQuote second = g.quoteDemolition(coal, 1);
        Game.DemolitionQuote over = g.quoteDemolition(coal, 2);
        check("after one order, only the remaining plant counts toward savings on an oversized request",
                over.posts() == 68 && near(over.runningCost(), second.runningCost()) && over.buildings() == 2
                        && over.price().total > second.price().total,
                over.posts() + " posts, " + over.runningCost() + " against " + second.runningCost());
        silent(() -> ordered[1] = g.demolish(coal, 1));
        Game.DemolitionQuote reserved = g.quoteDemolition(coal, 1);
        check("both orders reserve plants before the month starts, with no further crew or upkeep available to save",
                ordered[0] && ordered[1] && bm.getControl().closingOf(coal.getId()) == 2
                        && stack.getQuantity() == 2 && stack.getUnfittedView().equals(Map.of("steam-turbine", 1L))
                        && reserved.posts() == 0 && reserved.runningCost() == 0 && reserved.price().total > 0,
                reserved.posts() + " posts, " + reserved.runningCost());
        // Isolate the normal month-start retirements so hiring and the next month's wages stay out of the comparison.
        var close = Game.class.getDeclaredMethod("closeDemolished");
        close.setAccessible(true);
        close.invoke(g);
        silent(() -> g.getRecipes().apply(g));
        double payrollAfter = electricityPayroll(g, rates, fills[0]);
        check("the two ordered plants close and their quotes match the payroll of the older crew then the fitted crew",
                stack.getQuantity() == 0 && bm.getControl().closingOf(coal.getId()) == 0
                        && first.posts() == 68 && second.posts() == 68
                        && near(first.runningCost() - upkeep, payrollBefore[0] - payrollSingle)
                        && near(second.runningCost() - upkeep, payrollSingle - payrollAfter),
                (first.runningCost() - upkeep) + "/" + (second.runningCost() - upkeep)
                        + " against " + (payrollBefore[0] - payrollSingle) + "/" + (payrollSingle - payrollAfter));
        Game.DemolitionQuote empty = g.quoteDemolition(coal, 1);
        check("an empty stack quotes the request's price with no crew or upkeep saved, and zero is refused",
                empty.posts() == 0 && empty.runningCost() == 0 && empty.price().total > 0
                        && g.quoteDemolition(coal, 0) == null, empty.posts() + " posts, " + empty.runningCost());
    }

    /** The utilities' actual wage bill, holding the labour market fixed across the removal. */
    static double electricityPayroll(Game g, double[] wages, double[] fill) {
        ServicesManager services = g.getServicesManager();
        services.updateServiceWages(wages);
        services.updateJobFillRate(fill);
        silent(services::updateServices);
        return services.getUtilitiesHandler().getElectricityPayroll();
    }

    /* ---------------- 12 ---------------- */

    static void cardGoods() throws Exception {
        Game g = HistoricalLicenceCheck.town("QN1-goods", true);
        furnaceOrder(g);
        section("12. the card's goods: a furnace without its caster burns fuel oil, a camp without its chainsaw cuts less, and the card says so");
        allExcept(g, "");
        at(g, Math.max(ResearchCatalog.knownFrom("E9"), ResearchCatalog.knownFrom("PE26")));
        BuildingsTemplate furnace = HistoricalLicenceCheck.stand(g, "Electric Arc Furnace", 1);
        BuildingsTemplate camp = HistoricalLicenceCheck.stand(g, "Logging Camp", 1);
        BuildingManager bm = g.getBuildingManager();
        silent(() -> g.simulateMonths(1));
        HistoricalRecipeCheck.fitted(furnace, bm.getStack(furnace));
        HistoricalRecipeCheck.fitted(camp, bm.getStack(camp));
        priceForBothReaders(g, Good.MACHINERY, .01);
        run(g);
        Map<Good, Double> fleetUses = new java.util.EnumMap<>(furnace.goodsUsed()), fleetCut = new java.util.EnumMap<>(camp.goodsMade());
        priceOff(g, furnace, "continuous-caster");
        priceOff(g, camp, "chainsaw");
        run(g);
        Set<String> furnaceLacks = rejected(g, furnace), campLacks = rejected(g, camp);
        Map<Good, Double> actualUses = whereItRuns(g, furnace, () -> new java.util.EnumMap<>(furnace.goodsUsed()));
        Map<Good, Double> actualCut = whereItRuns(g, camp, () -> new java.util.EnumMap<>(camp.goodsMade()));
        check("fixture: both fleets are fitted; a new furnace rejects the continuous caster and burns fuel oil the fleet does not",
                furnaceLacks.contains("continuous-caster") && actualUses.getOrDefault(Good.FUEL_OIL, 0.0) > 0
                        && fleetUses.getOrDefault(Good.FUEL_OIL, 0.0) == 0 && furnace.uses(Good.FUEL_OIL) == 0,
                "fuel oil: actual new " + actualUses.get(Good.FUEL_OIL) + ", fleet " + fleetUses.get(Good.FUEL_OIL) + "; rejected " + furnaceLacks);
        boolean cutApart = false;
        for (Good c : actualCut.keySet()) cutApart |= apart(actualCut.get(c), fleetCut.getOrDefault(c, 0.0));
        check("fixture: a new camp rejects the chainsaw and cuts other figures than the fleet",
                campLacks.contains("chainsaw") && !actualCut.isEmpty() && cutApart, "actual new " + actualCut + ", fleet " + fleetCut);

        List<BuildCard.Outlet> outlets = BuildCard.outlets(g, camp);
        boolean asCut = !outlets.isEmpty(), notFleet = true;
        StringBuilder said = new StringBuilder();
        for (BuildCard.Outlet o : outlets) {
            asCut &= near(o.made(), actualCut.getOrDefault(o.good(), 0.0));
            notFleet &= apart(o.made(), fleetCut.getOrDefault(o.good(), 0.0));
            said.append(o.good()).append(' ').append(o.made()).append("; ");
        }
        check("the camp's card lists its outlets at the actual new camp's cut, not the fleet's",
                asCut && notFleet && outlets.size() == actualCut.values().stream().filter(v -> v > 0).count(), said + "actual " + actualCut);

        // What no fixture can show today (REV-QN1-2): the group heading's made words read only which goods are made, and the card's
        // stands() serves buildings on typed ground; no piece in the catalogue changes which goods a building makes, nor what one
        // on typed ground makes at all, so there a new unit and the fleet read alike. The tripwire: a piece that does fails this,
        // and must bring the card check those readers then need.
        List<String> kinds = new java.util.ArrayList<>(), typed = new java.util.ArrayList<>();
        for (BuildingsTemplate t : bm.getTemplates()) {
            BuildingsTemplate.Site site = t.site();
            boolean onTypes = site != null && site.resource() != null && site.resource().hasTypes();
            Map<Good, Double> top = t.getRecipes().stream().filter(Recipe::isDefault).findFirst().map(Recipe::makes).orElse(Map.of());
            for (RecipeChange rc : t.getRecipeChanges()) {
                if (rc.piece() == null) continue;
                for (Map.Entry<Good, Double> e : rc.makes().entrySet()) {
                    if (e.getValue() == 0) continue;
                    double base = top.getOrDefault(e.getKey(), 0.0);
                    if (base == 0 || base + e.getValue() <= 0) kinds.add(t.getName() + " without " + rc.piece() + ": " + e.getKey());
                    if (onTypes) typed.add(t.getName() + " without " + rc.piece() + ": " + e.getKey());
                }
            }
            if (t.recipePieceId() == null) continue;
            for (Recipe r : t.getRecipes()) {
                if (!r.makes().keySet().equals(top.keySet())) kinds.add(t.getName() + "'s " + r.getId() + " recipe");
                if (onTypes && !r.makes().equals(top)) typed.add(t.getName() + "'s " + r.getId() + " recipe");
            }
        }
        check("tripwire: no piece changes which goods a building makes, nor what a building on typed ground makes (the group heading's made words and stands() read alike for a new unit)",
                kinds.isEmpty() && typed.isEmpty(), "which goods: " + kinds + "; on typed ground: " + typed);

        String down = toolkit();
        if (down != null) {
            out.println("  (the furnace's card words are not read: the JavaFX toolkit cannot start here - " + down + ")");
            return;
        }
        KeptBench bench = KeptCheck.fx(() -> new KeptBench(g));
        BuildCard.Figures card = BuildCard.of(g, furnace, null);
        String words = KeptCheck.fx(() -> bench.buildHeroDetail(card));
        String fuel = BuildCard.goodWords(Good.FUEL_OIL);
        check("the furnace's card says it is made from the actual new furnace's inputs, fuel oil among them",
                card.kind() == BuildCard.Kind.MAKER && words != null && words.contains("Inputs · ") && words.substring(words.indexOf("Inputs · ")).contains(fuel),
                "\"" + words + "\"");

        // The heading of the furnace's group on its market page (BuildScreen.groupSubtitle()): what its cards are made from.
        BuildCard.Group found = null;
        for (BuildCard.Group group : BuildCard.groups(g, BuildAdvice.categoryOf(furnace).name(), null))
            for (BuildCard.Figures f : group.cards()) if (f.template() == furnace) found = group;
        final BuildCard.Group steel = found;
        boolean fleetBurnsOil = false;
        if (steel != null) for (BuildCard.Figures f : steel.cards()) fleetBurnsOil |= f.template().uses(Good.FUEL_OIL) > 0;
        String heading = steel == null ? null : KeptCheck.fx(() -> bench.buildGroupSubtitle(steel));
        String oil = Good.FUEL_OIL.label().toLowerCase();
        check("the furnace's group heading says its cards are made from fuel oil, which only the actual new furnaces burn",
                steel != null && !fleetBurnsOil && heading != null && heading.contains("Inputs · ") && heading.substring(heading.indexOf("Inputs · ")).contains(oil),
                "\"" + heading + "\"" + (fleetBurnsOil ? "; a fleet in the group burns it" : ""));

        // The camp's sentences (whatItDoes(t, unit), the stat cover's): what it makes a month, at the actual new camp's cut.
        BuildCard.Figures campCard = BuildCard.of(g, camp, null);
        List<String> does = KeptCheck.fx(() -> bench.buildWhatItDoes(campCard));
        boolean saysActual = true, saysFleet = false;
        StringBuilder makes = new StringBuilder();
        for (Map.Entry<Good, Double> e : actualCut.entrySet()) {
            String good = BuildCard.goodWords(e.getKey());
            String actualLine = "Monthly production · " + ham.citybuildersim.ui.Money.formatter.format(e.getValue()) + good;
            String fleetLine = "Monthly production · " + ham.citybuildersim.ui.Money.formatter.format(fleetCut.getOrDefault(e.getKey(), 0.0)) + good;
            saysActual &= does.stream().anyMatch(s -> s.startsWith(actualLine));
            saysFleet |= does.stream().anyMatch(s -> s.startsWith(fleetLine));
        }
        for (String s : does) if (s.startsWith("Monthly production · ")) makes.append('"').append(s).append("\" ");
        check("the camp's card says it makes the actual new camp's cut a month, not the fleet's",
                !actualCut.isEmpty() && saysActual && !saysFleet, makes + "actual " + actualCut + ", fleet " + fleetCut);
    }

    static void staffingSizes() throws Exception {
        section("the staffing gate and the shop planner keep a passing count past earlier refusals");
        Game direct = earlyShops("SCH1-staffing-sizes", 12, 0);
        Sector shops = direct.getSectors().retail();
        BuildingsTemplate store = direct.getBuildingManager().getTemplateByName("Convenience Store");
        Sector.Staffing three = shops.staffing(store, 3), five = shops.staffing(store, 5);
        check("three pre-PB2 stores miss the staffing cutoff and five meet it",
                near(three.share, 14.0 / 18) && !three.passes()
                        && near(five.share, 24.0 / 30) && five.passes(),
                three.share + " vs " + five.share);
        check("every requested size returns the largest order that itself passes",
                exhaustiveStaffing(shops, store, 48) && shops.staffableCount(store, 5) == 5,
                "the order of five returned " + shops.staffableCount(store, 5));
        long start = System.nanoTime();
        long large = shops.staffableCount(store, (long) Integer.MAX_VALUE);
        double elapsed = (System.nanoTime() - start) / 1e6;
        check("the largest planner request does not wrap the quantity or lose the window of five", large == 5,
                large + " in " + elapsed + " ms");
        out.printf("   %,d requested stores, %,d staffable in %.3f ms%n", Integer.MAX_VALUE, large, elapsed);

        Game town = earlyShops("SCH1-staffing-formats", 2, 5);
        var retail = town.getSectors().retail();
        store = town.getBuildingManager().getTemplateByName("Convenience Store");
        retail.setStoreSellPrice(2 * retail.getFoodPrice());
        retail.setWaterRatio(.07);
        BusinessInvestment plans = town.getBusinessInvestment();
        double forecast = retail.forecasts(plans, town, List.of(store))[0];
        int wanted = plans.orderSize(forecast * (1 + BusinessInvestment.TARGET_HEADROOM) - retail.plannedSupply(),
                store.getCoverage() * retail.getOperatingRate(), store);
        check("two stores have a shortage at the operating rate without a nameplate gap, and the forecast asks for at least six",
                wanted >= 6 && !retail.townGoesShort() && !retail.staffing(store, 1).passes() && retail.staffing(store, 5).passes(),
                wanted + " wanted, nameplate gap " + retail.basketsShort());
        BusinessInvestment.Decision order = AshbourneMendsCheck.planWithOnly(town, retail, store);
        check("the native shop planner chooses the order of five and checks smaller financing cuts",
                order.build && order.template == store && order.quantity == 5 && order.staffs(5) && !order.staffs(4)
                        && !order.staffs(1) && exhaustiveStaffing(retail, store, 24),
                order.quantity + " " + order.reason);

        // The shops' fill rule runs up to the town's gap. Give the same real stores a
        // large census, holding the workers available at the example's tight market.
        int belowClose = 1_000_000;
        double customers = 2.0 * belowClose * store.getCoverage();
        double scale = customers / town.getHouseholdBalance().groceriesNeeded();
        town.getHouseholdBalance().forEach(h -> h.households *= scale);
        long closes = ((Sector) retail).unitsAtTheFill(store);
        long mostAtFill = AshbourneMendsCheck.everyCount(retail, store, 256);
        start = System.nanoTime();
        long foundAtFill = retail.staffableCount(store, belowClose);
        elapsed = (System.nanoTime() - start) / 1e6;
        check("a million pre-close sizes find the same staffed quantity as the individual fill and draw gates",
                closes > belowClose && mostAtFill > 0 && foundAtFill == mostAtFill
                        && exhaustiveStaffing(retail, store, 48),
                foundAtFill + " vs " + mostAtFill + ", gap closes at " + closes);
        out.printf("   %,d pre-close sizes, %,d staffable in %.3f ms%n", belowClose, foundAtFill, elapsed);

        PopulationManager people = direct.getPopulationManager();
        people.getSkilledHeads()[WageBand.COLLEGE.ordinal()] = 0;
        start = System.nanoTime();
        long nobody = shops.staffableCount(direct.getBuildingManager().getTemplateByName("Convenience Store"), belowClose);
        elapsed = (System.nanoTime() - start) / 1e6;
        check("a genuinely unfillable diploma band vetoes the whole range", nobody == 0,
                nobody + " in " + elapsed + " ms");
        out.printf("   %,d sizes with no diploma source, %,d staffable in %.3f ms%n", belowClose, nobody, elapsed);

        BuildingsTemplate mixedStore = direct.getBuildingManager().getTemplateByName("Convenience Store");
        BuildingsStacks mixed = direct.getBuildingManager().getStack(mixedStore);
        allExcept(direct, "PB2");
        priceOff(direct, mixedStore, "barcode-scanner");
        mixed.setUnfitted("barcode-scanner", mixed.getQuantity() / 2);
        run(direct);
        shopWorkers(direct, mixed);
        long mixedExpected = AshbourneMendsCheck.everyCount(shops, mixedStore, 256);
        start = System.nanoTime();
        long mixedLarge = shops.staffableCount(mixedStore, (long) Integer.MAX_VALUE);
        elapsed = (System.nanoTime() - start) / 1e6;
        check("a mixed scanner fleet and an unfitted opening return the same answer through a long search",
                mixed.getUnfitted("barcode-scanner") == mixed.getQuantity() / 2
                        && !NewUnit.of(direct, mixedStore, 1).fitted().contains("barcode-scanner")
                        && mixedLarge == mixedExpected && exhaustiveStaffing(shops, mixedStore, 48),
                mixedLarge + " vs " + mixedExpected);
        out.printf("   %,d sizes on the half-fitted fleet, %,d staffable in %.3f ms%n", Integer.MAX_VALUE, mixedLarge, elapsed);

        forecourtStaffingBound();
    }

    private static void forecourtStaffingBound() {
        Game town = HungerCheck.found("SCH1-forecourt-spares", Founding.defaults());
        Sector retail = town.getSectors().retail();
        BuildingsTemplate station = town.getBuildingManager().getTemplateByName("Filling Station");
        int wanted = 4096 + 1;
        int ordinary = WageBand.NONE.ordinal(), diploma = WageBand.DIPLOMA.ordinal();
        PopulationManager people = town.getPopulationManager();
        people.setStudying(null);
        people.setImprisoned(0);
        people.setOwners(0);
        long[] posts = new long[JobType.values().length];
        posts[JobType.NO_DIPLOMA.ordinal()] = 3L * wanted;
        people.updateJobs(posts);
        Arrays.fill(people.getSkilledHeads(), 0);
        people.getSkilledHeads()[diploma] = 2L * wanted;
        people.restoreWorkforce(2L * wanted);
        for (WageBand band : WageBand.values()) town.getMigration().holdArrivals(band);

        Sector.Staffing exact = retail.staffing(station, wanted);
        long swept = AshbourneMendsCheck.everyCount(retail, station, 32);
        check("the forecourt has spare diploma workers for its diploma posts and none spare for its ordinary posts",
                exact.wanted()[ordinary] == 2L * wanted && exact.wanted()[diploma] == wanted
                        && exact.spare()[ordinary] <= 0 && exact.spare()[diploma] >= wanted
                        && Arrays.stream(exact.drawn()).sum() == 0 && exact.unfillable == null
                        && exact.share == 1.0 / 3 && !exact.passes() && swept == 0,
                Arrays.toString(exact.spare()) + " spare, share " + exact.share + ", small sweep " + swept);
        List<Sector.StaffingWork> searches = new ArrayList<>();
        town.watchOrders(new BusinessInvestment.OrderWatch() {
            @Override
            public void staffingSearched(Sector sector, BuildingsTemplate template, Sector.StaffingWork work) {
                if (sector == retail && template == station) searches.add(work);
            }
        });
        long found = retail.staffableCount(station, wanted);
        town.watchOrders(null);
        // After checking 4097, bisect [1, 4096]. Each right half above 32 splits
        // into spans with lo/hi >= 2/3 before the eight-count scans. At most hi
        // workers can fill at least 3*lo posts, so those spans miss the 80% gate.
        check("the forecourt search excludes the large no-pass spans and keeps the exact answer",
                found == swept && searches.size() == 1 && searches.get(0).candidates() <= 1 + 32
                        && searches.get(0).candidates() + searches.get(0).excludedQuantities() == wanted,
                found + " staffable, " + searches);
    }

    private static Game earlyShops(String label, int count, int months) throws Exception {
        HungerCheck.quiet = HistoricalRecipeCheck.quiet;
        Game game = HungerCheck.found(label, Founding.defaults().withUnfitted(true));
        game.getBusinessInvestment().holdSector(Sectors.RETAIL);
        if (months > 0) silent(() -> game.simulateMonths(months));
        at(game, ResearchCatalog.knownFrom("PB2") - 1);
        BuildingManager buildings = game.getBuildingManager();
        BuildingsTemplate store = buildings.getTemplateByName("Convenience Store");
        silent(() -> buildings.addStack(store, count, true));
        BuildingsStacks stack = buildings.getStack(store);
        stack.setUnfitted("barcode-scanner", count);
        run(game);
        shopWorkers(game, stack);
        return game;
    }

    private static void shopWorkers(Game game, BuildingsStacks stack) {
        PopulationManager people = game.getPopulationManager();
        people.setStudying(null);
        people.setImprisoned(0);
        people.setOwners(0);
        long[] jobs = new long[JobType.values().length];
        jobs[JobType.NO_DIPLOMA.ordinal()] = stack.getTotalJobs(JobType.NO_DIPLOMA);
        jobs[JobType.DIPLOMA.ordinal()] = stack.getTotalJobs(JobType.DIPLOMA);
        // One employed graduate keeps diploma postings eligible without adding any spare graduate.
        jobs[JobType.COLLEGE_BUSINESS.ordinal()] = 1;
        people.updateJobs(jobs);
        Arrays.fill(people.getSkilledHeads(), 0);
        people.getSkilledHeads()[WageBand.DIPLOMA.ordinal()] = jobs[JobType.DIPLOMA.ordinal()];
        people.getSkilledHeads()[WageBand.COLLEGE.ordinal()] = 1;
        people.restoreWorkforce(Arrays.stream(jobs).sum() + 24);
        for (WageBand band : WageBand.values()) game.getMigration().holdArrivals(band);
    }

    private static boolean exhaustiveStaffing(Sector sector, BuildingsTemplate template, int most) {
        long largest = 0;
        for (int count = 1; count <= most; count++) {
            if (sector.staffing(template, count).passes()) largest = count;
            if (sector.staffableCount(template, count) != largest) return false;
        }
        return true;
    }

    public static void main(String[] args) throws Exception {
        quietRun = Arrays.asList(args).contains("-q");
        // The fixture towns are the sibling harnesses': their model chatter goes to the same quiet stream.
        RecipeCheck.out = out; RecipeCheck.quiet = HistoricalRecipeCheck.quiet;
        FittingCheck.out = out; FittingCheck.quiet = HistoricalRecipeCheck.quiet;
        EquipmentCheck.out = out; EquipmentCheck.quiet = HistoricalRecipeCheck.quiet;
        Forms1900Check.out = out; Forms1900Check.quiet = HistoricalRecipeCheck.quiet;
        try {
            Game modern = standingEverywhere();
            Cars cars = robotTown("QN1-robot");
            rejectedRobot(cars);
            heldForInvestment(cars, modern);
            staffingBoundary(cars);
            staffingSizes();
            pulpChoice();
            bankClerks();
            matching(cars);
            identitiesAndSite();
            Queued kilns = changedDraw();
            crewDemand();
            powerAhead();
            cardGoods();
            heldForAPass(kilns);
            investmentPass(cars);
            plannerMargins(cars);   // This fixture limits the known templates to two plants.
        } catch (Throwable t) {
            // Once sections 7 and 12 have started the JavaFX toolkit, its thread holds the JVM open past a throw: say it, red, and go.
            out.println("FAIL: " + t);
            t.printStackTrace();
            System.exit(1);
        }
        out.println(fails == 0 ? "All NewUnitCheck assertions passed (" + checks + ")." : fails + " FAILED of " + checks);
        System.exit(fails == 0 ? 0 : 1);
    }
}
