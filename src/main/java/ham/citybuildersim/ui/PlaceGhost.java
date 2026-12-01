package ham.citybuildersim.ui;

import ham.citybuildersim.BuildAdvice;
import ham.citybuildersim.BuildCard;
import ham.citybuildersim.BuildingType;
import ham.citybuildersim.BuildingVisual;
import ham.citybuildersim.BuildingsTemplate;
import ham.citybuildersim.CityLand;
import ham.citybuildersim.Game;
import ham.citybuildersim.Landmasses;
import ham.citybuildersim.LandManager;
import ham.citybuildersim.MapBuildings;
import ham.citybuildersim.MapFrame;
import javafx.geometry.VPos;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

import java.util.EnumSet;

/**
 * The kind being placed on the map: its footprint follows the cursor as a ghost, its tag says "fits" or why not, every one of its kind
 * that stands is lit, and a click where it fits orders one (UX7; UX1's P4 A, mockup 9).
 *
 * WHY THIS EXISTS
 *
 * A building was ordered from its card alone, and where it would go was nowhere on the screen. The map is the ground of every page since
 * UX2, so the order can be given on it.
 *
 * WHAT IT DOES NOT DO
 *
 * THE MODEL HAS NO PLACE FOR A BUILDING. The map gives one its plot when it opens (CityMap), so a click orders one exactly as the card's
 * "on the best plot" does, and the tag says so. What the ghost reads is what the map shows (MapView.under()): the city's own ground, dry
 * and no steeper than a building stands on, with nothing drawn on it. A kind the map places by its own rule - a mine on its field's sites, a work on the shore or at sea, a road, a track, a
 * bridge - has no ghost of a plot, and its tag says that instead.
 *
 * STARTED by start() - from Build's card or from anywhere on the ground - and stopped by Esc, the card's button pressed again, another
 * page, or another city (MapCards.place(), MapCards.escape()).
 */
final class PlaceGhost implements MapView.Ghost {

    /** The scale the map comes to, where its buildings are not drawn one by one: pixels a plot. */
    static final double SCALE = 2 * MapFrame.L0_FROM;

    /** Points of a footprint's side whose owner is asked of the land, at most. */
    static final int POINTS = 5;

    /** What its tag says where it goes, and why it does not: too far out, or the ground's reason. */
    static final String FITS = "fits", CLOSER = "closer in to place it", NOT_OURS = "not the city's ground", WATER = "water", STEEP = "steep ground";

    /** Between its tag and the edge of the map's room, and from the pointer to the tag: across and down (px). */
    private static final double EDGE = 6, ACROSS = 16, DOWN = 18;

    /** Its tag's height: its name and three lines (px). */
    static final double TAG_HEIGHT = 63;

    private final UserInterface ui;
    private final BuildScreen build;

    PlaceGhost(UserInterface ui, BuildScreen build) {
        this.ui = ui;
        this.build = build;
    }

    /** The kind being placed, or null (kind() is the one of the city on show). */
    private BuildingsTemplate what;

    /** What one order of it meets, as last read, and of which month, means and landmass (a port's, where its card picks one). */
    private Read read;

    private record Read(int month, int onSite, double cash, double land, int landmass, BuildCard.Verdict verdict) { }

    /** The plot under the cursor for it: whether it goes there, and in words. */
    record Fit(boolean fits, String words) { }

    boolean on() { return what != null; }
    boolean on(BuildingsTemplate t) { return what != null && t != null && what.getId() == t.getId(); }

    /** The kind being placed, the city on show's own - a replay's month is loaded over the last one, or is another Game (REV-UX7B) - or null. */
    BuildingsTemplate kind() {
        if (what == null) return null;
        BuildingsTemplate now = ui.game == null ? null : ui.game.getBuildingManager().getTemplate(what.getId());
        if (now == null) stop();        // no kind of this city's: nothing is placed, and the map's clicks are its own again
        else if (now != what) {
            what = now;
            read = null;
        }
        return what;
    }

    /** Starts placing a kind, or goes on with another: the page folds to its panel if it is wide, and the map comes to where its buildings are drawn one by one. */
    void start(BuildingsTemplate t) {
        what = t;
        read = null;
        if (ui.frame == null) return;
        if ("wide".equals(ui.frame.modeName())) ui.frame.widen(false);
        MapView map = map();
        if (map == null || what == null) return;
        map.ghost(this);
        map.takeKeys();     // Esc is the map's, not the count's field its card may have been typed in
        closer(map);
        // ...and every one of its kind lit (MapCards.place()).
        ui.frame.cards.place(ui.frame.modeName());
    }

    /** Nothing is being placed; true when something was. */
    boolean stop() {
        boolean was = what != null;
        what = null;
        read = null;
        MapView map = ui.frame == null ? null : map();
        if (map != null) map.ghost(null);
        return was;
    }

    /** With the frame at every draw: it goes on over the bare ground and beside Build's pages, and stops anywhere else. */
    void place(String mode) {
        if (what == null) return;
        if (kind() == null) return;     // ...which stopped it
        boolean stays = "ground".equals(mode) && !ui.landScreen.mapView().landTools()
                || "panel".equals(mode) && BuildScreen.SCREEN.equals(ui.currentScreen);
        if (!stays) stop();
        else if (map() != null) map().ghost(this);
    }

    /** What is lit while it is placed: every one of its kind. */
    MapBuildings.Lit set() {
        BuildingsTemplate t = kind();
        return t == null ? null : MapBuildings.of(ui.game, "placing|" + t.getId(), t.getName(), k -> k.getId() == t.getId());
    }

    private MapView map() { return ui.game == null || ui.landScreen == null ? null : ui.landScreen.mapView(); }

    /** The map brought to where it draws its buildings one by one: about its own centre where that is the city's ground, else about the city's. */
    private void closer(MapView map) {
        MapFrame f = map.planeFrame();
        double left = "panel".equals(ui.frame.modeName()) ? Frame.PANEL_WIDTH : 0;
        CityLand land = ui.game.getCityLand();
        double x = land.siteX(), y = land.siteY();
        if (f != null) {
            double sx = f.plotX((left + f.width()) / 2), sy = f.plotY(f.height() / 2);
            if (land.ownsPlot((long) Math.floor(sx), (long) Math.floor(sy))) {
                if (f.level() == MapFrame.L0) return;
                x = sx;
                y = sy;
            }
        }
        // The panel stands over the map's left: the plot is brought to the middle of what is in sight.
        map.lookAt(x - left / 2 / SCALE, y, SCALE);
    }

    /* =====================================================================
       WHETHER IT FITS
       ===================================================================== */

    /** Whether the map places a kind by a rule of its own: on its field, on the shore, at sea, as a road, a track or a bridge. */
    static boolean mapPicks(BuildingsTemplate t) {
        BuildingVisual.Type v = BuildingVisual.of(t);
        return v == null || !v.drawn() || v.berth() >= 0 || v.shore() || v.site() != null || t.isBridge();
    }

    /** What one order of it meets now (BuildCard.verdict()), read once for the same month and means. */
    private BuildCard.Verdict verdict() {
        Game g = ui.game;
        LandManager land = g.getLandManager();
        Read now = new Read(g.getMonth(), g.getBuildingManager().getUnderConstruction(), g.getCash(), land.getAvailableSqFt(),
                land.getLandmasses().portLandmass(what.getId(), Landmasses.CHOSEN), null);
        if (read == null || read.month != now.month || read.onSite != now.onSite || read.cash != now.cash || read.land != now.land || read.landmass != now.landmass) {
            read = new Read(now.month, now.onSite, now.cash, now.land, now.landmass, BuildCard.verdict(g, what, 1));
        }
        return read.verdict;
    }

    /** Whether it goes where the cursor is, and why not: nowhere the plane is not drawn (REV-UX7B), then what holds the order, then the plots. */
    Fit fit(double sx, double sy) {
        MapView map = map();
        MapFrame f = map == null || kind() == null ? null : map.planeFrame();
        if (f == null) return new Fit(false, CLOSER);
        Pieces.Press press = build.orderPress(verdict(), 1, what);
        if (press.look() == Pieces.Look.HELD) return new Fit(false, press.main());
        String how = press.look() == Pieces.Look.CREDIT ? ", on credit" : "";
        if (mapPicks(what)) return new Fit(true, "the map picks where it stands" + how);
        if (f.level() != MapFrame.L0) return new Fit(false, CLOSER);
        long[] box = box(f, sx, sy);
        String no = others(box) ? NOT_OURS : map.under(box[0], box[1], box[2], box[3], (long) Math.floor(f.plotX(sx)), (long) Math.floor(f.plotY(sy)));
        return no == null ? new Fit(true, FITS + how) : new Fit(false, no);
    }

    /** Its footprint about the cursor: the plots x0 to x1 and y0 to y1, the last not in it. */
    private long[] box(MapFrame f, double sx, double sy) {
        int[] side = BuildingVisual.footprint(BuildingVisual.of(what));
        long x = Math.round(f.plotX(sx) - side[0] / 2.0), y = Math.round(f.plotY(sy) - side[1] / 2.0);
        return new long[] { x, y, x + side[0], y + side[1] };
    }

    /** Whether any of the points of its footprint is not the city's: asked of the land before the map's tiles are, which far ground may have none of. */
    private boolean others(long[] box) {
        CityLand land = ui.game.getCityLand();
        for (long y : points(box[1], box[3])) for (long x : points(box[0], box[2])) if (!land.ownsPlot(x, y)) return true;
        return false;
    }

    /** The points read along a side, both ends among them. */
    static long[] points(long from, long to) {
        int n = (int) Math.min(POINTS, Math.max(1, to - from));
        long[] out = new long[n];
        for (int i = 0; i < n; i++) out[i] = n == 1 ? from : from + Math.round((double) i * (to - 1 - from) / (n - 1));
        return out;
    }

    /* =====================================================================
       THE MAP'S HOOK (MapView.Ghost)
       ===================================================================== */

    private final Font nameFont = Palette.Fonts.sansStrongFont(Palette.SIZE_LABEL), wordsFont = Palette.Fonts.sansFont(Palette.SIZE_CAPTION);

    @Override public void draw(GraphicsContext gc, MapFrame f, double sx, double sy) {
        if (kind() == null) return;
        Fit fit = fit(sx, sy);
        BuildingLook.Look look = BuildingLook.of(what);
        Color edge = Color.web(fit.fits() ? Palette.GOOD : Palette.BAD);
        if (f.level() == MapFrame.L0 && !mapPicks(what)) {
            long[] box = box(f, sx, sy);
            double x0 = f.screenX(box[0]), y0 = f.screenY(box[1]), w = f.screenX(box[2]) - x0, h = f.screenY(box[3]) - y0;
            gc.setFill(Color.web(look.colour(), 0.35));
            gc.fillRect(x0, y0, w, h);
            gc.setStroke(edge);
            gc.setLineWidth(2);
            gc.setLineDashes(6, 4);
            gc.strokeRect(x0, y0, w, h);
            gc.setLineDashes();
        }
        tag(gc, f, sx, sy, what.getName(), fit.words(), edge);
    }

    /** The tag by the cursor: the kind, "fits" or why not, and what a click and Esc do. */
    private void tag(GraphicsContext gc, MapFrame f, double sx, double sy, String name, String words, Color tone) {
        double w = 0;
        String[] lines = { name, words, "a click orders one · Esc stops", "its plot is the map's when it opens" };
        for (int i = 0; i < lines.length; i++) w = Math.max(w, TimeChart.textWidth(lines[i], i == 0 ? nameFont : wordsFont));
        w += 16;
        double h = TAG_HEIGHT;
        javafx.geometry.Bounds ticket = ui.frame.ticket.covers();
        double[] at = tagAt(sx, sy, w, h, "panel".equals(ui.frame.modeName()) ? Frame.PANEL_WIDTH : 0, map().cardsWidth(), f.height(), ticket == null ? null : map().overMap(ticket));
        double x = at[0], y = at[1];
        gc.setFill(Color.web(Palette.RAISED, 0.94));
        gc.fillRoundRect(x, y, w, h, 8, 8);
        gc.setStroke(tone);
        gc.setLineWidth(1);
        gc.strokeRoundRect(x, y, w, h, 8, 8);
        gc.setTextAlign(TextAlignment.LEFT);
        gc.setTextBaseline(VPos.TOP);
        gc.setFont(nameFont);
        gc.setFill(Color.web(Palette.TEXT_HEAD));
        gc.fillText(lines[0], x + 8, y + 6);
        gc.setFont(wordsFont);
        gc.setFill(tone);
        gc.fillText(lines[1], x + 8, y + 21);
        gc.setFill(Color.web(Palette.TEXT_MUTED));
        gc.fillText(lines[2], x + 8, y + 34);
        gc.fillText(lines[3], x + 8, y + 47);
        gc.setTextBaseline(VPos.BASELINE);
    }

    /**
     * Where the tag stands, {left, top}: right of and under the pointer, or the other side of it where what stands over the map would cover
     * it - the page at the left, the needs at the right, the ticket at the foot, which has ground beside it. Where no side of it has the room:
     * under or over the pointer, in the ground beside the ticket if the pointer is there and that is wide enough, else over the ticket.
     */
    static double[] tagAt(double sx, double sy, double w, double h, double left, double right, double foot, javafx.geometry.Bounds ticket) {
        for (double y : new double[] { sy + DOWN, sy - DOWN - h }) for (double x : new double[] { sx + ACROSS, sx - ACROSS - w }) {
            boolean inside = x >= left + EDGE && x + w <= right - EDGE && y >= EDGE && y + h <= foot - EDGE;
            boolean over = ticket != null && x + w > ticket.getMinX() - EDGE && x < ticket.getMaxX() + EDGE && y + h > ticket.getMinY() - EDGE;
            if (inside && !over) return new double[] { x, y };
        }
        double from = left, to = right, floor = foot;
        if (ticket != null) {
            if (sx < ticket.getMinX() && ticket.getMinX() - left >= w + 2 * EDGE) to = ticket.getMinX();
            else if (sx > ticket.getMaxX() && right - ticket.getMaxX() >= w + 2 * EDGE) from = ticket.getMaxX();
            else floor = ticket.getMinY();
        }
        double y = sy + DOWN + h > floor - EDGE ? sy - DOWN - h : sy + DOWN;
        return new double[] { Math.max(from + EDGE, Math.min(sx - w / 2, to - EDGE - w)), Math.max(EDGE, Math.min(y, floor - EDGE - h)) };
    }

    /** A click on the ground: one ordered where it fits, through the path every order takes; where it does not, nothing - the tag has said why. */
    @Override public void click(double sx, double sy) {
        if (!fit(sx, sy).fits()) return;
        BuildingsTemplate t = what;
        BuildAdvice.Category on = BuildAdvice.categoryOf(t);
        BuildScreen.RunFrom from = on == null
                ? new BuildScreen.RunFrom(BuildAdvice.OVERVIEW, EnumSet.noneOf(BuildingType.class), false) : new BuildScreen.RunFrom(on.name(), on.types(), false);
        // From the bare ground the order leaves the player on it, and what stands over it as it was, with the next to place.
        if ("ground".equals(ui.frame.modeName())) build.placeRun(BuildScreen.runOf(t, 1), from, ui::redraw);
        else build.placeRun(BuildScreen.runOf(t, 1), from);
    }
}
