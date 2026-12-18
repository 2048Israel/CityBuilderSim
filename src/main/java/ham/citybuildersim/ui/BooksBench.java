package ham.citybuildersim.ui;

import ham.citybuildersim.Game;
import ham.citybuildersim.SectorView;
import ham.citybuildersim.sectors.Construction;
import ham.citybuildersim.sectors.Retail;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.Region;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.util.ArrayList;
import java.util.List;

/**
 * The real window with a page in its panel, measured for BooksPanelCheck (UX10): what of the page lies past the panel, what
 * words are cut short, and what words lie over others.
 *
 * <p>WHY. UX1's audit of the Sectors and Government tabs found the same faults on page after page: a figure past its
 * card's edge, the leverage gauge's two labels printed one over the other, a pill over the column beside it, a name cut to
 * "Petrochemi…". A picture shows one page in one city, and these pages have many: each industry's Operations page is
 * drawn by a hand of its own. This measures every one of them, so the panel's width is held by a harness, not by whoever
 * looks at the pictures.
 *
 * <p>The window is SteadyBench's: the game's own, at 1920x1080, transparent and off the screen.
 */
public final class BooksBench {

    /** A zero securities book need not mean zero debt. Debt gains can even change the sign of the result. */
    public static void governmentReadings(java.util.function.BiConsumer<String, Boolean> check) {
        check.accept("WRD1-C 11 advances are outside the buyback book",
                GovernmentScreen.buybackLabel(0).equals("No debt eligible for buyback")
                && GovernmentScreen.buybackLabel(10).equals("Debt buyback"));
        var accounts = new ham.citybuildersim.NationalAccounts();
        String formula = "Budget balance = revenue − spending + debt gains − debt losses.";
        check.accept("WRD1-C 12 balanced means neither surplus nor deficit",
                GovernmentScreen.balanceName(accounts.getBalance()).equals("Balanced")
                && GovernmentScreen.balanceInfo(accounts.getBalance()).equals(formula));
        accounts.setCentralBankLines(0, 1);
        accounts.setDebtBooks(0, 2);
        check.accept("WRD1-C 12 a debt gain can turn a shortfall into a surplus",
                accounts.getTotalRevenue() < accounts.getTotalExpenses()
                && GovernmentScreen.balanceName(accounts.getBalance()).equals("Surplus")
                && GovernmentScreen.balanceInfo(accounts.getBalance()).startsWith(formula));
        accounts.setCentralBankLines(1, 0);
        accounts.setDebtExchangeGain(-4);
        check.accept("WRD1-C 12 a debt loss can outweigh net receipts",
                accounts.getTotalRevenue() > accounts.getTotalExpenses()
                && GovernmentScreen.balanceName(accounts.getBalance()).equals("Deficit")
                && GovernmentScreen.balanceInfo(accounts.getBalance()).startsWith(formula));
        check.accept("WRD1-C 18 a missing year differs from a year without revenue",
                GovernmentScreen.wealthWait(Double.NaN).equals(" · Band after 12 months")
                && GovernmentScreen.wealthWait(0).equals(" · No revenue")
                && GovernmentScreen.wealthWait(10).isEmpty());
        check.accept("WRD1-C 18 principal repayments this month",
                GovernmentScreen.principalHeading(0).endsWith("No principal repaid this month")
                && GovernmentScreen.principalHeading(1).equals("By debt type"));
        check.accept("WRD1-C 25 no increase at the caps, even with recipients",
                GovernmentScreen.transferLabel(null).equals("No transfer increase available")
                && GovernmentScreen.transferLabel("pensions").equals("Raise pensions by 5 points"));
    }

    /** Cases the stocked town need not reach, including a closed lender and a grocery sale with every shopper priced out. */
    public static void sectorReadings(java.util.function.BiConsumer<String, Boolean> check) {
        var builders = new Construction();
        String key = builders.key();
        var credit = new ham.citybuildersim.BusinessDebtManager();
        credit.setAssets(key, 500);
        double open = credit.projectLoanRoom(key, 100);
        credit.setLendingOpen(false);
        check.accept("WRD1-C 4 no borrowing ban even though the bank refuses the loan",
                open > 0 && !credit.isBorrowingBlocked(key) && !credit.isLendingOpen() && credit.projectLoanRoom(key, 100) == 0
                && SectorScreen.borrowingBan(credit, key).equals("None"));
        credit.setLendingOpen(true);
        credit.restoreCreditRecord(null, java.util.Map.of(key, 3));
        check.accept("WRD1-C 4 a borrowing ban states the remaining months",
                credit.isBorrowingBlocked(key) && credit.projectLoanRoom(key, 100) == 0
                && SectorScreen.borrowingBan(credit, key).equals("3 months left"));

        var kr = new ham.citybuildersim.Currency("krona", "kronor", "SEK", "kr", "SEK", true);
        ham.citybuildersim.Currency.using(kr, () -> {
            check.accept("WRD1-C 9 profit and loss as a percentage of revenue, omitted without revenue",
                    SectorScreen.marginCaption(5, 40).equals(" · Profit 12.5% of revenue")
                    && SectorScreen.marginCaption(-1, 40).equals(" · Loss 2.5% of revenue")
                    && SectorScreen.marginCaption(-1, 0).isEmpty());
            var money = SectorView.formOf(builders);
            check.accept("WRD1-C 9 Construction uses the local currency and goods retain their physical scale",
                    money == SectorView.Form.MONEY && SectorScreen.flowUnit(money).equals("kr")
                    && SectorScreen.flowInfo(money).contains("scale in kr.")
                    && SectorScreen.flowInfo(SectorView.Form.GOODS).contains("scale in tonnes."));
            return null;
        });

        check.accept("WRD1-C 19 finance costs exceed operating profit below 1×, distinct from thin cover",
                SectorScreen.coverHeading(.9).equals("Interest cover · Shortfall")
                && SectorScreen.coverHeading(1).equals("Interest cover")
                && SectorScreen.coverHeading(1.2).equals("Interest cover")
                && SectorScreen.coverHeading(Double.NaN).equals("Interest cover")
                && SectorScreen.COVER_INFO.contains("Below 1×, operating profit cannot cover finance costs."));
        builders.recogniseWork(0, 0, 100);
        check.accept("WRD1-C 20 idle sites use none of the available work points",
                SectorScreen.constructionOutput(120, builders.getUtilisation()).equals("120 building points/month · Available work points used 0%"));
        builders.recogniseWork(0, 25, 100);
        check.accept("WRD1-C 20 points used are relative to site capacity after repairs",
                SectorScreen.constructionOutput(120, builders.getUtilisation()).equals("120 building points/month · Available work points used 25%"));
        check.accept("WRD1-C 23 Construction gives one short warning instead of the old description",
                SectorScreen.activity(builders).equals("Fewer builders can delay public and private projects."));

        var shops = new Retail();
        var sale = new ham.citybuildersim.SectorState();
        check.accept("WRD1-C 26 an uncounted sale has no result yet",
                SectorScreen.groceryOrders(shops).equals("Sales available one month after loading."));
        sale.extras.put("basketsNeeded", 15.0);
        shops.restore(sale);
        check.accept("WRD1-C 26 all 15 priced out and none sold",
                shops.getUnaffordableDemand() == 15 && shops.getProductsSold() == 0
                && SectorScreen.groceryOrders(shops).equals("No orders at this price"));
        sale.extras.put("demandAtPrice", 12.5);
        sale.extras.put("wantedDemand", 12.0);
        sale.extras.put("productsSold", 12.0);
        shops.restore(sale);
        check.accept("WRD1-C 26 all whole orders filled even with three baskets priced out",
                shops.getUnaffordableDemand() == 3 && SectorScreen.groceryOrders(shops).equals("All orders filled"));
        sale.extras.put("productsSold", 11.0);
        shops.restore(sale);
        check.accept("WRD1-C 26 a short delivery still needs its supply constraint", SectorScreen.groceryOrders(shops) == null);
    }

    /** Words may lie over others by this much before it is a fault (px): a line's own leading, which holds no ink. */
    static final double OVER_WIDE = 2, OVER_TALL = 4;

    /** A node past an edge by less than this is on it (px): a layout's rounding. */
    static final double EDGE = 1;

    private final Game g;
    private UserInterface ui;
    private Stage stage;

    /** Why JavaFX cannot start here, or null when it is up. */
    public static String startJavaFx() {
        return FollowBench.startJavaFx();
    }

    /** The game's window on this city, as it lands after a load. */
    public BooksBench(Game g) throws Exception {
        this.g = g;
        FollowBench.fx(() -> {
            ui = new UserInterface(g);
            stage = new Stage();
            stage.initStyle(StageStyle.UNDECORATED);
            stage.setOpacity(0);
            ui.start(stage);
            stage.setFullScreen(false);
            stage.setMaximized(false);
            stage.setX(-5000);
            stage.setY(0);
            stage.setWidth(PagePictures.WIDTH);
            stage.setHeight(PagePictures.HEIGHT);
            PagePictures.call(ui, "anotherCity");
            PagePictures.call(ui, "openCity");
            return null;
        });
        settle();
    }

    /** The Sectors list, opened as its rail button opens it. */
    public void sectors() throws Exception {
        act(() -> { ui.pressRail("sector"); ui.sectorScreen.backToList(); });
    }

    /** Sectors' first chip, The economy, as the chip opens it (UX20: it was Government's Output page). */
    public void economy() throws Exception {
        act(() -> { ui.pressRail("sector"); ui.sectorScreen.openEconomy(); });
    }

    /** A Finances page, as its chip opens it (UX20: it has the debt-against-output door to The economy). */
    public void finances(String area, String page) throws Exception {
        act(() -> { ui.pressRail("finances"); ui.financesScreen.open(area, page, null); });
    }

    /** One business's page, as a click on its row and a chip would open it, in a view. */
    public void sector(String key, String page, boolean statement) throws Exception {
        act(() -> {
            ui.pressRail("sector");
            ui.sectorScreen.statementView = statement;
            ui.sectorScreen.openSectorBooks(ui.game.getSectors().byKey(key), page);
        });
    }

    /** The Sectors list sorted so: what a click on one of its three sort chips does. */
    public void sectorsOrder(ham.citybuildersim.SectorsView.Order order) throws Exception {
        act(() -> { ui.sectorScreen.listOrder = order; ui.redraw(); });
    }

    /** Freight's Operations page on one of its divisions, by the words on its chip. */
    public void division(String label) throws Exception {
        act(() -> {
            for (ham.citybuildersim.FreightView.Division d : ham.citybuildersim.FreightView.Division.values()) {
                if (d.label().equals(label)) ui.sectorScreen.freightDivision = d;
            }
            ui.redraw();
        });
    }

    /** A Government page, as its chip opens it. */
    public void government(String page) throws Exception {
        act(() -> { ui.pressRail("government"); ui.governmentScreen.open(page, null); });
    }

    /** The page on show opened wide: the path line's Wide. */
    public void wide() throws Exception { act(() -> ui.frame.widen(true)); }

    /** ...and back beside the map, as Esc folds it. */
    public void panel() throws Exception { act(() -> { if (!ui.narrowNow()) ui.frame.escape(); }); }

    /** A month played and the page drawn again, as the clock does. */
    public void month() throws Exception { act(() -> { g.toggleNextMonth(); ui.redraw(); }); }

    /** The page on show drawn again, after a check changed the city under it. */
    public void redraw() throws Exception { act(() -> ui.redraw()); }

    /** Whether the page on show is drawn in the panel. */
    public boolean inPanel() throws Exception { return FollowBench.fx(() -> ui.narrowNow()); }

    /** The screen on show, and the page of it: "showGovernmentMenu|Revenue", "showSectorMenu|The economy" (a business's: its page's name). */
    public String showing() throws Exception {
        return FollowBench.fx(() -> ui.currentScreen + "|" + ("showGovernmentMenu".equals(ui.currentScreen) ? ui.governmentScreen.govPage
                : "showSectorMenu".equals(ui.currentScreen) && ui.sectorScreen.openSector == null && ui.sectorScreen.economy ? SectorScreen.TOP_PAGES[0]
                : "showSectorMenu".equals(ui.currentScreen) && ui.sectorScreen.openSector != null ? ui.sectorScreen.sectorPage : ""));
    }

    private void act(Runnable r) throws Exception {
        FollowBench.fx(() -> { r.run(); return null; });
        settle();
    }

    /** Two pulses and their layout. */
    private void settle() throws Exception {
        for (int i = 0; i < 2; i++) {
            Thread.sleep(25);
            FollowBench.fx(() -> {
                Scene sc = stage.getScene();
                if (sc != null) {
                    sc.getRoot().applyCss();
                    sc.getRoot().layout();
                }
                return null;
            });
        }
    }

    /* ----- what is on the page ----- */

    /** Every line of words on the page, in the order drawn. */
    public List<String> words() throws Exception {
        return FollowBench.fx(() -> {
            List<String> out = new ArrayList<>();
            for (Text t : texts(sheet())) out.add(t.getText());
            return out;
        });
    }

    /** The words of the node with an id on the page ("label | figure | note"), or null when the page has none. */
    public String at(String id) throws Exception {
        return FollowBench.fx(() -> {
            Node n = find(sheet(), id);
            return n == null ? null : said(n);
        });
    }

    /** The words of every node whose id starts so, each after its id, in the order drawn. */
    public List<String> all(String prefix) throws Exception {
        return FollowBench.fx(() -> {
            List<String> out = new ArrayList<>();
            every(sheet(), n -> { if (n.getId() != null && n.getId().startsWith(prefix)) out.add(n.getId() + " | " + said(n)); });
            return out;
        });
    }

    /** The style of the first words reading so under the node with an id, or null: what colour they are in. */
    public String styleOf(String id, String words) throws Exception {
        return FollowBench.fx(() -> {
            Node at = find(sheet(), id);
            String[] found = new String[1];
            if (at != null) every(at, n -> {
                if (found[0] == null && n instanceof Label l && words.equals(l.getText())) found[0] = l.getStyle();
            });
            return found[0];
        });
    }

    /** A click on the node with an id, or (its hand being on a node in it) the first node in it that takes one. */
    public void click(String id) throws Exception {
        act(() -> {
            Node[] hand = new Node[1];
            every(find(sheet(), id), n -> { if (hand[0] == null && n.getOnMouseClicked() != null) hand[0] = n; });
            FrameBench.click(hand[0]);
        });
    }

    /** Every fold on the page opened (a line that starts with or holds a right-pointing mark, and takes a click), at most `most` of them, deepest last: how many were. */
    public int openFolds(int most) throws Exception {
        int opened = 0;
        for (; opened < most; opened++) {
            boolean any = FollowBench.fx(() -> {
                Node[] hand = new Node[1];
                every(sheet(), n -> {
                    if (hand[0] == null && n instanceof Text t && t.getText().indexOf('▸') >= 0) {
                        for (Node p = n; p != null; p = p.getParent()) if (p.getOnMouseClicked() != null) { hand[0] = p; return; }
                    }
                });
                if (hand[0] == null) return false;
                FrameBench.click(hand[0]);
                return true;
            });
            settle();
            if (!any) break;
        }
        return opened;
    }

    /** The top strip's tile under a label ("GDP") clicked: the node over its words that takes the click. */
    public void tile(String label) throws Exception {
        act(() -> {
            Node[] hand = new Node[1];
            every(ui.header, n -> {
                if (hand[0] != null || !(n instanceof Label l) || !label.equals(l.getText())) return;
                for (Node p = l; p != null; p = p.getParent()) if (p.getOnMouseClicked() != null) { hand[0] = p; return; }
            });
            FrameBench.click(hand[0]);
        });
    }

    /** What is wrong with the page in the width it has: every node past the page's edge or its card's, every text cut short, every two texts one over the other. */
    public List<String> faults() throws Exception {
        return FollowBench.fx(() -> {
            List<String> out = new ArrayList<>();
            ScrollPane sp = PagePictures.pageScroller(stage.getScene().getRoot());
            if (sp == null) { out.add("no page scroller"); return out; }
            Node root = sheet();
            Bounds view = sp.localToScene(sp.getBoundsInLocal());
            double left = view.getMinX(), right = left + sp.getViewportBounds().getWidth();
            every(root, n -> {
                if (n == sp || n == root || !drawn(n) || clipped(n)) return;
                Bounds b = n.localToScene(n.getLayoutBounds());
                if (b.getWidth() <= 0 || b.getHeight() <= 0) return;
                if (b.getMaxX() > right + EDGE || b.getMinX() < left - EDGE) {
                    out.add("past the page by " + Math.round(Math.max(b.getMaxX() - right, left - b.getMinX())) + ": " + name(n));
                }
                Region card = cardOf(n, root);
                if (card == null) return;
                Bounds c = card.localToScene(card.getLayoutBounds());
                double over = Math.max(Math.max(b.getMaxX() - c.getMaxX(), c.getMinX() - b.getMinX()),
                        Math.max(b.getMaxY() - c.getMaxY(), c.getMinY() - b.getMinY()));
                // ...a line drawn along a plot's edge has its stroke past it, with the corner a join makes: its points are within.
                double stroke = n instanceof javafx.scene.shape.Polyline line ? line.getStrokeWidth() : 0;
                if (over > EDGE + stroke) out.add("past its card by " + Math.round(over) + ": " + name(n));
            });
            every(root, n -> {
                if (!(n instanceof Label l) || l.getText() == null || l.getText().isBlank()) return;
                for (Node c : l.getChildrenUnmodifiable()) {
                    if (c instanceof Text t && !flat(t.getText()).equals(flat(l.getText()))) out.add("cut short: \"" + t.getText() + "\" of \"" + l.getText() + "\"");
                }
            });
            List<Text> texts = texts(root);
            List<Bounds> at = new ArrayList<>();
            for (Text t : texts) at.add(t.localToScene(t.getLayoutBounds()));
            for (int i = 0; i < texts.size(); i++) {
                for (int j = i + 1; j < texts.size(); j++) {
                    // Two runs of one flow share its lines: the second's box is every line it is on.
                    if (texts.get(i).getParent() instanceof javafx.scene.text.TextFlow && texts.get(i).getParent() == texts.get(j).getParent()) continue;
                    Bounds a = at.get(i), b = at.get(j);
                    double w = Math.min(a.getMaxX(), b.getMaxX()) - Math.max(a.getMinX(), b.getMinX());
                    double h = Math.min(a.getMaxY(), b.getMaxY()) - Math.max(a.getMinY(), b.getMinY());
                    if (w > OVER_WIDE && h > OVER_TALL) {
                        out.add("one over the other by " + Math.round(w) + "x" + Math.round(h) + ": \"" + texts.get(i).getText() + "\" and \"" + texts.get(j).getText() + "\"");
                    }
                }
            }
            return out;
        });
    }

    /* ----- what the screens draw from, for a check to add up ----- */

    /** A colour the pages write a verdict in, as it stands in a style. */
    public static final String BAD = Palette.BAD, GOOD = Palette.GOOD;

    /** The smallest size words a player reads are drawn in. */
    public static final double READING = Palette.SIZE_BODY;

    /** The least an amount with a line of its own is. */
    public static final double NOTHING = Money.NOTHING;

    /** An amount too small for a line of its own. */
    public static boolean nothing(double v) { return Money.nothing(v); }

    /** Government's tab's pages, in the strip's order (UX20: Output left for Sectors' The economy). */
    public static List<String> govPages() { return List.of(GovernmentScreen.GOV_PAGES); }

    /** The share of a month's output that is construction put up, from which The economy says the town is mostly building. */
    public static final double CONSTRUCTION_HEAVY = EconomyPage.CONSTRUCTION_HEAVY;

    /** Money as the Government page writes it, and with its sign. */
    public static String money(double v) { return GovernmentScreen.m(v); }
    public static String signed(double v) { return GovernmentScreen.s(v); }

    /** ...and as the Sectors page writes it. */
    public static String sectorMoney(double v) { return SectorScreen.m(v); }

    /** A building's second line on Investors: what it adds and what its investors reckon, as the page says it. */
    public String addsWords(ham.citybuildersim.BuildingsTemplate t, ham.citybuildersim.BuildCard.Investors inv) throws Exception {
        return FollowBench.fx(() -> ui.sectorScreen.addsWords(t, inv));
    }

    /** The words of a building's first failed gate, as Build says them and Investors' row repeats them. */
    public String gateWords(ham.citybuildersim.BuildCard.Gate gate) throws Exception {
        return FollowBench.fx(() -> ui.buildScreen.gateWords(gate));
    }

    /** A share's figure in words by its kind ("$", "x", "%", "n", "M"), as the investor report and the page's four figures say it. */
    public static String shareWords(double v, String kind) { return SectorScreen.shareWords(v, kind); }

    /** A share's price as the ladder and the report write it. */
    public static String unitPrice(double thousands) { return Money.unitPrice(thousands); }

    /** A dial's share as Policy writes it, a whole percent (SCW1, TXR1: Revenue's capital gains inclusion). */
    public static String pct0(double share) { return PolicyScreen.pct0(share); }

    /** A multiple as Policy writes it, "x1.00" (SCW1, TXR1: Revenue's port dues). */
    public static String times(double scale) { return PolicyScreen.times(scale); }

    /** Whether the words are drawn in a Wide Revenue row with enough laid-out room. */
    public boolean wideRevenueRateFits(String line, String words) throws Exception {
        return FollowBench.fx(() -> {
            String key = GovernmentScreen.lineKey("Revenue", line);
            boolean[] fits = {false};
            every(sheet(), row -> {
                if (!key.equals(row.getProperties().get(Pieces.RANK_KEY))) return;
                every(row, n -> {
                    if (!(n instanceof Label rate) || !words.equals(rate.getText())) return;
                    Text measure = new Text(words);
                    measure.setFont(rate.getFont());
                    fits[0] = rate.getWidth() - rate.getInsets().getLeft() - rate.getInsets().getRight()
                            >= Math.ceil(measure.getLayoutBounds().getWidth());
                });
            });
            return fits[0];
        });
    }

    /** The words under the ladder: what the share returns, yields and had bought back. */
    public static String returnsWords(double expectedReturn, double yield, double boughtBack) { return SectorScreen.returnsWords(expectedReturn, yield, boughtBack); }

    /** The ladder's marks as the screen drew them (name and price, NaN where the book has none), in the order it draws them; empty with none on the page. */
    public List<String> ladderMarks() throws Exception {
        return FollowBench.fx(() -> {
            List<String> out = new ArrayList<>();
            Node n = find(sheet(), "sector.ladder");
            if (n instanceof SectorScreen.ShareLadder l) for (SectorScreen.ShareLadder.Mark m : l.marks()) out.add(m.name() + "=" + m.at());
            return out;
        });
    }

    /**
     * A share's ladder drawn with all five marks on the book and then redrawn with the marks named gone off it (NaN),
     * against a ladder drawn new with those marks (HF1): each part that differs, by its place, its shown or hidden and
     * its bounds, as KeptCheck's signature reads them; empty when the redraw is the ladder built new.
     */
    public static List<String> ladderRedrawnAgainstNew(String... off) throws Exception {
        return FollowBench.fx(() -> {
            List<String> gone = List.of(off);
            String[] names = { "bid", "ask", "quote", "last", "fair value" };
            double[] at = { 98, 102, 100, 99, 105 };
            List<SectorScreen.ShareLadder.Mark> all = new ArrayList<>(), now = new ArrayList<>();
            for (int i = 0; i < names.length; i++) {
                all.add(new SectorScreen.ShareLadder.Mark(names[i], at[i], Palette.MONEY));
                now.add(new SectorScreen.ShareLadder.Mark(names[i], gone.contains(names[i]) ? Double.NaN : at[i], Palette.MONEY));
            }
            SectorScreen.ShareLadder kept = new SectorScreen.ShareLadder(), fresh = new SectorScreen.ShareLadder();
            new Scene(new javafx.scene.Group(kept));
            new Scene(new javafx.scene.Group(fresh));
            kept.set(all);
            laidOut(kept);
            kept.set(now);
            laidOut(kept);
            fresh.set(now);
            laidOut(fresh);
            List<String> differ = new ArrayList<>();
            for (int i = 0; i < kept.getChildren().size(); i++) {
                String k = partOf(kept.getChildren().get(i)), f = partOf(fresh.getChildren().get(i));
                if (!k.equals(f)) differ.add("part " + i + ": redrawn " + k + ", new " + f);
            }
            return differ;
        });
    }

    private static void laidOut(Region ladder) {
        ladder.applyCss();
        ladder.resize(600, ladder.prefHeight(-1));
        ladder.layout();
    }

    private static String partOf(Node n) {
        Bounds b = n.getLayoutBounds();
        return String.format("%s at %.1f,%.1f %.1fx%.1f", n.isVisible() ? "shown" : "hidden", n.getLayoutX(), n.getLayoutY(), b.getWidth(), b.getHeight());
    }

    /** Revenue's lines or Spending's as the page lists them, whole: a name and what it came to. */
    public java.util.Map<String, Double> lines(String page) {
        var na = g.getEconomyManager().getNationalAccounts();
        boolean in = "Revenue".equals(page);
        List<String> names = in ? GovernmentScreen.revenueNames() : GovernmentScreen.spendingNames();
        List<Double> amounts = in ? ui.governmentScreen.revenueAmounts(na) : ui.governmentScreen.spendingAmounts(na);
        java.util.Map<String, Double> out = new java.util.LinkedHashMap<>();
        for (int i = 0; i < names.size(); i++) out.put(names.get(i), amounts.get(i));
        return out;
    }

    /** What the walk's steps come to: from EARNED to the balance, and from the balance to BANKED. */
    public double[] steps() {
        double earned = 0, cash = 0;
        for (Pieces.BridgeStep s : ui.governmentScreen.earnedSteps()) earned += s.amount();
        for (Pieces.BridgeStep s : ui.governmentScreen.cashSteps()) cash += s.amount();
        return new double[] {earned, cash};
    }

    /** A year's output as the pages compare with it, and the last twelve months' revenue over it (0 to 1), or the month's at a year's rate before there are twelve. */
    public double[] year() {
        var na = g.getEconomyManager().getNationalAccounts();
        double annual = Pieces.annualGdp(na);
        return new double[] {annual, ui.governmentScreen.yearOf(na.getTotalRevenue(), GovernmentScreen.REVENUE_KEYS) / annual};
    }

    /** Whether the balance is written in green: a month's, the last twelve months' (not a number where there are not twelve), and NEEDS YOU's level for the budget. */
    public static boolean balanceGreen(double month, double year, int level) {
        boolean known = Double.isFinite(year);
        GovernmentScreen.Budget b = new GovernmentScreen.Budget(Math.max(month, 0), Math.max(-month, 0), month, 0, 0, 1e9, false, known, 0, 0, year);
        return GovernmentScreen.balanceTone(b, List.of(new ham.citybuildersim.CityNeeds.Need("THE BUDGET", "", level, 0,
                ham.citybuildersim.CityNeeds.Kind.BUDGET, null, null, null, 0, 0, 0, false, 0, 0, 0, 0))).equals(Palette.GOOD);
    }

    /** What a business owns as its balance sheet lists it, summed. */
    public double owned(ham.citybuildersim.Sector s) {
        double sum = 0;
        for (SectorPanel.Line l : SectorPanel.owns(g.getSectorBooks().get(s))) sum += l.amount();
        return sum;
    }

    /** The last twelve months' revenue and balance, as History has them: what Spending's year is made of, before the gains the balance carries. */
    public double[] twelve() {
        double in = 0, balance = 0;
        for (String k : GovernmentScreen.REVENUE_KEYS) in += g.getHistorySave().recentTotal(k, GovernmentScreen.TRAILING_MONTHS, g.getMonth());
        for (String k : GovernmentScreen.SURPLUS_KEYS) balance += g.getHistorySave().recentTotal(k, GovernmentScreen.TRAILING_MONTHS, g.getMonth());
        return new double[] {in, balance, GovernmentScreen.TRAILING_MONTHS};
    }

    /** The first words on the page that have these in them pressed, at the node under them that takes a press; false with none. */
    public boolean press(String part) throws Exception {
        boolean any = FollowBench.fx(() -> {
            Node[] hand = new Node[1];
            every(sheet(), n -> {
                if (hand[0] == null && n instanceof Text t && t.getText().contains(part)) {
                    for (Node p = n; p != null; p = p.getParent()) if (p.getOnMouseClicked() != null) { hand[0] = p; return; }
                }
            });
            if (hand[0] == null) return false;
            FrameBench.click(hand[0]);
            return true;
        });
        settle();
        return any;
    }

    /** The order Build lays its market out in, which the list keeps its businesses in. */
    public List<String> marketOrder() {
        List<String> out = new ArrayList<>();
        for (ham.citybuildersim.Sector s : ui.sectorScreen.marketOrder()) out.add(s.key());
        return out;
    }

    /** The ids (starting so) of the nodes shown under the one with an id, in the order drawn: the icons in a fold, say. */
    public List<String> idsIn(String id, String prefix) throws Exception {
        return FollowBench.fx(() -> {
            List<String> out = new ArrayList<>();
            Node at = find(sheet(), id);
            if (at != null) every(at, n -> { if (n.getId() != null && n.getId().startsWith(prefix)) out.add(n.getId()); });
            return out;
        });
    }


    /** The tab of Sectors on show, as the chips leave it: "The economy" (UX20), "The list" or "The chain". */
    public String sectorsTab() throws Exception { return FollowBench.fx(() -> ui.sectorScreen.topOpen()); }

    /** Sectors' three tabs and the list's three sorts, as their chips say them. */
    public static List<String> sectorTabs() { return List.of(SectorScreen.TOP_PAGES); }

    public static List<String> sectorSorts() { return List.of(SectorScreen.ORDER_WORDS); }

    /** The tone of a figure that is nothing (a side of the chain that is $0), as the screens write it. */
    public static final String SPENT = Palette.TEXT_SPENT;

    /** How many bars of segments (Pieces.segmentBar) stand under the node with an id: a side of the chain with something has one, and one with nothing has none. */
    public int barsIn(String id) throws Exception {
        return FollowBench.fx(() -> {
            int[] n = new int[1];
            Node at = find(sheet(), id);
            if (at != null) every(at, c -> { if (c instanceof Pieces.SegmentBar) n[0]++; });
            return n[0];
        });
    }

    /** The chain's views as their chips say them: the switch is drawn only with two or more of them. */
    public static List<String> chainViews() { return List.of(SectorScreen.CHAIN_VIEWS); }

    /** The chain's picked view chips, read from their visible underline rather than setting the view. */
    public List<String> chainViewsPicked() throws Exception {
        return FollowBench.fx(() -> {
            List<String> picked = new ArrayList<>();
            every(sheet(), n -> {
                if (n instanceof Label l && chainViews().contains(l.getText()) && l.getOnMouseClicked() != null
                        && l.getStyle().contains("-fx-border-width: 0 0 2 0")) picked.add(l.getText());
            });
            return picked;
        });
    }

    /** Whether a ChainPane is visible on the live page. */
    public boolean chainPictureOnShow() throws Exception {
        return FollowBench.fx(() -> {
            boolean[] shown = new boolean[1];
            every(sheet(), n -> { if (n instanceof ChainPane) shown[0] = true; });
            return shown[0];
        });
    }

    /** A business's three pages as the strip says them: The month, The books, Investors (UX21). */
    public static List<String> sectorPageNames() { return List.of(SectorScreen.SECTOR_PAGES); }

    /** The books' three statements in the order The books draws them, which today's page names "Income", "Balance sheet" and "Cash & debt" are doors to. */
    public static List<String> sectorStatements() { return List.of(SectorScreen.STATEMENTS); }

    /** The statement a door landed The books at (null when none did). */
    public String booksAt() throws Exception { return FollowBench.fx(() -> ui.sectorScreen.booksAt); }

    /* ----- The books (UX21, S5b): the Statement view's rows, the Picture's Sankey and its doors ----- */

    /** A figure as a statement prints it, in its unit. */
    public static String figureOf(double thousands, ham.citybuildersim.Formats.Unit unit) { return StatementView.figure(thousands, unit); }

    /** Whether a statement leaves a row off, for printing as nothing in every column it has. */
    public static boolean leftOff(ham.citybuildersim.SectorStatements.Row r, ham.citybuildersim.SectorStatements.Table t) {
        return StatementView.nil(r, t, new StatementView.Columns(true, true, true, "x"), ham.citybuildersim.SectorStatements.unit(t));
    }

    /** A share as a ratio chip writes it (the Picture's return on equity). */
    public static String pctWords(double share) { return SectorScreen.pctWords(share); }

    /** The words of every table row on the page that has this label, each as the parts drawn in it in order: its note number, its label, its figures. */
    public List<List<String>> rowsSaying(String label) throws Exception {
        return FollowBench.fx(() -> {
            List<List<String>> out = new ArrayList<>();
            for (Text t : texts(sheet())) {
                if (!label.equals(t.getText())) continue;
                Node row = t;
                while (row.getParent() != null && !(row.getParent() instanceof javafx.scene.layout.VBox)) row = row.getParent();
                List<String> parts = new ArrayList<>();
                for (Text x : texts(row)) parts.add(x.getText());
                out.add(parts);
            }
            return out;
        });
    }

    /** What the scroll of The books last landed on (a door's, a link's or a chip's), or null. */
    public String booksLanded() throws Exception { return FollowBench.fx(() -> ui.sectorScreen.booksLanded); }

    /** Whether the pages draw the Statement view. */
    public boolean statementOn() throws Exception { return FollowBench.fx(() -> ui.sectorScreen.statementView); }

    /** The switch's first word on The books (UX22's) and on Investors. */
    public static final String PICTURE = StatementView.PICTURE, SUMMARY = StatementView.SUMMARY;

    /** The view switch's first segment as drawn, Picture or Summary (each one found, a comma between), "" when the page draws no switch. */
    public String switchFirst() throws Exception {
        return FollowBench.fx(() -> {
            List<String> found = new ArrayList<>();
            every(sheet(), n -> { if (n instanceof javafx.scene.control.Button b && (PICTURE.equals(b.getText()) || SUMMARY.equals(b.getText()))) found.add(b.getText()); });
            return String.join(",", found);
        });
    }

    /** The Sankey the Picture draws, or null when it draws none. */
    public ham.citybuildersim.Sankey sankey() throws Exception {
        return FollowBench.fx(() -> {
            ham.citybuildersim.Sankey[] found = new ham.citybuildersim.Sankey[1];
            every(sheet(), n -> { if (found[0] == null && n instanceof SankeyPane p) found[0] = p.sankey(); });
            return found[0];
        });
    }

    /** A band's door opened, as the Sankey's pane hands it to the screen. */
    public void door(String door) throws Exception { act(() -> { ui.sectorScreen.booksLanded = null; ui.sectorScreen.openBookDoor(door); }); }

    /** The Statement view's chips, as their words say them. */
    public static List<String> statementChips() { return List.of(SectorScreen.STATEMENT_CHIPS); }

    /** A chip of the Statement view fired, by its words: the scroll goes to its statement. False when the page has no such chip. */
    public boolean chip(String words) throws Exception {
        boolean any = FollowBench.fx(() -> {
            javafx.scene.control.Button[] hand = new javafx.scene.control.Button[1];
            ui.sectorScreen.booksLanded = null;
            every(sheet(), n -> { if (hand[0] == null && n instanceof javafx.scene.control.Button b && words.equals(b.getText())) hand[0] = b; });
            if (hand[0] == null) return false;
            hand[0].fire();
            return true;
        });
        settle();
        return any;
    }

    /** What each chip lands on, in the chips' order. */
    public static List<String> chipTargets() { return List.of(SectorScreen.CHIP_TARGETS); }

    /** The words of a business's frame figures as the screen says them: KEPT's note, MARGIN's figure and note, CASH's note, OWES' figure and note. */
    public static String keptNote(ham.citybuildersim.SectorBooks.SectorMonth now, ham.citybuildersim.SectorBooks.SectorMonth then) { return SectorScreen.keptNote(now, then); }
    public static String marginWords(double share) { return SectorScreen.marginWords(share); }
    public static String marginNote() { return SectorScreen.MARGIN_NOTE; }
    public static String cashNote(ham.citybuildersim.SectorBooks.SectorMonth now) { return SectorScreen.cashNote(now); }
    public static String owesFigure(ham.citybuildersim.SectorBooks.SectorMonth now) { return SectorScreen.owesFigure(now); }
    public static String owesNote(boolean blocked, int blockedMonths, double rate) { return SectorScreen.owesWords(blocked, blockedMonths, rate); }

    /** The line under WHAT HOLDS THE PLANT's tiles for a business: which gate binds and what it costs the plant, or that none does. */
    public static String holdsWords(ham.citybuildersim.Sector s) { return SectorScreen.holdsWords(ham.citybuildersim.SectorFlow.plant(s)); }

    /** What ITS BUILDINGS' row says of how many stand and are on site. */
    public static String buildingCount(long standing, long onSite) { return SectorScreen.buildingCount(standing, onSite); }

    /** A building's value added a month as its row says it, or null where the row says none. */
    public String valueAddedWords(ham.citybuildersim.BuildingsTemplate t) throws Exception {
        double va = FollowBench.fx(() -> ui.sectorScreen.valueAddedOf(t));
        return Double.isFinite(va) ? "Value added " + SectorScreen.m(va) + "/mo" : null;
    }

    /** The business whose books are open (its key), or null on the list. */
    public String sectorOpen() throws Exception {
        return FollowBench.fx(() -> ui.sectorScreen.openSector == null ? null : ui.sectorScreen.openSector.key());
    }

    /** The page Infrastructure is on: where the Freight row's door goes. */
    public String infrastructurePage() throws Exception { return FollowBench.fx(() -> ui.infrastructureScreen.infraPage); }

    /** How many pills on the page hold a dash and nothing else. */
    public int emptyPills() throws Exception {
        return FollowBench.fx(() -> {
            int[] many = new int[1];
            every(sheet(), n -> {
                if (n instanceof Label l && l.getText() != null && l.getText().strip().matches("[–—-]") && l.getStyle().contains("-fx-background-radius")) many[0]++;
            });
            return many[0];
        });
    }

    /** Every node on the page that takes a click and whose words say so, outside the row of pages at its top. */
    public List<String> doorsSaying(String word) throws Exception {
        return FollowBench.fx(() -> {
            ScrollPane sp = PagePictures.pageScroller(stage.getScene().getRoot());
            List<String> out = new ArrayList<>();
            if (sp != null) every(sp.getContent(), n -> {
                if (n.getOnMouseClicked() != null && n.lookup(".scroll-pane") == null && said(n).contains(word)) out.add(said(n));
            });
            return out;
        });
    }

    /** The largest type the words reading so on the page are in, or 0 when none read so (a line may be one run of several). */
    public double sizeOf(String words) throws Exception {
        return FollowBench.fx(() -> {
            double most = 0;
            for (Text t : texts(sheet())) if (t.getText().contains(words)) most = Math.max(most, t.getFont().getSize());
            return most;
        });
    }

    /* ----- the walk ----- */

    /** The page with its frame over it: the column the page's scroller stands in, under the sheet, so the head, the figures and the chips over it are read with it. */
    private Node sheet() {
        Node n = PagePictures.pageScroller(stage.getScene().getRoot());
        while (n.getParent() != null && n.getParent() != ui.frame.sheet) n = n.getParent();
        return n;
    }

    private static Node find(Node n, String id) {
        Node[] found = new Node[1];
        every(n, c -> { if (found[0] == null && id.equals(c.getId())) found[0] = c; });
        return found[0];
    }

    /** Every node shown under one, itself first. */
    private static void every(Node n, java.util.function.Consumer<Node> see) {
        if (!n.isVisible()) return;
        see.accept(n);
        if (n instanceof javafx.scene.control.ScrollBar) return;
        if (n instanceof Parent p) for (Node c : p.getChildrenUnmodifiable()) every(c, see);
    }

    private static List<Text> texts(Node n) {
        List<Text> out = new ArrayList<>();
        every(n, c -> { if (c instanceof Text t && t.getText() != null && !t.getText().isBlank()) out.add(t); });
        return out;
    }

    private static String said(Node n) {
        StringBuilder b = new StringBuilder();
        for (Text t : texts(n)) b.append(b.isEmpty() ? "" : " | ").append(t.getText());
        return b.toString();
    }

    private static String flat(String s) { return s == null ? "" : s.replace("\n", " "); }

    /** Whether a node puts ink on the screen: words, a shape with a paint, a canvas, or a region with a ground or an edge. */
    private static boolean drawn(Node n) {
        if (n instanceof Text t) return t.getText() != null && !t.getText().isBlank();
        if (n instanceof javafx.scene.shape.Shape s) return s.getFill() != null && s.getFill() != javafx.scene.paint.Color.TRANSPARENT || s.getStroke() != null;
        if (n instanceof javafx.scene.canvas.Canvas) return true;
        return n instanceof Region r && ground(r);
    }

    private static boolean ground(Region r) {
        boolean filled = r.getBackground() != null && r.getBackground().getFills().stream()
                .anyMatch(f -> !(f.getFill() instanceof javafx.scene.paint.Color c) || c.getOpacity() > 0);
        boolean edged = r.getBorder() != null && r.getBorder().getStrokes().stream()
                .anyMatch(b -> b.getTopStroke() instanceof javafx.scene.paint.Color c && c.getOpacity() > 0);
        return filled || edged;
    }

    /** The nearest card a node stands in: a region with a ground or an edge of its own, big enough to be one. */
    private static Region cardOf(Node n, Node root) {
        for (Parent p = n.getParent(); p != null && p != root; p = p.getParent()) {
            if (p instanceof ScrollPane) return null;
            if (p instanceof Region r && ground(r) && r.getWidth() >= 120 && r.getHeight() >= 20) return r;
        }
        return null;
    }

    /** Whether something over a node clips it (a chart's window). */
    private static boolean clipped(Node n) {
        for (Node p = n; p != null; p = p.getParent()) {
            if (p instanceof ScrollPane || p.getStyleClass().contains("viewport")) return false;
            if (p.getClip() != null) return true;
        }
        return false;
    }

    private static String name(Node n) {
        if (n instanceof Text t) return "\"" + t.getText() + "\"";
        String in = said(n);
        return n.getClass().getSimpleName() + (n.getId() == null ? "" : "#" + n.getId()) + (in.isEmpty() ? "" : " of \"" + (in.length() > 60 ? in.substring(0, 60) : in) + "\"");
    }
}
