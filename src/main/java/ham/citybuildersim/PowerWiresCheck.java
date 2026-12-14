package ham.citybuildersim;

import java.io.OutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The wires are ordered with the power, and the grid is planned at its date and latitude (batch PW9-G).
 *
 * WHY. REV-PW9 P1-b: 0.9.218's modern-equipment city ordered a 21 MW Diesel and 9 Small Steam Stations at pre134-135 behind 15 MW of
 * wires, its Substation held 13 passes by the High school's protected completion; PW9's round 2 had 31 stations behind the founding 10 MW,
 * and 12.61 GWh of its months unserved. The dispatch caps every half-block at what the wires carry, so generation past them is capital
 * that never flows. Each of these fails on the model before PW9-G.
 *
 * WHAT THIS HAS TO PROVE.
 *
 *   1. THE CONDITION AND ITS REAL EFFECT. A town on the founding wires, its load's peak past them, plants standing with firm supply well
 *      past it: a native month serves no half-block more than the wires carry, leaves load unserved, generates no more than the wires let
 *      through, and serves what it asked less what it left. No law here: it is the physics the law answers to.
 *
 *   2. THE WIRES ORDERED WITH THE POWER. Ample builders, nothing protected, the automatic builder on: the plants short at the next
 *      plant's opening and the wires short of the load there though they carry today's. In one pass the wires are ordered before the plant,
 *      and carry the load at its date; the months that follow, until every order has opened, are never wire-bound. The same town built
 *      afresh and run the same months with the law off (AutoBuilder.wiresOffForTest, 0.9.218's builder) is wire-bound in some month, and
 *      the law serves of the load asked no less than it does.
 *
 *   3. THE WIRES HELD BY A PROTECTED SCHOOL'S DEADLINE. Where a service lacking now has its first completion quoted and the builders are
 *      tight, the wires are held by it (the protected law stands) and the plants are cut to the share the wires carry, or held whole where
 *      they already reach it; and while the service goes up the grid is ordered only in a month it is lacked now (the crew guard's exemption).
 *      Against the same town with the law off, the cut orders fewer plant units and construction points and leaves the protected care centre
 *      no farther behind. Real delivery and ending capacity deficits are reported: finite crews may leave ordered plants on site at month16.
 *      (a) is cut to the count the harness's independent full-batch frontier allows. (b) adds no wire-bound month and leaves no more unserved
 *      in them, using each dispatch's saved carry; an ending grid opening is kept apart. The grid is ordered in the first month it is lacked
 *      now, and every due the law keeps is recorded for a plant it placed.
 *
 *   4. WHAT THE LAW LEAVES ALONE. (a) Wires that carry the load at the plant's date: the order is not cut and no wires are ordered. (b) An
 *      order the plants on site already serve the load for (the spread's wind, for the fuel it saves) behind wires short at its date: placed
 *      whole, not cut.
 *
 *   5. THE GRID'S PEAK AT ITS DATE AND LATITUDE. Now it is the native dispatch's own month at the city's latitude; ahead it is the highest
 *      month of that season over the months the order serves, from its opening to its horizon, at most a year of them.
 *
 *   6. THE ALLOWANCE IS A SEARCH. The builder chooses the greatest physically feasible count, including where full-batch crew shares
 *      make feasibility noncontiguous; the final cut reads the actual count left by money and crews again.
 *
 *   7. A FUNDED ASK IS PLACED THROUGH THE WIRES TOO (REV-PW9-G 1). The ask for a plant whose bond has raised its cost, reopened by the pass: the wires
 *      short of it are ordered first (the grid's step runs before the plant is placed), the plant is placed cut to the count the wires allow, or held
 *      with the ask's own line, the ask still open and what it raised unchanged.
 *
 *   8. THE FRONTIER (REV-PW9-G 2). A plant that opens months before its date, and a grid unit on site that opens between the two: the wires carry
 *      the load at the date and not in the months before, so the order is cut to the count the harness's own frontier allows, read from each
 *      count's own commissioning with no window before the date (REV-PW9-G's second look: one that began 11 months before it passed 2 of 7 here),
 *      and no month from the plant's opening to the wires' is wire-bound.
 *      (b) THE COUNT A LATER CUT LEAVES. In the same four towns every final limit chooses the greatest feasible count at or below it,
 *      using a separate placed queue for the expected FIRST/LAST openings; cash for two units must also leave an order its actual
 *      commissioned capacity and wires allow. (c) Adding a batch accelerates OLD units before any NEW unit opens: the window begins at that native opening too.
 *
 *   9. THE PROMISE (REV-PW9-G 3 and its second look). A plant placed relying on grid units on site records the carry it relies on by each month (the
 *      units the queue reads open with it, no more than the load nor the plants' share of it); while that stands an order of power's own that
 *      would leave a carry short by its month is held by the builders, the carry stands by each month, a promise goes once its month passes, a save
 *      keeps it, and the town's other works are never held for it but move it with the wires. (b) Every dated contribution of a full quote is
 *      compared with an independent placed queue, and every actual paid later carry survives a save. (c) A promise the standing wires
 *      carry already keeps nothing, and power's order that slows the next unit on site is placed.
 *
 *  10. A RUSHED GRID SITE (REV-PW9-G 4). Units on a rushed site, and a plant's points on the same crews: the units the wires are credited by a date
 *      are no more than open by it.
 *
 *  11. AN ABROAD GRID SITE (REV-PW9-G 5). A site with its work handed to the foreign crews at a slow pace credits no unit before the foreign crews
 *      can build it, and no more units by a date than open by it.
 *
 *  12. A CANCELLED GRID SITE (REV-PW9-G 7). The law reads no carry from a site the player is cancelling: the order is cut as it is in the same
 *      town with no grid site.
 *
 *  13. THE MONEY AUDIT STAYS EXACT to the cent over every month the sections above ran.
 *
 * Every fixture CAUSES its condition rather than waiting for it, and asserts against the model's own constants and getters.
 */
public final class PowerWiresCheck {
    static int fails;
    static final PrintStream OUT = System.out, QUIET = new PrintStream(OutputStream.nullOutputStream());

    static void check(String label, boolean ok) { OUT.println((ok ? "  OK   " : "  FAIL ") + label); if (!ok) fails++; }
    static boolean near(double a, double b, double relative) { return Math.abs(a - b) <= relative * Math.max(1, Math.max(Math.abs(a), Math.abs(b))); }
    static void quietly(Runnable work) { System.setOut(QUIET); try { work.run(); } finally { System.setOut(OUT); } }

    static final BuildAdvice.Measure GRID = BuildAdvice.Measure.of(BuildAdvice.Kind.GRID), POWER = BuildAdvice.Measure.of(BuildAdvice.Kind.POWER);

    /** The one plant the fixtures' city knows: 19 MW firm in one unit, small enough to be ordered a unit at a time. */
    static final String DIESEL = "Diesel Station";

    /** Section 1: the town's peak is this many times the founding wires'; its plants' firm supply this many times the peak. */
    static final double OVER_CARRY = 1.4, PLANTS_OVER = 2;

    /** Section 2: the town's peak today is this share of the founding wires' carry, so the wires carry it now and not the peak a plant's opening brings. */
    static final double UNDER_CARRY = .85;

    /** Section 3: the town's peak today as a share of the carry of the founding wires and a distribution unit. */
    static final double HELD_LOAD = .95;

    /** Section 3: the native months run after the pass: the school's promised thirteen and three more. */
    static final int HELD_MONTHS = 16;

    /** Section 2: the native months run at least this many (a year and a quarter, so that the highest season comes round), at most MOST_MONTHS. */
    static final int LEAST_MONTHS = 15, MOST_MONTHS = 70;

    /** Every month's money audit residual, sections 2 and 3's, for section 6. */
    static final List<Double> AUDIT = new ArrayList<>();

    // ------------------------------------------------------------------------------------------------------------------ fixtures

    static BuildingsTemplate named(Game g, String name) {
        BuildingsTemplate t = g.getBuildingManager().getTemplateByName(name);
        if (t == null) throw new AssertionError("the catalogue has no " + name);
        return t;
    }

    /**
     * A founded city with cash and ground to spare, the founding 10 MW its wires and nothing built of the grid or the power; the Diesel
     * Station the one plant known, and builders of `crews` output (Construction Depots stood until it is reached).
     */
    static Game city(String label, long crews) {
        Game g = new Game(GameFiles.scratch("powerwires-" + label));
        quietly(() -> {
            g.newGame();
            g.setCashForTest(1_000_000_000 * PriceLevel.FACTOR);
            g.getLandManager().setOwnedSqFt(g.getLandManager().getOwnedSqFt() + 400_000_000L);
            BuildingManager bm = g.getBuildingManager();
            bm.setTemplateKnown(t -> t.getCategory() != BuildingType.ELECTRICITY || Substations.isSubstation(t) || DIESEL.equals(t.getName()));
            for (int guard = 0; guard < 80 && g.getBuildingOutput() < crews; guard++) bm.addStack(named(g, "Construction Depot"), 25, true);
            g.getServicesManager().updateServices();
        });
        return g;
    }

    /**
     * A founded town (WorksFinanceCheck.reserveTown(): its people, its works, every essential service served, a flat history) with its
     * Coal Power Plant retired, so that its plants are the founding grid's 10 MW alone, and the Diesel Station the one plant known.
     */
    static Game town(String label, String... menu) {
        java.util.Set<String> known = java.util.Set.of(menu);
        java.nio.file.Path root;
        try { root = TempDirs.create("powerwires-" + label); } catch (java.io.IOException e) { throw new IllegalStateException(e); }
        Game g = WorksFinanceCheck.reserveTown(root, label);
        BuildingManager bm = g.getBuildingManager();
        quietly(() -> {
            BuildingsTemplate coal = named(g, "Coal Power Plant");
            bm.retire(coal, bm.getQuantity(coal.getId()));
            bm.setTemplateKnown(t -> t.getCategory() != BuildingType.ELECTRICITY || Substations.isSubstation(t) || known.contains(t.getName()));
            g.setCashForTest(1_000_000_000 * PriceLevel.FACTOR);
            g.getServicesManager().updateServices();
            EssentialWorksCheck.serveOtherEssentials(g, POWER);
        });
        return g;
    }

    /** What the fixture's town is, for the log: people, draw, wires, plants, the plants' staffing and the builders. */
    static String describe(Game g) {
        UtilitiesHandler u = g.getServicesManager().getUtilitiesHandler();
        BuildingsTemplate diesel = named(g, DIESEL);
        return String.format("people %d, draw %.0f kW, peak %.0f of carry %.0f kW, firm %.0f of %.0f kW, diesel staffed %.3f, job fill %s, builders %.0f at every post, month %d",
                g.getPopulationManager().getPopulation(), u.getConsumption(), wires(g)[1], wires(g)[0], plants(g)[0], plants(g)[1], u.plantFill(diesel),
                java.util.Arrays.toString(java.util.Arrays.stream(g.getPopulationManager().getJobFillRate()).map(x -> Math.round(x * 100) / 100.0).toArray()),
                (double) g.getBuildingOutputAtEveryPost(), g.getMonth());
    }

    /** The grid's pair at today's demand: the wires' carry and the peak asked of them. */
    static double[] wires(Game g) { return BuildAdvice.supplyDemand(g, GRID, Map.of()); }

    /** The plants' pair at today's demand. */
    static double[] plants(Game g) { return BuildAdvice.supplyDemand(g, POWER, Map.of()); }

    /** The town's water works, a municipal building that stands whatever the businesses do and draws power by its template: stock added until the grid's peak is over `kw`. */
    static void drawPast(Game g, double kw) {
        BuildingManager bm = g.getBuildingManager();
        BuildingsTemplate works = named(g, "Water Treatment Plant");
        quietly(() -> {
            double before = wires(g)[1];
            bm.addStack(works, 1, true);
            g.getServicesManager().updateServices();
            double each = wires(g)[1] - before;
            if (!(each > 0)) throw new AssertionError("the water works draw nothing");
            long more = (long) Math.ceil((kw - wires(g)[1]) / each);
            if (more > 0) bm.addStack(works, more, true);
            g.getServicesManager().updateServices();
        });
    }

    /** The town's water works stood as far as the grid's peak stays at or under `kw` (drawPast()'s whole works, one fewer than it): at most that. */
    static void drawTo(Game g, double kw) {
        BuildingManager bm = g.getBuildingManager();
        BuildingsTemplate works = named(g, "Water Treatment Plant");
        quietly(() -> {
            double before = wires(g)[1];
            bm.addStack(works, 1, true);
            g.getServicesManager().updateServices();
            double each = wires(g)[1] - before;
            if (!(each > 0)) throw new AssertionError("the water works draw nothing");
            long fit = (long) Math.floor((kw - wires(g)[1]) / each);
            if (fit > 0) bm.addStack(works, fit, true);
            g.getServicesManager().updateServices();
        });
    }

    /** Units of a plant stood until the plants' firm supply is `kw`. */
    static void plantsTo(Game g, double kw, String plant) {
        BuildingManager bm = g.getBuildingManager();
        BuildingsTemplate diesel = named(g, plant);
        quietly(() -> {
            for (int guard = 0; guard < 80 && plants(g)[0] < kw; guard++) {
                bm.addStack(diesel, 1, true);
                g.getServicesManager().updateServices();
            }
        });
    }

    /** The calendar month (1-12) whose season is the year's lowest on the north's calendar: a plant ordered in it opens into a higher one. */
    static int lowestMonth() {
        int low = 1;
        for (int m = 2; m <= 12; m++) if (PowerDispatch.season(m) < PowerDispatch.season(low)) low = m;
        return low;
    }

    /** The months run, quietly, until the calendar stands at `monthOfYear`. */
    static void advanceTo(Game g, int monthOfYear) {
        quietly(() -> { for (int guard = 0; guard < 24 && CityCalendar.monthOfYear(g.getMonth()) != monthOfYear; guard++) g.simulateMonths(1); });
    }

    /** The power suggestion as the automatic builder's pass asks it: the city's cash and ground, its slack, every plant it knows. */
    static BuildAdvice.Suggestion powerCard(Game g) {
        return BuildAdvice.suggestFor(g, null, POWER, g.getCash(), g.getLandManager().getAvailableSqFt(), g.getAutoBuilder().getSlack(), Set.of(), false, true);
    }

    /** What the wires are asked at a power order's own date and demand: its months, growth and slack, the grid reading no power factor. */
    static BuildAdvice.Ahead loadAt(BuildAdvice.Ahead p) { return new BuildAdvice.Ahead(p.months(), p.k(), p.slack()); }

    /** The wires' served share at a date, the grid's own units on site counted. */
    static double wiresShare(Game g, BuildAdvice.Ahead p) { return AutoBuilder.servedAt(g, GRID, g.getAutoBuilder().pendingCapacity(g, GRID), loadAt(p)); }

    /** The plants' served share at the order's own date, the plants on site counted from their own openings. */
    static double plantsShare(Game g, BuildAdvice.Ahead p) {
        return AutoBuilder.servedAt(g, POWER, WorksValue.openBy(g, g.getAutoBuilder().pendingCapacity(g, POWER), p.months()), p);
    }

    /** The highest season of the native dispatch over the months an order serves: from its opening to its horizon, at most a year of them; the harness's own oracle. */
    static double windowSeason(Game g, double months, double lat) {
        int now = g.getMonth();
        int from = (int) Math.ceil(BusinessInvestment.leadFor(months));
        int to = Math.min(from + 11, (int) Math.floor(months));
        double most = 0;
        for (int t = from; t <= to; t++) most = Math.max(most, PowerDispatch.season(CityCalendar.monthOfYear(now + t), lat));
        return most;
    }

    /** What the plants offered the month last struck, kW: every dispatch row's offer. */
    static double offered(Game g) {
        UtilitiesHandler.DispatchRecord d = g.getServicesManager().getUtilitiesHandler().getStruckBook().dispatch;
        double kw = 0;
        if (d != null) for (UtilitiesHandler.RowRecord r : d.rows()) kw += r.offeredKw();
        return kw;
    }

    /** The carry captured with the dispatch; a native month must have its book, never reconstructed from ending buildings. */
    static double struckCarry(Game g) {
        Substations.Costs costs = g.getServicesManager().getUtilitiesHandler().getStruckBook().gridCosts;
        if (costs == null) throw new AssertionError("native dispatch has no captured grid costs");
        return costs.carryKw();
    }

    /** Whether the month last struck left load unserved while its plants offered more than its captured wires carried. */
    static boolean wireBound(Game g) {
        return g.getServicesManager().getUtilitiesHandler().getUnservedKwh() > 0 && offered(g) > struckCarry(g);
    }

    /** `n` native months run, quietly, each month's money audit kept for section 13. */
    static void months(Game g, int n) {
        for (int i = 0; i < n; i++) {
            quietly(() -> g.simulateMonths(1));
            AUDIT.add(g.getLastMoneyAudit().residual);
        }
    }

    /** A measure's sites on order less those the player is cancelling (the harness's own reading: the law reads no carry from a cancelled site, REV-PW9-G 7); `counted`, all of them. */
    static Map<BuildingsTemplate, Long> building(Game g, BuildAdvice.Measure m, boolean counted) {
        Map<BuildingsTemplate, Long> site = new LinkedHashMap<>(g.getAutoBuilder().pendingCapacity(g, m));
        if (!counted) site.keySet().removeIf(t -> g.getBuildingManager().getControl().isCancelling(ConstructionControl.keyOf(t)));
        return site;
    }

    /** What `count` of `t` puts on the crews: its buildings at the points their equipment takes and its works (AutoBuilder.orderPoints() is private: its three lines). */
    static double orderPoints(Game g, BuildingsTemplate t, long count) {
        Game.BuildQuote quote = g.quoteBuild(t, count);
        return count * (quote.fitout() == null ? (double) t.getConstructionPoints() : quote.fitout().points())
                + quote.prepPoints + quote.worksPoints + quote.bridgePoints + quote.deepWaterPoints;
    }

    /** A separate placed queue for the oracle: saved stack/lot/control state, with read hooks only. */
    static BuildingManager queueCopy(Game g) {
        BuildingManager source = g.getBuildingManager(), copy = new BuildingManager();
        quietly(copy::initializeTemplates);
        for (BuildingsStacks stack : source.getStacksView()) {
            BuildingsTemplate t = stack.getBuilding();
            copy.addStack(t, stack.getQuantity(), true);
            copy.restoreConstruction(t.getId(), stack.getUnderConstruction(), stack.getConstructionProgress(),
                    stack.getMaterialsOwed(), stack.getContractValue());
        }
        copy.restoreLots(source.getLotsById());
        copy.restoreContractRecords(source.getContractRecords());
        copy.getControl().restore(source.getControl().toState().copy());
        // These hooks read the settled city. Consumers are deliberately not copied: this queue cannot change it.
        for (java.lang.reflect.Field f : BuildingManager.class.getDeclaredFields()) {
            if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
            String type = f.getType().getName();
            if (!type.equals("java.util.function.Supplier") && !type.equals("java.util.function.DoubleSupplier")
                    && !f.getName().equals("buildersFirstOn") && !f.getName().equals("buildersShortOn")) continue;
            try { f.setAccessible(true); f.set(copy, f.get(source)); }
            catch (ReflectiveOperationException ex) { throw new AssertionError(ex); }
        }
        return copy;
    }

    /** Commissioning oracle: actually place each complete quote on a separate queue, then read its existing-unit clocks. */
    static final class Frontier {
        final Game g;
        final BuildAdvice.Suggestion card;
        final BuildAdvice.Ahead p;
        final boolean window;
        final Map<BuildingsTemplate, Long> plants, grid;
        final Map<Long, BuildingManager> queues = new LinkedHashMap<>();
        final double output;
        final long rawOld;

        Frontier(Game g, BuildAdvice.Suggestion card, boolean window, boolean cancelled) {
            this.g = g; this.card = card; this.p = card.ahead(); this.window = window;
            plants = building(g, POWER, cancelled); grid = building(g, GRID, cancelled);
            output = g.getBuildingOutputAtEveryPost();
            BuildingsStacks old = g.getBuildingManager().getStack(card.template());
            rawOld = old == null ? 0 : Math.max(0, old.getUnderConstruction());
            queues.put(0L, queueCopy(g));
        }

        BuildingManager queue(long n) {
            return queues.computeIfAbsent(n, count -> {
                BuildingManager copy = queueCopy(g);
                Game.BuildQuote quote = g.quoteBuildOn(card.template(), count, Landmasses.RULE);
                copy.addStack(card.template(), count, false, quote.fitout());
                copy.addPreparation(card.template(), quote.prepPoints + quote.worksPoints + quote.bridgePoints + quote.deepWaterPoints);
                // A positive quoted contract keeps ownership through native advancement (empty contracts are cleared on the first tick).
                // This separate physical queue neither pays nor posts anything to the real city's money accounts.
                copy.getStack(card.template()).bookContract("City", 1, quote.total, 0, 0);
                return copy;
            });
        }

        double prefix(long n, BuildingsTemplate t, long unit) {
            BuildingManager copy = queue(n);
            return Math.max(copy.siteUnitMonths(t, unit, output), copy.abroadUnitFloor(t, unit));
        }

        Map<BuildingsTemplate, Long> opened(long n, Map<BuildingsTemplate, Long> site, double month) {
            Map<BuildingsTemplate, Long> ready = new LinkedHashMap<>();
            for (Map.Entry<BuildingsTemplate, Long> e : site.entrySet()) {
                long count = 0;
                for (long unit = 1; unit <= e.getValue(); unit++) {
                    double lead = prefix(n, e.getKey(), unit);
                    if (Double.isFinite(lead) && lead <= month) count = unit; else break;
                }
                if (count > 0) ready.put(e.getKey(), count);
            }
            return ready;
        }

        List<Double> dates(long n) {
            List<Double> d = new ArrayList<>();
            double lead = prefix(Math.max(1, n), card.template(), rawOld + 1);
            for (BuildingsTemplate t : plants.keySet()) lead = Math.min(lead, prefix(Math.max(1, n), t, 1));
            if (window && Double.isFinite(lead))
                for (double month = Math.ceil(lead); month < p.months(); month++) d.add(month);
            d.add(p.months());
            return d;
        }

        BuildAdvice.Ahead power(double d) { return d == p.months() ? p : BuildAdvice.powerAheadAt(g, d, Integer.MIN_VALUE, 0); }
        BuildAdvice.Ahead load(double d) { BuildAdvice.Ahead a = power(d); return new BuildAdvice.Ahead(a.months(), a.k(), a.slack()); }
        Map<BuildingsTemplate, Long> plantsAt(double d) { return opened(0, plants, d); }
        Map<BuildingsTemplate, Long> plantsWith(long n, double d) {
            Map<BuildingsTemplate, Long> old = opened(n, plants, d);
            if (n < 1) return old;
            long combined = opened(n, Map.of(card.template(), rawOld + n), d).getOrDefault(card.template(), 0L);
            return BuildAdvice.plus(old, card.template(), Math.max(0, combined - rawOld));
        }
        boolean exempt(double d) { return !(AutoBuilder.servedAt(g, POWER, plantsAt(d), power(d)) < 1); }
        double[] pair(Map<BuildingsTemplate, Long> open, double d) {
            return d == p.months() ? BuildAdvice.supplyDemand(g, GRID, open, load(d)) : BuildAdvice.gridInMonth(g, open, load(d));
        }
        double carried(Map<BuildingsTemplate, Long> open, double d) {
            double[] sd = pair(open, d);
            return sd[1] > 0 ? sd[0] / sd[1] : Double.POSITIVE_INFINITY;
        }
        Map<BuildingsTemplate, Long> openWith(long n, double d) { return opened(n, grid, d); }
        double wires(long n, double d) { return carried(openWith(n, d), d); }

        boolean caused(long n, double d) {
            return BuildAdvice.supplyDemand(g, POWER, plantsWith(n, d), power(d))[0]
                    > BuildAdvice.supplyDemand(g, POWER, plantsAt(d), power(d))[0] + 1e-3;
        }

        boolean allows(long n) {
            if (n < 1) return true;
            for (double d : dates(n)) {
                if (exempt(d) || !caused(n, d) || !(wires(n, d) < 1)) continue;
                Map<BuildingsTemplate, Long> prior = new LinkedHashMap<>(plantsWith(n, d));
                BuildingsTemplate t = card.template();
                long actual = prior.getOrDefault(t, 0L), baseline = plantsAt(d).getOrDefault(t, 0L);
                if (actual > baseline) { if (actual == 1) prior.remove(t); else prior.put(t, actual - 1); }
                if (!(AutoBuilder.servedAt(g, POWER, prior, power(d)) < wires(n, d))) return false;
            }
            return true;
        }

        /** The greatest feasible count; feasibility need not be contiguous as the entire batch changes its crew share. */
        long least() { long best = 0; for (long n = 1; n <= card.count(); n++) if (allows(n)) best = n; return best; }

        java.util.TreeMap<Double, Double> relied(long n) {
            java.util.TreeMap<Double, Double> r = new java.util.TreeMap<>();
            if (BuildAdvice.units(grid) == 0 || n < 1) return r;
            for (double d : dates(n)) {
                if (exempt(d) || !caused(n, d)) continue;
                double[] standing = pair(Map.of(), d), read = pair(openWith(n, d), d);
                if (!(standing[0] < standing[1])) continue;
                double share = AutoBuilder.servedAt(g, POWER, plantsWith(n, d), power(d));
                double kw = Math.min(read[0], read[1] * Math.min(1, share));
                if (kw > standing[0] + 1e-3) r.put(d, kw);
            }
            return r;
        }
    }

    /** The harness's own frontier count of a power suggestion: the most units whose every month, from its opening to its date, the wires allow (the model's count, Frontier.least()). */
    static long frontierLeast(Game g, BuildAdvice.Suggestion card) { return card.ahead() == null ? card.count() : new Frontier(g, card, true, false).least(); }

    /** The month the n-th of a measure's units on order opens by, counted from now (0 for none within `most` months): by WorksValue.openByAfter() with the plant's points. */
    static int openMonth(Game g, Map<BuildingsTemplate, Long> site, long unit, BuildingsTemplate plant, long count, int most) {
        double points = plant == null || count < 1 ? 0 : orderPoints(g, plant, count);
        for (int d = 0; d <= most; d++) if (BuildAdvice.units(WorksValue.openByAfter(g, site, d, plant, count, points)) >= unit) return d;
        return 0;
    }

    // ------------------------------------------------------------------------------------------------------------------ 1

    static void physics() {
        OUT.println("--- 1. the condition and its real effect ---");
        Game g = town("physics", DIESEL);
        UtilitiesHandler u = g.getServicesManager().getUtilitiesHandler();
        double founding = u.getFoundingGridKw();
        drawPast(g, OVER_CARRY * founding);
        plantsTo(g, PLANTS_OVER * wires(g)[1], DIESEL);
        OUT.println("   " + describe(g));
        quietly(() -> g.simulateMonths(1));
        UtilitiesHandler.Book b = u.getStruckBook();
        double carry = Substations.costs(g).carryKw();
        double peakLoad = 0, through = 0, generated = 0;
        boolean carried = true;
        for (int s = 0; s < PowerDispatch.HALVES; s++) {
            peakLoad = Math.max(peakLoad, b.load[s]);
            carried &= b.load[s] - b.unserved[s] <= carry * (1 + 1e-9);
            through += Math.min(b.load[s], carry) * PowerDispatch.halfHours(s);
        }
        if (b.dispatch != null) for (UtilitiesHandler.RowRecord r : b.dispatch.rows()) generated += r.kwh();
        double unserved = u.getUnservedKwh();
        OUT.printf("   carry %.0f kW, founding %.0f kW; the month's peak load %.0f kW, offered %.0f kW; asked %.0f kWh, served %.0f, unserved %.0f; generated %.0f of the %.0f the wires let through%n",
                carry, founding, peakLoad, offered(g), b.askedKwh, b.servedKwh, unserved, generated, through);
        check("fixture: the wires are the founding grid's (" + carry + " kW) and the month's peak load is past them (" + peakLoad + " kW)", near(carry, founding, 1e-9) && peakLoad > carry);
        check("fixture: the plants offer well past the wires (" + offered(g) + " kW against " + carry + " kW) and the dispatch is recorded", b.dispatch != null && offered(g) > PLANTS_OVER * carry / 2);
        check("no half-block is served more than the wires carry", carried);
        check("load is left unserved (" + unserved + " kWh)", unserved > 0);
        check("the plants generate no more than the wires let through (" + generated + " kWh of " + through + ")", generated <= through * (1 + 1e-9));
        check("served is asked less unserved (" + b.servedKwh + " = " + b.askedKwh + " - " + unserved + ") and is what the plants generated", near(b.servedKwh, b.askedKwh - unserved, 1e-9) && near(b.servedKwh, generated, 1e-6));
    }

    // ------------------------------------------------------------------------------------------------------------------ 2

    /** The months a run goes on after every order has opened (a year and a month, so that the highest season comes round with them all standing). */
    static final int YEAR_AFTER = 13;

    /** What a run of native months found. */
    static final class Run {
        int months, wireBound, gridWhileHeld, firstGrid = -1, openedAt = -1, lackedAt = -1, gridAt = -1, duesWithoutPlant, duesMoved;
        /** The dues the law recorded, month by month as "month: due". */
        final List<String> dues = new ArrayList<>();
    }

    /** What a run delivered, the law on or off: the plants the builder ordered and what they cost, the months the grid failed and how, the load asked and served. */
    static final class Delivery {
        final String law;
        long plantUnits;
        double plantSpend, plantPoints, asked, served;
        int months, wireBound, plantBound;
        final StringBuilder gridOpened = new StringBuilder();
        /** Month by month: plants standing, plants on site, offered kW, carry kW, peak kW, unserved kWh, and what bound the month. */
        final List<String> trace = new ArrayList<>();
        /** Month by month: the plants standing, the grid's units standing and the kWh served, for comparing one run with another. */
        final List<Long> standing = new ArrayList<>(), gridStanding = new ArrayList<>();
        final List<Double> servedBy = new ArrayList<>();
        /** Month by month: the care centres' construction points done (the protected site the plants share the crews with), whether the plants bound the month, and the plants' offered kW. */
        final List<Double> careDone = new ArrayList<>(), offeredBy = new ArrayList<>();
        final List<Boolean> plantBoundBy = new ArrayList<>(), wireBoundBy = new ArrayList<>();
        /** Month by month: the kWh unserved, and the grid's peak as the month was entered (the draw the month's season asks of the wires). */
        final List<Double> unservedBy = new ArrayList<>(), peakBy = new ArrayList<>();
        /** The peak of the month about to run, set by run() before it. */
        double peakNow, lastPassCarry;
        long lastPassGrid;
        final List<Double> carryBy = new ArrayList<>();

        Delivery(String law) { this.law = law; }

        /** The plant units the builder's last pass ordered, and their cost. */
        void passed(AutoBuilder auto) {
            for (AutoBuilder.Step s : auto.steps()) if (s.measure().equals(POWER) && s.ordered() > 0) { plantUnits += s.ordered(); plantSpend += s.cost(); }
        }

        /** ...and the construction points those units put on the crews (the units' own: the preparation and works a site may owe are not counted). */
        void passed(Game g) {
            passed(g.getAutoBuilder());
            for (AutoBuilder.Step s : g.getAutoBuilder().steps())
                if (s.measure().equals(POWER) && s.ordered() > 0) plantPoints += s.ordered() * (double) named(g, s.building()).getConstructionPoints();
        }

        /** What the month last struck asked and served, and whether the wires or the plants bound it (unserved while the plants offered no more than the carry). */
        void struck(Game g) {
            UtilitiesHandler u = g.getServicesManager().getUtilitiesHandler();
            months++;
            asked += u.getStruckBook().askedKwh;
            served += u.getStruckBook().servedKwh;
            if (wireBound(g)) wireBound++;
            else if (u.getUnservedKwh() > 0) plantBound++;
            long stand = 0;
            for (BuildingsTemplate t : g.getBuildingManager().getTemplates()) if (POWER.serves(t)) stand += g.getBuildingManager().getQuantity(t.getId());
            standing.add(stand);
            gridStanding.add(gridUnits(g));
            servedBy.add(u.getStruckBook().servedKwh);
            BuildingsTemplate centre = named(g, "Community Health Centre");
            BuildingsStacks care = g.getBuildingManager().getStack(centre);
            careDone.add(care == null ? 0 : care.getQuantity() * (double) centre.getConstructionPoints() + care.getConstructionProgress());
            offeredBy.add(offered(g));
            plantBoundBy.add(!wireBound(g) && u.getUnservedKwh() > 0);
            wireBoundBy.add(wireBound(g));
            unservedBy.add(u.getUnservedKwh());
            peakBy.add(peakNow);
            carryBy.add(struckCarry(g));
            trace.add(String.format("   (law %-3s) month %2d: plants %d standing, %d on site; offered %.0f kW, carry %.0f kW, peak %.0f kW; unserved %.0f kWh%s", law, g.getMonth(), stand,
                    BuildAdvice.units(BuildAdvice.onSite(g, POWER)), offered(g), Substations.costs(g).carryKw(), wires(g)[1], u.getUnservedKwh(),
                    wireBound(g) ? " WIRE-BOUND" : u.getUnservedKwh() > 0 ? " PLANT-BOUND" : "") + "; " + sites(g) + " grid ordered " + g.getAutoBuilder().steps().stream()
                    .filter(x -> x.measure().equals(GRID)).mapToLong(AutoBuilder.Step::ordered).sum());
        }

        /** The first month (counted from 1) in which this run's plants standing, grid standing or kWh served differ from `o`'s, or 0 where they are the same in every month of both. */
        int firstDifference(Delivery o) {
            if (standing.size() != o.standing.size()) return Math.min(standing.size(), o.standing.size()) + 1;
            for (int i = 0; i < standing.size(); i++)
                if (!standing.get(i).equals(o.standing.get(i)) || !gridStanding.get(i).equals(o.gridStanding.get(i)) || !near(servedBy.get(i), o.servedBy.get(i), 1e-9)) return i + 1;
            return 0;
        }

        /** Served over asked across the run: 1 where nothing was asked. */
        double share() { return asked > 0 ? served / asked : 1; }

        void print() {
            OUT.printf("   law %-3s: %d plant units ordered for Cr %.1fM; of %d months %d wire-bound, %d plant-bound; asked %.0f MWh, served %.0f (%.4f); grid units opened in month%s%n",
                    law, plantUnits, plantSpend / PriceLevel.FACTOR / 1e6, months, wireBound, plantBound, asked / 1000, served / 1000, share(), gridOpened.length() == 0 ? ": none" : gridOpened.toString());
        }
    }

    /** The grid units standing: Substations and distribution units. */
    static long gridUnits(Game g) {
        BuildingManager bm = g.getBuildingManager();
        return bm.getQuantity(Substations.ID) + bm.getQuantity(Substations.DISTRIBUTION_ID);
    }

    /**
     * Native months, one at a time and the automatic builder on, until every order of the grid, the power and `care` (null for none) has opened
     * and YEAR_AFTER months more have run, at most `most`; or, `exact`, `most` months whatever has opened. The months that were wire-bound, the
     * grid's orders while `care`'s site was still going up (a month it opens in not counted either way), and the month the grid's first order
     * came after it opened; `d` takes what each month ordered, asked, served and opened.
     */
    static Run run(Game g, BuildAdvice.Measure care, int most, Delivery d, boolean exact) {
        AutoBuilder auto = g.getAutoBuilder();
        UtilitiesHandler u = g.getServicesManager().getUtilitiesHandler();
        Run r = new Run();
        long units = gridUnits(g);
        for (int i = 0; i < most; i++) {
            boolean lackedBefore = BuildAdvice.lacksNow(g, GRID);
            boolean heldBefore = care != null && BuildAdvice.units(BuildAdvice.onSite(g, care)) > 0;
            java.util.TreeMap<Double, Double> duesBefore = new java.util.TreeMap<>(auto.wiresPromised());
            d.peakNow = wires(g)[1];
            d.lastPassCarry = Substations.costs(g).carryKw();
            d.lastPassGrid = gridUnits(g);
            quietly(() -> g.simulateMonths(1));
            AUDIT.add(g.getLastMoneyAudit().residual);
            r.months++;
            d.passed(g);
            d.struck(g);
            boolean placed = auto.steps().stream().anyMatch(s -> s.measure().equals(POWER) && s.ordered() > 0);
            int passMonth = g.getMonth() - 1;
            for (Map.Entry<Double, Double> due : auto.wiresPromised().entrySet()) if (!duesBefore.containsKey(due.getKey())) {
                // ...or moved there with the wires (AutoBuilder.redateWires()): a promise not yet past, of no more carry, gone the same month.
                boolean moved = !placed && duesBefore.entrySet().stream().anyMatch(b -> b.getKey() >= passMonth && !auto.wiresPromised().containsKey(b.getKey())
                        && b.getValue() <= due.getValue() + 1e-3);
                r.dues.add(String.format("month %d: %.2f MW due by month %.0f%s", passMonth, due.getValue() / 1000, due.getKey(), placed ? "" : moved ? " (moved with the wires)" : " (no plant placed)"));
                if (moved) r.duesMoved++;
                else if (!placed) r.duesWithoutPlant++;
            }
            if (lackedBefore && r.lackedAt < 0) r.lackedAt = i;
            if (auto.steps().stream().anyMatch(s -> s.measure().equals(GRID) && s.ordered() > 0) && r.gridAt < 0) r.gridAt = i;
            if (gridUnits(g) > units) { d.gridOpened.append(' ').append(r.months).append(" (+").append(gridUnits(g) - units).append(')'); units = gridUnits(g); }
            boolean heldAfter = care != null && BuildAdvice.units(BuildAdvice.onSite(g, care)) > 0;
            boolean grid = auto.steps().stream().anyMatch(s -> s.measure().equals(GRID) && s.ordered() > 0);
            if (grid && heldBefore && heldAfter && !lackedBefore && !BuildAdvice.lacksNow(g, GRID)) r.gridWhileHeld++;
            if (grid && !(heldBefore && heldAfter) && r.firstGrid < 0) r.firstGrid = i;
            if (wireBound(g)) {
                r.wireBound++;
                OUT.printf("   (law %s) month %d is wire-bound: unserved %.0f kWh, offered %.0f kW, carry %.0f kW%n", d.law, g.getMonth(), u.getUnservedKwh(), offered(g), Substations.costs(g).carryKw());
            }
            long site = BuildAdvice.units(BuildAdvice.onSite(g, GRID)) + BuildAdvice.units(BuildAdvice.onSite(g, POWER)) + (care == null ? 0 : BuildAdvice.units(BuildAdvice.onSite(g, care)));
            if (site == 0 && r.openedAt < 0) r.openedAt = i;
            if (!exact && r.openedAt >= 0 && i - r.openedAt >= YEAR_AFTER) break;
        }
        return r;
    }

    /** Section 2's town, built afresh: the builders ample, nothing protected, the automatic builder on at slack 0, the draw UNDER_CARRY of the founding wires in the year's lowest month. */
    static Game orderTown(String label) {
        Game g = town(label, DIESEL);
        advanceTo(g, lowestMonth());
        drawPast(g, UNDER_CARRY * g.getServicesManager().getUtilitiesHandler().getFoundingGridKw());
        quietly(() -> { g.getAutoBuilder().setSlack(0, null); g.getAutoBuilder().setOn(true, null); });
        return g;
    }

    /**
     * 2, with every building's draw whole (PL1): the section's law is the wires' order's, that where nothing holds the wires nothing it does moves the city. A draw
     * that follows what a works makes reads the month's prices and cash, and the two laws pay for the same orders in another order, so the towns would part by that.
     */
    static void ordered() {
        PowerDraw.wholeForTest = true;
        try {
            orderedWhole();
        } finally { PowerDraw.wholeForTest = false; }
    }

    static void orderedWhole() {
        OUT.println("--- 2. the wires are ordered with the power: the law on, and off as 0.9.218 had it ---");
        Game g = orderTown("order");
        BuildingManager bm = g.getBuildingManager();
        AutoBuilder auto = g.getAutoBuilder();
        BuildingsTemplate diesel = named(g, DIESEL);
        BuildAdvice.Suggestion card = powerCard(g);
        BuildAdvice.Ahead p = card == null ? null : card.ahead();
        double[] now = wires(g);
        double seasonNow = PowerDispatch.season(CityCalendar.monthOfYear(g.getMonth()));
        double seasonThen = p == null ? 0 : windowSeason(g, p.months(), Double.NaN);
        double plantsAt = p == null ? Double.NaN : plantsShare(g, p), wiresAt = p == null ? Double.NaN : wiresShare(g, p);
        OUT.println("   " + describe(g));
        OUT.printf("   the card %s x %d opens in %.1f months, planned %.1f months ahead (season then %.3f, now %.3f); plants' share there %.3f, the wires' %.3f%n",
                card == null ? "none" : card.template().getName(), card == null ? 0 : card.count(), card == null ? 0 : card.lead(), p == null ? 0 : p.months(),
                seasonThen, seasonNow, plantsAt, wiresAt);
        check("fixture: no service's first completion is protected, and the wires carry today's peak (" + now[1] + " of " + now[0] + " kW)", auto.toState().pendingUntil.isEmpty() && now[1] <= now[0]);
        check("fixture: the power card is Diesel Stations (" + (card == null ? "none" : card.template().getName() + " x " + card.count()) + ")", card != null && card.count() >= 1 && diesel.equals(card.template()));
        check("fixture: the order's window season (" + seasonThen + ") is past today's (" + seasonNow + ")", seasonThen > seasonNow);
        check("fixture: the plants are short at the plant's opening (" + plantsAt + ") and the wires short of the load there (" + wiresAt + ")", plantsAt < 1 && wiresAt < 1);
        if (card == null) return;
        Delivery on = new Delivery("on");
        quietly(() -> auto.pass(g));
        on.passed(g);
        int grid = -1, power = -1, at = 0;
        StringBuilder said = new StringBuilder();
        for (AutoBuilder.Step s : auto.steps()) {
            if (s.measure().equals(GRID) || s.measure().equals(POWER)) said.append(' ').append(s.measure().label()).append(':').append(s.ordered()).append('/').append(s.wanted()).append(':').append(s.cut());
            if (grid < 0 && s.measure().equals(GRID) && s.ordered() > 0) grid = at;
            if (power < 0 && s.measure().equals(POWER) && s.ordered() > 0) power = at;
            at++;
        }
        double after = wiresShare(g, p);
        OUT.printf("   the pass:%s; wires' share at the card's date after it %.3f%n", said, after);
        check("one pass orders the wires (step " + grid + ") before the plant (step " + power + ")", grid >= 0 && power >= 0 && grid < power);
        check("...and the wires then carry the load at the plant's date (the wires' share " + after + ")", after >= 1);
        Run r = run(g, null, MOST_MONTHS, on, false);
        long open = bm.getQuantity(diesel.getId()), units = bm.getQuantity(Substations.DISTRIBUTION_ID);
        OUT.printf("   %d months run: %d diesels and %d units stand; %d wire-bound%n", r.months, open, units, r.wireBound);
        check("every order has opened (" + open + " Diesel Stations and " + units + " distribution units stand) and the plants stood a year (" + r.months + " months)", r.openedAt >= 0 && open >= 1 && units >= 1 && r.months > r.openedAt + YEAR_AFTER);
        check("no month of the " + r.months + " was wire-bound (load unserved while the plants offered more than the carry)", r.wireBound == 0);
        // The same town built afresh and the same months run with the law off (0.9.218's builder): the plants wait for no wires and none are ordered with them.
        Delivery off = new Delivery("off");
        Game h = orderTown("order-off");
        AutoBuilder.wiresOffForTest = true;
        try {
            quietly(() -> h.getAutoBuilder().pass(h));
            off.passed(h);
            StringBuilder offSaid = new StringBuilder();
            for (AutoBuilder.Step s : h.getAutoBuilder().steps())
                if (s.measure().equals(GRID) || s.measure().equals(POWER)) offSaid.append(' ').append(s.measure().label()).append(':').append(s.ordered()).append('/').append(s.wanted()).append(':').append(s.cut());
            OUT.println("   the pass, law off:" + offSaid);
            run(h, null, r.months, off, true);
        } finally { AutoBuilder.wiresOffForTest = false; }
        on.print();
        off.print();
        int differ = on.firstDifference(off);
        check("where nothing holds the wires the law changes nothing: law on and law off have the same plants standing, grid standing and kWh served in each of " + on.months + " months ("
                + (differ == 0 ? "no month differs" : "month " + differ + " differs: plants " + on.standing.get(differ - 1) + " against " + off.standing.get(differ - 1) + ", grid " + on.gridStanding.get(differ - 1) + " against "
                + off.gridStanding.get(differ - 1) + ", served " + on.servedBy.get(differ - 1) + " against " + off.servedBy.get(differ - 1)) + ")", on.months == off.months && differ == 0);
        check("law on serves of the load asked no less than law off (" + on.share() + " against " + off.share() + ")", on.share() >= off.share() - 1e-9);
    }

    // ------------------------------------------------------------------------------------------------------------------ 3

    /** The service whose first completion the fixtures protect: General care's Community Health Centres. */
    static final BuildAdvice.Measure CARE = BuildAdvice.Measure.care(CareType.GENERAL);

    /** The one plant section 3 knows: a unit a twentieth of a Diesel Station's, so that an order of several is cut to fewer. */
    static final String STEAM = "Small Steam Station";

    /**
     * 3's town: section 2's, the Small Steam Station the plant known, with General care lacking now, its Community Health Centres going up on the
     * builders the town has and their first completion saved (PowerPlanCheck's careTown(): pendingUntil, as rememberPending() quotes it).
     */
    static Game schoolTown(String label) {
        Game g = town(label, STEAM);
        BuildingManager bm = g.getBuildingManager();
        quietly(() -> {
            for (BuildingsTemplate t : bm.getTemplates()) if (CARE.serves(t) && bm.getQuantity(t.getId()) > 0) bm.retire(t, bm.getQuantity(t.getId()));
            BuildingsTemplate centre = named(g, "Community Health Centre");
            long required = BuildAdvice.count(g, CARE, Map.of(), Map.of(centre, 1L), g.getAutoBuilder().target(), BuildAdvice.MOST, true)[0];
            g.buildStack(centre, required, false);
            AutoBuilder ab = g.getAutoBuilder();
            AutoBuilder.State state = ab.toState();
            state.on = true;
            state.pendingUntil.clear();
            state.pendingUntil.put(CARE.label(), g.getMonth() + BuildAdvice.firstCompletion(g, CARE, BuildAdvice.onSite(g, CARE)));
            ab.restore(state);
        });
        return g;
    }

    /** Whether `count` of the order would put the protected centres' first completion past its quote (AutoBuilder.pendingDelay(), read from outside). */
    static boolean delays(Game g, BuildingsTemplate t, long count) {
        BuildingManager bm = g.getBuildingManager();
        BuildingsTemplate centre = named(g, "Community Health Centre");
        double output = g.getBuildingOutputAtEveryPost(), due = g.getAutoBuilder().toState().pendingUntil.getOrDefault(CARE.label(), Double.NaN);
        double alone = bm.siteUnitMonths(centre, 1, output);
        double with = bm.siteUnitMonthsAfter(centre, 1, output, t, count, WorksFinanceCheck.addedPoints(g.quoteBuild(t, count), t, count));
        return Double.isFinite(alone) && with > alone + 1e-9 && g.getMonth() + Math.ceil(with - 1e-9) > due;
    }

    /**
     * 3's town, built afresh: the school's town in the year's lowest month with a distribution unit standing and the draw HELD_LOAD of the carry
     * (the wires carry today's peak, and not the highest season's), the automatic builder on at slack 0 and, for (b), the plants stood halfway
     * between the wires' share at the plant's date and the load there: past the wires' and short of 1.
     */
    static Game heldTown(boolean cut) {
        Game g = schoolTown(cut ? "held-short" : "held-at");
        BuildingManager bm = g.getBuildingManager();
        AutoBuilder auto = g.getAutoBuilder();
        advanceTo(g, lowestMonth());
        quietly(() -> { bm.addStack(bm.getTemplate(Substations.DISTRIBUTION_ID), 1, true); g.getServicesManager().updateServices(); });
        drawTo(g, HELD_LOAD * wires(g)[0]);
        quietly(() -> { auto.setSlack(0, null); auto.setOn(true, null); });
        BuildAdvice.Suggestion card = powerCard(g);
        BuildAdvice.Ahead p = card == null ? null : card.ahead();
        if (!cut && p != null) {
            double[] sd = BuildAdvice.supplyDemand(g, POWER, Map.of(), p);
            plantsTo(g, sd[1] * (1 + wiresShare(g, p)) / 2, STEAM);
        }
        return g;
    }

    /** The two sites a plant order crowds, for the log: the care centres and the grid's units, each as standing, on site and points done of points on site. */
    static String sites(Game g) {
        BuildingManager bm = g.getBuildingManager();
        StringBuilder out = new StringBuilder();
        for (BuildingsTemplate t : new BuildingsTemplate[] {named(g, "Community Health Centre"), bm.getTemplate(Substations.ID), bm.getTemplate(Substations.DISTRIBUTION_ID)}) {
            BuildingsStacks s = bm.getStack(t);
            out.append(String.format("%s: %d standing, %d on site, %.0f of %.0f points done; ", t.getName(), s == null ? 0 : s.getQuantity(), s == null ? 0 : s.getUnderConstruction(),
                    s == null ? 0 : s.getConstructionProgress(), s == null ? 0 : s.pointsOnSite()));
        }
        return out.toString();
    }

    /**
     * 3 (a) and (b): the plants short of the wires' share (a) or already at it and short of the reserve (b), and the wires' units held by the
     * school's deadline; then the same town with the law off, and what each delivered.
     */
    static void held(boolean cut) {
        String which = cut ? "(a) the plants short of the wires' share" : "(b) the plants already at the wires' share";
        OUT.println("--- 3 " + which + ": the wires wait for the school's completion, the plants are cut or held; the law on, and off ---");
        Game g = heldTown(cut);
        BuildingManager bm = g.getBuildingManager();
        AutoBuilder auto = g.getAutoBuilder();
        BuildAdvice.Suggestion card = powerCard(g);
        BuildAdvice.Ahead p = card == null ? null : card.ahead();
        OUT.println("   " + describe(g));
        double wiresBefore = p == null ? Double.NaN : wiresShare(g, p), plantsBefore = p == null ? Double.NaN : plantsShare(g, p);
        BuildingsTemplate unit = bm.getTemplate(Substations.DISTRIBUTION_ID);
        BuildAdvice.Suggestion nested = p == null ? null : BuildAdvice.suggestFor(g, null, GRID, g.getCash(), g.getLandManager().getAvailableSqFt(), auto.getSlack(), Set.of(), false, true, loadAt(p));
        // The least count of the plant whose share reaches the wires' at every month from its opening to its date: the harness's own frontier (REV-PW9-G 2),
        // and the date's alone beside it (the binding month's: what the model counted before).
        long least = p != null && card != null ? frontierLeast(g, card) : 0;
        long atDate = p != null && card != null ? new Frontier(g, card, false, false).least() : 0;
        double promised = auto.promisedMonths(g, CARE);
        OUT.printf("   the card %s x %d opening in %.1f months, least count to the wires' share at every month from its opening to its date %d (at its date alone %d); plants' share %.3f, wires' %.3f; care promised in %.2f months%n",
                card == null ? "none" : card.template().getName(), card == null ? 0 : card.count(), card == null ? 0 : card.lead(), least, atDate, plantsBefore, wiresBefore, promised);
        check("fixture: General care lacks now and its first completion is protected (" + promised + " months); the wires carry today's peak (" + wires(g)[1] + " of " + wires(g)[0] + " kW), so the grid is not lacked and the crew guard holds its order",
                BuildAdvice.lacksNow(g, CARE) && Double.isFinite(promised) && wires(g)[1] <= wires(g)[0] && !BuildAdvice.lacksNow(g, GRID));
        check("fixture: the wires' order for the plant's load (" + (nested == null ? "none" : nested.count() + " x " + nested.template().getName()) + ") would put the centres' completion past its quote",
                nested != null && unit.equals(nested.template()) && delays(g, nested.template(), nested.count()));
        if (cut)
            check("fixture: the plants are short of the wires' share (" + plantsBefore + " against " + wiresBefore + "), the power lacked (the crew guard leaves it), the order is more units (" + (card == null ? 0 : card.count()) + ") than the share needs at every month (" + least + ") and the date alone would allow more (" + atDate + ")",
                    card != null && plantsBefore < wiresBefore && wiresBefore < 1 && BuildAdvice.lacksNow(g, POWER) && least >= 1 && card.count() > least && atDate > least);
        else
            check("fixture: the plants are at the wires' share (" + plantsBefore + " against " + wiresBefore + ") and short of the reserve at the plant's date",
                    card != null && plantsBefore >= wiresBefore && plantsBefore < 1 && wiresBefore < 1);
        if (card == null || nested == null) return;
        Delivery on = new Delivery("on");
        quietly(() -> auto.pass(g));
        on.passed(g);
        AutoBuilder.Step wiresStep = null, powerStep = null;
        for (AutoBuilder.Step s : auto.steps()) {
            if (s.measure().equals(GRID) && s.cut() == AutoBuilder.Cut.BUILDERS && wiresStep == null) wiresStep = s;
            if (s.measure().equals(POWER) && powerStep == null) powerStep = s;
        }
        String heldGrid = GRID.label() + " waits to preserve " + CARE.label() + "'s quoted first completion.";
        boolean words = auto.held().stream().anyMatch(h -> h.contains(heldGrid));
        OUT.println("   the pass: the wires " + (wiresStep == null ? "no step" : wiresStep.outcome() + " " + wiresStep.ordered() + "/" + wiresStep.wanted() + " cut " + wiresStep.cut())
                + "; the plant " + (powerStep == null ? "no step" : powerStep.outcome() + " " + powerStep.ordered() + "/" + powerStep.wanted() + " " + powerStep.building() + " cut " + powerStep.cut()));
        for (String h : auto.held()) OUT.println("   held: " + (h.length() > 200 ? h.substring(0, 200) : h));
        check("the wires' step is held by the builders, ordering none, and says it waits to preserve " + CARE.label() + "'s quoted first completion",
                wiresStep != null && wiresStep.ordered() == 0 && words && BuildAdvice.units(BuildAdvice.onSite(g, GRID)) == 0);
        check("...and the school's promised months are what they were (" + promised + ", now " + auto.promisedMonths(g, CARE) + ")", auto.promisedMonths(g, CARE) == promised);
        if (cut)
            check("the plants' order is cut for the wires (" + (powerStep == null ? "none" : powerStep.ordered() + " of " + powerStep.wanted() + ", cut " + powerStep.cut())
                    + ") to the least count whose share reaches the wires' at every month from its opening to its date (" + least + ")",
                    powerStep != null && powerStep.cut() == AutoBuilder.Cut.WIRES && powerStep.ordered() == least);
        else {
            boolean line = auto.held().stream().anyMatch(h -> h.startsWith(POWER.label() + ":") && h.contains("wires"));
            check("the plants' order is held whole by the wires (" + (powerStep == null ? "none" : powerStep.ordered() + " of " + powerStep.wanted() + ", cut " + powerStep.cut())
                    + "), its line naming them, where the frontier allows none (" + least + ")",
                    powerStep != null && powerStep.ordered() == 0 && powerStep.cut() == AutoBuilder.Cut.WIRES && line && least == 0);
        }
        // The months of the school's deadline run on: the protected law stands, so the grid is ordered in them only in a month it is lacked now
        // (the crew guard's exemption: the peak of the season past the carry). The wires ordered then, and the plants that are not cut, crowd the
        // same few builders: the months the plants open into are printed, and held to what the law is for below, against the same town with it off.
        double firmAtStart = plants(g)[0], carryAtStart = Substations.costs(g).carryKw();
        int crewsAtStart = g.getBuildingOutputAtEveryPost();
        Run r = run(g, CARE, HELD_MONTHS, on, false);
        OUT.printf("   %d months run; %d of them wire-bound; the grid ordered in %d months it was not lacked while the centres went up%n", r.months, r.wireBound, r.gridWhileHeld);
        check("the grid is ordered while the centres go up only in a month it is lacked now (" + r.gridWhileHeld + " months it was not)", r.months > 0 && r.gridWhileHeld == 0);
        // The same town built afresh, the same months, the law off (0.9.218's builder: the plants wait for no wires and none are ordered with them).
        Delivery off = new Delivery("off");
        Game other = heldTown(cut);
        AutoBuilder.wiresOffForTest = true;
        try {
            quietly(() -> other.getAutoBuilder().pass(other));
            off.passed(other);
            run(other, CARE, r.months, off, true);
        } finally { AutoBuilder.wiresOffForTest = false; }
        on.print();
        off.print();
        for (int i = 0; i < Math.max(on.trace.size(), off.trace.size()); i++) {
            if (i < on.trace.size()) OUT.println(on.trace.get(i));
            if (i < off.trace.size()) OUT.println(off.trace.get(i));
        }
        OUT.printf("   plant orders' construction points on the crews: on %.0f, off %.0f%n", on.plantPoints, off.plantPoints);
        OUT.println("   end, law on : " + sites(g));
        OUT.println("   end, law off: " + sites(other));
        BuildAdvice.Suggestion lastOn = powerCard(g), lastOff = powerCard(other);
        OUT.printf("   at the last month, the plants' share at the first card's date (%.1f months): on %.4f, off %.4f; the wires' share there: on %.4f, off %.4f; the last cards: on %s, off %s%n",
                p.months(), plantsShare(g, p), plantsShare(other, p), wiresShare(g, p), wiresShare(other, p),
                lastOn == null ? "none" : lastOn.template().getName() + " x " + lastOn.count(), lastOff == null ? "none" : lastOff.template().getName() + " x " + lastOff.count());
        check("law on orders fewer plant units than law off (" + on.plantUnits + " against " + off.plantUnits + "): the excess is held", on.plantUnits < off.plantUnits);
        // What the held units were (PW9-G's notes, "the crews"): law off's units past the wires take a larger share of two depots (the crews' weight is
        // units x points^0.7, ConstructionControl), so its first plants open sooner and it serves more in the months law on's are still being built;
        // law on puts those points on the protected care centre instead, and ordered plants may remain on site at the fixed horizon. Delivery is printed, not
        // held to law off's: the months it serves less are months its plants stand fewer than law off's, never months the cut kept them short.
        check(String.format("law on's plant orders put fewer construction points on the crews than law off's (%.0f against %.0f)", on.plantPoints, off.plantPoints),
                on.plantPoints < off.plantPoints);
        int careBehind = 0, cutShort = 0;
        for (int i = 0; i < Math.min(on.careDone.size(), off.careDone.size()); i++) {
            if (on.careDone.get(i) < off.careDone.get(i) - 1e-9) careBehind++;
            if (on.plantBoundBy.get(i) && !off.plantBoundBy.get(i) && on.standing.get(i) >= off.standing.get(i)) cutShort++;
        }
        check("...and the protected care centre is as far along under law on as under law off in every month (" + careBehind + " months behind)", careBehind == 0);
        check("each month law on's plants bound and law off's did not, law on had fewer plants standing: they were still being built, not cut short ("
                + cutShort + " months otherwise)", cutShort == 0);
        double lastOffered = on.offeredBy.isEmpty() ? 0 : on.offeredBy.get(on.offeredBy.size() - 1);
        double endCarry = Substations.costs(g).carryKw(), dispatchCarry = on.carryBy.get(on.carryBy.size() - 1);
        double pointsLeft = 0, firstPending = Double.POSITIVE_INFINITY;
        long pendingPlants = 0;
        for (BuildingsStacks st : g.getBuildingManager().getStacksView()) {
            if (!POWER.serves(st.getBuilding()) || st.getUnderConstruction() <= 0) continue;
            pendingPlants += st.getUnderConstruction();
            pointsLeft += st.owedPoints();
            firstPending = Math.min(firstPending, g.getBuildingManager().siteUnitMonths(st.getBuilding(), 1, g.getBuildingOutputAtEveryPost()));
        }
        OUT.printf("   last dispatch offered %.3f of captured carry %.3f kW; end carry %.3f; %.3f kW below end carry; builders %d -> %d, plants pending %d at %.3f CP left, first quoted %.3f months later%n",
                lastOffered, dispatchCarry, endCarry, Math.max(0, endCarry - lastOffered), crewsAtStart, g.getBuildingOutputAtEveryPost(), pendingPlants, pointsLeft, firstPending);
        check("finite crews leave real ordered plants unfinished at the fixed sixteenth month, with a positive remaining completion quote",
                on.months == HELD_MONTHS && g.getBuildingOutputAtEveryPost() > 0 && g.getBuildingOutputAtEveryPost() < crewsAtStart
                        && pendingPlants > 0 && pointsLeft > 0 && Double.isFinite(firstPending) && firstPending > 0);
        check("the last dispatch uses its captured carry from the pass, while any ending carry increase accompanies a native grid opening",
                dispatchCarry == on.lastPassCarry && endCarry >= dispatchCarry
                        && (endCarry > dispatchCarry) == (gridUnits(g) > on.lastPassGrid));
        OUT.printf("   delivery over the %d months: law on serves %.4f of the load asked, law off %.4f%s%n", on.months, on.share(), off.share(),
                on.share() < off.share() ? " (law off's earlier plants, at the care centre's expense)" : "");
        if (cut) return;
        // What (b)'s wire-bound months are, with each month's saved dispatch and carry (PW9-G's notes, REV-PW9-G): the town's 15 standing plants offer more than the carry before any order is placed, so
        // every month whose peak passes the carry is wire-bound with the law or without it; the grid is first lacked now in the run's first such month and
        // ordered then (the protected centre holds it till then). An ending opening changes the next dispatch, not the one just booked.
        // The law adds no wire-bound month and leaves no more unserved in any of them.
        int differ = 0, newBound = 0, moreUnserved = 0, notPast = 0, bound = 0;
        for (int i = 0; i < Math.min(on.wireBoundBy.size(), off.wireBoundBy.size()); i++) {
            boolean a = on.wireBoundBy.get(i), b = off.wireBoundBy.get(i);
            if (a != b) differ++;
            if (a && !b) newBound++;
            if (!a && !b) continue;
            bound++;
            if (on.unservedBy.get(i) > off.unservedBy.get(i) * (1 + 1e-3) + 1e-9) moreUnserved++;
            if (!(on.peakBy.get(i) > carryAtStart) || !(off.peakBy.get(i) > carryAtStart)) notPast++;
        }
        OUT.printf("   wire-bound months: %d (law on %d, law off %d), %d differ; the standing plants' firm supply %.0f kW over the carry %.0f kW; the grid first lacked now in run month %d, ordered in run month %d%n",
                bound, on.wireBound, off.wireBound, differ, firmAtStart, carryAtStart, r.lackedAt, r.gridAt);
        check("(i) using each dispatch's captured carry, law on adds no wire-bound month (" + newBound + " new, " + differ + " differ), and leaves no more unserved, to a part in a thousand ("
                + moreUnserved + " months more)", bound > 0 && newBound == 0 && moreUnserved == 0);
        check("(ii) the plants standing at the run's start alone offer more than the carry (" + firmAtStart + " kW firm against " + carryAtStart + "), and in each of the " + bound
                + " months the peak exceeds the carry in both runs (" + notPast + " not): they are wire-bound with the law or without it", firmAtStart > carryAtStart && notPast == 0);
        check("(iii) the grid is ordered in the first month it is lacked now (lacked in run month " + r.lackedAt + ", ordered in " + r.gridAt + ")", r.lackedAt >= 0 && r.gridAt == r.lackedAt);
        for (String line : r.dues) OUT.println("   due: " + line);
        check("(iv) every promise the law kept during the run (" + r.dues.size() + ") was recorded in a month a plant was placed, or moved there with the wires by another order ("
                + r.duesMoved + " moved, " + r.duesWithoutPlant + " neither); the wires meeting them is section 9's", r.duesWithoutPlant == 0);
    }

    // ------------------------------------------------------------------------------------------------------------------ 4

    static void leftAlone() {
        OUT.println("--- 4 (a) wires that carry the load at the plant's date: the order is not cut and no wires are ordered ---");
        Game g = town("carries", DIESEL);
        BuildingManager bm = g.getBuildingManager();
        AutoBuilder auto = g.getAutoBuilder();
        UtilitiesHandler u = g.getServicesManager().getUtilitiesHandler();
        advanceTo(g, lowestMonth());
        drawPast(g, UNDER_CARRY * u.getFoundingGridKw());
        quietly(() -> { auto.setSlack(0, null); auto.setOn(true, null); });
        BuildAdvice.Suggestion card = powerCard(g);
        BuildAdvice.Ahead p = card == null ? null : card.ahead();
        if (p != null) {
            // Distribution units standing for the peak at the plant's date and a tenth more.
            double need = BuildAdvice.supplyDemand(g, GRID, Map.of(), loadAt(p))[1] * 1.1;
            long units = (long) Math.ceil((need - wires(g)[0]) / (Substations.DISTRIBUTION_MW * 1000));
            if (units > 0) quietly(() -> { bm.addStack(bm.getTemplate(Substations.DISTRIBUTION_ID), units, true); g.getServicesManager().updateServices(); });
            card = powerCard(g);
            p = card == null ? null : card.ahead();
        }
        double wiresAt = p == null ? Double.NaN : wiresShare(g, p), plantsAt = p == null ? Double.NaN : plantsShare(g, p);
        OUT.printf("   the card %s x %d; wires' share at its date %.3f, plants' %.3f%n", card == null ? "none" : card.template().getName(), card == null ? 0 : card.count(), wiresAt, plantsAt);
        check("fixture: the plants are short at the plant's date (" + plantsAt + ") and the wires carry the load there (" + wiresAt + ")", card != null && plantsAt < 1 && wiresAt >= 1);
        if (card == null) return;
        quietly(() -> auto.pass(g));
        AutoBuilder.Step power = null;
        boolean grid = false;
        for (AutoBuilder.Step s : auto.steps()) {
            if (s.measure().equals(POWER) && power == null) power = s;
            if (s.measure().equals(GRID) && s.ordered() > 0) grid = true;
        }
        OUT.println("   the pass: the plant " + (power == null ? "no step" : power.outcome() + " " + power.ordered() + "/" + power.wanted() + " cut " + power.cut()) + "; any grid order " + grid);
        check("the plants' order is placed whole, not cut for the wires", power != null && power.ordered() > 0 && power.ordered() == power.wanted() && power.cut() != AutoBuilder.Cut.WIRES);
        check("no grid unit is ordered in the pass", !grid);
    }

    /** The one plant section 4 (b)'s spread orders: a farm that displaces the diesels' fuel. */
    static final String WIND = "Wind Farm";

    /** Section 4 (b): the distribution units that stand, so that the wires carry more than the founding grid's plant and the diesels run past it. */
    static final long SPREAD_UNITS = 2;

    /**
     * 4 (b): the town of section 1 (the founding wires short of its peak, Diesel Stations standing well past it) knowing the Wind Farm too, so that
     * the plants on site serve the load at the farm's opening and the one order the planner has is the spread's, wind for the fuel it saves; its
     * builders kept as EssentialWorksCheck.serveGrid keeps them (depots stacked until the output at every post is what it was, and above 0).
     */
    static void spreadLeftAlone() {
        OUT.println("--- 4 (b) an order the plants on site already serve the load for, behind short wires: not cut ---");
        Game g = town("spread", DIESEL, WIND);
        BuildingManager bm = g.getBuildingManager();
        AutoBuilder auto = g.getAutoBuilder();
        UtilitiesHandler u = g.getServicesManager().getUtilitiesHandler();
        double site = Math.max(1, g.getBuildingOutputAtEveryPost());
        advanceTo(g, lowestMonth());
        // Distribution units stand (SPREAD_UNITS of them) so that the diesels run on a good part of the load past the founding grid's own plant (a farm saves fuel only where they do);
        // the draw is HELD_LOAD of the carry today, and past it at the highest season; the diesels stand well past that.
        quietly(() -> { bm.addStack(bm.getTemplate(Substations.DISTRIBUTION_ID), SPREAD_UNITS, true); g.getServicesManager().updateServices(); });
        drawTo(g, HELD_LOAD * wires(g)[0]);
        plantsTo(g, PLANTS_OVER * OVER_CARRY * wires(g)[0], DIESEL);
        quietly(() -> {
            for (int guard = 0; guard < 64 && !(g.getBuildingOutputAtEveryPost() >= site && g.getBuildingOutputAtEveryPost() > 0); guard++)
                bm.addStack(named(g, "Construction Depot"), 1, true);
            auto.setSlack(0, null);
            auto.setOn(true, null);
        });
        BuildAdvice.Suggestion card = powerCard(g);
        BuildAdvice.Ahead p = card == null ? null : card.ahead();
        double wiresAt = p == null ? Double.NaN : wiresShare(g, p), plantsAt = p == null ? Double.NaN : plantsShare(g, p);
        OUT.println("   " + describe(g));
        for (BuildAdvice.Spread s : BuildAdvice.spreads(g, g.getLandManager().getAvailableSqFt(), Set.of()))
            OUT.printf("   the spread weighs %s: saves %.0f a year against %.0f (net %.0f)%n", s.template().getName(), s.saved(), s.cost(), s.net());
        OUT.printf("   the card %s x %d; wires' share at its date %.3f, plants' %.3f%n", card == null ? "none" : card.template().getName(), card == null ? 0 : card.count(), wiresAt, plantsAt);
        check("fixture: the card is the Wind Farm, the plants serve the load at its date (" + plantsAt + ") and the wires are short of it (" + wiresAt + ")",
                card != null && WIND.equals(card.template().getName()) && plantsAt >= 1 && wiresAt < 1);
        if (card == null) return;
        long count = card.count();
        quietly(() -> auto.pass(g));
        AutoBuilder.Step power = null;
        for (AutoBuilder.Step s : auto.steps()) if (s.measure().equals(POWER) && power == null) power = s;
        OUT.println("   the pass: the plant " + (power == null ? "no step" : power.outcome() + " " + power.ordered() + "/" + power.wanted() + " " + power.building() + " cut " + power.cut()));
        for (String h : auto.held()) OUT.println("   held: " + (h.length() > 200 ? h.substring(0, 200) : h));
        check("the spread's order is placed whole, not cut for the wires (" + (power == null ? "none" : power.ordered() + " of " + count + ", cut " + power.cut()) + ")",
                power != null && power.ordered() == count && power.cut() != AutoBuilder.Cut.WIRES);
    }

    // ------------------------------------------------------------------------------------------------------------------ 5

    /** Section 5: the town's draw as a share of the founding wires', the ahead windows' months, and their growth and slack. */
    static final double SEASON_DRAW = .5;
    static final double[] WINDOWS = {3, 8, 14, 20, 30, 45};
    static final double WINDOW_K = 1.07, WINDOW_SLACK = .1;

    static void season() {
        OUT.println("--- 5. the grid's peak at its date and latitude ---");
        Game g = city("season", 1);
        UtilitiesHandler u = g.getServicesManager().getUtilitiesHandler();
        double[] lat = {45};
        u.setPlace(() -> lat[0], () -> true);
        drawPast(g, SEASON_DRAW * u.getFoundingGridKw());
        double[] lats = {45, -35, Double.NaN};
        int cases = 0, nowRed = 0, windowRed = 0, aboveRed = 0, southDiffers = 0, southNow = 0, above = 0;
        BuildAdvice.Ahead far = new BuildAdvice.Ahead(24, WINDOW_K, WINDOW_SLACK);
        for (int i = 0; i < 12; i++) {
            for (double l : lats) {
                lat[0] = l;
                double c = u.getConsumption();
                int calendar = CityCalendar.monthOfYear(g.getMonth());
                double drawNow = c + WorksValue.pendingPowerLoad(g, 0);
                double read = BuildAdvice.supplyDemand(g, GRID, Map.of(), BuildAdvice.NOW)[1];
                double want = Substations.peak(drawNow, PowerDispatch.season(calendar, l));
                cases++;
                if (read != want) nowRed++;
                if (l < 0 && Substations.peak(drawNow, PowerDispatch.season(calendar)) != want) { southDiffers++; if (read == want) southNow++; }
                for (double months : WINDOWS) {
                    BuildAdvice.Ahead p = new BuildAdvice.Ahead(months, WINDOW_K, WINDOW_SLACK);
                    double draw = p.scale() * c + WorksValue.pendingPowerLoad(g, months);
                    if (!near(BuildAdvice.supplyDemand(g, GRID, Map.of(), p)[1], Substations.peak(draw, windowSeason(g, months, l)), 1e-12)) windowRed++;
                    cases++;
                }
                double drawFar = far.scale() * c + WorksValue.pendingPowerLoad(g, far.months());
                double present = Substations.peak(drawFar, PowerDispatch.season(calendar, l));
                if (PowerDispatch.season(calendar, l) < PowerDispatch.season(PowerDispatch.peakMonth())) {
                    above++;
                    if (!(BuildAdvice.supplyDemand(g, GRID, Map.of(), far)[1] > present)) aboveRed++;
                }
            }
            quietly(() -> g.simulateMonths(1));
        }
        OUT.printf("   %d readings over 12 months and 3 latitudes; NOW off %d, windows off %d; the south's month differs from the north's in %d of 12 (read right in %d); above the present month %d, not above %d%n",
                cases, nowRed, windowRed, southDiffers, southNow, above, aboveRed);
        check("fixture: the town draws (" + u.getConsumption() + " kW) and the south's month differs from the north's in some months (" + southDiffers + ")", u.getConsumption() > 0 && southDiffers >= 6);
        check("NOW reads the dispatch's own month at the latitude exactly, at 45, -35 and NaN, in every month of the year", nowRed == 0);
        check("...which for -35 is not the north's month in the " + southDiffers + " months they differ (" + southNow + " read right)", southNow == southDiffers);
        check("a future date reads the highest season over its opening to its horizon, for " + WINDOWS.length + " windows, 3 latitudes and 12 months", windowRed == 0);
        check("a window holding the year's highest month reads above the present month's season (" + above + " cases, " + aboveRed + " not)", above >= 24 && aboveRed == 0);
    }

    // ------------------------------------------------------------------------------------------------------------------ 6

    /** The power plants standing, for the runs' months. */
    static long plantsStanding(Game g) {
        long stand = 0;
        for (BuildingsTemplate t : g.getBuildingManager().getTemplates()) if (POWER.serves(t)) stand += g.getBuildingManager().getQuantity(t.getId());
        return stand;
    }

    /** The steps of the last pass that are the grid's or the power's, for the log: measure, ordered of wanted, and what cut them. */
    static String said(AutoBuilder auto) {
        StringBuilder out = new StringBuilder();
        for (AutoBuilder.Step s : auto.steps())
            if (s.measure().equals(GRID) || s.measure().equals(POWER)) out.append(' ').append(s.measure().label()).append(':').append(s.ordered()).append('/').append(s.wanted()).append(':').append(s.cut());
        return out.toString();
    }

    static void searched() {
        OUT.println("--- 6. the allowance is a search: choose the greatest physically feasible count ---");
        Game g = heldTown(true);
        BuildAdvice.Suggestion card = powerCard(g);
        check("fixture: the town has a power card of several units behind wires short at its date", card != null && card.ahead() != null && card.count() > 1);
        if (card == null || card.ahead() == null) return;
        Frontier f = new Frontier(g, card, true, false);
        long least = f.least(), allowedAbove = 0;
        StringBuilder row = new StringBuilder();
        for (long n = 1; n <= card.count(); n++) {
            boolean ok = f.allows(n);
            row.append(ok ? '+' : '-');
            if (n > least && ok) allowedAbove++;
        }
        OUT.println("   allowed by count 1.." + card.count() + ": " + row + " (least " + least + ")");
        check("the greatest feasible count is positive, cuts the card, and the final guard chooses it", least >= 1 && least < card.count() && allowedAbove == 0 && finalWires(g, card, card.count()) == least);
    }

    // ------------------------------------------------------------------------------------------------------------------ 7

    /** The ask for a plant, open and funded: its bond has raised the order's cost and a tenth more (AskProceedsCheck's ask()), opened six months ago. */
    static AutoBuilder.OpenAsk fundedAsk(Game g, BuildAdvice.Suggestion card) {
        AutoBuilder.OpenAsk a = new AutoBuilder.OpenAsk();
        a.measure = POWER.label();
        a.building = card.template().getName();
        a.templateId = card.template().getId();
        a.paving = card.paving();
        a.count = card.count();
        a.cost = AutoBuilder.total(g, card, card.count()) + AutoBuilder.groundFor(g, card.template(), card.count()).cash();
        a.raised = 1.1 * a.cost;
        a.toRaise = 0;
        a.month = g.getMonth() - 6;
        return a;
    }

    /** The ask open on the city's books, the pass its next one. */
    static void open(Game g, AutoBuilder.OpenAsk ask) {
        AutoBuilder auto = g.getAutoBuilder();
        quietly(() -> {
            AutoBuilder.State state = auto.toState();
            state.on = true;
            state.asks = new ArrayList<>(List.of(ask));
            auto.restore(state);
        });
    }

    /** The index of the first step of the last pass that is `m`'s (and ordered some, if `ordering`); -1 for none. */
    static int stepOf(AutoBuilder auto, BuildAdvice.Measure m, boolean ordering) {
        int at = 0;
        for (AutoBuilder.Step s : auto.steps()) {
            if (s.measure().equals(m) && (!ordering || s.ordered() > 0)) return at;
            at++;
        }
        return -1;
    }

    static void reoffered() {
        OUT.println("--- 7. a funded ask is placed through the wires too: the wires ordered first, the plants cut to the count they allow, or held with the ask's line ---");
        // (a) the builders ample: the wires short of the plant's date are ordered by the pass before the ask's plant is placed.
        Game g = orderTown("reoffer");
        AutoBuilder auto = g.getAutoBuilder();
        BuildAdvice.Suggestion card = powerCard(g);
        BuildAdvice.Ahead p = card == null ? null : card.ahead();
        double wiresAt = p == null ? Double.NaN : wiresShare(g, p), plantsAt = p == null ? Double.NaN : plantsShare(g, p);
        check("(a) fixture: the plants are short at the plant's opening (" + plantsAt + ") and the wires short of the load there (" + wiresAt + "), with no grid unit on order",
                card != null && plantsAt < 1 && wiresAt < 1 && BuildAdvice.units(BuildAdvice.onSite(g, GRID)) == 0);
        if (card == null) return;
        AutoBuilder.OpenAsk ask = fundedAsk(g, card);
        open(g, ask);
        quietly(() -> auto.pass(g));
        int grid = stepOf(auto, GRID, true), power = stepOf(auto, POWER, true);
        OUT.println("   (a) the pass:" + said(auto) + "; wires' share at the card's date after it " + wiresShare(g, p));
        check("(a) the pass orders the wires (step " + grid + ") before the ask's plant (step " + power + ")", grid >= 0 && power >= 0 && grid < power);
        check("...the ask is placed and closed, and the wires then carry the load at the plant's date (" + wiresShare(g, p) + ")", auto.askFor(POWER) == null && wiresShare(g, p) >= 1);
        // (b) the wires held by a protected completion: the ask's plant is cut to the frontier's count, the wires' step run first and held.
        Game h = heldTown(true);
        AutoBuilder cutAuto = h.getAutoBuilder();
        BuildAdvice.Suggestion cutCard = powerCard(h);
        long least = cutCard == null ? 0 : frontierLeast(h, cutCard);
        check("(b) fixture: the ask is for " + (cutCard == null ? 0 : cutCard.count()) + " units, the wires allow " + least, cutCard != null && least >= 1 && least < cutCard.count());
        if (cutCard == null) return;
        open(h, fundedAsk(h, cutCard));
        quietly(() -> cutAuto.pass(h));
        int cutGrid = stepOf(cutAuto, GRID, false), cutPower = stepOf(cutAuto, POWER, true);
        AutoBuilder.Step planted = cutPower < 0 ? null : cutAuto.steps().get(cutPower);
        OUT.println("   (b) the pass:" + said(cutAuto));
        check("(b) the wires' step runs before the plant is placed and is held by the builders (step " + cutGrid + " before step " + cutPower + ")",
                cutGrid >= 0 && cutGrid < cutPower && cutAuto.steps().get(cutGrid).ordered() == 0 && cutAuto.steps().get(cutGrid).cut() == AutoBuilder.Cut.BUILDERS);
        check("...the plant is placed cut WIRES to the frontier's count (" + (planted == null ? "none" : planted.ordered() + " of " + planted.wanted() + ", cut " + planted.cut()) + "; " + least + ") and its ask closed",
                planted != null && planted.cut() == AutoBuilder.Cut.WIRES && planted.ordered() == least && cutAuto.askFor(POWER) == null);
        // (c) the plants on site already serve all the wires will carry: the ask is held whole with its own line, open, what it raised unchanged.
        Game k = heldTown(false);
        AutoBuilder heldAuto = k.getAutoBuilder();
        BuildAdvice.Suggestion heldCard = powerCard(k);
        if (heldCard == null) { check("(c) fixture: a power card", false); return; }
        long none = frontierLeast(k, heldCard);
        AutoBuilder.OpenAsk own = fundedAsk(k, heldCard);
        double raised = own.raised;
        open(k, own);
        quietly(() -> heldAuto.pass(k));
        int heldPower = stepOf(heldAuto, POWER, false);
        AutoBuilder.Step heldStep = heldPower < 0 ? null : heldAuto.steps().get(heldPower);
        boolean line = heldAuto.held().stream().anyMatch(s -> s.startsWith(POWER.label() + ": the ask for " + heldCard.count() + " " + heldCard.template().getName() + " has ")
                && s.contains("raised; the plants standing and on site already serve all the load the wires will carry by its opening, and the wires to carry more could not be ordered with it."));
        OUT.println("   (c) the pass:" + said(heldAuto));
        for (String s : heldAuto.held()) OUT.println("   held: " + (s.length() > 240 ? s.substring(0, 240) : s));
        check("(c) the plants are held whole (" + (heldStep == null ? "no step" : heldStep.ordered() + " of " + heldStep.wanted() + ", cut " + heldStep.cut()) + "; the frontier allows " + none
                + ") with the ask's line, the ask open and what it raised unchanged (" + (heldAuto.askFor(POWER) == null ? "closed" : heldAuto.askFor(POWER).raised()) + " of " + raised + ")",
                none == 0 && heldStep != null && heldStep.ordered() == 0 && heldStep.cut() == AutoBuilder.Cut.WIRES && line && heldAuto.askFor(POWER) != null && heldAuto.askFor(POWER).raised() == raised);
    }

    // ------------------------------------------------------------------------------------------------------------------ 8

    /** Sections 8, 9: the distribution units ordered before the pass (8: so many that the first of them opens after the plant; 9: few, so that it opens before). */
    static final long FRONTIER_UNITS = 2, PROMISE_UNITS = 3;

    /**
     * The town of sections 8 and 9: the Small Steam Station the one plant known, the founding wires with a peak that passes them at the year's high season,
     * `units` distribution units ordered through the game's own build path, the automatic builder on at slack 0 (and so no unit standing).
     */
    static Game wiresTown(String label, long units) { return wiresTown(label, units, UNDER_CARRY); }

    /** wiresTown() with the town's peak today at `share` of the founding wires' carry. */
    static Game wiresTown(String label, long units, double share) {
        Game g = town(label, STEAM);
        advanceTo(g, lowestMonth());
        drawPast(g, share * g.getServicesManager().getUtilitiesHandler().getFoundingGridKw());
        quietly(() -> {
            if (units > 0) g.buildStack(g.getBuildingManager().getTemplate(Substations.DISTRIBUTION_ID), units, false);
            g.getAutoBuilder().setSlack(0, null);
            g.getAutoBuilder().setOn(true, null);
        });
        return g;
    }

    /** The months from the plants' opening (the first run month with more plants standing than at the start) to the wires' (the first with more grid units), and the kW-months the plants offered past the carry in them. */
    static double idleBefore(Delivery d, long plants0, long grid0, double carry, int[] bounds) {
        bounds[0] = bounds[1] = -1;
        for (int i = 0; i < d.standing.size(); i++) {
            if (bounds[0] < 0 && d.standing.get(i) > plants0) bounds[0] = i;
            if (bounds[1] < 0 && d.gridStanding.get(i) > grid0) bounds[1] = i;
        }
        double idle = 0;
        if (bounds[0] >= 0 && bounds[1] > bounds[0]) for (int i = bounds[0]; i < bounds[1]; i++) idle += Math.max(0, d.offeredBy.get(i) - carry);
        return idle;
    }

    /** Section 8: the months run, the law on and off. */
    static final int FRONTIER_MONTHS = 36;

    static void frontier() {
        OUT.println("--- 8. the frontier: wires that carry the load at the plant's date and not in the months before ---");
        Game g = wiresTown("frontier", FRONTIER_UNITS);
        AutoBuilder auto = g.getAutoBuilder();
        BuildAdvice.Suggestion card = powerCard(g);
        BuildAdvice.Ahead p = card == null ? null : card.ahead();
        if (card == null || p == null) { check("fixture: the town has a power card", false); return; }
        Frontier all = new Frontier(g, card, true, false), dateOnly = new Frontier(g, card, false, false);
        long least = all.least(), atDate = dateOnly.least();
        double lead = AutoBuilder.wait(g, card, Math.max(1, least));
        int wiresOpen = openMonth(g, building(g, GRID, false), 1, card.template(), least, 80);
        int short_ = 0;
        for (double d : all.dates(least)) if (!all.exempt(d) && all.wires(least, d) < 1) short_++;
        OUT.printf("   the card %s x %d, least %d (date alone %d): opens in %.1f months of its date %.1f; the first grid unit opens in month %d; wires short in %d of %d months%n",
                card.template().getName(), card.count(), least, atDate, lead, p.months(), wiresOpen, short_, all.dates(least).size());
        check("fixture: the plant opens (" + lead + ") well before its date (" + p.months() + ") and the first grid unit on site opens between the two (month " + wiresOpen + ")",
                lead + 3 <= p.months() && wiresOpen > lead && wiresOpen < p.months());
        check("fixture: at its date the wires carry the load (" + all.wires(least, p.months()) + ") and in " + short_ + " months before it they do not, the plants on site serving none of it",
                all.wires(least, p.months()) >= 1 && short_ >= 1);
        check("fixture: the date alone would allow more (" + atDate + ") than the frontier (" + least + ")", atDate > least);
        long before = plantsStanding(g), units = gridUnits(g);
        double carry = Substations.costs(g).carryKw();
        quietly(() -> auto.pass(g));
        AutoBuilder.Step power = null;
        for (AutoBuilder.Step s : auto.steps()) if (s.measure().equals(POWER) && power == null) power = s;
        OUT.println("   the pass:" + said(auto));
        check("the order is cut WIRES to the frontier's count (" + (power == null ? "none" : power.ordered() + " of " + power.wanted() + ", cut " + power.cut()) + "; " + least + ")",
                power != null && power.cut() == AutoBuilder.Cut.WIRES && power.ordered() == least);
        // The months run, with the law on and with it off: the plants' orders open before the wires, and what they offer past the carry in the months between is what
        // the wires' opening leaves idle (a month the founding plants alone offer the carry; the first plant past it is wire-bound if the peak passes it, with the
        // law or without it). The law's cut leaves less of it idle than 0.9.218's builder does.
        Delivery on = new Delivery("on"), off = new Delivery("off");
        on.passed(g);
        Run r = run(g, null, FRONTIER_MONTHS, on, true);
        Game h = wiresTown("frontier-off", FRONTIER_UNITS);
        long before2 = plantsStanding(h), units2 = gridUnits(h), offFirst;
        AutoBuilder.wiresOffForTest = true;
        try {
            quietly(() -> h.getAutoBuilder().pass(h));
            off.passed(h);
            offFirst = stepOf(h.getAutoBuilder(), POWER, true) < 0 ? 0 : h.getAutoBuilder().steps().get(stepOf(h.getAutoBuilder(), POWER, true)).ordered();
            run(h, null, FRONTIER_MONTHS, off, true);
        } finally { AutoBuilder.wiresOffForTest = false; }
        int[] a = new int[2], b = new int[2];
        double idleOn = idleBefore(on, before, units, carry, a), idleOff = idleBefore(off, before2, units2, carry, b);
        OUT.printf("   %d months run: law on orders %d plant units, the plants open in month %d and the wires in month %d, %.0f kW-months offered past the carry between, %d wire-bound; law off %d units, months %d and %d, %.0f kW-months, %d wire-bound%n",
                r.months, on.plantUnits, a[0], a[1], idleOn, on.wireBound, off.plantUnits, b[0], b[1], idleOff, off.wireBound);
        check("fixture: law off actually opens plants before its wires, and law on still commissions positive plants and wires within the same run",
                b[0] >= 0 && b[1] > b[0] && idleOff > 0 && a[0] >= 0 && a[1] >= 0 && on.plantUnits > 0);
        check("from the plants' opening to the wires' the law's cut leaves less offered past the carry than the date alone's (0.9.218's) order does (" + idleOn + " against " + idleOff + " kW-months)",
                b[1] > b[0] && idleOn < idleOff);
        check("...the first pass ordering fewer plant units (" + power.ordered() + " against " + offFirst + ")", power.ordered() < offFirst);
    }

    /** Section 8 (b): the town's peak today, as a share of the founding wires' carry: high, so that the plant's months start soon after it is ordered. */
    static final double CASH_DRAW = .97;

    /** Section 8 (b): the plant units the money pays for, fewer than the card, so that they open sooner. */
    static final long CASH_UNITS = 2;

    /**
     * A full batch's crew share changes its first unit's month, so feasible counts need not be contiguous.
     * The unchanged four queues compare every final cut against separately placed queues, then the original
     * cash fixture checks its own FIRST/LAST openings and the final count left by the actual available money.
     */
    static long finalWires(Game g, BuildAdvice.Suggestion card, long count) {
        try {
            java.lang.reflect.Method method = AutoBuilder.class.getDeclaredMethod("wiresFinal", Game.class, BuildAdvice.Suggestion.class, long.class);
            method.setAccessible(true);
            return (long) method.invoke(g.getAutoBuilder(), g, card, count);
        } catch (ReflectiveOperationException ex) { throw new AssertionError(ex); }
    }

    static void frontierRange() {
        OUT.println("--- 8 (c) a deep terminal-date exclusion against complete, separately placed queues ---");
        Game g = wiresTown("frontier-range", 0, 1.12);
        BuildingsTemplate plant = named(g, STEAM);
        BuildingManager bm = g.getBuildingManager();
        quietly(() -> bm.addStack(named(g, "Construction Depot"), 50, true));
        g.getLandManager().setOwnedSqFt(500_000_000);
        long cap = 128;
        BuildAdvice.Ahead at = new BuildAdvice.Ahead(48, 1, 0);
        BuildAdvice.Suggestion card = new BuildAdvice.Suggestion(null, POWER, plant, cap, 0, 0, 0, 0,
                0, false, false, 0, 0, 0, at, 0, 0, 0, 0, null, 0, null, 0, false, null, null);
        Frontier oracle = new Frontier(g, card, true, false);
        long best = 0, mismatches = 0;
        for (long count = 1; count <= cap; count++) {
            if (oracle.allows(count)) best = count;
            if ((count <= 20 || count == 64 || count == 96 || count == cap) && finalWires(g, card, count) != best)
                mismatches++;
        }
        AutoBuilder.WireWork work = g.getAutoBuilder().wireWork(g, card, cap);
        long before = cap - best + (best > 0 ? 1 : 0);
        OUT.printf("   terminal date %.0f, builders %.0f, terminal shares %.5f wires, %.5f power; old exact candidates %d, %s%n",
                at.months(), oracle.output, oracle.wires(0, at.months()), plantsShare(g, at), before, work);
        check("every small cap and the deeper caps return the exhaustive placed-queue answer", mismatches == 0 && work.allowed() == best);
        check("the same terminal date excludes a native suffix before the exact checks of the remaining candidates",
                before > 100 && work.excluded() > 100 && work.exactCandidates() < 12 && work.rangeChecks() < 12);
    }

    static void frontierCut() {
        OUT.println("--- 8 (b) the count a later cut leaves is read from its own commissioning: fewer open sooner, and no sooner than its wires allow ---");
        Game cashTown = null;
        for (double slack : new double[] {AutoBuilder.SLACK_MOST, 0}) for (long units : new long[] {FRONTIER_UNITS, PROMISE_UNITS}) {
            Game town = wiresTown("frontier-cut", units, CASH_DRAW);
            quietly(() -> town.getAutoBuilder().setSlack(slack, null));
            BuildAdvice.Suggestion c = powerCard(town);
            if (c == null || c.ahead() == null) { check("cut: fixture: the town has a power card (reserve " + slack + ", " + units + " units on order)", false); continue; }
            Frontier fr = new Frontier(town, c, true, false);
            StringBuilder by = new StringBuilder();
            long last = 0, gaps = 0;
            for (long m = 1; m <= c.count(); m++) {
                boolean yes = fr.allows(m);
                if (yes && m > last + 1) gaps++;
                if (yes) last = m;
                by.append(String.format(" %d:%s@%.1f", m, yes ? "y" : "n", AutoBuilder.wait(town, c, m)));
            }
            OUT.printf("   cut: reserve %.2f, %d units on order: the card %s x %d, its date %.1f; allowed by count, opening in:%s%n", slack, units, c.template().getName(), c.count(), c.ahead().months(), by);
            long mismatches = 0, expected = 0;
            for (long cut = 1; cut <= c.count(); cut++) {
                if (fr.allows(cut)) expected = cut;
                if (finalWires(town, c, cut) != expected) mismatches++;
            }
            check("cut: every final count returns the greatest physically feasible count at or below it (reserve " + slack + ", " + units + " units on order, " + mismatches + " mismatches; " + gaps + " gaps)", mismatches == 0);
            if (cashTown == null && units == FRONTIER_UNITS && slack == AutoBuilder.SLACK_MOST) cashTown = town;
        }
        if (cashTown == null) return;
        Game g = cashTown;
        AutoBuilder auto = g.getAutoBuilder();
        BuildAdvice.Suggestion card = powerCard(g);
        Frontier f = new Frontier(g, card, true, false);
        long paid = Math.min(CASH_UNITS, card.count() - 1), allowedPaid = 0;
        for (long m = paid; m >= 1 && allowedPaid == 0; m--) if (f.allows(m)) allowedPaid = m;
        double leadWhole = AutoBuilder.wait(g, card, card.count()), leadPaid = AutoBuilder.wait(g, card, paid), window = Math.floor(card.ahead().months()) - 11;
        OUT.printf("   cash: the card x %d opens in %.1f months, %d of it in %.1f, its date %.1f (11 months before it, %.0f); the frontier allows %d of the %d%n", card.count(), leadWhole, paid, leadPaid,
                card.ahead().months(), window, allowedPaid, paid);
        double firstWhole = f.prefix(card.count(), card.template(), 1), firstPaid = f.prefix(paid, card.template(), 1);
        check("cash: fixture: the same full batch's FIRST unit opens before its LAST, and a cash cut changes the actual commissioning schedule before date less 11 months",
                firstWhole < leadWhole && firstWhole < window && firstPaid < leadPaid && firstPaid < window && paid < card.count());
        // The money: cash for `paid` of them over the builder's reserve, and nothing borrowed (the limit at 0, cash anyway on).
        double lo = AutoBuilder.total(g, card, paid), hi = AutoBuilder.total(g, card, paid + 1);
        quietly(() -> {
            auto.setDebtLimit(0, null);
            auto.setCashAnyway(true, null);
            for (int i = 0; i < 4; i++) g.setCashForTest(g.getCash() + (lo + hi) / 2 - AutoBuilder.spendable(g));
        });
        OUT.printf("   cash: spendable %.0f, %d of them cost %.0f and %d cost %.0f%n", AutoBuilder.spendable(g), paid, lo, paid + 1, hi);
        check("cash: fixture: the cash pays for " + paid + " and not " + (paid + 1), AutoBuilder.spendable(g) >= lo && AutoBuilder.spendable(g) < hi);
        double cashBefore = g.getCash(), principalBefore = g.getDebtManager().getAllPrincipal();
        long rawBefore = BuildAdvice.units(BuildAdvice.onSite(g, POWER));
        quietly(() -> auto.pass(g));
        OUT.println("   cash: the pass:" + said(auto));
        int at = stepOf(auto, POWER, false);
        AutoBuilder.Step s = at < 0 ? null : auto.steps().get(at);
        check("cash: the plant is ordered no more than its wires allow from the commissioning of the count ordered (" + (s == null ? "no step" : s.ordered() + " of " + s.wanted() + ", cut " + s.cut())
                + "; allowed " + allowedPaid + " of the " + paid + " the money pays for)", s != null && s.ordered() == 0 && s.cut() == AutoBuilder.Cut.WIRES && allowedPaid == 0);
        check("cash: the actual wire hold leaves cash, principal and physical pending units unchanged", cashBefore == g.getCash()
                && principalBefore == g.getDebtManager().getAllPrincipal()
                && rawBefore == BuildAdvice.units(BuildAdvice.onSite(g, POWER)));
    }

    // ------------------------------------------------------------------------------------------------------------------ 9

    /** The grid's carry, kW, with `open` of its units on site open as well as those standing: the founding wires and the units (Substations.carryKw(), the harness's own count). */
    static double carryWith(Game g, Map<BuildingsTemplate, Long> open) {
        BuildingManager bm = g.getBuildingManager();
        long sub = bm.getQuantity(Substations.ID), dist = bm.getQuantity(Substations.DISTRIBUTION_ID);
        for (Map.Entry<BuildingsTemplate, Long> e : open.entrySet()) {
            if (e.getKey().getId() == Substations.ID) sub += e.getValue();
            if (e.getKey().getId() == Substations.DISTRIBUTION_ID) dist += e.getValue();
        }
        return Substations.carryKw(g.getServicesManager().getUtilitiesHandler().getFoundingGridKw(), sub, dist);
    }

    /** The carry one more distribution unit than stands would give: the wires' next unit. */
    static double nextUnitKw(Game g) { return carryWith(g, Map.of(g.getBuildingManager().getTemplate(Substations.DISTRIBUTION_ID), 1L)); }

    /** The grid's carry `months` from now: its units on site open by then as the frontier reads them (WorksValue.openByAfter()), with `n` of `t` on the crews (none: t null). */
    static double carryBy(Game g, double months, BuildingsTemplate t, long n) {
        return carryWith(g, WorksValue.openByAfter(g, building(g, GRID, false), months, t, n, t == null || n < 1 ? 0 : orderPoints(g, t, n)));
    }

    /** The first whole month carrying kw, from every physical pending unit's quoted opening event. */
    static int monthsToCarry(Game g, double kw, BuildingsTemplate t, long n) {
        if (carryWith(g, Map.of()) >= kw - 1e-3) return 0;
        Map<BuildingsTemplate, Long> grid = building(g, GRID, false);
        if (carryWith(g, grid) < kw - 1e-3) return -1;
        BuildingManager queue = queueCopy(g);
        if (t != null && n > 0) {
            Game.BuildQuote quote = g.quoteBuild(t, n);
            queue.addStack(t, n, false, quote.fitout());
            queue.addPreparation(t, quote.prepPoints + quote.worksPoints + quote.bridgePoints + quote.deepWaterPoints);
            queue.getStack(t).bookContract("City", 1, quote.total, 0, 0);
        }
        double output = g.getBuildingOutputAtEveryPost();
        java.util.TreeSet<Integer> events = new java.util.TreeSet<>();
        Map<BuildingsTemplate, List<Double>> quotes = new LinkedHashMap<>();
        for (Map.Entry<BuildingsTemplate, Long> e : grid.entrySet()) {
            List<Double> dates = new ArrayList<>();
            for (long unit = 1; unit <= e.getValue(); unit++) {
                double when = Math.max(queue.siteUnitMonths(e.getKey(), unit, output), queue.abroadUnitFloor(e.getKey(), unit));
                dates.add(when);
                if (Double.isFinite(when) && when >= 0 && when <= Integer.MAX_VALUE) events.add((int) Math.ceil(when));
            }
            quotes.put(e.getKey(), dates);
        }
        for (int month : events) {
            Map<BuildingsTemplate, Long> opened = new LinkedHashMap<>();
            for (Map.Entry<BuildingsTemplate, List<Double>> e : quotes.entrySet()) {
                long count = 0;
                for (double date : e.getValue()) { if (date <= month) count++; else break; }
                if (count > 0) opened.put(e.getKey(), count);
            }
            if (carryWith(g, opened) >= kw - 1e-3) return month;
        }
        return -1;
    }

    /**
     * Whether the guard holds `n` of `t` for the promises the builder keeps (AutoBuilder.wiresDelayed(), read from outside): a carry the queue reads by its
     * month that the order would leave short, or one read short already that it would reach later still.
     */
    static boolean breaks(Game g, BuildingsTemplate t, long n) {
        for (Map.Entry<Double, Double> e : g.getAutoBuilder().wiresPromised().entrySet()) {
            double months = e.getKey() - g.getMonth(), kw = e.getValue();
            if (carryBy(g, months, null, 0) >= kw - 1e-3) {
                if (carryBy(g, months, t, n) < kw - 1e-3) return true;
            } else {
                int was = monthsToCarry(g, kw, null, 0), with = monthsToCarry(g, kw, t, n);
                if (was >= 0 && (with < 0 || with > was)) return true;
            }
        }
        return false;
    }

    /** Whether the queue reads some promise's carry short by its month, no order of the plant's on the crews. */
    static boolean anyLate(Game g) {
        for (Map.Entry<Double, Double> e : g.getAutoBuilder().wiresPromised().entrySet())
            if (carryBy(g, e.getKey() - g.getMonth(), null, 0) < e.getValue() - 1e-3) return true;
        return false;
    }

    /**
     * What the builder should keep for a plant just placed in a town that kept nothing before, relying on `relied` (Frontier.relied(), months from `month0`):
     * each month absolute where the queue, the plant now on the crews, reads the wires carrying it by then; a month whose carry an earlier one asks as much of
     * dropped (the carry only grows as units open).
     */
    static java.util.TreeMap<Double, Double> kept(Game g, int month0, java.util.TreeMap<Double, Double> relied) {
        java.util.TreeMap<Double, Double> k = new java.util.TreeMap<>();
        double most = Double.NEGATIVE_INFINITY;
        for (Map.Entry<Double, Double> e : relied.entrySet())
            if (carryBy(g, e.getKey(), null, 0) >= e.getValue() - 1e-3 && e.getValue() > most + 1e-3) { k.put(month0 + e.getKey(), e.getValue()); most = e.getValue(); }
        return k;
    }

    /** Whether two promise maps hold the same months with the same carry (to a watt). */
    static boolean same(Map<Double, Double> a, Map<Double, Double> b) {
        if (!a.keySet().equals(b.keySet())) return false;
        for (Map.Entry<Double, Double> e : a.entrySet()) if (Math.abs(e.getValue() - b.get(e.getKey())) > 1e-3) return false;
        return true;
    }

    /** A promise map for the log: month and MW. */
    static String promised(Map<Double, Double> m) {
        StringBuilder b = new StringBuilder("{");
        for (Map.Entry<Double, Double> e : m.entrySet()) b.append(b.length() > 1 ? ", " : "").append(String.format("m%.1f: %.2f MW", e.getKey(), e.getValue() / 1000));
        return b.append('}').toString();
    }

    static final String PROMISE_WORDS = "waits to preserve the opening of the wires Power's plants were ordered with";

    /**
     * While a promise stands, the town's draw grows until the pass would place an order the wires allow that the guard holds (breaks(): one unit of it leaves a
     * promised carry short by its month); then the pass holds it. `counter`: the first order the guard lets through whole is placed on the way.
     */
    static void noOutputHeld(Game g, String what) {
        AutoBuilder auto = g.getAutoBuilder();
        BuildAdvice.Suggestion current = powerCard(g);
        check(what + "fixture: a current positive real power card exists, but the builders have zero site output",
                current != null && current.count() > 0 && g.getBuildingOutputAtEveryPost() == 0);
        double cash = g.getCash(), principal = g.getDebtManager().getAllPrincipal();
        Map<BuildingsTemplate, Long> power = BuildAdvice.onSite(g, POWER), grid = BuildAdvice.onSite(g, GRID);
        java.util.TreeMap<Double, Double> promised = new java.util.TreeMap<>(auto.wiresPromised());
        quietly(() -> auto.pass(g));
        int at = stepOf(auto, POWER, false);
        AutoBuilder.Step step = at < 0 ? null : auto.steps().get(at);
        OUT.println("   " + what + "zero site output:" + said(auto) + "; " + auto.held());
        check(what + "the real zero-output order is held BUILDERS with its actual reason, not relabelled as a wire hold",
                step != null && step.ordered() == 0 && step.cut() == AutoBuilder.Cut.BUILDERS
                        && auto.held().stream().anyMatch(h -> h.startsWith(POWER.label() + ":") && h.contains("no site output")));
        check(what + "the hold pays for no order, changes no cash, principal or physical pending units, and invents no wire promise",
                auto.steps().stream().noneMatch(x -> x.ordered() > 0) && cash == g.getCash()
                        && principal == g.getDebtManager().getAllPrincipal() && power.equals(BuildAdvice.onSite(g, POWER))
                        && grid.equals(BuildAdvice.onSite(g, GRID)) && same(promised, auto.wiresPromised()));
    }

    static void heavyHeld(Game g, String what, boolean counter) {
        AutoBuilder auto = g.getAutoBuilder();
        check(what + "fixture: the queue reads the wires carrying every promise by its month before any order (" + promised(auto.wiresPromised()) + ")", !anyLate(g));
        BuildAdvice.Suggestion heavy = null, wireHeld = null;
        boolean counterDone = !counter;
        double peak0 = wires(g)[1];
        for (double more = 1.05; more <= 3.0 && heavy == null; more += .1) {
            drawPast(g, more * peak0);
            BuildAdvice.Suggestion c = powerCard(g);
            if (c == null || c.ahead() == null) continue;
            long allowed = Math.min(c.count(), new Frontier(g, c, true, false).least());
            if (allowed < 1) {
                if (breaks(g, c.template(), 1)) wireHeld = c;
                continue;
            }
            if (breaks(g, c.template(), 1)) heavy = c;
            else if (!counterDone && !breaks(g, c.template(), allowed)) {
                counterDone = true;
                if (g.getBuildingOutputAtEveryPost() == 0) noOutputHeld(g, what + "counter: ");
                else {
                    quietly(() -> auto.pass(g));
                    int at = stepOf(auto, POWER, false);
                    AutoBuilder.Step step = at < 0 ? null : auto.steps().get(at);
                    boolean line = auto.held().stream().anyMatch(h -> h.contains(PROMISE_WORDS));
                    check(what + "with positive crews the order that leaves every promised carry by its month is placed",
                            step != null && step.ordered() == allowed && step.cut() != AutoBuilder.Cut.BUILDERS && !line);
                }
            }
        }
        if (heavy == null && wireHeld != null) {
            // The earlier card belongs to an earlier draw. Judge the current real state, preserving the original second pass.
            noOutputHeld(g, what + "after the unchanged growth search: ");
            return;
        }
        check(what + "fixture: a wire-feasible real card causes the measured builder effect", heavy != null);
        if (heavy == null) return;
        boolean effect = false;
        for (Map.Entry<Double, Double> due : auto.wiresPromised().entrySet()) {
            int before = monthsToCarry(g, due.getValue(), null, 0), after = monthsToCarry(g, due.getValue(), heavy.template(), 1);
            boolean alreadyLate = carryBy(g, due.getKey() - g.getMonth(), null, 0) < due.getValue() - 1e-3;
            boolean delayed = before >= 0 && (after < 0 || after > before);
            OUT.printf("   %sphysical carry %.3f kW due m%.1f, before/with one real unit %d/%d months, baseline already late %s%n",
                    what, due.getValue(), due.getKey(), before, after, alreadyLate);
            effect |= delayed || (!alreadyLate && carryBy(g, due.getKey() - g.getMonth(), heavy.template(), 1) < due.getValue() - 1e-3);
        }
        check(what + "the independent complete queue measures a real delay to a promised carry, including an already-late baseline", effect);
        quietly(() -> auto.pass(g));
        OUT.println("   " + what + "a pass:" + said(auto));
        for (String s : auto.held()) OUT.println("   held: " + (s.length() > 240 ? s.substring(0, 240) : s));
        String line = POWER.label() + " " + PROMISE_WORDS + ".";
        int at = stepOf(auto, POWER, false);
        check(what + "the order is held by the builders (" + (at < 0 ? "no step" : auto.steps().get(at).ordered() + " of " + auto.steps().get(at).wanted() + ", cut " + auto.steps().get(at).cut())
                + ") with \"" + line + "\"", at >= 0 && auto.steps().get(at).ordered() == 0 && auto.steps().get(at).cut() == AutoBuilder.Cut.BUILDERS && auto.held().contains(line));
    }

    static void promise() {
        OUT.println("--- 9. the promise: the carry a plant was ordered with, kept by each month it relies on it against power's own later orders ---");
        Game g = wiresTown("promise", PROMISE_UNITS);
        AutoBuilder auto = g.getAutoBuilder();
        BuildAdvice.Suggestion card = powerCard(g);
        if (card == null || card.ahead() == null) { check("fixture: the town has a power card", false); return; }
        Frontier f = new Frontier(g, card, true, false);
        long least = f.least();
        java.util.TreeMap<Double, Double> relied = f.relied(least);
        int month0 = g.getMonth();
        OUT.printf("   the card %s x %d, the frontier allows %d; it relies on the wires on site for %s (months from now)%n", card.template().getName(), card.count(), least, promised(relied));
        check("fixture: grid units on order and the standing wires short in months the plant stands, the plants on site serving none of it (" + relied.size() + " months)",
                least >= 1 && !relied.isEmpty() && BuildAdvice.units(building(g, GRID, false)) > 0);
        if (relied.isEmpty()) return;
        quietly(() -> auto.pass(g));
        java.util.TreeMap<Double, Double> expect = kept(g, month0, relied);
        OUT.println("   the pass:" + said(auto) + "; wiresPromised " + promised(auto.wiresPromised()));
        check("the plant is placed (step " + stepOf(auto, POWER, true) + ") and the law keeps the carry it relies on by each month, as the harness reads it (" + promised(expect) + ")",
                stepOf(auto, POWER, true) >= 0 && !expect.isEmpty() && same(expect, auto.wiresPromised()));
        // The save keeps the promises: the state through Gson into the city another game's.
        AutoBuilder.State back = new com.google.gson.Gson().fromJson(new com.google.gson.Gson().toJson(auto.toState()), AutoBuilder.State.class);
        Game other2 = city("promise-load", 1);
        quietly(() -> other2.getAutoBuilder().restore(back));
        check("a save round trip keeps the promises (" + promised(auto.wiresPromised()) + " and " + promised(other2.getAutoBuilder().wiresPromised()) + ")",
                !auto.wiresPromised().isEmpty() && same(auto.wiresPromised(), other2.getAutoBuilder().wiresPromised()));
        // While the promises stand, an order of power's own that would leave one short: the town's draw grows, so that the pass orders more plants (a plant that put
        // its predecessor's wires past its opening would leave both behind them). The town's other works are 9's second town (overtaken()).
        heavyHeld(g, "", true);
        // Run on to the last promise's month: each carry kept for the plant stands by its month, and none is kept past it.
        double last = expect.lastKey();
        List<String> missed = new ArrayList<>();
        java.util.TreeMap<Double, Double> pending = new java.util.TreeMap<>(expect);
        while (!pending.isEmpty() && g.getMonth() <= Math.ceil(last) + 1) {
            months(g, 1);
            for (java.util.Iterator<Map.Entry<Double, Double>> it = pending.entrySet().iterator(); it.hasNext(); ) {
                Map.Entry<Double, Double> e = it.next();
                if (Math.ceil(e.getKey() - 1e-9) > g.getMonth()) continue;
                if (carryWith(g, Map.of()) < e.getValue() - 1e-3) missed.add(String.format("m%.1f: %.2f of %.2f MW", e.getKey(), carryWith(g, Map.of()) / 1000, e.getValue() / 1000));
                it.remove();
            }
        }
        OUT.printf("   month %d (the last promise month %.1f): the wires carry %.2f MW; wiresPromised %s%n", g.getMonth(), last, carryWith(g, Map.of()) / 1000, promised(auto.wiresPromised()));
        check("each carry the law kept for the plant stands by its month (" + promised(expect) + (missed.isEmpty() ? "" : "; short " + missed) + ")", pending.isEmpty() && missed.isEmpty());
        months(g, 1);
        check("no promise is kept past its month (month " + g.getMonth() + ", wiresPromised " + promised(auto.wiresPromised()) + ")",
                auto.wiresPromised().keySet().stream().noneMatch(m -> m < g.getMonth() - 1));
        twoUnits();
        discharged();
        overtaken();
    }

    /** Section 9 (b): the builders' output, as multiples of the town's, tried in turn for wires whose second unit opens about as the plant does. */
    static final double[] TWO_CREWS = {3, 2, 2.5, 1.5};

    /** Section 9 (b): the distribution units on order, more than section 9's, so that the wires leave room for power's later orders past the plant's. */
    static final long TWO_GRID_UNITS = 5;

    /**
     * 9 (b): the carry relied on, not the first unit. Section 9's town with more wires on order (TWO_GRID_UNITS), at the builder's highest reserve, its builders
     * raised (Construction Depots, TWO_CREWS tried in turn) until the plant relies on two of the wires' units in a month after its opening; then the order
     * the wires allow power next, whose points would put the second unit past that month, the first still on time: 9b39ee4a0's reading (the soonest unit
     * against the earliest month) placed it whole; the law cuts it to the most that keeps both.
     */
    static void twoUnits() {
        OUT.println("--- 9 (b) the carry relied on: a plant relying on two units by its months; power's order that would put the second past them is cut, the first on time ---");
        for (double crews : TWO_CREWS) if (twoUnitsWith(crews)) return;
        // The original four physical queues still run and check their actual promises. A separate real two-carry case must cause the positive guard.
        laterCarryGuard();
    }

    /** One try of 9 (b) at `crews` times the town's builders: false where the fixture does not arise there (said why), true once its assertions ran. */
    static boolean twoUnitsWith(double crews) {
        Game g = wiresTown("promise-two", TWO_GRID_UNITS);
        AutoBuilder auto = g.getAutoBuilder();
        double out0 = g.getBuildingOutputAtEveryPost();
        quietly(() -> {
            BuildingManager bm = g.getBuildingManager();
            for (int guard = 0; guard < 80 && g.getBuildingOutputAtEveryPost() < crews * out0; guard++) {
                bm.addStack(named(g, "Construction Depot"), 1, true);
                g.getServicesManager().updateServices();
            }
            auto.setSlack(AutoBuilder.SLACK_MOST, null);
        });
        BuildAdvice.Suggestion card = powerCard(g);
        if (card == null || card.ahead() == null) { OUT.printf("   two: builders x%.1f: no power card%n", crews); return false; }
        Frontier f = new Frontier(g, card, true, false);
        long least = f.least();
        java.util.TreeMap<Double, Double> relied = f.relied(least);
        double one = nextUnitKw(g), most = relied.isEmpty() ? 0 : java.util.Collections.max(relied.values());
        OUT.printf("   two: builders x%.1f (%d, from %.0f): the card %s x %d at reserve %.2f, the frontier allows %d; it relies on %s; the founding wires and one unit carry %.2f MW%n", crews,
                g.getBuildingOutputAtEveryPost(), out0, card.template().getName(), card.count(), auto.getSlack(), least, promised(relied), one / 1000);
        int initialMonth = g.getMonth();
        quietly(() -> auto.pass(g));
        java.util.TreeMap<Double, Double> expected = kept(g, initialMonth, relied);
        check("two: the unchanged queue records exactly the independently commissioned carry (builders x" + crews + ")",
                same(expected, auto.wiresPromised()) && (least == 0 || stepOf(auto, POWER, true) >= 0));
        if (!(least >= 1 && most > one + 1e-3)) { OUT.println("   two: ...its actual plant relies on no more than one unit's carry"); return false; }
        OUT.println("   two: the pass:" + said(auto) + "; wiresPromised " + promised(auto.wiresPromised()));
        double second = auto.wiresPromised().entrySet().stream().filter(e -> e.getValue() > one + 1e-3).map(Map.Entry::getKey).findFirst().orElse(Double.NaN);
        double first = auto.wiresDue().isEmpty() ? Double.NaN : auto.wiresDue().first();
        check("two: (builders x" + crews + ") the law keeps the second unit's carry by its month (m" + second + ") as well as the first's (m" + first + ")", Double.isFinite(second) && Double.isFinite(first));
        if (!Double.isFinite(second) || !Double.isFinite(first)) return true;
        // The draw grows until the order the wires allow power next would leave the second unit's carry short by its month, the first unit still open by the first month.
        BuildAdvice.Suggestion heavy = null;
        long n = 0;
        int firstWith = -1, secondWith = -1;
        {
            double kw = auto.wiresPromised().get(second), peak0 = wires(g)[1];
            for (double more = 1.05; more <= 1.6 && heavy == null; more += .05) {
                drawPast(g, more * peak0);
                BuildAdvice.Suggestion c = powerCard(g);
                long allowed = c == null || c.ahead() == null ? 0 : Math.min(c.count(), new Frontier(g, c, true, false).least());
                if (allowed < 1) continue;
                int a = monthsToCarry(g, one, c.template(), allowed), b = monthsToCarry(g, kw, c.template(), allowed);
                if (a >= 0 && g.getMonth() + a <= first && breaks(g, c.template(), allowed)) {
                    heavy = c;
                    n = allowed;
                    firstWith = a;
                    secondWith = b;
                }
            }
        }
        if (heavy == null) { OUT.printf("   two: ...no order power places next would put the second unit past its month (m%.1f) with the first on time (m%.1f)%n", second, first); return false; }
        OUT.printf("   two: the order the pass would place: %d x %s; with it the first unit opens by month %d (first promise m%.1f), the second's carry by month %d (m%.1f)%n",
                n, heavy.template().getName(), g.getMonth() + firstWith, first, g.getMonth() + secondWith, second);
        BuildingsTemplate t = heavy.template();
        long upTo = 0;                                        // the most of it that leaves every promise, unit by unit
        while (upTo < n && !breaks(g, t, upTo + 1)) upTo++;
        long kept = upTo;
        quietly(() -> auto.pass(g));
        OUT.println("   two: a pass:" + said(auto) + "; the most of it that keeps every promise " + kept);
        int at = stepOf(auto, POWER, false);
        AutoBuilder.Step s = at < 0 ? null : auto.steps().get(at);
        check("two: the order is cut by the builders to the most that keeps the second unit's carry by its month (" + (s == null ? "no step" : s.ordered() + " of " + s.wanted() + ", cut " + s.cut())
                + "; " + kept + " of " + n + ")", s != null && s.ordered() == kept && kept < n && s.cut() == AutoBuilder.Cut.BUILDERS);
        return true;
    }

    /**
     * 9 (c): a promise kept is discharged. Section 9's town, its plant placed and its promise recorded, run with the builder off until the standing wires carry
     * the promise, before its month; then the pass keeps nothing for it, and an order of power's own that slows the next unit on site (which no plant relied
     * on) past that month is placed.
     */
    static void discharged() {
        OUT.println("--- 9 (c) a promise kept is discharged: once the wires carrying it stand it keeps nothing, and power's order that slows the next unit is placed ---");
        Game g = wiresTown("promise-kept", PROMISE_UNITS);
        AutoBuilder auto = g.getAutoBuilder();
        quietly(() -> auto.pass(g));
        if (auto.wiresPromised().isEmpty()) { check("kept: fixture: the plant's pass records a promise", false); return; }
        java.util.TreeMap<Double, Double> was = new java.util.TreeMap<>(auto.wiresPromised());
        double month = was.lastKey(), kw = was.lastEntry().getValue();
        OUT.println("   kept: the plant's pass:" + said(auto) + "; wiresPromised " + promised(was));
        quietly(() -> auto.setOn(false, null));
        int ran = 0;
        while (carryWith(g, Map.of()) < kw - 1e-3 && g.getMonth() < month && ran++ < 200) months(g, 1);
        quietly(() -> auto.setOn(true, null));
        OUT.printf("   kept: month %d, the standing wires carry %.2f MW (the last promise %.2f MW by m%.1f)%n", g.getMonth(), carryWith(g, Map.of()) / 1000, kw / 1000, month);
        check("kept: fixture: the standing wires carry every promise before the last one's month (month " + g.getMonth() + " against m" + month + "), units left on site ("
                + BuildAdvice.units(building(g, GRID, false)) + ")", carryWith(g, Map.of()) >= kw - 1e-3 && g.getMonth() < month && BuildAdvice.units(building(g, GRID, false)) > 0);
        // The draw grows until one unit of power's order would slow the next unit on site past the promise's month (9b39ee4a0's guard held it then).
        BuildAdvice.Suggestion heavy = null;
        double next = nextUnitKw(g), peak0 = wires(g)[1];
        int without = -1, with = -1;
        for (double more = 1.05; more <= 3.0 && heavy == null; more += .05) {
            drawPast(g, more * peak0);
            BuildAdvice.Suggestion c = powerCard(g);
            if (c == null || c.ahead() == null || Math.min(c.count(), new Frontier(g, c, true, false).least()) < 1) continue;
            int a = monthsToCarry(g, next, null, 0), b = monthsToCarry(g, next, c.template(), 1);
            if (a >= 0 && (b < 0 || b > a) && (b < 0 || g.getMonth() + b > month)) { heavy = c; without = a; with = b; }
        }
        OUT.printf("   kept: the order the pass would place: %s; the next unit opens by month %d, with one unit of it %d (the old month m%.1f)%n",
                heavy == null ? "none" : heavy.count() + " x " + heavy.template().getName(), g.getMonth() + without, with < 0 ? -1 : g.getMonth() + with, month);
        check("kept: fixture: one unit of power's order slows the next unit on site past the kept promise's month", heavy != null);
        quietly(() -> auto.pass(g));
        OUT.println("   kept: the pass:" + said(auto) + "; wiresPromised " + promised(auto.wiresPromised()));
        check("kept: the pass keeps nothing for the promise the standing wires carry (" + promised(was) + " then, " + promised(auto.wiresPromised()) + " now)",
                was.entrySet().stream().noneMatch(e -> auto.wiresPromised().containsKey(e.getKey())));
        if (heavy == null) return;
        int at = stepOf(auto, POWER, false);
        boolean line = auto.held().stream().anyMatch(h -> h.contains(PROMISE_WORDS));
        check("kept: power's order that slows the next unit is placed, not held for it (" + (at < 0 ? "no step" : auto.steps().get(at).ordered() + " of " + auto.steps().get(at).wanted() + ", cut "
                + auto.steps().get(at).cut()) + ")", at >= 0 && auto.steps().get(at).ordered() >= 1 && !line);
    }

    /** Section 9's second town: the homes going up by hand on the same crews before the pass, as many as leave the wires read carrying the promise by its month (each a few points: the finest load the crews take). */
    static final String HOME = "House";

    /**
     * 9's second town: section 9's, its plant placed and its promise recorded; then its power served now (plants stood), its General care stood at the line now in
     * its least unit (the one offered for it), the reserve raised to its most, so that care wants an order at its date and lacks nothing now, and homes going up
     * by hand on the same crews, as many as leave the wires read carrying the first promise by its month. Their orders are placed whole though they leave the
     * wires short of it then (a generator waits for its interconnection; the town's works do not wait for the generator), and the promise moves with the wires to
     * the month they carry it by, against which power's own later orders are then held (9's first town, heavyHeld()).
     * The draw's lever is not used here: the water works it stands take the builders' workers, and the plants stood leave the frontier allowing no plant.
     */
    static void overtaken() {
        Game g = wiresTown("promise-overtaken", PROMISE_UNITS);
        AutoBuilder auto = g.getAutoBuilder();
        BuildingManager bm = g.getBuildingManager();
        quietly(() -> auto.pass(g));
        if (auto.wiresPromised().isEmpty()) { check("overtaken: fixture: the plant's pass records a promise", false); return; }
        double due = auto.wiresDue().first(), kw = auto.wiresPromised().get(due);
        int month = g.getMonth();
        OUT.printf("   overtaken: the plant's pass:%s; wiresPromised %s, the first promise's carry by month %d (month %d)%n", said(auto), promised(auto.wiresPromised()),
                month + monthsToCarry(g, kw, null, 0), month);
        check("overtaken: fixture: the queue reads the wires carrying the first promise by its month (" + (month + monthsToCarry(g, kw, null, 0)) + " by " + due + ")",
                carryBy(g, due - month, null, 0) >= kw - 1e-3);
        // The town's power served now, so that no order waits for its plants' first completion (the crew guard's own law for a measure short now, PW3's): plants stood.
        plantsTo(g, plants(g)[1] * PowerDispatch.PLAN_PEAK_SEASON / PowerDispatch.PLAN_PEAK_HOUR, STEAM);
        check("overtaken: fixture: the town's power lacks nothing now (" + Math.round(plants(g)[0]) + " kW firm), its promise standing (" + promised(auto.wiresPromised()) + ")",
                !BuildAdvice.lacksNow(g, POWER) && auto.wiresPromised().containsKey(due));
        java.util.Set<BuildingsTemplate> known = new java.util.HashSet<>(), least = new java.util.HashSet<>();
        for (BuildingsTemplate t : bm.getTemplates()) if (bm.isTemplateKnown(t)) known.add(t);
        quietly(() -> {
            BuildingsTemplate unit = null;
            for (BuildingsTemplate t : known)
                if (CARE.serves(t) && BuildAdvice.built(g, CARE, t) > 0 && (unit == null || BuildAdvice.built(g, CARE, t) < BuildAdvice.built(g, CARE, unit))) unit = t;
            for (BuildingsTemplate t : bm.getTemplates()) if (CARE.serves(t) && bm.getQuantity(t.getId()) > 0) bm.retire(t, bm.getQuantity(t.getId()));
            g.getServicesManager().updateServices();
            g.buildStack(unit, BuildAdvice.count(g, CARE, Map.of(), Map.of(unit, 1L), BuildAdvice.NOW, BuildAdvice.MOST, true)[0], true);
            g.getServicesManager().updateServices();
            least.add(unit);
            // ...its order its least unit: care's others not offered, the catalogue otherwise town()'s.
            bm.setTemplateKnown(t -> known.contains(t) && (least.contains(t) || !CARE.serves(t)));
            auto.setSlack(AutoBuilder.SLACK_MOST, null);
        });
        // The homes by hand: the most the crews' quote leaves the wires carrying the first promise by its month with.
        BuildingsTemplate home = named(g, HOME);
        long lo = 0, hi = 1;
        while (hi < 1_000_000 && carryBy(g, due - month, home, hi) >= kw - 1e-3) { lo = hi; hi *= 2; }
        while (hi - lo > 1) { long mid = lo + (hi - lo) / 2; if (carryBy(g, due - month, home, mid) >= kw - 1e-3) lo = mid; else hi = mid; }
        long homes = lo;
        if (homes > 0) quietly(() -> g.buildStack(home, homes, false));
        OUT.printf("   overtaken: %d %s by hand on site: the first promise's carry by month %d (m%.1f)%n", homes, HOME, month + monthsToCarry(g, kw, null, 0), due);
        check("overtaken: fixture: with the homes on the crews the queue reads the wires carrying the first promise by its month (" + (month + monthsToCarry(g, kw, null, 0)) + " by " + due + ")",
                carryBy(g, due - month, null, 0) >= kw - 1e-3);
        BuildAdvice.Ahead reserve = BuildAdvice.opening(g, 0, auto.getSlack());
        double[] sd = BuildAdvice.supplyDemand(g, CARE, Map.of(), BuildAdvice.NOW);
        check("overtaken: fixture: " + CARE.label() + " lacks nothing now (" + Math.round(sd[0]) + " of " + Math.round(sd[1]) + ", in " + least.stream().map(BuildingsTemplate::getName).toList() + ") and is short at the reserve "
                + auto.getSlack() + ", nothing of it on site", !BuildAdvice.lacksNow(g, CARE) && !BuildAdvice.maintained(g, CARE, Map.of(), reserve) && BuildAdvice.units(BuildAdvice.onSite(g, CARE)) == 0);
        quietly(() -> auto.pass(g));
        OUT.printf("   overtaken: the pass at reserve %.2f:%s; wiresPromised %s%n", auto.getSlack(), said(auto), promised(auto.wiresPromised()));
        for (String h : auto.held()) OUT.println("   held: " + (h.length() > 240 ? h.substring(0, 240) : h));
        List<String> others = new ArrayList<>();
        for (AutoBuilder.Step st : auto.steps())
            if (st.measure().kind() != BuildAdvice.Kind.POWER && st.measure().kind() != BuildAdvice.Kind.GRID && st.ordered() >= 1)
                others.add(st.ordered() + " " + st.building() + " (" + st.measure().label() + ")");
        int to = monthsToCarry(g, kw, null, 0);
        double opens = month + to;
        check("overtaken: fixture: the pass orders the town's care (" + others + ") and the wires then carry the first promise only past its month (month " + opens + " against " + due + ")",
                !others.isEmpty() && to >= 0 && opens > due);
        boolean otherHeld = auto.held().stream().anyMatch(h -> h.contains(PROMISE_WORDS) && !h.startsWith(POWER.label() + " "));
        boolean whole = auto.steps().stream().noneMatch(st -> st.measure().kind() != BuildAdvice.Kind.POWER && st.measure().kind() != BuildAdvice.Kind.GRID && st.ordered() < st.wanted());
        check("overtaken: no order of the town's other works is held for the wires: each placed whole (" + others + ")", !otherHeld && whole);
        check("overtaken: the promise moves with the wires: its carry kept by month " + opens + ", none before it (" + promised(auto.wiresPromised()) + ")",
                auto.wiresPromised().containsKey(opens) && auto.wiresPromised().get(opens) >= kw - 1e-3
                        && auto.wiresPromised().headMap(opens).values().stream().noneMatch(v -> v >= kw - 1e-3));
    }

    // ------------------------------------------------------------------------------------------------------------------ 10

    /** Section 10: the units on the rushed site, the plants whose points share its crews (the chosen count, and those the search tried), and the months run counting the grid's units. */
    static final long RUSHED_UNITS = 3, RUSHED_PLANTS = 100;
    static final long[] RUSHED_SEARCH = {RUSHED_PLANTS};

    /** Sections 10, 11: the months run counting the grid's units standing. */
    static final int GRID_MONTHS = 70;

    /** The grid units open by each month 0..most of `most` months from now: the game's own count, every month's. */
    static long[] gridOpened(Game g, int most) {
        long[] opened = new long[most + 1];
        long units0 = gridUnits(g);
        for (int d = 1; d <= most; d++) {
            months(g, 1);
            opened[d] = gridUnits(g) - units0;
        }
        return opened;
    }

    /** The first month by which `k` units are counted open in a by-month count, 0 for never within it. */
    static int monthOf(long[] byMonth, int k) {
        for (int d = 0; d < byMonth.length; d++) if (byMonth[d] >= k) return d;
        return 0;
    }

    static void rushed() {
        OUT.println("--- 10. a rushed grid site: the units the wires are credited by a date are no more than open by it ---");
        for (long plants : RUSHED_SEARCH) rushed(plants, plants == RUSHED_PLANTS);
    }

    static void rushed(long plants, boolean asserted) {
        Game g = town("rushed" + plants, STEAM);
        BuildingManager bm = g.getBuildingManager();
        BuildingsTemplate unit = bm.getTemplate(Substations.DISTRIBUTION_ID), plant = named(g, STEAM);
        String key = ConstructionControl.keyOf(unit);
        quietly(() -> g.buildStack(unit, RUSHED_UNITS, false));
        boolean rushed = g.rushSite(key, true) && bm.getControl().isRushed(key);
        Map<BuildingsTemplate, Long> grid = building(g, GRID, false);
        double points = orderPoints(g, plant, plants), output = g.getBuildingOutputAtEveryPost();
        // The readings: the model's credit with the plant on the crews, and the quote alone (siteUnitMonths(), what the credit read for a rushed site's later units
        // before REV-PW9-G 4: each unit searched by it once the first unit's quote with the plant had passed).
        double afterFirst = bm.siteUnitMonthsAfter(unit, 1, output, plant, plants, points);
        long[] credit = new long[GRID_MONTHS + 1], alone = new long[GRID_MONTHS + 1], old = new long[GRID_MONTHS + 1];
        StringBuilder quotes = new StringBuilder();
        for (int k = 1; k <= RUSHED_UNITS; k++) quotes.append(String.format(" %d: %.2f", k, bm.siteUnitMonths(unit, k, output)));
        for (int d = 0; d <= GRID_MONTHS; d++) {
            credit[d] = BuildAdvice.units(WorksValue.openByAfter(g, grid, d, plant, plants, points));
            alone[d] = BuildAdvice.units(WorksValue.openByAfter(g, grid, d, null, 0, 0));
            if (d >= afterFirst) for (int k = 1; k <= RUSHED_UNITS; k++) if (bm.siteUnitMonths(unit, k, output) <= d) old[d] = k;
        }
        quietly(() -> g.buildStack(plant, plants, false));
        long[] actual = gridOpened(g, GRID_MONTHS);
        int over = 0, oldOver = 0, slowed = 0, lateUnits = 0;
        for (int d = 0; d <= GRID_MONTHS; d++) {
            if (credit[d] > actual[d]) over++;
            if (old[d] > actual[d]) oldOver++;
            if (credit[d] < alone[d]) slowed++;
        }
        StringBuilder real = new StringBuilder(), cred = new StringBuilder(), oldMonths = new StringBuilder();
        for (int k = 1; k <= RUSHED_UNITS; k++) {
            real.append(' ').append(monthOf(actual, k));
            cred.append(' ').append(monthOf(credit, k));
            oldMonths.append(' ').append(monthOf(old, k));
            if (monthOf(actual, k) > bm.siteUnitMonths(unit, k, output) + 1) lateUnits++;
        }
        OUT.printf("   %d plants (%.0f points): quote alone by units%s; the first unit's quote with them %.2f; openings in months: real%s, credited by the model%s, credited by the old reading%s; over-credited months: model %d, old %d%n",
                plants, points, quotes, afterFirst, real, cred, oldMonths, over, oldOver);
        if (!asserted) return;
        check("fixture: the site of " + RUSHED_UNITS + " units is rushed and all of them open within " + GRID_MONTHS + " months (" + actual[GRID_MONTHS] + ")", rushed && actual[GRID_MONTHS] == RUSHED_UNITS);
        check("fixture: the plant's " + points + " points slow the rushed site (credited fewer than without it in " + slowed + " months)", slowed >= 1);
        check("fixture: the real openings with the plant fall more than a month past the quote alone for " + lateUnits + " of the units, and the old reading credits more than open in " + oldOver + " months",
                lateUnits >= 1 && oldOver >= 1);
        check("the units credited by a date are no more than open by it, in each of " + (GRID_MONTHS + 1) + " months (" + over + " over)", over == 0);
    }

    // ------------------------------------------------------------------------------------------------------------------ 11

    /** Section 11: the units on the site handed abroad, and the months the foreign crews take on the first of them. */
    static final long ABROAD_UNITS = 3;
    static final double ABROAD_FIRST_MONTHS = 30;

    static void abroad() {
        OUT.println("--- 11. an abroad grid site: no unit is credited before the foreign crews can build it, and no more than open by a date ---");
        Game g = town("abroad", STEAM);
        BuildingManager bm = g.getBuildingManager();
        BuildingsTemplate unit = bm.getTemplate(Substations.DISTRIBUTION_ID);
        String key = ConstructionControl.keyOf(unit);
        quietly(() -> g.buildStack(unit, ABROAD_UNITS, false));
        BuildingsStacks stack = bm.getStack(unit);
        double crews = bm.siteUnitMonths(unit, 1, g.getBuildingOutputAtEveryPost()), crewsLast = bm.siteUnitMonths(unit, ABROAD_UNITS, g.getBuildingOutputAtEveryPost());
        BuildingManager.AbroadTerms terms = bm.abroadTermsOf(unit, "City", g.orderWaitOutput());
        ConstructionControl.Abroad rec = terms == null ? null : bm.handSiteAbroad(terms, g.getMonth(), 0, 0, 0);
        if (rec == null) {
            rec = new ConstructionControl.Abroad();
            rec.key = key;
            rec.templateId = unit.getId();
            rec.building = unit.getName();
            rec.payer = "City";
            rec.month = g.getMonth();
            rec.points = rec.owed = stack.owedPoints();
            stack.handAbroad("City", rec.points);
            bm.getControl().addAbroad(rec);
        }
        rec.pace = stack.pointsOfFirst(1) / ABROAD_FIRST_MONTHS;
        boolean handed = bm.getControl().abroadOf(key) != null;
        Map<BuildingsTemplate, Long> grid = building(g, GRID, false);
        double[] floor = new double[(int) ABROAD_UNITS + 1];
        for (int j = 1; j <= ABROAD_UNITS; j++) floor[j] = bm.abroadUnitFloor(unit, j);
        long[] credit = new long[GRID_MONTHS + 1];
        for (int d = 0; d <= GRID_MONTHS; d++) credit[d] = BuildAdvice.units(WorksValue.openByAfter(g, grid, d, null, 0, 0));
        long[] actual = gridOpened(g, GRID_MONTHS);
        int early = 0, over = 0;
        StringBuilder row = new StringBuilder();
        for (int d = 0; d <= GRID_MONTHS; d++) {
            long allowed = 0;
            for (int j = 1; j <= ABROAD_UNITS; j++) if (floor[j] <= d) allowed = j;
            if (credit[d] > allowed) early++;
            if (credit[d] > actual[d]) over++;
            if (d == 0 || credit[d] != credit[d - 1] || actual[d] != actual[d - 1]) row.append(String.format(" %d:%d/%d", d, credit[d], actual[d]));
        }
        OUT.printf("   terms %s; the crews alone would open the first unit in %.1f months; the foreign crews' floors %.1f %.1f %.1f; by month, credited/open:%s%n",
                terms == null ? "none (the record made by hand)" : "struck", crews, floor[1], floor[2], floor[3], row);
        check("fixture: the site is handed abroad at a pace that opens its last unit (" + floor[(int) ABROAD_UNITS] + " months) later than the city's crews would (" + crewsLast + ")",
                handed && Double.isFinite(floor[(int) ABROAD_UNITS]) && floor[(int) ABROAD_UNITS] > crewsLast + 1);
        check("fixture: all the units open within " + GRID_MONTHS + " months (" + actual[GRID_MONTHS] + ")", actual[GRID_MONTHS] == ABROAD_UNITS);
        check("no unit is credited before the foreign crews' floor (abroadUnitFloor) in any of " + (GRID_MONTHS + 1) + " months (" + early + " early)", early == 0);
        check("no more units are credited by a date than open by it (" + over + " months over)", over == 0);
    }

    // ------------------------------------------------------------------------------------------------------------------ 12

    /** Section 12: the units on the site that is cancelled. */
    static final long CANCELLED_UNITS = 3;

    static void cancelled() {
        OUT.println("--- 12. a cancelled grid site: the law reads no carry from it, as in the same town with no grid site ---");
        Game g = wiresTown("cancelled", CANCELLED_UNITS);
        BuildingManager bm = g.getBuildingManager();
        AutoBuilder auto = g.getAutoBuilder();
        String key = ConstructionControl.keyOf(bm.getTemplate(Substations.DISTRIBUTION_ID));
        BuildAdvice.Suggestion card = powerCard(g);
        if (card == null || card.ahead() == null) { check("fixture: the town has a power card", false); return; }
        long counted = new Frontier(g, card, true, true).least();
        boolean cancelling = g.cancelSite(key, true) && bm.getControl().isCancelling(key);
        long excluded = new Frontier(g, card, true, false).least();
        Game h = wiresTown("cancelled-none", 0);
        BuildAdvice.Suggestion plain = powerCard(h);
        long none = plain == null ? -1 : frontierLeast(h, plain);
        OUT.printf("   the card %s x %d: allowed %d counting the cancelled units, %d without them; the same town with no grid site %d%n", card.template().getName(), card.count(), counted, excluded, none);
        check("fixture: the site is being cancelled and its units would carry the plant if counted (" + counted + " units allowed against " + excluded + "; the same town with no grid site " + none + ")",
                cancelling && counted > excluded && excluded == none);
        if (plain == null) return;
        quietly(() -> auto.pass(g));
        quietly(() -> h.getAutoBuilder().pass(h));
        AutoBuilder other = h.getAutoBuilder();
        int gridA = stepOf(auto, GRID, true), powerA = stepOf(auto, POWER, false), gridB = stepOf(other, GRID, true), powerB = stepOf(other, POWER, false);
        OUT.println("   the pass, site cancelled:" + said(auto) + "; the same town with no grid site:" + said(other));
        AutoBuilder.Step planA = powerA < 0 ? null : auto.steps().get(powerA), planB = powerB < 0 ? null : other.steps().get(powerB);
        check("the plant is held or cut as in the same town with no grid site (" + (planA == null ? "none" : planA.ordered() + " of " + planA.wanted() + ", cut " + planA.cut()) + " against "
                + (planB == null ? "none" : planB.ordered() + " of " + planB.wanted() + ", cut " + planB.cut()) + "), not placed whole as the cancelled units would have it (" + counted + " allowed)",
                planA != null && planB != null && planA.ordered() == planB.ordered() && planA.cut() == planB.cut() && planA.cut() == AutoBuilder.Cut.WIRES && planA.ordered() < card.count());
    }

    // ------------------------------------------------------------------------------------------------------------------ 13

    static void money() {
        OUT.println("--- 13. the money audit stays exact over the months run ---");
        double worst = AUDIT.stream().mapToDouble(Math::abs).max().orElse(Double.NaN);
        OUT.printf("   %d months; the worst residual %.3g (a cent is %.3g)%n", AUDIT.size(), worst, MoneyAudit.CENT);
        check("every one of the " + AUDIT.size() + " months' money audits closes to the cent", AUDIT.size() >= LEAST_MONTHS && worst <= MoneyAudit.CENT);
    }



    static double owed(BuildingManager bm) {
        return bm.getStacksView().stream().mapToDouble(st -> Math.max(0, st.owedPoints())).sum();
    }

    static long nativeWorkBound(BuildingManager bm, int output) {
        double weight = 0, leastWeight = Double.POSITIVE_INFINITY, leastCap = Double.POSITIVE_INFINITY;
        long units = 0;
        for (BuildingsStacks st : bm.getStacksView()) {
            long n = st.getUnderConstruction();
            if (n < 1) continue;
            units += n;
            weight += n * Math.pow(st.pointsOnSite() / n, BuildingManager.CREW_SCALE_EXPONENT);
            double before = 0;
            for (long unit = 1; unit <= n; unit++) {
                double through = st.pointsOfFirst(unit), points = through - before;
                before = through;
                leastWeight = Math.min(leastWeight, Math.pow(points, BuildingManager.CREW_SCALE_EXPONENT));
                if (st.getBuilding().buildMonths() > 0) leastCap = Math.min(leastCap, points / st.getBuilding().buildMonths());
            }
        }
        double rate = Math.min(output * leastWeight / weight, leastCap), months = Math.ceil(owed(bm) / rate) + units + 1;
        return rate > 0 && Double.isFinite(months) && months < Integer.MAX_VALUE ? (long) months : 0;
    }

    /** Appending a batch can commission an OLD unit sooner, before any new unit opens. */
    static void acceleratedOldPlant() {
        OUT.println("--- 8 (c) an appended firm batch accelerates two old units before the wires ---");
        Game g = town("accelerated-old-steam", STEAM);
        advanceTo(g, lowestMonth());
        drawPast(g, 2.0 * g.getServicesManager().getUtilitiesHandler().getFoundingGridKw());
        BuildingManager bm = g.getBuildingManager();
        BuildingsTemplate wind = named(g, STEAM), sub = bm.getTemplate(Substations.DISTRIBUTION_ID);
        double cash = g.getCash();
        quietly(() -> {
            g.buildStack(sub, 2, false);
            g.buildStack(wind, 2, false);
            g.getAutoBuilder().setSlack(AutoBuilder.SLACK_MOST, null);
            g.getAutoBuilder().setOn(true, null);
        });
        // The hand's two orders above are real city payments, separate from the automatic pass's logs.
        check("old: fixture: a real paid Small Steam units and two distribution units are pending", cash > g.getCash()
                && bm.getStack(wind).getUnderConstruction() == 2 && bm.getStack(sub).getUnderConstruction() == 2);
        BuildAdvice.Suggestion card = powerCard(g);
        BuildingManager offered = queueCopy(g);
        Game.BuildQuote offeredQuote = g.quoteBuildOn(wind, 1, Landmasses.RULE);
        offered.addStack(wind, 1, false, offeredQuote.fitout());
        offered.addPreparation(wind, offeredQuote.prepPoints + offeredQuote.worksPoints + offeredQuote.bridgePoints + offeredQuote.deepWaterPoints);
        offered.getStack(wind).bookContract("City", 1, offeredQuote.total, 0, 0);
        double offeredLead = Math.max(offered.siteUnitMonths(wind, 3, g.getBuildingOutputAtEveryPost()), offered.abroadUnitFloor(wind, 3));
        BuildAdvice.Ahead forecast = card != null && card.ahead() != null ? card.ahead()
                : BuildAdvice.powerAheadAt(g, offeredLead, Integer.MIN_VALUE, g.getAutoBuilder().getSlack());
        double[] now = BuildAdvice.supplyDemand(g, POWER, Map.of()), later = BuildAdvice.supplyDemand(g, POWER, Map.of(wind, 2L), forecast);
        OUT.printf("   old: actual unit service %.12f; now standing/demand %.12f/%.12f; quoted NEW-slot %.12f; forecast supply with OLD2/demand %.12f/%.12f at %.12f; card %s%n",
                BuildAdvice.unit(g, POWER, wind), now[0], now[1], offeredLead, later[0], later[1], forecast.months(), card == null ? "none" : card.count() + " x " + card.template().getName());
        check("old: fixture: the actual planner offers another Small Steam batch", card != null && wind.equals(card.template()) && card.count() > 0 && card.ahead() != null);
        if (card == null || card.ahead() == null || !wind.equals(card.template())) return;
        Frontier oracle = new Frontier(g, card, true, false);
        BuildingManager baseline = oracle.queue(0), combined = oracle.queue(1);
        int output = (int) g.getBuildingOutputAtEveryPost();
        int baseFirst = 0, baselineFirstOld = 0, oldFirst = 0, oldSecond = 0, newLast = 0, gridFirst = 0;
        double nativeLast = Math.max(combined.siteUnitMonths(wind, 3, output), combined.abroadUnitFloor(wind, 3));
        double baselineLast = Math.max(baseline.siteUnitMonths(wind, 2, output), baseline.abroadUnitFloor(wind, 2));
        long nativeBound = Math.max(nativeWorkBound(baseline, output), nativeWorkBound(combined, output));
        check("old: fixture: positive ordinary crews and actual point/cap weights give a finite physical work bound",
                output > 0 && nativeBound > 0 && !baseline.getControl().isPrioritySet() && !combined.getControl().isPrioritySet()
                        && baseline.firstGroup().isEmpty() && combined.firstGroup().isEmpty() && baseline.waterFirst().isEmpty() && combined.waterFirst().isEmpty());
        boolean progressed = true;
        for (int m = 1; m <= nativeBound && (newLast == 0 || baseFirst == 0 || gridFirst == 0); m++) {
            double before = owed(baseline) + owed(combined);
            quietly(() -> { baseline.advanceConstruction(output); combined.advanceConstruction(output); });
            if (!(owed(baseline) + owed(combined) < before)) { progressed = false; break; }
            if (baselineFirstOld == 0 && baseline.getStack(wind).getUnderConstruction() < 2) baselineFirstOld = m;
            if (baseFirst == 0 && baseline.getStack(wind).getUnderConstruction() == 0) baseFirst = m;
            if (oldFirst == 0 && combined.getStack(wind).getUnderConstruction() < 3) oldFirst = m;
            if (oldSecond == 0 && combined.getStack(wind).getUnderConstruction() < 2) oldSecond = m;
            if (newLast == 0 && combined.getStack(wind).getUnderConstruction() == 0) newLast = m;
            if (gridFirst == 0 && combined.getStack(sub).getUnderConstruction() < 2) gridFirst = m;
        }
        OUT.printf("   old: held LAST quotes baseline %.12f / combined %.12f; actual completion is read natively, bound %d, progress %s%n", baselineLast, nativeLast, nativeBound, progressed);
        check("old: both unchanged native queues keep making physical progress until the measured openings", progressed && baseFirst > 0 && gridFirst > 0 && newLast > 0);
        OUT.printf("   old: native baseline last OLD %d; combined OLD1 %d, OLD2 %d, grid %d, NEW %d; card %d%n", baseFirst, oldFirst, oldSecond, gridFirst, newLast, card.count());
        check("old: fixture: native appended work opens two OLD Small Steam units before wires and the independent last OLD, while NEW opens after wires",
                output > 0 && oldFirst > 0 && oldFirst < baselineFirstOld && oldFirst <= oldSecond && oldSecond < gridFirst && oldSecond < baseFirst && gridFirst < newLast);
        try {
            Class<?> type = java.util.Arrays.stream(AutoBuilder.class.getDeclaredClasses()).filter(c -> c.getSimpleName().equals("Wires")).findFirst().orElseThrow();
            java.lang.reflect.Constructor<?> constructor = type.getDeclaredConstructor(AutoBuilder.class, Game.class, BuildAdvice.Suggestion.class);
            constructor.setAccessible(true);
            Object read = constructor.newInstance(g.getAutoBuilder(), g, card);
            java.lang.reflect.Method dates = type.getDeclaredMethod("dates", long.class);
            dates.setAccessible(true);
            @SuppressWarnings("unchecked") Iterable<Double> months = (Iterable<Double>) dates.invoke(read, 1L);
            double firstRead = months.iterator().next();
            check("the model's window begins at the actual accelerated OLD opening, before the NEW unit opens", firstRead == oldFirst && firstRead < newLast);
        } catch (ReflectiveOperationException ex) { throw new AssertionError(ex); }
        // Use a fresh oracle because the two queues above were physically advanced.
        Frontier expected = new Frontier(g, card, true, false);
        double oldMonth = Math.ceil(expected.prefix(1, wind, 2));
        check("old: fixture: the independent baseline is still binding when the second accelerated OLD unit opens",
                !expected.exempt(oldMonth) && expected.caused(1, oldMonth) && expected.prefix(0, wind, 2) > oldMonth);
        check("old: fixture: independent placed capacity is wire-infeasible before the new unit's commissioning", !expected.allows(1));
        check("the final guard rejects the added unit whose accelerated OLD capacity would wait behind wires", finalWires(g, card, 1) == 0);
    }

    /** The complete independently placed quote contributes every later carry, not just the first one. */
    static void laterCarryGuard() {
        OUT.println("--- 9 (e) every actual commissioning date contributes its carry to the saved map ---");
        Game g = town("later-carry", DIESEL);
        BuildingManager bm = g.getBuildingManager();
        AutoBuilder auto = g.getAutoBuilder();
        advanceTo(g, lowestMonth());
        quietly(() -> {
            bm.addStack(bm.getTemplate(Substations.DISTRIBUTION_ID), 2, true);
            bm.addStack(named(g, "Construction Depot"), 1, true);
            g.getServicesManager().updateServices();
        });
        drawPast(g, 23_000);
        quietly(() -> {
            g.buildStack(bm.getTemplate(Substations.DISTRIBUTION_ID), 2, false);
            auto.setSlack(.2, null);
            auto.setOn(true, null);
        });
        BuildAdvice.Suggestion card = powerCard(g);
        if (card == null || card.ahead() == null) { check("later: fixture: a real Diesel card", false); return; }
        check("later: fixture: no old power site can supply an exemption", BuildAdvice.units(BuildAdvice.onSite(g, POWER)) == 0);
        Frontier oracle = new Frontier(g, card, true, false);
        long n = oracle.least();
        java.util.TreeMap<Double, Double> expected = oracle.relied(n), actual;
        double cash = g.getCash(), principal = g.getDebtManager().getAllPrincipal();
        long rawPower = BuildAdvice.units(BuildAdvice.onSite(g, POWER)), rawGrid = BuildAdvice.units(BuildAdvice.onSite(g, GRID));
        try {
            java.lang.reflect.Method method = AutoBuilder.class.getDeclaredMethod("wiresReliedFor", Game.class, BuildAdvice.Suggestion.class, long.class);
            method.setAccessible(true);
            @SuppressWarnings("unchecked") Map<Double, Double> read = (Map<Double, Double>) method.invoke(auto, g, card, n);
            actual = new java.util.TreeMap<>(read);
        } catch (ReflectiveOperationException ex) { throw new AssertionError(ex); }
        OUT.println("   later: full quote " + n + " x " + card.template().getName() + "; independent " + promised(expected) + "; model " + promised(actual));
        check("later: fixture: a real positive card's full quote needs pending carry above the standing wires at multiple actual dates",
                n > 0 && expected.size() > 1 && expected.lastEntry().getValue() > carryWith(g, Map.of()) + 1e-3);
        check("the full quote keeps the independent carry at EVERY actual protected month", !expected.isEmpty() && same(expected, actual));
        check("reading every later carry changes no real cash, principal or physical pending units", cash == g.getCash()
                && principal == g.getDebtManager().getAllPrincipal() && rawPower == BuildAdvice.units(BuildAdvice.onSite(g, POWER))
                && rawGrid == BuildAdvice.units(BuildAdvice.onSite(g, GRID)));
        quietly(() -> auto.pass(g));
        java.util.TreeMap<Double, Double> paid = new java.util.TreeMap<>(auto.wiresPromised());
        check("later: fixture: the actual paid pass with its preceding Grid order records multiple growing carries", stepOf(auto, POWER, true) >= 0
                && paid.size() > 1 && paid.lastEntry().getValue() > nextUnitKw(g) + 1e-3);
        AutoBuilder.State loaded = new com.google.gson.Gson().fromJson(new com.google.gson.Gson().toJson(auto.toState()), AutoBuilder.State.class);
        Game other = city("later-carry-load", 1);
        quietly(() -> other.getAutoBuilder().restore(loaded));
        check("every actual paid carry survives the save round trip", paid.size() > 1 && same(paid, other.getAutoBuilder().wiresPromised()));
    }


    /** Excluding cancelled old capacity must survive a same-template prospective batch's combined prefix reader. */
    static void cancelledSamePlant() {
        OUT.println("--- 12 (b) a cancelled OLD plant is not reinserted by a new batch of the same template ---");
        Game g = town("cancelled-same-plant", STEAM);
        advanceTo(g, lowestMonth());
        drawPast(g, 2.0 * g.getServicesManager().getUtilitiesHandler().getFoundingGridKw());
        BuildingManager bm = g.getBuildingManager();
        BuildingsTemplate wind = named(g, STEAM);
        quietly(() -> g.buildStack(wind, 1, false));
        boolean cancelled = g.cancelSite(ConstructionControl.keyOf(wind), true);
        BuildAdvice.Suggestion card = powerCard(g);
        check("same-cancel: fixture: the real paid old Small Steam remains physically pending and cancelled, with a real same-template card",
                cancelled && bm.getStack(wind).getUnderConstruction() == 1 && bm.getControl().isCancelling(ConstructionControl.keyOf(wind))
                && card != null && card.ahead() != null && card.template() == wind && card.count() > 0);
        if (card == null || card.ahead() == null || card.template() != wind) return;
        // Place the complete quote on a separate saved queue, independent of Wires and its prospective reader.
        BuildingManager placed = new BuildingManager();
        placed.initializeTemplates();
        for (BuildingsStacks stack : bm.getStacksView()) {
            BuildingsTemplate t = stack.getBuilding();
            placed.addStack(t, stack.getQuantity(), true);
            placed.restoreConstruction(t.getId(), stack.getUnderConstruction(), stack.getConstructionProgress(),
                    stack.getMaterialsOwed(), stack.getContractValue());
        }
        placed.restoreLots(bm.getLotsById());
        placed.restoreContractRecords(bm.getContractRecords());
        placed.getControl().restore(bm.getControl().toState().copy());
        for (java.lang.reflect.Field f : BuildingManager.class.getDeclaredFields()) {
            if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
            String type = f.getType().getName();
            if (!type.equals("java.util.function.Supplier") && !type.equals("java.util.function.DoubleSupplier")
                    && !f.getName().equals("buildersFirstOn") && !f.getName().equals("buildersShortOn")) continue;
            try { f.setAccessible(true); f.set(placed, f.get(bm)); }
            catch (ReflectiveOperationException ex) { throw new AssertionError(ex); }
        }
        Game.BuildQuote quote = g.quoteBuildOn(wind, 1, Landmasses.RULE);
        placed.addStack(wind, 1, false, quote.fitout());
        placed.addPreparation(wind, quote.prepPoints + quote.worksPoints + quote.bridgePoints + quote.deepWaterPoints);
        placed.getStack(wind).bookContract("City", 1, quote.total, 0, 0);
        double output = g.getBuildingOutputAtEveryPost();
        double newFirst = Math.max(placed.siteUnitMonths(wind, 2, output), placed.abroadUnitFloor(wind, 2));
        double date = Math.max(newFirst, card.ahead().months());
        long combined = 0;
        for (long unit = 1; unit <= 2; unit++) {
            double when = Math.max(placed.siteUnitMonths(wind, unit, output), placed.abroadUnitFloor(wind, unit));
            if (Double.isFinite(when) && when <= date) combined = unit;
        }
        Map<BuildingsTemplate, Long> expected = combined > 1 ? Map.of(wind, combined - 1) : Map.of();
        check("same-cancel: fixture: a finite positive actual NEW-slot quote and date count exactly one independent NEW Small Steam beyond the still-pending old slot",
                Double.isFinite(newFirst) && newFirst > 0 && Double.isFinite(date) && date > 0
                && expected.getOrDefault(wind, 0L) == 1 && bm.getStack(wind).getUnderConstruction() == 1);
        double cash = g.getCash(), principal = g.getDebtManager().getAllPrincipal(), progress = bm.getStack(wind).getConstructionProgress();
        try {
            Class<?> type = java.util.Arrays.stream(AutoBuilder.class.getDeclaredClasses()).filter(c -> c.getSimpleName().equals("Wires")).findFirst().orElseThrow();
            java.lang.reflect.Constructor<?> constructor = type.getDeclaredConstructor(AutoBuilder.class, Game.class, BuildAdvice.Suggestion.class);
            constructor.setAccessible(true);
            Object read = constructor.newInstance(g.getAutoBuilder(), g, card);
            java.lang.reflect.Method old = type.getDeclaredMethod("at", long.class, double.class);
            old.setAccessible(true);
            @SuppressWarnings("unchecked") Map<BuildingsTemplate, Long> before = (Map<BuildingsTemplate, Long>) old.invoke(read, 1L, date);
            java.lang.reflect.Method capacity = type.getDeclaredMethod("capacity", long.class, double.class);
            capacity.setAccessible(true);
            @SuppressWarnings("unchecked") Map<BuildingsTemplate, Long> with = (Map<BuildingsTemplate, Long>) capacity.invoke(read, 1L, date);
            OUT.printf("   same-cancel: raw old1, native new-slot quote %.12f, date %.12f; old read %s, combined %s, independent %s%n", newFirst, date, before, with, expected);
            check("a same-template batch reads zero OLD capacity from the cancelled site", before.getOrDefault(wind, 0L) == 0);
            check("its future capacity contains only actually quoted NEW slots, with no cancelled old unit relabelled", with.equals(expected));
        } catch (ReflectiveOperationException ex) { throw new AssertionError(ex); }
        check("the cancellation capacity read changes no real cash, principal, physical progress or cancellation decision",
                g.getCash() == cash && g.getDebtManager().getAllPrincipal() == principal
                && bm.getStack(wind).getConstructionProgress() == progress && bm.getControl().isCancelling(ConstructionControl.keyOf(wind)));
    }

    /** The real card's complete quote keeps preparation already owed by its old power site (REV-SW3B 11). */
    static void preparedPlant() {
        OUT.println("--- 6 (e) a prepared power site's full real quote keeps its actual prefix dates ---");
        Game g = town("prepared-plant", STEAM);
        advanceTo(g, lowestMonth());
        drawPast(g, 2.0 * g.getServicesManager().getUtilitiesHandler().getFoundingGridKw());
        BuildingManager bm = g.getBuildingManager();
        BuildingsTemplate wind = named(g, STEAM);
        // Use the existing employment/wage inputs to keep actual Game output below even one unit's cap.
        Sector builders = g.getSectors().construction();
        double[] fill = new double[JobType.values().length];
        java.util.Arrays.fill(fill, 1);
        builders.updateJobFillRate(fill);
        builders.updateWages(g.getEconomyManager().getWageRates(), builders.postsPerTier());
        double target = Math.floor(BuildingManager.monthCap(wind, wind.getConstructionPoints()) / 2);
        java.util.Arrays.fill(fill, (g.getMaintenancePoints() + target) / g.getConstructionOutputAtEveryPost());
        builders.updateJobFillRate(fill);
        builders.updateWages(g.getEconomyManager().getWageRates(), builders.postsPerTier());
        quietly(() -> {
            g.buildStack(wind, 1, false);
            bm.addPreparation(wind, wind.getConstructionPoints());
        });
        BuildAdvice.Suggestion card = powerCard(g);
        BuildingsStacks stack = bm.getStack(wind);
        check("prepared: fixture: a real positive same-template Small Steam card, one old unit and signed preparation owed",
                card != null && card.ahead() != null && card.template() == wind && card.count() > 0
                && stack.getUnderConstruction() == 1 && stack.getConstructionProgress() <= -wind.getConstructionPoints());
        if (card == null || card.ahead() == null || card.template() != wind || card.count() < 1) return;
        long n = card.count(), total = n + stack.getUnderConstruction();
        Game.BuildQuote quote = g.quoteBuildOn(wind, n, Landmasses.RULE);
        Frontier oracle = new Frontier(g, card, true, false);
        BuildingManager placed = oracle.queue(n);
        double preparation = quote.prepPoints + quote.worksPoints + quote.bridgePoints + quote.deepWaterPoints;
        double ownPoints = n * (quote.fitout() == null ? (double) wind.getConstructionPoints() : quote.fitout().points());
        check("prepared: fixture: actual positive Game crew output is below the least old/new single-unit cap",
                oracle.output > 0 && oracle.output < BuildingManager.monthCap(wind, Math.min(stack.pointsOfFirst(1), ownPoints / n)));
        check("prepared: fixture: the independent queue places the ACTUAL full quote and preserves all old and new preparation",
                ownPoints > 0 && oracle.output > 0
                && placed.getStack(wind).getUnderConstruction() == total
                && placed.getStack(wind).getConstructionProgress() == stack.getConstructionProgress() - preparation);
        double cash = g.getCash(), principal = g.getDebtManager().getAllPrincipal(), progress = stack.getConstructionProgress();
        try {
            Class<?> type = java.util.Arrays.stream(AutoBuilder.class.getDeclaredClasses()).filter(c -> c.getSimpleName().equals("Wires")).findFirst().orElseThrow();
            java.lang.reflect.Constructor<?> constructor = type.getDeclaredConstructor(AutoBuilder.class, Game.class, BuildAdvice.Suggestion.class);
            constructor.setAccessible(true);
            Object read = constructor.newInstance(g.getAutoBuilder(), g, card);
            java.lang.reflect.Method batch = type.getDeclaredMethod("batch", long.class), capacity = type.getDeclaredMethod("capacity", long.class, double.class);
            batch.setAccessible(true); capacity.setAccessible(true);
            Object full = batch.invoke(read, n);
            java.lang.reflect.Method prefix = full.getClass().getDeclaredMethod("prefix", long.class);
            prefix.setAccessible(true);
            int dateReds = 0, capacityReds = 0;
            double first = oracle.prefix(n, wind, 1), last = oracle.prefix(n, wind, total);
            for (long unit = 1; unit <= total; unit++) {
                double expected = oracle.prefix(n, wind, unit), actual = (double) prefix.invoke(full, unit);
                if (!Double.isFinite(expected) || !Double.isFinite(actual) || Math.abs(actual - expected) > 1e-9) dateReds++;
                for (double month : new double[] { Math.ceil(expected) - 1, Math.ceil(expected) }) {
                    @SuppressWarnings("unchecked") Map<BuildingsTemplate, Long> actualCapacity = (Map<BuildingsTemplate, Long>) capacity.invoke(read, n, month);
                    if (!actualCapacity.equals(oracle.plantsWith(n, month))) capacityReds++;
                }
            }
            OUT.printf("   prepared: %d x Small Steam, output %.0f, old progress %.12f, quote points %.12f / own %.12f / preparation %.12f; placed FIRST %.12f LAST %.12f; date reds %d / eligibility reds %d%n",
                    n, oracle.output, progress, ownPoints + preparation, ownPoints, preparation, first, last, dateReds, capacityReds);
            check("the real full quote's wire reader agrees with EVERY independently placed prefix date", dateReds == 0);
            check("wire eligibility credits exactly the independently placed capacity before and at EVERY opening", capacityReds == 0);
            int output = (int) oracle.output, firstOpened = 0, lastOpened = 0;
            long bound = nativeWorkBound(placed, output);
            for (int month = 1; month <= bound && lastOpened == 0; month++) {
                quietly(() -> placed.advanceConstruction(output));
                if (firstOpened == 0 && placed.getStack(wind).getUnderConstruction() < total) firstOpened = month;
                if (placed.getStack(wind).getUnderConstruction() == 0) lastOpened = month;
            }
            OUT.printf("   prepared: independent native FIRST %d / LAST %d (work bound %d)%n", firstOpened, lastOpened, bound);
            check("prepared: the independent full quote's FIRST and LAST dates are observed in native construction",
                    firstOpened > 0 && firstOpened == (int) Math.ceil(first - 1e-9) && lastOpened == (int) Math.ceil(last - 1e-9));
        } catch (ReflectiveOperationException ex) { throw new AssertionError(ex); }
        check("reading the prepared quote changes no real cash, principal, physical progress or pending count",
                g.getCash() == cash && g.getDebtManager().getAllPrincipal() == principal
                && stack.getConstructionProgress() == progress && stack.getUnderConstruction() == 1);
        baselineAcrossDates(g, card);
    }

    /** Cross the old 128-date cache with a real pending unit, then quote it again after its site gains work. */
    static void baselineAcrossDates(Game g, BuildAdvice.Suggestion card) {
        BuildingsTemplate plant = card.template();
        Frontier before = new Frontier(g, card, true, false);
        double lead = before.prefix(0, plant, 1);
        if (!Double.isFinite(lead)) {
            check("dated baseline fixture has a finite existing opening", false);
            return;
        }
        int opening = (int) Math.ceil(lead), first = Math.max(0, opening - 1), last = first + 159;
        try {
            Class<?> type = java.util.Arrays.stream(AutoBuilder.class.getDeclaredClasses())
                    .filter(c -> c.getSimpleName().equals("Wires")).findFirst().orElseThrow();
            var constructor = type.getDeclaredConstructor(AutoBuilder.class, Game.class, BuildAdvice.Suggestion.class);
            constructor.setAccessible(true);
            var baseline = type.getDeclaredMethod("baseline", double.class);
            baseline.setAccessible(true);
            Object firstRead = constructor.newInstance(g.getAutoBuilder(), g, card);
            int mismatches = 0;
            for (int month = first; month <= last; month++)
                if (!baseline.invoke(firstRead, (double) month).equals(before.plantsAt(month))) mismatches++;
            boolean reread = baseline.invoke(firstRead, (double) opening).equals(before.plantsAt(opening));
            check("the held baseline agrees with the separate queue across 160 dates and on revisiting the opening", mismatches == 0 && reread);

            g.getBuildingManager().addPreparation(plant, 2.0 * plant.getConstructionPoints());
            Frontier after = new Frontier(g, card, true, false);
            double delayed = after.prefix(0, plant, 1);
            check("dated baseline fixture moves the native opening past its former month (" + opening + " to " + delayed + ")",
                    Double.isFinite(delayed) && delayed > opening && delayed <= last
                    && !before.plantsAt(opening).equals(after.plantsAt(opening)));
            Object secondRead = constructor.newInstance(g.getAutoBuilder(), g, card);
            mismatches = 0;
            for (int month = last; month >= first; month--)
                if (!baseline.invoke(secondRead, (double) month).equals(after.plantsAt(month))) mismatches++;
            check("the next wire reading uses the changed site and agrees with its separate queue on every date", mismatches == 0);
        } catch (ReflectiveOperationException ex) { throw new AssertionError(ex); }
    }

    public static void main(String[] args) {
        physics();
        ordered();
        held(true);
        held(false);
        leftAlone();
        spreadLeftAlone();
        season();
        searched();
        reoffered();
        frontier();
        frontierCut();
        frontierRange();
        acceleratedOldPlant();
        promise();
        rushed();
        abroad();
        cancelled();
        cancelledSamePlant();
        preparedPlant();
        money();
        OUT.println("PowerWiresCheck: " + fails + " failures");
        if (fails > 0) System.exit(1);
    }
}
