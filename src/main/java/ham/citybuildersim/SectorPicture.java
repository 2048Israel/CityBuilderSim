package ham.citybuildersim;

import ham.citybuildersim.IndustryPicture.Cell;
import ham.citybuildersim.IndustryPicture.Icon;
import ham.citybuildersim.IndustryPicture.Mark;
import ham.citybuildersim.IndustryPicture.Picture;
import ham.citybuildersim.IndustryPicture.Row;
import ham.citybuildersim.IndustryPicture.Segment;
import ham.citybuildersim.IndustryView.Origin;
import ham.citybuildersim.IndustryView.Part;
import ham.citybuildersim.RefineryView.Align;
import ham.citybuildersim.RefineryView.Box;
import ham.citybuildersim.RefineryView.Face;
import ham.citybuildersim.RefineryView.Line;
import ham.citybuildersim.RefineryView.Outline;
import ham.citybuildersim.RefineryView.Place;
import ham.citybuildersim.RefineryView.Ribbon;
import ham.citybuildersim.RefineryView.Words;
import ham.citybuildersim.SectorView.Band;
import ham.citybuildersim.SectorView.Band.Kind;
import ham.citybuildersim.SectorView.Feed;
import ham.citybuildersim.SectorView.Form;
import ham.citybuildersim.SectorView.Held;
import ham.citybuildersim.SectorView.Product;
import ham.citybuildersim.SectorView.View;
import ham.citybuildersim.SectorView.Works;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Every other sector's month laid out as a picture, to scale (UX25): what it bought and from whom at the left, one block for
 * each kind of its works with its run and the gate one more would fail, the tank of what it made under its sector's roof, and who
 * took it at the right - every ribbon one scale in the sector's own measure, tonnes for the seven that make things and dollars
 * for the seven whose goods share no unit - and the strip of cells under it. It returns IndustryPicture's own Picture, so one
 * painter draws both.
 *
 * WHY. SectorScreen.flowCard drew these fourteen sectors as columns of rows with chevrons, and UX24's SectorFlow.sankey as one
 * money Sankey with a single block for the plant: no works, no seller, no buyer, no store, no gate. Jerus, 2 December, of Iron &
 * Steel's Operations: "You know i also meant this right?", then "Yes full every sector". SectorView holds each sector's figures
 * (the steelworks' level of detail) and this lays them out, as IndustryPicture does for the nine and RefineryView for the refinery,
 * so that SectorPictureCheck can hold the scale where a harness reads it and not by eye.
 *
 * THE FLOW, TRACED (flows()). Every ribbon is one of SectorView's figures: a feed's part (by seller, by the world, by the store)
 * split over the kinds that used the good, and over the fleet and the store where it did not go into a recipe; a kind's recipe at
 * its run into its good's band in the tank; a band's takers, the world's hatched; and the bands that close each works and each good
 * (the recipe's gain and loss, the store, the idle, in money the added value) drawn outlined, so that every block foots. In money
 * each kind carries SectorView.share() of the sector's money. A negative money part (Construction's material escalation) runs the
 * other way - back out of the works through the tank's "paid back" band to its party, or in from a buyer - and is never a negative
 * height.
 *
 * THE SCALE is the largest at which every column fits, each ribbon at least Sankey.MIN_PX thick (its figure untouched, and counted
 * in hairlines()). A picture whose columns have no room left for ribbons at its height is made taller, never empty.
 *
 * Pure: it reads a View (and the Game for the parties' names) and builds nothing in the city.
 */
public final class SectorPicture {

    private SectorPicture() { }

    /* =====================================================================
       THE KEYS AND THE DIALS
       ===================================================================== */

    /** The most kinds of works drawn as blocks of their own; the rest are one block, "+n more kinds". */
    public static final int WORKS_MOST = 6;

    /** The works' small nodes at the foot of their column: the fleet's diesel and vans, a feed bought past what the recipe took ("Into the store"), a sale out of last month's store. */
    public static final String FLEET = "fleet", INTO_STORE = "into-pantry", FROM_STORE = "from-store";

    /** The parties a node can stand for besides a sector's key, the households and the city. */
    public static final String WORLD = "WORLD", NONE = "NONE", STORE = "STORE", CAPTIVE = "CAPTIVE", GAIN = "GAIN", ADDED = "ADDED", SHORT = "SHORT";

    /** The tank's closing bands: the recipe's loss, the idle recipe, money paid back on an input, the inputs past the sales. */
    public static final String LOSS = "LOSS", IDLE = "IDLE", BACK = "BACK";

    /** The block of the kinds past WORKS_MOST, and the one block of a sector with flows and no template. */
    public static final String MORE = "more", SECTOR = "sector";

    /** The least a ribbon is worth drawing: a kilogram, and a cent (rounding dust is not a part). */
    static final double DUST_TONNES = 1e-3, DUST_MONEY = SectorView.CENT;

    /** The gap between the sources and between the takers (labels are spread apart over it), and over a small node: its name and its figure. */
    static final double PARTY_GAP = 12, SMALL_GAP = 32;

    /** The room a column must keep for its ribbons once its gaps and its least are spent, else the picture is made taller. */
    static final double SPARE = 120;

    /** The room a taker's figure has at the right of its name (wider than IndustryPicture's 56: "0.02 vans"). */
    static final double FIGURE_SLOT = 72;

    /** A works' fill to its run. */
    static final String RUN_FILL = "#27456b";

    /** The opacity of an outlined ribbon (a closing band) and of a dashed one (no party recorded). */
    static final double OUTLINE_OPACITY = .14, DASH_OPACITY = .3;

    /** The pieces a dashed ribbon's edge is cut into: every other one is drawn. */
    static final int DASHES = 24;

    /** A service or a work row's colour: the picture's quiet text. */
    static final String NEUTRAL = RefineryView.TEXT_3;

    /* =====================================================================
       THE FLOW, TRACED
       ===================================================================== */

    /** How a ribbon is drawn: plain, hatched (the world's), dashed (no party recorded), outlined (a closing band), or out of / into the store. */
    enum Style { SOLID, HATCHED, DASHED, OUTLINED, STORED }

    /**
     * One ribbon before it is laid out.
     *
     * @param from  the node it leaves ("source:Agriculture", "works:14", "band:MEAT", "from-store")
     * @param to    the node it reaches
     * @param good  its good, or null for a service, a work row or a closing band
     * @param what  its words: the good's name, the service's, the closing band's
     * @param units in its good's own unit (a service's: its money)
     * @param drawn in the picture's measure: tonnes, or thousands of money
     * @param money its money, thousands; 0 where the model has none for it
     */
    record Flow(String from, String to, Good good, String what, double units, double drawn, double money, Style style, String colour) { }

    /** A block of the works' column: one kind, a kind past WORKS_MOST ("+n more kinds"), or a sector's one block with no template. */
    record Block(String key, List<Works> kinds) {
        long standing() { long n = 0; for (Works w : kinds) n += w.standing(); return n; }
        long onSite() { long n = 0; for (Works w : kinds) n += w.onSite(); return n; }
        Works first() { return kinds.get(0); }
    }

    /** A sector or party key's place in a column: the sectors in Sectors.KEYS' order, the households, the city, then any other party. */
    static int partyRank(String who) {
        for (int i = 0; i < Sectors.KEYS.length; i++) if (Sectors.KEYS[i].equals(who)) return i;
        int n = Sectors.KEYS.length;
        if (Trade.HOUSEHOLDS.equals(who)) return n;
        if (Trade.CITY.equals(who)) return n + 1;
        return n + 2;
    }

    /** Where a part stands as a source or a taker: its party's key, NONE for a part no one is recorded for, WORLD, CAPTIVE or STORE. */
    static String partyOf(Part p) {
        return switch (p.origin()) {
            case WORLD -> WORLD;
            case CAPTIVE -> CAPTIVE;
            case STORE -> STORE;
            default -> p.party() == null ? NONE : p.party();
        };
    }

    /** How the ribbons of a party are drawn: the world's hatched, no one's dashed, the store's pale. */
    static Style styleOf(String who) {
        return switch (who) {
            case WORLD -> Style.HATCHED;
            case NONE -> Style.DASHED;
            case STORE -> Style.STORED;
            default -> Style.SOLID;
        };
    }

    /** A good's colour; a service or a work row's the picture's quiet one. */
    static String colourOf(Good g) {
        return g == null ? NEUTRAL : IndustryView.colour(g);
    }

    /** The kinds of works drawn, as blocks: each built kind, in the sector's order, the smallest past WORKS_MOST one block. */
    static List<Block> blocks(View v) {
        List<Works> built = new ArrayList<>();
        for (Works w : v.works()) if (w.built()) built.add(w);
        List<Block> out = new ArrayList<>();
        if (built.size() <= WORKS_MOST) {
            for (Works w : built) out.add(new Block(worksKey(w.template()), List.of(w)));
            return out;
        }
        List<Works> bySize = new ArrayList<>(built);
        bySize.sort(Comparator.comparingDouble((Works w) -> -Math.max(v.worksIn(w), v.worksOut(w))));
        List<Works> kept = new ArrayList<>(bySize.subList(0, WORKS_MOST)), rest = new ArrayList<>(bySize.subList(WORKS_MOST, bySize.size()));
        for (Works w : built) if (kept.contains(w)) out.add(new Block(worksKey(w.template()), List.of(w)));
        out.add(new Block("works:" + MORE, rest));
        return out;
    }

    /** A works' node key: "works:<template id>", "works:sector" for the block with no template. */
    public static String worksKey(BuildingsTemplate t) {
        return t == null ? "works:" + SECTOR : "works:" + t.getId();
    }

    /** The key of the block a kind is drawn in. */
    static String blockOf(List<Block> blocks, Works w) {
        for (Block b : blocks) for (Works k : b.kinds()) if (k == w) return b.key();
        return null;
    }

    /** A band's node key in the tank: "band:<good name>", a work row's name, or LOSS, IDLE, BACK, SHORT. */
    public static String bandKey(Good g, String name) {
        return "band:" + (g != null ? g.name() : name);
    }

    /** The ribbons of a month, in the order they are drawn and tipped (deterministic); empty with nothing to draw. */
    static List<Flow> flows(View v) {
        List<Flow> out = new ArrayList<>();
        if (v == null || !v.drawn()) return out;
        List<Block> blocks = blocks(v);
        if (blocks.isEmpty()) return out;
        if (v.form() == Form.GOODS) goodsFlows(v, blocks, out); else moneyFlows(v, blocks, out);
        return out;
    }

    /** Adds one ribbon if it is more than dust. */
    private static void add(List<Flow> out, String from, String to, Good g, String what, double units, double drawn, double money, Style style,
                            String colour, boolean goods) {
        if (!(drawn > (goods ? DUST_TONNES : DUST_MONEY))) return;
        out.add(new Flow(from, to, g, what, units, drawn, money, style, colour));
    }

    /** A good's name in words. */
    static String lower(Good g) {
        return g.label().toLowerCase(Locale.ROOT);
    }

    /** The "Into the store" band of a product (what it made past what it sold), among a good's closing bands; null if it has none. */
    static Band productStore(View v, Good g) {
        Product pr = v.product(g);
        if (pr == null || !(pr.intoStore() > 0)) return null;
        double want = pr.intoStore() * g.tonnesPerUnit();
        for (Band b : v.bandsOf(g)) if (b.kind() == Kind.STORE && !b.in() && Math.abs(b.amount() - want) <= 1e-9 * Math.max(1, want)) return b;
        return null;
    }

    /** The goods' picture: the recipes in tonnes, each good closed with its store, the fleet and the recipe's gain and loss. */
    private static void goodsFlows(View v, List<Block> blocks, List<Flow> out) {
        // The feeds: each part split over the kinds that used the good, the fleet's and the store's.
        for (Feed f : v.feeds()) {
            Good g = f.good();
            if (g == null || !(g.tonnesPerUnit() > 0)) continue;
            double tpu = g.tonnesPerUnit();
            Map<String, Double> dest = new LinkedHashMap<>();
            for (Block b : blocks) {
                double u = 0;
                for (Works w : b.kinds()) u += w.uses().getOrDefault(g, 0.0);
                if (u * tpu > 0) dest.put(b.key(), u * tpu);
            }
            Band kept = productStore(v, g);
            for (Band b : v.bandsOf(g)) {
                if (b.kind() == Kind.FLEET) dest.merge(FLEET, b.amount(), Double::sum);
                else if (b.kind() == Kind.STORE && !b.in() && b != kept) dest.merge(INTO_STORE, b.amount(), Double::sum);
            }
            double total = 0;
            for (double d : dest.values()) total += d;
            for (Part p : f.parts()) {
                double d = v.feedDrawn(f, p);
                if (!(d > 0)) continue;
                String who = partyOf(p);
                if (!(total > 0)) {
                    add(out, "source:" + who, INTO_STORE, g, lower(g), p.units(), d, f.moneyOf(p), styleOf(who), colourOf(g), true);
                    continue;
                }
                for (Map.Entry<String, Double> e : dest.entrySet()) {
                    double share = e.getValue() / total;
                    add(out, "source:" + who, e.getKey(), g, lower(g), p.units() * share, d * share, f.moneyOf(p) * share, styleOf(who), colourOf(g), true);
                }
            }
        }
        // The recipe's gain and loss, a kind's own.
        for (Band b : v.closing()) {
            if (b.kind() != Kind.RECIPE || b.works() == null) continue;
            String key = blockOf(blocks, b.works());
            if (key == null) continue;
            if (b.in()) add(out, "source:" + GAIN, key, null, b.label(), b.amount(), b.amount(), 0, Style.OUTLINED, NEUTRAL, true);
            else add(out, key, "band:" + LOSS, null, b.label(), b.amount(), b.amount(), 0, Style.OUTLINED, NEUTRAL, true);
        }
        // The products: each kind's make into its band (less the idle), the store's, and the band's takers.
        for (Product pr : v.products()) {
            Good g = pr.good();
            if (g == null || !(g.tonnesPerUnit() > 0)) continue;
            double tpu = g.tonnesPerUnit();
            String band = bandKey(g, pr.name());
            double idleOut = 0, idleIn = 0;
            for (Band b : v.bandsOf(g)) {
                if (b.kind() != Kind.IDLE) continue;
                if (b.in()) idleIn += b.amount(); else idleOut += b.amount();
            }
            double makes = 0;
            for (Block b : blocks) for (Works w : b.kinds()) makes += w.makes().getOrDefault(g, 0.0) * tpu;
            for (Block b : blocks) {
                double m = 0;
                for (Works w : b.kinds()) m += w.makes().getOrDefault(g, 0.0) * tpu;
                if (!(m > 0)) continue;
                double idle = makes > 0 ? idleOut * m / makes : 0;
                add(out, b.key(), band, g, lower(g), (m - idle) / tpu, m - idle, 0, Style.SOLID, colourOf(g), true);
                add(out, b.key(), "band:" + IDLE, g, "idle " + lower(g), idle / tpu, idle, 0, Style.OUTLINED, NEUTRAL, true);
            }
            if (idleIn > 0) {
                // What was made past the recipe came out of the kinds that make it, by what each makes, else by what stands.
                double weight = 0;
                for (Block b : blocks) weight += makes > 0 ? kindsMake(b, g) : b.standing();
                for (Block b : blocks) {
                    double w = makes > 0 ? kindsMake(b, g) : b.standing();
                    if (!(w > 0) || !(weight > 0)) continue;
                    double a = idleIn * w / weight;
                    add(out, "source:" + GAIN, b.key(), g, "made past the recipe", a / tpu, a, 0, Style.OUTLINED, NEUTRAL, true);
                    add(out, b.key(), band, g, lower(g), a / tpu, a, 0, Style.SOLID, colourOf(g), true);
                }
            }
            for (Band b : v.bandsOf(g)) {
                if (b.kind() == Kind.STORE && b.in()) add(out, FROM_STORE, band, g, lower(g), b.amount() / tpu, b.amount(), 0, Style.STORED, colourOf(g), true);
            }
            for (Part t : pr.takers()) {
                String who = partyOf(t);
                add(out, band, "taker:" + who, g, lower(g), t.units(), v.takerDrawn(pr, t), pr.moneyOf(t), styleOf(who), colourOf(g), true);
            }
            Band into = productStore(v, g);
            if (into != null) add(out, band, "taker:" + STORE, g, lower(g), into.amount() / tpu, into.amount(), 0, Style.STORED, colourOf(g), true);
        }
    }

    /** The tonnes a block makes of a good, at the run. */
    private static double kindsMake(Block b, Good g) {
        double m = 0;
        for (Works w : b.kinds()) m += w.makes().getOrDefault(g, 0.0) * g.tonnesPerUnit();
        return m;
    }

    /** The money picture: each kind carries SectorView.share() of every feed and every product; the added value closes each kind. */
    private static void moneyFlows(View v, List<Block> blocks, List<Flow> out) {
        double[] share = new double[blocks.size()];
        for (int i = 0; i < share.length; i++) {
            for (Works w : blocks.get(i).kinds()) share[i] += v.share(w);
        }
        for (Feed f : v.feeds()) {
            Good g = f.good();
            for (Part p : f.parts()) {
                double d = v.feedDrawn(f, p);
                String who = partyOf(p);
                for (int i = 0; i < share.length; i++) {
                    double s = Math.abs(d) * share[i];
                    String what = g == null ? f.name() : lower(g);
                    if (d > 0) add(out, "source:" + who, blocks.get(i).key(), g, what, p.units() * share[i], s, s, styleOf(who), colourOf(g), false);
                    else if (d < 0) add(out, blocks.get(i).key(), "band:" + BACK, g, what, p.units() * share[i], s, s, Style.OUTLINED, NEUTRAL, false);
                }
                if (d < 0) {
                    double s = -d;
                    add(out, "band:" + BACK, "taker:" + who, g, g == null ? f.name() : lower(g), p.units(), s, s, styleOf(who), colourOf(g), false);
                }
            }
        }
        for (Product pr : v.products()) {
            Good g = pr.good();
            String band = bandKey(g, pr.name()), what = g == null ? pr.name() : lower(g);
            double positive = 0;
            for (Part t : pr.takers()) {
                double d = v.takerDrawn(pr, t);
                if (d > 0) positive += d;
                else if (d < 0) {
                    for (int i = 0; i < share.length; i++) {
                        double s = -d * share[i];
                        add(out, "source:" + partyOf(t), blocks.get(i).key(), g, what, t.units() * share[i], s, s, Style.OUTLINED, NEUTRAL, false);
                    }
                }
            }
            for (int i = 0; i < share.length; i++) {
                add(out, blocks.get(i).key(), band, g, what, pr.units() * share[i], positive * share[i], positive * share[i], Style.SOLID, colourOf(g), false);
            }
            for (Part t : pr.takers()) {
                String who = partyOf(t);
                double d = v.takerDrawn(pr, t);
                add(out, band, "taker:" + who, g, what, t.units(), d, d, styleOf(who), colourOf(g), false);
            }
        }
        for (Band b : v.closing()) {
            if (b.kind() != Kind.ADDED || b.works() == null) continue;
            String key = blockOf(blocks, b.works());
            if (key == null) continue;
            if (b.in()) add(out, "source:" + ADDED, key, null, "Added here", b.amount(), b.amount(), b.amount(), Style.OUTLINED, NEUTRAL, false);
            else add(out, key, "band:" + SHORT, null, SectorFlow.SHORTFALL, b.amount(), b.amount(), b.amount(), Style.OUTLINED, NEUTRAL, false);
        }
        // What the inputs came to past the sales runs on through the tank to its taker.
        double short_ = 0;
        for (Flow f : out) if (f.to().equals("band:" + SHORT)) short_ += f.drawn();
        add(out, "band:" + SHORT, "taker:" + SHORT, null, SectorFlow.SHORTFALL, short_, short_, short_, Style.OUTLINED, NEUTRAL, false);
    }

    /* =====================================================================
       THE PICTURE

       Four columns, left to right: the sources, one node for each seller (a
       sector, the households, the city) and one each for the world's imports
       (hatched), no seller recorded (dashed), the store's draw, the recipes'
       gain and in money the added value (outlined); the works, a block for
       each kind and at the foot the small nodes (the fleet, a feed bought
       past the recipe, a sale out of last month's store); the tank, a band
       for each product under the sector's roof and at its foot the closing
       bands (outlined); and the takers. Every ribbon is its quantity times
       one scale, the largest at which every column fits, and runs from a
       node's right edge to the next column's left edge.
       ===================================================================== */

    /** A node while the picture is laid out: its key, the gap over it, the least it is drawn, the ribbons into and out of it, and where it stands. */
    private static final class N {
        final String key;
        double gap;
        final double least;
        final List<Flow> in = new ArrayList<>(), out = new ArrayList<>();
        double x, y, w, h, inAt, outAt;
        N(String key, double gap, double least) {
            this.key = key;
            this.gap = gap;
            this.least = least;
        }
        double right() { return x + w; }
    }

    /** A node by its key, made with the gap its column leaves over it. */
    private static N node(Map<String, N> nodes, String key) {
        return nodes.computeIfAbsent(key, k -> new N(k, k.startsWith("band:") ? 0
                : k.equals(FLEET) || k.equals(INTO_STORE) || k.equals(FROM_STORE) ? SMALL_GAP
                : k.startsWith("works:") ? IndustryPicture.UNIT_GAP : PARTY_GAP, IndustryPicture.LEAST_NODE));
    }

    /** A node as tall as the thicker of its two sides: every ribbon at least Sankey.MIN_PX, the node at least its least. */
    private static double heightOf(N n, double k) {
        double a = 0, b = 0;
        for (Flow f : n.in) a += Math.max(f.drawn() * k, Sankey.MIN_PX);
        for (Flow f : n.out) b += Math.max(f.drawn() * k, Sankey.MIN_PX);
        return Math.max(n.least, Math.max(a, b));
    }

    /** A column's height at a scale: its gaps and its nodes. */
    private static double columnHeight(List<N> column, double k) {
        double t = 0;
        for (N n : column) t += n.gap + heightOf(n, k);
        return t;
    }

    /** Whether every column fits its room at a scale. */
    private static boolean fits(List<List<N>> columns, double[] rooms, double k) {
        for (int i = 0; i < columns.size(); i++) if (columnHeight(columns.get(i), k) > rooms[i] + 1e-9) return false;
        return true;
    }

    /** A column's nodes stacked from the top, centred on `mid`. */
    private static void stack(List<N> column, double x, double w, double mid) {
        double total = 0;
        for (N n : column) total += n.gap + n.h;
        double y = mid - total / 2;
        for (N n : column) {
            y += n.gap;
            n.x = x;
            n.w = w;
            n.y = y;
            n.inAt = y;
            n.outAt = y;
            y += n.h;
        }
    }

    /** A source's place in its column: the sectors in Sectors.KEYS' order, the households, the city, then no seller, its own works, the store, the world, the recipes' gain, the added value. */
    static int sourceRank(String key) {
        String who = key.substring("source:".length());
        return switch (who) {
            case NONE -> 100;
            case CAPTIVE -> 101;
            case STORE -> 102;
            case WORLD -> 103;
            case GAIN -> 104;
            case ADDED -> 105;
            default -> partyRank(who);
        };
    }

    /** A taker's place: the parties as the sources', then no buyer, its own works, the world, the store, the inputs past its sales. */
    static int takerRank(String key) {
        String who = key.substring("taker:".length());
        return switch (who) {
            case NONE -> 100;
            case CAPTIVE -> 101;
            case WORLD -> 102;
            case STORE -> 103;
            case SHORT -> 104;
            default -> partyRank(who);
        };
    }

    /** The nodes of one column, those whose keys start with the prefix, in a rank's order. */
    private static List<N> column(Map<String, N> nodes, String prefix, java.util.function.ToIntFunction<String> rank) {
        List<N> out = new ArrayList<>();
        for (N n : nodes.values()) if (n.key.startsWith(prefix)) out.add(n);
        out.sort(Comparator.comparingInt(n -> rank.applyAsInt(n.key)));
        if (!out.isEmpty()) out.get(0).gap = 0;
        return out;
    }

    /** The picture of `v` at a width and a height (pure); empty when there is no month to draw. The height is the least: a picture whose columns would leave its ribbons no room is made taller. `game` names the parties. */
    public static Picture picture(Game game, View v, double width, double height) {
        List<Ribbon> ribbons = new ArrayList<>();
        List<Box> boxes = new ArrayList<>();
        List<Outline> outlines = new ArrayList<>();
        List<Line> lines = new ArrayList<>();
        List<Mark> marks = new ArrayList<>();
        List<Words> words = new ArrayList<>();
        List<Place> places = new ArrayList<>();
        String unit = v == null ? "t" : v.unit();
        Picture none = new Picture(width, height, 0, unit, ribbons, boxes, outlines, lines, marks, words, places);
        if (v == null || !v.drawn()) return none;
        List<Flow> flows = flows(v);
        if (flows.isEmpty()) return none;
        boolean goods = v.form() == Form.GOODS;
        List<Block> blocks = blocks(v);

        /* ----- the nodes, by column ----- */
        Map<String, N> nodes = new LinkedHashMap<>();
        for (Block b : blocks) nodes.put(b.key(), new N(b.key(), IndustryPicture.UNIT_GAP, b.standing() > 0 ? IndustryPicture.LEAST_NODE : IndustryPicture.ON_SITE_NODE));
        for (Flow f : flows) {
            node(nodes, f.from()).out.add(f);
            node(nodes, f.to()).in.add(f);
        }
        List<N> sources = column(nodes, "source:", SectorPicture::sourceRank);
        List<N> takers = column(nodes, "taker:", SectorPicture::takerRank);
        List<N> works = new ArrayList<>();
        for (Block b : blocks) works.add(nodes.get(b.key()));
        for (String small : new String[] { FLEET, INTO_STORE, FROM_STORE }) if (nodes.containsKey(small)) works.add(nodes.get(small));
        Map<String, Product> byBand = new LinkedHashMap<>();
        List<N> tank = new ArrayList<>();
        for (Product p : v.products()) {
            String key = bandKey(p.good(), p.name());
            byBand.put(key, p);
            if (nodes.containsKey(key)) tank.add(nodes.get(key));
        }
        for (String closing : new String[] { LOSS, IDLE, BACK, SHORT }) if (nodes.containsKey("band:" + closing)) tank.add(nodes.get("band:" + closing));

        /* ----- the height: the columns' own room, then what the labels need ----- */
        double fixed = Math.max(Math.max(columnHeight(sources, 0), columnHeight(works, 0)), columnHeight(takers, 0));
        double tankFixed = columnHeight(tank, 0) + IndustryPicture.ROOF_ROOM + IndustryPicture.FOOT_ROOM;
        double hgt = Math.max(height, IndustryPicture.TOP + 2 * IndustryPicture.PAD + SPARE + Math.max(fixed, tankFixed));
        hgt = Math.max(hgt, IndustryPicture.TOP + 26 + sources.size() * IndustryPicture.SOURCE_SPACING);
        hgt = Math.max(hgt, IndustryPicture.TOP + 32 + takers.size() * IndustryPicture.LABEL_SPACING);

        /* ----- one scale: the largest at which every column fits ----- */
        double usable = hgt - IndustryPicture.TOP - 2 * IndustryPicture.PAD;
        List<List<N>> columns = List.of(sources, works, tank, takers);
        double[] rooms = { usable, usable, usable - IndustryPicture.ROOF_ROOM - IndustryPicture.FOOT_ROOM, usable };
        double lo = 0, hi = 1e-9;
        while (fits(columns, rooms, hi) && hi < 1e15) {
            lo = hi;
            hi *= 2;
        }
        for (int i = 0; i < 80; i++) {
            double m = (lo + hi) / 2;
            if (fits(columns, rooms, m)) lo = m; else hi = m;
        }
        double k = lo;
        if (!(k > 0) || !Double.isFinite(k)) return none;
        for (N n : nodes.values()) n.h = heightOf(n, k);

        /* ----- where each column stands ----- */
        double w = Math.max(IndustryPicture.LEAST_WIDTH, width);
        double xSrc = IndustryPicture.SOURCE_ZONE, srcRight = xSrc + IndustryPicture.SOURCE_W, xBuy = w - IndustryPicture.BUYER_ZONE;
        double xTank = xBuy - IndustryPicture.TANK_TO_TAKERS - IndustryPicture.TANK_W;
        double firstLeft = srcRight + IndustryPicture.FIRST_RANK_GAP, lastLeft = xTank - IndustryPicture.LAST_RANK_ROOM - IndustryPicture.UNIT_W;
        double xWorks = (firstLeft + lastLeft) / 2;
        double mid = IndustryPicture.TOP + (hgt - IndustryPicture.TOP) / 2;
        double tankMid = IndustryPicture.TOP + IndustryPicture.ROOF_ROOM
                + (hgt - IndustryPicture.TOP - IndustryPicture.ROOF_ROOM - IndustryPicture.FOOT_ROOM) / 2;
        stack(sources, xSrc, IndustryPicture.SOURCE_W, mid);
        stack(works, xWorks, IndustryPicture.UNIT_W, mid);
        stack(tank, xTank, IndustryPicture.TANK_W, tankMid);
        stack(takers, xBuy, IndustryPicture.BUYER_W, mid);
        for (N n : nodes.values()) places.add(new Place(n.key, n.x, n.y, n.w, n.h));

        /* ----- the ribbons, each from its node's right edge to the next column's left, in the order of the other end ----- */
        Map<Flow, double[]> at = new IdentityHashMap<>();
        List<Flow> leaving = new ArrayList<>(flows);
        leaving.sort(Comparator.comparingDouble((Flow f) -> nodes.get(f.to()).y).thenComparingDouble(f -> nodes.get(f.to()).x));
        for (Flow f : leaving) {
            N a = nodes.get(f.from());
            double[] p = { a.outAt, 0, Math.max(f.drawn() * k, Sankey.MIN_PX) };
            a.outAt += p[2];
            at.put(f, p);
        }
        List<Flow> arriving = new ArrayList<>(flows);
        arriving.sort(Comparator.comparingDouble((Flow f) -> nodes.get(f.from()).y).thenComparingDouble(f -> nodes.get(f.from()).x));
        for (Flow f : arriving) {
            N b = nodes.get(f.to());
            double[] p = at.get(f);
            p[1] = b.inAt;
            b.inAt += p[2];
        }
        for (Flow f : flows) {
            N a = nodes.get(f.from()), b = nodes.get(f.to());
            double[] p = at.get(f);
            double h = p[2];
            boolean hatched = f.style() == Style.HATCHED, outlined = f.style() == Style.OUTLINED;
            double op = hatched ? IndustryPicture.HATCHED : outlined ? OUTLINE_OPACITY : f.style() == Style.DASHED ? DASH_OPACITY
                    : f.style() == Style.STORED ? IndustryPicture.RIBBON * .7 : IndustryPicture.RIBBON;
            ribbons.add(new Ribbon(a.right(), p[0], p[0] + h, b.x, p[1], p[1] + h, f.colour(), f.colour(), op, hatched));
            if (outlined) outlines.add(new Outline(edges(a.right(), p[0], p[0] + h, b.x, p[1], p[1] + h), null, 1, NEUTRAL));
            if (f.style() == Style.DASHED) dashed(lines, a.right(), p[0], p[0] + h, b.x, p[1], p[1] + h, f.colour());
            // ...the bar of a source or a taker is its ribbons' ends, each in its colour.
            if (outlined) continue;
            double bar = hatched ? 1 : f.style() == Style.DASHED ? .5 : f.style() == Style.STORED ? .6 : 1;
            if (f.from().startsWith("source:")) {
                boxes.add(new Box(a.x, p[0], a.w, h, f.colour(), bar, hatched ? f.colour() : null, false, hatched, 0, null));
            }
            if (f.to().startsWith("taker:")) {
                boxes.add(new Box(b.x, p[1], b.w, h, f.colour(), bar, hatched ? f.colour() : null, false, hatched, 0, null));
            }
        }

        /* ----- the headings and the line of power ----- */
        double bought = 0, added = 0, madeAll = 0, lostAll = 0;
        for (N n : sources) {
            for (Flow f : n.out) {
                if (n.key.equals("source:" + GAIN) || n.key.equals("source:" + ADDED)) added += f.drawn(); else bought += f.drawn();
            }
        }
        for (N n : tank) {
            double in = 0;
            for (Flow f : n.in) in += f.drawn();
            if (n.key.equals("band:" + LOSS)) lostAll += in;
            else if (byBand.containsKey(n.key)) madeAll += Math.max(in, sumDrawn(n.out));
        }
        String inWords = measure(v, bought) + " bought" + (added > 0 ? " · " + measure(v, added)
                + (goods ? " the recipes add" : " added here") : "");
        words.add(new Words("IN", 8, IndustryPicture.HEAD_Y, Face.SANS_STRONG, 9.5, RefineryView.TEXT_3, Align.START, srcRight - 8, false));
        words.add(new Words(inWords, 8, IndustryPicture.SUB_Y, Face.SANS, 10, RefineryView.TEXT_2, Align.START, xWorks - 16, false));
        words.add(new Words(worksHead(v), xWorks, IndustryPicture.HEAD_Y, Face.SANS_STRONG, 9.5, RefineryView.TEXT_3, Align.START, xTank - xWorks - 8, false));
        long made = byBand.keySet().stream().filter(nodes::containsKey).count();
        String madeHead = measure(v, madeAll) + " · " + made + (made == 1 ? " product" : " products");
        String lostWords = lostAll > 0 ? " · " + measure(v, lostAll) + " lost" : "";
        words.add(new Words(goods ? "WHAT IT MADE" : "WHAT IT SOLD", xTank + IndustryPicture.TANK_W / 2, IndustryPicture.HEAD_Y, Face.SANS_STRONG, 9.5,
                RefineryView.TEXT_3, Align.MIDDLE, IndustryPicture.TANK_W + 60, false));
        words.add(new Words(fitOne(IndustryPicture.TANK_W + 60, Face.SANS, 10, madeHead + lostWords + (lostAll > 0 ? " in the recipes" : ""), madeHead + lostWords, madeHead), xTank + IndustryPicture.TANK_W / 2, IndustryPicture.SUB_Y,
                Face.SANS, 10, RefineryView.TEXT_2, Align.MIDDLE, IndustryPicture.TANK_W + 60, false));
        words.add(new Words("WHO TOOK IT", xBuy, IndustryPicture.HEAD_Y, Face.SANS_STRONG, 9.5, RefineryView.TEXT_3, Align.START, w - xBuy, false));
        String powerLine = IndustryView.powerWords(v.power());
        double powerX = Math.min(xTank - 24, w - 4 - IndustryPicture.widthOf(Words.run(powerLine, Face.SANS, 9.5, "")) - 18);
        if (v.power().made() > 0 || v.power().drawn() > 0) {
            marks.add(new Mark(Icon.POWER, null, powerX, IndustryPicture.NOTE_Y - 11, 14, IndustryView.POWER));
            words.add(new Words(powerLine, powerX + 18, IndustryPicture.NOTE_Y, Face.SANS, 9.5, RefineryView.TEXT_2, Align.START, w - powerX - 18, false));
        }

        /* ----- the sources: their bars' tips and edges, their labels spread apart ----- */
        double[] sat = new double[sources.size()];
        for (int i = 0; i < sat.length; i++) sat[i] = sources.get(i).y + sources.get(i).h / 2;
        RefineryView.spread(sat, IndustryPicture.SOURCE_SPACING, IndustryPicture.TOP + 12, hgt - 14);
        for (int i = 0; i < sources.size(); i++) {
            N n = sources.get(i);
            String who = n.key.substring("source:".length());
            boolean closing = who.equals(GAIN) || who.equals(ADDED), hot = who.equals(WORLD);
            boxes.add(new Box(n.x, n.y, n.w, n.h, null, 1, closing ? NEUTRAL : who.equals(NONE) ? RefineryView.IMPORT_EDGE : null, who.equals(NONE),
                    false, 1.5, nodeTip(game, v, n, true)));
            double cy = n.y + n.h / 2, t = sat[i], tx = n.x - 14, slot = tx - 22;
            if (Math.abs(cy - t) > 3) lines.add(new Line(n.x - 1, cy, tx + 3, t, RefineryView.FRAME));
            marks.add(new Mark(icon(who, true), partyKey(who), 0, t - 17, 18, hot ? RefineryView.TEXT_3 : "#c9b68f"));
            words.add(new Words(fit(nodeName(game, v, n.key), Face.SANS_MEDIUM, 11.5, slot), tx, t - 4, Face.SANS_MEDIUM, 11.5, RefineryView.TEXT, Align.END, slot, false));
            String fig = nodeMoney(v, n, true);
            double room = slot - IndustryPicture.widthOf(Words.run(" · " + fig, Face.MONO, 10, ""));
            String list = fitList(itemParts(v, n, true, false), Face.SANS, 10, room);
            words.add(new Words(list + (fig.isEmpty() ? "" : " · "), tx, t + 9, Face.SANS, 10, hot ? RefineryView.HOT : RefineryView.TEXT_3, Align.END, slot,
                    false, fig.isEmpty() ? null : Words.run(fig, Face.MONO, 10, RefineryView.TEXT_2)));
        }

        /* ----- the works: a block for each kind, filled to its run; the small nodes ----- */
        for (N n : works) {
            double slot = xTank - n.x - 8;
            Block block = null;
            for (Block b : blocks) if (b.key().equals(n.key)) block = b;
            if (block == null) {
                // The fleet, a feed bought past the recipe, a sale out of last month's store.
                boolean from = n.key.equals(FROM_STORE);
                boxes.add(new Box(n.x, n.y, n.w, n.h, from ? null : RefineryView.UNIT_FILL, 1, from ? RefineryView.FRAME : RefineryView.UNIT_EDGE, true, false, 3,
                        nodeTip(game, v, n, from)));
                words.add(new Words(nodeName(game, v, n.key), n.x, n.y - 18, Face.SANS_MEDIUM, 10.5, RefineryView.TEXT, Align.START, slot, true));
                words.add(new Words(fit(smallLine(v, n), Face.SANS, 9.5, slot), n.x, n.y - 5, Face.SANS, 9.5, RefineryView.TEXT_2, Align.START, slot, true));
                continue;
            }
            boolean only = block.standing() <= 0;
            Works head = block.first();
            String binds = head.binds();
            if (only) {
                boxes.add(new Box(n.x, n.y, n.w, n.h, RefineryView.UNIT_FILL, .5, RefineryView.IMPORT_EDGE, true, false, 3, worksTip(game, v, block)));
            } else {
                boxes.add(new Box(n.x, n.y, n.w, n.h, RefineryView.UNIT_FILL, 1, null, false, false, 0, null));
                double run = Math.max(0, Math.min(1, head.run())), fill = n.h * run;
                if (fill > 0) boxes.add(new Box(n.x, n.y + n.h - fill, n.w, fill, RUN_FILL, 1, null, false, false, 0, null));
                boxes.add(new Box(n.x, n.y, n.w, n.h, null, 1, binds != null ? RefineryView.HOT : RefineryView.UNIT_EDGE, false, false, 3, worksTip(game, v, block)));
            }
            String gate = block.kinds().size() == 1 ? oneMoreWords(head.oneMore()) : "";
            double y = gate.isEmpty() ? n.y - 18 : n.y - 31;
            words.add(new Words(fit(blockName(v, block), Face.SANS_MEDIUM, 10.5, slot), n.x, y, Face.SANS_MEDIUM, 10.5, only ? RefineryView.TEXT_2 : RefineryView.TEXT,
                    Align.START, slot, true));
            boolean idle = !only && !(head.run() > 0);
            words.add(new Words(fit(runWords(block), Face.SANS, 9.5, slot), n.x, y + 13, Face.SANS, 9.5, idle || binds != null ? RefineryView.HOT : RefineryView.TEXT_2,
                    Align.START, slot, true));
            if (!gate.isEmpty()) {
                boolean passes = head.oneMore().own() == null;
                words.add(new Words(fit(gate, Face.SANS, 9.5, slot), n.x, n.y - 5, Face.SANS, 9.5, passes ? RefineryView.TEXT_2 : RefineryView.TEXT_3,
                        Align.START, slot, true));
            }
            if (n.h >= IndustryPicture.ICON_ROOM) marks.add(new Mark(Icon.WORKS, IndustryView.roofOf(v.sector()).name(), n.x + n.w / 2 - 8, n.y + n.h / 2 - 8, 16, "#8fb3e0"));
        }

        /* ----- the tank: its roof, its bands, the closing bands outlined at its foot ----- */
        if (!tank.isEmpty()) {
            double ty = tank.get(0).y, tb = tank.get(tank.size() - 1).y + tank.get(tank.size() - 1).h;
            double inLeft = xTank - 6 - (lastLeft + IndustryPicture.UNIT_W) - 6;
            for (int i = 0; i < tank.size(); i++) {
                N n = tank.get(i);
                Product p = byBand.get(n.key);
                String colour = p == null ? NEUTRAL : colourOf(p.good());
                String tone = p == null ? RefineryView.TEXT_2 : p.good() != null && IndustryPicture.dark(p.good()) ? RefineryView.TEXT : RefineryView.ON_BAND;
                if (p == null) {
                    boxes.add(new Box(xTank, n.y, IndustryPicture.TANK_W, n.h, null, 1, NEUTRAL, true, false, 0, bandTip(game, v, n, null)));
                } else {
                    boxes.add(new Box(xTank, n.y, IndustryPicture.TANK_W, n.h, colour, .95, null, false, false, 0, bandTip(game, v, n, p)));
                }
                if (i > 0 && p != null && byBand.containsKey(tank.get(i - 1).key)) {
                    lines.add(new Line(xTank, n.y, xTank + IndustryPicture.TANK_W, n.y, RefineryView.ON_BAND));
                }
                String fig = bandFigure(v, n), name = nodeName(game, v, n.key);
                if (n.h >= IndustryPicture.WORDS_IN_BAND) {
                    double figW = IndustryPicture.widthOf(Words.run(fig, Face.MONO_STRONG, 10, ""));
                    double slot = IndustryPicture.TANK_W - 13 - figW - 4;
                    words.add(new Words(fitOne(slot, Face.SANS_STRONG, 10, bandNames(n.key, name)),
                            xTank + 7, n.y + n.h / 2 + 3.5, Face.SANS_STRONG, 10, tone, Align.START, slot, false));
                    words.add(new Words(fig, xTank + IndustryPicture.TANK_W - 6, n.y + n.h / 2 + 3.5, Face.MONO_STRONG, 10, tone,
                            Align.END, figW + 1, false));
                } else if (n.h >= 4 && inLeft > 40) {
                    words.add(new Words(fitOne(inLeft, Face.SANS, 9.5, name + " " + fig, name), xTank - 6, n.y + n.h / 2 + 3.5, Face.SANS, 9.5, RefineryView.TEXT_2,
                            Align.END, inLeft, true));
                }
            }
            boxes.add(new Box(xTank, ty, IndustryPicture.TANK_W, tb - ty, null, 1, RefineryView.FRAME, false, false, 0, null));
            boxes.add(new Box(xTank + 8, tb, IndustryPicture.TANK_W - 16, 7, RefineryView.GROUND, 1, RefineryView.FRAME, false, false, 0, null));
            outlines.addAll(IndustryPicture.roof(IndustryView.roofOf(v.sector()), xTank, ty, IndustryPicture.TANK_W));
        }

        /* ----- the takers: their labels spread apart ----- */
        double[] tat = new double[takers.size()];
        for (int i = 0; i < tat.length; i++) tat[i] = takers.get(i).y + takers.get(i).h / 2;
        RefineryView.spread(tat, IndustryPicture.LABEL_SPACING, IndustryPicture.TOP + 16, hgt - 16);
        double lx = xBuy + IndustryPicture.BUYER_W + 10;
        for (int i = 0; i < takers.size(); i++) {
            N n = takers.get(i);
            String who = n.key.substring("taker:".length());
            double cy = n.y + n.h / 2, t = tat[i];
            if (Math.abs(cy - t) > 3) lines.add(new Line(xBuy + IndustryPicture.BUYER_W + 1, cy, lx - 4, t, RefineryView.FRAME));
            boolean abroad = who.equals(WORLD), closing = who.equals(SHORT);
            marks.add(new Mark(icon(who, false), partyKey(who), lx, t - 15, 18, abroad ? RefineryView.TEXT_3 : "#c3ccd3"));
            String fig = nodeFigure(v, n);
            fig = fit(fig, Face.MONO, 11, FIGURE_SLOT);
            double figW = IndustryPicture.widthOf(Words.run(fig, Face.MONO, 11, "")), nameSlot = w - (lx + 24) - figW - 8;
            words.add(new Words(fit(nodeName(game, v, n.key), Face.SANS_MEDIUM, 11.5, nameSlot), lx + 24, t - 3, Face.SANS_MEDIUM, 11.5, RefineryView.TEXT, Align.START,
                    nameSlot, false));
            words.add(new Words(fig, w - 4, t - 3, Face.MONO, 11, RefineryView.TEXT_2, Align.END, figW + 1, false));
            String money = nodeMoney(v, n, false);
            double lineSlot = w - (lx + 24) - 4;
            double room = lineSlot - IndustryPicture.widthOf(Words.run(" · " + money, Face.SANS, 9.5, ""));
            words.add(new Words(fitList(itemParts(v, n, false, true), Face.SANS, 9.5, room) + (money.isEmpty() ? "" : " · " + money), lx + 24, t + 11, Face.SANS, 9.5,
                    RefineryView.TEXT_3, Align.START, lineSlot, false));
            boxes.add(new Box(n.x, n.y, n.w, Math.max(n.h, .8), null, 1, closing ? NEUTRAL : who.equals(NONE) ? RefineryView.IMPORT_EDGE : null, closing || who.equals(NONE),
                    false, 0, nodeTip(game, v, n, false)));
        }
        return new Picture(width, hgt, k, unit, Collections.unmodifiableList(ribbons), Collections.unmodifiableList(boxes),
                Collections.unmodifiableList(outlines), Collections.unmodifiableList(lines), Collections.unmodifiableList(marks),
                Collections.unmodifiableList(words), Collections.unmodifiableList(places));
    }

    /** What a list of ribbons comes to, in the picture's measure. */
    private static double sumDrawn(List<Flow> flows) {
        double t = 0;
        for (Flow f : flows) t += f.drawn();
        return t;
    }

    /* ----- the ribbons' edges ----- */

    /** A point on a ribbon's edge, from (x1, y1) to (x2, y2) with its handles at the middle x (RefineryView's band()), t from 0 to 1. */
    private static double[] along(double x1, double y1, double x2, double y2, double t) {
        double xm = (x1 + x2) / 2, u = 1 - t;
        return new double[] { u * u * u * x1 + 3 * u * u * t * xm + 3 * u * t * t * xm + t * t * t * x2,
                u * u * u * y1 + 3 * u * u * t * y1 + 3 * u * t * t * y2 + t * t * t * y2 };
    }

    /** A ribbon's outline: both its edges, as SVG's absolute M, C, L and Z. */
    private static String edges(double x1, double a0, double a1, double x2, double b0, double b1) {
        double xm = (x1 + x2) / 2;
        return IndustryPicture.path("M", x1, a0, "C", xm, a0, xm, b0, x2, b0, "L", x2, b1, "C", xm, b1, xm, a1, x1, a1, "Z");
    }

    /** A ribbon's two edges as dashes: every other piece of each, in the ribbon's colour. */
    private static void dashed(List<Line> lines, double x1, double a0, double a1, double x2, double b0, double b1, String colour) {
        for (int edge = 0; edge < 2; edge++) {
            double ya = edge == 0 ? a0 : a1, yb = edge == 0 ? b0 : b1;
            for (int i = 0; i < DASHES; i += 2) {
                double[] p = along(x1, ya, x2, yb, (double) i / DASHES), q = along(x1, ya, x2, yb, (double) (i + 1) / DASHES);
                lines.add(new Line(p[0], p[1], q[0], q[1], colour));
            }
        }
    }

    /** A party's key for an icon: the sector's key, null for any other. */
    private static String partyKey(String who) {
        for (String key : Sectors.KEYS) if (key.equals(who)) return key;
        return null;
    }

    /** A node's icon: a sector's, the households', the city's, the world's (a ship in, a globe out), the store's. */
    private static Icon icon(String who, boolean source) {
        return switch (who) {
            case WORLD -> source ? Icon.SHIP : Icon.GLOBE;
            case STORE -> Icon.WAREHOUSE;
            case NONE -> Icon.CITY;
            case CAPTIVE, GAIN, ADDED -> Icon.WORKS;
            case SHORT -> Icon.LOST;
            case Trade.HOUSEHOLDS -> Icon.HOUSEHOLDS;
            case Trade.CITY -> Icon.CITY;
            default -> Icon.SECTOR;
        };
    }

    /* =====================================================================
       THE WORDS
       ===================================================================== */

    /** `text` as it is, or cut with an ellipsis where it would run past its slot (IndustryPicture.widthOf()'s bound); "" where no room is left. */
    static String fit(String text, Face face, double size, double slot) {
        if (text == null || text.isEmpty() || !(slot > 0)) return "";
        if (IndustryPicture.widthOf(Words.run(text, face, size, "")) <= slot) return text;
        for (int n = text.length() - 1; n > 0; n--) {
            String s = text.substring(0, n).stripTrailing() + "…";
            if (IndustryPicture.widthOf(Words.run(s, face, size, "")) <= slot) return s;
        }
        return "";
    }

    /** The first of the candidates that fits its slot, else the last one cut to it. */
    static String fitOne(double slot, Face face, double size, String... candidates) {
        for (String c : candidates) if (IndustryPicture.widthOf(Words.run(c, face, size, "")) <= slot) return c;
        return fit(candidates[candidates.length - 1], face, size, slot);
    }

    /** The card's heading, by the roof over the tank (the mockups'): "THE PLANTS THIS MONTH", "THE KITCHENS THIS MONTH". */
    public static String headWords(View v) {
        return switch (IndustryView.roofOf(v.sector())) {
            case MILL -> "THE PLANTS THIS MONTH";
            case CAMP -> "THE FARMS THIS MONTH";
            case KITCHEN -> "THE KITCHENS THIS MONTH";
            case SHOP -> "THE SHOPS THIS MONTH";
            case OFFICE -> "THE OFFICES THIS MONTH";
            case SITE -> "THE SITES THIS MONTH";
            case DEPOT -> "THE DEPOTS THIS MONTH";
            case PIT -> "THE WELLS THIS MONTH";
            default -> "THE WORKS THIS MONTH";
        };
    }

    /** ...and its line: where the picture runs from and its scale's measure. */
    public static String subWords(View v) {
        return "from what they bought to who took it · ribbons to scale in " + (v.form() == Form.GOODS ? "tonnes" : "dollars");
    }

    /**
     * What the card says when there is no month to draw: nothing standing, or in goods a month not yet run since the city
     * was loaded. A sector that works with no building of its own - Freight crewing the city's berths and billing the
     * shippers - says so, its workers and the month's takings from the model (SCW1, FRP1: it read "has nothing standing"
     * while the shippers' pictures showed it billing millions). The picture is of works, and it has none to draw.
     */
    public static String emptyWords(View v) {
        if (v.standing() <= 0) {
            if (v.onSite() > 0) return v.sector().label() + " has nothing standing yet: " + v.onSite()
                    + (v.onSite() == 1 ? " building" : " buildings") + " on site.";
            double workers = v.sector().getWorkers(), took = v.sector().statement().revenue;
            if (workers >= .5 || took > 0) {
                return v.sector().label() + " has no building of its own standing, so no works to draw: "
                        + (workers >= .5 ? String.format("%,.0f", workers) + (Math.round(workers) == 1 ? " worker" : " workers") + " work for it" : "nobody works for it")
                        + (took > 0 ? ", and it took in " + IndustryView.money(took) + " this month (its books show it)." : ".");
            }
            return v.sector().label() + " has nothing standing.";
        }
        if (!v.counted() && v.form() == Form.GOODS) return "The month's figures are not saved: they are drawn once a month has run.";
        return "Nothing went through its works this month.";
    }

    /** The works' heading: the roof's word. */
    static String worksHead(View v) {
        return switch (IndustryView.roofOf(v.sector())) {
            case MILL -> "THE PLANTS";
            case CAMP -> "THE FARMS";
            case KITCHEN -> "THE KITCHENS";
            case SHOP -> "THE SHOPS";
            case OFFICE -> "THE OFFICES";
            case SITE -> "THE SITES";
            case DEPOT -> "THE DEPOTS";
            case PIT -> "THE WELLS";
            default -> "THE WORKS";
        };
    }

    /** A party in the city by name, its first letter a capital: a sector's label, "The households", "The city". */
    static String party(Game game, String who) {
        String s = IndustryView.partyWords(who, game);
        return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    /** A good's quantity in its own unit, whole from a hundred to a million: "12.0 t", "0.12 t", "148 cars", "78,000 kg", "2,406 t". */
    static String qty(Good g, double units) {
        if (!Double.isFinite(units)) return "—";
        double a = Math.abs(units);
        String n = a >= 1e6 ? RefineryView.compact(units) : a >= 100 ? String.format("%,.0f", units) : a >= 10 ? String.format("%.1f", units)
                : a >= .01 ? String.format("%.2f", units) : a >= .0005 ? String.format("%.3f", units) : "<0.001";
        return n + " " + SectorView.unitOf(g, units);
    }

    /** A good's quantity in its own unit and, where that is not tonnes, the tonnes the picture draws it in: "78,000 kg = 78.0 t", "0.14 vans = 0.41 t", "2,406 t". */
    static String qtyTonnes(Good g, double units) {
        double tonnes = units * g.tonnesPerUnit();
        return "t".equals(SectorView.unitOf(g, units)) || !(Math.abs(tonnes) > 0) ? qty(g, units) : qty(g, units) + " = " + tonnesWords(tonnes);
    }

    /** The picture's scale in words, three significant figures: "10 px of ribbon = 3.04 t", "= 0.312 t", "= $303", "= $1.01k"; "" where nothing is drawn. */
    public static String scaleWords(IndustryPicture.Picture p) {
        if (!(p.scale() > 0)) return "";
        double ten = 10 / p.scale();
        if ("$".equals(p.unit())) {
            double dollars = ten * 1000;
            String[] letters = { "", "k", "M", "B", "T" };
            int at = 0;
            while (at < letters.length - 1 && threeFigures(dollars / Math.pow(1000, at)) >= 1000) at++;
            return "10 px of ribbon = " + Currency.writing().write(threeWords(dollars / Math.pow(1000, at)) + letters[at]);
        }
        return "10 px of ribbon = " + (ten >= 1e4 ? RefineryView.compact(ten) : threeWords(ten)) + " " + p.unit();
    }

    /** A positive number to three significant figures: "3.04", "0.312", "30.4", "303"; whole and grouped from a thousand ("2,406"). */
    private static String threeWords(double x) {
        double r = threeFigures(x);
        if (!(r > 0)) return "0";
        int decimals = r >= 100 ? 0 : r >= 10 ? 1 : r >= 1 ? 2 : r >= .1 ? 3 : r >= .01 ? 4 : r >= .001 ? 5 : 6;
        return r < 1e-6 ? "<0.000001" : String.format("%,." + decimals + "f", x >= 1000 ? x : r);
    }

    private static double threeFigures(double x) {
        return x > 0 && Double.isFinite(x) ? new java.math.BigDecimal(x).round(new java.math.MathContext(3, java.math.RoundingMode.HALF_UP)).doubleValue() : x;
    }

    /** A quantity of tonnes, three figures: "0.84 t", "15.3 t", "2,406 t". */
    static String tonnesWords(double t) {
        double a = Math.abs(t);
        String n = a >= 1e4 ? RefineryView.compact(t) : a >= 100 ? String.format("%,.0f", t) : a >= 10 ? String.format("%.1f", t)
                : a >= .01 ? String.format("%.2f", t) : a >= .0005 ? String.format("%.3f", t) : "<0.001";
        return n + " t";
    }

    /** A quantity in the picture's measure: tonnes in goods, money in money. */
    static String measure(View v, double drawn) {
        return v.form() == Form.GOODS ? tonnesWords(drawn) : IndustryView.money(drawn);
    }

    /** The first gate a kind fails, in a word. */
    static String gateKind(BuildCard.GateKind k) {
        return switch (k) {
            case DEPOSIT -> "the deposit";
            case LICENCE -> "a licence";
            case STAFFING -> "the staff";
            case LAND -> "the ground";
            case LOSS -> "it would lose";
            case INTEREST -> "the interest";
            case LENDER -> "the lender";
        };
    }

    /** One more of a kind in a word: the gate it fails first, or that it passes every gate; "" for a block with no template. */
    public static String oneMoreWords(BuildCard.Investors i) {
        if (i == null) return "";
        return i.own() != null ? "one more: " + gateKind(i.own().kind()) : "one more: passes every gate";
    }

    /** One more of a kind in a sentence, for the pointer: the gate and why, the investors' word, their estimate. */
    static String gateSentence(BuildCard.Investors i) {
        if (i == null) return "";
        StringBuilder s = new StringBuilder();
        if (i.own() != null) {
            s.append("One more would fail ").append(gateKind(i.own().kind()));
            if (i.own().why() != null && !i.own().why().isBlank()) s.append(": ").append(i.own().why());
        } else {
            s.append("One more passes every gate");
        }
        if (i.word() != null && !i.word().isBlank()) s.append(". ").append(i.word());
        if (Double.isFinite(i.estimate())) s.append(". Investors reckon it would make ").append(IndustryView.money(i.estimate())).append(" a month");
        return s.append('.').toString();
    }

    /** A block's name over its box: "Meat Works ×4"; a kind only on site its name alone; the block of the rest "+3 more kinds"; a sector's own block the sector's name. */
    static String blockName(View v, Block b) {
        if (b.key().equals("works:" + MORE)) return "+" + b.kinds().size() + " more kinds";
        String name = b.first().template() == null ? v.sector().label() : b.first().name();
        return b.standing() > 0 ? name + " ×" + b.standing() : name;
    }

    /** ...its run: "runs 55%", "idle", "2 on site", with those on site beside it and the gate that binds. */
    static String runWords(Block b) {
        String s;
        if (b.standing() <= 0) return String.format("%,d on site", b.onSite());
        s = b.first().run() > 0 ? "runs " + IndustryView.pct(b.first().run()) : "idle";
        if (b.onSite() > 0) s += String.format(" · +%,d on site", b.onSite());
        if (b.first().binds() != null) s += " · " + b.first().binds() + " binds";
        return s;
    }

    /** A node's name: a party's, "Bought abroad", the closing bands', a kind's, a band's. */
    static String nodeName(Game game, View v, String key) {
        if (key.startsWith("source:")) {
            String who = key.substring("source:".length());
            return switch (who) {
                case WORLD -> "Bought abroad";
                case NONE -> "No seller recorded";
                case STORE -> "Out of its store";
                case CAPTIVE -> "Its own works";
                case GAIN -> gainName(v);
                case ADDED -> "Added here";
                default -> party(game, who);
            };
        }
        if (key.startsWith("taker:")) {
            String who = key.substring("taker:".length());
            return switch (who) {
                case WORLD -> "Abroad";
                case STORE -> "Into the store";
                case NONE -> "Buyer not recorded";
                case CAPTIVE -> "Kept for its own works";
                case SHORT -> SectorFlow.SHORTFALL;
                default -> party(game, who);
            };
        }
        if (key.startsWith("works:")) {
            for (Block b : blocks(v)) if (b.key().equals(key)) return blockName(v, b);
            return key;
        }
        if (key.startsWith("band:")) {
            String id = key.substring("band:".length());
            switch (id) {
                case LOSS: return "Lost in the recipe";
                case IDLE: return "Idle";
                case BACK: return "Paid back on its inputs";
                case SHORT: return SectorFlow.SHORTFALL;
                default: break;
            }
            for (Product p : v.products()) if (bandKey(p.good(), p.name()).equals(key)) return p.good() != null ? IndustryPicture.bandName(p.good()) : p.name();
            return id;
        }
        return switch (key) {
            case FLEET -> "Its fleet";
            case INTO_STORE -> "Into the store";
            case FROM_STORE -> "From the store";
            default -> key;
        };
    }

    /** What the gain node is called: the recipes' own gain ("Gained in the recipe", "From the ground"), else what was made past the recipe. */
    static String gainName(View v) {
        for (Band b : v.closing()) if (b.kind() == Kind.RECIPE && b.in()) return b.label();
        for (Band b : v.closing()) if (b.kind() == Kind.IDLE && b.in()) return b.label();
        return "Gained in the recipe";
    }

    /** Whether a node is a closing band's, with no good and no party (the gain, the added value, the inputs past the sales, the loss). */
    private static boolean closingNode(String key) {
        return key.equals("source:" + GAIN) || key.equals("source:" + ADDED) || key.equals("taker:" + SHORT);
    }

    /** A side of a node, its ribbons' goods grouped: what each is, its units, its drawn and its money, the largest first. */
    private static List<Object[]> items(List<Flow> side) {
        Map<String, Object[]> by = new LinkedHashMap<>();
        for (Flow f : side) {
            Object[] a = by.computeIfAbsent(f.what(), k -> new Object[] { f.good(), 0.0, 0.0, 0.0, f.what() });
            a[1] = (Double) a[1] + f.units();
            a[2] = (Double) a[2] + f.drawn();
            a[3] = (Double) a[3] + f.money();
        }
        List<Object[]> out = new ArrayList<>(by.values());
        out.sort((x, y) -> Double.compare((Double) y[2], (Double) x[2]));
        return out;
    }

    /**
     * The goods a node passed, the largest first, each with its own unit in goods: "crops 12.0 t", "drinks 78,000 kg" (a closing band's: its
     * figure). `figured` where the line sits beside the node's tonnes: a lone good counted in tonnes is not said twice, "crops".
     */
    static List<String> itemParts(View v, N n, boolean leaving, boolean figured) {
        List<Flow> side = leaving ? n.out : n.in;
        if (closingNode(n.key)) return List.of(measure(v, sumDrawn(side)));
        List<String> parts = new ArrayList<>();
        List<Object[]> items = items(side);
        for (Object[] a : items) {
            Good g = (Good) a[0];
            boolean said = figured && items.size() == 1 && g != null && "t".equals(SectorView.unitOf(g, (Double) a[1]));
            parts.add(v.form() == Form.GOODS && g != null && !said ? a[4] + " " + qty(g, (Double) a[1]) : (String) a[4]);
        }
        return parts;
    }

    /** ...as one line, beside its tonnes: "crops 12.0 t, meat 0.12 t". */
    static String itemsWords(View v, N n, boolean leaving) {
        return String.join(", ", itemParts(v, n, leaving, true));
    }

    /** A list as long as its slot allows: the first n items and "+k" for the rest, as many as fit, else the first cut to the slot. */
    static String fitList(List<String> parts, Face face, double size, double slot) {
        for (int n = parts.size(); n >= 1; n--) {
            String s = String.join(", ", parts.subList(0, n)) + (n < parts.size() ? " +" + (parts.size() - n) : "");
            if (IndustryPicture.widthOf(Words.run(s, face, size, "")) <= slot) return s;
        }
        return fit(parts.isEmpty() ? "" : parts.get(0), face, size, slot);
    }

    /** A node's money, what its ribbons carried; "" for none, or for a closing band's (its figure is its list). */
    static String nodeMoney(View v, N n, boolean leaving) {
        if (closingNode(n.key)) return "";
        double m = 0;
        for (Flow f : leaving ? n.out : n.in) m += f.money();
        return m > 0 ? IndustryView.money(m) : "";
    }

    /** A taker's figure: all it took in the picture's measure, in goods the tonnes (its own units are in its line under the name). */
    static String nodeFigure(View v, N n) {
        return measure(v, sumDrawn(n.in));
    }

    /** The words a band may be written in, longest first: the loss in the recipe "Lost in recipe" and "Lost" where its name will not fit; the rest their own. */
    static String[] bandNames(String key, String name) {
        return switch (key.substring("band:".length())) {
            case LOSS -> new String[] { name, "Lost in recipe", "Lost" };
            case BACK -> new String[] { name, "Paid back" };
            case SHORT -> new String[] { name, "Inputs past sales", "Inputs past" };
            default -> new String[] { name };
        };
    }

    /** A kind's name with no count, for the foot ("Wire & Cable Works"); any other node its name. */
    static String kindName(View v, String key) {
        if (key.startsWith("works:") && !key.equals("works:" + MORE)) {
            for (Block b : blocks(v)) if (b.key().equals(key)) return b.first().template() == null ? v.sector().label() : b.first().name();
        }
        return nodeName(null, v, key);
    }

    /** A band's figure in the tank: what it drew in the picture's measure, in goods the tonnes (its own unit is in its tip). */
    static String bandFigure(View v, N n) {
        return measure(v, Math.max(sumDrawn(n.in), sumDrawn(n.out)));
    }

    /** A small node's line: what it holds. */
    static String smallLine(View v, N n) {
        boolean from = n.key.equals(FROM_STORE);
        String list = itemsWords(v, n, from);
        return (from ? "made before, sold now: " : "") + list + " · " + measure(v, sumDrawn(from ? n.out : n.in));
    }

    /** Each good a side of a node carried, for the pointer: "crops 12.0 t ($3.84M), meat 0.12 t". */
    static String tipItems(View v, List<Flow> side) {
        List<String> parts = new ArrayList<>();
        for (Object[] a : items(side)) {
            Good g = (Good) a[0];
            StringBuilder s = new StringBuilder((String) a[4]);
            if (g != null && v.form() == Form.GOODS) {
                s.append(' ').append(qty(g, (Double) a[1]));
                if (!"t".equals(SectorView.unitOf(g, (Double) a[1]))) s.append(" = ").append(tonnesWords((Double) a[2]));
            } else if (!(g == null && v.form() == Form.MONEY)) {
                s.append(' ').append(measure(v, (Double) a[2]));
            }
            if ((Double) a[3] > 0 && v.form() == Form.GOODS) s.append(" (").append(IndustryView.money((Double) a[3])).append(')');
            parts.add(s.toString());
        }
        return String.join(", ", parts);
    }

    /** Under the pointer, a source or a taker: its name and each good it carried. */
    static String nodeTip(Game game, View v, N n, boolean leaving) {
        String lead = nodeName(game, v, n.key);
        String verb = n.key.startsWith("source:") ? switch (n.key.substring("source:".length())) {
            case WORLD -> " landed";
            case NONE -> ", sold to it by no one on record,";
            case STORE -> " drawn";
            case CAPTIVE -> " made and used";
            default -> " sold";
        } : n.key.startsWith("taker:") ? " took" : leaving ? " out" : " in";
        return lead + verb + ": " + tipItems(v, leaving ? n.out : n.in) + ".";
    }

    /** What a recipe's goods come to, at the run: "12.0 t crops, 4.00 t water". */
    static String recipeWords(Map<Good, Double> recipe) {
        List<String> parts = new ArrayList<>();
        for (Map.Entry<Good, Double> e : recipe.entrySet()) if (e.getValue() > 0) parts.add(qty(e.getKey(), e.getValue()) + " " + lower(e.getKey()));
        return parts.isEmpty() ? "nothing" : String.join(", ", parts);
    }

    /** Under the pointer, a block of works: each kind's recipe at its run and its gate. */
    static String worksTip(Game game, View v, Block b) {
        StringBuilder s = new StringBuilder();
        for (Works w : b.kinds()) {
            if (s.length() > 0) s.append("\n\n");
            String name = w.template() == null ? v.sector().label() : w.name();
            s.append(name);
            if (w.standing() > 0) s.append(" ×").append(w.standing());
            if (w.onSite() > 0) s.append(String.format(" (%,d on site)", w.onSite()));
            s.append(": ").append(w.standing() > 0 ? (w.run() > 0 ? "runs " + IndustryView.pct(w.run()) : "idle") : "none standing yet");
            if (w.binds() != null) s.append(", held by ").append(w.binds());
            s.append('.');
            if (v.form() == Form.GOODS) {
                if (w.standing() > 0) s.append("\nUses ").append(recipeWords(w.uses())).append(".\nMakes ").append(recipeWords(w.makes())).append('.');
            } else if (w.standing() > 0) {
                s.append("\nCarries ").append(IndustryView.money(v.worksIn(w))).append(" in and ").append(IndustryView.money(v.worksOut(w))).append(" out.");
            }
            String gate = gateSentence(w.oneMore());
            if (!gate.isEmpty()) s.append('\n').append(gate);
        }
        return s.toString();
    }

    /** Under the pointer, a band in the tank: what was made, what came out of the store, what went into it, who took it. */
    static String bandTip(Game game, View v, N n, Product p) {
        String name = nodeName(game, v, n.key);
        if (p == null) {
            String id = n.key.substring("band:".length());
            String what = switch (id) {
                case LOSS -> "what the recipes take away on the way (the water pressed out of the crops)";
                case IDLE -> "the recipe at its run past what the books made";
                case BACK -> "money that came back on an input";
                default -> "what its inputs came to past its sales";
            };
            return name + ": " + measure(v, Math.max(sumDrawn(n.in), sumDrawn(n.out))) + ", " + what + ".";
        }
        StringBuilder s = new StringBuilder(name).append(": ");
        if (v.form() == Form.GOODS && p.good() != null) {
            s.append("made ").append(qtyTonnes(p.good(), p.made()));
            if (p.fromStore() > 0) s.append(", ").append(qtyTonnes(p.good(), p.fromStore())).append(" out of last month's store");
            if (p.intoStore() > 0) s.append(", ").append(qtyTonnes(p.good(), p.intoStore())).append(" into the store");
        } else {
            s.append(IndustryView.money(p.money())).append(" sold");
            if (p.good() != null && p.units() > 0) s.append(", ").append(SectorView.unitsWords(p.good(), p.units()));
        }
        List<String> took = new ArrayList<>();
        for (Flow f : n.out) took.add(nodeName(game, v, f.to()) + " " + (v.form() == Form.GOODS && f.good() != null ? qty(f.good(), f.units()) : IndustryView.money(f.money())));
        if (!took.isEmpty()) s.append(". Taken by ").append(String.join(", ", took));
        return s.append('.').toString();
    }

    /* ----- the ribbons' tips ----- */

    /** One tip for each ribbon of `p`, in its order: "Agriculture → Meat Works: crops 12.0 t, $3.84M, 31% of its crops" (in the good's own unit and in tonnes where they differ, the money, its share of the node it leaves). */
    public static List<String> ribbonTips(Game game, View v, Picture p) {
        List<String> out = new ArrayList<>();
        if (p == null || p.ribbons().isEmpty()) return out;
        List<Flow> flows = flows(v);
        for (Flow f : flows) {
            double leaving = 0;
            for (Flow g : flows) if (g.from().equals(f.from()) && g.good() == f.good() && (f.good() != null || g.what().equals(f.what()))) leaving += g.drawn();
            StringBuilder s = new StringBuilder(nodeName(game, v, f.from())).append(" → ").append(nodeName(game, v, f.to())).append(": ");
            if (f.good() != null) {
                s.append(f.what()).append(' ').append(qty(f.good(), f.units()));
                double tonnes = f.units() * f.good().tonnesPerUnit();
                if (!"t".equals(SectorView.unitOf(f.good(), f.units())) && tonnes > 0) s.append(" = ").append(tonnesWords(tonnes));
            } else {
                s.append(f.what());
            }
            if (f.money() > 0 || v.form() == Form.MONEY) s.append(", ").append(IndustryView.money(f.money()));
            double share = leaving > 0 ? f.drawn() / leaving : 0;
            if (f.style() != Style.OUTLINED) {
                s.append(", ").append(share > 0 && share < .005 ? "under 1%" : String.format("%.0f%%", 100 * share)).append(" of its ")
                        .append(f.good() != null ? f.what() : f.what().toLowerCase(Locale.ROOT));
            }
            out.add(s.toString());
        }
        return out;
    }

    /* ----- the foot ----- */

    /** A band drawn at Sankey.MIN_PX: its words, its figure, what it is. */
    public record Hairline(String name, String figure, double amount) { }

    /** A possessive: "Agriculture's", "the households'". */
    private static String poss(String name) {
        return name.endsWith("s") ? name + "'" : name + "'s";
    }

    /** The bands drawn at Sankey.MIN_PX at the picture's scale, the largest first, each with its figure (the sums are untouched); one for each ribbon. */
    public static List<Hairline> hairlines(View v, Picture p) {
        List<Hairline> out = new ArrayList<>();
        if (p == null || p.ribbons().isEmpty() || !(p.scale() > 0)) return out;
        for (Flow f : flows(v)) {
            if (!(f.drawn() * p.scale() < Sankey.MIN_PX)) continue;
            String name;
            if (f.from().startsWith("source:")) {
                String who = f.from().substring("source:".length());
                name = switch (who) {
                    case WORLD -> "imported " + f.what();
                    case NONE -> "unrecorded " + f.what();
                    case STORE -> f.what() + " out of the store";
                    case GAIN, ADDED -> f.what();
                    default -> poss(kindName(v, f.from())) + " " + f.what();
                };
            } else if (f.to().startsWith("taker:")) {
                String who = f.to().substring("taker:".length());
                name = who.equals(STORE) ? "into the store" : who.equals(WORLD) ? f.what() + " shipped abroad" : f.what() + " to " + nodeName(null, v, f.to());
            } else if (f.to().equals(INTO_STORE) || f.to().equals(FLEET)) {
                name = f.what() + (f.to().equals(FLEET) ? " to the fleet" : " into the store");
            } else if (f.from().equals(FROM_STORE)) {
                name = f.what() + " out of the store";
            } else {
                name = poss(kindName(v, f.from())) + " " + f.what();
            }
            String figure = v.form() == Form.GOODS ? (f.good() != null ? qty(f.good(), f.units()) : tonnesWords(f.drawn())) : IndustryView.money(f.drawn());
            out.add(new Hairline(name, figure, f.drawn()));
        }
        out.sort((a, b) -> Double.compare(b.amount(), a.amount()));
        return out;
    }

    /** The lines under the picture: the bands drawn at the least width, the books' gap, and the month's notice. */
    public static List<String> footWords(View v, Picture p) {
        List<String> out = new ArrayList<>();
        List<Hairline> hair = hairlines(v, p);
        if (!hair.isEmpty()) {
            Map<String, double[]> by = new LinkedHashMap<>();
            for (Hairline h : hair) by.computeIfAbsent(h.name(), k -> new double[1])[0] += h.amount();
            List<String> named = new ArrayList<>();
            int shown = 0;
            for (Map.Entry<String, double[]> e : by.entrySet()) {
                if (shown++ >= 3) break;
                named.add(e.getKey() + ", " + measure(v, e.getValue()[0]));
            }
            String s = String.format("drawn at %.0f px: ", Sankey.MIN_PX) + String.join("; ", named);
            if (by.size() > 3) s += "; and " + (by.size() - 3) + " more";
            out.add(s);
        }
        Map<Good, Double> gap = v.booksGap();
        if (!gap.isEmpty()) {
            double books = 0, record = 0, total = 0, most = 0;
            Good largest = null;
            for (Product pr : v.products()) if (pr.good() != null && pr.good().traded()) books += pr.money();
            for (double d : v.recordSales().values()) record += d;
            for (Map.Entry<Good, Double> e : gap.entrySet()) {
                total += e.getValue();
                if (Math.abs(e.getValue()) > Math.abs(most)) {
                    most = e.getValue();
                    largest = e.getKey();
                }
            }
            out.add(String.format("The books' sales are %s and the trade record's %s: the gap, %s, is named here, not mended; the largest is %s, %s",
                    IndustryView.money(books), IndustryView.money(record), IndustryView.money(total), largest.label().toLowerCase(Locale.ROOT),
                    IndustryView.money(most)));
        }
        // ...and a good the books paid for at home that the month just run bought none of (B2's trace: the money is the month the
        // books closed on, the units and the trades the month the plants just ran; a full larder asks nothing, Sector's pantry ask),
        // so it has no seller on this month's record: said, so "no seller recorded" is not read as a purchase nobody sold.
        if (v.counted()) {
            List<String> paid = new ArrayList<>();
            for (SectorView.Feed f : v.feeds()) {
                if (f.good() == null) continue;
                for (Part q : f.parts()) {
                    if (q.origin() == Origin.HOME && q.party() == null && q.units() == 0 && f.moneyOf(q) > SectorView.CENT) {
                        paid.add(f.good().label().toLowerCase(Locale.ROOT));
                        break;
                    }
                }
            }
            if (!paid.isEmpty()) {
                out.add((paid.size() == 1 ? paid.get(0) : paid.get(0) + " and " + (paid.size() - 1) + " more")
                        + ": paid for in the month the books closed on; the month just run bought none, so no seller is on its record");
            }
        }
        if (v.notice() != null) out.add(v.notice());
        return out;
    }

    /* =====================================================================
       THE STRIP: A CELL FOR EACH KIND OF WORKS, THE FEEDS, WHAT WAS SOLD, THE POWER, THE TANK, THE ADDED VALUE
       ===================================================================== */

    /** The colours of the added value's rows, in turn. */
    private static final String[] ROW_COLOURS = { "#4cc2b4", "#6fa8dc", "#c9b68f", "#e08a4a", "#a58fd9", "#d9af37", "#8fb3e0", "#b5654a" };

    /** The most rows an added-value cell holds; the smallest past it are one row, "n more rows". */
    static final int ROWS_MOST = 5;

    /** The strip's cells (pure), at most IndustryPicture.STRIP_MOST, in a fixed order: each kind of works, the feeds, what was sold, the power and fleet, the tank, the added value; where there are too many the least needed go first. */
    public static List<Cell> strip(View v) {
        List<Cell> cells = new ArrayList<>();
        List<Integer> priority = new ArrayList<>();
        if (v == null || !v.drawn()) return cells;
        boolean goods = v.form() == Form.GOODS;
        // The kinds of works.
        List<Works> kinds = new ArrayList<>();
        for (Works w : v.works()) if (w.standing() > 0) kinds.add(w);
        List<Works> bySize = new ArrayList<>(kinds);
        bySize.sort(Comparator.comparingDouble((Works w) -> -Math.max(v.worksIn(w), v.worksOut(w))));
        for (Works w : kinds) {
            Good made = null;
            for (Map.Entry<Good, Double> e : w.makes().entrySet()) if (e.getValue() > 0 && made == null) made = e.getKey();
            String colour = made != null ? colourOf(made) : "#8fb3e0";
            double run = Math.max(0, Math.min(1, w.run()));
            List<Row> rows = new ArrayList<>();
            rows.add(new Row("runs at", IndustryView.pct(w.run()), !(w.run() > 0)));
            if (w.binds() != null) rows.add(new Row("held by", w.binds(), true));
            BuildCard.Investors i = w.oneMore();
            if (i != null) {
                rows.add(new Row("one more", oneMoreWords(i).substring("one more: ".length()), i.own() != null));
                rows.add(new Row("it would earn", IndustryView.money(i.estimate()) + " a month", i.estimate() < 0));
            }
            if (w.onSite() > 0) rows.add(new Row("on site", String.format("%,d", w.onSite()), false));
            String name = (w.template() == null ? v.sector().label() : w.name()) + " ×" + w.standing();
            cells.add(new Cell(name, colour, List.of(new Segment(run, colour, 1, false), new Segment(1 - run, RefineryView.FRAME, 1, false)), rows));
            priority.add(5 + bySize.indexOf(w));
        }
        // The feeds, by where they came from.
        double home = 0, abroad = 0, store = 0, homeMoney = 0, abroadMoney = 0, booked = 0;
        Map<String, Double> sellers = new LinkedHashMap<>();
        int kindsFed = 0;
        for (Feed f : v.feeds()) {
            boolean any = false;
            booked += f.money();
            for (Part p : f.parts()) {
                double d = v.feedDrawn(f, p);
                if (!(d > 0)) continue;
                any = true;
                if (p.origin() == Origin.WORLD) {
                    abroad += d;
                    abroadMoney += f.moneyOf(p);
                } else if (p.origin() == Origin.STORE) {
                    store += d;
                } else if (p.origin() == Origin.HOME) {
                    home += d;
                    homeMoney += f.moneyOf(p);
                    if (p.party() != null) sellers.merge(p.party(), d, Double::sum);
                }
            }
            if (any && f.good() != null) kindsFed++;
        }
        double fed = home + abroad + store;
        if (fed > 0) {
            List<Row> rows = new ArrayList<>();
            rows.add(new Row("bought", measure(v, home + abroad) + " · " + IndustryView.money(booked), false));
            List<Map.Entry<String, Double>> top = new ArrayList<>(sellers.entrySet());
            top.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));
            if (!top.isEmpty()) {
                List<String> names = new ArrayList<>();
                names.add(nodeName(null, v, "source:" + top.get(0).getKey()));
                // A name on its own line, a figure beside a short one: the panel's two cells across hold a line of about forty letters (UX25, BooksPanelCheck).
                rows.add(new Row("from the city", measure(v, home) + " · " + IndustryView.money(homeMoney), false));
                rows.add(new Row("most from", names.get(0) + (top.size() > 1 ? " +" + (top.size() - 1) : ""), false));
            }
            if (abroad > 0) rows.add(new Row("landed", measure(v, abroad) + " · " + IndustryView.money(abroadMoney), false));
            if (store > 0) rows.add(new Row("from the store", measure(v, store), false));
            String c = IndustryView.HOME;
            cells.add(new Cell(kindsFed > 0 ? "The feeds, " + kindsFed + (kindsFed == 1 ? " good" : " goods")
                    : "The feeds, " + v.feeds().size() + (v.feeds().size() == 1 ? " service" : " services"), c, List.of(new Segment(home / fed, c, 1, false),
                    new Segment(abroad / fed, c, 1, true), new Segment(store / fed, IndustryView.STORE, .6, false)), rows));
            priority.add(0);
        }
        // What was sold, by who took it.
        double sold = 0, shipped = 0, shippedMoney = 0, fromStore = 0;
        Map<String, double[]> buyers = new LinkedHashMap<>();
        for (Product pr : v.products()) {
            fromStore += pr.good() == null ? 0 : v.drawn(pr.good(), pr.fromStore());
            for (Part t : pr.takers()) {
                double d = v.takerDrawn(pr, t);
                if (!(d > 0) || t.origin() == Origin.CAPTIVE) continue;
                sold += d;
                if (t.origin() == Origin.WORLD) {
                    shipped += d;
                    shippedMoney += pr.moneyOf(t);
                } else {
                    double[] a = buyers.computeIfAbsent(partyOf(t), k -> new double[2]);
                    a[0] += d;
                    a[1] += pr.moneyOf(t);
                }
            }
        }
        if (sold > 0) {
            List<Row> rows = new ArrayList<>();
            List<Map.Entry<String, double[]>> top = new ArrayList<>(buyers.entrySet());
            top.sort((a, b) -> Double.compare(b.getValue()[0], a.getValue()[0]));
            double cityMoney = 0;
            for (double[] a : buyers.values()) cityMoney += a[1];
            if (sold - shipped > 0) rows.add(new Row("to the city", measure(v, sold - shipped) + " · " + IndustryView.money(cityMoney), false));
            if (!top.isEmpty()) rows.add(new Row("most to", nodeName(null, v, "taker:" + top.get(0).getKey()) + (top.size() > 1 ? " +" + (top.size() - 1) : ""), false));
            if (shipped > 0) rows.add(new Row("shipped", measure(v, shipped) + " · " + IndustryView.money(shippedMoney), false));
            if (goods && fromStore > 0) rows.add(new Row("from the store", measure(v, fromStore), false));
            String c = IndustryView.HOME;
            double homeSold = sold - shipped;
            cells.add(new Cell("Sold, " + measure(v, sold), c, List.of(new Segment(homeSold / sold, c, 1, false), new Segment(shipped / sold, c, .35, true)), rows));
            priority.add(1);
        }
        // The power and the fleet.
        IndustryView.Power power = v.power();
        double diesel = 0;
        for (Feed f : v.feeds()) if (f.good() == Good.DIESEL) diesel += f.units();
        if (power.made() > 0 || power.drawn() > 0 || diesel > 0) {
            double share = power.made() > 0 ? Math.max(0, Math.min(1, power.sold() / power.made())) : 0;
            List<Row> rows = new ArrayList<>();
            rows.add(new Row("drawn", IndustryView.kw(power.drawn()), false));
            rows.add(new Row("made", IndustryView.kw(power.made()), false));
            if (power.sold() > 0) rows.add(new Row("sold", IndustryView.kw(power.sold()), false));
            if (diesel > 0) rows.add(new Row("diesel", IndustryView.unitsWords(Good.DIESEL, diesel), false));
            cells.add(new Cell("Power and fleet", IndustryView.POWER, List.of(new Segment(1 - share, IndustryView.POWER, 1, false),
                    new Segment(share, IndustryView.POWER, .35, false)), rows));
            priority.add(4);
        }
        // The tank.
        if (!v.tank().held().isEmpty()) {
            List<Held> held = new ArrayList<>(v.tank().held());
            double all = 0;
            for (Held h : held) all += Math.max(0, h.units() * h.good().tonnesPerUnit());
            List<Segment> bar = new ArrayList<>();
            List<Row> rows = new ArrayList<>();
            for (int i = 0; i < held.size(); i++) {
                Held h = held.get(i);
                if (all > 0) bar.add(new Segment(Math.max(0, h.units() * h.good().tonnesPerUnit()) / all, colourOf(h.good()), 1, false));
                if (i < ROWS_MOST - 1 || held.size() == ROWS_MOST) rows.add(new Row(h.good().label().toLowerCase(Locale.ROOT), SectorView.unitsWords(h.good(), h.units()), false));
            }
            if (held.size() > ROWS_MOST) rows.add(new Row("and " + (held.size() - ROWS_MOST + 1) + " more", "", false));
            cells.add(new Cell("In the store at the month's end", IndustryView.STORE, bar, rows));
            priority.add(3);
        }
        // The added value, split by the income statement's rows.
        if (!goods && !v.added().isEmpty()) {
            double all = 0;
            for (SectorView.Added a : v.added()) all += Math.abs(a.amount());
            List<Segment> bar = new ArrayList<>();
            List<Row> rows = new ArrayList<>();
            List<SectorView.Added> rowsOf = new ArrayList<>(v.added());
            for (int i = 0; i < rowsOf.size(); i++) {
                SectorView.Added a = rowsOf.get(i);
                if (all > 0) bar.add(new Segment(Math.abs(a.amount()) / all, ROW_COLOURS[i % ROW_COLOURS.length], 1, false));
            }
            if (rowsOf.size() <= ROWS_MOST) {
                for (SectorView.Added a : rowsOf) rows.add(new Row(a.label().toLowerCase(Locale.ROOT), IndustryView.money(a.amount()), a.amount() < 0 && a.id().equals("profit")));
            } else {
                List<SectorView.Added> bySize2 = new ArrayList<>(rowsOf);
                bySize2.sort((a, b) -> Double.compare(Math.abs(b.amount()), Math.abs(a.amount())));
                List<SectorView.Added> top = new ArrayList<>(bySize2.subList(0, ROWS_MOST - 1));
                double rest = 0;
                for (SectorView.Added a : bySize2.subList(ROWS_MOST - 1, bySize2.size())) rest += a.amount();
                for (SectorView.Added a : rowsOf) if (top.contains(a)) rows.add(new Row(a.label().toLowerCase(Locale.ROOT), IndustryView.money(a.amount()), a.amount() < 0 && a.id().equals("profit")));
                rows.add(new Row((rowsOf.size() - ROWS_MOST + 1) + " more rows", IndustryView.money(rest), false));
            }
            cells.add(new Cell("Added here, " + IndustryView.money(v.addedMoney()), ROW_COLOURS[0], bar, rows));
            priority.add(2);
        }
        if (cells.size() <= IndustryPicture.STRIP_MOST) return Collections.unmodifiableList(cells);
        // Too many: the least needed (the highest priority number) go, the order of the rest kept.
        List<Integer> order = new ArrayList<>();
        for (int i = 0; i < cells.size(); i++) order.add(i);
        order.sort(Comparator.comparingInt(priority::get));
        java.util.Set<Integer> keep = new java.util.HashSet<>(order.subList(0, IndustryPicture.STRIP_MOST));
        List<Cell> out = new ArrayList<>();
        for (int i = 0; i < cells.size(); i++) if (keep.contains(i)) out.add(cells.get(i));
        return Collections.unmodifiableList(out);
    }
}
