package ham.citybuildersim.ui;

import ham.citybuildersim.*;
import ham.citybuildersim.GamePrefs.ConsoleFigure;
import ham.citybuildersim.GamePrefs.ConsoleWing;
import java.util.*;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Arc;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.SVGPath;
import static ham.citybuildersim.ui.Pieces.*;
import static ham.citybuildersim.ui.FinancesScreen.words;
import static ham.citybuildersim.ui.FinancesScreen.wordsStyled;
import static ham.citybuildersim.ui.FinancesScreen.figure;

/**
 * The map's crowned bottom console (UX14): two independent wings and one fold handle.
 * WHY. Building and the city's paper were journeys through a page. These are second doors to the same tiles,
 * orders of one, borrowing ticket and finance forms; the clock and Treasury already stand in the top strip.
 */
final class BottomConsole {
    /** The shell's crown and ends, and its share of the window (Jerus's confirmed mock-03). */
    static final double CROWN = 110, END = 82, SHARE = .60, KNOB = 38;
    /** Space beside the panel and zoom, and between the shell and a card. */
    static final double SIDE = 16, ABOVE = 12;
    /** Cards take their content's height, up to this much, leaving the map around a short list. */
    static final double CARD_HEIGHT = 474;
    /** A quick-build tile or plain figure takes this much wing width before another is shown. */
    static final double FIGURE_WIDTH = 72;
    /** A gauge takes this much wing width before another is shown. */
    static final double GAUGE_WIDTH = 100;
    /** The buyback door appears when the money wing has this much width. */
    static final double BUYBACK_MIN_WIDTH = 240;
    /** The rollover door appears when the money wing has this much width. */
    static final double ROLLOVER_MIN_WIDTH = 350;
    /** The inflation gauge spans this many rate points on either side of the player's target. */
    static final double INFLATION_SPAN = .10;
    /** The unemployment gauge reaches its full arc at this share of the labour force. */
    static final double UNEMPLOYMENT_MAX = .30;
    /** The borrowing and policy-rate gauges reach their full arcs at this yearly rate. */
    static final double RATE_MAX = .15;
    private final UserInterface ui;
    private final Frame frame;
    final Pane box = new Pane() { @Override protected void layoutChildren() { lay(); } };
    final Pane shell = new Pane();
    private final SVGPath outline = new SVGPath();
    final HBox wings = new HBox(40);
    final Label knob;
    final VBox card = new VBox(8), body = new VBox(8);
    final ScrollPane scroll = new ScrollPane(body);
    final Kept.Pool pool = new Kept.Pool(), cardPool = new Kept.Pool();
    final CapChips rollover;
    boolean folded;
    private boolean on, panel;
    private double available, lastWidth = -1;
    private String surface;
    private List<CityNeeds.Need> needs = List.of();
    private List<BuildAdvice.Suggestion> advice = List.of();
    private boolean buildsRead;
    private final Map<String, BuildTiles.Page> tiles = new HashMap<>();

    BottomConsole(UserInterface ui, Frame frame) {
        this.ui = ui;
        this.frame = frame;
        rollover = new CapChips(() -> ui.game.getRolloverCap(), c -> ui.game.setRolloverCap(c), ui::redraw, ui::redrawSoon);
        box.setPickOnBounds(false);
        box.setMinSize(0, 0);
        shell.setManaged(false);
        outline.setFill(Color.web(Palette.STAGE));
        outline.setStroke(Color.web(Palette.EDGE));
        outline.setMouseTransparent(true);
        shell.getChildren().addAll(outline, wings);
        shell.setPickOnBounds(false);
        wings.setManaged(false);
        wings.setAlignment(Pos.TOP_CENTER);
        knob = new Label("⌄");
        knob.setAlignment(Pos.CENTER);
        knob.setMinSize(KNOB, KNOB);
        knob.setPrefSize(KNOB, KNOB);
        knob.setStyle("-fx-background-color: " + Palette.PANEL + "; -fx-background-radius: 24; -fx-border-radius: 24; -fx-border-color: "
                + Palette.EDGE + "; -fx-text-fill: " + Palette.TEXT_HEAD + "; -fx-font-size: 20; -fx-cursor: hand;");
        knob.setAccessibleText("Fold console");
        knob.setManaged(false);
        knob.setOnMouseClicked(e -> { fold(); e.consume(); });
        card.setManaged(false);
        card.setStyle("-fx-background-color: " + Palette.PANEL + "; -fx-background-radius: 10; -fx-border-radius: 10; -fx-border-color: "
                + Palette.EDGE + "; -fx-padding: 12;");
        card.setMinSize(0, 0);
        scroll.setFitToWidth(true);
        scroll.setMinSize(0, 0);
        VBox.setVgrow(scroll, Priority.ALWAYS);
        card.getChildren().add(scroll);
        box.getChildren().addAll(shell, knob, card);
        for (Node node : List.of(shell, card)) {
            node.setOnMousePressed(javafx.event.Event::consume);
            node.setOnMouseClicked(javafx.event.Event::consume);
            node.setOnScroll(javafx.event.Event::consume);
        }
        showIf(card, false);
    }

    /** With the frame, on the plain ground or beside the panel; never over a wide page or a film. */
    void place(boolean shown, boolean inPanel) {
        on = shown;
        panel = inPanel;
        showIf(box, on);
        if (!on) surface = null;
        if (on) draw();
        frame.ticket.standOver(on ? (folded ? KNOB : CROWN + KNOB / 2) : 0);
        box.requestLayout();
    }

    private void lay() {
        if (!on) return;
        double left = panel ? Frame.PANEL_WIDTH : 0;
        double construction = ui.constructionPanel != null && ui.constructionPanel.isVisible() ? ui.constructionPanel.getPrefWidth() : 0;
        double free = Math.max(0, box.getWidth() - left - Frame.GUTTER - construction - SIDE * 2);
        double width = folded ? Math.min(168, free) : Math.min(box.getWidth() * SHARE, free);
        double x = left + SIDE + (free - width) / 2, y = box.getHeight() - (folded ? 24 : CROWN);
        shell.resizeRelocate(x, y, width, folded ? 24 : CROWN);
        String path = "M0," + (folded ? 24 : CROWN) + " L0," + (folded ? 24 : 57)
                + " Q0," + (folded ? 0 : 30) + " " + width * .06 + "," + (folded ? 0 : CROWN - END)
                + " Q" + width * .5 + "," + (folded ? -12 : -24) + " " + width * .94 + "," + (folded ? 0 : CROWN - END)
                + " Q" + width + "," + (folded ? 0 : 30) + " " + width + "," + (folded ? 24 : 57)
                + " L" + width + "," + (folded ? 24 : CROWN) + " Z";
        if (!path.equals(outline.getContent())) outline.setContent(path);
        knob.resizeRelocate(x + (width - KNOB) / 2, y - KNOB / 2, KNOB, KNOB);
        wings.setVisible(!folded);
        available = Math.max(0, (width - 100) / 2);
        wings.resizeRelocate(30, 26, Math.max(0, width - 60), 80);
        if (Math.abs(lastWidth - width) > .5) { lastWidth = width; draw(); }
        if (surface != null) {
            double cw = Math.min(560, Math.max(220, free));
            double ch = Math.min(CARD_HEIGHT, Math.min(card.prefHeight(cw), Math.max(100, y - KNOB / 2 - ABOVE - 68)));
            boolean byZoom = surface.equals("lenses") || surface.equals("quick");
            double cx = byZoom ? box.getWidth() - Frame.GUTTER - construction - SIDE - cw
                    : surface.endsWith("left") ? x : Math.min(x + width - cw, box.getWidth() - Frame.GUTTER - SIDE - cw);
            card.resizeRelocate(Math.max(left + SIDE, cx), Math.max(60, y - KNOB / 2 - ABOVE - ch), cw, ch);
        }
    }

    void fold() { folded = !folded; surface = null; knob.setText(folded ? "⌃" : "⌄"); knob.setAccessibleText(folded ? "Unfold console" : "Fold console"); place(on, panel); }
    boolean escape() { if (surface == null) return false; open(null); return true; }
    boolean showingCard() { return on && surface != null; }

    /** A new city forgets purchases and the old city's form; a replay redraw keeps the chosen surface. */
    void forget(boolean keep) {
        pool.forget();
        cardPool.forget();
        rollover.leaveCity();
        if (!keep) surface = null;
    }

    void open(String next) {
        if (next != null) frame.ticket.close();
        if (!Objects.equals(surface, next)) { cardPool.forget(); scroll.setVvalue(0); }
        surface = next;
        if (next != null && next.equals("buyback")) {
            Debt d = ui.financesScreen.soonest();
            if (d != null) ui.financesScreen.prepareClose(d); else surface = "debt";
        }
        if (next != null && (!on || Set.of("debt", "buyback", "close", "rollover").contains(next) && !"ground".equals(frame.modeName()))) {
            frame.leaveMapTools();
            frame.showGround();
            return;
        }
        if (on) { draw(); box.requestLayout(); }
    }

    void buyback(Debt debt) {
        ui.financesScreen.prepareClose(debt);
        open("close");
    }

    void draw() {
        if (!on || ui.game == null) return;
        // As on Finances, a piece retired or replaced by a replay's load is no longer a buyback ticket.
        if (("close".equals(surface) || "buyback".equals(surface)) && (ui.financesScreen.closing == null
                || !ui.game.getDebtManager().getDebt().contains(ui.financesScreen.closing))) {
            surface = "debt";
            cardPool.forget();
        }
        buildsRead = false;
        Kept.draw(pool, () -> {
            List<Node> drawn = List.of(Kept.scope("left", () -> wing(true)), Kept.scope("right", () -> wing(false)));
            if (!wings.getChildren().equals(drawn)) wings.getChildren().setAll(drawn);
        });
        card.setVisible(surface != null);
        if (surface != null) Kept.Places.across(scroll, () -> Kept.draw(cardPool, this::drawCard));
    }

    private VBox wing(boolean left) {
        ConsoleWing kind = ui.prefs.getConsoleWing(left);
        VBox column = Kept.column(3);
        column.setMinWidth(0);
        column.setPrefWidth(available);
        column.setMaxWidth(available);
        HBox head = Kept.row(5, words(title(kind), 9, Palette.TEXT_LABEL));
        Region push = Kept.region(); HBox.setHgrow(push, Priority.ALWAYS);
        Label choose = Kept.label("⋯");
        choose.setStyle(Palette.words(12, Palette.TEXT_LABEL) + " -fx-padding: 0 4; -fx-cursor: hand;");
        Kept.tip(choose, "Choose this wing and its figures", 300);
        Kept.give(choose.onMouseClickedProperty(), e -> { open(left ? "settings-left" : "settings-right"); e.consume(); });
        head.getChildren().addAll(push, choose);
        column.getChildren().add(head);
        if (kind == ConsoleWing.QUICK_BUILD) column.getChildren().add(Kept.scope("build", this::quick));
        else if (kind == ConsoleWing.LENSES) column.getChildren().add(Kept.scope("lenses", () -> lensButtons(false)));
        else column.getChildren().add(Kept.scope(kind, () -> figures(left, kind == ConsoleWing.GAUGES)));
        if (kind == ConsoleWing.DEBT) {
            HBox actions = Kept.row(6, door("Borrow", "Borrow over the map", () -> { open(null); ui.openBorrowTicket(); }));
            if (available >= BUYBACK_MIN_WIDTH) actions.getChildren().add(door("Buy back", "Buy back a piece", () -> open("buyback")));
            if (available >= ROLLOVER_MIN_WIDTH) actions.getChildren().add(door("Rollover", "Choose how what falls due rolls", () -> open("rollover")));
            column.getChildren().add(actions);
            Kept.give(column.onMouseClickedProperty(), e -> { open("debt"); e.consume(); });
        }
        return column;
    }

    static String title(ConsoleWing wing) { return switch (wing) { case QUICK_BUILD -> "QUICK BUILD"; case DEBT -> "MONEY AND DEBT"; case GAUGES -> "THE CITY'S GAUGES"; case LENSES -> "MAP LENSES"; }; }

    private void readBuilds() {
        Game g = ui.game;
        if (buildsRead) return;
        buildsRead = true;
        needs = CityNeeds.measure(g, SummaryScreen.WORDS);
        advice = BuildAdvice.builds(BuildAdvice.suggest(g, needs));
        tiles.clear();
    }

    private HBox quick() {
        readBuilds();
        HBox row = Kept.row(10);
        double room = "quick".equals(surface) ? Math.min(536, Math.max(0, box.getWidth() - Frame.GUTTER - SIDE * 2)) : available;
        int limit = Math.max(1, (int) ((room - 40) / FIGURE_WIDTH));
        LinkedHashMap<String, String> picked = new LinkedHashMap<>();
        for (BuildAdvice.Suggestion s : advice) if (picked.size() < Math.min(3, limit)) picked.put(s.template().getName(), "Advice: ×" + s.count());
        // The session already keeps the last player orders. Before there are any, show the city's own sites.
        for (BuildScreen.Receipt r : ui.buildScreen.receipts) if (picked.size() < limit) picked.putIfAbsent(r.name(), "Your last: ×" + r.quantity());
        if (ui.buildScreen.receipts.isEmpty()) for (BuildingsTemplate t : ui.game.getBuildingManager().getTemplates()) {
            if (picked.size() >= limit) break;
            if (BuildCard.onSite(ui.game, t).citys() > 0) picked.putIfAbsent(t.getName(), "Your orders on site");
        }
        for (Map.Entry<String, String> entry : picked.entrySet()) {
            BuildingsTemplate t = ui.game.getBuildingManager().getTemplateByName(entry.getKey());
            if (t == null) continue;
            BuildAdvice.Category c = BuildAdvice.categoryOf(t);
            BuildTiles.Page page = tiles.computeIfAbsent(c.name(), ignored -> BuildTiles.of(ui.game, c, needs));
            BuildTiles.Tile tile = page.tile(t.getName());
            if (tile != null) row.getChildren().add(Kept.scope(t.getName(), () -> ui.buildScreen.panel.consoleTile(tile, entry.getValue(),
                    () -> ui.buildScreen.placeRun(Map.of(t, 1L),
                            new BuildScreen.RunFrom(BuildAdvice.OVERVIEW, EnumSet.noneOf(BuildingType.class), false), ui::redraw))));
        }
        if (picked.isEmpty()) row.getChildren().add(words("Nothing to suggest", 10, Palette.TEXT_MUTED));
        row.getChildren().add(door("More ›", "Open Build", () -> ui.buildScreen.openCategory("Overview")));
        return row;
    }

    private HBox figures(boolean left, boolean gauges) {
        HBox row = Kept.row(8);
        int limit = Math.max(1, (int) (available / (gauges ? GAUGE_WIDTH : FIGURE_WIDTH)));
        List<ConsoleFigure> chosen = ui.prefs.getConsoleFigures(left);
        for (ConsoleFigure key : chosen.stream().limit(limit).toList()) row.getChildren().add(Kept.scope(key, () -> {
            Reading r = reading(ui.game, key, ui.financesScreen.soonest());
            VBox f = Kept.column(1, words(r.label(), 8, Palette.TEXT_MUTED));
            if (gauges) {
                Gauge gauge = Kept.of(Gauge.class, Gauge::new); gauge.set(r.raw(), r.low(), r.high()); f.getChildren().add(gauge);
            }
            f.getChildren().add(figure(r.value(), 13, Palette.TEXT_HEAD));
            if (!gauges) f.getChildren().add(words(r.note(), 8, Palette.TEXT_LABEL));
            f.setMinWidth(0); f.setMaxWidth(gauges ? 94 : 96);
            Kept.tip(f, r.label() + ": " + r.value() + " · " + r.note(), 300);
            Kept.give(f.onMouseClickedProperty(), e -> { open("debt"); e.consume(); });
            return f;
        }));
        return row;
    }

    record Reading(String label, double raw, String value, String note, double low, double high) { }

    /** Only public model readings: the ratio is Game's getter, with the same annual output as the strip. */
    static Reading reading(Game g, ConsoleFigure key, Debt due) {
        return switch (key) {
            case DEBT_TO_GDP -> new Reading("DEBT / GDP", g.getDebtToGdp(), FinancesScreen.pc1(g.getDebtToGdp()), "of annual GDP", 0, 1);
            case OWED -> new Reading("OWED", g.getCityDebt(), Money.money(g.getCityDebt()), "at face", 0, g.getCityDebt());
            case RATING -> new Reading("RATED", Double.NaN, "" + g.getCreditRating(), "city credit", 0, 1);
            case NEXT_DUE -> new Reading("NEXT DUE", due == null ? 0 : due.getOustandingPrincipal(), due == null ? "nothing" : Money.money(due.getOustandingPrincipal()), due == null ? "no city debt" : CityCalendar.formatShort(due.getMaturityMonth()), 0, 1);
            case YOUR_RATE -> new Reading(FinanceFigures.YOUR_RATE, g.getInterestRate(), Money.pct2(g.getInterestRate()), "rated " + g.getCreditRating(), 0, RATE_MAX);
            case INFLATION -> new Reading("INFLATION", g.getPriceIndex().hasRate() ? g.getPriceIndex().inflation() : Double.NaN, g.getPriceIndex().hasRate() ? Money.pct2(g.getPriceIndex().inflation()) : "—", "target " + Money.pct2(g.getDebtManager().getInflationTarget()), g.getDebtManager().getInflationTarget() - INFLATION_SPAN, g.getDebtManager().getInflationTarget() + INFLATION_SPAN);
            case UNEMPLOYMENT -> new Reading("OUT OF WORK", g.getPopulationManager().getUnemploymentRate(), Money.pct2(g.getPopulationManager().getUnemploymentRate()), "of the labour force", 0, UNEMPLOYMENT_MAX);
            case BUDGET -> new Reading("BUDGET", g.getEconomyManager().getNationalAccounts().getBalance(), Money.signed(g.getEconomyManager().getNationalAccounts().getBalance(), false), "last month's balance", -g.getEconomyManager().getNationalAccounts().getTotalRevenue(), g.getEconomyManager().getNationalAccounts().getTotalRevenue());
            case POLICY_RATE -> new Reading(FinanceFigures.POLICY_RATE, g.getDebtManager().getPolicyRate(), Money.pct2(g.getDebtManager().getPolicyRate()), "the central bank's dial", 0, RATE_MAX);
        };
    }

    private void drawCard() {
        VBox content = Kept.column(8);
        HBox head = Kept.row(8, words(surface.startsWith("settings") ? "CHOOSE THIS WING" : surface.equals("lenses") ? "MAP LENSES"
                : surface.equals("quick") ? "QUICK BUILD" : "THE CITY'S PAPER", 12, Palette.TEXT_HEAD));
        Region push = Kept.region(); HBox.setHgrow(push, Priority.ALWAYS);
        head.getChildren().addAll(push, door("×", "Close onto the map", () -> open(null)));
        content.getChildren().add(head);
        if (surface.startsWith("settings")) settings(content, surface.endsWith("left"));
        else if (surface.equals("lenses")) content.getChildren().add(lensButtons(true));
        else if (surface.equals("quick")) content.getChildren().add(quick());
        else if (surface.equals("rollover")) content.getChildren().add(ui.financesScreen.rolloverCard(rollover, ui::redraw, true));
        else if (surface.equals("close") || surface.equals("buyback")) ui.financesScreen.closePage(content, ui::redraw, () -> { open("debt"); ui.redraw(); }, true);
        else debt(content);
        if (!body.getChildren().equals(List.of(content))) body.getChildren().setAll(content);
    }

    private void debt(VBox content) {
        BookDesk desk = BookDesk.of(ui.game.getDebtManager());
        for (BookDesk.Line line : desk.lines()) content.getChildren().add(Kept.scope(line.debt(), () -> {
            Debt d = line.debt();
            VBox piece = Kept.column(4, words(FinancesScreen.kindNoun(d) + " · " + CityCalendar.formatShort(d.getMaturityMonth()), 12, Palette.TEXT_HEAD));
            piece.getChildren().add(words("Coupon " + FinanceSheets.coupon(line) + " · issue yield " + Money.pct2(line.bookedRate())
                    + (d instanceof InflationLinkedBond ? " real" : "") + " · left " + Money.money(line.face())
                    + " · " + CityCalendar.until(ui.game.getMonth(), d.getMaturityMonth()), 11, Palette.TEXT_LABEL));
            piece.getChildren().add(words("Coupon " + Money.money(line.coupon()) + " / month · if closed now " + Money.signed(line.ifClosedNow(), false), 11, Palette.TEXT_LABEL));
            piece.getChildren().add(door("Buy back", "Open this piece's buyback card", () -> buyback(d)));
            return piece;
        }));
        if (desk.lines().isEmpty()) content.getChildren().add(words("No city paper outstanding.", 12, Palette.TEXT_MUTED));
        content.getChildren().add(ui.financesScreen.rolloverCard(rollover, ui::redraw, true));
        content.getChildren().add(Kept.row(10, door("Borrow", "Open the borrow ticket", () -> { open(null); ui.openBorrowTicket(); }),
                door("Open in Finances › The book", "Open the whole book", () -> { open(null); ui.financesScreen.open("The book", null, null); })));
    }

    private void settings(VBox content, boolean left) {
        for (ConsoleWing wing : ConsoleWing.values()) content.getChildren().add(Kept.scope(wing, () -> door((ui.prefs.getConsoleWing(left) == wing ? "✓ " : "") + title(wing), "Show this wing", () -> {
            ui.prefs.setConsoleWing(left, wing); ui.prefs.save(ui.game.getGameFiles()); ui.redraw();
        })));
        if (ui.prefs.getConsoleWing(left) == ConsoleWing.DEBT || ui.prefs.getConsoleWing(left) == ConsoleWing.GAUGES) {
            content.getChildren().add(words("FIGURES · click to keep or remove", 10, Palette.TEXT_MUTED));
            List<ConsoleFigure> chosen = ui.prefs.getConsoleFigures(left);
            for (ConsoleFigure key : ConsoleFigure.values()) content.getChildren().add(Kept.scope(key, () -> door((chosen.contains(key) ? "✓ " : "") + reading(ui.game, key, ui.financesScreen.soonest()).label(), "Choose this figure", () -> {
                List<ConsoleFigure> next = new ArrayList<>(ui.prefs.getConsoleFigures(left));
                if (!next.remove(key)) next.add(key);
                ui.prefs.setConsoleFigures(left, next); ui.prefs.save(ui.game.getGameFiles()); ui.redraw();
            })));
        }
    }

    private FlowPane lensButtons(boolean all) {
        FlowPane list = Kept.flow(8, 8);
        list.getChildren().add(door("None", "Put out the map's lit set", frame.cards::putOut));
        for (String name : List.of("Power and wires", "Water", "Freight")) list.getChildren().add(Kept.scope(name, () -> door(name, "Light its buildings on the map", () -> {
            if (name.equals("Freight")) frame.cards.light(() -> MapBuildings.works(ui.game, ui.game.getSectors().freight()), "Map lenses", () -> open("lenses"));
            else {
                List<BuildAdvice.Measure> measures = name.equals("Water") ? List.of(BuildAdvice.Measure.of(BuildAdvice.Kind.WATER))
                        : List.of(BuildAdvice.Measure.of(BuildAdvice.Kind.POWER), BuildAdvice.Measure.of(BuildAdvice.Kind.GRID));
                frame.cards.light(() -> MapBuildings.serving(ui.game, "console-" + name, name, measures), "Map lenses", () -> open("lenses"));
            }
        })));
        if (all) {
            list.getChildren().add(door("Land and zoning", "The land office's map and zones", () -> ui.landScreen.mapView().expand()));
            list.getChildren().add(door("Districts", "The city's districts on its ground", () -> frame.cards.light(() -> MapBuildings.of(ui.game, "console-districts", "Districts", t -> true), "Map lenses", () -> open("lenses"))));
            readBuilds();
            for (CityNeeds.Need need : needs) if (MapBuildings.need(ui.game, need) != null) list.getChildren().add(Kept.scope(need.label(), () -> door(need.label(), "Buildings that answer this need", () -> frame.cards.lightNeed(need))));
        } else list.getChildren().add(door("All lenses ›", "All the map's lenses", () -> open("lenses")));
        return list;
    }

    static Label door(String text, String tip, Runnable run) {
        Label button = wordsStyled(text, BuildScreen.wordsAt(10, Palette.TEXT_HEAD) + " -fx-padding: 3 6; -fx-background-color: " + Palette.CONTROL + "; -fx-background-radius: 4; -fx-cursor: hand;");
        Kept.tip(button, tip, 300);
        Kept.give(button.onMouseClickedProperty(), e -> { run.run(); e.consume(); });
        return button;
    }

    /** A semicircle picture: its two arcs are made once, its readings set by the kept draw. */
    static final class Gauge extends Region {
        private final Arc track = new Arc(32, 22, 28, 18, 0, 180), value = new Arc(32, 22, 28, 18, 180, 0);
        Gauge() {
            for (Arc arc : List.of(track, value)) { arc.setType(ArcType.OPEN); arc.setFill(null); arc.setStrokeWidth(4); }
            track.setStroke(Color.web(Palette.EDGE)); value.setStroke(Color.web(Palette.MONEY));
            getChildren().addAll(track, value); setMinSize(64, 25); setPrefSize(64, 25); setMaxSize(64, 25);
        }
        void set(double raw, double low, double high) { value.setLength(Double.isFinite(raw) && high > low ? -180 * Math.max(0, Math.min(1, (raw - low) / (high - low))) : 0); }
    }
}
