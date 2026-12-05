package ham.citybuildersim.ui;

import ham.citybuildersim.ChainView;
import ham.citybuildersim.CityMap;
import ham.citybuildersim.DistrictPicture;
import ham.citybuildersim.DistrictPlan;
import ham.citybuildersim.Game;
import ham.citybuildersim.InfrastructureManager;
import ham.citybuildersim.MapFrame;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.PixelFormat;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

/**
 * What the plain ground draws over the city for a lens or a page, besides the buildings a page lights (UXM1): the traffic
 * lens - every street tinted in the colour of the streets' one flow, and its key - and The chain's call-outs at the town's
 * edge, what the town buys abroad and what it sells there, a month.
 *
 * <p>WHY. UX21 drew Roads and The chain (study ux19 b, mockups 5 and 6) but not their map: MapView and the console were not
 * its files, so Roads' "Traffic on the map" had no lens to open and the chain's figures stopped at the panel's edge. The map
 * is the ground every page stands on, and these are the two things on it the player could not see: where the town's roads
 * are full, and what crosses its edge.
 *
 * <p>AT THE GRAIN THE MODEL HAS. InfrastructureManager keeps one load and one capacity for the city's streets (and the
 * highways', which carry their trips at free flow by construction): no street, block or district has a flow of its own. So
 * the lens tints every street the one colour the model's own words give it (isCongested(), isStrained()), and its key says
 * so: a street-by-street picture, as mockup 5 drew it, would be a figure the model does not have.
 *
 * <p>CHEAP. A district's streets are read once a plan of it (CityMap.Drawn's street codes, of a district already planned:
 * nothing is planned here; where its plan is let go, its far picture's paved streets, DistrictPicture, the far view's grain) into a picture in the lens's colour, its plots pooled farther out so that a street keeps a pixel,
 * a few a frame, and kept while the plan, the colour and the pooling stand; a frame draws one picture a district in view.
 * The call-outs' figures are ChainView's, read once a month. Nothing here is drawn per pointer move: the lens and the call-outs change with a month, a page or the view. All of it is
 * the FX thread's, as the map is.
 */
final class MapLenses {

    /** The most districts' street pictures made in one frame: 4 (about a millisecond each); a view with more owes the rest to the frames after. */
    static final int MADE_A_FRAME = 4;

    /** The streets' tint over the painted ground: 0.62, so the street under it still reads. */
    static final double STREET_ALPHA = 0.62;

    /**
     * The fewest screen pixels a street picture's pixel is drawn at: 1. Farther out, plots are pooled in blocks of 2, 4, 8...
     * a pixel the street's where any plot of its block is one, and drawn unsmoothed: a one-plot street scaled under a pixel
     * and smoothed would fade into the ground.
     */
    static final double LEAST_PX = 1;

    /** How far a box keeps from the free map's edges, and from what it points at; how long an arrow is; a box's padding. */
    static final double MARGIN = 12, ARROW = 34, PAD = 10;

    /** The lines a call-out lists at most: the rest are counted on one line. */
    static final int CALLOUT_LINES = 3;

    /** The key's head and the line that says the lens's grain. */
    static final String KEY_HEAD = "TRAFFIC · THE STREETS' FLOW", KEY_GRAIN = "one flow for every street: the model keeps the city's, not a street's";

    /** The call-outs' heads. */
    static final String IN_HEAD = "In from abroad", OUT_HEAD = "Out to the world";

    /** What follows a call-out's figure, in the words' face: a mono " a month" spreads out. */
    static final String A_MONTH = " a month";

    /* ----- the state: the FX thread's ----- */

    private boolean traffic;

    /** A district's streets as a picture, for what it was read from (its plan, a CityMap.Drawn, or where that is let go its far picture, a DistrictPicture), in the colour and the pooling it was made in; null for none with a street. */
    private record Streets(Object from, WritableImage picture, int argb, int pool) { }

    private final Map<CityMap.District, Streets> streets = new HashMap<>();

    /** The map the pictures were read from. */
    private CityMap streetsOf;

    /** The free part of the map: past the panel on the left, over the console at the foot (BottomConsole.place()). */
    private double left, foot;

    /** The chain the call-outs say, while The chain is the page beside the map; null otherwise. */
    private ChainView.Chain chain;

    /** The game and the month the chain was read in: once a month (ChainView reads the month's flows). */
    private Game chainGame;
    private int chainMonth = Integer.MIN_VALUE;

    /** What the last frame drew (the checks'): the districts tinted and their colour, the key's lines and box, each call-out's lines and box, and the town's box. */
    private int districtsTinted, fromPictures;
    private String tone;
    private List<String> keyLines = List.of(), inLines = List.of(), outLines = List.of();
    private double[] keyBox, inBox, outBox, townBox;

    /** Whether more street pictures are owed to frames after this one. */
    private boolean owed;

    /* ----- what the map and the pages ask ----- */

    boolean traffic() { return traffic; }

    /** The traffic lens on or off: true when it moved. Off lets its pictures go. */
    boolean traffic(boolean on) {
        if (traffic == on) return false;
        traffic = on;
        if (!on) streets.clear();
        return true;
    }

    /** The free part of the map from the frame (BottomConsole.place()): true when it moved. */
    boolean room(double fromLeft, double overFoot) {
        if (fromLeft == left && overFoot == foot) return false;
        left = fromLeft;
        foot = overFoot;
        return true;
    }

    /** The call-outs on (The chain beside the map) or off: true when what they say moved. */
    boolean chain(Game game, boolean on) {
        ChainView.Chain was = chain;
        if (!on || game == null) {
            chain = null;
            return was != null;
        }
        if (game != chainGame || game.getMonth() != chainMonth || was == null) {
            chain = ChainView.of(game);
            chainGame = game;
            chainMonth = game.getMonth();
        }
        return chain != was;
    }

    /** Another city: nothing of the last one's is drawn. */
    void forget() {
        traffic = false;
        streets.clear();
        streetsOf = null;
        chain = null;
        chainGame = null;
        chainMonth = Integer.MIN_VALUE;
        districtsTinted = 0;
        fromPictures = 0;
        tone = null;
        keyLines = inLines = outLines = List.of();
        keyBox = inBox = outBox = townBox = null;
        owed = false;
    }

    /** Whether the frame just drawn left street pictures to make: the map asks for another. */
    boolean owed() { return owed; }

    int districtsTinted() { return districtsTinted; }
    /** ...of them, how many from their far pictures, their plans let go. */
    int fromPictures() { return fromPictures; }
    String tone() { return tone; }
    List<String> keyLines() { return keyLines; }
    List<String> inLines() { return inLines; }
    List<String> outLines() { return outLines; }
    double[] keyBox() { return keyBox; }
    double[] inBox() { return inBox; }
    double[] outBox() { return outBox; }
    double[] townBox() { return townBox; }
    ChainView.Chain chainShown() { return chain; }

    /* =====================================================================
       THE TRAFFIC LENS
       ===================================================================== */

    /** The streets' colour, by the model's own words for its flow: congested red, busy amber, clear green. */
    static String toneOf(InfrastructureManager roads) {
        return roads.isCongested() ? Palette.BAD : roads.isStrained() ? Palette.WARN : Palette.GOOD;
    }

    /** The key's lines: its head, the flow as Roads says it with the model's word, the grain, and the three colours. */
    static List<String> keyLinesOf(InfrastructureManager roads) {
        String word = roads.isCongested() ? "congested" : roads.isStrained() ? "busy" : "clear";
        return List.of(KEY_HEAD,
                BuildScreen.pct(roads.getThroughputRatio()) + " flow · " + word,
                KEY_GRAIN,
                "congested: past " + BuildScreen.pct(InfrastructureManager.FREE_FLOW) + " of the room, the flow falls",
                "busy: " + BuildScreen.pct(InfrastructureManager.STRAINED) + " of the room or more",
                "clear: free flow");
    }

    /** Whether a plan's street code is a street the lens tints: a surfaced street, a seam's and one under a highway; not a track, which the city has bought no road for. */
    static boolean tinted(byte code) {
        int kind = code & DistrictPlan.KIND_MASK;
        return kind == DistrictPlan.GRAVEL || kind == DistrictPlan.PAVED || kind == DistrictPlan.SEAM || kind == DistrictPlan.UNDER;
    }

    /** The plots a street picture's pixel pools at a scale (px a plot): 1 near, then 2, 4, 8... so that a pixel is drawn at LEAST_PX or more. */
    static int poolFor(double scale) {
        int pool = 1;
        while (pool < CityMap.DISTRICT && scale * pool < LEAST_PX) pool *= 2;
        return pool;
    }

    /** A plan's streets as a picture, a pixel a block of `pool` plots square, the street's where any plot of the block is one, in one colour; null with none. */
    static WritableImage picture(CityMap.Drawn plan, int argb, int pool) {
        int n = CityMap.DISTRICT / pool;
        int[] px = new int[n * n];
        boolean any = false;
        for (int y = 0; y < CityMap.DISTRICT; y++) for (int x = 0; x < CityMap.DISTRICT; x++) {
            if (!tinted(plan.codeAt(x, y))) continue;
            px[y / pool * n + x / pool] = argb;
            any = true;
        }
        if (!any) return null;
        WritableImage out = new WritableImage(n, n);
        out.getPixelWriter().setPixels(0, 0, n, n, PixelFormat.getIntArgbInstance(), px, 0, n);
        return out;
    }

    /** A district's far picture's paved streets as a picture (its plan let go): a pixel a block of `pool` plots square, PLOTS_A_PIXEL or more, the street's where any of the picture's pixels in it is PAVED; null with none. The picture's pixel is one plot of its 64 picked by a hash, so this is a sample of the paved streets, at the grain the far view draws them; its gravel is ground, as there. */
    static WritableImage picture(DistrictPicture pic, int argb, int pool) {
        int n = CityMap.DISTRICT / pool, per = pool / DistrictPicture.PLOTS_A_PIXEL;
        int[] px = new int[n * n];
        boolean any = false;
        for (int y = 0; y < DistrictPicture.SIDE; y++) for (int x = 0; x < DistrictPicture.SIDE; x++) {
            if (pic.code(x, y) != DistrictPicture.PAVED) continue;
            px[y / per * n + x / per] = argb;
            any = true;
        }
        if (!any) return null;
        WritableImage out = new WritableImage(n, n);
        out.getPixelWriter().setPixels(0, 0, n, n, PixelFormat.getIntArgbInstance(), px, 0, n);
        return out;
    }

    private static int argb(Color c) {
        return 0xff000000 | (int) Math.round(c.getRed() * 255) << 16 | (int) Math.round(c.getGreen() * 255) << 8 | (int) Math.round(c.getBlue() * 255);
    }

    /** The streets of every district in view, from its plan or, that let go, its far picture, over the ground and under what moves on it. */
    void streets(GraphicsContext gc, MapFrame f, CityMap map, Game game) {
        districtsTinted = fromPictures = 0;
        owed = false;
        if (!traffic || map == null || game == null) {
            tone = null;
            return;
        }
        if (map != streetsOf) {
            streets.clear();
            streetsOf = map;
        }
        tone = toneOf(game.getInfrastructureManager());
        int colour = argb(Color.web(tone));
        double x0 = f.plotX(0), y0 = f.plotY(0), x1 = f.plotX(f.width()), y1 = f.plotY(f.height());
        int pool = poolFor(f.scale());
        boolean smoothWas = gc.isImageSmoothing();
        gc.setImageSmoothing(false);
        gc.setGlobalAlpha(STREET_ALPHA);
        int made = 0;
        for (CityMap.District d : map.districts()) {
            long[] from = map.originOf(d);
            if (from[0] >= x1 || from[1] >= y1 || from[0] + CityMap.DISTRICT <= x0 || from[1] + CityMap.DISTRICT <= y0) continue;
            // Its plan where it is kept and current; nothing is planned here. Far out a map keeps fewer plans (CityMap.PLANS_KEPT)
            // than the far view draws pictures (PICTURES_KEPT), and an edge district's plan waits on its band's packing, which a
            // picture does not draw: there its picture's paved streets, at the far view's own grain (the big city's whole view, 12-05).
            Object read = map.planned(d) ? map.drawn(d) : map.pictureIfCurrent(d);
            if (read == null) continue;
            int pooled = read instanceof DistrictPicture ? Math.max(pool, DistrictPicture.PLOTS_A_PIXEL) : pool;
            Streets s = streets.get(d);
            if (s == null || s.from() != read || s.argb() != colour || s.pool() != pooled) {
                if (made >= MADE_A_FRAME) {
                    owed = true;
                    // Across a zoom's step, the picture of the last pooling stands in until its own is made.
                    if (s == null || s.from() != read || s.argb() != colour) continue;
                } else {
                    WritableImage img = read instanceof CityMap.Drawn plan ? picture(plan, colour, pooled) : picture((DistrictPicture) read, colour, pooled);
                    s = new Streets(read, img, colour, pooled);
                    streets.put(d, s);
                    made++;
                }
            }
            if (s.picture() == null) continue;
            double[] box = f.onScreen(from[0], from[1], from[0] + CityMap.DISTRICT, from[1] + CityMap.DISTRICT);
            if (box == null) continue;
            gc.drawImage(s.picture(), box[0], box[1], box[2] - box[0], box[3] - box[1]);
            districtsTinted++;
            if (s.from() instanceof DistrictPicture) fromPictures++;
        }
        gc.setGlobalAlpha(1);
        gc.setImageSmoothing(smoothWas);
    }

    /* =====================================================================
       OVER THE MAP: THE KEY AND THE CALL-OUTS
       ===================================================================== */

    /** The traffic lens's key and The chain's call-outs, over everything the map draws of the city. */
    void over(GraphicsContext gc, MapFrame f, Game game, double[][] edge) {
        keyLines = inLines = outLines = List.of();
        keyBox = inBox = outBox = townBox = null;
        double right = f.width(), bottom = f.height() - foot;
        if (traffic && game != null) key(gc, keyLinesOf(game.getInfrastructureManager()), right, bottom);
        if (chain != null && game != null && (game != chainGame || game.getMonth() != chainMonth)) chain(game, true);     // a month on: the new month's
        if (chain != null) callouts(gc, f, edge, right, bottom);
    }

    private void key(GraphicsContext gc, List<String> lines, double right, double bottom) {
        Font head = Palette.Fonts.sansStrongFont(Palette.SIZE_CAPTION), body = Palette.Fonts.sansFont(Palette.SIZE_LABEL);
        double lh = Palette.SIZE_LABEL + 6, swatch = 10;
        double w = 0;
        for (int i = 0; i < lines.size(); i++) w = Math.max(w, widthOf(lines.get(i), i == 0 ? head : body) + (i >= 3 || i == 1 ? swatch + 6 : 0));
        w += 2 * PAD;
        double h = 2 * PAD + lines.size() * lh;
        double x = Math.rint(Math.max(left + MARGIN, (left + right) / 2 - w / 2)), y = Math.rint(bottom - MARGIN - h);
        card(gc, x, y, w, h);
        String[] tones = { null, tone, null, Palette.BAD, Palette.WARN, Palette.GOOD };
        for (int i = 0; i < lines.size(); i++) {
            double ty = y + PAD + i * lh + Palette.SIZE_LABEL;
            double tx = x + PAD;
            if (tones[i] != null) {
                gc.setFill(Color.web(tones[i]));
                gc.fillRect(tx, ty - swatch + 1, swatch, swatch);
                tx += swatch + 6;
            }
            gc.setFont(i == 0 ? head : body);
            gc.setFill(Color.web(i == 0 ? Palette.TEXT_LABEL : i == 2 ? Palette.TEXT_MUTED : Palette.TEXT));
            gc.fillText(lines.get(i), tx, ty);
        }
        keyLines = lines;
        keyBox = new double[] { x, y, w, h };
    }

    /** A call-out's lines: its head and figure, then up to CALLOUT_LINES rows, and the rest counted. */
    record Callout(String head, String figure, List<String[]> rows, String foot) {
        List<String> words() {
            List<String> out = new ArrayList<>();
            out.add(head + " " + figure + A_MONTH);
            for (String[] r : rows) out.add(r[0] + " " + r[1]);
            if (foot != null) out.add(foot);
            return out;
        }
    }

    /** What comes in: all the businesses buy abroad, and of it the goods a sector here would make - where the chain breaks - the most abroad first. */
    static Callout inOf(ChainView.Chain c) {
        List<String[]> rows = new ArrayList<>();
        List<ChainView.Break> breaks = c.breaks();
        for (int i = 0; i < Math.min(CALLOUT_LINES, breaks.size()); i++) rows.add(new String[] { breaks.get(i).name(), SectorScreen.m(breaks.get(i).abroad()) });
        int more = breaks.size() - rows.size();
        String foot = breaks.isEmpty() ? "nothing a sector here makes" : more > 0 ? "and " + more + " more a sector here would make" : "goods a sector here would make";
        return new Callout(IN_HEAD, SectorScreen.m(c.bought().abroad()), rows, foot);
    }

    /** What goes out: all the businesses sell abroad, by the sectors that sell the most of it. */
    static Callout outOf(ChainView.Chain c) {
        List<ChainView.Link> selling = new ArrayList<>();
        for (ChainView.Link l : c.links()) if (Money.toDollars(l.sold().abroad()) >= .5) selling.add(l);
        selling.sort(Comparator.comparingDouble((ChainView.Link l) -> l.sold().abroad()).reversed());
        List<String[]> rows = new ArrayList<>();
        for (int i = 0; i < Math.min(CALLOUT_LINES, selling.size()); i++) rows.add(new String[] { selling.get(i).sector().label(), SectorScreen.m(selling.get(i).sold().abroad()) });
        int more = selling.size() - rows.size();
        String foot = selling.isEmpty() ? "nothing is sold abroad" : more > 0 ? "and " + more + " more sectors" : null;
        return new Callout(OUT_HEAD, SectorScreen.m(c.sold().abroad()), rows, foot);
    }

    /** The two call-outs at the city's edge: what comes in on its west, with an arrow in, and what goes out under it, with an arrow out. */
    private void callouts(GraphicsContext gc, MapFrame f, double[][] edge, double right, double bottom) {
        double[] town = townOn(f, edge);
        if (town == null) return;
        townBox = town;
        double top = MapCards.TOP, l = left + MARGIN, r = right - MARGIN, b = bottom - MARGIN;
        Callout in = inOf(chain), out = outOf(chain);

        double[] inSize = sizeOf(in), outSize = sizeOf(out);
        double midY = (town[1] + town[3]) / 2, midX = (town[0] + town[2]) / 2;
        double ix = clamp(town[0] - ARROW - inSize[0], l, r - inSize[0]), iy = clamp(midY - inSize[1] / 2, top, b - inSize[1]);
        double ox = clamp(midX - outSize[0] / 2, l, r - outSize[0]), oy = clamp(town[3] + ARROW, top, b - outSize[1]);
        ix = Math.rint(ix);
        iy = Math.rint(iy);
        ox = Math.rint(ox);
        oy = Math.rint(oy);

        // The arrows first, the boxes over their tails: in, from the box to the town's west edge; out, from its south edge to the box.
        Color line = Color.web(Palette.TEXT_LABEL);
        double ay = clamp(midY, iy + PAD, iy + inSize[1] - PAD);
        if (town[0] - (ix + inSize[0]) >= ARROW / 2) arrow(gc, ix + inSize[0], ay, town[0] - 3, ay, line);
        double ax = clamp(midX, ox + PAD, ox + outSize[0] - PAD);
        if (oy - town[3] >= ARROW / 2) arrow(gc, ax, town[3] + 3, ax, oy, line);

        draw(gc, in, ix, iy, inSize);
        draw(gc, out, ox, oy, outSize);
        inLines = in.words();
        outLines = out.words();
        inBox = new double[] { ix, iy, inSize[0], inSize[1] };
        outBox = new double[] { ox, oy, outSize[0], outSize[1] };
    }

    /** The city's edge's box on the screen, {left, top, right, bottom}, or null where it has none. */
    private static double[] townOn(MapFrame f, double[][] edge) {
        if (edge == null || edge[0].length == 0) return null;
        double x0 = Double.MAX_VALUE, y0 = Double.MAX_VALUE, x1 = -Double.MAX_VALUE, y1 = -Double.MAX_VALUE;
        for (int i = 0; i < edge[0].length; i++) {
            x0 = Math.min(x0, Math.min(edge[0][i], edge[2][i]));
            x1 = Math.max(x1, Math.max(edge[0][i], edge[2][i]));
            y0 = Math.min(y0, Math.min(edge[1][i], edge[3][i]));
            y1 = Math.max(y1, Math.max(edge[1][i], edge[3][i]));
        }
        return new double[] { f.screenX(x0), f.screenY(y0), f.screenX(x1), f.screenY(y1) };
    }

    private static double clamp(double v, double lo, double hi) { return hi < lo ? lo : Math.max(lo, Math.min(hi, v)); }

    private static double[] sizeOf(Callout c) {
        Font head = Palette.Fonts.sansStrongFont(Palette.SIZE_BODY), body = Palette.Fonts.sansFont(Palette.SIZE_LABEL), figure = Palette.Fonts.monoFont(Palette.SIZE_LABEL);
        double w = widthOf(c.head(), head) + 16 + widthOf(c.figure(), Palette.Fonts.monoStrongFont(Palette.SIZE_BODY)) + widthOf(A_MONTH, body);
        for (String[] r : c.rows()) w = Math.max(w, widthOf(r[0], body) + 16 + widthOf(r[1], figure));
        if (c.foot() != null) w = Math.max(w, widthOf(c.foot(), body));
        int lines = 1 + c.rows().size() + (c.foot() == null ? 0 : 1);
        return new double[] { Math.ceil(w + 2 * PAD), 2 * PAD + (Palette.SIZE_BODY + 8) + (lines - 1) * (Palette.SIZE_LABEL + 7) };
    }

    private static void draw(GraphicsContext gc, Callout c, double x, double y, double[] size) {
        card(gc, x, y, size[0], size[1]);
        double right = x + size[0] - PAD, ty = y + PAD + Palette.SIZE_BODY;
        gc.setFont(Palette.Fonts.sansStrongFont(Palette.SIZE_BODY));
        gc.setFill(Color.web(Palette.TEXT));
        gc.fillText(c.head(), x + PAD, ty);
        Font fig = Palette.Fonts.monoStrongFont(Palette.SIZE_BODY), per = Palette.Fonts.sansFont(Palette.SIZE_LABEL);
        double perW = widthOf(A_MONTH, per);
        gc.setFont(fig);
        gc.fillText(c.figure(), right - perW - widthOf(c.figure(), fig), ty);
        gc.setFont(per);
        gc.setFill(Color.web(Palette.TEXT_MUTED));
        gc.fillText(A_MONTH, right - perW, ty);
        ty += Palette.SIZE_BODY + 8 - 7;
        Font body = Palette.Fonts.sansFont(Palette.SIZE_LABEL), mono = Palette.Fonts.monoFont(Palette.SIZE_LABEL);
        for (String[] r : c.rows()) {
            ty += Palette.SIZE_LABEL + 7;
            gc.setFont(body);
            gc.setFill(Color.web(Palette.TEXT_LABEL));
            gc.fillText(r[0], x + PAD, ty);
            gc.setFont(mono);
            gc.setFill(Color.web(Palette.TEXT));
            gc.fillText(r[1], right - widthOf(r[1], mono), ty);
        }
        if (c.foot() != null) {
            ty += Palette.SIZE_LABEL + 7;
            gc.setFont(body);
            gc.setFill(Color.web(Palette.TEXT_MUTED));
            gc.fillText(c.foot(), x + PAD, ty);
        }
    }

    /** A box in the map's cards' look (MapCards): the raised ground, its edge, rounded. */
    private static void card(GraphicsContext gc, double x, double y, double w, double h) {
        gc.setFill(Color.web(Palette.RAISED, 0.96));
        gc.fillRoundRect(x, y, w, h, 14, 14);
        gc.setStroke(Color.web(Palette.EDGE));
        gc.setLineWidth(1);
        gc.strokeRoundRect(x + .5, y + .5, w - 1, h - 1, 14, 14);
    }

    /** An arrow from one point to another, its head at the second. */
    private static void arrow(GraphicsContext gc, double x0, double y0, double x1, double y1, Color colour) {
        gc.setStroke(colour);
        gc.setFill(colour);
        gc.setLineWidth(2);
        gc.strokeLine(x0, y0, x1, y1);
        double a = Math.atan2(y1 - y0, x1 - x0), s = 7;
        gc.fillPolygon(new double[] { x1, x1 - s * Math.cos(a - .45), x1 - s * Math.cos(a + .45) },
                new double[] { y1, y1 - s * Math.sin(a - .45), y1 - s * Math.sin(a + .45) }, 3);
    }

    /* ----- words measured, once each ----- */

    private static final Map<String, Double> WIDTHS = new HashMap<>();
    private static final Text PROBE = new Text();

    private static double widthOf(String words, Font font) {
        String key = font.getName() + "|" + font.getSize() + "|" + words;
        Double w = WIDTHS.get(key);
        if (w != null) return w;
        if (WIDTHS.size() > 4_000) WIDTHS.clear();
        PROBE.setFont(font);
        PROBE.setText(words);
        double got = PROBE.getLayoutBounds().getWidth();
        WIDTHS.put(key, got);
        return got;
    }
}
