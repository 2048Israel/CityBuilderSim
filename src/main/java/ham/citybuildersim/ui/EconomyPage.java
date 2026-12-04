package ham.citybuildersim.ui;

import ham.citybuildersim.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * Sectors' first chip, THE ECONOMY (UX20, mockup 12; it was Government's Output page, 0.7.31): what the city makes and who buys it,
 * beside the list's who makes it. The year's output on top with the month, the real growth and the trend beside it; the two things the
 * figures say, as alarms (construction's share of the month, the trade deficit the builders' materials make); the month as one bar with
 * GDP as the tick and four tiles under it, each with its parts; the imports by who buys them; and the rolling year, the chart
 * Government's Output drew (TimeChart over HistoryScreen.gdpStack, moved as it stood), wide - in the panel a line with the doors
 * "Open wide" and "History".
 *
 * <p>WHY HERE. Only one of the four parts, the government's, is the government's: the rest is what the shops sell, what the builders
 * put up and what is bought abroad, which is the sectors' business. Government keeps the tax take against GDP (its own pages). Every
 * figure is a getter of {@link NationalAccounts} (or the year book's real growth the header's tile reads), formatted; the one sum
 * is the imports, where the model has three lines and no total (getNetExports() is its own minus of the three).
 *
 * <p>Drawn by SectorScreen in two forms from the same sections - the panel's column, and the wide page under its frame - each node
 * through Kept, so the clock's redraw hands back last month's nodes.
 */
final class EconomyPage {

    /** The share of a month's output that is construction put up, from which the page says the town is mostly building (mockup 12: three quarters of the month). */
    static final double CONSTRUCTION_HEAVY = .5;

    /** How much of the stage the fixed frame takes above the wide page's scroller - its head and its row of chips, and their gaps - until the frame is laid out and its own height is read. */
    static final double FRAME_CHROME = 112;

    /** How wide the hero's four small figures are beside the year: the panel's two and two, and the wide page's four across. */
    private static final double HERO_FIGURES_PANEL = 220, HERO_FIGURES_WIDE = 560;

    /** The wide chart's width, as Government's Output drew it (the panel draws no chart: its line opens this page wide). */
    private static final double CHART_WIDE = 880;

    /** The page's (i). */
    static final String ECONOMY_INFO = "What the city makes and who buys it: this month's output as the four things that buy it - "
            + "what households spend, what is built or put in store, what the government's own services cost, and what is sold "
            + "abroad less what is bought - and the year they make, with the rolling year behind it. The businesses beside this "
            + "page are who makes it. Government keeps the tax take against the year's output.";

    /** The layers caption's (i). */
    static final String LAYERS_INFO = "What GDP is made of over the years, as City History draws it in layers: "
            + "consumption, investment and government stacked, each a rolling year in founding money, and the line "
            + "real GDP - the gap between the stack and the line is net exports, negative below it. The tiles "
            + "above are this month's, in today's money.";

    /** P34: stock built up. */
    static final String STOCK_INFO = "Stock built up is output that has been made and not yet sold, so it counts "
            + "the month it was produced rather than the month it clears.";

    /** P35, rewritten (B5): what G is, as the model counts it. */
    static final String GOVERNMENT_INFO = "Services with no market price, valued at cost: the utilities' staff, "
            + "care, the schools, police and prisons, and the buses' and trains' staff and upkeep. The fees and fares "
            + "are transfers, not a second lot of output. Land trading is not output.";

    /** Net exports: the sum behind the tile (the three imports' lines are the model's, their total is not). */
    static final String TRADE_INFO = "What was sold abroad against what was bought: exports are every sector's; imports are "
            + "the shops' food, the builders' building materials and everyone else's. Since HL1 the rest leaves out what "
            + "Business Services buys abroad for the bank: the bank's output is in no term of GDP.";

    /** P37, on the month on month. */
    static final String MOM_INFO = "Month-on-month annualised is one month multiplied up - compounded, so a city "
            + "growing 2% a month is growing 27% a year - and it swings hard on a city this size. The year-on-year "
            + "figure is the one to steer by.";

    /** P36's point, on the month a year ago: nominal, where the header's tile is real. */
    static final String YOY_INFO = "This month's output against the same month a year ago, in today's money - "
            + "nominal, so a rise in prices reads as growth. The header's GDP tile reads the real figure, prices "
            + "taken out, over a rolling year.";

    /** Why construction is most of the month, under its alarm. */
    private static final String BUILDING_WHY = "construction counts in the month it is put up, so a town still building shows it here";

    private final SectorScreen s;

    EconomyPage(SectorScreen s) {
        this.s = s;
    }

    private NationalAccounts accounts() {
        return s.ui.game.getEconomyManager().getNationalAccounts();
    }

    /* =====================================================================
       THE TWO FORMS
       ===================================================================== */

    /** The page in the panel (UX10): the row of chips under the frame's path line, and the sections in the scroller. */
    void panel() {
        NationalAccounts na = accounts();
        VBox column = Kept.scope("page", () -> {
            VBox c = PanelPieces.column();
            sections(c, na, true);
            return c;
        });
        ScrollPane body = PanelPieces.body(s.ui, column);
        s.body = body;
        VBox head = Kept.scope("head", () -> PanelPieces.head(Kept.scope("strip", s::topStrip)));
        s.ui.setPage(Kept.scope("panel", () -> PanelPieces.page(head, body)));
    }

    /** The page wide, over the map: Sectors' head and row of chips fixed, the sections in the scroller under them. */
    void wide() {
        NationalAccounts na = accounts();
        VBox page = Kept.scope("page", () -> {
            VBox p = Pieces.widePage();
            sections(p, na, false);
            return p;
        });
        HBox head = Kept.scope("head", () -> Pieces.pageHead("Sectors", Palette.BUSINESS, s::backToList, SectorScreen.TOP_PAGES[0], ECONOMY_INFO));
        VBox frame = Kept.column(Palette.GAP, head, Kept.scope("strip", s::topStrip));
        s.frameOver(frame, page, FRAME_CHROME);
    }

    /** The sections, top to bottom, the same in both forms but where a form needs its own (the hero's and the tiles' shape, the chart). */
    private void sections(VBox page, NationalAccounts na, boolean narrow) {
        page.getChildren().add(Kept.scope("hero", () -> hero(na, narrow)));
        page.getChildren().add(Kept.scope("alarms", () -> alarms(na)));
        page.getChildren().add(Kept.scope("month", () -> month(na)));
        page.getChildren().add(Kept.scope("tiles", () -> tiles(na, narrow)));
        page.getChildren().add(Kept.scope("imports", () -> imports(na)));
        page.getChildren().add(Kept.scope("year", () -> narrow ? yearLine() : yearChart()));
    }

    /* =====================================================================
       THE YEAR'S OUTPUT, ON TOP
       ===================================================================== */

    /** The header GDP tile's real growth, in its words (UserInterface's tile), without its verdict colour - that is the tile's. */
    static String realGrowthWords(int recorded, double grew) {
        if (recorded < 12) return "real growth from the second year";
        if (Double.isNaN(grew)) return "real growth from month 24";
        if (Math.abs(grew) < .0005) return "flat, real, 12 mo";
        return (grew > 0 ? "▲ " : "▼ ") + Formats.INSTANCE.change(grew, 0, "%.1f%%").replaceFirst("^-", "") + " real, 12 mo";
    }

    /** WHAT THE CITY MAKES: the year at the left, with this month, the real growth, the trend and the month on month beside it. */
    Region hero(NationalAccounts na, boolean narrow) {
        double annual = Pieces.annualGdp(na);
        boolean estimated = Pieces.gdpEstimated(na);
        long heads = s.ui.game.getPopulationManager().getPopulation();
        int recorded = na.getMonthsRecorded();
        // The header's own read (UP2): only the last month of the growth.
        double[] growth = YearBook.realGrowthTail(s.ui.game.getHistorySave(), 1);
        double grew = growth.length == 0 ? Double.NaN : growth[growth.length - 1];
        boolean known = recorded >= 12 && !Double.isNaN(grew);

        String after;
        if (!known) after = "Real growth comes " + (recorded < 12 ? "with the second year" : "from month 24") + ".";
        else if (Math.abs(grew) < .0005) after = "Flat in twelve months after prices.";
        else after = (grew > 0 ? "Up " : "Down ") + Formats.INSTANCE.change(grew, 0, "%.1f%%").replaceFirst("^-", "") + " in twelve months after prices"
                + (recorded >= 13 ? "; the month itself is " + GovernmentScreen.minus(Formats.INSTANCE.change(na.getYearOnYearGrowth(), 0, "%+.1f%%"))
                        + " on a year ago, before them." : ".");
        String said = GovernmentScreen.m(na.getGdp()) + " this month" + (heads > 0 && annual > 0 ? ", " + Money.moneyFull(annual / heads) + " a head" : "")
                + ". " + after;

        HBox year = Kept.row(6, GovernmentScreen.figure(GovernmentScreen.m(annual), 30, Palette.TEXT_HEAD),
                GovernmentScreen.words(estimated ? "a year, annualised from " + recorded + " months" : "a year", Palette.SIZE_BODY + 1, Palette.TEXT_LABEL));
        year.setAlignment(Pos.BASELINE_LEFT);
        VBox left = Kept.column(4, GovernmentScreen.caption("WHAT THE CITY MAKES", ECONOMY_INFO), year,
                Kept.scope("said", () -> GovernmentScreen.words(said, Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL)));
        left.setMinWidth(0);
        left.setId("sectors.economy.year");
        HBox.setHgrow(left, Priority.ALWAYS);

        String growthTone = !known || Math.abs(grew) < .0005 ? Palette.TEXT_HEAD : grew > 0 ? Palette.GOOD : Palette.BAD;
        String growthValue = !known ? "—" : Math.abs(grew) < .0005 ? "flat"
                : (grew > 0 ? "▲ " : "▼ ") + Formats.INSTANCE.change(grew, 0, "%.1f%%").replaceFirst("^-", "");
        List<VBox> cells = List.of(
                Kept.scope("this month", () -> cell("THIS MONTH", GovernmentScreen.m(na.getGdp()), Palette.TEXT_HEAD, null, null)),
                Kept.scope("real", () -> cell("REAL, A YEAR", growthValue, growthTone, known ? "after prices" : realGrowthWords(recorded, grew), null)),
                Kept.scope("trend", () -> cell("A MONTH, TREND", GovernmentScreen.m(na.getTrendGdp()), Palette.TEXT_HEAD, "twelve-month average", null)),
                Kept.scope("mom", () -> cell("MONTH ON MONTH", GovernmentScreen.minus(Formats.INSTANCE.change(na.getMonthlyGrowthAnnualised(), 0, "%+.0f%%")),
                        Palette.TEXT_HEAD, "annualised", MOM_INFO)));
        GridPane grid = Pieces.equalColumns(narrow ? 2 : 4, 12);
        grid.setVgap(8);
        for (int i = 0; i < cells.size(); i++) grid.add(cells.get(i), i % (narrow ? 2 : 4), i / (narrow ? 2 : 4));
        grid.setId("sectors.economy.figures");

        // The figures stand beside the year in both forms (mockup 12): two and two in the panel, four across wide.
        double across = narrow ? HERO_FIGURES_PANEL : HERO_FIGURES_WIDE;
        grid.setMinWidth(across);
        grid.setPrefWidth(across);
        grid.setMaxWidth(across);
        HBox card = Kept.row(narrow ? 16 : 24, left, grid);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setMaxWidth(Double.MAX_VALUE);
        card.setStyle("-fx-padding: 14 16 14 16; -fx-background-color: " + Palette.RAISED + ";"
                + " -fx-background-radius: 8; -fx-border-radius: 8; -fx-border-color: " + Palette.EDGE + ";");
        return card;
    }

    /** One of the hero's small figures: its caption (with an (i) when it has one), the figure, and a note under it. */
    private static VBox cell(String label, String value, String tone, String note, String info) {
        Label l = Kept.label(label);
        l.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_LABEL));
        l.setMinWidth(Region.USE_PREF_SIZE);
        HBox top = Kept.row(4, l);
        if (info != null) top.getChildren().add(Kept.scope("info", () -> Pieces.infoButton(info, true)));
        top.setAlignment(Pos.CENTER_LEFT);
        VBox c = Kept.column(1, top, GovernmentScreen.figure(value, Palette.SIZE_HEADING, tone));
        if (note != null && !note.isEmpty()) c.getChildren().add(Kept.scope("note", () -> GovernmentScreen.words(note, Palette.SIZE_LABEL, Palette.TEXT_MUTED)));
        c.setMinWidth(0);
        return c;
    }

    /* =====================================================================
       WHAT THE FIGURES SAY, AS ALARMS
       ===================================================================== */

    /** Construction's share of the month and the trade deficit, each with the door that mends it; one line when neither is out of line. */
    VBox alarms(NationalAccounts na) {
        double gdp = na.getGdp(), construction = na.getInvestmentConstruction();
        boolean building = gdp > 0 && construction >= CONSTRUCTION_HEAVY * gdp;
        double net = na.getNetExports(), food = na.getImportsFood(), materials = na.getImportsMaterials();
        boolean short_ = net < 0;
        VBox column = Kept.column(6);
        column.setId("sectors.economy.alarms");
        if (building) column.getChildren().add(Kept.scope("building", () -> PanelPieces.alarm(Icons.CRANE, Palette.ACCENT,
                GovernmentScreen.m(construction), "of this month's " + GovernmentScreen.m(gdp) + " is construction put up", BUILDING_WHY,
                Pieces.doorPill("Build", Icons.BUILD, Palette.BUILDING, () -> s.ui.buildScreen.showOverview()))));
        if (short_) column.getChildren().add(Kept.scope("deficit", () -> {
            List<String> why = new ArrayList<>();
            if (materials > 0) why.add("the builders bought " + GovernmentScreen.m(materials) + " of materials abroad");
            if (food > 0) why.add("the shops " + GovernmentScreen.m(food) + " of food");
            return PanelPieces.alarm(Icons.TRADE, Palette.WARN, GovernmentScreen.m(net), "net exports: it buys more abroad than it sells",
                    why.isEmpty() ? "it bought more abroad than it sold" : String.join("; ", why),
                    Pieces.doorPill("Trade", Icons.TRADE, Palette.ACCENT, () -> s.ui.tradeScreen.openOverview()));
        }));
        if (!building && !short_) column.getChildren().add(Kept.scope("well", () ->
                PanelPieces.allWell("Nothing out of line: the town is not mostly building, and it sells abroad as much as it buys.")));
        return column;
    }

    /* =====================================================================
       THE MONTH, AS ONE BAR, AND FOUR TILES
       ===================================================================== */

    /** The month's output as one bar: its four parts, what the parts that add come to, what the ones below nothing take off, and GDP, which is the one less the other. */
    record OutputBar(String[] names, double[] values, String[] colours, double adds, double less, double gdp) {
        static OutputBar of(NationalAccounts na) {
            double[] v = {na.getConsumption(), na.getInvestment(), na.getGovernment(), na.getNetExports()};
            double adds = 0, less = 0;
            for (double x : v) if (x >= 0) adds += x; else less -= x;
            return new OutputBar(new String[] {"consumption", "investment", "government", "net exports"}, v,
                    new String[] {Palette.GDP_LAYERS[0], Palette.GDP_LAYERS[1], Palette.GDP_LAYERS[2], Palette.TEXT_MUTED}, adds, less, na.getGdp());
        }
    }

    /**
     * A STACKED BAR, NOT A RING, and the reason is arithmetic rather than taste: net exports can be negative, and a ring cannot draw a wedge
     * that subtracts. The parts that add stand end to end, the mark is where GDP ends, and a part below nothing is what lies past the mark
     * (UX10: it was drawn as one more part that added, so the bar's length was more than the GDP over it). Net exports in the muted ink, not
     * green or red (B4).
     */
    VBox month(NationalAccounts na) {
        OutputBar whole = OutputBar.of(na);
        List<Pieces.Segment> parts = new ArrayList<>();
        for (int i = 0; i < whole.names().length; i++) {
            double v = whole.values()[i];
            parts.add(new Pieces.Segment(Math.max(0, v), whole.colours()[i], false, null, null,
                    whole.names()[i] + "\n" + GovernmentScreen.s(v), null));
        }
        List<Pieces.Tick> mark = whole.less() > 0
                ? List.of(new Pieces.Tick(whole.gdp(), Palette.TEXT_HEAD, 2, null, "GDP\n" + GovernmentScreen.m(whole.gdp()))) : List.of();
        javafx.scene.layout.FlowPane key = Kept.flow(14, 2);
        for (int i = 0; i < whole.names().length; i++) {
            key.getChildren().add(Pieces.keySwatch(whole.colours()[i], whole.names()[i] + " " + GovernmentScreen.m(whole.values()[i])));
        }
        if (whole.less() > 0) key.getChildren().add(Kept.scope("tick", () -> Pieces.keySwatch(Palette.TEXT_HEAD, "the tick: GDP, " + GovernmentScreen.m(whole.gdp()))));
        VBox bar = Kept.column(4, Pieces.segmentBar(parts, 0, mark, 0, 14), key);
        bar.setId("sectors.economy.bar");
        if (whole.less() > 0) bar.getChildren().add(Kept.scope("less", () -> GovernmentScreen.words("The bar runs " + GovernmentScreen.m(whole.less())
                + " past the " + GovernmentScreen.m(whole.gdp()) + ": that much came from abroad or out of stock.", Palette.SIZE_LABEL, Palette.TEXT_MUTED)));
        return Kept.column(6, PanelPieces.groupHead(Icons.REPORTS, Palette.BUSINESS, "This month, as one bar",
                "consumption, investment, the government, trade", null), GovernmentScreen.card(bar));
    }

    /** The four tiles, each with its parts: two and two in the panel, in one row wide. */
    Region tiles(NationalAccounts na, boolean narrow) {
        double exports = na.getExports(), net = na.getNetExports();
        String invested = "construction " + GovernmentScreen.m(na.getInvestmentConstruction()) + ", stock " + GovernmentScreen.s(na.getInvestmentInventories())
                + (na.getInvestmentValuables() != 0 ? ", gold from the mint " + GovernmentScreen.m(na.getInvestmentValuables()) : "");
        List<PanelPieces.Tile> four = List.of(
                PanelPieces.Tile.of(Icons.SHOPS, "Consumption", GovernmentScreen.m(na.getConsumption()), Palette.TEXT_HEAD,
                        "the shops " + GovernmentScreen.m(na.getConsumptionGoods()) + ", rent " + GovernmentScreen.m(na.getConsumptionHousing())),
                PanelPieces.Tile.of(Icons.CRANE, "Investment", GovernmentScreen.m(na.getInvestment()), Palette.TEXT_HEAD, invested).to(STOCK_INFO, null),
                PanelPieces.Tile.of(Icons.GOVERNMENT, "Government", GovernmentScreen.m(na.getGovernment()), Palette.TEXT_HEAD, "its own services, at cost")
                        .to(GOVERNMENT_INFO, n -> s.ui.governmentScreen.open("Spending", null)),
                PanelPieces.Tile.of(Icons.TRADE, "Net exports", GovernmentScreen.s(net), net < 0 ? Palette.WARN : Palette.TEXT_HEAD,
                        "exports " + GovernmentScreen.m(exports) + ", imports " + GovernmentScreen.m(importsOf(na)))
                        .to(TRADE_INFO, n -> s.ui.tradeScreen.openOverview()));
        VBox column = Kept.column(6);
        column.setId("sectors.economy.tiles");
        if (!narrow) {
            column.getChildren().add(Kept.scope("row", () -> PanelPieces.tiles(four)));
        } else {
            column.getChildren().add(Kept.scope("top", () -> PanelPieces.tiles(four.subList(0, 2))));
            column.getChildren().add(Kept.scope("bottom", () -> PanelPieces.tiles(four.subList(2, 4))));
        }
        return column;
    }

    /** What the city bought abroad: the shops' food, the builders' materials and everyone else's - the model has the three lines and no total, as getNetExports() works it out from them. */
    private static double importsOf(NationalAccounts na) {
        return na.getImportsFood() + na.getImportsMaterials() + na.getImportsRawMaterial();
    }

    /* =====================================================================
       WHO BUYS ABROAD
       ===================================================================== */

    /** The imports by who buys them, a row each, the biggest first; the goods in the name, since ScaleRow's tag sits after the bar and a full bar ran under it. */
    VBox imports(NationalAccounts na) {
        double food = na.getImportsFood(), materials = na.getImportsMaterials(), rest = na.getImportsRawMaterial();
        Sectors sectors = s.ui.game.getSectors();
        record Buyer(String name, String tag, String icon, double amount, Runnable go, String tip) { }
        List<Buyer> buyers = new ArrayList<>(List.of(
                new Buyer("The builders' materials", null, Icons.ofSector(sectors.construction()), materials,
                        () -> s.openSectorBooks(sectors.construction(), SectorScreen.SECTOR_HOME), "Building materials the builders bought abroad"),
                new Buyer("Everyone else", null, Icons.SECTOR, rest, () -> s.ui.tradeScreen.openOverview(), "What every other sector bought abroad"),
                new Buyer("The shops' food", null, Icons.ofSector(sectors.retail()), food,
                        () -> s.openSectorBooks(sectors.retail(), SectorScreen.SECTOR_HOME), "Food the shops bought abroad")));
        buyers.sort(Comparator.<Buyer>comparingDouble(Buyer::amount).reversed());
        double scale = Math.max(Math.max(food, materials), Math.max(rest, 1e-9));
        List<Pieces.ScaleRow> rows = new ArrayList<>();
        for (Buyer b : buyers) {
            Pieces.ScaleRow row = Pieces.ScaleRow.of(b.name(), GovernmentScreen.m(b.amount()),
                            List.of(Pieces.Run.of(0, b.amount(), Palette.BUSINESS_DARK).tip(b.tip() + "\n" + GovernmentScreen.m(b.amount()))))
                    .icon(b.icon()).go(b.go()).empty("nothing this month");
            rows.add(b.tag() == null ? row : row.tag(b.tag(), Palette.TEXT_MUTED));
        }
        VBox card = GovernmentScreen.card(Pieces.scaleRows(rows, scale, List.of(), 150, 64, 8));
        card.setId("sectors.economy.imports");
        return Kept.column(6, PanelPieces.groupHead(Icons.TRADE, Palette.BUSINESS, "Who buys abroad", GovernmentScreen.m(importsOf(na)) + " of imports", null), card);
    }

    /* =====================================================================
       THE ROLLING YEAR
       ===================================================================== */

    /** The panel's line for the chart: what it is, "Open wide", and the door to History's. */
    VBox yearLine() {
        return Kept.column(6, PanelPieces.groupHead(Icons.REPORTS, Palette.BUSINESS, "The rolling year", null,
                        Pieces.door("History", Palette.ACCENT, () -> s.ui.historyScreen.openOn(HistoryScreen.LAYERED))),
                PanelPieces.openWide(s.ui, "The rolling year, in founding money, with the stack behind it", null));
    }

    /** The chart wide, as Government's Output drew it: History's layers over a rolling year in founding money, the line real GDP, and the layers' key. */
    VBox yearChart() {
        HistorySave h = s.ui.game.getHistorySave();
        HistoryScreen.Trace trace = s.ui.historyScreen.traceFor(HistoryScreen.LAYERED);
        String unit = trace.unit();
        TimeChart.Stack stack = s.ui.historyScreen.gdpStack(h, unit);
        // Kept (KP6): made once in its scope, told its data and its size at every draw (BankScreen.chart()'s way).
        TimeChart chart = TimeChart.kept("sectors:economy", s.ui.historyScreen, null, null, false);
        chart.setData(h.getMonth(),
                List.of(new TimeChart.Line(HistoryScreen.LAYERED, trace.label(), HistoryScreen.LAYERED_LINE, 0,
                        s.ui.historyScreen.historyValues(h, HistoryScreen.LAYERED),
                        v -> HistoryScreen.plotScale(unit, v), v -> s.ui.historyScreen.fmtUnit(unit, v), "")),
                HistoryScreen.axisFor(unit), null, false, false, stack, List.of(), List.of(), List.of(),
                "from the end of the first year");
        chart.setSize(CHART_WIDE, 220);
        VBox left = Kept.column(4, GovernmentScreen.caption("WHAT THE CITY MAKES · a rolling year, in founding money", LAYERS_INFO), chart,
                Kept.scope("layers key", () -> s.ui.historyScreen.layersKey(stack.layers(), CHART_WIDE)));
        left.setMinWidth(0);
        left.setId("sectors.economy.chart");
        return Kept.column(6, PanelPieces.groupHead(Icons.REPORTS, Palette.BUSINESS, "The rolling year", null,
                        Pieces.door("History", Palette.ACCENT, () -> s.ui.historyScreen.openOn(HistoryScreen.LAYERED))),
                GovernmentScreen.card(left));
    }
}
