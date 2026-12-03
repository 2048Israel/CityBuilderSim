package ham.citybuildersim;

import ham.citybuildersim.ui.FollowBench;
import ham.citybuildersim.ui.FrameBench;
import ham.citybuildersim.ui.MapBench;
import ham.citybuildersim.ui.PlaceBench;
import ham.citybuildersim.ui.UserInterface;
import ham.citybuildersim.sectors.Construction;
import javafx.scene.input.KeyCode;

import java.io.OutputStream;
import java.io.PrintStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * The map's hooks hold: a click on a building opens its card with its owner told right and the model's own figures, and a page
 * that lights its buildings lights those and nothing else (UX5: MapBuildings, CityMap's WHAT STANDS WHERE, ui/MapLit,
 * ui/MapCards).
 *
 * WHY (UX5, 2026-11-30). UX1's mockups 2, 5 and 9 make the map the pages' ground, so it has to say what stands on it: whose a
 * building is, what it does and costs, and where the buildings a page is about are. A card that names the wrong owner, a figure
 * worked out in the screen, or an outline on a building that is not of the set says something false of the city in front of the
 * player's eyes, and no other harness reads the map against the model.
 *
 * WHAT THIS HAS TO PROVE:
 *
 *   1. WHOSE. Every kind of the catalog is the city's, a sector's or the bank's, by the model's own ownership: a school and a
 *      police station the city's, the Strategic Reserve and a sea terminal the city's though a market page builds them, a
 *      fabrication shop Manufacturing's, a house the landlords', a bank branch the bank's.
 *
 *   2. THE CARD'S FIGURES ARE THE MODEL'S. For every kind: what it does is BuildCard's of one that stands, its posts the
 *      template's, its cost BuildCard.runningCost() where its employer offers every post, its counts the building manager's;
 *      and a sector's kinds' filled posts add up to the sector's workers.
 *
 *   3. WHAT STANDS WHERE IS WHAT THE MAP PAINTS, plot for plot, on a coast with every kind the map can place: every plot the
 *      painter gives a building lies in a box of that kind, every box holds a plot of it, and asking for one kind finds no other.
 *
 *   4. A CLICK OPENS THE CARD, in the real window, for every kind the city's map draws: its kind, its owner, its figure, its
 *      staff and its cost as the getters have them, beside the building and inside the view, the building outlined.
 *
 *   5. THE CARD CLOSES on Esc (which opens no menu), on its ×, on a click on no building, with the land office's tools, when
 *      its building is pulled down, and with another city; another building's click replaces it; a month keeps it, sets its
 *      figures and keeps the view; its link opens its page.
 *
 *   6. A SET LIT IS LIT AND NOTHING ELSE. The buildings outlined are every one of the set in view and no other, and the canvas
 *      differs from the same view unlit inside their outlines alone; far out, the districts that hold any are tinted; put out,
 *      the picture is the one before.
 *
 *   7. A PAGE LIGHTS ITS BUILDINGS. A business's books in the panel light its works while the page is up; laid wide, "On the
 *      map" brings the map forward with them lit and a legend that leads back; a system's page, the infrastructure's and Build's
 *      order light theirs; a page about no building lights nothing and has no such button; Esc puts a set lit by hand out.
 *
 *   8. A NEED LIGHTS THE KINDS THAT ANSWER IT, and no district is tinted by it (the model has no need's figure by district).
 *
 *   9. THE KEY FOLDS TO ITS DOOR by the zoom, from its own head too.
 *
 *  10. ANOTHER CITY FORGETS what was open and lit, and every figure, flag and word of the map and the parts over it (NGR1).
 *
 *  11. A GROWN CITY COSTS WHAT IS IN VIEW (REV-UX5): past the most outlined no building is made, a frame drawn again reads no box,
 *      a change elsewhere reads none but indexes the yards and the shore's works again once, and a pointer reads its own tile; and
 *      so for what stands in no plan, hundreds of mines and wells on their sites, the shore's works and the railway's yard, each
 *      counted once however many tiles it reaches over.
 *
 *  12. A SITTING ON THE PLAIN GROUND REPLAYS TO THE SAME BUILDINGS (REV-UX5): its view is logged with the click, Follow puts it on,
 *      and the cards open in their turn, a month loaded or not; after a turn of the wheel, a drag and a key held too, which a replay
 *      eases in, each click is in the view it was made in, to the last digit, and opens its building with no card logged;
 *      a Follow joined again mid-month has the log's card.
 *
 *  13. THE GLOBE HIDES THE CARD, whose building it does not draw, and the plane shows it again (REV-UX5).
 *
 *  14. A KIND IS PLACED ON THE MAP (UX7): the button on Build's card starts it, the page in the panel and the map where its buildings
 *      are drawn one by one, every one of the kind lit; its tag says "fits" on the city's bare dry ground, and why not on a building,
 *      on water, past the city's ground and too far out, in the Build button's words where the order is held, and that the map picks
 *      where a road stands; a click where it fits orders one, and none where it does not, nor opens a card; another kind's tile goes
 *      on with that kind; Esc, another category, another page and another city stop it, and from the bare ground it goes on there.
 *      Its ghost is on the map's picture, its edge by whether it fits, gone with the pointer and with Esc, its tag clear of what stands
 *      over the map; a second click of a double orders none; Esc stops it from the count's field; an order from the bare ground leaves
 *      the ticket, a set lit by hand and the page Build was left on; what it read of the plots is kept only while they are as it read
 *      them; a replay's months go on with it, and another city opened stops it; on Earth steep ground is no place for it, ground that
 *      is not in hand is not one yet, and on the globe no click orders (REV-UX7B).
 *  15. A TILE IN VIEW IS COUNTED WHOLE (EDL1): a site that reaches over from the next district onto a tile partly in view is
 *      counted and tints it wherever on that tile the view begins or ends, on each of its four sides.
 *
 *  16. WHAT STANDS ON THE SEA IS LIT (EDL1): a platform on its jacket's plot, its wells each on their own, those of the kinds lit
 *      and no other, where no district is, off the coast and at the world's far corner; counted before one is made, indexed
 *      once a change of the oil at sea.
 *
 *  17. THE GLOBE'S VIEW IS HELD TOO (EDL1): a sitting on the ground of a city on Earth, near and far out, followed, has the log's
 *      views and no other through the wheel, a drag and a key held, and ends in its last.
 */
public class MapHooksCheck {

    static int fails = 0;
    static PrintStream out = System.out;

    static void check(String label, boolean ok) { check(label, ok, ""); }

    static void check(String label, boolean ok, String detail) {
        if (!ok) fails++;
        out.printf("%-118s %s%s%n", label, ok ? "OK" : "FAIL", ok || detail.isEmpty() ? "" : "  " + detail);
    }

    /** The ground bought for the town's kinds: a square of twice GROUND plots a side, from GROUND_FROM plots east of its middle. */
    static final int GROUND = 2 * World.DISTRICT, GROUND_FROM = World.DISTRICT;

    /** How far past a lit building's box its outline may draw, in pixels: the stroke, and a pixel's blending. */
    static final int OUTLINE_PX = 4;

    /** The middle view's scale, at L1 (a window this wide has no L2: it holds too many tiles), and the far one's, in pixels a plot. */
    static final double MIDDLE = 2, FAR = 0.02;

    /** The share of their posts the builders offer in section 2's layoffs: of hardly any kind's posts a whole number. */
    static final double LAID_OFF = 0.437;

    /** Section 11's wide view, at L1 on its sheet, and its near one, with fewer than the most outlined in it, in pixels a plot. */
    static final double GROWN_VIEW = 1.5, GROWN_NEAR = 16;

    /** Section 11's city: the districts a side, the buildings of each small kind it is given, and how many of its buildings the pointer is put on. */
    static final int GROWN_SIDE = 5, GROWN_EACH = 1_200, POINTED = 400;

    /** The most works of a kind that takes several sites that section 11 stands on its ground, and that ground's districts a side. */
    static final int SITED_MOST = 24, SITED_SIDE = 8;

    /** The coast section 15 works every site of, in districts a side: enough that a site reaches over each side of its district. */
    static final int EDGE_SIDE = 14;

    /** The coast section 11 works every site of: the districts a side, the least sites and the least boxes in its view. */
    static final int MINED_SIDE = 8, MINED_LEAST = 300, MINED_IN_VIEW = 100;

    /** Before a step of section 12's sitting (ms), so that the log's events and the copy's frames are apart. */
    static final long STEP_MS = 900;

    /** How long section 12 holds a key (ms). */
    static final long HELD_MS = 120;

    /** How long section 12 waits for the recording's months to be written (ms). */
    static final long WRITTEN_MS = 60_000;

    /** Section 14's scales, its buildings drawn one by one and not (pixels a plot), and how far out of the city it looks for water (plots). */
    static final double PLACE_NEAR = 8, PLACE_FAR = 1.5;
    static final int WATER_OUT = 4_000;

    /** The place on Earth section 13's city is founded at. */
    static final String EARTH_SPOT = "Medellin";

    /** How far from its centre the Earth city's steep ground is looked for (plots). */
    static final int STEEP_OUT = 1_000;

    /** Frames drawn with nothing moved, the most months waited for a map whose plots have moved, and the houses opened in each for one whose tile has. */
    static final int STILL_FRAMES = 5, MONTHS_MOVED = 3, MONTHS_BUILT = 6, HOMES_BUILT = 40;

    /** The share of the tag's middle that is another colour than the map's under it: its ground is all but opaque. */
    static final double TAG_SHARE = 0.9;

    /** How far into the tile the view of section 15 begins or ends, in plots: past where a site's own district was looked for, and past the site. */
    static final int EDGE_IN = 20;

    /** How many times section 15 asks a view's plans: one waits for its neighbours'. */
    static final int PLAN_PASSES = 6;

    /** The most sites section 15 puts a view beside on each of its sides. */
    static final int EDGE_SITES = 12;

    /** The least kinds the coast's map has to paint for section 3, and the young town's ground has to hold for section 4. */
    static final int PAINTED_LEAST = 150, CLICKED_LEAST = 100;

    /** How long the map is given to stop drawing before its picture is taken (ms). */
    static final long IDLE_MS = 8000;

    public static void main(String[] args) throws Exception {
        String cannot = FrameBench.startJavaFx();
        if (cannot != null) {
            out.println("MapHooksCheck: skipped, JavaFX cannot start here (" + cannot + ")");
            System.exit(0);
        }
        try {
            run();
        } catch (Throwable t) {
            t.printStackTrace(out);
            fails++;
        }
        out.println(fails == 0 ? "MapHooksCheck: all OK" : "MapHooksCheck: " + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    /** Run with the game's own lines to the console kept out of the check's. */
    interface Act<T> { T run() throws Exception; }

    static <T> T quiet(Act<T> a) throws Exception {
        PrintStream real = System.out;
        System.setOut(new PrintStream(OutputStream.nullOutputStream()));
        try {
            return a.run();
        } finally {
            System.setOut(real);
        }
    }

    static BuildingsTemplate kind(Game g, String name) {
        for (BuildingsTemplate t : g.getBuildingManager().getTemplates()) if (t.getName().equals(name)) return t;
        throw new IllegalArgumentException("no kind " + name);
    }

    static void run() throws Exception {
        whatStandsWhere();

        GameFiles files = GameFiles.scratch("maphookscheck");
        GamePrefs prefs = GamePrefs.load(files);
        prefs.setFullScreen(false);
        prefs.setConstructionOpen(false);
        prefs.save(files);
        // The playtest's young town with one of every kind the map can draw on dry land, opened: the month after puts them on the map.
        Game g = quiet(() -> ham.citybuildersim.ui.FollowBench.fx(() -> {
            Game city = LongPlaytest.probeTodayCity(files, null);
            BuildingManager bm = city.getBuildingManager();
            // Ground for them east of what it has, and those the sections ask for by name first.
            double[] centre = LandMap.centre(city.getLandManager().getCityLand());
            long cx = Math.floorDiv((long) centre[0], World.TILE) * World.TILE, cy = Math.floorDiv((long) centre[1], World.TILE) * World.TILE;
            city.getLandManager().buyRectForTest(cx + GROUND_FROM, cy - GROUND, cx + GROUND_FROM + 2 * GROUND, cy + GROUND, city.getMonth());
            for (String name : List.of("Elementary School", "Fabrication Shop", "Walk-in Clinic", "Police Station", "Wind Farm", "Commercial Bank", "Truck Depot")) {
                if (bm.getQuantity(kind(city, name).getId()) == 0) bm.addStack(kind(city, name), 1, true);
            }
            city.toggleNextMonth();
            for (BuildingsTemplate t : List.copyOf(bm.getTemplates())) {
                if (BuildingVisual.of(t).drawn() && BuildingVisual.of(t).site() == null && bm.getQuantity(t.getId()) == 0) bm.addStack(t, 1, true);
            }
            city.toggleNextMonth();
            return city;
        }));
        whose(g);
        figures(g);

        MapBench b = quiet(() -> new MapBench(g));
        double[] win = b.frame.window();
        out.printf("the window at %.0fx%.0f, the playtest's young town with every kind at month %d%n", win[0], win[1], g.getMonth());
        clicks(g, b);
        closes(g, b);
        lit(g, b);
        pages(g, b);
        needs(g, b);
        key(b);
        // Last: another city forgets what was open.
        quiet(() -> { b.light(MapBuildings.works(g, g.getSectors().byKey(Sectors.MANUFACTURING))); return null; });
        out.println("--- 10. another city: nothing of the last one's is open or lit ---");
        check("fixture: a set is lit", b.lit() != null && b.legendBox() != null);
        b.frame.anotherCity();
        check("another city forgets the card and the set", b.opened() == null && b.lit() == null && b.legendBox() == null && b.cardBox() == null);
        // ...asked with the map on the ground, as a founding or a load finds it; another city truly opened after.
        b.frame.open("ground", null, null);
        Set<String> names = new HashSet<>();
        List<String> still = quiet(() -> keeps(b, names));
        b.frame.anotherCity();
        still.removeAll(NewGameCheck.SHOWN.keySet());
        check("...and every figure, flag and word of the frame, the alerts' row, the needs, the card, the lit set and the map (" + names.size() + "), or it is named as the window's", still.isEmpty() && names.size() > 100, still.toString());
        check("...and every one so named is there to be", names.containsAll(NewGameCheck.SHOWN.keySet()), NewGameCheck.SHOWN.keySet().stream().filter(n -> !names.contains(n)).toList().toString());
        grown();
        Path folder = followed(g, b);
        placing(g, b);
        inAReplay(g, b, folder);
        b.frame.shut();
        onTheGlobe();
        pastTheEdge();
        atSea();
        heldOnTheGlobe();
    }

    /** What the map and the parts over it keep of a city (NewGameCheck 19's question, in a window shown): each number, flag, word and choice set to what it is not, another city opened as Found and Load open one, and what is still so, by name; put back after. */
    static List<String> keeps(MapBench b, Set<String> names) throws Exception {
        record Put(Object on, Field f, String name, Object was, Object put) { }
        return FollowBench.fx(() -> {
            List<Put> all = new ArrayList<>();
            List<Object> parts = new ArrayList<>(b.shownParts());
            for (int i = 0; i < parts.size(); i++) for (Field f : parts.get(i).getClass().getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers()) || f.isSynthetic()) continue;
                f.setAccessible(true);
                Object o = parts.get(i), was = f.get(o);
                if (was != null && !parts.contains(was) && (was instanceof MapTiles || was.getClass().getEnclosingClass() == DepositMarks.class && !was.getClass().isRecord())) parts.add(was);
                if (Modifier.isFinal(f.getModifiers()) || f.getName().equals("expanded")) continue;     // where the canvas stands: the scene says so
                Object put = NewGameCheck.poison(f.getType(), was);
                if (put == null) continue;
                String name = o.getClass().getSimpleName() + "." + f.getName();
                names.add(name);
                all.add(new Put(o, f, name, was, put));
            }
            for (Put p : all) p.f.set(p.on, p.put);
            for (String step : List.of("leaveTheLastCity", "anotherCity")) {   // what foundCity() and loadSlot() do before they open it
                Method m = UserInterface.class.getDeclaredMethod(step);
                m.setAccessible(true);
                m.invoke(b.window());
            }
            List<String> still = new ArrayList<>();
            for (Put p : all) if (p.put.equals(p.f.get(p.on))) {
                still.add(p.name);
                p.f.set(p.on, p.was);
            }
            return still;
        });
    }

    /* ----- 1 and 2: the model ----- */

    static void whose(Game g) {
        out.println("--- 1. whose a building is, by the model's own ownership ---");
        String[][] known = { { "Elementary School", "The city's" }, { "Police Station", "The city's" }, { "Walk-in Clinic", "The city's" },
                { "Wind Farm", "The city's" }, { "Strategic Reserve", "The city's" }, { "Container Terminal", "The city's" },
                { "Fabrication Shop", "The market's · Manufacturing" }, { "Mixed Farm", "The market's · Agriculture" },
                { "Truck Depot", "The market's · Freight" }, { "House", "The market's · Real Estate" }, { "Commercial Bank", "The market's · the bank" } };
        for (String[] k : known) {
            String said = MapBench.owner(MapBuildings.card(g, kind(g, k[0])));
            check("a " + k[0] + ": " + k[1].replace(" · ", ", "), k[1].equals(said), "said " + said);
        }
        int wrong = 0, city = 0, market = 0, bank = 0;
        for (BuildingsTemplate t : g.getBuildingManager().getTemplates()) {
            MapBuildings.Card c = MapBuildings.card(g, t);
            boolean citys = BuildCard.citys(t);
            boolean ok = switch (c.owner()) {
                case CITY -> citys && c.citys() && c.sector() == null;
                case SECTOR -> !citys && t.isOwnedBySector() && c.sector() != null && c.sector().key().equals(t.getSector());
                case BANK -> !citys && !t.isOwnedBySector() && c.sector() == null;
            };
            if (!ok) wrong++;
            if (c.owner() == MapBuildings.Owner.CITY) city++; else if (c.owner() == MapBuildings.Owner.SECTOR) market++; else bank++;
        }
        check("every kind of the catalog by its template's owner (" + city + " the city's, " + market + " the sectors', " + bank + " the bank's)",
                wrong == 0 && city > 0 && market > 0 && bank > 0, wrong + " wrong");
    }

    static void figures(Game g) {
        out.println("--- 2. the card's figures are the model's getters' ---");
        BuildingManager bm = g.getBuildingManager();
        int words = 0, does = 0, posts = 0, counts = 0, cost = 0, compared = 0;
        StringBuilder odd = new StringBuilder();
        double[] fill = g.getPopulationManager().getJobFillRate();
        for (BuildingsTemplate t : bm.getTemplates()) {
            MapBuildings.Card c = MapBuildings.card(g, t);
            BuildCard.Figures f = BuildCard.standing(g, t);
            if (f.verb() == null || f.verb().isBlank() || f.words() == null || !Double.isFinite(f.figure())) {
                words++;
                odd.append(' ').append(t.getName());
            }
            if (f.figure() != c.does().figure() || !f.verb().equals(c.does().verb()) || !f.words().equals(c.does().words())) does++;
            if (c.posts() != t.getTotalJobs() || c.filled() < 0 || c.filled() > c.posts() + 1e-9) posts++;
            BuildingsStacks stack = bm.getStack(t);
            if (c.standing() != bm.getQuantity(t.getId()) || c.onSite() != (stack == null ? 0 : stack.getUnderConstruction())) counts++;
            // Where the employer offers every post, the card's cost is Build's own running cost of a standing one, to the cent.
            double full = 0;
            for (JobType j : JobType.values()) full += t.getJobs(j) * fill[j.ordinal()];
            if (Math.abs(full - c.filled()) < 1e-9) {
                compared++;
                double run = BuildCard.runningCost(g, NewUnit.standing(t));
                if (Math.abs(run - c.cost()) > 1e-6 * Math.max(1, run)) {
                    cost++;
                    odd.append(' ').append(t.getName()).append(' ').append(c.cost()).append('/').append(run);
                }
            }
        }
        int kinds = bm.getTemplates().size();
        check("what each of " + kinds + " kinds does has its verb, its words and a figure", words == 0, words + ":" + odd);
        check("...and is BuildCard's of one that stands", does == 0, does + " differ");
        check("its posts are the template's, and no more are filled", posts == 0, posts + " differ");
        check("how many stand and are on site are the building manager's", counts == 0, counts + " differ");
        check("its cost is BuildCard's running cost of one that stands (" + compared + " kinds whose every post is offered)", cost == 0 && compared > kinds / 2, cost + ":" + odd);

        StringBuilder off = new StringBuilder();
        int staffed = 0;
        for (Sector s : g.getSectors().all()) {
            double sum = 0;
            for (BuildingsTemplate t : bm.getTemplates()) {
                // The kinds it owns, and the city's sea terminals it works, whose crews are on its books (MapBuildings.works()).
                if (s.key().equals(t.isOwnedBySector() ? t.getSector() : t.getOperator())) sum += MapBuildings.filled(g, t) * bm.getQuantity(t.getId());
            }
            double workers = s.getWorkers();
            if (workers > 0) staffed++;
            if (Math.abs(sum - workers) > 1e-6 * Math.max(1, workers)) off.append(' ').append(s.label()).append(String.format(" %.3f/%.3f", sum, workers));
        }
        check("a sector's kinds' filled posts add up to its workers (" + staffed + " sectors with any)", off.length() == 0 && staffed > 5, off.toString());

        // A figure of nothing: a lab makes no good, and its card said "exports 0 a month" (REV-UX5 4).
        int labs = 0, notLabs = 0;
        StringBuilder nothing = new StringBuilder();
        for (BuildingsTemplate t : bm.getTemplates()) {
            BuildCard.Figures f = MapBuildings.card(g, t).does();
            if (ResearchView.isLab(t)) {
                labs++;
                if (!"holds ".equals(f.verb()) || f.figure() != Research.LAB_POSTS || !f.words().contains("research posts")) notLabs++;
            }
            if (f.verb().startsWith("exports") && f.figure() == 0) nothing.append(' ').append(t.getName());
        }
        check("a Research Lab's card says the research posts it holds (" + labs + " of them)", labs > 0 && notLabs == 0, notLabs + " do not");
        check("no kind's card says it exports nothing", nothing.length() == 0, nothing.toString());
        layoffs(g);
    }

    /** The builders laid off to a share that is no whole number of most kinds' posts: the cards add up to the books all the same (REV-UX5 3). */
    static void layoffs(Game g) {
        BuildingManager bm = g.getBuildingManager();
        Construction c = g.getSectors().construction();
        double was = c.getPostsOfferedShare();
        double[] wages = g.getPopulationManager().getWagesPerType();
        c.strikeCrews(LAID_OFF * c.getAverageFill(), 1);
        c.updateWages(wages, c.postsPerTier());
        JobType[] types = JobType.values();
        long[] raw = bm.getJobArrayBySector(c.key()), said = bm.getPostsOfferedBySector(c.key());
        int parts = 0, kinds = 0;
        for (int j = 0; j < types.length; j++) if (raw[j] > 0 && Math.abs(raw[j] * c.getPostsOfferedShare() - said[j]) > 1e-3) parts++;
        double[] sum = new double[types.length];
        double staff = 0, pay = 0;
        for (BuildingsTemplate t : bm.getTemplates()) {
            long n = bm.getQuantity(t.getId());
            if (n == 0 || !t.isOwnedBySector() || !c.key().equals(t.getSector())) continue;
            kinds++;
            double[] offered = MapBuildings.offered(g, t);
            for (int j = 0; j < types.length; j++) sum[j] += n * offered[j];
            staff += n * MapBuildings.filled(g, t);
            pay += n * (MapBuildings.cost(g, t) - t.getUpkeep());
        }
        StringBuilder off = new StringBuilder();
        for (int j = 0; j < types.length; j++) if (Math.abs(sum[j] - said[j]) > 1e-6) off.append(' ').append(types[j]).append(String.format(" %.4f/%d", sum[j], said[j]));
        check(String.format("fixture: the builders offer %.3f of their posts, no whole number of them in %d job types, over %d kinds", c.getPostsOfferedShare(), parts, kinds),
                Math.abs(c.getPostsOfferedShare() - LAID_OFF) < 1e-9 && parts > 1 && kinds > 1);
        check("...their kinds' cards' posts add up to the posts the books offer, job type by job type", off.length() == 0, off.toString());
        check("...their staff to the sector's workers", Math.abs(staff - c.getWorkers()) < 1e-6 * Math.max(1, staff), String.format("%.6f of %.6f", staff, c.getWorkers()));
        check("...and their pay to its payroll", pay > 0 && Math.abs(pay - c.getPayroll()) < 1e-6 * pay, String.format("%.4f of %.4f", pay, c.getPayroll()));
        c.strikeCrews(was * c.getAverageFill(), 1);
        c.updateWages(wages, c.postsPerTier());
    }

    /* ----- 3: the map against the painter ----- */

    static void whatStandsWhere() {
        out.println("--- 3. what stands where is what the map paints, plot for plot ---");
        List<BuildingsTemplate> catalog = new BuildingCatalog().load();
        BuildingVisual.Type[] types = BuildingVisual.table(catalog);
        String[] names = new String[types.length];
        for (BuildingsTemplate t : catalog) names[t.getId()] = t.getName();
        World w = World.of(Founding.DEFAULT_WORLD_SEED);
        long[] counts = MapCheck.shoreCounts(types);
        for (BuildingVisual.Type t : types) if (t != null && t.drawn() && counts[t.id()] == 0) counts[t.id()] = t.site() == null ? 2 : 1;
        CityMap m = MapCheck.coastal(Founding.DEFAULT_WORLD_SEED, w.foundingX() - CityMap.DISTRICT, w.foundingY(), types, MapCheck.SHORE_SIDE, counts);

        long[] box = MapCheck.tilesOf(m);
        int side = (int) Math.max(box[2], box[3]) * World.TILE;
        int[] painted = new int[side * side];
        long x0 = box[0] * World.TILE, y0 = box[1] * World.TILE;
        TilePainter.Input in = new TilePainter.Input();
        TilePainter.Painted p = new TilePainter.Painted();
        long plots = 0;
        Set<Integer> kinds = new HashSet<>();
        for (long ty = box[1]; ty < box[1] + box[3]; ty++) {
            for (long tx = box[0]; tx < box[0] + box[2]; tx++) {
                m.tileInput(tx, ty, in);
                TilePainter.paint(in, p);
                for (int i = 0; i < TilePainter.PLOTS; i++) {
                    int type = LandMap.buildingAt(in, p, i);
                    if (type < 0) continue;
                    plots++;
                    kinds.add(type);
                    int x = (int) (tx * World.TILE - x0) + i % World.TILE, y = (int) (ty * World.TILE - y0) + i / World.TILE;
                    painted[y * side + x] = type + 1;
                }
            }
        }
        boolean[] all = new boolean[types.length];
        java.util.Arrays.fill(all, true);
        check("fixture: every plan of the coast is drawn", MapBench.plan(m));
        List<CityMap.Standing> standing = MapBench.standing(m, all);
        int[] held = new int[side * side];
        int empty = 0, sites = 0, apart = 0;
        StringBuilder odd = new StringBuilder();
        Set<Integer> boxed = new HashSet<>();
        for (CityMap.Standing s : standing) {
            boxed.add(s.type());
            if (types[s.type()].site() != null) sites++;
            if (m.districtOfTile(Math.floorDiv(s.x(), World.TILE), Math.floorDiv(s.y(), World.TILE)) == null) apart++;
            boolean any = false;
            for (long y = s.y(); y < s.y() + s.h(); y++) {
                for (long x = s.x(); x < s.x() + s.w(); x++) {
                    int at = (int) (y - y0) * side + (int) (x - x0);
                    if (x < x0 || y < y0 || x >= x0 + side || y >= y0 + side) continue;
                    any |= painted[at] == s.type() + 1;
                    held[at] = s.type() + 1;
                }
            }
            if (!any && empty++ < 3) odd.append(' ').append(names[s.type()]).append(" at ").append(s.x()).append(',').append(s.y()).append(' ').append(s.w()).append('x').append(s.h());
        }
        long missed = 0;
        StringBuilder miss = new StringBuilder();
        for (int i = 0; i < painted.length; i++) {
            if (painted[i] != 0 && painted[i] != held[i] && missed++ < 3) {
                miss.append(' ').append(names[painted[i] - 1]).append(" at ").append(x0 + i % side).append(',').append(y0 + i / side)
                        .append(held[i] == 0 ? " in no box" : " in a box of " + names[held[i] - 1]);
            }
        }
        out.printf("      the playtest's coast, %d districts: %,d buildings of %d kinds in %,d painted plots; %d on deposits' sites, %d boxes starting off the city's districts%n",
                m.districts().size(), standing.size(), boxed.size(), plots, sites, apart);
        check("fixture: buildings in plans, yards, works on the shore and sites (" + kinds.size() + " kinds painted)", kinds.size() >= PAINTED_LEAST && sites > 0 && !m.shore().works().isEmpty());
        check("every plot painted with a building lies in a box of its kind", missed == 0, missed + ":" + miss);
        check("every box of a kind holds a plot painted with it", empty == 0, empty + ":" + odd);
        check("the kinds with a box are the kinds painted", boxed.equals(kinds), "boxed " + boxed.size() + ", painted " + kinds.size());

        // One kind asked for alone, kind by kind: no other comes, and the counts add up to the whole.
        long sum = 0;
        boolean other = false;
        StringBuilder less = new StringBuilder();
        for (int type : boxed) {
            boolean[] one = new boolean[type + 1];
            one[type] = true;
            List<CityMap.Standing> got = MapBench.standing(m, one);
            sum += got.size();
            for (CityMap.Standing s : got) other |= s.type() != type;
            List<CityMap.Standing> lost = new ArrayList<>(standing.stream().filter(s -> s.type() == type).toList());
            lost.removeAll(got);
            for (CityMap.Standing s : lost) less.append(' ').append(names[type]).append(" at ").append(s.x()).append(',').append(s.y());
        }
        check("asked for one kind at a time no other comes, and they add up to them all (" + sum + ")", !other && sum == standing.size(), sum + " of " + standing.size() + ":" + less);
        int asked = 0, wrongAt = 0;
        for (CityMap.Standing s : standing) {
            if (asked >= 400) break;
            asked++;
            CityMap.Standing at = m.standingAt(s.type(), s.x() + s.w() / 2, s.y() + s.h() / 2);
            if (at == null || at.type() != s.type() || !at.holds(s.x() + s.w() / 2, s.y() + s.h() / 2)) wrongAt++;
        }
        check("the building of a kind at a plot of its box is found (" + asked + " asked)", wrongAt == 0, wrongAt + " not");
        int type = standing.get(0).type();
        check("...and none of a kind where none stands", m.standingAt(type, x0 - 4 * World.TILE, y0 - 4 * World.TILE) == null && m.standingAt(-1, standing.get(0).x(), standing.get(0).y()) == null);
    }

    /* ----- 4 and 5: the card in the window ----- */

    static boolean inside(double[] inner, double[] view) {
        return inner[0] >= 0 && inner[1] >= 0 && inner[0] + inner[2] <= view[2] + 0.5 && inner[1] + inner[3] <= view[3] + 0.5;
    }

    /** Whether a card's box {x, y, w, h} and a building's {left, top, right, bottom} have no point in common. */
    static boolean clear(double[] card, double[] b) {
        return card[0] >= b[2] || card[0] + card[2] <= b[0] || card[1] >= b[3] || card[1] + card[3] <= b[1];
    }

    /** One building of each kind the city's map draws. */
    static List<CityMap.Standing> oneOfEach(Game g, MapBench b) throws Exception {
        boolean[] drawn = new boolean[g.getBuildingManager().getTemplates().size() + 64];
        for (BuildingsTemplate t : g.getBuildingManager().getTemplates()) drawn[t.getId()] = BuildingVisual.of(t).drawn();
        List<CityMap.Standing> one = new ArrayList<>();
        Set<Integer> had = new HashSet<>();
        for (CityMap.Standing s : b.all(drawn)) if (had.add(s.type())) one.add(s);
        return one;
    }

    static BuildingsTemplate template(Game g, int type) { return g.getBuildingManager().getTemplate(type); }

    static void clicks(Game g, MapBench b) throws Exception {
        out.println("--- 4. a click on each kind of building opens its card, its owner and its figures told right ---");
        List<CityMap.Standing> one = oneOfEach(g, b);
        double[] view = b.frame.groundBox();
        int unseen = 0, unopened = 0, wrongWords = 0, badly = 0, unmarked = 0, city = 0, market = 0, bank = 0;
        StringBuilder odd = new StringBuilder();
        for (CityMap.Standing s : one) {
            BuildingsTemplate t = template(g, s.type());
            double[] at = b.show(s, MapBench.NEAR);
            if (at == null) {
                unseen++;
                odd.append(" [unseen ").append(t.getName()).append(']');
                continue;
            }
            b.click(at[0], at[1]);
            CityMap.Standing open = b.opened();
            double[] card = b.cardBox();
            if (open == null || open.type() != t.getId() || card == null) {
                unopened++;
                odd.append(" [unopened ").append(t.getName()).append(']');
                continue;
            }
            MapBuildings.Card c = MapBuildings.card(g, t);
            if (c.owner() == MapBuildings.Owner.CITY) city++; else if (c.owner() == MapBuildings.Owner.SECTOR) market++; else bank++;
            List<String> words = b.cardWords();
            boolean told = words.contains(t.getName()) && ham.citybuildersim.ui.BuildingLook.icon(t).equals(b.cardIcon()) && words.contains(MapBench.owner(c)) && words.contains(MapBench.figure(c.does()))
                    && words.contains(MapBench.money(c.cost()))
                    && (c.posts() == 0 ? !words.contains("Staff") : words.contains(MapBench.people(c.filled()) + " of " + MapBench.people(c.posts())));
            if (!told) {
                wrongWords++;
                odd.append(" [").append(t.getName()).append(": ").append(words).append(']');
            }
            double[] box = b.boxOf(open);
            if (box == null || !inside(card, view) || (box[2] - box[0] < 400 && box[3] - box[1] < 400 && !clear(card, box))) {
                badly++;
                odd.append(" [").append(t.getName()).append(" card ").append(FrameCheck.box(card)).append(" building ").append(java.util.Arrays.toString(box)).append(']');
            }
            if (!open.equals(b.marked())) unmarked++;
        }
        check("every kind the city's map draws is drawn where the map says one stands (" + one.size() + " kinds)", unseen == 0 && one.size() >= CLICKED_LEAST, unseen + " unseen" + odd);
        check("a click on each opens its own card (" + city + " the city's, " + market + " the market's, " + bank + " the bank's)",
                unopened == 0 && city > 30 && market > 50 && bank == 1, unopened + " not" + odd);
        check("...its icon, its name, its owner, its figure, its staff and its cost a month the model's getters', as the window formats them", wrongWords == 0, wrongWords + " not" + odd);
        check("...beside the building and inside the view", badly == 0, badly + " not" + odd);
        check("...and the building outlined", unmarked == 0, unmarked + " not");
    }

    /** The card of a kind opened by a click; whether it opened. */
    static boolean openOn(Game g, MapBench b, String name) throws Exception {
        BuildingsTemplate t = kind(g, name);
        boolean[] wanted = new boolean[t.getId() + 1];
        wanted[t.getId()] = true;
        for (CityMap.Standing s : b.all(wanted)) {
            double[] at = b.show(s, MapBench.NEAR);
            if (at == null) continue;
            b.click(at[0], at[1]);
            CityMap.Standing open = b.opened();
            return open != null && open.type() == t.getId();
        }
        return false;
    }

    static void closes(Game g, MapBench b) throws Exception {
        out.println("--- 5. the card closes, and a month keeps it ---");
        check("fixture: a school's card is open, the city's", openOn(g, b, "Elementary School") && b.cardWords().contains("The city's"));
        check("another building's click opens its own in its place: an investor's works", openOn(g, b, "Fabrication Shop")
                && b.cardWords().contains("The market's · Manufacturing") && !b.cardWords().contains("The city's"));
        b.frame.key(KeyCode.ESCAPE);
        check("Esc closes it, and opens no menu", b.opened() == null && b.cardBox() == null && b.marked() == null && FrameBench.ground().equals(b.frame.screen()), b.frame.screen());

        openOn(g, b, "Elementary School");
        double[] bare = b.bareGround();
        b.click(bare[0], bare[1]);
        check("a click on no building closes it", b.opened() == null && b.cardBox() == null);

        openOn(g, b, "Elementary School");
        b.press(false, "×");
        check("its × closes it", b.opened() == null && b.cardBox() == null);

        check("fixture: open again", openOn(g, b, "Elementary School"));
        CityMap.Standing was = b.opened();
        double[] view = b.view();
        quiet(() -> { b.frame.month(); return null; });
        MapBuildings.Card c = MapBuildings.card(g, kind(g, "Elementary School"));
        check("a month keeps it on the same building, the view where it was, its figures the new month's",
                was.equals(b.opened()) && java.util.Arrays.equals(view, b.view()) && b.cardWords().contains(MapBench.money(c.cost()))
                        && b.cardWords().contains(MapBench.people(c.filled()) + " of " + MapBench.people(c.posts())), b.cardWords().toString());

        double[] at = b.cardBox();
        b.lookAt(view[0] + 6, view[1], view[2]);
        double[] moved = b.cardBox();
        check("the card follows its building as the map moves", at != null && moved != null && moved[0] < at[0] - 20);
        b.lookAt(view[0] + 4000, view[1], view[2]);
        check("...is out of sight with it off the view", b.cardBox() == null && was.equals(b.opened()));
        b.lookAt(view[0], view[1], view[2]);
        check("...and back with it", b.cardBox() != null);

        b.frame.open("land-map", null, null);
        check("the land office's tools put it away", b.frame.landTools() && b.opened() == null && b.cardBox() == null);
        b.frame.open("ground", null, null);

        check("fixture: open again, on the plain ground", openOn(g, b, "Elementary School"));
        quiet(() -> {
            ham.citybuildersim.ui.FollowBench.fx(() -> g.getBuildingManager().retire(kind(g, "Elementary School"), g.getBuildingManager().getQuantity(kind(g, "Elementary School").getId())));
            b.frame.month();
            return null;
        });
        check("pulled down, its card closes with it", g.getBuildingManager().getQuantity(kind(g, "Elementary School").getId()) == 0 && b.opened() == null && b.cardBox() == null);

        check("fixture: a works' card is open", openOn(g, b, "Fabrication Shop"));
        String door = b.doorOf(kind(g, "Fabrication Shop"));
        b.press(false, door);
        check("its link opens its sector's books, and the card closes (" + door + ")", b.opened() == null && "sector".equals(b.frame.tabOf(b.frame.screen())) && b.frame.crumbs().contains("Manufacturing"),
                b.frame.screen() + " " + b.frame.crumbs());
        b.frame.open("ground", null, null);
        check("fixture: a clinic's card is open", openOn(g, b, "Walk-in Clinic"));
        door = b.doorOf(kind(g, "Walk-in Clinic"));
        b.press(false, door);
        check("a city's building's link opens the system it is of (" + door + ")", b.opened() == null && "services".equals(b.frame.tabOf(b.frame.screen())) && door.startsWith(b.frame.crumbs().get(1)),
                b.frame.screen() + " " + b.frame.crumbs());
        b.frame.open("ground", null, null);
        int noDoor = 0;
        for (BuildingsTemplate t : g.getBuildingManager().getTemplates()) if (b.doorOf(t) == null || b.doorOf(t).isBlank()) noDoor++;
        check("every kind's card has a link", noDoor == 0, noDoor + " have none");

        for (double scale : new double[] { MIDDLE, FAR }) {
            b.frame.open("ground", null, null);
            openOn(g, b, "Fabrication Shop");
            CityMap.Standing shop = b.opened();
            b.frame.key(KeyCode.ESCAPE);
            b.lookAt(shop.x() + shop.w() / 2.0, shop.y() + shop.h() / 2.0, scale);
            b.frame.mapIdle(IDLE_MS);
            double[] box = b.boxOf(shop);
            b.click((box[0] + box[2]) / 2, (box[1] + box[3]) / 2);
            check("at " + scale + " px a plot, where the map draws blocks or less and no building, a click on one opens none",
                    b.level() == (scale == MIDDLE ? MapFrame.L1 : MapFrame.FAR) && b.opened() == null, "level " + b.level());
        }
    }

    /* ----- 6: a set lit ----- */

    static boolean of(MapBuildings.Lit set, List<CityMap.Standing> seen) {
        for (CityMap.Standing s : seen) if (!set.has(s.type())) return false;
        return true;
    }

    /** The buildings of a set whose boxes are in the view. */
    static Set<CityMap.Standing> inView(MapBench b, MapBuildings.Lit set) throws Exception {
        Set<CityMap.Standing> out = new HashSet<>();
        for (CityMap.Standing s : b.all(set.types())) if (b.boxOf(s) != null) out.add(s);
        return out;
    }

    /** A building in the plan of a district that counts none of its kind, or null. */
    static CityMap.Standing carried(Game g, MapBench b) throws Exception {
        CityMap m = g.getCityMap();
        for (BuildingsTemplate t : g.getBuildingManager().getTemplates()) {
            if (!MapBuildings.onMap(t) || g.getBuildingManager().getQuantity(t.getId()) <= 0) continue;
            boolean[] only = new boolean[t.getId() + 1];
            only[t.getId()] = true;
            List<CityMap.Standing> apart = new ArrayList<>();
            m.standingApart(only, apart);
            for (CityMap.Standing s : b.all(only)) {
                CityMap.District d = m.districtOfTile(Math.floorDiv(s.x(), World.TILE), Math.floorDiv(s.y(), World.TILE));
                if (d != null && CityMap.countOf(d, only) == 0 && !apart.contains(s)) return s;
            }
        }
        return null;
    }

    static void lit(Game g, MapBench b) throws Exception {
        out.println("--- 6. a set asked lit is lit and nothing else ---");
        b.frame.open("ground", null, null);
        MapBuildings.Lit set = MapBuildings.works(g, g.getSectors().byKey(Sectors.MANUFACTURING));
        boolean[] types = set.types();
        boolean right = true;
        for (BuildingsTemplate t : g.getBuildingManager().getTemplates()) {
            boolean in = t.getId() < types.length && types[t.getId()];
            right &= in == (t.isOwnedBySector() && Sectors.MANUFACTURING.equals(t.getSector()) && MapBuildings.onMap(t));
        }
        check("Manufacturing's works are its own kinds and no other's, " + set.standing() + " standing", right && set.standing() > 0);
        check("fixture: one of them in view", openOn(g, b, "Fabrication Shop"));
        b.frame.key(KeyCode.ESCAPE);
        double[] v = b.view();
        for (double scale : new double[] { MapBench.NEAR, MIDDLE }) {
            b.putOut();
            b.lookAt(v[0], v[1], scale);
            boolean still = b.frame.mapIdle(IDLE_MS);
            int[][] plain = b.picture(), again = b.picture();
            b.light(set);
            b.frame.mapIdle(IDLE_MS);
            int[][] lit = b.picture();
            List<CityMap.Standing> seen = b.outlined();
            Set<CityMap.Standing> want = inView(b, set);
            check(String.format("at %.0f px a plot every one of the set in view is outlined and nothing else (%d)", scale, seen.size()),
                    !want.isEmpty() && want.equals(new HashSet<>(seen)) && of(set, seen) && seen.size() == want.size(), seen.size() + " outlined, " + want.size() + " in view");
            boolean[] may = new boolean[plain[1].length];
            int w = plain[0][0], h = plain[1].length / w;
            for (CityMap.Standing s : seen) {
                double[] box = b.boxOf(s);
                for (int y = Math.max(0, (int) box[1] - OUTLINE_PX); y < Math.min(h, box[3] + OUTLINE_PX); y++) {
                    for (int x = Math.max(0, (int) box[0] - OUTLINE_PX); x < Math.min(w, box[2] + OUTLINE_PX); x++) may[y * w + x] = true;
                }
            }
            int noise = 0, inBox = 0, outside = 0;
            for (int i = 0; i < may.length; i++) {
                if (plain[1][i] != again[1][i]) noise++;
                if (plain[1][i] != lit[1][i]) { if (may[i]) inBox++; else outside++; }
            }
            check("...the canvas lit differs from it unlit inside their outlines alone (" + inBox + " pixels there)", still && noise == 0 && inBox > 0 && outside == 0,
                    "still " + still + ", noise " + noise + ", outside " + outside);
            b.putOut();
            b.frame.mapIdle(IDLE_MS);
            check("...and put out, it is the picture before", java.util.Arrays.equals(plain[1], b.picture()[1]) && b.outlined().isEmpty() && b.lit() == null);
        }
        CityMap.Standing carried = carried(g, b);
        check("fixture: a building stands in the plan of a district that counts none of its kind, carried there or packed", carried != null);
        if (carried != null) {
            b.show(carried, MapBench.NEAR);
            b.light(MapBuildings.kind(g, template(g, carried.type())));
            b.frame.mapIdle(IDLE_MS);
            check("...and is lit with its kind all the same (" + template(g, carried.type()).getName() + ")", b.outlined().contains(carried), b.outlined().size() + " outlined");
            b.putOut();
        }
        b.light(set);
        b.lookAt(v[0], v[1], FAR);
        int holding = 0, inSight = 0;
        for (CityMap.District d : g.getCityMap().districts()) {
            if (CityMap.countOf(d, types) == 0 && CityMap.sitesOf(d, types) == 0) continue;
            holding++;
            long[] from = g.getCityMap().originOf(d);
            if (b.boxOf(new CityMap.Standing(0, from[0], from[1], World.DISTRICT, World.DISTRICT)) != null) inSight++;
        }
        b.frame.mapIdle(IDLE_MS);
        int[] tinted = b.tinted();
        check("far out the districts that hold any are tinted and no other (" + tinted[1] + " of " + g.getCityMap().districts().size() + ")",
                b.level() == MapFrame.FAR && holding > 0 && tinted[1] == inSight && inSight == holding && b.outlined().isEmpty(), tinted[1] + " tinted, " + holding + " hold any");

        List<String> legend = b.legendWords();
        MapBuildings.Kind most = set.present().get(0);
        check("the legend says what is lit: the set, its kinds and how many of each", legend.contains(set.title()) && legend.contains(most.template().getName())
                && legend.contains(MapBench.people(most.standing())), legend.toString());
        check("...in at most " + MapBench.legendRows() + " kinds", legend.size() <= 2 * MapBench.legendRows() + 5);
        b.frame.key(KeyCode.ESCAPE);
        check("Esc puts a set lit by hand out, and opens no menu", b.lit() == null && b.legendBox() == null && FrameBench.ground().equals(b.frame.screen()));
        MapBuildings.Lit schools = MapBuildings.kind(g, kind(g, "Police Station"));
        check("one kind lights that kind alone, the city's", schools.kinds().size() == 1 && schools.kinds().get(0).citys() && schools.title().equals("Police Station"));
        b.lookAt(v[0], v[1], MapBench.NEAR);
    }

    /* ----- 7: what a page lights ----- */

    static void pages(Game g, MapBench b) throws Exception {
        out.println("--- 7. a page lights its buildings ---");
        Sector works = g.getSectors().byKey(Sectors.MANUFACTURING);
        b.frame.open("ground", null, null);
        double[] view = b.view();
        b.openBooks(works);
        String screen = b.frame.screen();
        // Sectors opens in the panel since UX10: its narrow form taken away, for a page with a set that covers the map.
        b.frame.narrow(screen, false);
        b.frame.redraw();
        check("a business's books, wide: nothing is lit under them, and the path line has \"On the map\"", "wide".equals(b.frame.mode()) && b.lit() == null && b.legendBox() == null
                && b.frame.pathWords().contains("On the map"), b.frame.mode() + " " + b.frame.pathWords());
        b.frame.pathButton("On the map");
        check("pressed, the map comes forward where it was, the business's works lit", "ground".equals(b.frame.mode()) && b.lit() != null && b.lit().title().equals(works.label())
                && b.legendBox() != null && java.util.Arrays.equals(view, b.view()));
        quiet(() -> { b.frame.month(); return null; });
        check("a month keeps them lit, the legend and the view", b.lit() != null && b.legendBox() != null && java.util.Arrays.equals(view, b.view())
                && b.lit().standing() == MapBuildings.works(g, works).standing());
        List<String> crumbs = List.of();
        b.press(true, "Back to");
        crumbs = b.frame.crumbs();
        check("the legend's link leads back to the books, and the set is put out", screen.equals(b.frame.screen()) && crumbs.contains(works.label()) && b.lit() == null && b.legendBox() == null,
                b.frame.screen() + " " + crumbs);

        b.frame.narrow(screen, true);
        b.frame.redraw();
        check("the same books in the panel: their works are lit beside them while they are up", "panel".equals(b.frame.mode()) && b.lit() != null && b.lit().title().equals(works.label()) && b.legendBox() != null,
                b.frame.mode());
        check("...the legend clear of the panel, and no \"On the map\" is needed", b.legendBox()[0] >= MapBench.panelWidth() && !b.frame.pathWords().contains("On the map"));
        b.frame.pathButton("Wide");
        check("...Wide pressed, nothing is lit under them, and there is \"On the map\"", "wide".equals(b.frame.mode()) && b.lit() == null && b.legendBox() == null
                && b.frame.pathWords().contains("On the map"), b.frame.mode() + " " + b.frame.pathWords());
        b.frame.key(KeyCode.ESCAPE);
        check("...and folded back, they are lit again", "panel".equals(b.frame.mode()) && b.lit() != null && b.lit().title().equals(works.label()) && b.legendBox() != null, b.frame.mode());
        CityMap.Standing shop = b.all(MapBuildings.kind(g, kind(g, "Fabrication Shop")).types()).get(0);
        double[] at = b.show(new CityMap.Standing(shop.type(), shop.x(), shop.y(), shop.w(), shop.h()), MapBench.NEAR);
        if (at != null) b.click(at[0], at[1]);
        check("...a click on one opens its card beside the panel", b.opened() != null && b.cardBox() != null && b.cardBox()[0] >= MapBench.panelWidth());
        b.frame.key(KeyCode.ESCAPE);
        check("...Esc closes the card first, the page still up", b.opened() == null && screen.equals(b.frame.screen()) && "panel".equals(b.frame.mode()));
        b.frame.close();
        check("...and the page put away, nothing is lit", "ground".equals(b.frame.mode()) && b.lit() == null && b.legendBox() == null);

        b.frame.open("services", "Health", FrameBench.servicesHome());
        MapBuildings.Lit care = b.pageSet();
        check("a system's page lights the system's kinds, all the city's", care != null && care.has(kind(g, "Walk-in Clinic").getId()) && care.has(kind(g, "General Hospital").getId())
                && !care.has(kind(g, "Police Station").getId()) && care.kinds().stream().allMatch(MapBuildings.Kind::citys), care == null ? "none" : care.title());
        // Services opens in the panel since UX9, as Sectors does: its set is lit beside it, and wide has "On the map".
        check("...in the panel they are lit beside it, and no \"On the map\" is needed", "panel".equals(b.frame.mode()) && b.lit() != null && b.lit().key().equals(care.key())
                && !b.frame.pathWords().contains("On the map"), b.frame.mode() + " " + b.frame.pathWords());
        b.frame.pathButton("Wide");
        check("...and wide nothing is lit under it", "wide".equals(b.frame.mode()) && b.lit() == null);
        b.frame.pathButton("On the map");
        check("...on the map, lit with a way back", b.lit() != null && b.lit().key().equals(care.key()) && b.legendWords().stream().anyMatch(s -> s.startsWith("Back to")));
        b.press(true, "×");
        check("...its legend's × puts it out, the map still forward", b.lit() == null && "ground".equals(b.frame.mode()));

        b.openInfrastructure("Ports");
        MapBuildings.Lit ports = b.pageSet();
        check("Ports lights the sea terminals", ports != null && ports.has(kind(g, "Container Terminal").getId()) && ports.kinds().stream().allMatch(k -> Ports.isPort(k.template())));
        b.openInfrastructure("Roads");
        check("Roads lights nothing, and has no \"On the map\": its streets are no buildings", b.pageSet() == null && !b.frame.pathWords().contains("On the map"));
        b.frame.open("finances", "The position", "Debt service");
        check("a page about no building lights nothing", b.pageSet() == null && !b.frame.pathWords().contains("On the map"));

        b.frame.rail("build");
        check("Build with nothing on its order lights nothing", b.pageSet() == null);
        b.order("Wind Farm", 1);
        MapBuildings.Lit order = b.pageSet();
        check("a kind on Build's order lights the city's of that kind", order != null && order.title().equals("Wind Farm") && order.kinds().size() == 1 && order.kinds().get(0).citys());
        b.order("Fabrication Shop", 2);
        order = b.pageSet();
        check("...and the market's beside it, told apart", order != null && order.kinds().size() == 2 && order.kinds().stream().filter(MapBuildings.Kind::citys).count() == 1);
        b.order("Wind Farm", 0);
        b.order("Fabrication Shop", 0);
        b.frame.open("ground", null, null);
    }

    /* ----- 14: a kind is placed on the map (UX7) ----- */

    /** The nearest wet plot to the city's centre on a ring of the points of a square, or null. */
    static long[] water(CityLand land) {
        World world = World.of(land.key());
        long cx = land.siteX(), cy = land.siteY();
        for (int r = World.DISTRICT; r < WATER_OUT; r += 16) for (int at = -r; at <= r; at += 16) {
            for (long[] p : new long[][] { { cx + at, cy - r }, { cx + at, cy + r }, { cx - r, cy + at }, { cx + r, cy + at } }) {
                if (!World.dry(world.terrainAt(p[0], p[1])) && !World.dry(world.terrainAt(p[0] + 8, p[1] + 8))) return p;
            }
        }
        return null;
    }

    /** The view put so that a plot is at the middle of what the panel leaves in sight, and painted. */
    static void look(PlaceBench b, long x, long y, double scale) throws Exception {
        b.map.lookAt(x - ("panel".equals(b.map.frame.mode()) ? MapBench.panelWidth() / 2 / scale : 0), y, scale);
        if (scale == PLACE_NEAR) b.painted();
    }

    static long onSite(Game g, BuildingsTemplate t) { return g.getBuildingManager().underConstructionByName(t.getName()); }

    static void placing(Game g, MapBench m) throws Exception {
        out.println("--- 14. a kind is placed on the map: its ghost fits or says why not, a click orders one, and what stops it ---");
        PlaceBench b = new PlaceBench(m);
        long[][] wet = new long[1][];
        // Ground to place on about the centre, a piece with water in it, and the cash for an order.
        quiet(() -> FollowBench.fx(() -> {
            CityLand land = g.getCityLand();
            wet[0] = water(land);
            g.getLandManager().buyRectForTest(land.siteX() - World.DISTRICT, land.siteY() - World.DISTRICT, land.siteX() + World.DISTRICT, land.siteY() + World.DISTRICT, g.getMonth());
            if (wet[0] != null) g.getLandManager().buyRectForTest(wet[0][0] - 16, wet[0][1] - 16, wet[0][0] + 32, wet[0][1] + 32, g.getMonth());
            g.setCashForTest(Founding.WEALTHY_CASH);
            return null;
        }));
        double[] win = b.map.frame.window();
        BuildingsTemplate school = kind(g, "Elementary School"), clinic = kind(g, "Walk-in Clinic"), shop = kind(g, "Fabrication Shop"), road = kind(g, "Paved Road");
        long cx = g.getCityLand().siteX(), cy = g.getCityLand().siteY();

        // 14.1: the card's button starts it, the page beside the map.
        b.pick(school);
        check("fixture: Build's page is in the panel with the school's card at its foot, and nothing is being placed", "panel".equals(b.map.frame.mode()) && b.placing() == null && !b.onMap(),
                b.map.frame.mode());
        look(b, cx, cy, PLACE_FAR);
        check("fixture: the map is too far out to draw a building by itself", b.map.level() > 0, "level " + b.map.level());
        check("the card has \"" + PlaceBench.placeWords() + "\"", b.place());
        check("IT IS BEING PLACED, the page still in the panel and the map where its buildings are drawn one by one", "Elementary School".equals(b.placing()) && b.onMap()
                && "panel".equals(b.map.frame.mode()) && b.map.level() == 0, b.placing() + " " + b.map.frame.mode() + " level " + b.map.level());
        MapBuildings.Lit lit = b.map.lit();
        check("every Elementary School is lit and no other kind", lit != null && lit.kinds().size() == 1 && lit.has(school.getId()), lit == null ? "none lit" : lit.title());
        b.painted();

        // 14.2: its tag: "fits", or why not.
        double[] bare = b.find((w, f) -> f);
        check("ON BARE GROUND OF THE CITY'S IT FITS", bare != null && PlaceBench.fitsWords().equals(b.words(bare[0], bare[1])), bare == null ? b.tags().toString() : b.words(bare[0], bare[1]));
        b.hover(bare[0], bare[1]);
        check("...and the pointer over the map is the crosshair", b.crosshair());
        double[] on = b.find((w, f) -> w.endsWith(" is there"));
        check("on a building it says what stands there", on != null && !b.fits(on[0], on[1]), on == null ? "no building in view" : b.words(on[0], on[1]));
        // ...a building clicked at its own middle: the tag names it.
        MapBench.Found found = b.map.find(new HashSet<>());
        check("...by its name", found != null && b.words(found.at()[0], found.at()[1]).equals(g.getBuildingManager().getTemplate(found.building().type()).getName() + " is there"),
                found == null ? "none" : b.words(found.at()[0], found.at()[1]));
        look(b, cx + 40_000, cy, PLACE_NEAR);
        check("past the city's ground it says so", "not the city's ground".equals(b.words(win[0] / 2, win[1] / 2)), b.words(win[0] / 2, win[1] / 2));
        if (wet[0] != null) {
            look(b, wet[0][0] + 4, wet[0][1] + 4, PLACE_NEAR);
            double[] water = b.find((w, f) -> "water".equals(w));
            check("on water of the city's it says so", water != null && !b.fits(water[0], water[1]));
        } else check("fixture: a plot of water within " + WATER_OUT + " plots", false);
        look(b, cx, cy, PLACE_FAR);
        check("where buildings are not drawn one by one it asks for closer in", "closer in to place it".equals(b.words(win[0] / 2, win[1] / 2)) && !b.fits(win[0] / 2, win[1] / 2),
                b.words(win[0] / 2, win[1] / 2));
        look(b, cx, cy, PLACE_NEAR);

        // 14.3: a click orders one where it fits, and nothing where it does not.
        bare = b.find((w, f) -> f);
        long before = onSite(g, school);
        b.map.click(bare[0], bare[1]);
        check("A CLICK WHERE IT FITS ORDERS ONE (" + before + " on site, now " + onSite(g, school) + ") and it goes on", onSite(g, school) == before + 1 && "Elementary School".equals(b.placing())
                && "panel".equals(b.map.frame.mode()), b.placing() + " " + b.map.frame.mode());
        check("...the city's, told apart on its tile", BuildCard.onSite(g, school).citys() == onSite(g, school));
        b.painted();
        found = b.map.find(new HashSet<>());
        if (found != null) b.map.click(found.at()[0], found.at()[1]);
        check("a click on a building orders none and opens no card", found != null && b.map.buildingAt(found.at()[0], found.at()[1]) != null
                && onSite(g, school) == before + 1 && b.map.opened() == null && "Elementary School".equals(b.placing()));
        double cash = g.getCash();
        // Ground all taken: the order itself is refused, and the tag says so in the button's words.
        LandManager land = g.getLandManager();
        double owned = land.getOwnedSqFt();
        FollowBench.fx(() -> { land.setOwnedSqFt(owned - land.getAvailableSqFt()); return null; });
        BuildCard.Verdict held = BuildCard.verdict(g, school, 1);
        String words = b.words(bare[0], bare[1]);
        boolean refused = !b.fits(bare[0], bare[1]);
        long was = onSite(g, school);
        b.map.click(bare[0], bare[1]);
        check("an order the city cannot place says so everywhere, in the Build button's words, and orders none", held.kind() == BuildCard.VerdictKind.NO_LAND && refused
                && (words.startsWith("No land free") || words.startsWith("Short ")) && onSite(g, school) == was, held.kind() + " \"" + words + "\"");
        FollowBench.fx(() -> { land.setOwnedSqFt(owned); g.setCashForTest(0); return null; });
        b.painted();
        check("short of the cash it fits on credit, as its button says", BuildCard.verdict(g, school, 1).kind() == BuildCard.VerdictKind.BILL
                && b.words(bare[0], bare[1]).equals(PlaceBench.fitsWords() + ", on credit"), b.words(bare[0], bare[1]) + " " + BuildCard.verdict(g, school, 1).kind());
        FollowBench.fx(() -> { g.setCashForTest(cash); return null; });
        b.painted();

        b.clicks(bare[0], bare[1], 2);
        check("A DOUBLE CLICK ORDERS ONE: its second is no press", onSite(g, school) == was + 1, was + " on site, now " + onSite(g, school));
        ghost(b, school, on, bare);
        kept(g, b);

        // 14.4: what stops it, and what does not.
        check("another kind's tile goes on with that kind, its own lit", b.tile("Middle School") && "Middle School".equals(b.placing()) && b.onMap()
                && b.map.lit() != null && b.map.lit().has(kind(g, "Middle School").getId()), b.placing());
        b.pick(clinic);
        check("another category's page stops it", b.placing() == null && !b.onMap(), b.placing());
        b.start(school);
        check("fixture: it is being placed again", "Elementary School".equals(b.placing()) && b.onMap());
        b.map.frame.key(KeyCode.ESCAPE);
        check("ESC STOPS IT, the page still up", b.placing() == null && !b.onMap() && "panel".equals(b.map.frame.mode()), b.placing() + " " + b.map.frame.mode());
        b.map.frame.key(KeyCode.ESCAPE);
        b.map.frame.key(KeyCode.ESCAPE);
        check("...and Esc again is the frame's: up to the Overview, and the page closed", "ground".equals(b.map.frame.mode()), b.map.frame.mode());
        b.start(shop);
        check("started from the bare ground it goes on over it, its kind lit", "Fabrication Shop".equals(b.placing()) && b.onMap() && "ground".equals(b.map.frame.mode())
                && b.map.lit() != null && b.map.lit().has(shop.getId()) && b.map.lit().kinds().size() == 1);
        b.start(road);
        check("a road's tag says that the map picks where it stands, wherever the pointer is", "the map picks where it stands".equals(b.words(win[0] / 2, win[1] / 2))
                && b.fits(win[0] / 2, win[1] / 2), b.words(win[0] / 2, win[1] / 2));
        b.start(shop);
        look(b, cx, cy, PLACE_NEAR);
        bare = b.find((w, f) -> f);
        was = onSite(g, shop);
        if (bare != null) b.map.click(bare[0], bare[1]);
        check("...and a click orders one, the player left on the ground", bare != null && onSite(g, shop) == was + 1 && "ground".equals(b.map.frame.mode()) && "Fabrication Shop".equals(b.placing()),
                b.map.frame.mode() + " " + onSite(g, shop));
        b.map.frame.open("finances", "The position", "Debt service");
        check("another page stops it", b.placing() == null && !b.onMap());
        b.map.frame.open("ground", null, null);
        overTheGround(g, b, shop, cx, cy);
        b.pick(school);
        String page = b.category();
        check("fixture: its count is typed into, the focus in the field", b.type("5"));
        check("fixture: ...and its button starts it", b.place() && "Elementary School".equals(b.placing()) && "5".equals(b.typed()), b.placing() + " " + b.typed());
        check("the map has the keys, not the field", !b.typing());
        b.map.frame.key(KeyCode.ESCAPE);
        check("ESC FROM THE FIELD STOPS IT AS ITS TAG SAYS, the page still up", b.placing() == null && !b.onMap() && "panel".equals(b.map.frame.mode()) && page.equals(b.category()),
                b.placing() + " " + b.map.frame.mode() + " " + b.category());
        b.pick(school);
        b.type("");
        b.map.frame.open("ground", null, null);
        b.start(shop);
        check("fixture: it is being placed on the ground", b.onMap());
        b.anotherCity();
        check("another city opened stops it", b.placing() == null && !b.onMap());
        b.map.frame.open("ground", null, null);
    }

    /** What an order given on the bare ground leaves as it was: the ticket, a set lit by hand, the page Build was left on; and the tag clear of the ticket. */
    static void overTheGround(Game g, PlaceBench b, BuildingsTemplate t, long cx, long cy) throws Exception {
        String category = b.category();
        check("fixture: Build was left on another category's page", !category.equals(BuildAdvice.categoryOf(t).name()), category);
        b.ticket();
        MapBuildings.Lit byHand = quiet(() -> MapBuildings.works(g, g.getSectors().byKey(Sectors.MANUFACTURING)));
        b.map.light(byHand);
        check("fixture: the ticket is out and a set is lit by hand", b.ticketOut() && b.map.lit() != null && b.map.lit().key().equals(byHand.key()));
        b.start(t);
        check("while it is placed its own kind is lit, over a set lit by hand", b.map.lit() != null && b.map.lit().kinds().size() == 1 && b.map.lit().has(t.getId()),
                b.map.lit() == null ? "none" : b.map.lit().title());
        look(b, cx, cy, PLACE_NEAR);
        double[] room = b.room(), win = b.map.frame.window();
        check("fixture: the ticket stands over the map's foot", room[1] < win[1] - 60, room[1] + " of " + win[1]);
        tagStands(b, "over the ticket", room, new double[] { win[0] / 2, room[1] - 12 });
        double[] bare = b.find((w, f) -> f);
        long was = onSite(g, t);
        if (bare != null) b.map.click(bare[0], bare[1]);
        check("fixture: a click orders one", bare != null && onSite(g, t) == was + 1 && t.getName().equals(b.placing()));
        check("AN ORDER FROM THE BARE GROUND LEAVES THE TICKET OUT", b.ticketOut());
        check("...and the page Build was left on", category.equals(b.category()), b.category() + ", was " + category);
        b.map.frame.key(KeyCode.ESCAPE);
        check("...and the set lit by hand, there again when it stops", b.placing() == null && b.map.lit() != null && b.map.lit().key().equals(byHand.key()),
                b.map.lit() == null ? "none" : b.map.lit().title());
        b.map.frame.open("finances", "The position", "Debt service");
        b.map.frame.open("ground", null, null);
    }

    /** 14.5: the ghost on the map's own picture. */
    static void ghost(PlaceBench b, BuildingsTemplate t, double[] on, double[] bare) throws Exception {
        bare = b.find((w, f) -> f);
        on = b.find((w, f) -> w.endsWith(" is there"));
        check("fixture: a point it fits at, and a building's", bare != null && on != null);
        if (bare == null || on == null) return;
        b.leave();
        int[][] none = b.map.picture();
        double[] box = b.boxAt(bare[0], bare[1]), tag = { bare[0] + 70, bare[1] + 22, bare[0] + 170, bare[1] + 76 };
        check("with the pointer off the map no ghost is on it", edge(none, box, true) == 0 && edge(none, box, false) == 0);
        b.hover(bare[0], bare[1]);
        int[][] there = b.map.picture();
        check("ITS FOOTPRINT IS DRAWN AT THE POINTER, its edge in the colour of what fits", edge(there, box, true) >= (box[3] - box[1]) / 4 && edge(there, box, false) == 0,
                edge(there, box, true) + " of " + (box[3] - box[1]));
        check("...with its tag", changed(none, there, tag) >= TAG_SHARE, changed(none, there, tag) + "");
        double[] other = b.boxAt(on[0], on[1]);
        b.hover(on[0], on[1]);
        int[][] over = b.map.picture();
        check("...on a building in the colour of what does not", edge(over, other, false) >= (other[3] - other[1]) / 4, edge(over, other, false) + " of " + (other[3] - other[1]));
        b.hover(bare[0], bare[1]);
        b.leave();
        int[][] gone = b.map.picture();
        check("THE POINTER LEAVING THE MAP TAKES IT AWAY", edge(gone, box, true) == 0 && changed(none, gone, tag) == 0, edge(gone, box, true) + " " + changed(none, gone, tag));
        tagRoom();
        b.hover(bare[0], bare[1]);
        double[] room = b.room();
        double mid = b.map.frame.window()[1] / 2;
        double[][] across = new double[18][];
        for (int i = 0; i < across.length; i++) across[i] = new double[] { room[2] - 60 - 20 * i, mid };
        tagStands(b, "clear of the needs at the right, wherever the pointer is by them", room, across);
        b.hover(bare[0], bare[1]);
        b.map.frame.key(KeyCode.ESCAPE);
        int[][] stopped = b.map.picture();
        check("...and so does Esc", b.placing() == null && edge(stopped, box, true) == 0 && changed(there, stopped, tag) >= TAG_SHARE, edge(stopped, box, true) + " " + changed(there, stopped, tag));
        b.start(t);
    }

    /** Where its tag stands, by its numbers: beside Build's page, by the needs, and round the ticket, which stands at the foot with ground at its left and right. */
    static void tagRoom() {
        double wide = 210, right = 1836, foot = 1032;
        double[] ticket = { 250, 790, 1590 };
        for (double left : new double[] { 0, 560 }) for (double[] t : left > 0 ? new double[][] { null } : new double[][] { null, ticket }) {
            int under = 0, far = 0, n = 0;
            String odd = "";
            for (double y = 2; y < foot; y += 7) for (double x = left + 1; x < right; x += 7) {
                if (t != null && x >= t[0] && x <= t[2] && y >= t[1]) continue;
                n++;
                double[] at = PlaceBench.tagAt(x, y, wide, left, right, foot, t);
                boolean clear = at[0] >= left && at[2] <= right && at[1] >= 0 && at[3] <= foot && (t == null || at[2] <= t[0] || at[0] >= t[2] || at[3] <= t[1]);
                boolean by = Math.hypot(Math.max(0, Math.max(at[0] - x, x - at[2])), Math.max(0, Math.max(at[1] - y, y - at[3]))) <= TAG_BY;
                if (!clear) under++;
                if (!by) far++;
                if (odd.isEmpty() && !(clear && by)) odd = String.format("at %.0f,%.0f its tag is %.0f,%.0f to %.0f,%.0f", x, y, at[0], at[1], at[2], at[3]);
            }
            check("its tag is by its pointer and under nothing " + (t != null ? "with the ticket out, beside it too" : left > 0 ? "beside Build's page" : "on the bare ground") + " (" + n + " points)",
                    under == 0 && far == 0 && n > 1000, under + " under, " + far + " far off: " + odd);
        }
    }

    /** The most between a pointer and its tag (px). */
    static final double TAG_BY = 25;

    /** The tag with the pointer at each point: nothing of it outside the map's room. */
    static void tagStands(PlaceBench b, String label, double[] room, double[]... points) throws Exception {
        b.leave();
        int[][] none = b.map.picture();
        int w = none[0][0], h = none[1].length / w, least = Integer.MAX_VALUE;
        StringBuilder odd = new StringBuilder();
        for (double[] at : points) {
            double[] box = b.boxAt(at[0], at[1]);
            b.hover(at[0], at[1]);
            int[][] there = b.map.picture();
            int out = 0, in = 0;
            for (int y = Math.max(0, (int) at[1] - 140); y < Math.min(h, at[1] + 140); y++) for (int x = 0; x < w; x++) {
                // Its footprint is the plots' under the pointer, wherever they are.
                if (x >= box[0] - 3 && x <= box[2] + 3 && y >= box[1] - 3 && y <= box[3] + 3) continue;
                if (none[1][y * w + x] == there[1][y * w + x]) continue;
                if (x < room[0] || x >= room[2] || y >= room[1] && x >= room[3] && x < room[4]) out++;
                else in++;
            }
            least = Math.min(least, in);
            if (out > 0) odd.append(String.format(" %d at %.0f,%.0f", out, at[0], at[1]));
        }
        check("its tag stands " + label + " (" + points.length + " points)", least > 0 && odd.length() == 0, odd + " outside, least inside " + least);
    }

    /** Pixels of the edge's colour along a box's left side, its outermost kept clear of the tag, which stands right of the pointer. */
    static int edge(int[][] picture, double[] box, boolean fits) {
        int w = picture[0][0], h = picture[1].length / w, n = 0, colour = PlaceBench.edge(fits);
        for (int y = Math.max(0, (int) box[1] - 1); y <= Math.min(h - 1, (int) box[3] + 1); y++) {
            for (int x = Math.max(0, (int) box[0] - 2); x <= Math.min(w - 1, (int) box[0] + 2); x++) if (picture[1][y * w + x] == colour) n++;
        }
        return n;
    }

    /** The share of a box's pixels that two pictures differ in. */
    static double changed(int[][] a, int[][] b, double[] box) {
        int w = a[0][0], h = a[1].length / w, n = 0, all = 0;
        for (int y = Math.max(0, (int) box[1]); y < Math.min(h, (int) box[3]); y++) for (int x = Math.max(0, (int) box[0]); x < Math.min(w, (int) box[2]); x++) {
            all++;
            if (a[1][y * w + x] != b[1][y * w + x]) n++;
        }
        return all == 0 ? 0 : (double) n / all;
    }

    /** How far off a building's middle the pointer is put (px). */
    static final double OFF_MIDDLE = 2.3;

    /** 14.6: what it read of the plots under it is kept while they are as it read them, and read again when they are not. */
    static void kept(Game g, PlaceBench b) throws Exception {
        CityMap.Standing s = null;
        double[] at = null;
        BuildingsTemplate t = null;
        MapBench.Found found = b.map.find(new HashSet<>());
        Set<CityMap.Standing> had = new HashSet<>();
        while (found != null && s == null) {
            BuildingsTemplate k = g.getBuildingManager().getTemplate(found.building().type());
            // Off its very middle, which is where four plots meet and the pointer would be on now one, now another.
            double[] in = { found.at()[0] + OFF_MIDDLE, found.at()[1] + OFF_MIDDLE };
            if (BuildCard.citys(k) && g.demolishable(k) > 0 && b.words(in[0], in[1]).equals(k.getName() + " is there")) {
                s = found.building();
                at = in;
                t = k;
            } else {
                had.add(found.building());
                found = b.map.find(had);
            }
        }
        check("fixture: a building of the city's is under the pointer", s != null);
        if (s == null) return;
        double[] bare = b.find((w, f) -> f);
        b.hover(bare[0], bare[1]);
        b.frames(STILL_FRAMES);
        Object one = b.underRead();
        b.frames(STILL_FRAMES);
        check("WITH NOTHING MOVED THE PLOTS ARE READ ONCE, whatever frames are drawn", one != null && one == b.underRead());
        b.hover(at[0], at[1]);
        b.frames(1);
        Object two = b.underRead();
        check("the pointer on other plots reads those", two != null && two != one);
        check("fixture: ...and its tag asked is that reading", b.words(at[0], at[1]).equals(t.getName() + " is there") && two == b.underRead());
        BuildingsTemplate kind = t;
        boolean down = quiet(() -> FollowBench.fx(() -> {
            g.setCashForTest(Founding.WEALTHY_CASH);
            return g.demolish(kind, g.demolishable(kind));
        }));
        check("fixture: every " + kind.getName() + " is being taken down", down, g.getLastHandRefusal());
        for (int i = 0; i < MONTHS_MOVED; i++) quiet(() -> { b.map.frame.month(); return null; });
        quiet(() -> FollowBench.fx(() -> { g.setCashForTest(Founding.WEALTHY_CASH); return null; }));
        b.painted();
        String words = b.words(at[0], at[1]);
        b.forgetUnder();
        check("fixture: the order itself is not held, the tag's words the plots'", List.of(BuildCard.VerdictKind.MONTHS, BuildCard.VerdictKind.BILL).contains(BuildCard.verdict(g, kind(g, b.placing()), 1).kind()), words);
        check("A BUILDING TAKEN DOWN UNDER THE POINTER IS NO LONGER THERE (\"" + words + "\"), with the pointer not moved", !words.equals(kind.getName() + " is there") && words.equals(b.words(at[0], at[1])),
                words + " / " + b.words(at[0], at[1]));
        // ...and on the map as it stands, with its tile's streets or buildings other than they were: homes opened until they are.
        b.hover(bare[0], bare[1]);
        boolean moved = false, read = true;
        for (int i = 0; i < MONTHS_BUILT && !moved; i++) {
            b.painted();
            Object was = b.underRead();
            quiet(() -> FollowBench.fx(() -> {
                g.setCashForTest(Founding.WEALTHY_CASH);
                g.getBuildingManager().addStack(kind(g, "House"), HOMES_BUILT, true);
                return null;
            }));
            quiet(() -> { b.map.frame.month(); return null; });
            b.painted();
            boolean[] old = was == null ? new boolean[] { false, false } : b.underNow(was), now = b.underRead() == null ? new boolean[] { false, false } : b.underNow(b.underRead());
            moved = old[0] && !old[1];
            read &= now[0] && now[1];
        }
        check("fixture: with the pointer still, its tile's streets or buildings are other than they were on the map as it stands", moved);
        check("ITS TILE DRAWN OTHERWISE IS READ AGAIN, with the pointer not moved", read);
    }

    /* ----- 14 in a replay ----- */

    static void inAReplay(Game g, MapBench m, Path folder) throws Exception {
        out.println("--- 14. ...in a replay: its months go on with it, as its sitting did, and leaving it stops it ---");
        check("fixture: a recording", folder != null);
        if (folder == null) return;
        PlaceBench b = new PlaceBench(m);
        int[] months = Recording.at(folder).months();
        m.frame.open("ground", null, null);
        quiet(() -> { b.enter(folder); return null; });
        boolean first = quiet(() -> b.showMonth(months[0]));
        m.frame.open("ground", null, null);
        b.start("Elementary School");
        check("fixture: it is being placed in a replay's month", first && "Elementary School".equals(b.placing()) && b.onMap() && b.ofThisCity(), b.placing() + " " + first);
        boolean next = quiet(() -> b.showMonth(months[1]));
        check("THE REPLAY'S NEXT MONTH GOES ON WITH IT, the kind the new month's own", next && "Elementary School".equals(b.placing()) && b.onMap() && b.ofThisCity(), b.placing() + " " + next);
        quiet(() -> { m.leaveReplay(); return null; });
        check("the replay left stops it", b.placing() == null && !b.onMap(), b.placing());
    }

    /* ----- 8 and 9 ----- */

    static void needs(Game g, MapBench b) throws Exception {
        out.println("--- 8. a need lights the kinds that answer it ---");
        int answered = 0, wrong = 0, none = 0;
        StringBuilder odd = new StringBuilder();
        for (CityNeeds.Need n : CityNeeds.measure(g, CityNeeds.PLAIN)) {
            MapBuildings.Lit set = MapBuildings.need(g, n);
            BuildAdvice.Measure m = BuildAdvice.measureOf(n);
            if (set == null) {
                none++;
                // A road need's kinds are streets and bridges, which the map draws as lines.
                if (m != null && n.kind() != CityNeeds.Kind.ROADS && n.kind() != CityNeeds.Kind.HIGHWAYS) {
                    wrong++;
                    odd.append(' ').append(n.label());
                }
                continue;
            }
            answered++;
            if (m != null) for (MapBuildings.Kind k : set.kinds()) if (!m.serves(k.template())) { wrong++; odd.append(' ').append(n.label()); break; }
        }
        check("every need of the city's that a building answers lights its measure's kinds (" + answered + " do, " + none + " no building answers)", wrong == 0 && answered > 4, wrong + ":" + odd);
        CityNeeds.Need school = null, homes = null;
        for (CityNeeds.Need n : CityNeeds.measure(g, CityNeeds.PLAIN)) {
            if (n.kind() == CityNeeds.Kind.BASIC_SCHOOLS && school == null) school = n;
            if (n.kind() == CityNeeds.Kind.HOMES) homes = n;
        }
        check("fixture: the schools' need is measured", school != null);
        if (school != null) {
            check("the schools' need lights the schools on the ground", b.lightNeed(school) && b.lit() != null && b.lit().title().equals(school.label())
                    && b.lit().has(kind(g, "Elementary School").getId()) && !b.lit().has(kind(g, "House").getId()) && "ground".equals(b.frame.mode()));
            check("...and tints no district for it", b.tinted()[1] == 0);
            b.putOut();
        }
        if (homes != null) check("the homes' need lights the landlords'", MapBuildings.need(g, homes).has(kind(g, "House").getId()));
        check("none, and nothing lit, for no need", !b.lightNeed(null) && b.lit() == null);
    }

    static void key(MapBench b) throws Exception {
        out.println("--- 9. the map's key folds to its button by the zoom ---");
        b.frame.open("ground", null, null);
        check("folded to begin with", !b.frame.legendShown());
        b.frame.zoomButton(2);
        check("the button opens it", b.frame.legendShown());
        b.keyHead();
        check("its own head folds it to the button again", !b.frame.legendShown());
        b.frame.zoomButton(2);
        boolean again = b.frame.legendShown();
        b.frame.zoomButton(2);
        check("...which opens it, and folds it", again && !b.frame.legendShown());
    }

    /* ----- 11: a grown city ----- */

    /** A set of every kind a map counts, as a page's would be. */
    static MapBuildings.Lit every(List<BuildingsTemplate> catalog, long[] counts) {
        List<MapBuildings.Kind> kinds = new ArrayList<>();
        for (BuildingsTemplate t : catalog) {
            if (t.getId() < counts.length && counts[t.getId()] > 0) kinds.add(new MapBuildings.Kind(t, BuildCard.citys(t) ? MapBuildings.Owner.CITY : MapBuildings.Owner.SECTOR, counts[t.getId()], 0));
        }
        return new MapBuildings.Lit("every", "Every kind", kinds);
    }

    /** What was read since: {boxes, buildings made, times the yards and the shore's works were indexed, times sites were}. */
    static long[] read(CityMap m, long[] before) {
        long[] now = m.standCounts();
        return new long[] { now[0] - before[0], now[1] - before[1], now[2] - before[2], now[3] - before[3] };
    }

    /** The tile a box's first plot is on, as a box of plots. */
    static CityMap.Standing tileOf(CityMap.Standing s) {
        return new CityMap.Standing(0, Math.floorDiv(s.x(), World.TILE) * World.TILE, Math.floorDiv(s.y(), World.TILE) * World.TILE, World.TILE, World.TILE);
    }

    static void grown() throws Exception {
        out.println("--- 11. a grown city's lit frames and pointer cost what is in view ---");
        List<BuildingsTemplate> catalog = new BuildingCatalog().load();
        BuildingVisual.Type[] types = BuildingVisual.table(catalog);
        World w = World.of(Founding.DEFAULT_WORLD_SEED);
        long[] place = MapCheck.dryPlace(w, GROWN_SIDE);
        // The small kinds by the thousand, and two of every other the plans hold.
        long[] counts = new long[types.length];
        for (BuildingVisual.Type t : types) {
            if (t == null || !t.drawn() || t.site() != null || t.shore() || t.campus() || t.berth() >= 0) continue;
            counts[t.id()] = t.plots() <= 4 ? GROWN_EACH : 2;
        }
        CityMap m = CityMap.square(Founding.DEFAULT_WORLD_SEED, place[0], place[1], types, GROWN_SIDE, CityMap.DISTRICT * CityMap.DISTRICT, counts);
        check("fixture: every plan of a city of " + GROWN_SIDE + " x " + GROWN_SIDE + " districts is drawn", MapBench.plan(m));
        MapBuildings.Lit set = every(catalog, counts);
        boolean[] wanted = set.types();
        List<CityMap.Standing> all = MapBench.standing(m, wanted);
        java.util.Map<CityMap.Standing, Integer> onTile = new java.util.HashMap<>();
        // A yard counts on each tile it reaches over.
        for (CityMap.Standing s : all) {
            for (long ty = Math.floorDiv(s.y(), (long) World.TILE); ty <= Math.floorDiv(s.y() + s.h() - 1, (long) World.TILE); ty++) {
                for (long tx = Math.floorDiv(s.x(), (long) World.TILE); tx <= Math.floorDiv(s.x() + s.w() - 1, (long) World.TILE); tx++) {
                    onTile.merge(new CityMap.Standing(0, tx * World.TILE, ty * World.TILE, World.TILE, World.TILE), 1, Integer::sum);
                }
            }
        }
        // The views' middle: the tile with the most on it.
        CityMap.Standing mid = null;
        for (java.util.Map.Entry<CityMap.Standing, Integer> e : onTile.entrySet()) if (mid == null || e.getValue() > onTile.get(mid)) mid = e.getKey();
        double x = mid.x() + 10.5, y = mid.y() + 12.5;

        MapBench.Sheet sheet = new MapBench.Sheet(m, set);
        long[] before = m.standCounts();
        double first = sheet.frame(x, y, GROWN_VIEW);
        long[] r = read(m, before);
        int tiles = 0, seen = 0;
        for (java.util.Map.Entry<CityMap.Standing, Integer> e : onTile.entrySet()) {
            if (!sheet.sees(e.getKey())) continue;
            tiles++;
            seen += e.getValue();
        }
        out.printf("      %,d buildings in the plans, %,d of them on the tiles in view at %.1f px a plot%n", all.size(), seen, GROWN_VIEW);
        check("fixture: more than the most outlined are in view (" + seen + ", past " + MapBench.mostBoxes() + ")", seen > 2 * MapBench.mostBoxes());
        check("past the most outlined their tiles are tinted, each that holds any (" + sheet.tiles() + "), and not one building is made",
                sheet.outlined().isEmpty() && sheet.tiles() == tiles && r[1] == 0, sheet.tiles() + " of " + tiles + ", " + r[1] + " made");
        check("...each box of the tiles in view looked at, twice at most: lit, and whose", r[0] >= seen && r[0] <= 2L * seen, r[0] + " boxes for " + seen);
        before = m.standCounts();
        double again = sheet.frame(x, y, GROWN_VIEW);
        r = read(m, before);
        check("the same frame drawn again looks at no box, makes no building and indexes nothing", r[0] == 0 && r[1] == 0 && r[2] == 0 && sheet.tiles() == tiles, java.util.Arrays.toString(r));
        before = m.standCounts();
        sheet.frame(x + World.TILE, y, GROWN_VIEW);
        r = read(m, before);
        check("the view panned a tile looks at the new column's boxes alone", r[0] <= seen / 4 && r[1] == 0, r[0] + " boxes, of " + seen + " in view");

        MapBench.Sheet near = new MapBench.Sheet(m, set);
        before = m.standCounts();
        near.frame(x, y, GROWN_NEAR);
        r = read(m, before);
        Set<CityMap.Standing> inView = new HashSet<>();
        double[] v = near.inView();
        for (CityMap.Standing s : all) if (s.x() < v[2] && s.y() < v[3] && s.x() + s.w() > v[0] && s.y() + s.h() > v[1]) inView.add(s);
        int there = 0;
        for (java.util.Map.Entry<CityMap.Standing, Integer> e : onTile.entrySet()) if (near.sees(e.getKey())) there += e.getValue();
        check("near, every one in view is outlined and no other (" + inView.size() + "), and those of its tiles alone are made", !inView.isEmpty() && inView.equals(new HashSet<>(near.outlined()))
                && near.outlined().size() == inView.size() && r[1] <= there, near.outlined().size() + " outlined, " + r[1] + " made of " + there);
        before = m.standCounts();
        near.frame(x, y, GROWN_NEAR);
        r = read(m, before);
        check("...and drawn again none is made or looked at", r[0] == 0 && r[1] == 0 && r[2] == 0 && near.outlined().size() == inView.size(), java.util.Arrays.toString(r));

        // One more of a kind in a district that is not in view: what is in view is not read again.
        int type = set.kinds().get(0).template().getId();
        boolean[] only = new boolean[type + 1];
        only[type] = true;
        long[] held = new long[m.districts().size()];
        for (int i = 0; i < held.length; i++) held[i] = CityMap.countOf(m.districts().get(i), only);
        counts[type]++;
        m.reconcile(counts);
        CityMap.District moved = null;
        for (int i = 0; i < held.length; i++) if (held[i] != CityMap.countOf(m.districts().get(i), only)) moved = m.districts().get(i);
        check("fixture: one building more is in one district's counts", moved != null);
        long[] at = moved == null ? new long[] { mid.x(), mid.y() } : m.originOf(moved);
        // ...a view on the tile with buildings farthest from it.
        CityMap.Standing corner = mid;
        for (CityMap.Standing t : onTile.keySet()) if (Math.hypot(t.x() - at[0], t.y() - at[1]) > Math.hypot(corner.x() - at[0], corner.y() - at[1])) corner = t;
        check("fixture: its plan is drawn again", MapBench.plan(m));
        MapBench.Sheet far = new MapBench.Sheet(m, set);
        far.frame(corner.x() + 16, corner.y() + 16, GROWN_NEAR);
        counts[type]++;
        m.reconcile(counts);
        before = m.standCounts();
        far.frame(corner.x() + 16, corner.y() + 16, GROWN_NEAR);
        long[] once = read(m, before);
        far.frame(corner.x() + 16, corner.y() + 16, GROWN_NEAR);
        r = read(m, before);
        check("a building more elsewhere: the frame looks at no box it had read, and the yards and the shore's works are indexed again once",
                once[0] == 0 && once[1] == 0 && once[2] == 1 && r[0] == 0 && r[2] == 1 && !far.outlined().isEmpty(), java.util.Arrays.toString(once) + " " + java.util.Arrays.toString(r));
        MapBench.plan(m);

        // The pointer on a building: its own tile's boxes, at most.
        int asked = 0, wrong = 0, over = 0;
        m.standingAt(type, 0, 0);
        before = m.standCounts();
        double us = 0;
        for (int i = 0; i < all.size() && asked < POINTED; i += Math.max(1, all.size() / POINTED)) {
            CityMap.Standing s = all.get(i);
            long[] was = m.standCounts();
            long t0 = System.nanoTime();
            CityMap.Standing got = m.standingAt(s.type(), s.x(), s.y());
            us += (System.nanoTime() - t0) / 1e3;
            asked++;
            if (got == null || got.type() != s.type()) wrong++;
            // A building more may have come to the tile since.
            if (read(m, was)[0] > onTile.get(tileOf(s)) + 2) over++;
        }
        check("the pointer on a building looks at its own tile's boxes alone (" + asked + " asked), and indexes nothing", asked >= POINTED / 2 && wrong <= asked / 100 && over == 0 && read(m, before)[2] == 0,
                wrong + " not found, " + over + " past their tile's");
        out.printf("      a lit frame past the most outlined %.2f ms, drawn again %.2f ms; a pointer %.1f us%n", first, again, us / Math.max(1, asked));
        laterSites(catalog, types, w);
        inNoPlan(catalog, types, w);
    }

    /** The tiles a view's plots {left, top, right, bottom} lie on: {first column, first row, last column, last row}. */
    static long[] tilesOf(double[] v) {
        return new long[] { Math.floorDiv((long) Math.floor(v[0]), (long) World.TILE), Math.floorDiv((long) Math.floor(v[1]), (long) World.TILE),
                Math.floorDiv((long) Math.floor(v[2]), (long) World.TILE), Math.floorDiv((long) Math.floor(v[3]), (long) World.TILE) };
    }

    /** Whether a box reaches over any tile of these. */
    static boolean onTiles(CityMap.Standing s, long[] t) {
        return Math.floorDiv(s.x(), (long) World.TILE) <= t[2] && Math.floorDiv(s.y(), (long) World.TILE) <= t[3]
                && Math.floorDiv(s.x() + s.w() - 1, (long) World.TILE) >= t[0] && Math.floorDiv(s.y() + s.h() - 1, (long) World.TILE) >= t[1];
    }

    static boolean inView(CityMap.Standing s, double[] v) { return s.x() < v[2] && s.y() < v[3] && s.x() + s.w() > v[0] && s.y() + s.h() > v[1]; }

    /** What stands in no plan - mines and wells on their sites, the shore's works, the railway's yard - is counted by the tile too, and made only to be outlined (REV-UX5 2). */
    static void inNoPlan(List<BuildingsTemplate> catalog, BuildingVisual.Type[] types, World w) throws Exception {
        long[] counts = MapCheck.shoreCounts(types);
        for (BuildingVisual.Type t : types) if (t != null && t.drawn() && t.site() == null && counts[t.id()] == 0) counts[t.id()] = 2;
        CityMap m = MapCheck.coastal(Founding.DEFAULT_WORLD_SEED, w.foundingX() - CityMap.DISTRICT, w.foundingY(), types, MINED_SIDE, counts);
        // Every site of the ground worked, a kind of field at a time.
        java.util.Map<String, Long> left = new java.util.HashMap<>();
        for (BuildingVisual.Type t : types) {
            if (t == null || t.site() == null) continue;
            String field = t.site() + " " + t.field();
            long free = left.computeIfAbsent(field, k -> MapCheck.mineSites(m, t.id()));
            counts[t.id()] = free / Math.max(1, t.sites());
            left.put(field, free - counts[t.id()] * Math.max(1, t.sites()));
        }
        m.reconcile(counts);
        boolean planned = MapBench.plan(m);
        // What stands in no plan as the map has it, not by the reader under test.
        List<CityMap.Standing> loose = new ArrayList<>(), inPlans = new ArrayList<>();
        boolean[] looseKinds = new boolean[types.length], all = new boolean[types.length];
        java.util.Arrays.fill(all, true);
        int sites = 0, shore = 0, yards = 0;
        for (CityMap.District d : m.districts()) {
            for (CityMap.DrawnSite s : m.siteList(d.dx, d.dy)) {
                if (s.mine() < 0) continue;
                sites++;
                loose.add(new CityMap.Standing(s.mine(), s.x0(), s.y0(), (int) (s.x1() - s.x0() + 1), (int) (s.y1() - s.y0() + 1)));
            }
            CityMap.Stand plan = m.standOf(d, null);
            for (int tile = 0; plan != null && tile < CityMap.TILES; tile++) plan.into(tile, all, inPlans);
        }
        for (CityShore.Work k : m.shore().works()) {
            shore++;
            loose.add(new CityMap.Standing(k.type(), k.x0(), k.y0(), k.w(), k.h()));
        }
        for (int i = 0; i < m.runs().yards().size(); i++) {
            long[] y = m.runs().yards().get(i);
            if (m.yardTypeOf(i) < 0) continue;
            yards++;
            loose.add(new CityMap.Standing(m.yardTypeOf(i), y[0], y[1], (int) y[2], (int) y[3]));
        }
        for (CityMap.Standing s : loose) looseKinds[s.type()] = true;
        long[] looseCounts = counts.clone();
        for (int t = 0; t < looseCounts.length; t++) if (t >= looseKinds.length || !looseKinds[t]) looseCounts[t] = 0;
        check("fixture: a coast of " + m.districts().size() + " districts, every plan drawn, " + sites + " sites worked, " + shore + " works on the shore, " + yards + " yards",
                planned && sites >= MINED_LEAST && shore > 0 && yards > 0 && !inPlans.isEmpty());

        // The view that holds the most of them with a work on the shore among them.
        MapBench.Sheet size = new MapBench.Sheet(m, every(catalog, new long[types.length]));
        size.frame(0, 0, GROWN_VIEW);
        double[] span = size.inView();
        CityMap.Standing mid = null;
        int most = -1;
        for (CityMap.Standing c : loose) {
            double[] v = { c.x() + 0.5 + span[0], c.y() + 0.5 + span[1], c.x() + 0.5 + span[2], c.y() + 0.5 + span[3] };
            int here = 0;
            boolean work = false;
            for (CityMap.Standing s : loose) {
                if (!inView(s, v)) continue;
                here++;
                work |= types[s.type()].shore() || types[s.type()].berth() >= 0;
            }
            if (work && here > most) {
                most = here;
                mid = c;
            }
        }
        if (mid == null) {
            check("fixture: a view with a work on the shore", false);
            return;
        }
        for (boolean every : new boolean[] { false, true }) {
            String what = every ? "every kind" : "the mines, the wells, the shore's works and the yard";
            MapBuildings.Lit set = every(catalog, every ? counts : looseCounts);
            List<CityMap.Standing> of = new ArrayList<>();
            boolean[] wanted = set.types();
            for (List<CityMap.Standing> some : List.of(loose, inPlans)) for (CityMap.Standing s : some) if (s.type() < wanted.length && wanted[s.type()]) of.add(s);
            double x = mid.x() + 0.5, y = mid.y() + 0.5;
            size.frame(x, y, GROWN_VIEW);
            double[] v = size.inView();
            long[] t = tilesOf(v);
            int n = 0, shown = 0, over = 0;
            Set<CityMap.Standing> seen = new HashSet<>();
            Set<List<Long>> tiles = new HashSet<>();
            long right = 0, leftward = 0, looks = 0;
            // What a frame looks at: the boxes of its tiles, of any kind; a pan of a tile brings the next column's in.
            for (List<CityMap.Standing> some : List.of(loose, inPlans)) for (CityMap.Standing s : some) {
                long rows = Math.min(t[3], Math.floorDiv(s.y() + s.h() - 1, (long) World.TILE)) - Math.max(t[1], Math.floorDiv(s.y(), (long) World.TILE)) + 1;
                long columns = Math.min(t[2], Math.floorDiv(s.x() + s.w() - 1, (long) World.TILE)) - Math.max(t[0], Math.floorDiv(s.x(), (long) World.TILE)) + 1;
                if (rows > 0 && columns > 0) looks += rows * columns;
                if (onTiles(s, new long[] { t[2] + 1, t[1], t[2] + 1, t[3] })) right += rows;
                if (onTiles(s, new long[] { t[0] - 1, t[1], t[0] - 1, t[3] })) leftward += rows;
            }
            for (CityMap.Standing s : of) {
                if (!onTiles(s, t)) continue;
                n++;
                long reached = 0;
                for (long ty = Math.max(t[1], Math.floorDiv(s.y(), (long) World.TILE)); ty <= Math.min(t[3], Math.floorDiv(s.y() + s.h() - 1, (long) World.TILE)); ty++) {
                    for (long tx = Math.max(t[0], Math.floorDiv(s.x(), (long) World.TILE)); tx <= Math.min(t[2], Math.floorDiv(s.x() + s.w() - 1, (long) World.TILE)); tx++) {
                        reached++;
                        tiles.add(List.of(tx, ty));
                    }
                }
                if (reached > 1) over++;
                if (inView(s, v)) {
                    shown++;
                    seen.add(s);
                }
            }
            out.printf("      %s: %,d of %,d on the tiles in view at %.1f px a plot, %,d of them over several tiles%n", what, n, of.size(), GROWN_VIEW, over);
            check("fixture: " + what + ": some reach over several of the tiles in view", n > over && over > 0 && n >= MINED_IN_VIEW);
            long column = Math.max(right, leftward);
            check("fixture: " + what + ": some on the column a tile past the view (" + column + ")", column > 0);
            MapBench.Sheet past = new MapBench.Sheet(m, set, n - 1);
            long[] before = m.standCounts();
            past.frame(x, y, GROWN_VIEW);
            long[] r = read(m, before);
            check("one more than the most outlined: the tiles that hold any are tinted (" + tiles.size() + ") and not one is made", past.outlined().isEmpty() && past.tiles() == tiles.size() && r[1] == 0,
                    past.outlined().size() + " outlined, " + past.tiles() + " tiles, " + r[1] + " made");
            check("...each box of the tiles in view looked at, twice at most: lit, and whose (" + r[0] + " of " + looks + ")", r[0] > 0 && r[0] <= 2 * looks);
            before = m.standCounts();
            past.frame(x, y, GROWN_VIEW);
            r = read(m, before);
            check("...and drawn again it looks at no box, makes none and indexes nothing", r[0] == 0 && r[1] == 0 && r[2] == 0 && r[3] == 0 && past.tiles() == tiles.size(), java.util.Arrays.toString(r));
            MapBench.Sheet none = new MapBench.Sheet(m, set, 0);
            none.frame(x, y, GROWN_VIEW);
            before = m.standCounts();
            none.frame(x + (right >= leftward ? World.TILE : -World.TILE), y, GROWN_VIEW);
            r = read(m, before);
            check("...and panned a tile it looks at the new column's boxes, lit and whose, and makes none", r[0] <= 2 * column && r[1] == 0 && r[2] == 0 && none.outlined().isEmpty(), java.util.Arrays.toString(r) + " for " + column);
            MapBench.Sheet at = new MapBench.Sheet(m, set, n);
            before = m.standCounts();
            at.frame(x, y, GROWN_VIEW);
            r = read(m, before);
            check("at the most outlined each in view is outlined once and no other (" + shown + "), those of its tiles alone made", at.outlined().size() == shown && new HashSet<>(at.outlined()).equals(seen) && r[1] <= n,
                    at.outlined().size() + " outlined, " + r[1] + " made of " + n);
            before = m.standCounts();
            at.frame(x, y, GROWN_VIEW);
            r = read(m, before);
            check("...and drawn again none is made or looked at", r[0] == 0 && r[1] == 0 && r[2] == 0 && r[3] == 0 && at.outlined().size() == shown, java.util.Arrays.toString(r));
        }

        // A view of more districts than the map keeps the sites' lists of: what is held is known to stand by the district alone.
        List<CityMap.Apart> held = new ArrayList<>();
        for (CityMap.District d : m.districts()) held.add(m.sitesOn(d, null));
        for (int i = 0; i <= CityMap.SITE_LISTS_KEPT; i++) m.siteList(1_000 + i, 1_000);
        long[] listed = m.standCounts();
        int moved = 0;
        for (int i = 0; i < held.size(); i++) if (m.sitesOn(m.districts().get(i), held.get(i)) != held.get(i)) moved++;
        check("with the sites' lists let go, those held stand and nothing is indexed", moved == 0 && read(m, listed)[3] == 0, moved + " of " + held.size());

        // The pointer on one of them.
        java.util.Map<List<Long>, Integer> onTile = new java.util.HashMap<>();
        for (List<CityMap.Standing> some : List.of(loose, inPlans)) for (CityMap.Standing s : some) {
            for (long ty = Math.floorDiv(s.y(), (long) World.TILE); ty <= Math.floorDiv(s.y() + s.h() - 1, (long) World.TILE); ty++) {
                for (long tx = Math.floorDiv(s.x(), (long) World.TILE); tx <= Math.floorDiv(s.x() + s.w() - 1, (long) World.TILE); tx++) onTile.merge(List.of(tx, ty), 1, Integer::sum);
            }
        }
        int asked = 0, lost = 0, far = 0;
        for (CityMap.Standing s : loose) {
            m.standingAt(s.type(), s.x(), s.y());
            long[] before = m.standCounts();
            CityMap.Standing got = m.standingAt(s.type(), s.x(), s.y());
            long[] r = read(m, before);
            asked++;
            if (got == null || got.type() != s.type() || !got.holds(s.x(), s.y())) lost++;
            if (r[0] > onTile.get(List.of(Math.floorDiv(s.x(), (long) World.TILE), Math.floorDiv(s.y(), (long) World.TILE))) || r[1] > 0 || r[2] > 0 || r[3] > 0) far++;
        }
        check("the pointer on one of them looks at its own tile's boxes alone (" + asked + " asked), makes none and indexes nothing", lost == 0 && far == 0, lost + " not found, " + far + " past their tile's");
    }

    /** Far out, every district with a site of a works that stands on several, not its first one's alone (REV-UX5 7). */
    static void laterSites(List<BuildingsTemplate> catalog, BuildingVisual.Type[] types, World w) throws Exception {
        int works = 0, laterOnly = 0;
        StringBuilder odd = new StringBuilder();
        long[] place = MapCheck.dryPlace(w, MapCheck.x1Side(types));
        for (BuildingVisual.Type t : types) {
            if (t == null || t.site() == null || t.sites() < 2) continue;
            long[] counts = new long[types.length];
            CityMap m = CityMap.square(Founding.DEFAULT_WORLD_SEED, place[0], place[1], types, SITED_SIDE, CityMap.DISTRICT * CityMap.DISTRICT / 2, counts);
            counts[t.id()] = Math.min(SITED_MOST, MapCheck.mineSites(m, t.id()) / t.sites());
            if (counts[t.id()] == 0) continue;
            m.reconcile(counts);
            String name = "";
            for (BuildingsTemplate k : catalog) if (k.getId() == t.id()) name = k.getName();
            boolean[] only = new boolean[t.id() + 1];
            only[t.id()] = true;
            // Where the map draws them: the district each site's middle is in.
            Set<List<Long>> drawn = new HashSet<>();
            List<CityMap.Standing> sites = new ArrayList<>();
            for (CityMap.District d : m.districts()) m.sitesIn(d, only, sites);
            for (CityMap.Standing s : sites) drawn.add(List.of(Math.floorDiv(s.x() + s.w() / 2, World.DISTRICT), Math.floorDiv(s.y() + s.h() / 2, World.DISTRICT)));
            int counted = 0;
            for (CityMap.District d : m.districts()) if (CityMap.countOf(d, only) > 0) counted++;
            works++;
            if (counted < drawn.size()) laterOnly++;
            MapBench.Sheet sheet = new MapBench.Sheet(m, every(catalog, counts));
            long[] mid = m.originOf(m.districts().get(m.districts().size() / 2));
            sheet.frame(mid[0], mid[1], FAR);
            if (sheet.level() != MapFrame.FAR || sheet.districts() != drawn.size()) odd.append(' ').append(name).append(' ').append(sheet.districts()).append(" of ").append(drawn.size());
        }
        check("fixture: works on several sites stand, with sites in districts that count none of them (" + works + " kinds, " + laterOnly + " so)", works > 0 && laterOnly > 0);
        check("far out every district with a site of theirs is tinted", odd.length() == 0, odd.toString());
    }

    /* ----- 12: a sitting recorded and followed ----- */

    /** Its recording's folder, or null. */
    static Path followed(Game g, MapBench b) throws Exception {
        out.println("--- 12. a sitting on the plain ground replays to the buildings that were clicked ---");
        b.frame.open("ground", null, null);
        // Two buildings of two kinds, far enough apart that neither is in the other's view; each point found in its own view, for the second's click comes in the pulse its view does.
        CityMap.Standing one = null, two = null;
        double[] first = null, second = null;
        for (CityMap.Standing s : oneOfEach(g, b)) {
            if (one != null && Math.abs(s.x() - one.x()) < World.DISTRICT && Math.abs(s.y() - one.y()) < World.DISTRICT) continue;
            double[] at = b.show(s, MapBench.NEAR);
            if (at == null) continue;
            if (one == null) {
                one = s;
                first = at;
            } else {
                two = s;
                second = at;
                break;
            }
        }
        check("fixture: two buildings of two kinds to click, neither in the other's view", one != null && two != null);
        if (one == null || two == null) return null;
        b.show(one, MapBench.NEAR);
        quiet(() -> { b.recording(true); return null; });
        Path folder = g.recordingFolder();
        Thread.sleep(STEP_MS);
        quiet(() -> { b.frame.month(); return null; });
        int from = g.getMonth();
        Thread.sleep(STEP_MS);
        b.show(one, MapBench.NEAR);
        b.click(first[0], first[1]);
        CityMap.Standing x = b.opened();
        Thread.sleep(STEP_MS);
        quiet(() -> { b.frame.month(); return null; });
        Thread.sleep(STEP_MS);
        b.show(two, MapBench.NEAR);
        b.show(one, MapBench.NEAR);
        Thread.sleep(STEP_MS);
        b.lookAndClick(two.x() + two.w() / 2.0, two.y() + two.h() / 2.0, MapBench.NEAR, second[0], second[1]);
        CityMap.Standing y = b.opened();
        double[] view = b.view();
        Thread.sleep(STEP_MS);
        // The hand's own gestures, each with a click some frames after and nothing between that moves the view: the wheel, which a
        // replay eases in; a drag the log keeps some points of; a key held. The wheel again, and the view it leaves is the last.
        b.show(one, MapBench.NEAR);
        List<CityMap.Standing> opened = new ArrayList<>(List.of(x == null ? one : x, y == null ? two : y));
        List<double[]> points = new ArrayList<>(List.of(first, second)), views = new ArrayList<>();
        Set<CityMap.Standing> had = new HashSet<>(List.of(one, two));
        had.addAll(opened);
        StringBuilder moved = new StringBuilder();
        for (int i = 0; i < 3; i++) {
            Thread.sleep(STEP_MS);
            double[] was = b.view();
            if (i == 0) b.wheel(700, 300, -2);
            else if (i == 1) b.drag(500, 500, 60, 40);
            else {
                b.focus();
                b.hold(KeyCode.W, HELD_MS);
            }
            Thread.sleep(STEP_MS);
            if (!java.util.Arrays.equals(was, b.view())) moved.append(i);
            MapBench.Found f = b.find(had);
            if (f == null) continue;
            had.add(f.building());
            views.add(b.view());
            points.add(f.at());
            b.click(f.at()[0], f.at()[1]);
            opened.add(b.opened());
        }
        check("fixture: the wheel, the drag and the key held moved the view, and a building was clicked after each gesture (" + moved + ")",
                moved.toString().equals("012") && opened.size() == 5 && new HashSet<>(opened).size() == 5 && !opened.contains(null), opened.toString());
        Thread.sleep(STEP_MS);
        b.wheel(700, 300, 1);
        Thread.sleep(STEP_MS);
        double[] end = b.view();
        quiet(() -> { b.frame.month(); return null; });
        int last = g.getMonth();
        Thread.sleep(2 * STEP_MS);
        quiet(() -> { b.recording(false); return null; });
        long until = System.currentTimeMillis() + WRITTEN_MS;
        while (java.util.Arrays.binarySearch(Recording.at(folder).months(), last) < 0 && System.currentTimeMillis() < until) Thread.sleep(50);
        check("fixture: a sitting of " + (last - from + 1) + " months, a building clicked in each of two views", x != null && x.type() == one.type() && y != null && y.type() == two.type() && !x.equals(y)
                && java.util.Arrays.binarySearch(Recording.at(folder).months(), from) >= 0 && java.util.Arrays.binarySearch(Recording.at(folder).months(), last) >= 0, x + " " + y);

        // The log: before every press its view, to the last digit; the cards as they opened.
        List<InputLog.Event> log = InputLog.read(InputLog.sittings(folder).get(0));
        List<CityMap.Standing> cards = new ArrayList<>();
        int presses = 0, plain = 0, land = 0;
        double[] lastView = null;
        boolean exact = false;
        Set<List<Double>> logged = new HashSet<>();
        List<double[]> atPress = new ArrayList<>();
        for (InputLog.Event e : log) {
            switch (e.kind()) {
                case MAP_VIEW -> {
                    if ((e.code() & InputLog.PLAIN) != 0) plain++; else if (e.c() > 0) land++;
                    lastView = new double[] { e.a(), e.b(), e.c() };
                    logged.add(List.of(e.a(), e.b(), e.c()));
                }
                case PRESS -> {
                    presses++;
                    atPress.add(lastView);
                    if (presses == 2) exact = java.util.Arrays.equals(lastView, view);
                }
                case CARD -> cards.add(e.standing());
                default -> { }
            }
        }
        check("the plain ground's view is logged before the press made in it, to the last digit, and no land office's is", presses == 6 && plain >= 2 && land == 0 && exact, presses + " presses, " + plain + " plain views");
        // The fourth press is the drag's.
        boolean gestures = views.size() == 3 && presses == 6;
        for (int i = 0; gestures && i < 3; i++) gestures = java.util.Arrays.equals(atPress.get(i == 0 ? 2 : i + 3), views.get(i));
        check("...the gestures' too", gestures);
        check("...and the cards as they opened", cards.equals(opened), cards.toString());

        // Followed, from the first month, by the replay's own clock, the key heard in the copy too.
        b.focus();
        List<MapBench.Followed> got = quiet(() -> b.follow(folder, from, points));
        List<CityMap.Standing> shown = new ArrayList<>();
        for (MapBench.Followed f : got) shown.add(f.card());
        check("followed, the same five cards open in their turn, and a month loaded closes none", shown.equals(opened), shown.toString());
        boolean under = got.size() == opened.size();
        for (MapBench.Followed f : got) under &= f.plot() != null && f.card() != null && f.card().holds((long) Math.floor(f.plot()[0]), (long) Math.floor(f.plot()[1]));
        check("...and each is the building under the recorded click in the copy's own view", under, got.toString());
        StringBuilder off = new StringBuilder();
        for (int i = 0; i < views.size() && i + 2 < got.size(); i++) if (!java.util.Arrays.equals(got.get(i + 2).view(), views.get(i))) off.append(' ').append(i).append(' ').append(java.util.Arrays.toString(got.get(i + 2).view())).append(" for ").append(java.util.Arrays.toString(views.get(i)));
        check("after the wheel, the drag and the key each click is in the view it was made in, to the last digit", off.length() == 0 && got.size() == 5 && views.size() == 3, off.toString());
        Thread.sleep(STEP_MS);
        check("...and the sitting ends in the view its last gesture left, whatever the replay had still to ease", java.util.Arrays.equals(b.view(), end), java.util.Arrays.toString(b.view()) + " for " + java.util.Arrays.toString(end));
        // From the first of the log's views on.
        int from0 = 0, strange = 0;
        List<double[]> shownViews = b.followedViews();
        while (from0 < shownViews.size() && !logged.contains(asList(shownViews.get(from0)))) from0++;
        for (int i = from0; i < shownViews.size(); i++) if (!logged.contains(asList(shownViews.get(i)))) strange++;
        check("...and no view on the way is one the sitting did not have (" + (shownViews.size() - from0) + " seen)", strange == 0 && shownViews.size() - from0 >= 5, strange + " of " + shownViews.size());
        quiet(() -> { b.leaveReplay(); return null; });

        // The cards left out of the log: each click alone opens its building.
        Path uncarded = without(folder, log, Set.of(InputLog.Kind.CARD));
        List<CityMap.Standing> clicked = new ArrayList<>();
        for (MapBench.Followed f : quiet(() -> b.follow(uncarded, from, points))) if (f.card() != null) clicked.add(f.card());
        check("with no card logged the clicks after the gestures open their buildings in the copy", clicked.size() >= 3 && clicked.subList(clicked.size() - 3, clicked.size()).equals(opened.subList(opened.size() - 3, opened.size())), clicked.toString());
        quiet(() -> { b.leaveReplay(); return null; });

        // The log's first card alone: the clicks after it, caught up on, open others in the copy, and the log has the first open still.
        Path single = without(folder, log, e -> e.kind() == InputLog.Kind.CARD && !opened.get(0).equals(e.standing()));
        CityMap.Standing[] again = quiet(() -> b.rejoined(single, from, opened.get(0)));
        check("fixture: stopped mid-month where a click has opened a card the log has not", again[0] != null && !again[0].equals(opened.get(0)), java.util.Arrays.toString(again));
        check("a Follow joined again mid-month has the log's card, whatever the clicks it caught up on opened", opened.get(0).equals(again[1]), java.util.Arrays.toString(again));
        quiet(() -> { b.leaveReplay(); return null; });

        // The same log without the views and the cards: what Follow did before they were kept.
        Path bare = without(folder, log, Set.of(InputLog.Kind.MAP_VIEW, InputLog.Kind.CARD));
        List<MapBench.Followed> blind = quiet(() -> b.follow(bare, from, points));
        List<CityMap.Standing> blindly = new ArrayList<>();
        for (MapBench.Followed f : blind) blindly.add(f.card());
        check("...which a log without the views and the cards does not (what they are kept for)", !blindly.equals(opened), blindly.toString());
        quiet(() -> { b.leaveReplay(); return null; });
        return folder;
    }

    static List<Double> asList(double[] v) { return List.of(v[0], v[1], v[2]); }

    /** A copy of a recording whose log has none of the kinds. */
    static Path without(Path folder, List<InputLog.Event> log, Set<InputLog.Kind> kinds) throws Exception { return without(folder, log, e -> kinds.contains(e.kind())); }

    /** A copy of a recording whose log has none of the events left out. */
    static Path without(Path folder, List<InputLog.Event> log, java.util.function.Predicate<InputLog.Event> left) throws Exception {
        Path bare = TempDirs.create("mapfollow").resolve(folder.getFileName().toString());
        java.nio.file.Files.createDirectories(bare);
        List<Path> logs = InputLog.sittings(folder);
        try (java.util.stream.Stream<Path> files = java.nio.file.Files.walk(folder)) {
            for (Path f : (Iterable<Path>) files::iterator) {
                if (logs.contains(f) || f.equals(folder)) continue;
                Path to = bare.resolve(folder.relativize(f).toString());
                if (java.nio.file.Files.isDirectory(f)) java.nio.file.Files.createDirectories(to);
                else java.nio.file.Files.copy(f, to);
            }
        }
        InputLog.Writer writer = InputLog.open(bare, Recording.at(folder).id(), InputLog.startOf(logs.get(0)));
        for (InputLog.Event e : log) if (!left.test(e)) writer.add(e);
        writer.close();
        return bare;
    }

    /* ----- 13: the globe ----- */

    static void onTheGlobe() throws Exception {
        out.println("--- 13. the globe hides the card, and the plane shows it again ---");
        if (!EarthSite.gameData().here()) {
            out.println("      skipped: no Earth data here (" + EarthSite.gameData().words() + ")");
            return;
        }
        GameFiles files = GameFiles.scratch("maphooksearth");
        GamePrefs prefs = GamePrefs.load(files);
        prefs.setFullScreen(false);
        prefs.setConstructionOpen(false);
        prefs.save(files);
        Game g = quiet(() -> ham.citybuildersim.ui.FollowBench.fx(() -> LongPlaytest.probeTodayCity(files, EARTH_SPOT)));
        MapBench b = quiet(() -> new MapBench(g));
        b.frame.open("ground", null, null);
        check("fixture: a house's card is open over the city on Earth, the clock stopped", openOn(g, b, "House") && b.cardBox() != null && !b.frame.clockRunning());
        double[] view = b.view();
        CityMap.Standing at = b.opened();
        b.toGlobe();
        b.frame.mapIdle(IDLE_MS);
        check("on the globe, which draws no building, the card is not shown, and not closed", b.view() == null && b.cardBox() == null && at != null && at.equals(b.opened()));
        if (view != null) b.lookAt(view[0], view[1], view[2]);
        b.frame.mapIdle(IDLE_MS);
        check("...and back on the plane it is, with its building", b.cardBox() != null && at != null && b.boxOf(at) != null && inside(b.cardBox(), b.frame.groundBox()));
        placedOnEarth(g, b);
        b.frame.shut();
    }

    /** 14's on Earth: steep ground is no place for a building, and on the globe, where no ghost is drawn, no click orders. */
    static void placedOnEarth(Game g, MapBench m) throws Exception {
        out.println("--- 14. ...on Earth: steep ground is no place for it, and on the globe no click orders ---");
        PlaceBench b = new PlaceBench(m);
        BuildingsTemplate school = kind(g, "Elementary School"), road = kind(g, "Paved Road");
        CityLand land = g.getCityLand();
        World world = World.of(land.key());
        long[] steep = quiet(() -> FollowBench.fx(() -> {
            long[] p = steep(land);
            if (p != null) g.getLandManager().buyRectForTest(p[0] - 16, p[1] - 16, p[0] + 32, p[1] + 32, g.getMonth());
            g.getLandManager().buyRectForTest(land.siteX() - World.DISTRICT, land.siteY() - World.DISTRICT, land.siteX() + World.DISTRICT, land.siteY() + World.DISTRICT, g.getMonth());
            g.setCashForTest(Founding.WEALTHY_CASH);
            return p;
        }));
        check("fixture: a plot of steep dry ground within " + STEEP_OUT + " plots of the centre", steep != null);
        m.frame.open("ground", null, null);
        b.start(school);
        if (steep != null) {
            look(b, steep[0], steep[1], PLACE_NEAR);
            double[] no = b.find((w, f) -> "steep ground".equals(w));
            check("ON STEEP GROUND OF THE CITY'S IT SAYS SO, and does not fit", no != null && !b.fits(no[0], no[1]), b.tags().toString());
        }
        // Every tile's ground let go, as the map lets it go: the pointer asks for it, and waits for none of it.
        look(b, land.siteX(), land.siteY(), PLACE_NEAR);
        double[] bare = b.find((w, f) -> f);
        check("fixture: ground it fits on", bare != null, b.tags().toString());
        if (bare != null) {
            long[] plot = b.plotAt(bare[0], bare[1]);
            check("where it fits the ground is what the model builds on", World.buildable(world.terrainAt(plot[0], plot[1]), world.reliefAt(plot[0], plot[1])));
            boolean away = b.groundGone(bare[0], bare[1]);
            check("OVER GROUND THAT IS NOT IN HAND IT DOES NOT FIT, says that the map is being drawn, and reads none of it", away);
            b.painted();
            check("...and fits when it is", b.fits(bare[0], bare[1]), b.words(bare[0], bare[1]));
        }
        b.start(road);
        double[] win = m.frame.window();
        check("fixture: a road fits wherever the pointer is on the plane", b.fits(win[0] / 2, win[1] / 2) && b.onMap());
        m.toGlobe();
        m.frame.mapIdle(IDLE_MS);
        long before = onSite(g, road);
        b.hover(win[0] / 2, win[1] / 2);
        check("ON THE GLOBE NO GHOST IS DRAWN AND NOTHING FITS", !b.onMap() && !b.fits(win[0] / 2, win[1] / 2) && !b.crosshair(), b.words(win[0] / 2, win[1] / 2));
        m.click(win[0] / 2, win[1] / 2);
        check("...and a click orders none (" + before + " on site, now " + onSite(g, road) + ")", onSite(g, road) == before && m.level() < 0);
        check("...and it is still being placed", "Paved Road".equals(b.placing()));
        look(b, land.siteX(), land.siteY(), PLACE_NEAR);
        check("...and goes on on the plane", b.onMap());
        m.frame.key(KeyCode.ESCAPE);
    }

    /** A plot of steep dry ground, with another beside it, near a city's centre; null for none. */
    static long[] steep(CityLand land) {
        World world = World.of(land.key());
        for (int r = 16; r < STEEP_OUT; r += 8) for (int at = -r; at <= r; at += 8) {
            for (long[] p : new long[][] { { land.siteX() + at, land.siteY() - r }, { land.siteX() + at, land.siteY() + r }, { land.siteX() - r, land.siteY() + at }, { land.siteX() + r, land.siteY() + at } }) {
                boolean all = true;
                for (int i = 0; all && i < 16; i += 5) for (int j = 0; all && j < 16; j += 5) {
                    all = World.dry(world.terrainAt(p[0] + i, p[1] + j)) && !World.buildable(world.terrainAt(p[0] + i, p[1] + j), world.reliefAt(p[0] + i, p[1] + j));
                }
                if (all) return p;
            }
        }
        return null;
    }

    /* ----- 15: a tile in view is counted whole (EDL1) ----- */

    /** Whether the plans of a view's districts and of those about it are drawn, drawing them: a map keeps CityMap.PLANS_KEPT of them, fewer than section 15's coast has. */
    static boolean planned(CityMap m, double[] v) {
        TilePainter.Input in = new TilePainter.Input();
        long x0 = Math.floorDiv((long) Math.floor(v[0]), (long) World.DISTRICT) - 1, x1 = Math.floorDiv((long) Math.floor(v[2]), (long) World.DISTRICT) + 1;
        long y0 = Math.floorDiv((long) Math.floor(v[1]), (long) World.DISTRICT) - 1, y1 = Math.floorDiv((long) Math.floor(v[3]), (long) World.DISTRICT) + 1;
        boolean all = false;
        for (int pass = 0; pass < PLAN_PASSES && !all; pass++) {
            all = true;
            for (long dy = y0; dy <= y1; dy++) for (long dx = x0; dx <= x1; dx++) {
                CityMap.District d = m.districtOfTile(dx * CityMap.TILES_A_SIDE, dy * CityMap.TILES_A_SIDE);
                if (d == null || m.planned(d)) continue;
                m.tileInput(dx * CityMap.TILES_A_SIDE, dy * CityMap.TILES_A_SIDE, in);
                all &= m.planned(d);
            }
        }
        return all;
    }

    /** A coast with every site of its ground worked and nothing else. */
    static CityMap worked(BuildingVisual.Type[] types) throws Exception {
        World w = World.of(Founding.DEFAULT_WORLD_SEED);
        long[] counts = new long[types.length];
        CityMap m = MapCheck.coastal(Founding.DEFAULT_WORLD_SEED, w.foundingX() - CityMap.DISTRICT, w.foundingY(), types, EDGE_SIDE, counts);
        java.util.Map<String, Long> left = new java.util.HashMap<>();
        for (BuildingVisual.Type t : types) {
            if (t == null || t.site() == null) continue;
            String field = t.site() + " " + t.field();
            long free = left.computeIfAbsent(field, k -> MapCheck.mineSites(m, t.id()));
            counts[t.id()] = free / Math.max(1, t.sites());
            left.put(field, free - counts[t.id()] * Math.max(1, t.sites()));
        }
        m.reconcile(counts);
        return m;
    }

    static void pastTheEdge() throws Exception {
        out.println("--- 15. a neighbouring district's site on a tile partly in view is counted and tints it ---");
        List<BuildingsTemplate> catalog = new BuildingCatalog().load();
        BuildingVisual.Type[] types = BuildingVisual.table(catalog);
        CityMap m = worked(types);
        List<CityMap.Standing> sites = new ArrayList<>();
        List<CityMap.District> whose = new ArrayList<>();
        long[] counts = new long[types.length];
        for (CityMap.District d : m.districts()) for (CityMap.DrawnSite s : m.siteList(d.dx, d.dy)) {
            if (s.mine() < 0) continue;
            whose.add(d);
            sites.add(new CityMap.Standing(s.mine(), s.x0(), s.y0(), (int) (s.x1() - s.x0() + 1), (int) (s.y1() - s.y0() + 1)));
            counts[s.mine()]++;
        }
        // MSB1 (2026-12-02): two fields' sites rounded to one box were listed twice, so the sites below stood twice on it.
        Set<List<Long>> boxes = new HashSet<>();
        int repeated = 0;
        for (CityMap.Standing s : sites) if (!boxes.add(List.of(s.x(), s.y(), (long) s.w(), (long) s.h()))) repeated++;
        check("the coast's sites stand once each on their boxes (MSB1): " + sites.size() + " listed, " + repeated + " twice", repeated == 0);
        MapBuildings.Lit set = every(catalog, counts);
        MapBench.Sheet size = new MapBench.Sheet(m, set);
        size.frame(0, 0, GROWN_NEAR);
        double[] span = size.inView();
        String[] sides = { "west", "east", "north", "south" };
        for (int side = 0; side < 4; side++) {
            int tried = 0, tinted = 0, outlined = 0, same = 0;
            String off = "";
            for (int i = 0; i < sites.size() && tried < EDGE_SITES; i++) {
                CityMap.Standing s = sites.get(i);
                // The edge of the district it is listed with that it reaches over, toward the view.
                boolean across = side < 2, low = side % 2 == 1;
                long from = across ? s.x() : s.y(), size0 = across ? s.w() : s.h();
                long edge = m.originOf(whose.get(i))[across ? 0 : 1] + (low ? 0 : World.DISTRICT);
                if (low ? from >= edge : from + size0 <= edge) continue;
                tried++;
                // The view begins (or ends) EDGE_IN plots past the edge, on the tile the site reaches onto; and then half a plot past it, the site in view.
                for (double in : new double[] { EDGE_IN, 0.5 }) {
                    double at = low ? edge - in : edge + in;
                    double x = across ? at - span[low ? 2 : 0] : s.x() + s.w() / 2.0, y = across ? s.y() + s.h() / 2.0 : at - span[low ? 3 : 1];
                    size.frame(x, y, GROWN_NEAR);
                    double[] v = size.inView();
                    long[] t = tilesOf(v);
                    Set<List<Long>> tiles = new HashSet<>();
                    List<CityMap.Standing> seen = new ArrayList<>();
                    int n = 0;
                    boolean drawn = planned(m, v);
                    for (CityMap.Standing o : sites) {
                        if (!onTiles(o, t)) continue;
                        n++;
                        if (inView(o, v)) seen.add(o);
                        for (long ty = Math.max(t[1], Math.floorDiv(o.y(), (long) World.TILE)); ty <= Math.min(t[3], Math.floorDiv(o.y() + o.h() - 1, (long) World.TILE)); ty++) {
                            for (long tx = Math.max(t[0], Math.floorDiv(o.x(), (long) World.TILE)); tx <= Math.min(t[2], Math.floorDiv(o.x() + o.w() - 1, (long) World.TILE)); tx++) tiles.add(List.of(tx, ty));
                        }
                    }
                    boolean here = drawn && onTiles(s, t) && inView(s, v) == (in < 1);
                    MapBench.Sheet past = new MapBench.Sheet(m, set, n - 1);
                    past.frame(x, y, GROWN_NEAR);
                    boolean tint = here && past.tiles() == tiles.size() && past.outlined().isEmpty();
                    MapBench.Sheet most = new MapBench.Sheet(m, set, n);
                    most.frame(x, y, GROWN_NEAR);
                    boolean out0 = here && most.tiles() == 0 && most.outlined().size() == seen.size() && new HashSet<>(most.outlined()).equals(new HashSet<>(seen));
                    if (in < 1) {
                        if (tint && out0) same++;
                    } else {
                        if (tint) tinted++;
                        else if (off.isEmpty()) off = s + " beside " + edge + ": " + past.tiles() + " tiles tinted of " + tiles.size() + ", " + past.outlined().size() + " outlined, " + n + " counted";
                        if (out0) outlined++;
                    }
                }
            }
            check("fixture: sites that reach over a district's edge toward a view with it on its " + sides[side] + " (" + tried + ")", tried > 0);
            check("the " + sides[side] + ": the view " + EDGE_IN + " plots into its tile, one more than the most outlined tints each tile that holds any", tinted == tried, tinted + " of " + tried + ": " + off);
            check("...at the most, those in view are outlined and no other", outlined == tried, outlined + " of " + tried);
            check("...and so once the view has the site in it", same == tried, same + " of " + tried);
        }
    }

    /* ----- 16: what stands on the sea (EDL1) ----- */

    /** A plot as a jacket's wells are kept. */
    static long plotOf(long x, long y) { return x << 32 | (y & 0xffffffffL); }

    static void atSea() throws Exception {
        out.println("--- 16. what stands on the sea is lit, and indexed once a change of it ---");
        List<BuildingsTemplate> catalog = new BuildingCatalog().load();
        BuildingVisual.Type[] types = BuildingVisual.table(catalog);
        int jacket = -1, well = -1, house = -1;
        for (BuildingsTemplate t : catalog) {
            if (t.isPlatform()) jacket = t.getId();
            if (t.isPlatformWell()) well = t.getId();
            if (t.getName().equals("House")) house = t.getId();
        }
        World w = World.of(Founding.DEFAULT_WORLD_SEED);
        CityMap m = MapCheck.coastal(Founding.DEFAULT_WORLD_SEED, w.foundingX() - CityMap.DISTRICT, w.foundingY(), types, 2, new long[types.length]);
        check("fixture: the catalog's platform and platform well, and a map of a coast", jacket >= 0 && well >= 0 && house >= 0 && MapBench.plan(m));
        // Two fields of three platforms, with wells on their own tile, on the next and two on one tile: off the coast, and at the world's far corner.
        double[][] middles = { { w.foundingX() + 4_000.5, w.foundingY() + 3_000.25 }, { World.SIDE - 70.5, World.SIDE - 60.75 } };
        List<CityMap.Jacket> jackets = new ArrayList<>();
        List<List<CityMap.Standing>> truth = new ArrayList<>();
        for (double[] at : middles) {
            List<CityMap.Standing> here = new ArrayList<>();
            for (int i = 0; i < 3; i++) {
                double x = at[0] + 20.0 * i, y = at[1] - 9.0 * i;
                long px = (long) Math.floor(x), py = (long) Math.floor(y);
                List<Long> wells = new ArrayList<>();
                long[][] plots = { { px + 3, py }, { px + 3, py + 1 }, { px - World.TILE, py - 2 } };
                here.add(new CityMap.Standing(jacket, px, py, 1, 1));
                for (int k = 0; k <= i && k < plots.length; k++) {
                    wells.add(plotOf(plots[k][0], plots[k][1]));
                    here.add(new CityMap.Standing(well, plots[k][0], plots[k][1], 1, 1));
                }
                jackets.add(new CityMap.Jacket(x, y, wells.size(), List.copyOf(wells)));
            }
            truth.add(here);
        }
        m.atSea(new CityMap.AtSea(List.copyOf(jackets), List.of()));
        long[] both = new long[types.length];
        both[jacket] = jackets.size();
        both[well] = truth.get(0).size() + truth.get(1).size() - jackets.size();
        // The wells alone first: what is kept for one set is not another's.
        for (int lit = 2; lit >= 0; lit--) {
            String what = lit == 0 ? "the platforms and their wells" : lit == 1 ? "the platforms alone" : "the wells alone";
            long[] counts = both.clone();
            if (lit == 1) counts[well] = 0;
            if (lit == 2) counts[jacket] = 0;
            MapBuildings.Lit set = every(catalog, counts);
            for (int at = 0; at < 2; at++) {
                String where = what + (at == 0 ? ", off the coast" : ", at the world's far corner");
                double[] c = middles[at];
                Set<CityMap.Standing> wanted = new HashSet<>();
                Set<List<Long>> tiles = new HashSet<>();
                for (CityMap.Standing s : truth.get(at)) {
                    if (lit == 1 && s.type() != jacket || lit == 2 && s.type() != well) continue;
                    wanted.add(s);
                    tiles.add(List.of(Math.floorDiv(s.x(), (long) World.TILE), Math.floorDiv(s.y(), (long) World.TILE)));
                }
                MapBench.Sheet most = new MapBench.Sheet(m, set, wanted.size());
                long[] before = m.standCounts();
                most.frame(c[0], c[1], GROWN_NEAR);
                long[] r = read(m, before);
                check(where + ": each outlined on its own plot and no other (" + wanted.size() + ")", most.outlined().size() == wanted.size() && new HashSet<>(most.outlined()).equals(wanted) && most.tiles() == 0,
                        most.outlined() + " for " + wanted);
                before = m.standCounts();
                most.frame(c[0], c[1], GROWN_NEAR);
                r = read(m, before);
                check("...drawn again nothing is made or indexed", r[1] == 0 && r[2] == 0 && r[3] == 0 && most.outlined().size() == wanted.size(), java.util.Arrays.toString(r));
                MapBench.Sheet past = new MapBench.Sheet(m, set, wanted.size() - 1);
                before = m.standCounts();
                past.frame(c[0], c[1], GROWN_NEAR);
                r = read(m, before);
                check("...one more than the most outlined: the tiles that hold any are tinted (" + tiles.size() + ") and not one is made", past.outlined().isEmpty() && past.tiles() == tiles.size() && r[1] == 0,
                        past.outlined().size() + " outlined, " + past.tiles() + " tiles, " + r[1] + " made");
            }
        }
        // A well sunk and a platform gone: the same sheet's next frame has the sea as it is, indexed once.
        MapBench.Sheet sheet = new MapBench.Sheet(m, every(catalog, both));
        sheet.frame(middles[0][0], middles[0][1], GROWN_NEAR);
        int was = sheet.outlined().size();
        List<CityMap.Jacket> now = new ArrayList<>(jackets);
        CityMap.Jacket first = now.get(0);
        long px = (long) Math.floor(first.x()) + 5, py = (long) Math.floor(first.y()) + 5;
        List<Long> more = new ArrayList<>(first.wellPlots());
        more.add(plotOf(px, py));
        now.set(0, new CityMap.Jacket(first.x(), first.y(), more.size(), more));
        CityMap.Jacket gone = now.remove(1);
        m.atSea(new CityMap.AtSea(List.copyOf(now), List.of()));
        long[] before = m.standCounts();
        sheet.frame(middles[0][0], middles[0][1], GROWN_NEAR);
        long[] r = read(m, before);
        check("the oil at sea handed over changed: the next frame has the well sunk and not the platform gone, indexed once", sheet.outlined().size() == was + 1 - 1 - gone.wellPlots().size()
                && sheet.outlined().contains(new CityMap.Standing(well, px, py, 1, 1)) && !sheet.outlined().contains(new CityMap.Standing(jacket, (long) Math.floor(gone.x()), (long) Math.floor(gone.y()), 1, 1)) && r[3] == 1,
                was + " outlined, then " + sheet.outlined().size() + ", indexed " + r[3]);
        m.atSea(new CityMap.AtSea(List.copyOf(now), List.of()));
        before = m.standCounts();
        sheet.frame(middles[0][0], middles[0][1], GROWN_NEAR);
        check("...and the same handed over again indexes nothing", read(m, before)[3] == 0);
        // Another set: nothing at sea of it.
        long[] ashore = new long[types.length];
        ashore[house] = 1;
        MapBench.Sheet land = new MapBench.Sheet(m, every(catalog, ashore), 0);
        land.frame(middles[0][0], middles[0][1], GROWN_NEAR);
        check("a set with no platform and no well lights nothing on the sea", land.outlined().isEmpty() && land.tiles() == 0);
    }

    /* ----- 17: the globe's view is held too (EDL1) ----- */

    static void heldOnTheGlobe() throws Exception {
        out.println("--- 17. a sitting on the ground of a city on Earth is followed in its own views ---");
        if (!EarthSite.gameData().here()) {
            out.println("      skipped: no Earth data here (" + EarthSite.gameData().words() + ")");
            return;
        }
        GameFiles files = GameFiles.scratch("maphooksheld");
        GamePrefs prefs = GamePrefs.load(files);
        prefs.setFullScreen(false);
        prefs.setConstructionOpen(false);
        prefs.save(files);
        Game g = quiet(() -> ham.citybuildersim.ui.FollowBench.fx(() -> LongPlaytest.probeTodayCity(files, EARTH_SPOT)));
        MapBench b = quiet(() -> new MapBench(g));
        b.frame.open("ground", null, null);
        b.frame.mapIdle(IDLE_MS);
        double[] home = b.view();
        if (home != null) b.lookAt(home[0], home[1], MapBench.NEAR);
        quiet(() -> { b.recording(true); return null; });
        Path folder = g.recordingFolder();
        Thread.sleep(STEP_MS);
        quiet(() -> { b.frame.month(); return null; });
        int from = g.getMonth();
        // Near, then far out, and at each the wheel (which a replay eases in), a drag the log keeps some points of, and a key held; a press after each says where the view was.
        StringBuilder moved = new StringBuilder();
        List<double[]> views = new ArrayList<>();
        boolean globe = true;
        for (int far = 0; far < 2; far++) {
            Thread.sleep(STEP_MS);
            if (far == 1) {
                b.toGlobe();
                globe &= b.view() == null;
            } else globe &= b.view() != null;
            for (int i = 0; i < 3; i++) {
                Thread.sleep(STEP_MS);
                double[] was = b.logged();
                if (i == 0) b.wheel(700, 300, far == 0 ? -2 : 1);
                else if (i == 1) b.drag(500, 500, 60, 40);
                else {
                    b.focus();
                    b.hold(KeyCode.W, HELD_MS);
                }
                Thread.sleep(STEP_MS);
                double[] is = b.logged();
                if (!java.util.Arrays.equals(was, is)) moved.append(i);
                views.add(is);
                globe &= is != null && is[0] == 1;
            }
        }
        check("fixture: a sitting near and far out on a city on Earth, each gesture moving the globe's view (" + moved + ")", globe && moved.toString().equals("012012"));
        quiet(() -> { b.frame.month(); return null; });
        int last = g.getMonth();
        Thread.sleep(2 * STEP_MS);
        double[] end = b.logged();
        quiet(() -> { b.recording(false); return null; });
        long until = System.currentTimeMillis() + WRITTEN_MS;
        while (java.util.Arrays.binarySearch(Recording.at(folder).months(), last) < 0 && System.currentTimeMillis() < until) Thread.sleep(50);
        Set<List<Double>> logged = new HashSet<>();
        int plain = 0;
        for (InputLog.Event e : InputLog.read(InputLog.sittings(folder).get(0))) {
            if (e.kind() != InputLog.Kind.MAP_VIEW || (e.code() & InputLog.PLAIN) == 0) continue;
            plain++;
            logged.add(List.of((double) (e.code() & InputLog.GLOBE), e.a(), e.b(), e.c(), e.d()));
        }
        StringBuilder unlogged = new StringBuilder();
        for (int i = 0; i < views.size(); i++) if (!logged.contains(listed(views.get(i)))) unlogged.append(' ').append(i);
        check("the view each gesture left is in the log as the plain ground's and the globe's (" + plain + ")", unlogged.length() == 0 && plain >= views.size(), unlogged.toString());
        b.focus();
        List<double[]> got = quiet(() -> b.followGround(folder, from));
        int from0 = 0, strange = 0;
        while (from0 < got.size() && !logged.contains(listed(got.get(from0)))) from0++;
        String odd = "";
        for (int i = from0; i < got.size(); i++) if (!logged.contains(listed(got.get(i)))) {
            strange++;
            if (odd.isEmpty()) odd = java.util.Arrays.toString(got.get(i));
        }
        check("followed, no view of the ground is one the sitting did not have (" + (got.size() - from0) + " seen)", strange == 0 && got.size() - from0 >= views.size(), strange + " of " + (got.size() - from0) + ": " + odd);
        List<List<Double>> turn = new ArrayList<>();
        for (double[] v : got) turn.add(listed(v));
        int at = 0, met = 0;
        for (double[] v : views) {
            int next = at;
            while (next < turn.size() && !turn.get(next).equals(listed(v))) next++;
            if (next == turn.size()) break;
            at = next;
            met++;
        }
        check("...each gesture's view comes in its turn", met == views.size(), met + " of " + views.size());
        Thread.sleep(STEP_MS);
        check("...and the sitting ends in the view its last gesture left", java.util.Arrays.equals(b.logged(), end), java.util.Arrays.toString(b.logged()) + " for " + java.util.Arrays.toString(end));
        quiet(() -> { b.leaveReplay(); return null; });
        b.frame.shut();
    }

    static List<Double> listed(double[] v) {
        List<Double> out = new ArrayList<>();
        for (double d : v) out.add(d);
        return out;
    }
}
