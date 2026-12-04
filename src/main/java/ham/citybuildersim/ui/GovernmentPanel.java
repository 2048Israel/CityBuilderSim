package ham.citybuildersim.ui;

import ham.citybuildersim.CityNeeds;
import ham.citybuildersim.EconomyManager;
import ham.citybuildersim.Formats;
import ham.citybuildersim.NationalAccounts;
import ham.citybuildersim.ui.Pieces.Anchor;
import ham.citybuildersim.ui.Pieces.BridgeStep;
import ham.citybuildersim.ui.Pieces.RankRow;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

/**
 * The Government tab drawn in the panel beside the map (UX10, mockup 4): the five figures, the four pages' chips, and
 * the page in one column, each of its cards the wide page's own at the panel's width.
 *
 * <p>WHY. The tab was drawn 1,480 px wide: two rings with the balance between them, a bridge of three tiles and two
 * columns of steps, lists of six columns, cards three and four abreast. In the panel the figures are the same and come
 * from the same methods ({@link GovernmentScreen#kpis}, {@link GovernmentScreen.Budget}); what stood side by side is
 * stacked, the answer first, and a list's row takes two lines: what it is and what it came to, then its bar and its
 * shares. The page's name and the way back are the frame's path line's, so no head is drawn over it.
 */
final class GovernmentPanel {

    /** How wide a list row's two shares are, and its door: the bar is what they leave, the same length in every row, so the bars compare. */
    private static final double ROW_SHARES = 232, ROW_DOOR = 84;

    /** How many steps a column of the bridge shows before the rest fold: the wide page's. */
    private static final int BRIDGE_FOLD = 5;

    /** How much room a tax's rate takes at the foot of its row, before its door (UX20). */
    static final double ROW_RATE = 56;

    private final GovernmentScreen gov;

    GovernmentPanel(GovernmentScreen gov) {
        this.gov = gov;
    }

    /** The page on show: the figures and the chips, which stay, and the page under them in its scroller. */
    void draw(EconomyManager em, NationalAccounts na, List<CityNeeds.Need> all) {
        VBox column = Kept.scope("page", () -> {
            VBox c = PanelPieces.column();
            switch (gov.govPage) {
                case "Revenue"  -> gov.revenuePage(c, em, na);
                case "Spending" -> gov.spendingPage(c, em, na, all);
                case "Output"   -> gov.outputPage(c, na);
                default         -> overview(c, em, na, all);
            }
            c.getChildren().add(Kept.scope("doors", this::doors));
            return c;
        });
        ScrollPane body = PanelPieces.body(gov.ui, column);
        gov.body = body;
        VBox head = Kept.scope("head", () -> PanelPieces.head(Kept.scope("figures", () -> figures(na, all)), Kept.scope("strip", () ->
                Pieces.chipStrip(GovernmentScreen.GOV_PAGES, GovernmentScreen.GOV_ICONS, gov.govPage, Palette.SIZE_LABEL, name -> gov.open(name, null)))));
        gov.ui.setPage(Kept.scope("panel", () -> PanelPieces.page(head, body)));
    }

    /** The five figures in one row, the wide strip's own, each with the note that fits a fifth of the panel. */
    Region figures(NationalAccounts na, List<CityNeeds.Need> all) {
        List<GovernmentScreen.Kpi> k = gov.kpis(na, all);
        Runnable[] go = gov.kpiDoors();
        List<PanelPieces.Figure> cells = new ArrayList<>();
        for (int i = 0; i < k.size(); i++) {
            GovernmentScreen.Kpi c = k.get(i);
            cells.add(PanelPieces.Figure.of(c.label(), c.value(), c.tone(), c.brief()).to(c.note() + "\n" + c.where(), go[i]));
        }
        return PanelPieces.figures(cells);
    }

    /** The tab's (i) and the two doors every page of it has, at the page's foot: the wide head's. */
    HBox doors() {
        Node info = Kept.scope("info", () -> Pieces.infoButton(GovernmentScreen.HEAD_INFO, true));
        HBox row = Kept.row(Palette.GAP, info, GovernmentScreen.spring(),
                Kept.scope("taxes", () -> Pieces.door("Taxes on Policy", Palette.ACCENT, () -> gov.openPolicy("Taxes", PolicyScreen.POLICY_HOME))),
                Kept.scope("years", () -> Pieces.door("Over the years", Palette.ACCENT, () -> gov.ui.historyScreen.openOn("revenue", "surplus"))));
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /** The Overview: the screen's own, at the panel's width (UX20: the head, the alarm, the three counts, the month as a flow, the central bank's line, the year against the economy). */
    private void overview(VBox page, EconomyManager em, NationalAccounts na, List<CityNeeds.Need> all) {
        gov.overviewPage(page, em, na, all);
    }

    /* ----- the bridge, walked downward ----- */

    /** FROM EARNED TO BANKED as a walk down the panel: the three figures, and between each pair the steps. */
    VBox bridge(List<Anchor> anchors, List<List<BridgeStep>> steps) {
        double most = 0;
        for (List<BridgeStep> col : steps) for (BridgeStep s : col) most = Math.max(most, Math.abs(s.amount()));
        final double scale = most;
        return Kept.scope("walk", () -> {
            VBox walk = Kept.column(4);
            for (int i = 0; i < anchors.size(); i++) {
                final int at = i;
                if (i > 0) {
                    List<BridgeStep> col = at - 1 < steps.size() ? steps.get(at - 1) : List.of();
                    walk.getChildren().add(Kept.scope("column " + (at - 1), () -> Pieces.bridgeColumn(col, scale, GovernmentScreen::s, Palette.MONEY,
                            Palette.MONEY_OUT, BRIDGE_FOLD, gov.open, "bridge:" + (at - 1), gov.ui::redraw)));
                }
                walk.getChildren().add(Kept.scope("anchor " + i, () -> anchor(anchors.get(at))));
            }
            return walk;
        });
    }

    /** One figure the walk passes: its caption at the left, the figure at the right, its line and chips under it. */
    private VBox anchor(Anchor a) {
        Label caption = Kept.label(a.caption());
        caption.setStyle(Palette.strong(Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL));
        HBox top = Kept.row(7, Pieces.icon(a.icon(), Palette.TEXT_LABEL, 13), caption, GovernmentScreen.spring(),
                GovernmentScreen.figure(a.figure(), Palette.SIZE_LEAD, Palette.TEXT_HEAD));
        top.setAlignment(Pos.CENTER_LEFT);
        VBox tile = Kept.column(2, top);
        tile.setId("gov.anchor." + a.caption());
        if (a.line() != null) tile.getChildren().add(Kept.scope("line", () -> GovernmentScreen.words(a.line(), Palette.SIZE_LABEL, Palette.TEXT_MUTED)));
        if (a.chips() != null) for (Node c : a.chips()) if (c != null) tile.getChildren().add(c);
        String rest = "-fx-padding: 8 12 8 12; -fx-background-color: " + Palette.PANEL + "; -fx-background-radius: 8;"
                + " -fx-border-color: " + Palette.EDGE + "; -fx-border-radius: 8;";
        tile.setStyle(a.go() != null ? rest + " -fx-cursor: hand;" : rest);
        Kept.give(tile.onMouseClickedProperty(), a.go() != null ? e -> a.go().run() : null);
        return tile;
    }

    /* ----- a list's rows, two lines each ----- */

    /** Revenue's and Spending's lines, ranked: the wide list's own rows, each on two lines. */
    VBox list(List<RankRow> rows, double scale) {
        double most = Math.max(0, scale), least = 0;
        for (RankRow r : rows) {
            most = Math.max(most, r.amount());
            least = Math.max(least, -r.amount());
        }
        final double pos = most, neg = least;
        VBox list = Kept.column(0);
        // Kept (KP6's way): a row a scope keyed by the line it shows, in the order the caller ranked them.
        for (RankRow r : rows) list.getChildren().addAll(Kept.scope(r.key(), () -> row(r, pos, neg)));
        return list;
    }

    private List<Node> row(RankRow r, double pos, double neg) {
        boolean opens = r.opened() != null, shown = opens && gov.open.contains(r.key());
        Label name = GovernmentScreen.words(r.name(), Palette.SIZE_BODY + 1, r.amount() == 0 ? Palette.TEXT_MUTED : Palette.TEXT_BODY);
        HBox top = Kept.row(8, Pieces.iconSquare(r.icon(), r.colour(), 22, 12), name);
        if (opens) top.getChildren().add(Kept.scope("mark", () -> {
            Label mark = Kept.label((shown ? "▾ " : "▸ ") + r.openWord());
            mark.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.ACCENT));
            mark.setMinWidth(Region.USE_PREF_SIZE);
            return mark;
        }));
        top.getChildren().addAll(GovernmentScreen.spring(), Kept.scope("amount", () ->
                GovernmentScreen.figure(r.figures().get(0), Palette.SIZE_BODY + 2, Palette.TEXT_HEAD)));
        top.setAlignment(Pos.CENTER_LEFT);

        Pieces.RankBar bar = Kept.of(Pieces.RankBar.class, Pieces.RankBar::new);
        bar.set(r.amount(), pos, neg, r.colour());
        bar.setMinWidth(0);
        HBox.setHgrow(bar, Priority.ALWAYS);
        if (r.tip() != null) Kept.tip(bar, r.tip(), 200);
        HBox under = Kept.row(10, bar, Kept.scope("shares", () -> {
            Label l = Kept.label(r.figures().get(1) + " of the budget · " + r.figures().get(2) + " of GDP");
            l.setMinWidth(ROW_SHARES);
            l.setPrefWidth(ROW_SHARES);
            l.setAlignment(Pos.CENTER_RIGHT);
            l.setStyle(Palette.figure(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
            return l;
        }), Kept.scope("doors", () -> {
            // A tax's rate (UX20, mockup 10) stands before its door, in every row of Revenue's lists so the bars compare.
            boolean rated = r.figures().size() > 3;
            HBox doors = Kept.row(6);
            if (rated) doors.getChildren().add(Kept.scope("rate", () -> {
                Label rate = Kept.label(r.figures().get(3));
                rate.setStyle(Palette.figure(Palette.SIZE_LABEL, Palette.TEXT_HEAD));
                rate.setMinWidth(Region.USE_PREF_SIZE);
                return rate;
            }));
            if (r.door() != null) doors.getChildren().add(Kept.scope("door", () -> Pieces.door(r.doorWords(), Palette.ACCENT, r.door())));
            doors.setAlignment(Pos.CENTER_RIGHT);
            doors.setMinWidth(ROW_DOOR + (rated ? ROW_RATE : 0));
            doors.setPrefWidth(ROW_DOOR + (rated ? ROW_RATE : 0));
            return doors;
        }));
        under.setAlignment(Pos.CENTER_LEFT);

        VBox line = Kept.column(2, top, under);
        line.setId("gov.row." + r.name());
        line.getProperties().put(Pieces.RANK_KEY, r.key());
        String rest = "-fx-padding: 5 6 5 6; -fx-background-radius: 6; -fx-border-color: " + Palette.HAIRLINE + "; -fx-border-width: 0 0 1 0;";
        if (opens) {
            String hand = rest + " -fx-cursor: hand;", over = hand + " -fx-background-color: " + Palette.CONTROL + ";";
            line.setStyle(line.isHover() ? over : hand);
            Kept.give(line.onMouseEnteredProperty(), e -> line.setStyle(over));
            Kept.give(line.onMouseExitedProperty(), e -> line.setStyle(hand));
            Kept.give(line.onMouseClickedProperty(), e -> {
                if (!gov.open.remove(r.key())) gov.open.add(r.key());
                gov.ui.redraw();
            });
        } else {
            line.setStyle(rest);
        }
        List<Node> out = new ArrayList<>();
        out.add(line);
        if (shown) {
            Node under2 = Kept.scope("under", () -> {
                Node inside = r.opened().get();
                if (inside == null) return null;
                VBox box = Kept.column(0, inside);
                box.setStyle("-fx-padding: 6 8 10 8;");
                return box;
            });
            if (under2 != null) out.add(under2);
        }
        return out;
    }

    /* ----- the growth ----- */

    /** The growth's five readings, the wide strip's own, each with its words behind it. */
    Region growth(NationalAccounts na) {
        double annual = Pieces.annualGdp(na);
        long heads = gov.ui.game.getPopulationManager().getPopulation();
        int recorded = na.getMonthsRecorded();
        boolean estimated = Pieces.gdpEstimated(na);
        return PanelPieces.figures(List.of(
                PanelPieces.Figure.of(estimated ? "ANNUALISED" : "ANNUAL GDP", GovernmentScreen.m(annual), Palette.TEXT_HEAD,
                        estimated ? recorded + " months scaled up" : "the last twelve months"),
                PanelPieces.Figure.of("TREND", GovernmentScreen.m(na.getTrendGdp()), Palette.TEXT_HEAD, "a month, twelve-month average"),
                PanelPieces.Figure.of("PER HEAD", heads > 0 ? Money.moneyFull(annual / heads) : "—", Palette.TEXT_HEAD, "a year"),
                PanelPieces.Figure.of("A YEAR AGO", recorded >= 13 ? GovernmentScreen.minus(Formats.INSTANCE.change(na.getYearOnYearGrowth(), 0, "%+.1f%%")) : "—",
                        Palette.TEXT_HEAD, recorded >= 13 ? "nominal, on that month" : "needs " + (13 - recorded) + " more months").to(GovernmentScreen.YOY_INFO, null),
                PanelPieces.Figure.of("A MONTH AGO", GovernmentScreen.minus(Formats.INSTANCE.change(na.getMonthlyGrowthAnnualised(), 0, "%+.0f%%")),
                        Palette.TEXT_HEAD, "annualised").to(GovernmentScreen.MOM_INFO, null)));
    }
}
