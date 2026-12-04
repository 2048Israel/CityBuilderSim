package ham.citybuildersim.ui;

import ham.citybuildersim.BuildCard;
import ham.citybuildersim.BusinessDebtManager;
import ham.citybuildersim.ChainView;
import ham.citybuildersim.Sector;
import ham.citybuildersim.SectorBooks;
import ham.citybuildersim.SectorFlow;
import ham.citybuildersim.SectorsView;
import ham.citybuildersim.sectors.Retail;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

import static ham.citybuildersim.ui.Money.toDollars;

/**
 * The Sectors tab drawn in the panel beside the map (UX10, mockup 2): the list, and a business's five pages under its
 * five figures.
 *
 * <p>WHY. The list is the wide page's own since UX21 (SectorScreen.listBody(): the gate and the shared word said once, a
 * row a business with something standing, the rest folded by why) in the panel's column, under Sectors' three tabs and the
 * list's four figures. A business's head is the frame's path line, its figures stand in one strip, and its investors' word
 * is at the head of the page that scrolls, on every page but Investors, which says it itself. Every figure is the wide
 * pages' own ({@link SectorsView#figures}, {@link SectorBooks}, {@link SectorFlow}).
 */
final class SectorPanel {

    private final SectorScreen s;

    SectorPanel(SectorScreen s) {
        this.s = s;
    }

    /* =====================================================================
       THE LIST: the wide page's own (SectorScreen.listBody()) in the panel's column, under the three tabs and the four figures
       ===================================================================== */

    void list() {
        SectorBooks books = s.ui.game.getSectorBooks();
        List<Sector> order = s.marketOrder();
        VBox column = Kept.scope("page", () -> {
            VBox c = PanelPieces.column();
            c.getChildren().add(Kept.scope("body", s::listBody));
            return c;
        });
        ScrollPane body = PanelPieces.body(s.ui, column);
        s.body = body;
        VBox head = Kept.scope("head", () -> PanelPieces.head(Kept.scope("chips", s::topChips),
                Kept.scope("figures", () -> listFigures(books, order)), Kept.scope("tools", this::listTools)));
        s.ui.setPage(Kept.scope("panel", () -> PanelPieces.page(head, body)));
    }

    /** The chain's tab: the three tabs and its four figures over its page (SectorScreen.chainBody()) in the panel's column. */
    void chain() {
        SectorBooks books = s.ui.game.getSectorBooks();
        List<Sector> order = s.marketOrder();
        VBox column = Kept.scope("page", () -> {
            VBox c = PanelPieces.column();
            c.getChildren().add(Kept.scope("body", s::chainBody));
            return c;
        });
        ScrollPane body = PanelPieces.body(s.ui, column);
        s.body = body;
        VBox head = Kept.scope("head", () -> PanelPieces.head(Kept.scope("chips", s::topChips),
                Kept.scope("figures", () -> chainFigures(books, order))));
        s.ui.setPage(Kept.scope("panel", () -> PanelPieces.page(head, body)));
    }

    /** The chain's four figures: the list's KEPT and LOSING, and what is bought and sold abroad (the wide strip's own). */
    private Region chainFigures(SectorBooks books, List<Sector> order) {
        SectorsView.Figures l = SectorsView.figures(books, order);
        ChainView.Chain chain = ChainView.of(s.ui.game);
        return PanelPieces.figures(List.of(keptFigure(l), losingFigure(l, order.size()),
                new PanelPieces.Figure("BOUGHT ABROAD", SectorScreen.abroadWords(chain.bought()), Palette.TEXT_HEAD, SectorScreen.boughtNote(chain), null, SectorScreen.BOUGHT_INFO, null),
                new PanelPieces.Figure("SOLD ABROAD", SectorScreen.abroadWords(chain.sold()), Palette.TEXT_HEAD, SectorScreen.soldNote(chain), null, SectorScreen.SOLD_INFO, null)));
    }

    /** KEPT, the list's first figure and the chain's. */
    private static PanelPieces.Figure keptFigure(SectorsView.Figures l) {
        return new PanelPieces.Figure("KEPT", SectorScreen.m(l.kept()), l.kept() < 0 ? Palette.BAD : Palette.TEXT_HEAD,
                "a month, after tax", l.compared() ? l.moved() : null, l.keptInfo(), null);
    }

    /** LOSING, the list's second figure and the chain's. */
    private static PanelPieces.Figure losingFigure(SectorsView.Figures l, int of) {
        return new PanelPieces.Figure("LOSING", String.valueOf(l.losing().size()), l.losing().isEmpty() ? Palette.TEXT_HEAD : Palette.BAD,
                "of " + of + " sectors", null, l.losing().isEmpty() ? l.losers() : l.losingInfo(), null);
    }

    /** The list's four figures: the wide strip's own. */
    private Region listFigures(SectorBooks books, List<Sector> order) {
        SectorsView.Figures l = SectorsView.figures(books, order);
        String category = l.door();
        return PanelPieces.figures(List.of(
                keptFigure(l), losingFigure(l, order.size()),
                PanelPieces.Figure.of("WORKERS", Money.people(Math.round(l.workers())), Palette.TEXT_HEAD, String.format("of %,d posts", l.posts())),
                new PanelPieces.Figure("RUNNING AT", l.range(), Palette.TEXT_HEAD, l.throttles(), null, SectorScreen.RUNNING_INFO
                        + (category == null ? "" : "\n\nBuild › " + category + ": the thinnest throttle"),
                        category == null ? null : () -> s.ui.buildScreen.openCategory(category))));
    }

    /** The list's (i). */
    private HBox listTools() {
        HBox row = Kept.row(Palette.GAP, Pieces.infoButton(SectorScreen.LIST_INFO, true));
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /** What a business kept against last month's. */
    private static String moveWords(SectorBooks.SectorMonth now, SectorBooks.SectorMonth then) {
        double move = now.netIncome() - then.netIncome();
        return then.isEmpty() ? "" : Math.abs(toDollars(move)) < .5 ? "no change" : (move > 0 ? "▲ " : "▼ ") + SectorScreen.m(Math.abs(move));
    }

    /* =====================================================================
       A BUSINESS: its figures, its five pages, and the page on show
       ===================================================================== */

    /** The open business's page in its scroller, under what stays. */
    void business(Sector x, SectorBooks.SectorMonth now, SectorBooks.SectorMonth then, SectorFlow.Plant plant, BuildCard.SectorInvestors si, VBox page, boolean animate) {
        // Its investors' word at the page's head, on every page but the one that says it itself.
        boolean says = !s.saysItself(now);
        VBox column = Kept.scope("column", () -> {
            VBox c = PanelPieces.column();
            if (says) c.getChildren().add(Kept.scope("investors", () -> s.investorsLine(si, animate, 22)));
            c.getChildren().add(page);
            return c;
        });
        ScrollPane body = PanelPieces.body(s.ui, column);
        s.body = body;
        VBox head = Kept.scope("head", () -> PanelPieces.head(Kept.scope("strip", () -> PanelPieces.tabs(SectorScreen.SECTOR_PAGES, s.sectorPage, s::open)),
                Kept.scope("vitals", () -> figures(x, now, then, plant)), Kept.scope("tools", () -> tools(x))));
        s.ui.setPage(Kept.scope("panel", () -> PanelPieces.page(head, body)));
    }

    /** The five figures of a business: the wide strip's own. */
    private Region figures(Sector x, SectorBooks.SectorMonth now, SectorBooks.SectorMonth then, SectorFlow.Plant plant) {
        BusinessDebtManager credit = s.ui.game.getEconomyManager().getBusinessDebtManager();
        boolean blocked = credit.isBorrowingBlocked(x.key());
        String[] run = x instanceof Retail shops ? SectorScreen.handedCell(shops, plant) : SectorScreen.runningCell(plant);
        String runTone = plant.none() ? Palette.TEXT_MUTED : x instanceof Retail shops ? SectorScreen.handedTone(shops) : Palette.TEXT_HEAD;
        return PanelPieces.figures(List.of(
                new PanelPieces.Figure("KEPT", SectorScreen.m(now.netIncome()), now.netIncome() < 0 ? Palette.BAD : Palette.TEXT_HEAD, "after tax",
                        moveWords(now, then), "Income: what it kept, and where the rest went", () -> s.open("Income")),
                PanelPieces.Figure.of("MARGIN", SectorScreen.marginWords(now.margin()),
                        now.margin() < 0 ? Palette.BAD : now.margin() < .05 ? Palette.WARN : Palette.GOOD, "of what it takes")
                        .to("Income: the statement and its ratios", () -> s.open("Income")),
                PanelPieces.Figure.of("CASH", SectorScreen.m(now.cash()), now.cash() < 0 ? Palette.BAD : Palette.TEXT_HEAD,
                        now.cash() < 0 ? "overdrawn" : "in its account").to("Cash & debt: where the cash went", () -> s.open("Cash & debt")),
                PanelPieces.Figure.of("OWES", SectorScreen.m(now.bondsPayable()), blocked ? Palette.BAD : now.leverage() > .6 ? Palette.WARN : Palette.TEXT_HEAD,
                        SectorScreen.owesWords(blocked, credit.getBlockedMonths(x.key()), now)).to("Cash & debt: what it borrows on", () -> s.open("Cash & debt")),
                PanelPieces.Figure.of(run[0], run[1], runTone, run[2]).to("Operations: the plant, and what holds it back", () -> s.open("Operations"))));
    }

    /** Under the pages: what the business is, behind the (i), its buildings' door, and on a page with a statement the Summary and Statement switch. */
    private HBox tools(Sector x) {
        HBox row = Kept.row(Palette.GAP, Pieces.infoButton((x.blurb() == null || x.blurb().isBlank() ? x.label() : x.blurb())
                + "\n\nIts buildings are on Build, under " + s.groupWords(x) + ".", false));
        String cat = BuildCard.categoryOf(s.ui.game, x);
        if (cat != null) row.getChildren().add(Kept.scope("build door", () -> Pieces.door("Build · " + cat, Palette.BUILDING, () -> s.ui.buildScreen.openCategory(cat))));
        row.getChildren().add(SectorScreen.spring());
        if (!SectorScreen.SECTOR_HOME.equals(s.sectorPage)) row.getChildren().add(Kept.scope("view", () -> StatementView.viewSwitch(s.statementView, s::pickView)));
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /* =====================================================================
       THE BALANCE SHEET: what it owns against what it owes and its owners' part
       ===================================================================== */

    /** One line of a side: its name and its figure. */
    record Line(String name, double amount) { }

    /** What a business owns, each part of SectorMonth.totalAssets() that is something, the largest first. */
    static List<Line> owns(SectorBooks.SectorMonth now) {
        List<Line> out = new ArrayList<>(List.of(new Line("Buildings", now.buildings()), new Line("Cash", now.cash()), new Line("Land", now.land()),
                new Line("Stock", now.inventory()), new Line("Other businesses' bonds", now.bondAssets()), new Line("Held abroad", now.foreignAssets()),
                new Line("Owed by the shops", now.tradeReceivables()), new Line("Borrowing costs to expense", now.borrowingCostsToExpense())));
        out.removeIf(l -> !Money.something(l.amount()));
        out.sort((a, b) -> Double.compare(b.amount(), a.amount()));
        return out;
    }

    /** The sheet in two columns, one figure a line, and what moved on last month under it: the statement that fits the panel. */
    VBox sheet(SectorBooks.SectorMonth now, SectorBooks.SectorMonth then, boolean known) {
        List<Line> owes = new ArrayList<>(List.of(new Line("Loans and bonds", now.bondsPayable())));
        if (Money.something(now.tradePayables())) owes.add(new Line("Owed to its suppliers", now.tradePayables()));
        VBox left = Kept.scope("owns", () -> side("WHAT IT OWNS", owns(now), "Owns", now.totalAssets()));
        VBox right = Kept.scope("owes", () -> {
            VBox c = side("WHAT IT OWES, AND ITS OWNERS' PART", owes, "Owes", now.totalLiabilities());
            c.getChildren().addAll(Kept.scope("equity", () -> line("Owners' equity", SectorScreen.m(now.equity()), now.equity() < 0 ? Palette.BAD : Palette.TEXT_HEAD, false)),
                    Kept.scope("share", () -> line("owners' share", now.totalAssets() > 0 ? String.format("%.1f%%", now.equity() / now.totalAssets() * 100) : "—",
                            Palette.TEXT_MUTED, false)),
                    Kept.scope("both", () -> line("Owes and equity", SectorScreen.m(now.totalLiabilities() + now.equity()), Palette.TEXT_HEAD, true)));
            return c;
        });
        javafx.scene.layout.GridPane two = Pieces.equalColumns(2, Palette.GAP_SECTION);
        two.add(left, 0, 0);
        two.add(right, 1, 0);
        VBox card = SectorScreen.card(two);
        if (!known) return card;
        javafx.scene.layout.FlowPane moved = Kept.scope("moved", () -> SectorScreen.flowOf(10, PanelPieces.note("against last month", Palette.TEXT_MUTED),
                move("owns", now.totalAssets() - then.totalAssets(), true), move("cash", now.cash() - then.cash(), true),
                move("owes", now.totalLiabilities() - then.totalLiabilities(), false), move("equity", now.equity() - then.equity(), true)));
        Kept.tip(moved, "Last month: owned " + SectorScreen.m(then.totalAssets()) + ", owed " + SectorScreen.m(then.totalLiabilities())
                + ", equity " + SectorScreen.m(then.equity()) + ", cash " + SectorScreen.m(then.cash()), 300);
        card.getChildren().add(moved);
        return card;
    }

    private static Label move(String what, double by, boolean goodUp) {
        boolean none = Math.abs(toDollars(by)) < .5;
        return PanelPieces.note(what + " " + (none ? "no change" : (by > 0 ? "+" : "−") + SectorScreen.m(Math.abs(by))),
                none ? Palette.TEXT_MUTED : by > 0 == goodUp ? Palette.GOOD : Palette.BAD);
    }

    private static VBox side(String heading, List<Line> lines, String total, double sum) {
        Label h = Kept.label(heading);
        h.setStyle(Palette.strong(Palette.SIZE_LABEL, Palette.TEXT_LABEL));
        h.setWrapText(true);
        VBox c = Kept.column(5, h);
        for (Line l : lines) c.getChildren().add(Kept.scope(l.name(), () -> line(l.name(), SectorScreen.m(l.amount()),
                l.amount() < 0 ? Palette.BAD : Money.something(l.amount()) ? Palette.TEXT_HEAD : Palette.TEXT_SPENT, false)));
        c.getChildren().add(Kept.scope("total", () -> line(total, SectorScreen.m(sum), Palette.TEXT_HEAD, true)));
        return c;
    }

    private static HBox line(String name, String figure, String tone, boolean total) {
        Label n = Kept.label(name);
        n.setStyle(total ? Palette.strong(Palette.SIZE_BODY, Palette.TEXT_HEAD) : Palette.words(Palette.SIZE_BODY, Palette.TEXT_BODY));
        n.setWrapText(true);
        n.setMinWidth(0);
        Label f = Kept.label(figure);
        f.setMinWidth(Region.USE_PREF_SIZE);
        f.setStyle(total ? Palette.figure(Palette.SIZE_BODY + 1, tone) : Palette.figureRegular(Palette.SIZE_BODY, tone));
        HBox row = Kept.row(Palette.GAP, n, SectorScreen.spring(), f);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setStyle("-fx-padding: " + (total ? "4 0 0 0" : "0") + "; -fx-border-color: " + Palette.HAIRLINE + "; -fx-border-width: " + (total ? 1 : 0) + " 0 0 0;");
        return row;
    }

    /** A step's bar from the middle of its track: to the right for a rise, to the left for a fall, its length its share of the largest step's. */
    static final class MoveBar extends javafx.scene.layout.Pane {
        private final Region track = new Region(), fill = new Region(), axis = new Region();
        private double share = Double.NaN;

        MoveBar() {
            getChildren().addAll(track, fill, axis);
            track.setStyle("-fx-background-color: " + Palette.PANEL + "; -fx-background-radius: 3;");
            axis.setStyle("-fx-background-color: " + Palette.TEXT_MUTED + ";");
            setMinWidth(60);
            // ...its own width, and not where layout put its parts: a row sharing out the room by that moved a pixel at the next redraw.
            setPrefWidth(60);
            setMinHeight(10);
            setPrefHeight(10);
        }

        void set(double share, String colour) {
            fill.setStyle("-fx-background-color: " + colour + "; -fx-background-radius: 2;");
            if (share == this.share) return;
            this.share = share;
            requestLayout();
        }

        @Override protected void layoutChildren() {
            double w = getWidth(), h = getHeight(), half = w / 2, long_ = Math.max(1, Math.abs(share) * half);
            track.resizeRelocate(0, 0, w, h);
            fill.resizeRelocate(share >= 0 ? half : half - long_, 0, long_, h);
            axis.resizeRelocate(Math.floor(half), -1, 1, h + 2);
        }
    }
}
