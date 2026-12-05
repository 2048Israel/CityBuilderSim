package ham.citybuildersim.ui;

import ham.citybuildersim.Formats;
import ham.citybuildersim.SectorStatements;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntFunction;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import static ham.citybuildersim.ui.Pieces.*;

/**
 * A formal statement on the page (0.7.74): SectorStatements' rows set as an
 * accountant sets them - a title block, the columns (note, this month, last
 * month, change, common size), negatives in parentheses, one rule over a
 * subtotal and two under a bottom line, a note number that opens its note in
 * place - and the Summary | Statement switch the sector pages and the bank's
 * two share, and the IN SHORT card every summary carries.
 *
 * WHY. Jerus asked for "both a summarized and a detailed actual statement"
 * (the project's spec-sector-statements.md). The pages' statement column was
 * Statement's two-column book, plain words with minus signs; that stays, as
 * what a Summary draws where it draws a statement at all, and this is the
 * Statement view's: one shape for every sector and the bank, so a statement
 * on one page lines up with every other. The figures are the model's
 * thousands in the one unit its largest needs, said once in its title
 * (D2; Formats.Unit since UX8), never abbreviated one by one - a statement
 * whose column reads 13.6M over 940k does not line up.
 */
final class StatementView {

    private StatementView() { }

    /** The switch's two words: the picture, or the statement (D1: one choice for every page, kept for the session). */
    static final String SUMMARY = "Summary", STATEMENT = "Statement";

    /** A formal statement's width: its five columns and a label of some fifty characters at the body size. */
    static final double TABLE = 760;

    /** ...and in the panel (UX10): its card's inside, two columns of figures and labels that wrap. */
    static final double PANEL_TABLE = PanelPieces.WIDE - 34;

    /** A figure's column in the panel, and a change's where a table keeps one. */
    private static final double PANEL_FIGURE = 84;

    /** How wide the statements of the draw under way are: TABLE, or what in() was given. */
    private static double wide = TABLE;

    /** Runs a draw with its statements `at` wide - the panel's, PANEL_TABLE - and puts the width back (UX10). The interface has one thread. */
    static void in(double at, Runnable draw) {
        double was = wide;
        wide = at;
        try {
            draw.run();
        } finally {
            wide = was;
        }
    }

    /** Whether the statements of the draw under way are the panel's. */
    static boolean narrow() { return wide < TABLE; }

    private static double figureWide() { return narrow() ? PANEL_FIGURE : FIGURE_COLUMN; }

    /** The note column. */
    static final double NOTE_COLUMN = 28;

    /** This month's column and last month's: "(9,999,999)" at the body size, and room. */
    static final double FIGURE_COLUMN = 100;

    /** The change column. */
    static final double CHANGE_COLUMN = 96;

    /** The common-size column: "(100.0%)". */
    static final double SHARE_COLUMN = 64;

    /** How far a line sits in under its head. */
    static final double INDENT = 12;

    /** A share of the base past this many times it reads "n/m", not meaningful: an outside line against a month with almost no revenue. */
    static final double SHARE_MOST = 10;

    /** The gap between columns. */
    static final double GAP = Palette.GAP;

    /**
     * The room round an indented label, and under a note's detail (KP2b): one object each. A padding is an object property that compares by reference, and a
     * margin asks its parent for a layout whatever it is given: made again and set at each draw of a kept page they are a change and a layout at each.
     */
    private static final javafx.geometry.Insets INDENTED = new javafx.geometry.Insets(0, 0, 0, INDENT),
            NOTE_ROOM = new javafx.geometry.Insets(2, 0, 8, NOTE_COLUMN + GAP + INDENT);

    /** What the columns show: last month's (off for a statement of the month's movement alone), and the change and the common-size share, each of which the toolbar turns off; `shareWord` heads the share's ("of revenue"), null for a statement with none. */
    record Columns(boolean then, boolean change, boolean share, String shareWord) { }

    /* --------------------------------------------------------------- the switch */

    /**
     * The switch, at the right of a page strip (board SectorFrame): two
     * segments, the one shown lit. A pick redraws through `pick`.
     */
    static HBox viewSwitch(boolean statement, Consumer<Boolean> pick) {
        // Kept (KP4): every node of this class is made through Kept (a new one outside a kept draw), in a scope of one shape.
        return Kept.scope("viewSwitch", () -> {
            HBox box = Kept.row(0, segment(SUMMARY, !statement, true, () -> pick.accept(false)),
                    segment(STATEMENT, statement, false, () -> pick.accept(true)));
            box.setAlignment(Pos.CENTER_RIGHT);
            box.setMinWidth(Region.USE_PREF_SIZE);
            return box;
        });
    }

    /** The switch's first word where the page's other view is a picture (UX22: the bank's Its books, "Picture | Statement"), not a Summary. */
    static final String PICTURE = "Picture";

    /** The switch with its first segment in words of the page's own (UX22): "Picture | Statement" on the bank's books; viewSwitch() says Summary. */
    static HBox viewSwitch(String first, boolean statement, Consumer<Boolean> pick) {
        return Kept.scope("viewSwitch:" + first, () -> {
            HBox box = Kept.row(0, segment(first, !statement, true, () -> pick.accept(false)),
                    segment(STATEMENT, statement, false, () -> pick.accept(true)));
            box.setAlignment(Pos.CENTER_RIGHT);
            box.setMinWidth(Region.USE_PREF_SIZE);
            return box;
        });
    }

    private static Button segment(String word, boolean on, boolean left, Runnable go) {
        Button b = Kept.of(Button.class, Button::new);
        b.setText(word);
        String radius = left ? Palette.RADIUS_TIGHT + " 0 0 " + Palette.RADIUS_TIGHT : "0 " + Palette.RADIUS_TIGHT + " " + Palette.RADIUS_TIGHT + " 0";
        b.setStyle(Palette.words(Palette.SIZE_LABEL, on ? Palette.TEXT_HEAD : Palette.TEXT_LABEL)
                + " -fx-background-color: " + (on ? Palette.RAISED : Palette.CONTROL) + ";"
                + " -fx-background-radius: " + radius + "; -fx-border-radius: " + radius + ";"
                + " -fx-border-color: " + (on ? Palette.ACCENT : Palette.CONTROL_EDGE) + "; -fx-border-width: 1;"
                + " -fx-padding: 3 12 3 12; -fx-cursor: hand;");
        b.setMinWidth(Region.USE_PREF_SIZE);
        Kept.give(b.onActionProperty(), e -> { if (!on) go.run(); });
        return b;
    }

    /** A page strip with the switch at its right end, its first segment in `first`'s words (UX22); `statement` null leaves the switch off. */
    static HBox stripWithSwitch(Node strip, String first, Boolean statement, Consumer<Boolean> pick) {
        HBox row = Kept.row(Palette.GAP_LOOSE, strip);
        HBox.setHgrow(strip, Priority.ALWAYS);
        if (statement != null) row.getChildren().add(viewSwitch(first, statement, pick));
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /** A page strip with the switch at its right end; `statement` null leaves the switch off (Operations, a bank page without one). */
    static HBox stripWithSwitch(Node strip, Boolean statement, Consumer<Boolean> pick) {
        HBox row = Kept.row(Palette.GAP_LOOSE, strip);
        HBox.setHgrow(strip, Priority.ALWAYS);
        if (statement != null) row.getChildren().add(viewSwitch(statement, pick));
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /* --------------------------------------------------------------- figures */

    /** A figure as the statement prints it: in its one unit (D2), grouped, negatives in parentheses (D3), nothing a dash, not known an em dash. */
    static String figure(double thousands, Formats.Unit unit) {
        if (Double.isNaN(thousands)) return "—";
        if (Double.isInfinite(thousands)) return "n/m";
        if (Math.abs(thousands) * 1000 < Formats.HALF_A_CENT) return "–";
        String s = Formats.cell(Math.abs(thousands), unit);
        return thousands < 0 ? "(" + s + ")" : s;
    }

    /** Whether a figure is under what its unit's one decimal can say: "<0.1" where its line is on the statement, and no reason to keep a line on it. */
    private static boolean under(double thousands, Formats.Unit unit) {
        if (Double.isInfinite(thousands)) return false;
        return Double.isNaN(thousands) || Math.abs(thousands) * 1000 / unit.size < (unit == Formats.Unit.ONE ? .5 : .05);
    }

    /** A part of a base as the common-size column prints it: a tenth of a per cent, in parentheses below nothing; blank on no base, "n/m" past SHARE_MOST. */
    static String share(double part, double base) {
        if (!Double.isFinite(part) || !Double.isFinite(base) || base == 0) return "";
        double r = part / base;
        if (Math.abs(r) >= SHARE_MOST) return "n/m";
        if (Math.abs(r) < .0005) return "–";
        String s = String.format("%.1f%%", Math.abs(r) * 100);
        return r < 0 ? "(" + s + ")" : s;
    }

    /** The units line: "in $ thousands, rounded" (D2: SectorStatements.unit()). */
    static String units(Formats.Unit unit) {
        return unit.rounded();
    }

    /* --------------------------------------------------------------- the title block */

    /** The title block: the company, the statement's name, the period and the units. */
    static VBox titleBlock(String company, String title, String period, Formats.Unit unit) {
        return titleBlock(company, title, period + " · " + units(unit));
    }

    /** ...for a report whose figures are not all money in one unit (the investor report): the period alone. */
    static VBox titleBlock(String company, String title, String period) {
        // Kept (KP4): every builder here is a scope of its own, so what one sets on a node is handed to no other builder's.
        return Kept.scope("titleBlock", () -> {
            Label who = Kept.label(company);
            who.setStyle(Palette.strong(Palette.SIZE_SECTION, Palette.TEXT_HEAD));
            Label what = Kept.label(title);
            what.setStyle(Palette.strong(Palette.SIZE_BODY, Palette.TEXT_BODY));
            Label when = Kept.label(period);
            when.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
            VBox box = Kept.column(1, who, what, when);
            box.setStyle("-fx-padding: 0 0 6 0;");
            return box;
        });
    }

    /* --------------------------------------------------------------- the toolbar */

    /**
     * The toolbar over a statement: the change column and the common-size
     * column, each on or off, and every note opened or closed at once. A
     * null action leaves its control off.
     */
    static HBox toolbar(Columns c, Runnable change, Runnable share, Runnable openAll, Runnable closeAll) {
        return Kept.scope("toolbar", () -> {
            HBox bar = Kept.row(6);
            bar.setAlignment(Pos.CENTER_LEFT);
            // Each control is a scope of its own, since a toolbar has the ones it was handed an action for.
            if (change != null) bar.getChildren().add(Kept.scope("change", () -> toggle("change", c.change(), change)));
            if (share != null && c.shareWord() != null) bar.getChildren().add(Kept.scope("share", () -> toggle("% " + c.shareWord(), c.share(), share)));
            if (openAll != null) bar.getChildren().add(Kept.scope("open", () -> action("open every note", openAll)));
            if (closeAll != null) bar.getChildren().add(Kept.scope("close", () -> action("close them", closeAll)));
            return bar;
        });
    }

    private static Button toggle(String word, boolean on, Runnable go) {
        Button b = Kept.of(Button.class, Button::new);
        b.setText((on ? "✓ " : "") + word);
        b.setStyle(Palette.words(Palette.SIZE_CAPTION, on ? Palette.TEXT_HEAD : Palette.TEXT_LABEL)
                + " -fx-background-color: " + (on ? Palette.RAISED : Palette.CONTROL) + ";"
                + " -fx-background-radius: " + Palette.RADIUS_TIGHT + "; -fx-padding: 2 8 2 8; -fx-cursor: hand;"
                + " -fx-border-color: " + (on ? Palette.ACCENT : "transparent") + "; -fx-border-width: 0 0 1 0;");
        b.setMinWidth(Region.USE_PREF_SIZE);
        Kept.give(b.onActionProperty(), e -> go.run());
        return b;
    }

    private static Button action(String word, Runnable go) {
        Button b = Kept.of(Button.class, Button::new);
        b.setText(word);
        b.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.ACCENT) + " -fx-background-color: transparent;"
                + " -fx-padding: 2 6 2 6; -fx-cursor: hand;");
        b.setMinWidth(Region.USE_PREF_SIZE);
        Kept.give(b.onActionProperty(), e -> go.run());
        return b;
    }

    /* --------------------------------------------------------------- the table */

    /** A note's key in the screen's open set. */
    static String noteKey(String table, int note) { return table + ":note:" + note; }

    /** Every note a statement has, opened (the toolbar's "open every note"). */
    static void openAll(SectorStatements.Table t, String table, Set<String> open, IntFunction<Node> notes) {
        for (SectorStatements.Row r : t.rows()) {
            if (r.note() <= 0 || !r.shown()) continue;
            Node detail = notes.apply(r.note());
            if (detail == null || (detail instanceof javafx.scene.layout.Pane p && p.getChildren().isEmpty())) continue;
            open.add(noteKey(table, r.note()));
        }
    }

    /** ...and closed. */
    static void closeAll(String table, Set<String> open) {
        open.removeIf(k -> k.startsWith(table + ":note:"));
    }

    /**
     * The statement itself: its column heads, then each row it shows.
     *
     * @param table    its key in the screen's open set ("income", "bank:sheet")
     * @param nowWord  this month's column head
     * @param thenWord last month's
     * @param base     what the common-size column is a share of, this month (revenue, total assets)
     * @param baseThen ...and last month
     * @param open     the screen's open set: a note in it is drawn open
     * @param notes    what a note number opens into, or null for a note with nothing to open
     * @param info     an (i) for a row, by id, or null
     * @param redraw   what a note's click does after it opens or closes
     */
    static VBox table(SectorStatements.Table t, String table, String nowWord, String thenWord, Columns c,
                      double base, double baseThen, Set<String> open, IntFunction<Node> notes,
                      Function<String, String> info, Runnable redraw) {
        return table(t, table, nowWord, thenWord, c, base, baseThen, open, notes, info, redraw, false);
    }

    /**
     * ...with the lines at nothing drawn too, dimmed in their places, when `showNil` is set (UX22: the bank's Its books, the fold "lines at
     * nothing"): every row of the statement, not only those nil() keeps. Each drawn row carries its id (ROW_ID).
     */
    static VBox table(SectorStatements.Table t, String table, String nowWord, String thenWord, Columns c,
                      double base, double baseThen, Set<String> open, IntFunction<Node> notes,
                      Function<String, String> info, Runnable redraw, boolean showNil) {
        // Kept (KP4): a scope of its own, keyed by the table, since two tables on a page share no node.
        return Kept.scope("table:" + table, () -> tableOf(t, table, nowWord, thenWord, c, base, baseThen, open, notes, info, redraw, showNil));
    }

    /** How faint a line at nothing is drawn when it is shown (UX22): readable, and plainly not one of the statement's own. */
    static final double AT_NOTHING = .45;

    /** The key a drawn row carries its id under, in its node's properties (UX22): what a harness finds a row by. */
    static final String ROW_ID = "statement.row";

    /** How many of a statement's rows the statement leaves off as lines at nothing (nil(), or a line the model's own rule does not show). */
    static int nilCount(SectorStatements.Table t, Columns c) {
        Formats.Unit unit = SectorStatements.unit(t);
        int n = 0;
        for (SectorStatements.Row r : t.rows()) if (!r.shown() || nil(r, t, c, unit)) n++;
        return n;
    }

    private static VBox tableOf(SectorStatements.Table t, String table, String nowWord, String thenWord, Columns c,
                      double base, double baseThen, Set<String> open, IntFunction<Node> notes,
                      Function<String, String> info, Runnable redraw, boolean showNil) {
        Formats.Unit unit = SectorStatements.unit(t);
        VBox box = Kept.column(0);
        box.setMinWidth(wide);
        box.setPrefWidth(wide);
        box.setMaxWidth(wide);
        box.getChildren().add(Kept.scope("heads", () -> heads(nowWord, thenWord, c)));
        for (SectorStatements.Row r : t.rows()) {
            boolean atNothing = !r.shown() || nil(r, t, c, unit);
            if (atNothing && !showNil) continue;
            // Kept (KP4): a row is a scope keyed by its id, and the note it opens is made in a scope of its own whether or
            // not it is open, so a line that comes and goes takes its own nodes and shifts no other's.
            Kept.scope("row:" + r.id(), () -> {
                Node detail = r.note() > 0 && notes != null ? Kept.scope("note", () -> notes.apply(r.note())) : null;
                if (detail instanceof javafx.scene.layout.Pane p && p.getChildren().isEmpty()) detail = null;
                boolean opened = detail != null && open.contains(noteKey(table, r.note()));
                Node drawn = row(r, t.thenKnown(), unit, c, base, baseThen, detail != null, opened,
                        () -> {
                            String k = noteKey(table, r.note());
                            if (!open.remove(k)) open.add(k);
                            redraw.run();
                        }, info == null ? null : info.apply(r.id()));
                // Given at every draw (Kept.give): a row kept from a draw that dimmed it is handed back as it was, and a value set by code alone is put back by Kept.
                Kept.give(drawn.opacityProperty(), (Number) (atNothing ? AT_NOTHING : 1.0));
                drawn.getProperties().put(ROW_ID, r.id());
                box.getChildren().add(drawn);
                if (detail != null && !NOTE_ROOM.equals(VBox.getMargin(detail))) VBox.setMargin(detail, NOTE_ROOM);
                if (opened) box.getChildren().add(detail);
            });
        }
        return box;
    }

    /**
     * Whether a line prints as nothing in every column it has: under half the
     * statement's unit both months (a few hundred dollars, in thousands), or
     * not known. An accountant leaves a nil line off; the Summary still shows
     * it from a cent (SectorStatements.Row.shown(), today's rule). A residual
     * is never left off: NOT ACCOUNTED FOR shows from a dollar, whatever it
     * prints.
     */
    static boolean nil(SectorStatements.Row r, SectorStatements.Table t, Columns c, Formats.Unit unit) {
        if (r.kind() != SectorStatements.Kind.LINE && r.kind() != SectorStatements.Kind.MEMO) return false;
        if (r.showFrom() > 0) return false;
        return under(r.now(), unit) && (!c.then() || !t.thenKnown() || under(r.then(), unit));
    }

    /** The column heads. */
    static HBox heads(String nowWord, String thenWord, Columns c) {
        HBox row = Kept.row(GAP);
        row.getChildren().add(cell("note", NOTE_COLUMN, headStyle(), Pos.CENTER_LEFT));
        Region label = Kept.region();
        HBox.setHgrow(label, Priority.ALWAYS);
        row.getChildren().add(label);
        row.getChildren().add(cell(nowWord, figureWide(), headStyle(), Pos.CENTER_RIGHT));
        if (c.then()) row.getChildren().add(cell(thenWord, figureWide(), headStyle(), Pos.CENTER_RIGHT));
        if (c.then() && c.change()) row.getChildren().add(cell("change", CHANGE_COLUMN, headStyle(), Pos.CENTER_RIGHT));
        if (c.share() && c.shareWord() != null) row.getChildren().add(cell(c.shareWord(), SHARE_COLUMN, headStyle(), Pos.CENTER_RIGHT));
        row.setAlignment(Pos.BOTTOM_LEFT);
        row.setStyle("-fx-padding: 0 0 4 0; -fx-border-color: " + Palette.HAIRLINE + "; -fx-border-width: 0 0 1 0;");
        return row;
    }

    private static String headStyle() { return Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_LABEL); }

    private static Label cell(String text, double width, String style, Pos at) {
        Label l = Kept.label(text);
        l.setMinWidth(width);
        l.setPrefWidth(width);
        l.setMaxWidth(width);
        l.setAlignment(at);
        l.setStyle(style);
        return l;
    }

    /** One row: its note number, its label, and its figures, ruled as its kind is. */
    static Node row(SectorStatements.Row r, boolean known, Formats.Unit unit, Columns c, double base, double baseThen,
                    boolean hasNote, boolean opened, Runnable toggle, String info) {
        SectorStatements.Kind k = r.kind();
        boolean head = k == SectorStatements.Kind.HEAD;
        boolean top = head && r.label().equals(r.label().toUpperCase());
        boolean sub = k == SectorStatements.Kind.SUBTOTAL, total = k == SectorStatements.Kind.TOTAL;
        boolean memo = k == SectorStatements.Kind.MEMO;

        HBox row = lead(r, hasNote, opened, toggle, info);
        if (head) {
            row.setStyle("-fx-padding: " + (top ? "10" : "6") + " 0 2 0;");
            return row;
        }

        double then = known ? r.then() : Double.NaN;
        String rule = sub ? "over" : total ? "both" : "none";
        String nowTone = total && r.now() < 0 ? Palette.BAD : Palette.TEXT_HEAD;
        String nowStyle = sub || total ? Palette.figure(Palette.SIZE_BODY, nowTone)
                : Palette.figureRegular(Palette.SIZE_BODY, memo ? Palette.TEXT_MUTED : Palette.TEXT_BODY);
        String quiet = Palette.figureRegular(Palette.SIZE_BODY, Palette.TEXT_MUTED);
        row.getChildren().add(ruled(figure(r.now(), unit), figureWide(), nowStyle, rule));
        // Kept (KP5): each optional column is a scope of its own, so a column that goes (the change, the share) shifts no cell after it onto its
        // neighbour's node: a kept cell that had words and wrapped keeps its height when it is handed to a cell that has none.
        if (c.then()) row.getChildren().add(Kept.scope("then", () -> ruled(figure(then, unit), figureWide(), quiet, rule)));
        if (c.then() && c.change()) {
            double move = Double.isFinite(r.now()) && Double.isFinite(then) ? r.now() - then : Double.NaN;
            row.getChildren().add(Kept.scope("change", () -> ruled(Double.isNaN(move) ? "" : figure(move, unit), CHANGE_COLUMN, quiet, rule)));
        }
        if (c.share() && c.shareWord() != null) {
            row.getChildren().add(Kept.scope("share", () -> ruled(memo ? "" : share(r.now(), base), SHARE_COLUMN, quiet, rule)));
        }
        row.setStyle("-fx-padding: " + (sub || total ? "2" : "1") + " 0 " + (total ? "2" : "1") + " 0;");
        return row;
    }

    /** A row's note number - a door when it opens something - and its label with its (i), set in as its kind is: what row() and columnsRow() put their figures after. */
    private static HBox lead(SectorStatements.Row r, boolean hasNote, boolean opened, Runnable toggle, String info) {
        SectorStatements.Kind k = r.kind();
        boolean head = k == SectorStatements.Kind.HEAD;
        boolean top = head && r.label().equals(r.label().toUpperCase());
        boolean sub = k == SectorStatements.Kind.SUBTOTAL, total = k == SectorStatements.Kind.TOTAL;
        boolean memo = k == SectorStatements.Kind.MEMO;

        HBox row = Kept.row(GAP);
        row.setAlignment(Pos.CENTER_LEFT);

        // The note number: a door when it opens something.
        // Kept (KP2b): the number made with its caret and its hand, once - not made plain and then given them, which wrote its words and its
        // style twice at each draw of a kept page.
        Label note = cell(hasNote ? (opened ? Statement.OPENED : Statement.CLOSED) + " " + r.note() : r.note() > 0 ? String.valueOf(r.note()) : "",
                NOTE_COLUMN, Palette.words(Palette.SIZE_CAPTION, hasNote ? Palette.ACCENT : Palette.TEXT_MUTED) + (hasNote ? " -fx-cursor: hand;" : ""),
                Pos.CENTER_LEFT);
        // Set, not added: a kept number is handed back with no handler (Kept), and given this draw's.
        if (hasNote) Kept.give(note.onMouseClickedProperty(), e -> toggle.run());
        row.getChildren().add(note);

        Label label = Kept.label(r.label());
        label.setMinWidth(0);
        label.setWrapText(narrow());
        label.setStyle(head ? (top ? Palette.strong(Palette.SIZE_BODY, Palette.TEXT_HEAD)
                        : Palette.strong(Palette.SIZE_LABEL, Palette.TEXT_LABEL))
                : sub || total ? Palette.strong(Palette.SIZE_BODY, Palette.TEXT_HEAD)
                : Palette.words(Palette.SIZE_BODY, memo ? Palette.TEXT_MUTED : Palette.TEXT_LABEL));
        HBox labelled = Kept.row(Palette.GAP_TIGHT, label);
        labelled.setAlignment(Pos.CENTER_LEFT);
        if (info != null) labelled.getChildren().add(Kept.scope("info", () -> infoButton(info, true)));
        // Kept (KP4): the indent and the hand are set on both sides, since a row kept from a draw that had them is handed back as it was.
        labelled.setPadding(!head && !sub && !total ? INDENTED : javafx.geometry.Insets.EMPTY);
        labelled.setStyle(hasNote ? "-fx-cursor: hand;" : "");
        if (hasNote) Kept.give(label.onMouseClickedProperty(), e -> toggle.run());
        HBox.setHgrow(labelled, Priority.ALWAYS);
        labelled.setMaxWidth(Double.MAX_VALUE);
        row.getChildren().add(labelled);
        return row;
    }

    /* --------------------------------------------------------------- a statement in columns */

    /**
     * A statement in columns, this month (0.7.75): each row's parts and its
     * figure, under `heads` - the statement of changes in equity's share
     * capital, what it kept and revalued, and the total (R3). The rows, the
     * rules and the notes are table()'s; a line every column of which prints
     * as nothing is left off.
     */
    static VBox columnsTable(SectorStatements.Table t, String table, String[] heads, Set<String> open,
                             IntFunction<Node> notes, Function<String, String> info, Runnable redraw) {
        // Kept (KP4): a scope of its own, keyed by the table, since two tables on a page share no node.
        return Kept.scope("columnsTable:" + table, () -> columnsTableOf(t, table, heads, open, notes, info, redraw));
    }

    private static VBox columnsTableOf(SectorStatements.Table t, String table, String[] heads, Set<String> open,
                             IntFunction<Node> notes, Function<String, String> info, Runnable redraw) {
        Formats.Unit unit = SectorStatements.unit(t);
        VBox box = Kept.column(0);
        box.setMinWidth(wide);
        box.setPrefWidth(wide);
        box.setMaxWidth(wide);
        box.getChildren().add(Kept.scope("heads", () -> {
            HBox top = Kept.row(GAP);
            top.getChildren().add(cell("note", NOTE_COLUMN, headStyle(), Pos.CENTER_LEFT));
            Region gap = Kept.region();
            HBox.setHgrow(gap, Priority.ALWAYS);
            top.getChildren().add(gap);
            for (String h : heads) top.getChildren().add(cell(h, figureWide(), headStyle(), Pos.CENTER_RIGHT));
            top.setAlignment(Pos.BOTTOM_LEFT);
            top.setStyle("-fx-padding: 0 0 4 0; -fx-border-color: " + Palette.HAIRLINE + "; -fx-border-width: 0 0 1 0;");
            return top;
        }));
        for (SectorStatements.Row r : t.rows()) {
            if (!r.shown() || nilColumns(r, unit)) continue;
            // Kept (KP4): as table()'s - a row a scope keyed by its id, the note it opens a scope of its own.
            Kept.scope("row:" + r.id(), () -> {
                Node detail = r.note() > 0 && notes != null ? Kept.scope("note", () -> notes.apply(r.note())) : null;
                if (detail instanceof javafx.scene.layout.Pane p && p.getChildren().isEmpty()) detail = null;
                boolean opened = detail != null && open.contains(noteKey(table, r.note()));
                box.getChildren().add(columnsRow(r, unit, detail != null, opened, () -> {
                    String k = noteKey(table, r.note());
                    if (!open.remove(k)) open.add(k);
                    redraw.run();
                }, info == null ? null : info.apply(r.id())));
                if (detail != null && !NOTE_ROOM.equals(VBox.getMargin(detail))) VBox.setMargin(detail, NOTE_ROOM);
                if (opened) box.getChildren().add(detail);
            });
        }
        return box;
    }

    /** Whether a line in columns prints as nothing in every one of them (nil()'s rule); a residual never is. */
    static boolean nilColumns(SectorStatements.Row r, Formats.Unit unit) {
        if (r.kind() != SectorStatements.Kind.LINE && r.kind() != SectorStatements.Kind.MEMO) return false;
        if (r.showFrom() > 0) return false;
        if (!under(r.now(), unit)) return false;
        if (r.parts() != null) for (double p : r.parts()) if (!under(p, unit)) return false;
        return true;
    }

    /** One row in columns: its parts, then its figure; ruled as its kind is, and a bottom line's negatives in the verdict's colour. */
    static Node columnsRow(SectorStatements.Row r, Formats.Unit unit, boolean hasNote, boolean opened, Runnable toggle,
                           String info) {
        SectorStatements.Kind k = r.kind();
        HBox row = lead(r, hasNote, opened, toggle, info);
        if (k == SectorStatements.Kind.HEAD) {
            row.setStyle("-fx-padding: 6 0 2 0;");
            return row;
        }
        boolean sub = k == SectorStatements.Kind.SUBTOTAL, total = k == SectorStatements.Kind.TOTAL;
        String rule = sub ? "over" : total ? "both" : "none";
        String plain = Palette.figureRegular(Palette.SIZE_BODY, Palette.TEXT_BODY);
        int n = r.parts() == null ? 0 : r.parts().length;
        for (int i = 0; i < n; i++) {
            String style = sub || total ? Palette.figure(Palette.SIZE_BODY, total && r.part(i) < 0 ? Palette.BAD : Palette.TEXT_HEAD) : plain;
            row.getChildren().add(ruled(figure(r.part(i), unit), figureWide(), style, rule));
        }
        String nowStyle = sub || total ? Palette.figure(Palette.SIZE_BODY, total && r.now() < 0 ? Palette.BAD : Palette.TEXT_HEAD)
                : Palette.figure(Palette.SIZE_BODY, Palette.TEXT_HEAD);
        row.getChildren().add(ruled(figure(r.now(), unit), figureWide(), nowStyle, rule));
        row.setStyle("-fx-padding: " + (sub || total ? "2" : "1") + " 0 " + (total ? "2" : "1") + " 0;");
        return row;
    }

    /** A figure in its column, with a rule over it (a subtotal), or over it and two under it (a bottom line). */
    private static Node ruled(String text, double width, String style, String rule) {
        // Kept (KP4): a scope of its own, the spacer under a bottom line's first rule a scope inside it, so no rule is handed the spacer's place.
        return Kept.scope("ruled", () -> {
            Label l = cell(text, width, style, Pos.CENTER_RIGHT);
            if ("none".equals(rule)) return l;
            VBox v = Kept.column(1);
            v.setMinWidth(width);
            v.setMaxWidth(width);
            v.getChildren().add(line());
            v.getChildren().add(l);
            if ("both".equals(rule)) {
                v.getChildren().add(line());
                v.getChildren().add(Kept.scope("gap", () -> {
                    Region gap = Kept.region();
                    gap.setMinHeight(1);
                    gap.setPrefHeight(1);
                    return gap;
                }));
                v.getChildren().add(line());
            }
            return v;
        });
    }

    private static Region line() {
        Region r = Kept.region();
        r.setMinHeight(1);
        r.setPrefHeight(1);
        r.setMaxHeight(1);
        r.setMaxWidth(Double.MAX_VALUE);
        r.setStyle("-fx-background-color: " + Palette.TEXT_SPENT + ";");
        return r;
    }

    /**
     * A formal statement as a card: its title block, the toolbar, the table.
     * `toolbar` may be null for a statement without one (the equity
     * statement's single column).
     */
    static VBox card(VBox title, HBox toolbar, VBox table) {
        // Kept (KP4): the column in a scope of its own, so a card's style is handed to no other column (the title block, toolbar and table are made before it).
        VBox c = Kept.scope("card", () -> Kept.column(Palette.GAP, title));
        if (toolbar != null) c.getChildren().add(toolbar);
        c.getChildren().add(table);
        c.setMinWidth(wide + (narrow() ? 34 : 32));
        c.setMaxWidth(wide + (narrow() ? 34 : 32));
        c.setStyle("-fx-padding: 14 16 16 16; -fx-background-color: " + Palette.RAISED + ";"
                + " -fx-background-radius: 8; -fx-border-radius: 8; -fx-border-color: " + Palette.EDGE + ";");
        return c;
    }

    /** A statement card beside its ratios, wrapping the ratios under it on a window too narrow for both. */
    static javafx.scene.layout.FlowPane beside(Node statement, Node ratios) {
        javafx.scene.layout.FlowPane f = Kept.scope("beside", () -> Kept.flow(24, 16));
        if (statement != null) f.getChildren().add(statement);
        if (ratios != null) f.getChildren().add(ratios);
        f.setAlignment(Pos.TOP_LEFT);
        f.setRowValignment(javafx.geometry.VPos.TOP);
        return f;
    }

    /** A note's rows, this month: a small list under the line it opens (D12: this month only). */
    static VBox noteRows(List<SectorStatements.Row> rows, Formats.Unit unit, String sentence) {
        // Kept (KP4): a scope of its own, each row a scope keyed by its id, and the sentence (drawn only sometimes) a scope of its own.
        return Kept.scope("noteRows", () -> {
            VBox box = Kept.column(1);
            for (SectorStatements.Row r : rows) {
                if (!r.shown()) continue;
                box.getChildren().add(Kept.scope("row:" + r.id(), () -> {
                    Label what = Kept.label(r.label());
                    what.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
                    what.setWrapText(narrow());
                    what.setMinWidth(0);
                    Region gap = Kept.region();
                    HBox.setHgrow(gap, Priority.ALWAYS);
                    HBox line = Kept.row(GAP, what, gap, cell(figure(r.now(), unit), figureWide(),
                            Palette.figureRegular(Palette.SIZE_CAPTION, Palette.TEXT_MUTED), Pos.CENTER_RIGHT));
                    line.setMaxWidth(narrow() ? wide - NOTE_COLUMN - GAP - INDENT : TABLE - NOTE_COLUMN - GAP - INDENT - FIGURE_COLUMN * 1 - GAP);
                    return line;
                }));
            }
            if (sentence != null) {
                box.getChildren().add(Kept.scope("sentence", () -> {
                    Label s = Kept.label(sentence);
                    s.setWrapText(true);
                    s.setMaxWidth(wide - NOTE_COLUMN - GAP - INDENT - 40);
                    s.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_MUTED) + " -fx-padding: 2 0 0 0;");
                    return s;
                }));
            }
            return box;
        });
    }

    /** A sentence as a note: what a line is, when it has no parts to list. */
    static VBox noteSentence(String sentence) {
        return noteRows(List.of(), Formats.Unit.ONE, sentence);
    }

    /* --------------------------------------------------------------- IN SHORT */

    /** IN SHORT's columns: a label, then this month, last month and the change. */
    static final double SHORT_LABEL = 150, SHORT_FIGURE = 78;

    /**
     * IN SHORT (the summaries' card): five lines, this month, last month and
     * the change, in the one unit its largest needs (UX8; $ millions until
     * then, which read 0.0 down a young town's) - the statement's own
     * subtotals (D14), so the summary and the statement say the same thing in
     * two sizes.
     */
    static VBox inShort(String[] labels, double[] now, double[] then, boolean known, String info) {
        // Kept (KP4): a scope of its own.
        return Kept.scope("inShort", () -> inShortOf(labels, now, then, known, info));
    }

    private static VBox inShortOf(String[] labels, double[] now, double[] then, boolean known, String info) {
        VBox c = Kept.column(4, SectorScreen.head("IN SHORT", info, null));
        double most = 0;
        for (int i = 0; i < now.length; i++) {
            for (double v : known ? new double[] {now[i], then[i], now[i] - then[i]} : new double[] {now[i]}) if (Double.isFinite(v)) most = Math.max(most, Math.abs(v));
        }
        Formats.Unit unit = Formats.Unit.ofRows(most);
        HBox heads = Kept.scope("heads", () -> Kept.row(GAP, cell(unit.roundedHeader(), SHORT_LABEL, headStyle(), Pos.CENTER_LEFT),
                cell("this month", SHORT_FIGURE, headStyle(), Pos.CENTER_RIGHT),
                cell("last month", SHORT_FIGURE, headStyle(), Pos.CENTER_RIGHT),
                cell("change", SHORT_FIGURE, headStyle(), Pos.CENTER_RIGHT)));
        c.getChildren().add(heads);
        for (int i = 0; i < labels.length; i++) {
            final int at = i;
            // Kept (KP4): a line a scope keyed by its label.
            c.getChildren().add(Kept.scope("line:" + labels[i], () -> {
                double t = known ? then[at] : Double.NaN;
                double move = Double.isFinite(now[at]) && Double.isFinite(t) ? now[at] - t : Double.NaN;
                return Kept.row(GAP, cell(labels[at], SHORT_LABEL, Palette.words(Palette.SIZE_BODY, Palette.TEXT_LABEL), Pos.CENTER_LEFT),
                        cell(Formats.cell(now[at], unit), SHORT_FIGURE, Palette.figure(Palette.SIZE_BODY, Palette.TEXT_HEAD), Pos.CENTER_RIGHT),
                        cell(Formats.cell(t, unit), SHORT_FIGURE, Palette.figureRegular(Palette.SIZE_BODY, Palette.TEXT_MUTED), Pos.CENTER_RIGHT),
                        cell(Double.isNaN(move) ? "—" : change(move, unit), SHORT_FIGURE,
                                Palette.figureRegular(Palette.SIZE_BODY, Palette.TEXT_MUTED), Pos.CENTER_RIGHT));
            }));
        }
        c.setMinWidth(SHORT_LABEL + 3 * SHORT_FIGURE + 3 * GAP + 32);
        c.setMaxWidth(SHORT_LABEL + 3 * SHORT_FIGURE + 3 * GAP + 32);
        c.setStyle("-fx-padding: 12 16 12 16; -fx-background-color: " + Palette.RAISED + ";"
                + " -fx-background-radius: 8; -fx-border-radius: 8; -fx-border-color: " + Palette.EDGE + ";");
        return c;
    }

    /** A column's figure with a sign either way, for a change (the summaries keep their signs, D3). */
    static String change(double thousands, Formats.Unit unit) {
        String s = Formats.cell(Math.abs(thousands), unit);
        if (s.equals(Formats.cell(0, unit))) return s;
        return (thousands < 0 ? "−" : "+") + s;
    }

    /** "Gross profit" from "GROSS PROFIT": a statement's line as a sentence's words, for the summaries. */
    static String sentence(String caps) {
        if (caps == null || caps.isEmpty()) return caps;
        String low = caps.toLowerCase();
        return Character.toUpperCase(low.charAt(0)) + low.substring(1);
    }
}
