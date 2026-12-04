package ham.citybuildersim.ui;

import ham.citybuildersim.Game;
import ham.citybuildersim.Good;
import ham.citybuildersim.Nations;
import ham.citybuildersim.NationsMap;
import ham.citybuildersim.PartnerTrade;
import ham.citybuildersim.PartnersView;
import ham.citybuildersim.WorldData;
import ham.citybuildersim.WorldMarket;
import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleFunction;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Polyline;
import static ham.citybuildersim.ui.Money.fxRate;
import static ham.citybuildersim.ui.Money.ratePct;
import static ham.citybuildersim.ui.Money.shortNumber;
import static ham.citybuildersim.ui.Money.usd;
import static ham.citybuildersim.ui.Pieces.chip;
import static ham.citybuildersim.ui.Pieces.chipStrip;
import static ham.citybuildersim.ui.Pieces.divergingBars;
import static ham.citybuildersim.ui.Pieces.door;

import static ham.citybuildersim.ui.Pieces.fitCell;
import static ham.citybuildersim.ui.Pieces.gridCell;
import static ham.citybuildersim.ui.Pieces.gridHead;
import static ham.citybuildersim.ui.Pieces.infoButton;
import static ham.citybuildersim.ui.Pieces.mirrorRows;
import static ham.citybuildersim.ui.Pieces.rightAfterFirst;
import static ham.citybuildersim.ui.Pieces.sectionHead;
import static ham.citybuildersim.ui.TradeScreen.card;
import static ham.citybuildersim.ui.TradeScreen.cardHead;
import static ham.citybuildersim.ui.TradeScreen.cardLine;


import static ham.citybuildersim.ui.TradeScreen.doorCard;

import static ham.citybuildersim.ui.TradeScreen.line;
import static ham.citybuildersim.ui.TradeScreen.muted;
import static ham.citybuildersim.ui.TradeScreen.quiet;
import static ham.citybuildersim.ui.TradeScreen.row;
import static ham.citybuildersim.ui.TradeScreen.words;

/**
 * Trade &gt; Partners (WN6; docs/studies/spec-nations.md 8, board 2) and a nation's page behind it: who the city trades with, nation by nation; for a
 * chosen good, where the next unit goes and what it nets there; the good's band this month and what moves it; and, for one nation, its figures, our trade
 * with it, its money, its land and the city beside it. Every figure is PartnersView's (the snapshot, the curve and the page are immutable and safe from the
 * screen's thread); this only draws them, in TradeScreen's cards.
 * <p>
 * WHY. Jerus: "if canda only needs 10 tons of wood, more wood would have to be sold esle where say portugal, thus transportation costs are higher". The
 * model answered that in WN3 (a curve a good); nothing showed it. The page answers it for each good the city trades: the line of what the next unit nets as
 * the city sells more, the places on it where a farther buyer joins, and the buyers the city sells to now, all netting the same.
 * <p>
 * WHAT SURVIVES THE REDRAW. TradeScreen redraws every month; the nation shown, the span, the good and the goods' fold are fields here (and the folds
 * TradeScreen's openLines), so a month landing leaves the page where the player left it.
 */
final class PartnersPage {

    private final UserInterface ui;
    private final TradeScreen trade;

    /** The nation shown: its number from 1, or 0 for the table. */
    int nation = 0;

    /** Another city opened (TradeScreen.leaveCity()): the table. */
    void leaveCity() {
        nation = 0;
    }

    /** The span the table is of, and the good the board is of (null: the largest sold). Not private (KP6): KeptBench puts them where a chip would. */
    PartnersView.Span span = PartnersView.Span.MONTH;
    Good good;

    /** How many rows the table shows before "+ N more nations". */
    static final int FIRST_ROWS = 12;

    /** How many goods get a chip of their own before "every good", and how many buyers or sellers a list names. */
    static final int GOOD_CHIPS = 5, LIST_ROWS = 6, GOODS_SHOWN = 10;

    PartnersPage(UserInterface ui, TradeScreen trade) {
        this.ui = ui;
        this.trade = trade;
    }

    private Game game() { return ui.game; }

    /* =====================================================================
       THE PAGE
       ===================================================================== */

    /** The page: a nation's, or the table with the good's board under it. */
    void page(VBox page) {
        // the trade first: getNations() opens the world file whenever it holds no nations, and this page is drawn on the clock
        // Kept (KP6): the table, a nation's page and the page of a city with no nations are scopes of their own (TradeScreen keys the
        // page's scope by the nation, so a nation picked opens at its top; these keep the three apart if the nation goes).
        if (game().getPartnerTrade() == null || game().getWorldMarket() == null || game().getNations() == null) {
            page.getChildren().add(Kept.scope("none", () -> card(cardHead(Icons.FLAG, Palette.BUSINESS, "WHO WE TRADE WITH", NONE_INFO, null),
                    line("There are no nations in this city.", NONE_INFO))));
            return;
        }
        if (nation > 0) {
            PartnersView.Page p = PartnersView.nation(game(), nation);
            if (p != null) {
                Kept.scope("nation", () -> nationPage(page, p));
                return;
            }
            nation = 0;
        }
        Kept.scope("table", () -> tablePage(page));
    }

    static final String NONE_INFO = "This city's world has no nations in it: it was founded without the world file, so it trades on the "
            + "goods' own world prices and with \"the world\" rather than with anybody.";

    /** A door to a nation's page from anywhere on the tab. */
    void open(int nationNumber) {
        trade.openNation(nationNumber);
    }

    /* =====================================================================
       WHO WE TRADE WITH
       ===================================================================== */

    private void tablePage(VBox page) {
        PartnersView.Table table = PartnersView.table(game(), span);
        page.getChildren().add(Kept.scope("who", () -> whoCard(table)));
        // UX12: the columns the panel leaves out are the wide page's, one door under the table.
        if (ui.narrowNow() && !table.rows().isEmpty()) {
            page.getChildren().add(Kept.scope("wide", () -> PanelPieces.openWide(ui, "Each nation's money, its rate, the haul and the distance.", null)));
        }
        Kept.scope("next", () -> nextSection(page));
    }

    /** The who-card's help, written when it is drawn so it names the city's money with the sign the city chose (FM1). */
    static String whoInfo() {
        return "Every nation the city sold to or bought from, ranked by the two together. Money is the city's own, "
                + Money.ours() + "; the nation's money and what one of it is worth in " + Money.ours() + " are the rates the currency page uses. The haul is the tonnes that "
                + "crossed, out and in, and the distance runs from the city's site to the nation's trading point. Tap a nation for its page.";
    }

    /** WHO WE TRADE WITH: the table, the month or the year so far, twelve rows and then the rest. */
    private VBox whoCard(PartnersView.Table table) {
        boolean month = table.span() == PartnersView.Span.MONTH;
        FlowPane pick = Kept.scope("span", () -> chipStrip(new String[] {"Month", "This year"}, month ? "Month" : "This year", Palette.SIZE_LABEL, name -> {
            span = "Month".equals(name) ? PartnersView.Span.MONTH : PartnersView.Span.YEAR;
            trade.showForeignMenu();
        }));
        boolean narrow = ui.narrowNow();
        pick.setAlignment(narrow ? Pos.CENTER_LEFT : Pos.CENTER_RIGHT);
        pick.setPrefWrapLength(180);
        Label when = quiet(month ? "the month last counted" : "the year so far, " + table.year());
        // UX12: in the panel the title has its line and the toggle is under it.
        HBox right = narrow ? Kept.row(Palette.GAP, pick, when) : Kept.row(Palette.GAP, when, pick);
        right.setAlignment(narrow ? Pos.CENTER_LEFT : Pos.CENTER_RIGHT);
        VBox c = narrow ? card(cardHead(Icons.FLAG, Palette.BUSINESS, "WHO WE TRADE WITH", whoInfo(), null), right)
                : card(cardHead(Icons.FLAG, Palette.BUSINESS, "WHO WE TRADE WITH", whoInfo(), right));
        List<PartnersView.Row> rows = table.rows();
        if (rows.isEmpty()) {
            c.getChildren().add(Kept.scope("nothing crossed", () -> line(month ? "Nothing crossed the city's edge to a nation in the month last counted."
                    : "Nothing has crossed the city's edge to a nation yet this year.", null)));
            return c;
        }
        boolean all = trade.openLines.contains("partners:all");
        List<PartnersView.Row> shown = all || rows.size() <= FIRST_ROWS + 1 ? rows : rows.subList(0, FIRST_ROWS);
        boolean land = false;
        for (PartnersView.Row r : rows) land |= Double.isFinite(r.landFactor());
        final boolean withLand = land;
        c.getChildren().add(Kept.scope("rows", () -> narrow ? panelTable(shown) : table(shown, withLand)));
        if (shown.size() < rows.size()) {
            c.getChildren().add(Kept.scope("more", () -> door("+ " + (rows.size() - shown.size()) + " more nations", Palette.ACCENT, () -> {
                trade.openLines.add("partners:all");
                trade.showForeignMenu();
            })));
        } else if (all && rows.size() > FIRST_ROWS + 1) {
            c.getChildren().add(Kept.scope("fewer", () -> door("the first " + FIRST_ROWS + " only", Palette.ACCENT, () -> {
                trade.openLines.remove("partners:all");
                trade.showForeignMenu();
            })));
        }
        c.getChildren().add(Kept.scope("totals", () -> muted(totals(table, month))));
        return c;
    }

    /** The table: a row a nation, a column each for what the rows carry. */
    private GridPane table(List<PartnersView.Row> rows, boolean land) {
        double[] widths = land ? new double[] {26, 170, 84, 84, 58, 78, 62, 150, 84, 72, 130}
                : new double[] {26, 170, 84, 84, 58, 78, 62, 150, 84};
        javafx.geometry.HPos[] align = rightAfterFirst(widths.length);
        align[1] = javafx.geometry.HPos.LEFT;
        GridPane table = Pieces.fittedGrid(widths, align);
        table.setHgap(10);
        table.setVgap(5);
        List<String> head = new ArrayList<>(List.of("", "nation", "we sold it", "we bought", "its money", Money.ours() + " a unit", "policy rate", "the haul, out · in",
                "distance"));
        if (land) {
            head.add("land factor");
            head.add("land bought");
        }
        gridHead(table, head.toArray(new String[0]));
        int at = 1;
        for (PartnersView.Row r : rows) {
            final int line = at;
            // Kept (KP6): a row a nation, a scope keyed by the nation, which the nations that come and go (the first twelve, or all; a
            // new one in the ranking) leave alone; and by whether the land columns are there, since a row's cells are of that many.
            Kept.scope("nation:" + r.nation() + (land ? "/land" : ""), () -> {
                int col = 0;
                table.add(fitCell(String.valueOf(r.rank()), Palette.TEXT_MUTED, Palette.SIZE_LABEL, true), col++, line);
                table.add(nationLink(r.name(), r.nation()), col++, line);
                table.add(fitCell(r.sold() > 0 ? trade.d(r.sold()) : "–", r.sold() > 0 ? Palette.TEXT_HEAD : Palette.TEXT_MUTED, Palette.SIZE_LABEL, true), col++, line);
                table.add(fitCell(r.bought() > 0 ? trade.d(r.bought()) : "–", r.bought() > 0 ? Palette.TEXT_HEAD : Palette.TEXT_MUTED, Palette.SIZE_LABEL, true), col++, line);
                table.add(fitCell(r.mark().isEmpty() ? "–" : r.mark(), Palette.TEXT_LABEL, Palette.SIZE_LABEL, true), col++, line);
                table.add(fitCell(Double.isFinite(r.dollarsPerUnit()) ? Money.write(fxRate(r.dollarsPerUnit())) : "–", Palette.TEXT_LABEL, Palette.SIZE_LABEL, true), col++, line);
                table.add(fitCell(Double.isFinite(r.policyRate()) ? ratePct(r.policyRate()) : "·", Palette.TEXT_LABEL, Palette.SIZE_LABEL, true), col++, line);
                table.add(fitCell(tonnes(r.tonnesOut()) + " · " + tonnes(r.tonnesIn()), Palette.TEXT_LABEL, Palette.SIZE_LABEL, true), col++, line);
                table.add(fitCell(Double.isFinite(r.distanceKm()) ? String.format("%,.0f km", r.distanceKm()) : "–", Palette.TEXT_LABEL, Palette.SIZE_LABEL, true), col++, line);
                if (land) {
                    table.add(fitCell(Double.isFinite(r.landFactor()) ? String.format("%.2f×", r.landFactor()) + markWords(r.landMark()) : "–",
                            Palette.TEXT_LABEL, Palette.SIZE_LABEL, true), col++, line);
                    table.add(fitCell(r.landKm2() > 0 ? String.format("%.2f km² · ", r.landKm2()) + NationsMap.usd(r.landUsd()) : "–",
                            r.landKm2() > 0 ? Palette.TEXT_HEAD : Palette.TEXT_MUTED, Palette.SIZE_LABEL, true), col++, line);
                }
            });
            at++;
        }
        return table;
    }

    /**
     * The panel's tables' columns (UX22, Jerus 12-03: no column narrower than its widest figure): the first takes what the figures leave and is
     * never narrower than the longest word of its names, so a name wraps and is not cut; each of `figures` is as wide as its widest figure, a
     * width of no one's choosing - the 76 px these were cut "$376,361,067,238" to fit.
     */
    private static void fitColumns(GridPane table, int figures, double longestWord) {
        javafx.scene.layout.ColumnConstraints name = new javafx.scene.layout.ColumnConstraints();
        name.setHgrow(Priority.ALWAYS);
        name.setMinWidth(longestWord);
        Kept.columns(table).add(name);
        for (int i = 0; i < figures; i++) {
            javafx.scene.layout.ColumnConstraints figure = new javafx.scene.layout.ColumnConstraints();
            figure.setHalignment(javafx.geometry.HPos.RIGHT);
            Kept.columns(table).add(figure);
        }
    }

    /** The widest single word among these names, in the face a nation's name is written in, so the name's column can be held to it. */
    private static double longestWord(List<String> names) {
        javafx.scene.text.Font face = Palette.Fonts.sansFont(Palette.SIZE_LABEL + 1);
        double most = 0;
        for (String n : names) {
            for (String w : n.split("\\s+")) most = Math.max(most, TimeChart.textWidth(w, face));
        }
        return Math.ceil(most) + 2;
    }

    /** The table in the panel (UX12): the nation (a door), what we sold it, what we bought, and the balance of the two. */
    private GridPane panelTable(List<PartnersView.Row> rows) {
        GridPane table = Kept.grid();
        table.setHgap(8);
        table.setVgap(6);
        fitColumns(table, 3, longestWord(rows.stream().map(PartnersView.Row::name).toList()));
        String[] heads = {"nation", "we sold it", "we bought", "balance"};
        for (int i = 0; i < heads.length; i++) {
            Label head = Kept.label(heads[i]);
            head.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
            if (i > 0) head.setMinWidth(Region.USE_PREF_SIZE);
            GridPane.setHalignment(head, i == 0 ? javafx.geometry.HPos.LEFT : javafx.geometry.HPos.RIGHT);
            table.add(head, i, 0);
        }
        int at = 1;
        for (PartnersView.Row r : rows) {
            final int line = at++;
            Kept.scope("nation:" + r.nation(), () -> {
                table.add(nationLink(r.name(), r.nation()), 0, line);
                table.add(figureCell(r.sold() > 0 ? trade.d(r.sold()) : "–", r.sold() > 0), 1, line);
                table.add(figureCell(r.bought() > 0 ? trade.d(r.bought()) : "–", r.bought() > 0), 2, line);
                table.add(figureCell(trade.signedD(r.sold() - r.bought()), true), 3, line);
            });
        }
        return table;
    }

    private static Label figureCell(String words, boolean there) {
        Label l = Kept.label(words);
        l.setStyle(Palette.figure(Palette.SIZE_LABEL, there ? Palette.TEXT_HEAD : Palette.TEXT_MUTED));
        l.setMinWidth(Region.USE_PREF_SIZE);
        GridPane.setHalignment(l, javafx.geometry.HPos.RIGHT);
        return l;
    }

    /** The line under the table: how many nations, the sums, and the trade that no partner took. */
    private String totals(PartnersView.Table table, boolean month) {
        PartnersView.Totals t = table.totals();
        StringBuilder s = new StringBuilder("Sold to ").append(t.nationsSoldTo()).append(t.nationsSoldTo() == 1 ? " nation" : " nations")
                .append(" (").append(trade.d(t.sold())).append("), bought from ").append(t.nationsBoughtFrom())
                .append(t.nationsBoughtFrom() == 1 ? " nation" : " nations").append(" (").append(trade.d(t.bought())).append(")");
        if (month && (t.noPartnerSold() > 0 || t.noPartnerBought() > 0)) {
            s.append(". With no partner: ");
            if (t.noPartnerSold() > 0) s.append(trade.d(t.noPartnerSold())).append(" sold");
            if (t.noPartnerSold() > 0 && t.noPartnerBought() > 0) s.append(", ");
            if (t.noPartnerBought() > 0) s.append(trade.d(t.noPartnerBought())).append(" bought");
        }
        return s.append('.').toString();
    }

    /** A nation's name as a door to its page. */
    private Label nationLink(String name, int number) {
        Label l = Kept.label(name);
        String rest = Palette.words(Palette.SIZE_LABEL + 1, Palette.ACCENT) + " -fx-cursor: hand;";
        String over = rest + " -fx-underline: true;";
        // Kept (KP6): the look the pointer calls for is chosen from isHover() where it is set; handlers set, not added; the tooltip told.
        l.setStyle(l.isHover() ? over : rest);
        l.setMinWidth(0);
        l.setMaxWidth(Double.MAX_VALUE);
        l.setWrapText(ui.narrowNow());
        Kept.give(l.onMouseEnteredProperty(), e -> l.setStyle(over));
        Kept.give(l.onMouseExitedProperty(), e -> l.setStyle(rest));
        Kept.give(l.onMouseClickedProperty(), e -> {
            e.consume();
            open(number);
        });
        Kept.tip(l, name, TradeScreen.DEFAULT_TIP_MILLIS);
        return l;
    }

    /** Tonnes as the haul column writes them: "840 t", "12.4 kt", "3.20 Mt". */
    static String tonnes(double t) {
        if (!(t > 0)) return "0 t";
        if (t >= 1e6) return String.format("%.2f Mt", t / 1e6);
        if (t >= 1e4) return String.format("%.1f kt", t / 1e3);
        return String.format("%,.0f t", t);
    }

    /** The mark a figure carries: a published figure none, a projection a half-moon, the game's estimate a ring (NationsMap's). */
    static String markWords(int mark) {
        return mark == WorldData.MARK_PROJECTED ? " ◐" : mark == WorldData.MARK_ESTIMATE ? " ○" : "";
    }

    /** A power of ten of the share of the world's use, as the chart's axis writes it: "10%", "1%", "0.1%", "0.001%". */
    static String tickWords(double share) {
        double pct = share * 100;
        return (pct >= 1 ? String.format("%.0f", pct) : new java.text.DecimalFormat("0.######").format(pct)) + "%";
    }

    /** A share of the world's use, to the places it needs: "12%", "2.1%", "0.04%", "0.0013%". */
    static String shareWords(double share) {
        if (!Double.isFinite(share)) return "–";
        double pct = share * 100;
        if (pct >= 10) return String.format("%.0f%%", pct);
        if (pct >= 1) return String.format("%.1f%%", pct);
        if (pct >= .01) return String.format("%.2f%%", pct);
        return String.format("%.4f%%", pct);
    }

    /* =====================================================================
       WHERE THE NEXT UNIT GOES
       ===================================================================== */

    static final String NEXT_INFO = "Sell more of a good and the best buyers abroad each net a little less for the next one; at some volume a "
            + "farther buyer is worth the freight and joins in. The violet line is what the next unit nets here at each volume, the share of the "
            + "world's use a year across (a log scale: each tick is ten times the one before); the dashed one is the same once the world's own "
            + "prices have answered to that much more selling. The dot is where the city sold last month, and the ticks are where the next buyers join.";

    static final String SELL_INFO = "The buyers that took what the city sold last month. The city sells where the next unit nets most, so each "
            + "buyer takes until the next unit would net more somewhere else, and every buyer taking nets the same. A farther buyer joins when "
            + "the city sells enough to bring that level down to what it would net there.";

    static final String BUY_INFO = "The nations that sold what the city bought last month, cheapest landed cost first: the price at the nation's "
            + "mill, the freight to the city, and the same level for every seller taking. A dearer seller joins when the city buys enough to need it.";

    static final String BAND_INFO = "The floor is what the world would net the city for the next unit at the volume it sold last month: the best "
            + "buyer's price less the haul, and less what the world's own prices have answered to the selling. The ceiling is what the world would "
            + "charge to bring one in at the volume it bought. The city's market sits between them, with the railway's freight moving both ends.";

    static final String MOVES_INFO = "Three things take from what the next unit nets. The city's own selling pushes the nearest buyers' prices "
            + "down as they take more; the world's answer is how far its prices have fallen (or risen) to the city selling more than it buys; "
            + "and the freight is the haul to the first buyer, which every unit pays.";

    /** The second card and the three under it, for the good chosen. */
    private void nextSection(VBox page) {
        PartnersView.Goods goods = PartnersView.goods(game());
        if (goods.sold().isEmpty() && goods.others().isEmpty()) return;
        List<Good> all = new ArrayList<>(goods.sold());
        all.addAll(goods.others());
        if (good == null || !all.contains(good)) good = goods.sold().isEmpty() ? goods.others().get(0) : goods.sold().get(0);
        PartnersView.GoodBoard board = PartnersView.good(game(), good);
        if (board == null) return;
        // Kept (KP6): the board of a good is a scope keyed by the good - another good picked is another set of cards (a seller's card or a
        // buyer's, a chart or none) - and each card a scope of its own within it.
        Kept.scope("good:" + good.name(), () -> {
            page.getChildren().add(Kept.scope("next", () -> nextCard(goods, board)));
            VBox sell = Kept.scope("sell now", () -> sellNowCard(board)), band = Kept.scope("band", () -> bandCard(board)),
                    moves = Kept.scope("moves", () -> movesCard(board));
            page.getChildren().add(ui.narrowNow() ? PanelPieces.cards(true, 1, List.of(sell, band, moves)) : row(sell, band, moves));
        });
    }

    /** WHERE THE NEXT UNIT GOES: the good's chips, the chart, its key. */
    private VBox nextCard(PartnersView.Goods goods, PartnersView.GoodBoard board) {
        Good g = board.good();
        boolean narrow = ui.narrowNow();
        // UX12: in the panel the title has its line, and the good is said by its chips and the chart's caption.
        String title = "WHERE THE NEXT " + g.unit().toUpperCase() + " GOES";
        VBox c = narrow ? card(cardHead(Icons.ofGood(g), Palette.BUSINESS, title, NEXT_INFO, null))
                : card(cardHead(Icons.ofGood(g), Palette.BUSINESS, title, NEXT_INFO, quiet(g.label() + " · what the next one nets here, by how much we sell")));
        c.getChildren().add(Kept.scope("chips", () -> goodChips(goods, g)));
        WorldMarket.Curve curve = board.curve();
        List<WorldMarket.Curve.Point> pts = curve.points();
        if (pts.size() < 2) {
            c.getChildren().add(Kept.scope("no line", () -> muted(curve.sinks().isEmpty() || !g.exportable()
                    ? "Nobody abroad buys " + g.label().toLowerCase() + " from this city, so there is no line of what the next one nets. Who sells it to us is below."
                    : "The buyers are too few to draw a line.")));
            return c;
        }
        double[] xs = new double[pts.size()], net = new double[pts.size()], world = new double[pts.size()];
        for (int i = 0; i < xs.length; i++) {
            xs[i] = pts.get(i).share();
            net[i] = board.inCityMoney(pts.get(i).net());
            world[i] = board.inCityMoney(pts.get(i).world());
        }
        CurveChart.Dot city = null;
        double sold = board.exportUnits(), level = curve.netAt(sold);
        if (sold > 0 && Double.isFinite(level)) {
            city = new CurveChart.Dot(curve.shareOfWorldUse(sold), board.inCityMoney(level),
                    "we sold " + volume(sold, g) + " a month · nets " + trade.unitD(board.inCityMoney(level)));
        }
        List<CurveChart.Join> joins = new ArrayList<>();
        Nations nations = game().getNations();
        for (WorldMarket.Curve.Sink s : curve.nextBuyers(sold, 12)) joins.add(new CurveChart.Join(s.joinsAtShare(), nations.name(s.buyer())));
        // Kept (KP6): the chart is made once in its scope and told its figures at every draw (set()), laid out again only where one moved.
        CurveChart chart = Kept.of(CurveChart.class, CurveChart::new);
        chart.plain(narrow);
        chart.set(xs, net, world, city, joins, trade::unitD, PartnersPage::tickWords);
        c.getChildren().add(chart);
        if (narrow) {
            // UX12: the words the chart would hang over the line are the key's: where we sold, and the buyers that join, by their place.
            StringBuilder next = new StringBuilder();
            for (int i = 0; i < Math.min(3, joins.size()); i++) {
                next.append(i > 0 ? ", " : "").append(joins.get(i).name()).append(" at ").append(shareWords(joins.get(i).share()));
            }
            String sells = city == null ? null : city.words().replaceFirst("^we sold ", ""), buyers = joins.isEmpty() ? null : next.toString();
            c.getChildren().add(Kept.scope("key", () -> panelKey(sells, buyers)));
        } else {
            c.getChildren().add(Kept.scope("key", this::chartKey));
        }
        return c;
    }

    /** The chart's key in the panel (UX12): one entry a line, the words of the dot and of the ticks in theirs, each wrapping at the card's width. */
    private Node panelKey(String sold, String joins) {
        VBox key = Kept.column(4, lineKey(Palette.BUSINESS, false, "what the next one nets, as we sell more"),
                lineKey(Palette.BUSINESS_LIGHT, true, "the same once the world's prices have answered"));
        key.getChildren().add(Kept.scope("dot", () -> keyWords(Palette.TEXT_HEAD, sold == null ? "where we sold last month" : "where we sold last month: " + sold)));
        key.getChildren().add(Kept.scope("ticks", () -> keyWords(Palette.TEXT_MUTED, joins == null ? "where the next buyers join"
                : "where the next buyers join: " + joins + " of the world's use")));
        return key;
    }

    private static HBox keyWords(String colour, String words) {
        HBox entry = Pieces.keySwatch(colour, words, false, Palette.SIZE_LABEL);
        for (Node n : entry.getChildren()) {
            if (n instanceof Label l) {
                l.setWrapText(true);
                l.setMinWidth(0);
            }
        }
        return entry;
    }

    /** The chips: the goods the city sold abroad (the first few), the good chosen, and "every good" to open the rest. */
    private Node goodChips(PartnersView.Goods goods, Good chosen) {
        List<Good> first = new ArrayList<>(goods.sold().subList(0, Math.min(GOOD_CHIPS, goods.sold().size())));
        if (!first.contains(chosen)) first.add(chosen);
        VBox box = Kept.column(6);
        box.getChildren().add(Kept.scope("first", () -> goodStrip(first, chosen, true)));
        boolean open = trade.openLines.contains("partners:goods");
        List<Good> rest = new ArrayList<>();
        for (Good g : goods.sold()) if (!first.contains(g)) rest.add(g);
        for (Good g : goods.others()) if (!first.contains(g)) rest.add(g);
        if (!rest.isEmpty()) {
            // Kept (KP6): the rest of the goods, when the fold is open, and the door that opens it are scopes of their own.
            if (open) box.getChildren().add(Kept.scope("rest", () -> goodStrip(rest, chosen, false)));
            box.getChildren().add(Kept.scope("every good", () -> door(open ? "fewer goods" : "every good (" + rest.size() + " more)", Palette.ACCENT, () -> {
                if (!trade.openLines.remove("partners:goods")) trade.openLines.add("partners:goods");
                trade.showForeignMenu();
            })));
        }
        return box;
    }

    private FlowPane goodStrip(List<Good> list, Good chosen, boolean leftAligned) {
        String[] names = new String[list.size()];
        for (int i = 0; i < names.length; i++) names[i] = list.get(i).label();
        FlowPane strip = chipStrip(names, chosen.label(), Palette.SIZE_LABEL, name -> {
            for (Good g : list) if (g.label().equals(name)) good = g;
            trade.showForeignMenu();
        });
        strip.setAlignment(Pos.CENTER_LEFT);
        return strip;
    }

    /** The chart's key: the month's line, the world's, the dot and the ticks. */
    private Node chartKey() {
        return TradeScreen.keyRow(lineKey(Palette.BUSINESS, false, "what the next one nets, as we sell more"),
                lineKey(Palette.BUSINESS_LIGHT, true, "the same once the world's prices have answered"),
                TradeScreen.swatch(Palette.TEXT_HEAD, "where we sold last month"),
                TradeScreen.swatch(Palette.TEXT_MUTED, "where the next buyers join"));
    }

    private static HBox lineKey(String colour, boolean dashed, String name) {
        // Kept (KP6): a scope keyed by the entry, so the line that is dashed and the one that is not are each always the same node.
        return Kept.scope("lineKey:" + name, () -> {
            Line l = Kept.of(Line.class, Line::new);
            l.setStartX(0);
            l.setStartY(6);
            l.setEndX(22);
            l.setEndY(6);
            l.setStroke(Color.web(colour));
            l.setStrokeWidth(2.5);
            // Set, not added to: a kept line is handed back with last month's dashes.
            if (dashed) l.getStrokeDashArray().setAll(5.0, 3.0);
            else l.getStrokeDashArray().clear();
            Label n = Kept.label(name);
            n.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_LABEL));
            Pane sample = Kept.plain(l);
            sample.setMinSize(22, 12);
            Pieces.prefSize(sample, 22, 12);
            sample.setMaxSize(22, 12);
            HBox item = Kept.row(6, sample, n);
            item.setAlignment(Pos.CENTER_LEFT);
            return item;
        });
    }

    /** A card whose head has `right` at its right on the wide page; in the panel the title has its line and `right` is under it (UX12). */
    private VBox headed(String svg, String colour, String title, String info, Node right) {
        return ui.narrowNow() && right != null ? card(cardHead(svg, colour, title, info, null), right) : card(cardHead(svg, colour, title, info, right));
    }

    /* ----- AT WHAT WE SELL NOW ----- */

    /** AT WHAT WE SELL NOW (or, for a good the city only buys, WHO SELLS IT TO US). */
    private VBox sellNowCard(PartnersView.GoodBoard b) {
        WorldMarket.Curve curve = b.curve();
        Good g = b.good();
        boolean sells = g.exportable() && !curve.sinks().isEmpty();
        // Kept (KP6): the buyers' card and the sellers' are scopes of their own, since a good has one or the other.
        return sells ? Kept.scope("buyers", () -> buyersCard(b)) : Kept.scope("sellers", () -> sellersCard(b));
    }

    /** AT WHAT WE SELL NOW, for a good the city can sell: the buyers that took what it sold, or the first it would find. */
    private VBox buyersCard(PartnersView.GoodBoard b) {
        WorldMarket.Curve curve = b.curve();
        Nations nations = game().getNations();
        Good g = b.good();
        VBox c = headed(Icons.ofGood(g), Palette.BUSINESS, "AT WHAT WE SELL NOW", SELL_INFO,
                quiet(b.exportUnits() > 0 ? volume(b.exportUnits(), g) + " a month" : "nothing sold last month"));
        double x = b.exportUnits();
        if (!(x > 0)) {
            WorldMarket.Curve.Sink first = curve.sinks().get(0);
            c.getChildren().add(Kept.scope("none sold", () -> line("The city sold none of it last month.", null)));
            c.getChildren().add(Kept.scope("first buyer", () -> line("The first buyer would be " + nations.name(first.buyer()) + ", netting " + trade.unitD(b.inCityMoney(first.netback()))
                    + " a " + g.unit() + ", then " + joinedWords(curve, 0, 3) + ".", null)));
            addBought(c, b);
            return c;
        }
        WorldMarket.Curve.Level level = curve.levelAt(x);
        List<PartnersView.Part> taking = PartnersView.buyers(curve, x);
        String nets = trade.unitD(b.inCityMoney(level.level()));
        int shown = Math.min(LIST_ROWS, taking.size());
        for (int i = 0; i < shown; i++) {
            PartnersView.Part p = taking.get(i);
            // Kept (KP6): a row a buyer, a scope keyed by the nation.
            c.getChildren().add(Kept.scope("buyer:" + p.nation(), () -> cardLine(nations.name(p.nation()) + " · " + shareOfSale(p.share()), "nets " + nets, null)));
        }
        if (taking.size() > shown) {
            double rest = 0;
            for (PartnersView.Part p : taking.subList(shown, taking.size())) rest += p.share();
            final double restShare = rest;
            c.getChildren().add(Kept.scope("more buyers", () -> muted("+ " + (taking.size() - shown) + " more buyers, " + shareOfSale(restShare) + " between them, netting the same.")));
        }
        // UX12: in the panel what the (i) says, and the next buyers the chart's key names, are not said again here.
        if (!ui.narrowNow()) c.getChildren().add(Kept.scope("same", () -> line("Every buyer nets the same: we sell to each until the next unit would net more somewhere else.", null)));
        List<WorldMarket.Curve.Sink> next = curve.nextBuyers(x, 3);
        if (!next.isEmpty() && !ui.narrowNow()) {
            StringBuilder s = new StringBuilder("Next to buy: ");
            for (int i = 0; i < next.size(); i++) {
                if (i > 0) s.append(", ");
                s.append(nations.name(next.get(i).buyer())).append(" at ").append(shareWords(next.get(i).joinsAtShare())).append(" of the world's use");
            }
            c.getChildren().add(Kept.scope("next to buy", () -> muted(s.append('.').toString())));
        }
        addBought(c, b);
        return c;
    }

    /** "the first three sinks after k": "Cuba at 2.1% of the world's use, ..." for the buyers that would take it first. */
    private String joinedWords(WorldMarket.Curve curve, int from, int count) {
        Nations nations = game().getNations();
        StringBuilder s = new StringBuilder();
        List<WorldMarket.Curve.Sink> sinks = curve.sinks();
        for (int i = from + 1; i < Math.min(sinks.size(), from + 1 + count - 1); i++) {
            if (s.length() > 0) s.append(", ");
            s.append(nations.name(sinks.get(i).buyer())).append(" at ").append(shareWords(sinks.get(i).joinsAtShare()));
        }
        return s.length() == 0 ? "no one else" : s + " of the world's use";
    }

    /** A volume with its unit: "46 cubic metres", "1.5 tonnes", "0.40 vans". */
    static String volume(double units, Good g) {
        String n = units >= 10 ? shortNumber(units) : units >= 1 ? String.format("%.1f", units) : String.format("%.2f", units);
        return n + " " + g.unit() + (Math.abs(units - 1) < 1e-9 ? "" : "s");
    }

    /** A share of what the city sold: "89%", "7%", "0.4%". */
    static String shareOfSale(double share) {
        double pct = share * 100;
        if (pct >= 1) return String.format("%.0f%%", pct);
        return String.format("%.1f%%", pct);
    }

    /** Under the buyers, what the city bought of the same good, when it did: who sold it and what it landed at. */
    private void addBought(VBox c, PartnersView.GoodBoard b) {
        WorldMarket.Curve curve = b.curve();
        if (!(b.importUnits() > 0) || curve.sellers().isEmpty()) return;
        Nations nations = game().getNations();
        List<PartnersView.Part> from = PartnersView.sellers(curve, b.importUnits());
        if (from.isEmpty()) return;
        StringBuilder s = new StringBuilder("It also bought ").append(volume(b.importUnits(), b.good())).append(" a month, from ");
        for (int i = 0; i < Math.min(3, from.size()); i++) {
            if (i > 0) s.append(", ");
            s.append(nations.name(from.get(i).nation())).append(' ').append(shareOfSale(from.get(i).share()));
        }
        if (from.size() > 3) s.append(" and ").append(from.size() - 3).append(" more");
        s.append(", landed at ").append(trade.unitD(b.inCityMoney(curve.costLevelAt(b.importUnits()).level()))).append('.');
        c.getChildren().add(Kept.scope("bought", () -> muted(s.toString())));
    }

    /** WHO SELLS IT TO US: for a good the city only buys, the sellers at what it buys now, and the next to sell. */
    private VBox sellersCard(PartnersView.GoodBoard b) {
        WorldMarket.Curve curve = b.curve();
        Nations nations = game().getNations();
        Good g = b.good();
        VBox c = headed(Icons.ofGood(g), Palette.BUSINESS_DARK, "WHO SELLS IT TO US", BUY_INFO,
                quiet(b.importUnits() > 0 ? volume(b.importUnits(), g) + " a month" : "nothing bought last month"));
        if (curve.sellers().isEmpty()) {
            c.getChildren().add(Kept.scope("nobody", () -> line("Nobody abroad sells it to this city, and the city sells none abroad.", null)));
            return c;
        }
        double m = b.importUnits();
        if (!(m > 0)) {
            WorldMarket.Curve.Seller first = curve.sellers().get(0);
            c.getChildren().add(Kept.scope("none bought", () -> line("The city bought none of it last month.", null)));
            c.getChildren().add(Kept.scope("cheapest", () -> line("The cheapest seller is " + nations.name(first.nation()) + ", landed here at "
                    + trade.unitD(b.inCityMoney(first.landed())) + " a " + g.unit() + ".", null)));
            return c;
        }
        WorldMarket.Curve.Level level = curve.costLevelAt(m);
        List<PartnersView.Part> from = PartnersView.sellers(curve, m);
        String cost = trade.unitD(b.inCityMoney(level.level()));
        int shown = Math.min(LIST_ROWS, from.size());
        for (int i = 0; i < shown; i++) {
            PartnersView.Part p = from.get(i);
            // Kept (KP6): a row a seller, a scope keyed by the nation.
            c.getChildren().add(Kept.scope("seller:" + p.nation(), () -> cardLine(nations.name(p.nation()) + " · " + shareOfSale(p.share()), "lands at " + cost, null)));
        }
        if (from.size() > shown) c.getChildren().add(Kept.scope("more sellers", () -> muted("+ " + (from.size() - shown) + " more sellers at the same landed cost.")));
        if (!ui.narrowNow()) c.getChildren().add(Kept.scope("same", () -> line("Every seller asks the same landed: we buy from each until the next unit would cost less somewhere else.", null)));
        int taking = level.taking();
        if (taking < curve.sellers().size() && !ui.narrowNow()) {
            StringBuilder s = new StringBuilder("Next to sell: ");
            List<WorldMarket.Curve.Seller> next = curve.sellers().subList(taking, Math.min(curve.sellers().size(), taking + 3));
            for (int i = 0; i < next.size(); i++) {
                if (i > 0) s.append(", ");
                s.append(nations.name(next.get(i).nation())).append(" at ").append(shareWords(next.get(i).joinsAtShare())).append(" of the world's use");
            }
            c.getChildren().add(Kept.scope("next to sell", () -> muted(s.append('.').toString())));
        }
        return c;
    }

    /* ----- THE BAND THIS MONTH ----- */

    /** THE BAND THIS MONTH: the floor, the price here, the ceiling, each with where it comes from. */
    private VBox bandCard(PartnersView.GoodBoard b) {
        Nations nations = game().getNations();
        Good g = b.good();
        VBox c = headed(Icons.ofGood(g), Palette.ORE, "THE BAND THIS MONTH", BAND_INFO, quiet(Money.ours() + " a " + g.unit()));
        boolean any = false;
        // Kept (KP6): a row a figure the market has, a scope keyed by its name, which the rows that come and go leave alone.
        if (Double.isFinite(b.floor())) {
            any = true;
            c.getChildren().add(bandRow("The floor", trade.unitD(b.inCityMoney(b.floor())),
                    "set by " + nations.name(b.floorNation()) + ": what the buyers abroad net us for the next one, at what we sell now."));
        }
        if (Double.isFinite(b.sellsAt())) {
            any = true;
            c.getChildren().add(bandRow("We sell it at", trade.unitD(b.sellsAt()),
                    "what the market pays for one this month: the floor, in " + trade.sym() + ", with the railway's freight on it."));
        }
        if (Double.isFinite(b.buysAt())) {
            any = true;
            c.getChildren().add(bandRow("We buy it at", trade.unitD(b.buysAt()),
                    "what the market charges to bring one in this month: the ceiling, in " + trade.sym() + ", with the freight on it."));
        }
        if (Double.isFinite(b.ceiling())) {
            any = true;
            c.getChildren().add(bandRow("The ceiling", trade.unitD(b.inCityMoney(b.ceiling())),
                    "set by " + nations.name(b.ceilingNation()) + ": what the cheapest seller abroad would ask to land one here."));
        }
        if (!any) c.getChildren().add(Kept.scope("no band", () -> muted("The world neither buys nor sells this from the city: there is no band.")));
        return c;
    }

    /** A figure of the band with where it comes from: under it on the wide page, behind its (i) in the panel (UX12). */
    private Node bandRow(String name, String figure, String reason) {
        return Kept.<Node>scope("band:" + name, () -> {
            if (ui.narrowNow()) return cardLine(name, figure, null, reason);
            HBox top = cardLine(name, figure, null);
            return Kept.column(1, top, muted(reason));
        });
    }

    /* ----- WHAT MOVES IT ----- */

    /** WHAT MOVES IT: our own selling, the world's answer, the freight to the first buyer, each a small diverging line in D$ a unit. */
    private VBox movesCard(PartnersView.GoodBoard b) {
        Good g = b.good();
        VBox c = headed(Icons.ofGood(g), Palette.BUSINESS, "WHAT MOVES IT", MOVES_INFO, quiet(Money.ours() + " a " + g.unit() + " off what the next one nets"));
        PartnersView.Moves m = b.moves();
        List<Pieces.Force> rows = new ArrayList<>();
        double scale = 0;
        scale = add(rows, scale, "Our own selling", b.inCityMoney(m.own()), "the month's line at what we sell, against at none");
        scale = add(rows, scale, "The world's answer", b.inCityMoney(m.world()), "how far its prices answer by January to what we sell, less what we buy");
        scale = add(rows, scale, "Freight to the first buyer", b.inCityMoney(m.freight()), "the haul to " + firstBuyer(b) + ", paid on every unit");
        if (rows.isEmpty()) {
            c.getChildren().add(Kept.scope("nothing moves", () -> muted("Nothing moves it: the world has no buyer for this from the city.")));
            return c;
        }
        final double barScale = scale;
        c.getChildren().add(Kept.scope("bars", () -> divergingBars(rows, barScale * 1.05, 150, 82, Palette.BUSINESS_LIGHT, Palette.BUSINESS,
                "‹ takes off", "adds ›", this::signedUnit)));
        return c;
    }

    private String firstBuyer(PartnersView.GoodBoard b) {
        return b.curve().sinks().isEmpty() ? "the first buyer" : game().getNations().name(b.curve().sinks().get(0).buyer());
    }

    private double add(List<Pieces.Force> rows, double scale, String name, double value, String sentence) {
        if (!Double.isFinite(value)) return scale;
        // UX12: in the panel the sentence is behind the row's (i), not under its name.
        boolean narrow = ui.narrowNow();
        rows.add(new Pieces.Force(name, value, false, false, narrow ? sentence : null, narrow ? null : sentence));
        return Math.max(scale, Math.abs(value));
    }

    /** A difference in D$ a unit, signed, with a true minus. */
    private String signedUnit(double thousands) {
        String shown = trade.unitD(Math.abs(thousands));
        if (Math.abs(thousands) < 1e-9) return shown;
        return (thousands < 0 ? "−" : "+") + shown;
    }

    /* =====================================================================
       OUR PARTNERS, DOCKED (UX22, mockup 14; the Overview's strip of five door cards until then)

       The month's five biggest partners, a flag each and what was sold it and bought from it, with where the next kilo of the good
       the city sold most would go. Beside the panel (TradeScreen docks it, PageDock) or a card of the wide Overview's own column.
       WHY. The strip took a row of the Overview, in the panel five lines under the goods; docked, the partners stay in sight beside
       the figures they explain. A figure is a label that is never cut: the column it stands in is as wide as it, and the name beside
       it wraps instead.
       ===================================================================== */

    static final String STRIP_INFO = "The five nations the city traded most with in the month last counted, sold and bought together. Tap one "
            + "for its page, or the door for all of them.";

    /** Whether the month's table has a partner to show. */
    boolean dockShows() {
        PartnersView.Table table = PartnersView.table(game(), PartnersView.Span.MONTH);
        return table != null && !table.rows().isEmpty();
    }

    /**
     * OUR PARTNERS THIS MONTH as a docked card (`docked`) or a card of the wide page's column: the top five of the month's table, each a
     * flag (the page's own), its name and how far it is and what its money is, and the two figures at the right; under them where the
     * next kilo of the good sold most would go. Null where there is no partner.
     */
    VBox dockCard(boolean docked) {
        PartnersView.Table table = PartnersView.table(game(), PartnersView.Span.MONTH);
        if (table == null || table.rows().isEmpty()) return null;
        List<Node> body = new ArrayList<>();
        for (PartnersView.Row r : table.rows().subList(0, Math.min(5, table.rows().size()))) {
            // Kept (KP6): a row a nation, a scope keyed by it, which the nations that come into the five and leave it leave alone.
            body.add(Kept.scope("partner:" + r.nation(), () -> dockRow(r)));
        }
        String next = nextKilo();
        if (next != null) body.add(Kept.scope("next", () -> {
            Label l = Kept.label(next);
            l.setWrapText(true);
            l.setMinWidth(0);
            l.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_LABEL) + " -fx-padding: 6 0 0 0; -fx-border-color: " + Palette.EDGE + "; -fx-border-width: 1 0 0 0;");
            return l;
        }));
        Node door = Kept.scope("all", () -> door("All the partners", Palette.ACCENT, () -> trade.open(TradeScreen.PARTNERS)));
        body.add(door);
        return PanelPieces.dockCard(Icons.FLAG, Palette.BUSINESS, "OUR PARTNERS THIS MONTH", Kept.scope("info", () -> infoButton(STRIP_INFO, true)), docked,
                body.toArray(new Node[0]));
    }

    /** One partner of the card: its flag, its name (a door to its page) over how far and its money, and what was sold it over what was bought from it. */
    private Node dockRow(PartnersView.Row r) {
        Label name = Kept.label(r.name());
        name.setStyle(Palette.strong(Palette.SIZE_HEADING, Palette.TEXT_HEAD));
        name.setWrapText(true);
        name.setMinWidth(0);
        String far = Double.isFinite(r.distanceKm()) ? String.format("%,.0f km", r.distanceKm()) + " · " : "";
        Label small = Kept.label(far + "its money " + (r.mark().isEmpty() ? "–" : r.mark())
                + (Double.isFinite(r.dollarsPerUnit()) ? " · 1 = " + Money.write(fxRate(r.dollarsPerUnit())) : ""));
        small.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
        small.setWrapText(true);
        small.setMinWidth(0);
        VBox who = Kept.column(1, name, small);
        who.setMinWidth(0);
        HBox.setHgrow(who, Priority.ALWAYS);
        VBox money = Kept.column(1);
        if (r.sold() > 0) money.getChildren().add(Kept.scope("sold", () -> figureLine("sold " + trade.d(r.sold()), Palette.GOOD)));
        if (r.bought() > 0) money.getChildren().add(Kept.scope("bought", () -> figureLine("bought " + trade.d(r.bought()), Palette.TEXT_HEAD)));
        money.setAlignment(Pos.TOP_RIGHT);
        money.setMinWidth(Region.USE_PREF_SIZE);
        HBox row = Kept.row(Palette.GAP, Pieces.icon(Icons.FLAG, Palette.BUSINESS, 16), who, money);
        row.setAlignment(Pos.TOP_LEFT);
        Kept.give(row.cursorProperty(), javafx.scene.Cursor.HAND);
        Kept.give(row.onMouseClickedProperty(), e -> open(r.nation()));
        return row;
    }

    /** A figure of a partner's row: never cut, never wrapped. */
    private static Label figureLine(String words, String tone) {
        Label l = Kept.label(words);
        l.setStyle(Palette.figure(Palette.SIZE_LABEL + 1, tone));
        l.setMinWidth(Region.USE_PREF_SIZE);
        l.setAlignment(Pos.CENTER_RIGHT);
        return l;
    }

    /**
     * Where the next kilo of the good the city sold most would go: who takes it now and who joins next as it sells more, from the
     * good's board (PartnersView.good: its curve of buyers). Null where nothing was sold abroad.
     */
    private String nextKilo() {
        PartnersView.Goods goods = PartnersView.goods(game());
        if (goods.sold().isEmpty()) return null;
        Good g = goods.sold().get(0);
        PartnersView.GoodBoard board = PartnersView.good(game(), g);
        if (board == null || !(board.exportUnits() > 0) || board.curve().sinks().isEmpty()) return null;
        Nations nations = game().getNations();
        WorldMarket.Curve curve = board.curve();
        double x = board.exportUnits();
        List<PartnersView.Part> taking = PartnersView.buyers(curve, x);
        if (taking.isEmpty()) return null;
        List<String> takers = new ArrayList<>();
        for (PartnersView.Part p : taking.subList(0, Math.min(3, taking.size()))) takers.add(nations.name(p.nation()));
        String nets = trade.unitD(board.inCityMoney(curve.levelAt(x).level()));
        StringBuilder s = new StringBuilder(g.label()).append(taking.size() == 1 ? " goes all to " : " goes to ").append(listed(takers, ", ", " and "))
                .append(taking.size() > 3 ? " and " + (taking.size() - 3) + " more" : "").append(", at ").append(nets).append(" a ").append(g.unit()).append('.');
        List<WorldMarket.Curve.Sink> after = curve.nextBuyers(x, 3);
        if (!after.isEmpty()) {
            List<String> names = new ArrayList<>();
            for (WorldMarket.Curve.Sink sink : after) names.add(nations.name(sink.buyer()));
            s.append(" Next to buy: ").append(names.size() == 1 ? names.get(0) : names.get(0) + ", then " + listed(names.subList(1, names.size()), ", ", " and "))
                    .append(", as we sell more.");
        }
        return s.toString();
    }

    /** "A", "A and B", "A, B and C". */
    private static String listed(List<String> names, String comma, String and) {
        if (names.size() == 1) return names.get(0);
        return String.join(comma, names.subList(0, names.size() - 1)) + and + names.get(names.size() - 1);
    }

    /** "to 38 nations" / "from 24 nations" for the five figures' notes, or null where the month's table has none. */
    String reachWords(boolean sold) {
        PartnersView.Table table = PartnersView.table(game(), PartnersView.Span.MONTH);
        if (table == null) return null;
        int n = sold ? table.totals().nationsSoldTo() : table.totals().nationsBoughtFrom();
        return n > 0 ? (sold ? "to " : "from ") + n + (n == 1 ? " nation" : " nations") : null;
    }

    /* =====================================================================
       A NATION'S PAGE
       ===================================================================== */

    static final String FIGURES_INFO = "The nation's own measures for this year, from the world file the game was built on: its output, its people "
            + "and the output a head, each with its rank among all of them, its growth and prices this year, and its money. A ring or a half-moon "
            + "beside a figure means the game estimated or projected it; none means a published figure. They are the very rows the map card shows.";

    /**
     * The line that says the partners' month is not Trade's sold and bought abroad (TPF1): those are the balance of payments' month,
     * the month before this one, with the services no nation is named for (ForeignAccounts.getExports(), TradeFoot).
     */
    static final String OURS_NOT_THE_ACCOUNTS = "This month's are the goods just traded; Trade's sold and bought abroad are the "
            + "month before, as the books were struck, with the services no nation is named for, so the two do not match.";

    /** Written when drawn, so the city's money is named with the sign the city chose (FM1). */
    static String oursInfo() {
        return "What the city sold this nation and bought from it, in " + Money.ours() + " and in tonnes, this month and so far this year, "
                + "and by good. Sold goes to the right of the bars and bought to the left, as on the Overview. The finished years are the history's. "
                + OURS_NOT_THE_ACCOUNTS;
    }

    /** Written when drawn, so the city's money is named with the sign the city chose (FM1). */
    static String moneyInfo() {
        return "What this nation's money is worth against the US$ and in " + Money.ours() + ", its central bank's policy rate where it is one of "
                + "the eight the vault can hold, and what the vault holds of it and the city owes in it.";
    }

    static final String LAND_INFO = "Land is bought from the nation it lies in, at that nation's land price, in its money. The factor is its price "
            + "against Canada's, the reference; the published price is the nation's own a hectare. The mark says how sure the table is of it.";

    static final String BESIDE_INFO = "For comparison only: the city's GDP converted to real 2015 US$, the unit the nations' output is counted in, "
            + "set beside the nation's. Nothing in the city's economy reads it.";

    private void nationPage(VBox page, PartnersView.Page p) {
        if (ui.narrowNow()) {
            nationRows(page, p);
            return;
        }
        // Kept (KP6): each card a scope of its own.
        page.getChildren().add(Kept.scope("head", () -> nationHead(p)));
        // the nation's own figures, money, land and the city beside it down the left; our trade with it, which is long, on the right
        VBox left = Kept.column(Palette.GAP_LOOSE, Kept.scope("figures", () -> figuresCard(p)), Kept.scope("money", () -> moneyCard(p)));
        if (Double.isFinite(p.landFactor())) left.getChildren().add(Kept.scope("land", () -> landCard(p)));
        left.getChildren().add(Kept.scope("beside", () -> besideCard(p)));
        page.getChildren().add(row(left, Kept.scope("ours", () -> oursCard(p))));
        HBox doors = Kept.row(Palette.GAP_LOOSE, door("All its measures", Palette.MONEY, () -> ui.rankingsScreen.openOn(p.iso3())),
                door("All partners", Palette.ACCENT, () -> {
                    nation = 0;
                    ui.innerScrollAt.remove("showForeignMenu:body");
                    trade.showForeignMenu();
                }));
        doors.setAlignment(Pos.CENTER_LEFT);
        page.getChildren().add(doors);
    }

    /** A nation's page in the panel (UX12): the way back, its figures, our trade with it, then its other cards one under another. */
    private void nationRows(VBox page, PartnersView.Page p) {
        page.getChildren().add(Kept.scope("head", () -> nationHead(p)));
        page.getChildren().add(Kept.scope("figures", () -> figureStrip(p)));
        // A card or a line: each a scope of its own, so neither is handed the other's nodes.
        page.getChildren().add(traded(p) ? Kept.scope("ours", () -> oursRows(p)) : Kept.scope("no trade",
                () -> PanelPieces.nothing("Nothing has been sold to " + p.name() + " or bought from it yet.")));
        List<Node> others = new ArrayList<>();
        others.add(Kept.scope("money", () -> moneyCard(p)));
        if (Double.isFinite(p.landFactor())) others.add(Kept.scope("land", () -> landCard(p)));
        others.add(Kept.scope("beside", () -> besideCard(p)));
        page.getChildren().add(PanelPieces.cards(true, 1, others));
        HBox doors = Kept.row(Palette.GAP_LOOSE, door("All its measures", Palette.MONEY, () -> ui.rankingsScreen.openOn(p.iso3())),
                door("All partners", Palette.ACCENT, () -> {
                    nation = 0;
                    ui.innerScrollAt.remove("showForeignMenu:body");
                    trade.showForeignMenu();
                }));
        doors.setAlignment(Pos.CENTER_LEFT);
        page.getChildren().add(doors);
    }

    /** What NationsMap writes for a figure the world file does not have: alone, in US$, and as each half of the year's growth and prices. */
    private static final String NO_FIGURE = "-", NO_DOLLARS = "US$-", NO_GROWTH = "- real", NO_PRICES = "- prices";

    /** The nation's figures in one strip (UX12): the map card's rows that are one figure each, the year's growth and prices two; its money is the money card's. */
    private Node figureStrip(PartnersView.Page p) {
        List<PanelPieces.Figure> out = figuresOf(p.figureRows());
        if (out.isEmpty()) return PanelPieces.nothing("The world file has no figures for " + p.name() + ".");
        VBox box = Kept.column(Palette.GAP, PanelPieces.heading("ITS FIGURES", FIGURES_INFO, String.valueOf(p.year())),
                PanelPieces.figures(out.subList(0, Math.min(8, out.size()))));
        if (Double.isFinite(p.distanceKm())) box.getChildren().add(Kept.scope("distance", () -> muted(String.format("%,.0f km from the city.", p.distanceKm()))));
        return box;
    }

    /** The strip's figures of the map card's rows: each that is a figure. */
    static List<PanelPieces.Figure> figuresOf(List<NationsMap.Row> rows) {
        List<PanelPieces.Figure> out = new ArrayList<>();
        for (NationsMap.Row r : rows) {
            String v = r.value();
            if (v == null || v.isEmpty() || NO_FIGURE.equals(v) || NO_DOLLARS.equals(v) || "Its money".equals(r.label()) || r.label().startsWith("Policy")) continue;
            if ("This year".equals(r.label())) {
                String[] two = v.split(" · ", 2);
                // A figure the file does not have is the words "- real" or "- prices" (NationsMap.percent()); "-0.9% prices" is a fall.
                if (!NO_GROWTH.equals(two[0])) out.add(PanelPieces.Figure.of("Real growth", two[0].replace(" real", ""), Palette.TEXT_HEAD, "this year"));
                if (two.length == 2 && !NO_PRICES.equals(two[1])) out.add(PanelPieces.Figure.of("Prices", two[1].replace(" prices", ""), Palette.TEXT_HEAD, "this year"));
                continue;
            }
            out.add(PanelPieces.Figure.of(r.label(), v, Palette.TEXT_HEAD, r.rank()));
        }
        return out;
    }

    /** Whether anything has crossed between the city and the nation: this month, this year or in a finished one. */
    private static boolean traded(PartnersView.Page p) {
        return p.monthSold() > 0 || p.monthBought() > 0 || p.yearSold() > 0 || p.yearBought() > 0 || !p.goods().isEmpty() || yearsTraded(p);
    }

    private static boolean yearsTraded(PartnersView.Page p) {
        return p.years().stream().anyMatch(y -> y.valueOut() > 0 || y.valueIn() > 0);
    }

    /** OUR TRADE WITH IT in the panel (UX12): the lines that are something, the goods as sold and bought, the finished years. */
    private Node oursRows(PartnersView.Page p) {
        VBox c = card(cardHead(Icons.LORRY, Palette.BUSINESS, "OUR TRADE WITH IT", oursInfo(), null));
        if (p.monthSold() > 0 || p.monthBought() > 0) {
            c.getChildren().add(Kept.scope("month", () -> cardLine("this month", "sold " + trade.d(p.monthSold()) + " · bought " + trade.d(p.monthBought()), null)));
        }
        if (p.yearSold() > 0 || p.yearBought() > 0) {
            c.getChildren().add(Kept.scope("year", () -> cardLine("this year so far", "sold " + trade.d(p.yearSold()) + " · bought " + trade.d(p.yearBought()), null)));
        }
        if (p.yearTonnesOut() > 0 || p.yearTonnesIn() > 0) {
            c.getChildren().add(Kept.scope("haul", () -> cardLine("the haul this year", tonnes(p.yearTonnesOut()) + " out · " + tonnes(p.yearTonnesIn()) + " in", null)));
        }
        if (!p.goods().isEmpty()) {
            Kept.scope("by good", () -> {
                c.getChildren().add(words("THIS YEAR, BY GOOD", Palette.SIZE_LABEL, Palette.TEXT_LABEL));
                List<PartnerTrade.Cell> top = p.goods().subList(0, Math.min(GOODS_SHOWN, p.goods().size()));
                c.getChildren().add(Kept.scope("top", () -> goodsTable(top)));
                if (p.goods().size() > top.size()) {
                    c.getChildren().add(Kept.scope("rest", () -> trade.openWide((p.goods().size() - top.size()) + " more goods, and each good's bars.", "partners:goods:" + p.nation())));
                }
            });
        }
        if (yearsTraded(p)) {
            Kept.scope("years", () -> {
                c.getChildren().add(words("ITS FINISHED YEARS", Palette.SIZE_LABEL, Palette.TEXT_LABEL));
                c.getChildren().add(yearBars(p.years()));
            });
        }
        return c;
    }

    /** The goods as a table in the panel (UX12): the good, what we sold it, what we bought. */
    private GridPane goodsTable(List<PartnerTrade.Cell> cells) {
        GridPane table = Kept.grid();
        table.setHgap(8);
        table.setVgap(6);
        fitColumns(table, 2, longestWord(cells.stream().map(cell -> cell.good().label()).toList()));
        String[] heads = {"good", "we sold it", "we bought"};
        for (int i = 0; i < heads.length; i++) {
            Label head = Kept.label(heads[i]);
            head.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
            if (i > 0) head.setMinWidth(Region.USE_PREF_SIZE);
            GridPane.setHalignment(head, i == 0 ? javafx.geometry.HPos.LEFT : javafx.geometry.HPos.RIGHT);
            table.add(head, i, 0);
        }
        int at = 1;
        for (PartnerTrade.Cell cell : cells) {
            final int line = at++;
            Kept.scope("good:" + cell.good().name(), () -> {
                Label good = Kept.label(cell.good().label());
                good.setStyle(Palette.words(Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL));
                good.setWrapText(true);
                good.setMinWidth(0);
                table.add(good, 0, line);
                table.add(figureCell(cell.valueOut() > 0 ? trade.d(cell.valueOut()) : "–", cell.valueOut() > 0), 1, line);
                table.add(figureCell(cell.valueIn() > 0 ? trade.d(cell.valueIn()) : "–", cell.valueIn() > 0), 2, line);
            });
        }
        return table;
    }

    /** The head: a way back, the nation's name, and its money. */
    private Node nationHead(PartnersView.Page p) {
        Label back = Kept.label("‹ All partners");
        String rest = Palette.words(Palette.SIZE_LABEL + 1, Palette.ACCENT) + " -fx-cursor: hand;";
        String over = rest + " -fx-underline: true;";
        // Kept (KP6): the look the pointer calls for is chosen from isHover() where it is set; handlers set, not added.
        back.setStyle(back.isHover() ? over : rest);
        back.setMinWidth(Region.USE_PREF_SIZE);
        Kept.give(back.onMouseEnteredProperty(), e -> back.setStyle(over));
        Kept.give(back.onMouseExitedProperty(), e -> back.setStyle(rest));
        Kept.give(back.onMouseClickedProperty(), e -> {
            nation = 0;
            ui.innerScrollAt.remove("showForeignMenu:body");
            trade.showForeignMenu();
        });
        Label name = Kept.label(p.name());
        name.setStyle(Palette.strong(Palette.SIZE_TITLE, Palette.TEXT_HEAD));
        name.setMinWidth(Region.USE_PREF_SIZE);
        if (ui.narrowNow()) {
            // UX12: in the panel the way back has its line, and the name wraps at the card's width beside its money.
            name.setWrapText(true);
            name.setMinWidth(0);
            HBox who = Kept.row(Palette.GAP_LOOSE, name);
            who.setAlignment(Pos.BASELINE_LEFT);
            if (p.money() != null) who.getChildren().add(Kept.scope("money", () -> chip(p.money() + (p.mark().equals(p.money()) ? "" : " · " + p.mark().trim()), Palette.BUSINESS)));
            return Kept.column(4, back, who);
        }
        HBox head = Kept.row(Palette.GAP_LOOSE, back, name);
        head.setAlignment(Pos.BASELINE_LEFT);
        if (p.money() != null) head.getChildren().add(Kept.scope("money", () -> chip(p.money() + (p.mark().equals(p.money()) ? "" : " · " + p.mark().trim()), Palette.BUSINESS)));
        return head;
    }

    /** ITS FIGURES: label · value · rank, the map card's rows. */
    private VBox figuresCard(PartnersView.Page p) {
        VBox c = headed(Icons.FLAG, Palette.BUSINESS, "ITS FIGURES", FIGURES_INFO, quiet(String.valueOf(p.year())));
        GridPane g = Kept.grid();
        g.setHgap(Palette.GAP + 6);
        g.setVgap(5);
        javafx.scene.layout.ColumnConstraints labels = new javafx.scene.layout.ColumnConstraints(),
                values = new javafx.scene.layout.ColumnConstraints(), ranks = new javafx.scene.layout.ColumnConstraints();
        values.setHgrow(Priority.ALWAYS);
        values.setMinWidth(0);
        ranks.setHalignment(javafx.geometry.HPos.RIGHT);
        Kept.columns(g).addAll(labels, values, ranks);
        int at = 0;
        for (NationsMap.Row r : p.figureRows()) {
            final int line = at;
            // Kept (KP6): a row a figure, a scope keyed by its label and by which of its words say anything - a label that had words and
            // has none keeps the height of them, so a row whose value or rank gains or loses its words is made afresh.
            Kept.scope("figure:" + r.label() + (r.value().isEmpty() ? "/-" : "") + (r.rank().isEmpty() ? "/_" : ""), () -> {
                Label k = Kept.label(r.label());
                k.setStyle(Palette.words(Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL));
                k.setMinWidth(Region.USE_PREF_SIZE);
                Label v = Kept.label(r.value());
                v.setStyle(Palette.figureRegular(Palette.SIZE_LABEL + 1, Palette.TEXT_HEAD));
                v.setWrapText(true);
                v.setMinWidth(0);
                Label rank = Kept.label(r.rank());
                rank.setStyle(Palette.figureRegular(Palette.SIZE_LABEL + 1, Palette.TEXT_MUTED));
                rank.setMinWidth(Region.USE_PREF_SIZE);
                g.add(k, 0, line);
                g.add(v, 1, line);
                g.add(rank, 2, line);
            });
            at++;
        }
        c.getChildren().add(g);
        if (Double.isFinite(p.distanceKm())) c.getChildren().add(Kept.scope("distance", () -> muted(String.format("%,.0f km from the city.", p.distanceKm()))));
        return c;
    }

    /** OUR TRADE WITH IT: the month, the year so far, by good, and the finished years. */
    private VBox oursCard(PartnersView.Page p) {
        VBox c = card(cardHead(Icons.LORRY, Palette.BUSINESS, "OUR TRADE WITH IT", oursInfo(), quiet("bought left, sold right")));
        c.getChildren().add(cardLine("this month", "sold " + trade.d(p.monthSold()) + " · bought " + trade.d(p.monthBought()), null));
        c.getChildren().add(cardLine("this year so far", "sold " + trade.d(p.yearSold()) + " · bought " + trade.d(p.yearBought()), null));
        c.getChildren().add(cardLine("the haul this year", tonnes(p.yearTonnesOut()) + " out · " + tonnes(p.yearTonnesIn()) + " in", null));
        // Kept (KP6): the goods' bars and the finished years' are scopes of their own, each there only while it has something to say.
        if (!p.goods().isEmpty()) {
            Kept.scope("by good", () -> {
                c.getChildren().add(words("THIS YEAR, BY GOOD", Palette.SIZE_LABEL, Palette.TEXT_LABEL));
                List<PartnerTrade.Cell> top = p.goods().subList(0, Math.min(GOODS_SHOWN, p.goods().size()));
                double scale = 0;
                for (PartnerTrade.Cell cell : p.goods()) scale = Math.max(scale, Math.max(cell.valueIn(), cell.valueOut()));
                final double shared = scale;
                c.getChildren().add(Kept.scope("top", () -> goodBars(top, shared, true)));
                if (p.goods().size() > top.size()) {
                    List<PartnerTrade.Cell> rest = p.goods().subList(top.size(), p.goods().size());
                    c.getChildren().add(trade.fold("partners:goods:" + p.nation(), rest.size() + " more goods", () -> goodBars(rest, shared, false)));
                }
            });
        }
        if (p.years().stream().anyMatch(y -> y.valueOut() > 0 || y.valueIn() > 0)) {
            Kept.scope("years", () -> {
                c.getChildren().add(words("ITS FINISHED YEARS", Palette.SIZE_LABEL, Palette.TEXT_LABEL));
                c.getChildren().add(yearBars(p.years()));
            });
        }
        return c;
    }

    private Node goodBars(List<PartnerTrade.Cell> cells, double scale, boolean heads) {
        List<Pieces.Mirror> rows = new ArrayList<>();
        for (PartnerTrade.Cell cell : cells) {
            rows.add(new Pieces.Mirror(Icons.ofGood(cell.good()), cell.good().label(), cell.valueIn(), cell.valueOut(),
                    cell.valueIn() > 0 ? trade.d(cell.valueIn()) : null, cell.valueOut() > 0 ? trade.d(cell.valueOut()) : null, null,
                    cell.good().label() + "\nsold " + trade.dFull(cell.valueOut()) + " · bought " + trade.dFull(cell.valueIn()), null));
        }
        return mirrorRows(rows, scale, Palette.BUSINESS_DARK, Palette.BUSINESS, heads ? "BOUGHT" : null, heads ? "SOLD" : null, 150, 0);
    }

    private Node yearBars(List<PartnersView.YearRow> years) {
        List<Pieces.Mirror> rows = new ArrayList<>();
        for (int i = years.size() - 1; i >= 0 && rows.size() < 10; i--) {
            PartnersView.YearRow y = years.get(i);
            if (!(y.valueOut() > 0) && !(y.valueIn() > 0)) continue;
            rows.add(new Pieces.Mirror(null, String.valueOf(y.year()), y.valueIn(), y.valueOut(), y.valueIn() > 0 ? trade.d(y.valueIn()) : null,
                    y.valueOut() > 0 ? trade.d(y.valueOut()) : null, null,
                    y.year() + "\nsold " + trade.dFull(y.valueOut()) + " · bought " + trade.dFull(y.valueIn()), null));
        }
        return mirrorRows(rows, 0, Palette.BUSINESS_DARK, Palette.BUSINESS, "BOUGHT", "SOLD", 60, 0);
    }

    /** ITS MONEY: the rate, what one is worth in D$, the policy rate, the vault's holding and what the city owes in it. */
    private VBox moneyCard(PartnersView.Page p) {
        VBox c = p.money() == null ? card(cardHead(Icons.EXCHANGE, Palette.MONEY, "ITS MONEY", moneyInfo(), quiet("")))
                : headed(Icons.EXCHANGE, Palette.MONEY, "ITS MONEY", moneyInfo(), quiet(p.money()));
        if (p.money() == null) {
            c.getChildren().add(Kept.scope("no money", () -> line("The file names no money for this nation this year.", null)));
            return c;
        }
        if (Nations.DOLLAR.equals(p.money())) {
            c.getChildren().add(Kept.scope("row:dollar", () -> cardLine("the money", "the US dollar", null)));
        } else if (Double.isFinite(p.unitsPerUsd())) {
            c.getChildren().add(Kept.scope("row:rate", () -> cardLine("the rate", fxRate(p.unitsPerUsd()) + " " + p.money() + " a US$", null)));
        }
        if (Double.isFinite(p.dollarsPerUnit())) {
            c.getChildren().add(Kept.scope("row:worth", () -> cardLine("one of it is worth", Money.write(fxRate(p.dollarsPerUnit())), null)));
        }
        if (Double.isFinite(p.policyRate())) {
            c.getChildren().add(Kept.scope("row:policy", () -> cardLine("its policy rate", ratePct(p.policyRate()) + " a year", null)));
        }
        if (p.vaultIndex() >= 0) {
            // UX12: in the panel a line that is nothing is left out.
            if (p.vaultHeld() > 0 || !ui.narrowNow()) c.getChildren().add(Kept.scope("row:held", () -> cardLine("the vault holds", p.vaultHeld() > 0 ? (p.vaultIndex() == 0 ? "" : TradeScreen.ownMoney(p.vaultIndex(), p.vaultHeld()) + " · ") + usd(p.vaultHeldUsd()) : "none", null)));
            if (p.owedOwn() > 0 || !ui.narrowNow()) c.getChildren().add(Kept.scope("row:owed", () -> cardLine("the city owes in it", p.owedOwn() > 0 ? (p.vaultIndex() == 0 ? "" : TradeScreen.ownMoney(p.vaultIndex(), p.owedOwn()) + " · ") + usd(p.owedUsd()) : "nothing", null)));
        } else {
            c.getChildren().add(Kept.scope("not held", () -> muted("Not one of the eight moneys the vault can hold.")));
        }
        return c;
    }

    /** ITS LAND: its factor and mark, the published price a hectare, and what the city bought from it. */
    private VBox landCard(PartnersView.Page p) {
        VBox c = card(cardHead(Icons.MAP, Palette.BUILDING, "ITS LAND", LAND_INFO, null));
        c.getChildren().add(cardLine("its land factor", String.format("%.2f×", p.landFactor()) + markWords(p.landMark()), null));
        if (Double.isFinite(p.landUsdPerHectare())) {
            c.getChildren().add(Kept.scope("row:hectare", () -> cardLine("the published price a hectare", NationsMap.usd(p.landUsdPerHectare()), null)));
        }
        c.getChildren().add(cardLine("the city bought from it", p.landKm2() > 0 ? String.format("%.2f km² · ", p.landKm2()) + NationsMap.usd(p.landUsd()) : "none yet", null));
        return c;
    }

    /** THE CITY BESIDE IT: the city's GDP in real 2015 US$ a year beside its output, and the share. */
    private VBox besideCard(PartnersView.Page p) {
        VBox c = headed(Icons.POPULATION, Palette.PEOPLE, "THE CITY BESIDE IT", BESIDE_INFO, quiet("real 2015 US$, a year"));
        c.getChildren().add(cardLine("the city's GDP", NationsMap.usd(p.cityGdpUsd()), null));
        c.getChildren().add(cardLine("its output", NationsMap.usd(p.output()) + markWords(p.outputMark()), null));
        if (Double.isFinite(p.gdpShare())) {
            c.getChildren().add(Kept.scope("comparison", () -> line("For comparison: the city's output is " + sharePercent(p.gdpShare()) + " of " + p.name() + (p.name().endsWith("s") ? "'" : "'s") + ".", null)));
        }
        return c;
    }

    /** A small share of an output: "0.04%", "12%", "<0.001%". */
    static String sharePercent(double share) {
        double pct = share * 100;
        if (pct >= 10) return String.format("%.0f%%", pct);
        if (pct >= 1) return String.format("%.1f%%", pct);
        if (pct >= .01) return String.format("%.2f%%", pct);
        if (pct >= .001) return String.format("%.3f%%", pct);
        return "less than 0.001%";
    }

    /* =====================================================================
       THE CHART - drawn as shapes in a Pane
       ===================================================================== */

    /**
     * What the next unit nets (up, D$ a unit) against how much the city sells (across, the share of the world's use a year, on a log scale): the
     * month's line solid in the export violet, the world's dashed, a dot where the city sold last month, and ticks where the next buyers join, the first
     * three named. It is handed arrays and laid out at whatever width it is given; the shapes are made once and only moved.
     *
     * <p>A picture (KP6): made through Kept, told its figures by set(). Its parts are its own, made with new (a picture owns its children); set() keeps
     * them while the chart has as many gridlines, ticks and joins, and a dot or none, as it had, and makes them afresh when that changes, so the common
     * month - the figures moved, the parts the same - makes no node; it asks for a layout only when a figure the layout reads moved.
     */
    static final class CurveChart extends Pane {
        /** The dot: where the city sold, its share of the world's use, what the next one nets there, its words. */
        record Dot(double share, double value, String words) { }

        /** A tick: where a buyer joins (a share of the world's use) and its name. */
        record Join(double share, String name) { }

        static final double HEIGHT = 250, LEFT = 74, RIGHT = 18, TOP = 22, BOTTOM = 44;

        private double xLo, xHi, yHi;
        private double[] xs = new double[0], net = new double[0], world = new double[0];
        private Dot dot;
        private List<Join> joins = new ArrayList<>();
        private final List<Line> yGrid = new ArrayList<>(), xGrid = new ArrayList<>();
        private final List<Label> yLabels = new ArrayList<>(), xLabels = new ArrayList<>(), joinLabels = new ArrayList<>();
        private final List<Line> joinLines = new ArrayList<>();
        private final List<Polygon> joinMarks = new ArrayList<>();
        private final List<Double> yTicks = new ArrayList<>(), xTicks = new ArrayList<>();
        private final Polyline netLine = new Polyline(), worldLine = new Polyline();
        private final Line axis = new Line();
        private final Circle mark = new Circle(5.5);
        private final Line drop = new Line();
        private final Label dotLabel = new Label(), xCaption = new Label("share of the world's use a year · a log scale"), yCaption = new Label();
        /** What the parts were made for at the last set() (see shapeOf()), and what the layout read (see layoutKey()): null before the first. */
        private String shape, laidOut;
        /** Whether the dot and the joins go unnamed over the plot (UX12: in the panel their words run into the line, and the key under the chart says them). */
        private boolean plain;

        /** The lines, the dot and the captions, made once in its life; the gridlines, ticks and joins come with set(). */
        CurveChart() {
            setMinHeight(HEIGHT);
            setPrefHeight(HEIGHT);
            setMaxHeight(HEIGHT);
            setMinWidth(0);
            setMaxWidth(Double.MAX_VALUE);
            axis.setStroke(Color.web(Palette.CONTROL_EDGE));
            netLine.setStroke(Color.web(Palette.BUSINESS));
            netLine.setStrokeWidth(2.5);
            netLine.setFill(null);
            worldLine.setStroke(Color.web(Palette.BUSINESS_LIGHT));
            worldLine.setStrokeWidth(2);
            worldLine.setFill(null);
            worldLine.getStrokeDashArray().setAll(6.0, 4.0);
            mark.setFill(Color.web(Palette.TEXT_HEAD));
            mark.setStroke(Color.web(Palette.BUSINESS));
            mark.setStrokeWidth(2.5);
            drop.setStroke(Color.web(Palette.TEXT_MUTED));
            drop.getStrokeDashArray().setAll(2.0, 3.0);
            dotLabel.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_HEAD) + " -fx-background-color: " + Pieces.tint(Palette.RAISED, .92)
                    + "; -fx-background-radius: 3; -fx-padding: 1 5 1 5;");
            xCaption.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
            yCaption.setText("what the next one nets, " + Money.ours() + " a unit");
            yCaption.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
        }

        /** The dot and the joins are named in the key under the chart, not over the plot; told before set(). */
        void plain(boolean plain) { this.plain = plain; }

        /** What the chart draws now: the line's points, the dot (null: none), the buyers that join, and how its two axes write their ticks. */
        void set(double[] xs, double[] net, double[] world, Dot dot, List<Join> joins, DoubleFunction<String> money, DoubleFunction<String> share) {
            this.xs = xs;
            this.net = net;
            this.world = world;
            this.dot = dot;
            xLo = xs[0];
            xHi = xs[xs.length - 1];
            double top = 0;
            for (int i = 0; i < xs.length; i++) top = Math.max(top, Math.max(net[i], world[i]));
            if (dot != null) top = Math.max(top, dot.value());
            // y: from nothing to a nice figure over the top
            double step = niceStep(top / 4);
            double hi = Math.ceil(top / step) * step;
            yHi = hi > 0 ? hi : 1;
            yTicks.clear();
            for (double v = 0; v <= yHi + step * .01; v += step) yTicks.add(v);
            // x: a tick at each power of ten inside the range
            xTicks.clear();
            for (double t = Math.pow(10, Math.ceil(Math.log10(xLo) - 1e-9)); t <= xHi * (1 + 1e-9); t *= 10) xTicks.add(t);
            this.joins = new ArrayList<>();
            for (Join j : joins) if (j.share() > xLo && j.share() <= xHi) this.joins.add(j);
            String now = shapeOf();
            boolean built = !now.equals(shape);
            if (built) {
                shape = now;
                build();
            }
            fill(money, share);
            String key = layoutKey();
            if (built || !key.equals(laidOut)) {
                laidOut = key;
                requestLayout();
            }
        }

        /** What the parts depend on: how many gridlines, ticks and joins there are, and whether there is a dot. */
        private String shapeOf() {
            return yTicks.size() + "," + xTicks.size() + "," + joins.size() + "," + (dot != null) + "," + plain;
        }

        /** Every figure and word the layout reads, in one string: laid out again only when it differs. */
        private String layoutKey() {
            StringBuilder s = new StringBuilder().append(xLo).append(',').append(xHi).append(',').append(yHi).append(';');
            for (int i = 0; i < xs.length; i++) s.append(xs[i]).append(',').append(net[i]).append(',').append(world[i]).append(';');
            for (double t : yTicks) s.append(t).append(',');
            for (double t : xTicks) s.append(t).append(',');
            for (Join j : joins) s.append(j.share()).append(',').append(j.name()).append(';');
            if (dot != null) s.append(dot.share()).append(',').append(dot.value()).append(',').append(dot.words());
            return s.toString();
        }

        /** The parts made afresh, in the order they are drawn. */
        private void build() {
            yGrid.clear();
            xGrid.clear();
            yLabels.clear();
            xLabels.clear();
            joinLabels.clear();
            joinLines.clear();
            joinMarks.clear();
            Color faint = Color.web(Palette.EDGE), text = Color.web(Palette.TEXT_MUTED);
            for (int i = 0; i < yTicks.size(); i++) {
                Line l = new Line();
                l.setStroke(faint);
                yGrid.add(l);
                yLabels.add(small());
            }
            for (int i = 0; i < xTicks.size(); i++) {
                Line l = new Line();
                l.setStroke(faint);
                xGrid.add(l);
                xLabels.add(small());
            }
            for (int i = 0; i < joins.size(); i++) {
                Line l = new Line();
                l.setStroke(text);
                l.getStrokeDashArray().setAll(2.0, 3.0);
                joinLines.add(l);
                // FB2 (BF1-K): the points are set at layout, in the chart's own coordinates, never moved by layoutX/Y (see layoutChildren).
                Polygon tri = new Polygon();
                tri.setFill(text);
                joinMarks.add(tri);
                if (!plain && joinLabels.size() < 3) joinLabels.add(small());
            }
            List<Node> all = new ArrayList<>();
            all.addAll(yGrid);
            all.addAll(xGrid);
            all.addAll(List.of(axis, worldLine, netLine));
            all.addAll(joinLines);
            all.addAll(joinMarks);
            all.addAll(yLabels);
            all.addAll(xLabels);
            all.addAll(joinLabels);
            all.addAll(List.of(xCaption, yCaption));
            if (dot != null) all.addAll(plain ? List.of(drop, mark) : List.of(drop, mark, dotLabel));
            getChildren().setAll(all);
        }

        /** What the labels say now: the axes' ticks, the first three joins' names and the dot's words. */
        private void fill(DoubleFunction<String> money, DoubleFunction<String> share) {
            for (int i = 0; i < yTicks.size(); i++) yLabels.get(i).setText(money.apply(yTicks.get(i)));
            for (int i = 0; i < xTicks.size(); i++) xLabels.get(i).setText(share.apply(xTicks.get(i)));
            for (int i = 0; i < joinLabels.size(); i++) joinLabels.get(i).setText(joins.get(i).name());
            dotLabel.setText(dot == null ? "" : dot.words());
        }

        private static Label small() {
            Label l = new Label();
            l.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
            return l;
        }

        /** A step of 1, 2, 2.5 or 5 times a power of ten that is at least v (nothing: 1). */
        static double niceStep(double v) {
            if (!(v > 0)) return 1;
            double p = Math.pow(10, Math.floor(Math.log10(v))), f = v / p;
            return (f <= 1 ? 1 : f <= 2 ? 2 : f <= 2.5 ? 2.5 : f <= 5 ? 5 : 10) * p;
        }

        private double px(double share, double plotL, double plotW) {
            double t = (Math.log(Math.max(xLo, Math.min(xHi, share))) - Math.log(xLo)) / (Math.log(xHi) - Math.log(xLo));
            return plotL + plotW * t;
        }

        private double py(double v, double plotT, double plotH) {
            return plotT + plotH * (1 - Math.max(0, Math.min(yHi, v)) / yHi);
        }

        private static void place(Label l, double x, double y) {
            double w = l.prefWidth(-1), h = l.prefHeight(-1);
            l.resizeRelocate(x, y, w, h);
        }

        @Override protected void layoutChildren() {
            double w = getWidth(), h = getHeight();
            double plotL = LEFT, plotR = Math.max(plotL + 40, w - RIGHT), plotT = TOP, plotB = h - BOTTOM, plotW = plotR - plotL, plotH = plotB - plotT;
            for (int i = 0; i < yGrid.size(); i++) {
                double y = py(yTicks.get(i), plotT, plotH);
                Line l = yGrid.get(i);
                l.setStartX(plotL);
                l.setEndX(plotR);
                l.setStartY(y);
                l.setEndY(y);
                Label t = yLabels.get(i);
                double lw = t.prefWidth(-1), lh = t.prefHeight(-1);
                t.resizeRelocate(plotL - 6 - lw, y - lh / 2, lw, lh);
            }
            for (int i = 0; i < xGrid.size(); i++) {
                double x = px(xTicks.get(i), plotL, plotW);
                Line l = xGrid.get(i);
                l.setStartX(x);
                l.setEndX(x);
                l.setStartY(plotT);
                l.setEndY(plotB);
                Label t = xLabels.get(i);
                double lw = t.prefWidth(-1), lh = t.prefHeight(-1);
                t.resizeRelocate(x - lw / 2, plotB + 5, lw, lh);
            }
            axis.setStartX(plotL);
            axis.setEndX(plotR);
            axis.setStartY(plotB);
            axis.setEndY(plotB);
            // Set in one call each, not cleared and added to (KP6).
            List<Double> netPoints = new ArrayList<>(), worldPoints = new ArrayList<>();
            for (int i = 0; i < xs.length; i++) {
                double x = px(xs[i], plotL, plotW);
                netPoints.add(x);
                netPoints.add(py(net[i], plotT, plotH));
                worldPoints.add(x);
                worldPoints.add(py(world[i], plotT, plotH));
            }
            netLine.getPoints().setAll(netPoints);
            worldLine.getPoints().setAll(worldPoints);
            for (int i = 0; i < joins.size(); i++) {
                double x = px(joins.get(i).share(), plotL, plotW);
                Line l = joinLines.get(i);
                l.setStartX(x);
                l.setEndX(x);
                l.setStartY(plotT);
                l.setEndY(plotB);
                // FB2 (BF1-K): the buyer's triangle stands on the axis at its own points, not at fixed points moved by layoutX/Y. A node moved by a
                // fractional layoutX/Y keeps the outline it was first rasterised at, so a kept chart and one built new, signed equal, differed by 62
                // pixels at m3169 (BF1-K); at its own points it is the same shape whichever way it got there.
                joinMarks.get(i).getPoints().setAll(x - 4, plotB, x + 4, plotB, x, plotB - 6);
            }
            for (int i = 0; i < joinLabels.size(); i++) {
                Label t = joinLabels.get(i);
                double x = px(joins.get(i).share(), plotL, plotW), lw = t.prefWidth(-1), lh = t.prefHeight(-1);
                double at = x + 4 + lw > plotR ? x - 4 - lw : x + 4;
                t.resizeRelocate(at, plotT + 2 + (i % 3) * (lh + 1), lw, lh);
            }
            place(xCaption, plotL + (plotW - xCaption.prefWidth(-1)) / 2, h - xCaption.prefHeight(-1) - 2);
            place(yCaption, 4, 2);
            if (dot != null) {
                double x = px(dot.share(), plotL, plotW), y = py(dot.value(), plotT, plotH);
                mark.setCenterX(x);
                mark.setCenterY(y);
                drop.setStartX(x);
                drop.setEndX(x);
                drop.setStartY(y);
                drop.setEndY(plotB);
                if (plain) return;
                double lw = dotLabel.prefWidth(-1), lh = dotLabel.prefHeight(-1);
                double at = x - 10 - lw >= plotL ? x - 10 - lw : x + 10;
                dotLabel.resizeRelocate(at, Math.min(plotB - lh - 4, y + 8), lw, lh);
            }
        }
    }
}
