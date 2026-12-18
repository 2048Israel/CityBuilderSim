package ham.citybuildersim.ui;

import ham.citybuildersim.CapitalFlows;
import ham.citybuildersim.ForeignAccounts;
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
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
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

    /** Ink (a stroke, a fill, a canvas) may stand this far past the page's or the dock's side (px): none (REV-UX22 4; it was 1, a layout's rounding). */
    static final double EDGE = 0;

    /**
     * Words stand at least this far inside the page's or the dock's side (px). WHY (REV-UX22 4, Jerus 12-04: "some words are right
     * on the edge, and sometimes outside, which is unprofessional"): at EDGE's old pixel a word flush to the side, or one pixel past
     * it, passed; a few pixels in is the least a page's margin gives.
     */
    static final double INSET = 3;

    /** Neighbouring columns' words stand at least this far apart (px), their ink measured (REV-UX22 4): touching, or half a pixel over, passed before. */
    static final double COLUMN_GAP = 6;

    /** A door's card may land this far above the view's top and still be in view (px): a layout's rounding of a scroll, not ink. */
    private static final double LANDING = 1;

    /** The dials' cards, by the key a door names. */
    public static final String RATE = CentralDials.RATE, TARGET = CentralDials.TARGET, STRICT = CentralDials.STRICT, HOLDINGS = CentralDials.HOLDINGS,
            ADVANCES = CentralDials.ADVANCES, CURRENCY = CentralDials.CURRENCY, HOLDINGS_RULES = CentralDials.HOLDINGS_RULES, BANK_RULES = CentralDials.BANK_RULES;

    /** The colours of danger, and of none. */
    public static final String BAD = Palette.BAD, WARN = Palette.WARN, GOOD = Palette.GOOD, NONE = Danger.NONE;

    /** The pages of the dials, of nothing held, its books (the Picture; STATEMENT is the same page in the Statement view) and its history. */
    public static final String DIALS = "central/" + CentralBankScreen.DIALS, HOLDS = "central/" + CentralBankScreen.HOLDINGS,
            BOOKS_PAGE = "central/" + CentralBankScreen.BOOKS, STATEMENT = BOOKS_PAGE + "/statement", HISTORY = "central/" + CentralBankScreen.HISTORY;

    public final FrameBench frame;
    private final Game g;

    public MoneyBench(Game g) throws Exception {
        this.g = g;
        frame = new FrameBench(g);
    }

    /** Every page of the two tabs: the Bank's bond market, the commercial bank's (Its books both ways, Picture and Statement), the central bank's, Trade's, and the first partner's. */
    public List<String> pages() {
        List<String> out = new ArrayList<>(List.of("bonds", "bank/" + BankScreen.OVERVIEW));
        for (String p : BankScreen.BANK_PAGE_NAMES) out.add("bank/" + p);
        out.add("bank/" + BankScreen.BOOKS + "/statement");
        for (String p : CentralBankScreen.PAGES) out.add("central/" + p);
        out.add(STATEMENT);
        for (String p : TradeScreen.PAGES) out.add("trade/" + p);
        out.add("trade/nation");
        return out;
    }

    /** ...and what a page of Trade is with a choice made on it: the river, by business, every line of a table, the year, an ask, a sale, a nation nothing was traded with. */
    public List<String> states() {
        List<String> out = new ArrayList<>(pages());
        out.add("trade/" + TradeScreen.OVERVIEW + "/river");
        out.add("trade/" + TradeScreen.GOODS + "/business");
        out.add("trade/" + TradeScreen.GOODS + "/month");
        out.add("trade/" + TradeScreen.GOODS + "/all");
        out.add("trade/" + TradeScreen.PARTNERS + "/year");
        out.add("trade/" + TradeScreen.PARTNERS + "/all");
        out.add("trade/" + TradeScreen.VAULT + "/ask");
        out.add("trade/" + TradeScreen.VAULT + "/sell");
        out.add("trade/" + TradeScreen.VAULT + "/floor");
        out.add("trade/nation/nothing");
        return out;
    }

    /** A page opened by its screen's own door, in the form the window opens it in. */
    public void open(String page) throws Exception {
        String[] at = page.split("/");
        act(() -> {
            frame.ui.frame.file();
            switch (at[0]) {
                case "bonds" -> frame.ui.bankScreen.openBonds();
                case "bank" -> {
                    frame.ui.sectorScreen.statementView = at.length == 3;
                    if (at.length == 1) frame.ui.bankScreen.openBonds();
                    else if (BankScreen.OVERVIEW.equals(at[1])) frame.ui.bankScreen.openOverview();
                    else frame.ui.bankScreen.openPage(at[1]);
                }
                case "central" -> {
                    frame.ui.sectorScreen.statementView = at.length == 3;
                    frame.ui.bankScreen.openCentral(at[1]);
                }
                default -> {
                    TradeScreen s = frame.ui.tradeScreen;
                    String state = at.length == 3 ? at[2] : "";
                    s.showRiver = "river".equals(state);
                    s.byBusiness = "business".equals(state);
                    if ("month".equals(state)) s.openLines.add(TradeScreen.GOODS_MONTH);
                    else s.openLines.remove(TradeScreen.GOODS_MONTH);
                    for (String key : List.of("goods:all", "band:all", "partners:all")) {
                        if ("all".equals(state)) s.openLines.add(key);
                        else s.openLines.remove(key);
                    }
                    s.partners.span = "year".equals(state) ? ham.citybuildersim.PartnersView.Span.YEAR : ham.citybuildersim.PartnersView.Span.MONTH;
                    s.floorOpen = "floor".equals(state);
                    if (s.floorOpen) { s.floorMonths = 0; s.floorShare = ham.citybuildersim.VaultFloor.DEFAULT_SHARE; }
                    s.tradeBuying = !"sell".equals(state);
                    s.tradeMoney = null;
                    s.tradeExchange = g.draft("ask".equals(state) ? Math.max(0, g.getCash()) / 3 : "sell".equals(state) ? g.getForeignAccounts().sellableReserves() / 3 : 0);
                    if ("nation".equals(at[1])) s.openNation("nothing".equals(state) ? stranger() : partner());
                    else s.open(at[1]);
                }
            }
        });
    }

    /** The nation the month's table ranks first (its number), or the first there is. */
    public int partner() {
        ham.citybuildersim.PartnersView.Table t = ham.citybuildersim.PartnersView.table(g, ham.citybuildersim.PartnersView.Span.MONTH);
        return t == null || t.rows().isEmpty() ? 1 : t.rows().get(0).nation();
    }

    /** The first nation nothing was ever sold to or bought from (its number), 0 with none. */
    public int stranger() {
        for (int n = 1; n <= g.getNations().count(); n++) {
            ham.citybuildersim.PartnersView.Page p = ham.citybuildersim.PartnersView.nation(g, n);
            if (p != null && p.monthSold() + p.monthBought() + p.yearSold() + p.yearBought() == 0 && p.goods().isEmpty()
                    && p.years().stream().allMatch(y -> y.valueOut() + y.valueIn() == 0)) return n;
        }
        return 0;
    }

    /** A nation's page opened, as a row's link opens it. */
    public void openNation(int nation) throws Exception { act(() -> frame.ui.tradeScreen.openNation(nation)); }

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
                case "alert: reserves"          -> frame.ui.alertsScreen.go(ham.citybuildersim.Alerts.Page.RESERVES, null);
                case "alert: the money that can leave" -> frame.ui.alertsScreen.go(ham.citybuildersim.Alerts.Page.LEAVING, null);
                case "alert: the dollar debt"   -> frame.ui.alertsScreen.go(ham.citybuildersim.Alerts.Page.DOLLAR_DEBT, null);
                default -> throw new IllegalArgumentException(which);
            }
        });
    }

    /** Where the Bank tab stands: its side and page, "central/The dials". */
    public String bankAt() throws Exception {
        return FollowBench.fx(() -> {
            BankScreen s = frame.ui.bankScreen;
            return BankScreen.BONDS.equals(s.side) ? "bonds" : BankScreen.CENTRAL.equals(s.side) ? "central/" + s.central.page
                    : "bank/" + (s.bankArea == null ? BankScreen.OVERVIEW : s.bankPage);
        });
    }

    /** Where the Trade tab stands: its page, "trade/The month", or the nation's, "trade/nation:12". */
    public String tradeAt() throws Exception {
        return FollowBench.fx(() -> {
            TradeScreen s = frame.ui.tradeScreen;
            return !"showForeignMenu".equals(frame.ui.currentScreen) ? frame.ui.currentScreen
                    : "trade/" + (TradeScreen.PARTNERS.equals(s.tradePage) && s.partners.nation > 0 ? "nation:" + s.partners.nation : s.tradePage);
        });
    }

    /** Whether the top of a card of Trade a door names stands in the window of its page's scroller. */
    public boolean tradeInView(String target) throws Exception {
        return FollowBench.fx(() -> inView(frame.ui.tradeScreen.targets.get(target), frame.ui.tradeScreen.body));
    }

    /** Whether the top of a dial's card stands in the window of its page's scroller: where a door that names it lands. */
    public boolean dialInView(String key) throws Exception {
        return FollowBench.fx(() -> inView(frame.ui.bankScreen.targets.get(key), frame.ui.bankScreen.body));
    }

    private static boolean inView(Node card, ScrollPane sp) {
        if (card == null || sp == null || card.getScene() == null) return false;
        Bounds c = card.localToScene(card.getLayoutBounds()), v = sp.localToScene(sp.getLayoutBounds());
        return c.getMinY() >= v.getMinY() - LANDING && c.getMinY() < v.getMaxY();
    }

    /** The nodes that write these words on the page, in order. */
    public List<Node> nodesOf(String words) throws Exception {
        return FollowBench.fx(() -> {
            List<Node> out = new ArrayList<>();
            every(frame.ui.frame.sheet, n -> { if (n instanceof Labeled l && words.equals(l.getText())) out.add(l); });
            return out;
        });
    }

    /* ----- what is on the page ----- */

    /** Every word on the page, in order. */
    public List<String> words() throws Exception {
        return FollowBench.fx(() -> words(frame.ui.frame.sheet));
    }

    private static List<String> words(Node root) {
        List<String> out = new ArrayList<>();
        every(root, n -> { if (n instanceof Labeled l && l.getText() != null && !l.getText().isBlank()) out.add(l.getText()); });
        return out;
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
            Labeled l = figureOf(label);
            return l == null ? "" : tone(l);
        });
    }

    /** ...and its words; "" with none. */
    public String figure(String label) throws Exception {
        return FollowBench.fx(() -> {
            Labeled l = figureOf(label);
            return l == null ? "" : l.getText();
        });
    }

    private Labeled figureOf(String label) {
        Labeled[] out = {null};
        boolean[] met = {false};
        every(frame.ui.frame.sheet, n -> {
            if (!(n instanceof Labeled l) || l.getText() == null || l.getText().isBlank() || out[0] != null) return;
            if (met[0]) out[0] = l;
            String says = l.getText().replace("\u203a", "").strip();
            met[0] |= label.equals(says) || label.toUpperCase().equals(says);
        });
        return out[0];
    }

    /** The colour of a tile of the header, by its label. */
    public String headTone(String label) throws Exception {
        return FollowBench.fx(() -> {
            String[] out = {""};
            every(frame.ui.frame.sheet.getScene().getRoot(), n -> {
                if (!(n instanceof HeadlineTile t)) return;
                List<Labeled> said = new ArrayList<>();
                every(t, k -> { if (k instanceof Labeled l && l.getText() != null && !l.getText().isBlank()) said.add(l); });
                if (said.size() > 1 && label.equals(said.get(0).getText())) for (Labeled l : said) if (l.getParent() == t && out[0].isEmpty()) out[0] = tone(l);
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

    /** What is wrong with the page in the width it has: what stands past its side, words cut short, words over words; in the panel, the same of the cards docked beside it. */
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
                if (b.getWidth() > 0 && pastSide(n, b, left, right)) {
                    double margin = Math.min(right - b.getMaxX(), b.getMinX() - left);
                    out.add((n instanceof Text ? "words " + Math.round(margin) + " px in from the page's side (at least " + Math.round(INSET) + "): " : "past the page by " + Math.round(-margin) + ": ") + name(n));
                }
            });
            every(root, n -> {
                if (!(n instanceof Label l) || l.getText() == null || l.getText().isBlank()) return;
                for (Node c : l.getChildrenUnmodifiable()) {
                    if (c instanceof Text t && !flat(t.getText()).equals(flat(l.getText()))) out.add("cut short: \"" + t.getText() + "\" of \"" + l.getText() + "\"");
                }
            });
            over(texts, out);
            // The cards docked beside the panel are the page's own, though the stage holds them: swept as the page is (UX22, the dock scrolls).
            if (frame.ui.frame.dock.showing()) dockInto(out);
            return out;
        });
    }

    /** Where a node stands in the dock, for a fault's line: its sides and the dock's, and the classes and widths of the nodes it is in, nearest first. */
    private static String at(Node n, Bounds side) {
        Bounds b = n.localToScene(n.getLayoutBounds());
        StringBuilder s = new StringBuilder(String.format(" (%.0f to %.0f, the dock %.0f to %.0f, in", b.getMinX(), b.getMaxX(), side.getMinX(), side.getMaxX()));
        int k = 0;
        for (Node up = n.getParent(); up != null && k < 6; up = up.getParent(), k++) s.append(' ').append(up.getClass().getSimpleName()).append(String.format("(%.0f)", up.getLayoutBounds().getWidth()));
        return s.append(')').toString();
    }

    /** Which words lie over others. */
    private static void over(List<Text> texts, List<String> out) {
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
            javafx.scene.control.Tooltip range = Kept.tipOf(reading);
            String ends = range == null ? "" : range.getText();
            return new Dial(s.getMin(), s.getMax(), s.getMajorTickUnit(), s.getValue(), reading.getText(), ends, s.isDisabled(), !b[0].isDisabled(), !b[1].isDisabled());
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

    /** Press the Trade overview card itself, even when the wide tab strip has the same label. */
    public boolean pressTradeDoor(String title) throws Exception {
        return pressIn(() -> {
            Node[] heading = {null};
            every(frame.ui.frame.sheet, n -> {
                if (n instanceof Label l && title.equals(l.getText()) && n.getParent() instanceof javafx.scene.layout.HBox h
                        && h.getParent() instanceof VBox card && card.getOnMouseClicked() != null) heading[0] = h;
            });
            return heading[0];
        }, title);
    }

    private boolean pressIn(java.util.function.Supplier<Node> where, String starts) throws Exception {
        boolean[] done = {false};
        act(() -> {
            Node[] at = {null};
            Node root = where.get();
            if (root == null) return;
            every(root, n -> { if (at[0] == null && n instanceof Labeled l && l.getText() != null && l.getText().startsWith(starts)) at[0] = l; });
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

    /** A chip of a strip (Pieces.chipStrip()) pressed, by its words; false with none. */
    public boolean pageChip(String words) throws Exception {
        boolean[] done = {false};
        act(() -> every(frame.ui.frame.sheet, n -> {
            if (done[0] || !(n instanceof Button k) || !(n.getParent() instanceof FlowPane) || !words.equals(k.getText())) return;
            done[0] = true;
            k.fire();
        }));
        return done[0];
    }

    /* ----- the commercial bank's Its books, Picture | Statement (UX22) ----- */

    /** The page an old name of the commercial bank's is on (Profit, Balance sheet and Capital & owners are Its books), and the part of it a door by that name lands on. */
    public static String pageOf(String name) { return BankScreen.pageOf(name); }
    public static String partOf(String name) { return BankScreen.partOf(name); }

    /** The land office's world price in its parts, from them (LandScreen.partsWords()): MoneyReformCheck's, after the dollar drops zeros (REV-CUR1 delta 2, 6). */
    public static String landParts(ham.citybuildersim.MoneyReform mr, double openingUsd, double usLevel, double premium, double crowding) {
        return LandScreen.partsWords(mr, openingUsd, usLevel, premium, crowding);
    }

    /** Its books' three parts as the jump chips land on them, and the page's own name. */
    public static final String BOOKS = BankScreen.BOOKS, PROFIT_PART = BankScreen.PROFIT_PART, SHEET_PART = BankScreen.SHEET_PART, CAPITAL_PART = BankScreen.CAPITAL_PART;

    /** The dock Its books' Picture docks its cards under. */
    public static final String BOOKS_DOCK = BankScreen.BOOKS_DOCK;

    /** The words of the jump chips over the Picture and over the Statement, and the heads of the two statements' comparison column. */
    public static final List<String> PICTURE_JUMPS = List.of(BankScreen.PICTURE_JUMPS), STATEMENT_JUMPS = List.of(BankScreen.STATEMENT_JUMPS);
    public static final String LAST_MONTH = BankScreen.LAST_MONTH, A_YEAR_AGO = BankScreen.A_YEAR_AGO;

    /** The keys of the two statements' "lines at nothing". */
    public static final String NIL_INCOME = BankScreen.NIL_INCOME, NIL_SHEET = BankScreen.NIL_SHEET;

    /** How faint a line at nothing is drawn when it is shown: the model's own constant for it, StatementView's. */
    public static final double AT_NOTHING = StatementView.AT_NOTHING;

    /** The names of the Overview's doors, in its order. */
    public List<String> doors() throws Exception {
        return FollowBench.fx(() -> {
            List<String> out = new ArrayList<>();
            for (BankScreen.PageCard p : frame.ui.bankScreen.pageCards()) out.add(p.name());
            return out;
        });
    }

    /** Measure the drawn card and viewport independently of the scroll calculation.
     * All distances here are scene pixels, including the inset and the space after the card. */
    public record Landing(double scale, double offset, double expected, double height) {}

    public Landing landing(boolean bank, String key) throws Exception {
        return frame.read(() -> {
            ScrollPane pane = bank ? frame.ui.bankScreen.body : frame.ui.financesScreen.body;
            Node page = pane.getContent();
            Node[] target = {bank ? frame.ui.bankScreen.targets.get(key) : null};
            if (!bank) FrameBench.walk(page, n -> {
                if (key.equals(n.getProperties().get(FinancesScreen.CARD)) && PagePictures.shown(n)) target[0] = n;
            });
            Node viewport = pane.lookup(".viewport");
            Bounds view = viewport.localToScene(viewport.getLayoutBounds());
            Bounds all = page.localToScene(page.getBoundsInLocal());
            Bounds card = target[0].localToScene(target[0].getBoundsInLocal());
            double scale = all.getHeight() / page.getBoundsInLocal().getHeight();
            double fromStart = card.getMinY() - all.getMinY();
            double fromEnd = all.getMaxY() - card.getMinY();
            double expected = Math.min(fromStart, Math.max(12 * scale, view.getHeight() - fromEnd));
            return new Landing(scale, card.getMinY() - view.getMinY(), expected, view.getHeight());
        });
    }

    /** Whether the top of one of Its books' parts stands in the window of the page's scroller: where a jump chip or a door lands. */
    public boolean partInView(String part) throws Exception { return dialInView(part); }

    /** The view the switch is on: whether it is the Statement. */
    public boolean statementView() throws Exception { return FollowBench.fx(() -> frame.ui.sectorScreen.statementView); }

    /** Which part the jump chips have lit. */
    public String partLit() throws Exception { return FollowBench.fx(() -> frame.ui.bankScreen.booksPart); }

    /** The switch's segment pressed, as a click on it would (BankScreen.pickView). */
    public void pickView(boolean statement) throws Exception { act(() -> frame.ui.bankScreen.pickView(statement)); }

    /** Whether a statement's "lines at nothing" is open (its key in the screen's open set). */
    public boolean nilOpen(String key) throws Exception { return FollowBench.fx(() -> frame.ui.bankScreen.openLines.contains(key)); }

    /** The id of every statement row on the page, in the order drawn. */
    public List<String> rowIds() throws Exception {
        return FollowBench.fx(() -> {
            List<String> out = new ArrayList<>();
            every(frame.ui.frame.sheet, n -> { if (n.getProperties().get(StatementView.ROW_ID) instanceof String id) out.add(id); });
            return out;
        });
    }

    /** The words of the first row on the page that has this id, in the order they are laid: its note, its label, then its figures; its opacity first, as "0.45" or "1". */
    public List<String> rowWords(String id) throws Exception {
        return FollowBench.fx(() -> {
            List<String> out = new ArrayList<>();
            Node[] row = {null};
            every(frame.ui.frame.sheet, n -> { if (row[0] == null && id.equals(n.getProperties().get(StatementView.ROW_ID))) row[0] = n; });
            if (row[0] == null) return out;
            out.add(String.valueOf(row[0].getOpacity()));
            every(row[0], n -> { if (n instanceof Labeled l && l.getText() != null && !l.getText().isBlank()) out.add(l.getText()); });
            return out;
        });
    }

    /** The nth button of the page whose words start so (a "lines at nothing" fold), pressed; false with none. */
    public boolean pressButton(String starts, int nth) throws Exception {
        boolean[] done = {false};
        act(() -> {
            int[] seen = {0};
            every(frame.ui.frame.sheet, n -> {
                if (done[0] || !(n instanceof Button k) || k.getText() == null || !k.getText().startsWith(starts)) return;
                if (seen[0]++ != nth) return;
                done[0] = true;
                k.fire();
            });
        });
        return done[0];
    }

    /** Every Sankey the page draws, or the dock draws, as it was handed to its pane. */
    public List<ham.citybuildersim.Sankey> sankeys(boolean docked) throws Exception {
        return FollowBench.fx(() -> {
            List<ham.citybuildersim.Sankey> out = new ArrayList<>();
            every(docked ? frame.ui.frame.dock.box : frame.ui.frame.sheet, n -> { if (n instanceof SankeyPane p) out.add(p.sankey()); });
            return out;
        });
    }

    /** What the first Sankey on the page, or in the dock, has painted: its bands, boxes and labels (the pane's own parts). */
    public int sankeyParts(boolean docked) throws Exception {
        return FollowBench.fx(() -> {
            int[] n = {0};
            boolean[] got = {false};
            every(docked ? frame.ui.frame.dock.box : frame.ui.frame.sheet, x -> { if (!got[0] && x instanceof SankeyPane p) { got[0] = true; n[0] = KeptBench.partsOf(p).size(); } });
            return n[0];
        });
    }

    /** A capital ratio's gauge as the page measures it: {the ratio, its minimum, its target, the top of its band}, and the colour of its figure; the leverage ratio's or the risk-weighted. */
    public double[] gaugeLines(boolean leverage) throws Exception {
        return FollowBench.fx(() -> {
            BankScreen.Gauge g = frame.ui.bankScreen.measureGauge(leverage);
            return new double[] {g.value(), g.min(), g.target(), g.top()};
        });
    }
    public String gaugeTone(boolean leverage) throws Exception { return FollowBench.fx(() -> frame.ui.bankScreen.measureGauge(leverage).tone()); }
    public String gaugeFigure(boolean leverage) throws Exception { return FollowBench.fx(() -> frame.ui.bankScreen.measureGauge(leverage).figure()); }

    /** What is wrong with the cards docked beside the panel: words cut short, words over words, and ink past the dock's side. */
    public List<String> dockFaults() throws Exception {
        return FollowBench.fx(() -> {
            List<String> out = new ArrayList<>();
            dockInto(out);
            return out;
        });
    }

    /**
     * The faults of the docked cards, added to `out`: the dock's side is its scroller's, and a word scrolled out of the scroller's own
     * window (the dock scrolls where the cards are taller than the room above the console) is none, as a word of the page under its own scroller.
     */
    private void dockInto(List<String> out) {
        PageDock dock = frame.ui.frame.dock;
        VBox box = dock.box;
        Node root = dock.scroller.getScene() == null ? dock.scroller : dock.scroller.getScene().getRoot();
        root.applyCss();
        if (root instanceof Parent p) p.layout();
        Bounds side = dock.scroller.localToScene(dock.scroller.getLayoutBounds());
        List<Text> texts = new ArrayList<>();
        every(box, n -> {
            if (n instanceof Text t && t.getText() != null && !t.getText().isBlank()) {
                Bounds at = t.localToScene(t.getLayoutBounds());
                if (at.getMaxY() >= side.getMinY() && at.getMinY() <= side.getMaxY()) texts.add(t);
            }
            boolean ink = n instanceof Text || n instanceof Shape s && (s.getFill() != null || s.getStroke() != null) || n instanceof javafx.scene.canvas.Canvas;
            if (!ink || clipped(n) || side.getWidth() <= 0) return;
            Bounds b = n.localToScene(n.getLayoutBounds());
            if (b.getWidth() > 0 && pastSide(n, b, side.getMinX(), side.getMaxX())) out.add("past the dock: " + name(n) + at(n, side));
        });
        every(box, n -> {
            if (!(n instanceof Label l) || l.getText() == null || l.getText().isBlank()) return;
            for (Node c : l.getChildrenUnmodifiable()) {
                if (c instanceof Text t && !flat(t.getText()).equals(flat(l.getText()))) out.add("cut short in the dock: \"" + t.getText() + "\" of \"" + l.getText() + "\"");
            }
        });
        over(texts, out);
    }

    /** A gauge's key line as the page says it: the minimum, the target and the top of its band. */
    public String gaugeKey(boolean leverage) throws Exception { return FollowBench.fx(() -> frame.ui.bankScreen.measureGauge(leverage).key()); }

    /** A fold of the Bank opened by its key, as a click on it would, the page drawn again. */
    public void openFold(String key) throws Exception {
        act(() -> {
            frame.ui.bankScreen.openLines.add(key);
            frame.ui.bankScreen.showBankMenu();
        });
    }

    /**
     * The id of every row of the bank's income statement (`income`) or of its statement of financial position that the statement keeps:
     * StatementView.nil() reads each against the comparison column the statement always has. `all` lists every row of the table instead.
     */
    public List<String> statementRows(boolean income, boolean all) throws Exception {
        return FollowBench.fx(() -> {
            ham.citybuildersim.Bank bank = g.getBank();
            ham.citybuildersim.SectorStatements.Table t = income ? ham.citybuildersim.SectorStatements.bankIncome(bank)
                    : ham.citybuildersim.SectorStatements.bankSheet(bank);
            StatementView.Columns c = new StatementView.Columns(true, false, false, null);
            ham.citybuildersim.Formats.Unit unit = ham.citybuildersim.SectorStatements.unit(t);
            List<String> out = new ArrayList<>();
            for (ham.citybuildersim.SectorStatements.Row r : t.rows()) {
                if (all || r.shown() && !StatementView.nil(r, t, c, unit)) out.add(r.id());
            }
            return out;
        });
    }

    /* ----- the central bank's Its books, Picture | Statement (UX22) ----- */

    /** Its books' three parts as the jump chips land on them, the words of the chips over the Picture and over the Statement, and the keys of the three "lines at nothing". */
    public static final String CB_PROFIT_PART = CentralBankScreen.PROFIT_PART, CB_SHEET_PART = CentralBankScreen.SHEET_PART, CB_MONEY_PART = CentralBankScreen.MONEY_PART;
    public static final List<String> CB_PICTURE_JUMPS = List.of(CentralBankScreen.PICTURE_JUMPS), CB_STATEMENT_JUMPS = List.of(CentralBankScreen.STATEMENT_JUMPS);
    public static final List<String> CB_NILS = List.of(CentralBankScreen.NIL_INCOME, CentralBankScreen.NIL_SHEET, CentralBankScreen.NIL_MONEY);

    /** The page an old name of the central bank's (Income, Balance sheet, Money) is on, and the part of Its books a door by that name lands on (null for a name that is none of the three). */
    public static String cbPageOf(String name) { return CentralBankScreen.pageNamed(name); }
    public static String cbPartOf(String name) { return CentralBankScreen.partOf(name); }

    /** Which part of the central bank's Its books the jump chips have lit. */
    public String centralPartLit() throws Exception { return FollowBench.fx(() -> frame.ui.bankScreen.central.booksPart); }

    /** Whether one of the central bank's statements' "lines at nothing" is open (its key in the screen's open set). */
    public boolean centralNilOpen(String key) throws Exception { return FollowBench.fx(() -> frame.ui.bankScreen.central.openLines.contains(key)); }

    /** One of the central bank's three statements - 0 its income, 1 its sheet, 2 its money - as its page passes it to the view. */
    public ham.citybuildersim.SectorStatements.Table centralTable(int which) throws Exception {
        return FollowBench.fx(() -> {
            ham.citybuildersim.CentralBank cb = g.getCentralBank();
            return which == 0 ? ham.citybuildersim.CentralBankStatements.income(cb, g.getForeignAccounts().getVaultInterest())
                    : which == 1 ? ham.citybuildersim.CentralBankStatements.sheet(cb, g.getDebtManager().centralBankMarketValue(), g.getDebtManager().centralBankMarkGain())
                    : ham.citybuildersim.CentralBankStatements.money(cb);
        });
    }

    /**
     * The id of every row of one of the central bank's statements (0 income, 1 sheet, 2 money) that the statement keeps - StatementView.nil() reads each
     * against the comparison column the statement always has - or, with `all`, of every row of the table.
     */
    public List<String> centralRows(int which, boolean all) throws Exception {
        ham.citybuildersim.SectorStatements.Table t = centralTable(which);
        return FollowBench.fx(() -> {
            StatementView.Columns c = new StatementView.Columns(true, false, false, null);
            ham.citybuildersim.Formats.Unit unit = ham.citybuildersim.SectorStatements.unit(t);
            List<String> out = new ArrayList<>();
            for (ham.citybuildersim.SectorStatements.Row r : t.rows()) {
                if (all || r.shown() && !StatementView.nil(r, t, c, unit)) out.add(r.id());
            }
            return out;
        });
    }

    /** A figure as the statement writes it, in the one unit the table's largest needs: what a drawn row says. */
    public static String figure(ham.citybuildersim.SectorStatements.Table t, double thousands) {
        return StatementView.figure(thousands, ham.citybuildersim.SectorStatements.unit(t));
    }

    /** A node of the first Sankey on the page tapped, as a click on it would; false with no Sankey there. */
    public boolean tapSankey(String key) throws Exception {
        boolean[] done = {false};
        act(() -> every(frame.ui.frame.sheet, n -> {
            if (done[0] || !(n instanceof SankeyPane p)) return;
            done[0] = true;
            KeptBench.sankeyClick(p, key, 1);
        }));
        return done[0];
    }

    /* ----- the Bank's switch and the bond market (UX22) ----- */

    /** The switch's three places, in its order, and the dock the bond market shows a bond's book under. */
    public static final List<String> PLACES = List.of(BankScreen.PLACES);
    public static final String COMMERCIAL = BankScreen.COMMERCIAL, CENTRAL = BankScreen.CENTRAL, BONDS = BankScreen.BONDS, BOND_DOCK = FinancesScreen.BOND_DOCK;

    /** What the tab is on when it is first opened, the rail's way: the screen's own start. */
    public String tabOpensOn() throws Exception { return FollowBench.fx(() -> new BankScreen(frame.ui).side); }

    /** A place of the Bank's switch pressed by its name; false with none. */
    public boolean pickPlace(String name) throws Exception {
        boolean[] done = {false};
        act(() -> every(frame.ui.frame.sheet, n -> {
            if (done[0] || !(n instanceof Button k) || !name.equals(k.getText())) return;
            done[0] = true;
            k.fire();
        }));
        return done[0];
    }

    /** A bond picked from the bond market, as a click on its row would (the page redraws). */
    public void pickBond(int id) throws Exception { act(() -> frame.ui.financesScreen.openBondBook(id)); }

    /** The bond picked put back, as the book's close mark does: none picked, nothing asked for. */
    public void closeBook() throws Exception { act(() -> frame.ui.financesScreen.closeBondBook()); }

    /** What the bond market's box was asked for, as the page holds it. */
    public String asked() throws Exception { return FollowBench.fx(() -> frame.ui.financesScreen.bondAsked); }

    /** The Finances hub opened. */
    public void hub() throws Exception { act(() -> frame.ui.financesScreen.open(null, null, null)); }

    /** The page whose cards are docked beside the panel, or null with none on show. */
    public String docked() throws Exception { return FollowBench.fx(() -> frame.ui.frame.dock.showing() ? frame.ui.frame.dock.page() : null); }

    /** Every word of the docked cards. */
    public List<String> dockedWords() throws Exception {
        return FollowBench.fx(() -> {
            List<String> out = new ArrayList<>();
            if (frame.ui.frame.dock.showing()) every(frame.ui.frame.dock.box, n -> { if (n instanceof Labeled l && l.getText() != null && !l.getText().isBlank()) out.add(l.getText()); });
            return out;
        });
    }

    /** The businesses with a bond out, largest first as the market lists them, and every bond by the name its row has. */
    public List<String> issuers() {
        List<String> out = new ArrayList<>();
        for (ham.citybuildersim.BondMarket.Issuer is : g.getBondMarket().byIssuer()) out.add(is.issuer());
        return out;
    }

    public List<String> bondNames() {
        List<String> out = new ArrayList<>();
        for (ham.citybuildersim.CorporateBond bond : g.getBondMarket().getBonds()) out.add(FinanceSheets.bondName(bond));
        return out;
    }

    /** The bond that is owed most, by its number, and its name as its book's title says it. */
    public int largestBond() {
        ham.citybuildersim.CorporateBond most = null;
        for (ham.citybuildersim.CorporateBond bond : g.getBondMarket().getBonds()) if (most == null || bond.face() > most.face()) most = bond;
        return most.id();
    }

    public String bondTitle(int id) { return FinanceSheets.bondName(g.getBondMarket().bond(id)).toUpperCase(java.util.Locale.ROOT); }

    /* ----- the commercial bank's Overview and Lending (UX22) ----- */

    /** The verdict's chip and the gauge's figure, as the page says them. */
    public static String stanceWord(ham.citybuildersim.Bank bank) { return BankScreen.stanceWord(bank); }

    /** The Mix option in Policy, under the regime and anchor now in force. */
    public String mixWords() throws Exception {
        return FollowBench.fx(() -> frame.ui.policyScreen.aimSays(ham.citybuildersim.DebtManager.Aim.MIX));
    }

    public static String capital(ham.citybuildersim.Bank bank) { return BankScreen.capitalFigure(bank); }

    /** A spread over prime as a borrower's row says it: "+2.06 pts". */
    public static String pts(double spread) { return BankScreen.pts(spread); }

    /** The most borrowers the panel lists one by one, and how a leverage reads in a row. */
    public static final int BORROWERS_LISTED = BankScreen.BORROWERS_LISTED;
    public static final String OVERVIEW_DOCK = BankScreen.OVERVIEW_DOCK, LENDING_DOCK = BankScreen.LENDING_DOCK, CREDIT_TITLE = BankScreen.CREDIT_TITLE;

    /** The sectors' names, in the order Lending's rows are drawn in: a row is a box with a click, its second child the name over what it says. */
    public List<String> borrowerRows() throws Exception {
        return FollowBench.fx(() -> {
            List<String> out = new ArrayList<>();
            every(frame.ui.frame.sheet, n -> { String key = rowKey(n); if (key != null) out.add(key); });
            return out;
        });
    }

    /** The key of the borrower a node is the row of, or null for any other node. */
    private static String rowKey(Node n) {
        return n instanceof javafx.scene.layout.HBox h && h.getOnMouseClicked() != null && h.getChildren().size() == 5
                && h.getChildren().get(1) instanceof javafx.scene.layout.VBox who && !who.getChildren().isEmpty()
                && who.getChildren().get(0) instanceof Labeled l ? l.getText() : null;
    }

    private Node rowOf(String key) {
        Node[] at = {null};
        every(frame.ui.frame.sheet, n -> { if (at[0] == null && key.equals(rowKey(n))) at[0] = n; });
        return at[0];
    }

    /** Every word of one borrower's row, in order; empty with none. */
    public List<String> borrowerRow(String key) throws Exception {
        return FollowBench.fx(() -> {
            List<String> out = new ArrayList<>();
            Node row = rowOf(key);
            if (row != null) every(row, n -> { if (n instanceof Labeled l && l.getText() != null && !l.getText().isBlank()) out.add(l.getText()); });
            return out;
        });
    }

    /** The borrower picked on Lending forgotten: the worst is the one docked again. */
    public void unpick() throws Exception { act(() -> frame.ui.bankScreen.borrowerPicked = null); }

    /** A borrower's row pressed; false with none. */
    public boolean pressBorrower(String key) throws Exception {
        boolean[] done = {false};
        act(() -> {
            Node row = rowOf(key);
            if (row == null) return;
            Bounds box = row.getLayoutBounds();
            javafx.event.Event.fireEvent(row, new MouseEvent(MouseEvent.MOUSE_CLICKED, box.getCenterX(), box.getCenterY(), 0, 0, MouseButton.PRIMARY, 1,
                    false, false, false, false, false, false, false, true, false, true, null));
            done[0] = true;
        });
        return done[0];
    }

    /**
     * A borrower's leverage bar as it is laid: where its two lines stand and where its fill ends, each as a share of the bar's track
     * ({the watch line, the default point, the fill}); null with no bar there.
     */
    public double[] leverageBar(String key) throws Exception {
        return FollowBench.fx(() -> {
            Node row = rowOf(key);
            Pieces.SegmentBar[] bar = {null};
            if (row != null) every(row, n -> { if (bar[0] == null && n instanceof Pieces.SegmentBar s) bar[0] = s; });
            if (bar[0] == null || bar[0].getChildren().size() < 5) return null;
            bar[0].applyCss();
            bar[0].layout();
            List<Node> kids = bar[0].getChildren();
            double track = ((javafx.scene.layout.Region) kids.get(0)).getWidth();
            javafx.scene.layout.Region watch = (javafx.scene.layout.Region) kids.get(kids.size() - 2), point = (javafx.scene.layout.Region) kids.get(kids.size() - 1),
                    fill = (javafx.scene.layout.Region) kids.get(1);
            return new double[] {(watch.getLayoutX() + watch.getWidth() / 2) / track, (point.getLayoutX() + point.getWidth() / 2) / track, fill.getWidth() / track};
        });
    }

    /** A door of the Overview's six pressed, by its page's name: the card whose second row says it, and has the click; false with none. */
    public boolean pressDoor(String page) throws Exception {
        boolean[] done = {false};
        act(() -> {
            Node[] at = {null};
            every(frame.ui.frame.sheet, n -> {
                if (at[0] == null && n instanceof javafx.scene.layout.VBox v && v.getOnMouseClicked() != null && v.getChildren().size() > 1
                        && v.getChildren().get(1) instanceof Labeled l && page.equals(l.getText())) at[0] = v;
            });
            if (at[0] == null) return;
            Bounds box = at[0].getLayoutBounds();
            javafx.event.Event.fireEvent(at[0], new MouseEvent(MouseEvent.MOUSE_CLICKED, box.getCenterX(), box.getCenterY(), 0, 0, MouseButton.PRIMARY, 1,
                    false, false, false, false, false, false, false, true, false, true, null));
            done[0] = true;
        });
        return done[0];
    }

    /** What the page on show asks the map to light (MapCards.pageSet()), or null with nothing. */
    public ham.citybuildersim.MapBuildings.Lit pageSet() throws Exception { return FollowBench.fx(() -> frame.ui.frame.cards.pageSet()); }

    /** What the map has lit now (MapCards.lit()), or null with nothing. */
    public ham.citybuildersim.MapBuildings.Lit lit() throws Exception { return FollowBench.fx(() -> frame.ui.frame.cards.lit()); }

    /** Every word of the map's legend, in order; empty while it is not shown. */
    public List<String> legendWords() throws Exception {
        return FollowBench.fx(() -> {
            List<String> out = new ArrayList<>();
            if (PagePictures.shown(frame.ui.frame.cards.legend)) {
                every(frame.ui.frame.cards.legend, n -> { if (n instanceof Labeled l && l.getText() != null && !l.getText().isBlank()) out.add(l.getText()); });
            }
            return out;
        });
    }

    /** Every word of the page under the Bank's switch, in order: its figures, its chips and its cards, without the head and the switch's own three names. */
    public List<String> pageWords() throws Exception {
        return FollowBench.fx(() -> {
            List<String> out = new ArrayList<>();
            boolean[] below = {false};
            every(frame.ui.frame.sheet, n -> {
                if (!(n instanceof Labeled l) || l.getText() == null || l.getText().isBlank()) return;
                if (below[0]) out.add(l.getText());
                else below[0] = n instanceof Button && BankScreen.PLACES[BankScreen.PLACES.length - 1].equals(l.getText());
            });
            return out;
        });
    }

    /** Where a dial's card stands against its page's window, for a failing check to say: the card's top, the window's top and bottom (scene px) and how far it is scrolled. */
    public String dialWhere(String key) throws Exception {
        return FollowBench.fx(() -> {
            Node card = frame.ui.bankScreen.targets.get(key);
            ScrollPane sp = frame.ui.bankScreen.body;
            if (card == null || sp == null || card.getScene() == null) return "no card on show";
            Bounds c = card.localToScene(card.getLayoutBounds()), v = sp.localToScene(sp.getLayoutBounds());
            return String.format("card top %.0f, window %.0f to %.0f, scrolled %.3f", c.getMinY(), v.getMinY(), v.getMaxY(), sp.getVvalue());
        });
    }

    private FinancesBench desk;

    /** The tables, boxes and figures of the page on show read as Finances' were: FinancesBench over this bench's own window (the bond market's, UX22). */
    public FinancesBench desk() throws Exception {
        if (desk == null) desk = new FinancesBench(frame, g);
        return desk;
    }


    /** The lines of the page that have an "Open wide" beside them. */
    public List<String> wideLines() throws Exception {
        return FollowBench.fx(() -> {
            List<String> out = new ArrayList<>();
            for (Label l : wideButtons()) out.add(lineOf(l));
            return out;
        });
    }

    /** The "Open wide" beside a line pressed; false with no such line. */
    public boolean openWide(String line) throws Exception {
        boolean[] done = {false};
        act(() -> {
            for (Label l : wideButtons()) {
                if (done[0] || !lineOf(l).equals(line)) continue;
                done[0] = true;
                FrameBench.click(l.getParent());
            }
        });
        return done[0];
    }

    private List<Label> wideButtons() {
        List<Label> out = new ArrayList<>();
        every(PagePictures.pageScroller(frame.ui.frame.sheet), n -> { if (n instanceof Label l && PanelPieces.OPEN_WIDE.equals(l.getText()) && l.getParent().getOnMouseClicked() != null) out.add(l); });
        return out;
    }

    /** The first words of the row an "Open wide" is in. */
    private static String lineOf(Label button) {
        String[] out = {""};
        every(button.getParent().getParent(), n -> { if (out[0].isEmpty() && n instanceof Labeled l && l.getText() != null && !l.getText().isBlank()) out[0] = l.getText(); });
        return out[0];
    }

    /** Every fold of the Bank and of Trade shut. */
    public void shutFolds() throws Exception {
        act(() -> {
            frame.ui.bankScreen.openLines.clear();
            frame.ui.tradeScreen.openLines.clear();
        });
    }

    /**
     * The doors of the map's card of a nation, the row the card puts under its grid (MapView.nationDoors()), and its door to the nation's
     * trade pressed there; false with no such door. The bench has no globe, and with none the card hides before it is filled.
     */
    public boolean mapDoor(int nation) throws Exception {
        Node[] doors = new Node[1];
        act(() -> doors[0] = frame.ui.landScreen.mapView().nationDoors(nation, frame.ui.game.getNations().iso3(nation)));
        return pressIn(() -> doors[0], "Its trade with us");
    }

    /** A statement's line pressed by its label: the row that opens (Statement.bookLine()), not a key or a legend that says the same words; false with none. */
    public boolean pressLine(String label) throws Exception {
        boolean[] done = {false};
        act(() -> {
            Node[] at = {null};
            every(frame.ui.frame.sheet, n -> {
                if (at[0] == null && n instanceof Labeled l && label.equals(l.getText()) && l.getParent() != null && l.getParent().getOnMouseClicked() != null) at[0] = l.getParent();
            });
            if (at[0] == null) return;
            Bounds box = at[0].getLayoutBounds();
            javafx.event.Event.fireEvent(at[0], new MouseEvent(MouseEvent.MOUSE_CLICKED, box.getCenterX(), box.getCenterY(), 0, 0, MouseButton.PRIMARY, 1,
                    false, false, false, false, false, false, false, true, false, true, null));
            done[0] = true;
        });
        return done[0];
    }

    /** Where a card's slider marks what the rule wants (its "rule" mark), as a value of the dial; NaN with no such mark. */
    public double ruleMark(String card) throws Exception {
        return FollowBench.fx(() -> {
            double[] at = {Double.NaN};
            every(frame.ui.bankScreen.targets.get(card), n -> { if (n instanceof Ladder.Marks m && Double.isNaN(at[0])) at[0] = m.markedAt("rule"); });
            return at[0];
        });
    }

    /** Whether the exchange is on buying. */
    public boolean buying() throws Exception { return FollowBench.fx(() -> frame.ui.tradeScreen.tradeBuying); }

    /** The Trade labels on their own, including cases the young city need not have reached. */
    public static void tradeReadings(java.util.function.BiConsumer<String, Boolean> check) {
        TradeScreen.Gauge thin = new TradeScreen.Gauge("4 months", "thin", Palette.WARN, 4 / TradeScreen.COVER_SCALE, false);
        TradeScreen.Gauge run = new TradeScreen.Gauge("10%", "a run likely", Palette.BAD, .05, false);
        TradeScreen.Gauge fixed = new TradeScreen.Gauge("held fixed", "pinned", Palette.TEXT_MUTED, 0, true);
        check.accept("WRD1-C 5 import cover keeps the warning and both limits", thin.heading("IMPORT COVER", TradeScreen.COVER_LIMITS)
                .equals(String.format("IMPORT COVER · thin\nLimits %.0f, %.0f months", ForeignAccounts.THIN_COVER, ForeignAccounts.COMFORTABLE_COVER)));
        check.accept("WRD1-C 5 a likely run keeps the deposit warning and limit", run.heading("FOREIGN DEPOSIT COVER", TradeScreen.BACKING_LIMIT)
                .equals(String.format("FOREIGN DEPOSIT COVER · a run likely\nRun risk <%.0f%%", CapitalFlows.PANIC_BACKING * 100)));
        check.accept("WRD1-C 5 parity limits remain visible at a fixed rate", fixed.heading("FROM PARITY", TradeScreen.PARITY_LIMITS)
                .equals(String.format("FROM PARITY\nLimits %.0f%%, %.0f%%", ForeignAccounts.PARITY_WATCH * 100, ForeignAccounts.PARITY_FAR * 100)));

        String orders = TradeScreen.foreignBondOrders().getText();
        check.accept("WRD1-C 6 foreign bond orders account for losses and country risk",
                orders.contains("yields after expected losses do not exceed the world rate plus the country risk premium"));
        check.accept("WRD1-C 6 bids below target, offers above target and a zero target during a run",
                orders.contains("bid below target holdings and offer to sell any excess") && orders.contains("target is zero during a run"));
        check.accept("WRD1-C 7 empty goods leave borrowing and repayments open", TradeScreen.emptyTrade(true).getText().equals("No imports or exports"));
        check.accept("WRD1-C 7 a pending month reports only what is recorded", TradeScreen.emptyTrade(false).getText().equals("No imports or exports recorded yet"));

        ForeignAccounts fx = new ForeignAccounts();
        fx.forgiveDebt(2_000);
        fx.takeForeignDebt(10_000, 1.5);
        List<String> key = words(TradeScreen.claimBar(50_000, fx.getForeignDebt(), 1_000, 4_000, 30_000));
        List<String> rows = words(TradeScreen.claimsGrid(fx, 1_000, 4_000));
        List<String> claims = List.of("City debt abroad", "Withdrawable foreign deposits", "Local wholesale bank debt");
        check.accept("WRD1-C 24 reserve key and claim rows name all three deductions", key.containsAll(claims) && key.contains("Net reserves") && rows.containsAll(claims));
        check.accept("WRD1-C 24 the treasury deducts city debt and net reserves also deduct deposits and wholesale debt",
                rows.contains("Treasury position is reserves less city debt abroad. Net reserves also deduct withdrawable foreign deposits and local wholesale bank debt."));
        check.accept("WRD1-C 24 claims and defaults retain the amounts and due dates", rows.containsAll(List.of(
                Money.money(fx.getForeignDebt()), Money.money(1_000), Money.money(4_000), "At maturity", "On demand", "One-year term",
                "Defaulted foreign debt since founding", Money.money(fx.getRepudiated()))));
    }

    /** The text actually installed on the shock card's (i), in the page on screen. */
    public String tradeThresholds() throws Exception {
        return FollowBench.fx(() -> {
            StringBuilder text = new StringBuilder();
            every(frame.ui.frame.sheet, n -> {
                javafx.scene.control.Tooltip tip = Kept.tipOf(n);
                if (tip != null && tip.getText().startsWith("Import cover")) text.append(tip.getText());
            });
            return text.toString();
        });
    }

    /** The exchange's own toggle pressed, to buy or to sell. */
    public void exchangeOn(boolean buy) throws Exception {
        if (!pageChip(buy ? "Buy reserves" : "Sell reserves")) throw new IllegalStateException("no toggle");
    }

    /** What the Overview's four figures say in the panel, as the model has them (UX22; five over every page until then). */
    public List<String[]> tradeFigures() throws Exception {
        return FollowBench.fx(() -> {
            ham.citybuildersim.ForeignAccounts fx = g.getForeignAccounts();
            TradeScreen t = frame.ui.tradeScreen;
            return List.of(new String[] {"SOLD ABROAD", t.d(fx.getExports())}, new String[] {"BOUGHT ABROAD", t.d(fx.tradeImports())},
                    new String[] {"BALANCE", t.signedD(fx.balance())}, new String[] {"EXCHANGE RATE", Money.write(Money.fxRate(fx.getRate()))});
        });
    }

    /** ...and the vault page's four (UX22): what it holds, what it must pay for, the $, what can leave. */
    public List<String[]> vaultFigures() throws Exception {
        return FollowBench.fx(() -> {
            ham.citybuildersim.ForeignAccounts fx = g.getForeignAccounts();
            TradeScreen t = frame.ui.tradeScreen;
            return List.of(new String[] {"THE VAULT", Money.usd(fx.getReservesUsd())}, new String[] {"IMPORTS", t.d(fx.monthlyImports())},
                    new String[] {"EXCHANGE RATE", Money.write(Money.fxRate(fx.getRate()))}, new String[] {"CAN LEAVE", t.d(g.getCapitalFlows().getStock())});
        });
    }

    /** A button or chip of the cards docked beside the panel pressed, by the start of its words; false with none. */
    public boolean pressDocked(String starts) throws Exception { return pressIn(() -> frame.ui.frame.dock.box, starts); }

    /** The verdict as the screen words it: its headline, its tag and its colour ("" for none). */
    public String[] verdictWords() throws Exception {
        return FollowBench.fx(() -> {
            TradeScreen.Verdict v = frame.ui.tradeScreen.verdict(TradeScreen.VAULT.equals(frame.ui.tradeScreen.tradePage));
            return new String[] {v.head(), v.tag(), v.tone() == null ? "" : v.tone()};
        });
    }

    /** The three gauges of Trade's verdict as the screen reads them, cover first: {reading, verdict word, colour} each (UX22). */
    public List<String[]> gauges() throws Exception {
        return FollowBench.fx(() -> {
            TradeScreen t = frame.ui.tradeScreen;
            List<String[]> out = new ArrayList<>();
            for (TradeScreen.Gauge x : List.of(t.cover(), t.backing(), t.parity())) {
                out.add(new String[] {x.reading(), x.chip() == null ? "" : x.chip(), x.chipTone() == null ? "" : x.chipTone()});
            }
            return out;
        });
    }

    /** Local money as Trade writes it, plain and signed ("$76.0B", "+$76.0B"). */
    public String tradeD(double thousands) throws Exception { return FollowBench.fx(() -> frame.ui.tradeScreen.d(thousands)); }
    public String tradeSigned(double thousands) throws Exception { return FollowBench.fx(() -> frame.ui.tradeScreen.signedD(thousands)); }

    /**
     * A button or chip of the floor under the vault pressed, by the start of its words: on the card docked beside the panel, or on the
     * card of the wide page's column (the one that holds "Keep the floor"); false with none.
     */
    public boolean pressFloor(String starts) throws Exception {
        boolean[] done = {false};
        // A chip of the card is a Button (chipStrip) and fires; the buttons that are regions are pressed as a click on them is.
        act(() -> every(floorCard(), n -> {
            if (!done[0] && n instanceof Button k && k.getText() != null && k.getText().startsWith(starts)) {
                done[0] = true;
                k.fire();
            }
        }));
        return done[0] || pressIn(this::floorCard, starts);
    }

    /** The card of the floor under the vault: the one docked beside the panel, or the wide page's own (the card that holds "Keep the floor"). */
    private Node floorCard() {
        if (frame.ui.frame.dock.showing()) return frame.ui.frame.dock.box;
        Node[] head = {null};
        every(frame.ui.frame.sheet, n -> { if (head[0] == null && n instanceof Labeled l && "A FLOOR UNDER THE VAULT".equals(l.getText())) head[0] = l; });
        for (Node up = head[0]; up != null; up = up.getParent()) {
            boolean[] has = {false};
            every(up, n -> { if (n instanceof Labeled l && l.getText() != null && l.getText().startsWith("Keep the floor")) has[0] = true; });
            if (has[0]) return up;
        }
        return frame.ui.frame.sheet;
    }

    /** Trade's cards and docks, as the vault page and the Overview key them. */
    public static final String RATE_CARD = TradeScreen.RATE_CARD, FLOOR_DOCK = TradeScreen.FLOOR_DOCK, TRADE_DOCK = TradeScreen.OVERVIEW_DOCK,
            STATEMENT_CARD = TradeScreen.STATEMENT_CARD, CURRENCY_DIAL = CentralDials.CURRENCY;

    /** A nation's figures as the strip has them, {label, figure}, of the map card's rows; and a row to give it. */
    public static List<String[]> nationFigures(List<ham.citybuildersim.NationsMap.Row> rows) {
        List<String[]> out = new ArrayList<>();
        for (PanelPieces.Figure f : PartnersPage.figuresOf(rows)) out.add(new String[] {f.label(), f.value()});
        return out;
    }

    /** The bands the river can have, and what is wrong with it drawn in the panel with every one of them, all but the first two px tall. */
    public static final List<String> RIVER_IN = List.of("Sold abroad", "Income from abroad, net", "Capital in", "The month's deficit"),
            RIVER_OUT = List.of("Bought abroad", "Paid abroad, net", "Capital out", "The month's surplus");

    /** The bands of the river as it stands: {the in side's, the out side's}, read off TradeRiver's Sankey (UX24). */
    public List<List<String>> riverBands() throws Exception {
        return FollowBench.fx(() -> {
            ham.citybuildersim.Sankey r = ham.citybuildersim.TradeRiver.of(frame.ui.game.getForeignAccounts(), frame.ui.game.getTradeByGood());
            return List.of(ham.citybuildersim.TradeRiver.side(r, true), ham.citybuildersim.TradeRiver.side(r, false));
        });
    }

    /** What is wrong with the river drawn in the panel with all eight of its bands, all but the first two a hair tall (UX24: on the drawer). */
    public List<String> riverFaults() throws Exception {
        return FollowBench.fx(() -> {
            ham.citybuildersim.Sankey.Builder s = ham.citybuildersim.Sankey.builder(ham.citybuildersim.Sankey.Unit.MONEY)
                    .style(ham.citybuildersim.Sankey.Style.PANEL.withHeads(ham.citybuildersim.TradeRiver.HEADS));
            s.node(ham.citybuildersim.TradeRiver.MONTH, "The month", 1, "TEXT_LABEL", ham.citybuildersim.Sankey.Icon.CITY, null, false, null);
            for (String n : RIVER_IN) {
                s.node(n, n, 0, "MONEY", ham.citybuildersim.Sankey.Icon.COIN, null, n.equals(ham.citybuildersim.TradeRiver.DEFICIT), null);
                s.flow(n, ham.citybuildersim.TradeRiver.MONTH, n.equals(RIVER_IN.get(0)) ? 123_456_000 : 23_456);
            }
            for (String n : RIVER_OUT) {
                s.node(n, n, 2, "MONEY", ham.citybuildersim.Sankey.Icon.COIN, null, n.equals(ham.citybuildersim.TradeRiver.SURPLUS), null);
                s.flow(ham.citybuildersim.TradeRiver.MONTH, n, n.equals(RIVER_OUT.get(0)) ? 123_456_000 : 23_456);
            }
            Parent river = SankeyPane.of(s.build(), SankeyPane.PANEL, SankeyPane.TALL, null);
            new javafx.scene.Scene(new javafx.scene.Group(river));
            river.applyCss();
            river.autosize();
            river.layout();
            List<Text> texts = new ArrayList<>();
            every(river, n -> { if (n instanceof Text t && t.getText() != null && !t.getText().isBlank() && t.isVisible()) texts.add(t); });
            List<String> faults = new ArrayList<>();
            over(texts, faults);
            return faults;
        });
    }


    /* ----- What we trade, by partner (UX22, mockup 19) ----- */

    /** What we trade's Sankey draws the month (the chip's Month) rather than the year. */
    public boolean tradeMonth() throws Exception { return FollowBench.fx(() -> frame.ui.tradeScreen.openLines.contains(TradeScreen.GOODS_MONTH)); }

    /** The panel's Partners table: the grid whose first heading is `first` ("nation" on the table, "good" on a nation's page) and whose second is "exports"; null with none. */
    private GridPane partnersTable(String first) {
        GridPane[] found = {null};
        every(frame.ui.frame.sheet, n -> {
            if (found[0] != null || !(n instanceof GridPane g)) return;
            boolean head = false, figures = false;
            for (Node c : g.getChildren()) {
                if (c instanceof Label l && GridPane.getRowIndex(c) != null && GridPane.getRowIndex(c) == 0) {
                    head |= first.equals(l.getText());
                    figures |= "exports".equals(l.getText());
                }
            }
            if (head && figures) found[0] = g;
        });
        return found[0];
    }

    /** The widest figure of the panel's Partners table, px: what its figure columns must be at the least (the cells' own widths, as laid out). */
    public double partnersFigureWidth(String first) throws Exception {
        return FollowBench.fx(() -> {
            GridPane g = partnersTable(first);
            double widest = 0;
            if (g != null) for (Node c : g.getChildren()) {
                if (c instanceof Label l && GridPane.getColumnIndex(c) != null && GridPane.getColumnIndex(c) > 0 && GridPane.getRowIndex(c) != null && GridPane.getRowIndex(c) > 0) widest = Math.max(widest, l.prefWidth(-1));
            }
            return widest;
        });
    }

    /**
     * What is wrong with the columns of the panel's Partners table (the grid under the head `first`): a cell standing over the one beside it in its row, or a
     * figure whose right edge is not its column's (a column narrower than its widest figure puts the figure over its neighbour or pushes it out of line).
     */
    public List<String> partnersColumnFaults(String first) throws Exception {
        return FollowBench.fx(() -> columnFaults(first));
    }

    /**
     * ...with the first figure of the table's first row written in `words` for the length of the call, and the table laid out again: what the fit is worth (a fault too if the words are not wider than `wider` px).
     * The city's money is written short (a figure is "D$376.4B"), so no real figure outgrows the 76 px the columns were held to; this one does.
     */
    public List<String> partnersColumnFaultsWith(String first, String words, double wider) throws Exception {
        return FollowBench.fx(() -> {
            GridPane g = partnersTable(first);
            Label cell = null;
            if (g != null) for (Node c : g.getChildren()) {
                if (cell == null && c instanceof Label l && GridPane.getRowIndex(c) != null && GridPane.getRowIndex(c) == 1 && GridPane.getColumnIndex(c) != null && GridPane.getColumnIndex(c) == 1) cell = l;
            }
            if (cell == null) return List.of("no figure in the table's first row");
            String was = cell.getText();
            cell.setText(words);
            relayout();
            List<String> out = columnFaults(first);
            if (cell.prefWidth(-1) <= wider) out.add("the figure is " + Math.round(cell.prefWidth(-1)) + " px, not wider than " + Math.round(wider));
            cell.setText(was);
            relayout();
            return out;
        });
    }

    private void relayout() {
        Parent root = (Parent) frame.ui.frame.sheet;
        root.applyCss();
        root.layout();
    }

    private List<String> columnFaults(String first) {
        {
            List<String> out = new ArrayList<>();
            GridPane g = partnersTable(first);
            if (g == null) {
                out.add("no table with the head \"" + first + "\"");
                return out;
            }
            java.util.Map<Integer, java.util.Map<Integer, Bounds>> at = new java.util.TreeMap<>(), ink = new java.util.TreeMap<>();
            for (Node c : g.getChildren()) {
                if (!(c instanceof Label l) || l.getText() == null || GridPane.getRowIndex(c) == null || GridPane.getColumnIndex(c) == null) continue;
                at.computeIfAbsent(GridPane.getRowIndex(c), k -> new java.util.TreeMap<>()).put(GridPane.getColumnIndex(c), l.localToScene(l.getLayoutBounds()));
                ink.computeIfAbsent(GridPane.getRowIndex(c), k -> new java.util.TreeMap<>()).put(GridPane.getColumnIndex(c), inkOf(l));
            }
            java.util.Map<Integer, Double> edge = new java.util.TreeMap<>();
            for (java.util.Map.Entry<Integer, java.util.Map<Integer, Bounds>> row : at.entrySet()) {
                java.util.Map<Integer, Bounds> cells = row.getValue();
                for (java.util.Map.Entry<Integer, Bounds> cell : cells.entrySet()) {
                    Bounds mine = ink.get(row.getKey()).get(cell.getKey()), next = ink.get(row.getKey()).get(cell.getKey() + 1);
                    if (next != null && next.getMinX() - mine.getMaxX() < COLUMN_GAP) out.add("row " + row.getKey() + ": column " + cell.getKey() + (mine.getMaxX() > next.getMinX() ? " runs over" : " stands " + Math.round(next.getMinX() - mine.getMaxX()) + " px from") + " column " + (cell.getKey() + 1));
                    if (cell.getKey() > 0) {
                        double right = edge.computeIfAbsent(cell.getKey(), k -> cell.getValue().getMaxX());
                        if (Math.abs(cell.getValue().getMaxX() - right) > 1.5) out.add("row " + row.getKey() + ": column " + cell.getKey() + " ends " + Math.round(cell.getValue().getMaxX() - right) + " px from its column's edge");
                    }
                }
            }
            return out;
        }
    }

    /** Where a label's words are drawn, in the scene: its skin's Text, or the label itself before it has one. */
    private static Bounds inkOf(Label l) {
        for (Node c : l.getChildrenUnmodifiable()) if (c instanceof Text t && t.getText() != null && !t.getText().isEmpty()) return t.localToScene(t.getLayoutBounds());
        return l.localToScene(l.getLayoutBounds());
    }

    /** The names on the page's Sankeys that wrap to a second line (SankeyPane's label box is two lines, a name over a figure: a wrapped name cuts the figure under it). */
    public List<String> sankeyWraps() throws Exception {
        return FollowBench.fx(() -> {
            List<String> out = new ArrayList<>();
            every(frame.ui.frame.sheet, n -> {
                if (!(n instanceof SankeyPane pane)) return;
                every(pane, t -> {
                    if (!(t instanceof VBox tag) || tag.getChildren().size() != 2 || !(tag.getChildren().get(0) instanceof Label name) || !(tag.getChildren().get(1) instanceof Label figure)) return;
                    if (name.getText() != null && name.getHeight() > 1.5 * figure.getHeight()) out.add(name.getText());
                });
            });
            return out;
        });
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
    public static String rate(double v) { return Money.ratePct(v); }
    public static String money(double thousands) { return BankScreen.m(thousands); }
    public static String full(double thousands) { return BankScreen.mFull(thousands); }
    /** Lending's least count of homes a line says (BankScreen.SOME_HOMES). */
    public static final double SOME_HOMES = BankScreen.SOME_HOMES;
    /** A count of homes as Household money and Lending write it (PeopleScreen.homeCount). */
    public static String homeCount(double n) { return PeopleScreen.homeCount(n); }
    public static double quiet() { return UserInterface.STRIP_INFLATION_QUIET; }
    public static double over() { return UserInterface.STRIP_INFLATION_OVER_TARGET; }
    public static double falling() { return UserInterface.STRIP_DEFLATION_ALARM; }
    public static String hand(boolean rules) { return rules ? CentralDials.RULES : CentralDials.YOURS; }
    public static final String EXCHANGE = TradeScreen.EXCHANGE_CARD, COVER = TradeScreen.COVER, LEAVE = TradeScreen.LEAVE, DEBT = TradeScreen.DEBT,
            MONTH = "trade/" + TradeScreen.OVERVIEW, GOODS = "trade/" + TradeScreen.GOODS, PARTNERS = "trade/" + TradeScreen.PARTNERS,
            THE_RATE = "trade/" + TradeScreen.VAULT, RESERVES = "trade/" + TradeScreen.VAULT, VAULT = "trade/" + TradeScreen.VAULT;
    public static String you() { return CentralDials.YOU; }
    public static String rule() { return CentralDials.RULE; }

    /* ----- the central bank's Overview and its dials (UX22) ----- */

    /** The Overview's card of inflation and trust (a door lands on it), the dock the Overview and the dials dock under, and the dials' verdict, market's path and reform row. */
    public static final String INFLATION_CARD = CentralBankScreen.INFLATION_CARD, CENTRAL_DOCK = CentralBankScreen.OVERVIEW_DOCK, DIALS_DOCK = CentralDials.DOCK,
            VERDICT = CentralDials.VERDICT, EXPECT = CentralDials.EXPECT, REFORM = CentralDials.REFORM;

    /** The Overview's verdict as the screen words it: its headline, its tone, its tag and its sentence. */
    public String[] verdict() throws Exception {
        return FollowBench.fx(() -> {
            CentralBankScreen.Verdict v = frame.ui.bankScreen.central.verdict();
            return new String[] {v.head(), v.tone(), v.tag(), v.says()};
        });
    }

    /** The dials' verdict, the gap between the dial and its rule: headline, tone, tag and sentence. */
    public String[] dialsVerdict() throws Exception {
        return FollowBench.fx(() -> {
            CentralDials.Verdict v = frame.ui.bankScreen.central.dials.verdict();
            return new String[] {v.head(), v.tone(), v.tag(), v.says()};
        });
    }

    /** A reform factor's chip, and the formatters the cells and the previews are written with. */
    public static String factor(double f) { return CentralDials.factorWords(f); }
    public static String trust(double credibility) { return Money.trust(credibility); }
    public static String share1(double share) { return Money.share1(share); }
    public static String points(double spread) { return Money.points(spread); }
    public static String moved(double thousands) { return BankScreen.mv(thousands); }
    public static String unitPrice(double thousands) { return Money.unitPrice(thousands); }
    public static String fxRate(double rate) { return Money.fxRate(rate); }
    public static String expectWords(ham.citybuildersim.DebtManager l, double credibility) { return FinancesScreen.expectWords(l, credibility); }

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

    /** A node's ink, at `b` in the scene, past a side (left, right): words nearer it than INSET, other ink past it by more than EDGE. */
    static boolean pastSide(Node n, Bounds b, double left, double right) {
        double in = n instanceof Text ? INSET : -EDGE;
        return b.getMaxX() > right - in || b.getMinX() < left + in;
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
