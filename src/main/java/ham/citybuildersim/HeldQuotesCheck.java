package ham.citybuildersim;

import java.io.OutputStream;
import java.io.PrintStream;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * The quotes one reading of the advice holds are the bare ones, to the bit, and are let go at its end (AP10, 2026-12-01;
 * docs/queue/AP10-notes.md).
 *
 * WHY. The auto-builder was 40% of the month of Jerus's Ersia: each plan it weighed was priced on a bond quoted through
 * whole auctions of a few different faces, hundreds of times a month, each reading the bidders again. A reading of the
 * advice now reads them once (WorksValue, THE QUOTES HELD FOR ONE READING). A held figure is wrong the day something it
 * reads moves under it, so every way it could is caused here and the held figure compared with the bare one.
 *
 * WHAT THIS HAS TO PROVE:
 *
 *   1. ONE READING QUOTES EACH THING ONCE. In a reading of the advice that borrows, no auction is run twice for the same
 *      paper and the bidders are read once; the suggestion is the bare one's to the bit. Red on 0.9.239.
 *
 *   2. NOTHING OUTLIVES THE READING. With the quotes warm, each thing they read is changed (a bond sold, an order placed,
 *      a wind farm, depots, ground, the yard, a till, a family's savings, the bank's capital, the world's deposits, a stop, a month): the next
 *      reading's figures are the bare ones, and not the warm ones.
 *
 *   3. WHAT A QUOTE IS TOLD APART BY. Within one reading every kind of paper, term, face, line and cap, every count and
 *      building, is its own quote, the bare one; the bidders of a bank with no equity are read for each face; a proposal's
 *      own pricing, which reads a template as it stands, neither reads nor leaves a held order.
 *
 *   4. THE READING'S EDGES. It ends when its reading throws; a reading inside another of its city is the outer one's;
 *      another city's holds its own and gives the outer back; another thread and a bare reading hold nothing.
 *
 *   5. A PASS'S OWN ORDERS AND SALES. Cities on automatic building borrow and build more than once within a pass, month
 *      after month: every quote handed back held is compared with the bare one, and none differs.
 *
 *   6. A CAP THAT CANNOT BIND READS NO TABLE. A sale whose households' cap covers the face at the dearest the paper can
 *      cost is the sale that reads the table, to the bit, over every kind, face, line, cap and curve here; the bound is
 *      never under what the table holds; and both sides of it are met.
 *
 *   7. THE DEAREST READS ARE FOUND ONCE, AND TOLD APART (AP12). In one reading the works on site, the plants and their firm
 *      supply, the job fill rates, a building's bill, the gravel roads, the life's trend and the price of a point are each
 *      found once, and no two that differ share a place: a share, a template, a fitted unit, a pricing that reads templates
 *      as they stand. Each is the bare one, the sums written out here to the bit. A caller's copy is its own.
 *
 *   8. NONE OF THEM OUTLIVES ITS READING (AP12). With them warm, each thing they read is changed (a works ordered, rushed,
 *      moved, cancelled; a plant, its staffing, the works' power, the place; people leaving, studying, imprisoned, owning;
 *      the prices of power, water and materials, the wages, the builders' level, the sales tax, an upkeep; a gravel road;
 *      the population's record; a month): the next reading's are the bare ones. Inside a scope too.
 *
 *   9. ONE ROAD'S STREAMS (AP12). A mix's throughput read off the road's streams once is the blend of each stream's, to the
 *      bit, with riders on the buses and without, and whatever the mix holds.
 *
 * Every fixture CAUSES its condition; every figure is read off the model's own getters and constants.
 */
public final class HeldQuotesCheck {

    static final PrintStream out = System.out;
    static int fails;

    static void check(String words, boolean condition) {
        out.println((condition ? "  ok    " : "  FAIL  ") + words);
        if (!condition) fails++;
    }

    static void quietly(Runnable work) {
        PrintStream was = System.out;
        System.setOut(new PrintStream(OutputStream.nullOutputStream()));
        try { work.run(); } finally { System.setOut(was); }
    }

    /** A bond the figures here are read on: the face the cash asks, and the term. */
    static final int YEARS = Game.BUILD_BOND_YEARS;

    public static void main(String[] args) throws java.io.IOException {
        Path root = TempDirs.create("held-quotes");
        Game town = WorksFinanceCheck.founded(root, "town", WorksFinanceCheck.SERVED_WORKS);
        oneReading(root);
        nothingOutlives(town);
        toldApart(town);
        edges(root, town);
        passes(root);
        cannotBind(town);
        dearestReads(root);
        noneOutlives(root);
        streams(root);
        out.println(fails == 0 ? "\nHeldQuotesCheck: all ok" : "\nHeldQuotesCheck: " + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    /* ------------------------------------------------------------------ 1 */

    /** A city whose power falls short and whose cash is spent, on automatic building: the plan is all borrowed. */
    static Game shortOfPower(String name, boolean unfitted) {
        Game g = new Game(GameFiles.scratch(name), LongPlaytest.founding().withUnfitted(unfitted));
        quietly(() -> { g.run(); g.simulateMonths(24); });
        UtilitiesHandler u = g.getServicesManager().getUtilitiesHandler();
        u.setWattsConsumption(10 * u.getBaseProduction());
        g.setCashForTest(0);
        g.getAutoBuilder().setOn(true, null);
        return g;
    }

    static void oneReading(Path root) {
        out.println("--- 1. one reading quotes each thing once ---");
        Game g = shortOfPower("heldquotes-reading", false);
        BuildAdvice.Measure power = BuildAdvice.Measure.of(BuildAdvice.Kind.POWER);
        List<Auction.Ask> asks = new ArrayList<>();
        List<Auction.Bidders> bidders = new ArrayList<>();
        g.auctionProbeForTest = (b, r) -> { asks.add(r.ask()); bidders.add(b); };
        Supplier<BuildAdvice.Suggestion> reading = () -> BuildAdvice.suggestFor(g, null, power, 0,
                g.getLandManager().getOwnedSqFt(), g.getAutoBuilder().getSlack());
        BuildAdvice.Suggestion held = reading.get();
        int heldRun = asks.size();
        Set<Auction.Ask> different = new HashSet<>(asks);
        Set<Auction.Bidders> read = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
        read.addAll(bidders);
        asks.clear();
        bidders.clear();
        BuildAdvice.Suggestion bare = WorksValue.bareWhile(reading);
        int bareRun = asks.size();
        g.auctionProbeForTest = null;
        out.printf("   one reading: %d auctions run of %d different asks, the bidders read %d time(s); bare, %d auctions%n",
                heldRun, different.size(), read.size(), bareRun);
        check("fixture: the reading borrows, and bare it runs an auction more than once for the same paper", bareRun > different.size() && !different.isEmpty());
        check("a reading runs one auction for one paper", heldRun == different.size());
        check("...and reads the bidders once", read.size() == 1);
        check("the suggestion is the bare reading's, to the bit", held != null && same(held, bare));
    }

    /* ------------------------------------------------------------------ 2 */

    /** What a reading holds: the bidders, a bond for an amount of cash, an order, the builders' output and the variable share (its standing kW). */
    record Figures(Auction.Bidders bidders, DebtQuote bond, Game.BuildQuote order, int output, double variable) { }

    static Figures read(Game g) {
        BuildingsTemplate house = g.getBuildingManager().getTemplateByName("House");
        double cash = 20 * g.fundingLot("Term");
        return new Figures(g.auctionBidders(YEARS * 12, cash),
                g.quoteLongBondForCash(cash, YEARS, g.fundingLot("Term"), g.getAutoBuilder().getCap()), g.quoteBuild(house, 5),
                g.getBuildingOutputAtEveryPost(), BuildAdvice.variableShare(g, Map.of()));
    }

    /** Whether every second asking in a reading() was handed the first's. */
    static boolean handedBack = true;

    /** The figures of one reading, asked twice in it: the second time held. */
    static Figures reading(Game g) {
        return WorksValue.quotesHeldWhile(g, () -> {
            Figures first = read(g), again = read(g);
            handedBack &= again.order() == first.order() && again.bidders() == first.bidders() && same(first, again);
            return first;
        });
    }

    static void nothingOutlives(Game g) {
        out.println("\n--- 2. nothing outlives the reading ---");
        Map<String, Consumer<Game>> changes = new LinkedHashMap<>();
        changes.put("a bond sold, not yet settled", x -> x.handleLongBondForCash(50 * x.fundingLot("Term"), YEARS, x.fundingLot("Term")));
        changes.put("an order placed", x -> x.buildStack(x.getBuildingManager().getTemplateByName("House"), 40, false));
        changes.put("a wind farm stands", x -> x.buildStack(x.getBuildingManager().getTemplateByName("Wind Farm"), 1, true));
        changes.put("depots stand, which need repairs and give work", x -> x.buildStack(x.getBuildingManager().getTemplateByName("Construction Depot"), 3, true));
        changes.put("ground bought", x -> x.getLandManager().setOwnedSqFt(x.getLandManager().getOwnedSqFt() + 1_000_000L));
        changes.put("material come into the yard", x -> x.getBuildingManager().setConstructionMaterials(x.getBuildingManager().getConstructionMaterials() + 17));
        changes.put("a business with no loans fills its till", x -> {
            for (String key : Sectors.KEYS) {
                if (x.getEconomyManager().getBusinessDebtManager().getPrincipal(key) > 0) continue;
                x.getEconomyManager().setSectorCash(key, Math.max(0, x.getEconomyManager().getSectorCash(key)) + 1e6);
                break;
            }
        });
        changes.put("the families' savings doubled", x -> {
            for (Household c : x.getHouseholdBalance().cells()) c.savings = c.savings * 2 + 1000;
        });
        changes.put("the bank's capital raised", x -> x.getBank().setCash(x.getBank().getCash() + 1e9));
        changes.put("the world's deposits come in", x -> x.getCapitalFlows().setStockForTest(x.getCapitalFlows().getStock() + 12345));
        changes.put("a sudden stop", x -> x.getCapitalFlows().startStopForTest("the harness's"));
        changes.put("a month", x -> x.simulateMonths(1));
        boolean[] moved = new boolean[5];
        for (Map.Entry<String, Consumer<Game>> change : changes.entrySet()) {
            Figures warm = reading(g);
            check(change.getKey() + ": (warm, the quotes are the bare ones)", same(warm, read(g)));
            quietly(() -> change.getValue().accept(g));
            Figures held = reading(g), bare = read(g);
            check("...it moves one of them", !same(bare, warm));
            check("...and the next reading's are the bare ones, to the bit", same(held, bare));
            moved[0] |= !same(warm.bidders(), bare.bidders());
            moved[1] |= !same(warm.bond(), bare.bond());
            moved[2] |= !same(warm.order(), bare.order());
            moved[3] |= warm.output() != bare.output();
            moved[4] |= warm.variable() != bare.variable();
        }
        check("each of the five was moved by one of them: the bidders, the bond, the order, the builders' output, the variable share",
                moved[0] && moved[1] && moved[2] && moved[3] && moved[4]);
        check("in each reading the second asking was handed the first's", handedBack);
        check("no reading is open after it", WorksValue.readingOf(g) == null);
    }

    /* ------------------------------------------------------------------ 3 */

    static void toldApart(Game g) {
        out.println("\n--- 3. what a quote is told apart by ---");
        Auction.Cap[] caps = { Auction.Cap.DEFAULT, Auction.Cap.FILL, Auction.Cap.tail(.01) };
        double lot = g.fundingLot("Term");
        List<Supplier<Object>> quotes = new ArrayList<>();
        for (double face : new double[] { 10 * lot, 11 * lot }) {
            for (Auction.Cap cap : caps) {
                quotes.add(() -> g.quoteTBill(face, 6, lot, cap));
                quotes.add(() -> g.quoteTBill(face, 12, lot, cap));
                quotes.add(() -> g.quoteMediumBond(face, 5, lot, cap));
                quotes.add(() -> g.quoteLongBond(face, 10, lot, cap));
                quotes.add(() -> g.quoteLongBond(face, 30, lot, cap));
                quotes.add(() -> g.quoteLongBond(face, 30, lot, cap, true));
                quotes.add(() -> g.quoteFloatingNote(face, 5, lot, cap));
                quotes.add(() -> g.quoteLinkedBond(face, 5, lot, cap));
            }
        }
        for (BuildingsTemplate t : List.of(g.getBuildingManager().getTemplateByName("House"), g.getBuildingManager().getTemplateByName("Convenience Store")))
            for (long n : new long[] { 1, 2, 40 }) quotes.add(() -> g.quoteBuild(t, n));
        List<Object> bare = new ArrayList<>(), held = new ArrayList<>(), again = new ArrayList<>();
        for (Supplier<Object> q : quotes) bare.add(q.get());
        WorksValue.quotesHeldWhile(g, () -> {
            for (Supplier<Object> q : quotes) held.add(q.get());
            for (Supplier<Object> q : quotes) again.add(q.get());
            return null;
        });
        int wrong = 0, wrongAgain = 0;
        for (int i = 0; i < bare.size(); i++) {
            if (!same(bare.get(i), held.get(i))) wrong++;
            if (!same(bare.get(i), again.get(i))) wrongAgain++;
        }
        check(quotes.size() + " quotes of eight papers, two faces, three caps, two buildings and three counts in one reading are each the bare one", wrong == 0);
        check("...and the same asked again, held", wrongAgain == 0);

        // Each part of the key alone: a supplier that counts is asked once for each.
        int[] ran = { 0 };
        Supplier<Auction.Result> run = () -> { ran[0]++; return Auction.run(new Auction.Ask(Auction.Kind.BOND, 12, 0, 0, 0, 0), Auction.Bidders.none(), Auction.Cap.DEFAULT); };
        WorksValue.quotesHeldWhile(g, () -> {
            WorksValue.Reading r = WorksValue.readingOf(g);
            Auction.Kind bond = Auction.Kind.BOND;
            for (int twice = 0; twice < 2; twice++) {
                r.auction(bond, 360, 1000, Double.NaN, Auction.Cap.FILL, -1, run);
                r.auction(Auction.Kind.LINKED, 360, 1000, Double.NaN, Auction.Cap.FILL, -1, run);
                r.auction(bond, 359, 1000, Double.NaN, Auction.Cap.FILL, -1, run);
                r.auction(bond, 360, 1001, Double.NaN, Auction.Cap.FILL, -1, run);
                r.auction(bond, 360, 1000, .05, Auction.Cap.FILL, -1, run);
                r.auction(bond, 360, 1000, Double.NaN, Auction.Cap.DEFAULT, -1, run);
                r.auction(bond, 360, 1000, Double.NaN, Auction.Cap.FILL, 60, run);
            }
            return null;
        });
        check("an auction is told apart by its kind, months, face, line, cap and first call, and by nothing else", ran[0] == 7);
        int[] readBidders = { 0 };
        WorksValue.quotesHeldWhile(g, () -> {
            for (int twice = 0; twice < 2; twice++) {
                for (int months : new int[] { 12, 360 })
                    WorksValue.readingOf(g).bidders(months, 0, () -> { readBidders[0]++; return Auction.Bidders.none(); });
            }
            return null;
        });
        check("the bidders are told apart by the months", readBidders[0] == 2);
        check("a figure is told apart by what it is, and found once", WorksValue.quotesHeldWhile(g, () -> {
            WorksValue.Reading r = WorksValue.readingOf(g);
            return r.figure(WorksValue.Figure.OUTPUT_AT_EVERY_POST, () -> 1) == 1 && r.figure(WorksValue.Figure.STANDING_VARIABLE_KW, () -> 2) == 2
                    && r.figure(WorksValue.Figure.OUTPUT_AT_EVERY_POST, () -> 3) == 1 && r.figure(WorksValue.Figure.STANDING_VARIABLE_KW, () -> 4) == 2;
        }));
        check("fixture: the bank has equity, so the face is not in its room", g.getBank().equity() > 0);
        check("...and two faces' bidders in one reading are the one reading of them",
                WorksValue.quotesHeldWhile(g, () -> g.auctionBidders(360, 1000) == g.auctionBidders(360, 2000)));

        // A bank with no equity yet: its room is the face, so its bidders are the face's.
        Game young = new Game(GameFiles.scratch("heldquotes-young"), LongPlaytest.founding());
        quietly(young::run);
        check("fixture: before its capital arrives the bank has no equity and is not insolvent", young.getBank().equity() <= 0 && !young.getBank().isInsolvent());
        Auction.Bidders small = young.auctionBidders(360, 1000), large = young.auctionBidders(360, 2000);
        check("...so its room is the face", small.bankRoomFace() == 1000 && large.bankRoomFace() == 2000);
        check("...and in one reading the two faces' bidders are each the bare ones", WorksValue.quotesHeldWhile(young, () ->
                same(young.auctionBidders(360, 1000), small) && same(young.auctionBidders(360, 2000), large) && same(young.auctionBidders(360, 1000), small)));

        // A proposal's own pricing reads a template as it stands; the order's quote is fitted.
        Game unfitted = new Game(GameFiles.scratch("heldquotes-unfitted"), LongPlaytest.founding().withUnfitted(true));
        quietly(() -> { unfitted.run(); unfitted.simulateMonths(2); });
        BuildingsTemplate fitted = null;
        for (BuildingsTemplate t : unfitted.getBuildingManager().getTemplates()) {
            if (!same(unfitted.quoteBuild(t, 2), NewUnit.standingWhile(() -> unfitted.quoteBuild(t, 2)))) { fitted = t; break; }
        }
        check("fixture: a 1900 city's order of " + (fitted == null ? "nothing" : fitted.getName()) + " is quoted fitted, and as it stands inside a proposal's pricing", fitted != null);
        if (fitted != null) {
            BuildingsTemplate t = fitted;
            Game.BuildQuote order = unfitted.quoteBuild(t, 2), standing = NewUnit.standingWhile(() -> unfitted.quoteBuild(t, 2));
            check("...each is its own in one reading, whichever is asked first", WorksValue.quotesHeldWhile(unfitted, () ->
                    same(NewUnit.standingWhile(() -> unfitted.quoteBuild(t, 2)), standing) && same(unfitted.quoteBuild(t, 2), order)
                            && same(NewUnit.standingWhile(() -> unfitted.quoteBuild(t, 2)), standing)));
            Game.BuildQuote licence = licencePricing(() -> unfitted.quoteBuild(t, 2));
            check("...a licence's pricing too", WorksValue.quotesHeldWhile(unfitted, () ->
                    same(licencePricing(() -> unfitted.quoteBuild(t, 2)), licence) && same(unfitted.quoteBuild(t, 2), order)
                            && same(licencePricing(() -> unfitted.quoteBuild(t, 2)), licence)));
        }
    }

    /** Inside a licence's pricing on this thread (LicenceFees.pricing()), as its own fee reads. */
    static <T> T licencePricing(Supplier<T> reading) {
        try {
            Field f = LicenceFees.class.getDeclaredField("pricing");
            f.setAccessible(true);
            @SuppressWarnings("unchecked")
            ThreadLocal<Boolean> pricing = (ThreadLocal<Boolean>) f.get(null);
            pricing.set(true);
            try { return reading.get(); } finally { pricing.set(false); }
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    /* ------------------------------------------------------------------ 4 */

    static void edges(Path root, Game g) {
        out.println("\n--- 4. the reading's edges ---");
        check("outside a reading nothing is held", WorksValue.readingOf(g) == null && g.quoteBuild(g.getBuildingManager().getTemplateByName("House"), 1)
                != g.quoteBuild(g.getBuildingManager().getTemplateByName("House"), 1));
        try {
            WorksValue.quotesHeldWhile(g, () -> { throw new IllegalStateException("the harness's"); });
        } catch (IllegalStateException expected) { /* the harness's own */ }
        check("a reading that throws ends", WorksValue.readingOf(g) == null);
        Game other = new Game(GameFiles.scratch("heldquotes-other"), LongPlaytest.founding());
        quietly(() -> { other.run(); other.simulateMonths(2); });
        BuildingsTemplate house = g.getBuildingManager().getTemplateByName("House"), theirs = other.getBuildingManager().getTemplateByName("House");
        Game.BuildQuote bareTheirs = other.quoteBuild(theirs, 1);
        boolean[] seen = new boolean[7];
        WorksValue.quotesHeldWhile(g, () -> {
            WorksValue.Reading mine = WorksValue.readingOf(g);
            Game.BuildQuote first = g.quoteBuild(house, 1);
            seen[0] = WorksValue.quotesHeldWhile(g, () -> WorksValue.readingOf(g) == mine && g.quoteBuild(house, 1) == first);
            seen[1] = WorksValue.readingOf(other) == null && same(other.quoteBuild(theirs, 1), bareTheirs);
            seen[2] = WorksValue.quotesHeldWhile(other, () -> WorksValue.readingOf(g) == null && WorksValue.readingOf(other) != null
                    && other.quoteBuild(theirs, 1) == other.quoteBuild(theirs, 1) && same(other.quoteBuild(theirs, 1), bareTheirs));
            seen[3] = WorksValue.readingOf(g) == mine && g.quoteBuild(house, 1) == first;
            seen[4] = WorksValue.bareWhile(() -> WorksValue.readingOf(g) == null && g.quoteBuild(house, 1) != first) && g.quoteBuild(house, 1) == first;
            Thread t = new Thread(() -> seen[5] = WorksValue.readingOf(g) == null);
            t.start();
            try { t.join(); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            try {
                WorksValue.quotesHeldWhile(other, () -> { throw new IllegalStateException("the harness's"); });
            } catch (IllegalStateException expected) { /* the harness's own */ }
            seen[6] = WorksValue.readingOf(g) == mine;
            return null;
        });
        check("a reading inside another of its city is the outer one's, left open at its end", seen[0]);
        check("another city's quotes inside it are bare", seen[1]);
        check("...its own reading inside it holds its own", seen[2]);
        check("...and gives the outer one back, held", seen[3]);
        check("a bare reading inside it holds nothing, and the reading goes on after it", seen[4]);
        check("another thread holds nothing", seen[5]);
        check("another city's reading that throws gives the outer one back", seen[6]);
        check("and nothing is open at the end", WorksValue.readingOf(g) == null && WorksValue.readingOf(other) == null);
    }

    /* ------------------------------------------------------------------ 5 */

    /** Months the passes of section 5 are played. */
    static final int PASS_MONTHS = 24;

    /** A served town whose power, water and clinics are gone and whose cash is spent, on automatic building: a pass orders one after another, borrowing. */
    static Game shortOfWorks(Path root) {
        Game g = WorksFinanceCheck.founded(root, "works", WorksFinanceCheck.SERVED_WORKS);
        quietly(() -> {
            BuildingManager bm = g.getBuildingManager();
            for (String name : new String[] { "Coal Power Plant", "Water Treatment Plant", "Community Health Centre", "Home Care Service" }) {
                BuildingsTemplate t = bm.getTemplateByName(name);
                bm.retire(t, bm.getQuantity(t.getId()));
            }
            g.simulateMonths(1);
        });
        g.getAutoBuilder().setOn(true, null);
        return g;
    }

    static void passes(Path root) {
        out.println("\n--- 5. a pass's own orders and sales ---");
        Game[] cities = { shortOfWorks(root), shortOfPower("heldquotes-passes", false), shortOfPower("heldquotes-1900", true) };
        int orders = 0, bonds = 0, mixed = 0;
        WorksValue.QUOTES_READ.set(0);
        WorksValue.QUOTES_COMPARED.set(0);
        WorksValue.QUOTES_DIFFERED.set(0);
        WorksValue.sameForTest = HeldQuotesCheck::same;
        try {
            for (Game g : cities) {
                AutoBuilder ab = g.getAutoBuilder();
                for (int m = 0; m < PASS_MONTHS; m++) {
                    if (g != cities[0]) {
                        UtilitiesHandler u = g.getServicesManager().getUtilitiesHandler();
                        u.setWattsConsumption(1.5 * u.getBaseProduction());
                    }
                    g.setCashForTest(Math.min(g.getCash(), 0));
                    quietly(() -> ab.pass(g));
                    int placed = 0, sold = 0;
                    for (AutoBuilder.Step s : ab.steps()) {
                        if (s.outcome() == AutoBuilder.Outcome.ORDERED) placed++;
                        if (s.borrowed() > 0) sold++;
                    }
                    orders += placed;
                    bonds += sold;
                    if (placed > 1 && sold > 1) mixed++;
                    quietly(() -> g.simulateMonths(1));
                }
                check("no reading is open after the passes", WorksValue.readingOf(g) == null);
            }
        } finally {
            WorksValue.sameForTest = null;
        }
        long read = WorksValue.QUOTES_READ.get(), compared = WorksValue.QUOTES_COMPARED.get(), differed = WorksValue.QUOTES_DIFFERED.get();
        out.printf("   three cities, one unfitted, of %d months: %d orders, %d of them borrowed for, %d passes with two or more of each; %d quotes read in readings, %d handed back held and compared with the bare one, %d differed%n",
                PASS_MONTHS, orders, bonds, mixed, read, compared, differed);
        check("the passes ordered and borrowed, some of them more than once", orders > 0 && bonds > 0 && mixed > 0);
        check("quotes were handed back held, more of them than were read", compared > read && read > 0);
        check("...and not one differed from the bare one, to the bit", differed == 0);
    }

    /* ------------------------------------------------------------------ 6 */

    static void cannotBind(Game g) {
        out.println("\n--- 6. a cap that cannot bind reads no table ---");
        List<YieldCurve> curves = new ArrayList<>();
        curves.add(g.getDebtManager().quoteCurve(0));
        curves.add(g.getDebtManager().quoteCurve(100 * g.fundingLot("Term")));
        curves.add(YieldCurve.of(YieldCurve.flatPath(.03), 0, 1.0, m -> m <= 12 ? 0 : Math.min(.04, .0008 * (m - 12) / 12.0)));
        curves.add(YieldCurve.of(YieldCurve.flatPath(.06), 0, 1.0, m -> -Math.min(.03, .001 * m / 12.0)));
        int sales = 0, differ = 0, under = 0, dear = 0, binds = 0;
        long unreadBefore = Auction.Dearest.UNREAD.sum();
        double face = 1_000_000;
        for (YieldCurve curve : curves) {
            Auction.Pricer known = curve.pricer(), unknown = curve::pvAtSpread;
            for (int months : new int[] { 1, 6, 12, 60, 119, 360 }) {
                for (Auction.Kind kind : new Auction.Kind[] { Auction.Kind.BILL, Auction.Kind.BOND }) {
                    if (kind == Auction.Kind.BILL && months > 12) continue;
                    double fair = DebtManager.fairYieldOn(curve, kind, months);
                    double least = Double.POSITIVE_INFINITY;
                    for (int m = 1; m <= months; m++) least = Math.min(least, curve.zero(m));
                    check0("the least rate of " + months + " months is the least of their zero rates", known.leastRate(months) == least);
                    double[] lines = kind == Auction.Kind.BILL ? new double[] { 0 }
                            : new double[] { Double.NaN, fair, fair + .01, fair + .04, Math.max(0, fair - .02) };
                    for (double line : lines) {
                        Auction.Ask a = new Auction.Ask(kind, months, face, fair, line, 250, known), table = new Auction.Ask(kind, months, face, fair, line, 250, unknown);
                        double bound = Auction.Dearest.dearestBound(a);
                        check0("a pricer that cannot say its least rate is always read", Auction.Dearest.dearestBound(table) == Double.POSITIVE_INFINITY);
                        for (Auction.Cap cap : new Auction.Cap[] { Auction.Cap.DEFAULT, Auction.Cap.FILL, Auction.Cap.tail(.002) }) {
                            for (int k = 0; k <= 36; k++) {
                                // The households' share of their spare from four fifths of the face to over twice it, finest round it and the bound.
                                double money = k < 24 ? face * (.8 + .05 * k) : face * bound * (1 + (k - 30) * 1e-6);
                                Auction.Bidders b = new Auction.Bidders(0, 0, 0, money / Auction.MAX_SPARE_IN_ONE_ISSUE, 0, 0, 0, false, 0, face * .02, .001);
                                double ceiling = Auction.ceilingOf(cap, a, b);
                                Auction.Result quick = Auction.run(a, b, cap), whole = Auction.run(table, b, cap);
                                sales++;
                                if (!same(quick, whole)) differ++;
                                double most = Auction.dearestPerFaceAt(a.fair(), table, ceiling);
                                if (bound < most) under++;
                                if (most > 1) dear++;
                                if (money / most < face && money >= face) binds++;
                            }
                        }
                    }
                }
            }
        }
        long unread = Auction.Dearest.UNREAD.sum() - unreadBefore;
        out.printf("   %d sales: %d whose table was never read, %d of paper dearer than its face, %d where a cap in money binds that one in face would not%n",
                sales, unread, dear, binds);
        check("every sale is the one that reads the table, to the bit", differ == 0);
        check("the bound is never under the dearest the table holds", under == 0);
        check("both sides are met: sales that read no table, and sales that do", unread > sales / 10 && unread < sales * 9L / 10);
        check("...and paper over its face whose cap binds in money alone", dear > 0 && binds > 0);
        check("paper no closed sum bounds is always read: amortizing, floating, linked, a call's, a schedule's, a rate at nothing", always(curves.get(0)));
        check("the least rates were each the least", leastWrong == 0);
        long before = Auction.Dearest.UNREAD.sum();
        g.quoteLongBond(10 * g.fundingLot("Term"), YEARS, g.fundingLot("Term"), Auction.Cap.FILL);
        check("a city's own quote carries its curve's least rate: with savings enough its sale reads no table", Auction.Dearest.UNREAD.sum() > before);
    }

    static int leastWrong;

    /** A check made many times: printed only when it fails. */
    static void check0(String words, boolean condition) {
        if (!condition) leastWrong++;
        if (!condition) check(words, false);
    }

    static boolean always(YieldCurve curve) {
        double infinite = Double.POSITIVE_INFINITY;
        Auction.Pricer p = curve.pricer();
        boolean all = true;
        for (Auction.Kind k : new Auction.Kind[] { Auction.Kind.AMORTIZING, Auction.Kind.FLOATING, Auction.Kind.LINKED })
            all &= Auction.Dearest.dearestBound(new Auction.Ask(k, 120, 1000, .05, Double.NaN, 0, p)) == infinite;
        all &= Auction.Dearest.dearestBound(new Auction.Ask(Auction.Kind.BOND, 120, 1000, .05, Double.NaN, 0)) == infinite;
        all &= Auction.Dearest.dearestBound(new Auction.Ask(Auction.Kind.BOND, 120, 1000, .05, Double.NaN, 0, (f, t) -> CallTree.price(curve, t, .1, f, 60, CallTree.CALL_PRICE))) == infinite;
        all &= Auction.Dearest.dearestBound(new Auction.Ask(Auction.Kind.BOND, 120, 1000, .05, Double.NaN, 0, p, .05, c -> Auction.bulletPer100(c, 120))) == infinite;
        for (double least : new double[] { 0, -.01, Double.NaN })
            all &= Auction.Dearest.dearestBound(new Auction.Ask(Auction.Kind.BOND, 120, 1000, .05, Double.NaN, 0, new Auction.Pricer() {
                @Override public double per100(double[] flows, double tail) { return 100; }
                @Override public double leastRate(int months) { return least; }
            })) == infinite;
        return all;
    }

    /* ------------------------------------------------------------------ 7 */

    /** What the advice asks over and over (AP12): what a measure has and needs, the site's draws, what buildings cost to run, the life's trend, a point's price. */
    record Reads(double[] fill, double[] power, double[] windy, double[] grid, double[] pending, double[] bill, double paved, double trend, double point) { }

    static final BuildAdvice.Ahead IN_A_YEAR = new BuildAdvice.Ahead(12, 1, 0);
    static final double[] PENDING_MONTHS = java.util.stream.IntStream.rangeClosed(1, 120).asDoubleStream().toArray();

    static BuildingsTemplate of(Game g, String name) { return g.getBuildingManager().getTemplateByName(name); }

    static Reads reads(Game g) {
        BuildAdvice.Measure power = BuildAdvice.Measure.of(BuildAdvice.Kind.POWER), grid = BuildAdvice.Measure.of(BuildAdvice.Kind.GRID);
        double[] pending = new double[PENDING_MONTHS.length];
        for (int i = 0; i < pending.length; i++) pending[i] = WorksValue.pendingPowerLoad(g, PENDING_MONTHS[i]);
        return new Reads(g.getPopulationManager().getJobFillRate(), BuildAdvice.supplyDemand(g, power, Map.of(), IN_A_YEAR),
                BuildAdvice.supplyDemand(g, power, Map.of(of(g, "Wind Farm"), 2L), IN_A_YEAR), BuildAdvice.supplyDemand(g, grid, Map.of(of(g, "House"), 4L), IN_A_YEAR),
                pending, new double[] { BuildAdvice.rawRunningCostAt(g, NewUnit.standing(of(g, "Coal Power Plant")), 1), BuildAdvice.rawRunningCostAt(g, NewUnit.standing(of(g, "Police Station")), 1) },
                BuildAdvice.runningChange(g, Map.of(), Map.of(of(g, "Paved Road"), 3L), IN_A_YEAR),
                BuildAdvice.lifeTrend(g, 120), g.getBuildingManager().basePricePerPoint());
    }

    /** A served town with plants of every credit, gravel and paved roads and a record: what the dearest reads walk. */
    static Game readsTown(Path root, String name) {
        Game g = WorksFinanceCheck.founded(root, name, WorksFinanceCheck.SERVED_WORKS);
        g.setCashForTest(1e14);
        quietly(() -> {
            g.getLandManager().setOwnedSqFt(g.getLandManager().getAllocatedSqFt() + 1_000 * LandManager.SQ_FT_PER_KM2);
            g.buildStack(of(g, "Wind Farm"), 2, true);
            g.getBuildingManager().addStack(of(g, "Solar Farm"), 2, true);   // not yet known in 1900: stood, as a founding's works are
            g.buildStack(of(g, "Gravel Road"), 3, true);
            g.simulateMonths(1);
        });
        busy(g, 1);
        // Enough drawn that the variable plants are a share of it, where their credit falls with it.
        g.getServicesManager().getUtilitiesHandler().setWattsConsumption(400_000);
        HistorySave h = g.getHistorySave();
        h.getPopulation().clear();
        h.getMonth().clear();
        for (int m = 0; m <= 24; m++) {
            h.getPopulation().add(g.getPopulationManager().getPopulation() - 40L * (24 - m));
            h.getMonth().add(g.getMonth() - 24 + m);
        }
        return g;
    }

    /** The streets as full as this of their capacity, all commuters: past half (GRAVEL_QUIET_VEHICLES_A_DAY) the traffic wears the gravel. */
    static void busy(Game g, double full) {
        InfrastructureManager roads = g.getInfrastructureManager();
        roads.setBreakdown(new double[] { full * roads.getStreetCapacity() });
        roads.setLoad(full * roads.getStreetCapacity());
    }

    /** The reads found by one asking, then by the same asking again, of one reading. */
    static long[] found(Game g, Supplier<?> asking) {
        return WorksValue.quotesHeldWhile(g, () -> {
            long before = WorksValue.QUOTES_READ.get();
            asking.get();
            long first = WorksValue.QUOTES_READ.get() - before;
            asking.get();
            return new long[] { first, WorksValue.QUOTES_READ.get() - before - first };
        });
    }

    /** One asking, and the things of a reading it finds. */
    record Asked(String what, Supplier<?> asking, int finds) { }

    static void dearestReads(Path root) {
        out.println("\n--- 7. the dearest reads are found once, and told apart ---");
        Game g = readsTown(root, "reads-once");
        quietly(() -> g.buildStack(of(g, "Convenience Store"), 6, false));
        BuildAdvice.Measure power = BuildAdvice.Measure.of(BuildAdvice.Kind.POWER);
        BuildingsTemplate coal = of(g, "Coal Power Plant"), wind = of(g, "Wind Farm"), solar = of(g, "Solar Farm"), house = of(g, "House"), paved = of(g, "Paved Road"), gravel = of(g, "Gravel Road");
        check("fixture: plants of three credits, gravel roads, works on site, a record that grows", g.getBuildingManager().getQuantity(gravel.getId()) > 0 && g.getBuildingManager().getQuantity(solar.getId()) > 0
                && BuildAdvice.credit(g, wind, .1) < 1 && BuildAdvice.credit(g, solar, .1) != BuildAdvice.credit(g, wind, .1) && BuildAdvice.lifeTrend(g, 120) > 1 && WorksValue.pendingPowerLoad(g, 120) > 0);
        List<Asked> asked = List.of(
                new Asked("the job fill rates", () -> g.getPopulationManager().getJobFillRate(), 1),
                new Asked("the life's trend", () -> BuildAdvice.lifeTrend(g, 120), 1),
                new Asked("the price of a point", () -> g.getBuildingManager().basePricePerPoint(), 1),
                new Asked("one building's bill (its own, the fill rates)", () -> BuildAdvice.rawRunningCostAt(g, NewUnit.standing(coal), 1), 2),
                new Asked("what power has and needs (the fill rates, the builders' output, the site, the variable plants, the standing ones, their firm supply)",
                        () -> BuildAdvice.supplyDemand(g, power, Map.of(), IN_A_YEAR), 6),
                new Asked("...at two shares of the variable plants (the firm supply at each)",
                        () -> { BuildAdvice.supplyDemand(g, power, Map.of(), IN_A_YEAR); return BuildAdvice.supplyDemand(g, power, Map.of(wind, 2L), IN_A_YEAR); }, 7),
                new Asked("a road's bill (the fill rates, the gravel roads, the paved road's and the gravel's own)",
                        () -> BuildAdvice.runningChange(g, Map.of(), Map.of(paved, 3L), IN_A_YEAR), 4));
        for (Asked a : asked) {
            long[] n = found(g, a.asking());
            check(a.what() + ": " + a.finds() + " found in a reading, none asked again (" + n[0] + ", then " + n[1] + ")", n[0] == a.finds() && n[1] == 0);
            check("...and bare, nothing is held", WorksValue.bareWhile(() -> found(g, a.asking())[0]) == 0);
        }
        long schedules = WorksValue.SCHEDULES.get();
        WorksValue.quotesHeldWhile(g, () -> {
            for (double m : PENDING_MONTHS) WorksValue.pendingPowerLoad(g, m);
            return null;
        });
        check("the site's schedule is built once for " + PENDING_MONTHS.length + " months asked of it", WorksValue.SCHEDULES.get() - schedules == 1);
        try (WorksValue.Scope scope = WorksValue.hold(g)) {
            WorksValue.pendingPowerLoad(g, 12);
            long built = scope.built, built0 = WorksValue.SCHEDULES.get();
            WorksValue.quotesHeldWhile(g, () -> WorksValue.pendingPowerLoad(g, 12) + WorksValue.pendingPowerLoad(g, 6));
            check("inside a scope whose loads stand, a reading builds none", scope.built == built && WorksValue.SCHEDULES.get() == built0);
        }

        // Told apart, each the bare one, in one reading and again in it, whichever comes first.
        List<Supplier<Object>> things = new ArrayList<>();
        for (Map<BuildingsTemplate, Long> added : List.<Map<BuildingsTemplate, Long>>of(Map.of(), Map.of(wind, 1L), Map.of(wind, 2L), Map.of(solar, 2L), Map.of(wind, 6L, coal, 1L), Map.of(coal, 1L, house, 3L)))
            for (BuildAdvice.Ahead at : new BuildAdvice.Ahead[] { BuildAdvice.NOW, IN_A_YEAR, new BuildAdvice.Ahead(6, 1.2, .1) })
                things.add(() -> BuildAdvice.supplyDemand(g, power, added, at));
        for (BuildingsTemplate t : new BuildingsTemplate[] { coal, house, paved, gravel, of(g, "Convenience Store"), of(g, "Police Station"), wind }) {
            things.add(() -> BuildAdvice.rawRunningCostAt(g, NewUnit.standing(t), .5));
            things.add(() -> BuildAdvice.rawRunningCostAt(g, NewUnit.standing(t), 1.5));
            things.add(() -> BuildAdvice.runningChange(g, Map.of(), Map.of(t, 2L), IN_A_YEAR));
            things.add(() -> BuildAdvice.runningChange(g, Map.of(t, 1L), Map.of(t, 3L), IN_A_YEAR));
        }
        for (double m : new double[] { 1, 12, 120, 480 }) things.add(() -> BuildAdvice.lifeTrend(g, m));
        things.add(() -> g.getBuildingManager().basePricePerPoint());
        things.add(() -> g.getPopulationManager().getJobFillRate());
        for (double m : new double[] { 1, 6, 12, 60, 120 }) things.add(() -> WorksValue.pendingPowerLoad(g, m));
        List<Object> bare = new ArrayList<>();
        Set<String> distinct = new HashSet<>();
        for (Supplier<Object> t : things) {
            Object b = t.get();
            bare.add(b);
            distinct.add(b instanceof double[] d ? java.util.Arrays.toString(d) : b.toString());
        }
        int[] wrong = new int[2];
        for (int order = 0; order < 2; order++) {
            boolean backwards = order == 1;
            WorksValue.quotesHeldWhile(g, () -> {
                for (int twice = 0; twice < 2; twice++)
                    for (int i = 0; i < things.size(); i++) {
                        int j = backwards ? things.size() - 1 - i : i;
                        if (!same(things.get(j).get(), bare.get(j))) wrong[backwards ? 1 : 0]++;
                    }
                return null;
            });
        }
        check(things.size() + " reads in one reading, asked twice, are each the bare one (" + distinct.size() + " different)", wrong[0] == 0 && distinct.size() > things.size() / 2);
        check("...asked in the other order too", wrong[1] == 0);

        // The sums themselves, written out.
        check("the firm supply is the works' power and each standing plant's output at its credit and its posts' fill", firmWrittenOut(g, Map.of()) && firmWrittenOut(g, Map.of(wind, 2L, coal, 1L)));
        check("...and held", WorksValue.quotesHeldWhile(g, () -> firmWrittenOut(g, Map.of()) && firmWrittenOut(g, Map.of(wind, 2L, coal, 1L)) && firmWrittenOut(g, Map.of())));
        for (Map<BuildingsTemplate, Long> after : List.<Map<BuildingsTemplate, Long>>of(Map.of(paved, 5L), Map.of(paved, 2L, house, 4L), Map.of(wind, 2L)))
            check("a stock change's bill (" + after.size() + " to add) is the buildings' own and the gravel's wear at the road's use before and after",
                    changeWrittenOut(g, Map.of(), after) && WorksValue.quotesHeldWhile(g, () -> changeWrittenOut(g, Map.of(), after)));
        check("...a removal's too, of works on site already counted", changeWrittenOut(g, Map.of(house, 1L), Map.of(house, 3L, gravel, -1L))
                && changeWrittenOut(g, Map.of(house, 1L, paved, 2L), Map.of(house, 3L, gravel, -1L)));
        check("...and of gravel roads on site before it", changeWrittenOut(g, Map.of(gravel, 2L), Map.of(gravel, 2L, paved, 4L)) && changeWrittenOut(g, Map.of(gravel, 2L), Map.of(gravel, 1L, paved, 4L)));
        check("fixture: the stock change moves the road's use and so the gravel's wear", InfrastructureManager.gravelWearAt(BuildAdvice.roads(g, Map.of(paved, 5L)).getUtilisation())
                != InfrastructureManager.gravelWearAt(g.getInfrastructureManager().getUtilisation()));

        // A record too short to read is no trend, held or not, and one whose span is none.
        HistorySave h = g.getHistorySave();
        List<Long> people = new ArrayList<>(h.getPopulation());
        List<Integer> months = new ArrayList<>(h.getMonth());
        for (int points = 2; points >= 0; points--) {
            h.getPopulation().clear();
            h.getMonth().clear();
            for (int i = 0; i < points; i++) { h.getPopulation().add(1_000L + i); h.getMonth().add(5); }
            check("a record of " + points + " point(s), of no span, is no trend, bare and held and held again", BuildAdvice.lifeTrend(g, 120) == 1
                    && WorksValue.quotesHeldWhile(g, () -> BuildAdvice.lifeTrend(g, 120) == 1 && BuildAdvice.lifeTrend(g, 480) == 1));
        }
        h.getPopulation().clear();
        h.getPopulation().addAll(people);
        h.getMonth().clear();
        h.getMonth().addAll(months);

        // The caller's copy.
        check("a caller's copy of the fill rates is its own", WorksValue.quotesHeldWhile(g, () -> {
            double[] mine = g.getPopulationManager().getJobFillRate(), bareOne = WorksValue.bareWhile(() -> g.getPopulationManager().getJobFillRate());
            mine[0] = -7;
            java.util.Arrays.fill(mine, 1, mine.length, 3);
            return same(g.getPopulationManager().getJobFillRate(), bareOne);
        }));

        // The edges, from the city's parts (readingOf(BuildingManager), readingOf(PopulationManager)).
        Game other = new Game(GameFiles.scratch("heldquotes-reads-other"), LongPlaytest.founding());
        quietly(() -> { other.run(); other.simulateMonths(3); });
        double[] theirFill = other.getPopulationManager().getJobFillRate();
        double theirPoint = other.getBuildingManager().basePricePerPoint();
        check("fixture: the other city's fill rates and price of a point are not this one's", !same(theirFill, g.getPopulationManager().getJobFillRate()) && theirPoint != g.getBuildingManager().basePricePerPoint());
        boolean[] seen = new boolean[4];
        WorksValue.quotesHeldWhile(g, () -> {
            g.getPopulationManager().getJobFillRate();
            g.getBuildingManager().basePricePerPoint();
            seen[0] = WorksValue.readingOf(other.getPopulationManager()) == null && WorksValue.readingOf(other.getBuildingManager()) == null;
            seen[1] = same(other.getPopulationManager().getJobFillRate(), theirFill) && other.getBuildingManager().basePricePerPoint() == theirPoint;
            seen[2] = WorksValue.bareWhile(() -> WorksValue.readingOf(g.getPopulationManager()) == null && WorksValue.readingOf(g.getBuildingManager()) == null);
            Thread t = new Thread(() -> seen[3] = WorksValue.readingOf(g.getPopulationManager()) == null && WorksValue.readingOf(g.getBuildingManager()) == null);
            t.start();
            try { t.join(); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            return null;
        });
        check("another city's people and buildings are no part of this reading", seen[0]);
        check("...and its figures inside it are its own, bare", seen[1]);
        check("a bare reading inside it holds nothing of the people's or the buildings'", seen[2]);
        check("another thread holds nothing of the people's or the buildings'", seen[3]);
        check("and none is open after it", WorksValue.readingOf(g.getPopulationManager()) == null && WorksValue.readingOf(g.getBuildingManager()) == null);
        pricings(root);
    }

    /** A 1900 city: a pricing that reads templates as they stand has its own site draws, and a fitted unit its own bill. */
    static void pricings(Path root) {
        Game young = new Game(GameFiles.scratch("heldquotes-reads-1900"), LongPlaytest.founding().withUnfitted(true));
        quietly(() -> { young.run(); young.simulateMonths(2); });
        BuildingsTemplate fitted = null;
        for (BuildingsTemplate t : young.getBuildingManager().getTemplates()) {
            if (t.getCategory() == BuildingType.ELECTRICITY || !t.hasRecipeChoice() || NewUnit.of(young, t, 1).getElectricityConsumption() == NewUnit.standing(t).getElectricityConsumption()) continue;
            young.setCashForTest(1e14);
            quietly(() -> young.buildStack(t, 2, false));
            BuildingsStacks stack = young.getBuildingManager().getStack(t);
            if (stack != null && stack.getUnderConstruction() > 0) { fitted = t; break; }
        }
        check("fixture: a 1900 city is building " + (fitted == null ? "nothing" : fitted.getName()) + " whose new unit draws unlike its template", fitted != null);
        if (fitted == null) return;
        double open = young.onSiteMonths(fitted);
        check("fixture: the two units on site have a finite finish date", Double.isFinite(open) && open > 0);
        if (!Double.isFinite(open) || open <= 0) return;
        double far = Math.max(1_200, Math.ceil(open) + 1);
        double order = WorksValue.pendingPowerLoad(young, far), standing = NewUnit.standingWhile(() -> WorksValue.pendingPowerLoad(young, far)),
                licence = licencePricing(() -> WorksValue.pendingPowerLoad(young, far));
        check("fixture: its site draws one amount for an order, another inside a proposal's pricing and a licence's"
                + " (" + order + ", " + standing + ", " + licence + " at " + open + " months)",
                order != standing && order != licence);
        for (int k = 0; k < 2; k++) {
            boolean orderFirst = k == 0;
            check("...each is its own in one reading, " + (orderFirst ? "the order first" : "the pricing first"), WorksValue.quotesHeldWhile(young, () -> {
                double a = orderFirst ? WorksValue.pendingPowerLoad(young, far) : NewUnit.standingWhile(() -> WorksValue.pendingPowerLoad(young, far));
                double b = NewUnit.standingWhile(() -> WorksValue.pendingPowerLoad(young, far)), c = WorksValue.pendingPowerLoad(young, far);
                double d = licencePricing(() -> WorksValue.pendingPowerLoad(young, far)), e = WorksValue.pendingPowerLoad(young, far);
                return a == (orderFirst ? order : standing) && b == standing && c == order && d == licence && e == order;
            }));
        }
        BuildingsTemplate t = fitted;
        Supplier<OpeningTerms> appraisal = () -> {
            Game.BuildQuote invoice = young.quoteBuild(t, 2);
            var orderTerms = young.getBusinessInvestment().order(young.getSectors().byKey(t.getOperator()), invoice);
            return new OpeningTerms(orderTerms.crew(), orderTerms.payroll(), orderTerms.unit().getElectricityConsumption(),
                    orderTerms.power(), orderTerms.runningCosts());
        };
        OpeningTerms bare = WorksValue.bareWhile(appraisal);
        check("fixture: the fitted order adds crew, payroll and power demand",
                java.util.Arrays.stream(bare.crew()).anyMatch(jobs -> jobs > 0) && bare.payroll() > 0 && bare.watts() > 0);
        check("the held opening's crew, payroll and power match the bare terms before and after warming",
                WorksValue.quotesHeldWhile(young, () -> same(bare, appraisal.get()) && same(bare, appraisal.get())));
        NewUnit unit = NewUnit.of(young, t, 1), std = NewUnit.standing(t);
        double billUnit = BuildAdvice.rawRunningCostAt(young, unit, 1), billStd = BuildAdvice.rawRunningCostAt(young, std, 1);
        check("fixture: the fitted unit's bill is not its template's", billUnit != billStd);
        check("...and each is its own in one reading, either first", WorksValue.quotesHeldWhile(young, () -> BuildAdvice.rawRunningCostAt(young, unit, 1) == billUnit
                && BuildAdvice.rawRunningCostAt(young, std, 1) == billStd && BuildAdvice.rawRunningCostAt(young, unit, 1) == billUnit)
                && WorksValue.quotesHeldWhile(young, () -> BuildAdvice.rawRunningCostAt(young, std, 1) == billStd && BuildAdvice.rawRunningCostAt(young, unit, 1) == billUnit));
        // The bill, the price of a point and the fill rates are the same numbers in a pricing as out of it, so one place holds them for both.
        Supplier<Object> three = () -> List.of(BuildAdvice.rawRunningCostAt(young, std, 1), young.getBuildingManager().basePricePerPoint(), BuildAdvice.lifeTrend(young, 120),
                java.util.Arrays.hashCode(young.getPopulationManager().getJobFillRate()));
        Object outside = three.get();
        check("a building's bill, a point's price, the trend and the fill rates are the same inside a pricing as out of it, held and bare",
                same(outside, NewUnit.standingWhile(three)) && same(outside, licencePricing(three))
                        && WorksValue.quotesHeldWhile(young, () -> same(outside, NewUnit.standingWhile(three)) && same(outside, licencePricing(three)) && same(outside, three.get())));
    }

    private record OpeningTerms(long[] crew, double payroll, double watts, FleetEconomics.PowerChange power, double runningCosts) { }

    /** The works' power, each standing plant's output and the added ones', summed as powerSupplyDemand() says, against what it finds. */
    static boolean firmWrittenOut(Game g, Map<BuildingsTemplate, Long> added) {
        UtilitiesHandler u = g.getServicesManager().getUtilitiesHandler();
        double share = BuildAdvice.variableShare(g, added), firm = Math.max(0, u.getWorksPower());
        double[] fill = g.getPopulationManager().getJobFillRate();
        for (BuildingsStacks stack : g.getBuildingManager().getStacksView()) {
            BuildingsTemplate t = stack.getBuilding();
            if (t.getCategory() != BuildingType.ELECTRICITY || stack.getQuantity() <= 0) continue;
            double staffed = BuildAdvice.staffing(t, fill);
            firm += stack.getQuantity() * t.getProduction1() * BuildAdvice.credit(g, t, share) * (t.isHydro() ? (staffed > 0 ? 1 : 0) : staffed);
        }
        for (Map.Entry<BuildingsTemplate, Long> e : added.entrySet()) {
            NewUnit nu = NewUnit.of(g, e.getKey(), 1);
            double staffed = BuildAdvice.staffing(StackCrew.staged(g, nu, 0, e.getValue()), fill);
            if (e.getKey().getCategory() == BuildingType.ELECTRICITY)
                firm += e.getValue() * nu.getProduction1() * BuildAdvice.credit(g, e.getKey(), share) * (e.getKey().isHydro() ? (staffed > 0 ? 1 : 0) : staffed);
        }
        firm = Math.max(0, firm + u.getFoundingGridKw());
        return same(BuildAdvice.supplyDemand(g, BuildAdvice.Measure.of(BuildAdvice.Kind.POWER), added, IN_A_YEAR)[0], firm);
    }

    /** runningChange() against its parts: each changed building's bill at the street's use before or after it, the gravel the traffic wears, the fares. */
    static boolean changeWrittenOut(Game g, Map<BuildingsTemplate, Long> before, Map<BuildingsTemplate, Long> after) {
        InfrastructureManager r0 = BuildAdvice.roads(g, before, IN_A_YEAR.scale()), r1 = BuildAdvice.roads(g, after, IN_A_YEAR.scale());
        Map<BuildingsTemplate, Long> change = new LinkedHashMap<>(after);
        for (Map.Entry<BuildingsTemplate, Long> e : before.entrySet()) change.merge(e.getKey(), -e.getValue(), Long::sum);
        double cost = 0;
        for (Map.Entry<BuildingsTemplate, Long> e : change.entrySet()) {
            boolean more = e.getValue() > 0;
            if (e.getValue() != 0) cost += e.getValue() * billOf(g, more ? NewUnit.of(g, e.getKey(), 1) : NewUnit.standing(e.getKey()), more ? r1.getUtilisation() : r0.getUtilisation());
        }
        for (BuildingsTemplate t : g.getBuildingManager().getTemplates()) {
            if (!ConstructionControl.paves(t)) continue;
            long existing = g.getBuildingManager().getQuantity(t.getId()) + before.getOrDefault(t, 0L);
            if (after.getOrDefault(t, 0L) < before.getOrDefault(t, 0L)) existing += after.getOrDefault(t, 0L) - before.getOrDefault(t, 0L);
            cost += existing * (billOf(g, NewUnit.standing(t), r1.getUtilisation()) - billOf(g, NewUnit.standing(t), r0.getUtilisation()));
        }
        double riders = r1.getTransitRiders() - r0.getTransitRiders();
        return same(BuildAdvice.runningChange(g, before, after, IN_A_YEAR), cost - riders * g.getEconomyManager().getTaxPolicy().monthlyFare());
    }

    static double billOf(Game g, NewUnit u, double use) {
        BuildingManager bm = g.getBuildingManager();
        EconomyManager econ = g.getEconomyManager();
        BuildingsTemplate t = u.template();
        double wear = ConstructionControl.paves(t) ? t.gravelRepairsAt(use) : t.repairsPerYear();
        double raw = econ.withBuildersTax(bm.nonMaterialCost(t) + t.getConstructionMaterials() * Math.max(0, bm.getConstructionMaterialPrice())) * wear / 12
                + (u.getElectricityConsumption() * econ.getPowerPriceFor(t) + u.getWaterConsumption() * econ.getPricePerWaterUnit()) + BuildCard.runningCost(g, u);
        return raw + LicenceFees.forNewWork(g, t, raw);
    }

    /* ------------------------------------------------------------------ 8 */

    static void noneOutlives(Path root) {
        out.println("\n--- 8. none of the dearest reads outlives its reading ---");
        Game g = readsTown(root, "reads-outlive");
        Map<String, Consumer<Game>> changes = new LinkedHashMap<>();
        changes.put("works ordered", x -> {
            x.buildStack(of(x, "Police Station"), 12, false);
            x.buildStack(of(x, "Elementary School"), 12, false);
            x.buildStack(of(x, "Convenience Store"), 12, false);
        });
        changes.put("a site rushed", x -> x.rushSite(ConstructionControl.keyOf(of(x, "Convenience Store")), true));
        changes.put("a site moved up the order", x -> x.moveSite(ConstructionControl.keyOf(of(x, "Elementary School")), -1));
        changes.put("a site cancelled, and the month it goes in", x -> { x.cancelSite(ConstructionControl.keyOf(of(x, "Police Station")), true); x.simulateMonths(1); });
        changes.put("a plant stands", x -> x.buildStack(of(x, "Coal Power Plant"), 1, true));
        changes.put("a plant goes", x -> x.getBuildingManager().retire(of(x, "Coal Power Plant"), 1));
        changes.put("a wind farm stands", x -> x.buildStack(of(x, "Wind Farm"), 1, true));
        changes.put("the works sell the grid power", x -> x.getServicesManager().getUtilitiesHandler().setWorksPower(5_000));
        changes.put("the place moved, with no trackers known", x -> x.getServicesManager().getUtilitiesHandler().setPlace(() -> 61.5, () -> false));
        changes.put("people leave", x -> WorksFinanceCheck.place(x, x.getPopulationManager().getPopulation() / 3));
        changes.put("people come back", x -> WorksFinanceCheck.place(x, x.getPopulationManager().getPopulation() * 3));
        changes.put("adults imprisoned", x -> x.getPopulationManager().setImprisoned(x.getPopulationManager().getPopulation() / 40.0));
        changes.put("adults who own", x -> x.getPopulationManager().setOwners(x.getPopulationManager().getPopulation() / 40.0));
        changes.put("adults studying", x -> {
            double[] d = new double[WageBand.values().length];
            java.util.Arrays.fill(d, x.getPopulationManager().getPopulation() / 60.0);
            x.getPopulationManager().setStudying(d);
        });
        changes.put("the power price raised", x -> x.getEconomyManager().setPricePerWatt(.05 + x.getEconomyManager().getPowerPriceFor(of(x, "Coal Power Plant"))));
        changes.put("the water price doubled", x -> x.getEconomyManager().setPricePerWaterUnit(2 * x.getEconomyManager().getPricePerWaterUnit()));
        changes.put("materials dearer from abroad", x -> x.getBuildingManager().setExchangeRate(2));
        changes.put("wages raised", x -> {
            double[] w = x.getPopulationManager().getWagesPerType();
            for (int i = 0; i < w.length; i++) w[i] *= 1.25;
        });
        changes.put("the expected level raised", x -> x.getBuildingManager().setExpectedLevel(x.getBuildingManager().getExpectedLevel() * 1.3));
        changes.put("the sales tax raised", x -> x.getEconomyManager().getTaxPolicy().setSalesTaxRate(.2));
        changes.put("a building's upkeep raised", x -> of(x, "Coal Power Plant").setUpkeep(of(x, "Coal Power Plant").getUpkeep() + 1_000));
        changes.put("the streets filled", x -> busy(x, 1.2));
        changes.put("gravel roads stand", x -> x.buildStack(of(x, "Gravel Road"), 5, true));
        changes.put("the people's record doubled", x -> {
            HistorySave h = x.getHistorySave();
            h.getPopulation().add(h.getPopulation().get(h.getPopulation().size() - 1) * 2);
            h.getMonth().add(h.getMonth().get(h.getMonth().size() - 1) + 1);
        });
        changes.put("a month", x -> x.simulateMonths(1));
        boolean[] moved = new boolean[9];
        for (Map.Entry<String, Consumer<Game>> change : changes.entrySet()) {
            Reads warm = WorksValue.quotesHeldWhile(g, () -> reads(g));
            check(change.getKey() + ": (warm, the reads are the bare ones)", same(warm, reads(g)));
            quietly(() -> change.getValue().accept(g));
            Reads held = WorksValue.quotesHeldWhile(g, () -> { reads(g); return reads(g); }), bare = reads(g);
            check("...it moves one of them", !same(bare, warm));
            check("...and the next reading's are the bare ones, to the bit", same(held, bare));
            Object[] w = { warm.fill(), warm.power(), warm.windy(), warm.grid(), warm.pending(), warm.bill(), warm.paved(), warm.trend(), warm.point() },
                    b = { bare.fill(), bare.power(), bare.windy(), bare.grid(), bare.pending(), bare.bill(), bare.paved(), bare.trend(), bare.point() };
            StringBuilder which = new StringBuilder();
            for (int i = 0; i < moved.length; i++) if (!same(w[i], b[i])) { moved[i] = true; which.append(i).append(' '); }
            out.println("          moved: " + which);
        }
        boolean all = true;
        for (boolean m : moved) all &= m;
        check("each of the nine was moved by one of them: the fill rates, power's two, the grid's, the site's draws, a bill, a road's, the trend, a point's price", all);
        check("an order between two readings inside an open scope is the second's", inScope(g));
        check("no reading is open after them", WorksValue.readingOf(g) == null);
    }

    static boolean inScope(Game g) {
        try (WorksValue.Scope scope = WorksValue.hold(g)) {
            Reads first = WorksValue.quotesHeldWhile(g, () -> reads(g));
            quietly(() -> g.buildStack(of(g, "Convenience Store"), 9, false));
            Reads second = WorksValue.quotesHeldWhile(g, () -> reads(g)), bare = WorksValue.bareWhile(() -> reads(g));
            return !same(first, second) && same(second, bare);
        }
    }

    /* ------------------------------------------------------------------ 9 */

    static void streams(Path root) {
        out.println("\n--- 9. one road's streams ---");
        Game g = readsTown(root, "reads-streams");
        quietly(() -> { g.buildStack(of(g, "Bus Network"), 6, true); g.simulateMonths(2); });
        InfrastructureManager bus = g.getInfrastructureManager();
        InfrastructureManager jam = bus.with(0, 0, 0, 3 * bus.getStreetCapacity(), new double[] { 3 * bus.getStreetCapacity() }), bare = new InfrastructureManager();
        check("fixture: people ride the buses on streets too full, so the streams differ", jam.getTransitRiders() > 0 && jam.throughputOf(Traffic.COMMUTERS) != jam.getThroughputRatio());
        check("fixture: a road nobody rides the buses on", !(bare.getTransitRiders() > 0));
        java.util.Random r = new java.util.Random(12);
        int wrong = 0, blended = 0, plain = 0;
        for (InfrastructureManager road : new InfrastructureManager[] { bus, jam, bare }) {
            InfrastructureManager.Flow flow = road.flow();
            List<double[]> mixes = new ArrayList<>();
            mixes.add(null);
            mixes.add(new double[0]);
            mixes.add(new double[Traffic.values().length]);
            mixes.add(new double[] { -4, -5 });
            for (int i = 0; i < 40; i++) {
                double[] m = new double[r.nextInt(Traffic.values().length + 2)];
                for (int k = 0; k < m.length; k++) m[k] = r.nextInt(4) == 0 ? 0 : r.nextDouble() * 1000 - (r.nextInt(5) == 0 ? 900 : 0);
                mixes.add(m);
            }
            for (double[] mix : mixes) {
                double total = 0, got = 0;
                if (mix != null) {
                    for (Traffic s : Traffic.values()) {
                        double at = s.ordinal() < mix.length ? Math.max(0, mix[s.ordinal()]) : 0;
                        total += at;
                        got += at * road.throughputOf(s);
                    }
                }
                boolean differ = road.getTransitRiders() > 0;
                double blend = !differ ? road.getThroughputRatio() : total > 0 ? got / total : road.cityThroughput();
                if (differ) blended++; else plain++;
                if (!same(flow.throughputFor(mix), blend) || !same(road.throughputFor(mix), blend)) wrong++;
            }
        }
        check(blended + " mixes on roads whose streams differ and " + plain + " on one whose do not are each the streams' blend, to the bit", wrong == 0 && blended > 0 && plain > 0);
        // What a road restores of the businesses' output: each one's mix on the road before and after (WorksValue.outputRestored()).
        BuildAdvice.Measure roads = BuildAdvice.Measure.of(BuildAdvice.Kind.ROADS);
        Map<Sector, double[]> traffic = new LinkedHashMap<>();
        for (Sector s : g.getSectors().all()) traffic.put(s, new double[] { r.nextDouble() * 100, r.nextDouble() * 100, r.nextDouble() * 100 });
        Map<BuildingsTemplate, Long> few = Map.of(of(g, "Paved Road"), 1L), many = Map.of(of(g, "Paved Road"), 60L);
        busy(g, 12);
        InfrastructureManager r0 = BuildAdvice.roads(g, few, IN_A_YEAR.scale()), r1 = BuildAdvice.roads(g, many, IN_A_YEAR.scale());
        double restored = 0;
        for (Sector s : g.getSectors().all()) {
            Sector.Statement book = s.statement();
            double valueAdded = Math.max(0, book.revenue - book.inputs - book.electricity - book.water);
            if (s.getRoadRatio() > 0) restored += valueAdded / s.getRoadRatio() * IN_A_YEAR.k() * Math.max(0, r1.throughputFor(traffic.get(s)) - r0.throughputFor(traffic.get(s)));
        }
        check("fixture: the roads' restoring is something", restored > 0 && r0.throughputFor(null) < r1.throughputFor(null));
        check("a road's restored output is each business's mix on the road before and after, to the bit", same(WorksValue.outputRestored(g, roads, few, many, IN_A_YEAR, traffic), restored));
    }

    /* ----- the same figure, to the bit ----- */

    /** Whether two figures are the same to the bit: doubles by their bits, records and the game's own quotes field by field, the rest by equals(). */
    static boolean same(Object a, Object b) {
        if (a == b) return true;
        if (a == null || b == null || a.getClass() != b.getClass()) return false;
        if (a instanceof Double x) return Double.doubleToRawLongBits(x) == Double.doubleToRawLongBits((Double) b)
                || Double.isNaN(x) && Double.isNaN((Double) b);
        if (a.getClass().isArray()) {
            int n = Array.getLength(a);
            if (n != Array.getLength(b)) return false;
            for (int i = 0; i < n; i++) if (!same(Array.get(a, i), Array.get(b, i))) return false;
            return true;
        }
        if (a instanceof List<?> x && b instanceof List<?> y) {
            if (x.size() != y.size()) return false;
            for (int i = 0; i < x.size(); i++) if (!same(x.get(i), y.get(i))) return false;
            return true;
        }
        if (a instanceof Map<?, ?> x && b instanceof Map<?, ?> y) {
            if (!x.keySet().equals(y.keySet())) return false;
            for (Object k : x.keySet()) if (!same(x.get(k), y.get(k))) return false;
            return true;
        }
        // Read by what it offers: its pricer and its schedule are how it is priced, a fresh function each time (Auction.Ask.equals()).
        if (a instanceof Auction.Ask) return a.equals(b);
        if (a instanceof Record || a instanceof Game.BuildQuote
                || a instanceof FleetPlan || a instanceof FleetPlan.ProjectedCity) {
            for (Class<?> c = a.getClass(); c != null && c != Object.class && c != Record.class; c = c.getSuperclass()) {
                for (Field f : c.getDeclaredFields()) {
                    if (Modifier.isStatic(f.getModifiers())) continue;
                    // The fitted-order fixture also compares the figures these caches return.
                    if (a instanceof FleetPlan && switch (f.getName()) {
                        case "opening", "economics", "power", "powerPriced" -> true;
                        default -> false;
                    }) continue;
                    try {
                        f.setAccessible(true);
                        if (!same(f.get(a), f.get(b))) return false;
                    } catch (ReflectiveOperationException e) {
                        throw new IllegalStateException(e);
                    }
                }
            }
            return true;
        }
        return Objects.equals(a, b);
    }
}
