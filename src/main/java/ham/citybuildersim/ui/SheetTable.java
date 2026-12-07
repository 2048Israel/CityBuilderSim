package ham.citybuildersim.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Supplier;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * The wide sheet's table (batch UX11, mockup 3): a first column that stays where it is, the others in named groups
 * with their unit under their heading, every second row shaded, and a totals row; drawn from a {@link Sheet}, which
 * is figures and words and no picture.
 *
 * <p>WHY. The tables of Finances were grids of up to thirteen columns of 9 px figures in one scroller: scrolled across,
 * a row's name went with the rest and its figures were nobody's; a column was what it was by its heading alone; and
 * the book's was the only one with a total. Each was drawn by its own code, so a table could be asked nothing: a
 * headline that should be a column's sum was checked by nobody. A {@link Sheet} is made from the model's getters by
 * {@link FinanceSheets}, a check adds its columns up, and this class draws any of them: a row or a column it was not
 * written for is drawn like the rest.
 *
 * <p>Every row is as high as its kind says, so the first column and the others stand level without either asking the
 * other, and a kept redraw moves nothing.
 */
final class SheetTable {

    /** The size of a figure in the table. */
    static final int FIGURE = Palette.SIZE_HEADING + 1;

    /** How high a row is: of one line, of two, a section's heading, the totals. */
    static final double ROW = 32, ROW_OF_TWO = 44, SECTION = 28, TOTAL = 38, TOTAL_OF_TWO = 48;

    /** How high the two rows of headings are: the groups', and the columns' with the unit under. */
    static final double GROUPS = 24, HEADS = 40;

    /** The room inside a cell, left and right. */
    static final double PAD = 10;

    /** The room the bar across takes under the rows. */
    private static final double BAR = 14;

    /** How many rows are drawn before the rest wait behind "Show the other". */
    static final int SHOWN = 60;

    private SheetTable() { }

    /* ----- what a table is ----- */

    /** One column: what it is kept under, its heading, the unit under the heading (empty: none), its width, and whether it is words, which stand at the left. */
    record Column(String id, String head, String unit, double wide, boolean words) {
        static Column of(String id, String head, String unit, double wide) { return new Column(id, head, unit, wide, false); }
    }

    /** Columns under one heading; no name draws none. */
    record Group(String name, List<Column> columns) { }

    /**
     * One cell: its words, the figure they write (NaN for words alone), its colour (null: the body's), a quiet word under it,
     * what hovering says, and what is drawn in place of the words (a bar, a button), or null.
     */
    record Cell(String text, double raw, String tone, String under, String tip, Supplier<? extends Region> drawn) {
        static Cell of(String text, double raw) { return new Cell(text, raw, null, null, null, null); }

        static Cell words(String text) { return new Cell(text, Double.NaN, null, null, null, null); }

        static Cell drawn(double raw, Supplier<? extends Region> drawn) { return new Cell("", raw, null, null, null, drawn); }

        Cell in(String tone) { return new Cell(text, raw, tone, under, tip, drawn); }

        Cell over(String under, String tip) { return new Cell(text, raw, tone, under, tip, drawn); }
    }

    /**
     * One row: what it is kept under, its name, the line under the name, its tag and the tag's colour, its cells in the columns' order, what hovering
     * its name says, and where a click goes; `news`, in the money's blue beside its sub, is what happened in the month just landed, and `lands` whether
     * it grows and settles as the month does; `asked` is what a box finds it by beside its name (null: its sub and its tag); a null is none. A row `inside` another is one of those its figures are the sum of: it is drawn in from
     * the edge, and a column's sum leaves it out.
     */
    record Row(Object id, String name, String sub, String tag, String tagTone, List<Cell> cells, String tip, Runnable open, boolean section, boolean inside, String news, boolean lands, String asked) {
        static Row of(Object id, String name, String sub, List<Cell> cells, Runnable open) {
            return new Row(id, name, sub, null, null, cells, null, open, false, false, null, false, null);
        }

        /** A heading between rows: its words, and no cells. */
        static Row section(String name) { return new Row("section:" + name, name, null, null, null, List.of(), null, null, true, false, null, false, null); }

        Row tagged(String tag, String tone) { return new Row(id, name, sub, tag, tone, cells, tip, open, section, inside, news, lands, asked); }

        Row tipped(String tip) { return new Row(id, name, sub, tag, tagTone, cells, tip, open, section, inside, news, lands, asked); }

        Row within() { return new Row(id, name, sub, tag, tagTone, cells, tip, open, section, true, news, lands, asked); }

        Row said(String news, boolean lands) { return new Row(id, name, sub, tag, tagTone, cells, tip, open, section, inside, news, lands, asked); }

        Row askedBy(String asked) { return new Row(id, name, sub, tag, tagTone, cells, tip, open, section, inside, news, lands, asked); }

        double high() { return section ? SECTION : two() ? ROW_OF_TWO : ROW; }

        /** Whether a line stands under its name or under any of its figures. */
        boolean two() {
            if (sub != null) return true;
            for (Cell c : cells) if (c != null && c.under() != null && !c.under().isEmpty()) return true;
            return false;
        }
    }

    /** A table: what its first column is, the column's least width, its groups of columns, its rows, and its totals (null: none). */
    record Sheet(String first, double firstWide, List<Group> groups, List<Row> rows, Row total) {
        /** Every column, in order. */
        List<Column> columns() {
            List<Column> all = new ArrayList<>();
            for (Group g : groups) all.addAll(g.columns());
            return all;
        }

        /** Where a column stands; -1 for one the table has not got. */
        int at(String id) {
            List<Column> all = columns();
            for (int i = 0; i < all.size(); i++) if (all.get(i).id().equals(id)) return i;
            return -1;
        }

        /** A row's cell in a column: the figure it writes; NaN for none. */
        double raw(Row row, String id) {
            int i = at(id);
            return i < 0 || i >= row.cells().size() ? Double.NaN : row.cells().get(i).raw();
        }

        /** A column's rows, added up: what its total has to be. */
        double sum(String id) {
            double sum = 0;
            for (Row r : rows) {
                double v = raw(r, id);
                if (!r.section() && !r.inside() && Double.isFinite(v)) sum += v;
            }
            return sum;
        }

        /** How many rows it has, its headings and the rows inside another left out. */
        int lines() {
            int n = 0;
            for (Row r : rows) if (!r.section() && !r.inside()) n++;
            return n;
        }

        /** The first of its rows that opens something, opened (a box's Enter); false when none does. */
        boolean openFirst() {
            for (Row r : rows) {
                if (r.section() || r.open() == null) continue;
                r.open().run();
                return true;
            }
            return false;
        }

        /** The rows whose name and what they are asked by (their tag and the line under it, or Row.asked()) have every word of `asked`, whatever the case; a heading stays when a row under it does. The totals are the whole table's, so a table asked for some of its rows has none. */
        Sheet found(String asked) {
            if (asked == null || asked.isBlank()) return this;
            String[] words = asked.toLowerCase(java.util.Locale.ROOT).trim().split("\\s+");
            List<Row> kept = new ArrayList<>();
            Row heading = null;
            for (Row r : rows) {
                if (r.section()) {
                    heading = r;
                    continue;
                }
                String by = r.asked() != null ? r.asked() : (r.sub() == null ? "" : r.sub()) + " " + (r.tag() == null ? "" : r.tag());
                String all = (r.name() + " " + by).toLowerCase(java.util.Locale.ROOT);
                boolean has = true;
                for (String w : words) has &= all.contains(w);
                if (!has) continue;
                if (heading != null) kept.add(heading);
                heading = null;
                kept.add(r);
            }
            return new Sheet(first, firstWide, groups, kept, null);
        }
    }

    /* ----- what is drawn ----- */

    /** The key in a drawn table's properties for its {@link Sheet}, for a bench to read what is on the screen. */
    static final String SHEET = "sheet.table";

    /** The property both halves of a row that opens something carry: its id. */
    static final String DOOR = "sheet row";

    /** The table, every row of it. */
    static Region of(Sheet s) { return of(s, true, null, null); }

    /** ...and told of each row's first cell as it is drawn (`seen`: the row's id and the node), for a door that scrolls to a row. */
    static Region of(Sheet s, BiConsumer<Object, Node> seen) { return of(s, true, null, seen); }

    /** The table: `all` its rows, or the first {@link #SHOWN} and a line that shows the rest (`more`). */
    static Region of(Sheet s, boolean all, Runnable more) { return of(s, all, more, null); }

    /** ...or so many of them (0: every one), and the line that shows the rest. */
    static Region of(Sheet s, int shown, Runnable more) { return of(s, shown, more, null); }

    private static Region of(Sheet s, boolean all, Runnable more, BiConsumer<Object, Node> seen) { return of(s, all ? 0 : SHOWN, more, seen); }

    private static Region of(Sheet s, int shown, Runnable more, BiConsumer<Object, Node> seen) {
        boolean cut = shown > 0 && s.rows().size() > shown;
        List<Row> rows = cut ? s.rows().subList(0, shown) : s.rows();
        VBox first = Kept.column(0), rest = Kept.column(0);
        List<Node> firsts = new ArrayList<>(), rests = new ArrayList<>();
        double wide = 0;
        for (Column c : s.columns()) wide += c.wide();
        // A table of one nameless group has no row of groups' headings.
        double groups = groupsHigh(s.groups());
        firsts.add(Kept.scope("first head", () -> firstHead(s.first(), groups)));
        rests.add(Kept.scope("heads", () -> heads(s.groups(), groups)));
        double high = groups + HEADS;
        int shade = 0;
        for (Row r : rows) {
            boolean shaded = !r.section() && shade++ % 2 == 1;
            // Kept (KP5): a row is a scope keyed by what it is, its two halves in it, so a row that comes or goes shifts no other's nodes.
            Kept.scope(r.id(), () -> pair(firsts, rests, r, s, r.section() ? Palette.PINNED : shaded ? Palette.PANEL : "transparent", false));
            high += high(r, s.firstWide(), false);
            if (seen != null && !r.section()) seen.accept(r.id(), firsts.get(firsts.size() - 1));
        }
        if (cut) {
            firsts.add(Kept.scope("more", () -> more(s.rows().size() - shown, more)));
            rests.add(Kept.scope("more room", () -> {
                Region room = Kept.region();
                fix(room, -1, ROW);
                return room;
            }));
            high += ROW;
        }
        if (s.total() != null) {
            Kept.scope("the total", () -> pair(firsts, rests, s.total(), s, Palette.PINNED, true));
            high += s.total().two() ? TOTAL_OF_TWO : TOTAL;
        }
        Kept.set(first.getChildren(), firsts);
        Kept.set(rest.getChildren(), rests);
        first.setMinWidth(s.firstWide());
        first.setPrefWidth(s.firstWide());
        first.setMaxWidth(Double.MAX_VALUE);
        first.setFillWidth(true);
        HBox.setHgrow(first, Priority.ALWAYS);
        rest.setMinWidth(wide);
        rest.setPrefWidth(wide);
        ScrollPane across = Kept.of(ScrollPane.class, ScrollPane::new);
        across.setContent(rest);
        across.setFitToHeight(true);
        across.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        across.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        across.setStyle("-fx-background-color: transparent; -fx-background: transparent; -fx-padding: 0; -fx-border-color: "
                + Palette.EDGE + "; -fx-border-width: 0 0 0 1;");
        across.setMinWidth(0);
        across.setPrefWidth(wide + FRAME);
        across.setMaxWidth(wide + FRAME);
        across.getProperties().put(HIGH, high);
        across.getProperties().put(WIDE, wide);
        if (Kept.isNew(across)) across.viewportBoundsProperty().addListener((o, was, now) -> fit(across));
        fit(across);
        HBox table = Kept.row(0, first, across);
        table.setAlignment(Pos.TOP_LEFT);
        table.setMaxWidth(Double.MAX_VALUE);
        table.getProperties().put(SHEET, s);
        return table;
    }

    /** How far in a row inside another stands. */
    private static final double IN = 20;

    /** What the scroller's own edge takes of its width. */
    private static final double FRAME = 3;

    /** The keys in the scroller's properties for how high and how wide what it holds is. */
    private static final String HIGH = "sheet.high", WIDE = "sheet.wide";

    /** The scroller as high as its rows, and the bar's room under them when the rows are wider than it is. */
    private static void fit(ScrollPane across) {
        double high = (Double) across.getProperties().get(HIGH), wide = (Double) across.getProperties().get(WIDE);
        double seen = across.getViewportBounds().getWidth();
        double to = high + (seen > 0 && wide > seen + 1 ? BAR : 0) + 2;
        // Set when unchanged too, through the properties, which then changes nothing, so that a kept scroller's draw still owns its height
        // (Kept.loosen(), KMW1); a setter asks a layout at every call until its property is made (REV-KMW1).
        across.minHeightProperty().set(to);
        across.prefHeightProperty().set(to);
        across.maxHeightProperty().set(to);
    }

    private static void fix(Region r, double wide, double high) {
        if (wide >= 0) {
            r.setMinWidth(wide);
            r.setPrefWidth(wide);
            r.setMaxWidth(wide);
        }
        r.setMinHeight(high);
        r.setPrefHeight(high);
        r.setMaxHeight(high);
    }

    /** A cell's padding, left and right. */
    private static final String PADDED = "-fx-padding: 0 " + PAD + " 0 " + PAD + ";";

    /** The edge between two groups of columns. */
    private static final String EDGE_LEFT = "-fx-border-color: " + Palette.EDGE + "; -fx-border-width: 0 0 0 1;", NO_EDGE = "-fx-border-width: 0;";

    /** The first column's heading, at the foot of the two rows of headings. */
    private static Region firstHead(String words, double groups) {
        Label l = Kept.label(words);
        l.setStyle(Palette.strong(Palette.SIZE_LABEL, Palette.TEXT_LABEL));
        HBox head = Kept.row(0, l);
        head.setAlignment(Pos.CENTER_LEFT);
        head.setMaxWidth(Double.MAX_VALUE);
        fix(head, -1, HEADS);
        head.setStyle(PADDED);
        Region over = Kept.region();
        fix(over, -1, groups);
        over.setStyle("-fx-background-color: " + Palette.PANEL + ";");
        VBox both = Kept.column(0, over, head);
        both.setStyle("-fx-border-color: " + Palette.EDGE + "; -fx-border-width: 0 0 1 0;");
        fix(both, -1, groups + HEADS);
        return both;
    }

    /**
     * How high the row of groups' headings is: none for one nameless group, GROUPS where every name fits its columns, else as
     * tall as the tallest name wrapped in its group's width. WHY (UX22): a name wider than its group's columns was cut short
     * ("A GROUP NOT WRITTE..."), unseen while FinancesBench read only "…" as a cut; the row is one height for every group and
     * the first column's head, so it is measured here, before either is drawn.
     */
    static double groupsHigh(List<Group> groups) {
        if (groups.stream().allMatch(g -> g.name() == null || g.name().isEmpty())) return 0;
        double high = GROUPS;
        for (Group g : groups) {
            if (g.name() == null || g.name().isEmpty()) continue;
            double room = -2 * PAD;
            for (Column c : g.columns()) room += c.wide();
            javafx.scene.text.Text t = new javafx.scene.text.Text(g.name());
            t.setFont(Palette.Fonts.sansStrongFont(Palette.SIZE_CAPTION));
            if (t.getLayoutBounds().getWidth() <= room || room <= 0) continue;
            double line = t.getLayoutBounds().getHeight();
            t.setWrappingWidth(room);
            high = Math.max(high, Math.ceil(GROUPS + t.getLayoutBounds().getHeight() - line));
        }
        return high;
    }

    /** The groups' headings over the columns' with their units. */
    private static Region heads(List<Group> groups, double named) {
        HBox row = Kept.row(0);
        for (int i = 0; i < groups.size(); i++) {
            Group g = groups.get(i);
            boolean edge = i > 0;
            row.getChildren().add(Kept.scope(i + ":" + g.name(), () -> {
                double wide = 0;
                HBox cols = Kept.row(0);
                for (Column c : g.columns()) {
                    wide += c.wide();
                    cols.getChildren().add(Kept.scope(c.id(), () -> head(c)));
                }
                fix(cols, -1, HEADS);
                Label name = Kept.label(g.name() == null ? "" : g.name());
                name.setStyle(Palette.strong(Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
                name.setMinWidth(0);
                if (!name.isWrapText()) name.setWrapText(true);   // a name wider than its columns takes a second line (groupsHigh)
                HBox over = Kept.row(0, name);
                over.setAlignment(Pos.CENTER_LEFT);
                fix(over, -1, named);
                over.setStyle(PADDED + " -fx-background-color: " + Palette.PANEL + ";");
                VBox group = Kept.column(0, over, cols);
                group.setStyle(edge ? EDGE_LEFT : NO_EDGE);
                fix(group, wide, named + HEADS);
                return group;
            }));
        }
        row.setStyle("-fx-border-color: " + Palette.EDGE + "; -fx-border-width: 0 0 1 0;");
        fix(row, -1, named + HEADS);
        return row;
    }

    private static Region head(Column c) {
        Label name = Kept.label(c.head());
        name.setStyle(Palette.strong(Palette.SIZE_LABEL, Palette.TEXT_LABEL));
        name.setMinWidth(Region.USE_PREF_SIZE);
        Label unit = Kept.label(c.unit());
        unit.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
        unit.setMinWidth(Region.USE_PREF_SIZE);
        VBox head = Kept.column(0, name, unit);
        head.setAlignment(c.words() ? Pos.CENTER_LEFT : Pos.CENTER_RIGHT);
        fix(head, c.wide(), HEADS);
        head.setStyle(PADDED);
        return head;
    }

    /** A row's two halves, lit together under the pointer and opened by a click on either. */
    private static void pair(List<Node> firsts, List<Node> rests, Row r, Sheet s, String ground, boolean total) {
        List<Group> groups = s.groups();
        double high = high(r, s.firstWide(), total);
        HBox name = name(r, total);
        fix(name, -1, high);
        name.setMaxWidth(Double.MAX_VALUE);
        HBox cells = Kept.row(0);
        int at = 0;
        for (int i = 0; i < groups.size(); i++) {
            HBox group = Kept.row(0);
            double wide = 0;
            for (Column c : groups.get(i).columns()) {
                Cell cell = at < r.cells().size() ? r.cells().get(at) : null;
                at++;
                wide += c.wide();
                group.getChildren().add(Kept.scope(c.id(), () -> cell(c, cell, high, total)));
            }
            fix(group, wide, high);
            group.setStyle(i > 0 ? EDGE_LEFT : NO_EDGE);
            cells.getChildren().add(group);
        }
        fix(cells, -1, high);
        String rest = "-fx-background-color: " + ground + ";"
                + (total ? " -fx-border-color: " + Palette.CONTROL_EDGE + "; -fx-border-width: 1 0 0 0;" : "");
        String lit = "-fx-background-color: " + Palette.PINNED + "; -fx-cursor: hand;";
        Runnable rested = () -> {
            name.setStyle(rest + PADDED);
            cells.setStyle(rest);
        };
        Runnable over = () -> {
            name.setStyle(lit + PADDED);
            cells.setStyle(lit);
        };
        boolean door = r.open() != null;
        // The look the pointer calls for is chosen from isHover() where it is set: a pointer that has not moved stays over a kept row.
        if (door && (name.isHover() || cells.isHover())) over.run();
        else rested.run();
        for (HBox half : List.of(name, cells)) {
            Kept.give(half.onMouseEnteredProperty(), door ? e -> over.run() : null);
            Kept.give(half.onMouseExitedProperty(), door ? e -> rested.run() : null);
            Kept.give(half.onMouseClickedProperty(), door ? e -> r.open().run() : null);
            if (door) half.getProperties().put(DOOR, String.valueOf(r.id()));
            else half.getProperties().remove(DOOR);
        }
        // The row's first half is what Tab reaches; the other is the same door.
        Pieces.keyed(name, r.open());
        firsts.add(name);
        rests.add(cells);
    }

    /** A row's height: its own, and a line more for a name longer than the column that holds it (UX11), which wraps there and is not cut. */
    static double high(Row r, double firstWide, boolean total) {
        double own = !total ? r.high() : r.two() ? TOTAL_OF_TWO : TOTAL;
        return own + (lines(r, firstWide) - 1) * LINE;
    }

    /** How many lines a row's name takes in the first column: its letters at their usual width, in the room its padding, its tag and its step in leave. */
    private static int lines(Row r, double firstWide) {
        double room = firstWide - 2 * PAD - (r.inside() ? IN : 0) - (r.tag() == null ? 0 : 20 + LETTER * r.tag().length());
        return Math.max(1, (int) Math.ceil(r.name().length() * LETTER / Math.max(LETTER, room)));
    }

    /** A letter of a name's usual width, and the height a line more of it takes. */
    private static final double LETTER = 6.6, LINE = 15;

    /** A row's first cell: its tag, its name and the line under it. */
    private static HBox name(Row r, boolean total) {
        Label name = Kept.label(r.name());
        name.setStyle(r.section() ? Palette.strong(Palette.SIZE_LABEL, Palette.TEXT_LABEL)
                : total ? Palette.strong(Palette.SIZE_HEADING + 1, Palette.TEXT_HEAD) : Palette.words(Palette.SIZE_HEADING, Palette.TEXT_HEAD));
        name.setWrapText(true);
        name.setMinWidth(0);
        HBox.setHgrow(name, Priority.ALWAYS);
        HBox top = Kept.row(6);
        if (r.tag() != null) top.getChildren().add(Kept.scope("tag", () -> Pieces.tag(r.tag(), r.tagTone())));
        top.getChildren().add(name);
        top.setAlignment(Pos.CENTER_LEFT);
        VBox said = Kept.column(1, top);
        if (r.sub() != null) {
            Label sub = Kept.label(r.sub());
            sub.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
            sub.setMinWidth(Region.USE_PREF_SIZE);
            HBox under = Kept.row(6, sub);
            if (r.news() != null) under.getChildren().add(Kept.scope("news", () -> {
                Label news = Kept.label(r.news());
                news.setStyle(Palette.strong(Palette.SIZE_LABEL, Palette.MONEY));
                news.setMinWidth(Region.USE_PREF_SIZE);
                // The pop only on the month's first draw at a speed a figure can follow; at any other the last draw's is stopped and it is at rest.
                if (r.lands()) FundScreen.pop(news);
                else BankScreen.restPip(news);
                return news;
            }));
            said.getChildren().add(under);
        }
        said.setAlignment(Pos.CENTER_LEFT);
        said.setMinWidth(0);
        HBox.setHgrow(said, Priority.ALWAYS);
        HBox box = Kept.row(0);
        if (r.inside()) {
            box.getChildren().add(Kept.scope("in", () -> {
                Region in = Kept.region();
                fix(in, IN, -1);
                return in;
            }));
        }
        box.getChildren().add(said);
        box.setAlignment(Pos.CENTER_LEFT);
        if (r.tip() != null) Kept.tip(box, r.tip(), 400);
        return box;
    }

    /** One cell: a figure at the right of its column (words at the left), a quiet word under it, or what it draws. */
    private static Region cell(Column c, Cell cell, double high, boolean total) {
        if (cell == null) {
            return Kept.scope("none", () -> {
                Region none = Kept.region();
                fix(none, c.wide(), high);
                return none;
            });
        }
        if (cell.drawn() != null) {
            return Kept.scope("drawn", () -> {
                StackPane box = Kept.of(StackPane.class, StackPane::new);
                Region drawn = cell.drawn().get();
                Kept.set(box.getChildren(), drawn == null ? List.of() : List.of(drawn));
                box.setAlignment(c.words() ? Pos.CENTER_LEFT : Pos.CENTER_RIGHT);
                box.setStyle(PADDED);
                fix(box, c.wide(), high);
                return box;
            });
        }
        return Kept.scope("figure", () -> {
            Label l = Kept.label(cell.text());
            String tone = cell.tone() != null ? cell.tone() : total ? Palette.TEXT_HEAD : Palette.TEXT_BODY;
            l.setStyle(c.words() ? Palette.words(Palette.SIZE_HEADING, tone)
                    : total ? Palette.figure(FIGURE, tone) : Palette.figureRegular(FIGURE, tone));
            l.setMinWidth(Region.USE_PREF_SIZE);
            VBox box = Kept.column(0, l);
            if (cell.under() != null && !cell.under().isEmpty()) {
                box.getChildren().add(Kept.scope("under", () -> {
                    Label under = Kept.label(cell.under());
                    under.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
                    under.setMinWidth(Region.USE_PREF_SIZE);
                    return under;
                }));
            }
            box.setAlignment(c.words() ? Pos.CENTER_LEFT : Pos.CENTER_RIGHT);
            box.setStyle(PADDED);
            fix(box, c.wide(), high);
            if (cell.tip() != null) Kept.tip(box, cell.tip(), 400);
            return box;
        });
    }

    /** "Show the other 113". */
    private static Region more(int hidden, Runnable more) {
        Label l = Kept.label("Show the other " + hidden);
        String rest = Palette.words(Palette.SIZE_BODY, Palette.ACCENT) + " -fx-cursor: hand;";
        l.setStyle(l.isHover() ? rest + " -fx-underline: true;" : rest);
        l.setMinWidth(Region.USE_PREF_SIZE);
        Kept.give(l.onMouseEnteredProperty(), e -> l.setStyle(rest + " -fx-underline: true;"));
        Kept.give(l.onMouseExitedProperty(), e -> l.setStyle(rest));
        Kept.give(l.onMouseClickedProperty(), e -> more.run());
        HBox box = Kept.row(0, l);
        box.setAlignment(Pos.CENTER_LEFT);
        box.setStyle(PADDED);
        fix(box, -1, ROW);
        box.setMaxWidth(Double.MAX_VALUE);
        return box;
    }
}
