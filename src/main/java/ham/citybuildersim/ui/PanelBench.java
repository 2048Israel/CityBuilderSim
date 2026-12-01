package ham.citybuildersim.ui;

import ham.citybuildersim.Game;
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
    public void wide() throws Exception { frame.act(() -> frame.ui.frame.openWide()); }

    /* =====================================================================
       WHAT A PAGE MUST NOT DO
       ===================================================================== */

    /** The faults of the page on show, each a line: past the sheet's side, words cut, words over words, type too small. */
    public List<String> faults() throws Exception {
        return frame.read(() -> {
            List<String> out = new ArrayList<>();
            Node sheet = frame.ui.frame.sheet;
            Bounds box = sheet.localToScene(sheet.getLayoutBounds());
            List<Node> words = new ArrayList<>();
            FrameBench.walk(frame.ui.rootMenu, n -> {
                if (!PagePictures.shown(n)) return;
                if (n instanceof Labeled l && l.getText() != null && !l.getText().isEmpty()) {
                    Text t = inner(l);
                    if (t == null) return;
                    words.add(t);
                    if (!t.getText().equals(l.getText()) && t.getText().endsWith("…")) out.add("cut: \"" + t.getText() + "\" for \"" + l.getText() + "\"");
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

    public static String groundFullTone() { return ServicesScreen.groundFullTone(); }

    /** The screen's own words for a ground with no plot free, a cause table with no cause, and a books page with nothing in it. */
    public static String groundFullWords() { return ServicesScreen.GROUND_FULL_WORDS; }

    public static String diseasesGone() { return ServicesScreen.DISEASES_GONE; }

    public static String nothingSpent() { return ServicesScreen.HEALTH_BOOKS_NOTHING; }

    /** The screen's own words for a city with no school (a figure's note), its books with nothing in them, and its ladder with no seat. */
    public static String noSchool() { return ServicesScreen.NO_SCHOOL; }

    public static String noSchoolBooks() { return ServicesScreen.EDUCATION_BOOKS_NOTHING; }

    public String noLadder() throws Exception { return frame.read(() -> frame.ui.servicesScreen.noLadderWords()); }

    /** What the gauges are, said once on the Professions page. */
    public static String gaugesWords() { return ServicesScreen.GAUGES_WORDS; }

    /** How far the page's outer scroller can travel (px): 0 while the body scrolls under a head that stays. */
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

    public static String utilityBooksNothing() { return ServicesScreen.UTILITY_BOOKS_NOTHING; }

    public static String safetyBooksNothing() { return ServicesScreen.SAFETY_BOOKS_NOTHING; }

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
    public static String infraBooksNothing() { return InfrastructureScreen.BOOKS_NOTHING; }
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
            FrameBench.walk(frame.ui.rootMenu, n -> {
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
}
