package ham.citybuildersim.ui;

import ham.citybuildersim.Game;
import ham.citybuildersim.TreasuryFund;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.control.Labeled;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.GridPane;
import javafx.scene.shape.Shape;
import javafx.scene.text.Text;

import java.util.ArrayList;
import java.util.List;

/**
 * Finances' pages in the real window, in the panel and wide, read from outside for FinancesPanelCheck (UX11): every page
 * of the walk (PagePictures) opened as the player opens it, what a page must not do read off its nodes, the figures its
 * head says, the tables it draws and the settings it offers.
 *
 * <p>WHY. A page drawn in 560 px fails by being clipped, and a headline that contradicts its table fails by being read;
 * neither throws. The readings are the window's own after its layout, so a page added to Finances is read the day it is
 * added, with no list to keep.
 */
public final class FinancesBench {

    /** How far past the sheet's side a node may lie (px): none, as MoneyBench's EDGE (REV-UX22; it was 1, a layout's rounding). Words have INSET instead. */
    public static final double SIDE_PX = 0;

    /** Words stand at least this far inside the sheet's side (px), MoneyBench's (REV-UX22 4, Jerus 12-04: "some words are right on the edge, and sometimes outside, which is unprofessional"). */
    public static final double INSET = MoneyBench.INSET;

    /** How far two words' boxes may share each way (px): a line's leading and the rounding. */
    public static final double OVERLAP_PX = 3.0;

    /** The least type on a page (px), the least in a table's cells, and the least in a paragraph of this many lines. */
    public static final double LEAST_TYPE = Palette.SIZE_CAPTION, LEAST_CELL = Palette.SIZE_LABEL, LEAST_PARAGRAPH = Palette.SIZE_BODY;
    public static final int PARAGRAPH_LINES = 3;

    /** The columns that make a grid of words a table. */
    private static final int TABLE_COLUMNS = 4;

    /** The window the pages are in, and its presses. */
    public final FrameBench frame;
    private final Game g;
    private List<PagePictures.Page> pages;

    public FinancesBench(Game g) throws Exception {
        this.g = g;
        this.frame = new FrameBench(g);
        again();
    }

    /** The same reading over a window another bench has opened (UX22): the tables, boxes and figures of the Bank's bond market are read as Finances' were. */
    public FinancesBench(FrameBench frame, Game g) throws Exception {
        this.g = g;
        this.frame = frame;
        again();
    }

    /** The walk's pages listed again: the book and the fund's holdings moved. */
    public void again() throws Exception { this.pages = frame.read(() -> PagePictures.pages(frame.ui, g)); }

    /** The walk's names of Finances' pages ("finances-the-book-every-piece"), the wide forms and Borrow's own left out. */
    public List<String> pages() {
        List<String> out = new ArrayList<>();
        for (PagePictures.Page p : pages) {
            String name = p.name().substring(4);
            if ((name.equals("finances") || name.startsWith("finances-")) && !name.startsWith("finances-borrow") && !name.endsWith("-wide")) out.add(name);
        }
        return out;
    }

    /** A page of the walk opened, as the player's press opens it. */
    public void open(String name) throws Exception {
        Runnable go = null;
        for (PagePictures.Page p : pages) if (p.name().substring(4).equals(name)) go = p.open();
        if (go == null) throw new IllegalArgumentException("no page " + name);
        Runnable r = go;
        frame.act(() -> { frame.ui.frame.showGround(); r.run(); });
    }

    /** The page on show laid wide (Wide pressed). */
    public void wide() throws Exception { frame.act(() -> frame.ui.frame.widen(true)); }

    /** The screen's page: its area, and its page's name. */
    public String at() throws Exception { return frame.read(() -> frame.ui.financesScreen.financeArea + " › " + frame.ui.financesScreen.financePage); }

    /* =====================================================================
       WHAT A PAGE MUST NOT DO
       ===================================================================== */

    /** The faults of the page on show, each a line: past the sheet's side, words cut, words over words, type too small; in the panel, the cut, the overlaps and the side of the cards docked beside it too. */
    public List<String> faults() throws Exception {
        return frame.read(() -> {
            List<String> out = new ArrayList<>();
            Node sheet = frame.ui.frame.sheet;
            Bounds box = sheet.localToScene(sheet.getLayoutBounds());
            List<Text> words = new ArrayList<>();
            FrameBench.walk(frame.ui.rootMenu, n -> {
                if (!PagePictures.shown(n)) return;
                if (n instanceof Labeled l && l.getText() != null && !l.getText().isEmpty()) {
                    Text t = inner(l);
                    if (t == null) return;
                    words.add(t);
                    // UX22: the label's own ellipsis, "..." where none is set (the game sets none); "…" alone missed every cut word.
                    if (cut(l, t)) out.add("cut: \"" + t.getText() + "\" for \"" + l.getText() + "\"");
                } else if (n instanceof Text t && !t.getText().isEmpty() && !(t.getParent() instanceof Labeled)) {
                    words.add(t);
                }
                if ((n instanceof Text || n instanceof Shape || n instanceof Labeled) && !(n.getParent() instanceof ScrollPane) && !inTable(n)) side(n, box, out);
            });
            for (Text t : words) {
                double size = t.getFont().getSize();
                int lines = (int) Math.max(1, Math.round(t.getLayoutBounds().getHeight() / (size * 1.25)));
                if (size < LEAST_TYPE - 0.01) out.add(String.format("%.0f px type: \"%s\"", size, brief(t)));
                else if (size < LEAST_CELL - 0.01 && inGrid(t)) out.add(String.format("%.0f px in a table: \"%s\"", size, brief(t)));
                else if (size < LEAST_PARAGRAPH - 0.01 && lines >= PARAGRAPH_LINES) out.add(String.format("%.0f px paragraph of %d lines: \"%s\"", size, lines, brief(t)));
            }
            overlaps(words, out);
            // The cards docked beside the panel are the page's own, though the stage holds them (PageDock): swept as the page is.
            if (frame.ui.frame.dock.showing()) dockInto(frame.ui.frame.dock, out);
            return out;
        });
    }

    /** A control's drawn text (its skin's), or null before its skin. */
    private static Text inner(Labeled l) {
        for (Node k : l.getChildrenUnmodifiable()) if (k instanceof Text t) return t;
        return null;
    }

    private static void side(Node n, Bounds sheet, List<String> out) {
        Bounds b = n.localToScene(n.getLayoutBounds());
        if (b.getWidth() <= 0 || b.getHeight() <= 0) return;
        double in = n instanceof Text ? INSET : -SIDE_PX;
        if (b.getMaxX() > sheet.getMaxX() - in || b.getMinX() < sheet.getMinX() + in) {
            out.add(String.format((n instanceof Text ? "words at the side" : "past the side") + ": %s from %.0f to %.0f in a sheet %.0f to %.0f", name(n), b.getMinX(), b.getMaxX(), sheet.getMinX(), sheet.getMaxX()));
        }
    }

    private static void overlaps(List<Text> words, List<String> out) {
        for (int i = 0; i < words.size(); i++) {
            Bounds a = seen(words.get(i));
            if (a == null) continue;
            for (int j = i + 1; j < words.size(); j++) {
                Bounds b = seen(words.get(j));
                if (b == null) continue;
                double wide = Math.min(a.getMaxX(), b.getMaxX()) - Math.max(a.getMinX(), b.getMinX());
                double tall = Math.min(a.getMaxY(), b.getMaxY()) - Math.max(a.getMinY(), b.getMinY());
                if (wide > OVERLAP_PX && tall > OVERLAP_PX) out.add("words over words: \"" + brief(words.get(i)) + "\" and \"" + brief(words.get(j)) + "\"");
            }
        }
    }

    /** A text's box in the scene; null where a scroller it is in has it scrolled out of sight. */
    private static Bounds seen(Node n) {
        Bounds b = n.localToScene(n.getLayoutBounds());
        for (Node at = n; at != null; at = at.getParent()) {
            if (!(at instanceof ScrollPane sp)) continue;
            Bounds view = sp.localToScene(sp.getLayoutBounds());
            if (b.getMaxY() < view.getMinY() || b.getMinY() > view.getMaxY() || b.getMaxX() < view.getMinX() || b.getMinX() > view.getMaxX()) return null;
            // A column that runs on under a table's still column, or past its side, is cut there by its own scroller.
            double left = Math.max(b.getMinX(), view.getMinX()), right = Math.min(b.getMaxX(), view.getMaxX());
            b = new javafx.geometry.BoundingBox(left, b.getMinY(), Math.max(0, right - left), b.getHeight());
        }
        return b;
    }

    /** Whether a node is in a wide table, whose columns run on past the sheet's side under its own bar. */
    private static boolean inTable(Node n) {
        for (Node at = n; at != null; at = at.getParent()) if (at.getProperties().containsKey(SheetTable.SHEET)) return true;
        return false;
    }

    /** Whether a text is a cell of a grid of at least TABLE_COLUMNS columns. */
    private static boolean inGrid(Node n) {
        for (Node at = n; at != null && at.getParent() != null; at = at.getParent()) {
            if (at.getParent() instanceof GridPane grid) {
                int across = 0;
                for (Node k : grid.getChildren()) across = Math.max(across, GridPane.getColumnIndex(k) == null ? 1 : GridPane.getColumnIndex(k) + 1);
                return across >= TABLE_COLUMNS && grid.getChildren().size() > 2 * across;
            }
        }
        return false;
    }

    private static String brief(Text t) {
        String s = t.getText().replace('\n', ' ');
        return s.length() > 48 ? s.substring(0, 47) + "…" : s;
    }

    private static String name(Node n) {
        if (n instanceof Text t) return "\"" + brief(t) + "\"";
        if (n instanceof Labeled l) return "\"" + (l.getText() == null ? "" : l.getText()) + "\"";
        return n.getClass().getSimpleName();
    }

    /* =====================================================================
       WHAT A PAGE SAYS
       ===================================================================== */

    /** Every word on the page on show, in drawing order. */
    public List<String> words() throws Exception {
        return frame.read(() -> {
            List<String> out = new ArrayList<>();
            FrameBench.walk(frame.ui.rootMenu, n -> {
                if (!PagePictures.shown(n)) return;
                if (n instanceof Labeled l && l.getText() != null && !l.getText().isEmpty()) out.add(l.getText());
                else if (n instanceof Text t && !t.getText().isEmpty() && !(t.getParent() instanceof Labeled)) out.add(t.getText());
            });
            return out;
        });
    }

    /** Whether the page on show says this anywhere. */
    public boolean says(String part) throws Exception {
        for (String w : words()) if (w.contains(part)) return true;
        return false;
    }

    /** How far down the sheet the first words holding this part stand (px from the sheet's top), or -1. */
    public double downPage(String part) throws Exception {
        return frame.read(() -> {
            double[] at = {-1};
            Node sheet = frame.ui.frame.sheet;
            double top = sheet.localToScene(sheet.getLayoutBounds()).getMinY();
            FrameBench.walk(frame.ui.rootMenu, n -> {
                if (at[0] >= 0 || !PagePictures.shown(n)) return;
                String s = n instanceof Labeled l ? l.getText() : n instanceof Text t && !(t.getParent() instanceof Labeled) ? t.getText() : null;
                if (s != null && s.contains(part)) at[0] = n.localToScene(n.getLayoutBounds()).getMinY() - top;
            });
            return at[0];
        });
    }

    /* ----- the head's figures ----- */

    /** A figure at the head of the page on show: what it is, the figure it writes, the words it is drawn in. */
    public record Head(String id, String label, double raw, String shown) { }

    /** The figures the head of the page on show draws; one it was given and does not draw is left out. */
    public List<Head> heads() throws Exception {
        List<String> words = words();
        return frame.read(() -> {
            List<Head> out = new ArrayList<>();
            for (FinanceFigures.Fig f : frame.ui.financesScreen.figures(ham.citybuildersim.CityNeeds.measure(g, SummaryScreen.WORDS))) {
                // A figure that is a door has its mark after its name on the wide sheet.
                if ((words.contains(f.label()) || words.contains(f.label() + "  ›")) && words.contains(f.value())) out.add(new Head(f.id(), f.label(), f.raw(), f.value()));
            }
            return out;
        });
    }

    /** A figure of the bond market's four, which stand at the head of the Bank's third place (UX22; Finances' head until then): drawn or null. */
    public Head bondsHead(String id) throws Exception {
        List<String> words = words();
        return frame.read(() -> {
            for (FinanceFigures.Fig f : FinanceFigures.bonds(g)) if (f.id().equals(id) && drawn(words, f)) return new Head(f.id(), f.label(), f.raw(), f.value());
            return null;
        });
    }

    /** A figure of a bond's book, in the card docked beside the panel or in the wide page's own column (UX22; the head of Finances' page of it until then): drawn or null. */
    public Head bookHead(ham.citybuildersim.CorporateBond bond, String id) throws Exception {
        List<String> words = new ArrayList<>(words());
        words.addAll(dockWords());
        return frame.read(() -> {
            for (FinanceFigures.Fig f : FinanceFigures.bond(g, bond)) if (f.id().equals(id) && drawn(words, f)) return new Head(f.id(), f.label(), f.raw(), f.value());
            return null;
        });
    }

    private static boolean drawn(List<String> words, FinanceFigures.Fig f) {
        return (words.contains(f.label()) || words.contains(f.label() + "  ›")) && words.contains(f.value());
    }

    /** Every word of the cards docked beside the panel. */
    public List<String> dockWords() throws Exception {
        return frame.read(() -> {
            List<String> out = new ArrayList<>();
            if (frame.ui.frame.dock.showing()) FrameBench.walk(frame.ui.frame.dock.box, n -> { if (n instanceof Labeled l && l.getText() != null && !l.getText().isEmpty()) out.add(l.getText()); });
            return out;
        });
    }

    /**
     * What the head's figures leave unsaid on the page on show, each a line: a note not written (in the panel its own, wide the whole of it), or
     * what it means or the whole of a shortened note not said on hovering. The hub laid wide is left out: its strip is its own (kpis()).
     */
    public List<String> untold() throws Exception {
        List<String> words = words();
        return frame.read(() -> {
            List<String> out = new ArrayList<>();
            FinancesScreen fin = frame.ui.financesScreen;
            boolean narrow = fin.narrow();
            if (fin.financeArea == null && !narrow) return out;
            for (FinanceFigures.Fig f : fin.figures(ham.citybuildersim.CityNeeds.measure(g, SummaryScreen.WORDS))) {
                String note = narrow ? f.note() : f.wideNote(), says = narrow ? f.panelTip() : f.tip();
                if (note != null && !note.isEmpty() && !words.contains(note)) out.add(f.label() + " does not write \"" + note + "\"");
                String tip = tipOver(f.label());
                if (says != null && !says.equals(tip)) out.add(f.label() + " says \"" + tip + "\" on hovering, and not \"" + says + "\"");
            }
            return out;
        });
    }

    /** What hovering says over the figure of this label on the page on show: the tip of the cell it stands in; null for none. */
    private String tipOver(String label) {
        Node at = labelled(label);
        for (int up = 0; at != null && up < 3; up++, at = at.getParent()) {
            javafx.scene.control.Tooltip t = Kept.tipOf(at);
            if (t != null) return t.getText();
        }
        return null;
    }

    private Node labelled(String label) {
        Node[] at = {null};
        FrameBench.walk(frame.ui.rootMenu, n -> {
            if (at[0] == null && PagePictures.shown(n) && n instanceof Labeled l && (label.equals(l.getText()) || (label + "  ›").equals(l.getText()))) at[0] = n;
        });
        return at[0];
    }

    /** A figure of the head pressed; false when it is no door. */
    public boolean pressFigure(String label) throws Exception {
        boolean[] there = {false};
        frame.act(() -> {
            Node at = labelled(label);
            while (at != null && at.getOnMouseClicked() == null && at != frame.ui.rootMenu) at = at.getParent();
            there[0] = at != null && at.getOnMouseClicked() != null && at != frame.ui.rootMenu;
            if (there[0]) click(at);
        });
        return there[0];
    }

    /** The ladder's column of this place pressed ("later" is after the years'). */
    public void column(int place) throws Exception {
        frame.act(() -> {
            Pieces.Columns[] at = {null};
            FrameBench.walk(frame.ui.rootMenu, n -> { if (at[0] == null && PagePictures.shown(n) && n instanceof Pieces.Columns c) at[0] = c; });
            List<Node> hits = new ArrayList<>();
            for (Node k : at[0].getChildren()) if (k.getOnMouseClicked() != null) hits.add(k);
            hits.sort(java.util.Comparator.comparingDouble(Node::getLayoutX));
            click(hits.get(place));
        });
    }

    /** Whether the row that names this is whole inside the window of the page's own scroller, and how far down its page that is scrolled; null with no such row. */
    public InView inView(String name) throws Exception {
        return frame.read(() -> {
            ScrollPane body = frame.ui.financesScreen.body;
            javafx.geometry.Bounds window = body.localToScene(body.getLayoutBounds());
            InView[] out = {null};
            FrameBench.walk(frame.ui.rootMenu, n -> {
                if (out[0] != null || !PagePictures.shown(n) || !(n instanceof Labeled l) || !name.equals(l.getText())) return;
                for (Node up = n; up != null; up = up.getParent())
                    if (up.getProperties().containsKey(Pieces.KEYED)) {
                        javafx.geometry.Bounds at = n.localToScene(n.getLayoutBounds());
                        out[0] = new InView(at.getMinY() >= window.getMinY() && at.getMaxY() <= window.getMaxY(), body.getVvalue(), at.getMinY() - window.getMinY());
                        return;
                    }
            });
            return out[0];
        });
    }

    /** The page's own scroller put at this share of the way down. */
    public void scrollPage(double share) throws Exception { frame.act(() -> frame.ui.financesScreen.body.setVvalue(share)); }

    /** A row in the page's window or not, the scroller's place, and the row's height under the window's top. */
    public record InView(boolean in, double scrolled, double under) { }

    /** The words of the panel's book's rows: what each line listed says of itself (its curve names lines of its own). */
    public List<String> listed() throws Exception {
        return frame.read(() -> {
            List<String> out = new ArrayList<>();
            FrameBench.walk(frame.ui.rootMenu, n -> {
                if (!PagePictures.shown(n) || !(n instanceof Labeled l) || l.getText() == null) return;
                for (Node up = n.getParent(); up != null; up = up.getParent()) if (up.getProperties().containsKey(Pieces.KEYED)) { out.add(l.getText()); return; }
            });
            return out;
        });
    }

    /** A line of the book as its rows name it. */
    public static String lineName(ham.citybuildersim.Debt d) { return FinancesScreen.pieceName(d); }

    /** How many figures the page on show has for its head, drawn or not. */
    public int headsGiven() throws Exception { return frame.read(() -> frame.ui.financesScreen.figures(ham.citybuildersim.CityNeeds.measure(g, SummaryScreen.WORDS)).size()); }

    /** A figure of the head by its name; null for one that is not drawn. */
    public Head head(String id) throws Exception {
        for (Head h : heads()) if (h.id().equals(id)) return h;
        return null;
    }

    /* ----- the tables ----- */

    /** A row of a drawn table: its name, whether it is a heading or a row inside another, and the figure in each column. */
    public record Line(String id, String name, boolean section, boolean inside, java.util.Map<String, Double> raw) { }

    /** A drawn table: its columns, its groups of columns, its rows, its totals row (null for none), and the sums of its rows. */
    public record Table(List<String> columns, List<String> groups, List<Line> lines, Line total, java.util.Map<String, Double> sums, int rows) { }

    /** The wide tables on the page, in drawing order. */
    public List<Table> tables() throws Exception {
        return frame.read(() -> {
            List<Table> out = new ArrayList<>();
            FrameBench.walk(frame.ui.rootMenu, n -> {
                if (!PagePictures.shown(n) || !(n.getProperties().get(SheetTable.SHEET) instanceof SheetTable.Sheet s)) return;
                List<String> columns = new ArrayList<>(), groups = new ArrayList<>();
                java.util.Map<String, Double> sums = new java.util.LinkedHashMap<>();
                for (SheetTable.Column c : s.columns()) {
                    columns.add(c.id());
                    sums.put(c.id(), s.sum(c.id()));
                }
                for (SheetTable.Group group : s.groups()) groups.add(group.name());
                List<Line> lines = new ArrayList<>();
                for (SheetTable.Row r : s.rows()) lines.add(line(s, r));
                out.add(new Table(columns, groups, lines, s.total() == null ? null : line(s, s.total()), sums, s.lines()));
            });
            return out;
        });
    }

    private static Line line(SheetTable.Sheet s, SheetTable.Row r) {
        java.util.Map<String, Double> raw = new java.util.LinkedHashMap<>();
        for (SheetTable.Column c : s.columns()) raw.put(c.id(), s.raw(r, c.id()));
        return new Line(String.valueOf(r.id()), r.name(), r.section(), r.inside(), raw);
    }

    /* ----- the settings, the doors and the boxes ----- */

    /** The options the page's settings offer, in drawing order. */
    public List<String> settings() throws Exception {
        return frame.read(() -> {
            List<String> out = new ArrayList<>();
            onShow(n -> {
                if (PagePictures.shown(n) && n.getProperties().get(Settings.NAME) instanceof String name) out.add(name);
            });
            return out;
        });
    }

    /** An option of a setting pressed. */
    public void press(String option) throws Exception {
        frame.act(() -> {
            Node[] at = {null};
            onShow(n -> { if (at[0] == null && PagePictures.shown(n) && option.equals(n.getProperties().get(Settings.NAME))) at[0] = n; });
            if (at[0] == null) throw new IllegalArgumentException("no option " + option);
            click(at[0]);
        });
    }

    /** The row of a table that opens something, pressed; false when no row on show carries the id. */
    public boolean pressRow(String id) throws Exception {
        boolean[] there = {false};
        frame.act(() -> {
            Node[] at = {null};
            FrameBench.walk(frame.ui.rootMenu, n -> { if (at[0] == null && PagePictures.shown(n) && id.equals(n.getProperties().get(SheetTable.DOOR))) at[0] = n; });
            there[0] = at[0] != null;
            if (there[0]) click(at[0]);
        });
        return there[0];
    }

    /** The options that are rows on the page on show, in drawing order. */
    public List<String> rowOptions() throws Exception {
        return frame.read(() -> {
            List<String> out = new ArrayList<>();
            onShow(n -> {
                if (PagePictures.shown(n) && n instanceof javafx.scene.layout.HBox && n.getProperties().get(Settings.NAME) instanceof String name) out.add(name);
            });
            return out;
        });
    }

    /** An option of a setting reached and pressed by the keyboard: false when Tab does not stop at it. */
    public boolean enter(String option) throws Exception { return entered(Settings.NAME, option); }

    /** ...and a row of a table. */
    public boolean enterRow(String id) throws Exception { return entered(SheetTable.DOOR, id); }

    private boolean entered(String key, String value) throws Exception {
        boolean[] stops = {false};
        frame.act(() -> {
            Node[] at = {null};
            onShow(n -> { if (at[0] == null && PagePictures.shown(n) && n.isFocusTraversable() && value.equals(n.getProperties().get(key))) at[0] = n; });
            stops[0] = at[0] != null;
            if (at[0] != null) at[0].requestFocus();
        });
        if (stops[0]) frame.key(javafx.scene.input.KeyCode.ENTER);
        return stops[0];
    }

    /** Enter pressed in the page's box. */
    public void enterBox() throws Exception {
        frame.act(() -> {
            javafx.scene.control.TextField[] at = {null};
            FrameBench.walk(frame.ui.rootMenu, n -> { if (at[0] == null && PagePictures.shown(n) && n instanceof javafx.scene.control.TextField f && !inChart(f)) at[0] = f; });
            at[0].requestFocus();
        });
        frame.key(javafx.scene.input.KeyCode.ENTER);
    }

    /** The text box on show whose prompt begins with these words: the fund's page has two, the search box over the map of what it holds and the holdings table's own. */
    private javafx.scene.control.TextField boxPrompted(String prompt) {
        javafx.scene.control.TextField[] at = {null};
        FrameBench.walk(frame.ui.rootMenu, n -> {
            if (at[0] == null && PagePictures.shown(n) && n instanceof javafx.scene.control.TextField f && f.getPromptText() != null && f.getPromptText().startsWith(prompt)) at[0] = f;
        });
        if (at[0] == null) throw new IllegalArgumentException("no box asking \"" + prompt + "\"");
        return at[0];
    }

    /** Words typed in the fund's search box, over the map of what it holds. */
    public void typeInSearch(String words) throws Exception { frame.act(() -> boxPrompted("Company, coupon or year").setText(words)); }

    /** Words typed in the holdings table's own box. */
    public void typeInHoldings(String words) throws Exception { frame.act(() -> boxPrompted("Find a holding").setText(words)); }

    /** Enter pressed in the holdings table's own box. */
    public void enterHoldingsBox() throws Exception {
        frame.act(() -> boxPrompted("Find a holding").requestFocus());
        frame.key(javafx.scene.input.KeyCode.ENTER);
    }

    /** The fund's chart over the last months (a range chip pressed), and the page drawn. */
    public void fundRange(int months) throws Exception { frame.act(() -> { frame.ui.financesScreen.fundScreen.worthWindow.showRange(months); frame.ui.redraw(); }); }

    /** The first month the fund's chart shows. */
    public int fundFrom() throws Exception { return frame.read(() -> frame.ui.financesScreen.fundScreen.worthWindow.firstMonthShown()); }

    /** Words typed in the page's box. */
    public void type(String words) throws Exception {
        frame.act(() -> {
            javafx.scene.control.TextField[] at = {null};
            FrameBench.walk(frame.ui.rootMenu, n -> { if (at[0] == null && PagePictures.shown(n) && n instanceof javafx.scene.control.TextField f && !inChart(f)) at[0] = f; });
            if (at[0] == null) throw new IllegalArgumentException("no box on the page");
            at[0].setText(words);
        });
    }

    /** Whether a box is a chart's own (UX23-C: a main chart's From and To), not the page's: the page's box is the first outside one. */
    private static boolean inChart(Node n) {
        for (Node p = n.getParent(); p != null; p = p.getParent()) if (p instanceof TimeChart) return true;
        return false;
    }

    /** The hub's doors, in drawing order. */
    public List<String> doors() throws Exception {
        return frame.read(() -> {
            List<String> out = new ArrayList<>();
            FrameBench.walk(frame.ui.rootMenu, n -> {
                if (PagePictures.shown(n) && n.getProperties().get(FinancesScreen.DOOR) instanceof String name) out.add(name);
            });
            return out;
        });
    }

    /** How far down the sheet the hub's last door ends, and how far down its first other heading starts (px from the sheet's top); -1 for none. */
    public double[] doorsAndRest(String heading) throws Exception {
        double rest = downPage(heading);
        return frame.read(() -> {
            double[] low = {-1};
            Node sheet = frame.ui.frame.sheet;
            double top = sheet.localToScene(sheet.getLayoutBounds()).getMinY();
            FrameBench.walk(frame.ui.rootMenu, n -> {
                if (PagePictures.shown(n) && n.getProperties().containsKey(FinancesScreen.DOOR)) low[0] = Math.max(low[0], n.localToScene(n.getLayoutBounds()).getMaxY() - top);
            });
            return new double[] {low[0], rest};
        });
    }

    /** A door of the hub pressed. */
    public void door(String name) throws Exception {
        frame.act(() -> {
            Node[] at = {null};
            FrameBench.walk(frame.ui.rootMenu, n -> { if (at[0] == null && PagePictures.shown(n) && name.equals(n.getProperties().get(FinancesScreen.DOOR))) at[0] = n; });
            if (at[0] == null) throw new IllegalArgumentException("no door " + name);
            click(at[0]);
        });
    }

    /** Whether the console over the page has these words. */
    public boolean consoleSays(String words) throws Exception {
        return frame.read(() -> {
            boolean[] has = {false};
            FrameBench.walk(frame.ui.header, n -> {
                String s = n instanceof Labeled l ? l.getText() : n instanceof Text t ? t.getText() : null;
                has[0] |= s != null && s.contains(words);
            });
            return has[0];
        });
    }

    /* ----- the fund's chart ----- */

    /** The walk between the ends of the fund's chart as the page has it; null with none. */
    public ham.citybuildersim.FundView.RangeWalk fundWalk() throws Exception {
        return frame.read(() -> {
            var window = frame.ui.financesScreen.fundScreen.worthWindow;
            return window.span() <= 0 ? null : ham.citybuildersim.FundView.rangeWalk(g.getHistorySave(),
                    ham.citybuildersim.FundView.rangeReturn(g.getHistorySave(), window.firstMonthShown(), window.lastMonthShown()));
        });
    }

    /** The lines the fund's chart draws: those it has, less those hidden. */
    public List<String> fundChartLines() throws Exception {
        return frame.read(() -> {
            List<String> out = new ArrayList<>();
            FrameBench.walk(frame.ui.rootMenu, n -> { if (n instanceof TimeChart c && PagePictures.shown(n)) out.addAll(c.shownLines()); });
            return out;
        });
    }

    /** A share as the pages write one ("39.2%"). */
    public static String percent(double share) { return FinancesScreen.pc1(share); }

    /* ----- a table not written for ----- */

    /** A table of a group, a column and rows no page has, drawn on the page on show in place of it: one row with every figure, one with fewer, one with more and a name longer than its column. */
    public Table strange() throws Exception {
        frame.act(() -> {
            List<SheetTable.Column> cols = List.of(SheetTable.Column.of("figure", "A figure", "$ millions", 110), SheetTable.Column.of("strange", "A column not written for", "an unknown unit", 130));
            List<SheetTable.Group> groups = List.of(new SheetTable.Group("KNOWN", List.of(cols.get(0))), new SheetTable.Group("A GROUP NOT WRITTEN FOR", List.of(cols.get(1))));
            List<SheetTable.Row> rows = List.of(
                    SheetTable.Row.of("whole", "A row with every figure", null, List.of(SheetTable.Cell.of("1.0", 1), SheetTable.Cell.of("10%", .1)), null),
                    SheetTable.Row.of("short", "A row with fewer", "and a line under it", List.of(SheetTable.Cell.of("2.0", 2)), null),
                    SheetTable.Row.of("long", "A line with a name a good deal longer than the column that holds the names was made for", null,
                            List.of(SheetTable.Cell.of("3.0", 3), SheetTable.Cell.of("30%", .3), SheetTable.Cell.of("more", 4)), null));
            javafx.scene.layout.VBox page = new javafx.scene.layout.VBox(SheetTable.of(new SheetTable.Sheet("A line", 220, groups, rows,
                    SheetTable.Row.of("total", "All", null, List.of(SheetTable.Cell.of("6.0", 6), SheetTable.Cell.words("")), null)), true, () -> { }));
            page.setMaxWidth(PanelPieces.WIDE);
            frame.ui.setPage(page);
        });
        List<Table> drawn = tables();
        return drawn.isEmpty() ? null : drawn.get(0);
    }

    /* =====================================================================
       THE HUB'S BALANCE SHEET, ITS BAND AND ITS STANDING ORDERS (UX22)
       ===================================================================== */

    /** Every node of the page on show and of the cards docked beside the panel, which are the page's own in the panel (PageDock). */
    private void onShow(java.util.function.Consumer<Node> each) {
        FrameBench.walk(frame.ui.rootMenu, each);
        PageDock dock = frame.ui.frame.dock;
        if (dock.showing()) FrameBench.walk(dock.box, each);
    }

    /** A sum of money as the screen writes it (FinancesScreen.d()), and signed as the gap block writes the net. */
    public String money(double thousands) throws Exception { return frame.read(() -> frame.ui.financesScreen.d(thousands)); }

    public String signedMoney(double thousands) throws Exception { return frame.read(() -> frame.ui.financesScreen.signedD(thousands)); }

    /** How far a band runs, as a share of the take: where its lines' shares are placed (FinancesScreen.SERVICE_TOP). */
    public static final double SERVICE_TOP = FinancesScreen.SERVICE_TOP;

    /** A block of the balance sheet on show: what it is ("treasury", "fund", "net", "line:0", "holder:BANK", "owns-total", "owes-total"), the figure it says, whether words of it say that figure, and whether it is drawn in the red of a danger. */
    public record Block(String key, String shown, boolean said, boolean red) { }

    /** The balance sheet's blocks, in drawing order. */
    public List<Block> blocks() throws Exception {
        return frame.read(() -> {
            List<Block> out = new ArrayList<>();
            FrameBench.walk(frame.ui.rootMenu, n -> {
                if (!PagePictures.shown(n) || !(n.getProperties().get(FinancesScreen.BLOCK) instanceof String key)) return;
                String shown = String.valueOf(n.getProperties().get(FinancesScreen.SHOWN));
                boolean[] said = {false};
                FrameBench.walk(n, k -> { if (k instanceof Labeled l && shown.equals(l.getText())) said[0] = true; });
                out.add(new Block(key, shown, said[0], String.valueOf(n.getStyle()).contains(Palette.BAD)));
            });
            return out;
        });
    }

    /** A block of the balance sheet pressed. */
    public void pressBlock(String key) throws Exception {
        frame.act(() -> {
            Node[] at = {null};
            FrameBench.walk(frame.ui.rootMenu, n -> { if (at[0] == null && PagePictures.shown(n) && key.equals(n.getProperties().get(FinancesScreen.BLOCK))) at[0] = n; });
            if (at[0] == null) throw new IllegalArgumentException("no block " + key);
            click(at[0]);
        });
    }

    /** The service band on show: its width, where each of its lines stands (the share of the take it is written for, and where it is drawn as a share of the width), and each mark likewise. */
    public record Band(double width, List<double[]> lines, List<double[]> marks) { }

    /** The band, or null where the hub draws none. */
    public Band band() throws Exception {
        return frame.read(() -> {
            Node[] at = {null};
            FrameBench.walk(frame.ui.rootMenu, n -> { if (at[0] == null && PagePictures.shown(n) && n.getProperties().containsKey(FinancesScreen.BAND)) at[0] = n; });
            if (!(at[0] instanceof javafx.scene.layout.Pane band)) return null;
            double w = band.getWidth();
            List<double[]> lines = new ArrayList<>(), marks = new ArrayList<>();
            for (Node k : band.getChildren()) {
                if (k.getProperties().get(FinancesScreen.BAND_LINE) instanceof Double at1) lines.add(new double[] {at1, (k.getLayoutX() + ((javafx.scene.layout.Region) k).getWidth() / 2) / w});
                if (k.getProperties().get(FinancesScreen.BAND_MARK) instanceof Double at2) marks.add(new double[] {at2, (k.getLayoutX() + ((javafx.scene.layout.Region) k).getWidth() / 2) / w});
            }
            return new Band(w, lines, marks);
        });
    }

    /** The service band pressed: the card it stands in is the door to the position's Debt service page. */
    public void pressBand() throws Exception {
        frame.act(() -> {
            Node[] at = {null};
            FrameBench.walk(frame.ui.rootMenu, n -> { if (at[0] == null && PagePictures.shown(n) && n.getProperties().containsKey(FinancesScreen.BAND)) at[0] = n; });
            Node door = at[0];
            while (door != null && door.getOnMouseClicked() == null) door = door.getParent();
            if (door == null) throw new IllegalArgumentException("no door on the band");
            click(door);
        });
    }

    /** Every standing order's choices closed, without a press: the state a check starts a section from. */
    public void closeStanding() throws Exception { frame.act(() -> frame.ui.financesScreen.standing = null); }

    /** The standing orders' chips on show, in drawing order, by key (FinancesScreen.STANDING_*), with the words each says. */
    public List<String[]> standingChips() throws Exception {
        return frame.read(() -> {
            List<String[]> out = new ArrayList<>();
            FrameBench.walk(frame.ui.rootMenu, n -> {
                if (PagePictures.shown(n) && n.getProperties().get(FinancesScreen.STANDING) instanceof String key && n instanceof Labeled l) out.add(new String[] {key, l.getText()});
            });
            return out;
        });
    }

    /** A standing order's chip pressed. */
    public void pressStanding(String key) throws Exception {
        frame.act(() -> {
            Node[] at = {null};
            FrameBench.walk(frame.ui.rootMenu, n -> { if (at[0] == null && PagePictures.shown(n) && key.equals(n.getProperties().get(FinancesScreen.STANDING))) at[0] = n; });
            if (at[0] == null) throw new IllegalArgumentException("no standing order " + key);
            click(at[0]);
        });
    }

    /** The page whose cards stand docked beside the panel, or null for none (PageDock.page()). */
    public String docked() throws Exception { return frame.read(() -> frame.ui.frame.dock.showing() ? frame.ui.frame.dock.page() : null); }

    /** How many cards stand docked beside the panel now. */
    public int dockedCards() throws Exception { return frame.read(() -> frame.ui.frame.dock.showing() ? frame.ui.frame.dock.box.getChildren().size() : 0); }

    /** Whether a card docked beside the panel has these words. */
    public boolean dockSays(String part) throws Exception {
        return frame.read(() -> {
            boolean[] has = {false};
            if (frame.ui.frame.dock.showing()) FrameBench.walk(frame.ui.frame.dock.box, n -> { if (n instanceof Labeled l && l.getText() != null && l.getText().contains(part)) has[0] = true; });
            return has[0];
        });
    }

    /* ----- the dock's scroller (UX22: PageDock scrolls where the cards are taller than the room above the console) ----- */

    /** The scene laid out before the dock is read: the scroller's height is worked out by the layout pass, as the page's scroll is (laidOut()). */
    private static void laidOut(PageDock dock) {
        if (dock.scroller.getScene() == null) return;
        dock.scroller.getScene().getRoot().applyCss();
        dock.scroller.getScene().getRoot().layout();
    }

    /** Whether a control draws less than its words: its own ellipsis ("..." where none is set, not "…"), or nothing at all where not even that fits. */
    static boolean cut(Labeled l, Text drawn) {
        String t = drawn.getText();
        return !t.equals(l.getText()) && (t.isEmpty() || t.endsWith(l.getEllipsisString()) || t.endsWith("…"));
    }

    /**
     * What is wrong with the cards docked beside the panel, added to `out`: words cut, words over words, and ink past the dock's side
     * (its scroller's). A word scrolled out of the scroller's own window is no fault, as for the page's scroller (seen()).
     */
    private static void dockInto(PageDock dock, List<String> out) {
        laidOut(dock);
        Bounds view = dock.scroller.localToScene(dock.scroller.getLayoutBounds());
        List<Text> words = new ArrayList<>();
        FrameBench.walk(dock.box, n -> {
            if (!PagePictures.shown(n)) return;
            if (n instanceof Labeled l && l.getText() != null && !l.getText().isEmpty()) {
                Text t = inner(l);
                if (t == null) return;
                words.add(t);
                if (cut(l, t)) out.add("cut in the dock: \"" + t.getText() + "\" for \"" + l.getText() + "\", " + chain(l));
            } else if (n instanceof Text t && !t.getText().isEmpty() && !(t.getParent() instanceof Labeled)) {
                words.add(t);
            }
            if ((n instanceof Text || n instanceof Shape || n instanceof Labeled) && !(n.getParent() instanceof ScrollPane)) side(n, view, out);
        });
        overlaps(words, out);
    }

    /** Where a node stands: its width and the classes and widths of the nodes it is in, nearest first (a fault's address in the dock). */
    private static String chain(Node n) {
        StringBuilder s = new StringBuilder(String.format("%.0f px wide in", n.getLayoutBounds().getWidth()));
        int k = 0;
        for (Node at = n.getParent(); at != null && k < 6; at = at.getParent(), k++) s.append(' ').append(at.getClass().getSimpleName()).append(String.format("(%.0f)", at.getLayoutBounds().getWidth()));
        return s.toString();
    }

    /** What is wrong with the cards docked beside the panel now: words cut, words over words, ink past the dock's side. */
    public List<String> dockFaults() throws Exception {
        return frame.read(() -> {
            List<String> out = new ArrayList<>();
            if (frame.ui.frame.dock.showing()) dockInto(frame.ui.frame.dock, out);
            return out;
        });
    }

    /**
     * The dock scrolled to a button (the one whose words start so) and read: null where the button lies whole in the dock's window and above the
     * console's top (scene bounds), else what is wrong. The scroll is put back to the top after.
     */
    public String dockReach(String words) throws Exception {
        return frame.read(() -> {
            PageDock dock = frame.ui.frame.dock;
            if (!dock.showing()) return "no card docked";
            laidOut(dock);
            Node[] at = {null};
            FrameBench.walk(dock.box, n -> {
                if (at[0] != null || !(n instanceof Pieces.ActionButton) || !PagePictures.shown(n)) return;
                FrameBench.walk(n, k -> { if (at[0] == null && k instanceof Labeled l && l.getText() != null && l.getText().startsWith(words)) at[0] = n; });
            });
            if (at[0] == null) return "no button \"" + words + "\" in the dock";
            ScrollPane sp = dock.scroller;
            double high = dock.box.getLayoutBounds().getHeight(), window = sp.getViewportBounds().getHeight();
            Bounds in = at[0].localToScene(at[0].getLayoutBounds());
            double from = in.getMinY() - dock.box.localToScene(dock.box.getLayoutBounds()).getMinY();
            sp.setVvalue(high > window ? Math.max(0, Math.min(1, (from + in.getHeight() / 2 - window / 2) / (high - window))) : 0);
            laidOut(dock);
            Bounds b = at[0].localToScene(at[0].getLayoutBounds()), view = sp.localToScene(sp.getLayoutBounds());
            double top = consoleTopNow();
            sp.setVvalue(0);
            String where = String.format("\"%s\" from %.0f to %.0f, the dock's window %.0f to %.0f, the console's top %.0f", words, b.getMinY(), b.getMaxY(), view.getMinY(), view.getMaxY(), top);
            if (b.getMinY() < view.getMinY() - 1 || b.getMaxY() > view.getMaxY() + 1) return "not inside the dock's window: " + where;
            if (b.getMaxY() > top + 1) return "under the console: " + where;
            return null;
        });
    }

    /** The scene y of the console's top where it is on show (its shell's), else the window's foot: where no dock may reach. */
    private double consoleTopNow() {
        BottomConsole console = frame.ui.frame.console;
        if (!console.box.isVisible()) return frame.ui.frame.sheet.getScene().getHeight();
        return console.shell.localToScene(console.shell.getLayoutBounds()).getMinY();
    }

    /** The console's top in the scene (see consoleTopNow()); NaN while no console is on show. */
    public double consoleTop() throws Exception {
        return frame.read(() -> frame.ui.frame.console.box.isVisible() ? consoleTopNow() : Double.NaN);
    }

    /** Where the dock's scroller stands, 0 at the top to 1 at the foot; NaN with nothing docked. */
    public double dockScrolled() throws Exception {
        return frame.read(() -> frame.ui.frame.dock.showing() ? frame.ui.frame.dock.scroller.getVvalue() : Double.NaN);
    }

    /** How far down the dock's cards its window stands (px): its vvalue is a fraction of the run, so the pixel is what a redraw must not move; NaN with nothing docked. */
    public double dockOffset() throws Exception {
        return frame.read(() -> {
            PageDock dock = frame.ui.frame.dock;
            if (!dock.showing()) return Double.NaN;
            laidOut(dock);
            return dock.scroller.getVvalue() * Math.max(0, dock.box.getLayoutBounds().getHeight() - dock.scroller.getViewportBounds().getHeight());
        });
    }

    /** The dock's scroller put at this share of the way down (as the wheel would), and laid. */
    public void scrollDock(double share) throws Exception {
        frame.act(() -> {
            PageDock dock = frame.ui.frame.dock;
            dock.scroller.setVvalue(share);
            laidOut(dock);
        });
    }

    /** How far the console's shell and knob stand over the dock's foot at least: the gap between them (BottomConsole.ABOVE). */
    public static final double CONSOLE_ABOVE = BottomConsole.ABOVE;

    /** The dock's window's top and foot in the scene, and the cards' own height: a window of the room or of the cards, whichever is less. */
    public double[] dockWindow() throws Exception {
        return frame.read(() -> {
            PageDock dock = frame.ui.frame.dock;
            laidOut(dock);
            Bounds view = dock.scroller.localToScene(dock.scroller.getLayoutBounds());
            return new double[] {view.getMinY(), view.getMaxY(), dock.box.getLayoutBounds().getHeight(), dock.room()};
        });
    }

    /* ----- the position's one page: its cards and jump chips (UX22) ----- */

    /** The area the position's one page is of. */
    public static final String POSITION = FinancesScreen.AREAS[0];

    /** The position's cards, in the order the page draws them, and the jump chip that scrolls to each (the same place in both lists). */
    public static final List<String> POSITION_CARDS = List.of(FinancesScreen.SERVICE_CARD, FinancesScreen.HOLDERS_CARD, FinancesScreen.RATE_CARD);
    public static final List<String> POSITION_CHIPS = List.of(FinancesScreen.JUMP_CHIPS);

    /** The names of the position's four old pages, the first the one that is left; the other three were the cards' names, which a door still opens it by. */
    public static final List<String> POSITION_OLD_PAGES = List.of("Overview", "Debt service", "Home & abroad", "Your rate");

    /** The card an old page's name opens the page scrolled to, or null for none (FinancesScreen.positionCard). */
    public static String cardOfOldPage(String name) { return FinancesScreen.positionCard(name); }

    /** The position's pages as the walk lists them (FinancesScreen.pagesOf). */
    public static List<String> positionPages() { return List.of(FinancesScreen.pagesOf(POSITION)); }

    /** A door from another page opening the position by an old page's name, as Government's and the hub's holder blocks do (FinancesScreen.open). */
    public void openFromOutside(String area, String page, boolean wide) throws Exception {
        frame.act(() -> { frame.ui.frame.showGround(); frame.ui.pressRail("population"); if (wide) frame.ui.frame.widen(true); frame.ui.financesScreen.open(area, page, null); });
    }

    /** The position's cards drawn on the page on show, by their keys, top to bottom. */
    public List<String> cards() throws Exception {
        return frame.read(() -> {
            List<Node> found = new ArrayList<>();
            FrameBench.walk(frame.ui.rootMenu, n -> { if (PagePictures.shown(n) && n.getProperties().get(FinancesScreen.CARD) instanceof String) found.add(n); });
            found.sort(java.util.Comparator.comparingDouble(n -> n.localToScene(n.getBoundsInLocal()).getMinY()));
            List<String> out = new ArrayList<>();
            for (Node n : found) out.add((String) n.getProperties().get(FinancesScreen.CARD));
            return out;
        });
    }

    /**
     * The scene laid out before a card or the window is read (UX22): a scroll set (scrollPage()) and the window's height (bound to the chips'
     * frame, FinancesScreen.frameOver()) are worked out by the next layout pass, so a reading made before it is of the page as it
     * was one pulse ago - the rate card's top came out 647.99998 under a window of 648 and "in view", where the settled window is 616.8.
     */
    private static void laidOut(ScrollPane body) {
        if (body.getScene() == null) return;
        body.getScene().getRoot().applyCss();
        body.getScene().getRoot().layout();
    }

    /** How far under the top of the page's own window a card's top stands (px; below nothing: scrolled past it); NaN with no such card on show. */
    public double cardTop(String key) throws Exception {
        return frame.read(() -> {
            ScrollPane body = frame.ui.financesScreen.body;
            laidOut(body);
            javafx.geometry.Bounds window = body.localToScene(body.getLayoutBounds());
            double[] at = {Double.NaN};
            FrameBench.walk(frame.ui.rootMenu, n -> {
                if (Double.isNaN(at[0]) && PagePictures.shown(n) && key.equals(n.getProperties().get(FinancesScreen.CARD)))
                    at[0] = n.localToScene(n.getBoundsInLocal()).getMinY() - window.getMinY();
            });
            return at[0];
        });
    }

    /** The height of the page's own window, and of the page in it: the page scrolls where the second is the larger. */
    public double[] pageHeights() throws Exception {
        return frame.read(() -> {
            ScrollPane body = frame.ui.financesScreen.body;
            laidOut(body);
            return new double[] {body.getViewportBounds().getHeight(), body.getContent().getBoundsInLocal().getHeight()};
        });
    }

    /** Where the page's own scroller stands, 0 at the top to 1 at the foot. */
    public double scrolled() throws Exception { return frame.read(() -> frame.ui.financesScreen.body.getVvalue()); }

    /** A button of the page on show pressed by its words; false when none is drawn. */
    public boolean pressButton(String words) throws Exception {
        boolean[] there = {false};
        frame.act(() -> {
            Node[] at = {null};
            FrameBench.walk(frame.ui.rootMenu, n -> { if (at[0] == null && PagePictures.shown(n) && n instanceof javafx.scene.control.Button b && words.equals(b.getText())) at[0] = n; });
            there[0] = at[0] != null;
            if (there[0]) click(at[0]);
        });
        return there[0];
    }

    /** Whether each jump chip on show wears an icon, in the chips' order (false for one that is not drawn). */
    public List<Boolean> chipsWithIcons() throws Exception {
        return frame.read(() -> {
            List<Boolean> out = new ArrayList<>();
            for (String name : FinancesScreen.JUMP_CHIPS) {
                boolean[] icon = {false};
                FrameBench.walk(frame.ui.rootMenu, n -> {
                    if (PagePictures.shown(n) && n instanceof javafx.scene.control.Button b && name.equals(b.getText()) && b.getGraphic() != null) icon[0] = true;
                });
                out.add(icon[0]);
            }
            return out;
        });
    }

    /** The figure on the row of a card that this label names: the last words of the box the label stands in; null with none. */
    public String rowValue(String label) throws Exception {
        return frame.read(() -> {
            String[] out = {null};
            FrameBench.walk(frame.ui.rootMenu, n -> {
                if (out[0] != null || !PagePictures.shown(n) || !(n instanceof Labeled l) || !label.equals(l.getText())) return;
                if (l.getParent() instanceof javafx.scene.layout.HBox h && h.getChildren().size() > 1
                        && h.getChildren().get(h.getChildren().size() - 1) instanceof Labeled v && v != l) out[0] = v.getText();
            });
            return out[0];
        });
    }

    /** The figure under a name in a card's column: the words after this label in the box it stands in; null with none. */
    public String under(String name) throws Exception {
        return frame.read(() -> {
            String[] out = {null};
            FrameBench.walk(frame.ui.rootMenu, n -> {
                if (out[0] != null || !PagePictures.shown(n) || !(n instanceof Labeled l) || !name.equals(l.getText())) return;
                if (l.getParent() instanceof javafx.scene.layout.VBox v) {
                    int at = v.getChildren().indexOf(l);
                    if (at >= 0 && at + 1 < v.getChildren().size() && v.getChildren().get(at + 1) instanceof Labeled next) out[0] = next.getText();
                }
            });
            return out[0];
        });
    }

    /** The page the position is, its debt service card's title, and the key its cards are docked under (FinancesScreen's), for the check to ask for. */
    public static final String POSITION_PAGE = FinancesScreen.POSITION_PAGES[0], DEBT_SERVICE_TITLE = FinancesScreen.DEBT_SERVICE_TITLE, POSITION_DOCK = FinancesScreen.POSITION_DOCK;

    /** How many pages the walk lists for Finances: the hub's and each area's own but Borrow's, which have pictures of their own. */
    public static int pagesWalked() {
        int n = 1;
        for (String area : FinancesScreen.AREAS) if (!"Borrow".equals(area)) n += FinancesScreen.pagesOf(area).length;
        return n;
    }

    /* ----- the book: a card a line, and one ticket (UX22) ----- */

    /** The book's area, the key its ticket is docked under (FinancesScreen's), and what the ticket's new chip is called. */
    public static final String BOOK = FinancesScreen.AREAS[1], BOOK_DOCK = FinancesScreen.BOOK_DOCK, CASH_PAYS = FinancesScreen.CASH_PAYS;

    /** The book's pages as the walk lists them (FinancesScreen.pagesOf). */
    public static List<String> bookPages() { return List.of(FinancesScreen.pagesOf(BOOK)); }

    /** A percent as the ticket writes a share of a close: whole per cent. */
    public static String wholePercent(double share) { return FinancesScreen.pc(share); }

    /** A gain or a loss as a card or the ticket writes it, in the city's money, a share of the carrying value after it. */
    public String gain(double gain, double share) throws Exception { return frame.read(() -> frame.ui.financesScreen.gainOf(gain, share).both()); }

    /** A line's card: the line it is, the figure it says closing it at fair books, whether its name and that figure are drawn on it, and whether it is the lit one (the ticket's). */
    public record LineCard(ham.citybuildersim.Debt debt, String shown, boolean named, boolean said, boolean on) { }

    /** The book's cards on the page on show, in drawing order. */
    public List<LineCard> lineCards() throws Exception {
        return frame.read(() -> {
            List<LineCard> out = new ArrayList<>();
            FrameBench.walk(frame.ui.rootMenu, n -> {
                if (!PagePictures.shown(n) || !(n.getProperties().get(FinancesScreen.LINE_CARD) instanceof ham.citybuildersim.Debt d)) return;
                String shown = String.valueOf(n.getProperties().get(FinancesScreen.LINE_SHOWN));
                String name = FinancesScreen.pieceName(d), money = shown.contains(" · ") ? shown.substring(0, shown.indexOf(" · ")) : shown;
                boolean[] has = {false, false};
                FrameBench.walk(n, k -> {
                    if (!(k instanceof Labeled l)) return;
                    if (name.equals(l.getText())) has[0] = true;
                    if (money.equals(l.getText())) has[1] = true;
                });
                out.add(new LineCard(d, shown, has[0], has[1], String.valueOf(n.getStyle()).contains(Palette.MONEY)));
            });
            return out;
        });
    }

    /** A line's card pressed, as a click on it is. */
    public void pressLineCard(ham.citybuildersim.Debt debt) throws Exception {
        frame.act(() -> {
            Node[] at = {null};
            FrameBench.walk(frame.ui.rootMenu, n -> { if (at[0] == null && PagePictures.shown(n) && n.getProperties().get(FinancesScreen.LINE_CARD) == debt) at[0] = n; });
            if (at[0] == null) throw new IllegalArgumentException("no card for " + FinancesScreen.pieceName(debt));
            click(at[0]);
        });
    }

    /** The line whose ticket is open, or null for none. */
    public ham.citybuildersim.Debt ticketLine() throws Exception { return frame.read(() -> frame.ui.financesScreen.lineOpenNow() ? frame.ui.financesScreen.lineOpen : null); }

    /** A door from another page opening the line's ticket, as the hub's blocks and the table's rows do (FinancesScreen.openLine). */
    public void openLineFromOutside(ham.citybuildersim.Debt debt, boolean wide) throws Exception {
        frame.act(() -> { frame.ui.frame.showGround(); frame.ui.pressRail("population"); if (wide) frame.ui.frame.widen(true); frame.ui.financesScreen.openLine(debt); });
    }

    /** The nodes the ticket is drawn in: the dock's box beside the panel, and the page's own column laid wide. */
    private List<Node> ticketNodes() {
        List<Node> out = new ArrayList<>();
        if (frame.ui.frame.dock.showing()) FrameBench.walk(frame.ui.frame.dock.box, out::add);
        FrameBench.walk(frame.ui.rootMenu, n -> { if (PagePictures.shown(n)) out.add(n); });
        return out;
    }

    /** Whether a ticket stands open: docked beside the panel, or in the page's column. */
    public boolean ticketShown() throws Exception {
        return frame.read(() -> ticketNodes().stream().anyMatch(n -> "card".equals(n.getProperties().get(FinancesScreen.TICKET))));
    }

    /** What a part of the ticket says ("fair", "asks", "pays", "cash", "fig:face"...): the figure it was drawn with, or the words of its label; null with no such part. */
    public String ticketPart(String key) throws Exception {
        return frame.read(() -> {
            for (Node n : ticketNodes()) {
                if (!key.equals(n.getProperties().get(FinancesScreen.TICKET))) continue;
                Object shown = n.getProperties().get(FinancesScreen.SHOWN);
                if (shown != null) return shown.toString();
                if (n instanceof Labeled l) return l.getText();
            }
            return null;
        });
    }

    /** Whether the ticket has these words anywhere. */
    public boolean ticketSays(String part) throws Exception {
        return frame.read(() -> ticketNodes().stream().anyMatch(n -> n instanceof Labeled l && l.getText() != null && l.getText().contains(part)));
    }

    /** A part of the ticket pressed (its chips, its close box, its buy button); false when none is drawn or it is off. */
    public boolean pressTicket(String key) throws Exception {
        boolean[] done = {false};
        frame.act(() -> {
            for (Node n : ticketNodes()) {
                if (!key.equals(n.getProperties().get(FinancesScreen.TICKET))) continue;
                if (n.isDisable()) return;
                click(n);
                done[0] = true;
                return;
            }
        });
        return done[0];
    }

    /** Whether the ticket's part is drawn and on (a button not greyed). */
    public boolean ticketOn(String key) throws Exception {
        return frame.read(() -> ticketNodes().stream().anyMatch(n -> key.equals(n.getProperties().get(FinancesScreen.TICKET)) && !n.isDisable()));
    }

    /** The face the ticket's box holds, as typed (the screen's own text). */
    public String ticketFace() throws Exception { return frame.read(() -> frame.ui.financesScreen.closeFace.text()); }

    /* =====================================================================
       THE CITY'S FUND, ONE PAGE, ITS RULES DOCKED (UX22)
       ===================================================================== */

    /** The amounts printed on the order and its action, without placing it. */
    public java.util.Map<String, String> fundBuy(String key, double ask, boolean byAmount, boolean review) throws Exception {
        return frame.read(() -> {
            FundScreen.Ticket ticket = FundScreen.ticket(g, key, true, byAmount, ask, FundScreen.FAIR, 0, review);
            java.util.Map<String, String> values = new java.util.LinkedHashMap<>();
            for (FundScreen.PositionLine line : ticket.lines()) values.put(line.label(), line.value());
            values.put("Action", ticket.press().main());
            return values;
        });
    }

    public String transferNote() throws Exception {
        return frame.read(() -> FundScreen.hero(g, null).transferNote());
    }

    public static String excessTransfer(TreasuryFund fund) { return FundScreen.excessTransfer(fund); }

    /** The fund's area, its pages as the walk lists them, and the key its rules are docked under (FundScreen's). */
    public static final String FUND = FundScreen.AREA, FUND_DOCK = FundScreen.DOCK;

    /** The page an old name of the fund's four pages is now (FundScreen.pageFor()). */
    public static String fundPageOf(String old) { return FundScreen.pageFor(old); }
    public static List<String> fundPages() { return List.of(FinancesScreen.pagesOf(FundScreen.AREA)); }

    /** The words the rules' switch names its two rules by. */
    public static final List<String> FUND_RULES = List.of(FundScreen.RULE_NAMES);

    /** The most results the list shows before Show more (FundScreen.SEARCH_ROWS). */
    public static final int FUND_RESULTS = FundScreen.SEARCH_ROWS;

    /** A door from outside the page opening the fund by an old page's name, as Government's doors do (FinancesScreen.open), in the panel or laid wide. */
    public void openFundFromOutside(String page, boolean wide) throws Exception {
        frame.act(() -> { frame.ui.frame.showGround(); frame.ui.pressRail("finances"); if (wide) frame.ui.frame.widen(true); frame.ui.financesScreen.open(FundScreen.AREA, page, null); });
    }

    /** The fund's verdict as drawn: its title, the line under it, and whether any node of it wears a danger colour (Palette.GOOD, WARN or BAD, as a fill or in a style). */
    public record Verdict(String title, String line, boolean danger) { }

    public Verdict fundVerdict() throws Exception {
        return frame.read(() -> {
            Node[] at = {null};
            FrameBench.walk(frame.ui.rootMenu, n -> { if (at[0] == null && PagePictures.shown(n) && n.getProperties().get(FundScreen.VERDICT) != null) at[0] = n; });
            if (at[0] == null) return null;
            List<String> words = new ArrayList<>();
            boolean[] danger = {false};
            FrameBench.walk(at[0], n -> {
                String style = String.valueOf(n.getStyle()).toLowerCase(java.util.Locale.ROOT);
                for (String c : List.of(Palette.GOOD, Palette.WARN, Palette.BAD)) if (style.contains(c.toLowerCase(java.util.Locale.ROOT))) danger[0] = true;
                if (n instanceof Labeled l) {
                    if (l.getText() != null && !l.getText().isEmpty()) words.add(l.getText());
                    for (String c : List.of(Palette.GOOD, Palette.WARN, Palette.BAD)) if (String.valueOf(l.getTextFill()).equalsIgnoreCase(javafx.scene.paint.Color.web(c).toString())) danger[0] = true;
                }
            });
            return new Verdict(words.isEmpty() ? "" : words.get(0), words.size() < 2 ? "" : words.get(1), danger[0]);
        });
    }

    /** One block of the treemap as laid out: its holding's key, the worth it was drawn for, and its area in px (0 for a block not laid out). */
    public record Tile(String key, double worth, double width, double height) { public double area() { return width * height; } }

    /** The treemap's blocks as laid out, and the pane they fill: its width and height. */
    public record Tiling(double width, double height, List<Tile> tiles) { }

    public Tiling fundTreemap() throws Exception {
        return frame.read(() -> {
            FundScreen.Treemap[] at = {null};
            FrameBench.walk(frame.ui.rootMenu, n -> { if (at[0] == null && PagePictures.shown(n) && n instanceof FundScreen.Treemap t) at[0] = t; });
            if (at[0] == null) return null;
            at[0].applyCss();
            at[0].layout();
            List<Tile> tiles = new ArrayList<>();
            for (Node k : at[0].getChildren()) {
                if (!(k.getProperties().get(FundScreen.BLOCK) instanceof String key)) continue;
                tiles.add(new Tile(key, (Double) k.getProperties().get(FundScreen.BLOCK_WORTH), k.getLayoutBounds().getWidth(), k.getLayoutBounds().getHeight()));
            }
            return new Tiling(at[0].getWidth(), at[0].getHeight(), tiles);
        });
    }

    /** The cash block's key. */
    public static final String FUND_CASH = FundScreen.CASH;

    /** A block of the treemap pressed, as a click on it is; false when none carries the key or it is no door. */
    public boolean pressFundBlock(String key) throws Exception {
        boolean[] done = {false};
        frame.act(() -> {
            Node[] at = {null};
            FrameBench.walk(frame.ui.rootMenu, n -> { if (at[0] == null && PagePictures.shown(n) && key.equals(n.getProperties().get(FundScreen.BLOCK))) at[0] = n; });
            if (at[0] == null || at[0].getOnMouseClicked() == null) return;
            click(at[0]);
            done[0] = true;
        });
        return done[0];
    }

    /** The security open on the fund, by its lot key, or null for the page itself. */
    public String fundSecurity() throws Exception { return frame.read(() -> frame.ui.financesScreen.fundScreen.security); }

    /** The fund's security page closed, back on the page it was opened from. */
    public void fundBack() throws Exception { frame.act(() -> frame.ui.financesScreen.fundScreen.back()); }

    /** The words in the fund's search box and its chip: put back to nothing, as a fresh page has them. */
    public void fundSearchClear() throws Exception {
        frame.act(() -> { FundScreen f = frame.ui.financesScreen.fundScreen; f.query = ""; f.filter = "All"; f.searched = false; frame.ui.redraw(); });
    }

    /** The lot keys of the results the page lists, in drawing order. */
    public List<String> fundFound() throws Exception {
        return frame.read(() -> {
            List<String> out = new ArrayList<>();
            FrameBench.walk(frame.ui.rootMenu, n -> { if (PagePictures.shown(n) && n.getProperties().get(FundScreen.FOUND) instanceof String key) out.add(key); });
            return out;
        });
    }

    /** One step of the month's waterfall as drawn: its name and its amount. */
    public record Fall(String name, double amount) { }

    /** The month's waterfall's steps as the picture on the page has them, or null when the page draws none. */
    public List<Fall> fundWaterfall() throws Exception {
        return frame.read(() -> {
            Pieces.Waterfall[] at = {null};
            FrameBench.walk(frame.ui.rootMenu, n -> { if (at[0] == null && PagePictures.shown(n) && n instanceof Pieces.Waterfall w) at[0] = w; });
            if (at[0] == null) return null;
            List<Fall> out = new ArrayList<>();
            for (Pieces.Step s : at[0].steps()) out.add(new Fall(s.name(), s.amount()));
            return out;
        });
    }

    /** What the rules' card says the rule owes: "due" (the treasury next month) and, under What it earns, "earned" (the month's dividends and coupons), as written; null for a line not drawn. */
    public String fundOwes(String which) throws Exception {
        return frame.read(() -> {
            String[] at = {null};
            onShow(n -> {
                if (at[0] != null || !PagePictures.shown(n) || !which.equals(n.getProperties().get(FundScreen.OWES))) return;
                String[] last = {null};
                FrameBench.walk(n, k -> { if (k instanceof Labeled l && l.getText() != null && !l.getText().isEmpty()) last[0] = l.getText(); });
                at[0] = last[0];
            });
            return at[0];
        });
    }

    /** How far down the sheet the first words holding this part stand in the rules' card (px from the sheet's top), docked beside the panel or in the wide page's column; -1 for none. */
    public double downRules(String part) throws Exception {
        return frame.read(() -> {
            double[] at = {-1};
            Node sheet = frame.ui.frame.sheet;
            double top = sheet.localToScene(sheet.getLayoutBounds()).getMinY();
            onShow(n -> {
                if (at[0] >= 0 || !PagePictures.shown(n)) return;
                String s = n instanceof Labeled l ? l.getText() : null;
                if (s != null && s.contains(part)) at[0] = n.localToScene(n.getLayoutBounds()).getMinY() - top;
            });
            return at[0];
        });
    }

    /** A result of the fund's search pressed, as a click on its row is; false when none lists the key. */
    public boolean pressFundResult(String key) throws Exception {
        boolean[] done = {false};
        frame.act(() -> {
            Node[] at = {null};
            FrameBench.walk(frame.ui.rootMenu, n -> { if (at[0] == null && PagePictures.shown(n) && key.equals(n.getProperties().get(FundScreen.FOUND))) at[0] = n; });
            if (at[0] == null || at[0].getOnMouseClicked() == null) return;
            click(at[0]);
            done[0] = true;
        });
        return done[0];
    }

    /** How many marks the worth's chart is given for the bank's rescues (FundScreen.rescueMarks()). */
    public static int fundRescueMarks(Game g) { return FundScreen.rescueMarks(g).size(); }

    /**
     * A security of the fund opened on a window another check holds (FrameCheck's path line): the fund's page, then the first
     * security the market lists, as a press on its block or a result opens it. Its name as the path line writes it, or null when
     * the market lists none.
     */
    public static String openFundSecurity(FrameBench window) throws Exception {
        String[] name = {null};
        window.act(() -> {
            List<FundScreen.Found> market = FundScreen.found(window.ui.game, "", "All");
            if (market.isEmpty()) return;
            window.ui.financesScreen.open(FundScreen.AREA, null, null);
            window.ui.financesScreen.fundScreen.openSecurity(market.get(0).key());
            name[0] = FundScreen.securityName(window.ui.game, market.get(0).key());
        });
        return name[0];
    }

    /** Whether the rules say this, docked beside the panel or in the wide page's own column. */
    public boolean rulesSay(String part) throws Exception { return dockSays(part) || says(part); }

    private static void click(Node n) {
        if (n instanceof javafx.scene.control.ButtonBase b) {
            b.fire();
            return;
        }
        n.getOnMouseClicked().handle(new javafx.scene.input.MouseEvent(javafx.scene.input.MouseEvent.MOUSE_CLICKED, 2, 2, 2, 2, javafx.scene.input.MouseButton.PRIMARY, 1,
                false, false, false, false, false, false, false, true, false, true, null));
    }
}
