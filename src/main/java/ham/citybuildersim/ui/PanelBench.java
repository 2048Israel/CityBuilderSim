package ham.citybuildersim.ui;

import ham.citybuildersim.Currency;
import ham.citybuildersim.Game;
import ham.citybuildersim.HouseholdAccounts;
import ham.citybuildersim.HouseholdBooks;
import ham.citybuildersim.LabourMarket;
import ham.citybuildersim.Migration;
import ham.citybuildersim.WageBand;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.Labeled;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.shape.Shape;
import javafx.scene.text.Text;

import java.util.ArrayList;
import java.util.List;

/**
 * The pages of a tab in the real window, in the panel and wide, read from outside for PanelPagesCheck (UX9): every
 * page the walk draws (PagePictures), opened as the player opens it, and what a page must not do read off its nodes -
 * a thing past the panel's side, words cut to "…", words over words, type too small to read.
 *
 * <p>WHY. A page drawn in 560 px fails by being clipped, not by throwing, and a picture looked at once does not hold it
 * so. The readings are the layout's own (each node's box in the scene after its pulses), so a page added to a tab is
 * read the day it is added, with no list to keep.
 */
public final class PanelBench {

    public static void serviceReadings(java.util.function.BiConsumer<String, Boolean> check) {
        check.accept("WRD1-C 3 care demand counts weighted places in both services",
                ServicesScreen.livingPlaces(0, 0, 1, false, 1).equals("Places · 0 built · 0 staffed · 1 needed · Short by 1")
                && ServicesScreen.livingPlaces(5, 4, 3, true, 0).equals("Places · 5 built · 4 staffed · 3 needed"));
        check.accept("WRD1-C 10 only heavy industry and mining avoid distribution charges",
                ServicesScreen.BUSINESS_TARIFF.contains("All businesses except heavy industry and mining also pay distribution.")
                && String.format(ServicesScreen.POWER_RATES, "40 kW", "12", "10", "5 kW")
                        .equals("Billed 40 kW · Other businesses 12/kW · Heavy industry and mining 10/kW · Unbilled homes and city 5 kW"));
        var stage = ham.citybuildersim.EducationType.ELEMENTARY;
        check.accept("WRD1-C 15 a fresh school has no enrolment data yet",
                ServicesScreen.schoolStatus(false, Double.NaN, null, 0, 0, 0).equals("Enrolment pending"));
        check.accept("WRD1-C 15 keep a shortage after loading, even before the next diploma count",
                ServicesScreen.schoolStatus(true, Double.NaN, stage, 2, 2, 4).equals("Limiting stage · Elementary · 2 of 4")
                && ServicesScreen.schoolStatus(true, 0, stage, 0, 0, 4).equals("Limiting stage · Elementary · No seats for 4 · No diplomas")
                && ServicesScreen.schoolStatus(true, 2, null, 0, 0, 0).equals("All stages covered"));
    }


    /** How far past the sheet's side a node may lie (px): the layout's rounding. */
    public static final double SIDE_PX = 1.0;

    /** How far two words' boxes may share each way (px): a line's leading and the rounding. */
    public static final double OVERLAP_PX = 3.0;

    /** The least type on a panel page (px): the palette's caption. */
    public static final double LEAST_TYPE = Palette.SIZE_CAPTION;

    /** The least type in a table's cells, and in a paragraph of three lines or more (px): the palette's label and its body. */
    public static final double LEAST_CELL = Palette.SIZE_LABEL, LEAST_PARAGRAPH = Palette.SIZE_BODY;

    /** The lines that make words a paragraph. */
    public static final int PARAGRAPH_LINES = 3;

    /** The columns that make a grid of words a table. */
    private static final int TABLE_COLUMNS = 4;

    /** The window the pages are in, and its presses. */
    public final FrameBench frame;
    private final Game g;
    private List<PagePictures.Page> pages;

    public PanelBench(Game g) throws Exception {
        this.g = g;
        this.frame = new FrameBench(g);
        this.pages = frame.read(() -> PagePictures.pages(frame.ui, g));
    }

    /** The screens drawn in the panel (Frame.NARROW). */
    public static java.util.Set<String> panelScreens() { return Frame.NARROW; }

    /** The build button's words, and "Open wide"'s. */
    public static String buildFor() { return PanelPieces.BUILD_FOR; }
    public static String openWide() { return PanelPieces.OPEN_WIDE; }

    /** The walk's names of a tab's pages ("services-health-overview"), the wide forms left out. */
    public List<String> pages(String tab) {
        List<String> out = new ArrayList<>();
        for (PagePictures.Page p : pages) {
            String name = p.name().substring(4);
            if ((name.equals(tab) || name.startsWith(tab + "-")) && !name.endsWith("-wide")) out.add(name);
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

    /* =====================================================================
       WHAT A PAGE MUST NOT DO
       ===================================================================== */

    /**
     * The faults of the page on show, each a line: past the sheet's side, words cut, words over words, type too small; and the same of the
     * household's books where they stand docked beside the panel (HHS1), their sides the dock's.
     */
    public List<String> faults() throws Exception {
        return frame.read(() -> {
            List<String> out = faultsIn(frame.ui.rootMenu, frame.ui.frame.sheet);
            if (booksDocked()) out.addAll(faultsIn(frame.ui.frame.dock.box, frame.ui.frame.dock.scroller));
            return out;
        });
    }

    /** The faults of the docked household books alone (HHS1): faults() as the dock's own, its sides the dock scroller's; none with nothing docked. */
    public List<String> dockFaults() throws Exception {
        return frame.read(() -> booksDocked() ? faultsIn(frame.ui.frame.dock.box, frame.ui.frame.dock.scroller) : new ArrayList<>());
    }

    /** faults() of what stands under `root`, its sides `edges`'s (on the screen's thread). */
    private List<String> faultsIn(Node root, Node edges) {
        // The sweep as it stood inside faults()' read, kept at its depth so the lines are the same lines.
        {
            List<String> out = new ArrayList<>();
            Bounds box = edges.localToScene(edges.getLayoutBounds());
            List<Node> words = new ArrayList<>();
            FrameBench.walk(root, n -> {
                if (!PagePictures.shown(n)) return;
                if (n instanceof Labeled l && l.getText() != null && !l.getText().isEmpty()) {
                    Text t = inner(l);
                    if (t == null) return;
                    words.add(t);
                    if (cut(l, t)) out.add("cut: \"" + t.getText() + "\" for \"" + l.getText() + "\"");
                } else if (n instanceof Text t && !t.getText().isEmpty() && !(t.getParent() instanceof Labeled)) {
                    words.add(t);
                }
                if ((n instanceof Text || n instanceof Shape || n instanceof Labeled) && !(n.getParent() instanceof ScrollPane)) side(n, box, out);
            });
            for (Node n : words) {
                Text t = (Text) n;
                double size = t.getFont().getSize();
                int lines = (int) Math.max(1, Math.round(t.getLayoutBounds().getHeight() / (size * 1.25)));
                if (size < LEAST_TYPE - 0.01) out.add(String.format("%.0f px type: \"%s\"", size, brief(t)));
                else if (size < LEAST_CELL - 0.01 && inTable(t)) out.add(String.format("%.0f px in a table: \"%s\"", size, brief(t)));
                else if (size < LEAST_PARAGRAPH - 0.01 && lines >= PARAGRAPH_LINES) out.add(String.format("%.0f px paragraph of %d lines: \"%s\"", size, lines, brief(t)));
            }
            overlaps(words, out);
            return out;
        }
    }

    /** Whether a control draws less than its words: its own ellipsis ("..." where none is set, not "…"), or nothing at all where not even that fits. */
    private static boolean cut(Labeled l, Text drawn) {
        String t = drawn.getText();
        return !t.equals(l.getText()) && (t.isEmpty() || t.endsWith(l.getEllipsisString()) || t.endsWith("…"));
    }

    /** The faults with the first words of the page held to NARROWED pixels: what faults() must see. The words are put back. */
    public List<String> faultsNarrowed() throws Exception {
        Labeled[] held = new Labeled[1];
        double[] was = new double[2];
        frame.act(() -> {
            FrameBench.walk(frame.ui.rootMenu, n -> {
                if (held[0] == null && PagePictures.shown(n) && n instanceof Label l && !l.isWrapText() && l.getText() != null && l.getText().length() > 6 && inner(l) != null) held[0] = l;
            });
            was[0] = held[0].getMinWidth();
            was[1] = held[0].getMaxWidth();
            held[0].setMinWidth(0);
            held[0].setMaxWidth(NARROWED);
        });
        List<String> out = faults();
        frame.act(() -> {
            held[0].setMinWidth(was[0]);
            held[0].setMaxWidth(was[1]);
        });
        return out;
    }

    /** The width faultsNarrowed() holds words to: the ellipsis and a letter. */
    static final double NARROWED = 30;

    /** A control's drawn text (its skin's), or null before its skin. */
    private static Text inner(Labeled l) {
        for (Node k : l.getChildrenUnmodifiable()) if (k instanceof Text t) return t;
        return null;
    }

    private static void side(Node n, Bounds sheet, List<String> out) {
        Bounds b = n.localToScene(n.getLayoutBounds());
        if (b.getWidth() <= 0 || b.getHeight() <= 0) return;
        if (b.getMaxX() > sheet.getMaxX() + SIDE_PX || b.getMinX() < sheet.getMinX() - SIDE_PX) {
            out.add(String.format("past the side: %s from %.0f to %.0f in a sheet %.0f to %.0f", name(n), b.getMinX(), b.getMaxX(), sheet.getMinX(), sheet.getMaxX()));
        }
    }

    private static void overlaps(List<Node> words, List<String> out) {
        for (int i = 0; i < words.size(); i++) {
            Bounds a = seen(words.get(i));
            if (a == null) continue;
            for (int j = i + 1; j < words.size(); j++) {
                Bounds b = seen(words.get(j));
                if (b == null) continue;
                double wide = Math.min(a.getMaxX(), b.getMaxX()) - Math.max(a.getMinX(), b.getMinX());
                double tall = Math.min(a.getMaxY(), b.getMaxY()) - Math.max(a.getMinY(), b.getMinY());
                if (wide > OVERLAP_PX && tall > OVERLAP_PX) out.add("words over words: \"" + brief((Text) words.get(i)) + "\" and \"" + brief((Text) words.get(j)) + "\"");
            }
        }
    }

    /** A text's box in the scene; null where it is under a head that scrolled over it, which the scroller clips. */
    private static Bounds seen(Node n) {
        ScrollPane in = null;
        for (Node at = n; at != null && in == null; at = at.getParent()) if (at instanceof ScrollPane sp) in = sp;
        Bounds b = n.localToScene(n.getLayoutBounds());
        if (in == null) return b;
        Bounds view = in.localToScene(in.getLayoutBounds());
        return b.getMaxY() < view.getMinY() || b.getMinY() > view.getMaxY() ? null : b;
    }

    /** Whether a text is a cell of a grid of at least TABLE_COLUMNS columns. */
    private static boolean inTable(Node n) {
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
            walkPage(frame.ui.rootMenu, n -> {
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

    /** The words of every pill in the building pink on the page on show: the build buttons. */
    public List<String> buildButtons() throws Exception {
        return frame.read(() -> {
            List<String> out = new ArrayList<>();
            FrameBench.walk(frame.ui.rootMenu, n -> {
                if (!(n instanceof HBox pill) || !PagePictures.shown(n) || !Palette.BUILDING.equals(pill.getProperties().get("pieces.doorAccent"))) return;
                for (Node k : pill.getChildren()) if (k instanceof Label l && !"›".equals(l.getText())) { out.add(l.getText()); return; }
            });
            return out;
        });
    }

    /** The "Open wide" button of the page on show clicked (its first). */
    public void pressOpenWide() throws Exception { frame.pageButton(PanelPieces.OPEN_WIDE); }

    /** How many charts, rings and bars the page on show draws: canvases, and the game's own picture classes. */
    public int pictures() throws Exception {
        return frame.read(() -> {
            int[] n = {0};
            FrameBench.walk(frame.ui.rootMenu, k -> {
                if (!PagePictures.shown(k)) return;
                String c = k.getClass().getSimpleName();
                if (k instanceof javafx.scene.canvas.Canvas || k instanceof TimeChart || c.equals("SegmentBar") || c.equals("CauseBar") || c.equals("Sparkline")) n[0]++;
            });
            return n[0];
        });
    }

    /** The labels of the page's figures row (PanelPieces.figures), in order: each cell's label, figure, note and change. */
    public List<String> figureWords() throws Exception {
        return frame.read(() -> {
            List<String> out = new ArrayList<>();
            FrameBench.walk(frame.ui.rootMenu, n -> {
                if (!PagePictures.shown(n) || !Boolean.TRUE.equals(n.getProperties().get(PanelPieces.FIGURES_ROW))) return;
                FrameBench.walk(n, k -> { if (k instanceof Labeled l && l.getText() != null && !l.getText().isEmpty()) out.add(l.getText()); });
            });
            return out;
        });
    }

    /** The style of the label in the figures row that reads exactly this (its colour is in it), or null. */
    public String figureStyle(String text) throws Exception {
        return frame.read(() -> {
            String[] style = {null};
            FrameBench.walk(frame.ui.rootMenu, n -> {
                if (!PagePictures.shown(n) || !Boolean.TRUE.equals(n.getProperties().get(PanelPieces.FIGURES_ROW))) return;
                FrameBench.walk(n, k -> { if (style[0] == null && k instanceof Labeled l && text.equals(l.getText())) style[0] = l.getStyle(); });
            });
            return style[0];
        });
    }

    /** What Death care's card says, as the screen works it out: the ring's figure and how much of it is drawn, its colour, what it buys. */
    public record Card(String ring, double arc, String tone, String buys, String buysWords, boolean warns) { }

    /** Death care's card now, from the same NEEDS YOU rows the screen reads. */
    public Card deathCard() throws Exception {
        return frame.read(() -> {
            ServicesScreen.CareWords w = frame.ui.servicesScreen.deathWords(ham.citybuildersim.CityNeeds.measure(g, ham.citybuildersim.CityNeeds.PLAIN));
            return new Card(w.ring(), w.arc(), w.tone(), w.buys(), w.buysWords(), w.warns());
        });
    }

    /** Whether the city's ground has no plot free (the screen's own reading), and the colour the screen gives a full one. */
    public boolean groundFull() throws Exception { return frame.read(() -> frame.ui.servicesScreen.groundFull()); }

    public String groundFullTone() throws Exception { return frame.read(() -> frame.ui.servicesScreen.groundFullTone()); }

    /** The screen's own words for a ground with no plot free, a cause table with no cause, and a books page with nothing in it. */
    public static String groundFullWords() { return ServicesScreen.GROUND_FULL_WORDS; }

    public static String diseasesGone() { return ServicesScreen.DISEASES_GONE; }

    public static String nothingSpent() { return ServicesScreen.HEALTH_BOOKS_NOT_RUN; }

    public static String noCareBooks() { return ServicesScreen.HEALTH_BOOKS_NOTHING; }

    /** A ring as it is drawn or worked out: its figure, how much of it is drawn and its colour ("#rrggbb"). */
    public record Ring(String figure, double arc, String tone) { }

    /** The ring Build draws of a measure (BuildScreen.ringWords(), UX4's one reading). */
    public Ring buildRing(ham.citybuildersim.BuildAdvice.Measure m) throws Exception {
        return frame.read(() -> {
            BuildScreen.RingWords w = frame.ui.buildScreen.ringWords(m, ham.citybuildersim.CityNeeds.measure(g, ham.citybuildersim.CityNeeds.PLAIN));
            return new Ring(w.figure(), w.arc(), w.tone());
        });
    }

    /** The ring drawn in the row whose name is this, on the page on show: the nearest one round the name; null with none. */
    public Ring ringOf(String name) throws Exception {
        return frame.read(() -> {
            Ring[] at = {null};
            FrameBench.walk(frame.ui.frame.sheet, n -> {
                if (at[0] != null || !(n instanceof Labeled l) || !name.equals(l.getText()) || !PagePictures.shown(n)) return;
                for (Node up = n.getParent(); up != null && at[0] == null && up != frame.ui.frame.sheet; up = up.getParent()) at[0] = ringIn(up);
            });
            return at[0];
        });
    }

    private static Ring ringIn(Node in) {
        javafx.scene.shape.Arc[] arc = {null};
        FrameBench.walk(in, k -> { if (arc[0] == null && k instanceof javafx.scene.shape.Arc a && PagePictures.shown(k)) arc[0] = a; });
        if (arc[0] == null) return null;
        String[] figure = {""};
        FrameBench.walk(arc[0].getParent().getParent(), k -> { if (k instanceof Labeled l && l.getText() != null) figure[0] = l.getText(); });
        javafx.scene.paint.Color c = (javafx.scene.paint.Color) arc[0].getStroke();
        return new Ring(figure[0], -arc[0].getLength() / 360, String.format("#%02x%02x%02x", Math.round(c.getRed() * 255), Math.round(c.getGreen() * 255), Math.round(c.getBlue() * 255)));
    }

    /** The colour an alert's head on the page on show is drawn in, the head saying this in capitals; null with none. */
    public String alertStyle(String heading) throws Exception { return styleOf(heading.toUpperCase()); }

    /** The screen's own words for a city with no school (a figure's note), its books with nothing in them, and its ladder with no seat. */
    public static String noSchool() { return ServicesScreen.NO_SCHOOL; }

    public static String noSchoolBooks() { return ServicesScreen.EDUCATION_BOOKS_NOTHING; }

    /** ...and where the founding schools (EDU2) are all the city has. */
    public static String foundingBooks() { return ServicesScreen.EDUCATION_BOOKS_FOUNDING; }

    public String noLadder() throws Exception { return frame.read(() -> frame.ui.servicesScreen.noLadderWords()); }

    /* ===== Services > Utilities and Safety (UX9, slice A3) ===== */

    /** A figure of a system's row as the screen works it: its label, value, note and tone. */
    public record Fig(String label, String value, String note, String tone) { }

    /** The four figures of a system (Services' own Kpis), from the same NEEDS YOU rows the screen reads. */
    public List<Fig> kpis(String area) throws Exception {
        return frame.read(() -> {
            List<Fig> out = new ArrayList<>();
            for (ServicesScreen.Kpi k : frame.ui.servicesScreen.kpis(area, ham.citybuildersim.CityNeeds.measure(g, ham.citybuildersim.CityNeeds.PLAIN))) {
                out.add(new Fig(k.label(), k.value(), k.note(), k.tone()));
            }
            return out;
        });
    }

    /** The level of a system's dot (0 green, 1 amber, 2 red), as the chip draws it. */
    public int areaLevel(String area) throws Exception {
        return frame.read(() -> frame.ui.servicesScreen.areaLevel(area, ham.citybuildersim.CityNeeds.measure(g, ham.citybuildersim.CityNeeds.PLAIN)));
    }

    /** The power as the page tells it (ServicesScreen.powerStory()): the ring's figure and tone, its words, the figure's note, and whether the dispatch left load unserved. */
    public record Power(String figure, String tone, String words, String note, boolean left) { }

    public Power power() throws Exception {
        return frame.read(() -> {
            ServicesScreen.PowerStory s = frame.ui.servicesScreen.powerStory(ham.citybuildersim.CityNeeds.measure(g, ham.citybuildersim.CityNeeds.PLAIN));
            return new Power(s.served().figure(), BuildScreen.servedTone(s.served()), s.words(), s.note(), s.left());
        });
    }

    /** The screen's own words: the founding constabulary (null while a station is paid or none is on shift), the one forecast, the prison line. */
    public String foundingWords() throws Exception { return frame.read(() -> frame.ui.servicesScreen.foundingWords()); }

    public String foundingShort() throws Exception { return frame.read(() -> frame.ui.servicesScreen.foundingShort()); }

    public String forecastWords() throws Exception { return frame.read(() -> frame.ui.servicesScreen.forecastWords()); }

    public String noPrisonWords() throws Exception { return frame.read(() -> frame.ui.servicesScreen.noPrisonWords()); }

    public boolean noPrison() throws Exception { return frame.read(() -> frame.ui.servicesScreen.noPrison()); }

    /** A month's energy as the Utilities page writes it. */
    public static String energy(double kwh) { return ServicesScreen.energy(kwh); }

    public static String utilityBooksNothing() { return ServicesScreen.UTILITY_BOOKS_NOTHING; }

    public static String safetyBooksNotRun() { return ServicesScreen.SAFETY_BOOKS_NOT_RUN; }

    public static String safetyBooksNothing() { return ServicesScreen.SAFETY_BOOKS_NOTHING; }

    /** How far the page's outer scroller can travel (px): 0 while the body scrolls under a head that stays. */
    public double outerTravel() throws Exception {
        return frame.read(() -> Kept.Places.run(frame.ui.menuScroller));
    }

    /** Every scroller of the page on show that can travel up or down: its travel (px). */
    public List<Double> travels() throws Exception {
        return frame.read(() -> {
            List<Double> out = new ArrayList<>();
            FrameBench.walk(frame.ui.rootMenu, n -> { if (n instanceof ScrollPane sp && PagePictures.shown(n) && Kept.Places.run(sp) > 1) out.add(Kept.Places.run(sp)); });
            return out;
        });
    }

    /* ===== Infrastructure (UX9, slice B1) ===== */

    /** How many sliders the page on show draws: the fare's dial is the one control of its kind on Infrastructure. */
    public int sliders() throws Exception {
        return frame.read(() -> {
            int[] n = {0};
            FrameBench.walk(frame.ui.rootMenu, k -> { if (k instanceof javafx.scene.control.Slider && PagePictures.shown(k)) n[0]++; });
            return n[0];
        });
    }

    /** The size (px) of the type of the first words on the page that hold this part, or -1. */
    public double typeSize(String part) throws Exception {
        return frame.read(() -> {
            double[] size = {-1};
            FrameBench.walk(frame.ui.rootMenu, n -> {
                if (size[0] >= 0 || !PagePictures.shown(n) || !(n instanceof Labeled l) || l.getText() == null || !l.getText().contains(part)) return;
                Text t = inner(l);
                size[0] = t == null ? l.getFont().getSize() : t.getFont().getSize();
            });
            return size[0];
        });
    }

    /** How far the right edge of the first words on the page that read exactly this lies from the sheet's right edge (px), or -1 where there are none. */
    public double fromRight(String text) throws Exception {
        return frame.read(() -> {
            Node sheet = frame.ui.frame.sheet;
            double edge = sheet.localToScene(sheet.getLayoutBounds()).getMaxX();
            double[] at = {-1};
            FrameBench.walk(frame.ui.rootMenu, n -> {
                if (at[0] >= 0 || !PagePictures.shown(n) || !(n instanceof Labeled l) || !text.equals(l.getText())) return;
                at[0] = edge - l.localToScene(l.getLayoutBounds()).getMaxX();
            });
            return at[0];
        });
    }

    /** The screen's own words: Infrastructure's books with nothing in them, a transit line with none standing, a net's label. */
    public static String roadsUpkeep() { return InfrastructureScreen.ROADS_UPKEEP; }

    public static String noTransit() { return InfrastructureScreen.NO_TRANSIT; }
    public static String netLabel() { return InfrastructureScreen.NET_TO_THE_CITY; }

    /** The style of the first label on the page on show that reads exactly this (its colour is in it), or null (UX9: a berth's name and the word "full"). */
    public String styleOf(String text) throws Exception {
        return frame.read(() -> {
            String[] style = {null};
            FrameBench.walk(frame.ui.rootMenu, n -> {
                if (style[0] == null && PagePictures.shown(n) && n instanceof Labeled l && text.equals(l.getText())) style[0] = l.getStyle();
            });
            return style[0];
        });
    }

    /** Infrastructure opened by the screen's own door (open(page)) on a page by name, whatever the name (UX21: "Books" is no page now and lands on the first), and the page it shows. */
    public String openInfrastructure(String page) throws Exception {
        frame.act(() -> { frame.ui.frame.showGround(); frame.ui.pressRail("infrastructure"); frame.ui.infrastructureScreen.open(page); });
        return frame.read(() -> frame.ui.infrastructureScreen.infraPage);
    }

    /** Infrastructure's Freight page opened on one of its divisions, as the strip's chip opens it (UX9). */
    public void openDivision(String division) throws Exception {
        frame.act(() -> { frame.ui.frame.showGround(); frame.ui.pressRail("infrastructure"); frame.ui.infrastructureScreen.openDivision(division); });
    }

    /** The division strip's chips, in order, and the lines the Freight and Ports pages say with nothing built (UX9). */
    public static List<String> divisions() { return List.of(InfrastructureScreen.DIVISIONS); }
    public static String noDepot() { return InfrastructureScreen.NO_DEPOT_CARD; }
    public static String noTrack() { return InfrastructureScreen.NO_TRACK; }
    public static String noTerminal() { return InfrastructureScreen.NO_TERMINAL; }
    public static String fullWord() { return InfrastructureScreen.FULL; }
    public static String bandHead() { return InfrastructureScreen.BAND_HEAD; }

    /* =====================================================================
       PEOPLE (batch UX9, slice C1a)
       ===================================================================== */

    /** Read the same labels as both forms for cases the played town need not reach. */
    public static void peopleReadings(java.util.function.BiConsumer<String, Boolean> check) {
        var shortfall = new PeopleScreen.Homes(0, 8, -8, 0, 0, 0, false, true, Palette.WARN);
        var overcrowded = new PeopleScreen.Homes(8, 8, 0, 0, 0, 0, false, false, Palette.WARN);
        var housed = new PeopleScreen.Homes(8, 8, 0, 0, 0, 0, true, false, Palette.GOOD);
        check.accept("WRD1-C 1 No sharing does not imply that eight households have homes",
                shortfall.line().equals("Households without a home")
                        && shortfall.whole().equals("Households without a home · Shortfall 8 homes")
                        && overcrowded.line().equals("Households in overcrowded homes")
                        && overcrowded.cellNote().equals("Overcrowded") && housed.line().equals("All housed"));
        check.accept("WRD1-C 22 Housing and population limits are named even without arrivals",
                shortfall.word().equals("Housing shortage")
                        && PeopleScreen.noArrivals(15, 21, 0).equals("No arrivals · Housing at capacity")
                        && PeopleScreen.noArrivals(15, 21, .5).equals("No arrivals · Limited housing capacity")
                        && PeopleScreen.noArrivals(21, 21, 1).equals("No arrivals · At or above population potential"));

        for (double factor : new double[] {0, .65, 1}) {
            HBox row = PeopleScreen.housingRow(factor);
            check.accept("WRD1-C 2 Housing scales potential arrivals by " + factor,
                    firstWords(row.getChildren().get(0)).equals(String.format("%.0f%%", factor * 100))
                            && firstWords(row.getChildren().get(1)).equals("Housing multiplier for arrivals"));
        }

        var unskilled = new PeopleScreen.Rung(WageBand.NONE, 7, 7, 1, 1, 0);
        check.accept("WRD1-C 13 Seven eligible workers can fill all seven posts",
                PeopleScreen.idleWhy(unskilled, 0).equals("7 eligible workers · 7 unskilled posts")
                        && PeopleScreen.idleWhy(unskilled, 2).equals("7 eligible workers · 7 unskilled posts · 2 vacancies")
                        && PeopleScreen.rungFigures(unskilled).equals("7 posts · 7 eligible workers"));
        double premium = 1 + (LabourMarket.MAX_MULTIPLE - 1) / 4;
        var premiumPay = new PeopleScreen.Rung(WageBand.NONE, 7, 7, 1, premium, 0);
        var college = new PeopleScreen.Rung(WageBand.COLLEGE, 3, 3, 1, 1, 0);
        var university = new PeopleScreen.Rung(WageBand.UNIVERSITY, 2, 2, 1, 1, 0);
        double[] mix = new double[WageBand.values().length];
        check.accept("WRD1-C 14 Unskilled wages can exceed the market even with no arrivals",
                PeopleScreen.pulledWords(List.of(premiumPay, college, university)).equals(
                        String.format("Share of available recruits at above-market wages · No diploma %.0f%%", Migration.reach(premium) * 100))
                        && PeopleScreen.arrivalNote(mix).equals("No arrivals outside the diploma tier"));
        mix[WageBand.NONE.ordinal()] = 1;
        check.accept("WRD1-C 14 Workers without diplomas can arrive at the market rate",
                PeopleScreen.pulledWords(List.of(unskilled, college, university)).equals("No wage premium for unskilled, college or university workers")
                        && PeopleScreen.arrivalNote(mix).equals("Higher wages can attract workers without diplomas and graduates."));

        Currency.using(Currency.typed("Krona", "KRO", "kr", true), () -> {
            double cutoff = Money.foldAt(HouseholdBooks.HALF_DOLLAR);
            check.accept("WRD1-C 8 A nonzero estate transfer below the cutoff is named under the local amount",
                    PeopleScreen.nothing(Money.toDollars(cutoff / 2)) && !PeopleScreen.nothing(Money.toDollars(cutoff))
                            && PeopleScreen.nothingWords(List.of("estate cash passed to heirs"))
                            .equals("Under " + Money.unitPrice(cutoff) + " · estate cash passed to heirs"));
            check.accept("WRD1-C 9 Household money names the city's unit",
                    PeopleScreen.householdUnits().equals("Amounts in kr · Income less taxes, rent, fees and shopping"));
            return null;
        });

        check.accept("WRD1-C 21 Household estimates and food vouchers refer to different sales",
                PeopleScreen.shoppingEstimate(true, HouseholdAccounts.Basis.HOUSEHOLD)
                        .equals("Citywide average spending per person at the previous sale · Latest food voucher")
                        && PeopleScreen.shoppingEstimate(true, HouseholdAccounts.Basis.BASKET).equals("Full basket · Latest food voucher")
                        && PeopleScreen.shoppingEstimate(false, HouseholdAccounts.Basis.HOUSEHOLD).equals("This save has only the totals for this month."));
    }

    /** One of People's seven figures as the screen works it out: label, figure, note, tone and tooltip. */
    public record Vital(String label, String value, String note, String tone, String tip) { }

    /** People's figures now, from the cells both forms draw (PeopleScreen.peopleCells()). */
    public List<Vital> vitals() throws Exception {
        return frame.read(() -> {
            List<Vital> out = new ArrayList<>();
            for (PeopleScreen.Cell c : frame.ui.peopleScreen.peopleCells()) out.add(new Vital(c.label(), c.value(), c.note(), c.tone(), c.where()));
            return out;
        });
    }

    /** The orphans' share of a basket at the last sale, the model's (HouseholdBalance.GroceryRow.gotShare()) as their row holds it, or NaN with no row (SCW1, BSK1). */
    public double orphansGot() throws Exception {
        return frame.read(() -> {
            PeopleScreen.ShortRow r = frame.ui.peopleScreen.orphansRow();
            return r == null ? Double.NaN : r.got();
        });
    }

    /** A share of a basket in a row's words (PolicyScreen.basketShare(); SCW1, BSK1). */
    public static String basketShare(double share) { return PolicyScreen.basketShare(share); }

    /** The orphans' row of Household money's "who goes short" as the screen reads it: {what they got in words, the food voucher chip}, or null. */
    public String[] orphansRow() throws Exception {
        return frame.read(() -> {
            PeopleScreen.ShortRow r = frame.ui.peopleScreen.orphansRow();
            return r == null ? null : new String[] {r.gotWords(), r.chip()};
        });
    }

    /** The orphans' tooltip in full, and the unhoused's, as the screen words them. */
    public String orphansTip() throws Exception { return frame.read(() -> frame.ui.peopleScreen.orphansWords(frame.ui.peopleScreen.orphansRow())); }

    public String unhousedTip() throws Exception { return frame.read(() -> frame.ui.peopleScreen.unhousedWords()); }

    /** GOING SHORT's verdict on a share, as the page reads it, and the whole of its words for the tooltip. */
    public static String goingShortTone(double hunger) { return PeopleScreen.goingShortTone(hunger); }

    public String goingShortWords() throws Exception { return frame.read(() -> frame.ui.peopleScreen.goingShortWords()); }

    /** The figure a count is written as on the page (Money.people). */
    public static String people(double v) { return Money.people(v); }

    /** The unhoused by age, summed: the people with no door (the page's NO HOME). */
    public double unhoused() throws Exception {
        return frame.read(() -> { double s = 0; for (double v : frame.ui.peopleScreen.unhousedByBand()) s += v; return s; });
    }

    /** The served rings of the four cares as Services draws them: the figure each says, and the tone. */
    public List<String[]> careRings() throws Exception {
        return frame.read(() -> {
            List<ham.citybuildersim.CityNeeds.Need> all = ham.citybuildersim.CityNeeds.measure(g, SummaryScreen.WORDS);
            List<String[]> out = new ArrayList<>();
            ServicesScreen s = frame.ui.servicesScreen;
            for (ham.citybuildersim.CareType care : new ham.citybuildersim.CareType[] {ham.citybuildersim.CareType.GENERAL,
                    ham.citybuildersim.CareType.CHILDCARE, ham.citybuildersim.CareType.SENIOR}) {
                ServicesScreen.CareWords w = s.careWords(care, all);
                out.add(new String[] {w.name(), w.ring(), w.tone()});
            }
            ServicesScreen.CareWords d = s.deathWords(all);
            out.add(new String[] {d.name(), d.ring(), d.tone()});
            return out;
        });
    }

    /** The styles of every shown label that reads exactly this, in drawing order: a ring's figure carries its tone. */
    public List<String> stylesOf(String text) throws Exception {
        return frame.read(() -> {
            List<String> out = new ArrayList<>();
            FrameBench.walk(frame.ui.rootMenu, n -> {
                if (PagePictures.shown(n) && n instanceof Labeled l && text.equals(l.getText())) out.add(l.getStyle());
            });
            return out;
        });
    }

    /** The style of the figure of the cell of the figures row that has this label (its colour is in it), or null. */
    public String valueStyle(String cell) throws Exception {
        return frame.read(() -> {
            String[] style = {null};
            FrameBench.walk(frame.ui.rootMenu, n -> {
                if (!PagePictures.shown(n) || !Boolean.TRUE.equals(n.getProperties().get(PanelPieces.FIGURES_ROW))) return;
                FrameBench.walk(n, k -> {
                    if (style[0] == null && k instanceof javafx.scene.layout.VBox v && v.getChildren().size() >= 2 && v.getChildren().get(0) instanceof Labeled l
                            && cell.equals(l.getText()) && v.getChildren().get(1) instanceof Labeled f) style[0] = f.getStyle();
                });
            });
            return style[0];
        });
    }

    /** The smallest type (px) of the shown labels whose words start with this, or -1 where there is none. */
    public double leastType(String start) throws Exception {
        return frame.read(() -> {
            double[] least = {-1};
            FrameBench.walk(frame.ui.rootMenu, n -> {
                if (!PagePictures.shown(n) || !(n instanceof Labeled l) || l.getText() == null || !l.getText().startsWith(start)) return;
                double size = l.getFont().getSize();
                if (least[0] < 0 || size < least[0]) least[0] = size;
            });
            return least[0];
        });
    }

    /** Whether the month's draw has been struck (the bridge has figures to show). */
    public boolean drawStruck() throws Exception { return frame.read(() -> frame.ui.peopleScreen.drawStruck()); }

    /** The figures WHY PEOPLE COME shows, as the screen writes them: the jobs' draw, the homes' draw, the city's draw, the four pulls. */
    public List<String> bridgeFigures() throws Exception {
        return frame.read(() -> {
            PeopleScreen.Bridge br = frame.ui.peopleScreen.bridge();
            return List.of(Money.people(br.jobDraw()), Money.people(br.homeDraw()), Money.people(br.draws()), PeopleScreen.times(br.jobsPull()),
                    PeopleScreen.times(br.senior()), PeopleScreen.times(br.rent()), PeopleScreen.times(br.crime()));
        });
    }

    /* =====================================================================
       PEOPLE'S SECOND HALF (slice C1b): the households, the outside, the pool, the work
       ===================================================================== */

    /** A household shape of the mosaic as the model counts it: its short name, its count as the page writes it, and whether it has a tier ramp. */
    public record HouseholdShape(String name, String count, boolean ramp) { }

    /** Every shape of mosaic()'s three strips, the retired, the families and the outside. */
    public List<HouseholdShape> shapes() throws Exception {
        return frame.read(() -> {
            List<HouseholdShape> out = new ArrayList<>();
            for (List<PeopleScreen.Piece> strip : frame.ui.peopleScreen.mosaic()) {
                for (PeopleScreen.Piece p : strip) out.add(new HouseholdShape(p.name(), Money.people(p.count()), p.tiers() != null));
            }
            return out;
        });
    }

    /** The shapes the homes group names: mosaic()'s retired and families strips (the outside strip is the OUTSIDE group's tiles). */
    public List<HouseholdShape> homesShapes() throws Exception {
        return frame.read(() -> {
            List<HouseholdShape> out = new ArrayList<>();
            List<List<PeopleScreen.Piece>> strips = frame.ui.peopleScreen.mosaic();
            for (int i = 0; i < 2; i++) for (PeopleScreen.Piece p : strips.get(i)) out.add(new HouseholdShape(p.name(), Money.people(p.count()), p.tiers() != null));
            return out;
        });
    }

    /** How many shown nodes hold, among their own children, a label reading exactly `name` and one reading exactly `count`: a shape's row or tile. */
    public int rowsHolding(String name, String count) throws Exception {
        return frame.read(() -> {
            int[] n = {0};
            FrameBench.walk(frame.ui.rootMenu, k -> {
                if (!PagePictures.shown(k) || !(k instanceof Parent p)) return;
                boolean hasName = false, hasCount = false;
                for (Node c : p.getChildrenUnmodifiable()) {
                    if (!(c instanceof Labeled l) || !PagePictures.shown(c)) continue;
                    hasName |= name.equals(l.getText());
                    hasCount |= count.equals(l.getText());
                }
                if (hasName && hasCount) n[0]++;
            });
            return n[0];
        });
    }

    /** The words on the page on show, drawn or written, that end in an ellipsis. */
    public List<String> ellipses() throws Exception {
        return frame.read(() -> {
            List<String> out = new ArrayList<>();
            walkPage(frame.ui.rootMenu, n -> {
                if (!PagePictures.shown(n)) return;
                String s = null;
                if (n instanceof Labeled l && l.getText() != null && !l.getText().isEmpty()) {
                    Text t = inner(l);
                    s = t == null ? l.getText() : t.getText();
                } else if (n instanceof Text t && !(t.getParent() instanceof Labeled)) {
                    s = t.getText();
                }
                if (s != null && (s.endsWith("…") || s.endsWith("..."))) out.add(s);
            });
            return out;
        });
    }

    /** How far down the sheet each shown label reading exactly this stands (px from the sheet's top), in drawing order. */
    public List<Double> downPageAll(String exact) throws Exception {
        return frame.read(() -> {
            List<Double> out = new ArrayList<>();
            Node sheet = frame.ui.frame.sheet;
            double top = sheet.localToScene(sheet.getLayoutBounds()).getMinY();
            FrameBench.walk(frame.ui.rootMenu, n -> {
                if (PagePictures.shown(n) && n instanceof Labeled l && exact.equals(l.getText())) out.add(n.localToScene(n.getLayoutBounds()).getMinY() - top);
            });
            return out;
        });
    }

    /** The ladder's rungs as the model has them: the band's name, its figures, its chance chip and its pay chip, as the page writes them. */
    public List<String[]> rungs() throws Exception {
        return frame.read(() -> {
            List<String[]> out = new ArrayList<>();
            for (PeopleScreen.Rung r : frame.ui.peopleScreen.ladder()) {
                out.add(new String[] {r.band().label(), PeopleScreen.rungFigures(r), PeopleScreen.chanceChip(r), PeopleScreen.payChip(r)});
            }
            return out;
        });
    }

    /** The type size (px) of the words `split` that stand in the same tile or row as the label `name`, or -1: the outside tile's own words, not the same words elsewhere. */
    public double typeOfSplit(String name, String split) throws Exception {
        return frame.read(() -> {
            double[] least = {-1};
            FrameBench.walk(frame.ui.rootMenu, n -> {
                if (!PagePictures.shown(n) || !(n instanceof Labeled l) || !split.equals(l.getText())) return;
                Parent up = l.getParent();
                for (int i = 0; i < 4 && up != null; i++, up = up.getParent()) {
                    boolean[] holds = {false};
                    FrameBench.walk(up, k -> holds[0] |= k instanceof Labeled m && name.equals(m.getText()));
                    if (!holds[0]) continue;
                    Text t = inner(l);
                    double size = t == null ? l.getFont().getSize() : t.getFont().getSize();
                    if (least[0] < 0 || size < least[0]) least[0] = size;
                    return;
                }
            });
            return least[0];
        });
    }

    /** The pool's small lines as they start. */
    public List<String> poolSmallWords() throws Exception { return frame.read(() -> frame.ui.peopleScreen.poolSmallWords()); }

    /** The outside tiles as the model has them: name and split. */
    public List<String[]> outsideTiles() throws Exception {
        return frame.read(() -> {
            List<String[]> out = new ArrayList<>();
            for (PeopleScreen.Tile t : frame.ui.peopleScreen.outsideTiles()) out.add(new String[] {t.name(), t.split()});
            return out;
        });
    }

    /** "1 flatshare" and "5 flatshares", as the homes card and its line say them. */
    public static String flatshares(double n) { return PeopleScreen.flatshares(n); }

    /** The households card's one line for the tables behind Wide. */
    public static String householdsWide() { return PeopleScreen.HOUSEHOLDS_WIDE; }

    /** The work card's one line for the tables behind Wide. */
    public static String workWide() { return PeopleScreen.WORK_WIDE; }

    /** The short name of every shape a household tile or row can carry: the family shapes and the outside strip's. */
    public static List<String> everyShapeName() {
        List<String> out = new ArrayList<>();
        for (ham.citybuildersim.FamilyStructure s : ham.citybuildersim.FamilyStructure.values()) out.add(PeopleScreen.shortShape(s));
        for (ham.citybuildersim.AgeBand a : ham.citybuildersim.AgeBand.values()) out.add("orphans, " + a.getLabel().toLowerCase());
        out.addAll(List.of("out of work", "students", "in prison", "owner families"));
        return out;
    }

    /** How many rows a shape of this name takes, as TILE_MIN wide lets its label wrap: the lines its short name needs at the narrowest tile. */
    public static int tileLines(String name) {
        Text t = new Text(name), one = new Text("A");
        t.setFont(javafx.scene.text.Font.font(Palette.Fonts.sans(), Palette.SIZE_LABEL));
        one.setFont(t.getFont());
        t.setWrappingWidth(PeopleScreen.TILE_TEXT);
        return (int) Math.round(t.getLayoutBounds().getHeight() / one.getLayoutBounds().getHeight());
    }

    /* =====================================================================
       HOUSEHOLD MONEY (slice C2a): the five figures, the verdict, the grid and the open household's books
       ===================================================================== */

    /** Household money's five figures from the cells both forms draw (PeopleScreen.moneyCells()). */
    public List<Vital> moneyVitals() throws Exception {
        return frame.read(() -> {
            List<Vital> out = new ArrayList<>();
            for (PeopleScreen.Cell c : frame.ui.peopleScreen.moneyCells()) out.add(new Vital(c.label(), c.value(), c.note(), c.tone(), c.where()));
            return out;
        });
    }

    /** GOING SHORT's short note, as People's figure says it. */
    public String goingShortNote() throws Exception { return frame.read(() -> frame.ui.peopleScreen.goingShortNote()); }

    /** The verdict as the screen works it out: its sentence, chip word and tone, the kinds counted, and the kinds below the rule that go hungry or live on savings ({label, the fold's words, households as a row says them, key}). */
    public record Said(String words, String word, String tone, String whole, int kinds, int shortKinds, List<String[]> hungry, List<String[]> savings) { }

    public Said said() throws Exception {
        return frame.read(() -> {
            PeopleScreen.Verdict v = frame.ui.peopleScreen.verdict();
            List<String[]> hungry = new ArrayList<>(), savings = new ArrayList<>();
            for (PeopleScreen.Kind k : v.hungry()) hungry.add(new String[] {k.label(), k.words(), Money.shortNumber(k.households()) + " of them", k.key()});
            for (PeopleScreen.Kind k : v.onSavings()) savings.add(new String[] {k.label(), k.words(), Money.shortNumber(k.households()) + " of them", k.key()});
            return new Said(v.words(), v.word(), v.tone(), v.whole(), v.kinds(), v.shortKinds(), hungry, savings);
        });
    }

    /** WHO GOES WITHOUT's own figure, the words the verdict's last clause is. */
    public String hungerFigure() throws Exception { return frame.read(() -> Pieces.hunger(g).figure()); }

    /** A cell of the grid opened, as a click on it opens it ("" for none); the page is drawn again. */
    public void openCell(String key) throws Exception {
        frame.act(() -> {
            frame.ui.peopleScreen.openCell = key;
            frame.ui.peopleScreen.revealOpened = false;
            frame.ui.peopleScreen.showHouseholdMenu();
        });
    }

    /** The cell the page has open now (empty for none: the wide page then shows the common household's books without writing it). */
    public String openKey() throws Exception { return frame.read(() -> frame.ui.peopleScreen.openCell); }

    /* ----- the household's books docked beside the panel (HHS1, docs/queue/HHS1.md) ----- */

    /** Whether Household money is on show with cards docked beside the panel (PageDock): the household's books, which the page's sweeps take as its own. */
    private boolean booksDocked() {
        return "showHouseholdMenu".equals(frame.ui.currentScreen) && frame.ui.frame.dock.showing();
    }

    /** Every node under `root`, then, with the household's books docked beside the panel, the dock's: the books are the page's, though the stage holds them. */
    private void walkPage(Node root, java.util.function.Consumer<Node> each) {
        FrameBench.walk(root, each);
        if (booksDocked()) FrameBench.walk(frame.ui.frame.dock.box, each);
    }

    /** The docked books' words, as the page names them (HHS1): the dock's key, the ×'s accessible text, a tier's key, the basket's lines and their note, the four figures on top. */
    public static String booksDock() { return PeopleScreen.BOOKS_DOCK; }
    public static String closeBooks() { return PeopleScreen.CLOSE_BOOKS; }
    public static String tierKey() { return PeopleScreen.TIER_KEY; }
    public static String fullBasket() { return PeopleScreen.FULL_BASKET; }
    public static String wantedToSpend() { return PeopleScreen.WANTED; }
    public static String plannedToSpend() { return PeopleScreen.PLANNED; }
    public static String atTheShops() { return PeopleScreen.AT_THE_SHOPS; }
    public static String planAndShops() { return PeopleScreen.PLAN_AND_SHOPS; }
    public static String tile(int i) { return PeopleScreen.DOCK_TILES[i]; }
    public static String basketsGot() { return PeopleScreen.BASKETS_GOT; }
    public static String ofTakeHome() { return PeopleScreen.OF_TAKE_HOME; }
    public static String planShare() { return PeopleScreen.PLAN_SHARE; }
    public static String shoppingShare() { return PeopleScreen.SHOPPING_SHARE; }
    public static String cappedPlan() { return PeopleScreen.CAPPED_PLAN; }
    /** A share as the books say one, and a run of months (PeopleScreen.pct() as booksShare(), monthsRun()): the screen's formatting of HouseholdBooks' figures. */
    public static String booksShare(double share) { return PeopleScreen.pct(share); }
    /** The docked books' names REV-HHS1-c gave: debt()'s one name, the card share's line, the worth's line, the holdings' block. */
    public static String owedOnCards() { return PeopleScreen.OWED_ON_CARDS; }
    public static String holdACard()   { return PeopleScreen.HOLD_A_CARD; }
    public static String worth()       { return PeopleScreen.WORTH; }
    public static String paperHead()   { return PeopleScreen.PAPER_HEAD; }
    /** The books' note of a short month with the months of savings behind it, as the screen words it (PeopleScreen.shortNote()); null with none. */
    public static String shortNote(ham.citybuildersim.HouseholdBooks books) { return PeopleScreen.shortNote(books); }
    public static String monthsRun(double months) { return PeopleScreen.monthsRun(months); }
    public static String studentHead() { return PeopleScreen.STUDENT_HEAD; }

    /** The key the cards docked beside the panel stand under (PageDock.page()), or null with none on show. */
    public String dockPage() throws Exception { return frame.read(() -> frame.ui.frame.dock.showing() ? frame.ui.frame.dock.page() : null); }

    /** The words of the household's books docked beside the panel, in drawing order; empty with none docked. */
    public List<String> dockWords() throws Exception {
        return frame.read(() -> {
            List<String> out = new ArrayList<>();
            if (!booksDocked()) return out;
            FrameBench.walk(frame.ui.frame.dock.box, n -> {
                if (!PagePictures.shown(n)) return;
                if (n instanceof Labeled l && l.getText() != null && !l.getText().isEmpty()) out.add(l.getText());
                else if (n instanceof Text t && !t.getText().isEmpty() && !(t.getParent() instanceof Labeled)) out.add(t.getText());
            });
            return out;
        });
    }

    /** The page docked beside the panel and on show, or null (KeptCheck 114 reads the household's books by it, as it reads Who pays by PolicyBench's). */
    public String docked() throws Exception {
        return frame.read(() -> frame.ui.frame.dock.showing() ? frame.ui.frame.dock.page() : null);
    }

    /** The dock's scroll: {px from its top, its run, its window's height}; null with nothing docked. */
    public double[] dockScroll() throws Exception {
        return frame.read(() -> {
            PageDock dock = frame.ui.frame.dock;
            if (!dock.showing()) return null;
            double run = Math.max(0, dock.box.getHeight() - dock.scroller.getViewportBounds().getHeight());
            return new double[] {dock.scroller.getVvalue() * run, run, dock.scroller.getViewportBounds().getHeight()};
        });
    }

    /** The dock scrolled to a pixel, as the wheel does (its value is a fraction of the run). */
    public void dockScrollTo(double px) throws Exception {
        frame.act(() -> {
            PageDock dock = frame.ui.frame.dock;
            double run = Math.max(1, dock.box.getHeight() - dock.scroller.getViewportBounds().getHeight());
            dock.scroller.setVvalue(Math.max(0, Math.min(1, px / run)));
        });
    }

    /** How many nodes are the ones they had across a month played and drawn: {the panel's, those kept, the dock's, those kept}. */
    public int[] monthKeeps() throws Exception {
        java.util.Set<Node> before = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
        frame.act(() -> {
            FrameBench.walk(frame.ui.rootMenu, before::add);
            if (frame.ui.frame.dock.showing()) FrameBench.walk(frame.ui.frame.dock.box, before::add);
        });
        frame.month();
        int[] out = {0, 0, 0, 0};
        frame.act(() -> {
            FrameBench.walk(frame.ui.rootMenu, n -> {
                out[0]++;
                if (before.contains(n)) out[1]++;
            });
            if (frame.ui.frame.dock.showing()) FrameBench.walk(frame.ui.frame.dock.box, n -> {
                out[2]++;
                if (before.contains(n)) out[3]++;
            });
        });
        return out;
    }

    /**
     * Words under the docked books that run past a box of fixed width they stand in (REV-HHS1 7): a column of the three, a half of the
     * statement, a tile, the card - a box whose least, most and own width are one. None when every name and figure wraps or stacks in its own;
     * faults() sees words over words and the dock's sides, not a name that runs into the next column's empty height.
     */
    public List<String> dockSpills() throws Exception {
        return frame.read(() -> {
            List<String> out = new ArrayList<>();
            if (!booksDocked()) return out;
            FrameBench.walk(frame.ui.frame.dock.box, n -> {
                if (!(n instanceof javafx.scene.layout.Region r) || !PagePictures.shown(n)) return;
                double w = r.getMaxWidth();
                if (!(w > 0 && Double.isFinite(w) && r.getMinWidth() == w)) return;
                Bounds own = r.localToScene(r.getLayoutBounds());
                FrameBench.walk(r, m -> {
                    if (m == r || !PagePictures.shown(m) || !(m instanceof Labeled l) || l.getText() == null || l.getText().isEmpty()) return;
                    Text t = inner(l);
                    if (t == null) return;
                    Bounds at = t.localToScene(t.getLayoutBounds());
                    if (at.getMaxX() > own.getMaxX() + .5 || at.getMinX() < own.getMinX() - .5) {
                        out.add(String.format(java.util.Locale.ROOT, "\"%s\" from %.1f to %.1f, past its %.0f px box from %.1f to %.1f",
                                l.getText(), at.getMinX(), at.getMaxX(), w, own.getMinX(), own.getMaxX()));
                    }
                });
            });
            return out;
        });
    }

    /** The dock's least width, the borrow quote's (PageDock.WIDTH): what the household's books get where the window leaves less across. */
    public static double dockLeastWidth() { return PageDock.WIDTH; }

    /**
     * The open cell's books drawn new at the dock's least width (PageDock.WIDTH, the borrow quote's: what the books get where the window leaves
     * less across), laid in the dock in place of the kept card: {its dockSpills(), its dockFaults(), dockWidest()'s first three}; then the kept
     * card is put back as it was. Null with no books docked.
     */
    public List<List<String>> dockAtLeast() throws Exception {
        if (dockCard() == null) return null;
        List<Node> kept = new ArrayList<>();
        frame.act(() -> {
            PageDock dock = frame.ui.frame.dock;
            kept.addAll(dock.box.getChildren());
            Kept.draw(new Kept.Pool(), () -> {
                Node least = Kept.scope("least", () -> frame.ui.peopleScreen.booksAt(PageDock.WIDTH));
                Kept.set(dock.box.getChildren(), least == null ? List.of() : List.of(least));
            });
        });
        List<String> widest = dockWidest();
        List<List<String>> out = List.of(dockSpills(), dockFaults(), widest.subList(0, Math.min(3, widest.size())));
        frame.act(() -> Kept.set(frame.ui.frame.dock.box.getChildren(), kept));
        return out;
    }

    /**
     * The docked books' blocks as laid, the card's own children's heights in order, then the three columns' own heights (each its rows', not
     * the row's stretch): a measure for the record (sections 12c and 12d print it), not a law. "nothing docked" with none.
     */
    public String dockBlocks() throws Exception {
        return frame.read(() -> {
            if (!booksDocked()) return "nothing docked";
            StringBuilder s = new StringBuilder("blocks");
            for (Node card : frame.ui.frame.dock.box.getChildren()) {
                if (!(card instanceof Parent p)) continue;
                for (Node block : p.getChildrenUnmodifiable()) s.append(' ').append(Math.round(block.getLayoutBounds().getHeight()));
            }
            FrameBench.walk(frame.ui.frame.dock.box, n -> {
                if (!(n instanceof HBox h) || h.getChildren().size() != 3) return;
                if (!(h.getChildren().get(0) instanceof javafx.scene.layout.VBox v && v.getMinWidth() > 0 && v.getMinWidth() == v.getMaxWidth())) return;
                if (!h.getChildren().stream().allMatch(c -> c instanceof javafx.scene.layout.Region)) return;
                s.append("; columns");
                for (Node c : h.getChildren()) {
                    javafx.scene.layout.Region r = (javafx.scene.layout.Region) c;
                    s.append(' ').append(Math.round(r.prefHeight(r.getWidth())));
                }
            });
            return s.toString();
        });
    }

    /**
     * Where a block of the docked books' columns stands: {the column it is in, 0 to 2, and its head's node}, found by the head's words; null
     * where no column has it (REV-HHS1-c round 2's 1: a block keeps its column, as the same nodes, across the clock's redraws).
     */
    public Object[] dockBlockAt(String head) throws Exception {
        return frame.read(() -> {
            Object[][] found = {null};
            if (!booksDocked()) return null;
            FrameBench.walk(frame.ui.frame.dock.box, n -> {
                if (found[0] != null || !(n instanceof HBox h) || h.getChildren().size() != 3) return;
                if (!(h.getChildren().get(0) instanceof javafx.scene.layout.VBox v && v.getMinWidth() > 0 && v.getMinWidth() == v.getMaxWidth())) return;
                for (int i = 0; i < 3; i++) {
                    final int column = i;
                    FrameBench.walk(h.getChildren().get(i), m -> {
                        if (found[0] == null && m instanceof Labeled l && head.equals(l.getText())) found[0] = new Object[] {column, m};
                    });
                }
            });
            return found[0];
        });
    }

    /**
     * The docked books' boxes of fixed width (dockSpills()'s), each as "W px: \"words\" N px in": its width and the words that reach furthest
     * across it from its left edge, the widest first; a measure for the record (section 12c prints the first few), not a law.
     */
    public List<String> dockWidest() throws Exception {
        return frame.read(() -> {
            List<Object[]> found = new ArrayList<>();
            if (booksDocked()) FrameBench.walk(frame.ui.frame.dock.box, n -> {
                if (!(n instanceof javafx.scene.layout.Region r) || !PagePictures.shown(n)) return;
                double w = r.getMaxWidth();
                if (!(w > 0 && Double.isFinite(w) && r.getMinWidth() == w)) return;
                Bounds own = r.localToScene(r.getLayoutBounds());
                double[] most = {0};
                String[] who = {""};
                FrameBench.walk(r, m -> {
                    if (m == r || !PagePictures.shown(m) || !(m instanceof Labeled l) || l.getText() == null || l.getText().isEmpty()) return;
                    Text t = inner(l);
                    if (t == null) return;
                    double reach = t.localToScene(t.getLayoutBounds()).getMaxX() - own.getMinX();
                    if (reach > most[0]) { most[0] = reach; who[0] = l.getText(); }
                });
                found.add(new Object[] {most[0] - own.getWidth(), String.format(java.util.Locale.ROOT, "%.0f px: \"%s\" %.0f px in", own.getWidth(), who[0], most[0])});
            });
            found.sort((a, c) -> Double.compare((double) c[0], (double) a[0]));
            List<String> out = new ArrayList<>();
            for (Object[] x : found) out.add((String) x[1]);
            return out;
        });
    }

    /* ----- UX20's comparisons on the docked books (REV-HHS1 8: KeptCheck holds the card, the switch, the camera and a fresh draw where the books are) ----- */

    /** The docked books' card, the dock's first, or null with no books docked. */
    public Node dockCard() throws Exception {
        return frame.read(() -> booksDocked() && !frame.ui.frame.dock.box.getChildren().isEmpty() ? frame.ui.frame.dock.box.getChildren().get(0) : null);
    }

    /** The docked books' flow, or null where none is drawn (the statement half, a kind with no flow). */
    public SankeyPane dockPane() throws Exception {
        return frame.read(() -> {
            SankeyPane[] at = {null};
            if (booksDocked()) FrameBench.walk(frame.ui.frame.dock.box, n -> { if (at[0] == null && n instanceof SankeyPane p && PagePictures.shown(n)) at[0] = p; });
            return at[0];
        });
    }

    /** The docked books' switch of the halves: its two buttons, The flow's and The statement's, in order (none with no books docked). */
    public List<javafx.scene.control.Button> dockSwitch() throws Exception {
        return frame.read(() -> {
            List<javafx.scene.control.Button> out = new ArrayList<>();
            if (booksDocked()) FrameBench.walk(frame.ui.frame.dock.box, n -> {
                if (n instanceof javafx.scene.control.Button b && PagePictures.shown(n)
                        && (PeopleScreen.FLOW_HALF.equals(b.getText()) || PeopleScreen.STATEMENT_HALF.equals(b.getText()))) out.add(b);
            });
            return out;
        });
    }

    /** Whether the screen holds the books on their statement half (PeopleScreen.statementView). */
    public boolean dockStatementOn() throws Exception {
        return frame.read(() -> frame.ui.peopleScreen.statementView);
    }

    /** Every node under the docked books' card, the card first; none with no books docked. */
    public List<Node> dockNodes() throws Exception {
        return frame.read(() -> {
            List<Node> out = new ArrayList<>();
            if (booksDocked() && !frame.ui.frame.dock.box.getChildren().isEmpty()) FrameBench.walk(frame.ui.frame.dock.box.getChildren().get(0), out::add);
            return out;
        });
    }

    /**
     * The docked flow's camera put by hand as UX20 puts Wide's - zoomed 2.5 times at a third across and half down, then panned 37 and 21 - and the
     * page drawn again: {whether that redraw held the zoom, the camera as put}; null with no flow docked.
     */
    public Object[] putDockCamera() throws Exception {
        SankeyPane pane = dockPane();
        if (pane == null) return null;
        double[] zoom = new double[1];
        frame.act(() -> {
            pane.zoomAt(pane.viewWidth() * .3, pane.viewHeight() * .5, 2.5);
            pane.camera().set(pane.camera().zoom(), pane.camera().x() + 37, pane.camera().y() + 21);
            zoom[0] = pane.camera().zoom();
            frame.ui.peopleScreen.showHouseholdMenu();
        });
        return frame.read(() -> new Object[] {pane.camera().zoom() == zoom[0] && zoom[0] > 1, pane.camera().toString()});
    }

    /** The docked flow's camera as it stands, or null with no flow docked. */
    public String dockCamera() throws Exception {
        SankeyPane pane = dockPane();
        return pane == null ? null : frame.read(() -> pane.camera().toString());
    }

    /**
     * The docked books against a draw of them built new (REV-HHS1 8, KeptCheck's againstNew on the dock): the kept cards' signature, then the
     * cards drawn from a pool of nothing at the same width and laid out, their signature, and the kept cards put back as they were. The first
     * line where the two differ, or null where the kept books show what new ones would; null with no books docked.
     */
    public String dockAgainstNew() throws Exception {
        if (dockCard() == null) return null;
        List<String> kept = frame.read(() -> KeptBench.signatureOf(frame.ui.frame.dock.box));
        List<List<Node>> held = new ArrayList<>();
        frame.act(() -> held.add(frame.ui.frame.dock.drawFresh()));
        List<String> fresh = frame.read(() -> KeptBench.signatureOf(frame.ui.frame.dock.box));
        frame.act(() -> frame.ui.frame.dock.putBack(held.get(0)));
        for (int i = 0; i < Math.max(kept.size(), fresh.size()); i++) {
            String a = i < kept.size() ? kept.get(i) : "(none)", b = i < fresh.size() ? fresh.get(i) : "(none)";
            if (!a.equals(b)) return "line " + i + ": kept " + a + " / new " + b;
        }
        return null;
    }

    /**
     * The dock as laid out, in the stage's frame: {its cards' height at their width, the room it has (PageDock.room()), the scroller's
     * height, 1 where its cards are taller than its view (it scrolls) else 0, the scroller's left edge, its right edge, the Needs column's
     * left edge, the cards' width, 1 with the console unfolded else 0}; null with nothing docked.
     */
    public double[] dockFit() throws Exception {
        return frame.read(() -> {
            PageDock dock = frame.ui.frame.dock;
            if (!dock.showing() || !(dock.scroller.getParent() instanceof javafx.scene.layout.Region stage)) return null;
            double cards = dock.box.prefHeight(dock.box.getWidth());
            double view = dock.scroller.getViewportBounds().getHeight();
            Bounds at = dock.scroller.getBoundsInParent();
            BottomConsole console = frame.ui.frame.console;
            return new double[] {cards, dock.room(), dock.scroller.getHeight(), cards > view + 0.5 ? 1 : 0, at.getMinX(), at.getMaxX(),
                    stage.getWidth() - NeedsBar.OFF - NeedsBar.WIDTH, dock.box.getWidth(), console.box.isVisible() && !console.folded ? 1 : 0};
        });
    }

    /** The least type (px) of the docked books' words, leaving out what a Sankey drawer draws (UX24's own); -1 with none docked. */
    public double dockType() throws Exception {
        return frame.read(() -> {
            double[] least = {-1};
            if (!booksDocked()) return least[0];
            FrameBench.walk(frame.ui.frame.dock.box, n -> {
                if (!PagePictures.shown(n) || !(n instanceof Labeled l) || l.getText() == null || l.getText().isEmpty() || inFlow(n)) return;
                if (least[0] < 0 || l.getFont().getSize() < least[0]) least[0] = l.getFont().getSize();
            });
            return least[0];
        });
    }

    /** The node in the docked books that says `words` or carries them as its accessible text, clicked as the mouse clicks it; false with none. */
    public boolean pressInDock(String words) throws Exception {
        Node hit = frame.read(() -> {
            Node[] at = {null};
            if (!booksDocked()) return null;
            FrameBench.walk(frame.ui.frame.dock.box, n -> {
                if (at[0] != null || !PagePictures.shown(n)) return;
                boolean says = n instanceof Labeled l && words.equals(l.getText()) || words.equals(n.getAccessibleText());
                if (!says) return;
                Node c = n;
                while (c != null && c.getOnMouseClicked() == null && !(c instanceof javafx.scene.control.ButtonBase)) c = c.getParent();
                if (c != null) at[0] = c;
            });
            return at[0];
        });
        if (hit == null) return false;
        frame.act(() -> {
            if (hit instanceof javafx.scene.control.ButtonBase button) button.fire();
            else FrameBench.click(hit);
        });
        return true;
    }

    /** How far down the panel's own scroller stands (px from its top: vvalue of the run it can travel), and the run; null where the page is not in the panel. */
    public double[] panelScroll() throws Exception {
        return frame.read(() -> {
            ScrollPane sc = frame.ui.peopleScreen.scroller();
            if (sc == null || sc.getContent() == null || frame.ui.peopleScreen.scroller() == frame.ui.menuScroller) return null;
            double run = Math.max(0, sc.getContent().getBoundsInLocal().getHeight() - sc.getViewportBounds().getHeight());
            return new double[] {sc.getVvalue() * run, run};
        });
    }

    /**
     * The topmost words wholly in the panel scroller's window that its page says once (HHS1): what the eye holds while the list stays where it
     * was (KAN1's law, Kept); null where the page is not in the panel or no such words are in view.
     */
    public String wordInView() throws Exception {
        return frame.read(() -> {
            ScrollPane sc = frame.ui.peopleScreen.scroller();
            if (sc == null || sc.getContent() == null || sc == frame.ui.menuScroller) return null;
            javafx.geometry.Bounds window = sc.localToScene(sc.getBoundsInLocal());
            java.util.Map<String, Integer> times = new java.util.HashMap<>();
            List<Labeled> inView = new ArrayList<>();
            FrameBench.walk(sc.getContent(), n -> {
                if (!(n instanceof Labeled l) || l.getText() == null || l.getText().isBlank() || !PagePictures.shown(n)) return;
                times.merge(l.getText(), 1, Integer::sum);
                javafx.geometry.Bounds at = l.localToScene(l.getBoundsInLocal());
                if (at.getMinY() >= window.getMinY() && at.getMaxY() <= window.getMaxY()) inView.add(l);
            });
            Labeled top = null;
            for (Labeled l : inView) {
                if (times.get(l.getText()) != 1) continue;
                if (top == null || l.localToScene(l.getBoundsInLocal()).getMinY() < top.localToScene(top.getBoundsInLocal()).getMinY()) top = l;
            }
            return top == null ? null : top.getText();
        });
    }

    /** Where the panel's words `text` stand on screen now (their top, scene px), or NaN where the panel shows no such words. */
    public double wordY(String text) throws Exception {
        return frame.read(() -> {
            ScrollPane sc = frame.ui.peopleScreen.scroller();
            if (text == null || sc == null || sc.getContent() == null || sc == frame.ui.menuScroller) return Double.NaN;
            double[] y = {Double.NaN};
            FrameBench.walk(sc.getContent(), n -> {
                if (Double.isNaN(y[0]) && n instanceof Labeled l && text.equals(l.getText()) && PagePictures.shown(n)) y[0] = l.localToScene(l.getBoundsInLocal()).getMinY();
            });
            return y[0];
        });
    }

    /** The panel's scroller set to `pixel` from its top, and laid out. */
    public void scrollPanel(double pixel) throws Exception {
        frame.act(() -> {
            ScrollPane sc = frame.ui.peopleScreen.scroller();
            double run = Math.max(1, sc.getContent().getBoundsInLocal().getHeight() - sc.getViewportBounds().getHeight());
            sc.setVvalue(Math.min(1, pixel / run));
            sc.layout();
        });
    }

    /** The key of the most common household, as the default books are drawn for. */
    public String commonCell() throws Exception {
        return frame.read(() -> frame.ui.peopleScreen.commonCell(g.getHouseholds(), g.getHouseholdBalance(), g.getFamilies()));
    }

    /** The first working household's cell with households in it at a given stage-less key, in the grid's order: its key. */
    public List<String> familyCells() throws Exception {
        return frame.read(() -> {
            List<String> out = new ArrayList<>();
            for (ham.citybuildersim.AdultStage stage : ham.citybuildersim.AdultStage.values())
            for (ham.citybuildersim.FamilyStructure shape : ham.citybuildersim.FamilyStructure.values()) {
                if (shape.isRetired()) continue;
                for (int t = 0; t < ham.citybuildersim.HouseholdAccounts.RETIRED; t++) {
                    if (g.getHouseholds().statementFor(g.getFamilies(), shape, ham.citybuildersim.PayTier.values()[t], stage).households() >= .5)
                        out.add(t + ":" + shape.name() + stage.keySuffix());
                }
            }
            return out;
        });
    }

    /** Keys of cells with no household in them: a family's cell nobody is in, a row below the rule nobody is in (or that is none), and no cell at all. */
    public List<String> emptyCells() throws Exception {
        List<String> standing = familyCells();
        return frame.read(() -> {
            List<String> out = new ArrayList<>();
            for (ham.citybuildersim.FamilyStructure shape : ham.citybuildersim.FamilyStructure.values()) {
                if (shape.isRetired() || !out.isEmpty()) continue;
                for (int t = 0; t < ham.citybuildersim.HouseholdAccounts.RETIRED && out.isEmpty(); t++) {
                    String key = t + ":" + shape.name();
                    if (standing.stream().noneMatch(k -> k.equals(key) || k.startsWith(key + ":"))) out.add(key);
                }
            }
            for (ham.citybuildersim.Household c : g.getHouseholdBalance().cells()) if (out.size() < 2 && c.key().contains(":") && c.households() < .5) out.add("OUT:" + c.key());
            out.add("OUT:NOBODY");
            out.add("9:NOBODY");
            return out;
        });
    }

    /** The page on show drawn again, as a month's redraw does. */
    public void redraw() throws Exception { frame.act(() -> frame.ui.redraw()); }

    /** What the wide page says where no cell is open and no books are shown. */
    public static String quietBooks() { return PeopleScreen.QUIET_BOOKS; }

    /** The rows below the rule as the model has them, retired first: {label, "N of them", the month as a row says it, key, section}. */
    public List<String[]> others() throws Exception {
        return frame.read(() -> {
            PeopleScreen ps = frame.ui.peopleScreen;
            List<String[]> out = new ArrayList<>();
            for (PeopleScreen.Other o : ps.others(g.getHouseholds(), g.getHouseholdBalance(), g.getFamilies())) {
                double shown = o.perHousehold() * (ps.householdPerFamily ? 1 : Math.max(1, o.own().households()));
                out.add(new String[] {o.label(), Money.shortNumber(o.own().households()) + " of them", Money.tightMoney(shown), "OUT:" + o.own().key(), o.section()});
            }
            return out;
        });
    }

    /** The tiers the grid heads with a column, by name, and the one line that names those it leaves out (null when none). */
    public List<String> tierHeads() throws Exception {
        return frame.read(() -> {
            List<String> out = new ArrayList<>();
            for (int t : frame.ui.peopleScreen.earningTiers(g.getHouseholds(), g.getFamilies())) out.add(g.getHouseholds().getRowLabel(t));
            return out;
        });
    }

    public String noEarners() throws Exception {
        return frame.read(() -> frame.ui.peopleScreen.noEarnersWords(g.getHouseholds(), frame.ui.peopleScreen.earningTiers(g.getHouseholds(), g.getFamilies())));
    }

    /** Every tier's name, those with a column or not. */
    public List<String> everyTier() throws Exception {
        return frame.read(() -> {
            List<String> out = new ArrayList<>();
            for (int t = 0; t < ham.citybuildersim.HouseholdAccounts.RETIRED; t++) out.add(g.getHouseholds().getRowLabel(t));
            return out;
        });
    }

    /** What the books of a cell must say, as the model has it: the lines' names and figures. */
    public List<String> statementWords(String key) throws Exception {
        return frame.read(() -> {
            PeopleScreen ps = frame.ui.peopleScreen;
            ham.citybuildersim.HouseholdAccounts hh = g.getHouseholds();
            List<String> out = new ArrayList<>();
            if (key.startsWith("OUT:")) {
                for (ham.citybuildersim.Household c : g.getHouseholdBalance().cells()) {
                    if (!c.key().equals(key.substring(4))) continue;
                    out.add(c.label());
                    out.addAll(List.of("Money to spend", PeopleScreen.bookMoney(Money.toDollars(c.disposable())), "Left for the shopping",
                            PeopleScreen.bookMoney(Money.toDollars(c.afterFixed()))));
                }
                return out;
            }
            String[] parts = key.split(":");
            ham.citybuildersim.AdultStage stage = parts.length == 3 ? ham.citybuildersim.AdultStage.valueOf(parts[2]) : ham.citybuildersim.AdultStage.ESTABLISHED;
            ham.citybuildersim.HouseholdAccounts.Statement s = hh.statementFor(g.getFamilies(), ham.citybuildersim.FamilyStructure.valueOf(parts[1]),
                    ham.citybuildersim.PayTier.values()[Integer.parseInt(parts[0])], stage);
            out.addAll(List.of("Income", "Take-home", PeopleScreen.bookMoney(Money.toDollars(s.income() - s.tax())), "Rent", ps.costMoney(Money.toDollars(s.rent())),
                    s.left() < 0 ? "Short by" : "Left over", PeopleScreen.bookMoney(Money.toDollars(s.left()))));
            return out;
        });
    }

    /** The smallest type (px) of the shown labels standing between the first words that hold `from` and the first that hold `to` (down the sheet), or -1. */
    public double leastTypeBetween(String from, String to) throws Exception {
        double top = downPage(from), bottom = downPage(to);
        if (top < 0) return -1;
        return frame.read(() -> {
            double[] least = {-1};
            Node sheet = frame.ui.frame.sheet;
            double base = sheet.localToScene(sheet.getLayoutBounds()).getMinY();
            FrameBench.walk(frame.ui.rootMenu, n -> {
                if (!PagePictures.shown(n) || !(n instanceof Labeled l) || l.getText() == null || l.getText().isEmpty()) return;
                double y = n.localToScene(n.getLayoutBounds()).getMinY() - base;
                if (y < top || (bottom >= 0 && y >= bottom)) return;
                double size = l.getFont().getSize();
                if (least[0] < 0 || size < least[0]) least[0] = size;
            });
            return least[0];
        });
    }

    /** What stands over the default books. */
    public static String commonHousehold() { return PeopleScreen.COMMON_HOUSEHOLD; }

    /** Whether a label that reads exactly this is on the page on show and clickable (it has a mouse handler or a parent that has). */
    public boolean clickable(String exact) throws Exception {
        return frame.read(() -> {
            boolean[] ok = {false};
            FrameBench.walk(frame.ui.rootMenu, n -> {
                if (ok[0] || !PagePictures.shown(n) || !(n instanceof Labeled l) || !exact.equals(l.getText())) return;
                for (Node at = n; at != null; at = at.getParent()) if (at.getOnMouseClicked() != null) { ok[0] = true; return; }
            });
            return ok[0];
        });
    }

    /** The "Household money" page's two tabs / chips in the order they stand: the shown labels reading exactly "People" and "Household money" and their y. */
    public List<Double> chipsAcross(String exact) throws Exception {
        return frame.read(() -> {
            List<Double> out = new ArrayList<>();
            FrameBench.walk(frame.ui.rootMenu, n -> {
                if (PagePictures.shown(n) && n instanceof Labeled l && exact.equals(l.getText())) out.add(n.localToScene(n.getLayoutBounds()).getMinX());
            });
            return out;
        });
    }

    /** Whether the page counts one household of a kind (true) or all of them. */
    public boolean perFamily() throws Exception { return frame.read(() -> frame.ui.peopleScreen.householdPerFamily); }

    /** The fold "who they are" opened or shut, as a click on its toggle would. */
    public void foldWho(boolean open) throws Exception {
        frame.act(() -> {
            PeopleScreen ps = frame.ui.peopleScreen;
            if (open) ps.detailsOpen.add("who");
            else ps.detailsOpen.remove("who");
            ps.showHouseholdMenu();
        });
    }

    /* =====================================================================
       HOUSEHOLD MONEY, THE LOWER HALF (batch UX9, slice C2b)
       ===================================================================== */

    /** The chip (a button of a chip strip) that says this, pressed: a chip is a Button with an action, not a node with a click. */
    public void chip(String says) throws Exception {
        frame.act(() -> {
            javafx.scene.control.Button[] at = {null};
            walkPage(frame.ui.frame.sheet, n -> {
                if (at[0] == null && n instanceof javafx.scene.control.Button b && says.equals(b.getText()) && PagePictures.shown(n)) at[0] = b;
            });
            if (at[0] == null) throw new IllegalArgumentException("no chip " + says);
            at[0].fire();
        });
    }

    /** The page's row that says this, clicked: the first words that say it with a click of their own on them or above (the open household's books say its name too, with none). */
    public void pressRow(String says) throws Exception {
        frame.act(() -> {
            Node[] at = {null};
            walkPage(frame.ui.frame.sheet, n -> {
                if (at[0] != null || !(n instanceof Labeled l) || !says.equals(l.getText()) || !PagePictures.shown(n)) return;
                Node c = n;
                while (c != null && c.getOnMouseClicked() == null) c = c.getParent();
                if (c != null) at[0] = c;
            });
            if (at[0] == null) throw new IllegalArgumentException("no row " + says);
            FrameBench.click(at[0]);
        });
    }

    /** The wide grid's own words (the households' kinds down the side, the tiers across): the labels under the pane the books stand beside, left out of the books and the rest of the page. */
    public List<String> gridWords() throws Exception {
        return frame.read(() -> {
            List<String> out = new ArrayList<>();
            gridLabels(l -> out.add(l.getText()));
            return out;
        });
    }

    /** The smallest type (px) of the wide grid's own labels, or -1 when it is not on the page. */
    public double gridType() throws Exception {
        return frame.read(() -> {
            double[] least = {-1};
            gridLabels(l -> { if (least[0] < 0 || l.getFont().getSize() < least[0]) least[0] = l.getFont().getSize(); });
            return least[0];
        });
    }

    private void gridLabels(java.util.function.Consumer<Labeled> each) {
        FrameBench.walk(frame.ui.rootMenu, n -> {
            if (n instanceof PeopleScreen.Books books && PagePictures.shown(n) && !books.getChildren().isEmpty()) {
                FrameBench.walk(books.getChildren().get(0), k -> {
                    if (k instanceof Labeled l && l.getText() != null && !l.getText().isEmpty() && PagePictures.shown(k)) each.accept(l);
                });
            }
        });
    }

    /** A fold of Household money opened or shut by its name ("statement", "debt", "who"), as a click on its toggle would; the page is drawn again. */
    public void fold(String name, boolean open) throws Exception {
        frame.act(() -> {
            PeopleScreen ps = frame.ui.peopleScreen;
            if (open) ps.detailsOpen.add(name);
            else ps.detailsOpen.remove(name);
            ps.showHouseholdMenu();
        });
    }

    /** One kind of household in WHO GOES SHORT: its name, the words for what it got, its voucher words and its share. */
    public record ShortFact(String name, String gotWords, String chip, double got) { }

    /** WHO GOES SHORT's rows as the screen works them out (PeopleScreen.shortRows()). */
    public List<ShortFact> shortRows() throws Exception {
        return frame.read(() -> {
            List<ShortFact> out = new ArrayList<>();
            for (PeopleScreen.ShortRow r : frame.ui.peopleScreen.shortRows()) out.add(new ShortFact(r.name(), r.gotWords(), r.chip(), r.got()));
            return out;
        });
    }

    /** The words that say every kind got the same share (the rows are a line each). */
    public static String sameShare() { return "Equal shares"; }

    /** One line of the city's month as the statement has it: its words, its short name, its dollars, whether it is a total or nothing. */
    public record MonthFact(String label, String shortName, double dollars, boolean total, boolean nothing) { }

    /** The city's month's lines as the screen works them out (PeopleScreen.monthLines()). */
    public List<MonthFact> monthLines() throws Exception {
        return frame.read(() -> {
            List<MonthFact> out = new ArrayList<>();
            for (PeopleScreen.MonthLine l : frame.ui.peopleScreen.monthLines(g.getHouseholds())) out.add(new MonthFact(l.label(), l.shortName(), l.dollars(), l.total(), l.nothing()));
            return out;
        });
    }

    /** The estates and investment taxes lines as the screen has them: {the line's words, its name in the line of nothing, dollars}. */
    public List<Object[]> lifeMoney() throws Exception {
        return frame.read(() -> {
            List<Object[]> out = new ArrayList<>();
            for (PeopleScreen.MoneyLine l : frame.ui.peopleScreen.lifeMoney()) out.add(new Object[] {l.label(), PeopleScreen.lower(l.label()), l.amount()});
            return out;
        });
    }

    /** The steps of the waterfall drawn on the page on show ({name, dollars, "total" or ""}), empty when none is drawn. */
    public List<String[]> chartSteps() throws Exception {
        return frame.read(() -> {
            List<String[]> out = new ArrayList<>();
            FrameBench.walk(frame.ui.rootMenu, n -> {
                if (n instanceof Pieces.Waterfall w && PagePictures.shown(n) && out.isEmpty()) {
                    for (Pieces.Step s : w.steps()) out.add(new String[] {s.name(), String.valueOf(s.amount()), s.total() ? "total" : ""});
                }
            });
            return out;
        });
    }

    /** How many steps the model's month has, whole (PeopleScreen.cityMonth()). */
    public int monthSteps() throws Exception { return frame.read(() -> frame.ui.peopleScreen.cityMonth().size()); }

    /** The names of the model's month's steps with nothing in them, as the chart's line names them. */
    public List<String> nothingSteps() throws Exception {
        return frame.read(() -> new ArrayList<>(frame.ui.peopleScreen.chartMonth().nothing()));
    }

    /** The words of the lower half's two lines that stand for a chart and a table. */
    public static String monthWide() { return PeopleScreen.MONTH_WIDE; }
    public static String debtWide() { return PeopleScreen.DEBT_WIDE; }

    /** The shown words standing between the first words that hold `from` and the first that hold `to` (down the sheet); empty when `from` is not on the page. */
    public List<String> wordsBetween(String from, String to) throws Exception {
        double top = downPage(from), bottom = downPage(to);
        if (top < 0) return List.of();
        return frame.read(() -> {
            List<String> out = new ArrayList<>();
            Node sheet = frame.ui.frame.sheet;
            double base = sheet.localToScene(sheet.getLayoutBounds()).getMinY();
            FrameBench.walk(frame.ui.rootMenu, n -> {
                if (!PagePictures.shown(n) || !(n instanceof Labeled l) || l.getText() == null || l.getText().isEmpty()) return;
                double y = n.localToScene(n.getLayoutBounds()).getMinY() - base;
                if (y >= top - .5 && (bottom < 0 || y < bottom)) out.add(l.getText());
            });
            return out;
        });
    }

    /** The figure and the line under a figure that says this label, in the panel's strip or in Wide's card: {value, note} (note empty for none); null when no such figure is shown. */
    public String[] cellOf(String label) throws Exception {
        return frame.read(() -> {
            Node[] at = {null};
            FrameBench.walk(frame.ui.rootMenu, n -> { if (at[0] == null && PagePictures.shown(n) && n instanceof Labeled l && label.equals(l.getText())) at[0] = n; });
            Node n = at[0];
            while (n != null && !(n.getParent() instanceof javafx.scene.layout.VBox v && !v.getChildren().isEmpty() && v.getChildren().get(0) == n)) n = n.getParent();
            if (n == null) return null;
            List<Node> kids = ((javafx.scene.layout.VBox) n.getParent()).getChildren();
            return new String[] {kids.size() > 1 ? firstWords(kids.get(1)) : "", kids.size() > 2 ? firstWords(kids.get(2)) : ""};
        });
    }

    private static String firstWords(Node n) {
        String[] found = {""};
        FrameBench.walk(n, k -> { if (found[0].isEmpty() && k instanceof Labeled l && l.getText() != null) found[0] = l.getText(); });
        return found[0];
    }

    /** WHAT THEY HAVE PUT BY's four figures as the screen works them out: {label, figure, line}. */
    public List<String[]> putBy() throws Exception {
        return frame.read(() -> {
            List<String[]> out = new ArrayList<>();
            for (PeopleScreen.PutBy p : frame.ui.peopleScreen.putBy(g.getHouseholdBalance())) out.add(new String[] {p.label(), p.value(), p.note()});
            return out;
        });
    }

    /** The words of the chips under the put-by figures as the screen makes them (new nodes outside a draw), in order. */
    public List<String> putByChips() throws Exception {
        return frame.read(() -> {
            List<String> out = new ArrayList<>();
            for (Node n : frame.ui.peopleScreen.putByChips(g.getHouseholdBalance(), g.getFamilies(), true)) {
                FrameBench.walk(n, k -> { if (k instanceof Labeled l && l.getText() != null && !l.getText().isEmpty()) out.add(l.getText()); });
            }
            return out;
        });
    }

    /** The debt survey's filters as they stand: tier, stage, "adult" or "household", "annual" or "month". */
    public List<String> debtState() throws Exception {
        return frame.read(() -> {
            HouseholdDebtPanel d = frame.ui.peopleScreen.debtPanel;
            return List.of(d.tier, d.stage, d.adult ? "adult" : "household", d.annual ? "annual" : "month");
        });
    }

    /**
     * The three debt figures of the survey as the model has them under the filters now: holding a card balance, the debt service ratio and late card balances, as
     * the page writes a share. The survey the screen reads is its own (HouseholdDebtPanel.snapshot()); with the current month on show the model is read here
     * again through DebtStatistics, so a filter that did not reach the figures is caught by it.
     */
    public String[] debtFigures() throws Exception {
        return frame.read(() -> {
            HouseholdDebtPanel d = frame.ui.peopleScreen.debtPanel;
            ham.citybuildersim.DebtStatistics.Snapshot s = d.snapshot(g);
            if (!d.annual) {
                ham.citybuildersim.PayTier pay = null;
                for (ham.citybuildersim.PayTier t : ham.citybuildersim.PayTier.values()) if (t.getLabel().equals(d.tier)) pay = t;
                ham.citybuildersim.DebtStatistics.Stage age = null;
                for (ham.citybuildersim.DebtStatistics.Stage a : ham.citybuildersim.DebtStatistics.Stage.values()) if (HouseholdDebtPanel.stageName(a).equals(d.stage)) age = a;
                ham.citybuildersim.DebtStatistics.Snapshot own = d.tier.equals("Untiered") ? ham.citybuildersim.DebtStatistics.untiered(g.getHouseholdBalance(), age)
                        : ham.citybuildersim.DebtStatistics.of(g.getHouseholdBalance(), pay, age);
                if (Double.compare(own.debtServiceRatio(), s.debtServiceRatio()) != 0) return new String[] {"the screen's survey is not the model's"};
            }
            ham.citybuildersim.DebtStatistics.Measure card = (d.adult ? s.perAdult() : s.perHousehold()).get(ham.citybuildersim.DebtStatistics.Kind.CARD);
            return new String[] {share(card.shareHolding()), share(s.debtServiceRatio()), share(card.delinquency())};
        });
    }

    private static String share(double v) { return String.format(java.util.Locale.ROOT, "%.2f%%", 100 * v); }

    /** Whether a yearly survey stands on file (the "Latest yearly survey" chip then shows it, and otherwise the month). */
    public boolean hasSurvey() throws Exception { return frame.read(() -> !g.getHistorySave().getDebtSurveys().isEmpty()); }

    /* =====================================================================
       THE LAND OFFICE (slice D1)
       ===================================================================== */

    /** A size in km² as the office writes the city's: "107.8 km²" (LandScreen.km2Figure()). */
    public static String km2(double km2) { return LandScreen.km2Figure(km2) + " km²"; }

    /** An offer's price as the office writes it in the money the toggle pays in: today's local price converting, its dollar price from the vault. */
    public String priceWords(ham.citybuildersim.LandParcel p) {
        return g.isLandPaidFromVault() ? Money.usdPrice(p.getPriceUsd()) : Money.unitPrice(p.localPrice(g.getForeignAccounts().getRate()));
    }

    /** The money a short offer is short of, in the money the toggle pays in, as the funding page words it: the model's gap. */
    public String gapWords(ham.citybuildersim.LandParcel p) {
        java.util.List<Integer> one = java.util.List.of(p.getId());
        return g.isLandPaidFromVault() ? Money.usd(g.landVaultGapUsd(one)) : Money.money(g.landCashGap(one));
    }

    /** The best N as the model says it (D2): its count, how many are listed, the total in the toggle's money, the other money and the button's words. */
    public String[] best() throws Exception {
        return frame.read(() -> {
            LandScreen.Next n = frame.ui.landScreen.next();
            return new String[] { String.valueOf(n.n()), String.valueOf(n.listed()), n.total(), n.other(), n.button().main() };
        });
    }

    /** The figures the worth cards say, from the model (D2): the margin's chip and its two bars, the ground's share of a House and a Bakery, and the ore card's lines while the city owns any ore or oil. */
    public List<String> worthWords() throws Exception {
        return frame.read(() -> {
            LandScreen s = frame.ui.landScreen;
            List<String> out = new ArrayList<>();
            LandScreen.Margin m = s.margin();
            out.addAll(List.of(m.chip(), m.world().figure(), m.investors().figure(), m.lastMonth()));
            for (LandScreen.OnTop t : s.onTop()) out.addAll(List.of(t.share(), t.words()));
            if (!s.oreEmpty()) {
                LandScreen.Ore o = s.ore();
                out.addAll(List.of(o.deposits(), o.tonnes(), o.mines(), o.oil()));
            }
            return out;
        });
    }

    /** The strip's figures the figures row does not hold, label and value each (LandScreen.strip(): who waits, what the world asks, what investors pay). */
    public List<String> stripWords() throws Exception {
        return frame.read(() -> {
            List<String> out = new ArrayList<>();
            LandScreen.Cell[] cells = frame.ui.landScreen.strip();
            for (int i = 1; i < cells.length; i++) out.addAll(List.of(cells[i].label(), cells[i].value()));
            return out;
        });
    }

    /** The ground's words for the best N now, as groundFigures() has them: the free now and its room, and what the best N leaves and its room (the last two empty with none listed). */
    public String[] groundWords() throws Exception { return frame.read(() -> frame.ui.landScreen.groundFigures(frame.ui.landScreen.next())); }

    /** The size of the first visible button of the sheet that says this, width and height, or null. */
    public double[] buttonSize(String says) throws Exception {
        return frame.read(() -> {
            double[][] at = {null};
            FrameBench.walk(frame.ui.frame.sheet, n -> {
                if (at[0] == null && n instanceof javafx.scene.control.Button b && says.equals(b.getText()) && PagePictures.shown(n)) {
                    at[0] = new double[] { b.getLayoutBounds().getWidth(), b.getLayoutBounds().getHeight() };
                }
            });
            return at[0];
        });
    }

    /** Whether the Ore card has nothing to say (no ore, no oil owned): the panel gives it one line. */
    public boolean oreEmpty() throws Exception { return frame.read(() -> frame.ui.landScreen.oreEmpty()); }

    /** The Land office's Zoning tab opened by the screen's own door (openZoning(page): null the ground, "zone:Agriculture" a zone's page), as the build screen's zoned line opens it. */
    public void landZoning(String page) throws Exception {
        frame.act(() -> frame.ui.landScreen.openZoning(page));
    }

    /** The funding page for the best `n` opened (the office itself where the city can pay them); the plots' ids. */
    public List<Integer> funding(int n) throws Exception {
        List<Integer> ids = frame.read(() -> frame.ui.game.nextLandParcels(n));
        frame.act(() -> { frame.ui.frame.showGround(); frame.ui.landScreen.showLandFunding(ids); });
        return ids;
    }

    /** What the funding page says for these plots, from the model: the gap in money and the loans' names. */
    public List<String> fundingFacts(List<Integer> ids) throws Exception {
        return frame.read(() -> {
            List<String> out = new ArrayList<>();
            out.add(frame.ui.landScreen.funding(ids).gapMoney());
            for (LandScreen.Offer o : frame.ui.landScreen.offers(ids)) out.add(o.name());
            return out;
        });
    }

    /** The side chips' words, by side, and the sectors that wait for ground by name: what the office says of them. */
    public List<String> sideLabels() throws Exception {
        return frame.read(() -> {
            List<String> out = new ArrayList<>();
            for (LandScreen.SideChip c : frame.ui.landScreen.sideChips()) out.add(c.label());
            return out;
        });
    }

    public List<String> waiting() throws Exception { return frame.read(() -> frame.ui.landScreen.waitingNames()); }

    /** The side and the place the office has picked (-1 for none). */
    public int[] picked() throws Exception { return frame.read(() -> new int[] { frame.ui.landScreen.side, frame.ui.landScreen.place }); }

    /** The words the Pick on the map button, the map door, says. */
    public static String mapDoor() { return LandScreen.PICK_ON_MAP; }

    /** The pointer put on the row that says this: its own hand on entering (an offer's lights it on the map). */
    public void enterRow(String says) throws Exception {
        frame.act(() -> {
            Node[] at = {null};
            FrameBench.walk(frame.ui.frame.sheet, n -> {
                if (at[0] != null || !(n instanceof Labeled l) || !says.equals(l.getText()) || !PagePictures.shown(n)) return;
                Node c = n;
                while (c != null && c.getOnMouseEntered() == null) c = c.getParent();
                if (c != null) at[0] = c;
            });
            if (at[0] == null) throw new IllegalArgumentException("no row " + says);
            at[0].getOnMouseEntered().handle(FrameBench.mouse(at[0], javafx.scene.input.MouseEvent.MOUSE_ENTERED, false));
        });
    }

    /** The offer the map draws lit for a row, {side, place}; -1 and -1 with none. */
    public int[] litOffer() throws Exception { return frame.read(() -> frame.ui.landScreen.mapView().litOffer()); }

    /** The words of the one pill when the money is short. */
    public static String fundIt() { return LandScreen.FUND_IT; }

    /** A buy that fell short, said by the door the "Not bought" page had (UX21 S7b: it shows the office, with the red line, on the ground). */
    public void landShort(String paper, int bought, int asked) throws Exception {
        frame.act(() -> { frame.ui.frame.showGround(); frame.ui.landScreen.showFellShort(paper, bought, asked); });
    }

    /** What the office still says of a short buy, and whether it says a funding is unfolded: {a short buy, a funding}. */
    public boolean[] landSays() throws Exception {
        return frame.read(() -> new boolean[] { frame.ui.landScreen.fellShort != null, frame.ui.landScreen.fundingIds != null });
    }

    /** The office let go of the short buy and the funding it was saying (the next buy or the month's turn does it), and drawn again. */
    public void landSettled() throws Exception {
        frame.act(() -> {
            frame.ui.landScreen.fellShort = null;
            frame.ui.landScreen.fundingIds = null;
            frame.ui.landScreen.showLandMenu();
        });
    }

    /**
     * A click on the free ground of an offer, on the map beside the panel (MapView.clickOnPlot()): of the plots in its box the first whose
     * owner is that offer (LandMap.pick()). True when the map took it as the pick of that offer.
     */
    public boolean clickOffer(int side, int place) throws Exception {
        boolean[] took = {false};
        frame.act(() -> {
            ham.citybuildersim.LandMarket market = g.getLandManager().getMarket();
            ham.citybuildersim.LandParcel p = market.offerIn(side, place);
            if (p == null) return;
            long stepX = Math.max(1, (p.getX1() - p.getX0()) / 12), stepY = Math.max(1, (p.getY1() - p.getY0()) / 12);
            for (long y = p.getY0(); y < p.getY1() && !took[0]; y += stepY) {
                for (long x = p.getX0(); x < p.getX1() && !took[0]; x += stepX) {
                    ham.citybuildersim.LandMap.Pick hit = ham.citybuildersim.LandMap.pick(g.getCityLand(), market, x, y);
                    if (hit.owner() == ham.citybuildersim.LandMap.OFFER && hit.offer() != null && hit.offer().getId() == p.getId()) {
                        took[0] = frame.ui.landScreen.mapView().clickOnPlot(x, y);
                    }
                }
            }
        });
        return took[0];
    }

    /** (LND1-B) The Land office's "Pick it for me" choices: { "+area", "price" } each, in the active pay toggle's money. */
    public List<String[]> quickPickLabels() throws Exception {
        return frame.read(() -> {
            List<LandQuickPicks.Pick> picks = frame.ui.landScreen.mapView().quickPicks();
            List<String[]> out = new ArrayList<>();
            if (picks == null) return out;
            for (LandQuickPicks.Pick p : picks) {
                out.add(new String[] { "+" + ham.citybuildersim.LandManager.areaWords(p.drySqFt()), frame.ui.landScreen.inToggle(p.usd()) });
            }
            return out;
        });
    }

    /** (LND1-B) Whether the main map currently has an active land pick. */
    public boolean hasPick() throws Exception { return frame.read(() -> frame.ui.landScreen.mapView().hasPick()); }

    /** (LND1-B) The parcel ids of the active land pick (empty while none or pricing). */
    public List<Integer> pickIds() throws Exception { return frame.read(() -> frame.ui.landScreen.mapView().pickIds()); }

    /** (LND1-B) The coordinates of one free pickable plot bordering the city (first dry listed offer's free cell), or null. */
    public long[] pickablePlot() throws Exception {
        return frame.read(() -> {
            ham.citybuildersim.LandMarket market = g.getLandManager().getMarket();
            for (ham.citybuildersim.LandParcel p : market.getListing()) {
                if (p.isMostlySea()) continue;
                List<double[]> cells = ham.citybuildersim.LandMap.freeCells(g.getCityLand(), p);
                if (!cells.isEmpty()) {
                    double[] c = cells.get(0);
                    return new long[] { (long) Math.floor((c[0] + c[2]) / 2), (long) Math.floor((c[1] + c[3]) / 2) };
                }
            }
            return null;
        });
    }

    /** (LND1-B) Clicks a plot on the main map beside the panel (MapView.clickOnPlot()). */
    public boolean clickMapPlot(long x, long y) throws Exception {
        boolean[] took = {false};
        frame.act(() -> took[0] = frame.ui.landScreen.mapView().clickOnPlot(x, y));
        return took[0];
    }

    /** (LND1-B) Whether "Prices and every number" is currently unfolded. */
    public boolean landNumbersOpen() throws Exception { return frame.read(() -> frame.ui.landScreen.detailsOpen); }

    /** (LND1-B) Exact formatted shortfall for a list of picked parcel ids in the active pay mode. */
    public String gapWords(List<Integer> ids) throws Exception {
        return frame.read(() -> {
            if (g.isLandPaidFromVault()) {
                return Money.usd(g.getMoneyReform().shownUsd(g.landVaultGapUsd(ids)));
            }
            return ham.citybuildersim.Formats.INSTANCE.reported(g.landCashGap(ids));
        });
    }

    /** (LND1-B) Exact formatted price for a list of picked parcel ids in the active pay mode. */
    public String pickPriceWords(List<Integer> ids) throws Exception {
        return frame.read(() -> frame.ui.landScreen.inToggle(g.landPriceUsd(ids)));
    }

    /** (LND1-B) Exact formatted remaining balance after buying `ids` in the active pay mode. */
    public String pickAfterWords(List<Integer> ids) throws Exception {
        return frame.read(() -> {
            ham.citybuildersim.LandMap.Card c = ham.citybuildersim.LandMap.card(g, ids);
            return c.vault() ? Money.usd(g.getMoneyReform().shownUsd(c.after())) : ham.citybuildersim.Formats.INSTANCE.reported(c.after());
        });
    }

    /** (LND1-B) Exact formatted Vault USD balance as drawn in the VAULT figure tile. */
    public String vaultUsdWords() throws Exception {
        return frame.read(() -> Money.usd(g.getMoneyReform().shownUsd(g.getForeignAccounts().getReservesUsd())));
    }

    /** (LND1-B) Exact cheapest dry-land rate as drawn in THE CHEAPEST tile, or "none". */
    public String cheapestRateWords() throws Exception {
        return frame.read(() -> {
            ham.citybuildersim.LandParcel c = frame.ui.landScreen.cheapestDry();
            return c == null ? "none" : frame.ui.landScreen.perDryKm2(c);
        });
    }

    /** (LND1-B) Exact value text in the Your pick HBox row whose left label equals {@code label} (e.g. "Short by", "Cash after", "Vault after"). */
    public String landRowValue(String label) throws Exception {
        return frame.read(() -> {
            String[] found = { null };
            FrameBench.walk(frame.ui.rootMenu, n -> {
                if (found[0] != null || !PagePictures.shown(n)) return;
                if (n instanceof javafx.scene.layout.HBox row && row.getChildren().size() == 3
                        && row.getChildren().get(0) instanceof javafx.scene.control.Labeled l
                        && label.equals(l.getText())
                        && row.getChildren().get(2) instanceof javafx.scene.control.Labeled v) {
                    found[0] = v.getText();
                }
            });
            return found[0];
        });
    }

    /** (LND1-B) Rendered quick-pick card texts ("+area") currently shown in the Land office panel. */
    public List<String> quickPickCardTexts() throws Exception {
        return frame.read(() -> {
            List<String> out = new ArrayList<>();
            FrameBench.walk(frame.ui.rootMenu, n -> {
                if (PagePictures.shown(n) && n instanceof javafx.scene.layout.VBox box && box.getOnMouseClicked() != null
                        && !box.getChildren().isEmpty() && box.getChildren().get(0) instanceof javafx.scene.control.Labeled l
                        && l.getText() != null && l.getText().startsWith("+")) {
                    out.add(l.getText());
                }
            });
            return out;
        });
    }

    /** (LND1-B) All non-empty subtitle lines on shown ActionButtons in the Land office panel (Few words: must be empty). */
    public List<String> landButtonSubs() throws Exception {
        return frame.read(() -> {
            List<String> out = new ArrayList<>();
            FrameBench.walk(frame.ui.rootMenu, n -> {
                if (PagePictures.shown(n) && n instanceof Pieces.ActionButton ab && ab.press() != null) {
                    String sub = ab.press().sub();
                    if (sub != null && !sub.isEmpty()) out.add(ab.press().main() + " :: " + sub);
                }
            });
            return out;
        });
    }

    /** (LND1-B) Tooltip text on the active Your pick Buy button, or null. */
    public String landBuyTooltip() throws Exception {
        return frame.read(() -> {
            String[] out = { null };
            FrameBench.walk(frame.ui.rootMenu, n -> {
                if (out[0] == null && PagePictures.shown(n) && n instanceof Pieces.ActionButton ab && ab.press() != null
                        && ab.press().main() != null && ab.press().main().startsWith("Buy for ")) {
                    javafx.scene.control.Tooltip tip = Kept.tipOf(ab);
                    if (tip != null) out[0] = tip.getText();
                }
            });
            return out[0];
        });
    }

    /** (LND1-B) Presses the active Your pick Buy button (firing its exact onMouseClicked handler without forcing a prior redraw). */
    public boolean clickBuyButtonRaw() throws Exception {
        boolean[] clicked = { false };
        frame.act(() -> {
            Pieces.ActionButton[] target = { null };
            FrameBench.walk(frame.ui.rootMenu, n -> {
                if (target[0] == null && PagePictures.shown(n) && n instanceof Pieces.ActionButton ab && !ab.isDisabled()
                        && ab.press() != null && ab.press().main() != null && ab.press().main().startsWith("Buy for ")) {
                    target[0] = ab;
                }
            });
            if (target[0] != null) {
                for (javafx.event.EventType<javafx.scene.input.MouseEvent> t : List.of(
                        javafx.scene.input.MouseEvent.MOUSE_PRESSED,
                        javafx.scene.input.MouseEvent.MOUSE_RELEASED,
                        javafx.scene.input.MouseEvent.MOUSE_CLICKED)) {
                    javafx.event.Event.fireEvent(target[0], FrameBench.mouse(target[0], t, t == javafx.scene.input.MouseEvent.MOUSE_PRESSED));
                }
                clicked[0] = true;
            }
        });
        return clicked[0];
    }

    /** (LND1-B) Opens the Settings game menu page (UserInterface.isGameMenu == true) from the current screen. */
    public void openGameMenuPage() throws Exception {
        frame.act(() -> frame.ui.showSettingsMenu());
    }

    /** (LND1-B) Whether any quick-pick button in the panel is currently clickable (enabled). */
    public boolean quickPicksEnabled() throws Exception {
        return frame.read(() -> {
            boolean[] enabled = { false };
            FrameBench.walk(frame.ui.rootMenu, n -> {
                if (PagePictures.shown(n) && n instanceof javafx.scene.layout.VBox box && !box.isDisabled()
                        && box.getOnMouseClicked() != null && !box.getChildren().isEmpty()
                        && box.getChildren().get(0) instanceof Labeled l && l.getText() != null && l.getText().startsWith("+")) {
                    enabled[0] = true;
                }
            });
            return enabled[0];
        });
    }

    /** A click on a plot of the city's own ground, on the map beside the panel: true when the map took it as a pick (it must not). */
    public boolean clickCity() throws Exception {
        boolean[] took = {false};
        frame.act(() -> {
            double[] c = ham.citybuildersim.LandMap.centre(g.getCityLand());
            long stepX = Math.max(1, (long) ((c[2] - c[0]) / 16)), stepY = Math.max(1, (long) ((c[3] - c[1]) / 16));
            long[] own = null;
            for (long y = (long) c[1]; y < c[3] && own == null; y += stepY) {
                for (long x = (long) c[0]; x < c[2] && own == null; x += stepX) if (g.getCityLand().ownsPlot(x, y)) own = new long[] { x, y };
            }
            if (own == null) throw new IllegalStateException("no plot of the centre's box is the city's");
            took[0] = frame.ui.landScreen.mapView().clickOnPlot(own[0], own[1]);
        });
        return took[0];
    }

    /* =====================================================================
       UX20, SLICE H-A1: People's head, alarms and groups; Household money's matrix, its books and its flow (new readers; none changes an old one)
       ===================================================================== */

    /** The SVG paths of the icons drawn in a subtree. */
    private static List<String> iconsIn(Node n) {
        List<String> out = new ArrayList<>();
        FrameBench.walk(n, k -> { if (k instanceof javafx.scene.shape.SVGPath p) out.add(p.getContent()); });
        return out;
    }

    /** The first shown label that reads exactly this (or, `start`, starts with it), or null. */
    private Labeled firstLabel(String text, boolean start) {
        Labeled[] at = {null};
        FrameBench.walk(frame.ui.rootMenu, n -> {
            if (at[0] == null && PagePictures.shown(n) && n instanceof Labeled l && l.getText() != null && (start ? l.getText().startsWith(text) : text.equals(l.getText()))) at[0] = l;
        });
        return at[0];
    }

    /** The icons of the nearest row or column that holds the first shown label reading exactly this (or starting with it): within three levels above it, empty when it has none. */
    public List<String> iconsBeside(String text, boolean start) throws Exception {
        return frame.read(() -> {
            Node n = firstLabel(text, start);
            for (int up = 0; n != null && up < 4; up++, n = n.getParent()) {
                List<String> icons = iconsIn(n);
                if (!icons.isEmpty()) return icons;
            }
            return List.<String>of();
        });
    }

    /** The tooltip of the nearest node at or above the first shown label that reads exactly this, or null. */
    public String tipNear(String exact) throws Exception {
        return frame.read(() -> {
            for (Node n = firstLabel(exact, false); n != null; n = n.getParent()) {
                javafx.scene.control.Tooltip t = Kept.tipOf(n);
                if (t != null) return t.getText();
            }
            return null;
        });
    }

    /** One of the town's alarms as People finds them (PeopleScreen.alarms()): the page draws the first three. */
    public record AlarmFacts(String kind, int level, String icon, String tone, String figure, String line, String why, String door) { }

    public List<AlarmFacts> alarms() throws Exception {
        return frame.read(() -> {
            List<AlarmFacts> out = new ArrayList<>();
            for (PeopleScreen.Alarm a : frame.ui.peopleScreen.alarms()) out.add(new AlarmFacts(a.kind(), a.level(), a.icon(), a.tone(), a.figure(), a.line(), a.why(), a.door()));
            return out;
        });
    }

    /** The first shown label that starts with these words, clicked through the nearest node above it with a click of its own (a door, "light the homes on the map"). */
    public void pressStarting(String start) throws Exception {
        frame.act(() -> {
            Node[] at = {null};
            FrameBench.walk(frame.ui.frame.sheet, n -> {
                if (at[0] == null && PagePictures.shown(n) && n instanceof Labeled l && l.getText() != null && l.getText().startsWith(start)) at[0] = l;
            });
            Node n = at[0];
            while (n != null && n.getOnMouseClicked() == null) n = n.getParent();
            if (n == null) throw new IllegalArgumentException("no door " + start);
            FrameBench.click(n);
        });
    }

    /** Where Services stands, {the screen, the system, the page}, and where Policy does. */
    public String[] servicesAt() throws Exception {
        return frame.read(() -> new String[] {frame.ui.currentScreen, frame.ui.servicesScreen.serviceArea, frame.ui.servicesScreen.servicePage});
    }

    public String[] policyAt() throws Exception {
        return frame.read(() -> new String[] {frame.ui.currentScreen, frame.ui.policyScreen.policyArea, frame.ui.policyScreen.policyPage});
    }

    /** Services' overview page, as a door names it. */
    public static String overviewPage() { return ServicesScreen.OVERVIEW; }

    /** What the map has lit (null for none), and the words of its legend. */
    public ham.citybuildersim.MapBuildings.Lit litNow() throws Exception { return frame.read(() -> frame.ui.landScreen.mapView().lit().lit()); }

    public List<String> legendWords() throws Exception {
        return frame.read(() -> {
            List<String> out = new ArrayList<>();
            if (!PagePictures.shown(frame.ui.frame.cards.legend)) return out;
            FrameBench.walk(frame.ui.frame.cards.legend, n -> { if (n instanceof Labeled l && l.getText() != null && !l.getText().isEmpty()) out.add(l.getText()); });
            return out;
        });
    }

    /** One row of the matrix grid as drawn: its line, whether it is a band's head, its name and icons, then each tier column's words, tooltip and style. */
    public record MatrixRow(int line, boolean band, String name, List<String> icons, List<String> cells, List<String> tips, List<String> styles) { }

    /** A tier's head over its column: its words, its wage line and its icons. */
    public record MatrixHead(int column, String name, String wage, List<String> icons) { }

    private GridPane matrixGrid() {
        GridPane[] found = {null};
        FrameBench.walk(frame.ui.rootMenu, n -> {
            if (!(n instanceof GridPane grid) || !PagePictures.shown(n)) return;
            FrameBench.walk(grid, k -> { if (k instanceof Labeled l && "Every household".equals(l.getText())) found[0] = grid; });
        });
        return found[0];
    }

    private static int at(Integer i) { return i == null ? 0 : i; }

    public List<MatrixRow> matrixRows() throws Exception {
        return frame.read(() -> {
            GridPane grid = matrixGrid();
            java.util.TreeMap<Integer, java.util.TreeMap<Integer, Node>> rows = new java.util.TreeMap<>();
            for (Node n : grid.getChildren()) rows.computeIfAbsent(at(GridPane.getRowIndex(n)), r -> new java.util.TreeMap<>()).put(at(GridPane.getColumnIndex(n)), n);
            List<MatrixRow> out = new ArrayList<>();
            for (var row : rows.entrySet()) {
                if (row.getKey() == 0) continue;
                Node first = row.getValue().get(0);
                if (first == null) continue;
                Labeled[] name = {null};
                FrameBench.walk(first, k -> { if (name[0] == null && k instanceof Labeled l && l.getText() != null && !l.getText().isEmpty()) name[0] = l; });
                List<String> cells = new ArrayList<>(), tips = new ArrayList<>(), styles = new ArrayList<>();
                for (var c : row.getValue().entrySet()) {
                    if (c.getKey() == 0) continue;
                    String text = c.getValue() instanceof Labeled l && l.getText() != null ? l.getText() : "";
                    javafx.scene.control.Tooltip tip = Kept.tipOf(c.getValue());
                    cells.add(text);
                    tips.add(tip == null ? "" : tip.getText());
                    styles.add(c.getValue().getStyle());
                }
                Integer span = GridPane.getColumnSpan(first);
                out.add(new MatrixRow(row.getKey(), span != null && span > 1, name[0] == null ? "" : name[0].getText(), iconsIn(first), cells, tips, styles));
            }
            return out;
        });
    }

    public List<MatrixHead> matrixHeads() throws Exception {
        return frame.read(() -> {
            List<MatrixHead> out = new ArrayList<>();
            for (Node n : matrixGrid().getChildren()) {
                if (at(GridPane.getRowIndex(n)) != 0) continue;
                List<String> words = new ArrayList<>();
                FrameBench.walk(n, k -> { if (k instanceof Labeled l && l.getText() != null && !l.getText().isEmpty()) words.add(l.getText()); });
                out.add(new MatrixHead(at(GridPane.getColumnIndex(n)), words.isEmpty() ? "" : words.get(0), words.size() > 1 ? words.get(1) : "", iconsIn(n)));
            }
            out.sort(java.util.Comparator.comparingInt(MatrixHead::column));
            return out;
        });
    }

    /** A cell of the matrix clicked as the mouse clicks it (its line, its column in the grid), or a tier's head (line 0). */
    public void pressMatrix(int line, int column) throws Exception {
        frame.act(() -> {
            for (Node n : matrixGrid().getChildren()) {
                if (at(GridPane.getRowIndex(n)) == line && at(GridPane.getColumnIndex(n)) == column) { FrameBench.click(n); return; }
            }
            throw new IllegalArgumentException("no cell " + line + "," + column);
        });
    }

    /** Whether the matrix shows its months of cover, and the words a cell says of a number of months (null for none: blank). */
    public String matrixView() throws Exception { return frame.read(() -> frame.ui.peopleScreen.matrixView); }
    public boolean coverView() throws Exception { return PeopleScreen.COVER_VIEW.equals(matrixView()); }

    public static String coverWords(double months) { return PeopleScreen.coverWords(months); }

    /** A shape's name as the matrix's rows say it: whole in Wide, short in the panel. */
    public static String matrixShapeName(ham.citybuildersim.FamilyStructure shape, boolean wide) { return wide ? shape.getLabel() : PeopleScreen.matrixShape(shape); }

    /** The start of the wash's rgba for the verdict's red, or its green: a cell's style holds it when the cell is on that side of the scale. */
    public static String washOf(boolean red) {
        javafx.scene.paint.Color c = javafx.scene.paint.Color.web(red ? Palette.BAD : Palette.GOOD);
        return String.format(java.util.Locale.ROOT, "rgba(%d,%d,%d,", Math.round(c.getRed() * 255), Math.round(c.getGreen() * 255), Math.round(c.getBlue() * 255));
    }

    /** The cost words as a statement line says a figure of dollars. */
    public String costWords(double dollars) throws Exception { return frame.read(() -> frame.ui.peopleScreen.costMoney(dollars)); }

    /** The smallest type (px) of the shown labels from the first that starts with `from` down to the first that starts with `to` (-1: none), leaving out what a Sankey drawer draws. */
    public double leastTypeOutsideFlow(String from, String to) throws Exception {
        double top = downPage(from), bottom = downPage(to);
        if (top < 0) return -1;
        return frame.read(() -> {
            double[] least = {-1};
            Node sheet = frame.ui.frame.sheet;
            double base = sheet.localToScene(sheet.getLayoutBounds()).getMinY();
            FrameBench.walk(frame.ui.rootMenu, n -> {
                if (!PagePictures.shown(n) || !(n instanceof Labeled l) || l.getText() == null || l.getText().isEmpty() || inFlow(n)) return;
                double y = n.localToScene(n.getLayoutBounds()).getMinY() - base;
                if (y < top - 0.5 || (bottom >= 0 && y >= bottom)) return;
                if (least[0] < 0 || l.getFont().getSize() < least[0]) least[0] = l.getFont().getSize();
            });
            return least[0];
        });
    }

    /** The smallest type (px) of the books beside Wide's matrix (the second half of the page's Books pane), leaving out what a Sankey drawer draws; -1 where there are none. */
    public double booksTypeWide() throws Exception {
        return frame.read(() -> {
            double[] least = {-1};
            FrameBench.walk(frame.ui.rootMenu, n -> {
                if (!(n instanceof PeopleScreen.Books books) || !PagePictures.shown(n) || books.getChildren().size() < 2) return;
                FrameBench.walk(books.getChildren().get(1), k -> {
                    if (!PagePictures.shown(k) || !(k instanceof Labeled l) || l.getText() == null || l.getText().isEmpty() || inFlow(k)) return;
                    if (least[0] < 0 || l.getFont().getSize() < least[0]) least[0] = l.getFont().getSize();
                });
            });
            return least[0];
        });
    }

    /** Whether a node is drawn by a Sankey drawer (UX24's own labels, SankeyCheck's to guard). */
    private static boolean inFlow(Node n) {
        for (Node k = n; k != null; k = k.getParent()) if (k instanceof SankeyPane) return true;
        return false;
    }

    /** The matrix's three views and the books' two halves, as the switches name them. */
    public static String worthViewName() { return PeopleScreen.WORTH_VIEW; }
    public static String coverViewName() { return PeopleScreen.COVER_VIEW; }
    public static String leftViewName() { return PeopleScreen.LEFT_VIEW; }
    public static String flowHalf() { return PeopleScreen.FLOW_HALF; }
    public static String statementHalf() { return PeopleScreen.STATEMENT_HALF; }

    /** Whether a fold of People's Wide page ("today-homes") is open. */
    public boolean peopleFoldOpen(String key) throws Exception { return frame.read(() -> frame.ui.peopleScreen.detailsOpen.contains(key)); }

    /** A fold of People's Wide page ("today-work") opened or shut, as a click on its toggle would; the page is drawn again. */
    public void foldPeople(String key, boolean open) throws Exception {
        frame.act(() -> {
            PeopleScreen ps = frame.ui.peopleScreen;
            if (open) ps.detailsOpen.add(key);
            else ps.detailsOpen.remove(key);
            ps.showPopulationInfoMenu();
        });
    }

    /**
     * The box of the shown flow's node with this key (HouseholdFlow's keys) clicked once, as the player's click opens its door
     * (REV-UX20, P2). False where no such box is on show, and nothing is pressed.
     */
    public boolean pressFlowNode(String key) throws Exception {
        Node box = frame.read(() -> {
            Node[] hit = {null};
            walkPage(frame.ui.rootMenu, n -> {
                if (hit[0] == null && n instanceof javafx.scene.shape.Rectangle && key.equals(n.getUserData()) && inFlow(n) && PagePictures.shown(n)) hit[0] = n;
            });
            return hit[0];
        });
        if (box == null) return false;
        frame.act(() -> javafx.event.Event.fireEvent(box, FrameBench.mouse(box, javafx.scene.input.MouseEvent.MOUSE_CLICKED, false)));
        return true;
    }

    /** The Government page open (GovernmentScreen's govPage), whatever screen is on show. */
    public String governmentPage() throws Exception { return frame.read(() -> frame.ui.governmentScreen.govPage); }

    /**
     * Where People's homes group stands in its scroller (REV-UX20, P2): {its top's distance below the viewport's top, the viewport's
     * height, the scroller's vvalue}; null when the group is not on show.
     */
    public double[] homesInView() throws Exception {
        return frame.read(() -> {
            PeopleScreen ps = frame.ui.peopleScreen;
            Node homes = ps.homesAt;
            ScrollPane sc = ps.scroller();
            if (homes == null || sc == null || sc.getContent() == null || homes.getScene() == null || !PagePictures.shown(homes)) return null;
            // In the content's own frame, as PeopleScreen.scrollTo() places it: the viewport's top is vvalue of the span the scroller can travel.
            Node content = sc.getContent();
            Bounds at = content.sceneToLocal(homes.localToScene(homes.getBoundsInLocal()));
            double span = Math.max(0, content.getBoundsInLocal().getHeight() - sc.getViewportBounds().getHeight());
            return new double[] {at.getMinY() - sc.getVvalue() * span, sc.getViewportBounds().getHeight(), sc.getVvalue()};
        });
    }

    /** The first words the group homesInView() measures says, its head's title (REV-UX20's delta look: the field is the homes group, not another); null when it is not on show. */
    public String homesTitle() throws Exception {
        return frame.read(() -> {
            Node homes = frame.ui.peopleScreen.homesAt;
            if (homes == null || homes.getScene() == null) return null;
            String[] first = {null};
            FrameBench.walk(homes, n -> {
                if (first[0] == null && n instanceof Labeled l && l.getText() != null && !l.getText().isBlank()) first[0] = l.getText();
            });
            return first[0];
        });
    }

    /** Whether the page on show carries a Sankey drawing. */
    public boolean hasFlow() throws Exception {
        return frame.read(() -> {
            boolean[] has = {false};
            walkPage(frame.ui.rootMenu, n -> { if (n instanceof SankeyPane && PagePictures.shown(n)) has[0] = true; });
            return has[0];
        });
    }

    /* =====================================================================
       UX20, slice H-B: Services > Health and Education's new pages
       ===================================================================== */

    /** Whether the page on show is drawn in the panel (and not laid wide). */
    public boolean inPanel() throws Exception { return frame.read(() -> frame.ui.narrowNow()); }

    /** A share as Services writes it ("86%"), and a factor ("x0.0262"). */
    public static String pct(double share) { return ServicesScreen.pct(share); }

    public static String times(double factor) { return ServicesScreen.times(factor); }

    /** A system's page opened by the door a link's code uses (ServicesScreen.open): a page name of today, or an old one that has gone to a new home. */
    public void openServices(String area, String page) throws Exception {
        frame.act(() -> { frame.ui.frame.showGround(); frame.ui.servicesScreen.open(area, page); });
    }

    /** The most unbuilt schools the Education overview's group draws as rows (the rest are one line). */
    public static int wouldComeRows() { return ServicesScreen.WOULD_COME_ROWS; }

    /** The pages of Policy > Wages. */
    public static List<String> policyWagePages() { return List.of(PolicyScreen.POLICY_WAGE_PAGES); }

    /** How many charts, rings and bars the page on show draws below the first label that reads exactly this (the sheet's figures row, above its tabs, draws its own); -1 with no such label. */
    public int picturesBelow(String label) throws Exception {
        double top = downPage(label);
        if (top < 0) return -1;
        return frame.read(() -> {
            int[] n = {0};
            Node sheet = frame.ui.frame.sheet;
            double base = sheet.localToScene(sheet.getLayoutBounds()).getMinY();
            FrameBench.walk(frame.ui.rootMenu, k -> {
                if (!PagePictures.shown(k)) return;
                String c = k.getClass().getSimpleName();
                boolean picture = k instanceof javafx.scene.canvas.Canvas || k instanceof TimeChart || c.equals("SegmentBar") || c.equals("CauseBar") || c.equals("Sparkline");
                if (picture && k.localToScene(k.getLayoutBounds()).getMinY() - base > top) n[0]++;
            });
            return n[0];
        });
    }

    /** The posts open to a band as People > Work's ladder has them (PeopleScreen.ladder(): the rung's open), or -1. */
    public double peopleWorkOpen(ham.citybuildersim.WageBand band) throws Exception {
        return frame.read(() -> {
            for (PeopleScreen.Rung r : frame.ui.peopleScreen.ladder()) if (r.band() == band) return r.open();
            return -1.0;
        });
    }
}
