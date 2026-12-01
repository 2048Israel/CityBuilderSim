package ham.citybuildersim;

import ham.citybuildersim.ui.FollowBench;
import ham.citybuildersim.ui.FrameBench;
import ham.citybuildersim.ui.MapBench;
import ham.citybuildersim.ui.PlaceBench;
import javafx.scene.input.KeyCode;

import java.io.OutputStream;
import java.io.PrintStream;
import java.util.List;

/**
 * Placing a building on the map (UX7), in the real window: the ghost, its "fits" or why not, the click that orders one, and everything
 * that stops it.
 *
 * WHY THIS EXISTS
 *
 * Since UX7 an order can be given on the map. The model keeps no place for a building, so what the ghost says is read off the map's
 * own ground and picture; and a click the map's cards took until now is the ghost's while a kind is being placed. Each has to be told
 * apart, and nothing may be left on when the player has gone elsewhere.
 *
 * WHAT THIS HAS TO PROVE
 *
 *   1. "Place on the map" on the card at Build's foot starts it: the page stays in the panel, the map draws its buildings one by one,
 *      every one of the kind that stands is lit and no other, and the pointer is the map's crosshair.
 *   2. Its tag says "fits" on bare dry ground of the city's, the kind that stands there where one does, "water", "not the city's
 *      ground", "closer in to place it" where buildings are not drawn one by one, and that the map picks where a road stands.
 *   3. A click where it fits orders one, through the path every order takes, and it goes on; where it does not, nothing is ordered and
 *      no building's card opens. An order the city cannot place says so in the Build button's own words, everywhere, and orders nothing.
 *   4. Esc stops it before it closes anything else; another kind's tile goes on with that kind; another page, the land office's tools
 *      and another city stop it; from the bare ground it goes on over the ground, its kind lit.
 *
 * Every fixture causes its condition.
 */
public class PlaceGhostCheck {

    static final PrintStream out = System.out;
    static int fails;

    /** The ground bought for the fixture: so many plots a side, dry, beside the city's own. */
    static final int GROUND = 2 * World.DISTRICT;

    /** The scales the map is put at (px a plot): its buildings drawn one by one, and not. */
    static final double NEAR = 8, FAR = 1.5;

    /** How far out of the city a plot of sea, a lake or a river is looked for (plots). */
    static final int WATER_OUT = 4_000;

    static void check(String label, boolean ok, String detail) {
        out.println((ok ? "  OK   " : "  FAIL ") + label + (ok || detail == null || detail.isEmpty() ? "" : " [" + detail + "]"));
        if (!ok) fails++;
    }

    static void check(String label, boolean ok) { check(label, ok, null); }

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

    static long site(Game g, BuildingsTemplate t) { return g.getBuildingManager().underConstructionByName(t.getName()); }

    public static void main(String[] args) throws Exception {
        String cannot = FrameBench.startJavaFx();
        if (cannot != null) {
            out.println("PlaceGhostCheck: skipped, JavaFX cannot start here (" + cannot + ")");
            System.exit(0);
        }
        try {
            run();
        } catch (Throwable t) {
            t.printStackTrace(out);
            fails++;
        }
        out.println(fails == 0 ? "PlaceGhostCheck: all OK" : "PlaceGhostCheck: " + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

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
        if (scale == NEAR) b.painted();
    }

    static void run() throws Exception {
        GameFiles files = GameFiles.scratch("placeghostcheck");
        GamePrefs prefs = GamePrefs.load(files);
        prefs.setFullScreen(false);
        prefs.setConstructionOpen(false);
        prefs.save(files);
        long[][] wet = new long[1][];
        // The playtest's young town with a school, a clinic and a shop, ground to place on beside it, and a piece with water in it.
        Game g = quiet(() -> FollowBench.fx(() -> {
            Game city = LongPlaytest.probeTodayCity(files, null);
            BuildingManager bm = city.getBuildingManager();
            double[] centre = LandMap.centre(city.getLandManager().getCityLand());
            long cx = Math.floorDiv((long) centre[0], World.TILE) * World.TILE, cy = Math.floorDiv((long) centre[1], World.TILE) * World.TILE;
            city.getLandManager().buyRectForTest(cx, cy - GROUND / 2, cx + GROUND, cy + GROUND / 2, city.getMonth());
            wet[0] = water(city.getLandManager().getCityLand());
            if (wet[0] != null) city.getLandManager().buyRectForTest(wet[0][0] - 16, wet[0][1] - 16, wet[0][0] + 32, wet[0][1] + 32, city.getMonth());
            for (String name : List.of("Elementary School", "Walk-in Clinic", "Fabrication Shop")) if (bm.getQuantity(kind(city, name).getId()) == 0) bm.addStack(kind(city, name), 1, true);
            city.toggleNextMonth();
            city.setCashForTest(Founding.WEALTHY_CASH);
            return city;
        }));
        PlaceBench b = quiet(() -> new PlaceBench(g));
        double[] win = b.map.frame.window();
        out.printf("the window at %.0fx%.0f, the playtest's young town at month %d%n", win[0], win[1], g.getMonth());
        BuildingsTemplate school = kind(g, "Elementary School"), clinic = kind(g, "Walk-in Clinic"), shop = kind(g, "Fabrication Shop"), road = kind(g, "Paved Road");
        long cx = (long) g.getCityLand().siteX(), cy = (long) g.getCityLand().siteY();

        out.println("--- 1. the card's button starts it, the page beside the map ---");
        b.pick(school);
        check("fixture: Build's page is in the panel with the school's card at its foot, and nothing is being placed", "panel".equals(b.map.frame.mode()) && b.placing() == null && !b.onMap(),
                b.map.frame.mode());
        look(b, cx, cy, FAR);
        check("fixture: the map is too far out to draw a building by itself", b.map.level() > 0, "level " + b.map.level());
        check("the card has \"" + PlaceBench.placeWords() + "\"", b.place());
        check("IT IS BEING PLACED, the page still in the panel and the map where its buildings are drawn one by one", "Elementary School".equals(b.placing()) && b.onMap()
                && "panel".equals(b.map.frame.mode()) && b.map.level() == 0, b.placing() + " " + b.map.frame.mode() + " level " + b.map.level());
        MapBuildings.Lit lit = b.map.lit();
        check("every Elementary School is lit and no other kind", lit != null && lit.kinds().size() == 1 && lit.has(school.getId()), lit == null ? "none lit" : lit.title());
        b.painted();

        out.println("--- 2. its tag: \"fits\", or why not ---");
        double[] bare = b.find((w, f) -> f);
        check("ON BARE GROUND OF THE CITY'S IT FITS", bare != null && PlaceBench.fitsWords().equals(b.words(bare[0], bare[1])), bare == null ? b.tags().toString() : b.words(bare[0], bare[1]));
        b.hover(bare[0], bare[1]);
        check("...and the pointer over the map is the crosshair", b.crosshair());
        double[] on = b.find((w, f) -> w.endsWith(" is there"));
        CityMap.Standing under = on == null ? null : b.map.buildingAt(on[0], on[1]);
        check("on a building it says what stands there", on != null && !b.fits(on[0], on[1]), on == null ? "no building in view" : b.words(on[0], on[1]));
        // ...a building clicked at its own middle: the tag names it.
        MapBench.Found found = b.map.find(new java.util.HashSet<>());
        check("...by its name", found != null && b.words(found.at()[0], found.at()[1]).equals(g.getBuildingManager().getTemplate(found.building().type()).getName() + " is there"),
                found == null ? "none" : b.words(found.at()[0], found.at()[1]));
        look(b, cx + 40_000, cy, NEAR);
        check("past the city's ground it says so", "not the city's ground".equals(b.words(win[0] / 2, win[1] / 2)), b.words(win[0] / 2, win[1] / 2));
        if (wet[0] != null) {
            look(b, wet[0][0] + 4, wet[0][1] + 4, NEAR);
            double[] water = b.find((w, f) -> "water".equals(w));
            check("on water of the city's it says so", water != null && !b.fits(water[0], water[1]));
        } else check("fixture: a plot of water within " + WATER_OUT + " plots", false);
        look(b, cx, cy, FAR);
        check("where buildings are not drawn one by one it asks for closer in", "closer in to place it".equals(b.words(win[0] / 2, win[1] / 2)) && !b.fits(win[0] / 2, win[1] / 2),
                b.words(win[0] / 2, win[1] / 2));
        look(b, cx, cy, NEAR);

        out.println("--- 3. a click orders one where it fits, and nothing where it does not ---");
        bare = b.find((w, f) -> f);
        long before = site(g, school);
        b.map.click(bare[0], bare[1]);
        check("A CLICK WHERE IT FITS ORDERS ONE (" + before + " on site, now " + site(g, school) + ") and it goes on", site(g, school) == before + 1 && "Elementary School".equals(b.placing())
                && "panel".equals(b.map.frame.mode()), b.placing() + " " + b.map.frame.mode());
        check("...the city's, told apart on its tile", BuildCard.onSite(g, school).citys() == site(g, school));
        b.painted();
        on = b.find((w, f) -> w.endsWith(" is there"));
        if (on != null) b.map.click(on[0], on[1]);
        check("a click on a building orders none and opens no card", on != null && site(g, school) == before + 1 && b.map.opened() == null && "Elementary School".equals(b.placing()));
        double cash = g.getCash();
        // Ground all taken: the order itself is refused, and the tag says so in the button's words.
        LandManager land = g.getLandManager();
        double owned = land.getOwnedSqFt();
        FollowBench.fx(() -> { land.setOwnedSqFt(owned - land.getAvailableSqFt()); return null; });
        BuildCard.Verdict held = BuildCard.verdict(g, school, 1);
        String words = b.words(bare[0], bare[1]);
        boolean refused = !b.fits(bare[0], bare[1]);
        long was = site(g, school);
        b.map.click(bare[0], bare[1]);
        check("an order the city cannot place says so everywhere, in the Build button's words, and orders none", held.kind() == BuildCard.VerdictKind.NO_LAND && refused
                && (words.startsWith("No land free") || words.startsWith("Short ")) && site(g, school) == was, held.kind() + " \"" + words + "\"");
        FollowBench.fx(() -> { land.setOwnedSqFt(owned); g.setCashForTest(0); return null; });
        check("short of the cash it fits on credit, as its button says", BuildCard.verdict(g, school, 1).kind() == BuildCard.VerdictKind.BILL
                && b.words(bare[0], bare[1]).equals(PlaceBench.fitsWords() + ", on credit"), b.words(bare[0], bare[1]) + " " + BuildCard.verdict(g, school, 1).kind());
        FollowBench.fx(() -> { g.setCashForTest(cash); return null; });

        out.println("--- 4. what stops it, and what does not ---");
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
        look(b, cx, cy, NEAR);
        bare = b.find((w, f) -> f);
        was = site(g, shop);
        if (bare != null) b.map.click(bare[0], bare[1]);
        check("...and a click orders one, the player left on the ground", bare != null && site(g, shop) == was + 1 && "ground".equals(b.map.frame.mode()) && "Fabrication Shop".equals(b.placing()),
                b.map.frame.mode() + " " + site(g, shop));
        b.map.frame.open("finances", "The position", "Debt service");
        check("another page stops it", b.placing() == null && !b.onMap());
        b.map.frame.open("ground", null, null);
        b.start(shop);
        check("fixture: it is being placed on the ground", b.onMap());
        b.map.frame.anotherCity();
        check("another city stops it", b.placing() == null && !b.onMap());
        b.map.frame.shut();
    }
}
