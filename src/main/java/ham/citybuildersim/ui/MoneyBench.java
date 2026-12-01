package ham.citybuildersim.ui;

import ham.citybuildersim.Game;

import java.util.ArrayList;
import java.util.List;

import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Labeled;
import javafx.scene.control.ScrollBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Slider;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.FlowPane;
import javafx.scene.shape.Shape;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

/**
 * The Bank, the central bank and Trade in the game's own window, for MoneyPagesCheck: each page opened by its screen's own door, in
 * the panel or wide, what does not fit on it, and each dial's slider, steps and chips worked as a hand works them.
 *
 * <p>WHY. A control can say a value the model does not hold - a reading rounded past its step, a chip left lit, a staged set half
 * dropped - and a page in 560 px fails by being cut: neither throws, and KeptBench, which compares a page with itself, sees neither.
 */
public final class MoneyBench {

    /** Words may lie over others by this much before it is a fault (px): a line's own leading, which holds no ink. */
    private static final double OVER_WIDE = 2, OVER_TALL = 4;

    /** A node may stand this far past the page's side (px): a layout's rounding. */
    private static final double EDGE = 1;

    /** The dials' cards, by the key a door names. */
    public static final String RATE = CentralDials.RATE, TARGET = CentralDials.TARGET, STRICT = CentralDials.STRICT, HOLDINGS = CentralDials.HOLDINGS,
            ADVANCES = CentralDials.ADVANCES, CURRENCY = CentralDials.CURRENCY, HOLDINGS_RULES = CentralDials.HOLDINGS_RULES, BANK_RULES = CentralDials.BANK_RULES;

    /** The colours of danger, and of none. */
    public static final String BAD = Palette.BAD, WARN = Palette.WARN, GOOD = Palette.GOOD, NONE = Danger.NONE;

    /** The pages of the dials, of nothing held and of nothing earned. */
    public static final String DIALS = "central/" + CentralBankScreen.DIALS, HOLDS = "central/" + CentralBankScreen.HOLDINGS,
            INCOME = "central/" + CentralBankScreen.INCOME, HISTORY = "central/" + CentralBankScreen.HISTORY;

    public final FrameBench frame;
    private final Game g;

    public MoneyBench(Game g) throws Exception {
        this.g = g;
        frame = new FrameBench(g);
    }

    /** Every page of the two tabs: the choice, the commercial bank's (its two with a Statement, both ways), the central bank's, Trade's, and the first partner's. */
    public List<String> pages() {
        List<String> out = new ArrayList<>(List.of("bank", "bank/" + BankScreen.OVERVIEW));
        for (String p : BankScreen.BANK_PAGE_NAMES) out.add("bank/" + p);
        out.add("bank/Profit/statement");
        out.add("bank/Balance sheet/statement");
        for (String p : CentralBankScreen.PAGES) out.add("central/" + p);
        for (String p : TradeScreen.PAGES) out.add("trade/" + p);
        out.add("trade/nation");
        return out;
    }

    /** A page opened by its screen's own door, in the form the window opens it in. */
    public void open(String page) throws Exception {
        String[] at = page.split("/");
        act(() -> {
            frame.ui.frame.file();
            switch (at[0]) {
                case "bank" -> {
                    frame.ui.sectorScreen.statementView = at.length == 3;
                    if (at.length == 1) frame.ui.bankScreen.openChoice();
                    else if (BankScreen.OVERVIEW.equals(at[1])) frame.ui.bankScreen.openOverview();
                    else frame.ui.bankScreen.openPage(at[1]);
                }
                case "central" -> frame.ui.bankScreen.openCentral(at[1]);
                default -> {
                    if ("nation".equals(at[1])) frame.ui.tradeScreen.openNation(partner());
                    else frame.ui.tradeScreen.open(at[1]);
                }
            }
        });
    }

    /** The nation the month's table ranks first (its number), or the first there is. */
    private int partner() {
        ham.citybuildersim.PartnersView.Table t = ham.citybuildersim.PartnersView.table(g, ham.citybuildersim.PartnersView.Span.MONTH);
        return t == null || t.rows().isEmpty() ? 1 : t.rows().get(0).nation();
    }

    /** The page on show laid wide, and back in the panel. */
    public void wide() throws Exception { act(() -> frame.ui.frame.widen(true)); }
    public void panel() throws Exception { act(() -> { if (!frame.ui.narrowNow()) frame.ui.frame.escape(); }); }
    public boolean inPanel() throws Exception { return FollowBench.fx(() -> frame.ui.narrowNow()); }

    /** A door to a dial, as another page's is. */
    public void openDial(String key) throws Exception { act(() -> frame.ui.bankScreen.openCentral(CentralBankScreen.DIALS, key)); }

    /** A door to one of the central bank's pages by a name, old or new. */
    public void openCentral(String page) throws Exception { act(() -> frame.ui.bankScreen.openCentral(page)); }

    /** Any other door, pressed. */
    public void door(String which) throws Exception {
        act(() -> {
            switch (which) {
                case "alert: the bank"          -> frame.ui.alertsScreen.go(ham.citybuildersim.Alerts.Page.BANK, null);
                case "alert: the bank's capital" -> frame.ui.alertsScreen.go(ham.citybuildersim.Alerts.Page.BANK_CAPITAL, null);
                case "alert: lending"           -> frame.ui.alertsScreen.go(ham.citybuildersim.Alerts.Page.LENDING, null);
                default -> throw new IllegalArgumentException(which);
            }
        });
    }

    /** Where the Bank tab stands: its side and page, "central/The dials". */
    public String bankAt() throws Exception {
        return FollowBench.fx(() -> {
            BankScreen s = frame.ui.bankScreen;
            return s.side == null ? "bank" : BankScreen.CENTRAL.equals(s.side) ? "central/" + s.central.page
                    : "bank/" + (s.bankArea == null ? BankScreen.OVERVIEW : s.bankPage);
        });
    }

    /** Whether the top of a dial's card stands in the window of its page's scroller: where a door that names it lands. */
    public boolean dialInView(String key) throws Exception {
        return FollowBench.fx(() -> {
            Node card = frame.ui.bankScreen.targets.get(key);
            ScrollPane sp = frame.ui.bankScreen.body;
            if (card == null || sp == null) return false;
            Bounds c = card.localToScene(card.getLayoutBounds()), v = sp.localToScene(sp.getLayoutBounds());
            return c.getMinY() >= v.getMinY() - EDGE && c.getMinY() < v.getMaxY();
        });
    }

    /* ----- what is on the page ----- */

    /** Every word on the page, in order. */
    public List<String> words() throws Exception {
        return FollowBench.fx(() -> {
            List<String> out = new ArrayList<>();
            every(frame.ui.frame.sheet, n -> { if (n instanceof Labeled l && l.getText() != null && !l.getText().isBlank()) out.add(l.getText()); });
            return out;
        });
    }

    /** The colours a page writes these words in, each time it says them. */
    public List<String> tonesOf(String words) throws Exception {
        return FollowBench.fx(() -> {
            List<String> out = new ArrayList<>();
            every(frame.ui.frame.sheet, n -> { if (n instanceof Labeled l && words.equals(l.getText())) out.add(tone(l)); });
            return out;
        });
    }

    /** The colour of the figure under a label at the top of the page: the words after the first that say the label (a door's, with its chevron); "" with none. */
    public String figureTone(String label) throws Exception {
        return FollowBench.fx(() -> {
            String[] out = {""};
            boolean[] met = {false};
            every(frame.ui.frame.sheet, n -> {
                if (!(n instanceof Labeled l) || l.getText() == null || l.getText().isBlank() || !out[0].isEmpty()) return;
                if (met[0]) out[0] = tone(l);
                String says = l.getText().replace("\u203a", "").strip();
                met[0] |= label.equals(says) || label.toUpperCase().equals(says);
            });
            return out[0];
        });
    }

    /** What a label's style says its colour is: the palette's hex, or "" for the theme's. */
    private static String tone(Labeled l) {
        String s = l.getStyle() == null ? "" : l.getStyle();
        int i = s.indexOf("-fx-text-fill:");
        return i < 0 ? "" : s.substring(i + 14, s.indexOf(';', i) < 0 ? s.length() : s.indexOf(';', i)).strip();
    }

    /** What is wrong with the page in the width it has: what stands past its side, words cut short, words over words. */
    public List<String> faults() throws Exception {
        return FollowBench.fx(() -> {
            List<String> out = new ArrayList<>();
            Node root = frame.ui.frame.sheet;
            ScrollPane sp = PagePictures.pageScroller(root);
            if (sp == null) {
                out.add("no page scroller");
                return out;
            }
            Bounds v = sp.localToScene(sp.getBoundsInLocal());
            double left = v.getMinX(), right = left + sp.getViewportBounds().getWidth();
            List<Text> texts = new ArrayList<>();
            every(sp.getContent(), n -> {
                if (n instanceof Text t && t.getText() != null && !t.getText().isBlank()) texts.add(t);
                boolean ink = n instanceof Text || n instanceof Shape s && (s.getFill() != null || s.getStroke() != null) || n instanceof javafx.scene.canvas.Canvas;
                if (!ink || clipped(n)) return;
                Bounds b = n.localToScene(n.getLayoutBounds());
                if (b.getWidth() > 0 && (b.getMaxX() > right + EDGE || b.getMinX() < left - EDGE)) {
                    out.add("past the page by " + Math.round(Math.max(b.getMaxX() - right, left - b.getMinX())) + ": " + name(n));
                }
            });
            every(root, n -> {
                if (!(n instanceof Label l) || l.getText() == null || l.getText().isBlank()) return;
                for (Node c : l.getChildrenUnmodifiable()) {
                    if (c instanceof Text t && !flat(t.getText()).equals(flat(l.getText()))) out.add("cut short: \"" + t.getText() + "\" of \"" + l.getText() + "\"");
                }
            });
            List<Bounds> at = new ArrayList<>();
            for (Text t : texts) at.add(t.localToScene(t.getLayoutBounds()));
            for (int i = 0; i < texts.size(); i++) {
                for (int j = i + 1; j < texts.size(); j++) {
                    if (texts.get(i).getParent() instanceof TextFlow && texts.get(i).getParent() == texts.get(j).getParent()) continue;
                    Bounds a = at.get(i), b = at.get(j);
                    double w = Math.min(a.getMaxX(), b.getMaxX()) - Math.max(a.getMinX(), b.getMinX());
                    double h = Math.min(a.getMaxY(), b.getMaxY()) - Math.max(a.getMinY(), b.getMinY());
                    if (w > OVER_WIDE && h > OVER_TALL) out.add("over each other: \"" + texts.get(i).getText() + "\" and \"" + texts.get(j).getText() + "\"");
                }
            }
            return out;
        });
    }

    /** The same with the page's first long words held to a letter's width: what the fault finder must see (the words put back after). */
    public List<String> faultsNarrowed() throws Exception {
        Label[] held = new Label[1];
        act(() -> every(PagePictures.pageScroller(frame.ui.frame.sheet).getContent(), n -> {
            if (held[0] == null && n instanceof Label l && l.getText() != null && l.getText().length() > 12 && l.getGraphic() == null) held[0] = l;
        }));
        if (held[0] == null) return List.of();
        boolean wrap = held[0].isWrapText();
        double least = held[0].getMinWidth(), most = held[0].getMaxWidth();
        act(() -> {
            held[0].setWrapText(false);
            held[0].setMinWidth(8);
            held[0].setMaxWidth(8);
        });
        List<String> out = faults();
        act(() -> {
            held[0].setWrapText(wrap);
            held[0].setMinWidth(least);
            held[0].setMaxWidth(most);
        });
        return out;
    }

    /** How many nodes of the page are the ones it had: {of, kept} across a month played and drawn. */
    public int[] monthKeeps() throws Exception {
        java.util.Set<Node> before = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
        act(() -> every(frame.ui.frame.sheet, before::add));
        act(() -> {
            g.toggleNextMonth();
            frame.ui.redraw();
        });
        int[] out = {0, 0};
        act(() -> every(frame.ui.frame.sheet, n -> {
            out[0]++;
            if (before.contains(n)) out[1]++;
        }));
        return out;
    }

    /* ----- a dial ----- */

    /** One dial as it stands: its slider's ends, step and thumb, what its reading and its ends line say, and whether a hand can move it. */
    public record Dial(double min, double max, double step, double thumb, String reads, String ends, boolean shut, boolean less, boolean more) { }

    /** The dial on a card (and, of a card of many, the one under these words), or null with no slider there. */
    public Dial dial(String card, String under) throws Exception {
        return FollowBench.fx(() -> {
            Slider s = slider(card, under);
            if (s == null) return null;
            Label reading = (Label) s.getProperties().get("kept.reading");
            Parent row = s.getParent();
            Button[] b = new Button[2];
            for (Node n : row.getChildrenUnmodifiable()) if (n instanceof Button k) b["+".equals(k.getText()) ? 1 : 0] = k;
            String[] ends = {""};
            every(row.getParent(), n -> { if (n instanceof Label l && l.getText() != null && l.getText().contains("one step is")) ends[0] = l.getText(); });
            return new Dial(s.getMin(), s.getMax(), s.getMajorTickUnit(), s.getValue(), reading.getText(), ends[0], s.isDisabled(), !b[0].isDisabled(), !b[1].isDisabled());
        });
    }

    /** How many sliders a card has. */
    public int sliders(String card) throws Exception {
        return FollowBench.fx(() -> {
            int[] n = {0};
            every(frame.ui.bankScreen.targets.get(card), k -> { if (k instanceof Slider) n[0]++; });
            return n[0];
        });
    }

    /** One step pressed, up or down. */
    public void step(String card, String under, boolean up) throws Exception {
        act(() -> {
            for (Node n : slider(card, under).getParent().getChildrenUnmodifiable()) {
                if (n instanceof Button b && "+".equals(b.getText()) == up) {
                    b.fire();
                    return;
                }
            }
        });
    }

    /** The thumb dragged to a value and let go: what the reading says as it passes. */
    public String drag(String card, String under, double to) throws Exception {
        String[] said = new String[1];
        act(() -> {
            Slider s = slider(card, under);
            s.setValue(to);
            said[0] = ((Label) s.getProperties().get("kept.reading")).getText();
            s.getOnMouseReleased().handle(null);
        });
        return said[0];
    }

    /** The chips of a card (or of its part under these words): each one's words, "*" before the one lit and "x" before one shut. */
    public List<String> chips(String card, String under) throws Exception {
        return FollowBench.fx(() -> {
            List<String> out = new ArrayList<>();
            for (Label l : chipsOf(card, under)) out.add((l.getOpacity() < 1 ? "x" : lit(l) ? "*" : "") + l.getText());
            return out;
        });
    }

    /** A chip pressed. */
    public void chip(String card, String under, String words) throws Exception {
        act(() -> {
            for (Label l : chipsOf(card, under)) {
                if (words.equals(l.getText())) {
                    FrameBench.click(l);
                    return;
                }
            }
            throw new IllegalArgumentException("no chip " + words);
        });
    }

    /** A button of a card pressed (its Apply, its "Leave it as it is"): the first whose words start so; false with none there. */
    public boolean press(String card, String starts) throws Exception { return pressIn(() -> frame.ui.bankScreen.targets.get(card), starts); }

    /** The first of the page's own words that start so, pressed. */
    public boolean press(String starts) throws Exception { return pressIn(() -> frame.ui.frame.sheet, starts); }

    private boolean pressIn(java.util.function.Supplier<Node> where, String starts) throws Exception {
        boolean[] done = {false};
        act(() -> {
            Node[] at = {null};
            every(where.get(), n -> { if (at[0] == null && n instanceof Labeled l && l.getText() != null && l.getText().startsWith(starts)) at[0] = l; });
            Node n = at[0];
            while (n != null && n.getOnMouseClicked() == null && !(n instanceof Pieces.ActionButton)) n = n.getParent();
            if (n == null) return;
            Bounds box = n.getLayoutBounds();
            javafx.event.Event.fireEvent(n, new MouseEvent(MouseEvent.MOUSE_CLICKED, box.getCenterX(), box.getCenterY(), 0, 0, MouseButton.PRIMARY, 1,
                    false, false, false, false, false, false, false, true, false, true, null));
            done[0] = true;
        });
        return done[0];
    }

    /** Every word of a card. */
    public List<String> cardWords(String card) throws Exception {
        return FollowBench.fx(() -> {
            List<String> out = new ArrayList<>();
            every(frame.ui.bankScreen.targets.get(card), n -> { if (n instanceof Labeled l && l.getText() != null && !l.getText().isBlank()) out.add(l.getText()); });
            return out;
        });
    }

    /** What is staged on Policy under a key, or null with nothing. */
    public Double staged(String key) throws Exception {
        return FollowBench.fx(() -> frame.ui.policyScreen.isStaged(key) ? Double.valueOf(frame.ui.policyScreen.staged(key, Double.NaN)) : null);
    }

    /** A value staged on Policy under a key, as its page would. */
    public void stage(String key, double v) throws Exception {
        act(() -> {
            frame.ui.policyScreen.stage(key, v);
            frame.ui.redraw();
        });
    }

    /** Everything staged dropped. */
    public void dropStaged() throws Exception {
        act(() -> {
            frame.ui.policyScreen.dropProposal();
            frame.ui.redraw();
        });
    }

    /** The formatters and the steps the screens write with. */
    public static String pct2(double v) { return Money.pct2(v); }
    public static String share(double v) { return CentralDials.exactShare(v); }
    public static String months(double v) { return CentralDials.exactMonths(v); }
    public static double rateStep() { return CentralDials.RATE_STEP; }
    public static double targetStep() { return PolicyScreen.TARGET_STEP; }
    public static double holdingsStep() { return PolicyScreen.HOLDINGS_STEP; }
    public static double advancesStep() { return PolicyScreen.CEILING_STEP; }
    public static String regimeKey() { return PolicyScreen.XR_REGIME; }
    public static String anchorKey() { return PolicyScreen.XR_ANCHOR; }
    public static String you() { return CentralDials.YOU; }
    public static String rule() { return CentralDials.RULE; }

    /* ----- the nodes ----- */

    private Slider slider(String card, String under) {
        Slider[] s = {null};
        every(part(card, under), n -> { if (s[0] == null && n instanceof Slider k) s[0] = k; });
        return s[0];
    }

    /** A card, or of a card of many the part headed by these words: the nearest node over the heading that holds a control. */
    private Node part(String card, String under) {
        Node c = frame.ui.bankScreen.targets.get(card);
        if (c == null || under == null) return c;
        Node[] at = {null};
        every(c, n -> { if (at[0] == null && n instanceof Labeled l && under.equalsIgnoreCase(l.getText())) at[0] = l; });
        for (Node n = at[0]; n != null && n != c; n = n.getParent()) {
            boolean[] holds = {false};
            every(n, k -> holds[0] |= k instanceof Slider || k instanceof Label l && isChip(l));
            if (holds[0]) return n;
        }
        return null;
    }

    private List<Label> chipsOf(String card, String under) {
        List<Label> out = new ArrayList<>();
        every(part(card, under), n -> { if (n instanceof Label l && isChip(l)) out.add(l); });
        return out;
    }

    /** A step chip: a pressable label inside a flow of them. */
    private static boolean isChip(Label l) {
        return l.getParent() instanceof FlowPane && l.getOnMouseClicked() != null && l.getText() != null && l.getText().length() > 1;
    }

    /** The chip in force: the one underlined in the accent (Pieces.stepChip()). */
    private static boolean lit(Label l) { return l.getStyle() != null && l.getStyle().contains("-fx-border-color: " + Palette.ACCENT); }

    private void act(Runnable r) throws Exception {
        FollowBench.fx(() -> {
            r.run();
            return null;
        });
        for (int i = 0; i < 3; i++) {
            Thread.sleep(30);
            FollowBench.fx(() -> {
                javafx.scene.Scene sc = frame.ui.frame.sheet.getScene();
                if (sc != null) {
                    sc.getRoot().applyCss();
                    sc.getRoot().layout();
                }
                return null;
            });
        }
    }

    /** Every node shown under one, itself first. */
    private static void every(Node n, java.util.function.Consumer<Node> see) {
        if (n == null || !n.isVisible()) return;
        see.accept(n);
        if (n instanceof ScrollBar) return;
        if (n instanceof Parent p) for (Node c : List.copyOf(p.getChildrenUnmodifiable())) every(c, see);
    }

    /** Whether something under the page's scroller clips a node (a chart's window). */
    private static boolean clipped(Node n) {
        for (Node p = n; p != null; p = p.getParent()) {
            if (p instanceof ScrollPane || p.getStyleClass().contains("viewport")) return false;
            if (p.getClip() != null) return true;
        }
        return false;
    }

    private static String flat(String s) { return s == null ? "" : s.replace("\n", " "); }

    private static String name(Node n) { return n instanceof Text t ? "\"" + t.getText() + "\"" : n.getClass().getSimpleName(); }
}
