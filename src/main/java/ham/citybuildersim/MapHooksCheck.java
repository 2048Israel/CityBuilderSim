package ham.citybuildersim;

import ham.citybuildersim.ui.FollowBench;
import ham.citybuildersim.ui.FrameBench;
import ham.citybuildersim.ui.MapBench;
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
 *  13. THE GLOBE HIDES THE CARD, whose building it does not draw, and the plane shows it again (REV-UX5); and (UXM1) a notch
 *      inside the handoff, where the globe's picture is laid over the plane, the traffic lens's streets are laid after it, over it.
 *
 *  14. NOTHING IS PLACED ON THE MAP, AND LAND IS STILL BOUGHT FROM IT (UX18; UX7's placing, which this section proved until then,
 *      is gone: Jerus, 2026-12-02, "get rid of it and remove the option to place it on the map"). Build's card has one way to order,
 *      its Build, which says the order in the page's own words (BuildScreen.orderPress()) and no plot to tell it from; no button on
 *      the page places on the map; a click on the plain ground's bare plots beside it orders nothing and opens no card. With the land
 *      office's tools on the map, a real click on an offer's free ground opens that offer's card with its Buy, or, short of cash, the
 *      ways to pay it (Jerus, 12-02: "Land you can still select map to buy right?").
 *  15. A TILE IN VIEW IS COUNTED WHOLE (EDL1): a site that reaches over from the next district onto a tile partly in view is
 *      counted and tints it wherever on that tile the view begins or ends, on each of its four sides.
 *
 *  16. WHAT STANDS ON THE SEA IS LIT (EDL1): a platform on its jacket's plot, its wells each on their own, those of the kinds lit
 *      and no other, where no district is, off the coast and at the world's far corner; counted before one is made, indexed
 *      once a change of the oil at sea.
 *
 *  17. THE GLOBE'S VIEW IS HELD TOO (EDL1): a sitting on the ground of a city on Earth, near and far out, followed, has the log's
 *      views and no other through the wheel, a drag and a key held, and ends in its last.
 *
 *  18. THE LIST'S ROW UNDER THE POINTER LIGHTS ITS PLANTS (UXM1, mockup 1): in the panel, the row the scene has under the pointer
 *      lights MapBuildings.works() of its sector, red with SectorsView's loss in the legend where it is losing; straight onto the
 *      next row, the next one's; onto the map, nothing; moving on the row draws the map no frame; laid wide, nothing.
 *
 *  19. THE MONTH LIGHTS ITS BUILDINGS (UXM1, mockup 4): a sector's The month in the panel lights its works beside it (as main did,
 *      the books' first page), and ITS BUILDINGS' row under the pointer its own kind alone, MapBuildings.kind().
 *
 *  20. THE TRAFFIC LENS (UXM1, mockup 5): the console's Traffic and Roads' "Traffic on the map" tint every street in view, near and
 *      far, in the colour of the model's word for the streets' one flow (the model keeps the city's, not a street's), with a key of
 *      its getters' words inside the map's free part; a month keeps it; Traffic again, the switch again, None and another city put
 *      it out, and the picture is the one before; far out, a district whose plan is let go is tinted from its far picture's paved
 *      streets.
 *
 *  21. THE CHAIN'S CALL-OUTS (UXM1, mockup 6): The chain in the panel has what comes in and what goes out at the town's edge,
 *      ChainView's lines, inside the map's free part and clear of each other; the new month's a month on; none beside the list,
 *      wide, or with the page put away.
 *
 *  22. THE CARD'S WAYS ON AND THE LIT CARD (UX23, mockups 15 and 16): the city's own card has Pull down, which lands on Construction's Pull down with the
 *      kind picked and nothing pulled down, an investors' and the bank's none; an investors' card says how its sector runs and what the sector kept, its
 *      account and what it owes as the sector page does, and its statement door opens the sector's income statement; Light it lights the kind; the lit
 *      card counts each kind with its share (the shares add to a whole), gives the sites still building a row that lights nothing, lights one kind alone
 *      from its box (a second press, all), and the rest of the map dims while a set is lit and not otherwise.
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

    /** How far a dimmed pixel's channel may be from what the dial gives (levels of 255): the canvas blends in 8 bits. */
    static final int DIM_SLACK = 3;

    /** The most of a lit view that may be left undimmed outside the outlines (a share of its pixels): the place labels and the scale bar, drawn after the dim, stand over it with their edges. */
    static final double OVER_THE_DIM = 0.01;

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

    /** Section 14's scale on the land office's map (pixels a plot): an offer's ground drawn and picked there. */
    static final double BUY_SCALE = 1.5;

    /** The place on Earth section 13's city is founded at. */
    static final String EARTH_SPOT = "Medellin";

    /** How far inside the handoff section 13 looks at the traffic lens, in notches of the wheel: 0.1, where the globe's picture is laid over the plane at 90% (GlobeFrame.crossfade()). */
    static final double SWAP_DEPTH = 0.1;

    /** Where section 20's far picture has its paved band across (its band down at half of it) and its highway's, in plots: 96 and 200, on whole pixels of DistrictPicture.PLOTS_A_PIXEL. */
    static final int PAVED_AT = 96, HIGHWAY_AT = 200;

    /** Frames drawn with nothing moved, the most months waited for a map whose plots have moved, and the houses opened in each for one whose tile has. */
    static final int STILL_FRAMES = 5, MONTHS_MOVED = 3, MONTHS_BUILT = 6, HOMES_BUILT = 40;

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
        listRows(g, b);
        monthRows(g, b);
        trafficLens(g, b);
        callouts(g, b);
        waysOn(g, b);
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
        followed(g, b);
        buyingStays(g, b);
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
        // The chip says whose, and the sector says which (the card's line under its name, its door): the second null for the city's and the bank's.
        String[][] known = { { "Elementary School", "The city's", null }, { "Police Station", "The city's", null }, { "Walk-in Clinic", "The city's", null },
                { "Wind Farm", "The city's", null }, { "Strategic Reserve", "The city's", null }, { "Container Terminal", "The city's", null },
                { "Fabrication Shop", "Investors'", "Manufacturing" }, { "Mixed Farm", "Investors'", "Agriculture" },
                { "Truck Depot", "Investors'", "Freight" }, { "House", "Investors'", "Real Estate" }, { "Commercial Bank", "The bank's", null } };
        for (String[] k : known) {
            MapBuildings.Card card = MapBuildings.card(g, kind(g, k[0]));
            String said = MapBench.owner(card);
            check("a " + k[0] + ": " + k[1] + (k[2] == null ? "" : ", " + k[2]), k[1].equals(said) && (k[2] == null ? card.sector() == null : k[2].equals(card.sector().label())), "said " + said);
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
            // An investors' card leads with how its sector runs and what the sector kept (the sector page's figures); the city's and the bank's with what it does, its staff and its cost.
            boolean told = words.contains(t.getName()) && ham.citybuildersim.ui.BuildingLook.icon(t).equals(b.cardIcon()) && words.contains(MapBench.owner(c))
                    && (c.owner() == MapBuildings.Owner.SECTOR ? marketTold(g, c, words) : words.contains(MapBench.figure(c.does())) && words.contains(MapBench.money(c.cost()))
                    && (c.posts() == 0 ? !words.contains("Staff") : words.contains(MapBench.people(c.filled()) + " of " + MapBench.people(c.posts()))));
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
        check("...its icon, its name and its owner, and the city's: what it does, its staff and its cost; an investors': how its sector runs and what it kept, the model's getters', as the window formats them", wrongWords == 0, wrongWords + " not" + odd);
        check("...beside the building and inside the view", badly == 0, badly + " not" + odd);
        check("...and the building outlined", unmarked == 0, unmarked + " not");
    }

    /** What an investors' card leads with, from the plant's getters alone: the share the sector runs at (the grocers' handed over, the landlords' homes let), or null with nothing standing. */
    static String runsFigure(Sector s) {
        SectorFlow.Plant p = SectorFlow.plant(s);
        if (p.none()) return null;
        if (s instanceof ham.citybuildersim.sectors.Retail shops && shops.isSaleCounted()) return MapBench.pct(shops.getHouseholdShare());
        if (Double.isFinite(p.let())) return MapBench.pct(p.let());
        return Double.isFinite(p.rate()) ? MapBench.pct(p.rate()) : null;
    }

    /** An investors' card's figures: how its sector runs, and where a month's books are in what it kept and its account with what it owes, as the sector page says them; and no staff. */
    static boolean marketTold(Game g, MapBuildings.Card c, List<String> words) {
        String runs = runsFigure(c.sector());
        boolean ok = runs == null || words.contains(runs);
        if (!g.getSectorBooks().get(c.sector()).isEmpty()) ok &= words.contains(MapBench.sectorKept(g, c.sector())) && words.contains(MapBench.sectorAccount(g, c.sector()));
        return ok && !words.contains("Staff");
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
                && b.cardWords().contains("Investors'") && b.cardWords().stream().anyMatch(w -> w.endsWith(" · Manufacturing")) && !b.cardWords().contains("The city's"));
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
            int noise = 0, inBox = 0, outside = 0, undimmed = 0;
            double dim = MapBench.dimAlpha();
            int dark = Integer.parseInt(MapBench.dimColour().substring(1), 16);
            for (int i = 0; i < may.length; i++) {
                if (plain[1][i] != again[1][i]) noise++;
                if (may[i]) {
                    if (plain[1][i] != lit[1][i]) inBox++;
                    continue;
                }
                // Outside their outlines the lit canvas is the unlit one dimmed by the dial: each channel that far from the picture towards the dark fill.
                outside++;
                boolean dims = true;
                for (int shift = 0; shift <= 16 && dims; shift += 8) {
                    double expect = ((plain[1][i] >> shift) & 0xff) * (1 - dim) + ((dark >> shift) & 0xff) * dim;
                    dims = Math.abs(((lit[1][i] >> shift) & 0xff) - expect) <= DIM_SLACK;
                }
                if (!dims) undimmed++;
            }
            check("...the rest of the canvas is the unlit one dimmed by the dial (" + dim + "), and inside their outlines it differs (" + inBox + " pixels there)",
                    still && noise == 0 && inBox > 0 && outside > 0 && undimmed <= outside * OVER_THE_DIM && b.dimmed(),
                    "still " + still + ", noise " + noise + ", " + undimmed + " of " + outside + " not dimmed");
            b.putOut();
            b.frame.mapIdle(IDLE_MS);
            check("...and put out, it is the picture before, and nothing dims", java.util.Arrays.equals(plain[1], b.picture()[1]) && b.outlined().isEmpty() && b.lit() == null && !b.dimmed());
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
        check("the legend says what is lit: the set, its kinds and how many of each", legend.contains("Selection ·") && legend.contains(set.title()) && legend.contains(most.template().getName())
                && legend.contains(MapBench.people(most.standing())), legend.toString());
        long named = set.present().stream().filter(k -> legend.contains(k.template().getName())).count();
        check("...in at most " + MapBench.legendRows() + " kinds, the rest counted on a line", named == Math.min(set.present().size(), MapBench.legendRows())
                && (set.present().size() <= MapBench.legendRows() || legend.stream().anyMatch(w -> w.startsWith("and "))), named + " named of " + set.present().size());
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
        // The legend's door to the page it was lit from is the chip that ends in a "›".
        String way = b.legendWords().stream().filter(w -> w.endsWith(" ›")).findFirst().orElse("(no way back)");
        b.press(true, way);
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
        check("...on the map, lit with a way back", b.lit() != null && b.lit().key().equals(care.key()) && b.legendWords().stream().anyMatch(s -> s.endsWith(" ›")));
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

    /* ----- 14: nothing is placed on the map, and land is still bought from it (UX18) ----- */

    /** Every building on site, the city's and the market's: what an order adds to. */
    static long onSite(Game g) {
        BuildingManager bm = g.getBuildingManager();
        long n = 0;
        for (BuildingsTemplate t : List.copyOf(bm.getTemplates())) n += bm.underConstructionByName(t.getName());
        return n;
    }

    /** A plot of an offer's free ground, as the map's click picks it (LandMap.pick(), from the city's records alone); null where none is found. */
    static long[] offerPlot(Game g, LandParcel p) {
        LandMarket market = g.getLandManager().getMarket();
        long stepX = Math.max(1, (p.getX1() - p.getX0()) / 12), stepY = Math.max(1, (p.getY1() - p.getY0()) / 12);
        for (long y = p.getY0() + stepY / 2; y < p.getY1(); y += stepY) {
            for (long x = p.getX0() + stepX / 2; x < p.getX1(); x += stepX) {
                LandMap.Pick hit = LandMap.pick(g.getCityLand(), market, x, y, (byte) 0);
                if (hit.owner() == LandMap.OFFER && hit.offer() != null && hit.offer().getId() == p.getId()) return new long[] { x, y };
            }
        }
        return null;
    }

    static void buyingStays(Game g, MapBench b) throws Exception {
        out.println("--- 14. nothing is placed on the map: the card's one Build, the bare ground orders nothing, and a click on an offer opens its card ---");
        BuildingsTemplate school = kind(g, "Elementary School");
        b.pickOnBuild(school);
        List<String[]> presses = b.pagePresses();
        String[] said = b.orderWords(school, 1);
        BuildCard.VerdictKind verdict = BuildCard.verdict(g, school, 1).kind();
        String shown = presses.stream().map(p -> p[0] + (p[1] == null ? "" : " / " + p[1])).toList().toString();
        check("fixture: Build's page is in the panel with the school's card at its foot, its order not held", "panel".equals(b.frame.mode())
                && List.of(BuildCard.VerdictKind.MONTHS, BuildCard.VerdictKind.BILL).contains(verdict), b.frame.mode() + " " + verdict);
        check("THE CARD HAS ONE WAY TO ORDER: its Build says the order in the page's own words (\"" + said[0] + "\") and no plot to tell it from",
                said[1] == null && presses.stream().filter(p -> said[0].equals(p[0]) && p[1] == null).count() == 1, shown);
        check("...and no button on the page places on the map", presses.stream().noneMatch(p -> p[0] != null && p[0].startsWith("Plac")), shown);
        double past = b.pageRight();
        double[] bare = b.bareGround(past + 20);
        long before = onSite(g);
        double cash = g.getCash();
        if (bare != null) b.click(bare[0], bare[1]);
        check("A CLICK ON THE BARE GROUND BESIDE THE PAGE ORDERS NOTHING and opens no card, the page still up", bare != null && bare[0] > past && onSite(g) == before
                && g.getCash() == cash && b.opened() == null && "panel".equals(b.frame.mode()), before + " on site, now " + onSite(g) + " " + b.frame.mode() + (bare == null ? " no bare ground past " + past : " at x " + Math.round(bare[0]) + ", the page to " + Math.round(past)));

        // Buying from the map stays (LND1-B): opening the Land office turns buying tools on beside the panel, and clicking a pickable block toggles it into Your pick.
        int level = g.getLandManager().getMarket().getLevel();
        long[] plot = null;
        CityLand cityLand = g.getCityLand();
        LandGrid grid = cityLand.grid();
        long step = 1L << level;
        long bx0 = Math.max(0, Math.floorDiv(grid.minX(), step) - 1), bx1 = Math.min((World.SIDE >> level) - 1, Math.floorDiv(grid.maxX() - 1, step) + 1);
        long by0 = Math.max(0, Math.floorDiv(grid.minY(), step) - 1), by1 = Math.min((World.SIDE >> level) - 1, Math.floorDiv(grid.maxY() - 1, step) + 1);
        for (long by = by0; by <= by1 && plot == null; by++) {
            for (long bx = bx0; bx <= bx1 && plot == null; bx++) {
                long key = LandMap.blockKey(bx, by);
                if (!LandMap.pickable(cityLand, level, key, java.util.Set.of(), List.of())) continue;
                long[] r = LandMap.blockRect(level, key);
                for (long y = r[1]; y < r[3] && plot == null; y++) {
                    for (long x = r[0]; x < r[2] && plot == null; x++) {
                        if (!cityLand.ownsPlot(x, y)) plot = new long[] { x, y };
                    }
                }
            }
        }
        check("fixture: a pickable free square borders the city", plot != null);
        if (plot == null) return;
        check("fixture: opening the land office turns buying tools on beside the panel", b.landTools());
        b.lookAt(plot[0] + 0.5, plot[1] + 0.5, BUY_SCALE);
        b.frame.mapIdle(IDLE_MS);
        double[] at = b.screenOf(plot[0], plot[1]);
        check("fixture: the pickable plot is on the canvas", at != null);
        if (at == null) return;
        long expectedKey = LandMap.blockAt(level, plot[0], plot[1]);
        b.click(at[0], at[1]);
        // The panel may first say its fields are being read (MWT2): it draws itself again when they are in.
        for (long until = System.currentTimeMillis() + IDLE_MS; b.buyPresses().isEmpty() && System.currentTimeMillis() < until; ) Thread.sleep(40);
        List<String> pay = b.buyPresses();
        java.util.Set<Long> pickedNow = b.pickedBlocks();
        check("Finding 22: A CLICK ON A PICKABLE SQUARE ADDS THAT EXACT SQUARE TO YOUR PICK on the panel",
                b.buyShown() && !b.buyFor().isEmpty() && pickedNow.equals(java.util.Set.of(expectedKey)),
                "shown=" + b.buyShown() + " for=" + b.buyFor() + " blocks=" + pickedNow + " expected=" + expectedKey);
        check("...with its Buy button (or Buy ... on credit when short)", pay.stream().anyMatch(w -> w.startsWith("Buy for ")), pay.toString());

        // Finding 13: stationary pointer hover card refreshes after Esc clears the pick.
        List<String> hoverPicked = b.hoverAt(at[0], at[1]);
        check("fixture: hovering the picked square shows a hover card", !hoverPicked.isEmpty(), hoverPicked.toString());
        b.frame.key(javafx.scene.input.KeyCode.ESCAPE);
        b.frame.mapIdle(IDLE_MS);
        List<String> hoverAfterEsc = b.hoverCardLines();
        check("Finding 13: Esc refreshes the stationary pointer's hover card (no longer says Click to drop or Your pick)",
                !b.buyShown() && hoverAfterEsc.stream().noneMatch(l -> l.contains("Click to drop") || l.contains("Your pick:")),
                hoverAfterEsc.toString());

        // Finding 9: single 4-connected shape — clicking opposite city edge is refused; removing a bridge square is refused.
        long[] oppositePlot = null;
        long expBx = LandMap.blockX(expectedKey), expBy = LandMap.blockY(expectedKey);
        for (long by = by1; by >= by0 && oppositePlot == null; by--) {
            for (long bx = bx1; bx >= bx0 && oppositePlot == null; bx--) {
                if (Math.abs(bx - expBx) + Math.abs(by - expBy) < 3) continue;
                long k = LandMap.blockKey(bx, by);
                if (!LandMap.pickable(cityLand, level, k, java.util.Set.of(), List.of())) continue;
                long[] r = LandMap.blockRect(level, k);
                for (long y = r[1]; y < r[3] && oppositePlot == null; y++) {
                    for (long x = r[0]; x < r[2] && oppositePlot == null; x++) {
                        if (!cityLand.ownsPlot(x, y)) oppositePlot = new long[] { x, y };
                    }
                }
            }
        }
        b.click(at[0], at[1]);
        for (long until = System.currentTimeMillis() + IDLE_MS; b.buyFor().isEmpty() && System.currentTimeMillis() < until; ) Thread.sleep(40);
        if (oppositePlot != null) {
            boolean tookOpp = b.clickPlotDirect(oppositePlot[0], oppositePlot[1]);
            check("Finding 9: clicking a square on the opposite edge of the city is refused (one connected shape)",
                    !tookOpp && b.pickedBlocks().equals(java.util.Set.of(expectedKey)),
                    "tookOpp=" + tookOpp + " blocks=" + b.pickedBlocks());
        }
        // Build 3-in-a-row connected squares touching the city and try dropping the middle bridge square.
        long[] bridgeChain = null; // {aX, aY, bX, bY, cX, cY} in block coords
        for (long by = by0; by <= by1 && bridgeChain == null; by++) {
            for (long bx = bx0; bx <= bx1 - 2 && bridgeChain == null; bx++) {
                long ka = LandMap.blockKey(bx, by), kb = LandMap.blockKey(bx + 1, by), kc = LandMap.blockKey(bx + 2, by);
                if (LandMap.pickable(cityLand, level, ka, java.util.Set.of(), List.of())
                        && LandMap.pickable(cityLand, level, kb, java.util.Set.of(), List.of())
                        && LandMap.pickable(cityLand, level, kc, java.util.Set.of(), List.of())) {
                    bridgeChain = new long[] { bx, by, bx + 1, by, bx + 2, by };
                }
            }
        }
        if (bridgeChain != null) {
            b.frame.key(javafx.scene.input.KeyCode.ESCAPE);
            long[] ra = LandMap.blockRect(level, LandMap.blockKey(bridgeChain[0], bridgeChain[1]));
            long[] rb = LandMap.blockRect(level, LandMap.blockKey(bridgeChain[2], bridgeChain[3]));
            long[] rc = LandMap.blockRect(level, LandMap.blockKey(bridgeChain[4], bridgeChain[5]));
            long[] pa = firstUnownedIn(cityLand, ra), pb = firstUnownedIn(cityLand, rb), pc = firstUnownedIn(cityLand, rc);
            if (pa != null && pb != null && pc != null) {
                b.clickPlotDirect(pa[0], pa[1]);
                b.clickPlotDirect(pb[0], pb[1]);
                b.clickPlotDirect(pc[0], pc[1]);
                int beforeDrop = b.pickedBlocks().size();
                b.clickPlotDirect(pb[0], pb[1]);
                check("Finding 9: removing a middle bridge square that would split the pick is refused",
                        beforeDrop == 3 && b.pickedBlocks().size() == 3,
                        "before=" + beforeDrop + " after=" + b.pickedBlocks().size());
            }
        }
        b.frame.key(javafx.scene.input.KeyCode.ESCAPE);

        // Finding 19 & 4: legend removes "On offer"; picked multi-square standing offer hover reports exact squares (never "0 blocks") and warns of split repricing.
        List<String> planeLegend = MapBench.mapLegendWords(GlobeFrame.PLANE);
        List<String> groundLegend = MapBench.mapLegendWords(GlobeFrame.GROUND);
        check("Finding 19: MapView legend no longer says On offer",
                !planeLegend.contains(LandMap.OFFER_WORDS) && !groundLegend.contains(LandMap.OFFER_WORDS),
                "plane=" + planeLegend.contains(LandMap.OFFER_WORDS) + " ground=" + groundLegend.contains(LandMap.OFFER_WORDS));
        LandParcel multiOffer = null;
        java.util.Set<Long> multiBlocks = null;
        for (LandParcel o : g.getLandManager().getMarket().getListing()) {
            java.util.Set<Long> bs = ham.citybuildersim.ui.LandQuickPicks.parcelBlocks(cityLand, o, level);
            if (bs.size() >= 2) { multiOffer = o; multiBlocks = bs; break; }
        }
        if (multiOffer != null) {
            // Finding 4: pick all blocks of multiOffer except the last, then hover that final completing square -> quotes frozen listed lot price!
            java.util.List<Long> mList = new java.util.ArrayList<>(multiBlocks);
            long lastBlk = mList.get(mList.size() - 1);
            boolean builtPrefix = true;
            for (int i = 0; i < mList.size() - 1; i++) {
                long[] p = firstUnownedIn(cityLand, LandMap.blockRect(level, mList.get(i)));
                if (p == null || !b.clickPlotDirect(p[0], p[1])) { builtPrefix = false; break; }
            }
            if (builtPrefix) {
                long[] lastPlot = firstUnownedIn(cityLand, LandMap.blockRect(level, lastBlk));
                if (lastPlot != null) {
                    b.lookAt(lastPlot[0] + 0.5, lastPlot[1] + 0.5, BUY_SCALE);
                    b.frame.mapIdle(IDLE_MS);
                    double[] lAt = b.screenOf(lastPlot[0], lastPlot[1]);
                    if (lAt != null) {
                        List<String> compHover = b.hoverAt(lAt[0], lAt[1]);
                        String cj = String.join(" | ", compHover);
                        check("Finding 4: hovering the final square completing a multi-square standing offer quotes the listed lot price",
                                cj.contains("Completes listed lot (" + multiBlocks.size() + " squares)"), cj);
                    }
                }
            }
            b.frame.key(javafx.scene.input.KeyCode.ESCAPE);

            b.pickOffer(multiOffer.getId());
            // Pick a droppable square of the multi-square offer (outer square whose removal keeps the rest attached to the city).
            long droppableBlk = -1;
            for (long k : multiBlocks) {
                java.util.Set<Long> rem = new java.util.LinkedHashSet<>(multiBlocks);
                rem.remove(k);
                boolean staysAttached = ham.citybuildersim.ui.LandQuickPicks.isSingleConnected(rem)
                        && rem.stream().anyMatch(r -> GridOffers.onFrontier(cityLand.grid(), level, LandMap.blockX(r), LandMap.blockY(r)));
                if (staysAttached) { droppableBlk = k; break; }
            }
            if (droppableBlk < 0) droppableBlk = multiBlocks.iterator().next();
            long[] firstPlot = firstUnownedIn(cityLand, LandMap.blockRect(level, droppableBlk));
            if (firstPlot != null) {
                b.lookAt(firstPlot[0] + 0.5, firstPlot[1] + 0.5, BUY_SCALE);
                b.frame.mapIdle(IDLE_MS);
                double[] mAt = b.screenOf(firstPlot[0], firstPlot[1]);
                if (mAt != null) {
                    List<String> pickedOfferHover = b.hoverAt(mAt[0], mAt[1]);
                    String joined = String.join(" | ", pickedOfferHover);
                    check("Finding 19: hovering a picked multi-square standing offer reports " + multiBlocks.size() + " squares and never 0 blocks",
                            joined.contains(multiBlocks.size() + " squares") && !joined.contains("0 blocks"), joined);
                    check("Finding 4: hovering a picked multi-square standing offer warns that dropping reprices the rest",
                            joined.toLowerCase(java.util.Locale.ROOT).contains("reprice"), joined);
                }
            }
            b.frame.key(javafx.scene.input.KeyCode.ESCAPE);
        }

        // Click + click again drop round-trip on the original square.
        b.lookAt(plot[0] + 0.5, plot[1] + 0.5, BUY_SCALE);
        b.frame.mapIdle(IDLE_MS);
        at = b.screenOf(plot[0], plot[1]);
        b.click(at[0], at[1]);
        b.click(at[0], at[1]);
        check("...and a second click on the same square drops it again", !b.buyShown() && b.buyFor().isEmpty(), b.buyShown() + " " + b.buyFor());
        b.leaveLandTools();
    }

    private static long[] firstUnownedIn(CityLand land, long[] r) {
        for (long y = r[1]; y < r[3]; y++) {
            for (long x = r[0]; x < r[2]; x++) {
                if (!land.ownsPlot(x, y)) return new long[] { x, y };
            }
        }
        return null;
    }

    /* ----- 18 to 21: a row under the pointer, the traffic lens and The chain's call-outs (UXM1) ----- */


    static void listRows(Game g, MapBench b) throws Exception {
        out.println("--- 18. the list's row under the pointer lights its sector's plants on the map beside the panel, red where it is losing ---");
        b.frame.open("ground", null, null);
        b.openSectorsTop("The list");
        MapBuildings.Lit page = b.lit();
        List<SectorsView.Row> shown = SectorsView.rows(g).stream().filter(r -> r.standing() > 0 || r.onSite() > 0).toList();
        SectorsView.Row losing = shown.stream().filter(r -> SectorsView.LOSING.equals(r.news()) && MapBuildings.works(g, r.sector()) != null).findFirst().orElse(null);
        SectorsView.Row keeping = shown.stream().filter(r -> !SectorsView.LOSING.equals(r.news()) && MapBuildings.works(g, r.sector()) != null).findFirst().orElse(null);
        check("fixture: the list in the panel, lighting nothing of its own, with a losing sector and one that is not", "panel".equals(b.frame.mode()) && page == null
                && losing != null && keeping != null, b.frame.mode() + " " + page + " " + (losing == null ? "none losing" : losing.sector().key()) + " " + (keeping == null ? "none keeping" : keeping.sector().key()));
        if (losing == null || keeping == null) return;

        MapBench.Row over = rowOf(b, "sectors.row." + keeping.sector().key(), keeping.sector().label());
        boolean hovered = over != null && b.pointAt(over);
        MapBuildings.Lit lit = b.lit();
        check("the row under the pointer (" + keeping.sector().label() + ") lights its works, MapBuildings.works(), in their owners' colours", hovered
                && MapBuildings.works(g, keeping.sector()).equals(lit), hovered + " " + (lit == null ? "none" : lit.key() + " " + lit.tone()));
        check("...the legend beside the panel, and no loss said", b.legendBox() != null && b.legendBox()[0] >= MapBench.panelWidth()
                && b.legendWords().stream().noneMatch(w -> w.startsWith("losing ")), String.valueOf(b.legendWords()));
        boolean idle = b.frame.mapIdle(IDLE_MS);
        long f0 = b.frame.mapFrames();
        for (int i = 1; i <= 6; i++) b.pointer(over.x() + 3 * i, over.y());
        long f1 = b.frame.mapFrames();
        check("...and the pointer moving on the row draws the map no frame (" + f0 + ", then " + f1 + ")", idle && f1 == f0 && keeping.sector().label().equals(b.lit() == null ? null : b.lit().title()));

        MapBench.Row red = rowOf(b, "sectors.row." + losing.sector().key(), losing.sector().label());
        hovered = red != null && b.pointAt(red);
        lit = b.lit();
        check("straight onto a losing sector's row (" + losing.sector().label() + "): its works lit red", hovered && MapBuildings.works(g, losing.sector()).toned(MapBench.bad()).equals(lit),
                hovered + " " + (lit == null ? "none" : lit.key() + " " + lit.tone()));
        check("...the legend says what it loses a month, SectorsView's (" + MapBench.losingWords(losing.kept()) + ")", b.legendWords().contains(MapBench.losingWords(losing.kept()))
                && b.underWords().equals(List.of(MapBench.losingWords(losing.kept()))), String.valueOf(b.legendWords()));

        b.pointerOnMap();
        check("the pointer onto the map: the list's own again, nothing lit, nothing said of a loss", b.lit() == null && b.legendBox() == null && b.underWords().isEmpty(),
                b.lit() == null ? "" : b.lit().key());

        b.frame.pathButton("Wide");
        MapBench.Row wide = rowOf(b, "sectors.row." + keeping.sector().key(), keeping.sector().label());
        hovered = wide != null && b.pointAt(wide);
        check("laid wide, the row under the pointer lights nothing under the page", "wide".equals(b.frame.mode()) && hovered && b.lit() == null, b.frame.mode() + " " + hovered);
        b.pointer(2, 2);
        b.frame.key(KeyCode.ESCAPE);
        b.frame.open("ground", null, null);
    }

    /** A row on show with this id and these words, scrolled into the page's view; null where there is none. */
    static MapBench.Row rowOf(MapBench b, String id, String word) throws Exception {
        try {
            b.reveal(id, word);
        } catch (IllegalArgumentException none) {
            return null;
        }
        return b.rows(id).stream().filter(r -> r.id().equals(id) && r.words().contains(word)).findFirst().orElse(null);
    }

    static void monthRows(Game g, MapBench b) throws Exception {
        out.println("--- 19. a sector's The month lights its works beside the panel, and the building row under the pointer its own kind alone ---");
        Sector works = g.getSectors().byKey(Sectors.MANUFACTURING);
        b.frame.open("ground", null, null);
        b.openBooks(works);
        // As on main (section 7's books in the panel): The month is the books' first page, and its works are lit beside it.
        check("The month in the panel lights the sector's works beside it", "panel".equals(b.frame.mode()) && MapBuildings.works(g, works).equals(b.lit()),
                b.frame.mode() + " " + (b.lit() == null ? "none" : b.lit().key()));
        List<BuildingsTemplate> kinds = MapBuildings.works(g, works).kinds().stream().map(MapBuildings.Kind::template)
                .filter(t -> g.getBuildingManager().getQuantity(t.getId()) > 0).toList();
        MapBench.Row first = kinds.isEmpty() ? null : rowOf(b, "sector.building", kinds.get(0).getName());
        // (each row found just before the pointer goes to it: revealing one scrolls the page under the other)
        check("fixture: ITS BUILDINGS has two rows of kinds that stand", kinds.size() >= 2 && first != null, kinds.stream().map(BuildingsTemplate::getName).toList().toString());
        if (kinds.size() < 2 || first == null) return;
        boolean hovered = b.pointAt(first);
        check("the row under the pointer (" + kinds.get(0).getName() + ") lights its kind alone, MapBuildings.kind()", hovered && MapBuildings.kind(g, kinds.get(0)).equals(b.lit()),
                hovered + " " + (b.lit() == null ? "none" : b.lit().key()));
        MapBench.Row second = rowOf(b, "sector.building", kinds.get(1).getName());
        hovered = second != null && b.pointAt(second);
        check("...the next row's its own (" + kinds.get(1).getName() + ")", hovered && MapBuildings.kind(g, kinds.get(1)).equals(b.lit()), hovered + " " + (b.lit() == null ? "none" : b.lit().key()));
        b.pointerOnMap();
        check("...and the pointer onto the map lights the works again", MapBuildings.works(g, works).equals(b.lit()), b.lit() == null ? "none" : b.lit().key());
        b.frame.close();
        b.frame.open("ground", null, null);
    }

    static void trafficLens(Game g, MapBench b) throws Exception {
        out.println("--- 20. the traffic lens tints every street by the streets' one flow, its key the model's words: from the console and from Roads ---");
        b.frame.open("ground", null, null);
        b.drawn();
        check("fixture: the lens is off, and no street is tinted", !b.trafficOn() && b.streetsTinted() == 0 && b.trafficKey().isEmpty() && b.trafficKeyBox() == null);
        int[][] plain = b.picture();

        b.consoleLens("Traffic");
        b.drawn();
        check("the console's Traffic puts it on, on the ground", b.trafficOn() && "ground".equals(b.frame.mode()), b.frame.mode());
        check("...the districts in view tinted, in the colour of the model's word for the flow (" + MapBench.trafficToneOf(g) + ")", b.streetsTinted() > 0
                && MapBench.trafficToneOf(g).equals(b.streetsTone()), b.streetsTinted() + " " + b.streetsTone());
        check("...its key the model's: the flow and its word, the grain, the thresholds", b.trafficKey().equals(MapBench.trafficKeyOf(g)) && b.trafficKey().contains(MapBench.keyGrain()),
                String.valueOf(b.trafficKey()));
        check("...inside the map's free part, over the console", within(b.trafficKeyBox(), b.freeMap()), java.util.Arrays.toString(b.trafficKeyBox()) + " in " + java.util.Arrays.toString(b.freeMap()));
        check("...and the canvas is not the one without it", !java.util.Arrays.equals(plain[1], b.picture()[1]));

        b.consoleLens("Traffic");
        b.drawn();
        check("Traffic again puts it out: no street tinted, no key, the picture the one before", !b.trafficOn() && b.streetsTinted() == 0 && b.trafficKeyBox() == null
                && java.util.Arrays.equals(plain[1], b.picture()[1]));

        b.openInfrastructure("Roads");
        boolean on = b.roadsTraffic();
        b.drawn();
        check("Roads' \"Traffic on the map\" puts it on beside the panel, and says so", "panel".equals(b.frame.mode()) && on && b.trafficOn() && b.streetsTinted() > 0,
                b.frame.mode() + " " + on + " " + b.streetsTinted());
        check("...its key clear of the panel", b.trafficKeyBox() != null && b.trafficKeyBox()[0] >= MapBench.panelWidth() && within(b.trafficKeyBox(), b.freeMap()),
                java.util.Arrays.toString(b.trafficKeyBox()));
        quiet(() -> { b.frame.month(); return null; });
        b.drawn();
        check("...a month keeps it, its colour and key the new month's getters", b.trafficOn() && MapBench.trafficToneOf(g).equals(b.streetsTone())
                && b.trafficKey().equals(MapBench.trafficKeyOf(g)), String.valueOf(b.trafficKey()));
        on = b.roadsTraffic();
        b.drawn();
        check("...pressed again, out, and it says so", !on && !b.trafficOn() && b.streetsTinted() == 0);
        b.roadsTraffic();
        b.consoleLens("None");
        b.drawn();
        check("the console's None puts it out too, and Roads says so", !b.trafficOn() && !b.roadsTrafficShowsOn() && b.streetsTinted() == 0);

        b.roadsTraffic();
        b.frame.close();
        double[] view = b.view();
        b.lookAt(view[0], view[1], 0.5);
        b.drawn();
        check("far out, the districts' streets still tinted (level " + b.level() + ")", b.trafficOn() && b.streetsTinted() > 0, String.valueOf(b.streetsTinted()));
        int[][] far = b.stillPicture();
        double[] farKey = b.trafficKeyBox();
        String farTone = b.streetsTone();
        b.traffic(false);
        b.drawn();
        int[][] bare = b.stillPicture();
        int seen = far == null || bare == null || farTone == null ? -1 : MapBench.toned(far, bare, farTone, farKey);
        check("...and seen: " + seen + " pixels laid in its tone, a third of the way or more, against the same view without it, its key left out", seen > 0);
        // Where a district's plan is let go (a map keeps CityMap.PLANS_KEPT, fewer than the far view's pictures) the lens reads its far
        // picture: a district's picture of a paved band across and one down, and a highway's band, has the paved blocks tinted and no other.
        byte[] plots = new byte[World.DISTRICT * World.DISTRICT];
        for (int i = 0; i < DistrictPicture.PLOTS_A_PIXEL; i++) for (int k = 0; k < World.DISTRICT; k++) plots[(HIGHWAY_AT + i) * World.DISTRICT + k] = DistrictPicture.HIGHWAY;
        for (int i = 0; i < DistrictPicture.PLOTS_A_PIXEL; i++) for (int k = 0; k < World.DISTRICT; k++) {
            plots[(PAVED_AT + i) * World.DISTRICT + k] = DistrictPicture.PAVED;
            plots[k * World.DISTRICT + PAVED_AT / 2 + i] = DistrictPicture.PAVED;      // across the highway's band too: paved there
        }
        DistrictPicture pic = DistrictPicture.of(plots, 1, 1, 0, 0);
        int coarse = 4 * DistrictPicture.PLOTS_A_PIXEL, across = DistrictPicture.SIDE, down = DistrictPicture.SIDE / 4;
        int fine = MapBench.pictureStreets(pic, DistrictPicture.PLOTS_A_PIXEL), wide = MapBench.pictureStreets(pic, coarse);
        check("far out, a district whose plan is let go is tinted from its far picture: its paved blocks, " + fine + " at 8 plots a pixel and "
                + wide + " at 32, and not its highway's", fine == 2 * across - 1 && wide == 2 * down - 1, (2 * across - 1) + " and " + (2 * down - 1) + " wanted");
        b.traffic(true);
        b.drawn();
        b.lookAt(view[0], view[1], view[2]);
        b.frame.anotherCity();
        b.drawn();
        check("another city puts it out", !b.trafficOn() && b.streetsTinted() == 0 && b.trafficKeyBox() == null);
        b.frame.open("ground", null, null);
    }

    static void callouts(Game g, MapBench b) throws Exception {
        out.println("--- 21. The chain beside the map has its call-outs at the town's edge: what comes in and what goes out, ChainView's ---");
        b.frame.open("ground", null, null);
        b.openSectorsTop("The chain");
        b.drawn();
        double[] camera = b.chainCamera();
        check("Picture first opened from ground is Wide, at fit and without map call-outs",
                "wide".equals(b.frame.mode()) && java.util.Arrays.equals(camera, new double[] {1, 0, 0})
                        && b.calloutIn().isEmpty() && b.calloutOut().isEmpty() && b.calloutInBox() == null && b.calloutOutBox() == null,
                b.frame.mode() + " " + java.util.Arrays.toString(camera));
        check("the Picture's path names Sectors, The chain and The picture",
                b.frame.crumbs().equals(List.of("Sectors", "The chain", "The picture")), b.frame.crumbs().toString());

        b.zoomChain();
        camera = b.chainCamera();
        check("fixture: the visible Picture's own camera is zoomed and panned before leaving for ground",
                camera[0] > 1 && camera[1] > 0 && camera[2] > 0, java.util.Arrays.toString(camera));
        b.frame.close();
        b.openSectorsTop("The chain");
        b.drawn();
        camera = b.chainCamera();
        check("Picture reopened from ground resets that camera to fit in Wide, with no map call-outs",
                "wide".equals(b.frame.mode()) && java.util.Arrays.equals(camera, new double[] {1, 0, 0})
                        && b.calloutIn().isEmpty() && b.calloutOut().isEmpty() && b.calloutInBox() == null && b.calloutOutBox() == null,
                b.frame.mode() + " " + java.util.Arrays.toString(camera));

        b.frame.pathButton(null);
        b.drawn();
        check("Back from Picture reaches the actual Sectors list, with no chain call-outs",
                b.frame.crumbs().equals(List.of("Sectors"))
                        && b.calloutIn().isEmpty() && b.calloutOut().isEmpty() && b.calloutInBox() == null && b.calloutOutBox() == null,
                b.frame.crumbs().toString());
        b.openSectorsTop("The chain");
        b.frame.crumb("Sectors");
        b.drawn();
        check("the Sectors crumb from Picture reaches the actual list, with no chain call-outs",
                b.frame.crumbs().equals(List.of("Sectors"))
                        && b.calloutIn().isEmpty() && b.calloutOut().isEmpty() && b.calloutInBox() == null && b.calloutOutBox() == null,
                b.frame.crumbs().toString());

        b.openSectorsTop("The chain");
        b.frame.pathButton("Back to the panel");
        b.drawn();
        List<List<String>> said = MapBench.calloutsOf(g);
        check("fixture: The chain in the panel, the town on the map", "panel".equals(b.frame.mode()) && b.townBox() != null, b.frame.mode());
        check("what comes in: all the businesses buy abroad, and where the chain breaks, ChainView's", b.calloutIn().equals(said.get(0)), b.calloutIn() + " against " + said.get(0));
        check("what goes out: all they sell abroad, by the sectors that sell most, ChainView's", b.calloutOut().equals(said.get(1)), b.calloutOut() + " against " + said.get(1));
        double[] free = b.freeMap(), in = b.calloutInBox(), outs = b.calloutOutBox();
        check("...both inside the map's free part, clear of the panel and the console, and of each other", within(in, free) && within(outs, free) && !meet(in, outs),
                java.util.Arrays.toString(in) + " " + java.util.Arrays.toString(outs) + " in " + java.util.Arrays.toString(free));
        quiet(() -> { b.frame.month(); return null; });
        b.drawn();
        said = MapBench.calloutsOf(g);
        check("a month: the new month's", b.calloutIn().equals(said.get(0)) && b.calloutOut().equals(said.get(1)));
        b.zoomChain();
        camera = b.chainCamera();
        check("fixture: the visible Picture's own camera is zoomed and panned before leaving for The list",
                camera[0] > 1 && camera[1] > 0 && camera[2] > 0, java.util.Arrays.toString(camera));
        b.openSectorsTop("The list");
        b.drawn();
        check("the list beside the map has none", b.calloutIn().isEmpty() && b.calloutInBox() == null && b.calloutOutBox() == null);
        b.openSectorsTop("The chain");
        b.drawn();
        camera = b.chainCamera();
        check("Picture reopened from The list resets that camera to fit in Wide, with no map call-outs",
                "wide".equals(b.frame.mode()) && java.util.Arrays.equals(camera, new double[] {1, 0, 0})
                        && b.calloutIn().isEmpty() && b.calloutOut().isEmpty() && b.calloutInBox() == null && b.calloutOutBox() == null,
                b.frame.mode() + " " + java.util.Arrays.toString(camera));
        check("The chain laid wide has none on the map under it", "wide".equals(b.frame.mode()) && b.calloutInBox() == null);
        b.frame.key(KeyCode.ESCAPE);
        b.drawn();
        check("...folded back, they are there again", "panel".equals(b.frame.mode()) && b.calloutInBox() != null);
        b.frame.close();
        b.drawn();
        check("the page put away, none", b.calloutInBox() == null && b.calloutOutBox() == null);

        b.openSectorsTop("The chain");
        List<MapBench.ChainTarget> hits = b.chainTargets();
        check("fixture: real small sector box, works and held-tank hit targets are all present",
                hits.stream().map(MapBench.ChainTarget::kind).collect(java.util.stream.Collectors.toSet()).equals(Set.of("box", "works", "tank")), hits.toString());
        for (MapBench.ChainTarget hit : hits) {
            b.openSectorsTop("The chain");
            boolean stayed = b.chainGesture(hit, "double");
            check(hit.kind() + ": actual click1 then click2 stays on Picture and focuses, with no delayed door",
                    stayed && b.chainPictureOpen() && b.chainCamera()[0] > 1, java.util.Arrays.toString(b.chainPictureOpen() ? b.chainCamera() : new double[0]));
            b.openSectorsTop("The chain");
            stayed = b.chainGesture(hit, "single");
            check(hit.kind() + ": isolated click1 opens that sector's The month after the platform window", stayed && b.chainMonthOpen(hit));
            b.openSectorsTop("The chain");
            stayed = b.chainGesture(hit, "redraw");
            check(hit.kind() + ": the same view's redraw preserves a valid pending single click", stayed && b.chainMonthOpen(hit));
            for (String action : List.of("press", "drag", "triple", "fold", "leave", "city")) {
                b.openSectorsTop("The chain");
                stayed = b.chainGesture(hit, action);
                boolean expected = "leave".equals(action) ? "ground".equals(b.frame.mode()) : b.chainPictureOpen();
                check(hit.kind() + ": " + action + " invalidates the pending door", stayed && expected && !b.chainMonthOpen(hit), b.frame.crumbs().toString());
            }
        }
        b.frame.open("ground", null, null);
        b.drawn();
    }

    /** Whether a box {x, y, w, h} lies inside {left, top, right, bottom}. */
    static boolean within(double[] box, double[] room) {
        return box != null && box[0] >= room[0] && box[1] >= room[1] && box[0] + box[2] <= room[2] && box[1] + box[3] <= room[3];
    }

    /** Whether two boxes {x, y, w, h} overlap. */
    static boolean meet(double[] a, double[] c) {
        return a[0] < c[0] + c[2] && c[0] < a[0] + a[2] && a[1] < c[1] + c[3] && c[1] < a[1] + a[3];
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

    /* ----- 22: the card's ways on and the lit card (UX23) ----- */

    static void waysOn(Game g, MapBench b) throws Exception {
        out.println("--- 22. the card's ways on, the lit card's rows and boxes, and the dim ---");
        BuildingManager bm = g.getBuildingManager();
        b.frame.open("ground", null, null);

        // The city's own card: its page, Light it, Pull down, and the need it serves.
        BuildingsTemplate station = kind(g, "Police Station");
        MapBuildings.Card sc = MapBuildings.card(g, station);
        check("fixture: a police station's card is open, the city's, with some to pull down", openOn(g, b, "Police Station") && sc.citys() && g.demolishable(station) > 0);
        String door = b.doorOf(station);
        List<String> words = b.cardWords();
        check("the city's own card has its Pull down, Light it and its page (" + door + ")", words.contains("Pull down") && words.contains("Light it") && words.contains(door + " ›"), words.toString());
        check("...under its name where it belongs, the page's words (" + door.replace(" › ", " · ") + ")", words.contains(door.replace(" › ", " · ")), words.toString());
        String[] need = MapBench.needServed(g, station);
        check("...the need it serves, as the sidebar's circle says it" + (need == null ? " (none)" : " (" + need[0] + " " + need[1] + ")"),
                need == null ? words.stream().noneMatch(w -> w.endsWith(", the need")) : words.contains(need[0]) && words.contains(need[1]), words.toString());
        check("...its staff with the posts empty: " + MapBench.people(sc.empty()), sc.posts() == 0 || words.contains(MapBench.people(sc.empty()) + (Math.round(sc.empty()) == 1 ? " post" : " posts") + " empty"), words.toString());
        List<String> cutCity = b.cutWords(false);
        check("...and every word on the city's card is whole, none cut short", cutCity.isEmpty(), cutCity.toString());

        long had = bm.getQuantity(station.getId()), standing = g.standingToDemolish(station), may = g.demolishable(station);
        b.press(false, "Pull down");
        String[] pick = b.pullDownPick();
        check("Pull down lands on Construction's Pull down with the kind picked, and the card is put away", b.opened() == null && MapBench.constructionScreen().equals(b.frame.screen())
                && MapBench.pullDownLevel().equals(pick[0]) && station.getName().equals(pick[1]), b.frame.screen() + " " + java.util.Arrays.toString(pick));
        check("...and nothing is pulled down by it: as many stand, as many may go", bm.getQuantity(station.getId()) == had && g.standingToDemolish(station) == standing && g.demolishable(station) == may);
        b.frame.open("ground", null, null);

        // No Pull down on an investors' card or the bank's, and none where none may go.
        BuildingsTemplate shop = kind(g, "Fabrication Shop");
        Sector manuf = g.getSectors().byKey(Sectors.MANUFACTURING);
        check("fixture: a works' card is open, the investors', its sector's books in", openOn(g, b, "Fabrication Shop") && MapBuildings.card(g, shop).sector() == manuf && !g.getSectorBooks().get(manuf).isEmpty());
        words = b.cardWords();
        long stands = bm.getQuantity(shop.getId());
        check("an investors' card has no Pull down; its sector's page, its statement and Light all " + MapBench.people(stands),
                !words.contains("Pull down") && words.contains(manuf.label() + " ›") && words.contains("Its statement ›") && words.contains("Light all " + MapBench.people(stands)), words.toString());
        check("...under its name how many there are and whose: " + (stands == 1 ? "the only one" : "one of " + MapBench.people(stands)) + " · " + manuf.label(),
                words.contains((stands == 1 ? "the only one" : "one of " + MapBench.people(stands)) + " · " + manuf.label()) && words.contains("Investors'"), words.toString());
        SectorFlow.Plant plant = SectorFlow.plant(manuf);
        int low = plant.lowest();
        boolean binds = low >= 0 && plant.ratios()[low] < SectorsView.GATE_SAID && Double.isFinite(plant.rate()) && Double.isFinite(plant.let()) == false;
        check("...how its sector runs, the plant's own: " + runsFigure(manuf) + (binds ? ", cut most by the gate at " + MapBench.pct(plant.ratios()[low]) : ""),
                runsFigure(manuf) != null && words.contains(runsFigure(manuf)) && words.contains("the sector runs at")
                        && (binds ? words.stream().anyMatch(w -> w.startsWith("cut most by") && w.endsWith("(" + MapBench.pct(plant.ratios()[low]) + ")")) : words.stream().noneMatch(w -> w.startsWith("cut most by"))), words.toString());
        check("...what the sector kept after tax, its account and what it owes, the sector page's own (" + MapBench.sectorKept(g, manuf) + ", " + MapBench.sectorAccount(g, manuf) + ")",
                words.contains("Kept, after tax") && words.contains(MapBench.sectorKept(g, manuf)) && words.contains(MapBench.sectorAccount(g, manuf)), words.toString());
        List<String> cutTheirs = b.cutWords(false);
        check("...and every word on the investors' card is whole, none cut short", cutTheirs.isEmpty(), cutTheirs.toString());
        boolean buyOut = g.isBuyOutable(shop);
        check("...its foot says what the model says: bought out first where a buy-out can, never \"cannot\" there", buyOut && !g.isCitysToDemolish(shop)
                && words.stream().anyMatch(w -> w.startsWith("Investors own it: it is bought out first")) && words.stream().noneMatch(w -> w.contains("cannot")), words.toString());
        b.press(false, "Its statement");
        String[] books = b.booksOpen();
        check("its statement door opens the sector's books in the Statement view, at the income statement, and the card is put away", b.opened() == null && manuf.key().equals(books[0]) && "true".equals(books[1])
                && "Income".equals(books[2]) && "The books".equals(books[3]), java.util.Arrays.toString(books));
        b.frame.open("ground", null, null);
        check("fixture: the bank's card is open", openOn(g, b, "Commercial Bank"));
        words = b.cardWords();
        check("the bank's card has the bank's chip and its door, and no Pull down", words.contains("The bank's") && words.contains("The bank ›") && !words.contains("Pull down"), words.toString());
        b.frame.key(KeyCode.ESCAPE);
        BuildingsTemplate fixed = null;
        for (BuildingsTemplate t : bm.getTemplates()) {
            if (fixed == null && MapBuildings.onMap(t) && bm.getQuantity(t.getId()) > 0 && MapBuildings.card(g, t).citys() && g.demolishable(t) == 0 && !t.isBridge()) fixed = t;
        }
        if (fixed == null) {
            out.println("      skipped: no kind of the city's stands with none to pull down");
        } else {
            check("fixture: a card of the city's with none to pull down is open (" + fixed.getName() + ")", openOn(g, b, fixed.getName()));
            check("...it has no Pull down", !b.cardWords().contains("Pull down"), b.cardWords().toString());
            b.frame.key(KeyCode.ESCAPE);
        }

        // Light it, and Light all N: the kind, every one of it.
        check("fixture: a police station's card is open again", openOn(g, b, "Police Station"));
        b.press(false, "Light it");
        check("Light it lights the kind, and its standing is the model's", b.lit() != null && b.lit().key().equals(MapBuildings.kind(g, station).key()) && b.lit().kinds().size() == 1
                && b.lit().standing() == bm.getQuantity(station.getId()), String.valueOf(b.lit()));
        b.putOut();
        b.frame.key(KeyCode.ESCAPE);
        check("fixture: a works' card is open again", openOn(g, b, "Fabrication Shop"));
        b.press(false, "Light all");
        check("Light all " + MapBench.people(stands) + " lights the kind, all of it", b.lit() != null && b.lit().key().equals(MapBuildings.kind(g, shop).key()) && b.lit().standing() == stands, String.valueOf(b.lit()));
        b.putOut();
        b.frame.key(KeyCode.ESCAPE);

        // The lit card: counts and shares, the sites, the boxes, and the dim.
        quiet(() -> ham.citybuildersim.ui.FollowBench.fx(() -> { bm.addStack(shop, 2, false); return null; }));
        MapBuildings.Lit set = MapBuildings.works(g, manuf);
        check("fixture: sites of the works are building, and two or more kinds of it stand", set.onSite() >= 2 && set.present().stream().filter(k -> k.standing() > 0).count() >= 2, "on site " + set.onSite());
        b.frame.open("ground", null, null);
        b.light(set);
        b.frame.mapIdle(IDLE_MS);
        List<String> legend = b.legendWords();
        List<MapBuildings.Kind> rows = set.present();
        check("the lit card's head says what is lit and how many stand, the rest dimming: Selection · " + set.title() + ", " + MapBench.people(set.standing()) + " built",
                legend.contains("Selection ·") && legend.contains(set.title()) && legend.contains(MapBench.people(set.standing()) + " built. The rest of the map dims.")
                        && set.standing() == rows.stream().mapToLong(MapBuildings.Kind::standing).sum(), legend.toString());
        List<String> cutLit = b.cutWords(true);
        check("...and every word on the lit card is whole, its line and its door's name too, none cut short", cutLit.isEmpty(), cutLit.toString());
        boolean listed = true;
        for (int i = 0; i < Math.min(rows.size(), MapBench.legendRows()); i++) {
            listed &= legend.contains(rows.get(i).template().getName()) && legend.contains(MapBench.people(rows.get(i).standing()));
        }
        check("...each kind a row with its name and count, the most standing first", listed, legend.toString());
        double sum = 0;
        long percents = 0;
        boolean each = true;
        for (MapBuildings.Kind k : set.kinds()) {
            sum += set.share(k);
            percents += Math.round(set.share(k) * 100);
            each &= Math.abs(set.share(k) - (double) k.standing() / set.standing()) < 1e-12;
        }
        check("...each kind's share of the standing is its count over the whole, adding to one (" + sum + ") and to 100% within rounding (" + percents + ")",
                each && Math.abs(sum - 1) < 1e-9 && Math.abs(percents - 100) <= set.kinds().size() / 2.0 + 0.5);
        String queue = MapBench.queueWords(g);
        check("...the sites still building a row of their own: " + MapBench.people(set.onSite()) + (queue.isEmpty() ? "" : ", Queue · ~" + queue),
                legend.contains("Under construction") && legend.contains(MapBench.people(set.onSite()))
                        && (queue.isEmpty() ? legend.stream().noneMatch(w -> w.startsWith("Queue · ~") || w.endsWith(" at the queue")) : legend.contains("Queue · ~" + queue)), legend.toString());
        check("...a foot says a building opens its card up close and a kind's box lights it alone", legend.contains("Zoom in and select a building to open its card. Select a box to highlight one type."), legend.toString());
        check("...no way back to a page, for a set lit by hand with none", legend.stream().noneMatch(w -> w.endsWith(" ›")), legend.toString());
        boolean[] site = b.siteBox();
        String siteTip = b.siteTip();
        check("the sites' box lights nothing: it has no press, and its tip says they have no place on the map until they open",
                site[0] && !site[1] && siteTip != null && siteTip.equals("Buildings appear on the map when they open. This box cannot highlight them during construction."), java.util.Arrays.toString(site) + " " + siteTip);

        BuildingsTemplate first = rows.get(0).template(), second = rows.get(1).template();
        check("every kind's box is ticked while the set is lit whole", b.kindBoxOn(first) && b.kindBoxOn(second) && b.lit().kinds().size() == set.kinds().size());
        check("a kind's box lights that kind alone: the map has it and no other, the card still lists them all", b.pressKindBox(first) && b.lit().kinds().size() == 1
                && b.lit().kinds().get(0).template().getId() == first.getId() && b.cardSet().kinds().size() == set.kinds().size() && b.kindBoxOn(first) && !b.kindBoxOn(second)
                && b.legendWords().contains(second.getName()), String.valueOf(b.lit()));
        b.frame.mapIdle(IDLE_MS);
        check("...and the rest of the map still dims, for what is lit stands", b.dimmed());
        check("another kind's box lights that one alone", b.pressKindBox(second) && b.lit().kinds().size() == 1 && b.lit().kinds().get(0).template().getId() == second.getId() && b.kindBoxOn(second) && !b.kindBoxOn(first));
        check("pressed again, every kind of the set is lit again", b.pressKindBox(second) && b.lit().key().equals(set.key()) && b.lit().kinds().size() == set.kinds().size() && b.kindBoxOn(first) && b.kindBoxOn(second));
        b.pressKindBox(first);
        b.putOut();
        b.light(set);
        check("a set put out and lit again has every kind lit, the box pressed before forgotten", b.lit().kinds().size() == set.kinds().size() && b.kindBoxOn(first));
        b.frame.mapIdle(IDLE_MS);
        check("the rest of the map dims while the set is lit", b.dimmed());
        b.putOut();
        b.frame.mapIdle(IDLE_MS);
        check("...and nothing dims once it is put out", !b.dimmed() && b.lit() == null && b.legendBox() == null);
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
        // (UXM1) A notch inside the handoff the globe's picture is laid over the plane (MapView's swap): the lens's streets go over it.
        // This town is a street pixel or two at that scale, too few to read by their pixels: the frame's own order is read, and
        // section 20 sees the streets far out by their pixels.
        if (view != null) {
            b.traffic(true);
            b.lookAt(view[0], view[1], Math.pow(GlobeFrame.ZOOM_STEP, SWAP_DEPTH) / GlobeFrame.HANDOFF_PLOTS);
            b.stillPicture();
            double[] near = b.view();
            double laid = near == null ? 0 : GlobeFrame.crossfade(World.PLOT_M / 1000 / near[2]);
            int tinted = b.streetsTinted();
            check("a notch inside the handoff, the globe's picture laid over the plane at " + Math.round(laid * 100) + "%: the traffic lens's streets ("
                    + tinted + " districts) are laid after it, over it", laid > 0 && tinted > 0 && b.streetsOverSwap());
            b.traffic(false);
            b.drawn();
        }
        b.frame.shut();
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
