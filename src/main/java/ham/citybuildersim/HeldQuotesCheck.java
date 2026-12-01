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
        if (a instanceof Record || a instanceof Game.BuildQuote) {
            for (Class<?> c = a.getClass(); c != null && c != Object.class && c != Record.class; c = c.getSuperclass()) {
                for (Field f : c.getDeclaredFields()) {
                    if (Modifier.isStatic(f.getModifiers())) continue;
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
