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
        // The tabs first, as on The economy (UX20's EconomyPage.panel()) and the chain.
        VBox head = Kept.scope("head", () -> PanelPieces.head(Kept.scope("strip", s::topStrip),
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
        VBox head = Kept.scope("head", () -> PanelPieces.head(Kept.scope("strip", s::topStrip),
                Kept.scope("figures", () -> chainFigures(books, order))));
        s.ui.setPage(Kept.scope("panel", () -> PanelPieces.page(head, body)));
    }

    /** The chain's four figures: the list's KEPT and LOSING, and what is bought and sold abroad (the wide strip's own). */
    private Region chainFigures(SectorBooks books, List<Sector> order) {
        ChainView.Chain chain = ChainView.picture(s.ui.game);
        ChainView.Figures f = chain.figures();
        return PanelPieces.figures(List.of(
                new PanelPieces.Figure("IMPORTED", chain.recorded() ? SectorScreen.m(f.imported()) : "—", Palette.TEXT_HEAD, f.importedNote(), null, f.measure(), null),
                new PanelPieces.Figure("EXPORTED", chain.recorded() ? SectorScreen.m(f.exported()) : "—", Palette.TEXT_HEAD, f.exportedNote(), null, f.measure(), null),
                new PanelPieces.Figure("THE BALANCE", chain.recorded() ? SectorScreen.m(f.balance()) : "—", Palette.TEXT_HEAD, "sold abroad less bought", null, f.measure(), null)));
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
        SectorsView.Figures l = SectorsView.figures(books, order, s.ui.game.getDenomination());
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

    /* =====================================================================
       A BUSINESS: who it is, its four figures, its three pages, and the page on show
       ===================================================================== */

    /** The open business's page in its scroller, under what stays. */
    void business(Sector x, SectorBooks.SectorMonth now, SectorBooks.SectorMonth then, BuildCard.SectorInvestors si, VBox page, boolean animate) {
        // Its investors' word at the page's head: on Investors alone (UX21), and not where the page says it itself.
        boolean says = s.showsInvestorsLine() && !s.saysItself(now);
        VBox column = Kept.scope("column", () -> {
            VBox c = PanelPieces.column();
            if (says) c.getChildren().add(Kept.scope("investors", () -> s.investorsLine(si, animate, 22)));
            c.getChildren().add(page);
            return c;
        });
        ScrollPane body = PanelPieces.body(s.ui, column);
        s.body = body;
        VBox head = Kept.scope("head", () -> PanelPieces.head(Kept.scope("who", () -> s.panelHead(x)),
                Kept.scope("strip", () -> PanelPieces.tabs(SectorScreen.SECTOR_PAGES, s.sectorPage, s::open)),
                Kept.scope("vitals", () -> figures(x, now, then)), Kept.scope("tools", () -> tools(x))));
        s.ui.setPage(Kept.scope("panel", () -> PanelPieces.page(head, body)));
    }

    /** The four figures of a business: the wide strip's own, in the same words (SectorScreen's keptNote, cashNote, owesFigure and owesWords). */
    private Region figures(Sector x, SectorBooks.SectorMonth now, SectorBooks.SectorMonth then) {
        BusinessDebtManager credit = s.ui.game.getEconomyManager().getBusinessDebtManager();
        boolean blocked = credit.isBorrowingBlocked(x.key());
        javafx.scene.layout.GridPane grid = PanelPieces.figures(List.of(
                new PanelPieces.Figure("KEPT", SectorScreen.m(now.netIncome()), now.netIncome() < 0 ? Palette.BAD : Palette.TEXT_HEAD, SectorScreen.keptNote(now, then),
                        null, "Income: what it kept, and where the rest went", () -> s.open("Income")),
                PanelPieces.Figure.of("MARGIN", SectorScreen.marginWords(now.margin()),
                        now.margin() < 0 ? Palette.BAD : now.margin() < .05 ? Palette.WARN : Palette.GOOD, SectorScreen.MARGIN_NOTE)
                        .to("Income: the statement and its ratios", () -> s.open("Income")),
                PanelPieces.Figure.of("CASH", SectorScreen.m(now.cash()), now.cash() < 0 ? Palette.BAD : Palette.TEXT_HEAD, SectorScreen.cashNote(now))
                        .to("Cash & debt: where the cash went", () -> s.open("Cash & debt")),
                PanelPieces.Figure.of("OWES", SectorScreen.owesFigure(now), blocked ? Palette.BAD : now.leverage() > .6 ? Palette.WARN : Palette.TEXT_HEAD,
                        SectorScreen.owesWords(blocked, credit.getBlockedMonths(x.key()), credit.getRate(x.key())))
                        .to("Cash & debt: what it borrows on", () -> s.open("Cash & debt"))));
        grid.setId("sector.figures");
        return grid;
    }

    /** Under the pages: the door to its buildings on Build, and on a page with a statement the switch, Picture | Statement on The books and Summary | Statement on Investors (the blurb is under the name now). */
    private HBox tools(Sector x) {
        HBox row = Kept.row(Palette.GAP);
        String cat = BuildCard.categoryOf(s.ui.game, x);
        if (cat != null) row.getChildren().add(Kept.scope("build door", () -> Pieces.door("Build · " + cat, Palette.BUILDING, () -> s.ui.buildScreen.openCategory(cat))));
        row.getChildren().add(SectorScreen.spring());
        if (!SectorScreen.SECTOR_HOME.equals(s.sectorPage)) row.getChildren().add(Kept.scope("view", () -> StatementView.viewSwitch(s.viewFirst(), s.statementView, s::pickView)));
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }


    /* =====================================================================
       WHAT A BUSINESS OWNS (the books' Picture draws the sheet itself: SectorScreen.ownsCard)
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
}
