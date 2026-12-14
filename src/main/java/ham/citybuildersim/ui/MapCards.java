package ham.citybuildersim.ui;

import ham.citybuildersim.BuildAdvice;
import ham.citybuildersim.BuildCard;
import ham.citybuildersim.BuildingsTemplate;
import ham.citybuildersim.CityMap;
import ham.citybuildersim.CityNeeds;
import ham.citybuildersim.Game;
import ham.citybuildersim.MapBuildings;
import ham.citybuildersim.MapFrame;
import ham.citybuildersim.Ports;
import ham.citybuildersim.Sector;
import ham.citybuildersim.SectorBooks;
import ham.citybuildersim.SectorFlow;
import ham.citybuildersim.SectorsView;
import ham.citybuildersim.sectors.Retail;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * What stands over the map on the ground (UX5): the small card of the building clicked, beside it, and the legend of the
 * buildings a page has lit, at the map's top left under the alert row.
 *
 * <p>WHY. UX1's study (docs/queue/UX1-notes.md, mockups 2, 5 and 9): the map is the ground of every screen, so a click on it
 * should say what was clicked, and a page about some of the city's buildings should show where they are. Frame lays the pages;
 * this holds what is the map's own - which building's card is open and which set is lit - and draws both kept (Kept), so a
 * month sets their figures and moves neither.
 *
 * <p>THE CARD is the plain ground's: with the land office's tools a click is its offers'. It follows its building as the map is
 * moved, hides while the building is off the view, and is put away by Esc, its ×, a click on no building, another city, the
 * office's tools and a replay's picture alone. Its figures are MapBuildings.card()'s.
 *
 * <p>THE CARD'S SHAPE (UX23, mockup 15). The city's own: what it does in one figure, its staff, its cost and the need it serves, then its ways on - its
 * page, "Light it", and "Pull down" (Construction's, the kind picked and nothing pulled down). An investors': how its sector runs, what the sector kept, and the
 * ways on to the sector, its statement and every one of the kind lit; no Pull down.
 *
 * <p>THE LIT CARD (mockup 16) counts each kind with its share, lights one kind alone from its box (press again: all), and gives the sites still building a row
 * of their own; MapLit dims the rest of the map while a set is lit.
 *
 * <p>THE LIT SET is the page's on show: in the panel it lights while the page is open. Every page opens wide today (Frame), over
 * the map, so a page with a set has "On the map" on its path line: the map comes forward with the set lit and the legend leads
 * back to the page. Esc, the legend's × or another page puts it away.
 */
final class MapCards {

    /** The card's width, and the lit legend's. */
    static final double CARD_WIDTH = 300, LEGEND_WIDTH = 320;

    /** How far off its building the card stands, and how near the view's edge it comes. */
    static final double CARD_GAP = 12, EDGE = 8;

    /** How far down the ground both boxes keep clear: the alert row's band (AlertRow), held with no alert up too, so one that comes or goes moves neither. */
    static final double TOP = AlertRow.TOP + AlertRow.MARK + AlertRow.GAP;

    /** The most kinds the lit legend names: the rest are counted on a line. */
    static final int LEGEND_ROWS = 6;

    private final UserInterface ui;

    /** The two boxes, laid by hand in the map's pane (MapView.buildPane()): made once, their contents drawn kept. */
    final VBox card = new VBox(7), legend = new VBox(4);

    final Kept.Pool cardPool = new Kept.Pool(), legendPool = new Kept.Pool();

    /** The building whose card is open, or null. */
    private CityMap.Standing open;

    /** The set lit by hand: read again at every draw, so its counts are this month's; and the words and the way back to the page that asked. */
    private Supplier<MapBuildings.Lit> held;
    private String backWords;
    private Runnable back;

    /** What is lit now, or null. */
    private MapBuildings.Lit lit;

    /** The type of the one kind of the lit set lit alone from its box (UX23), or -1 for all; and the set it was pressed on, so another set lights all of its kinds. */
    private int alone = -1;
    private String aloneOf;

    /** What a kind's box on the lit card carries for a bench to find it by (Node.getProperties()): the kind's type. */
    static final String KIND_BOX = "maplit.kind";

    /** Where the map's own part of the ground starts, beside the panel: what both boxes stand clear of. */
    private double left;

    /** The map the hooks were put on. */
    private MapView hooked;

    MapCards(UserInterface ui) {
        this.ui = ui;
        String box = "-fx-background-color: " + Palette.RAISED + "; -fx-background-radius: 8; -fx-border-color: " + Palette.EDGE
                + "; -fx-border-radius: 8; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.45), 14, 0.2, 0, 3);";
        for (VBox b : new VBox[] { card, legend }) {
            b.setManaged(false);
            b.setVisible(false);
        }
        card.setStyle(box + " -fx-padding: 11 12 11 12;");
        legend.setStyle(box + " -fx-padding: 8 10 9 10;");
        width(card, CARD_WIDTH);
        width(legend, LEGEND_WIDTH);
    }

    private static void width(Region r, double w) {
        r.setMinWidth(w);
        r.setPrefWidth(w);
        r.setMaxWidth(w);
    }

    /* =====================================================================
       THE STATE
       ===================================================================== */

    /** The building whose card is open, or null. */
    CityMap.Standing opened() { return open; }

    /** What is lit, or null. */
    MapBuildings.Lit lit() { return lit; }

    /** A click on the plain ground: a building's card, or none. */
    void clicked(CityMap.Standing s) {
        open = s;
        draw();
    }

    /** The card closed. */
    void close() {
        if (open == null) return;
        open = null;
        draw();
    }

    /** What Esc means on the plain ground (Frame.inputMeaning()): a building's card open, a set lit by hand. */
    String inputMeaning() { return (open != null) + " " + (held != null); }

    /** Esc on the plain ground: the card closes, else a set lit by hand goes out; false with none. */
    private boolean escape() {
        if (open != null) {
            close();
            return true;
        }
        if (held == null) return false;
        putOut();
        return true;
    }

    /** Lights a set on the ground by hand: the map comes forward with it, and its legend leads back to what asked. */
    void light(Supplier<MapBuildings.Lit> set, String words, Runnable backTo) {
        // The ground first: a page on show would put it out (place()).
        held = null;
        ui.frame.showGround();
        held = set;
        backWords = words;
        back = backTo;
        place(ui.frame.modeName());
    }

    /** Lights what would answer a need (the sidebar's, UX4): the model has no need's figure by district, so no district is tinted (MapBuildings.need()). False, and nothing done, where no building answers it. */
    boolean lightNeed(CityNeeds.Need need) {
        if (need == null || MapBuildings.need(ui.game, need) == null) return false;
        light(() -> MapBuildings.need(ui.game, need), null, null);
        return true;
    }

    /** (UXM1) The page's set read again where the frame stands, with nothing else redrawn: a row under the pointer lights the map, or leaves it. */
    void relight() {
        place(ui.frame.modeName());
    }

    /** The set lit by hand put out. */
    void putOut() {
        held = null;
        back = null;
        backWords = null;
        place(ui.frame.modeName());
    }

    /** A replay's other month of the same city (UserInterface.replayAnotherMonth()): what is open and lit stands, on nodes of the new month's. */
    void redrawn() {
        cardPool.forget();
        legendPool.forget();
        card.getChildren().clear();
        legend.getChildren().clear();
        card.setVisible(false);
        legend.setVisible(false);
    }

    /** Another city: nothing of the last one's is open or lit. */
    void forget() {
        open = null;
        held = null;
        back = null;
        backWords = null;
        lit = null;
        alone = -1;
        aloneOf = null;
        redrawn();
        if (hooked != null) {
            hooked.light(null);
            hooked.markBuilding(null);
        }
    }

    /* =====================================================================
       WHAT A PAGE LIGHTS
       ===================================================================== */

    /** The set of the page on show, or null where it is about no building: a business's works, a system's kinds, the lines' and ports', the kind picked on Build and those on its order. */
    MapBuildings.Lit pageSet() {
        Game g = ui.game;
        if (g == null) return null;
        switch (ui.replayTabOf(ui.currentScreen)) {
            case "sector": {
                // (UXM1) The row under the pointer first: the list's lights its sector's plants, The month's its kind alone.
                MapBuildings.Lit under = ui.sectorScreen.underPointer();
                if (under != null) return under;
                Sector s = ui.sectorScreen.openSector;
                return s == null ? null : MapBuildings.works(g, s);
            }
            case "services": {
                String area = ui.servicesScreen.serviceArea, page = ui.servicesScreen.servicePage;
                boolean whole = ServicesScreen.OVERVIEW.equals(page) || ServicesScreen.BOOKS.equals(page);
                List<BuildAdvice.Measure> on = measures(area, whole ? null : page);
                return on.isEmpty() ? null : MapBuildings.serving(g, "services|" + area + "|" + page, whole ? area : page, on);
            }
            case "infrastructure": {
                String page = ui.infrastructureScreen.infraPage;
                if ("Transit".equals(page)) return MapBuildings.serving(g, "transit", page, List.of(BuildAdvice.Measure.of(BuildAdvice.Kind.TRANSIT)));
                if ("Freight".equals(page)) return MapBuildings.works(g, g.getSectors().freight());
                return "Ports".equals(page) ? MapBuildings.of(g, "ports", page, Ports::isPort) : null;
            }
            case "build": {
                List<String> on = new ArrayList<>();
                // (UX7) The kind whose card is at the page's foot, with those on the order.
                String picked = ui.buildScreen.pickedOnPage();
                if (picked != null) on.add(picked);
                ui.buildScreen.orderQty.forEach((name, n) -> { if (n != null && n > 0 && !on.contains(name)) on.add(name); });
                if (on.isEmpty()) return null;
                return MapBuildings.of(g, "order|" + on, on.size() == 1 ? on.get(0) : "The kinds ordered", t -> on.contains(t.getName()));
            }
            case "bank":
                // (UX22) Lending's map by credit stage, while its switch is on and the page is in the panel.
                return ui.bankScreen.litSet();
            default:
                return null;
        }
    }

    /** The measures a system's page is about - every one of the system's with no page given - by the page that explains each (ServicesScreen.pageFor()). */
    private static List<BuildAdvice.Measure> measures(String area, String page) {
        List<BuildAdvice.Measure> out = new ArrayList<>();
        for (String c : new String[] { BuildAdvice.UTILITIES, BuildAdvice.HEALTHCARE, BuildAdvice.EDUCATION, BuildAdvice.SAFETY }) {
            for (BuildAdvice.Measure m : BuildAdvice.measuresOf(c)) {
                String[] at = ServicesScreen.pageFor(m);
                if (at[0].equals(area) && (page == null || at[1].equals(page))) out.add(m);
            }
        }
        return out;
    }

    /** Whether the page on show has buildings to show on the map: what "On the map" stands on the path line for. */
    boolean pageLights() {
        MapBuildings.Lit s = pageSet();
        return s != null && s.standing() > 0;
    }

    /** "On the map" pressed: the page's set lit on the ground, the legend leading back to the level the page is at. */
    void showPage(Frame.Crumb here) {
        MapBuildings.Lit now = pageSet();
        if (now == null) return;
        // The same kinds next month, counted again: the page's own fields may have moved on by then.
        Supplier<MapBuildings.Lit> again = () -> MapBuildings.of(ui.game, now.key(), now.title(), t -> now.has(t.getId()));
        boolean leads = here != null && here.go() != null;
        light(again, leads ? here.words() : null, leads ? () -> ui.frame.jump(here) : null);
    }

    /* =====================================================================
       LAID WITH THE FRAME
       ===================================================================== */

    /** With the frame at every draw: what is lit for the mode it is laid in, and both boxes drawn for this month. */
    void place(String mode) {
        MapView map = ui.game == null || UserInterface.isGameMenu(ui.currentScreen) ? null : ui.landScreen.mapView();
        if (map != null && map != hooked) {
            map.cardsOn(this::clicked, this::follow, this::escape);
            hooked = map;
        }
        boolean ground = "ground".equals(mode), panel = "panel".equals(mode);
        boolean plain = map != null && map.grounded() && !map.landTools() && (ground || panel);
        if (!ground) {
            held = null;
            back = null;
            backWords = null;
        }
        // The card is kept under the wide sheet, where the map comes back with it; the office's tools and the menu put it away.
        if (map == null || map.landTools() || !map.grounded()) open = null;
        left = panel ? Frame.PANEL_WIDTH : 0;
        lit = !plain ? null : held != null ? held.get() : panel ? pageSet() : null;
        // A kind lit alone is the lit set's own: another set lights all of its kinds.
        if (lit == null || !lit.key().equals(aloneOf)) alone = -1;
        if (map != null) map.light(onMap());
        draw();
    }

    /** What the map lights: the lit set, or the one kind of it pressed alone. */
    private MapBuildings.Lit onMap() { return lit == null || alone < 0 ? lit : lit.only(alone); }

    /** A kind's box pressed: that kind alone on the map, or - pressed again - every kind of the set again. */
    private void aloneToggle(int type) {
        if (lit == null) return;
        alone = alone == type ? -1 : type;
        aloneOf = lit.key();
        if (hooked != null) hooked.light(onMap());
        draw();
    }

    private boolean filming() { return ui.frame.filming(); }

    private void draw() {
        MapView map = hooked;
        if (map == null || ui.game == null) return;
        BuildingsTemplate t = open == null ? null : ui.game.getBuildingManager().getTemplate(open.type());
        if (open != null && (t == null || ui.game.getBuildingManager().getQuantity(open.type()) <= 0 || !map.stillStands(open))) open = null;
        map.markBuilding(open);
        Kept.draw(cardPool, () -> Kept.set(card.getChildren(), open == null ? List.of() : Kept.scope("card" + open.type(), () -> cardKids(t))));
        Kept.draw(legendPool, () -> Kept.set(legend.getChildren(), lit == null ? List.of() : Kept.scope("lit" + lit.key(), this::legendKids)));
        for (VBox b : new VBox[] { card, legend }) {
            if (b.getScene() == null || b.getChildren().isEmpty()) continue;
            b.applyCss();
            b.autosize();
        }
        follow();
    }

    /** Both boxes where they stand in the frame drawn last: the card beside its building, the legend at the map's top left under the alert row. */
    private void follow() {
        MapView map = hooked;
        if (map == null) return;
        boolean clear = !filming();
        legend.setVisible(clear && lit != null);      // never managed: it is laid by hand
        if (lit != null) {
            legend.setTranslateX(left + AlertRow.LEFT);
            legend.setTranslateY(TOP);
        }
        MapFrame f = open == null || !clear ? null : map.planeFrame();
        double[] b = f == null ? null : MapLit.screenBox(f, open);
        // The part of the map the panel leaves: a building wholly under it has no card in sight.
        boolean seen = b != null && b[2] > left;
        card.setVisible(seen);
        if (!seen) return;
        double vw = map.cardsWidth(), vh = f.height(), cw = card.getWidth(), ch = card.getHeight();
        double x = b[2] + CARD_GAP;
        if (x + cw > vw - EDGE) x = b[0] - CARD_GAP - cw;
        double y = (b[1] + b[3]) / 2 - ch / 2;
        x = Math.max(left + EDGE, Math.min(x, vw - cw - EDGE));
        y = Math.max(TOP, Math.min(y, vh - ch - EDGE));
        card.setTranslateX(Math.rint(x));
        card.setTranslateY(Math.rint(y));
    }

    /* =====================================================================
       THE CARD
       ===================================================================== */

    private static String ownerColour(MapBuildings.Owner o) { return o == MapBuildings.Owner.CITY ? Palette.BUILDING : Palette.BUSINESS; }

    /** Whose it is, as the card's chip says it (mockup 15): the city's, the investors', or the bank's. */
    static String ownerWords(MapBuildings.Card c) {
        return switch (c.owner()) {
            case CITY -> "The city's";
            case BANK -> "The bank's";
            default -> "Investors'";
        };
    }

    /** Under the name (mockup 15): where the city's belongs - the page its door opens, "Education · Basic ladder" - "one of 18 · Construction" for an investors', and the bank's. */
    static String whereWords(MapBuildings.Card c, Door door) {
        switch (c.owner()) {
            case SECTOR:
                return (c.standing() == 1 ? "the only one" : "one of " + Money.people(c.standing())) + " · " + c.sector().label();
            case BANK:
                return "The bank";
            default: {
                String words = door.words();
                return words.startsWith("Its card on ") ? words.substring("Its card on ".length()) : words.replace(" › ", " · ");
            }
        }
    }

    /** The figure the card gives for what it does, in the words Build's card gives it in (BuildScreen.heroRow()). */
    static String figureWords(BuildCard.Figures f) {
        return BuildCard.KILOWATTS.equals(f.words()) ? Money.power(f.figure()) : BuildScreen.shortOrWhole(f.figure());
    }

    /** What an investors' card leads with: how its sector runs, the sector page's plant (SectorFlow.plant()) - the figure, its words and what cuts it most, or null. */
    record Runs(String figure, String words, String cut) { }

    /** How the sector runs: the grocers' share handed over and the landlords' homes let as their rows say them (SectorScreen.runsWords()), else the plant's rate and the gate that cuts most. */
    static Runs runsOf(Sector s) {
        SectorFlow.Plant p = SectorFlow.plant(s);
        if (p.none()) return null;
        if (s instanceof Retail shops && shops.isSaleCounted()) return new Runs(BuildScreen.pct(shops.getHouseholdShare()), "of what was asked, handed over", null);
        if (Double.isFinite(p.let())) return new Runs(BuildScreen.pct(p.let()), "of its homes let", null);
        if (!Double.isFinite(p.rate())) return null;
        int low = p.lowest();
        boolean binds = low >= 0 && p.ratios()[low] < SectorsView.GATE_SAID;
        return new Runs(BuildScreen.pct(p.rate()), "the sector runs at", binds ? "cut most by " + SectorFlow.THROTTLES[low] + " (" + BuildScreen.pct(p.ratios()[low]) + ")" : null);
    }

    private List<Node> cardKids(BuildingsTemplate t) {
        MapBuildings.Card c = MapBuildings.card(ui.game, t);
        Door door = doorOf(c);
        List<Node> kids = new ArrayList<>();
        kids.add(headOf(t, c, door));
        if (c.owner() == MapBuildings.Owner.SECTOR) investorsKids(t, c, door, kids);
        else citysKids(t, c, door, kids);
        return kids;
    }

    /** The head: the kind's icon, its name and where it belongs under it, the owner as a chip, and the ×. */
    private HBox headOf(BuildingsTemplate t, MapBuildings.Card c, Door door) {
        StackPane tile = Kept.stack(Pieces.icon(BuildingLook.icon(t), BuildingLook.colour(t), 18));
        tile.setMinSize(30, 30);
        Pieces.prefSize(tile, 30, 30);
        tile.setMaxSize(30, 30);
        tile.setStyle("-fx-background-color: " + Palette.PANEL + "; -fx-background-radius: 6; -fx-border-color: " + Palette.EDGE + "; -fx-border-radius: 6;");
        Label name = Kept.label(t.getName());
        name.setStyle(Palette.strong(Palette.SIZE_SECTION, Palette.TEXT));
        name.setWrapText(true);
        name.setMinWidth(0);
        Label where = muted(whereWords(c, door));
        where.setMinWidth(0);
        VBox words = Kept.column(1, name, where);
        words.setMinWidth(0);
        HBox.setHgrow(words, Priority.ALWAYS);
        Label whose = Kept.scope("owner", () -> Pieces.chip(ownerWords(c), ownerColour(c.owner())));
        Label shut = Kept.scope("shut", () -> cross("Close  (Esc)", this::close));
        HBox head = Kept.row(9, tile, words, whose, shut);
        head.setAlignment(Pos.TOP_LEFT);
        return head;
    }

    /** The city's own, and the bank's: what it does in one big figure, its staff, its cost, the need it serves, and its ways on. */
    private void citysKids(BuildingsTemplate t, MapBuildings.Card c, Door door, List<Node> kids) {
        BuildCard.Figures does = c.does();
        boolean kw = BuildCard.KILOWATTS.equals(does.words());
        kids.add(Kept.scope("does", () -> {
            Label verb = Kept.label(does.verb().trim());
            verb.setStyle(Palette.words(Palette.SIZE_BODY, Palette.TEXT_MUTED));
            verb.setMinWidth(Region.USE_PREF_SIZE);
            Label figure = Kept.label(figureWords(does));
            figure.setStyle(Palette.figure(Palette.SIZE_LEAD, Palette.TEXT_HEAD));
            figure.setMinWidth(Region.USE_PREF_SIZE);
            Label unit = Kept.label(kw ? "" : does.words().trim());
            unit.setStyle(Palette.words(Palette.SIZE_BODY, Palette.TEXT_MUTED));
            unit.setMinWidth(0);
            HBox line = Kept.row(5, verb, figure, unit);
            line.setAlignment(Pos.BASELINE_LEFT);
            Label after = muted(afterWords(t, c));
            after.setMinWidth(0);
            return Kept.column(1, line, after);
        }));

        if (c.posts() > 0) kids.add(Kept.scope("staff", () -> {
            Label of = Kept.label("Staff");
            of.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_LABEL));
            Label n = Kept.label(Money.people(c.filled()) + " of " + Money.people(c.posts()));
            n.setStyle(Palette.figure(Palette.SIZE_LABEL, Palette.TEXT));
            HBox line = Kept.row(6, of, spacer(), n);
            Region bar = Pieces.bar(c.staffed(), Palette.PEOPLE, CARD_WIDTH - 26, 5);
            Label empty = muted(Money.people(c.empty()) + (Math.round(c.empty()) == 1 ? " post" : " posts") + " empty");
            HBox under = Kept.row(6, spacer(), empty);
            return Kept.column(3, line, bar, under);
        }));

        kids.add(Kept.scope("cost", () -> {
            Label of = Kept.label("Costs a month");
            of.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_LABEL));
            Label n = Kept.label(Money.money(c.cost()));
            n.setStyle(Palette.figure(Palette.SIZE_LABEL, Palette.TEXT));
            HBox line = Kept.row(6, of, spacer(), n);
            Kept.tip(line, "One's upkeep and its filled posts at today's wages. What it uses is its owner's books'.", 300);
            return line;
        }));

        // The need it serves, as the needs sidebar says it (MapBuildings.served()); none where no need is about it.
        CityNeeds.Ring ring = c.citys() ? MapBuildings.served(ui.game, t, SummaryScreen.WORDS) : null;
        if (ring != null) kids.add(Kept.scope("need", () -> {
            Label of = Kept.label(ring.circle().word() + ", the need");
            of.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_LABEL));
            Label n = Kept.label(ring.figure());
            n.setStyle(Palette.figure(Palette.SIZE_LABEL, BuildScreen.verdict(ring.met().level())));
            HBox line = Kept.row(6, of, spacer(), n);
            Kept.tip(line, ring.line(), 300);
            return line;
        }));

        boolean pull = c.citys() && ui.game.demolishable(t) > 0;
        kids.add(Kept.scope("ways", () -> {
            FlowPane ways = Kept.flow(6, 6);
            ways.setPrefWrapLength(CARD_WIDTH - 26);
            List<Node> chips = new ArrayList<>();
            chips.add(Kept.scope("page", () -> pageChip(c, door)));
            chips.add(Kept.scope("light", () -> lightChip("Light it", t)));
            if (pull) chips.add(Kept.scope("pull", () -> {
                Label chip = wayChip("Pull down", () -> {
                    open = null;
                    ui.constructionScreen.pullDownOn(t);
                }, Pieces.icon(Icons.MINUS, Palette.TEXT_LABEL, 11));
                Kept.tip(chip, "Opens Construction's Pull down with this kind picked. Nothing comes down until Demolish is pressed there.", 300);
                return chip;
            }));
            Kept.set(ways.getChildren(), chips);
            return ways;
        }));
    }

    /** After the figure: "the city's only school", or "one of 4", and what is on site. */
    private static String afterWords(BuildingsTemplate t, MapBuildings.Card c) {
        String of = c.standing() <= 1 ? (c.citys() ? "the city's only " + t.getName().toLowerCase() : "the only one") : "one of " + Money.people(c.standing());
        return of + (c.onSite() > 0 ? " · " + Money.people(c.onSite()) + " on site" : "");
    }

    /** An investors' building: how its sector runs, what it kept, its account and what it owes (the sector page's figures), and its ways on. */
    private void investorsKids(BuildingsTemplate t, MapBuildings.Card c, Door door, List<Node> kids) {
        Sector s = c.sector();
        SectorBooks.SectorMonth now = ui.game.getSectorBooks().get(s);
        Runs runs = runsOf(s);
        if (runs != null) kids.add(Kept.scope("runs", () -> {
            Label figure = Kept.label(runs.figure());
            figure.setStyle(Palette.figure(Palette.SIZE_LEAD, Palette.TEXT_HEAD));
            figure.setMinWidth(Region.USE_PREF_SIZE);
            Label words = Kept.label(runs.words());
            words.setStyle(Palette.words(Palette.SIZE_BODY, Palette.TEXT_MUTED));
            words.setMinWidth(0);
            HBox line = Kept.row(6, figure, words);
            line.setAlignment(Pos.BASELINE_LEFT);
            VBox out = Kept.column(1, line);
            if (runs.cut() != null) out.getChildren().add(Kept.scope("cut", () -> muted(runs.cut())));
            return out;
        }));
        if (now != null && !now.isEmpty()) {
            kids.add(Kept.scope("kept", () -> figureRow("Kept, after tax", SectorScreen.m(now.netIncome()), now.netIncome() < 0 ? Palette.BAD : Palette.TEXT)));
            kids.add(Kept.scope("account", () -> figureRow("In its account · owes", SectorScreen.m(now.cash()) + " · " + SectorScreen.owesFigure(now),
                    now.cash() < 0 ? Palette.BAD : Palette.TEXT)));
        }
        // The sector page's banner line, where it has one: the builders' queue, the months of work booked (ConstructionScreen.queueMonths()).
        double queued = s instanceof ham.citybuildersim.sectors.Construction ? ConstructionScreen.queueMonths(ui.game) : Double.NaN;
        if (queued >= .05) kids.add(Kept.scope("queue", () -> figureRow("Work queued", String.format(queued >= 10 ? "%,.0f months" : "%.1f months", queued), Palette.TEXT)));

        kids.add(Kept.scope("ways", () -> {
            FlowPane ways = Kept.flow(6, 6);
            ways.setPrefWrapLength(CARD_WIDTH - 26);
            List<Node> chips = new ArrayList<>();
            chips.add(Kept.scope("page", () -> pageChip(c, door)));
            chips.add(Kept.scope("statement", () -> wayChip("Its statement ›", () -> {
                open = null;
                ui.sectorScreen.openSectorStatement(s);
            }, null)));
            chips.add(Kept.scope("light", () -> lightChip("Light all " + Money.people(c.standing()), t)));
            Kept.set(ways.getChildren(), chips);
            return ways;
        }));
        boolean buyOut = ui.game.isBuyOutable(t);
        kids.add(Kept.scope(buyOut ? "foot buy" : "foot none", () -> {
            Label l = muted(buyOut ? "Investors own it: it is bought out first, from Construction's Pull down." : "Investors own it: the city cannot pull it down.");
            l.setWrapText(true);
            l.setMaxWidth(CARD_WIDTH - 26);
            return l;
        }));
    }

    /** A line of a label at the left and a figure at the right. */
    private static HBox figureRow(String words, String figure, String colour) {
        Label of = Kept.label(words);
        of.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_LABEL));
        Label n = Kept.label(figure);
        n.setStyle(Palette.figure(Palette.SIZE_LABEL, colour));
        return Kept.row(6, of, spacer(), n);
    }

    /** A way on: the words, a quiet chip. */
    private static Label wayChip(String words, Runnable go, Node graphic) {
        return Pieces.stepChip(words, go, true, false, graphic, Palette.SIZE_LABEL);
    }

    /** The card's page: the door's words and what it opens, the card put away. */
    private Label pageChip(MapBuildings.Card c, Door door) {
        return wayChip(door.words() + " ›", () -> {
            open = null;
            door.go().run();
        }, null);
    }

    /** "Light it": the kind lit on the map, every one of it. */
    private Label lightChip(String words, BuildingsTemplate t) {
        Label chip = wayChip(words, () -> light(() -> MapBuildings.kind(ui.game, t), null, null), Pieces.icon(Icons.PIN, Palette.TEXT_LABEL, 11));
        Kept.tip(chip, "Lights every one of this kind on the map; the rest of the map dims.", 300);
        return chip;
    }

    private static Region spacer() {
        Region r = Kept.region();
        HBox.setHgrow(r, Priority.ALWAYS);
        return r;
    }

    private static Label cross(String tip, Runnable go) {
        Label x = Kept.label("×");
        x.setStyle(Palette.words(Palette.SIZE_SECTION, Palette.TEXT_MUTED) + " -fx-cursor: hand;");
        x.setMinWidth(Region.USE_PREF_SIZE);
        Kept.give(x.onMouseClickedProperty(), e -> {
            e.consume();
            go.run();
        });
        Kept.tip(x, tip, 400);
        return x;
    }

    /** A card's link: its words and what it opens. */
    record Door(String words, Runnable go) { }

    /** The page a building's card opens: its sector's books, the bank, the system that a city's building is of - or, where no page is about it, its card on Build. */
    Door doorOf(MapBuildings.Card c) {
        BuildingsTemplate t = c.template();
        if (c.owner() == MapBuildings.Owner.SECTOR) {
            Sector s = c.sector();
            return new Door(s.label(), () -> ui.sectorScreen.openSectorBooks(s, SectorScreen.SECTOR_HOME));
        }
        if (c.owner() == MapBuildings.Owner.BANK) return new Door("The bank", ui.bankScreen::openOverview);
        if (Ports.isPort(t)) return new Door("Infrastructure › Ports", () -> ui.infrastructureScreen.open("Ports"));
        if (t.isTransit()) return new Door("Infrastructure › Transit", () -> ui.infrastructureScreen.open("Transit"));
        BuildAdvice.Measure m = BuildCard.cityMeasure(t);
        if (m == null) {
            BuildAdvice.Category cat = BuildAdvice.categoryOf(t);
            return new Door("Its card on Build", () -> ui.buildScreen.openOnBuilding(cat == null ? null : cat.name(), t.getName()));
        }
        if (BuildAdvice.ROADS.equals(m.category())) return new Door("Infrastructure › Roads", () -> ui.infrastructureScreen.open("Roads"));
        String[] at = ServicesScreen.pageFor(m);
        return new Door(at[0] + (ServicesScreen.OVERVIEW.equals(at[1]) ? "" : " › " + at[1]), () -> ui.servicesScreen.open(at[0], at[1]));
    }

    /* =====================================================================
       THE LIT SET'S LEGEND
       ===================================================================== */

    private List<Node> legendKids() {
        MapBuildings.Lit set = lit;
        List<Node> kids = new ArrayList<>();
        StackPane tile = Kept.stack(Pieces.icon(Icons.PIN, Palette.TEXT_LABEL, 15));
        tile.setMinSize(28, 28);
        Pieces.prefSize(tile, 28, 28);
        tile.setMaxSize(28, 28);
        tile.setStyle("-fx-background-color: " + Palette.PANEL + "; -fx-background-radius: 6; -fx-border-color: " + Palette.EDGE + "; -fx-border-radius: 6;");
        Label lights = Kept.label("Lit:");
        lights.setStyle(Palette.words(Palette.SIZE_HEADING, Palette.TEXT_MUTED));
        lights.setMinWidth(Region.USE_PREF_SIZE);
        Label title = Kept.label(set.title());
        title.setStyle(Palette.strong(Palette.SIZE_HEADING, Palette.TEXT));
        title.setMinWidth(0);
        HBox titled = Kept.row(4, lights, title);
        titled.setAlignment(Pos.BASELINE_LEFT);
        long standing = set.standing();
        Label sub = muted(standing > 0 ? Money.people(standing) + " standing · the rest of the map dims" : "none stands yet");
        // Beside the page's door the line has less than its width: it wraps under the title rather than cut a word (UX23).
        sub.setWrapText(true);
        sub.setMinWidth(0);
        VBox words = Kept.column(1, titled, sub);
        words.setMinWidth(0);
        HBox.setHgrow(words, Priority.ALWAYS);
        List<Node> head = new ArrayList<>(List.of(tile, words));
        // The page's door, where today's "Back to ..." went; the × that puts a set lit by hand out.
        if (back != null && held != null) head.add(Kept.scope("back", () -> {
            Runnable go = back;
            Label door = wayChip((backWords == null ? "The page" : backWords) + " ›", go, null);
            // The door is read whole: the head's words give way to it, never its name.
            door.setMinWidth(Region.USE_PREF_SIZE);
            return door;
        }));
        if (held != null) head.add(Kept.scope("out", () -> cross("Put it out  (Esc)", this::putOut)));
        HBox top = Kept.row(8);
        Kept.set(top.getChildren(), head);
        top.setAlignment(Pos.CENTER_LEFT);
        kids.add(top);

        List<MapBuildings.Kind> rows = set.present();
        int shown = Math.min(rows.size(), LEGEND_ROWS);
        for (int i = 0; i < shown; i++) {
            MapBuildings.Kind k = rows.get(i);
            kids.add(Kept.scope("kind" + k.template().getId(), () -> kindRow(set, k)));
        }
        if (rows.size() > shown) {
            long more = rows.stream().skip(shown).mapToLong(MapBuildings.Kind::standing).sum();
            int kinds = rows.size() - shown;
            kids.add(Kept.scope("more", () -> muted("and " + Money.people(more) + " of " + kinds + (kinds == 1 ? " more kind" : " more kinds"))));
        }
        if (rows.isEmpty()) kids.add(Kept.scope("none", () -> muted("None stands yet")));
        if (set.tone() != null) kids.addAll(toneLines(set));
        long onSite = set.onSite();
        if (onSite > 0) kids.add(Kept.scope("site", () -> siteRow(onSite)));
        if (standing > 0) kids.add(Kept.scope("hint", () -> {
            Label l = muted("Up close, a building opens its card · a kind's box lights it alone");
            l.setWrapText(true);
            l.setMaxWidth(LEGEND_WIDTH - 22);
            return l;
        }));
        return kids;
    }

    /** The key of a set lit in a tone of the page's (UX22): the lines the page says (BankScreen.creditLegend()), the first in the tone, which sectors are lit and that the rest are not. */
    private List<Node> toneLines(MapBuildings.Lit set) {
        // (UXM1) The bank's map by credit stage says its stages; a row under the pointer that lights in a tone says its own lines.
        List<String> said = BankScreen.CREDIT_STAGE.equals(set.key()) ? ui.bankScreen.creditLegend() : ui.sectorScreen.underWords();
        List<Node> out = new ArrayList<>();
        for (int i = 0; i < said.size(); i++) {
            String words = said.get(i);
            boolean lit = i == 0;
            out.add(Kept.scope("tone" + i, () -> {
                Label l = muted(words);
                if (lit) l.setStyle(Palette.words(Palette.SIZE_LABEL, set.tone()));
                l.setWrapText(true);
                return l;
            }));
        }
        return out;
    }

    /** A kind's row: its box (lights it alone), its owner's colour, its name, how many stand and its share of the set as a bar. */
    private HBox kindRow(MapBuildings.Lit set, MapBuildings.Kind k) {
        int type = k.template().getId();
        String colour = set.tone() != null ? set.tone() : ownerColour(k.owner());
        boolean lights = k.standing() > 0, on = lights && (alone < 0 || alone == type);
        Label box = Kept.scope(on ? "box on" : "box off", () -> tickBox(on, lights));
        box.getProperties().put(KIND_BOX, type);
        if (lights) {
            Kept.give(box.onMouseClickedProperty(), e -> {
                e.consume();
                aloneToggle(type);
            });
            Kept.tip(box, alone == type ? "Light every kind of the set again" : "Light only this kind on the map", 300);
        }
        Region swatch = Kept.region();
        swatch.setMinSize(9, 9);
        Pieces.prefSize(swatch, 9, 9);
        swatch.setMaxSize(9, 9);
        swatch.setStyle("-fx-background-color: " + colour + "55; -fx-border-color: " + colour + "; -fx-border-width: 1.5;");
        Label name = Kept.label(k.template().getName());
        name.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT));
        name.setMinWidth(0);
        Label n = Kept.label(Money.people(k.standing()));
        n.setStyle(Palette.figure(Palette.SIZE_LABEL, Palette.TEXT));
        n.setMinWidth(Region.USE_PREF_SIZE);
        Region share = Pieces.bar(set.share(k), colour, 64, 5);
        HBox row = Kept.row(7, box, swatch, name, spacer(), n, share);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /** The sites still building: a row of their own, its box lighting nothing (they have no place on the map until they open), with the queue's months where the model has them. */
    private HBox siteRow(long onSite) {
        Label box = Kept.scope("box", () -> tickBox(false, false));
        Kept.tip(box, "What is on site has no place on the map until it opens, so this box lights nothing.", 300);
        Region swatch = Kept.region();
        swatch.setMinSize(9, 9);
        Pieces.prefSize(swatch, 9, 9);
        swatch.setMaxSize(9, 9);
        swatch.setStyle("-fx-background-color: transparent; -fx-border-color: " + Palette.TEXT_MUTED + "; -fx-border-width: 1.5; -fx-border-style: dashed;");
        Label name = Kept.label("On site, still building");
        name.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_LABEL));
        name.setMinWidth(0);
        Label n = Kept.label(Money.people(onSite));
        n.setStyle(Palette.figure(Palette.SIZE_LABEL, Palette.TEXT));
        n.setMinWidth(Region.USE_PREF_SIZE);
        HBox row = Kept.row(7, box, swatch, name, spacer(), n);
        String queue = ConstructionScreen.queueWords(ui.game);
        if (!queue.isEmpty()) row.getChildren().add(Kept.scope("queue", () -> muted("~" + queue + " at the queue")));
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /** A box: ticked where its kind is lit; the pointer a hand only where it lights something. */
    private static Label tickBox(boolean on, boolean lights) {
        Label b = Kept.label(on ? "✓" : "");
        b.setMinSize(13, 13);
        Pieces.prefSize(b, 13, 13);
        b.setMaxSize(13, 13);
        b.setAlignment(Pos.CENTER);
        b.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_HEAD) + " -fx-background-color: " + (on ? Palette.ACCENT : "transparent")
                + "; -fx-border-color: " + (on ? Palette.ACCENT : Palette.TEXT_MUTED) + "; -fx-border-radius: 3; -fx-background-radius: 3;" + (lights ? " -fx-cursor: hand;" : ""));
        return b;
    }

    private static Label muted(String words) {
        Label l = Kept.label(words);
        l.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        return l;
    }
}
