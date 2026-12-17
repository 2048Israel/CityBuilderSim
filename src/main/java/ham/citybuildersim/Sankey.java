package ham.citybuildersim;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A flow as data (UX24, docs/queue/UX24.md; study UX19, set C, mockups 18 and 19): nodes standing in
 * columns, the links between them each a figure the model keeps, and their layout to scale, which
 * ui.SankeyPane draws and every later flow (the Bank's sheet, Trade's goods by partner, a plant's
 * month) is drawn on.
 *
 * <p>WHY. Until UX24 the game had three ribbon drawings of its own, each with its arithmetic in the
 * screen: Trade's river (TradeScreen.bopRiver, its bands worked out in TradeScreen.river()), the
 * refinery's and the materials industries' pictures (RefineryView.Picture, IndustryPicture), and the
 * Operations card (SectorScreen.flowCard), which was columns with chevrons and no ribbons at all.
 * Nothing held a band to the figure it drew: the river's bands were floored at two px and summed by
 * nobody, and the redesign wanted a dozen flows more (Jerus, 2 December: "diagrams like
 * sankeydiagrams"). Here a flow is data, pure, and SankeyCheck holds it: every node with ins and
 * outs foots within the unit's tolerance ({@link #foot()}), a negative is never drawn but listed
 * ({@link #refused()}), and the layout's widths sum to the figures they split.
 *
 * <p>THE RULES. A zero amount draws nothing. A negative amount is never drawn: the model that builds
 * a Sankey puts a figure where its sign sends it (income from abroad is in when received and out when
 * paid), and one that arrives negative anyway is refused and listed. A figure that is a difference
 * (the month's surplus or deficit, a plant's margin, a loss, an allowance) is a {@link Kind#CLOSING}
 * band on the side that makes it positive, and it is worked out in one place only, here, by
 * {@link Builder#close}: never in a screen. Tones name the areas of ui.Palette (its fields' names:
 * "BUSINESS", "MONEY"), never a verdict.
 *
 * <p>Pure: built from figures handed in; reads nothing and changes nothing. Records compare by value,
 * so a pane told the same Sankey twice paints nothing.
 */
public record Sankey(Unit unit, List<Node> nodes, List<Link> links, List<Refused> refused, Style style, boolean showEmpty, double tolerance) {

    public Sankey(Unit unit, List<Node> nodes, List<Link> links, List<Refused> refused, Style style, boolean showEmpty) {
        this(unit, nodes, links, refused, style, showEmpty, unit.tolerance);
    }

    public Sankey(Unit unit, List<Node> nodes, List<Link> links, List<Refused> refused, Style style) {
        this(unit, nodes, links, refused, style, false);
    }

    /* ================================================================
       THE PARTS
       ================================================================ */

    /** What a band is: a flow, a flow from or to abroad (hatched in its colour), or a closing figure, a difference (outlined and hatched). */
    public enum Kind { FLOW, ABROAD, CLOSING }

    /** What the widths are, and how near two sums must stand to foot. */
    public enum Unit {
        /** Money, in thousands as the model keeps it: a cent. */
        MONEY(1e-5),
        /** A good's own units: one unit. */
        UNITS(1);

        /** How far a node's ins and outs may stand apart and foot. */
        public final double tolerance;

        Unit(double tolerance) { this.tolerance = tolerance; }
    }

    /** The picture a node carries beside its words; the pane draws each from ui.Icons (SECTOR and GOOD read the key after the node key's last ':'). */
    public enum Icon { NONE, CITY, GLOBE, COIN, SECTOR, GOOD, WORK, PLANT, HOUSEHOLDS, GOVERNMENT, BANK }

    /**
     * A node.
     *
     * @param key     what links name it by, unique in the Sankey
     * @param label   what it is called on the drawing
     * @param column  where it stands, 0 the first
     * @param tone    the ui.Palette field its colour is, by area (B7: never a verdict)
     * @param icon    the picture beside its words
     * @param door    the page a tap opens, the screen's own word for it, or null
     * @param closing a figure that is a difference: outlined and hatched, not filled
     * @param note    what it says under the pointer past its name and figure (a good's units, the goods most of it was), or null
     */
    public record Node(String key, String label, int column, String tone, Icon icon, String door, boolean closing, String note) {
        public Node(String key, String label, int column, String tone, Icon icon, String door, boolean closing) {
            this(key, label, column, tone, icon, door, closing, null);
        }
    }

    /** A band from one node to another, in a later column; its amount in the Sankey's unit. */
    public record Link(String from, String to, double amount, Kind kind, String key, String note) {
        public Link(String from, String to, double amount, Kind kind) { this(from, to, amount, kind, null, null); }
    }

    /** A band not drawn, and why: a negative, a figure that is not one, an end that is no node, or a link that does not run forward. */
    public record Refused(Link link, String why) { }

    /** A node whose ins and outs stand further apart than the unit's tolerance. */
    public record Miss(String node, double in, double out) {
        public double gap() { return in - out; }
    }

    /* ================================================================
       THE FIGURES
       ================================================================ */

    public Sankey {
        nodes = List.copyOf(nodes);
        links = List.copyOf(links);
        refused = List.copyOf(refused);
        if (style == null) style = Style.PANEL;
    }

    /** The same flow drawn to another style (the panel's label room, or Wide's). */
    public Sankey withStyle(Style s) {
        return new Sankey(unit, nodes, links, refused, s, showEmpty, tolerance);
    }

    /** The same flow with new node labels and notes. */
    public Sankey withNodes(List<Node> replacements) {
        return new Sankey(unit, replacements, links, refused, style, showEmpty, tolerance);
    }

    /** The node of this key, or null. */
    public Node node(String key) {
        for (Node n : nodes) if (n.key().equals(key)) return n;
        return null;
    }

    /** What the bands into this node come to. */
    public double in(String key) {
        double t = 0;
        for (Link l : links) if (l.to().equals(key)) t += l.amount();
        return t;
    }

    /** What the bands out of this node come to. */
    public double out(String key) {
        double t = 0;
        for (Link l : links) if (l.from().equals(key)) t += l.amount();
        return t;
    }

    /** A node's figure: the larger of its ins and its outs (a node is drawn that tall). */
    public double value(String key) {
        return Math.max(in(key), out(key));
    }

    /** The bands of a kind, summed. */
    public double sum(Kind kind) {
        double t = 0;
        for (Link l : links) if (l.kind() == kind) t += l.amount();
        return t;
    }

    /** A band's share of what leaves the node it comes from (what the pane says under the pointer); NaN when nothing leaves it. */
    public double share(Link l) {
        double o = out(l.from());
        return o > 0 ? l.amount() / o : Double.NaN;
    }

    /** Whether nothing is drawn. */
    public boolean empty() {
        return links.isEmpty();
    }

    /** Every node with both ins and outs whose two sums stand further apart than the unit's tolerance. Every Sankey the game draws has none. */
    public List<Miss> foot() {
        List<Miss> out = new ArrayList<>();
        for (Node n : nodes) {
            boolean ins = false, outs = false;
            for (Link l : links) {
                if (l.to().equals(n.key())) ins = true;
                if (l.from().equals(n.key())) outs = true;
            }
            if (!ins || !outs) continue;
            double a = in(n.key()), b = out(n.key());
            if (Math.abs(a - b) > tolerance) out.add(new Miss(n.key(), a, b));
        }
        return out;
    }

    /** The columns the nodes stand in: one more than the last a node names. */
    public int columns() {
        int c = 0;
        for (Node n : nodes) c = Math.max(c, n.column() + 1);
        return c;
    }

    /** How tall the drawing must be so each column's labels, pushed apart, stand inside it: at least {@code least}. */
    public double tallFor(double least) {
        Map<Integer, Integer> perColumn = new HashMap<>();
        for (Node n : nodes) if (drawn(n.key())) perColumn.merge(n.column(), 1, Integer::sum);
        int most = 0;
        for (int c : perColumn.values()) most = Math.max(most, c);
        return Math.max(least, most * style.labelTall() + style.top() + style.bottom());
    }

    /** Whether a node has a band drawn to or from it. */
    public boolean drawn(String key) {
        if (showEmpty && node(key) != null) return true;
        for (Link l : links) if (l.from().equals(key) || l.to().equals(key)) return true;
        return false;
    }

    /* ================================================================
       THE BUILDER
       ================================================================ */

    public static Builder builder(Unit unit) {
        return new Builder(unit, unit.tolerance);
    }

    /** A money flow whose figures are in the city's current currency. */
    public static Builder money(double moneyUnit) {
        return new Builder(Unit.MONEY, Unit.MONEY.tolerance / moneyUnit);
    }

    /** A Sankey put together node by node and band by band; build() keeps what may be drawn and lists what may not. */
    public static final class Builder {
        private final Unit unit;
        private final double tolerance;
        private final Map<String, Node> nodes = new LinkedHashMap<>();
        private final List<Link> links = new ArrayList<>();
        private final List<Refused> refused = new ArrayList<>();
        private Style style = Style.PANEL;
        private boolean returns, showEmpty;

        /** Opt in to genuine trades within a stage or back to an earlier one (UX26). The default still refuses them. */
        public Builder returns() { returns = true; return this; }

        /** Draw the structure even where no money flowed, including the month after a load (UX26). */
        public Builder showEmpty() { showEmpty = true; return this; }

        Builder(Unit unit, double tolerance) {
            this.unit = unit;
            this.tolerance = tolerance;
        }

        public double tolerance() { return tolerance; }

        /** A node; a key given twice keeps the first. */
        public Builder node(Node n) {
            nodes.putIfAbsent(n.key(), n);
            return this;
        }

        public Builder node(String key, String label, int column, String tone, Icon icon, String door, boolean closing, String note) {
            return node(new Node(key, label, column, tone, icon, door, closing, note));
        }

        /**
         * A node given before, its words changed and nothing else (its place among the nodes, its column, tone, icon and door kept): for a
         * node whose name depends on how it closed (HouseholdFlow's take-home, which carries the closing band when the month cost more than
         * came in, REV-HHS1 3). Nothing where no node has the key.
         */
        public Builder relabel(String key, String label, String note) {
            nodes.computeIfPresent(key, (k, n) -> new Node(n.key(), label, n.column(), n.tone(), n.icon(), n.door(), n.closing(), note));
            return this;
        }

        public Builder style(Style s) {
            style = s;
            return this;
        }

        public Builder flow(String from, String to, double amount) { return link(from, to, amount, Kind.FLOW); }

        public Builder abroad(String from, String to, double amount) { return link(from, to, amount, Kind.ABROAD); }

        public Builder closing(String from, String to, double amount) { return link(from, to, amount, Kind.CLOSING); }

        /** A band: drawn when positive, nothing when zero, refused when negative or not a number. Its ends are checked at build(). */
        public Builder link(String from, String to, double amount, Kind kind) {
            return link(new Link(from, to, amount, kind));
        }

        /** A named link, preserving separate goods that share both ends and the same money. */
        public Builder link(Link l) {
            if (l.amount() == 0) return this;
            if (!Double.isFinite(l.amount())) refused.add(new Refused(l, "not a figure"));
            else if (l.amount() < 0) refused.add(new Refused(l, "negative"));
            else links.add(l);
            return this;
        }

        /** What the bands into this node come to so far. */
        public double in(String key) {
            double t = 0;
            for (Link l : links) if (l.to().equals(key)) t += l.amount();
            return t;
        }

        /** What the bands out of this node come to so far. */
        public double out(String key) {
            double t = 0;
            for (Link l : links) if (l.from().equals(key)) t += l.amount();
            return t;
        }

        /**
         * Closes a node that would not foot: where its outs pass its ins, a CLOSING band from {@code before} into it; where its ins
         * pass its outs, one from it into {@code after}. The one place a band is a difference. Within the unit's tolerance nothing
         * is added. Returns the difference, outs less ins.
         */
        public double close(String key, Node before, Node after) {
            double gap = out(key) - in(key);
            if (gap > tolerance) {
                node(before);
                closing(before.key(), key, gap);
            } else if (gap < -tolerance) {
                node(after);
                closing(key, after.key(), -gap);
            }
            return gap;
        }

        public Sankey build() {
            List<Link> kept = new ArrayList<>();
            for (Link l : links) {
                Node a = nodes.get(l.from()), b = nodes.get(l.to());
                if (a == null || b == null) refused.add(new Refused(l, "no node " + (a == null ? l.from() : l.to())));
                else if (!returns && b.column() <= a.column()) refused.add(new Refused(l, "runs back"));
                else kept.add(l);
            }
            return new Sankey(unit, new ArrayList<>(nodes.values()), kept, refused, style, showEmpty, tolerance);
        }
    }

    /* ================================================================
       THE LAYOUT
       ================================================================ */

    /** The thinnest a band is drawn, px: a band thinner at the scale is drawn this thick and the sums are untouched (its count is {@link Layout#hairline()}). */
    public static final double MIN_PX = 2;

    /** Where a label stands against its anchor: its words ending there, starting there, or centred on it over a ribbon. */
    public enum Side { LEFT, RIGHT, CENTER }

    /**
     * How a Sankey is drawn: the heads over its columns, where the columns stand, and the sizes, px.
     *
     * @param heads      the words over each column, in order; fewer than the columns leaves the rest bare
     * @param at         where each column stands between the label rooms, 0 the first and 1 the last; empty spreads them evenly
     * @param nodeWidth  a node's width
     * @param gap        between two nodes of a column
     * @param top        above the first node of the tallest column
     * @param bottom     below its last
     * @param side       the label room outside the first and last columns, each side (text stays its size: it never zooms)
     * @param labelTall  a label's height, a name over a figure: labels of a column are pushed this far apart at the least
     * @param labelWidth a label's width beside a middle column
     */
    public record Style(List<String> heads, List<Double> at, double nodeWidth, double gap, double top, double bottom,
                        double side, double labelTall, double labelWidth) {
        public Style {
            heads = List.copyOf(heads);
            at = List.copyOf(at);
        }

        /** The panel's: the river's label room in the panel (what TradeScreen's RIVER_LABEL was, UX12). */
        public static final Style PANEL = new Style(List.of(), List.of(), 11, 3, 4, 4, 136, 28, 120);

        /** Wide's: the river's 160 px of words. */
        public static final Style WIDE = new Style(List.of(), List.of(), 11, 3, 4, 4, 160, 28, 140);

        public Style withHeads(List<String> h) {
            return new Style(h, at, nodeWidth, gap, top, bottom, side, labelTall, labelWidth);
        }

        public Style withSide(double s, double width) {
            return new Style(heads, at, nodeWidth, gap, top, bottom, s, labelTall, width);
        }

        /** The same style with the other's sizes (the panel's or Wide's) and its own heads and columns. */
        public Style sizedAs(Style o) {
            return new Style(heads, at, o.nodeWidth, o.gap, o.top, o.bottom, o.side, o.labelTall, o.labelWidth);
        }
    }

    /** A node drawn: its box and the sums of its bands. */
    public record Box(String key, double x, double y, double w, double h, double in, double out) {
        public double middle() { return y + h / 2; }
        public double right() { return x + w; }
    }

    /**
     * A band drawn: two curves with their handles at the middle x, from {@code (x1, a0..a1)} on one node's right edge to
     * {@code (x2, b0..b1)} on another's left (the shape RefineryView.Ribbon has).
     */
    public record Ribbon(Link link, double x1, double a0, double a1, double x2, double b0, double b1, boolean hairline) {
        public double thickness() { return a1 - a0; }
    }

    /** A label's place: its node, its anchor x, its top, its side, whether it stands over a ribbon with a halo, and its width. */
    public record Tag(String key, double x, double y, Side side, boolean halo, double width) { }

    /** A column's head: its words and the x of the column's middle. */
    public record Head(String words, double x) { }

    /** The bands drawn at MIN_PX at a layout's scale: how many and what they come to. */
    public record Hairline(int count, double sum) { }

    /** A Sankey laid out at a size: the scale in px a unit, each node's box, each band's ends, each label's place, the heads. */
    public record Layout(double width, double height, double scale, List<Box> boxes, List<Ribbon> ribbons, List<Tag> tags,
                         List<Head> heads) {
        public Layout {
            boxes = List.copyOf(boxes);
            ribbons = List.copyOf(ribbons);
            tags = List.copyOf(tags);
            heads = List.copyOf(heads);
        }

        /** The box of this node, or null when it is not drawn. */
        public Box box(String key) {
            for (Box b : boxes) if (b.key().equals(key)) return b;
            return null;
        }

        /** The label of this node, or null. */
        public Tag tag(String key) {
            for (Tag t : tags) if (t.key().equals(key)) return t;
            return null;
        }

        /** The bands drawn at MIN_PX at this layout's scale: their count and their sum. */
        public Hairline hairline() {
            int n = 0;
            double sum = 0;
            for (Ribbon r : ribbons) {
                if (!r.hairline()) continue;
                n++;
                sum += r.link().amount();
            }
            return new Hairline(n, sum);
        }
    }

    /** Laid out at a size in its own style. */
    public Layout layout(double width, double height) {
        return layout(width, height, style);
    }

    /**
     * Laid out at a size (pure). Columns stand where the style puts them; a node is as tall as the larger of its ins and outs at
     * the scale, its bands stacked in link order at both ends, a band under MIN_PX drawn at MIN_PX; the scale is the largest at
     * which every column, its gaps and its hairlines, stands inside the height. Labels stand outside the first and last columns and
     * over the middle ones with a halo, pushed apart within each column and kept inside the height.
     */
    public Layout layout(double width, double height, Style st) {
        int cols = columns();
        List<Node> shown = new ArrayList<>();
        for (Node n : nodes) if (drawn(n.key())) shown.add(n);
        List<List<Node>> byColumn = new ArrayList<>();
        for (int c = 0; c < cols; c++) byColumn.add(new ArrayList<>());
        for (Node n : shown) byColumn.get(n.column()).add(n);

        double room = Math.max(0, height - st.top() - st.bottom());
        double span = Math.max(0, width - 2 * st.side() - st.nodeWidth());
        double[] colX = new double[cols];
        for (int c = 0; c < cols; c++) {
            double f = c < st.at().size() ? st.at().get(c) : cols == 1 ? .5 : (double) c / (cols - 1);
            colX[c] = st.side() + f * span;
        }

        Map<String, Double> value = new HashMap<>();
        for (Node n : shown) value.put(n.key(), value(n.key()));

        // The scale: the largest at which each column, its gaps and its bands at MIN_PX, stands inside the room.
        double scale = Double.POSITIVE_INFINITY;
        for (List<Node> col : byColumn) {
            double sum = 0;
            for (Node n : col) sum += value.get(n.key());
            if (sum <= 0) continue;
            scale = Math.min(scale, Math.max(0, room - st.gap() * (col.size() - 1)) / sum);
        }
        if (!Double.isFinite(scale)) scale = 0;
        Map<String, Double> tall = new HashMap<>();
        for (int round = 0; round < 12; round++) {
            heights(shown, scale, tall);
            double worst = 1;
            for (List<Node> col : byColumn) {
                if (col.isEmpty()) continue;
                double gaps = st.gap() * (col.size() - 1), t = 0;
                for (Node n : col) t += tall.get(n.key());
                double fits = room - gaps;
                if (fits > 0 && t > fits + 1e-9) worst = Math.max(worst, t / fits);
            }
            if (worst <= 1 + 1e-12) break;
            scale /= worst;
        }
        heights(shown, scale, tall);

        // The boxes, each column centred in the room.
        Map<String, Box> boxes = new LinkedHashMap<>();
        for (int c = 0; c < cols; c++) {
            List<Node> col = byColumn.get(c);
            if (col.isEmpty()) continue;
            double t = st.gap() * (col.size() - 1);
            for (Node n : col) t += tall.get(n.key());
            double y = st.top() + Math.max(0, (room - t) / 2);
            for (Node n : col) {
                double h = tall.get(n.key());
                boxes.put(n.key(), new Box(n.key(), colX[c], y, st.nodeWidth(), h, in(n.key()), out(n.key())));
                y += h + st.gap();
            }
        }

        // The bands, stacked in link order at both ends.
        Map<String, Double> outAt = new HashMap<>(), inAt = new HashMap<>();
        for (Box b : boxes.values()) {
            outAt.put(b.key(), b.y());
            inAt.put(b.key(), b.y());
        }
        List<Ribbon> ribbons = new ArrayList<>();
        for (Link l : links) {
            Box a = boxes.get(l.from()), b = boxes.get(l.to());
            double t = thickness(l.amount(), scale);
            double a0 = outAt.get(a.key()), b0 = inAt.get(b.key());
            outAt.put(a.key(), a0 + t);
            inAt.put(b.key(), b0 + t);
            ribbons.add(new Ribbon(l, a.right(), a0, a0 + t, b.x(), b0, b0 + t, l.amount() * scale < MIN_PX));
        }

        // The labels: outside the first and last columns, over the middle ones; pushed apart in each column, inside the height.
        List<Tag> tags = new ArrayList<>();
        for (int c = 0; c < cols; c++) {
            List<Node> col = byColumn.get(c);
            if (col.isEmpty()) continue;
            double[] tops = new double[col.size()];
            double floor = 0;
            for (int i = 0; i < tops.length; i++) {
                tops[i] = Math.max(floor, boxes.get(col.get(i).key()).middle() - st.labelTall() / 2);
                floor = tops[i] + st.labelTall();
            }
            double foot = height;
            for (int i = tops.length - 1; i >= 0; i--) {
                tops[i] = Math.max(0, Math.min(tops[i], foot - st.labelTall()));
                foot = tops[i];
            }
            boolean first = c == 0, last = c == cols - 1 && cols > 1;
            for (int i = 0; i < tops.length; i++) {
                Box b = boxes.get(col.get(i).key());
                if (first) tags.add(new Tag(b.key(), b.x() - 6, tops[i], Side.LEFT, false, Math.max(0, st.side() - 8)));
                else if (last) tags.add(new Tag(b.key(), b.right() + 6, tops[i], Side.RIGHT, false, Math.max(0, width - b.right() - 8)));
                else tags.add(new Tag(b.key(), b.x() + b.w() / 2, tops[i], Side.CENTER, true, st.labelWidth()));
            }
        }

        List<Head> heads = new ArrayList<>();
        for (int c = 0; c < cols && c < st.heads().size(); c++) heads.add(new Head(st.heads().get(c), colX[c] + st.nodeWidth() / 2));

        return new Layout(width, height, scale, new ArrayList<>(boxes.values()), ribbons, tags, heads);
    }

    /** A band's thickness at a scale: its amount at the scale, MIN_PX at the least. */
    public static double thickness(double amount, double scale) {
        return Math.max(MIN_PX, amount * scale);
    }

    /** Each shown node's height at a scale: the larger of its bands in and out, each at MIN_PX at the least, stacked. */
    private void heights(List<Node> shown, double scale, Map<String, Double> tall) {
        for (Node n : shown) {
            double in = 0, out = 0;
            for (Link l : links) {
                if (l.to().equals(n.key())) in += thickness(l.amount(), scale);
                if (l.from().equals(n.key())) out += thickness(l.amount(), scale);
            }
            tall.put(n.key(), Math.max(showEmpty ? style.labelTall() : 0, Math.max(in, out)));
        }
    }

    /** The nodes of one column, in order. */
    public List<Node> column(int c) {
        List<Node> out = new ArrayList<>();
        for (Node n : nodes) if (n.column() == c) out.add(n);
        return Collections.unmodifiableList(out);
    }
}
