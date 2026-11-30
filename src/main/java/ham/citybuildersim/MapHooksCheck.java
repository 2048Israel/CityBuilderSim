package ham.citybuildersim;

import ham.citybuildersim.ui.FrameBench;
import ham.citybuildersim.ui.MapBench;
import javafx.scene.input.KeyCode;

import java.io.OutputStream;
import java.io.PrintStream;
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

    /** The middle view's scale and the far one's, in pixels a plot. */
    static final double MIDDLE = 2, FAR = 0.02;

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
        b.frame.shut();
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

        openOn(g, b, "Fabrication Shop");
        b.lookAt(view[0], view[1], FAR);
        double[] none = b.frame.groundBox();
        b.click(none[2] / 2, none[3] / 2);
        check("where buildings are not drawn one by one a click opens none", b.opened() == null);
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
        for (CityMap.District d : g.getCityMap().districtsWith(types)) {
            if (CityMap.countOf(d, types) == 0) continue;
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
        CityMap.Standing shop = b.all(MapBuildings.kind(g, kind(g, "Fabrication Shop")).types()).get(0);
        double[] at = b.show(new CityMap.Standing(shop.type(), shop.x(), shop.y(), shop.w(), shop.h()), MapBench.NEAR);
        if (at != null) b.click(at[0], at[1]);
        check("...a click on one opens its card beside the panel", b.opened() != null && b.cardBox() != null && b.cardBox()[0] >= MapBench.panelWidth());
        b.frame.key(KeyCode.ESCAPE);
        check("...Esc closes the card first, the page still up", b.opened() == null && screen.equals(b.frame.screen()) && "panel".equals(b.frame.mode()));
        b.frame.close();
        check("...and the page put away, nothing is lit", "ground".equals(b.frame.mode()) && b.lit() == null && b.legendBox() == null);
        b.frame.narrow(screen, false);

        b.frame.open("services", "Health", FrameBench.servicesHome());
        MapBuildings.Lit care = b.pageSet();
        check("a system's page lights the system's kinds, all the city's", care != null && care.has(kind(g, "Walk-in Clinic").getId()) && care.has(kind(g, "General Hospital").getId())
                && !care.has(kind(g, "Police Station").getId()) && care.kinds().stream().allMatch(MapBuildings.Kind::citys), care == null ? "none" : care.title());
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
}
