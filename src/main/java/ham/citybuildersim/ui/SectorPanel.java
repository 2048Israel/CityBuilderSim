package ham.citybuildersim.ui;

import ham.citybuildersim.BuildCard;
import ham.citybuildersim.BusinessDebtManager;
import ham.citybuildersim.Sector;
import ham.citybuildersim.SectorBooks;
import ham.citybuildersim.SectorFlow;
import ham.citybuildersim.sectors.Retail;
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

import static ham.citybuildersim.ui.Money.toDollars;

/**
 * The Sectors tab drawn in the panel beside the map (UX10, mockup 2): the list a row a business, and a business's
 * five pages under its five figures.
 *
 * <p>WHY. The list was a card a business three abreast, in Build's market order: thirteen of a young town's thirty-odd
 * said "no plant standing", the ones losing money stood wherever their group put them, and why one was losing - "power
 * 7%", "handed over 28% of what was asked" - was the smallest type on its card. In the panel the businesses losing money
 * come first, the worst of them at the top and in red; those with nothing standing are one line; and the reason is a
 * line of its own at reading size. A business's head is the frame's path line, its figures stand in one strip, and its
 * investors' word is at the head of the page that scrolls, on every page but Investors, which says it itself. Every
 * figure is the wide pages' own ({@link SectorScreen#listFigures}, {@link SectorBooks}, {@link SectorFlow}).
 */
final class SectorPanel {

    /** The list's fold of the businesses with nothing standing: its key among the open folds. */
    static final String NOTHING = "nothing built";

    /** What the list's (i) holds. */
    static final String LIST_INFO = "What the city's businesses kept this month, after tax. Those losing money come first, the worst at the top; "
            + "then the rest, in the order Build lays its market out. A row says what the business kept, its workers, how much of what its plants "
            + "could make they made and what cuts that most, and what its investors decided this month. A row opens the business's books.\n\n"
            + "Show more adds its group on Build, its last two years, and its revenue, margin, cash, debt and posts.";

    private final SectorScreen s;

    SectorPanel(SectorScreen s) {
        this.s = s;
    }

    /* =====================================================================
       THE LIST
       ===================================================================== */

    /** The businesses as the list ranks them: those losing money, the worst first; the rest that stand, in Build's market order; and those with nothing standing. */
    record Ranked(List<Sector> losing, List<Sector> rest, List<Sector> nothing) {
        static Ranked of(SectorBooks books, List<Sector> order) {
            List<Sector> losing = SectorScreen.listFigures(books, order).losing();
            List<Sector> rest = new ArrayList<>(), nothing = new ArrayList<>();
            for (Sector x : order) {
                if (losing.contains(x)) continue;
                (bare(x) ? nothing : rest).add(x);
            }
            return new Ranked(losing, rest, nothing);
        }

        /** Nothing standing and nobody at work: no row to read (what its cash earned is on its line). */
        private static boolean bare(Sector x) {
            return SectorFlow.plant(x).none() && x.getWorkers() < .5;
        }
    }

    void list() {
        SectorBooks books = s.ui.game.getSectorBooks();
        List<Sector> order = s.marketOrder();
        Ranked ranked = Ranked.of(books, order);
        boolean quiet = SectorScreen.noWordYet(s.ui.game, order);
        java.util.Map<String, List<? extends Number>> series = s.ui.game.getHistorySave().seriesByName();

        VBox column = Kept.scope("page", () -> {
            VBox c = PanelPieces.column();
            if (books.isEmpty()) c.getChildren().add(Kept.scope("empty", () ->
                    SectorScreen.alertLine(Icons.ALERT, Palette.WARN, "Nothing recorded yet", SectorScreen.NOTHING_YET_LIST, null)));
            if (quiet) c.getChildren().add(Kept.scope("quiet", () ->
                    SectorScreen.alertLine(Icons.SECTOR, Palette.TEXT_LABEL, NO_WORD_YET, null, null)));
            if (!ranked.losing().isEmpty()) c.getChildren().add(Kept.scope("losing", () ->
                    rows("LOSING MONEY, " + ranked.losing().size() + " OF " + order.size(), ranked.losing(), books, series, quiet)));
            if (!ranked.rest().isEmpty()) c.getChildren().add(Kept.scope("rest", () ->
                    rows(ranked.losing().isEmpty() ? "THE SECTORS" : "THE REST", ranked.rest(), books, series, quiet)));
            if (!ranked.nothing().isEmpty()) c.getChildren().add(Kept.scope("nothing", () -> nothing(ranked.nothing())));
            return c;
        });
        ScrollPane body = PanelPieces.body(s.ui, column);
        s.body = body;
        VBox head = Kept.scope("head", () -> PanelPieces.head(Kept.scope("figures", () -> listFigures(books, order)), Kept.scope("strip", s::topStrip), Kept.scope("tools", this::listTools)));
        s.ui.setPage(Kept.scope("panel", () -> PanelPieces.page(head, body)));
    }

    /** The list's one line while no business has a word for the month. */
    static final String NO_WORD_YET = "Nothing recorded since the city was loaded or founded: a month on, each row says what its investors think.";

    /** The list's four figures: the wide strip's own. */
    private Region listFigures(SectorBooks books, List<Sector> order) {
        SectorScreen.ListFigures l = SectorScreen.listFigures(books, order);
        String category = l.door();
        return PanelPieces.figures(List.of(
                new PanelPieces.Figure("KEPT", SectorScreen.m(l.kept()), l.kept() < 0 ? Palette.BAD : Palette.TEXT_HEAD,
                        "a month, after tax", l.compared() ? l.moved() : null, l.keptInfo(), null),
                new PanelPieces.Figure("LOSING", String.valueOf(l.losing().size()), l.losing().isEmpty() ? Palette.TEXT_HEAD : Palette.BAD,
                        "of " + order.size() + " sectors", null, l.losing().isEmpty() ? l.losers() : l.losingInfo(), null),
                PanelPieces.Figure.of("WORKERS", Money.people(Math.round(l.workers())), Palette.TEXT_HEAD, String.format("of %,d posts", l.posts())),
                new PanelPieces.Figure("RUNNING AT", l.range(), Palette.TEXT_HEAD, l.throttles(), null, SectorScreen.RUNNING_INFO
                        + (category == null ? "" : "\n\nBuild › " + category + ": the thinnest throttle"),
                        category == null ? null : () -> s.ui.buildScreen.openCategory(category))));
    }

    /** The list's (i) and Show more. */
    private HBox listTools() {
        HBox row = Kept.row(Palette.GAP, Pieces.infoButton(LIST_INFO, true), SectorScreen.spring(),
                Pieces.stepChip(s.sectorsExpanded ? "Show less" : "Show more", () -> {
                    s.sectorsExpanded = !s.sectorsExpanded;
                    s.showSectorMenu();
                }, false));
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /** A heading and its rows, on one card. */
    private VBox rows(String heading, List<Sector> which, SectorBooks books, java.util.Map<String, List<? extends Number>> series, boolean quiet) {
        VBox box = Kept.column(0, Kept.scope("heading", () -> {
            Label l = Kept.label(heading);
            l.setStyle(Palette.strong(Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL) + " -fx-padding: 2 0 4 2;");
            return l;
        }));
        for (Sector x : which) box.getChildren().add(Kept.scope(x.key(), () -> row(x, books, series, quiet)));
        return box;
    }

    /** One business: its icon, its name and what it kept; its workers and what its plants run at, the reason at reading size; its investors' word. */
    private VBox row(Sector x, SectorBooks books, java.util.Map<String, List<? extends Number>> series, boolean quiet) {
        SectorBooks.SectorMonth now = books.get(x), then = books.previous(x);
        boolean loses = toDollars(now.netIncome()) <= -.5;
        Label name = Kept.label(x.label());
        name.setWrapText(true);
        name.setMinWidth(0);
        name.setStyle(Palette.strong(Palette.SIZE_HEADING + 1, Palette.TEXT_HEAD));
        Label kept = Kept.label(SectorScreen.m(now.netIncome()) + "/mo");
        kept.setMinWidth(Region.USE_PREF_SIZE);
        kept.setStyle(Palette.figure(Palette.SIZE_SECTION, loses ? Palette.BAD : Palette.TEXT_HEAD));
        kept.setId("sectors.kept." + x.key());
        HBox top = Kept.row(10, Pieces.iconSquare(Icons.ofSector(x), loses ? Palette.BAD : Palette.BUSINESS, 26, 14), name, SectorScreen.spring(), kept);
        top.setAlignment(Pos.CENTER_LEFT);

        // The reason at reading size, the throttle that cuts it most in its warning's colour (the smallest type on the card, until UX10).
        SectorFlow.Plant plant = SectorFlow.plant(x);
        String workers = String.format("%,.0f workers", x.getWorkers());
        String running = SectorScreen.runningWords(x, plant);
        int cut = running.indexOf(" · ");
        Label runs = Kept.scope("runs", () -> words(workers + " · " + (cut < 0 ? running : running.substring(0, cut)), Palette.TEXT_BODY));
        runs.setMinWidth(0);
        runs.setWrapText(true);
        HBox why = Kept.row(6, runs);
        if (cut >= 0) why.getChildren().add(Kept.scope("cut", () -> words("· " + running.substring(cut + 3), Palette.WARN)));
        why.getChildren().addAll(SectorScreen.spring(), Kept.scope("move", () -> words(moveWords(now, then), moveTone(now, then))));
        why.setAlignment(Pos.BASELINE_LEFT);

        VBox under = Kept.column(3, why);
        BuildCard.SectorInvestors si = BuildCard.sectorInvestors(s.ui.game, x);
        if (!(quiet && si.kind() == BuildCard.WordKind.NONE)) under.getChildren().add(Kept.scope("word", () -> word(si)));
        if (s.sectorsExpanded) under.getChildren().add(Kept.scope("more", () -> {
            HBox line = Kept.row(Palette.GAP_LOOSE, s.sparkline(series.get(ham.citybuildersim.HistorySave.netIncomeKey(x.key()))),
                    PanelPieces.note(s.groupWords(x), Palette.TEXT_MUTED));
            line.setAlignment(Pos.CENTER_LEFT);
            return Kept.column(4, line, s.sectorCardMore(x, now));
        }));
        under.setStyle("-fx-padding: 0 0 0 36;");
        VBox row = Kept.column(3, top, under);
        row.setId("sectors.row." + x.key());
        opens(row, x, "-fx-padding: 8 10 8 8; -fx-border-color: " + Palette.HAIRLINE + "; -fx-border-width: 1 0 0 0;");
        String blurb = x.blurb() == null || x.blurb().isBlank() ? x.label() : x.blurb();
        Kept.tip(name, blurb, 300);
        return row;
    }

    /** A row that opens a business's books, lit under the pointer. */
    private void opens(Region row, Sector x, String rest) {
        String hand = rest + " -fx-cursor: hand;", over = hand + " -fx-background-color: " + Palette.RAISED + ";";
        row.setStyle(row.isHover() ? over : hand);
        Kept.give(row.onMouseEnteredProperty(), e -> row.setStyle(over));
        Kept.give(row.onMouseExitedProperty(), e -> row.setStyle(hand));
        Kept.give(row.onMouseClickedProperty(), e -> s.openSectorBooks(x, SectorScreen.SECTOR_HOME));
    }

    private static Label words(String text, String tone) {
        Label l = Kept.label(text);
        l.setStyle(Palette.words(Palette.SIZE_BODY, tone));
        l.setMinWidth(Region.USE_PREF_SIZE);
        return l;
    }

    /** What it kept against last month's. */
    private static String moveWords(SectorBooks.SectorMonth now, SectorBooks.SectorMonth then) {
        double move = now.netIncome() - then.netIncome();
        return then.isEmpty() ? "" : Math.abs(toDollars(move)) < .5 ? "no change" : (move > 0 ? "▲ " : "▼ ") + SectorScreen.m(Math.abs(move));
    }

    private static String moveTone(SectorBooks.SectorMonth now, SectorBooks.SectorMonth then) {
        double move = now.netIncome() - then.netIncome();
        return then.isEmpty() || Math.abs(toDollars(move)) < .5 ? Palette.TEXT_SPENT : move < 0 ? Palette.BAD : Palette.GOOD;
    }

    /** Its investors' word for the month: the kind's icon, its word and the sector's. */
    private Node word(BuildCard.SectorInvestors si) {
        BuildCard.WordKind k = si.kind();
        Label l = PanelPieces.note(SectorScreen.kindWord(k) + "  " + SectorScreen.shortWord(s.sectorWords(si)), Palette.TEXT_MUTED);
        l.setMinWidth(0);
        HBox.setHgrow(l, Priority.ALWAYS);
        HBox row = Kept.row(6, Pieces.icon(SectorScreen.kindIcon(k), SectorScreen.kindColour(k), 12), l);
        row.setAlignment(Pos.CENTER_LEFT);
        Kept.tip(row, si.word().isEmpty() ? s.sectorWords(si) : si.word(), 300);
        return row;
    }

    /** The businesses with nothing standing, one line that opens to a line each. */
    private VBox nothing(List<Sector> which) {
        boolean shown = s.detailsOpen.contains(NOTHING);
        double kept = 0;
        for (Sector x : which) kept += s.ui.game.getSectorBooks().get(x).netIncome();
        Label toggle = Kept.label((shown ? "▾ " : "▸ ") + nothingWords(which.size(), kept));
        toggle.setStyle(Palette.words(Palette.SIZE_BODY, Palette.ACCENT) + " -fx-cursor: hand;");
        toggle.setId("sectors.nothing");
        Kept.give(toggle.onMouseClickedProperty(), e -> {
            if (!s.detailsOpen.remove(NOTHING)) s.detailsOpen.add(NOTHING);
            s.ui.redraw();
        });
        VBox box = Kept.column(0, toggle);
        if (shown) for (Sector x : which) box.getChildren().add(Kept.scope(x.key(), () -> bare(x)));
        box.setStyle("-fx-padding: 6 0 0 2;");
        return box;
    }

    /** "13 sectors with nothing built", and what they kept where it is something, so the rows and this come to KEPT. */
    static String nothingWords(int count, double kept) {
        return count + (count == 1 ? " sector" : " sectors") + " with nothing built" + (Math.abs(toDollars(kept)) < .5 ? "" : " · kept " + SectorScreen.m(kept));
    }

    private HBox bare(Sector x) {
        BuildCard.SectorInvestors si = BuildCard.sectorInvestors(s.ui.game, x);
        long onSite = SectorFlow.plant(x).onSite();
        Label name = Kept.label(x.label());
        name.setStyle(Palette.words(Palette.SIZE_BODY, Palette.TEXT_BODY));
        name.setMinWidth(Region.USE_PREF_SIZE);
        double kept = s.ui.game.getSectorBooks().get(x).netIncome();
        Label says = PanelPieces.note((onSite > 0 ? onSite + " being built" : SectorScreen.kindWord(si.kind()))
                + (Math.abs(toDollars(kept)) < .5 ? "" : " · kept " + SectorScreen.m(kept)), Palette.TEXT_MUTED);
        says.setMinWidth(0);
        HBox row = Kept.row(10, Pieces.iconSquare(Icons.ofSector(x), Palette.TEXT_LABEL, 22, 12), name, SectorScreen.spring(), says);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setId("sectors.bare." + x.key());
        opens(row, x, "-fx-padding: 4 10 4 6;");
        Kept.tip(row, si.word().isEmpty() ? s.sectorWords(si) : si.word(), 300);
        return row;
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
